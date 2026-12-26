# Windy

Patches for **Windy** (`com.windyty.android`, "Windy.com - Weather Forecast" on APKMirror),
versions `51.3.2`, `51.4.4` and `51.5.0`, as an APKM.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | Default | What it does |
|---|---|---|---|
| Feature | GmsCore support | On | Makes "Log in with Google" work through [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE) (GmsCore) instead of Google Play services. |
| Layout | Hide news | On | Removes the news article under the weather on the start screen. Weather alerts still show there. |
| Premium | Premium unlock | On | Unlocks client-side Windy Pro features on your phone: deeper map zoom, the premium calendar view, and the rest of the premium screens and settings. The "Go Premium" button disappears. Server-gated features (such as 1-hour and 15-day location forecasts) stay as they are for free accounts. |
| Privacy | Disable analytics | On | Stops AppsFlyer, Facebook App Events, Firebase uploads and Windy's own usage statistics and error reports. |

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-1.19.1-all.jar patch -p patches/build/libs/patches-<version>.mpp -o windy-patched.apk <Windy APKM>
```

## Getting the APK

Download the `51.3.2`, `51.4.4` or `51.5.0` APKM from APKMirror. Morphe Manager looks the app up on APKMirror itself,
so it can take you to that page.
