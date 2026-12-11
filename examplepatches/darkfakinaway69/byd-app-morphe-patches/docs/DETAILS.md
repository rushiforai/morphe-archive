# Details

Why each patch is needed, how it works, and its limits. For installing and using the patches, see the
[README](../README.md).

## Navigation voice engine (Google Maps Automotive)

**Why it's needed.** Maps' device voice only works with Google's TTS app. Right after the voice engine starts, Maps
checks which app answered; any other engine counts as failed and is never asked to speak. On a head unit without
Google's TTS app (most BYD units), the device voice stays silent.

**How it works**

- Every place Maps names Google's TTS app (`com.google.android.tts`) now gets the chosen engine's package, so Maps
  binds that engine and its start-up check accepts it.
- If the engine doesn't have Maps' exact language, Maps is given the closest one it has (or the engine's default
  voice).
- Maps chooses from its server settings whether directions come from Google's online voice, the device voice, or both.
  While another engine is chosen, the patch makes that choice "device voice only", so the chosen engine speaks every
  prompt. This part is ported from fangkampanat's Navigation speech patch (GPLv3).

**Limits**

- Turn off fangkampanat's Navigation speech patch: both change the same code, so with both selected one fails.
- The voice-choice part recognizes the Maps layouts fangkampanat's patch knows (26.36 to 26.43, checked against
  26.10.120003.E). If Google changes that code, patching stops with "Unrecognized navigation TTS layout".

## Saved Home and Work (Google Maps Automotive)

**Why it's needed.** Apps ask for your saved place with `google.navigation:place=home` (or `work`). Maps looks it up
in a list it fills a moment after it starts. A request that arrives before then finds no Home, and Maps searches for
places called "Home" instead.

**How it works.** At the start of Maps' navigation-intent handler, a home / work request waits until the saved place
is loaded, handed to Maps again every 0.4 s, for up to 8 seconds. After that, Maps handles it as before.

**Limits.** Home and Work must be set in Maps (signed in). Checked against Maps 26.10.120003.E; if Google changes that
code, patching stops with a "Saved Home and Work" message.

## Assistant button (Google Maps Automotive)

- Maps has its own assistant button (the mic, with Gemini's look on newer Maps). It opens Google's car assistant
  (`com.google.android.carassistant`: Gemini's `RobinActivity`, or the older `VoicePlateActivity`), and Maps shows it
  only when it finds one of those screens, so on a head unit without Google services it is hidden.
- The patch makes Maps' lookup of that screen (the method that names `VoicePlateActivity`) return the BYD Destroyer
  Assistant's assistant screen (its `ACTION_ASSIST` activity) while `com.overlay.byd.destroyer.assistant` is
  installed. Maps then shows its button, and a tap opens that screen with `ACTION_ASSIST`. Without the app, Maps
  looks for Google's assistant as before. Maps' manifest declares the package so Android 11+ lets Maps see it.
- If patching stops with an "Assistant button" message, Maps' assistant code has changed.
- Its look: Maps draws the button as Gemini's (its own `product_logo_gemini_2025` logo and Gemini listening
  animation) when its Gemini check finds Gemini's car screen (26.10: `gzi.e()`, which looks for `RobinActivity` or
  `Robin2025Activity` in `com.google.android.carassistant`). The patch makes that check say yes while the BYD
  Destroyer Assistant is installed (hook: its start, found by the `Robin2025Activity` name). Otherwise Maps checks
  for Google's Gemini as before and shows the old mic. If patching stops with "unexpected Gemini check", Maps' code
  has changed.

## Now playing card (Google Maps Automotive + YouTube Music)

**How it works**

- Maps connects to YouTube Music's player the way Android Auto does (its media browser service) while Maps is on
  screen, and lets it go 10 seconds after Maps leaves the screen.
- YouTube Music only accepts apps on its allowlist. Google's Maps is on it by Google's signature, which a patched Maps
  no longer has, so the YouTube Music half of the patch accepts Maps again (hook: the start of
  `AllowlistManager.isAllowlistedForMediaBrowser`).
- Lyrics: YouTube Music copies the lyrics Morphe's Third-party lyrics found (every line and its time, with your
  provider choice) and which line is being sung (with your lyrics offset) into its media session's extras, about five
  times a second while a song plays. Maps shows them. Nothing else is looked up.
- The card stays above Maps' Google logo (found by its id); if that logo is removed or renamed, the card keeps its
  usual space from the edge.
