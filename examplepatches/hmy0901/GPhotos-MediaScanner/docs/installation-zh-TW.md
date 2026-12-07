# GPhotos-MediaScanner 繁體中文安裝與使用指南

## 1. 功能簡介

**GPhotos-MediaScanner**（`patches-1.0.0.mpp`）是一個專為 **Google 相簿（`com.google.android.apps.photos` / `app.morphe.android.apps.photos`）** 開發的獨立本機媒體掃描器修補程式套件（`.mpp`，相容於 Morphe）。

在 **FYT L6315 UIS7862 Android 10 車機**、外接 USB 隨身碟／記憶卡、行車記錄器資料夾，或系統原生 `MediaStore` 資料庫損壞、空白、延遲更新的裝置上，Android 原生媒體掃描器經常無法索引本機與外接媒體，導致 Google 相簿無法顯示、分類或備份這些檔案。

本修補程式直接在 Google 相簿內部注入獨立的檔案系統與 SAF（Storage Access Framework）掃描引擎及 SQLite `MediaStore` 相容橋接層（`MediaStoreBridge`），使 Google 相簿能夠：
- **不依賴系統 `MediaStore`** 直接探索 `DCIM`、`Pictures`、`Movies`、車機外接 USB／SD 儲存空間與自訂資料夾中的相片與影片（支援 JPEG、PNG、WebP、HEIC/HEIF、GIF、BMP、DNG、AVIF、MP4、MOV、M4V、3GP、MKV、WebM、AVI）。
- **保持完整相容性**：與 [`rushiranpise/morphe-patches`](https://github.com/rushiranpise/morphe-patches) 的既有 Google 相簿修補程式（包含 **Fix DCIM folder classification**、**Enable DCIM folders backup control**、**GmsCore support**、**Spoof features**、**Change package name**、**AMOLED dark theme**）100% 零衝突共存。
- **實體車機實測通過雲端備份**：已在 **FYT L6315 UIS7862（Android 10 / API 29）** 實體車機搭配修補版 Google 相簿與 MicroG 驗證通過 **USB 外接儲存空間影片探索（PASS）** 與 **實際雲端備份 USB 影片至 Google 相簿（PASS）**。

---

## 2. 環境需求

1. **作業系統版本**：Android 10（API 29，含 FYT L6315 UIS7862 車機）至 Android 15+。
2. **Root 權限**：**不需要**。
3. **修補工具**：
   - Android 端：**Morphe Manager**（`v1.35.0` 或更新版本），或
   - 電腦端：**Morphe Patcher CLI / Gradle 工具鏈**。
4. **Google 帳號登入支援（免 Root 更名共存版 `app.morphe.android.apps.photos`）**：
   - **ReVanced / Morphe GmsCore（MicroG）**（`app.revanced.android.gms`，建議 `v7.2.1` 或更新版本）。
5. **儲存空間權限**：
   - **Android 10（API 29）**：僅需標準儲存空間權限（`READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE`），**不需要** `MANAGE_EXTERNAL_STORAGE`。
   - **Android 11–15+**：授予標準媒體／儲存權限；若系統 FUSE 隱藏未索引檔案，可選擇授予「所有檔案存取權（`MANAGE_EXTERNAL_STORAGE`）」或透過 SAF 授權目錄樹。

---

## 3. 安裝步驟（使用 Morphe Manager）

1. **訂閱自動更新來源（推薦）或手動下載檔案**：
   - **Morphe 自動更新訂閱網址**（貼入 **Morphe Manager** → **Settings** → **Patch Sources**）：
     ```text
     https://github.com/hmy0901/GPhotos-MediaScanner/releases/latest/download/patches-bundle.json
     ```
   - 或從 [GitHub Releases (`v1.1.0`)](https://github.com/hmy0901/GPhotos-MediaScanner/releases/tag/v1.1.0) 手動下載 `patches-1.1.0.mpp` 與 `SHA256SUMS-v1.1.0.txt`，並確認 SHA-256 一致：
     ```text
     0bee20cdd59fd048b206152e13dd171eb5344f27a3eb265bfde4d2b1f7436c1e  patches-1.1.0.mpp
     ```
   - 從合法管道準備 Google 相簿 APK（主要驗證基準版本：`7.92.0.977185651` / `7.92.x`，同時支援 `7.96.0.996044120`；`v1.1.0+` 不限版本鎖定）。本儲存庫不散佈專有 APK。
2. **確認修補程式來源**：
   - 開啟 **Morphe Manager**，確認已匯入上方自動更新訂閱網址或本機 `.mpp` 檔案（可同時匯入 `rushiranpise/morphe-patches`）。
3. **選擇目標 APK 與勾選修補項目**：
   - 選取 Google 相簿 APK（支援原始未修補的 `com.google.android.apps.photos` 或已修補的 `app.morphe.android.apps.photos`）。
   - 確認勾選：
     - `[v] Independent media scanner`（本修補程式，預設啟用）
     - 以及您需要的既有修補項目（如 `Fix DCIM folder classification`、`Enable DCIM folders backup control`、`GmsCore support`、`Spoof features`、`Change package name`）。
4. **執行修補並安裝**：
   - 點選「修補（Patch）」，完成後點選「安裝（Install）」。搭配更名共存版（`app.morphe.android.apps.photos`）時，不會覆蓋或影響原廠 `com.google.android.apps.photos` 與其資料。
5. **授予權限並開啟備份**：
   - 開啟修補後的 Google 相簿並允許儲存空間／相片與影片權限。
   - 透過 MicroG 登入 Google 帳號後，於備份設定中選擇要備份的裝置資料夾。

> **已知問題（`v1.0.0-beta.1`）**：變更備份資料夾設定並返回 Google 相簿主畫面後，應用程式可能會凍結無回應。**暫時排除方式**：從最近使用的應用程式列表移除 Google 相簿後重新開啟，即可恢復正常運作與雲端備份。（根本原因尚未確認，為保留實機已驗證的穩定基準版本，本版未更動此處。）

---

## 4. 進階設定與手動觸發掃描（適用於車機／ADB／自訂資料夾）

本修補程式於啟動或返回前景時會自動在背景執行非阻塞式增量掃描（預設每 45 秒自動檢查變更）。您也可以透過以下方式新增自訂掃描路徑或立即觸發重掃：

### 4.1. 透過設定檔新增自訂掃描目錄
在 `/sdcard/DCIM/.morphe_scanner_roots.txt` 建立純文字檔（每行一個絕對路徑），例如：
```text
/storage/usb0/DVR
/storage/sdcard1/DCIM/Dashcam
/storage/emulated/0/Download/Telegram
```

### 4.2. 透過 ADB 廣播指令控制掃描器
- **立即觸發快速增量掃描**：
  ```bash
  adb shell am broadcast -a app.morphe.gphotos.ACTION_RESCAN -p app.morphe.android.apps.photos
  ```
- **立即觸發完整中繼資料重新掃描**：
  ```bash
  adb shell am broadcast -a app.morphe.gphotos.ACTION_RESCAN -p app.morphe.android.apps.photos --ez full_scan true
  ```
- **動態新增自訂檔案系統掃描路徑**：
  ```bash
  adb shell am broadcast -a app.morphe.gphotos.ACTION_RESCAN -p app.morphe.android.apps.photos --es add_root "/storage/usb0/DCIM"
  ```
- **動態新增已授權的 SAF DocumentTree URI**：
  ```bash
  adb shell am broadcast -a app.morphe.gphotos.ACTION_RESCAN -p app.morphe.android.apps.photos --es add_saf_uri "content://com.android.externalstorage.documents/tree/primary%3ADCIM"
  ```
