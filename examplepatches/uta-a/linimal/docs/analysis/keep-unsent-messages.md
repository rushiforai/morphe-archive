# 送信取消メッセージの保持の解析

## 対象

- LINE 26.19.2
- versionCode 261920183
- package `jp.naver.line.android`
- arm64-v8a

## 結論

相手が送信を取り消したメッセージを端末に残し、時刻の下に「送信取消済」と表示する機能（設定 `linimal.keep-unsent-messages`、初期値 OFF、再起動不要）を、次の 4 経路で実装する。自分が送信を取り消したメッセージは従来どおり削除される。

1. **通常チャット リアルタイム受信（`NOTIFIED_DESTROY_MESSAGE`）**: 1対1・グループ・複数人・公式アカウントで相手が送信取り消し（通常・サイレント送信取消の両方）を行った通知を抑止し、DB・リアクション・複数画像マッピング・ローカル添付ファイル・プッシュ通知をそのまま残す。
2. **通常チャット サーバー同期（`ke8/j.a`）**: 再同期等で既に端末へ保存済みの通常メッセージをサーバー側の `UNSENT` 状態で上書きしようとした場合、相手のメッセージであれば `Skip` を返して既存内容を守る。
3. **オープンチャット（`UpdateToUnsentSquareMessageTask`）**: 相手メンバーの送信取り消しだけを判定し、DB 削除・システムメッセージ挿入・通知消去・ローカル添付ファイル削除を抑止する。
4. **「送信取消済」ラベル表示（`chat_ui_row_timestamp`）**: LINE 本体の DB や設定ストレージには触れず、アプリ専用領域（`files/linimal/unsent_messages.tsv`）に記録し、他人のメッセージの時刻の下（bottom compound drawable）に描く。既読者表示（top compound drawable）と共存する。

## 各経路の解析（LINE 26.19.2）

### 1. 通常チャット リアルタイム受信

| 項目 | 26.19.2 | 内容 |
| --- | --- | --- |
| 相手からの送信取消ハンドラ | `kk8/a1`（`jk8/a` サブクラス） | `opType = jm8/de.NOTIFIED_DESTROY_MESSAGE` |
| 自分の送信取消ハンドラ | `kk8/r`（`kk8/a1` サブクラス） | `opType = jm8/de.DESTROY_MESSAGE` |
| 処理メソッド | `kk8/a1.b(u0, ee, Continuation)Object` | 通常・サイレント送信取消（`param3 > 0`）ともにここを通る |
| Operation パラメータ | `jm8/ee` | `g` = `param1`（`chatId`）、`h` = `param2`（`serverMessageId`） |
| 戻り値 | `jk8/a$a$c(boolean shouldNotifyListener)` | `false` を返すとリビジョンだけ進み、リスナー通知やメディア消去も起きない |

- `kk8/a1.<init>` の `NOTIFIED_DESTROY_MESSAGE` と `getInstanceDeprecated` でクラスを一意に特定し、スーパークラス（`jk8/a`）の `opType` フィールドと `jm8/ee` の `(StringBuilder)V` 補助メソッド（`", param1:"` / `", param2:"`）からフィールドを動的に解決する。
- `kk8/r`（自分の送信取消）も同じ `kk8/a1.b` を通るため、生成した bridge（`KeepUnsentMessagesBridge.interceptMainDestroy`）で `this.opType == NOTIFIED_DESTROY_MESSAGE` の場合だけ介入し、自分の送信取消（`DESTROY_MESSAGE`）は素通しする。
- 設定 ON かつ有効な `(chatId, serverMessageId)` であれば永続ストアへ記録し、現在表示中のメッセージ行へ即時再描画を通知したうえで `new jk8/a$a$c(false)` を返却する。

### 2. 通常チャット サーバー同期の上書き防止

| 項目 | 26.19.2 | 内容 |
| --- | --- | --- |
| 既存メッセージ更新 | `ke8/j.a(eh8/a, ne8/b)ke8/h2$a` | サーバーから取得した DTO（`eh8/a`）で既存ローカル行（`ne8/b`）を更新 |
| 結果モデル | `ke8/h2$a$a(long localMessageId)` | `Skip(localMessageId=...)` を返すことで上書きをスキップ |
| 種別判定 | `ne8/c.isUnsentMessage()Z` | 非難読化メソッド。`UNSENT` / `UNSENT_NO_MARK` / `UNSENT_SILENT` で true |

