# ViolaTV

<p align="center">
  <img src="docs/images/icon.png" alt="ViolaTV icon" width="128">
</p>

Patches for the Twitch Android app, for use with [Morphe](https://github.com/MorpheApp/morphe-manager). ViolaTV blocks ads, transcribes and translates live streams, sends chat across the player as danmaku (as on Niconico), adds 7TV/BTTV/FFZ emotes, and lets you switch over 110 features inside Twitch's settings without patching again. Its settings are in English and Japanese.

<p align="center">
  <a href="https://morphe.software/add-source?github=sabopura/violatv-morphe-patches&name=ViolaTV">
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

- **Ads**: stops the app's display and video ads, and replaces stitched stream ads with an ad-free stream at full quality when available. An optional ad-free proxy can run only during ad breaks (keeping normal playback direct from Twitch, with fallback across presets). Unavoidable ads are muted and covered, in the mini-player too, and an allowlist lets ads play on channels you support.
- **Live captions and translation**: transcribes live speech on your phone with a local model (downloaded once in settings, no account or API key, audio stays on your phone) or with Deepgram or OpenAI. Rolling two-line captions can be translated as you watch, and "Transcribe last 30s" in the player menu catches lines you missed.
- **Danmaku**: live chat, and a video's chat replay, flies across the player as on Niconico, emotes included, with custom text colors, comment filters, and automatic translation. A button in the player turns it on and off.
- **Chat**: translate messages (on-device, Google Translate, DeepL or MyMemory), gather spam reactions in fast chats into a top strip, search the chat, pin the streamer's messages, keep deleted messages, add timestamps, muted words, highlights and notes on users.
- **Third-party emotes**: BetterTTV, FrankerFaceZ and 7TV emotes (animated and zero-width) in chat, autocomplete and the emote picker, with favorites.
- **Player**: playback speed (live too), sleep timer, volume leveling, per-channel volume and speed, automatic audio fallback on weak connections, VOD chapters, skip muted parts, clip downloads, use the camera cutout area in landscape, swipe for brightness and volume, latency control and more.
- **Channel points and Drops**: bonuses and Drops claimed for you.
- **Appearance**: a calmer dark and light theme with readable chat names, player tools by the message box, and optional ambient tinting from the stream.
- **Home, layout and privacy**: a tidier home, custom channel alerts and morning digests, no Turbo or subscription upsells, no analytics or tracking, and self-repair if a feature fails.

There are 116 features in all. Most can be switched one by one in ViolaTV's settings, without patching again. Every setting says what it does, and the chat, danmaku, home and player pages show a preview of your changes.

### Ways to start

At the top of the settings, three rows each turn several features on in one tap. Every feature keeps its own switch, and Undo puts back only what the tap changed.

- **Quiet watching**: One tap turns on what hides Twitch's pushes: subscription and Turbo offers, Bits around the chat, the banners above the chat (hype trains, leaderboards), watch streak pop-ups and celebrations, the column over the video in landscape full screen, Stories and stream recaps on Home, and Twitch's own vibrations.
- **Save data and battery**: One tap starts videos at 480p on mobile data, plays only the sound while the phone lies face down, keeps previews, clips and the next video from playing by themselves, and stops what Twitch fetches in the background: new code for its screens, its experiments every 15 minutes, and what it shows on Google's screens.
- **Enjoy chat**: One tap turns on what makes chat livelier: the messages from before you came, BetterTTV, FrankerFaceZ and 7TV emotes, FrankerFaceZ and Chatterino badges, first messages in a channel lit up, a tap on a badge or emote telling what it is, messages that mention you lit up, and replies that show the whole message they answer.

### All features

<details>
<summary>Ads (7)</summary>

- **Block ad requests**: Stops the app from fetching ads from Twitch's and Amazon's ad servers, such as the banner under the video, video ad requests and the ads in the feeds.
- **Avoid ads in the stream**: When Twitch puts ads into the stream you watch, plays the same stream from a second viewing session that gets no ads, at the same quality where Twitch allows it (else up to 360p), and goes back to yours when the ads end.
- **Stop the app's own video ads**: Stops the video ads the app fetches by itself before a stream starts or during it (the ads inside the stream are for "Avoid ads in the stream"). The app's check whether you should get one gets Twitch's own answer "no ad", so it fetches none.
- **Cover ads in the stream**: While an ad inside the stream plays (one "Avoid ads in the stream" couldn't avoid, or any while that is off), turns its sound off and covers the video and Twitch's countdown with a quiet notice (and a shortcut to the ad-free proxy setting while that is off). The sound comes back as it was when the stream returns.
- **Get live streams through an ad-free proxy (advanced)** (off by default): Fetches live streams' playlists (the list of the video's next seconds, where Twitch puts its ads) from the proxy you pick (Luminous or PerfProd, automatically trying the other healthy presets if the picked preset is down or also gets ads), or from your own https address(es), to watch without Twitch's ads. With "Only during ads" (the default when "Avoid ads in the stream" works in the Android player), streams open directly from Twitch and the proxy is asked only during ad breaks; with "Every stream open" (or in Twitch's newer player), streams open through the proxy from the start. In your own address, {channel} or $channel passes only the channel's name to the proxy, {url} Twitch's whole address (one URL per line, tried in order). For experienced users: when asked, the proxy sees which channels you watch and your IP address, and with {url} your playback token.
- **Watch ads on channels you support**: On the live streams of the channels in the list below, the ad features above step aside, so the streamer earns from your views as without ViolaTV: the ads in the stream play and are heard, the stream is fetched from Twitch rather than a proxy, and the app's own video ads are checked and fetched as Twitch does.
- **Hide the ad notice under the video**: When an ad break is avoided or covered, hides Twitch's line under the video about the ad, such as "Thanks for watching this ad to support …". Twitch shows it when an ad begins and keeps it until the last ad of the break ends, so it can stay while the stream plays; once hidden, it stays hidden until Twitch writes it again.

