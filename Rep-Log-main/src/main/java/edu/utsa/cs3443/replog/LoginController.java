package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import edu.utsa.cs3443.replog.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Controller for the login screen, the first screen of RepLog. Checks the
 * entered username and password against the saved accounts through the
 * {@link DataManager}. On success, logs the user in and opens the home
 * screen. Also lets new users open the create-account screen.
 *
 * @author Nathan Dang
 */
public class LoginController extends BaseController {

    /** Text field for the username. */
    @FXML
    private TextField usernameField;

    /** Password field for the password; hides the characters as they are typed. */
    @FXML
    private PasswordField passwordField;

    /** Label that shows login error messages. */
    @FXML
    private Label errorLabel;

    /** Image view that shows our apps logo. */
    @FXML
    private ImageView logoImageView;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Gets the shared DataManager and prepares the screen.
     */
    @FXML
    private void initialize() {
        dataManager = DataManager.getInstance();
        logoImageView.setImage(new Image(getClass().getResourceAsStream("images/logo.png")));
        loadData();
    }

    /**
     * Prepares the login screen by clearing any error message.
     */
    private void loadData() {
        errorLabel.setText("");
    }

    /**
     * Handles the Login button. Shows an error if either field is empty or
     * if no account matches the username and password. Otherwise, logs the
     * user in and opens the home screen. On a user's first login, the
     * DataManager also gives them their own copies of the starter workouts.
     *
     * @param event the button click event
     */
    @FXML
    public void onLoginClicked(ActionEvent event) {

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter a username and password!");
            return;
        }

        User user = dataManager.findUser(username, password);

        if (user == null) {
            errorLabel.setText("Invalid username and/or password!");
            return;
        }

        dataManager.setCurrentUser(user);
        switchScreen("Home-screen-view");
    }

    /**
     * Handles the Create Account button by opening the account
     * information screen, where a new account can be made.
     *
     * @param event the button click event
     */
    @FXML
    public void onAddAccountClicked(ActionEvent event) {
        switchScreen("AccountInfo-view");
    }
}
