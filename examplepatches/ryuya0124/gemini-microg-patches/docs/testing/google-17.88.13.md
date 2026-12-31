# Google 17.88.13 と Gemini 444 の検証（2026-12-30）

[APKMirror の配布表](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-88-13-release/) から arm64-v8a、nodpi、Android 11 以降の単体 APK を使用。分割版は今回の対象外。

| Google | versionCode | 元 APK の SHA-256 |
| --- | --- | --- |
| 17.88.13.ve.arm64 | 301859392 | acfd9dd6126d7cd5f350d245ffcd95a2fce7c03a9224905892047bb0d8a391b0 |
| 17.88.13.sa.arm64 | 301859397 | 749a0e1750660d2ad0540a0c4fb584d5c6a9d2178211a42dbfd0f668047a5efe |

## 変更と検証範囲

- 同じ系統の 17.86.10 と DEX を比較。設定一覧、触覚、モデル選択などを新しい定義に更新。実装は [ve](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_88_13_ve.kt) と [sa](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_88_13_sa.kt) に分けた。次回もクラス名やフィールド名を流用する前に実ファイルと照合する。
- 対応は Google 10 版と Gemini 4 版。17.82.15.ve と 17.82.19.ve は Morphe の対応一覧から外した。既存の定義が参照する Kotlin は維持し、過去のテスト用 JSON は [retired](../versions/retired/com.google.android.googlequicksearchbox/) に移動した。
- 検証用 MPP は 0.3.39-dev.1。両版で scripts/prepare-apk-update.sh の --verify に合格。Morphe Desktop 2.9.0 と 2.10.0-dev.3 で Google と Gemini 444 に適用した。
- Android 14 AOSP と Morphe MicroG 8.0.2 正式版（255070366）を使用。Morphe Manager 2.14.0-dev.6 の標準選択で、Google は各 25 件、Gemini は 7 件を警告なしで適用。Manager が保存した APK をインストールした。
- 両版で Gemini から microG 経由で Google ログイン画面に到達。test-gemini-reopen.mjs でコールド起動後の再表示 3 回とも同じタスクを再利用し、余分な起動履歴は 0 件。sa では未ログインの Discover にログイン案内が表示された。
- test-gms-routing.sh で microG 側のサービスを確認。test-google-matrix.sh で両入力のアシスタント・モデル、会話、写真、Drive 選択、振動のオフライン回帰を確認。実際のオンライン送信や Drive への接続は含まない。

## 残る確認

検証時の Gemini 用 AVD は登録アカウント 0 件。既存のログイン済みテスト環境が使える時に、同一署名で Google と Gemini を上書きし、両版で短い通常チャットの応答、再起動後の履歴と同じ会話への追送を確認する。端末に保存されたアカウント情報をログに出さない。詳細は [回帰手順](../templates/issue-15-16-regression.md) を参照。

Mac の作業ツリー内 local/update1230 に manager-*.txt、*-login.txt、reopen-*.log、matrix.log、gms.log、*-check.log を保存。APK と端末ログは Git 管理外。

## 更新監視

Mac の既存 LaunchAgent を更新した。APKMirror と APKPure はそれぞれ応答し、0.3.38 の対応記録では上記 2 件を NEW として検出、新しい対応記録では NO_CHANGE。Gemini は両サイトとも 444。17.86.11.ve と 17.85.19.sa は片側の掲載しか確認できないため REVIEW のまま。手順は [更新確認](../hook-analysis.md) に記載。
