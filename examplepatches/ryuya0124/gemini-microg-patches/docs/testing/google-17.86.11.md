# Google 17.86.11.sa と Morphe 2.13.0 の動作確認

2026-12-27 にローカルの 0.3.36-dev.1 を既定のパッチ選択で検証した。旧版の 0.3.35 は 17.86.11.sa を含まない。

## 入力と対応一覧

[17.86.11.sa.arm64 の単体 APK](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-86-11-release/google-app-17-86-11-sa-arm64-3-android-apk-download/) は versionCode 301855509、Android 11 以降、nodpi、380,480,834 バイト。scripts/prepare-apk-update.sh で 17.86.10.sa と署名証明書を照合した。SHA-256 と全フックは[版別記録](../versions/com.google.android.googlequicksearchbox/17.86.11.sa.arm64.json)にある。

17 個の DEX のうち ZIP の CRC が変わったのは classes5.dex のみ。17.86.10.sa の定義を継承し、モデル一覧の型 Lhmvz とフィールドを元 APK と適用後の両方で検証した。17.86.11.ve.arm64 は入力未確認のため登録していない。17.82.15.sa は対応を終了し、後続版が参照する Satin の振動設定だけを共通化した。17.82.15.ve の単体と分割版の base は引き続き検証対象。

## 適用と起動

- [Manager 2.13.0](https://github.com/MorpheApp/morphe-manager/releases/tag/v2.13.0) と [Desktop 2.9.0](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.9.0) はともに Patcher 2.9.2。配布 MPP の最低 Patcher API は 2.5.0 を維持。
- Android 14 AOSP の Manager にローカル MPP を取り込むと、Google の推奨版に 17.86.11.sa.arm64 と 301855509 が表示された。Gemini は 361 が提案されたため「No, I already have it」で 444 の Android 10 以降向けを選択。Google 25 件、Gemini 7 件で警告なし。保存した両 APK をインストールした。
- Desktop で Google 10 版 11 入力、Gemini 4 版 7 入力を処理。18 件と Manager の 2 件でクローンの権限・プロバイダー衝突と microG 自動選択の参照検査に合格。分割 APK の結合工程は今回の対象外。
- Android 17 で scripts/emulator/test-google-matrix.sh を実行。11 入力すべてでモデル制御、会話更新 159 ケース、アバター 8 ケース、Drive の選択と結果、振動設定の保存と読込に合格。Drive の検証用コンパイルには自動選択用の MicrogConfig.java も必要。Drive は合成データで、実ファイルの読み取りは行っていない。
- Android 12 と 17 の一時セッションでは Desktop 出力に既存のテスト用署名を付け、Google 17.86.11.sa と Gemini 444 を上書き。microG RE 7.6.1 の既存アカウントで両方とも Chat の計算結果を受信。Android 17 は Task の計算結果、test-task-progress.mjs で進捗パネルの本文、強制停止後の入力欄も確認した。
- Android 14 の Manager 出力では [Morphe MicroG 8.0.1-dev.1](https://github.com/MorpheApp/MicroG-RE/releases/tag/8.0.1-dev.1) だけを入れ、Gemini の「Sign in」から同パッケージのログイン画面に遷移。test-gms-routing.sh で People と Phenotype の接続先、Phenotype の通知を確認。別の一時セッションで検証用にアカウント権限を付与し、8.0.0 で更新案内を確認。Google と Gemini はそのままで 8.0.1-dev.1（255070353）に更新すると再起動後に案内が消えた。8 系のテスト用アカウントが残っていないため、8 系でのログイン完了と送受信は未検証。
