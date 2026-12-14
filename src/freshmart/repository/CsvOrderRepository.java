
package freshmart.repository;

import freshmart.enums.Category;
import freshmart.enums.DeliveryTimeSlot;
import freshmart.enums.OrderStatus;
import freshmart.model.Customer;
import freshmart.model.Delivery;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.util.CsvUtil;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CsvOrderRepository implements OrderRepository {

    private static final String HEADER = "orderId,customerId,orderDate,status,deliveryDate,"
            + "timeSlot,deliveryAddress,productId,productName,"
            + "category,unitPrice,quantity";

    private final Path filePath;
    private final CustomerRepository customerRepository;

    private final Map<String, Order> orders = new LinkedHashMap<>();

    public CsvOrderRepository(
            Path filePath,
            CustomerRepository customerRepository) throws IOException {

        if (filePath == null) {
            throw new IllegalArgumentException(
                    "Order file path is required.");
        }

        if (customerRepository == null) {
            throw new IllegalArgumentException(
                    "Customer repository is required.");
        }

        this.filePath = filePath;
        this.customerRepository = customerRepository;

        initialiseFile();
        loadOrders();
    }

    /**
     * Creates the CSV file and header if necessary.
     */
    private void initialiseFile() throws IOException {

        Path parent = filePath.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        if (!Files.exists(filePath) || Files.size(filePath) == 0) {
            Files.writeString(
                    filePath,
                    HEADER + System.lineSeparator(),
                    StandardCharsets.UTF_8);
        }
    }

    /**
     * Loads and reconstructs orders from CSV.
     */
    private void loadOrders() throws IOException {

        List<String> lines = Files.readAllLines(
                filePath, StandardCharsets.UTF_8);

        if (lines.size() <= 1) {
            return;
        }

        Map<String, Order> loadedOrders = new LinkedHashMap<>();

        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            try {
                List<String> fields = CsvUtil.parseLine(line);

                if (fields.size() != 12) {
                    throw new IllegalArgumentException(
                            "Expected 12 CSV fields.");
                }

                String orderId = fields.get(0);

                Order order = loadedOrders.get(orderId);

                if (order == null) {

                    String customerId = fields.get(1);

                    Customer customer = customerRepository.findByUserId(customerId);

                    if (customer == null) {
                        throw new IllegalArgumentException(
                                "Customer not found: " + customerId);
                    }

                    LocalDateTime orderDate = LocalDateTime.parse(fields.get(2));

                    OrderStatus status = OrderStatus.valueOf(fields.get(3));

                    Delivery delivery = Delivery.restore(
                            LocalDate.parse(fields.get(4)),
                            DeliveryTimeSlot.valueOf(fields.get(5)),
                            fields.get(6));

                    order = new Order(
                            orderId,
                            customer,
                            delivery,
                            orderDate,
                            status);

                    loadedOrders.put(orderId, order);
                }

                OrderItem item = new OrderItem(
                        fields.get(7),
                        fields.get(8),
                        Category.valueOf(fields.get(9)),
                        Integer.parseInt(fields.get(11)),
                        new java.math.BigDecimal(fields.get(10)));

                order.addItem(item);

            } catch (RuntimeException exception) {

                throw new IOException(
                        "Unable to load order from CSV line "
                                + (i + 1) + ": "
                                + exception.getMessage(),
                        exception);
            }
        }

        for (Order order : loadedOrders.values()) {
            order.validateForSaving();
        }

        orders.putAll(loadedOrders);
    }

    @Override
    public boolean save(Order order) throws IOException {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order is required.");
        }

        order.validateForSaving();

        if (orders.containsKey(order.getOrderId())) {
            return false;
        }

        orders.put(order.getOrderId(), order);

        try {
            persist();
            return true;
        } catch (IOException exception) {
            orders.remove(order.getOrderId());
            throw exception;
        }
    }

    @Override
    public boolean update(Order order) throws IOException {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order is required.");
        }

        order.validateForSaving();

        String orderId = order.getOrderId();

        if (!orders.containsKey(orderId)) {
            return false;
        }

        Order previousOrder = orders.put(orderId, order);

        try {
            persist();
            return true;
        } catch (IOException exception) {
            orders.put(orderId, previousOrder);
            throw exception;
        }
    }

    @Override
    public Order findById(String orderId) {

        if (orderId == null || orderId.isBlank()) {
            return null;
        }

        return orders.get(orderId.trim());
    }

    @Override
    public List<Order> findByCustomer(String customerId) {

        if (customerId == null || customerId.isBlank()) {
            return List.of();
        }

        return orders.values().stream()
                .filter(order -> order.getCustomer()
                        .getUserId()
                        .equalsIgnoreCase(customerId.trim()))
                .toList();
    }

    @Override
    public List<Order> findAll() {
        return List.copyOf(orders.values());
    }

    /**
     * Writes all orders to a temporary file before replacing the CSV.
     */
    private void persist() throws IOException {

        Path absolutePath = filePath.toAbsolutePath();

        Path temporaryFile = Files.createTempFile(
                absolutePath.getParent(),
                "orders-",
                ".tmp");

        try {

            try (BufferedWriter writer = Files.newBufferedWriter(
                    temporaryFile,
                    StandardCharsets.UTF_8)) {

                writer.write(HEADER);
                writer.newLine();

                for (Order order : orders.values()) {

                    for (OrderItem item : order.getOrderItems()) {

                        List<String> fields = new ArrayList<>();

                        fields.add(order.getOrderId());
                        fields.add(order.getCustomer().getUserId());
                        fields.add(order.getOrderDate().toString());
                        fields.add(order.getStatus().name());
                        fields.add(order.getDelivery()
                                .getDeliveryDate().toString());
                        fields.add(order.getDelivery()
                                .getTimeSlot().name());
                        fields.add(order.getDelivery()
                                .getDeliveryAddress());

                        fields.add(item.getProductId());
                        fields.add(item.getProductName());
                        fields.add(item.getCategory().name());
                        fields.add(item.getUnitPrice().toPlainString());
                        fields.add(String.valueOf(item.getQuantity()));

                        writer.write(toCsvRow(fields));
                        writer.newLine();
                    }
                }
            }

            try {
                Files.move(
                        temporaryFile,
                        absolutePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporaryFile,
                        absolutePath,
                        StandardCopyOption.REPLACE_EXISTING);
            }

        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    /**
     * Converts values into a properly escaped CSV row.
     */
    private String toCsvRow(List<String> fields) {

        return fields.stream()
                .map(CsvUtil::escape)
                .collect(java.util.stream.Collectors.joining(","));
    }
}
