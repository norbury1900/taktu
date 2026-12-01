<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./docs/assets/taktu-logo-dark.svg">
    <img src="./docs/assets/taktu-logo.svg" alt="Taktu logo" width="480">
  </picture>
</p>
<p align="center">
  <a href="https://github.com/norbury1900/taktu/stargazers"><img src="https://img.shields.io/github/stars/norbury1900/taktu?logo=github&label=stars" alt="GitHub stars"></a>
  <a href="https://github.com/norbury1900/taktu/releases"><img src="https://img.shields.io/github/v/release/norbury1900/taktu" alt="release"></a>
  <a href="./LICENSE"><img src="https://img.shields.io/github/license/norbury1900/taktu" alt="license"></a>
  <a href="./README.zh-CN.md"><img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+"></a>
</p>
<p align="center">
  <a href="./README.md">English</a> |
  <a href="./README.zh-CN.md">简体中文</a>
</p>

> An Android reminder app where desktop AI schedules tasks straight into your phone — **it doesn't ring unless you really didn't do it**.

Every other reminder app makes you type tasks in one by one. Taktu hands that step to AI: Claude Code, WorkBuddy, or any HTTP-capable tool on your PC can read the conversation, local data, and research results, turn them into tasks, and push them into the phone — you tap once on the preview to confirm. Manual entry still works, but it's the fallback.

The ringing logic is inverted too: a normal alarm fires regardless of whether you did the thing. Taktu **checks first — done, it stays silent; not done, it rings** — then re-checks later. It's an "execution" reminder, not a "logging" tracker: the goal is getting things actually done, not leaving a completion record.

Example: after planning your day with an AI, it pushes "Hanging leg raises × 60, deadline 20:00, prompt 30 min early, re-check 2 h later" straight into the phone. At 19:30 Taktu checks — done, silence; not done, it rings. At 22:00 it re-checks and rings again if still undone.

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

**5. AI schedules your tasks for you**
Opt-in LAN HTTP API (off by default, token-authenticated) plus a fault-tolerant JSON
batch import — see "AI integration" below. Nothing ever passes through a cloud.

**6. Built for long-term use**
Five tabs (Today / Plan / Done / All / History); the plan tab is a flippable month
calendar; statistics include streaks, completion rates and trends; a home-screen widget
shows today's timeline with one-tap check-in.

**7. Details done properly**
Tasks group by tag with collapsible headers; set-based progress snaps to whole sets
(60 reps ÷ 10 per set = 6 cells, never 3.7); Zhuque Fangsong serif type throughout;
Material 3 light/dark themes; the ring screen's button only acknowledges — completion
can only be recorded by actually checking in.

## AI integration (the fundamental difference)

Taktu ships a LAN HTTP API designed for AI agents — **Claude Code, WorkBuddy, anything that can send HTTP**. Say it in a conversation and the agent pushes the task into your phone: this is what sets it apart from every other reminder app.

1. Enable "External control" in Settings (off by default; the page shows the LAN address and the `X-Token`)
2. Point your agent at the API — read, push, edit, delete:

```bash
# agent reads all current tasks
curl -s -H "X-Token: $TOKEN" http://<phone-ip>:8931/tasks

# push a plan discussed in chat (fault-tolerant parsing)
curl -s -X POST -H "X-Token: $TOKEN" -H "Content-Type: application/json" \
     --data-binary @plan.json http://<phone-ip>:8931/import
```

3. Pushed tasks **never write directly** — you confirm each import on the phone preview: the agent proposes, you decide.

Typical flows: after discussing a training plan, say "schedule these" and the tasks are in the ring queue by the time you unlock the phone; at a weekly review, the agent reads last week's records and reshuffles the coming week. Full endpoint list: `util/ControlServer.kt`.

## Requirements

| Item | Requirement |
| --- | --- |
| OS | **Android 8.0+** (minSdk 26) |
| Tested device | **Xiaomi 15 (HyperOS 2 / Android 15)** — the only device tested so far |
| Other devices | Should work, but ROM background policies vary widely; unverified |
| Storage | APK ~10 MB; all data stays on device |

## Core features

- **Prompt + re-check two-stage reminders**: the prompt says "go do it", the re-check verifies the result. The task only counts as done when both pass silently
- **Multi-time tasks**: several fixed moments per day (e.g. water at 11:25 / 17:25), reminded and confirmed per moment; all moments confirmed = day complete. Interval loops also supported (every 90 minutes)
- **Per-moment offsets**: each moment can have its own start/deadline offsets
- **Checklists and sets**: one moment, several things to do → item checklist; workouts count by set (60 reps ÷ 10 per set = 6 cells)
- **Statutory holidays and makeup workdays**: "workday" follows the official Chinese calendar; rest-day deadlines can differ
- **Weekly / date-based / lunar repeats**: rent-style tasks use "every N months"; open-ended loops never stop
- **Quiet windows**: mute specific date ranges and time spans
- **Statistics**: current streak, longest streak, completion rate, 30-day trend
- **Home-screen widget**: mini timeline of today, one-tap check-in
- **Xiaomi integration**: tasks can be written to the system clock and calendar so a stock alarm still fires even if the OS kills the app
- **Batch import / export**: fault-tolerant JSON parser (field aliases, Chinese/English names); exports round-trip
- **External control (off by default)**: LAN HTTP API for PC-side AI; every write requires on-phone confirmation
- **Automatic cleanup**: expired tasks and records are pruned weekly after 30 days
- **Fully local**: on-device SQLite only — no network, no upload, no analytics, no ads

## Install

Grab `Taktu-v<version>-debug.apk` from [Releases](../../releases) (Android 8.0+).

After installing, **finish the permission checklist first**, or alarms may be late or never fire. The in-app **Environment Check** page shows a red/green status for every item — tap a red one to jump to the setting:

| Permission | Why it's required |
| --- | --- |
| Exact alarms | Off by default on Android 12+; reminders can be late or never fire without it |
| Notifications | Without it, the ring shows nothing |
| Ring notification channel | Keep it "Urgent" so silent mode still rings on alarm volume |
| Lock-screen full-screen intent | Lets the ring page pop over the lock screen (separate grant on Android 14+) |
| Calendar read/write | Only needed for Xiaomi calendar integration |
| Background / battery optimization | Without the whitelist the OS may kill the process and the alarm dies |

On Chinese ROMs (Xiaomi / Huawei / OPPO / vivo etc.) also enable autostart, lock the app in Recents, and remove battery restrictions. The Environment Check page shows your device model and per-item status.

## Usage notes

- New task: name, target count (optional), deadline, prompt lead, re-check delay, repeat rule, checklist/sets
- The ring screen lists **all unfinished tasks** (not only those due at that moment); confirm one by one or finish at once; "Remind later" postpones the whole list by 5 minutes
- Home tabs: Today / Plan (month calendar — flip months to see which days have something) / Done / All / History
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
├── RingTaskActivity.kt        Per-task check-in from the ring screen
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
