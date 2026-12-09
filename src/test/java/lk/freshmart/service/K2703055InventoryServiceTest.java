package lk.freshmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Product;
import lk.freshmart.model.K2703055StockStatus;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.repository.K2703055ProductRepository;

/**
 * Tests the administrator's product and inventory functions (report section 2.1):
 * add, update and remove products, update stock quantity and status, and view
 * inventory by category.
 */
class K2703055InventoryServiceTest {

    private K2703055ProductRepository repository;
    private K2703055InventoryService inventory;

    @BeforeEach
    void setUp() {
        repository = new K2703055ProductRepository();
        inventory = new K2703055InventoryService(repository);
        inventory.addProduct("VEG-001", "Carrots 1kg", K2703055Category.VEGETABLES, new BigDecimal("420.00"), 40);
    }

    @Test
    @DisplayName("Adding a valid product stores it with a status derived from the quantity")
    void addValidProduct() {
        K2703055Product milk = inventory.addProduct("dai-001", "Fresh milk 1L", K2703055Category.DAIRY,
                new BigDecimal("480"), 3);

        assertEquals("DAI-001", milk.getProductId(), "IDs are stored in upper case");
        assertEquals(new BigDecimal("480.00"), milk.getUnitPrice());
        assertEquals(K2703055StockStatus.LOW_STOCK, milk.getStockStatus(), "3 units is below the threshold of 5");
        assertEquals(2, repository.size());
    }

    @Test
    @DisplayName("Adding a product reports every invalid field at once")
    void addInvalidProductListsAllErrors() {
        K2703055ValidationException error = assertThrows(K2703055ValidationException.class,
                () -> inventory.addProduct("", " ", null, new BigDecimal("-1"), -2));

        Map<String, String> errors = error.getFieldErrors();
        assertEquals("Product ID is required.", errors.get("productId"));
        assertEquals("Product name is required.", errors.get("name"));
        assertEquals("Please choose a category.", errors.get("category"));
        assertEquals("Unit price must be greater than zero.", errors.get("unitPrice"));
        assertEquals("Stock quantity cannot be negative.", errors.get("stockQuantity"));
        assertEquals(1, repository.size(), "nothing was added");
    }

    @Test
    @DisplayName("A duplicate product ID is rejected")
    void duplicateIdIsRejected() {
        K2703055ValidationException error = assertThrows(K2703055ValidationException.class,
                () -> inventory.addProduct("veg-001", "Other", K2703055Category.VEGETABLES, BigDecimal.TEN, 1));
        assertEquals("Product ID VEG-001 already exists.", error.getFieldErrors().get("productId"));
    }

    @Test
    @DisplayName("Updating a product changes its name, category and price")
    void updateProduct() {
        inventory.updateProduct("VEG-001", "Organic carrots 1kg", K2703055Category.VEGETABLES,
                new BigDecimal("450.50"));

        K2703055Product carrots = repository.findById("VEG-001").orElseThrow();
        assertEquals("Organic carrots 1kg", carrots.getName());
        assertEquals(new BigDecimal("450.50"), carrots.getUnitPrice());
    }

    @Test
    @DisplayName("Updating or removing an unknown product gives a clear message")
    void unknownProduct() {
        K2703055ValidationException error = assertThrows(K2703055ValidationException.class,
                () -> inventory.removeProduct("VEG-999"));
        assertEquals("Product VEG-999 was not found.", error.getMessage());
    }

    @Test
    @DisplayName("Removing a product deletes it from the inventory")
    void removeProduct() {
        inventory.removeProduct("VEG-001");
        assertFalse(repository.exists("VEG-001"));
    }

    @Test
    @DisplayName("Updating the stock quantity re-derives the stock status (assumption 9)")
    void stockQuantityDerivesStatus() {
        assertEquals(K2703055StockStatus.LOW_STOCK, inventory.updateStock("VEG-001", 4, null).getStockStatus());
        assertEquals(K2703055StockStatus.OUT_OF_STOCK, inventory.updateStock("VEG-001", 0, null).getStockStatus());
        assertEquals(K2703055StockStatus.IN_STOCK, inventory.updateStock("VEG-001", 5, null).getStockStatus());
    }

    @Test
    @DisplayName("The administrator can also set the stock status manually")
    void manualStatus() {
        K2703055Product carrots = inventory.updateStock("VEG-001", 30, K2703055StockStatus.LOW_STOCK);
        assertEquals(30, carrots.getStockQuantity());
        assertEquals(K2703055StockStatus.LOW_STOCK, carrots.getStockStatus());
    }

    @Test
    @DisplayName("A negative quantity, or 0 units that are not Out of Stock, is rejected")
    void invalidStockUpdate() {
        Map<String, String> negative = assertThrows(K2703055ValidationException.class,
                () -> inventory.updateStock("VEG-001", -1, null)).getFieldErrors();
        assertEquals("Stock quantity cannot be negative.", negative.get("stockQuantity"));

        Map<String, String> zero = assertThrows(K2703055ValidationException.class,
                () -> inventory.updateStock("VEG-001", 0, K2703055StockStatus.IN_STOCK)).getFieldErrors();
        assertEquals("A product with 0 units must be Out of Stock.", zero.get("stockStatus"));
        assertEquals(40, repository.findById("VEG-001").orElseThrow().getStockQuantity(), "stock unchanged");
    }

    @Test
    @DisplayName("Inventory by category lists every category, even empty ones")
    void inventoryByCategory() {
        inventory.addProduct("FRU-001", "Bananas", K2703055Category.FRUITS, new BigDecimal("300"), 10);

        Map<K2703055Category, List<K2703055Product>> byCategory = inventory.getInventoryByCategory();
        assertEquals(4, byCategory.size());
        assertEquals(1, byCategory.get(K2703055Category.VEGETABLES).size());
        assertEquals(1, byCategory.get(K2703055Category.FRUITS).size());
        assertTrue(byCategory.get(K2703055Category.DAIRY).isEmpty());
    }
}
