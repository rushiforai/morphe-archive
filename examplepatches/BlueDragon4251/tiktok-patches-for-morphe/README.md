# BlueIT Service — TikTok Patches

**BlueIT Service is a Morphe patch source for TikTok.**

The [stable bundle](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/releases/latest) supports the global TikTok single APK
(`com.zhiliaoapp.musically`) for **48.4.2** and **46.7.3**.
See [test coverage](docs/tiktok-48.4.2.md) and [on-device theme checks](docs/theme-48.4.2-audit.md).

## Available patches

BlueIT 1.5.0 includes **43 patches**. Choose any of the six [optional BlueIT tools](docs/blueit-tools.md)
in Morphe, then enable them in **BlueIT Service → BlueIT tools**.

The stable desktop acceptance run enables all 43 patches and the two Morphe extras **Change installer source**
and **Disable Play Store updates**. All six new patches are opt-in. **Automatic clear display**,
**Diagnostic tools** and **Theme engine** also default to off.

<!-- PATCHES_START EXPANDED -->
| Patch | Description |
|---|---|
| `Account guard` | Shows the active identity and asks for a second tap on recognized social actions. |
| `Advanced feed filter` | Adds BlueIT feed rules for promotional music, LIVE replays, and minimum like/view ratio. |
| `Always show publish date` | Always shows the publish date in video author information. Thanks to lyyako for the original implementation. |
| `Automatic clear display` | Automatically enters TikTok clear-display mode after a configurable delay for each newly played video. |
| `Automatic part finder` | Finds numbered parts by the same creator among loaded posts. |
| `BlueIT Service` | Adds the BlueIT Service settings menu to TikTok. |
| `Comment update tracker` | Marks new visible comments and replies since the last visit and saves discussion bookmarks. |
| `Copy comments without username` | Copies only the comment text without including the creator's username. |
| `Custom offline videos limit` | Adds a custom entry to TikTok's offline videos menu with a configurable limit of up to 500 videos. |
| `Diagnostic tools` | Adds optional Morphe diagnostic logging, filtered reports, and local Java crash capture. |
| `Disable login requirement` | Removes TikTok's mandatory login gate from supported flows. |
| `Disable long-press quick share` | Keeps long-pressing Share from opening TikTok's quick-share interaction. |
| `Disable screen capture detection` | Prevents TikTok from reacting to screenshots and screen recordings. |
| `Download quality selector` | Selects automatic, highest, or target video quality and lets BlueIT choose the preferred TikTok download stream. |
| `Downloads` | Adds watermark-free downloads, comment sticker saving, configurable folders, and filename templates. |
| `Enable Live search` | Shows TikTok's search entry in the Live drawer where supported. |
| `Enable non-personalized search` | Uses TikTok's non-personalized search mode instead of its saved account choice. |
| `Feature Gate Lab` | Adds a menu for viewing and overriding supported TikTok feature flags and configuration values. |
| `Feature Gate Recorder` | Adds BlueIT Learn mode for recording newly observed TikTok configuration candidates while using a feature. |
| `Feed filter` | Hides feed ads, TikTok Shop items, livestreams, stories, photo posts, and videos outside configured view or like ranges. |
| `Feed tab navigation` | Controls which loaded top and bottom navigation tabs remain visible, blocks newly added tabs when requested, and can hide the Tako AI bubble. |
| `Fix Google login` | Restores Google account sign-in after patching. |
| `Gesture remapper` | Remaps TikTok feed single tap, double tap, left/right seek, and long-press gestures. |
| `Hide already seen videos` | Keeps a local BlueIT watch-history and filters videos you already watched from newly loaded feed batches. |
| `Hide CAPTCHA popups` | Adds a default-off setting to hide browsing and LIVE puzzle dialogs while preserving login and account verification. |
| `Hide floating promotions` | Removes floating promotional badges, coin icons, and timer banners from the Home feed. |
| `Hide quick comment reactions` | Hides TikTok's exposed quick emoji row in supported comment inputs. |
| `Hold-and-slide 2x lock` | Enables TikTok's native hold, slide down, and release gesture to lock 2x speed. |
| `In-video search` | Finds words in available timed subtitles and seeks to the selected line. |
| `Interactive theme editor` | Picks visible elements to edit colors, contrast, opacity and corners with importable theme rules. |
| `Open external links directly` | Opens profile and story website links in the system browser instead of TikTok's in-app browser. Thanks to lyyako for the original implementation. |
| `Original Photo Mode downloader` | Downloads the original Photo Mode CDN assets instead of keeping TikTok's rendered copies when enabled. |
| `Playback speed` | Enables playback-speed controls for all videos and remembers the selected speed between videos. |
| `Remember clear display` | Remembers TikTok's clear-display state between videos. |
| `Resume videos after scrolling` | Continues supported videos from where playback stopped when returning after a scroll. |
| `Sanitize sharing links` | Removes tracking parameters from TikTok links before they are shared. |
| `Show seekbar thumbnail` | Shows TikTok's video preview thumbnail while dragging the seekbar. |
| `Show seekbar` | Shows TikTok's native video seekbar where it would normally be hidden. |
| `SIM spoof` | Spoofs SIM country and operator information retrieved by TikTok, with country presets for easier setup. |
| `Smart share history` | Shows locally confirmed previous sends for the current video and recipient. |
| `Stop video looping` | Stops videos at the end instead of replaying them. |
| `Theme engine` | Applies runtime-selectable BlueIT themes to TikTok TUX/Compose colors and classic surfaces. |
| `Translate comments` | Adds comment translation controls using TikTok's translation system, with selectable language exclusions. |
<!-- PATCHES_END -->

