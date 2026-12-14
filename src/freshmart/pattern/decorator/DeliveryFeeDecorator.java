package freshmart.pattern.decorator;
import java.math.BigDecimal;
/** Adds the single applicable delivery fee. */
public final class DeliveryFeeDecorator extends BillDecorator {
    private final BigDecimal fee;
    public DeliveryFeeDecorator(BillComponent wrapped, BigDecimal fee) { super(wrapped); this.fee = fee; }
    @Override public BigDecimal amount() { return wrapped.amount().add(fee); }
}
