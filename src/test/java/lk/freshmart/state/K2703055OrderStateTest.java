package lk.freshmart.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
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

/**
 * Tests the order lifecycle (report section 3.4, assumption 6):
 * Placed -> Confirmed -> Out for Delivery -> Delivered; Cancelled only from
 * Placed or Confirmed; stock restored on cancel (assumption 10).
 */
class K2703055OrderStateTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Colombo");
    private static final Clock CLOCK = Clock.fixed(
            ZonedDateTime.of(2026, 12, 8, 10, 0, 0, 0, ZONE).toInstant(), ZONE);

    private K2703055Product milk;
    private K2703055Order order;

    @BeforeEach
    void placeOrder() {
        milk = new K2703055Product("DAI-001", "Fresh Milk 1L", K2703055Category.DAIRY, new BigDecimal("520.00"), 20);
        K2703055Customer customer = new K2703055Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 12, Temple Road, Nugegoda", "nimal.perera@example.com");
        order = new K2703055Order("ORD-1001", customer, List.of(new K2703055OrderItem(milk, 6)),
                LocalDate.of(2026, 12, 9), K2703055TimeSlot.MORNING, new K2703055PlacedState(), CLOCK);
        order.place();
    }

    @Test
    @DisplayName("Allowed path: Placed -> Confirmed -> Out for Delivery -> Delivered")
    void fullLifecycle() {
        assertEquals(K2703055OrderStatus.PLACED, order.getStatus());
        order.confirm();
        assertEquals(K2703055OrderStatus.CONFIRMED, order.getStatus());
        order.dispatch();
        assertEquals(K2703055OrderStatus.OUT_FOR_DELIVERY, order.getStatus());
        order.deliver();
        assertEquals(K2703055OrderStatus.DELIVERED, order.getStatus());
        assertEquals("Delivered", order.getState().getStatusName());
        assertEquals(4, order.getStatusTimes().size(), "every reached status is time-stamped");
    }

    @Test
    @DisplayName("Placing an order takes the units out of stock")
    void placingReducesStock() {
        assertEquals(14, milk.getStockQuantity()); // 20 - 6
        assertTrue(order.isStockReserved());
    }

    @Test
    @DisplayName("Cancel from Placed is allowed and restores the stock")
    void cancelFromPlaced() {
        order.cancel();
        assertEquals(K2703055OrderStatus.CANCELLED, order.getStatus());
        assertEquals(20, milk.getStockQuantity()); // 14 + 6 restored
    }

    @Test
    @DisplayName("Cancel from Confirmed is allowed and restores the stock")
    void cancelFromConfirmed() {
        order.confirm();
        order.cancel();
        assertEquals(K2703055OrderStatus.CANCELLED, order.getStatus());
        assertEquals(20, milk.getStockQuantity());
    }

    @Test
    @DisplayName("Cancel from Out for Delivery is rejected; status and stock unchanged")
    void cancelFromOutForDeliveryIsRejected() {
        order.confirm();
        order.dispatch();
        K2703055OrderTransitionException error =
                assertThrows(K2703055OrderTransitionException.class, order::cancel);
        assertEquals("This order is out for delivery and can no longer be cancelled.", error.getMessage());
        assertEquals(K2703055OrderStatus.OUT_FOR_DELIVERY, order.getStatus());
        assertEquals(14, milk.getStockQuantity());
    }

    @Test
    @DisplayName("Cancel from Delivered is rejected")
    void cancelFromDeliveredIsRejected() {
        order.confirm();
        order.dispatch();
        order.deliver();
        K2703055OrderTransitionException error =
                assertThrows(K2703055OrderTransitionException.class, order::cancel);
        assertEquals("This order has already been delivered and can no longer be cancelled.", error.getMessage());
        assertEquals(K2703055OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    @DisplayName("Steps cannot be skipped and a cancelled order cannot change again")
    void otherInvalidTransitionsAreRejected() {
        assertThrows(K2703055OrderTransitionException.class, order::dispatch);   // Placed -> OFD
        assertThrows(K2703055OrderTransitionException.class, order::deliver);    // Placed -> Delivered
        order.cancel();
        assertThrows(K2703055OrderTransitionException.class, order::confirm);
        assertThrows(K2703055OrderTransitionException.class, order::cancel);     // twice
        assertEquals(20, milk.getStockQuantity(), "stock is restored only once");
    }

    @Test
    @DisplayName("Each state reports exactly the actions it allows")
    void allowedActionsPerState() {
        assertAllowed(new K2703055PlacedState(), true, false, false, true);
        assertAllowed(new K2703055ConfirmedState(), false, true, false, true);
        assertAllowed(new K2703055OutForDeliveryState(), false, false, true, false);
        assertAllowed(new K2703055DeliveredState(), false, false, false, false);
        assertAllowed(new K2703055CancelledState(), false, false, false, false);
    }

    private static void assertAllowed(K2703055OrderState state, boolean confirm, boolean dispatch,
                                      boolean deliver, boolean cancel) {
        String name = state.getStatusName();
        assertEquals(confirm, state.canConfirm(), name + " confirm");
        assertEquals(dispatch, state.canDispatch(), name + " dispatch");
        assertEquals(deliver, state.canDeliver(), name + " deliver");
        assertEquals(cancel, state.canCancel(), name + " cancel");
        if (!cancel) {
            assertThrows(K2703055OrderTransitionException.class, state::cancel);
        } else {
            assertFalse(state.cancel() == null);
        }
    }
}
