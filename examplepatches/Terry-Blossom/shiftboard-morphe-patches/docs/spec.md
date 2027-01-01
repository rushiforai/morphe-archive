# シフトボード CSV エクスポート Morphe パッチ 仕様書

- リポジトリ: `Terry-Blossom/shiftboard-morphe-patches`
- 対象アプリ: シフトボード（`jp.co.recruit.shiftboard` / Recruit Co., Ltd.）
- 検証済み対象バージョン:
  - **6.4.1**（versionCode `60401`、minSdk 32、targetSdk 36）— 2026-12-29 追加（ユーザー提供 APK）
  - **5.96.0**（versionCode `59600`、minSdk 28、targetSdk 35）— 2026-12-29 検証（apk.gold ミラー）
- 作成日: 2026-12-29 / 更新日: 2026-12-31

---

## 1. 背景と目的

シフトボードに保存されている「これまでのシフト」を CSV として書き出し、
Excel や Google スプレッドシートで集計・給与計算・確定申告などに使えるようにする。

Morphe（旧 ReVanced 系のパッチ適用基盤）のパッチとして、APK 本体を再配布せず
ユーザー端末上のアプリに機能を追加する。

## 2. スコープ

| 区分 | 内容 |
|---|---|
| In | 設定画面に CSV エクスポート行を追加。端末内 DB（`TS_SHIFT_DATA`）のシフトを CSV 出力し、同じタイムスタンプで勤務先マスタ（`shop.db` / `WorkPlace`）も勤務先 CSV として出力する。 |
| Out | ログイン・アカウント・API・通知・給与計算などの既存機能の変更。CSV のインポート。任意フォルダ選択（SAF）。 |
| 制約 | **既存ログインはそのまま使えること**（認証関連コード・画面・API には一切触れない）。APK 本体・秘密情報はリポジトリに含めない。 |

## 3. 対象 APK 情報

### 3.1 ユーザー提供 APK（6.4.1、正式な対象）

配置: `C:\Users\yotsu\Downloads\Mobile Devices\シフトボード.apk`（2026-12-29 23:48:32）

| 項目 | 値 |
|---|---|
| ファイル名 | `シフトボード.apk` |
| サイズ | 39,994,722 bytes |
| SHA-256 | `DCDCB1AB703281020C0FC172AFEAC334F756053035843D7012BBFF0510DE712B` |
| パッケージ / バージョン | `jp.co.recruit.shiftboard` / versionName `6.4.1` / versionCode `60401` |
| SDK | minSdk 32 / targetSdk 36 / compileSdk 36（platformBuildVersion 16） |
| 署名 | APK Signature Scheme v3 検証 OK。Signer: `CN=Recruit Holdings, OU=Recruit Jobs, O=Recruit Holdings, L=Chiyoda-ku, ST=Tokyo, C=JP` |
| 署名証明書 SHA-256 | `8a3ccf6956cea14c788a4878c5c6e335755fe912ab4397df59f2299dcc680262`（5.96.0 と同一） |
| split | **App Bundle の base APK のみ**。manifest に `requiredSplitTypes="base__abi,base__density"`。density/config split の drawable 25 件（`0x7f08002a` ほか）が resource table に欠落しており、**単体ではインストール不可**（`INSTALL_FAILED_MISSING_SPLIT`） |

### 3.2 参考: 5.96.0 APK（前回検証分）

| 項目 | 値 |
|---|---|
| ファイル名 | `jp.co.recruit.shiftboard-5.96.0.apk`（apk.gold ミラー） |
| サイズ | 42,373,951 bytes |
| SHA-256 | `B32A09C183C3DDCD35F9148B373A931483647E9900741188924D09E0CA352987` |
| パッケージ / バージョン | `jp.co.recruit.shiftboard` / versionName `5.96.0` / versionCode `59600` |
| SDK | minSdk 28 / targetSdk 35 |
| 署名 | 同上（Recruit Holdings、cert SHA-256 `8a3ccf69…0262`） |
| split | 同じく base のみ（`requiredSplitTypes="base__abi,base__density"`、drawable 25 件欠落） |

### 3.3 取得状況（参考、2026-12-29 時点）

| 取得元 | 結果 |
|---|---|
| Google Play | ページ閲覧のみ。APK の直接ダウンロードは不可。 |
| Uptodown | 最新掲載は **5.99.0**（XAPK）。ダウンロードは **Cloudflare Turnstile** で停止（突破せず）。6.4.1 の掲載なし。 |
| APKPure / APKCombo / Aptoide / Softonic / apkfab | bot 対策（Cloudflare 等）で 403 / チャレンジ。 |
| APKMirror | 掲載なし。 |
| apk.gold | 5.96.0（APK）と 5.84.0（APKS = split 同梱）を取得可。6.4.1 の掲載なし。 |

## 4. アプリ解析結果

### 4.1 画面構成

