# v2.6.4-dev.5: 一覧スクロールとGlass背景の同期

基準はdev `f950d8087ff0ef3ed66afd95ab02cdb6ba0b4d56` と、同一コミットで検証した dev.4 MPP（SHA-256 `20633da8e946e5dae50e40776c42153069f717d865e91686792041766abbb811`）。純正nicoid 6.49対象の非公開候補である。

## 原因と変更

`SelectionSurface263` はタブ/複数選択バーに使うDrawableである。従来は一覧の移動を検出しても、最後の背景取得から140msが経過するまでキャッシュを再表示し、遅延再描画で更新していた。120Hzの表示では更新前の画像を最大約17フレーム見せ得る。画面報告の段階的な背景の移動と一致する。

Androidの公開フレームワーク実装では、AbsListViewはスクロール位置の変化でOnScrollChangedを通知し、ViewRootImplはハードウェア描画の記録前に通知を配送する。

- [AbsListView](https://android.googlesource.com/platform/prebuilts/fullsdk/sources/android-29/+/refs/heads/main/android/widget/AbsListView.java)
- [ViewRootImpl](https://android.googlesource.com/platform/frameworks/base/+/f80ef9353004370127736a674f5cf1b76cf4fd55/core/java/android/view/ViewRootImpl.java)

`glass/apply_smali.py` はdev.4の実効型の固定SHAを確認し、次の変更だけを適用する。

- スクロール/レイアウト通知から行のinvalidateを即時要求し、次のDrawable描画までの重複通知を統合する。
- dirtyの場合に現在の一覧を同期取得する。時刻制限、遅延Runnable、周期ポーリングは廃止する。描画でdirtyが消費された後の通常再描画はキャッシュを使う。
- サンプル位置の変更、再bind、可視状態の復帰、取得例外後では以前の画素を再利用しない。
- 上下タブと選択バーの配置、操作、既存M3モーション、Glassの色/強度/合成式、最大144×48解像度、450ノードの静的描画判定、資産、ライブラリ、secure/電力/旧OSのガードは変更しない。非表示の別ペインや動画Surfaceの新規キャプチャは行わない。

同期取得は、動く一覧で時刻制限より多くの既存ぼかし処理を実行する。低解像度の同じバッファを再利用し、静止時は再取得もタイマーもない。端末のフレーム時間・電力・見た目を確認するまでは、全端末での描画高速化、120FPS保証とはしない。

## 版別の検証

`reproduce.py` は固定dev.4を使用するか、固定の公開v2.6.3を起点としてdev.3、dev.4を順に再生成してから2型だけ（Glass/版表示）を置換する。外側Android DEX038、デスクトップ側ローダー、残るMPPメンバー、型数を維持する。独立の `qa/verify.py` と固定候補SHAを必須とし、CIの開発中MPPの公開/配信は行わない。

```sh
r=porting/revisions/v2.6.4-dev.5
cache=/tmp/nico-verified-inputs
out=/tmp/patches-2.6.4-dev.5.mpp
python3 "$r/reproduce.py" --cache "$cache" --output "$out"
python3 .github/scripts/verify_android_mpp.py "$out" 2.6.4-dev.5
python3 "$r/qa/verify.py" "$cache/verified-2.6.4-dev.4.mpp" "$out" --cache "$cache"
```

JDK 21/Python 3.11以上。純正APKと署名鍵は配布しない。端末ではランキング/検索/履歴/プレイリストの上下タブにてゆっくり→連続フリック→逆転→停止、画面回転/分割、選択開始/終了、再生画面との往復を確認する。ライト/ダーク/AMOLED、Glass ON/OFF/強度、節電、端末の標準/高リフレッシュレートを区別する。記録動画の背景追従と実際のFrameTimelineを別に比較する。
