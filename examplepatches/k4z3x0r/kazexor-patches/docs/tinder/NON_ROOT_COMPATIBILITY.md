# Tinder X0R — Non-Root Compatibility & Security Guarantees (`NON_ROOT_COMPATIBILITY.md`)

> **Compliance Status:** **VERIFIED 100% NON-ROOT PRODUCTION**  
> **Enforced Automatically By:** `TinderExtensionSyncTest.kt` (CI static scan), AnimalSniffer Android API 26 (`0` violations), independent `security-auditor` Pass 2 (**PASS** — `0C / 0H / 0M / 0 Non-Root`), and genuine unrooted Android 12 (`127.0.0.1:16544`, `SU=NO_SU`) + unprivileged Android 15 (`49d8c506`, side-by-side Clone via plain `adb install -r` with zero `-g` / zero root).

---

## 1. Forbidden Root / Privileged Dependencies (Verified Zero)

| Forbidden Capability | Status in Tinder X0R | Verification Method |
| :--- | :---: | :--- |
| `su`, Magisk, KernelSU, APatch | **ABSENT (`0`)** | Static regex CI test + Security Auditor sweep |
| Xposed, LSPosed, EdXposed, Zygisk | **ABSENT (`0`)** | Static regex CI test + Security Auditor sweep |
| `hiddenapibypass` / private framework reflection | **ABSENT (`0`)** | Static regex CI test + AnimalSniffer API 26 |
| `Runtime.exec` / `ProcessBuilder` | **ABSENT (`0`)** | Static regex CI test + Security Auditor sweep |
| `SYSTEM_ALERT_WINDOW` (Draw over other apps) | **ABSENT (`0`)** | Floating `X0R` pill & OLED dimmer attach strictly to Tinder's own Activity `DecorView` |
| `WRITE_SETTINGS` | **ABSENT (`0`)** | Brightness/dimmer uses per-window overlay & `WindowManager.LayoutParams` |
| `QUERY_ALL_PACKAGES` | **ABSENT (`0`)** | Manifest audit |
| `MANAGE_EXTERNAL_STORAGE` / Legacy Storage | **ABSENT (`0`)** | JSON file export/import uses zero-permission Android SAF (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`) |
| `adb install -g` / Privileged install flags | **NOT REQUIRED** | Installed with plain unprivileged `adb install -r` on HyperOS Android 15 & Android 12 (`SU=NO_SU`) |

---

## 2. Hardened Runtime Security Architecture

1. **Zero Exported Attack Surface:** `TinderSettingsActivity` is explicitly `android:exported="false"`. The `zaxor-tinder://settings` deep link uses `CATEGORY_DEFAULT` without `CATEGORY_BROWSABLE` (cannot be triggered by external web browsers) and routes through `LaunchActivity` → internal intent handoff.
2. **Fail-Closed Biometric & PBKDF2 PIN App Lock (`TinderAppLock.java`):**
   - Salted `PBKDF2WithHmacSHA256` (`100,000` iterations, 16-byte `SecureRandom` salt, constant-time `MessageDigest.isEqual`).
   - 5-attempt exponential lockout (`30s` → `15m`) tracked with monotonic `SystemClock.elapsedRealtime()` + `Settings.Global.BOOT_COUNT` (tamper-resistant against wall-clock rollback; strictly clamped to `[0, 15m]`).
   - Opaque `#0A0A0E` veil + `dispatchKeyEvent` Back trap + Android 13+ `PRIORITY_OVERLAY` `OnBackInvokedCallback` (`moveTaskToBack(true)`).
   - Automatic dismissal of all tracked child modal dialogs (`TRACKED_DIALOGS`) on background/lock; async PBKDF2 completion checks `activePinDialog.get() == dialog && dialog.isShowing()`; `synchronized` PIN mutations; SAF export/import gated behind unlock via chained `pendingSafRequestCode`/`pendingSafUri`.
   - **Immune to `Master Pause` and CrashGuard Safe Mode.**
3. **Strict Positive Allowlist JSON Backup (`TinderSettings.java`):**
   - Excludes `BIOMETRIC_APP_LOCK`, `PRIVACY_RECENTS_SHIELD`, `KEY_PIN_HASH`, `KEY_PIN_SALT`, `KEY_PIN_ATTEMPTS`, lockout timestamps, and `KEY_LOCK_TIMEOUT_SEC` from both export and import.
   - Enforces `64 KB` payload cap (`MAX_JSON_CHARS = 65536`, aligned with SAF `MAX_JSON_BYTES`), `128`-key cap, strict `JSONObject` `"features"` check, and strict `Integer` dimmer validation.
   - Clipboard writes attach `ClipDescription.EXTRA_IS_SENSITIVE = true` (`android.content.extra.IS_SENSITIVE`, API 24+).
4. **Symlink-Safe NIO Cache Cleaner (`TinderWindowController.java`):**
   - Resolves `Path.toRealPath()` against canonical app cache roots (`getCacheDir()` / `getExternalCacheDir()`), validates `startsWith(canonicalRoot)`, iterates via `Files.newDirectoryStream` with `BasicFileAttributes(LinkOption.NOFOLLOW_LINKS)` so symlinks are deleted directly without traversal, and executes off the UI thread.
5. **Own-Package UID-Isolated Signature Spoofing (`TinderSignature.java`):**
   - `ownPackageName` defaults to `null` (never hardcoded `"com.tinder"`), initialized at index 0 of `Application.onCreate()`.
   - Enforces strict `if (ai != null && ai.uid > 0) return ai.uid == Process.myUid()` with zero fallthrough, guaranteeing side-by-side clones (`com.tinder.x0r`) never spoof stock `com.tinder` or `com.google.android.gms` / `com.android.vending`.
6. **Secret & PII Redaction (`TinderLogger.java`):**
   - Automatically scrubs JWTs, HTTP & JSON-quoted `Authorization: Bearer/Basic/Token`, `Cookie`/`Set-Cookie`, secret key-value fields (`x-auth-token`, `access_token`, `refresh_token`, `otp`, `phone_number`, etc.), email addresses, and E.164/formatted phone numbers while preserving app version strings (`17.45.0`) and timestamps (`HH:mm:ss`).
