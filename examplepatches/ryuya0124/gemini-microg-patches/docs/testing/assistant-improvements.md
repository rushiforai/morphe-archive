# PR #17 の統合確認

2026-12-24、[Assistant improvements](https://github.com/ryuya0124/gemini-microg-patches/pull/17) の 3 コミットを main と v0.3.34-dev.4 にそれぞれ統合して検証した。公開済みの MPP は変更していない。

## 対象と実行結果

| エミュレーター | 対象 |
| --- | --- |
| Android 12 | Google 17.82.15.ve 単体、17.82.15.sa、17.82.19.ve、17.84.16.ve / sa、17.85.19.ve |
| Android 14 | Google 17.82.15.ve 分割（config.mdpi 併用）、17.85.20.ve / sa、17.86.10.ve / sa |
| Android 17、ログイン済み | Google 17.85.20.ve と Gemini 345、353、361（minSdk 28 / 32）、444（minSdk 28 / 29 / 32） |

各構成で Google 11 入力、Gemini 7 入力の Morphe 既定パッチを確認。全組み合わせの直積ではない。VerifyVoiceLanguages、VerifyPatchedApps、VerifyGmsRouting でパッチ後の DEX を確認。Google のアプリ連携は版ごとに 771〜791 呼び出しを置換し、元の件数と一致した。

- Android 12・14 では全 Google 入力に対してテスト用アプリを用意し、起動先の選択と復元、元の Intent の保持、選んだアプリが処理できない操作のフォールバック、起動後の最前面パッケージ、Google ホームの表示を確認した。
- アプリ名の自己申告で操作を自動転送しない。初期値は元のアプリ。パッチ版しかない場合も利用者が選択する。Android 14 で元のアプリを削除したテストも実施し、署名情報の照会には別アプリの情報を返さないことを確認した。
- 起動先を単に resolveActivity(..., 0) で検索すると、CATEGORY_DEFAULT がないランチャーでも候補に入り、実際の起動時には ActivityNotFoundException が発生した。通常起動は明示的なランチャーを使い、それ以外の起動では Android の既定候補と公開状態・必要な権限を確認する。
- 全 Google 入力で音声設定の ja-JP と en-GB を en-US に統合し、英語の地域を維持して日本語だけを追加。microG RE 7.6.2 に位置情報権限がある場合とない場合のサービス選択も確認した。応答しないテスト用 Future は Android 12・14 で約 10 秒後に一度だけ完了通知された。
- Android 17 では各 Gemini 入力から設定の「パッチ済みアプリ」を開いた。選択の保存も確認した。開発版ではフィード、AMOLED、振動、アイコン設定が残り、Google 側の設定に連携先選択が混入しないことを確認した。
- 起動方法の追加修正前に両構成で scripts/emulator/test-google-matrix.sh を実行し、全 11 入力の既存テストに合格。修正後は全 Google 入力で上記の起動・音声言語・位置情報と DEX を再確認し、全 Gemini 入力の出力が修正前とバイト単位で一致することを確認した。

## 次回の手順

1. [音声言語](voice-languages.md) の候補を抽出して登録し、scripts/check-hook-profiles.sh --write で版別 JSON を更新する。対応版のフックが欠けている場合は検査を失敗させる。
2. 各 Google 入力に scripts/verify-apks.sh を実行。Google と Gemini の両方で VerifyGmsRouting を実行し、Gemini では --gemini を付ける。
3. 初期化できるテスト用 AVD で、元のアプリと同じ名前に .morphe を付けたテストアプリを用意する。両方に MAIN / LAUNCHER を設定し、独自のテスト用アクションには元のアプリだけ DEFAULT を設定する。元のアプリ、パッチ版、元のアプリの順に選び、実際の起動先を照合する。通常の端末や利用中のプロフィールのデータを消さない。
4. [位置情報](microg-location.md) と [連携先](patched-apps.md) の手順を確認する。会話、アバター、Drive、振動の回帰確認には scripts/emulator/test-google-matrix.sh を使う。

[追加確認と既知の制約](assistant-fallbacks.md)。音声入力と現在地の取得を確認した。音楽はテストプレーヤーで再生、停止、再開を確認し、配信サービスの再生は未確認。
