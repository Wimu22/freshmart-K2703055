package lk.freshmart.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for the cart rules: only In Stock products (assumption 4) and never
 * more than the units in stock (assumption 10).
 */
class K2703055CartTest {

    private final K2703055Cart cart = new K2703055Cart();

    @Test
    @DisplayName("Adding the same product twice increases one line")
    void addingSameProductTwiceMergesLines() {
        K2703055Product carrots = product("VEG-001", 40);
        cart.add(carrots, 2);
        cart.add(carrots, 3);

        assertEquals(1, cart.getItems().size());
        assertEquals(5, cart.getQuantity("VEG-001"));
        assertEquals(5, cart.getTotalQuantity());
    }

    @Test
    @DisplayName("Low Stock products cannot be added (assumption 4)")
    void lowStockProductIsRejected() {
        K2703055Product beans = product("VEG-003", 3); // 3 units -> Low Stock
        K2703055ValidationException error = assertThrows(K2703055ValidationException.class,
                () -> cart.add(beans, 1));
        assertEquals("Test VEG-003 is low stock and cannot be ordered.", error.getMessage());
        assertTrue(cart.isEmpty());
    }

    @Test
    @DisplayName("Out of Stock products cannot be added")
    void outOfStockProductIsRejected() {
        K2703055Product apples = product("FRU-003", 0);
        assertThrows(K2703055ValidationException.class, () -> cart.add(apples, 1));
        assertTrue(cart.isEmpty());
    }

    @Test
    @DisplayName("Quantity cannot exceed the units in stock (assumption 10)")
    void quantityCannotExceedStock() {
        K2703055Product mangoes = product("FRU-002", 12);
        cart.add(mangoes, 12);

        K2703055ValidationException error = assertThrows(K2703055ValidationException.class,
                () -> cart.add(mangoes, 1));
        assertEquals("Only 12 unit(s) of Test FRU-002 are in stock.", error.getMessage());
        assertEquals(12, cart.getQuantity("FRU-002"));
    }

    @Test
    @DisplayName("Quantity must be at least 1")
    void quantityMustBeAtLeastOne() {
        cart.add(product("DAI-001", 50), 1);
        assertThrows(K2703055ValidationException.class, () -> cart.setQuantity("DAI-001", 0));
        assertEquals(1, cart.getQuantity("DAI-001"));
    }

    @Test
    @DisplayName("Cart lines become order items with the same price and quantity")
    void cartConvertsToOrderItems() {
        cart.add(product("DAI-001", 50), 3);
        K2703055OrderItem item = cart.toOrderItems().get(0);

        assertEquals("DAI-001", item.getProductId());
        assertEquals(3, item.getQuantity());
        assertEquals(new BigDecimal("1560.00"), item.getLineTotal()); // 520.00 x 3
    }

    private static K2703055Product product(String id, int stock) {
        return new K2703055Product(id, "Test " + id, K2703055Category.DAIRY, new BigDecimal("520.00"), stock);
    }
}
