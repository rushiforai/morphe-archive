# Facebook X0R (`com.facebook.katana`) — Non-Root Compatibility & Security Guarantees

## 1. Zero-Root Architecture

Facebook X0R runs **100% non-root on stock Android 8.0–15+ (`minSdk 26`, `targetSdk 35`)**:
- **Zero root/hooking dependencies:** No `su`, Magisk, KernelSU, LSPosed, Xposed, Frida, or `HiddenApiBypass`.
- **Zero intrusive permissions:** No `SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`, or Accessibility Services. Only `android.permission.USE_BIOMETRIC` is added when the opt-in Biometric App Lock patch is selected.
- **Zero shell execution:** No `Runtime.exec` or `ProcessBuilder` calls anywhere in `:extensions:facebook` or `:patches`.

## 2. Coexistence With Preinstalled Stock Facebook & Meta Apps

- **Stock Facebook Preinstalled Devices (Xiaomi/Samsung/OnePlus):** Enable **Install beside stock Facebook (Clone)** (`com.facebook.katana.x0r`). Facebook X0R automatically renames all 2 shared Meta permissions (`app.zaxor.facebook.*`), all 5 `com.facebook.katana.*` permissions, all 31 provider authorities, task affinities, push categories, launcher labels, AND DEX provider authority string literals (`FacebookHooks.remapOwnAuthority`) so `com.facebook.katana.x0r` installs and launches cleanly right alongside preinstalled stock Facebook (`589.0.0.100.55`) with zero `INSTALL_FAILED_DUPLICATE_PERMISSION`, zero `INSTALL_FAILED_CONFLICTING_PROVIDER`, and zero cross-app provider `SecurityException`!
- **Messenger / Facebook Lite Coexistence:** Even in stock-package builds, **Coexist with Meta apps & restore trust** is ON by default so stock Play Store Messenger and Facebook Lite continue installing and updating cleanly alongside Facebook X0R.
- **Re-signed Self-Trust Restoration:** `FacebookHooks.originalSignersIfOwn(PackageInfo)` checks `Process.myUid()` and returns Facebook's original certificate strictly for our own process so profiles, posts, photos, and Settings pages open normally on non-root re-signed builds.

## 3. Security Hardening

- **Closed Settings Activity & Non-`BROWSABLE` Deep Link:** `FacebookSettingsActivity` is `android:exported="false"` (verified on physical Android 15 hardware `49d8c506` to throw `SecurityException` when invoked externally), and `zaxor-facebook://settings` omits `CATEGORY_BROWSABLE` so malicious web pages cannot trigger it.
- **Wave G App Lock:** API 30+ `BIOMETRIC_STRONG` + PBKDF2-HMAC-SHA256 (`100,000` iterations, async off-UI hashing, `char[]` zeroing, `Settings.Global.BOOT_COUNT` tamper-proof cross-reboot lockout) + `1000dp` opaque cover + Back trap + A11y sibling hiding + `AuroraComponents.dismissAllForActivity` sweep + `onStop()` modal dismissal + floating pill hiding while locked.
- **Strict Secret Redaction:** `FacebookLogger` redacts Meta `EAA*`/`IGQV`/`IGAA` tokens, `Authorization:`/`Cookie:`/`Set-Cookie:` headers, JSON-quoted secrets, `c_user`/`xs`/`datr`/`fr`/`sb`/`dbln`/`i_user`/`fb_dtsg`, JWTs, URL credentials, emails, and `file://`/`content://` URIs.
- **Bidirectional `FLAG_SECURE` Safety:** `AllowScreenshots` excludes the entire `Lapp/zaxor/` prefix (including `AuroraComponents`) and uses 1-for-1 `setLayoutParamsFlags` replacement, ensuring Facebook's screens can be captured when opted-in while your own X0R Recents Shield and App Lock overlays remain strictly protected.
- **Own-UID-Only Self-Trust (`isOwnPackage`):** `originalSignersIfOwn` and `fbnsSignersOf` fail closed on `packageName` AND `Process.myUid()` — never spoofing foreign `com.facebook.katana` when running as a clone.
