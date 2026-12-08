# v2.4.3-dev.2

- Android 13 以降では動画画面と外部リンクから開いた動画画面の戻る操作を既存のプレイヤー処理に渡す。フォアグラウンドに戻った際にコールバックを登録し、画面を離れる際に解除する
- 動画画面の移行時に参照する再生位置と再生中判定を PlaybackState に集約する
- 横スワイプシークと縦ジェスチャーは同じ設定読み取りを使い、旧形式の文字列 true / false も受け入れる

ビルドには dev.1 MPP とそのビルドで使った smali ツール一式を使用する。

```sh
python3 porting/revisions/v2.4.3-dev.2/build_candidate.py \
  nicoid-re-v2.4.3-dev.1.mpp <smaliディレクトリ> nicoid-re-v2.4.3-dev.2.mpp
python3 .github/scripts/verify_runtime_inventory.py nicoid-re-v2.4.3-dev.2.mpp 2.4.3-dev.2
python3 porting/revisions/v2.4.3-dev.2/verify_apk.py \
  <dev.1適用後APK> <dev.2適用後APK> <smaliディレクトリ>
```

実機では戻るジェスチャーと物理キー長押し、再生モード切り替え、旧形式設定を確認する。D0480 の Cast 検出・再生の実機確認は継続する。動画画面以外の旧式 Back 処理、Cast セッション自体の状態管理、ジェスチャー設定以外の設定移行は個別の監査対象である。

候補の SHA-256 は `21909c0d45fa8bcc1de50c61dc55179185dbca5eb5a4a743e26451a201643449`。Patcher 2.8.2 で純正 6.49 に適用し、4 DEX、再生契約26件、MPP の実行コードとクラス構成、APK 内の戻る処理・再生状態・設定の経路を検証した。端末上での動作確認は未実施である。