</details>
<details>
<summary>Danmaku (3)</summary>

- **Fly chat across the video (danmaku)** (off by default): Sends live chat messages, and a video's chat replay as it plays, flying across the player from right to left, as on Niconico. Emotes fly as their images once those have loaded. You can pick the text color (very dark colors switch to a white outline to stay readable), filter to text only or emotes and emojis only, and keep a strip of the picture clear: the top, where scores and titles often are, the bottom, where subtitles are, or both. While the player's controls show, the messages fade so the buttons stay easy to see.
- **Put a danmaku button in the player**: Puts a button left of the player's settings (gear) button. Tap it to turn danmaku on or off there and then; long-press it to open danmaku's settings. With danmaku off, the button is crossed out.
- **Translate danmaku automatically** (off by default): Translates foreign-language messages in danmaku before they fly across the video, in live chat and in a video's chat replay. Custom emotes stay alongside the translated text. You can pick the display format (translation only, original then translation, or translation then original), the target language, languages to skip, and the translation service: Google Translate (default, no account), this phone (Android 12+), DeepL with your own key, or MyMemory.

</details>
<details>
<summary>Chat (23)</summary>

- **Show the time of every message** (off by default): Shows the time in front of the chat messages that arrive while you watch, which Twitch shows without one (it shows them only for the chat's history).
- **Hide badges** (off by default): Leaves the badges out in front of names in chat and in video chat replay, for a quieter chat.
- **Show emotes as text** (off by default): Shows emotes in chat as their names, without images, which also saves their downloads.
- **Hide banners above the chat (hype trains, leaderboards)** (off by default): Hides the banners above the chat: hype trains, gift subs, promotions (SUBtember among them) and Bits spender rewards, the channel's leaderboards (Top Gifters, "Gift a Sub now to be #1!"), and the extensions' icons. Pinned messages and Shared Chat notices go too, each when you tick it.
- **Hide pop-ups and celebrations** (off by default): Hides, each on its own, what you tick: the pop-up when you reach a watch streak, and on-screen celebrations (Power-ups and alerts).
- **Hide reply headers** (off by default): Doesn't show the "Replying to" line above a reply in chat, with the message it answers, so a reply takes no more room than any other message.
- **Keep deleted messages** (off by default): When a moderator deletes a message you already see, keeps it struck through and dimmed instead of a deletion notice; a clear of the whole chat does not empty it.
- **Highlight first messages** (off by default): Turns the line of a viewer's first message in the channel faintly green.
- **Show FrankerFaceZ and Chatterino badges** (off by default): Shows the badges FrankerFaceZ and Chatterino give their users next to Twitch's own, in live chat and video chat replay.
- **Show pronouns in chat** (off by default): Shows the pronouns a viewer set on pronouns.alejo.io in front of their message, dimmed.
- **Tap badges and emotes for details** (off by default): Tapping a badge or an emote that has no card of Twitch's shows what it is: a badge's set and version, an emote's code, and the service it comes from.
- **Change chat text size and spacing** (off by default): Sets the size of chat text and the space between messages and between their lines, and can tint every other message so rows are easier to follow.
- **Change the size of emotes, badges and GIFs** (off by default): Sets the size of the emotes and badges in chat messages, and can make the GIFs people send in chat smaller; third-party emotes follow the emote size.
- **Hide and highlight messages**: Hides chat messages, live and in a video's chat replay, that contain words you list or come from people you list, and tints messages that contain your highlight words or come from people you highlight. Danmaku leaves the hidden ones out too.
- **Show messages from before you came** (off by default): When you open a stream's chat, shows the messages sent just before you came above Twitch's "New" line, with the time they were sent, the way Twitch shows its own chat history. The service is told only the channel's name.
- **Highlight messages that mention you**: Gives a live chat message that mentions you a faint tint and a line on its left: your user name or display name, with or without @, or a name you list. It can also vibrate once for each new one.
- **Keep the streamer's messages** (off by default): Keeps the streamer's messages, and the moderators' if you like, in a thin bar above the live chat, so they stay after the chat moves on; a reply from the streamer shows the message it answers. Tap the bar to read the last ones in full, or close it.
- **Show replied-to messages in full**: Shows the whole "Replying to" line above a reply, the way Twitch does once you tap the reply, instead of cutting it off with "…" after one line.
- **Keep the keyboard after sending**: Leaves the keyboard open after you send a chat message, so you can keep typing.
- **Translate chat** (off by default): Long-press a live chat message and choose Translate to read it in your phone's language, or translate each message that isn't in your language automatically. You can choose how translations appear: below the original, replacing it, translation first with the original below, inline, or replaced with a language tag. By default it uses Google Translate with no account or setup; you can also pick on-device translation (nothing is sent), DeepL, or MyMemory.
- **Search the chat** (off by default): Long-press a live chat message to search the messages you have seen in this stream by words or names, or to list only that person's messages.
- **Gather reactions in a fast chat** (off by default): When a live chat runs fast, messages that are only emotes, laughter, a stock reaction (GG, W, Pog…) or the same words as several others in the last 10 seconds leave the rows and are counted in a strip at the top of the chat ("😂 ×148  W ×96"), so the conversation stays in the rows long enough to read. With danmaku on, those reactions fly over the video instead, and the rest stays in the rows only.
- **Keep your own notes on people in chat** (off by default): Long-press a live chat message and choose Add a note to write a note on its sender, such as who they are or where you met them. From then on their messages carry a small amber dot, and long-pressing one shows the note, to read or change. Every note is listed below, one per line, to change or remove.

</details>
<details>
<summary>Emotes (1)</summary>

- **Show BetterTTV, FrankerFaceZ and 7TV emotes**: Shows the emotes of BetterTTV, FrankerFaceZ and 7TV in live chat and in a video's chat replay, theirs for everyone and the channel's, as images where a message types their names, your own messages too. Twitch's emote picker lists them after its channel emotes, and suggests them as you type; long-press one in the picker to add it to your favorites, shown first among them, or to take it out. In chat, animated ones move as long as Twitch's chat setting Animated Emotes is on, and a 7TV zero-width emote (a hat, say) is drawn over the emote before it.

</details>
<details>
<summary>Player (31)</summary>

- **Open live streams in the Android player**: Opens live channels in Twitch's Android player, where ViolaTV's playback and ad features work, instead of the newer player Twitch moves some accounts to.
- **Keep playing audio when you leave the app**: Keeps a stream's audio playing when you leave Twitch, unless you choose otherwise for Background Audio in Twitch's Preferences.
- **Play only the sound on mobile data or face down** (off by default): At the moments you tick (on mobile data, or with the phone lying face down), plays only the stream's audio and fetches no video, which saves data and battery. Once they end, the quality you watched comes back.
- **Don't play the next video by itself**: When a video ends, the next recommended video no longer starts on its own when the countdown runs out.
- **Don't autoplay previews and clips**: Previews in Home, its feed and a category's pages don't start playing by themselves, and the clips feed doesn't move on to the next clip by itself.
- **Stay when a raid starts** (off by default): When the channel you watch raids another one, you stay where you are; a note at the bottom offers to go along.
- **Turn off low latency** (off by default): Plays live streams with normal latency instead of Twitch's low latency, which keeps a larger buffer and stalls less on a weak connection.
- **Hide player buttons** (off by default): Hides the buttons you tick on the player, each on its own: Clip, Cast and Share, and the column over the video in landscape full screen: Follow or Subscribe, Bits, channel points and Combos.
- **Add a video stats button** (off by default): Adds an ⓘ button to the player's controls; tapping it shows Twitch's panel of video stats over the player: bit rate, buffer, latency, resolution and more.
- **Reload a stalled stream** (off by default): A long press on a live video, or the row in the player's settings, reloads the stream the way Twitch's Retry does; a live stream that buffers for 12 seconds is reloaded by itself, at most every 30 seconds.
- **Open streams and videos in landscape** (off by default): Turns the screen to landscape when a stream or video opens, however the phone is held, and back when you leave it.
- **Add playback speed, live too** (off by default): Adds a speed row (0.5x to 2x) to the player's settings, for live streams too. A live stream faster than 1x goes back to 1x once it catches up with the broadcaster.
- **Add a sleep timer** (off by default): Adds a sleep timer row to the player's settings: after the chosen time (15 minutes to 2 hours), or at the end of the video you are watching, the player pauses, background audio too. With Fade out ticked, the sound goes down over the last minute first, and is back at its volume for the next play.
- **Keep the video's place**: When a video's stream breaks off (the network dropped while the screen was off, say), Twitch loads it again from where it last started or was sought to: minutes back, at the start, or at the end of a video still being recorded. This puts the video back where you were, with a short note.
- **Close the player with Back** (off by default): Back closes the player instead of shrinking it to the mini player, as the mini player's close button does. The minimize button and swiping the player down still give the mini player.
- **Add mute and screen lock to the player** (off by default): Adds Mute and Lock the screen to the player's settings. While locked, touches and the back key do nothing until you hold the lock's button; closing the player unlocks too.
- **Hold the delay at a set time** (off by default): Keeps a live stream's delay behind the broadcaster near the chosen value by playing a little faster (1.1x) or slower (0.9x) instead of jumping.
- **Ride out a weak connection** (off by default): When the signal drops (on a train or in a lift), the player plays what it has already loaded, then waits where it is and goes on by itself when the signal is back, instead of going back and standing still until you tap. When the stream stops to load for 4 seconds, it plays only the sound for a while, which needs far less data, with a short note; then the picture comes back by itself, and a live stream catches up with the broadcaster the way Twitch does. If it stops again soon after, the sound plays longer the next time.
- **Use the camera cutout area in landscape** (off by default): Removes the black bar beside the camera cutout in landscape streams, including when chat sits next to the video, without cropping the picture.
- **Fill the screen in landscape** (off by default): When a stream fills the screen in landscape, shows it without the black bars at the sides, reaching into the camera cutout; a little of the top and bottom is cut off.
- **Set seek steps, swipe for brightness and volume** (off by default): Rewind and fast forward in videos (the buttons, double taps and the media notification) jump by the seconds chosen here. In landscape, dragging up or down on the left of a stream sets the brightness, on the right the volume.
- **Add chapters to videos** (off by default): Adds a Chapters row to the player's settings of a video: the games and categories the broadcaster played, with their start times. A tap on one jumps there.
- **Save clips** (off by default): Adds a Download clip row to a clip's (⋮) menu in the clips feed. It saves the clip's best quality as an MP4 in Downloads/Twitch; the progress shows in your notifications.
- **Even out the sound** (off by default): Evens out the sound of the stream or video you watch: loud moments, such as an alert or an ad that gets through, are brought down and quiet streams are brought up, so you reach for the volume less. Android's own sound processing does it on the player's sound alone.
- **Skip muted parts of videos** (off by default): When a video plays into a part Twitch muted for copyrighted music, it jumps to where the sound comes back, with a short note.
- **Remember settings per channel** (off by default): Each channel keeps its own volume and video speed. A row in the player's settings sets this channel's volume (25% to 100%), which comes back whenever you open it, also while muted; the speed a channel's video is left at is where its next video starts.
- **Hide video lengths** (off by default): Keeps a video's length from giving its end away (a final that lasts an hour and a half was a sweep): the video player hides, as you tick, the total length and the seek bar with its muted marks. The time played so far and the jump buttons stay.
- **Show how long the stream usually runs** (off by default): Adds how long the channel's streams usually run (the middle of its last 30) after the time live that Twitch's player shows with its controls, as in 1:01:46 · usually 3h, or says that this one runs longer than usual: whether starting it before bed is worth it.
- **Start videos at a set quality**: Starts videos at the quality chosen here, and at a second one on mobile data if you like, until you pick a quality in the player; Twitch remembers what you pick there.
- **Show the stream delay** (off by default): Shows how far behind the broadcast a live stream plays, after the viewer count on the player, every second.
- **Show live captions and translation** (off by default): Transcribes the on-screen stream's audio on this phone (Cohere Transcribe 2.0 Nano, in an isolated process) or with Deepgram / OpenAI, rolls finalized captions over or below the video with customizable look, and optionally translates them with Google Translate, this phone (Android 12+), DeepL or MyMemory. Also adds a "Transcribe last 30s" row to the player's gear menu.

</details>
<details>
<summary>Points and Drops (3)</summary>

- **Claim channel points bonuses**: Claims a channel's bonus chest as soon as it appears while you watch, with the same request as tapping it.
- **Claim Drops**: Claims a Drop as soon as the channel's Drops notice shows it can be claimed, as tapping its Claim button does.
- **Keep the Drops banner** (off by default): Keeps the Drops banner above the chat until you close it, instead of letting it go after a minute.

</details>
<details>
<summary>Appearance (4)</summary>

- **Use a calmer theme**: Gives Twitch's Android screens (the player, chat, settings, the bottom bar) quiet ink backgrounds, softer white text, one lilac accent and Inter type, in dark and light mode. Turn it off to bring back Twitch's original look.
- **Put player tools by the message box**: On the stream screen, puts a pinned player tool (Reload at first; up to two, or none) and a tools button next to the chat's message box, where your thumb rests. The tools button opens quality, reload, sleep timer and danmaku, plus speed, mute, lock and chapters while their features are on; Edit pins there picks which tools stay by the box. The bar takes no extra height, so the chat keeps more lines.
- **Tint the screen with the stream's color** (off by default): On the stream screen, gives the backgrounds, the message box, the player tool buttons and the accent a faint tint of the stream's own color, with a soft glow under the video at night. It looks at the video every 5 seconds, and moves to a new color over 1.2 seconds. The slider sets how strong it is.
- **Make chat names readable**: With the calmer theme on, brightens a chat name whose color is too dark to read on the chat's background (darkens it in light mode), keeping its hue.

</details>
<details>
<summary>Home and layout (18)</summary>

- **Show exact numbers** (off by default): Shows viewers, followers and other counts in full, such as 12,834 instead of 12.8K.
- **Skip the mature warning and hide content labels** (off by default): Opens streams marked for mature audiences without the warning first, and hides the content classification label on them.
- **Make dark mode backgrounds black** (off by default): In dark mode, turns the app's dark grey backgrounds pure black, which saves power on OLED screens.
- **Start on another tab** (off by default): Opens the app on the tab you choose instead of Home.
- **Hide Bits around the chat** (off by default): Hides the Bits button and picker by the chat's message box, the Bits spending trays, and the buttons to buy Bits, Get Bits above the chat among them.
- **Hide Follow button above chat** (off by default): Hides the Follow button Twitch shows in the bar above the chat on channels you don't follow. When Subscribe, Gift a Sub, and Get Bits are already hidden, the whole bar collapses.
- **Hide the paid promotion banner** (off by default): Hides the "Includes Paid Promotion" banner Twitch shows under the player while a stream is sponsored, and the same label among the stream's or video's details.
- **Tidy the bottom bar** (off by default): Hides what you tick on the bottom bar: the Create button and the tabs' labels, each on its own.
- **Stop Twitch's own vibrations** (off by default): Stops the vibrations Twitch's newer screens (such as the Home you get signed in) make with the phone's vibrator, which Android's touch vibration setting can't turn off, each on its own: the buzz when you claim channel points, tap a button or pick an item there; and its success and error buzzes.
- **Hide parts of Home** (off by default): Hides the parts of Home you tick, each on its own: Continue Watching and offline channels; Stories and stream recaps; the recommended live channels and the Live tab (with all three, the live channels you follow are what is left).
- **Hide channels and categories from recommendations**: On Twitch's newer Home screen (the one phones get), leaves the channels you list out of Home's feed and the pages of a category, and the categories you list out of Home's feed.
- **Sort the live channels you follow**: On the Home you get signed in, puts the live channels you follow in the order you choose, your favorite channels first, in the Following tab and the row of channels you follow at the top of the feed.
- **Open channels from the app icon**: Touch and hold ViolaTV's icon to open a channel from the list below in one tap. Android can also put each one on the home screen as an icon of its own: hold it in that menu and drag it out.
- **Tidy up Continue Watching** (off by default): On the Home you get signed in, leaves videos out of Continue Watching, in the Following tab and the feed's card: the videos you have watched to the end (to their last 3%, or last 2 minutes if that is longer) and the videos you list.
- **Hide the Clips tabs** (off by default): Hides the Clips tab of Home and the Clips tab of a channel's page.
- **Get notified about channels you pick** (off by default): Notifies you when a channel you list is worth watching: it is live in a game you list, its title has a word you list (such as karaoke), or two of them are playing the same game. It looks every 15 to 60 minutes, even with the app closed; a tap opens the channel, and during your sleeping hours it comes without sound or vibration. Tick Starts soon for a quiet note when one is offline near the time it usually starts that weekday, and Last night's digest for one card in the morning of last night's streams (from 18:00): who streamed, when and how long, the games, and the day's three most watched clips.
- **Hide subscription and Turbo offers**: Hides Subscribe and Gift a Sub beside Follow, above the chat, in the stream's info and on someone's profile; the player's banner of subscription deals ("Get N% Off Your Next Sub" and the like) and the "Tap Follow!" banner of free gift subs; the Turbo offers that open when the app starts and right after signing up; Turbo's offers on Home's Following tab, on your own profile and in the player during an ad; and "Ad-free viewing" on the Turbo row of Settings.
- **Watch without signing in**: While you are signed out, opens Twitch's own signed-out mode instead of stopping at the Log In / Sign Up screen: streams, videos and chat can be watched.

</details>
<details>
<summary>Privacy (13)</summary>

- **Don't let Twitch read the advertising ID** (picked in Morphe Manager): Removes Twitch's permission to read your advertising ID, so Google Play services gives it only zeros.
- **Don't keep search history** (off by default): Stops Twitch from keeping your searches on the device; recent searches no longer appear under the search field.
- **Clean shared links**: Removes the markers that tell Twitch who shared a link and from where (such as ?sr=a) from the links you share or copy.
- **Stop usage reports**: Stops the reports the app sends Twitch about how you use it, such as the screens you open, what you tap and how the video plays.
- **Stop Branch's install tracking**: Puts Branch, the service Twitch uses to learn which link or ad brought you to the app, into its own no-tracking mode, so it stops reporting your device and what you do.
- **Don't send crash reports**: Stops the app from sending Twitch reports when it crashes or runs into errors (Firebase Crashlytics), which carry details of your device.
- **Stop the freeze watchdog**: Twitch runs a watchdog that wakes the app every 5 seconds, for as long as it runs, to report when the app freezes. The report goes out as a usage report; the crash reports only note that it happened. While both "Stop usage reports" and "Don't send crash reports" are on, it reaches neither, so this stops the watchdog too.
- **Don't start Comscore**: Twitch starts Comscore, an audience measurement service, every time the app opens, whatever you chose about tracking, and the video player tells it each time it goes to the background or comes back. This keeps Comscore from starting or even loading, so nothing goes to scorecardresearch.com or zqtk.net.
- **Fetch experiments only at start**: Twitch fetches the settings of its experiments (Eppo, from assets.twitch.tv) when the app starts, then again every 15 minutes while it runs. This keeps the fetch at start and stops the repeats, so the app doesn't change how it works while you use it, or wake up in the background to fetch them.
- **Don't share what you watch with Google**: Stops Twitch from publishing the channels you watched and its recommendations to Google's own screens, such as Google Play's "Continue watching" (Google Engage), and the background job that does it every 15 minutes. A job set up before is cancelled.
- **Don't show surveys**: Keeps Sprig, the survey service Twitch uses in some countries, from starting, so it doesn't show surveys, record the screen for them, or send anything to sprig.com.
- **Don't send Nielsen measurement pings**: Stops the pings Twitch's Android player sends Nielsen (imrworldwide.com) while you watch one of the few channels Nielsen measures.
- **Hide the cookie notice**: Doesn't show Twitch's cookie consent notice, without consenting to anything.

</details>
<details>
<summary>Fixes and ViolaTV itself (11)</summary>

- **Self-repair: turn off a feature that fails**: Turns off a ViolaTV feature that hits an error, so Twitch keeps working as it would without it.
- **Receive push notifications** (picked in Morphe Manager): Lets the patched app register for Twitch's push notifications, which Google refuses for a re-signed app.
- **Check that notifications arrive** (picked in Morphe Manager): Shows at the top of these settings whether Twitch's notifications can reach this phone, and a tap on what stops them opens the Android setting that turns it back on. It looks at Google Play services, the app's registration with Google, Android's permission, Twitch's Live Now notifications and battery limits. It also lists Twitch's kinds of notifications, each a tap from its own switch, so only some can go, such as Recommended Content (channels you don't follow) and promotions.
- **Add a row to Twitch's settings** (picked in Morphe Manager): Adds a ViolaTV row right below Preferences in Twitch's settings, drawn like Twitch's own rows.
- **Show whether each feature works** (picked in Morphe Manager): Shows at the top of these settings whether each feature works on this phone now: green when it works, grey when it is off, yellow when it isn't available on this Twitch version, red when it stopped after an error. Yellow and red say why, with a report a tap away.
- **Say when a new version is out**: When a newer ViolaTV is out, says so in a line at the top of these settings. It looks at most once a day, and only when you open these settings.
- **Don't wait long at the start screen**: Moves on from Twitch's start screen after 3 seconds when Branch, the link service Twitch asks on every start, has not answered. When an ad blocker or firewall drops Branch, Twitch otherwise waits about 16 seconds.
- **Don't ask to update**: Stops Twitch from asking you to update the app from Google Play. A patched app can't be updated from Google Play; update it by patching a newer Twitch.
- **Don't let Twitch swap its screens' code**: Stops Twitch from replacing the code of its newer screens (the Home you get signed in, a channel's page, the newer player) over the air, about 20 MB from assets.twitch.tv, without an app update. ViolaTV's features were checked with the code that came with this Twitch version, so they don't stop working one day while ViolaTV stays the same. Code downloaded before stays on the phone, so turning this off brings it back.
- **Open links properly during picture in picture**: Fixes links opened while a video plays in picture in picture: the channel opens and the video goes to the mini player, instead of the old video coming back full screen.
- **Keep in-app web pages open**: Keeps Twitch's in-app web pages (Create Clip, Report, Sign up and others) open when a request they make to another site fails its certificate check, as it can behind an ad blocker or VPN that filters HTTPS.

</details>
<details>
<summary>Separate app (1)</summary>

- **Install as a separate app** (picked in Morphe Manager, off by default): Installs ViolaTV under its own package name, next to the official Twitch app, which stays untouched.

</details>
<details>
<summary>Name and icon (1)</summary>

- **Change the app's name and icon** (picked in Morphe Manager, off by default): Names the app as you choose (ViolaTV by default) and gives it ViolaTV's icon, with a themed version.

</details>

## How to use

1. Install [Morphe Manager](https://morphe.software) on your phone.
2. Add ViolaTV with the **Add to Morphe** button above.
3. Download the Twitch bundle from APKMirror ([32.5.0](https://www.apkmirror.com/apk/twitch-interactive-inc/twitch/twitch-live-streaming-32-5-0-release/), or other supported versions on [APKMirror](https://www.apkmirror.com/apk/twitch-interactive-inc/twitch/)), open it in Morphe Manager, then patch and install it.

- Back up your signing key in Morphe Manager so future updates keep your login and settings.
- To keep the official Twitch app installed next to it, also turn on **Separate app** and **App name and icon** (both are off by default).
- ViolaTV's settings are in Twitch's settings under **ViolaTV**, and in Android's app info.
- Supported Twitch versions: **32.5.0** (every feature); **32.4.0** also works, with every feature.

## Reporting a problem

In ViolaTV's settings, open **About this patch → Report a problem → GitHub**. The bug form opens with the versions, your settings and ViolaTV's log filled in, and nothing about your account, the channels you watch or what you typed.

For a problem that shows no error, turn on **Record a detailed log**, make the problem happen, then tap **Save the detailed log** and attach the file to your report. If the form doesn't open on your phone, tap **Copy** on the same screen and paste the text into a [new issue](../../issues/new/choose).

## Where ViolaTV connects

Besides Twitch, the hosts ViolaTV connects to (third-party emote images, for example) are listed with the reason for each, under **About this patch → Where ViolaTV connects**.

## Tested on

- Android 16 and 17 (phones), Android 17 (emulator)

## License

[GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) about the Morphe name.
