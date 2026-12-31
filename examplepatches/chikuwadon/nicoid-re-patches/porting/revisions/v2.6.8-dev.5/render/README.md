# Android 描画確認

空の作業ディレクトリで prepare.py に生成先の src を渡す。Android API 34、Robolectric 4.14.1 と JUnit 4.13.2、AndroidX Test monitor 1.7.2、espresso-idling-resource 3.6.1 を使い、src 以下の Java をコンパイルし JUnitCore e.e.a.RenderTest を実行する。ローカル検証専用であり製品の依存には追加しない。

統計の描画コードと NgWidgets269 は現行入力から取り込む。Activity 入口と日付選択を除き、端末のテーマ、翻訳言語選択、データ供給、キャッシュ、共通モーション、Glass はテスト側で代替する。3セッション、2作品、12秒のデータを使用する。NGは日本語の共通部品を単独で組み立てる。スケールは mdpi でフォントの倍率と値を変える近似であり、Android 14 の非線形な拡大率を網羅しない。

統計3画面とNG行を各4幅、3言語設定、明暗、3文字倍率で描画し、ルート寸法とチェックボックス位置を検査する。411dp標準と280dp拡大の画像を保存する。各画像の目視、実機のタブ/IME/Glass、データ移行、実際の画面遷移と操作は別途確認する。
