# Antigravity microG patch testing

[v0.4.0](#v040) lowers the minimum SDK requirement to Android 13 (API 33) with generic API 34 framework shims, Material 3 dynamic color remapping, and live verification on an Android 13 emulator plus Android 16 physical-device regression checks.

[v0.3.1](#v031) covers Morphe MicroG dynamic update notifications (without hardcoded version numbers), legacy microG RE exclusion, unit/DEX checks, and emulator + physical arm64 device verification.

[v0.3.0](#v030) covers automatic selection between Morphe MicroG 8.0+ and legacy microG RE 7.x, account migration, real-account sign-in and cold startup on a physical arm64 Android device, plus build, DEX and ART checks.

[v0.2.1](#v021) covers the Kotlin migration, build checks and cold startup after an in-place update on a physical arm64 Android device.

[v0.2.0](#v020) supports all ABI and `versionCode` variants of Antigravity `2026.12.18.1048586977`. On an ARM64 Android emulator, Morphe Manager built the patched app and it launched to Welcome / Sign In. The [v0.1.0 physical device tests](#v010) cover sign-in, chat and startup times with stock microG RE.

For regression tests, keep the original app installed for comparison. For each microG version, test adding an account to microG and authorizing Antigravity separately. Verify account selection, consent, session persistence after relaunch, and a chat round trip. Test cancellation and revocation separately. Report only anonymized outcomes and timings.

## What the patch changes

- **Version selection.** Morphe Manager offers only the Antigravity version listed in `AppTarget` for Android 13 and later. Omitting `versionCodes` lets the same patch handle all ABIs and version codes of that release, including standalone APKs and merged split sets.
- **Android 13 compatibility.** The patch sets the manifest minimum to API 33 and redirects exact framework signatures to `Api33Compat`. Android 14 and later use the original APIs. The patch preserves the original `TextView.setLineHeight` super call and guards the class loads for handwriting gestures. On Android 13, synthesized motion events use the default display because the public overload lacks both display ID and classification.
- **Material 3 colors.** The original APK uses Android 14 color IDs in its default resources. The patch replaces these references in place with public tonal palette IDs or literal ARGB error colors. This affects XML on all Android versions. Direct `getColor` and `getColorStateList` calls use the same mapping only below API 34.
- **Dynamic hook resolution.** The patch matches DEX strings from `config/hook-discovery.tsv`, method signatures and instruction patterns. It stops on missing or ambiguous matches. It writes the resolved names, including the two receiver classes from the manifest, into the 39 getters in `extension/ResolvedSymbols.kt`.
- **Runtime selection.** At each app start, an `attachBaseContext` hook calls `Accounts.initialize` to detect enabled packages. Morphe MicroG 8.0+ (`app.morphe.android.gms`) takes priority over microG RE 7.x (`app.revanced.android.gms`). `Accounts.rewriteGmsString` redirects GMS strings and content URIs to the selected package at runtime. Switching requires no patch options or repatching.
- **Manifest and resources.** The patch renames the app and resource table to `com.google.android.apps.antigravity.morphe`, removes split requirements and redirects app-specific authorities and permissions. For both providers, the manifest declares package and signature spoofing metadata, the corresponding `EXTENDED_ACCESS` permission and a package entry in `<queries>`.
- **Account access.** `MicrogPermissions` prompts once per provider for missing account permissions. `AangBridge` handles the five GoogleAuth calls asynchronously. The private `Picker` activity returns the selected account to the original OneGoogle callback.
- **Morphe MicroG update notifications.** `MicrogUpdateNotifier` checks Morphe MicroG's official `microg-release.json` feeds (`main` for stable builds; `main` + `dev` for pre-release builds) after a 2.5 s startup delay on a background daemon thread, comparing against the installed `app.morphe.android.gms` version using SemVer. When a newer release exists, it shows a localized in-app dialog that opens Morphe MicroG's built-in updater (`MainSettingsActivity` with `extra_check_update=true`, falling back to GitHub Releases). Legacy microG RE 7.x environments return immediately with zero network requests or UI.
- **Legacy broadcasts.** When microG RE 7.x is active, `LegacyPushReceiver` and `LegacyPhenotypeReceiver` delegate to the app's original receivers. Broadcast state operations use the manifest receiver's `PendingResult`.
- **Fast startup.** `RuntimeBoot.startAsync` queues QuickJS initialization first on the existing single-threaded `agy-engine` queue and returns control to the UI. Later requests run in order after initialization. `AangBridge` caches account IDs and batches lookups for missing IDs over a shared connection.

## v0.4.0

Tested on 2026-12-27 with the arm64 split set for Antigravity `2026.12.18.1048586977` (`1000000144`) and Morphe MicroG `8.0.0`.

- `scripts/patch.sh` applied one patch. The merged APK requires API 34 and the patched APK requires API 33. Both target API 37.
- `CheckRuntimeDexKt` found zero Kotlin runtime references in the packaged extension. The update notifier tests and native binding build checks passed.
- `TestApi33CompatKt` matched 91 redirected calls, including 39 color lookups and `JobScheduler.forNamespace`, and one guarded `TextView` override. The input method guard skips the seven gesture class loads and both handwriting setters on API 33.
- The same test matched six static field reads across five fields, with no direct reads left outside the extension. It checked the SDK guards, destination registers and Camera2 branches. On API 33, the accessibility constructor receives `null` and builds the action from its ID. Camera2 skips lookups and collection operations that require unavailable keys.
- `aapt2 dump resources` confirmed that all 188 references across 74 system colors were replaced. 172 now refer to palette colors and 16 contain literal ARGB values. The input DEX uses 66 distinct system color IDs. Neither the resource table nor the DEX constants use IDs in `0x0106007c..0x01060088` or `0x010600a7..0x010600b3`.
- The default and `-Xmx512m` patch runs produced identical `resources.arsc`, `AndroidManifest.xml` and all six DEX files.
- Android 13 and 14 arm64 `dex2oat64 --compiler-filter=verify --abort-on-hard-verifier-error` under QEMU accepted the patched APK. Both reported the existing lock verification warning in `tst.c`.

### Live Android 13 (API 33) emulator & Android 16 physical-device checks

| Test | Result |
| --- | --- |
| Android 13 emulator: Light mode cold start + UIAutomator accessibility query | Launched in **413 ms** to Welcome / Sign In. UIAutomator tree dump completed with 0 crashes (`ACTION_SCROLL_IN_DIRECTION` resolved cleanly). |
| Android 13 emulator: Sign In with Morphe MicroG `8.0.0` | Restored a real Google account in Morphe MicroG `8.0.0`. Express Sign-In displayed the account card (**376 ms** cold start); tapping **Continue** issued OAuth2 tokens (`GmsAuthManagerSvc`), completed sign-in, and reached onboarding and the main screen. |
| Android 13 emulator: Cold relaunch after sign-in | Preserved the signed-in session directly to the main screen in **341 ms** with scrolling, accessibility queries, and 0 crashes or `SERVICE_INVALID` errors. |
| Android 13 emulator: Dark mode + portrait/landscape rotation | Cold started in **417 ms** and survived rotation and accessibility dumps with 0 crashes or `InflateException` errors. |
| Physical arm64 device (Android 16 / API 36, in-place update) | Preserved the signed-in session. Cold start `Displayed` in **0.61 s** with 0 crashes or errors. |

## v0.3.1

Tested on 2026-12-25 with Antigravity `2026.12.18.1048586977` and Morphe MicroG `8.0.0-dev.1` / `8.0.0-dev.2`.

### Morphe MicroG update notifications (unit tests & Android emulator)

| Test | Result |
| --- | --- |
| Unit tests (`scripts/TestMicrogUpdateNotifier.kt`) | Passed SemVer ordering, channel selection (`dev -> dev`, `dev -> stable`, `stable -> stable`, ignoring dev on `main`, malformed inputs), 6 h check cache, 24 h prompt cooldown, and version-skip persistence. |
| Build & DEX checks | `CheckRuntimeDexKt` reported 30 classes and **0 Kotlin runtime references** in `extensions/accounts.bin`. Git tracked 0 `.java` files. |
| Emulator: Morphe MicroG `8.0.0-dev.1` | Dynamically detected `8.0.0-dev.2` from the remote feed and displayed the `Morphe MicroG update (8.0.0-dev.1 → 8.0.0-dev.2)` dialog. Tapping **Update** launched Morphe MicroG (`app.morphe.android.gms`). |
| Emulator: Relaunch within 24 h | Prompt cooldown suppressed duplicate dialogs on relaunch. |
| Emulator: Morphe MicroG `8.0.0-dev.2` (latest) | No update dialog appeared. |
| Emulator: Legacy microG RE `7.6.2` only | No update dialog appeared and `shared_prefs/morphe_microg_update.xml` was never created (confirmed zero update requests). |
| Physical arm64 device (in-place update with Morphe MicroG `8.0.0-dev.2`) | Preserved the signed-in session. Cold start `Displayed` in **0.58 s** with 0 crashes, 0 `SERVICE_INVALID` errors, and no false update prompt. |

## v0.3.0

Tested on 2026-12-25 with Antigravity `2026.12.18.1048586977`.

### Sign-in on a physical arm64 Android device

We signed in with a real Google account using Morphe MicroG `8.0.0-dev.1` (`app.morphe.android.gms`).

| Test | Result |
| --- | --- |
| Account migration from microG RE `7.6.2` | After migrating the account, we relaunched the same patched APK. It switched to Morphe MicroG automatically and showed the first-time permission prompt for `app.morphe.gms.EXTENDED_ACCESS`. |
| Clean sign-in | We cleared Antigravity's app data and selected the account in Morphe MicroG. Morphe MicroG issued an OAuth2 token for six scopes including `aicode`. We completed sign-in and onboarding. |
| Cold start after sign-in | The session persisted. From process start, Android reported `Displayed` at 0.25 s and the main screen mounted at **0.29 s**. We recorded 0 crashes, 0 `SERVICE_INVALID` errors and 0 error log entries. |

Push notification delivery on Morphe MicroG 8.0 remains unverified.

### Automatic selection on an Android emulator

We ran these tests in order on an Android emulator with no accounts. We changed the installed microG packages without repatching or reinstalling Antigravity.

| Installed packages | Selection and account access | Result after tapping **Sign In** |
| --- | --- | --- |
| Morphe MicroG `8.0.0-dev.1` only | The **Morphe MicroG** dialog appeared. `SpoofUtils` confirmed spoofing of `com.google.android.apps.antigravity` and its official signing certificate SHA-1. We granted `app.morphe.gms.EXTENDED_ACCESS`. | Opened `app.morphe.android.gms/org.microg.gms.auth.login.LoginActivity`. No crashes or `SERVICE_INVALID` errors. |
| microG RE `7.6.3-dev.6` only | The app switched automatically and showed the **microG RE** dialog. We granted `app.revanced.gms.EXTENDED_ACCESS`. | Opened `app.revanced.android.gms/org.microg.gms.auth.login.LoginActivity`. |
| Both versions | The app automatically selected Morphe MicroG (`app.morphe.android.gms`). | Opened `app.morphe.android.gms/org.microg.gms.auth.login.LoginActivity`. No crashes or errors. |

### Build, DEX and ART checks

| Check | Result |
| --- | --- |
| Default vs. `-Xmx512m` build | All 6 DEX files and `AndroidManifest.xml` were byte-for-byte identical. |
| Migration metadata in `AndroidManifest.xml` | Both `app.revanced.MICROG_PACKAGE_NAME` and `app.morphe.MICROG_PACKAGE_NAME` point to `app.morphe.android.gms` so the 8.0 migration dialog can recognize the patched app. Both providers retain their original `SPOOFED_PACKAGE_NAME` and `SPOOFED_PACKAGE_SIGNATURE` values. |
| Kotlin | `CheckRuntimeDexKt` found 0 Kotlin runtime references in the extension DEX. Git tracked 0 `.java` files. |
| Startup and GMS strings | Verified the `attachBaseContext` hook and calls to `Accounts.rewriteGmsString` at 104/104 GMS string loads, including those using high registers. |
| Resolved symbols | Verified 39/39 `ResolvedSymbols` getters, including both receiver class names. |
| Legacy receivers | Verified that both push and Phenotype delegates use the original `PendingResult` for broadcast state operations. |
| Android 14 ART under QEMU | `dex2oat64` reported 0 hard verification errors and no increase in warnings. |

## v0.2.1

Tested on 2026-12-24 with Antigravity `2026.12.18.1048586977` after migrating all 9 remaining Java files in the patch extension, build scripts and tests to Kotlin.

| Check | Result |
| --- | --- |
| Kotlin runtime references | The extension and native binding test builds automatically ran `scripts/CheckRuntimeDex.kt`. It found 0 runtime references in the extension DEX (`extensions/accounts.bin`) and 0 in the test DEX. |
| Compatibility with v0.2.0 | 46/46 public static method signatures and 37/37 values injected into `ResolvedSymbols` matched v0.2.0. |
| Heap limit | All DEX files and `AndroidManifest.xml` were byte-for-byte identical in the default and `-Xmx512m` builds. |
| In-place update on a physical arm64 Android device | The user stayed signed in. On a cold start, Android reported `Displayed` at 0.32 s and the main screen mounted at **0.43 s**. We recorded 0 crashes and 0 error log entries. |

## v0.2.0

Tested on 2026-12-24 with `antigravity-microg-patches-0.2.0.mpp` and Antigravity `2026.12.18.1048586977`.

### Dynamic resolution and APK variants

| Input or check | Result |
| --- | --- |
| Reference `arm64-v8a` APK (`versionCode=1000000144`) | 37/37 getter values matched the names used by v0.1.0. |
| Test DEX with renamed obfuscated symbols | 37/37 getter values matched the expected names in the modified DEX. |
| Synthetic `versionCode=1000000145` | The patch applied successfully with the same app version and a different version code. |
| Additional provider authority and permission | Patching succeeded and both names were redirected to the new package. |
| Duplicate anchor | The patch stopped safely when the match was ambiguous. |

The `x86_64` case is covered by the synthetic variant and dynamic resolution tests. Execution on a physical `x86_64` device has not been tested.

### Morphe Manager on Android

On an ARM64 Android emulator, Morphe Manager 2.12.0 used its embedded JVM and Morphe Patcher 2.9.1. After importing the MPP, the version picker showed only `2026.12.18.1048586977`.

| Measurement | Result |
| --- | --- |
| Direct on-device build | About 1.3 s, `No warnings` |
| Heap during patching | 56 MB average, **56 MB peak**, well below 512 MB |
| Morphe Manager main process | TOTAL PSS about 119 MB, VmHWM about 288 MB |
| Install and launch | Installed the APK directly from Manager's output. Welcome / Sign In appeared with no errors and 0 crashes. |

The heap figures measure patch execution. TOTAL PSS and VmHWM describe the Manager process separately.

### Morphe Desktop CLI heap limits

The CLI finished in 0.5–0.6 s at every tested heap limit from `-Xmx512m` down to `-Xmx192m`. All DEX files and `AndroidManifest.xml` were byte-for-byte identical between the `-Xmx512m` and default runs.

## v0.1.0

On 2026-12-24, testing on a physical Android arm64 device with stock microG RE and Antigravity `2026.12.18.1048586977` (`1000000144`) confirmed Google account selection, OAuth2 authorization, and persistent sign-in. Sending a chat message and receiving a reply both succeeded.

### Startup times

Both columns measure elapsed time from process start. Android reports `Displayed` when the first frame appears. The main screen time measures when the main screen mounts and the startup logo disappears.

| Build and condition | Android `Displayed` | Main screen visible |
| --- | ---: | ---: |
| Official app (`com.google.android.apps.antigravity`) | 0.33 s | 6.39 s |
| Morphe `v0.1.0-dev.3` | 0.85 s | 6.88 s |
| Morphe `v0.1.0` immediately after installation, before dexopt | 0.60 s | 0.75–0.80 s |
| Morphe `v0.1.0` after `cmd package compile -m speed-profile -f` | 0.26 s | 0.38 s |

Background initialization on `agy-engine` finished in about 5.1 s. Pending requests resumed automatically in FIFO order. The test recorded 0 crashes and 0 patch errors.

DexKit 2.3.1 (`scripts/discover-hooks.sh local/input.apk`) returned `unique_candidate` for all 10 rules.

## v0.1.0-dev.3

Android 14 arm64 AOSP emulator, 2026-12-24. Google Play services and the Play Store were disabled so only stock microG RE 7.6.3-dev.6 was active. No accounts were added on the emulator.

| Condition | Observation |
| --- | --- |
| Cold launch before granting permissions | First-launch `Account access for Antigravity` permission dialog appeared. `SpoofUtils` logged package spoofing to `com.google.android.apps.antigravity` and SHA-1 `23508e20330e66922857b7be3ad8a227a147ff11`. No crash and no `SERVICE_INVALID`. |
| Relaunch after granting `GET_ACCOUNTS` and `EXTENDED_ACCESS` | `GmsAuthProvider` access succeeded with no `Not granting extended access` warning, no `GoogleAuthUtil` error, and no `SERVICE_INVALID`. Welcome screen (`Tell Antigravity what to build.` / `Sign In`) rendered cleanly. |
| Tap `Sign In` | Transitioned cleanly to `app.revanced.android.gms/org.microg.gms.auth.login.LoginActivity` (`Add Account`). Crash buffer remained empty. |
| DexKit 2.3.1 hook discovery (`scripts/discover-hooks.sh local/input.apk`) | All 9 rules matched `unique_candidate` with exact descriptors (1.985s cold, 0.117s cached). |

This account-free test ended at the microG RE sign-in screen. The [v0.1.0 device test](#v010) covered authorization, session persistence, and chat.

## v0.1.0-dev.1

On 2026-12-24, a fresh Android 14 AOSP emulator with microG RE 7.6.2 and no accounts reproduced the stock account error. The pre-release MPP applied its default patch to the merged Play splits. The clone opened Google sign-in through microG. Back returned to the welcome screen. After a force-stop and relaunch, Sign In opened Add Account again. No crash was recorded. A later test completed Google sign-in through microG. Android had one account, but Sign In opened Add Account again. Antigravity did not establish a session.

## v0.1.0-dev.2

Android 14 arm64 AOSP, 2026-12-24. The default Morphe Desktop patch applied to the same merged 1000000144 input. The stock app remained installed.

| Condition | Observation |
| --- | --- |
| microG RE 7.6.2, no accounts | Sign In opened the Android chooser, which opened Add Account. Back returned to the welcome screen without restarting the flow. |
| microG disabled or absent | A prompt asked to install and enable microG RE. |
| Two local test accounts | Android offered both accounts and Add account. Selecting either displayed the signed-out status. Rotation, cancellation and relaunch did not restart the chooser. |
| Same test accounts visible to the clone | dev.1 showed the account loading error with SERVICE_INVALID. Installing dev.2 over it restored the welcome screen and account selection. |
| External activity launch | Android rejected an external launch of the private picker. The emulator crash buffer was empty. |

For the two-account tests only, a disposable offline test fixture supplied the account type and two local names on the emulator after microG was removed. It had no network permission or token implementation. These tests cover Android account visibility and UI only. The fixture is not in the release.

## Historical note: authorization blockers prior to v0.1.0-dev.3

On an Android 14 arm64 AOSP emulator with microG RE 7.6.2 and no accounts, the original app showed “Couldn't load Google Accounts”. The Play Store dependency was missing. Redirecting package names alone reproduced `SERVICE_INVALID`, and the emulator could not resolve the microG action for Aang events.

On a separate diagnostic build, choosing a real account made it visible. The original reader then failed with GoogleAuth.API `SERVICE_INVALID`. A local diagnostic reached account selection, but the app could not open a session. An Android AccountManager request for the app's original six scopes returned `UNREGISTERED_ON_API_CONSOLE`. These probes did not isolate OAuth client registration, package and signing identity, or scope eligibility. They are excluded from the release.

Gemini Neon reviewed the redacted findings and source. Its recommendations were to keep account selection user-initiated, handle cancellation without retries, and investigate service availability separately from OAuth registration. The dev.3 emulator test subsequently reached microG RE sign-in without `SERVICE_INVALID`. The [v0.1.0 device test](#v010) confirmed successful sign-in and chat with stock microG RE.

## Native app comparison

See the [signed-out emulator matrix and reproduction steps](docs/testing/native-signin.md) for the original app on microG, microG RE and two Google Play services versions.
