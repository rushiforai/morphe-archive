# Google アプリで未ログイン時に表示される Discover エラー

## 再現と原因

Google 17.85.19.ve.arm64 のホームで「Couldn't connect to Discover」が表示され、再試行しても同じカードに戻る。Android 14 AOSP + microG 7.6.2 のクローンと、Google Play 搭載 API 37 の同じ版の純正 APK で再現した。両方で Discover 更新時の gRPC が INVALID_ARGUMENT（Application credential header not valid.）を返した。拒否に至るサーバー側の条件は未特定。AOSP 上の純正 APK は Google Play 開発者サービス不足の画面になるため、純正との比較には Play 搭載環境を使う。

## 対応の範囲

既定の MicroG Account Permissions で、Google の Discover がこの拒否を受け、アプリから見える microG アカウントが 0 件のときに限り、Google 純正のログイン案内を使う。Android がアカウントを非表示にした場合と未登録は判別できない。アカウント照会が例外になった場合は元の表示を保つ。認証情報、通信、元のエラーコード、成功したフィードは変更しない。未ログインで記事を取得する機能は提供しない。

17.78 / 17.80 と 17.82 以降で例外を変換するクラスが異なる。更新時には DiscoverSignIn.kt のストリーム描画メソッド、エラー種別 3 件の cause、signed out error の直前で List.contains に渡される純正カードを確認する。画面文言や難読化された固定クラス名には依存しない。サーバーのエラー文が変わると元の表示に戻る。VerifyDiscoverSignIn.java はビルド時に通常の通信障害などを除外できるか検査する。

## 回帰確認

検証用 0.3.30-dev.1。API 34、アカウント未登録、microG 7.6.2。配信用 JSON は変更していない。

- Google 17.78.14.ve / 17.85.19.ve でログイン案内を確認。カードの Sign in からアカウント選択を経て microG の Add Account まで進めた。ユーザー情報は入力していない。
- 17.85.19.ve は機内モードで再起動して Try again が残ることを確認。通信復帰後に再試行し、純正のログイン案内に切り替わった。検索欄から Android を検索して結果画面を確認した。
- Desktop 2.8.0-dev.1 で Google 10 版 11 入力、Gemini 4 版 5 入力に既定パッチを適用し、16 件のクローン検査に成功。Google の全入力で純正カードの検出を確認。
- 残る確認項目はログイン済みアカウントでの Discover 表示。ログイン後のサーバー応答や記事取得は未確認。

## 正式版 0.3.30

Android 14 arm64、RAM 2.5 GiB、microG 7.6.2 のアカウント未登録状態で確認。Morphe Manager 2.12.0 安定版の初期設定で Google 17.85.19.ve.arm64 に 21 件適用、警告 0 件。保存した APK をインストールし、Discover のカードから microG のアカウント追加画面に遷移した。機内モードでは再試行を維持し、接続復帰後の再試行でログイン案内に戻った。Google 17.78.14.ve.arm64 でも同じログイン導線を確認。ログイン後の記事取得は未検証。

Desktop 2.8.0-dev.1 で Google 10 版 11 入力すべてから Discover の描画処理を検出。Gemini 4 版 5 入力を含む 16 件で既定パッチの適用とクローン検査に成功した。Discover の修正は Google アプリ側に含まれる。
