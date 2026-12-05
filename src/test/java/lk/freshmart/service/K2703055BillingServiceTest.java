package lk.freshmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.decorator.K2703055BillLine;
import lk.freshmart.decorator.K2703055BillLineType;
import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055OrderItem;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.strategy.K2703055PricingStrategy;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * Tests for the bill calculation (report section 2.6, Strategy 3.3 and
 * Decorator 3.5).
 *
 * <p>Every expected value was worked out by hand first; the working is in
 * the comment above each test. Rates (Table 1): Vegetables 5%/5% fee 300,
 * Fruits 5%/5% fee 350, Dairy 8%/8% fee 400, Household 10%/10% fee 500.</p>
 */
class K2703055BillingServiceTest {

    private K2703055PricingStrategyRegistry registry;
    private K2703055BillingService billing;

    @BeforeEach
    void setUp() {
        registry = K2703055PricingStrategyRegistry.withDefaultStrategies();
        billing = new K2703055BillingService(registry);
    }

    /*
     * Vegetables only: 420.00 x 5 = 2,100.00 (not above 10,000 -> no discount)
     * Discount      = 0.00
     * Delivery fee  = 300.00 (Vegetables)
     * Tax           = 5% x 2,100.00 = 105.00
     * Final payable = 2,100.00 - 0.00 + 300.00 + 105.00 = 2,505.00
     */
    @Test
    @DisplayName("Single category under LKR 10,000: no discount")
    void singleCategoryUnderThresholdHasNoDiscount() {
        K2703055BillSummary bill = billing.calculate(List.of(
                item("VEG-001", K2703055Category.VEGETABLES, "420.00", 5)));

        assertEquals(money("2100.00"), bill.getProductTotal());
        assertEquals(money("0.00"), bill.getDiscount());
        assertFalse(bill.isDiscountApplied());
        assertEquals(money("300.00"), bill.getDeliveryFee());
        assertEquals(money("105.00"), bill.getTax());
        assertEquals(money("2505.00"), bill.getFinalPayable());
    }

    /*
     * Dairy only: 1,000.00 x 10 = 10,000.00 (exactly 10,000 is NOT above -> no discount, assumption 5)
     * Discount      = 0.00
     * Delivery fee  = 400.00 (Dairy)
     * Tax           = 8% x 10,000.00 = 800.00
     * Final payable = 10,000.00 + 400.00 + 800.00 = 11,200.00
     */
    @Test
    @DisplayName("Product total exactly LKR 10,000: no discount")
    void productTotalExactlyTenThousandHasNoDiscount() {
        K2703055BillSummary bill = billing.calculate(List.of(
                item("DAI-001", K2703055Category.DAIRY, "1000.00", 10)));

        assertEquals(money("10000.00"), bill.getProductTotal());
        assertEquals(money("0.00"), bill.getDiscount());
        assertEquals(money("400.00"), bill.getDeliveryFee());
        assertEquals(money("800.00"), bill.getTax());
        assertEquals(money("11200.00"), bill.getFinalPayable());
    }

    /*
     * Dairy only: 1,000.01 x 10 = 10,000.10 (just above 10,000 -> discount applies)
     * Discount      = 8% x 10,000.10 = 800.008 -> 800.01 (HALF_UP)
     * Discounted    = 10,000.10 - 800.01 = 9,200.09
     * Delivery fee  = 400.00
     * Tax           = 8% x 9,200.09 = 736.0072 -> 736.01 (on the DISCOUNTED value, assumption 3)
     * Final payable = 9,200.09 + 400.00 + 736.01 = 10,336.10
     */
    @Test
    @DisplayName("Product total just over LKR 10,000: discount applied before tax")
    void productTotalJustOverTenThousandGetsDiscount() {
        K2703055BillSummary bill = billing.calculate(List.of(
                item("DAI-001", K2703055Category.DAIRY, "1000.01", 10)));

        assertEquals(money("10000.10"), bill.getProductTotal());
        assertTrue(bill.isDiscountApplied());
        assertEquals(money("800.01"), bill.getDiscount());
        assertEquals(money("400.00"), bill.getDeliveryFee());
        assertEquals(money("736.01"), bill.getTax());
        assertEquals(money("10336.10"), bill.getFinalPayable());
    }

