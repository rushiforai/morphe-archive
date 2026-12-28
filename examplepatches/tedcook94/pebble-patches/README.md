# ⌚🥏 Pebble Patches

Patches that add Pebble smartwatch support to disc golf apps. Compatible with Morphe.

## ❓ About

| App | Watchapp |
|---|---|
| UDisc | [Scorecard for UDisc](https://apps.repebble.com/2deda7bc503a4cea914c7092) |
| PDGA Live | [Scorecard for PDGA Live](https://apps.repebble.com/b36795f1604b4f56b8e764bc) |

The patches connect each app to the Pebble phone app (Core "Pebble" app or microPebble) through
[PebbleKit Android 2](https://github.com/pebble-dev/PebbleKitAndroid2). Each app also needs its watchapp
installed on the watch. The watchapps are also attached to each
[release](https://github.com/tedcook94/pebble-patches/releases) as `.pbw` files.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/tedcook94/pebble-patches

<a href="https://morphe.software/add-source?github=tedcook94/pebble-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

### Set up PDGA Live

1. Uninstall PDGA Live from the Play Store. This signs you out and erases scores that haven't uploaded, so do it
   between events.
2. Install the patched PDGA Live and the PDGA Live watchapp. PDGA Live doesn't need MicroG.
3. Open your scorecard on the phone. The watchapp opens on its own.

PDGA Live shows a notification and keeps running while a scorecard is open, so the watch still works with the
phone locked. You review and submit the scorecard on the phone.

### Set up MicroG for UDisc

UDisc's `GmsCore support` patch needs [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE/releases/latest)
**8.0.0 or later** for maps and location:

1. Install Morphe MicroG. It installs next to MicroG 7 and copies your accounts from it.
2. In Android's settings, set MicroG's location permission to "Allow all the time".
3. In MicroG's settings, turn on the Wi-Fi, cell and online location options.

Without step 2, UDisc freezes when you open a map. Without step 3, it may not find your location, and its map
opens in Minnesota. UDisc tells you if MicroG or its permission is missing.

If you patched UDisc with v1.0.x of these patches, patch it again before you uninstall MicroG 7.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.0](https://github.com/tedcook94/pebble-patches/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**PDGA Live**](PATCHES.md#pdga-live-compdgamobile) | 1 | `1.10.1` | [`com.pdga.mobile`](https://play.google.com/store/apps/details?id=com.pdga.mobile) |
| 2 | [**UDisc**](PATCHES.md#udisc-comregasoftwareudisc) | 2 | `24.3.10`, `24.3.4` | [`com.regasoftware.udisc`](https://play.google.com/store/apps/details?id=com.regasoftware.udisc) |
<!-- PATCHES_END -->

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Pebble Patches are licensed under the [GNU General Public License v3.0](LICENSE), with the additional
conditions in [NOTICE](NOTICE).
