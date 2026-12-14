
package freshmart.model;

import java.math.BigDecimal;
import java.util.Objects;

import freshmart.enums.Category;
import freshmart.enums.StockStatus;

public class Product {

    private final String productId;
    private String productName;
    private Category category;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private StockStatus stockStatus;

    public Product(
            String productId,
            String productName,
            Category category,
            BigDecimal unitPrice,
            int stockQuantity) {
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID is required.");
        }

        this.productId = productId.trim();

        updateDetails(productName, category, unitPrice);
        updateStock(stockQuantity);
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

    public int getStockQuantity() {
        return stockQuantity;
    }

    public StockStatus getStockStatus() {
        return stockStatus;
    }

    public void updateDetails(
            String productName,
            Category category,
            BigDecimal unitPrice) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        Objects.requireNonNull(category, "Category is required.");
        Objects.requireNonNull(unitPrice, "Unit price is required.");

        if (unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Unit price must be greater than zero.");
        }

        this.productName = productName.trim();
        this.category = category;
        this.unitPrice = unitPrice;
    }

    public void updateStock(int quantity) {

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        this.stockQuantity = quantity;

        this.stockStatus = StockStatus.fromQuantity(quantity);
    }

    public boolean isAvailable(int requestedQuantity) {

        return requestedQuantity > 0
                && stockStatus == StockStatus.IN_STOCK
                && stockQuantity >= requestedQuantity;
    }

    @Override
    public String toString() {

        return "Product ID: " + productId
                + "\nName: " + productName
                + "\nCategory: " + category.getDisplayName()
                + "\nUnit Price: LKR " + unitPrice
                + "\nStock Quantity: " + stockQuantity
                + "\nStock Status: " + stockStatus;
    }
}
