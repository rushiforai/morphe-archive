# アプリ内で追加ライブラリをダウンロードする

Haiagaru 1.89.0では、必要な機能だけインストール後に追加できます。推奨は191／242です。226は互換対象で、今後の機能追加と修正の対象外です。Morpheでの追加ZIP・AAR・絵文字フォントの指定や、VPN・画像自動検出の個別パッチ選択は不要です。「この機能を利用する（ダウンロード）」の下に容量と進行状況が表示されます。**Haiagaru設定 → 基本設定 → 追加ライブラリ**から、未取得分を一括ダウンロードしたり、個別に取得したりできます。

| 機能 | アプリ内での導入 | ダウンロード容量 |
| --- | --- | --- |
| 画像取得専用VPN（実験用） | インストール後にHaiagaruの「画像・動画を見る」を開き、ダウンロードしてからVPNのスイッチをオンにします。 | 約13 MB |
| 成人向け・グロ画像の自動検出 | インストール後にHaiagaruの「画像・動画を見る」で画像の自動検出をダウンロードし、必要な判定項目をオンにします。 | 約41 MB（実行ライブラリを取得済みの場合は約11 MB） |
| したらばStormバックアップの復元 | HaiagaruでStormのバックアップを開くと、復元用ライブラリが必要な場合にダウンロード画面が表示されます。取得後は選択したバックアップの確認に進みます。 | 約9 MB |
| Material You（191／242） | HaiagaruのMaterial You設定で配色データを取得し、有効化します。自作テーマのZIPはアプリ内で取り込めます。 | 617 B |
| 191の標準Image NG修正 | 追加ライブラリ画面、または画像の検出設定からダウンロードし、ChMateを再起動します。 | 約7.2 MB |
| 絵文字フォント | 追加ライブラリ画面、またはエキスパート設定の「表示・読書位置」からNoto Color Emojiを取得します。 | 約10.7 MB |

Haiagaruを適用してインストールすれば、各機能の追加ライブラリが利用できます。基本設定の個別ダウンロード画面からVPNや画像自動検出の有効・無効も切り替えられます。

## GitHubの配布先・ソース

- **絵文字フォント**: [NotoColorEmoji.ttfをダウンロード](https://raw.githubusercontent.com/areteruhiro/Haiagaru-Morphe/79759fb0ab0fa30a6755be13a53546b06d2cdf8d/patches/src/main/resources/chmate/emoji/NotoColorEmoji.ttf)。[開発元・ソース](https://github.com/googlefonts/noto-emoji)、[OFLライセンス](https://github.com/areteruhiro/Haiagaru-Morphe/blob/79759fb0ab0fa30a6755be13a53546b06d2cdf8d/patches/src/main/resources/chmate/emoji/OFL.txt)。
- **VPNライブラリ**: [image-stack.aarをダウンロード](https://raw.githubusercontent.com/areteruhiro/Haiagaru-Morphe/dev/vpn/image-stack/prebuilt/image-stack.aar)。[ソース・ビルド用ファイル](https://github.com/areteruhiro/Haiagaru-Morphe/tree/dev/vpn/image-stack)、[ソースJAR](https://raw.githubusercontent.com/areteruhiro/Haiagaru-Morphe/dev/vpn/image-stack/prebuilt/image-stack-sources.jar)、[第三者ライセンス](https://github.com/areteruhiro/Haiagaru-Morphe/tree/79759fb0ab0fa30a6755be13a53546b06d2cdf8d/third-party/image-stack)。VPNの全経路検証は未完了です。
- **画像判定の修正**: [haiagaru-image-ng.zipをGitHubから直接ダウンロード](https://raw.githubusercontent.com/areteruhiro/Haiagaru-Morphe/dev/optional-assets/haiagaru-image-ng.zip)。[GitHub Releases](https://github.com/areteruhiro/Haiagaru-Morphe/releases)にも軽量化対応版から同じZIPを添付します。[配布バイナリ](https://github.com/areteruhiro/Haiagaru-Morphe/tree/79759fb0ab0fa30a6755be13a53546b06d2cdf8d/patches/src/main/resources/chmate/tflite-226)、[TensorFlowのソース](https://github.com/tensorflow/tensorflow)。修正用バイナリはChMate 226 dev由来です。任意のTensorFlowビルドで代用することはできません。

## 開発者向け

成人向け・グロ画像の自動検出は端末内でサムネイルを判定します。画像を判定サービスへ送信しません。動画全体の判定は行わず、見逃しや誤検出もあります。[Image Safety Classifier XS](https://huggingface.co/OwenElliott/image-safety-classifier-xs)・[ONNX Runtime](https://github.com/microsoft/onnxruntime/tree/v1.23.2)

配布用の画像検出ファイルは \`python scripts/build-image-moderation-zip.py build/optional-assets/haiagaru-image-moderation.zip --split\` で生成できます。VPNとStorm復元用の資材は \`./gradlew :patches:buildAndroid\` で生成します。アプリは配布先を固定し、取得したライブラリに含まれる端末向けファイルを検証してから保存します。
