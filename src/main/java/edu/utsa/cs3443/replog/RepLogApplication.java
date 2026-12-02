package edu.utsa.cs3443.replog;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Entry point for the RepLog JavaFX application. Starts the app and opens
 * the login screen in the main window. Every other screen is then shown in
 * this same window by the controllers.
 *
 * @author CtrlAltElite
 */
public class RepLogApplication extends Application {

    /**
     * Called by JavaFX when the app starts. Loads the login screen, gives its
     * controller the main window so it can switch screens later, and shows it.
     *
     * @param stage the main application window created by JavaFX
     * @throws IOException if the login screen's FXML file cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(RepLogApplication.class.getResource("layouts/Login-screen-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        // The LoginController switches to the home screen on the same stage after login
        LoginController loginController = fxmlLoader.getController();
        loginController.setStage(stage);

        stage.setTitle("RepLog");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Launches the RepLog application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        launch();
    }
}
