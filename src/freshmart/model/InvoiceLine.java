
package freshmart.model;

import freshmart.enums.Category;

import java.math.BigDecimal;
import java.util.Objects;

public class InvoiceLine {

    private final String productId;
    private final String productName;
    private final Category category;
    private final BigDecimal unitPrice;
    private final int quantity;

    public InvoiceLine(
            String productId,
            String productName,
            Category category,
            BigDecimal unitPrice,
            int quantity) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID is required.");
        }

        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }

        this.productId = productId;
        this.productName = productName;

        this.category = Objects.requireNonNull(
                category, "Category is required.");

        if (unitPrice == null
                || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unit price must be positive.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        this.unitPrice = unitPrice;
        this.quantity = quantity;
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
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
