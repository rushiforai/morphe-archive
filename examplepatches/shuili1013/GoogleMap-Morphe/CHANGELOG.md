# 變更紀錄 / Changelog

## 2.1.0（2027-01-02）

更新後請在 Pamogug 按「重新修補」，再安裝一次地圖，才會有新功能。

**新增**

- 語音提醒：講出距離、速限和目前車速。提示方式可以選提示音、語音或兩者。
- 巡航：沒有設定目的地也會提醒前方的執法點。手機和 Android Auto 分開設定，預設關閉。
- 大型重型機車會避開國道和已收錄的快速公路禁行路段，並用通知告訴你差多少時間和距離（實驗功能）。
- App 裡的執法點地圖，以及回報缺少、已移除或有誤的執法點。也可以開啟「行車中回報」，從 Google 地圖的選單回報。
- 更新 Pamogug 後，如果地圖還是用舊版修補的，會用通知和首頁卡片提醒重新修補。
- 可以改用官方的 MicroG-RE 8，不必先移除舊的 MicroG。

**變更**

- 導航路線走高架時，不再提醒下方平面道路的執法點。
- 測速照相和附近路口的科技執法分開提醒，不再合成一個。

**Added**

- Voice alerts with the distance, the speed limit and your speed. Choose tones, voice or both.
- Cruise mode: alerts for what is ahead without a destination. Set separately for the phone and Android Auto, off by default.
- Large motorcycles are led round freeways and the closed sections of expressways on record, and a notification says how much time and distance that changes (experimental).
- A map of the enforcement points in the app, and reports of points that are missing, removed or wrong. With "Reports while driving" on, also from the menu of Google Maps.
- After an update of Pamogug, a notification and a card on the home page remind you to patch Maps again if it still has the patches of the old version.
- The official MicroG-RE 8 can be used, without removing an older MicroG first.

**Changed**

- While the route runs on an elevated road, there are no more alerts for the enforcement points on the street below.
- A speed camera and the technology enforcement at a junction nearby give alerts of their own, no longer joined into one.

After updating, tap "Patch again" in Pamogug and install Maps once more to get the new features.

## 2.0.3（2026-12-30）

**變更**

- Pamogug 的套件名稱從 `tw.pamogug.manager` 改成 `tw.pamogug.app`。舊名稱被 Google Play Protect 標記為有害 App，2.0.2 和更早的 2.0 版都會被擋下。
- 因為名稱不同，Android 會把它當成另一個 App，不會蓋過舊版。請先在舊版備份簽署金鑰，在新版匯入，再重新修補一次地圖；設定也要重新選一次。完成後才移除舊版。
- 「檢查更新」只告訴你有沒有新版，並打開 GitHub 的下載頁，不再自己下載和安裝。

**Changed**

- The package name of Pamogug is now `tw.pamogug.app` instead of `tw.pamogug.manager`. Google Play Protect has flagged the old name as a harmful app and blocks 2.0.2 and the earlier 2.0 versions.
- Because of the new name, Android treats it as a different app and does not replace the old one. Back up the signing key in the old app, import it in the new one and patch Maps once more; the settings have to be chosen again too. Remove the old app only after that.
- "Check for updates" only tells whether there is a new version and opens its download page on GitHub. It no longer downloads and installs by itself.

## 2.0.2（2026-12-30）

**新增**

- 首頁的「檢查更新」：從 GitHub 下載最新版的 Pamogug，核對檔案和簽章後交給 Android 安裝。只有按下時才會連線。

**Added**

- "Check for updates" on the home page: downloads the newest Pamogug from GitHub, checks the file and its signature, and hands it to Android to install. It only goes online when tapped.

## 2.0.1（2026-12-28）

**修正**

- 車機上沒有接近相機時，車速會在圓圈的正中間，不再偏上。
- 接近相機又超速時，車機不再先閃出 Google 的速限牌。
- 提示卡的速限不會斷在兩行。
- 更正 4 處高雄的執法點，包含位置、方向或速限。
- 補上官方公告裡原本漏掉的慢車道速限，共 22 點，提示卡會寫「速限 60／慢車道 40」。

