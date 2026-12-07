# Fix Weather & Location overlays

**Patch name:** `Fix Weather & Location overlays` · **Default:** `ON` · **In-App Settings:** `Live` (under **CAPTIONS**)

Restores live Weather temperature/condition badges and Location search overlays that break on re-signed APKs when Firebase App Check / Play Integrity rejects `getMomentOverlayData`.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:**
  - Dalvik: `ReactNativeFirebaseFunctionsModule.httpsCallable` & `httpsCallableFromUrl` -> `LocketOverlayFallback.tryHandleCallable`
  - Hermes HBC v96 (`assets/index.android.bundle`): `androidLocationCaptionRecaptchaEnabled` (`GuardWithRNFBConfig` on `android_location_caption_recaptcha_enabled`)

## How it works

1. **Native Cloud Functions failover (`LocketOverlayFallback`):**
   - On re-signed APKs, Play Integrity / Firebase App Check rejects `getMomentOverlayData` requests, leaving the Weather caption stuck on `--` and preventing Location search from returning results.
   - Intercepts `ReactNativeFirebaseFunctionsModule.httpsCallable` and `httpsCallableFromUrl` before invoking the backend. Non-overlay callables pass straight through untouched.
   - When `getMomentOverlayData` is requested for `weather`, resolves live local weather on a background thread through a 3-provider keyless failover cascade (**MET Norway → wttr.in → Open-Meteo**).
   - When requested for `search_locations` or `location_by_id`, resolves real places via OpenStreetMap (**Photon → Nominatim**) and resolves the React Native `Promise` in Locket's expected schema.
2. **Client-side reCAPTCHA check bypass:**
   - Guards `androidLocationCaptionRecaptchaEnabled` behind `RNFBConfigModule["android_location_caption_recaptcha_enabled"]` so the Location overlay picker does not stall on broken client-side reCAPTCHA attestation.
3. **Runtime toggle:**
   - Live-toggleable in **Locket Patches → CAPTIONS** (defaults **ON**). Turning it off (or enabling **Pause all patches**) restores stock Cloud Function calls immediately.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
