# GPhotos-MediaScanner

**[English](README.md)** | **[繁體中文](README.zh-TW.md)**

一個專為 **Google 相簿**（`com.google.android.apps.photos` / `app.morphe.android.apps.photos`）設計的獨立本機媒體掃描器修補程式套件（`.mpp`，相容於 Morphe）。

`GPhotos-MediaScanner` 讓 Google 相簿即使在 Android 原生 `MediaStore` 資料庫為空白、不完整、過時或未索引特定目錄的情況下，仍可直接探索、顯示、分類並備份本機與外接儲存空間（例如 USB 隨身碟、SD 卡、行車記錄器資料夾）中的相片與影片。

> **最新版本規劃（`v1.1.0`）**：修復 [Issue #1](https://github.com/hmy0901/GPhotos-MediaScanner/issues/1)（透過無鎖 UI 快照快取與主執行緒 I/O 隔離解決備份設定返回主畫面凍結問題）、新增可選 `bypass200MbLimit`（突破 200MB 檔案備份限制並支援伺服器旗標安全略過）、開放 `customScanRoots` 修補選項，並移除硬性版本鎖定（以 **`7.92.0.977185651` / `7.92.x`** 為主要驗證基準版）。既有的 **`v1.0.0-beta.1`** 預覽發佈產物（`release/patches-1.0.0.mpp`）維持完全不變。

> **獨立專案與授權聲明**：`GPhotos-MediaScanner` 為採用 **GPLv3** 授權的獨立開源專案，與 Google LLC 及 Morphe 專案無隸屬、背書或官方作者關係。文中提及 Morphe 僅作為相容性描述之用，並完整遵循 [`NOTICE`](NOTICE)（GPLv3 第 7c 條）。完整上游授權與出處請參閱 [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md)。

---

## Morphe 自動更新訂閱網址

將以下網址加入 **Morphe Manager**，即可於 App 內自動偵測並更新 `.mpp` 修補套件：

```text
https://github.com/hmy0901/GPhotos-MediaScanner/releases/latest/download/patches-bundle.json
```

1. 開啟 **Morphe Manager** → **設定（Settings）** → **修補程式來源（Patch Sources）**。
2. 貼上上方訂閱網址即可自動取得並更新 `GPhotos-MediaScanner`。

---

## 核心功能

- **獨立檔案系統與 SAF 探索**：自動掃描 `DCIM`、`Pictures`、`Movies`、次要／USB／SD 外接磁碟區（透過 `StorageManager` 與 FYT UIS7862 常見路徑 `/storage/sdcard1`、`/storage/usb0`、`/storage/usb1`、`/storage/usbotg`）、應用程式外部媒體目錄、使用者自訂掃描路徑，以及 Storage Access Framework（SAF）已授權的目錄樹。
- **廣泛媒體格式與固定記憶體中繼資料解析**：支援 JPEG、PNG、WebP、HEIC/HEIF、GIF、BMP、DNG、AVIF、MP4、M4V、MOV、3GP、MKV、WebM、AVI，並以 `O(1)` 記憶體直接解析標頭、EXIF 與 ISO BMFF `moov`/`tkhd` 區塊，不會因大型影片耗盡記憶體。
- **私有持久化 SQLite `MediaStore` 鏡像（`morphe_gphotos_media_scanner.db`）**：完整對應 Android `MediaStore.Files` 資料表結構（完全相容 Android 10 內建的 SQLite 3.22.0 與更新版本），支援 `COUNT(*)`、`MAX(...)`、`IN (...)`、鍵集分頁 `(date_modified, _id) <= (?, ?)`、`generation_modified > ?`、Android 10 `sortOrder LIMIT` 與 Android 11+ `Bundle` 查詢參數。
- **原生整合 Google 相簿管線**：掛鉤 `ContentResolverWrapper`（`Lwba;` / `Lwtr;`）、`HomeActivity.onStart()`、全域媒體讀取權限檢查（`Lapzp;` / `Larek;`），並將 `ContentResolver` 媒體查詢／串流／描述符／MIME 呼叫導向 `MediaStoreBridge`，讓 Google 相簿內建的 `AllPhotosScanConsumer`、`MediaStoreExtensionImpl`（`dedup_key`）、`local_media`、`UploadUtils` 與雲端備份佇列直接處理掃描到的檔案。
- **非阻塞式 UI 與備份設定隔離（`v1.1.0`）**：改用 `ReentrantReadWriteLock` 搭配無鎖記憶體快取（`ConcurrentHashMap` / 唯讀快照），並在主執行緒強制略過阻斷式掃描、權限 IPC 與同步 SAF 複製，徹底解決從備份資料夾設定返回主畫面時 UI 凍結的問題（修復 [Issue #1](https://github.com/hmy0901/GPhotos-MediaScanner/issues/1)）。
- **可選 >200MB 備份檔案大小限制解除（`v1.1.0`）**：提供 `bypass200MbLimit` 修補選項（預設 `true`），自動將硬編碼的 `209715200L`（200 MiB）門檻提升至 10 GiB 並放寬掃描器上限；若目標版本改採伺服器端旗標控制，則安全略過位元組碼掛鉤且不影響主修補程式。
- **不限版本相容性與自訂資料夾選項（`v1.1.0`）**：移除 Google 相簿硬性版本鎖定（`targets = [AppTarget(version = null)]`，主要驗證基準版為 **`7.92.0.977185651` / `7.92.x`**），並新增 `customScanRoots` 選項支援以分號或換行指定自訂目錄。
- **與既有修補程式零衝突共存**：採用獨立擴充套件封存檔（`extensions/gphotos-mediascanner.mpe`）與套件命名空間（`app.morphe.extension.gphotos.mediascanner`），已通過與 [`rushiranpise/morphe-patches`](https://github.com/rushiranpise/morphe-patches)（`Fix DCIM folder classification`、`Enable DCIM folders backup control`、`GmsCore support`、`Spoof features`、`Change package name`、`AMOLED dark theme`、`Custom branding`）全部 5 種組合（`A`–`E`，含雙向套用順序）的零衝突測試。

---

## 驗證結果總覽（`v1.0.0-beta.1`）

| 驗證階段 | 狀態 | 驗證環境與證據 |
| :--- | :---: | :--- |
| **編譯與封裝驗證** | **PASS** | `release/patches-1.0.0.mpp`（`743,153` bytes，SHA-256 `1a01459b8d9ceaade9ce3303269984588dcc6f9173b39dbbff4c3fe80024478e`） |
| **位元組碼修補與 5 組合相容矩陣（`A`–`E`）** | **PASS** | Google 相簿 `v7.92.0.977185651` 與 `v7.96.0.996044120`；與 `rushiranpise/morphe-patches v1.23.1` 雙向套用皆 `0` 衝突 |
| **自動化驗證測試套件** | **PASS** | `19/19` 測試情境全數通過（`IndependentMediaScannerValidationTest`） |
| **實機模擬器 — Android 10（API 29，SQLite 3.22.0）** | **PASS** | 原生 `MediaStore` 為空時 `217 ms` 掃描全部 4 檔、產生 20-byte SHA-1 `dedup_key`、寫入 `local_media`/`media`、與原廠 Google 相簿並存無衝突、即時新增／更名／刪除全數通過、`0` 閃退 |
| **實機模擬器 — Android 15（API 35）** | **PASS** | 原生 `MediaStore` 為空時 `578 ms` 掃描全部 4 檔、`DCIM/Camera` 與 `DCIM/Dashcam` 分類正確、`0` 閃退 |
| **實體裝置 — FYT L6315 UIS7862（Android 10 / API 29）** | **PASS** | 搭配既有修補版 Google 相簿與 MicroG：**USB 外接儲存空間影片探索：PASS**；**USB 影片實際雲端備份至 Google 相簿：PASS** |

---

## 已知問題（`v1.0.0-beta.1`）

### 變更備份資料夾設定後返回主畫面可能凍結（[Issue #1](https://github.com/hmy0901/GPhotos-MediaScanner/issues/1)）
- **狀態**：**已於 `v1.1.0` 修復**（透過 `ReentrantReadWriteLock` + 無鎖 UI 快照快取、主執行緒掃描與 I/O 隔離，以及 1.5 秒延遲／30 秒防抖動排程）。
- **受影響版本**：`v1.0.0-beta.1`（`patches-1.0.0.mpp`）。若使用 `v1.0.0-beta.1` 遇到此情況，從多工列表滑掉 Google 相簿後重新開啟即可恢復正常。詳見 [`reports/known-limitations.md`](reports/known-limitations.md)。

---

## 快速開始與安裝

> **重要聲明**：本儲存庫不包含亦不重新散佈任何專有 Google 相簿 APK、私密簽章金鑰或 MicroG 執行檔。請從合法管道取得 Google 相簿 APK 並於本機進行修補。

1. **訂閱 Morphe 自動更新來源**（推薦）：將 `https://github.com/hmy0901/GPhotos-MediaScanner/releases/latest/download/patches-bundle.json` 貼入 **Morphe Manager**（`Settings` → `Patch Sources`），**或**從 [`v1.1.0` GitHub 發佈頁面](https://github.com/hmy0901/GPhotos-MediaScanner/releases/tag/v1.1.0) 手動下載 **`patches-1.1.0.mpp`** 與 **`SHA256SUMS-v1.1.0.txt`** 並核對 SHA-256：
   ```text
   0bee20cdd59fd048b206152e13dd171eb5344f27a3eb265bfde4d2b1f7436c1e  patches-1.1.0.mpp
   ```
2. 可於 **Morphe Manager** 中同時匯入 [`rushiranpise/morphe-patches`](https://github.com/rushiranpise/morphe-patches) 以啟用完整修補組合。
3. 選取支援的 Google 相簿 APK（支援原始 `com.google.android.apps.photos` 或已修補的 `app.morphe.android.apps.photos`），勾選 **`Independent media scanner`** 並執行修補與安裝。
4. 授予儲存空間權限（Android 10 僅需標準儲存空間權限 `READ_EXTERNAL_STORAGE`；Android 13+ 授予相片和影片權限；Android 11+ 若系統 FUSE 隱藏未索引檔案，可額外授予「所有檔案存取權」或透過 SAF 授權目錄）。
5. 若使用免 Root 更名共存版（`app.morphe.android.apps.photos`），請安裝 MicroG / GmsCore（`app.revanced.android.gms`）以登入 Google 帳號並啟用雲端備份。

完整圖文步驟、自訂掃描目錄（`/sdcard/DCIM/.morphe_scanner_roots.txt`）與 ADB 手動重掃指令請參閱：
- **繁體中文安裝與使用指南**：[`docs/installation-zh-TW.md`](docs/installation-zh-TW.md)
- **English Installation Guide**：[`docs/installation.md`](docs/installation.md)

---

## 支援版本與系統需求

- **支援 Android 版本**：Android 10（API 29，含 FYT L6315 UIS7862 車機）至 Android 15+（API 35+）。
- **Google 相簿相容性**：不限版本鎖定（`v1.1.0+` 採用 `version = null` 結構指紋）。**主要驗證基準版本**：**`7.92.0.977185651`（`7.92.x`）**（`52372370`），並已於 `7.96.0.996044120`（`52514927`）完成驗證。
- **修補選項（`v1.1.0+`）**：`bypass200MbLimit`（布林值，預設 `true`）、`customScanRoots`（字串，預設 `""`）。
- **是否需要 Root？**：**不需要**（以一般應用程式權限執行）。
- **Android 10 是否需要特殊權限 `MANAGE_EXTERNAL_STORAGE`？**：**不需要**（Google 相簿已宣告 `requestLegacyExternalStorage=true`，Android 10 僅需標準儲存空間權限）。
- **是否會影響原廠 Google 相簿與資料？**：**不會**。搭配 `GmsCore support` / `Change package name` 更名為 `app.morphe.android.apps.photos` 時，17 個 ContentProvider Authority 均已隔離，已在 Android 10 實測與預載原廠 `com.google.android.apps.photos` 安全並存。

詳見 [`docs/supported-versions.md`](docs/supported-versions.md) 與 [`docs/patch-compatibility.md`](docs/patch-compatibility.md)。

---

## 從原始碼建置

```powershell
# Windows PowerShell
.\gradlew.bat buildAndroid --no-daemon
```

```bash
# Linux / macOS
./gradlew buildAndroid --no-daemon
```

> **`v1.0.0-beta.1` 注意事項**：`release/patches-1.0.0.mpp` 為實體裝置驗證通過的原始建置產物（SHA-256：`1a01459b8d9ceaade9ce3303269984588dcc6f9173b39dbbff4c3fe80024478e`），於本版本中逐位元組原樣保留，不重新建置。

---

## 文件與驗證報告

- **使用與相容文件**：
  - [`docs/installation-zh-TW.md`](docs/installation-zh-TW.md) — 繁體中文安裝與使用指南
  - [`docs/installation.md`](docs/installation.md) — 英文安裝與使用指南
  - [`docs/supported-versions.md`](docs/supported-versions.md) — 支援的 Google 相簿與 Android 版本
  - [`docs/patch-compatibility.md`](docs/patch-compatibility.md) — 與既有修補程式零衝突共存說明
  - [`docs/troubleshooting.md`](docs/troubleshooting.md) — 疑難排解與已知問題排除方式
  - [`docs/upgrade-procedure.md`](docs/upgrade-procedure.md) — 無痛原地升級步驟
  - [`CHANGELOG.md`](CHANGELOG.md) — 版本變更紀錄
- **技術分析與驗證報告**：
  - [`reports/android10-readiness-audit.md`](reports/android10-readiness-audit.md) — Android 10（API 29）最終發佈稽核報告
  - [`reports/runtime-results.md`](reports/runtime-results.md) — 實體車機 + Android 10 / 15 模擬器執行驗證紀錄
  - [`reports/known-limitations.md`](reports/known-limitations.md) — 已知問題與系統權限邊界分析
  - [`reports/compatibility-matrix.md`](reports/compatibility-matrix.md) — 5 種修補組合（`A`–`E`）相容性矩陣
  - [`reports/hook-collision-analysis.md`](reports/hook-collision-analysis.md) — 位元組碼與命名空間衝突分析
  - [`reports/fingerprint-verification.md`](reports/fingerprint-verification.md) — DEX 指紋驗證清單
  - [`reports/apk-analysis.md`](reports/apk-analysis.md) — Google 相簿本機媒體與備份管線逆向分析
  - [`reports/regression-results.md`](reports/regression-results.md) — 19 項自動化測試情境結果
  - [`reports/build-results.md`](reports/build-results.md) — 建置與 `.mpp` 套件結構驗證
  - [`reports/compatibility-manifest.json`](reports/compatibility-manifest.json) — 機器可讀相容性清單

---

## 授權與上游出處聲明

- 本專案採用 **GNU General Public License v3.0 (GPLv3)** 授權，詳見 [`LICENSE`](LICENSE)。
- 完整保留上游 Morphe 專案名稱限制與來源聲明於 [`NOTICE`](NOTICE)。
- 上游相依專案清單、Commit 雜湊與授權稽核詳見 [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md)。
