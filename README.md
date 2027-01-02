# CLOCK WITH EXTRA FUTURE (Chronos)

Ek Smart Clock + Fitness app. Ye sirf clock nahi hai: alarm, timer, stopwatch aur world clock ke saath step counter, habits, calendar, sleep aur widgets bhi hain. Design light, rounded aur clean hai, orange accent ke saath.

**Tagline:** "No smartwatch? Your phone can track your daily activity."

---

## Repo structure

```
CLOCK-WITH-EXTRA-FUTURE/
├── README.md                  <- ye file
├── web-prototype/
│   └── chronos_clock_v14.html <- working prototype (browser mein khol kar test karein)
├── docs/
│   ├── Smart_Clock_FRD.md     <- Functional Requirements Document (phases, states, data model)
│   └── Replit_Prompt_Chronos_Android.md <- poora feature + design spec
└── android/
    └── app/src/main/
        ├── java/com/yourname/chronos/MainActivity.kt  <- starter Compose app (live clock)
        └── AndroidManifestSnippets/permissions.xml     <- zaroori permissions
```

---

## Quick start

### 1. Web prototype (abhi test karne ke liye)
1. `web-prototype/chronos_clock_v14.html` ko Chrome ya kisi bhi browser mein khole.
2. Pehli baar setup screen aayegi. Step tracking, notifications aur widget style chunein.
3. Neeche ke tabs se sab features dekhein.

Browser mein ye sab kaam karta hai: digital/analog clock, alarm (tune, snooze, skip, challenges), timer (1 second se 24 ghante), stopwatch (laps, best/worst), world clock, step counter (simulated aur phone sensor), calendar, habits, fitness, widgets designer, language switch (Hinglish/English) aur theme.

Browser mein ye possible nahi hai (native app mein hoga): phone lock hone par alarm bajna, reboot ke baad alarm restore, background step tracking, asli home-screen widgets, smartwatch aur Health Connect.

### 2. Android app (native, free mein)
Requirements: Android Studio (free), Java 17+, Android SDK.

1. Android Studio mein **Open** karke `android/` folder chunein (ya naya Empty Activity project banakar `MainActivity.kt` aur permissions copy karein).
2. Minimum SDK: API 26 (Android 8.0).
3. Phone par USB debugging on karke **Run (▶)** dabayein. Ya **Build → Build APK(s)** se APK banakar phone mein install karein.

Starter app abhi sirf live clock dikhata hai. Phase 1 (alarm engine, database, timer) iske upar banega. Plan ke liye `docs/Smart_Clock_FRD.md` dekhein.

---

## Features: kya hai, kaise kaam karta hai, user ko kyon chahiye

### 1. Clock
- **Digital aur analog clock**, 3 face styles, 12/24 hour format, seconds ON/OFF, date aur device time zone.
- **Kaise kaam karta hai:** har second device ka time padhkar display update hota hai. Analog hands time ke angle se rotate hote hain.
- **Kyon chahiye:** roz ka basic kaam, aur clock screen ko apne hisaab se dekhne ke liye.
- **Full-screen clock** (tap karke band) aur **night mode** (screen dim) raat mein aankhon ke liye.

### 2. Alarm
- Multiple alarms, har ek ki **apni tune**. Repeat: roz, custom weekdays, ya specific date.
- **Tune:** Chime, Beep, Pulse, Rising ya apni audio file. Save se pehle **preview** sun sakte hain.
- **Volume fade-in:** alarm dheere-dheere tez hota hai (0, 15, 30, 60 sec), taaki jhatka na lage.
- **Vibration patterns** (Short, Long, Pulse, Heartbeat).
- **Snooze** (5/10/15 min), **auto-stop** (miss hone par history mein "Missed" dikhta hai), **Skip next** (agla alarm skip).
- **Dismiss challenge:** math sawal, phone hilana, ya 20 steps chalna. Isse user ko alarm band karne ke liye uth kar chalna padta hai.
- **Smart wake-up window:** window ke andar movement dikhe to alarm pehle bajta hai, taaki halki neend mein uthna aasan ho.
- **Alarm history:** Dismissed, Snoozed, Skipped, Missed.
- **Kyon chahiye:** normal clock alarm sirf time par bajta hai. Ye alarm aapko sach mein uthata hai (challenge + smart window) aur galti se miss hone par history deta hai.
- **Native app mein:** `AlarmManager.setAlarmClock` se schedule hota hai, reboot aur time zone change ke baad bhi.

