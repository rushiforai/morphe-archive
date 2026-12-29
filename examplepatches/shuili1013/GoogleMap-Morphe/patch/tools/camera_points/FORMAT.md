# 執法點統一格式，1.3 版

檔案是 `points.json`（UTF-8）。由 `build.py` 從 `cameras.csv`、`directions.csv`、`points.csv` 產生，那三個檔案不會被改動。

    python -I -X utf8 patch/tools/camera_points/build.py <輸出資料夾>
    python -X utf8 patch/tools/camera_points/test_camera_points.py

## 版本和以後加欄位的規則

- `version` 是大版本，`minor` 是小版本。**以後只加欄位、只加新的值，不改名、不刪除、不改意思**，每次把 `minor` 加 1。
- 讀的程式：`format` 和 `version` 對就讀，不管 `minor`。不認得的欄位略過；不認得的 `kind` 只略過那一點；其他欄位出現不認得的值當成不明。不能因為一點有問題就整份失敗。
- 真的非改意思不可才加 `version`，而且要另外用新檔名發布，舊檔繼續提供。
- 不知道就是 `null`、空陣列或 `unknown`，不能填猜的值。

## 最外層

| 欄位 | 內容 |
|---|---|
| `format`、`version`、`minor` | `"tw-enforcement-points"`、`1`、`3` |
| `generated` | 產生日期 |
| `sources` | 資料集編號 → `agency`、`title`、`updated`（來源寫的更新日，可為 null）、`fetched`（下載日）、`url`、`licence`（`OGDL-Taiwan-1.0`，或網站自己的授權，用中文寫） |
| `points` | 所有的點 |

## 一個點

| 欄位 | 內容 |
|---|---|
| `id` | 固定編號。官方的是 `tw-` 加 8 個字；網友回報的是 `c-` 加 8 個字（1.3 開始使用）；以後使用者自己的用 `my-` |
| `layer` | 1.3 加的，可以沒有。`community` 是只有網友回報、不在任何官方名單的點。沒有就是官方的點 |
| `kind` | `speed` 只測速、`enforcement` 有其他項目（可能也測速）、`zone` 區間測速（每個行車方向各一點） |
| `items` | `speed` `average` `red` `pedestrian` `wrongway` `lane` `turn` `ban` `box` `sidewalk` `belt` `junction`（來源沒寫項目） |
| `lat`、`lng` | WGS84，或 null。區間是資料裡知道的那一個位置，不一定是起點 |
| `position` | `published` 照公布的、`swapped` 經緯度對調過、`minutes_and_seconds` 由度分秒寫法換算、`junction` 路口的位置（1.1 加的：公告只寫兩條路，或公布的座標離路口超過 20 公尺；不是相機本身的位置）、`km_posts` 由國道百公尺里程樁推算（1.2 加的）、`approximate` 有人看過、但不是桿子的準確位置（1.3 加的，`accuracy` 寫可能差多少）、`unknown` |
| `accuracy` | 1.3 加的，可以沒有。位置可能差幾公尺，只有 `approximate` 才寫 |
| `dir.way` | `one` 單向、`both` 雙向、`unknown` 來源沒說 |
| `dir.to` | **被拍的車流往哪個方向開**，度，北是 0。單向一個值，雙向兩個值，不知道是 `[]`。`one` 加 `[]` 是「單向但不知道哪一邊」 |
| `dir.width` | 兩側各容許幾度；沒有 `to` 就是 null |
| `dir.how` | 怎麼知道的：`text` 來源文字、`km_posts` 里程推算、`destination` 由「往某地」推算、`local_list` 依縣市資料、`ends` 起終點方位 |
| `limit` | 公里／小時，或 null。快慢車道速限不同時是快車道的 |
| `limit_slow` | 1.3 加的，可以沒有。慢車道的速限，只有來源把快慢車道分開寫才有。依車種（大車、砂石車）或依方向不同的速限不寫在這裡 |
| `lane` | 1.3 加的，可以沒有。只拍其中一種車道時才有：`fast` 快車道、`slow` 慢車道，這時 `limit` 就是慢車道的速限，沒有 `limit_slow`。沒有就是不知道或都拍 |
| `road` | `name` 來源寫的路名、`ref` 編號：`N1` 國道、`T61` 省道、`C182` 縣市道；街道是 null。說不準是哪條路時整個是 null。以後可加 `en` |
| `level` | `surface`、`elevated`、`unknown`。只有地址明寫高架、高架下、平面才填；在快速道路上不等於高架 |
| `county`、`town` | 縣市、鄉鎮市區。國道警察局沒寫縣市，記成 `國道`，不推算 |
| `address` | 來源寫的地址（合併時用警政署的） |
| `sources` | 資料集編號，合併的兩邊都留 |
| `updated` | 各來源中最新的更新日，都沒寫就是 null |
| `status` | `official`；`maybe_removed` 官方新公告已經沒有，或有人說不在了，**照樣提醒**；`pending` 待確認，**不提醒**；`confirmed` 網友回報而且確認過（1.3 開始使用），照樣提醒 |
| `active` | 1.2 加的，可以沒有。現在沒有在取締的才有：`from` 是開始取締的日期（`2027-04-01`），或 `suspended: true` 是暫停使用、沒有公布恢復日期。`problems` 裡同時有 `not_active` 說明。沒有這個欄位，或日期已經到了，就是正在取締；不認得它的程式照 `status` 處理，頂多提早提醒 |
| `corrected` | 1.2 加的，可以沒有。陣列，列出哪些欄位（`limit`、`items`、`position`、`zone`，1.3 加 `dir`）採用了較新的公告或網友回報，因此和 `records` 裡較舊的列不同。要從 `records` 自己推算的程式，這幾個欄位要以點上的值為準 |
| `problems` | 每個有 `code`，可有 `note` 說明、`with` 另一點的編號 |
| `records` | 來源每一列的原樣（每個欄位都在），`list` 是 `npa` 或 `local`（另有 `county`、`earlier`，1.3 加 `community`），`limit_slow` 是同一列的慢車道速限，`better` 是 `directions.csv` 的那一列。舊的三個 CSV 可以由此完整還原 |

