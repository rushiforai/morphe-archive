# Changelog

## 1.7.0 (2026-12-30)

### New Features

- **Settings:** Add, remove and reorder Favorites. Browse shorter groups under All settings, tap the info icon for details or search by name. On foldables, opening the phone keeps your place and the preview stays open or closed as you left it.
- **Player controls:** Choose which tools appear beside chat. In the hold menu, arrange up to five tools independently of your pins. Hold the lower middle of the video and slide to a tool. Pause on Speed before dragging sideways to adjust it.
- **Playback speed:** Tap a preset or adjust by 0.25×. On a delayed live stream, Catch up plays at 1.5× and returns to normal speed without skipping ahead.
- **ViolaTV theme:** The player, chat, settings and bottom navigation share rounded controls and a clearer selection highlight. The quality list opens below its button. Captions and translation have separate controls.
- **Custom fonts and emoji:** Pick separate TTF files for text and emoji on Home, Browse, chat, danmaku and ViolaTV settings. You can reset either one independently. Both files stay on your device and are excluded from backups.

### Bug Fixes

- **AMOLED:** Chat now matches the black background around the message box in dark mode, even with stream tinting on.
- **Live playback:** Opening a stream can reuse its playing preview. When two video qualities load during a break, they can share a backup session. Each checks for live video before switching back. Ads can still interrupt playback when no live feed is available.
- **Stream switching:** When a backup stream delivers its last live segment and the first ads together, ViolaTV starts looking for another source while that segment plays. The player now gets a single transition marker when Twitch and ViolaTV mark the same switch.
- **Ad cover:** Repeated cues from the player no longer uncover ads early when you open a stream or change quality.
- **Startup:** Older Twitch builds can get past the splash screen if a link service stops responding. The supported versions remain 32.4.0 and 32.5.0.
- **Live captions:** Captions follow the current stream after a reconnect. Late translations keep their place in history and no longer replace newer lines. A failed model download leaves the previous model intact.
- **Chat:** Reactions stay visible when you exclude them from danmaku. New viewer notes use the account ID when available, so they follow the viewer through a name change.
- **FrankerFaceZ and Chatterino badges:** A chat message without a sender ID keeps its Twitch badges and no longer disables extra badges on later messages.
- **Backups and alerts:** A failed save shows an error. A failed import leaves your settings intact. Alerts can resume after the notification limit resets.

## 1.6.1 (2026-12-20)

### New Features

