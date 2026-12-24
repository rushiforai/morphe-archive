# Twitch

## Ads and playback

**Avoid stitched ads** switches to an ad-free feed at up to 360p during a live ad break when Twitch offers one.
It can start switching as soon as Twitch announces the break in the playlist. On the way back it skips any
ad segments still listed before the live video.
In December 2026 Twitch put the same break into that feed too in every break measured signed out, so expect most
breaks to play. Lurk tries again every 15 seconds during a break.
If the break plays, **Mute live ads** can mute and cover it until the stream returns.
With both on, Mute live ads leaves the ad-free feed alone and ends its mute when the feed starts or the stream returns.
A feed that starts without ads can still get them a few seconds later. The player then stays on it, and Mute live ads mutes and
covers those ads until the stream is back.
This is kept per channel: one player moving to its ad-free feed leaves a break on another channel's player muted.
**Block client ads** and **Block display ads** handle ads requested by the app.

**Use native player** opens live channels in Twitch’s native player. Several chat and playback options only work there.
On one phone (POCO F1, Android 15) Twitch crashed in that player and not in the other (issue 142). So when Twitch crashes
twice in a row within a minute of opening a stream there, Lurk turns this switch off, says so at the next start and leaves
everything else on. It only counts where the switch changed the player: guests always get the native one.
**Force ExoPlayer** changes the playback engine for supported videos and streams. Options tied to Amazon IVS,
including live ad muting and video stats, apply only when IVS is playing. Left alone, ExoPlayer plays Twitch's live
streams three target durations (18 seconds) before the playlist's end, about 20 seconds behind the broadcast. Lurk
starts it 8 seconds before the end and has it load the playlist every 2 seconds instead of every 6. Measured signed
out in the emulator on public channels: 18 to 23 seconds behind before, 6 to 13 after, with no stall in runs of 75
seconds to 3 minutes. One channel was down to 1.5 seconds of loaded video at its lowest, so a weak connection can stall
sooner than before.

## Player

**Favorite emotes** puts a Favorites section at the top of the picker, above Frequently used and the channel's own
emotes; Twitch's tabs still scroll to those. The picker needs an account, so this is checked with Twitch's own classes
in `bin/test-twitch-emotes` and nobody has seen it on screen.
The card Twitch opens when you tap one of its emotes in chat gets a row that adds the emote to Favorites or removes it.
A subscriber emote of a channel you aren't subscribed to gets no row, because Twitch would send it as plain text. The
row was checked in Twitch's own layout by the same script; the card needs an account too.
**Emotes in the picker** adds enabled providers to the picker and to suggestions after a colon.
**Autocomplete without ':'** also finds provider emotes when the picker switch is off. Twitch's own
emotes take precedence when the names match. In offline chat, the composer loads the channel’s emotes
even before the first message arrives. With **Emote and badge info** enabled, tapping a third-party
emote opens its details in Lurk.
**Overlay emotes** draws 7TV's zero-width emotes and BetterTTV's eight global ones over the emote before them.
**7TV name paints** draws a chatter's name with the colors, image and glow they chose on 7TV; it arrives on the badge
connection, so no chatter is looked up. Moving paints show a still picture. Both act on native chat only: the channel
page's Chat section and other React Native chat show the emotes side by side and plain names.

The native picker shows a channel's follower emotes with a heart until Twitch lists them among the viewer's own
emotes, which it doesn't do for every follower (issue 80). With **Use native player** on, Lurk unlocks them when the
chat has confirmed, through Twitch's own answer or its follow message, that the viewer follows that channel. It has no
switch of its own, never unlocks subscriber emotes, and locks them again after an unfollow. Sending one is still
Twitch's decision. The picker needs an account: `bin/test-twitch-emotes` runs Twitch's own chat state and picker
classes for a follower, someone who doesn't follow, an unfollow and a change of channel; nobody has seen it on screen.

