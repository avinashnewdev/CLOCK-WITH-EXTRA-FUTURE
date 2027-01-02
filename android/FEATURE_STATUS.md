# Native feature parity tracker

Legend: `Implemented foundation` means a native code path exists but still needs device-level acceptance tests. `Partial` means the screen or local data exists but the complete FRD behaviour is not implemented. `Not implemented` means no claim of support is made.

| Area | Native status | Remaining work |
|---|---|---|
| Clock | Expanded native parity — visual checks pending | Persistent Digital/Analog display mode, three analog dial styles, date, seconds toggle and 12/24-hour formatting; exact pixel comparison against HTML and device checks remain |
| Alarm | Expanded native parity + emergency dialer + audibility warning — device checks pending | Per-alarm tone/custom audio URI, volume/fade, vibration patterns, snooze, bounded auto-stop and Smart Wake are implemented. Dismiss challenges match the prototype: random multiplication question, 15 shakes or 20 steps; walking challenge falls back to accelerometer if STEP_DETECTOR is absent. Emergency contact opens Android dialer only after confirmation; FITCLOCK does not place calls. Ringer/DND audibility warning never changes system settings. Custom URI persistence, audibility, challenge sensors, emergency-contact usability and exact-alarm/OEM delivery still need device checks |
| Timer | Expanded native parity + actionable countdown notification — device checks pending | 1-second to 24-hour custom timer; built-in tune preview and user-selected audio file; persisted custom URI in timer records/JSON backup; 20-second preview; custom audio plays on timer expiry through the foreground ringing service; volume, vibration, sound auto-stop; repeat and continuous repeat; editable presets; pause/resume/reset/+1 min; settings-inherited defaults; exact AlarmManager scheduling; 25/50-minute Pomodoro with background 5-minute breaks and persisted cycle count. A per-timer system notification now shows a live countdown and Pause/Resume/Reset/+1 min actions, restored on app resume/reboot. Exact-alarm access is requested for precision; when denied, AlarmManager uses a wake-allowed inexact fallback that may be deferred. Notification permission, action delivery, URI provider behavior, audible playback/Doze/OEM testing and visual comparison remain |
| Stopwatch | Expanded native parity — lifecycle checks pending | Persisted stopwatch history and draft, cumulative lap splits, Best/Worst/Average lap display, Stop & Save, share last result and clear history; emulator/device lifecycle and pixel checks remain |
| World clock | IANA time-zone search implemented — device checks pending | Eight featured cities plus searchable non-system IANA time zones, saved add/remove list (up to 50 zones), live local times/dates, day/night label and offset from device local time; daylight-saving rules use Android ZoneId database. City-name disambiguation and visual/device checks remain |
| Weather | Expanded native parity | Current conditions, seven-day daily forecast and local 30-minute/24-hour offline cache; network failure fallback and visual/device checks remain |
| Voice | Expanded native parity — device recognition checks pending | English, Roman Hinglish and Hindi command grammar now covers compound spoken numbers, mixed timer units, compact h/m/s units, punctuated AM/PM and spoken alarm times; Android system speech UI availability and real-device recognition accuracy remain |
| Steps | Interactive OpenFreeMap route map + Activity Recognition + sensor/goal/inactivity — device checks pending | Hardware daily step counter remains authoritative; STEP_DETECTOR provides cadence, with a gravity-filtered accelerometer fallback on limited devices. Google Play services WALKING/RUNNING transitions update motion recency. GPS routes use Fused Location Provider with LocationManager fallback and stale-fix rejection. GeoJSON output now keeps valid longitude/latitude order for MapLibre LineStrings, and saved walking history includes validated average speed when distance and duration are usable. The latest finished GPS walk route can be saved as a bounded MapLibre offline pack (zoom 10–14); saved packs remain listed for progress, pause/resume and deletion even after the active session ends. Route areas wider than 0.30° are rejected to limit storage. Real tile download, no-network rendering, storage use, sensor/GMS availability, battery, route accuracy, notification/OEM behavior and watch merge still need device validation |
| Fitness | Expanded native parity — device checks pending | Age/weight/height profile, validated BMI category and step-length estimate, Start/Finish elapsed-time workout sessions, custom workout names, MET-based workout calories, persistent active session and workout history, rolling 7-day calories split into workout calories, steps calories and total (HTML-compatible 3.5 MET walking / 9.8 MET running estimate). Device UX and parity checks remain |
| Breathing | Expanded native parity — accessibility/device checks pending | Phase-driven 12-second animation now matches 4-second inhale, 4-second hold and 4-second exhale; TalkBack semantics expose the breathing circle and current phase in the selected app language. Remaining: screen-reader/device acceptance and original visual comparison |
| Sleep | Expanded native parity — device checks pending | Persisted bedtime/wake and sleep-goal settings, daily bedtime reminders, wake alarm creation, White/Brown/Rain background noise service with timer, sleep log/history, night mode and a seven-day summary (average completed-night duration, goal nights and latest recorded night). Summary uses completed local logs only; sensor-based sleep stages, actual device sound/battery behavior and exact parity/device checks remain |
| Reminders | Expanded native controls — device checks pending | Daily reminders support edit text/time, per-item enable/disable and pending schedule cancellation/replacement. Hydration reminders support 30/60/90-minute intervals, schedule the next local alarm after each delivery, and restore after reboot, app replacement and backup import. Inactivity reminders use a privacy-gated 30-minute WorkManager cadence within waking hours and require a live sensor heartbeat. Notification permission, exact-alarm fallback, time-change/boot and OEM delivery tests remain |
| Calendar | Expanded native parity + read-only provider sync — device checks pending | Implemented: day/week/month views, search/upcoming, recurrence, all-day/time, reminder lead time, categories, important/description/color and local scheduled notifications. User-triggered CalendarContract Instances sync reads the selected month after READ_CALENDAR consent; imported rows are read-only and separate from local events. When exact-alarm access is unavailable, event reminders use a wake-allowed inexact fallback; provider availability, permission flow and delivery timing need device checks |
| Habits | Expanded native parity + scheduled notifications — device checks pending | Implemented: editor with categories, priority, daily/weekly/monthly frequency, reminder time and color; active/archive and category filters; current/longest streak, 30-day completion and monthly completed/missed grid. Daily reminders now use local AlarmManager scheduling, skip a habit completed today, survive app close/reboot/time changes and are cancelled on delete/archive or clearing the reminder. Android notification permission, exact/inexact delivery, Doze and OEM checks remain |
| Widgets | Expanded RemoteViews styling — launcher checks pending | 12 preview types, saved independent designs, add/select/duplicate/delete, size, colors/opacity, rounded background, border, shadow, per-design PNG/JPEG/WebP image, date/seconds/12/24h, cached weather/steps labels, row/stack layout and tap actions. Setup preview reflects saved font family/weight; launcher selects real TextClock/TextView layout variants for sans/serif/monospace and light/medium/bold weights, keeping TextClock ticking natively. Exact font-weight matching within each family, exact pixel comparison, Android launcher refresh limits and OEM visual tests remain |
| Settings | Expanded native parity — device checks pending | Language/theme/accent, clock font/size, 12/24-hour and seconds, timer defaults, weight/height/goal/emergency message, battery saver, separate Motion/GPS/Weather/Voice privacy gates, notification/exact-alarm access, versioned full-preferences JSON export and confirmed import/restore (v1 compatibility), clear-data. Restore now cancels old timer schedules, re-schedules restored running timers and stops active tracking/ringing sessions before refreshing widgets. Export warns that the JSON file is unencrypted. Remaining localization/accessibility and device parity checks remain |
| Watch / Health Connect | Wear OS companion module + phone Data Layer receiver; expanded Health Connect vitals — device checks pending | The phone validates schema/path/time bounds, stores watch minute buckets and max-merges them with phone steps; daily totals, history and widgets read merged totals. A standalone Wear OS app starts a foreground step-counter service, persists per-minute watch counts and sends urgent durable DataItems over Google Play services. Watch controls/status and tracking notification use watch-system Hinglish strings when the system locale is Hindi. Health Connect is separate and read-only: daily aggregated steps, daily average heart rate and latest same-day oxygen saturation are available behind their individual read permissions; no values are generated when access/data is absent. Matching package/signature, companion install/pairing, watch sensor availability, Health Connect provider/permission/record checks, background battery and on-device sync verification remain |

