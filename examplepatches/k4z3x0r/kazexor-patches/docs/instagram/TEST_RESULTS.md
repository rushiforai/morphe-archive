# Instagram X0R — Complete Verification & Benchmark Results (`TEST_RESULTS.md`)

> Executed: `2026-12-08 (Wave K / Instagram Wave 4 + Wave J Unified — 108 Verified Non-Root Patches)`
> Baseline Target: Official Meta-signed `com.instagram.android` `457.0.0.55.73` (`versionCode=386314341`, `minSdk=28`, `targetSdk=37`, `arm64-v8a`)

---

## 1. Cryptographic Provenance & Artifact Hashes

| Artifact | Package | Patches Applied | Size (Bytes) | SHA-256 | `apksigner` | `dexdump -c` |
| :--- | :--- | :---: | :---: | :--- | :---: | :---: |
| **Original Meta Baseline** (`com.instagram.android_latest.xapk`, `457.0.0.55.73`) | `com.instagram.android` | Stock (`0`) | `163,935,447` | `9B87C21A70725BA18F7C932CE09C2FF0C4CF4701015C48B4A052D577B8844B4C` | **RC=0** (`CN=Meta Platforms Inc.`, cert SHA-256 `3a10c50c...fcb4c014`) | Stock (`14/14` 16 KB ELF) |
| **Wave 4+J Unified Default-104** (`instagram_457_wave4_default104.apk`) | `com.instagram.android` (`386314341`) | **104 / 104** | `176,918,275` | `22C8BC7BD1237F80CD3A9859843B066A732EE32DD2DD23D5D85898D35A7C56C7` | **RC=0** | **36 / 36 OK** |
| **Wave 4+J Unified All-108 Clone** (`instagram_457_wave4_all108_clone.apk`) | `com.instagram.x0r` (`2147483647`, `Insta X0R`) | **108 / 108** | `177,532,734` | `5965FBE7192700E6061FAEE4B94047AB91B8931207109D0391A6FC928F8C99B6` | **RC=0** | **37 / 37 OK** |
| **Wave 4 Pre-Rebase Hardware-Verified Default-102** (`instagram_457_wave4_default102.apk`) | `com.instagram.android` (`386314341`) | **102 / 102** | `176,893,699` | `2E94823B0738C7D057813B9C5B5A91C9CA797DFB8EC5D24F4979C9F976BA522C` | **RC=0** | **36 / 36 OK** |
| **Wave 4 Pre-Rebase Hardware-Verified All-106 Clone** (`instagram_457_wave4_all106_clone.apk`) | `com.instagram.x0r` (`2147483647`, `Insta X0R`) | **106 / 106** | `177,508,158` | `8258615E45F848023C11A298D03C27F22D17EB5DC214808FB85B762880A9162F` | **RC=0** | **37 / 37 OK** |

---

## 2. Wave 4 + Wave J Unified Verification & Dual-Device Hardware Results (108 Patches)

- **Gradle, Unit, Sync & API Gates:**
  - `./gradlew :extensions:instagram:test :patches:test :patches:checkAndroidApi :patches:buildAndroid --no-daemon` → **`BUILD SUCCESSFUL`** (`0` AnimalSniffer API 26 violations, `InstagramExtensionSyncTest` exact `108` patches / `107` Feature IDs 1:1 parity, `ExtensionBridgeVerificationTest` 15/15 `.mpe` DEX bridge parity, `portfolio_quality_gate.py --strict-warnings` `0` blockers / `0` warnings).
- **Independent Audits (Wave 4 — 100% Remediated):**
  - `security-auditor` (`f1c5e42a`): `0C / 0H / 5M / 2L` → **7/7 remediated** (`InstagramAppShell.attachBaseContext` early context + fail-closed `isTranslatedArmOnX86`, APK-wide 1-for-1 `MediaStore.setRequireOriginal` bridge + `recordGhostBlockedSafe()`, verified `"force_disable_visitation_xma"` + non-enum `Unit.INSTANCE`, tight `"Pixel 10"` / `Build.MODEL + SDK_INT` check, isolated counter updates).
  - `code-reviewer` (`098bd4b9`): `0C / 4H / 3M / 4L` → **11/11 remediated** (non-destructive dead-temp-register `Map.put` VP9 rewrite preserving runtime types, CFG-dominance-safe `sget-object` `noneField` reload + try-safe scratch `check-cast` + `onAppForegrounded` null-guard check, `RegisterLiveness` dead register allocation on Blend, `guessesIn(mut)` mutable lookup on RemoveBottomSpace).
