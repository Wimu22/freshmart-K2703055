package lk.freshmart.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.repository.K2703055ProductRepository;

/**
 * Browsing and searching products for customers (report section 2.3).
 *
 * <p>Search algorithm (a single linear scan, O(n)):</p>
 * <ol>
 *   <li>If a category is chosen, skip products from other categories.</li>
 *   <li>If the search text is empty, keep the product.</li>
 *   <li>Otherwise keep the product if its <b>ID equals</b> the text exactly
 *       (case-insensitive, e.g. "veg-001"), or its <b>name contains</b> the
 *       text (case-insensitive, e.g. "milk" finds "Fresh Milk 1L").</li>
 * </ol>
 * <p>Results keep the repository's insertion order. A linear scan is fine for
 * a grocery catalogue of this size and keeps the code easy to follow.</p>
 */
public class K2703055ProductSearchService {

    private final K2703055ProductRepository products;

    /**
     * Creates the service.
     *
     * @param products the product store to search
     */
    public K2703055ProductSearchService(K2703055ProductRepository products) {
        this.products = products;
    }

    /**
     * Searches by product ID (exact) or name (partial), optionally within one
     * category. Both are case-insensitive.
     *
     * @param query    the search text; blank means "everything"
     * @param category the category to stay within, or {@code null} for all
     * @return the matching products
     */
    public List<K2703055Product> search(String query, K2703055Category category) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<K2703055Product> result = new ArrayList<>();
        for (K2703055Product product : products.findAll()) {
            if (inCategory(product, category) && matchesText(product, needle)) {
                result.add(product);
            }
        }
        return result;
    }

    /**
     * Searches every category by product ID (exact) or name (partial).
     *
     * @param query the search text
     * @return the matching products
     */
    public List<K2703055Product> search(String query) {
        return search(query, null);
    }

    /**
     * Lists all products in one category (browse by category).
     *
     * @param category the category to show
     * @return the products in that category
     */
    public List<K2703055Product> browseCategory(K2703055Category category) {
        return search("", category);
    }

    private static boolean inCategory(K2703055Product product, K2703055Category category) {
        return category == null || product.getCategory() == category;
    }

    private static boolean matchesText(K2703055Product product, String needle) {
        if (needle.isEmpty()) {
            return true;
        }
        boolean idMatches = product.getProductId().toLowerCase(Locale.ROOT).equals(needle);
        boolean nameMatches = product.getName().toLowerCase(Locale.ROOT).contains(needle);
        return idMatches || nameMatches;
    }
}
