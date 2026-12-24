# CNN Indonesia

Patches for **CNN Indonesia** (`com.cnn.indonesia`), versions `2.50.7` and `2.50.8`, as an APK from APKMirror.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | What it does |
|---|---|---|
| Ads | Hide ads | Removes the ad banners, native "Promoted" ads, sticky ads and full-screen ads, and the ads on cnnindonesia.com pages opened in the app. |
| Feature | Merge article pages | Shows every page of a multi-page article in one continuous article, without the page numbers. |
| Feature | Hide rating prompt | Removes the sheet that asks to rate the app. |
| Privacy | Disable analytics | Stops Detik Analytics and Google Analytics from recording screens and events, and turns off Firebase Analytics, Crashlytics, Performance and Sessions. |
| Theme | Themed icon | Adds the themed (monochrome) app icon of Android 13 and later, which follows the wallpaper colors. |

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-1.19.1-all.jar patch -p patches/build/libs/patches-<version>.mpp -o cnn-patched.apk <CNN Indonesia 2.50.8 APK>
```
