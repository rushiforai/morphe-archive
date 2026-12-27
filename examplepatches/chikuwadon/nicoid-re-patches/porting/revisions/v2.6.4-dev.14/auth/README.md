# 認証セッションの共通化

純正の `d0.run` で「ログイン確認中」が出るのは、動画再生/動画情報/小窓/Cast/キャッシュなどのローダーが個別にCookieStoreを用意するときである。保存済みCookieの復元だけでも同じ表示が出ていた。これはパスワードを毎回送信していることを意味しない。

現行の実効APK 4 DEXを走査し、`d0` 生成7入口、`v0.h(Context)` の直接呼び出し7入口、`VideoDetails.initializeCookies` 18入口、`VideoDetails.cookie` 22入口および既存SessionCookie/SessionCookies194の呼び出しを確認して改修した。実際の認証が必要な投稿・フォロー操作・限定コンテンツのアクセスをログインなしにする変更ではない。

- `SessionCookies194` を共通境界とする。保存済みCookieは正当な現在のセッションに照合し、復元済みstoreを同一世代で再利用する。以前の画面のpreferred storeは無条件に優先しない。Cookie存在はサーバーでのログイン成功証明ではない。失効Cookieを保存値から繰り返し復元しない。
- `v0.h` の全直接/反射利用経路から共通境界を利用する。通常の保存済み復元時は認証通信もパスワード読込みも不要。保存なしの通常のlegacyログインのみ、既存公式アカウント経路をworkerで利用し、同時要求は集約。既存25分検証条件、無効設定、失敗を維持し、明示的なログイン操作は省略しない。資格情報は実ログインに必要な時だけ取得し、長期保管・ログ出力・生のキャッシュキー追加なし。
- ローカル復元/guestでは純正d0の確認文言を出さず、実ログインが必要なら既存文言を表示。確定エラーは隠さない。実際のsso/WebView/明示ログインやMFAのUIは維持する。
- ログイン明示結果の保存、logout、Webログインcaptureを同じ短時間の保存/世代境界へ接続。アカウントの切替、保存セッション変更、nologin、真正の認証失効時は世代更新。旧store/旧認証情報の再利用を防ぎ、ネットワーク待ちでUI側の短い状態ロックを保持しない。別アカウントの遅延legacy login完了は保存しない。既存ユーザーのCookie形式・許可host・TLS境界は維持する。
- `VideoDetails.request` は既存の通信許可とCookie有無条件を維持。認証付きHTTP/JSON meta 401の場合のみ、その要求が同じ現世代の真正なセッションであることを確認して失効させる。403・一般通信障害をログイン失敗に置換しない。Watchにおいても公式HTTPS原点/port/userinfo/path・実際のCookieを再照合、旧応答の保存を拒否する。旧世代domand cookieの書き戻しを防止し、一般媒体URL/Cast再生を401だけで強制ログアウトさせない。
- 純正d0の主な結果callback/コメント開始、inline情報workerのUI受け渡し、投稿者メニューの前後世代確認を追加。既存raw動画情報cacheは世代に合わないものを次回参照時に破棄し、明示login/logoutでは破棄/既存PageCache更新。DETAILS lockとsession lockの逆順保持を避ける。
- 新規の投稿者ID cacheは公開情報のみ、旧認証済みJSONをアカウント横断で共有しない（creator/README.md）。旧来の非同期UI callbackを全て新しい型に一括置換する変更ではない。複数Activity同時account switchにおける既存のshortDetailsダイアログなどはTask.cancelled/isShowingによる取消と新request返却時guardに依存する狭い競合余地があり、実機確認対象とする。

## 検証区分

独立hostで実効DEXからsession 145条件、共通request transport 23条件、Watch 11条件を実行。保存済/並行復元、真正期限切れ、HTTP401/403、stale 401、auth headerなし、通信失敗、明示logout・切替・Web login late callback、legacy credential変更、公開/限定取得の境界、旧Cookie書戻しをsynthetic fixtureで確認した。現実の利用者の資格情報やCookieを取得・使用した検証ではない。同一synthetic設定100回の実効保存済分岐比較では復元100→1回、通信はいずれも0回であった（hostカウンタ）。

端末で既存ログイン済状態、guest、Cookie切替/logout→login、期限切れ/限定動画、フォロー操作、コメント、Cast、WebView、動画再生/バックグラウンドの継続、アカウントが実際に変わった複数ウィンドウを確認する。ネット接続の往復時間やログインサーバー実アクセス、端末描画、電池/熱は未測定。