    /*
     * Mixed order:
     *   Vegetables  420.00 x 10 = 4,200.00
     *   Fruits      950.00 x  4 = 3,800.00
     *   Household 1,100.00 x  3 = 3,300.00
     *   Product total           = 11,300.00 (above 10,000 -> discount)
     * Discount per category (own rate):
     *   Vegetables 5% x 4,200 = 210.00 | Fruits 5% x 3,800 = 190.00 | Household 10% x 3,300 = 330.00
     *   Total discount = 730.00
     * Discounted values: 3,990.00 | 3,610.00 | 2,970.00
     * Tax per category on discounted value:
     *   Vegetables 5% = 199.50 | Fruits 5% = 180.50 | Household 10% = 297.00 -> total 677.00
     * Delivery fee = highest of 300, 350, 500 = 500.00 (assumption 2)
     * Final payable = 11,300.00 - 730.00 + 500.00 + 677.00 = 11,747.00
     */
    @Test
    @DisplayName("Mixed categories over LKR 10,000: per-category discount and tax, highest delivery fee")
    void mixedCategoryOrderUsesEachCategoryRateAndHighestDeliveryFee() {
        K2703055BillSummary bill = billing.calculate(List.of(
                item("VEG-001", K2703055Category.VEGETABLES, "420.00", 10),
                item("FRU-002", K2703055Category.FRUITS, "950.00", 4),
                item("HOU-002", K2703055Category.HOUSEHOLD_ESSENTIALS, "1100.00", 3)));

        assertEquals(money("11300.00"), bill.getProductTotal());
        assertEquals(money("730.00"), bill.getDiscount());
        assertEquals(money("500.00"), bill.getDeliveryFee());
        assertEquals(money("677.00"), bill.getTax());
        assertEquals(money("11747.00"), bill.getFinalPayable());

        // Each category's own lines are on the bill.
        assertEquals(List.of(money("-210.00"), money("-190.00"), money("-330.00")),
                amountsOf(bill, K2703055BillLineType.DISCOUNT));
        assertEquals(List.of(money("199.50"), money("180.50"), money("297.00")),
                amountsOf(bill, K2703055BillLineType.TAX));
    }

    /*
     * Same billing service object, only the registry entry for Vegetables is swapped.
     * Vegetables 420.00 x 30 = 12,600.00
     * Default strategy (5% discount, 5% tax, fee 300):
     *   discount 630.00 -> 11,970.00; tax 5% = 598.50; final = 11,970.00 + 300.00 + 598.50 = 12,868.50
     * Promo strategy (20% discount, 0% tax, fee 0):
     *   discount 2,520.00 -> 10,080.00; tax 0.00; fee 0.00; final = 10,080.00
     */
    @Test
    @DisplayName("A pricing strategy can be swapped without changing billing code")
    void swappingAStrategyChangesTheBillWithoutChangingBillingCode() {
        List<K2703055OrderItem> items = List.of(item("VEG-001", K2703055Category.VEGETABLES, "420.00", 30));

        K2703055BillSummary before = billing.calculate(items);
        assertEquals(money("12868.50"), before.getFinalPayable());

        registry.register(new K2703055PromoVegetablesPricingStrategy());
        K2703055BillSummary after = billing.calculate(items);

        assertEquals(money("2520.00"), after.getDiscount());
        assertEquals(money("0.00"), after.getDeliveryFee());
        assertEquals(money("0.00"), after.getTax());
        assertEquals(money("10080.00"), after.getFinalPayable());
    }

