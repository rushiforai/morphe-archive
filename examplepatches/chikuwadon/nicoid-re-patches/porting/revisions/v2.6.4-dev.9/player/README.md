# 再生画面メニューの所有権・ループ同期 (dev.9)

基準 dev e2403fc164156961abd4454a97f9026dafe53c51、dev.8 MPP/実適用 APK。旧 MPE を限定 disassemble し、実 APK の native listener・res ID・実効 helper/Material DEX と照合した。変更は helper 内 LocalPlaylists、SeriesPlayback、material-slider 内 PlayerPanel311$State の3型のみ。丸型・直線シーク、再生/コメント時計、動画セッション、各再生モード、保存ファイル形式、認証は不変更。

## 根本原因と修正

1. プレイリスト: 本来の click listener LocalPlaylists.onClick は、対象 Button の直接親が ID 0x7f0801d7 の LinearLayout である場合のみ登録を認める。PlayerPanel310.bind は既存ボタンをリスト追加 group/strip 内に移し直すため、正常なボタンでも拒絶された。生成時の実 Button を listener に保持し、現在の menu root の正規子孫・表示/attach・Activity/動画 Fragment/ID という所有権を確認する。既存の choose/create/worker/update/notify をそのまま呼ぶ。外部書込・追加API通信はない。
   - 現在の VideoView は native owner が x1 内 ID 0x7f0801d0 を取得した物と一致する場合だけ長さ候補を取得する。b0 は実 Fragment の onCreateView 内にだけ代入され、同一画面内新旧 video ID を直接書き換える経路は見つからなかった。同一IDを確認する既存 PopupReturn/Media3PlaybackHandoff は不変更。別View/未取得/非正数/Cast/例外は不明扱い。日付は推測や現在時刻で埋めない。古い登録内容や行の明示的な値は空欄のメタ情報で上書きしない。既存 PlaylistLength263/PlaylistDates262 の欠損補完、重複防止、transaction 保存/rollback を保持。
2. Loop: 上部の native j1.onClick は SeriesPlayback.toggleRepeat を使い、F0/player・queue touched、上部 drawable repeatoff/repeaton (0x7f07019c/19d) を更新する。下部 State.click は別の F0/player/prefs 書込を行い、上部 UI の同期と隊列状態を迂回していた。下部も同一 toggle を呼び、実再生への変更成功後に F0/queue touched/新しい H1 Editor で保存し、上部/下部を同期。attach 時に owner 固有の弱参照 callback を登録、detach で自分の登録だけ解除し、古いタブや別プレイヤーに作用しない。連続/シリーズで U0=true を許可する既存上部の任意ループを保ち、repeatCompletion と自動再生の既存仕様を変更しない。Cast/ローカル再生不可/設定不能の場合は従来下部と同じく無効。ネイティブ準備時の F0 再読込・queue の既存 applyRepeat による復元も同じ UI 同期を使う。

## 全項目の静的な入口照合

表の「継続」は呼出経路を実APKで照合し、この修正の対象とはしなかったもの。実サービスへの投稿・登録・端末キャスト、描画/操作の実機合格を意味しない。UIに存在しない別機能をダミー表示させない。

