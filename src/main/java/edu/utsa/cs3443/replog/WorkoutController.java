package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import edu.utsa.cs3443.replog.model.Exercise;
import edu.utsa.cs3443.replog.model.SetEntry;
import edu.utsa.cs3443.replog.model.Workout;
import edu.utsa.cs3443.replog.model.WorkoutSession;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Controller for the workout screen, shown when the user starts a workout.
 * Lists every exercise in the selected workout with a checkbox, its target
 * sets, reps, and weight, and Edit and Delete buttons. The user checks off exercises
 * as they finish them. Clicking Finish saves a {@link WorkoutSession}
 * containing the checked exercises and opens the history screen.
 *
 * @author CtrlAltElite
 */
public class WorkoutController extends BaseController {

    /** Label for the screen title, such as "Push Day". */
    @FXML private Label titleLabel;
    /** Message shown when the workout has no exercises. */
    @FXML private Label emptyLabel;
    /** Label that shows error messages. */
    @FXML private Label errorLabel;
    /** Container that holds one row per exercise. */
    @FXML private VBox workoutList;
    /** Button that finishes and saves the workout. */
    @FXML private Button finishButton;

    /** The workout template being done. */
    private Workout workout;
    /** The exercises shown on screen, in the same order as the checkboxes. */
    private ArrayList<Exercise> exerciseList;
    /** One checkbox per exercise, used to mark which exercises were done. */
    private ArrayList<CheckBox> checkBoxes;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Gets the shared DataManager, sets up empty lists, and fills in the screen.
     */
    @FXML
    public void initialize() {
        dataManager = DataManager.getInstance();
        exerciseList = new ArrayList<>();
        checkBoxes = new ArrayList<>();
        loadData();
    }

    /**
     * Loads the workout selected on the previous screen and builds a row for
     * each of its exercises. If there is no workout or it has no exercises,
     * shows the empty message and disables the Finish button. Also called
     * again after an exercise is edited, to refresh the rows.
     */
    public void loadData() {
        workout = dataManager.getCurrentWorkout();
        errorLabel.setText("");
        workoutList.getChildren().clear();
        exerciseList.clear();
        checkBoxes.clear();

        if (workout == null || workout.getExercises().isEmpty()) {
            emptyLabel.setVisible(true);
            emptyLabel.setManaged(true);
            finishButton.setDisable(true);
            return;
        }

        titleLabel.setText(workout.getName() + " Day");
        emptyLabel.setVisible(false);
        emptyLabel.setManaged(false);
        finishButton.setDisable(false);
        exerciseList.addAll(workout.getExercises());

        for (Exercise exercise : exerciseList) {
            workoutList.getChildren().add(buildRow(exercise));
        }
    }

    /**
     * Builds the row for one exercise: a checkbox with the exercise name,
     * its target sets, reps, and weight, and Edit and Delete buttons.
     *
     * @param exercise the exercise to show
     * @return the finished row
     */
    private HBox buildRow(Exercise exercise) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPrefHeight(56);
        row.setPadding(new Insets(0, 12, 0, 20));
        row.setStyle("-fx-background-color: #323232; -fx-border-color: #e1b531;");

        CheckBox checkBox = new CheckBox(exercise.getName());
        checkBox.setTextFill(Color.web("#e1b531"));
        checkBox.setFont(Font.font("System", FontWeight.BOLD, 18));
        checkBox.setStyle("-fx-mark-color: #e1b531;");
        checkBox.setPrefWidth(300);
        checkBoxes.add(checkBox);

        Label infoLabel = new Label(formatInfo(exercise));
        infoLabel.setTextFill(Color.web("#a8a8a8"));
        infoLabel.setFont(Font.font(16));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button editButton = new Button("Edit");
        editButton.setTextFill(Color.web("#e1b531"));
        editButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        editButton.setStyle("-fx-background-color: #323232; -fx-border-color: #e1b531;");
        editButton.setOnAction(event -> openEditScreen(exercise));

        Button deleteButton = new Button("Delete");
        deleteButton.setTextFill(Color.web("#e05252"));
        deleteButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        deleteButton.setStyle("-fx-background-color: #323232; -fx-border-color: #e05252;");
        deleteButton.setOnAction(event -> openDeleteScreen(exercise, row));

        row.getChildren().addAll(checkBox, infoLabel, spacer, editButton, deleteButton);
        return row;
    }

    /**
     * Opens the Edit Exercise screen for an exercise. When the changes are
     * saved, this screen reloads to show the updated values.
     *
     * @param exercise the exercise to edit
     */
    private void openEditScreen(Exercise exercise) {
        try {
            EditExerciseController.show(stage, exercise, () -> loadData());
        } catch (IOException e) {
            System.out.println("Could not open the edit exercise screen: " + e.getMessage());
        }
    }

    private void openDeleteScreen(Exercise exercise, HBox row) {
        try {
            DeleteExerciseController.show(stage, workout, exercise, () -> {
                int rowIndex = workoutList.getChildren().indexOf(row);
                workoutList.getChildren().remove(rowIndex);
                exerciseList.remove(rowIndex);
                checkBoxes.remove(rowIndex);
                errorLabel.setText("");
                if (exerciseList.isEmpty()) {
                    loadData();
                }
            });
        } catch (IOException e) {
            errorLabel.setText("Could not open the delete confirmation.");
        }
    }

    /**
     * Formats an exercise's targets for display, such as
     * "3 sets x 8 reps @ 120 lbs" or "3 sets x 10 reps (bodyweight)".
     * Whole-number weights are shown without a decimal point.
     *
     * @param exercise the exercise to describe
     * @return the formatted text
     */
    private String formatInfo(Exercise exercise) {
        String info = exercise.getTargetSets() + " sets x " + exercise.getTargetReps() + " reps";
        double weight = exercise.getTargetWeight();
        if (weight == 0) {
            info += " (bodyweight)";
        } else if (weight == (int) weight) {
            info += " @ " + (int) weight + " lbs";
        } else {
            info += " @ " + weight + " lbs";
        }
        return info;
    }

    /**
     * Handles the Finish button. Shows an error if no exercises are checked.
     * Otherwise, creates a new workout session dated today, adds one set entry
     * for each target set of every checked exercise (using the exercise's
     * target reps and weight), saves the session for the current user, and
     * opens the history screen. Unchecked exercises are left out of the session.
     */
    @FXML
    protected void onFinishClicked() {
        int checkedCount = 0;
        for (CheckBox checkBox : checkBoxes) {
            if (checkBox.isSelected()) {
                checkedCount++;
            }
        }
        if (checkedCount == 0) {
            errorLabel.setText("Check off at least one exercise first.");
            return;
        }

        WorkoutSession session = new WorkoutSession(dataManager.getNextSessionId(),
                workout.getWorkoutId(), workout.getName(), LocalDate.now());
        for (int i = 0; i < exerciseList.size(); i++) {
            if (checkBoxes.get(i).isSelected()) {
                Exercise exercise = exerciseList.get(i);
                for (int setNumber = 1; setNumber <= exercise.getTargetSets(); setNumber++) {
                    session.addSet(new SetEntry(exercise.getName(), setNumber,
                            exercise.getTargetReps(), exercise.getTargetWeight()));
                }
            }
        }

        dataManager.saveSession(session, dataManager.getCurrentUser().getUserId());
        switchScreen("History-view");
    }
}
