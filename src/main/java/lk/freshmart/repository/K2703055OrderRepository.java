package lk.freshmart.repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import lk.freshmart.model.K2703055Order;

/**
 * In-memory store for orders.
 *
 * <p><b>Data structure choice:</b></p>
 * <ul>
 *   <li>{@code HashMap<String, List<Order>>} keyed by customer NIC: a
 *       customer's order history is found in O(1) without scanning every
 *       order; each list keeps that customer's orders in the order they were
 *       placed.</li>
 *   <li>{@code LinkedHashMap<String, Order>} keyed by order ID: O(1) lookup
 *       when a customer cancels or an admin changes a status, and the admin
 *       screen can list all orders in the order they were placed.</li>
 * </ul>
 * <p>Both maps point to the same order objects, so a status change is seen
 * through either one.</p>
 */
public class K2703055OrderRepository {

    private final Map<String, List<K2703055Order>> ordersByCustomer = new HashMap<>();
    private final Map<String, K2703055Order> ordersById = new LinkedHashMap<>();

    /**
     * Stores a new order.
     *
     * @param order the order
     * @throws IllegalArgumentException if an order with the same ID exists
     */
    public void save(K2703055Order order) {
        if (ordersById.containsKey(order.getOrderId())) {
            throw new IllegalArgumentException("Order " + order.getOrderId() + " already exists.");
        }
        ordersById.put(order.getOrderId(), order);
        ordersByCustomer.computeIfAbsent(order.getCustomer().getNic(), nic -> new ArrayList<>()).add(order);
    }

    /**
     * Finds an order by its ID.
     *
     * @param orderId the ID, e.g. "ORD-1001"
     * @return the order, or an empty Optional
     */
    public Optional<K2703055Order> findById(String orderId) {
        return Optional.ofNullable(ordersById.get(orderId));
    }

    /**
     * Returns one customer's orders, oldest first.
     *
     * @param nic the customer's NIC
     * @return the orders (a copy; empty if none)
     */
    public List<K2703055Order> findByCustomer(String nic) {
        return new ArrayList<>(ordersByCustomer.getOrDefault(nic, List.of()));
    }

    /**
     * Returns every order, oldest first.
     *
     * @return all orders (a copy)
     */
    public List<K2703055Order> findAll() {
        return new ArrayList<>(ordersById.values());
    }

    /** @return the number of orders stored */
    public int size() {
        return ordersById.size();
    }
}
