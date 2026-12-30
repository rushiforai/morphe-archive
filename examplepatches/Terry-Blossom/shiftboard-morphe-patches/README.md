# 🧩 ShiftBoard CSV Export Patches (Terry-Blossom)

Morphe patches for the ShiftBoard app (`jp.co.recruit.shiftboard`).

## ❓ About

Adds a **「シフト履歴をCSVエクスポート」** row to the ShiftBoard Settings screen.
Tapping the row exports all locally stored shifts (`transactions.db` / `TS_SHIFT_DATA`)
to `Downloads/ShiftBoard/shiftboard_shifts_yyyyMMdd_HHmmss.csv` (UTF-8 with BOM).

- Existing login, account and API code is **not** modified.
- No new permissions are added.
- Verified targets: ShiftBoard **6.4.1** (versionCode 60401) and **5.96.0** (versionCode 59600).
  Other versions are declared as experimental.
- ShiftBoard is distributed as an App Bundle: a plain APK is only the bundle base and needs
  its config splits to install (use an XAPK / bundle where available).
- Patch and CSV specification: [docs/spec.md](docs/spec.md)

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Terry-Blossom/shiftboard-morphe-patches

<a href="https://morphe.software/add-source?github=Terry-Blossom/shiftboard-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.1](https://github.com/Terry-Blossom/shiftboard-morphe-patches/releases/tag/v1.0.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**シフトボード**](PATCHES.md#シフトボード-jpcorecruitshiftboard) | 1 | `6.4.1`, `5.96.0` | [`jp.co.recruit.shiftboard`](https://play.google.com/store/apps/details?id=jp.co.recruit.shiftboard) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid` (JDK 21 and Android SDK required)
- The built patches `.mpp` file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle:
  `java -jar morphe-desktop-*-all.jar patch -p patches-*.mpp shiftboard.apk`

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Terry-Blossom ShiftBoard Patches are licensed under the [GNU General Public License v3.0](LICENSE)
