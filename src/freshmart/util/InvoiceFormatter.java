
package freshmart.util;

import freshmart.model.CategoryCharge;
import freshmart.model.Invoice;
import freshmart.model.InvoiceLine;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class InvoiceFormatter {

    private InvoiceFormatter() {
        // Utility class; prevent object creation.
    }

    public static String format(Invoice invoice) {

        if (invoice == null) {
            throw new IllegalArgumentException("Invoice cannot be null.");
        }

        StringBuilder output = new StringBuilder();

        output.append("\n");
        output.append("============================================================\n");
        output.append("                    FRESHMART GROCERY\n");
        output.append("                 CUSTOMER TAX INVOICE\n");
        output.append("============================================================\n");

        output.append(String.format(
                "%-20s: %s%n", "Invoice ID", invoice.getInvoiceId()));

        output.append(String.format(
                "%-20s: %s%n", "Order ID", invoice.getOrderId()));

        output.append(String.format(
                "%-20s: %s%n", "Issue Date", invoice.getIssueDate()));

        output.append("------------------------------------------------------------\n");
        output.append("CUSTOMER DETAILS\n");
        output.append("------------------------------------------------------------\n");

        output.append(String.format(
                "%-20s: %s%n", "Customer ID", invoice.getCustomerId()));

        output.append(String.format(
                "%-20s: %s%n", "Customer Name", invoice.getCustomerName()));

        output.append(String.format(
                "%-20s: %s%n", "Contact Number", invoice.getContactNumber()));

        output.append(String.format(
                "%-20s: %s%n", "Delivery Address",
                invoice.getDeliveryAddress()));

        output.append("------------------------------------------------------------\n");
        output.append("ORDER ITEMS\n");
        output.append("------------------------------------------------------------\n");

        output.append(String.format(
                "%-10s %-22s %-8s %12s %12s%n",
                "Product ID", "Product Name", "Qty",
                "Unit Price", "Subtotal"));

        output.append("------------------------------------------------------------\n");

        for (InvoiceLine line : invoice.getInvoiceLines()) {

            output.append(String.format(
                    "%-10s %-22s %-8d %12s %12s%n",
                    line.getProductId(),
                    shorten(line.getProductName(), 22),
                    line.getQuantity(),
                    money(line.getUnitPrice()),
                    money(line.getSubtotal())));

            output.append(String.format(
                    "    Category: %s%n",
                    line.getCategory().getDisplayName()));
        }

        output.append("------------------------------------------------------------\n");
        output.append("CATEGORY-WISE DISCOUNT AND TAX\n");
        output.append("------------------------------------------------------------\n");

        for (CategoryCharge charge : invoice.getCategoryCharges()) {

            output.append(String.format(
                    "%s%n", charge.getCategory().getDisplayName()));

            output.append(String.format(
                    "  Subtotal        : LKR %s%n",
                    money(charge.getSubtotal())));

            output.append(String.format(
                    "  Discount        : LKR %s%n",
                    money(charge.getDiscount())));

            output.append(String.format(
                    "  Taxable Amount  : LKR %s%n",
                    money(charge.getTaxableAmount())));

            output.append(String.format(
                    "  Tax             : LKR %s%n",
                    money(charge.getTax())));
        }

        output.append("------------------------------------------------------------\n");
        output.append("INVOICE SUMMARY\n");
        output.append("------------------------------------------------------------\n");

        output.append(String.format(
                "%-35s LKR %12s%n",
                "Product Total",
                money(invoice.getProductTotal())));

        output.append(String.format(
                "%-35s LKR %12s%n",
                "Total Discount",
                money(invoice.getDiscountTotal())));

        output.append(String.format(
                "%-35s LKR %12s%n",
                "Delivery Fee",
                money(invoice.getDeliveryFee())));

        output.append(String.format(
                "%-35s LKR %12s%n",
                "Total Tax",
                money(invoice.getTaxTotal())));

        output.append("============================================================\n");

        output.append(String.format(
                "%-35s LKR %12s%n",
                "FINAL AMOUNT",
                money(invoice.getFinalAmount())));

        output.append("============================================================\n");

        output.append("             Thank you for shopping with FreshMart!\n");
        output.append("============================================================\n");

        return output.toString();
    }

    private static String money(BigDecimal amount) {

        return amount.setScale(
                2, RoundingMode.HALF_UP).toPlainString();
    }

    private static String shorten(String value, int maxLength) {

        if (value == null || value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength - 3) + "...";
    }
}
