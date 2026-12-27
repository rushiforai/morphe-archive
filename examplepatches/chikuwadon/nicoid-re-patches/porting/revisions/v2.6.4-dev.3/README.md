# v2.6.4-dev.3 開発用候補

対象は純正 nicoid 6.49 である。固定した公開 v2.6.3 MPP に型限定の変更を重ねる。通常のGradle中間物・以前の私的候補は基底ではない。公開・タグ・フィード更新は行わない。

## 正本と再生成

- 開始時dev: `534d5d8a752a1b9699e7c34581ee6106a5fb1ce9`、公開v2.6.3 MPP: `1483abb8db01e9bd3f6eb45b4a0722ecb2379659855be1d5312ed8dd5027ea69`
- 純正APK: `17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce`。私有の適用検証にのみ使い、ビルド/リポジトリには含めない。
- `reproduce.py` は v2.6.3-dev.4 の公式 Smali 3.0.10 / ECJ の必要な入力だけをSHA-256で検証する。JDK 21。固定基準のhelpersから5つの実型だけを抽出→再アセンブル→既存OverlayDex9で差し替える。順序付きスコープは `playback/types.txt`、`ui/types.txt`、バージョン表示1型。署名/配信の処理はない。
- JAR/MPPの内容を決めるのは固定したベース、上記スクリプト/型、版表示、ZIP設定である。Cast / Media3 / Material / リソース / ライセンス / 外側 DEX038・他すべての payload は基準から変更しない。後続変更はスコープ・検査を別途更新する。

```sh
r=porting/revisions/v2.6.4-dev.3
python3 "$r/reproduce.py" --cache /tmp/nico-inputs --output /tmp/patches-2.6.4-dev.3.mpp
(cd /tmp && sha256sum -c "$OLDPWD/$r/candidate.sha256")
python3 .github/scripts/verify_android_mpp.py /tmp/patches-2.6.4-dev.3.mpp 2.6.4-dev.3
python3 "$r/qa/verify.py" /tmp/nico-inputs/official-v263.mpp /tmp/patches-2.6.4-dev.3.mpp --cache /tmp/nico-inputs
```

既にSHAが一致する基準があるなら `--base <v2.6.3.mpp>` も可。基準不一致・固定ツール不一致・型/メンバーが想定外・候補ハッシュ不一致は失敗とする。最終ファイルと候補SHAは `candidate.sha256` が正本である。CI/通常Gradleは :patches:buildAndroid のMorpheコンパイル後、当該版限定で同じ候補を再生成して照合する。

## 検証の境界

- UI: 複数選択バーの短時間の再描画通知を1回にまとめ、非表示/離脱済み/別rootの表示元を読まない。既存の色、強度、省電力、ガラスOFF/古いOSのfallback、他の画面のルールは変えない。条件別の実効クラス試験は `ui/`。
- 再生: コメント時計の停止/バッファからの再開時に、止まっていた時間を初回サンプルへ足さない。既知の正確なstock型のみ直接参照し、派生・未知の型は元の実装を維持。時間補間の境界試験は `playback/`。ホストでの割当削減はAndroid FPS改善の証明ではない。
- `qa/verify.py` は構築スクリプトとは別の監査から得た固定値で、構造・9 DEX・型・関連のないメンバーの同一性と負例を確認する。オプションの `--cache` は追加の全クラス意味比較を行う。
- オンライン再生、署名鍵による更新、ARTでの起動/描画、各端末、Fold、Fire OS、Cast機器は適用成功から推定しない。検証環境の一時鍵は配布しない。
