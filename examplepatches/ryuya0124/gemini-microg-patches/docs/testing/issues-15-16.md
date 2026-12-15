# 履歴・動画・会話更新・タスク名の検証手順

[Issue #15](https://github.com/ryuya0124/gemini-microg-patches/issues/15) と [Issue #16](https://github.com/ryuya0124/gemini-microg-patches/issues/16) の比較では Google 17.82.19.ve.arm64、Gemini 1.0.1029085851、microG RE 7.6.1 を使用する。新版では [確認表](../templates/issue-15-16-regression.md) を APK ごとに記入する。

## 標準サービスのない環境

標準サービスを無効にする検証は復元できる専用 AVD に限り、元の状態に戻す。LineageOS で標準サービスが未導入のケースは別に確認する。既存履歴、追加した通常チャット、検索結果から開く Web 由来の会話を区別する。固定済みや Task だけの確認では「すべて」の代わりにならない。
microG のサービス登録は action とパッケージの組み合わせで調べる。Google クローンの起動以降にその UID だけで API エラーを集計し、microG 内部のプロバイダエラーとは分ける。関連する [microG RE #429](https://github.com/MorpheApp/MicroG-RE/issues/429) も確認する。

## 会話更新

Google 17.82.19.ve の v0.3.25 適用 APK と比較対象の同じ Google APK を用意する。Android SDK 36、JDK 21、セットアップ済みのツール、テスト用エミュレータが必要。

```sh
scripts/emulator/test-conversation.sh emulator-5554 8219 before.apk after.apk
```

履歴と返信の受信処理に挿入されたメソッドへ合成データを渡す。英語の新旧二種と日本語、動作コード違い、本文違い、別のタイトル、元の応答が変化しないことを確認する。実際の会話への送受信は別途試す。別の版では JSON の受信クラス・フィールド・ビットを確認してからプローブを移植する。

## 動画と最近使ったアプリ

動画はモデル・アカウントをそろえてテンプレート一覧、カテゴリ、縦横比を別々に記録する。カードの種類や件数は固定しない。デバッグでは表示処理に渡る件数だけを集計し、本文・URL・アカウント情報を残さない。

Gemini を終了し、ランチャーから再度開く。履歴の実体となる Activity のラベルと、Android の taskDescription の label を確認する。ランチャーのアプリ情報メニューにはホスト側パッケージの名前が表示される場合がある。One UI 上でタスクカードの見出しも別途確認する。

## 2026-12-15 v0.3.26-dev.1

Google 17.82.19.ve、Gemini 361 単体版、microG RE 7.6.1、Android 12 と 17 の AVD。標準サービスを一時無効化したのは Android 12 のみで、試験後に元に戻した。

- 履歴の「すべて」に Task があるだけでは合格にできない。Android 12 で新しい通常チャットを送り再起動すると、検索にある会話が一覧から消えた。サービス名だけを修正しても通常履歴0件、Task 2件。履歴フィルタ作成と固定済みページの終端で同じ真偽値を読み、通常ページを取得せずに戻る。既存の固定済み・通常の分割取得経路を両方で選ぶと通常20件、Task 2件。計測コードは配布版から除外した。新版では「Fetching NonPinned conversations because Pinned request」を手掛かりに両方の読み出しと分岐方向を照合する。
- 配布候補でも両 OS で履歴一覧が復帰。Android 12 で再起動後に作成した会話を一覧・検索から確認し、検索結果を開き、追加送信と応答まで成功。「Can't open on mobile」自体は未再現で、一律に隠していない。
- microG RE 7.6.1 は Phenotype と Clearcut のサービスを独自の action で受け付ける。People は元の action でも解決できる。修正前のクローンに出た前二者の API_UNAVAILABLE は修正後の確認区間で観測されなかった。Android 12 はプロフィール写真を表示、17 は文字アイコンのままで OneGoogle の画像取得に IOException を観測。標準サービス未導入の LineageOS は未検証。
- 動画は 45711848・45755069 がピッカーと入力補助、45716822・45752743 がテンプレート取得経路、45827031 がカテゴリ情報のある場合の表示を担当する。カード表示は両 OS で復帰。Android 17 の調査ビルドで再取得後もカード44件、グループ0件、入力補助は Format のみ。カテゴリ・縦横比は未解決。動画は生成していない。
- 履歴と返信の計3フィールドで、英語の新しい更新警告が v0.3.25 では残り、本候補では除去されることを両 OS で合成試験した。他の警告と元データは維持。報告者の会話での再現は未確認。
- 両 OS の Gemini MainActivity ラベルと taskDescription.label が Gemini (Morphe) になった。Pixel のアプリ情報メニューは Google (Morphe)。Samsung One UI の見出しは未確認。
- 既定設定で Google 全10版と Gemini 345、361（base と単体）の適用とペア情報を検証。Gemini 332・353 は保管済み APK の挿入位置のみ。Google 17.82.19.ve の静的検証も通過。旧版での画面確認は未実施。

## 2026-12-15 v0.3.26-dev.2

Android 17 で Google (Morphe) のキャッシュだけを削除すると、dev.1 で写真取得時に OneGoogle の IOException が2回出て文字表示に戻った。通常の代替処理は MdiNotAvailableException のみを対象にしていた。写真取得だけに既存の代替ローダーを使い、アカウントの選択や一覧取得は変更していない。dev.2 で同じキャッシュ空の条件から写真が表示された。Android 12 でも同一アカウントの写真が一致した。アプリデータは保持した。

新版では「MDI Profile Sync not available on device.」のあるクラスを探す。写真要求の String と int を受け取るメソッドで、最初のフィールド読み出しが画面用ローダーの呼び出しに渡ること、代替フィールドが既存のフォールバック処理で使われていることを確かめる。写真のキャッシュがあると dev.1 でも再現しない。Google 全10版で MPP を適用し、両 AVD の 17.82.19.ve で会話更新の合成試験も再確認した。
