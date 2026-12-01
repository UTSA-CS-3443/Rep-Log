# RepLog

## Description

RepLog is a JavaFX desktop workout tracker. Many lifters forget what they did last session, so RepLog keeps your workouts and history in one place. Create an account, pick a Push, Pull or Legs day, add, edit or delete exercises, check off what you complete, and review your workout history. Each user has their own workouts, and all data is saved in CSV files in the `data/` folder.

## Running the App

Requirements: JDK 17 or newer and Maven (included with IntelliJ IDEA). The first build needs internet access so Maven can download JavaFX. There is no database or server.

1. Clone or unzip the repository.
2. Open the project folder (the one containing `pom.xml`) in IntelliJ IDEA and let Maven load the dependencies.
3. Run `RepLogApplication` (`src/main/java/edu/utsa/cs3443/replog/RepLogApplication.java`) with the working directory set to the project root, which is IntelliJ's default, so the `data/` folder is found.
4. Log in with the demo account (username `test`, password `pw1234`), or click Create Account.

The app writes to the files in `data/` while it runs. To reset them, run `git restore data/`.

## Known Issues

- Workout progress isn't saved until you click Finish Workout. Leaving the workout screen or editing an exercise clears the checkmarks.
- Exercises added through the app start with a weight of 0 and show as bodyweight. Use Edit to set the weight.
- Commas are not allowed in names, because the data files are comma-separated. Only exercise names are checked, so avoid commas in account fields too.
- Passwords are stored as plain text in `Users.csv`.
- Editing or deleting an account, and creating or deleting whole workouts, are not implemented.

## Team

- [Jeremy Sanchez](https://github.com/Jeremy0219)
- [Veena Patel](https://github.com/danggnathan)
- [Nathan Dang](https://github.com/Norbert-Papp)
- [Norbert Papp](https://github.com/veenapateltx)