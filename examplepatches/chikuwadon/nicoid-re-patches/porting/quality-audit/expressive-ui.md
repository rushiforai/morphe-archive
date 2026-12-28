# Expressive UI の採用判断

2026-12-25 時点の設計ガイド。**まず、何の操作を見つけやすく、区別しやすく、または中断しやすくするかを一つ決める。** 新機能も既存部品の改修も、色を揃えるだけで終わらせず、公式部品・状態・動きのうちその目的に合うものを実装し、最終適用 APK の入口で確かめる。候補数は達成指標ではない。

## 何が利用できるか

| 層 | 確認結果 | このアプリでの使い方 |
| --- | --- | --- |
| [Material Design 3 カタログ](https://m3.material.io/components/) | 仕様があること、Android Views が提供すること、実アプリで使えることは別。例：[Split Button](https://m3.material.io/components/split-button/overview) は Views 対応だが、[FAB menu](https://m3.material.io/components/fab-menu/overview) は Compose 対応・Views 専用部品なし | 最後の列で公式実装・軽量な独自実装・未採用を区別する |
| [MDC-Android 1.14.0](https://github.com/material-components/material-components-android/releases/tag/1.14.0) | Views 安定版、ライブラリ最小 API 23。Expressive のリスト、ボタン類、FAB、トップバー、ナビ、検索、進捗、スライダー、タイポグラフィ。Views 版は[保守フェーズ](https://github.com/material-components/material-components-android/blob/master/docs/getting-started.md) | 既存の Activity テーマをグローバル置換しない。部分 donor の実際の型・メソッド・リソース ID・styleable・テーマ・API ガードを先に確認 |
| [Compose Material 3](https://developer.android.com/jetpack/androidx/releases/compose-material3#1.5.0) | Android 向け安定 1.5.0、同日時点の先行版 1.6.0-alpha03。SplitButton、選択チップ、選択型メニュー、リストなど。安定版内でも LoadingIndicator、MaterialShapes、AppBarWithSearch などは実験 API | 設計と状態の参照先。ComposeView、Compose runtime/compiler、Wear 版の導入は本方針の前提ではない |
| [AndroidX DynamicAnimation](https://developer.android.com/jetpack/androidx/releases/dynamicanimation) / [Graphics Shapes](https://developer.android.com/jetpack/androidx/releases/graphics) | 前者の安定版 1.1.0、1.2.0-rc01 は先行版。後者の graphics-shapes は安定 1.1.0 | 孤立・縮小されたクラスを汎用 ABI とみなさない。単純な角丸遷移にポリゴン用ライブラリを追加しない |

### 実効入力

基準は dev `84a6d7d0644dbdd55e5a00636b3b85807c4dad2f`。純正 6.49 + [dev.3 固定 MPP](../revisions/v2.6.4-dev.3/README.md) の適用 APK (SHA-256 `a5fc286d3690c9bffd9c63bbbefd2ff7298c78b5471f84596b7225b0bf3c9104`) の全4 DEX（8,568 / 2,047 / 7,309 / 3,306）・計21,230定義型を確認した。以下は名前の部分一致による依存判定ではなく、実際の定義・既存の導入口を基にした**変更前の棚卸し**である。描画結果や新候補の合格ではない。

- `com.google.android.material` の非隔離領域に `button.MaterialButton`、`button.MaterialButtonToggleGroup`、`slider.Slider`、`shape.StateListShapeAppearanceModel` がある。スライダー・トグル側は過去に専用に縮小されており、全1.14.0 APIの互換実装ではない。
- Switch、CheckBox、Circular/LinearProgressIndicator はそれぞれ専用名前空間で再構築済み。各部品の親、反射、資源と API 24 以上の既存 factory 条件まで含めた根拠は[donor の部品別記録](../revisions/v2.6.3-dev.8/material/README.md)参照。SpringAnimation/SpringForce の定義は materiallinear/materialprogress/materialprobe の隔離名前空間にのみある。
- クラス名として非隔離の MaterialButtonGroup、MaterialSplitButton、LoadingIndicator、Chip、FloatingToolbarLayout、DockedToolbarLayout、NavigationRailView、TextInputLayout、一般用途の MotionUtils や Compose の Composer/ComposeView は見つからない。クラス名の不在と、R8後の同等処理の不在は別。後者は呼出し元・描画を確認する。
- 新しい AAR を入れる前に既存 factory / owner による相当実装を試す。次に候補 MPP だけでなく、適用 APK の invoke/資源・fallback・追加 DEX 参照数と各上限、圧縮前後バイト、適用時間を比較する。同梱の証明だけでは採用済みとしない。

## 画面別の採用台帳（dev.3 基準）

「採用先」は設計判断で、実装済みの意味ではない。個々の後続候補の変更型・試験結果・未確認事項はその版の README を正本とする。個別の公開・タグや依存追加をこの台帳だけで承認しない。

| 部品・状態 | 既存の入口 / 基準 | 採用先・保留理由・確認 |
| --- | --- | --- |
| 主/副ボタン、Split、トグル、アイコンボタン | 動画情報 `InfoSplitLayout265.install`、`InfoSplitGlass265`、プレイリスト `PlaylistSplitD6.mount`。二つの入口を持つ View 版は既存、公式 MaterialSplitButton そのものではない | 優先：先頭は直ちに再生、末尾のみメニュー。展開/解除に形か矢印で応答。押下中/選択中/展開中は別。主副を入れ替えず、同じタップで二つ発火しない |
| Button group / segmented / filter・input chip | `FeedMaterialButtons276`、`GlassMaterialSegments281`、`VideoMenu274`、`SearchFilters`。MaterialButton/ToggleGroup の既存経路と、通常の View による群を区別 | 排他的な品質等は単一選択、ループ等は独立スイッチ。設定と絞込にチェック/輪郭で状態差。独立アクションを選択群にしない。無効/長押し、幅不足の overflow、RTL、連打を確認 |
| FAB、FAB menu、floating/docked toolbar | `FabMenuMotionD4.animateTo/stop`、`PlaylistMenu262`。View の独自メニューあり。公式 FAB widget と FAB menu は別物 | 採用先：プレイリストのアンカーから開閉、複数選択に既存の固定アクションバーを使う。FABを多段常設しない。端・回転・スクロール・Backでアンカーとフォーカスを戻す。公式ツールバー追加は部品と資源の費用に見合う場合のみ |
| 選択バー、トップバー、タブ、ナビバー、drawer/rail | `SelectionD4`、`SelectionSurface263`、`TabMotion241`、`ToolbarGeometry213`、`DrawerGlassD4` | 選択数/終了/全選択を識別。移動方向は操作に合わせる。既存のタブ・Back・上下インセットを二重化しない。Rail/ナビバーへの全置換は保留：Fold/分割で横幅を奪う。両ペインの到達性・一覧幅で再評価 |
| 表示切替、ラジオ、チェック、設定スライダー | `GestureMaterialSwitch286`、`DialogSwitches289`、`RankingMaterialCheck44`、`OfficialSlider277`、`SettingsValueStyle246` | 実効 donor を優先。トグルには役割を一つ、範囲と現在値を読み上げる。設定の吸着・触覚を保持し、動画シークには持ち込まない。押下フィードバック自体で二重に振動させない |
| 再生・コメント・ミニプレイヤー | `PlaybackSliderStyle278`、`CommentSlider279`、`ComposerSliders277`、`CommentMotion`。再生時計と操作 UI は別 | シーク/コメント設定のドラッグは直接追随、完了時のみ確定表示。動画 Surface・コメントストリームへの一括拡縮/フェードは不採用。停止中、復帰、音声のみ、タブ継続、IME取消で元状態を守る |
| メニュー、サブメニュー、dialog、sheet、scrim、tooltip | `UiDialogs`、`DialogShellPilot287`、`DialogFooter263`、`DialogCommandCompat283` | アンカーと開閉の関係を表す。選択メニューは radio/check、実行項目は通常ボタンとして案内。既存 dialog/popup を理由なく sheet に変えない。IME・連打・外タップ・Back取消、戻り先、DPADで確認。tooltip はラベルの代用としない |
| 検索、テキスト入力、フィルター | `BrowseSearchUi293`、`SearchRange`、`FeedLocalSearch259`、`DialogInputs` | 主操作はすぐ入力可能にし、焦点・ヒントと入力済みを区別。大画面の docked/expanded search は IME・復帰・履歴維持が前提。Compact 検索を全画面演出に置き換えない |
| リスト、区切り、カード、carousel、項目移動・選択 | `VideoRows191`、`Ranking190`、`HistoryBulkSelection`、`PlaylistQueueD6`、`ReorderMotion98` | グループ形状は先頭/中/末/単独と選択が読める場合のみ。再bindで形/alphaをリセット。順位の重ね表示、サムネイル、日時、列数、スクロールを維持。全面card化・carousel/parallaxは横幅・情報密度・視線を損ねるため既定不採用 |
| 通知バッジ、My Page、サービス入口、強調文字 | `MyPageLayout298`、`MyPagePalette298`、`MyPageRoutes298`、`SettingsValueStyle246` | 通知は色だけに頼らず未読の意味を付与。選択/数値を局所強調しても行高や表示項目を減らさない。プロフィール/一覧に装飾用の文字軸アニメーションや新規フォントを加えない |
| 進捗、loading、pull-to-refresh、インライン通知/snackbar | `NicoRepoProgress285`、`CacheProgress`、既存の更新ジェスチャー。既知/未知の進捗は区別。Linear/Circular donor は LoadingIndicator と別 | 不明な残量を偽の百分率にしない。短い待ち・有意な局所の真の loading が候補。全行の波形や常時回転は不採用。既存の進捗配線で wavy の有無を確認してから選ぶ。更新重複・非表示時の停止・失敗再試行・読み上げ過多を確認 |
| 日付/時刻/scroll picker、ページ/ペイン固有の遷移 | `SearchRange` 等の入力は対象値に合う場合のみ。動画やコメントの連続位置指定は時計入力と異なる | 選択肢が少ない既存メニューを wheel picker にしない。順位/履歴の閲覧中にシート・サイドパネルを追加しない。数値範囲の誤選択、片手操作、キーボードの到達性に問題が再現した時に再評価 |
| 形状 morph、focus ring、押下・hover・無効 | stateful な MaterialButton / ShapeAppearanceModel の部分実装、platform RippleDrawable、個別描画 | 優先：状態に意味がある1部品から、外側のGlassとは独立した角や表示マークの遷移。半径補間は polygon morph ではない。形ごとの Path 再生成や35形状の新規同梱は不採用。DPAD/キーボードには背景色だけでなく視認できるフォーカス |

## 動画シークの不変条件

シークバーの丸型つまみと直線バーは仕様として固定する。縦棒型つまみや波形は採用しない。ドラッグ中は指に直接追従し、位置更新にSpringを適用しない。実際のシーク、ライブ/シーク不可判定、バッファ範囲、アクセシビリティ、通常/小窓/全画面の契約を変更しない。形状・色・強調・再生/一時停止の表現は既存内容の状態に従う。

## 動きの契約

[MDC の設計解説](https://github.com/material-components/material-components-android/blob/1.14.0/docs/theming/Motion.md) と [Expressive の固定トークン](https://github.com/material-components/material-components-android/blob/1.14.0/lib/java/com/google/android/material/motion/res/values/tokens.xml) が基準。設計解説中の既定表には Standard の値がある。プロジェクトが軽量に近似した動きは公式 widget/AndroidX `SpringAnimation` の採用と呼ばない。

| 速度 | 空間（stiffness / damping ratio） | 効果（同左） | 利用例 |
| --- | --- | --- | --- |
| Fast | 800 / 0.6 | 3800 / 1 | 形・矢印、局所の状態変化 |
| Default | 380 / 0.8 | 1600 / 1 | アンカーからのメニュー・バー |
| Slow | 200 / 0.8 | 800 / 1 | 大きい面の遷移。動画本体を動かさない |

- spatial は位置・拡縮・回転等。effects は alpha・色で、値域を越えず反転しない。開閉・切替は共通の所有者が現在値から反転/再目標化し、入力結果はアニメ終了を待たずに確定する。効果値や制約のある半径・サイズを負や範囲外にしない。
- 要素の置き換えには必要な側だけのフェード、同一階層の切替には短い fade-through、階層移動は共有軸、同じ要素の拡大表示は container transform が候補。単純な popup を大画面遷移にせず、予測型 Back の進行中/取消では OS と競合する独立アニメーションを起動しない。
- 連打・反転は古い完了処理を無効化。detach、無効化、回転、別 window、recycle 時に listener/予約を解除する。アニメ倍率0・省電力・非表示では不要な運動を停止して最終状態を反映。読み上げやクリックを装飾の終了条件にしない。
- 実効の共通 `ExpressiveMotion264` のSpatial/Effectsを優先する。手動時間補正はlegacy View Animationだけに `duration(View,long)` を用い、ValueAnimatorの自動補正と重ねない。省電力判定は開始時に限定し、毎フレームのIPCを避ける。
- システムが刻むフレームの経過時間を使い、固定16msやフレーム数で進行させない。動画再生・画面外で強制的に高リフレッシュレートを要求しない。Glass採取をアニメごとに増やさない。セキュア面/他window/別paneを撮らず、API・性能で適切な既存背景へ落とす。

## 採用判定

1. どの入口の操作が改善するかと、未導入/既存/部分導入を記録。公式型を使わない場合も、役割・状態・焦点・中断時の扱いを明記する。視覚高さはコンパクトに保ち、ヒット領域は原則48×48dp以上、隣同士で重ねない。
2. ライト/ダーク/AMOLED・アクセント・Glass ON/OFF、RTL・文字拡大・TalkBack・DPADの役割/選択/無効/順序を確認。既存の余白、テーマ色、明暗・高コントラスト、色以外の手掛かりを保つ。表示用語は「デフォルト」。
3. 倍率0/通常、連打/中断/再表示、回転・分割・Fold両幅、通常/全画面/ミニ、バックグラウンドで対象操作を試す。Android 8以降は機能とAPIで分岐し、Fire OSを理由とする例外や専用必須検証枠を増やさない。メニューとBackの競合等の具体的不具合は端末名で捨てない。
4. A/B は同じ純正APK・同じ設定・データ、60/90/120Hz等の**実際に選択できた**レート・端末・温度・省電力状態を記録。タップ→初回表示と完了、フレーム期限超過率/長い停止、割当、MPP/適用APK各バイトを比較する。周期は約16.7/11.1/8.3msだが実期限は[FrameTimeline等](https://developer.android.com/topic/performance/issues/render)で確認。動画とUI、オフスクリーン描画と人が見る画面を区別する。
5. 最終MPPと実APKでの到達、型・副作用・代替処理、変更と無関係の資源/再生の不変性を検査。実機描画未確認を明示。機能追加と同じ差分単位で戻せるようにし、評価を公式導入/軽量実装/既存/不採用理由/実機待ちに分ける。

### v2.6.5-dev.9 の追加採用

動画情報の既存実行メニューには、実際の MaterialButton の
ShapeAppearanceModel を使う上下のグループ形状を適用する。
表示される先頭/末尾だけ外側20dp、内側8dpとし、欠けた選択肢も考慮する。
既存のフォーカス輪郭・無効/通常状態・クリック・文字色・ヒット領域を維持する。
既存 Material の背景を所有する場合に限定し、独自 View の代替経路は変更しない。
これは公式 MaterialButton の形状API活用であり、MaterialButtonGroup 型の導入ではない。
実機の形状・アクセシビリティ・Glassとの重なりは確認待ち。

### v2.6.5-dev.10 の追加採用

投稿者ページのShortsとシリーズページの連続/シャッフル再生には、
既存のExpressiveControl264.checkの実効Materialチェックボックス経路を使用する。
既存の文言、チェック状態、保存キー、順序、イベント配線、配色の適用処理を維持する。
アニメ無効時と非対応条件の既存fallbackも維持し、最小操作寸法を共通化する。
独自チップ背景を持つプレイリストのチェックボックスはこの変更から除く。
大画面、文字倍率、明暗、状態・再生操作の実機確認が必要。
