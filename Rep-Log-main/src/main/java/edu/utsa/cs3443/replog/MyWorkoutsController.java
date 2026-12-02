package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import edu.utsa.cs3443.replog.model.Exercise;
import edu.utsa.cs3443.replog.model.Workout;
import java.io.IOException;
import java.util.ArrayList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Controller for the My Workouts screen. Lists the logged-in user's workouts
 * in the category chosen on the home screen (Push, Pull, or Legs). Each
 * workout is shown as a clickable row with its name and exercises. The user
 * selects a row, then can add an exercise to that workout or start it.
 *
 * @author CtrlAltElite
 */
public class MyWorkoutsController extends BaseController {

    /** Label for the screen title, such as "Push Workouts". */
    @FXML private Label categoryTitleLabel;
    /** Message shown when the user has no workouts in this category. */
    @FXML private Label emptyLabel;
    /** Container that holds one row per workout. */
    @FXML private VBox workoutList;
    /** Button that opens the Add Exercise screen for the selected workout. */
    @FXML private Button addExerciseButton;
    /** Button that starts the selected workout. */
    @FXML private Button startWorkoutButton;

    /** The workouts currently shown, in the same order as the rows. */
    private ArrayList<Workout> shownWorkouts;
    /** The row for each shown workout, used to highlight the selection. */
    private ArrayList<HBox> rows;
    /** The workout the user has selected, or {@code null} if none. */
    private Workout selectedWorkout;
    /** Position of the selected workout in the list. */
    private int selectedIndex;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Gets the shared DataManager, sets up empty lists, and fills in the screen.
     */
    @FXML
    public void initialize() {
        dataManager = DataManager.getInstance();
        shownWorkouts = new ArrayList<>();
        rows = new ArrayList<>();
        selectedWorkout = null;
        selectedIndex = 0;
        loadData();
    }

    /**
     * Loads the current user's workouts in the selected category and builds
     * a row for each one. If there are none, shows the empty message and
     * disables the Add Exercise and Start Workout buttons. Otherwise, keeps
     * the previously selected row selected (or the first row if it no longer
     * exists). Also called again after an exercise is added, to refresh the list.
     */
    public void loadData() {
        String category = dataManager.getCurrentCategory();
        categoryTitleLabel.setText(category + " Workouts");

        workoutList.getChildren().clear();
        rows.clear();
        shownWorkouts = dataManager.getWorkoutsByCategory(category);

        if (shownWorkouts.isEmpty()) {
            emptyLabel.setVisible(true);
            emptyLabel.setManaged(true);
            startWorkoutButton.setDisable(true);
            addExerciseButton.setDisable(true);
            return;
        }

        emptyLabel.setVisible(false);
        emptyLabel.setManaged(false);
        startWorkoutButton.setDisable(false);
        addExerciseButton.setDisable(false);

        for (int i = 0; i < shownWorkouts.size(); i++) {
            HBox row = buildRow(shownWorkouts.get(i), i);
            rows.add(row);
            workoutList.getChildren().add(row);
        }
        if (selectedIndex >= shownWorkouts.size()) {
            selectedIndex = 0;
        }
        selectWorkout(selectedIndex);
    }

    /**
     * Builds the clickable row for one workout, showing its name and a list
     * of its exercises, such as "5 exercises: Incline Bench Press, Pec Deck, ...".
     *
     * @param workout the workout to show
     * @param index   the workout's position in the list
     * @return the finished row
     */
    private HBox buildRow(Workout workout, int index) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPrefHeight(56);
        row.setPadding(new Insets(0, 12, 0, 20));

        Label nameLabel = new Label(workout.getName());
        nameLabel.setTextFill(Color.web("#e1b531"));
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 16));

        String info = workout.getExercises().size() + " exercises: ";
        ArrayList<Exercise> exerciseList = new ArrayList<>(workout.getExercises());
        for (int i = 0; i < exerciseList.size(); i++) {
            info += exerciseList.get(i).getName();
            if (i < exerciseList.size() - 1) {
                info += ", ";
            }
        }
        Label infoLabel = new Label(info);
        infoLabel.setTextFill(Color.web("#a8a8a8"));
        infoLabel.setFont(Font.font(14));

        row.getChildren().addAll(nameLabel, infoLabel);
        row.setOnMouseClicked(event -> selectWorkout(index));
        return row;
    }

    /**
     * Selects a workout and highlights its row with a gold border.
     * All other rows are shown in the normal style.
     *
     * @param index position of the workout to select
     */
    private void selectWorkout(int index) {
        selectedIndex = index;
        selectedWorkout = shownWorkouts.get(index);
        for (int i = 0; i < rows.size(); i++) {
            if (i == index) {
                rows.get(i).setStyle("-fx-background-color: #3d3d3d; "
                        + "-fx-border-color: #e1b531; -fx-border-width: 2;");
            } else {
                rows.get(i).setStyle("-fx-background-color: #323232; "
                        + "-fx-border-color: #5a5a5a;");
            }
        }
    }

    /**
     * Handles the Add Exercise button by opening the Add Exercise screen for
     * the selected workout. When the exercise is saved, this screen reloads so
     * the new exercise appears. Does nothing if no workout is selected.
     */
    @FXML
    protected void onAddExerciseClicked() {
        if (selectedWorkout == null) {
            return;
        }
        try {
            AddExerciseController.show(stage, selectedWorkout, () -> loadData());
        } catch (IOException e) {
            System.out.println("Could not open the add exercise screen: " + e.getMessage());
        }
    }

    /**
     * Handles the Start Workout button by saving the selected workout in the
     * DataManager and opening the workout screen. Does nothing if no workout
     * is selected.
     */
    @FXML
    protected void onStartWorkoutClicked() {
        if (selectedWorkout == null) {
            return;
        }
        dataManager.setCurrentWorkout(selectedWorkout);
        switchScreen("Workout-view");
    }
}
