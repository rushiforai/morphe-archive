# Pre-Release Engineering & Verification Checklist (`RELEASE_CHECKLIST.md`)

> **Verification Cycle:** **Wave N** — Global Premium Edition (`Aurora X0R v3.0`: 38 Languages + 4 RTL, Unified Privacy-Preserving In-App Support Center across ALL 14 Apps, WCAG 2.2 AA Hardening, & GitHub Issues `#15` / `#16` / `#18` / `#19` Resolution; atop `v1.65.0` → `v1.66.0`)  
> **Verification Date:** `2026-12-08 (UTC+7)`  
> **Overall Release Readiness:** **GO / VERIFIED**

---

## 1. Automated Static, Build, Unit-Test & API Gates

| Gate | Command / Tool | Observed Result | Status |
|---|---|---|---|
| **Global 38-Language Localization & RTL Gate** | `python scripts/localization_quality_gate.py --strict` | `38 locales (4 RTL: ar,fa,he,ur) × 173 keys = 6,574 verified strings`, `threads_tsv=11`, `gen_aurora_l10n.py --check` sync, `errors=0`, `warnings=0` | **PASS** |
| **In-App Support Center & 14-App Coverage Gate** | `python scripts/support_center_gate.py --strict` | `14/14 apps verified` (Support Center + 38-Language Picker + RTL + 16 Redaction patterns + Truthful Unconfigured Telegram + Comment-stripped zero-logcat/zero-fabricated-t.me scan), `errors=0`, `warnings=0` | **PASS** |
| **Executable Feature Gap & Candidate Accountability Gate** | `python scripts/feature_gap_gate.py --root . --strict` | `apps=14`, `live_patches=1184`, `candidates=1506` (`0` unresolved), positive GPL-3.0 SPDX allowlist & exact `owner/repo` `NOTICE` check, `blockers=0`, `warnings=0` | **PASS** |
| **Automated Quality, Non-Root, Secret & `I18N_BARE_CASE_FOLD` Gate** | `python scripts/portfolio_quality_gate.py --root . --strict-warnings` | `prod_files=2035`, `secret_files=2347`, `so_16kb=1/1`, zero `su`/`logcat` subprocesses, `blockers=0`, `warnings=0` | **PASS** |
| **Discord ES5 / Strict-Mode / ReDoS Unit Tests** | `node scripts/test_discord_bootstrap.mjs` | All assertions green (incl. Wave M `+26` superset, frozen strict-mode & ReDoS guards) | **PASS** |
| **Device Coordinator Unit Tests** | `python scripts/test_device_coordinator.py` | `8 / 8` OK (`0.036s`) | **PASS** |
| **Full Multi-Module Gradle Tests, BuildAndroid & AnimalSniffer API 26** | `.\gradlew.bat --no-daemon test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList` | **BUILD SUCCESSFUL (`1m 45s`, `769` actionable tasks)** — all **15 extension modules** + `shared-ui` (`AuroraDesignSystemTest` ReDoS/WCAG/38-locale/Redactor) + `LocketLiveMusicReaderTest` (Issue `#19`) + `InstagramExtensionTest` (Issue `#15`) + `MessengerExtensionTest` (Issue `#16`) + `:patches:test` PASS, **`0` AnimalSniffer API 26 violations** | **PASS** |

---

## 2. Independent Specialist Reviews (Wave N — Triple Round 2 `APPROVED`)

