# v2.4.6-dev.2 検証記録

2026-12-12。基準は [dev.1](../v2.4.6-dev.1/README.md)（7b287097、Private patch build [48915890939](https://github.com/chikuwadon/nicoid-re-patches/actions/runs/48915890939) 成功）。同じ固定 v2.4.5 を起点に dev.1 の変換と build_login.py を順に適用する。正式版の公開・変更は行わない。

## 対象と確認

- ログイン Cookie 取り込みと WebView 作成に失敗した際は処理名と例外型を記録する。例外本文・原因チェーンを Logcat に渡さず、警告とエラーの区別、復旧 UI、Cookie 処理を維持する。
- 純正6.49に Patcher 2.8.2 で適用し、4 DEXを検証。dev.1 との差分は ModernLoginActivity と版表示2クラス。v2.4.5 からの累積は32クラス。マニフェストとクラス集合は同一。dev.1 の検査に加え verify.py でログ出力とテーマ復元の現行経路を照合する。
- 適用後のメディア停止、履歴保持・復元、Cast 開始経路、PNG、既存 HLS、境界モデルを再検査。旧 test_theme_choice.py は基準版・dev.1 で旧コンパイラの access$100 を要求して停止した。現行版は access$1 と ThemeChoice$Refresh を使用する。旧検査の後半にあるスタイル XML 条件は未確認である。
- 別途、履歴用 Java ソースのホスト回帰で手動 Cookie 26件、XML と URL/ID 5件、キャッシュの転送・キャンセル・履歴・画像・モード、Cast リレー、コメント保存と表示範囲、ページ・画像キャッシュ・通信キャンセル、リリース整合性10件を確認した。これらは実機結果ではない。
- 適用後の識別子は Media3 1.11.1、再配置された OkHttp 5.5.1。旧 APK の META-INF だけで現行の依存版を判断しない。全依存の脆弱性照合と全実行経路の確認は完了していない。dev.1 の実機・長時間検証の残件を引き継ぐ。

CodeQL の標準ビルドは固定プラグイン 2.1.2 の解決失敗に限り1回再試行する。コンパイル失敗を成功として扱わず、再試行も同じ全タスクを実行する。

## 再現

dev.1 と同じ固定ツールを使用する。Actions の dev-mpp ジョブは SHA-256 `d1c4e8a1ec0170130711780d2efe099a870500766f69feac792f6a66532cfc9a` と照合する。

```sh
d=porting/revisions/v2.4.6-dev.2
w=$(mktemp -d)
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
file="$w/nicoid-re-v2.4.6-dev.2.mpp"
python3 "$d/build_login.py" "$w/smali/tools" "$file"
bash "$d/../v2.4.6-dev.1/check.sh" "$file" 2.4.6-dev.2
# 各版の適用後 APK を dev.1 と同じ手順で展開して比較する
python3 "$d/verify.py" BASE_DIR DEV1_DIR DEV2_DIR
```
