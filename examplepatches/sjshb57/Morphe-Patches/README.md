# Morphe-Patches

基于 Morphe 的 Android 应用补丁集合，主要用于隐藏广告及推广内容，改善应用使用体验。各项补丁可独立选择。

## 使用方法

点击下方按钮，将本仓库添加至 Morphe Manager。

<a href="https://morphe.software/add-source?github=sjshb57/Morphe-Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="添加至 Morphe" height="48">
</a>

也可以手动添加补丁来源：`https://github.com/sjshb57/Morphe-Patches`。

## 补丁列表

<!-- PATCHES_START -->
> **[v1.17.0](https://github.com/sjshb57/Morphe-Patches/releases/tag/v1.17.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**239 patches** across **12 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Battery Guru**](PATCHES.md#battery-guru-compaget96batteryguru) | 11 | `2.5.1.5` | [`com.paget96.batteryguru`](https://play.google.com/store/apps/details?id=com.paget96.batteryguru) |
| 2 | [**Geometry Dash Lite**](PATCHES.md#geometry-dash-lite-comrobtopxgeometryjumplite) | 9 | `2.2.148` | [`com.robtopx.geometryjumplite`](https://play.google.com/store/apps/details?id=com.robtopx.geometryjumplite) |
| 3 | [**Geometry Dash Meltdown**](PATCHES.md#geometry-dash-meltdown-comrobtopxgeometrydashmeltdown) | 9 | `2.2.148` | [`com.robtopx.geometrydashmeltdown`](https://play.google.com/store/apps/details?id=com.robtopx.geometrydashmeltdown) |
| 4 | [**Geometry Dash SubZero**](PATCHES.md#geometry-dash-subzero-comrobtopxgeometrydashsubzero) | 9 | `2.2.148` | [`com.robtopx.geometrydashsubzero`](https://play.google.com/store/apps/details?id=com.robtopx.geometrydashsubzero) |
| 5 | [**Geometry Dash World**](PATCHES.md#geometry-dash-world-comrobtopxgeometrydashworld) | 9 | `2.2.148` | [`com.robtopx.geometrydashworld`](https://play.google.com/store/apps/details?id=com.robtopx.geometrydashworld) |
| 6 | [**Neat Reader**](PATCHES.md#neat-reader-comgzhineatreaderr2main) | 10 | `8.3.5` | [`com.gzhi.neatreader.r2.main`](https://play.google.com/store/apps/details?id=com.gzhi.neatreader.r2.main) |
| 7 | [**Pixel Studio**](PATCHES.md#pixel-studio-compixelstudio) | 10 | `5.57` | [`com.PixelStudio`](https://play.google.com/store/apps/details?id=com.PixelStudio) |
| 8 | [**vomic漫**](PATCHES.md#vomic漫-vomicv1) | 12 | `1.3.0` | [`vomic.v1`](https://play.google.com/store/apps/details?id=vomic.v1) |
| 9 | [**小米音乐**](PATCHES.md#小米音乐-commiuiplayer) | 18 | `4.41.1.23-R` | [`com.miui.player`](https://play.google.com/store/apps/details?id=com.miui.player) |
| 10 | [**微博国际版**](PATCHES.md#微博国际版-comweicointernational) | 25 | `7.0.0` | [`com.weico.international`](https://play.google.com/store/apps/details?id=com.weico.international) |
| 11 | [**百度地图**](PATCHES.md#百度地图-combaidubaidumap) | 61 | `22.4.0` | [`com.baidu.BaiduMap`](https://play.google.com/store/apps/details?id=com.baidu.BaiduMap) |
| 12 | [**百度贴吧**](PATCHES.md#百度贴吧-combaidutieba) | 56 | `23.0.1.0` | [`com.baidu.tieba`](https://play.google.com/store/apps/details?id=com.baidu.tieba) |
<!-- PATCHES_END -->

## 本地构建

参考 [Morphe 官方开发文档](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-development/README.md) 配置开发环境，然后执行：

```bash
./gradlew buildAndroid
```

生成的 `.mpp` 补丁包位于 `patches/build/libs/` 目录，可通过 Morphe Manager 或 [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) 使用。

## 开发与发布

- `dev`：日常开发及预发布。
- `main`：正式发布。

使用 `feat:`、`fix:`、`perf:`、`bump:` 等规范提交类型。开发完成后，通过普通合并将 `dev` 合并至 `main`，不要压缩提交。版本号、更新日志、补丁列表和发布文件由 semantic-release 自动管理。

## 开源许可

本项目基于 [GNU General Public License v3.0](LICENSE) 开源。第三方项目声明请参阅 [NOTICE](NOTICE)。
