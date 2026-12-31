# How the patches work

For Spotify **9.2.14.22** (`com.spotify.music`, APKMirror's APKM) and **8.9.76.538** (APK), and YouTube Music **9.35.54**.
Package name, Sign-in on head units, Player location and Resume playback after restart are for Spotify only. Everything is chosen in Morphe Manager when
patching; to change something, patch the app again with the same package name (it installs over the old one, and you
stay signed in).

## Package name

Morphe's own **Clone app** for this Spotify, so Clone app isn't needed: the same renaming, the same default
(`.morphe` appended: `com.spotify.music.morphe`) and the same options. **Update permissions** (on) renames the app's
own permissions, and **Update providers** (on) its content provider names (also those set in its strings), so it
installs next to another Spotify. It runs last, after the other patches. Start the name with `com.spotify.` or
`app.morphe.spotify.` (choices: `com.spotify.music.morphe`, `com.spotify.musia`, `app.morphe.spotify.music`) so Maps'
Live card and the BYD Destroyer Assistant find it. Use it or Clone app, not both.

## Sign-in on head units (experimental)

Spotify decides how sign-in works from its remote configuration (`android-feature-login:…`), read by name. A head unit
has no Google Play services, and a patched (re-signed, maybe renamed) Spotify is not the app Google's reCAPTCHA and
Credential Manager know, so those steps can fail or never answer. After Spotify reads each of these settings, the
patch replaces its value:

- **No reCAPTCHA** (option, on): `enable_recaptcha_sdk`, `_sdk_v2`, `_email_login`, `_email_otp_login`,
  `_google_login`, `_magiclink_login`, `_magiclink_generation` off; `enable_recaptcha_non_blocking_all_auth` on.
- **No Google sign-in services** (option, on): `disable_credential_manager` on; `enable_credential_manager_google_sign_in`,
  `enable_passkeys_authentication`, `enable_restore_credentials_retrieval` and `_enrollment` off.

Spotify 8.9 has two of these settings, `enable_recaptcha_sdk` and `disable_credential_manager`, and reads them with the
name and `android-feature-login` apart.

BYD Multi Patcher fixed sign-in for Spotify 9.1.78 the same way, by changing one sign-in setting (email codes). Spotify
may still refuse a sign-in on its servers; this can't be known before trying it.

## Song on the BYD instrument cluster

When the music app's main process starts, `ClusterRelay` connects to the app's own player, follows its media session
and sends BYD's `BYDAutoInstrumentDevice` these signals with `set(ids, value)`, in this order:

| Signal | Value |
|---|---|
| `INSTRUMENT_MUSIC_SOURCE_SET` | 1 (local music) for YouTube Music, 18 (Spotify) for Spotify |
| `INSTRUMENT_MUSIC_INFO_SET` | the title, UTF-16LE, at most 246 bytes |
| `INSTRUMENT_RADIO_STATE_SET` | 2 |
| `INSTRUMENT_MUSIC_STATE_SET` | 1 play, 2 pause, 3 stop |
| `INSTRUMENT_MUSIC_PLAYBACK_PROGRESS_SET` | 0-100 |

- A new title or state is sent at once, and everything again every 1.5 seconds while a song plays, because BYD's own
  MediaController may write over it. A pause is sent twice, then the cluster is left to whatever plays next. When the
  player stops while playing, the title is cleared.
- The signals' numbers differ between cars, so they are read by name from the car's own `BYDAutoFeatureIds$Instrument`.
  A signal the car doesn't have is not sent.
- BYD's `sendMusicName()`, `sendMusicSource()` and the others, used by the first versions, do nothing in firmware
  13.1.32.2608010.1: they first ask `MediaStateDelegate.isFocusOwner()`, which always answers false there, and still
  return 0. A returned 0 is therefore no proof that something was shown.
- With no source set, or with 26, the BYD Destroyer 05 showed nothing; 1, 7, 11 and 18 worked.
- Each player lets in only the apps on its list, so the patch also lets the app itself in (Spotify as Waze, because it
  gives itself no player). The BYD instrument permissions are added to the manifest.
- On a head unit without BYD's instrument API, nothing happens. Logcat tag `SpotifyBydCluster`.

## Music widgets

For YouTube Music and Spotify. The patch adds 11 widgets, a small layout, preview pictures and the Google Sans Flex
font to the app; `MusicWidgets` draws them in the music app's own process.

- **Player:** while a widget is placed, it stays connected to the app's own media browser service (like Android Auto),
  so taps also work when the app is closed. On YouTube Music the player's allowlist also lets the app itself in. On
  Spotify, `onGetRoot` renames Spotify's own caller to `com.waze` (with `SpotifyCommandCaller` routing its commands
  under that name) and the caller check accepts Spotify's own uid. Like, shuffle and repeat are the player's own
  custom actions: YouTube Music reads their state from icon names, while Spotify matches them by whole words.
