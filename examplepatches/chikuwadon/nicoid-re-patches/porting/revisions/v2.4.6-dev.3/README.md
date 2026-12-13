# v2.4.6-dev.3 検証記録

基準は dev 1d6cbbb、実機で問題なしとの報告を受けた dev.2（d1c4e8a1…）を再構築。実機のOS・計測値は未指定。純正 6.49（17fc6b46…）に適用し4 DEX を確認した。Android 17 実機の検証結果とは区別する。

## 実装と範囲

- [生放送の配送と同期](live.md)、[横画面分割](split.md)、[動画の描画](frames.md) に処理経路、モデル比較、残件を記載した。既定バッファ、シーク、再接続、映像の速度と画質、コメントの数・移動・表示時間は維持する。
- 生放送の NicoliveCommentsView は onDraw 内の幅・高さを各1回読み、連続した同一サイズ・色・半透明設定の style 呼び出しをまとめる。フレームを越えて状態を保存しない。描画周期は postInvalidateOnAnimation を維持する。動画側では CommentFrames の Choreographer と既存の速度・省電力設定を維持する。
- CommentRate221 で正の希望レートが既定値に置換されていた分岐を修正した。[View.setRequestedFrameRate](https://developer.android.com/reference/android/view/View#setRequestedFrameRate(float)) は API 35 以上で動作し、解除時に既定値へ戻す。下位版の既存経路を維持する。動画デコードの fps と View の更新周期は独立しており、端末の採用レートや固定120fpsは保証されない。
- 既存の Application コールバックに [ComponentCallbacks2](https://developer.android.com/reference/android/content/ComponentCallbacks2) を追加した。レベル40以上または旧版の低メモリ通知で初期化済みの再取得可能なサムネイル2系統の LruCache から参照を外す。設定上限は計20 MiB。解放量は使用量や他の参照に依存する。UI 非表示のみでは破棄せず、ディスクや再生中の Bitmap は操作しない。

## Android 17

[全アプリの変更](https://developer.android.com/about/versions/17/behavior-changes-all) と [target 37 以上の変更](https://developer.android.com/about/versions/17/behavior-changes-17) を分離した。正式版 API 37 を基準とし、QPR 固有の API やプレビュー仕様には依存しない。適用 APK は min 14、target 29。Manifest、権限、ストレージ、通信先、TLS 検証、サービス種別を変更していない。

- 全アプリでメモリ制限による終了、バックグラウンド音声とオーディオフォーカス失敗、回転時の IME 復帰に注意する。小窓サービスのフォーカス要求結果の扱いは着信・他アプリ再生と併せて実機確認が必要である。終了時には exit-info の説明 MemoryLimiter:AnonSwap 等を確認し、37.2 固有の終了理由を以前の版に要求しない。
- target 引き上げは別途検証を要する。Cast のローカルネットワーク許可・システム選択 UI、証明書透明性と ECH、通知・フォアグラウンドサービス開始条件、共有ストレージ移行、600dp 以上の向き・リサイズ制約を一括で確認する。現行版には権限を先行追加しない。既存の WindowInsets と旧版の代替経路、Back 登録、動画 Surface とハードウェア描画を維持する。

## 再現と検証

v2.4.5 固定 MPP を入力とし、dev.1 の共通処理、dev.2 のログ修正を継承する。helpers.mpe と cast-sdk.zip 内の sdk-3.dex を再構成した。Cast ライブラリの更新はない。検証用 MPP の SHA-256 は `ba89af003d73291b8b9b5f61eede3c05de102ca0aa9c620b45dec5d84da165d6` である。

```sh
python3 build.py "$TOOLS" "$OUT"
bash ../v2.4.6-dev.1/check.sh "$OUT" 2.4.6-dev.3
for test in platform246 frames livedraw split live; do python3 "$test.py"; done
python3 verify.py "$PREVIOUS" "$CANDIDATE"
```

TOOLS は固定 smali tools、OUT は未作成の絶対パスである。最後の比較には純正 6.49 への各版の適用後、AndroidManifest.xml と各 DEX を baksmali API 28 で展開した *.dex.src を含むディレクトリを指定する。

- ローカルで Patcher 2.8.2 適用、CheckedVerifier 4 DEX、全18,228クラス照合に合格した。差分は実装11クラス、版情報2クラス、文字列番号拡張のみ10クラス。jumbo.py の14命令は分岐先をラベル定義順で照合した。Manifest 一致、既存リソース ID 3,222件維持、PNG 1,036件と28系統の互換確認に合格した。
- Back と ABI の監査結果は APK ハッシュ以外一致。実 APK の停止受信、履歴、更新時位置、Cast の静的回帰、HLS、数字判定、一覧、メモリ通知36ケース、描画状態46,656・5,832ケース、分割440ケース、配送モデル、診断・指標・MPP 整合性17テスト、リリース基準と Actions 権限監査に合格した。CI の結果は dev の対象コミットの Actions を参照する。静的比較は全分岐の動的検証を意味しない。

## 実機確認手順

Manager で dev.2 と dev.3 を同じ純正 APK に適用し、同一端末、同一設定・素材・温度条件で比較する。Android 16 と 17、可能なら旧版を含める。以下は未実施である。

1. 30・60fps 動画と利用可能な60・90・120Hz を組み合わせ各3回計測する。Perfetto の FrameTimeline、SurfaceFlinger、CPU scheduling と実表示レートでコメント層の更新間隔 p50・p95・p99、遅延フレーム、映像のドロップ数を分ける。gfxinfo のみで動画やコメントの FPS を断定しない。色、輪郭、改行、速度、画質切替、シークも比較する。
2. 通常生放送・TV実況で各30分以上、再接続・追っかけ復帰を含め live.md の区間を測る。配信側時刻が不明な場合は総遅延と端末内待ちを混同しない。
3. 分割を両端まで往復し、途中で回転、OS 分割、境界変更、全画面、小窓とミニプレーヤー復帰を試す。Insets、IME、黒画面、Surface 再生成、比率、スクロール復元、戻る操作の中断を確認する。
4. 画面消灯、通知操作、Cast 接続・解除、他アプリ音声割込み、低メモリからの復帰を確認する。再現前に gfxinfo をリセットし、再現後に以下を採取する。ログは端末内で確認し、本文、ID、URL、Cookie、資格情報を共有しない。

```sh
adb shell dumpsys gfxinfo com.sauzask.nicoid.hls reset
# 操作を再現
adb shell dumpsys gfxinfo com.sauzask.nicoid.hls framestats
adb shell dumpsys meminfo com.sauzask.nicoid.hls
adb shell dumpsys activity exit-info com.sauzask.nicoid.hls
adb shell dumpsys media_session
adb logcat -d -v threadtime AndroidRuntime:E ActivityManager:W Choreographer:W '*:S'
```

## 実機確認追記

SC-52D の Android 17（API 37）で動作に問題なしと報告を受けた。Morphe Manager 2.11.0 / Patcher 2.9.0 で純正 6.49 への適用・署名が成功した。成功時の Cast 検証メッセージが標準出力由来の WARN として表示された。原因と対応は [dev.4 の検証記録](../v2.4.6-dev.4/README.md) を参照する。FPS や遅延の実機計測値は未取得である。
