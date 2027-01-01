# Test checklist
- CI must compile a full MPP for each pinned upstream version.
- Verify patch discovery in Manager stable and prerelease with compatible Patcher engines.
- Patch a supported stock YouTube APK, not an already modified APK.
- Test patch off/on, original glass off/on, dark/light, navigation button reorder, rotation, Shorts, bottom insets and tablets.
- API 26–30 original glass; 31–32 upstream blur if available; 33+ experimental shader with native background.
- Check clipping, black rectangles, flicker, animations and Logcat. Native backdrop behavior is device dependent.
- Do not treat successful compilation as successful device testing.

## v2 checks
- On a solid black background, the capsule and selected pill should visibly differ with the optional patch enabled. With it disabled, upstream appearance must be unchanged.
- Scroll a colorful feed underneath the bar and verify live bending; if the layout has no overlapping content, only highlights or native backdrop can be shown. Verify no flickering, ghost UI, or video movement.

## v3
- Use the v3-named MPP, select Liquid Glass navigation, and confirm `adb logcat -s LiquidGlassNavigation` reports the optional patch active and renderer active. Record overlapping sources and fallback warnings.
- Compare selected-tab lens on a high-contrast thumbnail with the normal bar. The selected tab should distort the background independently without moving its icons or interfering with navigation.

## v4
- Verify V4 logcat markers. Compare resting and pressed tabs: resting uses a subtle tint; pressing and switching should temporarily enlarge and refract the selected lens. Single thin outer highlight, no legacy double rim. Test light and dark modes and video surfaces.

## v5 Clear
- Compare on the same colorful thumbnail, using the same Morphe opacity setting. Check text readability, edge bending, and subtle persistent selected lens while stationary. Log the `v5 renderer active; overlapping sources=N` message; zero means the native blurred drawable is the available source. Test rapid scroll and presses, light theme, low contrast, and software fallback. Do not claim runtime shader validity from Java compilation alone.

## v6 Balanced
- Compare white/black thumbnails beneath the bar in dark/light mode; check icon readability. Test native and overlapping source paths, battery saver on/off and rapid scroll. Resting tab uses a subtle tint without the second GPU effect. Confirm source changes after scroll and rotation. Compare identical 10-minute scroll/playback sessions at equal brightness and refresh rate using Perfetto, Android battery stats and thermal readings; do not infer measured savings from code changes alone.

## v7 settings
- Verify EN/KO menu only appears with optional patch; standard glass must be enabled. Verify each preset, Custom slider limits, app restart persistence, disabled state restoring upstream glass, independent touch and battery saver switches. Native blur cannot be removed; test on both raw and native sources. Check shared music glass remains unchanged.

## v7.1 resource-free settings
- Repatch the same stock YouTube 21.49.124 APK with Liquid Glass enabled using Manager 2.11.0-dev.6 / Patcher 2.9.0-dev.6. Check that APK encoding finishes, then open the runtime Liquid Glass row and test saved preferences, cancel/reset, EN/KO and disabled patch. No new Android strings/arrays or preference XML are added by the optional patch. If encoding still fails, capture the first incremental-encoder warning and complete patch log; do not delete startup animation files.

## v7.2 settings appearance
- Open from the settings list and search with the keyboard visible; keyboard should hide. Test dark/light theme, large font, landscape and scroll, all four preset tiles, custom sliders, save/cancel/reset, unchanged save, and restart. Check no extra resource XML or resource IDs are added. The preview should not create a rendering loop.

## v12.44 live preview in the settings
- Open the Liquid Glass row. The preview shows the real glass over a drawn feed and stays at the top while the settings scroll. Tap each style and drag each Custom slider: the glass changes at once. Drag the preview up and down: the page moves and the glass bends it. Compare with the real bar after saving and restarting. Check dark/light theme, landscape (the preview scrolls with the settings there), the Liquid Glass switch off, cancel (nothing saved) and Android 12 or older (plain tinted bar). With Eco the real bar uses the backdrop of the app, so it can look slightly different.

## v7.3 pressed effect containment
- Long-press first, middle and last tabs, then release or cancel; confirm no native pressed feedback extends outside the capsule. Verify icons, badges, outer shadow, system gesture handle, tab long-press actions, landscape/navigation rail and disabled Liquid Glass. Check both native and power-saver rendering. Confirm no new resource changes and no per-frame outline invalidation when geometry is unchanged.

## v7.4 full bar clipping
- Verify installed bundle is V7.4. Long-press Home/Shorts/Subscriptions/You with touch lens enabled and disabled. Verify the rim is contained during press/release and with different bar sizes, and the expected `v7.4 PivotBar clip active` log. Check dark-player surround, landscape/rail restoration and navigation long-press actions. Outer drawable shadow is deliberately clipped. If a circle still escapes, identify whether it belongs to a window-level overlay using a device capture/layout trace rather than guessing another child.

## V8 efficiency
- Compare V7.4 vs V8 using identical YouTube build, brightness, refresh rate, scroll and playback scripts, temperature and network. Capture frame timing, GPU busy time, power/thermal data when supported. Verify selection crop at first/middle/last tabs, maximum custom bend, rapid presses, rotation, native backdrop invalidation and scrolling, raw capture, dark/light, severe thermal and power saver, disabled optional patch. Confirm no stale background and no escaping ripple. Do not estimate actual battery savings from layer area alone. CI retries dependency resolution only; verify genuine compiler errors still fail publication.

## V9 validation
- Compare native Morphe and V9 on text/images behind navigation bar. Log source=raw/native and quality. Verify no missing/black/stale backdrop, no bright unreadable icons, max refraction, high/eco, static selected magnification, drag from selected tab and release/cancel, native tap and long press, V7.4 clipping, Shorts and rotation, battery saver/thermal fallback. Measure power before claiming savings. Visual drag does not promise swipe-to-select.

## V9.1 performance regression checks
- Compare V9 and V9.1 using identical quality, preset, background, brightness and refresh rate. Inspect lens edges, dispersion, magnification and spring drag; verify no visible seam or cropped highlights. Test feed scrolling, opening search, switching pages, miniplayer, native fallback, source replacement and visibility, rotation and thermal/power saver. Source discovery interval must not reduce recording cadence. Measure GPU time, frames and thermal/power before claiming gains. Verify both builds and stable-before-dev version ordering.

## V10 motion checks
- 60/120 Hz rapid tab changes, tap/hold/release, selected-tab horizontal drag to Home/Shorts/Subscriptions/You/Notifications, release outside/cancel/multitouch, long press after timeout, disabled animation, optional haptic, reduced motion, thermal/battery saver. Ensure Create/Search/Settings never trigger on drag and ordinary taps and long presses still work. Verify native dispatch triggers exactly one destination, clipped lens, no lingering frame callbacks at rest and no stuck press on detach. Compare V9.1 rendering and power under identical conditions.

## V10.1 motion regression
- Compare V10 and V10.1 on 60/120Hz with identical High/Clear settings, rapid taps and drag. Inspect frame timing and jank, full settled lens, temporary simplified moving lens, transition on settling, slow/fast drag, long press, dark/light contrast and outer clipping. Check no extra frame loop at rest, normal capture cadence restored, optional haptics and native selection unchanged. Actual frame-rate improvement is not claimed without measurements.

