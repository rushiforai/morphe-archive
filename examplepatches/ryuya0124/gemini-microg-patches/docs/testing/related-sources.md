# 関連パッチの機能比較

[2u1junの派生版](https://github.com/2u1jun/gemini-microg-patches/tree/v0.4.2) は、Task履歴、モデル選択、サイドバー、生成メディア、位置情報の機能を拡張している。派生側で検証したGoogle APKは17.76.14.ve。派生版の説明と呼び出し経路を参照し、こちらの対象版の元APKで照合して実装した。

[Jonas8274の掲載版](https://github.com/Jonas8274/gemini-microg-patches) は公開READMEとリリースがv0.3.11時点のミラー。[Johannes7k75の関連実装](https://github.com/Johannes7k75/gemini-work-profile-patches) はWork Profileと会話更新警告を扱う独立実装。

## v0.3.14

- **Chat / Task切り替え** 8版で「Show Chat / Task switch」を選択できる。[Issue #10の検証](issue-10-task-mode.md)に表示の条件と確認状況を記録。
- **生成メディアの共有** クローンのメディア用FileProviderとアプリの共有参照を一致させた。Android 12と17で修正後のURIからテスト用GIFを読み出せることを確認。

## 検証版 0.3.15-native-features.1

| Morpheの設定 | 対応内容 |
| --- | --- |
| Restore Gemini controls and media UI | モデル選択のロック表示、思考レベル、プロフィール、サイドバー、Customize、Discover、コネクタ、Skills、画像・GIF・動画の表示・再生・共有・保存に関係する既存UI。各版で確認できたフラグの読み取り箇所から有効にする。 |
| Restore Task conversations in Gemini history | アプリ内のアカウントで取得したTask一覧を、最初の会話履歴に統合する。会話IDで重複を除き、元の会話ページのトークンを維持する。Taskのピン留め・更新時刻・状態・未読を反映し、取得失敗時は取得済みの会話を返す。 |
| Gemini location fallback | 元の位置取得を実行して、GMSのステータス17の場合だけ、許可済みのAndroidネットワーク位置情報を参照する。位置が利用できない場合や2分より古い場合は位置情報なしで続ける。 |
| Resolve Gemini managed-profile error 900009 | Googleクローン内のGeminiの管理プロファイル判定に対処する。仕事用プロファイルを判定するアプリ内のメソッドを版別に記録。 |

既定のパッチにプロセス名がnullのときの処理と、microGの権限案内の韓国語を追加した。モデルやTaskなど、サーバー側のアカウント利用条件は引き続き適用される。各APKに存在するUIの範囲は版ごとに異なる。

8版のパッチ適用、Task履歴の即時・非同期応答、重複除去、ページ送り、絞り込み、位置情報の権限・エラー判定を確認。17.70.11は保存済みの検証素材に4つのオプションを適用した。管理プロファイル判定の対象メソッドは同素材で特定した。7版は元のベースAPKで既定パッチを含めて適用。

Android 17では17.78.14.veと17.80.18.veの起動を確認。17.80.18.veのAPK内にある実際の履歴レコードの生成、既存のTask一覧メソッドの解決、ステータス17の回復と別ステータスの伝搬を確認した。ログイン後の履歴、動画の再生・ダウンロード、セキュアフォルダでの900009再現と解消は未確認。

## 次のAPK更新時

- 新しいAPKの「ListRemyGoals」と「Fetching NonPinned conversations」から、既存の履歴取得経路とTask一覧の経路を確認する。17.70.11はコンパイラが継続引数を具象クラスに限定している。同APKのTask一覧メソッドが使う元のリクエストとディスパッチを維持し、アプリ内の汎用Continuationを受け取るブリッジを追加した。
- UIフラグは「assistant.mobile.user」名前空間に限定する。数値IDの読取箇所と対象UIを候補版で照合し、各版のGEMINI_NATIVE_UIに記録する。プランや利用量を判定するフィールドは既存のアカウント側の判定を使う。
- 位置情報は「LocationFetcher.fetchFreshLocation」と、直後のCurrentLocationRequestとListenableFutureから取得箇所を特定する。ステータスを保持する例外とそのフィールドも版別に確認する。
- APK更新スクリプトの検証モードは、Google APKでは既定パッチに加えて上記のオプションを選択する。該当フックの登録が漏れるとCIで失敗する。

## 0.3.15-dev.1の標準選択

Chat / Task切り替え、Task履歴、モデル選択とメディアUI、位置情報フォールバック、管理プロファイル対策を、対象APKでは標準で選択する。MorpheにAPKのversionNameとversionCodeを両方登録した。17.70.11.veの900009対策は元APKでの検証が残っているため、その版の対象から外した。

Morphe Desktop 2.6.3で元のベースAPKがあるGoogle 7版を、追加のパッチ選択なしで処理できた。17.70.11.veは保存済みAPKで900009対策を除く4機能を再確認した。Geminiランチャー361にはGoogle向けの機能が選ばれない。Android 12エミュレータのManager 2.10.2と2.11.0-dev.1でGoogle 17.80.18.veに標準の18パッチを適用できた。2.11.0-dev.1ではGemini 361の標準4パッチも適用した。[ManagerとDesktopのメモリ検証](morphe-manager-memory.md)

## v0.3.15の実機確認

2026-12-05、Galaxy S26 UltraのSecure Folderで、Issue #10と同じGoogle 17.78.14.ve.arm64とGemini 1.0.1009090390に0.3.15-dev.1を上書きした。実機でChat / Task切り替えと思考量の設定が表示された。Taskの送信・応答は未確認。正式版v0.3.15は同じパッチを収録する。

## 2026-12-13 追加調査と独自実装

基準は本家 v0.3.23。調査した派生の実装をビルドに含めず、元のGoogle APKの入出力と公開APIをもとに実装した。比較先のソースや翻訳を今後取り込む場合は、個別に利用条件を確認すること。本家の適用範囲は [THIRD_PARTY_NOTICES.md](../../THIRD_PARTY_NOTICES.md) を参照。

| 比較対象 | 確認した動作 | 本家での対応 |
| --- | --- | --- |
| [2u1jun v0.4.3](https://github.com/2u1jun/gemini-microg-patches/commit/415ff47) | 旧microG REのOAuthエラーへの対処 | [MicroG-RE 7.6.1の判定](https://github.com/MorpheApp/MicroG-RE/blob/7.6.1/play-services-base/core/src/main/java/org/microg/gms/auth/AuthRequest.java)ではパッケージと署名を併せて判定する。7.5.0での接続失敗は[更新後に解消](assistant-overlay.md)したため、既存の更新案内を使う。署名表現の変更は導入していない。 |
| [2u1jun v0.4.4](https://github.com/2u1jun/gemini-microg-patches/commit/776240f) | アカウント切り替え後にAndroid側から対象が見えない場合に再同期 | AccountRefresh がGeminiの画面復帰時に権限と提供元を確認し、[microGのアカウントアクセス要求](https://github.com/MorpheApp/MicroG-RE/blob/7.6.1/play-services-auth-base/src/main/aidl/com/google/android/auth/IAuthManagerService.aidl)を自パッケージに限って非同期実行。連続実行を3秒抑止し、5秒で接続を解除する。 |
| [2u1jun v0.4.5](https://github.com/2u1jun/gemini-microg-patches/commit/5558e45) | Driveの添付とアプリ内選択 | GeminiのGET_METADATA要求を非公開Activityで処理。Drive v3の読み取り専用権限でファイル情報だけを取得し、一覧・検索・フォルダ・共有・スター・複数選択を扱う。公式Driveで選んだファイル名は検索の補助に使う。同名ファイルの誤添付を防ぐため、ユーザーが対象を選んで確定する。 |
| [Johannes7k75 b6d9e29](https://github.com/Johannes7k75/gemini-work-profile-patches/tree/b6d9e29) | プロファイル、会話更新警告、アイコン非表示 | 前二者は既存機能。Gemini設定にGoogleクローンのアイコンだけを隠すスイッチを追加。初期設定はオフ。Geminiの起動アイコンは維持する。 |
| [Jonas8274 13d13fb](https://github.com/Jonas8274/gemini-microg-patches/tree/13d13fb) | Java・Kotlin 77ファイルの内容が本家 v0.3.11 と一致 | 追加対象なし。 |

### 次の更新時の確認

1. Google APKで `com.google.android.apps.docs.GET_METADATA` と `com.google.android.apps.docs.SelectMode` の両方を使うIntent生成メソッドを探す。setPackage呼び出しと同じクラスにある利用可否判定のシグネチャを照合し、該当版のKotlinとJSONに GEMINI_DRIVE_SELECTION を登録する。複数候補がある場合は全候補の呼び出し元を確認する。
2. `scripts/check-repo.sh`、`scripts/build-mpp.sh`、`scripts/check-hook-profiles.sh` を実行する。翻訳追加は extensions/i18n の両表に同じ順で行う。Driveと権限・更新案内、MPP不一致、振動のラベルに32ロケールを登録。未対応言語は英語へ戻る。
3. 各版のGoogle APKに既定パッチを適用し、`scripts/emulator/test-drive-selection.sh emulator-NNNN PATCHED_GOOGLE_APK ...` を実行する。Android 12と17でパッチ適用後の実際のIntent生成・メタデータ読み取り処理を合成データで検査する。端末のアカウントやDriveへのアクセスは行わない。
4. 今回は対象10版で既定適用と権限検査、両OSで各10版の受け渡し検査が成功。17.82.19.veでは両OSで起動とAccountRefreshの追加、Android 12でアカウントなしの案内を確認。アイコンの切り替えは下記の検証を参照。別のテスト用画面でサンプルデータによる日本語のライト・ダーク、アラビア語の右から左の配置を確認した。
5. 公開前にテスト用アカウントを2つ登録し、切り替え直後の一覧、同名ファイル、公式Driveの有無、権限拒否、添付後の送信まで確認すること。現時点では実アカウント間の切り替え、実ファイル添付、全言語の目視確認は未実施。公開済みv0.3.23にはこの変更は含まれない。

### Googleアイコンの検証

- Android 12と17、Google 17.82.19.ve、Gemini 1.0.1029085851、microG RE 7.6.1。どちらもテストアカウントでログイン済み。
- Google側のSearchActivityを単に無効化すると、MAINとLAUNCHERの照会は0件になるが、Pixel Launcherにはアプリ情報を開く代替アイコンが残る。必ず実際のアプリ一覧も確認する。
- 既存のSearchActivityにはINFOと明示起動を残した。Googleアプリ一覧用のGoogleLauncherだけを別のエイリアスにして、Google側の初回起動時に有効にする。初回はGemini（Morphe）から起動する。Morpheの既定選択に含まれる「Gemini haptic feedback setting」で導入される。アイコン非表示専用のビルド時パッチは廃止。
- 両OSでGeminiの設定に入り、振動2項目がオン、非表示がオフであることを確認。非表示をオンにしてGoogle（Morphe）だけがアプリ一覧から消えたこと、GeminiとGoogleの両方を強制停止してGeminiから再起動後もオンのままであること、オフに戻すとGoogle（Morphe）が再表示されることを確認した。
- 10版の標準適用後に、GoogleLauncherが1個で、対象がGoogleAppActivityであることを確認。将来のバージョンでは対象の変更や別のMAIN/LAUNCHERの追加、ウィジェットやGeminiの経路に影響がないか確認する。

### Driveの実アカウント調査

- 修正前はAndroid 12で「＋」からDriveを選ぶと、公式DriveのGetMetadataActivityが起動した直後に元の添付メニューへ戻った。
- 初期実装では両OSでGeminiの添付メニューから非公開のDriveSelectionへ到達した。アカウントを取得し、microG経由の参照を選ぶと、両方でGoogleの認可応答が RESTRICTED_CLIENT / Unregistered scope(s) となった。対象は drive.metadata.readonly。ファイル一覧取得前の失敗で、UIへの受け渡し検査だけでは検出できない。
- 公式DriveのGET_CONTENT経路はAndroid 12で選択画面へ戻り、Android 17でEntryPickerActivityまで開いた。実ファイルは選択・送信していない。どちらもmicroG登録は1アカウントのみ。
- 合成アカウント2件で対象の明示選択、対象なし、複数候補で指定なし、単一候補で指定なしを検査。認証結果のアカウント名が対象と異なる場合は処理を中止する。更新後の10版をAndroid 12と17の両方で検査し、各10件成功した。実際の複数アカウント間の切り替えは未確認。

### 設定スイッチの回帰テスト

英語の検証用エミュレータでGeminiの設定を開き、Googleアイコン非表示をオフにしてから `node scripts/emulator/test-launcher.mjs emulator-NNNN` を実行する。スイッチ操作、Googleの起動先の有無、Geminiの起動先が変わらないことを検査し、オフへ戻す。両OSで成功。代替アイコンの有無はこの照会だけでは判別できないのでPixel Launcherのアプリ一覧でも確認する。

### 2026-12-13 Drive認可の修正

- [2u1jun v0.4.5 のDrive選択処理](https://github.com/2u1jun/gemini-microg-patches/blob/5558e45/extensions/src/main/java/app/geminipatch/extension/DriveFilePickerActivity.java#L1625-L1676) は、Assistant・Drive・Calendarの組み合わせ、Drive読み取り専用、Drive全権限の順に試す。401なら同じ権限で一度再取得、403なら次の候補へ進む。挙動を比較し、実装と翻訳は本家側で作成した。
- Google 17.82.19.ve、Gemini 1.0.1029085851、microG RE 7.6.1で、要求権限を `drive.metadata.readonly` から `drive.readonly` に変えると、同じテストアカウントでAndroid 12・17とも一覧を取得できた。動作することを確認した読み取り専用の1種類だけを採用した。旧権限の未登録と、microG 7.5.0での別の認証問題を混同しないこと。
- [Googleの権限一覧](https://developers.google.com/workspace/drive/api/guides/api-specific-auth) にある通り、読み取り専用でも全ファイルの閲覧・ダウンロードが可能。操作前の案内を32ロケールで更新した。選択画面はDrive v3のファイル情報のみを取得し、本文やサムネイルをダウンロードしない。アカウント・ファイル名・トークン・API応答本文をログへ出さない。
- 最終ビルドで両OSの「＋」→「Drive」→「Browse with microG」から「Recent」と「My Drive」を確認した。検証は一覧に行があることとエラーがないことだけを判定し、実ファイルの選択、内容の読み取り、送信は行っていない。ログイン済みの環境で検査するときはスクリーンショット、UIツリー、認証ログを保存しないこと。
- 認証待ちは45秒。HTTP 401のときだけ該当トークンを無効にして1回取り直す。拒否や403で権限を広げない。ビルド時に `VerifyDriveAccess.java` が成功、401からの回復、連続401、403、429、500、認可失敗を模擬してリクエストと再試行の回数を検査する。
- 最終版MPPの既定設定でGoogle全10版への適用を確認。合成データによるIntentの生成、アカウント選択、絞り込みと結果の読み取りはAndroid 12・17で各10版成功。実アカウントの一覧取得を試したのは17.82.19.veのみ。
