# NG・コメント検索のホスト操作試験

空の作業ディレクトリで本ディレクトリの `prepare.py src` を実行し、生成されたJavaをソースレベル8・UTF-8でコンパイルする。Robolectric 4.14.1、Android API 34、AndroidX Test monitor 1.7.2、espresso-idling-resource 3.6.1、JUnit 4.13.2、製品と同一のRE2/Jを使用する。Robolectricのオフライン実行用SDKを用意し、`org.junit.runner.JUnitCore e.e.a.NgInteractionTest` を実行する。依存とPNGは検証用でMPPや公開キャッシュに含めない。

実際のNG管理、コメント検索、コンテンツフィルターのソースを加工せず読み込む。リストのヘッダー付き長押し、IMEが占有する画面と6通りのバー位置、選択/解除、正規表現、検索中データ更新時のアンカー復元、保存後と通信失敗時の状態をUI経由で確認する。設定を保持するチェックボックスは実際のAndroid CheckBox。標準配置のNG一覧1枚を実際にレイアウトして `ng-manager.png` に描画する。

ネイティブSDKでのホスト描画であり端末検証ではない。実際の機種・キーボード・アカウント接続やサービス、ガラスぼかしは使わない。IMEの可視矩形、ストックのフラグメント/アダプタ境界、アカウント通信失敗、テーマとガラスの基盤のみフィクスチャで置換し、6配置の計算式には実運用と同一のAppBarLayoutMath202を使う。
