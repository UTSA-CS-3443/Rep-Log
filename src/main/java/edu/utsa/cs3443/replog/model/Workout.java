package edu.utsa.cs3443.replog.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a workout template, such as a user's Push, Pull, or Legs day.
 * A template is the plan: the list of exercises the user intends to do.
 * Completed workouts are stored separately as {@link WorkoutSession} objects,
 * so editing a template never changes past workout history.
 * <p>
 * Each user gets their own copies of the templates. Templates with a
 * userId of 0 are the starter templates that new users are given.
 *
 * @author CtrlAltElite
 */
public class Workout {
    /** Unique ID for this workout template. */
    private final int workoutId;
    /** ID of the user who owns this template; 0 for a starter template. */
    private final int userId;
    /** Display name of the workout. */
    private final String name;
    /** Category used to group workouts on the home screen, such as "Push". */
    private final String category;
    /** The exercises in this workout, in order. */
    private final ArrayList<Exercise> exercises = new ArrayList<>();

    /**
     * Creates a workout template with no exercises.
     *
     * @param workoutId unique ID for the workout
     * @param userId    ID of the owning user, or 0 for a starter template
     * @param name      display name of the workout
     * @param category  category such as "Push", "Pull", or "Legs"
     */
    public Workout(int workoutId, int userId, String name, String category) {
        this.workoutId = workoutId;
        this.userId = userId;
        this.name = name;
        this.category = category;
    }

    /**
     * Returns this workout's unique ID.
     *
     * @return the workout ID
     */
    public int getWorkoutId() {
        return workoutId;
    }

    /**
     * Returns the ID of the user who owns this workout.
     *
     * @return the owner's user ID, or 0 for a starter template
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Returns the display name of this workout.
     *
     * @return the workout name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the category this workout belongs to.
     *
     * @return the category, such as "Push"
     */
    public String getCategory() {
        return category;
    }

    /**
     * Returns the exercises in this workout. The returned list is a read-only
     * copy, so exercises can only be added or removed through
     * {@link #addExercise} and {@link #removeExercise}.
     *
     * @return an unmodifiable copy of the exercise list
     */
    public List<Exercise> getExercises() {
        return List.copyOf(exercises);
    }

    /**
     * Adds an exercise to the end of this workout.
     *
     * @param exercise the exercise to add
     * @throws NullPointerException if exercise is null
     */
    public void addExercise(Exercise exercise) {
        exercises.add(Objects.requireNonNull(exercise, "exercise"));
    }

    /**
     * Removes an exercise from this workout. Does nothing if the exercise
     * is not in the workout.
     *
     * @param exercise the exercise to remove
     */
    public void removeExercise(Exercise exercise) {
        exercises.remove(exercise);
    }
}
