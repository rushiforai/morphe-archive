# Netflix Dual Official Subtitles (Morphe Patch)

[![加入 Morphe Manager](.github/assets/add-to-morphe.svg)](https://morphe.software/add-source?github=NeKoOuO/netflix-dual-subs-patches)

手動訂閱來源：<https://github.com/NeKoOuO/netflix-dual-subs-patches>

支援 Netflix Android `9.96.1 build 16 74920` 雙官方原生字幕。在 Morphe Manager 的 **Expert Mode** 可與 [kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) `1.164.0` 零衝突混打。

## 雙字幕設定

在 Netflix Android 全螢幕播放器上同時顯示第二條**官方原生字幕軌**。副字幕由獨立圖層繪製。第二軌載入後，主副字幕各自合併水平文字並按可用寬度縮字。縮至原字級的 62% 仍超寬時自然換行。關閉副字幕即還原原廠主字幕。

> Pure-Java Morphe extension + Kotlin patch bundle for displaying a second official Netflix subtitle track simultaneously via an independent overlay.

在 Netflix「App 設定」點「雙官方字幕 / Dual Official Subtitles」，可切換開關並設定預設第二語言、位置、間距、相對字級、字型、底色不透明度與時間偏移。首次開啟時預設英文。

播放時開啟「音訊與字幕」→「雙字幕」，直接在「雙官方字幕設定」選取本片的第二字幕軌。取消勾選「啟用雙官方字幕」即可關閉。播放器與 App 設定共用偏好。第二軌選單排除關閉軌與強制敘事軌，同名字幕以 [SDH] 或 [CC] 區分。

副字幕可放在頂部安全區，或貼齊主字幕上方、下方。間距預設 6dp，可調至 −24～80dp。字級以主字幕縮字前的大小為 100%，可調至 60%～150%。間距與字級可拖動滑桿，或逐次微調 1dp 與 1%。副字幕時間可快調 250ms、微調 50ms 或歸零。

字型預設跟隨主字幕。選擇無襯線、細體、粗體、襯線或等寬時，主副字幕同步套用。切回跟隨或關閉雙字幕時，播放器還原原廠樣式。

## 支援版本 / Supported Target

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/NeKoOuO/netflix-dual-subs-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 1 | `9.96.1 build 16 74920` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
<!-- PATCHES_END -->

- XAPK: `ARM64_V8A`, `versionCode: 74920`
- Patch Name: `Dual Official Subtitles` (`default = true`)

## 與 KazeXor `1.164.0` 混打方式 / Coexistence with KazeXor

本 bundle **不內建**防篡改／簽章繞過。搭配 KazeXor `1.164.0` 使用時，請在 Morphe Manager 切換到 **Expert Mode**，一次同時勾選兩個 bundle 進行**單次混打**（不要二次重打）：

1. 在 Morphe Manager 加入 KazeXor `patches-1.164.0.mpp`，並透過頁首按鈕訂閱本專案。
2. 切換至 **Expert Mode**，選擇原廠 Netflix `9.96.1 build 16 74920` XAPK。
3. 同時啟用 KazeXor 預設 patch 與本專案的 `Dual Official Subtitles`，執行一次 patch。

若使用 `morphe-desktop` CLI：

```bash
java -jar morphe-desktop-2.8.0-all.jar patch \
  --patches=patches-1.164.0.mpp \
  --patches=patches/build/libs/patches-1.0.0.mpp \
  --result-file=result.json \
  --out=netflix-kazexor-plus-dualsubs.apk \
  Netflix_9.96.1_74920_arm64-v8a.xapk
```

## 架構與共存保證 / Architecture Guarantees

- **100% 純 Java Extension**：套件 `io.github.nekoouo.extension.netflix.dualsubs`，ProGuard 僅保留自有套件，不含 Kotlin stdlib、Gson、OkHttp 或編譯期 annotation 類別。
- **獨立儲存**：偏好設定使用獨立 `SharedPreferences("neko_netflix_dual_subs")`。
- **注入位置**：全螢幕播放器 `PlaylistVideoView` 的工作階段與釋放方法、語言選單 `oPN.d_()`、設定頁 `ppO.onCreate(Bundle)` 和 `kGf.dispatchDraw(Canvas)` 入口。主字幕在 KazeXor 濾詞後才合併，略過設定預覽、點陣圖與直排 Cue。
- **多格式與容錯**：支援 `webvtt-lssdh-ios8` → `imsc1.1` → `dfxp-ls-sdh`（排除 `nflx-cmisc` 點陣圖字幕、`nflx://dummy` 與 live `SegmentTemplate`），支援同 profile 多 CDN URL 與次優先 profile 自動 fallback、日文振假名 `tts:ruby="text"` 過濾、巢狀 `<div>` 偏移與 `CDATA` 區段。
- **Patch-time 驗證**：所有混淆符號皆透過字串與結構指紋解析並注入 `DualSubsConfig`，改版失配時在 patch 期立即拋出 `PatchException`。

## 建置與測試 / Build & Test

需要 JDK 17+ 與 Android SDK。將 ANDROID_HOME 指向 SDK 根目錄。本機驗證使用 Android Studio JBR 25。

```bash
./gradlew clean test :patches:buildAndroid :patches:generatePatchesList --no-daemon
```

Gradle 在 D8 打包後檢查補丁索引、Manifest、根目錄 classes.dex 與 extensions/extension.mpe。

產出檔案：
- `patches/build/libs/patches-1.0.0.mpp`
- `patches-list.json`

## 已知限制 / Known Limitations

- 補丁宣告 Patcher-Version 2.9.0。手機端建議使用內建 Patcher 2.9.0 以上的 Morphe Manager。
- UI 與本機字幕下載已通過 Robolectric 模擬。手機匯入、實際串流與線上字幕仍待真機驗證。
- 若未來 Netflix 升級導致內部結構變動，patch 期會 fail-fast 拒絕套用，需同步更新指紋與目標版本。
- 本專案為 GPLv3 授權，僅提供 patch 邏輯，不含任何 Netflix 原始碼或 APK。
