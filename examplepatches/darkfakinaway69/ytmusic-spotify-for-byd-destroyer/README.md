# YouTube Music and Spotify for BYD Destroyer

[Morphe](https://morphe.software) patches for YouTube Music and Spotify on BYD head units.

Instrument cluster only tested on a BYD Destroyer 05 (DiLink 3.0, Android 10). Other features work fine on other models. I'd like to support other cars too: if you try it on yours, [open an issue](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer/issues/new) and tell me how it went.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/darkfakinaway69)

<table>
<tr><th colspan="2">Song on the instrument cluster(Youtube music, notice the icon uses the generic icon for local songs played in BYD)</th></tr>
<tr>
<td><img src=".github/assets/cluster-song-1.jpg" alt="Instrument cluster of a BYD Destroyer 05 with the song title scrolling under the gear"></td>
<td><img src=".github/assets/cluster-song-2.jpg" alt="The same song title a moment later"></td>
</tr>
</table>

## Patches

| Patch | What it does | YouTube Music | Spotify |
|---|---|---|---|
| Live card: Now playing support | Song and lyrics in the [patched Google Maps](https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer), no ADB access needed | Yes | Yes |
| Song on the BYD instrument cluster | Song title behind the steering wheel | Yes | Yes |
| Music widgets | 11 home screen widgets | Yes | Yes |
| Assistant autoplay | [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) plays songs in the background | Yes | Yes |
| Resume playback after restart | Plays on when you start the car again, if a song was playing | | Yes |
| Player location | Player on the left or right | | Yes |
| Package name | Installs next to another Spotify | | Yes |
| Sign-in on head units | Skips sign-in steps that need Google services (experimental) | | Yes |

**YouTube Music:** recommended together with the [official Morphe patches](https://github.com/MorpheApp/morphe-patches).

## Install

1. Download one of the versions below from [APKMirror](https://www.apkmirror.com/).
2. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer`
3. Patch the app and install it. For YouTube Music, select the official Morphe patches too.
4. YouTube Music signs in through Morphe MicroG. On BYD, untick Morphe MicroG under **Disable Autostart**. Do this again after every MicroG update.

**Patched before the reset to 1.0.0 (old versions up to 1.8.2)?** Patch your apps once more, or Morphe won't tell you about new updates.

To update, patch again with the same package name and you stay signed in. For Spotify, use **Package name** or Morphe's Clone app, not both.

## App version

| App | Package | Version | Android |
|---|---|---|---|
| YouTube Music | `com.google.android.apps.youtube.music` | **9.35.54** (APK) | 8.0 or newer |
| Spotify | `com.spotify.music` | **9.2.14.22** (APKM) or **8.9.76.538** (APK, use the [nodpi](https://www.apkmirror.com/apk/spotify-ab/spotify-music-podcasts/spotify-music-and-podcasts-8-9-76-538-release/spotify-music-and-podcasts-8-9-76-538-2-android-apk-download/) variant) | 7.0 or newer |

## Credits

GPLv3: see [LICENSE](LICENSE) and [NOTICE](NOTICE). The instrument cluster patch is my own work, made by studying my car's firmware and testing on the car. The left-hand player and the idea for Resume playback after restart come from [BYD Multi Patcher](https://github.com/AR-D-R/BYD-Multi-Patcher) by AR-D-R (MIT). Package name is based on [Morphe](https://github.com/MorpheApp/morphe-patches)'s Clone app.

Not affiliated with Morphe, Google, Spotify or BYD. More apps and patches: [darkfakinaway69](https://github.com/darkfakinaway69).
