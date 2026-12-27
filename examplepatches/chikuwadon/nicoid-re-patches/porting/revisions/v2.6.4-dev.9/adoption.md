# v2.6.4-dev.9 実装・採否台帳（追加開発依頼 §1–12）

承認済みdev.8を基準とする。評価済みのモーション・丸型直線シーク・既存機能を持ち越し、追加仕様を優先度別に判定した。新規採用は実効DEX検証と端末確認を区別する。既存維持と不採用の行を「新実装」「実機合格」と扱わない。

| 優先度/要件 | 今回の具体的実装・採否 |
|---|---|
| P0 §1 12画面/LRUと再読込 | 旧v2.0.1-dev.8の正本・v2.5.0の公開仕様と照合 [履歴](history-cache.md)。現行native Fragment LRU上限12を維持。実効HTTP memory PageCacheの8件を12件にし、total8MiB/各2MiB/TTL30秒・世代・ネットワーク/認証を維持。保存画面とHTTPレスポンスcacheは別。あらゆる画面の無条件12View/動画セッション常駐を採らない |
| P0 §1 creator child再入場 | 実効CreatorChildTabs268 が生存している対象Activityも従来の再launch経路へ渡す原因。exact owner/task・モデル・route・一意性の成立時に元の子画面を再利用し、不成立時は従来経路。戻り/手動更新/新規routeの入口を維持 |
| P0 §1 動画の再利用 | VideoTabInlineController248の小さい旧共用枠が動画情報等の非再生面も同じ枠を消費する問題。既存の実再生セッション上限2と保護対象を維持して、端末のメモリ余裕に合わせ軽量な非playerを適応配分。認証epoch照合。watch bundle内のcookie・sessionURL等の単純複製保存をしない |
| P0 §1 boot/手動更新/選択状態 | 既存の有効期限・無効化世代、選択tab/route、ネットワーク呼出元を保持。旧Activity・Viewを永続化しない。スクロール位置を別画面に転用しない。HTTP diskは旧上限・TTL/完全性を維持。class初期化以前に記録された応答diskをmissとし、短時間の再起動でも初回を旧プロセスの結果で満たさない。実端末での起動初回/戻り/手動更新のHTTP回数は確認が必要 |
| P0 §8 Glass遅延 | 実際のTabPagerのtranslation変化にはScroll/GlobalLayout通知が無い。以前のListView静的採取のままでswipe stageが表示される問題。既存の静的stageを同一root/既存安全判定に通して採取元とし、gesture/commit/clearでdirty/resolveを明示。1dirty frameに一回、Bitmap/配列再利用、動画Surfaceの新規取得なし。上/下配置、複数選択/復元、OFF/secure条件は同じ共通基盤 |
| P1 §2 プレイリスト登録 | 実動画メニューの本来の登録入口とクリック対象の接続を修正。実プレイヤー所有者と動画ID一致時のみ既知再生時間を補完、既存の登録日・投稿日・長さの既知情報を空値で破壊しない。登録・新規folder・通知は既存LocalPlaylists/LocalPlaylistDataで実行 |
| P1 §3 ループ同期 | PlayerPanel311$Stateの独自F0/setRepeatMode/prefs更新がSeriesPlayback側のQueue触れ・設定と上部アイコン経路を飛ばしていた。実repeat stateの単一操作を既存SeriesPlaybackへ集約し、上部からもメニューへ更新通知する。連続/シリーズのU0既存上部仕様を残し、Cast/未準備/失敗条件を維持 |
| P1 §4 全動画メニュー | [player](player/README.md) に再生・一時停止/速度/画質/アンビエント/コメント/loop/連続/shuffle/Cast/全画面/background/popup/mini/マイリスト/とりあえず/プレイリスト/cache/保存/共有/コピー/外部/コメント入力の入口・実装確認・未実機結果。文字列やボタンだけの同期にしない。アカウント、Cast機器、実送信、動画・音声保存の実ネットワークは実機確認が必要 |
| P1 §5.1 Pull to Refresh | SearchSwipe/FeedRefresh209で実native SwipeRefreshLayoutのclass identity、nested scroll・slop・threshold・既存triggerを残す。実drag量の形状変化、一度だけ閾値到達時触覚、Springのcancel復帰、旧リクエストを追加発火しない。システムアニメ倍率/省電力/タッチ探索、非表示停止 |
| P1 §5.1 Loading Indicator | RefreshMotion264は実loading glyphの軽量な形状変形。実更新だけで動く、1Animatorを再利用、非表示/停止で終了。公式MDC widgetを新規同梱したとは言わない。NicoRepoのtop/header二重spinnerを1つにし真の状態テキストとfallbackを残す |
| P1 §5.1 更新/追加/失敗/空→内容 | Refresh192完了のうち空→実データ成功だけ短い局所効果を導入。行のデータ差・refresh ownerを維持し空表示や待ちを強制しない。各adapterに安定IDが無い汎用全行diffを推測導入しない；検索候補とreorderの承認済み局所差分を保持。未知進捗を表示しない |
| P1 §5.2 Swipe Gesture/Pager | 既存の直追従・境界抵抗・左右パネル、確定/取消を維持。縮小/無効設定の尊重と共通effectsによるsettle。静的画像は合格したroute/owner/寸法/世代の保存分のみ、描画前に他window/secure等を照合。hidden Viewを強制measureしない。保存のない画面は旧安全fallback。動画Surface間の偽共有要素化をしない |
| P1 §5.2 タブindicator/add/close/reorder/undo | 既存dev.8のTabMotion241, TabRecovery244, selection/fade, reorderを維持。TabPagerの新有効source通知で複数選択/復元と競合しない。UI全体のtranslateやGesture detectorを追加しない。secureな動画スワイプのプレビューを強制しない |
| P2 §5.3 Scroll/Stretch/慣性 | Native gesture/View の既存スクロール/overscroll/減速/スクロールバーを維持。OSのバージョンとPull/左右スワイプ/Backのownerが異なるので、グローバルなStretch偽装やfriction変更、bar収納を一括適用しない。今回のdrag threshold/return/previewを先に実機確認、端末測定を基に段階適用 |
| P2 §5.3 一覧連続性・並べ替え | dev.8の既存挿入点2,800条件・子View呼出削減−35.3%・反転補間を維持。今回空→内容限定。リスト上の別adapter/selection所有を置き換える全行layout animationはデータidentity/大量更新時の応答性を証明してから。scroll位置を改変する装飾は採らない |
| P2 §5.4 Dialog/menu/sheet/search/Split | 既存dev.8の形状180ms/矢印のみのSplit/ダイアログ/FAB/検索入口・IME・標準Glass/設定feedback/選択状態/件数/復元barを維持。BottomSheet・Container Transformを全ダイアログへ重ねない。既存の画面内検索や入力を巨大なoverlayにするのは不採用 |
| P2 §5.4 通知/キャスト状態 | 既存状態管理/実エラー/スナックバー/Cast menuを維持。実接続変化は実機機器と認証セッションの保証が前提。通信成功をタイマー完了にしない |
| P1 §6 Predictive Back | 新規PredictiveBack264でニコ生の既存Back ownerにAPI34 animation callbackを安全に段階導入。進捗のみ既存純粋header、取消/離脱/再構築/disabledは元状態、commitは以前の1回の戻る処理。API33以下/他Activityは従来。全体のPredictive Back完了ではない |
| P1 §6 共有サムネ/Container Transform | 実効nativeのrow tag videoID+ImageView URL/非同期loader、video details bindのtargetIdは確認したが元/先Viewの同一画像・同一window・loader世代を運ぶhandoffがまだない。次段階としてsource actual videoID/URL/window/route/loader generation一回ticketと正しい受信Viewの照合、取消・戻る・secure・回転のゲートを設計。[advanced](advanced/README.md)。映像を一括撮影/別paneの古い画像を表示する代用は実装しない |
| P1 §6 ミニ/通常/全画面/Surface | MiniSession225$Sessionの既存geometry経路で同じLayoutParamsを書き直す負荷を省く。実再生session・SurfaceKeeper・音声・コメント・ピンチ・慣性は不変。Surfaceを単にコピー/再生成する連続遷移は実機での同一Surface ownership・再生継続の段階確認が条件 |
| P0 §7 seek | dev.8丸型・直線のDrawables/直接追従をそのまま維持、縦棒や波形なし、再生位置のSpringなし |
| §9 共通基盤/容量/性能 | 既存ExpressiveMotion264、ListSignal264、PageGlass257/SelectionSurface263、正確な両ローダーのレジストリを再利用。追加するのは必要なhelper型とMaterial State置換だけ、ライブラリ/リソース追加なし。大きな既存Smaliの複製をSHA固定splicesに圧縮。CPU/GPU/Jank/電力は実機未測定、ホスト操作回数と型/byteのみ別記 |
| §10–12 QA/優先順/完了 | P0→必要P1・独立QA・ソース再生成・実Patcher・CI・容量測定・私用MPP。実機の画面/通信/同期/長時間・機器・旧OSまで合格とは断言しない。残件は具体的に検証手順と記録。main、tag、release/feedは一切変更しない |

公式基準は以前の[Material 1.14.0](https://github.com/material-components/material-components-android/releases/tag/1.14.0)・[Motion](https://github.com/material-components/material-components-android/blob/1.14.0/docs/theming/Motion.md) と [Android swipe-to-refresh](https://developer.android.com/develop/ui/views/touch-and-input/swipe/add-swipe-interface)、[Predictive Back](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture)、[OnBackAnimationCallback](https://developer.android.com/reference/android/window/OnBackAnimationCallback) を参照。公式UI/Composeを追加同梱していない。各具体APIの導入・旧OSguardはlane別README・テストを参照。
