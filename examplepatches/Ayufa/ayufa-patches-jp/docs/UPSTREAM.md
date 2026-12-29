# Piko 上流への追従（`main` 安定版 / `dev` 開発版）

このリポジトリは、[crimera/piko](https://github.com/crimera/piko) の全パッチ（NewX・旧Twitter・Instagram・共通）をそのまま収録し、NewX設定画面の日本語文字列を維持・更新して配布するプロジェクトです。

- **`main` ブランチ（安定版）**: 本家 Piko の安定版 `main` を追跡し、通常リリースとして公開します。
- **`dev` ブランチ（開発版）**: 本家 Piko の `dev` を追跡し、Pre-release（`vX.Y.Z-dev.N`）として公開します。

## 変更の境界

- `sources/piko/` は各ブランチに対応する上流（`main` または `dev`）のソースコピーです。
- コピー元のブランチ、コミット、Pikoバージョンは `sources/piko/UPSTREAM_BASE.md` に記録します。
- 上流のパッチ実装、パッチ名、パッチ説明、オプション定義は変更しません。同期スクリプトはNewX設定UI用の日本語リソース以外の差分を許しません。
- 独自に維持する日本語化の対象は `values-ja-rJP/newx/strings.xml` の設定画面文字列です。既存の日本語訳を保ち、新しいキーは上流の日本語リソースから補います。上流にも訳がないキーは英語表示のまま同期レポートに示します。旧Twitter・Instagram・共通の日本語設定リソースは上流のものをそのまま収録します。
- 変更の流れは上流からこのリポジトリへの一方向です。本家へプルリクエスト、Issue、コメント等の書き込みはしません。

## 毎日の同期

`.github/workflows/upstream-sync.yml` は毎日06:17 UTC（日本時間15:17）にGitHub Actionsの定期実行で起動し、手動実行もできます。ローカルのスケジュールタスク（Hermes プロファイル `ayufa-patch-jp` の `scripts/ayufa_patches_jp_sync.py`、毎日15:30 JST）が予備として同じワークフローを `workflow_dispatch` で起動します。

1. `scripts/check_upstream_japanese.py` が上流 `crimera/piko` の `patches-list.json` に日本語のパッチ名・説明が入っていないか確認します。日本語が入っていた場合はワークフローを無効化してIssueで知らせ、以降の同期を停止します（このバンドルの終了判定）。
2. `scripts/test_sync_piko_upstream.py` を含む同期ロジックのテストを実行します。
3. `scripts/sync_piko_upstream.py` がPiko 安定版 `main` の最新ソースを取得し、NewX日本語設定リソースを合成します。
4. コードや説明を含むソース全体が上流と一致すること、設定文字列のプレースホルダーが一致することを確認します。
5. 変更がある場合だけPRを作成し、検証が通ったPRを自動でマージします（リリースは手動のままです）。

同期が中止された場合は、上流コードの差分・XML重複キー・プレースホルダーの不一致を解消してから再実行します。

## ビルドと検証

ビルドは`build_combined.py`が`sources/piko/`を使い捨てツリーへそのままコピーして行います。NewX・旧Twitter・Instagram・共通（`Disable Play Store updates`等）の全パッチと拡張機能を除外せずにビルドします。保存している上流ソースやパッチコードには手を加えません。

PikoのGradleカタログ、Patcherバージョン、パッチコードを独自に書き換えるビルド時適応は行いません。バンドル名・配布情報・バンドル版数だけは使い捨てツリーで設定します。

上流が共通ライブラリのGitHub Packagesレジストリを `crimera` org から `piko-org` org へ移行したため、使い捨てツリーの `settings.gradle.kts` に旧URL（`maven.pkg.github.com/crimera/`）が残っている場合だけ、`maven.pkg.github.com/piko-org/` に読み替えます（`rewrite_package_registry`。上流ソース自体は変更しません）。

`scripts/verify_bundle.py`は、バンドルの全拡張機能・設定リソース・MANIFESTを検査し、生成されたパッチ一覧の名前・説明・対象版宣言を上流`patches-list.json`の全件と照合します。上流コードに記された対象版は宣言値として記録しますが、同期・ビルド・一覧照合のみで実機互換性を確認したとは扱いません。

## 移行

この運用では `main` を Piko 安定版 `main`、`dev` を Piko `dev` に対応させ、上流の全パッチ・説明をそのまま収録します。

LINEの収録はv1.8.0で終了し、KakaoTalkの収録はv1.9.0で終了しました。どちらも現在のPikoバンドルには含まれません。

このバンドルは独自のセマンティックバージョニング（プレリリース `-dev.N` を含む）を使います。上流同期を含む更新は、内容に応じて独立したバージョンを決めます。