## V10.2 rapid switching
- Rapidly alternate regular tabs at 60/120Hz, compare V10.1/V10.2 with identical video/feed and quality. Verify no premature full lens between taps, single restore after settling, no idle animation loop or callback on detached view, normal high quality at rest, normal taps/drag/long press and thermal fallback. Distinguish YouTube page-loading jank from lens drawing. Check fast-to-full transition and temporary backdrop lag. Record actual frame times rather than infer FPS from capture interval.

## V11 menus
- Independent optional patch, native Glass menus toggle, nav optional off/on; video overflow, playlist dialog, popup list, comment/sheet and nested menus; dark/light, opacity/blur/dim controls, corner/position changes, orientation, Samsung system blur, Android 12 rim fallback, Android 13+ optical fallback, power/thermal changes, menu dismissal and reattachment. Verify text stays sharp, menu actions and native animations unchanged, no frame loop after dismiss, no recursion and no video capture. Compare actual frame timing and readability.

## V11.1 optical check
- Compare V11/V11.1 at identical opacity/blur/dim in dark and light themes. Check rounded popups, square panels, bottom sheets, nested menus, corner alignment with outline and blur, sharp text, subtle magnification, edge refraction, no double white rim, no extra animation or recording loops. Check low-opacity readability and power/thermal/native fallback, and no change to V10.2 navigation. Confirm performance on device.

## V11.2 Clear Liquid Optics
- Compare V11.1/V11.2 on the same high-contrast thumbnail with identical menu opacity/blur/dim. Check edge distortion and directional bevel, central readability, bright/dark themes, rounded/square panels and bottom sheets; check for stretched or clipped edge artifacts. `adb logcat -s LiquidGlassNavigation` should report `V11.2 menu optics effect created` for an eligible separate-window menu; this indicates effect creation, not proof of visible rendering. Check fallback warning and native blur on unsupported/same-window menus, power saver, severe thermal and dismissal. Verify no new capture passes or continuous animation, 50ms recording interval, independent patch selection and unchanged V10.2 navigation. Measure performance on device before making numerical claims.

## V11.2.1 About update check
- Open Morphe About on stable and prerelease patched apps. Check only the matching custom manifest, not the official version. Equal/older remote versions must not show an update, higher numeric versions must show it, same-core stable outranks dev and dev.10 outranks dev.2. Invalid/unavailable remote versions must show no status. Check five-minute cache expiry, offline behavior, Manager update action, and unchanged official links. Repatch to apply the correction; no resource XML changes.

## Default patch selection
- In Manager, reset to default patch selection for a supported stock YouTube APK and confirm both Liquid Glass patches are selected. Deselect each independently and verify dependencies and saved selections. Original in-app Glass settings and renderer behavior are unchanged.

## V12.0 button surfaces
- Fresh Manager defaults include independent Liquid Glass buttons; deselect it and verify no button surfaces. Test toolbar search, settings, notifications, cast and other recognized actions across Home/You/channel; verify click, long press, native ripple, icons, badges, original padding and layout. Test Shorts like/comment/share/remix, optional additional buttons, labels hidden/shown, scroll/recycling, clear screen, sound art unchanged, light/dark, battery saver, rotation. No video sampling or real refraction for buttons; verify transparent/opaque background fallback and no additional frame requests. Test original V10.2 navigation and V11.2 menu independently. Build success is not device validation.

## V12.1 circular buttons
- Verify circular (equal width/height) Shorts icon surfaces with counts outside, hidden labels, recycled cells and add-on icons. Test home/You toolbar notification TAB_ACTIVITY, cast, search and settings; native ripple, badges, click, background tint fallback and layout remain intact. Verify no double wrapper or persistent frame callback; compare miniplayer and lower navigation separately if artifacts persist.

## V12.2 / navigation V10.3 miniplayer recovery
- Open a normal video from Home and swipe down to the floating miniplayer, repeat, dismiss and reopen, switch tabs with miniplayer active, rotate, test light/dark and high-contrast feed. Verify glass background does not vanish, no stale capture/black artifacts and normal refraction resumes. Check raw/native logs, fallback and thermal/battery saver. Check rapid switching, clipping and Shorts; no additional frame callbacks or video surface capture. Confirm the missing-alpha tint does not excessively obscure normal content. Actual device fix remains unverified until reproduction tests pass.

## V12.3 Shorts hearts
- Verify fresh patch with Liquid Glass buttons includes the official Shorts icon style dependency; test APK encoding, 24dp/32dp Shorts thumbs-up variants now heart outline/fill, tap/undo and counts, dislike unchanged, native heart variants unchanged, regular video like unchanged. Deselect Liquid Glass buttons and verify official icon behavior. Test Automatic and custom styles, fallback on missing assets, V12.1 circles and V10.3 miniplayer recovery. Device validation required.

## V12.4 heart fallback and larger icons
- Test Automatic Shorts icon style with thumbs-up variants (24dp and 32dp); verify actual heart outline and filled states and undo. Verify Fluent fallback assets are present; test chosen styles and existing native hearts. Compare circle diameter and icon visual size with V12.3 on the same video, check clipping, labels and touch behavior, native animated transforms, recycled cells and no scaling of sound art. Check miniplayer recovery and unchanged regular video buttons. The bitmap-wrapper path may not cover all app versions; device verification is required.

## V12.5 Shorts label clearance
- Test counts and share/remix text with 24dp/32dp icons, long counts, large fonts, hidden labels, recycled cells and Morphe added actions. Ensure circle stays centered and does not overlap count or label; verify at least 3dp clearance for detected labels, conservative icon-bound fallback otherwise, scaling up to 120% only when space allows, no text resizing or click-area changes. Check native animations and scrolling. Toolbar, heart mapping, nav and menu unchanged. Device validation required.

## V12.6 adaptive Shorts spacing
- Compare the same Shorts screen with V12.5; verify the circle is larger when existing cell/parent slack permits, centered on icon and separate from label. Check multi-label/unknown layout fallback, long counts, large fonts, recycled cells, native animations, hidden labels, and no overlap between adjacent cells. Verify the icon and label offsets stay bounded to 10dp, no repeated accumulation or changed touch area. If native geometry is too constrained, the circle remains smaller; device validation needed.

## V12.7 overlay layer
- On both bases test native Shorts circles on black/bright backgrounds, labels/counts outside, target 44dp when geometry permits, no clipping by individual cell edges. Verify native icon and label positions unchanged, sound art excluded, likes/undo, scroll/recycling, clear screen, hide labels, added actions, footer variants, touch and long press. Check layer drawn behind native icons, noninteractive and not detected as an action; alpha follows native visibility. No frame scheduling, extra video capture or persistent targets after detach. If an opaque overlay child hides the new layer, collect device hierarchy/logs before further geometry tuning.

