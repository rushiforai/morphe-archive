# Liquid Glass Navigation

Unofficial experimental Morphe-derived YouTube patch. Not affiliated with MorpheApp.

CI resolves published [Morphe Patches](https://github.com/MorpheApp/morphe-patches) release tags and applies the small source overlay before building a full MPP bundle.

- main: follows the official stable manifest.
- dev: follows the official prerelease manifest.
- Tracker runs every three hours (GitHub scheduling is best effort); dispatches only the channel with changed upstream tag and no active build. Failed overlay/build/signing preserves the previous published manifest; later checks retry.
- Project bundle versions use 3.0.<build-run> (stable) and 3.0.<build-run>-dev.1 (prerelease), separate from upstream versions to avoid historical custom-version downgrades. The Manager may choose the newer stable release for a prerelease source. Actual upstream tag and commit are recorded in the release and manifest.
- Liquid Glass v6 Balanced: contrast-aware optical shading, native background preference, bounded fallback capture (at most about 30 recordings/s in stable geometry), one sample for the resting bar, three-channel dispersion during tab motion, and battery-saver native fallback. Android 13+ for GPU refraction. Actual power savings require device measurements.
- **Liquid Glass UI** (navigation bar, menus and Shorts buttons in one patch) is selected by default; enable the original Glass navigation bar in YouTube settings. Use the resulting full bundle instead of combining it with the official one.
- No universal Manager/Patcher/YouTube compatibility or device test is claimed.

## V7.2 settings

Morphe settings > Navigation > Liquid Glass (Korean and English). Select the optional patch and turn on the standard glass navigation bar first. Choose Balanced (default), Clear, Tinted or Custom. Custom enables blur, refraction, tint and reflection sliders. Touch animation and automatic battery saver can be switched independently. The preference row and dialog are generated at runtime without new APK resource XML, strings or arrays. Setting changes use Morphe's restart mechanism; no repatching after V7 is installed. Turning off Liquid Glass restores standard Morphe glass. Native YouTube blur cannot be removed; the blur slider controls raw capture blur or additional native blur. Contrast and fallback opacity floors remain for readability.

## Diagnostics

Use `adb logcat -s LiquidGlassNavigation` to verify `v7.2 optional patch active`, `v7.2 renderer active`, and the number of overlapping views. Enable original Glass navigation bar and select the optional patch when patching a fresh APK.

Lens math is adapted from the supplied AndroidLiquidGlass 2.0.2 `Shaders.kt` and `Lens.kt`; styling and motion follow `LiquidBottomTabs.kt`, `Highlight.kt`, and `DampedDragAnimation.kt`. Haze 2.2.0 blur/effect reuse and noise/tint principles are adapted without importing the Compose libraries. See the third-party attribution and Apache license in `liquid-glass/`. This is not Apple's proprietary implementation.

## Source and license

GPL-3.0 with upstream additional section 7 conditions. The complete corresponding modified source and original LICENSE and NOTICE are included in build artifacts. See [upstream license](https://github.com/MorpheApp/morphe-patches/blob/v2.5.0/LICENSE) and [NOTICE](https://github.com/MorpheApp/morphe-patches/blob/v2.5.0/NOTICE). This is a modified, unofficial project.

## Build

See Actions for CI. For local builds, clone the desired upstream tag, run `python3 liquid-glass/apply.py /path/to/morphe-patches`, then run `./gradlew :patches:buildAndroid` in the upstream checkout with JDK 21, Android SDK and GitHub Packages access.

If GitHub Packages access fails, configure a read-only packages credential as repository secret MORPHE_PACKAGES_TOKEN and its username as variable MORPHE_PACKAGES_USER. Never commit credentials.

CI publishes signed MPP releases only after overlay, compile, ZIP and signing verification. This does not establish device compatibility or runtime safety. Keep MORPHE_SIGNING_KEY unchanged across both channels.

V7.2 uses Morphe CustomDialog with themed preset tiles, grouped switches, a preview and Custom-only sliders. Since V12.44 the preview is live: the drawable, renderer and shader of the real bar over a drawn page, drawn again only when a setting changes or the page is dragged. No extra APK resources are introduced.

V7.3 clips the native bottom-tab content and pressed effects to the glass capsule using a child outline, preserving the outer background shadow and native touch handling. No additional resource XML or GPU effect is added.

V7.4 replaces the ineffective child-only outline with a full PivotBar outline and limits selected-lens expansion. This clips the outside shadow as a deliberate trade-off and may change the area around the capsule in dark-player layouts. Window-level overlays outside PivotBar are not covered. Logcat tag LiquidGlassNavigation reports `v7.4 PivotBar clip active`.

## V8 efficiency
Selection lens uses a padded tab-sized RenderNode, allocated lazily on interaction; unchanged nested display lists and independent rim gradients are reused. Unchanged native backdrop recordings can be reused within 16 ms; drawable invalidation is immediate. Raw capture remains bounded at 34 ms when geometry is stable. Existing automatic power saver also falls back at severe Android thermal status. No FPS or battery savings are claimed until device measurement. Existing V7.4 outline and presets remain intact. Gradle dependency cache and bounded retries for resolution failures are enabled.

## V9 optical redesign
Balanced and High prefer available raw sibling capture, with native backdrop fallback; independent always-on selected convex lens samples the original capture rather than the bar's already refracted output. High adds resting spectral dispersion, Eco skips the second shader. Touch moves the selected lens visually, with damped spring return; actual tab activation remains YouTube's native input behavior. V7.4 clipping stays active. New quality setting is runtime-only; battery cost and actual optics need device validation.

## V9.1 optical efficiency
Keeps V9 quality, magnification, dispersion, spring and press geometry. Cached raw-source topology is validated at capture time and rescanned every 85/120/180 ms (High/Balanced/Eco), or immediately after geometry or source validity changes. Raw recording intervals stay 17/34/67 ms. Invisible shader pixels outside the rounded lens plus a 2px antialias guard skip optical work. The selection crop snaps outward to an 8px grid, without snapping the lens itself; unchanged clipping paths are reused. Actual GPU/power improvements require device profiling. New source views can take until the next topology scan to appear in the glass.

## V10 spring motion
Damped springs for lens center, width and pressure, velocity-dependent horizontal stretch, bounded frame integration and no invalidation when settled. Drag begins on the current regular tab after horizontal touch slop; a release on another regular destination dispatches a native tap after cancelling the original gesture. Create/search/settings and other action buttons are excluded; haptics are opt-in. System reduced motion and auto power saver snap the lens rather than sustaining animation. V9.1 optics, capture intervals and V7.4 outline remain. Device verification required, especially native drag activation.

## V10.1 smooth motion
During physical motion or active drag the bar retains its main refraction, spring geometry, tint and directional rim, but skips the secondary RuntimeShader/RenderEffect pass. Full selected-lens optics resume on the first settled frame. High-mode raw recording interval is at least 34ms during motion, returning to 17ms at rest; geometry changes still refresh immediately. Rim gradients reuse a local matrix instead of allocating new shaders and arrays. Spring physics, native tap dispatch, haptic setting and V7.4 clipping are unchanged. The moving lens has less independent refraction/dispersion by design; actual smoothness and the transition at rest require device testing.

## V10.2 rapid tab transitions
Keeps the fast lens mode across repeated tab changes within 220ms. During a rapid burst, raw capture has a 50ms minimum interval while motion is active; ordinary animation remains 34ms and resting High returns to 17ms. A single delayed invalidation restores the full lens after the quiet window, with no continuous idle frame loop. Spring velocity is retained across targets, and invisible subpixel tails settle earlier. Native page loading itself is unchanged. Device frame timing and visual quality still require testing.

## V11 Liquid Glass menus (optional)
The independent **Liquid Glass menus** patch is selected by default; enable Morphe's standard Glass menus setting. Reuses the upstream menu hooks, opacity/blur/dim preferences, clipping and lifecycle. Android 13+ eligible separate-window menus sample the activity behind the panel, add a one-sample rounded-edge refraction and directional rim, and reuse same-position recordings for up to 50ms. The original native blur or opaque fallback remains for unsupported/in-window menus; Android 12 has rim only. No changes to V10.2 navigation motion, native menu animations or APK resources. Video surfaces remain excluded; device tests are required. If power saver/thermal limits change while the menu is open, the custom effect reverts to ordinary backdrop blur; the system blur selection is reevaluated on the next attach/blur callback.

## V11.1 clearer menu optics
Rounded corners on already-rounded panels have a minimum 18dp radius, while square and bottom-sheet corner policy remains unchanged. The custom sampled lens uses 78% of the configured blur, a wider 24dp edge band (size-clamped), up to 20dp displacement and subtle 2.5% center magnification. Directional rim replaces rather than stacks with the stock rim; gradient is cached by bounds. Menu tint retains the configured opacity, with a slightly less milky color. Full stock blur is the shader failure fallback. Still one sample per pixel and the V11 50ms same-position recording interval; no animation loop or additional capture. Native entrance/exit animations are unchanged intentionally to avoid movement/capture misalignment. V10.2 navigation remains unchanged. Device validation required.

## V11.2 Clear Liquid Optics
The optional menu lens now uses 40% of the configured blur, a size-clamped 32dp edge band and up to 26dp inward displacement with a circular refraction curve. Analytic directional bevel lighting is integrated into the existing one-sample shader and the cached outer rim is softened. The 2.5% center magnification, 50ms recording cache, original menu animations, settings, native fallback and V10.2 navigation remain unchanged. Logcat reports effect creation once per backdrop instance. Runtime shader behavior, readability and performance require device testing.

## V11.2.1 About update check
The in-app About dialog checks the Liquid Glass repository's corresponding stable/prerelease manifest and compares numeric bundle versions, rather than treating every difference from official Morphe as an update. Equal/older releases do not prompt a downgrade; invalid or unavailable versions show no update status. Official links and credits remain unchanged. The five-minute version cache is respected. Menu optics and navigation are unchanged from V11.2.

## Default patch selection
Since V12.27 one patch, `Liquid Glass UI`, holds the navigation bar, the menus and the Shorts buttons, and is selected by default for fresh patch selections. Other sections describe the earlier separate patches. Existing saved Manager selections may take precedence; the original in-app Glass settings must still be enabled.

## V12.0 Liquid Glass buttons
A separately deselectable, default-selected YouTube patch adds lightweight translucent rounded glass surfaces and directional highlights to recognized toolbar icons and the Shorts action column using existing Morphe hooks. Keeps native clicks, labels, ripple, sizing and opaque/custom backgrounds. No top-bar container styling, video capture, optical refraction or extra render passes for buttons; real backdrop refraction remains in the navigation and menu renderers. Text/Litho-only buttons and unsupported background types remain native pending verified hooks. The Shorts glass-only path skips per-frame updates between the existing bounded scans.

## V12.1 circular buttons
Shorts button circles are centered on the native icon, not the full label/count cell; labels and touch areas remain native. Recognizes the official TAB_ACTIVITY notification enums. Recognized toolbar backgrounds can be layered below the circle when not explicitly tinted; a one-shot post retries installation after native setup. Explicitly tinted toolbar backgrounds remain native for safety. No video capture, new frame loop, or optical refraction is introduced.

## V12.2 / navigation V10.3 miniplayer recovery
When a player transition changes the app background, the navigation renderer invalidates both native and raw source state and refreshes on the next existing draw. Source rediscovery also refreshes the recording. The one-sample shader adds a theme-matched 66% support layer only to missing source alpha, preventing nearly transparent holes when excluded video surfaces or empty transient display lists are sampled. Fully opaque source pixels keep existing optics; no video capture, new frame loop, or changes to V10.2 spring/rapid-switch timing. Device validation required.

## V12.3 Shorts heart icons
Liquid Glass buttons uses the upstream Shorts icon style patch as a dependency and resolves the existing heart outline/fill assets for Shorts like outline/fill wrappers (24dp and 32dp). Original icon style selection and fallback remain for other icons and when Liquid Glass buttons is deselected. No custom APK XML resources are added by the overlay; the existing official icon patch performs its normal resource wrapping. Native actions, counts, dislike and regular video icons are unchanged.

## V12.4 Shorts heart fallback and sizing
Automatic icon style has no unsuffixed Morphe heart asset. The existing verified Fluent outline/fill variants now provide the fallback for both Shorts like wrappers, while an available chosen heart style is respected. The Shorts circle adds up to 16dp rather than 8dp to icon-view size, capped at 48dp and bounded by the existing cell. Eligible nonclickable child ImageViews are scaled to 120% once when native transforms are idle and cell space allows; labels, touch areas and toolbar dimensions are unchanged. Unsupported render paths remain native; no extra resource XML or frame loop is introduced by this change.

## V12.5 Shorts label clearance
The circular surface keeps the native icon center rather than shifting down to fit a larger diameter. The radius is bounded by the cell edges and nearest label, leaving a 3dp gap plus stroke clearance where a separate label is found. Unknown label layouts use the native icon bottom as a conservative limit. Eligible icon scaling is capped by available vertical space; the original 120% remains possible where it fits. No text, click target, toolbar, navigation or menu changes, and no new frame loop. Label discovery is bounded to the recognized action cell on the existing scan or geometry changes.

## V12.6 adaptive Shorts spacing
V12.5 could shrink the circle to the icon size because the native icon starts near the top of a cell. When exactly one separate TextView label is identified and both children have unused space inside their existing parents, V12.6 assigns up to 10dp of vertical slack to icon/label positioning to fit a larger circle (target up to 44dp diameter) with 3dp label clearance. Native transforms are not overwritten and offsets are restored when the anchor changes. Unknown or constrained layouts retain the conservative V12.5 fit. No new layout size, touch target, frame loop or capture work; actual sizing depends on native geometry.

## V12.7 separate native Shorts glass layer
Native action circles are drawn behind controls in the existing reel player overlay instead of being confined to each action cell. The layer uses the official action scan, excludes the sound cell, respects visible alpha and caches geometry, with at most eight targets and a 44dp target diameter. It uses space above the icon with up to 4dp upward bias and reduces size for nearby labels or neighbouring actions. Native icon and label positions are no longer translated for these controls; custom added buttons keep the prior conservative cell style. No video sampling, new frame callback, continuous animation or new APK resources. This is a new rendering path and requires real-device validation.