- **Ad-free proxy status and server picker:** Added a server status card under the ad-free proxy setting to check live response times, see each preset's usual reliability and past results on your device, and open PerfProd's public uptime history. Unreachable servers are locked against accidental selection (distinguishing temporary outages from PerfProd North America's long-term outage, now moved to the bottom as not recommended) and fail over automatically to a working preset.

### Bug Fixes

- **Stream opening and live captions:** Fixed live streams occasionally getting stuck on a black screen with an empty chat and placeholder title until reopened. Background stream preloads no longer play hidden audio when opening the Android player, and live captions now transcribe only the stream on screen.
- **Ad-free proxy and mid-roll reliability:** Switched to the selected proxy faster when an ad break starts and kept ad-free playback steadier across repeated mid-roll breaks. Custom proxy URLs now also accept relative and subdomain playlist addresses.
- **Stream ad cover and picture in picture:** Muted and covered ads right away when opening preloaded streams in Twitch's newer player, and hid watch-streak pop-up banners while in picture in picture.

## 1.6.0 (2026-12-20)

### New Features

- **Live captions and caption history:** Added "Caption history" to the player menu to view, copy, or clear recent lines and their translations. On-device captions now skip silence and music, pause as soon as the screen turns off or the app goes to the background, and update less often when the phone gets warm, using less memory and battery.
- **Player controls, audio-only, and media notification:** Added an "Audio only" switch to the player menu, and you can now pin "Audio only" and "Live captions" beside the chat message box. From the player menu, you can reset saved volume and speed for the current channel or exclude it from per-channel memory. Android's media notification uses a dark gradient based on the channel's icon color, keeps the icon sharp, and drops Twitch's all-caps category prefix (this styling can be turned off in Player settings).
- **Simpler settings, battery prompt, and masked keys:** ViolaTV Settings now includes a short summary per feature (tap `ⓘ` for details), an "On only" filter, search that lists title matches first, and pinned live previews on Player, Chat, Danmaku, and Appearance pages (shown side by side on wide screens). The Notifications check at the top of ViolaTV Settings opens Android's prompt to allow unrestricted battery usage in one tap. API keys and custom proxy URLs are masked in settings (with a Show/Hide toggle) and excluded from exported backups. A DeepL key entered in one translation feature is also shared across the others.

### Bug Fixes

- **Playback smoothness, translation cache, and stream ads:** Reduced frame drops on 120 Hz screens when captions, danmaku translation, or third-party emotes are enabled, and shared recent translations between chat and danmaku so the same line isn't translated twice. Fixed mid-stream audio and side-banner ads still being blocked on channels in your support list. Cloud caption connections also check certificate hostnames strictly.

## 1.5.3 (2026-12-19)

### New Features

- **Faster ad avoidance and automatic quality recovery:** Check ad-free stream sources at the same time instead of one by one, without sending Android device details on fallback requests. If a lower-resolution stream takes over first to skip an ad right away, playback switches up to full quality automatically during the break as soon as a full-resolution stream is ready.
- **Audio and side-banner ads over live streams:** Block audio ads and shrunk-video banner ads that play over live streams while "Cover ads in the stream" is on, except on channels you support.

### Bug Fixes

- **Stream ads:** Fixed ads still showing up right after opening a stream when an ad-free stream became ready a moment later, fixed ad-free streams dropping back to the ad mid-break, and kept optional ad-free proxies from being skipped after a slow check.

## 1.5.2 (2026-12-18)

### Bug Fixes

- **Live captions:** Turning live captions off from the player menu now stays off when switching to another stream or restarting the app, until you turn it back on from the player menu or ViolaTV Settings. The menu row now reads "Live captions: Off" and hides "Transcribe last 30s" immediately while off.

## 1.5.1 (2026-12-18)

### New Features

- **Custom ad-free proxy compatibility:** Accept `$channel`, `${channel}`, `[channel]`, `%s`, and bare hostnames (without `https://`) in custom proxy URLs, support multiple URLs (one per line, tried in order), show live URL validation in settings, and try custom URLs before direct fallbacks during ad breaks.
- **Additional ad-avoidance profiles and VOD ad blocking:** Add iOS, PS5, and PiP backup stream profiles with multi-session warming, and block `amazon-adsystem.com` ad requests alongside Twitch's ad server.

### Bug Fixes

- **Stream ads and playback controls:** Prevent empty or ended backup playlists from showing "The broadcast has ended" during ad-break switches, keep player controls unlocked after mid-pod rescues across multi-ad pods, preserve ad cover cues if a backup drops mid-break, and isolate per-channel ad state across players.

## 1.5.0 (2026-12-17)

### New Features

- **Live captions and translation:** Transcribe live streams on your phone with a local model (downloaded once in settings, no account or API key, audio stays on your phone) or with Deepgram or OpenAI. Rolling two-line captions can also be translated automatically, and the player menu adds "Transcribe last 30s".
- **Ad-free proxy only during ads:** Run the optional ad-free proxy only when an ad can't be avoided directly, keeping normal playback direct from Twitch. Uses Luminous Asia by default, switches to another preset if one fails, and adds a shortcut to the proxy setting while an ad is hidden.

### Bug Fixes

- **Stream ads:** Try all ad-free stream sources before falling back, end ad waits early once an ad-free stream is ready, and keep unavoidable ads muted and hidden in the floating mini-player too.

### Updated App Support

- **Twitch:** Supports `32.5.0` and `32.4.0`, with every feature working on both (`32.3.0` is no longer in the supported list).

## 1.4.1 (2026-12-13)

### New Features

- **Use the camera cutout area in landscape:** Remove the black bar beside the camera cutout in landscape streams, including when chat sits next to the video, without cropping the picture.

### Updated App Support

- **Twitch:** Supports `32.4.0` and `32.3.0`, with every feature working on both.

## 1.4.0 (2026-12-13)

### New Features

- **Danmaku:** Pick a custom text color (with an automatic white outline on dark colors), filter danmaku to text-only or emote-only messages, and translate danmaku automatically while keeping emotes intact.

### Updated App Support

- **Twitch:** Add support for `32.4.0` alongside `32.3.0`, with every feature working on both. `32.2.0` is no longer in the declared versions (ViolaTV supports the latest Twitch and the one before it).

## 1.3.0 (2026-12-10)

### New Features

- **Audio and playback:** Even out loud and quiet parts, and remember volume and playback speed per channel.
- **Data and weak networks:** Switch to audio only on mobile data or when the phone is placed face down, and fall back to audio only when a weak connection stalls.
- **Videos:** Keep your place when the connection drops, skip muted sections, and hide video length and the seek bar.
- **Browsing and controls:** Stop previews and clips from playing by themselves, close the player on Back, and show a channel's usual stream length beside the live timer.

### Updated App Support

- **Twitch:** Supports `32.3.0` and `32.2.0`, with every feature working on both.

## 1.2.0 (2026-12-08)

### New Features

- **Translate chat:** Translate live chat messages on long-press or automatically, using Google Translate by default (no account needed), or on-device translation, DeepL, or MyMemory. Pick from five display formats with a preview in settings, and long-press a replaced message to switch back to the original.
- **Search and history:** Search recent chat messages with the same look as live chat, or load messages sent just before you joined.
- **Follow the conversation:** Pin the streamer's messages in a bar, gather reactions into a top strip in fast chats, and keep personal notes on chatters.
- **Chat reading:** Highlight mentions, show full replies or hide reply headers, hide watch streak pop-ups and celebrations, resize emotes, badges, and GIFs, and keep the keyboard open after sending.
- **Hide Follow button:** Hide the Follow button above chat.

### Bug Fixes

- **App name and icon:** Keep the ViolaTV icon throughout startup.
- **Hide Twitch promotions:** Also hide the Try Ad-Free button on the new profile screen.
- **Separate app:** Fix hide switches when installed alongside the official Twitch app.

### Updated App Support

- **Twitch:** Supports `32.3.0` and `32.2.0`, with every feature working on both.

## 1.1.1 (2026-12-06)

### Updated App Support

- **Twitch:** Add support for `32.3.0` alongside `32.2.0`, with every feature working on both. `32.1.0` is no longer in the declared versions (ViolaTV supports the latest Twitch and the one before it).

## 1.1.0 (2026-12-06)

### New Features

- **Ways to start:** Three rows at the top of settings turn several features on in one tap (Quiet watching, Save data and battery, and Enjoy chat), with Undo putting back only what the tap changed.
- **Look:** Calmer dark theme with Inter type across newer screens and buttons, readable chat names, stream color tinting around the screen, and player tools placed by the chat box.
- **Ads:** Watch ads on channels you support, and hide the ad notice under the video while ads are avoided.
- **Third-party emotes:** Animated 7TV emotes move, and zero-width emotes layer onto the emote before them.
- **Danmaku:** Keep a strip at the top or bottom of the picture clear for scores or subtitles.
- **Player:** Sleep timer can stop at the end of a video and fades out over the last minute. Mute in player settings presses Twitch's own mute button.
- **Home and layout:** Sort followed live channels, hide channels and categories from recommendations, tidy up Continue Watching, open channels from the app icon, get notifications when picked channels are worth watching plus a morning card of last night's streams, hide bits above chat and paid promotion banners, and stop Twitch's own vibrations.
- **Privacy:** Stop Comscore, Nielsen measurement pings, Sprig surveys, and sharing watch activity with Google; fetch experiments only at start; stop the freeze watchdog from waking the app every 5 seconds.
- **ViolaTV itself:** Feature health and notification check at the top of settings, a quiet update notice, stop over-the-air screen swaps, and full support for large fonts and TalkBack.

### Bug Fixes

- **Hide switches:** Also hide profile Turbo and Bits offers, gift leaderboards above chat, and post-signup Turbo offers, and restore them when turned off.
- **Sleep timer:** Keep accurate time if the phone's clock changes.
- **Landscape gestures:** Keep side drags inside the player area.
- **Third-party emotes:** Fetch emote images only over HTTPS from the hosts listed in the README.

### Updated App Support

- **Twitch:** Supports `32.2.0` and `32.1.0` (without "Don't wait long at the start screen" and "Start videos at a set quality" on `32.1.0`).

## 1.0.0 (2026-11-28)

### New Features

- **Ads:** Stop in-app video and display ads, and replace ads stitched into a stream with an ad-free copy (or mute and cover the ad when none is available).
- **Danmaku:** Fly live chat and video chat replay across the player, with a toggle button in the player.
- **Chat, emotes, player, rewards, layout, and privacy:** Initial release of ViolaTV's core feature set.
- **Problem reporting:** Open a pre-filled GitHub report from settings with versions, settings, and log, plus an optional 30-minute detailed log.
- **Separate app and App name and icon:** Optional patches to install alongside the official Twitch app with ViolaTV's name and icon.

### Updated App Support

- **Twitch:** First public release, for `32.2.0`.
