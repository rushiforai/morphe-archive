# BYD app Morphe patches

[Morphe](https://morphe.software) patches for apps on **BYD head units** (DiLink), made for cars without Google
services.

## Patches

| App | Patch | What it does |
|---|---|---|
| Google Maps Automotive | [Navigation voice engine](#google-maps-automotive) | Speaks directions with the text-to-speech app you choose, such as SherpaTTS, instead of requiring Google's TTS app. |
| Google Maps Automotive | [Saved Home and Work](#saved-home-and-work) | "Navigate home" / "Navigate to work" from other apps goes to your saved Home or Work, instead of searching for places called "Home". |
| Google Maps Automotive | [Assistant button](#assistant-button) | A round Gemini button above the zoom buttons that opens the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). Shows only when that app is installed. |
| Google Maps Automotive + YouTube Music | [Now playing card](#now-playing-card) | Maps shows a card with the song YouTube Music is playing: previous, play/pause, next, a seek bar and the song's lyrics, scrolling as it plays. **In YouTube Music, it only works together with Google Maps Automotive patched with these patches** (Now playing card selected there too). |
| Files by Google | [MicroG-RE support](#files-by-google) | Runs without Google Play services, using MicroG-RE. |
| Files by Google | [USB drives](#files-by-google) | Shows USB drives on Android 10 and 11 (BYD head units). |
| YouTube Music | [Assistant autoplay](#youtube-music) | Lets the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) play songs in the background, like native Google Assistant. Use in tandem with other morphe patches.|
| All three | [Patch log](#patch-log) | **For the developer only, don't select it.** Adds a "log" icon to record what the app and its patches do, to check problems when the developer asks for a log. |

## Install

1. In Morphe Manager, add this patch source:
   `https://github.com/darkfakinaway69/byd-app-morphe-patches`
2. Add the other sources an app's section below asks for, and patch that app with the listed patches.

Morphe Manager can patch an app with patches from several sources in **expert mode**. It warns that the patches come
from several sources: continue.

---

## Google Maps Automotive

### Navigation voice engine

Makes Google Maps Automotive speak directions with the text-to-speech app you choose, such as **SherpaTTS**, RHVoice
or eSpeak NG, instead of requiring Google's TTS app.

Use it **together with**
[fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches),
**in place of** their **Navigation speech** patch.

**Install**

1. Add both sources in Morphe Manager: this one and
   `https://github.com/fangkampanat/google-maps-automotive-patches`.
2. In expert mode, select fangkampanat's patches **except Navigation speech**, and **Navigation voice engine** from
   this source.
3. Install, then open Maps' **Settings → Voice engine** to check or change the engine.

**Why it's needed**

Maps' device voice only works with Google's TTS app. Right after the voice engine starts, Maps checks which app
answered; any other engine counts as failed and is never asked to speak. On a head unit without Google's TTS app
(most BYD units), the device voice stays silent. This patch makes Maps accept the engine you choose.

**Settings → Voice engine**

A row in Maps' Settings, just before "About & help":

- **Choose the engine**: the system default (on units without one, the only or first installed engine), any installed
  TTS app, or Maps' default (Google's TTS app). Maps restarts to apply the choice.
- **Test voice**: speaks a sentence with the chosen engine and shows which engine answered.
- **Status**: the engine Maps' voice uses, its language, Maps' voice choice, and how many prompts it made.

**Patch option**

| Option | Default | |
|---|---|---|
| Voice engine | system | `system`, `maps`, or an engine's package name such as `org.woheller69.ttsengine` (SherpaTTS). Settings → Voice engine can change it. |

**How it works**

- Every place Maps names Google's TTS app (`com.google.android.tts`) now gets the chosen engine's package, so Maps
  binds that engine and its start-up check accepts it.
- If the engine doesn't have Maps' exact language, Maps is given the closest one it has (or the engine's default
  voice), so Maps keeps using it.
- Maps chooses from its server settings whether directions come from Google's online voice, the device voice, or both.
  While another engine is chosen, the patch makes that choice "device voice only", so the chosen engine speaks every
  prompt. This part is ported from fangkampanat's Navigation speech patch (GPLv3).

**Limits**

- **Turn off fangkampanat's Navigation speech patch.** Both change the same code in Maps, so with both selected one
  of them fails to patch. This patch takes over its job.
- The voice-choice part recognizes the Maps layouts that fangkampanat's patch knows (26.36 to 26.43, checked against
  26.10.120003.E). If Google changes that code, patching stops with "Unrecognized navigation TTS layout" until this
  patch is updated.

### Saved Home and Work

When another app, such as the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant),
asks Maps to "navigate home" or "navigate to work", Maps goes to your saved Home or Work.

Works with or without the other Maps patches; select it in the same patching run.

**Why it's needed**

Apps ask for your saved place with `google.navigation:place=home` (or `work`). Maps looks it up in a list of saved
places it keeps in memory, which is filled a moment after Maps starts. A request that arrives before then (for
example when the assistant opens Maps) finds no Home, and Maps searches for places called "Home" instead.

**How it works**

- At the start of Maps' navigation-intent handler, the patch checks whether a home / work request's saved place is
  loaded yet. If not, the request waits and is handed to Maps again every 0.4 s until it is, up to 8 seconds.
- After 8 seconds (no saved place at all, or not signed in), Maps handles it as before.

**Limits**

- Home and Work must be set in Maps (signed in).
- Checked against Maps 26.10.120003.E. If Google changes that code, patching stops with a "Saved Home and Work"
  message until this patch is updated.

### Assistant button

A round **Gemini** button on the map, just above the zoom buttons (+ / -), that opens the
[BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) (BYD Gemini Destroyer) on its
assistant screen, like the car's assistant button does.

- It is the same circle as Maps' settings, speaker and compass buttons: same size, shadow and colour, so it turns
  dark with Maps' night look and light again by day. Its space above the zoom buttons is twice the space between
  Maps' settings and speaker buttons.
- It shows the assistant app's own spark image.
- It only shows while the assistant app is installed (checked each time you come back to Maps).

**How it works**

- A starter (a content provider Android creates when Maps starts) adds the button to the screen that has Maps' zoom
  buttons, found by their ids (`map_buttons_view_zoom_in` / `_zoom_out`), and keeps it above them as Maps' layout
  changes.
- Size, shadow and spacing come from Maps' settings button (`map_buttons_view_settings_button`) and the speaker
  button under it; the colour is read from the settings button as it draws (again after a day / night change).
- A tap sends `ACTION_ASSIST` to `com.overlay.byd.destroyer.assistant`, or opens the app if that fails. Maps'
  manifest declares that package so Android 11+ lets Maps see it.

### Now playing card

Google Maps shows a card on the map with the song YouTube Music is playing, in the Material 3 Expressive media
style:

- the song's picture filling the card, with colours taken from it, and the music app's icon,
- the title and artist,
- a **wavy progress line** that moves while the song plays (drag it to jump in the song),
- a big **play/pause** button that changes shape (rounded square while playing, pill while paused), **previous**
  and **next**,
- the song's **lyrics**, like Morphe's lyrics screen in YouTube Music: they scroll with the song, the line being sung
  is lit, and you can tap a line to go to it. Long lines wrap onto more lines. Lyrics that aren't timed show in full
  and you scroll them yourself. They come from Morphe's **Third-party lyrics** patch in YouTube Music.

> **YouTube Music:** this patch is only for use with **Google Maps Automotive patched with these patches**
> (darkfakinaway69's). On its own, or with another Maps, it does nothing: it only lets that Maps show the card.

Select **Now playing card** for **both apps**: when patching Maps (it adds the card) and when patching YouTube Music
(it lets Maps connect to YouTube Music's player and sends it the lyrics). For the lyrics, also select Morphe's own
**Third-party lyrics** patch for YouTube Music (default Morphe source). Works with or without the other patches.

![Now playing card on the map](.github/assets/now-playing-card.png)

**Using it**

- The card shows while a song is playing or paused, and hides when nothing is.
- **Drag** it up or down from anywhere on it to move it (not the seek bar or the lyrics, which scroll). It stays at
  the right of the map, 24 dp from the edges and above Maps' Google logo (with the space Maps leaves between its round
  buttons), springs into place when you let go, and Maps keeps the place. Sideways it gives a little and springs
  back.
- **Tap** anywhere on it but its buttons and seek bar to change its style: **large** (tall, with lyrics) ↔
  **small** (title, artist, play/pause, previous and next). Both are as wide, and the controls stay in the same place
  while the card changes size. In Maps' **Settings → Now playing card** you can keep it to one style.
- Long titles and artists scroll sideways instead of being cut off.
- **Lyrics button** (the lines icon next to the X, large card): hides or shows the lyrics on the card (the
  song's picture shows instead); the card keeps its size. Maps remembers it; dimmed means off. When on, the lyrics
  always show, in smaller text where there is little room.
- **Other screens**: the card fits itself to Maps' screen. On a narrow screen it takes the whole width; on a very
  short screen it uses the small style.
- **Close** it with its **X**: it becomes a round button with YouTube Music's icon on the map (drag it to move it). **Tap** the button
  to open the card again. Maps remembers whether it is closed.

**Patch options** (Maps)

| Option | Default | |
|---|---|---|
| Lyrics | on | Off: no lyrics on the card and no lyrics button. On: the card's lyrics button can still hide them. |
| Card position | Top | Where the card starts at the right of the map: top or bottom. |
| Music app | empty | Empty: YouTube Music (a renamed, patched one first). Or the package name of another music app whose player accepts Maps. |

**How it works**

- Maps connects to YouTube Music's player the way Android Auto does (its media browser service) while Maps is on
  screen, and lets it go 10 seconds after Maps leaves the screen.
- YouTube Music only accepts apps on its allowlist. Google's Maps is on it by Google's signature, which a patched Maps
  no longer has, so the YouTube Music half of the patch accepts Maps again. (Hook: the start of
  `AllowlistManager.isAllowlistedForMediaBrowser`, like Assistant autoplay.)
- Lyrics: once Maps has connected, YouTube Music copies the lyrics Morphe's Third-party lyrics found (every line and
  its time, with your provider choice) and which line is being sung (with your lyrics offset) into its media
  session's extras, checking about five times a second while a song plays. Maps shows them. Nothing else is looked up.

**Limits**

- No lyrics show (the song's picture shows there instead) while there are none: without Morphe's Third-party lyrics
  in YouTube Music, with its lyrics turned off there, while it is still looking, or when it found none.
- If Third-party lyrics' "lyrics in media session" setting is on, the card still shows the real title and artist.
- If the card never shows, turn on [Patch log](#patch-log) for Maps: look for `MapsNowPlaying` (for example
  "refused the connection": YouTube Music was not patched with Now playing card).

## Files by Google

Patch Files by Google with both patches. Install **MicroG-RE**
([MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)) first.

### MicroG-RE support

Files by Google stops at start-up without Google Play services. This patch points it at MicroG-RE
(`app.revanced.android.gms`) instead. The app keeps its own name, so the patched app replaces the original
(uninstall the original first if Android refuses the update).

### USB drives

Files by Google only lists USB drives on Android 12 and newer, and on older Android it also leaves them out of the
SD card entry, so they show up nowhere. This patch removes that Android 12 check: the drive appears under
**USB storage**. Files asks once for access to the drive (the system's folder-access screen). It refreshes when a
drive is plugged in or pulled out.

If the drive still doesn't show, turn on [Patch log](#patch-log): it records which drives Android reports.

**Limits**

- No eject button: only system apps can unmount a drive. Eject it from the car's own settings, or just unplug it.
- Checked against Files by Google 1.13298.

## YouTube Music

### Assistant autoplay

When the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) is asked to play
something, YouTube Music plays it in the background, like with Google Assistant: no YouTube Music screen.

Use it **together with** Morphe's own YouTube Music patches (the default Morphe source).

**Install**

1. Morphe's source is already in Morphe Manager; add this one too.
2. In expert mode, select Morphe's YouTube Music patches as usual, and **Assistant autoplay** from this source.
   Tested against YouTube Music **9.35.54**.

**Why it's needed**

Apps ask a music app to play something with a "play from search" request. YouTube Music only plays the song itself
for Google's own apps (Google Assistant, Android Auto); for every other app it opens the search, and you tap play.

**Patch option**

| Option | Default | |
|---|---|---|
| Every request | off | Off: only requests from the BYD Destroyer Assistant (its `AUTOPLAY` extra) play straight away. On: every app's "play from search" request does. |

**How it works**

- **Background play (main way):** YouTube Music's player only lets apps on its allowlist connect (Google Assistant,
  Android Auto). The patch adds BYD Destroyer Assistant to that list, so the assistant connects to the player and asks
  for the song directly. Nothing opens on screen. (Hook: the start of `AllowlistManager.isAllowlistedForMediaBrowser`.)
- **Backup:** if that doesn't work, the assistant sends a "play from search" request with `AUTOPLAY` and `BACKGROUND`.
  The patch then plays the top result from inside YouTube Music, skips the search page, and moves YouTube Music's
  screen to the back once the song plays.
- If the player can't be reached at all, YouTube Music opens the search as before.

**Limits**

- Needs BYD Destroyer Assistant from after this update.
- In the backup way, YouTube Music shows for about a second before it steps aside.

## Patch log

> **For the developer only. Don't select this patch** unless the developer asks you for a log to check a problem.
> It isn't needed for any feature, and the app works the same without it.

For Google Maps Automotive, YouTube Music and Files by Google: select it in the same patching run as the app's other
patches.

**Temporary:** this patch is only here for checking problems while the patches are new. It, and its log icon, will
be removed in a later update.

It adds an icon to the app list, named **Maps log**, **YT Music log** or **Files log**, with the app's own icon. In
Maps, the Voice engine settings' **Status** screen has a **Patch log** button too.

1. Open the log icon and tap **Recording** to turn it on.
2. Close and reopen the app, and do what goes wrong.
3. Open the log icon again: **View log**, or **Save to Download folder** to get a text file, or **Share** it.

While on, it records everything the app writes to Android's log (including the patches' own messages and crashes)
into the app's storage, up to about 4 MB (the oldest part is dropped). Nothing is recorded while it is off. Turn it
off when you are done.

---

## Updating

Raise `version` in `gradle.properties` and push: GitHub builds and publishes the release, and Morphe Manager offers
the update.

## License

GPLv3. See [LICENSE](LICENSE) and [NOTICE](NOTICE). Parts of the Google Maps patch are ported from
[fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches) (GPLv3).
Not affiliated with Morphe, Google or BYD.
