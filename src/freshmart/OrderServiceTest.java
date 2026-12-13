
package freshmart;

import freshmart.enums.Category;
import freshmart.enums.DeliveryTimeSlot;
import freshmart.enums.OrderStatus;
import freshmart.model.Customer;
import freshmart.model.Order;
import freshmart.model.Product;
import freshmart.repository.CsvCustomerRepository;
import freshmart.repository.CsvOrderRepository;
import freshmart.repository.CsvProductRepository;
import freshmart.repository.CustomerRepository;
import freshmart.repository.OrderRepository;
import freshmart.repository.ProductRepository;
import freshmart.service.OrderService;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class OrderServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {

        System.out.println("====================================");
        System.out.println("       FRESHMART ORDER SERVICE TEST");
        System.out.println("====================================");

        Path directory = Files.createTempDirectory("freshmart-order-service-test");

        CustomerRepository customerRepository = new CsvCustomerRepository(
                directory.resolve("customers.csv"));

        ProductRepository productRepository = new CsvProductRepository(
                directory.resolve("products.csv"));

        OrderRepository orderRepository = new CsvOrderRepository(
                directory.resolve("orders.csv"),
                customerRepository);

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

        // Prepare products.
        productRepository.save(new Product(
                "PRD001",
                "Fresh Apples",
                Category.FRUITS,
                new BigDecimal("500.00"),
                30));

        productRepository.save(new Product(
                "PRD002",
                "Fresh Milk",
                Category.DAIRY,
                new BigDecimal("500.00"),
                20));

        OrderService service = new OrderService(
                orderRepository,
                productRepository);

        // Test 1: Successful order placement.
        Map<String, Integer> requestedProducts = new LinkedHashMap<>();

        requestedProducts.put("PRD001", 5);

        Order order = service.placeOrder(
                "ORD001",
                customer,
                requestedProducts,
                LocalDate.now().plusDays(2),
                DeliveryTimeSlot.MORNING,
                "Colombo, Sri Lanka");

        check(
                "Order placed successfully",
                order != null);

        check(
                "Initial order status is PLACED",
                order.getStatus() == OrderStatus.PLACED);

        // Test 2: Product total.
        check(
                "Product total calculated correctly",
                service.calculateProductTotal(order).compareTo(
                        new BigDecimal("2500.00")) == 0);

        // Test 3: Delivery fee.
        check(
                "Fruit delivery fee calculated",
                service.calculateDeliveryFee(order).compareTo(
                        new BigDecimal("350")) == 0);

        // Test 4: Stock deduction.
        check(
                "Stock deducted after order",
                productRepository.findById("PRD001")
                        .getStockQuantity() == 25);

        // Test 5: Category minimum validation.
        Map<String, Integer> belowMinimum = new LinkedHashMap<>();

        belowMinimum.put("PRD002", 2);

        check(
                "Category minimum order rejected",
                orderRejected(service, "ORD002", customer,
                        belowMinimum));

        // Test 6: Insufficient stock.
        Map<String, Integer> insufficientStock = new LinkedHashMap<>();

        insufficientStock.put("PRD001", 100);

        check(
                "Insufficient stock rejected",
                orderRejected(service, "ORD003", customer,
                        insufficientStock));

        // Test 7: Empty order.
        check(
                "Empty order rejected",
                orderRejected(
                        service,
                        "ORD004",
                        customer,
                        new LinkedHashMap<>()));

        // Test 8: Same-day delivery.
        check(
                "Same-day delivery rejected",
                sameDayDeliveryRejected(service, customer));

        // Test 9: Stock remains unchanged after failed validation.
        check(
                "Stock unchanged after rejected order",
                productRepository.findById("PRD001")
                        .getStockQuantity() == 25);

        // Test 10: Cancellation.
        check(
                "Order cancellation successful",
                service.cancelOrder("ORD001"));

        check(
                "Cancelled status updated",
                service.findOrderById("ORD001")
                        .getStatus() == OrderStatus.CANCELLED);

        check(
                "Stock restored after cancellation",
                productRepository.findById("PRD001")
                        .getStockQuantity() == 30);

        // Test 11: Cannot cancel an order after Out for Delivery.
        Order deliveryOrder = service.placeOrder(
                "ORD005",
                customer,
                requestedProducts,
                LocalDate.now().plusDays(3),
                DeliveryTimeSlot.AFTERNOON,
                "Colombo, Sri Lanka");

        deliveryOrder.updateStatus(OrderStatus.CONFIRMED);
        deliveryOrder.updateStatus(OrderStatus.PREPARING);
        deliveryOrder.updateStatus(OrderStatus.OUT_FOR_DELIVERY);

        orderRepository.update(deliveryOrder);

        check(
                "Cancellation rejected after Out for Delivery",
                cancellationRejected(service, "ORD005"));

        // Test 12: Customer order history.
        check(
                "Customer order history retrieved",
                service.getCustomerOrders("USR001").size() == 2);

        // Test 13: Persistence after repository reload.
        OrderRepository reloadedOrderRepository = new CsvOrderRepository(
                directory.resolve("orders.csv"),
                customerRepository);

        OrderService reloadedService = new OrderService(
                reloadedOrderRepository,
                productRepository);

        check(
                "Order recovered after reload",
                reloadedService.findOrderById("ORD001") != null);

        check(
                "Cancelled status persisted",
                reloadedService.findOrderById("ORD001")
                        .getStatus() == OrderStatus.CANCELLED);

        System.out.println("------------------------------------");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("------------------------------------");

        System.out.println(
                failed == 0
                        ? "ALL ORDER SERVICE TESTS PASSED"
                        : "SOME ORDER SERVICE TESTS FAILED");

        System.out.println("====================================");
    }

    private static boolean orderRejected(
            OrderService service,
            String orderId,
            Customer customer,
            Map<String, Integer> products) {

        try {
            service.placeOrder(
                    orderId,
                    customer,
                    products,
                    LocalDate.now().plusDays(2),
                    DeliveryTimeSlot.MORNING,
                    "Colombo, Sri Lanka");

            return false;

        } catch (IllegalArgumentException exception) {
            return true;

        } catch (Exception exception) {
            return false;
        }
    }

    private static boolean sameDayDeliveryRejected(
            OrderService service,
            Customer customer) {

        Map<String, Integer> products = new LinkedHashMap<>();
        products.put("PRD001", 5);

        try {
            service.placeOrder(
                    "ORD006",
                    customer,
                    products,
                    LocalDate.now(),
                    DeliveryTimeSlot.MORNING,
                    "Colombo, Sri Lanka");

            return false;

        } catch (IllegalArgumentException exception) {
            return true;

        } catch (Exception exception) {
            return false;
        }
    }

    private static boolean cancellationRejected(
            OrderService service,
            String orderId) {

        try {
            service.cancelOrder(orderId);
            return false;

        } catch (IllegalStateException exception) {
            return true;

        } catch (Exception exception) {
            return false;
        }
    }

    private static void check(
            String description,
            boolean condition) {

        if (condition) {
            passed++;
            System.out.println("[PASS] " + description);
        } else {
            failed++;
            System.out.println("[FAIL] " + description);
        }
    }
}
