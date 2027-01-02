# KOMPAS.com

Patches for **KOMPAS.com** (`com.ertanto.kompas.official`, "KOMPAS.com+ News Updates" on APKPure), versions `9.8.7`, `9.8.9` and `9.9.1`, as an XAPK.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | What it does |
|---|---|---|
| Ads | Hide ads | Removes the ad banners together with their grey "Iklan" block from the home feed, articles, lists and the Video tab, the native ad in the home feed, the video ad before a video starts, the Teads video ad in articles, the full-screen ad, and the banners on kompas.com pages opened in the app (such as Harga Emas). |
| Privacy | Disable analytics | Stops AppsFlyer, Mixpanel and Insider from tracking installs, reads and other in-app events, and turns off Firebase Analytics, Crashlytics, Performance and Sessions. |
| Feature | Stop autoplay | Stops the videos in the "Video Pilihan" block under an article from playing on their own. They play when tapped. |
| Feature | Hide rating prompt | Removes the "Beri rating aplikasi Kompas.com" sheet that asks to rate the app. |
| Feature | GmsCore support | Makes "Login dengan Google" work by signing in through Morphe MicroG (or legacy ReVanced MicroG) (GmsCore) instead of Google Play services. Needs Morphe MicroG (or legacy ReVanced MicroG) installed and signed in to a Google account. |
| Fix | Fix push notifications | Makes breaking news notifications arrive in the patched app. |
| Theme | Themed icon | Adds the themed (monochrome) app icon of Android 13 and later, which follows the wallpaper colors. |

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o kompas-patched.apk <KOMPAS.com 9.9.1 APK>
```

## Getting the APK

Download the `9.9.1` APK from APKPure by hand. Morphe Manager's own lookup only knows APKMirror
and Uptodown pages.
