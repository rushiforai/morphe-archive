# sumire-glide (vendored)

日本語ローマ字グライド入力の推論ランタイムです。Japanese QWERTY Glide のかなレイアウト対応で使用します。

- 取得元：https://github.com/KazumaProject/sumire-glide
- 取得コミット：`5be30133f2342bd6913932dea4ecd010a7bdec09`
- 同梱範囲：`cpp_runtime/include/sumire_glide.hpp` と `cpp_runtime/src/` の推論コア 4 ファイル（無改変）
- ライセンス：Apache License 2.0（[LICENSE](LICENSE)）
- 学習データ・辞書の出典：[THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)

JNI ブリッジは本リポジトリ独自の実装（`extensions/extension/native/sumire-glide/`）で、Sumire 本体のパッケージ名に依存しません。

## モデルファイル

`extensions/extension/native-payload/sumire/` に以下を無改変で同梱しています。

| ファイル | 取得元 | ライセンス | SHA-256 |
| :--- | :--- | :--- | :--- |
| `sumire_glide_v1.sgm` | https://huggingface.co/KazumaNaka/sumire-glide-v1 | Apache-2.0 | `22b521017bcaf502353b567ab65f6853743a0e1b193ede9c76a8b6657cf899dd` |
| `sumire_kana_v1.slm` | https://huggingface.co/datasets/KazumaNaka/sumire-glide-ja-synth （`lm/`） | CC BY-SA 4.0 | `a5d2ee4482aab4189abfc9dc3cf86ba2f5fe5dc9044a6658aecdc01de7c686a5` |

`sumire_kana_v1.slm` は Mozc（BSD-3-Clause）、Wikipedia・NEologd・JMdict（CC BY-SA 4.0）などに由来する語彙から生成されています。詳細は [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) を参照してください。