- `SplashActivity` → ログイン → メインタブ（シフト / 給与 / メッセージ / お知らせ / **設定**）
- 設定タブ実体: `jp.co.recruit.shiftboard.activity.setting.PrivateSettingActivity`
  - レイアウト: `res/layout/activity_private_setting.xml`（`FrameLayout#activity_private_setting_main` → `ScrollView` → 縦 `LinearLayout`）
  - 行: アカウント / 通知 / グループ / カレンダー / シフト通知 / RID 連携 / チュートリアル / お問い合わせ / Google Play / **ライセンス (`activity_private_setting_license_layout`、6.4.1 では `0x7f0a01d3`)** / ログアウト
  - 6.4.1 もレイアウト構造・リソース名は 5.96.0 と同一（ライセンス行の直後に divider View、その後にログアウト）。
  - 差分: `PrivateSettingActivity.onCreate` の修飾子が 5.96.0 の `protected` → 6.4.1 では **`public final`**。

### 4.2 データ保存（DB）

3 系統の SQLite + ContentProvider（いずれも非 export）。6.4.1 でも同一。

| DB | version | 主なテーブル | 役割 |
|---|---|---|---|
| `transactions.db` | 14 | `TS_SHIFT_DATA`, `TS_SHIFT_DATA_TEMP`, `TS_PINNED_SHIFT_DATA` | シフト本体 |
| `shop.db` | 3 | `WorkPlace`, `ShiftPattern` | 勤務先・シフトパターン |
| `master.db` | 7 | assets の SQL から生成 | マスタ |

ContentProvider authority: `jp.co.recruit.shiftboard.ds.transaction` / `...ds.shop` / `...ds.master`。

`TS_SHIFT_DATA` の主な列（CREATE TABLE は 6.4.1 でも同一）:

```
_id, CALENDAR_ID, SFT_ID, SFT_NAME, GROUP_ID, GROUP_NAME,
START_TIME, END_TIME, MEMO, SHOP_NAME, SFT_USER_ID,
CHANGE_REQ_ID, CHANGE_REQ_F, CHANGE_COMP_F, SRC_SFT_USER_ID, SRC_ACCOUNT_ID,
SRC_LAST_NAME, SRC_FIRST_NAME, COLUMN_SHFT_ADD_KIND,
SYNC_FLG, ENT_FLAG, UPDATE_TIME, SFT_BREAK_TIME, SFT_NIGHT_BREAK_TIME,
SFT_SALARY, SFT_HISTORY_NOT_OUTPUT, SFT_CREATE_DT_LONG, RECALC_F,
EDIT_BY_OUT_OF_RANGE, DAILY_SALARY, SALCTGRY, NIGHTSALARY,
NIGHTWORKSTART, NIGHTWORKEND, PAYDAY, COLUMN_PAYDAY_INDEX,
TRANSP, TRANSP_CALC_TYPE, PRESWORKTIME, ALLOWANCEKIND, ALLOWANCE,
SB_STORE_ID, SSP_STORE_ID, STATUS, INDIVIDUAL_SALARY,
START_TIME_AFTER_CHANGE, END_TIME_AFTER_CHANGE, CHANGE_NAME, CHANGE_NICK_NAME,
CHECKED_SHIFT_RECORD, LINK_CANCELLED_FLG, COPIED_FLAG, SB_DEL_FLG,
AIR_SHIFT_GROUP_NAME, EXPENSE_LIST, SHIFT_INSTRUCTION
```

- 日時は TEXT（`yyyy-MM-dd HH:mm:ss`、JST）。
- `START_TIME_AFTER_CHANGE` / `END_TIME_AFTER_CHANGE` がある場合は変更後の時刻として扱う。

### 4.3 STATUS コード

6.4.1 でも同じ値（"10"〜"17" 等）が使われていることを確認。

| code | 意味（CSV ラベル） |
|---|---|
| 00 | （NOTSET・エクスポート対象外） |
| 01 | 通常 |
| 02 | 単発 |
| 03 | カレンダー |
| 04–06 | 未提出（希望シフト・対象外） |
| 07–09 | 提出済み（希望シフト・対象外） |
| 10 | 確定 |
| 11 | 時間変更の申請中 |
| 12 | 交代の申請中 |
| 13 | 欠勤の申請中 |
| 14 | 時間変更依頼 |
| 15 | 出勤依頼 |
| 16 | 連携解除 |
| 17 | 確定休日 |

### 4.4 API

- ベース URL: `https://shiftboard.jp/`（`R.string.defines_sft_api_url`）。`/api/sft/...` へ POST（OkHttp）。
- 認証・同期まわりはパッチで一切変更しない（既存ログイン維持）。

## 5. 機能仕様（CSV エクスポート）

### 5.1 エントリポイント

- 設定画面（`PrivateSettingActivity`）の **「ライセンス」行の直下** に
  「**シフト履歴をCSVエクスポート**」行を追加する。
- 行のスタイルは「ライセンス」行の TextView から文字サイズ・文字色・フォントを複製し、
  押下時はテーマの `selectableItemBackground` を適用。
