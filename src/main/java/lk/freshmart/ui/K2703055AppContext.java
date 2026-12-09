package lk.freshmart.ui;

import java.time.Clock;

import lk.freshmart.model.K2703055Cart;
import lk.freshmart.model.K2703055Customer;
import lk.freshmart.repository.K2703055CustomerRepository;
import lk.freshmart.repository.K2703055OrderRepository;
import lk.freshmart.repository.K2703055ProductRepository;
import lk.freshmart.repository.K2703055SeedData;
import lk.freshmart.service.K2703055AdminAuthService;
import lk.freshmart.service.K2703055BillingService;
import lk.freshmart.service.K2703055CustomerService;
import lk.freshmart.service.K2703055DemoClock;
import lk.freshmart.service.K2703055DemoOrders;
import lk.freshmart.service.K2703055InventoryService;
import lk.freshmart.service.K2703055InvoiceGenerator;
import lk.freshmart.service.K2703055OrderService;
import lk.freshmart.service.K2703055ProductSearchService;
import lk.freshmart.strategy.K2703055PricingStrategyRegistry;

/**
 * Holds the objects the whole application shares: the services (and the
 * repositories behind them) and the current login session.
 *
 * <p>One context is created at start-up and passed to every screen, so all
 * screens see the same in-memory data. Passing it explicitly (instead of
 * using global static variables) keeps each screen's dependencies visible
 * and makes the services easy to test on their own.</p>
 */
public class K2703055AppContext {

    private final K2703055InventoryService inventoryService;
    private final K2703055CustomerService customerService;
    private final K2703055ProductSearchService searchService;
    private final K2703055AdminAuthService adminAuthService;
    private final K2703055BillingService billingService;
    private final K2703055InvoiceGenerator invoiceGenerator;
    private final K2703055OrderService orderService;

    /** The logged-in customer, or null when no customer is logged in. */
    private K2703055Customer currentCustomer;

    /** The logged-in customer's cart; a fresh cart starts at every login. */
    private K2703055Cart cart = new K2703055Cart();

    /**
     * Creates the context around existing repositories.
     *
     * @param products  the product store
     * @param customers the customer store
     * @param clock     the clock that gives "today" and the time of each status change
     */
    public K2703055AppContext(K2703055ProductRepository products, K2703055CustomerRepository customers,
                              Clock clock) {
        this.inventoryService = new K2703055InventoryService(products);
        this.customerService = new K2703055CustomerService(customers);
        this.searchService = new K2703055ProductSearchService(products);
        this.adminAuthService = new K2703055AdminAuthService();
        this.billingService = new K2703055BillingService(K2703055PricingStrategyRegistry.withDefaultStrategies());
        this.invoiceGenerator = new K2703055InvoiceGenerator(billingService);
        this.orderService = new K2703055OrderService(new K2703055OrderRepository(), billingService,
                invoiceGenerator, clock);
    }

    /**
     * Creates a context filled with the demo products, the demo customer and
     * their four demo orders (see {@link K2703055DemoOrders}).
     *
     * @return a ready-to-use context
     */
    public static K2703055AppContext createWithSeedData() {
        K2703055ProductRepository products = new K2703055ProductRepository();
        K2703055CustomerRepository customers = new K2703055CustomerRepository();
        K2703055SeedData.loadProducts(products);
        K2703055SeedData.loadCustomers(customers);

        K2703055DemoClock clock = new K2703055DemoClock(Clock.systemDefaultZone());
        K2703055AppContext context = new K2703055AppContext(products, customers, clock);
        K2703055DemoOrders.load(context.getOrderService(), products, customers, clock);
        return context;
    }

    /** @return the inventory (admin) service */
    public K2703055InventoryService getInventoryService() {
        return inventoryService;
    }

    /** @return the customer account service */
    public K2703055CustomerService getCustomerService() {
        return customerService;
    }

    /** @return the product search service */
    public K2703055ProductSearchService getSearchService() {
        return searchService;
    }

    /** @return the administrator login service */
    public K2703055AdminAuthService getAdminAuthService() {
        return adminAuthService;
    }

    /** @return the billing service (Strategy + Decorator) */
    public K2703055BillingService getBillingService() {
        return billingService;
    }

    /** @return the invoice generator */
    public K2703055InvoiceGenerator getInvoiceGenerator() {
        return invoiceGenerator;
    }

    /** @return the order service (Builder + State + Observer) */
    public K2703055OrderService getOrderService() {
        return orderService;
    }

    /** @return the logged-in customer's cart */
    public K2703055Cart getCart() {
        return cart;
    }

    /** @return the logged-in customer, or null if none */
    public K2703055Customer getCurrentCustomer() {
        return currentCustomer;
    }

    /**
     * Records which customer is logged in and gives them an empty cart.
     *
     * @param customer the customer, or null to log out
     */
    public void setCurrentCustomer(K2703055Customer customer) {
        this.currentCustomer = customer;
        this.cart = new K2703055Cart();
    }
}
