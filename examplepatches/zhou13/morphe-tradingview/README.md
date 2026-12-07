# TradingView 本机自选

这个 Morphe 补丁给 Android 版 TradingView 的原生自选页添加了「本机」入口。本机列表可以保存超过 30 个标的，支持从当前自选复制、从搜索结果添加、查看行情，以及打开应用内的图表。列表保存在应用的私有存储中，额外标的不参与 TradingView 账户同步。清除应用数据或卸载应用会删除本机列表。

## 添加到 Morphe Manager

用安装了 Morphe Manager 的手机扫描二维码，或在手机上点下面的链接，按提示添加 **TradingView Local Watchlist** 补丁源。

[![扫码添加补丁源](docs/add-source-qr.png)](https://morphe.software/add-source?github=zhou13/morphe-tradingview&app=com.tradingview.tradingviewapp)

[一键添加补丁源](https://morphe.software/add-source?github=zhou13/morphe-tradingview&app=com.tradingview.tradingviewapp) · [下载发布包](https://github.com/zhou13/morphe-tradingview/releases/tag/v0.1.0)

## 应用补丁

已适配 Google Play 版 `com.tradingview.tradingviewapp`，版本号 `1.20.87.2.1002610`。

1. 如果选择手动导入，在 Morphe Manager 的 **Sources → ＋ → Local** 选择 [tradingview-local-watchlist-0.1.0.mpp](bundles/tradingview-local-watchlist-0.1.0.mpp)。
2. 选择上述版本的 TradingView，勾选 **Local watchlist**，生成补丁 APK。Google Play 原版和 Manager 生成的 APK 使用不同签名，普通 Android 安装无法直接覆盖原版。

## 在手机上使用

- **复制已有自选**。打开想复制的自选列表，等标的显示后，点 **本机 → 添加 → 复制当前列表 → 保存**。之后可以继续向同一份本机列表添加标的。
- **搜索并添加**。打开原生搜索，长按结果右侧的 **＋**。也可以在 **本机 → 添加** 中粘贴 `NASDAQ:AAPL`、`NYSE:IBM` 等代码，以换行、空格或逗号分隔。重复代码只保存一份。
- **看图表和行情**。点本机列表中的标的打开 TradingView 图表。点 **行情** 查看报价，每页最多显示 20 个，可翻页。行情由 TradingView 官方嵌入组件提供，各交易所的数据时效以组件标记为准。
- **移除标的**。在本机列表中长按标的，然后确认移除。

英文界面对应 **Watchlist → Local → Add → Copy current → Save**。

## 构建

使用 JDK 21 和 Android SDK。Morphe 的 Gradle 插件通过 GitHub Packages 分发，支持 Gradle 属性 `gpr.user`、`gpr.key` 或环境变量 `GITHUB_ACTOR`、`GITHUB_TOKEN`。运行 `./gradlew :patches:buildAndroid`，生成的 MPP 位于 `patches/build/libs/`。
