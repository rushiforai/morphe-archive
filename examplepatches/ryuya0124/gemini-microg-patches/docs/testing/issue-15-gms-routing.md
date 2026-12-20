# Issue #15 の Google APK と microG RE の接続先

[報告 #15](https://github.com/ryuya0124/gemini-microg-patches/issues/15) / [MicroG-RE #429](https://github.com/MorpheApp/MicroG-RE/issues/429) / [画面とキャッシュの検証](issues-15-16.md)

## 切り分け

#15 のログにあるのは Google 側の Phenotype.API と ClearcutLogger.API の API_UNAVAILABLE（17）。People.API の接続失敗は掲載されていない。
#429 は microG 側で設定を反映した後の変更通知が失敗する問題。サービスの接続に成功しても発生し得る。2 件を同じエラーとして扱わない。

### Google 側

17.82.19.ve.arm64（301847980）で比較。数値は全 classes*.dex 内の直接の文字列読み出し命令の個数。左が標準 GMS 名、右が microG 名。

| 対象 | v0.3.25 | v0.3.26-dev.2 / dev.3 |
| --- | --- | --- |
| パッケージ名そのもの | 0 / 119 | 0 / 119 |
| Phenotype の authority | 0 / 3 | 0 / 3 |
| Phenotype の content URI | 0 / 1 | 0 / 1 |
| Phenotype の service.START | 1 / 0 | 0 / 1 |
| Clearcut Logger の service.START | 1 / 0 | 0 / 1 |
| People の service.START | 1 / 0 | 1 / 0 |

- v0.3.25 の書き換え漏れは Phenotype と Clearcut Logger の起動アクション。dev.1 から対処。dev.3 の BaseGmsClient.I() は `app.revanced.android.gms` を返す。People の起動アクションは標準名のままでも下記のとおり解決する。People の標準名の authority や content URI を直接使う命令は検出されなかった。
- Binder のインターフェース名、追加データのキー、診断文にも標準名が残る。これらは接続先と区別する。別サービスの Clearcut Sampler は両名とも解決せず、People の連絡先同期用 THIRD_PARTY_START も 3 版の manifest に見当たらない。アバター取得に使われた証拠はない。
- dev.2 の既定設定で作成済みの 10 APK で同じ検査を実施。17.72.17.ve、17.76.20.ve、17.78.14.ve、17.78.15.sa、17.80.18.sa / ve、17.80.19.ve、17.82.15.sa / ve、17.82.19.ve が通過。dev.3 は 17.82.19.ve のみ検査。v0.3.25 では 2 件の漏れを検出して失敗することも確認。
- この検査の範囲は直接の文字列参照。実行時の文字列組み立て、サーバー応答、個別のアカウントでの実際の呼び出しは別途確認する。

### 標準 GMS のない Android 14 / API 34

AOSP arm64 の専用エミュレータ、ユーザー 0、アカウントなし。microG RE 7.6.1、7.6.2-dev.5、7.6.2 をそれぞれ単独で導入し、独立したテストアプリで同じ結果を確認。サービスの検索対象は `app.revanced.android.gms` に限定。

| 操作 | 標準 GMS 名 | microG 名 |
| --- | --- | --- |
| People 起動先の検索 | microG PeopleService | microG PeopleService |
| Phenotype 起動先の検索 | なし | microG PhenotypeService |
| Clearcut Logger 起動先の検索 | なし | microG ClearcutLoggerService |
| Phenotype プロバイダの検索 | なし | app.revanced.android.gms |
| テスト用 URI への notifyChange | SecurityException | 成功 |

microG RE 3 版の PhenotypeDatabase.publishCommittedConfiguration は `com.google.android.gms.phenotype` を Uri.Builder.authority に渡し、パッケージ名をパスに追加して ContentResolver.notifyChange を呼ぶ。公開プロバイダは `app.revanced.android.gms.phenotype`。テストアプリから標準名で通知すると #429 と同じ `Failed to find provider com.google.android.gms.phenotype for user 0` が発生した。Google / Gemini の MPP は microG APK 内の通知先を変更しない。

## 再実行

プロジェクトのビルド用ツールを用意する。端末テストには JDK、Android SDK 36、build-tools 36.0.0、adb、zip が必要。標準 GMS なしの使い捨て Android 14 AVD に検査対象の microG RE を導入して実行する。テストアプリは終了時に削除する。

```sh
scripts/verify-gms-routing.sh /path/to/patched-google.apk
scripts/emulator/test-gms-routing.sh emulator-5666
```

## 残る確認

再現できたのは通知処理単体。LineageOS 21 上でのログイン後の同期、「すべて」が空になる現象、検索結果を開けない現象、写真の欠落との因果関係は未確定。dev.2 の OneGoogle 写真取得の代替処理は別経路。次は同じ端末とアカウントで、一覧の更新、検索結果の選択、写真の読み込みを分け、各操作の直前直後で Google 側の 17、microG 側の通知例外、OneGoogle の読み込みエラーを照合する。アカウント名、会話本文、URI のパス、認証情報は記録しない。

## microG を変更しない場合の対応範囲

- 7.6.1、7.6.2-dev.5、7.6.2 の PhenotypeDatabase.commitConfiguration は通常の成功経路で DB トランザクションを終了してから戻る。ExtensionsKt.commitPhenotypeConfiguration にはその戻り後に publishCommittedConfiguration を呼ぶ経路がある。通知失敗から保存失敗までは断定できない。通知の前に常に新しい設定が保存されるとも限らない。エラーコード 8 の一律成功扱いはしない。
- Google 17.82.19.ve の dev.3 適用済み APK で、Lfcck;->b() はプロバイダと所有パッケージが一致しても ApplicationInfo の FLAG_SYSTEM または FLAG_UPDATED_SYSTEM_APP がなければ、そのプロバイダから値を取得しない。dev.2 適用済み 10 APK でも Phenotype の authority を含むクラスに同じフラグマスクと resolveContentProvider 呼び出しを確認した。RouteProbe の microG.systemOrUpdatedSystemApp は標準 GMS なしの Android 14 に通常インストールした上記 3 版でいずれも false。これは特定の読み込み経路の制約であり、他の API や #15 の画面が必ずこの経路を通る証拠ではない。
- したがって設定の再読込だけで解決すると仮定しない。既存の分割取得（GeminiTaskHistoryPatch）と写真用の代替ローダー（AccountAvatar）で各機能を個別に扱う。これらの動作確認は Android 12 / 17。標準 GMS なしの 14 では今回ログイン後の画面を検証していない。
- 検索から開けない場合は、同じ通常チャットを一覧から開いた場合と検索から開いた場合で、会話取得の成否、画面遷移、入力欄の有無、モバイル非対応の応答の有無を比較する。dev.3 の Google 17.82.19.ve と Gemini 361 のリソース文字列出力、Google 元 APK の DEX 文字列では該当の英語文面を検出できなかった。Google のリソース取得時に aapt2 の警告があり、これだけでサーバー由来とは判定できない。

## v0.3.26-dev.4 ローカル候補

Google 17.82.19.ve（301847980）、Gemini 1.0.1029085851（361、単体）、microG RE 7.6.1。microG 本体は変更していない。GitHub へのリリースや Issue の解決報告は行っていない。

### 新たに確認した現象

Google と Gemini は別プロセスで GMS クライアントを初期化する。Google 側の確認だけでは起動用アプリの失敗を見落とす。標準 GMS を無効にした Android 12 の使い捨て環境で、従来の Gemini クローンが ConnectionResult=3 を記録し、通知 ID 10436 を出した。標準の Google アプリなど、無関係なプロセスが同じ通知を出すこともある。必ずパッケージと PID を照合する。

- Gemini の既定パッチでも microG を queries に追加し、GMS パッケージ、Phenotype の authority と URI、Phenotype と Clearcut Logger の起動アクションを置換する。Google への引き渡し回数は別に検査する。署名検査は変更しない。
- Android 12 の同じ環境で dev.4 を適用した両アプリの通知 ID 10436 は 0 件。通知を出す他パッケージが画面に重なるので、操作時のみ一時的にヘッドアップ表示を止めた。システムの通知一覧は停止前と復元後に確認した。
- 起動用 Gemini の Phenotype.API には引き続き SERVICE_INVALID が出る。Android 12 は署名不一致、標準 GMS と Play ストアのない Android 14 は Play ストア不在を記録した。実験設定の登録を省略した試作でも構成の再取得が残ったため、その試作は採用していない。Google クローンの search と interactor の両プロセスには、この確認区間で同じ API 警告は出なかった。

### 検証内容と限界

- Android 12 のログイン済みテスト用 AVD の一時セッション。v0.3.25 では通常の検証会話が「すべて」の先頭から欠落していたが、検索からは開けた。候補では一覧に表示。試作で検索結果を開き、検証会話に短文を追送して指定どおりの返答を確認。最終 MPP で両アプリを作り直して上書き後、直前の返答を検索し、過去の本文と入力欄を確認して再度追送。指定した別の返答を受信。写真についてはアバター位置に多色の描画を確認したのみ。正しい写真かは今回の画像解析だけでは判断しない。
- AOSP Android 14、標準 GMS なし。専用の別 AVD で 7.6.1 と dev.4 を使い、Google クローンの MainActivity とログイン画面まで確認。通知プロバイダ試験は前回と同じ結果。ログイン後の実際の画面は未確認。ログイン用 GP_AOSP_34（5666、7.6.2）は比較元の v0.3.25 ペアを残してある。ログイン後はその状態で症状とログを確認してから dev.4 に両方上書きし、同じ会話で比較する。
- Android 12 と 14 で ConversationProbe の旧版と候補版が期待どおりに動作。合成した #15 の文言は保持し、#16 と混同していない。実際の「Can't open on mobile」は未再現。
- dev.4 の MPP を Gemini 332、345、361（base と単体）に適用し、manifest と DEX を確認。353 は旧パッチ済み APK で旧参照を確認しただけで、元 APK からの適用は未検証。Google は 17.82.19.ve を確認した。旧版の Gemini 361 で検査が失敗することも確認した。

### 追加の再検証手順

```sh
scripts/verify-gms-routing.sh --gemini /path/to/patched-gemini.apk
scripts/verify-gms-routing.sh /path/to/patched-google.apk
adb -s emulator-5666 shell setprop log.tag.GPChatProbe DEBUG
adb -s emulator-5666 logcat -v tag GPChatProbe:D '*:S'
# 再現試験が終わったらログを止める
adb -s emulator-5666 shell setprop log.tag.GPChatProbe INFO
```

診断には会話 ID、本文、アカウント情報、警告の原文を含めない。17.82.19.ve で履歴応答のリストの有無を rows、警告を notice として記録する。mobile は報告された英語の組み合わせ、update は既知の更新警告。出力がない場合は受信経路を通ったか不明。rows=present は表示成功を保証しない。画面の本文と入力欄、追加送信の返答を別々に確認する。

## dev.7 のプロフィール写真

[報告者の確認結果](https://github.com/ryuya0124/gemini-microg-patches/issues/15)では、dev.3 で「すべて」と通常の検索結果は復旧した。同じ端末の2アカウントで写真だけがイニシャルのまま。ほかに1件だけモバイルで開けない会話が残る。Web 限定かは不明なので、モバイル非対応のカードを一律には除去しない。

### 判明した経路

- microG RE 7.6.2 の PeopleServiceImpl の loadOwnerAvatar は、PeopleManager.getOwnerAvatarFile が null の場合にも、成功ステータスと空のファイル記述子を返せる。Google 17.82.19.ve の fatz.apply はこの場合に null を返す。デコードできなかった場合も null になり得る。これは API_UNAVAILABLE やサービス未登録とは異なる。報告者の端末が実際にこの経路を通ったことは未確認。
- dev.6 の OneGoogle は写真のみ People 優先で、成功扱いの空画像で終了する。dev.7 ではその場合に限り、同じリクエスト・アカウント・サイズでアプリ既存の MDI に一度問い合わせる。People に画像があればそのまま使用。両方が空、MDI が未提供、または読み込み中の IOException では画像なし。権限エラーは呼び出し側に返す。アカウント一覧・認可・保存先は変更しない。
- Google 17.82.19.ve では fato.j の写真専用コールバック fatm を使用する。各版の GEMINI_ACCOUNT_AVATAR から写真メソッドを選び、非同期処理は既存のバックアップクラスの呼び出しとシグネチャから解決する。17.80.19.ve のみキャプチャされたサイズが short。他は int。MDI が構成されず最初から People しか使えない環境や、両者とも写真を返せない場合には復元できない。

### 回帰試験

元の同じ Google APK に dev.6 と dev.7 をそれぞれ既定設定で適用する。AVD 名とバージョンは対象に合わせる。

```sh
scripts/emulator/test-photo.sh emulator-5656 17.82.19.ve.arm64 before.apk after.apk
```

- テストは APK 内の実際の非同期取得メソッドに合成プロバイダを渡す。実アカウントやネットワークは使用しない。空画像からの復帰、A → B → A のアカウントと画像の対応、同じサイズでの再試行、画像があるときの呼び出し回数、両方が空、入出力エラー、権限エラーを確認する。
- Android 17 / API 37 の既存テストデータを使う一時 AVD で Google 17.82.19.ve と Gemini 361 を更新し、チャット画面とプロフィール位置に多色の画像が出ることを確認。キャッシュが効いた可能性がある。データを初期化した別の一時セッションではアカウントの権限確認までで終了。新規のログインや権限付与は行っていない。
- 標準 GMS なしの Android 14 / API 34 と microG RE 7.6.1 では両アプリ更新後にログイン案内まで確認した。更新前の起動中に microG の CheckinService のタイムアウトを1回観測。写真取得との因果関係は未確認。LineageOS 上の実アカウント2件での再現と復旧は未確認。
- dev.7 の配布用 MPP は Google 対応全10版に既定設定で適用。API 34 と37のそれぞれで10版 × 8ケースが dev.6 と dev.7 の双方で期待どおり。17.82.19.ve では元 APK との比較で AvatarProbe の A → B → A と未登録アカウントの照合にも通過した。既にこの修正が入った v0.3.25 は AvatarProbe の未修正側には使えない。会話警告は dev.5 と dev.7 で各159ケース、接続先の検査も通過。