    /*
     * Decorator order check: lines must appear as
     * product total -> discount(s) -> delivery fee -> tax(es).
     */
    @Test
    @DisplayName("Bill layers are applied in the brief's order")
    void billLinesFollowTheRequiredOrder() {
        K2703055BillSummary bill = billing.calculate(List.of(
                item("VEG-001", K2703055Category.VEGETABLES, "420.00", 10),
                item("DAI-001", K2703055Category.DAIRY, "520.00", 20)));

        int previous = -1;
        for (K2703055BillLine line : bill.getBreakdown()) {
            int current = line.getType().ordinal();
            assertTrue(current >= previous, "Line out of order: " + line);
            previous = current;
        }
        assertEquals(K2703055BillLineType.PRODUCT_TOTAL, bill.getBreakdown().get(0).getType());
    }

    /*
     * Final payable must always equal product total - discount + delivery fee + tax.
     * Dairy 520.00 x 20 = 10,400.00 -> discount 832.00 -> 9,568.00; fee 400.00; tax 8% = 765.44
     * Final = 10,400.00 - 832.00 + 400.00 + 765.44 = 10,733.44
     */
    @Test
    @DisplayName("Final payable equals the sum of the separate amounts")
    void finalPayableEqualsSumOfParts() {
        K2703055BillSummary bill = billing.calculate(List.of(
                item("DAI-001", K2703055Category.DAIRY, "520.00", 20)));

        BigDecimal expected = bill.getProductTotal().subtract(bill.getDiscount())
                .add(bill.getDeliveryFee()).add(bill.getTax());
        assertEquals(expected, bill.getFinalPayable());
        assertEquals(money("10733.44"), bill.getFinalPayable());
    }

    /* An empty cart: every amount is 0.00 and there is no delivery fee. */
    @Test
    @DisplayName("Empty item list gives an all-zero bill")
    void emptyItemListGivesZeroBill() {
        K2703055BillSummary bill = billing.calculate(new ArrayList<>());

        assertEquals(money("0.00"), bill.getProductTotal());
        assertEquals(money("0.00"), bill.getDeliveryFee());
        assertEquals(money("0.00"), bill.getTax());
        assertEquals(money("0.00"), bill.getFinalPayable());
    }

    /*
     * Assumption 1: minimum order value of a mixed order = highest minimum among its categories.
     * Vegetables (2,000) + Household (4,000) -> 4,000.00.
     * Product total 420 x 2 + 650 x 1 = 1,490.00 -> 2,510.00 below the minimum.
     */
    @Test
    @DisplayName("Minimum order value is the highest among the order's categories")
    void minimumOrderValueIsHighestAmongCategories() {
        K2703055BillSummary bill = billing.calculate(List.of(
                item("VEG-001", K2703055Category.VEGETABLES, "420.00", 2),
                item("HOU-001", K2703055Category.HOUSEHOLD_ESSENTIALS, "650.00", 1)));

        assertEquals(money("4000.00"), bill.getMinimumOrderValue());
        assertFalse(bill.meetsMinimumOrderValue());
        assertEquals(money("2510.00"), bill.getAmountBelowMinimum());
    }

    // ------------------------------------------------------------------ helpers

    private static K2703055OrderItem item(String id, K2703055Category category, String price, int quantity) {
        K2703055Product product = new K2703055Product(id, "Test " + id, category, new BigDecimal(price), 100);
        return new K2703055OrderItem(product, quantity);
    }

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    private static List<BigDecimal> amountsOf(K2703055BillSummary bill, K2703055BillLineType type) {
        List<BigDecimal> amounts = new ArrayList<>();
        for (K2703055BillLine line : bill.getBreakdown()) {
            if (line.getType() == type) {
                amounts.add(line.getAmount());
            }
        }
        return amounts;
    }

    /** A replacement Vegetables strategy used only to prove strategies are swappable. */
    static class K2703055PromoVegetablesPricingStrategy implements K2703055PricingStrategy {

        @Override
        public K2703055Category getCategory() {
            return K2703055Category.VEGETABLES;
        }

        @Override
        public BigDecimal getDeliveryFee() {
            return money("0.00");
        }

        @Override
        public BigDecimal getMinimumOrderValue() {
            return money("1000.00");
        }

        @Override
        public BigDecimal getDiscountRate() {
            return new BigDecimal("0.20");
        }

        @Override
        public BigDecimal getTaxRate() {
            return BigDecimal.ZERO;
        }
    }
}
