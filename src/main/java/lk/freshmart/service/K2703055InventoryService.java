package lk.freshmart.service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055StockStatus;
import lk.freshmart.model.K2703055Validation;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.repository.K2703055ProductRepository;

/**
 * Administrator operations on products and stock (report section 2.1).
 *
 * <p>The screens never change the repository directly; they go through this
 * service so every rule is checked in one place: unique product IDs, valid
 * prices, non-negative stock, stock status derived from the quantity
 * (assumption 9) and the admin's manual status override.</p>
 *
 * <p>Each "add" or "update" method checks <b>all</b> fields first and only
 * then changes anything. If a value is wrong, every problem is reported
 * together and the product is left exactly as it was.</p>
 */
public class K2703055InventoryService {

    private final K2703055ProductRepository products;

    /**
     * Creates the service.
     *
     * @param products the product store to work on
     */
    public K2703055InventoryService(K2703055ProductRepository products) {
        this.products = products;
    }

    /**
     * Adds a new product. Its stock status is derived from the quantity.
     *
     * @param productId     unique product ID, e.g. "VEG-004"
     * @param name          product name
     * @param category      product category
     * @param unitPrice     price per unit in LKR, greater than zero
     * @param stockQuantity units in stock, zero or more
     * @return the new product
     * @throws K2703055ValidationException listing every invalid field
     */
    public K2703055Product addProduct(String productId, String name, K2703055Category category,
                                      BigDecimal unitPrice, int stockQuantity) {
        Map<String, String> errors = new LinkedHashMap<>();
        addIfError(errors, "productId", checkNewProductId(productId));
        collectDetailErrors(errors, name, category, unitPrice);
        addIfError(errors, "stockQuantity", K2703055Validation.stockQuantityError(stockQuantity));
        throwIfAny(errors);

        K2703055Product product = new K2703055Product(productId, name, category, unitPrice, stockQuantity);
        products.add(product);
        return product;
    }

    /**
     * Changes a product's name, category and price. The ID cannot change, and
     * stock is changed separately with {@link #updateStock}.
     *
     * @param productId the product to change
     * @param name      new name
     * @param category  new category
     * @param unitPrice new price in LKR, greater than zero
     * @return the updated product
     * @throws K2703055ValidationException if the product does not exist or a value is invalid
     */
    public K2703055Product updateProduct(String productId, String name, K2703055Category category,
                                         BigDecimal unitPrice) {
        K2703055Product product = getProduct(productId);
        Map<String, String> errors = new LinkedHashMap<>();
        collectDetailErrors(errors, name, category, unitPrice);
        throwIfAny(errors);

        product.setName(name);
        product.setCategory(category);
        product.setUnitPrice(unitPrice);
        products.update(product);
        return product;
    }

    /**
     * Removes a product.
     *
     * @param productId the product to remove
     * @return the removed product
     * @throws K2703055ValidationException if the product does not exist
     */
    public K2703055Product removeProduct(String productId) {
        K2703055Product product = getProduct(productId);
        products.remove(product.getProductId());
        return product;
    }

    /**
     * Sets the stock quantity; the stock status is derived automatically
     * (assumption 9: 0 = Out of Stock, 1–4 = Low Stock, 5+ = In Stock).
     *
     * @param productId the product to change
     * @param quantity  the new quantity, zero or more
     * @return the updated product
     * @throws K2703055ValidationException if the product does not exist or the quantity is negative
     */
    public K2703055Product updateStockQuantity(String productId, int quantity) {
        return updateStock(productId, quantity, null);
    }

    /**
     * Lets the administrator set the stock status by hand (assumption 9),
     * without changing the quantity.
     *
     * @param productId the product to change
     * @param status    the status to set
     * @return the updated product
     * @throws K2703055ValidationException if the product does not exist, or the product
     *         has 0 units and the status is not Out of Stock
     */
    public K2703055Product overrideStockStatus(String productId, K2703055StockStatus status) {
        K2703055Product product = getProduct(productId);
        product.setStockStatus(status);
        return product;
    }

    /**
     * Updates quantity and, optionally, overrides the status in one step.
     * Used by the "Update stock" dialog.
     *
     * @param productId      the product to change
     * @param quantity       the new quantity, zero or more
     * @param manualStatus   a status chosen by the admin, or {@code null} to
     *                       derive it from the quantity
     * @return the updated product
     * @throws K2703055ValidationException if any value is invalid (nothing is changed)
     */
    public K2703055Product updateStock(String productId, int quantity, K2703055StockStatus manualStatus) {
        K2703055Product product = getProduct(productId);
        Map<String, String> errors = new LinkedHashMap<>();
        addIfError(errors, "stockQuantity", K2703055Validation.stockQuantityError(quantity));
        if (quantity == 0 && manualStatus != null && manualStatus != K2703055StockStatus.OUT_OF_STOCK) {
            errors.put("stockStatus", "A product with 0 units must be Out of Stock.");
        }
        throwIfAny(errors);

        product.setStockQuantity(quantity);
        if (manualStatus != null) {
            product.setStockStatus(manualStatus);
        }
        return product;
    }

    /**
     * Finds a product by ID.
     *
     * @param productId the ID to look for (case-insensitive)
     * @return the product, or an empty Optional
     */
    public Optional<K2703055Product> findProduct(String productId) {
        return products.findById(productId);
    }

    /**
     * Returns every product in insertion order.
     *
     * @return all products
     */
    public List<K2703055Product> getAllProducts() {
        return products.findAll();
    }

    /**
     * Groups the inventory by category for the "Inventory by category" screen.
     *
     * <p><b>Data structure choice:</b> an {@link EnumMap}. Its keys are the
     * category enum values, it is backed by a small array (very fast), and it
     * always iterates in the enum's declared order, so the categories always
     * appear in the same order as Table 1. Every category is present, even
     * one with no products (empty list).</p>
     *
     * @return category -> products in that category
     */
    public Map<K2703055Category, List<K2703055Product>> getInventoryByCategory() {
        Map<K2703055Category, List<K2703055Product>> inventory = new EnumMap<>(K2703055Category.class);
        for (K2703055Category category : K2703055Category.values()) {
            inventory.put(category, products.findByCategory(category));
        }
        return inventory;
    }

    /**
     * Checks a product ID for a new product: correct format and not used yet.
     *
     * @param productId the ID to check
     * @return the error message, or null if the ID can be used
     */
    public String checkNewProductId(String productId) {
        String formatError = K2703055Validation.productIdError(productId);
        if (formatError != null) {
            return formatError;
        }
        if (products.exists(productId)) {
            return "Product ID " + productId.trim().toUpperCase() + " already exists.";
        }
        return null;
    }

    /** Looks up a product or reports a friendly "not found" error. */
    private K2703055Product getProduct(String productId) {
        return products.findById(productId).orElseThrow(() ->
                new K2703055ValidationException("productId", "Product " + productId + " was not found."));
    }

    /** Checks the fields shared by add and update. */
    private static void collectDetailErrors(Map<String, String> errors, String name,
                                            K2703055Category category, BigDecimal unitPrice) {
        addIfError(errors, "name", K2703055Validation.requiredError(name, "Product name"));
        if (category == null) {
            errors.put("category", "Please choose a category.");
        }
        addIfError(errors, "unitPrice", K2703055Validation.priceError(unitPrice));
    }

    private static void addIfError(Map<String, String> errors, String field, String error) {
        if (error != null) {
            errors.put(field, error);
        }
    }

    private static void throwIfAny(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            throw new K2703055ValidationException(errors);
        }
    }
}
