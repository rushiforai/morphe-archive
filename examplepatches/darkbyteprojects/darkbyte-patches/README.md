<div align="center">

# 🧩 DarkByte Patches

</div>

### ❓ About

Custom [Morphe](https://morphe.software) patches for unlocking features in Android apps.

### 🚀 Usage

[![Add to Morphe Manager](https://img.shields.io/badge/Add%20to-Morphe%20Manager-blue?style=for-the-badge)](https://morphe.software/add-source?github=darkbyteprojects/darkbyte-patches)

1. Install [Morphe Manager](https://morphe.software) on your Android device
2. Click the badge above or add `https://github.com/darkbyteprojects/darkbyte-patches` as a patch source
3. Download the correct APK format (XAPK/APKM) from the links in the table
4. Select the app and apply patches in Morphe Manager


### 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.8.0](https://github.com/darkbyteprojects/darkbyte-patches/releases/tag/v1.8.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**16 patches** across **6 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**CREX**](PATCHES.md#crex-incricketexchangeappcricketexchange) | 2 | `26.12.05` | [`in.cricketexchange.app.cricketexchange`](https://play.google.com/store/apps/details?id=in.cricketexchange.app.cricketexchange) |
| 2 | [**Dainik Bhaskar**](PATCHES.md#dainik-bhaskar-comaktadainikbhaskaractivity) | 3 | `17.4.0` | [`com.ak.ta.dainikbhaskar.activity`](https://play.google.com/store/apps/details?id=com.ak.ta.dainikbhaskar.activity) |
| 3 | [**Divya Bhaskar**](PATCHES.md#divya-bhaskar-comaktadivyabhaskaractivity) | 4 | `17.4.0` | [`com.ak.ta.divya.bhaskar.activity`](https://play.google.com/store/apps/details?id=com.ak.ta.divya.bhaskar.activity) |
| 4 | [**HabitKit**](PATCHES.md#habitkit-comroehlhabitkit) | 2 | `1.19.5` | [`com.roehl.habitkit`](https://play.google.com/store/apps/details?id=com.roehl.habitkit) |
| 5 | [**Hindu Calendar**](PATCHES.md#hindu-calendar-comalokmandavganehinducalendar) | 1 | `9.4.0` | [`com.alokmandavgane.hinducalendar`](https://play.google.com/store/apps/details?id=com.alokmandavgane.hinducalendar) |
| 6 | [**Samsung Capture**](PATCHES.md#samsung-capture-comsamsungandroidappsmartcapture) | 4 | `6.2.12`, `6.2.44.29` | [`com.samsung.android.app.smartcapture`](https://play.google.com/store/apps/details?id=com.samsung.android.app.smartcapture) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches `.mpp` file is found in `patches/build/libs/patches-*.mpp`
- Patch the `.mpp` file using Morphe tools like any other patch bundle.

### ⭐ Request a Patch

Want a new app patched? [Open a patch request](https://github.com/darkbyteprojects/darkbyte-patches/issues/new?template=feature_request.yml).

> **Note:** Not all apps can be patched. Server-side features (AI, cloud sync, server-validated subscriptions) cannot be bypassed.

### 🐞 Report a Bug

Found an issue with an existing patch? [Open a bug report](https://github.com/darkbyteprojects/darkbyte-patches/issues/new?template=bug_report.yml).

### ⚠️ Disclaimer

> This project is provided for **educational and research purposes only**. The patches in this repository modify third-party applications and may violate the terms of service of those applications.
>
> - This project is **not affiliated** with any of the app developers listed above.
> - Use these patches **at your own risk**. The author is not responsible for any consequences.
> - If you are a developer or rights holder and believe this project infringes on your rights, please [submit a takedown request](https://github.com/darkbyteprojects/darkbyte-patches/issues/new/choose) and the relevant patches will be **promptly removed**.
> - Users are encouraged to **support developers** by purchasing legitimate subscriptions if they find the apps useful.

### 📜 License

This project is licensed under the [GNU General Public License v3.0](LICENSE)
