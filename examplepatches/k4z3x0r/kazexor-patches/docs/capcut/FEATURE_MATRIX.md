# CapCut X0R (`com.lemon.lvoverseas`) — Feature Parity & Original Innovation Matrix

> **Verified Stock Target:** `com.lemon.lvoverseas` `20.5.0` (`versionCode 20501600`, `minSdkVersion 23`, `targetSdkVersion 36`, SHA-256 signing cert `6f33fd446f6e83a767d4fff9c19cecf76059814ea6a7ea71df1d0def2d75db31`)  
> **Non-Root Architecture:** 100% Non-Root Morphe Patch Suite · **44 Policy-Clean Patches** · Zero R8 single-letter hardcodes · Zero `libluster.so` native-method crashes · Aurora X0R v3.5 Global Premium (53 locales + 4 RTL) + Unified Support Center

| Feature / Capability | Upstream Source(s) | Technical Approach in CapCut X0R | Disposition |
| :--- | :--- | :--- | :--- |
| Aurora X0R v3.5 Settings Hub & Deep Link | Original (Zaxor) | `CapCutSettingsActivity` (`exported="false"`), `zaxor-capcut://settings`, `CapCutSettingsDialog` with 5-Mode Theme Studio, 53 Global Languages (4 RTL), Support Center (TXT/JSON/ZIP + Error History + Safe Recovery) | **NEW FEATURE** |
| Floating X0R quick-access pill | Original (Zaxor) | In-window Activity decor pill (zero `SYSTEM_ALERT_WINDOW`), draggable, auto-hidden when AppLock active | **NEW FEATURE** |
| Remove extra language assets | `kveld9/kveld-extra-morphe-patches` | Clean APK resource pruning via Morphe `listApkEntries` + `resourceFile` while preserving user locale + English fallback | **ADOPT & IMPROVE** |
| Remove unused native ad crash library | `kveld9/kveld-extra-morphe-patches` | Drops `libnpth_dumper.so` / unused ad-crash native payloads cleanly without touching video codecs or `libluster.so` | **ADOPT & IMPROVE** |
| Use alternate API endpoints (v2-boot) | `kveld9/kveld-extra-morphe-patches` | Safe string-literal endpoint rerouting with user toggle (no DRM/billing/license tampering) | **ADOPT** |
| Allow functional network hosts | `kveld9/kveld-extra-morphe-patches` | Preserves essential media/export/account hosts while blocking pure telemetry endpoints | **ADOPT & IMPROVE** |
| VPN & proxy compatibility | `kveld9/kveld-extra-morphe-patches` | Clears overly aggressive VPN-detection UI nags cleanly via non-native DEX hooks | **ADOPT** |
| Block telemetry & trackers | `kveld9/kveld-extra-morphe-patches` / Original | Runtime-gated tracker/analytics sink neutering (`CapCutPrivacyBridge`) without breaking project sync | **ADOPT & IMPROVE** |
| Suppress cold-start & export login nags | `kveld9/kveld-extra-morphe-patches` / Original | Dismisses intrusive login wall prompts on local-only editing flows without bypassing account auth | **ADOPT & IMPROVE** |
| Hide startup splash ads | `kveld9/kveld-extra-morphe-patches` / `durgesh0505/chiggi_morphe_patches` | Skips cold-start promotional splash overlays cleanly | **MERGE & IMPROVE** |
| Suppress forced update popups | `kveld9/kveld-extra-morphe-patches` / `durgesh0505/chiggi_morphe_patches` | Suppresses forced upgrade banners while keeping user-initiated updates possible | **MERGE & IMPROVE** |
| Disable Play Store auto-updates | `kveld9/kveld-extra-morphe-patches` / Original | Manifest versionCode pin (`2147483647`) preventing silent Play overwrites | **ADOPT** |
| Change package name (Side-by-side install) | Original (Zaxor) | Full manifest package/authority/permission rewrite (`com.lemon.lvoverseas.x0r`) for coexistence beside stock CapCut | **NEW FEATURE** |
| Custom launcher app name | Original (Zaxor) | Customizes launcher label cleanly without breaking `@string` lookups | **NEW FEATURE** |
| Keep screen on in editor | Original (Zaxor) | Owned `FLAG_KEEP_SCREEN_ON` lifecycle management on editor activities | **NEW FEATURE** |
| Export wake-lock & completion chime | Original (Zaxor) | Keeps screen awake during active rendering and plays audible chime on export completion | **NEW FEATURE** |
| Pre-export low-storage safety guard | Original (Zaxor) | Checks `StatFs` free space before long renders to prevent corrupt half-written exports | **NEW FEATURE** |
| Thermal throttling monitor during export | Original (Zaxor) | API 29+ `PowerManager.getCurrentThermalStatus()` warning banner during heavy exports | **NEW FEATURE** |
| Accidental-exit editor back guard | Original (Zaxor) | Double-back guard in editing screens (Predictive Back API 33+ compatible) | **NEW FEATURE** |
| Edit session timer & eye-rest reminder | Original (Zaxor) | Configurable 20-20-20 editing session timer & unobtrusive break banner | **NEW FEATURE** |
| Framing & social safe-zone grid overlay | Original (Zaxor) | In-window 9:16 TikTok/Reels/Shorts & rule-of-thirds safe-zone reticle overlay | **NEW FEATURE** |
| AMOLED pure black editor canvas | Original (Zaxor) | True `#000000` OLED-friendly background canvas option for reduced power draw | **NEW FEATURE** |
| Color-grading safe OLED night dimmer | Original (Zaxor) | Toggleable warm/night dimmer that auto-pauses during color-grading previews | **NEW FEATURE** |
| 120Hz / adaptive high refresh rate | Original (Zaxor) | Requests high-refresh `Display.Mode` for smooth timeline scrubbing | **NEW FEATURE** |
| Outdoor preview brightness boost | Original (Zaxor) | Temporarily boosts editor window brightness for outdoor shoots, restored on pause | **NEW FEATURE** |
| Editor orientation & landscape lock | Original (Zaxor) | Optional landscape timeline lock with clean teardown | **NEW FEATURE** |
| Default startup tab (Projects / Edit) | Original (Zaxor) | Opens directly to local Projects workspace instead of marketing templates | **NEW FEATURE** |
| Clean Home badges & red dots | Original (Zaxor) | Suppresses distracting red notification badges on local editor tabs | **NEW FEATURE** |
| Disable haptic feedback | Original (Zaxor) | Silences repetitive timeline snap haptics for quieter/battery-friendly editing | **NEW FEATURE** |
| Headphone disconnect auto-pause | Original (Zaxor) | `ACTION_AUDIO_BECOMING_NOISY` (`RECEIVER_NOT_EXPORTED` on API 33+) pauses preview cleanly | **NEW FEATURE** |
| Auto-pause preview on app background | Original (Zaxor) | Stops preview audio cleanly when backgrounding the editor | **NEW FEATURE** |
| Bluetooth A2DP latency awareness badge | Original (Zaxor) | Detects active A2DP route via `AudioManager` and alerts editors to A/V sync offset | **NEW FEATURE** |
| Safe local draft backup & export | Original (Zaxor) | Exports local draft metadata & shot-list bundles safely via SAF without cloud dependencies | **NEW FEATURE** |
| On-device draft metadata inspector | Original (Zaxor) | Displays local project duration, resolution, disk footprint, and modified timestamps | **NEW FEATURE** |
| Draft crash recovery notice | Original (Zaxor) | Surfaces previous-session abnormal exit info (`ApplicationExitInfo` API 30+) on next launch | **NEW FEATURE** |
| Local project notes & shot-list vault | Original (Zaxor) | Persistent per-project notes, B-roll checklist, and edit timestamps inside the Hub | **NEW FEATURE** |
| Granular storage & cache cleaner | Original (Zaxor) | Symlink-safe NIO cleaner targeting temp render caches while strictly protecting user drafts | **NEW FEATURE** |
| Prevent Gallery temp-cache pollution (`.nomedia`) | Original (Zaxor) | Drops `.nomedia` sentinel inside CapCut temp cache directories to keep Android Gallery clean | **NEW FEATURE** |
| Sanitize shared & copied links | Original (Zaxor) | Strips tracking parameters (`utm_*`, `tt_from`, `share_id`) from shared CapCut URLs | **NEW FEATURE** |
| Privacy Recents shield (`FLAG_SECURE`) | Original (Zaxor) | Owned Recents privacy veil protecting unreleased client footage in Task Switcher | **NEW FEATURE** |
| Biometric & PBKDF2 PIN App Lock | Original (Zaxor) | `BIOMETRIC_STRONG` + PBKDF2-HMAC-SHA256 (100k iterations, `java.util.Base64`) + lockout protecting unreleased drafts | **NEW FEATURE** |
| Global crash handler & redacted logs | Original (Zaxor) | Chained `UncaughtExceptionHandler` + `AuroraRedactor` + Support Center TXT/JSON/ZIP export | **NEW FEATURE** |
| Unlock Pro / VIP / Paid Assets / Paid Effects / 4K Entitlements / Watermark Removal / Billing Bypass / Signature Cracking (`libluster` / PGL / CrackingInterceptor / HiddenApiBypass) | `kveld9` / `chiggi` (Pro subset) | Unauthorized entitlement bypass / DRM / license circumvention | **EXCLUDED (Policy)** |
