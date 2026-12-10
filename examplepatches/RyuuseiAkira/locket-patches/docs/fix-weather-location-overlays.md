# Fix & spoof Weather & Location overlays

**Patch name:** `Fix & spoof Weather & Location overlays` · **Default:** `ON` · **In-App Settings:** `Live` (under **CAPTIONS**)

Restores live Weather temperature/condition badges and Location search overlays that break on re-signed APKs when Firebase App Check / Play Integrity rejects `getMomentOverlayData`, and includes live Weather & Location overlay spoofing (custom temperature, condition icons, day/night state, and custom city names).

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:**
  - Dalvik: `ReactNativeFirebaseFunctionsModule.httpsCallable` & `httpsCallableFromUrl` -> `LocketOverlayFallback.tryHandleCallable`, plus `ReverseGeocodeResponse.<init>(Address)` -> `LocketOverlayFallback.onReverseGeocodeResponseCreated`
  - Hermes HBC v96 (`assets/index.android.bundle`): `androidLocationCaptionRecaptchaEnabled` (`GuardWithRNFBConfig` on `android_location_caption_recaptcha_enabled`) & `InjectCaptionsPickerShortcuts`

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Default spoof Weather enabled** | `spoofWeatherEnabled` | `true` | Initial state of Weather overlay spoofing when the spoofer toggle is ON |
| **Default spoofed temperature (°C)** | `spoofWeatherTempC` | `22` | Initial Celsius temperature (`-30..50`) shown on spoofed Weather stickers |
| **Default spoofed weather condition** | `spoofWeatherCondition` | `clear` | Initial weather condition icon (`clear`, `partly_cloudy`, `cloudy`, `rain`, `heavy_rain`, `thunderstorm`, `snow`, `fog`) |
| **Default daytime weather icon** | `spoofWeatherDaylight` | `true` | ON shows daytime sun icons; OFF shows nighttime moon icons |
| **Default spoof Location enabled** | `spoofLocationEnabled` | `false` | Initial state of custom Location search spoofing when the spoofer toggle is ON |

## How it works

1. **Native Cloud Functions failover (`LocketOverlayFallback`):**
   - On re-signed APKs, Play Integrity / Firebase App Check rejects `getMomentOverlayData` requests, leaving the Weather caption stuck on `--` and preventing Location search from returning results.
   - Intercepts `ReactNativeFirebaseFunctionsModule.httpsCallable` and `httpsCallableFromUrl` before invoking the backend. Non-overlay callables pass straight through untouched.
   - When `getMomentOverlayData` is requested for `weather`, resolves live local weather on a background thread through a 3-provider keyless failover cascade (**MET Norway → wttr.in → Open-Meteo**).
   - When requested for `search_locations` or `location_by_id`, resolves real places via OpenStreetMap (**Photon → Nominatim**) and resolves the React Native `Promise` in Locket's expected schema.
2. **Client-side reCAPTCHA check bypass:**
   - Guards `androidLocationCaptionRecaptchaEnabled` behind `RNFBConfigModule["android_location_caption_recaptcha_enabled"]` so the Location overlay picker does not stall on broken client-side reCAPTCHA attestation.
3. **Runtime toggle:**
   - Live-toggleable in **Akira Patches → CAPTIONS** (defaults **ON**). Turning it off (or enabling **Pause all patches**) restores stock Cloud Function calls immediately.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
