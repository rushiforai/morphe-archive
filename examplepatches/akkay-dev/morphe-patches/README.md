# 👋🧩 Akkay Patches

<p align="center">
  <a href="https://github.com/akkay-dev/morphe-patches/releases"><img src="https://img.shields.io/github/v/release/akkay-dev/morphe-patches?include_prereleases&style=for-the-badge" alt="GitHub Release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/akkay-dev/morphe-patches?style=for-the-badge" alt="License"></a>
  <a href="https://github.com/akkay-dev/morphe-patches/stargazers"><img src="https://img.shields.io/github/stars/akkay-dev/morphe-patches?style=for-the-badge" alt="GitHub Stars"></a>
  <a href="https://github.com/akkay-dev/morphe-patches/network/members"><img src="https://img.shields.io/github/forks/akkay-dev/morphe-patches?style=for-the-badge" alt="GitHub Forks"></a>
  <a href="https://github.com/akkay-dev/morphe-patches/issues"><img src="https://img.shields.io/github/issues/akkay-dev/morphe-patches?style=for-the-badge" alt="GitHub Issues"></a>
</p>

> [!NOTE]
> This is an independent community patch collection maintained by [akkay-dev](https://github.com/akkay-dev) for use with [Morphe](https://morphe.software). It is not affiliated with or authored by the official Morphe project.

## 📖 Contents

- [How to use these patches](#-how-to-use-these-patches)
- [Patches list](#-patches-list)
- [Issues & bug reports](#-issues--bug-reports)
- [FAQ](#-faq)
- [Building locally](#️-building-locally)
- [Disclaimer](#️-disclaimer)
- [Credits & License](#️-credits)

## 📲 How to use these patches

Click the button below to add this source directly to **Morphe Manager**, or manually add `https://github.com/akkay-dev/morphe-patches`:

<a href="https://morphe.software/add-source?github=akkay-dev/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.4.0](https://github.com/akkay-dev/morphe-patches/releases/tag/v1.4.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**12 patches** across **6 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**AdGuard**](PATCHES.md#adguard-comadguardandroid) | 2 | `4.17.0` | [`com.adguard.android`](https://play.google.com/store/apps/details?id=com.adguard.android) |
| 2 | [**AdGuard TV (Android TV)**](PATCHES.md#adguard-tv-android-tv-comadguardandroid) | 2 | `4.16.2` | [`com.adguard.android`](https://play.google.com/store/apps/details?id=com.adguard.android) |
| 3 | [**Battery Guru**](PATCHES.md#battery-guru-compaget96batteryguru) | 1 | `2.5.1.5`, `2.5.1.1` | [`com.paget96.batteryguru`](https://play.google.com/store/apps/details?id=com.paget96.batteryguru) |
| 4 | [**ES File Explorer**](PATCHES.md#es-file-explorer-comestrongsandroidpop) | 1 | `4.4.3.9` | [`com.estrongs.android.pop`](https://play.google.com/store/apps/details?id=com.estrongs.android.pop) |
| 5 | [**File Manager Plus**](PATCHES.md#file-manager-plus-comalphainventorfilemanager) | 2 | `3.8.6` | [`com.alphainventor.filemanager`](https://play.google.com/store/apps/details?id=com.alphainventor.filemanager) |
| 6 | [**SAI**](PATCHES.md#sai-commtvsai) | 4 | `2.4.3` | [`com.mtv.sai`](https://play.google.com/store/apps/details?id=com.mtv.sai) |
<!-- PATCHES_END -->

## 📬 Issues & bug reports

Found a broken patch or have a request? Open an issue using one of the templates below:

- [🐞 Bug report](https://github.com/akkay-dev/morphe-patches/issues/new?template=bug_report.yml)
- [⭐ Feature / app request](https://github.com/akkay-dev/morphe-patches/issues/new?template=feature_request.yml)

Before opening an issue, please search existing issues first and include the target app package name, exact app version, APK/APKM source format, and the `Akkay Patches` release version used.

## ❓ FAQ

### Which APK version or format should I download?
Always prefer the exact verified version and container format (`APK` or `APKM`) listed under **Supported versions** in the [patches list](#-patches-list) from a clean source such as APKMirror or Uptodown (`arm64-v8a` recommended for modern devices). Avoid pre-modded or repacked APKs.

### Why doesn't Google Sign-In work in a patched app?
Re-signing an Android app changes its certificate signature, which causes Google Play Services to reject OAuth/Google login unless the app supports MicroG or alternative sign-in methods (such as email/password).

### How do I receive `dev` pre-release updates?
Enable **Pre-release** in your Morphe Manager patch source settings for `akkay-dev/morphe-patches`, or stay on the default channel for stable `main` releases.

## 🛠️ Building locally

1. Run `./gradlew buildAndroid` (JDK 21+ required; no GitHub token needed).
2. Locate the compiled `.mpp` bundle in `patches/build/libs/patches-*.mpp`.
3. Apply the bundle with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for full setup details.

## ⚠️ Disclaimer

> **Legal Notice**
>
> This repository is provided strictly for **educational and research purposes**.
> - This project is **not affiliated** with any of the third-party application developers listed above, nor with the official Morphe project.
> - Use these patches **at your own risk**. The author assumes no responsibility for account bans, data loss, or other consequences.
> - Users are encouraged to **support app developers** by purchasing legitimate subscriptions if they find the applications useful.
> - If you are a rights holder or developer with concerns regarding a patch, please [open an issue](https://github.com/akkay-dev/morphe-patches/issues) and it will be reviewed promptly.

## ❤️ Credits

- [Morphe](https://github.com/MorpheApp) & [Morphe Patches Template](https://github.com/MorpheApp/morphe-patches-template)
- [ReVanced](https://github.com/ReVanced)
- Everyone who tests patches and reports issues

## 📜 License

Akkay Patches are licensed under the [GNU General Public License v3.0](LICENSE) — see [NOTICE](NOTICE) for additional terms under GPLv3 Section 7.
