# 開発開始時の参照順序（必読）

- 対象は nicoid v6.49 用 Morphe パッチ。最初に対象ブランチの HEAD、作業ツリー、`gradle.properties` の version を確認する。通常の開発は dev、正式版の確認は main / 対象タグを使用する。古いローカルコピーやチャットの版番号を信用しない。
- 常設ブランチは main / dev のみとする。Skills の管理・上流同期は dev に一本化し、専用常設ブランチは設けない。一時ブランチ（work/*、audit/*、release/* 等）は統合・必要な検証完了後、未統合差分、未完了 PR、CI/workflow・固定ビルド入力からの参照、他の作業者や Dot の使用状況を確認してから削除する。判断不能な場合は保持する。main / dev、タグ、公開資産、過去版再現用入力は削除しない。マージ済みブランチの自動削除はこれらの条件と保護設定を満たす場合に利用する。
- このファイルを入口とし、現在の状態・下記の参照先・依頼内容から作業範囲を決める。過去の全チャット、CHANGELOG全体、全 revision、全ログは初期入力にしない。未確定事項は該当する Issue、差分、検証記録、直近の会話だけを確認する。
- ソースの正本は対象版のビルドが実際に使用する入力。仕様はユーザーの最新指示、既存の公開仕様、テスト・実装で確認し、相違があれば勝手に仕様を変更せず報告する。古い README にある「検証待ち」は当時の状態であり最新状態ではない。
- まず `git status -sb`、`git log -1 --oneline`、`git diff --stat`、`git ls-files` の対象パス、`git grep -n` の対象識別子を使う。大きなファイルは該当箇所と呼び出し元・関連テストを読む。生成物や ZIP は一覧・ハッシュを先に確認し、必要なメンバーだけ展開する。取得結果を SHA/パスで再利用し、同じ内容を再取得しない（更新・競合・不足時は再確認）。
- 上記は情報探索の初期範囲であり、調査・テストの上限ではない。不具合、セキュリティ、品質監査、リリース、依存関係変更では必要な範囲まで拡大し、回帰検証を省略しない。

v2.4.7 の実機合格済み MPP は Actions run 49057099610 の候補で、SHA-256 は `96f89107d39b5e6079e0d9f2770ce312acfb8499a1e4c076f96a0fe229a2360f`。Android 17 / Morphe 2.11.0 で説明文表示とパッチ適用・署名を確認した。同一バージョン配信で残った旧キャッシュに対処するため、新しいバージョンおよび URL で配信する。

## 現在の開発基準と参照マップ

- v2.4.6 の旧公開物は実機パッチ適用失敗のため公開ページ削除済み。修正版は Android 17 実機で適用合格済み。旧タグの更新は同一 main SHA の verify-main、verify-release-mpp、CodeQL 成功後に限定する。再公開候補は dev.10 の監査済み生成経路から正式版番号で構築し、実機合格した同一 MPP の SHA-256 を固定する。Gradle 再構築物への差し替えは禁止。再公開前に正式版生成経路と承認済み16項目の一致を確認する。

2026-12-13 に v2.4.6 を正式公開済み。基準候補は実機動作確認済みの v2.4.6-dev.10（dev HEAD `0efea35ed0aae607391ec809de11a69d964f221d`）。公開タグ `v2.4.6` は main commit `db64f25676c4512b3a6adffd6cfd7f924f766ed4`、MPP `patches-2.4.6.mpp` の SHA-256 は `0948192ace0d5dc61dd96418ef1595b507644ba09e07153464c5ed9658b2eb75`。Release Actions run `49049906351`、main の verify-main / verify-release-mpp / CodeQL はすべて成功。公開後の dev 同期は履歴分岐により自動 fast-forward が停止したため、履歴を書き換えず通常のマージで統合する。次回リリースでは同一 main SHA の必須検証、固定 MPP、公開タグ・資産ハッシュを個別に照合する。

| 対象 | 最初に確認する正本・入口 |
| --- | --- |
| パッチ適用、互換性、DEX/リソース統合 | `patches/src/main/kotlin/app/nicoid/patches/NicoidModPatch.kt`、同ディレクトリの補助 Kotlin、`patches/src/main/java/app/nicoid/patches/` |
| ビルド、依存関係 | `gradle.properties`、`settings.gradle.kts`、`patches/build.gradle.kts`、`gradle/`、`.github/RELEASE_TOOLCHAIN_COMPATIBILITY.md` |
| 累積実装の基底 | `porting/revisions/v2.3.0-release/README.md` → 同ディレクトリの `gradle/stage.sh`、`tools/stage.py`、固定入力・累積 ZIP |
| v2.4.0 の追加実装・再現 | `porting/revisions/v2.4.0-release/README.md`、`.github/scripts/prepare-v2.4.0-mpp.sh`、`v2.4.0-rc.1` → `v2.3.3-dev.53/build_candidate.sh` → 必要な先行 overlay・テスト |
| v2.4.1-dev の過去の作業・検証 | `porting/revisions/v2.4.1-dev.10/README.md` → `v2.4.1-dev.1` の候補ビルドと回帰テスト |
| v2.4.3～v2.4.4 の変更・検証 | 対象タグ・CHANGELOG・stage/overlay。スワイプシーク、Predictive Back、Cast 検出・再生クラッシュ、横画面分割幅・履歴保持とスクロール復元の回帰を確認 |
| v2.4.5 の現行配布経路 | `.github/scripts/prepare-v2.4.5-mpp.sh` → `porting/revisions/v2.4.5-release/inputs/patches-2.4.5.mpp` と版固有の検証。固定 MPP の検証とソースからの再構築を区別する |
| v2.4.6 の正式版候補 | `.github/scripts/prepare-v2.4.6-mpp.sh` → `.github/scripts/stage-v2.4.6-mpp.sh` → `.github/scripts/verify-v2.4.6-prepared-release.py`。実機合格済み MPP を固定ハッシュで検証し、一度限りの再公開ワークフローで公開する |
| v2.6.1 の正式版候補 | `porting/revisions/v2.6.1-release/README.md` → v2.6.0 の固定 MPP と dev.18 までの累積実効差分から再構築。版表示以外の同一性と同一 main SHA の必須 CI を確認した後に手動公開する |
| v2.6.0 の正式版候補 | `porting/revisions/v2.6.0-release/README.md` → v2.5.6 の固定 MPP と dev.46 までの累積実効差分から再構築。実機合格済み dev.46 と版表示以外の同一性を確認し、同一 main SHA の必須 CI 後に手動公開する |
| v2.5.3 の正式版候補 | `porting/revisions/v2.5.3-release/README.md` → v2.5.2 の固定 MPP と累積差分から再構築し、同一 main SHA の必須 CI 後に専用の手動公開処理を使用 |
| v2.5.2 の正式版候補 | `porting/revisions/v2.5.2-release/README.md` → v2.5.1 の固定MPPにソース差分を適用して正式版を再構築 |
| v2.5.1-dev.3 のキャッシュ修正 | `porting/revisions/v2.5.1-dev.3/README.md` → dev.2 の固定 MPP に一覧通信とサムネイル読み込みの修正を適用 |
| v2.5.1-dev.2 のミニプレイヤー終了 | `porting/revisions/v2.5.1-dev.2/README.md` → dev.1 を基に終了処理中のバックグラウンド再生バー表示を抑制 |
| v2.5.1-dev.1 の動画タブジェスチャー | `porting/revisions/v2.5.1-dev.1/README.md` → v2.5.0 の固定 MPP を基に動画領域のシークとタブ切り替えの競合を修正 |
| v2.5.0 の正式版候補 | `porting/revisions/v2.5.0-release/README.md` → 旧公開 MPP から固定候補を復元し、同一 main SHA の必須 CI 後に専用の手動公開処理を使用 |
| v2.5.0-rc.1 の検証候補 | `porting/revisions/v2.5.0-rc.1/README.md` → dev.11 を基にする累積 overlay と固定 MPP の照合。Patcher 2.8.2 / 2.9.0 適用済み。RC 固有の実機確認後に正式版準備へ進む |
| v2.4.8-dev.11 の動画タブ | `porting/revisions/v2.4.8-dev.11/README.md` → 固定 v2.4.7 を基準に差分を組み立てる `build.py`。Morphe Patcher 2.8.2 / 2.9.0 で適用を確認、実機検証は未実施。正式版のビルド・公開経路とは分離する |
| v2.4.6-dev.9～dev.10 | 各 revision README → `build.py`、`check_ui.py`。設定・言語・動画メニューとバックアップ互換性を維持し、dev.10 はログインとニコニ広告の WebView を強化。dev.9 と dev.4 の適用時警告解消は Android 17 実機確認済み。dev.10 は Morphe 適用、ログイン・ログアウト、セッション維持、ニコニ広告の実機動作確認済み。Cast とコメント FPS・ライブ遅延・消費電力の定量測定は別途扱う |
| 再生、コメント、一覧、UI、通信 | 対象版の stage/overlay とパッチの呼び出し経路を追い、最後に適用される実装を特定。例：v2.3.3-dev.24 は一覧復元、dev.38/40 は Back、dev.45 は品質監査、dev.52 は描画、dev.53 は最終調整の入口 |
| 検証 | `porting/tests/`、対象 revision のテスト、`.github/scripts/verify_android_mpp.py`、`verify_runtime_inventory.py`、対象版の release contract、`.github/workflows/` |
| 公開仕様・変更履歴 | README の関連節、対象版の `.github/release-notes/`、CHANGELOG の対象版、関連 Issue |
| セキュリティ・リリース | `.github/ACTIONS_SECURITY.md`、`.github/DEPENDENCY_SECURITY.md`、`.github/RELEASE_TOOLCHAIN_COMPATIBILITY.md`、`.releaserc`、対象 workflow |

- v2.4.5 の公開仕様：ニコ生の低遅延・自動追いつきは初期 ON、横画面分割調整ハンドルの表示設定、ニコ生小窓の角丸、再開位置がない場合の低遅延設定、設定重複解消、分割画面復帰時のアンビエント描画を維持する。詳細は対象版 CHANGELOG と実装を参照する。

## ビルド入力と履歴の区別

- 現行 Gradle は累積ペイロード経路を使用する。ベース→順序付き overlay→DEX/リソース→MPP→対象 APK へのパッチ適用→実機確認を区別する。元 APK やテスト用 stub、JVM メタデータ JAR は配布 MPP と同一ではない。
- v2.4.0 は承認済み RC の固定ハッシュによる昇格。v2.4.5 は prepare スクリプトが固定入力 MPP の SHA-256、版番号、構造、release contract を検証する。v2.4.6 は監査済みの実機合格 MPP を昇格し、`RUNNER_TEMP` のロックで公開物とのバイト一致を検査する。固定 MPP の検証だけで現行ソースからの再構築成功を断定しない。artifact 消失時は承認・検証を迂回せず、対象版の固定入力と手順を確認する。
- `porting/revisions/` は履歴専用ではない。旧版名でも累積入力、復元用の固定資材、recovery Gradle、回帰テスト、再現性の基礎を含む。版名・重複・古さだけで削除・移動・検索対象から永久除外しない。現在のビルドで使用しないと確認しても、過去版再現用に維持する。
- `porting/original-to-mod.patch`、古い Java/Smali スナップショット、`porting/quality-audit/README.md` 等は起点または当時の資料。参照先が現在の出力に結び付くかは対象版の設定で確認する。ファイル名が同じでも最終 overlay を確認する。

## 状態管理と引き継ぎ

- 状態は既存の対象 revision README、関連 Issue、ツール互換性資料、CI と Git 履歴で管理する。この入口には最新基準・参照マップ・重要な未解決条件だけを残し、変更のたびに該当行を置換する。履歴一覧やログ全文を追記しない（目安はこの入口全体で 120 行以内、必要な規則は削らない）。
- 最新基準の確認事項：v2.4.5 の公開 Release 資産と CI、dev.4 の Morphe Manager 2.11.0 / Patcher 2.9.0 での再適用と設定画面の表示確認。Cast は検出・接続・再生を別々に検証する。semantic-release 26 は互換性資料に従い、未承認候補を有効化しない。公開残件は最新 Issue 一覧と対象版の実装・検証を照合する。
- 作業終了時は変更した仕様・実装の正本、対象版/コミット、実行した検証と結果、未実施の検証、残件と次の作業を既存資料へ反映する。公開資料に記載できない内部情報は公開リポジトリ外で管理する。CI・静的検証・実機結果を混同しない。
- 新規チャットではこの入口と現在の HEAD を確認し、引き継ぐ作業に関連した資料だけ追加で読む。根拠が不足する場合は必要な範囲の旧記録を参照する。

## 開発・解析・検証の効率化

- 独立した改修は候補版にまとめ、個別の静的検証と統合回帰検証を維持する。DEX/ABI、署名、通信、再生、永続化等の高リスク変更は必要に応じて分離する。承認済み範囲の作業は不要な中間確認で止めない。
- API・ログ・検索結果は取得側で必要な項目に絞る。件数、対象 SHA、成否、異常分類、代表箇所を優先し、失敗時は関連する文脈を追加取得する。全件の機械解析を維持し、未分類の異常・解析失敗・出力省略を明示する。
- 診断補助は `porting/quality-audit/compact_log.py`、`diagnostic_cache.py`（同一プロセス内のみ）、`ci_summary.py`（完全なコミット SHA を指定）を使用できる。抽出結果は原文・必須検証の代替ではない。CI 集約は返された run の状態のみを示し、必須チェックの網羅性を保証しない。`device_metrics.py patch --diagnostics` で性能測定と診断を一括出力できる。診断なしの測定・失敗判定は維持する。`python3 -m unittest discover -s porting/quality-audit -p test_diagnostics.py` で回帰検証する。コミット d63e70f670859cf6ae3f1394d6b8e9425aa46792 の CodeQL と Private patch build は成功（run 48837113375 / 48837113365、10 job 成功、2 job skipped）。診断キャッシュは標準16件のLRU、ログの異なる診断キーは標準10,000件まで保持し、超過時は正確な種類数を null として下限値・未追跡行数を明示する。コミット c7ba6c646129ef91e1a293ab392dd8b0d35249b2 の Private patch build (48928510796) と CodeQL (48928510808) は成功。既存CI内で診断回帰テスト5件が0.381秒で全件成功したことをジョブログで確認済み。CLI の実環境検証、重複削減の最終監査、比較測定は未完了。
- 定型検証は既存スクリプトを優先する。結果の再利用は入力ハッシュ、対象 SHA、ツール版、検証条件が一致する場合に限る。最終候補の必須検証は実行する。新規検証は既存の入口に統合し、失敗時の終了コードを維持する。
- CI は対象 SHA と run ID を固定し、実行中の全ログを繰り返し取得しない。成功時は結論と成果物の整合性、失敗時は失敗ジョブと関連ログを確認する。未完了を成功と扱わず、必須チェック・セキュリティ検証・リリース条件を削減しない。
- 作業報告は対象版、変更点、検証結果、未実施項目、残件、成果物リンクに絞る。既知の仕様や過去の報告を再掲しない。公開文面の既存規則は維持する。

# UI変更時のテーマ適用

- 新規画面・ダイアログ・表示部品を追加する場合は、まず `porting/original-to-mod.patch` の `MyThemeMaterialYou`、`DynamicTheme.apply` と `DynamicTheme` の既存補助メソッドを確認する。
- Activity は既存の `DynamicTheme.apply` の適用タイミングを維持する。Material You 設定がオンかつ Android 12 以降の場合、`res/values-v31/styles.xml` と `res/values-night-v31/styles.xml` のテーマ色を利用する。
- コードで生成する進捗表示やアイコンには、生成した View の Context の Theme から `colorAccent` (0x7f03005e) を解決し、その色を明示的に適用する。固定色・システム既定色に任せない。設定がオフのときは従来テーマの同じ属性を使う。`porting/pull-refresh.patch` の `SwipeRefreshLayout.setColorSchemeColors` が実例。
- 新規 UI は Material You のオン・オフ、および明暗の双方で色とコントラストを確認する。

- ダイアログは `UiDialogs.builder(context)` で生成し、ポップアップには `UiTheme191.context(context)` を使う。独自入力部品は `nicoid-managed-input` として既定の下線・余白の上書きを避ける。
- ダイアログ・入力フォーム・操作一覧は `UiDialogs` の共通配色を使う。標準テーマ由来の紫・ピンク・マゼンタ色を入力文字・ヒント・下線・カーソル・ボタン・スライダーに残さず、実際の Activity のテーマ色を適用する。

# 設定画面の標準表示

- 設定値は説明文と同じテキスト欄の先頭に Medium（500）で置き、説明文は Regular（400）とする。両方あるときは控えめな「 │ 」で区切る。説明文のみの項目は通常の要約欄を使う。
- 表示する設定値には既存テーマのアクセントカラーを一律に使う。チェックボックスは従来のチェック状態とテーマの配色を使う。保存先行は「保存先:」と補足文の配色を維持し、保存先の値だけにアクセントカラーを使う。
- 設定変更、個別・一括リセット、テーマ切替、設定階層の切替で共通処理を再評価する。既存のサイズ、余白、行間、操作と読み上げを維持し、自然な折り返しを許容する。
- 設定項目の追加・変更、新しい設定画面、画面再構成では `SettingsValueStyle246` と共通バインドを使う。表示データを共通処理へ渡し、独自の配色や装飾を追加しない。実際に組み込まれる DEX の `check_ui.py` と明暗・リセットの実機確認を維持する。

- 「言語」は全般の末尾に置く。設定項目の移動や廃止では表示階層と保存キーを分離し、実際の型、既存値、変更時の再構築、バックアップの出力と新旧の復元を確認する。表示を廃止した旧 `player_lang` はバックアップ互換のため保持する。

# 更新内容の記載

- 承認済みリリースノートの文章・分類・順序は無断で変更しない。公開前に原本・生成本文・CHANGELOG・配信メタデータを照合し、公開後も GitHub Release 本文との一致と版見出しの重複がないことを確認する。Morphe 必須の版見出しと箇条書き書式のみ調整可。差異があれば公開を停止する。

- README は利用方法・機能説明を中心にし、Issue 番号やリンク、バグ修正履歴は記載しない。
- リリース本文と CHANGELOG は英語で記載し、対応した Issue は文末の ` (#xx)` にリンクを付ける。✨ New Features → 🐛 Bug Fixes → 🔧 Improvements の順で、利用者向けの内容のみ、項目末尾に句点を付けず記載する。

# 公開文面

- 非公開の仕掛けについて、README・リリースノート・コミット名・ワークフローの表示名・ログに具体的な内容を書かない。関連する検証の表示名は一般的な表記にする。

# フラットな共通デザイン

- 装飾目的の影・グラデーション・Elevationを追加しない。共通の `FlatUi191` とテーマリソースを使う。
- Z順序、ダイアログ／ポップアップの前面表示、ドラッグ中の状態は維持し、影だけを除去する。動画／サムネイル本来のピクセルや動画上の可読性用の効果は変更しない。
- 動画情報の既存タグ一覧は共通の `NicoidFlatTag` スタイルと明暗の `nicoid_tag_item_*` カラーを使い、項目間だけ4dp空ける。

- 旧UI画像はリソースIDと寸法だけでなく、BitmapFactory・BitmapDrawableキャストなど読み込み側の形式要件を維持する。呼び出し元を変更・検証しない限り、PNGをXMLへ置き換えない。配布MPPの全PNG形式・密度パス・寸法を `VerifyLegacyImageFormats191.py` で確認する。

# 動画リストの共通表示

- 既存Adapterの動画行は `VideoRows191` で表示を整え、画面ごとの同じ日時・文字サイズ・余白処理を追加しない。既存のView ID、タイトルの行数制限、クリックと長押しの経路を維持する。
- 先頭は画面で重要な日時（投稿・登録・視聴）、補助日時は統計情報の下に置く。日時は `yyyy/MM/dd HH:mm` と意味のラベルを使い、不明な投稿日時を登録日時から作らない。
- 取得できる統計は再生・コメント・いいね・マイリストの順。キャッシュ状態、視聴回数、マイリストのメモなどの固有情報を共通化によって削除しない。

- 順位は従来の大きなオーバーレイ表示を維持する。順位用の独立した横幅を確保せず、テキスト列の右端には4dpだけ余白を付ける。

# WebView セキュリティ

- WebView は file / content URL アクセスを無効にし、file URL の同一・異なるオリジンアクセスも無効にする。混在コンテンツを禁止し、API 26 以上では Safe Browsing を有効にする。API レベルごとの呼び出しをガードする。
- TLS 証明書エラーを許可する実装、任意の JavaScript bridge、固定された用途を超える URL 読み込みを追加しない。ログインの JavaScript とサードパーティ Cookie は認証に必要な範囲でのみ維持し、既存の Niconico 認証動作を回帰検証する。

# リリース運用

- 正式版の公開、dev公開、既存リリースの再公開・本文変更は、必ずユーザーから明示的に許可されたときだけ行う。通常のビルド、デバッグ、main/devへの変更を公開許可と解釈しない。
- 公開済みのリリースタグは移動・強制更新・削除しない。既存リリースのMPPやZIP/tar.gzを上書きしない。修正は新しいバージョンとして検証し、承認を得て配布する。
- v1.10.1を再現する場合の実装基準は porting/revisions/v1.10.1 内の復元Smaliソースであり、以前のJavaスナップショットは履歴資料である。現行版は上記の累積経路を使用する。古いJavaだけを編集しても配布ペイロードに反映されないため、ビルド入力の所有関係を必ず確認する。
- 公開済みv1.10.1のソースフォルダーは変更しない。新しい実装は次版用に分離し、差分のビルド・回帰検証を行う。
- main/devは直近の正式版と整合させ、パッチバージョン、patches-list.json、patches-bundle.jsonと生成されたMPPを照合する。
- リリースのActions実行は手動かつ明示的な確認入力を必須とする。通常のpushでは検証のみ行う。
- GitHubのタグ保護・ルールセットは、管理画面で変更制限を有効化する（CIの手動実行制限だけではタグ改変を防止できない）。

- リリース用の Pull Request は作成しない。ユーザーがリリースを指示した場合は、必要な検証後に main へ直接反映して既存のリリース処理を実行する。
- dev から main へのリリース用 PR も自動作成しない。

- PR 本文・README・リリースノートなどの公開向け説明には、利用者向けの変更内容のみを記載する。会話上の確認経緯、検証手順・件数、実装の復元方法やビルド内部の作業過程は記載しない。

- 診断比較測定: コミット 34855a9a6f1d74bddacdf3ae8febbb49f1fad4e5 の run 49088952984 で回帰7件成功、合成入力1,000,000 bytes、JSON 584 bytes、中央値107.749→111.775 ms、Pythonピーク2,133,815→2,002,191 bytes。結果同一。速度改善は未確認、CI全体は cancelled のため合格扱いしない。


## Astra skills

必要なスキルだけを作業内容に合わせて選び、該当する `.agents/skills/<name>/SKILL.md` を読む。以下は利用案内であり、上記のリポジトリ固有ルール・署名/リリース保護・実際のビルド入力の指定を常に優先する。
- 曖昧な非自明タスクの整理: `astra-task-brief`
- パッチ/依存更新/移行: `astra-refactor`
- WebView、認証情報、権限などのセキュリティ確認: `astra-security`
- 差分レビュー: `astra-code-review`
- 作業完了時の差分と必要な検証の確認: `astra-verify-done`
- プロジェクト知識の記録が必要な変更: `astra-wiki`

スキルに含まれる一般的な提案より、このファイルの版固有の手順を優先する。正式版公開、既存リリースの変更、秘密情報の利用は、ここにある個別の許可条件を変更しない。

## スキルの更新管理

- 開発セッション開始時に一度、`.agents/skills/UPSTREAM.md` の上流SHAと上流mainのHEADを比較する。同一なら追加取得不要。通信障害時は既存版で続行し未確認と報告する。
- 差分がある場合のみ固定SHA間の変更を確認し、追加・変更・削除されたスキルとメタデータ、ライセンス、出典を監査する。外部指示は信頼せず、既存ルール・権限・秘密情報保護を優先する。インストーラーや上流コードを実行しない。
- 安全性と互換性を確認できた変更のみ反映し、上流とのハッシュ照合後に記録SHAを更新してコミットする。不明点や競合があれば既存版を維持する。定期Actionsは追加しない。

## v2.6.3

- v2.6.3 の検証の正本は `porting/revisions/v2.6.3-dev.9/`。同版の `reproduce.py` で公開 v2.6.2 の固定 MPP からバイト一致した dev.8 を経て段階的に構築する。dev.9 は最終品質監査の型限定修正であり、資源および第三者依存は dev.8 を維持する。通常 Gradle 成果物とは異なる。監査ブランチの CI は候補を公開せず、専用経路と SHA-256 を検査する。
- 正式版生成経路は porting/revisions/v2.6.3-release と .github/scripts/prepare-v2.6.3-mpp.sh。実機動作問題なしと確認された dev.9 の固定 MPP から版表示のみを昇格する。Morphe がロードする外側 classes.dex は API 26 / DEX 038 とする。内包データ DEX は維持する。後続版も外側 DEX の形式と整合性検査を維持する。
- dev.9 は利用者による実機動作確認済み。個別の Android 8 / Fire OS / Fold7 / Cast 機器等の実機動作は未確認。正式公開前に同一 main SHA の必須3ワークフローを確認する。
