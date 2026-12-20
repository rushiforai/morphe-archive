# v2.5.4-dev.1

開発用の入力は公式 patches-2.5.3.mpp と本ディレクトリの差分である。公開フィードは正式版を維持する。リポジトリのルートで以下を実行する。tools は v2.3.0-release/tools/ci-inputs.json の smali 一式（dexlib2、guava を含む）を置いたディレクトリである。

```sh
dir=porting/revisions/v2.5.4-dev.1
python3 "$dir/build.py" patches-2.5.3.mpp candidate.mpp --tools tools --ready checked
python3 "$dir/check.py" checked/helpers
python3 .github/scripts/verify_android_mpp.py candidate.mpp 2.5.4-dev.1
```

入力と出力のハッシュ、クラス集合と変更対象は build.py で照合する。変更は helpers 内の実装7クラスと版表示2クラス、マニフェストに限定する。check.py は再逆アセンブル後の命令と分岐を検査する。

- Media3 の解放後に届いた初回描画通知を破棄し、出力参照を解除する。Surface の解放権限は変えない。
- ニコ生の番組変更時に受信キューと保留中の通知を同時にリセットする。監視側の通知中に停止または番組変更された場合は旧処理を再登録しない。停止時に予約コメントを破棄する。
- 空のコメント描画で再生時刻の照会を省く。サイズ変更時は各フレームビューの Matrix を再利用し、縦横の倍率と中心は毎回再計算する。
- 画像キャッシュのファイル名を同一の文字配列で組み立てる。既存の UTF-8、SHA-256、小文字16進数、.img を維持する。

ホストで両系統の Morphe 適用結果の一致と適用後の命令を確認した。実機では通常再生から小窓への切替中の終了、ニコ生の連続切替と一時停止復帰、横画面分割と回転、既存キャッシュの再利用を確認する。FPS、HLS 遅延、消費電力は未測定である。