| Specialist | Scope Audited | Findings Remediated | Verdict |
|---|---|---|---|
| **Independent `code-reviewer`** | Full Wave N diff across `shared-ui/` (Aurora v3.0), all 14 extensions, `MessengerHookEngine.kt` (`#16`), `InstagramHookEngine.kt`/`SetupAndCoexistencePatches.kt` (`#15`), `ChangeAppNamePatch.kt`, `LocketPatchesLogger.java`, CI gates | Round 1: `2` P0, `8` P1, `6` P2, `5` P3 — **100% P0/P1 + P2/P3 resolved** (wide-register high-half `writesRegister`, `referencesAnyRegister` subtype order, `hasBackwardJumpFromTail` incl. switch payloads, `InboxLoaderCoordinator` exact method binding, `OpaqueParcelable` `"thread"`/`4096B`/`dataAvail==0`, bidirectional 38-locale sync in Locket/Maps/Zalo/Threads, XML `formatted="false"` escaping, Support Center debounce flush & detach cleanup) | **Round 2: `APPROVED`** (`0 P0 / 0 P1`) |
| **Independent `security-auditor`** | Full Wave N diff: `AuroraRedactor`, `AuroraDiagnosticReport`, `AuroraSupportCenterDialog`, `FLAG_SECURE`/AppLock dialog dismissal, `OpaqueParcelable`, CI gates, non-root purity | Round 1: `0` Critical, `2` High, `3` Medium, `2` Low — **100% resolved** (50 KB ReDoS `25,600ms → 41.9ms`, 11/11 redaction PoCs closed across PEM/headers/userinfo/camelCase JSON/Meta cookies/E.164/UUID/desktop paths, `openHttpsUrl` strict early-return + `EXTRA_IS_SENSITIVE`, `MapsAppLock`/`MapsWindowSecurity`/`Netflix`/`SoundCloud` secure host & dismissal wiring, `logcat` subprocess eliminated from `LocketPatchesLogger`, comment-stripped full-tree CI gates) | **Round 2: `APPROVED`** (`0C / 0H / 0M`) |
| **Independent `accessibility-auditor`** | WCAG 2.2 AA contrast math, touch targets, TalkBack roles/focus/live-regions, keyboard focus rings, RTL mirroring & `1.5x–2.0x` font reflow across all 14 apps | Round 1: `4` P0, `7` P1, `4` P2, `2` P3 — **100% resolved** (`textMuted >= 4.5:1` across all 15 presets/surfaces, `>= 3.0:1` Switch/Slider tracks, `state_focused` rings, `48dp` swatches/buttons/stars, `makeSwitchRow` single TalkBack stop, `ACTION_SET_PROGRESS`, full-opacity Telegram card, `fontScale >= 1.5x` vertical reflow, `setMarginStart`/`setMarginEnd` RTL conversion across all dialogs) | **Round 2: `APPROVED`** (`0 P0 / 0 P1`) |

---

## 3. Verified Signed Patched APKs (14 / 14 Targets Across All 14 Apps — Wave N)

Built with `morphe-desktop-2.6.3-all.jar patch --validate` (signed with `morphe.keystore`), verified with Android SDK Build Tools `36.0.0` (`apksigner verify`, `dexdump -c` on all **`221 / 221`** DEX files, `14/14` `auroraV3=4/4` bytecode presence, `aapt2 dump permissions` diffed against stock showing **`0` forbidden permissions added**, and `3/3` Instagram Issue `#15` static checks):