### 區間的 `zone`

| 欄位 | 內容 |
|---|---|
| `start`、`end` | `[緯度, 經度]` 或 null |
| `length`、`length_how` | 公尺；`km_posts` 起訖里程相減，`official` 警察局公布的偵測距離 |
| `km`、`km_rises` | 起訖里程 `[小, 大]`；這個方向里程是遞增、遞減或不明（null） |
| `known` | 這條路上已知的位置 `[緯度, 經度, 離起點幾公尺]`，可以是負的或超過長度。地圖用它判斷路線是不是走這條路 |
| `ends_checked` | 長度和兩端直線距離是否相符 |
| `line`、`line_how` | 沿路的線 `[[緯度, 經度], …]` 和來源。目前全部是 null，兩端之間只能畫直線示意 |
| `why` | 起終點都判斷不出來的原因；null 表示至少知道一端 |

### `problems` 的 `code`

`no_position` `county_mismatch` `km_mismatch` `shared_position` `position_corrected` `sources_disagree` `maybe_same` `zone_length_odd` `zone_open` `no_heading` `no_limit` `delisted` `unconfirmed`；1.2 加 `not_active`（還沒開始或暫停）和 `remark`（公告裡的其他說明）

## 官方名單以外的點

`extras.py` 比對警政署的兩份檔案、縣市警察局目前的名單和新北市的公告，寫成 `extras.json`；`seen.json` 是人工標定位置的點。`records` 的 `list` 另有 `county`（縣市名單）和 `earlier`（警政署查詢網頁的匯出檔）。

## 沒有座標的公告

縣市警察局有些名單只有 PDF。每份公告抄成 `announced/<名稱>.json`（格式寫在 `announced.py` 開頭），再執行：

    python -I -X utf8 patch/tools/camera_points/announced.py <下載資料夾>

