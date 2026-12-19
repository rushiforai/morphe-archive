[English](README.md) | [한국어](README.ko.md) | [日本語](README.ja.md) | [简体中文](README.zh-Hans.md) | [繁體中文](README.zh-Hant.md) | [Español](README.es.md) | [Русский](README.ru.md)

<p>
<picture>
  <source srcset="assets/hero@2x.webp" type="image/webp">
  <img src="assets/hero.png" width="100%" alt="Stremio Morphe パッチ。TV プレーヤーでエピソードが再生され、Skip Intro ボタンがスライドインして再生位置がイントロを飛び越える。">
</picture>
</p>

Stremio と Vimu で、イントロ、リキャップ、クレジットをスキップ。どのデータベースもタイミングを登録していないエピソードでも機能します。このパッチは、デバイス上でのスキップ検出、ストリームの自動選択、作品ごとの音声・字幕の記憶、SDH 字幕フィルター(SDH: 聴覚障害者向け字幕)、外部プレーヤーへの受け渡しを追加します。Android TV 向けに作られており、1.7 以降はスマートフォンにも対応しています。Morphe のアプリパッチャーで自分の APK に適用できます。

> **このフォークについて。** これは [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches) のフォークで、Stremio スマートフォン 2.7.1 への対応と 3 つのプレーヤー機能を追加しています:
> * [デバイスから字幕を読み込む](#load-subtitles-from-device): プレーヤーの字幕パネルで、スマートフォンのストレージから `.srt`、`.smi`、`.ass`、`.ssa`、`.vtt` ファイルを選べます。
> * [字幕フォントフォルダー](#subtitle-font-folder): ASS/SSA 字幕が、スマートフォン上のフォルダーのフォントを使えるようにします。
> * [ASS 字幕での ExoPlayer 音声](#exoplayer-audio-with-ass-subtitles): 実験的な "SSA / ASS Subtitles" オプションをオンにしても、DTS や TrueHD の音声が無音にならなくなります。
>
> その他の機能はすべて上流のまま変更されていません。

<a id="at-a-glance"></a>
## 概要

| 機能 | 得られるもの | 有効にする場所 |
|---|---|---|
| [Fingerprint Lookahead](#fingerprint-lookahead) | オンラインのどのソースもカバーしていないエピソードのスキップ時刻を、前のエピソードを見ている間にシーズンの音声から算出。 | Mod settings の `Fingerprint Lookahead`(既定はオフ) |
| [チャプターを考慮したスキップソース](#chapter-aware-skip-sources) | イントロ、リキャップ、クレジットを、まずファイルのチャプターから、次にこのプロジェクトのタイミングと 4 つのオンラインソースからスキップ。 | `Intro Skip` パッチ |
| [借用チャプター](#borrowed-chapters-with-audio-proof-alignment) | チャプターを持たないリリースに、音声がファイルの一致を証明した別リリースからイントロとクレジットのマークをコピー。 | Mod settings の `Borrow chapters from other releases`(既定はオフ) |
| [アニメのテーマソング照合](#anime-theme-song-matching) | アニメのイントロとクレジットを、作品の公式テーマソングから単一のエピソードで検出。 | `Fingerprint Lookahead` と一緒に動作 |
| [早すぎるアウトロのガード](#early-outro-guard) | 早すぎるアウトロが「Skip intro」として提示されることはない。 | 常に有効 |
| [最高のストリームを自動選択](#auto-pick-best-stream) | 再生を押すだけで最適なストリームが始まり、選択リストは出ない。 | `Auto-pick best stream` パッチ(既定で有効) |
| [作品ごとのトラック記憶](#per-show-track-memory) | 音声と字幕の言語を一度選ぶだけ。その作品の以降のエピソードはすべてその設定で始まる。 | `Remember tracks per show` パッチ |
| [外部プレーヤーへの受け渡し](#external-player-hand-off) | 外部プレーヤーにエピソード、再生位置、字幕が渡る。進捗が戻り、次のエピソードもそこから始まる。 | `External player progress` と `Binge with external players` パッチ |
| [デバイスから字幕を読み込む](#load-subtitles-from-device) | プレーヤーの字幕パネルで、スマートフォンのストレージから一般的なエンコーディングの字幕ファイルを読み込む。 | `Load subtitles from device` パッチ(既定で有効) |
| [字幕フォントフォルダー](#subtitle-font-folder) | ASS/SSA 字幕を、指定したフォルダーのフォントを使って描画。 | `Subtitle font folder` パッチ(既定で有効) |
| [ASS 字幕での ExoPlayer 音声](#exoplayer-audio-with-ass-subtitles) | "SSA / ASS Subtitles" をオンにした状態で、ExoPlayer でも DTS と TrueHD が再生される。 | `Fix ExoPlayer audio with ASS subtitles` パッチ(既定で有効) |
| [ネタバレ防止](#spoiler-shield) | 次に何が起きるかを見ずにシリーズを閲覧できる。 | `Hide spoilers` パッチ |

<a id="install"></a>
## インストール

1. Morphe Manager でこのパッチソースを追加します: https://morphe.software/add-source?github=KW1J/stremio-morphe-patches
2. Stremio または Vimu を選び、"Intro Skip" などのパッチを選択します。
3. APK にパッチを適用してインストールします。

**元の Stremio アプリを残す。** パッチ済み APK は既定で既存の Stremio インストールを置き換えます。`Side-by-side install` パッチ(既定はオフ)を有効にすると、そのビルドを "Stremio Morphe"(`com.stremio.one.morphe`)として元のアプリと並べてインストールできます。

**クリーンな Vimu 12.00 APK にパッチを適用する。** サードパーティ製の改造済み APK は使わないでください。これらには、このパッチが除去しない追加の改ざんチェックが含まれています。また、未改造の Vimu は署名証明書が変わると終了します。再署名したビルドが動作するよう、`Re-sign check (Vimu)` パッチは有効のままにしてください。

**Mod settings を開く。** すべてのパッチオプションは Mod settings 画面にあります:
* **Android TV:** Stremio 設定の最上段から Mod settings を選ぶか、リモコンの `MENU` キーを押します。
* **スマートフォン:** ホーム画面で Stremio アイコンを長押しします。

<a id="supported-versions"></a>
## 対応バージョン

このフォークは Stremio スマートフォン 2.7.1 を推奨します。2.7.1 では既定の選択で 15 個の Stremio パッチが適用され、`Side-by-side install` と `Hide spoilers` は既定でオフです。2.7.1 より前のバージョンは上流から引き継いだもので、実験的なターゲットとしてパッチを適用できますが、このフォークの新しいパッチは 2.7.1 でのみビルド・テストされています。

| アプリ | バージョン | 備考 |
|---|---|---|
| Stremio TV (`com.stremio.one`, Android TV) | 1.6.12 | 最も支援が充実したビルド。すべての機能、正確なシーク、プログレスバーのスキップマークに対応。 |
| Stremio TV | 1.10.4 | `arm64` と `armeabi-v7a` ビルド。 |
| Stremio TV | 1.12.0 | `arm64` と `armeabi-v7a`(バンドル)。 |
| Stremio phone (`com.stremio.one`, タッチ UI) | 2.4.0, 2.5.0 | タッチ式のスキップボタン。Mod settings はランチャーのショートカットから開きます。 |
| Stremio phone | **2.7.1** | このフォークの推奨ターゲット(`arm64-v8a`、バージョンコード 23845729)。`Load subtitles from device`、`Subtitle font folder`、ExoPlayer の ASS 音声修正を追加。 |
| Vimu Media Player (`net.gtvbox.videoplayer`) | 12.00 | Vimu 専用パッチが 7 個。 |

1.6.12 を除くすべての Stremio バージョンでは、スキップはキーフレームにスナップし(1〜2 秒早く着地)、プログレスバーにスキップマークは表示されません。バージョンごとの詳細は[機能ガイド](docs/FEATURES.md)を参照してください。

<a id="features"></a>
## 機能

<a id="fingerprint-lookahead"></a>
### Fingerprint Lookahead

<p>
<picture>
  <source srcset="assets/fingerprint-lookahead@2x.webp" type="image/webp">
  <img src="assets/fingerprint-lookahead.png" width="100%" alt="エピソード 4 の再生中に、エピソード 5 の音声がフィンガープリント化される。エピソード 2 と 3 の音声波形がそれに合わせてずれ込み、3 つが共通する区間がイントロとしてマークされる。">
</picture>
</p>

どのデータベースもタイミングを登録していないエピソードにスキップボタンを表示します。新作、マイナーな作品、オンラインソースが一度もインデックスしていないファイルなどが対象です。視聴中に次のエピソードをバックグラウンドで解析するため、再生開始時にはイントロとクレジットの準備ができています。

Fingerprint Lookahead は、私たちが確認した限り、Android TV 版 Stremio で動作する唯一のデバイス上のスキップ検出機能です。<img src="assets/logos/nuvio.png" height="18" alt="Nuvio"> Nuvio は動画ファイルに格納されたチャプターと 3 つのオンラインデータベースを読むだけで、自ら検出は行いません。Jellyfin Intro Skipper はプレーヤー内ではなくメディアサーバー上で検出します。

分離されたバックグラウンドプロセスが次のエピソードの冒頭と末尾の音声をフィンガープリント化し、同じ作品の他のエピソードと照合して、少なくとも 2 つの他のエピソードが一致したときにイントロやクレジットを報告します。検出された時刻は他のどのソースより優先順位が低く、Auto または Manual の設定に従います。

**<img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Jellyfin Intro Skipper との比較。** 同梱の v1.8.0 検出器と Intro Skipper v12.0.6.0(既定設定)を、同じ 150 エピソード(イントロとクレジット)で実行し、同じ手作業で検証した時刻と照合しました。誤ったスキップとは、本編を 1 秒を超えて削ったケースを指します。

**誤ってスキップした本編(秒、少ないほど良い)**

| 作品 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 欧米のシリーズ、72 エピソード | **45.6** | 2,052.2 |
| 調整に使っていない欧米の作品、18 エピソード | **0.0** | 21.4 |
| 韓国ドラマ セット 1、36 エピソード | **124.8** | 1,567.0 |
| 韓国ドラマ セット 2、18 エピソード | **104.6** | 1,269.3 |
| 韓国ドラマ セット 3、6 エピソード | **42.8** | 70.0 |

**誤ったスキップ(少ないほど良い)**

| 作品 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 欧米のシリーズ、72 エピソード | **6** | 46 |
| 調整に使っていない欧米の作品、18 エピソード | **0** | 8 |
| 韓国ドラマ セット 1、36 エピソード | **18** | 42 |
| 韓国ドラマ セット 2、18 エピソード | **8** | 29 |
| 韓国ドラマ セット 3、6 エピソード | 5 | 5 |

**検出したイントロとクレジット(多いほど良い)**

| 作品 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/intro-skipper.png" height="18" alt="Intro Skipper"> Intro Skipper |
|---|---:|---:|
| 欧米のシリーズ、72 エピソード | 50 | **55** |
| 調整に使っていない欧米の作品、18 エピソード | **17** | 16 |
| 韓国ドラマ セット 1、36 エピソード | **16** | 8 |
| 韓国ドラマ セット 2、18 エピソード | **4** | 0 |
| 韓国ドラマ セット 3、6 エピソード | 0 | **6** |

Intro Skipper は 2 つのセットでより多くのイントロとクレジットを検出しましたが、上記の誤ったスキップが生じています。欧米のシリーズでは Intro Skipper が 55 件、Fingerprint Lookahead が 50 件でした。韓国ドラマのセット 3 では Intro Skipper が 6 件、Fingerprint Lookahead が 0 件でした。

**<img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 との比較(イントロのみ)。** このテストは v1.8.1 検出器で、最後の小規模なアップデートの直前に行いました。両ツールは同じ音声と同じ手作業で検証した時刻を使い、32 作品・各シーズン 6 エピソードの 183 個のイントロを対象に、各エピソードを他の 5 エピソードと照合しました。

| 指標 | <img src="assets/logos/stremio.png" height="18" alt="Stremio"> Fingerprint Lookahead | <img src="assets/logos/skiptro.png" height="18" alt="Skiptro"> Skiptro 1.4.0 |
|---|---:|---:|
| スキップした本編(秒) | **0** | 331 |
| 誤ったスキップ | **0** | 37 |
| 検出したイントロ | **125** | 113 |
| イントロがないエピソードでのスキップ | **0** | 7 |
| マークされなかったイントロ | 58 | **33** |

各エピソードを他の 3 エピソードとのみ照合する場合(実行間の平均)は、Fingerprint Lookahead が 112.2 個のイントロを検出し、誤ったスキップ 3.8 件、スキップした本編 64.5 秒でした。Skiptro は 111.8 個のイントロを検出し、誤ったスキップ 30.0 件、スキップ 271.8 秒でした。Plex はテストしていません。

| ストリーマー実機でのテスト(実際のストリーム) | エピソードあたりの時間 | Debrid のデータ読み込み量 | 結果 |
|---|---:|---:|---|
| 1080p、比較用エピソードがローカルにキャッシュ済み | 約 6 分 | 約 0.4 GB | イントロを自動でスキップ |
| 1080p、比較用エピソードを 1 つ取得 | 約 19 分 | 約 0.9 GB | イントロとクレジットをフレーム精度で検出 |
| 4K リマックス、ローカルにキャッシュなし | 約 40 分 | 約 5 GB | 解析は完了したが、その作品では一致なし |

結果は解析したファイルそのものにのみ適用され、1 エピソードあたり 1 日 1 回の試行です。検出されたイントロやクレジットの最中に解析が完了した場合、プレーヤーはスキップボタンを表示しますが、自動でジャンプすることはありません。

<a id="chapter-aware-skip-sources"></a>
### チャプターを考慮したスキップソース

<p>
<picture>
  <source srcset="assets/skip-sources@2x.webp" type="image/webp">
  <img src="assets/skip-sources.png" width="100%" alt="プログレスバーにチャプターマークのある TV プレーヤー。Skip Intro ボタンがスライドインし、再生位置が Opening チャプターの末尾へジャンプする。リストには 7 つのスキップソースが順に表示され、ファイルのチャプターが使われている。">
</picture>
</p>

イントロ、リキャップ、クレジットは、固定の優先順位に従う 7 つのソースから自動で、あるいは Manual モードではボタンを押すことでスキップされます。API キーは必要ありません。コミュニティのタイムスタンプはリリース間でずれるため、オンラインの時刻はすべてまずあなたのファイルと照合して検証されます。映画とポストクレジットシーンは決してスキップされません。クレジットはファイルの末尾ではなくクレジットの末尾までスキップされます。

| 順位 | ソース | 備考 |
|---:|---|---|
| 1 | 埋め込み動画チャプター | `http(s)` でストリーミングされる Matroska および WebM ファイル。オンラインのタイムスタンプはチャプターの開始・終了時刻にスナップ。 |
| 2 | [IntroKiller Engine](https://github.com/tikkamasalla/introkiller-engine) | このプロジェクトが公開しているタイミング |
| 3 | AniSkip | アニメ向け。まず正確なシーズンと放送クールに照合 |
| 4 | TheIntroDB | |
| 5 | IntroDB.app | イントロ、リキャップ、クレジットのうち欠けているものを補完 |
| 6 | SkipDB | 最後のオンラインフォールバック |
| 7 | Fingerprint Lookahead | 優先順位が最も低く、有効にしたときのみ |

オンラインのタイムスタンプは、あなたのファイルの再生時間がソースのランタイムと 2 秒以内で一致する場合にのみ適用されます。再生が遅い・オフラインのサーバーを待つことはありません。失敗したソースは 5 秒、20 秒、60 秒後に再試行されます。

<a id="borrowed-chapters-with-audio-proof-alignment"></a>
### 音声で照合した借用チャプター

<p>
<picture>
  <source srcset="assets/borrowed-chapters@2x.webp" type="image/webp">
  <img src="assets/borrowed-chapters.png" width="100%" alt="同じエピソードの 2 つのリリース。リリース A にはイントロとクレジットのチャプターがあり、リリース B にはない。音声がずれて揃い、ずれが確認され、チャプターマークがリリース B に移される。">
</picture>
</p>

チャプターを持たないリリースに、同じエピソードの別リリースのイントロとクレジットのマークを付けます。同じエピソードのリリースはカットが異なるため、コピーしたタイムスタンプは、2 つのファイルがどれだけずれているかを音声が証明した場合にのみ安全です。両方のファイルを揃え、マークをコピーする前に一致を確認します。揃えられない場合は何もコピーされません。`Borrow chapters from other releases` は既定でオフで、`Fingerprint Lookahead` とは独立して動作します。

| オフラインテスト、40 組のファイル | 結果 |
|---|---:|
| 1 秒以内に収まったコピー済みのイントロとクレジット | 45 件中 44 件 |
| 誤差の中央値(秒) | 0.001 |
| 本編の切り取り | 0 |
| 意図的に不一致にした組の拒否 | 62 / 62 |

<a id="anime-theme-song-matching"></a>
### アニメのテーマソング照合

<p>
<picture>
  <source srcset="assets/theme-matching@2x.webp" type="image/webp">
  <img src="assets/theme-matching.png" width="100%" alt="公式のオープニング曲が 1 エピソードのスペクトログラム上をスライドする。一致スコアはロックした位置でピークになり、その区間がオープニングとしてマークされる。">
</picture>
</p>

どのソースもタイミングを登録していないアニメエピソードのイントロとクレジットを、作品自身のテーマソングから検出します。単一のエピソードで済むため、エピソード同士の比較ができない場合でも機能します。AnimeThemes.moe の公式オープニング曲・エンディング曲をエピソードの音声と照合し、`Fingerprint Lookahead` と一緒に動作します。Kitsu ID が必要で、欠けているイントロまたはクレジットのみを補い、他のソースを上書きすることはありません。

| 単体 PC でのテスト、123 エピソード | 結果 |
|---|---:|
| 検出したイントロ | 114 件中 82 件 |
| 検出したクレジット | 105 件中 80 件 |
| 実際の誤ったスキップ | 0 |
| Blood+ のイントロ検出 | 5 件中 0 件、その後 5 件中 5 件 |
| アプリのマッチャーが一致したエピソード | 比較した 99 件中 99 件 |

<a id="early-outro-guard"></a>
### 早すぎるアウトロのガード

<p>
<picture>
  <source srcset="assets/early-outro-guard@2x.webp" type="image/webp">
  <img src="assets/early-outro-guard.png" width="100%" alt="エピソードの開始時に、イントロがなく 0:38 のクレジット項目がオンラインから届く。早すぎるアウトロのガードがそれを遮断し、Skip Intro ボタンは表示されない。">
</picture>
</p>

「Skip intro」がアウトロに表示されることはありません。イントロがないエピソードでは、冒頭付近のオンラインのクレジット項目がイントロとして提示されてしまいます。このガードはその項目を破棄し、TheIntroDB がクレジットと誤ってラベル付けしたオープニングは残します。セルフテストが Stremio のプレーヤーと Vimu でこれをカバーしています。

<a id="auto-pick-best-stream"></a>
### 最高のストリームを自動選択

<p>
<picture>
  <source srcset="assets/auto-pick@2x.webp" type="image/webp">
  <img src="assets/auto-pick.png" width="100%" alt="あるエピソードのストリーム一覧。CAM と Telesync の行に取り消し線が引かれ、残りが再ランク付けされ、一覧がキャッシュ済みの 2160p 単一エピソードストリームに折りたたまれて再生が始まる。">
</picture>
</p>

再生を押すと最適なストリームが始まります。アドオンの結果には CAM 版、別のエピソード、警告カードが混在するため、フィルターは CAM、テレスシンク、スクリーナー版、シーズン番号やエピソード番号の誤り、アドオンの警告カード、外部 Web リンクを除去してから残りをランク付けします。すべてのストリームが失敗した場合は、リストが画面に残ります。

| 順位 | ルール |
|---:|---|
| 1 | シーズンパックより単一エピソードのファイル |
| 2 | 未キャッシュよりキャッシュ済み |
| 3 | 解像度(`2160p` や `4K` のような明示的な 4K ラベルが必要。`UHD` タグだけでは対象外) |
| 4 | HDR または Dolby Vision、続いてファイルサイズ、コーデック、シーダー数 |

次エピソードの先読み(`Prepare next episode`)は、次のエピソードの最適なストリームをバックグラウンドで解決するため、Next を押す、エピソードが終わる、Binge を使うのいずれの場合もすぐに再生が始まります。

<a id="per-show-track-memory"></a>
### 作品ごとのトラック記憶

<p>
<picture>
  <source srcset="assets/track-memory@2x.webp" type="image/webp">
  <img src="assets/track-memory.png" width="100%" alt="音声と字幕のパネルを表示したプレーヤー。日本語音声と英語字幕を一度選ぶと、その作品の次のエピソードは既定のトラックからその選択へ切り替わる。">
</picture>
</p>

日本語の音声と英語の字幕を一度選べば、その作品の以降のエピソードは、Stremio のプレーヤーでも Vimu でもその設定で始まります。SDH 字幕フィルター(`Avoid SDH subtitles`)は、聴覚障害者向け字幕より標準の台詞字幕を選びます。

<a id="external-player-hand-off"></a>
### 外部プレーヤーへの受け渡し

<p>
<picture>
  <source srcset="assets/external-player@2x.webp" type="image/webp">
  <img src="assets/external-player.png" width="100%" alt="Stremio がエピソード、再生開始位置、字幕を外部プレーヤーのウィンドウに渡す。10 秒ごとに位置が戻り、エピソードが終わると次のエピソードが同じプレーヤーで始まる。">
</picture>
</p>

自分のプレーヤーで視聴しつつ、Stremio の進捗と連続視聴を保ちます。タイトル、エピソード、再生開始位置、字幕がプレーヤーに渡され、進捗が記録され、次のエピソードも同じプレーヤーで始まります。Vimu は 10 秒ごとに位置を書き込むため、クラッシュしても進捗が残ります。Back や Home を押す、途中で停止する場合は、次のエピソードは起動されません。Vimu、mpv、Just Player でテストしています。

<a id="load-subtitles-from-device"></a>
### デバイスから字幕を読み込む

プレーヤーの字幕パネルの言語リストに `📂 Load from device` という項目が表示されます(韓国語のスマートフォンでは `📂 기기에서 불러오기`)。タップしてシステムのファイルピッカーでファイルを選ぶと、字幕が現在の動画に追加され、選択されます。Stremio の 3 つのプレーヤー、ExoPlayer、mpv、VLC のすべてで動作します。

| 入力 | 処理 |
|---|---|
| `.srt`, `.vtt` | そのまま使用 |
| `.ass`, `.ssa` | そのまま使用(プレーヤーがスタイルを適用) |
| `.smi`(SAMI) | SRT に変換。複数の言語クラス(例: `KRCC` と `ENCC`)を持つファイルは言語ごとに 1 トラックになる。改行、斜体、太字、下線、フォントの色は保持 |
| テキストのエンコーディング | 自動検出: UTF-8(BOM の有無を問わず)、UTF-16(BOM の有無を問わず)、CP949 / EUC-KR、次に Windows-1252 |

読み込んだファイルは同じ `Load from device` グループにファイル名付きで表示され、アプリのキャッシュにコピーされるため、元のファイルは後で移動できます。ファイルサイズは 16 MB までです。まずファイル名で形式を確認し、既知の拡張子がない場合は内容で確認します。

<a id="subtitle-font-folder"></a>
### 字幕フォントフォルダー

ASS/SSA 字幕は使いたいフォントを指定します(例: `맑은 고딕`、`Meiryo`)。Android はこれらのフォントを同梱していないため、プレーヤーは既定のフォントにフォールバックし、スタイル付き字幕は本来の見た目を失います。このパッチでは `.ttf`、`.otf`、`.ttc` ファイルのフォルダー(例: `/sdcard/Fonts`)を選べ、3 つのプレーヤーすべてがそこを最初に検索します。

* **設定する場所:** プレーヤーの字幕パネルにある `🔤 字幕フォントフォルダ` 項目、Stremio 設定 > 字幕、または Mod settings。画面には見つけたフォントファイルの数(サブフォルダーを含む)が表示されます。変更は次回の再生から適用されます。
* **権限:** Stremio に Android の「すべてのファイルへのアクセス」が必要です。フォルダーをコピーせずにその場で読むためです。
* **プレーヤー:** mpv(推奨)、VLC、および "SSA / ASS Subtitles" をオンにした ExoPlayer。
* **オフにする:** 同じ画面の `Reset` で標準のフォントに戻ります。

**デバイスから読み込んだ ASS 字幕には mpv を使ってください。** ExoPlayer では、Stremio が `.ass` ファイルを追加した瞬間にファイル全体を事前レンダリングします。長いファイルは表示されるまで時間がかかり、その処理中にトラックを切り替えると最初の数行が空になることがあり、レンダリングされたテキストは mpv よりわずかに幅広になります。mpv と VLC は ASS をリアルタイムに描画するため影響を受けません。

<a id="exoplayer-audio-with-ass-subtitles"></a>
### ASS 字幕での ExoPlayer 音声

Stremio の実験的な "SSA / ASS Subtitles" オプション(設定 > プレーヤー、Exo Player を選択したときのみ表示)をオンにすると、Stremio は FFmpeg デコーダーなしで ExoPlayer をビルドします。スマートフォンにハードウェアの DTS や TrueHD デコードがない場合、これらの音声トラックは無音になり、音声トラックのボタンも消えていました。このパッチは、オプションがオフのときに Stremio が使う FFmpeg 対応のデコーダーファクトリーを ASS 字幕の経路にも渡すため、スマートフォンでデコードできない場合もソフトウェアで音声がデコードされます。

<a id="spoiler-shield"></a>
### ネタバレ防止

<p>
<picture>
  <source srcset="assets/spoiler-shield@2x.webp" type="image/webp">
  <img src="assets/spoiler-shield.png" width="100%" alt="あるエピソード一覧。視聴済みのエピソードは画像とタイトルが表示される。未視聴のものはぼかされ、タイトルが Episode 3 と Episode 4 になる。エピソード 3 を視聴するとぼかしが解除され、タイトルが表示される。">
</picture>
</p>

`Hide spoilers` は未視聴エピソードのサムネイルとあらすじを隠し、タイトルを `Episode N` に置き換えます。各エピソードは視聴すると表示されます。

<a id="also-included"></a>
### その他の機能

| 機能 | 内容 |
|---|---|
| 滑らかな再生 | Stremio 純正プレーヤーでのフレームレートマッチング: `Seamless only`、`Always`、`Off`。 |
| バッファーの拡大 | 50〜120 秒先(最大 256 MB)までバッファリング。既定で有効で、高ビットレートのストリームでの停止を減らす。 |
| Mod settings | すべてのパッチオプションを 1 つの画面に。 |
| サイドバイサイド インストール | パッチ済みアプリを Stremio Morphe として元のアプリの隣にインストール。既定はオフ。 |

<a id="known-limits"></a>
## 既知の制限

* **埋め込みチャプター:** `http(s)` でストリーミングされる Matroska および WebM ファイルから読み取ります。
* **マークのないシーン:** オンラインのクレジットのタイムスタンプは、マークのないミッドクレジットやポストクレジットのシーンを飛び越えることがあります。
* **デバイスから字幕を読み込む:** 読み込んだファイルは動画を閉じるまで有効です。ビットマップ字幕(`.sub`/`.idx`、`.sup`)には対応していません。ExoPlayer ではファイルを追加すると動画が一時的に再バッファリングされ、`.ass`/`.ssa` ファイルは mpv より信頼性が低くなります([字幕フォントフォルダー](#subtitle-font-folder)を参照)。
* **必要な設定:** `Remember tracks` は 1.6.12 より新しいビルドで Stremio 組み込みの "auto select" オプションが必要です。`Auto-pick` は `Always show stream list` をオフにする必要があります。

<a id="network-connections"></a>
## ネットワーク接続

標準の Stremio の通信、あなたのアドオン、debrid サービスを除き、パッチが接続するホストは次のとおりです:

* **スキップのタイムスタンプ:** `api.aniskip.com`、`api.theintrodb.org`、`api.introdb.app`、`api.skipdb.tv`、および `raw.githubusercontent.com`(このプロジェクトが公開しているタイミングファイル用)。
* **アニメのテーマソングのバックアップ(`Fingerprint Lookahead` がオンの場合のみ):** `kitsu.app`、`graphql.anilist.co`、`graphql.animethemes.moe`、および AnimeThemes の音声ホスト。
* **作品の照合:** `graphql.anilist.co`、`kitsu.app`、`v3-cinemeta.strem.io`。

リクエストは作品の ID またはタイトル、シーズン、エピソード番号、ファイルの再生時間(ソースが要求する場合)のみを送信します。アカウントの認証情報、ストリーム URL、debrid キーを送信することはありません。

<a id="help"></a>
## ヘルプ

パッチの適用に失敗したり、機能がおかしく動作する場合は、アプリのバージョン、端末のモデル、Morphe のログ、関連する logcat の行を添えて issue を作成してください(Load subtitles from device と ExoPlayer の音声修正は[このフォーク](https://github.com/KW1J/stremio-morphe-patches/issues)、それ以外は[上流](https://github.com/tikkamasalla/stremio-morphe-patches/issues))。logcat のフィルタータグは[機能ガイド](docs/FEATURES.md)を参照してください。Load subtitles from device のログは `LocalSubs` に出ます。

ソースからパッチをビルドするには、`./gradlew :patches:build` を実行し、Morphe Desktop で `patches/build/libs/patches-*.mpp` を読み込みます。

全 25 個のパッチとその説明の一覧は、[English README](README.md) を参照してください。

<a id="credits"></a>
## クレジット

上流の機能はすべて [tikkamasalla/stremio-morphe-patches](https://github.com/tikkamasalla/stremio-morphe-patches) によるものです。

[aniskip-stremio](https://github.com/AzukiSensei/aniskip-stremio)(AzukiSensei 作、GPLv3)を起点にしています。チャプターベースのスキップ、IntroDB 対応、新しいスキップロジックで書き直しました。SDH アノテーションのルールは liongalahad-nuviotv-morphe-patches(GPLv3)を改変したものです。

<a id="license"></a>
## ライセンス

GPLv3。[LICENSE](LICENSE) を参照してください。
