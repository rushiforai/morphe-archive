# Kyant0 / MEBIECO LiquidBottomTabs integration

Upstream: https://github.com/Kyant0/AndroidLiquidGlass
Pinned commit: `65ab177e90e5c1d8c62e70cf7755841982da65f6` (Backdrop 2.0.1).
License: Apache-2.0; full license: LICENSE in this directory.

The unmodified catalog reference is retained in
`extensions/tiktok/src/glass/kotlin/app/morphe/extension/tiktok/glass/upstream/`:
LiquidBottomTabs.kt, LiquidBottomTab.kt, DampedDragAnimation.kt,
InteractiveHighlight.kt, DragGestureInspector.kt. Only catalog package/import names
are relocated; component/effect/gesture/animation bodies are unchanged.
AndroidFrame.kt supplies the original Android coroutine frame operation.
Backdrop 2.0.1, Shapes 1.2.1 and Capsule 2.1.1 are bundled from their original AARs.
The active component is the user's customized MEBIECO version copied from
`/home/quan/MEBIECO/mobile/node_modules/expo-liquid-glass-native/android/src/main/java/expo/modules/liquidglassnative/`
into `extensions/tiktok/src/glass/kotlin/app/morphe/extension/tiktok/glass/mebieco/`.
Its five component/utility files retain their original effects/gestures, with adapter
parameters for blur strength and optional per-glyph active tint, plus package/import
relocation and attribution; `mebieco.sha256.json` records the source hashes before relocation.
NativeLiquidTabs.kt uses this component, including its touch overlay, lens punch-out,
ContinuousCapsule, 56dp bar, 48dp pill and 21dp lens. The adapter sets both blur passes to 2dp.
The adapter supplies opaque neutral ink outside the lens. The original tinted layer
supplies white ink on feed/dark pages and black ink on light native pages;
MEBIECO's orange default is not used. Foreground fade/pixel shift applies to the Compose
tab columns, while native copies stay transparent through host rebinds and fade resets.
The capsule, side margins, icons and labels keep MEBIECO's sizes. At the user's request,
the adapter keeps the requested 12dp bottom gap: its native frame is 76dp
(8dp top + 56dp capsule + 12dp bottom). The native picture/caption/seek boundary
shares that frame. Side margins remain 16dp, icons 20dp and labels 12sp.
Other icon slots use MEBIECO's 20dp size. The native multicolor create button has its
own 48x34dp slot, as requested, with transparent artwork margins trimmed once.
The adapter tints the normal four active glyphs/labels white or black individually,
with the same colors and original moving lens mask. The component's row-wide tint
remains enabled by default and is disabled only for this adapter. Create artwork
has a separately cached active bitmap: its neutral white plate/black plus invert,
while the cyan/pink rails stay unchanged. No bitmap transform runs during dragging.
Both icon rows retain their original weighted slots, lens and native release actions.
The capsule, pill, press scales and labels match the MEBIECO component; only the
adapter's bottom gap has been reduced as described above.

The component is an attached child of TikTok's original bottom-tabs component.
Native controls retain their bounds, click/touch listeners and navigation actions;
pointer events starting inside the capsule are claimed by a native Window.Callback
before TikTok's parent pagers and seek targets can intercept them. The mask/bar dispatchers
remain a fallback. The window latches one receiver until UP/CANCEL, including moves outside
the capsule and late host rebinds; window coordinates are converted to the original bar's
coordinates. Weak window/receiver registrations do not retain a destroyed Activity.
Burn-in touch notifications remain active for captured presses/releases.
Compose owns the complete DOWN/MOVE/UP/CANCEL stream; its original release callback invokes a native tab action
exactly once. Native accessibility actions remain available. Other video/seek gestures keep
the original native dispatcher. Icons/labels come from native views. Like MEBIECO's BottomTabsContentView, the adapter
supplies separate outline and activeContent icon sets: TikTok's own raw bitmap resources,
resolved by native tab identity rather than translated labels or slot positions. This
lets icons fill while dragging, before the native tab selection changes on release.
The native icon-data getter is a fallback when the optional labels hook is disabled.
The resource package is resolved from the native bar ID, so renaming the install package
for side-by-side TikTok copies does not prevent loading its icon resources.
Bitmap decode happens once per host; drag frames reuse the original GPU backdrop.
The original/customized component supplies its capsule, moving pill, springs, highlights,
shadows, chromatic refraction and drag behavior.

