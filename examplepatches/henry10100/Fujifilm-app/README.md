# 👋🧩 Morphe Patches template

Template repository for Morphe Patches.

## ❓ About

Patches for apps I like.

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/henry10100/Fujifilm-app

<a href="https://morphe.software/add-source?github=henry10100/Fujifilm-app">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.7.126](https://github.com/henry10100/Fujifilm-app/releases/tag/v1.7.126)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**16 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Xerox Service**](PATCHES.md#xerox-service-comxeroxservice) | 9 | — | [`com.xerox.service`](https://play.google.com/store/apps/details?id=com.xerox.service) |
| 2 | [**台灣富士軟片資訊**](PATCHES.md#台灣富士軟片資訊-comxeroxmobilityportal) | 2 | — | [`com.xerox.mobility.portal`](https://play.google.com/store/apps/details?id=com.xerox.mobility.portal) |
| 3 | [**台灣富士軟片資訊保養卡**](PATCHES.md#台灣富士軟片資訊保養卡-comfujifilmmachinecard) | 3 | — | [`com.fujifilm.machineCard`](https://play.google.com/store/apps/details?id=com.fujifilm.machineCard) |
| 4 | [**員工資料查詢**](PATCHES.md#員工資料查詢-comxeroxmobilityemployee) | 2 | — | [`com.xerox.mobility.employee`](https://play.google.com/store/apps/details?id=com.xerox.mobility.employee) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UserXYZ Patches are licensed under the [GNU General Public License v3.0](LICENSE)