| 機能 | 実際の入口 / 監査結果 |
|---|---|
| 再生/停止 | native viewbutton、PlayerIcons.playing。既存 dev.8 のモーフは変更しない。メニューが別の再生状態を持つ仕組みは追加しない |
| 速度 | PlayerPanel311$State.id=2 → PlaybackSession.normalChoose、actualSpeed/VideoView。native menu role2/f→o() も維持 |
| 画質 | State.id15、key=quality → PlayerControls194.button(root,"quality") の既存 modern-quality。実画質の変更を待つ既存表示を保持 |
| アンビエント | id17 key=ambient、既存対象.performClick、AmbientLight.prefs/enabled で表示更新 |
| コメント表示 | id18 key=comments → commentbutton、v.a(true) の状態表示 |
| ループ再生 | id19・native j1→共通動作。修正 |
| 連続/シャッフル | 既存 PlaylistModesD5/PlaylistQueueD6/SeriesPlayback の queue、プログラム上 U0/QUEUE.touched/repeatCompletion。独立状態を増設しない。連続中の明示反転を維持 |
| Cast | id16 key=cast → 既存対象.performClick、CastControls218.current で実 owner b0/接続状態を照合。SDK接続中/失敗の遷移を偽装する新モーションは見送り、実機/機器未確認 |
| 全画面 | id20 key=fullscreen → fullscbutton |
| バックグラウンド | role3 native g → l3/g.p()。既存移管経路 |
| ポップアップ | role4 native h → l3/g.n() → PlaybackTransfer221.popup 等 |
| ミニプレイヤー | 既存 VideoMiniPlayer/MiniSession225 で別モード/タブの owner を維持。Surface/再生セッションは変更しない。他担当の遷移表示とは同一責務にしない |
| マイリスト | role5 native i → l3/g.v()、既存認証/選択表示を保持 |
| とりあえずマイリスト | role6 native j → l3/g.s()、既存認証・ダイアログを保持 |
| プレイリスト | role7 LocalPlaylists。正規 Button の所有権と既知メタデータの保持を修正 |
| キャッシュ取得 | role1 native e → l3/g.u()、既存 cache completed/download 選択経路 |
| 動画/音声保存 | role11 PlayerDownloads116、既存 DownloadActions116/DownloadJobs115/DownloadUi115 と Mp3Save系。View移設/role11表示のみ既存通り |
| 共有 | role8 native k → l3/g.r() の既存共有Intent |
| コピー | role9 native c → l3/g.m() の既存情報コピー |
| 他アプリ | role10 native b → l3/g.q() の既存外部起動 |
| コメント入力 | menu ID 0x7f080069、0x7f08006a、既存 PlayerPanel310.composer / CommentDraft314.inlineIme |
| コマンド | 既存 EditText / command selector (Composer)、入力内容維持 |
| 送信 | root 0x7f08006d の既存 Button + native d/l3.g.a(String,String)、CommentDraft314.bind でドラフト/送信制御を統合。実際の投稿は試験していない |

参照: Android View [所有・イベント API](https://developer.android.com/reference/android/view/View)、[SharedPreferences.Editor](https://developer.android.com/reference/android/content/SharedPreferences.Editor)、[Media3 repeat mode](https://developer.android.com/reference/androidx/media3/common/Player.html)。既存ライブラリのみ使用。

## 検証

```sh
python3 tests/run.py FINAL_APPLIED.apk --enjarify ENJARIFY_ROOT --ecj ECJ.jar --json ANDROID_JSON.jar
```

または baseline helpers.dex と candidate helpers donor DEX を前者・後者の順に指定。実際の DEX から LocalPlaylists の owns/currentRow/retainMetadata/lambda10、SeriesPlayback、QueueState と旧 LocalPlaylistData/PlaylistSummary/Length を投影し、JVM `-Xverify:all` で608 assertions合格した。新規/既存 playlist、別 folder/同動画の重複防止、既知長さ/投稿日/情報の欠損上書き防止、外部 owner・例外/未知 length・Cast 防止、64回反転、設定保存、queue touched、旧 callback detach、別 owner の callback、切替時復元、連続中の native ループを含む。Android View、動画エンジン、Preference、API通信の境界・日時解析/件数の既存補助はテストダブル。メニュー UI の Android dispatch/実際の選択 dialog・外部サービス・実機 FPS をこのホスト試験だけで断定しない。

実機確認: 動画ページのメニュータブ→リスト追加→プレイリスト→既存/新規 folder・取消・同じ動画を再登録・プレイリスト詳細の投稿日/時間/合計時間。次に上下ループを相互に反転→連続/シャッフル・別タブ・再起動・ポップアップ/ミニから復帰し、実際の再生状態・上部アイコン・メニューの ON/OFF を同時確認する。Cast・通信エラー・キャッシュ失敗・コメントの入力/コマンド保持、送信はユーザー自身の操作で確認をお願いする。従来 seek が丸/直線、実際の再生要求即時であることも実機確認対象。
