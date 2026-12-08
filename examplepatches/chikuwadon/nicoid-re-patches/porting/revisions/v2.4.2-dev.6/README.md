# v2.4.2-dev.6

開発版は SHA-256 を照合した dev.5 の MPP に現行の変更を重ねて生成する。GitHub Actions の基準成果物が期限切れの場合は、公開済みの v2.4.1 と固定ツールから復元し、同じハッシュを確認する。dev.6 MPP の SHA-256 は `12842c45ce28e2ba37d80cac6cd1035d2d9e8927df9acb2d9360ca0ec180a44e` である。

再生位置と再生中判定を小窓移行・保持型ミニプレーヤー・位置保存で共通化した。全画面の向きの切替、Cast再生状態、画質・コメント状態の引き継ぎは今後の共通化対象である。Cast機器の探索ダイアログは親Activityの停止・破棄で閉じ、終了後に到着した機器一覧の通知は破棄する。検索・一覧・サムネイル処理全体への展開は未実施である。

小窓慣性とダブルタップシークのバックアップ用の型登録をまとめた。小窓慣性は既存キーと既定値を使い、旧形式の文字列 `true`・`false` も読み取る。設定全体の移行を統合する作業は継続する。

## 計測

`porting/quality-audit/device_metrics.py` は Manager の正常ログから監査・適用・DEXコンパイル・最大ヒープを集計し、ADBで冷間起動、スクロールのフレーム時間、コメント描画を計測する。出力にはサンプル数・中央値・95パーセンタイル・最大値を含む。各版は同じ端末・同じ画面・固定の動画とコメント設定で複数回測定する。

```sh
python3 porting/quality-audit/device_metrics.py --output before.json patch before-*.log
python3 porting/quality-audit/device_metrics.py --baseline before.json patch after-*.log
python3 porting/quality-audit/device_metrics.py --output startup.json device startup --component PACKAGE/ACTIVITY
python3 porting/quality-audit/device_metrics.py --output scroll.json device scroll --component PACKAGE/ACTIVITY --swipe 500 1400 500 400
python3 porting/quality-audit/device_metrics.py --output comments.json device comments --component PACKAGE/ACTIVITY
```

スクロール測定は目的の一覧を開いて実行する。コメント測定はコメントを表示した動画を再生し、`nicoid-frame-total` が出る状態で実行する。比較時は必要に応じて `--max-regression-percent` を指定する。パーセンタイル算出、ログの解析、異なる版の混在拒否を自動テストで確認した。端末上の繰り返し計測は未実施である。

Patcher 2.8.2で純正 nicoid 6.49への適用と4 DEXの生成に成功し、再生契約26件を確認した。アプリのマニフェスト、リソーステーブル、BackのActivity構成はdev.5と一致した。
