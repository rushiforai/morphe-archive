# v2.6.4-dev.9 — タブ・プレイヤー回帰修正とExpressive拡充

純正nicoid 6.49向け未公開検証MPP。承認済みdev.8 (e2403fc164156961abd4454a97f9026dafe53c51) を基準とする。main/正式・dev公開/タグ/Morphe配信情報/自転車ランv2.0は変更しない。動画のシークバーは丸型つまみと直線、既存再生位置・直接操作を維持する。

## 根本原因と変更

- **タブ再読込**：12枠native LRUは残っていたがHTTP memory PageCacheは8件、動画情報等も実プレイヤーと同じ2枠を消費していた。creator childは生存している同一画面も再launchへ流れる。memory PageCacheを12件（8MiB/各2MiB/30秒不変）、動画/info共用枠をメモリ余裕に応じ2/3/4/6枠（実プレイヤー最大2と保護対象・認証世代維持）、安全な一意・同task・exact route childのみ再利用。native12画面、HTTP応答、動画面、Bitmap previewを区別する。12View/Surface常駐なし。前プロセスの公開検索disk cacheは起動時miss、8件disk容量/TTL/時刻/digest/認証/手動無効化は維持。曖昧routeやOSが破棄した画面は従来再構築を用いる
- **ガラス/スワイプ**：タブtranslationはScroll/GlobalLayoutを起こさず旧一覧描画を保持していた。静的preview stageの同一root/安全性確認と既存描画へのgesture/commit/clear通知。secure/live Surface/WebView保護・色・上下/選択/復元バーは不変。route/owner/寸法/認証・要求世代/寿命を照合。hidden Viewを強制描画しない
- **動画メニュー**：登録入口のつなぎ忘れを修正。実所有View/動画一致時のみ既知メタデータを補完。既存LocalPlaylists/LocalPlaylistDataで登録・重複・フォルダ・通知。loopは独立した更新をSeriesPlaybackへ集約、上部とメニューの双方向更新、実repeat/prefs/連続・シリーズ維持
- **更新と一覧**：既存SwipeRefreshLayoutのclass/閾値/ジェスチャ/通信を残し、drag形状、閾値で一度触覚、cancel復帰、実loading glyph/非表示停止、Animator再利用。ニコレポの二重busy表示を解消、空から実content成功時だけ短い表示効果
- **高度モーション**：ニコ生の既存Back登録を維持したAPI34 Predictive Back進捗（安全なheader局所、commit/取消/stop/rebuild/無効化）。miniの同じLayoutParams再要求を省く。Surface・音声・コメント・慣性・ピンチは不変。共有サムネ/動画詳細Container Transform・Surface間の完全な連続移行は安全な実入口と実機検証を次段階に残す

詳細：[過去キャッシュ履歴](history-cache.md)、[全12節採否](adoption.md)、[ナビゲーション](navigation/README.md)、[共通Glass](shared/README.md)、[プレイヤー23系統](player/README.md)、[更新/一覧](controls/README.md)、[高度モーション](advanced/README.md)。

## 容量と性能（同条件比較）

| 指標 | dev.8 → dev.9 |
|---|---|
| MPP | 11,826,918 → 11,835,059 B (+8,141 B、+0.069%) |
| Patcher2.9.1で同一純正6.49適用の未署名APK | 15,463,653 → 15,471,625 B (+7,972 B、+0.052%) |
| 依存/資源追加 | なし |
| 適用DEX/型総数 | 4→4 / 21,240→21,246 |
| 適用DEX methods refs | [65,535,18,552,65,535,28,505] → [65,531,18,616,65,492,28,673] |
| 内包helper bytes/型/method refs | 9,083,868→9,097,660 B / 6,907→6,913型 / 55,841→55,955 |
| 内包Material bytes/型/method refs | 903,472→903,464 B / 659型不変 / 5,962→5,966 |
| HTTP memory LRU 模擬・12件2巡 | fake source 24→12呼出。実ネットワーク計測ではない |
| 非再生情報面・6情報tab×2巡 | host budget model cold12→6/warm0→6。端末余裕がある時の2→6枠条件付き比較。全12ページ即時復元を保証しない |
| Glass static swipe・同条件仮想540フレーム | 旧540 stale→候補0、6通知/フレームを1無効化・1採取にまとめる、固定寸法で追加bitmap割当0。Android実画素/jankではない |
| 同じmini geometry入力1,600件 | 最終geometry digest一致、layout要求1,407→542（−61.5%） |
| NicoRepo同じ500 busy通知 | header visibility設定500→1。100回loadingでmount後の追加Animator割当0（ホスト） |
| 25型のSmali保守入力 | 完全定義1,741,018 B相当→差分+新規定義135,158 B（−92.2%）。源ファイル格納量、実トークン/利用枠/製品容量ではない |

実端末p50/p95/p99フレーム時間・Jank・CPU/GPU/heap/GC・実通信・電力・発熱・60/90/120Hzの物理描画・長時間動作は未測定。

## 再生成・回帰

overlays.jsonの元定義/差分/再生成定義SHA、重複しない所有者を検証する。版表示を含むhelper19既存型置換・6新規、Material State1型置換。加えてPatcherのDEX配置によるMyPageSite299のswitch payload前の到達不能なnop padding差は他命令を完全照合し別記する。Legacy mandatory-extension一覧に追加6型だけ登録（1,357→1,363）、Material hash/最大長契約のみ両ローダーに同期。既存のCast SDK/legacy prune/bounds/integrityの厳格な検証条件は緩めない。外側root DEX038を維持する。

    r=porting/revisions/v2.6.4-dev.9
    cache=/tmp/nico-verified-inputs
    out=/tmp/patches-2.6.4-dev.9.mpp
    python3 -B "$r/reproduce.py" --cache "$cache" --output "$out"
    python3 .github/scripts/verify_android_mpp.py "$out" 2.6.4-dev.9
    python3 -B "$r/qa/verify.py" "$cache/verified-2.6.4-dev.8.mpp" "$out" --cache "$cache"

同一純正/Patcherの旧新版適用結果がある場合にのみ --applied DEV8_UNSIGNED.apk DEV9_UNSIGNED.apk を追加。純正APK/適用APK/署名鍵は配布しない。端末状態や既存設定・プレイリストを消去して症状を隠さない。

## 実機確認

1. 既存12タブ程度を上下・Glass ON/OFFで往復し、スクロール・表示・通信/更新を観察。30秒超、13画面目、低メモリ/OS破棄、再起動初回、手動更新、アカウント切替。cold/曖昧routeでは再構築あり。複数選択は旧global toolbar ownershipにより離脱時終了、全画面の選択モード復元は未実装
2. メニューの既存/新規プレイリスト登録、重複・投稿日時/再生時間/合計。loopの上下双方、連続/shuffle、動画切替、停止、直近復帰、全画面/popup/mini/background/Cast、他23系統。実送信/共有・アカウント・Cast実機は別試験
3. スワイプ元/先と空白、端抵抗、連打・反転・取消、Glass上下/複数選択/復元。回転/分割/Fold/RTL/拡大文字/テーマ/非表示停止
4. Pull閾値・振動・連続/取消、通信失敗時旧データ/空→表示/追加一覧、ニコレポbusy一つ、IME/scroll。API34以降ニコ生Predictive Back進捗/取消/commit、旧OSのBack、miniサイズ/音声・コメント
5. 全画面Predictive Back、共有thumbnail/Surfaceの新たな持続移行、汎用全行diff/Stretch/bar収納改造は実機根拠も得て次段階。全12常時保持/通信ゼロを断定しない
