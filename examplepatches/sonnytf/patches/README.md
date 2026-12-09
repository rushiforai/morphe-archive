# Sonny's Patches for Morphe

個人維護的 [Morphe](https://github.com/MorpheApp/) 補丁集，目前只包含兩個 App：

| App | 套件名稱 | 內容 |
|---|---|---|
| Facebook Lite | `com.facebook.lite` | 隱藏贊助貼文／Reels、影片下載、系統字型、雙擊快轉等，附設定頁（繁體中文／English） |
| Cube ACR (Samsung) | `com.catalinagroup.callrecorder.sgs` | 解鎖 Premium 功能 |

## 使用方式

1. 安裝 [Morphe Manager](https://github.com/MorpheApp/morphe-manager)。
2. 新增來源：`https://github.com/sonnytf/patches`（GitHub 倉庫）。
3. 選擇 App 與補丁後修補、安裝。

Facebook Lite 的補丁會在 App 長按圖示的選單中加入 **Morphe 設定**，可個別開關功能。

## 補丁清單

<!-- PATCHES_START -->
> **[v1.0.1](https://github.com/sonnytf/patches/releases/tag/v1.0.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**13 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Cube ACR (Samsung)**](PATCHES.md#cube-acr-samsung-comcatalinagroupcallrecordersgs) | 1 | `2.2.289-sgs` | [`com.catalinagroup.callrecorder.sgs`](https://play.google.com/store/apps/details?id=com.catalinagroup.callrecorder.sgs) |
| 2 | [**Facebook Lite**](PATCHES.md#facebook-lite-comfacebooklite) | 12 | `536.0.0.11.107` | [`com.facebook.lite`](https://play.google.com/store/apps/details?id=com.facebook.lite) |
<!-- PATCHES_END -->

## 來源與致謝

本倉庫基於官方範本 [MorpheApp/morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) 建立，收錄以下補丁：

- Cube ACR (Samsung)：自行新增。
- Facebook Lite：源自 [BlazeFTL/FaceBook-Lite-Morphe](https://github.com/BlazeFTL/FaceBook-Lite-Morphe)（上游 [ToThangGTVT/morphe-fb-lite](https://github.com/ToThangGTVT/morphe-fb-lite)），語系精簡為繁體中文與英文，並加入動態消息過濾與設定頁調整。

感謝 [Morphe](https://github.com/MorpheApp/) 與上述作者。

## 免責聲明

本專案僅供學習與研究。補丁會修改第三方 App，可能違反其服務條款，使用風險自負；若您是權利人並認為侵權，請開 issue，相關補丁將儘速移除。請支援正版訂閱。

## 授權

GPLv3，見 [LICENSE](LICENSE) 與 [NOTICE](NOTICE)。
