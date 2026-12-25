# Development Roadmap

Baseline: Samsung Music `16.2.46.0`.

## Dev45 withdrawal and Dev46 recovery

Dev45's experimental Full Player / inline-lyrics lifecycle change caused a target-device regression and was withdrawn. The implementation source for `InlineLyricsExtension.java` was restored byte-for-byte to the Dev44 baseline. Dev46 is a recovery build of that known-good player/lyrics implementation; it does not claim to solve the original album/title transition overlap or the pre-existing player disappearance issue.

Future work on those two issues must be isolated from the lyrics attach/detach lifecycle, built as a separate candidate, and accepted on the target device before release.

## Dev47 candidate — lyrics auto-scroll and diagnostics

**Candidate branch; compile and target-device acceptance pending. This is not a claim that the original overlap or black-screen bugs are fixed.**

- Replace the Full Lyrics panel's fixed ScrollView smooth-scroll movement with a cancellable, distance-scaled ValueAnimator using a restrained decelerating curve.
- Preserve the existing manual-scroll grace period and cancel automatic movement as soon as the user touches the lyrics list.
- Observe the verified Full Player playback-state callback and record read-only snapshots of album art, album transition image, title, artist, and lyrics card positions / translations around the callback. Do not modify native view properties or Samsung's playback-state handling.
- Log the inline overlay's visibility / touch state when no lyrics are available, and log Full Lyrics Dialog show, dismiss, and native LyricsView visibility restoration.
- Keep attach(), detach(), setLyrics(), and clearLyrics() unchanged. No native album animation is disabled and no card-positioning strategy is changed in this diagnostic pass.

Device acceptance must confirm the new fingerprint matches Samsung Music 16.2.46.0, capture Play/Pause motion logs, check manual and automatic lyrics scrolling, and reproduce the no-lyrics track transition with Logcat enabled. Only then should a separate minimal position fix be chosen for the original title overlap or any player-black-screen regression.

Baseline: Samsung Music `16.2.46.0`, latest published patch bundle Dev35.

The roadmap is deliberately incremental. Each runtime feature should be developed on its own branch, built in CI, and tested on the target Samsung Music version before the next dependent feature starts.

## Dev27 — Foundation and compact settings

**Completed:** establish the source of truth and compact settings surface before adding player UI.

- Remove duplicated, unreferenced settings implementation.
- Bring README and reverse-engineering notes up to date with Dev26.
- Establish one restrained visual direction for all future patches.
- Replace the abstract preview with a quiet Mini Player preview featuring small floating controls.
- Keep the existing blur and tint ranges and the Save / Cancel / Reset behaviour unchanged.
- Keep settings limited to installed features; do not add decorative or non-functional toggles.

The settings UI should stay compact: one preview, blur, tint opacity, and Save / Cancel / Reset. A future option is added only when its runtime behaviour and rollback path are implemented.

## Dev28 — Now Playing refinement

**Implemented; device acceptance completed by the project user.** This first pass styles verified native views without restructuring Samsung's player hierarchy.

- Round the existing album ViewPager's clipping outline without moving or wrapping its children.
- Derive a muted accent from the current album artwork and use it for the native seek-bar progress / thumb.
- Add subtle foreground-only press ripples to the existing previous, play/pause, and next controls.
- Slightly soften the artist label while retaining Samsung's native title typography.
- Restore original outlines, tint lists, foregrounds, and alpha when the Full Player scene exits.
- Keep the patch opt-in and separate from all lyrics hooks and playback / seek logic.

## Dev28.1 — Full Player control layout refinement

**Implementation candidate; device acceptance is pending.** This is the visible layout pass that follows Dev28's styling-only work.

- Give shuffle / repeat 48dp touch targets, previous / next 52dp targets, and the primary play control a 60dp target.
- Add balanced horizontal margins and distribute the existing native control chain evenly.
- Give previous / next restrained circular surfaces and the play control a subtle artwork-tinted surface.
- Apply a medium-weight title face without overriding its native size, colour, marquee behaviour, or accessibility.
- Before changing geometry, verify that the row is measured below the seek bar. The independent lyrics rectangle stays above the seek bar; controls remain below it.
- Restore original backgrounds, dimensions, margins, chain style, and typeface on scene teardown.
- Do not reparent controls, replace Samsung click listeners, or modify playback / seek callbacks.
- Keep the patch opt-in until the target device passes the layout and regression checklist.

Device acceptance must cover portrait and landscape / resized layouts where supported, narrow and wide screen widths, short and long titles, bright and dark artwork, all five transport controls, seek-bar dragging, inline lyrics visible / hidden, and Full Player teardown / re-entry. Confirm that the lyric card never covers a playback control or intercepts its touch.

