# Google 17.82.15.sa.arm64

`301847841`、arm64-v8a、nodpi、Android 11（API 30）以降の単体APKに対応した。17.80.18.saおよび17.82.19.veとGoogleの署名証明書を照合した。入力のSHA-256は[版別記録](../versions/com.google.android.googlequicksearchbox/17.82.15.sa.arm64.json)にある。[APKMirrorの対象バリアント](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-82-15-release/google-app-17-82-15-sa-arm64-android-apk-download/)

## 実装と確認

- 17.82.15.veの機能セットを継承し、SA版の難読化名とSatinのApplicationを登録した。振動設定と、会話更新警告、Chat / Task、Task履歴の経路を照合した。
- ネイティブUIのフラグ `45835592` は、SAでは共通の名前空間をロードしてから分岐するメソッドに移動した。版別定義の命令位置で名前空間、参照レジスタと読み出しを検証する。
- 既定の18パッチを適用し、クローンの権限・プロバイダー、更新警告とChat / Taskの分岐を検査した。Android 12・17のエミュレーターでGemini 1.0.1029085851とmicroG 7.5.0の組み合わせがログイン画面まで起動した。
- 両エミュレーターで、カテゴリ付き設定に振動スイッチが2つ追加され、重複せず値を保存できることを検証用の設定グループで確認した。Task履歴の互換メソッドとデータ型も読み込めた。ログイン後にTask履歴をサーバーから取得する動作と、Galaxyのセキュアフォルダは未確認。

17.82.19.saの元APKは未確認。解析ログと検証用APKはMacの `~/Documents/GeminiPatch-update-20261209/local/port-sa-20261212/` に保管した。
