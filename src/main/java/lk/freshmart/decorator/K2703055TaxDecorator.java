package lk.freshmart.decorator;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * DECORATOR pattern – <b>Concrete Decorator</b> for bill step 4: tax.
 *
 * <p>Rule (assumption 3): tax is worked out per category, on that category's
 * product value <b>after</b> the discount (taken from the wrapped layers), at
 * the category's own tax rate. The delivery fee is not taxed. Each
 * category's tax is rounded to 2 dp (HALF_UP).</p>
 */
public class K2703055TaxDecorator extends K2703055BillDecorator {

    private final Map<K2703055Category, BigDecimal> taxByCategory = new EnumMap<>(K2703055Category.class);
    private final BigDecimal totalTax;

    /**
     * Adds the tax layer.
     *
     * @param wrapped the bill to wrap (normally the delivery fee layer)
     * @param pricing the pricing strategies
     */
    public K2703055TaxDecorator(K2703055Bill wrapped, K2703055PricingStrategyRegistry pricing) {
        super(wrapped, pricing);
        BigDecimal total = K2703055Money.ZERO;
        for (Map.Entry<K2703055Category, BigDecimal> entry : wrapped.getProductValueByCategory().entrySet()) {
            BigDecimal rate = pricing.getStrategy(entry.getKey()).getTaxRate();
            BigDecimal tax = K2703055Money.round(entry.getValue().multiply(rate));
            taxByCategory.put(entry.getKey(), tax);
            total = total.add(tax);
        }
        this.totalTax = total;
    }

    /** Amount after tax = wrapped amount + total tax (the final payable). */
    @Override
    public BigDecimal getAmount() {
        return wrapped.getAmount().add(totalTax);
    }

    /** Adds one tax line per category. */
    @Override
    public List<K2703055BillLine> getBreakdown() {
        List<K2703055BillLine> lines = wrapped.getBreakdown();
        for (Map.Entry<K2703055Category, BigDecimal> entry : taxByCategory.entrySet()) {
            BigDecimal rate = pricing.getStrategy(entry.getKey()).getTaxRate();
            lines.add(new K2703055BillLine(K2703055BillLineType.TAX,
                    "Tax – " + entry.getKey().getDisplayName() + " (" + K2703055Money.formatPercent(rate) + ")",
                    entry.getValue()));
        }
        return lines;
    }
}
