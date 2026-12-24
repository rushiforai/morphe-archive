# Kick

## Updates and playback

Patches that change Kick’s JavaScript disable over-the-air JavaScript updates, even with their settings off.
To get Kick’s code updates, patch a newer supported version.

**Skip VOD ad sessions** uses the original video URL for recorded streams. **Mute live ads** silences and covers
a live break when the player detects one. Both are experimental. The mute patch was tested with simulated ad
signals because the signed-out test sessions received no live ads. It listens for two signals: ad markers (SCTE-35)
in the stream itself, and the ad events of the MediaTailor session that Kick's player only keeps while Datazoom runs.
**Disable analytics** blocks Datazoom, so with it on only the markers in the stream are left.

**Fix chat replay** makes a recorded stream's chat follow the video. Kick loads chat in five-second windows, but
only asks for a window while the playback position is an exact multiple of five seconds, to the millisecond. That
almost never happens, so the replay stays as it was when the video opened. Kick also keeps the 50 newest loaded
messages before it drops the ones after the position, so the replay is empty after seeking back. With the switch on,
each window is asked for once as playback reaches it and the replay shows the last 50 messages up to the position.
Off, or with Lurk paused, the replay is Kick's own.

It was checked signed out on recorded streams from three channels, next to the unpatched app: the replay follows
playback, seeking forward and back, pausing, and leaving for the mini player and returning. The patched app sent
one request per five seconds of playback and none while paused or in the mini player. Two limits are Kick's:
its server answered with at most 25 messages per window, so a busy chat shows fewer messages than were sent, and
the time spent in the mini player leaves a gap in the replay.

**Default video quality** sets a ceiling, not a fixed quality. Kick's own Auto stops at 720p, and a quality picked
in the player is a ceiling too; signed out, 1080p can't be picked. With the patch at 1080p a stream starts, and
Auto runs, with 1080p allowed, and Kick's player still goes lower when its bandwidth estimate says so. The workspace
emulator's decoders don't take 720p60 or 1080p60: Kick plays 480p there whatever is picked.

On mobile data the separate limit applies to how a stream starts and to Auto. A quality picked in the player is
kept as picked, until Auto is chosen again or another stream starts.

**Keep the chosen quality** makes a pick the smallest quality as well as the largest, and starts the next streams,
videos and clips with it, on mobile data no higher than that limit. A stream without that quality plays the next one
below, or its lowest. Kick's quality menu ticks what is kept. When the player stalls twice within a minute, or doesn't
play for eight seconds, it goes down one quality, and tries the pick again after two minutes without a stall, then
four, up to half an hour. That was checked on the emulator with Android's own download limit
(`settings put global ingress_rate_limit_bytes_per_second 125000`, `-1` lifts it): at 1 Mbit/s a live stream kept at
480p went down to 360p and played on. With the switch off it stayed at 480p and froze, and so did Auto at 0.7 Mbit/s,
which fell behind the live window. `adb emu network speed` is no use for this: it cuts the stream off altogether. The
emulator often garbles the picture after a change of quality, with the switch off too.

**Reconnect after an outage** (off until you turn it on) keeps the player waiting while the network is gone, for five minutes at most. Kick's
player gives up after about ten seconds without one: the error has only a Close button and stays when the network is
back, in the unpatched app too. A live stream has moved on by then, so the player goes back to its live edge; a recording
plays on where it stopped. A refusal by the server still ends playback at once. Checked on the emulator with Wi-Fi and
mobile data off for 25 and 100 seconds during a live stream. Kick's chat page reloads itself while there is no network, so chat
shows "Error while loading chat" afterwards until you tap **Try again**, with or without Lurk.

**Default playback speed** and **Remember playback speed** set the speed the first time a video or clip is ready to
play, and Kick's speed menu shows it. A speed picked in the menu stands until the app closes its player. Live
streams play at 1x, also while rewound: any faster and they run into the live edge.

**Hold for 2x speed** and **Refresh stream** are the same long press on the video. While a video or clip plays the hold
speeds it up; on a live stream, or while a video is paused, it refreshes. Kick's sheets (settings, quality) are screens
of their own over the player's, and a touch while one is open is left to it: in landscape it lies over the video.
A live stream's address holds for ten minutes (`exp` in its token). The stream plays on after that, but loading the
address again is refused, so Refresh stream then has Kick's own code fetch a new one, through the player's
`sourceReloadRequested` event. A recording's address names no end; whether it has one after hours wasn't tested.