**Hold backspace** keeps deleting while you hold the picker's backspace button. **Delete whole emotes** makes a tap on
it delete the emote name before the cursor, with the space after it; anything that isn't an emote the picker lists or
an enabled provider has still loses one character. Held, it deletes four emotes a second. Both work in live chat, chat
drawers and whispers. The composer for a cheer message and the feed pager's own composer still lose one character per
tap.
Checked with Twitch's own handlers of the button in `bin/test-twitch-backspace`; the picker needs an account, so nobody
has seen it on screen.

**Hide landscape chat header** hides the header above live messages and the Chat Replay header on recorded
videos. Turning the phone upright brings the header back. **Hide chat input** applies only to live chat.
In the React Native theatre, which signed-in viewers get from Home, "landscape" means chat beside the video: chat over
the video has no header there and keeps its message box unless you choose Always. That theatre's half is covered by
`bin/test-twitch-interface-hermes`, which runs Twitch's edited code.

**Hide chat mode button** and **Chat mode button: selected modes only** work in the native player and in the React
Native theatre, checked the same way.

**Compact stream info** covers both players. In the React Native theatre `chat.js` moves the extensions icon and the
channel buttons beside the title when the bar shows in landscape, and Hide category also leaves out the tags. On the
emulator's cover display the bar went from 446 to 338 of 1080 pixels, and to 195 with Hide category. Only Follow was
seen there; the bell, Gift a Sub and Subscribe need an account and are covered by `tests/twitch/test_channel_metadata.js`.

**Landscape chat width** and **Landscape chat background** follow Twitch 32.5.0's own layout in the React Native
theatre: the width changes `resolveColumnSplit`, which the video, the chat column and the zoom all read, and the
background clears the fills of the column, the chat area and the CHAT label. The message box keeps Twitch's fill.

The React Native theatre opens signed out in a local test build: a patch, never committed, that makes
`RNTheatreRouteDecisionKt.rnTheatreRouteDecision` return `Route`. Seen on screen that way on 2026-12-22 (Twitch 32.5.0,
emulator): timestamps, 7TV, BTTV and FFZ emotes, text size, alternating rows, highlighted words, deleted messages, chat
over the video, landscape chat width and background, Hide landscape chat header, Hide chat input, Hide chat mode button
and Compact stream info. What needs an account there (writing, the emote picker, followed channels) still has only its
scripts.

**Hold for 2x speed** plays a video or clip at twice the speed while a finger rests on it, and goes back to the
speed it had when the finger lifts. A live stream is left alone: it has no end to speed towards, and its player
sets its own rate to stay close to live. The top and bottom edges of the video keep their own presses, and so
does chat laid over the video. On videos it takes the place of **Refresh stream**'s long press on the video
(the settings gear still refreshes). The rate is set on Amazon IVS's player, so it does nothing while
**Force ExoPlayer** plays. Checked signed out on a past broadcast in the native player (about 9 s of video in
4.6 s held), on a clip (11 s in 5.7 s) and on a live stream (unchanged); not checked in the React Native
theatre, which needs an account.