| # | Target | Package Name | Size (MB) | `dexdump -c` | `auroraV3` | `apksigner` | Added Forbidden Perms | Patched APK SHA-256 |
|---|---|---|---:|---:|---:|---:|---:|---|
| 1 | **Instagram `457.0.0.55.73` Clone (`#15` Fix)** | `com.instagram.x0r` | `169.44` | `36/36 PASS` | `4/4` | `RC=0` | `0` | `F768AE6E1A96D56017CF01BB042E63880D214C428DA65A188E0E93775138770A` |
| 2 | **Messenger `589.0.0.118.98` Clone (`#16` Fix)** | `com.facebook.orca.x0r` | `114.62` | `21/21 PASS` | `4/4` | `RC=0` | `0` | `396C8410914EB47680FFA878F0B35445C72149CDA414C025652230063B44FB68` |
| 3 | **Chess.com `4.10.33` (`#18` Verified)** | `com.chess` | `223.51` | `10/10 PASS` | `4/4` | `RC=0` | `0` | `385B2A5C49B61A3769EC40E6ECE609C0578694124D840C5BD54AB391373AF4FF` |
| 4 | **Facebook `589.0.0.103.55` Clone** | `com.facebook.katana.x0r` | `140.03` | `36/36 PASS` | `4/4` | `RC=0` | `0` | `F9C9A1EF328A026E2227800B8DF666F4FB721B57C2378F63833FACB6AF34921B` |
| 5 | **Discord `356.11` Clone** | `com.discord.x0r` | `248.22` | `5/5 PASS` | `4/4` | `RC=0` | `0` | `2D6722FB2CD99952E9938B789922E1668157E7542A8A888DAD968EEA706D093F` |
| 6 | **SoundCloud `2026.12.03`** | `com.soundcloud.android` | `54.21` | `12/12 PASS` | `4/4` | `RC=0` | `0` | `C9E7CA139FB070781140DA85AA39EED4B2EDBDD95F6802EB989777E2A2D6DB20` |
| 7 | **Spotify `9.2.6.2785` Clone** | `com.spotify.music.x0r` | `155.88` | `16/16 PASS` | `4/4` | `RC=0` | `0` | `6E09ECD063DA61B77EE08CBAA5D46546F5D63451C1CE966E152ADF59C14EE1FF` |
| 8 | **Locket Widget `1.247.3` (`#19` Fix)** | `com.locket.Locket` | `193.34` | `7/7 PASS` | `4/4` | `RC=0` | `0` | `16EB7941B81CC8E5A1E7F27389C7B6BC751EDBCD322F99E9E9E825602F9A604F` |
| 9 | **Zalo `26.12.01` Clone** | `com.zing.zalo.clone` | `178.77` | `8/8 PASS` | `4/4` | `RC=0` | `0` | `2CFD47C2A5BE6E0F215E41C874C0E1AEC464DFBB3F9828E1AD6263C8AE4860B2` |
| 10 | **Google Maps `26.49.00` Clone** | `app.zaxor.android.apps.maps` | `267.26` | `14/14 PASS` | `4/4` | `RC=0` | `0` | `1DB2834AF9CD88A7FFCA7F017E7E6A627F50EB22A52C6CFA6A4BBFD2CC223DFC` |
| 11 | **Threads `457` ARM64 Clone (`labelRes` Fix)** | `com.instagram.barcelona.zaxor` | `162.05` | `24/24 PASS` | `4/4` | `RC=0` | `0` | `AE4AB963C3096060ECFC13263DA07351B8D9D308E92DCF28F010AC411421753C` |
| 12 | **Netflix `9.95.0` (RTL Polish)** | `com.netflix.mediaclient` | `62.24` | `8/8 PASS` | `4/4` | `RC=0` | `0` | `5470BF87CD7A83C40B17A59B8787EB13AD2A02D2EF01F985DDA9A89E9F3A6FED` |
| 13 | **Tinder `17.46.1` Clone** | `com.tinder.x0r` | `92.93` | `13/13 PASS` | `4/4` | `RC=0` | `0` | `8E464A09530E3DAFC793E40F766127CFF729305885C9D58DD9DEDB5C9A8CB0FB` |
| 14 | **Google Photos `8.3.0` Clone** | `com.google.android.apps.photos.x0r` | `216.32` | `11/11 PASS` | `4/4` | `RC=0` | `0` | `B66D5AC6E795F2F0943ACC9BE82284A95932077BFFB6996FEF7686CD9F834E75` |

---

## 4. FIFO-Coordinated Real-Device E2E & Live Visual QA (Wave N)

Exclusive device locks acquired, heartbeated, and cleanly released via `scripts/device_coordinator.py` (`released=True`, `next_queued_job_id=None`):

