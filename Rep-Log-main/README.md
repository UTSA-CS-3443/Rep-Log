# RepLog

Project Repo for Ctrl Alt Elite

## Description

RepLog is a JavaFX desktop workout tracker. Many lifters forget what they did last session, so RepLog keeps your workouts and history in one place. Create an account, pick a Push, Pull or Legs day, add, edit or delete exercises, check off what you complete, and review your workout history. Each user has their own workouts, and all data is saved in CSV files in the `data/` folder.

## Installation

Requirements:

* Java JDK 17 or newer
* Internet access the first time you run the app. The included Maven wrapper downloads Maven and JavaFX on the first run.
* Git (only if you are cloning)

There is no database or server. Maven is included in the repo, so no other setup is needed.

### Get the code

Clone the repo:

```
git clone https://github.com/UTSA-CS-3443/Rep-Log.git
cd Rep-Log
```

Or download the zip from GitHub (Code > Download ZIP), unzip it, and open a terminal in the unzipped folder.

### Run the app

Run these from the project root (the folder containing `pom.xml`) so the `data/` folder is found.

Windows:

```
mvnw.cmd clean javafx:run
```

Mac or Linux:

```
./mvnw clean javafx:run
```

If Mac or Linux says "permission denied", run `sh mvnw clean javafx:run` instead.

You can also open the project folder in IntelliJ IDEA, let Maven load, and run `RepLogApplication` (`src/main/java/edu/utsa/cs3443/replog/RepLogApplication.java`).

The first run takes a minute while the dependencies download. The login screen opens when it is done.

## Using the app

1. Log in with the demo account (username `test`, password `pw1234`), or click Create Account.
2. Pick a Push, Pull or Legs day, select a workout and click Start Workout.
3. Check off the exercises you complete and click Finish Workout to save the session to History.

The app writes to the files in `data/` while it runs. To reset them, run `git restore data/`.

## Known Issues

* Workout progress isn't saved until you click Finish Workout. Leaving the workout screen or editing an exercise clears the checkmarks.
* Exercises added through the app start with a weight of 0 and show as bodyweight. Use Edit to set the weight.
* Commas are not allowed in names, because the data files are comma-separated. Only exercise names are checked, so avoid commas in account fields too.
* Passwords are stored as plain text in `Users.csv`.

## Contributors

* [Jeremy Sanchez](https://github.com/Jeremy0219)
* [Veena Patel](https://github.com/veenapateltx)
* [Nathan Dang](https://github.com/danggnathan)
* [Norbert Papp](https://github.com/Norbert-Papp)