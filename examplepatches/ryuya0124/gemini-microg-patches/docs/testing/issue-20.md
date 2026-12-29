# 非クローン版 Google の起動アイコン（Issue #20）

[報告と選択パッチの画像](https://github.com/ryuya0124/gemini-microg-patches/issues/20)。2026-12-28 に Android 15 の AOSP エミュレーターで検証。

## 原因と修正

「Gemini haptic feedback setting」はアイコン非表示設定も担当する。従来は Google の SearchActivity から LAUNCHER を外し、初期状態で無効な GoogleLauncher に移していた。GoogleLauncher を有効にする処理は .morphe 専用のため、元のパッケージ名では起動アイコンが消えたままになった。INFO と明示的な起動は残るので Manager からは開ける。

非クローン版では SearchActivity の LAUNCHER を維持する。Automatic Clone Setup が Google のクローンを確定し、切り替え用の別名が存在するときだけ元の LAUNCHER を外す。クローン版の表示切り替えと INFO はそのまま残す。

## 検証結果

- Google 17.86.10.sa.arm64（301855473）に添付画像の19パッチを適用。v0.3.34 と v0.3.36 は MAIN + LAUNCHER が0件、MAIN + INFO が1件。v0.3.34 は明示起動後も一覧に出なかった。
- ローカル 0.3.37-dev.1 を v0.3.36 に上書き。初回起動前から SearchActivity が LAUNCHER と INFO で各1件。アプリ一覧からタップして起動し、ホームにドラッグしたアイコンでも起動。強制停止後もホームから起動できた。ホームへの自動配置はランチャーの設定に従う。
- 同じ端末の既定選択のクローン版を更新して起動。Google と Google (Morphe) が一覧に各1件、GoogleLauncher はクローン版でのみ有効。振動設定パッチを選ばずクローンを作った場合も SearchActivity の LAUNCHER が残ることをマニフェストで確認。
- Google 10版11入力（分割版の base を含む）で19パッチと既定選択の計22通りを適用し、以下の検査に合格。各版の実機動作や報告者のホームアプリでの表示は未確認。

## 次版の確認

Android SDK の aapt2 を PATH に加えるか、環境変数 AAPT2 で指定する。振動設定を含む非クローン版と既定選択のクローン版を用意する。

```sh
node scripts/verify-google-launcher.mjs original path/to/non-cloned.apk
node scripts/verify-google-launcher.mjs clone path/to/cloned.apk
```

非クローン版は Google 純正アプリが入っていない検証用 AVD で、初回起動前からアイコンが表示されることを確認。クローン版は初回起動後に確認する。アプリ情報だけを開く代替アイコンと区別するため、タップして起動先まで確認する。

## 正式版 v0.3.37

2026-12-28 に正式版の MPP でも Google 10版11入力をクローンあり・なしの各設定で検査し、全22通りで起動先を確認した。Android 15 では 17.86.10.sa に報告と同じ19パッチを適用し、v0.3.36 で起動先が0件の状態から上書き後に1件へ戻ること、アプリ一覧の Google をタップして SearchActivity が前面に出ることを確認した。
