# 2026-12-04 クラッシュログ整理・修正

## 修正

- NativeNgStore.update(before, null)を削除操作として使用すると、191標準NGWord.c(Item, Item)はnullをリストに挿入・置換する。ﾜｯﾁｮｲ期限切れ削除は有効項目を保持した全体保存へ変更。
- 既存nullを含むNGリストは反射snapshotで除外。標準NGWordのIterator.next→Item cast後にもnullなら同じループのhasNextへ戻るガードを追加。valid NGの条件・フラグは維持。
- GifAutoFetchのWeakHashMapはsize確認後にGCで空になり得る。iterator.hasNext確認→next→removeへ変更。
- 投稿後本文消去は終了済みeditorでも送信本文と同じなら実行。cc/net/orgのエッヂホストに対応。送信中の別本文は保持。

## 確認

- :patches:buildAndroid (Lint/R8)成功。
- 191/226/242へ同一MPP適用・署名照合成功。
- VerifyNgNullGuardsで実生成APKのNGループのガード、元レジスター、hasNext分岐先を確認。191/226=各5、242=1。242の標準ループ構造は旧版と異なる。
- 実機はADB未接続。ユーザーは今回、接続前のプレリリースを指定。Frida/起動/画面操作は今回未実施。検証済みと扱わない。

## シート整理

元シートから修正済みシートへArchiveSearchScreenのClassCastException 1件と1.54.0-dev.1のVerifyError 38件を移動。コピー前後の38件のクリップボードTSVは完全一致を確認。元ログはbuild/crash-triage-20261204/sheet-snapshot.jsonにローカル保存（Git対象外）。

未特定ANR・標準画面のクラッシュは修正済み扱いにしない。MEGA BadToken、242 Cookie初期化、detach対策は1.58.0-dev.1で対策実装済みだが実機確認待ち。

## 追加調査・次候補

- 191のCookieManager初期化にも242と同じ割込回避を適用。226は元クラス未照合のため変更しない。
- タブアダプターのdisposeで標準側が解除済みのObserverを再解除する例外を処理。
- HaiagaruDialogの終了済みActivity表示を停止し、show直前のウィンドウトークン失効も処理。
- 242のKotlin RegexコンストラクターのPatternを128件・各4096文字まで共有。Matcherは共有しない。元flags・構文エラー・置換結果をホストで確認。
- 242のAsyncListDiffer相当処理は比較前の入力をArrayListへ複製。別処理が元リストをclearして範囲外アクセスする経路を防ぐ。
- 242のResListFragment coroutineはViewが破棄済みならUnitで終了。既存v0（coroutine suspended比較用）は保持。
- 242のRoidonListFragment.b(boolean)はdetach済みならUI更新しない。元先頭定義前のv0だけ使用。

## 未解決を成功扱いにしない項目

JavaスタックのないANR（元行3/6/52–54）、242の標準DB行mapperのNULL（59）、板設定の不明定義ID（70）、標準画像ビューア（72）、191 provider不整合（10）、242のPostData URL欠落（57）は追加資料・再現が必要。OS detachログは既存対策後の再発（91）があり、原因確定していない。Synthetic行4/5は障害ではない。

## 再照合

- 元行55/56：MobileMediaPolicy.wifiのBinder連発。1dc94492 / 1.54.0-dev.6以降で修正済み。docs/mobile-media-policy-performance-20261125.mdの実機3版各100000判定・Binder0回を照合し修正済みへ移動。
- 元行13：メモのBackDispatcherOwner欠落。3698fa73 / 1.53.0でnull guard導入済み。コード照合済み（今回再現なし）として移動。
- 元行72：画像Viewer NPEの行51165はViewModelではなくVN10.f(VN10)の画面binding dの非null assertion。画像完了callback b(zzbfo, boolean)の行1157から呼ばれる。binding破棄後はcallbackの画面更新だけを停止する追加修正。
- 修正済み代表8件、残り37件（合成試験2件を含む）、重複削除46件。91=8+37+46。

## 画像拡大と投稿後の復帰の追加確認

- Android 16エミュレーターの隔離242でローカル画像を開き、ダブルタップ拡大を確認。報告スタックと同じ画像取得完了メソッドをFridaで呼び、ビューアのbindingが有効な場合とnullの場合の両方で例外なく復帰することを確認した。null状態はFridaで作り、試験後に元に戻した。
- 5ch・PINKの投稿開始と成功をFridaで模擬。設定ONでは成功前に投稿画面を背面へ移すフラグが立たず、成功通知で元のスレの更新が予約される。重複成功通知は更新予約を増やさず、設定OFFでは追加の更新予約は入らない。公開スレへの送信と実通信での再読み込みは未確認。
- 診断結果と画像拡大のスクリーンショットは `build/crash-triage-20261204` に保存。上記エミュレーター確認に伴う新規クラッシュなし。