- タップするとバックグラウンドスレッドで CSV を生成・保存し、Toast で結果を表示する。

### 5.2 データソースと抽出条件

- `content://jp.co.recruit.shiftboard.ds.transaction/TS_SHIFT_DATA` を `ContentResolver.query` で読み取る。
- 並び順: `START_TIME ASC, _id ASC`
- 除外条件:
  - `SB_DEL_FLG = '1'`（削除済み）
  - `STATUS` が `00`（NOTSET）、`04`〜`09`（希望シフト）
- 時刻は `START_TIME_AFTER_CHANGE` → 空でなければ優先（`END_TIME_AFTER_CHANGE` も同様）。

### 5.3 CSV 仕様

- ヘッダー行あり、改行 CRLF、**UTF-8（BOM 付き）**
- ファイル名: `shiftboard_shifts_yyyyMMdd_HHmmss.csv`（同じ実行で 5.5 の `shiftboard_workplaces_yyyyMMdd_HHmmss.csv` も出力）
- 保存先:
  - Android 10 (API 29) 以上: MediaStore Downloads → `Downloads/ShiftBoard/`
  - Android 9 (API 28 未満は対象外。6.4.1 は minSdk 32 のため不要)
- 追加権限は不要。

| # | 列名 | 元データ | 備考 |
|---|---|---|---|
| 1 | 日付 | 開始日時 | `yyyy-MM-dd` |
| 2 | 開始 | 開始時刻 | `HH:mm` |
| 3 | 終了 | 終了時刻 | `HH:mm` |
| 4 | 休憩(分) | `SFT_BREAK_TIME` | |
| 5 | 深夜休憩(分) | `SFT_NIGHT_BREAK_TIME` | |
| 6 | 職場 | `SHOP_NAME` | |
| 7 | グループ | `GROUP_NAME` | |
| 8 | シフト名 | `SFT_NAME` | |
| 9 | ステータス | `STATUS` | 4.3 のラベルに変換 |
| 10 | 日給 | `DAILY_SALARY` | |
| 11 | 深夜手当 | `NIGHTSALARY` | |
| 12 | 交通費 | `TRANSP` | |
| 13 | 手当 | `ALLOWANCE` | |
| 14 | メモ | `MEMO` | |

- `,` `"` 改行を含む値は RFC 4180 に従い `"` で囲み、`"` は `""` にエスケープ。

### 5.4 メッセージ

- 実行中: `シフト履歴と勤務先をCSVに書き出しています…`
- 成功（2 ファイル保存）: `CSVを保存しました: シフト<N>件 / 勤務先<M>件（給与設定<K>件一致: メモリ<X>件/保存済み<Y>件・GroupDto読込<C>件/保存<D>件） (Downloads/ShiftBoard/)`
  - `K` は出力した勤務先のうち給与設定（時給・深夜割増率・交通費・締め日・グループ名のいずれか）が 1 つ以上入った行数。`X` はメモリ上の `GroupDto` 由来、`Y` は保存済みスナップショット由来（v1.0.4）。
  - `C` / `D` は最後にスナップショット処理が走ったとき `a0`／`h` から読んだ GroupDto 件数と保存した件数（v1.0.5）。処理が一度も走っていなければ `GroupDtoスナップショット未実行` と出る。
  - `shop.db` が空・失敗でメモリ／保存済みの勤務先から復元した場合は `勤務先<M>件（GroupDtoから復元）…`、シフト履歴から復元した場合は `勤務先<M>件（シフト履歴の職場名から復元）…` を給与設定の補足より前に付ける。
- シフト CSV は保存できたが勤務先 CSV を取得できなかった場合:
  `CSVを保存しました: シフト<N>件 / 勤務先CSVは取得できませんでした（<例外クラス名>: <メッセージ>）`
- 失敗（シフト CSV を出力できない）: `CSVエクスポートに失敗しました: <理由>`
  - 勤務先 CSV を保存できていれば件数、失敗していればその理由も同じトーストに含める。
- レイアウト取得に失敗した場合（他バージョン）は行を追加せず、アプリを落とさない。

### 5.5 勤務先 CSV（shiftboard_workplaces_yyyyMMdd_HHmmss.csv）

シフト CSV と同じタイムスタンプで、勤務先マスタを別ファイルとして同時に出力する。
インポート側は `OpenShiftBoard`（`CsvImport.kt` / `CsvFormat.SHIFTBOARD_WORKPLACES`）を想定する。

- ヘッダー行あり、改行 CRLF、**UTF-8（BOM 付き）**、`,` `"` 改行を含む値は RFC 4180 に従い `"` で囲み `"` は `""` にエスケープ。
- 勤務先テーブルが空のときはヘッダー行のみの CSV を出力し、トーストは「勤務先0件」と表示する。
- テーブル取得に失敗してもシフト CSV はそのまま保存し、クラッシュしない（失敗理由をトーストに含める）。

