package edu.utsa.cs3443.replog.model;

/**
 * Represents one exercise in a workout template, such as "Incline Bench Press"
 * on Push Day. Stores the planned (target) sets, reps, and weight for the
 * exercise. All values are validated, so an Exercise can never hold an empty
 * name, fewer than one set or rep, or a negative weight.
 *
 * @author CtrlAltElite
 */
public class Exercise {
    /** Unique ID for this exercise. */
    private int exerciseId;
    /** Name of the exercise, such as "Pec Deck". */
    private String name;
    /** Planned number of sets. */
    private int targetSets;
    /** Planned number of reps per set. */
    private int targetReps;
    /** Planned weight in pounds; 0 means bodyweight. */
    private double targetWeight;

    /**
     * Creates a new exercise with the given target values.
     *
     * @param exerciseId   unique ID for the exercise
     * @param name         name of the exercise; cannot be empty
     * @param targetSets   planned number of sets; must be at least 1
     * @param targetReps   planned reps per set; must be at least 1
     * @param targetWeight planned weight in pounds; cannot be negative
     * @throws IllegalArgumentException if any value is invalid
     */
    public Exercise(int exerciseId, String name, int targetSets, int targetReps, double targetWeight) {
        this.exerciseId = exerciseId;
        setName(name);
        setTargetSets(targetSets);
        setTargetReps(targetReps);
        setTargetWeight(targetWeight);
    }

    /**
     * Updates all of this exercise's details at once. Used by the
     * Edit Exercise screen.
     *
     * @param name         new name; cannot be empty
     * @param targetSets   new number of sets; must be at least 1
     * @param targetReps   new reps per set; must be at least 1
     * @param targetWeight new weight in pounds; cannot be negative
     * @throws IllegalArgumentException if any value is invalid
     */
    public void updateExercise(String name, int targetSets, int targetReps, double targetWeight) {
        setName(name);
        setTargetSets(targetSets);
        setTargetReps(targetReps);
        setTargetWeight(targetWeight);
    }

    /**
     * Calculates the planned training volume for this exercise
     * (sets x reps x weight).
     *
     * @return the total planned volume in pounds
     */
    public double calculateVolume() {
        return targetSets * targetReps * targetWeight;
    }

    /**
     * Returns this exercise's unique ID.
     *
     * @return the exercise ID
     */
    public int getExerciseId() { return exerciseId; }

    /**
     * Returns the name of this exercise.
     *
     * @return the exercise name
     */
    public String getName() { return name; }

    /**
     * Returns the planned number of sets.
     *
     * @return the target sets
     */
    public int getTargetSets() { return targetSets; }

    /**
     * Returns the planned reps per set.
     *
     * @return the target reps
     */
    public int getTargetReps() { return targetReps; }

    /**
     * Returns the planned weight in pounds.
     *
     * @return the target weight; 0 means bodyweight
     */
    public double getTargetWeight() { return targetWeight; }

    /**
     * Sets the exercise name, removing extra spaces at the start and end.
     *
     * @param name the new name
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Exercise name can't be empty.");
        }
        this.name = name.trim();
    }

    /**
     * Sets the planned number of sets.
     *
     * @param targetSets the new number of sets
     * @throws IllegalArgumentException if targetSets is less than 1
     */
    public void setTargetSets(int targetSets) {
        if (targetSets < 1) {
            throw new IllegalArgumentException("Sets must be at least 1.");
        }
        this.targetSets = targetSets;
    }

    /**
     * Sets the planned reps per set.
     *
     * @param targetReps the new number of reps
     * @throws IllegalArgumentException if targetReps is less than 1
     */
    public void setTargetReps(int targetReps) {
        if (targetReps < 1) {
            throw new IllegalArgumentException("Reps must be at least 1.");
        }
        this.targetReps = targetReps;
    }

    /**
     * Sets the planned weight in pounds.
     *
     * @param targetWeight the new weight; 0 means bodyweight
     * @throws IllegalArgumentException if targetWeight is negative
     */
    public void setTargetWeight(double targetWeight) {
        if (targetWeight < 0) {
            throw new IllegalArgumentException("Weight can't be negative.");
        }
        this.targetWeight = targetWeight;
    }
}
