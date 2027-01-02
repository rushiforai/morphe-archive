# アプリ独自実装のソース所有権

フェーズ1は CommentSearch268 一族の既存 Java 正本を移管する。機能、ABI、Morphe
互換性、依存関係、版番号、公開済み資産は変更しない。過去の revision のソースと
ロックは履歴再現用として残すが、現行 canonical ビルドのプログラム入力には使用しない。

- [現行の型宣言](../canonical/2.7.1/ownership.json): 完全型名、DEX領域、公開親と最終定義の
  SHA-256、ABI宣言、既存登録、外部フック、正本、compile-only ABI、検証入口
- [現行 Java 正本](java/e/e/a/CommentSearch268.java): 稼働済みロジックをバイト単位で移管
- [所有権検査](owner.py): 同一 canonical manifest をビルドと実ソース CodeQL trace が選択。
  累積作業ビューにある履歴ソースを照合後除外し、指定した Java のみを従来の ECJ/D8
  経路へ渡す。未宣言の型、ABIドリフト、重複 donor、stub 混入、競合 overlay は失敗とする。
- [否定テスト](test_owner.py): 現行 canonical verify の追加ゲート。既存 DEX、Patcher、
  コメント検索回帰はそのまま残す。

正式版と同じバージョンの一時出力を従来 canonical ビルドと SHA-256/全バイトで照合する。
このフェーズでは実装を翻訳せず、歴史的な固定入力、既存公開ロック、app-side Kotlin
runtime、SDK、資材登録を変更しない。依存ライブラリや Kotlin への移行は別フェーズとし、
実 DEX の参照閉包、Android 8以降のABI、独立再構築および実機回帰を確認するまで完了扱いにしない。
