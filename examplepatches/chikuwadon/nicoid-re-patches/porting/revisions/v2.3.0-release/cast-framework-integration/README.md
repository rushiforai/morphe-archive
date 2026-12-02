# Cast Application Framework 23.0.0の統合資材

このディレクトリは公式CAFと推移依存のビルド、dev.31適用APKへのリソース追加、およびManifestのステージングを再現する。アプリ内Castサービスと機器選択画面の呼び出し先を置き換えるときは、端末で受信側と合わせて動作を確認する必要がある。

## CAFのリンクとRAWリソース入力

1. Gradle 9.9.3／JDK 21とAndroid SDK Platform 37.2を用意する。このcompileSdkは検証プロジェクト用で、適用APKのminSdkは14である
2. このディレクトリで `gradle exportCastRuntime assembleRelease` を実行する。候補SDKとAndroidXのAAR/JARは `build/cast-runtime` へ、リソースリンク結果は `build/intermediates/linked_resources_binary_format` へ出力される
3. `python check_sdk_resources.py AAPT2 PATCHER_JAR DEV31_APK LINKED_AP_ nicoid-resource-ids.txt CAST_FRAMEWORK_AAR NEW_WORKDIR` を実行する。AAPT2で既存2,832件と追加385件のID・値・構成を照合する
4. `python pack_resource_payload.py DEV31_RESOURCE_INPUT_ZIP NEW_WORKDIR/cast-resources-only.apk NEW_WORKDIR/added-resource-files.txt NEW_RESOURCE_INPUT_ZIP` を実行する。配布ソースの `resource-input.zip` はこの手順の出力である

既存リソースに同名で収録された定義の値はdev.31のものを使う。追加定義とバイナリファイルはリンク元のCAFと推移依存から取得する。ライブラリ全体の置換後に、既存とCAF双方のリソース参照をAndroid上で検証する。

## Manifestと公開APIの接続

`stage_cast_manifest.py BASELINE_BINARY_MANIFEST DONOR_BINARY_MANIFEST OUTPUT` は必要なノードを公式ビルドのManifestからコピーする。既存項目を保持し、追加コンポーネントは非エクスポートとする。前後を `aapt2 dump xmltree --file AndroidManifest.xml APK` で出力し、`verify_manifest_stage.py BASELINE_DUMP CANDIDATE_DUMP` を実行する。生成した候補は `locks/staged-AndroidManifest.bin` に収録している。

`NicoidCastRoutes` はMediaRouterで機器の追加・更新・削除を監視し、同名機器をルートIDで識別する。 `NicoidCastSession` はSessionManagerを使って開始・再開・終了を扱い、既存の受信機IDと独自メッセージ名前空間で送受信する。dev.32で配布する変更はリソース統合である。

Manifest・R・アプリ側境界の型を一緒に調整できるように、既存APKと公式SDKのDEXを逆アセンブルし、`audit_cast_dependency_closure.py APP_SMALI SDK_SMALI BUILD_RUNTIME OUTPUT_JSON` で型と依存を比較する。静的検査はAndroidのクラスローダー、受信機、実機での動作検証を補完する。

`gradle -PnicoidResolvedActivity exportCastRuntime assembleRelease` は公式依存が参照するActivity Result APIを補う再リンク用プロファイルである。割り当て済みのIDを `locks/reconciled-stable-ids.txt` から読み、追加された3資材のIDは `locks/reconciled-additional-resources.txt` に記録した。このプロファイルの完全なSDK DEXは単体プロジェクト内で検証済みである。既存アプリと衝突する374クラスについては、所有元の整理と動的参照を含む結合試験が残る。
