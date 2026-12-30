<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/readme-banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset="assets/readme-banner-light.svg">
  <img src="assets/readme-banner-light.svg" alt="Load patches — Keep the app. Change the experience. Less tracking, fewer ads, more control.">
</picture>

<br>

A focused collection of [Morphe](https://morphe.software/) patches for the BBC
News Android app and Evie Launcher. Apply individual fixes to original app
packages rather than relying on redistributed modified APKs.

Stable releases are available on the [releases page](https://github.com/dballagi/load-morphe-patches/releases/latest).
In Morphe Manager, open **Sources > + > Remote** and add
`https://github.com/dballagi/load-morphe-patches`. Select a supported original
APK/APKM, enable the patches you want, then patch, sign and install.
All patches are off by default. Alternatively, download the `.mpp` bundle from
the release and import it locally.

**Back up your app data before installing.** A differently signed APK cannot
update your existing installation in place. Keep your signing key for future
updates; uninstalling Evie can erase its layout and settings. Local ZIP restore
supports backups exported by these patches, not retired Google Drive backups.

## Supported apps

| App | Package | Version | Version code |
| --- | --- | --- | --- |
| BBC News | `bbc.mobile.news.ww` | **2026.10.0** | **10007113** |
| Evie Launcher | `is.shortcut` | **2.14.8** | **21408000** |

Use BBC's original, complete APKM or Evie's original APK, not a modified build.

**Do not force compatibility with unsupported builds.**

Evie patches require **Android 8+**. Local backup and restore, Offline mode,
and Minimal launcher require **Android 11+**.

## Available patches

Patches are grouped by app and purpose, matching their categories in Morphe.

### BBC News

| Purpose | Patch | What it does |
| --- | --- | --- |
| Content | **Remove ads** | Removes native display ads and their layout containers, disables client-side video/audio ad tags without blocking video readiness, and hides ad slots and Undertone overlays in embedded News and Sport homepages, sections, articles and live pages, including expanded variants. |
| Content | **Hide subscription prompts** | Hides native Piano subscription prompts and purchase overlays on live-reporting webpages, without changing subscription status or account checks. |
| Playback | **Disable video autoplay** | Requires tapping Play for article videos and prevents automatic next-video playback. Optional and independent of ad removal; audio playback is unchanged. |
| Appearance | **Dark live reporting** | Makes embedded BBC News and Sport homepages, sections, articles, live pages and the BBC privacy policy follow BBC's light/dark setting, including panels, navigation, share controls, placeholders, and pagination. Also themes embedded Flourish card panels and fits them to their content while preserving map/image colors, on WebViews supporting document-start scripts. Account and sign-in pages are unchanged. |
| Privacy | **Disable usage analytics** | Disables BBC Echo/ATI, native Comscore and Chartbeat, Firebase Analytics/Crashlytics, Airship analytics, Permutive audience profiling and app-runtime Optimizely event reporting. Retains playback objects, push and feature configuration. |
| Privacy | **Disable advertising SDK initialization** | Skips Prebid/Google Mobile Ads startup and removes Google's ad initialization provider. Use with Remove ads to prevent ad components from making requests or initializing SDKs later. |
| Privacy | **Block WebView tracking** | Blocks known analytics endpoints in BBC News/Sport webpages before subresource requests are sent, including ATI, Chartbeat, Comscore, Google Analytics, Permutive, selected ad-measurement/cookie-sync endpoints and Optimizely's event endpoint. Leaves navigation, account, media and configuration hosts alone. |

### Evie Launcher

| Purpose | Patch | What it does |
| --- | --- | --- |
| Compatibility | **64-bit compatibility** | Adds matching upstream ARM64 and x86_64 native libraries for devices that cannot run 32-bit apps and removes an obsolete Recents activity entry. |
| Optimization | **Optimize resources** | Losslessly recompresses PNG images and removes superseded Android-version resources. Keeps all supported architectures, languages and screen densities. |
| Backup | **Local backup and restore** | Replaces the retired Google Drive integration with ZIP export/import through Android's system file picker and keeps a recovery snapshot before restoring. |
| Privacy | **Optional permissions** | Removes blanket permission requests and unused microphone/phone-state permissions. Makes location opt-in and adds a Permissions menu with system-settings shortcuts. |
| Privacy | **Offline mode** | Removes Evie's network permission and disables telemetry, crash uploads, push, ads and the online feed, including its browser/video components. External browser searches remain available. Includes Optional permissions and Local backup and restore. |
| Privacy | **Minimal launcher** | Removes optional permissions together with contact search/calling, badges/Gmail, wallpaper picking, lock features and other-launcher imports. Retains notification-shade gestures and Android-confirmed uninstall. Includes Offline mode. |
| Appearance | **Menu themes** | Adds Material 3-inspired System / Light / Dark menus, smoother settings navigation, and an About dialog. Uses wallpaper colours on Android 12+. |
| Appearance | **Transparent system bars** | Keeps system bars transparent, removes display-cutout bands, and lets the drawer scroll beneath the navigation bar. |
| Appearance | **Fix icon search** | Fixes case-sensitive icon searches and adds a full-screen Search all icon packs picker when multiple packs are installed, with results grouped by pack. |
| Appearance | **Per-app icon size** | Adds a 50-125% artwork-size slider, preview and reset under App options. Labels, grid cells and touch targets are unchanged. |
| Appearance | **Folder icon colour** | Adds colour, opacity and independent 50-125% size controls under Settings > Folders, with closed- and native open-folder previews over the system wallpaper. |

Menu themes uses numeric Android palette references to support both older Morphe
resource libraries and Patcher 2.9.1 without relying on renamed library types.

## Building locally

Requires Windows, JDK 21+, and an Android SDK.

- Run `.\build-patches.ps1 -JavaHome $env:JAVA_HOME`.
- Add `-RunTests` to validate the patches against the original APKs at
  `apks\bbcnews\base.apk` and `apks\evie\base.apk`. Tests also require Node.js.
- Find the bundle at `build\libs\patches-*.mpp`.
- Import the `.mpp` into Morphe Manager or
  [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

## Branding

The bundle uses **Load patches** as its display name. Its grayscale icon is
[patches-bundle.png](patches-bundle.png), with an editable vector source in
[patches-bundle.svg](patches-bundle.svg). The community website's indexed display
name is separate and also needs updating; local branding changes alone do not
rename the live listing.

## License

This is an independent project. Original apps and trademarks belong to their
respective owners.

Licensed under [GPL-3.0](LICENSE). See [NOTICE](NOTICE) for additional notices.
Packaged third-party native libraries retain their upstream licenses.

Not affiliated with or endorsed by BBC, Evie, or Morphe.

AI assistance was used to generate these patches.
