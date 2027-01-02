# APKPure

Patches for **APKPure** (`com.apkpure.aegon`), versions `3.20.8605`, `3.20.8606`, `3.20.8607`, and `3.20.8608`, as an APK from APKPure.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | Default | What it does |
|---|---|---|---|
| Ads | Hide ads | On | Removes the splash ad, the sponsored banner on app pages, the sponsored apps marked "AD" and every other ad slot. |
| Ads | Hide promos | On | Removes APKPure's own promotions: promo popups, the floating promo, the Must-Have Apps popup, the Exploring card, the game tools card, the Game Discount banner and Weekly Recommend Apps. |
| Ads | Hide Telegram channel | On | Removes the APKPure Telegram channel card from every page and the Telegram button in the app detail toolbar. |
| Ads | Hide cleaner | On | Removes the junk cleaner card and the Battery Saver, App Cleaner, Large Files and More Functions shortcuts from the Me page. |
| Appearance | Disable animated icons | On | Shows the first frame of animated images, such as the shining icons of sponsored apps, and keeps the share icon on the app detail page fixed. |
| Appearance | Static search hint | On | Keeps the search box on its own "Search apps & games" text instead of rotating through server hints. |
| Feature | GmsCore support | On | Makes "Continue with Google" work by signing in through [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE) (GmsCore) instead of Google Play services. Needs Morphe MicroG (or legacy ReVanced MicroG) installed and signed in to a Google account. |
| Navigation bar | Hide Games and Tools tabs | On | Removes the Games and Tools tabs from the navigation bar. |
| Privacy | Disable analytics | On | Turns off analytics and tracking (Firebase, Facebook App Events, AppMetrica, Tencent Bugly, RMonitor, Beacon and Qimei device IDs) and removes the dialog that asks to send Android device info. |
| Privacy | Disable auto scan | On | Stops the Me page from scanning the storage for junk files every time it opens. |

## Known limits

- **Hide Games and Tools tabs**: links or notifications that open one of the removed tabs were not tested.
- **Hide ads**: the server did not send a splash ad while testing, so the skip was checked only as a clean start in under a second.
- The toolbar Telegram button (**Hide Telegram channel**) and the share icon animation (**Disable animated icons**) were checked on one app page each.
- Tencent HTTPDNS, the Datong and VideoReport event SDKs and the Vungle, Bigo and apicfast providers are not patched.

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o apkpure-patched.apk <APKPure 3.20.8608 APK>
```
