# How the patches work

For Spotify **9.2.14.22** (`com.spotify.music`, APKMirror's APKM); Assistant autoplay and Live card: Now playing
support also for YouTube Music **9.35.54**. Everything is chosen in Morphe Manager when
patching; to change something, patch Spotify again with the same package name (it installs over the old one, and you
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

BYD Multi Patcher fixed sign-in for Spotify 9.1.78 the same way, by changing one sign-in setting (email codes). Spotify
may still refuse a sign-in on its servers; this can't be known before trying it.

## Player location

Chosen in the patch's **Location** option. On **Left** (the
default), on Spotify's large-screen layout (`large_main.xml`) the empty placeholder `display_cutout_placeholder_start`
becomes `PlayerLocation`. Before every frame it mirrors Spotify's main layout left to right and mirrors each of its
panels back around its own centre: the player moves to the left while everything still reads left to right, and
Spotify's own animations are unchanged. On **Right**, Spotify's own layout is left as it is. (Ported from BYD Multi Patcher; see
NOTICE.)

## Assistant autoplay

Spotify's player (`SpotifyMediaBrowserService`) lets in only the apps on its own list, each checked by package name
and signing certificate. At the start of its `onGetRoot`, `SpotifyAutoplay.callerName` answers the BYD Destroyer
Assistant (`com.gil.byd.destroyer.assistant`, checked by the calling app's user id) as the Google app (Google
Assistant), and the caller check accepts it (`SpotifyAutoplay.trusted`). The assistant then plays songs in the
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

For **Live card: Now playing** in Maps (google-maps-automotive-for-byd-destroyer). The same way as Assistant autoplay,
a patched Maps (`*.android.apps.maps`, `*.android.apps.maps.automotive` or Google's own name) is let into Spotify's
player as Waze, a navigation app on Spotify 9.2's list (it has no Google Maps). Lyrics: once Maps has connected,
`SpotifyLyrics` asks Spotify's own lyrics service (`color-lyrics/v3/track/{trackId}`, made the way Spotify makes it)
for the song playing and puts the lines and the line being sung into the extras of Spotify's media session, under the
`app.mapsvoice.nowplaying.*` keys Maps reads. Logcat tag `MapsNowPlaying`.

**YouTube Music.** Its player allowlist (`AllowlistManager.isAllowlistedForMediaBrowser`) also accepts the patched Maps
(`YouTubeMusicSupport.allowCaller`): Google's Maps is on it by Google's signature, which a patched Maps no longer has.
Once Maps connects, the lyrics Morphe's Third-party lyrics found and the line being sung go into YouTube Music's media
session's extras, under the same keys, about five times a second while a song plays.

Each patch finds which app it is patching by Spotify's player (`OnGetRootFingerprint`). Both were in
google-maps-automotive-for-byd-destroyer until its 1.2.8.

All the Spotify settings are chosen in Morphe Manager when patching; to change one, patch Spotify again.

## Code layout (developer)

- Patches: `patches/src/main/kotlin/app/spotifybyd/patches/`.
- The code they add to Spotify: `extensions/extension/src/main/java/app/spotifybyd/extension/` (`layout/`: Player location, `livecard/`: Live card: Now playing support for both apps),
  and in `extensions/extension/src/main/java/app/mapsvoice/extension/`: `assistant/SpotifyAutoplay.java` and
  `AssistantAutoplay.java` (Assistant autoplay; old names kept, see above). YouTube Music's patch code:
  `patches/src/main/kotlin/app/spotifybyd/patches/YouTubeMusic.kt`. Sign-in on head units and Package name add no code.
