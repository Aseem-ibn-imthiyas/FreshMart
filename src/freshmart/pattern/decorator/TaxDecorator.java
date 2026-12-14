package freshmart.pattern.decorator;
import java.math.BigDecimal;
/** Adds the total category-specific tax after discount and delivery fee. */
public final class TaxDecorator extends BillDecorator {
    private final BigDecimal tax;
    public TaxDecorator(BillComponent wrapped, BigDecimal tax) { super(wrapped); this.tax = tax; }
    @Override public BigDecimal amount() { return wrapped.amount().add(tax); }
}
