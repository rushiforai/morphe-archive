# Google 17.78.15.sa.arm64 対応記録

2026-11-30に確認した入力は Google アプリ `17.78.15.sa.arm64`（`301841543`、arm64-v8a、nodpi、minSdk 30）の単体 APK。Google の署名を `apksigner` で検証し、配布元の SHA-256 と照合した。Gemini ランチャーには既存の対応版を使った。[APK 配布情報](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-78-15-release/google-app-17-78-15-sa-arm64-2-android-apk-download/)

```text
f95148f95eb3480b9f585c238771b854c7319a8556830c80a7e7c0a00c1285b6
```

## フックの調査

- DexKit 2.3.0 の同じ探索条件で `17.78.14.ve.arm64` と `17.78.15.sa.arm64` を比較した。候補が複数ある振動の経路は、プラットフォーム API への呼び出し、メソッドの命令列、変更箇所数を DEX で照合した。
- `sa` の Application は Velvet から Satin に変わる。振動設定の初期化先は入力 APK のマニフェストで確認し、版別に記録した。別の `sa` 版を追加する際も先にマニフェストを確認する。
- 設定画面のメソッドは型が同じ候補がある。設定行の名前を渡す箇所は、ビルダーの表示タイトルへの実際の書き込みまで辿って選んだ。
- 端末互換性の検証スクリプトも版別定義を読み、対象メソッドと分岐まで照合する。版別の詳細は [JSON](https://github.com/ryuya0124/gemini-microg-patches/blob/v0.3.30/docs/versions/com.google.android.googlequicksearchbox/17.78.15.sa.arm64.json) を参照。

## 検証結果

- MPP の DEX 収録を検証し、Google APK に既定の 13 パッチを適用した。DEX 検証で分岐、権限、プロセス名、クローン用マニフェストの整合性を確認した。振動関連では Gemini の View 39 箇所と波形 4 箇所、Google アプリの View 53 箇所と振動 3 箇所、設定画面への追加 2 箇所、Application 初期化 1 箇所を確認した。
- Android 17 の Morphe Manager 2.8.0 にローカル MPP を読み込み、標準設定のまま元 APK を選択した。`Patched` 画面で `17.78.15.sa.arm64`、`13 patches`、`0.3.12-test.2` を確認した。
- 2 台の専用エミュレータで同一の検証用署名を使い、`17.78.14.ve.arm64` から上書きした。初回インストール日時は維持された。権限を許可後、Gemini のログイン画面まで到達した。

| エミュレータ | Gemini ランチャー | 到達点 |
| --- | --- | --- |
| Android 12 / API 31 | `1.0.995038376` / `345`（minSdk 29） | ログイン画面 |
| Android 17 / API 37 | `1.0.1009090390` / `353`（minSdk 32） | ログイン画面 |

Google アカウントへのログイン後のチャット、振動の体感、Galaxy のセキュアフォルダでの動作は未検証。検証用 APK とログは Mac の監査用ディレクトリに保管した。
