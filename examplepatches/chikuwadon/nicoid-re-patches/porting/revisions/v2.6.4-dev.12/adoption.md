# dev.12 継続採否台帳

ユーザーの修正依頼とdev.10引継資料を対象とし、最新dev.11の他チャット変更を保持する。既存実装済み項目はdev.8 [motion-inventory](../v2.6.4-dev.8/motion-inventory.md)、dev.9 [adoption](../v2.6.4-dev.9/adoption.md)、dev.10 README、dev.11 READMEを基底とする。以下は新規変更と未確認の境界であり、端末試験が済んだという意味ではない。

| 優先度/課題 | 採用・維持・残件 |
|---|---|
| P0 動画情報メニュー→一覧露出→動画情報 | 新規情報タブの要求を受理した時点で真の読み込みを表示するcontent領域を設ける。タイトル等の既知情報とテーマを使い、同じrootの現在の表示領域だけを遮蔽。実データを捏造しない。末尾の通信結果で既存モデルの確定経路を使い、取り消し/エラー/要求交代/所有者変更で解放する。既存メニュー閉じ時間や通信終了を移動開始の前提にしない。 |
| P0 キャッシュ復元・情報取得/parseのmain同期 | dev.11の新規要求で無用のparked検索を後に移す変更を維持。GuestWatch.watch/JSON解析は既にworker、d0生成はLooper/Handler所有に依存し無条件worker移動は不可。12 native画面、HTTP12/8、適応枠/実player2、64論理タブ、TTL/認証/明示更新/同ID別種別を維持。不要な先読みやキャッシュコピーは追加しない。|
| P0 Glass/M3/preview | pending面を可視・attach・同一root成立の場合だけGlassの既存採取元へ結合。既存スワイプ採取優先/secure/Surface/WebView禁止・ancestor循環防止・背景面の配色/予算を維持。動く動画のキャプチャはしない。 |
| P0 設定バックアップ/旧WebView/欠損メタデータ | dev.6とdev.9の既知原因・検査を維持。Android10等の端末、欠損が生じた入力/保存、実機エラー分類の証拠不足。既存の正当なセキュリティ・登録データを緩和/破壊しない。新規再現の記録が必要。 |
| P0 全画面選択復元 | global toolbar ownershipを維持。確実なstable ID/選択ownerが必要な全画面一律復元は未導入。旧View/Activityの永続化、全行無条件常駐を回避。 |
| P1 更新/Loading/行の維持 | dev.9 Pull閾値/触覚/取消/reuseとdev.11丸→角丸四角の既存glyphを維持。ニコレポの追加load開始時に既表示の同一行を再構築せず、真の状態に結び付く誤重複描画を削減。差分のない追記で再sort不要。ユーザーが明示した全更新/認証変更は既存データ無効化を維持。 |
| P1 Predictive Back | ニコ生API34の既存ownerを維持したうえ、inline情報タブの現行titleへ安全な進捗反応を拡張。元VideoBackがcommit所有者。変化したowner/route/window/secure/アニメ無効では装飾しない、API33以下は既存fallback。全画面への適用完了ではない。|
| P1 共有サムネイルとContainer Transform | 実効native y0の画像ロード世代・移動先動画ID・同じ画像の実同一性を結合する安全な契約がない。画像を推測して複製したり別動画のサムネイルを出したりしない。さらに正しい共有ticketと実機検証環境が必要。 |
| P1 Surface横断遷移 | dev.10の同一親内移動/安全なpreview維持。Surface寿命、音声、コメント、動画再生継続が実機立証できない状態でキャプチャ/付替えを追加しない。通常/全画面/小窓/miniの完全な連続移行は未導入。|
| P2 設定/プレイリスト | 同一設定表示構築中の翻訳・正規化の反復を抑制し、同一カタログで既取得の件数索引を再利用。意味・順序・unknown値を変えない。|
| P2 その他のExpressive/スクロール/全行diff | 現行View・既存gesture ownerの挙動を尊重。全画面BottomSheetや検索Container Transform/Stretch/バー収納を推測で追加しない。個別のstable ID/既存処理所有/実機応答性の成立時に段階実装。 |
| 性能/容量/コンテキスト | 既存ヘルパー・小さな新規型のみを採用、旧再現入力と検証を保持。固定splicesを利用、依存の新規追加なし。JVM比較・操作の処理数を端末フレーム時間/Jank/通信/電力に読み替えない。 |
