package lk.freshmart.decorator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055OrderItem;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * DECORATOR pattern – the abstract <b>Decorator</b>.
 *
 * <p>Wraps another {@link K2703055Bill} (the base bill or another layer) and,
 * by default, passes every call straight through to it. Each concrete layer
 * overrides only what it changes: the amount, the breakdown and, for the
 * discount layer, the product value per category.</p>
 *
 * <p>Every layer also receives the pricing strategy registry, so it reads
 * category rates through the Strategy pattern instead of hard-coding them.</p>
 */
public abstract class K2703055BillDecorator implements K2703055Bill {

    /** The bill being wrapped. */
    protected final K2703055Bill wrapped;

    /** Where the layer looks up each category's rates. */
    protected final K2703055PricingStrategyRegistry pricing;

    /**
     * Wraps a bill.
     *
     * @param wrapped the bill to add a layer to
     * @param pricing the pricing strategies to use
     */
    protected K2703055BillDecorator(K2703055Bill wrapped, K2703055PricingStrategyRegistry pricing) {
        if (wrapped == null || pricing == null) {
            throw new IllegalArgumentException("A bill and a pricing registry are required.");
        }
        this.wrapped = wrapped;
        this.pricing = pricing;
    }

    /** {@inheritDoc} */
    @Override
    public BigDecimal getAmount() {
        return wrapped.getAmount();
    }

    /** {@inheritDoc} */
    @Override
    public List<K2703055BillLine> getBreakdown() {
        return wrapped.getBreakdown();
    }

    /** {@inheritDoc} */
    @Override
    public List<K2703055OrderItem> getItems() {
        return wrapped.getItems();
    }

    /** {@inheritDoc} */
    @Override
    public Map<K2703055Category, BigDecimal> getProductValueByCategory() {
        return wrapped.getProductValueByCategory();
    }
}
