
package freshmart;

import java.math.BigDecimal;

import freshmart.enums.Category;
import freshmart.enums.DeliveryTimeSlot;
import freshmart.model.Admin;
import freshmart.model.Customer;
import freshmart.model.Delivery;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.model.Product;
import freshmart.model.User;

import java.time.LocalDate;

public class CoreModelTest {

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("       FRESHMART SYSTEM");
        System.out.println("       Core Model Test");
        System.out.println("====================================");

        // Create administrator
        User admin = new Admin(
                "ADM001",
                "ADM001",
                "admin",
                "hashedPassword");

        // Create customer
        Customer customer = new Customer(
                "CUS001",
                "aseem",
                "hashedPassword",
                "200012345678",
                "Test Customer",
                "0771234567",
                "Colombo, Sri Lanka",
                "customer@example.com");

        // Create product
        Product product = new Product(
                "PRD001",
                "Fresh Apples",
                Category.FRUITS,
                new BigDecimal("500.00"),
                20);

        // Create delivery
        Delivery delivery = new Delivery(
                LocalDate.now().plusDays(1),
                DeliveryTimeSlot.MORNING,
                customer.getDeliveryAddress());

        // Create order
        Order order = new Order(
                "ORD001",
                customer,
                delivery);

        // Add product to order
        OrderItem item = new OrderItem(product, 5);

        order.addItem(item);

        // Display test results
        System.out.println("\nADMIN ROLE: " + admin.getRole());

        System.out.println("\nCUSTOMER: " + customer.getFullName());

        System.out.println("\nPRODUCT DETAILS:");
        System.out.println(product);

        System.out.println("\nORDER DETAILS:");
        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Status: " + order.getStatus());

        System.out.println(
                "Product Total: LKR " + order.calculateProductTotal());

        System.out.println("\nDELIVERY DETAILS:");
        System.out.println(delivery.getDeliveryDetails());

        System.out.println("\n====================================");
        System.out.println("       CORE MODEL TEST PASSED");
        System.out.println("====================================");
    }
}
