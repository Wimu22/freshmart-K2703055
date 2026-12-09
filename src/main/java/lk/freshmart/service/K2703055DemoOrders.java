package lk.freshmart.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lk.freshmart.model.K2703055Cart;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055TimeSlot;
import lk.freshmart.repository.K2703055CustomerRepository;
import lk.freshmart.repository.K2703055ProductRepository;
import lk.freshmart.repository.K2703055SeedData;

/**
 * Creates a realistic order history for the demo customer, so every screen
 * (My orders, notifications, invoices, admin Orders and audit log) has data
 * for the walkthrough and screenshots.
 *
 * <p>The orders are made exactly as a real customer and administrator would
 * make them: through {@link K2703055OrderService}, so the Builder checks every
 * rule, the State classes control each status change, the Observers create
 * the notifications and audit log, stock is reduced and restored, and each
 * order gets its invoice. A {@link K2703055DemoClock} supplies past times.</p>
 *
 * <table>
 *   <caption>Demo orders (times relative to the day the app starts)</caption>
 *   <tr><th>Order</th><th>Final status</th><th>Story</th></tr>
 *   <tr><td>ORD-1001</td><td>Delivered</td><td>placed 6 days ago, over LKR 10,000 so discounted</td></tr>
 *   <tr><td>ORD-1002</td><td>Cancelled</td><td>placed 3 days ago, cancelled 45 minutes later</td></tr>
 *   <tr><td>ORD-1003</td><td>Out for Delivery</td><td>placed yesterday for delivery today</td></tr>
 *   <tr><td>ORD-1004</td><td>Placed</td><td>placed 25 minutes ago, delivery in 2 days</td></tr>
 * </table>
 *
 * <p>Notifications for the first two orders are marked read, so the demo
 * customer logs in to 4 unread updates (ORD-1003 and ORD-1004).</p>
 */
public final class K2703055DemoOrders {

    private K2703055DemoOrders() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Places and advances the four demo orders, then sets the clock live.
     *
     * @param orders    the order service (must use {@code clock})
     * @param products  the seeded products
     * @param customers the seeded customers
     * @param clock     the clock used by the order service
     */
    public static void load(K2703055OrderService orders, K2703055ProductRepository products,
                            K2703055CustomerRepository customers, K2703055DemoClock clock) {
        K2703055Customer customer = customers.findByNic(K2703055SeedData.DEMO_CUSTOMER_NIC).orElseThrow();
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate today = now.toLocalDate();

        // ORD-1001: mixed order of LKR 11,220 (discount applies), delivered.
        clock.setTo(today.minusDays(6).atTime(9, 15));
        K2703055Cart cart = new K2703055Cart();
        add(cart, products, "VEG-001", 5);
        add(cart, products, "FRU-002", 4);
        add(cart, products, "DAI-001", 6);
        add(cart, products, "HOU-002", 2);
        K2703055Order delivered = orders.placeOrder(customer, cart, today.minusDays(4), K2703055TimeSlot.MORNING);
        clock.setTo(today.minusDays(6).atTime(11, 5));
        orders.confirmOrder(delivered.getOrderId());
        clock.setTo(today.minusDays(4).atTime(8, 20));
        orders.dispatchOrder(delivered.getOrderId());
        clock.setTo(today.minusDays(4).atTime(10, 40));
        orders.deliverOrder(delivered.getOrderId());

        // ORD-1002: fruit order of LKR 3,420, cancelled by the customer while still Placed.
        clock.setTo(today.minusDays(3).atTime(18, 20));
        add(cart, products, "FRU-001", 4);
        add(cart, products, "FRU-002", 2);
        K2703055Order cancelled = orders.placeOrder(customer, cart, today.minusDays(1), K2703055TimeSlot.EVENING);
        clock.setTo(today.minusDays(3).atTime(19, 5));
        orders.cancelOrder(customer.getNic(), cancelled.getOrderId());

        // The customer has already seen the updates about the older orders.
        orders.getNotifications().markAllRead(customer.getNic());

        // ORD-1003: dairy order of LKR 3,160, on its way today.
        clock.setTo(today.minusDays(1).atTime(16, 40));
        add(cart, products, "DAI-001", 4);
        add(cart, products, "DAI-003", 12);
        K2703055Order onTheWay = orders.placeOrder(customer, cart, today, K2703055TimeSlot.MORNING);
        clock.setTo(today.minusDays(1).atTime(17, 25));
        orders.confirmOrder(onTheWay.getOrderId());
        clock.setTo(now.minusMinutes(40));
        orders.dispatchOrder(onTheWay.getOrderId());

        // ORD-1004: vegetable order of LKR 2,380, just placed.
        clock.setTo(now.minusMinutes(25));
        add(cart, products, "VEG-001", 3);
        add(cart, products, "VEG-002", 4);
        orders.placeOrder(customer, cart, today.plusDays(2), K2703055TimeSlot.AFTERNOON);

        clock.goLive();
    }

    /** Puts a seeded product in the cart (placing an order empties the cart again). */
    private static void add(K2703055Cart cart, K2703055ProductRepository products, String productId,
                            int quantity) {
        cart.add(products.findById(productId).orElseThrow(), quantity);
    }
}
