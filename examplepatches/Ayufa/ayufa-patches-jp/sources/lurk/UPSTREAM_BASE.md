# 取り込み元（ベース）の記録

この `sources/lurk/` は、本家 [jordanwoodson/lurk-morphe-patches](https://github.com/jordanwoodson/lurk-morphe-patches) の
ソースツリーをコピーし、表示文字列を日本語化したものです
（方式はリポジトリの `docs/UPSTREAM.md` / `docs/LOCALIZATION.md` を参照）。
本家へは読み取り専用の一方向のみで、書き込みは一切しません。

- branch: main
- tag: v1.25.1
- commit: 2b428d2e64c845f6ed81cacbe0ffca72653d0b9e
- commit-date: 2026-12-12
- recorded: 2026-12-14（従来の `sources/twitch/`（`ryykitty/twitch-patched`）を置き換える形で、Twitch / Kick / Rumble の Lurk パッチセットを取り込み）

取り込み範囲:

- `patches/src/main/kotlin/io/`（Kick / Rumble / Twitch / shared パッチ定義）
- `patches/src/main/resources/`（`kick/`、`lurk/strings/`、`rumble/`）
- `patches/src/main/runtime/`（Kick / Twitch の Hermes ランタイム JS）
- `extensions/shared/`（Lurk 共通拡張。ビルド時に `extensions/lurk/` として注入）
- `bin/lib/compile-hermes.py`（Hermes コンパイラのピン留め情報・検証参照用）
- `tests/shared/test_strings.py` および `tests/shared/registry/`（日本語訳 `ja.json` の網羅・プレースホルダ検証用）

日本語化の内容:

- アプリ内 Lurk 設定画面・トースト・ラベル: `patches/src/main/resources/lurk/strings/ja.json` を追加し、`Translations.kt` の `LANGUAGES` に `"ja"` を追加。
- Morphe のパッチ一覧に表示される説明: Kotlin パッチ宣言の `description` 全156件（Twitch 67件・Kick 44件・Rumble 45件）を日本語化。パッチ名（`name`）は恒久ルールにより本家の英語名のまま保持。

本家の更新を取り込んだら、このファイルの tag / commit を更新してください。
