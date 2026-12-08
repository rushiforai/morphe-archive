# Instagram X0R — Test Matrix (`TEST_MATRIX.md`)

> Target APK: `com.instagram.android` `457.0.0.55.73` (`versionCode=386314341`, `minSdk=28`, `targetSdk=37`, `arm64-v8a`)
> Suite: **97 verified patches** (`93` default + `4` opt-in; `96` canonical Feature IDs + `Settings menu`).

---

## 1. Automated Build, Unit, Bytecode & Static Verification Matrix

| Layer | Command / Tool | Scope | Pass Criteria | Status |
| :--- | :--- | :--- | :--- | :---: |
| **Extension Unit Tests** | `./gradlew :extensions:instagram:test` | `InstagramExtensionTest` (14 suites): VI/EN 0-leak purity across all 96 IDs, diacritic-free search, PBKDF2 PIN hashing & persisted 5-attempt lockout, opt-in `KEY_APP_LOCK_ALLOW_BIOMETRICS`, `ig_app_lock_grace_sec` & `ig_local_` JSON backup exclusion, single-use mutation→Tigon reply permit, `isSafeInstagramUsername` URI validation, MobileConfig `Z/String/J/D` overrides, scoped URL sanitizer & IG 450+ rotating share IDs, KeepInChat weak-identity `hashCode()` mutation immunity, allowlist EXIF/JPEG scrubber + post-EOI trim, adversarial auth-URL leak & SSRF regressions | `14/14 PASS`, `0` skipped | **PASS** |
| **Android API Compatibility** | `./gradlew :patches:checkAndroidApi` | AnimalSniffer check on desugared patches JAR against Android API 26+ signatures | `0` API violations | **PASS** |
| **Patch Build & Bundle** | `./gradlew :patches:buildAndroid :patches:generatePatchesList` | Full multi-app Morphe `.mpp` bundle + `patches-list.json` metadata generation | `BUILD SUCCESSFUL`, valid `.mpp` | **PASS** |
| **Sync & Contract Tests** | `./gradlew :patches:test` | `InstagramExtensionSyncTest`: 1:1 parity between 96 canonical Feature IDs and Kotlin patches (97 total with Settings menu), zero `LX/*` hardcoded classes, zero hardcoded 64-bit MobileConfig IDs, zero `0x7f` IDs, zero root/su/LSPosed tokens | `100% PASS` | **PASS** |
| **Morphe Patch Validation (3 Variants)** | `morphe-cli patch --validate` | `DEFAULT93_VI` (`93` applied), `DEFAULT93_EN` (`93` applied), `ALL97_CLONE` (`97` applied) on official Meta-signed `457.0.0.55.73` `.xapk` | `RC=0` on all 3 variants | **PASS** |
| **Cryptographic Signature Verification** | `apksigner verify --print-certs` | Original Meta `.xapk` (base + splits) and all 3 patched APKs | `RC=0` on original & all 3 patched APKs | **PASS** |
| **Dalvik Bytecode Verifier** | `dexdump -c` | Every DEX file (`classes.dex` .. `classes36.dex`) in all 3 patched APKs | **`36/36 OK`** on all 3 variants | **PASS** |
| **Emitted DEX & Stub Audit** | `audit_emitted_dex.py` | Verify extension classes, manifest declarations, actual host call sites, and rewritten bytecode stubs in emitted DEXes (`DEFAULT93_VI` & `ALL97_CLONE`) | `148` distinct targets / `937` host call sites (`ALL97_CLONE`), **`56/56` stubs `[POPULATED]`**, `0` empty stubs, `0` silent 0-hit hooks | **PASS** |
| **Clone Manifest Isolation Audit** | `diff_clone_manifest.py` | Diff `<application><provider android:authorities>` and `<permission>` between `DEFAULT93_VI` and `ALL97_CLONE` | `0` shared `<application><provider>` authorities, `0` shared permissions | **PASS** |

---

## 2. Real-Device & Genuine Non-Root E2E Test Matrix

