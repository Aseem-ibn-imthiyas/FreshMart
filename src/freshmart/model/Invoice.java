
package freshmart.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class Invoice {

    private final String invoiceId;
    private final String orderId;

    private final String customerId;
    private final String customerName;
    private final String contactNumber;
    private final String deliveryAddress;

    private final LocalDate issueDate;

    private final List<InvoiceLine> invoiceLines;
    private final List<CategoryCharge> categoryCharges;

    private final BigDecimal productTotal;
    private final BigDecimal discountTotal;
    private final BigDecimal deliveryFee;
    private final BigDecimal taxTotal;
    private final BigDecimal finalAmount;

    public Invoice(
            String invoiceId,
            String orderId,
            String customerId,
            String customerName,
            String contactNumber,
            String deliveryAddress,
            LocalDate issueDate,
            List<InvoiceLine> invoiceLines,
            List<CategoryCharge> categoryCharges,
            BigDecimal productTotal,
            BigDecimal discountTotal,
            BigDecimal deliveryFee,
            BigDecimal taxTotal,
            BigDecimal finalAmount) {

        if (invoiceId == null || invoiceId.isBlank()
                || orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException(
                    "Invoice ID and order ID are required.");
        }

        this.invoiceId = invoiceId;
        this.orderId = orderId;

        this.customerId = Objects.requireNonNull(customerId);
        this.customerName = Objects.requireNonNull(customerName);
        this.contactNumber = Objects.requireNonNull(contactNumber);
        this.deliveryAddress = Objects.requireNonNull(deliveryAddress);

        this.issueDate = Objects.requireNonNull(issueDate);

        this.invoiceLines = List.copyOf(invoiceLines);
        this.categoryCharges = List.copyOf(categoryCharges);

        this.productTotal = Objects.requireNonNull(productTotal);
        this.discountTotal = Objects.requireNonNull(discountTotal);
        this.deliveryFee = Objects.requireNonNull(deliveryFee);
        this.taxTotal = Objects.requireNonNull(taxTotal);
        this.finalAmount = Objects.requireNonNull(finalAmount);
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public List<InvoiceLine> getInvoiceLines() {
        return invoiceLines;
    }

    public List<CategoryCharge> getCategoryCharges() {
        return categoryCharges;
    }

    public BigDecimal getProductTotal() {
        return productTotal;
    }

    public BigDecimal getDiscountTotal() {
        return discountTotal;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public BigDecimal getTaxTotal() {
        return taxTotal;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }
}
