# Netflix X0R — Non-Root Compatibility & Security Audit

- **Production Root Requirement:** **NONE (0%)**. Works on ordinary, non-rooted Android devices (no Magisk, KernelSU, APatch, LSPosed, Xposed, ADB, or unlocked bootloader).
- **Tamper Resilience Without Root:** `BypassTamperProtectionPatch` bundles `arm64-v8a/libnfkill.so` directly inside the patched APK and loads it in `Application.attachBaseContext()` so re-signed builds start cleanly while keeping Widevine L1 intact.
- **API Safety:** All Kotlin patches pass `:patches:checkAndroidApi` (AnimalSniffer Android API 26). Extension code targets `minSdk = 28` (matching Netflix's `minSdk = 28`) and guards API 29+ (`BiometricPrompt` device credential) and API 30+ (`BiometricManager.Authenticators`, `Activity.getDisplay()`) with `Build.VERSION.SDK_INT` checks.
- **Permissions Audit:** Zero privileged permissions (`SYSTEM_ALERT_WINDOW`, `QUERY_ALL_PACKAGES`, `WRITE_SETTINGS`, `MANAGE_EXTERNAL_STORAGE`). `BlockTelemetryPatch` actively *removes* `AD_ID` and `BIND_GET_INSTALL_REFERRER_SERVICE`.
- **Credential Hygiene:** `NetflixSettings.exportJson()` explicitly excludes `nf_proxy_user`, `nf_proxy_pass`, and ephemeral `nf_sleep_timer_end_ms` (verified by unit test `NetflixExtensionTest`).
- **DRM / Auth Integrity:** Zero hooks touch `MediaDrm`, Widevine license provisioning, login credentials, or billing flows. `AllowScreenshotsPatch` only clears window-level `FLAG_SECURE` on UI windows; hardware-protected video surfaces remain governed by the OS.
