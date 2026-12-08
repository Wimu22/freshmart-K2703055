package lk.freshmart.observer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055OrderItem;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055TimeSlot;
import lk.freshmart.state.K2703055OrderStatus;
import lk.freshmart.state.K2703055OrderTransitionException;
import lk.freshmart.state.K2703055PlacedState;

/**
 * Tests that the order (Subject) notifies every attached observer on every
 * status change, and stops notifying a detached one (report section 3.2).
 */
class K2703055OrderObserverTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Colombo");
    private static final Clock CLOCK = Clock.fixed(
            ZonedDateTime.of(2026, 12, 8, 10, 0, 0, 0, ZONE).toInstant(), ZONE);
    private static final String NIC = "200012345678";

    private final K2703055CustomerNotificationObserver notifier = new K2703055CustomerNotificationObserver(CLOCK);
    private final K2703055OrderAuditLogObserver auditLog = new K2703055OrderAuditLogObserver(CLOCK);
    private K2703055Order order;

    @BeforeEach
    void createOrder() {
        K2703055Product milk = new K2703055Product("DAI-001", "Fresh Milk 1L", K2703055Category.DAIRY,
                new BigDecimal("520.00"), 20);
        K2703055Customer customer = new K2703055Customer(NIC, "Nimal Perera", "0771234567",
                "No. 12, Temple Road, Nugegoda", "nimal.perera@example.com");
        order = new K2703055Order("ORD-1001", customer, List.of(new K2703055OrderItem(milk, 6)),
                LocalDate.of(2026, 12, 9), K2703055TimeSlot.MORNING, new K2703055PlacedState(), CLOCK);
        order.attach(notifier);
        order.attach(auditLog);
    }

    @Test
    @DisplayName("Both observers are notified on placing and on every status change")
    void bothObserversNotifiedOnEveryChange() {
        order.place();
        order.confirm();
        order.dispatch();
        order.deliver();

        List<K2703055Notification> notifications = notifier.getNotifications(NIC);
        assertEquals(4, notifications.size());
        assertEquals(K2703055OrderStatus.DELIVERED, notifications.get(0).getStatus()); // newest first
        assertEquals(K2703055OrderStatus.PLACED, notifications.get(3).getStatus());
        assertEquals("Your order ORD-1001 has been placed for delivery on 09 Dec 2026, Morning (8am – 12pm).",
                notifications.get(3).getMessage());

        assertEquals(List.of(
                "2026-12-08 10:00:00  ORD-1001  placed by Nimal Perera (200012345678)",
                "2026-12-08 10:00:00  ORD-1001  Placed -> Confirmed",
                "2026-12-08 10:00:00  ORD-1001  Confirmed -> Out for Delivery",
                "2026-12-08 10:00:00  ORD-1001  Out for Delivery -> Delivered"), auditLog.getEntries());
    }

    @Test
    @DisplayName("Cancelling notifies the observers with the Cancelled status")
    void cancelIsNotified() {
        order.place();
        order.cancel();
        assertEquals(K2703055OrderStatus.CANCELLED, notifier.getNotifications(NIC).get(0).getStatus());
        assertEquals("Your order ORD-1001 has been cancelled.", notifier.getNotifications(NIC).get(0).getMessage());
        assertTrue(auditLog.getEntries().get(1).endsWith("Placed -> Cancelled"));
    }

    @Test
    @DisplayName("A detached observer is no longer notified")
    void detachedObserverIsNotNotified() {
        List<String> received = new ArrayList<>();
        K2703055OrderObserver recorder = (o, oldStatus, newStatus) -> received.add(String.valueOf(newStatus));
        order.attach(recorder);

        order.place();
        order.detach(recorder);
        order.confirm();

        assertEquals(List.of("Placed"), received);
        assertEquals(2, notifier.getNotifications(NIC).size(), "the other observers still hear about it");
    }

    @Test
    @DisplayName("The first notification has no old status; a rejected change notifies no one")
    void placedHasNoOldStatusAndRejectedChangeIsSilent() {
        List<K2703055OrderStatus> oldStatuses = new ArrayList<>();
        order.attach((o, oldStatus, newStatus) -> oldStatuses.add(oldStatus));

        order.place();
        assertThrows(K2703055OrderTransitionException.class, order::deliver);

        assertEquals(1, oldStatuses.size());
        assertNull(oldStatuses.get(0));
        assertEquals(1, auditLog.getEntries().size());
    }

    @Test
    @DisplayName("Unread count drives the bell badge; listeners receive new notifications")
    void unreadCountAndListener() {
        List<K2703055Notification> toasts = new ArrayList<>();
        notifier.addListener(toasts::add);

        order.place();
        order.confirm();
        assertEquals(2, notifier.getUnreadCount(NIC));
        assertEquals(2, toasts.size());

        notifier.markAllRead(NIC);
        assertEquals(0, notifier.getUnreadCount(NIC));
        assertEquals(0, notifier.getUnreadCount("199912345678"), "other customers see nothing");
    }
}
