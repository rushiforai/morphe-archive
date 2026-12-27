# dev.12: 情報遷移中のGlassとPredictive Back段階拡張

基準: dev.11 (`dffae10e9cc2fdb73374fa9327e5cbe868382e45`、MPP SHA-256 `c6fe515262b27dfcdf0f8b3046db0d8090993f34abef83fcf897c5b409e10bf3`)。dev.10の動画ID/画面種別別タブ管理・12ビュー/64論理タブの境界・左右スワイプの実装は再実装しない。

## P0. メニューから動画情報へ移行する時のGlass

5.26秒の利用者提供録画を取得済み、メニューが消えた直後に元一覧が露出し、その後で別の動画情報ページに変わる現象を確認した。動画情報の表示までの時間、通信の待ちと同期処理の内訳、GPU負荷は映像から確定できない。録画は動画情報の遷移とそのタブを閉じる操作を含むが、プレイヤーSurface/音声/コメントに関するエビデンスではない。映像自体はリポジトリに入れない。

dev.11は初回要求の受理から読込開始までを改善済みであるため重複しない。dev.12 identityレーンの同window・同ownerの一時読込パネルを実際の表示状態として扱い、SelectionSurface263のsource()では既存スワイプstageを最優先した上で、pendingInfo312(Activity)から取得した可視・attach・同一rootのパネルを従来の背後一覧より優先する。パネルの表示・終了時に既存のrefreshでsource解決/dirtyを予約する。旧一覧を描画フレームに混在させないための整合であり、固定時間待ち、アニメーションの短縮、古いページの隠蔽目的の余分なスクリーンショット、連続的な画像生成、旧Surfaceへの操作は行わない。従来のlist()の描画可否、Window secure、Glass設定、同root/相互祖先除外、可視領域、縮小バッファ、継続的なdirtyによる再描画条件、停止時cleanupは変更しない。Glassを無効にした場合は従来どおりその描画を行わない。

## P1. Predictive Back（局所発展）

ニコ生で利用していたPredictiveBack264のAPI34登録/解除/取消の共通実装を、inline動画タブの既存VideoBack所有者へ拡張した。API33以下は従来経路、API34以上でも既存の同一priority登録箇所からのみ置換する。別のdispatcher登録・タッチイベント・onClick・manifest変更はない。通常Backのcommitは従来VideoBackだけが担う。登録失敗時のcleanup・fallback、解除失敗時は同一callbackを保持し再登録を重ねない。

現在mount済みの情報Entry (page=1) だけ、実際の選択チップのラベルに対してOSの進捗を使用し、左右8dp以内のtranslationとalphaの最大15%変化を適用する。現行route、host generation、foreground、pending request/choice、fullscreen、チップtag/selected、正しい親/Window、system/userのモーション設定、Touch Exploration、省電力開始、secure、既存タブdrag所有権を確認。進捗途中にentry/owner/view/configの適合条件が失われる、detachまたはcancelされると属性を復元しlistenerを外す。実際に開始した情報routeが交代済みなら古いgesture commitを新しいタブのBackに誤配送しない。通常のBackボタンにはgesture開始がない場合があり、その連続commitは元処理へ渡す。ラベルを取得しない条件は即時の旧Back動作を保持し、動画Surface/プレイヤーレイアウト/chrome全体に変形をかけない。

ここで採用したのはOSの本物のgestureイベントに基づく局所例であり、画面全体のPredictive Backプレビューではない。右端の通常︙タップはBackとして扱わない（新規タッチlistener/Back登録なし）。実際のAndroid dispatcher/IME/通知/折りたたみ・回転での視覚とcommitは別途検証する。

## 残りの高度な遷移

実効のnative一覧 b0.getView は行のvideo idとサムネイルURLを別tagにセットし、native y0の位置/非同期ロードへ渡す。動画情報リクエストTabRoutes228→VideoTabInlineController248.open/routeおよびdev.11の処理はID/タイトル/開き方のみで、実画像のロード完了世代を引き渡さない。詳細画面側のThumbnailCorners.findLargeArtworkの幅/面積探索も画像identityの証明ではない。現時点では「どちらも同じ画像に見える」だけの根拠やDrawable共有、画像クロップの推測に基づく共有サムネイルモーフを採用しない。dev.9の段階設計を維持し、今後の実装ではnative loaderのbind/完了generationを明示した、同window・同account・同ID/URL/世代の単発ticketと受信Viewを照合するテストから始める。サムネイルや画像の先読みを増やさず、失敗/遅延/再利用時のナビゲーションを阻害しない。安全性を保証できない実動画フレームへの代用はしない。

通常/全画面/小窓/ミニの間の動画Surface共有は、既存PlaybackTransfer/MiniSession/SurfaceKeeperの原則を維持。端末で同一Surfaceの生存、音声・コメント・実再生時刻、移動途中の中断を検査できないため新しいSurface捕捉・付替え・生成は実装していない。上記局所Predictive Backと実際のloading源の整合は独立して採用可能な改善。恒久的不採用ではない。

## 実行した検証

基準dev.11と生成DEXから、実効PredictiveBack264のclassをそれぞれJVMに投影した既存ニコ生38検査が両者とも合格。候補側では実効のregister/unregister/route/generation/labelの5メソッドとGlass source()をsmaliから限定抽出した59検査も合格: API32/33/34、単一登録・解除失敗、gesture進捗/反転・cancel、stale route/clear→commit、連続button、非対象、secure/設定/owner/未ready/drag中、detach、Glass sourceの優先順位と他root拒否。対象外のAndroid/renderer/実タブ移動等はdouble。オブジェクトやレイアウト追加、画像の取得等の新たな常時処理はなし。nativeの実フレーム時間、Jank、通信、電池、メモリは未計測。

```sh
PYTHONPATH="$enjarify" python -B qa/probe.py candidate.mpp \
  "$repository/porting/revisions/v2.6.4-dev.9/advanced/qa/test_advanced.py" \
  "$cache/deps/ecj.jar" "$cache/new/*"
```

QA入力は既存fixtureの辞書とAdvancedProbeを再利用する。候補のAndroid実機確認: 一覧の右メニューから冷/暖情報、操作直後の読込表示/Glass、連打/選択変更/通信失敗/取消、ガラスON/OFF、タブ上下配置。Android14+で情報タブを開き両側からゆっくりBack、半分で止めて戻す、確定、連続button、他タブ/再生タブ、メニュー/ダイアログ/IME、端末回転/分割、TalkBackとシステムアニメ倍率0、ユーザー設定OFF/ON、省電力、通常の︙タップを確認する。Surfaceを触っていないことは静的に確認できるが、映像/音声/コメントの実機連続性は未検証である。
