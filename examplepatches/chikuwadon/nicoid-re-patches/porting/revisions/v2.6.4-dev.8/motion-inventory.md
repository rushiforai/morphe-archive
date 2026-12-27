# 全画面モーション棚卸し

対象：純正6.49への実効dev.7→dev.8。指示書 `nicoid-re-m3-expressive-motion-policy.md` SHA-256 72dd3c85ca008192b47c41fa94e98712dcb4f64523c6544d887bb5f3d335fac6 のP0/P1/P2全行を照合する。既存実装を残す行は今回その機能の再実装・実機保証を意味しない。採用した変更でも端末画面での確認は必要である。

| 優先度・指示対象 | 既存の実効入口、今回の判定 |
|---|---|
| P0 共通基盤 | 改善：ExpressiveMotion264にFast/SlowのSpatial/Effects・legacy Animation倍率・省電力開始ガード。既存Default/Track維持。形状態のMorphCommand264を180ms化。slow APIは大きい面の将来用、今回のUIで実行したとはしない |
| P1 再生/一時停止 | 導入：PlayerIconsの実Button/ControlRippleとImageViewでglyphの状態モーフ。判定は既存再生状態、同じ入力処理 |
| P1 通常/小窓/ミニ/全画面 | 小窓改善：既存のサイズ移行のカーブ。動画のSurface自体のContainer Transformは不採用（secure/TextureView/SurfaceView、再生セッション・音声・コメント連続性の要件。実機確認なしの移設禁止）。他モード連携は従来維持 |
| P1 シーク | 導入：Media3ControlStyle/RoundSeek308。丸型・直線・元の12/16dp、直接追従、buffer/再生位置の計算を不変。波形/縦棒なし |
| P1 プレイヤー操作パネル | 小窓controls専用Viewの入口のみ改善。既存4sの収納、即時表示/hit-test、再生Surfaceは変更しない。通常/全画面の異なる表示・非表示制御の一括変更は不採用 |
| P2 再生速度・画質・音量・明るさ | 既存VideoMenu274、PlaybackSliderStyle278、公式Slider277等の選択・操作値表示を維持。数値/押下に意味のある既存表現を再利用。動画の実調整値を遅延させるモーションは不採用 |
| P2 連続/シャッフル/ループ/コメント/アンビエント | 既存プレイヤーの実状態、PlaylistQueueD6、AmbientLight、VideoMenu274等を優先。共通MorphCommandの対象部分は改善。個別状態の再実装・二重Toggleは不採用 |
| P2 Cast/バッファリング | CastControls218等の接続状態・既存Progressを維持。Cast実機、通信の成功/失敗/復帰未確認。装飾目的の偽接続アニメーションは不採用 |
| P1 メイン/動画内タブ | 既存TabMotion241の下線トークン維持。新規の適格な設定/ランキング/投稿者リスト入口に短いNative content fade/共有軸。Glass採取中の全リスト変形は除外。動画Surfaceは対象外 |
| P1 タブ追加/削除/復元/並べ替え | 改善：TabRecovery244のUndo通知テキストを軽く表示、復元受付は即時。タブhostや座標・閉じる領域・ドラッグ操作を再アニメーションして以前のずれ/重なりを再発させない |
| P1 動画一覧→動画情報 | サムネイル共有要素Container Transformは保留。VideoRows191と既存の動画情報タブは別の所有者/サイズ/画像ロード世代。元画像/画面の安全な所有や実機連続性を保証する共通経路がないため、ghost/capture追加は不採用 |
| P1 設定/プレイリスト階層 | 導入：入口の方向付き局所alpha/translation。LocalPlaylists/LocalPlaylists$Page の確定済みforward/back操作のみ、restore/reorder/queueは除外。反対方向の戻り |
| P1 戻る | OS/既存Backルーティングを維持。Predictive Back API33+のcallbackを別に登録しない（旧ターゲットに重複Backの回帰報告あり、commit/cancelと既存タブhostの受け渡し設計が必要、API34+実機未確認） |
| P2 回転・分割・Fold | detach/再構成で演出を終了し新しくレイアウトを奪わない。物理Surfaceの継続移行は実機確認待ち、補間を強制しない |
| P1 複数選択 | 導入：SelectionD4/BulkSelectionの実mountでテキスト/操作部入口。SelectionD4$Header件数即時更新＋局所表現。Glassバー背景/Insets/選択数を不変 |
| P1 ︙/Split | 改善：既存のSplitState44の確定状態に接続し、InfoSplitLayout265$Chevronだけ変形。InfoSplitGlass265の非対称な背景と操作面が180°回転しない。︙の既存popup/戻る/アンカーを改造しない |
| P1 ダイアログ/入れ子 | 既存DialogEntrance264/FlatUi191のSpatial/Effects分離とGlass windowの除外を維持。MorphCommandの短い状態変化は共有。旧ダイアログを別のwindow/sheetに変えない |
| P1 Bottom sheet | 実効UIのメニュー/ダイアログを無目的にBottomSheetへ置換しない。IME・Glass・操作領域・戻るとの適合する対象と実機の検証が条件。ドラッグ追従を遅らせない |
| P2 検索バー/候補 | 改善：FeedLocalSearch259の局所入口のみ、IME要求は既存順序のまま。SearchSuggestions$CandidateAdapterで同一候補リストのコピー/再通知を省略、順序/異なる候補を保持。強制的な全画面検索への変更なし |
| P2 スナックバー/FAB | TabRecovery244を改善。既存FabMenuMotionD4の形・回転・反転・入力所有者を維持。装飾用FAB追加なし |
| P1 設定スイッチ/選択ボタン | 既存GestureMaterialSwitch286/DialogSwitches289/ExpressiveControl264等を維持。共有MorphCommand264の接触反応を短縮。設定の実状態・高さ・触覚不変 |
| P1 設定スライダー | OfficialSlider277、既定値の表示、既存近傍吸着/触覚を維持。再生シークへの吸着を流用しない |
| P2 設定依存項目/検索結果 | 既存検索・階層を維持し新規適格入口で内容fade。ListView全行の連続展開やスクロール遅延を発生させるアニメは不採用 |
| P2 テーマ/設定入出力 | 既存テーマ、エクスポート・インポートの成否表示/エラー診断を維持。Activity再生成中の全画面色レイヤーはGlass座標/復元と競合、安易な進捗捏造も不採用 |
| P1 動画一覧/マイリスト/履歴/関連動画 | 既存adapterのデータ/scroll/選択を保持。今回の検索候補差分/選択表示とreorderを改善。全動画リストへ安定IDを推測導入しない；Add/delete/sortの汎用diffはID契約・非同期更新・既存scroll復元の再設計なしには危険 |
| P1 プレイリスト並べ替え | 改善：ReorderMotion98の表示中座標の継承、指判定で不要配列とchild走査削減。DBと並べ替え確定は不変 |
| P2 登録/お気に入り/再生中 | 既存VideoMenu274/プレイヤー/選択状態とExpressiveControl264を維持、MorphCommandの状態反応のみ改善。登録成功をアニメ完了条件にしない |
| P2 合計時間/件数 | 改善：SearchCount221、SelectionD4$Headerの件数即時変更/状態表現。欠損時間を補間/生成しない。既存総時間/投稿日計算維持 |
| P2 読み込み/空状態/復帰 | 既存NicoRepoProgress285/CacheProgress/Progressドナーの本当の処理状態維持。新Expressive LoadingIndicatorの全画面追加は実効donorに必要資源/APIとライフサイクルの整合が未確認で不採用。停止中の装飾ループなし |
| P2 コメント入力/投稿 | ComposerSliders277等と既存IME/二重投稿防止/失敗保持を維持。投稿DOMやIMEテキストをfade/translateで覆わない。未確認の外部サービス応答を成功としない |
| P2 WebView/ニコレポ | ニコレポの現地検索入口改善。マイページWebViewの既存認証/ナビ/接続/読み込みを変更しない。WebのCSSや外部ページに強制モーションを加えない |

