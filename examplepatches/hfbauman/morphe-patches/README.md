# Custom Morphe Patches (Colgate Connect, HotWired & Waze)

Custom Morphe patches by **hfbauman**:
- **Colgate Connect** (`com.colgate.hum` `2.27.0`): offline survival, local database backup/restore, custom branding, and side-by-side package renaming.
- **HotWired** (`com.hotwired.mec` `1.1.4`): Android Auto IoT support (`CarAppService`) to control paired heated gear zones (Off, Low, Medium, High, Max, and `-1`/`+1` steps) directly from your Android Auto head unit, plus side-by-side package renaming.
- **Waze** (`com.waze` `5.29.5.0`, experimental `5.30.0.0`): forked/imported from [Forsigh/waze-patches](https://github.com/Forsigh/waze-patches) (`v0.30.79`, GPLv3), adding an in-app settings panel, map & UI themes, speed cameras, Driving assistant, Android Auto enhancements, ad/telemetry removal, and more — plus a custom **Change package name** patch for side-by-side installation. Tracked automatically via nightly upstream sync against `Forsigh/waze-patches`.

> **Android Auto note (HotWired & Waze):** Because patched apps are sideloaded, enable **Unknown sources** in Android Auto (**Settings → tap Version 10× → Developer settings → Unknown sources**) — or install with Morphe Manager's **Install as Play Store** option — so patched apps appear in Android Auto.

## Upstream Attribution & Credits

- **Waze patches (`io.github.forsigh.waze` & `extensions/waze`)**: Upstream source from [Forsigh/waze-patches](https://github.com/Forsigh/waze-patches) (GPLv3), which itself builds on work by [@Raitofod](https://github.com/Raitofod), [Loupric/morphe-waze-music-patch](https://github.com/Loupric/morphe-waze-music-patch), [aaayd/waze-custom-patches](https://github.com/aaayd/waze-custom-patches), [MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches), [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), and OpenStreetMap contributors (ODbL 1.0). See upstream's [CREDITS.md](https://github.com/Forsigh/waze-patches/blob/main/CREDITS.md) for full details.

## How to use these patches

Tap the button below, or manually add this repository URL to **Morphe Manager** (`Sources -> + -> Remote`):

`https://github.com/hfbauman/morphe-patches`

<a href="https://morphe.software/add-source?github=hfbauman/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/hfbauman/morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**50 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Colgate Connect**](PATCHES.md#colgate-connect-comcolgatehum) | 5 | `2.27.0` | [`com.colgate.hum`](https://play.google.com/store/apps/details?id=com.colgate.hum) |
| 2 | [**HotWired**](PATCHES.md#hotwired-comhotwiredmec) | 2 | `1.1.4` | [`com.hotwired.mec`](https://play.google.com/store/apps/details?id=com.hotwired.mec) |
| 3 | [**Waze**](PATCHES.md#waze-comwaze) | 43 | `5.29.5.0`, `experimental 5.30.0.0`, `experimental 5.30.4.900` | [`com.waze`](https://play.google.com/store/apps/details?id=com.waze) |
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
