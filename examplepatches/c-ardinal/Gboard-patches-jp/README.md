<h1 align="center">Gboard Patches JP</h1>

<p align="center">
  全世界向けの機能改善と日本語入力向けの独自機能を搭載した、Gboard 用 Morphe パッチ
</p>

## 概要

Gboard Patches JP は、[jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) のフォークです。上流の全パッチに加え、日本語入力向けの独自機能を搭載しています。

Patches 設定画面の日本語訳はフォーク元のv4.5.0で正式対応されました。これに伴い本パッチが提供していた設定画面の日本語訳はv4.5.0-jp.1で廃止しました。

## 収録パッチ

本リポジトリ独自のパッチです。各項目の名称は、Morphe 上で表示されるパッチ名です。

<details>
  <summary><code>Japanese QWERTY Glide</code></summary>

  日本語 QWERTY キーボードでグライド入力に対応します。既定値は無効です。

  - **ABC レイアウト:** 英単語のグライド入力に対応します。入力途中の候補表示と、確定時の半角スペース挿入にも対応します。
  - **かなレイアウト（ローマ字グライド）:** ローマ字のなぞり入力をひらがなの読みへ変換し、Mozc へ送信します。変換候補は通常のキー入力と同一です。
    - 読みの推定には、同梱の [sumire-glide](https://github.com/KazumaProject/sumire-glide) のランタイムとモデルを使用します。ライセンスは [NOTICE](NOTICE) を参照してください。
    - 入力途中に読みの候補を表示します。
    - 確定前は、2 位以降の読みと英単語を変換候補の先頭付近に「▷」付きで表示します。タップすると読みを差し替えます。
    - Gboard の「グライド入力を有効にする」設定に連動します。この設定を無効にすると、ローマ字グライドも停止します。
</details>

<details>
  <summary><code>Japanese Conversion</code></summary>

  日本語入力の変換を補助する機能です。パッチの既定値は無効で、適用後も Patches 設定の「その他」→「日本語変換」で個別に有効化するまで動作しません。

  - **ライブ変換:** 入力が一定時間（既定 300 ミリ秒）止まると、読みを第一候補で変換して表示します。Enter で確定し、続けて入力すると読みの入力に戻ります。待ち時間は 100〜1,500 ミリ秒で調整できます。
  - **Zenz による候補の並べ替え:** カーソルより前の文章を文脈として、同梱の [zenz-v3.2-xsmall](https://huggingface.co/Miwa-Keita/zenz-v3.2-xsmall-gguf) モデルで上位 8 件の候補を採点し、Mozc の第一候補より明らかに良い候補を先頭へ移します。処理は端末内で完結し、通信は発生しません。
    - モデル（約 21 MB）と推論ランタイム（[llama.cpp](https://github.com/ggml-org/llama.cpp)）を APK に同梱するため、パッチ適用後の APK サイズが増加します。ライセンスは [NOTICE](NOTICE) を参照してください。
    - arm64-v8a 端末専用です。
</details>

<details>
  <summary><code>Extended Dictionary</code></summary>

  Gboard 標準の単語リスト形式（テキストまたは ZIP）のファイルを、単語リストへ一括インポートします。

  - **専用区画への格納:** インポートした単語は単語リスト内の専用区画「（拡張）」へ格納するため、利用者自身の登録単語には影響しません。削除時はインポート済みの単語のみを削除します。
  - **日本語の単語:** 品詞を付与して Mozc での利用に対応します。Gboard の Mozc ユーザー辞書のインポート上限も 200,000 件から 1,000,000 件へ拡大します。
  - **複数ファイルの一括インポート:** ファイル選択画面で複数ファイルを同時に選択し、1 回の操作でまとめてインポートできます（合計最大 1,000,000 語・32 MB）。
    - 大容量ファイルは 100,000 語単位で逐次処理し、メモリ消費を抑えます。
    - 中止や失敗の場合も、それまでに追加した単語は残ります。
  - **日本語用の単語リスト:** SudachiDict 由来と Wikidata 由来の単語リストを <a href="https://github.com/c-ardinal/gboard-extended-dictionary">c-ardinal/gboard-extended-dictionary</a> で公開しています。
</details>

## 導入方法

本リポジトリを Morphe のソースとして追加します。

- [Morphe で開く](https://morphe.software/add-source?github=c-ardinal/Gboard-patches-jp)
- 手動追加の場合は `https://github.com/c-ardinal/Gboard-patches-jp` を入力

## ビルド方法

ローカル環境での Gradle 実行前に、以下のいずれかの方法で Morphe の GitHub Packages レジストリへの認証情報を設定します。

- `~/.gradle/gradle.properties` へ `gpr.user` と `gpr.key` を記述
- 環境変数 `GITHUB_ACTOR` と `GITHUB_TOKEN` を設定

ローマ字グライドと Zenz の機能を含める場合は、Gradle の実行前に Android NDK を用意し（環境変数 `ANDROID_NDK_HOME` を設定）、以下のスクリプトでネイティブライブラリとモデルを準備します。いずれも bash で実行します（Windows では WSL や Git Bash を利用）。省略してもビルドは成功しますが、ローマ字グライドは簡易デコーダーで動作し、Zenz による候補の並べ替えは利用できません。

```bash
bash tools/sumire-native/build.sh   # sumire-glide（ローマ字グライド）
bash tools/zenz-native/build.sh     # llama.cpp と zenz-v3.2-xsmall モデル（日本語変換）
```

Android 用パッチバンドルのビルド：

```powershell
.\gradlew.bat :patches:buildAndroid
```

パッチ情報の再生成：

```powershell
.\gradlew.bat generatePatchesList
```

生成物：

- `patches/build/libs/*.mpp`
- `patches-list.json`
- `patches-bundle.json`

## ライセンス

[GNU General Public License v3.0](LICENSE) で公開しています。

同梱しているサードパーティ製のモデル・ライブラリ（sumire-glide、Zenz、llama.cpp、QuickJS-ng など）の出典とライセンスは [NOTICE](NOTICE) に、ライセンス本文は [licenses/](licenses/) にあります。これらは `.mpp` に `third-party-notices/THIRD_PARTY_NOTICES.txt` として同梱され、パッチ適用後の APK にも `assets/gboard_patches/THIRD_PARTY_NOTICES.txt` としてコピーされます。
