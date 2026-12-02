package edu.utsa.cs3443.replog.model;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Handles all file input and output for RepLog.
 * <p>
 * DataManager is a singleton: there is only ever one instance, obtained through
 * {@link #getInstance()}. It loads users, workout templates, exercises, and
 * completed workout sessions from CSV files in the {@code data/} folder, keeps
 * them in memory, and writes changes back to those files. It also tracks
 * app-wide state such as the logged-in user and the currently selected workout,
 * so controllers never read or write files directly.
 *
 * @author CtrlAltElite
 */
public class DataManager {

    /** All registered users loaded from the users file. */
    private ArrayList<User> users;
    /** Path to the CSV file that stores user accounts. */
    private final String usersDataFilename;
    /** The user who is currently logged in, or {@code null} if no one is. */
    private User currentUser;

    /** All completed workout sessions loaded from the sessions file. */
    private ArrayList<WorkoutSession> sessions;
    /** Links between users and sessions; each entry is {@code {userId, sessionId}}. */
    private ArrayList<int[]> history;
    /** Path to the CSV file that stores completed workout sessions. */
    private final String sessionsDataFilename;
    /** Path to the CSV file that stores each logged set. */
    private final String setsDataFilename;
    /** Path to the CSV file that links users to their sessions. */
    private final String historyDataFilename;

    /** All exercises across every workout template. */
    private ArrayList<Exercise> exercises;
    /** All workout templates, including the starter templates (userId 0). */
    private ArrayList<Workout> workouts;
    /** Path to the CSV file that stores exercises. */
    private final String exercisesDataFilename;
    /** Path to the CSV file that stores workout templates. */
    private final String workoutsDataFilename;
    /** Path to the CSV file that links workouts to their exercises. */
    private final String workoutExercisesDataFilename;
    /** The workout category the user selected on the home screen (e.g. "Push"). */
    private String currentCategory;
    /** The workout template the user currently has open. */
    private Workout currentWorkout;

    /** The single shared instance of this class. */
    private static DataManager instance;

    /**
     * Creates an empty DataManager and sets the data file paths.
     * Private so the class can only be created through {@link #getInstance()}.
     */
    private DataManager() {
        users = new ArrayList<>();
        usersDataFilename = "data/Users.csv";

        sessions = new ArrayList<>();
        history = new ArrayList<>();
        sessionsDataFilename = "data/WorkoutSession.csv";
        setsDataFilename = "data/SessionSet.csv";
        historyDataFilename = "data/UserHistory.csv";

        exercises = new ArrayList<>();
        workouts = new ArrayList<>();
        exercisesDataFilename = "data/Exercise.csv";
        workoutsDataFilename = "data/Workout.csv";
        workoutExercisesDataFilename = "data/WorkoutExercise.csv";
    }

    /**
     * Returns the shared DataManager instance, creating it and loading all
     * data files the first time it is called.
     *
     * @return the single DataManager instance
     */
    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
            instance.loadUsersDataFromFile();
            instance.loadSessionsDataFromFile();
            instance.loadExercisesDataFromFile();
            instance.loadWorkoutsDataFromFile();
        }
        return instance;
    }

    /**
     * Reads every user from the users file into memory.
     * Creates the file with a header row if it does not exist yet.
     * Lines that do not have the expected number of fields are skipped.
     */
    public void loadUsersDataFromFile() {
        try {
            Scanner scanner = new Scanner(new File(usersDataFilename));
            scanner.nextLine();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                User user = convertLineToUserObject(line, ",");
                if (user != null) {
                    users.add(user);
                }
            }
            scanner.close();
        } catch (FileNotFoundException fnfEx) {
            System.out.println("File not found: " + fnfEx.getMessage());
            createUsersFile();
        } catch (Exception e) {
            System.out.println("Error reading users file: " + e.getMessage());
        }
    }

    /**
     * Returns the list of all registered users.
     *
     * @return the list of users
     */
    public ArrayList<User> getUsersList() {
        return users;
    }

    /**
     * Finds a user by username.
     *
     * @param username the username to search for
     * @return the matching user, or {@code null} if none exists
     */
    public User findUser(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Finds a user whose username and password both match. Used to log in.
     *
     * @param username the username entered on the login screen
     * @param password the password entered on the login screen
     * @return the matching user, or {@code null} if the login is invalid
     */
    public User findUser(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username) && user.checkPassword(password)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Checks whether a username is already taken.
     *
     * @param username the username to check
     * @return {@code true} if a user with this username exists
     */
    public boolean isUserExists(String username) {
        return findUser(username) != null;
    }

    /**
     * Returns the next unused user ID (one more than the highest existing ID).
     *
     * @return the next available user ID
     */
    public int getNextUserId() {
        int maxId = 0;
        for (User user : users) {
            if (user.getUserId() > maxId) {
                maxId = user.getUserId();
            }
        }
        return maxId + 1;
    }

    /**
     * Adds a new user and appends them to the users file.
     *
     * @param user the user to add
     * @return {@code true} if the user was added, or {@code false} if the user
     *         is {@code null} or the username is already taken
     */
    public boolean addNewUser(User user) {
        if (user != null) {
            for (User u : users) {
                if (u.getUsername().equals(user.getUsername())) {
                    return false;
                }
            }
            users.add(user);
            addUserLineToFile(convertUserObjectToLine(user, ","));
            return true;
        }
        return false;
    }

    /**
     * Sets the logged-in user. If this user has no workouts yet, gives them
     * their own copies of the starter Push, Pull, and Legs templates.
     *
     * @param user the user who just logged in; ignored if {@code null}
     */
    public void setCurrentUser(User user) {
        if (user != null) {
            currentUser = user;
            if (!userHasWorkouts(user.getUserId())) {
                createStarterWorkoutsForUser(user);
            }
        }
    }

    /**
     * Returns the logged-in user.
     *
     * @return the current user, or {@code null} if no one is logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Logs out the current user.
     */
    public void logoutUser() {
        currentUser = null;
    }

    /**
     * Appends one line to the end of the users file.
     *
     * @param line the CSV line to write
     */
    private void addUserLineToFile(String line) {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(usersDataFilename, true));
            bw.write(line);
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("Error writing to users file: " + e.getMessage());
        }
    }

    /**
     * Converts a line from the users file into a User object.
     * Expected format: {@code userId,username,name,email,password,age,startingWeight}.
     *
     * @param line      one line from the users file
     * @param delimiter the character separating the fields
     * @return the User, or {@code null} if the line does not have 7 fields
     */
    private User convertLineToUserObject(String line, String delimiter) {
        String[] fields = line.split(delimiter);
        if (fields.length != 7) {
            return null;
        }
        return new User(Integer.parseInt(fields[0]), fields[1], fields[2], fields[3],
                fields[4], Integer.parseInt(fields[5]), Double.parseDouble(fields[6]));
    }

    /**
     * Converts a User object into a line for the users file.
     *
     * @param user      the user to convert
     * @param delimiter the character used to separate the fields
     * @return the user as a single CSV line
     */
    private String convertUserObjectToLine(User user, String delimiter) {
        return user.getUserId() + delimiter + user.getUsername() + delimiter + user.getName()
                + delimiter + user.getEmail() + delimiter + user.getPassword() + delimiter
                + user.getAge() + delimiter + user.getStartingWeight();
    }

    /**
     * Creates a new users file containing only the header row.
     */
    private void createUsersFile() {
        try {
            FileWriter writer = new FileWriter(usersDataFilename);
            writer.write("userId,username,name,email,password,age,startingWeight\n");
            writer.close();
            System.out.println("File created successfully!");
        } catch (IOException ex) {
            System.out.println("Error creating users file: " + ex.getMessage());
        }
    }

    /**
     * Loads all completed workout sessions, their logged sets, and the
     * user-to-session history links from their files. Clears any sessions
     * already in memory first. Blank lines are skipped, and sets whose session
     * cannot be found are ignored.
     */
    public void loadSessionsDataFromFile() {
        sessions.clear();
        history.clear();
        try {
            Scanner scanner = new Scanner(new File(sessionsDataFilename));
            scanner.nextLine();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(",");
                sessions.add(new WorkoutSession(Integer.parseInt(fields[0]),
                        Integer.parseInt(fields[1]), fields[2], LocalDate.parse(fields[3])));
            }
            scanner.close();

            scanner = new Scanner(new File(setsDataFilename));
            scanner.nextLine();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(",");
                WorkoutSession session = findSession(Integer.parseInt(fields[0]));
                if (session != null) {
                    session.addSet(new SetEntry(fields[1], Integer.parseInt(fields[2]),
                            Integer.parseInt(fields[3]), Double.parseDouble(fields[4])));
                }
            }
            scanner.close();

            scanner = new Scanner(new File(historyDataFilename));
            scanner.nextLine();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(",");
                history.add(new int[]{Integer.parseInt(fields[0]), Integer.parseInt(fields[1])});
            }
            scanner.close();
        } catch (FileNotFoundException fnfEx) {
            System.out.println("History file not found: " + fnfEx.getMessage());
        } catch (Exception e) {
            System.out.println("Error reading history files: " + e.getMessage());
        }
    }

    /**
     * Finds a completed workout session by its ID.
     *
     * @param sessionId the ID of the session to find
     * @return the matching session, or {@code null} if none exists
     */
    public WorkoutSession findSession(int sessionId) {
        for (WorkoutSession session : sessions) {
            if (session.getSessionId() == sessionId) {
                return session;
            }
        }
        return null;
    }

    /**
     * Returns every completed workout session that belongs to a user.
     *
     * @param userId the ID of the user whose history to get
     * @return the user's sessions, in the order they were saved
     */
    public ArrayList<WorkoutSession> getSessionsForUser(int userId) {
        ArrayList<WorkoutSession> result = new ArrayList<>();
        for (int[] link : history) {
            if (link[0] == userId) {
                WorkoutSession session = findSession(link[1]);
                if (session != null) {
                    result.add(session);
                }
            }
        }
        return result;
    }

    /**
     * Returns the next unused session ID (one more than the highest existing ID).
     *
     * @return the next available session ID
     */
    public int getNextSessionId() {
        int maxId = 0;
        for (WorkoutSession session : sessions) {
            if (session.getSessionId() > maxId) {
                maxId = session.getSessionId();
            }
        }
        return maxId + 1;
    }

    /**
     * Saves a finished workout session for a user. Adds it to memory and
     * appends it to the sessions, sets, and history files.
     *
     * @param session the completed session to save
     * @param userId  the ID of the user who completed it
     */
    public void saveSession(WorkoutSession session, int userId) {
        sessions.add(session);
        history.add(new int[]{userId, session.getSessionId()});
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(sessionsDataFilename, true));
            bw.write(session.getSessionId() + "," + session.getWorkoutId() + ","
                    + session.getWorkoutName() + "," + session.getDate());
            bw.newLine();
            bw.close();

            bw = new BufferedWriter(new FileWriter(setsDataFilename, true));
            for (SetEntry set : session.getSets()) {
                bw.write(session.getSessionId() + "," + set.getExerciseName() + ","
                        + set.getSetNumber() + "," + set.getReps() + "," + set.getWeight());
                bw.newLine();
            }
            bw.close();

            bw = new BufferedWriter(new FileWriter(historyDataFilename, true));
            bw.write(userId + "," + session.getSessionId());
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("Error saving session: " + e.getMessage());
        }
    }

    /**
     * Loads every exercise from the exercises file into memory.
     * Clears any exercises already in memory first. Blank lines are skipped.
     */
    public void loadExercisesDataFromFile() {
        exercises.clear();
        try {
            Scanner scanner = new Scanner(new File(exercisesDataFilename));
            scanner.nextLine();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(",");
                exercises.add(new Exercise(Integer.parseInt(fields[0]), fields[1],
                        Integer.parseInt(fields[2]), Integer.parseInt(fields[3]),
                        Double.parseDouble(fields[4])));
            }
            scanner.close();
        } catch (FileNotFoundException fnfEx) {
            System.out.println("Exercise file not found: " + fnfEx.getMessage());
        } catch (Exception e) {
            System.out.println("Error reading exercises file: " + e.getMessage());
        }
    }

    /**
     * Loads every workout template, then uses the workout-exercise link file
     * to attach each exercise to its workout. Exercises must be loaded first,
     * so call {@link #loadExercisesDataFromFile()} before this method.
     */
    public void loadWorkoutsDataFromFile() {
        workouts.clear();
        try {
            Scanner scanner = new Scanner(new File(workoutsDataFilename));
            scanner.nextLine();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(",");
                workouts.add(new Workout(Integer.parseInt(fields[0]),
                        Integer.parseInt(fields[1]), fields[2], fields[3]));
            }
            scanner.close();

            scanner = new Scanner(new File(workoutExercisesDataFilename));
            scanner.nextLine();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(",");
                Workout workout = findWorkout(Integer.parseInt(fields[0]));
                Exercise exercise = findExercise(Integer.parseInt(fields[1]));
                if (workout != null && exercise != null) {
                    workout.addExercise(exercise);
                }
            }
            scanner.close();
        } catch (FileNotFoundException fnfEx) {
            System.out.println("Workout file not found: " + fnfEx.getMessage());
        } catch (Exception e) {
            System.out.println("Error reading workouts files: " + e.getMessage());
        }
    }

    /**
     * Returns the list of all exercises.
     *
     * @return every exercise in memory
     */
    public ArrayList<Exercise> getExercisesList() {
        return exercises;
    }

    /**
     * Returns the list of all workout templates.
     *
     * @return every workout in memory
     */
    public ArrayList<Workout> getWorkoutsList() {
        return workouts;
    }

    /**
     * Finds an exercise by its ID.
     *
     * @param exerciseId the ID of the exercise to find
     * @return the matching exercise, or {@code null} if none exists
     */
    public Exercise findExercise(int exerciseId) {
        for (Exercise exercise : exercises) {
            if (exercise.getExerciseId() == exerciseId) {
                return exercise;
            }
        }
        return null;
    }

    /**
     * Finds a workout template by its ID.
     *
     * @param workoutId the ID of the workout to find
     * @return the matching workout, or {@code null} if none exists
     */
    public Workout findWorkout(int workoutId) {
        for (Workout workout : workouts) {
            if (workout.getWorkoutId() == workoutId) {
                return workout;
            }
        }
        return null;
    }

    /**
     * Returns the logged-in user's workouts in one category.
     *
     * @param category the category to filter by, such as "Push" (not case-sensitive)
     * @return the current user's workouts in that category, or an empty list
     *         if no one is logged in
     */
    public ArrayList<Workout> getWorkoutsByCategory(String category) {
        ArrayList<Workout> result = new ArrayList<>();
        if (currentUser == null) {
            return result;
        }
        for (Workout workout : workouts) {
            if (workout.getUserId() == currentUser.getUserId()
                    && workout.getCategory().equalsIgnoreCase(category)) {
                result.add(workout);
            }
        }
        return result;
    }

    /**
     * Checks whether a user already has their own workout templates.
     *
     * @param userId the ID of the user to check
     * @return {@code true} if at least one workout belongs to this user
     */
    public boolean userHasWorkouts(int userId) {
        for (Workout workout : workouts) {
            if (workout.getUserId() == userId) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the next unused workout ID (one more than the highest existing ID).
     *
     * @return the next available workout ID
     */
    public int getNextWorkoutId() {
        int maxId = 0;
        for (Workout workout : workouts) {
            if (workout.getWorkoutId() > maxId) {
                maxId = workout.getWorkoutId();
            }
        }
        return maxId + 1;
    }

    /**
     * Gives a new user their own copies of the starter workout templates
     * (the workouts with userId 0) and their exercises, so editing them does
     * not change the templates or other users' workouts. The copies are added
     * to memory and appended to the workout, exercise, and link files.
     *
     * @param user the user to create starter workouts for
     */
    private void createStarterWorkoutsForUser(User user) {
        ArrayList<Workout> templates = new ArrayList<>();
        for (Workout workout : workouts) {
            if (workout.getUserId() == 0) {
                templates.add(workout);
            }
        }
        try {
            BufferedWriter workoutWriter = new BufferedWriter(new FileWriter(workoutsDataFilename, true));
            BufferedWriter exerciseWriter = new BufferedWriter(new FileWriter(exercisesDataFilename, true));
            BufferedWriter linkWriter = new BufferedWriter(new FileWriter(workoutExercisesDataFilename, true));

            for (Workout template : templates) {
                Workout copy = new Workout(getNextWorkoutId(), user.getUserId(),
                        template.getName(), template.getCategory());
                workouts.add(copy);
                workoutWriter.write(copy.getWorkoutId() + "," + copy.getUserId() + ","
                        + copy.getName() + "," + copy.getCategory());
                workoutWriter.newLine();

                for (Exercise original : template.getExercises()) {
                    Exercise exerciseCopy = new Exercise(getNextExerciseId(), original.getName(),
                            original.getTargetSets(), original.getTargetReps(),
                            original.getTargetWeight());
                    exercises.add(exerciseCopy);
                    copy.addExercise(exerciseCopy);
                    exerciseWriter.write(exerciseCopy.getExerciseId() + "," + exerciseCopy.getName()
                            + "," + exerciseCopy.getTargetSets() + "," + exerciseCopy.getTargetReps()
                            + "," + exerciseCopy.getTargetWeight());
                    exerciseWriter.newLine();
                    linkWriter.write(copy.getWorkoutId() + "," + exerciseCopy.getExerciseId());
                    linkWriter.newLine();
                }
            }

            workoutWriter.close();
            exerciseWriter.close();
            linkWriter.close();
        } catch (IOException e) {
            System.out.println("Error creating starter workouts: " + e.getMessage());
        }
    }

    /**
     * Returns the next unused exercise ID (one more than the highest existing ID).
     *
     * @return the next available exercise ID
     */
    public int getNextExerciseId() {
        int maxId = 0;
        for (Exercise exercise : exercises) {
            if (exercise.getExerciseId() > maxId) {
                maxId = exercise.getExerciseId();
            }
        }
        return maxId + 1;
    }

    /**
     * Adds a new exercise to a workout template. Adds it to memory and appends
     * it to the exercises file and the workout-exercise link file.
     *
     * @param workout  the workout to add the exercise to
     * @param exercise the new exercise
     */
    public void addExerciseToWorkout(Workout workout, Exercise exercise) {
        exercises.add(exercise);
        workout.addExercise(exercise);
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(exercisesDataFilename, true));
            bw.write(exercise.getExerciseId() + "," + exercise.getName() + ","
                    + exercise.getTargetSets() + "," + exercise.getTargetReps() + ","
                    + exercise.getTargetWeight());
            bw.newLine();
            bw.close();

            bw = new BufferedWriter(new FileWriter(workoutExercisesDataFilename, true));
            bw.write(workout.getWorkoutId() + "," + exercise.getExerciseId());
            bw.newLine();
            bw.close();
        } catch (IOException e) {
            System.out.println("Error saving exercise: " + e.getMessage());
        }
    }

    /**
     * Removes an exercise from one workout and saves the updated links. The
     * exercise record stays available to any other workout that uses it.
     *
     * @param workout the workout to update
     * @param exercise the exercise to remove
     * @throws IOException if the workout link cannot be read or saved
     */
    public void removeExerciseFromWorkout(Workout workout, Exercise exercise) throws IOException {
        if (!workout.getExercises().contains(exercise)) {
            throw new IOException("Exercise is no longer in this workout.");
        }

        Path linkFile = Path.of(workoutExercisesDataFilename).toAbsolutePath();
        List<String> links = Files.readAllLines(linkFile);
        int linkIndex = findWorkoutExerciseLink(links, workout.getWorkoutId(), exercise.getExerciseId());
        if (linkIndex < 0) {
            throw new IOException("Workout exercise link not found.");
        }
        links = new ArrayList<>(links);
        links.remove(linkIndex);

        Path updatedFile = Files.createTempFile(linkFile.getParent(), "workout-exercises-", ".tmp");
        try {
            Files.write(updatedFile, links);
            Files.move(updatedFile, linkFile, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(updatedFile);
        }
        workout.removeExercise(exercise);
    }

    /**
     * Finds the row in the workout-exercise link file that connects a workout
     * to an exercise. Skips the header row and any rows that can't be read.
     *
     * @param links      every line of the link file, including the header
     * @param workoutId  the workout's ID
     * @param exerciseId the exercise's ID
     * @return the index of the matching line, or -1 if there is none
     */
    private int findWorkoutExerciseLink(List<String> links, int workoutId, int exerciseId) {
        for (int i = 1; i < links.size(); i++) {
            String[] fields = links.get(i).split(",", 3);
            if (fields.length < 2) {
                continue;
            }
            try {
                if (Integer.parseInt(fields[0]) == workoutId && Integer.parseInt(fields[1]) == exerciseId) {
                    return i;
                }
            } catch (NumberFormatException e) {
                // Leave unrecognized rows as they were.
            }
        }
        return -1;
    }

    /**
     * Rewrites the entire exercises file from the exercises in memory.
     * Call this after editing an exercise so the change is saved.
     */
    public void saveExercisesToFile() {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(exercisesDataFilename));
            bw.write("exerciseId,name,sets,reps,weight");
            bw.newLine();
            for (Exercise exercise : exercises) {
                bw.write(exercise.getExerciseId() + "," + exercise.getName() + ","
                        + exercise.getTargetSets() + "," + exercise.getTargetReps() + ","
                        + exercise.getTargetWeight());
                bw.newLine();
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("Error saving exercises file: " + e.getMessage());
        }
    }

    /**
     * Stores the workout category the user picked on the home screen,
     * so the next screen knows which workouts to show.
     *
     * @param category the selected category, such as "Push"
     */
    public void setCurrentCategory(String category) {
        currentCategory = category;
    }

    /**
     * Returns the workout category the user picked on the home screen.
     *
     * @return the selected category, or {@code null} if none has been picked
     */
    public String getCurrentCategory() {
        return currentCategory;
    }

    /**
     * Stores the workout template the user currently has open,
     * so other screens (edit, delete, start workout) can use it.
     *
     * @param workout the workout being viewed
     */
    public void setCurrentWorkout(Workout workout) {
        currentWorkout = workout;
    }

    /**
     * Returns the workout template the user currently has open.
     *
     * @return the current workout, or {@code null} if none is open
     */
    public Workout getCurrentWorkout() {
        return currentWorkout;
    }
}
