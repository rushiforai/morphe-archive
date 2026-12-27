# 投稿者情報への直接遷移

基準: dev.13 MPP SHA-256 `b38febaa9dec333c40d988fc9caacbcc33336f86f0112c3673d94d762cda5782`。公開・main・タグ変更を含まない。

## 原因
- UploaderMenu277.run は Review181.latest() の直近1動画のみを見る。別動画の投稿者情報は、純正NicoidVideoInfoActivityの起動→動画詳細取得/認証→onDetails→別Activity起動を経る。投稿者そのものを開くためには不要な中継である。既存VideoDetails.DETAILS/Review181.latest のraw JSONにはアカウント世代・TTL付きの公開投稿者DTOという保証がないため、別アカウントの情報を返し得るキャッシュとして無条件再利用しない。

## 実装
- 新規 UploaderResolve314 は、既存 VideoMetadata192.watch(id,NetworkTask) を共有VideoDetailsワーカーで1回使用する。既存実装のguest watch v3_guest/read-only GETであり、認証済みwatch、動画・コメント・配信情報の取得処理やセッションへの新しいアクセスは追加していない。実効client/watch dataのIDを既存DetailData.matchesWatchで照合し、受信video.idの形式も検査する。既存paid判定・制限(reasonCode等)を尊重する。
- channelはch付き/数字の正当なチャネルIDだけを優先し、ownerは正当な数字のuser IDだけ。channel/ownerの型・IDが不正、動画ID不一致では別投稿者へ遷移しない。公開取得した識別子だけを文字列（u:ID または chID）として最長30秒、12件のLRUに保存。キャッシュ時間は窓の開始から30秒であり、アクセスで期限を延長しない。アカウント世代変化でも全破棄する。非公開watch JSON、Cookie、動画URL、トークン、Activity、画像などをキャッシュしない。既存の12画面/64タブや動画データキャッシュとは独立。
- 初回missでは既存共通LoadingMotion314のアクセント付きindeterminateを使用する取消可能なダイアログを表示し、結果を受信した後、投稿者ページへ既存VideoDetails.open/ChannelPage.launchで直接遷移する。warm hitは要求・ダイアログを作らない。同じ操作の重複をまとめ、別要求は前の要求をキャンセル。Activity pause/stop/destroy、ダイアログ取消、別tab/host、generation/epoch変更時には結果を破棄しリスナー/表示を解放する。
- 成功レスポンスで本人かつ既知制限または双方の投稿者情報未提示、またはHTTP401/403の明示的拒否の場合に限り、有効sessionかつ同epochで従来の純正動画情報経路を利用できる。無効session、一般通信失敗、rate limit、形式不正、応答動画不一致、状態不明のエラーでは追加の認証済み取得やログイン強制を行わない。元の動画情報メニューは維持する。旧fallbackにも操作連番/epoch/intent token/動画ID/foregroundの検査を追加し、別操作やアカウント切替後の遅延callbackが勝手に画面を開かない。既存経路を除去して必要な認証を迂回する変更ではない。

## 検証
```
PYTHONPATH="$enjarify" python -B qa/probe.py "$beforeMPP" "$afterMPP" "$ecj" "$androidjson"
```
実際の両MPPからUploaderMenu277、Deliver、DetailData及び新規UploaderResolve314のDEX命令をJVMへ投影して比較した。Android、ネットワーク、認証API、画面起動はdouble。旧coldリクエストは中継純正情報Activity起動1/直接投稿者0。新coldは中継0、公開メタデータ1、直接投稿者1。warmは追加メタデータ0。これはリクエスト/遷移呼び出し数の比較であり、インターネットや端末の処理時間測定ではない。

異なるvideo ID、alias、channel/user、無効ID、reasonCode null/有料・害のある動画、同時要求、12件LRU、30秒期限、他のアカウント、logout、Activity/タブ切り替え・キャンセル、旧fallbackのserial/epoch/decoded ID/foreground、429と不正レスポンス、401/403のguest拒否を含む実効命令検査を行う。実際のHTTP結果、認証画面、投稿者ページのタブ生成/フォロー、旧Android、端末体感速度は未確認。実機ではランキング・検索・履歴・マイリスト/関連等の「投稿者情報」から別動画のユーザー/チャンネルへ直行し、連続操作、取消、ログイン済/未ログイン、アカウント切替・限定/非公開動画、間違った投稿者が開かないことを確認する。

公開DTO抽出を既存の認証済みDETAILSから広げるなら、取得開始から完了までのアカウント世代と公開可否の真正な根拠を付与してから採用する。現版では未検証のrawの横流しをしない。
