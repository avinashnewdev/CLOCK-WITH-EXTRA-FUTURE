# Smart Clock + Fitness: Functional Requirements Document (FRD)

**Version:** 0.1 (draft)
**Platform:** Android first (Kotlin + Jetpack Compose). Wear OS and iOS are later phases.
**Identity:** "No Smartwatch? Your phone can track your daily activity."
**Scope note:** Phone sensors cover steps, movement, and GPS. Heart rate, SpO₂, ECG, and skin temperature need a compatible wearable. The app must never show fake health data.

---

## 1. Goals and non-goals

**Goals**
1. A reliable clock suite: alarm, timer, stopwatch, world clock, bedtime.
2. Step and activity tracking that works with or without a smartwatch.
3. No double counting when watch and phone both sense the same walk.
4. Clear "unavailable" states when a sensor or permission is missing.

**Non-goals (v1)**
- Medical-grade health measurements.
- Custom audio processing or sleep staging from phone microphone.
- iOS and Wear OS apps (planned after Phase 6).

---

## 2. Phases

| Phase | Scope | Priority |
|---|---|---|
| 1 | Clock (digital/analog), Alarm engine, tones, snooze, stop, reboot-safe scheduling | Essential |
| 2 | Timer, Stopwatch, World Clock | Essential |
| 3 | Phone step counter, walking/running detection, distance, walk session | Core differentiator |
| 4 | Calories, GPS route, activity history, daily/weekly/monthly goals | Advanced |
| 5 | Bedtime and sleep, reminders, wind-down, weather | Advanced |
| 6 | Wear OS / Bluetooth watch integration, Health Connect merge | Advanced |
| 7 | Voice commands, smart wake-up, automations | Optional |

Phase 1 is complete only when alarms fire correctly after app close, device reboot, and time-zone change.

---

## 3. Functional requirements

Each requirement has an ID, a description, and acceptance criteria (AC).

### 3.1 Clock (FR-CLK)

- **FR-CLK-1** Digital clock, live updated every second.
  AC: Time stays within 1 s of system time after 24 h of running.
- **FR-CLK-2** Analog clock face, at least 3 styles.
  AC: Hour, minute, and second hands match digital time.
- **FR-CLK-3** 12-hour and 24-hour format toggle.
- **FR-CLK-4** Show date, day, month, year.
- **FR-CLK-5** Seconds display ON/OFF.
- **FR-CLK-6** Home screen widget (digital and analog).
- **FR-CLK-7** Full-screen clock mode, screen stays on while active.

### 3.2 Alarm (FR-ALM)

**Create/edit fields:** time (hour, minute, AM/PM as per locale), label, repeat mode (once, daily, Mon–Sun custom), specific date, tone, custom audio file, volume, gradual volume increase, vibration, snooze duration, auto-stop duration, skip next, enabled flag.

- **FR-ALM-1** Multiple alarms.
  AC: At least 50 alarms stored without UI lag.
- **FR-ALM-2** One-time alarm: disables itself after it rings or is missed.
- **FR-ALM-3** Daily and custom weekday repeat.
- **FR-ALM-4** Specific-date alarm: fires only on that date.
- **FR-ALM-5** Enable/disable switch.
  - ON → schedule exact alarm.
  - OFF → cancel pending event for that alarm.
- **FR-ALM-6** Skip next occurrence without disabling the alarm.
  AC: After the skipped ring, the next occurrence is scheduled normally.
- **FR-ALM-7** Snooze: stop current ringing, schedule a new ring after the selected duration (5, 10, 15 min).
- **FR-ALM-8** Stop/Dismiss: stop sound and vibration immediately.
- **FR-ALM-9** Vibration pattern ON/OFF per alarm.
- **FR-ALM-10** Gradual volume: ramp from low to set volume over a configurable time (0, 15, 30, 60 s).
- **FR-ALM-11** Auto-stop after X minutes if not dismissed. Record as "Missed" in history.
- **FR-ALM-12** Tones: built-in sounds, device ringtones, user audio files (MP3, WAV, OGG via SAF picker), preview button, separate tone for timers.
- **FR-ALM-13** Silent mode / DND warning shown when the alarm may not be audible.
- **FR-ALM-14** Alarm challenge (optional): math puzzle, phone shake, or step count before dismiss.

