# ツイキャス弾幕 Morphe patches

## ❓ About

ツイキャス（TwitCasting）のライブコメントを、ニコニコ動画のように動画の上へ流す Morphe パッチです。

コメントはアプリ自身が受信しているものをそのまま使うので、追加のログインや通信はなく、合言葉付き・メンバー限定の配信でも表示されます。対象はライブ視聴のみで、録画（アーカイブ）は変わりません。

本家と共存させる場合は、Morphe の汎用「Clone app」パッチでパッケージ名を変え、このリポジトリの「ツイキャス-Next app name」パッチで名前を変えてください。クローン側では通知・課金などパッケージ名や署名に紐付く機能が動かない場合があります。

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/t1224-dev/twitcasting-patches

<a href="https://morphe.software/add-source?github=t1224-dev/twitcasting-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.2](https://github.com/t1224-dev/twitcasting-patches/releases/tag/v1.1.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**ツイキャス**](PATCHES.md#ツイキャス-comsidefeedtcviewer) | 2 | `6.433` | [`com.sidefeed.TCViewer`](https://play.google.com/store/apps/details?id=com.sidefeed.TCViewer) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`

## 📜 License

TwitCasting danmaku patches are licensed under the [GNU General Public License v3.0](LICENSE)
