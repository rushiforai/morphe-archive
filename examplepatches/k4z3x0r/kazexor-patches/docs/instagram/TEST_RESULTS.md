# Instagram X0R — Complete Verification & Benchmark Results (`TEST_RESULTS.md`)

> Executed: `2026-12-07`
> Baseline Target: Official Meta-signed `com.instagram.android` `457.0.0.55.73` (`versionCode=386314341`, `minSdk=28`, `targetSdk=37`, `arm64-v8a`)

---

## 1. Cryptographic Provenance & Artifact Hashes

| Artifact | Package | Patches Applied | Size (Bytes) | SHA-256 | `apksigner` | `dexdump -c` |
| :--- | :--- | :---: | :---: | :--- | :---: | :---: |
| **Original Meta Baseline** (`com.instagram.android_457.0.0.55.73-386314341_arm64-v8a.xapk`) | `com.instagram.android` | Stock (`0`) | `166,605,995` | `2B6654E7D42779742A5A203F477A5790F5B2ED40B0C49474685000E8F9DC5BD1` | **RC=0** (`CN=Meta Platforms Inc.`, cert SHA-256 `3a10c50c...fcb4c014`) | Stock |
| **Patched Default VI** (`Instagram_X0R_457.0.0.55.73_DEFAULT91_VI.apk`) | `com.instagram.android` (`386314341`) | **91 / 91** | `179,338,913` | `D8E08DF7176D0B8F19243647D547FEA4CFE08BD646DEE72979C359EB4965730B` | **RC=0** | **36 / 36 OK** |
| **Patched Default EN** (`Instagram_X0R_457.0.0.55.73_DEFAULT91_EN.apk`) | `com.instagram.android` (`386314341`) | **91 / 91** | `179,338,913` | `FA55A64B87AD2C2B58EE38B0345BED4BFB700FAF0009E75E07FD9719B02866CF` | **RC=0** | **36 / 36 OK** |
| **Patched All-95 Clone** (`Instagram_X0R_457.0.0.55.73_ALL95_CLONE.apk`) | `com.instagram.x0r` (`2147483647`, `Insta X0R`) | **95 / 95** | `179,900,065` | `0E79FD450A9E208A29C9E4A18F93BA0986ACB480112922C4330CA9B81CF483D4` | **RC=0** | **36 / 36 OK** |

---

## 2. Build, Unit Tests & Emitted DEX Forensic Audit (Wave 2)

- **Gradle Build & Verification:**
  - `./gradlew :patches:buildAndroid :patches:generatePatchesList :patches:test :extensions:instagram:test --no-daemon` → **`BUILD SUCCESSFUL`**
  - `:extensions:instagram:test` → **`12/12 PASS`** (including adversarial security & Dalvik regression suite)
  - `:patches:checkAndroidApi` (AnimalSniffer) → **`0` violations**
  - `:patches:test` (`InstagramExtensionSyncTest`) → **`PASS`** (exact 95 patches / 94 Feature IDs 1:1 wiring, zero `LX/*`, zero hardcoded MobileConfig IDs, zero `0x7f`, zero root tokens)
- **Emitted Bytecode Call-Site & Stub Audit (`audit_emitted_dex.py` + `inspect_stubs.py`):**
  - `ALL95_CLONE.apk`: **101** extension classes, **122** distinct host→extension targets, **912** total host bytecode call sites (`94x InstagramSettings.markApplied`, `218x performHapticBridge`, `58x startActivityChecked`, `48x newPlainText`, `43x spoofVersionCodeIfSelf`, `41x setPrimaryClip`, `34x createChooser`, `22x compressBitmap`, `19x setRequestedOrientationBridge`, `17x setKeepScreenOnBridge`, `7x/7x/7x/7x` MobileConfig `Z/D/J/String`, `4x onDirectMessageParsed`, `4x setPlatformExifAttribute`, `4x shouldBlockDoubleTapLike`, `3x filterFeedMedia`, `3x shouldHideComments`, `2x shouldAllowClipsDownload`, `2x filterVideoLooping`, `2x filterVideoAutoplay`, `1x offerDirectSave`, `1x saveDirectVoice`, `1x shouldHideExploreGrid`, `1x isDeveloperOptionsUnlocked`, `1x shouldBypassBuildExpiry`, `1x onFollowRowBound`, `1x redirectInAppBrowser`/`redirectInAppBrowserOnCreate`, `1x spoofPresenceStatus`, `1x shouldHoldLiveHeartbeat`, `1x filterEditsHeaderLabels`, `1x filterRepostButtonState`, `1x filterProfileActionButtons`).
  - **Rewritten Bytecode Stub Verification (`dexdump -d`):** **`17/17` `[POPULATED]`** (`extractVoiceAudioUrl`, `extractVoiceViewMode`, `hasPlainDirectMedia`, `extractDirectVisualMedia`, `sentByYou`, `senderId`, `viewerId`, `visualMedia`, `itemMedia`, `setViewMode`, `viewOfFollow`, `replayFeedLike`, `replayReelLike`, `replayCommentLike`, `replayFollow`, `replayCall`, `profileButtonIconId`) — **0 empty stubs, 0 silent 0-hit hooks**.
  - `diff_clone_manifest.py`: **`0`** shared `<application><provider android:authorities>` and **`0`** shared `<permission>` definitions between `DEFAULT91_VI` and `ALL95_CLONE` (only `<queries><provider android:authorities="com.facebook.pages.app.ig4work.tokenhandoff"/>` remains as a read-only package-visibility query).

