# Full-Speed Background Network Engine

> Opt-in Morphe Settings section that prevents Android from throttling Google Photos uploads and downloads when the app is unfocused or the screen is off, with one-tap Timed Boost (1h / 3h), a broadcast Stop Boost notification action, a configurable time-window schedule, and safety guards. Ships in v1.0.0 (v2 enhancements in v1.1.0). Default: OFF.

## Problem

When Google Photos leaves the foreground or the screen turns off, Android demotes the process out of foreground priority, engages App Standby / Doze network restrictions, and puts the Wi-Fi radio into Power Save Mode (PSM). Uploads and bulk downloads slow to a crawl unless the user leaves Google Photos open on screen.

## UX inside Morphe Settings

New section **Network & Transfer Speed**, placed directly after **Backup & Storage**, plus a live overview chip (`Speed: Stock` / `Speed: Full Active` / `Speed: 23:00 – 07:00`).

| Row | Type | Plain-language label | Subtitle | Default |
|---|---|---|---|---|
| 1 | switch | **Full-Speed Background Network** | Prevents Android background throttling so uploads & downloads stay fast when unfocused | OFF |
| 2 | action | **Speed Schedule & Guards** | Shows live schedule/guard summary; opens M3 config sheet | OFF |

Inside **Speed Schedule & Guards** (`FullSpeedNetworkScreen`):
- **Live Status Card**: Active / Timed Boost / Standby / Thermal Pause / Off, live + peak UID kernel `TrafficStats` transfer counters (`↑ / ↓`), active duration, and Android Battery Optimization exemption status.
- **One-Tap Timed Boost (`Boost 1h` / `Boost 3h`)**: Starts an immediate timed boost session with an automatic `AlarmManager` shutoff alarm and clears cleanly on expiry or via the notification's **"Stop Boost"** broadcast action (`FullSpeedScheduleReceiver`).
- **Schedule Time Window** switch + native `TimePickerDialog` **Start Time** and **End Time** selectors (supports same-day windows, overnight wrap-around windows like `23:00 – 07:00`, and 24-hour windows).
- **Quick Presets**: `Overnight 23:00–07:00`, `Evening 20:00–02:00`, `Workday 09:00–17:00`, `All Day (Always)`.
- **Wi-Fi Only Guard** (default ON): only engages boost on Wi-Fi / Ethernet.
- **Charging Only Guard** (default OFF): optionally restricts boost to when plugged into power.
- **High-Perf Wi-Fi & CPU WakeLock** (default ON): acquires `WIFI_MODE_FULL_LOW_LATENCY` (API 29+) / `WIFI_MODE_FULL_HIGH_PERF` + bounded `PARTIAL_WAKE_LOCK`.
- **Battery Optimization Settings** shortcut: checks `PowerManager.isIgnoringBatteryOptimizations` and opens Android's standard battery optimization settings screen.

## Implementation & Safety

- `FullSpeedSchedule`: pure Java schedule & policy evaluator (unit-tested in `tests/ultimate/UltimateFeaturesTest.java`).
- `FullSpeedNetworkManager`: manages preferences (`morphe_settings`), reconciles service & `AlarmManager` schedule boundary alarms, and reports live `TrafficStats` counters.
- `FullSpeedNetworkService`: non-exported foreground `dataSync` service registered in `AndroidManifest.xml` by `SharedExtensionPatch.kt`. Monitors connectivity/power changes, thermal state via `ThermalGovernor` (automatically releases WakeLocks if battery ≥ 46 °C or OS thermal status is critical), and stops cleanly the moment the schedule window ends or any guard becomes unmet.
- `FullSpeedScheduleReceiver`: non-exported `BroadcastReceiver` waking at window boundaries.
- **Stock-first contract**: when master switch is OFF (default), `FullSpeedNetworkManager.init` returns immediately without starting any service, scheduling any alarm, or acquiring any lock.
