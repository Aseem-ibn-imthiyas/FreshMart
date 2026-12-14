package freshmart;

import freshmart.enums.Category;
import freshmart.enums.DeliveryTimeSlot;
import freshmart.enums.OrderStatus;
import freshmart.model.Customer;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.model.Product;
import freshmart.pattern.builder.OrderBuilder;
import freshmart.pattern.decorator.BillComponent;
import freshmart.pattern.decorator.DeliveryFeeDecorator;
import freshmart.pattern.decorator.DiscountDecorator;
import freshmart.pattern.decorator.ProductTotal;
import freshmart.pattern.decorator.TaxDecorator;
import freshmart.pattern.observer.OrderObserver;
import freshmart.pattern.strategy.CategoryPricingStrategy;
import freshmart.pattern.strategy.PricingStrategyFactory;
import freshmart.service.BillingService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/** Manually authored verification of the five required design patterns. */
public final class DesignPatternTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        Customer customer = new Customer("USR-PAT", "patternuser", "hash", "200012345678",
                "Pattern Test Customer", "0771234567", "Colombo", "pattern@example.com");
        Product product = new Product("PAT001", "Pattern Apples", Category.VEGETABLES,
                new BigDecimal("500.00"), 10);

        // 1. Builder pattern
        Order order = new OrderBuilder("ORD-PAT-001")
                .customer(customer)
                .addItem(new OrderItem(product, 2))
                .deliveryDate(LocalDate.now().plusDays(1))
                .deliveryTimeSlot(DeliveryTimeSlot.MORNING)
                .deliveryAddress("Colombo")
                .initialStatus(OrderStatus.PLACED)
                .build();
        check("Builder creates a populated order", order.hasItems() && order.getStatus() == OrderStatus.PLACED);

        // 2. Observer pattern
        AtomicInteger notifications = new AtomicInteger();
        OrderObserver observer = (changedOrder, oldStatus, newStatus) -> notifications.incrementAndGet();
        order.addObserver(observer);
        order.notifyCurrentStatus();
        check("Observer receives newly placed order notification", notifications.get() == 1);
        order.updateStatus(OrderStatus.CONFIRMED);
        check("Observer receives order status change notification", notifications.get() == 2);
        order.removeObserver(observer);
        order.updateStatus(OrderStatus.PREPARING);
        check("Removed observer receives no further notification", notifications.get() == 2);

        // 3. Strategy pattern
        PricingStrategyFactory factory = new PricingStrategyFactory();
        factory.register(Category.VEGETABLES, new CategoryPricingStrategy(
                new BigDecimal("999.00"), new BigDecimal("100.00"),
                new BigDecimal("0.10"), new BigDecimal("0.20")));
        check("Pricing strategy can be replaced for a category",
                factory.getStrategy(Category.VEGETABLES).getDeliveryFee().compareTo(new BigDecimal("999.00")) == 0);
        check("Billing service accepts an injected strategy factory", new BillingService(factory) != null);

        // 4. State pattern
        order.updateStatus(OrderStatus.OUT_FOR_DELIVERY);
        check("State pattern permits valid lifecycle transition", order.getStatus() == OrderStatus.OUT_FOR_DELIVERY);
        boolean invalidTransitionRejected = false;
        try { order.updateStatus(OrderStatus.CANCELLED); }
        catch (IllegalStateException expected) { invalidTransitionRejected = true; }
        check("State pattern rejects cancellation after dispatch", invalidTransitionRejected);

        // 5. Decorator pattern: product total -> discount -> delivery -> tax.
        BillComponent bill = new ProductTotal(new BigDecimal("1000.00"));
        bill = new DiscountDecorator(bill, new BigDecimal("100.00"));
        bill = new DeliveryFeeDecorator(bill, new BigDecimal("50.00"));
        bill = new TaxDecorator(bill, new BigDecimal("90.00"));
        check("Decorator layers produce expected final bill", bill.amount().compareTo(new BigDecimal("1040.00")) == 0);

        System.out.println("\nDesign pattern verification: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) throw new AssertionError("Design pattern tests failed.");
    }

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("[PASS] " + name); }
        else { failed++; System.out.println("[FAIL] " + name); }
    }
}
