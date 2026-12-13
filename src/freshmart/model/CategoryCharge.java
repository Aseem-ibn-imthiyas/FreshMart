
package freshmart.model;

import freshmart.enums.Category;

import java.math.BigDecimal;
import java.util.Objects;

public class CategoryCharge {

    private final Category category;
    private final BigDecimal subtotal;
    private final BigDecimal discount;
    private final BigDecimal taxableAmount;
    private final BigDecimal tax;

    public CategoryCharge(
            Category category,
            BigDecimal subtotal,
            BigDecimal discount,
            BigDecimal taxableAmount,
            BigDecimal tax) {

        this.category = Objects.requireNonNull(
                category, "Category is required.");

        this.subtotal = Objects.requireNonNull(subtotal);
        this.discount = Objects.requireNonNull(discount);
        this.taxableAmount = Objects.requireNonNull(taxableAmount);
        this.tax = Objects.requireNonNull(tax);
    }

    public Category getCategory() {
        return category;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getTaxableAmount() {
        return taxableAmount;
    }

    public BigDecimal getTax() {
        return tax;
    }
}
