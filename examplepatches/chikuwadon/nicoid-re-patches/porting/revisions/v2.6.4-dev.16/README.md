# v2.6.4-dev.16 — 共通読み込みのアウトライン形状復元

固定dev.15（7633069db8f9483be6477610ec3a0680daa5f717 / SHA-256 `f67545c6cf0a2da14bf0c0cdb7a55ef9bfdec796ee4cd1f21b3381bd8ea918e9`）を基準とする。純正nicoid 6.49向け非公開検証候補であり、正式/dev公開・main・タグ・配信情報は変更しない。

## 復元と適用範囲

- 提供録画の更新中の輪郭・中央点を、dev.9（4ab0cba1、`controls/src/RefreshMotion264.java` のloading分岐）と照合した。dev.11の塗り形状変更以前の実装である。
- dev.14の全画面共通 `LoadingMotion314.glyph` だけに旧描画式を移植。1,400ms、90度対称回転、FastEffects、半幅 .27×(.83+.17×進捗)、角丸係数 .55+.45×進捗、線幅 .059、中心点半径 .044 を維持する。輪郭はSTROKE、中心点のみFILL。係数は描画領域短辺に対する比率である。新しい依存、グラデーション、View、Animator、クラスを追加しない。
- 既存 [dev.14の適用経路](../v2.6.4-dev.14/loading/README.md) は変更しない。Pull-to-Refreshと通常の不定進捗（動画情報、再生、投稿者、ニコレポ、一覧、WebView、対象ダイアログ等）で統一する。引き下げ中の矢印・閾値・触覚・キャンセル、実際の進捗/シーク/バッファ範囲、SDK/OS所有表示は維持する。
- 認証、セッション、通信、再生、タブ、表示ライフサイクル、テーマ、アニメーション無効時の静止表示、前版のART修正を維持する。実効変更はglyphと版表示の2型のみ。外側DEX038、cleanup指紋、第三者資源は完全同一。
- 実際の描画コマンドは輪郭と点の2回（dev.15は塗り形状1回）。毎フレームの割り当て、再描画周期、レイアウト走査は追加しない。端末でのGPU/CPU/フレーム時間は未測定。

## 検証

```sh
n=porting/revisions/v2.6.4-dev.16
python3 -B "$n/reproduce.py" --cache "$cache" --output "$mpp"
python3 -B .github/scripts/verify_android_mpp.py "$mpp" 2.6.4-dev.16
python3 -B "$n/qa/verify.py" "$cache/verified-2.6.4-dev.15.mpp" "$mpp" --cache "$cache" --applied "$before" "$after"
python3 -B "$n/qa/loading-probe.py" "$after" "$enjarify" "$cache/deps/ecj.jar"
python3 -B porting/revisions/v2.6.4-dev.15/qa/playback-stream-probe.py "$after" "$enjarify" "$cache/deps/ecj.jar"
```

- 固定MPPを再生成しSHA一致、純正6.49にMorphe Desktop 2.8.0/Patcher 2.9.1で適用。全140 MPPエントリ・9内包DEX、4適用DEXの全クラス、非DEX資源、認証レジスタ3箇所を照合する。対象外スコープの変更は拒否する。
- 実DEXのJVM変換と既存Androidテストダブルで、172ライフサイクル条件、8,036形状/サイズ/位相/色・透明度条件、18通信条件を確認。形状式試験は既存の線形テスト用Interpolatorを使用しており実機FastEffectsの描画測定ではない。候補の実Interpolator呼出しは保つ。
- MPP 11,850,264 B（dev.15比+76 B）、署名前APK 15,485,413 B（+136 B）。候補ハッシュは [candidate.sha256](candidate.sha256)。実機での読み込み、回転、完了時の消失、アニメーション倍率0、ダーク/AMOLED・テーマ切替、動画再生中の状態等は要確認。Android 8のMorphe実機読み込み、Android 17のGPU描画は未実施。
