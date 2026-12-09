package lk.freshmart.builder;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055Order;
import lk.freshmart.model.K2703055OrderItem;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055TimeSlot;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.observer.K2703055OrderObserver;
import lk.freshmart.service.K2703055BillingService;
import lk.freshmart.state.K2703055OrderStatus;
import lk.freshmart.state.K2703055PlacedState;

/**
 * BUILDER pattern (report section 3.1): builds a {@link K2703055Order} step
 * by step and only lets a valid order come out.
 *
 * <pre>
 * K2703055Order order = new K2703055OrderBuilder(ids, billing, clock)
 *         .forCustomer(customer)
 *         .addItem(carrots, 5)
 *         .addItem(milk, 2)
 *         .deliveryDate(tomorrow)
 *         .timeSlot(K2703055TimeSlot.MORNING)
 *         .initialStatus(K2703055OrderStatus.PLACED)
 *         .withObserver(notifier)
 *         .build();
 * </pre>
 *
 * <p>The steps only collect values. {@link #build()} then checks <b>every</b>
 * order rule and, if any are broken, throws ONE
 * {@link K2703055ValidationException} that lists all of them, so the
 * customer can fix everything at once:</p>
 * <ul>
 *   <li>at least one product;</li>
 *   <li>every product In Stock (assumption 4: Low Stock is not enough);</li>
 *   <li>each quantity at least 1 and not more than the stock (assumption 10);</li>
 *   <li>a delivery date and a time slot are chosen;</li>
 *   <li>the date is from tomorrow up to {@value #MAX_DAYS_AHEAD} days ahead
 *       (no same-day, no past dates – assumption 8);</li>
 *   <li>the product total reaches the highest minimum order value among the
 *       order's categories (assumption 1);</li>
 *   <li>the initial status is Placed (assumption 6: every order starts as
 *       Placed; later statuses are only reached through the State pattern).</li>
 * </ul>
 * <p>On success it gives the order an ID, starts it in the Placed state and
 * attaches the observers. Use a new builder for each order.</p>
 */
public class K2703055OrderBuilder {

    /** Latest delivery date, counted in days from today (assumption 8). */
    public static final int MAX_DAYS_AHEAD = 14;

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final K2703055OrderIdGenerator ids;
    private final K2703055BillingService billing;
    private final Clock clock;

    private K2703055Customer customer;
    /** Product -> quantity; adding the same product twice adds up its quantity. */
    private final Map<K2703055Product, Integer> quantities = new LinkedHashMap<>();
    private LocalDate deliveryDate;
    private K2703055TimeSlot timeSlot;
    private K2703055OrderStatus initialStatus = K2703055OrderStatus.PLACED;
    private final List<K2703055OrderObserver> observers = new ArrayList<>();

    /**
     * Creates an empty builder.
     *
     * @param ids     hands out the order ID
     * @param billing used for the minimum order value (assumption 1)
     * @param clock   tells the builder what "today" is
     */
    public K2703055OrderBuilder(K2703055OrderIdGenerator ids, K2703055BillingService billing, Clock clock) {
        this.ids = ids;
        this.billing = billing;
        this.clock = clock;
    }

    /**
     * Sets the customer placing the order.
     *
     * @param customer the customer
     * @return this builder
     */
    public K2703055OrderBuilder forCustomer(K2703055Customer customer) {
        this.customer = customer;
        return this;
    }

    /**
     * Adds units of a product. Adding the same product again adds to its quantity.
     *
     * @param product  the product; must not be null
     * @param quantity the units wanted (checked in {@link #build()})
     * @return this builder
     */
    public K2703055OrderBuilder addItem(K2703055Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        quantities.merge(product, quantity, Integer::sum);
        return this;
    }

    /**
     * Sets the delivery date.
     *
     * @param deliveryDate the date (checked in {@link #build()})
     * @return this builder
     */
    public K2703055OrderBuilder deliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    /**
     * Sets the delivery time slot.
     *
     * @param timeSlot the slot (checked in {@link #build()})
     * @return this builder
     */
    public K2703055OrderBuilder timeSlot(K2703055TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
        return this;
    }

    /**
     * Adds an observer to attach to the finished order.
     *
     * @param observer the observer
     * @return this builder
     */
    public K2703055OrderBuilder withObserver(K2703055OrderObserver observer) {
        observers.add(observer);
        return this;
    }

    /**
     * Sets the status the new order starts in. Placed is the default and the
     * only allowed value; anything else is reported by {@link #build()}.
     *
     * @param status the initial status
     * @return this builder
     */
    public K2703055OrderBuilder initialStatus(K2703055OrderStatus status) {
        this.initialStatus = status;
        return this;
    }

