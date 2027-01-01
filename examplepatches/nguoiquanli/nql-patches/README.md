<p align="center">
  <img src="patches-bundle.png" width="128" height="128" alt="NQL Patches">
</p>

<h1 align="center">NQL Patches</h1>

<p align="center">Custom patches for <a href="https://morphe.software/">Morphe</a>.</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=nguoiquanli/nql-patches">
    <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
  </a>
</p>

## Patches

<!-- PATCHES_START -->
| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src=".github/assets/apps/com.visualworld.cloudsmart.png" width="24" height="24" align="absmiddle" alt=""> [**Botslab**](PATCHES.md#botslab-comvisualworldcloudsmart) | 36 | `Any · checked at patch time` | [`com.visualworld.cloudsmart`](https://play.google.com/store/apps/details?id=com.visualworld.cloudsmart) |
| 2 | <img src=".github/assets/apps/com.facebook.katana.png" width="24" height="24" align="absmiddle" alt=""> [**Facebook**](PATCHES.md#facebook-comfacebookkatana) | 1 | `Any · checked at patch time` | [`com.facebook.katana`](https://play.google.com/store/apps/details?id=com.facebook.katana) |
| 3 | <img src=".github/assets/apps/com.soundcloud.android.png" width="24" height="24" align="absmiddle" alt=""> [**SoundCloud**](PATCHES.md#soundcloud-comsoundcloudandroid) | 28 | `Any · checked at patch time` | [`com.soundcloud.android`](https://play.google.com/store/apps/details?id=com.soundcloud.android) |
| 4 | <img src=".github/assets/apps/com.tuya.smart.png" width="24" height="24" align="absmiddle" alt=""> [**Tuya Smart**](PATCHES.md#tuya-smart-comtuyasmart) | 21 | `Any · checked at patch time` | [`com.tuya.smart`](https://play.google.com/store/apps/details?id=com.tuya.smart) |
| 5 | <img src=".github/assets/universal-icon.svg" width="24" height="24" align="absmiddle" alt=""> [**Universal**](PATCHES.md#universal) | 12 | — | — |
<!-- PATCHES_END -->

**Botslab** · The Flutter UI patches support the ARM64 builds of 2.32.0 and 3.0.0. Use the full XAPK or an APK merged with its ARM64 split. Repatch the original app to remove the previous overlay.

## Releases

Run **Actions → Release** on `main` with a new version such as `1.1.0`.
The workflow signs and verifies the bundle, publishes it directly to GitHub
Releases, checks the downloaded file and updates the [Manager feed](patches-bundle.json).
Use **Build** for checks without publishing.

| Secret | Value |
| --- | --- |
| KEYSTORE_B64 | Base64-encoded PKCS12 keystore (`.p12`) |
| KEYSTORE_PASSWORD | Shared keystore and key password |
| KEYSTORE_ALIAS | Ed25519 private key alias |

## Credits

- **SoundCloud** · [2kshoka](https://github.com/2kshoka/morphe-patches) and [longthree1](https://github.com/longthree1/morphe-patches)
- **Tuya Smart** · [amfakh](https://github.com/amfakh/fakh-patches) and [LocalTuya ESP32-S3](https://github.com/nguoiquanli/localtuya-esp32s3/tree/main/tuya-patch)
- **Universal** · [Morphe](https://github.com/MorpheApp), [BlazeFTL](https://codeberg.org/BlazeFTL/FTL-Patches) and CawcaFr