The original prototype and FRD remain the source of truth for feature behaviour. Health values must never be fabricated when a sensor/data source is unavailable.



## Code-only reliability and parity fixes — 31 December 2026

- Fitness now matches the HTML seven-day calorie breakdown: workout calories, steps calories from walking/running activity time and body weight, and combined total. Added validated 3.5 MET walking / 9.8 MET running pure calculation and tests for normal, invalid, negative and out-of-range durations.

- Added user-controlled MapLibre offline packs for recorded walk routes using the same OpenFreeMap Liberty style as the live map. Downloads are zoom-capped, list persisted packs, show progress, and support pause/resume/delete; oversized route bounds are declined. Real-network download and offline rendering need device validation.
- Running and paused timers now have separate system countdown notifications, with chronometer countdown and direct Pause/Resume, Reset and +1-minute actions; action handling persists remaining time and re-arms/cancels AlarmManager deadlines. Notifications restore on app resume and reboot, and are removed when timers complete or are deleted. Exact-alarm permission is requested for precision; a wake-allowed inexact AlarmManager fallback is used when permission is absent. Android notification permission and lock-screen/OEM behavior still require device tests.
- Habit reminder delivery now has a native AlarmManager scheduler and non-exported receiver. Reminders recur daily like the HTML in-app reminder, skip notification when the habit is already completed for the day, open the Habits tab, and are rescheduled after app resume, reboot, app replacement and time-zone changes. Editing/deleting/archiving a habit updates or cancels its pending alarm; notification permission remains user-controlled. Unit tests cover due-today, late, completed-today and invalid reminder times.
- Voice parser regression coverage now includes compound English/Hinglish numbers, 60–90 number words, mixed and compact timer units, punctuation-normalized AM/PM and spoken hour/minute alarm times. The Android recognition prompt has Hinglish examples; physical microphone/provider recognition remains unverified.
- Fixed walk-route GeoJSON serialization so the route helper emits valid JSON (not backslash-escaped quotes inside a raw string); tests assert LineString geometry and longitude/latitude order.
- Saved walking history now derives average speed only from valid finite distance and elapsed time; zero-duration, non-finite and implausible results are omitted.
- Clock/date widgets read the same per-minute max-merged phone/watch steps as the Steps view. Widget setup labels and Wear OS companion controls/status/foreground notification have Hinglish localization paths with unit coverage.
- Timer custom audio is now selectable through the system document picker, retains its URI in timer records and JSON backup, supports a short preview, and is passed into the foreground ringing service on timer expiry.
- Health Connect read-only access now covers today's steps, average heart rate and latest oxygen saturation behind separate Android permissions; missing or unpermitted metrics remain null.
- Sleep now derives a seven-day average, goal-night count and latest recorded night from validated completed sleep logs; it does not claim sensor-stage or sleep-quality detection.
- Added interpolation-safe Hinglish labels for dynamic sleep duration, widget preview/size and style labels, plus missing native navigation labels.
- Breathing animation now follows the full 4/4/4 cycle without idle infinite animation, and its phase is exposed to accessibility services; phase helper and Hindi semantics text are unit-tested.
- Backup restore now cancels replaced timer alarms, reschedules imported running timers, stops active sensor/ringing sessions before refreshing widgets, and reports failure when the export destination cannot be opened. The UI warns that JSON backups are unencrypted.
- Boot schedule recovery also handles app replacement/update broadcasts. The receiver is non-exported.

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
- **Walking:** foreground GPS session, hardware step detector, pause/resume/finish, distance and time tracking, locally persisted/sampled route coordinates, saved session route traces and GPS outlier filtering.
- **Step reports:** archived daily hardware counts, 7/30-day reports, average/total/goal days, activity history, today-only reset and history-only clear. Missing days remain zero; no synthetic step samples are added. Where hardware step sensors are absent, a gravity-filtered accelerometer peak detector supplies a best-effort fallback and the UI warns that counts may vary. Optional inactivity reminders use the saved sleep schedule's waking hours, tracking/privacy gates, a 30-minute WorkManager cadence and a channel that cannot bypass Do Not Disturb. Walking GPS routes are sampled locally and visualized as polylines; this is not turn-by-turn mapping.
- **Widgets:** per-instance saved designer configurations and launcher configuration selection; native provider renders supported clock/date/alarm/timer/stopwatch/steps/fitness/battery/world content, supports per-design local background images, and opens tap-selected app screens.
- **Fitness:** age/weight/height profile, BMI category and stride estimate; persisted Start/Finish workout sessions (Walking/Running/Cycling/Custom); MET-based calorie calculation, exact duration history and rolling 7-day workout summary.

