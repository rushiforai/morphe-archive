# Colgate Connect & Custom Morphe Patches

Custom Morphe patches by **hfbauman**, including offline survival, local backup/restore, custom branding, and side-by-side package renaming patches for **Colgate Connect** (`com.colgate.hum` `2.27.0`).

## How to use these patches

Tap the button below, or manually add this repository URL to **Morphe Manager** (`Sources -> + -> Remote`):

`https://github.com/hfbauman/morphe-patches`

<a href="https://morphe.software/add-source?github=hfbauman/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/hfbauman/morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**5 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Colgate Connect**](PATCHES.md#colgate-connect-comcolgatehum) | 5 | `2.27.0` | [`com.colgate.hum`](https://play.google.com/store/apps/details?id=com.colgate.hum) |
<!-- PATCHES_END -->

## Building locally

1. Add a GitHub Personal Access Token (`read:packages`) to `~/.gradle/gradle.properties`:
   ```properties
   gpr.user=YOUR_GITHUB_USERNAME
   gpr.key=ghp_YOUR_TOKEN
   ```
2. Run:
   ```bash
   ./gradlew :patches:buildAndroid
   ```
3. The built `.mpp` bundle is at `patches/build/libs/patches-*.mpp`.

## License

Licensed under the [GNU General Public License v3.0](LICENSE).
