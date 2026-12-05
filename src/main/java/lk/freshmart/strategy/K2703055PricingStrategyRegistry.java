package lk.freshmart.strategy;

import java.util.EnumMap;
import java.util.Map;

import lk.freshmart.model.K2703055Category;

/**
 * STRATEGY pattern – the place the <b>Context</b> (the billing code) gets
 * its strategies from.
 *
 * <p>The registry maps each category to the pricing strategy that holds its
 * Table 1 rules. Billing code asks the registry for "the strategy for this
 * category" and then only uses the {@link K2703055PricingStrategy} interface.
 * It never contains category names, rates or if/else per category.</p>
 *
 * <p><b>Data structure choice:</b> an {@link EnumMap}. Its keys are the
 * category enum values, so lookups are a simple array access (very fast),
 * it cannot hold keys that are not categories, and it always lists the
 * categories in the order they are declared.</p>
 *
 * <p><b>How to change a rate or add a category WITHOUT changing billing
 * code:</b></p>
 * <ul>
 *   <li><b>Change a rate:</b> edit the constant in that category's strategy
 *       class (e.g. {@link K2703055DairyPricingStrategy}), or register a
 *       different strategy object for the category with {@link #register}.
 *       The billing classes are not touched.</li>
 *   <li><b>Add a category:</b> (1) add a value to the category enum,
 *       (2) write one new class that implements
 *       {@link K2703055PricingStrategy}, and (3) register it in
 *       {@link #withDefaultStrategies()}. The billing service and the bill
 *       decorators work unchanged, because they only talk to the interface
 *       and this registry.</li>
 * </ul>
 */
public class K2703055PricingStrategyRegistry {

    private final Map<K2703055Category, K2703055PricingStrategy> strategies =
            new EnumMap<>(K2703055Category.class);

    /**
     * Creates a registry with the Table 1 strategy registered for every
     * category.
     *
     * @return the ready-to-use registry
     */
    public static K2703055PricingStrategyRegistry withDefaultStrategies() {
        K2703055PricingStrategyRegistry registry = new K2703055PricingStrategyRegistry();
        registry.register(new K2703055VegetablesPricingStrategy());
        registry.register(new K2703055FruitsPricingStrategy());
        registry.register(new K2703055DairyPricingStrategy());
        registry.register(new K2703055HouseholdPricingStrategy());
        return registry;
    }

    /**
     * Adds a strategy, or replaces the one already registered for the same
     * category (this is how a strategy is swapped at run time).
     *
     * @param strategy the strategy to use for {@code strategy.getCategory()}
     */
    public void register(K2703055PricingStrategy strategy) {
        if (strategy == null || strategy.getCategory() == null) {
            throw new IllegalArgumentException("A strategy with a category is required.");
        }
        strategies.put(strategy.getCategory(), strategy);
    }

    /**
     * Returns the pricing strategy for a category.
     *
     * @param category the category
     * @return its strategy
     * @throws IllegalStateException if no strategy is registered for the category
     */
    public K2703055PricingStrategy getStrategy(K2703055Category category) {
        K2703055PricingStrategy strategy = strategies.get(category);
        if (strategy == null) {
            throw new IllegalStateException("No pricing strategy is registered for " + category + ".");
        }
        return strategy;
    }
}
