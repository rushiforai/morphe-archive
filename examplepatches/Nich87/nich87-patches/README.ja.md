<div align="center">

# Nich87 Patches

<details>
  <summary><b>他の言語で読む / Read this in other languages</b></summary>
  <br>
  <a href="README.md">English</a>&nbsp;&nbsp;•&nbsp;&nbsp;<a href="README.ja.md">日本語</a>
</details>

<br>

<p align="center">
  <a href="https://github.com/Nich87/nich87-patches/releases/latest"><img src="https://img.shields.io/github/v/release/Nich87/nich87-patches?style=flat-square&color=blue" alt="GitHub Release"></a>
  <a href="https://github.com/Nich87/nich87-patches/releases"><img src="https://img.shields.io/github/v/release/Nich87/nich87-patches?include_prereleases&sort=semver&style=flat-square&label=pre-release&color=orange" alt="GitHub Pre-release"></a>
  <a href="https://github.com/Nich87/nich87-patches/actions"><img src="https://img.shields.io/github/actions/workflow/status/Nich87/nich87-patches/release.yml?branch=main&style=flat-square&label=CI" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/Nich87/nich87-patches?style=flat-square" alt="License"></a>
  <a href="https://morphe.software"><img src="https://img.shields.io/badge/Morphe-compatible-00D26A?style=flat-square" alt="Morphe Compatibility"></a>
  <a href="https://play.google.com/store/apps/details?id=com.apple.android.music"><img src="https://img.shields.io/badge/Apple%20Music-v7.0.0--7.1.0-FA243C?logo=apple-music&logoColor=white&style=flat-square" alt="Apple Music 7.0.0-7.1.0"></a>
  <a href="https://play.google.com/store/apps/details?id=com.twitter.android"><img src="https://img.shields.io/badge/X-v12.19.1-000000?logo=x&logoColor=white&style=flat-square" alt="X (Twitter) 12.19.1-release.0"></a>
</p>

<p align="center">
  <strong><a href="https://morphe.software">Morphe</a> 向けの Nich87 によるカスタムパッチ集</strong><br>
  本プロジェクトは <a href="https://github.com/MorpheApp/morphe-patches-template">Morphe patches template</a> をベースにした独立したプロジェクトです。<br>
  Android 版 Apple Music の再生音質、歌詞、「再生中」画面、ライブラリをカスタマイズできます。Discord Rich Presence で再生中の曲を共有したり、Discord でメッセージを翻訳したりできます。Twitter / X のスペースでは、ライブ配信や録音の再生中に特定のスピーカーを自分の端末でだけミュートできます。
</p>

</div>

## パッチの利用方法

下のボタンから Morphe Manager にソースを追加するか、`https://github.com/Nich87/nich87-patches` を手動で入力してください。

<a href="https://morphe.software/add-source?github=Nich87/nich87-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

`dev` ブランチの開発ビルドを使うには、Morphe Manager でプレリリースを有効にしてください。

## プレビュー

Apple Music 向けパッチの主な機能を紹介します。端末上でのボーカル分離のデモは、音声をオンにしてお聴きください。

https://github.com/user-attachments/assets/85db8424-fd96-4523-a3c8-d5f4a4a7e504

## 提供パッチ一覧

