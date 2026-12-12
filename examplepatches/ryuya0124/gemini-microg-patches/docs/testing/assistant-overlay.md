# アシスタントの起動判定とモデル利用条件の回帰テスト

## PR #14 の確認

[MrEAlderson さんの PR #14](https://github.com/ryuya0124/gemini-microg-patches/pull/14) は 17.78.15.sa と 17.82.15.ve の起動判定を登録した。17.82.15.sa は ve の定義を継承するが、実際の起動クラスが異なる。17.82.19.ve は一致した。各版の DEX でクラス、判定フラグ、分岐先を照合して明示した。既定で有効。端末の既定アシスタントは変更しない。

2026-12-12 に 17.70.11.ve から 17.82.19.ve までの登録済み 11 版で、元 APK に 512 MiB のパッチャーで既定パッチを適用した。開発中の 17.80.19.ve で DEX 圧縮時に一度メモリが不足した。対象クラスを直接取得する変更後、11 版の再実行に成功。Manager の端末別メモリ上限や分割 APK の結合は今回の試験に含めていない。

## 実行方法

UTF-8 の TSV に versionName、変更前 APK、変更後 APK のパスをタブ区切りで記入する。ヘッダーは付けない。各行で同じ版の APK を指定する。Android 12 と 17 のエミュレーターでそれぞれ実行する。

```sh
scripts/emulator/test-assistant-policy.sh emulator-5632 local/tests.tsv
scripts/emulator/test-assistant-policy.sh emulator-5634 local/tests.tsv
```

APK 内の起動判定とモデル一覧の保存処理を Android ランタイム上で呼ぶ。端末へのアプリのインストール、アカウント接続、チャット送信はしない。

- 変更前はフラグが無効ならアカウント確認へ進み、テスト用のサービス未接続状態で停止する。変更後は同じ入力で有効の結果を返す。元から有効な場合も確認する。
- [Issue #13](issue-13-model-policy.md) の利用条件が省略されるケースは、保存済みの条件に目印を付けて検証する。モデル一覧変更、利用状態変更、初回取得、明示的な空の条件、応答が null の場合も確認する。
- API 31 と 37 の両方で当時の 12 版を比較した。17.54.18.ve のみ保管済みクローンの DEX と試験用マニフェストで 2 パッチを適用した。この版の元 APK 全体への適用は未確認。
- 実際のアシスタント画面の表示、音声起動、Pro で送信後に Auto に戻る現象はこの試験では判定できない。モデル一覧の鍵表示とタップ先の詳しい検証は 17.80.18.ve、17.82.19.ve 用の test-model-policy.sh を使う。

## 新しい版を追加するとき

1. DexKit の gemini_assistant_activation で「#FCF MA:Tng is force enabled」を検索する。直前の iget-boolean、if-eqz のレジスターと分岐先がログを含むブロックの直後かを確認する。
2. 対象の版に assistantOverlayTarget を登録する。sa と ve は個別に照合する。scripts/check-hook-profiles.sh --write で JSON を更新する。
3. 利用条件の保存処理で時計、状態保持オブジェクト、応答中の利用条件フィールドを確認する。保存先メッセージの dynamicMethod でフィールド e に対応する要素クラスを調べ、テスト用の版別設定に追加する。
4. 上記の試験に加え、既定のアシスタントを選べる端末でショートカットからの起動を確認する。

## 次版の対応範囲

最終構成では Google 17.54.18.ve と 17.70.11.ve を外した。Morphe の適用対象は両方とも 0 件。残る 10 版は既定設定で「Enable assistant overlay」と「Restore Gemini controls and media UI」の両方を含むことを確認した。Gemini ランチャーの 4 版は変更していない。

## Galaxy での確認（2026-12-12）

Google 17.82.19.ve.arm64 の同じ署名・同じ自動更新防止設定の APK を比較した。変更点は Enable assistant overlay の追加だけ。Galaxy の Android ランタイム上で、同じ合成入力を使って両 APK の起動判定を実行した。無効の入力は変更前にアカウント判定に進み、変更後は有効を返した。元から有効な入力は両方で有効だった。

セキュアフォルダへの上書き後にランチャーから Gemini の MainActivity が開いた。端末の VoiceInteractionManager が対応ユーザーに挙げたのは通常領域だけで、既定のアシスタントは公式版のまま。セキュアフォルダのクローンを直接指定した ASSIST と VOICE_ASSIST は Google 検索を開き、VOICE_COMMAND でもオーバーレイ表示を確認できなかった。通常領域でクローンを既定にした場合の表示確認は残る。

## ログイン済みエミュレーターでの表示確認（2026-12-12）

v0.3.21 の公開 MPP を Google 17.82.19.ve.arm64 に既定設定で適用し、Gemini 1.0.1029085851 と組み合わせた。Android 12（API 31）と Android 17（API 37）でそれぞれ Google (Morphe) を既定のアシスタントに設定。音声対話サービスの接続先がクローンであることを確認した。

- microG RE 7.5.0 で Google アカウントを追加した直後は双方とも接続エラー (4)。ログに RESTRICTED_CLIENT が出た。Android 17 では Google アプリの再起動だけでは解消しなかった。
- microG RE を 7.6.1 に上書きし、同じアカウントで初期設定を完了した。Android 12 はテスト端末上で GET_ACCOUNTS と EXTENDED_ACCESS を個別に許可した。
- Android の画面設定を開き、adb shell input keyevent KEYCODE_ASSIST を実行した。両方で設定画面を背景に FloatyActivity の「Ask Gemini」が表示され、再度呼び出しても表示された。Android 12 の録音許可は戻る操作で閉じた。
- 7.6.0 は試験していない。特定版を最低要件とはみなさない。音声認識やチャット送信は試験の対象外。
