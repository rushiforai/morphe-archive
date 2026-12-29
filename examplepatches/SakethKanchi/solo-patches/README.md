# ![Solo Patches](docs/assets/shadow-reader.png)

Community-made Morphe patches for WebNovel on Android.

<p align="center">
  <a href="https://morphe.software/add-source?github=SakethKanchi/solo-patches">
    <img src="https://img.shields.io/badge/Morphe-Add%20this%20source-5b4497?style=for-the-badge" alt="Add to Morphe" width="221" height="28">
  </a>
</p>

[Releases](https://github.com/SakethKanchi/solo-patches/releases) · [Changelog](CHANGELOG.md) · [Issues](https://github.com/SakethKanchi/solo-patches/issues)

## What you get

- **Community themes:** Pick a theme with light and dark variants, and choose your icon pack separately. [Preview the dark variants](docs/assets/community-themes.png).
- **Floating bottom bar:** Turn the bottom tabs into a pill that floats over the page and shrinks while you scroll. Add a liquid glass finish if you like.
- **App icon and launch:** Pick a seasonal redesign of the WebNovel icon, and open the app without the startup splash.
- **Library backup:** Save books and reading positions to a local file. Restore missing books without duplicates or overwriting existing progress.
- **Reading controls:** Hide ads and popups, rearrange tabs, and translate comments.

All settings live in **Profile → Settings → Patch controls** inside WebNovel.

## Screenshots

**Community themes:** Catppuccin, Midnight, Moss and Parchment on the Featured page.

![Featured page in the four community themes](docs/assets/screens-themes.webp)

**Floating bottom bar:** the liquid glass pill with labels hidden, the same pill shrunk while scrolling, and its settings. The selected tab turns into Go to top once you scroll.

![Floating bottom bar, expanded and shrunk, and the Bottom tabs settings](docs/assets/screens-bottom-bar.webp)

**Patch controls:** the settings hub, the app icon picker and the Theme Gallery.

![Patch controls hub, app icon picker and Theme Gallery](docs/assets/screens-controls.webp)

## Patches

| Patch | What it does | Default |
|---|---|:---:|
| **WebNovel GmsCore compatibility** | Lets Google sign-in work through MicroG. Select it in every build. | |
| Hide ads | Hides the launch promotion, bottom-bar campaign button, reader banner, chapter-end ad and Library promotions. Rewarded ads stay. | ✓ |
| Hide popups | Hides campaign popups, floating banners, the auto check-in prompt, notification and rating nags, and reader exit popups. Adds a switch for the Featured Works page. | ✓ |
| Hide blocked authors' books | Removes books by people you blocked from tag and genre results. | ✓ |
| Copy and translate | Adds a Translate button to reviews, replies and comments, and lets you copy or translate a book's synopsis. | ✓ |
| GIF search providers | Choose KLIPY, WebNovel's own search, or GIPHY with your key for comment GIFs. | ✓ |
| Remove startup splash | Opens straight to the home screen: no logo, launch promotion or landing-page wait. | |
| Custom app icon | Eight redesigns of the WebNovel icon, switchable in Patch controls. Or use your own. | |
| Bottom bar style | Hide tab labels, set the bar height, and use a floating pill that shrinks while scrolling. | |
| Liquid glass bar | A translucent, blurred finish for the floating bar (blur on Android 12+). | |
| Main navigation controls | Reorder and hide bottom tabs. Opens Library at launch when Featured is hidden. | |
| Community themes | Parchment, Midnight, Moss and Catppuccin, each with light and dark colors, reader pages and icon packs. | |
| Material You colors | Wallpaper colors for the app and, optionally, the reader on Android 12+. | |
| AMOLED dark theme | Pure black backgrounds, bottom bar and reader pages in dark mode. | |
| Library backup | Export Library books and reading positions to a file, and restore missing ones. | |
| Disable reader reward timer | Hides the reader's corner timer. Rewards from that timer stop. | |
| Disable Firebase Analytics | Turns off Firebase Analytics collection. Not ban protection. | |
| Custom fonts | Import your own fonts for the app and the reader. Experimental; leave it off unless testing. | |

**GmsCore support (MicroG)**, **Spoof app signature** and **Provide Original app certificate** are added automatically by WebNovel GmsCore compatibility. Leave their options at the defaults.

The machine-readable list is in [patches-list.json](patches-list.json).

## Install

1. Install [Morphe Manager](https://morphe.software) and tap **Add to Morphe** above.
2. Open an untouched **WebNovel 8.26.0 APKM** in Morphe. In Expert mode, select **WebNovel GmsCore compatibility** and the patches you want.
3. Patch and install. Open **Profile → Settings → Patch controls** in WebNovel.

Google sign-in defaults to Morphe MicroG (`app.morphe.android.gms`). If you use ReVanced MicroG, select `app.revanced.android.gms` when patching. Install the selected provider from a source you trust. When updating, keep the same APK signing key. See [install help](docs/DEVELOPMENT.md#installing) for details.

Unofficial patches only. No APKs, paid unlocks, or account-safety guarantees.

[Building and credits](docs/DEVELOPMENT.md) · [License](LICENSE) · [Notices](NOTICE)
