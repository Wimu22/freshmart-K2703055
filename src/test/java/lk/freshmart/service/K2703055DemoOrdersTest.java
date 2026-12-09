package lk.freshmart.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.model.K2703055Order;
import lk.freshmart.repository.K2703055CustomerRepository;
import lk.freshmart.repository.K2703055OrderRepository;
import lk.freshmart.repository.K2703055ProductRepository;
import lk.freshmart.repository.K2703055SeedData;
import lk.freshmart.state.K2703055OrderStatus;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * Checks that the walkthrough data is created through the real order rules
 * and ends in the four intended states.
 */
class K2703055DemoOrdersTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Colombo");
    private static final String NIC = K2703055SeedData.DEMO_CUSTOMER_NIC;

    private final K2703055ProductRepository products = new K2703055ProductRepository();
    private final K2703055CustomerRepository customers = new K2703055CustomerRepository();

    @Test
    @DisplayName("The demo customer gets four orders in four different states")
    void fourOrdersInDifferentStates() {
        K2703055DemoClock clock = clockAt(LocalDateTime.of(2026, 12, 9, 14, 0));
        K2703055OrderService orders = loadDemo(clock);

        List<K2703055OrderStatus> statuses = orders.getOrderHistory(NIC).stream()
                .map(K2703055Order::getStatus).toList();   // newest first
        assertEquals(List.of(K2703055OrderStatus.PLACED, K2703055OrderStatus.OUT_FOR_DELIVERY,
                K2703055OrderStatus.CANCELLED, K2703055OrderStatus.DELIVERED), statuses);
        assertTrue(clock.isLive(), "the clock follows real time after loading");
    }

    @Test
    @DisplayName("Notifications, audit log, invoices and stock all follow from the demo orders")
    void sideEffectsAreConsistent() {
        K2703055OrderService orders = loadDemo(clockAt(LocalDateTime.of(2026, 12, 9, 14, 0)));

        assertEquals(10, orders.getNotifications().getNotifications(NIC).size());
        assertEquals(4, orders.getNotifications().getUnreadCount(NIC), "updates on ORD-1003 and ORD-1004");
        assertEquals(10, orders.getAuditLog().getEntries().size());

        // ORD-1001 is LKR 11,220.00, above LKR 10,000, so each category's discount applies.
        assertEquals(new BigDecimal("764.60"), orders.getInvoice("ORD-1001").getBill().getDiscount());

        // Stock: delivered and open orders keep their units; the cancelled order's units came back.
        assertEquals(32, products.findById("VEG-001").orElseThrow().getStockQuantity());
        assertEquals(8, products.findById("FRU-002").orElseThrow().getStockQuantity());
        assertEquals(30, products.findById("FRU-001").orElseThrow().getStockQuantity());
    }

    @Test
    @DisplayName("Loading also works just after midnight")
    void worksJustAfterMidnight() {
        assertDoesNotThrow(() -> loadDemo(clockAt(LocalDateTime.of(2026, 12, 9, 0, 10))));
    }

    private K2703055OrderService loadDemo(K2703055DemoClock clock) {
        K2703055SeedData.loadProducts(products);
        K2703055SeedData.loadCustomers(customers);
        K2703055BillingService billing =
                new K2703055BillingService(K2703055PricingStrategyRegistry.withDefaultStrategies());
        K2703055OrderService orders = new K2703055OrderService(new K2703055OrderRepository(), billing,
                new K2703055InvoiceGenerator(billing), clock);
        K2703055DemoOrders.load(orders, products, customers, clock);
        return orders;
    }

    private static K2703055DemoClock clockAt(LocalDateTime time) {
        return new K2703055DemoClock(Clock.fixed(time.atZone(ZONE).toInstant(), ZONE));
    }
}
