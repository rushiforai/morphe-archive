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

## How the patches work

The app has four ad paths. Banners from Google Ad Manager all ask one check whether they may show, and **Hide ads**
answers no, so each slot collapses. The home feed's own ads are never fetched. Amazon DSP slots get the app's own error
result for every request, which leaves them empty. The goodreads.com pages the app opens in a WebView (such as Giveaways) get empty responses from the ad networks and
have their ad slots hidden. The Amazon bidding SDK and the Google Mobile Ads SDK are not started.

**Disable analytics** drops records at the app's two Amazon senders (Minerva and Kindle FastMetrics). The Amazon sign-in
and experiment SDKs record through Minerva too, so Minerva neither stores nor uploads anything. Amazon Pinpoint never
submits its campaign and session events; it still registers the device, which push notifications need. Bugsnag still
starts, because the app calls it afterwards, but it detects no errors or sessions and its endpoints point at the phone
itself. Firebase is turned off through its manifest switches, and the service its upload pipeline finds its backends
through is disabled.

The Amazon sign-in SDK only accepts its API key (`assets/api_key.txt`) when the app's signing certificate matches the
fingerprint in the key. **Fix sign-in** makes the app read its original certificate again, which also covers the
certificate hash Firebase sends with its requests.

**Material You** swaps the beige, near-black and green palette in the app's color resources for the wallpaper's
Material 3 colors, in both themes. Red alerts, rating stars, book covers, and other companies' buttons keep their colors.
The goodreads.com pages the app opens in a WebView (such as Settings) are repainted once they load.

**Material You** and **Material 3 Expressive** each have a switch in the app's Settings screen, under Theme. Their
resources sit in folders for a mobile country code (`mcc999`) and a mobile network code (`mnc999`) that no network has,
and the app puts those codes on its activities only while the switch is on. A change applies after the app restarts,
and with both switches off the app looks as it ships.

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o goodreads-patched.apk <Goodreads 2.78.0 APKM>
```
