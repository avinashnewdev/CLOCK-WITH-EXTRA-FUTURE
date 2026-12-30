# Native feature parity tracker

Legend: `Implemented foundation` means a native code path exists but still needs device-level acceptance tests. `Partial` means the screen or local data exists but the complete FRD behaviour is not implemented. `Not implemented` means no claim of support is made.

| Area | Native status | Remaining work |
|---|---|---|
| Clock | Implemented foundation | Analog faces, date/seconds preferences, localization and pixel comparison |
| Alarm | Implemented foundation | Custom audio picker, fade, vibration patterns, full history, challenges, specific-date editing, silent-mode warning, OEM tests |
| Timer | Partial | Repeat, sound/vibration controls, presets editor, Pomodoro, foreground countdown notification controls |
| Stopwatch | Partial | Persisted sessions, best/worst/average lap comparison and history list |
| World clock | Partial | Curated city search/catalog; current input accepts IANA time-zone IDs |
| Weather | Implemented foundation | Forecast detail, cache and failure-state polish |
| Voice | Partial | Microphone permission UX and full command grammar |
| Steps | Implemented foundation | Boot restoration, daily archive/reports, walk/run cadence, phone accelerometer fallback, minute-bucket watch merge and calibration |
| Fitness | Partial | Workout session timer, history summaries and estimates review |
| Breathing | Implemented foundation | Accessibility and animation polish |
| Sleep | Partial | Bedtime/wake schedule, reminders and licensed sleep sounds |
| Reminders | Partial | WorkManager scheduling, edit/delete and hydration notifications |
| Calendar | Partial | Recurrence, search, all-day/time fields, local notifications and provider sync choice |
| Habits | Partial | Streaks, longest streak, month grid, filters, reminder scheduling |
| Widgets | Partial | Designer, additional widget types, per-instance settings and tap actions |
| Settings | Partial | Full localization, permission-specific settings, restore backup and preferences parity |
| Watch / Health Connect | Not implemented | Requires compatible Wear OS/Health Connect source and explicit data-type permissions |

The original prototype and FRD remain the source of truth for feature behaviour. Health values must never be fabricated when a sensor/data source is unavailable.
