# ClassCue — Never miss a class.

Class Schedule Reminder app · IT102 Mobile Application Development · BSIT 3E · Group 1

## Features
- Add, view, edit, and delete classes (with a delete confirmation)
- One class can meet several times a week ("Schedule 1, Schedule 2 …"), each with its own days, time, room, professor, and Lecture/Laboratory type
- Weekly reminders before each class (5 / 10 / 15 min or custom 1–120 min)
- **Class Mode** (Sound / Vibrate only / Silent) and **Snooze 5 min** on the notification — our Case 11 "The Class Alarm" solution
- Input checking: required fields, end time after start time, and an overlap warning
- Saved in a Room (SQLite) database: classes stay after closing the app; reminders come back after a phone restart
- Home dashboard with a countdown ring, Up Next card, and Today/Tomorrow timeline; weekly Schedule with breaks; Search across all days

## Tools
Android Studio · Kotlin · Jetpack Compose (Material 3) · Room · Navigation Compose · AlarmManager · Figma (design)

## How to run
1. Open Android Studio → **File → Open** → choose this `ClassCue` folder → wait for Gradle sync.
2. Pick an emulator (or a phone with USB debugging) at the top → press **Run ▶**.

## Project structure
```
app/src/main/java/com/group1/classcue/
  MainActivity.kt        the only Activity; hosts all screens
  data/                  Room database (Entities, ClassDao, AppDatabase), settings, time helpers
  reminder/              AlarmManager scheduling, notifications, Snooze, restart handling
  ui/                    ViewModel, navigation, shared components, theme
  ui/screens/            Splash/Welcome/Permission, Home, Schedule, Search, Add/Edit, Details, Settings
```
