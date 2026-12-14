package freshmart.pattern.decorator;
import java.math.BigDecimal;
/** Applies the category-specific discount total to the bill. */
public final class DiscountDecorator extends BillDecorator {
    private final BigDecimal discount;
    public DiscountDecorator(BillComponent wrapped, BigDecimal discount) { super(wrapped); this.discount = discount; }
    @Override public BigDecimal amount() { return wrapped.amount().subtract(discount); }
}