**Alarm state machine**

```
SCHEDULED ──fire──▶ RINGING ──snooze──▶ SNOOZED ──time──▶ RINGING
    ▲                  │
    │                  ├──stop/dismiss──▶ STOPPED (history: Dismissed)
    │                  └──auto-stop────▶ MISSED   (history: Missed)
    └──next occurrence (repeat) / skip flag / disable→CANCELLED
```

**Ringing behaviour:** sound, vibration, and a full-screen notification with Snooze and Stop actions. Ringing must survive app being killed (foreground service or AlarmManager trigger that starts the service).

**Reliability rules**
- Use `AlarmManager.setAlarmClock()` for user-visible alarms, which is exempt from the Android 14 exact-alarm restriction for newly installed apps. Verify this against current Android docs before implementation.
- On `BOOT_COMPLETED` and `TIME_SET`/`TIMEZONE_CHANGED`, reschedule all enabled alarms from the database.
- Show a permission rationale if exact-alarm or notification permission is denied. Do not fail silently.

### 3.3 Timer (FR-TMR)

- **FR-TMR-1** Multiple timers running at once.
- **FR-TMR-2** Custom duration (hh:mm:ss input).
- **FR-TMR-3** Presets (1, 5, 10, 25 min by default). User can save and delete presets.
- **FR-TMR-4** Pause, resume, stop, reset (reset returns to original duration).
- **FR-TMR-5** Repeat timer: restart automatically N times or indefinitely.
- **FR-TMR-6** Completion: timer sound (separate from alarm tone), vibration, notification.
- **FR-TMR-7** Background countdown: keeps running with screen off. Uses elapsed-realtime deadline, not per-second increments.

### 3.4 Stopwatch (FR-SW)

- **FR-SW-1** Start, pause, resume, stop, reset.
- **FR-SW-2** Lap recording with split and cumulative time.
- **FR-SW-3** Lap comparison: highlight best (fastest split) and worst lap.
- **FR-SW-4** Save result to history with date and total time.
- **FR-SW-5** Share results as text (Android share sheet).
- **FR-SW-6** Elapsed time uses `SystemClock.elapsedRealtime()` (monotonic). Never add 1 s per tick. Correct after background or screen-off.

### 3.5 World Clock (FR-WC)

- **FR-WC-1** Add and remove cities/time zones.
- **FR-WC-2** Searchable city list from IANA time zone database.
- **FR-WC-3** Show local time and difference from device time (e.g., "+5.5 h").
- **FR-WC-4** Day/night indicator per city.
- **FR-WC-5** Correct DST handling using `java.time` (ZoneId rules), not fixed offsets.

### 3.6 Bedtime and sleep (FR-SLP) — Phase 5

- **FR-SLP-1** Bedtime schedule with wake-up alarm linked to Alarm module.
- **FR-SLP-2** Sleep reminder before bedtime (configurable lead time).
- **FR-SLP-3** Wake-up history list.
- **FR-SLP-4** Sleep duration from bedtime to wake-up. Watch sleep data (Phase 6) overrides phone estimate when present.
- **FR-SLP-5** Night mode: dimmed UI, red-tint option.
- **FR-SLP-6** Sleep sounds (rain, white noise) with sleep timer auto-stop. Audio is bundled or user-provided. Licensing must be checked before shipping.

### 3.7 Activity and step tracking (FR-ACT) — Phase 3 core

**Tracking modes**

- **Mode A: Watch mode.** Used when a watch is connected, worn, and permission is granted. Watch supplies steps and activity.
- **Mode B: Phone mode.** Used when watch is unavailable, unworn, or disconnected. Phone sensors supply steps and activity.
- **Auto selection:** Watch worn and data permitted → Mode A. Otherwise → Mode B. Mode changes are shown on the Activity screen and logged.

**Sensors and APIs**

