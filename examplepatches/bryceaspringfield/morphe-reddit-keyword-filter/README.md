# Morphe patches by bryceaspringfield

An add-on patch bundle for Reddit, YouTube, and KICK on Android.

## Screenshot

![Morphe add-source screen for the bryceaspringfield/morphe bundle](docs/images/add-source.png)

## Install

- [Add this source to Morphe](https://morphe.software/add-source?github=bryceaspringfield/morphe).
- For Reddit or YouTube, select this bundle together with the official Morphe Patches.
- In patched Reddit or YouTube, open **Settings > Morphe**. [Reddit settings](reddit/README.md) · [YouTube settings](youtube/README.md)
- The [bundle manifest](patches-bundle.json) lists the release Morphe downloads. [Bundle releases](https://github.com/bryceaspringfield/morphe/releases)

## Patches in the source

| App | Patch names | Target versions |
| --- | --- | --- |
| Reddit | Hide keyword content, Navigation and sidebar, Media options, and Fix search media taps | `2026.48.0`, `2026.49.0` (experimental) |
| Reddit | Disable QUIC, Hide popups, and Start page | Same as above |
| Reddit | Hide Premium and ad promotions, Hide Reddit Gold, and No Gold effects | Same as above |
| Reddit | Morphe branding, Pure black background, Say subreddits, and Screen refresh rate | Same as above |
| YouTube | YouTube Extras | `21.47.483`, `21.49.124` (experimental) |
| KICK | KICK Extras | `40.35.2` |

- Reddit filters posts and comments by keyword, subreddit, author, flair, type, score, and comment count.
- YouTube Extras filters by channel, video length, topic, and category, and adds automatic feedback and playback controls.
- KICK Extras adds Audio only and filters for streams, clips, and chat.

## Build

Run with the configured Gradle repositories. Add `-PnoKick` to omit KICK.

```sh
./gradlew :patches:buildAndroid
./gradlew :patches:generatePatchesList
```

## Repository layout

| Folder | Contents |
| --- | --- |
| `patches/` | Kotlin patch definitions and bundle build |
| `extensions/` | Android extension code and resources |
| `reddit/`, `youtube/` | App settings guides and source manifests |

The Reddit account list comes from r/BotBouncer posts retrieved through Arctic Shift. [Account list release](https://github.com/bryceaspringfield/morphe/releases/tag/karma-farmers) · [GPLv3 license](LICENSE)
