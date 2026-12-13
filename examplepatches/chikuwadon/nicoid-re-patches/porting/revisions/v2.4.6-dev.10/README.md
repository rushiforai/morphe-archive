# v2.4.6-dev.10 開発記録

dev.9 の設定・メニュー変更と、Android 17 実機で確認済みのパッチ適用警告解消を維持し、ログインとニコニ広告のWebViewに共通の最小権限ポリシーを適用する。ログインに必要な JavaScript、DOM Storage、Niconico の認証 Cookie は変更しない。

## WebView ポリシー

- 通常ログイン画面の既存ポリシーを、同じ WebView 初期化箇所で共通ポリシーに置き換える。ニコニ広告 WebView でもページ表示前に同じポリシーを使う。
- file / content URL のアクセスを禁止し、file URL からのアクセスも禁止する。
- API 21 以上は混在コンテンツを禁止し、API 26 以上は Safe Browsing を有効にする。
- TLS 証明書検証、ログイン先 URL、JavaScript、DOM Storage、サードパーティ Cookie の動作を変更しない。
- file URL のクロスオリジン設定は両メソッドとも API 16 以上で呼ぶ。API 14 / 15 ではローカルファイルと Content Provider へのアクセスを禁止する。ニコニ広告 WebView の混在コンテンツ設定は API 21 以上に限定する。

## 回帰検証

`WebViewSecurityPolicyTest.java` は API 14 / 15 / 16 / 20 / 21 / 25 / 26 / 37 のフラグ設定と API ガードを確認する。`tests/test_login_security.py` と `tests/test_webview_security.py` は既存 Smali の挿入箇所、API 21 ガード、API 14 以上の互換性、監査対象クラスの一覧を検証する。生成後の `check_ui.py` は実際の MPP DEX を逆アセンブルし、両WebViewに共通ポリシーが一度適用され、混在コンテンツ設定がAPIガード内にあることを確認する。設定、言語、バックアップ、メニュー、再生、コメント、画面分割の dev.9 回帰検証を継続する。

## 実機確認

検証用 MPP のインストール後、通常ログイン、Cookie セッションの保存、アプリ再起動後の再生、ログアウト後の再ログインを確認する。問題時は `adb logcat -b crash -d` と Morphe のパッチ適用ログを取得する。

## 最終監査の記録

- 比較の基準は Android 17（SC-52D）で動作確認済みの dev.9。dev.4 で解消した Morphe の警告も同端末のログで確認済み。
- 最初の dev.10 ビルド（48986706677）は Smali の分岐ラベル定義で失敗した。ラベル定義を修正し、回帰テストでは定義と分岐の双方を検査する。生成した DEX の検査は逆アセンブル時に付け直されるラベル名から独立させる。
- 対象実装はコミット `d42f7c16322cc0fb79339dbf0efeed81928bb5c1`。ローカル再構築と [Actions の dev-mpp](https://github.com/chikuwadon/nicoid-re-patches/actions/runs/48997461512/job/150706019351) はバイト単位で一致した。MPP の SHA-256 は `8c9b721e814ab512d0779ce42ceaaf95992079bdfbae4ecfd217f37f4476b15a`。
- dev.9 の実機合格済み MPP と静的比較。アプリ用ヘルパーの変更はログイン、ニコニ広告、版表示の4クラスで、共通ポリシー1クラスを追加した。パッチャーの DEX は29クラスを維持し監査対象一覧だけを変更した。Cast SDK とリソースはバイト単位で一致した。
- 設定 UI の既定値登録30クラス、言語と動画メニュー、バックアップの JSON 往復と破損時のロールバック、HLS、コメント描画モデル（動画46,656 / 生放送5,832）、画面分割440ケース、メモリ通知36ケース、ニコ生の配送モデル250位相が合格した。モデル結果は端末の FPS や総遅延の実測値と区別する。
- [Private patch build](https://github.com/chikuwadon/nicoid-re-patches/actions/runs/48997461512) と [CodeQL](https://github.com/chikuwadon/nicoid-re-patches/actions/runs/48997461548) は成功した。v2.4.6 は2026-12-13に[正式公開済み](https://github.com/chikuwadon/nicoid-re-patches/releases/tag/v2.4.6)。配布 MPP の SHA-256 は `0948192ace0d5dc61dd96418ef1595b507644ba09e07153464c5ed9658b2eb75`。
- Android 17 実機で Morphe の適用、ログイン・ログアウト、セッション維持、ニコニ広告の動作を確認済み。これらはユーザーによる実機確認であり、CI の結果とは区別する。Cast は検出・接続・再生を個別に確認する。コメント FPS、ライブ遅延、消費電力の定量比較は実機測定が必要である。ログ共有時は Cookie や認証情報を除く。

適用済み APK の minSdk 14 / targetSdk 29 は [dev.3 の確認結果](../v2.4.6-dev.3/README.md#android-17) を参照する。この候補は Manifest とリソースに差分がない。上記以外の復元、Cast、描画 FPS、ライブ遅延、消費電力は確認対象として残る。

## v2.4.6 再公開の実機確認

- 回帰原因は旧公開物を素の Gradle 出力から生成したことにあり、監査済みの累積 overlay を含む dev.10 の生成経路を正式版番号でも使用する。Cast のクラス監査と異常時停止を維持した。
- [再生成 CI](https://github.com/chikuwadon/nicoid-re-patches/actions/runs/49053048356) と [CodeQL](https://github.com/chikuwadon/nicoid-re-patches/actions/runs/49053048348) は成功。dev.10 との差分はマニフェストとヘルパーのみ。
- 2026-12-13、SC-52D / Android 17 / Morphe Manager 2.11.0 / Patcher 2.9.0 で修正版 v2.4.6 の適用と署名が成功。監査で 16,934 → 11,434 クラス、Cast SDK 527 クラスを確認。パッチ処理は 7.572 秒、全体は 12.259 秒。
- 再公開用 MPP の SHA-256 は `c1b5d107e27b49cf63c39b8d13d882ab8ca9b52bd59741a7d818785f745b2d41`。配布時は `patches-2.4.6.mpp` として同一バイト列を使用する。