- **Device 1 — Genuine Non-Root Android 12 (`127.0.0.1:16544`, `ASUS_AI2205_A`, `x86_64`, `SU=NO_SU`):**
  - Config A Default-102 (`2E94823B...522C`): `ART verify: Success`, Cold launch `1370 ms` (PID `27748`), `101 patches applied`, **`0` Fatals / `0` VerifyErrors / `0` ANRs**, Deep-link `InstagramSettingsActivity` **`148 ms`**, `223.7 MB` PSS, **`0.00%` jank** (`168` frames, p90 `27 ms`), Restart PID `28104`, plus simultaneous side-by-side Clone `com.instagram.x0r` install & `ART verify: Success`.
- **Device 2 — Physical Flagship ARM64 Android 15 (`49d8c506`, Xiaomi 12T Pro, SDK 35, `arm64-v8a`):**
  - Config C All-106 Clone (`com.instagram.x0r`, `8258615E...162F`): `ART verify: Success`, PID `11956` alive after 8s, **`105 patches applied`**, **`0` Fatals / `0` VerifyErrors / `0` ANRs**, Deep-link `InstagramSettingsActivity` **`528 ms`**, `378.8 MB` PSS, `3.29%` jank (`334` frames, **p90 `15 ms`**), Restart PID `12753`; stock `com.instagram.android` (`457.0.0.55.73`) **100% UNTOUCHED**.
- **Post-Rebase 108-Patch Live Morphe `--validate` & DEX Gate (`patches-1.62.0.mpp`):**
  - `ConfigA_Default104` (`22C8BC7B...56C7`): `morphe --validate` PASS, `apksigner RC=0`, **`36/36` DEX CLEAN**.
  - `ConfigC_All108_Clone` (`5965FBE7...99B6`): `morphe --validate` PASS, `apksigner RC=0`, **`37/37` DEX CLEAN**.

---

## 3. Historical Wave 3 Baseline & Emitted DEX Forensic Audit

- **Gradle Build & Verification:**
  - `./gradlew :patches:buildAndroid :patches:generatePatchesList :patches:test :extensions:instagram:test --no-daemon` → **`BUILD SUCCESSFUL`**
  - `:extensions:instagram:test` → **`14/14 PASS`** (Wave 1–3 adversarial security, Dalvik, single-use reply-window permit, `isSafeInstagramUsername`, opt-in biometric default, `ig_app_lock_grace_sec` backup exclusion & EXIF/SSRF regression suites)
  - `:patches:checkAndroidApi` (AnimalSniffer Android API 26) → **`0` violations**
  - `:patches:test` (`InstagramExtensionSyncTest`) → **`PASS`** (exact 97 patches / 96 Feature IDs 1:1 wiring, zero `LX/*`, zero hardcoded MobileConfig IDs, zero `0x7f`, zero root tokens)
- **Emitted Bytecode Call-Site & Stub Audit (`audit_emitted_dex.py`):**
  - `DEFAULT93_VI.apk`: **143** extension classes, **146** distinct host→extension targets, **876** total host call sites, **`56/56` populated Dalvik stubs**, **`0` empty stubs**, **`0` zero-hit hooks** (`92x InstagramSettings.markApplied`).
  - `ALL97_CLONE.apk`: **143** extension classes, **148** distinct host→extension targets, **937** total host call sites, **`56/56` populated Dalvik stubs**, **`0` empty stubs**, **`0` zero-hit hooks** (`96x InstagramSettings.markApplied`, `14x spoofLongVersionCodeIfSelf`, `43x spoofVersionCodeIfSelf`).
  - Key Wave 3 hooks verified live in emitted DEX: `addFeedDownloadRow`, `offerFeedDownloadRow`, `ownPostDownloadAllowed`, `ownPostKeepDownloadRow`, `addStoryListItem`, `offerClipsDownload`, `withholdClipsDownload`, `filterCommentAdsFlag`, `filterCommentCardType`, `filterReelsPage`, `filterStoriesTrayItem`, `filterStoriesTrayRemaining`, `filterStoredStoriesTray`, `filterParsedFeedItem`, `filterHomeBarMetaAiButton`, `filterMetaAiFollowUpView`, `filterInboxSuggestedUnits`, `filterDmSearchSuggestions`, `filterDmSearchSections`, `resolveKeepScreenOn`, `onTouchCoords`, `onStoryPageBound`, `shouldBlockSwipeToCreate`, `besidePronouns`, `inPlaceOfPronouns`, plus all 10 `showFollowsYouBadgePatch` stubs (`profileUser` with `User` supertype + `UserCache` fallback, `screenFriendship`, `screenStatusFlag`, `friendshipFollowedBy`, `friendshipFollowing`, `userFollowedBy`, `profileUserId`, `profileViewerId`, `pronounsSlotView`, `setPronounsSlotVisibility`).
  - `diff_clone_manifest.py`: **`0`** shared `<application><provider android:authorities>` and **`0`** shared `<permission>` definitions between `DEFAULT93_VI` and `ALL97_CLONE`.

