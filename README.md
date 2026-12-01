# Taktu（任务提醒）

> 一个「到点不响，除非你真的没做」的安卓任务提醒 App。

以「单杠抬腿 60 次」为例：截止 20:00，催促提前 30 分钟，复查延后 2 小时。
App 会在 **19:30** 先来查岗 —— 做了就一声不响，没做才响铃；**22:00** 再查一次，
还没做就再响一次。可以设成每天重复。

## 为什么是 Taktu

**1. 查岗式提醒，不信你自己汇报**
普通待办软件是「你说了算」：点一下就算完成。Taktu 反过来 —— 到点先来查，
没做才响铃，之后还复查一次。催促 → 截止 → 复查三段式，适合锻炼、打卡、
缴费这类「不做会真的有后果」的事。

**2. 到点必响，四重防护**
精确闹钟（`setAlarmClock`）+ 前台服务 + 电池白名单引导 + 小米系统闹钟 / 日历
兜底联动，闹钟排期一次排满 30 天。锁屏时全屏弹出响铃页，静音模式保底震动。

**3. 认得法定节假日**
按国务院公布的放假安排判定：放假的工作日不提醒，调休补班的周末照常提醒。
休息日还可以单独设一个截止时间，催促 / 复查自动跟着倒推。

**4. 纯本地，零联网**
任务和打卡记录全在本机 SQLite，不上传、无统计 SDK、无广告、无账号。
代码开源，可自行审计。

**5. AI 可以直接帮你安排任务**
局域网 HTTP 接口（默认关闭、token 鉴权）+ 容错的 JSON 批量导入 ——
把训练计划丢给 AI 生成 JSON，一键灌进手机。数据不经过任何云端。

**6. 为长期使用设计**
今天 / 计划 / 已完成 / 全部 / 历史五个页签，计划页是可翻月的日历；
统计页有连续打卡、完成率与趋势；桌面小组件显示当日时间轴，直接打卡。

**7. 认真做过的细节**
任务按标签分组可折叠；每组次数的进度条天然吸附整数组（60 次 / 每组 10 次 =
6 格，不会记成 3.7 组）；朱雀仿宋全局字体；Material 3 深浅双主题；
响铃页按钮只「知道了」不记完成，完成只能靠真的打卡。

---

On Chinese ROMs (Xiaomi / Huawei / OPPO / vivo etc.) also enable autostart, lock the app in Recents, and remove battery restrictions. The Environment Check page shows your device model and per-item status.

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
cd TaskAlarm
./gradlew.bat assembleDebug testDebugUnitTest
```

Output lands in `app/build/outputs/apk/debug/`.

## Project layout (key files)

```
app/src/main/java/com/norbury/taskalarm/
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