**Audio interruptions** decides which losses of Android's audio focus reach Kick's player, which pauses on every one
and doesn't resume by itself. After an ignored loss Android reports no further one until the next play, not even for a
call, so Lurk looks for a call once a second until then. It was checked on the emulator with another program taking the
focus, for a moment and for good, and with a simulated incoming call.

**Force landscape** presses Kick's own rotate button when a player screen opens, so the button and the sensor go on
working, and releases that lock when the screen closes. Chat-only mode stays upright. Kick doesn't manage the
orientation on tablets, so nothing changes there. `tests/kick/verify_orientation.py` runs the edited functions with
Kick's orientation store.

## Navigation

**Fix Back on Home** lets Android leave Kick when you press Back on Home. If you open Search from Home,
the first press returns to Home and the next leaves Kick. The switch is on by default. Restart Kick after
changing it.

**Fix channel links** opens links to channels whose name has the same character four times or more in a row, such as
name2222. Kick takes no such name for a channel and hands the link back to Android. The unpatched app then gets it again,
over and over, and stays on Home; a patched one isn't the verified app for kick.com links, so the browser opens. On
23 December 2026, 2 of 255 live channels had such a name. The switch is on by default. Restart Kick after changing it.

**No automatic feed refresh** keeps lists and pages as they were when you come back to Kick. Kick reloads everything on
screen when it was in the background for more than five minutes; that is the only reload it does by itself. Pulling
down still refreshes.

## System bars

**System navigation bar** changes what Android draws behind its Back, Home and Recents buttons. Kick draws under
the bar and leaves Android's contrast protection on, so with three-button navigation Android adds a translucent
sheet: white when Kick started in the light system theme, dark in the dark theme. *Transparent* removes the sheet.
*Black translucent* keeps Android's dark sheet in both themes. Both use light buttons. The default, *Kick's own*,
changes nothing. Gesture navigation has no sheet, so the choice shows no difference there. The space Kick leaves
for the bar isn't changed.

It was checked on an Android 16 emulator with three-button and gesture navigation, in the light and dark theme:
Home, search, a live stream with chat, full screen, and the keyboard open in chat and search. On Android 17, Home was checked
with three-button navigation in the light theme. Someone reports that the light sheet stays on a Samsung phone with
Android 17 (One UI 9). No Samsung was at hand, so Lurk now styles each window again when it comes to the front, and with
**Debug logging** on the `system navigation bar` lines say what the window had. It wasn't checked on
Android 10 to 15, where React Native sets its windows up the same way. Android 7 to 9 have no such sheet, and the
choice changes nothing there. Kick's pop-up windows get the same call, but none could be opened signed out, so only
the emitted code was checked for them.

## Foldables

**Tabletop mode** is for a foldable that is half open with the fold lying across the screen, like a laptop.
Kick shows its side-by-side layout there, with the video centred over the fold. With the switch on, the stream
stays on the upright half and chat starts under the fold. Flat, closed or held like a book, Kick is unchanged.

The patch reads the fold from Android's window library on the device. Kick picks its layout from the motion
sensor, or from the screen orientation on devices without one, so in tabletop mode both report upright and
React Native is given the narrower window. It was checked on an emulated foldable with the Pixel 11 Pro Fold's
screens (`bin/emu --fold`), not on a real device.

## App font

**App font** draws the whole app in the phone's own font or in a TTF or OTF file of yours, in place of Kick's font. Bold and
italic text stays so: a variable font gets the weight set, any other font is thickened or slanted by Android.
**Emojis** does the same for emojis with a font file that has them. Kick's chat is a web page: its text follows
**Chat font** instead, and it takes an emoji font of up to 16 MB.

Both files can be up to 64 MB, and Lurk copies them into the app. Android can't load WOFF files. Icons, pictures of text and
the app's web pages keep their look. The fonts need Android 10; an emoji font together with Kick's own font needs Android 12.
Emojis that Kick draws as pictures, such as emotes, don't change. Settings exports don't hold the files, and a root mount
install can't pick one.

## Privacy and chat

- **Disable analytics** blocks Firebase Analytics, Insider, Datadog, Mux, Datazoom and Google PAL requests.
  Kick still receives the playback request. The optional device fingerprinting block can interfere with sign-up and age checks.
