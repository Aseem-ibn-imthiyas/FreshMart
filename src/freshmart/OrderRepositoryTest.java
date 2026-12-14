
package freshmart;

import freshmart.enums.Category;
import freshmart.enums.DeliveryTimeSlot;
import freshmart.enums.OrderStatus;
import freshmart.model.Customer;
import freshmart.model.Delivery;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.repository.CustomerRepository;
import freshmart.repository.OrderRepository;
import freshmart.repository.CsvCustomerRepository;
import freshmart.repository.CsvOrderRepository;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class OrderRepositoryTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {

        System.out.println("====================================");
        System.out.println("     FRESHMART ORDER REPOSITORY TEST");
        System.out.println("====================================");

        Path testDirectory = Files.createTempDirectory(
                "freshmart-order-test");

        Path customerFile = testDirectory.resolve("customers.csv");
        Path orderFile = testDirectory.resolve("orders.csv");

        CustomerRepository customerRepository = new CsvCustomerRepository(customerFile);

        Customer customer = new Customer(
                "USR001",
                "testuser",
                "hashed-password",
                "199912345678",
                "Test Customer",
                "0771234567",
                "Colombo, Sri Lanka",
                "test@example.com");

        customerRepository.save(customer);

        OrderRepository orderRepository = new CsvOrderRepository(orderFile, customerRepository);

        // Create an order with historical product information.
        Delivery delivery = new Delivery(
                LocalDate.now().plusDays(2),
                DeliveryTimeSlot.MORNING,
                "Colombo, Sri Lanka");

        Order order = new Order(
                "ORD001",
                customer,
                delivery);

        order.addItem(new OrderItem(
                "PRD001",
                "Fresh Apples",
                Category.FRUITS,
                2,
                new BigDecimal("450.00")));

        order.addItem(new OrderItem(
                "PRD002",
                "Fresh Milk",
                Category.DAIRY,
                3,
                new BigDecimal("500.00")));

        // Test saving.
        check(
                "Order saved",
                orderRepository.save(order));

        // Test duplicate rejection.
        check(
                "Duplicate order rejected",
                !orderRepository.save(order));

        // Test product total.
        check(
                "Product total calculated correctly",
                order.calculateProductTotal().compareTo(
                        new BigDecimal("2400.00")) == 0);

        // Test order status update.
        order.updateStatus(OrderStatus.CONFIRMED);

        check(
                "Order status updated",
                orderRepository.update(order));

        // Create another historical cancelled order.
        Delivery historicalDelivery = Delivery.restore(
                LocalDate.now().minusDays(2),
                DeliveryTimeSlot.AFTERNOON,
                "Colombo, Sri Lanka");

        Order cancelledOrder = new Order(
                "ORD002",
                customer,
                historicalDelivery,
                LocalDateTime.now().minusDays(4),
                OrderStatus.CANCELLED);

        cancelledOrder.addItem(new OrderItem(
                "PRD003",
                "Household Cleaner",
                Category.HOUSEHOLD_ESSENTIALS,
                1,
                new BigDecimal("750.00")));

        check(
                "Cancelled order saved",
                orderRepository.save(cancelledOrder));

        // Simulate application restart.
        OrderRepository reloadedRepository = new CsvOrderRepository(orderFile, customerRepository);

        Order recoveredOrder = reloadedRepository.findById("ORD001");

        check(
                "Order recovered after restart",
                recoveredOrder != null);

        check(
                "Customer information recovered",
                recoveredOrder != null
                        && recoveredOrder.getCustomer()
                                .getUserId().equals("USR001"));

        check(
                "Multiple order items recovered",
                recoveredOrder != null
                        && recoveredOrder.getOrderItems().size() == 2);

        check(
                "Historical product name preserved",
                recoveredOrder != null
                        && recoveredOrder.getOrderItems().get(0)
                                .getProductName().equals("Fresh Apples"));

        check(
                "Historical unit price preserved",
                recoveredOrder != null
                        && recoveredOrder.getOrderItems().get(0)
                                .getUnitPrice().compareTo(
                                        new BigDecimal("450.00")) == 0);

        check(
                "Historical category preserved",
                recoveredOrder != null
                        && recoveredOrder.getOrderItems().get(1)
                                .getCategory() == Category.DAIRY);

        check(
                "Updated order status recovered",
                recoveredOrder != null
                        && recoveredOrder.getStatus() == OrderStatus.CONFIRMED);

        check(
                "Cancelled order recovered",
                reloadedRepository.findById("ORD002") != null
                        && reloadedRepository.findById("ORD002")
                                .getStatus() == OrderStatus.CANCELLED);

        check(
                "Past delivery date recovered",
                reloadedRepository.findById("ORD002") != null
                        && reloadedRepository.findById("ORD002")
                                .getDelivery().getDeliveryDate()
                                .equals(LocalDate.now().minusDays(2)));

        check(
                "Customer order history recovered",
                reloadedRepository.findByCustomer("USR001").size() == 2);

        check(
                "All orders recovered",
                reloadedRepository.findAll().size() == 2);

        System.out.println("------------------------------------");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("------------------------------------");

        if (failed == 0) {
            System.out.println("ALL ORDER REPOSITORY TESTS PASSED");
        } else {
            System.out.println("SOME TESTS FAILED");
        }

        System.out.println("====================================");
    }

    private static void check(String description, boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + description);
        } else {
            failed++;
            System.out.println("[FAIL] " + description);
        }
    }
}
