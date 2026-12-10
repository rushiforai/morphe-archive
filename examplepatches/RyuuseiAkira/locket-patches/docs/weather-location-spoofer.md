# Weather & location overlay spoofer

**Patch name:** `Fix & spoof Weather & Location overlays` *(sub-feature: Weather & location overlay spoofer)* · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Live` (under **CAPTIONS**, launcher under **TOOLS**)

Spoof custom temperature (`-30` to `+50 °C`), WeatherKit condition icons, day/night state, and custom city names inside Locket's live Weather and Location overlays with zero restart.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`LocketOverlayFallback` spoofer branch + `LocketOverlaySpooferDialog`, sharing `fixWeatherLocationOverlaysPatch`'s `ReactNativeFirebaseFunctionsModule` hooks) + Hermes HBC v96 (`OverlaySheet` `fn#55354` in-app Captions picker shortcut)
- **Dependencies:** `fixWeatherLocationOverlaysPatch`

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Default spoof Weather enabled** | `spoofWeatherEnabled` | `true` | Initial state of Weather overlay spoofing when the feature is turned ON |
| **Default spoofed temperature (°C)** | `spoofWeatherTempC` | `22` | Initial Celsius temperature (`-30..50`) shown on spoofed Weather stickers |
| **Default spoofed weather condition** | `spoofWeatherCondition` | `clear` | Initial weather condition icon (`clear`, `partly_cloudy`, `cloudy`, `rain`, `heavy_rain`, `thunderstorm`, `snow`, `fog`) shown on spoofed Weather stickers |
| **Default daytime weather icon** | `spoofWeatherDaylight` | `true` | ON shows daytime sun icons; OFF shows nighttime moon icons |
| **Default spoof Location enabled** | `spoofLocationEnabled` | `false` | Initial state of custom Location search spoofing when the feature is turned ON |

## How it works

1. Shares `fixWeatherLocationOverlaysPatch`'s `ReactNativeFirebaseFunctionsModule.httpsCallable` and `httpsCallableFromUrl` hooks routed into `LocketOverlayFallback`, allowing spoofed weather even when GPS coordinates are unavailable.
2. Hooks `expo.modules.location.records.ReverseGeocodeResponse.<init>(Address)` right before return so swiping onto Locket's live camera Location overlay pill immediately renders your spoofed place (and scrubs real street, postal code, ISO country code, and timezone fields) without requiring a manual search.
3. Open **Akira Patches → TOOLS → Captions & Overlays → Weather & Location spoofer** (`LocketOverlaySpooferDialog`) — or tap the **`📍 Weather & Location`** pill in the **Akira Patches** section at the top of Locket's in-app **Captions** sheet (`VolumeKeyModule.addListener("locket:open:weather")`) — to pick a custom temperature, WeatherKit condition, day/night flag, or custom place name / world city preset live. Starts **OFF** in **Akira Patches → CAPTIONS** (the Captions shortcut remains available whenever the patch is installed and not paused so you can enable & configure spoofing in one tap).

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
