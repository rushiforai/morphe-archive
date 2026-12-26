# 👋🧩 Morphe Patches template

Template repository for Morphe Patches.

## ❓ About

Patches for apps I like.

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/chriskim121225-ui/Cat-s-Patches

<a href="https://morphe.software/add-source?github=chriskim121225-ui/Cat-s-Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.8.13](https://github.com/chriskim121225-ui/Cat-s-Patches/releases/tag/v1.8.13)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**9 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Malwarebytes**](PATCHES.md#malwarebytes-orgmalwarebytesantimalware) | 1 | — | [`org.malwarebytes.antimalware`](https://play.google.com/store/apps/details?id=org.malwarebytes.antimalware) |
| 2 | [**Proton VPN**](PATCHES.md#proton-vpn-chprotonvpnandroid) | 4 | `5.21.57.0`, `5.22.3.0` | [`ch.protonvpn.android`](https://play.google.com/store/apps/details?id=ch.protonvpn.android) |
| 3 | [**Proton VPN (F-Droid)**](PATCHES.md#proton-vpn-f-droid-chprotonvpnandroidreproducible) | 4 | `5.21.57.0` | [`ch.protonvpn.android.reproducible`](https://play.google.com/store/apps/details?id=ch.protonvpn.android.reproducible) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UserXYZ Patches are licensed under the [GNU General Public License v3.0](LICENSE)
