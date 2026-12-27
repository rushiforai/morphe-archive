# Material 3 Expressive: 操作面と選択

## 利用者に見える変更

- 動画情報とプレイリストのSplit Buttonが開く各選択肢に、既に同梱されている MDC Views の実体 `MaterialButton` を使う。これは選択肢の変更であり、Split Button全体を公式 `MaterialSplitButton` へ置換したものではない。ラベル・先頭アイコン・表示可否・48dpの行・展開方向・選択先は既存経路を保つ。横位置は START。文字サイズ拡大で2行を超えても、部品側で切り捨てない。
- アンビエント設定のチェック項目（詳細設定、選択肢など）は、既存の実 `MaterialCheckBox` とアプリの配色を利用する。チェック可否・初期状態・確定処理・保存キーはそのまま。無効/チェック/未チェックで同じ色を上書きしない。タップ領域は幅・高さとも48dp以上を要求する（実配置の測定は実機が必要）。
- 複数選択の全選択・終了・下部操作とプレイリストの操作ボタンでは、押すと角が12/18dpから8dpへ変化し、離すと元に戻る。実体は共有する軽量な角丸Drawableであり、多角形の頂点補間でも公式MaterialButtonでもない。テーマの色とアイコンを保ち、Glass面の通常時は透明のまま。キーボードフォーカスの2dpリングは即時、押下・ホバー・選択・無効状態は別に表示する。
- 途中で離す・押し直すと最後の表示値から再開。実際のシステム倍率に追従するValueAnimatorを再利用し、形状には空間用、状態レイヤーの濃さには効果用のカーブを適用する。画面非表示、コールバックが外れた場合、倍率0、タッチ探索では独自モーションを行わず、進行中なら終了する。タッチ判定やViewの大きさは動かさない。描画/更新メソッドに毎フレームのオブジェクト生成はない。スクロールする動画行への一律適用はしない。

## 採用範囲とフォールバック

純正6.49 + 固定dev.3 MPPが基準。公式コンポーネント・色/属性の検査とネイティブへのフォールバックは既存の `FeedMaterialButtons276.createClear` と `RankingMaterialCheck44.create` を再利用。MDC利用時でもメニュー行にダイアログのタグを付けず、余計な影を作らない。倍率0・旧OSではメニュー項目は標準Button、設定は既存の標準系CheckBoxで同じ役割を保つ。ボタンでの属性不一致/RuntimeException/LinkageErrorはその項目だけフォールバックする。追加のMaven座標・画像・XML・Compose・ポリゴン/トランジションライブラリはない。クリエイター/シリーズ/プレイリストの連続・シャッフル設定には既に `PlaybackChoiceCompat293` があり重ねてラップしない。

## 実装・再現

`types.txt` の5型を固定入力ハッシュで編集し、`additions.txt` の2型を追加する。版別 `reproduce.py` が消費する正本は `apply_smali.py` とこのディレクトリの2個のSmaliである。Javaは読みやすい対応ソース。これらは版別motionの `ExpressiveMotion264` を使用する。コンパイル用宣言 `CompileStubs.java.txt` はテキスト資料のみでアプリには入れない。

新規2型は、別の空の作業ディレクトリで次の手順で一致する。Javaソースの行番号もSmaliに入るため整形のみでもSHAは変わり得る。ECJのSHA-256 `3f3b20eb897228435ed74d7f15de7a2ca637af3156a46e1000a61230bde70562`、D8 9.5.29 `f8c762ff84640b10083b934a47278758a7665977e618fab0c927fff00521dea3`、Androidコンパイル用JAR `cf4aed5e458deb48ddc0ca92fc25156e6f478d9d5c1d948cdd1817a67ee11b32`。baksmali 3.0.10は版別の固定ツールを使う。

```sh
mkdir -p src/e/e/a classes d8
cp "$LANE"/{ExpressiveControl264,MorphCommand264}.java src/e/e/a/
cp "$LANE/CompileStubs.java.txt" src/e/e/a/CompileStubs.java
java -jar "$ECJ" -8 -nowarn -proc:none -cp "$ANDROID_JAR" -d classes src/e/e/a/*.java
java -cp "$R8" com.android.tools.r8.D8 --no-desugaring --lib "$ANDROID_JAR" --min-api 19 --output d8 classes/e/e/a/{ExpressiveControl264,MorphCommand264}.class
java -cp "$SMALI_CP" com.android.tools.smali.baksmali.Main d -a 28 -j 1 d8/classes.dex -o generated
cmp generated/e/e/a/ExpressiveControl264.smali "$LANE/ExpressiveControl264.smali"
cmp generated/e/e/a/MorphCommand264.smali "$LANE/MorphCommand264.smali"
```

## 検証

```sh
python3 test_controls.py BASELINE-dev.3.mpp ENJARIFY_ROOT ECJ.jar --baseline
python3 test_controls.py CANDIDATE_APPLIED.apk ENJARIFY_ROOT ECJ.jar
python3 verify_routes.py CANDIDATE_APPLIED.apk "$SMALI_CP"
```

MPPも入力可。`test_controls` はDEX本体から新規2型と共通モーションを読み、既存色計算/コールバック/設定生成は対象メソッドの実バイトコードを切り出す。Enjarifyは従来同様 `6364dfb30f7862873b84ec5fad1d1286c526ba0b` に固定する。Android描画、タッチイベント配信、MDC生成の成功・不足・失敗と時間の進み方はテストダブル。ホストで旧30/候補202アサーションを確認した。選択callbackは16状態、倍率/SDK/生成失敗、48回の連続反転、左右対称の角と極小描画境界、透明/テーマ色、フォーカス/エフェクトを含む。実際のコンパイル済みMDC・フォールバック・両メニュー入口・角丸の配線は別の `verify_routes` で照合する。

これはARTでの表示、フォント200%の測定、実機FPS、スクリーンリーダー発話、端末別のタッチや焦点順の合格ではない。Android 8/Fire OS/Fold7/SC-52Dで、明暗/AMOLED/アクセント/Glass、倍率0/1、TalkBack/DPAD、RTL、選択切替、実際のフォーカスリングと縮小時の48dp競合を確認する。取り消す場合はdev.3を再現し、このレーンを外して版別候補を再構築する。
