# Overhypedcat Twitch Patches

Patches for the Twitch Android app, applied with [Morphe](https://morphe.software). They block ads, take the
music a streamer plays out of the sound, unlock qualities Twitch offers only in some countries, and add a screen
lock and a few player options.

## Features

- **Ad blocker.** Live streams play without the ads Twitch stitches into them, and the main page shows no banner
  or feed ads. While an ad is being skipped, a small label on the video says so ("Blocking ads (480p)" while the
  stream comes from an ad-free source, until the ad is past at the live edge; "Ad blocked" when an ad the app plays
  itself is stopped). When no ad-free
  source exists, the ad is served empty and the stream holds on its last picture, silent, until the ad is over; the label
  says so with the time left ("No ad-free feed found, ad ends in 1:23"), counting down only. Nothing covers the
  player: its controls stay usable. The Options count the ad breaks blocked since install.
- **Song removal.** Switched on per channel, it takes recorded songs out of the stream's sound while the
  streamer's voice and the game stay. A pill beside the viewer count shows what it is doing ("Listening",
  "Removing song", "Retrying 6 s") or what went wrong. Songs heard before are recognised again without a new
  download.
- **Ear condom.** Turns the stream's sound down wherever it gets louder than a limit you set (-20 dB by default),
  and back up once it is quieter. It works with song removal or on its own, on every stream. While it is on, a
  graph above its limit slider shows the last 8 seconds of the stream's loudness, the limit across it and, in purple,
  what went over it.
- **Quality unlock.** Plays streams in the higher qualities (such as 1440p) that Twitch offers only in some
  countries, through your own WireGuard VPN server. Only the streams that gain a quality go through it, and an
  unlocked stream keeps its quality through player reloads and ad breaks. Switched on, it asks for the stream on
  screen through the VPN while it plays on, and loads it again when that offers more, so the higher qualities come
  without reopening it; switched off, an unlocked stream on screen is loaded again with Twitch's own qualities. A stream tapped right after Twitch starts, which goes on from its
  preview, is loaded again once by itself when it has a higher quality to gain. When a VPN server is too slow for the stream and it keeps running out
  of video, the stream moves to your next server without a reload; with no other server fast enough, it plays
  Twitch's own qualities and the unlock tries again 10 minutes later.
- **Highest quality.** Every stream starts at its highest quality instead of Auto; a quality picked by hand
  afterwards stays.
- **Screen lock.** In full screen, a padlock in the player's controls hides them at once and ignores touches until
  the screen is tapped three times. The screen stays horizontal while locked.
- **Switches and settings.** Each feature is switched in the video player's Options, under **Patches**, in every
  layout; a line under each switch says what it is doing right now, or what went wrong. The app's Settings get a **Patch settings** group with
  the VPN servers, Interface, Behaviour and Debug mode.
- **Interface.** Switches, all off until switched on, that hide the stories on Home, the banners above chat (top
  gifters, hype train, predictions, polls, the pinned message), the gift and subscribe buttons over the video in full
  screen with chat open, on-screen celebrations and message effects, and the "Changed to No Chat" message a double
  tap on the stream gives as it switches chat's layout. Each switch says what it does under its name.
- **Behaviour.** Two switches, off until switched on: the app opens on Home's Following tab, and a stream you open
  starts horizontal, in full screen (turned back upright, it stays upright until it is opened again).
- **Steady Home lists.** A list on Home scrolled right after the app starts no longer jumps back to its top.
- **Debug mode.** Shows what the patches do in a movable, foldable window and writes everything, including the
  video player's connections, the video's state and the phone's load, to
  `Downloads/TwitchMorphed-log-<date>.txt` for problem reports. Access tokens are removed from the log. It stays on
  while the app runs, in the background too, and is off again once the app has been closed or stopped by Android,
  which the app says when it next starts.

