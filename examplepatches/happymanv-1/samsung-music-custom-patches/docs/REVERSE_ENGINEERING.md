# Samsung Music 16.2.46.0 — Reverse-engineering notes

## Exact APK verification

The supplied APK was analyzed locally. The following metadata is confirmed from the APK manifest and DEX headers:

| Field | Verified value |
|---|---|
| Package | `com.sec.android.app.music` |
| Version name | `16.2.46.0` |
| Version code | `1624600200` |
| Minimum SDK | `28` |
| Target SDK | `36` |
| Compile SDK | `36` |
| Application class | `com.samsung.android.app.music.MusicApplication` |
| DEX files | `classes.dex`, `classes2.dex` |
| APK size | `35,571,001` bytes |
| SHA-256 | `9d1e35cf0311f6713acd213df0253ac998a00db84404e047de5cb0d734f06235` |

The APK itself is not stored in this repository. Only metadata and analysis notes are tracked.

## Confirmed player components

The following class and method descriptors were read from the target DEX files. Some class and method names are obfuscated; treat these as fingerprints for this exact APK target, not stable API names.

### Mini Player

- Controller class: `Lcom/samsung/android/app/music/player/miniplayer/e;`
- View/scene setup method: `d(Landroid/view/ViewGroup;Lcom/samsung/context/sdk/samsunganalytics/internal/c;)V`
- The method contains the diagnostic strings `createUi[Mini]`, `MiniPlayer`, and `attachScene`.
- Related methods include `j(ViewGroup)` (scene detachment), `o(): View` (view access), and state helpers. The Mini Player album controller is stored in field `m`; the inflated Mini Player container is read from field `k`, and the host context is available from field `j`.

### Mini Player Liquid Glass lifecycle boundary

- The opt-in patch styles only the native Mini Player container held in controller field `k`; artwork sampling reads the current child of the Samsung `MiniPlayerAlbumSwitcher` held by field `m`.
- The glass drawable records the container's parent as its backdrop source and excludes the container itself. The same drawable is reused while the container and parent remain the same; artwork changes update only its tint.
- The extension captures the original background, outline provider, `clipToOutline` value, and elevation once per view instance. The verified Mini Player `j(ViewGroup)` scene-detach boundary restores those values before Samsung removes the scene.
- No child view, button listener, playback callback, touch target, accessibility action, or Mini Player layout parameter is changed by this patch.
- Delayed artwork refreshes are generation-guarded and invalidated when the scene detaches. Mini Player tint state is kept separate from the Full Player lyrics-card tint.

### Now Playing / Full Player

- Controller class: `Lcom/samsung/android/app/music/player/fullplayer/k;`
- View/scene setup method: `d(Landroid/view/ViewGroup;Lcom/samsung/context/sdk/samsunganalytics/internal/c;)V`
- The method contains `onViewCreated`, `createUi[Full]`, `FullPlayer`, `key_view_type`, and `attachScene`.
- Playback-state callback: `f(Lcom/samsung/android/app/musiclibrary/core/service/v3/aidl/model/f;)V`; its body references `lyricsController`.
- Metadata callback: `m(Lcom/samsung/android/app/musiclibrary/core/service/v3/aidl/model/d;)V`; its body also references `lyricsController`.
- A static accessor `u(Lcom/samsung/android/app/music/player/fullplayer/k;)Lcom/samsung/android/app/music/lyrics/v3/e;` returns the V3 lyrics controller.

These findings identify likely lifecycle and callback locations. They do **not** by themselves prove that a Morphe fingerprint or injected hook has been built or tested.

## Existing synchronized-lyrics pipeline

The APK contains an existing synced-lyrics implementation:

- View class: `Lcom/samsung/android/app/music/lyrics/v3/view/LyricsView;`
- Data setter: `setLyrics(Lcom/samsung/android/app/musiclibrary/core/meta/lyric/data/c;)V`
- Sync toggle: `setSyncedLyricEnabled(Z)V`
- The view exposes its RecyclerView through `getRecyclerView()`.
- Lyrics controller: `Lcom/samsung/android/app/music/lyrics/v3/e;`
- Its load-finished callback is `c(J,Lcom/samsung/android/app/musiclibrary/core/meta/lyric/data/c;,Ljava/lang/Object;)V`. The method checks for the `SyncedLyrics` model and forwards lyric data to `LyricsView.setLyrics(...)`.
- The controller has playback-state/metadata callbacks and a position update method `f(J)V`; its implementation references Choreographer and Handler scheduling.
- Timing lookup class: `Lcom/samsung/android/app/music/lyrics/v3/g;`, whose `c(I):J` method reads the current player position and queries the lyric model.
- The line model exposes a timestamp method `j():J`; the synced collection has a time-based lookup `u0(J):I`.

