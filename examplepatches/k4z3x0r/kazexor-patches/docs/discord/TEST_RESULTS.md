# Discord X0R (`com.discord`, `356.11 - Stable`) — Real-Device & Static Verification Results

## 1. Static & Build Gates (100% PASS)

| Gate | Command / Tool | Outcome |
| :--- | :--- | :--- |
| Extension JUnit Suite | `.\gradlew.bat :extensions:discord:test` | **PASS** (feature registry, link cleaner, secret redaction, PBKDF2 crypto, GIF candidate filtering) |
| R8 Minification & Sync | `:extensions:discord:minifyReleaseWithR8 :syncExtension` | **PASS** (`extensions/discord.mpe`) |
| Patch Contract & Policy Sync | `.\gradlew.bat :patches:test` (`DiscordExtensionSyncTest` + `ExtensionBridgeVerificationTest`) | **PASS** (`48` patches = `1` base + `47` features, pure-ASCII `bootstrap.js`, zero paid-Nitro / zero ToS-abuse / zero root) |
| Android API & Bundle Build | `:patches:checkAndroidApi :patches:buildAndroid` | **PASS** (`patches-1.60.0.mpp`) |
| Live Patch Config A (Default-33) | `morphe-desktop-2.6.3-all.jar patch --validate` | **PASS** (`applied=32` features + base Hub, `apksigner verify` PASS, `dexdump -c` 5/5 DEX clean, HBC98 `ver=98` SHA-1 footer valid) |
| Live Patch Config C (All-48 Clone) | `morphe-desktop-2.6.3-all.jar patch --exclusive --validate` (all 48 patches) | **PASS** (`applied=47` features + base Hub, `com.discord.x0r`, `apksigner verify` PASS, `dexdump -c` 5/5 DEX clean, HBC98 `ver=98` SHA-1 footer valid) |

- **Official Source XAPK SHA-256 (`356.11 - Stable`, `vc 356011`):** `694c2b8a844aecab24344a15775a6f5405c5fecc3e21f255a413e862278c4876`
- **Patched Config A APK SHA-256:** `e4a5385704a87783c107dac81b5e52eb4790a9af35702df804bacd23924ea043`
- **Patched Config C Clone APK SHA-256:** `2266770d65e65c1eda21f85d5c967013fbf8698a46381fe175e3cb1128e3e61f`

## 2. Dual-Device Real Hardware E2E Results (FIFO-Locked, 0 Fatals / 0 VerifyErrors / 0 ANRs)

| Check | Device 1: `127.0.0.1:16544` Config A (`com.discord`) | Device 1: `127.0.0.1:16544` Config C (`com.discord.x0r`) | Device 2: `49d8c506` Physical ARM64 Config C (`com.discord.x0r`) |
| :--- | :--- | :--- | :--- |
| **Device / OS / Root** | `ASUS_AI2205_A`, Android 12 (SDK 32), `x86_64`, `NO_SU` | `ASUS_AI2205_A`, Android 12 (SDK 32), `x86_64`, `NO_SU` | Physical Xiaomi 12T Pro (`22081212G`), Android 15 (SDK 35), `arm64-v8a` |
| **ART `cmd package compile -m verify`** | **Success** | **Success** | **Success** |
| **`DiscordSettingsActivity` `exported=false`** | **Blocked (`SecurityException`)** | **Blocked (`SecurityException`)** | **Blocked (`SecurityException`)** |
| **Cold Launch (`am start -S -W`)** | **631 ms** (PID `23851`) | **448 ms** (PID `24427`) | **348 ms** (PID `32743`) |
| **Runtime Init (`DiscordX0R`)** | `applied=32, safeMode=false` | `applied=47, safeMode=false` | `applied=47, safeMode=false` |
| **Hermes HBC98 JS Bridge Live Sync** | **Connected & synced (`+1.44s`)** | **Connected & synced (`+1.43s`)** | **Connected & synced (`+0.54s`)** |
| **Aurora X0R v2 Hub Deep Link** | **Visible (`zaxor-discord://settings`)** | **Visible (`zaxor-discord://settings`)** | **Visible (`zaxor-discord://settings`)** |
| **Memory PSS / Frame Timing** | `346.0 MB` (`0.00%` jank, p90 `38ms`) | `357.6 MB` (`0.00%` jank, p90 `61ms`) | `274.1 MB` (p90 `22ms`, p99 `109ms`) |
| **Warm Restart Stability** | **PASS** (PID `24114`) | **PASS** (PID `24715`) | **PASS** (PID `1853`) |
| **Fatals / VerifyErrors / ANRs** | **0** | **0** | **0** |

## 3. Independent Audit Sign-Off

- **Independent `security-auditor` (`de9a4850`):** All critical/high/medium findings fixed and re-verified (`onStop()` lock-screen dialog hide, SAF `"wt"` truncate mode, cross-reboot `.commit()` PIN lockout persistence, off-UI-thread PBKDF2 + Confirm-PIN, floating pill hide while locked, `SecureDirectoryStream` cache cleaner, `DiscordLogger` Bearer/Bot/Cookie/Webhook/JSON redaction, `DiscordSettings` security-key exclusion from JS config, `attachBaseContext` pre-`SentryInitProvider` init).
- **Independent `code-reviewer` (`81f96047`):** All critical/high/medium findings fixed and re-verified (`bootstrap.js` pure ES5 Snowflake arithmetic without BigInt syntax, `Object.create(null)` maps, `WeakSet` quiet-reply tracking, `safeWrap` for getter-only exports, `MESSAGE_UPDATE` + `editMessage` + `LOGOUT` hooks, 5-chunk/750ms split cap, `fix_social_embeds` opt-in & code-block-aware, `DiscordHbcEngine` 24-bit `word0 and 0xffffff` mask + `r10..r16` clear + atomic temp-file swap, `FastImageViewManager.onAfterUpdateTransaction` pre-return hook + live toggle/candidate filter, `AuroraGraphics.makeGlassCard(..., 0)` accent parameter fix, `Double-back exit` wired to `MainActivity.onBackPressed()`).