| Need | Source | Fallback |
|---|---|---|
| Total steps | `TYPE_STEP_COUNTER` (hardware, low power) | Accelerometer step detection |
| Individual steps | `TYPE_STEP_DETECTOR` | Accelerometer peaks |
| Walk/run activity | Activity Recognition API (needs `ACTIVITY_RECOGNITION`) | Cadence from step rate |
| Distance | Steps × estimated stride length | GPS when route tracking is on |
| Outdoor route | Fused Location Provider | None (feature hidden) |
| Orientation/movement | Gyroscope, accelerometer | — |

Stride length defaults to height-based estimate (about 0.415 × height for walking). User can calibrate.

- **FR-ACT-1** Step counter: daily total from `TYPE_STEP_COUNTER`. Counter resets on reboot; app stores offset to keep daily totals correct.
- **FR-ACT-2** Step detector used for live step events during walk sessions.
- **FR-ACT-3** Walking and running detection using Activity Recognition, with cadence as backup.
- **FR-ACT-4** Distance = steps × stride length. Show "estimated" label.
- **FR-ACT-5** Speed = distance ÷ active time. Shown only during an active session.
- **FR-ACT-6** Walking and running durations stored separately.
- **FR-ACT-7** Calories = MET × weight (kg) × hours. Weight is user input. Label as estimate.
- **FR-ACT-8** Daily step goal with progress ring. Goal reached → one-time notification and vibration.
- **FR-ACT-9** Weekly and monthly reports: daily bars and average, computed from stored daily records.
- **FR-ACT-10** Activity history: scrollable list of past days and sessions.
- **FR-ACT-11** Inactivity reminder: configurable window (default 60 min). Only during waking hours and only if Activity tracking is on. Respect DND.
- **FR-ACT-12** Walking session: Start, Pause, Resume, Finish. Summary shows steps, distance, duration, speed, calories.
- **FR-ACT-13** GPS tracking (optional, outdoor): route polyline, distance from location points, with permission and battery notice.
- **FR-ACT-14** Pedometer dashboard: today's steps, goal, distance, calories, active minutes.

**Sensor availability rules**
- If `TYPE_STEP_COUNTER` is missing, use accelerometer fallback and show "Accuracy may vary" label.
- If no motion sensor at all, show "Not available on this device". No fake numbers.
- Phone on a table produces no steps. The app should show a hint to carry the phone on the body.

### 3.8 Watch and sensor integration (FR-WCH) — Phase 6

- **FR-WCH-1** Wear detection: watch reports worn/unworn state. Used to pick tracking source.
- **FR-WCH-2** Connection status shown on Activity screen (connected, disconnected, unworn, no permission).
- **FR-WCH-3** Watch vibration plus phone notification for alarms, timers, and step milestones.
- **FR-WCH-4** Watch alarm sync: alarm list pushed to watch, with one-way source of truth on phone.
- **FR-WCH-5** Health Connect: read steps, heart rate, sleep, and SpO₂ only with explicit per-type permission. Show data source name.
- **FR-WCH-6** Heart rate, resting HR, SpO₂, skin temperature: shown only when watch provides them. Otherwise hidden, not estimated.
- **FR-WCH-7** Workout detection and history from watch.
- **FR-WCH-8** Battery status of watch, when reported.
- **FR-WCH-9** Notifications from phone to watch (opt-in per app).

**Merge and deduplication (critical)**

Watch and phone can both count the same walk. Rules:

1. Bucket all step data by minute (`yyyy-MM-dd HH:mm`), per source.
2. For each minute, merged steps = max(watchSteps, phoneSteps). Never sum overlapping buckets.
3. When watch reconnects, backfill its buckets. Merge uses the same max rule, so no double count.
4. If a source has no data for a minute, the other source's value is used.
5. Watch steps replace phone steps in the day total only where watch data exists and watch was worn.
6. Store raw per-source buckets and the merged result, so merge logic can be re-run after a bug fix.

Example:
- 10:00 phone = 60, watch = 58 → merged = 60
- 10:01 phone = 0, watch = 45 (user put phone down) → merged = 45

**Low-power sensing (FR-PWR)**
- Use `SensorManager` with batching (`maxReportLatencyUs`) for step counter where supported.
- Background tracking uses `WorkManager` for periodic sync and a foreground service only during active walk sessions.
- Battery saver setting lowers sampling and sync frequency.

