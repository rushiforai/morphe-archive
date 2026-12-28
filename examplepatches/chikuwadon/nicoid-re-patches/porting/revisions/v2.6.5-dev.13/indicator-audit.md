# 追加UI仕様 R03: 左上再生状態バッジ

基準: v2.6.5-dev.12 (実APK Morphe 2.9.1)。先行 R03 の共通bind/update、確定ownerの順序、旧/新IDへの局所更新は変更しない。公式部品・ガラス風UIの既存設定や共通描画は変更しない。

- 物理左上4dp、通常19dpの角丸形状。現在再生中のイコライザー、停止中非表示、一時停止の2本線、既存アクセントと明暗対比。小画像は既存枠内で比例縮小。サムネイルが存在しない異常行に限りタイトルの意味付与だけ（旧式下線を使わない）。
- もともと `isShown` では親のスクロール領域外の行が検出されない。現在の描画矩形を再利用Rect/Pointでクリップ判定し、サムネ左上が隠れた時もタイマーを解除する。該当マークのみ共有ViewTreeObserverのスクロール/レイアウト通知から可視復帰し、行ID変更/非表示/作り直し/移譲後の解除を行う。解除済みの保留callbackも無効。再生再開時に省電力/TalkBack/animation policyを直ちに再判定し、既存の共通判定と1500ms周期の見直しを保持する。Bitmap・子View・ネットワーク・全アダプタ通知を追加しない。
- 既存共通バインド: native b0全3return → ListActions → VideoRows191 → VideoMarks119/nativeRow、LocalPlaylists・ChannelPageも同じ。別系統はFollowFeed$Rows（両モード）、VideoDetails.videoRow（投稿者/シリーズ）、ShortsBrowser$Card、QueueDialog265 (確定current occurrenceのみ)。実効dev.12のinvoke確認済み。新規呼出しABI無し。
- 実効dev.12 native `video_list_item.xml` / `video_list_item_hd.xml` はいずれも画像124×70dp、動画時間は画像右下、順位は右の別metadata container。このレーンのレイアウト・リソース変更はゼロ。従来視聴進捗は下端、視聴/キャッシュ情報は別の既存表示。Creator/Seriesの時間は下右(0x55)。Shortsのみ既存時間はTOP|END、通常画面の右上。実際のmanifestにsupportsRtl属性なし（Android既定false）。物理左上の指定は守るが、強制RTLで端末/OSがそのENDを左へ反転する場合のShorts時間との重複は未確認。既存の時間表示を別位置に変更してはならない方針から、本レーンでは変更しない。

## 検証結果

- 既存ホストテストを拡張し **557 / 557** 成功。再生中/一時停止/終了、旧新ID・重複動画、500再利用、別ownerの保留通知、タイトル意図保存、非表示/解除/observer merge後の解除、clip/reveal、再生モード設定の再評価、アクセント変更、1x–4x密度、極小枠、異常artless fallback。
- 比較 fixtureは同じactual Java・同じホストモック（Android SDK不要）を用いた決定的な呼出し数。旧版左上座標でない枠 (53,3)-(71,21) → 新版 (4,4)-(23,23)。クリップ状態で10,000回のタイマー発火機会に対し旧 callbacks=10000 / 描画命令40000 → 新 0 / 0。再表示は両方とも4描画命令。これは従来実装のホスト内スケジュール機会比較であり、Android実機FPSや節電の実測値ではない。
- 同条件固定ECJ/D8、実効dev.12 compile-only ABI、API 28 stub、min-api26で独立ヘルパー4型をコンパイル。DEX 11,128→11,552 B (+424B)、method refs120→115、type refs52→53、field refs32→45。JVM class bytes 13,497→14,115。ECJ成功、D8のstub Objectに関する既存warningは両条件同一。最終適用APK/MPPサイズは別の統合検証値を参照。
- Reproduce: `tests/test_indicator_host.py --cache <fixed deps> --source <production PlayingRows265.java>`; `tests/compare_indicator_host.py --cache <fixed deps> --base <dev12 production> --candidate <candidate production>`; `tests/check_native_art.py <applied APK> --baseline-apk <dev12 applied>`. 最後のbaseline比較は両native XMLのバイト一致を要求。貼付け先ローカルパスは任意。
- 実機確認: 全一覧で左上、右下時間/下端進捗/隣の順位/複数選択・視聴済み表示を妨げない。特に最小サイズ/Shorts/ニコレポの通常・compact/キュー、端末の拡大フォント、ダーク/AMOLED/ライト、アクセント変更、急速なスクロールとキャッシュ済みタブの移動、一時停止/復帰/終了。同一動画が複数一覧にある場合の同期、キューの別occurrenceの順序・中立表示、TalkBack・省電力・アニメーション無効、Fold・分割。端末描画、アクセシビリティ、FPS、発熱・電力は未実測。
