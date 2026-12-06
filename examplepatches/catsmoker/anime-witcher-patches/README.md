# Anime Witcher Morphe Patches

Patches for **Anime Witcher** (`com.anime.witcher`) **v1.5.0**. Use a bundle that lists
v1.5.0 as supported, or build from source.

> **Note:** Google sign-in cannot work in a re-signed build. The app's Firebase project only
> accepts ID tokens for the publisher's own signing certificate (the auth endpoint answers
> `INVALID_CERT_HASH` for any other signature, and the Credential Manager returns
> `DEVELOPER_ERROR`). Email/password sign-in and guest mode are unaffected. To restore Google
> sign-in the signing certificate SHA-1 must be added to that Firebase project's Google provider
> as an Android client for `app.catsmoker.anime.witcher` (see below).

## How to use

Click here to add these patches to Morphe: https://morphe.software/add-source?github=catsmoker/anime-witcher-patches

Or build locally (JDK 21, Android SDK, and a GitHub PAT with `read:packages` exported as
`GITHUB_TOKEN`/`GITHUB_ACTOR` for the Morphe Maven registry):

```
./gradlew buildAndroid
```

The `.mpp` file will be in `patches/build/libs/patches-*.mpp`. Apply it to the stock
Anime Witcher 1.5.0 APK using [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

## Patches and defaults (Anime Witcher 1.5.0)

| Patch | Default | What it does |
|---|---|---|
| AMOLED black theme | On | Pure black dark theme backgrounds (window, toolbars, cards, dialogs) for OLED/AMOLED screens; light appearance unchanged. |
| Android TV support and D-pad navigation | Off | Manifest TV/Fire TV declarations, leanback launcher entry, focusable content rows and D-pad focus handling. |
| Disable original ads | On | Stops the stock ad loaders and AppLovin initialization. Leaves the optional Start.io banner alone. |
| Disable VPN detection and alerts | On | Removes VPN/DNS detection and the VPN alert dialogs. |
| Play with external player | On | Episodes open in a system player chooser (VLC, MX Player, …); manga chapters open in a built-in reader. |
| Rebranding | On | Renames the app to *Anime Witcher +*, changes the package id to `app.catsmoker.anime.witcher`, badges the icon with a red +, updates Telegram links and the About credit. |
| Remove startup popup | On | Removes the update/changelog and appearance popups shown at startup. |
| Start.io banner ads | On | Adds a Start.io banner below the phone Home screen. Never shown during playback. |

Simple Mode uses the defaults. In Expert Mode:

- deselect **Start.io banner ads** to exclude the SDK and its Home banner without
  re-enabling the stock ads;
- **Rebranding** exposes three options: *Telegram handle* (default `CATSM0KER`),
  *About credit* (default `Patched by Catsmoker`) and *Keep Google sign-in button*
  (default off — see below).

Manga chapters open in a built-in reader (chapter pages in a full-screen WebView)
instead of prompting for the external **AW Player** app, so the "install AW Player"
dialog no longer appears. Episodes still open in a system player chooser.

Packaging note: the TV runtime (`extensions/extension.mpe`) and the Start.io SDK
(`extensions/startio.mpe`) live in separate extension DEX files, so deselecting a patch
leaves its code out of the patched APK.

## Google sign-in

Rebranding changes the package id and the APK is signed with a new key. Google / Firebase only
issues tokens to a certificate registered in the app's Firebase project, so the stock flow fails
with `INVALID_CERT_HASH` (web flow) or `DEVELOPER_ERROR` (Credential Manager). Neither path can
be fixed from inside the APK.

In this build the Google card is hidden: the sign-in screen shows "Patched by Catsmoker" under
the logo, plus a short hint pointing at email sign-in or guest mode instead of failing silently.
To re-enable Google sign-in, register the build's signing certificate in the Firebase project
(Authentication → Sign-in method → Google → Web SDK configuration / Android app), or build with
the *Keep Google sign-in button* option:

- package name: `app.catsmoker.anime.witcher`
- SHA-1 of the key used to sign the patched APK (for the local test key:
  `75:27:11:5B:FA:F6:8E:96:0F:D9:E7:4A:0C:6E:93:82:61:8E:1A:84`)

Without project access, use email/password or guest mode.

## Start.io banner

The banner uses Start.io app ID `211563172` with test ads off (production mode) and shows
only on the phone Home screen. The ID is set in
`extensions/startio/src/main/java/com/anime/witcher/startio/HomeBanner.java`.

The app must be approved in the Start.io dashboard for the banner to fill; an unapproved or
paused app simply logs `Start.io banner unavailable` and leaves the slot hidden. The SDK's
built-in disclosure and consent screen remains available
([Start.io privacy policy](https://www.start.io/policy/privacy-policy/)).

Start.io also requires an `app-ads.txt` file on the developer website, published at
`https://<your-domain>/app-ads.txt`. A ready copy lives in the repository root
(`app-ads.txt`, first line `start.io, 179839393, DIRECT`).

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.5.2](https://github.com/catsmoker/anime-witcher-patches/releases/tag/v1.5.2)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;8 patches total
<details open>
<summary>📦 Anime Witcher&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**🎯 Supported versions:**

| 1.5.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AMOLED black theme](#amoled-black-theme) | Sets the dark theme backgrounds (window, toolbars, cards, dialogs) to pure black (#000000) so OLED and AMOLED screens turn those pixels off and battery is saved. Light appearance is unchanged. Original APK: https://www.animewitcher.com/ |  |
| [Android TV support and D-pad navigation](#android-tv-support-and-d-pad-navigation) | Adds full Android TV / Fire TV support: manifest declarations, TV launcher entry and D-pad remote navigation (focusable content rows, focus out of the top bar, dialog focus). Original APK: https://www.animewitcher.com/ |  |
| [Disable VPN detection and alerts](#disable-vpn-detection-and-alerts) | Removes VPN/DNS detection and the VPN alert dialogs. Original APK: https://www.animewitcher.com/ |  |
| [Disable original ads](#disable-original-ads) | Stops the stock ad loaders and AppLovin initialization. Does not affect the optional Start.io test banner. |  |
| [Play with external player](#play-with-external-player) | Opens episodes in a system intent chooser (VLC, MX Player, etc.) and reads manga chapters in a built-in reader instead of requiring the AW Player app. Original APK: https://www.animewitcher.com/ |  |
| [Rebranding](#rebranding) | Renames the app to Anime Witcher +, changes its package ID, badges the icon, and updates the Telegram links and About credit. | • Telegram handle<br>• Keep Google sign-in button<br>• About credit |
| [Remove startup popup](#remove-startup-popup) | Removes the update/changelog and appearance popups that appear when the app starts. Original APK: https://www.animewitcher.com/ |  |
| [Start.io banner ads](#start-io-banner-ads) | Adds a Start.io banner below the phone home screen. Banners never appear during playback. |  |

</details>

<!-- PATCHES_END -->

> This section is generated from `patches-list.json` by
> `.github/scripts/generate_patches_readme.py` during a release; edit the patch sources, not
> this block.

## License

GPLv3
