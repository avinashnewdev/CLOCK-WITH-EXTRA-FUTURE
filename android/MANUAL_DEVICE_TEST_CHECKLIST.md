# FitClock manual device acceptance checklist

Use a real Android phone and, where applicable, a Wear OS watch. Record device model, Android version, app build SHA and each test result. Emulator CI alone is not OEM/device acceptance.

## Install, migration and persistence

- [ ] Install over a build containing existing `chronos_native_v1` data; verify alarms, timers, habits, events, widget designs, settings, histories and saved routes remain present.
- [ ] Verify the Room mirror contains original preference keys and JSON payloads.
- [ ] Force-stop during migration, reopen, and verify the next launch completes without deleting original preferences.
- [ ] Change theme, language and timer defaults; restart and verify persistence.
- [ ] Export backup, clear only test data with confirmation, restore and verify records/schedules.

## Clock, alarm, timer and audio

- [ ] Compare home screen and all three analog faces against v24 HTML screenshots at identical display density.
- [ ] Test 12/24-hour time, seconds, full screen, screen-on behavior, night mode, rotation and large fonts.
- [ ] Test once/daily/custom-weekday alarms, skip-next, snooze, challenges, vibration patterns, fade-in and auto-stop.
- [ ] Verify alarm delivery after swipe-away/force-stop, reboot, Doze, time change and timezone change.
- [ ] Test silent/DND behavior and confirm the app warns without changing system settings.
- [ ] Preview all ten generated tunes (20 seconds each); verify each sounds distinct and test looping alarm playback/stop action.
- [ ] Tap buttons, switches, tabs and popup options; verify the original two-click sound does not fire during swipes/scrolls.
- [ ] Test multiple timers, 1-second/24-hour bounds, pause/resume, +1 minute, repeats, duration and Pomodoro phase changes.
- [ ] Force-stop/reboot during a timer; verify remaining time and countdown notification.

## Calendar, reminders and habits

- [ ] Test calendar permission grant/deny, imported/local events, recurrence, lead time, search and deletion confirmation.
- [ ] Verify daily/hydration reminders while closed, after reboot and after time/timezone changes.
- [ ] Test habit create/edit/archive/restore/delete, filters, today completion, streaks, missed-day grid and reminders.
- [ ] Confirm destructive actions provide Cancel and an explicit destructive action.

## Steps, GPS, fitness and sleep

- [ ] Test hardware step counter present/absent; verify no fabricated count when unavailable.
- [ ] Test midnight boundary, reboot rebase, reset-today and history-reset independently.
- [ ] Use a mock-location provider to test route start/pause/resume/finish, inaccurate fixes, jumps, permission revocation and route serialization.
- [ ] Download a route pack, disable network and verify saved tiles render; check storage and deletion.
- [ ] Verify watch/phone merge uses max-per-minute rather than summing overlapping data.
- [ ] Test Health Connect installation, permission grant/revoke and actual records on a supported provider.
- [ ] Test workout calories, body profile and sleep sound timer; verify battery and notification behavior overnight.

## Widgets, accessibility and OS compatibility

- [ ] Add a legacy designer widget; verify saved per-instance designs survive app updates.
- [ ] Add the new Glance FITCLOCK widget; verify live TextClock, theme/date/alarm count and Open Clock action.
- [ ] Compare widgets on two OEM launchers, including resizing and dark/light modes.
- [ ] Test TalkBack on breathing, alarms, calendar, habits and widget configuration; check 48 dp controls and font scaling.
- [ ] Repeat critical alarm/timer/permission checks on Android 8, 12, 14 and 15 as required by the project acceptance prompt.
- [ ] Verify no crash/ANR during app backgrounding, rotation, network loss and permission revocation.

## Release package

- [ ] Build a signed APK/AAB only after the owner provides the private keystore as GitHub secrets.
- [ ] Verify signature with apksigner and install/update behavior on a test device.
- [ ] Keep keystore, alias and passwords outside the repository and chat history.
