# Patches

> Generated from `patches-list.json` — **v1.2.0** (`main`) · **14 patches** across **1 app** · back to [README](README.md)

---

## HIDIVE (com.hidive.android)

**Supported versions:** `12.6.0`

| Patch | Details |
|---|---|
| **Always allow picture-in-picture** | Keeps picture-in-picture available even when the app's own player configuration turns it off, so leaving the app while a video plays keeps it in a floating window. PiP is still paused while casting, and the device must support it. |
| **Auto-skip intro &amp; credits** | Skips intros, credits and recaps as soon as their skip button would appear, instead of waiting for a tap. Which kinds of markers are skipped can be chosen in the patch options. Episodes without markers are not affected, and the 'Watch from start' prompt is left alone.<br><sub>Options: Skip intro, Skip credits, Skip recaps, +1 more</sub> |
| **Block trackers in the app bundle** | Blocks the analytics and crash reporting services that run inside the app's JavaScript bundle by pointing their endpoints at a domain that never resolves. This covers Amplitude, Sentry and Mixpanel. The app can replace its bundle with one it downloads in the background, which would undo this, so those over-the-air updates are stopped as well by default. With that option off, the block is lost as soon as a new bundle is downloaded.<br><sub>Options: Disable over-the-air updates</sub> |
| **Custom seek interval** | Sets how far the skip forward and skip backward buttons jump in the player. The app normally takes these intervals from its server configuration and falls back to 30 seconds. This patch pins both buttons to the chosen interval, for video on demand and for live streams, including while casting.<br><sub>Options: Seek interval</sub> |
| **Disable Braze marketing** | Puts Braze into offline mode at startup. Marketing events are no longer sent, promotional in-app messages and banners stop appearing, and push notifications delivered through Braze stop working. |
| **Disable analytics &amp; tracking** | Stops mParticle and AppsFlyer from starting, so sessions, installs and in-app events are no longer reported. Firebase and Google Analytics are covered by the 'Disable data collection' patch, and trackers that run inside the app's JavaScript bundle are not covered. |
| **Disable crash reporting** | Stops the Sentry SDK from initialising, so crash reports and breadcrumbs are no longer uploaded. This is off by default because crash reports are also what developers use to fix bugs. |
| **Disable data collection** | Switches off the Firebase Analytics, Firebase Performance and Google Analytics collection and consent flags in the app manifest, so automatic events, advertising IDs, consent signals and performance traces are no longer collected. Playback, sign-in and push messaging through Firebase are left alone. |
| **Disable player telemetry** | Stops the player's Conviva analytics plugin, so playback quality, viewer and ad measurements are no longer reported. |
| **Disable rate app dialog** | Stops the Google Play review dialog from opening when the app's own 'rate this app' prompt is accepted. The prompt itself is drawn by the app's JavaScript and still appears; accepting it simply does nothing. |
| **Disable video ads** | Stops the player from loading client side video ads (Google IMA pre-roll, mid-roll and post-roll), so ad requests are never sent. Ads that the streaming server stitches into the video stream itself cannot be removed by any on-device patch. |
| **Enable nerd stats** | Shows the developer section that the app hides in the player settings. It adds a 'Nerd stats' switch that overlays live playback statistics, such as resolution, bitrate, codecs and dropped frames, on the video. |
| **More playback speeds** | Adds 2x and 3x to the playback speed selector in the player settings, which the app limits to 0.5x, 1x and 1.5x. |
| **Remove 'Watch from start' prompt** | Removes the 'Watch from start' button that the player shows when an episode is resumed, so playback simply continues from where it was left. The skip buttons for intros, credits and recaps are not affected. |

---
