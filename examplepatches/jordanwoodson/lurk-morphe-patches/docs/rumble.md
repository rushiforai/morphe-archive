# Rumble

## Android TV boxes

The Google Play bundle tested for Rumble 3.25.0 contains only `arm64-v8a` libraries. Android 9 meets its
Android 8 minimum, but a box running 32-bit Android needs `armeabi-v7a`. Patching preserves the libraries
in the input file. Check the architecture of the bundle as well as the Android version.

For a 32-bit box, [Lurk v1.24.0](https://github.com/jordanwoodson/lurk-morphe-patches/releases/tag/v1.24.0)
targets [Rumble 3.24.0](https://www.apkmirror.com/apk/rumble-inc/rumble/rumble-stream-watch-videos-3-24-0-release/).
That universal bundle includes `armeabi-v7a`. This does not guarantee playback or remote navigation on a
particular TV box.

## Playback and Premium

**Block ads** blocks video and feed ads and filters boosted videos, including when signed out.
**Local Premium features** removes ads and Premium offers after the app refreshes your signed-in profile.
Rumble still checks your subscription for Premium-only videos, streams and downloads.

**Remote control** lets you pause with OK, Enter or Space, skip with the arrow keys and leave with Back.
While one of Rumble's menus is open over the video (the player's menu, a video's More), those keys work the
menu's focused switch or slider as in the unpatched app, and the media keys still control the video.
**Video info while paused** steps aside while such a menu is open.

**Show video stats** shows a latency line only while a stream is live. A recorded stream keeps the times it was
sent at, so the player reports an offset for it too, which is not a latency.

**Hide related videos** empties the list and leaves out the card Rumble shows for an empty one ("Our algorithms
probably still looking for related videos"), in the list under the video and in the side panel that wide screens
(an unfolded foldable in landscape, a tablet) show in its place. That panel then stays empty.

## Foldables

**Tabletop mode** is for a foldable that is half open with the fold lying across the screen, like a laptop.
Rumble shows a smaller video with a panel beside it there, and the video's details lie across the fold. With the
switch on, the video fills the upright half and its details, comments or live chat start under the fold.
Flat, closed or held like a book, Rumble is unchanged. Full screen is unchanged too, and so are Home's feed
previews and the mini player: only the open video page is laid out around the fold.

The patch reads the fold from Android's window library on the device and has the video page choose its stacked
layout. It was checked on an emulated foldable with the Pixel 11 Pro Fold's screens (`bin/emu --fold`), not on a
real device.

## Privacy

- **Disable analytics** blocks search, click and playback reports to `e.rumble.com`. Allow watch progress if you use signed-in watch history.
- **Hide cookie notice** disables the Ketch consent prompt and consent-based tracking. Push notifications use Airship with its analytics off.
- **Guest chat** opens the live chat connection without your session cookie. Video details and emote requests still use your account.
- **Clean share links** strips the whole query string from shared Rumble links.

## Development

Rumble uses Android bytecode and Compose. Match methods by strings, signatures and instructions.
The playback patches share a speed store. The chat patches share message and filter hooks.
The profile patch matches the field read for `isPremium`. The profile hook was inspired by the
[profile-entry approach](https://github.com/arandomhooman/hoomans-morphe-patches/blob/018277825a611ad61f3a16a70e562291c06f4081/patches/src/main/kotlin/hooman/morphe/patches/rumble/premium/UnlockPremiumPatch.kt).

The 3.25.0 checks covered all patches, extension hooks and the Rumble probes.

[Patch sources and fingerprints](../patches/src/main/kotlin/io/github/jordanwoodson/patches/rumble) · [Tests](../tests/rumble) · [Earlier implementation notes](https://github.com/jordanwoodson/lurk-morphe-patches/blob/88637d06c9e562c9a6f6659cae3396b5f22261a6/docs/rumble.md)
