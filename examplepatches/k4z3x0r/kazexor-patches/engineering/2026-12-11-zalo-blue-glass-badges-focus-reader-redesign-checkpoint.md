# Zalo Blue Liquid Glass Accents, Dock Badge Alignment & Focus Reader Redesign Checkpoint (2026-12-11)

## Context & User Feedback on `v1.99.1`
After confirming `v1.99.1` fixed the Light Mode readability and backdrop ghosting bugs on `SM-S916B` (Android 17, Zalo `26.12.01`), the user requested three targeted visual upgrades under `/goal`:
1. **Zalo Blue Liquid Glass Accents (`LiquidGlassNav`, `ChatScreenGlass`, `SearchScreenGlass`, `InboxTabDock`, `GlassTabIndicator`):**
   - Upgraded glass base fills from flat gray-white to soft frosted ice-blue (`0xFFEEF5FF` Light / `0xFF172030` Dark) with crisp `ZaloUi.accentColor(dark)` blue-tinted specular rims & hairlines (automatically honoring Custom Accent Color).
   - Tinted monochrome navigation/search/action icons (`🔍`, `QR`, `+`, `←`, chat trailing actions, Global Search controls, InboxTabDock `+`) in crisp Zalo Blue, with enhanced blue frosted glow on primary CTA buttons (`+`, new post), while strictly protecting avatars, verified badges, red dots, and colorful composer controls (Gallery, active `Aa`, Send).
   - Upgraded the bottom dock active droplet (`GlassTabIndicator.drop`) to a luminous icy-blue frosted lens with a subtle Zalo Blue rim.
2. **Dock Notification Badge Centering & Tight Glow Halo (`GlassTabIndicator`):**
   - Fixed uneven residual padding and conditional gravity that shifted `"5+"` up-left inside its red badge.
   - Normalized **all** visible dock text badges (both Messages `5+` and secondary tab badges like Timeline `N`) via pure unit-tested `computeDockBadgeSizePx` (`16x16dp` circle for 1-char, `19x16dp` pill for 2-char, `23x16dp` pill for 3+ chars) with `0px` padding, `Gravity.CENTER`, `TEXT_ALIGNMENT_CENTER`, crisp `1dp` cutout stroke, and exact upper-right icon shoulder anchoring (`computeDockBadgeCenter`).
   - Protected `resolveTabLabel` from mistaking badge `TextView`s for hidden tab labels.
   - Tightened the Unread Glow radial halo (`radius = span * 0.72f`, centered at exact anchored badge coordinates) so it never bleeds into adjacent dock tabs.
3. **Complete Redesign of `ChatFocusReader` Floating Capsule (`ChatFocusReader`, `ZaxorPrefs`):**
   - Replaced the bulky flat white pill with raw Unicode arrows (`↑`, `↓`) and system emoji (`📖`) with a slim `38dp`-wide iOS 26 / Aurora blue-tinted multi-layer frosted glass capsule (`FocusCapsuleDrawable` + zero-allocation `FocusVectorButton`).
   - Implemented 100% programmatic anti-aliased Canvas vector glyphs (top jump bar+chevron, twin-page open book inside a luminous Zalo Blue medallion morphing to a vibrant blue gradient sphere with white `×` when active, symmetrical bottom jump chevron+bar, and right-edge pull chevron).
   - Raised default vertical clearance (`216dp` above bottom) to clear both the composer and message bubble reaction hearts (`♡`), added silky vertical edge dragging persisted in `ZaxorPrefs.CHAT_FOCUS_OFFSET_Y_DP`, and added 1-swipe-right tucking into an unobtrusive `20x44dp` frosted glass side-handle.

## Changed Files
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/LiquidGlassNav.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/ChatScreenGlass.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/SearchScreenGlass.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/GlassTabIndicator.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/InboxTabDock.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorPrefs.java`
- `extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/ChatFocusReader.java`
- Tests:
  - `extensions/zalo/src/test/java/app/zaxor/extension/zalo/navigation/GlassConfigTest.java`
  - `extensions/zalo/src/test/java/app/zaxor/extension/zalo/navigation/ChatHeaderPaddingRobolectricTest.java`
  - `extensions/zalo/src/test/java/app/zaxor/extension/zalo/ui/ChatFocusReaderRobolectricTest.java`

## Verification Status (Rule 17 Honest Reporting)
- Isolated clean worktree full Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`) & 9/9 Python CI gates: verified before pushing `dev` and promoting `dev -> main`.
- Physical device visual verification on `SM-S916B` (Android 17, Zalo `26.12.01`): **REAL_DEVICE_TEST_REQUIRED**.
