# ClassCue — Presentation & Defense Guide (3E Group 1)

Read this once as a group. Each member should know **their own section well**, and know the
**"Everyone must know"** part.

---

## 1. Everyone must know (30-second version)

- **App:** ClassCue, a class schedule reminder. "Never miss a class."
- **Problem it solves:** students forget class times and rooms, and loud phone alarms disturb classes (our Case 11).
- **Built with:** Android Studio, **Kotlin**, **Jetpack Compose** (UI), **Room** (database), **AlarmManager** + notifications (reminders). Designed first in **Figma**.
- **How data is saved:** in a **Room database** (a SQLite file inside the phone). That's why classes are still there after closing the app.
- **How reminders work:** when you save a class, the app sets an **alarm** with Android's AlarmManager for X minutes before class. When it rings, the app shows a **notification** and sets next week's alarm.
- **Case 11 solution:** reminders are **notifications, not alarm sounds**, so they follow the phone's silent / Do Not Disturb. Plus **Class Mode** (Sound / Vibrate only / Silent; Vibrate is the default) and a **Snooze 5 min** button.

---

## 2. Live demo script (about 7 minutes)

**Before you present (10 minutes before):**
1. Open the emulator and the app. Delete leftover test classes.
2. Add 3–4 realistic classes for today and tomorrow so Home and Schedule look full.
3. Have the Figma frames open on a laptop or second phone for the side-by-side comparison.
4. Keep the backup screen recording ready.

| # | Who | What to do | What to say (Figma comparison) |
|---|-----|-----------|-------------------------------|
| 0 | **Member 1 (PM)** | Introduce the group and the app. Open ClassCue → **Home**. | "Home matches our Figma: greeting, countdown ring for the current class, Up Next card, Today/Tomorrow timeline." |
| 1 | **You (UI/UX & Frontend)** | Tap **+ Add** and fill in a complete class. **Set it to start 2–3 minutes from now, with Remind me → Custom → 1 minute.** Save. | "Same form as Figma, but we **split Subject Name into Course Code + Subject Name** because the guidelines require both. Room and Professor are optional because our university has no fixed rooms." Point out the message "Saved! Next reminder: today …". |
| 2 | **You** | Go to the **Schedule** tab and show the class in the list. Show the week strip, a break between classes, and Search. | "Arranged by day and time, with the break labels from our design." |
| 3 | **Backend/Data** | Open the class → **Edit Class** → change the end time → Save. | "Edit uses the same screen as Add, pre-filled from the database." |
| 4 | **Backend/Data** | Open another class → **Delete** → show the confirmation → confirm. | "Same dialog as our Figma frame. Deleting also cancels its reminders." |
| 5 | **Member 3 (Reminder/Testing)** | Wait for the **notification** from step 1. Pull down the shade and show **Snooze 5 min**. Tap it to open Class Details. | "This is our Case 11 solution: Class Mode in Settings, set to Vibrate only by default, plus Snooze." Open the **bell tab** to show Class Mode. |
| 6 | **Member 3** | **Close the app completely** (Recents → swipe it away), reopen it, and show the classes are still there. | "Saved in a Room database on the phone." |
| 7 | **Member 3** | Add Class → tap **Save** with empty fields (red errors). Then add a class that overlaps another → "Schedule overlap… Save anyway?" | "Input checking: required fields, end after start, and an overlap warning." |

Tip: step 5 needs a few minutes of waiting. Do steps 2–4 while waiting for the reminder.

---

## 3. What changed from Figma, and why (say this during the walkthrough)

