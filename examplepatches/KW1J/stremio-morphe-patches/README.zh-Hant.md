[English](README.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh-Hans.md) | [繁體中文](README.zh-Hant.md) | [Español](README.es.md) | [Русский](README.ru.md)

<p>
<picture>
  <source srcset="assets/hero@2x.webp" type="image/webp">
  <img src="assets/hero.png" width="100%" alt="Stremio Morphe Patches。電視播放器正在播放一集，畫面滑入「Skip Intro」按鈕，播放位置隨即跳過片頭。">
</picture>
</p>

在 Stremio 與 Vimu 中跳過片頭、前情提要與片尾，即使是沒有任何資料庫標記時間的集數也一樣。這些 patch 加入裝置端跳過偵測、自動選擇串流、依節目記住的音訊與字幕偏好、SDH 字幕過濾（SDH：為聽障與重聽者設計的字幕），以及外部播放器接手。以 Android TV 為主要目標，自 1.7 起支援手機。可使用 Morphe app patcher 套用到你自己的 APK。

> **關於本分支。** 這是 [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches) 的分支，加入 Stremio 手機版 2.7.1 的支援與三項播放器功能：
> * [從裝置載入字幕](#load-subtitles-from-device)：在播放器的字幕面板中，從手機儲存空間挑選 `.srt`、`.smi`、`.ass`、`.ssa` 或 `.vtt` 檔案。
> * [字幕字型資料夾](#subtitle-font-folder)：讓 ASS/SSA 字幕使用手機上某個資料夾中的字型。
> * [ASS 字幕下的 ExoPlayer 音訊](#exoplayer-audio-with-ass-subtitles)：開啟實驗性的 "SSA / ASS Subtitles" 選項時，DTS 與 TrueHD 音訊不再靜音。
>
> 其餘功能皆沿用上游，未做修改。

<a id="at-a-glance"></a>
## 快速總覽

| 功能 | 內容 | 開啟位置 |
|---|---|---|
| [Fingerprint Lookahead](#fingerprint-lookahead) | 為線上來源沒有資料的集數算出跳過時間，趁你觀看上一集時就用本季的音訊比對出來。 | Mod settings 中的 `Fingerprint Lookahead`（預設關閉） |
| [依章節判斷的跳過來源](#chapter-aware-skip-sources) | 片頭、前情提要與片尾優先採用檔案內的章節，其次才是本專案的時間資料與四組線上來源。 | `Intro Skip` patch |
| [借用章節](#borrowed-chapters-with-audio-proof-alignment) | 為沒有章節的片源標上片頭與片尾，從另一個片源複製，並以音訊證明兩個檔案相符。 | Mod settings 中的 `Borrow chapters from other releases`（預設關閉） |
| [動畫主題曲比對](#anime-theme-song-matching) | 用該節目的官方主題曲找出動畫的片頭與片尾，只需單一集數。 | 與 `Fingerprint Lookahead` 一同運作 |
| [提早片尾防護](#early-outro-guard) | 提早出現的片尾永遠不會被當成「Skip intro」提供。 | 永遠開啟 |
| [自動挑選最佳串流](#auto-pick-best-stream) | 按下播放就直接開始最佳串流，不顯示選擇清單。 | `Auto-pick best stream` patch（預設開啟） |
| [依節目記住音軌](#per-show-track-memory) | 音訊與字幕語言只要選一次，之後該節目的每一集都沿用。 | `Remember tracks per show` patch |
| [外部播放器接手](#external-player-hand-off) | 外部播放器會收到集數、播放位置與字幕。觀看進度會回傳，下一集也接著從該處開始。 | `External player progress` 與 `Binge with external players` patch |
| [從裝置載入字幕](#load-subtitles-from-device) | 在播放器的字幕面板中載入手機儲存空間的字幕檔，支援各種常見編碼。 | `Load subtitles from device` patch（預設開啟） |
| [字幕字型資料夾](#subtitle-font-folder) | ASS/SSA 字幕能以它指定的字型繪製，字型來自你選擇的資料夾。 | `Subtitle font folder` patch（預設開啟） |
| [ASS 字幕下的 ExoPlayer 音訊](#exoplayer-audio-with-ass-subtitles) | 開啟 "SSA / ASS Subtitles" 時，DTS 與 TrueHD 可在 ExoPlayer 播放。 | `Fix ExoPlayer audio with ASS subtitles` patch（預設開啟） |
| [劇透防護](#spoiler-shield) | 瀏覽影集時不會看到後續劇情。 | `Hide spoilers` patch |

<a id="install"></a>
## 安裝

1. 在 Morphe Manager 中新增這個 patch 來源：https://morphe.software/add-source?github=KW1J/stremio-morphe-patches
2. 選擇 Stremio 或 Vimu，並挑選你要的 patch，例如 "Intro Skip"。
3. 套用 patch 並安裝 APK。

**保留原本的 Stremio 應用程式。** patch 後的 APK 預設會取代現有的 Stremio 安裝。啟用 `Side-by-side install` patch（預設關閉）後，會以 "Stremio Morphe"（`com.stremio.one.morphe`）的名義與原版應用程式並存安裝。

**使用乾淨的 Vimu 12.00 APK 進行 patch。** 不要使用第三方預先修改過的 APK，這些檔案含有本專案 patch 不會移除的額外竄改檢查。原版 Vimu 在簽章憑證變更時也會關閉。請保持 `Re-sign check (Vimu)` patch 為啟用狀態，重新簽章的版本才能執行。

**開啟 Mod settings。** 所有 patch 選項都位於 Mod settings 畫面：
* **Android TV：** 在 Stremio Settings 最上方一列選擇 Mod settings，或按遙控器上的 `MENU` 鍵。
* **手機：** 長按主畫面上的 Stremio 圖示。

<a id="supported-versions"></a>
## 支援的版本

本分支建議使用 Stremio 手機版 2.7.1。在 2.7.1 上，預設選取會套用 15 個 Stremio patch；`Side-by-side install` 與 `Hide spoilers` 預設關閉。2.7.1 以下的版本沿用自上游，仍可作為實驗性目標進行 patch，但本分支新增的 patch 只在 2.7.1 上建置與測試過。

| 應用程式 | 版本 | 備註 |
|---|---|---|
| Stremio TV（`com.stremio.one`，Android TV） | 1.6.12 | 支援最完整的版本。支援所有功能、精確跳轉，以及進度條上的跳過標記。 |
| Stremio TV | 1.10.4 | `arm64` 與 `armeabi-v7a` 版本。 |
| Stremio TV | 1.12.0 | `arm64` 與 `armeabi-v7a`（bundle）。 |
| Stremio 手機版（`com.stremio.one`，觸控介面） | 2.4.0、2.5.0 | 觸控式跳過按鈕。從啟動器捷徑開啟 Mod settings。 |
| Stremio 手機版 | **2.7.1** | 本分支建議的目標（`arm64-v8a`，version code 23845729）。新增從裝置載入字幕、字幕字型資料夾與 ExoPlayer ASS 音訊修正。 |
| Vimu Media Player（`net.gtvbox.videoplayer`） | 12.00 | 七個 Vimu 專用 patch。 |

除了 1.6.12 以外，在每個 Stremio 版本上，跳過都會對齊關鍵影格（會提早 1-2 秒），而且進度條不會顯示跳過標記。完整的版本差異請見[功能指南](docs/FEATURES.md)。

<a id="features"></a>
## 功能

<a id="fingerprint-lookahead"></a>
### Fingerprint Lookahead

<p>
<picture>
  <source srcset="assets/fingerprint-lookahead@2x.webp" type="image/webp">
  <img src="assets/fingerprint-lookahead.png" width="100%" alt="第 4 集播放時，系統為第 5 集的音訊建立指紋。第 2 集與第 3 集的音訊波形隨之對齊，三者重疊的區段被標記為片頭。">
</picture>
</p>

沒有資料庫提供時間的集數也能有跳過按鈕：新上架的內容、冷門節目，以及線上來源從未建檔的檔案。在你看片時，系統會在背景分析下一集，因此下一集播出時，片頭與片尾都已經準備就緒。

就我們所知，Fingerprint Lookahead 是 Android TV 上 Stremio 唯一能在裝置端偵測跳過點的功能。<img src="assets/logos/nuvio.png" height="18" alt="Nuvio"> Nuvio 只讀取影片檔內建的章節與三個線上資料庫，本身不做偵測。Jellyfin Intro Skipper 則是在媒體伺服器上偵測，而非在播放器內。

獨立的背景程序會為下一集的開頭與結尾音訊建立指紋，與該節目的其他集比對，只要有至少 2 集的其他集數吻合，就回報片頭或片尾。偵測出的時間優先順序低於其他所有來源，並依你的 Auto 或 Manual 設定運作。

**與 <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Jellyfin Intro Skipper 比較。** 出貨的 v1.8.0 偵測器與 Intro Skipper v12.0.6.0（預設設定）在同樣的 150 集（片頭與片尾）上執行，並以同一套人工校驗的時間為準。錯誤跳過是指多切掉了 1 秒以上的正片。

**誤切正片的秒數（越少越好）**

| 節目 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 歐美劇，72 集 | **45.6** | 2,052.2 |
| 未用於調校的歐美劇，18 集 | **0.0** | 21.4 |
| 韓劇第 1 組，36 集 | **124.8** | 1,567.0 |
| 韓劇第 2 組，18 集 | **104.6** | 1,269.3 |
| 韓劇第 3 組，6 集 | **42.8** | 70.0 |

**錯誤跳過次數（越少越好）**

| 節目 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 歐美劇，72 集 | **6** | 46 |
| 未用於調校的歐美劇，18 集 | **0** | 8 |
| 韓劇第 1 組，36 集 | **18** | 42 |
| 韓劇第 2 組，18 集 | **8** | 29 |
| 韓劇第 3 組，6 集 | 5 | 5 |

**找到的片頭與片尾數（越多越好）**

| 節目 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 歐美劇，72 集 | 50 | **55** |
| 未用於調校的歐美劇，18 集 | **17** | 16 |
| 韓劇第 1 組，36 集 | **16** | 8 |
| 韓劇第 2 組，18 集 | **4** | 0 |
| 韓劇第 3 組，6 集 | 0 | **6** |

Intro Skipper 在兩組資料中找到較多片頭與片尾，代價是上表所列的錯誤跳過。歐美劇方面它找到 55 個，Fingerprint Lookahead 找到 50 個。韓劇第三組它找到 6 個，Fingerprint Lookahead 找到 0 個。

**與 <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 比較，僅片頭。** 這項測試使用 v1.8.1 偵測器，就在它最後一次小幅更新之前。兩套工具使用相同的音訊與相同的人工校驗時間，涵蓋 32 部節目的 183 個片頭，每季 6 集，每一集都與其餘 5 集比對。

| 指標 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 |
|---|---:|---:|
| 誤切正片秒數 | **0** | 331 |
| 錯誤跳過次數 | **0** | 37 |
| 找到的片頭數 | **125** | 113 |
| 該集沒有片頭卻出現跳過 | **0** | 7 |
| 未標記的片頭 | 58 | **33** |

若每集只與其他 3 集比對（多次執行取平均），Fingerprint Lookahead 找到 112.2 個片頭、3.8 次錯誤跳過，誤切正片 64.5 秒。Skiptro 找到 111.8 個片頭、30.0 次錯誤跳過，誤切 271.8 秒。Plex 未測試。

| 串流盒硬體測試（真實串流） | 每集耗時 | Debrid 資料讀取量 | 結果 |
|---|---:|---:|---|
| 1080p，比對用集數已快取在本機 | 約 6 分鐘 | 約 0.4 GB | 片頭自動跳過 |
| 1080p，需下載一集做比對 | 約 19 分鐘 | 約 0.9 GB | 找到片頭與片尾，並精確到影格 |
| 4K remux，本機沒有任何快取 | 約 40 分鐘 | 約 5 GB | 分析完成，該節目找不到符合項目 |

結果只適用於實際分析的那個檔案，每集每天嘗試一次。若分析在你正處於偵測出的片頭或片尾區間內時完成，播放器只會顯示跳過按鈕，不會自動跳轉。

<a id="chapter-aware-skip-sources"></a>
### 依章節判斷的跳過來源

<p>
<picture>
  <source srcset="assets/skip-sources@2x.webp" type="image/webp">
  <img src="assets/skip-sources.png" width="100%" alt="電視播放器的進度條上有章節標記。Skip Intro 按鈕滑入後，播放位置跳到 Opening 章節的結尾。清單顯示七個跳過來源的順序，其中使用了檔案章節。">
</picture>
</p>

片頭、前情提要與片尾會自動跳過，或在 Manual 模式下按一下按鈕跳過，來源共有七個，依固定的優先順序排列。不需要任何 API key。社群時間戳在不同片源之間會有偏差，因此每個線上時間都會先與你的檔案驗證。電影與片尾彩蛋永遠不會跳過。片尾會跳到片尾名單結束的位置，而不是檔案的結尾。

| 順序 | 來源 | 備註 |
|---:|---|---|
| 1 | 內嵌影片章節 | 透過 `http(s)` 串流的 Matroska 與 WebM 檔案。線上時間戳會對齊章節的開始與結束時間。 |
| 2 | [IntroKiller Engine](https://github.com/tikkamasalla/introkiller-engine) | 本專案公布的跳過時間 |
| 3 | AniSkip | 動畫用，會先比對到正確的季與播出區段 |
| 4 | TheIntroDB | |
| 5 | IntroDB.app | 補齊缺少的片頭、前情提要或片尾 |
| 6 | SkipDB | 最後的線上備援 |
| 7 | Fingerprint Lookahead | 優先順序最低，僅在開啟時使用 |

線上時間戳只有在你的檔案長度與來源標示的片長相差在 2 秒以內時才會套用。播放永遠不會等待回應緩慢或離線的伺服器。失敗的來源會在 5、20 與 60 秒後重試。

<a id="borrowed-chapters-with-audio-proof-alignment"></a>
### 借用章節並以音訊驗證對齊

<p>
<picture>
  <source srcset="assets/borrowed-chapters@2x.webp" type="image/webp">
  <img src="assets/borrowed-chapters.png" width="100%" alt="同一集的兩個片源。片源 A 有片頭與片尾章節，片源 B 沒有。兩者的音訊滑動到對齊位置，位移經過驗證，章節標記隨即移到片源 B 上。">
</picture>
</p>

沒有章節的片源，可以取得同一集另一個片源的片頭與片尾標記。同一集的不同片源剪法不同，因此複製的時間戳只有在音訊證明兩個檔案位移多少後才安全。系統會先對齊兩個檔案並檢查符合程度，才會複製任何標記。若無法對齊，就不會複製任何東西。`Borrow chapters from other releases` 預設關閉，且獨立於 `Fingerprint Lookahead` 運作。

| 離線測試，40 組檔案配對 | 結果 |
|---|---:|
| 複製後落在 1 秒內的片頭與片尾 | 45 個中 44 個 |
| 誤差中位數（秒） | 0.001 |
| 誤切正片 | 0 次 |
| 被拒絕的刻意不相符配對 | 62 組中 62 組 |

<a id="anime-theme-song-matching"></a>
### 動畫主題曲比對

<p>
<picture>
  <source srcset="assets/theme-matching@2x.webp" type="image/webp">
  <img src="assets/theme-matching.png" width="100%" alt="官方片頭曲在一集的頻譜圖上滑動。吻合分數在對上的位置達到尖峰，該區段隨即被標記為片頭。">
</picture>
</p>

為沒有任何來源標記時間的動畫集數找出片頭與片尾，靠的是該節目自己的主題曲。它只需要單一集，因此可在無法比對同節目其他集的情況下運作。它會將 AnimeThemes.moe 的官方片頭曲與片尾曲和該集音訊比對，與 `Fingerprint Lookahead` 一同執行，需要 Kitsu id，只補上缺少的片頭或片尾，且絕不覆寫其他來源。

| 獨立 PC 測試，123 集 | 結果 |
|---|---:|
| 找到的片頭 | 114 個中 82 個 |
| 找到的片尾 | 105 個中 80 個 |
| 實際錯誤跳過 | 0 |
| Blood+ 片頭找到數 | 5 個中 0 個，之後 5 個中 5 個 |
| App 比對器結果一致的集數 | 比對的 99 集中 99 集 |

<a id="early-outro-guard"></a>
### 提早片尾防護

<p>
<picture>
  <source srcset="assets/early-outro-guard@2x.webp" type="image/webp">
  <img src="assets/early-outro-guard.png" width="100%" alt="一集開始播放時，收到一筆時間在 0:38、沒有片頭的線上片尾資料。提早片尾防護將其擋下，畫面上不提供 Skip Intro 按鈕。">
</picture>
</p>

「Skip intro」永遠不會出現在片尾上。在沒有片頭的集數中，靠近開頭的線上片尾資料可能會被誤當成片頭提供。防護機制會丟棄這種資料，同時保留被 TheIntroDB 誤標為片尾的片頭。Stremio 播放器與 Vimu 都有自我測試涵蓋此功能。

<a id="auto-pick-best-stream"></a>
### 自動挑選最佳串流

<p>
<picture>
  <source srcset="assets/auto-pick@2x.webp" type="image/webp">
  <img src="assets/auto-pick.png" width="100%" alt="某一集的串流清單。CAM 與 telesync 列被刪除，其餘重新排名，清單收合到已快取的 2160p 單集串流，並開始播放。">
</picture>
</p>

按下播放，最佳串流就會開始。附加元件的結果混雜了 CAM 版本、錯誤的集數與警告卡片，因此篩選器會先移除 CAM、telesync 與 screener 版本、錯誤的季或集數、附加元件警告卡片以及外部網頁連結，再為其餘結果排名。若所有串流都失敗，清單會留在畫面上。

| 順位 | 規則 |
|---:|---|
| 1 | 單集檔案優先於整季包 |
| 2 | 已快取優先於未快取 |
| 3 | 解析度（需有明確的 4K 標示，例如 `2160p` 或 `4K`；單純的 `UHD` 標籤不算） |
| 4 | HDR 或 Dolby Vision，接著是檔案大小、編碼與做種數 |

下一集預先取得（`Prepare next episode`）會在背景解析下一集的最佳串流，因此按下 Next、看完本集或使用 Binge 時都能立即開始。

<a id="per-show-track-memory"></a>
### 依節目記住音軌

<p>
<picture>
  <source srcset="assets/track-memory@2x.webp" type="image/webp">
  <img src="assets/track-memory.png" width="100%" alt="播放器的音訊與字幕面板。日語音訊與英文字幕只要選一次，之後該節目的下一集就會從預設音軌切換成這些選擇。">
</picture>
</p>

日語音訊與英文字幕只要選一次，之後該節目的每一集都會沿用，在 Stremio 播放器與 Vimu 中皆然。SDH 字幕過濾（`Avoid SDH subtitles`）會優先選擇一般對白字幕，而非聽障字幕。

<a id="external-player-hand-off"></a>
### 外部播放器接手

<p>
<picture>
  <source srcset="assets/external-player@2x.webp" type="image/webp">
  <img src="assets/external-player.png" width="100%" alt="Stremio 把集數、起始位置與字幕交給外部播放器視窗。位置每 10 秒回傳一次，該集播完後下一集會在同一個播放器中開始。">
</picture>
</p>

在自己的播放器裡觀看，同時保留 Stremio 的觀看進度與連續播放。標題、集數、起始位置與字幕都會傳給播放器，進度會被記錄，下一集也在同一個播放器裡開始。Vimu 每 10 秒寫入一次位置，因此進度不會因當機而遺失。按下返回、Home 或提早停止，都不會啟動下一集。Vimu、mpv 與 Just Player 均已測試。

<a id="load-subtitles-from-device"></a>
### 從裝置載入字幕

在播放器字幕面板的語言清單中，會出現 `📂 Load from device` 項目（韓文手機上為 `📂 기기에서 불러오기`）。點選後在系統檔案選擇器中挑選檔案，字幕就會加入目前的影片並被選取。Stremio 的三個播放器都支援：ExoPlayer、mpv 與 VLC。

| 輸入 | 處理方式 |
|---|---|
| `.srt`、`.vtt` | 直接使用 |
| `.ass`、`.ssa` | 直接使用，樣式由播放器呈現 |
| `.smi`（SAMI） | 轉換為 SRT。含多個語言 class（例如 `KRCC` 與 `ENCC`）的檔案，會為每種語言產生一條字幕軌。換行、斜體、粗體、底線與字型顏色都會保留 |
| 文字編碼 | 自動偵測：UTF-8（有無 BOM）、UTF-16（有無 BOM）、CP949 / EUC-KR，最後是 Windows-1252 |

載入的檔案會以檔名顯示在同一個 `Load from device` 群組下，並複製到應用程式的快取中，所以原始檔案之後可以移走。檔案大小上限為 16 MB。檔案會先依副檔名檢查格式，副檔名不明時再依內容判斷。

<a id="subtitle-font-folder"></a>
### 字幕字型資料夾

ASS/SSA 字幕會指定想使用的字型（例如 `맑은 고딕` 或 `Meiryo`）。Android 並未內建這些字型，因此播放器會退回預設字型，有樣式的字幕就走樣了。這個 patch 讓你選擇一個存放 `.ttf`、`.otf` 或 `.ttc` 檔案的資料夾（例如 `/sdcard/Fonts`），三個播放器都會優先在其中搜尋。

* **設定位置：** 播放器字幕面板中的 `🔤 字幕字型資料夾` 項目、Stremio Settings > Subtitles，或 Mod settings。畫面會顯示找到多少字型檔（包含子資料夾）。變更會在下次播放時生效。
* **權限：** 需要為 Stremio 開啟 Android 的「所有檔案存取權」，播放器才能直接讀取該資料夾而不必複製。
* **播放器：** mpv（建議）、VLC，以及開啟 "SSA / ASS Subtitles" 的 ExoPlayer。
* **關閉方式：** 同一畫面中的 `Reset` 會還原成內建字型。

**從裝置載入的 ASS 字幕建議使用 mpv。** 在 ExoPlayer 中，Stremio 會在 `.ass` 檔案加入的瞬間就預先算繪整份檔案。檔案較長時需要一段時間才會出現，若在這段期間切換字幕軌，開頭幾行可能顯示空白，而且算繪出的文字會比 mpv 略寬。mpv 與 VLC 是即時算繪 ASS，不受影響。

<a id="exoplayer-audio-with-ass-subtitles"></a>
### ASS 字幕下的 ExoPlayer 音訊

開啟 Stremio 實驗性的 "SSA / ASS Subtitles" 選項後（位於 Settings > Player，僅在選用 Exo Player 時顯示），Stremio 會建置不含 FFmpeg 解碼器的 ExoPlayer。在沒有硬體 DTS 或 TrueHD 解碼能力的手機上，這些音軌會變成靜音，音軌按鈕也會消失。這個 patch 會讓 ASS 字幕路徑改用 Stremio 在關閉該選項時所用的同一個啟用 FFmpeg 的解碼器工廠，讓手機無法硬解時改由軟體解碼音訊。

<a id="spoiler-shield"></a>
### 劇透防護

<p>
<picture>
  <source srcset="assets/spoiler-shield@2x.webp" type="image/webp">
  <img src="assets/spoiler-shield.png" width="100%" alt="一份集數清單。已觀看的集數顯示縮圖與標題。未觀看的則經過模糊處理，標題為 Episode 3 與 Episode 4。看完第 3 集後，它的模糊消失、標題出現。">
</picture>
</p>

`Hide spoilers` 會隱藏未觀看集數的縮圖與簡介，並把標題換成 `Episode N`。每看完一集，該集就會揭曉。

<a id="also-included"></a>
### 其他內建功能

| 功能 | 作用 |
|---|---|
| 更順暢的播放 | Stremio 內建播放器的畫面更新率匹配：`Seamless only`、`Always` 或 `Off`。 |
| 更大的播放緩衝 | 預先緩衝 50-120 秒（最高 256 MB），預設開啟，可減少高位元率串流的停頓。 |
| Mod settings | 一個畫面集合所有 patch 選項。 |
| 並存安裝 | 把 patch 後的應用程式以 Stremio Morphe 之名安裝在原版旁邊。預設關閉。 |

<a id="known-limits"></a>
## 已知限制

* **內嵌章節：** 僅讀取透過 `http(s)` 串流的 Matroska 與 WebM 檔案。
* **未標記的場景：** 線上的片尾時間戳可能會跳過未標記的片中或片尾彩蛋場景。
* **從裝置載入字幕：** 載入的檔案會保留到影片關閉為止。不支援點陣圖字幕（`.sub`/`.idx`、`.sup`）。使用 ExoPlayer 時，加入檔案會讓影片短暫重新緩衝，且 `.ass`/`.ssa` 的可靠度不如 mpv（見[字幕字型資料夾](#subtitle-font-folder)）。
* **必要設定：** 在 1.6.12 之後的版本上，`Remember tracks` 需要 Stremio 內建的 "auto select" 選項為開啟。`Auto-pick` 需要關閉 `Always show stream list`。

<a id="network-connections"></a>
## 網路連線

除了 Stremio 的一般流量、你的附加元件與你的 debrid 服務之外，這些 patch 只會連線到以下主機：

* **跳過時間戳：** `api.aniskip.com`、`api.theintrodb.org`、`api.introdb.app`、`api.skipdb.tv`，以及 `raw.githubusercontent.com`（用於本專案公布的跳過時間檔案）。
* **動畫主題曲備援（僅在 `Fingerprint Lookahead` 開啟時）：** `kitsu.app`、`graphql.anilist.co`、`graphql.animethemes.moe`，以及 AnimeThemes 的音訊主機。
* **節目比對：** `graphql.anilist.co`、`kitsu.app` 與 `v3-cinemeta.strem.io`。

請求只會送出節目 id 或標題、季、集數與檔案長度（來源需要時）。這些 patch 絕不送出帳號憑證、串流 URL 或 debrid key。

<a id="help"></a>
## 求助

如果 patch 失敗或某個功能運作不正常，請開一個 issue（與從裝置載入字幕及 ExoPlayer 音訊修正有關的開在[這個分支](https://github.com/KW1J/stremio-morphe-patches/issues)，其餘的開在[上游](https://github.com/tikkamasalla/stremio-morphe-patches/issues)），並附上應用程式版本、裝置型號、Morphe 記錄，以及相關的 logcat 行。logcat 過濾標籤請見[功能指南](docs/FEATURES.md)。從裝置載入字幕的記錄標籤為 `LocalSubs`。

若要從原始碼建置 patch，執行 `./gradlew :patches:build`，並在 Morphe Desktop 載入 `patches/build/libs/patches-*.mpp`。

完整的 patch 清單（含說明與支援版本）由英文 README 自動產生，請見 [English README](README.md) 的 [Help 區段](README.md#help)。

<a id="credits"></a>
## 致謝

所有上游功能皆由 [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches) 製作。

本專案始於 AzukiSensei 的 [aniskip-stremio](https://github.com/AzukiSensei/aniskip-stremio)，授權為 GPLv3。之後改寫，加入以章節為基礎的跳過、IntroDB 支援與新的跳過邏輯。SDH 註記規則改編自 liongalahad-nuviotv-morphe-patches（GPLv3）。

<a id="license"></a>
## 授權

GPLv3，詳見 [LICENSE](LICENSE)。
