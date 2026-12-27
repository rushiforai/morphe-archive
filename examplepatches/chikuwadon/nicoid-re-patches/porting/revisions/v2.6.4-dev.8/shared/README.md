# Shared motion scheme

MDC Motion のFast/Default/Slow spatial/effects。対象の実装は既存Viewと軽量Glassであり、Composeの `MotionScheme` ウィジェットそのものではない。MDCの公開トークンを利用した閉形式。Fast spatial 800/0.6, effects 3800/1、Default 380/0.8,1600/1、Slow 200/0.8,800/1。既存のDefaultと状態Trackの動作は変更しない。Spatialは限定的なovershootを許容、Effectsは単調で0..1。旧コードの420msのボタン形状フィードバックを180msに短縮する。透明度の範囲、色、押下・選択・クリックの契約を維持する。

`startEnabled` はシステムアニメ、有効表示、読み上げのタッチ探索、省電力を開始時に検査する。毎フレームのIPCを避けるため既存 `enabled` は省電力サービスを新規照会しない。値設定も含め開始時の抑制を即時最終状態と区別しない。API26未満では即時、API26以降はareAnimatorsEnabledに従う。`duration(View,long)` はViewのlegacy Animationだけに使用し、公開Settings.Globalの倍率0～10に従う。不正や読み出せないときは0。ValueAnimatorを二重に調整しない。

`test_scheme.py BASELINE_MPP CANDIDATE_MPP ENJARIFY ECJ` は実効DEXの曲線を比較する。テストは7,067サンプル（3,063既存のDefault/indicatorの一致および4,004追加曲線）、電源セーブ、旧OS、無効化、タッチ探索、非表示、detach、例外、0/0.5/1/2/10倍の時間倍率、異常倍率を含む。120回のフレーム側enable確認では電源サービス読み取り数が増えない。Androidの実機性能を表すものではない。

正本はレビュー済みのハッシュ固定deltaであり、Javaは共通曲線の可読ソースである。