**新增**

- 官方名單沒有、經確認的執法點，來源標示為「網友回報」。目前有 1 點。

**Fixed**

- With no camera near, the speed on the car screen stands in the middle of its circle, no longer too high.
- Google's own speed limit sign no longer flashes up on the car screen when a camera comes up while you are over the limit.
- Limits on the cards are no longer split between two lines.
- Four enforcement points in Kaohsiung corrected: position, direction or speed limit.
- Limits of the slow lane, which had been left out of the official notices' data, added at 22 points. The card then says "60 / slow lane 40".

**Added**

- Confirmed enforcement points that no official list has, with "Reported by users" as their source. There is 1 so far.

## 2.0.0（2026-12-27）

**新增**

- Pamogug App（`tw.pamogug.manager`）：檢查、修補、簽署、安裝、檢查安裝來源、下載 MicroG、備份與匯入金鑰。
- 普通重型機車與大型重型機車的設定。大型重型機車是實驗功能。
- 測速照相、科技執法、區間測速的圖示、提示卡、距離、速限、平均車速與提示音，手機與車機都有。區間的路段有自己的顏色，起點與終點有標籤。
- 執法點資料由 Pamogug 提供，地圖自動取用，更新資料不必重新修補。Pamogug 還不會自己下載新資料。
- 分辨高架與平面道路的相機與區間。
- 開啟 `maps.app.goo.gl` 短網址，以及分享選單的「在地圖開啟」。
- 同時支援 MicroG 的兩種套件名稱（`app.revanced`、`app.morphe`）。

**變更**

- 改為支援 Google 地圖 `26.49.01.1032234246`，不再支援 26.44。
- 不再需要 Morphe Manager 與 KingInstaller。

**修正**

- 車機上的清單可以捲動（取自 DutchPharaoh 的分支）。
- Google 從遠端關掉車機的時速表時，車速、距離與平均車速仍會顯示。只在模擬器上測過。

**Added**

- The Pamogug app (`tw.pamogug.manager`): checks, patches, signs and installs, checks the install source, downloads MicroG, backs up and imports the key.
- A setting for ordinary and large motorcycles. The large one is experimental.
- Icons, cards, distance, limit, average speed and tones for speed cameras, technology enforcement and average-speed zones, on the phone and the car screen. The road of a zone has its own colour, and its start and end have labels.
- The enforcement points come from Pamogug and Maps takes them by itself, so new data needs no new patching. Pamogug does not download new data by itself yet.
- Telling cameras and zones on elevated roads from those on the street below.
- Opening `maps.app.goo.gl` short links, and "Open in Maps" in the share menu.
- Support for both package names of MicroG (`app.revanced`, `app.morphe`).

**Changed**

- Now for Google Maps `26.49.01.1032234246`. 26.44 is no longer supported.
- Morphe Manager and KingInstaller are no longer needed.

**Fixed**

- Lists on the car screen scroll (taken from DutchPharaoh's fork).
- Speed, distance and average speed stay on the car screen when Google turns its speedometer off remotely. Only tested on an emulator.

## 1.0.3（2026-11-14）

- 新增 `Android Auto template-only app`，並說明能在實體車機使用的安裝方式。
- Added `Android Auto template-only app` and documented the way of installing that works on a real car screen.

## 1.0.1（2026-11-08）

- 專案改名，修補內容與 1.0.0 相同。
- Renamed the project. Same patches as 1.0.0.

## 1.0.0（2026-11-08）

- 第一個正式版，支援 Google 地圖 `26.44.06.1006895251`。所需的 Dutch App Patches 修補都合在同一個檔案。
- First regular release, for Google Maps `26.44.06.1006895251`. One file with the required patches from Dutch App Patches.

## 0.1.0-dev 到 0.5.0（2026-11-07 至 2026-11-08）

- 測試版，見 [Releases](https://github.com/shuili1013/Pamogug/releases)。
- Test versions, see [Releases](https://github.com/shuili1013/Pamogug/releases).