    /**
     * Checks every order rule and creates the order.
     *
     * @return a new order in the Placed state, with the observers attached
     * @throws K2703055ValidationException listing every broken rule
     */
    public K2703055Order build() {
        Map<String, String> errors = new LinkedHashMap<>();
        if (customer == null) {
            errors.put("customer", "The order must belong to a customer.");
        }
        List<K2703055OrderItem> items = checkItems(errors);
        checkDeliveryDate(errors);
        if (timeSlot == null) {
            errors.put("timeSlot", "Please choose a delivery time slot.");
        }
        checkMinimumOrderValue(errors, items);
        if (initialStatus != K2703055OrderStatus.PLACED) {
            errors.put("initialStatus", "A new order must start in the Placed status.");
        }
        if (!errors.isEmpty()) {
            throw new K2703055ValidationException(errors);
        }

        K2703055Order order = new K2703055Order(ids.nextId(), customer, items, deliveryDate, timeSlot,
                new K2703055PlacedState(), clock);
        for (K2703055OrderObserver observer : observers) {
            order.attach(observer);
        }
        return order;
    }

    /** Checks each product's stock status and quantity; returns the valid lines. */
    private List<K2703055OrderItem> checkItems(Map<String, String> errors) {
        List<K2703055OrderItem> items = new ArrayList<>();
        if (quantities.isEmpty()) {
            errors.put("items", "Your order must contain at least one product.");
            return items;
        }
        for (Map.Entry<K2703055Product, Integer> entry : quantities.entrySet()) {
            K2703055Product product = entry.getKey();
            int quantity = entry.getValue();
            String id = product.getProductId();
            if (!product.isInStock()) {
                errors.put("stock." + id, product.getName() + " is "
                        + product.getStockStatus().getDisplayName().toLowerCase()
                        + ". Only In Stock products can be ordered.");
            } else if (quantity < 1) {
                errors.put("quantity." + id, "The quantity of " + product.getName() + " must be at least 1.");
            } else if (quantity > product.getStockQuantity()) {
                errors.put("quantity." + id, "You asked for " + quantity + " of " + product.getName()
                        + ", but only " + product.getStockQuantity() + " are in stock.");
            }
            if (quantity >= 1) {
                items.add(new K2703055OrderItem(product, quantity));
            }
        }
        return items;
    }

    /** Delivery date: chosen, not past, not today, at most 14 days ahead. */
    private void checkDeliveryDate(Map<String, String> errors) {
        LocalDate today = LocalDate.now(clock);
        if (deliveryDate == null) {
            errors.put("deliveryDate", "Please choose a delivery date.");
        } else if (deliveryDate.isBefore(today)) {
            errors.put("deliveryDate", "The delivery date cannot be in the past.");
        } else if (deliveryDate.isEqual(today)) {
            errors.put("deliveryDate", "Same-day delivery is not available. Please choose a date from tomorrow.");
        } else if (deliveryDate.isAfter(latestDeliveryDate(today))) {
            errors.put("deliveryDate", "Delivery can be booked at most " + MAX_DAYS_AHEAD
                    + " days ahead (latest " + latestDeliveryDate(today).format(DATE) + ").");
        }
    }

    /** Product total must reach the highest minimum among the categories (assumption 1). */
    private void checkMinimumOrderValue(Map<String, String> errors, List<K2703055OrderItem> items) {
        if (items.isEmpty()) {
            return;
        }
        BigDecimal total = K2703055Money.ZERO;
        for (K2703055OrderItem item : items) {
            total = total.add(item.getLineTotal());
        }
        BigDecimal minimum = billing.getMinimumOrderValue(items);
        if (total.compareTo(minimum) < 0) {
            errors.put("minimumOrder", "The minimum order value for these categories is "
                    + K2703055Money.format(minimum) + ", but the product total is "
                    + K2703055Money.format(total) + ". Please add "
                    + K2703055Money.format(minimum.subtract(total)) + " more.");
        }
    }

    /**
     * Returns the earliest date a customer may choose (tomorrow).
     *
     * @param today today's date
     * @return the earliest delivery date
     */
    public static LocalDate earliestDeliveryDate(LocalDate today) {
        return today.plusDays(1);
    }

    /**
     * Returns the latest date a customer may choose (14 days ahead).
     *
     * @param today today's date
     * @return the latest delivery date
     */
    public static LocalDate latestDeliveryDate(LocalDate today) {
        return today.plusDays(MAX_DAYS_AHEAD);
    }
}
