# タブキャッシュの履歴と正本

開発時のgit dev=e2403fc164156961abd4454a97f9026dafe53c51、main=534d5d8a752a1b9699e7c34581ee6106a5fb1ce9。旧履歴のテストを実効dev.8の実装と区別する。

- [fa52bfd6](https://github.com/chikuwadon/nicoid-re-patches/commit/fa52bfd6fbc0e1216bf437c1765007a2f3a57173)：v2.0.1-dev.8の比較verify.pyで基準stage script import pathの変更まで期待式に含める修正であった。
- [593ab926](https://github.com/chikuwadon/nicoid-re-patches/commit/593ab92677bc8cbdab4d5c1494229d2e60510e5d)：同verify.pyの改行表記修正。検証条件として変更前の上限8を12、native reflection arity=3維持、旧SmoothTabRestore204を維持する。
- 同コミットの[README](https://github.com/chikuwadon/nicoid-re-patches/blob/593ab92677bc8cbdab4d5c1494229d2e60510e5d/porting/revisions/v2.0.1-dev.8/README.md)と[ビルダー](https://github.com/chikuwadon/nicoid-re-patches/blob/593ab92677bc8cbdab4d5c1494229d2e60510e5d/porting/revisions/v2.0.1-dev.8/build_mpp.py#L345-L364)のLRU退避ループで、上限を0x8→0xcにし、前段のコンストラクタ引数数3を変更しない設計を確認した。プロセス終了後の起動では現行データを取得し、Fragment/Viewを永続化しない。以前の実機承認は現在のdev.8の互換性を保証しない。
- [v2.5.0-rc.1](../v2.5.0-rc.1/README.md)、[正式版準備](../v2.5.0-release/README.md) は通常/動画情報/関連動画を既存タブ所有者へ統合したdev.43累積仕様。[v2.5.0正式リリースノート](https://github.com/chikuwadon/nicoid-re-patches/blob/e2403fc164156961abd4454a97f9026dafe53c51/.github/release-notes/v2.5.0.md) にはrecent動画タブの再利用・不要reload/autoplay抑制・選択変更時の旧処理取消・popup/mini/background復帰の位置とplay/pause保存・検索キャッシュの件数保持を明記している。再生の再初期化や自動再生を一括で追加しない。

今回確認する対象は画面LRU、HTTPレスポンスmemory/disk、動画再生セッション、サムネイルキャッシュ・静的スワイプpreviewの別々の所有者である。12を無条件のView・Surface/認証済セッション常駐件数に読み替えない。データ領域上限・認証・世代・手動更新・再起動は独立に維持する。実コードの原因、比較測定と採否はnavigation/README.mdおよび統合READMEを正本とする。

実効dev.8の`TabMotion241.readPage251` は壁時計・elapsedRealtime両方のTTL 30秒とdigestを照合するが、前プロセスの時刻の識別が無かった。今回class初期化時のelapsedRealtimeをstatic最終値として保持し、保存ヘッダのelapsed時刻が以前または同値なら、従来のclose/不一致miss経路へ進む。既存ファイルは削除しない、世代/TTL/サイズ/digestを維持、同一プロセスでは現在の安全なdisk結果を利用できる。ディスクの件数は容量制約のため8維持。プロセス起動時に過去ログ/画面を強制消去しない。
