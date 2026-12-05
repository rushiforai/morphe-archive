# ビルド依存

`scripts/setup-tools.sh` が `config/tools.lock.json` に固定された公式配布物を取得し、SHA-256を検証します。

- Morphe Desktop 2.6.3（Morphe Patcher 2.8.2を同梱）
- Morphe Desktop 2.3.0（MPPのコンパイル専用。Manager 2.7.1と同じPatcher 2.5.0のAPI）
- Morphe patches 2.5.0（公式パッチと同時に読み込んだ場合の比較用。通常のパッチ生成には不要）
- Kotlin compiler 2.5.0

JDK 21とBash、jq、curl、zip、unzip、shasumは別途用意します。署名にはAndroid SDK Build Tools 36.0.0が必要です。バイナリはGit対象外です。

- R8/D8 9.5.34（MPP用）
- DexKit 2.3.1（ホスト上の候補探索用。setup-dexkit.shで別途取得）

MPPのManifestで宣言するPatcher 2.5.0のAPIでコンパイルし、パッチ適用と検証には新しいDesktopを使います。

MPP生成にはSDK platform android-36も必要。公式Gradleプラグインと同じ構造でJVMクラスにAndroid DEXを追加する。