- `ke8/j.<clinit>` が参照する 4 定数（`KEY_MENTION` / `TEXT_REPLACE` / `KEY_EMOTICON_VER` / `TEXT_STICON_OWNERSHIP`）で更新クラスを一意特定し、`ne8/b.toString()` のマーカーから `localMessageId`・`serverMessageId`・`chatId`・`senderMid`・`type` を動的解決する。
- 受信側が `isUnsentMessage() == true` かつ既存側が `isUnsentMessage() == false` の場合のみ介入し、既存行の `senderMid` が空または自分の mid と一致する場合（自分の送信メッセージ）は公式どおり上書きを許可する。相手のメッセージであれば記録し `Skip(localMessageId)` を返す。

### 3. オープンチャット（Square）

| 項目 | 26.19.2 | 内容 |
| --- | --- | --- |
| イベント処理 | `ca6/s`（`SquareNotifiedMutateMessageProcessingOperation`） | `t96/b.UNSENT` で `UpdateToUnsentSquareMessageTask` を起動 |
| 取り消し実行タスク | `u76/q5.invokeSuspend` | DebugMetadata `...UpdateToUnsentSquareMessageTask$updateToUnsentMessage$2` |
| トランザクション lambda | `u76/p5.invoke` | DB 削除（`qc6/e.r`）とシステムメッセージ挿入（`qc6/e.j`）を実行 |
| メッセージデータ | `rc6/d` | `ChatHistoryMessageData(localMessageId=..., senderId=..., isNormalMessage=...)` |

- `u76/q5.invokeSuspend` で既存メッセージ（`rc6/d`）を取得し非空を確認した後、トランザクション lambda（`u76/p5`）の `<init>` 直後・トランザクション実行（`invoke-interface {la6/b, lambda}`）直前（分岐先でない位置、かつ boolean 引数レジスタが以降未使用）へ注入する。
- `u76/p5.invoke` と同一の手順で `zb6/c`（Base / Thread）から `baseChatId` を取り出して自分の Square メンバー ID（`yb6/a.z`）を引き、`isNormalMessage && (senderId == "" || senderId == myMemberId)` が true の場合（自分のメッセージ）は素通しする。相手のメッセージであれば記録し `Unit.INSTANCE` を返却して削除・システムメッセージ挿入・通知消去・添付ファイル削除を一括でスキップする。
- 管理者のメッセージ削除（`SquareEventNotifiedDestroyMessage` -> `ca6/i`）や禁止語句削除（`ForbidSquareMessageTask`）は送信取り消しではないため対象外。

### 4. 「送信取消済」ラベル表示と既読者表示の共存

- メッセージ行の bind 入口（`ReadReceiptReadersPatch` と同じ `isReadCountRequired()` + `chat_ui_row_timestamp` 経路）の先頭へ独立した bridge 呼び出し（`KeepUnsentMessagesBridge.onMessageBound`）を注入する。
- `UnsentBadgeDecorator` と `ReceivedTimestampDecorator` は共有の `TimestampDecorationCoordinator` を経由して `chat_ui_row_timestamp` の上下 compound drawable・`compoundDrawablePadding`・右寄せ `gravity` を一元調停する。両方とも外れたときだけ元の値へ復元するため、互いに状態を汚染しない。
- 横並び行は時刻の左端、スタンプ等の縦並び行（親が `ConstraintLayout`）は時刻の右端にそろえ、時刻の文字色の輝度から背景の明暗を推定してライトモード・ダークモード・着せかえに合わせて赤系の文字だけでシンプルに描く。
- 現在表示中の他人のメッセージ行を弱参照で追跡し、トーク画面を開いたまま相手が送信取り消しした直後・初回非同期ロード完了後・設定 OFF 切替直後のいずれでも即座に表示を反映する。

## 永続記録

- 保存先: `context.getFilesDir()/linimal/unsent_messages.tsv`（`chatId\tserverMessageId\trecordedAtMillis`）
- LINE 本体の `naver_line` DB や `LinimalConfigStore` が独占する SharedPreferences には一切触れない。
- 読み込み・書き出しは単一のバックグラウンドスレッドへ直列化し、実行時点で最新のメモリキャッシュと世代番号を使って一時ファイルへ書き出してからリネーム置換する（連続更新の合体・ロストアップデート防止・最大 5,000 件で古い順に自動削除）。

## 制約・限界

- 端末がオフラインの間に相手が送信してすぐ送信取り消しした場合など、端末が元メッセージを一度も受信していないケースはサーバーから `UNSENT` 状態のみで届くため復元できない。
- 画像・動画・音声・ファイルについて、すでに端末へ保存済みのキャッシュ・サムネイル・原本はローカル削除を抑止して残るが、取り消し時点でまだサーバーから未取得だった原本メディアはサーバー側削除により取得できない場合がある。
