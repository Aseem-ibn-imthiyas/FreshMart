package freshmart.pattern.strategy;

import freshmart.enums.Category;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** Registry/factory that selects the pricing strategy for a category. */
public final class PricingStrategyFactory {
    private final Map<Category, PricingStrategy> strategies = new EnumMap<>(Category.class);
    public PricingStrategyFactory() {
        for (Category category : Category.values()) {
            register(category, new CategoryPricingStrategy(category.getDeliveryFee(),
                    category.getMinimumOrderValue(), category.getDiscountRate(), category.getTaxRate()));
        }
    }
    public void register(Category category, PricingStrategy strategy) {
        strategies.put(Objects.requireNonNull(category), Objects.requireNonNull(strategy));
    }
    public PricingStrategy getStrategy(Category category) {
        PricingStrategy strategy = strategies.get(Objects.requireNonNull(category));
        if (strategy == null) throw new IllegalArgumentException("No pricing strategy configured for " + category);
        return strategy;
    }
}
