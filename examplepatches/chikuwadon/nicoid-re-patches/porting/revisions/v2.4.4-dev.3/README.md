# v2.4.4-dev.3

dev.2 の横画面分割を修正する。ドラッグ中の幅はピクセル単位とし、表示フレームに合わせて反映する。映像領域は再生側が受け取った映像の幅と高さから、分割後の空き領域に収まるサイズを計算する。アンビエントは実際の分割状態を参照し、動画側の未描画領域に同じパレットの下地を描く。分割時はコメント一覧の本文を折り返す。

dev.2 と固定済み smali ツールを使用する。ECJ で Java 8 にコンパイルし、D8 の `--release --min-api 14 --lib "$ANDROID_JAR"` で単一 DEX に変換する。生成手順と適用後の確認は以下のとおり。

```sh
revision=porting/revisions/v2.4.4-dev.3
python3 "$revision/build_candidate.py" nicoid-re-v2.4.4-dev.2.mpp "$SMALI_TOOLS" out/classes.dex nicoid-re-v2.4.4-dev.3.mpp
python3 "$revision/verify_apk.py" <適用後APK> "$SMALI_TOOLS"
```

SHA-256 は `a74476c6cd29a9ea03b80115cf32de5f1a068e2a0f1d91dfea94d0dd700c5a68`。Patcher 2.8.2 で純正 nicoid 6.49 に適用し、4 DEX、再生契約26項目、新しいレイアウト・描画・コメントの経路と dev.1 の受信処理を確認済み。利用者から横画面分割の修正結果について問題なしの報告を受領した。正式リリース前の監査結果と端末での個別確認項目は [AUDIT.md](AUDIT.md) を参照する。