### 3.9 Smart extras (FR-EXT) — Phases 4 to 7

| ID | Feature | Phase |
|---|---|---|
| FR-EXT-1 | Smart wake-up: ring at the earliest light sleep window inside a user-set window (needs watch or motion data; otherwise rings at window end) | 7 |
| FR-EXT-2 | Weather for selected city (needs API key and network permission) | 5 |
| FR-EXT-3 | Calendar events display (needs calendar permission) | 5 |
| FR-EXT-4 | Custom reminders (medicine, water, study, exercise) | 5 |
| FR-EXT-5 | Hydration reminder at user interval | 5 |
| FR-EXT-6 | Focus / Pomodoro timer with work and break cycles | 5 |
| FR-EXT-7 | Break reminder after long sessions | 5 |
| FR-EXT-8 | Guided breathing exercise | 5 |
| FR-EXT-9 | Voice commands (speech recognition, on-device where possible) | 7 |
| FR-EXT-10 | Emergency alarm: user-set sound and contact, with confirmation before any call | 7 |
| FR-EXT-11 | Local backup and export (JSON file, user-chosen location) | 4 |
| FR-EXT-12 | Privacy controls: each sensor and data type toggled separately | 1 (settings), extended later |

---

## 4. Permissions

| Permission | Used for | When asked |
|---|---|---|
| POST_NOTIFICATIONS | Alarms, timers, reminders | First alarm or timer |
| SCHEDULE_EXACT_ALARM / USE_EXACT_ALARM | Exact timing if needed | When enabling alarms, with rationale |
| RECEIVE_BOOT_COMPLETED | Reschedule after reboot | Install time (normal permission) |
| FOREGROUND_SERVICE (+ type) | Ringing, walk session | Runtime when used |
| ACTIVITY_RECOGNITION | Steps, walking/running | When user enables Activity |
| BODY_SENSORS / Health Connect read | Watch health data | When user connects watch |
| ACCESS_FINE_LOCATION / BACKGROUND | GPS route | Only when user starts GPS route |
| READ_CALENDAR | Calendar events | When user enables the feature |
| INTERNET | Weather, sync | Only when feature is used |

Rules: request each permission in context, explain why, and keep the app usable if denied. Store decisions and show a settings link to re-enable.

---

## 5. Data model (Room)

- **Alarm:** id, hour, minute, label, repeatMode, daysMask, specificDate, enabled, skipNextDate, toneUri, volumeCurve, fadeSec, vibrate, snoozeMin, autoStopMin, createdAt, updatedAt
- **AlarmEvent (history):** id, alarmId, scheduledAt, status (DISMISSED, SNOOZED, MISSED), resolvedAt
- **TimerConfig / TimerRun:** id, label, durationMs, remainingMs, state, deadlineElapsedRealtime, repeatCount
- **Preset:** id, durationMs, label
- **StopwatchSession:** id, startedAt, totalMs, laps (JSON or child table)
- **WorldCity:** id, displayName, ianaZoneId, order
- **StepBucket:** minuteKey, source (WATCH | PHONE), steps, receivedAt
- **ActivityDay:** date, mergedSteps, distanceM, activeMin, walkMin, runMin, calories, goal, sourceMode
- **ActivitySession:** id, type, startedAt, endedAt, steps, distanceM, route (optional)
- **SleepSession:** id, bedtime, wakeTime, source, durationMin
- **Settings:** DataStore (preferences), not Room

---

## 6. Screens

