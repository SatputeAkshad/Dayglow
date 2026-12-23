# Dayglow

One calm view of your day. Design: Horizon (your day as a sky, with water below the horizon). Native Android (Kotlin, Jetpack Compose, Material 3, Room). Offline-first: all data stays on the device.

## Views

![Dayglow views: Today, Tasks, Upcoming, Review and the add/edit sheet](docs/screens.png)

*This image shows the previous design. Design preview rendered from `docs/screens.html` with sample data. It is a mockup of the app's layout and colors, not a device screenshot.*

## Screens
- **Today**: sun arc for the time of day, water level with +250 ml and undo, quick-add field, tasks due, tasks done today
- **Water reminders**: every 2 hours from 9:00 to 21:00 until the goal (tap the amount to change it)
- **Tasks**: every task, filtered by Open / Done / All
- **Upcoming**: overdue tasks, then open tasks grouped by due day
- **Review**: completed vs still-open for today, move leftovers to tomorrow, save a daily reflection
- Task editor (bottom sheet): title, notes, due date (Today / Tomorrow / pick / none), priority

## Build
Requires JDK 17 and the Android SDK (platform 36). `local.properties` points at the SDK.

```powershell
.\gradlew.bat assembleDebug
```

APK: `app\build\outputs\apk\debug\app-debug.apk`

Install on a phone with USB debugging on:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Layout
```
app/src/main/java/com/daytoday/dayglow/
  MainActivity.kt
  data/Data.kt            Room entities, DAO, database
  data/Water.kt           water intake and goal
  reminder/Reminders.kt   water reminder notifications
  ui/DayglowViewModel.kt  state + actions
  ui/DayglowApp.kt        scaffold, bottom nav
  ui/Screens.kt           Today, Tasks, Upcoming, Review
  ui/Horizon.kt           sun arc and water level
  ui/TaskEditor.kt        add/edit bottom sheet
  ui/Components.kt, Format.kt, Theme.kt
```

## Not in v1 (per blueprint)
Task reminder notifications, home-screen widget, calendar integration, deep links to other apps, weekly review.
