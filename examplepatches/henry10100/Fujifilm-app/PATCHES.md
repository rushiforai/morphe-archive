# Patches

> Generated from `patches-list.json` — **v1.7.126** (`main`) · **16 patches** across **4 apps** · back to [README](README.md)

---

## Xerox Service (com.xerox.service)

| Patch | Details |
|---|---|
| **Auto Refresh Tasks On Login** | 登入進入主畫面後於 TaskFragment 自動觸發一次更新行程 |
| **Custom Resource Overlay** | 覆蓋自訂圖示並以 DOM 修改色碼與版面，支援系統深／淺色自動切換、自訂手機內 App 圖示<br><sub>Options: 自訂 App 圖示路徑</sub> |
| **Debrief Back Button** | 在日報作業畫面左上角顯示返回箭頭，點箭頭或按手機返回鍵皆直接回到行程管理詳情頁 |
| **Debug Debrief Entry** | 除錯用：顯示「單筆」按鈕，並繞過前置檢查直接進入日報作業、保養卡、備品 (Spare) 與抄錶 (Meter) 畫面<br><sub>Options: 顯示「單筆」按鈕, 啟用日報作業除錯, 啟用保養卡除錯, +3 more</sub> |
| **Direct Login Bypass** | 停用強制跳轉行動入口與提示 Toast，改為在登入頁直接輸入工號即可進入主畫面 |
| **MainActivity Logout Button** | 在 MainActivity「行程管理」標題列最右側加入「登出」按鈕，點擊後彈出確認視窗並清除登入狀態返回登入頁 |
| **Meter Error AlertDialog** | 將抄錶檢核失敗的 Toast 改為可完整顯示多行的 AlertDialog |
| **Notice Large Dark Mode** | 修正大型零件通知列表 (NotificationsFragment$ListAdapter) 深／淺色字色並移除客戶名稱前多餘冒號 |
| **Task List Dark Mode** | 修正工單列表 (TaskFragment$ListAdapter) 在深色模式下寫死淺灰底色與低對比深藍字的問題 |

---

## 台灣富士軟片資訊 (com.xerox.mobility.portal)

| Patch | Details |
|---|---|
| **Portal Custom Desc &amp; Icon** | 修改側邊欄 App 描述文字與 04.技術服務APP 列表圖示 |
| **Portal Dark Mode &amp; Autofill** | 為台灣富士軟片資訊 App 加上深淺色模式與密碼管理器自動填入/儲存支援 |

---

## 台灣富士軟片資訊保養卡 (com.fujifilm.machineCard)

| Patch | Details |
|---|---|
| **Bypass Launch Security Check** | 略過重簽後查詢 Portal 觸發的 SecurityException 彈窗，直接依 taskNo 進入主畫面 |
| **Support Dark Mode** | 為保養卡 App 加上深淺色模式支援 |
| **Unsigned Send Button Hint** | 未簽名時點擊灰色的送出資料按鈕會跳出提示 |

---

## 員工資料查詢 (com.xerox.mobility.employee)

| Patch | Details |
|---|---|
| **Bypass Login Check** | 跳過員工資料查詢 App 的 Portal 登入檢查 |
| **Support Dark Mode** | 為員工資料查詢 App 加上深淺色模式支援並保留切換時的查詢結果 |

---
