# 日付ダイアログのレイアウト

日付確定や日付範囲の計算は既存の SearchRange.picker を使用する。日付ピッカーを表示し、既存テーマを適用した直後に fitCalendar がレイアウトパラメータを調整する。縦型カレンダーではヘッダーを含むコンテナをパネル幅に合わせる。既存の月表示に固定幅がある場合は中央に配置する。横型カレンダーの親コンテナ幅、各行の高さ、縦方向の配置を保持する。

## 再生成

1. 固定ビルド資材を展開し、既存の android.jar、r8.jar、baksmaliを用意する。
2. SearchRange.java を -source 8 相当で javac コンパイルし、D8 --release --min-api 28 でDEXに変換する。
3. baksmaliでDEXを逆アセンブルし、merge_calendar_methods.py に累積Smaliの SearchRange.smali と逆アセンブルしたファイルを渡す。
4. 累積Smaliを再アセンブルし、実APKの逆アセンブルに対して verify_applied_calendar.py を実行する。第2引数は変更前の SearchRange.smali。
5. test_calendar_layout.py はJVM上のビュー構造モデルで、縦と横、未知のOEM構成、DatePickerが存在しない場合を試験する。実際の描画は端末で確認する。

端末確認ではランキングの日付選択を開き、右端まで枠が揃うこと、前月・翌月への移動、日付確定とキャンセル、年切替を確認する。検索範囲の開始日と終了日も同じピッカーを使う。
