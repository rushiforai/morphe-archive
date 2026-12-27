# 共通の不定進捗モーション
v2.6.4-dev.13固定MPPの実効4DEX、27レイアウト32個のProgressBar、52 app-owned参照元型/119メソッドを起点とする。アプリ側の真正な非確定読み込み中表示を、dev.11のPull-to-Refreshの既存塗り形状に統一する。不要な独立モーション・偽の進行率を追加しない。

## 実装
- `LoadingMotion314`: 同じ1,400ms、circle→rounded square、90度対称回転、FastEffects、軸・サイズ係数・cornerを既存RefreshMotion264のloading描画だけ共通化。PTRドラッグ、距離、閾値、haptic、return、owner.refresh状態は変更なし。
- 既知の真のindeterminate ProgressBarに限定。既存純正のView、id、LayoutParams、visibility、再生・seek・buffer/prepare callbacksを維持し、Drawableだけ交換する。追加の共通factoryはnicoRepo/shorts/cache copyの旧円形factoryで使用する。アプリ所有の「別アプリで開く」候補取得UIのProgressBarにもcircular()で接続する（OS chooserやCast SDK、外部起動処理は変更しない）。実ソースの stock/activity/list entryで6既知ID・exact ProgressBar class・isIndeterminate()全条件を要求する。SeekBarやSDKのMaterialProgressIndicator/任意subclassを対象にしない。初回レイアウトの既知child探索のみ、毎frame走査しない。
- 動画情報pending本体と旧WRAP_CONTENT fallback: 同じテーマ色・glyphで可視文言「動画情報を読み込み中…」を除去し、元の翻訳済み説明/動画IDはcontentDescriptionで維持。実root/viewport/A11yのdev.13修正はそのまま、本文成功時のhandoff前にglyph周期をfreezeし、既存120msの視覚専用alphaのみ。元一覧の再露出や元動画Surfaceの操作は追加しない。
- 投稿者のシリーズ/ショート/フォロー中チャンネル/マイリスト、動画情報シリーズ/階層/ショート、アカウント/マイリスト検索、チャンネル/追加取得、フォロー一覧、動画タグ、コメントフォント、NG更新、ニコ生の番組情報/取得中、WebViewの初回通知、動画情報内コマンド読み込み表示を共通化。既存の本物の取得状態でのみ装着し、既存のstatus/error/empty/retryの更新・クリック・非同期ownerは維持する。一般待機本文は見た目の文字列を除去し説明を読み上げに残す、操作・特定の作業名と件数はglyphと並べて保持。
- 各active ownerにつきPaint1/ValueAnimator1。描画中にアニメータの起動、ネットワーク、View走査・Bitmap確保、毎frameのGlassdirty発行はしない。Drawable callback/owner/visibility/attachとAndroid Animator scaleを確認、attach/layout listenerを見失ったら終了する。systemEnabled毎frame、電力/アクセシビリティは1秒に一度の再照合。非表示/離脱・Drawable置換・テキスト状態変化・完了時に停止し、描画用手渡しfreezeはフェーズを静止。無効時は静止した同shapeを表示し読み込みを継続、再表示で再評価する。
- TextWatcher callback内ではwatcherリストを変更せず、既存の他listenerに影響しないよう解除をpost。元のdrawable/説明所有者と同一の時のみ復元。相対位置でRTL対応。認証処理やAPI/session、12画面LRU/64論理タブ、seek丸型・直線、動画再生やコメント処理は変更しない。

## 明示的な例外
- 真の数値・進行率・転送量・シーク位置/バッファ範囲/WEBページの実％、線形ProgressIndicatorは元の確定的表現、コード・計測を維持。ベンダーSDKのCastメディア選択/接続・SSO・OS所有画面を無理に上書きしない。Castのアプリ所有receiver選択app entrypointのみ、後段LateCastIntegrationが実際に適用する型の既存id=0x7f080160のindeterminate表示に共通処理を接続する。stock method-deltaの死んだ重複差分は置かない。実ログイン確認の表示/状態は別レーンの検証済み認証処理へ委ねる。ミニプレイヤーのタイトル未取得文字列は再生のbuffer状態と別であり、文字列のみを理由に永久loadingのアニメーションは開始しない。実playerのバッファ表示側で対応。
- NicoRepoはすでに実loading progressを1個持ちPTR時にその重複を抑制するため、ステータス文言にもう1個glyphを加えない。
- 新依存はなし。新規型はLoadingMotion314のみ。既存公式Circular/Linear donorは他用途との互換性のため保持。配布MPPの全DEX参照上限、追加型登録、実機依存関係の適用・回帰は最終統合で検証。
- レンダリング実機（Android 17/8以上、60/90/120Hz、Fold/split landscape、dark/AMOLED、Glass両状態、TalkBack、scale0/省電力、通常/全画面/小窓/buffer/seek、ネットワーク失敗・連打・Back/タブキャッシュ再利用）未測定、ホスト検査の結果と区別する。アニメータ単体の時間・割付は帧時間/FPSそのものではない。
