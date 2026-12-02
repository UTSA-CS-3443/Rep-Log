package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Parent class for every screen controller in RepLog. It holds the main
 * window and the shared {@link DataManager}, provides a helper for switching
 * between screens, and handles the Home, History, and Logout buttons that
 * appear on every screen, so each controller does not have to repeat that
 * code. The class is abstract because it is never used as a screen by itself.
 *
 * @author CtrlAltElite
 */
public abstract class BaseController {

    /** The main application window that screens are shown in. */
    protected Stage stage;
    /** The shared DataManager used to read and save app data. */
    protected DataManager dataManager;

    /**
     * Gives this controller the main window so it can switch screens.
     *
     * @param stage the main application window
     */
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    /**
     * Loads an FXML file from the layouts folder and shows it in the main
     * window. Passes the window on to the new screen's controller.
     *
     * @param fxml the FXML file name without the ".fxml" extension,
     *             such as "Home-screen-view"
     */
    protected void switchScreen(String fxml) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("layouts/" + fxml + ".fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            BaseController controller = fxmlLoader.getController();
            controller.setStage(stage);

            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles the Home button by opening the home screen.
     *
     * @param event the button click event
     */
    @FXML
    public void onHomeClicked(ActionEvent event) {
        switchScreen("Home-screen-view");
    }

    /**
     * Handles the History button by opening the workout history screen.
     *
     * @param event the button click event
     */
    @FXML
    public void onHistoryClicked(ActionEvent event) {
        switchScreen("History-view");
    }

    /**
     * Handles the Logout button by logging out the current user
     * and returning to the login screen.
     *
     * @param event the button click event
     */
    @FXML
    public void onLogoutClicked(ActionEvent event) {
        dataManager.logoutUser();
        switchScreen("Login-screen-view");
    }
}