- Map centre: Maps centres the map (and the car while navigating) in its "safe area", the part of the screen no
  panel covers. Its map viewport follows the safe area's route view bounds; the patch passes their left and right
  edges through the card (hook: the start of Maps' `SafeArea` constructor, found by its `toString`). While the card
  is open, they become the widest strip of the map nothing covers: the card, and while navigating Maps' navigation
  card, trip card and other panels, found on the screen (the outermost raised or solid views, 120 x 48 dp or more,
  smaller than 60% of the screen across and 80% down), and its Re-center button (`recenter_button_container`). So
  even with both cards on the same side, the centre goes to the part none covers. If that strip would be under a fifth
  of the map, Maps keeps its own centre (never a strip that leaves Maps' panels out: that put the car under them). When anything moves, the card asks Maps to work out its safe area
  again. Maps' own buttons follow the other (primary) bounds, and Maps' panels have fixed margins, so neither moves.
  Settings → Now playing card → Map centre turns it off.
- In 3D (tilted) view the road can lean a little when the centre moves sideways: Maps keeps the horizon's vanishing
  point in the middle of the screen.
- The card's side isn't a setting: it keeps to the side away from Maps' own controls, measured where they are on the
  screen: the navigation card and the search box count most, then the round map buttons (settings, mute, zoom,
  compass). Anything as wide as half the screen (an open search) is skipped. When none is shown, the card keeps the
  side it found last. It springs over when Maps' controls change sides (say, navigation starts).
- Dragged sideways past the middle, the card goes to the side of Maps' controls instead (kept): its outer edge lines
  up with Maps' panels there (else just past the round buttons), and up and down it keeps to the tallest free space
  between Maps' panels, buttons and logo there, 24 dp from each. If it doesn't fit there, it goes back to the other
  side.
- The large card's height: while navigating, the free space between Maps' panels on their side (between the
  navigation card and the trip card) less 24 dp above and below, kept; 290 to 440 dp; 440 dp until it is measured.
  The card is 400 dp wide at most (55% of a wide screen, not under 320 dp).

**Limits**

- No lyrics show (the song's picture shows instead) without Morphe's Third-party lyrics in YouTube Music, with its
  lyrics turned off there, while it is still looking, or when it found none.
- If Third-party lyrics' "lyrics in media session" setting is on, the card still shows the real title and artist.
- If the card never shows, turn on [Patch log](../README.md#patch-log) for Maps and look for `MapsNowPlaying` (for
  example "refused the connection": YouTube Music was not patched with Now playing card).

## MicroG-RE support (Files by Google)

Files by Google stops at start-up without Google Play services. This patch points it at MicroG-RE
(`app.revanced.android.gms`) instead. The app keeps its own name, so the patched app replaces the original.

## USB drives (Files by Google)

Files by Google only lists USB drives on Android 12 and newer, and on older Android also leaves them out of the SD
card entry. This patch removes that Android 12 check; when Files still finds no USB drive, it falls back to the
system's mounts.

Files also shows its "USB storage" entry only when Android's USB device list has a mass storage device with a product
name. On head units the drive is often behind the car's USB hub or listed without a name, so Files hid a drive it had
found. Now, while a USB drive is mounted, that check returns the drive's name (its label) and the entry shows. The
[Patch log](../README.md#patch-log) shows what the USB device list holds (`FilesUsb: USB devices`) and the entry
(`FilesUsb: USB storage entry`).

**Limits.** No eject button (only system apps can unmount a drive): eject it from the car's settings, or unplug it.
Checked against Files by Google 1.13298.

## Disable Recents (Files by Google)

Browse adds its Recents row as a fragment ("QUICK_ACCESS_FRAGMENT") when it isn't there yet. The patch jumps past
that, so neither of Recents' designs is added. Off by default. Checked against Files by Google 1.13298.

## Disable Safe folder (Files by Google)

- **Browse**: Collections builds its list (Favorites, Safe folder); the patch drops the Safe folder card from it and
  keeps the rest of that code as it is.
- **Settings**: the "Safe folder" row in the Browse section is no longer added.
- **Menus**: every menu inflate and every `MenuItem.setVisible` in Files goes through the extension (`FilesHide`),
  which keeps "Move to Safe folder", "Move out of Safe folder" and "Show/Hide Safe folder" hidden.

Files already in Safe folder are not touched or deleted, but there is no way to open Safe folder any more: move them
out first. Off by default. Checked against Files by Google 1.13298.

## Assistant autoplay (YouTube Music)

**Why it's needed.** Apps ask a music app to play something with a "play from search" request. YouTube Music only
plays the song itself for Google's own apps (Google Assistant, Android Auto); for every other app it opens the search.

**How it works**

- **Background play (main way):** YouTube Music's player only lets apps on its allowlist connect. The patch adds the
  BYD Destroyer Assistant to that list, so it connects to the player and asks for the song directly. Nothing opens on
  screen (hook: the start of `AllowlistManager.isAllowlistedForMediaBrowser`).
- **Backup:** the assistant sends a "play from search" request with `AUTOPLAY` and `BACKGROUND`. The patch plays the
  top result from inside YouTube Music, skips the search page, and moves YouTube Music's screen to the back once the
  song plays.
- If the player can't be reached at all, YouTube Music opens the search as before.

**Limits.** Needs a recent BYD Destroyer Assistant. In the backup way, YouTube Music shows for about a second.

## Patch log

While on, it records everything the app writes to Android's log (including the patches' own messages and crashes)
into the app's storage, up to about 4 MB (the oldest part is dropped). Nothing is recorded while it is off.

## Releasing (developer)

Raise `version` in `gradle.properties` and push: GitHub builds and publishes the release, and Morphe Manager offers
the update.
