# 2026-12-12 Zalo Crystal Prism Glass UI Unification & Call Recording Chat-Timeline v2 Checkpoint

## Summary
- **Branch:** `dev`
- **Scope:**
  1. Unified **Crystal Prism Glass** optical pipeline (`CrystalGlassRimDrawable`, `resolveSurfaceCrystalBlurDp`, `resolveSurfaceCrystalRefractDp`, `resolveSurfaceCrystalDispersion`, `resolveSurfaceCrystalTintArgb`) across all Zalo glass surfaces: top Search pill + circular QR/`+` action buttons (`LiquidGlassNav`), Inbox Filter Tab Dock (`InboxTabDock`), 3-piece Chat Header & Composer (`ChatScreenGlass`), Conversation Long-Press Menu (`ConversationGlass`), and Android 12+ `FLAG_BLUR_BEHIND` hardware blur behind the floating Call Recording Chat Sheet (`RecordingLibrary`).
  2. Fixed Light-Mode underlay Z-order regression in `LiquidGlassNav.applyHeaderLook` by enforcing `elevation = 0f` on child-index-0 underlay glass lenses so search text, magnifying glass, QR, and `+` icons never get occluded.
  3. Upgraded `InboxTabDock` to clean iOS 26 segmented crystal style: auto-fit `WRAP_CONTENT` tabs (`64dp..128dp`), borderless pastel whisper + `5.6dp` colored jewel dots for unselected custom tags, vibrant Zalo-blue active sliding capsule, and vertical hairline separator before `+`.
  4. Added subtle sapphire-ice light-mode inner wash on active bottom-dock water droplet (`CrystalGlassRimDrawable`).
  5. Completed v2 Flagship Chat-Timeline Call Recording Viewer (`CallWaveformView` 28-bar interactive scrubber, `CallBubbleDrawables` vector icons & luminous Play/Pause orb, `RecordingLibrary` floating rounded chat sheet, asymmetric bubble tails, side-floating Share orb, and contextual tray).

## Verification Ledger
| Check | Result | Details |
| :--- | :--- | :--- |
| `:extensions:zalo:testDebugUnitTest` | `PASS` | Includes `GlassConfigTest` (unified crystal surface optics), `InboxFilterTest`, `CallRecordingIndexTest`, `RecordingLibraryUiRobolectricTest` |
| `:patches:test` | `PASS` | All Kotlin patch & sync tests passed |
| `:patches:checkAndroidApi` | `PASS` | AnimalSniffer Android API 26 clean |
| `:patches:buildAndroid` | `PASS` | R8 minify + `.mpe` + `patches-1.115.2-dev.1.mpp` |
| `provenance_attribution_gate.py --strict` | `PASS` | `errors=0 warnings=0` |
| `portfolio_quality_gate.py --strict-warnings` | `PASS` | `blockers=0 warnings=0` |
| Morphe CLI `--validate` + `zipalign -p 4` + `apksigner verify` | `PASS` | 56/56 patches applied on stock Zalo `26.12.01`; local test cert SHA-256 `8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0`; signed clone APK SHA-256 `F41DDF5ADE8E7D633C822C3AEED0C8712BBE208D007E5204C637C0EE693F2844` |
| Physical Device (`49d8c506`, Xiaomi `22081212G`, Android 15, `com.zing.zalo.clone`) | `PASS` | Live screenshots verified: Light Mode main inbox (search pill, QR/`+`, auto-fit filter bar, bottom dock sapphire droplet), `My Documents` 3-piece glass chat header & composer, and long-press crystal context menu with `Cuộc gọi ghi âm` row |
| Physical Device Dark Mode Visual Check | `MANUAL_TEST_REQUIRED` | Device Zalo clone uses internal Light theme override; verify in-app Dark theme switch directly on device |

