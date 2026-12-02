package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import edu.utsa.cs3443.replog.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller for the account information screen, used to create a new
 * RepLog account. It reads the username, name, email, password, age, and
 * starting weight the user enters, checks them, and saves the new account
 * through the {@link DataManager}. On success, the new user is logged in
 * and taken to the home screen.
 *
 * @author CtrlAltElite
 */
public class AccountInfoController extends BaseController {

    /** Text field for the new account's username. */
    @FXML private TextField usernameField;
    /** Text field for the user's email address. */
    @FXML private TextField emailField;
    /** Text field for the user's display name. */
    @FXML private TextField nameField;
    /** Text field for the user's age. */
    @FXML private TextField ageField;
    /** Text field for the user's starting body weight in pounds. */
    @FXML private TextField startingWeightField;
    /** Password field for the new account's password. */
    @FXML private PasswordField passwordField;
    /** Label that shows validation and error messages. */
    @FXML private Label errorLabel;
    /** Delete account button; hidden on this screen because the account does not exist yet. */
    @FXML private Button deleteButton;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Gets the shared DataManager and prepares the screen.
     */
    @FXML
    public void initialize() {
        dataManager = DataManager.getInstance();
        loadData();
    }

    /**
     * Sets up the screen for creating a new account by clearing any error
     * message and hiding the delete button.
     */
    public void loadData() {
        errorLabel.setText("");
        deleteButton.setVisible(false);
        deleteButton.setManaged(false);
    }

    /**
     * Handles the Save button. Checks that every field is filled in, the
     * username is not already taken, and age and weight are numbers. If
     * everything is valid, creates and saves the account, logs the user in,
     * and opens the home screen. Otherwise, shows an error message.
     */
    @FXML
    protected void onSaveClicked() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String name = nameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || email.isEmpty() || name.isEmpty() || password.isEmpty()
                || ageField.getText().isBlank() || startingWeightField.getText().isBlank()) {
            errorLabel.setText("Please fill in every field.");
            return;
        }
        if (dataManager.isUserExists(username)) {
            errorLabel.setText("That username is already taken.");
            return;
        }

        int age;
        double weight;
        try {
            age = Integer.parseInt(ageField.getText().trim());
            weight = Double.parseDouble(startingWeightField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("Age and weight must be numbers.");
            return;
        }

        try {
            User user = new User(dataManager.getNextUserId(), username, name, email,
                    password, age, weight);
            if (dataManager.addNewUser(user)) {
                dataManager.setCurrentUser(user);
                switchScreen("Home-screen-view");
            } else {
                errorLabel.setText("Could not create the account.");
            }
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    /**
     * Handles the Cancel button by returning to the login screen
     * without creating an account.
     */
    @FXML
    protected void onCancelClicked() {
        switchScreen("Login-screen-view");
    }
}
