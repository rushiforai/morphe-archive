# ayufa-patches-jp（Ayufa Patches JP）
  <a href="https://morphe.software/add-source?github=Ayufa/ayufa-patches-jp">
    <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
  </a>
</p>

# ayufa-patches-jp（Ayufa Patches JP）

X（旧Twitter）・Twitch・Kick・Rumble の [Morphe](https://morphe.software/) パッチを **1つのパッチバンドル（`.mpp`）にまとめた、非公式の日本語化バンドル** です。

X 向けには `crimera/piko`（NewX）、Twitch / Kick / Rumble 向けには `jordanwoodson/lurk-morphe-patches`（Lurk）を、それぞれ本家プロジェクトからクローンして言語だけを日本語にした翻訳済みソースのコピーとして同梱しています（従来の `ryykitty/twitch-patched` は Lurk へ置き換えました。LINE は本家が公式に日本語対応したため v1.8.0 で、KakaoTalk は [Ayufa/ayufa-patches](https://github.com/Ayufa/ayufa-patches) へ移行したため v1.9.0 で、それぞれ収録を終了しました）。

| 対象アプリ | パッチの出どころ | 日本語化の方式 |
| --- | --- | --- |
| X（`com.twitter.android`） | [crimera/piko](https://github.com/crimera/piko) の `x-lite` ブランチ（NewX） | 翻訳済みソースのコピー（`sources/piko/`）。設定UIの日本語リソース追加＋パッチ説明の翻訳（パッチ名は本家の英語名のまま） |
| Twitch（`tv.twitch.android.app`）<br>Kick（`com.kick.mobile`）<br>Rumble（`com.rumble.battles`） | [jordanwoodson/lurk-morphe-patches](https://github.com/jordanwoodson/lurk-morphe-patches)（Lurk） | 翻訳済みソースのコピー（`sources/lurk/`）。Lurk 設定UIの日本語リソース追加（`lurk/strings/ja.json`）＋全156パッチの説明を翻訳（パッチ名は本家の英語名のまま） |

パッチ本体の機能は各本家そのままです。本家へプルリクエストや Issue などの書き込みは一切しません（取り込みは読み取り専用の一方向のみ。詳しくは [docs/UPSTREAM.md](docs/UPSTREAM.md)）。

## 収録パッチ

Morphe のパッチ一覧には、本家のパッチが機能ごとに表示されます（X 51件・Twitch 67件・Kick 44件・Rumble 45件、計207件）。使いたい機能を選んで適用でき、適用後の細かいオン・オフはアプリ内設定画面（X は NewX 設定、Twitch / Kick / Rumble は Lurk 設定）でも切り替えられます。

- **X（NewX）** — 広告除去、ダウンロード解放、タイムライン／プロフィールのカスタマイズなど、本家 x-lite のパッチ全51件。パッチの説明は日本語です（パッチ名は本家の英語名のまま。後述）。対応 X バージョンは本家 x-lite の指定どおりです。
- **Twitch（Lurk）** — 広告ブロック／ライブ広告ミュート／Drops・チャンネルポイント自動受け取り／7TV・BTTV・FFZ エモートとバッジ／削除済みメッセージ表示／チャットフィルター・オーバーレイ／クリップ保存／ブラックテーマ／バックグラウンド再生など、本家 Lurk のパッチ全67件。対応 Twitch は 32.4.0 です。
- **Kick（Lurk）** — 7TV エモートとバッジ／削除済みメッセージ表示／チャットフィルター・検索／広告ミュート・VOD 広告スキップ／バックグラウンド再生／ブラックテーマ／ホーム表示カスタマイズなど、本家 Lurk のパッチ全44件。対応 Kick は 40.35.9 です。
- **Rumble（Lurk）** — 広告ブロック／ローカル Premium 機能／Shorts・コメント・おすすめ非表示／バックグラウンド再生／再生速度・画質設定／チャットフィルター・削除済みメッセージ表示／ブラックテーマなど、本家 Lurk のパッチ全45件。対応 Rumble は 3.25.0 です。

Morphe Patcher 2.6.0 以上が必要です。再署名したアプリでは Google Play の課金は使えません。

## 使い方

1. 上のボタンから Morphe にこのリポジトリをパッチソースとして追加します。
2. 対応バージョンの X・Twitch・Kick・Rumble 公式 APK / APKM を選び、使いたいパッチを選択して適用・インストールします。

[Releases](https://github.com/Ayufa/ayufa-patches-jp/releases) に `.mpp` パッチバンドル（`patches-<バージョン>.mpp`）と `patches-list.json`（収録パッチ一覧）が含まれます。端末／アプリの言語が日本語の場合に、日本語化した部分が日本語で表示されます（Lurk 設定は **詳細 › 言語** からも切り替えられます）。

## 仕組み

ビルド（`build_combined.py`、GitHub Actions で実行）は次の流れです。本家をビルド時にクローンすることはなく、パッチを統合・改変する仕掛けもありません。

1. このリポジトリに保持する X 側の翻訳済みソース（`sources/piko/`、本家 Piko のツリーがビルドホストを兼ねます）を使い捨てのビルドツリーへコピーします。
2. Lurk 側の翻訳済みソース（`sources/lurk/`）を、パッチ定義・拡張機能（`extensions/lurk`）・リソース・コンパイル済み Hermes ランタイムごとビルドツリーへ注入します。
3. バンドル情報（名前・説明・配布元）をこのプロジェクトのものに書き換え、バージョンを設定して、1つの `.mpp` としてビルドします。

なお v1.1.x では、Morphe の一覧を「アプリごとに1パッチ」にまとめる傘パッチ構成を採用していましたが、内包する機能が1つでも失敗すると全体が適用されなくなる問題があったため、v1.2.0 でこの方式に戻しました。経緯は [docs/UPSTREAM.md](docs/UPSTREAM.md) にあります。

ビルド時の小さな適応（プラグイン世代差の吸収など）の内容は [docs/UPSTREAM.md](docs/UPSTREAM.md) に明記しています。

## 翻訳の範囲

- ✅ Piko設定UI（`values/newx/strings.xml` 全486件）
- ✅ Lurk設定UI・トースト・ラベル（`lurk/strings/ja.json` 全650件）
- ✅ Morphe の一覧に表示されるパッチの説明（X 全51件／Twitch 全67件／Kick 全44件／Rumble 全45件とも日本語）
- ⬜ パッチ名（タイトル）: 本家の英語名のまま。Morphe のパッチャーはパッチを名前順に実行するため、名前を翻訳すると実行順序が本家と変わってしまいます。そのため名前は絶対に翻訳しません（恒久ルール。経緯は [docs/UPSTREAM.md](docs/UPSTREAM.md) の「既知の問題」）
- ⬜ パッチのオプション（パッチ定義に埋め込まれたラベル・説明。英語のまま）
- ⬜ X 側の拡張機能コード内に直書きされた一部のトースト文字列（英語のまま）
- 英語のままにするもの: 設定キーなどの内部識別子、ブランド名・プロバイダー名、内部エラーやログの文字列

詳しくは [docs/LOCALIZATION.md](docs/LOCALIZATION.md) を参照してください。

## バージョン方針

このバンドルは **独自のセマンティックバージョニング**（タグ `vX.Y.Z`）で管理し、上流（Piko／twitch-patched／morphe-patches）のバージョンとは連動しません。初回は v1.0.0 です。上流の更新を取り込んだら内容に応じてバージョンを上げてリリースします。手順と方針は [docs/UPSTREAM.md](docs/UPSTREAM.md) にあります。

## 本家への配慮

- 本家リポジトリ（crimera/piko、crimera/piko-newx、jordanwoodson/lurk-morphe-patches、ryykitty/twitch-patched、andrewliang25/morphe-patches、AmpleReVanced/revanced-patches）への書き込みは一切しません。本家は読み取り専用（fetch／clone のみ）で参照します。
- クレジットとライセンスは本家に従います（GPL-3.0。本家の NOTICE にある Morphe の名称制限もそのまま保持しています）。

## ライセンス

[GPL-3.0](LICENSE)。本家および上流プロジェクトの帰属表示は [NOTICE](NOTICE) と `sources/` 内の各ファイルに保持しています。このプロジェクトは X、Twitch、Kick、Rumble、Morphe の各プロジェクトとは無関係です。

# Credits

- [crimera](https://github.com/crimera) - Piko / piko-newx 本家
- [jordanwoodson](https://github.com/jordanwoodson) - Lurk（lurk-morphe-patches）本家
- [ryykitty](https://github.com/ryykitty) - twitch-patched 本家（旧 Twitch パッチ）
- [andrewliang25](https://github.com/andrewliang25) - morphe-patches（LINE パッチ）本家
- [AmpleReVanced](https://github.com/AmpleReVanced) - revanced-patches（KakaoTalk パッチ）本家
- [morphe](https://github.com/MorpheApp) - patcher
- [revanced](https://github.com/ReVanced) - previous patcher
