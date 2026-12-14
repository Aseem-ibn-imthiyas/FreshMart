package freshmart.pattern.decorator;
import java.math.BigDecimal;
import java.util.Objects;
/** Base decorator that wraps another bill component. */
public abstract class BillDecorator implements BillComponent {
    protected final BillComponent wrapped;
    protected BillDecorator(BillComponent wrapped) { this.wrapped = Objects.requireNonNull(wrapped); }
    @Override public abstract BigDecimal amount();
}
