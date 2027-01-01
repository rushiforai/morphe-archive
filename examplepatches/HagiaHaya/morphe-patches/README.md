# 🧩 HagiaHaya Patches

Patches for use with [Morphe](https://morphe.software).

## ❓ About

Patches for the [Wykop.pl](https://wykop.pl), [Pepper.pl](https://www.pepper.pl), [Slack](https://slack.com) and [Happy Color](https://play.google.com/store/apps/details?id=com.pixel.art.coloring.color.number) apps, such as removing ads, sanitizing sharing and deal links, keeping Slack messages older than the free plan shows, and unlimited hints in Happy Color.

The Pepper patches also have experimental support for the other apps built from the code of Pepper.pl: Pepper.com (nl.pepper.com), Dealabs, mydealz, hotukdeals, Chollometro, Preisjäger, PromoDescuentos and Pepper of pepperdeals.com and pepperdeals.se. They apply to these apps, but were only tried on a device with Pepper.pl.

### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=HagiaHaya/morphe-patches

The **GmsCore support** patch makes signing in with Google work in the patched app, which
needs [Morphe MicroG](https://github.com/MorpheApp/morphe-microg/releases/latest) 8.0 or newer installed.
Push notifications of the patched app also go through Morphe MicroG. MicroG-RE 7 and older is a
separate app that these patches no longer use.

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.6.0](https://github.com/HagiaHaya/morphe-patches/releases/tag/v1.6.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**179 patches** across **16 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Chollometro**](PATCHES.md#chollometro-comchollometro) | 14 | `experimental 8.23.02` | [`com.chollometro`](https://play.google.com/store/apps/details?id=com.chollometro) |
| 2 | [**Dealabs**](PATCHES.md#dealabs-comdealabsappsandroid) | 15 | `experimental 8.23.02` | [`com.dealabs.apps.android`](https://play.google.com/store/apps/details?id=com.dealabs.apps.android) |
| 3 | [**Happy Color**](PATCHES.md#happy-color-compixelartcoloringcolornumber) | 3 | `experimental 2.24.3` | [`com.pixel.art.coloring.color.number`](https://play.google.com/store/apps/details?id=com.pixel.art.coloring.color.number) |
| 4 | [**Hero of Aethric**](PATCHES.md#hero-of-aethric-comavalonrpg) | 2 | `4.0.12` | [`com.avalon.rpg`](https://play.google.com/store/apps/details?id=com.avalon.rpg) |
| 5 | [**Hotukdeals**](PATCHES.md#hotukdeals-comtippingcanoehukd) | 15 | `experimental 8.23.02` | [`com.tippingcanoe.hukd`](https://play.google.com/store/apps/details?id=com.tippingcanoe.hukd) |
| 6 | [**Jakdojade**](PATCHES.md#jakdojade-comcitynavjakdojadeplandroid) | 6 | `7.3.12` | [`com.citynav.jakdojade.pl.android`](https://play.google.com/store/apps/details?id=com.citynav.jakdojade.pl.android) |
| 7 | [**mydealz**](PATCHES.md#mydealz-comtippingcanoemydealz) | 15 | `experimental 8.23.02` | [`com.tippingcanoe.mydealz`](https://play.google.com/store/apps/details?id=com.tippingcanoe.mydealz) |
| 8 | [**Pepper**](PATCHES.md#pepper-comtippingcanoepepperpl) | 15 | `8.23.02` | [`com.tippingcanoe.pepperpl`](https://play.google.com/store/apps/details?id=com.tippingcanoe.pepperpl) |
| 9 | [**Pepper**](PATCHES.md#pepper-compepperdeals) | 15 | `experimental 8.23.02` | [`com.pepperdeals`](https://play.google.com/store/apps/details?id=com.pepperdeals) |
| 10 | [**Pepper**](PATCHES.md#pepper-sepepperdeals) | 15 | `experimental 8.23.02` | [`se.pepperdeals`](https://play.google.com/store/apps/details?id=se.pepperdeals) |
| 11 | [**Pepper.com**](PATCHES.md#peppercom-comtippingcanoepeppernl) | 15 | `experimental 8.23.02` | [`com.tippingcanoe.peppernl`](https://play.google.com/store/apps/details?id=com.tippingcanoe.peppernl) |
| 12 | [**Pixel Art**](PATCHES.md#pixel-art-comeuropositpixelcoloring) | 3 | `10.10.0` | [`com.europosit.pixelcoloring`](https://play.google.com/store/apps/details?id=com.europosit.pixelcoloring) |
| 13 | [**Preisjäger**](PATCHES.md#preisjäger-compreisjaeger) | 15 | `experimental 8.23.02` | [`com.preisjaeger`](https://play.google.com/store/apps/details?id=com.preisjaeger) |
| 14 | [**PromoDescuentos**](PATCHES.md#promodescuentos-comtippingcanoepromodescuentos) | 15 | `experimental 8.23.02` | [`com.tippingcanoe.promodescuentos`](https://play.google.com/store/apps/details?id=com.tippingcanoe.promodescuentos) |
| 15 | [**Slack**](PATCHES.md#slack-comslack) | 12 | `26.12.40.0` | [`com.Slack`](https://play.google.com/store/apps/details?id=com.Slack) |
| 16 | [**Wykop.pl**](PATCHES.md#wykoppl-plwykopdroid) | 4 | `5.1.3` | [`pl.wykop.droid`](https://play.google.com/store/apps/details?id=pl.wykop.droid) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

HagiaHaya Patches are licensed under the [GNU General Public License v3.0](LICENSE)