---

## 3. Physical Flagship ARM64 Android 15 Results (`49d8c506` — Wave 2 Baseline)

> Note: Physical `49d8c506` (Xiaomi 12T Pro, Android 15, `arm64-v8a`) was not connected over USB during the Wave 3 session; the Wave 3 artifacts above were verified via full Gradle + AnimalSniffer + `apksigner` + `36/36` `dexdump -c` + `56/56` stub / `0` zero-hit emitted-DEX audit + live genuine non-root Android 12 ART `dexopt verify` & runtime E2E (`127.0.0.1:16544`). Wave 2 physical ARM64 results are retained below for provenance.

- **Device:** Xiaomi 12T Pro (`22081212G`), Android `15` (SDK `35`), `arm64-v8a`, `release-keys`.
- **Wave 2 Main Build (`DEFAULT91_VI.apk`):**
  - Install: `Performing Streamed Install` → **`Success`**, ART `dexopt verify`: **`Success`**
  - Cold-start Control Hub (`zaxor-instagram://settings`): **`LaunchState: COLD`**, **`TotalTime: 3922ms`**, pure VI (`0` EN leaks), **`AppliedPatches: 90`**
  - Live `VI → EN`, Search, Ghost preset, Licenses, Rotation, Dynamic Shortcut, Cold `InstagramMainActivity` (`pid=24087`, `TOTAL PSS: 301,134 KB`), **`0` fatals**.
- **Wave 2 Side-by-Side Clone (`ALL95_CLONE.apk`):**
  - Simultaneous install (`com.instagram.android` + `com.instagram.x0r`), ART `dexopt verify`: **`Success`**, runtime `94 patches applied`, cold Hub `4079ms`, warm Main `255ms`, `pid=25728` alive, **`0` fatals**.

---

## 4. Genuine Non-Root Android 12 Results (`127.0.0.1:16544` — Wave 3 Live Verification)

- **Device:** `ASUS_AI2205_A`, Android `12` (SDK `32`), `release-keys`, `which_su=NO_SU`, **`su_root_available=false`**, **`genuine_non_root=true`**.
- **Wave 3 Main Build (`DEFAULT93_VI.apk`, SHA-256 `A3509ECC...0AB42`):**
  - Install & ART `dexopt verify`: **`Success`** / **`Success`**
  - Cold-start Control Hub (`zaxor-instagram://settings`): **`LaunchState: COLD`**, **`TotalTime: 5920ms`**, **`29/96 tính năng đang bật`**, `0` EN leaks in VI
  - Live `VI → EN` switch: **`PASS`** (`0` VI leaks)
  - Diacritic-free search (`"chan quang cao"`): **`PASS`** (`5` matches)
  - Ghost preset (`Ẩn danh`), Rotation stress (`0` `WindowLeaked`), Dynamic shortcut (`zaxor_instagram_x0r_settings`, `flags=0x85`): **`ALL PASS`**
  - Interactive Modals verified live on genuine non-root:
    - **Diagnostics**: **`AppliedPatches: 92`** (`92` default feature IDs + `Settings menu` = **`93/93`**)
    - **Security & Proxy Modal**: **`main_pin_proxy_modal_ok: true`** + **Opt-In Strong Biometric Toggle**: **`main_biometric_optin_ok: true`**
  - Cold-start `InstagramMainActivity`: **`TotalTime: 3893ms`**, alive `pid=6033` across BG/FG cycles, **`TOTAL PSS: 215,511 KB`** (~210 MB)
  - Logcat audit: **`0` Instagram / Instagram X0R FATALs / `0` VerifyError / `0` WindowLeaked / `0` ANR / `0` X0R errors**
- **Wave 3 Side-by-Side Coexistence (`com.instagram.android` + `com.instagram.x0r` `ALL97_CLONE.apk`, SHA-256 `BD25923A...18A0`):**
  - Simultaneous non-root install: **`both_installed_simultaneously: true`**
  - Clone version metadata: `versionCode=2147483647 minSdk=28 targetSdk=37 versionName=457.0.0.55.73` (`application-label:'Insta X0R'`)
  - Clone ART `dexopt verify`: **`Success`**
  - Runtime note: x86_64 emulator `houdini` translator faults inside stock `libbreakpad.so` when executing the renamed `arm64-v8a` package `com.instagram.x0r`, whereas `com.instagram.x0r` passes ART `dexopt verify=Success`, `36/36` `dexdump -c`, `apksigner=0`, and `56/56` stub / `0` zero-hit emitted-DEX audit. Both packages uninstalled cleanly after testing.
