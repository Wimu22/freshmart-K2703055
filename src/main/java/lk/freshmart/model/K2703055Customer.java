package lk.freshmart.model;

import java.util.Objects;

/**
 * A registered FreshMart customer.
 *
 * <p>All five registration fields from the brief are required and validated:
 * NIC (old 9 digits + V/X, or new 12 digits), full name, 10-digit contact
 * number, delivery address and email. The NIC is the customer's identity and
 * cannot be changed; the other details can be updated from the Account
 * screen.</p>
 */
public class K2703055Customer {

    private final String nic;
    private String fullName;
    private String contactNumber;
    private String deliveryAddress;
    private String email;

    /**
     * Registers a customer with validated details.
     *
     * @param nic             Sri Lankan NIC (stored in upper case)
     * @param fullName        full name
     * @param contactNumber   10-digit contact number
     * @param deliveryAddress delivery address
     * @param email           email address
     * @throws K2703055ValidationException if any value is invalid
     */
    public K2703055Customer(String nic, String fullName, String contactNumber,
                            String deliveryAddress, String email) {
        K2703055Validation.throwIfError("nic", K2703055Validation.nicError(nic));
        this.nic = nic.trim().toUpperCase();
        setFullName(fullName);
        setContactNumber(contactNumber);
        setDeliveryAddress(deliveryAddress);
        setEmail(email);
    }

    /**
     * Returns the NIC, which uniquely identifies the customer.
     *
     * @return the NIC
     */
    public String getNic() {
        return nic;
    }

    /**
     * Returns the full name.
     *
     * @return the full name
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Changes the full name.
     *
     * @param fullName the new name; must not be blank
     */
    public void setFullName(String fullName) {
        this.fullName = K2703055Validation.requireNonBlank(fullName, "fullName", "Full name");
    }

    /**
     * Returns the contact number.
     *
     * @return the contact number
     */
    public String getContactNumber() {
        return contactNumber;
    }

    /**
     * Changes the contact number.
     *
     * @param contactNumber the new number; must be exactly 10 digits
     */
    public void setContactNumber(String contactNumber) {
        K2703055Validation.throwIfError("contactNumber", K2703055Validation.phoneError(contactNumber));
        this.contactNumber = contactNumber.trim();
    }

    /**
     * Returns the delivery address.
     *
     * @return the delivery address
     */
    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    /**
     * Changes the delivery address.
     *
     * @param deliveryAddress the new address; must not be blank
     */
    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = K2703055Validation
                .requireNonBlank(deliveryAddress, "deliveryAddress", "Delivery address");
    }

    /**
     * Returns the email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Changes the email address.
     *
     * @param email the new email; must be a valid address
     */
    public void setEmail(String email) {
        K2703055Validation.throwIfError("email", K2703055Validation.emailError(email));
        this.email = email.trim();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof K2703055Customer)) {
            return false;
        }
        return nic.equals(((K2703055Customer) other).nic);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nic);
    }

    @Override
    public String toString() {
        return fullName + " (" + nic + ")";
    }
}
