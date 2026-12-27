# 高度遷移の段階導入（dev.9）

基準は dev.8 `e2403fc164156961abd4454a97f9026dafe53c51`。既存のナビゲーション/再生処理を所有したまま、アニメーションを独立させる。今回の実装は2件で、以下の後続段階を恒久的な不採用扱いにしない。

## 1. Predictive Backの実イベントを受ける最初の画面

適用APKのバイナリManifestを確認したところ、targetSdk 29だが画面単位でBack opt-in済み（NicoidTopActivity、NicoidVideoActivity、NicoliveActivityなど）。実効`NicoliveActivity.registerBack275/unregisterBack275`は既存API33 callbackを使用しており、`onBackInvoked`→既存`onBackPressed`が唯一の遷移所有者である。`VideoTabInlineController248/VideoBack`も別の既存所有者で、今回変更しない。

- **実装**：`PredictiveBack264` は既存のニコ生Activity登録箇所で、API34以上だけプラットフォームの `OnBackAnimationCallback` に同じpriority=0で置換する。直接API34型を低APIからロードせず、反射APIの利用に失敗した場合はAPI33の従来経路。登録後に例外になれば同じcallbackの解除を試み、解除が不確実な場合は追加登録しない。停止時の解除失敗は登録を保持し、復帰時に再解除または同一adapterを再有効化する。別の登録レイヤーやManifest変更はない。
- ニコ生の視聴画面から番組一覧へ戻る際の既存タイトルだけをシステムからの進捗で8dp以内、alpha最大15%の範囲で変化させる。root、ヘッダー背景、画面キャプチャ、プレイヤーSurface、コメントpane、レイアウト値の変更はなし。通常のcommitは元のhandlerへ同一proxyを渡す。キャンセル、方向反転、detach、Back、別windowへのfocus移動、再構築、回転、全画面化、stop、destroyでは復元する。視覚効果無効/省電力開始時/タッチ探索/secureは既存動作のみ。進捗中の動き無効化と別所有者による属性変更も検出する。
- **限定**：これは本物のAndroid API34 gesture progress/cancelに応答する局所モーション段階であり、背後画面の実プレビュー、全画面Predictive Back、動画Surfaceの変形ではない。OSがgesture progressを届けるか、端末でどう見えるかは実機要確認。Android 13以下は従来動作。
- 公式：[Predictive Back](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture)、[OnBackAnimationCallback API34](https://developer.android.com/reference/android/window/OnBackAnimationCallback)、[OnBackInvokedCallback API33](https://developer.android.com/reference/android/window/OnBackInvokedCallback) 。既存のAndroidX/Activity/Fragmentの呼出しと競合させない。Android15以降のシステムBack-to-home等そのものと区別する。

次段階の主画面/動画情報タブでは、`VideoTabInlineController248.registerBack248`（mount/foreground一致）、独立の`VideoBack`（現在ActivityのBackを実行）、`MultiTabs227` の現在タブ/戻り先確定を同一トークンの開始・取消・確定に接続する。進行中に別タブ/route generation/raw view が変わったらvisual leaseだけを失効させ、古い画面の復元や再マウントを行わない。動画とコメントの領域を除き、実際の直前タブを安全に表示できる場合から対象を広げる。従来のBack優先階層・IME・ダイアログ・複数選択・二重Back仕様の確認が次段階のゲートとなる。

## 2. 動画Surfaceを触らずに既存モード間遷移の負荷を下げる

既存 `MiniSession225$Session.apply(F)` は fraction から高さ/上margin/ミニchrome alphaを決める。元は前回**描画済みView高さ**との比較であり、異なる入力時刻で同一目標がレイアウト前に連続すると再度setLayoutParamsを呼ぶ。dev.9は直前の要求済みheight/topMargin/gravity三値と比較する。未設定または値が違う時は従来通り反映。初回、回転、ウィンドウ寸法変更、浮動モード、設定画面、shade/row alpha、計算・丸めは保持する。動画View/TextureView/SurfaceKeeper、Media3PlaybackHandoff、RetainedPlayback、再生時計、音声、コメントとMiniSessionの送受信は変更していない。

- 実smali `apply(F)` を親/新規別々に取り出しDEX化し、JVMに投影。1600入力（重複値、未実施のlayout traversal、寸法変更、settings/floating枝）で全結果digest **4789198160590213575一致**、setLayoutParams要求 **1407→542（−61.5%）**。端末のフレーム/電力/音切れの測定値ではない。この既存fractionの所有者を維持し、不要な再レイアウトだけを抑える。
- 公式：[SurfaceView](https://developer.android.com/reference/android/view/SurfaceView)、[View transitions](https://developer.android.com/develop/ui/views/animations/transitions)、[Activity shared elements](https://developer.android.com/develop/ui/views/animations/transitions/start-activity)。Surfaceは別のsurface合成や再生成が伴い、Viewだけのscale/fadeと同一ではない。

次段階は既存`MiniState225.fraction`と`MiniSession225$SurfaceKeeper`（TextureViewのSurfaceTexture取得/復元）、`PlaybackTransfer221.capture/restore/prepared/complete`（通常/外部小窓）、`PlaybackPresentation.toggleFullscreen` の所有者をそれぞれ分離して、audio session ID、video ID、surface generation、再生intent、現在位置の引継ぎのテストを実施する。**同一Surfaceの確認ができた場合だけ**、既存ownerがapply/layoutする非動画chromeに連動した連続モード遷移を追加する。異なるwindowやSurfaceの場合は物理Surfaceをghostへ複製せず、実出力準備を確認した後に非動画chromeを連動させる。旧画面の黒/静止フレームを捏造しない。無理な再親化、SurfaceControl/PixelCopyでの強制取得、再生停止からの自動再開、コメント時計の演出用進行は禁止。

## 3. 共有サムネイル → 動画情報のContainer Transform（次の実装段階）

適用6.49の`e.e.a.b0.getView`で行tagは実video ID、ImageView 0x7f0801b2はthumbnail URL tagと`y0.a(ImageView,I)`の非同期ロードを所有する。再利用行の画像/IDを別要求に流用してはいけない。動画情報bind (`VideoInfoUi.bindStatistics`→`VideoDetails.bind`) のBundleにはvideoIdがあるが、`ThumbnailCorners.findLargeArtwork`は画像を幅/比率/面積で探索しており、映像の正しい所有者と同義ではない。`TabRoutes228`→`VideoTabInlineController248.open/route`はActivity/ID/タイトル/モードを渡し、クリック元ImageViewを持たない。通常/従来方式、同一tab、新規tab、Activityまたぎの全入口で共通のgeometry ticketが現時点では存在しない。

恒久見送りではなく、次回は下記の**計測可能な小さい段階**を実装・検証する。

1. 実際のnative OnItemClick（一覧固有）で、クリック対象の実video ID・当該ImageViewの現行URL/画像ロード世代・activity/window identity・現在tab route generation・表示済みの矩形を観測する。読み取りだけの1回限りのticket。ネットワークやファイルへ送らず画素を保存/取得しない。選択モード/長押し/動画直再生/外部Linkはticketを発行しない。ゲートのfixtureには連打/recycle/スクロール/並替/別動画同時requestを含む。
2. 同一window、同一tab世代、同一video ID/thumbnail identityを正しいdestination ImageViewの**ロード完了時点**で照合する。目的の画像でない幅・比率による探索は使わない。源と先の矩形を両者の親clip、折り畳み/分割・insets・RTL・拡大文字内で検証。切替した、遅れた、secure、見えない、loader失敗、scale 0、別画面/ownerなら消費して即時通常表示。既存ロードやナビを演出待ちにしない。
3. まず一つの同一window native一覧→情報入口に限定し、正確に同じ画像が所有する通常Viewの位置/サイズの連続変化を採用する。既存の `ViewOverlay`/ `ChangeBounds` 相当の経路を検証するが、別ペイン・別window・Surfaceを捕捉しない。画素のghost/copyを試験せず追加しない。cancel/detach/recycle後に持続するoverlay・listener・参照はゼロを必須とする。実機で元画像→先画像の連続性を確認できた入口だけ拡張する。
4. 戻りはまだ再利用されていない元行が確かめられるときのみ反転。元画面/行が存在しないときは通常の戻り動作。異なるActivityのshared elementはwindow opt-in、既存finish/launchフラグ、destinationのasyncロードが別契約であるため、同一windowの合格後に独立検証。

今版では誤った画像の表示・別pane捕捉を回避し、未実装の共有遷移を成功と報告しない。この段階表と合格条件を次MPPの作業入力として継続利用する。

## 検証

```sh
python -B advanced/qa/test_advanced.py BEFORE_MINI_SMALI AFTER_MINI_SMALI LANE_DEX ENJARIFY_ROOT SMALI_CLASSPATH ECJ_JAR NEW_WORK_DIR
```

実効候補の新しいBack型をDEX→JVM投影し、API33/32、通常commit、progressと左右方向、cancel、連続ボタンBack、既存のdelegate、detach、別owner、secure、省アニメ、進行中の抑制、focus、回転時のcleanup呼出し、登録・解除例外をAndroid doublesで検査（38件PASS）。Miniの前後比較は上記1600入力。実機のgesture dispatcher順序、描画Surface、実映像/音声、キャスト、FPS、電力は未検証。

### 実機確認条件

- Android 14以降のジェスチャー操作でニコ生番組を視聴し、左右端からゆっくりBack→半分で停止→戻して取消。タイトルだけが指に追随し、取消後は完全復元。視聴/音声/コメント/位置/画面は取消前のまま。確定で一覧へ一度だけ戻る。その後、通常のBack（ボタン含む）、連打、回転、分割、IME/メニューを含むBackの優先順位、アニメーション無効/標準、省電力、Glass/テーマを確認。Android 8～13は従来Backを確認。
- 同一動画・同一stream/設定・再生/一時停止を固定。通常→ミニ→通常、通常→全画面→通常、小窓との往復、ドラッグ反転/中止、最小/最大、位置・サイズ保存、回転・分割、アプリ非表示/復帰を同じ順序で親dev.8とdev.9で実施。動画時刻とコメント時計/seek、音声の無中断、一時停止維持、black-frame/Surface再生成の有無を確認。実端末で選択できた60/90/120Hzを記録し、Perfetto FrameTimeline/CPU・GPU・GC/電力等は同温度・同データ・同一機種で比較する。
- 次段階の共有要素は同一サムネの連続性と他動画/他pane/secureの誤露出ゼロ、画像読込失敗や低速通信でも通常遷移が止まらないことを実機で確認してから拡張する。
