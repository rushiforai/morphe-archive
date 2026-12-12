## 2.1.3 (2026-12-11)

### 🐛 Bug Fixes

* **Gboard:** 自訂 emoji 字型的診斷改成寫到手機「下載」資料夾的文字檔（`gboard-emoji-*.txt`），手機擋掉提示時也看得到
* patches-bundle.json 的建立時間改用實際的 UTC 時間

## 2.1.2 (2026-12-11)

### 🐛 Bug Fixes

* **Gboard:** 自訂 emoji 字型沒生效時好查原因：每次 Gboard 啟動後第一次畫 emoji，會跳出提示，說字型有沒有載入、😀 實際用了哪個字型檔
* **Gboard:** 還沒有 EmojiView 時改從應用程式取得 Context；複製出來的字型檔加上 .ttf 副檔名

## 2.1.1 (2026-12-11)

### 🐛 Bug Fixes

* **Gboard、LINE:** 字型選項旁邊多了「選取檔案」按鈕，可以直接從內部儲存空間或「下載」資料夾選字型，不用手打路徑

## 2.1.0 (2026-12-11)

### ✨ New Features

* **Gboard:** 新增「Custom emoji font」：表情符號面板改用你指定的 emoji 字型檔（例如轉成 Android 格式的 Apple 樣式 emoji）。
  修補時檢查字型要有 CBDT 或 COLR 表；Apple 原本的 sbix 字型會被擋下並說明原因。支援 Gboard 18.8.3.1022711984，可和 GboardWu 一起套用。

## 2.0.2 (2026-12-05)

### ✨ New Features

* **Spotify:** 保持單曲循環在「根據你有興趣的…」這類自動推薦裡也有效：Spotify 在那裡鎖住了循環按鈕（原因 autoplay），
  改成歌快播完時跳回開頭重播，來不及的話退回上一首。其他原因的鎖不處理，狀態列會寫出原因。

## 2.0.1 (2026-12-04)

### 🐛 Bug Fixes

* 2.0.0 上傳成電腦版 Morphe 用的格式（沒有 classes.dex），Morphe Manager 讀到 0 個修補；重新編成手機用的修補包

## 2.0.0 (2026-12-04)

### ✨ New Features

* 合併成一個來源：LINE 自訂字型＋Spotify（Spicetify Android patches 1.3.0）
* **Spotify:** 新增 Spicetify 擴充功能「保持單曲循環」：換歌後自動開回單曲循環；
  Spotify 剛換歌又把循環關掉時會重送（最多兩次）；設定頁顯示目前狀態和最後的問題

## 1.0.0 (2026-10-09)

### ✨ New Features

* **LINE:** add custom font patch ([04384b6](https://github.com/jaydenluuuu-sys/line-font-patches/commit/04384b6554a6ef575a0741f666f3d177f80cc666))

## 1.0.0-dev.1 (2026-10-09)

### ✨ New Features

* **LINE:** add custom font patch ([04384b6](https://github.com/jaydenluuuu-sys/line-font-patches/commit/04384b6554a6ef575a0741f666f3d177f80cc666))
