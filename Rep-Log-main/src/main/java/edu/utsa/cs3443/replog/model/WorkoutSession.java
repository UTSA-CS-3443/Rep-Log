package edu.utsa.cs3443.replog.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents one completed workout, such as the Push Day a user did on a
 * specific date. Unlike a {@link Workout} template, a session records what the
 * user actually did: every set, with its real reps and weight. Because users
 * can add, skip, or change exercises during a workout, two sessions from the
 * same template can be different.
 *
 * @author CtrlAltElite
 */
public class WorkoutSession {

    /** Unique ID for this session. */
    private int sessionId;
    /** ID of the workout template this session was started from. */
    private int workoutId;
    /** Name of the workout, copied from the template so history stays accurate if the template changes. */
    private String workoutName;
    /** Date the workout was done. */
    private LocalDate date;
    /** Every set logged during this session, in the order they were done. */
    private ArrayList<SetEntry> sets;

    /**
     * Creates a workout session with no sets logged yet.
     *
     * @param sessionId   unique ID for the session
     * @param workoutId   ID of the template the session was started from
     * @param workoutName name of the workout, such as "Push"; cannot be empty
     * @param date        date of the workout; cannot be null
     * @throws IllegalArgumentException if workoutName is empty or date is null
     */
    public WorkoutSession(int sessionId, int workoutId, String workoutName, LocalDate date) {
        if (workoutName == null || workoutName.isBlank()) {
            throw new IllegalArgumentException("Workout name cannot be empty");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        this.sessionId = sessionId;
        this.workoutId = workoutId;
        this.workoutName = workoutName;
        this.date = date;
        this.sets = new ArrayList<>();
    }

    /**
     * Adds a logged set to this session.
     *
     * @param set the set to add
     * @throws IllegalArgumentException if set is null
     */
    public void addSet(SetEntry set) {
        if (set == null) {
            throw new IllegalArgumentException("Set cannot be null");
        }
        sets.add(set);
    }

    /**
     * Removes a logged set from this session.
     *
     * @param set the set to remove
     * @return {@code true} if the set was found and removed
     */
    public boolean removeSet(SetEntry set) {
        return sets.remove(set);
    }

    /**
     * Counts how many different exercises were done in this session.
     * Multiple sets of the same exercise count as one exercise.
     *
     * @return the number of distinct exercises
     */
    public int getExerciseCount() {
        ArrayList<String> names = new ArrayList<>();
        for (SetEntry s : sets) {
            if (!names.contains(s.getExerciseName())) {
                names.add(s.getExerciseName());
            }
        }
        return names.size();
    }

    /**
     * Returns a one-line summary of this session for the history screen,
     * such as "2026-11-22 - Push Day   5 exercises".
     *
     * @return the session summary
     */
    public String viewSession()
    {
      int count = getExerciseCount();
      return date + " - " + workoutName + " Day   " + count
           + (count == 1 ? " exercise" : " exercises");
    }

    /**
     * Returns this session's unique ID.
     *
     * @return the session ID
     */
    public int getSessionId()
    {
      return sessionId;
    }

    /**
     * Returns the ID of the template this session was started from.
     *
     * @return the workout template ID
     */
    public int getWorkoutId()
    {
      return workoutId;
    }

    /**
     * Returns the name of the workout.
     *
     * @return the workout name, such as "Push"
     */
    public String getWorkoutName()
    {
      return workoutName;
    }

    /**
     * Returns the date the workout was done.
     *
     * @return the session date
     */
    public LocalDate getDate()
    {
      return date;
    }

    /**
     * Returns the sets logged in this session. The returned list is a copy,
     * so sets can only be changed through {@link #addSet} and {@link #removeSet}.
     *
     * @return a copy of the list of sets
     */
    public List<SetEntry> getSets()
    {
      return new ArrayList<>(sets);
    }
}
