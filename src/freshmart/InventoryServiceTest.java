
package freshmart;

import freshmart.enums.Category;
import freshmart.enums.StockStatus;
import freshmart.model.Product;
import freshmart.repository.CsvProductRepository;
import freshmart.repository.ProductRepository;
import freshmart.service.InventoryService;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class InventoryServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {

        System.out.println("====================================");
        System.out.println("      FRESHMART INVENTORY TEST");
        System.out.println("====================================");

        Path directory = Files.createTempDirectory("freshmart-inventory-test");

        ProductRepository repository = new CsvProductRepository(
                directory.resolve("products.csv"));

        // Prepare inventory data.
        repository.save(new Product(
                "PRD001",
                "Fresh Apples",
                Category.FRUITS,
                new BigDecimal("500.00"),
                20));

        repository.save(new Product(
                "PRD002",
                "Fresh Milk",
                Category.DAIRY,
                new BigDecimal("450.00"),
                3));

        repository.save(new Product(
                "PRD003",
                "Rice",
                Category.HOUSEHOLD_ESSENTIALS,
                new BigDecimal("200.00"),
                0));

        repository.save(new Product(
                "PRD004",
                "Carrots",
                Category.VEGETABLES,
                new BigDecimal("150.00"),
                10));

        InventoryService service = new InventoryService(repository);

        // 1. Inventory overview.
        check(
                "Inventory overview",
                service.getInventoryOverview().size() == 4);

        // 2. Category filtering.
        check(
                "Category inventory retrieval",
                service.getInventoryByCategory(Category.FRUITS).size() == 1);

        // 3. Stock status reports.
        check(
                "Low-stock report",
                service.getLowStockProducts().size() == 1);

        check(
                "Out-of-stock report",
                service.getOutOfStockProducts().size() == 1);

        check(
                "Available products report",
                service.getAvailableProducts().size() == 2);

        // 4. Total quantity.
        check(
                "Total stock quantity",
                service.getTotalStockQuantity() == 33);

        // 5. Total inventory value.
        BigDecimal expectedTotalValue = new BigDecimal("12850.00");

        check(
                "Total inventory valuation",
                service.getTotalInventoryValue().compareTo(
                        expectedTotalValue) == 0);

        // 6. Category stock quantities.
        Map<Category, Long> categoryQuantities = service.getStockQuantityByCategory();

        check(
                "Fruit stock quantity",
                categoryQuantities.get(Category.FRUITS) == 20);

        check(
                "Dairy stock quantity",
                categoryQuantities.get(Category.DAIRY) == 3);

        // 7. Category inventory valuation.
        Map<Category, BigDecimal> categoryValues = service.getInventoryValueByCategory();

        check(
                "Fruit inventory valuation",
                categoryValues.get(Category.FRUITS).compareTo(
                        new BigDecimal("10000.00")) == 0);

        check(
                "Dairy inventory valuation",
                categoryValues.get(Category.DAIRY).compareTo(
                        new BigDecimal("1350.00")) == 0);

        // 8. Product counts.
        check(
                "Product count by category",
                service.getProductCountByCategory(Category.VEGETABLES) == 1);

        check(
                "Product count by stock status",
                service.getProductCountByStatus(StockStatus.IN_STOCK) == 2);

        // 9. Stock availability checks.
        check(
                "Sufficient stock available",
                service.isProductAvailable("PRD001", 5));

        check(
                "Insufficient stock rejected",
                !service.isProductAvailable("PRD002", 5));

        check(
                "Out-of-stock product rejected",
                !service.isProductAvailable("PRD003", 1));

        check(
                "Unknown product rejected",
                !service.isProductAvailable("UNKNOWN", 1));

        check(
                "Invalid requested quantity rejected",
                !service.isProductAvailable("PRD001", 0));

        System.out.println("------------------------------------");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("------------------------------------");

        System.out.println(
                failed == 0
                        ? "ALL INVENTORY TESTS PASSED"
                        : "SOME INVENTORY TESTS FAILED");

        System.out.println("====================================");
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
