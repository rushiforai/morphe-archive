# Haiagaru 日本語Wiki

- [導入と使い方](../使い方.md)
- [よくある質問](faq.md)
- [更新履歴](../CHANGELOG.md)

## 最新の正式版

[Haiagaru 1.84.0](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.84.0)

### 追加機能

MEGA同期とSiki同期に自動処理のWi-Fi限定設定を追加しました。設定はサービスごとに独立し、初期状態はOFFです。

### 同期設定
- MEGAの自動同期・自動バックアップは、Wi-Fi接続時だけ実行する設定を追加しました。Wi-Fiがない場合は接続まで待ちます。
- Sikiの起動時・定期同期にもWi-Fi限定設定を追加しました。起動時にWi-Fiがない場合は後で再試行し、定期同期もWi-Fi接続まで保留します。
- Wi-Fi限定を有効にしていても、Sikiの「今すぐ同期」、MEGAの「今すぐ同期」、手動バックアップ・復元はモバイル回線で実行できます。

### 起動・復帰とANRの改善
- SikiのJobServiceで、設定・ログイン状態の確認と同期処理をバックグラウンドへ移し、onStartJob／onStopJobの応答を短くしました。下スワイプ更新後に記録されたジョブ応答ANRへの対策です。
- ChMateの履歴・スレ一覧に対するDAT落ち判定をバックグラウンドで行い、URL解決と判定結果をキャッシュします。履歴更新時の重複したアダプター通知も抑えます。
- MEGAの起動時処理を初回描画後に行い、Siki同期と自動バックアップの確認をバックグラウンドで順番に処理します。
- 実機の合成データによる12,000行履歴の確認では、メインスレッド上のネイティブURL解決が0件となり、投影処理は約140〜310msでした。

### ビルド
- Android向けMPPの`:patches:buildAndroid`が成功しました。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)
