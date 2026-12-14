package freshmart.pattern.decorator;
import java.math.BigDecimal;
/** Component in the layered invoice total calculation. */
public interface BillComponent { BigDecimal amount(); }
