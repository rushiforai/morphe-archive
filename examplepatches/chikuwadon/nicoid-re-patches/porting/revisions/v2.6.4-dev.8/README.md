# v2.6.4-dev.8: Material 3 Expressive モーション拡充

純正nicoid 6.49向け非公開検証候補。基準dev.7の公開条件を継承し、main・タグ・正式/dev公開・配信情報・自転車ランv2.0は変更しない。追加依存なし、単色テーマ・軽量Glass・既存機能と操作を維持する。

- 共通Spatial/Effectsの高速・低速曲線、legacyアニメ倍率、省電力開始時ガード。既存形状反応を420→180ms。デフォルト曲線とFAB/ダイアログの既存所有者は維持する
- 再生/一時停止のglyph変形、丸型直線シークのつまみのみ滑らかに12→16dp、小窓の操作パネル表示と既存サイズ切替の補間。再生/シーク要求は同期、Surfaceやコメント/慣性設定は変更しない
- 設定/一覧・プレイリスト階層の局所表示、タブ復元通知、複数選択操作部の入り方を改善。Glassの採取対象/Insets/既存座標は保持する
- Split Buttonの矢印だけが開閉に応答。ガラスの面自体を回転させない。検索の件数/選択件数の即時表示、ニコレポ検索入口、同値検索候補通知の抑制、プレイリスト並べ替えの中断・再目標化と走査の軽量化

各laneの詳細・再現可能試験は [shared](shared/README.md)、[player](player/README.md)、[navigation](navigation/README.md)、[controls](controls/README.md)。添付方針の**全対象**と採否、公式資料は [motion-inventory.md](motion-inventory.md) に記録した。

| 同一純正6.49・Patcher 2.9.1 | dev.7 → dev.8 |
|---|---|
| 配布MPP | 11,821,500 → 11,826,918 B (+5,418 B、+0.046%) |
| 未署名の適用後APK | 15,459,645 → 15,463,653 B (+4,008 B、+0.026%) |
| 適用DEX数 / 全クラス | 4 → 4 / 21,235 → 21,240 |
| 適用DEXのmethods参照数 | [65,514, 18,576, 65,536, 28,470] → [65,535, 18,552, 65,535, 28,505]。全て65,536以下 |
| 新保守ソースの重複排除 | 24型の完全ドナー866,208 B相当 → 差分+新規定義86,640 B (−90.0%)。ソース格納形態の比較で、実トークンや製品サイズの削減率ではない |
| プレイリストの指位置判定（実DEXホスト） | 同じ2,800入力で挿入位置全一致、getChildAt呼び出し28,259→18,271 (−35.3%)、drag毎の一時float配列1→0 |
| 共通ボタン・曲線 | 既存形状状態変化の指定時間420→180ms。実効デフォルト曲線3,063サンプルは完全一致、新曲線4,004を検査 |

新しい大規模アニメーションライブラリは含めない。新規の実効helperは5型だけ、残りは目的を限定した置換。最終APKのDEX参照容量はPatcherの自動配分結果であり、クラス毎の固定配置を仮定しない。端末のフレーム時間・GPU/CPU全体・電力・発熱・長時間安定性の比較は未測定。旧Android/特殊画面/外部Cast機器の実機動作も未確認。

## 再生成・回帰

`overlays.json` の各型は、旧定義SHA、行差分SHA、復元後の定義SHAで正確に固定する。差分は親の行番号を使い、曖昧なpatch/fuzzを許さない。追加型は完全なSmaliを持つ。親MPP固定・表示版・型定義以外に必要なローダー変更は2件のみ：`LegacyOkHttpPrune262` の既存のmandatory registryへ新規5型を追加（正確に1,352→1,357）。初回の実Patcherは未登録5型を厳格に拒否したためこの既存経路に登録した。Castの既存SDK、クラス一覧、認証・セキュリティ、fail-closed検査は一切緩和しない。Android root DEX038とホスト.classを対に更新する。

```sh
r=porting/revisions/v2.6.4-dev.8
cache=/tmp/nico-verified-inputs
out=/tmp/patches-2.6.4-dev.8.mpp
python3 -B "$r/reproduce.py" --cache "$cache" --output "$out"
python3 .github/scripts/verify_android_mpp.py "$out" 2.6.4-dev.8
python3 -B "$r/qa/verify.py" "$cache/verified-2.6.4-dev.7.mpp" "$out" --cache "$cache"
# 必要なら同一純正入力・Patcherで作った両APKを --applied DEV7_UNSIGNED.apk DEV8_UNSIGNED.apk に指定する
```

受入確認は既存の端末で普通にMorphe Managerから純正6.49に適用する。通常/横画面/全画面/小窓/ミニ、連続再生中の再生一時停止・シーク、タブ上下、追加/閉鎖/復元、設定とプレイリスト階層の往復、連続タップ、リスト高速スクロール、複数選択、Split連打、検索とIME、一覧押下、ガラス風ON/OFF、アニメーション0/標準/縮小、テーマ、拡大文字およびTalkBack、回転/分割を確認する。実機に不具合が出たら設定や保存データを消す前に、入口・端末API・設定・現象を記録する。純正APK、適用APK、検証鍵は配布しない。
