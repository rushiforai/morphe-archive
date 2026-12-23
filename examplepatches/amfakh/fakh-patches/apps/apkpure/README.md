# APKPure

Patches for **APKPure** (`com.apkpure.aegon`), version `3.20.8605`, as an APK from APKPure.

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
| Feature | GmsCore support | On | Makes "Continue with Google" work by signing in through [microG RE](https://github.com/MorpheApp/microg-RE) (GmsCore) instead of Google Play services. Needs microG RE installed and signed in to a Google account. |
| Navigation bar | Hide Games and Tools tabs | On | Removes the Games and Tools tabs from the navigation bar. |
| Privacy | Disable analytics | On | Turns off analytics and tracking (Firebase, Facebook App Events, AppMetrica, Tencent Bugly, RMonitor, Beacon and Qimei device IDs) and removes the dialog that asks to send Android device info. |
| Privacy | Disable auto scan | On | Stops the Me page from scanning the storage for junk files every time it opens. |

## How the patches work

**Hide ads** does not start the ad system, which also removes the splash ad, and also opens the Store at once when the server still sends a splash ad, the same exit the app takes when it has no ad.

Most "Hide" patches stub the bind method of the card class the server places on a page, so the card stays hidden wherever it appears. Cards that are a top-level list item also get a height of 0, so no empty gap is left behind. **Hide promos** and **Hide Telegram channel** also hide the Game Discount banner and the Telegram card on the Me page in the layout, and **Hide promos** empties the footer cards of the App Management tabs.

Most "Hide" patches stub the bind method of the card class the server places on a page, so the card stays hidden wherever it appears. Cards that are a top-level list item also get a height of 0, so no empty gap is left behind.

**Hide Games and Tools tabs** removes the two entries from the tab list the navigation bar is built from, so only Store and Me are left.

**Disable animated icons** also makes the experiment lookup answer "off" for the share animation. **Hide Telegram channel** also drops the community button the server sends, so the toolbar keeps its share icon. **Static search hint** stops the server hints from replacing the search box text.

**GmsCore support** sends the app's "Continue with Google" to microG RE with APKPure's original signing certificate SHA-1. APKPure's own sign-in code is in a plugin it downloads at runtime, so the patch replaces the app's call into that plugin and uses the plugin's Play services classes to talk to microG RE.

**Disable analytics** stubs the Firebase, Facebook, AppMetrica, Tencent Bugly, RMonitor, Beacon and Qimei startup and report paths, and skips the User Experience Improvement Plan dialog.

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
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o apkpure-patched.apk <APKPure 3.20.8605 APK>
```
