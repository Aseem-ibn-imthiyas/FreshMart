package freshmart.pattern.strategy;

import java.math.BigDecimal;

/** Interchangeable pricing rules for one product category. */
public interface PricingStrategy {
    BigDecimal getDeliveryFee();
    BigDecimal getMinimumOrderValue();
    BigDecimal getDiscountRate();
    BigDecimal getTaxRate();
}
