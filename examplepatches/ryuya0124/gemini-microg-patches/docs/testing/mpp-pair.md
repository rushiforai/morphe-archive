# Gemini と Google の MPP 比較

v0.3.23 から両方のアプリに app.geminipatch.MPP_VERSION を記録する。値はビルド時の patches-bundle.json の version。元 APK の versionCode や Morphe Manager の版は比較しない。

Gemini の BardEntryPointActivity.onCreate から同じプロファイルの Google クローンを確認する。Gemini 側だけ新しい場合と Google 側が未記録の場合を分けて表示。Google が同版以上なら通知しない。同じ組み合わせへの案内は24時間に1回まで。通信なしで通常の起動を続ける。Google が見えない場合は既存の未導入画面に任せる。アシスタントの直接呼び出しなど、ランチャーを通らない経路は対象外。

## 更新作業

- Gemini の版を追加するときは GEMINI_TARGET_REDIRECT の対象クラスと onCreate のシグネチャを確認する。scripts/check-hook-profiles.sh で記録の不足を検査する。
- ビルドで scripts/java/VerifyPatchPair.java が数値比較、同版、新旧逆転、プレリリースを検査する。
- scripts/kotlin/VerifyPatchPair.kt を Morphe Desktop と build/gemini-patches.jar でコンパイルし、VerifyPatchPairKt に MPP 版番号とパッチ済み APK 群を渡す。両 APK のメタデータ、Gemini の呼び出しと実装を検査する。--anchor-only は保存済み旧 APK で対象メソッドだけを調べる場合に使う。

## 2026-12-12

- v0.3.23 の標準設定で Google 全10版、Gemini 345 と 361（2 バリアント）を処理。両アプリの MPP 番号と Gemini の呼び出しを検査した。332 と 353 は元 APK が手元になく、以前のパッチ済み APK で起動先と対象メソッドだけを照合した。
- Android 12 と 17 で Google 17.82.19.ve.arm64 と Gemini 1.0.1029085851 を使用。Gemini だけ更新すると番号不明、両方 v0.3.23 で通知なし。テスト専用に Gemini の記録だけを仮の 0.3.24 にすると再パッチ案内が出た。再起動で連続表示されないことも確認し、テスト後は正式な番号に戻した。