## Dev29.1 — Lyrics clearance and floating-glass polish

**Implementation candidate; device acceptance is pending.**

- Anchor the inline lyric capsule to the real native action row: `list_button`, `favorite_button`, and `add_to_playlist_button`.
- Centre the lyric capsule in the free vertical band between the artist label and the action row. On compact layouts, keep it directly above the action row with a fixed safety gap.
- Listen to the action-row and card layout changes so its position follows the measured native views rather than a fixed screen percentage.
- Refine the capsule to a smaller frosted-glass surface: lower blur and tint, thinner border, shorter shadow, tighter padding, and a slightly narrower width.
- Honour the user's Glass settings while capping the lyrics card's blur / opacity to keep text readable and avoid a heavy slab.
- Remove permanent filled circles from previous / next; keep the native touch targets and press ripple. Only the main play button receives a restrained artwork-tinted glass surface.
- Keep the queue, favourite, add-to-playlist, lyrics, seek, and transport controls as native clickable views. Do not reparent any native control or replace its listener.
- Keep lyrics synchronization, independent panel, line highlighting, close behaviour, and row-seek code untouched.

Device acceptance must confirm the complete action row remains visible and tappable with lyrics on both short and long songs, and that no overlap appears after track changes, rotation / resize, repeated open / close, or Full Player re-entry.

## Dev29 — Mini Player refinement

**Implementation published in Dev32; device acceptance is pending.** Improve the existing opt-in Mini Player Liquid Glass patch rather than introducing a duplicate patch.

- Apply the artwork-tinted surface to the native Mini Player container only.
- Reuse the same `GlassBackdropDrawable` when the track artwork changes; update its tint instead of rebuilding and replacing the drawable every time.
- Keep Mini Player artwork tint state separate from the Full Player lyrics-card tint state.
- Use a restrained rounded outline, low-key border / sheen, and modest elevation.
- Restore the exact original background, outline provider, clipping flag, and elevation when Samsung detaches the Mini Player scene.
- Invalidate delayed artwork callbacks on detach so they cannot restyle a view after it has left the scene.
- Preserve Samsung's native child views, button backgrounds / foreground feedback, touch targets, click listeners, layout parameters, playback behaviour, and accessibility.
- Add a persisted Corner radius control (0–28dp) to Appearance; 0dp produces square corners and the settings preview reflects the selected value.
- Keep the existing Appearance settings and opt-in behaviour. Add no extra animation.
- After this radius control, freeze Mini Player scope and move to Dev30 — Library; do not schedule further Mini Player redesign passes.

Device acceptance must cover artwork changes, rapid track skipping, dark / bright covers, Mini Player collapse / reopen, navigation between library tabs, button taps, and lifecycle restoration. Confirm no change to the original button touch areas and that the native surface is restored after leaving the Mini Player scene.

## Dev30 — Library

**First implementation pass in progress; device acceptance is pending.**

- Hook only the verified My Music tab setup method and operate inside its existing ViewPager.
- Apply soft 8dp list-artwork and 12dp grid-artwork clipping to the existing `thumbnail` views.
- Keep native row bounds, LayoutParams, backgrounds, click listeners, and touch targets unchanged. Additional row/grid spacing is deferred until it can be implemented without changing native hit regions.
- Give the active My Music tab label a slightly stronger weight while retaining Samsung's native tab selection state and colours.
- Preserve native adapters, list rows, checkbox / multi-selection behaviour, now-playing indicators, More buttons, popup actions, and accessibility. Do not replace row backgrounds or click listeners.
- Keep the patch opt-in and restore artwork outlines, tab typography, and observers when My Music detaches.
- Inspect popup-menu hosting and selection visuals as a separate follow-up only after their exact runtime owners are confirmed. Do not theme menus by changing a global popup style shared with other screens.
- Avoid duplicate library modes or unnecessary new navigation.

Device acceptance must cover Tracks, Albums (grid and list where available), Artists, Folders and nested folder navigation; scrolling; multi-select; checkbox actions; Now Playing indicators; More menus; tab switching; and repeated My Music attach / detach. Confirm that native touch areas, sort / filter actions, and popup menu actions remain unchanged.

## Dev31 — Lyrics Plus

- Add font size and line-spacing controls.
- Add a per-track timing offset only after its save/restore behaviour is verified.
- Improve active-line and auto-scroll preferences.
- Add word-by-word karaoke only when real word timestamps exist.
- Keep translation and transliteration optional and only where a reliable source exists.

## Dev32+ — Practical music tools

