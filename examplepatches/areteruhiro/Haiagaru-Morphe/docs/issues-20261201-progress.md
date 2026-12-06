# 2026-12-01 修正作業

## 実装済み・検証中

- 過去ログHTMLのソース整形改行をDAT改行と区別。jsoup prettyPrintも無効化。ArchiveConversionTest 20項目成功（明示BR連続を保持）。
- MEGAエラーのダイアログは終了/破棄済みActivityには表示せず、BadTokenの競合も捕捉。
- メディア先行取得停止：一覧画像、GIF静止画生成、動画フレーム生成、巡回画像保存。標準画像のタップ取得は維持。
- 期限キャッシュ削除：初期OFF、1/3/7/30日。アプリ起動/画面再開時に1時間間隔。対象は明示したHaiagaruキャッシュと外部2chMate/mediaのみ。DAT/設定/メモ/Download対象外。
- 242アーカイブ検索：検索中に子フォルダのネイティブモデルを展開。現在の一覧を変更せず、標準のタイトル/名前フィルターへ渡す。適用確認未完了、226のbinding未完了。

## 残作業

- アーカイブ226/242のスクロール巻戻り原因確定・修正。
- 226の子フォルダ検索。
- WebView起動割込・OS画面切替クラッシュを既存修正/原APKと照合。
- 追加メディアの保存制御の対象を見直し、機能説明と実挙動を一致させる。
- 実機Frida。ADBに端末がない（接続依頼済み）。
- 最終全体ビルド/3版適用/検証後に公式リリース。現時点では公開しない。

## 追加検証

- 226の検索coroutineは `o.getDynamicShowType$IconCompatParcelizer`、native folderは `o.AndroidLogHandler`。元APKのDEX参照から確認し、共通expandへ接続。
- ArchiveRecursiveSearchの実ソースをホストJVMで実行。子/孫フォルダDAT、重複なし、空検索と検索OFF時は同一source、元のsource件数保持の検証成功（build/archive-recursive-host）。
- 先行全体ビルドはBUILD SUCCESSFUL 3m23s。226接続追加後の最終ビルド/適用は未実施。
- ADBは引き続き端末0台。実機確認待ち以外の静的解析は継続可能。

- 先行取得停止は巡回画像保存にも接続。設定名を「Haiagaruのメディア先行取得・プレビュー生成を停止」として、未対応のカードキャッシュまで停止すると誤認させない表現へ修正。
- 自動削除は同時実行をAtomicBooleanで抑止。アプリ内の新規設定値はバックアップvalidationへ登録済み。
- 226/242適用用スクリプト build/apply-issues-candidate.py を準備。実機インストールは行わず、署名/パッチ結果を確認する候補作成。

## クラッシュ対策追加

- ResponseNoteIndicatorはdetachコールバックから親レイヤーを同期削除していた。AndroidのViewGroup配列走査中の削除を避け、非表示化→次のメインループで除去へ変更。実機の同一症状の原因確定ではなく、ログと整合する不正な解除経路の修正。
- 242標準のCloudflare CookieインターセプタgetScoreBarはコンストラクタでCookieManager初期化。巡回Workerの割込でChromium初期化が失敗する記録を確認。初期化をメインスレッドへ渡し、待機中の割込フラグは終了後に復元するWebCookieAccessを追加。Cookie/認証内容は変更しない。未検証。

- アーカイブのComposeリストに渡すLazyListStateがnull/defaultで、再生成されたコンテンツに状態が属していた。226/242にViewModelスコープのnative LazyListStateを渡す案を実装。default引数maskのstateビットも解除。表示中のViewModel間で共有せず、WeakHashMapで寿命を限定。適用/動作検証前。

## 自動削除の境界検証

ホストで期限前ファイル・新規ファイル・ルート外を指すシンボリックリンクを検証。canonical文字列比較だけではWindows上のリンク先を辿るケースがあり、Android実装はOs.lstat/S_ISLNKでリンクを除外するよう修正。ホストの同等の明示リンク判定で、期限切れだけ削除、新規保持、外部リンク先保持が成功。実Android Os判定は実機確認待ち。

- 新設定をUpdateHistoryの操作可能オプション一覧へ追加。先行取得停止の変更時にGIF/一覧画像を再評価。
- ArchiveScrollState生成失敗時は標準default-state引数をそのまま使用するfallbackを追加（default maskは生成成功時だけ解除）。
- 再検証：子フォルダ検索のhost test成功。自動削除のhost boundary成功。最新変更を含む候補MPPビルド中（build/issues-safe-candidate-build.log）。