**Hide shared chat label** removes the row under the player that names the channels sharing the chat ("Sharing Chat
with", and "Live and Sharing Chat with" when they are also live together). "Live with", for guests without a shared
chat, stays. Seen working signed out on live shared chats in both players.

**Reload chat history** is for the new layout. Twitch answers a chat's recent messages from its cache once it has
loaded them, so leaving an offline channel's Chat section and coming back dropped everything posted in between. With
the switch on (the default) each opening asks Twitch again. Checked by running the edited code, not with an account.

**Double tap to seek** skips back or forward when you double tap the left or right third of a past broadcast, by the
**VOD skip interval** (Twitch's own is 10 seconds back and 30 forward). Each further tap there skips again. In the
middle, and on live streams, a double tap still changes the chat mode. Twitch has this gesture itself, for signed-in
accounts in an experiment that also adds swipes and a new layout; the patch opens only the double tap. Checked
signed out on a past broadcast in the native player, upright and in landscape. Not checked in the React Native
theatre, which needs an account.

**Default playback speed** and **Remember playback speed** set the speed past broadcasts start at: a fixed one, or the
one you last picked in the player's options. They change the speed the theatre's player settings start with, so the
options show it too, and it holds when the player goes to audio only (Twitch goes back to 1x there). A hold for 2x is
not a pick. Live streams and clips stay at 1x. Checked signed out in the native player by timing the video at 1x,
1.25x, 1.5x and 1.75x, also after a restart. The React Native theatre has its own speed for rewound live streams, which
they leave alone.

**Audio interruptions** sets what Twitch does when another app plays sound: pause as Twitch does, play on during short
sounds such as a navigation voice, or play on always. A call always pauses, also when another app took the sound
before it, and Twitch's own players still take the sound from each other. When Android asks
Twitch to be quieter for a moment, Twitch still turns itself down. Checked signed out in the native player with
another app taking the sound for a while and for good, and with a call on the emulator. The React Native player's own
listener is run by `bin/test-twitch-playback`; nobody has seen it on a screen, since that player needs an account.

**Stop raid redirects** keeps you on a channel that raids another. Twitch joins every viewer to a raid when it is
announced and takes along whoever hasn't tapped Leave. With the switch on nobody is joined by Twitch itself, so the
raid's message offers Join, and only a tap on it takes you along. The moderator view still follows a raid. In the React
Native theatre a streamer who raids from their own channel stays there too. A raid can't be started for a test and
needs an account to join, so nobody has seen this on a screen: `bin/test-twitch-raids` runs the two native theatres'
own code on ART, and `bin/test-twitch-interface-hermes` runs the React Native theatre's edited code.

**Hide follow and notification buttons** leaves the Follow button and the heart that unfollows (always, or only
on channels you already follow) and the notification bell out of the stream info under the player and out of
chat's header. A channel's profile keeps its buttons. Follow was checked signed out; the heart and the bell
only exist for a followed channel and are covered by `bin/test-twitch-channel-buttons`, which runs Twitch's own
button states.

**No automatic picture-in-picture** (`no_auto_pip`) keeps Twitch from opening the floating window when you leave the app, as
the switch of the same name does in Kick. Twitch has a switch of its own: **Pop Out** in the player's options (the gear, under
External Playback Options), also as **Automatically Pop-out Player** in Twitch's settings under Preferences. Lurk's answers
"off" wherever Twitch reads that one, so while it's on, Twitch's shows off and changing it does nothing until Lurk's is off
again. When no window opens, **Background audio** decides whether the sound goes on; at Twitch's default, leaving the app stops the
stream. Checked signed out on Android 17 in the emulator, in the native player and, with the test build described above, in the React
Native theatre.

**Audio button in picture-in-picture** puts a headphones button beside pause or play in the native player's
picture-in-picture window. It closes the window and the stream keeps playing as audio with Twitch's playback
notification, the way leaving the app does with picture-in-picture off. Opening Twitch again shows the stream in
the theatre. Until then Twitch's "Continue Playing Audio in the Background" counts as Always, so the audio also
keeps going if that choice is Never or headphones only. The window's own close button still stops the stream.
Twitch shows no buttons in the window behind a mature-content warning, so this one is missing there too. Turned on
during a stream, it appears with the next pause and play or the next stream. Checked signed out on Android 16 in
the emulator: five presses on two live channels (two in a row without restarting Twitch) and one while paused.
Not checked in the React Native theatre, which needs an account and has a picture-in-picture window of its own
without the button.

**Hide Home's tab row** leaves out the Following, Live and Clips tabs at the top of Home, always or only when one tab
is left. Swiping sideways still changes the page. Native Home (tablets and the inner display of a foldable) already
hides the row of a single tab, so there only Always changes something. In React Native Home one tab is left when
**Hide Clips** and **Hide Live tab** are both on. The Stories button keeps its place. Checked signed out in both.

**Hide streams** takes streams, videos and clips out of Home, Browse, category pages and search results by channel,
category or a word in the title or tags. Twitch draws these lists in many places, native and React Native, so the
items are taken out of the answers of its GraphQL server, where the app's one HTTP client (OkHttp) finishes a
request. Only the lists named in `TwitchLists` are looked at; everything else goes through unread. Following and
channel pages stay whole, the categories themselves stay in Browse, and a hidden category still shows its streams when
you open its page. A channel you search for by name is left out only when the channel itself is hidden. A change
applies when a list loads again.

Limits: the recaps on a category page stay. When a word (such as "English", which matches the language tag) or a category
would hide a whole page of a list that has more, one item stays: without it the list would end there, and native Home,
whose pages have seven items, would stay on its loading picture. A channel hidden by name never stays. Checked signed out: Live
Channels, a category page and the native Home on the inner display. React Native Home needs an account, and Twitch
refuses searches from an emulator, so for those `tests/twitch/test_lists.py` checks answers in the shape the app
asks for, and `bin/test-twitch-lists` runs the hook with the app's own HTTP classes.

**No automatic feed refresh** keeps Home and Browse as they are when you come back to the app. Twitch empties and loads
Home again after 15 minutes away, Browse and a category's page after 5, and a category's Clips every time, so the list
jumps to a new top. The native lists each ask a timer (`TwitchFeedRefresh` answers for it), the Clips page starts
listening to its list again when it comes back (it now keeps listening), and React Native Home has one hook for it,
which the switch leaves out. Pulling down still loads a list, and Following and the notifications keep updating. A
channel's list of videos shares its code with a category's and stays too. Browse is made anew when you switch to it
from another tab, so it loads then as before. Checked signed out: Browse, a category's three lists and the native Home
on the inner display. React Native Home needs an account, so its hook is run by `tests/twitch/FeedRefreshProbe.kt`.

**Use the camera cutout area** (`ignore_cutout`) shares its hooks and `TwitchFillScreen` with Fill screen. Twitch pads the native theatre by the cutout; while the player touches the cutout's strip in landscape, that padding goes and everything but the video is padded instead. Without Fill screen nothing is cropped. Chat on the camera's side keeps Twitch's layout. Turning the phone half way round doesn't size the player again, so the insets listener checks again too: test both landscape directions, with chat beside the video and in full screen. The React Native theatre already uses the strip in full screen. Beside chat it keeps clear of the camera, and the switch doesn't change that.

## App font

**App font** draws the whole app in the phone's own font or in a TTF or OTF file of yours, in place of Twitch's font. Bold and
italic text stays so: a variable font gets the weight set, any other font is thickened or slanted by Android.
**Emojis** does the same for emojis with a font file that has them. Chat uses both.

Both files can be up to 64 MB, and Lurk copies them into the app. Android can't load WOFF files. Icons, pictures of text and
the app's web pages keep their look. The fonts need Android 10; an emoji font together with Twitch's own font needs Android 12.
Emojis that Twitch draws as pictures, such as emotes, don't change. Settings exports don't hold the files, and a root mount
install can't pick one.

## Foldables

**Tabletop mode** is for a foldable that is half open with the fold lying across the screen, like a laptop.
Twitch plays full screen there, with the video centred over the fold. With the switch on, the stream stays on
the upright half and chat starts under the fold. Flat, closed or held like a book, Twitch is unchanged.

The patch reads the fold from Android's window library on the device and has Twitch's own "is the device
upright" check answer yes in that posture. It covers the native player, which is what a signed-out viewer and
**Use native player** get. It was checked signed out on an emulated foldable with the Pixel 11 Pro Fold's
screens (`bin/emu --fold`), not on a real device, and not in the React Native theatre.

## Privacy

| Feature | What it sends |
| --- | --- |
| Disable analytics | Blocks app analytics and crash reports. Watch time goes to Twitch by default for points, streaks and Drops. Auto-claiming points or Drops also enables that event. Embedded Twitch pages can still report events. |
| Playlist proxy | Your proxy sees the channel and when you watch. A URL containing `{channel}` sends only the channel name. Other formats also send your signed playback token. An HTTP proxy sends this unencrypted. |
| Third-party emotes | Enabled providers receive the channel ID and serve emote images. If FrankerFaceZ is unavailable, BetterTTV receives the channel ID for its cached copy. |
| Third-party badges | FrankerFaceZ and Chatterino provide public badge lists and images. 7TV receives the channel ID. Showing your own 7TV badge also sends your Twitch user ID; showing your own name paint sends it every five minutes while chat is active. Name paint images load from 7TV. Enabling pronouns sends each visible chatter’s username to pronouns.alejo.io. |
| VOD chapters and clip downloads | Fetch chapter lists and clip download links from Twitch using the app’s client ID, without account credentials. |

While your playlist proxy doesn’t answer, streams show Twitch’s “Network error” with a retry button. Lurk doesn’t go around the
proxy: turn **Playlist proxy** off to watch without it. Lurk’s own requests, such as the emote and badge lists, use your
network’s HTTP proxy, if it has one.

**Guest chat** opens chat as a read-only guest. Video playback still uses your account when signed in.
**Avoid stitched ads** requests its backup feed as a signed-out viewer. A long break can leave the player on a signed-out session.

## Sign-in

Google only signs an app in with the package name and certificate its developer registered, and patching signs the app again.
**Google sign-in** therefore asks [MicroG RE](https://github.com/MorpheApp/MicroG-RE), the microG build that Morphe’s YouTube
patches use, when it is installed. **Continue with Google** then opens microG, where you add your Google account or pick one
that is already there. Only this sign-in goes to microG: saved passwords and passkeys stay with Android, everything else with
Google Play services. A root mount install keeps Twitch’s own signature and doesn’t need it.

On 22 December 2026 Twitch’s request opened microG’s account screen on an emulator, and cancelling it led back to the login
page. The emulator has no Google account, so a finished sign-in has not been tested.

Without microG, use your Twitch username and password. If you created the account with Google, set a password on Twitch’s
website first.

**Watch without signing in** opens the main screen without an account. On a phone Twitch’s Home is then its React Native
version, which has nothing for a guest but “Log in to see your feed”: Twitch itself never gets there, because it asks for an
account first. So a guest gets native Home, the one tablets have, with live streams. Signed in, Home is the version Twitch
chose. Checked signed out on a phone-sized screen: Home, Browse and back, a cold start, and folding and unfolding.

**Fix notifications** restores push registration after patching. If alerts are missing, check Android’s
notification permission for the copy of Twitch you use and the alert settings for the channel you follow.
Registration alone does not confirm that Twitch sent an alert or that the device received it.

## Development

Native patches match Android bytecode. Home and parts of chat also use a Hermes v99 React Native bundle.
Check both players when changing a shared feature. Twitch 32.5.0 played a live stream with chat while signed out
on Android 17. The offline composer was checked with simulated input and the Android bridge.
Signed-in Home and offline chat still need an account test.

When something of Lurk's fails in the native player, on the screen or in the background, it is skipped, Twitch goes on
without it, and the log names it once ("failed and was skipped", tag `lurk`). `bin/test-twitch-theatre` opens live
channels on the installed app over and over with another screen size, text size, notch, dark mode and navigation bar
each round, turns the screen and goes through picture-in-picture, and fails on a crash or on such a line.

[Patch sources and fingerprints](../patches/src/main/kotlin/io/github/jordanwoodson/patches/twitch) · [Tests](../tests/twitch) · [Earlier implementation notes](https://github.com/jordanwoodson/lurk-morphe-patches/blob/88637d06c9e562c9a6f6659cae3396b5f22261a6/docs/twitch.md)
