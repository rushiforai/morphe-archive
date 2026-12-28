# Changelog

## 1.8.0

### New

- **Music widgets** for **Spotify 9.2.14.22**: the same 11 home screen widgets (**Song strip**, **Player**, **Big cover**, **Tall cover**, **Song and keys**, **Lyrics and keys**, **Karaoke bar**, **Up next**, **Player and up next**, **Quick picks** and **Music dashboard**) are now available for Spotify as well as YouTube Music. On Spotify they connect to `SpotifyMediaBrowserService` (as `com.waze`), route playback commands under that caller name, match like / shuffle / repeat custom actions by whole words, read Spotify's own lyrics via the shared `SpotifyLyrics` hook (safe alongside **Live card: Now playing support**), and browse quick picks from Spotify's media browser. Patch Spotify again to get them.

## 1.7.0

### New

- **Music widgets** for **YouTube Music 9.35.54**: 11 home screen widgets in the look of the BYD Destroyer apps' widgets. **Song strip**, **Player**, **Big cover**, **Tall cover**, **Song and keys**, **Lyrics and keys**, **Karaoke bar**, **Up next**, **Player and up next**, **Quick picks** and **Music dashboard**. Each one lays itself out for the size you give it, follows day and night, and takes the colours of BYD Destroyer Launcher when it is on that home screen. Play, next, like, shuffle, repeat, a song of the queue or a quick pick plays without opening YouTube Music. Lyrics need Morphe's Third-party lyrics. Quick picks fill in when YouTube Music has been opened once. Patch YouTube Music again to get them. Tested on an Android 10 emulator, not in a car yet.

## 1.6.0

### New

- **Song on the BYD instrument cluster** is back for **YouTube Music 9.35.54** and **Spotify 9.2.14.22**, rewritten: the song's title, play / pause and its progress on the instrument cluster. YouTube Music shows as local music, Spotify as Spotify. The patch removed in 1.4.0 used BYD calls that send nothing on the BYD Destroyer 05 (firmware 13.1.32.2608010.1) but still report success; this one sends the signals that showed a song on that car's cluster in a test. There is nothing to choose. Patch the app again to get it.

## 1.5.1

### Removed

- **YouTube Music (Android Automotive):** its **MicroG-RE support** and **Android 10 support** patches (added in 1.3.0) are gone. The phone YouTube Music 9.35.54 keeps **Assistant autoplay** and **Live card: Now playing support**, and nothing changes for Spotify: no need to patch either again if you did with 1.5.0.

## 1.5.0

### Changed

- **Breaking — updated for the new BYD Destroyer package names:** Updated all references from `com.overlay.byd.destroyer.*` to **`com.gil.byd.destroyer.assistant`** and **`com.gil.byd.destroyer.services`**.
- **Action required:** Update **BYD Destroyer Assistant** to **`1.1.0+`** and **BYD Destroyer Services** to **`1.6.0+`**, and **re-patch YouTube Music and Spotify** (as well as Google Maps) — older patched versions will stop working.

## 1.4.0

### Removed

- **Song on the BYD instrument cluster** (Spotify and YouTube Music), with its Music source option: it doesn't work on the BYD Destroyer 05's cluster. Patch Spotify and YouTube Music again without it; the BYD instrument permissions it added go away too.

## 1.3.5

### New

- **YouTube Music 9.35.54: Song on the BYD instrument cluster:** the song YouTube Music plays, play / pause and its progress on the BYD instrument cluster, the same as for Spotify. The relay connects to YouTube Music's own player (its player allowlist also lets YouTube Music itself in). Its music source is none by default: the song shows under the source set last (such as the radio's).

### Changed

- **Song on the BYD instrument cluster:** **Set the music source** is now **Music source**, a choice of BYD's source numbers (read from the head unit's own BYD code): None (default, as in 1.3.4), Spotify (18), Other third-party music app (26), Others (11), FM radio (7), Local music (1). If the cluster shows nothing when no other source was set first, try 26.

## 1.3.4

### Fixed

