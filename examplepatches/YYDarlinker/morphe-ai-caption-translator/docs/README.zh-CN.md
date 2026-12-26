# Anchored AI Captions

使用你自己的 **OpenAI 兼容 API** 实时翻译 YouTube 已有字幕。Anchored AI Captions 是独立维护、兼容 Morphe 的开源补丁包，为普通视频、全屏播放和 Shorts 提供可自定义的字幕。

**从 v2.0.3 或更早版本升级后，AI 翻译默认关闭。** 原有 API 配置与密钥保留。请手动重新开启 AI 翻译，确认使用你配置的 API。

[English](../README.md) · [添加到 Morphe](https://morphe.software/add-source?github=YYDarlinker/morphe-ai-caption-translator) · [下载补丁](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases) · [反馈问题](https://github.com/YYDarlinker/morphe-ai-caption-translator/issues)

## 功能

- 直接选择原字幕不会调用 AI。使用 YouTube「自动翻译」时，优先复用目标语言的人工字幕轨，正常加载时不调用 API，保留原有换行。若因网络问题、签名过期或解析失败无法加载，会自动回退到你配置的 API 翻译，可能产生费用。
- 开启双语后，副行优先使用原文或已有字幕轨。主行直接显示原轨或人工翻译轨时也支持双语。在线补全失败时，副行静默留空，主行继续显示。
- 长按字幕框即可拖动。普通视频的字幕会避开底部进度条和播放控件，控件隐藏后回到保存的位置。
- 字幕会随可用画面区域调整，打开 Shorts 评论区时也一样。
- 设置采用 Morphe 风格的圆角弹窗，支持 14 种语言。可在列表中直接切换、重命名或删除 API 方案，并为每套方案单独设置地址、密钥和模型。

视频需要有可用字幕，你也需要一个兼容 OpenAI 聊天补全接口的 API 服务。本补丁翻译已有字幕，不做音频转写。

## 支持版本

请使用 **Morphe Patches 2.7.0 或 2.8.0**，搭配 **Manager 2.11.0+** 或 **Desktop 2.7.0+**、**Morphe Patcher 2.9.0** 和 **Android 10（API 29+）**。YouTube 稳定目标为 **21.35.448**，实验目标为 **21.47.485**（仅限 Morphe Patches 2.7.0）、**21.49.128** 和 **21.50.524**。详见[兼容说明](COMPATIBILITY.md)。

## 安装

1. 安装 [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/tag/v2.11.0) 或 [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.7.0)。使用 Manager 时，在设置中启用「专家模式」。
2. 在 Manager 中使用上方的「添加到 Morphe」，或在「补丁源 → 添加 → 远程」粘贴 `https://github.com/YYDarlinker/morphe-ai-caption-translator`。使用 Desktop 时，从上方的「下载补丁」获取本项目的 `.mpp`，与官方补丁包一起加载。
3. 选择匹配的原版 YouTube APK，保留官方 **Captions** 补丁，并在本补丁源中选中 **AI caption translator**。避免叠加功能重叠的字幕补丁。
4. 按 Morphe 指引打补丁、签名和安装。如果选用的官方补丁需要 GmsCore，按指引完成配置。

## 配置与使用

1. 打开「YouTube → 设置 → Morphe → 播放 → 字幕 → AI 字幕翻译」（**Playback → Captions → AI caption translation**）。
2. 填写 API 地址、密钥和模型，点击「测试 API」。使用多个服务商时，可以分别保存为命名方案。
3. 开启 AI 字幕，在视频字幕菜单中选择「自动翻译 → 目标语言」。
4. 样式控件随当前设置动态切换。使用官方样式时在 Morphe 字幕设置中调整，使用系统样式时在 Android 字幕偏好中调整，使用 AI 自有样式时在插件预览中调整字号和背景。长按视频中的字幕框即可移动。

关闭 AI 字幕即可恢复 YouTube 原生字幕。

## 费用、隐私与限制

- 字幕和有限上下文会发给你配置的 API 服务商。翻译、预取及目标轨加载失败后的自动回退均可能产生费用。
- **双语字幕**的副行不调用付费 AI。开启双语并明确选择非“关闭”的副语言后，若缺少对应字幕轨，插件可通过免费翻译接口在线补全。即使直接显示原轨或人工轨，也会将当前主轨的文本片段发送至 Google，必要时再发送至 Microsoft。主行为 AI 译文时，发送的是源轨片段，使用本地模型时也一样。客户端不发送 Cookie、AI API 密钥或账号信息。关闭双语或将副语言设为“关闭”即可停用在线补全。
- 远程服务请用 HTTPS，非本地明文 HTTP 可能暴露密钥和字幕。密钥仅填写在密钥栏，切勿写入 URL 查询参数。
- API 密钥在设备上通过 Android Keystore 加密。分享诊断前请检查内容。即使凭据已脱敏，诊断仍可能包含视频标识、字幕、服务商响应和端点信息。
- 翻译质量和延迟取决于源字幕、网络和服务商。

## 排查与更新

- 「测试 API」失败时，检查地址、密钥和模型后重试。
- 找不到目标语言时，查看 YouTube 原生「自动翻译」列表。该列表由官方 **Captions** 补丁管理。
- 字幕没有显示或等待过长时，检查视频是否有可用字幕，以及 API 和网络是否正常。可以在 AI 字幕设置中导出诊断，脱敏后随问题一起提交。
- 更新补丁时，在 Manager 中刷新远程补丁源，或为 Desktop 下载新的 `.mpp`，然后重新给 YouTube 打补丁。使用原签名密钥覆盖安装可保留应用数据。

## 开发与许可

参阅[开发指南](DEVELOPMENT.md)和[发布流程](RELEASING.md)。

Anchored AI Captions 由 YYDarlinker 独立维护，采用 GPLv3 许可。
