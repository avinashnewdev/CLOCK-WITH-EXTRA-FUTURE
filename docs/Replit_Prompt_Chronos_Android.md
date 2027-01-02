# Replit Prompt: Chronos (Native Android, Clock + Fitness)

Paste the text below into Replit (choose "Mobile app" / Android). Attach `chronos_clock_v14.html` as the design reference.

---

Build a native Android app called "Chronos" (Smart Clock + Fitness) that matches the attached design reference EXACTLY. Do not redesign anything. Implement every feature below with real working logic.

## Design (must match the reference)
- Background #ECEBE7, ink #151515, muted text #8A8880, accent #F2601F (user can change accent).
- Cards: 24px radius, soft layered shadows. Buttons: 52px tall, 18px radius, pill style.
- Toggles 54x32, orange when on. Checkboxes: 26px rounded square, orange when checked.
- Sliders: rounded track, orange progress, white 24px thumb.
- Bottom sheets slide up from the bottom with a grab handle and scrim.
- Floating glass bottom tab bar with 6 tabs: Clock, Calendar, Health, Habits, Widgets, Settings. Line icons, no emoji.
- Segmented controls: grey pill, white selected segment.
- Font: Manrope. Light, dark and system theme.
- Colour picker: custom editor only (preview circle, HEX, Red/Green/Blue sliders). Never the system picker.
- Dropdowns: custom popups that stay inside the screen above the tab bar.
- Language: Hinglish (default) and English, switching live.

## Navigation
- Clock tab: sub-tabs Clock, Alarm, Timer, Stopwatch, World. Weather and Voice cards are on the Clock screen. Focus (Pomodoro) card is on the Timer screen.
- Health tab: sub-tabs Steps, Fitness, Breathing, Sleep, Reminders.
- Settings tab: Appearance (language, theme, accent, clock font and size), Preferences (full settings sheet), Data (Reset to default settings and Clear app data, both erase everything and return to first-launch setup).

## Clock
- Digital clock: 12/24 hour, show/hide seconds, date with device time zone.
- Analog clock: 3 face styles.
- Full-screen clock (tap to exit, keep screen on).
- Night mode dims the screen.

