package freshmart.pattern.strategy;

import java.math.BigDecimal;
import java.util.Objects;

/** Configurable strategy containing the pricing rules for a category. */
public final class CategoryPricingStrategy implements PricingStrategy {
    private final BigDecimal deliveryFee, minimumOrderValue, discountRate, taxRate;
    public CategoryPricingStrategy(BigDecimal deliveryFee, BigDecimal minimumOrderValue,
                                   BigDecimal discountRate, BigDecimal taxRate) {
        this.deliveryFee = Objects.requireNonNull(deliveryFee);
        this.minimumOrderValue = Objects.requireNonNull(minimumOrderValue);
        this.discountRate = Objects.requireNonNull(discountRate);
        this.taxRate = Objects.requireNonNull(taxRate);
    }
    @Override public BigDecimal getDeliveryFee() { return deliveryFee; }
    @Override public BigDecimal getMinimumOrderValue() { return minimumOrderValue; }
    @Override public BigDecimal getDiscountRate() { return discountRate; }
    @Override public BigDecimal getTaxRate() { return taxRate; }
}
