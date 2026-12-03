package lk.freshmart.ui;

import java.net.URL;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * The JavaFX application class: creates the main stage, attaches the single
 * FreshMart stylesheet and shows the main window.
 */
public class K2703055FreshMartApp extends Application {

    /** Classpath location of the one and only stylesheet. */
    public static final String STYLESHEET = "/css/freshmart.css";

    private static final double WINDOW_WIDTH = 1200;
    private static final double WINDOW_HEIGHT = 760;

    /**
     * Builds the scene and shows the main window.
     *
     * @param stage the primary stage supplied by JavaFX
     */
    @Override
    public void start(Stage stage) {
        K2703055MainWindow mainWindow = new K2703055MainWindow();
        Scene scene = new Scene(mainWindow.getRoot(), WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.getStylesheets().add(stylesheetUrl());

        stage.setTitle("FreshMart Grocery Delivery");
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Resolves the stylesheet on the classpath.
     *
     * @return the stylesheet URL as a string
     * @throws IllegalStateException if the stylesheet is missing from the build
     */
    static String stylesheetUrl() {
        URL url = K2703055FreshMartApp.class.getResource(STYLESHEET);
        if (url == null) {
            throw new IllegalStateException("Stylesheet not found: " + STYLESHEET);
        }
        return url.toExternalForm();
    }
}