#### 5.5.1 データソース（実コードで確認した定義）

- ContentProvider: `jp.co.recruit.shiftboard.ds.shop`（`ShopContentProvider`。`UriMatcher.addURI` のパスは `WorkPlace.TABLE_NAME` = `"WorkPlace"`）
- URI: `content://jp.co.recruit.shiftboard.ds.shop/WorkPlace`
- DB: `shop.db`（version 3、`ShopContentProvider.e()` が `SQLiteOpenHelper(context, "shop.db", null, 3)` を返す）
- テーブル: `WorkPlace`（`jp.co.recruit.shiftboard.ds.shop.entity.WorkPlace`）
  - `createTableSchema()` が `createTableSyntax("WorkPlace")` に続けて定義する列:
    `work_place_id TEXT NOT NULL`, `color_id TEXT NOT NULL`, `status INTEGER NOT NULL`, `name TEXT`, `quit_flg TEXT`
    （＋基底クラス `t7/b` の `_id INTEGER PRIMARY KEY AUTOINCREMENT`。`getContentValues()` が `_id` を書き出す）
  - インデックス `work_place`（`work_place_id`）
  - `WorkPlace(GroupDto)` コンストラクタの割り当て:
    `workPlaceId = groupDto.groupId`, `colorId = groupDto.sftGroupColorKbn`, `status = parseInt(groupDto.groupType)`, `name = groupDto.shopNm`, `quitFlg = groupDto.quitFlg`
- 給与設定（時給・深夜割増率・交通費・締め日・グループ名）は `WorkPlace` テーブルには無い。
  アプリが API から取得した `jp.co.recruit.shiftboard.dto.ws.group.GroupDto` を
  `ShiftboardApplication` の静的フィールド（6.4.1 では `h`：`ArrayList<GroupDto>`）に保持しているため、
  エクスポート時にその List を要素クラス名で探し、public フィールド（無ければ getter）から読む。
  取得できない場合（未ロード・別バージョンで構造が異なる等）は該当列を空文字にする。

#### 5.5.2 列と取得元

| # | ヘッダー | 取得元 | 備考 |
|---|---|---|---|
| 1 | `shop_id` | `WorkPlace.work_place_id` | = `GroupDto.groupId` |
| 2 | `shop_name` | `WorkPlace.name` | = `GroupDto.shopNm` |
| 3 | `base_hourly_rate` | `GroupDto.salary`（`isSalaryHour()` が true のときのみ。`groupSalaryTermList` の現行 term があれば `termSalary` を優先） | 0 以上の整数。`"1200.0"` / `"1,200"` / 全角数字 / `"¥1,200"` / `"1200円"` は正規化して採用。日給区分や空欄・非整数は空文字 |
| 4 | `night_premium_percent` | `GroupDto.nightSalary` と `salary` から算出（現行 term があれば `termNightSalary`） | `nightSalary` は率ではなく深夜の賃金額（円）。`(night - salary) / salary * 100` を四捨五入した 0〜100 の整数（例: 時給1200・深夜時給1500 → 25）。差が 0 以下・算出不能は空文字。`salary` が無い場合のみ 0〜100 の値は率としてそのまま採用 |
| 5 | `transport_allowance` | `GroupDto.transp`（現行 term があれば `termTransp`） | 0 以上の整数。数値は同上の正規化。それ以外は空文字 |
| 6 | `pay_period_close_day` | `GroupDto.cutOffDate` | 1〜31 の整数。`"99"` は月末扱いとして 31 に寄せる。それ以外は空文字 |
| 7 | `color_argb` | （空欄） | `WorkPlace.color_id` は ARGB ではなくシフトボード独自のカラー区分コード（`GroupDto.sftGroupColorKbn`）のため出力しない |
| 8 | `group_name` | `GroupDto.groupNm` | 空なら空文字 |

- `GroupDto` は `work_place_id`（groupId）で結合し、見つからなければ `shop_name`（shopNm）でも照合する。
- 空文字は OpenShiftBoard 側で「更新時は既存値維持／新規作成時は既定値」として扱われる。
- 余剰列は追加しない（8 列固定）。`status` / `quit_flg` などの実 DB 固有列は出力対象外。

#### 5.5.3 取得手順（v1.0.5）

勤務先 CSV の行と給与設定は、次の優先順で読み込む。

1. **メモリ上の GroupDto（第 1 優先・現在のメモリ）**: 静的フィールド `ShiftboardApplication.h` の `ArrayList<GroupDto>` をスナップショットコピーしてから 1 件ずつ読み、`groupId` / `shopNm` / `groupNm` / `salary`（時給区分 `isSalaryHour()`＝`salCtgry` が空または `"01"` のときのみ）/ `nightSalary`（`salary` との比から深夜割増率を算出）/ `transp` / `cutOffDate` から勤務先行を作る。
   6.4.1 の `GroupDto` はこれらを public フィールドで持つ（`getGroupId` 等の getter は無い）ため、フィールドを優先し無ければ getter を読む。1 件読めなくても他の勤務先の処理は継続する。
   スナップショット保存時は `groupSalaryTermList` のうち期間開始日（`termSalaryStartDate`、yyyyMMdd）が現在より前の最初の term を `termSalary` / `termSalCtgry` / `termNightSalary` / `termTransp` について優先する（アプリ本体 `GroupDto.getDisplaySalary` 等と同じ解決順）。
