# v2.4.6-dev.1 検証記録

2026-12-12。dev の bea0bd06 を起点に v2.4.5 固定 MPP（de797b43…）を使用する。正式版 metadata、既存タグと配布物は変更しない。ビルドの正本は本ディレクトリの変換処理である。

## 変更と境界

- draw.py は生放送の失効コメントを順序を保って詰め、配列末尾から削除する。動画は削除が末尾1件なら subList を生成しない。描画時刻、スタイル、表示件数、描画頻度は維持する。
- rows.py は統計値の3桁区切りを変更する。runtime.py は数字だけの固定正規表現27か所を同じ ASCII 判定に置換する。ユーザーの正規表現には適用しない。
- HLS は PART タグが存在しないときに部分セグメント変換を省く。blank/ と % がいずれもなければ空セグメントの再構築を省く。エンコード済み URI、暗号化、シーク、画質、バッファ方針は既存処理を維持する。
- ニコニ広告の WebView も file URL からのファイル間アクセスと任意オリジンアクセスを明示的に無効化する。キャッシュ、会員リスト、通信状態、生放送の警告5か所は処理名と例外型に限定する。HLS キャッシュ失敗は既存のメッセージを含めないスタック整形を利用する。初回試作でエラーフックが失われたため、最終版では後処理から CacheSupport.failed を経て記録する経路を適用後に検査する。

## 再現

リポジトリ直下で JDK 21 と SHA-256 固定の Smali 2.5.2 を使用する。出力は新規パスとする。

```sh
d=porting/revisions/v2.4.6-dev.1
w=$(mktemp -d)
python3 porting/revisions/v2.3.0-release/tools/prepare_ci.py "$w" --smali-only
file="$w/nicoid-re-v2.4.6-dev.1.mpp"
python3 "$d/build_candidate.py" "$w/smali/tools" "$file"
bash "$d/check.sh" "$file"
```

## 確認結果

- 単一スレッド組立で2回の出力が一致。SHA-256 は `ade96e17ce190c0982c18e117bf603b0046de8c9ea04d323b7a581a3d4501123`。並列組立では出力順に差が生じるため逆アセンブルのみ並列化した。8,909 helper クラスを再読込し、manifest と helpers.mpe 以外の全メンバーが基準版と一致した。
- 純正6.49（17fc6b46…）に Desktop 2.6.3 の AuditBundle27 で -Daudit.version を各版に合わせ verify 付きで適用。両版の出力4 DEXを確認した。各 APK の AndroidManifest.xml と、全 classes*.dex を baksmali d -a 28 で各ファイル名.src 下へ展開したディレクトリを `python3 audit.py BASE_DIR DEV_DIR` で比較する。18,228クラス中31クラスに差分。マニフェスト、権限、公開範囲は同一。明示公開される StartupRouter と NicoliveActivity の起動処理、動画通信の Cookie 制限、ログイン WebView、キャッシュ失敗、Cast 経路を重点確認した。全クラスの静的比較は全分岐の動作保証ではない。
- v2.4.4-dev.1/4/5/6 の適用後検査を通過。dev.2 と dev.3 の旧検査は両版とも install 引数変更と split 呼び出し数の変更で不一致。旧検査を保持し、現行の寸法引数と3か所の分割判定を audit.py で検査する。PNG 1,036件と28系列の形式確認、既存 HLS 2テスト、描画境界5,461件、数値40,041件、ASCII 判定65,538件、HLS 5,002件のホストモデルを確認した。
- JDK 21 の参考値。数値整形10万件の中央値26.91→5.78 ms、PART・空セグメント・% のない64区間プレイリスト500回で34.73→0.28 ms。ART・通信・実再生の計測値ではない。

## 残件

Android 端末で起動、スクロール、シーク、切替、低遅延と追従、コメント密集、長時間待機時のフレーム時間・メモリ・消費電力を同条件で比較する。明暗・Material You、ログイン・広告遷移、キャッシュ障害、Cast 検出・接続・再生、Manager 2.11.0 と Patcher 2.9.0 の警告も未確認。既存の端末計測は porting/quality-audit/device_metrics.py を参照。旧 SDK の実行時依存照合、例外出力の残存箇所、非同期処理の競合、端末固有経路の調査は継続する。バージョン表記のみで脆弱性や更新可否を断定しない。
