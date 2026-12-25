# Google ホームの Discover 表示設定

Issue #19 のフィード非表示。0.3.34-dev.2 の検証メモ。アプリ名の対応は dev.1 を引き継ぐ。

## 仕様

- Morphe の標準選択「Gemini haptic feedback setting」に含める。既存の選択を維持するためパッチ名は変更しない。Google APK に組み込まれ、Gemini の設定画面で「Google のフィードを非表示」を切り替えられる。初期値はオフ。31 言語のラベルを用意した。
- 対象は Google アプリのホーム。Discover の記事や未ログイン時のカードをまとめて隠す。検索結果、アカウント設定、Android ランチャーの左側の画面、Google 側の Discover 設定や記事を取得する通信は変更しない。
- Google プロセス間で設定を共有するため、既存の保存処理を利用する。キーは geminipatch_hide_google_feed。Google のホームが再びフォーカスを得た時点で読み直す。非表示中だけホームの引っ張り更新を抑え、オフまたはビューの切り離しで元の状態に戻す。
- 新版では discover.streamui.impl.SwipeRefreshView.onAttachedToWindow() と googleapp_homescreen_container_view_id を照合する。googleapp_homescreen_discover_fragment_view_id と検索ヘッダーが別のビューであることを確認する。検索結果用の SwipeRefreshView は別クラス。リソース ID の数値、画面の文言、アカウントの有無には依存しない。

## 次回の回帰確認

1. 全 Google 入力に標準設定でパッチを適用する。scripts/emulator/test-haptics.sh にエミュレーターのシリアル番号とパッチ済み APK を渡す。初期オフ、オンの別プロセスからの読み込み、オフへの復帰、両振動設定の独立性を検査する。
2. ログイン済みの検証用 AVD で Google ホームに記事が表示されるのを確認する。元の AVD を維持する場合は -read-only -no-snapshot で起動する。両 APK を同じ MPP で更新する。
3. Gemini のプロフィールから設定を開き、アイコン非表示の下にあるフィードのスイッチをオン。元の Google ホームに戻って記事だけが消えたこと、アカウントメニューと検索欄が開くことを確認する。Google アプリを終了して再起動しても非表示のままか確認する。
4. オフに戻し、そのままホームに戻って記事の再表示を確認する。dumpsys activity top の上記フラグメントの可視性は V → G → V。記事取得が成功している状態では CARDS_FULLY_RENDERED も確認する。画面の内容やアカウント情報は記録しない。
5. 未ログインでもオンで案内カードが隠れ、オフで復帰することを確認する。既存の [未ログイン時の処理](discover-signed-out.md) を維持する。

## 0.3.34-dev.2 の結果

- Android 17、Google 17.82.19.ve、Gemini 361、microG 7.6.1 のログイン済み環境で実際の設定画面から上記を確認。記事取得成功、オンで非表示、再起動後も維持、オフで再表示。Google の検索入力とアカウントメニューも確認した。
- 未ログインの Android 12 で 10 入力、Android 14 で API 32 以上を要求する 17.82.15.ve の別 APK 1 入力を検証。合計 10 バージョン 11 入力。テスト用の画面にパッチのスイッチを生成して切り替え、Google ホームの実際の表示状態を確認した。17.86.10.ve では検索結果の表示も確認した。
- 全 11 入力で振動設定とフィード設定の保存テストに合格。Morphe Manager 2.13.0-dev.1 の標準設定で 17.86.10.ve に 22 パッチ適用、警告なし。