2. **保存済みスナップショット（第 2 優先）**: `SharedPreferences`（`shiftboard_csv_export_prefs` / キー `workplace_settings`、JSON 配列）に保存された同じ 8 項目を同じ変換規則で読み、**1 に無い勤務先だけ**を補完する（同じ `shop_id`／`shop_name` の勤務先は 1 を優先し、マージする）。JSON が壊れていても例外にせず「無し」として次へ進む。
3. **ShopContentProvider（第 3 優先・shop.db / WorkPlace）**: `content://jp.co.recruit.shiftboard.ds.shop/WorkPlace` を `projection = null`・`sortOrder = null` で読み、`work_place_id` / `name` だけを `getColumnIndex` で取得する（6.4.1 の実カラムは `_id, work_place_id, color_id, status, name, quit_flg`。列欠落バージョンでも例外にしない）。
   行の並びは shop.db の順を先頭にし、1・2 に無い `WorkPlace` は `shop_id` / `shop_name` のみ（給与設定は空欄）で出力する。1・2 にしか無い勤務先は shop.db 行の後ろに追記する。給与設定は `shop_id`（`GroupDto.groupId`）→ `shop_name`（`shopNm`）の順で照合する。
4. **TS_SHIFT_DATA（第 4 優先）**: 1〜3 の勤務先が 1 件も無いときだけ、シフト履歴の `SHOP_NAME` / `GROUP_NAME` からユニークな組を抽出し、`shop_id` 空・`shop_name = SHOP_NAME`・`group_name = GROUP_NAME` の最低限の勤務先行を作る（削除済み・対象外ステータスは除外）。
5. 全経路 0 件で `shop.db` の取得自体は成功していた場合は、見出し行だけの CSV を「勤務先0件」として保存する。`shop.db` の取得に失敗しフォールバックでも 0 件のときだけ、例外クラス名とメッセージ全文を付けて失敗表示する。

#### 5.5.4 給与設定スナップショット（v1.0.4 → v1.0.5 で取得経路を修正）

6.4.1 の勤務先給与設定は DB に永続化されず、給与計算画面の API 成功時に `ShiftboardApplication.h`（または `SalaryCalculatorActivity.a0`）へ入るときだけメモリに存在する。このためアプリ再起動後や給与計算画面を開く前にエクスポートすると給与設定列が空になっていた。

**v1.0.4 の不具合**: フック先が `SalaryCalculatorActivity$c.onSuccess`（`api/sft/goal/targetFigureList/` の応答）だった。このリクエストはグループ一覧 API（`y6.j.onSuccess`）と並行で走り、`$c.onSuccess` が先に返ると `a0` はまだ null のため `h.addAll` がスキップされ、フック時点で `h` が空のままだった。実端末の v1.0.4 出力で勤務先 8 件の給与列がすべて空だったのはこのため。

**v1.0.5 のフック位置（主）**: `Ly6/j;->onSuccess(Ljava/lang/Object;)V`（`GroupListDto` の応答）内、`GroupDto` を `SalaryCalculatorActivity.a0` に詰め終えた直後の `Collections.reverse(Ljava/util/List;)V` 呼び出しの**後**に `invoke-static {v1}, ...ShiftboardCsvExportPatch;->snapshotWorkplaceSettings(Landroid/content/Context;)V` を注入する（この時点の `v1` は `Ly6/j.b` から読んだ `SalaryCalculatorActivity`＝`Context`、`a0` は充填済み）。
**v1.0.5 のフック位置（副）**: v1.0.4 の `SalaryCalculatorActivity$c.onSuccess` の addAll 直後も残す（`p0` は同じ Activity）。ただし主フックが本命で、こちらは再取得時の予備。