- **Song on the BYD instrument cluster:** the song shows on the BYD Destroyer 05's cluster. The relay no longer sets the cluster's music source to Spotify (source 18), which that cluster doesn't know: it hid the whole music line. The song now shows under the source set last (such as the radio's icon). The patch's new **Set the music source** option (off) sends source 18 again, for clusters that show it. Patch Spotify again.

## 1.3.3

### Fixed

- **Song on the BYD instrument cluster:** Spotify 9.2 gives its own player no connection to itself, so the cluster relay was refused every 3 seconds and the cluster showed nothing. The relay now connects as Waze, an app on Spotify's list (as Maps' Live card does). After a refusal it waits longer each time (up to a minute) instead of retrying every 3 seconds. Patch Spotify again.

## 1.3.2

### Fixed

- **Assistant autoplay (Spotify):** 1.3.1 fixed only Spotify's newer player session; the assistant talks to its older one (the one apps connecting to its media browser use), which dropped the commands the same way. Both now send them to the session the assistant connected with. Patch Spotify again.
- **Live card: Now playing support (Spotify):** the same for the card's buttons.

## 1.3.1

### Fixed

- **Assistant autoplay (Spotify):** songs asked for in BYD Destroyer Assistant now play. Spotify let the assistant connect as Google Assistant but sent its commands (play from search, play, pause) to a session under the assistant's real name, which doesn't exist, and dropped them without a word: the assistant searched, nothing played, and it fell back to opening Spotify's search. The commands now go to the session it connected with. Patch Spotify again.
- **Live card: Now playing support (Spotify):** the same fix for the card's buttons in Maps (Maps' commands go to its Waze session).

## 1.3.0

### New

- **YouTube Music (Android Automotive) 9.50.21-CAR_RELEASE and 9.29.23-CAR_RELEASE:** **MicroG-RE support** (runs without Google Play services; installs as `app.morphe.android.apps.youtube.music.automotive` next to phone YouTube Music; its sign-in screen gets an app icon, "YouTube Music sign-in") and **Android 10 support** (runs on Android 10, BYD DiLink 3). Ported from google-maps-automotive-for-byd-destroyer's patches of the same names.

## 1.2.1

### Changed

- The patch source is now called **YouTube Music & Spotify for BYD Destroyer** (the repository was renamed to ytmusic-spotify-for-byd-destroyer). If Morphe Manager still lists the old `spotify-for-byd-destroyer` link, remove it and keep the new one. The patches are unchanged.

## 1.2.0

### New

- **YouTube Music 9.35.54:** **Assistant autoplay** and **Live card: Now playing support** now also patch YouTube Music, moved from google-maps-automotive-for-byd-destroyer (which offered them until 1.2.8). They work the same. Each patch does the Spotify part in Spotify and the YouTube Music part in YouTube Music.

### Changed

- google-maps-automotive-for-byd-destroyer no longer has any Spotify or YouTube Music patch: patch both music apps from this source only.

## 1.1.0

### New

- **Assistant autoplay** and **Live card: Now playing support** for Spotify, from google-maps-automotive-for-byd-destroyer (1.2.9), so Spotify can be patched from this source alone. They work the same. google-maps-automotive-for-byd-destroyer still offers them for now: pick each one from only one source.

## 1.0.2

### Changed

- **Package name:** `app.morphe.spotify.music` is one of the choices too. Names starting with `com.spotify.` or `app.morphe.spotify.` are found by Maps' Live card (1.2.9 or newer) and the BYD Destroyer Assistant.

## 1.0.1

### Changed

- Shorter patch descriptions and README. The credits (Thanks and NOTICE) are unchanged.

## 1.0.0

### New

The Spotify patches move here from google-maps-automotive-for-byd-destroyer (where they were in 1.2.0–1.2.2), for
Spotify 9.2.14.22:

- **Package name:** renames Spotify so it installs next to another one, as Morphe's Clone app (`com.spotify.music.morphe` by default).
- **Sign-in on head units** (experimental): turns off reCAPTCHA and Google sign-in services, which can't work on a head unit.
- **Song on the BYD instrument cluster:** the song, play / pause and its progress on the cluster.
- **Player location:** the player and its side panel on the left (default) or the right.

**Live card: Now playing support** and **Assistant autoplay** stay in google-maps-automotive-for-byd-destroyer.
