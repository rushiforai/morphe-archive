# 日本語化の方針と範囲（ayufa-patches-jp）

いずれも「本家をクローンし、言語だけを日本語にする」方式で、翻訳済みソースのコピーを保持します（X 側: `sources/piko/`、Lurk 側: `sources/lurk/`）。

**恒久ルール: パッチ名（タイトル）は絶対に翻訳しません。** Morphe のパッチャーはパッチを名前の文字列順に実行するため、名前を変えると実行順序が本家と入れ替わり、本家で成功する構成でも失敗します（X 12.39.0-prod.01 で実証済み。詳細は `docs/UPSTREAM.md` の「既知の問題」）。両アプリとも、パッチ宣言の `name` は本家の英語名のまま保持し、日本語化するのは `description` とアプリ内 UI 文字列だけです。本家が新しいパッチを追加した場合も同じです。

## X 側（Piko / NewX）: ソース直接翻訳方式

本家 `crimera/piko` の `x-lite` ブランチには、Piko 設定 UI の文字列
`patches/src/main/resources/addresources/values/newx/strings.xml`（486件）の
日本語訳が存在しません（Crowdin の対象にも含まれていません）。
v1.1.x まではこの日本語訳をオーバーレイとして保持していましたが、
v1.2.0 からは Twitch 側と同じくソースのコピーを保持する方式に統一し、
翻訳はすべてコピー（`sources/piko/`）の中で完結します。

翻訳するもの:

- Piko 設定 UI の表示文字列 全486件: `sources/piko/patches/src/main/resources/addresources/values-ja-rJP/newx/strings.xml` に実ファイルとして保持します（本家に無い日本語リソースの追加）。
- Morphe のパッチ一覧に表示される説明: パッチ宣言（Kotlin ソース）の `description` 全51件を日本語に書き換えています。設定 UI 側に同じ機能の訳がある場合は、そちらに合わせます。`name` は本家の英語名のままです（上記の恒久ルール）。
- 未訳のキーは Android のフォールバックで英語表示になります（壊れることはありません）。

翻訳しないもの:

- 拡張機能コード内に直書きされた一部のトースト文字列（英語のまま）。
- パッチのオプション（`stringOption` 等）のラベル・説明（英語のまま）。
- 設定キーなどの内部識別子、ブランド名・プロバイダー名、内部エラーやログの文字列。
- 共有文字列（`values/shared`）は本家に既存の日本語訳を利用します。

### X 側の更新手順（本家に新しい文字列が増えたら）

1. 本家 `values/newx/strings.xml` のキーと、`sources/piko/` の日本語ファイルのキーを比べます（ビルド時に未訳キーは "untranslated string(s)" としてログに出ます）。
2. 増えたキーを翻訳して日本語ファイルに追加します。**プレースホルダ（`%1$s`、`%2$d`、`%%` など）は英語版と完全一致**させてください。
3. 本家がパッチ宣言の説明を変えたり、新しいパッチを足したりしたら、説明だけを日本語に訳してコピーへ反映し、`scripts/verify_bundle.py` の `EXPECTED_PATCHES` を更新します。名前は本家の英語名をそのまま使います（新しいパッチも同様。絶対に翻訳しない）。

### X 側の用語の統一

- post → ポスト、timeline → タイムライン、For You → おすすめ、Following → フォロー中
- Repost → リポスト、Like → いいね、Bookmark → ブックマーク、Share → 共有
- Piko / NewX / Grok などの固有名詞は英語のまま
- `translatable="false"` の文字列は英語版をそのまま保持

## Lurk 側（Twitch・Kick・Rumble）: 翻訳リソース追加＋説明直接翻訳方式

本家 `jordanwoodson/lurk-morphe-patches` にはアプリ内設定 UI・トースト・ラベル用の多言語 JSON リソースの仕組み（`patches/src/main/resources/lurk/strings/<tag>.json`）がありますが、日本語訳は存在しません。また、Morphe のパッチ一覧に表示される説明は英語で直書きされています。そのため、`sources/lurk/` にソースのコピーを保持し、日本語リソースの追加とパッチ説明の翻訳を行います。

翻訳するもの:

- Lurk 設定 UI・トースト・ラベル 全650件（`screen` 156件＋`settings` 494件）: `sources/lurk/patches/src/main/resources/lurk/strings/ja.json` を追加し、`Translations.kt` の `LANGUAGES` に `"ja"` を追加しています。端末／アプリの言語が日本語のときに自動で日本語表示になり、Lurk 設定の **詳細 › 言語** からも選択できます。
- Morphe のパッチ一覧に表示される説明: パッチ宣言（Kotlin ソース）の `description` 全156件（Twitch 67件・Kick 44件・Rumble 45件）および Kick 共通の `OTA_UPDATES_OFF` 文字列を日本語に書き換えています。`name` は本家の英語名のままです（上記の恒久ルール）。

翻訳しないもの:

- パッチのオプション（`stringOption` / `booleanOption`）のラベル・説明（英語のまま）。
- 設定キーなどの内部識別子、エクスポート設定・バグ報告・ログ・例外メッセージ。
- ブランド名・サービス名・プロバイダー名: Lurk、Twitch、Kick、Rumble、7TV、BetterTTV、FrankerFaceZ、Chatterino、ExoPlayer、KICKs、Rants、Drops、Turbo など。

検証には本家付属の `python3 sources/lurk/tests/shared/test_strings.py` を使い、未訳キー・余剰キー・プレースホルダ（`%s`, `%d`, `%1$s`）・改行の一致を自動チェックしています。

### 旧 Twitch 側（ryykitty/twitch-patched）: Lurk へ置き換え（2026-12-14）

従来の `sources/twitch/`（`ryykitty/twitch-patched`、Twitch 31.8.0 系・13件＋Ayufa独自1件）は、`jordanwoodson/lurk-morphe-patches`（Twitch 32.4.0・67件＋Kick・Rumble）と対象アプリおよびパッチ名が競合するため、Lurk へ置き換えて削除しました。

## LINE 側: 収録終了（2026-11-26）

本家 andrewliang25/morphe-patches が公式の日本語訳を提供し始めたため、LINE パッチの収録と翻訳は v1.8.0 で終了しました（経緯は `docs/UPSTREAM.md` の「LINE 側: 収録終了」参照）。かつては Twitch 側と同じソース直接翻訳方式で、`sources/line/` にコピーを保持していました。

## KakaoTalk 側: Ayufa/ayufa-patches へ移行（2026-12-08）

KakaoTalk パッチのコピー（X 側と同じ addresources 方式で、設定 UI の日本語リソース追加＋パッチ説明の翻訳を行っていたもの）は [Ayufa/ayufa-patches](https://github.com/Ayufa/ayufa-patches) へ移行し、このバンドルでの収録と翻訳は v1.9.0 で終了しました（経緯は `docs/UPSTREAM.md` の「KakaoTalk 側: Ayufa/ayufa-patches へ移行」参照）。移行先では、パッチ説明は英語原文に戻し、設定 UI の文字列は端末／アプリの言語に自動で追随する形（英語・日本語・韓国語）で収録しています。

## 表記の方針

- 設定名は簡潔に（Twitch 本家の「簡潔なラベル」方針に合わせる）。
- 説明文は元の文末ピリオドに合わせて「。」で終える。
- 件数表示は「{全体}件中{一部}件を非表示中です。」のように、日本語の語順に入れ替える（コード側の文字列連結の順序も合わせて変更している）。
