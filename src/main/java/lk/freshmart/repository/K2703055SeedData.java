package lk.freshmart.repository;

import lk.freshmart.model.K2703055Category;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Money;
import lk.freshmart.model.K2703055Product;

/**
 * Demo data loaded when the application starts.
 *
 * <p>12 products: 3 in each of the 4 categories. The stock quantities are
 * chosen so that all three stock statuses appear (assumption 9: 0 = Out of
 * Stock, 1–4 = Low Stock, 5+ = In Stock), which makes it easy to demonstrate
 * that only In Stock products can be ordered.</p>
 */
public final class K2703055SeedData {

    /** NIC of the demo customer; customers log in with their NIC (assumption 12). */
    public static final String DEMO_CUSTOMER_NIC = "200012345678";

    private K2703055SeedData() {
        // Utility class: not meant to be instantiated.
    }

    /**
     * Adds the demo products to a product repository.
     *
     * @param products the repository to fill
     */
    public static void loadProducts(K2703055ProductRepository products) {
        // Vegetables
        products.add(product("VEG-001", "Carrots 1kg", K2703055Category.VEGETABLES, "420.00", 40));
        products.add(product("VEG-002", "Leeks 500g", K2703055Category.VEGETABLES, "280.00", 25));
        products.add(product("VEG-003", "Green Beans 500g", K2703055Category.VEGETABLES, "350.00", 3));   // Low Stock

        // Fruits
        products.add(product("FRU-001", "Ambul Bananas 1kg", K2703055Category.FRUITS, "380.00", 30));
        products.add(product("FRU-002", "Karthakolomban Mangoes 1kg", K2703055Category.FRUITS, "950.00", 12));
        products.add(product("FRU-003", "Red Apples 1kg", K2703055Category.FRUITS, "1450.00", 0));       // Out of Stock

        // Dairy
        products.add(product("DAI-001", "Fresh Milk 1L", K2703055Category.DAIRY, "520.00", 50));
        products.add(product("DAI-002", "Cheddar Cheese 200g", K2703055Category.DAIRY, "1650.00", 4));    // Low Stock
        products.add(product("DAI-003", "Set Yoghurt 80g", K2703055Category.DAIRY, "90.00", 60));

        // Household Essentials
        products.add(product("HOU-001", "Dishwash Liquid 500ml", K2703055Category.HOUSEHOLD_ESSENTIALS, "650.00", 20));
        products.add(product("HOU-002", "Laundry Powder 1kg", K2703055Category.HOUSEHOLD_ESSENTIALS, "1100.00", 15));
        products.add(product("HOU-003", "Toilet Paper 10 Rolls", K2703055Category.HOUSEHOLD_ESSENTIALS, "1800.00", 0)); // Out of Stock
    }

    /**
     * Adds one demo customer so the app can be tried without registering.
     *
     * @param customers the repository to fill
     */
    public static void loadCustomers(K2703055CustomerRepository customers) {
        customers.add(new K2703055Customer(DEMO_CUSTOMER_NIC, "Nimal Perera", "0771234567",
                "No. 12, Temple Road, Nugegoda", "nimal.perera@example.com"));
    }

    /** Creates a product with a money value given as text. */
    private static K2703055Product product(String id, String name, K2703055Category category,
                                          String unitPrice, int stock) {
        return new K2703055Product(id, name, category, K2703055Money.of(unitPrice), stock);
    }
}
