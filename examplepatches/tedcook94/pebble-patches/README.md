# ⌚🥏 Pebble Patches

Patches that add Pebble smartwatch support to disc golf apps. Compatible with Morphe.

## ❓ About

| App | Status | Watchapp |
|---|---|---|
| UDisc | In development | `watchapps/udisc` (planned) |
| PDGA Live | Planned | — |

The patches connect each app to the Pebble phone app (Core "Pebble" app or microPebble) through
[PebbleKit Android 2](https://github.com/pebble-dev/PebbleKitAndroid2). Each app also needs its watchapp
installed on the watch.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/tedcook94/pebble-patches

<a href="https://morphe.software/add-source?github=tedcook94/pebble-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### Set up MicroG

The `GmsCore support` patch needs [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE/releases/latest)
**8.0.0 or later** for maps and location:

1. Install Morphe MicroG. It installs next to MicroG 7 and copies your accounts from it.
2. In Android's settings, set MicroG's location permission to "Allow all the time".
3. In MicroG's settings, turn on the Wi-Fi, cell and online location options.

Without step 2, UDisc freezes when you open a map. Without step 3, it may not find your location, and its map
opens in Minnesota. UDisc tells you if MicroG or its permission is missing.

If you patched UDisc with v1.0.x of these patches, patch it again before you uninstall MicroG 7.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/tedcook94/pebble-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**UDisc**](PATCHES.md#udisc-comregasoftwareudisc) | 2 | `24.3.10`, `24.3.4` | [`com.regasoftware.udisc`](https://play.google.com/store/apps/details?id=com.regasoftware.udisc) |
<!-- PATCHES_END -->

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Pebble Patches are licensed under the [GNU General Public License v3.0](LICENSE), with the additional
conditions in [NOTICE](NOTICE).
