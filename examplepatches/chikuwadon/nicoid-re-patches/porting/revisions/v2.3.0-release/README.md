# nicoid Re v2.3.0 ビルド資材

純正nicoid v6.49を対象とする。累積Smali、パッチ実装、Cast FrameworkのJavaアダプター、DEXとリソースの再生成スクリプト、監査用の固定入力を収録する。SDK 23.0.0は機器選択画面と既存Castサービスから呼び出す。既存受信機ID、メッセージ名前空間、パッケージ名、ManifestのminSdk 14を維持する。

## 独立ビルドと適用検証

JDK 21、Python 3、bash、unzip、前回の固定ビルド資材ZIPを用意する。キャッシュにないKotlin依存はMavenから取得する。ユーザーが管理する純正nicoid v6.49のAPKを使う。

~~~sh
bash rebuild.sh /path/nicoid-Re-v2.3.0-Work-build-inputs.zip /path/new-rc1
bash cast-app-integration/apply_all.sh /path/new-rc1 /path/nicoid_v6.49.apk \
  /path/new-rc1/deliverables/nicoid-re-v2.3.0.mpp tests/harness /path/new-verification
~~~

MPPの期待SHA-256は MPP-SHA256 に記録している。ビルドは固定したSDK入力と累積ソースを使い、旧MPPファイルを参照しない。通常Gradleの統合方法は gradle/README.md に記載した。

## SDK固定入力の再生成

1. 前回のdev.32ソースと固定ビルド資材を使ってベースMPPをローカルで生成し、純正nicoid v6.49にPatcher 2.7.0で適用する。生成したdev.32 APKをSDK更新の入力にする
2. JDK 21、Gradle 9.9.3、Android SDK Platform 37.2とBuild Tools 36.0.0を用意する
3. cast-framework-integration で gradle -PnicoidResolvedActivity exportCastRuntime assembleRelease を実行する。SDK依存関係と生成したSDK APKを使う
4. cast-app-integration/prepare_cast_payload.sh にベース作業ディレクトリ、dev.32 APK、SDKプロジェクト、AAPT2、SDK APK、リンク済み .ap_、出力先を渡す
5. 出力の payload/nicoid の2ファイルを cast-payload/SHA256SUMS と照合する

独立ビルドと通常Gradleは同じ検証済みSDK入力を消費する。SDK更新で依存・クラス・リソースが変わる場合は、class-plan.json とAAPT2照合結果を確認してから固定入力を更新する。Morpheの同名クラス置換は既存ラッパーを保持し、Patcher 2.6.0 STRIP_SAFEで置換前の定義を取り除けるようにしている。

## 検証資料

dev33-evidence にビルド、Patcher 4経路の適用、静的検査、回帰テスト、SBOM、OSV検索、署名の記録を収録する。端末と受信機が必要な確認項目は報告書に記載した。

dev.34は日付選択レイアウトの修正とCastライセンス・NOTICE原文の同梱を加えた。日付選択の再生成・検証は calendar/README.md を参照する。cast-app-integration/collect_cast_notices.py は固定SDK依存から原文と索引を再生成する。dev34-evidence に今回の追加監査結果を収録する。
