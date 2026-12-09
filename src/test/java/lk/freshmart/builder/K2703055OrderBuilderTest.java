package lk.freshmart.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055TimeSlot;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.service.K2703055BillingService;
import lk.freshmart.state.K2703055OrderStatus;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * Tests that {@link K2703055OrderBuilder#build()} enforces every order rule
 * (report section 3.1). "Today" is fixed to Tue 08 Dec 2026.
 */
class K2703055OrderBuilderTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Colombo");
    private static final Clock CLOCK = Clock.fixed(
            ZonedDateTime.of(2026, 12, 8, 10, 0, 0, 0, ZONE).toInstant(), ZONE);
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    private final K2703055OrderIdGenerator ids = new K2703055OrderIdGenerator();
    private final K2703055BillingService billing =
            new K2703055BillingService(K2703055PricingStrategyRegistry.withDefaultStrategies());
    private final K2703055Customer customer = new K2703055Customer("200012345678", "Nimal Perera",
            "0771234567", "No. 12, Temple Road, Nugegoda", "nimal.perera@example.com");

    // Vegetables 420.00 x 5 = 2,100.00, above the Vegetables minimum of 2,000.00.
    private final K2703055Product carrots = product("VEG-001", K2703055Category.VEGETABLES, "420.00", 40);

    @Test
    @DisplayName("A valid order is built with an ID, the Placed state and its items")
    void validOrderIsBuilt() {
        K2703055Order order = validBuilder().build();

        assertEquals("ORD-1001", order.getOrderId());
        assertEquals(K2703055OrderStatus.PLACED, order.getStatus());
        assertEquals(1, order.getItems().size());
        assertEquals(5, order.getItems().get(0).getQuantity());
        assertEquals(TODAY.plusDays(1), order.getDeliveryDate());
        assertEquals(K2703055TimeSlot.MORNING, order.getTimeSlot());
        assertEquals(40, carrots.getStockQuantity(), "building does not touch stock; placing does");
    }

    @Test
    @DisplayName("Adding the same product twice adds up the quantity")
    void sameProductIsMerged() {
        K2703055Order order = newBuilder().forCustomer(customer).addItem(carrots, 2).addItem(carrots, 3)
                .deliveryDate(TODAY.plusDays(1)).timeSlot(K2703055TimeSlot.MORNING).build();
        assertEquals(1, order.getItems().size());
        assertEquals(5, order.getItems().get(0).getQuantity());
    }

    @Test
    @DisplayName("An order without products is rejected")
    void emptyOrderIsRejected() {
        Map<String, String> errors = errorsOf(newBuilder().forCustomer(customer)
                .deliveryDate(TODAY.plusDays(1)).timeSlot(K2703055TimeSlot.MORNING));
        assertEquals("Your order must contain at least one product.", errors.get("items"));
    }

    @Test
    @DisplayName("A Low Stock product is rejected (assumption 4)")
    void lowStockProductIsRejected() {
        K2703055Product beans = product("VEG-003", K2703055Category.VEGETABLES, "500.00", 3); // Low Stock
        Map<String, String> errors = errorsOf(validBuilder().addItem(beans, 1));
        assertEquals("Test VEG-003 is low stock. Only In Stock products can be ordered.",
                errors.get("stock.VEG-003"));
    }

    @Test
    @DisplayName("An Out of Stock product is rejected")
    void outOfStockProductIsRejected() {
        K2703055Product apples = product("FRU-003", K2703055Category.FRUITS, "600.00", 0);
        Map<String, String> errors = errorsOf(validBuilder().addItem(apples, 1));
        assertTrue(errors.containsKey("stock.FRU-003"));
    }

    @Test
    @DisplayName("A quantity above the stock is rejected (assumption 10)")
    void quantityAboveStockIsRejected() {
        K2703055Product milk = product("DAI-001", K2703055Category.DAIRY, "520.00", 10);
        Map<String, String> errors = errorsOf(validBuilder().addItem(milk, 11));
        assertEquals("You asked for 11 of Test DAI-001, but only 10 are in stock.",
                errors.get("quantity.DAI-001"));
    }

    @Test
    @DisplayName("Same-day delivery is rejected")
    void sameDayIsRejected() {
        Map<String, String> errors = errorsOf(validBuilder().deliveryDate(TODAY));
        assertEquals("Same-day delivery is not available. Please choose a date from tomorrow.",
                errors.get("deliveryDate"));
    }

    @Test
    @DisplayName("A past delivery date is rejected")
    void pastDateIsRejected() {
        Map<String, String> errors = errorsOf(validBuilder().deliveryDate(TODAY.minusDays(1)));
        assertEquals("The delivery date cannot be in the past.", errors.get("deliveryDate"));
    }

    @Test
    @DisplayName("A delivery date 15 days ahead is rejected (assumption 8)")
    void fifteenDaysAheadIsRejected() {
        Map<String, String> errors = errorsOf(validBuilder().deliveryDate(TODAY.plusDays(15)));
        assertEquals("Delivery can be booked at most 14 days ahead (latest 22 Dec 2026).",
                errors.get("deliveryDate"));
    }

    @Test
    @DisplayName("Boundary: tomorrow is accepted")
    void tomorrowIsAccepted() {
        K2703055Order order = validBuilder().deliveryDate(TODAY.plusDays(1)).build();
        assertEquals(LocalDate.of(2026, 12, 9), order.getDeliveryDate());
    }

    @Test
    @DisplayName("Boundary: exactly 14 days ahead is accepted")
    void fourteenDaysAheadIsAccepted() {
        K2703055Order order = validBuilder().deliveryDate(TODAY.plusDays(14)).build();
        assertEquals(LocalDate.of(2026, 12, 22), order.getDeliveryDate());
    }

    @Test
    @DisplayName("No delivery date is rejected")
    void missingDateIsRejected() {
        Map<String, String> errors = errorsOf(validBuilder().deliveryDate(null));
        assertEquals("Please choose a delivery date.", errors.get("deliveryDate"));
    }

    @Test
    @DisplayName("No time slot is rejected")
    void missingTimeSlotIsRejected() {
        Map<String, String> errors = errorsOf(validBuilder().timeSlot(null));
        assertEquals("Please choose a delivery time slot.", errors.get("timeSlot"));
    }

    /*
     * Assumption 1 – minimum order value = highest minimum among the categories.
     * Vegetables 420.00 x 5 = 2,100.00 + Household 1,100.00 x 1 = 1,100.00
     * Product total = 3,200.00. Minimums: Vegetables 2,000, Household 4,000 -> 4,000.
     * 3,200.00 < 4,000.00, short by 800.00 -> rejected (even though Vegetables alone would pass).
     */
    @Test
    @DisplayName("A product total below the highest category minimum is rejected (assumption 1)")
    void belowMinimumOrderValueIsRejected() {
        K2703055Product soap = product("HOU-002", K2703055Category.HOUSEHOLD_ESSENTIALS, "1100.00", 30);
        Map<String, String> errors = errorsOf(validBuilder().addItem(soap, 1));
        assertEquals("The minimum order value for these categories is LKR 4,000.00, but the product total"
                + " is LKR 3,200.00. Please add LKR 800.00 more.", errors.get("minimumOrder"));
    }

    /* Exactly the minimum: Vegetables 400.00 x 5 = 2,000.00 = minimum 2,000.00 -> accepted. */
    @Test
    @DisplayName("Boundary: a product total exactly at the minimum is accepted")
    void exactlyMinimumIsAccepted() {
        K2703055Product onions = product("VEG-002", K2703055Category.VEGETABLES, "400.00", 40);
        K2703055Order order = newBuilder().forCustomer(customer).addItem(onions, 5)
                .deliveryDate(TODAY.plusDays(1)).timeSlot(K2703055TimeSlot.EVENING).build();
        assertEquals(K2703055OrderStatus.PLACED, order.getStatus());
    }

    @Test
    @DisplayName("Several broken rules are all reported in one exception")
    void severalErrorsAreReportedTogether() {
        K2703055Product beans = product("VEG-003", K2703055Category.VEGETABLES, "500.00", 3);
        K2703055Product milk = product("DAI-001", K2703055Category.DAIRY, "520.00", 10);
        K2703055OrderBuilder builder = newBuilder()            // no customer
                .addItem(beans, 1)                             // Low Stock
                .addItem(milk, 11)                             // above stock
                .deliveryDate(TODAY);                          // same day, and no time slot

        Map<String, String> errors = errorsOf(builder);

        assertEquals(5, errors.size(), errors.toString());
        assertTrue(errors.containsKey("customer"));
        assertTrue(errors.containsKey("stock.VEG-003"));
        assertTrue(errors.containsKey("quantity.DAI-001"));
        assertTrue(errors.containsKey("deliveryDate"));
        assertTrue(errors.containsKey("timeSlot"));
        assertEquals("ORD-1001", ids.nextId(), "a rejected order must not use up an order ID");
    }

    @Test
    @DisplayName("The earliest and latest selectable dates are tomorrow and 14 days ahead")
    void selectableDateRange() {
        assertEquals(LocalDate.of(2026, 12, 9), K2703055OrderBuilder.earliestDeliveryDate(TODAY));
        assertEquals(LocalDate.of(2026, 12, 22), K2703055OrderBuilder.latestDeliveryDate(TODAY));
        assertFalse(K2703055OrderBuilder.latestDeliveryDate(TODAY).isAfter(TODAY.plusDays(14)));
    }

    // ---- helpers -------------------------------------------------------

    private K2703055OrderBuilder newBuilder() {
        return new K2703055OrderBuilder(ids, billing, CLOCK);
    }

    /** A builder that would pass: 5 carrots, tomorrow morning. */
    @Test
    @DisplayName("A new order can only start in the Placed status")
    void initialStatusMustBePlaced() {
        assertEquals(K2703055OrderStatus.PLACED,
                validBuilder().initialStatus(K2703055OrderStatus.PLACED).build().getStatus());

        Map<String, String> errors = errorsOf(validBuilder().initialStatus(K2703055OrderStatus.DELIVERED));
        assertEquals("A new order must start in the Placed status.", errors.get("initialStatus"));
    }

    private K2703055OrderBuilder validBuilder() {
        return newBuilder().forCustomer(customer).addItem(carrots, 5)
                .deliveryDate(TODAY.plusDays(1)).timeSlot(K2703055TimeSlot.MORNING);
    }

    private static Map<String, String> errorsOf(K2703055OrderBuilder builder) {
        return assertThrows(K2703055ValidationException.class, builder::build).getFieldErrors();
    }

    private static K2703055Product product(String id, K2703055Category category, String price, int stock) {
        return new K2703055Product(id, "Test " + id, category, new BigDecimal(price), stock);
    }
}