| # | Screen | Key elements | Phase |
|---|---|---|---|
| S1 | Clock (home) | Digital/analog toggle, date, seconds toggle, full-screen button | 1 |
| S2 | Alarm list | Alarm cards with switch, next ring time, skip indicator, FAB add | 1 |
| S3 | Alarm edit | Time picker, label, repeat chips, date, tone, volume, fade, vibration, snooze, auto-stop, challenge | 1 |
| S4 | Alarm ringing (full screen) | Label, time, Snooze, Stop, challenge if set | 1 |
| S5 | Tone picker | Built-in, device, user file, preview | 1 |
| S6 | Timer | Running timers list, add custom, presets row | 2 |
| S7 | Timer ringing | Stop, Repeat | 2 |
| S8 | Stopwatch | Big time, Start/Pause/Lap/Reset, lap list with best/worst | 2 |
| S9 | Stopwatch history | Saved results, share | 2 |
| S10 | World clock | City cards, diff, day/night, add city search | 2 |
| S11 | Activity dashboard | Steps ring, distance, calories, active time, mode badge (Watch/Phone) | 3 |
| S12 | Walk session | Live steps, distance, duration, speed, Pause/Resume/Finish | 3 |
| S13 | Session summary | Stats, route (if GPS), save | 3 |
| S14 | Goals | Daily target, weekly target | 3 |
| S15 | Reports | Weekly and monthly bars, averages | 4 |
| S16 | Activity history | Day list, session list | 4 |
| S17 | GPS route | Map with polyline, start/stop | 4 |
| S18 | Bedtime | Schedule, wind-down, sleep reminder | 5 |
| S19 | Sleep history | Sessions, durations, trends | 5 |
| S20 | Sleep sounds | Sound list, sleep timer | 5 |
| S21 | Reminders | Custom reminders list and editor | 5 |
| S22 | Focus timer | Pomodoro setup, cycle view | 5 |
| S23 | Breathing | Animated guide with timer | 5 |
| S24 | Weather | City weather card | 5 |
| S25 | Watch and devices | Connection status, battery, sync, data sources | 6 |
| S26 | Health data | HR, SpO₂, sleep (only when available) | 6 |
| S27 | Settings | Sensors, permissions, themes, privacy, backup | 1 (basic), grows later |
| S28 | Onboarding | Permission rationale in context | 1 |

---

## 7. Non-functional requirements

- **Performance:** Cold start under 2 s on mid-range device. Alarm UI interaction under 100 ms.
- **Battery:** No continuous wake lock for tracking. Target under 2% per day for background step tracking on a reference device.
- **Reliability:** Alarms fire within 1 minute of scheduled time in 99% of tests, including after reboot and in Doze mode.
- **Accessibility:** TalkBack labels on all controls, minimum 48 dp touch targets, dynamic text size.
- **Localization:** English and Hindi at launch. Strings in resources, not hardcoded.
- **Privacy:** Data stays on device by default. Health and location data never leave device without explicit export or sync opt-in. No ads on health screens.
- **Testing:** Unit tests for merge logic, alarm recurrence, DST, and state machine. Instrumented test for alarm firing after reboot.

---

## 8. Risks and mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| OEM battery killers stop alarms | Missed alarms | Setup guide per manufacturer, use alarm clock API, test on Xiaomi, Samsung, OnePlus |
| Step accuracy varies by phone | Wrong totals | Label as estimate, calibration option, use hardware counter where present |
| Watch and phone double count | Wrong totals | Minute-bucket max merge, tests with simulated overlaps |
| Exact alarm permission denied | Alarms delayed | Use alarm clock API, show permission state in settings |
| Health claims overreach | Legal and trust issues | Show only data the sensor provides, clear disclaimers |
| Audio licensing for sleep sounds | Legal | Use licensed or original audio only |

---

## 9. Open questions (need decision before Phase 1 build)

1. Minimum Android version to support (suggested: Android 8.0 / API 26, to keep one code path for alarms and notifications).
2. Monetization: free only, or free with premium features (sleep sounds, reports)?
3. Watch platform for Phase 6: Wear OS only, or also third-party Bluetooth bands?
4. Launch languages: English and Hindi, or more?
5. Target device list for testing (at least one Samsung, one Xiaomi or Redmi, one Pixel).

---

## 10. Next deliverables

1. Screen wireframes for S1 to S4 (Phase 1).
2. Kotlin project scaffold with Room, DataStore, Compose navigation, and AlarmManager wrapper.
3. Unit test plan for merge logic and alarm recurrence.
4. Phase 1 acceptance test checklist (reboot, timezone change, Doze, snooze, skip-next).
