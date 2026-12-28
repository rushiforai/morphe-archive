# 動画情報のいいね/フォロー確定モーションと状態整合性（rev3）

基準 dev `e0b6497408ccf72f250952e7a3f1a51e7a8201c7` / v2.6.5-dev.15 の実効Smali。動画情報のインライン/custom LikeIcon、nativeのUi110$Heart、共通FollowIconの既存図形/ボタンを使用。Glass、サイズ、配置、レイアウト/タップ領域を変更しない。Material追加依存・新規画像資産なし。

## 既存の根因

- custom LikeIconは静的輪郭/塗り、親PreDrawを毎フレーム監視して汎用styleによる背景交換後にcircleを復元。native Heartは静的、FollowIconは静的な人物+／人物✓。
- Like は既存Button無効化だけで別画面の同動画への重複送信や古いowner/アカウントを防いでいない。成功callbackはBundleとlikeCountを**owner照合前**に変えていた。custom側の統計はタイトル行とは別の親の子であり、旧callbackの全ページ用VideoInfoUi.bindStatistics(root)では更新できず、既存Watch再捕捉で古いデータに戻る経路もある。
- FollowはNetworkTask scopeでdetach時取消、成功/失敗/初回状態GETでcancelledを見ていたが、同対象の別表示、アカウント世代・Cookie取得の異なるタイミングへの対策なし。無効化だけでprogrammatic二重clickを防げない。

## 実装

- `SocialActions265` : actor/video IDと現在認証世代を組にしたin-flight mutation gate。LIKE/USER/CHANNELを区別。Main threadに結果を返し、チケットが現行pendingと一致し、世代・弱いView/Bundle・rootのtagとidの一致を確認してからUIとモデルに反映。同じ対象の有効な複数表示へ確定結果を同期し、Bundleの同一性と現行known/likedを見て件数が二重増減しない。外部再bindは基準状態として同期し成功を偽装しない。ログイン不足/失敗ではモデル、件数、確定アイコンを変更せず既存エラー表記。無効なclickは拒否。
- 既存LikeのPOST/DELETE API・取得済みCookie・meta/status検査・ThanksMessage・元のworkerを再利用。Followのuser GET/POST/DELETE、channel JSON POST・scope取消、元のworker、既存Cookie/TLS/認証/HTTP処理を維持。ユーザーとチャンネルの未知状態はGETのBoolean結果を検査（チャンネルの未確定時のみchecked GET、型や実APIの差で判定不能ならRetry、盲目的なinverse操作をしない）。送信時に記録したepochだけ許すチェックをVideoDetails.request / ModernPosting.jsonPostの既存Cookie添付直前に狭く追加（表に登録された社交NetworkTask以外は即座に何もしない、元のHTTP呼出し列不変）。
- FollowのGET/Mutationは従来どおりdetachでNetworkTask.cancel。1つのBinding listener、古いbind解除。Futureがcancelされqueued workerが到達しないままpending keyが残る問題を回避するため元workerのexecuteと既存NetworkTaskの接続取消・期限処理を使用、取消前後もworkerが結果をdrainする。taskEpochは完了後のみ解除。取消でサーバ結果未確定ならRetry/status GETに戻し、古い推測状態で再送しない。同一アカウントの別タブへ成功確定を同期し、現在のボタンが有効になってからモーションを発火。未描画/離脱/別世代はアニメしない。
- いいねの統計は旧custom/inline title行の親にある既存addMetadataのTextViewを弱参照で結び、4値のlike(index 2)のみ更新。nativeは従来の統計View ID、VideoCountRules.validGroupingおよび同じVideoCounts.renderを使用。Like countの既定のknown stateルールを維持し、桁区切り、0未満/不明、Long.MAXのoverflowを保護。全VideoDetails.bindやparent PreDrawの状態確認を再実行しない。
- `SocialGlyph265` : 共通IconMotion265/roles LIKE25/FOLLOW26。通常色輪郭から既存アクセントのfillにfraction連動し逆方向を含む連続変化。Followは人物本体不変、二つの線分を元のplus端点から元のcheck端点へ補間。テーマ/短動画の既存可読性色、透明度、既存丸背景維持。押下/確定を別段階とし実通信開始後は押下だけ、成功演出は通信結果と同期。初回JSON/GET、失敗/取消、不可視なowner、アニメーション無効では成功モーションを起動しない。共通Trackは進行中の押下をネット待ちで無効にされても有限時間だけ継続できるが、新規無効clickは拒否。既存共通ライフサイクル/低電力/TalkBack/scale0を継承。

## 検証

- 実効ABIと同条件固定ECJ/D8/Google Smali 3.0.10。Java sourceと共有IconMotion/segments/outcomeのコンパイル、変更Smali組立と再分解後の実経路検証PASS。
- `tests/test_social.py --cache <fixed-deps> --sources <revision/java/e/e/a>`: 本番SocialActions265とSocialGlyph265をmock Android/transport/clockで実行、45/45。確定前に状態/件数を変えない、同動画別ボタン二重操作、共通Bundle一回、外部更新後の件数保持、fail/解除、別epoch（dispatch前、結果post後、cookie境界）、古いowner再bind、hidden owner、未知channel、detach/cancel queued/mutation/retry、競合初回GET、inline/native両統計、桁区切り/overflow、5段階モーフ/元plus/check端点。現物モーションスケジューラは共通側の別試験。HTTPはfixtureでありライブサービス・物理デバイス未検証。
- `tests/check_info_routes.py <dev15/e/e/a> <candidate/e/e/a>`: custom/native like、follow、既存stats入口と正しい新controller、Cookie直前のtask限定ガード、原HTTP API呼出し列の一致、既存レイアウトAPI列一致、恒常PreDrawの旧like状態監視除去、各描画入口を確認。変換SmaliとGoogle Smali組立→再分解双方PASS。
- 独立差分DEX（同一SDK/ABI・共有モーションコード除外）51,584 B/7型→62,452 B/16型 +10,868B、types204→215、fields35→76、methods544→639。意味のある状態管理・非同期owner安全性を含む。D8 compile-only stub由来java.lang.Object警告を記録（互換性の最終実APK検証は統合側）。MPP全体のサイズは統合版で比較。
- 常設like PreDraw 1→0、ステータス変更時の全メタ再bind→統計TextViewのみ、同一対象のfixture重複送信は1件、確定時のみ有限描画。実機FPS、Jank、電力、メモリ、通信所要時間の測定はなし。

## 実機確認

動画情報通常/新規タブ/Shorts/投稿者別ルート、ハート輪郭→塗り/解除・plus→check/解除、いいね実件数、失敗/ゲスト/接続切断/連続タップ、同動画の別タブ、フォロー中の再表示、取得中detach/reopen/ログアウト-別アカウント。独自テーマアクセント、Glass ON/OFF、AMOLED、scale0、TalkBack。未知channel GETの実サーバresponseとRetryが動作すること。機種別描画や実アカウントへの書込テストは未実施。
