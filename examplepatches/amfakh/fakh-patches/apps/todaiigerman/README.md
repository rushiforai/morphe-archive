# Todaii: Learn German A1-C1

Patches for **Todaii: Learn German A1-C1** (`mobi.eup.easygerman`), versions `2.8.2`, `2.8.3`, `2.8.4` and `2.8.6`, as an XAPK from APKPure or an APKS from APKCube.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | Default | What it does |
|---|---|---|---|
| Feature | GmsCore support | On | Makes Google sign-in work through [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE) (GmsCore) instead of Google Play services. |
| Premium | Premium unlock | On | Unlocks the client-side Premium and Premium AI checks and removes ads. |
| Privacy | Disable analytics | On | Stops AppMetrica, Facebook App Events, and Firebase Analytics, Crashlytics, Performance and Sessions. |
| Theme | Themed icon | On | Adds the themed (monochrome) app icon of Android 13 and later, which follows the wallpaper colors. |

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o todaiigerman-patched.apk <Todaii German 2.8.6 bundle>
```
