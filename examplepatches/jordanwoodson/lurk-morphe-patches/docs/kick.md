# Kick

## Updates and playback

Patches that change Kick’s JavaScript disable over-the-air JavaScript updates, even with their settings off.
To get Kick’s code updates, patch a newer supported version.

**Skip VOD ad sessions** uses the original video URL for recorded streams. **Mute live ads** silences and covers
a live break when the player detects one. Both are experimental. The mute patch was tested with simulated ad
signals because the signed-out test sessions received no live ads.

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

The 40.35.7 checks covered patching, hooks, player probes and signed-out startup. Signed-in screens were last checked on 40.35.4.

[Patch sources and fingerprints](../patches/src/main/kotlin/io/github/jordanwoodson/patches/kick) · [Tests](../tests/kick) · [Earlier implementation notes](https://github.com/jordanwoodson/lurk-morphe-patches/blob/88637d06c9e562c9a6f6659cae3396b5f22261a6/docs/kick.md)
