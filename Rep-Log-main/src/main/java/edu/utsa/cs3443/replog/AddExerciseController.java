package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import edu.utsa.cs3443.replog.model.Exercise;
import edu.utsa.cs3443.replog.model.Workout;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Add Exercise screen. Lets the user enter a new
 * exercise's name, sets, and reps, checks the input, and adds the exercise
 * to the current workout template through the {@link DataManager}. After
 * saving or cancelling, it returns to the screen that opened it.
 *
 * @author CtrlAltElite
 */
public class AddExerciseController extends BaseController {

    /** Text field for the exercise name. */
    @FXML private TextField nameField;
    /** Text field for the number of sets. */
    @FXML private TextField setsField;
    /** Text field for the number of reps per set. */
    @FXML private TextField repsField;
    /** Label that shows validation and error messages. */
    @FXML private Label errorLabel;

    /** The workout template the new exercise will be added to. */
    private Workout workout;
    /** The screen that opened this one, shown again when the user leaves. */
    private Scene previousScene;
    /** Code to run after an exercise is added, such as refreshing the exercise list. */
    private Runnable onExerciseAdded;

    /**
     * Opens the Add Exercise screen and gives it the data it needs.
     *
     * @param stage           the main window
     * @param workout         the workout to add the exercise to
     * @param onExerciseAdded code to run after the exercise is saved,
     *                        such as refreshing the previous screen's list
     * @throws IOException if the FXML file cannot be loaded
     */
    public static void show(Stage stage, Workout workout, Runnable onExerciseAdded) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                AddExerciseController.class.getResource("layouts/add-exercise-view.fxml"));
        Scene scene = new Scene(loader.load());
        AddExerciseController controller = loader.getController();
        controller.setStage(stage);
        controller.workout = workout;
        controller.previousScene = stage.getScene();
        controller.onExerciseAdded = onExerciseAdded;
        stage.setScene(scene);
    }

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Gets the shared DataManager.
     */
    @FXML
    private void initialize() {
        dataManager = DataManager.getInstance();
    }

    /**
     * Handles the Save button. Checks that the name has no commas (they would
     * break the CSV file) and that sets and reps are valid whole numbers. If
     * the input is valid, adds the exercise to the workout, returns to the
     * previous screen, and runs the refresh callback. Otherwise, shows an
     * error message. New exercises start with a target weight of 0.
     */
    @FXML
    private void onSaveClicked() {
        String name = nameField.getText().trim();
        if (name.contains(",")) {
            errorLabel.setText("Exercise name can't contain commas.");
            return;
        }

        Exercise exercise;
        try {
            int sets = Integer.parseInt(setsField.getText().trim());
            int reps = Integer.parseInt(repsField.getText().trim());
            exercise = new Exercise(dataManager.getNextExerciseId(), name, sets, reps, 0.0);
        } catch (NumberFormatException e) {
            errorLabel.setText("Sets and reps must be whole numbers.");
            return;
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
            return;
        }

        dataManager.addExerciseToWorkout(workout, exercise);
        stage.setScene(previousScene);
        onExerciseAdded.run();
    }

    /**
     * Handles the Cancel button by returning to the previous screen
     * without adding an exercise.
     */
    @FXML
    private void onCancelClicked() {
        stage.setScene(previousScene);
    }
}