### 3. Timer (1 second se 24 ghante)
- Ghante (0–24), minute (0–59), second (0–59). Minimum 1 second, maximum 24 ghante, validation ke saath.
- **Multiple timers** ek saath. Har timer ki apni tune, vibration, volume, sound duration aur repeat.
- **Presets** (1, 5, 10, 25 min) aur custom preset save.
- **+1 minute**, reset, pause/resume.
- **Kaise kaam karta hai:** timer end time ka timestamp save karta hai. Isliye app background mein ho ya band ho, remaining time sahi rehta hai.
- **Kyon chahiye:** cooking, workout, study aur chhote kaam ke liye. Repeat aur multiple timers se ek routine bhi chal sakti hai.
- **Focus (Pomodoro):** 25 ya 50 min kaam, phir 5 min break, har phase par reminder.

### 4. Stopwatch
- Start, pause, resume, lap, stop aur save, reset.
- **Lap comparison:** best aur worst lap highlight, average lap dikhta hai.
- **Saved results** aur share.
- **Kaise kaam karta hai:** elapsed time device ke monotonic clock se nikalta hai, isliye background mein drift nahi hota.
- **Kyon chahiye:** sports, practice aur kisi bhi activity ke splits ke liye.

### 5. World clock
- Naam se city search, multiple cities add/remove.
- Har city ka **day/night indicator** aur aapke time se difference.
- **Kaise kaam karta hai:** IANA time zone ids se time nikalta hai. DST apne aap sahi hota hai.
- **Kyon chahiye:** videocall, family aur remote team ke saath time milane ke liye.

### 6. Steps (Health > Steps)
- **Step counter ON/OFF.** Pehli baar ON karne par count 0 se shuru hota hai.
- **Daily reset:** naya din shuru hote hi aaj ka count 0. Purane din history mein archive hote hain.
- **Manual reset:** sirf aaj ka count. History nahi jaati. History reset alag hai aur confirmation maangta hai.
- **Hardware counter:** phone ka cumulative step counter padha jata hai. Daily count = abhi ka counter − aaj ke start ka counter. Isse app restart ya phone reboot par steps double nahi jud te.
- **Watch aur phone merge:** dono sources ke steps har minute ke liye `max(watch, phone)` lekar milte hain, sum nahi. Isse same walk do baar nahi ginti.
- **Distance:** steps × height × 0.415 / 100 (meter).
- **Calories:** MET × weight × hours (walking 3.5, running 9.8, cycling 7.5).
- **Walking vs running:** step cadence (steps per second) se pehchana jata hai.
- **Goal (default 8000):** poora hone par notification aur vibration.
- **Reports:** weekly aur monthly bar chart, average aur goal wale din.
- **Inactivity reminder:** 60 min se koi step na ho to "chalne ka time" reminder.
- **Walking session:** start, pause, resume, finish. Summary mein steps, km, duration, speed, kcal. **GPS route** (optional) se distance points se nikalti hai.
- **Kyon chahiye:** bina smartwatch ke bhi roz ki activity track ho. Goal aur reminder se aap roz thoda zyada chalte hain.
- **Important:** phone table par rakha ho to steps nahi ginenge. Phone pocket ya body ke paas hona chahiye.

### 7. Fitness (Health > Fitness)
- **Body profile:** umar, weight, height. BMI category aur step length estimate.
- **Workout:** Walking, Running, Cycling ya custom. Start/stop, duration aur calories log. Workout history.
- **Weekly calories:** workouts aur steps ka total.
- **Kyon chahiye:** calories aur fitness progress ek jagah dikhe, taaki samajh aaye ki kitni mehnat ho rahi hai.