## Install or update

1. Add `https://github.com/BlueDragon4251/tiktok-patches-for-morphe` as a patch source in Morphe Manager or refresh the existing online source. For local imports, download the `.mpp` from the [latest release](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/releases/latest) and replace the old local source.
2. Select the original global TikTok **48.4.2** or **46.7.3** single APK. Both are stable targets in 1.5.0. No experimental toggle is needed.
3. Choose the patches you want. On the Galaxy A56, we tested all 43 BlueIT patches with Morphe's **Disable Play Store updates** patch.

## Acceptance fixtures

| TikTok | Version code | SHA-256 of the original APK |
|---|---|---|
| 46.7.3 | 2024607030 | `b9e96e64e94ac0f9ea229dd0ba743f1930121a8b6941cf9fd87191604da0129e` |
| 48.4.2 | 2024804020 | `18eaa8e778651cf22175d6856762ec4fbf901cdd8fdf728368824a8b891e6c83` |

## Building

```bash
./gradlew :patches:buildAndroid :patches:generatePatchesList
```

The bundle is written to `patches/build/libs/patches-<version>.mpp`.

## Project structure

- `patches/`: Kotlin patch definitions, fingerprints, and patch utilities.
- `extensions/`: Java extension code injected into TikTok.
- `patches-list.json` tracks the published release. Local builds regenerate it from the patch definitions.
- `patches-bundle.json`: published source bundle metadata.

## Credits

BlueIT Service keeps attribution for the projects and contributors it builds on:

- Original project and continued Morphe port work: [@icysymmetra](https://github.com/icysymmetra).
- [Hushfeed contributors](https://github.com/SysAdminDoc/hushfeed) and Metra for caller identification and sticker preview work.
- ReVanced TikTok patch work and contributors.
- RookieEnough/De-Vanced.
- [@lyyako](https://github.com/lyyako) for contributions behind several sharing, seekbar, recording, external-link, and publish-date hooks.
- Morphe for the patching framework/runtime.

This project is not affiliated with TikTok or ByteDance.

## License

GPLv3. See `LICENSE` and `NOTICE`.
