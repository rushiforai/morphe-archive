# v2.5.3 の固定パッチ

公式 v2.5.2 MPP とこのディレクトリの累積差分から、nicoid 6.49 用の v2.5.3 MPP を再構築する。開発版 v2.5.3-dev.6 の実機確認済み内容に対し、版表示だけを正式版に更新してある。元 APK、開発版 MPP、ツールのバイナリは同梱しない。

```sh
python3 restore.py patches-2.5.2.mpp patches-2.5.3.mpp --tools /path/to/smali-2.5.2-jars
```

公式 v2.5.2 MPP の SHA-256 は `8ed0e2a936d4af5c49b9ded6db9eb1c27f396f6fb65f51b4a94a84064b8fb611`、正式版は `2e962476d5cb0c377afd347041eff70e242aa3eb1e1f5dd49ec98441b86e622b` である。Patcher 2.8.2 / 2.9.0 の双方で元 APK に適用している。正式版の変更点はルートの CHANGELOG.md を参照する。
