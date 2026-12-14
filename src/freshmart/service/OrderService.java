
package freshmart.service;

import freshmart.enums.Category;
import freshmart.enums.DeliveryTimeSlot;
import freshmart.enums.OrderStatus;
import freshmart.enums.StockStatus;
import freshmart.model.Customer;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.model.Product;
import freshmart.pattern.builder.OrderBuilder;
import freshmart.pattern.observer.CustomerNotificationObserver;
import freshmart.pattern.observer.OrderObserver;
import freshmart.pattern.strategy.PricingStrategy;
import freshmart.pattern.strategy.PricingStrategyFactory;
import freshmart.repository.OrderRepository;
import freshmart.repository.ProductRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PricingStrategyFactory pricingStrategyFactory;
    private final OrderObserver customerNotificationObserver;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository) {
        this(orderRepository, productRepository, new PricingStrategyFactory());
    }

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            PricingStrategyFactory pricingStrategyFactory) {
        this.orderRepository = Objects.requireNonNull(orderRepository, "Order repository is required.");
        this.productRepository = Objects.requireNonNull(productRepository, "Product repository is required.");
        this.pricingStrategyFactory = Objects.requireNonNull(pricingStrategyFactory, "Pricing strategy factory is required.");
        this.customerNotificationObserver = new CustomerNotificationObserver();
    }

    /**
     * Places an order after validating products, stock,
     * category minimums and delivery information.
     *
     * @param orderId           unique order identifier
     * @param customer          customer placing the order
     * @param requestedProducts product IDs and requested quantities
     * @param deliveryDate      requested delivery date
     * @param timeSlot          selected delivery time slot
     * @param deliveryAddress   delivery address
     */
    public Order placeOrder(
            String orderId,
            Customer customer,
            Map<String, Integer> requestedProducts,
            LocalDate deliveryDate,
            DeliveryTimeSlot timeSlot,
            String deliveryAddress) throws IOException {

        validateOrderDetails(
                orderId,
                customer,
                requestedProducts,
                deliveryDate,
                timeSlot,
                deliveryAddress);

        if (orderRepository.findById(orderId.trim()) != null) {
            throw new IllegalArgumentException(
                    "Order ID already exists.");
        }

        Map<Product, Integer> selectedProducts = new LinkedHashMap<>();

        Map<Category, BigDecimal> categoryTotals = new EnumMap<>(Category.class);

        BigDecimal productTotal = BigDecimal.ZERO;

        // Validate all requested products before changing stock.
        for (Map.Entry<String, Integer> entry : requestedProducts.entrySet()) {

            String productId = entry.getKey();
            Integer quantity = entry.getValue();

            if (productId == null || productId.isBlank()) {
                throw new IllegalArgumentException(
                        "Product ID cannot be empty.");
            }

            if (quantity == null || quantity <= 0) {
                throw new IllegalArgumentException(
                        "Product quantity must be greater than zero.");
            }

            Product product = productRepository.findById(productId.trim());

            if (product == null) {
                throw new IllegalArgumentException(
                        "Product not found: " + productId);
            }

            if (product.getStockStatus() != StockStatus.IN_STOCK
                    || !product.isAvailable(quantity)) {

                throw new IllegalArgumentException(
                        "Insufficient stock or product unavailable: "
                                + product.getProductName());
            }

            selectedProducts.put(product, quantity);

            BigDecimal subtotal = product.getUnitPrice()
                    .multiply(BigDecimal.valueOf(quantity));

            categoryTotals.merge(
                    product.getCategory(),
                    subtotal,
                    BigDecimal::add);

            productTotal = productTotal.add(subtotal);
        }

        // Validate minimum order value for each selected category.
        validateCategoryMinimums(categoryTotals);

        // Create delivery information.
        // Builder constructs the order step by step and validates it before creation.
        OrderBuilder builder = new OrderBuilder(orderId.trim())
                .customer(customer)
                .deliveryDate(deliveryDate)
                .deliveryTimeSlot(timeSlot)
                .deliveryAddress(deliveryAddress)
                .initialStatus(OrderStatus.PLACED);

        for (Map.Entry<Product, Integer> entry : selectedProducts.entrySet()) {
            builder.addItem(new OrderItem(entry.getKey(), entry.getValue()));
        }

        Order order = builder.build();
        order.addObserver(customerNotificationObserver);

        // Deduct inventory and save the order safely.
        deductStockAndSaveOrder(order, selectedProducts);
        order.notifyCurrentStatus();

        return order;
    }

    /**
     * Validates general order information.
     */
    private void validateOrderDetails(
            String orderId,
            Customer customer,
            Map<String, Integer> requestedProducts,
            LocalDate deliveryDate,
            DeliveryTimeSlot timeSlot,
            String deliveryAddress) {

        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Order ID is required.");
        }

        Objects.requireNonNull(
                customer,
                "Customer is required.");

        if (requestedProducts == null || requestedProducts.isEmpty()) {
            throw new IllegalArgumentException(
                    "An order must contain at least one product.");
        }

        if (deliveryDate == null
                || !deliveryDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Delivery must be scheduled after today.");
        }

        Objects.requireNonNull(
                timeSlot,
                "Delivery time slot is required.");

        if (deliveryAddress == null || deliveryAddress.isBlank()) {
            throw new IllegalArgumentException(
                    "Delivery address is required.");
        }
    }

    /**
     * Checks that every selected category meets its minimum order value.
     */
    private void validateCategoryMinimums(
            Map<Category, BigDecimal> categoryTotals) {

        for (Map.Entry<Category, BigDecimal> entry : categoryTotals.entrySet()) {

            Category category = entry.getKey();
            BigDecimal categoryTotal = entry.getValue();

            PricingStrategy strategy = pricingStrategyFactory.getStrategy(category);
            if (categoryTotal.compareTo(strategy.getMinimumOrderValue()) < 0) {

                throw new IllegalArgumentException(
                        category.getDisplayName()
                                + " minimum order value is LKR "
                                + strategy.getMinimumOrderValue()
                                + ". Current category total: LKR "
                                + categoryTotal);
            }
        }
    }

    /**
     * Returns the highest delivery fee among selected categories.
     * The fee is charged only once.
     */
    public BigDecimal calculateDeliveryFee(Order order) {

        Objects.requireNonNull(order, "Order is required.");

        if (!order.hasItems()) {
            throw new IllegalArgumentException(
                    "Cannot calculate delivery fee for an empty order.");
        }

        return order.getOrderItems()
                .stream()
                .map(item -> pricingStrategyFactory.getStrategy(item.getCategory()).getDeliveryFee())
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
    }

    /**
     * Returns product total for an order.
     */
    public BigDecimal calculateProductTotal(Order order) {

        Objects.requireNonNull(order, "Order is required.");

        return order.calculateProductTotal();
    }

    /**
     * Deducts stock and persists the order.
     * Attempts to restore stock if an operation fails.
     */
    
    private void deductStockAndSaveOrder(
            Order order,
            Map<Product, Integer> selectedProducts) throws IOException {

        List<StockChange> changes = new ArrayList<>();

        try {

            for (Map.Entry<Product, Integer> entry : selectedProducts.entrySet()) {

                Product product = entry.getKey();
                int originalQuantity = product.getStockQuantity();

                changes.add(new StockChange(
                        product,
                        originalQuantity));

                product.updateStock(
                        originalQuantity - entry.getValue());

                if (!productRepository.update(product)) {
                    throw new IOException(
                            "Unable to update stock for "
                                    + product.getProductName());
                }
            }

            if (!orderRepository.save(order)) {
                throw new IOException(
                        "Unable to save order.");
            }

        } catch (IOException | RuntimeException exception) {

            try {
                rollbackStock(changes);
            } catch (IOException rollbackException) {
                exception.addSuppressed(rollbackException);
            }

            throw exception;
        }
    }

    /**
     * Restores stock quantities in reverse order.
     */
    private void rollbackStock(
            List<StockChange> changes) throws IOException {

        IOException rollbackFailure = null;

        for (int i = changes.size() - 1; i >= 0; i--) {

            StockChange change = changes.get(i);

            try {

                change.product().updateStock(
                        change.originalQuantity());

                if (!productRepository.update(change.product())) {
                    throw new IOException(
                            "Unable to restore stock for "
                                    + change.product().getProductName());
                }

            } catch (IOException | RuntimeException exception) {

                if (rollbackFailure == null) {
                    rollbackFailure = new IOException(
                            "One or more stock rollback operations failed.");
                }

                rollbackFailure.addSuppressed(exception);
            }
        }

        if (rollbackFailure != null) {
            throw rollbackFailure;
        }
    }

    /**
     * Cancels an order before it reaches OUT_FOR_DELIVERY.
     * Restores stock for products that remain in the catalogue.
     */
    public boolean cancelOrder(String orderId) throws IOException {

        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Order ID is required.");
        }

        Order order = orderRepository.findById(orderId.trim());

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order not found: " + orderId);
        }

        order.addObserver(customerNotificationObserver);

        if (!order.canBeCancelled()) {
            throw new IllegalStateException(
                    "This order can no longer be cancelled.");
        }

        List<StockChange> changes = new ArrayList<>();

        try {

            // Restore stock for products still in the catalogue.
            for (OrderItem item : order.getOrderItems()) {

                Product product = productRepository.findById(item.getProductId());

                // A deleted product is not recreated.
                if (product == null) {
                    continue;
                }

                int originalQuantity = product.getStockQuantity();

                changes.add(new StockChange(
                        product,
                        originalQuantity));

                product.updateStock(
                        originalQuantity + item.getQuantity());

                if (!productRepository.update(product)) {
                    throw new IOException(
                            "Unable to restore stock for "
                                    + product.getProductName());
                }
            }

            order.updateStatus(OrderStatus.CANCELLED);

            if (!orderRepository.update(order)) {
                throw new IOException(
                        "Unable to update cancelled order.");
            }

            return true;

        } catch (IOException | RuntimeException exception) {

            try {
                rollbackStock(changes);
            } catch (IOException rollbackException) {
                exception.addSuppressed(rollbackException);
            }

            throw exception;
        }
    }

    /**
     * Updates an order status while enforcing cancellation rules.
     *
     * Cancellation is delegated to cancelOrder() because it must
     * restore the quantities of products returned to inventory.
     */
    public boolean updateOrderStatus(
            String orderId,
            OrderStatus newStatus) throws IOException {

        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Order ID is required.");
        }

        Objects.requireNonNull(
                newStatus,
                "New order status is required.");

        Order order = orderRepository.findById(orderId.trim());

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order not found: " + orderId);
        }

        // Cancellation must restore inventory.
        if (newStatus == OrderStatus.CANCELLED) {
            return cancelOrder(orderId);
        }

        // Attach customer observer to repository-restored order before changing state.
        order.addObserver(customerNotificationObserver);
        order.updateStatus(newStatus);

        if (!orderRepository.update(order)) {
            throw new IOException(
                    "Unable to save the updated order status.");
        }

        return true;
    }

    /**
     * Finds an order by its ID.
     */
    public Order findOrderById(String orderId) {
        return orderRepository.findById(orderId);
    }

    /**
     * Retrieves orders belonging to a customer.
     */
    public List<Order> getCustomerOrders(String customerId) {
        return orderRepository.findByCustomer(customerId);
    }

    /**
     * Retrieves all orders.
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    private record StockChange(
            Product product,
            int originalQuantity) {
    }
}
