package lk.freshmart.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lk.freshmart.builder.K2703055OrderBuilder;
import lk.freshmart.builder.K2703055OrderIdGenerator;
import lk.freshmart.model.K2703055Cart;
import lk.freshmart.model.K2703055CartItem;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055TimeSlot;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.observer.K2703055CustomerNotificationObserver;
import lk.freshmart.observer.K2703055OrderAuditLogObserver;
import lk.freshmart.repository.K2703055OrderRepository;
import lk.freshmart.state.K2703055OrderStatus;

/**
 * Everything to do with orders (report sections 2.4 and 2.5).
 *
 * <ul>
 *   <li><b>Place an order</b>: the BUILDER checks every rule and creates the
 *       order (Placed, observers attached); the order then takes the units
 *       out of stock; the bill is calculated (Strategy + Decorator) and the
 *       invoice created; the cart is emptied.</li>
 *   <li><b>History and cancel</b> for customers; <b>confirm, dispatch,
 *       deliver</b> for administrators. Each status change is checked by the
 *       order's STATE object and reported to the OBSERVERS automatically.</li>
 * </ul>
 */
public class K2703055OrderService {

    private final K2703055OrderRepository orders;
    private final K2703055BillingService billing;
    private final K2703055InvoiceGenerator invoiceGenerator;
    private final Clock clock;
    private final K2703055OrderIdGenerator idGenerator = new K2703055OrderIdGenerator();
    private final K2703055CustomerNotificationObserver notifications;
    private final K2703055OrderAuditLogObserver auditLog;

    /** One invoice per order, keyed by order ID (created when the order is placed). */
    private final Map<String, K2703055Invoice> invoicesByOrderId = new HashMap<>();

    /**
     * Creates the service and its two observers.
     *
     * @param orders           the order store
     * @param billing          calculates bills and the minimum order value
     * @param invoiceGenerator creates invoices
     * @param clock            tells what "today" and "now" are
     */
    public K2703055OrderService(K2703055OrderRepository orders, K2703055BillingService billing,
                                K2703055InvoiceGenerator invoiceGenerator, Clock clock) {
        this.orders = orders;
        this.billing = billing;
        this.invoiceGenerator = invoiceGenerator;
        this.clock = clock;
        this.notifications = new K2703055CustomerNotificationObserver(clock);
        this.auditLog = new K2703055OrderAuditLogObserver(clock);
    }

    /**
     * Places an order for everything in the cart.
     *
     * @param customer     the customer placing the order
     * @param cart         the customer's cart (emptied on success)
     * @param deliveryDate the chosen delivery date
     * @param timeSlot     the chosen time slot
     * @return the placed order
     * @throws K2703055ValidationException listing every broken order rule (nothing changes)
     */
    public K2703055Order placeOrder(K2703055Customer customer, K2703055Cart cart,
                                    LocalDate deliveryDate, K2703055TimeSlot timeSlot) {
        K2703055OrderBuilder builder = new K2703055OrderBuilder(idGenerator, billing, clock)
                .forCustomer(customer)
                .deliveryDate(deliveryDate)
                .timeSlot(timeSlot)
                .initialStatus(K2703055OrderStatus.PLACED)
                .withObserver(notifications)
                .withObserver(auditLog);
        for (K2703055CartItem item : cart.getItems()) {
            builder.addItem(item.getProduct(), item.getQuantity());
        }
        K2703055Order order = builder.build();   // throws if any rule is broken

        order.place();                            // reduces stock, notifies "Placed"
        orders.save(order);
        invoicesByOrderId.put(order.getOrderId(), invoiceGenerator.generate(order));
        cart.clear();
        return order;
    }

    /**
     * Returns a customer's order history, newest first.
     *
     * @param nic the customer's NIC
     * @return the customer's orders
     */
    public List<K2703055Order> getOrderHistory(String nic) {
        List<K2703055Order> history = orders.findByCustomer(nic);
        Collections.reverse(history);
        return history;
    }

    /**
     * Returns every order, newest first (admin Orders screen).
     *
     * @return all orders
     */
    public List<K2703055Order> getAllOrders() {
        List<K2703055Order> all = orders.findAll();
        Collections.reverse(all);
        return all;
    }

    /**
     * Finds an order by ID.
     *
     * @param orderId the order ID
     * @return the order, or an empty Optional
     */
    public Optional<K2703055Order> findOrder(String orderId) {
        return orders.findById(orderId);
    }

    /**
     * Cancels one of the customer's own orders; the stock is restored.
     *
     * @param nic     the NIC of the customer asking
     * @param orderId the order to cancel
     * @return the cancelled order
     * @throws K2703055ValidationException if the order does not exist or belongs to someone else
     * @throws lk.freshmart.state.K2703055OrderTransitionException if it can no longer be cancelled
     */
    public K2703055Order cancelOrder(String nic, String orderId) {
        K2703055Order order = getOrder(orderId);
        if (!order.getCustomer().getNic().equals(nic)) {
            throw new K2703055ValidationException("orderId", "Order " + orderId + " is not one of your orders.");
        }
        order.cancel();
        return order;
    }

    /**
     * Confirms an order (administrator).
     *
     * @param orderId the order
     * @return the order
     * @throws lk.freshmart.state.K2703055OrderTransitionException if not allowed now
     */
    public K2703055Order confirmOrder(String orderId) {
        K2703055Order order = getOrder(orderId);
        order.confirm();
        return order;
    }

    /**
     * Sends an order out for delivery (administrator).
     *
     * @param orderId the order
     * @return the order
     * @throws lk.freshmart.state.K2703055OrderTransitionException if not allowed now
     */
    public K2703055Order dispatchOrder(String orderId) {
        K2703055Order order = getOrder(orderId);
        order.dispatch();
        return order;
    }

    /**
     * Marks an order as delivered (administrator).
     *
     * @param orderId the order
     * @return the order
     * @throws lk.freshmart.state.K2703055OrderTransitionException if not allowed now
     */
    public K2703055Order deliverOrder(String orderId) {
        K2703055Order order = getOrder(orderId);
        order.deliver();
        return order;
    }

    /**
     * Returns the invoice created when the order was placed.
     *
     * @param orderId the order
     * @return the invoice
     */
    public K2703055Invoice getInvoice(String orderId) {
        K2703055Invoice invoice = invoicesByOrderId.get(orderId);
        if (invoice == null) {
            throw new K2703055ValidationException("orderId", "Order " + orderId + " was not found.");
        }
        return invoice;
    }

    /**
     * Returns the amount the customer pays for an order.
     *
     * @param orderId the order
     * @return the final payable amount in LKR
     */
    public BigDecimal getFinalPayable(String orderId) {
        return getInvoice(orderId).getBill().getFinalPayable();
    }

    /** @return the observer that stores customer notifications */
    public K2703055CustomerNotificationObserver getNotifications() {
        return notifications;
    }

    /** @return the observer that keeps the audit log */
    public K2703055OrderAuditLogObserver getAuditLog() {
        return auditLog;
    }

    /** Looks up an order or reports a friendly "not found" error. */
    private K2703055Order getOrder(String orderId) {
        return orders.findById(orderId).orElseThrow(() ->
                new K2703055ValidationException("orderId", "Order " + orderId + " was not found."));
    }
}