---

## 3. Physical Flagship ARM64 Android 15 Results (`49d8c506`)

- **Device:** Xiaomi 12T Pro (`22081212G`), Android `15` (SDK `35`), `arm64-v8a`, `release-keys`.
- **Main Build (`DEFAULT91_VI.apk`):**
  - Install: `Performing Streamed Install` → **`Success`**
  - ART `dexopt verify`: **`Success`**
  - Cold-start Control Hub (`zaxor-instagram://settings`): **`LaunchState: COLD`**, **`TotalTime: 3922ms`**, pure VI (`0` EN leaks), **`28/94 tính năng đang bật`**
  - Live language switch `VI → EN`: **`PASS`** (`0` VI leaks)
  - Diacritic-free search (`"chan quang cao"`): **`PASS`** (`5` matches)
  - 1-Tap Ghost preset (`Ẩn danh`): **`PASS`**
  - Diagnostics modal: **`AppliedPatches: 90`** (`90` default IDs + `Settings menu` = `91/91`)
  - Licenses modal (`GPL-3.0`): **`PASS`**
  - Rotation stress: **`PASS`** (`0` `WindowLeaked`)
  - Dynamic shortcut: **`PASS`** (`zaxor_instagram_x0r_settings`, `flags=0x85 [DynIc-rStr]`)
  - Cold-start `InstagramMainActivity` → `BloksSignedOutFragmentActivity`: **`TotalTime: 780ms`**, alive `pid=24087` across BG/FG cycles, **`TOTAL PSS: 301,134 KB`** (~294 MB)
  - Logcat audit: **`0` FATAL / `0` VerifyError / `0` WindowLeaked / `0` ANR / `0` X0R errors**
- **Side-by-Side Clone Build (`ALL95_CLONE.apk` installed alongside `DEFAULT91_VI.apk`):**
  - Simultaneous install (`com.instagram.android` + `com.instagram.x0r`): **`both_installed_simultaneously: true`**
  - Clone version metadata: `versionCode=2147483647 minSdk=28 targetSdk=37 versionName=457.0.0.55.73` (`application-label:'Insta X0R'`)
  - Clone ART `dexopt verify`: **`Success`**
  - Clone runtime init: **`Instagram X0R runtime ready (94 patches applied)`** (94 IDs + Settings menu = **95/95**)
  - Clone cold-start `InstagramSettingsActivity`: **`LaunchState: COLD`**, **`TotalTime: 4079ms`**, `pid=25728`
  - Clone `InstagramMainActivity` → `BloksSignedOutFragmentActivity`: **`TotalTime: 255ms`**, same `pid=25728` alive
  - Logcat audit: **`0` FATAL / `0` breakpad crashes / `0` VerifyError**, clean uninstall verified.

---

## 4. Genuine Non-Root Android 12 Results (`127.0.0.1:16544`)

- **Device:** `ASUS_AI2205_A`, Android `12` (SDK `32`), `release-keys`, `which_su=NO_SU`, **`su_root_available=false`**, **`genuine_non_root=true`**.
- **Main Build (`DEFAULT91_VI.apk`):**
  - Install & ART `dexopt verify`: **`Success`** / **`Success`**
  - Cold-start Control Hub (`zaxor-instagram://settings`): **`LaunchState: COLD`**, **`TotalTime: 3724ms`**, **`28/94 tính năng đang bật`**, `0` EN leaks in VI
  - Live `VI → EN` switch: **`PASS`** (`0` VI leaks)
  - Diacritic-free search (`"chan quang cao"`): **`PASS`** (`5` matches)
  - Ghost preset, Rotation stress, Dynamic shortcut: **`ALL PASS`**
  - Interactive Modals verified on genuine non-root:
    - **PIN (PBKDF2) / `FLAG_SECURE` Shield / HTTP-SOCKS5 Proxy**: **`PASS`**
    - **Diagnostics**: **`AppliedPatches: 90`**
    - **Licenses (`GPL-3.0` + `NO WARRANTY`)**: **`PASS`**
  - Cold-start `InstagramMainActivity`: **`TotalTime: 1511ms`**, alive `pid=27592`, **`TOTAL PSS: 250,663 KB`** (~245 MB), idle CPU **`1.6%`**
  - Logcat audit: **`0` FATAL / `0` VerifyError / `0` WindowLeaked / `0` ANR / `0` X0R errors**
- **Side-by-Side Coexistence (`com.instagram.android` + `com.instagram.x0r`):**
  - Simultaneous non-root install: **`both_installed_simultaneously: true`**
  - Clone ART `dexopt verify`: **`Success`**
  - Runtime note: x86_64 emulator `houdini` translator faults inside stock `libbreakpad.so` when translating the renamed `arm64-v8a` package `com.instagram.x0r`, whereas native `arm64-v8a` hardware (`49d8c506`) runs `com.instagram.x0r` (`94 patches applied`) with `0` crashes. Both packages uninstalled cleanly after testing.