## Follow-up v4 Polish — Ultra-Clear Crystal Dock, Sapphire Circular Lenses & Clean Native Inbox Default
- **Visual Calibration:**
  1. Lowered floating bottom dock optical mist (`resolveDockBlurDp` cap `1.8dp`, light glass veil `0x14..0x2A`, `refract = 13.5dp`, `bevel = 15.5dp`, `falloff = 1.65f`, soft sapphire shadow `5dp`) and replaced dark grey hairline with whisper-soft ice-blue rim (`0x20184688`) so underlying chats and photos bend transparently through the dock.
  2. Upgraded `CrystalGlassRimDrawable` light-mode droplet/circular lens styling to a crisp Zalo-blue perimeter rim (`#3B8BFF` → `#2979FF`) + bright crystal specular bevel + subtle sapphire inner tint (`0x180070FF`), applied to circular QR/`+` ActionBar lenses and the active bottom-dock water droplet.
  3. Tightened active dock water-droplet proportions (`GlassTabIndicator`: `COMPACT_PAD_Y_DP = 5f`, `MAX_COMPACT_DROP_WIDTH_DP = 52f`) for a compact glowing lens hugging the selected tab icon.
  4. Changed `InboxFilter` (`INBOX_FILTER_CHIPS`) default from `true` to `false` (and synced `ZaxorSettingsPage`), preserving Zalo's clean native `Ưu tiên | Khác` tab bar out of the box while keeping Glass Filter Chips opt-in in Zalo X0R Settings.
- **v4 Verification Ledger:**
  - `:extensions:zalo:testDebugUnitTest`, `:patches:test`, `:patches:checkAndroidApi`, `:patches:buildAndroid`: `PASS` (`patches-1.116.0.mpp` SHA-256 `8D34B68BD18EAA4CEE20CB60BC78ABD44BFBA1EE4FF53E38744020308342EB68`)
  - `provenance_attribution_gate.py --strict`: `PASS` (`errors=0 warnings=0`)
  - `portfolio_quality_gate.py --strict-warnings`: `PASS` (`blockers=0 warnings=0`)
  - Morphe CLI `--validate` (56/56 patches) + `zipalign -p 4` + `apksigner verify`: `PASS` (signed clone APK SHA-256 `8A02E61DFABFE987A09ED33E776B1D921DB3CB9F368BB75DDDEAA3312E52124E`, cert SHA-256 `8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0`)
  - Physical Device (`49d8c506`, Xiaomi `22081212G`, Android 15, `com.zing.zalo.clone`, PID `28382`, `CRASH_LOG_LEN=0`): `PASS` — verified both Inbox (`zalo_v4_reference_match.png`) and Timeline refractive backdrop (`zalo_v4_timeline_refract.png`).

## Follow-up v5 Polish — Default Crystal Glass Filter Bar Restored & Native Priority/Other Guarded Hidden
- **Changes:**
  1. Restored `InboxFilter.isEnabled(Context)` and `ZaxorSettingsPage` default to `true` per owner preference so the Crystal Prism `InboxTabDock` (`Tất cả · Quan trọng · Công việc · Gia đình · +`) replaces Zalo's native `Ưu tiên | Khác` row automatically out of the box (still live-toggleable in Zalo X0R Settings).
  2. Added layout-guard enforcement in `InboxFilter.bindListClearanceGuard` to re-hide `ZdsTabBar` whenever Zalo dynamically attempts to re-show it while `InboxFilter` is active.
- **v5 Verification Ledger:**
  - `:extensions:zalo:testDebugUnitTest`, `:patches:test`, `:patches:checkAndroidApi`, `:patches:buildAndroid`: `PASS` (`patches-1.117.0-dev.1.mpp` local build SHA-256 `1173620036FF3408469A0C5E2C84F746E32D97D4062604CE5E88B37FC823D941`)
  - `provenance_attribution_gate.py --strict`: `PASS` (`errors=0 warnings=0`)
  - `portfolio_quality_gate.py --strict-warnings`: `PASS` (`blockers=0 warnings=0`)
  - Morphe CLI `--validate` (56/56 patches) + `zipalign -p 4` + `apksigner verify`: `PASS` (signed clone APK SHA-256 `11ED5ADDFD7EE6602E40FC98F2807B585252C51898519B0673AA78A3C47C5197`)
  - Physical Device (`49d8c506`, Xiaomi `22081212G`, Android 15, `com.zing.zalo.clone`, PID `31355`, `CRASH_LOG_LEN=0`): `PASS` (`zalo_v5_filter_bar_restored.png`).
