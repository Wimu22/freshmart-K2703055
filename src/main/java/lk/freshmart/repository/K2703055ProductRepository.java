package lk.freshmart.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055ValidationException;

/**
 * In-memory store of all products (no database is used).
 *
 * <p><b>Data structure choice:</b> a {@link LinkedHashMap} keyed by product
 * ID.</p>
 * <ul>
 *   <li>Lookup, add and remove by ID are O(1) on average, like a
 *       {@code HashMap}. The app looks products up by ID constantly (search
 *       by ID, cart, placing orders, admin edits).</li>
 *   <li>Unlike a plain {@code HashMap}, it keeps insertion order, so the shop
 *       grid and the admin table always list products in a stable,
 *       predictable order instead of jumping around.</li>
 *   <li>Using the ID as the key makes duplicate IDs impossible to store by
 *       accident: {@link #add} checks the key before inserting.</li>
 * </ul>
 */
public class K2703055ProductRepository {

    private final Map<String, K2703055Product> productsById = new LinkedHashMap<>();

    /**
     * Adds a new product.
     *
     * @param product the product to add; its ID must not already exist
     * @throws K2703055ValidationException if the product ID is already used
     */
    public void add(K2703055Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        if (productsById.containsKey(product.getProductId())) {
            throw new K2703055ValidationException("productId",
                    "Product ID " + product.getProductId() + " already exists.");
        }
        productsById.put(product.getProductId(), product);
    }

    /**
     * Replaces the stored product that has the same ID. The product keeps its
     * position in the list.
     *
     * @param product the updated product
     * @throws K2703055ValidationException if no product has that ID
     */
    public void update(K2703055Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        if (!productsById.containsKey(product.getProductId())) {
            throw new K2703055ValidationException("productId",
                    "Product ID " + product.getProductId() + " does not exist.");
        }
        productsById.put(product.getProductId(), product);
    }

    /**
     * Removes a product by ID.
     *
     * @param productId the ID to remove
     * @return true if a product was removed, false if the ID was not found
     */
    public boolean remove(String productId) {
        return productsById.remove(normalise(productId)) != null;
    }

    /**
     * Finds a product by its exact ID (case-insensitive).
     *
     * @param productId the ID to look for
     * @return the product, or an empty Optional if not found
     */
    public Optional<K2703055Product> findById(String productId) {
        return Optional.ofNullable(productsById.get(normalise(productId)));
    }

    /**
     * Tells whether a product ID is already used.
     *
     * @param productId the ID to check
     * @return true if a product with this ID exists
     */
    public boolean exists(String productId) {
        return productsById.containsKey(normalise(productId));
    }

    /**
     * Returns all products in insertion order.
     *
     * @return a copy of the product list (changing it does not affect the store)
     */
    public List<K2703055Product> findAll() {
        return new ArrayList<>(productsById.values());
    }

    /**
     * Returns the products in one category, in insertion order.
     *
     * @param category the category to filter by
     * @return the matching products
     */
    public List<K2703055Product> findByCategory(K2703055Category category) {
        List<K2703055Product> result = new ArrayList<>();
        for (K2703055Product product : productsById.values()) {
            if (product.getCategory() == category) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Searches products whose name or product ID contains the given text
     * (case-insensitive). A blank query returns all products.
     *
     * @param query the search text
     * @return the matching products, in insertion order
     */
    public List<K2703055Product> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<K2703055Product> result = new ArrayList<>();
        for (K2703055Product product : productsById.values()) {
            boolean idMatches = product.getProductId().toLowerCase(Locale.ROOT).contains(needle);
            boolean nameMatches = product.getName().toLowerCase(Locale.ROOT).contains(needle);
            if (idMatches || nameMatches) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Returns the number of stored products.
     *
     * @return the product count
     */
    public int size() {
        return productsById.size();
    }

    /** IDs are stored in upper case, so look-ups are case-insensitive. */
    private static String normalise(String productId) {
        return productId == null ? "" : productId.trim().toUpperCase(Locale.ROOT);
    }
}
