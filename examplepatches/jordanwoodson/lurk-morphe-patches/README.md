<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/readme-hero.png">
    <img src="assets/readme-hero-light.png" width="800" alt="Lurk">
  </picture>
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=jordanwoodson/lurk-morphe-patches&name=Lurk"><img src="https://img.shields.io/badge/Add_to_Morphe-39F8AE?style=for-the-badge&logo=android&logoColor=080D1B" alt="Add to Morphe"></a>
</p>

Lurk adds privacy, chat and playback controls to Twitch, Kick and Rumble on Android.

## Install

1. Install [Morphe Manager](https://morphe.software) 2.11.0 or later and tap **Add to Morphe** above.
2. Download the bundle for your app from APKMirror.

   | App | Tested variant |
   | --- | --- |
   | [Twitch 32.5.0](https://www.apkmirror.com/apk/twitch-interactive-inc/twitch/twitch-live-streaming-32-5-0-release/) | Android 9+, arm64-v8a / armeabi-v7a or Android 12L+, all four architectures |
   | [Kick 40.35.11](https://www.apkmirror.com/apk/kick-live-streaming/kick-live-streaming/kick-live-streaming-40-35-11-release/kick-live-streaming-40-35-11-2-android-apk-download/) | Android 7.0+, all four architectures, 160–640 dpi |
   | [Rumble 3.26.0](https://www.apkmirror.com/apk/rumble-inc/rumble/rumble-stream-watch-videos-3-26-0-release/) | Android 8.0+, all four architectures, 120–640 dpi |

3. Open the downloaded file in Manager, select your patches and install the patched app.

**Back up your signing key** in Manager under **Settings › System › Import & export › Signing key**.
Use the same key when patching an update to keep your app data.

## Lurk settings

Long-press the app icon and tap **Lurk settings** to configure the patches you installed.
You can also open **Lurk** from Twitch settings, Rumble’s **Settings › App info**, or Kick’s account menu with **Lurk in account menu** installed.
On a root mount install, use the in-app menu. Launcher shortcuts and icon switching require a regular install.
Lurk settings are in English, Spanish, French and Simplified Chinese and follow the app's language. **Advanced › Language** picks one. [Add a language](CONTRIBUTING.md#translations).

<details>
<summary>Screenshots</summary>

<p align="center">
  <img src="assets/screenshots/twitch-settings.png" width="240" alt="The Lurk settings screen in patched Twitch">
  <img src="assets/screenshots/kick-settings.png" width="240" alt="The Lurk settings screen in patched Kick">
  <img src="assets/screenshots/rumble-settings.png" width="240" alt="The Lurk settings screen in patched Rumble">
</p>

</details>

## Patches

<!-- PATCHES_START -->
<details>
<summary><img src="assets/kick-icon-round.webp" width="28" height="28" align="center" alt=""> <b>Kick</b> 40.35.11 · 57 patches</summary>

| Patch | What it does |
| --- | --- |
| App font | Changes the font and the emojis of the whole app, also to font files of your own. |
| Audio interruptions | Sets when other apps can pause playback. Phone calls still pause it. |
| Background audio | Keeps audio playing when you leave Kick and can turn off automatic picture-in-picture. |
| Black theme | Uses a black background in dark mode, with optional near-black cards and panels. Disables over-the-air JavaScript updates. |
| Block update prompts | Hides optional and required app update prompts. Disables over-the-air JavaScript updates. |
| Chat filters | Highlights mentions and words you choose. Hides messages by word or sender. |
| Chat font | Changes the font of chat messages. |
| Chat search | Filters messages in the current chat by word or username. |
| Chat text size | Changes chat text size and the space between messages. |
| Chat timestamps | Shows when each chat message was sent. |
| Clean share links | Removes tracking tags from shared Kick links. |
| Clone app | Choose a package name when patching to install a second copy with separate settings and sign-in. |
| Default playback speed | Sets the speed videos start at until you choose another in the player. |
| Default video quality | Caps automatic video quality, with a separate limit for mobile data. Disables over-the-air JavaScript updates. |
| Disable analytics | Blocks third-party analytics, player tracking and Google PAL requests. Device fingerprinting has a separate switch. |
| Disable autoplay | Turns off feed previews by default. Disables over-the-air JavaScript updates. |
| Disable low latency | Turns off low-latency playback to reduce buffering on weak connections. |
| Don't save searches | Stops Kick from saving new searches on this device. Disables over-the-air JavaScript updates. |
| Fill screen | Zooms video to fill the screen in landscape, cropping the edges. |
| Fix Back on Home | Lets Android's Back button or gesture leave Kick from Home. Disables over-the-air JavaScript updates. |
| Fix channel links | Opens links to channels whose name has the same character four times in a row. Disables over-the-air JavaScript updates. |
| Fix chat replay | Makes chat replay follow a recorded stream as it plays. Disables over-the-air JavaScript updates. |
| Force landscape | Opens streams and videos in landscape and turns back when you leave. Disables over-the-air JavaScript updates. |
| Google sign-in | Lets you sign in with Google in the patched app through MicroG RE, if it is installed. |
| Guest chat | Opens read-only guest chat while you stay signed in. Disables over-the-air JavaScript updates. |
| Hide Clips | Hides Clips tabs and the popular clips row on channels. Disables over-the-air JavaScript updates. |
| Hide Home sections | Hides the featured carousel, recommended streams or categories on Home. Disables over-the-air JavaScript updates. |
| Hide KICKs tipping | Hides the gift shop, KICKs purchase button and tipping prompts. Disables over-the-air JavaScript updates. |
| Hide chat highlights | Hides selected chat extras, including pins, polls, goals, gift notices and banners. Disables over-the-air JavaScript updates. |
| Hide mature content warning | Dismisses the mature content prompt for signed-out viewers. Regional age checks still apply. Disables over-the-air JavaScript updates. |
| Hide rating prompt | Stops Kick from asking you to rate the app. Disables over-the-air JavaScript updates. |
| Hide streams | Leaves streams and videos out of lists by channel, category or words in the title. Off until you turn it on. |
| Hide subscription upsells | Hides Subscribe, Gift a Sub and gift subscription prompts. Disables over-the-air JavaScript updates. |
| Hold for 2x speed | Plays a video or clip at twice the speed while a finger is held on it. |
| Keep the chosen quality | Plays the quality you pick in the player instead of anything up to it, also in the next streams. Disables over-the-air JavaScript updates. |
| Lurk icon | Adds the Lurk launcher icon. Choose Lurk or the original icon in settings. |
| Lurk in account menu | Adds a link to Lurk settings in the signed-in account menu. Disables over-the-air JavaScript updates. |
| Mute live ads | Mutes and covers live ads when the player detects a break. Experimental. |
| No automatic feed refresh | Keeps Kick's lists as you left them when you come back to the app. Disables over-the-air JavaScript updates. |
| Player gestures | Swipe up or down in landscape to adjust brightness on the left and volume on the right. |
| Reconnect after an outage | Keeps a stream or video open while the network is gone and plays on when it returns. |
| Refresh stream | Hold the video to reload a stream or resume a recording at the same spot. |
| Remember playback speed | Keeps your last playback speed across videos and app restarts. |
| Remove tracking permissions | Removes advertising ID, ad attribution and install referrer permissions when patching. |
| Rename app | Sets the name shown in the launcher and Android settings when you patch the app. |
| Show deleted messages | Keeps moderated chat messages visible with labels for deletions, timeouts and bans. |
| Show exact counts | Shows full viewer and follower counts. |
| Show video stats | Shows bitrate, buffering, dropped frames and live delay over the video. |
| Skip VOD ad sessions | Plays recorded streams from their original video URL. Experimental. Disables over-the-air JavaScript updates. |
| Skip interval | Sets how many seconds the rewind and forward buttons skip. Disables over-the-air JavaScript updates. |
| Sleep timer | Pauses playback after a set time, counted from when playback starts or resumes. |
| Startup tab | Opens Kick on Home, Browse or Following. |
| Stop host redirects | Stops Kick from switching streams automatically when a channel hosts another. Disables over-the-air JavaScript updates. |
| System navigation bar | Makes the strip behind Android's navigation buttons transparent or black translucent. |
| Tabletop mode | Keeps the player above the fold and chat below it on a half-open foldable. |
| Third-party badges | Shows 7TV badges beside chatters' names. 7TV receives the channel owner's ID. |
| Third-party emotes | Adds 7TV emotes to chat, the picker and autocomplete. 7TV receives the channel owner's ID. Disables over-the-air JavaScript updates. |

</details>

<details>
<summary><img src="patches/src/main/resources/rumble/icon/mipmap-xxxhdpi/ic_launcher_round.webp" width="28" height="28" align="center" alt=""> <b>Rumble</b> 3.26.0 · 51 patches</summary>

| Patch | What it does |
| --- | --- |
| App font | Changes the font and the emojis of the whole app, also to font files of your own. |
| Audio interruptions | Sets when other apps can pause playback. Phone calls still pause it. |
| Background audio | Makes audio-only playback the default when you leave Rumble. |
| Black theme | Makes cards, search fields and the bottom bar black or near-black in dark mode. |
| Black video bars | Makes the space around a video black instead of dark blue. |
| Block ads | Blocks video and feed ads, filters boosted videos and stops ad impression and click reports. |
| Block update prompts | Hides optional and required app update prompts. |
| Chat filters | Highlights mentions and words you choose. Hides messages by word or sender. |
| Chat timestamps | Shows when each chat message was sent. |
| Clean share links | Removes everything after the question mark in shared Rumble links. |
| Clone app | Choose a package name when patching to install a second copy with separate settings and sign-in. |
| Default playback speed | Sets the speed videos start at until you choose another in the player. |
| Default video quality | Starts videos at your preferred quality or the closest available. Live streams and mobile data have separate settings. |
| Disable analytics | Blocks Rumble's click, search and playback reports. Watch history may stop updating unless you allow watch progress. |
| Disable autoplay | Turns off automatic next-video playback and muted feed previews by default. |
| Disable tracking SDKs | Disables Firebase analytics and performance reporting and restricts Facebook tracking when patching. |
| Don't save searches | Stops saving searches on this device and hides earlier searches. |
| Fill screen | Zooms video to fill the screen in landscape, cropping the edges. |
| Force landscape | Opens streams and videos in landscape full screen on a phone. |
| Guest chat | Opens read-only guest chat while you stay signed in. |
| Hide Create tab | Removes the camera and upload button from the bottom bar. |
| Hide Home sections | Hides categories, creators, playlists or Home sections you name. |
| Hide Join and Shop buttons | Hides the Join and Shop buttons on channels and videos. |
| Hide Premium upsells | Hides Premium offers on videos, feeds, the account screen and in chat. |
| Hide Shorts | Hides Shorts in navigation, feeds, channels and search. Shared Shorts links still open. |
| Hide chat clutter | Hides selected pins, raids, gifts, sponsor messages and badges, or the whole live chat. |
| Hide comments and related videos | Hides comments, related videos or both on video pages. |
| Hide cookie notice | Hides the consent prompt and keeps consent-based trackers off, even after earlier consent. |
| Hide premium-only videos | Filters out Premium videos you cannot watch from Home, search, categories and related videos. |
| Hide streams | Leaves streams and videos out of lists by channel, category or words in the title. Off until you turn it on. |
| Hide tipping and Rants | Hides tipping buttons, paid chat controls and Rumble Wallet payments. |
| Hold for 2x speed | Plays a video at twice the speed while a finger is held on it. |
| Keep screen on while paused | Keeps the screen awake while a video is paused. |
| Local Premium features | Skips ads and Premium offers after sign-in. Premium-only videos still require a subscription. |
| Lurk icon | Adds the Lurk launcher icon. Choose Lurk or the original icon in settings. |
| My Feed list view | Can show My Feed as a list of small thumbnails with the titles beside them. |
| Player gestures | Swipe up or down in landscape to adjust brightness on the left and volume on the right. |
| Refresh stream | Tap the error screen to retry a failed stream or resume a video at the same spot. |
| Remember playback speed | Keeps your last playback speed across videos and app restarts. |
| Remote control | Controls playback with a TV remote, gamepad or keyboard. |
| Remove tracking permissions | Removes advertising ID, ad measurement, install referrer and phone state permissions when patching. |
| Rename app | Sets the name shown in the launcher and Android settings when you patch the app. |
| Resume videos when signed out | Resumes videos from the position saved on this device while signed out. |
| Show deleted messages | Keeps the text of removed or muted messages visible in live chat. |
| Show exact counts | Shows full view, like, comment, follower and live viewer counts. |
| Show video stats | Shows bitrate, buffering, dropped frames, resolution and live delay over the video. |
| Skip interval | Sets how many seconds the rewind and forward buttons skip. |
| Sleep timer | Pauses playback after a set time, counted from when playback starts or resumes. |
| Startup tab | Opens Rumble on Home or My Feed. |
| Tabletop mode | Keeps the player above the fold and chat below it on a half-open foldable. |
| Video info while paused | Shows the title, channel and progress when you pause with a TV remote or a mouse. |

</details>

<details>
<summary><img src="assets/twitch-icon-round.webp" width="28" height="28" align="center" alt=""> <b>Twitch</b> 32.5.0 · 81 patches</summary>

| Patch | What it does |
| --- | --- |
| App font | Changes the font and the emojis of the whole app, also to font files of your own. |
| Audio button in picture-in-picture | Adds a button to the picture-in-picture window that closes it and keeps the audio playing. |
| Audio interruptions | Sets when other apps can pause playback. Phone calls still pause it. |
| Auto-claim Drops | Claims ready Drops from channel notifications and sends the watch time needed to earn them. |
| Auto-claim channel points | Claims bonus channel points when the chest appears in chat and sends the watch time needed to earn them. |
| Avoid stitched ads | Plays an ad-free stream at up to 360p during live ad breaks when one is available. |
| Background audio | Makes audio continue by default when you leave a stream or video. |
| Black theme | Uses black backgrounds on native screens in dark mode. |
| Block client ads | Declines ads that Twitch checks for in the native player. |
| Block display ads | Blocks requests for display, audio and feed ads, ad pods and brand surveys. |
| Block update prompts | Hides optional and required app update prompts. |
| Chat appearance | Adjusts text, emote and badge sizes, message spacing, row colors and the landscape chat panel. |
| Chat filters | Highlights mentions, words, users or roles you choose. Hides messages by word or sender. |
| Chat overlay | Scrolls live chat across the video in the native landscape player. |
| Chat timestamps | Shows when each chat message was sent. |
| Clean share links | Removes tracking tags from shared Twitch links and copied share text. |
| Clone app | Choose a package name when patching to install a second copy with separate settings and sign-in. |
| Compact chat | Hides badges and shows emotes as text in native chat. |
| Compact stream info | Moves the channel buttons beside the stream title in landscape and can hide the category. |
| Default playback speed | Sets the speed past broadcasts start at. |
| Default video quality | Sets the starting video quality, with a separate choice for mobile data. Saved player choices take priority. |
| Disable analytics | Blocks app analytics, crash reports and several trackers. Watch-time reporting stays on by default. |
| Disable autoplay | Stops recommended videos and feed clips from playing automatically and turns off feed previews by default. |
| Disable low latency | Turns off low-latency playback to reduce buffering on weak connections. |
| Don't save searches | Stops saving searches on this device and hides earlier searches. |
| Double tap to seek | Double tap the left or right side of a past broadcast to skip back or forward. |
| Download clips | Saves clips as MP4 files in Downloads/Twitch from the clip menu. |
| Emote and badge info | Tap an emote or badge in native chat to see its image, name and source. |
| Fill screen | Zooms video to fill the screen in landscape, cropping the edges. |
| Fix notifications | Restores push notification registration in the patched app. |
| Fix startup hangs | Opens Twitch after five seconds if its startup link check hangs, or Home after 16 seconds for a twitch.app.link link. |
| Fix web page errors | Keeps in-app pages open when a third-party request fails a certificate check. The request stays blocked. |
| Force ExoPlayer | Uses ExoPlayer for supported streams and videos in the native player. |
| Force landscape | Opens streams and videos in landscape and restores the previous orientation when you leave. |
| Google sign-in | Lets you sign in with Google in the patched app through MicroG RE, if it is installed. |
| Guest chat | Opens read-only guest chat while you stay signed in. |
| Hide Bits tipping | Hides Bits purchase buttons and cheering controls in chat. |
| Hide Clips | Hides Clips tabs and shelves on Home and channel pages. |
| Hide Home sections | Hides selected sections on Home, Following and Live, or the entire Live tab. |
| Hide Home's tab row | Hides the Following, Live and Clips tabs at the top of Home, always or when only one is left. |
| Hide chat header and input | Hides the chat header in landscape and the message box in the orientations you choose. |
| Hide chat highlights | Hides selected chat extras, including Hype Trains, leaderboards, gift banners and watch streaks. |
| Hide content label | Hides the audience label at the top of the player. |
| Hide cookie notice | Hides the cookie prompt without accepting it. |
| Hide follow and notification buttons | Can hide the Follow, Following and notification buttons under the player. |
| Hide mature content warning | Dismisses the mature content prompt on streams, videos and clips. |
| Hide player buttons | Hides selected player controls for clips, casting, sharing and chat mode. |
| Hide shared chat label | Hides the button under the player that says which channels share the chat. |
| Hide streams | Leaves streams and videos out of lists by channel, category or words in the title. Off until you turn it on. |
| Hide subscription upsells | Hides Subscribe, Gift a Sub, upgrade and Turbo offers. |
| Highlight first-time chatters | Highlights each person's first message in a channel's native live chat. |
| Hold backspace | Hold backspace in the emote picker to keep deleting characters, or delete a whole emote with one tap. |
| Hold for 2x speed | Plays a video or clip at twice the speed while a finger is held on it. |
| Keep Drops banner | Keeps the Drops banner above chat while you watch an eligible channel. |
| Latency badge | Shows the live delay on the player. Tap the badge to jump back to live. |
| Lurk icon | Adds the Lurk launcher icon. Choose Lurk or the original icon in settings. |
| Mute live ads | Mutes the sound and covers the video until a live ad break ends. |
| Navigation bar | Moves the navigation bar to the top or hides its labels and selected buttons. |
| No automatic feed refresh | Keeps Twitch's Home and Browse as you left them when you come back to the app. |
| No automatic picture-in-picture | Keeps Twitch from opening the floating video when you leave the app while watching. |
| Player gestures | Adds landscape swipes for brightness and volume and sets the rewind and forward intervals. |
| Playlist proxy | Sends live playlist requests to your proxy. It receives your signed playback token unless the URL uses {channel}. |
| Refresh stream | Hold the video or settings gear to reload a stream or resume a video at the same spot. |
| Reload chat history | Loads recent messages again each time a chat opens, so an offline channel's chat stays complete. |
| Remember playback speed | Starts past broadcasts at the speed you last picked, also after an app restart. |
| Remove tracking permissions | Removes the advertising ID and Google Play install referrer permissions when patching. |
| Rename app | Sets the name shown in the launcher and Android settings when you patch the app. |
| Show deleted messages | Keeps moderated messages visible with a strikethrough and can preserve chat after a moderator clears it. |
| Show exact counts | Shows full viewer and follower counts on native screens. |
| Show video stats | Shows bitrate, buffering, dropped frames and live delay in the native player. |
| Sleep timer | Pauses playback after a set time, counted from when playback starts or resumes. |
| Startup tab | Opens Twitch on Home, Browse, Following or Activity. |
| Stop raid redirects | Stops Twitch from switching channels by itself when a channel raids another. |
| Tablet layout | Uses the tablet layout on phones, with side-by-side chat and a navigation rail in landscape. |
| Tabletop mode | Keeps the player above the fold and chat below it on a half-open foldable. |
| Third-party badges | Shows FrankerFaceZ, Chatterino and 7TV badges, and 7TV name paints. Optional pronoun lookups send chatters' names to pronouns.alejo.io. |
| Third-party emotes | Adds 7TV, BetterTTV and FrankerFaceZ emotes to chat and the picker. Enabled providers receive the channel ID. |
| Use native player | Opens live channels in Twitch's native player. |
| Use the camera cutout area | Lets video use the strip beside the camera in landscape. |
| VOD chapters | Adds a Chapters button to jump between games and categories in a recorded stream. |
| Watch without signing in | Skips the login screen so you can watch streams and read chat as a guest. |

</details>

<!-- PATCHES_END -->

## Help

**Signing in with Google fails in Twitch or Kick:** Google ties that sign-in to the app's own signing key, and patching signs the app with yours.
Install [MicroG RE](https://github.com/MorpheApp/MicroG-RE), which **Google sign-in** then uses, or sign in with your username, email address or handle.
More about signing in to [Twitch](docs/twitch.md#sign-in) and [Kick](docs/kick.md#sign-in).

For ad coverage, privacy and sign-in details, see the [Twitch](docs/twitch.md), [Kick](docs/kick.md) and [Rumble](docs/rumble.md) notes.
Use **Report a problem** in Lurk settings to [file a bug](https://github.com/jordanwoodson/lurk-morphe-patches/issues/new?template=bug_report.yml).

[Releases](https://github.com/jordanwoodson/lurk-morphe-patches/releases) · [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md) · [GPL-3.0 license](LICENSE) · [NOTICE](NOTICE)