This is the preferred source for inline lyrics. The intended implementation is to reuse the current synced-lyrics model and playback-position updates, rather than request or parse a second lyrics source.

## Resource observations

The Full Player resource hierarchy and view IDs below were read from the binary XML layouts in the exact target APK. They are used only for view lookup and reversible runtime styling; no layout resource is replaced.

### Full Player layout map

- `res/_Q.xml` is the primary `full_player` layout. It includes `full_player_album`, `full_player_title`, `full_player_artist`, and `full_player_controller`.
- `res/xk.xml` includes the album-view layout. `res/PS1.xml` contains the album `ViewPager2` at view ID `0x7f0b02b3`; the transition image is `album_transition_view` at `0x7f0b007e`.
- The title include is `title` (`0x7f0b062d`); the artist include is `artist` (`0x7f0b00ad`).
- The `full_player_controller` resource (`0x7f0e01e0`) resolves to `res/Or2.xml` (a merge layout). It contains the list / queue action (`list_button`, `0x7f0b032a`), favourite (`favorite_button`, `0x7f0b0270`), add-to-playlist (`add_to_playlist_button`, `0x7f0b006a`), seek bar (`0x7f0b04f2`), shuffle (`0x7f0b055b`), previous (`0x7f0b0470`), play/pause (`0x7f0b045e`), next (`0x7f0b0409`), and repeat (`0x7f0b04b0`) controls. `res/FV1.xml` is not the resource referenced by `full_player_controller`.
- `res/351.xml` is the native `AppCompatSeekBar`; `res/pB.xml` and `res/C3.xml` are the native title and artist `FixedWidthTextView` layouts. The previous / next controls use Samsung's `MusicImageButton`; play/pause uses `MusicAnimationButton`.

The Dev28 patch looks up only these existing views. It does not replace Samsung's layouts, move controls, install click listeners, or modify playback / seek callbacks. Resource names and obfuscated details are specific to version `16.2.46.0`.

### Native transport-row geometry

- The five transport views are siblings in the same native `ConstraintLayout` chain. The original XML gives them match-constraint widths and an 84dp control-row height; the shuffle control is the chain head and uses the `spread_inside` chain style.
- The current inline lyrics card is extension-owned and lives in a separate transparent overlay. The original implementation aligned it to the seek bar, which placed the capsule over the list / favourite / add-to-playlist action row. The follow-up correction anchors it to those three native action views and centres it in the gap between the artist label and that row; it never becomes a child of Samsung's controller layout.
- Therefore, the safe control area is below the seek bar. The Dev28.1 candidate checks the measured top of every visible transport control and requires it to remain at least 8dp below the seek bar's lower edge before applying dimensions or margins.
- When the native `ConstraintLayout.LayoutParams` are present and the measured row is wide enough, the candidate uses 48dp shuffle/repeat buttons, 52dp previous/next buttons, and a 56dp play button, with 3dp side margins. It switches the existing chain to `spread`; it does not reparent controls or replace native listeners. Previous / next retain their native background; only play receives a restrained tinted glass surface.
- The five control IDs and parent layout are verified in the supplied APK. Device acceptance is still required to confirm runtime positions and touch behaviour across screen sizes.

## Implementation plan

1. Add version-gated Morphe fingerprints for the verified player/lyrics methods and validate those fingerprints with the patcher.
2. Build the first minimal reversible patch against the Full Player lifecycle.
3. Reuse the app's synced-lyrics model to display the active line in Now Playing; preserve the existing lyrics page.
4. Apply the Liquid Glass treatment incrementally to the Mini Player, Now Playing, Library, and dialogs.
5. Verify the generated patch bundle in CI and test on the exact Samsung Music version before marking any patch compatible.

## Important limits

- The runtime hooks and patch fingerprints have passed the repository's CI build for the Dev26 baseline.
- The APK was inspected with a local DEX table/instruction-reference parser; a full JADX source reconstruction has not been performed.
- The user has confirmed the Dev26 independent lyrics screen and active-line behaviour on the target Galaxy device. Broader lifecycle and visual regression coverage remains an ongoing requirement.
- Do not infer method behavior solely from obfuscated names.
- Do not add speculative method fingerprints, resource IDs, or extension calls.
- Keep the APK, extracted proprietary resources, signing keys, and personal data out of Git.


## Additional bytecode tracing

A field-table pass confirms that the Full Player controller owns a field of type `Lcom/samsung/android/app/music/lyrics/v3/e;` (the Lyrics V3 controller). The Lyrics V3 controller in turn owns a `LyricsView` and a synced-lyrics position helper.

The active-line lookup method was also traced at instruction level:

- Owner: `Lcom/samsung/android/app/music/lyrics/v3/g;`
- Method: `c(I):J`
- The method reads the active player source's `position():I`.
- It passes that position to `data/h.u0(J):I`, then retrieves the selected line through `data/c.t0(I)`.
- The returned line is checked and its timestamp is read through `data/b.j():J`.

