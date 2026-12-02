package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import edu.utsa.cs3443.replog.model.Exercise;
import edu.utsa.cs3443.replog.model.Workout;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/** Confirms removal of an exercise from the selected workout. */
public class DeleteExerciseController extends BaseController {
    @FXML private Label messageLabel;
    @FXML private Label errorLabel;

    private Workout workout;
    private Exercise exercise;
    private Scene previousScene;
    private Runnable onExerciseDeleted;

    /**
     * Opens the confirmation screen and returns to the current scene after
     * the user cancels or the deletion is saved.
     *
     * @param stage the main window
     * @param workout the workout containing the exercise
     * @param exercise the exercise to remove
     * @param onExerciseDeleted callback to update the workout screen
     * @throws IOException if the confirmation view cannot be loaded
     */
    public static void show(Stage stage, Workout workout, Exercise exercise,
                            Runnable onExerciseDeleted) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                DeleteExerciseController.class.getResource("layouts/confirmDelete-view.fxml"));
        Scene scene = new Scene(loader.load());
        DeleteExerciseController controller = loader.getController();
        controller.setStage(stage);
        controller.dataManager = DataManager.getInstance();
        controller.workout = workout;
        controller.exercise = exercise;
        controller.previousScene = stage.getScene();
        controller.onExerciseDeleted = onExerciseDeleted;
        controller.messageLabel.setText("Remove " + exercise.getName()
                + " from " + workout.getName() + "?");
        stage.setScene(scene);
    }

    @FXML
    private void onYesClicked() {
        try {
            dataManager.removeExerciseFromWorkout(workout, exercise);
        } catch (IOException e) {
            errorLabel.setText("Could not save the deletion. Please try again.");
            return;
        }

        stage.setScene(previousScene);
        onExerciseDeleted.run();
    }

    @FXML
    private void onCancelClicked() {
        stage.setScene(previousScene);
    }
}
