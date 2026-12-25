# AMOLED ブラックの検証

Issue #19、0.3.34-dev.4。Google と Gemini は、それぞれのプロフィール → 設定から切り替える。初期値はいずれもオフ。Google APK の既定パッチ「Gemini haptic feedback setting」に含まれる。両方の APK を同じ MPP で更新する。

## 実装の確認箇所

- Gemini は以前の geminipatch_amoled_black を引き継ぐ。Google 用に geminipatch_google_amoled_black を新設した。dev.3 の共通設定がオンでも Google では改めて有効にする。scripts/emulator/test-haptics.sh は両方の初期値、独立性、別プロセスからの読み出しを検査する。
- Google は :googleapp の AndroidX PreferenceScreen アダプターで GENERAL_PAGE_LINK と ABOUT_PAGE_LINK がそろう一覧だけに追加する。新版ではこのキーとアダプターのコンストラクターを点検し、サブページへの混入や二重表示がないか確認する。Gemini の設定は既存の経路を使う。
- どちらも Google ホストを使うため、robin 配下の画面には Gemini の値を適用する。ユーザーのロック解除前は設定を読み込まない。Google ホームの背景と下部バーは別の色を参照する。17.85.20.ve では色ごとの識別用パレットで下部バーを sds_sys_color_surface_container_experiment と特定した。実験対象外の sds_sys_color_surface_container も対象に含める。
- BlackPalette はホスト APK の色リソース名から実際の ID を取得する。夜間用の背景色だけを ResourcesLoader で置き換える。APK の元の色定義、メディア、文字色には手を加えない。明るい入力欄、カード、スイッチを黒く塗りつぶさない。
- BlackTheme は Google ホストの Activity で設定を反映する。新規チャットのグラデーションは色テーブルとは別の装飾用ビュー assistant_robin_zero_state_unified_bg が描く。オフ時には追加した前景だけを外す。Gemini の Activity を作り直すと、オフにした直後にグラデーションが戻らないことがあった。
- 新版では背景のリソース名、メイン画面のクラスと装飾用ビューの構造を再確認する。Web コンテンツ、キーボード、別アプリには適用しない。

## 回帰確認

1. ダークモードで初期状態を確認する。Google と Gemini の設定をそれぞれ開き、スイッチが 1 個ずつ表示されることを確認する。
2. 片方だけオンにして元の画面に戻る。Google ホーム、下部バー、Gemini 新規チャットの背景を確認する。逆の組み合わせと両方オンでも確認し、検索欄や入力欄、タブの選択表示が見分けられることを確認する。
3. 両方オンのまま、再起動とライトモードへの切り替えを試す。ダークモードに戻して各スイッチをオフにし、元の配色に戻ることを確認する。

英語の検証用 AVD で同じ画面のオフ → オン → オフを撮影し、ImageMagick 7 で比較する。Google は 900×1800 / 340 dpi のホーム、Gemini は 720×1440 / 320 dpi のログイン済み新規チャットを使用。キーボードとダイアログを閉じて撮影する。座標や配色が変わった場合は実際の画面を先に確認する。スクリーンショットはローカルの一時領域だけに置き、検証後に削除する。

    scripts/emulator/check-amoled.sh google before.png enabled.png restored.png
    scripts/emulator/check-amoled.sh gemini before.png enabled.png restored.png

## 0.3.34-dev.4 の結果

Morphe 既定設定で Google 10 バージョン・11 入力と Gemini 4 バージョン・7 入力を処理。各 APK をインストールし、英語 UI のプロフィールから各アプリの設定を開いてオフ → オン → オフを確認した。下記は入力ごとの検証で、全組み合わせの検証ではない。

| 環境 | 対象 |
| --- | --- |
| Android 12、未ログイン | Google 17.82.15.ve 単体、17.82.15.sa、17.82.19.ve、17.84.16.ve / sa、17.85.19.ve |
| Android 14、未ログイン | Google 17.82.15.ve 分割（config.mdpi を併用）、17.85.20.ve / sa、17.86.10.ve / sa |
| Android 17、ログイン済み | Google 17.85.20.ve と Gemini 345、353、361（minSdk 28 / 32）、444（minSdk 28 / 29 / 32） |

- Google 全 11 入力でホーム #22242A、下部バーとシステムナビゲーション領域 #2C2E35 がオンで #000000 になり、オフで元に戻った。検索欄 #2C2E35 は不変。17.86.10.sa では日本語の「AMOLED ブラック」も確認した。
- Gemini 全 7 入力で新規チャット #020309 → #000000 → #020309、入力欄 #2A2C34 は不変。444（minSdk 29）では日本語の「ダークモードで AMOLED ブラックを使用」からも切り替えを確認した。テスト用アカウントで会話の送信は行っていない。
- Android 17 で片方だけオンにした両パターンを確認。Google の表示名を短縮する前に両方オンでアプリの再起動後も黒を維持し、ライトモードで Google #FFFFFF、Gemini #F8FAFC に戻ることを確認した。
- HapticsProbe は全 Google 入力で別プロセスからの設定読み出しに成功。Galaxy 実機での dev.4 と全画面の検証は未実施。

## 0.3.34-dev.3 の結果

- Google 10 版 11 入力と Gemini 4 版 7 入力で標準パッチ適用成功。Morphe Manager 2.13.0-dev.1 の標準設定で Google 17.86.10.ve は 22 件適用、警告なし。
- Android 12 の Google 10 入力と Android 14 の分割版 1 入力で、テスト用画面から設定を切り替え、ホームの背景が純黒になり、オフで元の色に戻ることを確認。全入力で振動、フィード、AMOLED の設定保存テストに合格。
- 17.82.15.ve の分割版は config.mdpi.apk も必要。ベース APK 単独では設定にかかわらず Discover のアカウント画像がなく Resources.NotFoundException が発生。画面密度用 APK を同時インストールして検証した。
- ログイン済み Android 17 の Google 17.86.10.sa と Gemini 444 で実際のスイッチを操作。720×1440 の背景座標 (8,470) で Google は #22242A → #000000 → #22242A、Gemini は #020309 → #000000 → #020309。ライトモードはそれぞれ #FFFFFF、#F8FAFC。再起動後も黒を維持した。全画面や全バージョンのログイン状態、Galaxy 実機は未検証。
