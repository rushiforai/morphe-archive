# 70ny0 Morphe patches

App patches for use with [Morphe](https://morphe.software).
This is an independent project. It is not part of Morphe and not affiliated with the apps it patches.

## How to use

Click the button, or add this repo's URL to Morphe Manager as a patch source: https://github.com/70ny0/morphe-patches

<a href="https://morphe.software/add-source?github=70ny0/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

You need the original APK of a supported version. This repo does not provide any app.
The patches are written against the exact versions listed below. Other versions are not supported.

## Patches

<!-- PATCHES_START -->
> **[v1.4.0](https://github.com/70ny0/morphe-patches/releases/tag/v1.4.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**81 patches** across **12 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Correio da Manhã**](PATCHES.md#correio-da-manhã-ptcofinacmandroid) | 6 | `5.0.4` | [`pt.cofina.cmandroid`](https://play.google.com/store/apps/details?id=pt.cofina.cmandroid) |
| 2 | [**Expresso**](PATCHES.md#expresso-ptimpresapubexpresso) | 5 | `7.0.4` | [`pt.impresapub.expresso`](https://play.google.com/store/apps/details?id=pt.impresapub.expresso) |
| 3 | [**Jornal de Notícias**](PATCHES.md#jornal-de-notícias-comnewspaperdirectjnandroid) | 11 | `7.3.260501` | [`com.newspaperdirect.jn.android`](https://play.google.com/store/apps/details?id=com.newspaperdirect.jn.android) |
| 4 | [**O Jogo**](PATCHES.md#o-jogo-comnewspaperdirectojogoandroid) | 11 | `7.3.260501` | [`com.newspaperdirect.ojogo.android`](https://play.google.com/store/apps/details?id=com.newspaperdirect.ojogo.android) |
| 5 | [**Observador**](PATCHES.md#observador-ptobservadormobileandroid) | 6 | `4.12.3` | [`pt.observador.mobile.android`](https://play.google.com/store/apps/details?id=pt.observador.mobile.android) |
| 6 | [**Opto SIC**](PATCHES.md#opto-sic-comimpresaopta) | 6 | `4.6.3` | [`com.impresa.opta`](https://play.google.com/store/apps/details?id=com.impresa.opta) |
| 7 | [**Público**](PATCHES.md#público-ptpublicoandroid) | 2 | `3.5.0`, `3.5.2` | [`pt.publico.android`](https://play.google.com/store/apps/details?id=pt.publico.android) |
| 8 | [**Record**](PATCHES.md#record-ptcofinaadroidrec) | 7 | `4.5.13` | [`pt.cofina.adroidrec`](https://play.google.com/store/apps/details?id=pt.cofina.adroidrec) |
| 9 | [**RTP Play**](PATCHES.md#rtp-play-ptrtpplay) | 10 | `2.0.75`, `2.0.76` | [`pt.rtp.play`](https://play.google.com/store/apps/details?id=pt.rtp.play) |
| 10 | [**RTP Play (Android TV)**](PATCHES.md#rtp-play-android-tv-ptrtpplay) | 7 | `1.0.70` | [`pt.rtp.play`](https://play.google.com/store/apps/details?id=pt.rtp.play) |
| 11 | [**TSF**](PATCHES.md#tsf-comnewspaperdirecttsfandroid) | 8 | `7.4.260629` | [`com.newspaperdirect.tsf.android`](https://play.google.com/store/apps/details?id=com.newspaperdirect.tsf.android) |
| 12 | [**TVI Player (Android TV)**](PATCHES.md#tvi-player-android-tv-ptioltviplayerandroidtv) | 2 | `2.0.12` | [`pt.iol.tviplayer.androidtv`](https://play.google.com/store/apps/details?id=pt.iol.tviplayer.androidtv) |
<!-- PATCHES_END -->

## Building

- Run `./gradlew buildAndroid`. It needs JDK 21 and the Android SDK.
- The patches file is written to `patches/build/libs/patches-*.mpp`.
- Apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager, like any other patches file.
- `tools/local-test.sh <package> <version> <originals-dir>` builds the patches and applies them to an original APK you supply.

## Issues

Report a problem with the [bug report form](https://github.com/70ny0/morphe-patches/issues/new/choose). Say which app version you patched and add the log.

## Disclaimer

These patches are provided as they are, with no warranty. You are responsible for how you use them and for following the terms of the apps and the law where you live.

## License

Licensed under the [GNU General Public License v3.0](LICENSE). See the [NOTICE](NOTICE) for the Morphe name restriction.
