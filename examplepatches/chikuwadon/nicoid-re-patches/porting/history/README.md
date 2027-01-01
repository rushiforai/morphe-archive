# 履歴資材の整理と再現

現行ビルドの正本は引き続き `porting/current-build.json` と、その所有者・累積入力である。現行の再現、Gradleコンパイル、回帰試験、CodeQLの明示的な抽出、ライセンス通知、v1.10.1の公開基準、v2.1.0の独立した出典検証を保持する。履歴のためだけに残していた入力は通常の作業ツリーから取り除き、必要時にのみ固定Gitオブジェクトから取得する。

- 整理前の公開コミット: `64c44bbb9b03c9d20bddf49d207653c8cd6bc585`
- Gitツリー: `4137dcaea65b7805ed37eafdd9b32f270747cbc6`
- [全アーカイブ索引](archive.json)：パス、Git blob/tree SHA、ファイル数・バイト数、公開済みMPPのSHA-256
- 対象：過去版のrevision 84ディレクトリ、旧canonical入口22ディレクトリ、v2.2.0の再現専用overlayと重複した公開MPP 2本
- 整理前の実ファイル8,173件（95,419,424 bytes）。現行branchの展開容量を削減するものであり、Gitの全履歴や旧公開ソースアーカイブの容量削減ではない。現行CodeQLは現行ツリーと既存の明示的なコンパイル対象を検査し、過去版専用コードを再調査する際は同じ履歴checkoutの当時の検証手順を使用する。

## 履歴を参照するとき

通常の開発・CIで古いアーカイブを全展開する必要はない。手元に固定コミットのGitオブジェクトがある場合、オフラインで以下が利用できる（リポジトリ直下から実行、出力は新しい外部ディレクトリ/ファイル）。

```sh
python3 -B porting/history/archive.py verify
python3 -B porting/history/archive.py checkout ../nicoid-history
```

浅いclone等で固定コミットがない場合だけ、次のコマンドを明示的に実行して再試行する。GitHubの同一公開リポジトリを固定SHAで取得する。タグ、作業ブランチ、既存ファイル、リリース、配信メタデータは変更しない。ネットワーク通信を暗黙には実行しない。

```sh
python3 -B porting/history/archive.py fetch
python3 -B porting/history/archive.py verify
```

この履歴checkoutは整理直前のソース一式であり、過去の任意バージョンへ現在のversion値を切り替える手順ではない。公開版そのものの公式コードや版固有のGradle設定・リリース時検証が必要な場合は、元の不変の公開タグ/当時の固定コミットを独立worktreeで使用する。現行設定を過去の正式版に戻したり、旧版を再公開したりしない。元の固定入力、正規のPatcherおよびツールのSHA照合を継続する。

## 大容量の旧版入力の取得

v2.2.0復旧専用overlayおよび過去の公開済みMPPの比較/生成が必要なときは、既存の版固有の入口が厳密な照合後にGitから一時展開する。旧版再現のための入力は現行版の再現に代用しない。指定したパスがなければ停止し、最新/近似版へフォールバックしない。

個別取得の例:

```sh
python3 -B porting/history/archive.py file porting/revisions/v2.4.5-release/inputs/patches-2.4.5.mpp ../patches-2.4.5.mpp
python3 -B porting/history/archive.py tree porting/revisions/v2.2.0-recovery/bridge/overlays ../v220-overlays
```

過去の公開MPPを別の信頼済みローカルファイルとして保持している場合、`file ... OUTPUT --source /absolute/original.mpp` も使用できる。既存の旧版コマンドでも `NICOID_HISTORY_INPUT_DIR` に外部キャッシュのルートを明示指定できる（上記アーカイブ索引のリポジトリ相対パスで配置する）。指定されたローカル入力の長さ、Git blob IDおよびSHA-256の全一致を必須とする。指定入力の不一致時は他の入力に切り替えず失敗する。treeの各ファイルは名前、モード、長さ、Git blob IDおよび全件照合で検証する。既存の個別ソース・MPP検査も変更せず保持する。既存出力・symlink・未登録パスを拒否し、Git replacement objectは使用しない。

## 今後の整理

アプリの回帰入力、Gradleの通常コンパイル、現行/将来の累積ビルドおよび現在のCIで参照する履歴資材は無条件に除去しない。実際の参照閉包、ライセンス、独立版再現、現行MPPのバイト一致を確認後、固定Gitコミットと索引に追加し、必要な入口で安全に取得する。既存の索引の固定コミットを変更して履歴を上書きしない。別スナップショットの追加時は索引形式を拡張し、既存復元テストを維持する。
