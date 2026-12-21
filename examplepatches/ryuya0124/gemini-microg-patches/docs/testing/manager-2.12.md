# Morphe Manager 2.11 / 2.12 の検証

対象は [安定版 2.11.0](https://github.com/MorpheApp/morphe-manager/releases/tag/v2.11.0) と [開発版 2.12.0-dev.6](https://github.com/MorpheApp/morphe-manager/releases/tag/v2.12.0-dev.6)。公開済みの 0.3.28 と区別するため、検証用の作業コピーだけを 0.3.29-dev.1 にしてビルドした。配信用の patches-bundle.json は変更していない。

## Android 版の再現手順と結果

Android 14 / API 34 arm64 の専用エミュレーターで Manager を新規インストールし、Sources → Add からローカル MPP を追加。Google 17.85.19.ve.arm64 の単体 APK と Gemini 444 の元 APK をそれぞれファイルから選んだ。設定やパッチ選択は初期値のまま。Gemini は Manager がバージョン名順で 361 を案内するため、444 の確認では「いいえ、すでに持っています」を選ぶ。

| Manager | RAM | MPP | Google 警告 | Gemini 警告 | Google 平均 / 最大 |
| --- | ---: | --- | ---: | ---: | ---: |
| 2.12.0-dev.6 | 6 GiB | 0.3.28 | 41 | 8 | 288 / 569 MB |
| 2.12.0-dev.6 | 6 GiB | 0.3.29-dev.1 | 0 | 0 | 215 / 423 MB |
| 2.11.0 | 6 GiB | 0.3.29-dev.1 | 0 | 0 | 228 / 401 MB |
| 2.12.0-dev.6 | 2.5 GiB | 0.3.29-dev.1 | 0 | 0 | 240 / 473 MB |

いずれも Google 21 件、Gemini 5 件で完了画面まで確認。メモリは各条件 1 回の Manager レポート値で、削減率や再現性は未確定。2 GiB 指定はエミュレーターが 2560 MB に補正した。分割 APK の結合、生成 APK のインストール、ログインや会話は今回の検証に含まない。[以前のメモリ検証](morphe-manager-memory.md)

## 次回の確認

- ビルド時に JVM クラスから `META-INF/morphe/patch-classes` を生成する。今回の対象は 71 クラス中 22 クラス。Android DEX の公開静的フィールドと引数なしのメソッドから照合し、一覧から 1 件削ったテストでは VerifyMpp がエラーになった。
- 同じ MPP から一覧だけを取り除いたコピーを用意し、Morphe Desktop 2.8.0-dev.1 の `list-patches -pvx` を比較。表示順を除く 27 件の内容が一致した。旧版との比較でもパッチ名、初期選択、対象の版とコードは同じ。
- Manager は標準出力を警告に分類する。進捗と成功は patchLogger.info、任意の候補に関する補足は fine、利用者に確認が必要な場合は warning を使う。失敗を隠すためにログ全体を無効にはしない。
- `bash scripts/build-mpp.sh` と `bash scripts/check-hook-profiles.sh` を実行する。Google の検証対象は ARM64_V8A、最低 API 30。Gemini は 345 / 353 / 361 / 444 が順に API 29 / 32 / 28 / 32。複数の APK が同じ版とコードを共有するときは検証済みの最低値を登録する。個々の APK の最低 API は別途確認する。345 の API 29 は[既存検証](google-17.78.15-sa.md)に基づく。
- Desktop 2.8.0-dev.1 で登録済み SHA-256 と一致する Google 10 版 11 入力、Gemini 4 版 5 入力に既定パッチを適用した。17.82.15.ve と 361 は各 2 入力。全 16 レポートで success が真、failedPatches が空、適用数は Google 21 件または Gemini 5 件。分割版は base のみ検証した。

## 正式版 0.3.29

専用の Android 14 arm64 エミュレーター（RAM 2.5 GiB）で 2.11.0 と [2.12.0-dev.7](https://github.com/MorpheApp/morphe-manager/releases/tag/v2.12.0-dev.7) を使用。両方でパッチソースを新規に取り込み、Google 17.85.19.ve.arm64 は 21 件、Gemini 444 は 5 件、いずれも初期設定で警告 0 件。dev.7 で前版 0.3.28 の Google を処理すると警告 41 件を再現した。

- dev.7 で保存した両 APK の署名、クローンの権限・プロバイダー、microG の参照を検査し、microG 7.6.2 と一緒にインストール。Gemini から Google 側の Gemini 画面に移り、ログイン操作で microG のアカウント追加画面に到達した。アカウントの登録や送信は実施していない。
- 初回の起動待ちは約 10 秒でタイムアウトしたが、権限案内を表示した。両アプリを停止してからの再起動と、Google からの切り替えは成功し、クラッシュ記録はなかった。
- Google 検索画面は起動した。未ログイン時の Discover 接続エラーは同じ端末で 0.3.28 でも再現した。原因は未特定。
- Manager の版名順による 444 から 361 への更新案内は dev.7 でも確認。444 を使う場合は元 APK を手動で指定する。
- Desktop 2.8.0-dev.1 で同じ 14 版 16 入力を再検査。全件で既定パッチ適用とクローンの権限・プロバイダー検査に成功。外部の更新停止パッチは使用していないため、元の versionCode が維持されることを検査した。