結果寫到 `announced.json`，`build.py` 會讀。`junctions.py` 用內政部國土測繪中心的「交叉路口」查兩條路在哪裡相交，任何縣市都能用，也可以單獨查或測準確度：

    python -I -X utf8 patch/tools/camera_points/junctions.py <下載資料夾> 新北市 板橋區 民族路與館前東路口
    python -I -X utf8 patch/tools/camera_points/junctions.py <下載資料夾> --test <有 county,town,place,lat,lng 的 csv>

- 只有行政區裡找得到兩條路、只在一處相交，而且 OpenStreetMap 也在 50 公尺內相交，才用。公告沒有座標時，兩條路還不能在 3 公里內另外再相交一次：國土測繪中心對兩個路名只給一個路口，舊路和外環道常相交兩次。OpenStreetMap 只回答是或不是，座標不取自它。
- 公布的座標離路口 20 公尺內照用；20 到 200 公尺改用路口（App 只提示離路線 20 公尺內的點），`position_corrected` 寫差多少，原座標留在 `records`；超過 200 公尺而且兩條路沒有在公布的位置相交，就當成不知道。
- 不知道的列在 `announced.json` 的 `unresolved`，不放進 `points.json`，也不猜。
- `records` 的 `list` 是 `county`，`items` 是公告寫的取締項目，`section`、`no` 是公告的哪一段第幾列；公告沒有座標時 `Longitude`、`Latitude` 是空的。同一路口在公告裡出現兩次時是一點兩筆 `records`。
- 只取締停車的不收。同一路口已經有的測速照相是另一支設備，不合併；取締項目也相同、60 公尺內、地址相像的，兩邊都標 `maybe_same`。

- 公告自己有座標時（臺南市、國道的 AI 偵測）寫在每一列的 `lat`、`lng`，用同一套規則檢查；國道的里程用 `kilometres.py` 查高速公路局的里程樁。
- `status` 寫 `pending` 的列，沒有位置也會成為一點（`lat`、`lng` 是 null），不提醒也不畫。

## 較新公告的更正

`corrections.json` 是人核對過的更正：各縣市較新的公告和我們的點不一樣的地方。`build.py` 用 `of`（原來那一列的名單、經度、緯度、地址）和 `to`（方向）找到點，改 `limit`、`items`、`status`、`active`、`at`、`zone`，加上 `notes`，並把較新的那一列加進 `records`；舊的列原樣留著，所以舊的值不會不見。`id` 只是給人看的。資料更新後找不到對象的更正會在執行時列出來，不會影響別的點。

- 不再公告的標 `maybe_removed`（照樣提醒）；本來就是 `pending` 的不改狀態，只加說明。
- 位置只在另一個獨立來源能判定誰對誰錯時才改。更正後和另一筆站在一起的，兩筆都留著並標 `maybe_same`。
- 方向不同的只加說明，沒有改。

- 可以改的還有方向 `dir`、只拍哪個車道 `lane`、位置誤差 `accuracy`（1.3）。
- `joins` 寫明兩筆官方資料其實是同一支桿子（`id` 是被併入的點，`of` 是它的那一列）。兩邊的 `records` 都留在同一點，被併入的編號在 `ids.json` 記 `gone` 和 `into`，以後重建不會再出現。
- 依網友回報更正的，`sources` 多一個 `community`，`records` 多一列 `list: "community"`，和官方不同的地方寫在 `problems`。

## 網友回報

`community.json` 收官方名單沒有的點：地點、方向、速限、項目、回報日期、看到什麼、位置多準。寫法和檢查在 `community.py`，不寫回報人的名字。`python -I -X utf8 community.py` 會印出一個新的 `c-` 編號，寫進回報後就不再變。

- 這些點是 `layer: "community"`，來源只有 `community`，不和官方的點合併，也不改變別的點。
- 官方名單之後若收錄了同一支，要人工決定，不會自動合併。

## 怎麼合併

只合併警政署一列和縣市一列，而且要方向相同、速限相同（或一邊沒寫）、雙方都沒有第二個對象，再加上下面其中一種：

- 都會測速，相距 5 公尺內、地址大致相同；或 30 公尺內、地址很像。
- 縣市那邊沒寫測速，但相距 5 公尺內而且地址相同。

其他像的都列在 `doubtful.csv`，不合併。區間照 App 裡 `SpeedZones.java` 的規則把兩份資料的同一區間合在一起。

