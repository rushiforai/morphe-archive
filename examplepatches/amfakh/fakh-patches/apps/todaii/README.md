# Todaii: Learn Japanese N5-N1

Patches for **Todaii: Learn Japanese N5-N1** (`mobi.eup.jpnews`), versions `5.6.1`, `5.6.2` and `5.6.4`, as an APKM from APKMirror or an APKS from APKCube.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | Default | What it does |
|---|---|---|---|
| Feature | GmsCore support | On | Makes Google sign-in work through [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE) (GmsCore) instead of Google Play services. |
| Premium | Premium unlock | On | Unlocks the client-side Premium and Premium AI checks and removes ads. |
| Privacy | Disable analytics | On | Stops Adjust, Facebook App Events and Firebase Analytics, Crashlytics, Performance and Sessions. |
| Theme | Themed icon | On | Adds the themed (monochrome) app icon of Android 13 and later, which follows the wallpaper colors. |

## Known limitations

Paid mock tests (for example Mock Test 3) still show "Oops, something's wrong!". Their questions come from `easyjapanese.net/api/test/detail/{idTest}`, and the server checks the account's `Authorization` token, so no client-side patch can unlock them. Premium unlock opens only the checks inside the app.

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o todaii-patched.apk <Todaii 5.6.4 APKS>
```
