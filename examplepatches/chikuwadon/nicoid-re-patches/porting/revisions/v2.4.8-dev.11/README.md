# nicoid Re v2.4.8-dev.11

通常再生、動画情報、関連動画を動画タブで扱う開発候補。タブごとの履歴と「動画の開き方」設定を追加。全画面ではタブバーとアプリバーを非表示にし、従来方式では別画面で開く。再生中の戻る操作は既存設定に従う。

ポップアップ、バックグラウンド、ミニプレーヤーから通常再生に戻すときは、対応するタブ画面があれば再生位置を維持して移る。ポップアップからの全画面復帰も対象。タブを切り替えただけでは自動再生せず、直近のページを再利用する。

## 開発候補を再構築

この revision は v2.4.7 を基準とする差分である。正式版の Gradle バージョンと公開処理は変更していない。元 APK や生成した MPP は Git に含めない。

```sh
unzip -p /path/to/nicoid-6.49.apk classes.dex > /tmp/nicoid-6.49.dex
python3 porting/revisions/v2.4.8-dev.11/build.py \
  --baseline /path/to/patches-2.4.7.mpp \
  --stock /tmp/nicoid-6.49.dex \
  --desktop /path/to/morphe-desktop-2.6.3-all.jar \
  --tools /path/to/pinned-tools \
  --out /tmp/nicoid-re-v2.4.8-dev.11.mpp
```

ベースは GitHub Release v2.4.7 の `patches-2.4.7.mpp`。Java 25、Python 3、GNU patch を使用する。`--tools` は `build.py` の JARS と同じファイル名で揃える。Smali/Baksmali 2.5.2 と依存物は `porting/revisions/v2.3.0-release/tools/ci-inputs.json`、ECJ 3.39.0、R8 9.5.29 は `.github/scripts/build-dev-mpp.sh` と同じ固定入力。ツール、基準 MPP、元 DEX、適用前後の差分を SHA-256 で照合する。

検証配布済み MPP: SHA-256 `197a2745fd4c35b0312acc88fc7e4c5d3c10b207eb2c84011d11e17f82b2a9e3`。再構築では DEX の並び順によりバイト列が異なり得る。検証配布物は Morphe Patcher 2.8.2 / 2.9.0 で元 APK へ適用済み。SC-52D での実機動作、応答速度、通信速度、FPS は未確認。
