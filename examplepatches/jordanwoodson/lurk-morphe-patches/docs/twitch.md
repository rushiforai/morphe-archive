# Twitch

## Ads and playback

**Avoid stitched ads** switches to an ad-free feed at up to 360p during a live ad break when Twitch offers one.
If the break plays, **Mute live ads** can mute and cover it until the stream returns.
**Block client ads** and **Block display ads** handle ads requested by the app.

**Use native player** opens live channels in Twitch’s native player. Several chat and playback options only work there.
**Force ExoPlayer** changes the playback engine for supported videos and streams. Options tied to Amazon IVS,
including live ad muting and video stats, apply only when IVS is playing.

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

## Development

Native patches match Android bytecode. Home and parts of chat also use a Hermes v98 React Native bundle.
Check both players when changing a shared feature. The signed-in Home feed was not tested on the 32.2.0 emulator.

[Patch sources and fingerprints](../patches/src/main/kotlin/io/github/jordanwoodson/patches/twitch) · [Tests](../tests/twitch) · [Earlier implementation notes](https://github.com/jordanwoodson/lurk-morphe-patches/blob/88637d06c9e562c9a6f6659cae3396b5f22261a6/docs/twitch.md)
