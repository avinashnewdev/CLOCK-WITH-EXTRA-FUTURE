# FitClock UI parity audit — v24 HTML reference

Reference files: `USE GPT/chronos_clock_v24.html`, `USE GPT /HTML.TXT`, and `USE GPT/fitclock-icon-v2.svg`.  
This is a source-level audit. No pixel-level screenshot comparison or real-device visual sign-off has completed.

| # | Area | Native implementation observed | Difference / acceptance still required |
|---|---|---|---|
| 1 | Clock | Digital/analog clock, three analog styles, date, format/seconds preferences, full-screen and night mode | Compare font sizes, dial geometry, header, cards, full-screen behavior and dark theme at the reference viewport. |
| 2 | Alarm | Multiple alarms, recurrence, custom URI, built-in and generated tunes, snooze, challenges, smart wake and history | Android notification/full-screen surfaces intentionally differ from browser UI; compare editor layout and validate sound, Doze, reboot and DND on device. |
| 3 | Timer / Focus | Multiple timers, custom 1s–24h duration, presets, timer dial, generated/custom preview, repeat and Pomodoro | Compare dial ticks and controls; verify 20-second generated preview and timer restoration. |
| 4 | Stopwatch | Monotonic timing, laps, saved history and share | Compare lap table, badges, spacing and empty states; test lifecycle and background timing. |
| 5 | World clock | IANA zone search, offsets, day/night and saved cities | Compare city search and card density; validate DST and ambiguous city names. |
| 6 | Calendar | Month, day/week/month views, search, local events, recurrence and reminders | Compare month grid, event dots and category colors; device-check provider permissions and notification timing. |
| 7 | Steps / Walk | Hardware counter, fallback detector, route recording, offline-map pack foundation and history | Compare charts/cards; test GPS permissions, mock locations, stale fixes, route accuracy and offline rendering. |
| 8 | Fitness | Body profile, BMI, workout sessions and calorie summaries | Compare form/card layout and calculation labels; validate representative sensor/workout cases. |
| 9 | Habits | Create/edit/archive, filters, streaks, progress and monthly grid | Compare calendar cell size, completion states and progress card; verify reminder delivery. |
| 10 | Sleep | Schedule, wind-down, wake alarm, sounds, history and summary | Compare schedule editor and history; validate overnight audio, battery and reboot behavior. |
| 11 | Reminders | Daily and hydration reminders, enable/disable and scheduling | Compare list/editor presentation; test notification permission, exact/inexact delivery and reboot. |
| 12 | Breathing | 4-4-4 phase animation and accessible phase announcements | Compare animation scale/timing and text; complete TalkBack/device review. |
| 13 | Weather | Open-Meteo current data, forecast and local cache | Compare selected city, condition icon and forecast cards; test stale/offline states. |
| 14 | Voice | System speech-recognition activity and English/Hinglish/Hindi parser | Native OS speech UI is intentionally different; test provider availability, permission and recognition accuracy. |
| 15 | Widgets | Legacy RemoteViews designer retains per-instance styles; Glance live-clock widget is available alongside it | Full designer-to-Glance port remains incomplete. Compare widget types, sizes, fonts, backgrounds, tap actions and OEM launcher behavior. |
| 16 | Settings | Language, theme, accent, clock/timer preferences, privacy gates, backup and reset | Compare every settings section and live language updates. DataStore is a migration mirror, not yet the active source for every setting. |
| 17 | Health Connect / Wear OS | Read-only Health Connect and Wear Data Layer synchronization foundation | Native permission/provider surfaces differ; watch pairing, real record access, minute-bucket merge and OEM checks remain. |

## Known platform-driven differences

- Notifications, permission prompts, document pickers, speech recognition and full-screen alarm presentation use Android system surfaces instead of browser-style dialogs.
- The Glance clock uses a platform TextClock embedded through Glance interoperability so the displayed time can tick without worker wakeups.
- Existing RemoteViews widget instances remain active while custom per-design settings are ported; this is a compatibility decision, not visual sign-off.
- FitClock branding retains the uploaded 10/orange-circle artwork and bundled Manrope font.

## Sign-off rule

Every row requires paired HTML/native screenshots at matching viewport density and interactive-state comparisons. CI build success alone is not visual acceptance.
