# 🧩 Bestest Patches

**Bestest Patches** is a collection of custom patches for Android apps, built for **Morphe Manager**. This repository shares patch releases, supported app versions, and the source code used to create them.

## ❓ About

The goal of Bestest Patches is simple: make useful app modifications available through one Morphe source. Patches are version-specific, so always check compatibility before applying one.

## 🚀 Add Bestest Patches to Morphe

Tap the button below to add this repository as a source in Morphe Manager.

<a href="https://morphe.software/add-source?github=HelioFloxZ/bestest-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add Bestest Patches to Morphe" height="48">
</a>

You can also add the source manually:

`https://github.com/HelioFloxZ/bestest-patches`

### Using the source

1. Add **Bestest Patches** in Morphe Manager.
2. Open the available patch list.
3. Select a patch that matches your installed app version.
4. Apply it and follow Morphe Manager's instructions.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/HelioFloxZ/bestest-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Google Phone**](PATCHES.md#google-phone-comgoogleandroiddialer) | 1 | `experimental 251.0.1043207106-publicbeta-downloadable` | [`com.google.android.dialer`](https://play.google.com/store/apps/details?id=com.google.android.dialer) |
<!-- PATCHES_END -->

See [PATCHES.md](PATCHES.md) for the generated compatibility list and patch descriptions.

## 📱 Compatibility

- Each patch targets specific app versions.
- Experimental patches may fail or stop working after an app update.
- Check the package name and version before patching.
- Keep a copy of the original app so you can restore it if needed.
- Google Phone call-recording support may still depend on Google's own country, device, and feature eligibility checks. Follow local recording laws and ensure everyone involved is appropriately informed.

## 🐛 Report an issue

If a patch fails, open an issue and include:

- Patch name.
- App package name and version.
- Android version and device model.
- The error message or steps needed to reproduce the problem.

Do not attach private call recordings, phone numbers, account credentials, or other sensitive personal data.

## 🛠️ Build from source

1. Clone this repository.
2. Run `./gradlew buildAndroid`.
3. Find the generated `.mpp` bundle in `patches/build/libs/patches-*.mpp`.
4. Add the bundle to Morphe Manager and test it with the matching app version.

For more information, see the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation).

## 📜 License

Bestest Patches is licensed under the [GNU General Public License v3.0](LICENSE).
