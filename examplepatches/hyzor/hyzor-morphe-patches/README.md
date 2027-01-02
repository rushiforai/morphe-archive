<p align="center">
  <img src=".github/assets/logo.png" alt="Hyzor Patches" width="640">
</p>

# Hyzor Patches

Patches for apps I use, for use with [Morphe](https://morphe.software). Every patch is
client-side only: it changes how an app decides, never what the app's server grants.

### How to use these patches

Add this source to Morphe:

```
https://morphe.software/add-source?github=hyzor/hyzor-morphe-patches
```

Then patch a stock APK (or APKM/XAPK bundle) of a supported version. Morphe re-signs the
output, so uninstall the stock app first and back up your data. Updating an install signed
by the same Morphe key keeps its data.

## 🩹 Patches

[PATCHES.md](PATCHES.md) describes every patch and its options.
[How each app's patches work](docs/app-summaries.md) covers the mechanics, limits and test records.

<!-- PATCHES_START -->
> **[v1.30.0](https://github.com/hyzor/hyzor-morphe-patches/releases/tag/v1.30.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**85 patches** across **19 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.handmark.expressweather" width="24" height="24" align="absmiddle" alt=""> [**1Weather**](PATCHES.md#1weather-comhandmarkexpressweather) | 4 | `13.2.0` | [`com.handmark.expressweather`](https://play.google.com/store/apps/details?id=com.handmark.expressweather) |
| 2 | <img src="https://publicmetadata.co.uk/dev.vodik7.atvtools" width="24" height="24" align="absmiddle" alt=""> [**atvTools**](PATCHES.md#atvtools-devvodik7atvtools) | 2 | `2.0.0` | [`dev.vodik7.atvtools`](https://play.google.com/store/apps/details?id=dev.vodik7.atvtools) |
| 3 | <img src="https://publicmetadata.co.uk/com.calm.android" width="24" height="24" align="absmiddle" alt=""> [**Calm**](PATCHES.md#calm-comcalmandroid) | 1 | `7.8` | [`com.calm.android`](https://play.google.com/store/apps/details?id=com.calm.android) |
| 4 | <img src="https://publicmetadata.co.uk/com.chess" width="24" height="24" align="absmiddle" alt=""> [**Chess.com**](PATCHES.md#chesscom-comchess) | 27 | `4.10.42-googleplay` | [`com.chess`](https://play.google.com/store/apps/details?id=com.chess) |
| 5 | <img src="https://publicmetadata.co.uk/com.duolingo" width="24" height="24" align="absmiddle" alt=""> [**Duolingo**](PATCHES.md#duolingo-comduolingo) | 7 | `6.110.2`, `6.109.5` | [`com.duolingo`](https://play.google.com/store/apps/details?id=com.duolingo) |
| 6 | <img src="https://publicmetadata.co.uk/dk.tacit.android.foldersync.lite" width="24" height="24" align="absmiddle" alt=""> [**FolderSync**](PATCHES.md#foldersync-dktacitandroidfoldersynclite) | 2 | `4.17.0` | [`dk.tacit.android.foldersync.lite`](https://play.google.com/store/apps/details?id=dk.tacit.android.foldersync.lite) |
| 7 | <img src="https://publicmetadata.co.uk/com.imdb.mobile" width="24" height="24" align="absmiddle" alt=""> [**IMDb**](PATCHES.md#imdb-comimdbmobile) | 6 | `9.3.8.109380300` | [`com.imdb.mobile`](https://play.google.com/store/apps/details?id=com.imdb.mobile) |
| 8 | <img src="https://publicmetadata.co.uk/com.streetwriters.notesnook" width="24" height="24" align="absmiddle" alt=""> [**Notesnook**](PATCHES.md#notesnook-comstreetwritersnotesnook) | 2 | `3.4.19` | [`com.streetwriters.notesnook`](https://play.google.com/store/apps/details?id=com.streetwriters.notesnook) |
| 9 | <img src="https://publicmetadata.co.uk/com.teslacoilsw.launcher" width="24" height="24" align="absmiddle" alt=""> [**Nova Launcher**](PATCHES.md#nova-launcher-comteslacoilswlauncher) | 5 | `90900 (9.0.9)` | [`com.teslacoilsw.launcher`](https://play.google.com/store/apps/details?id=com.teslacoilsw.launcher) |
| 10 | <img src="https://publicmetadata.co.uk/com.nytimes.crossword" width="24" height="24" align="absmiddle" alt=""> [**NYT Games**](PATCHES.md#nyt-games-comnytimescrossword) | 3 | `6.53.0` | [`com.nytimes.crossword`](https://play.google.com/store/apps/details?id=com.nytimes.crossword) |
| 11 | <img src="https://publicmetadata.co.uk/com.kevinforeman.nzb360" width="24" height="24" align="absmiddle" alt=""> [**nzb360**](PATCHES.md#nzb360-comkevinforemannzb360) | 2 | `25.5.1` | [`com.kevinforeman.nzb360`](https://play.google.com/store/apps/details?id=com.kevinforeman.nzb360) |
| 12 | <img src="https://publicmetadata.co.uk/com.spocky.projengmenu" width="24" height="24" align="absmiddle" alt=""> [**Projectivy Launcher (Android TV)**](PATCHES.md#projectivy-launcher-android-tv-comspockyprojengmenu) | 2 | `4.74` | [`com.spocky.projengmenu`](https://play.google.com/store/apps/details?id=com.spocky.projengmenu) |
| 13 | <img src="https://publicmetadata.co.uk/com.urbandroid.sleep" width="24" height="24" align="absmiddle" alt=""> [**Sleep as Android**](PATCHES.md#sleep-as-android-comurbandroidsleep) | 3 | `20261226` | [`com.urbandroid.sleep`](https://play.google.com/store/apps/details?id=com.urbandroid.sleep) |
| 14 | <img src="https://publicmetadata.co.uk/com.snorelab.app" width="24" height="24" align="absmiddle" alt=""> [**SnoreLab**](PATCHES.md#snorelab-comsnorelabapp) | 3 | `2.34.1.8988` | [`com.snorelab.app`](https://play.google.com/store/apps/details?id=com.snorelab.app) |
| 15 | <img src="https://publicmetadata.co.uk/pl.solidexplorer2" width="24" height="24" align="absmiddle" alt=""> [**Solid Explorer**](PATCHES.md#solid-explorer-plsolidexplorer2) | 2 | `3.7.3b`, `3.6.9` | [`pl.solidexplorer2`](https://play.google.com/store/apps/details?id=pl.solidexplorer2) |
| 16 | <img src="https://publicmetadata.co.uk/se.hedekonsult.sparkle" width="24" height="24" align="absmiddle" alt=""> [**Sparkle TV (Android TV)**](PATCHES.md#sparkle-tv-android-tv-sehedekonsultsparkle) | 2 | `2.4.1` | [`se.hedekonsult.sparkle`](https://play.google.com/store/apps/details?id=se.hedekonsult.sparkle) |
| 17 | <img src="https://publicmetadata.co.uk/app.symfonik.music.player" width="24" height="24" align="absmiddle" alt=""> [**Symfonium (Android TV)**](PATCHES.md#symfonium-android-tv-appsymfonikmusicplayer) | 1 | `16.0.0 TV` | [`app.symfonik.music.player`](https://play.google.com/store/apps/details?id=app.symfonik.music.player) |
| 18 | <img src="https://publicmetadata.co.uk/tv.trakt.trakt" width="24" height="24" align="absmiddle" alt=""> [**Trakt**](PATCHES.md#trakt-tvtrakttrakt) | 3 | `3.34.3` | [`tv.trakt.trakt`](https://play.google.com/store/apps/details?id=tv.trakt.trakt) |
| 19 | <img src="https://publicmetadata.co.uk/com.yahoo.mobile.client.android.finance" width="24" height="24" align="absmiddle" alt=""> [**Yahoo Finance**](PATCHES.md#yahoo-finance-comyahoomobileclientandroidfinance) | 8 | `26.25.1` | [`com.yahoo.mobile.client.android.finance`](https://play.google.com/store/apps/details?id=com.yahoo.mobile.client.android.finance) |
<!-- PATCHES_END -->

## 🚀 Development

With JDK 27 and the Android SDK installed:

```
./gradlew :patches:buildAndroid
```

[AGENTS.md](AGENTS.md) covers the toolchain, testing, supporting new app versions and releases.

## 🙏 Credits

Most patch sets are ports of other people's work, built on the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
[Credits](docs/credits.md) names the source and license of each one.

## ⚠️ Disclaimer

- **For learning and experimentation only.** This is a personal project, provided as is and
  without warranty. Don't redistribute patched apps.
- **Made largely with AI.** An LLM coding agent produced most of the code, documentation and test
  reports, so verify what you rely on.
- **Use at your own risk.** Re-signing an app can break logins, purchases and Play Integrity, and
  may violate its terms of service. Back up your data and only patch apps you have the right to use.
- **Not affiliated** with Morphe, the patched apps or their publishers.

Read the [full disclaimer](docs/disclaimer.md).

## 📜 License

[GPLv3](LICENSE), with third-party notices in [NOTICE](NOTICE). Ported patch sets stay under their
upstream licenses.
