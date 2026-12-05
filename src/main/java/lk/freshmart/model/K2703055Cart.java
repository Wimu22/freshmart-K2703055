package lk.freshmart.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The logged-in customer's shopping cart.
 *
 * <p>Rules checked here:</p>
 * <ul>
 *   <li>Only <b>In Stock</b> products can be added (business rule,
 *       assumption 4: Low Stock and Out of Stock cannot be ordered).</li>
 *   <li>A line's quantity is at least 1 and never more than the units in
 *       stock (assumption 10).</li>
 * </ul>
 *
 * <p><b>Data structure choice:</b> a {@link LinkedHashMap} keyed by product
 * ID. Adding a product that is already in the cart finds its line in O(1)
 * and just increases the quantity (no duplicate lines), and the cart lists
 * items in the order the customer added them.</p>
 */
public class K2703055Cart {

    private final Map<String, K2703055CartItem> itemsByProductId = new LinkedHashMap<>();

    /**
     * Adds units of a product, or increases its quantity if already in the cart.
     *
     * @param product  the product to add
     * @param quantity units to add (at least 1)
     * @throws K2703055ValidationException if the product is not In Stock or
     *         there are not enough units
     */
    public void add(K2703055Product product, int quantity) {
        K2703055Validation.requireNonNull(product, "product", "Product");
        if (!product.isInStock()) {
            throw new K2703055ValidationException("product",
                    product.getName() + " is " + product.getStockStatus().getDisplayName().toLowerCase()
                            + " and cannot be ordered.");
        }
        K2703055CartItem existing = itemsByProductId.get(product.getProductId());
        int newQuantity = (existing == null ? 0 : existing.getQuantity()) + quantity;
        checkQuantity(product, newQuantity);
        if (existing == null) {
            itemsByProductId.put(product.getProductId(), new K2703055CartItem(product, newQuantity));
        } else {
            existing.setQuantity(newQuantity);
        }
    }

    /**
     * Sets the quantity of a product already in the cart.
     *
     * @param productId the product's ID
     * @param quantity  the new quantity (1 up to the units in stock)
     * @throws K2703055ValidationException if the product is not in the cart or the quantity is invalid
     */
    public void setQuantity(String productId, int quantity) {
        K2703055CartItem item = itemsByProductId.get(productId);
        if (item == null) {
            throw new K2703055ValidationException("product", "This product is not in your cart.");
        }
        checkQuantity(item.getProduct(), quantity);
        item.setQuantity(quantity);
    }

    /**
     * Removes a product from the cart.
     *
     * @param productId the product's ID
     */
    public void remove(String productId) {
        itemsByProductId.remove(productId);
    }

    /** Empties the cart (e.g. after an order is placed). */
    public void clear() {
        itemsByProductId.clear();
    }

    /** @return true if the cart has no items */
    public boolean isEmpty() {
        return itemsByProductId.isEmpty();
    }

    /** @return the cart lines in the order they were added */
    public List<K2703055CartItem> getItems() {
        return new ArrayList<>(itemsByProductId.values());
    }

    /** @return the total number of units in the cart (shown on the sidebar badge) */
    public int getTotalQuantity() {
        int total = 0;
        for (K2703055CartItem item : itemsByProductId.values()) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * Returns how many units of a product are in the cart.
     *
     * @param productId the product's ID
     * @return the quantity, or 0 if not in the cart
     */
    public int getQuantity(String productId) {
        K2703055CartItem item = itemsByProductId.get(productId);
        return item == null ? 0 : item.getQuantity();
    }

    /**
     * Turns the cart into order items (price snapshots) for billing.
     *
     * @return one order item per cart line
     */
    public List<K2703055OrderItem> toOrderItems() {
        List<K2703055OrderItem> items = new ArrayList<>();
        for (K2703055CartItem item : itemsByProductId.values()) {
            items.add(item.toOrderItem());
        }
        return items;
    }

    private static void checkQuantity(K2703055Product product, int quantity) {
        if (quantity < 1) {
            throw new K2703055ValidationException("quantity", "Quantity must be at least 1.");
        }
        if (quantity > product.getStockQuantity()) {
            throw new K2703055ValidationException("quantity", "Only " + product.getStockQuantity()
                    + " unit(s) of " + product.getName() + " are in stock.");
        }
    }
}
