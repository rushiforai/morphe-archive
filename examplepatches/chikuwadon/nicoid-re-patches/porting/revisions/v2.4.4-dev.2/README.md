# v2.4.4-dev.2

横画面の左右分割再生で、動画と動画情報・コメントの境界をドラッグして幅を調整できる。ドラッグ終了時に比率を保存し、ハンドルをダブルタップすると元の幅に戻る。初回はアプリ既定の幅を使う。ドラッグの範囲は情報パネルが概ね 20～50% で、両側の最小幅も確保する。プレイヤーやコメント一覧を作り直さず、表示領域を更新する。dev.1 のメディアコントロールを閉じる修正を含む。

dev.1 MPP と固定済み smali ツールを入力とする。Android SDK の android.jar を使い、ECJ の Java 8 出力を D8 で単一 DEX に変換する。

```sh
revision=porting/revisions/v2.4.4-dev.2
mkdir -p out/classes
java -jar "$ECJ_JAR" -proc:none -source 8 -target 8 -classpath "$ANDROID_JAR" -d out/classes "$revision/LandscapeDivider.java"
java -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 14 --output out out/classes/e/e/a/LandscapeDivider.class
python3 "$revision/build_candidate.py" nicoid-re-v2.4.4-dev.1.mpp "$SMALI_TOOLS" out/classes.dex nicoid-re-v2.4.4-dev.2.mpp
python3 "$revision/verify_apk.py" <適用後APK> "$SMALI_TOOLS"
```

候補の SHA-256 は `6b3f38743af86f1b7add2b423241bd17159286395d143a7ce6be6d96c6d02099`。Patcher 2.8.2 による純正 nicoid 6.49 への適用、4 DEX、レイアウトとタッチの接続、dev.1 の受信処理、再生契約26項目を確認済み。横画面でのドラッグ、スクロール位置と再生の維持、幅の再表示は実機確認待ちである。
