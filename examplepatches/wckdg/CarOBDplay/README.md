# CarOBDplay · TurboReady

Engine warm-up and turbo-cooldown monitor for a **BMW E92 330d xDrive (N57D30A, 2010 LCI, D-CAN)**,
works with any OBD2 car and an ELM327-compatible adapter.

**v2.0 = phone mode.** TurboReady runs on the phone, reads the car over Bluetooth LE (or Classic) and
shares the state with the **patched YT Music**, which adds it to the song subtitle on the Android Auto
media card (`🟢 85 °C PUSH · Artist`, during cooldown `🔵 TURBO 45 s · 93 °C · Artist`), and an engine panel (temperature ring, countdown, oil · coolant · boost) in place of the song picture during warm-up and cooldown, with a button to switch. The Android Auto player itself stays exactly as it is.
The head-unit features of v1.x (floating badge, split-screen dashboard) are still there, off by default.

![screenshots](docs/screenshots-1.1.png)

## Phase 1: phone app (this repo)
- **OBD:** BLE first (auto-detects the serial characteristics of Vgate iCar Pro BLE, OBDLink CX, vLinker and FFE0/FFF0/18F0 clones), Classic SPP as fallback. *Auto* mode picks the right one per adapter.
  - Never scans in the background and never cancels discovery, so it leaves other Bluetooth/Wi-Fi links (ZLink / wireless Android Auto) alone.
- **Auto-start without touching the phone:** link the adapter once (*OBD adapter → Auto-start when the adapter turns on*). Android then watches for it and starts TurboReady when the ignition powers the adapter. Needs Android 12+.
- **States:** 🔴 EASY < 60 °C · 🟠 ALMOST 60–80 °C · 🟢 PUSH ≥ 80 °C (oil; coolant has its own thresholds) · 🔵 turbo cooldown 30–90 s after hard driving · "SAFE TO SWITCH OFF". English by default, Slovak words (JEMNE / SKORO / ŠLIAP) optional in settings.
- **Sharing:** ContentProvider + permission-protected broadcast, documented in [docs/DATA_CONTRACT.md](docs/DATA_CONTRACT.md).
- **TurboReady Probe** (`probe/`): a small test app that reads the data exactly like the patch and shows the subtitle preview.

### Install (phone)
1. Copy `TurboReady-2.3.apk` and `TurboReady-Probe.apk` to the phone (or use `adb install`). **Install TurboReady first**, then the Probe and later the patched YT Music: the permission is only granted to apps installed after TurboReady.
2. Open TurboReady → ⚙ → **Permissions**: *Nearby devices*, *Notifications*, **Unrestricted battery** (important on Nothing OS).
3. **OBD adapter**: keep *Auto*, tap **Select** (BLE adapters appear without pairing), then turn on **Auto-start when the adapter turns on**.
4. Turn on **Running**. Check it with the Probe: it must show `usable: true` and the subtitle text.

ADB, phone connected by USB (USB debugging on):
```
adb install -r TurboReady-2.3.apk
adb install -r TurboReady-Probe.apk
adb logcat -s TurboProbe          # live data as the patch will see it
```

### Troubleshooting
| Problem | Fix |
|---|---|
| Probe: *Permission denied* | TurboReady was installed after the Probe/YT Music. Reinstall the Probe (and later YT Music). |
| Probe: *provider empty* | Service not running: open TurboReady, turn on **Running**. |
| Status stays *Connecting* | Ignition on? BLE adapter: **Select** it again. Classic: pair it in Android Bluetooth settings first. Look at the **Log** section. |
| Stops after a while | Battery → *Unrestricted* for TurboReady. On Nothing OS also turn off battery optimisation for it. |
| Only coolant (H2O) shown | Normal on N57: PID 0x5C isn't supported. Set up the DDE custom command (below) for real oil temperature. |
| Coloured dots show as boxes | Only on Android 9 and older (no emoji 12). Android 10+ and Android Auto on a current phone are fine. |

## Head-unit features (v1.x, optional)
- **Warm-up badge** over every app (navigation, music, split screen). It never takes a window or focus, so you can keep using the maps.
  - Signature style (default): black body, ring fills **red → white**, label **EASY / ALMOST / PUSH**.
  - Traffic-light style: solid red / orange / green.
  - The number is oil temperature (`OIL`), or coolant (`COOL`) if oil isn't available.
