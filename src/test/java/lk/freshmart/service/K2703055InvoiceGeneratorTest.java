package lk.freshmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055OrderItem;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * Tests that an invoice contains every field the brief requires.
 */
class K2703055InvoiceGeneratorTest {

    private final K2703055InvoiceGenerator generator = new K2703055InvoiceGenerator(
            new K2703055BillingService(K2703055PricingStrategyRegistry.withDefaultStrategies()));

    private final K2703055Customer customer = new K2703055Customer("200012345678", "Nimal Perera",
            "0771234567", "No. 12, Temple Road, Nugegoda", "nimal.perera@example.com");

    /*
     * Same mixed order as the billing test:
     * product total 11,300.00, discount 730.00, delivery 500.00, tax 677.00, final 11,747.00.
     */
    @Test
    @DisplayName("Invoice holds customer details, product lines and every bill amount")
    void invoiceContainsAllRequiredFields() {
        K2703055Invoice invoice = generator.generate("PREVIEW", customer, mixedOrder());

        assertEquals("200012345678", invoice.getCustomerNic());
        assertEquals("Nimal Perera", invoice.getCustomerName());
        assertEquals("0771234567", invoice.getCustomerContact());
        assertEquals("No. 12, Temple Road, Nugegoda", invoice.getCustomerAddress());
        assertEquals("nimal.perera@example.com", invoice.getCustomerEmail());
        assertEquals(3, invoice.getItems().size());
        assertEquals(new BigDecimal("11747.00"), invoice.getBill().getFinalPayable());

        String text = generator.toText(invoice);
        assertTrue(text.contains("VEG-001"));
        assertTrue(text.contains("Household Ess"));
        assertTrue(text.contains("LKR 1,100.00"));            // unit price
        assertTrue(text.contains("LKR 11,300.00"));           // product total
        assertTrue(text.contains("- LKR 730.00"));            // discount
        assertTrue(text.contains("LKR 500.00"));              // delivery fee
        assertTrue(text.contains("LKR 677.00"));              // tax
        assertTrue(text.contains("LKR 11,747.00"));           // final payable
    }

    @Test
    @DisplayName("An invoice needs at least one item")
    void invoiceWithoutItemsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> generator.generate("PREVIEW", customer, List.of()));
    }

    private static List<K2703055OrderItem> mixedOrder() {
        return List.of(
                item("VEG-001", K2703055Category.VEGETABLES, "420.00", 10),
                item("FRU-002", K2703055Category.FRUITS, "950.00", 4),
                item("HOU-002", K2703055Category.HOUSEHOLD_ESSENTIALS, "1100.00", 3));
    }

    private static K2703055OrderItem item(String id, K2703055Category category, String price, int quantity) {
        return new K2703055OrderItem(new K2703055Product(id, "Test " + id, category, new BigDecimal(price), 100),
                quantity);
    }
}