## V12.8–V12.9.3 Shorts centering (backfill)
- V12.8 removed the circle-only upward shift (circle center = icon center). V12.9 targeted a 38dp circle and moved labels instead of shrinking, but Litho labels were not detectable as Views. V12.9.1 moved the heart mapping to `PlayerIcons.shorts(...)` for v2.6.0-dev.8 compatibility. V12.9.2 added bounded `SHORTS_DIAG` logs (≤6 per process); the device showed density 3.0, 24dp icons in 64×60dp Litho cells, 8dp clearance above the icon, and the label fallback limiting the circle to ~25.15dp. V12.9.3 moves icon and circle up together within the measured clearance (≤7.5dp), without moving text. Verified on one device screenshot only; re-check centering, adjacent counts, recycling and like animations on other layouts.

## V12.9.4 / navigation V10.4 miniplayer diagnostics (design unchanged)
- Diagnostics only: no change to shader, tint, opacity, capture cadence or Shorts buttons. Adds `NAV_DIAG` lines to the `LiquidGlassNavigation` tag: renderer snapshots (player state, raw/native/declined result, source count, coverage ratio, skipped candidates by reason, background class/alpha/opacity, raw retry block, bounds, bar translation/alpha) logged only on a player change, once ~1.2s after it settles, or when the source/result signature changes (≤90 lines per process, ≤4 source detail lines each), plus frame-path lines from the capsule drawable (renderer/not-called/declined/power-saver, style incl. dark-player, `tint=optical|fallback-opaque`) logged only on change (≤40 per process). No pixel reads, no extra invalidation or frame callbacks.
- Repro: cold-start YouTube, open a normal video from Home, wait 2s, swipe down to the miniplayer, wait 3s with the bar visible, switch a tab, dismiss the miniplayer, wait 2s. Then run `logcat -d -v threadtime -s LiquidGlassNavigation > /sdcard/Download/nav_diag.txt` (or `| grep NAV_DIAG`). Attach the file plus a screenshot of the darkened bar. Check that logs stop growing after the caps and that normal scrolling/tab switching shows no new jank.

## V12.9.5 / navigation V10.5 off-screen stale frame fix
- Cause (from the V10.4 device log): on the first slide to the miniplayer, the only bar frame was drawn while the PivotBar was fully below the screen (window y=2340, no visible rect), so raw sampling was skipped and the native app background (empty bounds) recorded nothing; the shader's missing-alpha safety tint made the capsule dark/opaque. The app then slid the bar in by translation only, so that frame stayed on screen ~13s until the next player change. A second minimize that drew while visible stayed on raw.
- Fix: never replace a valid backdrop with an empty-bounds native recording; mark off-screen/empty frames stale; the existing PivotBar pre-draw hook requests a redraw once the bar is visible again (max 2 per stale episode, reset by a clean frame). No change to shader, tint, opacity, cadence or Shorts buttons. NAV_DIAG remains (now v10.5, adds `staleOffscreen`, `emptyNativeFrames`, and `redraw after off-screen frame`).
- Test: repeat the V10.4 repro 5+ times (incl. fast and slow swipes); the bar must not turn dark after the miniplayer settles; expect at most a short `redraw after off-screen frame` line per minimize. Confirm no continuous frames while idle (`dumpsys gfxinfo` frame count stable with the miniplayer paused) and normal tab switching/Shorts.

## V12.9.6 / navigation V10.5.1 NAV_DIAG removal
- Removes all V10.4/V10.5 `NAV_DIAG` logging and the diagnostic PlayerType observer; keeps the V10.5 off-screen stale-frame fix (empty-bounds native backdrop never replaces a valid capture; pre-draw redraw once visible, max 2 per stale episode). Device result for V10.5: every miniplayer slide produced one off-screen frame that recovered to raw within 6–25ms, no dark bar (one device, one screenshot).
- Test: repeat miniplayer minimize/maximize/dismiss 5+ times; bar stays translucent; `logcat -s LiquidGlassNavigation` shows no `NAV_DIAG` (only the existing one-time v10.2/v10.3/v7.4 and SHORTS_DIAG lines). Tab switching, rapid taps, Shorts and menus unchanged.

## V12.9.7 / navigation V10.6 displaced PivotBar sampling
- Cause (V10.5 device log + 20:26 screenshot): with the floating miniplayer open, the PivotBar reports window y≈2338–2340 (one bar height below its resting y=2160, own translationY 0) while it is still drawn at the resting position. Raw sampling used the reported position, read below the screen (transparent), and the missing-alpha safety tint turned the capsule dark grey. V10.5 only fixed stale off-screen frames, not this offset.
- Fix: if the bar is not translated by itself, is laid out past the window bottom, has the same x/size, and dropped by at most its own height from the last fully visible position, sample at that resting position (location and visible rect). Genuine hides via the bar's own translation (maximized player) are unchanged. One-time log `v10.6 displaced PivotBar sampled at resting position`.
- Test: miniplayer open over bright/dark feed images and while scrolling the feed; the capsule must show the content directly behind it (continuous with the area just outside the capsule), not grey. Maximize/minimize/dismiss repeatedly, rotate, tab switch with miniplayer open, Shorts, and no-miniplayer feed scrolling unchanged.

## V12.9.8 SHORTS_DIAG removal
- Removes all V12.9.2/V12.9.3 `SHORTS_DIAG` logging (batch/target/icon/label/tree/ancestor lines) and diagnostic-only state from `LiquidGlassButtons.ShortsLayer`. Circle size, centering, Litho icon lift (≤7.5dp), label handling, neighbour guard and restore logic are unchanged (deletions only).
- Test: Shorts like/comment/share/remix circles look identical to V12.9.3–V12.9.7 (38dp target, icon centered, counts outside); like/unlike, scroll/recycling, clear screen. `logcat -s LiquidGlassNavigation` shows no `SHORTS_DIAG` or `NAV_DIAG`.

