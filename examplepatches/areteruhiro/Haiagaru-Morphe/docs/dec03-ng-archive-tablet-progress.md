# 2026-12-03 IDなしNG・アーカイブ・タブレットジェスチャー

- HiddenIdNgのスレURL解決をResponseArchiveEntry.snapshot（名前/日時/本文も読む）からURL getterだけへ分離。判定に不要なフィールドによる失敗を避ける。
- 242のキャッシュ再表示ではDAT-result constructorを通らない場合に備え、ReadingPosition.registerからloaded source/boardを再結合。初回描画前の反映と226経路の追加検証が残る。
- 検索はidxとスレIDフォルダ直下のdatを除外。単独のアーカイブdatはスレ実体なので維持。フォルダ名の形式や検索対象の回帰確認が残る。
- タブレットモードON/OFFを標準ジェスチャー登録画面へ追加（3版共通、初期未割当）。既存FoldLayoutの表示切替を利用し、自動折りたたみ切替はOFFにする。入力中/焦点なしは操作を止めて案内する。
- dec03-current-compileは成功。最新追加分はdec03-reopen-compileで確認中。実機未接続、未公開。
