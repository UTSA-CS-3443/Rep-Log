package edu.utsa.cs3443.replog.model;

/**
 * Represents a RepLog account. Stores the user's login credentials and
 * profile details (name, email, age, and starting weight). Profile and
 * password changes go through {@link #updateProfile} and
 * {@link #updatePassword}, which validate the new values first. The password
 * is never exposed publicly; logins are checked with {@link #checkPassword}.
 *
 * @author CtrlAltElite
 */
public class User {
    /** Name the user logs in with; must be unique. */
    private String username;
    /** Unique ID for this user. */
    private int userId;
    /** The user's display name. */
    private String name;
    /** The user's email address. */
    private String email;
    /** The user's password. */
    private String password;
    /** The user's age in years. */
    private int age;
    /** The user's body weight in pounds when they started using RepLog. */
    private double startingWeight;

        /**
     * Creates a user account. The profile values are checked by
     * {@link #updateProfile}, so an invalid account cannot be created.
     *
     * @param userId         unique ID for the user
     * @param username       name used to log in; cannot be empty
     * @param name           the user's display name
     * @param email          the user's email address; must contain "@"
     * @param password       the user's password
     * @param age            the user's age in years; must be greater than 0
     * @param startingWeight the user's starting body weight in pounds; must be greater than 0
     * @throws IllegalArgumentException if any profile value is invalid
     */
    public User(int userId, String username, String name, String email, String password, int age, double startingWeight) {
        this.userId = userId;
        this.password = password;
        updateProfile(username, name, email, age, startingWeight);
    }

    /**
     * Updates the user's profile details after checking that they are valid.
     *
     * @param username       new username; cannot be empty
     * @param name           new display name
     * @param email          new email; must contain "@"
     * @param age            new age; must be greater than 0
     * @param startingWeight new starting weight in pounds; must be greater than 0
     * @throws IllegalArgumentException if any value is invalid
     */
    public void updateProfile(String username, String name, String email, int age, double startingWeight) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException ("Username cannot be empty");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException ("Please enter a valid email");
        }
        if(age <= 0) {
            throw new IllegalArgumentException ("Please enter a valid age.");
        }
        if (startingWeight <= 0) {
            throw new IllegalArgumentException ("Please enter a valid starting weight.");
        }
        this.username = username;
        this.email = email;
        this.name = name;
        this.age = age;
        this.startingWeight = startingWeight;
    }

    /**
     * Checks whether a password matches this user's password. Used when
     * logging in and before changing the password.
     *
     * @param attempt the password to check
     * @return {@code true} if the password is correct
     */
   public boolean checkPassword(String attempt) {
       return password.equals(attempt);
   }

    /**
     * Changes the user's password after confirming the old one.
     *
     * @param oldPassword the user's current password
     * @param newPassword the new password; must be at least 6 characters
     * @throws IllegalArgumentException if the old password is wrong or the
     *                                  new password is too short
     */
    public void updatePassword(String oldPassword, String newPassword) {
        if (!checkPassword(oldPassword)) {
            throw new IllegalArgumentException ("Password is incorrect");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException ("Password must be at least 6 characters");
        }
        this.password = newPassword;
    }

    /**
     * Returns the user's account details as text for the account screen.
     *
     * @return the username, name, and email, one per line
     */
    public String viewAccount() {
        return "Username: " + username + "\n"
        + "Name: " + name + "\n"
        + "Email: " + email + "\n";
    }

    /**
     * Returns this user's unique ID.
     *
     * @return the user ID
     */
    public int getUserId() {return userId;}

    /**
     * Returns the name the user logs in with.
     *
     * @return the username
     */
    public String getUsername() {return username;}

    /**
     * Returns the user's display name.
     *
     * @return the name
     */
    public String getName() { return name;}

    /**
     * Returns the user's email address.
     *
     * @return the email
     */
    public String getEmail(){ return email;}

    /**
     * Returns the user's password. Package-private so only classes in the
     * model package, such as DataManager, can read it to save the account.
     *
     * @return the password
     */
    String getPassword() {return password;}

    /**
     * Returns the user's age.
     *
     * @return the age in years
     */
    public int getAge() {return age;}

    /**
     * Returns the user's starting body weight.
     *
     * @return the starting weight in pounds
     */
    public double getStartingWeight() {return startingWeight;}

}
