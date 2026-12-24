# Goodreads

Patches for **Goodreads** (`com.goodreads`), version `2.78.0 Build 4`, as an APKM from APKMirror.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | What it does |
|---|---|---|
| Ads | Hide ads | Removes banner, feed, search, book page and web page ads. |
| Fix | Fix sign-in | Makes signing in work in the patched app. |
| Layout | Hide Help button | Removes the Help button from the More menu. |
| Theme | Material 3 Expressive | Rounds cards, covers, buttons and sheets, fills the search bar, marks the open tab with a pill and turns shelves, reading activity, genres, the book page and profiles into cards and the More menu into filled tiles. |
| Theme | Material You | Uses your wallpaper's colors (Android 12+). |
| Theme | Custom font | Lets you use your system font or a font file you pick instead of the app's Proxima Nova and Copernicus text. |
| Privacy | Disable analytics | Turns off Amazon Minerva, FastMetrics and Pinpoint event uploads, Bugsnag error and session reports and Firebase Analytics, and removes the advertising ID permissions. |

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o goodreads-patched.apk <Goodreads 2.78.0 APKM>
```
