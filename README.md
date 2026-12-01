# Taktu — Task Alarm

> An Android reminder app that **doesn't ring unless you really didn't do it**.

Example: "Hanging leg raises × 60", deadline 20:00, prompt 30 minutes early, re-check 2 hours later.
At **19:30** Taktu comes to check — done, it stays silent; not done, it rings.
At **22:00** it checks again and rings once more if the task is still undone. Repeat daily if you like.

## Why Taktu

**1. Check-up reminders — it doesn't take your word for it**
Regular to-do apps let you tap a checkbox and call it done. Taktu works the other way
around: it comes to verify at the scheduled time, rings only if the task is undone,
then re-checks later. Prompt → deadline → re-check — built for workouts, habit tracking
and bills where not doing them has real consequences.

**2. It rings when it must — four layers of protection**
Exact alarms (`setAlarmClock`) + foreground service + battery-whitelist onboarding +
Xiaomi system clock/calendar as a fallback. Alarms are scheduled 30 days ahead.
Lock-screen full-screen ring page; vibration still works in silent mode.

**3. It knows statutory holidays**
Holiday handling follows the official Chinese public-holiday calendar: no reminders on
days off that fall on weekdays, and reminders do fire on makeup workdays that fall on
weekends. Rest-day deadlines can differ from workday ones, with prompt/re-check times
derived automatically.

**4. Fully local, zero networking**
Tasks and check-in records live in an on-device SQLite database — no upload, no
analytics SDK, no ads, no account. Open source; audit it yourself.

**5. AI can schedule your tasks for you**
Opt-in LAN HTTP API (off by default, token-authenticated) plus a fault-tolerant JSON
batch import — hand a training plan to an AI, get JSON, pour it into the phone in one
go. Nothing ever passes through a cloud.

**6. Built for long-term use**
Five tabs (Today / Plan / Done / All / History); the plan tab is a flippable month
calendar; statistics include streaks, completion rates and trends; a home-screen widget
shows today's timeline with one-tap check-in.

**7. Details done properly**
Tasks group by tag with collapsible headers; set-based progress snaps to whole sets
(60 reps ÷ 10 per set = 6 cells, never 3.7); Zhuque Fangsong serif type throughout;
Material 3 light/dark themes; the ring screen's button only acknowledges — completion
can only be recorded by actually checking in.

## Getting started

1. Install the APK (Android 8.0+), then open **Environment Check** in settings and clear
   every red item: exact alarms, notifications, lock-screen full-screen intent, battery
   optimization.
2. On Chinese ROMs (Xiaomi / Huawei / OPPO / vivo etc.) also enable autostart, lock the
   app in Recents, and remove battery restrictions.
3. Xiaomi users: link a task to the system clock/calendar so a stock alarm still rings
   even if the OS kills the app.

## Usage notes

- New task: name, target count (optional), deadline, prompt lead, re-check delay, repeat rule, checklist/sets
- The ring screen lists **all unfinished tasks** (not only those due at that moment); confirm one by one or finish at once; "Remind later" postpones the whole list by 5 minutes
- Home tabs: Today / Plan (month calendar — flip months to see which days have something) / History
- Tasks group by tag, headers collapsible; lists sort by priority then time
- Completed tasks sink to History (~30 days); records stay in the database for statistics

## Import / Export JSON

The import page accepts pasted text, a file, or the system share sheet; parsing shows a preview with per-item checkboxes before anything is written. Minimal example:

```json
{
  "version": 4,
  "tasks": [
    {
      "name": "Hanging leg raises",
      "targetCount": 60,
      "repsPerSet": 10,
      "deadline": "20:00",
      "urgeBefore": 30,
      "recheckAfter": 120,
      "repeat": "daily",
      "tag": "Workout"
    }
  ]
}
```

The parser is tolerant: field aliases, Chinese/English names, multiple time formats, object-form repeat rules. See the in-app "JSON format help" for the full field reference.

## External control (LAN HTTP)

Off by default. Once enabled in Settings, a PC-side tool (e.g. Claude Code or any AI agent) can read and push tasks over LAN:

- LAN only, never exposed to the internet; every endpoint except a health probe requires an `X-Token` header (visible in Settings)
- Pushed tasks **never write directly** — you confirm each import on the phone preview
- On untrusted networks (public Wi-Fi) turn this off; HTTP is plaintext and sniffable on the same segment

## Privacy and data

Everything stays on the device: no network access, no upload, no analytics SDK, no ads. The code is open — audit it yourself. The only outward-facing surface is the opt-in external control described above.

## Important notes

- Taktu is a **reminder aid, not a safety net**. For things you cannot afford to miss (medication, payments, exams), keep a system alarm or another reliable means as backup. How reliably ringing works depends on your device, OS version, and ROM background policies.
- Finish the in-app permission checklist before relying on it, especially the ROM-specific steps (autostart, battery whitelist).
- External control is off by default. If you enable it, keep the token private and use it only on networks you control.

## Build

JDK 17 + Android SDK (platform 35):

```bash
cd Taktu
./gradlew.bat assembleDebug testDebugUnitTest
```

Output lands in `app/build/outputs/apk/debug/`.

## Project layout (key files)

```
app/src/main/java/com/norbury/taktu/
├── MainActivity.kt            Home task list
├── TaskEditActivity.kt        Task editor
├── ImportActivity.kt          Batch import / export
├── AlarmRingActivity.kt       Full-screen ring activity
├── StatsActivity.kt           Statistics
├── SettingsActivity.kt        Environment check
├── data/                      Room DB, task entity, pure functions (status, lists, retention)
├── alarm/
│   ├── AlarmScheduler.kt      Schedules alarms (setAlarmClock, bypasses Doze)
│   ├── AlarmReceiver.kt       Fires: checks the DB, rings only if undone
│   ├── RingService.kt         Foreground ring service (USAGE_ALARM channel)
│   └── BootReceiver.kt        Re-schedules after boot / app update
└── util/
    ├── TaskImporter.kt        Fault-tolerant JSON parser (unit-tested)
    ├── ControlServer.kt       LAN HTTP external control (off by default)
    ├── MiLinkBridge.kt        Xiaomi clock + calendar integration
    └── HolidayCalendar.kt     Statutory holidays / makeup workdays
```

## Support

If Taktu saves you some missed reminders, a small donation is appreciated: [Afdian / 爱发电](https://afdian.com/a/norbury). Taktu is and stays fully free — donations only fund development.

## License

Code licensed under the [MIT License](LICENSE). The bundled Zhuque Fangsong font is licensed under the SIL Open Font License 1.1 ([TrionesType/zhuque](https://github.com/TrionesType/zhuque)).
