# 2026-12-13 — Zalo Inbox Black Gap / Unclickable "Khác" Tab Fix & V-Line Slimming Removal

## 1. Zalo Inbox Black Gap & Unclickable "Khác" Tab (Refs #158 & Telegram Feedback)
- **Root Cause:**
  1. `InboxFilter.bindSiblingEmptyViews` / `bindEmptyViewSwipeFallback` (added in `e6d5f49a`) walked every sibling of `recycler_view_msgList` (including `ZdsTabBar` / `Ưu tiên` / `Khác` and filter buttons), forcing `setClickable(true)` and attaching `OnTouchListener` recursively — paralyzing taps on **"Khác"** even when `InboxFilter` was disabled.
  2. `InboxFilter.computeRequiredListTopPadding` unconditionally added `fallbackHeightPx + gapPx` (~52dp) in `overlayMode` even when the measured dock had zero physical overlap with `listView` (`dockBottomInWindow <= listTopInWindow`), exposing a ~48dp solid black gap below `Ưu tiên / Khác`.
- **Fix (`extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/InboxFilter.java`):**
  - Added `isEligibleEmptySwipeSibling` + `isInteractiveOrTabView` so `ZdsTabBar`, tab bars, buttons, and any view with click listeners are never hijacked; removed `setClickable(true)` and recursive hierarchy listener from `bindEmptyViewSwipeFallback`; short-circuited `onRecyclerTouchFallback` immediately when `!isEnabled(ctx)`.
  - Updated `computeRequiredListTopPadding` in `overlayMode` to return `baseTop` (`0` extra padding) whenever the dock is measured and does not physically overlap `listView`.
  - Added `wrapper.setElevation(4dp)` on overlay mode so active glass filter docks always render visibly on top.

## 2. Remove V-Line Face Slimming (Telegram Tester Feedback)
- **Reason:** 2D GPU UV jawline warping distorts the background behind the face at higher strength and looks negligible at low strength without 3D mesh/foreground segmentation.
- **Change:** Cleanly reverted commit `30fceedb` (`VideoCallBeautyFilter.java`, `EnhanceVideoCallsPatch.kt`, `ZaxorPrefs.java`, `SettingsBackup.java`, `VideoCallBeautyFilterTest.java`) while preserving **TikTok Beauty v3 skin smoothing** and **Mirror Outgoing Selfie** (`d32a0c0b`).

## Verification
- `:extensions:zalo:testDebugUnitTest --tests InboxFilterTest --tests VideoCallBeautyFilterTest` — **PASS**
- `:patches:checkAndroidApi`, `:patches:test`, `:patches:check`, `:patches:build` — **PASS**
- `provenance_attribution_gate.py --strict` (`errors=0, warnings=0`) & `bytecode_safety_gate.py` (`HIGH=0, MEDIUM=0, LOW=0`) — **PASS**
