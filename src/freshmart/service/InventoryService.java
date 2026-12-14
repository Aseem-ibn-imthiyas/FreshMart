
package freshmart.service;

import freshmart.enums.Category;
import freshmart.enums.StockStatus;
import freshmart.model.Product;
import freshmart.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class InventoryService {

    private final ProductRepository productRepository;

    public InventoryService(ProductRepository productRepository) {
        this.productRepository = Objects.requireNonNull(
                productRepository,
                "Product repository is required.");
    }

    /**
     * Retrieves the complete inventory.
     */
    public List<Product> getInventoryOverview() {
        return productRepository.findAll();
    }

    /**
     * Retrieves products belonging to a specific category.
     */
    public List<Product> getInventoryByCategory(Category category) {

        if (category == null) {
            return List.of();
        }

        return productRepository.findAll()
                .stream()
                .filter(product -> product.getCategory() == category)
                .toList();
    }

    /**
     * Retrieves products with low stock.
     */
    public List<Product> getLowStockProducts() {

        return getProductsByStatus(StockStatus.LOW_STOCK);
    }

    /**
     * Retrieves products that are out of stock.
     */
    public List<Product> getOutOfStockProducts() {

        return getProductsByStatus(StockStatus.OUT_OF_STOCK);
    }

    /**
     * Retrieves products that are currently in stock.
     */
    public List<Product> getAvailableProducts() {

        return getProductsByStatus(StockStatus.IN_STOCK);
    }

    /**
     * Retrieves products matching a stock status.
     */
    private List<Product> getProductsByStatus(StockStatus status) {

        return productRepository.findAll()
                .stream()
                .filter(product -> product.getStockStatus() == status)
                .toList();
    }

    /**
     * Calculates the total quantity of products in inventory.
     */
    public long getTotalStockQuantity() {

        return productRepository.findAll()
                .stream()
                .mapToLong(Product::getStockQuantity)
                .sum();
    }

    /**
     * Calculates total inventory value using current unit prices.
     */
    public BigDecimal getTotalInventoryValue() {

        return productRepository.findAll()
                .stream()
                .map(product -> product.getUnitPrice().multiply(
                        BigDecimal.valueOf(
                                product.getStockQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculates the total stock quantity for each category.
     */
    public Map<Category, Long> getStockQuantityByCategory() {

        return productRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        () -> new java.util.EnumMap<>(Category.class),
                        Collectors.summingLong(Product::getStockQuantity)));
    }

    /**
     * Calculates the inventory value for each category.
     */
    public Map<Category, BigDecimal> getInventoryValueByCategory() {

        return productRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        () -> new java.util.EnumMap<>(Category.class),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                product -> product.getUnitPrice().multiply(
                                        BigDecimal.valueOf(
                                                product.getStockQuantity())),
                                BigDecimal::add)));
    }

    /**
     * Counts products belonging to a category.
     */
    public long getProductCountByCategory(Category category) {

        return getInventoryByCategory(category).size();
    }

    /**
     * Counts products with a particular stock status.
     */
    public long getProductCountByStatus(StockStatus status) {

        if (status == null) {
            return 0;
        }

        return getProductsByStatus(status).size();
    }

    /**
     * Checks whether a product can fulfil a requested quantity.
     */
    public boolean isProductAvailable(
            String productId,
            int requestedQuantity) {

        if (productId == null
                || productId.isBlank()
                || requestedQuantity <= 0) {
            return false;
        }

        Product product = productRepository.findById(productId.trim());

        return product != null
                && product.isAvailable(requestedQuantity);
    }
}
