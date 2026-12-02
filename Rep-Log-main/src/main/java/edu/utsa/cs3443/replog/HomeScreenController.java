package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller for the home screen. Greets the logged-in user and shows the
 * Push, Pull, and Legs buttons. Clicking one stores that category in the
 * {@link DataManager} and opens the My Workouts screen, which uses the
 * category to show the matching workouts.
 *
 * @author CtrlAltElite
 */
public class HomeScreenController extends BaseController {

    /** Label that shows the logged-in user's username. */
    @FXML
    private Label usernameLabel;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Gets the shared DataManager and fills in the screen.
     */
    @FXML
    private void initialize() {
        dataManager = DataManager.getInstance();
        loadData();
    }

    /**
     * Shows the current user's username on the screen.
     */
    private void loadData() {
        usernameLabel.setText(dataManager.getCurrentUser().getUsername());
    }

    /**
     * Handles the Push button by selecting the Push category
     * and opening the My Workouts screen.
     *
     * @param event the button click event
     */
    @FXML
    void onPushClicked(ActionEvent event) {
        dataManager.setCurrentCategory("Push");
        switchScreen("myWorkouts-view");
    }

    /**
     * Handles the Pull button by selecting the Pull category
     * and opening the My Workouts screen.
     *
     * @param event the button click event
     */
    @FXML
    void onPullClicked(ActionEvent event) {
        dataManager.setCurrentCategory("Pull");
        switchScreen("myWorkouts-view");
    }

    /**
     * Handles the Legs button by selecting the Legs category
     * and opening the My Workouts screen.
     *
     * @param event the button click event
     */
    @FXML
    void onLegsClicked(ActionEvent event) {
        dataManager.setCurrentCategory("Legs");
        switchScreen("myWorkouts-view");
    }
}
