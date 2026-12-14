package freshmart.pattern.decorator;
import java.math.BigDecimal;
import java.util.Objects;
/** Base bill containing only the product total. */
public final class ProductTotal implements BillComponent {
    private final BigDecimal total;
    public ProductTotal(BigDecimal total) { this.total = Objects.requireNonNull(total); }
    @Override public BigDecimal amount() { return total; }
}
