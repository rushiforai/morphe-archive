# BYD app Morphe patches

[Morphe](https://morphe.software) patches for apps on **BYD head units** (DiLink), made for cars without Google
services.

| App | Patch | What it does |
|---|---|---|
| Google Maps Automotive | [Navigation voice engine](#navigation-voice-engine) | Speaks directions with the text-to-speech app you choose, such as SherpaTTS, instead of requiring Google's TTS app. |
| Google Maps Automotive | [Saved Home and Work](#saved-home-and-work) | "Navigate home" / "Navigate to work" from other apps goes to your saved Home or Work. |
| Google Maps Automotive | [Assistant Button](#assistant-button) | Maps' own Gemini button opens the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). |
| Google Maps Automotive + YouTube Music | [Now Playing Card](#now-playing-card) | Maps shows the song YouTube Music is playing, with controls and scrolling lyrics. **Select it for both apps.** |
| Files by Google | [MicroG-RE support](#files-by-google) | Runs without Google Play services, using MicroG-RE. |
| Files by Google | [USB Drives](#files-by-google) | Shows USB drives on Android 10 and 11 (BYD head units). |
| YouTube Music | [Assistant Autoplay](#assistant-autoplay) | Lets the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) play songs in the background, like native Google Assistant. |
| All three | [Patch log](#patch-log) | **For the developer only, don't select it.** |

How each patch works and its limits: [docs/DETAILS.md](docs/DETAILS.md).

## NOTE
Almost daily updates due to aggressive bug fixing and feature optimizations and additions
1. Google Maps Automotive + Youtube Music: Now Playing Card - ongoing updates, main cause of daily updates
2. Files by Google: USB Drives - just started working on Android 10 BYD Destroyer 05 Dilink 3.0
3. Others are fine and havent really encountered bugs. Please report immediately if you encounter one.

## FUTURE PLANS
1. Spotify support for Now Playing Cards patch (After I have finalized the Youtube Music patch)

## INSTALLATION
1. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/byd-app-morphe-patches`
2. Add any other source an app's section asks for, and patch the app in **expert mode** (Morphe Manager warns that
   the patches come from several sources: continue).

## Google Maps Automotive
### Navigation voice engine
Use it **with** [fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches),
**in place of** their **Navigation speech** patch.
1. Add both sources: this one and `https://github.com/fangkampanat/google-maps-automotive-patches`.
2. Select fangkampanat's patches **except Navigation speech**, and **Navigation voice engine** from this source.
3. In Maps' **Settings → Voice engine**: choose the engine (Maps restarts).
### Saved Home and Work
When another app asks Maps to "navigate home" or "navigate to work", Maps goes to your saved Home or Work instead of
searching for places called "Home". Home and Work must be set in Maps.
### Assistant button
Maps' own **Gemini** button opens the
[BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant). Maps normally shows that button
only with Google's car assistant; with this patch it shows while the BYD Destroyer Assistant is installed, in Maps'
own Gemini look (its Gemini logo and listening animation) instead of the old mic.
### Now playing card
A card on the map with the song YouTube Music is playing: its picture, title and artist, a wavy seek bar,
play/pause, previous and next, and the song's lyrics scrolling with it.

Select **Now playing card** when patching **both** Maps and YouTube Music. In YouTube Music it does nothing on its
own: it only lets Maps patched with these patches show the card. For lyrics, also select Morphe's
**Third-party lyrics** for YouTube Music.

| Large | Small |
|---|---|
| ![Now playing card, large](.github/assets/now-playing-card-large.webp) | ![Now playing card, small](.github/assets/now-playing-card-small.webp) |

- **Tap** the card to switch between large and small. **Drag** it up or down to move it.
- It sits away from Maps' own controls. **Drag it sideways** to put it on their side instead: there it stays between
  Maps' navigation card and trip card, without covering them. Drag it back the same way.
- The large card is as tall as the space between Maps' navigation card and trip card (measured while navigating).
- The **lyrics button** (lines icon) hides or shows the lyrics. The **X** closes it to a round button; tap that to
  open it again.

**Settings → Now playing card** (in Maps)

| Setting | Default | |
|---|---|---|
| Card styles | Small and Large | Which of the two styles the card uses: **Small** (title, artist and controls) and **Large** (tall, with lyrics). With both on, a tap on the card switches between them; with only one on, the card stays in that style. |
| Map centre | Beside the card | While the card is open, Maps centres the map (and the car) in the widest part of the map nothing covers: navigating, between the card and Maps' navigation card; otherwise, between the card and the other edge of the screen. **Maps' own**: the middle of the screen, which the card can cover. In 3D (tilted) view the road can look a little slanted, since Maps' horizon stays in the middle of the screen. |

**Patch options** (Maps)

| Option | Default | |
|---|---|---|
| Lyrics | on | Off: no lyrics and no lyrics button. |
| Card position | Top | Where the card starts: top or bottom. |
| Music app | empty | Empty: YouTube Music. Or another music app's package name. |

## Files by Google

Install **MicroG-RE** ([MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)) first, then patch Files by Google
with both patches.

- **MicroG-RE support**: runs without Google Play services. The patched app replaces the original (uninstall the
  original first if Android refuses).
- **USB drives**: the drive appears under **USB storage**; Files asks once for access to it. To eject, use the car's
  settings or just unplug it.

## YouTube Music

### Assistant autoplay

When the [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant) is asked to play
something, YouTube Music plays it in the background. Select it together with Morphe's
own YouTube Music patches. Tested with YouTube Music **9.35.54**.

| Option | Default | |
|---|---|---|
| Every request | off | Off: only the BYD Destroyer Assistant's requests play straight away. On: every app's do. |

## Patch log

> **For the developer only. Don't select it** unless the developer asks you for a log. It is temporary and will be
> removed later.

It adds a **Maps log**, **YT Music log** or **Files log** icon. Open it, tap **Recording**, reopen the app and do what
goes wrong, then open the icon again to **View**, **Save** or **Share** the log. Turn it off when done.

## License

GPLv3. See [LICENSE](LICENSE) and [NOTICE](NOTICE). Parts of the Google Maps patch are ported from
[fangkampanat/google-maps-automotive-patches](https://github.com/fangkampanat/google-maps-automotive-patches) (GPLv3).
Not affiliated with Morphe, Google or BYD.
