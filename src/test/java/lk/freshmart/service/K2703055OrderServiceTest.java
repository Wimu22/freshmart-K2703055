package lk.freshmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.model.K2703055Cart;
import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055TimeSlot;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.repository.K2703055OrderRepository;
import lk.freshmart.state.K2703055OrderStatus;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * Tests the full place / history / cancel flow of the order service.
 */
class K2703055OrderServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Colombo");
    private static final Clock CLOCK = Clock.fixed(
            ZonedDateTime.of(2026, 12, 8, 10, 0, 0, 0, ZONE).toInstant(), ZONE);

    private final K2703055BillingService billing =
            new K2703055BillingService(K2703055PricingStrategyRegistry.withDefaultStrategies());
    private final K2703055OrderService service = new K2703055OrderService(new K2703055OrderRepository(),
            billing, new K2703055InvoiceGenerator(billing), CLOCK);
    private final K2703055Customer customer = new K2703055Customer("200012345678", "Nimal Perera",
            "0771234567", "No. 12, Temple Road, Nugegoda", "nimal.perera@example.com");
    private final K2703055Product carrots = new K2703055Product("VEG-001", "Carrots 1kg",
            K2703055Category.VEGETABLES, new BigDecimal("420.00"), 40);

    /* Vegetables 420.00 x 5 = 2,100.00; no discount; delivery 300.00; tax 5% = 105.00; final 2,505.00. */
    @Test
    @DisplayName("Placing an order reduces stock, empties the cart and creates the invoice")
    void placeOrder() {
        K2703055Cart cart = new K2703055Cart();
        cart.add(carrots, 5);

        K2703055Order order = service.placeOrder(customer, cart, LocalDate.of(2026, 12, 10),
                K2703055TimeSlot.AFTERNOON);

        assertEquals("ORD-1001", order.getOrderId());
        assertEquals(35, carrots.getStockQuantity());
        assertTrue(cart.isEmpty());
        assertEquals(new BigDecimal("2505.00"), service.getFinalPayable("ORD-1001"));
        assertEquals(LocalDate.of(2026, 12, 10), service.getInvoice("ORD-1001").getDeliveryDate());
        assertEquals(1, service.getOrderHistory(customer.getNic()).size());
        assertEquals(1, service.getNotifications().getUnreadCount(customer.getNic()));
        assertEquals(1, service.getAuditLog().getEntries().size());
    }

    @Test
    @DisplayName("A rejected order changes nothing: cart, stock and history stay the same")
    void rejectedOrderChangesNothing() {
        K2703055Cart cart = new K2703055Cart();
        cart.add(carrots, 5);

        assertThrows(K2703055ValidationException.class,
                () -> service.placeOrder(customer, cart, LocalDate.of(2026, 12, 8), null));

        assertEquals(40, carrots.getStockQuantity());
        assertEquals(5, cart.getQuantity("VEG-001"));
        assertTrue(service.getOrderHistory(customer.getNic()).isEmpty());
    }

    @Test
    @DisplayName("Customers can cancel only their own orders; admin advances the status")
    void cancelAndAdvance() {
        K2703055Cart cart = new K2703055Cart();
        cart.add(carrots, 5);
        K2703055Order order = service.placeOrder(customer, cart, LocalDate.of(2026, 12, 10),
                K2703055TimeSlot.EVENING);

        assertThrows(K2703055ValidationException.class,
                () -> service.cancelOrder("199912345678", order.getOrderId()));
        service.confirmOrder(order.getOrderId());
        service.cancelOrder(customer.getNic(), order.getOrderId());

        assertEquals(K2703055OrderStatus.CANCELLED, order.getStatus());
        assertEquals(40, carrots.getStockQuantity());
    }
}