## V12.10 / navigation V10.7 static glass over the Shorts player
- Context: on Shorts the upstream bar uses `STYLE_DARK_PLAYER` (ShortsPlayerState.isOpen). The player ends above the bar, upstream fills the bar black (plus Shorts ambient glow if enabled) and never calls the backdrop/renderer, so the liquid fallback tint (#101010 ~58%) made the capsule an invisible black block.
- Change: only in `STYLE_DARK_PLAYER` with Liquid Glass navigation enabled, the capsule fill is a cached vertical white gradient (top specular ~18% → ~3–4% middle → ~11% bottom catch light), scaled by the opacity setting (default 0.25 = full, floor 45%). Existing 0.5dp directional rim and selection pill unchanged. No capture, no RuntimeShader, no new listeners or frame callbacks; one gradient object, matrix updated only when the capsule bounds change. Other styles (light/dark feed) unchanged.
- Test: Shorts with dark/light app theme, ambient mode on/off, swiping between Shorts, entering/leaving Shorts (style switch both ways), tab selection pill and touch drag on Shorts, battery saver. Capsule must read as a smoky glass surface distinct from the black bar, icons/labels readable, no grey slab, no change on home/subscriptions/library.

## V12.11 Shorts image post circles
- Swipe from a video Short to an image/slide post and back, repeatedly. Verify like/comment/share circles appear on the post, centered on the icons, above the post image and below the icons, with the same size/lift as video Shorts and no text overlap. Swipe between slides inside the post, tap like/undo, open comments, clear screen, hidden labels, light/dark posts. Verify no leftover circles on video Shorts, other posts, the feed or after the app returns from background; video Shorts circles unchanged (V12.9.3). No capture, no extra frames; deselect Liquid Glass buttons and verify nothing is drawn.

## V12.12 Shorts press ripple
- Long-press and tap like/comment/share on video Shorts and image posts: the native white press ripple must stay inside the glass circle and share its center. Verify after swiping/recycling, like toggle, clear screen and hidden labels; when a circle is hidden (too little room) the native ripple must return to its original size. Check `RIPPLE_DIAG` lines (temporary) for where the ripple was found; `ripple=none` means it was not adjusted.
- V12.12.3: while fitted, the ripple's mask layer (if any) is replaced by a circle at the glass circle so the long-press fill is not cut by the original cell-shaped mask; the original mask is restored when the circle is hidden/released/recycled. Long-press must fill the whole glass circle with no missing part. `RIPPLE_DIAG fit layers=... swap=` shows the layers and whether the mask was swapped.
- V12.12.4: device log showed the ripple has no layers (`layers=[] swap=false`) and the circle starts 6dp above the cell (`circle=39,-18`), so the parent Litho host clipped the top. While fitted, up to 3 Litho `ComponentHost` ancestors that would cut the circle stop clipping children (shared hosts counted, restored on release). Long-press like (top cell) and comment: the fill must be a full circle with no flat top; check nothing else in the button column draws outside its cell, and that labels/icons are unchanged after swiping and returning. `RIPPLE_DIAG fit ... unclip=N`.
- V12.12.5: V12.12.4 reported `unclip=0` and the flat top remained (black Short screenshot), so the clipping host was not a plain `ComponentHost`. Hosts that subclass `ComponentHost` (LithoView-like) are now included, up to 4 levels, still never non-Litho Views. Temporary `RIPPLE_DIAG clip up=[Class:clip|open@top,...] unclip=N` lists the ancestors and where the circle top sits in each.
- V12.12.6: V12.12.5 log `clip up=[ComponentHost:open@-18,hea:clip@-18,FrameLayout:clip@-18] unclip=1` — the Litho host was unclipped but a FrameLayout wrapping only that LithoView still cut the top. A non-Litho parent is now unclipped only when its single child is the Litho host on the walk. Check the like fill is a full circle, nothing else in the Shorts overlay draws outside its area, and clipping is restored after leaving Shorts/recycling.
- V12.12.7: V12.12.6 log showed YouTube's own ViewGroup (`mcz`) above the FrameLayout also starting at the like cell's top and clipping. The walk now opens any container (up to 6 levels) whose edge cuts the circle and stops at the first one that holds the whole circle; all are restored on release. Check the like fill is a full circle, that nothing in the Shorts overlay (title, channel row, buttons, comments panel, clear screen) draws outside its area while swiping, and after leaving Shorts / returning from background.
- V12.12.8: device log for V12.12.7 `clip up=[ComponentHost:open,hea:clip,FrameLayout:clip,mcz:clip,FrameLayout:clip,FrameLayout:clip@1115] unclip=5` (walk stopped at the first container holding the circle). Temporary RIPPLE_DIAG removed; no ripple log lines are expected. Behaviour otherwise identical to V12.12.7.

## V12.13 Bottom bar press (YTXTube / LiquidBottomTabs style)
- Selected pill: frosted at rest (blur min(6dp, max(2dp, blur setting/2))), the blur fades out while the pill is held/dragged so the press lens reads sharp; held pill grows to ~1.28x width / 1.14x height (still clipped to the bar); rim 55% at rest → 100% held; fill 20→6 alpha when refracted. Test tap, long hold, drag across tabs, fast flicks, light/dark feeds, battery saver (no selection lens), quality Eco/Balanced/High; verify icons stay readable at rest and no stutter while holding.
- `VIDEO_DIAG` (V12.13/V12.13.1, removed in V12.14) found the Shorts video in a SurfaceView 1150x2045 under ReelPlayerView (a hidden 576x324 SurfaceView belongs to the regular player).

## V12.14 Shorts video glass (user-approved exception to the no-video-capture rule, Shorts buttons only)
- API 33+: the area behind the visible circles (+4dp) is copied from the Shorts SurfaceView with PixelCopy at 1/4 scale every 66ms on a background HandlerThread, and drawn per circle through a lens shader (refraction 9dp/14dp, 5-tap blur 3dp, 30% dark tint, directional rim light). The rim stroke stays; the gradient fill is drawn when no copied frame exists (older Android, first frames, battery saver / severe thermal, 5 consecutive copy failures → 5s pause).
- Logs once per process: `v12.14 Shorts video glass active; copy=WxH bitmap=wxh`, or `v12.14 Shorts video glass paused; copy result=N`.
- Test: playing video with motion and bright/dark scenes behind the buttons (the circles must show the video bent and blurred, aligned with the video around them, no stale or frozen image, lag small), swipe between Shorts (no smear/wrong position during the swipe), pause, image posts (unchanged gradient circles), ads/protected video (falls back), leave Shorts (copying stops: no `LiquidShortsCopy` activity), battery saver, heat and battery over 10+ minutes of Shorts compared with V12.13, frame pacing while scrolling.
- V12.14.1: copy rate 10/s (was 15/s). New switch "Shorts video glass" (`morphe_liquid_glass_shorts_video`, default on, independent of the bar's Liquid Glass switch) under Liquid Glass settings → Performance; applies after restarting YouTube. Off: no copy thread activity, gradient circles. Compare heat/battery/`top -H` (`LiquidShortsCopy`, `RenderThread`) with the switch on and off over the same 10 minutes of Shorts; Reset sets it on.

## V12.15 press glow (YTXTube-style)
- Tap and hold each tab in dark and light themes, over feed, video and the Shorts bar: a soft white glow appears at the touch point inside the capsule, follows a horizontal drag of the selected pill, and fades with the press spring after release. Confirm nothing is drawn outside the capsule, no glow remains at rest, the glow is absent with touch lens off or highlight 0, and icons stay readable. Check no idle frame loop after release. Light theme makes the additive glow faint by design.

## V12.16 Manager changelog
- After a main and a dev build, the branch root `CHANGELOG.md` gains one `## [MPP version](release url) (date)` entry and `patches-bundle.json` and `CHANGELOG.md` are the only main/dev differences. The Release body equals that entry plus the build line with the source SHA. In Morphe Manager the bundle's changelog lists the Liquid Glass bullets (YouTube scope) together with the official New Features / Bug Fixes counts, on Stable and Prerelease. A rebuild with no new Liquid Glass section and the same upstream shows the "Rebuilt on…" note. Locally: run `release_notes.py` twice against copies to see the second run adds no duplicate sections.

## V12.17 menus (Menus V11.3)
- Menu lens shader adds vibrancy (saturation 1.25 on all lens pixels) and chromatic dispersion only inside the edge refraction band (R/B split = 10% of the local bend, 2 extra samples there, zero at the inner band edge). No new capture, pass, listener or animation; 50ms recording interval unchanged. Log once: `V11.3 menu optics effect created`.
- Test over a colorful thumbnail and a high-contrast black/white page in dark and light themes: video overflow, playlist dialog, comment sheet, nested menus. Check the fringe is subtle (no colored text halo inside the menu, no color seams at corners/edges), center text stays readable, light-theme menu does not look tinted, and native blur fallback (battery saver, severe thermal, Android 12) is unchanged. Compare scroll/open smoothness with V12.16.

## V12.18 menus highlight (Menus V11.4) + temporary SHORTS_TOP_DIAG
- Menu shader highlight: thin rim (1.4dp, up to ~0.5 white mix on the top edge, ~0.17 on the bottom edge) plus soft 5dp inner glow, light from the top (slightly left). Check dark/light themes: top edge reads as one crisp line together with the existing 0.8dp rim stroke (no doubled line, no thick white band), corners smooth, light-theme menu not washed out at the top, text unaffected. Log once: `V11.4 menu optics effect created`.
- `SHORTS_TOP_DIAG` (temporary): 2s after the first Shorts overlay in a process, logs the window size and up to 20 small visible views (≤160×120dp, clickable or ImageView) in the top 20% of the window: class@id, position, size, clickable, background class, padding, contentDescription (24 chars), 4 parent levels. Remove after the Shorts top button structure is known.
- V12.18.1: V12.18 filter returned `SHORTS_TOP_DIAG window=1080x2160 n=0` on the Shorts tab while the top bar (Shorts title, sound, search, more, chips) was visible. The diagnostic now logs, at 3s and 8s after the first Shorts overlay, every visible view overlapping the top 20% of the window with depth, class@id, position, size, child count, clickable, background class and contentDescription (max 90 lines per pass).
- V12.18.2: V12.18.1 logged `window=1080x2045` with no lines: the first overlay's `getRootView()` was a detached prefetched Shorts page. The diagnostic now walks the activity decor view and logs `root=… overlayAttached=… overlayRoot=…` in the header.

## V12.19 Shorts top bar glass
- Shorts header search and "more" (Toolbar@toolbar > Litho host > clickable ComponentHost 40dp with one 24dp ImageView) get the toolbar glass circle (dark style, ~37dp) as the cell background on the existing Shorts button scan; the surface draws only while the cell keeps the content description it was installed with. `SHORTS_TOP_DIAG` removed.
- Test: Shorts tab and Shorts opened from Home/channel, swipe several Shorts, image posts (top bar), open/close Shorts search and the more menu, tap/long-press ripple, then go Home/Subscriptions/You: no stray circles on other toolbar items (logo, avatar), no double circle on Home search/notifications/cast, toolbar layout unchanged. Light theme, rotation, Liquid Glass buttons deselected (no circles).
- V12.19.1: Shorts top bar circles capped at 38dp (was the 44dp toolbar cap); ordinary toolbar circles unchanged. Compare with the right-side action circles.

## Workflow: skip unchanged bundles
- Push a workflow-only or Markdown-only change to main/dev: build compiles, publish logs `Same official upstream and bundle sources as …; skip publishing.` and creates no Release or manifest commit. A change to a .java/.kt/apply.py/sign_mpp.py file, or a new official upstream release, still publishes. `workflow_dispatch` with `force: true` publishes regardless. New manifests carry `source_commit`.

## V12.19.2 upstream 2.7.0-dev.10 anchors
- apply.py entries may carry a 4th element: an upstream-shape marker (`"text"` must be present, `"!text"` absent). Old shapes (v2.6.0, v2.7.0-dev.4) must produce byte-identical output to the previous apply.py; new shape (v2.7.0-dev.10: `isViewCountShown()`, `createButtonCell`, `navigationBarTouched(View, MotionEvent)`) must apply twice cleanly and pass javac syntax check.
- Device (Prerelease): Shorts action circles, added buttons (clear screen/download) glass circle and ripple, view count cell (Settings → Shorts view count on) shows with no circle and updates; fast path still skips column.update only when no buttons and no view count. Navigation bar drag/long-press (You tab account switcher) still works.

## V12.20 toolbar circles off + stronger nav edge refraction
- Home/You/Subscriptions top bar: bell/search/settings/cast show no glass circle; click, ripple, badge unchanged. Shorts action circles and Shorts top bar circles still present.
- Navigation bar over bright/high-contrast content (thumbnails, text): edges show stronger pull with a thin flipped band; icons readable; no seams at caps; selection pill unchanged. Check all three presets and Eco quality; no new frame drops while scrolling.

## V12.21 iOS-style bar (frosted body, bright selected lens, dark outline)
- Over bright, dark and colourful content (search results, Home thumbnails, You tab): body reads as an even grey glass, content still faintly visible; icons readable. Selected pill visibly lighter than the body with a bright rim; press still clears and magnifies it. Thin dark outline visible on bright backgrounds, specular rim just inside. Light theme: light grey body, readable dark icons.
- No `Backdrop lens fallback` warning in logcat (AGSL compile). Scroll smoothness with the 5dp blur floor (raw path) — report any frame drops.

## V12.26 upstream 2.8.0-dev.3 (official "Liquid glass" patch)
- apply.py: `"?"` as the 4th element skips the entry if the file does not exist (files that only newer upstream versions have). Old upstream (v2.7.0, v2.8.0-dev.1) must still apply twice cleanly.
- Device (Prerelease): menus open, scroll and close with our glass, also while the menu scales in; text behind stays aligned. Shorts like animation: circle and icon height stay in place (findGlassIcon). Settings: About shows our version; the Liquid Glass row opens our dialog.
- Both "Liquid Glass navigation" and the official "Liquid glass" selected: one bar, no second lens, no detached search button; tab press and long press work. Only the official one selected: the official bar and menus work.

## V12.22 reference-matched bar (darkened clear glass)
- Compare side by side with the reference photos: over white (logos) the bar is mid grey with blurred but readable shapes; over a face/photo it is the same image darker, colours kept; selected pill a brighter clear lens; dark ~2dp outline; no grey haze. Light theme still readable.

## V12.25 shrink away on scroll
- Device: scroll Home/Subscriptions/You down (bar shrinks toward its bottom center, fades and is gone; touches there reach the page) and up (grows back; no jump, backdrop aligned at the end); reverse direction mid-animation; open a video, Shorts and another tab while hidden (bar is back at full size and opacity); miniplayer shown while hiding; rotation while hidden.
- "Shrink away on scroll" off: upstream slide. Upstream "Disable auto hide" on: the bar never hides. Android 9 and lower: upstream slide.
- Press another tab: one pill slides to it and stays when it opens; slide the finger off or long press "You": the pill goes back; Create/Search/Settings show only their own ripple; touch animation off shows the upstream ripple.
- V12.25.1: while hidden no empty band is left at the bottom, in every tab; the page, snackbars and miniplayer use the room of the bar; backdrop inside the bar aligned while it grows back.
- V12.25.3: minimize a video over a page with sharp shapes, wait, close the miniplayer: the content in the bar stays bent at the edge and blurred, without scrolling. No endless redraws at rest.
- V12.25.3: small scrolls back and forth do not toggle the bar; a clear scroll of 32dp does.
- V12.25.4 Shorts: like and unlike repeatedly, on Shorts with the plain heart and with their own like animation: circle, icon height and ripple stay in place from the first frame; swipe and clear screen right after a like leave no circle behind.
- V12.25.2 Shorts: pause, wait 2 s, resume: the glass follows the video again at once; seek while paused, swipe from a paused Short, return from comments or another app: no old picture in the circles.
- V12.25.2 bar: tab press shows one pill, theme change, font size, rotation, Shorts and back, hidden or added tabs: capsule and buttons laid out right with no visible jump.
- Performance: 120 Hz scroll with the animation running; no frames requested while hidden. Compare `dumpsys gfxinfo` with "Shrink away on scroll" on and off.

## V12.27 one patch
- Manager shows one patch of ours, "Liquid Glass UI", selected in a fresh selection; the three old names are gone. With a saved selection from an older bundle, check whether it is selected.
- Selected: glass bar, glass menus and Shorts circles all present, Liquid Glass row in the settings. Deselected: none of them.

## V12.28 bar styles
- Same Home position, dark theme, one screenshot per style (restart after saving). Clear: shapes and colours behind readable, white icons still readable over a white thumbnail. Tinted: no readable text behind the icons. Balanced: same brightness as V12.27, colours a little deeper.
- Custom: moving blur from 0 to 45% and tint below 25% changes the bar. Quality Eco/Balanced/High: same blur on the raw path; High only updates more often and splits colours at the ends.
- Light theme: icons readable in all styles. No `Backdrop lens fallback` in logcat.

## V12.29 Shorts top bar circles and SHORTS_DIAG
- Pause and resume a Short 5 times: every button of the top bar (sound, AI, search, more) has its circle from the first frame, in both states. Swipe to the next Short, open an image post, go to Home and back: no circle on a wrong or empty place, none in the Home top bar.
- Temporary `SHORTS_DIAG` lines (at most 40 per process): `buttons=` with `targets=`, the tree of the first action button, `circles` with radius and opacity. Remove after the action button circles are confirmed.
- RenderNext buttons (icon and label drawn by the button): like, comment, share and remix all have a circle of the same size, centred on the icon, not touching the label; none on the sound button. Like and unlike, swipe, clear screen, hidden labels. Accounts with the old layout: 38dp circles as before.

## V12.30 Shorts buttons drawn in one view (RenderNext)
- Side: like, comment, share, remix (also dislike) each have a 34dp circle centred on the icon, none on the sound picture, none on chips, channel or title. Like and unlike: the circle stays. Swipe quickly: circles move with the icons, none left behind. Shorts with hidden buttons or without sound.
- Top: sound, AI, search, more have a 38dp circle, the arrow of the "Shorts" title has none; pause and resume 5 times. Home, Subscriptions and You: no circles in the top bar after Shorts.
- Old layout (views per button): 38dp circles and ripple as before.
- Temporary `SHORTS_DIAG`: `top`, `side` and `circles` lines, at most 15 each. `nobounds` or an empty image list explains a missing circle.

## V12.31 Shorts circles like the reference picture
- All Shorts circles (side, top bar, image posts): one even gray film and one thin even rim, no diagonal shine. Icons readable on white and on black video.
- "Shorts video glass" on: the video behind the circles is only seen as soft colors, no pattern of dots, follows the video. Off: even film only.
- Top: sound, AI, search, more, and the back arrow of Shorts opened from the feed. No circle on the arrow of the "Shorts" title. Home top bar unchanged.
- Temporary `SHORTS_DIAG top` line: `element` or `toolbar` is the header found; `none` lists what is shown at its place with the view ids.

## V12.32 Shorts top bar after Home
- Start the app on Home, then open Shorts: sound, AI, search and more have a 38dp circle in the first second. Also: start directly on Shorts, Home > Shorts > Home > Shorts, Short opened from the feed.
- Home, Subscriptions, You and search pages: no circles in the top bar.
- `SHORTS_DIAG top toolbar` with the Litho cells (`bg=ButtonBackground`) is the correct result.

## V12.33 player button glass
- Portrait and fullscreen, bright and dark video: play, previous, next, time, fullscreen and quick action buttons show the video bent at the edge, a thin rim brightest at the top left, icons readable on white video.
- The glass follows the moving video while the controls are shown, fades with them, and shows no picture of the previous video. Buttons over the black bars in fullscreen have no hole. Press feedback as before.
- "Player button glass" off (restart): the buttons look as in the app. Battery saver on: rim only. DRM video: rim only.
- Prerelease with the official "Liquid glass" player buttons on: the official glass is drawn, not both.
- logcat: one `v12.33 player glass active` line, no `player glass off`. Heat and stutter with the controls held open.

## V12.33.1 player glass while paused
- Fullscreen: pause, wait 5 seconds, zoom the video to fill and back, seek while paused: within about a second the glass shows the video that is behind it, at the right place. Same with "play for under a second, then pause".
- While paused with the controls shown the glass does not flicker. Hide the controls: no more copies. `v12.33 player video not copied` in logcat means the video could not be copied, then only the rim is drawn.
- `SHORTS_DIAG` is removed; the earlier sections that name it no longer apply.

## V12.34 player glass measured from the iOS photo
- Next to a straight edge in the video, a round button shows the edge curled into an island near its side; text behind a pill appears upside down in its upper half. Rim bright at the top and bottom, nearly gone at the sides.
- White video: icons and the time still readable. Dark video: the glass is not brighter than about 10% above black. No shimmer at the rim while the video moves.

## V12.35 clear player glass
- Fullscreen, controls shown: play, previous and next are a little lighter than the video around them, not gray. Time, chapter and quick action pills are about as bright as the darkened video beside them, not milky. The bright line of the like pill is as white as that of the play button.
- A button that is half over the black bar has no bright line where the video ends.
- White video: icons and the time still readable. Vivid video: the colors in the glass are not grayed.
- Touch play, next and fullscreen: the ripple shows as light and fades out. "Button background opacity" at 60%: the glass is darker. "Player overlay opacity" at 0%: the bottom pills are as bright as the undarkened video.
- Controls fade in and out: no dark disc flashes before the glass. The rims of the quick actions disappear with their pills. Portrait and fullscreen, rotate while the controls are shown.
- logcat: one line `v12.35 player glass active; ... shade=app 0 60 60` (the darkness of the app's layers in percent). `shade=usual` means the layers were not found, then a measured curve is used.

## V12.36 clear player glass, dark layers read the right way round
- Fullscreen, controls shown: play, previous and next have the same lightness at their top and bottom, a little lighter than the video around them. The like pill is about as dark as the video beside it. (V12.35: the buttons got darker toward their bottom and the pills were milky.)
- Text in the video behind the play button can still be made out, and is bent near the rim. While the video plays, small text behind the glass does not flicker.
- logcat, once for each size of the video: `v12.36 player glass active; copy=960x540 ... shade=app 62 27 1 27 62`, the darkness in percent at the top, 1/4, middle, 3/4 and bottom of the video. The middle must be the smallest number.
- Pause, wait until the controls hide, touch the video: the glass is right within about a quarter of a second, also in portrait.
- No stutter and no heat while the controls are shown for long: the copy is four times as large as in V12.35.

## V12.37 player glass that moves with the video
Look at it moving, with a screen recording. Screenshots cannot show what was wrong in V12.36.
- Fullscreen, controls shown over a video with movement: something that passes a button moves in the glass at the same moment as beside it. No lag, no jumps, also with a 60 fps video and at another playback speed.
- Touch the video: the icons fade in and the glass bulges out of the video within about a third of a second. No dark disc and no second faint picture of the video before it. As the controls hide, the glass flattens again.
- Hold play, previous, next and fullscreen: the button grows a little, lights up from the finger, and swings back once. The click works as before. A button with no free space around it only lights up (`room=0` in logcat).
- Pause: the glass stays still. Seek while paused: the new picture is there within a second. Another video, miniplayer, rotate, portrait: no picture of an earlier video.
- "Remove animations" in the Android settings: the glass is there at once and does not swell. Battery saver and DRM video: rim only, as before.
- logcat, after 2 seconds with the controls shown: `v12.37 player glass follows the video; pictures/s=24.0 copy=5ms behind=0/48`. pictures/s is the frame rate of the video, or half of it for 50 and 60 fps if a copy takes over 6 ms. behind is how many of 48 pictures came too late. `timed` in its place: the frames of the player are not followed, which is wrong for normal videos.
- logcat, for the first two touches: `v12.37 player button pressed; room=.. swell=..%`. None: the app does not mark its buttons as pressed.
- Heat and stutter with the controls held open for two minutes: the video is copied for each of its frames now, up to 60 times a second instead of about 13.

## V12.38 bottom bar while the miniplayer is closed
- Home with the miniplayer: close it with X, and by dragging it down. The bar and its glass stay where they are. Before, YouTube put the bar 180 px below its place at once and slid it in again within about 0.25 seconds (`BAR_DIAG` log of V12.35: `PivotBar ty=180` right before `WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED`).
- The maximized and the fullscreen player still hide the bar, and it comes back with the miniplayer. Hiding the bar by scrolling still works.
- Prerelease with official 2.8.0-dev.6 or later: the official patch does the same, nothing of ours is changed there.

## V12.39 player glass as on iOS over the same video
- Fullscreen, controls shown: the whole video is darker, also in the middle (about 70% of its lightness), and evenly so together with YouTube's own layers at the top and the bottom. As the controls hide, all of it is as light as before again. Nothing dark stays: next video, miniplayer, rotate, close the player, lock and unlock.
- Play over text: the text is clear in the middle of the button and bent like petals toward its rim. Previous and next over a plain bright wall are lighter than the wall beside them. The icons are readable on white video.
- Hold play: the whole button lights up, most near the finger, brightest right after the touch. It fades out within about half a second.
- As the controls fade out, no gray disc is seen in the place of a button.
- "Player overlay opacity" of the official settings at 50%: the middle is about half as much darker. At 0%: the video is not darker, and the glass is a bit darker than white video, as in V12.37.
- logcat, once for each size of the video, about half a second after the controls: `v12.39 player glass active; ... shade=app 62 43 31 43 62`. The middle was 1 before. `player dusk off`: an error, the middle is not made darker.
- Heat and stutter as in V12.37. The darker layer is drawn in the window of the app, only when it changes.

## V12.40 player glass in portrait
- Portrait player, controls shown, bright video: play, previous and next are about as light as the video around them or lighter, not a gray disc. The icons are readable on white video. Fullscreen looks as in V12.39.
- logcat in portrait: `v12.40 player glass active; ... shade=app 62 43 23 5 0`. The app has a single layer there, from the top down, and no layer of ours is added.
- `BAR_DIAG` is removed; the earlier sections that name it no longer apply. The bar still stays in place as the miniplayer is closed.

## V12.41 the glass is there with the icons
- Touch the video, in portrait and fullscreen, playing and paused: each button appears as glass together with its icon, no icon without glass first. A slow playback of a recording shows the ring from the first few frames on.
- The video is not clearly seen twice in the buttons while they fade in. As they hide, the glass flattens as before, without a dark disc.

## V12.42 the glass of Apple's player, as large as on an iPhone
- Fullscreen, controls shown over a colorful video: the glass of play is about a fifth of the width of a phone held upright (76dp), previous and next 54dp. All three are full circles, never cut off by a straight line, also as they appear, disappear and are touched. They do not touch each other. The icons and what a touch does are as before.
- The colors in the glass are a bit brighter and stronger than beside it. Its edge is one thin light, brightest above left and below right, nearly gone in between. No dark line and no shadow. The time, chapter, fullscreen and quick action pills have the same edge.
- Touch the video: the glass is there with the icon, a bit too large, and settles within about half a second. It is not a gray disc at first. As the controls hide it gets larger and thinner.
- Hold play: the whole glass lights up and grows by 8%, then swings back once.
- Portrait player and a small player (split screen): the larger circles do not cover the title, the seek bar or each other.
- Video that cannot be copied (DRM), battery saver: the black circles are as large as the glass and have the soft edge.
- logcat, for the first two touches: `v12.42 player button pressed; glass=228 in 168x168 240x240 .. swell=8%`: the size of the glass, then of the button and of the layouts it is in. Needed if a circle is cut off.
- Heat and stutter as in V12.37: the video is copied as before, but the three circles are 1.8 times as large to draw.

## Stable entries in the changelog of dev (2026-12-25)
- After a Stable build `CHANGELOG.md` of dev has the new Stable entry, in the order of the versions, and its own entries are as before. A build of main without a bundle change publishes no Release but still adds what is missing.
- Manager with Prereleases turned on: the newest Stable version is in the history, the older Stable ones below it. Dev builds are listed only above the newest Stable one, as with the official patches. An app patched with an older version shows its update.
- A dev build that runs while a Stable entry is added is still published. With any other new commit on dev it is skipped as stale.

## V12.43 glass at the top of the player, smaller glass above the page
- Portrait, player above the page: the glass of previous, play and next is as large as the circles of the app (56dp and 40dp). Full screen in landscape: 76dp and 54dp as in V12.42. Turning the phone changes the size without a leftover of the old one.
- Minimize, cast, captions and settings have a glass circle of 36dp around the icon, also after the captions are turned on or off and after a cast device appears. The icon does not move. The autoplay switch has no circle.
- A touch on a button at the top lights up the glass and swells it, and is still handled by the app. Buttons moved to the top in the settings have the circle too. A hidden button leaves no empty circle.
- `v12.43 glass at the top of the player off` in logcat: the circles could not be added, the app draws the buttons as before.

## V12.45 less work for the glass of the player buttons
- The glass looks as before in portrait and in full screen: small text behind a button does not break or flicker, and the glass is there from the first moment the buttons are seen, also the first time after the app starts.
- logcat: `v12.43 player glass active; copy=640x360` in portrait and `copy=768x432` in full screen (16:9), and `v12.45 player glass follows the video; pictures/s=... copy=...ms`, with up to about 30 pictures a second. Before: 960x540, 29 pictures/s, 7 to 8 ms.
- `v12.45 only buttons at the top are left; the video is not copied for them`: the app left a button such as cast alone. The video was copied all the time before that.
- Slides or a still picture: the glass follows a change within a tenth of a second.

## V12.46 less work for the glass of the Shorts buttons
- The circles look and move as before: while swiping, after a like, with the clear screen, over image posts and with the added buttons. The buttons and the video below them still react to touch.
- A video that hardly changes behind the buttons: the circles follow a cut within about 0.2 seconds.
- logcat, twice for each start of the app after a minute of Shorts: `v12.46 Shorts video glass in 60 s: copied ..., drawn ...`. Before, both were about 600.

## V12.47 Shorts videos that are not as tall as the screen
- A square video: the buttons over the video have its colors, those over the black below it are dark like the circles at the top. A button on the edge is dark from there.
- A wide video that no button is over: all circles are dark, also right after a Short that fills the screen, and get the colors again with the next one that does.
- A video that fills the screen looks as before.

## V12.48 less work for the player glass with the render quality "Eco"
- Liquid Glass settings, render quality "Eco", restart: the glass of the player buttons follows the video a bit less smoothly, but its picture is never older than about a tenth of a second. It comes and goes, swells when touched and has the same look as before.
- "Balanced" and "High": as smooth as before.
- logcat: `v12.48 player glass follows the video; pictures/s=... slow` with 12 to 17 pictures a second for "Eco" (also when the device is warm), and up to about 30 without `slow` otherwise.

## V12.50 player button glass without the official glass code
- Nothing may look or move differently from V12.49: buttons in portrait and full screen, the time, the quick actions (like, share) in full screen, the round glass at the top, the SponsorBlock skip button, the swipe overlay, the buttons of the official patches at the bottom, press, fade in and out.
- "Glass player control buttons" tint (official setting): none, a color, and the colors of the video. The last one now reads the picture behind the glass instead of a copy of its own.
- With the official Liquid glass and its player buttons on, the official glass is drawn after a restart, also in the miniplayer.
- "Player button glass" off: the official glass (or the black circles) as before.

## V12.51 the seekbar glass is taken out
- Dragging the seekbar shows the dot of the app, in portrait and full screen, also with a custom seekbar thumb (official setting). The "most replayed" graph and the SponsorBlock segments are not covered.
- The glass of the buttons is as in V12.50.

## V12.59 held buttons after many Shorts
- Scroll through 20 Shorts and hold a button on each: it always works. Leave the Shorts, come back, and open a Short from Home and from Subscriptions: it still works.
- Rotate the screen or change the theme of the system (the app is created again), then hold a button of a Short.

## V12.58 held circles become a pill
- Hold like, comments, share and remix: the circle stretches to both sides into a pill, the icon stays in its middle, and the count or name below is not covered. It swings back to the same circle as before.
- An image post: the same. Search and more at the top still grow as circles.
- The pill is not cut off at the right edge of the screen or at its left side.

## V12.57 held circles and texts
- Hold like, comments, share and remix: the circle ends just above its count or name and below the text of the button above.
- With an added button (clear screen) in the column: hold like, the circle stays below the text of the added button.
- An image post: the same.
- Official 2.9.0-dev.2 and later, with the official glass player buttons off: the heatmap above the seekbar is drawn by the app as before while seeking, not as glass.

## V12.56 held buttons at the top, on image posts, and not missed
- Hold search and more at the top of a Short: the circle grows a little (less than those on the right, as it is close to the edge of the screen and to the next button), is not cut off at any side, and goes back. No grey disc of the app in it.
- Hold the buttons of an image post: as on a video, but without the bent edge.
- Hold a button on the right for some seconds and move the finger a little: it stays large. Slide away (about 20dp): it goes back.
- Many Shorts in a row, hold a different button on each, right after a swipe too: it works every time.
- After leaving the Shorts: the top bars of Home and other pages have no circles and their buttons have their own press effect.

## V12.55 held Shorts buttons
- Hold like, dislike, comments, share, remix and the added button (clear screen): the circle grows by about a half, becomes clear with a brighter edge, and swings back when the finger leaves. The circles that are not held stay as they are.
- A short tap shows it for a moment, and the button still works. Double taps, likes with the heart animation, and opening the comments are as before.
- Swipe to the next Short with the finger starting on a button: no circle swells, and the swipe is as smooth as before.
- Slide the finger off a held button: the circle goes back at once. Leave the Short while holding: no swollen circle is left when coming back.
- White, dark and colorful videos: the white icon stays readable. No grey disc of the app inside the clear glass.
- With "Shorts video glass" off and in battery saver: a thin film with a bright rim swells instead.
- With the animations of Android turned off: the circle changes its size at once.
- With "Copy text" or the hold gesture of the player included: both still work.
- logcat: `v12.55 Shorts button pressed` once after the first press.

## V12.54 menu glass without the official glass code
- Nothing may look different from V12.53: the menu of a video on Home, the player settings and quality menus, the menus in Shorts, the sheets of Morphe, light and dark theme.
- The edges bend what is behind them, the text stays readable, the rim is brightest at the top left.
- Scroll with a menu open, drag a sheet down and up again, open a menu inside a menu: no flash of another glass and no square corners.
- Battery saver: the menu has the glass of the phone or a plain blur instead. Turned off again, the next menu bends its edges again.
- With the official "Liquid glass" patch also included: the menus are still ours.
- logcat: `v12.54 menu glass` once after the first menu.

## V12.53 Shorts button glass without the official Shorts code
- Nothing may look or work differently from V12.52: circles behind like, dislike, comments, share and remix (not the sound), search and "more" at the top, image posts, and the added button (clear screen) above them.
- Swipe through Shorts quickly and slowly, like and unlike, open the comments and close them, pause, long press for the faster speed, turn the clear screen on and off.
- With "Hide action button labels": the buttons are closer together and each circle is behind its icon, also right after a swipe.
- With all added buttons turned off: the circles are still there.
- Leave the Shorts for another tab and come back; open a Short from Home and from Subscriptions.

## V12.52 navigation bar glass without the official glass code
- Nothing may look or move differently from V12.51: the bar at rest and while scrolling, tab changes (also quick ones), a press on another tab, dragging the pill to another tab, Create, long press on You, hiding and showing on scroll, the miniplayer, the bar in the Shorts player, light and dark theme, battery saver.
- The preview in the Liquid Glass settings follows the sliders, and shows the official glass when Liquid Glass is off.
- Rotate, open the search and go back, and close and open the app: the bar is glass again and its tabs react.
- Liquid Glass off (restart): the official glass bar as before, sliding out on scroll.
- logcat: `v12.52 navigation bar glass` once for each bar.

## V12.67 모르페 토큰 API 제거

- YouTube: "Morphe MicroG 스트림 스푸핑"에 끔과 로컬만 있고 로컬이 골라져 있는지, 영상이 1분 넘게 재생되는지.
- 번들 안에 `not with a fork`와 `app.morphe.microg.api`가 없는지.

## V12.68 유튜브 전용 번들

- Manager에서 이 번들에 YouTube Music과 Reddit이 안 보이고, YouTube 패치 목록은 전과 같은지.
- 번들 비교: 전 번들과 견줘 빠진 파일은 music·reddit뿐이고 `extensions/youtube.mpe`가 같은지.