This identifies the result of `data/h.u0(J)` as the active line index inside the current update method. The repository now has a first set of Morphe fingerprint declarations under `patches/src/main/kotlin/app/template/patches/samsungmusic/Fingerprints.kt` for the Full Player setup, Mini Player setup, lyrics-loaded callback, and active-line lookup.

These declarations are source groundwork only. They have not yet been executed against Morphe Patcher or checked by CI, and no UI injection is wired to them yet.

## Dev26 inline-lyrics implementation

The current opt-in implementation is maintained in:

- Patch: `patches/src/main/kotlin/app/template/patches/samsungmusic/InlineLyricsPatch.kt`
- Extension: `extensions/extension/src/main/java/app/template/extension/InlineLyricsExtension.java`

The implementation uses the Samsung Music 16.2.46.0 lyrics model and player-position chain. It does not request or parse a second lyrics source.

### Inline card and independent lyrics panel

- The Full Player hosts a small extension-owned inline card.
- Tapping the card opens an independent full-screen Android `Dialog` populated from the already-loaded lyric model.
- The extension's panel refreshes the active line from the actual player position and the model's `u0(position)` lookup; its UI ticker runs at 100 ms while the panel is open.
- Rows are obtained using `t0(index)`. The original Samsung `LyricsView` is not moved, wrapped, or assigned new LayoutParams.
- The row tap first attempts a player-source seek; a native RecyclerView row-click route is retained as a fallback.
- Closing the panel restores the previous visibility of the native LyricsView and resumes the inline card when the Full Player is still active.
- Untimed lyrics do not receive a fabricated active-line highlight.

### Device status and remaining validation

- The initial lifecycle-hook register-reuse VerifyError was reproduced on the target device and corrected by capturing lifecycle arguments before Samsung reuses the parameter register.
- The user has confirmed that the Dev26 separate lyrics screen and active-line behaviour now work on the target Galaxy device.
- The CI build for Dev26 completed successfully.
- Continue testing row-seek behaviour, timed and untimed tracks, rapid track changes, repeated open/close, Full Player teardown, rotation/resizing, and long-duration playback.
- The Mini Player glass patch remains opt-in and needs its own device-acceptance pass.
- Full Player and Library redesigns are not yet implemented.

Do not infer runtime correctness for a new feature from compilation alone. Keep each future runtime change isolated and reversible.
 
## Crash fix — lifecycle register reuse

A device-side VerifyError on Android 17 identified a concrete issue in the first inline-lyrics hook layout:

- In Full Player teardown method `k.j(ViewGroup)`, the incoming `p1` parameter aliases register `v6`.
- Samsung Music reuses `v6` for a Boolean result early in the original method.
- Injecting `detach(p1)` immediately before the final `return-void` therefore passed a Boolean where the extension requires a `ViewGroup`, causing class verification to fail at app startup.

The patch now captures lifecycle arguments at method entry, before the app reuses parameter registers:

- Full Player setup calls `attachAfter(p1)`; the extension posts overlay creation so it runs after the original setup method finishes adding its views.
- Full Player teardown calls `detach(p1)` at method entry, while `p1` still contains the original container.
- Lyrics-loaded callback stores `p3` at method entry, before that parameter register can be reused by the callback body.
- Metadata callback already captured `p1` at method entry.

This change addresses the observed VerifyError. It still requires a fresh build and on-device testing; it does not prove that the separate Universal Morphe Clone App issue has the same cause.


## Experimental Mini Player glass patch

A separate opt-in patch, `Mini Player Liquid Glass`, has been added using the verified Mini Player setup fingerprint:

- Controller: `Lcom/samsung/android/app/music/player/miniplayer/e;`
- Scene setup: `d(ViewGroup, analyticsObject):void`
- The controller's field `j` is the outer scene `ViewGroup`; field `k` is the inflated Mini Player view returned by the layout-inflation path.
- The patch passes the controller instance at method entry. The extension reflects field `k` and styles that view rather than applying a background to the outer host.
- The translucent glass colour is sampled from the largest visible artwork `ImageView` in the Mini Player view; the same treatment is reused for the inline-lyrics card.
- Patch is opt-in (`default = false`). It still requires a dedicated device-acceptance pass for touch feedback, clipping, rounded shape, and lifecycle before being marked stable.

## My Music Library hierarchy — Samsung Music 16.2.46.0

The Library's tab host and representative list/grid layouts were decoded from the supplied APK.

### My Music tab host

