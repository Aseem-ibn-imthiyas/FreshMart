
package freshmart.model;

import freshmart.enums.Category;

import java.math.BigDecimal;
import java.util.Objects;

public class OrderItem {

    private final Product product;

    private final String productId;
    private final String productName;
    private final Category category;
    private final BigDecimal unitPrice;

    private int quantity;

    /**
     * Creates a new order item using the current product details.
     */
    public OrderItem(Product product, int quantity) {

        this.product = Objects.requireNonNull(
                product, "Product is required.");

        if (!product.isAvailable(quantity)) {
            throw new IllegalArgumentException(
                    "Product is unavailable or requested quantity exceeds stock.");
        }

        this.productId = product.getProductId();
        this.productName = product.getProductName();
        this.category = product.getCategory();
        this.unitPrice = product.getUnitPrice();
        this.quantity = quantity;
    }

    /**
     * Restores an order item using an existing product.
     */
    public OrderItem(
            Product product,
            int quantity,
            BigDecimal historicalUnitPrice) {

        this.product = Objects.requireNonNull(
                product, "Product is required.");

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        validatePrice(historicalUnitPrice);

        this.productId = product.getProductId();
        this.productName = product.getProductName();
        this.category = product.getCategory();
        this.unitPrice = historicalUnitPrice;
        this.quantity = quantity;
    }

    /**
     * Restores an order item independently of the current product catalogue.
     */
    public OrderItem(
            String productId,
            String productName,
            Category category,
            int quantity,
            BigDecimal historicalUnitPrice) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException(
                    "Product ID is required.");
        }

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException(
                    "Product name is required.");
        }

        this.product = null;

        this.productId = productId.trim();
        this.productName = productName.trim();

        this.category = Objects.requireNonNull(
                category, "Product category is required.");

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        validatePrice(historicalUnitPrice);

        this.quantity = quantity;
        this.unitPrice = historicalUnitPrice;
    }

    private void validatePrice(BigDecimal price) {

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Unit price must be positive.");
        }
    }

    public Product getProduct() {
        return product;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getSubtotal() {

        return unitPrice.multiply(
                BigDecimal.valueOf(quantity));
    }

    /**
     * Updates quantity for an item linked to a current product.
     * Restored historical items must be managed through order services.
     */
    public void updateQuantity(int newQuantity) {

        if (product == null) {
            throw new IllegalStateException(
                    "Cannot update a restored historical item directly.");
        }

        if (!product.isAvailable(newQuantity)) {
            throw new IllegalArgumentException(
                    "Invalid quantity or insufficient stock.");
        }

        this.quantity = newQuantity;
    }
}
