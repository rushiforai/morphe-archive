[English](README.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh-Hans.md) | [繁體中文](README.zh-Hant.md) | [Español](README.es.md) | [Русский](README.ru.md)

<p>
<picture>
  <source srcset="assets/hero@2x.webp" type="image/webp">
  <img src="assets/hero.png" width="100%" alt="Stremio Morphe Patches. A TV player plays an episode, a Skip Intro button slides in, and the playhead jumps over the intro.">
</picture>
</p>

在 Stremio 和 Vimu 中跳过片头、前情提要和片尾，也包括没有任何数据库标注过时间轴的分集。这些补丁带来设备端跳过检测、自动选择片源、按剧集记忆音频与字幕、SDH 字幕过滤（SDH：为听障人士提供的字幕），以及外部播放器接力。面向 Android TV 打造，自 1.7 起支持手机。用 Morphe 补丁工具把它们应用到你自己 APK 上。

> **关于本分支。** 本分支基于 [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches)，新增了对 Stremio 手机版 2.7.1 的支持，以及三项播放器功能：
> * [从设备加载字幕](#load-subtitles-from-device)：在播放器的 Subtitles 面板中从手机存储里选择 `.srt`、`.smi`、`.ass`、`.ssa` 或 `.vtt` 文件。
> * [字幕字体文件夹](#subtitle-font-folder)：让 ASS/SSA 字幕使用手机上某个文件夹中的字体。
> * [配合 ASS 字幕的 ExoPlayer 音频](#exoplayer-audio-with-ass-subtitles)：开启实验性的 “SSA / ASS Subtitles” 时，DTS 和 TrueHD 音频不再静音。
>
> 其余功能均原样来自上游。

<a id="at-a-glance"></a>

## 一览

| 功能 | 效果 | 开启位置 |
|---|---|---|
| [指纹前瞻（Fingerprint Lookahead）](#fingerprint-lookahead) | 为没有任何在线来源覆盖的分集计算跳过时间：在你观看上一集时，根据本季音频推算得出。 | Mod settings 中的 `Fingerprint Lookahead`（默认关闭） |
| [感知章节的跳过来源](#chapter-aware-skip-sources) | 片头、前情提要和片尾优先依据文件自带的章节跳过，其次才是本项目的时间点和四个在线来源。 | `Intro Skip` 补丁 |
| [借用章节](#borrowed-chapters-with-audio-proof-alignment) | 为本身没有章节标记的片源，从另一版片源复制片头和片尾标记，前提是音频比对证明两份文件匹配。 | Mod settings 中的 `Borrow chapters from other releases`（默认关闭） |
| [动画主题曲匹配](#anime-theme-song-matching) | 通过剧集官方主题曲找出动画的片头和片尾，只需单集即可。 | 随 `Fingerprint Lookahead` 一同运行 |
| [过早片尾保护](#early-outro-guard) | 提前出现的片尾永远不会被当作 “Skip intro” 提供。 | 始终开启 |
| [自动选择最佳片源](#auto-pick-best-stream) | 按下播放即自动开始最佳片源，不再显示选择列表。 | `Auto-pick best stream` 补丁（默认开启） |
| [按剧集记忆音轨](#per-show-track-memory) | 音频和字幕语言只需选择一次，此后该剧每一集都以它们开始。 | `Remember tracks per show` 补丁 |
| [外部播放器接力](#external-player-hand-off) | 外部播放器会收到分集、播放位置和字幕；进度会回传，下一集也从那里继续。 | `External player progress` 和 `Binge with external players` 补丁 |
| [从设备加载字幕](#load-subtitles-from-device) | 在播放器的 Subtitles 面板中加载手机存储里的字幕文件，支持常见编码。 | `Load subtitles from device` 补丁（默认开启） |
| [字幕字体文件夹](#subtitle-font-folder) | ASS/SSA 字幕使用你所选文件夹中的字体进行渲染。 | `Subtitle font folder` 补丁（默认开启） |
| [配合 ASS 字幕的 ExoPlayer 音频](#exoplayer-audio-with-ass-subtitles) | 开启 “SSA / ASS Subtitles” 时，DTS 和 TrueHD 仍可在 ExoPlayer 中播放。 | `Fix ExoPlayer audio with ASS subtitles` 补丁（默认开启） |
| [剧透防护](#spoiler-shield) | 浏览剧集时不会提前看到接下来的剧情。 | `Hide spoilers` 补丁 |

<a id="install"></a>

## 安装

1. 在 Morphe Manager 中添加此补丁源：https://morphe.software/add-source?github=KW1J/stremio-morphe-patches
2. 选择 Stremio 或 Vimu，并勾选需要的补丁，例如 “Intro Skip”。
3. 应用补丁并安装 APK。

**保留原来的 Stremio 应用。** 默认情况下，打过补丁的 APK 会替换现有的 Stremio 安装。启用 `Side-by-side install` 补丁（默认关闭）后，构建会以 “Stremio Morphe”（`com.stremio.one.morphe`）的名称安装，与原应用并存。

**请对干净的 Vimu 12.00 APK 打补丁。** 不要使用第三方预先修改过的 APK，它们带有额外的篡改校验，而本补丁不会移除这些校验。原版 Vimu 在签名证书发生变化时也会自动关闭。请保持 `Re-sign check (Vimu)` 补丁启用，重新签名的构建才能运行。

**打开 Mod settings。** 所有补丁选项都在 Mod settings 界面中：
* **Android TV：** 在 Stremio Settings 最上面一行选择 Mod settings，或按遥控器上的 `MENU` 键。
* **手机：** 长按主屏幕上的 Stremio 图标。

<a id="supported-versions"></a>

## 支持的版本

本分支推荐使用 Stremio 手机版 2.7.1。在 2.7.1 上，默认选择会应用 15 个 Stremio 补丁；`Side-by-side install` 和 `Hide spoilers` 默认关闭。2.7.1 以下的版本继承自上游，仍可作为实验性目标打补丁，但本分支新增的补丁只在 2.7.1 上构建和测试过。

| 应用 | 版本 | 说明 |
|---|---|---|
| Stremio TV（`com.stremio.one`，Android TV） | 1.6.12 | 支持最完善的构建。支持全部功能、精确定位跳转，以及进度条上的跳过标记。 |
| Stremio TV | 1.10.4 | `arm64` 和 `armeabi-v7a` 构建。 |
| Stremio TV | 1.12.0 | `arm64` 和 `armeabi-v7a`（bundle）。 |
| Stremio 手机版（`com.stremio.one`，触屏界面） | 2.4.0、2.5.0 | 触屏跳过按钮。从启动器快捷方式打开 Mod settings。 |
| Stremio 手机版 | **2.7.1** | 本分支推荐的目标（`arm64-v8a`，version code 23845729）。新增 Load subtitles from device、Subtitle font folder 以及 ExoPlayer ASS 音频修复。 |
| Vimu Media Player（`net.gtvbox.videoplayer`） | 12.00 | 七个专门的 Vimu 补丁。 |

除 1.6.12 之外，所有 Stremio 版本上的跳过都会对齐到关键帧（落点提前 1–2 秒），进度条也不显示跳过标记。完整的版本说明见[功能指南](docs/FEATURES.md)。

<a id="features"></a>

## 功能

<a id="fingerprint-lookahead"></a>

### 指纹前瞻（Fingerprint Lookahead）

<p>
<picture>
  <source srcset="assets/fingerprint-lookahead@2x.webp" type="image/webp">
  <img src="assets/fingerprint-lookahead.png" width="100%" alt="While episode 4 plays, the audio of episode 5 is fingerprinted. The audio waveforms of episodes 2 and 3 slide into line with it, and the stretch all three share is marked as the intro.">
</picture>
</p>

为没有任何数据库标注时间轴的分集提供跳过按钮：新上线的剧、冷门剧，以及在线来源从未收录的文件。在你观看时，下一集会在后台被分析，因此它一开始播放，片头和片尾时间就已就绪。

Fingerprint Lookahead 是我们在 Android TV 上为 Stremio 找到的唯一一种设备端跳过检测方案。 <img src="assets/logos/nuvio.png" height="18" alt="Nuvio"> Nuvio 读取视频文件内嵌的章节和三个在线数据库，自身不做任何检测。Jellyfin Intro Skipper 则是在媒体服务器上做检测，而不是在播放器里。

一个独立的隔离后台进程会为下一集的开头和结尾提取音频指纹，与剧集的其他分集比对，当至少有 2 个其他分集一致时报告片头或片尾。检测得出的时间优先级低于其他所有来源，并遵循你的 Auto 或 Manual 设置。

**与 <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Jellyfin Intro Skipper 对比。** 已发布的 v1.8.0 检测器与默认设置下的 Intro Skipper v12.0.6.0 运行在同样的 150 集上（片头与片尾），并以同一份人工核验的时间点作为基准。错误跳过指切掉了超过 1 秒的正片。

**误跳过的正片秒数（越低越好）**

| 剧集 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 西部剧，72 集 | **45.6** | 2,052.2 |
| 未用于调参的西部剧，18 集 | **0.0** | 21.4 |
| 韩剧测试集 1，36 集 | **124.8** | 1,567.0 |
| 韩剧测试集 2，18 集 | **104.6** | 1,269.3 |
| 韩剧测试集 3，6 集 | **42.8** | 70.0 |

**错误跳过次数（越低越好）**

| 剧集 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 西部剧，72 集 | **6** | 46 |
| 未用于调参的西部剧，18 集 | **0** | 8 |
| 韩剧测试集 1，36 集 | **18** | 42 |
| 韩剧测试集 2，18 集 | **8** | 29 |
| 韩剧测试集 3，6 集 | 5 | 5 |

**发现的片头与片尾数（越高越好）**

| 剧集 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 西部剧，72 集 | 50 | **55** |
| 未用于调参的西部剧，18 集 | **17** | 16 |
| 韩剧测试集 1，36 集 | **16** | 8 |
| 韩剧测试集 2，18 集 | **4** | 0 |
| 韩剧测试集 3，6 集 | 0 | **6** |

Intro Skipper 在其中两组测试中找到了更多片头和片尾，代价是上面列出的错误跳过。在西部剧上它找到 55 个，Fingerprint Lookahead 找到 50 个；在第三组韩剧上它找到 6 个，Fingerprint Lookahead 找到 0 个。

**与 <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 对比，仅片头。** 该测试运行在 v1.8.1 检测器上，就在它最后一次小更新之前。两个工具使用相同的音频和相同的人工核验时间点，覆盖 32 部剧的 183 个片头，每季 6 集，每一集都与其他 5 集比对。

| 指标 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 |
|---|---:|---:|
| 误跳过的正片秒数 | **0** | 331 |
| 错误跳过次数 | **0** | 37 |
| 发现的片头数 | **125** | 113 |
| 在本没有片头的分集上发生的跳过 | **0** | 7 |
| 未标记的片头数 | 58 | **33** |

当每集只与其他 3 集比对时（多次运行取平均），Fingerprint Lookahead 找到 112.2 个片头，错误跳过 3.8 次，误跳过正片 64.5 秒；Skiptro 找到 111.8 个片头，错误跳过 30.0 次，误跳过 271.8 秒。Plex 未测试。

| 硬件实测（真实片源） | 每集耗时 | Debrid 读取流量 | 结果 |
|---|---:|---:|---|
| 1080p，用于比对的分集已缓存在本地 | 约 6 分钟 | 约 0.4 GB | 自动跳过片头 |
| 1080p，需要先获取一集用于比对 | 约 19 分钟 | 约 0.9 GB | 找到片头和片尾，帧级精确 |
| 4K remux，本地无任何缓存 | 约 40 分钟 | 约 5 GB | 分析完成，该剧未找到匹配 |

结果仅适用于所分析的那一个文件，每集每天只尝试一次。如果分析完成时你正处在检测出的片头或片尾区间内，播放器会显示跳过按钮，但绝不会自动跳转。

<a id="chapter-aware-skip-sources"></a>

### 感知章节的跳过来源

<p>
<picture>
  <source srcset="assets/skip-sources@2x.webp" type="image/webp">
  <img src="assets/skip-sources.png" width="100%" alt="A TV player with chapter marks on its progress bar. The Skip Intro button slides in and the playhead jumps to the end of the Opening chapter. A list shows the seven skip sources in order, with file chapters used.">
</picture>
</p>

片头、前情提要和片尾按固定的优先级顺序从七个来源获取，自动跳过，或在 Manual 模式下按键跳过。无需任何 API 密钥。社区时间点在不同片源之间会有偏差，因此每个在线时间点都会先与你的文件校验。电影和片尾彩蛋场景永远不会跳过。片尾会跳到片尾的结束处，而不是文件的结尾。

| 顺序 | 来源 | 说明 |
|---:|---|---|
| 1 | 视频内嵌章节 | 通过 `http(s)` 传输的 Matroska 和 WebM 文件。在线时间点会对齐到章节的开始和结束时间。 |
| 2 | [IntroKiller Engine](https://github.com/tikkamasalla/introkiller-engine) | 本项目发布的时间点 |
| 3 | AniSkip | 动画，先匹配到确切的季数和播出档期 |
| 4 | TheIntroDB | |
| 5 | IntroDB.app | 补齐缺少的那一项：片头、前情提要或片尾 |
| 6 | SkipDB | 最终的在线备用来源 |
| 7 | Fingerprint Lookahead | 优先级最低，仅在开启时使用 |

只有当你的文件时长与来源标注的时长相差不超过 2 秒时，在线时间点才会生效。播放过程绝不会等待缓慢或离线的服务器。失败的来源会在 5、20 和 60 秒后重试。

<a id="borrowed-chapters-with-audio-proof-alignment"></a>

### 借用章节（带音频验证的对齐）

<p>
<picture>
  <source srcset="assets/borrowed-chapters@2x.webp" type="image/webp">
  <img src="assets/borrowed-chapters.png" width="100%" alt="Two releases of the same episode. Release A has intro and credits chapters, release B has none. Their audio slides into alignment, the shift is checked, and the chapter marks move down onto release B.">
</picture>
</p>

没有章节的片源，可以借用同一集另一版片源的片头和片尾标记。同一集的不同片源剪辑方式不同，因此只有在音频证明两份文件的偏移量之后，复制来的时间点才安全。系统会先对齐两份文件并校验匹配程度，然后才复制任何标记。如果无法对齐，则不会复制任何东西。`Borrow chapters from other releases` 默认关闭，并且独立于 `Fingerprint Lookahead` 工作。

| 离线测试，40 组文件对 | 结果 |
|---|---:|
| 复制后落在 1 秒以内的片头和片尾 | 45 个中的 44 个 |
| 误差中位数（秒） | 0.001 |
| 误切正片 | 0 |
| 被拒绝的故意不匹配文件对 | 62 / 62 |

<a id="anime-theme-song-matching"></a>

### 动画主题曲匹配

<p>
<picture>
  <source srcset="assets/theme-matching@2x.webp" type="image/webp">
  <img src="assets/theme-matching.png" width="100%" alt="An official opening song slides across one episode's spectrogram. The match score peaks where it locks, and that stretch is marked as the opening.">
</picture>
</p>

为没有任何来源标注时间轴的动画分集找出片头和片尾，依据是该剧自己的主题曲。它只需要单独一集，因此适用于无法做分集比对的场合。它把 AnimeThemes.moe 的官方片头曲和片尾曲与分集音频匹配，随 `Fingerprint Lookahead` 一同运行，需要 Kitsu id，只补全缺失的片头或片尾，并且绝不会覆盖其他来源。

| 独立 PC 测试，123 集 | 结果 |
|---|---:|
| 发现的片头 | 114 个中的 82 个 |
| 发现的片尾 | 105 个中的 80 个 |
| 实际错误跳过 | 0 |
| Blood+ 的片头 | 先 5 个中 0 个，之后 5 个中 5 个 |
| 与应用内匹配器一致的集数 | 已比对的 99 集中 99 集一致 |

<a id="early-outro-guard"></a>

### 过早片尾保护

<p>
<picture>
  <source srcset="assets/early-outro-guard@2x.webp" type="image/webp">
  <img src="assets/early-outro-guard.png" width="100%" alt="An online credits entry at 0:38 with no intro arrives while an episode starts. The early-outro guard blocks it, and no Skip Intro button is offered.">
</picture>
</p>

“Skip intro” 绝不会出现在片尾上。对于没有片头的分集，靠近开头的在线片尾条目会被当作片头提供。该保护会丢弃这类条目，同时保留被 TheIntroDB 错标为片尾的片头。Stremio 播放器和 Vimu 中都有自检覆盖这一逻辑。

<a id="auto-pick-best-stream"></a>

### 自动选择最佳片源

<p>
<picture>
  <source srcset="assets/auto-pick@2x.webp" type="image/webp">
  <img src="assets/auto-pick.png" width="100%" alt="A stream list for an episode. The CAM and telesync rows are struck out, the rest re-rank, and the list collapses to the cached 2160p single-episode stream, which starts.">
</picture>
</p>

按下播放，最佳片源就会直接开始。插件返回的结果里混杂着 CAM 版本、错误的分集和警告卡片，因此过滤器会先剔除 CAM、telesync 和 screener 版本，季号或集号错误的条目，插件警告卡片以及外部网页链接，再对剩余结果排序。如果所有片源都失败，列表会留在屏幕上。

| 优先级 | 规则 |
|---:|---|
| 1 | 单集文件优先于整季包 |
| 2 | 已缓存优先于未缓存 |
| 3 | 分辨率（需要明确的 4K 标记，例如 `2160p` 或 `4K`；单独的 `UHD` 标签不算） |
| 4 | HDR 或 Dolby Vision，然后是文件大小、编码格式和做种数 |

下一集预取（`Prepare next episode`）会在后台解析下一集的最佳片源，因此按“下一集”、看完本集或使用 Binge 时都能立即开始。

<a id="per-show-track-memory"></a>

### 按剧集记忆音轨

<p>
<picture>
  <source srcset="assets/track-memory@2x.webp" type="image/webp">
  <img src="assets/track-memory.png" width="100%" alt="A player with an audio and subtitle panel. Japanese audio and English subtitles are picked once, and the show's next episodes switch from default tracks to those choices.">
</picture>
</p>

只需选择一次日语配音和英语字幕，该剧之后每一集都会以它们开始，Stremio 播放器和 Vimu 皆是如此。SDH 字幕过滤器（`Avoid SDH subtitles`）会优先选择标准对白字幕轨，而不是听障字幕。

<a id="external-player-hand-off"></a>

### 外部播放器接力

<p>
<picture>
  <source srcset="assets/external-player@2x.webp" type="image/webp">
  <img src="assets/external-player.png" width="100%" alt="Stremio hands the episode, start position and subtitles to an external player window. Positions flow back every 10 seconds, and when the episode finishes the next one starts in the same player.">
</picture>
</p>

在你自己的播放器中观看，同时保留 Stremio 的观看进度和连续播放。剧名、分集、起始位置和字幕都会传给播放器，进度会被记录，下一集会在同一个播放器里开始。Vimu 每 10 秒写入一次位置，因此即使崩溃进度也不会丢。按返回键、主页键或提前停止播放，都不会启动下一集。已测试 Vimu、mpv 和 Just Player。

<a id="load-subtitles-from-device"></a>

### 从设备加载字幕

播放器 Subtitles 面板的语言列表中会出现 `📂 Load from device` 条目（韩语手机上显示为 `📂 기기에서 불러오기`）。点击它，在系统文件选择器中选择文件，该字幕就会添加到当前视频并被选中。Stremio 的三个播放器 ExoPlayer、mpv 和 VLC 全部支持。

| 输入 | 处理方式 |
|---|---|
| `.srt`、`.vtt` | 直接使用 |
| `.ass`、`.ssa` | 直接使用，样式由播放器渲染 |
| `.smi`（SAMI） | 转换为 SRT。包含多个语言 class 的文件（例如 `KRCC` 和 `ENCC`）会按语言拆成多条字幕轨。保留换行、斜体、粗体、下划线和字体颜色 |
| 文本编码 | 自动检测：UTF-8（含或不含 BOM）、UTF-16（含或不含 BOM）、CP949 / EUC-KR，最后是 Windows-1252 |

加载的文件会显示在同一个 `Load from device` 分组下，并带有各自的文件名，同时被复制到应用缓存，因此之后可以移动原始文件。文件大小上限为 16 MB。格式先按文件名检查，文件名没有已知扩展名时再按内容检查。

<a id="subtitle-font-folder"></a>

### 字幕字体文件夹

ASS/SSA 字幕会指定所需的字体（例如 `맑은 고딕` 或 `Meiryo`）。Android 并不自带这些字体，于是播放器会回退到默认字体，带样式的字幕也就失去了原貌。此补丁让你选择一个存放 `.ttf`、`.otf` 或 `.ttc` 文件的文件夹（例如 `/sdcard/Fonts`），三个播放器都会优先在其中查找。

* **设置位置：** 播放器 Subtitles 面板中的 `🔤 字幕字体文件夹` 条目、Stremio Settings > Subtitles，或 Mod settings。该界面会显示找到了多少个字体文件（包含子文件夹）。更改从下一次播放开始生效。
* **权限：** 需要为 Stremio 开启 Android 的“所有文件访问权限”（All files access），这样播放器可以直接读取该文件夹，无需复制。
* **播放器：** mpv（推荐）、VLC，以及开启 “SSA / ASS Subtitles” 的 ExoPlayer。
* **关闭方式：** 在同一界面点击 `Reset` 即可恢复系统自带字体。

**从设备加载的 ASS 字幕请使用 mpv。** 在 ExoPlayer 中，Stremio 会在 `.ass` 文件刚被添加时就整个预渲染一遍。长文件需要一段时间才能显示，如果在这期间切换字幕轨，开头几行可能显示为空白，而且渲染出的文字比 mpv 中略宽。mpv 和 VLC 实时渲染 ASS，不受影响。

<a id="exoplayer-audio-with-ass-subtitles"></a>

### 配合 ASS 字幕的 ExoPlayer 音频

开启 Stremio 的实验性选项 “SSA / ASS Subtitles”（在 Settings > Player 中，仅当选中 Exo Player 时显示）后，Stremio 构建的 ExoPlayer 不带 FFmpeg 解码器。在没有硬件 DTS 或 TrueHD 解码能力的手机上，这些音轨没有声音，音轨按钮也会消失。该补丁会把关闭该选项时 Stremio 所使用的、启用 FFmpeg 的解码器工厂交给 ASS 字幕路径，这样当手机硬件无法解码时，音频就由软件解码。

<a id="spoiler-shield"></a>

### 剧透防护

<p>
<picture>
  <source srcset="assets/spoiler-shield@2x.webp" type="image/webp">
  <img src="assets/spoiler-shield.png" width="100%" alt="An episode list. Watched episodes show their picture and title. Unwatched ones are blurred and titled Episode 3 and Episode 4. Once episode 3 is watched, its blur lifts and its title appears.">
</picture>
</p>

`Hide spoilers` 会隐藏未观看分集的缩略图和简介，并把它们的标题替换为 `Episode N`。每一集都要在你看过之后才会揭晓。

<a id="also-included"></a>

### 其他功能

| 功能 | 作用 |
|---|---|
| 更流畅的播放 | 在 Stremio 自带播放器中匹配帧率：`Seamless only`、`Always` 或 `Off`。 |
| 更大的播放缓冲 | 预缓冲 50–120 秒（最多 256 MB），默认开启，用于减少高码率片源的卡顿。 |
| Mod settings | 一个界面集中所有补丁选项。 |
| Side-by-side install | 把打过补丁的应用作为 Stremio Morphe 安装，与原应用并存。默认关闭。 |

<a id="known-limits"></a>

## 已知限制

* **内嵌章节：** 从通过 `http(s)` 传输的 Matroska 和 WebM 文件中读取。
* **未标记的场景：** 在线片尾时间点可能跳过未被标记的片中和片尾彩蛋场景。
* **从设备加载字幕：** 加载的文件在视频关闭前一直有效。不支持位图字幕（`.sub`/`.idx`、`.sup`）。在 ExoPlayer 中，添加文件会短暂地重新缓冲视频，并且 `.ass`/`.ssa` 文件的可靠程度不如在 mpv 中（见[字幕字体文件夹](#subtitle-font-folder)）。
* **必需设置：** 在新于 1.6.12 的构建上，`Remember tracks` 需要开启 Stremio 内置的 “auto select” 选项。`Auto-pick` 需要关闭 `Always show stream list`。

<a id="network-connections"></a>

## 网络连接

除了 Stremio 的常规流量、你的插件和你的 debrid 服务之外，这些补丁只连接以下主机：

* **跳过时间点：** `api.aniskip.com`、`api.theintrodb.org`、`api.introdb.app`、`api.skipdb.tv` 和 `raw.githubusercontent.com`（用于本项目发布的时间点文件）。
* **动画主题曲备用源（仅在开启 `Fingerprint Lookahead` 时）：** `kitsu.app`、`graphql.anilist.co`、`graphql.animethemes.moe`，以及 AnimeThemes 的音频主机。
* **剧集匹配：** `graphql.anilist.co`、`kitsu.app` 和 `v3-cinemeta.strem.io`。

请求只发送剧集 id 或标题、季数、集号和文件时长（在来源要求时）。这些补丁绝不会发送账号凭据、片源 URL 或 debrid 密钥。

<a id="help"></a>

## 帮助

如果打补丁失败或某个功能表现异常，请提交 issue（Load subtitles from device 和 ExoPlayer 音频修复请提到[本分支](https://github.com/KW1J/stremio-morphe-patches/issues)，其他问题请提到[上游](https://github.com/tikkamasalla/stremio-morphe-patches/issues)），并附上应用版本、设备型号、Morphe 日志以及相关的 logcat 行。logcat 过滤标签见[功能指南](docs/FEATURES.md)。Load subtitles from device 的日志标签是 `LocalSubs`。

要从源码构建补丁，运行 `./gradlew :patches:build`，然后在 Morphe Desktop 中加载 `patches/build/libs/patches-*.mpp`。

完整的补丁列表由上游自动生成，仅提供英文版，请参见 [English README](README.md#help) 的 Patches 部分。

<a id="credits"></a>

## 致谢

所有上游功能均出自 [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches)。

项目始于 AzukiSensei 的 [aniskip-stremio](https://github.com/AzukiSensei/aniskip-stremio)，GPLv3。经重写后加入基于章节的跳过、IntroDB 支持以及新的跳过逻辑。SDH 标注规则改编自 liongalahad-nuviotv-morphe-patches（GPLv3）。

<a id="license"></a>

## 许可

GPLv3，见 [LICENSE](LICENSE)。
