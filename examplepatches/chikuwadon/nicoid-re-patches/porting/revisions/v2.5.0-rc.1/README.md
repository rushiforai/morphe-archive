# nicoid Re v2.5.0-rc.1

v2.4.8-dev.43 を基準とし、パッチの表示バージョンのみ v2.5.0-rc.1 に変更した検証候補。通常再生・動画情報・関連動画のタブ内表示、動画を開く方法の設定、タブごとの履歴、任意のガラス風表示、および再生・コメント・一覧・設定の累積修正を含む。

この revision は `dev` 向け。正式版の Gradle バージョン、公開ソース、リリースワークフローは変更しない。元 APK、変更済み APK、生成済み MPP は Git に含めない。

## 再構築

1. [v2.4.8-dev.11 の手順](../v2.4.8-dev.11/README.md) で dev.11 の MPP を用意する
2. dev.11 と同じ固定 Smali/Baksmali ツールを指定する

```sh
python3 porting/revisions/v2.5.0-rc.1/build.py \
  --baseline /path/to/nicoid-re-v2.4.8-dev.11.mpp \
  --tools /path/to/pinned-tools \
  --out /tmp/nicoid-re-v2.5.0-rc.1-rebuilt.mpp
```

`overlays.zip` は Smali の変更分と Android リソースの差分。適用前後のクラス一覧・内容のダイジェストと、組み立て後の逆アセンブル結果を照合する。単一ワーカーで組み立てる。再構築出力は元の ZIP や DEX の並び順により検証配布用の固定 MPP と同じバイト列になるとは限らない。再構築物を固定候補として扱わない。

## 検証用固定候補

- MPP SHA-256: `d655b5e31f9966269190bfa7cd23d74d6958bc5850d7b1668eed5cec0ec23c60`
- nicoid 6.49 / Morphe Patcher 2.8.2・2.9.0 の適用後の未署名 APK SHA-256: `3d42c9c8da5c3374a9477fb52062aa4aa12ac92f751f774178174c23fcfcc59a`
- dev.43 は報告された範囲で実機確認済み。この RC は別成果物であり、Morphe Manager での適用・署名と実機起動、動画タブ、全画面戻り、ニコ生の一覧とコメント表示を再確認する
- 正式版の作成・公開へ進む前に RC の確認結果を記録し、正式版番号で別途 MPP を固定して、適用・アセット一致・配信経路・既存 CI ゲートを検証する
