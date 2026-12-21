# 🧩 Fastic Patches

Morphe patches for [Fastic](https://fastic.com) (`de.fastic.app`).

## How to use

Click the button below, or manually add this repo URL to Morphe Manager: https://github.com/stimfree/fastic-patches

<a href="https://morphe.software/add-source?github=stimfree/fastic-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches

| 💊 Patch | 📜 Description |
|----------|----------------|
| **Spoof signing certificate** | Reports the original signing certificate to Firebase so the app works after being re-signed. |
| **Unlock Fastic Plus** | Reports an active `fastic_plus` entitlement to the Flutter layer. |

**Supported app versions:** Fastic `1.276.0` (Android 12+, min SDK 32), plus experimental support for other versions.

## 🛠️ Building locally

```bash
./gradlew buildAndroid
```

The built patch bundle is written to `patches/build/libs/patches-*.mpp`. Apply it using [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Fastic Patches are licensed under the [GNU General Public License v3.0](LICENSE).
