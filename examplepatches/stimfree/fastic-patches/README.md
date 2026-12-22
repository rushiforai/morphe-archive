# 🧩 Stimfree Patches

Morphe patches for [Fastic](https://fastic.com) (`de.fastic.app`) and [PsychonautWiki Journal](https://psychonautwiki.org/wiki/PsychonautWiki_Journal) (`com.isaakhanimann.journal`).

## How to use

Click the button below, or manually add this repo URL to Morphe Manager: https://github.com/stimfree/fastic-patches

<a href="https://morphe.software/add-source?github=stimfree/fastic-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches

### Fastic (`de.fastic.app`)

| 💊 Patch | 📜 Description |
|----------|----------------|
| **Spoof signing certificate** | Reports the original signing certificate to Firebase so the app works after being re-signed. |
| **Unlock Fastic Plus** | Reports an active `fastic_plus` entitlement to the Flutter layer. |

**Supported app versions:** Fastic `1.277.0` (Android 12+, min SDK 32), plus experimental support for other versions.

### PsychonautWiki Journal (`com.isaakhanimann.journal`)

| 💊 Patch | 📜 Description |
|----------|----------------|
| **Unlock premium** | Reports the RevenueCat `premium` entitlement as active. |
| **Bypass PairIP license check** | Skips the PairIP license verification that closes the app after re-signing. |

**Supported app versions:** Journal `18.2` (Android 12L+, min SDK 32), plus experimental support for other versions.

## 🛠️ Building locally

```bash
./gradlew buildAndroid
```

The built patch bundle is written to `patches/build/libs/patches-*.mpp`. Apply it using [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Stimfree Patches are licensed under the [GNU General Public License v3.0](LICENSE).
