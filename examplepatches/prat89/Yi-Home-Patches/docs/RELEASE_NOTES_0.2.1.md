# YI Home Patches v0.2.1

This release improves everyday camera playback, dark-mode legibility and compatibility while retaining the existing native player layout.

## Updated app support

- Added support for YI Home **7.0.5_20261223112652 (462)**.
- Retained support for **7.0.4_20261208034542 (461)**.
- Updated compatibility declarations across all 15 patches. Exact build checks remain enabled.

## New feature

### Auto-play SD card recordings

- Adds a native **Auto-play SD card recordings** switch under **App Settings**.
- When switched on, tapping an eligible recording in camera Activity starts playback through the original SD card action, removing the extra **View on SD Card** step.
- The patch is selected by default in Morphe Manager, but the in-app feature is **off by default**. The switch is persistent; no repatching is necessary to enable or disable it.
- When off, the standard two-step flow remains. Actual cloud playback, timeline navigation and unavailable recordings retain their native behavior.

## Playback fixes and improvements

- Fixed Picture-in-Picture controls reappearing after locking and unlocking the device. PiP remains video-only until tapped; the system PiP controls remain available and the original full-screen player controls are restored on exit.
- Expanded **Default Video Quality** presets to **Auto, SD, HD, FHD, 2K, 2.5K, 3K and 4K**.
- Default quality now respects the native capabilities of the current camera. For example, a 4K preference falls back to HD on a camera that exposes only Auto, SD and HD. Unsupported quality requests inherited from another device are normalized before playback.
- Preserved existing preferences where applicable, manual quality selection and the original SD playback/seek flow. This resolves the SD playback regression associated with unsupported quality requests, including playback from the timeline and **View on SD Card**.
- Ensured the App Settings rows for Dark Mode, PiP, Stream Information, Video Quality and SD autoplay can coexist independently.

## Dark mode improvements

- Unified remaining stock navy-blue accents with the existing turquoise palette, including targeted native icons, links, selected controls, and supported Kami Cloud plan/account/sharing screens.
- Improved the **View on SD Card** button, selected motion-detection badge, vertical motion strips, selected-thumbnail overlay and timeline motion accents. The existing thumbnail opacity, original button geometry, inactive states and other event colors are preserved.
- Improved the visibility of the Bookmarks edit pencil, empty-state icon and message, and bookmark edit actions; preserved enabled and disabled states.
- Improved contrast of the add-bookmark and panoramic-capture icons in Controls. Brightened the original divider below the Controls heading without changing its thickness or position.
- Retained the original Light Mode, native layout, Cloud/SD selector shapes, PTZ control and camera image. No global redesign.

## Ad and promotion cleanup

- Suppressed additional seasonal/server-driven promotional popups on Home while retaining the **Turn a phone into a camera** shortcut.
- Removed the Kami Cloud upsell content above eligible SD recordings without removing the native **View on SD Card** action or altering recording availability.
- Refined AI-related promotional dialog suppression to preserve native player state updates and Back navigation.

## Patch collection

15 patches in four categories: General (1), Ads & Promotions (2), Appearance & Interface (5), Video & Playback (7). Eleven patches are selected by default; four remain optional in Morphe Manager. **Default video quality** still depends on **Video quality selection**.

Quality options represent supported native live profiles, not guaranteed pixel resolutions or new access to paid content. Existing firmware, device, network and service limitations still apply.

## Upgrading

Update the existing YI Home Patches source in Morphe Manager, select an original compatible YI Home APK or complete split APK set and patch it with your preferred options. Keep **Clone app** enabled for side-by-side installation. To enable the new playback option, open **Account → App Settings → Auto-play SD card recordings** after installation.

[Compare with v0.2.0](https://github.com/prat89/Yi-Home-Patches/compare/v0.2.0...v0.2.1)
