# Twitch

## Ads and playback

**Avoid stitched ads** switches to an ad-free feed at up to 360p during a live ad break when Twitch offers one.
It can start switching as soon as Twitch announces the break in the playlist. On the way back it skips any
ad segments still listed before the live video.
If the break plays, **Mute live ads** can mute and cover it until the stream returns.
With both on, Mute live ads leaves the ad-free feed alone and ends its mute when the feed starts or the stream returns.
This is kept per channel: one player moving to its ad-free feed leaves a break on another channel's player muted.
**Block client ads** and **Block display ads** handle ads requested by the app.

**Use native player** opens live channels in Twitch’s native player. Several chat and playback options only work there.
**Force ExoPlayer** changes the playback engine for supported videos and streams. Options tied to Amazon IVS,
including live ad muting and video stats, apply only when IVS is playing.

## Player

**Emotes in the picker** adds enabled providers to the picker and to suggestions after a colon.
**Autocomplete without ':'** also finds provider emotes when the picker switch is off. Twitch's own
emotes take precedence when the names match. In offline chat, the composer loads the channel’s emotes
even before the first message arrives. With **Emote and badge info** enabled, tapping a third-party
emote opens its details in Lurk.

**Hide landscape chat header** hides the header above live messages and the Chat Replay header on recorded
videos in the native player. Turning the phone upright brings the header back. **Hide chat input** applies
only to live chat.

**Hold for 2x speed** plays a video or clip at twice the speed while a finger rests on it, and goes back to the
speed it had when the finger lifts. A live stream is left alone: it has no end to speed towards, and its player
sets its own rate to stay close to live. The top and bottom edges of the video keep their own presses, and so
does chat laid over the video. On videos it takes the place of **Refresh stream**'s long press on the video
(the settings gear still refreshes). The rate is set on Amazon IVS's player, so it does nothing while
**Force ExoPlayer** plays. Checked signed out on a past broadcast in the native player (about 9 s of video in
4.6 s held), on a clip (11 s in 5.7 s) and on a live stream (unchanged); not checked in the React Native
theatre, which needs an account.

**Hide follow and notification buttons** leaves the Follow button and the heart that unfollows (always, or only
on channels you already follow) and the notification bell out of the stream info under the player and out of
chat's header. A channel's profile keeps its buttons. Follow was checked signed out; the heart and the bell
only exist for a followed channel and are covered by `bin/test-twitch-channel-buttons`, which runs Twitch's own
button states.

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
| Third-party badges | FrankerFaceZ and Chatterino provide public badge lists and images. 7TV receives the channel ID. Showing your own 7TV badge also sends your Twitch user ID. Enabling pronouns sends each visible chatter’s username to pronouns.alejo.io. |
| VOD chapters and clip downloads | Fetch chapter lists and clip download links from Twitch using the app’s client ID, without account credentials. |

**Guest chat** opens chat as a read-only guest. Video playback still uses your account when signed in.
**Avoid stitched ads** requests its backup feed as a signed-out viewer. A long break can leave the player on a signed-out session.

## Sign-in

Google sign-in can fail after the app is re-signed. Use your Twitch username and password.
If you created the account with Google, set a password on Twitch’s website first.

**Fix notifications** restores push registration after patching. If alerts are missing, check Android’s
notification permission for the copy of Twitch you use and the alert settings for the channel you follow.
Registration alone does not confirm that Twitch sent an alert or that the device received it.

## Development

Native patches match Android bytecode. Home and parts of chat also use a Hermes v99 React Native bundle.
Check both players when changing a shared feature. Twitch 32.5.0 played a live stream with chat while signed out
on Android 17. The offline composer was checked with simulated input and the Android bridge.
Signed-in Home and offline chat still need an account test.

[Patch sources and fingerprints](../patches/src/main/kotlin/io/github/jordanwoodson/patches/twitch) · [Tests](../tests/twitch) · [Earlier implementation notes](https://github.com/jordanwoodson/lurk-morphe-patches/blob/88637d06c9e562c9a6f6659cae3396b5f22261a6/docs/twitch.md)
