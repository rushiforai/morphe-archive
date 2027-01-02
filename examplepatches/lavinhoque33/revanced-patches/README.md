<div align="center"> 
<img src="assets/rvx-logo.png" alt="RVX logo" width="128">

## 🧩 ReVanced Extended Patches
[![Static Badge](https://img.shields.io/badge/RVX_Wiki-gray?logo=github)](https://github.com/anddea/revanced-patches/wiki)   [![Static Badge](https://img.shields.io/badge/Translations-gray?logo=crowdin)](https://rvxtranslate.vercel.app/)
<br>
[![Static Badge](https://img.shields.io/badge/Telegram-Community-gray?logo=telegram&color=%2326A5E4)](https://t.me/AnddeaChat)   [![Static Badge](https://img.shields.io/badge/Reddit-YTAdvanced-gray?logo=reddit&color=red)](https://www.reddit.com/r/YTadvanced)
</div>

<!-- modified by lavinhoque33, 2026-11-25: shared Manager source instructions. -->
## Patch Managers

Add this repository as one remote patch source:

```text
https://github.com/lavinhoque33/revanced-patches
```

### Morphe Manager

1. Open **Sources**, tap **+**, paste the repository URL into **Source URL**, and tap **Add**.
2. Leave **Pre-release patches** off on the RVX source for stable releases. Turn it on to
   follow the newest bundle from either channel. You do not need a second source.
3. Select **RVX Patches** when patching YouTube or YouTube Music. Do not combine it with
   another patch source for the same app.

The existing [stable](https://raw.githubusercontent.com/lavinhoque33/revanced-patches/rvx-latest/patches-bundle.json)
and [dev](https://raw.githubusercontent.com/lavinhoque33/revanced-patches/rvx-dev/patches-bundle.json)
JSON links still work as separate, fixed-channel sources in Morphe Manager. To use the
channel switch, add the repository URL above and select that source instead.

The recommended versions are **YouTube 21.49.128** (Android 10+) and **YouTube Music 9.50.51**
(ARM64, Android 9+). For 32-bit ARM devices, use **YouTube Music 9.40.51**.
To try **YouTube 21.45.90** or **YouTube Music 9.45.51**, enable
**Pre-release patches** and then **Experimental app versions** on the repository source in Morphe.
Choose the exact version shown. YouTube variants with `-SECONDARY`, `-EXTENDED` or `-BETA`
in the version name are different targets.

### UP Manager

Open **Patch Bundles → Add**, then enter the same repository URL. In the bundle settings,
leave **Use latest** and **Use pre-releases** off for stable. Enable **Use latest** to
follow the most recently published stable or dev release. **Use pre-releases** by itself
follows dev releases only.

Published patch bundles reach the Manager feeds automatically. To use an update, refresh the
source, then repatch and reinstall your app. Refreshing a source alone does not update installed apps.
For a local import in Morphe Manager, open **Sources → + → Select patch source files** and choose the `.mpp`.
Local sources must be updated manually.

### Try RVX GmsCore without root

[RVX GmsCore](https://github.com/lavinhoque33/rvx-gmscore/releases/latest) is an optional companion for YouTube
and YouTube Music. We recommend **Lite for ARM** for most phones and tablets. Install it and open it once,
then repatch each app with **GmsCore support → GmsCore vendor group ID → RVX GmsCore** (`app.rvx`).

Sign in separately after switching. Installing the companion alone won't redirect an existing app or move
its accounts. ReVanced MicroG is still the default. Keep it if other apps use it.
[Setup and verification guide](https://github.com/lavinhoque33/rvx-gmscore#connect-a-client)

### Optional runtime for root installations

If your Manager mounts YouTube or Music, you can keep your patch selection and flash the
[RVX Runtime module](https://github.com/lavinhoque33/revanced-patches/tree/runtime) once in Magisk or KernelSU.
Reboot and check **RVX Runtime** in RVX settings. One installation covers both apps. Skip this if your root
module already includes the runtime. It enables Jam with the official Jam Layer app in Music and optional
video delay automation in YouTube. Non-root installations do not need it.

<!--
Fork release maintenance: attach patches-<version>.mpp before publishing vX.Y.Z (stable) or vX.Y.Z-dev.N (prerelease).
Sync Manager feeds runs on publication and checks again every 30 minutes. It mirrors GitHub Latest to main/rvx-latest
and the newest higher-version prerelease, or stable if none is newer, to dev/rvx-dev.
Use Actions > Sync Manager feeds > Run workflow on rvx-latest to sync on demand.
main/dev are Manager metadata mirrors, not source or release build branches.
-->

## 📋 List of patches in this repository

### [📦 YouTube](https://play.google.com/store/apps/details?id=com.google.android.youtube)
<details>

| 💊 Patch | 📜 Description | 🏹 Target Version |
|:--------:|:--------------:|:-----------------:|
| `Add to queue` | Overrides the feed flyout 'Play next in queue' with the RVX video queue. | 21.49.128 ~ 20.05.46 |
| `Ambient mode control` | Adds Enhanced Ambient mode, ambient colors for Home, Subscriptions and channel pages, and controls for stock Ambient mode, including power saving and fullscreen. | 21.49.128 ~ 20.05.46 |
| `App refresh rate` | Adds an option to change the app refresh rate. | 21.49.128 ~ 20.05.46 |
| `Bypass URL redirects` | Adds an option to bypass URL redirects and open the original URL directly. | 21.49.128 ~ 20.05.46 |
| `Bypass image region restrictions` | Adds an option to use a different host for static images, so that images blocked in some countries can be received. | 21.49.128 ~ 20.05.46 |
| `Captions` | Adds options to disable captions from being automatically enabled, select a preferred and a secondary caption language, add more auto-translate languages, and show captions in stable blocks. Stable blocks and bilingual captions work with YouTube 21.15 and newer, on Android 10 and newer. | 21.49.128 ~ 20.05.46 |
| `Casting` | Adds options to keep the Cast session connected when selecting a different video or, on YouTube 21.28 and newer, when closing the player. Casting without ads requires YouTube 21.23 or newer. | 21.49.128 ~ 20.05.46 |
| `Change form factor` | Adds an option to change the UI appearance to a phone, tablet, or automotive device. | 21.49.128 ~ 20.05.46 |
| `Change player flyout menu toggles` | Adds an option to use text toggles instead of switch toggles within the additional settings menu. | 21.49.128 ~ 20.05.46 |
| `Change share sheet` | Adds an option to change the in-app share sheet to the system share sheet. | 21.49.128 ~ 20.05.46 |
| `Change start page` | Adds an option to set which page the app opens in instead of the homepage. | 21.49.128 ~ 20.05.46 |
| `Channel search` | Adds an option to search inside the channel that is currently open instead of searching all of YouTube. | 21.49.128 ~ 20.05.46 |
| `Classic channel header` | Adds an option to show subscribers and videos below the channel handle, with a smaller, bold channel name. | 21.49.128 |
| `Continue watching on startup` | Adds an option to reopen the last watched video, paused, in the miniplayer when the app starts. | 21.49.128 ~ 20.05.46 |
| `Copy text` | Adds options to copy the video title and comments, and to select text of video descriptions and posts, by tapping and holding them. | 21.49.128 ~ 20.05.46 |
| `Custom DPI` | Forces a higher display density for this app only, so the whole UI scales up without changing system density. | 21.49.128 ~ 20.05.46 |
| `Custom branding for YouTube` | Adds in-app app-name, launcher-icon, header, splash, and settings-icon selection. | 21.49.128 ~ 20.05.46 |
| `Custom double tap length` | Adds custom seek lengths to YouTube settings and separate backward and forward choices to RVX settings. | 21.49.128 ~ 20.05.46 |
| `DeArrow` | Adds options to replace video thumbnails and titles using the DeArrow API, or replace video thumbnails with image captures from the video. | 21.49.128 ~ 20.05.46 |
| `Description components` | Adds options to hide and disable description components. | 21.49.128 ~ 20.05.46 |
| `Disable QUIC protocol` | Adds an option to disable CronetEngine's QUIC protocol. | 21.49.128 ~ 20.05.46 |
| `Disable auto feed refresh` | Adds an option to stop feeds from refreshing automatically after they become outdated. | 21.49.128 ~ 20.05.46 |
| `Disable continue watching prompt` | Adds an option to keep autoplay going instead of pausing with a "Continue watching" prompt after a period of inactivity. | 21.49.128 ~ 20.05.46 |
| `Disable forced auto captions` | Adds an option to disable captions from being automatically enabled. | 21.49.128 ~ 20.05.46 |
| `Disable haptic feedback` | Adds options to disable haptic feedback when swiping in the video player. | 21.49.128 ~ 20.05.46 |
| `Disable layout updates` | Adds an option to disable layout updates by server. | 21.49.128 ~ 20.05.46 |
| `Disable playlist autoplay` | Adds an option to stop a playlist from automatically advancing to the next video. | 21.49.128 ~ 20.05.46 |
| `Disable resuming Miniplayer on startup` | Adds an option to disable the Miniplayer 'Continue watching' from resuming on app startup. | 21.49.128 ~ 20.05.46 |
| `Disable resuming Shorts on startup` | Adds an option to disable the Shorts player from resuming on app startup when Shorts were last being watched. | 21.49.128 ~ 20.05.46 |
| `Disable scrolling speed limit` | Adds an option to remove limits of how fast the home and subscription feed can be scrolled. | 21.49.128 ~ 20.05.46 |
| `Disable sign in to TV popup` | Adds an option to disable the popup asking to sign into a TV on the same local network. | 21.49.128 ~ 20.05.46 |
| `Download post images` | Adds a button and a menu item to download the images and GIFs of posts. | 21.49.128 ~ 20.05.46 |
| `Enable Shorts scrolling in incognito` | Adds an option to scroll through Shorts while in incognito mode. | 21.49.128 ~ 20.05.46 |
| `Enable debug logging` | Adds debugging, log export and a Feature flags manager with Binary search. | 21.49.128 ~ 20.05.46 |
| `Enable gradient loading screen` | Adds an option to enable the gradient loading screen. | 21.49.128 ~ 20.05.46 |
| `Feed card layout` | Adds an option to show or hide the card layout of feed videos, which YouTube sends as an A/B test. | 21.49.128 ~ 20.05.46 |
| `Feed video actions` | Adds a Watch later button to video thumbnails in feeds, and opens the video menu by tapping and holding anywhere on a video. | 21.49.128 ~ 20.05.46 |
| `Feed view count` | Adds options to hide view counts or upload dates below feed videos and show view counts on thumbnails. | 21.49.128 ~ 20.05.46 |
| `Force animations` | Adds an option to always turn on or off the app animations that YouTube can turn off, such as the player transitions, and to animate floating menus and the search bar cursor. | 21.49.128 ~ 20.05.46 |
| `Force original audio` | Adds an option to disable audio tracks from being automatically enabled. | 21.49.128 ~ 20.05.46 |
| `Force system font` | Adds an option to show the app with the device system font or a custom TTF or OTF font file instead of YouTube Sans. | 21.49.128 ~ 20.05.46 |
| `Fullscreen components` | Adds options to hide or change components related to fullscreen. | 21.49.128 ~ 20.05.46 |
| `Fullscreen video scale` | Adds options to stretch or zoom videos to fill the screen in fullscreen mode. | 21.49.128 ~ 20.05.46 |
| `Gemini` | Adds options to use Gemini for video summaries, transcription, and settings search. | 21.49.128 ~ 20.05.46 |
| `Ghost mode` | Adds session and per-video controls to suppress supported YouTube watch-history signals. | 21.49.128 ~ 20.05.46 |
| `Glass menus` | Adds an optional frosted glass effect to menus on Android 12 and newer when the device supports window blur. | 21.49.128 ~ 20.05.46 |
| `Glass refresh indicator` | Adds an option to blur the feed behind the pull-to-refresh circle. Requires Android 12 or later. | 21.49.128 ~ 20.05.46 |
| `Glass thumbnail badges` | Adds an option to draw the badges on the thumbnails of feed videos as frosted glass. | 21.49.128 ~ 20.05.46 |
| `Glass top bar` | Adds options to blur the Home feed behind the top bar. Requires YouTube 21.49 and Android 12 or later. | 21.49.128 |
| `GmsCore support` | Allows the app to work without root by using a different package name when patched using a GmsCore instead of Google Play Services. | 21.49.128 ~ 20.05.46 |
| `Hide Shorts dimming` | Adds settings to hide the stock Shorts dimming, adjust the overlay opacity, hide the status bar in Shorts, and fill the empty areas around wide Shorts with an ambient glow. | 21.49.128 ~ 20.05.46 |
| `Hide accessibility controls dialog` | Removes, at compile time, accessibility controls dialog 'Turn on accessibility controls for the video player?'. | 21.49.128 ~ 20.05.46 |
| `Hide action buttons` | Adds options to hide action buttons under videos. | 21.49.128 ~ 20.05.46 |
| `Hide ads` | Adds options to hide ads. | 21.49.128 ~ 20.05.46 |
| `Hide comments components` | Adds options to hide components related to comments. | 21.49.128 ~ 20.05.46 |
| `Hide feed components` | Adds options to hide components related to feeds. | 21.49.128 ~ 20.05.46 |
| `Hide feed flyout menu` | Adds the ability to hide feed flyout menu components using a custom filter. | 21.49.128 ~ 20.05.46 |
| `Hide layout components` | Adds options to hide general layout components. | 21.49.128 ~ 20.05.46 |
| `Hide player buttons` | Adds options to hide buttons in the video player, and to hide or change the opacity of the player control buttons background. | 21.49.128 ~ 20.05.46 |
| `Hide player flyout menu` | Adds options to hide player flyout menu components. | 21.49.128 ~ 20.05.46 |
| `Hide shortcuts` | Adds patch options to remove app icon shortcuts or the Shorts button in the Quick Actions widget. | 21.49.128 ~ 20.05.46 |
| `Hide status bar` | Adds an option to hide the system status bar. Swipe down from the top edge to show it for a moment. | 21.49.128 ~ 20.05.46 |
| `Hold gesture` | Adds options to change the playback speed, to keep it and to run actions by dragging after tapping and holding the video player. | 21.49.128 ~ 20.05.46 |
| `Home feed channel names` | Adds an option to show channel display names instead of handles below video titles in the Home feed. | 21.49.128 ~ 20.05.46 |
| `Hook download actions` | Adds support to download videos with the built-in downloader or an external downloader app, and an offline library for downloaded videos. | 21.49.128 ~ 20.05.46 |
| `Ignore audio focus` | Adds an option to play alongside other apps that play or record sound. | 21.49.128 ~ 20.05.46 |
| `Media notification controls` | Adds options to disable the seekbar, hide the previous/next buttons, or make them seek in the media notification and headphone controls. | 21.49.128 ~ 20.05.46 |
| `Miniplayer` | Adds options to change the in-app minimized player, and if patching target 19.16+ adds options to use modern miniplayers. | 21.49.128 ~ 20.05.46 |
| `Navigation bar components` | Adds options to hide or change components related to the navigation bar. | 21.49.128 ~ 20.05.46 |
| `Network proxy` | Adds options to route supported network requests through an HTTP or HTTPS proxy. Including this patch may cause connectivity problems on certain devices. | 21.49.128 ~ 20.05.46 |
| `Open channel of live avatar` | Adds an option to prevent a channel's current live video from opening when tapping its avatar. | 21.49.128 ~ 20.05.46 |
| `Open links externally` | Adds an option to always open links in your browser instead of the in-app browser. | 21.49.128 ~ 20.05.46 |
| `Overlay buttons` | Adds options to display useful overlay buttons in the video player, and to change their icons and spacing. | 21.49.128 ~ 20.05.46 |
| `Override YouTube Music buttons` | Overrides YouTube Music buttons to open RVX Music or any compatible third-party client. | 21.49.128 ~ 20.05.46 |
| `Patches update notice` | Notifies about newer fork patches and opens Manager to re-patch. Does not download APKs. | 21.49.128 ~ 20.05.46 |
| `Pause on audio interruptions` | Adds an option to pause YouTube instead of lowering the volume during short audio interruptions. | 21.49.128 ~ 20.05.46 |
| `Picture-in-picture button` | Adds an option to display a picture-in-picture button in the video player. | 21.49.128 ~ 20.05.46 |
| `Playback buffer` | Adds an option to change the video playback buffer size. | 21.49.128 ~ 20.05.46 |
| `Playback in feeds` | Adds the 'Playback in feeds' setting of YouTube to the RVX settings, where it is always available even if YouTube hides it. | 21.49.128 ~ 20.05.46 |
| `Player components` | Adds options to hide or change components related to the video player. | 21.49.128 ~ 20.05.46 |
| `Player icon style` | Adds an option to change the style of the player button icons. | 21.49.128 ~ 20.05.46 |
| `Playlist improvements` | Adds options to widen playlist drag handles, reorder videos by long press, hide removal confirmations, and restore the old button that opens the playlist below the player. | 21.49.128 ~ 20.05.46 |
| `Playlist search` | Adds options to search the videos of a playlist from its page, and to find a playlist by its name in the Save to playlist menu. | 21.49.128 ~ 20.05.46 |
| `PoToken provider` | Adds option to get PoToken using the built-in PoToken provider. | 21.49.128 ~ 20.05.46 |
| `Preferred caption language` | Adds an option to automatically select captions in your preferred language. | 21.49.128 ~ 20.05.46 |
| `Reload video` | Adds an option to display a button in the video player to reload the current video. | 21.49.128 ~ 20.05.46 |
| `Remember livestream playback position` | Adds an option to remember the playback position of ongoing livestreams and resume from there when reopening a livestream. | 21.49.128 ~ 20.05.46 |
| `Remove background playback restrictions` | Removes restrictions on background playback, including for music and kids videos. | 21.49.128 ~ 20.05.46 |
| `Remove viewer discretion dialog` | Adds an option to remove the dialog that appears when opening a video that has been age-restricted by accepting it automatically. This does not bypass the age restriction. | 21.49.128 ~ 20.05.46 |
| `Restore Cast Play/Queue` | Adds an option to restore the Play/Queue prompt when selecting another video during an active Cast session. | 21.49.128 ~ 20.05.46 |
| `Restore home feed` | Adds an option to show an undo button after the Home feed is refreshed, which brings back the feed the refresh replaced. | 21.49.128 ~ 20.05.46 |
| `Restore original titles` | Adds an option to show the original video titles and descriptions instead of the auto-translated ones. | 21.49.128 ~ 20.05.46 |
| `Return YouTube Dislike` | Adds an option to show the dislike count of videos using the Return YouTube Dislike API. | 21.49.128 ~ 20.05.46 |
| `Return YouTube Username` | Adds an option to replace YouTube handles with usernames in comments using YouTube Data API v3. | 21.49.128 ~ 20.05.46 |
| `Sanitize sharing links` | Adds an option to sanitize sharing links by removing tracking query parameters. | 21.49.128 ~ 20.05.46 |
| `Save to Watch later` | Adds options to save videos to Watch later from the video player or feed flyout menu. | 21.49.128 ~ 20.05.46 |
| `Search comments` | Adds a button to the comments to show only the loaded comments that contain the searched words. | 21.49.128 ~ 20.05.46 |
| `Seekbar components` | Adds options to hide or change components related to the seekbar. | 21.49.128 ~ 20.05.46 |
| `Set transcript cookies` | Adds an option to set Cookies in YouTube Transcript API requests. | 21.49.128 ~ 20.05.46 |
| `Settings assistant` | Adds optional on-device AI to settings search using Gemini Nano or a downloadable model. | 21.49.128 ~ 20.05.46 |
| `Settings for YouTube` | Applies mandatory patches to implement ReVanced Extended settings into the application. | 21.49.128 ~ 20.05.46 |
| `Settings menu filter` | Adds an option to hide items on the standard YouTube settings screen by their visible name. | 21.49.128 ~ 20.05.46 |
| `Settings sections` | Organizes RVX settings into sections with dedicated screens. Exclude to keep the classic layout. | 21.49.128 ~ 20.05.46 |
| `Shorts components` | Adds options to hide or change components related to YouTube Shorts. | 21.49.128 ~ 20.05.46 |
| `Shorts duration` | Adds an option to show the duration of Shorts on their thumbnails in feeds. | 21.49.128 ~ 20.05.46 |
| `Shorts icon style` | Adds an option to change the style of the Shorts action button icons. | 21.49.128 ~ 20.05.46 |
| `Shorts seekbar position` | Adds options to move the Shorts seekbar up and change its side margins. | 21.49.128 ~ 20.05.46 |
| `Skip live Shorts` | Adds an option to automatically skip live streams that appear in the Shorts feed. | 21.49.128 ~ 20.05.46 |
| `Skip silence` | Adds an option to automatically skip silent pauses in audio playback. | 21.49.128 ~ 20.05.46 |
| `Snack bar components` | Adds options to hide or change components related to the snack bar. | 21.49.128 ~ 20.05.46 |
| `SponsorBlock` | Adds options to enable and configure SponsorBlock, which can skip undesired video segments, such as sponsored content. | 21.49.128 ~ 20.05.46 |
| `Spoof app version` | Adds options to spoof the YouTube client version. This can be used to restore old UI elements and features. | 21.49.128 ~ 20.05.46 |
| `Spoof video streams` | Adds options to spoof the client video streams to fix playback. | 21.49.128 ~ 20.05.46 |
| `Spoof watch history` | Adds an option to change the domain of the watch history or check its status. | 21.49.128 ~ 20.05.46 |
| `Swipe controls` | Adds options for controlling volume and brightness with swiping, and whether to enter fullscreen when swiping down below the player. | 21.49.128 ~ 20.05.46 |
| `Theme` | Adds options to change the app's themes and splash screen style. | 21.49.128 ~ 20.05.46 |
| `Toolbar components` | Adds options to hide or change components located on the toolbar, such as the search bar, header, and toolbar buttons. | 21.49.128 ~ 20.05.46 |
| `Transcript tools` | Adds options to search the transcript of a video, and to copy it or save it to a file. | 21.49.128 ~ 20.05.46 |
| `Translate comments` | Adds an option to automatically translate comments. | 21.49.128 ~ 20.05.46 |
| `Translate live chat` | Adds an option to translate live chat and live chat replay messages. | 21.49.128 ~ 20.05.46 |
| `Translations for YouTube` | Add translations or remove string resources. | 21.49.128 ~ 20.05.46 |
| `Ungroup notifications` | Adds an option to show each video in grouped uploads as a separate entry in YouTube's Notifications tab. | 21.49.128 ~ 20.05.46 |
| `Unlock queue` | Adds an option to unlock YouTube’s video queue. | 21.49.128 ~ 20.05.46 |
| `Video codec menu` | Adds a player menu option to change the video codec (AV1, VP9 or AVC) of the video that plays. | 21.49.128 ~ 20.05.46 |
| `Video delay` | Adds an option to delay the video, to keep it in sync with laggy Bluetooth audio. | 21.49.128 ~ 20.05.46 |
| `Video effects` | Adds an option to change the colors of videos or add visual effects, such as black and white. This patch works with YouTube 20.51 and newer. | 21.49.128 ~ 20.05.46 |
| `Video playback` | Adds options to customize settings related to video playback, such as default video quality and playback speed. | 21.49.128 ~ 20.05.46 |
| `Visual preferences icons for YouTube` | Adds icons to the preferences in the settings, with the icon style and the RVX menu icon in the app. | 21.49.128 ~ 20.05.46 |
| `Voice Over Translation` | Adds an option to enable Yandex voice-over translation of video audio tracks. | 21.49.128 ~ 20.05.46 |
| `Wide search bar` | Adds a wide search bar to the top of the home and subscription feed. | 21.49.128 ~ 20.05.46 |
</details>

### [📦 YouTube Music](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music)
<details>

| 💊 Patch | 📜 Description | 🏹 Target Version |
|:--------:|:--------------:|:-----------------:|
| `Add to queue in tap order` | Adds an opt-in setting to play songs added from the native song menu in tap order, before the rest of a local, unshuffled queue. Leaves Play next unchanged. | 9.50.51 ~ 8.12.54 |
| `Android Auto` | Bypasses certificate checks and restores YouTube Music Home recommendations, Library collections (including playlists), search and podcasts in Android Auto. Needs YouTube Music 9.15 or newer. | 9.50.51 ~ 8.12.54 |
| `Animated artwork` | Shows Spotify Canvas, Apple Music artwork or Yandex Music video shots in the player, with an optional full-screen mode. Supports YouTube Music 6.20.51 through 9.50.51 where the player hooks are available. | 9.50.51 ~ 8.12.54 |
| `App refresh rate` | Adds an option to change the app refresh rate. | 9.50.51 ~ 8.12.54 |
| `Apple Music player` | Adds an option to show song artwork edge to edge at the top of the player, like Apple Music. | 9.50.51 ~ 8.12.54 |
| `A–B repeat` | Adds optional Now Playing controls to repeat a section of a track. | 9.50.51 ~ 8.12.54 |
| `Bitrate default value` | Sets the audio quality to 'Always High' when you first install the app. | 9.50.51 ~ 8.12.54 |
| `Bypass image region restrictions` | Adds an option to use a different host for static images, so that images blocked in some countries can be received. | 9.50.51 ~ 8.12.54 |
| `Casting` | Adds an option to cast without ads to Google Cast devices and stream to Sonos or other UPnP speakers. | 9.50.51 ~ 8.12.54 |
| `Certificate spoof` | Enables YouTube Music to work with Android Auto by spoofing the YouTube Music certificate. | 9.50.51 ~ 8.12.54 |
| `Change share sheet` | Adds an option to change the in-app share sheet to the system share sheet. | 9.50.51 ~ 8.12.54 |
| `Change start page` | Adds an option to set which page the app opens in instead of the homepage. | 9.50.51 ~ 8.12.54 |
| `Custom branding for YouTube Music` | Adds in-app app-name, launcher-icon, header, splash, and settings-icon selection. | 9.50.51 ~ 8.12.54 |
| `Custom font` | Adds an option to show the app with a custom TTF or OTF font file instead of YouTube Sans. | 9.50.51 ~ 8.12.54 |
| `Disable Cairo splash animation` | Adds an option to disable Cairo splash animation. | 9.50.51 ~ 8.12.54 |
| `Disable QUIC protocol` | Adds an option to disable CronetEngine's QUIC protocol. | 9.50.51 ~ 8.12.54 |
| `Disable audio ducking` | Adds an option to keep the volume unchanged when another app plays a short sound, such as a notification. | 9.50.51 ~ 8.12.54 |
| `Disable dislike redirection` | Adds an option to disable redirection to the next track when clicking the Dislike button. | 9.50.51 ~ 8.12.54 |
| `Disable forced auto captions` | Adds an option to disable captions from being automatically enabled. | 9.50.51 ~ 8.12.54 |
| `Disable music video in album` | Adds option to redirect music videos from albums for non-premium users. | 9.50.51 ~ 8.12.54 |
| `Discord Rich Presence` | Adds an option to show the playing track on your Discord profile. | 9.50.51 ~ 8.12.54 |
| `Downloads` | Adds support to download songs and playlists for offline playback in YouTube Music's own device files library and player. | 9.50.51 ~ 8.12.54 |
| `Enable audio/video switch` | Adds an option to switch between the audio and the video version of a track by redirecting videoId. | 9.50.51 ~ 8.12.54 |
| `Enable debug logging` | Adds an option for debugging. | 9.50.51 ~ 8.12.54 |
| `Enable exclusive audio playback` | Enables the option to play audio without video. | 9.50.51 ~ 8.12.54 |
| `Enable landscape mode` | Adds an option to enable landscape mode when rotating the screen on phones. | 9.50.51 ~ 8.12.54 |
| `Fade in and fade out` | Adds optional fade-in and fade-out of the volume at the start and end of tracks. | 9.50.51 ~ 8.12.54 |
| `Flyout menu components` | Adds options to hide or change flyout menu components. | 9.50.51 ~ 8.12.54 |
| `Force original audio` | Adds an option to disable audio tracks from being automatically enabled. | 9.50.51 ~ 8.12.54 |
| `Force portrait orientation` | Adds an option to keep the app in portrait orientation when the device is rotated. | 9.50.51 ~ 8.12.54 |
| `Glass menus` | Adds an optional frosted glass effect to menus on Android 12 and newer when the device supports window blur. | 9.50.51 ~ 8.12.54 |
| `Glass player and navigation bar` | Adds independent glass styles for the miniplayer and navigation bar, with live previews. | 9.50.51 ~ 8.12.54 |
| `GmsCore support` | Allows the app to work without root by using a different package name when patched using a GmsCore instead of Google Play Services. | 9.50.51 ~ 8.12.54 |
| `Hide account components` | Adds options to hide components related to the account menu. | 9.50.51 ~ 8.12.54 |
| `Hide action bar components` | Adds options to hide action bar components and replace the offline download button with an external download button. | 9.50.51 ~ 8.12.54 |
| `Hide ads` | Adds options to hide ads. | 9.50.51 ~ 8.12.54 |
| `Hide layout components` | Adds options to hide general layout components. | 9.50.51 ~ 8.12.54 |
| `Hide overlay filter` | Adds an option to hide the dark overlay behind player flyout menus. | 9.50.51 ~ 8.12.54 |
| `Hide player overlay filter` | Adds an option to hide the dark overlay behind the player controls. | 9.50.51 ~ 8.12.54 |
| `Ignore audio focus` | Adds an option to play alongside other apps that play or record sound. | 9.50.51 ~ 8.12.54 |
| `Jam queue sharing` | Shares the host queue and playback controls through an authenticated Jam bridge. Mounted Music requires RVX Runtime and the official Jam Layer app. | 9.50.51 ~ 8.12.54 |
| `Media notification controls` | Adds options to disable the seekbar and previous/next buttons in the media notification and headphone controls. | 9.50.51 ~ 8.12.54 |
| `Navigation bar components` | Adds options to hide or change components related to the navigation bar. | 9.50.51 ~ 8.12.54 |
| `Network proxy` | Adds options to route supported network requests through an HTTP or HTTPS proxy. Including this patch may cause connectivity problems on certain devices. | 9.50.51 ~ 8.12.54 |
| `Patches update notice` | Notifies about newer fork patches and opens Manager to re-patch. Does not download APKs. | 9.50.51 ~ 8.12.54 |
| `Play albums songs` | Adds an option to play the song version of album tracks instead of music videos. | 9.50.51 ~ 8.12.54 |
| `Player components` | Adds options to hide or change components related to the player. | 9.50.51 ~ 8.12.54 |
| `Player view count` | Adds an option to show the view count of the song or video before the like button of the player. | 9.50.51 ~ 8.12.54 |
| `Playlist track tap action` | Adds an option to play only the tapped track of a playlist or album, or to add it to the queue, instead of replacing the queue with the whole playlist. | 9.50.51 ~ 8.12.54 |
| `PoToken provider` | Adds option to get PoToken using the built-in PoToken provider. | 9.50.51 ~ 8.12.54 |
| `Remove background playback restrictions` | Removes restrictions on background playback, including for kids videos. | 9.50.51 ~ 8.12.54 |
| `Remove viewer discretion dialog` | Adds an option to remove the dialog that appears when opening a video that has been age-restricted by accepting it automatically. This does not bypass the age restriction. | 9.50.51 ~ 8.12.54 |
| `Restore old style library shelf` | Adds an option to return the Library tab to the old style. | 9.50.51 ~ 8.12.54 |
| `Return YouTube Dislike` | Adds an option to show the dislike count of songs using the Return YouTube Dislike API. | 9.50.51 ~ 8.12.54 |
| `Return YouTube Username` | Adds an option to replace YouTube handles with usernames in comments using YouTube Data API v3. | 9.50.51 ~ 8.12.54 |
| `Sanitize sharing links` | Adds an option to sanitize sharing links by removing tracking query parameters. | 9.50.51 ~ 8.12.54 |
| `Save start time` | Adds an option to set a custom start time for each song, which is used whenever the song plays again. | 9.50.51 ~ 8.12.54 |
| `Scrobbling` | Adds options to add played tracks to Last.fm and ListenBrainz. | 9.50.51 ~ 8.12.54 |
| `Settings assistant` | Adds optional on-device AI to settings search using Gemini Nano or a downloadable model. | 9.50.51 ~ 8.12.54 |
| `Settings for YouTube Music` | Applies mandatory patches to implement ReVanced Extended settings into the application. | 9.50.51 ~ 8.12.54 |
| `Settings menu filter` | Adds an option to hide items on the standard YouTube Music settings screen by their visible name. | 9.50.51 ~ 8.12.54 |
| `Settings sections` | Organizes RVX settings into sections with dedicated screens. Exclude to keep the classic layout. | 9.50.51 ~ 8.12.54 |
| `Settings shortcut` | Adds an optional toolbar settings button. Tap for YouTube Music settings; hold for RVX settings. | 9.50.51 ~ 8.12.54 |
| `Share links of other music services` | Adds a button to the system share sheet of songs that copies the Spotify, Apple Music, Deezer or TIDAL link of the song. The title and artist are sent to Apple Music or Deezer to find their link, and to ListenBrainz to find the Spotify link. | 9.50.51 ~ 8.12.54 |
| `Skip silence` | Adds an option to automatically skip silent pauses in audio playback. | 9.50.51 ~ 8.12.54 |
| `Smart Shuffle` | Long press playlist-header Shuffle to mix suggested songs into shuffled playlist playback. Suggestions can be kept or dismissed from the queue. | 9.50.51 ~ 8.12.54 |
| `SponsorBlock` | Adds options to enable and configure SponsorBlock, which can skip undesired video segments, such as non-music sections. | 9.50.51 ~ 8.12.54 |
| `Spoof app version` | Adds options to spoof the YouTube Music client version. This can be used to restore old UI elements and features. | 9.50.51 ~ 8.12.54 |
| `Spoof app version for lyrics` | Adds options to spoof the YouTube Music client version. This can be used to restore old lyrics UI. | 9.50.51 ~ 8.12.54 |
| `Spoof video streams` | Adds options to spoof the client video streams to fix playback. | 9.50.51 ~ 8.12.54 |
| `Theme` | Adds an in-app appearance selector with light and dark presets. Includes dark splash color options. | 9.50.51 ~ 8.12.54 |
| `Third-party lyrics` | Adds an option to show synced lyrics with experience enhancement from 19+ providers in the lyrics panel. | 9.50.51 ~ 9.15.51 |
| `Track crossfade` | Adds a true dual-player crossfade between consecutive tracks. Requires YouTube Music 9.00 or newer; on older versions the patch is a no-op. | 9.50.51 ~ 8.12.54 |
| `Translate comments` | Adds an option to automatically translate comments. | 9.50.51 ~ 8.12.54 |
| `Translations for YouTube Music` | Add translations or remove string resources. | 9.50.51 ~ 8.12.54 |
| `Video effects` | Adds an option to change the colors of videos or add visual effects, such as black and white. This patch works with YouTube Music 9.15 and newer. | 9.50.51 ~ 8.12.54 |
| `Video playback` | Adds options to customize settings related to video playback, such as default video quality and playback speed. | 9.50.51 ~ 8.12.54 |
| `Visual preferences icons for YouTube Music` | Adds icons to specific preferences in the settings. | 9.50.51 ~ 8.12.54 |
| `Watch history` | Adds an option to change the domain of the watch history or check its status. | 9.50.51 ~ 8.12.54 |
</details>