| Figma | App | Why |
|-------|-----|-----|
| Sign in / Sign up screens | **Removed**. Splash → Welcome → Allow reminders → Home | ClassCue stores data on the phone; there is no server, so accounts aren't needed. Simpler and faster to use. |
| One "Subject Name" field | **Course Code** + **Subject Name** | The guidelines require both. The code also appears big on Home (e.g. IT102). |
| Venue in "Optional" | Kept optional (called Venue / Room) | Our university has no permanent rooms; students look for vacant ones. |
| Notification Style: Sound / Vibration switches | **Class Mode**: Sound / Vibrate only / Silent | Case 11: a reminder must never ring loudly during a quiz. |
| No snooze | **Snooze 5 min** button on the notification | Also from our Case 11 answer. |
| Overlap Error frame (no error drawn yet) | "Schedule overlap… Save anyway?" dialog in the same style as the Delete dialog | Guidelines say to *warn* on overlap, so the user decides. |
| Clock time picker (not designed) | Material 3 time picker in our colors | Consistent with the rest of the UI. |

---

## 4. Per-role defense notes

### Member 1 — Project Manager / Requirements Lead
- Knows the **8 required features** and where each is in the app (Section 5 below).
- Explains the **project flow:** Idea → Problem → Requirements → **Figma design** → **Android Studio development** → Testing → Presentation.
- Explains **why login was removed** and **why rooms are optional** (Section 3).

### You — UI/UX & Frontend Developer
- **Jetpack Compose:** UI is written in Kotlin functions marked `@Composable` instead of XML. It's *declarative*: the screen redraws itself when the data (state) changes.
- **Figma → Compose:** a Figma frame = a screen composable (e.g. `HomeScreen`). Auto Layout = `Column` / `Row`. Components = reusable composables (e.g. `BottomNav`, `ConfirmDialog`, `TypePill`). Colors and font = `ui/theme/Theme.kt` (same hex colors and **Ancizar Sans** font as Figma).
- **Navigation:** `ui/Navigation.kt` has a `NavHost` with routes ("home", "schedule", "add", "details/{id}"…). Our Figma prototype arrows became `nav.navigate(...)`.
- **Design rules used:** 48dp+ touch targets, consistent colors per subject, bottom navigation for the 3 main screens, feedback messages (toasts) after save/delete.

### Backend / Data & Logic Developer
- **Room database** (`data/`):
  - `SubjectEntity` = a class (code, name, notes, reminder minutes).
  - `ScheduleEntity` = one meeting block (days, start, end, room, professor, lecture/lab). One subject has **many** schedules (one-to-many, with a foreign key).
  - `ClassDao` = the SQL queries (insert, update, delete, select).
  - `AppDatabase` = the database itself (one shared instance).
- **Why Room instead of SharedPreferences:** our data is a list of related records, which needs a real database. SharedPreferences only stores simple settings (we *do* use it for the Reminder Settings).
- **ViewModel** (`ui/AppViewModel.kt`) sits between the screens and the database. It keeps data when the screen rotates and runs the input checks.
- **Overlap check:** two classes overlap if they share a day and `startA < endB` and `startB < endA`.
- **Days are stored as a bit mask:** Monday = 1, Tuesday = 2, Wednesday = 4 … so one number stores many days.

### Member 3 — Reminder, Testing & Integration Lead
- **AlarmManager** (`reminder/ReminderScheduler.kt`) sets an exact alarm for each class meeting, X minutes before it starts.
- When the alarm rings, `ReminderReceiver` shows the **notification** and schedules **next week's** alarm.
- **After a phone restart**, Android deletes all alarms. `BootReceiver` listens for "boot completed" and sets them again.
- **Permissions:** `POST_NOTIFICATIONS` (Android 13+ asks the user), `USE_EXACT_ALARM` (on-time reminders), `RECEIVE_BOOT_COMPLETED`.
- **Class Mode:** we made 3 **notification channels** (Sound, Vibrate only, Silent); the setting decides which channel is used.
- **Tests and bugs fixed:** see Section 6.

---

## 5. Required features → where they are

| # | Requirement | In ClassCue |
|---|-------------|-------------|
| 1 | Add a class | **+ Add** (Home or Schedule) → Add Class form |
| 2 | View schedules by day & time | **Schedule** tab (week strip), Home timeline |
| 3 | Edit | Class Details → **Edit Class** |
| 4 | Delete with confirmation | Class Details → **Delete** → "Delete this class?" |
| 5 | Reminder | Notification X minutes before class, with Snooze |
| 6 | Saved data | Room database; survives closing the app; alarms restored after restart |
| 7 | Input checking | Red errors for empty fields; end > start; overlap warning |
| 8 | Clean UI matching Figma | Same colors, font, frog mascot, layouts |

