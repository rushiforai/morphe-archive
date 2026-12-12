# BYD app Morphe patches

[Morphe](https://morphe.software) patches for apps on **BYD head units** (DiLink), made for cars without Google
services.

| App | Patch | What it does |
|---|---|---|
| Google Maps Automotive | [Navigation voice engine](#navigation-voice-engine) | Speaks directions with the text-to-speech app you choose, such as SherpaTTS, instead of requiring Google's TTS app. |
| Google Maps Automotive | [Saved Home and Work](#saved-home-and-work) | "Navigate home" / "Navigate to work" from other apps goes to your saved Home or Work. |
| Google Maps Automotive | [Assistant Button](#assistant-button) | Maps' own Gemini button opens the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). |
| Google Maps Automotive | [Live card: Now playing](#live-card-now-playing) | Shows the song YouTube Music or Spotify is playing on the map, with buttons and scrolling lyrics. |
| Google Maps Automotive | [BYD GPS stability](#byd-gps-stability) | Asks for GPS at the rate the car really gives it, and stops BYD's brief location flips from flashing Maps' "Turn on location" screen. |
| Google Maps Automotive | [BYD navigation voice volume](#byd-navigation-voice-volume) | Maps speaks on the car's navigation volume instead of the media volume. |
| Google Maps Automotive | [Display size](#display-size) | Choose Maps' own display density (dpi): smaller text and buttons, more map. For Maps only. |
| Google Maps Automotive | [MicroG-RE support](#microg-re-support-maps) | Runs Maps without Google Play services, using MicroG-RE. Installs next to stock Maps. |
| Google Maps Automotive | [Android 10 support](#android-10-support) | Runs Maps 26.11 on Android 10 and 11 head units (such as DiLink 3). |
| YouTube Music | [Live card: Now playing support](#live-card-now-playing-support) | Needed for **Live card: Now playing**: lets Maps connect to YouTube Music. |
| Spotify | [Live card: Now playing support](#spotify) | Needed for **Live card: Now playing** with Spotify: lets Maps connect to Spotify. BYD Multi Patcher's Spotify 9.1.82 and 8.9.76. |
| Files by Google | [MicroG-RE support](#files-by-google) | Runs without Google Play services, using MicroG-RE. |
| Files by Google | [USB Drives](#files-by-google) | Shows USB drives on Android 10 and 11 (BYD head units). |
| Files by Google | [Disable Recents](#files-by-google) | Removes the Recents row from the Browse screen. Off unless you select it. |
| Files by Google | [Disable Safe folder](#files-by-google) | Removes Safe folder from Browse, Settings and the file menus. Off unless you select it. |
| YouTube Music | [Assistant Autoplay](#assistant-autoplay) | Lets the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) play songs in Youtube Music in the background, like native Google Assistant. |
| Spotify | [Rename Spotify](#rename-spotify) | Renames Spotify to `app.morphe.spotify.music` (as Morphe renames YouTube Music), so it installs next to the original Spotify. On by default. Spotify 9.1.82 only. **NEEDS TESTING.** |
| Spotify | [Assistant Autoplay](#assistant-autoplay-1) | Lets the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) play songs in Spotify in the background, like native Google Assistant. **NEEDS TESTING** |
| Google Maps Automotive, Files by Google, Spotify | [Patch log](#patch-log) | **For the developer only, don't select it.** Spotify: 9.1.82 only. |

How each patch works and its limits: [docs/DETAILS.md](docs/DETAILS.md).

## App versions

The versions the patches are made and tested with. Other versions may work, but use these if something doesn't.

| App | Package | Version | Android |
|---|---|---|---|
| Google Maps Automotive | `com.google.android.apps.maps` | **26.11.300002.E** (arm64-v8a, x86_64) | 12L or newer; 10 and 11 with **Android 10 support** |
| YouTube Music | `com.google.android.apps.youtube.music` | **9.35.54** (arm64-v8a) | 8.0 or newer |
| Spotify | `com.spotify.musia` | **9.1.82.2161** or **8.9.76.538**, as patched by [BYD Multi Patcher](https://github.com/AR-D-R/BYD-Multi-Patcher) (its `.apkm`). Rename Spotify and Patch log: 9.1.82 only. | 8.0 or newer (9.1.82), 5.0 or newer (8.9.76) |
| Files by Google | `com.google.android.apps.nbu.files` | **1.13298.1030499603.1-release** (arm64-v8a) | 8.0 or newer |

## NOTE
Almost daily updates due to aggressive bug fixing and feature optimizations and additions
1. Google Maps Automotive + Youtube Music: Live card: Now playing - ongoing updates, main cause of daily updates
2. Files by Google: Disable Safe Folder - still not working
3. Others are fine and havent really encountered bugs. Please report immediately if you encounter one.

## FUTURE PLANS
1. Spotify(original & patched(byd multi patcher) support for Assistant Autoplay (need to test with different spotify versions including the already patched versions and automotive version)

## INSTALLATION
1. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/byd-app-morphe-patches`
2. Add any other source an app's section asks for, and patch the app in **expert mode** (Morphe Manager warns that
   the patches come from several sources: continue).

## Google Maps Automotive
### Morphe BYD Settings
The Maps patches here add one row to Maps' Settings, **Morphe BYD Settings** (just above About & help). It opens a
panel (light or dark, as the system is set) with each selected patch that has settings: Voice engine, Live card: Now playing, BYD GPS
stability, BYD navigation voice volume and Display size.
### Navigation voice engine
Maps only speaks directions with Google's TTS app, which most BYD units don't have. This patch lets it use the
text-to-speech app you choose instead.
1. Install a text-to-speech app on the head unit, such as [SherpaTTS](https://github.com/woheller69/ttsEngine), and
   download a voice in it for your language.
2. Patch Maps with **Navigation voice engine** and this source's other Maps patches: **MicroG-RE support** to run
   without Google Play services, plus **Android 10 support** on Android 10 or 11 (DiLink 3). No other source is
   needed.
3. In Maps' **Settings → Morphe BYD Settings → Voice engine**: choose the engine (Maps restarts).

While another engine is chosen, Maps speaks every prompt with it (device voice only, not Google's online voice).
### Saved Home and Work
When the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) asks Maps to "navigate home" or "navigate to work", Maps goes to your saved Home or Work instead of
searching for places called "Home". Home and Work must be set in Maps.
### Assistant button
Maps' own **Gemini** button opens the
[BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). Maps normally shows that button
only with Google's car assistant; with this patch it shows while the BYD Destroyer Assistant is installed, in Maps'
own Gemini look instead of the old mic. It is always the last of Maps' round buttons, below the compass and the report
incident (warning) button.
### BYD GPS stability
Works with the **BYD Destroyer 05, Dolphin and Seal**. Based on fangkampanat's **BYD GPS interval** and **BYD location
flicker fix** from [fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches);
thanks to him for finding both problems.
- **GPS rate**: during guidance Maps asks for a GPS position every 100 ms, but a BYD gives one every 500 ms (DiLink 3)
  whatever is asked. Every GPS request of Maps now asks at the car's real rate: 500 ms on DiLink 3, measured once on
  other BYD head units (and again every 30 days). Never slower than 1 s, and Maps' slower requests stay as they are.
- **Location flicker**: when BYD's GPS sees no satellites (parked under a roof) it turns location off and on again
  within a split second, every few seconds, and Maps flashed its "Turn on location" screen each time. Maps now hears
  of location being off only after 3 s; if it comes back sooner, nothing shows.
- Only on BYD head units; elsewhere Maps is unchanged.
- **Morphe BYD Settings → BYD GPS stability** turns each fix on or off and shows the car's GPS rate.
### BYD navigation voice volume
Based on fangkampanat's **BYD navigation volume** from
[fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches); thanks
to him for finding BYD's navigation stream.
- Maps' voice and alert sounds play on the car's **navigation volume** (its own setting in the car's sound settings,
  and the volume keys while Maps speaks), not the media volume: turning the music down no longer makes Maps quiet.
- Head units without BYD's navigation volume keep Maps' own volume.
- **Morphe BYD Settings → BYD navigation voice volume** turns it on or off.
### Display size
Based on fangkampanat's **UI density** from
[fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches); thanks
to him for it and its values.
- Maps' own display density, for Maps only: other apps and the system keep theirs. A lower density makes Maps' text
  and buttons smaller and gives the map more room; Maps' cards also fit better in split screen.
- **Morphe BYD Settings → Display size**: **System**, **200 dpi**, **180 dpi** or **160 dpi**. Maps restarts to use a
  new size.
- With nothing chosen: 200 dpi on a 1920x1080 screen at 240 dpi (the BYD Dolphin's), the system's size elsewhere.
### MicroG-RE support (Maps)
Runs Google Maps Automotive without Google Play services, using
[MicroG-RE](https://github.com/MorpheApp/MicroG-RE) (`app.revanced.android.gms`), which must be installed.
- The patched app is **app.morphe.android.apps.maps** by default, so it installs **next to** the car's own Maps.
  The **Package name** option offers **app.morphe.android.apps.maps (renamed, default)** or
  **com.google.android.apps.maps (original)**; the original name replaces Google's Maps, which must be uninstalled
  first (the signature differs).
- It is named **Maps** under its icon; the **App name** option changes that (stock is "Google Maps").
- Sign-in, location and traffic go through MicroG-RE. Opening Maps says so if MicroG-RE is missing or turned off.
- On head units without Android Automotive's car service (a BYD on plain Android) Maps runs without it instead of
  crashing, and it no longer quits at start on BYD's user 0.
### Android 10 support
Maps 26.11 is built for Android 12L and up and stops at once on older Android. With this patch it runs on
**Android 10 and 11** (BYD DiLink 3, such as the Destroyer 05) as well; on Android 12 and up nothing changes.
- Every Android 11/12 feature Maps uses without checking gets a replacement on older Android: insets and window size,
  number formats, network checks, notifications and more.
- Made for **Maps 26.11**. Other versions may use features it doesn't cover yet; the patch log lists them.
- Select **MicroG-RE support** too.
### Live card: Now playing
A card on the map with the song YouTube Music or Spotify is playing: its picture, title and artist, a wavy seek bar,
play/pause, previous and next, and the song's lyrics scrolling with it.

Also patch the music app with Live card: Now playing support ([YouTube Music](#live-card-now-playing-support),
[Spotify](#spotify)): without it Maps can't connect to it. With both installed, the card shows the one playing. The card (and its bar) only shows while a connected music app has a song playing or paused;
with none, nothing is added to the map.

| | Backdrop | Cover |
|---|---|---|
| **Lyrics off** | ![Live card: Now playing, Backdrop layout](.github/assets/now-playing-backdrop.webp) | ![Live card: Now playing, Cover layout](.github/assets/now-playing-cover.webp) |
| **Lyrics on** | ![Live card: Now playing, Backdrop layout with lyrics](.github/assets/now-playing-backdrop-lyrics.webp) | ![Live card: Now playing, Cover layout with lyrics](.github/assets/now-playing-cover-lyrics.webp) |

- It sits in the middle of the screen's height. **Tap** it to switch between large and small (once Small is on in
  Card size; Tap to change size turns tapping off).
- The **layout button** (next to the lyrics button) switches the large card's layout: **Backdrop** (the album art
  fills the card) or **Cover** (a square album cover at the top, the lyrics under it and the title under them). Its
  icon shows the layout now. It only shows when the app has two or more layouts on (Settings → Layouts).
- **Swipe** the large card sideways to switch between the apps' cards (for example a paused YouTube Music and a
  playing Spotify). The **pill** at the top shows how many there are and which one is showing; it only appears when
  there are two or more, and fades away after a moment. When another app starts playing, the card goes to it.
- It stays on the side away from Maps' buttons and cards, and keeps off Maps' panels and search results. Where there
  is no room, it turns small or closes, and opens again by itself when there is room.
- The **lyrics button** (lines icon) hides or shows the lyrics. The **X** closes the card.
- Closed, the card is a slim **bar** at the edge of the screen, in the middle of its height. **Pull** the bar toward
  the map (or tap it) to open the card. Android's back gesture is off over the bar, so the pull doesn't go back. The open card has the same bar on its
  map side: pull it toward the edge to close the card.
- Lyrics show three lines (two with the cover): the line being sung in bold at the top, the next ones dimmer under
  it. A long line that wraps takes two of them.
- Lyrics: from Morphe's **Third-party lyrics** in YouTube Music when it has them, else the lyrics YouTube Music itself
  shows.

**Settings → Morphe BYD Settings → Live cards** (in Maps)

For every card:

| Setting | Default | |
|---|---|---|
| Cards shown | YouTube Music, Spotify | Which apps' cards may appear. At least one stays on. |
| Card size | Large | Which sizes a tap on the card switches between. With one, the card stays that size. |
| Tap to change size | On | Off: a tap on the card never changes its size. |
| Move the map aside | On | The map moves so the car stays in view beside the open card. Off: the card can cover the car. |

Then a page per app (**YouTube Music**, **Spotify**):

| Setting | Default | |
|---|---|---|
| Layouts | Backdrop and Cover, opens in Backdrop | Which layouts the layout button switches between (at least one) and the **Default layout** the card opens in. **Backdrop**: the album art fills the card. **Cover**: a square album cover at the top, the lyrics under it. |
| Lyrics (YouTube Music) | Best available | **Best available**: Third-party lyrics, else YouTube Music's. **YouTube Music**: only YouTube Music's own. **Third-party lyrics**: only Morphe's. |

**Patch options**

| Option | Default | |
|---|---|---|
| Lyrics | On | Off: no lyrics and no lyrics button. |
| Music apps | empty | Empty: YouTube Music and Spotify. Otherwise the apps' **package names** (not their names), separated by commas, for example `com.google.android.apps.youtube.music, com.spotify.musia`. With more than one, the card shows the app that is playing. |

## Files by Google

Install **MicroG-RE** ([MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)) first, then patch Files by Google
with both patches. **Disable Recents** and **Disable Safe folder** are optional: select them if you want them.

- **MicroG-RE support**: runs without Google Play services. The patched app replaces the original (uninstall the
  original first if Android refuses).
- **USB drives**: the drive appears under **USB storage**; Files asks once for access to it. To eject, use the car's
  settings or just unplug it.
- **Disable Recents**: the Browse screen no longer shows the Recents row of recently added and opened files.
- **Disable Safe folder**: no Safe folder card in Browse's Collections, no Safe folder row in Settings, and no "Move
  to Safe folder", "Move out of Safe folder" or "Show/Hide Safe folder" in the menus. Files already in Safe folder
  stay there: move them out before patching if you want them.

## YouTube Music

### Live card: Now playing support

Needed for **Live card: Now playing** in Maps. Nothing changes in YouTube Music itself:

- YouTube Music only lets apps on its own list connect to its player (as Android Auto does). Google's Maps is on
  that list because of Google's signature, and a patched Maps loses that signature, so YouTube Music turns it away.
  This patch lets the patched Maps connect. Without it, Maps shows no card at all.
- With Morphe's **Third-party lyrics** also selected, it passes those lyrics and the line being sung on to Maps.

### Assistant autoplay

When the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) is asked to play
something, YouTube Music plays it in the background. Select it together with Morphe's
own YouTube Music patches. Tested with YouTube Music **9.35.54**.

| Option | Default | |
|---|---|---|
| Every request | off | Off: only the BYD Destroyer Assistant's requests play straight away. On: every app's do. |

## Spotify

Only Spotify as patched for BYD head units by [BYD Multi Patcher](https://github.com/AR-D-R/BYD-Multi-Patcher)
(**com.spotify.musia**) is supported for now: patch Spotify in BYD Multi Patcher first, then patch the `.apkm` it saves
in Morphe Manager.

| Patch | 9.1.82.2161 | 8.9.76.538 |
|---|---|---|
| Live card: Now playing support | ✓ | ✓ |
| Assistant autoplay | ✓ | ✓ |
| Rename Spotify | ✓ | – |
| Patch log | ✓ | – |

BYD Multi Patcher renamed 8.9.76 in its manifest only (its resources still say com.spotify.music), and Morphe can't
rebuild an app like that, so the patches that change the manifest (Rename Spotify, Patch log) are 9.1.82 only.

### Live card: Now playing support

The same patch for Spotify as patched for BYD head units by [BYD Multi Patcher](https://github.com/AR-D-R/BYD-Multi-Patcher)
(**com.spotify.musia**, **9.1.82.2161** or **8.9.76.538**: patch the `.apkm` it saves). One patch for both versions.
Needed for **Live card: Now playing** with Spotify. Nothing else changes in Spotify:

- Spotify only lets apps on its own list connect to its player (as Android Auto does), checked by their name and
  signature. Google Maps is on it, but a patched Maps has another name and no longer Google's signature, so Spotify
  ignores it. This patch lets the patched Maps connect, as Google Maps; no other app is let in.
- Spotify sends no lyrics: the card shows the song's picture instead.

### Assistant autoplay

Lets the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) play songs in Spotify
in the background, like Google Assistant: no Spotify screen opens. Spotify only lets apps on its list connect to its
player; Google Assistant is on it. This patch lets the BYD Destroyer Assistant connect, as Google Assistant; no other
app is let in. For BYD Multi Patcher's Spotify (**com.spotify.musia**, **9.1.82.2161** and **8.9.76.538**). It can be selected together with **Live card: Now playing support**.

### Rename Spotify

On by default. BYD Multi Patcher's Spotify **9.1.82.2161** (`com.spotify.musia`) becomes **app.morphe.spotify.music**,
the way Morphe renames YouTube Music (`app.morphe.android.apps.youtube.music`), so it installs **next to** another
copy instead of replacing it. Its own permissions and providers are renamed with it. Not for 8.9.76: BYD Multi
Patcher renamed it in its manifest only, and Morphe can't rebuild an app like that (the same goes for Patch log).
- The **Package name** option offers **app.morphe.spotify.music (renamed, default)** or **com.spotify.musia
  (original)**; the original name replaces the installed one, which must be uninstalled first if it was signed by
  another key.
- The **App name** option is the name under its icon: **Spotify (original, default)** or **Spotify Morphe**, or type
  your own, to tell the two apart when both are installed.
- **Live card: Now playing** finds Spotify under either name (the renamed one first when both are installed).
- Sign in with your Spotify email or phone; signing in with Google or Facebook may not work in a patched Spotify.

## Patch log

> **For the developer only. Don't select it** unless the developer asks you for a log. It is temporary and will be
> removed later.

It adds a **Maps log**, **Files log** or **Spotify log** icon (Maps, Files by Google and Spotify 9.1.82 only). Open it, tap **Recording**, reopen the app and do what
goes wrong, then open the icon again to **View**, **Save** or **Share** the log. Turn it off when done.

## License

GPLv3. See [LICENSE](LICENSE) and [NOTICE](NOTICE). Parts of the Google Maps patches are ported from or based on
[fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches) (GPLv3):
Navigation voice engine (his Navigation speech), BYD GPS stability (his BYD GPS interval and BYD location flicker fix)
BYD navigation voice volume (his BYD navigation volume) and Display size (his UI density). Thanks to fangkampanat for his work.
Not affiliated with Morphe, Google or BYD.