The local builder compiles the component with the Compose compiler, generates scoped
resource tags/strings, then R8 shrinks and repackages its Compose/Kotlin/AndroidX runtime
into a private namespace. It must not bind to TikTok's renamed Compose classes.
Resource strings are served by the embedded component's Context; no Activity overlay,
global theme/resource replacement or player surface/listener replacement is installed.
Use scripts/build-local-native-bottom-bar.py to rebuild both hooks and extension.

The native VideoSeekBarMaskView dispatchDraw/drawChild hooks share its ORIGINAL content
pass through NativeGlassScene. Native content is recorded once into a RenderNode and drawn
normally; only the tabs are excluded and drawn afterwards through the parent's drawChild.
The original Kyant layerBackdrop/effects reuse that GPU display list, rather than traversing
and drawing the native page a second time. No screenshot or TextureView.getBitmap is used.
A region-culled recorder remains a fallback for views without the main native scene hook.
Native light/dark background colors are inspected only on layout/tab changes.
The Compose child owns the full 76dp frame; native child/padding clipping is disabled only
on the tabs component so the pill's press growth and shadows have room.

Scrolling wakes Backdrop on the native animation frame. Dirty native content can wake it;
redrawing only the glass cannot create an invalidate feedback loop. Static non-Home pages
have no periodic capture loop. Texture frames intersecting the capsule can invalidate draw
at up to 30 Hz without recomposing tabs or recording the native view hierarchy again.
A visible SurfaceView keeps the original native dispatchDraw path: its compositor-position
RenderNode must never be replayed through a refracting layer. Detection is cached until
layout/tab changes. SurfaceView uses asynchronous PixelCopy of only
the strip beneath the bar, at most 192px wide and five times a second, only on Home.
Old bitmaps are reclaimed by Android rather than recycled underneath RenderThread.
The original MEBIECO effects retain lens 21dp and their spring/gesture behavior;
blurRadiusDp defaults to the reference 4dp and is set to 2dp by the TikTok adapter.

