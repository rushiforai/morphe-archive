# microG の選択と更新案内

更新の確認は Google 側の MicroG Account Permissions が行う。接続先の系列を変える場合は Google と Gemini を同じ設定で再パッチする。

## 判定と再確認

- 同じプロファイルで有効な microG の versionName と、[配布元](https://github.com/MorpheApp/morphe-microg/releases)の直近100件のうち同じ系列で最も新しいタグを比較する。7系は安定版のみ、8系は開発版も含む。0.x 系、形式不明、ドラフトは対象外。
- Gemini の MainActivity 作成時に別スレッドで確認する。成功時は24時間キャッシュし、失敗時は1時間以上あけた次の起動で再試行する。定期実行サービスは使わない。
- Google クローンの morphe_microg_updates（8系は末尾に _morphe8）に次回判定時刻 nextById、取得済みの latest、ユーザーが閉じた版 seen を記録する。権限説明中や画面破棄で見えなかった場合は既読にしない。
- 配布元がタグ形式やパッケージ名を変えたら MicrogUpdates.java と scripts/java/VerifyMicrogUpdates.java を見直す。ビルド時に数値比較の境界と不正なタグを検査する。APK ごとの組み込みは VerifyPermissionSetup.kt で確認する。

## 2026-12-12 の検証

Google 対応全10版に既定設定で適用し、各 APK で起動時の呼び出しと更新ダイアログの組み込みを検査した。画面検証にはアカウントのない専用 Android 12 エミュレーターと Google 17.82.19.ve.arm64、Gemini 1.0.1029085851 を使用した。

1. microG RE 7.5.0 から実際の配布先に接続して 7.6.1 が案内され、View update でブラウザーが起動した。Chrome 初期設定以降は未確認。
2. 7.6.1 に更新後は既読情報を消しても同版の案内は出なかった。
3. テスト端末のキャッシュだけを架空の 7.10.0 に変更すると、7.6.1 から更新案内が出た。Not now の後は再起動しても再表示されなかった。
4. キャッシュを空にし通信を切った状態で起動した。取得失敗時は次の試行時刻のみ記録され、誤った版は保存されなかった。

アシスタント表示の試験については [別の記録](assistant-overlay.md) を参照。

## 同じプロファイルに microG RE がない場合

起動ごとに現在のプロファイルだけで判定する。AndroidManifest の queries は Google App Manifest Tweaks で追加する。NameNotFoundException だけを「見つかりません」とし、無効なら別の案内を出す。どちらも GitHub に問い合わせない。閉じた状態を unavailable と remind に保存して24時間抑制する。状態が変わればすぐ案内を切り替え、有効になった時点で抑制を解除する。

Android 12 の専用テスト環境で microG RE を外すと、修正前はログイン要求だけだった。修正後はフォルダ内のインストール案内が表示され、ボタンで Chrome が起動した。再起動すると同じ案内は出なかった。7.5.0 をインストールして無効化すると、無効である旨とアプリ情報へのボタンが表示された。ボタンから microG RE のアプリ情報に遷移したが、この環境では有効化ボタンがなかった。無効化した手段で有効に戻して Gemini を開くと、7.6.1 の更新案内に切り替わった。セキュアフォルダそのものでは未検証。

## v0.3.22

- 公開候補の MPP を対応 Google 全10版に既定選択で適用し、VerifyPermissionSetup で起動時の呼び出しと案内の組み込みを検証。更新確認の DEX は画面検証版と同一。
- Gemini の起動先パッチは前版から変更なし。345 と 361（2 バリアント）を再パッチし、332 と 353 は元 APK が手元になかったため以前のパッチ済み APK を使用。いずれも VerifyGeminiManifest で Google クローンの明示的な参照を確認した。
- Google 17.82.19.ve.arm64 と Gemini 1.0.1029085851 の組み合わせで Android 12 と 17 の両方で未導入、無効、旧版、同版を画面確認。チェックは MainActivity 作成時に始まり、アプリを閉じている間の定期実行はない。
- Android 17 では起動済み microG RE 7.5.0 に 7.6.1 を上書きした直後、microG の CheckinService で ForegroundServiceDidNotStartInTimeException が発生。Google と Gemini を強制停止したままの上書きでも再現した。Gemini の再起動後は microG のプロセスが再開した。実機での再現は未確認。

## 2026-12-25　Morphe MicroG 8 対応

[公式の名称変更](https://github.com/MorpheApp/MicroG-RE/pull/445)に合わせ、Google と Gemini で共通の MicroG Provider オプションを使う。7系と8系は別アプリで、既定設定では起動時に判定する。同じ MPP のバージョンでも設定が違う場合は現行のペア判定では検出できない。

| 公式配布版 | microgProvider とアカウント種別 | パッケージ | 追加の権限 |
| --- | --- | --- | --- |
| 7.6.2 | app.revanced | app.revanced.android.gms | app.revanced.gms.EXTENDED_ACCESS |
| 8.0.0-dev.1 | app.morphe | app.morphe.android.gms | app.morphe.gms.EXTENDED_ACCESS |
| 8.0.0-dev.2 | app.morphe | app.morphe.android.gms | app.morphe.gms.EXTENDED_ACCESS |

- 手動固定が必要な場合、Morphe Desktop では両アプリに `-e "MicroG Provider" -OmicrogProvider=app.morphe` を追加する。既定設定でも同じテストを行う。
- scripts/compile-patches.sh の provider_constants で導入用タグを指定する。8系が安定版になったら見直す。v0.3.35-dev.3 時点では開発版の versionName を更新比較から除外していた。次版からは8系の開発版を同じ系列内で比較する。7系への更新通知は安定版のみを対象にする。
- 権限説明を閉じた記録は系列ごとに分ける。7系の記録を流用すると、8系に切り替えた後も権限の説明が出ないことを再現した。
- ビルドではアカウント、Drive、位置情報の両系列の拡張を検査する。パッチ後は次の手順で、反対側の系列が混入していないか検査する。

```sh
bash scripts/verify-gms-routing.sh --morphe8 patched-google.apk
bash scripts/verify-gms-routing.sh --morphe8 --gemini patched-gemini.apk
bash scripts/emulator/test-gms-routing.sh emulator-5620 8
```

7系の場合は --morphe8 を省略し、最後の 8 を 7 にする。エミュレーターの番号は手元の専用 AOSP 端末に合わせる。

### 検証結果

- 全10版の Google から11入力、全4版の Gemini から7入力を用意。7系と8系の計36件でパッチ適用、マニフェストの接続先、DEX のサービス参照を確認した。全組み合わせで実際にログインしたわけではない。
- 画面テストは Google 17.85.20.ve と Gemini 444。Android 14 AOSP で8系だけを入れた状態から、初回起動の待機が一度タイムアウトした後にログイン案内が表示された。Sign in で8系のアカウント追加画面を確認。7系を追加し既定設定に戻すと7系の画面を開いた。両系列で People、Phenotype、Clearcut の名前解決と Phenotype の変更通知を確認。
- Android 17 で7系の既存ログイン状態からチャット入力欄を確認。8系への切り替えで権限の説明、Android の権限要求、許可後の接続先を確認。7系が残っていても8系を削除すると8系の導入案内、無効にすると8系の有効化案内を表示した。
- 8系のログイン、送受信、アプリ再起動後の送受信は下記で確認済み。Drive 選択、現在地の実取得、Galaxy のセキュアフォルダは未検証。7系のアカウントは移行しない。

## 既定設定による自動選択

- Google と Gemini の両方のマニフェストに7系・8系を登録し、アプリ起動時に有効なインストールを選ぶ。両方有効なら、アクセス可能なアカウントを持つほうを選び、判定不能なら7系を維持する。
- Google のアカウント権限、Drive、位置情報と Gemini 側の接続先は、選んだ系列へ同時に切り替える。手動選択は残す。
- 7系だけのAndroid 14 AOSPと8系だけの同一環境で、同じ署名済みAPKを再インストールし、選択した系列へのサービス接続と起動を確認する。8系でのアカウント追加完了・送受信は別途確認する。

### 既定設定の検証結果

- Google 10版11入力とGemini 4版7入力、計18件が既定設定でパッチ適用に成功。両系列のパッケージ可視性を確認し、全18件のDEX参照を検査した。
- Android 14 AOSP では同じGoogle/GeminiのAPKを使い、8系だけのとき8系へ、7系だけのとき7系へ接続した。Android 17でも両系列の同時インストール時に既存の7系アカウントを優先し、7系を無効にすると8系へ切り替わった。
- 初回のGoogle起動で、アプリの基底クラスにあるfinalメソッドをオーバーライドしようとしてクラッシュした。既存の起動メソッドへ組み込む形に変更し、Android 14と17の起動時クラッシュを再確認した。
- 8系の権限説明からAndroidの許可画面へ進み、8系の権限が許可されることを確認した。
- 以前のテスト用アドレスはGoogleのログイン画面に受け付けられなかった。その後、ユーザーが既存のAndroid 17 AVDのmicroG 8へ有効なアカウントでログインした。アカウント情報は記録しない。既定設定のGoogle 17.85.20.veとGemini 444で8系に接続し、短文を2通送信して、それぞれ短い返答を受信した。2通目はアプリを再起動した後に送受信した。再起動後もアカウントは残り、7系を無効にした状態で8系へのサービス接続を確認した。
- ログイン直後、GoogleクローンのsearchプロセスでDataStoreの .lock または .version ファイル作成時に Permission denied が返り、ImageGenerationViewModel の初期化中に一度クラッシュした。端末のdropboxに残ったスタックと、該当メソッドの静的解析からファイル種別を確認した。対象ファイルの絶対パスと権限拒否の原因は未特定。アプリは再起動し、その後の2通の送受信と追加の再起動では再発しなかった。

## 2026-12-25 Galaxy セキュアフォルダへの更新

- 対象は Galaxy S26 Ultra のユーザー150。Google 17.85.20.ve.arm64 と Gemini 444 を v0.3.35-dev.3 のパッチで再生成し、既存の署名鍵で上書きした。Google は従来どおり「Disable Play Store updates」を併用して versionCode 2147483647 を維持。両アプリともアイコンCを指定した。
- ユーザー150には Morphe MicroG 7.6.2 (`app.revanced.android.gms`) があり、8.0.0-dev.1 (`app.morphe.android.gms`) はユーザー0だけにインストールされていた。今回は microG 本体を変更していない。
- 両APKの署名証明書 SHA-256 は既存アプリと同じ `649d9c0905dd98d18db1860d759fc1a19334452ce31919e859cc9aa6b5b7bb7a`。クローンの契約検証は Google (`--update-blocked`) と Gemini の両方で成功した。
- `pm install -r --user 150` は両方成功。端末に入ったAPKの SHA-256 はローカルの署名済みAPKと一致した。Gemini の CE/DE データ inode は `3085061/2098501`、Google は `3451241/3445693` で更新前後同じだった。既存のアプリデータは保持された。
- 更新後にユーザー150で両アプリを起動し、Gemini と Google の関連プロセスが生存することを確認した。対象プロセスの直近ログには起動クラッシュがなかった。実機でのメッセージ送受信と8系への切り替えは今回確認していない。
- 署名済みAPKはWindows作業フォルダの `outputs/v0.3.35-dev.3/galaxy/` に保管。鍵やパスワードはリポジトリに含めていない。

## 2026-12-25 Galaxy セキュアフォルダの microG 更新

- 7系の安定版最新版は7.6.2。セキュアフォルダの既存7.6.2を公式7.6.3-dev.6（arm64、アイコンあり）へ同じ署名で上書きした。APKのSHA-256は配布元の`c443771c63b1e03c045d619ee5b4c2352d9488085dd07c54cd0fcfde274c3091`と一致し、インストール後のAPKも同じだった。7系アカウントは残り、CE/DEデータinode `3110088/3099648` は更新前後同じ。
- 別パッケージの8.0.0-dev.1をユーザー150にもインストールした。端末に既存の公式arm64 APKをユーザー0から共有し、SHA-256 `bb9e395e538ba2000c78acd8f90c23a41962f80cd58bfeb5745d06e4a4b2f86d` が公式配布値と一致した。7系は削除していない。
- ユーザー150のアカウント一覧には7系の`app.revanced`が残り、8系の`app.morphe`はまだない。8系で実際にログインして切り替えるには新規認証が必要。端末の画面がロック中で、Androidの`UnlaunchableAppActivity`が開いたため、今回の操作からは更新後のGemini画面と送受信を確認できなかった。
- 配布元: https://github.com/MorpheApp/MicroG-RE/releases/tag/7.6.3-dev.6 と https://github.com/MorpheApp/MicroG-RE/releases/tag/8.0.0-dev.1

## 2026-12-25 Morphe MicroG 8.0.0-dev.2

- 公式の arm64・アイコンあり APK は SHA-256 `82743b4951e25ef71480ea4f77027974dd275873e23f42c653f199aac7fbaa40`、パッケージ `app.morphe.android.gms`、versionCode `255070351`。dev.1 と署名証明書が一致する。配布元: https://github.com/MorpheApp/MicroG-RE/releases/tag/8.0.0-dev.2
- Galaxy では最初の確認で dev.1、インストール直前の記録ではすでに dev.2 だった。別の更新経路は特定していない。dev.2 の同じ APK を上書きして成功し、ユーザー0と150の CE/DE データ inode は変わらなかった。ユーザー150には8系アカウントがないため、Geminiは引き続き7系の既存アカウントを使う。
- Android 17 AVD では8系のアカウントが残った状態で dev.2 を確認した。Google 17.85.20.ve と Gemini 444 を変更後の MPP で再パッチし、既存のデバッグ署名で上書きした。両アプリを再起動後に短文を送信して返答を受信した。
- 更新案内は8系の開発版も同系列内で比較する。GitHubの公開リリース一覧から、各系列の最大バージョンを選ぶ。7系は安定版のみ、8系は開発版も対象。取得結果は最大24時間再利用し、次のmicroG更新ではアプリの再パッチなしで案内できる。8系が見つからない場合の案内先は dev.2 に更新。README とセットアップガイドでは8系を推奨し、7系は対応継続だが非推奨とする。
- 最終 MPP を Android 17 AVD の両アプリに上書きし、更新情報のキャッシュだけを消して起動した。公開リリース一覧から `latest=8.0.0-dev.2` が保存された。再起動後の短文送信にも返答を受信した。アカウントデータは消していない。
- Galaxy ユーザー150にも v0.3.35-dev.4 で Google 17.85.20.ve と Gemini 444 を従来の署名で上書きした。Google の更新抑止と両アイコンCを維持。端末内APKのハッシュは署名済みビルドと一致し、両アプリの CE/DE データ inode は更新前後同じ。端末画面での送受信は未確認。

## 2026-12-26　Morphe MicroG 8.0.0 正式版

[公式 8.0.0](https://github.com/MorpheApp/MicroG-RE/releases/tag/8.0.0) の arm64 アイコンあり APK は versionCode 255070352。公開 SHA-256 と 8.0.0-dev.2 の署名証明書を照合した。

- Android 14 AOSP に公開済み v0.3.35 の既定設定を適用した Google 17.85.20.ve と Gemini 444 を導入。8.0.0-dev.2 でアカウント権限の許可後に Gemini を開き直すと、8.0.0 への更新案内が出た。microG だけを正式版へ上書きし、再起動後に案内が消えた。People と Phenotype の接続先、Phenotype の変更通知も確認した。新規ログインとチャット送受信はこの試験に含まない。
- v0.3.35 ではどちらも未導入の場合に 7系を案内していた。次版の自動選択では未導入時に 8系を案内する。実際に導入ボタンから公式 8.0.0 の URL が開くことを確認した。7.6.2 または 8.0.0 だけが無効な場合は、それぞれの有効化案内を確認した。
- 当時の安定版の導入先を変更する際は MicrogConfig.java の自動選択と scripts/compile-patches.sh の固定選択をそろえる。更新通知の取得は導入用タグとは独立している。

## 2026-12-28　配布元の改名と更新通知の復旧

v0.3.37 にある旧 API は HTTP 301 を返し、リダイレクトを許可していないため更新情報を取得できなかった。[リポジトリ ID で指定した API](https://api.github.com/repositories/725874642/releases?per_page=100) は HTTP 200。リダイレクトは引き続き無効。更新ボタンは対象タグ、未導入の自動選択と8系固定は最新安定版、7系固定は 7.6.2 のページを開く。

古い next は初回に破棄し、アップデート直後から問い合わせる。取得失敗時に latest が空でも毎回問い合わせないようにし、再試行は1時間後の起動時、成功後は24時間後の起動時。既読タグ seen は引き継ぐ。

### 0.3.38-dev.1 の確認

- Android 14 AOSP、Google 17.86.11.sa、Gemini 444。Morphe MicroG 8.0.1 で旧版の案内が出ない状態から両アプリを上書きし、[8.0.2-dev.1](https://github.com/MorpheApp/morphe-microg/releases/tag/8.0.2-dev.1) の更新案内と遷移先を確認。MicroG だけを更新すると再起動後の案内は消えた。未導入のボタンは /releases/latest を開いた。7.6.1 は 7.6.2 を案内し、7.6.2 に上書きすると消えた。ログインとチャットの送受信は今回の試験に含めていない。
- [Manager 2.14.0-dev.2](https://github.com/MorpheApp/morphe-manager/releases/tag/v2.14.0-dev.2)（Patcher 2.10.0-dev.3）でローカル MPP を読み込み、Google 17.86.11.sa は25件、Gemini 444 は7件を既定選択で適用し、どちらも警告なし。Gemini では361の案内を閉じ、444のAPKを指定した。
- Desktop 2.9.0 と [2.10.0-dev.2](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.10.0-dev.2) で、各18入力に既定パッチを適用。Google 11入力については両方で VerifyPermissionSetup を実行。Google 17.86.11.sa は7系固定と8系固定も検査。Morphe patches 2.8.0 の Clone app との併用も Google と Gemini で検証。
- コンパイル対象の Patcher API は 2.5.0、通常の適用は Desktop 2.9.0 のまま。ビルド時の R8 は 9.6.3。再現用のファイルは Mac の local/update1228 にある。

### v0.3.38 正式版の再確認

- Desktop 2.9.0 と 2.10.0-dev.2 で各18本（Google 11本、Gemini 7本）に既定パッチを適用。全36件で失敗なし。
- Android 14 AOSP の新規 AVD で Google 17.86.11.sa と Gemini 444 を使用。未導入の案内、8.0.1 → 8.0.2-dev.1、7.6.1 → 7.6.2 の更新通知を確認。各系列で microG のみ更新し、アプリの再起動後に通知が消えてログイン案内に進むことを確認。ログインとチャット送受信は今回の再確認に含まない。
- Mac の local/update1228/release38 に適用結果と画面の文言を保存。
