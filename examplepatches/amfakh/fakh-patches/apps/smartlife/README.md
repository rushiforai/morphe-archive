# Smart Life, Tuya Smart, BARDI and SYNC by Krisbow

Patches for four apps built on the Tuya SDK. They share one set of patches, so one bundle covers all
of them.

| App | Package | Version | Source |
|---|---|---|---|
| Smart Life | `com.tuya.smartlife` | `7.12.3-877`, `7.12.6-880`, `7.14.0-891`, `7.14.3-893`, `7.14.3-894`, `7.14.6-897` | XAPK from APKPure, APKM from APKMirror ("SmartLife - Smart Living") |
| Tuya Smart | `com.tuya.smart` | `7.12.3-870`, `7.12.6-872`, `7.13.0-875`, `7.13.3-877`, `7.14.0-881`, `7.14.3-884`, `7.14.6-887` | APKM from APKMirror, APK or XAPK from APKPure |
| BARDI Smart Home | `com.bardi.smart.home` | `1.5.3` | XAPK from APKPure |
| SYNC by Krisbow | `com.kawanlama.smartklic` | `3.1.2` | XAPK from APKPure |

## Patches

| Category | Patch | Apps | What it does |
|---|---|---|---|
| Layout | Hide Plus button | Smart Life, Tuya Smart | Removes the "Plus" pill from the home header. |
| Layout | Hide Recommended for you | Smart Life, Tuya Smart | Removes the "Recommended for You" section and its cards from the home screen. |
| Layout | Hide AI ask bar | Smart Life, Tuya Smart | Removes the "How can I help?" Tuya AI bar above the navigation bar. |
| Layout | Hide Nearby Devices popup | all | Removes the "Access to Nearby Devices" popup that comes up when you open a device, and opens the panel without asking for the permission. Devices controlled over Bluetooth still ask for it. On by default in Morphe, but it does nothing until its switch on the Fakh Patches page is turned on. |
| Layout | Hide Explore tab | Smart Life, Tuya Smart | Removes the Explore tab from the navigation bar. |
| Layout | Hide Rewards Hub | Smart Life, Tuya Smart | Removes the "Rewards Hub" row and its banner from the Me tab. |
| Layout | Hide My Orders | Smart Life, Tuya Smart | Removes the "My Orders" row from the Me tab. |
| Layout | Hide Tuya AI Web Version | Smart Life, Tuya Smart | Removes the "Tuya AI Web Version" row from the Me tab. |
| Layout | Hide Discovery tab | Krisbow | Removes the Discovery tab from the navigation bar. |
| Layout | Hide Discovery | Krisbow | Removes the "Discovery" article cards from the Home tab. |
| Layout | Hide Mall tab | BARDI | Removes the Mall tab from the navigation bar. |
| Layout | Hide Me banner | BARDI | Removes the "Enjoy Your Smart Life" banner and its ad slot from the Me tab. |
| Layout | Hide App Mall | BARDI | Removes the "App Mall" row from the Me tab. |
| Theme | Glass navigation bar | all | Draws the navigation bar as a floating, translucent capsule with a sliding selection pill, in the app's own colors, and the Home page scrolls behind it. The AI ask bar floats above it as glass too. Slide a finger along it to switch tabs. The **Hide tab labels** switch (off by default) removes the text under the icons. |
| Theme | Glass cards | all | Draws the cards on the Home tab as glass in the app's own colors, and gives the weather card a glass edge over its weather background. |
| Theme | Hide background image | Krisbow | Removes the picture behind the Home and Scene tabs and leaves the plain theme color. |
| Theme | Dark device panels | all | Darkens device control panels that have no dark mode of their own while the phone is in dark mode, using Android's automatic dark theme. On by default in Morphe, but it does nothing until the Dark Device Panels switch on the Fakh Patches page is turned on; turn it off again when a panel looks wrong. |
| Privacy | Hide ads | Smart Life, Tuya Smart | Removes the ad banners and the AdMob ad entry. |
| Privacy | Disable analytics | Smart Life, Tuya Smart | Stops AppsFlyer from tracking installs and in-app events, turns off Firebase Analytics, Crashlytics, Performance and Sessions, and stops the Tuya SDK's usage, timing, crash statistics and real-time log uploads. |
| Privacy | Disable analytics | BARDI | Turns off Firebase Analytics, Crashlytics, Performance and Sessions, Facebook App Events, and the Tuya SDK's usage, timing, crash statistics and real-time log uploads. |
| Privacy | Disable analytics | Krisbow | Turns off Firebase Analytics, Crashlytics, Performance and Sessions, and the Tuya SDK's usage, timing, crash statistics and real-time log uploads. |
| Feature | Swipe between tabs | all | Swipe sideways to go to the next or previous tab of the navigation bar, with a slide animation. Where Scene shows Automation and Tap-to-Run as tabs (BARDI), it switches between them first. Does not act where something under the finger can scroll sideways. |
| Feature | Spoof signature | all | Lets the patched app start. Without it the app's integrity check closes it a few seconds after it opens. |
| Feature | GmsCore support | Smart Life, Tuya Smart, BARDI | Makes "Sign in with Google" and location work by signing in through [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE) instead of Google Play services. Needs Morphe MicroG (or legacy ReVanced MicroG) installed and signed in to a Google account. |
| Theme | Themed icon | all | Adds the themed (monochrome) app icon of Android 13 and later, which follows the wallpaper colors. |

Settings has a Fakh Patches row above About that opens a page with one switch for each of these patches, in sections by where they act. They are all on until turned off, except Hide tab labels, Hide Nearby Devices popup and Dark Device Panels, which start off. A change applies after the app restarts, except for Hide Nearby Devices popup and Dark Device Panels.

The layout patches, Glass navigation bar, Glass cards, Dark device panels, Swipe between tabs, Hide ads, Disable analytics, Spoof signature and GmsCore support are on by default.

## Signature check

The native security library reads the app's signing certificate and kills the process when it
is not Tuya's, so a resigned app closes a few seconds after it starts. **Spoof signature** makes the
app see the original certificate again, through a PackageManager proxy (the same idea as
[ApkSignatureKillerEx](https://github.com/L-JINBIN/ApkSignatureKillerEx)). Keep it on.

The installed app must be replaced: the Play Store build is signed with another key, so uninstall it
first (local data is lost, devices stay in your Tuya account).

## Google sign-in

The app signs in through Android's Credential Manager, which on Android 14+ goes to Google's own
Play services and skips GmsCore. **GmsCore support** turns that framework provider off so the app
falls back to the Play services one, which is pointed at Morphe MicroG (or legacy ReVanced MicroG).

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-1.19.1-all.jar patch -p patches/build/libs/patches-<version>.mpp -o smartlife-patched.apk <app XAPK or APKM>
```

## Getting the APK

Download the XAPK from APKPure by hand (Smart Life, BARDI, SYNC by Krisbow) or the APKM from APKMirror (Tuya Smart). Morphe Manager's own lookup only knows APKMirror
and Uptodown pages.
