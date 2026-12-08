package lk.freshmart.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import lk.freshmart.decorator.K2703055BillLine;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055OrderItem;

/**
 * Creates invoices (report section 2.6).
 *
 * <p>{@link #generate} calculates the bill with {@link K2703055BillingService}
 * and packs it together with the customer and product details into a
 * {@link K2703055Invoice}. {@link #toText} turns an invoice into a plain-text
 * receipt (useful for printing, copying and as evidence in the report).
 * Every amount is formatted as "LKR 1,234.00".</p>
 */
public class K2703055InvoiceGenerator {

    /** Date format shown on invoices, e.g. "05 Dec 2026, 14:30". */
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    /** Date format for delivery dates, e.g. "Thu, 10 Dec 2026". */
    public static final DateTimeFormatter DELIVERY_DATE_FORMAT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");

    private static final int WIDTH = 78;

    private final K2703055BillingService billing;

    /**
     * Creates the generator.
     *
     * @param billing the service that calculates the bill
     */
    public K2703055InvoiceGenerator(K2703055BillingService billing) {
        this.billing = billing;
    }

    /**
     * Creates an invoice for a customer's items.
     *
     * @param reference the invoice or order reference
     * @param customer  the customer being billed
     * @param items     the items to bill (at least one)
     * @return the invoice
     * @throws IllegalArgumentException if the customer is missing or there are no items
     */
    public K2703055Invoice generate(String reference, K2703055Customer customer, List<K2703055OrderItem> items) {
        if (customer == null) {
            throw new IllegalArgumentException("An invoice needs a customer.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An invoice needs at least one item.");
        }
        K2703055BillSummary bill = billing.calculate(items);
        return new K2703055Invoice(reference, LocalDateTime.now(), customer, items, bill);
    }

    /**
     * Creates the invoice for a placed order (with its delivery details).
     * The bill uses the prices frozen when the order was placed.
     *
     * @param order the placed order
     * @return the invoice
     */
    public K2703055Invoice generate(K2703055Order order) {
        K2703055BillSummary bill = billing.calculate(order.getItems());
        return new K2703055Invoice(order.getOrderId(), order.getPlacedAt(), order.getCustomer(),
                order.getItems(), bill, order.getDeliveryDate(), order.getTimeSlot());
    }

    /**
     * Formats an invoice as a plain-text receipt.
     *
     * @param invoice the invoice
     * @return the receipt text
     */
    public String toText(K2703055Invoice invoice) {
        StringBuilder text = new StringBuilder();
        String rule = "-".repeat(WIDTH) + "\n";
        text.append("FRESHMART GROCERY DELIVERY - INVOICE\n");
        text.append("Reference: ").append(invoice.getReference())
                .append("    Issued: ").append(invoice.getIssuedAt().format(DATE_FORMAT)).append("\n");
        text.append(rule);
        text.append("Customer : ").append(invoice.getCustomerName()).append("\n");
        text.append("NIC      : ").append(invoice.getCustomerNic()).append("\n");
        text.append("Contact  : ").append(invoice.getCustomerContact()).append("\n");
        text.append("Email    : ").append(invoice.getCustomerEmail()).append("\n");
        text.append("Address  : ").append(invoice.getCustomerAddress()).append("\n");
        if (invoice.hasDelivery()) {
            text.append("Delivery : ").append(invoice.getDeliveryDate().format(DELIVERY_DATE_FORMAT))
                    .append(", ").append(invoice.getTimeSlot().getLabel()).append("\n");
        }
        text.append(rule);
        text.append(String.format("%-8s %-24s %-12s %13s %4s %13s%n",
                "ID", "Product", "Category", "Unit price", "Qty", "Line total"));
        for (K2703055OrderItem item : invoice.getItems()) {
            text.append(String.format("%-8s %-24s %-12s %13s %4d %13s%n",
                    item.getProductId(), shorten(item.getProductName(), 24),
                    shorten(item.getCategory().getDisplayName(), 12),
                    K2703055Money.format(item.getUnitPrice()), item.getQuantity(),
                    K2703055Money.format(item.getLineTotal())));
        }
        text.append(rule);
        K2703055BillSummary bill = invoice.getBill();
        for (K2703055BillLine line : bill.getBreakdown()) {
            text.append(amountLine("  " + line.getLabel(), line.getAmount()));
        }
        text.append(rule);
        text.append(amountLine("Product total", bill.getProductTotal()));
        text.append(amountLine("Discount", bill.getDiscount().negate()));
        text.append(amountLine("Delivery fee", bill.getDeliveryFee()));
        text.append(amountLine("Tax", bill.getTax()));
        text.append(amountLine("FINAL PAYABLE", bill.getFinalPayable()));
        return text.toString();
    }

    /**
     * Formats an amount for an invoice, with a minus sign for reductions,
     * e.g. "- LKR 730.00".
     *
     * @param amount the signed amount
     * @return the formatted amount
     */
    public static String formatSigned(BigDecimal amount) {
        return amount.signum() < 0 ? "- " + K2703055Money.format(amount.negate()) : K2703055Money.format(amount);
    }

    private static String amountLine(String label, BigDecimal amount) {
        return String.format("%-58s %19s%n", shorten(label, 58), formatSigned(amount));
    }

    private static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }
}
