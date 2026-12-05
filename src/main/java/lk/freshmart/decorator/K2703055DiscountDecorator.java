package lk.freshmart.decorator;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.strategy.K2703055PricingStrategy;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * DECORATOR pattern – <b>Concrete Decorator</b> for bill step 2: the
 * category discount.
 *
 * <p>Rule (brief + assumption 5): if the order's product total is
 * <b>strictly more than</b> LKR 10,000, each category's product value is
 * reduced by that category's own discount rate (read from its pricing
 * strategy). Otherwise no discount is given. Each category's discount is
 * rounded to 2 dp (HALF_UP).</p>
 *
 * <p>This layer also reports the <b>discounted</b> value per category, which
 * the tax layer uses as its tax base (assumption 3).</p>
 */
public class K2703055DiscountDecorator extends K2703055BillDecorator {

    /** The product total must be above this for a discount (brief). */
    public static final BigDecimal DISCOUNT_THRESHOLD = K2703055Money.of("10000.00");

    private final boolean eligible;
    private final Map<K2703055Category, BigDecimal> discountByCategory = new EnumMap<>(K2703055Category.class);
    private final BigDecimal totalDiscount;

    /**
     * Adds the discount layer.
     *
     * @param wrapped the bill to wrap (normally the product total bill)
     * @param pricing the pricing strategies
     */
    public K2703055DiscountDecorator(K2703055Bill wrapped, K2703055PricingStrategyRegistry pricing) {
        super(wrapped, pricing);
        Map<K2703055Category, BigDecimal> values = wrapped.getProductValueByCategory();
        BigDecimal productTotal = values.values().stream().reduce(K2703055Money.ZERO, BigDecimal::add);
        this.eligible = productTotal.compareTo(DISCOUNT_THRESHOLD) > 0;

        BigDecimal total = K2703055Money.ZERO;
        if (eligible) {
            for (Map.Entry<K2703055Category, BigDecimal> entry : values.entrySet()) {
                BigDecimal rate = pricing.getStrategy(entry.getKey()).getDiscountRate();
                BigDecimal discount = K2703055Money.round(entry.getValue().multiply(rate));
                discountByCategory.put(entry.getKey(), discount);
                total = total.add(discount);
            }
        }
        this.totalDiscount = total;
    }

    /**
     * Tells whether the order qualified for the discount.
     *
     * @return true if the product total was above LKR 10,000
     */
    public boolean isEligible() {
        return eligible;
    }

    /** Amount after discount = wrapped amount − total discount. */
    @Override
    public BigDecimal getAmount() {
        return wrapped.getAmount().subtract(totalDiscount);
    }

    /** Adds one discount line per category (or one "not eligible" line). */
    @Override
    public List<K2703055BillLine> getBreakdown() {
        List<K2703055BillLine> lines = wrapped.getBreakdown();
        if (!eligible) {
            lines.add(new K2703055BillLine(K2703055BillLineType.DISCOUNT,
                    "Discount (product total not above " + K2703055Money.format(DISCOUNT_THRESHOLD) + ")",
                    K2703055Money.ZERO));
            return lines;
        }
        for (Map.Entry<K2703055Category, BigDecimal> entry : discountByCategory.entrySet()) {
            K2703055PricingStrategy strategy = pricing.getStrategy(entry.getKey());
            lines.add(new K2703055BillLine(K2703055BillLineType.DISCOUNT,
                    "Discount – " + entry.getKey().getDisplayName()
                            + " (" + K2703055Money.formatPercent(strategy.getDiscountRate()) + ")",
                    entry.getValue().negate()));
        }
        return lines;
    }

    /** Each category's value minus its own discount (the tax base). */
    @Override
    public Map<K2703055Category, BigDecimal> getProductValueByCategory() {
        Map<K2703055Category, BigDecimal> values = wrapped.getProductValueByCategory();
        for (Map.Entry<K2703055Category, BigDecimal> entry : discountByCategory.entrySet()) {
            values.put(entry.getKey(), values.get(entry.getKey()).subtract(entry.getValue()));
        }
        return values;
    }
}
