# dev.16 ResultMotion265 独立担当の実装記録

## 実経路
- コピー: native NicoidVideoFragment.q→既存選択肢$w。ダイアログ作成時に確定したUI/動画/アカウント世代のticketを、実際に選択されたcallbackのみに引き継ぐ。$w の3経路で既存v0.a(String,Context)から正常復帰した時点のみ演出。実適用dev15のclasses2.dexにあるv0.aはClipboardManager.setPrimaryClip/旧setTextを例外捕捉せず実行、失敗時に正常復帰しない。Clipboardの読取や内容ログ追加なし。
- マイリスト: 登録UI Registration265.fetchSingleから選択確定controllerをkeyに捕捉。lambda$14で既存のアカウント世代/生存確認と、実保存に成功したIDだけをpendingから取り除き空になった場合のみ演出。部分失敗中・取消・別アカウント/別画面に反応しない。
- プレイリスト: Registration265.local で同様に捕捉。lambda$12の実保存成功、単体、非既登録branchでのみ成功。既登録branch、bulk、保存失敗を誤成功にしない。
- とりあえずマイリスト: NicoidVideoFragment.s の既存確認→ModernPosting.laterの二次確認の肯定listener→lambda$2の受理済みworkerへticketを移送。独立worker lambda1→lambda$3の実POST正常復帰で演出。元VideoDetails.requestはHTTP/レスポンスmeta >=400、JSON異常、認証世代変更、通信異常を例外として処理する。変更前後のrequestそのもの、認証・例外・通知処理は不変。
- コメント: CommentDraft314$Binding.submit のowner/draft/pending/busy/非空検証を通過後、busy=trueになる前にacceptedSend。実際に発行されたNetworkTaskをkeyに保持し、ModernPosting.lambda$0の既存CommentDraft.finish(owner, success) の同じ結果を利用。falseのticketは消費するだけ。旧別画面fallbackへ演出を誤割当しない。
- 保存: 実フォーマット確定listener→既存保存Job。未設定SAFではFolderPicker受理時にticketを移し、実フォルダ確認成功後に同じenqueueへ復元。取消、エラー、再試行で他のjobに転用しない。既存MP4/MP3 exportの転送・保存時刻・「保存済み」設定と正常returnの間だけ演出。処理・認証・ファイル形式・保存結果を改変しない。

## 保留
キャッシュ取得の実終端までの成功演出は安全側未採用。通常メニューのIntent(idのみ)はnative $u→service.b(Intent)→$c→$c$a(handler)→service.a()→stock $e / $e$a worker→nicoidReDownload270のHLS正バイト分岐。CacheControl110.finishは成功/例外両方通るため成功とみなさない。Intentと各workerの厳密な操作identitiyを通す5以上のnative変更と再試験が必要；同じ動画IDやstatic active IDでは別要求を取り違えうる。今回の共通プレス/操作開始モーションのみ、実完了の演出を断言しない。MP4旧直接取得の正終了も同理由で未採用。

## 検証
- Google Smali pinned3.0.10/API28: 独立9変更型をassemble PASS、native既存型のみ。生産Java ECJ8をdev15実ABI/API28、確定MenuOutcome265/IconMotion265/MenuGlyphSegments265とコンパイル PASS。
- `python3 -B test_results.py <ecj.jar> <ResultMotion265.java>` 本番adapterの24境界試験 PASS（仮Android/operation境界。役割・動画ID・Activity一致、取消、二回の結果、失敗、例外後scope、SAF受理/取消、再試行、コメント確定/失敗/例外）。実アカウント/ファイル/クリップボード/通信を書き換えていない。
- result_change.py は各実メソッドを完全署名で選定、すべてのアンカーの出現回数を厳密検証、未指定のメソッドを編集しない。
- 上記は単独laneの証跡。実効APK、native callerの正しいbegin/end、ART/UI状態、コメント/保存先/ネットワークの実機試験、FPSは統合・独立QA・ユーザー実機に委ねる。
