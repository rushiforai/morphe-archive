# v2.4.4-dev.1

通常再生を履歴画面から終了した後に、システムのメディアコントロールに残ったカードを停止ボタンで閉じられるようにする。再生中の停止は従来の処理に渡し、古いカードの停止操作は別の再生を止めない。ポップアップ再生の停止は既存経路を使う。

公開済み v2.4.3 から検証用 MPP を再現する。

```sh
python3 porting/revisions/v2.4.4-dev.1/build_candidate.py \
  patches-2.4.3.mpp <smaliディレクトリ> nicoid-re-v2.4.4-dev.1.mpp
python3 .github/scripts/verify_android_mpp.py nicoid-re-v2.4.4-dev.1.mpp 2.4.4-dev.1
python3 porting/revisions/v2.4.4-dev.1/verify_apk.py <適用後APK>
```

SHA-256 は `2c21d4d564aa6d2ce94d846c9872b49f1b3353d54153567b72760528a6f07d4c`。Morphe Desktop 2.6.3 の Patcher で純正 nicoid 6.49 への適用を確認し、出力 APK の4 DEX、受信処理、および再生契約26項目を確認済み。SC-52D ではタスク削除後に残ったメディアカードが停止ボタンで消えることを確認済み。通常再生・ポップアップ間の切り替えは実機確認待ちである。
