# 通常Gradleの統合手順

前回の監査ZIPの `03-source/base/nicoid-re-v2.2.0-repo-source.zip` を `audit/work/normal` に展開する。公開タグに対応する `morphe-patches-gradle-plugin-2.1.2` と `morphe-patcher-2.7.0` を `audit/upstream` に置く。設定プラグインの settings.gradle.kts 先頭に `pluginManagement { repositories { mavenCentral(); gradlePluginPortal(); google() } }` を追加する。JDK 21、Gradle 9.9.3、Android SDK Platform 36／37.2、Build Tools 36.0.0 を使用する。

```bash
cd /path/audit/work/normal
patch -p1 < /path/v230/gradle/integration.patch
cp -R /path/v230/patch-implementation/java patches/src/main/
cp -R /path/v230/patch-implementation/kotlin patches/src/main/
./gradlew --no-daemon :patches:buildAndroid :patches:generatePatchesList \
  :patches:verifyHelperOwnership :patches:check \
  :patches:dependencies --configuration runtimeClasspath \
  -PnicoidUpstreamRoot=/path/audit/upstream \
  -PnicoidAuditWorkspace=/path/new-v230 \
  -PnicoidAuditSources=/path/v230
```

nicoidAuditWorkspaceは `rebuild.sh` で生成した作業ディレクトリ。GradleからプロジェクトのバージョンをSmali生成へ渡す。検証済みの cast-payload、cast-notices と累積Smaliを使用する。固定入力の2ファイルはSHA-256を照合する。dev.34では上記タスク一式が完走した。同じ純正APKを使用し、Patcherの4経路で独立ビルドのAPKと比較する。CI起動前に gradle/integration.patch の外部ソース構成と同じ依存座標を解決できることを確認する。CIでは上記コマンド、SHA-256照合、通常GradleのMPPの4経路適用と独立MPPとのAPK比較を検証タスクとして実行する。ワークフローの起動は別途承認後とする。

GitHubで実行する場合は既存の .github/workflows/codeql-advanced.yml を使用する。今回はCodeQL CLIをローカル実行した。SDKと累積Smaliの検証結果は別のログとして保存する。
