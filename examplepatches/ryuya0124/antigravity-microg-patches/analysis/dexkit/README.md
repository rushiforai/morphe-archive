# DexKit でフック候補を探す

Antigravity の更新時に、難読化されたメソッドを APK 内の文字列とシグネチャから探します。
[DexKit 2.3.1](https://github.com/LuckyPray/DexKit/tree/57701b7fb0c1d2c20e71c0e8d93ffadac393f145)
は開発用の Mac または Linux 上でのみ実行し、MPP や APK には含めません。

## 準備と実行

[通常のビルド環境](../../DEVELOPMENT.md) に加え、Git、JDK 17、CMake、Ninja、C++ コンパイラを用意します。
リポジトリのルートで以下を実行してください。

```sh
# ANDROID_HOME を設定済みの環境で kotlinc と Morphe API を準備
scripts/build.sh
scripts/setup-dexkit.sh
scripts/discover-hooks.sh local/input.apk
```

セットアップは `tools/dexkit-src-2.3.1` に固定コミットを取得し、JAR とホスト用ライブラリをビルドします。
macOS ではこの処理中だけ JDK 17 を選びます。Linux ではセットアップ時に `JAVA_HOME` に JDK 17 を指定してください。
FlatBuffers Java 23.5.26 は SHA-256 を照合します。

同じコミットを同じ OS・CPU 向けにビルド済みなら、セットアップを省略できます。
両スクリプトとも `DEXKIT_SOURCE_DIR` で取得先を変更できます。

```sh
DEXKIT_SOURCE_DIR=/path/to/dexkit-src-2.3.1 scripts/discover-hooks.sh local/input.apk
```

## ルールと結果

[hook-discovery.tsv](../../config/hook-discovery.tsv) は ID、戻り値型、引数の数、完全一致文字列のタブ区切り 4 列です。
空行と `#` で始まる行は無視します。型と引数の数には `*` を使えます。
`|` で区切った文字列はすべて同じメソッドに必要です。先頭の空白も照合対象です。

表示された `build/discovery/<hash>.json` の `rules.<ID>` に候補数 `count` と `status` が入ります。
0 件は `missing`、1 件は `unique_candidate`、複数件は `ambiguous` です。
`candidates` の各要素で記述子 `descriptor`、参照フィールド `fields`、呼び出し先 `invokes`、呼び出し元 `callers` を確認できます。

APK、TSV、`DexkitDiscover.kt`、ネイティブライブラリ、`dexkit.jar` の各 SHA-256 と DexKit のコミットからキャッシュキーを作ります。
同じ入力では `Cached discovery:` と保存先を表示し、コンパイルと探索を省略します。

候補が 1 件でも、変更前に DEX 命令と呼び出し関係を確認してください。探索ツールはパッチ定義や対応バージョンを変更しません。
