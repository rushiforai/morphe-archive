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
- Open from the settings list and search with the keyboard visible; keyboard should hide. Test dark/light theme, large font, landscape and scroll, all four preset tiles, custom sliders, save/cancel/reset, unchanged save, and restart. Check no extra resource XML or resource IDs are added. Static preview is illustrative and should not create a rendering loop.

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
