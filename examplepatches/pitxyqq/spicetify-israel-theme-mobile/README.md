# Israel Mobile

The [Israel Custom](https://github.com/pitxyqq/spicetify-israel-theme) theme for **Spotify on Android**, as one
patch for [Morphe](https://morphe.software). It doesn't need Spicetify.

![Flag Blue, Jerusalem Gold, Desert Ivory and the Israel Hub](docs/palettes.jpg)

![Opening titles, two bass hits, a drop's light sweep and its cinema bars](docs/effects.jpg)

*Pictures from the stand-in app this repo is tested with, not from Spotify itself.*

- A **Star of David turning behind Spotify's pages**, with the playing artwork glowing around it
- Spotify in **Flag Blue, Jerusalem Gold or Desert Ivory**
- **Flares, shockwaves, light sweeps and cinema bars** that follow the bass
- The **Israel Hub**: playback, a visualizer, the colours, and a switch or slider for every effect

## Install

You need Spotify **9.2.4.2644** (ARM64) and Android 11 or later.

1. On your phone, open
   [**Add to Morphe**](https://morphe.software/add-source?github=pitxyqq/spicetify-israel-theme-mobile/tree/main)
   and confirm. To add it by hand instead, open **Sources > Add > Remote** in Morphe and paste:

   ```text
   https://raw.githubusercontent.com/pitxyqq/spicetify-israel-theme-mobile/main/patches-bundle.json
   ```

2. Select **Spotify** and your original Spotify APK. Check that **Israel Cinema** is selected, then patch
   and install. Use the same Morphe signing key as before, or Android will ask you to uninstall Spotify
   first, which deletes your downloads.

To update, let Morphe update the source, then patch the original APK again.

## The Israel Hub

Tap the **star on the right edge** of the screen. Drag it up or down to move it. Picking a colour restarts
Spotify.

### Bass sync asks for the microphone permission

Android files "read the phone's sound output" under the microphone permission. The patch reads the
output only, in [BassListener.java](cinema/src/main/app/israel/cinema/BassListener.java). It never opens
the microphone, records or sends anything. Say no, and everything else still works: the star keeps
turning, and each new song still gets a light sweep.

### Flashing light

The effects include flashes. Turn off **Cinematic Mode** in the Hub if flashing light affects you.

## If something doesn't work

- **A page hides the star, or text is hard to read:** turn off **Star behind the pages** in the Hub. The pages
  turn solid and the star floats in front of them.
- **The star doesn't turn:** check that **Star spin** is on in the Hub, and that animations are on in Android's
  accessibility settings.
- **No bass effects:** open the Hub. The line under the play button says why.
- **Some screens keep Spotify's colours:** those have their colours written into Spotify's code.

## With Spicetify

You can patch **Israel Cinema** together with the [Spicetify patches](https://github.com/spicetify/morphe-patches).
If their **Theme colors** patch is selected too, it sets the colours and this one adds the star and effects.

Without this patch, Spicetify for Android can only show a theme's colours and one still background image: it
ignores the rest of a theme's CSS and all JavaScript, which is where the desktop theme draws its star. For that
there are three themes with a still star in the Spicetify Marketplace. Search for **Israel Mobile**.

### With Spicetify Motion

The three **Israel Mobile** themes are animated in [Spicetify Motion](https://github.com/pitxyqq/spicetify-motion),
which is Spicetify for Android with animated themes: the star turns, the playing artwork glows behind it, and the
effects follow the bass. Each theme's `android.json` describes it. The original Spicetify for Android ignores that
file and shows the still star.

Use Spicetify Motion or the Israel Cinema patch, not both. They change the same parts of Spotify.

## What carried over from desktop

| Desktop | Here |
| --- | --- |
| Turning Star of David, artwork backdrop, flag stripes, colours | Yes |
| Flares, shockwaves, flashes, letterbox drops, camera punch, film grain | Yes |
| Biggest only / every kick, hit strength, cinema intensity | Yes |
| Opening titles, Hub, visualizer, Hebrew greeting | Yes, the greeting is in the Hub |
| Bass map made ahead of time from Spotify's waveform | Heard live instead, so it takes a few seconds of each song to settle |
| Star play button | In the Hub, not in Spotify's own player |
| Command tabs, glass panels, poster cards, page layouts, fonts | No. They are CSS, which Android's Spotify doesn't have |

## Building it

`themes/` is made by `python tools/make_wallpapers.py`. The patch is built by
[`cinema/build.sh`](cinema/build.sh). GitHub Actions builds it, applies it to a stand-in app with
Spotify's names but none of its code, and runs that on Android emulators.

## License and credits

[GPL-3.0](LICENSE). The code that lays colours over Spotify's, in [`app.israel.theme`](cinema/src/main/app/israel/theme)
and [ComposeColors.kt](cinema/src/patch/ComposeColors.kt), comes from
[Spicetify for Android](https://github.com/spicetify/morphe-patches); its notice is in [NOTICE](cinema/NOTICE).
Not affiliated with Spotify, Spicetify or Morphe.
