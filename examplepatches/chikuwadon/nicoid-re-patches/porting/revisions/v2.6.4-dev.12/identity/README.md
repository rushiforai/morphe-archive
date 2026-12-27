# 動画情報の初動と保留中の画面所有

## 正本と原因

dev.11 `dffae10e9cc2fdb73374fa9327e5cbe868382e45` の固定MPP
(c6fe515262b27dfcdf0f8b3046db0d8090993f34abef83fcf897c5b409e10bf3)を基準とした。
元の画面を閉じたメニューの入口は純正 `m0$b$a.onMenuItemClick` → `startFromList` → `intent` の同期呼出しであり、一覧の `NicoidVideoListFragment$e.onItemClick` も同じ `intent` に入る。動画情報、関連、フォロー投稿、プレイリスト、チャンネル等の既存入口/タブ生成方針は変えない。

dev.11 は新規タブの不可能なwarm検索を省き、取得をpruneより先に開始する。リクエスト受理時の loading 表示は root に追加した中央の WRAP_CONTENT ラベルのみであり、本文がネットワークから取得されてマウントされるまで元一覧が背景に露出する。旧処理で問題だった表示の待ち条件を独立させ、元画面保持はデータ/所有のための内部状態にする。

ネットワーク `GuestWatch.watch` と JSON/Bundle変換 `decodeInfo248` は実効 `VideoTabInlineController248$4.run` の既存 Executor ワーカーで行われる。一方、純正 `d0.<init>(Context)` はデフォルト Looper に結びつく Handler を生成するため、そのまま worker に移動しない（APIとコールバック所有を変更しない）。設定読み取りとworker登録は従来のまま。サーバー待ちや端末Jankの短縮量は測定していない。

## 実装

- `VideoTabInlineController248` の既存要求世代・論理タブID・Owner判定が通過した段階で、情報取得待ちを独立した実際の不透明な表示面として描画する。既存の本当のタイトル/IDと読み込み中表示のみ、新しい実コンテンツがない間に元一覧を代わりに表示しない。人工的な待ち、表示用の通信、画素コピー、追加の Bitmap、固定タイマーはない。
- 新規情報要求はメインのHandler登録後直ちに表示する。既存タブは実効warm検索後のmiss時のみ、worker投入前に表示する。warm hitは従来の復元経路のままで読込表示/通信を追加しない。新規タブへの論理選択・保存・履歴確定は実本文をowner・generation・親で確認してから行い、未完了のタブを永続化しない。
- `InfoPending312` を root の実コンテンツ祖先直上（MiniSession225等の後置した小窓プレイヤーの下）に配置する。元のView/Surfaceのvisibility、親、scroll、再生状態を変更しない。元ページを読み上げ誤選択の対象にしないためアクセシビリティ属性だけ保存/変更/復元する。コンテンツ内のタップを保留中の非操作面で受け止め、Tab bar/Back/toolbar の操作は維持する。純正 base_layout.xml・abc_screen_toolbar.xml と既存 Host の bar/body を照合し、上下のバーの実位置および本来位置で clip する。表示域を検証できない場合は従来の安全なloadingラベルを用いる。
- 正しい本文の親/所有者が確認済みで `showVideo` が成功するまで保留面を維持し、成功・失敗・キャンセル・要求交代・所有者離脱で同じ cleanup を用いる。Detach、layout変化で無効なviewportは解放し、listener/アクセシビリティを復元する。例外時にパネルが表示し続けない。
- `pendingInfo312(Activity)` は現行要求の owner/generation/data検査と実際の可視/接続状態が成り立つときだけ保留面を返す。Glass側の取得元切替と同時に既存 `SelectionSurface263.refresh` を使用する。
- 実装は1追加型/1既存型の限定差分で、追加依存はない。12画面キャッシュ・64論理タブ上限・同一/異動画識別、新規/明示同一タブ設定、動画再生継続、認証は変更しない。画面の実本文による既存の局所モーションは保持するが、そのアニメーション完了を入力/通信/選択の条件にしない。

## 実効検証

```sh
python -B identity/qa/check_route.py "$baseline_apk" --cache "$cache" --enjarify "$enjarify" --old
python -B identity/qa/check_route.py "$candidate_apk" --cache "$cache" --enjarify "$enjarify"
python -B identity/qa/probe_panel.py "$candidate_apk" --enjarify "$enjarify" --ecj "$cache/deps/ecj.jar"
python -B ../v2.6.4-dev.10/identity/tests/probe.py "$candidate_apk" --smali "$cache/new" --ecj "$cache/deps/ecj.jar" --enjarify "$enjarify" --json "$json"
```

実効DEXから抽出した `$3` Runnable、warm選択、表示/取得の順序、保留表示owner条件を host double で実行した。dev.11 基準15条件、候補26条件（新規、warm hit、同/異動画/ページ、cache miss、Executor拒否、古い要求、取得中に消滅/交代、重複表示回避、現ownerのGlass source、detach/invalid viewport fallback）。新規 cold の順序は dev.11「fetch→prune→pill（先にラベルのみ出る受付時経路もある）」から「content pending→fetch→prune」。warm hitの読込追加なし。

`InfoPending312`の実効DEXを別のhost geometryで158条件実行。上下バー組合せと移動位置、同window検査、実viewport、root子のz順、テーマ、アクセシビリティ、変更通知、detach、無効域、add/remove例外、タイトル上限、click shield、listener解除を検査した。ホスト用代替ViewとNetworkの検証であり、実機描画時間/フレーム/Surface・動的Zは未計測。元画面の描画処理回数やネットワーク処理時間が削減されたとは主張しない。

実機の冷/温両経路では、検索と一覧の動画メニューから情報を開く、既存情報タブに戻る、異なる動画を開く、低速/オフラインからエラー後再試行、通信中のBack/他タブ選択/連続タップ、回転/画面分割、Glass ON/OFFと上/下タブ、既存mini/popup再生継続、ライト/ダーク/AMOLED・アクセント色・TalkBackを確認する。Warm hit のHandler投稿経路およびGlass使用時の全ドロータイミングは実機で評価する。所有未確定/無効画面では安全な既存loading fallbackを維持する。
