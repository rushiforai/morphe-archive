# Third-Party Notices & Attributions — Spotify X0R Suite

Spotify X0R is part of **KazeXor Patches**, licensed under the **GNU General Public License v3.0 (GPL-3.0)**.
In compliance with Morphe NOTICE section 7c, **Spotify X0R** is an independent derivative patch suite *compatible with Morphe* and does not use "Morphe" as its product brand name.

## GPL-3.0 Community Attributions

Portions of `patches/src/main/kotlin/app/zaxor/patches/spotify/` and `extensions/spotify/` are derived from or inspired by the following open-source GPL-3.0 projects:

1. **`spicetify/morphe-patches`** (GPL-3.0) — Cosmos/Esperanto/Wire `PlayerBridge` architecture, `ShufflePlus`, `TrashBin`, `KeepRepeatOne`, `RandomSong`, `HidePodcasts`, `GenerateUrlResponse`/`ShareResult` & `ShareLinkFingerprint` URL sanitization, and XML/Compose theme patching concepts.
2. **`pablobaro/pablobaro-morphe-patches`** (GPL-3.0) — `DarkPlayer` (`OverlayHidingGradientBackgroundView` & mini-player tint), `CustomThemePatch`, `ChangePackageNamePatch` (`@string/` and non-prefixed ContentProvider authority rewriting), `FixThirdPartyLaunchersWidgetsPatch` (`BIND_APPWIDGET` research), and `SanitizeSharingLinksPatch` (`ClipData.newPlainText` + Share Sheet formatter).
3. **`sircoderin/morphe-patches`** (GPL-3.0) — `RestoreHomeScrollPatch` (`HomeScrollRestore` & `HomeListBridge`) and `HomePullToRefreshPatch`.
4. **`sujaan13/spotify-scroll-lock-patches`** (GPL-3.0) — `NowPlayingScrollLockPatch` (`PeekScrollView` vertical scroll lock + draggable padlock overlay).
5. **`farbener/shuffle-plus-spotify`** (GPL-3.0) — `RecentlyPlayed` cooldown weighting and `CommandShuffle` (`SetShufflingContext` car/external control routing).
6. **`DesmondNdunda/Nightwave`** (GPL-3.0) — `AutoSkipExplicit` and `AutoSkipVideo` Esperanto playback listeners.
7. **`dunecache/oyasumi-patches`** (GPL-3.0) — `DisableSmartShuffleDefaultPatch` RemoteConfig flag research (`smart_shuffle_as_default_for_liked_songs` / `playlist`).
8. **`johninnld/nl-morphe-patches`** (GPL-3.0) — `AndroidAutoSupportPatch` (`CarAppBinder.getHostValidator`, MediaBrowser admission/roots/root-provider) and non-ad Home video shelf concepts.
9. **`menipdf-svg/Spotify-patch`** (GPL-3.0) — `BlockImagesPatch` (`BitmapFactory`/`ImageDecoder`/`Drawable` and `MediaCodec` call-site redirection pattern, refactored into independent live-toggleable `AudioOnlyModePatch` and `BlockCoverImagesPatch`).
10. **`miercolesv/miercolesv-patches`** (GPL-3.0) — `android-zephyr` RemoteConfig playback-speed flag discovery (pure DEX hook only; precompiled native `.so` shims excluded).
11. **`MorpheApp/morphe-patches`** (GPL-3.0) — Universal `Disable Play Store auto-updates` manifest `Int.MAX_VALUE` + `PackageInfo` restoration pattern.

## Unlicensed Repositories Explicitly Excluded

- `GiulioFreitaS/aura-vinland-mobile` (`license: null`) — **zero code copied**.
- `M4TH1EU/veloce-patches` (`license: null`) — **zero code copied**.
