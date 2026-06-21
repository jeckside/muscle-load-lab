# Muscle Load Lab

Android app for tracking workout load, weekly training balance, strength progress, and simple recovery insights.

I built it as a practical mobile app rather than a demo screen: it has local data storage, domain logic, analytics screens, and tests around the calculation layer.

## Screenshots

![Dashboard](docs/screenshots/mll-dark-final.png)
![Today](docs/screenshots/mll-dark-today.png)
![Week](docs/screenshots/mll-dark-week-fixed.png)

## What it does

- Tracks strength and cardio training sessions.
- Estimates effective sets and muscle load by region.
- Shows weekly load, strength progress, upper-body balance, and exercise history.
- Gives simple progression and training-balance hints.
- Stores data locally on the device.

## Tech stack

- Kotlin
- Jetpack Compose
- Android Architecture Components
- Room-style local persistence
- Gradle
- JUnit tests

## Project structure

- `app/src/main/java/com/muscleloadlab/data` - local storage and repositories
- `app/src/main/java/com/muscleloadlab/domain` - training-load calculations and insights
- `app/src/main/java/com/muscleloadlab/ui` - Compose screens and app state
- `app/src/test` - unit tests for domain logic

## Run locally

Use JDK 17 or newer.

```bash
./gradlew test
./gradlew assembleDebug
```

On Windows:

```powershell
.\gradlew.bat test
.\gradlew.bat assembleDebug
```

