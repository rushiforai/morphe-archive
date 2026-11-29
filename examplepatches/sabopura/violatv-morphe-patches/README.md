# ViolaTV

<p align="center">
  <img src="docs/images/icon.png" alt="ViolaTV icon" width="128">
</p>

Patches for the Twitch Android app, for use with [Morphe](https://github.com/MorpheApp/morphe-manager). ViolaTV blocks ads, sends chat across the player as danmaku (as on Niconico), and makes chat easier to read. Its settings are in English and Japanese.

<p align="center">
  <a href="https://morphe.software/add-source?github=sabopura/violatv-morphe-patches">
    <img src="docs/images/add-to-morphe.svg" alt="Add to Morphe" height="56">
  </a>
</p>

<p align="center">
  On a phone with Morphe Manager, tap the button, then <b>Open in Morphe</b>, and confirm in Morphe Manager.<br>
  On a computer, the page shows a QR code to scan with your phone.
</p>

<p align="center">
  <img src="docs/images/screens.png" alt="ViolaTV settings: the list of areas, danmaku and chat" width="720">
</p>

> [!NOTE]
> ViolaTV is an unofficial patch set, not affiliated with Twitch, and comes with no warranty. If something doesn't work, please [open an issue](../../issues/new/choose): reports are looked into and fixed. Feature requests are welcome too.

## What it does

- **Ads**: stops the app's video and display ads. Ads stitched into a stream are replaced by an ad-free copy of the stream; when there is none, the ad is muted and covered.
- **Danmaku**: live chat, and a video's chat replay, flies across the player as on Niconico. A button in the player turns it on and off.
- **Chat**: text size and line spacing, muted words and highlights, deleted messages kept, a time on every message and more.
- **Third-party emotes**: BetterTTV, FrankerFaceZ and 7TV emotes in chat and in the emote picker.
- **Player**: playback speed, a sleep timer, latency shown and kept low, a stalled stream reloaded, a default quality and more.
- **Channel points and Drops**: bonuses and Drops claimed for you.
- **Home, layout and privacy**: a tidier home and fewer buttons, no Turbo or subscription upsells, no analytics or tracking and more.

There are 67 features in all. Most can be switched one by one in ViolaTV's settings, without patching again. Every setting says what it does, and the chat, danmaku, home and player pages show a preview of your changes.

### All features

<details>
<summary>Ads (5)</summary>

- **Block ad requests**: Stops the app from fetching ads from Twitch's ad server, such as the banner under the video and the ads in the feeds.
- **Avoid ads in the stream**: When Twitch puts ads into the stream you watch, plays the same stream from a second viewing session that gets no ads, at the same quality where Twitch allows it (else up to 360p), and goes back to yours when the ads end.
- **Stop the app's own video ads**: Before the app plays a video ad of its own (before a stream starts, or during it), it asks whether you should get one. That check now gets Twitch's own answer "no ad", so the app plays none and doesn't ask for one.
- **Cover ads in the stream**: While an ad that is part of the stream plays, turns its sound off and covers the video with black under Twitch's countdown. The sound comes back as it was when the stream returns.
- **Fetch playlists through a proxy** (off by default): Live streams' playlists come from the proxy you pick (PerfProd or Luminous), or from your own https address, in the Android and React Native players. In your own address, {channel} passes only the channel's name to the proxy, {url} Twitch's whole address.

</details>
<details>
<summary>Danmaku (2)</summary>

- **Danmaku** (off by default): Sends live chat messages, and a video's chat replay as it plays, flying across the player from right to left, as on Niconico. Emotes fly as their images once those have loaded.
- **Danmaku button in the player**: Puts a button left of the player's settings (gear) button. Tap it to turn danmaku on or off there and then; long-press it to open danmaku's settings. With danmaku off, the button is crossed out.

</details>
<details>
<summary>Chat (11)</summary>

- **Time of every message** (off by default): Shows the time in front of the chat messages that arrive while you watch, which Twitch shows without one (it shows them only for the chat's history).
- **Hide badges** (off by default): Leaves the badges out in front of names in chat and in video chat replay, for a quieter chat.
- **Emotes as text** (off by default): Shows emotes in chat as their names, without images, which also saves their downloads.
- **Hide hype trains and leaderboards** (off by default): Hides the hype train, gift sub, promotion and spender highlights above the chat, the channel's leaderboards, and the extensions' icons.
- **Keep deleted messages** (off by default): When a moderator deletes a message you already see, keeps it struck through and dimmed instead of a deletion notice; a clear of the whole chat does not empty it.
- **Highlight first messages** (off by default): Turns the line of a viewer's first message in the channel faintly green.
- **Third-party badges** (off by default): Shows the badges FrankerFaceZ and Chatterino give their users next to Twitch's own, in live chat and video chat replay.
- **Pronouns** (off by default): Shows the pronouns a viewer set on pronouns.alejo.io in front of their message, dimmed.
- **Tap badges and emotes for details** (off by default): Tapping a badge or an emote that has no card of Twitch's shows what it is: a badge's set and version, an emote's code, and the service it comes from.
- **Chat text and rows** (off by default): Sets the size of chat text and the space between messages and between their lines, and can tint every other message so rows are easier to follow.
- **Hide and highlight messages**: Hides chat messages, live and in a video's chat replay, that contain words you list or come from people you list, and tints messages that contain your highlight words or come from people you highlight.

</details>
<details>
<summary>Emotes (1)</summary>

- **BetterTTV, FrankerFaceZ and 7TV emotes**: Shows the emotes of BetterTTV, FrankerFaceZ and 7TV in live chat and in a video's chat replay, theirs for everyone and the channel's, as images where a message types their names, your own messages too. Twitch's emote picker lists them after its channel emotes, and suggests them as you type; long-press one in the picker to add it to your favorites, shown first among them, or to take it out.

</details>
<details>
<summary>Player (19)</summary>

- **Native player**: Opens live channels in Twitch's Android player, where ViolaTV's playback and ad features work, instead of the React Native player Twitch moves some accounts to.
- **Background audio by default**: Keeps a stream's audio playing when you leave Twitch, unless you choose otherwise in Twitch's Preferences.
- **Don't play the next video by itself**: When a video ends, the next recommended video no longer starts on its own when the countdown runs out.
- **Stay when a raid starts** (off by default): When the channel you watch raids another one, you stay where you are; a note at the bottom offers to go along.
- **Normal latency** (off by default): Plays live streams with normal latency instead of Twitch's low latency, which keeps a larger buffer and stalls less on a weak connection.
- **Hide player buttons** (off by default): Hides the buttons you tick on the player: Clip, Cast and Share, each on its own.
- **Video stats** (off by default): Adds an ⓘ button to the player's controls; tapping it shows Twitch's panel of video stats over the player: bit rate, buffer, latency, resolution and more.
- **Reload a stalled stream** (off by default): A long press on a live video, or the row in the player's settings, reloads the stream the way Twitch's Retry does; a live stream that buffers for 12 seconds is reloaded by itself, at most every 30 seconds.
- **Open streams in landscape** (off by default): Turns the screen to landscape when a stream or video opens, however the phone is held, and back when you leave it.
- **Playback speed** (off by default): Adds a speed row (0.5x to 2x) to the player's settings, for live streams too. A live stream faster than 1x goes back to 1x once it catches up with the broadcaster.
- **Sleep timer** (off by default): Adds a sleep timer row to the player's settings: after the chosen time (15 minutes to 2 hours) the player pauses, background audio too.
- **Mute and screen lock in the player** (off by default): Adds Mute and Lock the screen to the player's settings. While locked, touches and the back key do nothing until you hold the lock's button; closing the player unlocks too.
- **Keep the stream delay** (off by default): Keeps a live stream's delay behind the broadcaster near the chosen value by playing a little faster (1.1x) or slower (0.9x) instead of jumping.
- **Fill the screen in landscape** (off by default): When a stream fills the screen in landscape, shows it without the black bars at the sides, reaching into the camera cutout; a little of the top and bottom is cut off.
- **Seek steps and swipes** (off by default): Rewind and fast forward in videos (the buttons, double taps and the media notification) jump by the seconds chosen here. In landscape, dragging up or down on the left of a stream sets the brightness, on the right the volume.
- **Video chapters** (off by default): Adds a Chapters row to the player's settings of a video: the games and categories the broadcaster played, with their start times. A tap on one jumps there.
- **Save clips** (off by default): Adds a Download clip row to a clip's (⋮) menu in the clips feed. It saves the clip's best quality as an MP4 in Downloads/Twitch; the progress shows in your notifications.
- **Default video quality**: Starts videos at the quality chosen here, and at a second one on mobile data if you like, until you pick a quality in the player; Twitch remembers what you pick there.
- **Show the stream delay** (off by default): Shows how far behind the broadcast a live stream plays, after the viewer count on the player, every second.

</details>
<details>
<summary>Points and Drops (3)</summary>

- **Claim channel points bonuses**: Claims a channel's bonus chest as soon as it appears while you watch, with the same request as tapping it.
- **Claim Drops**: Claims a Drop as soon as the channel's Drops notice shows it can be claimed, as tapping its Claim button does.
- **Keep the Drops banner** (off by default): Keeps the Drops banner above the chat until you close it, instead of letting it go after a minute.

</details>
<details>
<summary>Home and layout (10)</summary>

- **Show exact numbers** (off by default): Shows viewers, followers and other counts in full, such as 12,834 instead of 12.8K.
- **Skip the mature content warning** (off by default): Opens streams marked for mature audiences without the warning first, and hides the content classification label on them.
- **Black background** (off by default): In dark mode, turns the app's dark grey backgrounds pure black, which saves power on OLED screens.
- **Open on another tab** (off by default): Opens the app on the tab you choose instead of Home.
- **Hide Bits** (off by default): Hides the Bits button and picker by the chat, the Bits spending trays, and the buttons to buy Bits.
- **Tidy the bottom bar** (off by default): Hides what you tick on the bottom bar: the Create button and the tabs' labels, each on its own.
- **Hide parts of Home** (off by default): Hides the parts of Home you tick, each on its own: Continue Watching and offline channels; Stories and stream recaps; the recommended live channels and the Live tab (with all three, the live channels you follow are what is left).
- **Hide Clips** (off by default): Hides the Clips tab of Home and the Clips tab of a channel's page.
- **Hide subscription and Turbo offers**: Hides Subscribe and Gift a Sub beside Follow, above the chat and in the stream's info; the Turbo offer that opens when the app starts; Try Ad-Free on Home's Following tab and Turbo's offer in its player; and "Ad-free viewing" on the Turbo row of Settings.
- **Watch without signing in**: While you are signed out, opens Twitch's own signed-out mode instead of stopping at the Log In / Sign Up screen: streams, videos and chat can be watched.

</details>
<details>
<summary>Privacy (7)</summary>

- **Advertising ID** (picked in Morphe Manager): Removes Twitch's permission to read your advertising ID, so Google Play services gives it only zeros.
- **Don't keep search history** (off by default): Stops Twitch from keeping your searches on the device; recent searches no longer appear under the search field.
- **Clean shared links**: Removes the markers that tell Twitch who shared a link and from where (such as ?sr=a) from the links you share or copy.
- **Stop usage reports**: Stops the reports the app sends Twitch about how you use it, such as the screens you open, what you tap and how the video plays.
- **Stop link tracking**: Puts Branch, the service Twitch uses to learn which link or ad brought you to the app, into its own no-tracking mode, so it stops reporting your device and what you do.
- **Don't send crash reports**: Stops the app from sending Twitch reports when it crashes or runs into errors (Firebase Crashlytics), which carry details of your device.
- **Hide the cookie notice**: Doesn't show Twitch's cookie consent notice, without consenting to anything.

</details>
<details>
<summary>Fixes and ViolaTV itself (7)</summary>

- **Self-repair**: Turns off a ViolaTV feature that hits an error, so Twitch keeps working as it would without it.
- **Push notifications** (picked in Morphe Manager): Lets the patched app register for Twitch's push notifications, which Google refuses for a re-signed app.
- **Row in Twitch's settings** (picked in Morphe Manager): Adds a ViolaTV row right below Preferences in Twitch's settings, drawn like Twitch's own rows.
- **Start screen wait**: Moves on from Twitch's start screen after 3 seconds when Branch, the link service Twitch asks on every start, has not answered. When an ad blocker or firewall drops Branch, Twitch otherwise waits about 16 seconds.
- **Don't ask to update**: Stops Twitch from asking you to update the app from Google Play. A patched app can't be updated from Google Play; update it by patching a newer Twitch.
- **Links during picture in picture**: Fixes links opened while a video plays in picture in picture: the channel opens and the video goes to the mini player, instead of the old video coming back full screen.
- **Keep web pages open**: Keeps Twitch's in-app web pages (Create Clip, Report, Sign up and others) open when a request they make to another site fails its certificate check, as it can behind an ad blocker or VPN that filters HTTPS.

</details>
<details>
<summary>Separate app (1)</summary>

- **Separate app** (picked in Morphe Manager, off by default): Installs ViolaTV under its own package name, next to the official Twitch app, which stays untouched.

</details>
<details>
<summary>Name and icon (1)</summary>

- **App name and icon** (picked in Morphe Manager, off by default): Names the app as you choose (ViolaTV by default) and gives it ViolaTV's icon, with a themed version.

</details>

## How to use

1. Install [Morphe Manager](https://morphe.software) on your phone.
2. Add ViolaTV with the **Add to Morphe** button above.
3. In Morphe Manager, pick Twitch, then patch and install it.

- To keep the official Twitch app installed next to it, also turn on **Separate app** and **App name and icon** (both are off by default).
- ViolaTV's settings are in Twitch's settings under **ViolaTV**, and in Android's app info.
- Supported Twitch version: **32.2.0**.

## Reporting a problem

In ViolaTV's settings, open **About this patch → Report a problem → GitHub**. The bug form opens with the versions, your settings and ViolaTV's log filled in, and nothing about your account, the channels you watch or what you typed.

For a problem that shows no error, turn on **Record a detailed log**, make the problem happen, then tap **Save the detailed log** and attach the file to your report. If the form doesn't open on your phone, tap **Copy** on the same screen and paste the text into a [new issue](../../issues/new/choose).

## Where ViolaTV connects

Besides Twitch, the hosts ViolaTV connects to (third-party emote images, for example) are listed with the reason for each, under **About this patch → Where ViolaTV connects**.

## Tested on

- Android 16 and 17 (phones), Android 17 (emulator)

## License

[GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) about the Morphe name.
