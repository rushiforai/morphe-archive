<p>
  <a href="https://morphe.software/add-source?github=Ayufa/ayufa-patches-jp">
    <img src="assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
  </a>
</p>

# ayufa-patches-jp（Ayufa Patches JP）

X（NewX / 旧Twitter）・Instagram・共通向けの [Morphe](https://morphe.software/) パッチを収録した、非公式の日本語設定UIバンドル（`.mpp`）です。パッチ本体とパッチ一覧の説明文は、[crimera/piko](https://github.com/crimera/piko) の全パッチのまま収録します。`main` ブランチは本家の安定版 `main`、`dev` ブランチ（Pre-release）は本家の `dev` にそれぞれ対応します。このリポジトリで独自に調整するのはPiko NewX設定画面の日本語文字列だけです（旧Twitter・Instagram・共通には上流の日本語リソースをそのまま収録します）。

| チャンネル | 上流 | このリポジトリでの変更 |
| --- | --- | --- |
| 安定版（`main`） | Piko 安定版 `main` の全パッチ | `sources/piko/` に上流ソースをそのまま保持し、NewX設定画面の日本語リソースのみ維持・更新 |
| 開発版（`dev` / Pre-release） | Piko `dev` の全パッチ | 同上（`dev` ブランチで追跡・Pre-release 公開） |

## 収録内容と対応版について

上流Pikoの全パッチ（NewX・旧Twitter・Instagram・共通）をそのまま収録し、Morpheの一覧から選べます。パッチ名・説明・実装コードは上流のものを使い、このリポジトリでは翻訳・改変しません。

各アプリの対象バージョンは上流Pikoの宣言をそのまま引き継ぎます。この宣言は上流コード上の対象一覧であり、実機での適用確認とは区別しています。リリースごとのNewX宣言値は `build-metadata.json` に記録します。

バンドルはPiko本家のGradleカタログにあるPatcherバージョンを使ってビルドします。ビルドに使ったPatcher-Versionは、公開バンドルのMANIFESTに記録されます。再署名したアプリではGoogle Playの課金は使えません。

## 使い方

1. 上のボタンからMorpheにこのリポジトリをパッチソースとして追加します。
2. 利用するXのAPK/APKMとパッチを選び、適用します。

[Releases](https://github.com/Ayufa/ayufa-patches-jp/releases)には`.mpp`バンドルと収録パッチ一覧`patches-list.json`を掲載します。日本語の表示は端末またはアプリの言語設定に従います。

## 同期とビルド

GitHub Actionsが毎日（06:17 UTC / 日本時間15:17）Pikoの安定版 `main` を確認し、更新があればPRを作成して自動でマージします（ローカルのスケジュールタスクが毎日15:30 JSTに予備として同じ同期を起動します）。同期スクリプトは、上流ソースの差分がNewX設定画面の日本語リソースと追跡記録だけに限られることを検証します。検証が通った同期PRは自動でマージします（リリースは手動のままです）。上流の `patches-list.json` に日本語のパッチ名・説明が入った時点で、この毎日の同期は自動で停止します。

ビルドでは、上流ソースを使い捨てツリーへそのままコピーし、Pikoの全パッチ（NewX・旧Twitter・Instagram・共通）を除外せずにビルドします。パッチコードや説明文は書き換えません。バンドル情報とリリース番号のみ一時ツリーで設定します。詳しくは[上流同期の方針](docs/UPSTREAM.md)を参照してください。

## 日本語化の範囲

- 日本語化するもの: Pikoの設定画面に表示される文字列リソース。
- 翻訳しないもの: パッチ名、パッチ説明、パッチオプション、パッチコード。いずれも上流のままです。
- 設定リソースに新しいキーが増えた場合、上流の日本語リソースがあれば補い、なければ英語表示として同期レポートに記録します。

詳細は[日本語化の範囲](docs/LOCALIZATION.md)をご覧ください。

## バージョンとライセンス

このバンドルは独自のセマンティックバージョニング（タグ`vX.Y.Z`）で管理し、Pikoのバージョンとは連動しません。ライセンスは[GPL-3.0](LICENSE)です。上流プロジェクトの表示と帰属情報は[NOTICE](NOTICE)および`sources/`内に保持しています。このプロジェクトはXやMorpheの各プロジェクトとは無関係です。
