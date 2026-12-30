# Native feature parity tracker

Legend: `Implemented foundation` means a native code path exists but still needs device-level acceptance tests. `Partial` means the screen or local data exists but the complete FRD behaviour is not implemented. `Not implemented` means no claim of support is made.

| Area | Native status | Remaining work |
|---|---|---|
| Clock | Implemented foundation | Analog faces, date/seconds preferences, localization and pixel comparison |
| Alarm | Implemented foundation | Custom audio picker, fade, vibration patterns, full history, challenges, specific-date editing, silent-mode warning, OEM tests |
| Timer | Partial — expanded native parity | 1-second to 24-hour custom timer; tune preview, volume, vibration, sound auto-stop; repeat and continuous repeat; editable presets; pause/resume/reset/+1 min; settings-inherited defaults; exact AlarmManager scheduling; 25/50-minute Pomodoro with background 5-minute breaks and persisted cycle count. Custom audio, complete foreground countdown controls, OEM/device testing and visual comparison remain |
| Stopwatch | Partial — native feature port added | Persisted stopwatch history and draft, cumulative lap splits, Best/Worst/Average lap display, Stop & Save, share last result and clear history; emulator/device lifecycle and pixel checks remain |
| World clock | Partial | Curated city search/catalog; current input accepts IANA time-zone IDs |
| Weather | Implemented foundation | Forecast detail, cache and failure-state polish |
| Voice | Partial | Microphone permission UX and full command grammar |
| Steps | Expanded native foundation — device checks pending | Hardware step counter, daily rollover archive, 7/30-day reports, recorded-day history, today-only reset and history-only clear; GPS foreground walking sessions with pause/resume, distance/steps/time and saved summaries. Walk/run cadence, phone accelerometer fallback, watch merge and OEM testing remain |
| Fitness | Expanded native parity — device checks pending | Age/weight/height profile, validated BMI category and step-length estimate, Start/Finish elapsed-time workout sessions, custom workout names, MET-based calorie estimates, persistent active session and workout history, rolling 7-day workout calories. Device UX and parity checks remain |
| Breathing | Implemented foundation | Accessibility and animation polish |
| Sleep | Partial | Bedtime/wake schedule, reminders and licensed sleep sounds |
| Reminders | Partial | WorkManager scheduling, edit/delete and hydration notifications |
| Calendar | Partial | Recurrence, search, all-day/time fields, local notifications and provider sync choice |
| Habits | Partial — expanded native parity | Habit editor with categories, priority, daily/weekly/monthly frequency, reminder time and color; active/archive and category filters; current/longest streak, 30-day completion, monthly completed/missed grid; native reminder scheduling and device parity remain |
| Widgets | Partial | Designer, additional widget types, per-instance settings and tap actions |
| Settings | Partial | Full localization, permission-specific settings, restore backup and preferences parity |
| Watch / Health Connect | Not implemented | Requires compatible Wear OS/Health Connect source and explicit data-type permissions |

The original prototype and FRD remain the source of truth for feature behaviour. Health values must never be fabricated when a sensor/data source is unavailable.


## Native parity progress — 30 December 2026

The authoritative source remains `USE GPT /HTML.TXT`. Native work is Kotlin/Jetpack Compose; no WebView conversion or main-branch changes.

### Expanded native modules
- **Stopwatch:** persisted sessions and draft, lap splits, best/worst/average lap details, save/share and history.
- **Habits:** create/edit/delete, categories, priority, frequency, reminder time, colour, active/archive filters, streaks, 30-day completion and monthly grid.
- **Timer/Pomodoro:** 1 second–24 hours, tune preview, volume, vibration, auto-stop, repeat/continuous repeat, custom presets, pause/resume/reset/+1 minute, inherited defaults, 25/50-minute work and 5-minute break cycles.
- **Calendar:** day/week/month, search, upcoming events, recurrence, all-day, time, reminders, category, importance, description, colour and scheduled notifications.
- **Alarm:** per-alarm tune/custom audio, volume/fade, vibration pattern, snooze, auto-stop, Smart Wake motion window, Math/Shake/20-step dismissal challenge and persistent alarm history.
- **Reminders:** daily scheduled reminders and recurring hydration notifications, restored after reboot.
- **Sleep:** bedtime/wake schedule, sleep goal, bedtime notification, daily wake-up alarm, white/brown/rain noise in a foreground service and night-mode control.
- **Walking:** foreground GPS session, hardware step detector, pause/resume/finish, distance and time tracking, saved sessions and GPS outlier filtering.
- **Fitness:** age/weight/height profile, BMI category and stride estimate; persisted Start/Finish workout sessions (Walking/Running/Cycling/Custom); MET-based calorie calculation, exact duration history and rolling 7-day workout summary.

### Important verification limits
- CI compilation/unit tests do not replace emulator/physical-device tests.
- GPS accuracy, step sensors, permissions, background service behavior, alarm delivery, notification restrictions and audio playback still need device/OEM verification.
- Pixel-level comparison against the original HTML has not yet been completed.
- Remaining major parity areas include workout type/detail/history parity and Fitness metrics beyond the basic saved BMI/body profile, GPS route map/report visuals, custom widget designer parity, world clocks, voice/weather behavior, remaining settings/localization, and release signing.
