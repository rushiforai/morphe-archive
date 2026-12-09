# v2.4.4-dev.6 Cast 再生監査

v2.4.3 と dev.5 の Cast 再生開始で Android アプリを終了させるスレッド違反を修正する。公開は中止中である。先行調査は [dev.5 の検証記録](../v2.4.4-dev.5/README.md#cast-接続後の再生不具合) を参照する。

| 段階 | 調査・対応 |
|---|---|
| 検出・接続 | v2.4.3 の探索条件と受信アプリ ID を維持。OpenChromecast のステータス 2280 は証明書検証による接続前の失敗であり、再生経路の検証には使えない |
| 初回再生 | `o2.run()` が用意した配信サーバーのコールバックを調査。Cast の場合だけメイン Looper へ渡し、従来の非 Cast コールバックは既存スレッドで実行する |
| 再生要求 | SDK 呼び出しを受け付けた場合にだけ再生中通知へ進む。未接続や名前空間不一致による未送信と、同期例外の種類をログに記録する。既存の非同期失敗ログを保持する。`Playback load submitted` は送信呼び出しが受け付けられたことを示し、テレビ側の再生開始を表さない |
| 切り替え・切断 | 待機中に配信サーバーまたは動画が入れ替わった場合と、接続が解消された場合は古い再生開始コールバックを破棄する。SDK へ送る直前にもセッション側で接続可否を確認する |
| HLS・受信機 | リレーと既存の受信機向けメッセージ形式を維持。ホストのリレー回帰テストで URI 書き換え、Cookie 分離、リダイレクト、Range、並行要求、終了処理を確認した。テレビ側のクラッシュ原因と、切り替え時にストリーム解決まで競合する場合の動作は実機で未確認 |

## 再現と検証

純正 nicoid 6.49 と固定済みの dev.5 MPP を使用する。

```sh
python3 porting/revisions/v2.4.4-dev.6/build_candidate.py \
  nicoid-re-v2.4.4-dev.5.mpp "$SMALI_TOOLS" nicoid-re-v2.4.4-dev.6.mpp
python3 .github/scripts/verify_android_mpp.py nicoid-re-v2.4.4-dev.6.mpp 2.4.4-dev.6
python3 porting/revisions/v2.4.4-dev.6/verify_apk.py <適用後APK> "$SMALI_TOOLS"
```

実機では初回再生、別動画への切り替え、読み込み中の切断、再接続後の再生を確認する。失敗時は操作時刻前後の `NicoidCast` と `AndroidRuntime` を照合する。

2026-12-09 に MPP 構造、Morphe Patcher 2.8.2 による純正 APK への適用と出力4 DEX の検証、Cast の呼び出し経路・旧コールバック分岐・再生通知の抑止を確認した。dev.3〜dev.5 の適用後 APK 検証も通過した。MPP の SHA-256 は `25db7ba71236a575aab47229ad312a8be056f4ba919bbc2a802e9df894d9f8d9`。