- **Turbo cooldown**: watches the last 5 min for hard driving (load > 70 % or rpm > 3500 or speed > 150 km/h, all adjustable). Stop at idle and the badge turns ice-blue and counts down **30–90 s** depending on the load score. At zero you get a vibration and chime and **SAFE TO SWITCH OFF**. Calm drives never trigger it.
- **Pill contents (v1.1)**: pick up to **5** values in any order: main temp, oil, water (coolant), RPM, turbo, load, speed, status. Shown with **icons**, **text** (OIL, RPM, TRB, H2O, KMH) or values only. During a cooldown the turbo value becomes the countdown (added first if it's not in your list).
- **Themes (v1.1)**: Signature, Stealth, M Sport, Alpine (white), Carbon & Gold, Traffic light, or **Custom**: set every colour (body, text, cold, warming, ready, cooldown) from swatches or hex. Optional solid fill. Live preview in settings.
- **Dashboard app (v1.1)**: open TurboReady as a normal app, full screen or **in split screen next to your music player**, and it shows everything (big gauge + oil, water, RPM, turbo, load, speed). While it's on screen the floating pill hides; swipe back to music and the pill returns. The layout adapts to any window size. Optional "keep screen on".
- **Pinch to resize (v1.1)**: two fingers on the pill: spread = bigger, pinch = smaller (32–130 dp). Text, icons and the ring scale together. A long pill never grows wider than the screen.
- **Tap** = details for 5 s · **short hold or move** = drag (snaps to edge, position remembered) · **long hold (1.2 s)** = hide for 10 min.
- Foreground service, autostart on boot / charger / Bluetooth, auto-reconnect when the ignition comes on.
- **Demo mode** with a simulated drive (4.5-minute loop).

## Install (head unit)
1. Copy the APK to the head unit or phone and install it (allow "unknown sources"). Installing over 1.0 keeps your settings.
2. Open TurboReady → **Permissions**: allow *Display over other apps*, *Nearby devices / Location*, *Notifications*, *Unrestricted battery*.
3. Pair the ELM327 in Android Bluetooth settings (PIN `1234` or `0000`). BLE adapters (Vgate iCar Pro BLE) don't need pairing.
4. **OBD adapter → Select** → pick it. Protocol `6` = CAN 500 kbit, correct for E9x (D-CAN).
5. Turn on **Running**. Done: from now on it starts by itself.

Head units (FYT/TS10/PX5…) often only sleep. The service keeps running and reconnects when you start the car. If your unit has an *Autostart* whitelist, add TurboReady to it.

## BMW oil temperature (custom command)
Standard PID `5C` (oil temp) is usually **not** supported by the BMW DDE. The app detects this and falls back to coolant (`05`) automatically.
To get real oil temperature, enter the manufacturer request in **Custom oil temperature command** (the same fields as a Car Scanner custom PID):

| Field | BMW D-CAN typical value | Meaning |
|---|---|---|
| Header (ATSH) | `6F1` | BMW tester address |
| Ext. addr (ATCEA) | `12` | DDE (engine ECU) |
| Rx filter (ATCRA) | `612` | DDE response ID |
| Request | `22xxxx` | the DID for oil temperature, taken from Car Scanner / forum |
| Formula | e.g. `A-40` | A, B, C… = bytes after `62xxxx` |

Press **Test**. It shows the value and the raw answer. Use the **Adapter terminal** to try requests by hand, and **Diagnostic log → Verbose → Export/Share** to keep the raw traffic.
Note: `ATCEA` needs a genuine ELM327 v1.4b+/v2.x or an OBDLink. Cheap "v1.5" clones often answer `?` (the app tells you so).

## Build
```
./gradlew testDebugUnitTest assembleDebug     # needs Android SDK 35, JDK 17+
./gradlew connectedDebugAndroidTest           # pinch-resize test on a device/emulator
./gradlew :probe:assembleDebug                # TurboReady Probe
```
Kotlin, Jetpack Compose (settings), plain Views for the overlay (light, no lifecycle needed), coroutines.

| Path | Purpose |
|---|---|
| `core/` | pure logic: ELM parser, formula evaluator, cooldown score, demo simulator (unit-tested) |
| `obd/` | SPP + BLE transports, `Elm327` client (init, PIDs, custom command) |
| `engine/TurboEngine.kt` | connection loop, polling, reconnect, state |
| `overlay/` | floating badge (pinch resize, pill cells), details panel, `BadgeModels` (what the pill shows) |
| `service/` | foreground service, boot receiver, alerts |
| `ui/` | dashboard (split-screen aware) + settings (Compose), companion-device link |
| `share/` | `StatePublisher` (broadcast) + `StateProvider` (ContentProvider) |
| `shared/contract/` | public data contract + subtitle format, shared with the Probe and the YT Music patch |
| `probe/` | TurboReady Probe test consumer |
