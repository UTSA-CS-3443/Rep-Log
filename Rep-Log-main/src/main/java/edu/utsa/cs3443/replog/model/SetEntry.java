package edu.utsa.cs3443.replog.model;

/**
 * Represents one set the user logged during a workout session, such as
 * "Incline Bench Press, set 2: 8 reps at 120 lbs." A WorkoutSession holds a
 * list of these, so each completed workout records the actual reps and weight
 * of every set, even if they differ from the workout template.
 *
 * @author CtrlAltElite
 */
public class SetEntry {

    /** Name of the exercise this set was performed for. */
    private String exerciseName;
    /** Position of this set within the exercise (1 = first set). */
    private int setNumber;
    /** Number of reps completed in this set. */
    private int reps;
    /** Weight lifted in this set, in pounds; 0 means bodyweight. */
    private double weight;

    /**
     * Creates a logged set.
     *
     * @param exerciseName name of the exercise performed
     * @param setNumber    position of the set within the exercise (1 = first)
     * @param reps         number of reps completed
     * @param weight       weight lifted in pounds
     */
    public SetEntry(String exerciseName, int setNumber, int reps, double weight) {
        this.exerciseName = exerciseName;
        this.setNumber = setNumber;
        this.reps = reps;
        this.weight = weight;
    }

    /**
     * Returns the name of the exercise this set belongs to.
     *
     * @return the exercise name
     */
    public String getExerciseName() {
        return exerciseName;
    }

    /**
     * Returns this set's position within the exercise.
     *
     * @return the set number (1 = first set)
     */
    public int getSetNumber() {
        return setNumber;
    }

    /**
     * Returns the number of reps completed.
     *
     * @return the reps for this set
     */
    public int getReps() {
        return reps;
    }

    /**
     * Changes the number of reps, for example to fix a typo mid-workout.
     *
     * @param reps the new number of reps
     */
    public void setReps(int reps) {
        this.reps = reps;
    }

    /**
     * Returns the weight lifted.
     *
     * @return the weight in pounds; 0 means bodyweight
     */
    public double getWeight() {
        return weight;
    }

    /**
     * Changes the weight lifted, for example to fix a typo mid-workout.
     *
     * @param weight the new weight in pounds
     */
    public void setWeight(double weight) {
        this.weight = weight;
    }

    /**
     * Calculates the volume of this set (reps x weight).
     *
     * @return the set's volume in pounds
     */
    public double getVolume() {
        return reps * weight;
    }
}
