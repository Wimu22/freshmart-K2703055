package lk.freshmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.repository.K2703055ProductRepository;

/**
 * Tests browsing by category and searching by name or product ID
 * (report section 2.3).
 */
class K2703055ProductSearchServiceTest {

    private K2703055ProductSearchService search;

    @BeforeEach
    void setUp() {
        K2703055ProductRepository products = new K2703055ProductRepository();
        products.add(new K2703055Product("VEG-001", "Carrots 1kg", K2703055Category.VEGETABLES,
                new BigDecimal("420"), 40));
        products.add(new K2703055Product("VEG-002", "Red onions 1kg", K2703055Category.VEGETABLES,
                new BigDecimal("380"), 40));
        products.add(new K2703055Product("FRU-001", "Red apples 1kg", K2703055Category.FRUITS,
                new BigDecimal("1200"), 20));
        products.add(new K2703055Product("DAI-001", "Fresh milk 1L", K2703055Category.DAIRY,
                new BigDecimal("480"), 30));
        search = new K2703055ProductSearchService(products);
    }

    @Test
    @DisplayName("An empty search with no category shows every product")
    void emptySearchShowsAll() {
        assertEquals(4, search.search("", null).size());
        assertEquals(4, search.search(null, null).size());
    }

    @Test
    @DisplayName("Browsing a category shows only that category")
    void browseByCategory() {
        List<K2703055Product> vegetables = search.search("", K2703055Category.VEGETABLES);
        assertEquals(List.of("VEG-001", "VEG-002"), ids(vegetables));
        assertTrue(search.search("", K2703055Category.HOUSEHOLD_ESSENTIALS).isEmpty());
    }

    @Test
    @DisplayName("Name search is case-insensitive and matches part of the name")
    void searchByName() {
        assertEquals(List.of("VEG-002", "FRU-001"), ids(search.search("  RED ", null)));
    }

    @Test
    @DisplayName("Search by exact product ID, in any case")
    void searchById() {
        assertEquals(List.of("DAI-001"), ids(search.search("dai-001", null)));
    }

    @Test
    @DisplayName("Text and category filters are combined")
    void searchWithinCategory() {
        assertEquals(List.of("FRU-001"), ids(search.search("red", K2703055Category.FRUITS)));
    }

    @Test
    @DisplayName("A search with no matches returns an empty list")
    void noMatches() {
        assertTrue(search.search("chocolate", null).isEmpty());
    }

    private static List<String> ids(List<K2703055Product> products) {
        return products.stream().map(K2703055Product::getProductId).toList();
    }
}
