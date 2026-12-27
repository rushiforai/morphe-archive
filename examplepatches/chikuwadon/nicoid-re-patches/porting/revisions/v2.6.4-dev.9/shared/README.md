# P0: スワイプ中と確定後のタブガラス更新

旧 `SelectionSurface263` はスクロール・グローバルレイアウトと描画時の一覧矩形から更新する。一方 `TabPager233` の静的画像プレビューは子Viewのtranslationだけを変える。旧一覧の矩形・スクロール・レイアウトが変わらないフレームではdirtyにならず、ガラスが古い一覧を示していた。元の一覧が背後で表示されたままなので、dirtyだけでは可視プレビュー合成とは一致しない。

- `swipe(bar,stage)` は本来のタブバー背景がSelectionSurface263のときだけ、既存の静的preview stageを採取元候補にする。既存のFrameLayout/tag、同一root条件を確認し、別windowのView/不明なViewは受け取らない。
- 実際の採取は以前と同じ `list()` のsecure/描画可否/非表示/Media・WebViewを含むsubtree拒否、座標・clip・共通ぼかし処理。新規画面キャプチャや動画Surface取得を追加しない。
- translation確定後の通知を従来のdirty/resolveへ集約し、描画待ちの間はinvalidateを一度だけ送る。サイズ不変ならBitmap/Canvas/画素配列を再利用する。null同士のclearでは新規描画を要求しない。
- stage終了で元の一覧源へ戻す。通常のタブ切替確定時は `refresh(bar)` で新しいsourceを取得する。detach/背景変更/停止時は従来の参照解放にstageも含める。
- stageとバーの矩形が実際に重ならない場合、従来のsolid系fallbackを使い、古い別の画面を採取しない。動画の既存Surface分岐は変更しない。

## 実効DEXホスト比較

前年のdev5用Glass実DEXテストダブルを継承する。前回の共通blurは変更なし。

`python3 -B test_swipe_glass.py SUBJECT FIXTURE ENJARIFY ECJ MODE`（MODEはbaseline/candidate）。基準/候補で同じ仮想60/90/120Hz各2秒、1フレームあたり6移動通知を投入。描画元と画素・採取回数を確認。

- 旧版540/540フレームは旧一覧を示し、新版0/540。候補の新578チェック成功
- 1dirtyフレームに採取1回/無効化1回、同じ時刻のclean再描画では採取しない。サイズ不変で追加Bitmap生成0
- secure/unsafe/foreign root/hidden/commit/取消/Glass OFF、従来39チェック・仮想フレーム6,537チェック成功

これは実効DEXのホストモデルの結果であり、実際の端末でのJank・フレーム時間・上下タブと選択/復元バーの重なり・映像とスワイプの同時動作の測定ではない。
