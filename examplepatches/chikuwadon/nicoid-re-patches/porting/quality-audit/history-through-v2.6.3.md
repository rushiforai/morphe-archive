> Historical files no longer in the active checkout: see [preserved archive index and reproducibility](../history/README.md).

# 版別の参照と検証記録（v2.6.3 時点の旧入口から移管）

歴史的な候補、失敗、承認は、新しい候補の公開許可・実機試験・CI 合格を意味しない。下記の「現在」「最新」「未完了」は記録当時を指す。旧公開物を変更しない。

## v2.4.6 / v2.4.7 の経緯

v2.4.7 の実機合格済み MPP は Actions run 49057099610 の候補で、SHA-256 は `96f89107d39b5e6079e0d9f2770ce312acfb8499a1e4c076f96a0fe229a2360f`。Android 17 / Morphe 2.11.0 で説明文表示とパッチ適用・署名を確認した。同一バージョン配信で残った旧キャッシュに対処するため、新しいバージョンおよび URL で配信する。

- v2.4.6 の旧公開物は実機パッチ適用失敗のため公開ページ削除済み。修正版は Android 17 実機で適用合格済み。旧タグの更新は同一 main SHA の verify-main、verify-release-mpp、CodeQL 成功後に限定する。再公開候補は dev.10 の監査済み生成経路から正式版番号で構築し、実機合格した同一 MPP の SHA-256 を固定する。Gradle 再構築物への差し替えは禁止。再公開前に正式版生成経路と承認済み16項目の一致を確認する。

2026-12-13 に v2.4.6 を正式公開済み。基準候補は実機動作確認済みの v2.4.6-dev.10（dev HEAD `0efea35ed0aae607391ec809de11a69d964f221d`）。公開タグ `v2.4.6` は main commit `db64f25676c4512b3a6adffd6cfd7f924f766ed4`、MPP `patches-2.4.6.mpp` の SHA-256 は `0948192ace0d5dc61dd96418ef1595b507644ba09e07153464c5ed9658b2eb75`。Release Actions run `49049906351`、main の verify-main / verify-release-mpp / CodeQL はすべて成功。公開後の dev 同期は履歴分岐により自動 fast-forward が停止したため、履歴を書き換えず通常のマージで統合する。次回リリースでは同一 main SHA の必須検証、固定 MPP、公開タグ・資産ハッシュを個別に照合する。

## v2.3.0〜v2.6.1 の版別入力

| 対象 | 最初に確認する正本・入口 |
| --- | --- |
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

- v2.4.5 の公開仕様：ニコ生の低遅延・自動追いつきは初期 ON、横画面分割調整ハンドルの表示設定、ニコ生小窓の角丸、再開位置がない場合の低遅延設定、設定重複解消、分割画面復帰時のアンビエント描画を維持する。詳細は対象版 CHANGELOG と実装を参照する。

## 固定入力・引き継ぎの旧記録

- v2.4.0 は承認済み RC の固定ハッシュによる昇格。v2.4.5 は prepare スクリプトが固定入力 MPP の SHA-256、版番号、構造、release contract を検証する。v2.4.6 は監査済みの実機合格 MPP を昇格し、`RUNNER_TEMP` のロックで公開物とのバイト一致を検査する。固定 MPP の検証だけで現行ソースからの再構築成功を断定しない。artifact 消失時は承認・検証を迂回せず、対象版の固定入力と手順を確認する。

- 最新基準の確認事項：v2.4.5 の公開 Release 資産と CI、dev.4 の Morphe Manager 2.11.0 / Patcher 2.9.0 での再適用と設定画面の表示確認。Cast は検出・接続・再生を別々に検証する。semantic-release 26 は互換性資料に従い、未承認候補を有効化しない。公開残件は最新 Issue 一覧と対象版の実装・検証を照合する。

## 診断・CI の旧測定

- 診断補助は `porting/quality-audit/compact_log.py`、`diagnostic_cache.py`（同一プロセス内のみ）、`ci_summary.py`（完全なコミット SHA を指定）を使用できる。抽出結果は原文・必須検証の代替ではない。CI 集約は返された run の状態のみを示し、必須チェックの網羅性を保証しない。`device_metrics.py patch --diagnostics` で性能測定と診断を一括出力できる。診断なしの測定・失敗判定は維持する。`python3 -m unittest discover -s porting/quality-audit -p test_diagnostics.py` で回帰検証する。コミット d63e70f670859cf6ae3f1394d6b8e9425aa46792 の CodeQL と Private patch build は成功（run 48837113375 / 48837113365、10 job 成功、2 job skipped）。診断キャッシュは標準16件のLRU、ログの異なる診断キーは標準10,000件まで保持し、超過時は正確な種類数を null として下限値・未追跡行数を明示する。コミット c7ba6c646129ef91e1a293ab392dd8b0d35249b2 の Private patch build (48928510796) と CodeQL (48928510808) は成功。既存CI内で診断回帰テスト5件が0.381秒で全件成功したことをジョブログで確認済み。CLI の実環境検証、重複削減の最終監査、比較測定は未完了。

- 診断比較測定: コミット 34855a9a6f1d74bddacdf3ae8febbb49f1fad4e5 の run 49088952984 で回帰7件成功、合成入力1,000,000 bytes、JSON 584 bytes、中央値107.749→111.775 ms、Pythonピーク2,133,815→2,002,191 bytes。結果同一。速度改善は未確認、CI全体は cancelled のため合格扱いしない。