- Host layout: `res/kD1.xml` (`fragment_my_music_tab`, resource `0x7f0e01bc`).
- Root: `my_music_tab_container`.
- Native page host: `MusicViewPager`, ID `0x7f0b067a`.
- Native tabs: `ScrollableTabLayout`, ID `0x7f0b05dc`.
- Tab child layout: `res/d9.xml` (`tab_view`); its text label is `tab_text`, ID `0x7f0b05dd`.
- Verified setup method: `Lcom/samsung/android/app/music/main/E;->x0(View, Bundle, boolean):void`. Its DEX references `viewPager`, `tabLayout`, and the `ScrollableTabAdapter` check.

### Native list and grid rows

- `res/af.xml` is `basics_list_item` (`0x7f0e004d`). It is a reusable OneUi row with `item_view`, `thumbnail`, `thumbnail_stroke`, `text1`, `text2`, `text3`, optional tags, and the native more action.
- `res/vD.xml` is `basics_grid_item` (`0x7f0e0048`). It uses the same `item_view` / `thumbnail` identifiers and native checkbox / selection children.
- `res/Pb1.xml` is `list_item_artist` (`0x7f0e0438`), with the native thumbnail, text hierarchy, divider, checkbox, and selection-aware row root.
- `res/rm.xml` is `list_item_album_detail` (`0x7f0e0437`), used for track rows inside an album detail view; do not confuse it with the top-level Albums page.
- The common row IDs used by the Library first pass are `item_view` (`0x7f0b0310`) and `thumbnail` (`0x7f0b060f`).

### Folders and album detail

- `res/of.xml` is `folder_list_container` (`0x7f0e01b8`), with a breadcrumb row and a native `OneUiFrameLayout` list container.
- `res/EV1.xml` is `folder_path_item` (`0x7f0e01b9`), with `folder_name` and `breadcrumb_arrow`.
- `res/Ii.xml` is `album_detail_recycler_view_list` (`0x7f0e0016`), a detail screen with a native list container; it is not the top-level Albums tab layout.

### Runtime safeguards for Library styling

- `OneUiRecyclerView` extends AndroidX RecyclerView and owns Samsung's native multi-selection / choice-mode behaviour.
- `ScrollableTabLayout` owns tab selection, scrolling, and native selected/unselected colours. The Dev30 candidate changes only the active label's typeface.
- Item spacing is added through RecyclerView `ItemDecoration` offsets, outside the row's own bounds. No row LayoutParams, item backgrounds, foreground ripples, checkbox state, adapters, click listeners, or more-menu actions are replaced.
- Artwork clipping is applied only to the existing `thumbnail` ImageView and is restored when its row detaches or the My Music page leaves the screen.
- Samsung's SESL popup menu layouts are global/shared resources. The first Dev30 pass does not replace them; popup styling is deferred until the exact Library menu host is verified, to avoid changing dialogs or menus elsewhere in Samsung Music.


## Aurora Glass integration notes — Samsung Music 16.2.46.0

The integrated visual candidate continues to use the verified My Music host and player IDs above.

- My Music toolbar: `Toolbar` ID `0x7f0b0648`.
- Search action: `menu_launch_search` ID `0x7f0b039b`.
- Settings / overflow action: `menu_launch_setting` ID `0x7f0b039c`.
- The tab viewport remains Samsung's `ScrollableTabLayout` at `0x7f0b05dc`. The candidate only changes its padding/fading-edge presentation and selected-tab appearance; it does not replace the tab adapter or selected-state logic.
- Search and Settings floating surfaces are applied to these exact action IDs where present. The original background, foreground, elevation and outline are captured and restored.
- The Aurora drawable samples the displayed album artwork without changing its bounds, then restores the original drawable bounds. Its default draw is static; only the persisted Settings option schedules slow invalidation.
- The Library background and list-surface overlays are restored when My Music detaches. The extension does not link `androidx.recyclerview.widget.RecyclerView.ItemDecoration` or mutate native Library row LayoutParams.
- The Full Player seek thumb and album ImageView scale type are captured and restored. Native listeners and the lyrics time / seek model are not modified by the Aurora visual hooks.


## Dev36 visual correction notes

- The My Music toolbar Search and Settings actions are now styled as one shared inset capsule on their lowest common container. Their individual backgrounds, foregrounds, touch bounds and click listeners are not changed.
- Full-page fragment roots hosted by the My Music ViewPager are detected by their measured bounds. Only opaque full-page background surfaces receive a translucent veil; their original backgrounds are restored during My Music teardown.
- The Aurora backdrop now draws a tiny centre-cropped album-art bitmap after three 3x3 box-blur passes. The original live Drawable bounds are never changed. Dimming is based on the blurred bitmap's average luminance.
- Full Player no longer overrides the native album-art ImageView ScaleType. Transport styling is applied to the lowest common container of the five native buttons as a measured inset capsule; button sizes, LayoutParams, backgrounds, listeners and accessibility actions remain native.
