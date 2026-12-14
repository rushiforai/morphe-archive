# Messenger X0R — Reverse Engineering & Ecosystem Research (`com.facebook.orca` `589.x` → `590.0.0.61.199` · `151` Modular Patches)

> **Current Production Target:** `com.facebook.orca` **`590.0.0.61.199`** (`151` clean-room modular patches, Aurora X0R v5.1 Spatial Glass Hub). Section 1 below preserves the initial `589.0.0.118.98` baseline anatomy verified during first-principles reverse engineering.

## 1. Target APK Anatomy (Verified Statically)

| Property | Verified Value |
| :--- | :--- |
| Package Name | `com.facebook.orca` |
| Version Name | `589.0.0.118.98` |
| Version Code | `347826165` |
| Min / Target SDK | `minSdk 28` / `targetSdk 37` |
| ABI / DPI | `arm64-v8a` / `nodpi` |
| Stock APK Size | `186,915,162` bytes (178.26 MiB) |
| Stock APK SHA-256 | `8C47C0B71841075E076FBD46998017914DFCDC5472A57FBBDCFECDB1EA4CE97E` |
| Meta Signer SHA-256 (API 33+ v3.1) | `911d604446084ca7f4760b775bfc160fa8702441240a7258645d7a72c4312d27` |
| Meta Signer SHA-256 (Legacy API 24–32) | `e3f9e1e0cf99d0e56a055ba65e241b3399f7cea524326b0cdd6ec1327ed0fdc1` |
| Build Architecture | `messenger_art_dextr_splitarsc_dlstr_noxz_arm64_release_fbsign` — 19 uncompressed root DEX files (`classes.dex`–`classes19.dex`, 176,899 classes) |
| Entry Points | `com.facebook.messenger.app.MessengerApplication`, `com.facebook.common.appcomponentfactory.m4a.M4aAppComponentFactory`, `com.facebook.messenger.neue.MainActivity`, `com.facebook.messaging.settings.mesettings.surface.MessengerMePreferenceActivity` |

### Critical Discovery: `M4aAppComponentFactory` Cold-Start Splash Hijack
In Messenger `589.0.0.118.98`, `M4aAppComponentFactory.instantiateActivity(ClassLoader, String, Intent)` checks an internal cold-start readiness flag (`C0FS.A03`). Whenever the process cold-starts, ANY external deep link or launcher shortcut targeting a non-splash `Activity` is silently redirected into `FbMainActivity` splash instead of opening the target activity.
**Our fix:** `MessengerSettingsMenuPatch` hooks `M4aAppComponentFactory.instantiateActivity` at instruction index `0` and delegates `app.zaxor.extension.messenger.*` to `MessengerRuntime.tryInstantiateExtensionActivity(...)`, enabling instantaneous cold-start opening of `zaxor-messenger://settings` and dynamic launcher shortcuts without breaking Meta's normal splash flow.

### Critical Discovery: Redex-Staticized Plugin Gates (`(L<cls>;)Z`) & String Tables
Meta's Redex optimizer transforms many zero-arg composite plugin kill-switch methods (`LX/Foo;->A01()Z`) into static methods taking `self` as parameter 0 (`LX/Foo;->A01(LX/Foo;)Z`), and moves plugin anchor strings into static `(I)Ljava/lang/String;` switch tables (`PACKED_SWITCH`/`SPARSE_SWITCH`).
**Our fix:** `MessengerHookEngine.kt` decodes all Redex string tables once per run (`WeakHashMap` per `PatchContext`), matches BOTH instance `()Z` and Redex-staticized `(L<cls>;)Z` gates, and reads each composite gate's own cached field and disabled sentinel directly from the bytecode — zero hardcoded `LX/*` class profiles!

### Critical Discovery: Stock Redex DEX vs SDK `d8` (`R8 8.10.9-dev`)
Running Android SDK Build-Tools `36.0.0`'s `d8.bat` on the **100% unmodified stock `classes15.dex`** triggers an internal `NullPointerException` inside R8's synthetic graph loader (`com.android.tools.r8.graph.H2.G1()`), while `dexdump -c` validates all stock DEX checksums and structural integrity cleanly. Therefore, bytecode verification for patched Messenger APKs is performed via:
1. Morphe `--validate` structural bytecode verifier during patching,
2. `dexdump -c` across every single output DEX file,
3. `d8 --min-api 28` specifically on our newly written extension and modified-class DEXes (`classes20.dex`, `classes21.dex`), and
4. Real Android 15 ART `cmd package compile -m verify -f com.facebook.orca` (`dex2oat`) on device.

