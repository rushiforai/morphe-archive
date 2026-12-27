# dev.18以降: 同一画像が実際に描画された場合だけの共有サムネイル局所遷移

## 適用範囲
元の一覧（native b0）から新しい動画情報タブへ、元の実画像と同じ実Bitmapが受信側にも描かれる場合にだけ、受信サムネイルの大きさ・位置を小さく補間する。従来の画面入口/LoadingMotion314は維持する。拡大は0.90→1、位置差は各方向最大8dp、既存fastSpatial・140ms tokenを使用。全面的なContainer Transform、前段階での共有画像描画、再生Surfaceをまたぐ遷移ではない。

## 実コードから確認した制約と所有契約
- native b0.getViewはrow tag=動画ID、ImageView tag=thumbnailキー。別動画IDでrowを再利用せず再inflateする。一方y0$d.runはキーを確認して描画し、y0.iに「ロード完了キー→実ImageView」を記録後、画像tagを空文字にする。したがってURLタグだけ、UI座標だけ、見た目の一致だけでは共有してはならない。
- リクエスト発行に成功した時だけ、実際に見えている現行Host.body内を探索（最大80 view、1リスト、40行）し、b0 adapterと所有Activity・表示中の唯一の行、adapter位置・item identity、動画ID、HTTPSの限られた公開CDNキー、ネイティブロード完了map、ネイティブBitmapキャッシュ、実描画Drawableの同一Bitmap・immutable・generationId・全可視領域を確かめる。どれか不明なら何もしない。BitmapやActivityを新たに保持し続けない（弱参照）、画像保存・複製・画面キャプチャ・URLへのアクセスなし。入力キーはquery/fragment/userinfo無しの正確なHTTPSキーだけ。URLをログ出力しない。
- native動画情報の画像取得メソッドはロード開始時のImageView tagを文字列として捕捉。実際のnative setImageBitmap完了コールバックにそのキーと弱いFragment所有参照を引き渡す。サムネイルだけを対象とし、アイコン等には適用しない。元画像のタグの空文字仕様、画像取得、decode、setImageBitmap/visibilityの順序は保つ。
- 受信時に現在controller/fragment/実マウント/動画ID/要求世代/コンテンツの祖先・同一画面所有者が一致した場合だけ、元adapter位置のitem実体、row/video ID、URI、元のloader receipt、元と受信の実Bitmap identity/generationId、受信画像のbundle URI/動画ID、公開CDNキーを照合。最大800ms・一度だけのトークンで、実受信画像のない時に古い画像を表示しない。通信・詳細レイアウトの完成を遷移開始のために待たない。実定義とキーが一致しない高解像度別URI、.M変種、別Bitmap、コールドロード、未計測、回転・所有変更等は従来の入口のまま。
- secure、省電力/モーション抑制、既存の画像アニメとの競合、前面owner不一致、キャンセル、別タブ移行で採用しない。受信側のImageViewだけにfillAfterなしのAnimationを付与。描画ごとに所有世代、ウィンドウ、現在の画像キー/Bitmap世代、接続/可視・モーション設定を検査。失効時はidentity matrixで終了し、detach時に自身のAnimationのみ解除する。Bitmap作成、行ごとのbind hook、常時Tickerや新ライブラリは追加しない。

## 差分適用
dev.18適用済みAPKの実効クラスと実payloadの対象メソッドが等しいことを照合。**payload-after**を投入する。実APK版のcontrollerは後置フックで別メソッドが変更されており、誤って全定義を取り込まないこと。

| Payload | Type | Scope |
|---|---|---|
| nicoid/helpers.mpe | VideoTabInlineController248 | queueRequest248/cancelへのhookとthumbnailOwner319 |
| nicoid/helpers.mpe | SharedThumbnail319 | 新規1型 |
| nicoid/method-delta.dex | NicoidVideoInfoFragment | a(ImageView)のロード開始キーを保持 |
| nicoid/method-delta.dex | NicoidVideoInfoFragment$k | stock既存型をdeltaへ新規投入。既存field/constructor/run保持、弱所有参照/キー追加、実描画完了hook |

既存のregistryに新helper追加1型を明示し、Patcher2.9.1の実際のnative変更とDEX参照数/全型整合を必ず検証する。第1DEX空きが少ないため、この工程で問題が生じれば無理に統合しない。

## 検証
dev.18実効4クラス/対象payloadからsmaliを作成しDEX再アセンブル。実SharedThumbnail319 DEXをJVMに投影、View/Bitmap/OS/動画オーナーはダブル。76件：両端一致・採用、20種類の元拒否、20種類の受信拒否、7種類の進行中の失効・detach、終了identity、再利用不能、一度だけ。コードを検証したもので端末描画やFPSではない。出力:
```
PYTHONPATH=<enjarify-root> python -B qa.py <candidate helper dex>
Actual shared-thumbnail helper host checks=76
```
実機: ランキング/検索など、実際にサムネイル読込済み一覧のメニューから情報へ。通常入口アニメを阻害しない、採用時に小さな自然な継続、コールド/別解像度は通常表示、戻る/タブ切替/連打/回転/分割/設定OFF/Glass ON/OFF/TalkBack/省電力、動画再生中の映像・音声・コメント継続。実機における同一URI・Bitmap成立率、ヒット有無、見栄え、Jank/FPSを未測定のまま成功と報告しない。実機で採用経路がほぼないなら強い共有要素効果を名乗らない。

参考: [Android View Animation](https://developer.android.com/develop/ui/views/animations/view-animation)、[Android Transition](https://developer.android.com/develop/ui/views/animations/transitions)、[Material Components Motion](https://github.com/material-components/material-components-android/blob/master/docs/theming/Motion.md)。