- **Sizes:** each widget is drawn for the exact size the launcher reports. When it gets smaller, less important things
  go first (repeat and shuffle, like, the progress bar, previous); play stays, and no button gets smaller than 33 dp.
- **Updates:** a widget is sent only when its picture changes. The progress bar is a small picture of its own, sent
  every second while a song plays and the screen is on.
- **Lyrics:** on YouTube Music, from Morphe's **Third-party lyrics**. On Spotify, from Spotify's own lyrics service
  via the shared `SpotifyLyrics` hook (idempotent if **Live card: Now playing support** is also selected). Without
  lyrics, the lyrics widgets show the song and the buttons only.
- **Quick picks:** on YouTube Music, the covers of its own home page, read when the app loads it and kept for later.
  On Spotify, playable items browsed from `SpotifyMediaBrowserService`'s root and top categories each time the widgets
  connect; they are kept for later too, with their media IDs. Covers are
  downloaded from the addresses the app gives and kept in the app's cache.
- **Colours:** BYD Destroyer Launcher shares its colours for the widgets on its own home screen. In another launcher
  the widgets use their own light and dark colours.
- When a start fails (no internet yet), YouTube Music ignores **play** until a song is loaded again; a second tap then
  goes on with the next song of the queue.
- Logcat tag `BydMusicWidgets`.

## Resume playback after restart

BYD's Media Auto Play (`com.byd.media.autoplay`) remembers which app had the sound last. When the head unit is awake
again, it starts that app's service for `byd.intent.action.RESTORE_PLAYBACK`, unless the head unit's own setting for
resuming music is off. The patch gives Spotify such a service, `ResumeService`. The idea is from BYD Multi Patcher's
"v2 improved playback restoration after vehicle restart" by AR-D-R (see NOTICE); the code is our own.

- **Only what was playing:** Media Auto Play doesn't check whether the song was paused. `WasPlaying` sees every playback
  state Spotify tells Android and remembers whether a song was playing. A pause counts after 3 seconds, and not once the
  head unit is shutting down (`ACTION_SHUTDOWN`).
- **Play:** the service connects to Spotify's own player (as Waze, like the widgets) and presses play once the last song
  is shown, or after 4.5 seconds without one. It presses again after 2, 3, 5, 8, 12, 20 and then every 30 seconds, and
  right away when the internet comes up. It doesn't press while Spotify is loading (for up to 20 seconds), during a
  call, or while another app has the sound.
- **End:** when the song has played for 3 seconds, when it is paused after playing with internet, when another app
  keeps the sound for 15 seconds, or after 2 minutes (a call doesn't count).
- Only the system can start the service (`MEDIA_CONTENT_CONTROL`). It has no `<meta-data>`: Media Auto Play leaves out a
  service with any it doesn't know.
- Logcat tag `BydResume`.

## Player location

Chosen in the patch's **Location** option. On **Left** (the
default), on Spotify's large-screen layout (`large_main.xml`) the empty placeholder `display_cutout_placeholder_start`
becomes `PlayerLocation`. Before every frame it mirrors Spotify's main layout left to right and mirrors each of its
panels back around its own centre: the player moves to the left while everything still reads left to right, and
Spotify's own animations are unchanged. On **Right**, Spotify's own layout is left as it is.
Spotify 8.9's large-screen layout (`layout-w600dp/adaptive_main.xml`) has its side panel on the left already, so there
**Left** changes nothing and **Right** mirrors it. (Ported from BYD Multi Patcher; see
NOTICE.)