### 8. Breathing (Health > Breathing)
- Animated circle: 4 sec andar lein, 4 sec rokein, 4 sec chhodein. 1, 3 ya 5 min.
- **Kyon chahiye:** stress ya neend se pehle ke liye ek simple, guided breathing exercise.

### 9. Sleep (Health > Sleep)
- Bedtime aur wake-up time. Sone se ek ghanta pehle **wind-down** window.
- "Sone chala" aur "Uth gaya" buttons se neend ka duration log hota hai. Sleep history.
- **Daily wake-up alarm** ek tap mein.
- **Sleep sounds:** white noise, brown noise, rain (auto-stop timer ke saath).
- **Kyon chahiye:** neend ka pattern dikhta hai, aur sone ka time yaad dilaya jata hai.

### 10. Reminders (Health > Reminders)
- Custom daily reminders (time aur text).
- **Hydration reminder:** har 30, 60 ya 90 min par paani pine ka alert.
- **Kyon chahiye:** paani, dawai aur chhoti regular cheezein bhoolne se bachne ke liye.

### 11. Calendar
- Month grid, Today button, din/hafta/mahina views, search, event dots.
- **Events:** title, date, all-day, start/end, repeat (once, daily, weekly, monthly, yearly), reminder (abhi, 5/15/60 min, ek din pehle), category, colour, important tag, description.
- **Kaise kaam karta hai:** repeat events har date par check hote hain. Reminder ke time par notification aata hai.
- **Kyon chahiye:** birthday, payment, meeting aur exams ek hi jagah, aur time par reminder.

### 12. Habits
- Har habit ka daily check, **streak**, longest streak, 30 din ka completion %.
- **Calendar-month grid:** mahine ke har din ke liye ek box (28/29/30/31). Jis din **saari active habits** poori hon, wo box apne aap tick hota hai. Manual edit nahi hota, taaki data sach rahe.
- Category filter (Health, Fitness, Study, Work, Sleep, Meditation, Reading...), priority, frequency aur reminder time.
- Habit **Edit** sheet se delete, Archive/Restore.
- **Kyon chahiye:** choti habits (paani, exercise, padhai) ko roz track karne se aadat banti hai. Streak motivation deta hai, aur monthly grid se progress ek nazar mein dikhta hai.

### 13. Widgets
- **Designer:** har widget ki apni settings. Ek white, ek black ho sakta hai.
- **Types:** digital, analog, date, clock + date, clock + weather, next alarm, timer countdown, stopwatch, step counter, steps + km + kcal, battery, world clock.
- **Settings:** size (S/M/L), colour, transparency, border, radius, font, font size/weight, shadow, date/seconds/24h, layout, tap action, refresh rate, custom background image.
- **Native app mein:** ye asli home-screen widgets banenge (Jetpack Glance ya RemoteViews), wahi settings ke saath.
- **Kyon chahiye:** home screen par time, steps aur next alarm ek nazar mein dikhe, bina app khole.

### 14. Settings
- **Language:** Hinglish aur English, live switch.
- **Theme:** Light, Dark, System. **Accent colour** aur **custom colour editor** (HEX, RGB).
- **Clock font aur size.**
- **Preferences:** 12/24h, seconds, weight, height, daily goal, emergency message, timer tune defaults, battery saver.
- **Permissions alag-alag:** motion, GPS, weather, voice. Koi bhi band kar sakte hain.
- **Backup export** (JSON).
- **Reset to default settings / Clear app data:** dono sab kuch (history aur habits sahit) hata kar app ko fresh install jaisa kar dete hain.

---

## Privacy
- Sara data phone par save hota hai. Koi account ya cloud sync nahi.
- Permissions alag-alag hain aur user kabhi bhi band kar sakta hai.
- Location sirf tab use hoti hai jab user GPS route start kare.
- Health ya step data bahar nahi jata. Export sirf user ki marzi se hota hai.

