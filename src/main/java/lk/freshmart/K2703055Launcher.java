package lk.freshmart;

import javafx.application.Application;
import lk.freshmart.ui.K2703055FreshMartApp;

/**
 * Entry point of the FreshMart application.
 *
 * <p>This plain class (it does NOT extend {@link Application}) exists so the
 * app can be started from VS Code or a normal {@code java} command while the
 * JavaFX jars are on the classpath. If the {@code main} method lived in the
 * JavaFX {@code Application} subclass itself, the JVM would refuse to start
 * with "JavaFX runtime components are missing".</p>
 */
public final class K2703055Launcher {

    private K2703055Launcher() {
        // Not meant to be instantiated.
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args command-line arguments passed on to JavaFX
     */
    public static void main(String[] args) {
        Application.launch(K2703055FreshMartApp.class, args);
    }
}
