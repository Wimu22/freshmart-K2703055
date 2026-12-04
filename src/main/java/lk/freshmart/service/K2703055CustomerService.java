package lk.freshmart.service;

import java.util.LinkedHashMap;
import java.util.Map;

import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055Validation;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.repository.K2703055CustomerRepository;

/**
 * Customer registration, login and account maintenance (report section 2.2).
 *
 * <p>Registration checks every field from the brief at once (NIC old/new
 * format, full name, 10-digit contact number, delivery address, email) and
 * rejects a NIC that is already registered. Errors are returned per field so
 * the form can show each message next to its own input.</p>
 */
public class K2703055CustomerService {

    private final K2703055CustomerRepository customers;

    /**
     * Creates the service.
     *
     * @param customers the customer store to work on
     */
    public K2703055CustomerService(K2703055CustomerRepository customers) {
        this.customers = customers;
    }

    /**
     * Registers a new customer.
     *
     * @param nic             Sri Lankan NIC (old or new format)
     * @param fullName        full name
     * @param contactNumber   10-digit contact number
     * @param deliveryAddress delivery address
     * @param email           email address
     * @return the registered customer
     * @throws K2703055ValidationException listing every invalid field, or a duplicate NIC
     */
    public K2703055Customer register(String nic, String fullName, String contactNumber,
                                     String deliveryAddress, String email) {
        Map<String, String> errors = new LinkedHashMap<>();
        String nicError = K2703055Validation.nicError(nic);
        if (nicError == null && customers.exists(nic)) {
            nicError = "This NIC is already registered. Please log in instead.";
        }
        addIfError(errors, "nic", nicError);
        collectDetailErrors(errors, fullName, contactNumber, deliveryAddress, email);
        throwIfAny(errors);

        K2703055Customer customer = new K2703055Customer(nic, fullName, contactNumber, deliveryAddress, email);
        customers.add(customer);
        return customer;
    }

    /**
     * Logs a customer in with their NIC (assumption 12: no password).
     *
     * @param nic the NIC typed on the login screen
     * @return the matching customer
     * @throws K2703055ValidationException if the NIC is invalid or not registered
     */
    public K2703055Customer login(String nic) {
        K2703055Validation.throwIfError("nic", K2703055Validation.nicError(nic));
        return customers.findByNic(nic).orElseThrow(() -> new K2703055ValidationException("nic",
                "No account found for this NIC. Please create an account first."));
    }

    /**
     * Returns a customer's account.
     *
     * @param nic the customer's NIC
     * @return the customer
     * @throws K2703055ValidationException if no customer has this NIC
     */
    public K2703055Customer getAccount(String nic) {
        return customers.findByNic(nic).orElseThrow(() ->
                new K2703055ValidationException("nic", "No account found for NIC " + nic + "."));
    }

    /**
     * Updates a customer's details. The NIC identifies the account and
     * cannot be changed. Nothing is changed if any value is invalid.
     *
     * @param nic             the NIC of the account to update
     * @param fullName        new full name
     * @param contactNumber   new 10-digit contact number
     * @param deliveryAddress new delivery address
     * @param email           new email address
     * @return the updated customer
     * @throws K2703055ValidationException listing every invalid field
     */
    public K2703055Customer updateAccount(String nic, String fullName, String contactNumber,
                                          String deliveryAddress, String email) {
        K2703055Customer customer = getAccount(nic);
        Map<String, String> errors = new LinkedHashMap<>();
        collectDetailErrors(errors, fullName, contactNumber, deliveryAddress, email);
        throwIfAny(errors);

        customer.setFullName(fullName);
        customer.setContactNumber(contactNumber);
        customer.setDeliveryAddress(deliveryAddress);
        customer.setEmail(email);
        customers.update(customer);
        return customer;
    }

    /** Checks every field except the NIC (shared by register and update). */
    private static void collectDetailErrors(Map<String, String> errors, String fullName,
                                            String contactNumber, String deliveryAddress, String email) {
        addIfError(errors, "fullName", K2703055Validation.requiredError(fullName, "Full name"));
        addIfError(errors, "contactNumber", K2703055Validation.phoneError(contactNumber));
        addIfError(errors, "deliveryAddress",
                K2703055Validation.requiredError(deliveryAddress, "Delivery address"));
        addIfError(errors, "email", K2703055Validation.emailError(email));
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