---

## 2. Competitive Ecosystem Audit & Root-Cause Defect Remediation

We audited all 5 user-referenced Morphe repositories plus `YMGPwcca/FacebookGoodies` (6 repos total) and public issue trackers to identify real production bugs and design a cleaner architecture:

| Upstream Repo | License | Observed Defects / Limitations | How `Messenger X0R` Fixes It |
| :--- | :--- | :--- | :--- |
| `SysAdminDoc/HushMessenger` | GPL-3.0 | Locked to exact version codes (`588.1.0.66.98`), ~130 hardcoded `LX/*` class pins, 25 hardcoded 64-bit MobileConfig IDs; Issue **#320** CPU spin / overheating from whole-APK `Context.getColor` rewriting + hot-path `SharedPreferences` polling; Issue **#322** muted chats missed in Message Log; Issue **#318** missing portable JSON backup; Issue **#281** English-only settings UI. | Zero version-code locks; zero hardcoded `LX/*` or MobileConfig IDs; zero hot-path `getColor` rewriting (AMOLED operates at Activity window layer); lock-free `ConcurrentHashMap`/`volatile` settings cache; Message Log captures incoming notifications including muted chats; allowlisted JSON v1 export/import; live VI/EN bilingual Control Hub. |
| `RookieEnough/De-Vanced` | GPL-3.0 | Only 8 Messenger patches (`586.0.0.55.92`); permanent static bytecode overrides with no in-app toggle UI or Master Pause. | Expanded to 48 modular patches with live runtime toggles, Master Pause, CrashGuard safe mode, and `589.0.0.118.98` verification. |
| `Prophet1218/Facebook-patches` | GPL-3.0 | Single patch (floating glass bar) without full privacy, ad, media, or trust recovery suite. | Integrated event-driven, throttled floating glass tab bar with clean stock restoration alongside 47 other modular patches. |
| `rushiforai/morphe-patches` | GPL-3.0 | Stale (`576.0.0.47.92`), hardcoded instruction indices, broken manifest DOM mutation pattern, empty `HideInboxAdsPatch`. | Safe semantic bytecode matching, verified manifest coexistence (`InstallBesideMetaAppsPatch`), and working 589 `AdContextData` inbox ad filter. |
| `mnhqngl/quang-patches` | GPL-3.0 | Only 3 patches (`575.0.0.0.1`, focused on Photos picker redirect). | Absorbed & upgraded both `ChangePhotosPickerPackagePatch` and `FixPhotosPickerPatch` (xapp + legacy `SecureContextHelper` IntentScope bypass) for 589+. |
| `YMGPwcca/FacebookGoodies` | Apache-2.0 | Requires root/LSPosed Xposed hooks + hardcoded obfuscated class maps. | Clean-room 100% non-root Morphe bytecode implementation using dynamic type-based field reflection (`ThreadSummary` → `AdContextData`, `SHIMThreadWriterQuery` E2EE read receipts). |

---

## 3. Architectural Design Highlights

- **Pure-Java Extension (`extensions/messenger`)**: 11 zero-XML Java classes compiled & R8-minified into `extensions/messenger.mpe`, verified by AnimalSniffer Android API 26 (`0` violations) and JUnit 4 unit tests.
- **Zero Hot-Path Allocations / Zero CPU Spin**: `MessengerSettings` mirrors every boolean preference into a `ConcurrentHashMap<String, Boolean>` + `volatile boolean paused` so high-frequency hooks (`isActive`, `shouldHideReadReceipts`, `filterInboxItems`) execute in nanoseconds with zero `SharedPreferences` IPC.
- **CrashGuard Safe Mode**: `MessengerLogger` tracks rapid startup crashes (3 uncaught exceptions within 60 seconds) and automatically engages Safe Mode (passing through stock Messenger behavior while displaying a one-tap exit banner in `Messenger X0R`), chaining cleanly to the original `UncaughtExceptionHandler`.
- **Mutual-Exclusion Conflict Guard**: `Allow screenshots & screen recording` and `Secure chat & hide in Recents` (`FLAG_SECURE`) automatically disable each other when toggled so conflicting window policies can never collide.
- **100% Non-Root Production Runtime**: Static test (`MessengerExtensionSyncTest`) enforces zero `su`, `Runtime.exec`, Magisk, Xposed, or LSPosed references across the entire extension source tree.
