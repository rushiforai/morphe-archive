# dev.16 → 非公開 dev.17：Castと容量

## 実効経路

基準はdev.16 MPP（47595746…）と純正nicoid 6.49への適用APK。過去のJavaは根拠の補助にのみ使用した。GitHubの過去の関連Issue [#70](https://github.com/chikuwadon/nicoid-re-patches/issues/70)・[#77](https://github.com/chikuwadon/nicoid-re-patches/issues/77)・[#88](https://github.com/chikuwadon/nicoid-re-patches/issues/88) はクローズ済み。再投稿やIssue操作は行っていない。

- 検出：アプリのルート一覧はselector、enabled、non-default/Bluetooth、CastDeviceを絞り込み、ルートIDで selection、終了時にcallback解除。Google Play services/ローカルネットワーク権限/受信機が実際に発見されるかとは区別する。
- 受信機IDはSDK1内の実効OptionsProviderで FAB5A9D8。カスタム名前空間 urn:x-cast:com.sauzask.nicoid は送受信で維持。アプリは独自の受信機プロトコルを使用しており、既定のMedia Sessionに差し替える変更は行わない。
- 原因：SessionManager.endCurrentSession(true) は渡された個別セッションでなく**その時点の選択ルート**を終了する。旧アプリ所有ラッパーは登録開始済みかだけで実行し、別相手に切り替わったあとの終了を区別しなかった。また遅延した開始/復帰コールバックが現行リスナーを置換できた。
- 対応：アプリ所有 NicoidCastSession 1型・4メソッドのみ。実際のSDK現行セッションと、接続済みまたは開始中の所有権を照合し、現行受信先の確定前に生きたリスナーを外さない。SDK現行セッションが切り替わった後は、開始通知が欠けた場合にも新しい正当な完了通知を受ける。移行中、旧相手の終了・開始・再開/重複通知は新しい所有者を壊さない。inactive/未選択なら全体への停止を送らず、明示停止時の正当な接続中/接続後は従来の終了を実行する。
- 再生：seekToは現行動画IDを確認し、要求位置を0～動画の長さの範囲に収め（ミリ秒）、ローカル再生を起動せずCastサービスへの指示を作る（実効コード確認のみ。受信機の再生位置変化未測定）。既存キューの実効命令に対し12/12ケース。送信経路、セッション外の認証、TLS、HLSの処理は変更していない。
- ネットワークなしのHLS fixtureはdev.16適用APK、dev.17 MPP、dev.17適用APKで各10/10。相対URL、初期化片、再生時間、セグメント順位・境界、シーク用バイト範囲、同一セッションの再利用・分離・破棄を既存CastHlsの実効DEX（JVM変換）で確認。実アカウント認証・配信サーバー・受信機の再生成功を意味しない。

## 検証と容量

- 同一ホストfixture：旧アプリで823/938、修正版で938/938。通常の選択のほか、古いready/reconnect、所有者の変化、重複終了を含む。独立確認では別実装のスタブ＋実効DEX/JVMで88/88。
- 統合MPP 11,850,264→11,850,553 B（+289 B）、署名前適用APK 15,485,413→15,485,781 B（+368 B）。Cast内層sdk-1.dexは4,307,988→4,308,120 B（+132 B、30,121メソッド参照、10,558フィールド参照、6,551型参照は不変）。二重ZIPの外層に占めるCastは4,311,826→4,312,176 B（+350 B）。
- SDK閉包9,018定義中アプリのcastmigration 19/隔離済みcastvendor 6,359。4シャードのCast内および適用APK全体21,250定義に重複記述子なし。Cast SDK/MediaRouter（Google公表および現行同梱照合）は23.0.0/1.9.1。これらの再更新や、隔離済みクラスを名前が似ているだけで削る変更はしない。Manifest/resources.arsc・他の全非DEX APKメンバー、MPPの100件のライセンス/NOTICE関連メンバーは同一バイト。
- 内層STORE化を同一の元データ/順序/時刻・外層deflate9で試した。全4ファイルSTOREで+34,692 B。個別STOREでも+627/+16,148/+10,957/+8,006 B。実測上縮まないので採用しない。5～10%減は未達で、必要な機能や通知削除を代替策にしない。
- 統合版の第1 DEXメソッド参照65,533→65,535、余裕3→1。増えた2件はPageCache（admit317/saveFetched317）、Cast変更は第3DEXで参照数増なし。将来は実際の適用APKでのシャードごとの監査を継続。近接する第3DEXは65,500で変化なし。Morpheロード用外側はDEX038。アプリ実機CPU/FPS/熱の改善率は測定していない。
- 公式資料：[Google SessionManager](https://developers.google.com/android/reference/com/google/android/gms/cast/framework/SessionManager)、[Android Sender 23.0.0](https://developers.google.com/cast/docs/release-notes)、[AndroidX MediaRouter 1.9.1](https://developer.android.com/jetpack/androidx/releases/mediarouter)。全アプリの全バージョン候補やすべての依存の安全性をこのCast検証だけで保証しない。

## 実受信機での残件

1. 動作可能な受信機がある同一LANで一覧を表示し、実受信機を選んで対象動画の映像・音声・コメントを確認。
2. シーク、再生/一時停止、キューの前後移動・連続再生、画質/音量、画面遷移・バックグラウンドからの復帰を確認。
3. 可能なら別受信機へ切り替え、前の画面を閉じても新しい受信先が止まらず、現行画面から明示停止すると停止することを確認。一台のみなら一旦停止後の再接続で確認し、二台条件は未確認とする。
4. 配信元の認証切れ、実LANの機器発見、キャスト先のサーバー応答/スリープ、実際の音映同期/遅延はホスト試験や閉じたIssueで合格扱いにしない。
