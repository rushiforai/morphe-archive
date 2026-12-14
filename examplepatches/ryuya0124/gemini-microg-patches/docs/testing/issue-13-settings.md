# Issue #13 の追加報告と検証記録

2026-12-14。対象は [v0.3.24 への追加報告](https://github.com/ryuya0124/gemini-microg-patches/issues/13#issuecomment-7693915225)。Google 17.82.19.ve.arm64、Gemini 1.0.1029085851、microG RE 7.6.1。Android 12（API 31）と Android 17（API 37）のログイン済みエミュレーターを使用した。Google 側の既定パッチを変更し、Gemini ランチャーは据え置いた。

## 確認内容

| 症状 | 再現と変更 | 結果と確認範囲 |
| --- | --- | --- |
| 4 Carbon が消える | Android 12 で通常一覧にはなく、アカウントのモデルポリシーに鍵付きの行が2件あった。モデル選択の画面はアップグレード案内のキーが一致しない鍵付き行を除外する。案内のデータ取得とモデル別のキー取得を有効にした。 | 両機で鍵付きの 4 Carbon → Unlock 4 Carbon → Upgrade を確認。購入、課金、モデルへの送信はしていない。サーバーから対象行や案内を受け取れなければ表示は保証できない。 |
| ホームとメニューでアカウントが違う | 同じ親画面でアバターの子フラグメントを検索する2経路が固定タグを共有していた。表示用タグに既存のローカル AccountId の整数を付け、検索と登録で同じタグを使う。 | 実APKの2経路に合成IDを渡す試験で A→B→A の検索が旧 B→B→B、新 A→B→A。状態保存後の未知IDも旧 B、新は該当なし。実際のログインは各機1アカウント。報告者の写真のずれが同じ原因か、2つの実アカウントでの切り替えと再起動後の表示は未確認。 |
| Task が Chat のまま | 旧版で Task が選択されても Ask Gemini、Auto、Thinking level が残った。描画分岐の書き換えをやめ、Task の共通設定を初期化する。 | 両機で Neon を選び Task に切り替えるとタスク用の入力欄と候補になり、Auto と Thinking level が消える。Chat で再表示。入力例は言語や表示タイミングで変わる。送信やタスク登録は行っていない。 |
| 通知と Task 設定 | Notifications の生成条件を復元。Task 初期化に合わせ Spark / Scheduled actions の代わりに Task settings が出る。 | 両機で通知設定の中身を確認。API 37 は OS 側の通知許可が必要。通知の配信は未検証。Task settings を押すと Chrome へ遷移。初回同意以降のウェブ画面は未検証。 |
| 音声設定の項目がない | Voice の Guided vision in Live を生成する条件を復元。 | 両機でスイッチ表示を確認。カメラでの利用は未検証。 |
| 言語の保存に失敗 | API 31 で Assistant 共通の保存処理が PERMISSION_DENIED を返し一覧に残った。Gemini 専用の保存経路を使い、元の保存処理と再起動を維持。 | 両機で英語（米国）→英語（英国）→英語（米国）を確認し、再起動後も設定を確認。変更対象は端末内の Gemini のメイン言語。Assistant や他端末への同期、第二言語、ヘブライ語からの変更は未検証。 |

## 次の版を調べるとき

1. `scripts/discover-hooks.sh GOOGLE.apk` の候補を版別 JSON と突き合わせる。17.72.17.ve と 17.82.19.ve で追加ルールを確認した。フラグは登録と読み取りが両方ヒットする。名前空間 `com.google.android.apps.search.assistant.mobile.user` と実際のパッケージ内の参照先を確認する。数値だけで候補を選ばない。
2. 17.82.19.ve の Task は `45815656`（Lxqk;->d の共有プロバイダー、名前空間は命令4）。独立した Show Chat / Task switch にのみ登録する。ほかの修正は Restore Gemini controls and media UI 内。通知は `45800160`、Guided vision は `45806255`。Lckky; の G と ad の初期化まで追える。
3. Carbon は [以前の条件消失](issue-13-model-policy.md) と別経路。Lbecj;->invokeSuspend が利用条件と案内の Map を突き合わせる。Lxvv;->l の `45808993` だけでは復元せず、Lbzrt; のモデル別キー処理に渡す `45851975` も必要だった。45856518 と 45889645 の組み合わせでは解消せず、採用していない。契約、モデルID、鍵、購入判定に固定値を入れない。
4. `ACCOUNT_AVATAR_FRAGMENT` は2メソッドが正しい。両方の検索と追加が同じタグを使うか確認する。アカウント名、メール、認証情報は記録しない。ログインアカウントを2つ使える場合は画像だけで判断せず、選択後のホームとメニューの実アカウントが一致し、画面を作り直しても混ざらないことを確認する。
5. 言語は `Setting primary locale to Assistant supported.` と `Setting primary locale to Gemini only.` の2メソッドを同時に呼び分ける親を特定する。17.82.19.ve は Laokn;->d から e または f へ進む。主言語更新だけを Gemini 側へ分岐し、保存失敗の通知は残す。

## 回帰確認

対応10版の Google APK（17.72.17.ve、17.76.20.ve、17.78.14.ve、17.78.15.sa、17.80.18.sa/ve、17.80.19.ve、17.82.15.sa/ve、17.82.19.ve）で既定の MPP 適用、VerifyTaskModeSwitch、MainActivity の分岐検査を実施。全版の画面を操作したわけではない。17.82.19.ve は verify-apks.sh も実施。17.80.18.ve と 17.82.19.ve は両機で既存の合成モデルポリシー回帰試験を実施した。

```sh
scripts/check-repo.sh
scripts/build-mpp.sh
scripts/check-hook-profiles.sh
scripts/emulator/test-account-avatar.sh "$SERIAL" 8219 "$BEFORE_8219" "$AFTER_8219"
scripts/emulator/test-model-policy.sh "$SERIAL" 8219 "$BEFORE_POLICY_8219" "$AFTER_8219"
```

アバターの比較元は今回のタグ変更がない 17.82.19.ve。テストは検索候補をメモリ上に用意して実APKの検索処理を実行する。モデルポリシーの比較元には従来の保存修正が入る前の APK を使う。実機更新、公開、Issue への返信はこの作業に含まない。

## v0.3.25-dev.1 公開後の追加確認

2026-12-14。[プレリリース](https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.3.25-dev.1) を公開し、[Issue #13 に画像4枚で返信](https://github.com/ryuya0124/gemini-microg-patches/issues/13#issuecomment-7698829811)。安定版は v0.3.24 のまま。公開 MPP と更新情報のダウンロード後に SHA-256 を照合した。

- 公開用 MPP を既定設定で Google 全10版と Gemini 1.0.1029085851 の単体版および元のベースに適用。Android 12 と 17 には Google 17.82.19.ve と Gemini の単体版を両方上書きした。Android 12 で鍵付き Carbon と Upgrade 案内を確認。
- Android 17 の Task で日本語の挨拶3つを学ぶ5分間の学習プランを単発で依頼。送信後に Task Progress を開き、完了した手順のチェックを確認。Google と Gemini の両プロセスを停止し、再起動後に履歴の Japanese Language Study Plan を開き、同じ回答と完了した進捗を再確認した。通常の応答文だけで判定せず、進捗ボタンのアクセシビリティ名 Task Progress（assistant_robin_agent_task_progress_a11y）と表示内容を確認する。
- テスト会話は履歴に残した。定期実行、外部アプリ連携、実アカウント2つでの切り替えは未検証。実機は未更新。

## v0.3.25 正式版

[報告者の再確認](https://github.com/ryuya0124/gemini-microg-patches/issues/13#issuecomment-7699677153)で、v0.3.25-dev.1 を両アプリに適用して6件すべて解消したとの報告あり。実際に2アカウントを切り替えた際、ホームとメニューのプロフィール画像が一致することも確認された。正式版も同じ修正を使用する。