- **読み出し元**: 拡張側 `snapshotGroupDtoList(context)` は、引数が Activity のときはその `a0` フィールド（`List<GroupDto>`）を最優先で読む。`a0` が無い／空のときだけ `ShiftboardApplication` の静的 `List` フィールド（`h`）を読む。これにより `$c.onSuccess` が先に走っても `a0` さえ充填されていれば保存できる。
- **保存先**: アプリ内 `SharedPreferences` ファイル `shiftboard_csv_export_prefs`、キー `workplace_settings`。値は JSON 配列で、各要素は `groupId` / `shopNm` / `groupNm` / `salary` / `salCtgry` / `nightSalary` / `transp` / `cutOffDate` の 8 項目（現行 term を反映した実効値。null は空文字）。アプリ本体の設定ファイル・ログイン情報には触れない。
- **保存タイミング**: グループ一覧 API 成功で `a0` が充填されるたび、および `$c.onSuccess` で `h` が更新されるたび。読み出した GroupDto が 0 件のときは既存スナップショットを上書きしない。既存スナップショットと同じ `groupId`（無ければ `shopNm`）の要素は新しい値で置換し、今回のリストに無い勤務先は残す（マージ保存）。
- **診断**: 最後のスナップショット処理で読んだ GroupDto 件数と保存件数（失敗時は例外要旨）を `SharedPreferences` キー `last_snapshot_status`（`dto=..;saved=..;at=..;err=..`）に残し、成功トーストに `GroupDto読込N件/保存M件` として表示する。未実行なら `GroupDtoスナップショット未実行`。
- **安全策**: フック側・スナップショット処理側とも `Throwable` をすべて握りつぶし、給与計算画面をクラッシュさせない。保存・読み出しに失敗した場合は従来どおり shop.db／グループ名のみの出力にフォールバックする。

## 6. 実装

### 6.1 構成

```
patches/src/main/kotlin/app/terryblossom/shiftboard/patches/
  shared/Constants.kt        … Compatibility 定義
  csvexport/Fingerprints.kt  … PrivateSettingOnCreateFingerprint
  csvexport/CsvExportPatch.kt… パッチ本体
extensions/extension/src/main/java/app/terryblossom/shiftboard/extension/
  ShiftboardCsvExportPatch.java … 実行時コード（設定行の追加・CSV 出力）
```

### 6.2 パッチの内容（Fingerprint と注入コード）

- Fingerprint: `PrivateSettingActivity.onCreate(Landroid/os/Bundle;)V`（`isStatic = false`、V）で、
  フィルタとして `BaseTabFragmentActivity->setContentView(I)V` の呼び出しに一致。
  - 6.4.1 で `onCreate` が `public final` になったため、`accessFlags = PROTECTED` から
    `isStatic = false` に変更（両バージョンで一致することを確認）。
- `setContentView` 呼び出しの**直後**に 1 命令を注入:

```smali
invoke-static {p0}, Lapp/terryblossom/shiftboard/extension/ShiftboardCsvExportPatch;->install(Landroid/app/Activity;)V
```

- v1.0.5 で `SalaryCalculatorGroupListOnSuccessFingerprint`（`Ly6/j;` の `onSuccess(Ljava/lang/Object;)V`、フィルタは `Ljava/util/Collections;->reverse(Ljava/util/List;)V` 呼び出し）を追加し、その reverse 呼び出しの**直後**に 1 命令を注入（`v1` は `Ly6/j.b` から読んだ `SalaryCalculatorActivity`、`a0` は充填済み）:

```smali
invoke-static {v1}, Lapp/terryblossom/shiftboard/extension/ShiftboardCsvExportPatch;->snapshotWorkplaceSettings(Landroid/content/Context;)V
```

- v1.0.4 の `SalaryCalculatorOnSuccessFingerprint`（`Ljp/co/recruit/shiftboard/activity/salary/SalaryCalculatorActivity$c;` の `onSuccess(Ljava/lang/Object;)V`、フィルタは `Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z` 呼び出し）も残し、その addAll 呼び出しの**直後**に 1 命令を注入（副フック）:

```smali
invoke-static {p0}, Lapp/terryblossom/shiftboard/extension/ShiftboardCsvExportPatch;->snapshotWorkplaceSettings(Landroid/content/Context;)V
```

- 既存の命令・メソッド・リソース・マニフェスト・権限は変更しない。
- 拡張（`.mpe`）は Morphe パッチャが APK の dex にマージする。

### 6.3 Compatibility

```kotlin
Compatibility(
    name = "シフトボード",
    packageName = "jp.co.recruit.shiftboard",
    apkFileType = ApkFileType.XAPK,   // App Bundle 配布（Uptodown は XAPK）。単体 APK は base のみ
    appIconColor = 0x00AF00,
    targets = listOf(
        AppTarget(version = "6.4.1", minSdk = 32),   // 検証済み
        AppTarget(version = "5.96.0", minSdk = 28),  // 検証済み
        AppTarget(version = null, isExperimental = true)
    )
)
```

- `apkFileType` は APK → **XAPK** に変更。6.4.1 / 5.96.0 の「APK」は App Bundle の base APK のみで、
  config split（abi / density）がないとインストールできないため（Uptodown の掲載も XAPK）。
  単体 APK への適用自体は引き続き可能。

### 6.4 既存ログイン維持の考え方

- ログイン・アカウント・API・SharedPreferences・認証トークンには一切手を入れず、
  設定画面の `onCreate` に 1 行の UI 追加呼び出しを注入するだけ。

## 7. 検証結果

### 7.1 6.4.1（最新）