> **[v1.15.0-dev.7](https://github.com/Nich87/nich87-patches/releases/tag/v1.15.0-dev.7)**&nbsp;&nbsp;•&nbsp;&nbsp;`dev`&nbsp;&nbsp;•&nbsp;&nbsp;計 46 パッチ

<details>
<summary>📦 Apple Music&nbsp;&nbsp;•&nbsp;&nbsp;44 パッチ</summary>
<br>

**パッケージ名** `com.apple.android.music`

**🎯 対応バージョン**

| 7.1.0-beta | 7.1.0 | 7.0.3 | 7.0.2 | 7.0.1 | 7.0.0 |
| :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;パッチ | 📜&nbsp;説明 | ⚙️&nbsp;オプション |
|----------|----------------|-----------|
| **Add a song to multiple playlists**<br>曲を複数のプレイリストに追加 | Apple Music の「プレイリストに追加」画面で複数のプレイリストを選ぶと、選択したすべてのプレイリストに曲を順次追加します。 |  |
| **Android Auto album and artist browsing**<br>Android Auto でアルバムやアーティストを閲覧 | Android Auto でライブラリのアルバムやアーティストを開き、選んだ曲から順に再生できます。 |  |
| **Android Auto full library lists**<br>Android Auto でライブラリの全項目を表示 | Android Auto のライブラリに「曲」を追加し、曲、アルバム、アーティスト、プレイリストの各一覧を省略せずに表示します。 |  |
| **Android Auto full playback queue**<br>Android Auto で再生キュー全体を表示 | Android Auto で次に再生する曲をすべて 1 つのキューに表示し、スクロールして確認できます。 |  |
| **Apple Music clone support**<br>Apple Music のクローン対応 | Morphe の「Clone app」と併用すると、別の署名を付けたコピーを元の Apple Music と同じ端末にインストールできます。 |  |
| **Audio quality signal path**<br>オーディオ信号経路の表示 | 「再生中」の音質バッジをタップすると、現在の出力先、音源の形式、リサンプリングの有無、再生端末、接続機器、Bluetooth コーデックをリアルタイムで確認できます。 |  |
| **Binaural playback**<br>バイノーラル再生 | 「再生中」に音質切り替えを追加します。Android 13 以降ではヘッドフォン使用時に自動でバイノーラル音源をストリーミングでき、設定でスピーカーも対象にできます。 |  |
| **Blur unfocused lyrics**<br>歌っている箇所以外の歌詞をぼかす | 再生に同期する歌詞で、現在の箇所以外をぼかします。歌詞設定でオフにできます。Android 12 以降が必要です。 |  |
| **Classic Replay highlight reel**<br>Replay のハイライトを従来の形式で表示 | Apple Music Replay 2026 以降のハイライトを、Replay 画面で 2025・2024・2023 年版または標準の 2026 年版に切り替えられます。対象年に合わせたロゴや各言語の表示、画像・動画の共有に対応し、選んだ形式を過去の年（2022〜2025 年）にも適用できます。 |  |
| **Classic playlist collage artwork**<br>プレイリストの従来のコラージュアートワーク | 新規プレイリストの既定のカバーを、タイトル入りのグラデーションから曲のアートワークを 4 枚並べたものに変更します。写真のアップロードやカバースタイルの手動選択も引き続き使えます。 |  |
| **Custom font**<br>カスタムフォント | 読み込んだ .ttf、.otf、.ttc ファイルやシステムフォントを Apple Music の通常の画面、Compose 画面、歌詞に適用できます。欧文には SF Pro を残したり、適用範囲ごとに設定したりできます。 |  |
| **Custom launcher icon**<br>ランチャーアイコンの変更 | ピンクから赤へのグラデーションに白い音符を配した従来のアイコンを再現するか、任意の PNG 画像を使えます。 | • Custom icon<br>• Themed icon |
| **Discord Rich Presence**<br>Discord で再生状況を共有 | 端末内の IPC または OAuth を使い、再生状況を Discord で共有します。曲やプロジェクトへのリンクボタンも表示できます。 | • Discord Application ID |
| **Fix Wear OS media controls**<br>Wear OS の再生操作を修正 | 通知へのアクセスを許可したスマートウォッチの連携アプリから、再生操作や次に再生する曲の選択ができるようになります。 |  |
| **Fix album artist navigation**<br>アルバムからアーティストへの移動を修正 | Apple Music が返すアーティストの関連情報が不完全な場合に ID を補い、アルバム上部のアーティスト名をタップするとプロフィールが開くようにします。 |  |
| **Fix playlist header metadata**<br>プレイリスト上部の情報表示を修正 | プレイリストの再読み込み時にカタログの応答に音質バッジや更新日が含まれなくても、以前の表示を維持します。 |  |
| **Fix search history download icon flicker**<br>検索履歴のダウンロードアイコンのちらつきを修正 | 「最近検索した項目」で、曲のダウンロード済みアイコンがちらつくのを防ぎます。 |  |
| **Hide bottom bar tabs**<br>下部バーのタブを非表示にする | スマートフォンの下部バーやタブレットのナビゲーションに表示するタブを Apple Music の設定で選べます。 |  |
| **Immersive player**<br>没入型プレイヤー | 「再生中」のアートワークを画面いっぱいに広げ、システムバーを隠します。しばらく操作しないと再生コントロールも徐々に消えます。 |  |
| **Keep playback controls visible in lyrics**<br>歌詞画面で再生コントロールを常に表示 | 再生中や歌詞のスクロール中も再生コントロールを表示し続けるスイッチを歌詞設定に追加します。初期設定はオフです。 |  |
| **Keep playing after closing**<br>アプリを閉じても再生を継続 | 最近使ったアプリの一覧から Apple Music をスワイプして閉じても、音楽の再生を続けます。 |  |
| **LRCLIB lyrics**<br>LRCLIB の歌詞 | LRCLIB（lrclib.net）から同期歌詞と非同期歌詞を取得します。自動照合、手動検索、曲ごとの指定、表示タイミングの調整、LRC 書き出し、歌詞の提供元表示に対応します。単独でも「Local LRC lyrics」と併用しても使えます。 |  |
| **Library import, export and downloads**<br>ライブラリの読み込み・書き出し・ダウンロード | ライブラリとプレイリストを JSON 形式でバックアップし、既存の内容を残したまま追加で読み込めます。Apple Music のダウンロード機能でライブラリ全体を一括保存する操作も追加します。 |  |
| **Liquid Glass bottom bar**<br>Liquid Glass の下部バー | ミニプレイヤー、下部タブ、タブレットのサイドバー、上部ナビゲーション、フローティングボタン、プレイリストの操作ボタン、検索バーに背景がリアルタイムで屈折するガラス効果を加えます。選択位置に合わせて動くレンズや、ミニプレイヤーと「再生中」の切り替えにもガラス効果を使います。屈折効果と、設定でのぼかし・不透明度の調整には Android 13 以降が必要です。 |  |
| **Local LRC lyrics**<br>ローカルの LRC 歌詞 | 端末の LRC・Apple TTML ファイルを曲ごとに読み込むか、指定フォルダから自動で照合します。プレーンテキスト、LRC、Apple TTML の貼り付けも可能です。オフラインで曲ごとの指定、表示タイミングの調整、LRC 書き出し、歌詞の提供元表示ができます。単独でも「LRCLIB lyrics」と併用しても使えます。 |  |
| **Local smart playlists**<br>端末内のスマートプレイリスト | プレイリストや曲に関する条件をグループ化して、端末内にスマートプレイリストを作成します。曲数などの上限、並べ替え、自動更新も設定できます。 |  |
| **Lyrics editor**<br>歌詞エディタ | 歌詞の任意の行を長押しすると、曲全体を編集できる Apple Music 風のエディタが開きます。一括編集、タイミング調整、標準の 3 点表示を使った間奏の挿入、LRC 書き出し、編集内容の復元に対応します。 |  |
| **Lyrics frame rate limit**<br>歌詞のフレームレート上限 | 音節単位の同期歌詞は 60 または 90 fps、行単位の同期歌詞は 60 fps に制限できます。歌詞設定では初期状態でオフです。 |  |
| **Material You accent**<br>Material You のアクセントカラー | Apple Music のアクセントカラーに、任意の HEX カラーまたは Android 12 以降のシステムカラーパレットを使えます。 | • Custom accent color |
| **Mini-player previous button**<br>ミニプレイヤーに「前の曲」ボタンを追加 | スマートフォンのミニプレイヤーで、再生・一時停止ボタンの左に Apple Music 標準の「前の曲」ボタンを追加します。 |  |
| **Minimize bottom bar on scroll**<br>スクロール時に下部バーを縮小 | スマートフォンで下にスクロールすると、ミニプレイヤーと下部タブが 1 行にまとまります。左のボタンは、現在のタブに合わせて切り替えるか、指定したタブを開くように設定できます。 |  |
| **Music recommendations**<br>おすすめの曲 | 再生履歴、好きなジャンル、関連アーティストをもとに Apple Music の曲を紹介する「おすすめ」をライブラリに追加します。 |  |
| **Now Playing swipe gestures**<br>「再生中」画面でのスワイプ操作 | 「再生中」で左右にスワイプして曲を切り替えたり、上にスワイプして歌詞や再生キューを開いたりできます。 |  |
| **On-device pronunciation guides**<br>端末上で発音ガイドを生成 | Kuromoji のオフライン日本語辞書と Android ICU を使い、Apple Music の歌詞、自作の歌詞、外部の歌詞に発音ガイドを付けます。単語単位で同期するカラオケ歌詞と非同期歌詞にも対応します。 |  |
| **On-device vocal separation**<br>端末上でボーカルを分離 | 歌詞画面にボーカルと伴奏のバランスを調整するスライダーを追加します。モデルを一度ダウンロードすると、ステレオと Dolby Atmos の PCM 音声で使えます。 |  |
| **Playback history**<br>再生履歴 | Apple Music で最近聴いた曲を一覧から選んで再生できる「再生履歴」をライブラリに追加します。 |  |
| **Playback quality switch**<br>再生音質の切り替え | 「再生中」の「オーディオ品質」で Dolby Atmos、Apple のバイノーラルミックス、利用可能な最高音質のステレオから選べます。必要に応じて別の形式をストリーミングし、ダウンロード済みの曲は引き続きオフラインで再生できます。 |  |
| **Predictive back gesture**<br>予測型「戻る」ジェスチャー | スワイプ、戻るボタン、ツールバーの矢印で前の画面にスライドして戻れます。「再生中」は戻るスワイプで折りたためます。Android 14 以降が必要です。 |  |
| **Repair Japanese library metadata**<br>ライブラリの曲情報を日本語に修復 | ローマ字表記になった曲情報を検出し、選択した曲を日本語のカタログ情報で修復します。既存のライブラリ項目を保持したまま、変更をアカウントに同期します。 |  |
| **Repair unavailable library tracks**<br>再生できない曲を修復 | ライブラリやプレイリストで再生できなくなった曲を検出します。Apple Music の代替曲情報、ISRC、カタログ検索で別のアルバムに収録された再生可能な候補を比較し、プレイリストの曲順を保って選択した曲を差し替えます。 |  |
| **Samsung Modes and Routines support**<br>Samsung の「モードとルーチン」に対応 | 「モードとルーチン」の「音楽を再生」アクションに Apple Music を追加し、ルーチンから現在の再生キューを再開できるようにします。 |  |
| **Song tempo and key**<br>曲のテンポとキー | 「再生中」の音質バッジの下に、現在の曲のテンポ（BPM）とキーを表示します。 |  |
| **Tablet split-view Now Playing**<br>タブレットの「再生中」を 2 列で表示 | ウィンドウの形に応じてナビゲーションと「再生中」の配置を切り替えます。横長の場合はタブレット用のナビゲーションを使い、「再生中」と歌詞や「次に再生」を 2 列で表示します。正方形や縦長の場合はスマートフォン用の配置を使います。 |  |
| **USB DAC bit-perfect output**<br>USB DAC へのビットパーフェクト出力 | Android 14 以降の USB 排他モードや音源本来のサンプルレートを使うミキサーモード、または DAC のハードウェア音量調整に対応した実験的なユーザー空間ドライバー「USB Direct」を使い、Android のリサンプリングやミキシングを経ずに USB DAC へ出力します。「再生中」の「オーディオ品質」で設定できます。 |  |

</details>

<details>
<summary>📦 Discord&nbsp;&nbsp;•&nbsp;&nbsp;1 パッチ</summary>
<br>

**パッケージ名** `com.discord`

**🎯 対応バージョン**

| 356.11 - Stable |
| :---: |

| 💊&nbsp;パッチ | 📜&nbsp;説明 | ⚙️&nbsp;オプション |
|----------|----------------|-----------|
| **Message translation**<br>メッセージ翻訳 | Discord のメッセージの横に翻訳ボタンを追加し、DeepL、Google Cloud Translation、LibreTranslate のいずれかで本文を翻訳できます。 |  |

</details>

<details>
<summary>📦 Twitter / X&nbsp;&nbsp;•&nbsp;&nbsp;1 パッチ</summary>
<br>

**パッケージ名** `com.twitter.android`

**🎯 対応バージョン**

| 12.19.1-release.0 |
| :---: |

| 💊&nbsp;パッチ | 📜&nbsp;説明 | ⚙️&nbsp;オプション |
|----------|----------------|-----------|
| **Spaces local mute**<br>スペースのローカルミュート | Twitter / X のスペースのライブ配信や録音で、プロフィールのポップアップやヘッダーのミュートメニューから、特定のスピーカーを自分の端末でだけミュートできます。他のリスナーには影響しません。単独でも Piko と併用しても使えます。 |  |

</details>

## 開発とビルド

JDK 21、Android SDK Platform 36、Build Tools 36.0.0、Android NDK が必要です。
GitHub CLI に `read:packages` スコープを付与し、`dev` ブランチでビルドします。

```sh
gh auth refresh --hostname github.com --scopes read:packages
./scripts/gradle.sh buildAndroid
```

Android 向けパッチバンドルは `patches/build/libs/patches-*.mpp` に出力されます。
ローカルビルド用のスクリプトは GitHub CLI から認証情報を取得し、専用の一時 Gradle キャッシュを使います。トークンはリポジトリに保存されません。

環境構築、検証手順、リリース規約については [DEVELOPMENT.md](DEVELOPMENT.md) を参照してください。コーディングエージェントは [AGENTS.md](AGENTS.md) とこのリポジトリの開発用スキルも確認してください。

## コントリビューター

[![Nich87 Patches のコントリビューター](https://contrib.rocks/image?repo=Nich87/nich87-patches)](https://github.com/Nich87/nich87-patches/graphs/contributors)

Issue やプルリクエストを作成する前に、[CONTRIBUTING.md](CONTRIBUTING.md) をお読みください。

- **Issue・プルリクエストには詳しい説明が必須です。** 対象アプリとバージョン、再現手順や利用例、コードを変更した場合は検証結果も記載してください。説明が不十分な場合は、レビューせずにクローズすることがあります。
- 有料サブスクリプション、課金、ペイウォール、サービスやプラットフォームの制限の回避や、第三者のサービス・API への無許可または非公式なアクセスを目的とする提案や実装は、直ちにクローズします。悪質な行為、嫌がらせ、違反の繰り返しがあった場合は、スレッドをロックし、投稿者をブロックします。

## 免責事項

Nich87 Patches は、**教育・学習のみを目的**として作成された完全に独立したプロジェクトです。
**Apple Inc.**、Discord Inc.、X Corp.、その他の第三者のアプリやサービスの権利者とは一切関係がなく、提携や公認、推奨を受けていません。
すべての商標、ロゴ、ブランド名は、それぞれの権利者に帰属します。

本ソフトウェアは現状のまま提供され、いかなる保証もありません。
本プロジェクトの利用に起因する損害、損失、アカウントの利用制限、その他の問題について、作者およびコントリビューターは一切の責任を負いません。
**ご自身の責任でご利用ください。**

## ライセンス

本プロジェクトには [GPLv3](LICENSE) が適用されます。名称の使用には [NOTICE](NOTICE) に記載の制限があります。

同梱のコンポーネントや任意でダウンロードできるデータについては、[サードパーティライセンスとクレジット](THIRD_PARTY_LICENSES.md) を参照してください。
Apple Music の **設定 → Nich87 Patches → サードパーティライセンス** で、適用したパッチに関するライセンス表記を確認できます。
