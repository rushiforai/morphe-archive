# v2.6.4-dev.11 動画情報の初動と更新表示

固定 dev.10 に対する非公開の検証候補である。[初回表示の処理](transition/README.md)では、新規情報タブに限って読込の応答を早め、不要な退避ページ検索を省き、取得開始を退避枠の整理より前に移した。表示する本文が確定した時点で既存の局所モーションを適用する。情報取得の完了までは既存の一覧と読込表示を使う。動画やサムネイルの画素コピーは行わない。

更新中の RefreshMotion264 は既存の色・透明度・回転を保ち、円から角丸四角へ変化する塗りつぶし形状を1回で描画する。半幅は描画領域短辺の34%から31%へ補間する。従来の中央点を除去し、引き下げ中の矢印・操作閾値・キャンセル・省電力挙動は維持する。いずれも既存Viewによる軽量実装である。

## 検証

JDK 21、版別固定入力、純正6.49、Morphe Patcher 2.9.1、2論理CPUで比較した。MPPは11,837,372→11,837,120 B、未署名APKは15,472,285→15,472,257 B。外側DEX 038、両ローダー同一、helper 6,914型、メソッド参照55,980→55,983。適用4 DEXの21,247型中、上記3型と版表示のみ変更、非DEX 2,866項目は同一である。DEXの配置は並列度に依存し、余裕の少ないDEXもある。端末上の処理時間は未測定である。

リポジトリのルートから以下を使用する。cache は固定ツールを含み、dev.10 の検証済み入力がなければ再生成する。ホスト試験は Enjarify 6364dfb30f7862873b84ec5fad1d1286c526ba0b を使用した。

```sh
n=porting/revisions/v2.6.4-dev.11
python3 -B "$n/reproduce.py" --cache "$cache" --output "$mpp"
python3 -B .github/scripts/verify_android_mpp.py "$mpp" 2.6.4-dev.11
python3 -B "$n/qa/verify.py" "$cache/verified-2.6.4-dev.10.mpp" "$mpp" --cache "$cache" --applied "$before" "$after"
python3 -B "$n/qa/refresh.py" "$mpp" "$enj" "$cache/deps/ecj.jar"
python3 -B "$n/transition/qa/check.py" "$after" --cache "$cache" --enjarify "$enj"
```

実機では検索結果のメニューから動画情報を開き、初回と既存タブの復帰、更新中の形状、失敗・取消、Glass、再生継続を確認する。端末依存のSurface間遷移、共有画像、全画面のBack、選択復元、Cast実機検証は今回の合格範囲外である。