Evaluate additions such as smart playlists, queue improvements, library search, file information, and listening statistics. Each must solve a real user need and remain lightweight.

## Dev35 — Aurora Glass experience

**Integrated implementation candidate; target-device acceptance is pending.**

- Add one aggregate patch, default-selected in Morphe Manager, which depends on the existing independently testable Library, Now Playing, Full Player, synchronized-lyrics, and Mini Player patches.
- Use one shared, genuinely blurred rendering of the active album cover for Library and Full Player. It is static by default; optional movement is slow and persisted as a Settings toggle that defaults off.
- In My Music, keep Samsung's `ScrollableTabLayout` and tab click/scroll behavior. Add safe end-scroll padding and reveal the selected tab without enlarging its native text width. Put Search and Settings together in one shared pill behind their common native container.
- Keep Library rows and their touch bounds untouched. Apply only a restrained translucent list surface, rounded existing artwork, selected-tab pill, and reversible toolbar/tab styling.
- In Full Player, preserve Samsung's native album-art ImageView and ScaleType, use a circular seek thumb, and place a restrained glass capsule behind the measured native transport row.
- Refine the independent lyrics pill to show a `LYRICS` label, one current line, and an expanded three-line view. Long press opens the existing full lyrics panel.
- Do not change the lyrics timing-model lookup, position ticker, active line selection, full-panel synchronization, line-seek dispatch, Samsung's native LyricsView, or the repaired `ViewHolder.v` click fallback.
- Restore all original view backgrounds, foregrounds, outlines, typefaces, scale types, colours, scroll properties, and observers at the corresponding scene detach boundary.

Device acceptance must cover first launch, tab-end scrolling and selection on narrow screens, Search and overflow actions, Tracks / Playlists / Albums / Artists / Folders, scrolling and multi-select, playback and seek, all five transport controls, bright/dark album artwork, lyrics tap/long-press/expand/line-seek, Mini Player album changes, Settings Save/Cancel/Reset, and repeated attach/detach. CI compilation is necessary but is not device acceptance.
## Dev36 — visual regression correction\n\n**Implementation candidate; build and target-device acceptance pending.** This pass corrects the actual Dev35 screenshots rather than adding new features.\n\n- The Search and Settings icons share one compact background capsule. The individual action views keep their native backgrounds, foreground ripple, touch bounds, and click listeners.\n- The Library Aurora is visible through the actual opaque full-page fragment surface, including the empty Favorites state. Original page and list backgrounds are restored on detach.\n- The shared Aurora surface uses a low-resolution, centre-cropped and box-blurred rendering of the current album cover. Brightness-aware dimming preserves contrast. The default remains static; the existing Settings switch enables only slow drift.\n- The Full Player album artwork view is no longer assigned a new ScaleType. The native artwork hierarchy and rendering stay Samsung-owned.\n- The Full Player control surface is one measured, inset capsule behind the native transport buttons. No button is re-sized, re-parented, re-chained, or given an individual filled circle. The broad OEM rectangular backing is replaced only inside the measured row bounds and restored at scene detach.\n- Preserve all lyrics timing, active-line, full-panel, seek, native row click and `ViewHolder.v` fallback methods unchanged.\n\nDevice acceptance must specifically compare the two Dev35 screenshots: Search + Settings appear inside one joined pill; Favorites empty-state area shows the blurred artwork colours; Full Player cover remains visible in its original position; transport controls remain native and the single capsule does not cover secondary actions, lyrics, seek or artwork. Then repeat track changes and detach / re-enter.\n## Release gate

A feature is not complete just because Gradle builds:

1. CI build passes.
2. The patch bundle is generated and version metadata matches.
3. The affected UI is tested on the exact target app version.
4. Playback, seeking, navigation, touch, and lifecycle regressions are checked.
5. Only then is the feature marked stable.


## Dev41 — Full Player metadata, Aurora glow and Library toolbar

**Screenshot-driven correction pass; CI and target-device acceptance required.**

- Position the expanded lyrics card from the actual Full Player root, not the descendant FrameLayout used to host the overlay. Keep it below both the song title and artist and above the native action row.
- Lift metadata more than the album artwork while the three-line card is open; restore original translations on collapse and scene exit.
- Remove cross-screen global artwork replacement. Each Library / Full Player surface uses the authoritative current-track artwork for its own scene.
- Add subtle radial glow fields derived from the active cover. The palette stays fixed for that track; optional slow motion moves the glow fields without hue cycling.
- Tighten the Search / overflow pill and only include the native Create Playlist action when visible on the Playlists toolbar.
- Do not modify lyric timing, selected-line highlighting, row-seek, native LyricsView, playback listeners, or the Mini Player.
