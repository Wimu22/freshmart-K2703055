package lk.freshmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import lk.freshmart.model.K2703055Customer;
import lk.freshmart.model.K2703055ValidationException;
import lk.freshmart.repository.K2703055CustomerRepository;

/**
 * Tests customer registration, login and account maintenance
 * (report section 2.2, assumption 12).
 */
class K2703055CustomerServiceTest {

    private K2703055CustomerService service;

    @BeforeEach
    void setUp() {
        service = new K2703055CustomerService(new K2703055CustomerRepository());
        service.register("200012345678", "Nimal Perera", "0771234567",
                "No. 12, Temple Road, Nugegoda", "nimal.perera@example.com");
    }

    @Test
    @DisplayName("A customer with an old-format NIC (9 digits + V) can register")
    void registerOldNic() {
        K2703055Customer customer = service.register("991234567v", "Kamala Silva", "0712345678",
                "45 Lake Drive, Kandy", "kamala@example.com");
        assertEquals("991234567V", customer.getNic(), "NIC is stored in upper case");
    }

    @Test
    @DisplayName("Registration reports every missing field at once")
    void emptyFormListsAllErrors() {
        Map<String, String> errors = assertThrows(K2703055ValidationException.class,
                () -> service.register("", "", "", "", "")).getFieldErrors();

        assertEquals(5, errors.size());
        assertEquals("NIC is required.", errors.get("nic"));
        assertEquals("Full name is required.", errors.get("fullName"));
        assertEquals("Contact number is required.", errors.get("contactNumber"));
        assertEquals("Delivery address is required.", errors.get("deliveryAddress"));
        assertEquals("Email is required.", errors.get("email"));
    }

    @Test
    @DisplayName("Badly formatted NIC, phone and email are rejected")
    void invalidFormats() {
        Map<String, String> errors = assertThrows(K2703055ValidationException.class,
                () -> service.register("12345", "Sunil", "07712abc", "Galle", "sunil@")).getFieldErrors();

        assertEquals("NIC must be 9 digits followed by V or X (e.g. 991234567V), or 12 digits.", errors.get("nic"));
        assertEquals("Contact number must be exactly 10 digits (e.g. 0771234567).", errors.get("contactNumber"));
        assertEquals("Please enter a valid email address (e.g. name@example.com).", errors.get("email"));
    }

    @Test
    @DisplayName("The same NIC cannot register twice")
    void duplicateNic() {
        Map<String, String> errors = assertThrows(K2703055ValidationException.class,
                () -> service.register("200012345678", "Someone Else", "0779999999", "Colombo",
                        "else@example.com")).getFieldErrors();
        assertEquals("This NIC is already registered. Please log in instead.", errors.get("nic"));
    }

    @Test
    @DisplayName("Login works with a registered NIC and explains an unknown one")
    void login() {
        assertEquals("Nimal Perera", service.login(" 200012345678 ").getFullName());

        K2703055ValidationException error = assertThrows(K2703055ValidationException.class,
                () -> service.login("199912345678"));
        assertEquals("No account found for this NIC. Please create an account first.", error.getMessage());
    }

    @Test
    @DisplayName("A customer can update their account details")
    void updateAccount() {
        service.updateAccount("200012345678", "Nimal K. Perera", "0719876543",
                "7 Station Road, Maharagama", "nimal.kp@example.com");

        K2703055Customer customer = service.getAccount("200012345678");
        assertEquals("Nimal K. Perera", customer.getFullName());
        assertEquals("0719876543", customer.getContactNumber());
        assertEquals("7 Station Road, Maharagama", customer.getDeliveryAddress());
        assertEquals("nimal.kp@example.com", customer.getEmail());
    }

    @Test
    @DisplayName("An invalid account update is rejected and nothing changes")
    void invalidUpdate() {
        assertThrows(K2703055ValidationException.class,
                () -> service.updateAccount("200012345678", "", "123", "", "bad"));
        assertEquals("Nimal Perera", service.getAccount("200012345678").getFullName());
    }
}