## Alarm
- Multiple alarms, each with its own tune.
- Fields: time, label, repeat (daily, custom weekdays, specific date), tone (Chime, Beep, Pulse, Rising, or the user's own audio file), preview, volume, gradual fade-in (0/15/30/60 s), vibration on/off with pattern (Short, Long, Pulse, Heartbeat), snooze (5/10/15 min), auto-stop (5/10/15 min, recorded as Missed), smart wake-up window, dismiss challenge (none, math question, shake 15 times, walk 20 steps).
- Each card: switch, Edit, Delete, Skip next.
- Alarm history: Dismissed, Snoozed, Skipped, Missed, with Clear.
- Scheduled with AlarmManager (setAlarmClock). Survives app kill, reboot (BOOT_COMPLETED) and time zone change.
- Ringing screen: Label, time, Snooze, Dismiss, emergency message if set.
- Silent-mode warning card.

## Timer
- Custom hours 0-24, minutes 0-59, seconds 0-59. Minimum 1 second, maximum 24 hours, with validation.
- Multiple timers. Each timer: tune (default, Chime, Beep, Pulse, Rising, or own file), preview, vibration, sound duration (10 s, 30 s, 1 min, until stopped), repeat (none, 1 or 3 more, continuous), +1 minute, reset, start/pause/resume, delete.
- Presets 1, 5, 10, 25 min and a custom preset saver.
- Background countdown with end timestamp, foreground service and notification controls.
- Defaults (tune, vibration, volume, duration) are set in Settings.

## Focus
- Pomodoro: 25 or 50 min work, 5 min break, notification at each phase change.

## Stopwatch
- Start, pause, resume, lap, stop and save, reset.
- Lap comparison: Best and Worst highlighted, average lap shown.
- Saved results list with Clear. Share last result.
- Uses monotonic elapsed time, correct in background.

## World clock
- Search city by name, add multiple cities (IANA time zones), day/night indicator, difference from device time, remove city. DST handled automatically.

## Weather
- Temperature, condition and wind for a chosen city using Open-Meteo (no API key).

## Voice
- Speech recognition commands: "timer 5 minute", "alarm 7 am", "stopwatch start".

## Steps (Health > Steps)
- Step counter ON/OFF. First time ON starts at 0.
- Uses TYPE_STEP_COUNTER (cumulative hardware counter). Daily steps = counter now minus counter at start of today. Handles reboot reset without double counting.
- Automatic daily reset at midnight; past days archived to history.
- "Reset today's steps" affects only today. "Reset history" (with confirmation) clears history and sessions.
- Tracking OFF stops new records; ON resumes. Data survives restart.
- Watch and phone steps merged per minute with max(watch, phone). Falls back to phone when watch is not worn.
- Progress ring, distance (steps x height x 0.415 / 100 m), speed, calories (MET x weight x hours), walking and running detection from cadence, walking/running minutes.
- Daily goal (default 8000) with notification and vibration on completion.
- Weekly and monthly bar charts with averages and goal days. Activity history list.
- Inactivity reminder after 60 min without steps. Battery saver lowers sampling.
- Walking session: start, pause, resume, finish, summary (steps, km, duration, speed, kcal). Optional GPS route (fused location, points with accuracy under 30 m).

## Fitness (Health > Fitness)
- Body profile: age, weight, height, BMI category, step length estimate.
- Workout: Walking, Running, Cycling, Custom name. Start/stop, duration and kcal logged. Workout history.
- Weekly calories combining workouts and steps.

## Breathing (Health > Breathing)
- Animated circle: 4 s inhale, hold, exhale. Choose 1, 3 or 5 minutes.

## Sleep (Health > Sleep)
- Bedtime and wake-up times. Wind-down one hour before bed.
- "Went to sleep" / "Woke up" buttons log duration. Sleep history.
- Create daily wake-up alarm. Sleep reminder 15/30/60 min before bed.
- Sleep sounds: white noise, brown noise, rain, with auto-stop (15/30/60 min or stays on).
- Night mode toggle.

## Reminders (Health > Reminders)
- Custom daily reminders (time and text) with delete.
- Hydration reminder every 30, 60 or 90 min.
- Local notification with vibration.

## Calendar
- Month grid with prev/next, Today button, day/week/month list views, search, day dots.
- Events: title, date, all-day, start and end, repeat (once, daily, weekly, monthly, yearly), reminder (now, 5, 15, 60 min, 1 day before) as local notification, category (Personal, Work, Health, Study, Payment, Birthday, Anniversary, Meeting), colour, important tag, description.
- Add, edit, delete (with in-app confirmation). Upcoming events list.

## Habits
- Today's progress percent and bar.
- Habit cards: check button for today, streak, longest streak, 30-day completion %, Edit, Archive/Restore.
- Delete lives inside the Edit sheet, with an in-app confirmation card (no browser popup).
- Category filter chips and Active/Archive segmented control.
- Fields: name, category, priority (High/Medium/Low), frequency (daily/weekly/monthly), reminder time, colour. Reminder notification if not done.
- Calendar-month grid above the list: one read-only box per day of the displayed month (28, 29, 30 or 31 boxes), 7 columns. A box auto-ticks on a day when ALL active habits (that existed that day) were completed. Boxes cannot be edited by hand. Previous months viewable with arrows; future months disabled. Summary "X / N days done".

## Widgets
- Designer with widget instances, each with its own settings:
  - Type: digital clock, analog clock, date, clock + date, clock + weather, next alarm, timer countdown, stopwatch, step counter, steps + km + calories, battery, world clock.
  - Size: Small 150x150, Medium 320x150, Large 320x220.
  - Design, background colour and transparency, text colour, border colour and width, radius, font, font size and weight, shadow, show date, seconds, 24-hour, weather, steps, stack or row layout, tap action, refresh rate, custom background image (max 400 KB).
- Add, duplicate, delete.
- In the Android app these must also be real home-screen widgets (Jetpack Glance or RemoteViews) using the same settings.

## Settings
- Language, theme, accent colour, clock font and size.
- Preferences: time format, seconds, weight, height, daily goal, emergency message, timer tune defaults, battery saver, separate permissions (motion, GPS, weather, voice), backup export (JSON).
- Data: Reset to default settings and Clear app data (both erase all history and return to first launch).

## First launch
- Welcome sheet: start step tracking (off by default), allow notifications, default widget style (light/dark).
- Next launches restore all settings, alarms, timers (remaining time continues correctly), steps, habits, events, workouts, sleep and widgets.

## UI rules
- No emoji. Vector line icons with rounded caps.
- Every confirmation (delete, reset, clear) uses an in-app card with Cancel and an action button.
- Popups and dropdowns never leave the screen.
- Text switches between Hinglish and English instantly.

## Permissions
- Request each one in context with a short reason: notifications, exact alarms (with rationale), foreground service for timers, activity recognition for steps, location only when a GPS route starts, microphone for voice, internet for weather.

## Tech
- Preferred: Kotlin + Jetpack Compose, AlarmManager, foreground service for timers and steps, WorkManager for reminders, Room database (alarms, timers, step buckets per minute, daily history, sessions, habits, events, workouts, sleep, reminders, widgets, settings), DataStore for preferences, Android step counter sensor.
- If only React Native / Expo is available: use Expo with native modules for alarms, step counter and foreground services, keeping the exact same screens and behaviour.
- Include a README listing every screen and feature with the file where it is implemented, and a list of things that can differ on some devices (for example OEM battery restrictions).
