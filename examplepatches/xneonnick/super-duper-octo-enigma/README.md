# In-call audio patches

Patches for use with Morphe. "Play audio during calls" lets Samsung Internet and Firefox play
video with sound during a phone or VoIP call.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/xneonnick/super-duper-octo-enigma

<a href="https://morphe.software/add-source?github=xneonnick/super-duper-octo-enigma">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/xneonnick/super-duper-octo-enigma/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Firefox**](PATCHES.md#firefox-orgmozillafirefox) | 1 | — | [`org.mozilla.firefox`](https://play.google.com/store/apps/details?id=org.mozilla.firefox) |
| 2 | [**Samsung Internet**](PATCHES.md#samsung-internet-comsecandroidappsbrowser) | 1 | — | [`com.sec.android.app.sbrowser`](https://play.google.com/store/apps/details?id=com.sec.android.app.sbrowser) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

In-call audio patches are licensed under the [GNU General Public License v3.0](LICENSE)
