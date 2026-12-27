# v2.6.4-dev.4: 既存ViewsのExpressive UI

純正nicoid 6.49対象の非公開開発候補である。基準はdev.3の最終コミット `84a6d7d0644dbdd55e5a00636b3b85807c4dad2f` と、同じSHAの必須3ワークフローで検証したMPP `800dc7b2afba1991e844eeb8de6a51fc27600a25a2e5aa954b0ffb9c24b7e2b1`。正式版・タグ・フィードには変更を加えない。

## 採用した範囲

| 操作 | 変更と境界 |
|---|---|
| 動画/プレイリストのSplit選択メニュー | 対象の選択行で、既存のMaterialButton生成経路を再利用する。スタイル・APIが使えない場合はローカルの代替ボタンを使う。主操作と矢印、項目順、クリック先は変更しない。|
| アンビエント設定のチェックボックス | 既存のMaterialCheckBox生成経路とchecked/unchecked/disabled配色を再利用する。非対応時/動き無効の代替、既存設定値、意味、48dpの操作領域を保つ。|
| 複数選択の操作面/プレイリスト | 押下・選択・キーボードフォーカスの状態を区別する。局所的な角丸補間は表示中の値から反転し、無効・非表示では即時確定する。多角形の変形、画面全体の連続補間、一覧全件のAnimatorではない。|
| プレイリストのFABメニュー | 空間移動と透明度を分け、途中反転で位置・速度を引き継ぐ。閉じ始めに操作の所有を解放し、確定した操作を再実行しない。|
| タブのインジケータ | 空間ばねを表示範囲内で使用する。指標の描画更新に限り、リストや動画Surfaceを再キャプチャしない。|
| 既存ダイアログ | 表示可能なコンテンツだけに動きを適用する。初回描画前の待機は一つだけとし、破棄時は解除する。既にウィンドウ遷移を持つGlass面には重ねない。|

全画面・再生・コメント、設定/検索、一覧、大画面、各種ナビゲーションを含む採否は [Expressive UIの採用判断](../../quality-audit/expressive-ui.md) にある。MDCの部品再利用と、Expressiveトークンを利用した独自の軽量モーションを区別する。Compose、Graphics Shapes、DynamicAnimationの新規依存やアプリテーマの置換はない。

## 現行のビルド入力

1. 版別 `reproduce.py` は基準dev.3のSHAを検査する。新規キャッシュの場合は、旧版の固定スクリプトが公開v2.6.3からdev.3をバイト一致で復元する。
2. `controls/` と `motion/` の `types.txt`（置換）・`additions.txt`（追加）・`apply_smali.py` とそこから読むSmaliが実効入力。各レーンは別の作業ツリーで指定型だけを変更する。表示版1型は統合スクリプトが所有する。旧版のソース・固定資材を変更しない。
3. `gate/` は追加した5つのアプリ型を、Android側の外側DEX038とデスクトップ側JVMの双方で厳密に照合する。既存のCast/未使用ライブラリ整理を回避する経路ではない。独立した `qa/` は候補の固定SHA、実効型・コード、変更許可メンバー、無関係な資産の同一性を検査する。
4. 既存のGradle `:patches:buildAndroid` はMorpheコンパイル後にこの候補を生成する。他版を現行候補として扱わない。CIは開発用MPP、純正/適用後APKを公開しない。

```sh
r=porting/revisions/v2.6.4-dev.4
cache=/tmp/nico-verified-inputs
out=/tmp/patches-2.6.4-dev.4.mpp
python3 "$r/reproduce.py" --cache "$cache" --output "$out"
(cd /tmp && sha256sum -c "$OLDPWD/$r/candidate.sha256")
python3 .github/scripts/verify_android_mpp.py "$out" 2.6.4-dev.4
python3 "$r/qa/verify.py" "$cache/verified-2.6.4-dev.3.mpp" "$out" --cache "$cache"
```

JDK 21、Python 3.11以上と、SHA固定のSmali 3.0.10/ECJを使用する。既に同一SHAを確認したdev.3があれば `--base <dev.3.mpp>` も使用できる。CIと通常のビルドは `candidate.sha256` と不一致なら失敗する。元APK/適用APK/鍵はビルド入力として配布しない。

## 確認範囲

実行可能なMPP・実際の純正6.49適用・コードの到達性・JVM上での実DEX動作と、端末で見える画面・操作・性能は別である。60/90/120Hz時刻の境界試験は、実パネルのFPS/フレーム落ちや電力の測定ではない。実機ではタップ応答、フォーカス表示、倍率0・通常、連打・反転、回転/分割、ライト/ダーク/AMOLED、Glass ON/OFFを重点確認する。特定OS名に依存した例外や必須枠は設けない。
