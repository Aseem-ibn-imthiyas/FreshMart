
package freshmart.service;

import freshmart.enums.Category;
import freshmart.enums.StockStatus;
import freshmart.model.Product;
import freshmart.repository.ProductRepository;
import freshmart.util.InputValidator;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = Objects.requireNonNull(
                productRepository,
                "Product repository is required.");
    }

    /**
     * Adds a new product to the inventory.
     */
    public Product addProduct(
            String productId,
            String productName,
            Category category,
            BigDecimal unitPrice,
            int stockQuantity) throws IOException {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException(
                    "Product ID is required.");
        }

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name is required.");
        }

        if (category == null) {
            throw new IllegalArgumentException(
                    "Product category is required.");
        }

        if (!InputValidator.isValidPrice(unitPrice)) {
            throw new IllegalArgumentException(
                    "Unit price must be greater than zero.");
        }

        if (!InputValidator.isValidStockQuantity(stockQuantity)) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        String normalisedId = productId.trim();

        if (productRepository.findById(normalisedId) != null) {
            throw new IllegalArgumentException(
                    "Product ID already exists.");
        }

        Product product = new Product(
                normalisedId,
                productName.trim(),
                category,
                unitPrice,
                stockQuantity);

        if (!productRepository.save(product)) {
            throw new IllegalStateException(
                    "Unable to save product.");
        }

        return product;
    }

    /**
     * Updates product name, category and unit price.
     */
    public boolean updateProductDetails(
            String productId,
            String productName,
            Category category,
            BigDecimal unitPrice) throws IOException {

        Product product = getRequiredProduct(productId);

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name is required.");
        }

        if (category == null) {
            throw new IllegalArgumentException(
                    "Product category is required.");
        }

        if (!InputValidator.isValidPrice(unitPrice)) {
            throw new IllegalArgumentException(
                    "Unit price must be greater than zero.");
        }

        product.updateDetails(
                productName.trim(),
                category,
                unitPrice);

        return productRepository.update(product);
    }

    /**
     * Updates the stock quantity of a product.
     * Stock status is calculated automatically by Product.
     */
    public boolean updateStock(
            String productId,
            int newQuantity) throws IOException {

        Product product = getRequiredProduct(productId);

        if (!InputValidator.isValidStockQuantity(newQuantity)) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        product.updateStock(newQuantity);

        return productRepository.update(product);
    }

    /**
     * Removes a product from the current catalogue.
     * Historical order items retain their saved product details.
     */
    public boolean removeProduct(String productId) throws IOException {

        Product product = getRequiredProduct(productId);

        return productRepository.delete(product.getProductId());
    }

    /**
     * Searches for a product by its ID.
     */
    public Product findProductById(String productId) {

        if (productId == null || productId.isBlank()) {
            return null;
        }

        return productRepository.findById(productId.trim());
    }

    /**
     * Searches products by name, ignoring case.
     */
    public List<Product> searchProductsByName(String searchTerm) {

        if (searchTerm == null || searchTerm.isBlank()) {
            return List.of();
        }

        String keyword = searchTerm.trim().toLowerCase();

        return productRepository.findAll()
                .stream()
                .filter(product -> product.getProductName()
                        .toLowerCase()
                        .contains(keyword))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves products belonging to a category.
     */
    public List<Product> getProductsByCategory(Category category) {

        if (category == null) {
            return List.of();
        }

        return productRepository.findAll()
                .stream()
                .filter(product -> product.getCategory() == category)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all products.
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Retrieves products currently available for ordering.
     */
    public List<Product> getAvailableProducts() {

        return productRepository.findAll()
                .stream()
                .filter(product -> product.getStockStatus() == StockStatus.IN_STOCK)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves products with low stock.
     */
    public List<Product> getLowStockProducts() {

        return productRepository.findAll()
                .stream()
                .filter(product -> product.getStockStatus() == StockStatus.LOW_STOCK)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves products that are out of stock.
     */
    public List<Product> getOutOfStockProducts() {

        return productRepository.findAll()
                .stream()
                .filter(product -> product.getStockStatus() == StockStatus.OUT_OF_STOCK)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves the number of products in a category.
     */
    public long countProductsByCategory(Category category) {

        return getProductsByCategory(category).size();
    }

    /**
     * Retrieves a product or reports that it does not exist.
     */
    private Product getRequiredProduct(String productId) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException(
                    "Product ID is required.");
        }

        Product product = productRepository.findById(productId.trim());

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product not found: " + productId);
        }

        return product;
    }
}