---

## Status

| Feature | Web prototype | Native Android |
|---|---|---|
| Clock (digital, analog, full-screen, night mode) | Yes | Phase 1 |
| Alarm (tune, snooze, skip, challenge, history) | Yes (tab khula ho) | Phase 1 (AlarmManager, reboot safe) |
| Timer (1 sec – 24 hours, multiple, repeat) | Yes (tab khula ho) | Phase 2 (foreground service) |
| Focus (Pomodoro) | Yes | Phase 2 |
| Stopwatch (laps, best/worst, save, share) | Yes | Phase 2 |
| World clock | Yes | Phase 2 |
| Steps (phone counter, merge, reports) | Simulated | Phase 3 (TYPE_STEP_COUNTER) |
| GPS walking route | Browser location | Phase 4 (fused location) |
| Calendar + reminders | Yes | Phase 5 |
| Habits + grid | Yes | Phase 5 |
| Fitness | Yes | Phase 4 |
| Breathing | Yes | Phase 5 |
| Sleep + sounds | Yes | Phase 5 |
| Reminders + hydration | Yes (tab khula ho) | Phase 5 (WorkManager) |
| Widgets (designer) | Preview | Phase 6 (Glance/RemoteViews) |
| Weather | Yes (internet) | Phase 5 |
| Voice commands | Chrome only | Phase 7 |
| Smartwatch, heart rate, Health Connect | No | Phase 6 (native + compatible watch) |

Phases ka plan `docs/Smart_Clock_FRD.md` mein hai.

---

## Limitations (jo koi bhi app pura guarantee nahi kar sakta)
- Kuch phones (Xiaomi, Samsung, OnePlus) background tasks ko battery saver se band kar dete hain. Setup guide mein har brand ke liye steps dena zaroori hoga.
- Step count phone ke sensor par depend karta hai. Har phone mein dedicated step counter nahi hota, aur table par rakha phone steps nahi ginta.
- Heart rate, SpO₂, ECG aur blood pressure ke liye compatible smartwatch chahiye. Normal phone ke camera ya GPS se ye sahi nahi milte.

---


## Native Android implementation status

The `android/` folder now contains a Kotlin + Jetpack Compose implementation (no WebView) based on the prototype's original visual tokens and navigation. It includes native clock, AlarmManager scheduling and ringing, timers, stopwatch, world time zones, Open-Meteo weather lookup, speech command intents, opt-in phone step sensing, workout/profile logging, breathing, sleep logging, basic local calendar/habit screens, a digital home-screen clock widget, and local JSON export.

**This is not yet complete feature parity with the web prototype or all seven FRD phases.** Custom alarm sounds and challenges, full timer/Pomodoro options, event and habit recurrence/reminders, complete activity-session/GPS/watch/Health Connect handling, richer sleep/reminder automation, the full widget designer and every widget type, full Hinglish/English localization, backup restore, and real-device/OEM regression remain outstanding. Do not treat the app as release-ready until the Android CI build and real-device alarm/reboot/Doze/sensor/widget tests pass.

Build instructions and the detailed native gap list are in [`android/README.md`](android/README.md). The Android build workflow is [`.github/workflows/android.yml`](.github/workflows/android.yml).

## Roadmap
1. **Phase 1:** Clock + Alarm engine (AlarmManager, reboot restore, Room DB).
2. **Phase 2:** Timer, Stopwatch, World clock.
3. **Phase 3:** Step counter, walking/running detection, merge logic.
4. **Phase 4:** GPS route, Fitness, reports.
5. **Phase 5:** Calendar, Habits, Sleep, Reminders, Breathing, Weather.
6. **Phase 6:** Home-screen widgets, smartwatch integration.
7. **Phase 7:** Voice, smart wake-up automation.

## License
Abhi license decide nahi hua hai. Repo owner batayein to add kar sakte hain.