## Assistant autoplay

Spotify's player (`SpotifyMediaBrowserService`) lets in only the apps on its own list, each checked by package name
and signing certificate. At the start of its `onGetRoot`, `SpotifyAutoplay.callerName` answers the BYD Destroyer
Assistant (`com.gil.byd.destroyer.assistant`, checked by the calling app's user id) as the Google app (Google
Assistant), and the caller check accepts it (`SpotifyAutoplay.trusted`; in Spotify 8.9 `trustedCaller`, asked after the check said no). The assistant then plays songs in the
background (play from search / URI) with no Spotify screen. Spotify is also allowed to see the assistant (Android 11+
package visibility). The class keeps its old name, `app.mapsvoice.extension.assistant.SpotifyAutoplay`: the assistant
looks it up to know the patch is there. Logcat tag `AssistantAutoplay`.

**YouTube Music.** Apps ask a music app to play something with a "play from search" request; YouTube Music plays the
song itself only for Google's own apps and opens the search for every other app.
- Background play (main way): YouTube Music's player allowlist (`AllowlistManager.isAllowlistedForMediaBrowser`) also
  accepts the BYD Destroyer Assistant (`AssistantAutoplay.allowCaller`), so it connects to the player and asks for the
  song directly. Nothing opens on screen.
- Backup: for a "play from search" request with the assistant's `AUTOPLAY` extra (or every request, with the
  **Every request** option), the patch plays the top result from inside YouTube Music, skips the search page, and with
  `BACKGROUND` moves YouTube Music's screen to the back once the song plays.
- The class keeps its old name, `app.mapsvoice.extension.AssistantAutoplay`, for the same reason.

## Live card: Now playing support

For **Live card: Now playing** in Maps (google-maps-automotive-for-byd-destroyer). Since Maps' 1.5.3-dev.4 the card sees
every music app's player by itself (Android's notification access) and finds YouTube Music's lyrics itself: this patch is
needed for **Spotify's lyrics** only. On YouTube Music it is optional (the lyrics of Morphe's Third-party lyrics). It also
serves an older Maps, and head units that don't give Maps that access. The same way as Assistant autoplay,
a patched Maps (`*.android.apps.maps`, `*.android.apps.maps.automotive` or Google's own name) is let into Spotify's
player as Waze, a navigation app on Spotify's list (it has no Google Maps). Lyrics: once Maps has connected,
`SpotifyLyrics` asks Spotify's own lyrics service (`color-lyrics/v3/track/{trackId}`, in 8.9 `v2`, made the way Spotify makes it)
for the song playing and puts the lines and the line being sung into the extras of Spotify's media session, under the
`app.mapsvoice.nowplaying.*` keys Maps reads. Logcat tag `MapsNowPlaying`.

**YouTube Music.** Its player allowlist (`AllowlistManager.isAllowlistedForMediaBrowser`) also accepts the patched Maps
(`YouTubeMusicSupport.allowCaller`): Google's Maps is on it by Google's signature, which a patched Maps no longer has.
Once Maps connects, the lyrics Morphe's Third-party lyrics found and the line being sung go into YouTube Music's media
session's extras, under the same keys, each time the line changes (checked once a second otherwise).

Each patch finds which app it is patching by Spotify's player (`OnGetRootFingerprint`). Both were in
google-maps-automotive-for-byd-destroyer until its 1.2.8.

## Code layout (developer)

- Patches: `patches/src/main/kotlin/app/spotifybyd/patches/`.
- The code they add to Spotify: `extensions/extension/src/main/java/app/spotifybyd/extension/` (`cluster/`: Song on the BYD
  instrument cluster, `widget/`: Music widgets, `resume/`: Resume playback after restart, `layout/`: Player location, `livecard/`: Live card: Now playing support for both apps),
  and in `extensions/extension/src/main/java/app/mapsvoice/extension/`: `assistant/SpotifyAutoplay.java` and
  `AssistantAutoplay.java` (Assistant autoplay; old names kept, see above). YouTube Music's patch code:
  `patches/src/main/kotlin/app/spotifybyd/patches/YouTubeMusic.kt`. Sign-in on head units and Package name add no code.