| 検証 | 結果 |
|---|---|
| `./gradlew buildAndroid`（JDK 21 / Gradle 9.9.4） | **成功**（`checkAndroidApi` 通過） |
| Morphe Desktop 2.9.0 CLI `--validate` で 6.4.1 APK に適用 | **成功**: `Applied: CSV export of shift history`、fingerprint 解決 OK、`minSdk` 警告なし → `shiftboard-6.4.1-patched.apk` 生成 |
| パッチ後 APK の確認 | `PrivateSettingActivity.onCreate`（public final）の `setContentView` 直後に `invoke-static {p0}, Lapp/terryblossom/shiftboard/extension/ShiftboardCsvExportPatch;->install(Landroid/app/Activity;)V`、拡張クラス dex 内存在、versionName 6.4.1 / versionCode 60401 を確認 |
| エミュレータ（API 35）へのインストール | **不可**: `INSTALL_FAILED_MISSING_SPLIT: Missing split for jp.co.recruit.shiftboard`（元 APK でも同じ）。6.4.1 は base APK のみで config split が無いため |

### 7.2 5.96.0（回帰）

| 検証 | 結果 |
|---|---|
| 更新後パッチを 5.96.0 APK に `--validate` 適用 | **成功**（`isStatic = false` 化後も fingerprint 一致） |

### 7.3 参考: 5.84.0 APKS（split 同梱）での UI スモークテスト（前回実施）

- 5.84.0 の APKS（base + config.en + config.xxhdpi + config.arm64_v8a）に v1.0.0 パッチを適用・同一テスト鍵で再署名 → `adb install-multiple` → 設定画面「その他」→「このアプリについて」直下に「シフト履歴をCSVエクスポート」行 → タップで Toast → `Downloads/ShiftBoard/shiftboard_shifts_*.csv`（UTF-8 BOM ヘッダ + テスト4行中 確定/時間変更 2 行のみ出力）を確認、クラッシュなし。

### 7.4 v1.0.4 スナップショット永続化（2026-12-31）

| 検証 | 結果 |
|---|---|
| `./gradlew :patches:buildAndroid :patches:generatePatchesList`（JDK 21 / Gradle 9.9.4） | **成功**（`EXIT 0`、`checkAndroidApi` 通過、`patches-1.0.4.mpp` 53,347 bytes） |
| Morphe Desktop 2.9.0 CLI `patch --validate` を 6.4.1 base APK に適用 | **成功**: `Applied: CSV export of shift history` → `shiftboard-6.4.1-patched-1.0.4.apk` 29,091,364 bytes |
| 適用後 DEX（パッチ済み `SalaryCalculatorActivity$c.onSuccess`） | `addAll` の直後に `invoke-static {p0}, ...ShiftboardCsvExportPatch;->snapshotWorkplaceSettings(Landroid/content/Context;)V` を確認（元メソッド 347 行 → 349 行） |
| 拡張クラス DEX | `snapshotWorkplaceSettings` / `loadSnapshotWorkplaceInfos` / `mergeSnapshot`、`shiftboard_csv_export_prefs` / `workplace_settings`、8 キー（`groupId` ほか）、新トースト文言を確認 |
| 設定画面フック | `PrivateSettingActivity` への `install(Activity)` 注入は v1.0.4 でも維持 |
| 実機でのスナップショット保存・再起動後エクスポート | **未実施**（6.4.1 実機/エミュレータで検証予定。base APK 単体はインストール不可のため XAPK 待ち） |

### 7.5 v1.0.5 給与設定スナップショットの取得経路修正（2026-12-31）

