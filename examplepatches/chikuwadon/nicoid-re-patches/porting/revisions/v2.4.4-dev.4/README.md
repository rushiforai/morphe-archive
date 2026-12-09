# v2.4.4-dev.4

v2.4.4-dev.3 を基に本体の視聴履歴の保存上限を修正する。純正の保存処理が最新100件の既存履歴だけを引き継ぎ、旧補完処理は末尾に追加された最新動画を配列の先頭で照合していた。再生時に既存の保存先と設定キーを使い、履歴の更新後に設定値を適用する。同じ動画を再生すると視聴回数を増やして最新に移し、指定件数を超えたときは古い履歴から除く。無制限と未設定時の純正動作も維持する。履歴ファイルから欠落した行は更新で復元できない。

## 再現と検証

ECJ で `HistoryRecord.java` を Java 8 にコンパイルし、D8 の `--release --min-api 14 --lib "$ANDROID_JAR"` で `classes.dex` に変換する。候補生成時にコンパイル済みの履歴更新メソッドを既存の設定クラスへ組み込み、呼び出し元は `history_record.smali` を使用する。

```sh
revision=porting/revisions/v2.4.4-dev.4
python3 "$revision/build_candidate.py" nicoid-re-v2.4.4-dev.3.mpp "$SMALI_TOOLS" out/classes.dex nicoid-re-v2.4.4-dev.4.mpp
python3 .github/scripts/verify_android_mpp.py nicoid-re-v2.4.4-dev.4.mpp 2.4.4-dev.4
python3 "$revision/verify_apk.py" <適用後APK> "$SMALI_TOOLS"
```

2026-12-09 に MPP 構造確認、Patcher 2.8.2 による純正 nicoid 6.49 への適用と4 DEX の検証、適用後 APK の履歴経路、dev.3 の横画面分割とメディアカードの静的検証、再生契約26項目が成功した。`HistoryRecordTest.java` はテスト用コピーの JSON import を Morphe Desktop 2.6.3 内の `com.reandroid.json` に差し替えて JVM で実行した。100→101件、3000件到達と上限超過、再視聴の順序と視聴回数、100件設定への縮小、無制限、未設定を確認した。

MPP の SHA-256 は `e511b4e2dc3b98a9a4e98c1afc771b7aaeb6164d67aa9dfddadbb44ad66fa517`。端末での更新インストール後に、3000件設定で101件目が一覧に残り、再起動後も表示されることの確認が残る。

利用者から保存数が改善したとの報告を受領した。本体の視聴履歴を更新すると先頭に戻る件は [v2.4.4-dev.5](../v2.4.4-dev.5/README.md) を参照する。
