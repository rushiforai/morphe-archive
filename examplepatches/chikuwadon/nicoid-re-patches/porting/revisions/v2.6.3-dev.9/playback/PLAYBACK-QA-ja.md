# 再生・コメント最終監査

## 確定修正

通常再生/ポップアップ/ミニプレイヤーのコメント描画時計は、旧版で `n0.c()` → `VideoView.isPlaying()` → `Media3VideoPlayer.isPlaying()`（実体は `getPlayWhenReady()`）を使っていた。この値はボタンや再生引継ぎに必要な「再生意思」であり、BUFFERING・IDLE・ENDED・音声フォーカス等による再生抑制では実際の時計が進行していないにもかかわらずtrueとなる。同じ動画位置から最大100ms×再生速度先までコメントの位置を補間していた。

既存Media3 transport intentのABI・意味・再生コールバックを維持し、コメント時計に限って実Media3 `Player.isPlaying()` を使用する。Choreographerと旧renderer共通の `capture` / `position` / `playing` を統一。実装側は既存publicなTextureView/SurfaceView delegateから同一engineを参照（新しい反射・周期timer・View保持なし）。Media3 native worker向けには既存refreshClockでvolatile sampleを更新、handoff pause/replacement/stop/URI交換/release時にクリア。従来のnative MediaPlayer・未知backend・汎用providerの旧判定は保持。実APKの `n0.c()` を使用する動画情報・クリック操作の2直接callerは変更しない。

変更は `nicoid/helpers.mpe` の `Le/e/a/CommentClock;` と `Le/e/a/Media3VideoPlayer;` のみ。型追加削除/registry/設定名/初期値/リソース/Manifestなし。基点dev.8 MPPの2型限定source再生成と適用済APKからの2型限定source再生成でpartial DEX SHA-256一致:
`fba013e7b82d51fd560d87ca6d07549b851e0a0870eae8db07e3a245d65f339a`。

## テスト

- 実旧/新DEXの通常/SurfaceViewコールチェーン・時計・volatile sampleをJVMで実行（decoder/Android API renderer境界はdoubles）。4状態×3抑制理由×2意思×5再生速度×2wrapper = 240条件、加えてbuffer→resume、後方/前方seek、速度変更、handoff pause/release、native fallback/別backend。各1,924 assertions、旧552失敗・新0失敗。workerからExoPlayerのmain Looper専用メソッドを呼ばないことも実証。端末の実デコード・クロック/遅延実測ではない。
- 実dev.8 applied DEXでHLS key/segment/gap、stream更新再利用、AES recovery、LiveWindowRecovery 30秒 throttle/resetの6 suitesは全合格。
- 旧タブ停止バグ: 現在の `leaveD7(ZZ)` は selection継続時 snapshot(false)、park成功で維持、失敗のみsnapshot(true)。`install` も selectionOnly時はsnapshot(false)・失敗時snapshot(true)。明示新規再生/停止の元の意図を変更しない。
- 生放送: sessionのlow/high/chase分岐、catch-up 1.10/1.03/1.0、同URI/品質・健全playerで再利用、新URI/品質切替でuserPaused尊重、AES回復3回/5分・behind-live-window 30秒間隔、close時session generation/worker/timer/handler releaseを実コードで照合。リアルタイム実況は意図的な別時計なので変更しない。
- コメント描画: 1〜120Hz既存ガード、期限/描画の計測、隠れたViewではdrawしないこと、SurfaceTexture破棄時stop・利用開始時startを照合。隠れたままattachedのViewのframe callbackは維持する従来仕様。新規timer、FPS上限や表示/手動追従設定の変更なし。実CPU/電力効果は未測定。
- miniplayerの停止意図とサイズ/位置保存は従来dev.5回帰検証、playlist/queue、handoff/Surface/rotation、tab保持・音声フォーカスは独立QAで従来fixture再検証。o2固定port競合とローカル露出の検討はtransport担当で分離。

## 再実行

```
python3 apply.py TARGETED_HELPER_SMALI_TREE
python3 test_clock.py DEV8_APK FINAL_APK TOOLS ENJARIFY_ROOT OUTPUT
python3 test_live.py FINAL_APK REPO TOOLS ENJARIFY_ROOT OUTPUT
```

test_clockは候補のpartial DEXを第2引数でも受理。test_liveは旧公開の実policy test sourceを変更せず、JVM変換器がinner-class attributeを出さない箇所のみJava上の型表記を一時置換する。

## 実機で要確認

SC-52D Android 17、Fold/分割画面、Fire OS、音声フォーカスの実イベント、HLS生配信の実遅延、画面回転/Surfaceの黒画面、AV・コメント同期と実FPS、通信速度・バッテリー・長時間heap/ANRは本ホスト検証では実測していない。倍速再生中の通信中断と復帰/手動停止、通常⇄ポップアップ⇄mini、タブ移動/プレイリスト連続再生、アプリ背景/回転を確認対象とする。
