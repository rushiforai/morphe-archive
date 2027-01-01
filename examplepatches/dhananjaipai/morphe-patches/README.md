# Custom Patches

Morphe patches for some android apps. These patches are not affiliated with the app developers and may violate their terms of service. Use at your own risk.

## How to use

Click the button below, or manually add this repo URL to Morphe Manager: https://github.com/dhananjaipai/morphe-patches

<a href="https://morphe.software/add-source?github=dhananjaipai/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

You can also apply the released `patches-*.mpp` bundle with Morphe Desktop.

## Patches

> **Note:** The PocketPal patch is not needed for Android APKs downloaded from [PocketPal's GitHub](https://github.com/a-ghorbani/pocketpal-ai) releases, which are already ungated. It was added only to learn and test the agentic patch-generation setup.

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/dhananjaipai/morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**CallReel**](PATCHES.md#callreel-iogithubfluxismcallreel) | 2 | `1.3.5` | [`io.github.fluxism.callreel`](https://play.google.com/store/apps/details?id=io.github.fluxism.callreel) |
| 2 | [**PocketPal**](PATCHES.md#pocketpal-compocketpalai) | 1 | `1.25.1` | [`com.pocketpalai`](https://play.google.com/store/apps/details?id=com.pocketpalai) |
| 3 | [**Universal**](PATCHES.md#universal) | 1 | — | — |
<!-- PATCHES_END -->


## Building locally

```bash
./gradlew buildAndroid
```

The built bundle is written to `patches/build/libs/patches-*.mpp`. Apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) and [patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md) for more information.

## License

These patches are licensed under the [GNU General Public License v3.0](LICENSE).