- **Hide streams** shortens the lists Kick's servers send: Home, Browse, category pages, clips and the streams a search finds.
  Hidden categories lose their tiles too. Search still finds hidden channels and categories, and a category you open
  yourself shows its streams. The suggestions under the search field don't name a stream's category, so only channels
  and words count there. The lists of a signed-in Home are covered by Kick's code but weren't seen signed in.
- **Guest chat** opens chat without your sign-in token. Posting is disabled. Playback and Kick’s own live connection can still identify you.
- **Chat font** draws chat in the phone's own font (the phone maker's, or Roboto), or in Android's condensed, serif or monospace font.
  Kick's own font, Inter, is downloaded from Google Fonts. **Your own font file** takes a TTF, OTF or WOFF file of up to 16 MB, which Lurk
  copies into the app. A file with only emojis or icons is used for those, and the text keeps Kick's font. Settings exports
  don't hold the file, and a root mount install can't pick one.
- **Third-party emotes** and **Third-party badges** send the channel owner’s Kick ID to 7TV.
  A connection stays open for live updates while chat is open. Images come from 7TV’s CDN.

**Highlight mentions** in **Chat filters** needs to know your username, so it does nothing signed out or with
**Guest chat** on, which hides your account from the chat page.

## Sign-in

**"Something went wrong! Please try again later."** has a different cause for each way to sign in. No Lurk patch was
found to cause it.

- **Google** needs [MicroG RE](https://github.com/MorpheApp/MicroG-RE), the microG build that Morphe's YouTube patches use,
  except on a root mount install. Kick asks Google Play services for the account, and Google ties Kick's client to the
  package name and to Kick's own signing key. Patching signs the app with your key. With microG installed, **Google
  sign-in** sends the request there, and microG asks Google with Kick's original name and certificate. On 22 December
  2026 the request opened microG's account screen on an emulator. The emulator has no Google account, so a finished
  sign-in has not been tested. Without microG, use your email address or handle, with **Forgot your password?** if the
  account never had a password.
- **Email or handle** shows it only when no answer came back: no connection, or a VPN, private DNS, ad blocker or
  firewall that blocks `kick.com`. A refusal by Kick's server reads "Incorrect account details" instead, whatever its
  reason was: 400, 401, 403, 422, 429 and 500 all gave that message. After the emailed code, a request that gets no
  answer shows nothing at all.

On 22 December 2026 one made-up address was tried once each on the unpatched app, the unpatched app signed with another key,
the default patches, the same with **Block device fingerprinting** on, a **Clone app** copy, and Lurk 1.25.1 with Kick
40.35.9. Kick's server gave all six the same answer, "Incorrect account details". With a stand-in for Kick's server on
the same machine, the whole sign-in (password, code, account) then worked the same in the unpatched app and with the default patches,
and both sent the headers of Kick's protection service (Kasada). A real account was not tried.

**Becoming a guest again.** Kick keeps one token and has no refresh for it. At start it asks its server for the account
(`/api/v1/user`), and any answer other than the account shows you as a guest while the token stays. Kick then asks again
by itself at every change of the network, which on Wi-Fi includes the signal strength: every few seconds on the emulator. With
the stand-in server the avatar was back within 15 seconds after errors 401 and 500 ended. Someone who stays a guest
is therefore being refused by Kick's server each time. No Lurk patch changes that request or its answer.

To see which it is, turn on **Advanced › Debug logging**, restart Kick and read `adb logcat -s lurk`. The `account:`
lines give the status of each sign-in and account request, or say that no answer came. They hold no address or token.

## Development

Kick uses Hermes v99 for its interface, Media3 ExoPlayer for playback and a WebView for live chat.
A change to Kick’s chat page can affect chat patches even when the APK version stays the same.

Use the x86_64 split on the workspace emulator. With an ARM-only build, SoLoader can fail at startup.
For that test install, extract its original ARM libraries into the app’s native-library directory so Android’s translation layer can load them.

The 40.35.11 checks covered patching, hooks, Hermes/module checks, probes and signed-out startup. Signed-in screens were last checked on 40.35.4.

[Patch sources and fingerprints](../patches/src/main/kotlin/io/github/jordanwoodson/patches/kick) · [Tests](../tests/kick) · [Earlier implementation notes](https://github.com/jordanwoodson/lurk-morphe-patches/blob/88637d06c9e562c9a6f6659cae3396b5f22261a6/docs/kick.md)
