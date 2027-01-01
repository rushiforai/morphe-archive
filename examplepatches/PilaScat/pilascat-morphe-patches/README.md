# PilaScat Patches

Morphe patches by PilaScat.

## ❓ About

| App | Patch | What it does | Use it with |
|---|---|---|---|
| 3B Meteo | **Unlock premium** | Reports the user as premium so premium maps, radar and features are enabled. | [Morphe](https://morphe.software) |
| 3B Meteo | **Remove ads** | Stops the in-app banner/promo slot from loading or adding any ad view. | [Morphe](https://morphe.software) |
| 3B Meteo | **Bypass consent manager** | Never launches the iubenda consent notice/popup activity and stops the consent SDK setup/refresh, so no consent config is ever fetched. | [Morphe](https://morphe.software) |
| 3B Meteo | **Block data collection** | Disables the Sentry crash/telemetry auto-init provider, so no diagnostic data leaves the device. Firebase init is deliberately left untouched to avoid a startup deadlock. | [Morphe](https://morphe.software) |
| WetterOnline | **Unlock premium** | Forces the local purchase check to always succeed, unlocking premium radar, stream customization and other subscriber features. | [Morphe](https://morphe.software) |
| WetterOnline | **Bypass consent manager** | Neutralizes the Sourcepoint consent flow so no cookie/privacy popup or blocking message is shown. | [Morphe](https://morphe.software) |
| WetterOnline | **Force dark theme** | Forces the Compose UI (and legacy night resources) to always use the Dark appearance, regardless of system or saved setting. | [Morphe](https://morphe.software) |
| WetterOnline | **Remove ads** | Blocks every gated ad placement (banner, stream, interstitial, ticker, radar slots) at the ad slot gate. | [Morphe](https://morphe.software) |
| WetterOnline | **Block data collection** | Neutralizes every AppsFlyer entry point (start, events, sessions, location) and disables the Firebase auto-init provider, so no tracking data leaves the device. | [Morphe](https://morphe.software) |
| The New York Times | **Unlock premium** | Forces every local entitlement check to succeed, unlocking the full paywall, metered articles and subscriber-only features. | [Morphe](https://morphe.software) |
| The New York Times | **Bypass consent manager** | Neutralizes the Purr consent SDK so no cookie/privacy popup or blocking message appears. | [Morphe](https://morphe.software) |
| The New York Times | **Remove ads** | Empties every ad placement flow so no ad is ever requested or rendered, and disables the Google Mobile Ads auto-init provider. | [Morphe](https://morphe.software) |
| The New York Times | **Block data collection** | No-ops AppsFlyer and comScore tracking (events, sessions, locations, lifecycle) and disables Firebase auto-initialization, so no analytics data leaves the device. | [Morphe](https://morphe.software) |
| The New York Times | **Skip onboarding & offers** | Immediately finishes the launch onboarding flow and the free-month offer interstitial instead of showing them. | [Morphe](https://morphe.software) |
| X | **App lock** | Asks for the fingerprint, face or screen lock when the app opens and when it returns after the delay chosen in the patch options. The preview in recent apps stays blank. | [Piko](https://github.com/crimera/piko) |

Each patch is its own switch: include it when patching to turn it on, leave it out to keep the app
as it is. There is no setting inside the app.

How the patches work and how they are tested: [docs/MEMORY.md](docs/MEMORY.md).

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/PilaScat/pilascat-morphe-patches

<a href="https://morphe.software/add-source?github=PilaScat/pilascat-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.5.0](https://github.com/PilaScat/pilascat-morphe-patches/releases/tag/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**15 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**3B Meteo**](PATCHES.md#3b-meteo-commeteosolutionsmeteo3b) | 4 | `4.9.24` | [`com.Meteosolutions.Meteo3b`](https://play.google.com/store/apps/details?id=com.Meteosolutions.Meteo3b) |
| 2 | [**The New York Times**](PATCHES.md#the-new-york-times-comnytimesandroid) | 5 | `12.5.0` | [`com.nytimes.android`](https://play.google.com/store/apps/details?id=com.nytimes.android) |
| 3 | [**WetterOnline**](PATCHES.md#wetteronline-dewetteronlinewetterapp) | 5 | `2026.23.1` | [`de.wetteronline.wetterapp`](https://play.google.com/store/apps/details?id=de.wetteronline.wetterapp) |
| 4 | [**X**](PATCHES.md#x-comtwitterandroid) | 1 | `12.48.1-prod.01`, `12.43.0-prod.01` | [`com.twitter.android`](https://play.google.com/store/apps/details?id=com.twitter.android) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

PilaScat Patches are licensed under the [GNU General Public License v3.0](LICENSE)
