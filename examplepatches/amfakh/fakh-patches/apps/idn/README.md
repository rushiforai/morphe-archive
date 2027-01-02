# IDN

Patches for **IDN** (`com.idntimes.idntimes`, "IDN App: News & Entertainment" on APKPure),
version `6.70.2` (or `6.70.1`, `6.70.0`, `6.69.1`), as an XAPK or APKS bundle.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | What it does |
|---|---|---|
| Ads | Hide ads | Removes the Google ad banners from the home, article, quiz, event and live screens, and the promo popups (such as the full-screen one at launch). The free-episode ads in short movies stay. |
| Layout | Hide Create button | Removes the "+" button (write news, start a live stream) from the middle of the navigation bar. |
| Layout | Hide home tabs | Adds switches to hide the Nonton, IDN Live, Berita and Quiz tabs. |
| Layout | Hide package banner | Removes the "Beli Paket" banner from the profile. |
| Privacy | Disable analytics | Stops AppsFlyer, Firebase Analytics, Crashlytics, Google Tag Manager, comScore and Facebook events from collecting data. CleverTap stays for push and popups, without the advertising ID. Push notifications and the app's own Lifestream activity feed stay. |
| Privacy | Block device fingerprinting | Stops FingerprintJS Pro from collecting and sending a device fingerprint. The app falls back to a random device ID in its requests. Leave it out if the app keeps asking you to verify. |
| Feature | Stop autoplay | Adds an Autoplay setting that can stop the video previews and the automatic sliding of the home banners. |
| Feature | Redirect Gold purchase | Opens `connect.idn.media/my-account/gold` in the browser instead of the in-app Gold top up. |
| Feature | Allow Developer options | Lets short movies play while Developer options are turned on, instead of asking to turn them off. |
| Fix | Fix server error after idle | Retries a request with a fresh login when the saved one has expired. Without it the first open after a long break shows "Maaf, kesalahan server kami" until Muat Ulang is pressed. |
| Theme | Themed icon | Adds the themed (monochrome) app icon of Android 13 and later, which follows the wallpaper colors. |

## Fakh Patches page

Profile > Settings has a "Fakh Patches" row. The page is in Indonesian and looks like the app's own Settings, with an
Off/On chip pair per feature that was patched in. On shows the thing (a tab, the Create button, ads, the package
banner) or, for Autoplay, lets it play; Off removes it. A snackbar offers to restart the app, because the changes apply
on the next start. At least one home tab always stays.

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-1.19.1-all.jar patch -p patches/build/libs/patches-<version>.mpp -o idn-patched.apk <IDN 6.70.2 bundle>
```

## Getting the APK

Download the `6.70.2` bundle (XAPK or APKS) from APKPure or APKCube by hand. Morphe Manager's own lookup only knows APKMirror
and Uptodown pages.