### Important verification limits
- CI compilation/unit tests do not replace emulator/physical-device tests.
- GPS accuracy, step sensors, permissions, background service behavior, alarm delivery, notification restrictions and audio playback still need device/OEM verification.
- Pixel-level comparison against the original HTML has not yet been completed.
- Remaining acceptance areas are exact HTML-to-native pixel comparison, launcher/OEM-specific RemoteViews rendering and fine-grained font-weight matching, screen-reader acceptance for breathing, and real microphone/weather/network behavior checks. Wear OS step sync and Health Connect read-only Steps/Heart Rate/SpO₂ code paths are implemented; actual watch pairing, sensor availability, provider permissions and sync still require a physical device. Release signing still requires the owner's private keystore.


## Backup restore progress — 30 December 2026

- JSON backup schema v2 now captures the complete local SharedPreferences store with explicit primitive/string-set type tags, while retaining the old top-level record arrays.
- Restore supports v2 full snapshots and v1 data-only backups; it validates entries before replacing preferences.
- Settings includes a separate Restore backup action with an overwrite confirmation. Successful restores reschedule enabled alarms, calendar events, daily reminders, hydration and bedtime reminders, then refreshes launcher widgets.
- In-progress step/GPS sensor flags are reset during restore; a sensor session is not falsely presented as running. Real-device validation of restore/rescheduling remains required.


