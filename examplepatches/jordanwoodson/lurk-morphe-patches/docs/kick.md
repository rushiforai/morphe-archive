# Kick

## Updates and playback

Patches that change Kick’s JavaScript disable over-the-air JavaScript updates, even with their settings off.
To get Kick’s code updates, patch a newer supported version.

**Skip VOD ad sessions** uses the original video URL for recorded streams. **Mute live ads** silences and covers
a live break when the player detects one. Both are experimental. The mute patch was tested with simulated ad
signals because the signed-out test sessions received no live ads.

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
Auto runs, with 1080p allowed, and Kick's player still goes lower when its bandwidth estimate says so. Lurk doesn't
pin a quality yet. A pinned stream stalls where an adaptive one drops, so it needs a way out that has been tested
on a slow connection, and the workspace emulator's decoders don't take 720p60 or 1080p60: Kick plays 480p there
whatever is picked.

On mobile data the separate limit applies to how a stream starts and to Auto. A quality picked in the player is
kept as picked, until Auto is chosen again or another stream starts.

## Navigation

**Fix Back on Home** lets Android leave Kick when you press Back on Home. If you open Search from Home,
the first press returns to Home and the next leaves Kick. The switch is on by default. Restart Kick after
changing it.

## System bars

**System navigation bar** changes what Android draws behind its Back, Home and Recents buttons. Kick draws under
the bar and leaves Android's contrast protection on, so with three-button navigation Android adds a translucent
sheet: white when Kick started in the light system theme, dark in the dark theme. *Transparent* removes the sheet.
*Black translucent* keeps Android's dark sheet in both themes. Both use light buttons. The default, *Kick's own*,
changes nothing. Gesture navigation has no sheet, so the choice shows no difference there. The space Kick leaves
for the bar isn't changed.

It was checked on an Android 16 emulator with three-button and gesture navigation, in the light and dark theme:
Home, search, a live stream with chat, full screen, and the keyboard open in chat and search. It wasn't checked on
Android 10 to 15, where React Native sets its windows up the same way. Its pop-up windows get the same call, but
none could be opened signed out, so only the emitted code was checked for them.

## Foldables

**Tabletop mode** is for a foldable that is half open with the fold lying across the screen, like a laptop.
Kick shows its side-by-side layout there, with the video centred over the fold. With the switch on, the stream
stays on the upright half and chat starts under the fold. Flat, closed or held like a book, Kick is unchanged.

The patch reads the fold from Android's window library on the device. Kick picks its layout from the motion
sensor, or from the screen orientation on devices without one, so in tabletop mode both report upright and
React Native is given the narrower window. It was checked on an emulated foldable with the Pixel 11 Pro Fold's
screens (`bin/emu --fold`), not on a real device.

## Privacy and chat

- **Disable analytics** blocks Firebase Analytics, Insider, Datadog, Mux, Datazoom and Google PAL requests.
  Kick still receives the playback request. The optional device fingerprinting block can interfere with sign-up and age checks.
- **Guest chat** opens chat without your sign-in token. Posting is disabled. Playback and Kick’s own live connection can still identify you.
- **Third-party emotes** and **Third-party badges** send the channel owner’s Kick ID to 7TV.
  A connection stays open for live updates while chat is open. Images come from 7TV’s CDN.

## Development

Kick uses Hermes v99 for its interface, Media3 ExoPlayer for playback and a WebView for live chat.
A change to Kick’s chat page can affect chat patches even when the APK version stays the same.

Use the x86_64 split on the workspace emulator. With an ARM-only build, SoLoader can fail at startup.
For that test install, extract its original ARM libraries into the app’s native-library directory so Android’s translation layer can load them.

The 40.35.11 checks covered patching, hooks, Hermes/module checks, probes and signed-out startup. Signed-in screens were last checked on 40.35.4.

[Patch sources and fingerprints](../patches/src/main/kotlin/io/github/jordanwoodson/patches/kick) · [Tests](../tests/kick) · [Earlier implementation notes](https://github.com/jordanwoodson/lurk-morphe-patches/blob/88637d06c9e562c9a6f6659cae3396b5f22261a6/docs/kick.md)
