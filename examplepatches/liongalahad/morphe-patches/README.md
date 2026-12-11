# NuvioTV Morphe Patches

Morphe patches for the official NuvioTV Android TV application.

## Supported patches

Official NuvioTV `1.1.1` (`com.nuvio.tv`, build 1081):

- Local Media
- Local Downloads
- Allow Importing Subs from Local Storage
- Mark SDH Subtitles
- Side-by-side installation

## Installation

Open [Liongalahad TV Morphe Patches](https://morphe.software/add-source?github=liongalahad/morphe-patches) in Morphe Manager, or enter `github.com/liongalahad/morphe-patches` under **Sources → Add**. Existing source links remain valid.

## Stremio support discontinued

Stremio now offers native profiles and add-on reordering. The Stremio patch suite, including its side-by-side installation patch, has therefore been retired. Previous releases remain available; the next release will contain NuvioTV patches only.

## Development

The [NuvioTV](nuviotv/) directory contains the patch code, app-specific tools and validation notes. Work on `dev` and report problems in the [issue tracker](https://github.com/liongalahad/morphe-patches/issues). Historical Stremio code remains in Git history.

## Build the patch bundle

Install Python 3.10 or later, JDK 21, and the Android SDK with platform 36. Set `JAVA_HOME` and `ANDROID_HOME`. Set `GITHUB_ACTOR` to your GitHub username and `GITHUB_TOKEN` to a token with `read:packages`. For builds with a populated Gradle cache, `MORPHE_GRADLE_PLUGIN_SRC` and `MORPHE_PATCHER_SRC` can point to compatible local checkouts.

```text
python build.py --version 1.2.1 --work build/1.2.1
```

The build uses the checked-out app sources and compiles one Android `.mpp` with Morphe's `buildAndroid` task. It verifies the NuvioTV extension and Android DEX, and checks package compatibility, unique patch names, defaults and options against the NuvioTV catalogue. `sources.json` defines the expected package and patch count for NuvioTV. If a change intentionally updates those expectations, refresh the relevant app's catalogue from its Gradle `:patches:generatePatchesList` task and update `sources.json` when the count changes. Run app-specific commands from the NuvioTV directory.

The work directory receives `patches-list.json`, `patches-bundle.json` and the `.mpp` under `patches/build/libs/`. Use a fresh work directory for each build. GitHub Actions checks the Android bundle and runs the NuvioTV APK matrix for NuvioTV source changes.

Publish the `.mpp`, `patches-bundle.json`, `patches-list.json`, and SHA-256 checksums as GitHub release assets. Use the Beta label in the release title and publish the beta metadata to this repository's `main` and `dev` feeds. Copy the metadata and checksums to NuvioTV's legacy `main` and `dev` feeds and the retired Stremio legacy `dev` feed (to prevent stale patch updates), using the same download URL in every copy. Confirm every active feed loads the same Android bundle. Removing the Beta label requires physical Android TV acceptance for NuvioTV.
