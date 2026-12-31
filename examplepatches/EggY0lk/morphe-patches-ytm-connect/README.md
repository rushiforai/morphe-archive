# 👋🧩 YouTube Music Connect

[![GitHub release](https://img.shields.io/github/release/EggY0lk/morphe-patches-ytm-connect.svg?style=for-the-badge&color=1a1b26)](https://github.com/EggY0lk/morphe-patches-ytm-connect/releases/)
[![GitHub license](https://img.shields.io/github/license/EggY0lk/morphe-patches-ytm-connect.svg?style=for-the-badge&color=1a1b26)](https://github.com/EggY0lk/morphe-patches-ytm-connect/blob/main/LICENSE)

Patches for YouTube Music to remote-control Pear Desktop over your LAN and hand playback between phone and PC.

## ❓ About

YouTube Music Connect patches the YouTube Music app to control Pear Desktop playback and volume, with no separate app needed. It opens from a draggable button inside YouTube Music.

## How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://morphe.software/add-source?github=EggY0lk/morphe-patches-ytm-connect

<a href="https://morphe.software/add-source?github=EggY0lk/morphe-patches-ytm-connect">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

The patch targets YouTube Music **9.35.54**. Other versions are not supported.

## 🔗 Using with Pear Desktop

1. **Install Pear Desktop** from the [releases page](https://github.com/pear-devs/pear-desktop/releases), Scoop (`scoop install extras/pear-desktop`) or Winget (`winget install pear-devs.pear-desktop`).
2. **Enable the API Server plugin** in Pear Desktop. The default port is `26538`.
3. **Join the same network** with your phone and PC.
4. **Open YouTube Music** and tap the ⇆ button.
5. **Connect** to a discovered player, or enter the PC's IP address and port under **Manual connection**. Allow the phone on the PC if prompted.
6. **Control or transfer** playback. Use **Play on this phone** or **Play on PC** to hand it over.

No overlay permission is needed.

## ⚠️ Limitations

- **No seamless sync.** Playback doesn't move between devices on its own. You have to tap **Play on this phone** or **Play on PC**.
- **Current track only.** The queue isn't transferred.
- **Play on PC may pick a different version**, because it searches by title and artist.
- **LAN only.** Both devices must be on the same network.
- **Auto-discovery needs a Pear Desktop build that includes it.** Official Pear Desktop doesn't yet, so use **Manual connection**.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.20](https://github.com/EggY0lk/morphe-patches-ytm-connect/releases/tag/v1.2.20)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**YouTube Music**](PATCHES.md#youtube-music-comgoogleandroidappsyoutubemusic) | 1 | — | [`com.google.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 🙏 Credits

- [Pear Desktop](https://github.com/pear-devs/pear-desktop) by pear-devs: desktop YouTube Music client exposing the LAN HTTP API used for playback and volume control.
- [Morphe](https://morphe.software) · [Morphe Manager](https://github.com/MorpheApp/morphe-manager) · [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop) by MorpheApp: patching framework and tooling.
- [YouTube Music](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) by Google LLC: the app being patched. Trademarks belong to their respective owners.
- [YouTube Music Connect](https://github.com/EggY0lk/morphe-patches-ytm-connect): these patches.

## 📜 License

YouTube Music Connect patches are licensed under the [GNU General Public License v3.0](LICENSE).

## 🤖 AI Credit

This project was developed with AI assistance.
