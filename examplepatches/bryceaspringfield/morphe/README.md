# Morphe patches by bryceaspringfield

This repository builds an add-on patch bundle for Morphe. The source adds content filters and interface changes to the Android apps for Reddit, YouTube, and KICK.

## Use

Select this bundle together with the official Morphe Patches when patching Reddit or YouTube. Add `https://github.com/bryceaspringfield/morphe` in Morphe's Sources. The earlier `/reddit` and `/youtube` source URLs point to the same release bundle. [Add this source to Morphe](https://morphe.software/add-source?github=bryceaspringfield/morphe), [Bundle releases](https://github.com/bryceaspringfield/morphe/releases).

| App | Patches in the source | Target versions in the source |
|---|---|---|
| Reddit | The patches filter posts and comments by keyword and add navigation, sidebar, media, start page, and appearance controls. A patch also fixes search media taps. [Reddit settings](reddit/README.md) | `2026.48.0` and experimental `2026.49.0` |
| YouTube | YouTube Extras adds channel, length, topic, and category filters, automatic feedback, and playback and interface fixes. Hide playlists on Home also covers playlist cards and mixes. [YouTube settings](youtube/README.md) | `21.47.483` and experimental `21.49.124` |
| KICK | KICK Extras adds an Audio only setting, stream, clip, and chat filters, and switches for the Top gifted shelf. | `40.35.2` |

## Repository layout

| Folder | Code and outputs |
|---|---|
| `patches/` | Kotlin patch definitions include `HideKeywordContentPatch.kt`, `YouTubeExtrasPatch.kt`, and `KickExtrasPatch.kt`. The build writes the `.mpp` bundle under `patches/build/libs/`. `PatchListGenerator.kt` reads the bundle to write `patches-list.json` at the repository root. |
| `extensions/` | `reddit/`, `youtube/`, and `kick/` contain the Android code and resources the patches add to each app. Their Gradle configurations name the `.mpe` extensions. |
| `reddit/` | Holds Reddit settings documentation, translations, and `tools/karma_farmers.py`. The workflow uses the script to write `karma_farmers.txt.gz`. |
| `youtube/` | Holds YouTube settings documentation. Both app documentation folders include copies of the release bundle manifest. |
| `.github/workflows/` | `karma_farmers.yml` refreshes the account list and replaces its release file. |

## Build

From the project root:

```sh
./gradlew :patches:buildAndroid
```

The build resolves Morphe dependencies through the configured Gradle repositories, including GitHub Packages, which uses the credentials configured for the build. `MORPHE_PATCHER_DIR` can point to a local patcher checkout. Add `-PnoKick` to omit the KICK patch sources. Run `./gradlew :patches:generatePatchesList` to generate the patch list.

The root `patches-bundle.json` points Morphe to the `v0.3.17` release bundle. The target versions in the table come from the Kotlin compatibility declarations. The app guides also describe older versions.

## Data sources

The flagged-account list uses r/BotBouncer posts retrieved through Arctic Shift. The Reddit extension downloads the compressed list from a GitHub release. [Arctic Shift post search](https://arctic-shift.photon-reddit.com/api/posts/search), [Account list release](https://github.com/bryceaspringfield/morphe/releases/tag/karma-farmers).

## License

GPLv3. [License](LICENSE).
