# Ame Morphe Patches

Morphe patch source by **Ame**.

> **Right now this repository contains a single patch: `Unlock Premium` for Docutain (`com.infosoft.docutain`).** It unlocks Docutain Premium. More patches may be added later.

<a href="https://morphe.software/add-source?github=Ama-yes/ame-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

**Add to Morphe:** <https://morphe.software/add-source?github=Ama-yes/ame-morphe-patches>

**Repository (for manual add):** <https://github.com/Ama-yes/ame-morphe-patches>

## Patches

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/Ama-yes/ame-morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Docutain**](PATCHES.md#docutain-cominfosoftdocutain) | 1 | `0.2.65.1` | [`com.infosoft.docutain`](https://play.google.com/store/apps/details?id=com.infosoft.docutain) |
<!-- PATCHES_END -->

## Unlock Premium (Docutain)

Currently, the only patch in this repository unlocks **Docutain Premium** in the Docutain app.

- **App:** Docutain (`com.infosoft.docutain`)
- **Supported version:** `0.2.65.1` (versionCode `233`)
- **ABI:** `armeabi-v7a`
- **Input file:** original Docutain `0.2.65.1` full XAPK
- **Patch name:** `Unlock Premium`

The patch verifies the SHA-256 hashes of the original and replacement libraries, then
replaces:

- `lib/armeabi-v7a/libassembly-store.so`
- `lib/armeabi-v7a/libxamarin-app.so`

The patched assembly store makes the premium/license checks return `true`, rotates the
`UInterfaceMAUI.dll` module MVID so Mono JIT-compiles the patched IL instead of using the
stale AOT image, and updates the matching TypeMap module UUID in `libxamarin-app.so`.

Because the original libraries are hash-checked, the patch only applies to the exact
tested Docutain build.

### Verified result

Tested on a Realme RMX3630 (Android 14 / API 34): the app launches without crashing,
**More -> Docutain Premium** shows **Premium active**, and the License info screen shows
**Docutain Premium / License active**.

## How to use

### Add the source to Morphe

Click the **Add to Morphe** button above, or open this link to add the repository as a
patch source in Morphe:

<https://morphe.software/add-source?github=Ama-yes/ame-morphe-patches>

You can also add the repository URL manually in Morphe's patch sources:

<https://github.com/Ama-yes/ame-morphe-patches>

### Apply the patch

1. Add this repository as a patch source in Morphe.
2. Select the original Docutain `0.2.65.1` XAPK.
3. Apply the **Unlock Premium** patch and install the patched APK.

Morphe signs the patched APK with a different key than the Play Store build, so uninstall
any Play Store installation of Docutain before installing the patched APK. Uninstalling
removes app data.

## Build from source

```powershell
.\gradlew.bat buildAndroid
```

The patch bundle is written to `patches/build/libs/patches-*.mpp`.

## License

Ame Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE).
This project is not affiliated with or endorsed by Morphe.
