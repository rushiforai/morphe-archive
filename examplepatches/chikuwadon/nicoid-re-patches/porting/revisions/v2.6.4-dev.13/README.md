# v2.6.4-dev.13 — 動画情報の初回表示と連続遷移の再修正

固定dev.12（43ce34bbf3dba7e0ff743b17e21602a9d9388a6d / SHA-256 2f3aab138c9d77179c8b984d13762150c5295ade2b9bf876eb2a7a2157fa463b）を基準とする非公開検証候補。純正nicoid 6.49 / Morphe Patcher 2.9.1対象。正式/dev公開、main、タグ、配信情報は変更しない。

## 前版の残存不具合と修正

dev.12試用後のユーザー録画で、メニューを閉じた後も元一覧上に旧形式の浮動読み込みラベルが残り、次に動画情報本文がほぼ瞬時に現れた。録画上は1.45秒付近の選択、1.62秒付近の閉じ、2.015秒の旧一覧、2.140秒の情報本文、2.147秒付近のタブ復帰を観測した。可変フレーム間隔であり端末の実処理時間を測ったものではない。

dev.12の待機面はbar再構築用host.body、frame/rootの既測定座標、clipがすべて成立することを要求し、失敗時の旧ラベルが既にあれば後続処理で再試行しなかった。実効旧コードと現在の純正AXML/ネイティブ呼び出しを照合し、旧ラベルへ退避する未計測/非表示/別root等の複数条件をfixtureで再現した。ユーザーの実機でどの1条件が発生したかは端末ログがなく未確定である。

- 純正NicoidVideoListActivityの実Fragment root（RelativeLayout）とinline slot（FrameLayout）を、ownerと実親frameの一致・可視/attachで特定する。そこに既存のレイアウトに従うMATCH_PARENTの待機面を局所配置。非計測/一時bar再構築で全体の既測定矩形に依存しない。外側LinearLayoutや動画Surfaceの付替え、旧Viewの強制変更を行わない。
- 初回に旧ラベルしか配置できない条件では、同じ要求の次の正当な呼び出しで実ownerを再確認して正しい待機面へ更新する。旧content子のみアクセシビリティを抑制・復元する。後置mini/player、タブバー/toolbarを奪わない。
- 実情報本文が正しく取り付けられ、この待機面を実際に描画した場合に限り、同じラベルを実情報Viewの描画専用Overlayへ短く引き継ぎ、85%→0の透明度遷移（標準120ms）を行う。既存本文のレイアウト完了を一度のpreDrawで確認し、実情報の操作や通信をフェード終了まで遅延させない。アニメ無効、省電力、タッチ探索、secure、動的media/View不明、取消/父View変更、owner/route/selectedの差替え、画面離脱・例外で停止/即時解除。既存入口モーションを二重実行しない。
- ガラス採取元と既存安全条件を保持する。フェードなしの既存表示/復元は変えない。Overlayの完遂/解除後、一致する現在owner/実情報rootでタブバーの既存Glass dirty通知を1回行う。画素のコピー、毎フレームBitmap生成、実Surfaceの再作成を行わない。
- 既存機能、丸型直線シーク、12画面のLRUと最大64論理タブ、認証/TTL/手動更新、warm復元、再生継続、前版のニコレポ/設定/プレイリストと予測Back、既存自転車ランを維持する。変更範囲はInfoPending312/VideoTabInlineController248/版表示の3既存型、追加型なし。前版で導入した依存関係監査を維持。

詳細は [identity/README.md](identity/README.md) と独立QAに記載する。既存の安全条件を満たさない特殊rootには旧来の安全な表示を使用する。すべての端末、すべての状態で待機面が表示されると断定しない。タブバーの録画上の瞬間的変化も、位置/高さそのものを強制変更せず実機再確認対象とする。

## 検証手順

```sh
n=porting/revisions/v2.6.4-dev.13
python3 -B "$n/reproduce.py" --cache "$cache" --output "$mpp"
python3 -B .github/scripts/verify_android_mpp.py "$mpp" 2.6.4-dev.13
python3 -B "$n/qa/verify.py" "$cache/verified-2.6.4-dev.12.mpp" "$mpp" --cache "$cache" --applied "$before" "$after"
```

容量は [metrics.json](metrics.json)、最終MPP SHA-256は [candidate.sha256](candidate.sha256)。同じ純正6.49/2CPU/Patcher 2.9.1での結果を比較する。CIは完全コミットSHAで判定する。検証のみで公開物に原本APK・適用APK・署名鍵を含めない。

実機で同じ検索一覧/メニュー→動画情報を初回/warm、Wi-Fi/モバイル、連打/取消/別タブ、アプリ再起動、ガラスON/OFF/上下配置、ミニプレイヤー、アニメ倍率標準/0、横画面/Fold等で確認する。特に①メニュー閉じから最初の待機/本文までに古い一覧が露出しないか②本文への切替が滑らかで同期するか③タブバーがずれ/瞬間消失しないか④Glass、実再生/音声・コメント、手動更新、旧操作に退行がないか。実機の表示時間・FPS・Jank、CPU/GPU、音声/Surface、各端末の描画結果はまだ未測定である。
