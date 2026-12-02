package edu.utsa.cs3443.replog;

import edu.utsa.cs3443.replog.model.DataManager;
import edu.utsa.cs3443.replog.model.SetEntry;
import edu.utsa.cs3443.replog.model.User;
import edu.utsa.cs3443.replog.model.WorkoutSession;
import java.util.ArrayList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller for the Workout History screen. Shows the logged-in user's
 * completed workouts, newest first, along with their total number of
 * workouts and total volume lifted. All values are calculated from the
 * saved sessions loaded by the {@link DataManager}.
 *
 * @author CtrlAltElite
 */
public class HistoryController extends BaseController {

    /** Label for the screen title, such as "Nathan's History". */
    @FXML private Label historyTitleLabel;
    /** Label for the greeting under the title. */
    @FXML private Label historySubtitleLabel;
    /** Label that shows the stats and the list of past workouts. */
    @FXML private Label statsLabel;

    /**
     * Called automatically by JavaFX after the FXML file is loaded.
     * Gets the shared DataManager and fills in the screen.
     */
    @FXML
    public void initialize() {
        dataManager = DataManager.getInstance();
        loadData();
    }

    /**
     * Loads the current user's saved workout sessions and displays them.
     * Shows the total number of workouts, the total volume lifted across
     * every set (reps x weight), and a one-line summary of each session,
     * newest first. If the user has no sessions yet, shows a message
     * telling them to finish a workout instead.
     */
    public void loadData() {
        User user = dataManager.getCurrentUser();
        historyTitleLabel.setText(user.getName() + "'s History");
        historySubtitleLabel.setText("Here is how you've done so far, " + user.getName() + "!");

        ArrayList<WorkoutSession> sessions = dataManager.getSessionsForUser(user.getUserId());
        if (sessions.isEmpty()) {
            statsLabel.setText("No workouts logged yet. Finish a workout to see it here.");
            return;
        }

        double totalVolume = 0;
        for (WorkoutSession s : sessions) {
            for (SetEntry set : s.getSets()) {
                totalVolume += set.getVolume();
            }
        }

        String text = "Total workouts: " + sessions.size() + "\n"
                + "Total volume: " + (int) totalVolume + " lbs\n\n";
        for (int i = sessions.size() - 1; i >= 0; i--) {
            text += sessions.get(i).viewSession() + "\n";
        }
        statsLabel.setText(text);
    }
}
