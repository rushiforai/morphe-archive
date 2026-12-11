# Zalo 26.12.01 Android 17 Light-Mode UI Hotfix Checkpoint (2026-12-11)

## Context & Evidence
- **Device under test (user-reported screenshots on `v1.99.0`):** Samsung `SM-S916B`, Android 17 (API 37), Zalo `26.12.01`, Light Mode, ~132 patches applied.
- **Patching status:** `v1.99.0` patched Zalo `26.12.01` cleanly (`ChatAvatarCometPatch` register fix confirmed live).
- **UI regressions observed across 4 real-device screenshots:**
  1. **Light-Mode Theme Inversion (`ZaloUi.isDarkMode(Context, View)`):** Fell through from authoritative `themeId == 0` into `findTextView(reference).getCurrentTextColor()`, seeing stock white-on-blue ActionBar titles (`Tìm kiếm`, `My Documents`, Search header) and active white `InboxTabDock` (`Tất cả`) text -> flipped Light Mode headers, status bar icons (`3:26`), `ChatFocusReader` pill (`↑ 📖 ↓`), and `InboxTabDock` into Dark Mode, causing white-on-white unreadable header text/icons and dark smoky `InboxTabDock`.
  2. **Non-Overlapping Backdrop Ghost Bleed & Transparent Base Sludge:** `LiquidGlassNav`, `ChatScreenGlass`, `SearchScreenGlass`, and `InboxTabDock` enabled `setSampleBelowSource(true)` / `setSampleNearestSourceEdge(true)` on headers/tabs positioned above non-overlapping scrollable content, teleporting `"Ưu tiên | Khác"`, `"Android 17..."`, `"Mini App đã sử dụng"`, and `InboxTabDock` upward into top pills. Additionally, `TAG_SEARCH_GLASS` set `backdropBaseColor = Color.TRANSPARENT`, evaluating transparent pixels as `(0, 0, 0)` in AGSL and producing muddy dark gray behind the top search bar.
  3. **Chat Header Misplaced Trailing Circle & Composer `Gallery` Colliding With `Aa`:** `ChatScreenGlass.findHeaderRightButton` stopped early at `getTrailingButton()` (an intermediate header slot at `x ≈ 58%` in "My Documents") instead of selecting the rightmost trailing action (`☰` at `x ≈ 92%`). That misplaced `pieces[2]` in the middle of the header AND caused the composer alignment code (`rightAction.setTranslationX(headerCenterX - baseActionCenterX)`) to yank the orange Gallery button ~320px left directly on top of the `RichTextToolbar` blue `Aa` button while truncating the center composer glass pill.
  4. **Surgical Header/Composer Contrast Protection:** Fixed Light Mode chat header icon tinting to target monochrome navigation & trailing action controls while skipping the middle title/avatar container (preserving user avatars and orange verified checkmarks) and removed blanket `ensureDarkSearchIcons(composerHost)` so colorful Gallery, active blue `Aa`, and blue Send icons keep their real colors.
  5. **`InboxFilter` / `InboxTabDock` Overlapping Row 0:** Added a geometric clearance guard (`InboxFilter.ensureListClearsDock` + `computeRequiredListTopPadding`) bound to layout changes on both dock and conversation list, preserving native padding, recovering if Zalo resets `paddingTop = 0`, and posting a `scrollBy` adjustment when row 0 is already laid out under the dock.

## Changed Files
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/ZaloUi.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/LiquidGlassView.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/PrismOpticsRenderer.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/FrostedGlassSurface.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/LiquidGlassNav.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/SearchScreenGlass.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/ChatScreenGlass.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/InboxTabDock.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/InboxFilter.java`
- Regression tests:
  - `extensions/zalo/src/test/java/app/zaxor/extension/zalo/ui/ZaloUiDarkModeRobolectricTest.java`
  - `extensions/zalo/src/test/java/app/zaxor/extension/zalo/navigation/liquidglass/ZaloPrismGlassTest.java`
  - `extensions/zalo/src/test/java/app/zaxor/extension/zalo/navigation/ChatScreenGlassTest.java`
  - `extensions/zalo/src/test/java/app/zaxor/extension/zalo/messages/InboxFilterTest.java`

## Verification Status (Rule 17 Honest Reporting)
- Full Gradle (`.\gradlew.bat test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --console=plain`): **PASS** (210 tasks, exit 0)
- Targeted rerun (`--rerun-tasks` on all 7 Zalo UI & Robolectric suites including `ZaloUiDarkModeRobolectricTest`): **PASS** (22 tasks executed, exit 0)
- Python CI gates (9/9: provenance, portfolio strict warnings, feature gap, return hooks, localization, support center, aurora perf, overlay audit, scripts unittest 36/36): **PASS**
- Physical device visual verification on SM-S916B Android 17 Zalo 26.12.01: **REAL_DEVICE_TEST_REQUIRED** (ready for user install of the newly published stable `.mpp` release).
