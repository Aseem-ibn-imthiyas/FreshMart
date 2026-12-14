
package freshmart.service;

import freshmart.enums.Category;
import freshmart.model.CategoryCharge;
import freshmart.model.Invoice;
import freshmart.model.InvoiceLine;
import freshmart.model.Order;
import freshmart.model.OrderItem;
import freshmart.pattern.strategy.PricingStrategy;
import freshmart.pattern.strategy.PricingStrategyFactory;
import freshmart.pattern.decorator.BillComponent;
import freshmart.pattern.decorator.ProductTotal;
import freshmart.pattern.decorator.DiscountDecorator;
import freshmart.pattern.decorator.DeliveryFeeDecorator;
import freshmart.pattern.decorator.TaxDecorator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class BillingService {

        private static final BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("10000.00");

        private static final int MONEY_SCALE = 2;

        private final PricingStrategyFactory pricingStrategyFactory;

        public BillingService() {
                this(new PricingStrategyFactory());
        }

        public BillingService(PricingStrategyFactory pricingStrategyFactory) {
                this.pricingStrategyFactory = Objects.requireNonNull(pricingStrategyFactory);
        }

        public Invoice generateInvoice(Order order) {

                Objects.requireNonNull(order, "Order is required.");

                if (!order.hasItems()) {
                        throw new IllegalArgumentException(
                                        "Cannot generate an invoice for an empty order.");
                }

                if (order.getCustomer() == null) {
                        throw new IllegalArgumentException(
                                        "Order customer is required.");
                }

                Map<Category, BigDecimal> categorySubtotals = new EnumMap<>(Category.class);

                List<InvoiceLine> invoiceLines = new ArrayList<>();

                for (OrderItem item : order.getOrderItems()) {

                        Category category = item.getCategory();
                        BigDecimal subtotal = item.getSubtotal();

                        categorySubtotals.merge(
                                        category,
                                        subtotal,
                                        BigDecimal::add);

                        invoiceLines.add(
                                        new InvoiceLine(
                                                        item.getProductId(),
                                                        item.getProductName(),
                                                        category,
                                                        item.getUnitPrice(),
                                                        item.getQuantity()));
                }

                BigDecimal productTotal = categorySubtotals.values()
                                .stream()
                                .reduce(BigDecimal.ZERO, BigDecimal::add)
                                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

                boolean discountEligible = productTotal.compareTo(DISCOUNT_THRESHOLD) > 0;

                BigDecimal discountTotal = BigDecimal.ZERO;
                BigDecimal taxTotal = BigDecimal.ZERO;

                List<CategoryCharge> categoryCharges = new ArrayList<>();

                for (Map.Entry<Category, BigDecimal> entry : categorySubtotals.entrySet()) {

                        Category category = entry.getKey();

                        BigDecimal subtotal = entry.getValue()
                                        .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

                        PricingStrategy strategy = pricingStrategyFactory.getStrategy(category);

                        BigDecimal discount = BigDecimal.ZERO;

                        if (discountEligible) {
                                discount = subtotal
                                                .multiply(strategy.getDiscountRate())
                                                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);
                        }

                        BigDecimal taxableAmount = subtotal
                                        .subtract(discount)
                                        .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

                        BigDecimal tax = taxableAmount
                                        .multiply(strategy.getTaxRate())
                                        .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

                        CategoryCharge charge = new CategoryCharge(
                                        category,
                                        subtotal,
                                        discount,
                                        taxableAmount,
                                        tax);

                        categoryCharges.add(charge);

                        discountTotal = discountTotal.add(discount);
                        taxTotal = taxTotal.add(tax);
                }

                BigDecimal deliveryFee = categorySubtotals.keySet()
                                .stream()
                                .map(category -> pricingStrategyFactory
                                                .getStrategy(category).getDeliveryFee())
                                .max(BigDecimal::compareTo)
                                .orElse(BigDecimal.ZERO);

                discountTotal = discountTotal.setScale(
                                MONEY_SCALE, RoundingMode.HALF_UP);

                taxTotal = taxTotal.setScale(
                                MONEY_SCALE, RoundingMode.HALF_UP);

                deliveryFee = deliveryFee.setScale(
                                MONEY_SCALE, RoundingMode.HALF_UP);

                // Decorator chain: product total -> discount -> delivery fee -> tax.
                BillComponent bill = new ProductTotal(productTotal);
                bill = new DiscountDecorator(bill, discountTotal);
                bill = new DeliveryFeeDecorator(bill, deliveryFee);
                bill = new TaxDecorator(bill, taxTotal);

                BigDecimal finalAmount = bill.amount()
                                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

                var customer = order.getCustomer();

                String invoiceId = "INV-" +
                                UUID.randomUUID().toString()
                                                .substring(0, 8)
                                                .toUpperCase();

                return new Invoice(
                                invoiceId,
                                order.getOrderId(),
                                customer.getUserId(),
                                customer.getFullName(),
                                customer.getContactNumber(),
                                order.getDelivery().getDeliveryAddress(),
                                LocalDate.now(),
                                invoiceLines,
                                categoryCharges,
                                productTotal,
                                discountTotal,
                                deliveryFee,
                                taxTotal,
                                finalAmount);
        }
}
