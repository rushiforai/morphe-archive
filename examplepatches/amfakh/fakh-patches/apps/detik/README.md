# detikcom

Patches for **detikcom** (`org.detikcom.rss`), versions `7.15.0`, `7.15.1` and `7.15.2`, as an APK from APKMirror.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | What it does |
|---|---|---|
| Ads | Hide ads | Removes the ad banners, native ads, full-screen ads and video ads, and the ads on detik.com pages opened in the app. |
| Ads | Hide related products | Removes the related product cards and buttons from vertical videos. |
| Privacy | Disable analytics | Stops Detik Analytics from recording screens and events, keeps the Android ID out of article pages, and turns off Firebase Analytics, Crashlytics, Performance and Sessions. |
| Feature | Merge article pages | Shows every page of a multi-page article in one continuous article, without the page numbers. |
| Feature | Stop autoplay | Stops the videos and live streams embedded in articles from playing on their own. They play when tapped. |
| Feature | Hide rating prompt | Removes the "Suka membaca detikcom?" sheet that asks to rate the app. |
| Fix | Fix push notifications | Makes breaking news notifications arrive in the patched app. |
| Theme | Static Milidetik icon | Replaces the animated Milidetik navigation bar icon with a static monochrome icon. |
| Theme | Themed icon | Adds the themed (monochrome) app icon of Android 13 and later, which follows the wallpaper colors. |

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o detik-patched.apk <detikcom 7.15.2 APK>
```
