package lk.freshmart.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055ValidationException;

/**
 * In-memory store of registered customers (no database is used).
 *
 * <p><b>Data structure choice:</b> a {@link HashMap} keyed by NIC.</p>
 * <ul>
 *   <li>The NIC is how a customer is identified at login and how their order
 *       history is found, so lookup by NIC must be fast: a HashMap gives O(1)
 *       average time for get, put and containsKey.</li>
 *   <li>The brief requires no duplicate customers. Keying by NIC makes the
 *       duplicate check a single {@code containsKey} call.</li>
 *   <li>Customers are never listed in a particular order, so the extra cost
 *       of keeping insertion order (LinkedHashMap) or sorting (TreeMap) is not
 *       needed.</li>
 * </ul>
 */
public class K2703055CustomerRepository {

    private final Map<String, K2703055Customer> customersByNic = new HashMap<>();

    /**
     * Registers a new customer.
     *
     * @param customer the customer to add
     * @throws K2703055ValidationException if a customer with the same NIC exists
     */
    public void add(K2703055Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer must not be null.");
        }
        if (customersByNic.containsKey(customer.getNic())) {
            throw new K2703055ValidationException("nic",
                    "A customer with NIC " + customer.getNic() + " is already registered.");
        }
        customersByNic.put(customer.getNic(), customer);
    }

    /**
     * Saves changes to an existing customer's account.
     *
     * @param customer the updated customer
     * @throws K2703055ValidationException if no customer has that NIC
     */
    public void update(K2703055Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer must not be null.");
        }
        if (!customersByNic.containsKey(customer.getNic())) {
            throw new K2703055ValidationException("nic",
                    "No customer is registered with NIC " + customer.getNic() + ".");
        }
        customersByNic.put(customer.getNic(), customer);
    }

    /**
     * Finds a customer by NIC (case-insensitive V/X).
     *
     * @param nic the NIC to look for
     * @return the customer, or an empty Optional if not registered
     */
    public Optional<K2703055Customer> findByNic(String nic) {
        return Optional.ofNullable(customersByNic.get(normalise(nic)));
    }

    /**
     * Tells whether a NIC is already registered.
     *
     * @param nic the NIC to check
     * @return true if a customer with this NIC exists
     */
    public boolean exists(String nic) {
        return customersByNic.containsKey(normalise(nic));
    }

    /**
     * Returns all registered customers (in no particular order).
     *
     * @return a copy of the customer list
     */
    public List<K2703055Customer> findAll() {
        return new ArrayList<>(customersByNic.values());
    }

    /** NICs are stored in upper case, so 123456789v and 123456789V match. */
    private static String normalise(String nic) {
        return nic == null ? "" : nic.trim().toUpperCase(Locale.ROOT);
    }
}