## Native widget background images — 30 December 2026

- The designer accepts PNG, JPEG and WebP backgrounds up to 400 KB and 20 megapixels; selected document access is persisted.
- Each widget design stores its own image URI. Native launcher AppWidget renders a sampled bitmap behind its content and applies the existing background opacity setting.
- Unsupported/removed URIs fall back to the configured solid colour. The Compose designer now previews the selected image, reads it off the main thread, and releases old persisted URI grants when the image is replaced or removed. Launcher/OEM verification remains pending.


## World Clock IANA search — 30 December 2026

- Added all available non-system IANA area/city zones from Android ZoneId.getAvailableZoneIds(), retaining the eight original featured cities at the top.
- Search matches both the friendly final city label and the full IANA zone ID; the result list is capped to keep the Compose screen responsive.
- Saved city limit raised from 8 to 50; the native clock widget now uses the user's saved city list.
- DST continues to use Android's current zone rules. Device visual checks remain pending.


## Walking GPS route trace — 30 December 2026

- Walking sessions now retain accepted GPS coordinates locally, sampling valid location fixes and compacting older points to a 500-point session cap.
- Route points persist across pause/resume, are saved with finished session history and are included in the full preferences JSON backup.
- The native Steps UI draws a simple local route trace during an active walk and displays saved traces in history. This is a route polyline preview, not an online map or turn-by-turn navigation.
- GPS permission and the existing privacy GPS toggle remain in control. Restore clears an unfinished live route; location data remains on-device.
- Real-world route accuracy, battery use and OEM background behavior still require device testing.


## GPS route reliability and unit coverage — 30 December 2026

- A location jump greater than 80 metres is ignored without replacing the last trusted GPS baseline, preventing an outlier from drawing a misleading long segment on the route trace.
- Added unit regression coverage for rejecting inaccurate fixes, rejecting teleport spikes and accepting normal walking-sized GPS segments.


## Hindi/English localization — 30 December 2026

- Added shared language propagation for all native Jetpack Compose screens and dialogs; the Settings choice switches between English and the HTML prototype's Roman-script Hinglish.
- Reused the HTML source dictionary and added native-only strings (400+ key/value entries). Unknown/user-entered text is preserved rather than guessed or modified.
- Added five regression tests covering language switching helpers and parameterized labels. CI run #168 passed on commit `e72c42b0c03aecf482bc397f515df8f4fb7f4259`.
- Not yet complete at device level: unlisted/variable text, Toast and Android speech-recognition surfaces, RemoteViews/launcher widget text, accessibility labels and screen-by-screen visual acceptance remain.


## Voice commands, weather forecast and Health Connect — 30 December 2026

- Voice command parsing is separated from UI and accepts English, Roman Hinglish and common Devanagari/Hindi speech output. It supports timer durations (seconds/minutes/hours), one-time alarms and stopwatch start/pause/lap/reset. Unsupported or out-of-range phrases do not create actions.
- Android voice input continues to use the system speech-recognition activity. The OS/provider availability and recognition accuracy must be checked on a physical device; no hidden always-listening microphone service was added.
- Weather now reads current conditions plus seven daily forecast entries from Open-Meteo. A per-city local cache is fresh for 30 minutes and can serve stale data offline for up to 24 hours. The UI indicates when the value is cached or stale.
- Health Connect integration is read-only and requests only the Steps permission. It uses the aggregate API for today's local-day total; this total is displayed separately from the phone hardware sensor and is never added to it, avoiding duplicate counting.
- Health Connect SDK/provider installation, permission grant/revocation, real device totals and Wear OS companion pairing still require physical-device verification.


