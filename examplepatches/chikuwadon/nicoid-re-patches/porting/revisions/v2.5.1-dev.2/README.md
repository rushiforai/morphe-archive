# nicoid Re v2.5.1-dev.2

ミニプレイヤーを閉じた直後に、同じ動画のバックグラウンド再生バーが一瞬表示される問題を修正する。停止処理中はメディアセッションが残るため、バーの表示判定で再生サービスの終了状態を確認する。再生を継続するバックグラウンド移行は同じ判定経路を使う。

## 再構築

固定のv2.5.1-dev.1 MPPと、同じSmali/Baksmaliツールを使う。

```sh
python3 porting/revisions/v2.5.1-dev.2/build.py \
  --baseline /path/to/nicoid-re-v2.5.1-dev.1.mpp \
  --tools /path/to/pinned-tools \
  --out /tmp/nicoid-re-v2.5.1-dev.2.mpp
```

実機では、ミニプレイヤーの閉じる操作でバーが表示されないこと、意図的にバックグラウンド再生に移行した場合はバーが使えることを確認する。

MPP SHA-256は `b39cc39bd0e6dc19b8f0bfb466c9d50c49c534975705aa04665b1de730717f3d`。
Morphe Patcher 2.8.2と2.9.0でnicoid 6.49への適用に成功し、生成APKは一致した。APK内で終了状態の確認とdev.1のシーク処理を確認した。実機での操作確認は未実施である。