NativeVideoAmbient paints a cached native-cover palette only on the selected Home tab,
and only if the visible playing picture fills the status space and reaches the bar
or ends within 8dp above it. A distant
letterboxed video leaves the black gap untouched. Other tabs receive a transparent
native tabs frame with the floating capsule; no ambient background is drawn outside it.
Actual picture pixels are clipped out. Palette sampling occurs once from the already
softened native cover; there is no recurring video screenshot for gradient colors.
Cache entries carry the post ID independently of the adaptor's lifecycle. Native
unBind no longer deletes a preloaded/current cell's cover; binding a different post
clears it before accepting the next cover. Rebinding the same post reuses its blur.
Loader callbacks publish cache/view changes on UI and revalidate after that queue
boundary. Selection also observes cover-generation changes on the same cell; late
callbacks for a previous post cannot overwrite its successor.
An otherwise valid cover arriving after unBind may populate that same post's cache,
but cannot paint the detached adaptor's views. A full-height LIVE preview has no
adaption-cover callback: it first reuses the full-size poster drawable already loaded
inside that same LIVE cell (even once hidden), excluding avatars/small artwork. This
is rendered once into 64x64 pixels. If no poster is available, it uses one asynchronous
64x8 lower-edge SurfaceView copy per selection, with at most three attempts if buffers
are not ready. Copy coordinates use the SurfaceHolder buffer rather than cropped View size.
Its ticket is invalidated by a source/post change. This is never a window screenshot
or a repeating full-frame video readback. Letterboxed sources do not request it.
Fully filled portrait posts also request this native cover once; the cover no longer
depends on needing a letterbox background. Only the tabs use it, without replacing
the filled player's background. The native tabs draw its cached blurred lower strip
rather than a flat palette when available. Exclusion uses clipped visible player bounds,
not an oversized raw player rectangle that could hide an empty native footer.
Native cover blur uses separable sliding windows rather than 49 neighbors per output pixel.
The attached Compose host paints this same ambient strip across its entire native tab
frame before drawing the capsule. It reads the same backdrop version as the glass,
so the exposed side/top/bottom gaps update together with the refracted background.
The strip is not painted before the native parent's dispatchDraw, which can cover it
while leaving the separate glass backdrop colored. It stays inside the original tabs;
there is no Activity overlay or change to picture/caption/seek geometry.
Pager handoffs retain the last displayed 96x24 ambient strip while the next
full-height video's cover is pending, then crossfade cached strips over 180ms.
The 300ms deadline confirms only a stationary letterbox/removed player; moving
pager bounds restart it. It never turns a pending full-height cover black.
Retained strips contain the complete background; only a ready player's visible
pixels are excluded at final draw. An incoming player rectangle cannot erase the
held strip before its picture/background is actually ready.
Source readiness and callback tickets still belong only to the current video;
the retained pixels are a temporary presentation buffer, never a cached cover for
another post. A settled letterbox fades back to its native black footer. Cover
revisions wake both Compose layers, and active transitions use vsync rather than
the idle 100ms source-probe timer. Animation frames allocate no bitmaps or blur work.
The native mask omits its direct seek-bar child from the content/backdrop pass and
draws that same child once after the glass tabs, also on SurfaceView feeds. This
keeps the track and thumb above the ambient strip without moving their centre,
changing the touch target, or creating a duplicate/overlay seek bar.
The native main-pager strip is collapsed during measure so native page content/background
can continue behind the floating bar. Caption/rail/seek reserve the native host frame.
The feed picture's fill viewport ends at that same seek/bar boundary, calculated from
stable parent dimensions and measured bar height. Counting the entire parent including
the glass frame made 16:9 exceed the 16% cap on the 1320x2868 Honor, producing a 260px
top gap until a gesture changed layout. Hidden tabs during pinch retain the held boundary.
Smart crop still limits source loss to 16%; native cover fill is rechecked when the viewport changes.
An independent, immediate `Live video behind Liquid Glass` toggle defaults off.
When enabled, `NativeGlassVideoBackdrop` mirrors the current video's visible lower
edge into the native tabs, blending from sharp to GPU-blurred pixels towards the
bottom, before the glass samples that same backdrop. It never scales the main
player or moves caption/widget/seek geometry. TextureView reuses its GPU texture
without a bitmap/readback; SurfaceView copies at most one 192px-wide edge strip
in flight at 20Hz and uses GPU blur. Buffer coordinates account for the cropped
View versus underlying Surface size. A source generation and dimensions guard
discard stale callbacks. The cover remains the fallback until a live edge is
ready; disabling the toggle or disposing the host releases the live display lists
and stops capture. Non-Home tabs do not capture live video.
Playback behavior and final visual fidelity still require an installed device check.

Non-Home tabs also collapse the native page footer slots wr4/ch4 during measure. These
opaque 160px slots otherwise cover the lower half of the capsule and the space below it
even with a transparent tabs background. Home restores those slots and keeps its native
black area and edge-conditioned ambient gradient. Slot height/alpha is owned/restorable;
no Activity background, system-bar geometry or content scale is changed.

Friends' recommendation PowerList (hj6) also carries a separate 58dp bottom margin
(190px on the inspected emulator). Non-Home mode clears that margin so the list itself
continues behind the bar; it preserves native top margin and scroll padding. Owned footer
slots and margins are rechecked after late native layout writes, without depending only on
isLayoutRequested. An empty transient tab selection keeps the last confirmed mode; explicit
Home selection restores its original slots/margin and retains its black area/gradient.
