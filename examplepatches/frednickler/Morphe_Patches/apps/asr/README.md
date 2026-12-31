# ASR Voice Recorder (`com.nll.asr`)

## Target Info
- **Package**: `com.nll.asr`
- **Target Version**: `555-arm64-v8a` (versionCode `10555`)
- **Bundle Type**: Standalone `.apk` (`arm64-v8a`)

## How the Patch Works
1. **Pro & Ad-Free Unlock (`UnlockProFingerprint`)**:
   Matches ASR's central entitlement resolver (`Lds0;.a(ContextWrapper)Lrw8;` in v555) via unobfuscated SKU/license strings (`"asr_life_time_premium"`, `"asr_subscription_annual_premium"`, `"com.nll.asr.license"`), extracts the `ProStatus(isSubscription)` class (`Lqw8;`) dynamically, and returns `new Lqw8(false)` (**Lifetime Pro**, which also disables all ads).
2. **Integrity / Tamper Bypass (`IntegrityCheckFingerprint`)**:
   Short-circuits `Lvk6;.m` (matched via `"appIntegrityFailed!!!"`) so re-signing the APK never triggers `TemperedActivity`.
3. **Telemetry & Ad ID Removal (`asrDisableTelemetryManifestPatch`)**:
   - Removes `AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, and `ACCESS_ADSERVICES_AD_ID` permissions.
   - Disables Firebase Analytics, Crashlytics, Sessions, Performance, and Messaging via `AndroidManifest.xml` metadata and removes their `ComponentDiscoveryService` registrars.
   - Sets `android:extractNativeLibs="true"` via `extractNativeLibsPatch` for 16 KB device compatibility.

*(Note: ASR Voice Recorder does not require email sign-up, login, or registration to record or use Pro features.)*

## Local Patch & Install
```bash
# Drop the .apk into apps/asr/apks/ (or pass --input /path/to/com.nll.asr.apk)
./scripts/patch-app.sh asr --install
```
