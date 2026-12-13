
package freshmart;

import freshmart.model.Admin;
import freshmart.model.Customer;
import freshmart.service.AuthenticationService;
import freshmart.repository.CustomerRepository;
import freshmart.repository.CsvCustomerRepository;
import freshmart.util.PasswordUtil;

import freshmart.enums.Category;
import freshmart.model.Product;
import freshmart.repository.ProductRepository;
import freshmart.repository.CsvProductRepository;
import freshmart.service.ProductService;

import freshmart.service.InventoryService;
import java.util.Map;

import freshmart.enums.OrderStatus;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.repository.OrderRepository;
import freshmart.repository.CsvOrderRepository;
import freshmart.service.OrderService;
import freshmart.service.BillingService;
import freshmart.model.Invoice;
import freshmart.util.InvoiceFormatter;

import freshmart.enums.DeliveryTimeSlot;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;

import java.math.BigDecimal;
import java.util.List;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.UUID;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static AuthenticationService authenticationService;
    private static Admin admin;

    // Administrator credentials for initial development.
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "Admin@123";

    private static ProductService productService;
    private static InventoryService inventoryService;
    private static OrderService orderService;
    private static BillingService billingService;
    private static CustomerRepository customerRepository;

    private static String readOptionalOrCurrent(
        String prompt,
        String currentValue) {

    System.out.print(prompt);

    String value = scanner.nextLine().trim();

    return value.isEmpty() ? currentValue : value;
}

    public static void main(String[] args) {

        displayWelcome();

        try {

            initialiseApplication();
            mainMenu();

        } catch (IOException exception) {

            System.out.println(
                    "\nSystem initialisation failed: "
                            + exception.getMessage());

        } finally {

            scanner.close();
        }
    }

    // Initialise application repositories and authentication.
    private static void initialiseApplication() throws IOException {

        Files.createDirectories(Path.of("data"));

        customerRepository = new CsvCustomerRepository(
                Path.of("data", "customers.csv"));

        authenticationService = new AuthenticationService(customerRepository);

        ProductRepository productRepository = new CsvProductRepository(
                Path.of("data", "products.csv"));

        productService = new ProductService(productRepository);
        inventoryService = new InventoryService(productRepository);
    
        OrderRepository orderRepository = new CsvOrderRepository(
                Path.of("data", "orders.csv"),
                customerRepository);

        orderService = new OrderService(
                orderRepository,
                productRepository);

        billingService = new BillingService();

        admin = new Admin(
                "ADM001",
                "ADM001",
                ADMIN_USERNAME,
                PasswordUtil.hashPassword(ADMIN_PASSWORD));

        System.out.println("\nSystem initialised successfully.");
    }

    // Display application welcome screen.
    private static void displayWelcome() {

        System.out.println("\n");
        System.out.println("========================================");
        System.out.println("           FRESHMART GROCERY");
        System.out.println("========================================");
        System.out.println("       Your Freshness, Our Priority");
        System.out.println("========================================");
    }

    // Main application navigation.
    private static void mainMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("               MAIN MENU");
            System.out.println("========================================");
            System.out.println("1. ADMIN");
            System.out.println("2. CUSTOMER");
            System.out.println("3. EXIT");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 3);

            switch (choice) {

                case 1:
                    adminLogin();
                    break;

                case 2:
                    customerMenu();
                    break;

                case 3:
                    running = false;
                    System.out.println(
                            "\nThank you for using FreshMart!");
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }

    // Administrator login.
    private static void adminLogin() {

        System.out.println("\n========================================");
        System.out.println("               ADMIN LOGIN");
        System.out.println("========================================");

        String username = readRequired("Username: ");
        String password = readRequired("Password: ");

        Admin authenticatedAdmin = authenticationService.authenticateAdmin(
                admin,
                username,
                password);

        if (authenticatedAdmin == null) {

            System.out.println(
                    "\nInvalid administrator username or password.");

            return;
        }

        System.out.println(
                "\nAdministrator login successful!");

        adminDashboard(authenticatedAdmin);
    }

    // Customer registration and login navigation.
    private static void customerMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("             CUSTOMER MENU");
            System.out.println("========================================");
            System.out.println("1. Customer Registration");
            System.out.println("2. Customer Login");
            System.out.println("3. Back to Main Menu");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 3);

            switch (choice) {

                case 1:
                    customerRegistration();
                    break;

                case 2:
                    customerLogin();
                    break;

                case 3:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }

    // Register a new customer.
    private static void customerRegistration() {

        System.out.println("\n========================================");
        System.out.println("          CUSTOMER REGISTRATION");
        System.out.println("========================================");

        String username = readRequired("Username: ");
        String password = readRequired("Password: ");
        String nic = readRequired("NIC Number: ");
        String fullName = readRequired("Full Name: ");
        String contactNumber = readRequired("Contact Number: ");
        String deliveryAddress = readRequired("Delivery Address: ");
        String email = readRequired("Email Address: ");

        String userId = generateCustomerId();

        try {

            Customer customer = authenticationService.registerCustomer(
                    userId,
                    username,
                    password,
                    nic,
                    fullName,
                    contactNumber,
                    deliveryAddress,
                    email);

            System.out.println("\n========================================");
            System.out.println("       REGISTRATION SUCCESSFUL");
            System.out.println("========================================");
            System.out.println("Customer ID : " + customer.getUserId());
            System.out.println("Username    : " + customer.getUsername());
            System.out.println("Full Name   : " + customer.getFullName());
            System.out.println("Email       : " + customer.getEmail());
            System.out.println("========================================");

            System.out.println(
                    "You can now log in using your username and password.");

        } catch (IllegalArgumentException | IllegalStateException exception) {

            System.out.println(
                    "\nRegistration failed: " + exception.getMessage());

        } catch (IOException exception) {

            System.out.println(
                    "\nUnable to save customer: " + exception.getMessage());
        }
    }

    // Customer login.
    private static void customerLogin() {

        System.out.println("\n========================================");
        System.out.println("              CUSTOMER LOGIN");
        System.out.println("========================================");

        String username = readRequired("Username: ");
        String password = readRequired("Password: ");

        Customer authenticatedCustomer = authenticationService.authenticateCustomer(
                username,
                password);

        if (authenticatedCustomer == null) {

            System.out.println(
                    "\nInvalid customer username or password.");

            return;
        }

        System.out.println(
                "\nWelcome, " + authenticatedCustomer.getFullName() + "!");

        customerDashboard(authenticatedCustomer);
    }

    // Administrator dashboard placeholder.
    
    private static void adminDashboard(Admin authenticatedAdmin) {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("             ADMIN DASHBOARD");
            System.out.println("========================================");
            System.out.println("Administrator: " + authenticatedAdmin.getUsername());
            System.out.println("----------------------------------------");
            System.out.println("1. Product Management");
            System.out.println("2. Inventory Management");
            System.out.println("3. Order Management");
            System.out.println("4. Customer Management");
            System.out.println("5. Logout");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 5);

            switch (choice) {

                case 1:
                    productManagementMenu();
                    break;

                case 2:
                    inventoryManagementMenu();
                    break;

                case 3:
                    orderManagementMenu();
                    break;

                case 4:
                    customerManagementMenu();
                    break;

                case 5:
                    running = false;
                    System.out.println("\nAdministrator logged out successfully.");
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }


    private static void productManagementMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("           PRODUCT MANAGEMENT");
            System.out.println("========================================");
            System.out.println("1. Add Product");
            System.out.println("2. View All Products");
            System.out.println("3. Search Product");
            System.out.println("4. Update Product Details");
            System.out.println("5. Update Stock Quantity");
            System.out.println("6. Remove Product");
            System.out.println("7. Back to Admin Dashboard");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 7);

            switch (choice) {

                case 1:
                    addProduct();
                    break;

                case 2:
                    viewAllProducts();
                    break;

                case 3:
                    searchProduct();
                    break;

                case 4:
                    updateProductDetails();
                    break;

                case 5:
                    updateProductStock();
                    break;

                case 6:
                    removeProduct();
                    break;

                case 7:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }


    private static void addProduct() {

        System.out.println("\n========================================");
        System.out.println("                ADD PRODUCT");
        System.out.println("========================================");

        String productId = readRequired("Product ID: ");
        String productName = readRequired("Product Name: ");

        Category category = selectCategory();

        if (category == null) {
            return;
        }

        BigDecimal unitPrice = readPositivePrice("Unit Price (LKR): ");
        int stockQuantity = readNonNegativeInteger("Stock Quantity: ");

        try {

            Product product = productService.addProduct(
                    productId,
                    productName,
                    category,
                    unitPrice,
                    stockQuantity);

            System.out.println("\nProduct added successfully!");
            displayProduct(product);

        } catch (IllegalArgumentException exception) {

            System.out.println("\nUnable to add product: "
                    + exception.getMessage());

        } catch (IOException exception) {

            System.out.println("\nUnable to save product: "
                    + exception.getMessage());
        }
    }


    private static void viewAllProducts() {

        System.out.println("\n========================================");
        System.out.println("              ALL PRODUCTS");
        System.out.println("========================================");

        List<Product> products = productService.getAllProducts();

        displayProducts(products);
    }


    private static void searchProduct() {

        System.out.println("\n========================================");
        System.out.println("              SEARCH PRODUCT");
        System.out.println("========================================");

        System.out.println("1. Search by Product ID");
        System.out.println("2. Search by Product Name");

        int choice = readChoice("Select an option: ", 1, 2);

        if (choice == 1) {

            String productId = readRequired("Enter Product ID: ");

            Product product = productService.findProductById(productId);

            if (product == null) {

                System.out.println("\nProduct not found.");

            } else {

                displayProduct(product);
            }

        } else {

            String productName = readRequired("Enter Product Name: ");

            List<Product> results = productService.searchProductsByName(productName);

            displayProducts(results);
        }
    }


    private static void updateProductDetails() {

        System.out.println("\n========================================");
        System.out.println("          UPDATE PRODUCT DETAILS");
        System.out.println("========================================");

        String productId = readRequired("Enter Product ID: ");

        Product existingProduct = productService.findProductById(productId);

        if (existingProduct == null) {

            System.out.println("\nProduct not found.");
            return;
        }

        System.out.println("\nCurrent Product Details:");
        displayProduct(existingProduct);

        System.out.println("\nEnter Updated Details:");

        String productName = readRequired("New Product Name: ");

        Category category = selectCategory();

        if (category == null) {
            return;
        }

        BigDecimal unitPrice = readPositivePrice("New Unit Price (LKR): ");

        try {

            boolean updated = productService.updateProductDetails(
                    productId,
                    productName,
                    category,
                    unitPrice);

            if (updated) {
                System.out.println("\nProduct details updated successfully!");
                displayProduct(productService.findProductById(productId));
            } else {
                System.out.println("\nProduct update failed.");
            }

        } catch (IllegalArgumentException exception) {

            System.out.println("\nUnable to update product: "
                    + exception.getMessage());

        } catch (IOException exception) {

            System.out.println("\nUnable to save changes: "
                    + exception.getMessage());
        }
    }


    private static void updateProductStock() {

        System.out.println("\n========================================");
        System.out.println("          UPDATE PRODUCT STOCK");
        System.out.println("========================================");

        String productId = readRequired("Enter Product ID: ");

        Product product = productService.findProductById(productId);

        if (product == null) {

            System.out.println("\nProduct not found.");
            return;
        }

        System.out.println("\nCurrent Stock: " + product.getStockQuantity());
        System.out.println("Current Status: " + product.getStockStatus());

        int newQuantity = readNonNegativeInteger("Enter New Stock Quantity: ");

        try {

            boolean updated = productService.updateStock(productId, newQuantity);

            if (updated) {

                System.out.println("\nStock updated successfully!");

                displayProduct(productService.findProductById(productId));

            } else {

                System.out.println("\nStock update failed.");
            }

        } catch (IllegalArgumentException exception) {

            System.out.println("\nUnable to update stock: "
                    + exception.getMessage());

        } catch (IOException exception) {

            System.out.println("\nUnable to save stock changes: "
                    + exception.getMessage());
        }
    }


    private static void removeProduct() {

        System.out.println("\n========================================");
        System.out.println("             REMOVE PRODUCT");
        System.out.println("========================================");

        String productId = readRequired("Enter Product ID: ");

        Product product = productService.findProductById(productId);

        if (product == null) {

            System.out.println("\nProduct not found.");
            return;
        }

        System.out.println("\nProduct to Remove:");
        displayProduct(product);

        System.out.print("\nAre you sure you want to remove this product? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {

            System.out.println("\nProduct removal cancelled.");
            return;
        }

        try {

            boolean removed = productService.removeProduct(productId);

            if (removed) {

                System.out.println("\nProduct removed successfully!");

            } else {

                System.out.println("\nProduct removal failed.");
            }

        } catch (IOException exception) {

            System.out.println("\nUnable to remove product: "
                    + exception.getMessage());
        }
    }


    private static Category selectCategory() {

        System.out.println("\nAvailable Categories:");

        Category[] categories = Category.values();

        for (int i = 0; i < categories.length; i++) {

            System.out.println(
                    (i + 1) + ". " + categories[i].getDisplayName());
        }

        System.out.println((categories.length + 1) + ". Cancel");

        int choice = readChoice(
                "Select Category: ",
                1,
                categories.length + 1);

        if (choice == categories.length + 1) {
            return null;
        }

        return categories[choice - 1];
    }


    private static void displayProducts(List<Product> products) {

        if (products == null || products.isEmpty()) {

            System.out.println("\nNo products found.");
            return;
        }

        System.out.println("\n--------------------------------------------------------------------------------");
        System.out.printf(
                "%-12s %-23s %-23s %12s %10s %15s%n",
                "Product ID",
                "Product Name",
                "Category",
                "Price (LKR)",
                "Quantity",
                "Stock Status");
        System.out.println("--------------------------------------------------------------------------------");

        for (Product product : products) {

            System.out.printf(
                    "%-12s %-23s %-23s %12s %10d %15s%n",
                    product.getProductId(),
                    shortenText(product.getProductName(), 23),
                    product.getCategory().getDisplayName(),
                    product.getUnitPrice().toPlainString(),
                    product.getStockQuantity(),
                    product.getStockStatus());
        }

        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Total Products: " + products.size());
    }


    private static void displayProduct(Product product) {

        if (product == null) {
            System.out.println("\nProduct not found.");
            return;
        }

        System.out.println("----------------------------------------");
        System.out.println("Product ID    : " + product.getProductId());
        System.out.println("Product Name  : " + product.getProductName());
        System.out.println("Category      : " + product.getCategory().getDisplayName());
        System.out.println("Unit Price    : LKR " + product.getUnitPrice());
        System.out.println("Stock Quantity: " + product.getStockQuantity());
        System.out.println("Stock Status  : " + product.getStockStatus());
        System.out.println("----------------------------------------");
    }


    private static String shortenText(String value, int maxLength) {

        if (value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength - 3) + "...";
    }


    private static BigDecimal readPositivePrice(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {

                BigDecimal price = new BigDecimal(input);

                if (price.compareTo(BigDecimal.ZERO) > 0) {
                    return price;
                }

            } catch (NumberFormatException ignored) {
                // Show validation message below.
            }

            System.out.println("Enter a valid price greater than zero.");
        }
    }


    private static int readNonNegativeInteger(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {

                int quantity = Integer.parseInt(input);

                if (quantity >= 0) {
                    return quantity;
                }

            } catch (NumberFormatException ignored) {
                // Show validation message below.
            }

            System.out.println("Enter a valid non-negative whole number.");
        }
    }


    private static void inventoryManagementMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("          INVENTORY MANAGEMENT");
            System.out.println("========================================");
            System.out.println("1. View Complete Inventory");
            System.out.println("2. View Inventory by Category");
            System.out.println("3. View Low Stock Products");
            System.out.println("4. View Out of Stock Products");
            System.out.println("5. View Available Products");
            System.out.println("6. View Inventory Valuation");
            System.out.println("7. View Stock Summary");
            System.out.println("8. Back to Admin Dashboard");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 8);

            switch (choice) {

                case 1:
                    viewCompleteInventory();
                    break;

                case 2:
                    viewInventoryByCategory();
                    break;

                case 3:
                    viewLowStockInventory();
                    break;

                case 4:
                    viewOutOfStockInventory();
                    break;

                case 5:
                    viewAvailableInventory();
                    break;

                case 6:
                    viewInventoryValuation();
                    break;

                case 7:
                    viewStockSummary();
                    break;

                case 8:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }


    private static void viewCompleteInventory() {

        System.out.println("\n========================================");
        System.out.println("           COMPLETE INVENTORY");
        System.out.println("========================================");

        List<Product> products = inventoryService.getInventoryOverview();

        displayProducts(products);

        System.out.println(
                "Total Stock Quantity: "
                        + inventoryService.getTotalStockQuantity());
    }


    private static void viewInventoryByCategory() {

        System.out.println("\n========================================");
        System.out.println("          INVENTORY BY CATEGORY");
        System.out.println("========================================");

        Category category = selectCategory();

        if (category == null) {
            System.out.println("\nCategory selection cancelled.");
            return;
        }

        List<Product> products = inventoryService.getInventoryByCategory(category);

        System.out.println("\nCategory: " + category.getDisplayName());

        displayProducts(products);

        System.out.println(
                "Product Count: "
                        + inventoryService.getProductCountByCategory(category));

        System.out.println(
                "Total Stock: "
                        + inventoryService.getStockQuantityByCategory()
                                .getOrDefault(category, 0L));
    }


    private static void viewLowStockInventory() {

        System.out.println("\n========================================");
        System.out.println("           LOW STOCK PRODUCTS");
        System.out.println("========================================");

        List<Product> products = inventoryService.getLowStockProducts();

        displayProducts(products);

        System.out.println(
                "Low Stock Product Count: " + products.size());
    }


    private static void viewOutOfStockInventory() {

        System.out.println("\n========================================");
        System.out.println("         OUT OF STOCK PRODUCTS");
        System.out.println("========================================");

        List<Product> products = inventoryService.getOutOfStockProducts();

        displayProducts(products);

        System.out.println(
                "Out of Stock Product Count: " + products.size());
    }


    private static void viewAvailableInventory() {

        System.out.println("\n========================================");
        System.out.println("           AVAILABLE PRODUCTS");
        System.out.println("========================================");

        List<Product> products = inventoryService.getAvailableProducts();

        displayProducts(products);

        System.out.println(
                "Available Product Count: " + products.size());
    }


    private static void viewInventoryValuation() {

        System.out.println("\n========================================");
        System.out.println("          INVENTORY VALUATION");
        System.out.println("========================================");

        Map<Category, BigDecimal> categoryValues = inventoryService.getInventoryValueByCategory();

        Map<Category, Long> categoryQuantities = inventoryService.getStockQuantityByCategory();

        for (Category category : Category.values()) {

            BigDecimal value = categoryValues.getOrDefault(
                    category,
                    BigDecimal.ZERO);

            long quantity = categoryQuantities.getOrDefault(
                    category,
                    0L);

            System.out.println("\nCategory: " + category.getDisplayName());

            System.out.println("Stock Quantity: " + quantity);

            System.out.println(
                    "Inventory Value: LKR "
                            + value.setScale(2, java.math.RoundingMode.HALF_UP));
        }

        System.out.println("\n----------------------------------------");

        System.out.println(
                "TOTAL INVENTORY VALUE: LKR "
                        + inventoryService.getTotalInventoryValue()
                                .setScale(2, java.math.RoundingMode.HALF_UP));

        System.out.println("========================================");
    }


    private static void viewStockSummary() {

        System.out.println("\n========================================");
        System.out.println("             STOCK SUMMARY");
        System.out.println("========================================");

        long totalProducts = inventoryService.getInventoryOverview().size();

        long inStock = inventoryService.getProductCountByStatus(
                freshmart.enums.StockStatus.IN_STOCK);

        long lowStock = inventoryService.getProductCountByStatus(
                freshmart.enums.StockStatus.LOW_STOCK);

        long outOfStock = inventoryService.getProductCountByStatus(
                freshmart.enums.StockStatus.OUT_OF_STOCK);

        System.out.println("Total Products       : " + totalProducts);

        System.out.println("Available Products   : " + inStock);

        System.out.println("Low Stock Products   : " + lowStock);

        System.out.println("Out of Stock Products: " + outOfStock);

        System.out.println("----------------------------------------");

        System.out.println(
                "Total Stock Quantity : "
                        + inventoryService.getTotalStockQuantity());

        System.out.println(
                "Total Inventory Value: LKR "
                        + inventoryService.getTotalInventoryValue()
                                .setScale(2, java.math.RoundingMode.HALF_UP));

        System.out.println("========================================");

        System.out.println("\nCATEGORY-WISE STOCK QUANTITY");

        Map<Category, Long> quantities = inventoryService.getStockQuantityByCategory();

        for (Category category : Category.values()) {

            System.out.printf(
                    "%-25s : %d%n",
                    category.getDisplayName(),
                    quantities.getOrDefault(category, 0L));
        }
    }


    private static void orderManagementMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("           ORDER MANAGEMENT");
            System.out.println("========================================");
            System.out.println("1. View All Orders");
            System.out.println("2. Search Order by ID");
            System.out.println("3. View Orders by Customer");
            System.out.println("4. View Orders by Status");
            System.out.println("5. Update Order Status");
            System.out.println("6. View Order Details");
            System.out.println("7. Back to Admin Dashboard");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 7);

            switch (choice) {

                case 1:
                    viewAllOrders();
                    break;

                case 2:
                    searchOrderById();
                    break;

                case 3:
                    viewOrdersByCustomer();
                    break;

                case 4:
                    viewOrdersByStatus();
                    break;

                case 5:
                    updateOrderStatus();
                    break;

                case 6:
                    viewOrderDetails();
                    break;

                case 7:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }

    // View every order in the system.
    private static void viewAllOrders() {

        System.out.println("\n========================================");
        System.out.println("                ALL ORDERS");
        System.out.println("========================================");

        List<Order> orders = orderService.getAllOrders();

        displayOrders(orders);
    }

    // Search for an order using its unique ID.
    private static void searchOrderById() {

        System.out.println("\n========================================");
        System.out.println("             SEARCH ORDER");
        System.out.println("========================================");

        String orderId = readRequired("Enter Order ID: ");

        Order order = orderService.findOrderById(orderId);

        if (order == null) {

            System.out.println("\nOrder not found.");
            return;
        }

        displayOrderSummary(order);
    }

    // View orders belonging to a particular customer.
    private static void viewOrdersByCustomer() {

        System.out.println("\n========================================");
        System.out.println("          ORDERS BY CUSTOMER");
        System.out.println("========================================");

        String customerId = readRequired("Enter Customer ID: ");

        List<Order> orders = orderService.getCustomerOrders(customerId);

        if (orders.isEmpty()) {

            System.out.println("\nNo orders found for this customer.");
            return;
        }

        System.out.println("\nCustomer ID: " + customerId);

        displayOrders(orders);
    }

    // Filter orders using their current status.
    private static void viewOrdersByStatus() {

        System.out.println("\n========================================");
        System.out.println("           ORDERS BY STATUS");
        System.out.println("========================================");

        OrderStatus selectedStatus = selectOrderStatus();

        if (selectedStatus == null) {
            return;
        }

        List<Order> filteredOrders = orderService.getAllOrders()
                .stream()
                .filter(order -> order.getStatus() == selectedStatus)
                .toList();

        System.out.println("\nSelected Status: " + selectedStatus);

        displayOrders(filteredOrders);
    }

    // Update the status of an existing order.
    private static void updateOrderStatus() {

        System.out.println("\n========================================");
        System.out.println("          UPDATE ORDER STATUS");
        System.out.println("========================================");

        String orderId = readRequired("Enter Order ID: ");

        Order order = orderService.findOrderById(orderId);

        if (order == null) {

            System.out.println("\nOrder not found.");
            return;
        }

        System.out.println("\nCurrent Order Information:");

        displayOrderSummary(order);

        System.out.println("\nAvailable Statuses:");

        OrderStatus newStatus = selectOrderStatus();

        if (newStatus == null) {
            System.out.println("\nStatus update cancelled.");
            return;
        }

        if (newStatus == order.getStatus()) {

            System.out.println("\nOrder already has this status.");
            return;
        }

        System.out.println("\nChange order status from "
                + order.getStatus() + " to " + newStatus + "?");

        System.out.print("Confirm update? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {

            System.out.println("\nStatus update cancelled.");
            return;
        }

        try {

            boolean updated = orderService.updateOrderStatus(
                    orderId,
                    newStatus);

            if (updated) {

                System.out.println("\nOrder status updated successfully!");

                Order updatedOrder = orderService.findOrderById(orderId);

                System.out.println("New Status: " + updatedOrder.getStatus());

            } else {

                System.out.println("\nOrder status update failed.");
            }

        } catch (IllegalArgumentException | IllegalStateException exception) {

            System.out.println("\nUnable to update order status: "
                    + exception.getMessage());

        } catch (IOException exception) {

            System.out.println("\nUnable to save order status: "
                    + exception.getMessage());
        }
    }

    // Select an order status.
    private static OrderStatus selectOrderStatus() {

        OrderStatus[] statuses = OrderStatus.values();

        System.out.println("\nAvailable Order Statuses:");

        for (int i = 0; i < statuses.length; i++) {

            System.out.println((i + 1) + ". " + statuses[i]);
        }

        System.out.println((statuses.length + 1) + ". Cancel");

        int choice = readChoice(
                "Select Status: ",
                1,
                statuses.length + 1);

        if (choice == statuses.length + 1) {
            return null;
        }

        return statuses[choice - 1];
    }

    // Display complete details for an order.
    private static void viewOrderDetails() {

        System.out.println("\n========================================");
        System.out.println("            ORDER DETAILS");
        System.out.println("========================================");

        String orderId = readRequired("Enter Order ID: ");

        Order order = orderService.findOrderById(orderId);

        if (order == null) {

            System.out.println("\nOrder not found.");
            return;
        }

        displayOrderSummary(order);

        // Generate and display the invoice.
        try {

            Invoice invoice = billingService.generateInvoice(order);

            System.out.println("\n========================================");
            System.out.println("             ORDER INVOICE");
            System.out.println("========================================");

            System.out.println(InvoiceFormatter.format(invoice));

        } catch (IllegalArgumentException | IllegalStateException exception) {

            System.out.println("\nUnable to generate invoice: "
                    + exception.getMessage());
        }
    }

    // Display a collection of orders.
    private static void displayOrders(List<Order> orders) {

        if (orders == null || orders.isEmpty()) {

            System.out.println("\nNo orders found.");
            return;
        }

        System.out.println("\n--------------------------------------------------------------------------------");
        System.out.printf(
                "%-18s %-22s %-22s %-20s%n",
                "Order ID",
                "Customer",
                "Order Date",
                "Order Status");
        System.out.println("--------------------------------------------------------------------------------");

        for (Order order : orders) {

            System.out.printf(
                    "%-18s %-22s %-22s %-20s%n",
                    shortenText(order.getOrderId(), 18),
                    shortenText(order.getCustomer().getFullName(), 22),
                    order.getOrderDate().toLocalDate(),
                    order.getStatus());
        }

        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("Total Orders: " + orders.size());
    }

    // Display an individual order's information.
    private static void displayOrderSummary(Order order) {

        if (order == null) {

            System.out.println("\nOrder not found.");
            return;
        }

        System.out.println("\n========================================");
        System.out.println("             ORDER INFORMATION");
        System.out.println("========================================");

        System.out.println("Order ID       : " + order.getOrderId());
        System.out.println("Order Date     : " + order.getOrderDate());
        System.out.println("Order Status   : " + order.getStatus());

        System.out.println("\nCUSTOMER INFORMATION");

        System.out.println("Customer ID    : "
                + order.getCustomer().getUserId());

        System.out.println("Customer Name  : "
                + order.getCustomer().getFullName());

        System.out.println("Contact Number : "
                + order.getCustomer().getContactNumber());

        System.out.println("Email          : "
                + order.getCustomer().getEmail());

        System.out.println("\nDELIVERY INFORMATION");

        System.out.println(order.getDelivery().getDeliveryDetails());

        System.out.println("\nORDER ITEMS");

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf(
                "%-12s %-25s %-22s %10s %10s %14s%n",
                "Product ID",
                "Product Name",
                "Category",
                "Unit Price",
                "Quantity",
                "Subtotal");
        System.out.println("--------------------------------------------------------------------------------");

        for (OrderItem item : order.getOrderItems()) {

            System.out.printf(
                    "%-12s %-25s %-22s %10s %10d %14s%n",
                    item.getProductId(),
                    shortenText(item.getProductName(), 25),
                    item.getCategory().getDisplayName(),
                    item.getUnitPrice().toPlainString(),
                    item.getQuantity(),
                    item.getSubtotal().toPlainString());
        }

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("Product Total : LKR "
                + orderService.calculateProductTotal(order)
                        .setScale(2, java.math.RoundingMode.HALF_UP));

        System.out.println("Delivery Fee  : LKR "
                + orderService.calculateDeliveryFee(order)
                        .setScale(2, java.math.RoundingMode.HALF_UP));

        System.out.println("========================================");
    }

    // Admin customer management navigation.
    private static void customerManagementMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("          CUSTOMER MANAGEMENT");
            System.out.println("========================================");
            System.out.println("1. View All Customers");
            System.out.println("2. Search Customer by ID");
            System.out.println("3. Search Customer by NIC");
            System.out.println("4. Search Customer by Email");
            System.out.println("5. View Customer Details");
            System.out.println("6. View Customer Order History");
            System.out.println("7. Back to Admin Dashboard");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 7);

            switch (choice) {

                case 1:
                    viewAllCustomers();
                    break;

                case 2:
                    searchCustomerById();
                    break;

                case 3:
                    searchCustomerByNIC();
                    break;

                case 4:
                    searchCustomerByEmail();
                    break;

                case 5:
                    viewCustomerDetails();
                    break;

                case 6:
                    viewCustomerOrderHistory();
                    break;

                case 7:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }

    // Display all registered customers.
    private static void viewAllCustomers() {

        System.out.println("\n========================================");
        System.out.println("            REGISTERED CUSTOMERS");
        System.out.println("========================================");

        List<Customer> customers = customerRepository.findAll();

        displayCustomers(customers);
    }

    // Search a customer using their unique customer ID.
    private static void searchCustomerById() {

        System.out.println("\n========================================");
        System.out.println("          SEARCH CUSTOMER BY ID");
        System.out.println("========================================");

        String customerId = readRequired("Enter Customer ID: ");

        Customer customer = customerRepository.findByUserId(customerId);

        if (customer == null) {

            System.out.println("\nCustomer not found.");
            return;
        }

        displayCustomerDetails(customer);
    }

    // Search a customer using their NIC number.
    private static void searchCustomerByNIC() {

        System.out.println("\n========================================");
        System.out.println("          SEARCH CUSTOMER BY NIC");
        System.out.println("========================================");

        String nic = readRequired("Enter NIC Number: ");

        Customer customer = customerRepository.findByNIC(nic);

        if (customer == null) {

            System.out.println("\nCustomer not found.");
            return;
        }

        displayCustomerDetails(customer);
    }

    // Search a customer using their email address.
    private static void searchCustomerByEmail() {

        System.out.println("\n========================================");
        System.out.println("         SEARCH CUSTOMER BY EMAIL");
        System.out.println("========================================");

        String email = readRequired("Enter Email Address: ");

        Customer customer = customerRepository.findByEmail(email);

        if (customer == null) {

            System.out.println("\nCustomer not found.");
            return;
        }

        displayCustomerDetails(customer);
    }

    // Display complete information for a selected customer.
    private static void viewCustomerDetails() {

        System.out.println("\n========================================");
        System.out.println("           CUSTOMER DETAILS");
        System.out.println("========================================");

        String customerId = readRequired("Enter Customer ID: ");

        Customer customer = customerRepository.findByUserId(customerId);

        if (customer == null) {

            System.out.println("\nCustomer not found.");
            return;
        }

        displayCustomerDetails(customer);
    }

    // View the order history of a selected customer.
    private static void viewCustomerOrderHistory() {

        System.out.println("\n========================================");
        System.out.println("         CUSTOMER ORDER HISTORY");
        System.out.println("========================================");

        String customerId = readRequired("Enter Customer ID: ");

        Customer customer = customerRepository.findByUserId(customerId);

        if (customer == null) {

            System.out.println("\nCustomer not found.");
            return;
        }

        System.out.println("\nCustomer: " + customer.getFullName());
        System.out.println("Customer ID: " + customer.getUserId());

        List<Order> orders = orderService.getCustomerOrders(
                customer.getUserId());

        if (orders.isEmpty()) {

            System.out.println("\nThis customer has not placed any orders.");
            return;
        }

        displayOrders(orders);

        System.out.println("\nTotal Orders: " + orders.size());
    }

    // Display a collection of registered customers.
    private static void displayCustomers(List<Customer> customers) {

        if (customers == null || customers.isEmpty()) {

            System.out.println("\nNo registered customers found.");
            return;
        }

        System.out.println(
                "\n---------------------------------------------------------------------------------------------");

        System.out.printf(
                "%-15s %-22s %-18s %-15s %-28s%n",
                "Customer ID",
                "Full Name",
                "NIC",
                "Contact",
                "Email");

        System.out.println(
                "---------------------------------------------------------------------------------------------");

        for (Customer customer : customers) {

            System.out.printf(
                    "%-15s %-22s %-18s %-15s %-28s%n",
                    shortenText(customer.getUserId(), 15),
                    shortenText(customer.getFullName(), 22),
                    customer.getNic(),
                    customer.getContactNumber(),
                    shortenText(customer.getEmail(), 28));
        }

        System.out.println(
                "---------------------------------------------------------------------------------------------");

        System.out.println("Total Registered Customers: " + customers.size());
    }

    // Display an individual customer's information.
    private static void displayCustomerDetails(Customer customer) {

        if (customer == null) {

            System.out.println("\nCustomer not found.");
            return;
        }

        System.out.println("\n========================================");
        System.out.println("          CUSTOMER INFORMATION");
        System.out.println("========================================");

        System.out.println("Customer ID     : " + customer.getUserId());
        System.out.println("Username        : " + customer.getUsername());
        System.out.println("Full Name       : " + customer.getFullName());
        System.out.println("NIC Number      : " + customer.getNic());
        System.out.println("Contact Number  : " + customer.getContactNumber());
        System.out.println("Email Address   : " + customer.getEmail());
        System.out.println("Delivery Address: " + customer.getDeliveryAddress());

        System.out.println("========================================");

        long totalOrders = orderService.getCustomerOrders(
                customer.getUserId()).size();

        System.out.println("Total Orders    : " + totalOrders);

        System.out.println("========================================");
    }



    // Customer dashboard placeholder.
    private static void customerDashboard(Customer authenticatedCustomer) {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("           CUSTOMER DASHBOARD");
            System.out.println("========================================");
            System.out.println("Welcome, " + authenticatedCustomer.getFullName());
            System.out.println("----------------------------------------");
            System.out.println("1. Browse All Products");
            System.out.println("2. Browse Products by Category");
            System.out.println("3. Search Products");
            System.out.println("4. Place Order");
            System.out.println("5. View Order History");
            System.out.println("6. View Order Details & Invoice");
            System.out.println("7. Cancel Order");
            System.out.println("8. Manage Account");
            System.out.println("9. Logout");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 9);

            switch (choice) {

                case 1:
                    customerBrowseAllProducts();
                    break;

                case 2:
                    customerBrowseByCategory();
                    break;

                case 3:
                    customerSearchProducts();
                    break;

                case 4:
                    customerPlaceOrder(authenticatedCustomer);
                    break;

                case 5:
                    customerViewOrderHistory(authenticatedCustomer);
                    break;

                case 6:
                    customerViewOrderDetails(authenticatedCustomer);
                    break;

                case 7:
                    customerCancelOrder(authenticatedCustomer);
                    break;

                case 8:
                    customerAccountManagementMenu(authenticatedCustomer);
                    break;

                case 9:
                    running = false;
                    System.out.println("\nCustomer logged out successfully.");
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }
    
    // Display all products to customers.
    private static void customerBrowseAllProducts() {

        System.out.println("\n========================================");
        System.out.println("             ALL PRODUCTS");
        System.out.println("========================================");

        List<Product> products = productService.getAllProducts();

        displayProducts(products);

        System.out.println("\nStock information:");

        System.out.println("IN_STOCK     : Available for ordering");
        System.out.println("LOW_STOCK    : Not currently orderable");
        System.out.println("OUT_OF_STOCK : Currently unavailable");
    }

    // Display products belonging to a selected category.
    private static void customerBrowseByCategory() {

        System.out.println("\n========================================");
        System.out.println("          BROWSE BY CATEGORY");
        System.out.println("========================================");

        Category category = selectCategory();

        if (category == null) {

            System.out.println("\nCategory browsing cancelled.");
            return;
        }

        List<Product> products = productService.getProductsByCategory(category);

        System.out.println("\nCategory: " + category.getDisplayName());

        displayProducts(products);
    }

    // Search products using their ID or name.
    private static void customerSearchProducts() {

        System.out.println("\n========================================");
        System.out.println("             SEARCH PRODUCTS");
        System.out.println("========================================");

        System.out.println("1. Search by Product ID");
        System.out.println("2. Search by Product Name");
        System.out.println("3. Back");

        int choice = readChoice("Select an option: ", 1, 3);

        switch (choice) {

            case 1:

                String productId = readRequired("Enter Product ID: ");

                Product product = productService.findProductById(productId);

                if (product == null) {

                    System.out.println("\nProduct not found.");

                } else {

                    displayProduct(product);
                }

                break;

            case 2:

                String productName = readRequired("Enter Product Name: ");

                List<Product> results = productService.searchProductsByName(productName);

                displayProducts(results);

                break;

            case 3:

                System.out.println("\nReturning to Customer Dashboard.");
                break;

            default:
                System.out.println("Invalid selection.");
        }
    }

    // Customer shopping cart and checkout workflow.
    private static void customerPlaceOrder(Customer customer) {

        Map<String, Integer> cart = new LinkedHashMap<>();

        boolean shopping = true;

        while (shopping) {

            System.out.println("\n========================================");
            System.out.println("             SHOPPING CART");
            System.out.println("========================================");
            System.out.println("1. Add Product");
            System.out.println("2. Remove Product");
            System.out.println("3. View Shopping Cart");
            System.out.println("4. Proceed to Checkout");
            System.out.println("5. Cancel Shopping");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 5);

            switch (choice) {

                case 1:
                    addProductToCart(cart);
                    break;

                case 2:
                    removeProductFromCart(cart);
                    break;

                case 3:
                    displayShoppingCart(cart);
                    break;

                case 4:

                    if (cart.isEmpty()) {
                        System.out.println("\nYour shopping cart is empty.");
                        break;
                    }

                    if (checkoutCustomerOrder(customer, cart)) {
                        shopping = false;
                    }

                    break;

                case 5:
                    shopping = false;
                    System.out.println("\nShopping cancelled.");
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }

    // Add a product and quantity to the shopping cart.
    private static void addProductToCart(Map<String, Integer> cart) {

        System.out.println("\n========================================");
        System.out.println("             ADD PRODUCT");
        System.out.println("========================================");

        List<Product> availableProducts = productService.getAvailableProducts();

        displayProducts(availableProducts);

        if (availableProducts.isEmpty()) {
            return;
        }

        String productId = readRequired("\nEnter Product ID: ");

        Product product = productService.findProductById(productId);

        if (product == null) {
            System.out.println("\nProduct not found.");
            return;
        }

        if (product.getStockStatus() != freshmart.enums.StockStatus.IN_STOCK) {

            System.out.println("\nThis product is currently unavailable for ordering.");
            return;
        }

        int quantity = readPositiveInteger("Enter Quantity: ");

        int existingQuantity = cart.getOrDefault(
                product.getProductId(),
                0);

        int totalQuantity;

        try {

            totalQuantity = Math.addExact(existingQuantity, quantity);

        } catch (ArithmeticException exception) {

            System.out.println("\nRequested quantity is too large.");
            return;
        }

        if (!product.isAvailable(totalQuantity)) {

            System.out.println("\nInsufficient stock.");

            System.out.println("Available Stock: "
                    + product.getStockQuantity());

            System.out.println("Already in Cart: "
                    + existingQuantity);

            return;
        }

        cart.put(product.getProductId(), totalQuantity);

        System.out.println("\nProduct added to shopping cart successfully!");

        System.out.println("Product: " + product.getProductName());

        System.out.println("Cart Quantity: " + totalQuantity);
    }

    // Remove a product from the shopping cart.
    private static void removeProductFromCart(Map<String, Integer> cart) {

        if (cart.isEmpty()) {

            System.out.println("\nYour shopping cart is empty.");
            return;
        }

        displayShoppingCart(cart);

        String productId = readRequired("\nEnter Product ID to Remove: ");

        Integer removedQuantity = cart.remove(productId.trim());

        if (removedQuantity == null) {

            System.out.println("\nProduct not found in your shopping cart.");

        } else {

            System.out.println("\nProduct removed successfully.");
        }
    }

    // Display all products currently in the shopping cart.
    private static void displayShoppingCart(Map<String, Integer> cart) {

        System.out.println("\n========================================");
        System.out.println("           SHOPPING CART");
        System.out.println("========================================");

        if (cart.isEmpty()) {

            System.out.println("Your shopping cart is empty.");
            return;
        }

        BigDecimal productTotal = BigDecimal.ZERO;

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf(
                "%-12s %-25s %12s %10s %15s%n",
                "Product ID",
                "Product Name",
                "Unit Price",
                "Quantity",
                "Subtotal");

        System.out.println("--------------------------------------------------------------------------------");

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {

            Product product = productService.findProductById(entry.getKey());

            if (product == null) {
                continue;
            }

            BigDecimal subtotal = product.getUnitPrice()
                    .multiply(BigDecimal.valueOf(entry.getValue()));

            productTotal = productTotal.add(subtotal);

            System.out.printf(
                    "%-12s %-25s %12s %10d %15s%n",
                    product.getProductId(),
                    shortenText(product.getProductName(), 25),
                    product.getUnitPrice().toPlainString(),
                    entry.getValue(),
                    subtotal.toPlainString());
        }

        System.out.println("--------------------------------------------------------------------------------");

        System.out.println("PRODUCT TOTAL: LKR "
                + productTotal.setScale(
                        2,
                        java.math.RoundingMode.HALF_UP));

        System.out.println("Total Product Types: " + cart.size());

        System.out.println("========================================");
    }

    // Proceed with delivery selection and order placement.
    private static boolean checkoutCustomerOrder(
            Customer customer,
            Map<String, Integer> cart) {

        System.out.println("\n========================================");
        System.out.println("              CHECKOUT");
        System.out.println("========================================");

        displayShoppingCart(cart);

        System.out.println("\nDELIVERY DATE");

        LocalDate deliveryDate = readDeliveryDate();

        System.out.println("\nDELIVERY TIME SLOT");

        DeliveryTimeSlot timeSlot = selectDeliveryTimeSlot();

        if (timeSlot == null) {
            System.out.println("\nCheckout cancelled.");
            return false;
        }

        System.out.println("\nDELIVERY ADDRESS");

        String deliveryAddress = selectCustomerDeliveryAddress(customer);

        if (deliveryAddress == null) {
            System.out.println("\nCheckout cancelled.");
            return false;
        }

        System.out.println("\n========================================");
        System.out.println("           ORDER CONFIRMATION");
        System.out.println("========================================");

        System.out.println("Customer       : " + customer.getFullName());

        System.out.println("Delivery Date  : " + deliveryDate);

        System.out.println("Delivery Slot  : " + timeSlot.getDisplayName());

        System.out.println("Delivery Address: " + deliveryAddress);

        System.out.println("\nProduct Total  : LKR "
                + cart.entrySet().stream()
                        .map(entry -> {
                            Product product = productService.findProductById(
                                    entry.getKey());

                            return product == null
                                    ? BigDecimal.ZERO
                                    : product.getUnitPrice().multiply(
                                            BigDecimal.valueOf(entry.getValue()));
                        })
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .setScale(2, java.math.RoundingMode.HALF_UP));

        System.out.println("\nPlease confirm your order.");

        System.out.print("Place Order? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {

            System.out.println("\nOrder placement cancelled.");

            return false;
        }

        try {

            String orderId = generateOrderId();

            Order order = orderService.placeOrder(
                    orderId,
                    customer,
                    cart,
                    deliveryDate,
                    timeSlot,
                    deliveryAddress);

            System.out.println("\n========================================");
            System.out.println("          ORDER PLACED SUCCESSFULLY");
            System.out.println("========================================");

            System.out.println("Order ID     : " + order.getOrderId());

            System.out.println("Order Status : " + order.getStatus());

            System.out.println("Delivery Date: "
                    + order.getDelivery().getDeliveryDate());

            System.out.println("========================================");

            // Generate and display the invoice.
            Invoice invoice = billingService.generateInvoice(order);

            System.out.println("\n" + InvoiceFormatter.format(invoice));

            System.out.println("\nThank you for shopping with FreshMart!");

            return true;

        } catch (IllegalArgumentException | IllegalStateException exception) {

            System.out.println("\nUnable to place order: "
                    + exception.getMessage());

            return false;

        } catch (IOException exception) {

            System.out.println("\nUnable to save order: "
                    + exception.getMessage());

            return false;
        }
    }

    // Allow the customer to use their registered address or another address.
    private static String selectCustomerDeliveryAddress(Customer customer) {

        System.out.println("\nRegistered Address:");
        System.out.println(customer.getDeliveryAddress());

        System.out.println("\n1. Use Registered Address");
        System.out.println("2. Enter Another Delivery Address");
        System.out.println("3. Cancel");

        int choice = readChoice("Select an option: ", 1, 3);

        switch (choice) {

            case 1:
                return customer.getDeliveryAddress();

            case 2:
                return readRequired("Enter Delivery Address: ");

            case 3:
                return null;

            default:
                return null;
        }
    }

    // Read and validate a future delivery date.
    private static LocalDate readDeliveryDate() {

        while (true) {

            System.out.print("Enter Delivery Date (YYYY-MM-DD): ");

            String input = scanner.nextLine().trim();

            try {

                LocalDate date = LocalDate.parse(input);

                if (!date.isAfter(LocalDate.now())) {

                    System.out.println(
                            "Same-day and past deliveries are not allowed.");

                    System.out.println(
                            "Please select a date from tomorrow onwards.");

                    continue;
                }

                return date;

            } catch (DateTimeParseException exception) {

                System.out.println(
                        "Invalid date format. Use YYYY-MM-DD.");
            }
        }
    }

    // Select a delivery time slot.
    private static DeliveryTimeSlot selectDeliveryTimeSlot() {

        DeliveryTimeSlot[] slots = DeliveryTimeSlot.values();

        System.out.println("\nAvailable Delivery Slots:");

        for (int i = 0; i < slots.length; i++) {

            System.out.println(
                    (i + 1) + ". " + slots[i].getDisplayName());
        }

        System.out.println((slots.length + 1) + ". Cancel");

        int choice = readChoice(
                "Select Delivery Slot: ",
                1,
                slots.length + 1);

        if (choice == slots.length + 1) {
            return null;
        }

        return slots[choice - 1];
    }

    // Read a quantity greater than zero.
    private static int readPositiveInteger(String message) {

        while (true) {

            int quantity = readNonNegativeInteger(message);

            if (quantity > 0) {
                return quantity;
            }

            System.out.println("Quantity must be greater than zero.");
        }
    }

    // Generate a unique order ID.
    private static String generateOrderId() {

        return "ORD-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    private static void customerViewOrderHistory(Customer customer) {

        System.out.println("\n========================================");
        System.out.println("             ORDER HISTORY");
        System.out.println("========================================");

        List<Order> customerOrders = orderService.getCustomerOrders(customer.getUserId());

        if (customerOrders.isEmpty()) {
            System.out.println("You have not placed any orders yet.");
            return;
        }

        displayOrders(customerOrders);

        System.out.println("----------------------------------------");
        System.out.println("Total Orders: " + customerOrders.size());
        System.out.println("========================================");
    }

    private static void customerViewOrderDetails(Customer customer) {

        System.out.println("\n========================================");
        System.out.println("       ORDER DETAILS & INVOICE");
        System.out.println("========================================");

        List<Order> customerOrders = orderService.getCustomerOrders(customer.getUserId());

        if (customerOrders.isEmpty()) {
            System.out.println("You have not placed any orders yet.");
            return;
        }

        displayOrders(customerOrders);

        System.out.println("----------------------------------------");

        String orderId = readRequired("Enter Order ID: ");

        // Search only within the authenticated customer's orders.
        Order selectedOrder = customerOrders.stream()
                .filter(order -> order.getOrderId().equalsIgnoreCase(orderId))
                .findFirst()
                .orElse(null);

        if (selectedOrder == null) {
            System.out.println(
                    "\nOrder not found in your account. Please check the Order ID.");
            return;
        }

        System.out.println("\n========================================");
        System.out.println("             ORDER DETAILS");
        System.out.println("========================================");

        System.out.println("Order ID       : " + selectedOrder.getOrderId());
        System.out.println("Order Date     : " + selectedOrder.getOrderDate());
        System.out.println("Order Status   : " + selectedOrder.getStatus());
        System.out.println("Delivery Details: " + selectedOrder.getDelivery().getDeliveryDetails());
        System.out.println("----------------------------------------");
        System.out.println("             ORDER INVOICE");
        System.out.println("----------------------------------------");

        Invoice invoice = billingService.generateInvoice(selectedOrder);

        System.out.println(InvoiceFormatter.format(invoice));

        System.out.println("========================================");
    }

    private static void customerCancelOrder(Customer customer) {

        System.out.println("\n========================================");
        System.out.println("              CANCEL ORDER");
        System.out.println("========================================");

        List<Order> customerOrders = orderService.getCustomerOrders(customer.getUserId());

        if (customerOrders.isEmpty()) {
            System.out.println("You have not placed any orders yet.");
            return;
        }

        List<Order> cancellableOrders = customerOrders.stream()
                .filter(Order::canBeCancelled)
                .toList();

        if (cancellableOrders.isEmpty()) {
            System.out.println("There are no orders currently eligible for cancellation.");
            return;
        }

        System.out.println("Orders eligible for cancellation:");
        displayOrders(cancellableOrders);

        System.out.println("----------------------------------------");

        String orderId = readRequired("Enter Order ID to cancel: ");

        // Only search the authenticated customer's cancellable orders.
        Order selectedOrder = cancellableOrders.stream()
                .filter(order -> order.getOrderId().equalsIgnoreCase(orderId))
                .findFirst()
                .orElse(null);

        if (selectedOrder == null) {
            System.out.println(
                    "\nInvalid Order ID or this order is not eligible for cancellation.");
            return;
        }

        System.out.println("\nOrder ID     : " + selectedOrder.getOrderId());
        System.out.println("Current Status: " + selectedOrder.getStatus());

        String confirmation = readRequired(
                "Are you sure you want to cancel this order? (Y/N): ");

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("\nOrder cancellation aborted.");
            return;
        }

        try {

            orderService.cancelOrder(selectedOrder.getOrderId());

            System.out.println("\n========================================");
            System.out.println("       ORDER CANCELLED SUCCESSFULLY");
            System.out.println("========================================");
            System.out.println("Order ID: " + selectedOrder.getOrderId());
            System.out.println("Status  : CANCELLED");
            System.out.println("----------------------------------------");
            System.out.println("The order has been cancelled.");
            System.out.println("Eligible product stock has been restored.");
            System.out.println("========================================");

        } catch (IOException | IllegalStateException | IllegalArgumentException e) {

            System.out.println("\nUnable to cancel the order: " + e.getMessage());
        }
    }

    private static void customerAccountManagementMenu(Customer customer) {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("          ACCOUNT MANAGEMENT");
            System.out.println("========================================");
            System.out.println("1. View Account Details");
            System.out.println("2. Update Personal Information");
            System.out.println("3. Change Username");
            System.out.println("4. Change Password");
            System.out.println("5. Back to Customer Dashboard");
            System.out.println("========================================");

            int choice = readChoice("Select an option: ", 1, 5);

            switch (choice) {

                case 1:
                    customerViewAccountDetails(customer);
                    break;

                case 2:
                    customerUpdateProfile(customer);
                    break;

                case 3:
                    customerChangeUsername(customer);
                    break;

                case 4:
                    customerChangePassword(customer);
                    break;

                case 5:
                    running = false;
                    break;

                default:
                    System.out.println("Invalid selection.");
            }
        }
    }

    private static void customerViewAccountDetails(Customer customer) {

        System.out.println("\n========================================");
        System.out.println("            ACCOUNT DETAILS");
        System.out.println("========================================");

        System.out.println("Customer ID      : " + customer.getUserId());
        System.out.println("Username         : " + customer.getUsername());
        System.out.println("NIC              : " + customer.getNic());
        System.out.println("Full Name        : " + customer.getFullName());
        System.out.println("Contact Number   : " + customer.getContactNumber());
        System.out.println("Delivery Address : " + customer.getDeliveryAddress());
        System.out.println("Email Address    : " + customer.getEmail());

        System.out.println("----------------------------------------");
        System.out.println("Account Role     : " + customer.getRole());
        System.out.println("========================================");
    }
    
    private static void customerUpdateProfile(Customer customer) {

        System.out.println("\n========================================");
        System.out.println("        UPDATE PERSONAL INFORMATION");
        System.out.println("========================================");
        System.out.println("Press Enter to keep the current value.");
        System.out.println("----------------------------------------");

        System.out.println("Current Full Name: " + customer.getFullName());
        String fullName = readOptionalOrCurrent(
                "New Full Name: ",
                customer.getFullName());

        System.out.println("\nCurrent Contact Number: " + customer.getContactNumber());
        String contactNumber = readOptionalOrCurrent(
                "New Contact Number: ",
                customer.getContactNumber());

        System.out.println("\nCurrent Delivery Address: " + customer.getDeliveryAddress());
        String deliveryAddress = readOptionalOrCurrent(
                "New Delivery Address: ",
                customer.getDeliveryAddress());

        System.out.println("\nCurrent Email: " + customer.getEmail());
        String email = readOptionalOrCurrent(
                "New Email Address: ",
                customer.getEmail());

        System.out.println("\n----------------------------------------");
        System.out.println("Review your updated information:");
        System.out.println("Full Name       : " + fullName);
        System.out.println("Contact Number  : " + contactNumber);
        System.out.println("Delivery Address: " + deliveryAddress);
        System.out.println("Email Address   : " + email);
        System.out.println("----------------------------------------");

        String confirmation = readRequired("Save these changes? (Y/N): ");

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("\nProfile update cancelled.");
            return;
        }

        try {

            authenticationService.updateCustomerProfile(
                    customer.getUserId(),
                    fullName,
                    contactNumber,
                    deliveryAddress,
                    email);

            System.out.println("\nPersonal information updated successfully.");

        } catch (IOException | IllegalArgumentException | IllegalStateException e) {

            System.out.println("\nUnable to update profile: " + e.getMessage());
        }
    }
    
    private static void customerChangeUsername(Customer customer) {

        System.out.println("\n========================================");
        System.out.println("             CHANGE USERNAME");
        System.out.println("========================================");

        System.out.println("Current Username: " + customer.getUsername());

        String newUsername = readRequired("Enter New Username: ");

        if (newUsername.equals(customer.getUsername())) {
            System.out.println("\nThe new username is the same as the current username.");
            return;
        }

        String confirmation = readRequired(
                "Confirm username change? (Y/N): ");

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("\nUsername change cancelled.");
            return;
        }

        try {

            authenticationService.updateCustomerUsername(
                    customer.getUserId(),
                    newUsername);

            System.out.println("\nUsername updated successfully.");
            System.out.println("New Username: " + customer.getUsername());

        } catch (IOException | IllegalArgumentException | IllegalStateException e) {

            System.out.println("\nUnable to change username: " + e.getMessage());
        }
    }

    private static void customerChangePassword(Customer customer) {

        System.out.println("\n========================================");
        System.out.println("             CHANGE PASSWORD");
        System.out.println("========================================");

        String currentPassword = readRequired("Enter Current Password: ");

        String newPassword = readRequired("Enter New Password: ");

        String confirmPassword = readRequired("Confirm New Password: ");

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("\nNew passwords do not match.");
            return;
        }

        if (currentPassword.equals(newPassword)) {
            System.out.println("\nNew password must be different from the current password.");
            return;
        }

        String confirmation = readRequired(
                "Confirm password change? (Y/N): ");

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("\nPassword change cancelled.");
            return;
        }

        try {

            authenticationService.changeCustomerPassword(
                    customer.getUserId(),
                    currentPassword,
                    newPassword);

            System.out.println("\nPassword changed successfully.");

        } catch (IOException | IllegalArgumentException | IllegalStateException e) {

            System.out.println("\nUnable to change password: " + e.getMessage());
        }
    }


    // Generate a unique customer ID.
    private static String generateCustomerId() {

        return "CUS-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

    // Read a required non-empty input.
    private static String readRequired(String message) {

        while (true) {

            System.out.print(message);

            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field is required. Try again.");
        }
    }

    // Read a menu selection within a specified range.
    private static int readChoice(
            String message,
            int minimum,
            int maximum) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine().trim();

            try {

                int choice = Integer.parseInt(input);

                if (choice >= minimum && choice <= maximum) {
                    return choice;
                }

            } catch (NumberFormatException ignored) {
                // Display validation message below.
            }

            System.out.println(
                    "Please enter a number between "
                            + minimum + " and " + maximum + ".");
        }
    }
}
