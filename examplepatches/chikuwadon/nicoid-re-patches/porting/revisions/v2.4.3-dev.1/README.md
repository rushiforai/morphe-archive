# v2.4.3-dev.1

- #191 の対策として通常・全画面再生の横スワイプシーク開始時に設定を参照する。縦から横へ動かす操作も、設定がオフならスワイプシークを開始しない。
- Google Cast の探索からメッセージ名前空間の条件を外し、nicoid の受信アプリ ID を使う。接続後は既存の名前空間で通信する。

公開 v2.4.2 の MPP と純正 nicoid 6.49 を入力とする。smali は `porting/revisions/v2.3.0-release/tools/prepare_ci.py <入力ディレクトリ> --smali-only` で取得する。

```sh
python3 porting/revisions/v2.4.3-dev.1/build_candidate.py \
  patches-2.4.2.mpp nicoid_v6.49.apk <入力ディレクトリ>/smali nicoid-re-v2.4.3-dev.1.mpp
python3 .github/scripts/verify_android_mpp.py nicoid-re-v2.4.3-dev.1.mpp 2.4.3-dev.1
python3 .github/scripts/verify_runtime_inventory.py nicoid-re-v2.4.3-dev.1.mpp 2.4.3-dev.1
python3 porting/revisions/v2.4.3-dev.1/verify_apk.py \
  <v2.4.2適用後APK> <dev.1適用後APK> <入力ディレクトリ>/smali
```

MPP の SHA-256 は `8daca00958251f04be8318840868f47a0de632aefbf37f42d51fdf5bec8438f0`。独立した再ビルドで MPP がバイト単位で一致し、実行コードとクラス構成の検証にも合格した。Morphe Desktop 2.6.3 / Patcher 2.8.2 の適用と4 DEXの検証、再生契約26件、MPP の実行コードとクラス構成および異常入力5件の拒否を確認した。出力 APK でシーク開始の設定確認、独立したタップとシークバーの経路、Cast の探索設定と接続後のコールバックを照合した。Android端末でのジェスチャー操作と D0480（Android TV 14）での検出・再生は実機確認待ちである。
