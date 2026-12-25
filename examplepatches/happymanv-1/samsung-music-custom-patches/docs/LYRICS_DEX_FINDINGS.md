# Samsung Music 16.2.46.0 — Lyrics V3 and album-art tap findings

These findings are version-specific and were inspected against the supplied Samsung Music 16.2.46.0 APK. Do not assume that obfuscated names remain stable in another release.

## Full Player and Lyrics V3

- Full Player controller: `Lcom/samsung/android/app/music/player/fullplayer/k;`
- Its field `s` holds the Lyrics V3 controller: `Lcom/samsung/android/app/music/lyrics/v3/e;`
- Its field `I` holds the album-view controller: `Lcom/samsung/android/app/music/player/v3/fullplayer/albumview/k;`
- The Lyrics V3 controller's field `g` refers to its `LyricsView`; field `p` holds the position helper.
- Static `LyricsController.e(controller, true)` is not an exclusive user-click entry point. The controller's own loaded-lyrics callback `c(long, LyricModel, Object)` also invokes it during Samsung's internal lyrics setup. A hook that returns early from this method can prevent Samsung's normal initialization and must not be used as an album-art click filter.

## Actual album artwork click route

- Album-view controller `albumview.k` has field `s`, typed as `albumview.E`.
- Its RecyclerView item-click path (the adapter callback) forwards the selected item to `albumview.k.s.onClick(ViewPager2)`. The artwork's action is therefore mediated by this callback, not by an arbitrary ImageView's XML `OnClickListener`.
- Full Player factory `FullPlayer.k.u(FullPlayer)` creates the callback object `com.google.android.gms.internal.ads.G9` and assigns it to `albumview.k.s`.
- The G9 instance contains:
  - `a`: action discriminator (the relevant artwork callback uses value 21);
  - `b`: the Lyrics V3 controller;
  - `c`: the Full Player controller.
- For action 21, G9 switches the player state to `albumView`. It does not directly open the full Lyrics V3 view. This explains the empty/blank AlbumView page observed when the artwork tap was allowed to reach this callback.
- `albumview.D.a` is Samsung's own singleton implementation of `albumview.E`; its `onClick(View)` body is effectively a no-op. Replacing only the matching G9(action=21) callback with this native no-op is a targeted way to suppress the artwork tap without disabling RecyclerView swipes or unrelated gestures.

## Required hook timing

The callback is installed by `FullPlayer.k.u(FullPlayer)`, which is called during Full Player initialization after some UI setup can already have run. Replacing `albumview.k.s` from the generic overlay attach callback is too early: Samsung can overwrite the replacement when `u()` executes.

The current candidate patch therefore injects a call immediately before the factory's `return-object`, passing the existing `p0` Full Player reference to `InlineLyricsExtension.onAlbumViewCallbackInstalled(Object)`. In DEX `invoke` register order, the G9 constructor receives `(LyricsController, 21, FullPlayer)`. The Java method verifies the callback class, action value, Lyrics controller identity, and Full Player identity before replacing the field with Samsung's `D.a` singleton. It does not blindly replace an unrelated callback.

## Lifecycle and native Lyrics visibility

- If a future patch needs to hook `LyricsController.e(controller, boolean)`, it must observe the call without blocking or returning early from Samsung's method body. Dev26 does not inject a native-visibility hook.
- Dev26 opens a separate extension-owned Dialog that renders rows from the already-loaded lyrics model. This Dialog does **not** contain or reparent Samsung's native LyricsView.
- Never move Samsung's LyricsView to a new parent, change its LayoutParams, replace its click listeners, or wrap the native view itself in a Dialog.
- The inline card and independent Dialog belong to the Full Player lifecycle. Dismiss the Dialog and remove the card when the player genuinely exits; do not let dismissal callbacks reattach the card during teardown.
- Use view attach/detach and layout callbacks to manage card visibility and placement. Always unregister listeners and pending callbacks during cleanup; do not make cleanup conditional on `isAttachedToWindow()` while handling a detach callback.
- Position the custom card relative to the actual seek-bar anchor after layout, rather than relying on a fixed screen-specific bottom margin.
- Never cast Samsung's ConstraintLayout LayoutParams to FrameLayout.LayoutParams. The card's own LayoutParams may be cast only after confirming that the card is a child of the extension-owned FrameLayout.

## Native lyrics row-click target

- The native LyricsView exposes its RecyclerView through `getRecyclerView()`; its adapter is Samsung's `com.samsung.android.app.music.lyrics.v3.view.d`.
- Its row holder is `com.samsung.android.app.music.lyrics.v3.view.c`. The holder's field `v` is the row's `TextView`.
- The native row binder `com.samsung.android.app.music.lyrics.v3.view.binder.d.b(...)` assigns the row tag and `View.OnClickListener` to that TextView. Therefore, a programmatic fallback must call `holder.v.performClick()`; calling only `holder.itemView.performClick()` can miss Samsung's actual click listener.
- The extension now tries the exact native TextView first and retains `itemView` only as a compatibility fallback. It does not replace the listener or alter Samsung's adapter, lyric model, timing, highlighting, or scrolling logic.

## Smali injection safety

The factory `u(FullPlayer)` is static and has a single reference parameter, so `p0` is the existing Full Player object. The proposed tail injection is a no-result static call immediately before `return-object`; it does not overwrite `p0` or introduce a result register.

Still verify the patched DEX after the Morphe build. Check the method's register state and try/catch control-flow merges with baksmali register information. A successful Kotlin/Java compile alone does not prove ART verification or correct runtime behavior.

## Device acceptance tests

1. Open Now Playing: the inline card appears in its intended position and does not cover the seek bar or playback controls.
2. Open Library/Tracks: no Full Player card or panel remains visible.
3. Tap album artwork: no blank AlbumView page or unintended Lyrics navigation appears.
4. Tap the inline card: the independent lyrics Dialog opens with the current track's loaded lyrics.
5. During playback and after seeking: the active line updates from the actual player position and follows the song.
6. Tap several lyric rows: playback seeks to the selected line; verify both early and late rows.
7. Close with the panel's Back control and Android Back: the Dialog closes and the inline card returns once.
8. Change tracks while using the panel: old lyrics are cleared and the new model is displayed.
9. Repeat with timed and untimed lyrics; untimed lyrics must not show a fabricated active-line highlight.
10. Close the Full Player while the panel is open: the panel and tickers are cleaned up without reopening the overlay.
11. Verify no crash, black screen, flicker, duplicate panel, touch interception, or overlap with artwork, title, artist, seek bar, and controls.

The user has confirmed the core Dev26 lyrics experience on the target device. This checklist remains the regression gate for future changes.
