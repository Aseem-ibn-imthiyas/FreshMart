
package freshmart;

import freshmart.enums.Category;
import freshmart.enums.StockStatus;
import freshmart.model.Product;
import freshmart.repository.CsvProductRepository;
import freshmart.repository.ProductRepository;
import freshmart.service.ProductService;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public class ProductServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {

        System.out.println("====================================");
        System.out.println("      FRESHMART PRODUCT TEST");
        System.out.println("====================================");

        Path directory = Files.createTempDirectory("freshmart-product-test");

        ProductRepository repository = new CsvProductRepository(
                directory.resolve("products.csv"));

        ProductService service = new ProductService(repository);

        // 1. Add a product.
        Product product = service.addProduct(
                "PRD001",
                "Fresh Apples",
                Category.FRUITS,
                new BigDecimal("500.00"),
                20);

        check("Product added successfully", product != null);

        // 2. Find by ID.
        check(
                "Product found by ID",
                service.findProductById("PRD001") != null);

        // 3. Search by name.
        check(
                "Product search by name",
                service.searchProductsByName("apples").size() == 1);

        // 4. Search by category.
        check(
                "Product search by category",
                service.getProductsByCategory(Category.FRUITS).size() == 1);

        // 5. Update product details.
        check(
                "Product details updated",
                service.updateProductDetails(
                        "PRD001",
                        "Green Apples",
                        Category.FRUITS,
                        new BigDecimal("550.00")));

        check(
                "Updated product name verified",
                service.findProductById("PRD001")
                        .getProductName().equals("Green Apples"));

        // 6. Update stock.
        check(
                "Stock quantity updated",
                service.updateStock("PRD001", 3));

        check(
                "Low stock status derived",
                service.findProductById("PRD001")
                        .getStockStatus() == StockStatus.LOW_STOCK);

        // 7. Out-of-stock detection.
        service.updateStock("PRD001", 0);

        check(
                "Out-of-stock status derived",
                service.findProductById("PRD001")
                        .getStockStatus() == StockStatus.OUT_OF_STOCK);

        // 8. Available and low-stock filtering.
        service.updateStock("PRD001", 3);

        check(
                "Low-stock product retrieved",
                service.getLowStockProducts().size() == 1);

        check(
                "Unavailable product excluded from available list",
                service.getAvailableProducts().isEmpty());

        // 9. Add a second product.
        service.addProduct(
                "PRD002",
                "Fresh Milk",
                Category.DAIRY,
                new BigDecimal("450.00"),
                15);

        check(
                "Multiple products stored",
                service.getAllProducts().size() == 2);

        // 10. Duplicate product rejection.
        check(
                "Duplicate product ID rejected",
                additionRejected(service));

        // 11. Invalid price rejection.
        check(
                "Invalid product price rejected",
                invalidPriceRejected(service));

        // 12. Invalid stock rejection.
        check(
                "Negative stock rejected",
                negativeStockRejected(service));

        // 13. Delete product.
        check(
                "Product deleted",
                service.removeProduct("PRD002"));

        check(
                "Deleted product no longer found",
                service.findProductById("PRD002") == null);

        // 14. Missing product handling.
        check(
                "Missing product update rejected",
                missingProductRejected(service));

        // 15. Persistence after reload.
        ProductRepository reloadedRepository = new CsvProductRepository(
                directory.resolve("products.csv"));

        ProductService reloadedService = new ProductService(reloadedRepository);

        check(
                "Product recovered after repository reload",
                reloadedService.findProductById("PRD001") != null);

        System.out.println("------------------------------------");
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("------------------------------------");

        System.out.println(
                failed == 0
                        ? "ALL PRODUCT TESTS PASSED"
                        : "SOME PRODUCT TESTS FAILED");

        System.out.println("====================================");
    }

    private static boolean additionRejected(
            ProductService service) {

        try {
            service.addProduct(
                    "PRD001",
                    "Duplicate Apples",
                    Category.FRUITS,
                    new BigDecimal("400"),
                    10);

            return false;

        } catch (IllegalArgumentException exception) {
            return true;

        } catch (java.io.IOException exception) {
            return false;
        }
    }

    private static boolean invalidPriceRejected(
            ProductService service) {

        try {
            service.addProduct(
                    "PRD003",
                    "Invalid Product",
                    Category.VEGETABLES,
                    BigDecimal.ZERO,
                    10);
            return false;

        } catch (IllegalArgumentException exception) {
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    private static boolean negativeStockRejected(
            ProductService service) {

        try {
            service.updateStock("PRD001", -5);
            return false;

        } catch (IllegalArgumentException exception) {
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    private static boolean missingProductRejected(
            ProductService service) {

        try {
            service.updateStock("UNKNOWN", 10);
            return false;

        } catch (IllegalArgumentException exception) {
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
