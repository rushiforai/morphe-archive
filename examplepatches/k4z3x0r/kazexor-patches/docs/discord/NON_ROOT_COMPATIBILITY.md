# Discord X0R (`com.discord`) — Non-Root Compatibility & Security Guarantees

## 1. Zero-Root Architecture

Discord X0R is engineered from the ground up for **100% non-root stock Android 8.0–15+ (`minSdk 26`, `targetSdk 35`)**:

- **Zero privileged binaries or frameworks:** No `su`, Magisk, KernelSU, LSPosed, Xposed, Frida, or `HiddenApiBypass`.
- **Zero dangerous/intrusive permissions:**
  - No `SYSTEM_ALERT_WINDOW` (Floating X0R pill and OLED night dimmer attach strictly inside Discord's own `Activity` decor view).
  - No `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`, or Accessibility Services.
  - Only `android.permission.USE_BIOMETRIC` is added when the opt-in Biometric App Lock patch is selected.
- **No runtime shell execution:** Zero `Runtime.exec()` or `ProcessBuilder` calls anywhere in `:extensions:discord` or `:patches`.

## 2. Re-Signed APK & Coexistence Notes

| Capability | Behavior on Non-Root Stock Android |
| :--- | :--- |
| **Stock-package install (`com.discord`)** | Installs cleanly when stock Discord is not installed; uses standard Discord account login (email/password/2FA/QR). |
| **Side-by-side Clone (`com.discord.x0r`)** | Renames package, declared permissions, provider authorities, task affinities, and launcher aliases so Discord X0R installs alongside stock Play Store Discord with zero `INSTALL_FAILED_DUPLICATE_PERMISSION` or `INSTALL_FAILED_CONFLICTING_PROVIDER` conflicts. |
| **Passkeys on re-signed APKs** | Android Credential Manager binds Passkeys to the Play Store signing certificate SHA-256; our **Passkey re-sign compatibility hint** patch catches `RP ID cannot be validated` and guides users to password/TOTP/QR sign-in. |
| **`x86_64` Translated Hosts (libhoudini / Chromebooks / Emulators)** | `DiscordSettingsMenuPatch` sets `android:extractNativeLibs="true"` so React Native `SoLoader` loads extracted `arm64-v8a` `.so` libraries via `ApplicationSoSource` cleanly without `DirectApkSoSource` ABI mismatch crashes. |

## 3. Security Hardening (Audited by `security-auditor` & `code-reviewer`)

- **Closed Activity Surface:** `DiscordSettingsActivity` is explicitly `android:exported="false"`, verified on real devices to throw `SecurityException` on external `am start` invocation.
- **Wave G App Lock:** Uses `BIOMETRIC_STRONG`, off-UI-thread PBKDF2-HMAC-SHA256 (100,000 iterations, random salt, constant-time compare), confirm-PIN entry, monotonic `elapsedRealtime` + boot-count cross-reboot lockout persisted synchronously via `.commit()`, floating pill hiding while locked, and automatic dialog dismissal on `onStop()`.
- **Strict Log & Clipboard Redaction:** `DiscordLogger` redacts Discord tokens (`mfa.*`/JWTs), `Authorization: Bearer/Bot/Basic`, `Cookie`/`Set-Cookie`, Discord webhook URLs, JSON secret fields, emails, and query tokens; diagnostic copy marks clipboard data `EXTRA_IS_SENSITIVE`.
- **Safe Export & Symlink-Safe Cache Cleaner:** JSON export opens SAF URIs in `"wt"` (truncate) mode, excludes all PIN/lockout/security keys, and cache cleanup uses `SecureDirectoryStream` / NIO `NOFOLLOW_LINKS` with bounded depth.
