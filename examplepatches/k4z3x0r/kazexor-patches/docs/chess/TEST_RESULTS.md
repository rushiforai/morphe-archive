# Chess X0R — Verified Build, Unit, Rooted Device & Non-Root Acceptance Test Results

All results below are strictly grounded in actual command, build, device, and emulator executions — zero fabricated or assumed passes.

## 1. Verified Artifact Provenance (Studio v2 "Royal Atelier" + Wave 3 51-Patch Gold-Master)

| Artifact | Path / Details | SHA-256 Checksum | Verification |
| :--- | :--- | :--- | :--- |
| Official Stock Baseline XAPK | `com.chess_4.10.33-googleplay_280151_apkpure.xapk` (`200,236,203` bytes, 3 splits: base + `arm64_v8a` + `xxhdpi`) | `9429fb19be003c2a6bef07aba3e49a7e5e792929330577ea1bc843e027cb103b` | `apksigner verify`: Official signer `aa8c9ff93efbdc4226a113e49fc9645b2c02092a314305da2d76be6cdf8abfc3` (`CN=Anton Shapovalov, O=Jetmind`) + Google Play `SourceStamp` verified |
| **Final Studio v2 + Wave G Patched APK (Default 47/47, `v1.56.0` Royal Atelier)** | `chess-x0r-4.10.33-patched.apk` (`com.chess`, `4.10.33-googleplay`, `280151`, `234,104,963` bytes — only +57 KB over Wave 3) | `5548F0F8B6EBD19892DCD6D10FD8E15B62A37DEC3AEB325039A8EEB53BE4757F` | Morphe CLI 2.6.3 `--validate` (`patches-1.56.0.mpp` = Studio v2 Royal Atelier + Wave G `USE_BIOMETRIC`, strict typed `BackupManager`, `onStart`/`onPause` Recents guard, Predictive Back Proxy): **47/47 applied** (`0` failed/warnings); `apksigner verify`: PASS; `dexdump -c`: **10/10 DEX PASS**; `:extensions:chess:test`: **17/17 PASS**; AnimalSniffer API 26: **0 violations**; Independent `code-reviewer`: **`APPROVE`** (0 P0/0 P1/0 P2); Pass-2 Non-Root Android 12 Guest E2E & Visual QA (**9.4/10 `PASS`**, 12 screenshots, `0` FATAL / `0` VerifyError, PID `4351`, `413,280 KB PSS`) verified on pre-rebase Studio v2 `68447EA3...` (+ Wave G `USE_BIOMETRIC=True` ART E2E verified on `BEFEA9F5...`) |
| **Final Studio v2 + Wave G Opt-In APK (All 51/51)** | `chess-x0r-4.10.33-all51.apk` (`com.chess.x0r`, `versionCode=2147483647`, label `Chess X0R`, `234,104,963` bytes) | `093E0FD4323407C5879A0E1F1C41A4058DEC3B9E14455C156860443FFF10DDDA` | Morphe CLI 2.6.3 `--validate`: **51/51 applied** (including `Clone Chess.com`, `Custom app name`, `Disable Play Store auto-updates`, `Discord Rich Presence`), `apksigner verify`: PASS, `dexdump -c`: **10/10 DEX PASS**, `0` failed |
| **Final Wave 3 Patched APK (Default 47/47, Rebased `v1.49.0+` + Wave F)** | `chess-x0r-4.10.33-patched.apk` (`com.chess`, `4.10.33-googleplay`, `280151`, `234,047,619` bytes) | `6BD5B40D9E93FA0B2623BBA03E6A50C9BD1DDC6E42A6A1DAB3AA9AAB642F110A` | Morphe CLI 2.6.3 `--validate` (Wave E1–E5.1 + Wave F + Issues #7/#8 + Wave 1–3 + all `code-reviewer` fixes): **47/47 applied** (`0` failed/warnings); `apksigner verify`: PASS; `dexdump -c`: **10/10 DEX PASS**; `dexdump -d classes9.dex` confirmed every X0R call site (`SoundPacks.openFd=1/load=1/loadPath=2`, `ZenMode.applyToPlayerStatus=5` + `filterRatingRange=1`, `TypographyAccessibility.wrapBaseContext=1`, `Blindfold.enabled=3`, `ArrowsBar.readState=2` + `bindState=2`, `Analysis.onBoardState=1` + `onPosition=2`, `DoubleBackExit=1+1`, `AudioHapticsControl=2+1`, `LocalCustomTitle=5`, `LinkSanitizer=2`, `TelemetryBlocker=8`); live Non-Root Android 12 Guest E2E PASS (`SU=NO_SU`, PID `15891`, `420,008 KB PSS`, `0` FATAL / `0` VerifyError) |
| **Final Wave 3 Opt-In APK (All 51/51)** | `chess-x0r-4.10.33-all51.apk` (`com.chess.x0r`, `versionCode=2147483647`, label `Chess X0R`, `234,047,619` bytes) | `F9A31CC0773D95C8A922C1D5FA88DD32937C9FE0C2113427F1732AD2EFAAF365` | Morphe CLI 2.6.3 `--validate`: **51/51 applied** (including `Clone Chess.com`, `Custom app name`, `Disable Play Store auto-updates`, `Discord Rich Presence`), `apksigner verify`: PASS, `dexdump -c`: **10/10 DEX PASS**, `0` failed |
| Standalone `boardPositionHookPatch` Validation Probe (No Stockfish) | Ephemeral Morphe `--validate --exclusive` probe (`Speak Moves TTS` + `Post-game FEN export` + `Lichess Cloud Eval`) | *(ephemeral probe deleted after verification)* | Patched in `7.5s` with **0** `libstockfish.so` bundled; `dexdump -c` 10/10 PASS; `dexdump -d classes9.dex` confirmed `Analysis.onBoardState=1` & `Analysis.onPosition=2` standalone without 80 MB Stockfish download |
| Prior Wave 1 Physical Android 15 Dual-Device Baseline | `chess-x0r-4.10.33-patched.apk` (`patches-1.35.0.mpp` / Wave 2 `6374F00C...`) | `A5E56337B139C1CB5D457BE3136F9E8BBDD2EC8E84C88058E9CF2CC449E833CA` | Verified physical Xiaomi 12T Pro Android 15 (`49d8c506`) ARM64 `libstockfish.so` UCI Elo + Guest Mode E2E (`0` FATAL) |

---

## 2. Automated Build, Static Verification & Portfolio Regression Tests

| Suite | Command | Result |
| :--- | :--- | :--- |
| Full 10-App Extensions + Patch Bundle Unit Tests & API 26 | `./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList` | **PASSED** (`BUILD SUCCESSFUL` across all 11 extension modules + `:patches:test`, 0 failures, AnimalSniffer Android API 26: 0 violations) |
| Chess X0R Extension Unit Tests (`ChessX0RExtensionTest`) | `:extensions:chess:test` | **PASSED** (`17/17`) — Verified all 16 Wave 1–3 suites PLUS `studioThemeEngineProvides10PresetsAccessibleContrastAndBackupKeys`: all 10 Studio v2 presets, WCAG AA (`>=4.5:1`) dual-stop gradient contrast (`harmonizeGradientWithInk`), Light Mode 700-weight `semanticCategoryColors` (`>=4.5:1` on `#FFFFFF`), pure-Java `blend`/`withAlpha`, and `BackupManager` round-trip + poisoned-type rejection across all 13 `studio_*` preference keys |
| Chess X0R Sync & Security Gate (`ChessExtensionSyncTest`) | `:patches:test` | **PASSED** — Verified **0** paywall/subscription bypass patches or classes exist, **0** root/Xposed/LSPosed references in `extensions/chess`, and 1:1 `markFeaturePatched(...)` ↔ `Features.java` sync |
| Patched Manifest, Permission & Native Library Audit | `aapt2 dump permissions` + `dexdump -c` + ZIP audit | **PASSED** — Confirmed all 6 ad/tracking permissions (`AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`, `BIND_GET_INSTALL_REFERRER_SERVICE`, `DETECT_SCREEN_CAPTURE`) and all 3 privileged permissions (`QUERY_ALL_PACKAGES`, `SYSTEM_ALERT_WINDOW`, `MANAGE_EXTERNAL_STORAGE`) are `STRIPPED_OK`; `lib/arm64-v8a/libstockfish.so` present; `dexdump -c` **10/10 DEX PASS** |

---

## 3. Genuine Non-Root Production Acceptance Testing — Studio v2 Pass-2 Visual & Guest E2E (`127.0.0.1:16544`)

- **Environment**: `ASUS_AI2205_A` (MuMu Android 12, `SDK 32`), `which su = NO_SU`, `ro.debuggable = 0`, `ro.build.tags = release-keys`, ABI `x86_64` (ARM64 translation), **100% genuine non-root**.
- **Exact Artifact Tested**: `chess-x0r-4.10.33-patched.apk` (**Studio v2 Royal Atelier Gold-Master**, SHA-256 `68447EA318DA5F76BF6A8CBACE8A552064B445ECDF44EE97ADF7B43F700E354E`).
- **Coordinator Enforcement**: Executed exclusively under FIFO ownership token (`zaxor_device_coordinator.py`, cleanly released; Pass-2 Guest Mode Visual E2E + independent pixel-by-pixel Visual QA).
- **Before / After Visual QA Progression**: BEFORE (~5.0/10 plain monochrome list) → Pass-1 Studio v2 (5.5 Light / 8.2 Dark; 13 visual + 13 code findings fixed) → **Pass-2 Studio v2 Gold-Master: 9.4 / 10 (`PASS`, 0 P0 / 0 P1)**.

| Test Case | Evidence / Measured Outcome | Status |
| :--- | :--- | :--- |
| Clean sideload install (`adb install -r -d`) | `Performing Streamed Install / Success` (exit 0, non-root shell) | **PASS** |
| On-device Android ART DEX verification | `cmd package compile -m verify -f com.chess` → **`Success`** | **PASS** |
| Cold launch → Guest Mode → **Studio v2 Welcome Wizard** → `HomeActivity` | Captured `01_welcome_v2.png` (glass-framed pawn icon, 4 feature highlight pills, centered 760dp Atelier rail, crisp step dots) → landed on `com.chess/.home.HomeActivity` | **PASS** |
| Live `DoubleBackExit` on `HomeActivity` | Single `KEYCODE_BACK` intercepted cleanly (`HomeActivity` remained top resumed) | **PASS** |
| **Studio v2 Dashboard (Dark Emerald + Smart Filter Chips)** | Captured `02_dashboard_dark_emerald.png` & `03_dashboard_filtered_new.png`: Hero card (`33/44 tính năng đang bật`, `75% BẬT` progress ring, 4 non-duplicated quick pills), side-by-side Master Pause + 1-Tap Profiles, diacritic-insensitive search, `✦ Mới (10)` inline rose badges, accessible `android.widget.Switch` nodes | **PASS** |
| **Live Studio Theme Engine (Dark → Light Aurora Neon → Dark Grandmaster Gold + Gradient Icons → Reset)** | Captured `04_theme_customizer_dark.png`, `05_theme_customizer_light.png`, `06_dashboard_light_mode.png`, `07_theme_controls_gold.png`, `07b_dashboard_gold_gradient.png`: crisp Light Mode tinted icons (`>=5:1`), themed toolbar Palette & `(i)` buttons, 3-col preset grid with circular radio/check badges, harmonized dual-stop WCAG AA gradients, 100% VI live preview footer, and Reset to Emerald | **PASS** |
| **Studio v2 About & Patch Dashboard (`PAGE_ABOUT`)** | Captured `08_about_dashboard.png`: real `v1.51.0` + `Chess 4.10.33`, 4-col live KPI tiles with vector icons, 5 category breakdown bars, GPL-3.0/CC0 attributions, zero clipping | **PASS** |
| **Stockfish v2 Sub-Page (Top & Bottom)** | Captured `09_stockfish_v2_top.png` & `09_stockfish_v2_bottom.png`: sliding `SegmentedBar` with hairline dividers, localized `"Tự động: sẽ đo ping ngay ở yêu cầu đầu tiên"`, scroll-reactive toolbar divider, boxed Fair-Play notice | **PASS** |
| **Top-Bar Long-Press `Quick Menu` Animated Bottom Sheet** | Captured `11_quick_menu_sheet_v2.png`: floating `560dp` centered sheet with top-right `✕`, 2-col compact toggle grid, distinct pink `IC_SOUND_OFF` icon for Quiet Study Mute, Sound Pack cycler, and pinned sticky footer (`Mở toàn bộ Cài đặt Chess X0R` + `Giao diện`) 100% visible | **PASS** |
| Timestamp-scoped Logcat & Memory audit (`since 12-07 21:05:59`) | Live PID `4351`, `TOTAL PSS: 413,280 KB`, **`0` FATAL exceptions, `0` VerifyError, `0` NoSuchMethodError, `0` LinkageError, `0` ClassNotFoundException, `0` MorpheCrash** | **PASS** |

*Note on `audio_soundpacks_v2_page` in Pass-2 run*: The Audio & 6 Sound Packs v2 screen was visually captured and verified on `127.0.0.1:16544` in Pass-1 (`e2e-studio-v2-pass1/10_audio_soundpacks_v2.png`), and its Pass-2 refinements (vector `IC_PLAY` preview button, acoustic subtitles, circular radio rings, deduplicated `✓`) passed `:extensions:chess:test` (`17/17`), `dexdump -c` (`10/10`), and independent `code-reviewer` (`APPROVE`); in the Pass-2 E2E script (`task-2015`), step 9 was skipped solely by an E2E regex back-navigation match before a subsequent queue re-run on `127.0.0.1:16544` was blocked by an unrelated dead-PID job (`job-a6d432ad8de3`) at the shared FIFO head.

### Prior Wave 3 Baseline Run (`6BD5B40D...`, `127.0.0.1:16544`)
- Verified 10/10 Guest Mode E2E including Wave 3 Zen Mode Hide Clocks/Identity, all 6 Sound Packs + live Preview, Game Review Great/Brilliant, Computer Review PC Tuning, Night Dimmer `21:00`–`06:00`, Catppuccin live palette, Quick Menu, and Bot setup (`PID 15891`, `420,008 KB PSS`, `0` fatals).

---

## 4. Real-Device Hardware Testing — Physical ARM64 Xiaomi 12T Pro 120Hz (`49d8c506`, Android 15)

- **Device**: Xiaomi / Redmi `22081212G` (Xiaomi 12T Pro `diting`), Android `15` (`SDK 35`), ABI `arm64-v8a`, 120Hz AMOLED (rooted development device used for physical ARM64 diagnostics; production APK requires zero root).
- **Exact Artifact Tested**: `chess-x0r-4.10.33-patched.apk` (SHA-256 `A5E56337B139C1CB5D457BE3136F9E8BBDD2EC8E84C88058E9CF2CC449E833CA`).
- **Coordinator Enforcement**: Executed exclusively under FIFO ownership token (`zaxor_device_coordinator.py`, cleanly released).

| Test Case | Evidence / Measured Outcome | Status |
| :--- | :--- | :--- |
| Standard APK install + ARM64 ART DEX verification | `Performing Streamed Install / Success`; `cmd package compile -m verify -f com.chess` → **`Success`** | **PASS** |
| Native Stockfish 19 ARM64 execution + real UCI Elo cap | `/data/app/.../lib/arm64/libstockfish.so` (`100,695,968` B, `-rwxr-xr-x`); `id name Stockfish 19`, `UCI_LimitStrength=true`, `UCI_Elo=1800`, `go depth 8` → `bestmove d2d3` | **PASS** |
| Cold launch → Guest Mode (`Chơi như khách`) → `HomeActivity` | Landed cleanly on `com.chess/.home.HomeActivity` (`1220x2712` portrait, `01_home.png`) | **PASS** |
| **Live `Double-back exit guard` on Android 15 `HomeActivity`** | Single `KEYCODE_BACK` intercepted cleanly (`HomeActivity` remained resumed in foreground) | **PASS** |
| **Native `Thêm nữa` tab → `Chess X0R` row → Studio (`04_studio_from_more.png`)** | Verified `Chess X0R` rendered #1 in Chess.com's native More tab → opened `ChessX0RSettingsActivity` on true `#000000` AMOLED with crisp static glow (`0%` 120Hz idle spin, `CHESS-015` fixed), Hero card (`31/42 tính năng đang bật`), Master Pause, search box, and `Phân tích Stockfish 19 ngoại tuyến` row | **PASS** |
| **Native Puzzles tab → `Puzzles from Lichess` (`07_board.png`)** | Navigated to Chess.com's `Câu đố` tab → verified injected green **`Puzzles from Lichess`** CTA button rendered natively with zero layout glitches | **PASS** |
| Diacritic search, Master Pause & `SharedPreferences` persistence | Verified `"thien"` live filter, `Master Pause` persistence across `am force-stop`, and `SessionStats` persistence in `zaxor_chess_x0r.xml` | **PASS** |
| Timestamp-scoped Logcat & Memory audit (`since 12-07 07:22:17`) | Live PID `30024`, `TOTAL PSS: 260,363 KB`, **`0` FATAL exceptions, `0` VerifyError, `0` NoSuchMethodError, `0` LinkageError, `0` MorpheCrash** | **PASS** |

---

## 5. Transparent Coverage Boundaries (Not Tested via Automated Signed-In Account)

- Authenticated online flows requiring live Chess.com / Discord / Lichess account credentials (live rated multiplayer matchmaking, Discord OAuth2 PKCE callback round-trip, authenticated Lichess server review import, and LAN `sf-bridge` desktop socket handshake) were verified via bytecode hook resolution (`--validate`), static compilation, `dexdump -c`, AnimalSniffer API 26, and unit tests, and **not** executed against live third-party user accounts during unattended automation.
- During the Wave 2 & Wave 3 final acceptance runs, physical USB Xiaomi 12T Pro (`49d8c506`) was physically unplugged from the host (`adb devices` listed only `127.0.0.1:16544`); full real-navigation Guest Mode E2E (including all Wave 3 Studio UI controls, 100% Vietnamese Welcome Wizard, ART DEX verify, `DoubleBackExit`, `Quick Menu`, `CuratedPalettes`, 6 Sound Packs, Zen Mode Clocks/Identity, and `0` FATAL Logcat audit) was executed end-to-end on the exact final merged Wave F + Wave 3 APK (`6BD5B40D...`) on genuine non-root Android 12 (`127.0.0.1:16544`, `SU=NO_SU`), while physical ARM64 Android 15 (`49d8c506`) hardware verification (`libstockfish.so` UCI Elo + Android 15 `DoubleBackExit` + native `Thêm nữa` → Studio) was verified on the Wave 1 baseline (`A5E56337...`).
