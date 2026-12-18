# Slay the Spire Patches

Patches for **Slay the Spire** (`com.humble.SlayTheSpire` v2.6.1, `arm64-v8a`), for use with [Morphe](https://morphe.software).

## How to use

Add this repository source in Morphe: `https://github.com/S8M1T/sts-morphe-patches`

<a href="https://morphe.software/add-source?github=S8M1T/sts-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or download the `.mpp` bundle from [Releases](https://github.com/S8M1T/sts-morphe-patches/releases) and load it in [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager.

## Patches

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/S8M1T/sts-morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**7 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Slay the Spire**](PATCHES.md#slay-the-spire-comhumbleslaythespire) | 7 | `2.6.1` | [`com.humble.SlayTheSpire`](https://play.google.com/store/apps/details?id=com.humble.SlayTheSpire) |
<!-- PATCHES_END -->

## Building locally

```bash
./gradlew buildAndroid
```

The built patch bundle is written to `patches/build/libs/patches-*.mpp`.

## License

Licensed under the [GNU General Public License v3.0](LICENSE). See [NOTICE](NOTICE) for naming terms.