## 固定編號

App 原本的編號（`speed:緯度,經度,方向`）不能當固定編號：座標差 1 公尺、來源改寫方向，編號就變；同一地點在兩份資料裡是兩個編號；同一位置有兩支時還跟列的順序有關。

新編號第一次由內容算出，之後記在 `ids.json`。更新資料時依位置、方向、地址、里程、速限找回同一點，所以小幅移動、改寫地址、換順序都不會變。**`ids.json` 要一直留著**，弄丟了編號會部分改變。消失的點留下 `gone` 日期，編號不再給別人用，回來時拿回原編號；併入別點時記 `into`。最新的一份就在這個資料夾：產生資料前先複製到輸出資料夾，產生後再複製回來，和其他修改一起提交。

## 已知的限制

- 依車種不同的速限（例如大車、砂石車較低）和依方向不同的速限只在 `records` 裡，沒有欄位。
- `points.csv` 的方向 -1 沒有分「雙向」和「不明」，所以一律當不明。要分清楚，得讓 `tech_enforcement.py` 多留一欄原文。
- 沿路的線：可以用 OpenStreetMap 的道路，但它是 ODbL，混進這份檔案後整份資料庫可能都要用 ODbL 釋出，還要標示來源。建議要用就放在另一個檔案，用編號對應。目前沒有使用。

## 給手機的檔案（`official.points`、`community.points`）

`phone.py` 由 `points.json` 產生，更新資料後再跑一次即可；點沒有變時檔案也不變。

    python -I -X utf8 patch/tools/camera_points/phone.py <points.json 所在資料夾>

每個圖層一個檔案：官方的點在 `official.points`，網友回報的在 `community.points`（1.3）。分開是因為 2.0.0 只認得官方的檔案，把兩種放在一起，它會把網友回報的說成警政署的。

寫出 `patch/patches/src/main/resources/tw_points/` 的這兩個檔案（修補進 Maps，也打包進 Pamogug，兩邊同一份），以及資料夾裡的 `phone/`：同樣兩個檔案和 `latest.json`（只說 `official.points`）。

內容是 gzip 壓縮的 JSON，欄位名稱和上面相同，只留手機用得到的，另外多了：

| 欄位 | 說明 |
|---|---|
| `layer` | 圖層。`official` 或 `community`；`mine` 保留給使用者自己的點 |
| 點的 `reported` | 1.3 加的。`true` 是官方的點，但有網友回報的更正，標示來源用 |
| `made` | 產生時間（UTC），比較兩份檔案哪一份新 |
| `unplaced` | 警政署名單裡座標錯誤、不知道實際位置的列 |
| 點的 `lists` | `npa`、`local` 各自說那裡取締什麼（`items`）；拍攝方向和這個點不同時另有 `to`、`width`。App 裡兩份名單各有開關，所以要分開 |
| 點的 `rows` | 這個點在警政署名單裡的列，每列兩個代碼：〔經度、緯度、方向、速限、地址〕和〔經度、緯度、方向〕的 SHA-256 前 10 碼。地圖自己下載到較新的名單時，用它看哪一列變了 |
| `corrected`、`active` | 和上面相同。`corrected` 的欄位已經用點上的新值。`active.from` 之前和 `suspended` 的點，地圖和 Pamogug 都當成沒有；日期到了，依手機的日期自動出現，不用換資料 |
| `county` | 有縣市警察局自己公布的列，標示來源用 |
| `zone.road`、`zone.poles` | 區間的路名，以及沿線每一支設備 |

沒有座標的點不放。閱讀端遇到不認識的欄位、圖層、`kind` 一律略過，只有 `version` 不同才整份不用。地圖只提示 `status` 為 `official`、`confirmed`、`maybe_removed` 的點；`pending` 和不認識的狀態不提示也不畫。

Pamogug 以 `content://tw.pamogug.manager.settings/v1/points` 提供（每個圖層一列：版本、時間、雜湊值、大小、數量），檔案本身在 `/v1/points/official` 和 `/v1/points/community`，見 `manager/core` 的 `PointsContract`。