## 公式のAPI、バージョンと判断

- 開発時点の公式 [Material Components for Android Releases](https://github.com/material-components/material-components-android/releases/tag/1.14.0) 最新安定は1.14.0（2026-05-13）。この版は従来の実効ドナーに使用している。全コンポーネントのランタイムがそのまま含まれるという意味ではない。
- [MDC Motion](https://github.com/material-components/material-components-android/blob/1.14.0/docs/theming/Motion.md) と [トークン原本](https://github.com/material-components/material-components-android/blob/1.14.0/lib/java/com/google/android/material/motion/res/values/tokens.xml) を既存共通実装の基準にする。
- [Compose MotionScheme](https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme)、[AndroidX DynamicAnimation](https://developer.android.com/jetpack/androidx/releases/dynamicanimation)、[View Transitions](https://developer.android.com/develop/ui/views/animations/transitions)、[Predictive Back](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture) の考え方を基準にする。Compose専用APIや不足した汎用AndroidX型は呼ばない。Shared Axis相当の局所View遷移は独自軽量実装であり公式MaterialSharedAxisの導入ではない。
- [ValueAnimator](https://developer.android.com/reference/android/animation/ValueAnimator): areAnimatorsEnabledはAPI26、getDurationScaleはAPI33。API26～32へgetDurationScaleを直接呼ばない。legacy View Animationは公開Settings.Global、ValueAnimatorはシステムの自動倍率。PowerManagerは開始時だけ問い合わせる。
- [Morphe Patcher 最新正式 v2.9.1](https://github.com/MorpheApp/morphe-patcher/releases/tag/v2.9.1) を同一純正APKで使用。追加の依存なし。