<!-- PATCHES_START EXPANDED -->
> **[v4.11.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/releases/tag/v4.11.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;9 patches total
<details open>
<summary>Twitch&nbsp;&nbsp;•&nbsp;&nbsp;9 patches</summary>
<br>

**Package name:** `tv.twitch.android.app`

**Supported versions:**

| 31.8.0 | 32.4.0 |
| :---: | :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| [Block ad servers](#block-ad-servers) | Blocks Twitch's banner, display and feed ads (edge.ads.twitch.tv) and its tracking servers inside the app. |  |
| [Block client-side ads](#block-client-side-ads) | Makes the app treat every ad eligibility check like a Turbo viewer, so it never starts the ads it plays itself (a black screen while their ad server is blocked). |  |
| [Block stream ads](#block-stream-ads) | Replaces ad-laden live playlists with ad-free ones from other player types, and serves the ad empty when no clean playlist exists, so the stream holds its last picture. |  |
| [Highest quality](#highest-quality) | Adds a Highest quality switch to the video player's Options: with it on, every stream starts at its highest quality instead of Auto. A quality chosen afterwards stays as chosen. |  |
| [Interface](#interface) | Adds an Interface row to Patch settings with switches, all off until switched on, that hide the stories on Home, the banners above chat (top gifters, hype train, predictions, polls, the pinned message), the gift and subscribe buttons beside full screen chat, on-screen celebrations, and the message that names chat's layout when a double tap switches it. Adds a Behaviour row with switches, off until switched on, that open the app on Home's Following tab and open streams in full screen. Home's lists no longer jump back up when scrolled right after the app starts. |  |
| [Patch settings](#patch-settings) | Adds a Patch settings group to the app's Settings (VPN servers for the quality unlock, and Debug mode: a live log window and a log file in Downloads), and the patches' switches to the video player's Options. |  |
| [Patch switches in the vertical view](#patch-switches-in-the-vertical-view) | Adds a Patches row to the video player's Options in the vertical view, which opens the patches' switches (the vertical view's Options can't hold them itself). |  |
| [Quality unlock](#quality-unlock) | Unlocks the higher qualities (1440p) Twitch offers only in some countries: a stream's playlist is also asked for through your WireGuard VPN server, and when it offers more, that stream plays through the VPN. Nothing else in the app uses it. Servers are added in Settings, Patch settings. |  |
| [Song removal](#song-removal) | Takes the songs a streamer plays out of the stream's sound (Shazam names the song, its clean copy comes from YouTube, and it is subtracted live), and adds the Ear condom, a limit on how loud the stream's sound gets. Both are switched in the video player's Options. |  |

</details>

<!-- PATCHES_END -->

## How it works

The patches are Morphe bytecode patches written in Kotlin (`patches/`). They insert calls into Twitch's own code;
the work those calls do is a Java extension (`extensions/twitch/`) that is bundled into the patched app. Twitch's
video player is Amazon IVS, whose classes the extension compiles against through stubs (`extensions/twitch/stub/`).

- **Ad blocker.** The IVS player's HTTP client is wrapped, so every HLS playlist passes through the extension.
  Playlists with stitched ads are replaced with the same stream requested as another player type that has no ad,
  stitched together with continuous segment numbering. A backup counts as ad-free only with no ad segments and no ad
  announced in it. With none, the ad's segments stay in the playlist without its ad tags and prefetch line, and the
  player's request for each is answered with an empty MP4 (vaft's blank) instead of the ad: the player holds its last
  picture while the search goes on every 4 s. The player is never restarted at a break's end.
  The label's count is the first ad's start plus the whole break's POD-FILLED-DURATION (other DATERANGE durations
  when that is missing), by the clock; it only goes down: a new count is taken only when over 3 s shorter. Among equal backup qualities, one in the player's own codec (H.264,
  HEVC, AV1) is preferred. The other player types are asked as Twitch's Android app
  with the viewer's login (asked again logged out when Twitch refuses the login), as its iOS app, as the website, and three Android types logged out as a device of their
  own, and the website's picture-by-picture player; their playlist lists are asked for 4 s after a stream starts
  playing and after each break, ahead of its breaks (a token asked inside a break brings a pre-roll of its own), asked
  again 30 s after a failure and renewed after 10 minutes, outside breaks. Debug mode logs what Twitch made of each token ask (logged in, its
  ad flags), never the login itself.
  Stream previews are left alone. One that goes on as the stream watched (Twitch plays the channel it preloaded for
  Home in the preview's own player) is taken over once it plays with sound, by song removal too, without a reload.
  Playlists without ads are handed on as Twitch sent them. Ad and tracking servers are refused in the app's DNS
  lookup, and the app's own ad eligibility check is made to answer as for a Turbo viewer.
- **Song removal.** The audio renderer is hooked. Shazam identifies the song, a clean copy is downloaded from
  YouTube and decoded (Opus in the app with Concentus, a Java port of libopus, in up to four parts at once; AAC
  with Android's decoder), aligned with the stream by cross-correlation of reduced spectra, and subtracted live by an
  adaptive per-frequency filter (2048-point FFT frames). The copy follows the stream's speed (a windowed-sinc
  resampler steered by the measured gap), and an ear that stops cancelling is reset. A copy that isn't the version
  playing (both ears finding it near silent in the stream for 3 s, or under 2 dB taken out for 15 s) is swapped for
  the next one, and sound effects Shazam names (applause, a horn) are not treated as songs. The sound is delayed a
  fraction of a second for the filter, and the picture is kept in step.
- **Ear condom.** A limiter at the end of the same audio hook: the RMS of a 10 ms window (with the player's volume
  counted in) against the limit, 5 ms look-ahead, 1.5 ms attack, 0.1 s hold, 0.2 s release. It reports the loudest
  level 20 times a second, only for the stream being heard; the graph draws them and shows a pause as silence.
- **Quality unlock.** A user-space WireGuard client (Curve25519, ChaCha20-Poly1305, BLAKE2s) with its own TCP/IP
  and TLS stack runs inside the app, so no Android VPN permission is used. Host names are looked up for the
  VPN's place, as a name's addresses differ by place and one given for the phone's can refuse a connection that comes
  from the VPN's: over HTTPS through the tunnel at 1.1.1.1, then 8.8.8.8, then of the config's DNS server through the
  tunnel, and last of the phone's own DNS. Each is waited for 2 s at most and left behind after that; one that
  failed with its whole 2 s is left out for a minute. An answer asked through the tunnel is kept for that server as
  long as it holds (30 s to 10 minutes), the phone's for its tunnel only (a minute). Every address of a name is tried
  until one connects, one that failed is tried last from then on, and once all of them failed the name is asked
  anew. Each tunnel keeps TLS sessions of its own, apart from the app's. A stream's master playlist (its list of
  qualities) is also asked for through the tunnel; when it offers more, that stream's requests go through it, and
  the ad blocker asks for that stream's ad-free copies through it too. A stream that gained nothing is asked again
  after 5 minutes (1 minute after a failure). Switching it on first asks for the watched stream through the tunnel
  while it plays (up to 15 s, against 8 s when a stream starts), and only when that offers more loads it again through
  IVS's own load, which then gets that playlist at once; with its own address while its token has a minute left, else
  with a new token of the same player type. A
  stream tapped on Home can go on in its preview's player; it is loaded with a new token of the app's own player.
  With the unlock already on, such a stream is asked for through the tunnel while it plays, and loaded again only when
  that offers more.
  Twice a second the player's state is read: 5 s of buffering within 30 s, after it played and outside an ad break,
  marks the server slow for 10 minutes (unless the playlist itself got nothing new for 2 s or more: the streamer's
  side stalled). The next server is connected beside the slow one, checked to offer the same qualities, and swapped
  in; the stream's playlists and video load through any server, so the player carries on. A move is not blamed on the
  next server for 30 s.
- **Player UI.** The screen lock, song pill and switches are added as views into Twitch's React Native and native
  player controls, found by their test ids and resource ids. They follow the controls on every frame.
- **Interface.** A short script runs before Twitch's React Native script and wraps React's element creation, so an
  element whose test id is switched off is never made and leaves no gap; the chat layout message is left out by its
  text, as an element and as a ToastAndroid toast, together with the snackbar it sits in (drawn right after it;
  other snackbars stay). Closing the Interface page after a change
  restarts React Native's screens with the new script. The gift and subscribe buttons beside full screen chat are
  their own element of that layout.
- **Behaviour.** The Following tab is tapped once a start. A stream's screen is told from the mini player by its
  height; once it opens, Twitch has let go of its upright hold and the first picture shows, the function behind the player's rotate button is
  called, so turning back, leaving and auto-rotate work as after that button.
- **Steady Home lists.** For a while after a list on Home got its content, Twitch's script answers each scroll with
  a jump to the top. Such a jump (not animated) is dropped while the list is moving.

## Requirements

To use:

1. Morphe 2.6.0 or newer, from [morphe.software](https://morphe.software).
2. This patch source: https://morphe.software/add-source?github=Overhypedcat/overhypedcat-twitch-patches
3. Twitch 32.4.0 (31.8.0 also works). Uninstall the Play Store version, patch Twitch in Morphe and install the result.
4. For the quality unlock: a WireGuard config (`.conf`) from a VPN provider in a country that gets the higher
   qualities, added under Settings, Patch settings, VPN servers.
5. Song removal needs a connection to Shazam and YouTube.

To build from a clone: JDK 21, the Android SDK, and `GITHUB_ACTOR`/`GITHUB_TOKEN` with `read:packages`.

- Tests: `gradlew :extensions:twitch:testDebugUnitTest :patches:test`
- Patch bundle: `gradlew buildAndroid` (run it last: the test task rebuilds the bundle without the Android code
  Morphe needs). The result is `patches/build/libs/patches-<version>.mpp`.

## Notes

- Supported Twitch versions: 32.4.0 (Android 12 and newer) and 31.8.0 (Android 9 and newer).
- Song removal and the Ear condom work on streams with 48 kHz sound, and only removes recorded versions of songs (a live version or
  cover has no matching copy on YouTube).
- Failures are shown on screen with their reason. The ad blocker's are shown as they happen on the line under its
  switch in the player's Options, with a code, until another stream is opened:

  | Code | Meaning |
  | --- | --- |
  | E1 | Ad markers the ad blocker does not know: ads may play (needs an update) |
  | E2 | No ad-free stream could be requested (Twitch refused or the network failed): ads are served empty and the stream holds instead |
  | E3 | Playlist processing failed: ads may play |
  | E4 | A live playlist address the ad blocker does not know: ads may play (needs an update) |
  | E5 | The app's own ad check changed: those ads may play (needs an update) |
  | E7 | The ad label could not be shown: ads are still blocked |

- To test the ad blocker when Twitch serves no ads, `adb shell setprop debug.twitchmorphed.fake_ad 3` makes the
  newest 3 segments of the watched stream look like a stitched ad; `0` ends it.
- Commits to `dev` publish pre-releases and commits to `main` publish releases
  ([conventional commits](https://www.conventionalcommits.org)).
