package lk.freshmart.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.model.K2703055Category;

/**
 * Tests that the default strategies hold exactly the Table 1 values and that
 * the registry reports a missing strategy clearly.
 */
class K2703055PricingStrategyRegistryTest {

    private final K2703055PricingStrategyRegistry registry = K2703055PricingStrategyRegistry.withDefaultStrategies();

    @Test
    @DisplayName("Vegetables: fee 300, minimum 2,000, discount 5%, tax 5%")
    void vegetablesMatchTableOne() {
        assertRates(K2703055Category.VEGETABLES, "300.00", "2000.00", "0.05", "0.05");
    }

    @Test
    @DisplayName("Fruits: fee 350, minimum 2,500, discount 5%, tax 5%")
    void fruitsMatchTableOne() {
        assertRates(K2703055Category.FRUITS, "350.00", "2500.00", "0.05", "0.05");
    }

    @Test
    @DisplayName("Dairy: fee 400, minimum 3,000, discount 8%, tax 8%")
    void dairyMatchesTableOne() {
        assertRates(K2703055Category.DAIRY, "400.00", "3000.00", "0.08", "0.08");
    }

    @Test
    @DisplayName("Household Essentials: fee 500, minimum 4,000, discount 10%, tax 10%")
    void householdMatchesTableOne() {
        assertRates(K2703055Category.HOUSEHOLD_ESSENTIALS, "500.00", "4000.00", "0.10", "0.10");
    }

    @Test
    @DisplayName("Asking for an unregistered category gives a clear error")
    void missingStrategyIsReported() {
        K2703055PricingStrategyRegistry empty = new K2703055PricingStrategyRegistry();
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> empty.getStrategy(K2703055Category.DAIRY));
        assertEquals("No pricing strategy is registered for Dairy.", error.getMessage());
    }

    private void assertRates(K2703055Category category, String fee, String minimum, String discount, String tax) {
        K2703055PricingStrategy strategy = registry.getStrategy(category);
        assertEquals(category, strategy.getCategory());
        assertEquals(new BigDecimal(fee), strategy.getDeliveryFee());
        assertEquals(new BigDecimal(minimum), strategy.getMinimumOrderValue());
        assertEquals(new BigDecimal(discount), strategy.getDiscountRate());
        assertEquals(new BigDecimal(tax), strategy.getTaxRate());
    }
}
