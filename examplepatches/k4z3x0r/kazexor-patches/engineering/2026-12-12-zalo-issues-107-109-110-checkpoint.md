# 2026-12-12 Zalo Community Issues #107, #109, #110 Resolution Checkpoint

## Summary
- **Branch:** `dev`
- **Issues Addressed:**
  1. **Issue #107 (`haivutaptap01-maker`):**
     - Fixed grey top bar seam on AMOLED Black (`AmoledThemePatch.kt`: changed shared header/nav token `BAR` from `#ff121212` to true AMOLED `#ff000000`, softened `Dark_ItemBackgroundPinChat` to `#ff0a0a0a`, and remapped Zinstant `#121212` payloads in `AmoledTheme.java`).
     - Added 2 clean-room monochrome Black Zalo adaptive launcher icons (`black_classic` / `BlackClassic` — `#000000` bg, `#FFFFFF` bubble, `#000000` wordmark; and `black_inverted` / `BlackInverted` — `#FFFFFF` frame, `#000000` bubble, `#FFFFFF` wordmark) with 4x supersampled adaptive/monochrome/legacy/notification PNG layers in `patches/src/main/resources/zalo/icon/{black_classic,black_inverted}/`, registered in `CustomAppIconPatch.kt` and `CustomIcon.java`.
     - Harmonized Dark/AMOLED Crystal Prism Glass optics in `LiquidGlassNav.java` (`DARK_GLASS_BASE_COLOR = 0xFF0A0D12`, `#000000` Full-Bleed backdrop base, obsidian dark tint `0x18..0x30`, `blur <= 2.4dp`, `dispersion <= 0.08f` eliminating rainbow rim artifacts on circular QR/`+` buttons).
  2. **Issue #109 (`Sevenyk9z`):**
     - Fixed Full-Bleed Floating Liquid Glass status-bar collision & inverted vertical order where native top tab strips (`Ưu tiên / Khác` `ZdsTabBar`, Timeline `TimelineTabsHeaderContainerLayout` / `tab_header_container`, Contacts `chip_tabs_container`) rendered at `y = 0` overlapping the status bar above the floating Search pill.
     - Updated `LiquidGlassNav.Screen` (`shiftTopDown` via `MarginLayoutParams.topMargin` + `lastSyncedActionBarHeight` callback) and `InboxFilter.updateFullBleedTopOffset` / `applyInPlaceRowState` (`resolveInPlaceFullBleedPadTop`) so all top tab strips sit strictly below `zalo_action_bar` with zero dead gap whether `InboxFilter` is enabled or disabled.
  3. **Issue #110 (`Sevenyk9z`):**
     - Added native `ChatViewActionBarButton` 1-tap Message Blur Shield eye toggle directly in the Chat title bar (`MessageShield.java`, `ZaxorPrefs.MESSAGE_SHIELD_CHAT_HEADER` default `true`, synced in `SettingsBackup.java`, `MarkAsRead.java`, and `ZaxorSettingsPage.java`), automatically suppressing the redundant bottom-right floating pill inside chats while preserving Inbox pill and fallback behavior.

## Verification Ledger
| Check | Result | Details |
| :--- | :--- | :--- |
| `:extensions:zalo:testDebugUnitTest` | `PASS` | Includes updated `GlassConfigTest`, `InboxFilterTest` (`resolveInPlaceFullBleedPadTop`), `MessageShieldTest` (chat header eye + FAB suppression), `Wave10MegaSuiteTest` (16 icon presets), `ZaloCleanRoom20WaveTest` |
| `:patches:test` | `PASS` | All Kotlin patch & sync tests passed |
| `:patches:checkAndroidApi` | `PASS` | AnimalSniffer Android API 26 clean |
| `:patches:buildAndroid` | `PASS` | R8 minify + `.mpe` + `.mpp` (`SHA-256: 58EF813A41D0BD1E93741E049AF0ED7118CEEC5EA6388BDC68ADE8A1C9A3D455`) |
| `provenance_attribution_gate.py --strict` | `PASS` | `errors=0 warnings=0` |
| `portfolio_quality_gate.py --strict-warnings` | `PASS` | `blockers=0 warnings=0` |
| Morphe CLI `--validate` (57/57 incl. `True-Black OLED Static Theme`) + `zipalign -p 4` + `apksigner verify` | `PASS` | Signed clone APK SHA-256 `D2E731852801F1ED64625002E300FFF286743EE616099B875D79703445AFA4C1` |
| Physical Device (`49d8c506`, Xiaomi `22081212G`, Android 15, `com.zing.zalo.clone`, PID `14288`, `0` crashes) | `PASS` | Verified live: `BlackClassic` & `BlackInverted` aliases registered in `PackageManager`; Issue #110 Chat Header Eye toggle + GPU blur + zero FAB (`zalo_issue110_chat_header_eye.png`); Issue #109 Full-Bleed Timeline (`zalo_issue109_fullbleed_fixed.png`) & Contacts (`zalo_issue109_contacts_fixed.png`) cleanly below floating Search bar with zero status-bar overlap |
| Physical Device Dark AMOLED Visual Check | `MANUAL_TEST_REQUIRED` | Device Zalo clone uses internal Light theme override; `AmoledThemePatch` 57/57 application verified via Morphe CLI `--validate`, awaiting reporter confirmation in Dark/AMOLED mode on `#107` |