## Native clock face parity — 30 December 2026

- The Clock screen now switches between digital and analog presentation without changing the surrounding screen structure.
- Three selectable analog dial styles reproduce the source prototype's three style variants using a native Compose Canvas; hour/minute/second hands use the device's local time.
- Digital/analog selection and the chosen analog style persist locally. The existing date, 12/24-hour and seconds settings remain in use.
- Pixel-level comparison of every dial state, font scale and device density remains a visual acceptance task.


## Native launcher widget rendering — 30 December 2026

- The RemoteViews renderer now produces a per-instance rounded background bitmap with configured color/opacity, optional background image, corner radius, border and shadow.
- Digital clock widgets explicitly honor their saved 12/24-hour and seconds settings rather than inheriting the phone-wide format implicitly.
- Clock/date widget types can show optional local step totals and cached weather without triggering network access from the widget provider; the privacy weather toggle is respected.
- Horizontal and vertical layouts use content-sized time/date fields. Text family/weight options that cannot be reliably set through this RemoteViews implementation and launcher/OEM sizing remain parity checks.


## Native typography, permission and Lint reliability — 31 December 2026

- Bundled the official Google Fonts Manrope variable font in the app resources and included its SIL Open Font License. Native default text, clock and widget designer preview now use the bundled font offline; user-selected serif, monospace and system-ui choices remain separate.
- Compose locale-sensitive date, time, number and search formatting now reads the observable `LocalConfiguration` locale, so a system locale change can recompose affected screens.
- Offline MapLibre pack metadata is observed with `collectAsState()` instead of reading `StateFlow.value` during composition.
- Sleep summary and Health Connect day-boundary conversion use `Instant.atZone(zoneId).toLocalDate()`, avoiding API-34-only `LocalDate.ofInstant` on the app's API 26 minimum.
- Activity Recognition and GPS fallback paths explicitly recheck permissions close to the protected API calls and handle revocation/security exceptions.
- CI now runs unit tests, Android Lint for both app and Wear OS, debug/release APK builds and release AAB assembly. Lint reports are retained even when CI fails.
- Latest verified run [#321](https://github.com/avinashnewdev/CLOCK-WITH-EXTRA-FUTURE/actions/runs/52927838853) passed all configured tasks on commit `9f64b1232a7317379e9e1f67d063f9df51c482b4`. Lint reported 0 errors in both modules; 101 app warnings + 2 hints and 24 Wear warnings remain.
- This is source/CI verification. Manrope visual fidelity, notification timing, GPS accuracy, offline tile rendering, OEM widgets, TalkBack, microphone recognition, Wear OS pairing and Health Connect records still require device acceptance.


## FitClock stability batch — 1 January 2027

- Added ten original locally generated alarm tunes (mono PCM16 WAV, 44.1 kHz, 10 seconds each). The tune synthesis is deterministic and documented in [AUDIO_GENERATION.md](AUDIO_GENERATION.md); no third-party/copyrighted audio files are used.
- Added 20-second looping preview playback for the generated 10-second tunes and an original two-click 1.2-second tap sound using SoundPool.
- Added deterministic alarm recurrence tests for daily, weekdays, custom-day and date alarms.
- Added pure GPS fix validation and mock-coordinate tests for stale/future locations, poor accuracy and teleport spikes.
- Added timer countdown notification state-transition tests and an Android instrumentation check for notification creation/action count/cancellation.
- Added phone-side Wear Data Layer protocol validation tests plus Wear counter replay/deduplication and minute-cap tests.
- Added a Jetpack Glance live-clock widget. Glance handles the layout and embeds a platform TextClock for live time; the legacy RemoteViews designer continues to support saved per-instance designs.
- Primary navigation uses a Compose Navigation NavHost for Clock, Calendar, Health, Habits, Widgets and Settings. Existing nested page state is intentionally retained.
- Data migration tests use isolated named test preferences. They never call clear() on the actual user's `chronos_native_v1` preferences.
- Current CI #365 failed only at Hilt Java processing: Kotlin metadata 2.5.0 was newer than the reader bundled with Dagger 2.61. A narrowly scoped KSP dependency constraint for `kotlin-metadata-jvm:2.5.0` has been added, following the Dagger maintainer workaround; the consolidated CI run still needs to confirm it.
- Physical device audio, notifications, GPS, Wear pairing, all 17 visual comparisons and final signed release acceptance remain pending.
