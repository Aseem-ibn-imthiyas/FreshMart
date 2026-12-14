
package freshmart;

import freshmart.enums.Category;
import freshmart.enums.DeliveryTimeSlot;
//import freshmart.model.Admin;
import freshmart.model.Customer;
import freshmart.model.Delivery;
import freshmart.model.Invoice;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.model.Product;
import freshmart.service.BillingService;
import freshmart.util.InvoiceFormatter;

import java.math.BigDecimal;
import java.time.LocalDate;
//import java.util.List;

public class BillingServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    private static final BillingService billingService = new BillingService();

    private static Customer customer;

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("       FRESHMART BILLING TEST");
        System.out.println("====================================");

        customer = new Customer(
                "USR001",
                "aseem",
                "hashedPassword",
                "200012345678",
                "Test Customer",
                "0771234567",
                "Colombo, Sri Lanka",
                "customer@example.com");

        testSingleCategoryInvoice();
        testInvoiceCustomerDetails();
        testInvoiceLineDetails();
        testDiscountNotAppliedAtThreshold();
        testDiscountAppliedAboveThreshold();
        testCategorySpecificDiscount();
        testCategorySpecificTax();
        testMixedCategoryDeliveryFee();
        testMixedCategoryCalculation();
        testHistoricalProductPrice();
        testEmptyOrderRejected();
        testInvoiceFormatting();

        System.out.println("------------------------------------");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("------------------------------------");

        if (failed == 0) {
            System.out.println("ALL BILLING TESTS PASSED");
        } else {
            System.out.println("SOME BILLING TESTS FAILED");
        }

        System.out.println("====================================");
    }

    private static void testInvoiceFormatting() {

        Invoice invoice = generateSingleProductInvoice(
                "ORD016",
                Category.VEGETABLES,
                "500.00",
                5);

        String formattedInvoice = InvoiceFormatter.format(invoice);

        check(
                "Invoice formatter generates output",
                formattedInvoice.contains("FRESHMART GROCERY"));

        check(
                "Formatted invoice includes invoice ID",
                formattedInvoice.contains(invoice.getInvoiceId()));

        check(
                "Formatted invoice includes customer details",
                formattedInvoice.contains("Test Customer"));

        check(
                "Formatted invoice includes final amount",
                formattedInvoice.contains("FINAL AMOUNT"));

        check(
                "Formatted invoice includes currency",
                formattedInvoice.contains("LKR"));
    }

    private static Order createOrder(String orderId) {

        Delivery delivery = new Delivery(
                LocalDate.now().plusDays(1),
                DeliveryTimeSlot.MORNING,
                customer.getDeliveryAddress());

        return new Order(orderId, customer, delivery);
    }

    private static Product createProduct(
            String id,
            String name,
            Category category,
            String price,
            int stock) {

        return new Product(
                id,
                name,
                category,
                new BigDecimal(price),
                stock);
    }

    private static Invoice generateSingleProductInvoice(
            String orderId,
            Category category,
            String unitPrice,
            int quantity) {

        Order order = createOrder(orderId);

        Product product = createProduct(
                "PRD001",
                "Test Product",
                category,
                unitPrice,
                quantity + 10);

        order.addItem(new OrderItem(product, quantity));

        return billingService.generateInvoice(order);
    }

    private static void testSingleCategoryInvoice() {

        Invoice invoice = generateSingleProductInvoice(
                "ORD001",
                Category.VEGETABLES,
                "500.00",
                5);

        check(
                "Invoice generated successfully",
                invoice != null
                        && invoice.getInvoiceId().startsWith("INV-"));

        check(
                "Correct order ID assigned",
                invoice.getOrderId().equals("ORD001"));

        check(
                "Product total calculated correctly",
                invoice.getProductTotal().compareTo(
                        new BigDecimal("2500.00")) == 0);

        check(
                "Vegetable delivery fee calculated",
                invoice.getDeliveryFee().compareTo(
                        new BigDecimal("300.00")) == 0);
    }

    private static void testInvoiceCustomerDetails() {

        Invoice invoice = generateSingleProductInvoice(
                "ORD002",
                Category.VEGETABLES,
                "500.00",
                5);

        check(
                "Customer ID included",
                invoice.getCustomerId().equals("USR001"));

        check(
                "Customer name included",
                invoice.getCustomerName().equals("Test Customer"));

        check(
                "Contact number included",
                invoice.getContactNumber().equals("0771234567"));

        check(
                "Delivery address included",
                invoice.getDeliveryAddress().equals(
                        "Colombo, Sri Lanka"));
    }

    private static void testInvoiceLineDetails() {

        Invoice invoice = generateSingleProductInvoice(
                "ORD003",
                Category.VEGETABLES,
                "500.00",
                5);

        check(
                "Invoice line created",
                invoice.getInvoiceLines().size() == 1);

        check(
                "Invoice line quantity correct",
                invoice.getInvoiceLines().get(0).getQuantity() == 5);

        check(
                "Invoice line subtotal correct",
                invoice.getInvoiceLines().get(0).getSubtotal()
                        .compareTo(new BigDecimal("2500.00")) == 0);
    }

    private static void testDiscountNotAppliedAtThreshold() {

        // LKR 10,000 exactly must NOT receive a discount.
        Invoice invoice = generateSingleProductInvoice(
                "ORD004",
                Category.VEGETABLES,
                "500.00",
                20);

        check(
                "No discount at exactly LKR 10,000",
                invoice.getDiscountTotal().compareTo(
                        BigDecimal.ZERO.setScale(2)) == 0);

        check(
                "Full tax applied without discount",
                invoice.getTaxTotal().compareTo(
                        new BigDecimal("500.00")) == 0);
    }

    private static void testDiscountAppliedAboveThreshold() {

        // LKR 10,000.01 must qualify for discount.
        Invoice invoice = generateSingleProductInvoice(
                "ORD005",
                Category.VEGETABLES,
                "10000.01",
                1);

        check(
                "Discount applied above LKR 10,000",
                invoice.getDiscountTotal().compareTo(
                        new BigDecimal("500.00")) == 0);
    }

    private static void testCategorySpecificDiscount() {

        // Fruit discount rate = 5%.
        Invoice fruitInvoice = generateSingleProductInvoice(
                "ORD006",
                Category.FRUITS,
                "11000.00",
                1);

        check(
                "Fruit discount rate is 5%",
                fruitInvoice.getDiscountTotal().compareTo(
                        new BigDecimal("550.00")) == 0);

        // Dairy discount rate = 8%.
        Invoice dairyInvoice = generateSingleProductInvoice(
                "ORD007",
                Category.DAIRY,
                "11000.00",
                1);

        check(
                "Dairy discount rate is 8%",
                dairyInvoice.getDiscountTotal().compareTo(
                        new BigDecimal("880.00")) == 0);

        // Household discount rate = 10%.
        Invoice householdInvoice = generateSingleProductInvoice(
                "ORD008",
                Category.HOUSEHOLD_ESSENTIALS,
                "11000.00",
                1);

        check(
                "Household discount rate is 10%",
                householdInvoice.getDiscountTotal().compareTo(
                        new BigDecimal("1100.00")) == 0);
    }

    private static void testCategorySpecificTax() {

        Invoice fruitInvoice = generateSingleProductInvoice(
                "ORD009",
                Category.FRUITS,
                "11000.00",
                1);

        check(
                "Fruit tax calculated at 5%",
                fruitInvoice.getTaxTotal().compareTo(
                        new BigDecimal("522.50")) == 0);

        Invoice dairyInvoice = generateSingleProductInvoice(
                "ORD010",
                Category.DAIRY,
                "11000.00",
                1);

        check(
                "Dairy tax calculated at 8%",
                dairyInvoice.getTaxTotal().compareTo(
                        new BigDecimal("809.60")) == 0);

        Invoice householdInvoice = generateSingleProductInvoice(
                "ORD011",
                Category.HOUSEHOLD_ESSENTIALS,
                "11000.00",
                1);

        check(
                "Household tax calculated at 10%",
                householdInvoice.getTaxTotal().compareTo(
                        new BigDecimal("990.00")) == 0);
    }

    private static void testMixedCategoryDeliveryFee() {

        Order order = createOrder("ORD012");

        Product fruit = createProduct(
                "PRD001",
                "Apples",
                Category.FRUITS,
                "500.00",
                20);

        Product dairy = createProduct(
                "PRD002",
                "Milk",
                Category.DAIRY,
                "500.00",
                20);

        order.addItem(new OrderItem(fruit, 10));
        order.addItem(new OrderItem(dairy, 10));

        Invoice invoice = billingService.generateInvoice(order);

        check(
                "Highest category delivery fee applied once",
                invoice.getDeliveryFee().compareTo(
                        new BigDecimal("400.00")) == 0);
    }

    private static void testMixedCategoryCalculation() {

        Order order = createOrder("ORD013");

        Product fruit = createProduct(
                "PRD001",
                "Apples",
                Category.FRUITS,
                "500.00",
                20);

        Product dairy = createProduct(
                "PRD002",
                "Milk",
                Category.DAIRY,
                "500.00",
                20);

        order.addItem(new OrderItem(fruit, 12));
        order.addItem(new OrderItem(dairy, 10));

        Invoice invoice = billingService.generateInvoice(order);

        // Fruit subtotal = 6,000; discount = 300; tax = 285.
        // Dairy subtotal = 5,000; discount = 400; tax = 368.
        // Delivery fee = 400.
        // Final = 11,000 - 700 + 653 + 400 = 11,353.

        check(
                "Mixed category product total",
                invoice.getProductTotal().compareTo(
                        new BigDecimal("11000.00")) == 0);

        check(
                "Mixed category discount total",
                invoice.getDiscountTotal().compareTo(
                        new BigDecimal("700.00")) == 0);

        check(
                "Mixed category tax total",
                invoice.getTaxTotal().compareTo(
                        new BigDecimal("653.00")) == 0);

        check(
                "Mixed category final amount",
                invoice.getFinalAmount().compareTo(
                        new BigDecimal("11353.00")) == 0);

        check(
                "Separate category charges generated",
                invoice.getCategoryCharges().size() == 2);
    }

    private static void testHistoricalProductPrice() {

        Order order = createOrder("ORD014");

        Product product = createProduct(
                "PRD001",
                "Original Apples",
                Category.FRUITS,
                "500.00",
                20);

        order.addItem(new OrderItem(product, 5));

        // Change catalogue details after placing the order.
        product.updateDetails(
                "Updated Apples",
                Category.FRUITS,
                new BigDecimal("900.00"));

        Invoice invoice = billingService.generateInvoice(order);

        check(
                "Historical product name preserved",
                invoice.getInvoiceLines().get(0).getProductName()
                        .equals("Original Apples"));

        check(
                "Historical product price preserved",
                invoice.getInvoiceLines().get(0).getUnitPrice()
                        .compareTo(new BigDecimal("500.00")) == 0);

        check(
                "Historical product subtotal preserved",
                invoice.getProductTotal().compareTo(
                        new BigDecimal("2500.00")) == 0);
    }

    private static void testEmptyOrderRejected() {

        Order order = createOrder("ORD015");

        try {

            billingService.generateInvoice(order);

            check("Empty order rejected", false);

        } catch (IllegalArgumentException exception) {

            check("Empty order rejected", true);
        }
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