### Physical ARM64 Android 15 (`49d8c506`, Xiaomi 12T Pro `22081212G`, API 35, 120Hz)
- **14 / 14 Apps PASS (100% — `ART verify=Success`, all 14 live PIDs alive, `0` FATAL EXCEPTION / `0` VerifyError / `0` Resources$NotFoundException / `0` IllegalAccessError / `0` ActivityNotFoundException, all 10 personal stock Play Store apps 100% untouched):**
  - `Instagram Clone (#15)` (`pid=30573`, `368.1 MB`, **`p50=5ms`**, cold-start screenshot `10/10`) · `Messenger Clone (#16)` (`pid=4278`, `330.5 MB`, **`p50=6ms`**) · `Chess (#18)` (`pid=5620`, `358.5 MB`, `p50=5ms`) · `Facebook Clone` (`pid=16409`, `312.6 MB`, `p50=14ms`) · `Discord Clone` (`pid=17176`, `325.7 MB`, `p50=5ms`) · `SoundCloud` (`pid=17935`, `282.1 MB`, `p50=5ms`) · `Spotify Clone` (`pid=18647`, `294.0 MB`) · `Locket (#19)` (`pid=24083`, `319.0 MB`, **`p50=6ms`**) · `Zalo Clone` (`pid=19583`, `278.6 MB`, `p50=8ms`) · `Maps 26.49 Clone` (`pid=20172`, `382.3 MB`, `p50=8ms`) · `Threads ARM64 Clone` (`pid=20545`, `231.6 MB`, `p50=6ms`) · `Netflix` (`pid=24826`, `236.1 MB`, **`p50=6ms`**) · `Tinder 17.46.1 Clone` (`pid=21631`, `209.3 MB`, `p50=5ms`) · `Photos Clone` (`pid=22174`, `288.2 MB`, `p50=5ms`).
- **Live Multilingual / RTL / Support Center Visual QA:** Verified live on Android 15 — Vietnamese LTR Hub (`8.5/10`), 38-Language Picker (`38 ngôn ngữ đã xác minh • Hỗ trợ RTL`), live Arabic RTL Hub mirroring (Support Center mirrored `x=876 → x=344`, `\u20665 / 9\u2069` BiDi fixed), Arabic RTL Support Center (`9.0/10`, verified `nguyenngocanhtuwork@gmail.com`, GitHub Issues/Project, truthful unconfigured Telegram, `mailto:` & `https://` intents resolved via `cmd package resolve-activity`), Bug Report Form (`8.5/10`), and Editable Redacted Preview (`9.5/10`, zero raw secrets/serials).
- *(Honest Hardware Matrix Note: Genuine Non-Root Android 12L emulator `127.0.0.1:16544` was offline during the Wave N run (`adb devices` listed only `49d8c506`); non-root purity is strictly enforced by `portfolio_quality_gate.py` `blockers=0` + `support_center_gate.py` `errors=0` + AnimalSniffer API 26 `0` violations + Wave L live `SU=NO_SU` baseline.)*

---

## 5. Git, Release & Remote CI Checklist
- [x] Branch `feat/wave-n-global-premium` clean atop `v1.65.0`; `gradle.properties` untouched so `release.yml` semantic-release auto-cuts `v1.66.0`.
- [x] Temporary scratch/APK artifacts and untracked `Ultimate_APK_Patch_GOAL_Adaptive_BOOST.txt` strictly excluded from git commits.
- [x] All persistent documentation registries harmonized (`docs/ISSUE_REGISTRY.md`, `docs/LOCALIZATION_GUIDE.md`, `docs/TRANSLATION_GLOSSARY.md`, `docs/TRANSLATION_STATUS.md`, `docs/SUPPORT_CENTER.md`, `docs/PRIVACY_AND_DIAGNOSTICS.md`, `docs/AURORA_DESIGN_SYSTEM.md`, `docs/APP_REGISTRY.md`, `docs/PORTFOLIO_REGISTRY.md`, `docs/RELEASE_CHECKLIST.md`, `docs/REQUIREMENTS_REGISTRY.md`, `README.md`).
- [x] Ready for fast-forward merge into `main`, push to `origin/main`, remote GitHub Actions (`CI`, `CodeQL`, `Release` `v1.66.0`) verification, and post-release replies on Issues `#15`, `#16`, `#18`, and `#19`.
