# 送信取消時の Premium 登録案内（LINE 26.19.2）

「広告 → 送信取消時の案内を非表示」は既定 OFF。既存の `linimal.premium` と `linimal.patch.premium-unsend` を使う。以前の 1/1 は `UnsendMessagePromotionDialog` の表示だけを数えていた。今回は以下の 5 件をすべて特定できたときだけ変更する。一部でも欠ければ注入しない。

| 表示 | 26.19.2 での確認箇所 | ON の挙動 |
|---|---|---|
| 取消前の確認 | `fo1.g0.b` | `PremiumData` の `isPremiumUnsendEligibleUser` が真なら注入位置を通らない。偽の場合も確認画面の種類が `SUPPORT_SILENTLY` のときだけ `DESCRIPTION_AND_WARNING` に切り替え、LINE の通常の確認画面を使う。時刻比較、通常取消、閉じる操作はそのまま。 |
| 取消履歴のリンク | `vs1.q4.f0` | 本文は呼び出し側ですでに描画済み。資格の取得・キャッシュ後、`chat_premiumunsend_link_learnmoreaboutfeature` を使った改行とリンクの追記から、LINE 自身のリンク非表示時と同じ終了位置へ分岐する。 |
| 期限超過 | `eo1.f3.a` | 通常の加入案内 1 か所とライトプランのアップグレード案内 2 か所の表示直前に挿入する。ライトプランでは画面の状態と同じダイアログの有無を確認する公式の分岐が先に実行され、表示不可なら通知もしない。LINE の `chathistory_message_format_unsent_aftertimelimit` をトーストで表示する。未初期化や通知処理の例外時は公式のポップアップを残す。利用規約への同意処理は対象外。 |
| トーク内のチップ | `dw1.b0.a` | 非会員向けの `PremiumUnsend` だけを公式の `Gone` に切り替える。コルーチン中断や他のチップは変更しない。 |
| 長押しメニューの吹き出し | `eo1.a2.run` | 非会員向けの「最大7日前のメッセージを取消可能」を抑制する。メニューそのものと会員向けの表示は残す。 |

難読化名は調査時の索引であり、照合条件ではない。`PremiumUnsendAgreementDialog` も `ARGUMENT_UTS_PARAM` を使うので、キー単独で抑制しない。

## 検証と実機確認手順

- 端末から読み取った既存パッチ適用済みの 26.19.2 の DEX で、新しい 5 経路を Morphe Patcher 1.11.0 により照合・試験注入し、再出力した DEX の分岐先を確認した。
- 2026-12-15 に公式 LINE 26.19.2 arm64-v8a APKM に対して Java 17 の全テスト・`buildAndroid`、Morphe Desktop 1.14.0 での全 63 パッチ適用（embedded patch-status 92/92 OK、`linimal.patch.premium-unsend` 5/5 OK）、全 15 DEX の `dexdump -f` / `d8 --min-api 32` を確認し、CPH2797 へ同一署名で上書きインストールして ART 全 DEX verify・cold start（`FATAL EXCEPTION` / `VerifyError` 0 件）および実機での表示を確認した。
- 非会員で未読・既読の自分のメッセージを長押しする。設定 OFF と ON で確認画面を比較し、「閉じる」では取り消されず、通常の「送信取消」では本文が消えることを確認する。取消履歴は残り、ON ではリンクも余分な空行もないこと。トーク再入室後と相手側の取消履歴も確認する。
- 期限超過時は ON で期限切れの通知が出て、元のメッセージが残ること。特典を利用できるアカウントでは未読時の通知なし取消が引き続き選択できること。表示回数に制限のあるチップと吹き出しは、OFF 時にも出る条件で比較する。
