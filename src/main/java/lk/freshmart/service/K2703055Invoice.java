package lk.freshmart.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055OrderItem;
import lk.freshmart.model.K2703055TimeSlot;

/**
 * A finished invoice: everything the brief says an invoice must show.
 *
 * <ul>
 *   <li>customer details (NIC, name, contact number, address, email),</li>
 *   <li>product details (ID, name, category, unit price, quantity),</li>
 *   <li>product total, discounts, delivery fee, tax and final payable
 *       (in {@link K2703055BillSummary}).</li>
 * </ul>
 *
 * <p>Invoices for placed orders also show the delivery date and time slot;
 * a cart preview has none.</p>
 *
 * <p>The customer details are copied when the invoice is created, so a later
 * change of address does not change an old invoice. Immutable.</p>
 */
public final class K2703055Invoice {

    private final String reference;
    private final LocalDateTime issuedAt;
    private final String customerNic;
    private final String customerName;
    private final String customerContact;
    private final String customerAddress;
    private final String customerEmail;
    private final List<K2703055OrderItem> items;
    private final K2703055BillSummary bill;
    private final LocalDate deliveryDate;
    private final K2703055TimeSlot timeSlot;

    /**
     * Creates an invoice. Normally only {@link K2703055InvoiceGenerator} does this.
     *
     * @param reference invoice or order reference, e.g. "PREVIEW"
     * @param issuedAt  when the invoice was created
     * @param customer  the customer being billed (details are copied)
     * @param items     the items billed
     * @param bill      the calculated bill
     */
    public K2703055Invoice(String reference, LocalDateTime issuedAt, K2703055Customer customer,
                           List<K2703055OrderItem> items, K2703055BillSummary bill) {
        this(reference, issuedAt, customer, items, bill, null, null);
    }

    /**
     * Creates an invoice for a placed order, with its delivery details.
     *
     * @param reference    the order ID
     * @param issuedAt     when the order was placed
     * @param customer     the customer being billed (details are copied)
     * @param items        the items billed
     * @param bill         the calculated bill
     * @param deliveryDate the delivery date, or null
     * @param timeSlot     the delivery time slot, or null
     */
    public K2703055Invoice(String reference, LocalDateTime issuedAt, K2703055Customer customer,
                           List<K2703055OrderItem> items, K2703055BillSummary bill,
                           LocalDate deliveryDate, K2703055TimeSlot timeSlot) {
        this.reference = reference;
        this.issuedAt = issuedAt;
        this.customerNic = customer.getNic();
        this.customerName = customer.getFullName();
        this.customerContact = customer.getContactNumber();
        this.customerAddress = customer.getDeliveryAddress();
        this.customerEmail = customer.getEmail();
        this.items = List.copyOf(items);
        this.bill = bill;
        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;
    }

    /** @return the invoice or order reference */
    public String getReference() {
        return reference;
    }

    /** @return when the invoice was issued */
    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    /** @return the customer's NIC */
    public String getCustomerNic() {
        return customerNic;
    }

    /** @return the customer's full name */
    public String getCustomerName() {
        return customerName;
    }

    /** @return the customer's contact number */
    public String getCustomerContact() {
        return customerContact;
    }

    /** @return the delivery address */
    public String getCustomerAddress() {
        return customerAddress;
    }

    /** @return the customer's email */
    public String getCustomerEmail() {
        return customerEmail;
    }

    /** @return the billed items */
    public List<K2703055OrderItem> getItems() {
        return items;
    }

    /** @return the bill amounts and lines */
    public K2703055BillSummary getBill() {
        return bill;
    }

    /** @return the delivery date, or null for a cart preview */
    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    /** @return the delivery time slot, or null for a cart preview */
    public K2703055TimeSlot getTimeSlot() {
        return timeSlot;
    }

    /** @return true if delivery details are present (invoice of a placed order) */
    public boolean hasDelivery() {
        return deliveryDate != null && timeSlot != null;
    }
}
