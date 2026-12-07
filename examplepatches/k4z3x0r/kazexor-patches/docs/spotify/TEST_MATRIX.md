# Spotify X0R — Automated & Real-Device Test Matrix

## 1. Static, Unit & Bytecode Gates

| Gate ID | Verification | Command / Tool | Pass Criteria |
|---|---|---|---|
| `G-01` | Java Extension Unit Tests | `.\gradlew.bat :extensions:spotify:test` | 100% pass (**12/12** tests: URL sanitizer + Share Sheet `Intent.putExtra` + canonical URI, icon-font exclusion, Master Pause security count, Fisher-Yates & cooldown, Trash Bin JSON, A-B loop, Settings allowlist JSON + PIN redaction, VI/EN i18n search fold, MediaFilter) |
| `G-02` | Full 10-App Regression Suite | `.\gradlew.bat :patches:test :extensions:messenger:test :extensions:zalo:test :extensions:locket:test :extensions:maps:test :extensions:instagram:test :extensions:soundcloud:test :extensions:netflix:test :extensions:threads:test :extensions:chess:test :extensions:spotify:test` | 0 regressions across all **10 apps** (**127/127** Kotlin contract tests + all 10 testable extension JUnit suites) |
| `G-03` | Contract Sync & Compliance Gate | `SpotifyExtensionSyncTest` | **44** unique patches, **43/43** 1:1 `SpotifyFeatureId`↔`SpotifyPatchFeature`, all DEX bridges present, 0 hardcoded `Lp/*`, 0 root/DRM/piracy/ad-bypass/security-bypass tokens |
| `G-04` | Android API 26 Compatibility | `.\gradlew.bat :patches:buildAndroid` (`checkAndroidApi` AnimalSniffer) | 0 API >26 unguarded symbols after D8 desugaring |
| `G-05` | Multi-Config & Multi-Version Patching | `morphe-desktop-2.6.3-all.jar patch --validate` on `9.2.6.2785` (Config A/B/C) & `9.2.4.2659` (Config D) | Exit 0, 0 warnings, unique fingerprint validation passed across all 4 configs |
| `G-06` | Cryptographic Signature & DEX Structural Check | `apksigner verify --print-certs` + `dexdump -c` on all 16 DEX files per APK | `apksigner rc=0`, `16/16 DEX` valid (`bad=0`) |
| `G-07` | Shared-Device FIFO Coordinator Self-Tests | `python scripts/test_device_coordinator.py` & `python tools/device-coordinator/test_device_coordinator.py` | 100% pass |

## 2. Coordinated Real-Device Test Matrix (Dual FIFO Locks)

| Case ID | Target Device / Posture | Config / Package | Verified Behavior |
|---|---|---|---|
| `D-01` | Physical ARM64 Xiaomi 12T Pro (Android 15 SDK 35, 120Hz AMOLED, `49d8c506`) | Config C (All **44**, `com.spotify.music.x0r` side-by-side) | Clean side-by-side install next to user's `com.spotify.music` (0 provider/permission conflicts), user's `com.spotify.music` 100% untouched before & after |
| `D-02` | Physical ARM64 Xiaomi 12T Pro + Genuine Non-Root Android 12 (`127.0.0.1:16544`) | Config C (`44/44`) & Config B (`43/43`) & Config A (`23/23`) | On-device ART DEX verification `cmd package compile -m verify -f` (`rc=0 Success`) |
| `D-03` | Both Devices | Config C (`applied=43`) & Config B (`applied=42`) & Config A (`applied=22`) | Cold launch, `ZaxorSpotify: Spotify X0R initialized (... safeMode=false)`, live `Cosmos PlayerBridge attached (cx51)`, localized dynamic `ShortcutManager` shortcut |
| `D-04` | Both Devices | Config C & Config B | Floating emerald `X0R` pill attached to `SpotifyMainActivity` |
| `D-05` | Both Devices | Config C & Config B | Cold-start deep link `zaxor-spotify://settings`, pure VI UI, diacritic-free search (`"hen gio"`), dedicated `Xóa tìm kiếm` clear button |
| `D-06` | Both Devices | Config C & Config B | 3-way language round-trip (`Tiếng Việt → English → Auto → Tiếng Việt`) with 0 Vietnamese diacritic leaks in English mode |
| `D-07` | Both Devices | Config C & Config B | Category chips + ALL 10 interactive Studio sub-modals (`AudioStudio EQ`, `SleepTimer`, `ABLoop`, `TrashBin`, `Appearance`, `Stats`, `Backup JSON`, `Diagnostics`, `ComfortShuffle`, `AppLock PIN`) open & dismiss cleanly |
| `D-08` | Both Devices | Config C & Config B | WCAG 48dp Switch & full-row toggle persistence verified across `am force-stop` + relaunch (plus root-assisted `SharedPreferences` XML disk check on Xiaomi 12T Pro) |
| `D-09` | Both Devices | Config C & Config B | Lifecycle torture (Home/Resume 2x), baseline `dumpsys meminfo` PSS measurement, timestamp-scoped logcat audit (`0` FATAL, `0` VerifyError/NoSuchMethodError/ClassCastException/SecurityException, `0` ANR, `0` WindowLeaked), clean uninstall of test package |
