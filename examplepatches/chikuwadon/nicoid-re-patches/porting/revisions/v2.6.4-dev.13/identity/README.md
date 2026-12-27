# 動画情報の実Fragmentへの初回表示と短い引継ぎ

## 根因と実機記録

現行 dev.12（43ce34b、固定MPP SHA-256 2f3aab138c9d77179c8b984d13762150c5295ade2b9bf876eb2a7a2157fa463b）を基準とする。ユーザーの実機録画ではメニューを選んで閉じた後、元一覧中央に旧WRAP_CONTENTの「動画情報を読み込み中…」ラベルがあり、一覧が残った。記録2.015秒では一覧、次の2.140秒ではほぼ完成した本文である。可変フレーム間隔の録画なので、その間の端末描画、FPS、通信時間、アニメーション全不実行とは断定しない。2.140→2.147秒の記録間にタブバー・下部読込表示が現れる点も確認した。

正本のdev.12 `InfoPending312.show` は bar構築時に得た `host.body` と既測定のroot/anchor矩形、clip計算に依存した。いずれかに失敗すると旧ラベルに退避し、`showLoading311` は既にラベルがあるだけで以降の保留面への再試行を行わなかった。実機でどの失敗条件だったかは記録だけでは確定できない。旧版の実効DEXに対し未計測、hidden/detached、stale body、active slot等で同じ退避経路を再現した。

純正 `NicoidVideoListActivity.onCreate` は0x7f0801d2のLinearLayoutへ実Fragmentをmountし、`MultiTabs227.Host` は現在Fragmentの `V().parent.id` を `host.frame` に記録する。`video_list.xml` はRelativeLayout。情報/再生の既存inline areaはFrameLayoutである。以上の実体を優先することで座標推測・再計測・初回の一時失敗に依存しない。

## 実装

- `pendingAnchor313` は通常一覧の実Fragment Vとowner内のframe親の同一性を検査する。barが再構築中に持つbodyは第二候補。inline画面では検証された表示slotを使用し、隠れた別一覧へ間違って描画しない。owner、要求世代、既存のタブ論理ID、cache/通信/workerは維持する。
- RelativeLayout/FrameLayoutの実root内に、型の一致したMATCH_PARENT保留面を追加する。不正な未計測の矩形を要求せず、既存レイアウトと同じ位置で描画される。元子/実Surfaceを detach/reparent/GONE にしない。toolbar・tab bar・外側rootのmini/popup playerなどは独立した親/兄弟のまま。情報面の旧子だけのアクセシビリティ属性を保存して抑制し、保留面自身は読み上げ可能とする。終了・例外・離脱で復元する。
- FragmentContainerViewのような任意childを許可しない親や特殊rootは既存の所有確認・座標clip経路へ安全に戻す。適切なrootがまだ存在しない期間は旧ラベルを許容するが、worker開始時等に再試行して新表示を取得できた場合はラベルを置換する。ログは匿名の固定理由のみ（動画ID、タイトル、アカウント等を記録しない）。
- 実本文マウント・親/要求確認済み `showVideo` のタイミングで旧保留面をreleaseする。現実に描画済みの保留面だけ、同じラベル面を実静的情報Viewの `ViewGroupOverlay` に引継ぐ。最初のpreDraw時点にowner・window・実active/選択・実親を再照合し、alpha 0.85から0へ120ms（システム倍率準拠）の既存effectsを使用する。描画専用overlayで入力/アクセシビリティの受信や本文確定を遅らせない。Canvas/画像コピー、新しい依存、Surface変更なし。
- システムアニメ無効、ユーザーのモーション設定OFF、省電力、タッチ探索、secure、window非前景、異なるowner/root、実Surface/TextureView/WebViewや構造不明、0寸法では装飾を加えない。元一覧は再描画の代用にしない。handoff受理時の既存情報入口モーションは重複実行しない。
- overlay自身のcleanupは旧保留面のclosed/アクセシビリティ/旧anchor listenerとは別である。次の要求、Back、通常例外/致命的例外、attach離脱、サイズ変化、cancel/自然完了、callbackが届かない場合のcleanup限定fail-safeで解除する。Controllerは弱参照のみ保持する。overlay add部分成功時もremoveを試行し、失敗時は透明化する。最終了時に現在の情報Viewの実owner/active/selected一致かつswipe中でないことを確認し既存Glass dirtyを一度だけ通知する。
- データ取得をアニメーションで隠す実装ではない。成功本文のタップは最初から可能。通信、認証、保存、新規/既存/同一動画の識別、12画面LRU/64論理タブ上限、再生継続、丸型直線seekを変更していない。既存tab stripの構造は維持し、記録の瞬間的欠落が実機で解消するかは検証事項とする。

## 検証範囲

旧/新の実効DEXに対する独立試験は比較fixture（Android View/Window/実時刻はhost doubles）で実行。所有/Frame候補、未計測・attach/親違い、初回ラベル→local表示の再試行、root/mini/toolbar、A11y、overlay受理/cleanup/失敗/secure・倍率・節電・無効設定/再選択・古いowner等を対象とした。既存動画タブ1,001条件と必須ビルド/DEX/CIは最終統合版で確認する。

実機で、検索メニュー経由の新規動画情報（低速・高速、warm/cold）、連続操作、Back・別タブ移動、Glass上下バー/ライト・ダーク・AMOLED、端末回転/分割/折り畳み、小窓・継続再生、読み上げ、モーションOFF、通信失敗再試行を検証する。実機録画で旧一覧の再露出と本文の突然表示を分けて評価する。実機のフレーム時間、Jank、表示時間短縮、Surface、Glassの全ドロータイミング、入力応答は未実測。
