# Gemini が聞き取る言語

Gemini はメインの言語と、Google アカウントのアシスタント設定にある言語を聞き取る。microG では後者が空のままになり、1 言語しか通じない。「Gemini voice languages」は、Google アプリの「設定 → 音声 → 言語」で選んだ言語を聞き取り用の一覧に加える。

- Gemini が作った一覧の順序と地域は変えない。同じ言語の別の地域は追加しない。
- 保存済みの言語、画面の表示言語、[メイン言語の保存](issue-13-settings.md) には影響しない。
- 音声設定の言語が 1 つなら、一覧は元のまま。
- 設定は `files/voice_search_settings.pb` のフィールド 1（BCP 47 の文字列の繰り返し）。読めない場合は元の一覧を使う。

## 新しい版への登録

一覧を作るコルーチンの `invokeSuspend` を対象にする。固有の文字列がないため DexKit のルールは追加していない。次の条件に合うクラスを探し、`voiceLanguagesTarget` に渡す。

1. 難読化されていない `RobinLocales` の `a` と `b` を両方読む `invokeSuspend`。17.85.19.ve では `Laotx;` の 1 件だけ。
2. 結果は `Locale` の List。RETURN_OBJECT は 1 件で、読み込み中はコルーチンの目印を返す。

対応中の Google 全版で候補を照合した。新版では次のコマンドで候補を抽出し、結果の型と戻り先を確認してから版別の定義を登録する。候補が 0 件または複数なら停止する。

    java -cp tools/morphe-desktop.jar scripts/java/FindVoiceLanguages.java /path/to/google.apk

| Google arm64 | ve | sa |
| --- | --- | --- |
| 17.82.15 | Laoiz;（単体・分割） | Laqhb; |
| 17.82.19 | Laoiz; | 対象なし |
| 17.84.16 | Laoqk; | Laqmq; |
| 17.85.19 | Laotx; | 対象なし |
| 17.85.20 | Laotx;（17.85.19.ve から継承） | Laqqc; |
| 17.86.10 | Laoys; | Laqwz; |

[全版の検証結果](assistant-improvements.md)。

## 確認

`VerifyVoiceLanguages.java` は設定の読み取りと一覧の結合を、`VerifyVoiceLanguages.kt` は追加した呼び出しと元の命令の保持を検査する。

2026-12-22、Google 17.85.19.ve.arm64 に適用して静的検査に成功。Android 13 のエミュレーターで設定ファイルからの追加を確認した。同じ箇所を Xposed モジュールで変更した実機では、英語に加えてドイツ語の文を聞き取った。言語を取り違えることも多い。

## 音声検索が開始直後に終わる場合

Android 17 と microG RE 7.6.0 の実機で、Google（Morphe）の音声検索がサーバーに PERMISSION_DENIED で拒否された。同じ起動中に microG は `Rejected access to android_id for package com.google.android.googlequicksearchbox.morphe` を記録した。microG は Google の署名か、`app.morphe.`、`app.revanced.`、`app.rvx.` で始まる名前のアプリだけに android_id を渡す。Xposed モジュールでこの判定にクローンを加えた端末では音声が使えた。Google 側のパッチでは変更できないため、microG 側での対応が必要。

[追加確認](assistant-fallbacks.md) で Gemini の英語とドイツ語の音声入力を確認した。3 言語以上の精度は未確認。Google 音声検索で認可を拒否された場合は、端末の音声認識で再試行できる。
