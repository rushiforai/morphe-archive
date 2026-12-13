# 2026-12-13 Zalo Community Issues #107 (Full-Bleed Timeline Overlap) & #137 Triage Checkpoint

## Scope & Trigger
- **Issue #107 (`haivutaptap01-maker`, follow-up comment `2026-12-12T20:12:42Z`):** Reported that in Full-Bleed Floating Liquid Glass mode (`Chế độ kính lỏng tràn viền nổi iOS 26`), the combined floating Search bar + `Nhật ký / Zalo Video` tab strip on the Timeline tab ("Thẻ tường nhà") covered the top feed content both at rest and while scrolling.
- **Issue #137 (`hongdoanh69-ai`, `2026-12-12T22:03:49Z`):** Reported `"Không vào xem tin nhắn được"` on Zalo `26.12.01`, KazeXor Patches `1.130.0`, `vivo V2419A`, Android `17 (API 37)` via GitHub fallback with no attached log.

## Root Cause & Fix (#107)
- **Root Cause (`LiquidGlassNav.Screen.visit`):**
  1. `Screen.visit` traversed children in index order, so a `RecyclerView` / inner `ViewPager` could be visited before an overlay `TimelineTabsHeaderContainerLayout` (`tab_header_container`), and `visit` only applied `topOverlap = actionBarHeight()`.
  2. `reachesTop(view, pagerTop)` required `Math.abs(location[1] - pagerTop) <= 4dp`, completely skipping feed scrollers nested below the stock unshifted tab bar position (`y = pagerTop + tabBarHeight`), and failing to clear the combined height of `zalo_action_bar + TimelineTabsHeaderContainerLayout` for full-height underlay scrollers with `0` stock top padding.
- **Fix (`extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/LiquidGlassNav.java`):**
  - Added pure deterministic `LiquidGlassNav.computeFullBleedScrollerPaddingTop(...)` that computes top padding to clear `max(pagerTop + actionBarOverlap, pageHeaderBottom)` without double-counting stock padding or over-padding LinearLayout-stacked scrollers.
  - Updated `Screen.walkPages()` to process each direct `pager` page independently with a two-pass per-page walk: `shiftAndMeasureTopHeaders(...)` shifts native top tab strips first and computes `pageHeaderBottom`, followed by `visit(...)` + `padTopToClear(...)` with `preserveTopAnchorIfAtTop(...)`.
- **Unit Tests (`extensions/zalo/src/test/java/app/zaxor/extension/zalo/navigation/GlassConfigTest.java`):**
  - Added `fullBleedScrollerPaddingClearsTimelineHeaderAndSearchComboWithoutDoublePadding` covering 6 layout geometries (standard mode, y=0 underlay with 0 stock padding, y=0 underlay with stock tab padding, y=120 inner ViewPager below unshifted header, LinearLayout y=300, and Messages tab without native tab bar).

## Issue #137 Triage (`vivo V2419A`, Android 17 / API 37)
- Audited `InboxFilter.java` (`RecyclerTouchBridge`, `InboxSwipeTouchController`, `StealthUnreadDigest`), `ZaloRemoteConfig.java`, `BiometricLock.guardChatView`, `ChatScreenGlass.attachChat`, `ChatFocusReader.attachChat`, `MessageShield.attachChat`, `MessageReminders.onChatViewCreated`, and `ChatWallpaper.apply` — all hooks are exception-guarded and pass unit/API-26 checks.
- Left `#137` open (per Rules 30–31) and requested exact symptom + redacted `ZaxorLog` export (`Cài đặt Zaxor → Nhật ký lỗi → Xuất nhật ký lỗi`) to diagnose the Android 17 (API 37) / `vivo V2419A` environment with real evidence.

## Verification Results
- `:extensions:zalo:testDebugUnitTest`: **PASS**
- `:patches:test`: **PASS**
- `:patches:checkAndroidApi` (AnimalSniffer API 26): **PASS**
- `scripts/provenance_attribution_gate.py --strict`: **PASS** (`sources=1141 modified_by=0 patches=404 errors=0 warnings=0`)
- `scripts/bytecode_safety_gate.py --strict`: **PASS** (`files=520 HIGH=0 MEDIUM=0 LOW=0 GUARDED=15`)
- `scripts/portfolio_quality_gate.py --root . --strict-warnings`: **PASS** (`blockers=0 warnings=0`)
- `scripts/verify_return_hooks_audit.py --root . --strict`: **PASS**
- Physical device verification on Zalo `26.12.01` Full-Bleed Timeline tab: **REAL_DEVICE_TEST_REQUIRED** (awaiting `@haivutaptap01-maker` confirmation on next `dev` pre-release).
