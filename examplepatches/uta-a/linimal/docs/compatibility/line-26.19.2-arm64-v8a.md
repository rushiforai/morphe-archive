# LINE 26.19.2 arm64-v8a 互換性契約

## 許可する入力

Linimal v1 は次だけを許可します。

- `jp.naver.line.android`
- versionName `26.19.2`、versionCode `261920183`
- minSdk 30、targetSdk 36
- SHA-256 が `reference/line-26.19.2-arm64-v8a.json` と完全一致する APKM

base APK、`split_config.arm64_v8a.apk`、および 2 種の density split（`xxhdpi`・`xxxhdpi`）は必須です。base manifest の `requiredSplitTypes` は `base__abi,base__density` でなければなりません。APKM の全 split は原本契約の SHA-256 で検証します。arm64-v8a 以外をパッチ対象として許可するものではありません。

## 成立性ゲート

preflight の成功は入力同一性と元署名を確認するだけであり、変更後アプリの成立を意味しません。arm64 実機で同一鍵による再署名・install・起動を確認し、少なくともログイン、session restore、送受信、通知、deep link、音声/ビデオ通話、native library load、process death と再起動を公式版と比較します。

- 静的・ビルド検証（2026-12-04 完了）: preflight 成功、全 88 パッチ ID の `assets/linimal/patch-status.json` が `OK`（`expectedTargetCount == actualTargetCount`）、出力 APK の全 15 DEX ファイルが `dexdump -f` および `d8 --min-api 30` 検証を通過、さらに全 15 DEX 約 640 万参照の静的アクセス可視性走査で違反 0 件を確認。
- 実機検証（2026-12-04〜12-05、`CPH2797` / Android 16 SDK 36 / arm64-v8a）:
  - 既存 LINE `26.16.0` から同一署名でデータ保持の上書きインストールに成功。
  - `cmd package compile -f -m verify jp.naver.line.android` 成功（LINE / Linimal 関連の Verifier エラー 0 件）。
  - コールドスタート（`MainActivity` まで 966 ms）・セッション維持・トーク長押しプレビューメニュー（初回に検出した `kotlin.jvm.internal.f.receiver` の `IllegalAccessError` を `getBoundReceiver()` 経由へ修正後）を含む実機動作を確認済み。

署名または integrity 検査が主要機能を妨げた場合、go/no-go とします。別 versionCode、`version = null`、armeabi-v7a のみの入力、将来版は v1 で拒否します。

## 26.16.0 からの主な変更点

- APKM 構成が 1arch/2dpi（`arm64_v8a` + `xxhdpi`・`xxxhdpi`）となり、`minSdk` は `30`、`targetSdk` は `36`。base は 14 DEX、arm64 split は 73 native library。証明書 lineage（V3.0 / V3.1）と Source Stamp は同一。
- R8 の最適化・難読化がさらに変化した:
  - Compose `Modifier.foldIn` の引数順が `(Function2, Object)Object` へ入れ替わった（`RuntimeTypes` は両順を動的に解決）。
  - リソース ID は `LinimalResourceCatalogPatch` が `public.xml` から動的解決する構成に移行。
  - 下部タブの `TIMELINE_NAVIGATION`（VOOM）が削除され、`MainActivityTabManager` のタブ位置検索が `List.indexOf` へインライン化された。
  - ホームフィードの `HomeFeedUnitBigVisual` が `HomeFeedUnitMarketingSingle` へ置き換わった。
  - チャットプレビューのメニュー構築が `ChatPreviewMenuItems` 経由に変わり、`ChatHistoryPreviewActivity` のコールバック参照からチャット情報を取得する形になった。
  - 既読人数ラベルの表示切り替えが単一の `setVisibility(I)V` へ統合された。
  - チャット送信メソッドの 3 番目の引数が `boolean` から `StateFlow` オブジェクトに変わった。
- 26.17–26.19 で追加された公式機能に対する DEX 監査結果:
  - **Passkeys（FIDO2 / WebAuthn）**: `GoogleAuthRoutingHooks` は `TYPE_GOOGLE_ID_TOKEN_CREDENTIAL` のみを MicroG-RE へ振り分けるため Passkey リクエストには干渉しない。ただし再署名 APK では署名証明書ハッシュが公式と異なるため、Android の Digital Asset Links 検証により Passkey 登録・認証は原則失敗する（既知の制限）。
  - **メッセージ予約送信（Scheduled Messages）**: `ScheduledMessageRegistrar` 等の予約経路は通常送信フック（`ReadWithoutReceiptSendPatch`）および既読送信ゲート（`MainChatReadReceiptPatch`）を経由しないため、既読をつけずに読む機能で予約操作による誤既読は発生しない。

## 未対応の入口と既知の制限

- 再署名 APK では署名証明書が公式と異なるため、Passkeys（Digital Asset Links 検証を伴う生体認証ログイン）は利用できない。
- 入力中の `@` 候補に出る Agent i は抑制しない。
- GlobalHome の最近の履歴と MatomeCarousel は対象外。
- 26.17–26.19 で追加された新領域（トークタブ内「友だち」サブタブのバナー枠、LINE AI Pet 設定、通話録音・プレミアムブロック等の LYP 訴求）は現時点では既存パッチの対象外。
- 未解析の経路: `read_up` 系更新、OpenChat と AI キャラクターの既読。
- 途中のメッセージまでの既読は提供しない。`lastMessageId` に途中の位置を送っても、相手の公式 Web 版 LINE では全行に既読が付いた。
- 全体既読の実行中に回転が重なると、まれに結果のトーストが出ない。既読の状態は正しく終了する。
