package lk.freshmart.service;

import java.util.LinkedHashMap;
import java.util.Map;

import lk.freshmart.model.K2703055Validation;
import lk.freshmart.model.K2703055ValidationException;

/**
 * Checks the administrator login.
 *
 * <p>Assumption 11: the brief does not describe administrator accounts, so
 * there is one fixed demo login (username {@value #DEMO_USERNAME}, password
 * {@value #DEMO_PASSWORD}). It only separates the admin screens from the
 * customer screens for the demonstration; it is not meant to be secure.</p>
 */
public class K2703055AdminAuthService {

    /** The demo administrator username. */
    public static final String DEMO_USERNAME = "admin";

    /** The demo administrator password. */
    public static final String DEMO_PASSWORD = "admin123";

    /**
     * Checks the administrator's username and password.
     *
     * @param username the typed username
     * @param password the typed password
     * @throws K2703055ValidationException if a field is empty or the login is wrong
     */
    public void login(String username, String password) {
        Map<String, String> errors = new LinkedHashMap<>();
        String usernameError = K2703055Validation.requiredError(username, "Username");
        String passwordError = K2703055Validation.requiredError(password, "Password");
        if (usernameError != null) {
            errors.put("username", usernameError);
        }
        if (passwordError != null) {
            errors.put("password", passwordError);
        }
        if (!errors.isEmpty()) {
            throw new K2703055ValidationException(errors);
        }
        if (!DEMO_USERNAME.equals(username.trim()) || !DEMO_PASSWORD.equals(password)) {
            throw new K2703055ValidationException("password", "Incorrect username or password.");
        }
    }
}
