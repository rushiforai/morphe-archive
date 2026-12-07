# Video autoplay & data saver

**Patch name:** `Video autoplay & data saver` · **Default:** `ON` · **In-App Settings:** `Restart` (under **CAMERA & MEDIA**)

Unmutes full-screen video moments by default across History, Catch Up, Pager, and Rewind with a top-right frosted speaker toggle (auto-hidden on silent videos with no audio track, plus an optional **Start videos muted** setting), fixes History video audio bleeding onto adjacent image moments or Camera/Chat, controls when video moments download and play automatically (**Always**, **Wi-Fi / unmetered only**, or **Tap to play**), blocks background `.mp4` cellular prefetching until you tap a video, adds 1-tap play/pause toggling on full-screen cards, and displays a frosted bottom-right play indicator badge whenever a video is paused.

## How it works

1. **`HistoryCell` video focus & audio-bleed fix (`fn#51707`):**
   - Stock `HistoryCell` keeps up to 5 adjacent `<VideoMoment>` cells mounted (`|currentMomentIndex - index| <= 2`) and passes `shouldVideoPlay = (index === 0 && currentScreen !== 'capture') || (currentScreen === 'history')` without checking `index === currentMomentIndex`, causing audio from a previous video to keep playing when swiping onto an adjacent image moment (or when switching back to Camera/Chat on moment `#0`).
   - Rewrites that `shouldVideoPlay` check in place to `index === currentMomentIndex && currentScreen === 'history'` (keeping adjacent video pre-buffering intact so swipes stay flash-free) so ExoPlayer pauses and mutes immediately the moment you swipe to an image or leave History.
2. **Centralized `VideoMoment` unmute, silent-video detection, playback & prefetch gating (`fn#33298`, `onLoad` `fn#33308`, `_cacheVideoAsync` `fn#33304`, and `useCatchUpPrefetch` `fn#50729`):**
   - All 5 video surfaces in Locket (`HistoryCell`, `PagerPage`, `CatchUpMomentCard`, `MomentThumbnail` grid, and `ReplyMomentMessage`) render through `VideoMoment` (`fn#33298`).
   - Tracks per-card `playOverride` (`null` = follow autoplay policy, `true` = user tapped play, `false` = user tapped pause; resets to `null` on scroll-away), `mutedState` (initialized unconditionally via `React.useState` to `true` for chat replies `ReplyMomentMessage` so multiple in-thread clips never overlap, or to `Boolean(RNFBConfigModule["VOLUME_MUTED"])` — `false` / unmuted by default — for full-screen cards), and URL-keyed `audioVideoUrl` (updated in `<Video onLoad>` `fn#33308` by reading `react-native-video`'s native `e.audioTracks` array, with `videoUrl` appended to `onLoad`'s `useCallback` deps so recycled FlatList cells never hold stale URLs).
   - Computes `canDownload = Boolean(isLocalMoment || autoAllowed || playOverride === true)` and gates **both** playback (`effectiveShouldPlay` + declarative `<Video paused={!effectiveShouldPlay}>` + `videoProps["muted"] = (resolvedSize < 200 || NaN) || !effectiveShouldPlay || mutedState`) **and** `.mp4` network caching inside `_cacheVideoAsync` (`fn#33304`) plus Catch Up stack video prefetching (`useCatchUpPrefetch` `fn#50729`, while keeping `FastImage.preload` thumbnails intact). On cellular under `Wi-Fi / unmetered only` or in `Tap to play (Off)`, zero `.mp4` bytes are downloaded until you tap the card. 3-column History grid thumbnails (`size < 200 dp`) always stay silent.
3. **Unmuted Rewind playback (`RewindVideoCard` `fn#49638`):**
   - Stock `RewindVideoCard` hardcodes `muted: true` on `<Video>`. When **Video autoplay & data saver** is active, a relocated trampoline overwrites `props["muted"]` to `paused || Boolean(RNFBConfigModule["VOLUME_MUTED"])` so Rewind videos also play with sound (while respecting **Start videos muted** and paused state).
4. **Live metered network tracking (`LocketNetworkMonitor` + `CommandChannel` `"cellular"`):**
   - Publishes initial metered/cellular state on `RNFBConfigModule["cellular"]` at startup and registers a lightweight `ConnectivityManager.NetworkCallback` on `LocketLifecycle.onActivityResumed` that pushes live Wi-Fi ↔ cellular changes to `globalThis.cellular`.
5. **Fabric-safe touch-catcher, independent `<TouchableOpacity>` speaker mute toggle & bottom-right paused badge (`fn#33297`, `fn#33312` & `fn#33307`):**
   - Places a transparent full-card touch-catcher `<View collapsable={false} style={{ position: "absolute", top: 0, left: 0, right: 0, bottom: 0 }} onTouchStart={fn#33297} onTouchEnd={fn#33312} />` directly above `<Video>` (child `[2]`) so React Native Fabric's `TouchTargetHelper` stops on a real `RCTView` and never descends into Media3 `PlayerView`'s inflated `R.id.exo_content_frame` (`0x7f0a00f6`). Short taps (`< 20 dp` drag, `< 400 ms` duration) on full-size cards (`resolvedSize >= 200 dp`) cleanly toggle play ↔ pause without stealing vertical `PagerView` swipes (leaving 3-column History grid thumbnails untouched).
   - Promotes the top-right frosted circular `36×36 dp` speaker badge (`right: 16, top: 16`) to an interactive sibling `<TouchableOpacity>` (child `[4]`, `activeOpacity={0.7}`, `hitSlop={16}`, `onPress={fn#33307}` — no `pointerEvents="none"`), rendered only when the video has an audio track (`audioVideoUrl === videoUrl`):
     - **Videos with an audio track:** tapping the speaker pill invokes `fn#33307` directly via React Native's ResponderEventPlugin to toggle `setMutedState(!mutedState)` — updating both ExoPlayer's `muted` prop and the speaker icon immediately without triggering play/pause.
     - **Silent videos (no audio track):** the speaker `<TouchableOpacity>` is not rendered (never flashing on load), so taps anywhere on the card route to play/pause.
   - Renders a non-interactive (`pointerEvents="none"`) frosted circular `36×36 dp` play triangle (`▶`) badge at bottom-right (`right: 20, bottom: 20`, child `[3]`) visible only when the video is paused.

## Options

| Option | Type | Default | Apply | Description |
| :--- | :--- | :--- | :--- | :--- |
| `autoplayMode` / **Video autoplay** | `Choice` | `Always autoplay (Stock)` | Restart | `Always autoplay (Stock)`, `Wi-Fi / unmetered only`, or `Tap to play (Off)` |
| `startMuted` / **Start videos muted** | `Boolean` | `false` (`OFF`) | Restart | Mute full-screen video moments initially until you tap the top-right speaker icon (`OFF` = play with sound; chat video replies always start muted) |
