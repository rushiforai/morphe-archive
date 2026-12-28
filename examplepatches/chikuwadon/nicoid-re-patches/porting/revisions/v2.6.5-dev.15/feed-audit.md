# ニコレポ: カテゴリ復元と日付見出し余白

基準 dev `bdfea1a653a6f2de2c6a606cd46e9eb471701c24`、実効v2.6.5-dev.14。添付画像の「投稿者で絞り込み中」から先頭「今日」間の過剰な空白を対象。既存のGlass、表示モード、タブアニメーション、カードレイアウト・タッチ領域・再生中表示は変更していない。

## 根因と修正

1. 日付行は `FollowFeed$Rows.getView` の Integer/date bucket branch。各区切りの上24dp、下12dp、左右16dpが固定。28dpのステータス領域に続く初回日付でも24dpが足される。先頭行の上余白を8dp、以後の区切りを16dp、下余白を共通8dpにする。各bindで adapter position を使用するので、filter・再利用・日付変化で先頭と後続が入れ替わっても正しい。高さ・文字サイズ・タップ可能なカード・空状態（別48dp余白）・ステータス/進捗28dpは元のまま。日付行は操作不可の見出しであり、タッチ領域の縮小ではない。
2. 再起動時に選択カテゴリが「コンテンツ」に戻るのは、`FollowFeed$State.filter=0`、`FollowFeed.load` による初回 `pages[0]=root`、`Ui110$Swipe.selected=0` と、選択保存がないことが原因。既存のコンパクトモード同様に Android default SharedPreferences を使用し、`nicoid_nicorepo_tab_v1` にカテゴリ整数だけを局所保存する。
   - 0 コンテンツ / publish、1 動画 / video、2 ショート / short_video、3 すべて / all。
   - 旧版未設定、非整数（型不一致）、範囲外は0。読み込みでは書き換えない。正当なユーザー選択の成立時にのみ保存し、同じ永続値は再書込しない。
   - 新しいルート生成時、復元値を `root.filter`・`pages[filter]`・`swipe.selected` に設定する。既存rebuildがtabsを同期し、最初のrequestが直接そのfilterを取得。選択を再演して初回の通信を重複させない。
   - 既存のタップ経路 `FollowFeed.lambda$2 → Ui110$Swipe.select`（仮想呼び出しから実際の `NicoRepoSwipe270.select`）とスワイプcommit経路は同一。両者は `lambda$1 → FollowFeed.select`。検索中の拒否・同値no-op・範囲不正は元のガードを通り保存しない。root.currentが更新されtabs.select後にのみ保存する。更新、絞り込み、復元、データ取得、アカウント切替で選択を新規保存しない。既存の各activity rootのRAM内pages/scrollは独立状態保持；新規rootは最後にユーザーが選んだlocal UIカテゴリを使う。画面ごとの通信結果、投稿者ID、選択した投稿者、アカウント、認証情報は新規永続化しない。
   - SharedPreferences.applyを使用（Android標準の即時インメモリ反映/ディスク非同期、通常ライフサイクルで保留writer flush）。強制終了直前の実ディスク書込、OSによる強制kill後の復元は端末試験と区別する。同期commitをメインスレッドに追加しない。

## 実施した検証

- `tests/test_feed_pref.py --cache <fixed deps> --source <NicoRepoPrefs265.java>`：本番Javaをホストで実行、1123 assertions PASS。全4カテゴリの16遷移×新しいcontext/保存値再読、欠損・型不一致（文字列、boolean、long、float）・範囲外、他モードと他キーを保持、無効入力/同値で書込なし、1000回連続変更。
- `tests/check_feed_routes.py <dev14/e/e/a> <candidate/e/e/a>`：実効Smali経路で復元→root/pages/swipe→既存rebuild→request、requestの選択値→既存endpoint配列、既存tap/swipe/同値・検索ゲート、絞込・リロード・再起動前の既存ライフサイクルコード、layout/invoke列、100位置の日付scalar branchを確認。Google Smaliで組立・再分解した実際の候補3型で成功（小laneのため `--lane` 指定）。最終統合の完全候補経路は別途検証する。
- 同じ実効ABI・固定ECJ/D8・Google Smali（API28）で該当型を差分比較：35,020 B / 2型→35,760 B / 3型 (+740 B)、method refs355→364、type refs170→173、field refs68→69。プラス分は新規preference helperと僅かなバインド指示のみ。APK/MPP全体の容量は統合検証値を参照。
- 日付ヘッダーの実コード上のpadding縦合計、先頭36→16dp（−20dp、−55.6%）、後続36→24dp（−12dp、−33.3%）。新規描画、レイアウトツリーの子要素、ネットワーク、全adapter refreshなし。初回カテゴリrequestの呼出し箇所は1→1、復元による別カテゴリの追加requestは0。これらは静的/ホスト値であり実機FPSや通信時間の実測ではない。

## 実機確認手順

- 起動後ニコレポを開き4カテゴリを各々タップして、APIから適切なコンテンツが表示されることを確認。アプリを通常終了・再起動し保存値とインジケーターが一致、別カテゴリを一瞬表示してから戻ることがないこと。
- 左右スワイプ・連続切替・検索中の拒否/終了後選択、Pull-to-Refresh、絞り込み、ページ追加、別アプリ内タブを開閉して戻る、コンパクト切替、ログアウト/ログイン、OSによる再生成（可能なら別プロセス）。既存リスト状態とスクロール復元を壊していないこと。
- 「投稿者で絞り込み中」が表示された通常/compact一覧、絞り込み無し、今日以外が先頭の場合、該当なし、更新状況/エラー表示で余白と見出しを確認。大きいフォント・Fold・分割、テーマとGlass ON/OFFも確認。
- 実機画面寸法、実通信回数・レスポンス、実際のAndroid永続化完了、画面のレンダリング/FPSは未検証。
