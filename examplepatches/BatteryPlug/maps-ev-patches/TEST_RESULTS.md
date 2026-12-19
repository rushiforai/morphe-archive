# Maps EV — test results

## Test 1 — 13/12/2026, phone, Maps EV v1.0

### Configuration

| Item | Value |
|---|---|
| Phone | Honor, Android 17 |
| Input APK | Google Maps **26.44.06.1006895251**, universal, `nodpi`, original Google signature (stock) |
| Patch bundle | Maps EV **v1.0** (`patches-1.0.mpp` from the [v1.0 release](https://github.com/BatteryPlug/maps-ev-patches/releases/tag/v1.0)) |
| Patches enabled | 9, including **Avenger EV battery bridge**, **Change package name**, **Add microG-RE support**, **Bypass Play Services checks**. *Always two-wheeler on Android Auto*: **off** |
| `token` option | `MapsEVTest2026-token` (test value only — choose your own private token, at least 16 characters) |
| Package name | `org.ungoogled.android.apps.maps.testev` (test package, installed next to other Maps builds) |
| Install | via Shizuku |
| MicroG | microG-RE 7.6.0 |

### Procedure

1. Patch the stock APK with Morphe: select the Maps EV source, enable the patches above, fill `token`, set the package name.
2. Install the patched APK (Shizuku), open it, log in through microG-RE if asked, allow location.
3. Phone: directions screen → three-dot menu → **Auto elettrica** (or long-press the app icon → **Batteria e ricariche**). Type the battery level.
4. Optional, from a computer, the same level as a companion broadcast:

   ```bash
   adb shell am broadcast -a it.jeep.avenger.EV_STATE -p org.ungoogled.android.apps.maps.testev \
     --es token MapsEVTest2026-token --ei battery_wh 10200 --ef soc_pct 20 --es source manual
   adb logcat -s EvBridge          # bridge log: token accepted / ignored, levels, routes
   ```

   (10 200 Wh = 20 % of the 51 kWh default capacity.)
5. Plan a route that needs charging and check the arrival battery, then add a charging stop.

### Results

| Check | Result |
|---|---|
| App starts, location found | OK |
| Dialog "Auto elettrica · v1.0" (battery, trip planner, network) | OK (Italian UI) |
| Start battery | 20 % |
| Route Colico → Milano, 93 km, no stop | **"-12% all'arrivo · Ricarica necessaria"**, "Parti con il 20%" |
| "Aggiungi ricarica" | stop at *Plenitude On The Road Charging Station*, total **1 h 37 min**, **30 % on arrival** |
| Patch report | 15 warnings, all log lines about the car projection filters; no errors |

### Not tested yet

- Android Auto on a real car and on the DHU simulator with this public build.
- Companion app with a private token.
- Other phones / Android versions.
