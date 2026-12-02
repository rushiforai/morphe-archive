# Prime Video – Filters & Languages

**Stop opening titles just to find out they have no Polish audio, or that they cost extra.**
This [Morphe](https://morphe.software) patch puts the answers straight on every tile of the
Amazon Prime Video Android app – and lets you build your own "To watch" and "Hidden" lists.

<p align="center">
  <img src="images/tiles.jpg" alt="Language and availability badges on tiles" width="320">
  &nbsp;
  <img src="images/detail.jpg" alt="Badges on the title page" width="320">
</p>

## Why this exists

I kept running into the same problems in the app:

- It kept showing me titles with **no audio in my language**.
- Many titles were simply **not available** to me, and that was not always obvious at first glance.

So the core of this patch is a set of markers: **is there audio**, **are there subtitles**, and
**is it included in your plan**. The "To watch" list came from another everyday annoyance: the app
often lost a film I had stopped halfway through.

### Also on the web

The first version of this idea was a **Chrome extension** for the Prime Video website, with similar
functionality: [Prime-Video-Filters-Languages](https://github.com/etet100/Prime-Video-Filters-Languages).
This repository is the Android version, as a Morphe patch.

> **Early version.** This patch works, but it is still rough around the edges and needs polishing.
> Feedback, bug reports and ideas are very welcome – open an issue or get in touch.

## At a glance

| | |
|---|---|
| App | Amazon Prime Video (`com.amazon.avod.thirdpartyclient`) |
| Supported versions | 3.0.481.1257, 3.0.481.1947 |
| Needs | [Morphe](https://morphe.software) (Manager or Desktop), no root |
| Patch | `Language and availability badges` |
| Language | Device language by default, any other can be picked in the panel |

### Install

1. Build the patch bundle (see [Building](#building)) or take a ready `.mpp` file.
2. Open Morphe, add the `.mpp` as a patch source and patch a supported Prime Video APK
   (APKMirror, plain `.apk`).
3. Install the patched app. Open **Settings → About & legal** to see the patch name and version.

## What you get

### Badges on every tile

Carousels, search results and the title page all show the same compact badge strip:

| Badge | Meaning |
|---|---|
| 🟢 open lock | Included with your Prime plan |
| 🔴 closed lock | Paid extra (rent / buy / add-on channel) |
| 🔊 green | Audio in your language |
| 🔊 grey | No audio in your language |
| **CC** green | Subtitles in your language |
| **CC** grey | No subtitles in your language |
| grey **?** | Not known yet (see below) |

You can tell at a glance what is worth opening – without leaving the home screen.

<p align="center">
  <img src="images/home.jpg" alt="Home screen with badges" width="360">
</p>

### Your own lists

Every tile gets two small buttons:

- **🔖 To watch** – bookmark a title for later.
- **🚫 Hide** – never see that title again. Hidden titles are removed from carousels and search
  results once the list reloads.

"To watch" is deliberately simple. It is meant as a short-term memory: a way to keep a title at
hand for a while, nothing more. The app sometimes loses a title you were about to watch or had
stopped halfway, which is why this alternative exists. Please do not expect anything fancy from it – it is not a replacement
for the official Watchlist.

Long-press a tile for the same actions in a menu. The floating bookmark button (with a counter)
opens the control panel.

### Control panel

<p align="center">
  <img src="images/panel.jpg" alt="Control panel" width="320">
  &nbsp;
  <img src="images/hidden.jpg" alt="Hidden titles list" width="320">
</p>

- Pick the language used for the badges.
- Filters: **included in my plan only**, **with audio only**, **with subtitles only**.
- Filtered tiles are **dimmed** (or removed, if you turn dimming off).
- Browse and search your **To watch** and **Hidden** lists, remove titles from them.
- Turn the tile buttons on or off.
- Back up and restore the lists.

## Good to know

- Availability and languages are read from what the app already downloads for a tile. When a
  search result does not carry them, the patch fetches the title page in the background; until
  then the badge shows a grey **?**.
- The "To watch" and "Hidden" lists are kept locally, in the app's own data on your device.
  They are not sent anywhere.
- Prime Video changes its internals often. A new app version may need a patch update; only the
  versions listed above are verified.
- The patch is unofficial and not affiliated with Amazon. Use it at your own risk.

## Building

Requires JDK 17 and a GitHub token in `~/.gradle/gradle.properties` (`gpr.user`, `gpr.key`)
to resolve the Morphe Gradle plugin from GitHub Packages.

```
./gradlew buildAndroid
```

The patch bundle is written to `patches/build/libs/` (`*.mpp`).

## Project layout

- `patches/` – the patch and its fingerprints (Kotlin).
- `extensions/extension/` – code injected into the app (Java).
- `gradle.properties` – `version` is the single place to change the version.
- `images/` – screenshots used in this README.

Analysis notes (in Polish) are kept outside this repository, in `docs/`.

## License

See [LICENSE](LICENSE) and [NOTICE](NOTICE) (Morphe license).
