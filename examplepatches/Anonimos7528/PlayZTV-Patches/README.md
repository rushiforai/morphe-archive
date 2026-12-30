# PlayZ TV Patches

A small set of community patches for **PlayZ TV 2.6**, distributed as a Morphe patch bundle (`.mpp`). This project is independently maintained and is not an official Morphe project.

## Included patches

| Patch | What it does | Default |
| --- | --- | --- |
| Clear search on navigation | Closes and clears the search view when navigating between screens. | On |
| Hide playback controls at stream open | Prevents the player controls from appearing automatically when a stream opens or changes layout. | On |
| Pin favourite categories to the top | Moves favourite categories before the remaining categories while preserving order within each group. | Off |

The patches target package `com.playz.tv`, version `2.6`. Compatibility depends on the expected PlayZ TV classes and methods being present in that version.

## Build

Use the Gradle wrapper from the repository root:

```sh
./gradlew :patches:check :patches:buildAndroid :patches:generatePatchesList
```

The bundle is written to:

```text
patches/build/libs/patches-1.0.0.mpp
```

The build only includes the three patches listed above and their required helper code. Example sources and other unreviewed sources are not part of the bundle.

## Install

Build the `.mpp` bundle, then use Morphe Manager's patch-bundle import/add-patches workflow to select `patches/build/libs/patches-1.0.0.mpp`. Select the desired patches for a compatible PlayZ TV 2.6 installation and follow Morphe Manager's normal patching workflow. This repository does not distribute a PlayZ TV APK.

## License and attribution

This repository retains the template project's `LICENSE` and `NOTICE` files. Morphe is referenced only to describe compatibility and the bundle format; this project is not authored, endorsed, or maintained by the Morphe project. See `LICENSE` and `NOTICE` for the applicable terms and attribution requirements.
