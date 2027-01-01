# 👋🧩 PatchCore Patches

Custom Morphe patches for apps I use.

## ❓ About

Custom Morphe patches for apps I use. This repo collects the patches I made for the apps I use.

### Nusuk (`com.moh.nusukapp`)

The Nusuk bundle combines all 7 patches into one bundle:

- **Disable analytics** — Stops analytics and telemetry collection from Firebase Analytics, Crashlytics, ContentSquare/Heap, Facebook AppEvents and Adjust while keeping the app and Facebook Login working.
- **Google login via MicroG** — Routes Nusuk's Google sign-in through Morphe MicroG RE 8.0+ (`app.morphe.android.gms`) instead of Google Play Services.
- **Disable root detection** — Forces Nusuk's root/device check to report an unrooted device and neutralizes the AppProtectionGuard block actions.
- **Disable exact alarm prompt** — Prevents Nusuk from redirecting to Android exact alarm or app info settings on every launch.
- **Disable notification permission prompt** — Prevents Nusuk from repeatedly prompting to enable notifications on launch.
- **Disable calendar permission sheet** — Hides the in-app calendar permission bottom sheet prompt.
- **Disable permission required sheet** — Hides the "Permission Required" bottom sheet prompting to open Settings.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/ItsArhamRiaz/PatchCore-Patches

<a href="https://morphe.software/add-source?github=ItsArhamRiaz/PatchCore-Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.1](https://github.com/ItsArhamRiaz/PatchCore-Patches/releases/tag/v1.2.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**7 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Nusuk**](PATCHES.md#nusuk-commohnusukapp) | 7 | `17.8.2` | [`com.moh.nusukapp`](https://play.google.com/store/apps/details?id=com.moh.nusukapp) |
<!-- PATCHES_END -->

## 📜 License

PatchCore Patches are licensed under the [GNU General Public License v3.0](LICENSE)