| 検証 | 結果 |
|---|---|
| 実端末の v1.0.4 出力 CSV（勤務先8件・シフト795件） | 勤務先の給与5列＋`group_name` が全件空。`shop_id`/`shop_name` は shop.db 由来で正常 |
| 元 6.4.1 DEX: `SalaryCalculatorActivity$c.onSuccess` | `iget-object p0, p0, ...$c;->a:L...SalaryCalculatorActivity;` で `p0` は外側 Activity（Context）に置換済み。v1.0.4 の `invoke-static {p0}, snapshot(Context)` は型整合（VerifyError なし）。ただし `h.addAll(v0)` は `v0 = activity.Z` が非 null のときだけ実行され、`$c` は `targetFigureList` の応答、`y6.j.onSuccess` は `groupList` の応答で並行実行されるため、順序によっては `a0` が null のまま `h` へコピーされない |
| 元 6.4.1 DEX: `y6.j.onSuccess`（`g9.f$c<GroupListDto>`） | `a0 = new ArrayList` → `groupList` を走査して `NOGROUPID`/`groupType=2`/`groupType=3&&copiedFlag=1` を除外し `a0.add(dto)` → `Collections.reverse(groupList)`。ここで `v1` は `y6.j.b`（SalaryCalculatorActivity）のまま。直後で `a0` は充填済み |
| 元 6.4.1 DEX: `GroupDto` | `salary/salCtgry/nightSalary/transp/cutOffDate/groupNm/groupId/shopNm` は public String。`groupSalaryTermList` は public List、`getCurrentTermDto()` は先頭から `termSalaryStartDate`（yyyyMMdd）が現在より前の最初の term を返し、`getDisplaySalary` 等は `termSalary`/`termSalCtgry` を優先 |
| 元 6.4.1 DEX/リソース: `nightSalary` の意味 | `getDetailDisplayNightSalary` は時給区分で `salary_setting_salary_hour`「時給 %1$s円」、それ以外は `salary_setting_salary_day`「日給 %1$s円」を `nightSalary` でフォーマット。**率ではなく円建ての深夜賃金額**（`getNightSalaryInt` の空欄時既定値は 800）。v1.0.4 の `0..100` 整数フィルタは実データ（例 1500）を弾いていた |
| `./gradlew :patches:buildAndroid :patches:generatePatchesList`（JDK 21 / Gradle 9.9.4） | **成功**（`EXIT 0`、`checkAndroidApi` 通過、`patches-1.0.5.mpp` 57,137 bytes） |
| Morphe Desktop 2.9.0 CLI `patch --validate` を 6.4.1 base APK に適用 | **成功**: `Applied: CSV export of shift history` → `shiftboard-6.4.1-patched-1.0.5.apk` |
| 適用後 DEX（`y6.j.onSuccess`） | `Collections.reverse(Ljava/util/List;)V` の直後に `invoke-static {v1}, ...ShiftboardCsvExportPatch;->snapshotWorkplaceSettings(Landroid/content/Context;)V`。直前のループ内 `iget-object v4, v1, SalaryCalculatorActivity;->a0` 等により `v1` は Activity、注入点は `a0.add` 完了後 |
| 適用後 DEX（`SalaryCalculatorActivity$c.onSuccess`） | 既存の `addAll` 直後フック（`invoke-static {p0}`）が維持されている（349 行） |
| 適用後 DEX（拡張クラス） | `snapshotWorkplaceSettings` / `snapshotGroupDtoList` / `resolveEffectiveSalaryFields` / `findCurrentTerm` / `snapshotDiagnostic` / `parseWholeNumber` / `normalizeNumberText` / `deriveNightPremiumPercent` / `writeSnapshotStatus`、`last_snapshot_status`・`GroupDto読込`・`GroupDtoスナップショット未実行`・`groupSalaryTermList`・`termSalaryStartDate`・`termNightSalary`・`termTransp`・`a0`・`workplace_settings` を確認 |
| JVM ハーネス（ビルド済み実クラスの private static メソッドを反射実行） | **44/44 PASS**: `"1200"/"1200.0"/"1,200"/全角/"1200円"/"¥1,200"/"25%"/"25日"` の整数化、`"1200.5"/"末日"/空` は null、`nightSalary` 比からの率（1200→1500=25、1200→1100=空、1200→1200=空）、時給/日給ケース、`cutOffDate=99→31`、現行 term の優先と未来 term の無視 |
| JVM ハーネス（`snapshotGroupDtoList` 実クラス） | **PASS**: Android `Activity` 互換のダミーに `a0` リスト（同名パッケージのダミー `GroupDto`）を入れ、`a0` から同一インスタンスを 1 件読むこと、空 `a0` で例外なく空リストを返すことを確認 |
| 実機での v1.0.5 スナップショット保存・再起動後エクスポート | **未実施**（端末側で給与計算画面を一度開いた後にエクスポートし、トーストの `GroupDto読込N件/保存M件` を確認する必要がある） |

## 8. 既知の制約・TODO

- **6.4.1 は単体 APK ではインストール不可**（App Bundle の base のみ、`requiredSplitTypes` あり・split drawable 25 件欠落）。
  エミュレータ/実機での 6.4.1 UI スモークテストは **XAPK（splits 同梱）の入手後**に実施が必要。
- 5.99.0（Uptodown 最新）・6.4.1 の XAPK は未取得（Uptodown は Turnstile、他ミラーは Cloudflare、apk.gold は 6.4.1 未掲載）。
- CSV は「全期間・確定系ステータス」を対象。期間指定や希望シフトの出力は対象外。
- 保存先は `Downloads/ShiftBoard/` 固定（SAF による任意フォルダ選択は未対応）。

## 9. 再現手順

```powershell
# 1) ビルド
$env:JAVA_HOME = "<JDK 21>"
$env:ANDROID_HOME = "<Android SDK>"
./gradlew buildAndroid

# 2) パッチ適用（Morphe Desktop CLI）
java -jar morphe-desktop-2.9.0-all.jar patch --validate `
  -p patches/build/libs/patches-*.mpp `
  -o shiftboard-6.4.1-patched.apk `
  "C:\Users\yotsu\Downloads\Mobile Devices\シフトボード.apk"
```

## 10. 参考

- Morphe Patcher docs: https://github.com/MorpheApp/morphe-patcher/tree/main/docs
- Morphe patches template: https://github.com/MorpheApp/morphe-patches-template
- Morphe Desktop: https://github.com/MorpheApp/morphe-desktop
- アプリ公式: https://shiftboard.jp/
