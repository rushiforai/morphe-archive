# 本家への追従方法（ayufa-patches-jp）

このリポジトリは、次の3つの本家プロジェクトのパッチを1つの `.mpp` バンドルにまとめた日本語化プロジェクトです。

- X 側: [crimera/piko](https://github.com/crimera/piko) の `x-lite` ブランチ（NewX）。ビルダーの系譜は [crimera/piko-newx](https://github.com/crimera/piko-newx)。
- Twitch 側: [ryykitty/twitch-patched](https://github.com/ryykitty/twitch-patched)（ベースは v1.5.0）。
- KakaoTalk 側: [AmpleReVanced/revanced-patches](https://github.com/AmpleReVanced/revanced-patches)（ベースは v1.6.0、GPL-3.0）。収録するのは KakaoTalk 向けパッチだけで、同じ本家の他アプリ向けパッチは収録しません。

いずれも「本家をクローンし、言語だけを日本語にする」方式です。翻訳済みソースのコピーをこのリポジトリに保持し、ビルドはそのコピーをそのままビルドするだけです（v1.2.0 で統一。経緯は後述）。本家には迷惑をかけないため、次のルールを絶対とします。

## 絶対ルール

- 本家リポジトリへのプルリクエスト、Issue、コメント、マージなど、書き込みは一切しない。
- 本家の参照は読み取り専用のみ。git リモートとして登録する場合は push URL を `DISABLED-NO-PUSH-TO-UPSTREAM` に設定して誤 push を防ぐ。
- 変更の流れは一方向のみ: 本家 → このリポジトリ。
- **パッチ名（パッチ宣言の `name`）は絶対に翻訳しない。** Morphe のパッチャーはパッチを名前順に実行するため、名前を変えると実行順序が本家と変わり、本家で成功する構成でも失敗する（下記「既知の問題」で実証済み）。両側とも `name` は本家の英語名のまま保持し、日本語化は `description` とアプリ内 UI 文字列だけにする。本家が追加する新しいパッチも同様。

## 共通: 翻訳済みソースのコピーを保持

- 本家のソースツリーをコピーし、表示文字列を日本語化した状態で保持します（X 側は `sources/piko/`、Twitch 側は `sources/twitch/`、KakaoTalk 側は `sources/kakao/`）。コピー元の本家コミットは各コピーの記録ファイル（X 側: `sources/piko/UPSTREAM_BASE.md`、Twitch 側: `sources/twitch/CHANGELOG.md` の先頭、KakaoTalk 側: `sources/kakao/UPSTREAM_BASE.md`）に残します。
- ビルド（`build_combined.py`）は、X 側のコピー（Piko ツリー）をビルドホストとして使い捨てディレクトリへコピーし、Twitch 側・KakaoTalk 側のコピーを注入して1つの `.mpp` をビルドします。ビルド時に本家をクローンすることはありません。また、パッチの追加・統合・改名などの「仕掛け」は一切しません。本家のパッチがそのまま、機能ごとに Morphe の一覧へ出ます。
- 本家のバージョンタグはこのリポジトリには取り込みません。このリポジトリのバージョニングは独立です（後述）。

## X 側（Piko / NewX）: sources/piko/

- 本家 `crimera/piko` の `x-lite` ブランチのツリーから、NewX 以外（Instagram／旧 Twitter 向けパッチと拡張）を取り除いたコピーを保持します（取り除いた範囲は `sources/piko/UPSTREAM_BASE.md` に記載）。
- 日本語化はコピーの中で完結します。
  - Piko 設定 UI の文字列: 本家には日本語リソースが無いため、`sources/piko/patches/src/main/resources/addresources/values-ja-rJP/newx/strings.xml`（全486件）を実ファイルとして保持します。
  - Morphe の一覧に表示されるパッチ説明: パッチ宣言（Kotlin ソース）の中の `description` を日本語に書き換えています（全51件）。`name` は本家の英語名のままです（絶対ルール。v1.2.0 では名前も日本語化していましたが、実行順序が変わって実機で失敗したため v1.2.1 で英語名に戻しました）。方針は `docs/LOCALIZATION.md`。
- 取り込み手順（本家 `x-lite` のみが対象）:
  1. 本家を読み取り専用で取得する（浅いクローン、または push URL を無効化したリモートからの fetch）。
  2. 本家の変更を `sources/piko/` へ反映する（差分適用／手作業マージ）。取り除いた範囲（Instagram／旧 Twitter 向け）は引き続き含めません。
  3. 日本語化はソース内の文字列を直接書き換えているため、本家が同じ行を変更すると競合します。競合したら本家の新しい英語文字列を確認し、日本語訳を付け直して解消します。翻訳行以外で解釈に迷う競合が出たら、取り込みを中止してユーザーに報告します。
  4. 本家に新しい表示文字列が増えたら翻訳して追加します（設定 UI の文字列は英語版 `values/newx/strings.xml` のキーと比較。パッチ説明は宣言を確認）。未訳のキーはビルドログに表示され、実行時は英語にフォールバックします。
  5. 本家がパッチを追加・削除・改名したら、`scripts/verify_bundle.py` の `EXPECTED_PATCHES`（アプリごとの本家英語名の一覧と、X の公開順 `EXPECTED_X_ORDER`）も合わせて更新します。新しいパッチは、名前は本家の英語名のまま、説明にのみ日本語訳を付けます（名前は絶対に翻訳しない）。
  6. `sources/piko/UPSTREAM_BASE.md` のベースコミットを更新します。コミットは規約型 `i18n` を使います。
- 例外（常時有効の拡張）: 本家パッチ「NewX: Inline download button」には、v1.6.0 で Ayufa 側の拡張として「カードで参照された動画のダウンロード対応」を常時組み込んでいます（本人の指示。新規パッチや設定項目にはしない）。ポスト本体のメディア一覧にはカード（unified card）内の動画が含まれず、本家のままではダウンロードボタンが出ません。実装は、CanonicalPost の `legacyCard` → LegacyCard の `bindings` → `unified_card` バインディングの UnifiedCardValue が保持する生 JSON（rawJson）をたどり、その中の media_entities（video_info の mp4 バリアント）からダウンロード項目を組み立てるものです。モデル解決は `sources/piko/patches/.../newx/models/PostModels.kt` の `ResolvedNewXCardModels`（フィールドは各モデルの toString ラベルから解決）、ブリッジ注入は `InlineDownloadButtonPatch.kt` の `getPostCard` / `getCardBindings` / `getBindingKey` / `getBindingValue` / `getUnifiedCardRawJson`、JSON の解析と項目化は拡張 `InlineDownloadButton.java` の `cardDownloadItems` です。パッチ説明文の「カードで参照された動画もダウンロードできます。」の一文もこの拡張に伴う Ayufa 側の追記です。本家の取り込みでこの拡張を削除したり設定項目化したりしないでください。対象ファイル（PostModels.kt / InlineDownloadButtonPatch.kt / InlineDownloadButton.java）で競合が出たら、翻訳行の競合として自動解消せず、中止して報告してください。本家が同等機能を実装したら、その時点で本人に報告して扱いを決めます。検証テストは `sources/piko/extensions/newx/src/test/.../InlineDownloadButtonTest.java` の card 系テストです。
- 例外（常時有効の拡張）: 同じパッチには、v1.7.0 で Ayufa 側の拡張として「ライブ配信アーカイブ（ブロードキャスト・リプレイ）のダウンロード対応」も常時組み込んでいます（本人の指示。新規パッチや設定項目にはしない）。ブロードキャストのポストには mp4 バリアントが無く HLS プレイリスト（.m3u8）しかないため、本家のままではダウンロードボタンが出ません。実装は、拡張 `InlineDownloadButton.java` が添付メディアの HLS バリアントを検出（`isHlsVariant` / `isDownloadableVariant`。カード経由は対象外で従来どおり mp4 のみ）し、専用の転送 `HlsTransfer.java` がプレイリストを解析（`HlsPlaylist.java`）して最高帯域レンディションのセグメントを順に結合し、1つの TS ファイル（拡張子 ts、MIME video/mp2t）として保存するものです。転送は既存のダウンロード基盤に載せており、保存先フォルダ・ファイル名・通知・競合ポリシー・キャンセルの扱いは通常のダウンロードと同じです。断片化 MP4（EXT-X-MAP）と暗号化プレイリストは対象外で、失敗として扱います。エンジンのリトライでは途中から再開せず先頭からやり直します。パッチ側の合成述語（`InlineMediaPredicate.kt`）も HLS をダウンロード可能と数えるよう `isDownloadableVariant` を呼ぶ形に変えています。パッチ説明文の「ライブ配信のアーカイブもダウンロードできます。」の一文もこの拡張に伴う Ayufa 側の追記です。本家の取り込みでこの拡張を削除したり設定項目化したりしないでください。対象ファイル（InlineDownloadButton.java / InlineMediaPredicate.kt / NewXDownloadTransfer.java / NewXDownloader.java / HlsPlaylist.java / HlsTransfer.java）で競合が出たら、翻訳行の競合として自動解消せず、中止して報告してください。本家が同等機能を実装したら、その時点で本人に報告して扱いを決めます。検証テストは `sources/piko/extensions/newx/src/test/.../HlsPlaylistTest.java` と `InlineDownloadButtonTest.java` の broadcast 系テストです。

## Twitch 側: sources/twitch/

- 本家には文字列リソースの仕組みが無くオーバーレイができないため、`sources/twitch/` に本家のソースツリー（パッチ定義・拡張機能・共有 API・スクリプト・設定）をコピーし、表示文字列を直接翻訳した状態で保持します（方式の詳細は `docs/LOCALIZATION.md` と `sources/twitch/docs/LOCALIZATION.md`）。
- 取り込み手順（本家 `main` のみが対象。本家の `dev` は参照だけにとどめ、こちらには作りません）:
  1. 本家を読み取り専用で取得する（例: `git remote add upstream-twitch https://github.com/ryykitty/twitch-patched.git` とし、push URL は無効化して `git fetch upstream-twitch`）。
  2. 本家の変更を `sources/twitch/` へ反映する（サブツリーへの差分適用／手作業マージ）。
  3. 日本語化はソース内の文字列を直接書き換えているため、本家が同じ行を変更すると競合します。競合したら本家の新しい英語文字列を確認し、日本語訳を付け直して解消します。翻訳行以外で解釈に迷う競合が出たら、取り込みを中止してユーザーに報告します。
  4. 翻訳済み文字列を検証するテスト（`sources/twitch/` 内の `UiFeatureRegistryTest`、`SettingsSearchTest`、`scripts/tests/`）の期待値も、日本語化に合わせて更新します。
  5. 本家がパッチを追加・削除・改名したら、`scripts/verify_bundle.py` の `EXPECTED_PATCHES` も合わせて更新します。新しいパッチは、名前は本家の英語名のまま、説明にのみ日本語訳を付けます（名前は絶対に翻訳しない）。
  6. 取り込みコミットには規約型 `i18n` を使います。
- 例外: Ayufa 独自パッチ「Ayufa: Startup tab」（v1.3.0 で追加）は本家に無い、こちら側のオリジナルです。実体は `sources/twitch/patches/.../twitch/startup/` と `sources/twitch/extensions/.../extension/startup/`、設定セクション `SettingSection.AYUFA`。本家の取り込みで削除したり、本家の流儀に寄せて改名したりしないでください。`EXPECTED_PATCHES` の Twitch 側に本家に無い名前が1件あるのは正常です。名前は恒久ルールどおり英語のまま（実行順序は名前で決まるため）、説明と UI は日本語、初期状態は未選択（default = false）です。
- このパッチのフックは、文字列 `default_home_page` を読んで既定のホームページ（フォロー／ライブ／クリップ）を返すメソッド（31.8.0 では難読化名 tnk.b）の戻り値です。起動時の遷移は常にこのメソッドからページを明示的に渡すため、v1.3.0 の方式（画面の引数が無い場合の既定値を差し替え）は実フローで発火せず、v1.3.1 で現行方式に改めました。本家の実験（default_home_page）が終了・変更されるとこのフックは合わなくなる可能性があります。その場合はパッチ側だけが適用失敗になるので、本家取り込みとは切り分けて報告してください。
- 例外（常時有効の修正）: `sources/twitch/patches/src/main/resources/reactnative/ui-fixes.js`（v1.5.4 で追加、本人の指示による）は本家に無いこちら側の修正で、新規パッチや設定項目にはせず「UI settings」パッチの実行時に常時組み込まれます。内容は2件: (1) 配信プレビューのサムネイルが更新されない問題の修正（チャンネルごとのプレビューURLが不変で画像キャッシュが永久に残るため、`/previews-ttv/` の URL にだけ CDN の max-age=300 と同じ5分周期のキャッシュキーを付ける。適用箇所は3層: 共有ヘルパー `getStreamThumbnailUrl` の戻り値（ホームのフィードはこの戻り値を React Native 標準の Image で描画するため、v1.5.4 の `CoreImage` ラッパーだけではフィードに効かなかった。v1.5.5 で追加）、`CoreImage` のラッパー（表示中は周期境界で再描画）、そしてプレビュー URL を props で受け取って React Native 標準の Image で直接描く部品（`FollowingRowThumbnail`＝フォロー一覧、`SkylineThumbnailBackground`＝ホーム背景）の props 境界での付け替え（v1.5.7 で追加。フォロー一覧はヘルパーも CoreImage も経由しないため、v1.5.6 まで一度も効いていなかった））、(2) チャット再接続時に「チャットに再接続しました」の行をチャット欄へ追加（v1.5.8 で方式変更: 当初 v1.5.4〜v1.5.7 は `useChatConnectionState` ラッパーによるスナックバー方式だったが、本人の実機では「再接続中」はスナックバーではなくチャット欄内の行（`ChatReconnectingLine`）として表示されており、求められているのもその行の対になる表示だったため廃止）。`ChatReconnectingLine` / `ChatDisconnectedLine` の描画で復旧待ちを記録し、続く `ChatConnectedLine`（ようこそ行）の直前に、本家行と同じ `StatusLine`＋`CoreText`（color 'alt-2'）で組み立てた行を追加する。フック解決は `UiSettingsAssets.kt` 側（getStreamThumbnailUrl / FollowingRowThumbnail / SkylineThumbnailBackground / CoreImage / ChatReconnectingLine / ChatDisconnectedLine / ChatConnectedLine / StatusLine / CoreText の Metro エクスポート解決）。本家の取り込みで削除したり設定項目化したりしないでください。本家が同等機能を実装したら、その時点で本人に報告して扱いを決めます。検証テストは `sources/twitch/scripts/tests/react-native-ui-fixes.test.cjs`。

## LINE 側: 収録終了（2026-11-26）

- 本家 [andrewliang25/morphe-patches](https://github.com/andrewliang25/morphe-patches) が v4.0.0（2026-11-21）で設定画面「Andrew's Patch Setting」の公式日本語訳（73件）を提供し始めたため、2026-11-22 に LINE 側の日次同期を停止し、コピーをベース 159c883（v3.12.0）のまま凍結しました。
- 2026-11-26、本人の指示で LINE パッチの収録自体を終了しました（v1.8.0）。`sources/line/` のコピーはリポジトリから削除し、ビルドへの注入（`build_combined.py`）と検証対象（`scripts/verify_bundle.py` の `EXPECTED_PATCHES`）からも外しています。
- LINE のパッチが必要な場合は、本家 andrewliang25/morphe-patches を Morphe のパッチソースとして直接追加してください（設定画面は公式の日本語表示になります）。

## KakaoTalk 側: sources/kakao/

- 本家 [AmpleReVanced/revanced-patches](https://github.com/AmpleReVanced/revanced-patches) のソースツリー全体のコピーを保持します（ベースは v1.6.0、コミットは `sources/kakao/UPSTREAM_BASE.md` に記録）。本家には KakaoTalk 向けパッチ（79件）のほかに DC Inside、AfreecaTV/SOOP、Naver ゲームコミュニティ、Onyx Note、Flexcil、Naver Map、Samsung Keyboard、Chzzk、StarNote 向けパッチが同居していますが、**収録するのは KakaoTalk 向けだけ**です。他アプリ向けパッチはコピーには残し、ビルドへの注入時に除外します（注入範囲は `sources/kakao/UPSTREAM_BASE.md` に明記）。
- 日本語化は X 側と同じ addresources 方式です。パッチ宣言の `description`（KakaoTalk 全79件）をコピー側で直接翻訳し、設定 UI の文字列は `sources/kakao/patches/src/main/resources/addresources/values-ja-rJP/kakaotalk/strings.xml`（全223件）を実ファイルとして追加します（本家には韓国語訳 `values-ko-rKR` のみ存在）。`name` は本家の英語名のまま（絶対ルール）。拡張モジュール内の表示文字列はすべて addresources 経由のため、拡張コード自体は翻訳しません。詳細は `docs/LOCALIZATION.md`。
- KakaoTalk パッチが依存する共有パッチ「Disable Sentry telemetry」（本家の `patches/shared/`、対象アプリを指定しない共通パッチで、KakaoTalk の「Disable Sentry」が依存）は、コンパイルに必要なため併せて注入します。本家の公開一覧にも含まれるパッチで、説明も日本語化しています。`scripts/verify_bundle.py` では `EXPECTED_UNIVERSAL_PATCHES` として区別して数えます。
- 取り込み手順（本家のリリースタグ／`main` のみが対象）:
  1. 本家を読み取り専用で取得する（浅いクローン、または push URL を無効化したリモートからの fetch）。本家のバージョンタグはこのリポジトリには取り込みません。
  2. 本家の変更を `sources/kakao/` へ反映する（差分適用／手作業マージ）。コピーは本家のツリー全体を保持するので、他アプリ側の変更もコピーへは反映します（バンドルには入りません）。
  3. 日本語化はソース内の文字列を直接書き換えているため、本家が同じ行を変更すると競合します。競合したら本家の新しい英語文字列を確認し、日本語訳を付け直して解消します。翻訳行以外で解釈に迷う競合が出たら、取り込みを中止してユーザーに報告します。
  4. 本家に新しい表示文字列が増えたら翻訳して追加します（パッチ宣言の説明と、英語版 `values/kakaotalk/strings.xml` のキーと比較した設定 UI の文字列）。
  5. 本家が KakaoTalk パッチを追加・削除・改名したら、`scripts/verify_bundle.py` の `EXPECTED_PATCHES`（`com.kakao.talk` の本家英語名一覧）も合わせて更新します。新しいパッチは、名前は本家の英語名のまま、説明にのみ日本語訳を付けます（名前は絶対に翻訳しない）。他アプリ向けパッチや、`patches/all/`・`patches/shared/` の増減のうち KakaoTalk が import していないものは `EXPECTED_PATCHES` に影響しません。KakaoTalk が新しく import するようになった共有ファイルがあれば、`build_combined.py` の `_KAKAO_SHARED_FILES` も合わせて更新します。
  6. `sources/kakao/UPSTREAM_BASE.md` のベースコミットを更新します。コミットは規約型 `i18n` を使います。
- 本家が KakaoTalk パッチの説明や設定 UI の公式な日本語訳を提供し始めたら、その時点でユーザーに知らせ、KakaoTalk 側の追従は停止します（「本家が公式に日本語対応した場合」参照）。

## v1.1.x の傘パッチ構成について（v1.2.0 で廃止）

v1.1.0〜v1.1.1 では、Morphe の一覧を「アプリごとに1パッチ」にするために、ビルド時に全機能パッチの名前を取り除いて依存専用化し、傘パッチ（旧 `umbrella/`）から一括で引く構成にしていました。しかしこの構成では、機能パッチが1つでも失敗すると傘全体が失敗し、残りの機能もろとも適用されませんでした。実際に、X 12.39.0-prod.01 で CanonicalUrls（正規URLを開く機能）が失敗し、NewX の全49機能が適用できない事態になりました。当初は本家側の未検証が原因と判断しましたが、後に本家の公式バンドルが同一端末・同一ビルドで成功することと、実行順序の違いが原因であることが判明しました（詳細は下記「既知の問題」）。

このため 2026-11-05 に本人が「クローン＋翻訳のみに戻す」と判断し、v1.2.0 で現在の方式（本家のパッチをそのまま個別収録）に戻しました。個別収録では、壊れたパッチはそのパッチだけが失敗し、Morphe で個別に外すこともできます。副作用として、v1.1.x の傘に含めていなかった4機能（NewX: クローン／Twitterブランディングに戻す／HLS音声レンディションのログ、Twitch: 再生の診断）は、通常の任意選択パッチ（本家の初期状態のまま）として戻っています。

なお CanonicalUrls の失敗は構成（実行順序）に起因するもので、本家のコード自体の非互換ではありませんでした。詳細は次の「既知の問題」を参照してください。

## 既知の問題: パッチ名の日本語化による実行順序の変化（X 12.39.0-prod.01 で観測）

2026-11-05 の実機確認（Galaxy SCG37 / Android 17、Morphe Manager 2.4.0）で判明した、こちら側の構成に起因する問題です。当初「本家側の未検証による非互換」と判断しましたが、その結論は誤りでした。以下が検証済みの事実です。

- 本家公式バンドル（crimera/piko-newx v3.73.0）は同一端末・同一ビルド（X 12.39.0-prod.01）で成功します（本人が実機確認）。そのリリースの `patches-bundle.json` には `piko_commit: 340dd024aa889a5e116550039eafceeb45a85107` と記録されており、私たちの `sources/piko/` のベースと完全一致します。つまりパッチのコードは本家と同一で、差分は「名前の日本語化」「values-ja リソース」「ビルド構成」だけです。
- Morphe パッチャー 2.2.0 は、トップレベルのパッチを **パッチ名（name）の文字列順** に実行します（`Patcher.kt:162`: `context.executablePatches.sortedBy { it.name }`。依存パッチは各パッチの直前に宣言順で再帰実行）。パッチ名を英語（`NewX: ...`）から日本語に変えると、Unicode のコードポイント順になるため、実行順序が本家と完全に入れ替わります。

実証できた失敗機構（「メディアタブのデフォルト」、v1.2.0 で観測、`found 2`）:

- 「プロフィールのポストのデフォルト並び順」（DefaultProfilePostSortingPatch）と「メディアタブのデフォルト」（DefaultMediaTabPatch）は、**同じ**組み合わせプロフィールタイムライン・コンポーネント（`Lcom/x/profile/timeline/` 実装クラス）のコンストラクタを対象にします。
- 並び順パッチは、`Boolean.FALSE` の直後に続く Flow 種（並び順の状態）の直前に invoke + move-result の2命令を挿入します。
- メディアタブ側の種の判別（`isInitialSubTabSeed`）は「直前の命令が `Boolean.FALSE` の sget でない Flow 種」という条件です。並び順パッチが先に実行されると、並び順の種の直前が挿入命令に変わり、判別をすり抜けて候補が2件になり、`requireExactlyOne`（DefaultMediaTabPatch.kt:184）が失敗します。
- 本家の英語名順では "Set default media tab"（m）が "Set default profile post sorting"（p）より前に来るため安全です。日本語名順では「プロフィールの…」（プ、U+30D7）が「メディアタブの…」（メ、U+30E1）より前に来て逆転します。

もう1件（「正規URLを直接開く」の `URL picker capability shape, found 0`）は、廃止済みの v1.1.x 傘構成（dependsOn 台帳順＝本家とも日本語名順とも異なる順序）でのみ観測され、英語名順（本家）でも日本語名順（v1.2.0）でも成功しています。傘構成で先行した3パッチは対象クラスに触れておらず、コードレベルの機構は特定できていません。ただし「本家の順序から外れた構成でのみ失敗した」という事実関係は上記と整合します。

リスク範囲（実行順序が本家と異なる場合に限る）: 一覧52件中35件が自ファイル内で `requireExactlyOne` / `requireAtMostOne`（候補がちょうど1件でなければ失敗する本家の共通ヘルパー）を呼び、6件が共有 resolver 経由で依存します。これらは「本家の順序で実行される限り本家と同じく成功する」もので、順序が変わると上記のような相互作用で失敗し得ます。`.single()` のみを使う5件（カスタムフォント等）も同種です。Twitch 側は同ヘルパーを使用していません。

修正（v1.2.1 で実施済み）: 本人の指示で、両アプリともパッチ名を本家の英語名に戻し、説明文のみ日本語を維持しました。これで実行順序が本家と完全一致し、本家で成功する構成をそのまま再現できます。日本語名の維持は順序の再現と両立しないため、パッチ名を翻訳しないことは恒久ルールになりました（「絶対ルール」参照）。Twitch 側は厳密照合ヘルパーを使っていませんが、同じ理由で名前は英語名に統一しています。

## ビルド時の適応（使い捨てツリー内のみ）

統合ビルドでは、本家 Piko のビルドツリー（Morphe Gradle プラグイン 1.3.4 系）へ Twitch 側を注入するため、次の小さな適応をビルドのたびに使い捨てツリー内で行います。保持しているソース自体は変更しません。

- ビルドツリーの `gradle/libs.versions.toml` の `morphe-patcher` を 2.6.0 に固定する（`build_combined.py` の `_override_patcher_version`、件数アサート付き）。ホスト Piko のカタログは 2.3.0 だが、KakaoTalk 本家 v1.6.0 が patcher 2.5.0 で追加された `replaceStrings` API と 2.6 の遅延評価フィンガープリント形式（`parameters` / `returnType` へのラムダ）を要求するため、統合ビルドでは 2.6.0（KakaoTalk 本家の基盤と同じ版）に引き上げる。本人の承認済み（2026-11-28）。Piko 本家が追いついたらこの上書きを撤去する（ホスト側の行が変わるとアサートでビルドが止まるので検出できる）。これに伴いバンドルの MANIFEST の Patcher-Version も 2.6.0 になり、適用には Morphe Patcher 2.6.0 以上が必要。
- ビルドツリーの X 側 `patches/src/main/kotlin/app/crimera/patches/newx/utils/InstallAvailability.kt` の `PatchContext<*>` を `PatchContext` へ書き換える（`build_combined.py` の `_adapt_piko_patch_context`、件数アサート付き）。patcher 2.4.0 で `PatchContext` が非ジェネリック化されたため、上記のパッチャー固定（2.6.0）に伴い、Piko 本家のユーティリティ（`unsupportedOnMount`、NewX の各パッチから呼ばれる）のジェネリック境界 `<C : PatchContext<*>>` が解決できず、:patches のコンパイル全体が失敗する。当該トークンの使用は Piko／Twitch 両コピー全体でこの1件のみ。本人の承認済み（2026-11-28）。Piko 本家が patcher 2.4 以降へ適応したら（本家コードがそのままコンパイルできるようになったら）撤去する（トークンが消えるとアサートでビルドが止まるので検出できる）。
- ビルドツリーへコピーした X 側の `patches-list.json`（本家自身の古いもの）を削除する（このビルドで生成した一覧だけを成果物にするため）。
- 生成された `patches-list.json` の X 分の並びを、本家 piko-newx の公開リストの順序に並べ替える（Morphe Gradle プラグインは名前順で出力するため、そのままだと公開アセットの並びが本家と異なる。パッチャーは実行時に名前順でソートするので動作には無関係で、見た目を本家に合わせるだけの適応。並べ替えは `build_combined.py` の `reorder_patches_list`）。
- `extensions/twitch/build.gradle.kts` から、プラグイン 2.0.0 系の `extension { name = ... }` ブロックを取り除く（1.3.4 系はモジュールパスから同じ名前 `extensions/twitch.mpe` を導出するため）。
- `extensions/proguard-rules.pro` に `-keep class dev.twitchpatches.**` を追加する（本家の keep 対象は `app.morphe.**` 等のみで、Twitch 拡張のクラス名参照を守るため）。KakaoTalk 拡張（`app.revanced.extension.kakaotalk.**`）は本家の keep 対象 `app.revanced.**` に含まれるため追加は不要。
- KakaoTalk 側の注入に伴う適応（いずれもビルドツリー内のみ。詳細は `build_combined.py` の `inject_kakao_sources` と各適応関数のコメント）:
  - KakaoTalk パッチが import する `patches/shared/`・`patches/all/` のファイル5件だけを注入する（`_KAKAO_SHARED_FILES`）。本家が同梱する `app/morphe/patches/**` のライブラリソースは注入せず、ホスト側の Morphe ライブラリで代替する（X 側と同じ解決方法）。
  - `kakaotalk/shared/Resources.kt` のロケール一覧に `AppLocale("ja-rJP", "ja")` を追加する。本家は対象ロケールを既定＋韓国語に絞っているため、そのままだと日本語リソースがアプリへマージされない。
  - `extensions/kakaotalk/build.gradle.kts` に namespace（`app.revanced.extension.kakaotalk`）を明記し、`compileOnly(libs.morphe.extensions.library)` を追加する（本家では共有ライブラリの `api` 公開で見えていたものが、ホストの共有ライブラリでは `implementation` のため）。
  - 本家の共有ライブラリがソースで持つ Morphe 設定 UI クラス（`app.morphe.extension.shared.settings.preference.*`、11ファイル）と、本家 v1.6.0 で追加された `app.morphe.extension.shared.settings.DebugSettings`（1ファイル）を、ビルドツリーの `extensions/shared/library` の同じパッケージへ追加する（ホストの共有ライブラリには無く、KakaoTalk 拡張のコンパイルに必要。本家と同じく `extensions/shared.mpe` に dex される）。
  - ビルドツリーの `gradle/libs.versions.toml` に、KakaoTalk 拡張が必要なカタログ別名（okhttp、retrofit、netty-all、hiddenapibypass、exifinterface）を本家のバージョン・座標で追加する。
  - `settings` リソースルートからは DC Inside 用の2ファイルを除く（KakaoTalk のパッチは参照しない）。
  - 旧適応（「Disable SDK Tracker」パッチを、ビルドツリー内だけで v1.5.0 の形＝共有ファクトリ `replaceStringPatch(...)` を `dependsOn` する形へ書き換える）は、追加した 2026-11-28 のうちに撤去した。統合ビルドの Patcher を 2.6.0 へ引き上げたことで、本家 v1.6.0 の `replaceStrings` API がそのまま使えるようになったため（上記のパッチャー固定を参照）。本家が v1.6.0 で削除した共有ファイル `ReplaceStringPatch.kt` も、コピー（`sources/kakao/`）と `_KAKAO_SHARED_FILES` から削除して本家に合わせた。
  - 旧適応（KakaoTalk 拡張 `SettingsActivity` の `BaseSettings.DEBUG` バインド除去）は撤去した。本家 v1.6.0 が新しい拡張ライブラリへ適応し、当該バインドを `bindDebugLevelPreference` へ置き換えたため不要になった（アサートが検出した時点で撤去する、という旧適応の想定どおりの終了）。
- `patches/build.gradle.kts` の `about` ブロック（バンドル名・説明・配布元・作者・ライセンス）を、このプロジェクトの値に書き換える。
- バージョンは `gradle.properties` の `version` を、このリポジトリのリリースバージョンに設定する。

## リリースとバージョニング

- バージョニングは **このバンドル独自のセマンティックバージョニング**（`vX.Y.Z`）で、上流のバージョンとは連動しません。初回は v1.0.0 です。
  - 上流のどちらかの更新取り込みや翻訳の追加・修正: 内容に応じて patch / minor を上げます。
  - 収録パッチの大きな追加・削除や対応アプリの変更: minor（互換性が壊れる場合は major）を上げます。
- リリース手順:
  1. バージョンを決め、`main` の対象コミットにタグ `vX.Y.Z` を付けて push します（または Actions の Release ワークフローを手動実行し、`publish_release` を有効にします）。
  2. CI が `build_combined.py` で単一バンドルをビルドし、`scripts/verify_bundle.py` で3パッチセットの収録と日本語化を検証してから、GitHub Release に `patches-<X.Y.Z>.mpp` と `patches-list.json` を公開します。`patches-list.json` が生成されなかった場合は CI が失敗し、リリースされません。
  3. CI が `patches-bundle.json`（最新リリースのメタデータ）を `main` にコミットします。
- リリースノートには今回の変更内容（特に不具合修正と、上流取り込み・翻訳の追加分）を記載します。

## 本家が公式に日本語対応した場合

- どちらかの本家が対象部分の公式な日本語訳を提供し始めたら、その側の日本語化は役目を終えます。その時点でユーザーに知らせ、その側の追従方法の見直し（コピーの廃止）を検討します。
