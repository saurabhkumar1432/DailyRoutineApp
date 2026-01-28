# DailyFlow - Daily Routine App

A simple, offline-first Android app for building and tracking daily routines.

## Features

- ✅ Create custom daily routines with time-based tasks
- ✅ Track task completion throughout the day
- ✅ View progress statistics and history
- ✅ 100% offline - all data stored locally
- ✅ Clean, modern UI with dark theme
- ✅ No account required, no internet needed

## Tech Stack

- **Language**: Kotlin
- **UI**: Material Design 3, ViewBinding
- **Database**: SQLite (local storage)
- **Architecture**: Simple Fragment-based navigation
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

## Project Structure

```
app/
├── src/main/
│   ├── java/com/dailyflow/routine/
│   │   ├── MainActivity.kt
│   │   ├── data/
│   │   │   ├── DatabaseHelper.kt
│   │   │   └── RoutineTask.kt
│   │   └── ui/
│   │       ├── WelcomeFragment.kt
│   │       ├── DashboardFragment.kt
│   │       ├── RoutineSetupFragment.kt
│   │       ├── AddTaskFragment.kt
│   │       ├── HistoryFragment.kt
│   │       └── TaskAdapter.kt
│   └── res/
│       ├── layout/
│       ├── values/
│       └── drawable/
```

## Setup Instructions

1. **Prerequisites**:
   - Android Studio (latest version recommended)
   - JDK 8 or higher
   - Android SDK with API 34

2. **Build the app**:
   ```bash
   cd DailyRoutineApp
   ./gradlew build
   ```

3. **Run on device/emulator**:
   - Open project in Android Studio
   - Click "Run" or press Shift+F10
   - Select your device/emulator

## How to Use

1. **First Launch**: Welcome screen with onboarding
2. **Add Tasks**: Tap "Create My Daily Routine" → Add tasks with time, title, and description
3. **Daily Dashboard**: View and check off tasks throughout the day
4. **Track Progress**: See completion percentage and stats
5. **History**: View your progress over time

## Database Schema

### Tasks Table
- `id`: INTEGER PRIMARY KEY
- `time`: TEXT (e.g., "07:00")
- `title`: TEXT
- `description`: TEXT

### History Table
- `id`: INTEGER PRIMARY KEY
- `task_id`: INTEGER (foreign key)
- `date`: TEXT (yyyy-MM-dd)
- `completed`: INTEGER (0 or 1)

## Customization

- **Colors**: Edit `res/values/colors.xml`
- **Strings**: Edit `res/values/strings.xml`
- **Theme**: Edit `res/values/themes.xml`

## License

This is a simple project for personal use. Feel free to modify and use as needed.
