# nexyr Morphe Patches

Extra [Morphe](https://morphe.software) patches for Gboard, meant to be used **alongside**
[Noam's Morphe Patches](https://github.com/ImNoammm/Noams-Morphe-Patches).

### How to use these patches

Add both sources to Morphe Manager, then patch Gboard with patches from both at once:

1. Noam's Morphe Patches: https://github.com/ImNoammm/Noams-Morphe-Patches
2. This repo: https://github.com/n3xyr/nexyr-morphe-patches

<a href="https://morphe.software/add-source?github=n3xyr/nexyr-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Trackpad Shift selection

Gboard's cursor trackpad (long press on the space bar) gets a Shift key at the place of the usual
Shift key. Hold it with one finger while the other finger moves the cursor: the text from where
the cursor was when Shift went down to where it lands is selected. Lift Shift and the selection
stays; move the cursor again without Shift and it goes back to a plain cursor. It works the same
way when the trackpad is locked (hold on the lock icon).

The trackpad itself must be turned on, for example with **Enable cursor trackpad mode** from Noam's
Morphe Patches (and its switch in Gboard's No-Google settings).

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.9.0](https://github.com/n3xyr/nexyr-morphe-patches/releases/tag/v1.9.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Gboard**](PATCHES.md#gboard-comgoogleandroidinputmethodlatin) | 3 | `18.5.4.993608717-release-arm64-v8a` | [`com.google.android.inputmethod.latin`](https://play.google.com/store/apps/details?id=com.google.android.inputmethod.latin) |
<!-- PATCHES_END -->

## 🛠️ Building locally

Needs JDK 21 and the Android SDK (`local.properties` with `sdk.dir`).

```
./gradlew :patches:buildAndroid
```

The patches file is written to `patches/build/libs/`.

## 📜 License

GNU General Public License v3.0, see [LICENSE](LICENSE). Uses the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template), see [NOTICE](NOTICE).
