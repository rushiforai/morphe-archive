<div align="center">

[English](README.md) · [فارسی](README.fa.md) · **中文**

![Arcgon 横幅](assets/banner.png)

# 🐉 Arcgon

### Arc 的舒适界面，Gecko 的心脏 ✨

*真正的 Firefox 扩展、标签栏、悬浮弹窗和站点专属设置，都藏在我们喜欢的 Arc Search 界面里。*

![展示](assets/showcase.gif)

</div>

---

## 🌙 Arcgon 是什么？

Arc Search 的界面很漂亮，但引擎有点睡眼惺忪。Arcgon 保留 Arc 舒适的外观，把标签引擎换成 **Gecko/GeckoView**（Firefox 引擎）。🦊💜

这个仓库是 Morphe 补丁集的公开源码之家。你带来自己的 Arc Search，Morphe 在你的设备上本地打补丁。这里不分发 Arc 代码、预构建 APK 或签名密钥。🐉✨

## 🧸 Arcgon 与原版 Arc Search

| | 🌐 原版 Arc Search | 🐉 Arcgon |
|---|---|---|
| **引擎** | Chromium WebView | **Gecko / GeckoView 162** 🦊 |
| **扩展** | ❌ 无 | ✅ 真正的 Firefox 扩展，带安装确认 |
| **标签栏** | ❌ | ✅ 顶部或底部，圆角或平角，可自动隐藏 |
| **弹窗** | 被拦截或新标签 | ✅ 悬浮窗口，可关闭和全屏 |
| **时区** | 仅系统 | ✅ 全局和站点级，可搜索、固定、按 IP 自动 |
| **视频** | 基本全屏 | ✅ 真正的沉浸式全屏 |
| **AI** | Arc 后端（已停 💤） | ✅ 你自己的服务商和密钥 |
| **包名** | `company.thebrowser.arc` | `company.thebrowser.arc.gecko.morphe`，可并存安装 |

## 📸 截图

<div align="center">

<img src="assets/screenshots/splash.png" width="240" alt="Arcgon 启动画面">
<img src="assets/screenshots/gecko-engine.png" width="240" alt="Gecko 引擎">
<img src="assets/screenshots/settings.png" width="240" alt="Arcgon 设置">

</div>

## 📦 兼容性

- Arc Search **1.12.11**，仅 arm64-v8a，Android 10+
- 与 Arc Search 并存安装，不动原应用和数据 🤍

## 🚀 如何用 Morphe 给 Arc Search 打补丁（完整指南）

Arcgon 不是现成的 APK。你用 Morphe 在自己的设备上给自己的 Arc Search 打补丁，从头到尾是这样 🐉

### 0. 你需要什么

- 📱 一台 **arm64-v8a** 安卓手机，Android 10 或更高
- 🌐 **Arc Search 1.12.11**（`company.thebrowser.arc`），仅此版本。Arc Search 已停更并从 Google Play 下架，如果你还没装，可以从 [APKCUBE](https://apkcube.com/arc-search-find-it-faster/company.thebrowser.arc/download) 获取这个版本。下载前确认版本是 **1.12.11**，其他版本无法打补丁。（我们不托管 Arc 的 APK，它是 The Browser Company 的应用。）
- 🛠️ 手机上的 [Morphe Manager](https://morphe.software)，**或者**电脑上的 Morphe Desktop（手机内存小的话更稳妥，在手机上给约 117 MB 的应用打补丁可能会内存不足）
- 💾 几百 MB 空闲空间用于打补丁过程

### 1. 安装 Morphe Manager

下载并安装 [Morphe Manager](https://morphe.software) 📲 如果安卓询问，允许它安装未知应用，最后安装打好补丁的 Arcgon 时需要这个权限。

### 2. 添加 Arcgon 补丁源

一键添加：[**➕ Add Arcgon to Morphe**](https://morphe.software/add-source?github=Daaarlis/Arcgon-Morphe&name=Arcgon)

也可以在 Morphe Manager 里手动添加：**Sources → +**，添加这个仓库（`Daaarlis/Arcgon-Morphe`）。第三种方式：从本仓库的 **Releases** 下载 `.mpp` 包，作为本地源添加。

> ⚠️ 如果之后 Arc Search 没出现在应用列表里，删掉 Arcgon 源，用一键链接重新添加；旧的或导入不完整的源可能悄悄变成零个补丁。

### 3. 准备好 Arc Search 1.12.11

- **已经装了？** 太好了，Morphe 可以直接给已安装的应用打补丁，包括它的分包。只要确认版本是 **1.12.11**（设置 → 应用 → Arc Search）。
- **还没装？** 从 [APKCUBE](https://apkcube.com/arc-search-find-it-faster/company.thebrowser.arc/download) 下载 1.12.11 的 APK 并留好文件，下一步在 Morphe 里选它。不需要先安装原版 Arc。

### 4. 打补丁 ✨

1. 打开 Morphe Manager，从应用列表里选 **Arc Search**（或选你下载的 APK 文件）。
2. 确认显示的版本是 **1.12.11**。
3. 勾选全部**三个** Arcgon 补丁，它们是一套的：
   - **Arcgon Gecko engine**
   - **Arcgon resources**
   - **Arcgon native libraries**
4. 点 **Patch** 然后等待。这需要一点时间，补丁包也比较大（约 99 MB，因为里面装着整个 Gecko 引擎），保持应用打开、屏幕常亮。

**在电脑上：**打开 Morphe Desktop，添加同一个 Arcgon 源（或从 Releases 拿 `.mpp`），选你的 Arc Search 1.12.11 APK，勾选同样的三个补丁，打完补丁后把结果拷到手机上安装。

### 5. 安装 Arcgon

打完补丁后点 **Install**。Arcgon 会以 **Arcgon Morphe**（`company.thebrowser.arc.gecko.morphe`）的名字与原版 Arc Search **并存安装**，不动原应用和它的数据，两个都可以独立卸载。没有签名冲突，也不需要先删任何东西 🤍

### 6. 首次运行 🐉

打开 Arcgon Morphe 享用吧：在 Extensions 里装 uBlock Origin 或 Dark Reader（每次安装都会要求确认），在设置里试试标签栏，长按链接选 *Open in Pop-up*，想要 Summarize / Browse for Me 的话填上你自己的 AI 服务商密钥。

### 🩹 故障排除

- **Morphe 列表里没有 Arc Search** → 删掉 Arcgon 源，用第 2 步的一键链接重新添加。
- **打补丁失败 / 应用不兼容** → 你的 Arc Search 不是 1.12.11 arm64。检查版本和架构，只支持这一个目标。
- **打补丁崩溃或内存不足** → 改用电脑上的 Morphe Desktop，同样的补丁包，同样的结果。
- **安装被拦截** → 在安卓设置里允许 Morphe Manager 安装未知应用，再重新安装。
- **更新补丁包后有点不对劲** → 从干净的原版 Arc Search 1.12.11 重新打补丁，不要给已经打过补丁的 Arcgon 再打一次。

## 💌 许可证

补丁源码：**GPL-3.0**。Arc Search © The Browser Company，本项目与其无关。Gecko/GeckoView © Mozilla，MPL-2.0。

<div align="center">

*🌙 用爱、星星和一条小龙尾巴制作 🐉*

</div>