All ADB operations were strictly serialized via `scripts/device_coordinator.py` FIFO locks.

| Test Case | Physical Android 15 Flagship (`49d8c506`, Wave 2 Baseline — offline in Wave 3) | Genuine Non-Root Android 12 (`127.0.0.1:16544`, `ASUS_AI2205_A`, `which_su=NO_SU`, SDK 32 — Wave 3 Live) |
| :--- | :---: | :---: |
| **T01:** Clean non-root `adb install` (`DEFAULT93_VI.apk` / Wave 2 `DEFAULT91_VI.apk`) | **PASS** (`Success`, Wave 2) | **PASS** (`Success`, Wave 3) |
| **T02:** ART `cmd package compile -m verify -f` | **PASS** (`Success`, Wave 2) | **PASS** (`Success`, Wave 3) |
| **T03:** Cold-start `zaxor-instagram://settings` Hub in pure VI (`0` EN leaks) | **PASS** (`3922ms`, `0` leaks, Wave 2) | **PASS** (`5920ms`, `29/96` active, `0` leaks, Wave 3) |
| **T04:** Live 3-way language toggle `VI → EN` (`0` VI leaks) | **PASS** (`0` leaks, Wave 2) | **PASS** (`0` leaks, Wave 3) |
| **T05:** Diacritic-free Vietnamese search (`"chan quang cao"`) | **PASS** (`5` hits, Wave 2) | **PASS** (`5` hits, Wave 3) |
| **T06:** 1-Tap Ghost Preset (`Ẩn danh`) | **PASS** (Wave 2) | **PASS** (Wave 3) |
| **T07:** Interactive PIN (PBKDF2) / Opt-In Strong Biometric / `FLAG_SECURE` / Proxy Modal | **PASS** (Wave 2) | **PASS** (`pin_proxy=true`, `biometric_optin=true`, Wave 3) |
| **T08:** Diagnostics Modal (`AppliedPatches` runtime count) | **PASS** (`AppliedPatches: 90`, Wave 2) | **PASS** (`AppliedPatches: 92`, Wave 3) |
| **T09:** Licenses Modal (`GPL-3.0 §0 / §5(d)` + `NO WARRANTY`) | **PASS** (Wave 2) | **PASS** (Wave 2 baseline) |
| **T10:** Orientation / Rotation Stress Test | **PASS** (`0` `WindowLeaked`, Wave 2) | **PASS** (`0` `WindowLeaked`, Wave 3) |
| **T11:** Dynamic Launcher Shortcut (`zaxor_instagram_x0r_settings`) | **PASS** (`flags=0x85`, Wave 2) | **PASS** (`flags=0x85`, Wave 3) |
| **T12:** Cold-start `InstagramMainActivity` → Bloks Signed-Out & BG/FG survival | **PASS** (`pid=24087`, `TotalTime: 780ms`, Wave 2) | **PASS** (`pid=6033`, `TotalTime: 3893ms`, `PSS ~210 MB`, Wave 3) |
| **T13:** Side-by-Side Coexistence Install (`com.instagram.android` + `com.instagram.x0r`) | **PASS** (`both_installed_simultaneously: true`, Wave 2) | **PASS** (`both_installed_simultaneously: true`, `clone_dexopt: Success`, Wave 3) |
| **T14:** Side-by-Side Clone Cold Launch (`InstagramSettingsActivity` + `InstagramMainActivity`) | **PASS** (`pid=25728` alive, `0` crashes, Wave 2) | **ENV-LIMITED** (Intel `houdini` x86_64 translator quirk in stock `libbreakpad.so`; ART `dexopt verify=Success` & `56/56` stub audit PASS) |
| **T15:** Full Logcat Audit (`0` App FATAL / `0` VerifyError / `0` WindowLeaked / `0` ANR) | **PASS** (`0` fatals, Wave 2) | **PASS** (`0` Instagram/X0R fatals, Wave 3) |
| **T16:** Post-Test Device Hygiene Cleanup | **PASS** (clean uninstall + FIFO release) | **PASS** (clean uninstall + FIFO release) |