---

## 6. Test table (for the project document)

These tests were run on the Android emulator (API 37) on Nov 27, 2026.

| # | Test | Steps | Expected | Result |
|---|------|-------|----------|--------|
| 1 | Empty fields | Add Class → Save with nothing filled | Red errors under code, name, days, time; not saved | Pass |
| 2 | Add a class | Fill code, name, Friday 9:45–10:45 PM, room → Save | Class appears on Home and Schedule; "Saved! Next reminder…" message | Pass |
| 3 | Reminder | Remind me = Custom 3 min | Notification at 9:42 PM with class, time, room, and Snooze | Pass |
| 4 | Tap notification | Tap the reminder | Opens that class's Class Details | Pass |
| 5 | Edit | Class Details → Edit | Form is pre-filled; changes are saved | Pass |
| 6 | Overlap | Add a 2nd schedule on Friday 10–11 PM | "Schedule overlap… Save anyway?" warning | Pass |
| 7 | Saved after closing | Force-close the app → reopen | Class is still listed | Pass |
| 8 | Delete | Delete → confirm | Class removed and its alarm cancelled | Pass |
| 9 | Search | Search "mobile" | Finds IT102 from all days | Pass |

**Problems found and fixed:**
1. The newest Compose library needed Android SDK 37.1. We used a slightly older Compose version that works with our installed SDK 37.0.
2. The default Android time picker was teal and didn't match our design. We replaced it with a Material 3 picker in our colors.
3. "Save anyway" wrapped onto two lines in the overlap dialog. We fixed the button padding.
4. Up Next said "Fri" on a Friday for next week's class. It now says "Next Fri".
5. Olive class cards had dark text, unlike Figma. We changed it to white text to match.

---

## 7. Likely panel questions (with short answers)

1. **Why Kotlin and Jetpack Compose?** Google's recommended modern way to build Android UI. Less code than XML, and the UI updates itself when the data changes.
2. **Where is the data stored? What if I close the app?** In a Room (SQLite) database inside the phone, so it stays.
3. **Room vs SharedPreferences?** Room is for structured lists of records (our classes). SharedPreferences is for small key-value settings (we use it for Reminder Settings).
4. **How does the reminder work when the app is closed?** AlarmManager is part of Android, not our app. It wakes our `ReminderReceiver` at the right time even when the app is closed.
5. **What happens if the phone restarts?** `BootReceiver` re-schedules all reminders after boot.
6. **How do you detect overlapping classes?** Same day and the time ranges intersect (`startA < endB && startB < endA`). We warn, and the user can still save, because some schedules really overlap.
7. **What is a ViewModel?** It holds the screen's data, survives screen rotation, and keeps the database code out of the UI.
8. **What is a notification channel?** A category of notifications (Android 8+) with its own sound and vibration. We have three, one for each Class Mode.
9. **What did you change from Figma and why?** See Section 3.
10. **What is your Case 11 solution?** Quiet notifications instead of alarms, Class Mode (Vibrate only by default), and Snooze.
11. **Why is the room optional?** Our university doesn't assign fixed rooms; students find vacant ones.
12. **What was the hardest bug?** Library and SDK version mismatch, and making reminders ring at the exact minute (exact-alarm permission).
13. **What is the Activity lifecycle?** onCreate → onStart → onResume; leaving: onPause → onStop → onDestroy. Our app has one Activity, and Compose screens live inside it.
14. **Why a bit mask for days?** One number can store any combination of days (e.g. Mon+Wed+Fri = 1+4+16 = 21).
15. **How would you add login and sync in the future?** Add a cloud backend (e.g. Firebase Auth + Firestore) and sync the Room data.
