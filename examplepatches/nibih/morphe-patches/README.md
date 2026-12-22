# 👋🧩 Nibih's Morphe Patches

Custom Morphe patches for Android apps.

## ❓ About

Personal collection of Morphe patches.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/nibih/morphe-patches

<a href="https://morphe.software/add-source?github=nibih/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.14.0](https://github.com/nibih/morphe-patches/releases/tag/v1.14.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**18 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Clue Period &amp; Cycle Tracker**](PATCHES.md#clue-period--cycle-tracker-comclueandroid) | 6 | `283.0`, `282.0`, `281.0`, `275.0` | [`com.clue.android`](https://play.google.com/store/apps/details?id=com.clue.android) |
| 2 | [**MovingLife**](PATCHES.md#movinglife-commovingmovinglife) | 8 | `5.13.1` | [`com.moving.movinglife`](https://play.google.com/store/apps/details?id=com.moving.movinglife) |
| 3 | [**ReadEra**](PATCHES.md#readera-orgreadera) | 4 | `26.12.04+2380`, `26.11.06+2360` | [`org.readera`](https://play.google.com/store/apps/details?id=org.readera) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Nibih's Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE)
