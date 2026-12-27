# 独立描画同期ホスト試験
基準dev.4と候補dev.5の同一純正6.49適用済みAPK（または局所MPP）を別々に試験する。JVMで実行する実際のSelectionSurface263 DEXと共通PageGlass257のblur DEXを使用する。View/Canvas/描画元と時間をダブルで置き換えるため、Androidの実際の画面描画・GPU負荷・FPSの試験ではない。

## 実行
既存のサンプル描画/ピクセル試験と同じ、校正済みEnjarifyとECJを使い、既存手順からfixtureを作る。

```sh
python3 porting/revisions/v2.6.4-dev.3/ui/test_burst.py BASE_V263.mpp DEV4_APPLIED.apk ENJARIFY_ROOT HOST_JARS QA_OUT
r=porting/revisions/v2.6.4-dev.5/qa/host
python3 "$r/run.py" DEV4_APPLIED.apk QA_OUT/fixture ENJARIFY_ROOT HOST_JARS/ecj.jar baseline benchmark
python3 "$r/run.py" DEV5_APPLIED.apk QA_OUT/fixture ENJARIFY_ROOT HOST_JARS/ecj.jar candidate benchmark
```

benchmark引数なしで機能試験のみを実行する。基準に使う2.6.3 MPP SHA-256は `1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69`。旧手順のHOST_JARSは従来のECJ、Android API、org.jf.smali/baksmali 2.5.2と依存。Enjarifyの固定checkoutは既存試験と同じものを使用する。APKや署名素材、生成したclass/fixtureは配布しない。

- 既存BandProbeは140ms待ちの期待値だけ新仕様に変更。他の39の画素、境界、安全性条件を維持。
- 60/90/120Hzの仮想時刻を与え、画面上/下タブ・選択ヘッダーのソースをフレームごとに異なる色にする。旧候補のサンプル保持/ずれを再現し、新候補の現在画素/dirty frame 1回/通知coalescing/idle 0/遅延callback 0を確認。透明/非表示/非attach/secure/別root/Glass OFF/省電力/unsafe/resize/offsetのみ変化/置換・detachを検査。
- benchmarkは144×13の小サンプル、10秒分の仮想時刻×各7測定・3warm。実blurの計算とfixtureのCPU/割当をスレッド計数器で観測。描画側ダブルの配列コピーを除き、サンプルバッファ4つの同一性を確認。時刻は仮想、1秒間に実際に120回描画した証拠ではない。端末のCPU/dirty描画元全体/Graphicsメモリは別途測る。
