package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import edu.utsa.cs3443.replog.model.Exercise;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Controller for the Edit Exercise screen. Shows an existing exercise's
 * name, sets, and reps in editable fields, checks the user's changes, and
 * saves them through the {@link DataManager}. After saving or cancelling,
 * it returns to the screen that opened it.
 *
 * @author CtrlAltElite
 */
public class EditExerciseController extends BaseController {

    /** Text field for the exercise name. */
    @FXML private TextField nameField;
    /** Text field for the number of sets. */
    @FXML private TextField setsField;
    /** Text field for the number of reps per set. */
    @FXML private TextField repsField;
    /** Label that shows validation and error messages. */
    @FXML private Label errorLabel;

    /** The exercise being edited. */
    private Exercise exercise;
    /** The screen that opened this one, shown again when the user leaves. */
    private Scene previousScene;
    /** Code to run after the exercise is saved, such as refreshing the exercise list. */
    private Runnable onExerciseSaved;

    /**
     * Opens the Edit Exercise screen with the fields filled in from the
     * given exercise.
     *
     * @param stage           the main window
     * @param exercise        the exercise to edit
     * @param onExerciseSaved code to run after the changes are saved,
     *                        such as refreshing the previous screen's list
     * @throws IOException if the FXML file cannot be loaded
     */
    public static void show(Stage stage, Exercise exercise, Runnable onExerciseSaved) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                EditExerciseController.class.getResource("layouts/edit-exercise-view.fxml"));
        Scene scene = new Scene(loader.load());
        EditExerciseController controller = loader.getController();
        controller.setStage(stage);
        controller.exercise = exercise;
        controller.previousScene = stage.getScene();
        controller.onExerciseSaved = onExerciseSaved;
        controller.fillFields();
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
     * Fills the text fields with the exercise's current name, sets, and reps,
     * and clears any error message.
     */
    private void fillFields() {
        nameField.setText(exercise.getName());
        setsField.setText(String.valueOf(exercise.getTargetSets()));
        repsField.setText(String.valueOf(exercise.getTargetReps()));
        errorLabel.setText("");
    }

    /**
     * Handles the Save button. Checks that the name has no commas (they would
     * break the CSV file) and that sets and reps are valid whole numbers. The
     * new values are first tested on a temporary Exercise, so if any value is
     * invalid, the real exercise is left completely unchanged. If everything is
     * valid, updates the exercise, saves the exercises file, returns to the
     * previous screen, and runs the refresh callback. The target weight is kept
     * the same.
     */
    @FXML
    private void onSaveClicked() {
        String name = nameField.getText().trim();
        if (name.contains(",")) {
            errorLabel.setText("Exercise name can't contain commas.");
            return;
        }

        try {
            int sets = Integer.parseInt(setsField.getText().trim());
            int reps = Integer.parseInt(repsField.getText().trim());
            // Validate on a throwaway copy first so a bad value can't half-update the real exercise
            new Exercise(exercise.getExerciseId(), name, sets, reps, exercise.getTargetWeight());
            exercise.updateExercise(name, sets, reps, exercise.getTargetWeight());
        } catch (NumberFormatException e) {
            errorLabel.setText("Sets and reps must be whole numbers.");
            return;
        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());
            return;
        }

        dataManager.saveExercisesToFile();
        stage.setScene(previousScene);
        onExerciseSaved.run();
    }

    /**
     * Handles the Cancel button by returning to the previous screen
     * without saving any changes.
     */
    @FXML
    private void onCancelClicked() {
        stage.setScene(previousScene);
    }
}
