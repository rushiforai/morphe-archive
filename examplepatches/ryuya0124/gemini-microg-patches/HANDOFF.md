# 引き継ぎメモ

更新: 2026-11-13（最新の追記は末尾）

## リリース本文の方針

利用者から見える変更点・修正点だけを短く書く。内部実装の説明やテスト結果は含めず、必要な開発記録はdocs/testingやこの引き継ぎメモに残す。2026-11-12の利用者の指示で、他のリポジトリにも共通する方針。v0.3.3の公開Release本文と元Markdownをこの形式へ修正済み。

## 2026-11-24: Issue #9 v0.3.8（Patcher 2.5・省メモリ）

- Patcher-Version 2.5.0へ移行、replaceStringsで文字列置換を集約。診断ブランチから「会話の更新要求警告」の互換処理だけを診断コード抜きで移植（Google17.72.17のみ、既定ON）。
- 端末500MB想定: Manager2.7.1の「Use embedded VM」オフ＝ART 512MBで旧版はresources.arsc全解析でOOM。Googleのマニフェスト編集をraw resource patch＋バイナリAXML直接編集に変更し、表を解析しない。Android12/17 AVD（heapsize512m）でユニバーサルAPKはピーク約290MBで成功・起動確認、Geminiは29MB。
- 残課題（次版0.3.9）: 分割バンドル(.apks/.apkm)はManagerのsplit結合がパッチ前に表全体を読むため512MBでOOM。パッチ側の外。詳細は docs/testing/issue-9-patcher-2.5.md。
- 公開: [v0.3.8](https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.3.8)（commit cae88e7、MPP SHA256 87b8797a…2569。AVD検証・CI・公開物が一致）。[Issue返信](https://github.com/ryuya0124/gemini-microg-patches/issues/9#issuecomment-7121307351)済み、Issueは開いたまま報告者の確認待ち。
- 2026-11-24のミス: コミット本文の「Fixes #9」でpush時にIssueが自動クローズされ、再オープンした。Issueはリリース→返信→報告者の確認→クローズの順。コミットにFixes/Closesを書かない。
- 専用AVD: GeminiPatch_API31（Android12）、GeminiPatch_API37（Android17）。dalvik.vm.heapsizeは再起動で戻るので、テスト時にroot→setprop→stop/startで512mにする。Manager APKとテスト出力はGit対象外のlocal/issue9。

## 現在の状態

- microGログイン修正とセキュアフォルダのエラー(19)回避を実装済み。
- 通常領域: チャット「１＋１」→「2 です。」、「２＋２」→「4」を実機で確認。アプリ終了・再起動後もログインを維持。
- セキュアフォルダ: user 150で `Work profile is allowed`、`Server eligibility response is ok`、`Robin is eligible` を確認し、その後ユーザーが利用成功を確認。
- GitHub管理向けにソース・スクリプト・ドキュメントを整理。旧APK・ログ・個人メモは `local/` に保管。
- ユーザーの明示指示でリポジトリを公開へ変更済み: https://github.com/ryuya0124/gemini-microg-patches
- 署名キーを維持。パスワードはユーザーの指定により `local/SIGNING.md` に明記し、`.env` に設定済み。これらはGit対象外。

## 次に作業するとき

1. [README.md](README.md) と [docs/architecture.md](docs/architecture.md) を読む。
2. `git status --short` で他の作業の差分を確認する。
3. `scripts/check-repo.sh`、`scripts/setup-tools.sh`、`scripts/compile-patches.sh` を実行する。
4. APKに影響する変更では `scripts/build-all.sh`、`scripts/sign-apks.sh` を実行する。
5. 端末を明示して `ADB_SERIAL=... scripts/install-device.sh`。Secure Folder内はユーザーが手動起動する。
6. 実機結果と未確認事項をこのメモに追記する。生ログに含まれるトークンやアカウント情報はコミットしない。

## 変更してはいけない前提

- `Account Switch Lock Bypass`、`Account Sync Binder Loop Fix`、`Account ID Fallback for Clone` は無効のまま。固定AccountIdやBinder成功の偽装はログイン不能・同期ループの原因になった。
- Dagger向けにはプロセス名から `.morphe` を除去するが、アカウントストアのmain-process判定は実際のプロセス名を使う。
- microGのUI actionは転送し、互換Binder service actionは元名を維持する。
- 権限要求の挿入位置はonCreate末尾ではない。末尾ではp0がActivity以外の値に上書きされる。
- エラー19は `appk.k` の `appk.x:Z` を読む1命令だけ変更する。Android全体のmanaged-profile判定は変更しない。
- 元APKのハッシュを検証する。別バージョンに対応するときは、難読化名と制御フローを再調査する。

## 整理後の検証記録

- JDK 21・固定Kotlin 2.4.10でGoogle本体、Geminiランチャー、xxhdpi splitを元APKから再生成。
- MainActivityの分岐先検証成功。
- エラー19修正が1命令で、レジスタ・命令幅・分岐オフセットを維持することを検証。
- 3つのAPKを既存キーで署名し、apksignerによる検証成功。
- 動作確認済みv8と再生成後のGoogle本体（15 DEX）・Geminiランチャー（4 DEX）のDEX内容が完全一致。
- ShellCheckとactionlintでスクリプト・Actions定義の検証成功。
- GitHub CIは2026-09-06の再実行で成功。実行ID 34036990773。スクリプト検査・パッチと検証ツールのコンパイル・Artifact保存まで確認。以前の課金ロックによる停止は今回解消している。課金設定はこちらでは変更していない。
- Macのoriginを上記リポジトリに設定済み。リポジトリ専用Deploy keyでfetch/pushする。秘密鍵はlocal/keys/github-deploy-ed25519、core.sshCommandはこのリポジトリ内だけに設定。アカウント全体の認証情報はコピーしていない。
- 旧履歴はlocal-history-before-organizationブランチとbundleに保持。通常のgit pushはmainのみ。git push --allは実行しない。

## ローカルに保管した旧資料

- `local/archive/before-organization.bundle`: 整理前のGit履歴。
- `local/archive/before-organization.diff`: 整理前の未コミット差分。
- `local/HANDOFF-private-history.md`: 以前の詳細調査メモと環境情報。
- `local/archive/dist-v8-before-reorganization/`: ユーザー確認済みv8のAPK。
- `local/archive/work/`: 途中の検証コード・ログ・ビルド。
- `local/archive/authfix-result.json`: 他作業由来の結果をそのまま保管。

旧Git履歴には署名パスワードを含むため、GitHubには整理後の新しい履歴を使用する。旧履歴をpushしない。

## 未確認・制約

- Gemini Live、音声、端末アシスタント設定、端末全体の再起動、他のGoogleバージョンは未確認。
- Samsungでは `am start --user 150` が拒否される。インストール更新は可能だが、フォルダ内の起動は手動。
- GeminiやGoogleのサーバー仕様変更によって利用できなくなる可能性は残る。

## MPP配布対応（2026-09-06）

- 中間JARだけの配布を修正し、scripts/build-mpp.shでAndroid DEXとManifest情報を含む正式なMPPを生成。
- R8/D8 9.4.17をSHA-256固定。SDK Build Tools 36.0.0内蔵D8はKotlin 2.4のmetadataを処理できなかったため使用しない。
- VerifyMpp.ktが全JVMクラスのDEX収録とManifestを検証し、Morphe Desktopのlist-patchesでも読み込む。
- patches-bundle.jsonでRemote sourceを登録可能。Clone appは公式ソース側で別途有効にする必要がある。
- v0.1.0を公開済み: https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.1.0
- CI実行34037445468とRelease実行34037506485が成功。全15 JVMクラスのAndroid DEX収録を検証。公開リポジトリURLをDesktopに渡してMPPをダウンロードし、13パッチの読み込みを確認。
- Manager上での全パッチ適用操作は未確認。APK生成は既存のローカルスクリプトで検証済み。

## バージョン別フック管理（2026-09-06）

- 実行用定義はcommon/versionsのGoogle/Gemini版別Kotlin、閲覧用はdocs/versionsの生成JSON。
- versionNameとversionCodeを完全一致で選択。未登録版の汎用フォールバックは廃止。
- エラー19・権限要求・プロセス判定・GMS可用性/署名検証・転送のアンカーと対象を定義から参照。検証コードも共有。
- 旧Lauby.aの誤記を実DEXのaiwk.fへ修正。Web転送回避の既存2命令挿入は保持。
- 新バージョンは旧ファイルを残して追加し、check-hook-profiles.sh --writeでJSONを生成。詳細はdocs/versions/README.md。
- 定義・入力ハッシュ・JSON整合性と未登録版拒否の検証をCI/Releaseへ追加。
- 新構成でGoogle/Gemini/splitを再ビルド成功。Googleの15 DEX、Geminiの4 DEXと各AndroidManifestが整理前とバイト単位で一致。
- 未登録versionName・異なるversionCodeの拒否、入力ハッシュとJSON整合性、MPP生成・17クラスのDEX収録・Desktop読み込みも検証成功。
- バージョン別フック管理をv0.1.1として公開済み。公開v0.1.0の既存ファイルは変更しない。

## v0.1.1公開（2026-09-06）

- Release: https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.1.1
- Release Actions実行34038918051でMPP生成・構造検証・版別定義の検証・公開に成功。
- 配布物はMPP、patches-bundle.json、SHA256SUMS。Remote sourceの更新情報も0.1.1へ更新。

## 新版のフック解析（2026-09-06）

[解析ガイド](docs/hook-analysis.md) と [調査テンプレート](docs/templates/hook-investigation.md) を追加。`scripts/inspect-hooks.sh APK search SUBSTRING` で全DEXの参照を検索し、`dump` で完全記述子に一致するメソッドを表示できる。未知版の解析を許可するが、対応版登録やパッチ適用はしない。現行Google APKでエラー19の文字列からappk.kを再発見できることを確認。配布パッチの挙動は変更していない。

## 2026-11-03更新（最新）

- 読み取り可能なMac作業先: `/Users/Shared/GeminiPatch-20261103/repo`。以前のDocumentsはSSHの権限で読めず、GitHubからcloneして再開した。
- Google 17.70.11.ve.arm64 / code 301827586、Gemini 1.0.995038376 / code 345を端末から抽出して対応。追加のLens/tclib動的feature splitは抽出・保管のみで、配布セットは従来と同じbase+xxhdpi。未検証機能は未対応と判断する。
- microGは7.3.0。user 150でGoogleのUncertifiedDeviceActivity起動を確認し、ローカル転送分岐を1命令変更。端末認定の偽装ではない。
- 古い署名キーが不明なため、ユーザーの指示でGoogle/Geminiクローンだけをアンインストールし、新キーでuser 150へ再インストール。microGと元アプリは維持。
- 新キーの保管先: Windows `B:\Androidアプリ 署名鍵\Gemini microG patches`。`gemini-release.p12`、`password`、`署名情報.txt`、`restore-map.json`。秘密鍵の再インポートとバックアップのSHA一致を確認。今後はこのキーを使う。パスワードは公開資料へ書かない。
- Macの`.env`と`local/keys/`にも設定済み。これらはGit対象外。Bドライブには日付サブフォルダを作らずアプリ単位で保管する既存規則に従った。
- DEX分岐、資格判定の1命令差分、警告分岐の1命令差分、MPP構造を検証。ユーザーがセキュアフォルダで警告消失・内部サービス復旧後のチャット送受信を確認。通常領域・強制停止・端末再起動は新版で未再検証。
- 探索はビルド時のみ。将来DexKitを実行時導入する場合の初回/更新後だけのキャッシュ方針はdocs/hook-analysis.mdに記載。

### 送信失敗の追記

初回の「できた」は起動確認だった。チャット成功の記録を訂正。送信時にUNIMPLEMENTED: InteractorProcessEndpointService bindService returned falseを確認し、user 150のdisabledComponentsにも同サービスが入っていた。警告転送だけの修正では不十分。Checking for device compliance...の既存feature-disabled分岐を選び、元のcomponent-reset復旧処理を通す修正を追加。検証完了までv0.2.0タグを公開しない。

### 送信失敗の解決確認

追加修正版を同じ新キーで上書きし、既存feature-disabled経路の復旧ログ、内部サービスのdisabledComponentsからの消失を確認。ユーザーに改めて送信・返答を依頼し「できた」と確認済み。最初の起動確認と混同しない。通常領域・端末再起動・音声/Liveは今回未再検証。

## 2026-11-10（最新）

- 作業先は `/Users/ryuya/Documents/GeminiPatch`。11月4日にSharedからGit履歴・入力・キー込みで移動済み。
- Google 17.72.17.ve.arm64を端末から抽出して新版定義を追加。Geminiは1.0.995038376のまま。
- Issue #7を調査。投稿者本人がclosed/not_plannedにしていた。コメント・再オープンは行っていない。queriesの変更漏れを修正し、Standalone Supportがsplitの話であることも明記。
- DexKit 2.3.0をホスト解析へ導入。9ルールの候補・参照関係をJSON保存。同じAPK/ルール/コード/ツールはキャッシュ利用。端末には探索コードを追加していない。ネイティブライブラリはtools下でビルドする。初回はscripts/setup-dexkit.sh。
- 新版のtrampoline直前にはnullable Booleanの別条件が増えたため、最寄り分岐を書き換える方法を使わず、検証済みAND_INT_2ADDR直後の条件と分岐先を使う。
- プロセス名探索では定数文字列googleappを返す別ヘルパーを除外。版別完全記述子に一致する本物のプロセス名取得関数だけを選択する。
- キーは既存のlocal/keys/gemini-release.p12を維持。バックアップはBドライブの既存アプリ別フォルダを維持。
- 入力ハッシュ/版定義/DEX分岐・資格判定・認定チェック・trampoline/Manifestを検証。実機更新をuser 150へ実施し、利用者の確認待ち。

## 2026-11-12: Issue #8（最新）

- 公式Clone appの名前・権限/Provider設定を明記し、Google/Geminiの許可参照を宣言済み権限に限って同じクローン名前空間へ補正。宣言そのものは公式Clone appがfinalizeで変更するため、こちらで先に変更して二重.morphe化しない。
- APKの固定packageName、permission宣言とprotectionLevel、Manifest/DEX参照、Provider競合をビルド・署名・インストール前に検証。
- default=falseの失敗実験3パッチは、HookIdのenabled=falseを実行時にも強制し、選択時に理由付きで停止。
- パッチ失敗時にMorpheの終了コードだけを信用しない。fresh出力とresult JSONを検証し、前回成功APKを失敗結果で置き換えない。
- 専用API36 Google APIsエミュレータで、元Googleが存在して権限を所有する条件から重複インストール失敗を再現。ユーザー削除後も失敗することを確認し復元。v0.3.0のLens許可参照不足と修正版の解消、元Google無効時の改造Googleへの起動を確認。adb root/suは未使用。詳細はdocs/testing/issue-8-emulator.md。
- 構成違い3ケースを拒否、失敗実験3つを停止、既存出力を維持するテストが成功。Manager内で外部ソースのオプションを強制する機能ではないため、英語手順を守る必要がある。
- エミュレータはアカウント未登録。チャット・実際のLens処理・OnePlus8実機/API31の動作を確認したという意味ではない。現行入力のminSdk=32は維持。
- 新たな署名キーは作成していない。Bドライブの既存キーとMacの.envを維持。Issueへの返信/クローズはしていない。

### リリース前の追加クラッシュ修正

エミュレータ画面の追加確認でGoogle (Morphe) keeps stoppingを検出。元のプロセス名補正がlabel付きreturnの手前への挿入だったため、キャッシュ済みIF_NEZが補正を飛び越えていた。RETURN_OBJECTを補正の先頭命令に置換し、ラベルを保持して解消。

ProcessNameProbeがインストール済みAPKの実コードを呼び、初回/キャッシュ/seeded cacheの差を検証。旧版の未補正キャッシュとwidget receiverのClassCastExceptionを再現し、修正版の正常化とクラッシュ消失を確認。最終26項目+設定9項目が成功。保護されたAPPWIDGET_UPDATEは偽装せず、同じexported receiverのDI入口へ無害な独自actionを明示送信する。

公開前の最終証拠はlocal/issue8/emulator-verified/。スクリーンショットはログイン待ち画面（アカウント未登録）で、エラーのDownload Google画面でもクラッシュダイアログでもない。チャット/Lensの実処理を検証した意味ではない。

## Android 12での追加確認（2026-11-12）

- ユーザーからAndroid12エミュレータでの検証を指定された。API31イメージrevision11の専用AVD `GeminiPatch_Issue8_API31` を作成し、同じv0.3.1実装で26項目すべて成功。公開前のAPI36確認とは別の、公開後の追加検証。
- 既定入力のminSdk32をバージョン全体の制限のように説明した点を訂正。同じGoogle17.72.17.ve.arm64/301831138にAPI30 nodpi単体APK、同じGemini1.0.995038376/345にAPI29バリアントがある。Mac側Codexへユーザーの許可で取得だけを依頼し、通常ブラウザから原本を取得、ハッシュを検証した。
- 原本Google全14DEX・Gemini全3DEXが既定入力と完全一致。フックの追加変更・新しいMPP・署名キーは不要。最低SDKは原本もパッチ後も30/29を維持。minSdkを書き換えたローカル実験はインストールせず不採用。
- 元Googleあり／ユーザーのみ削除後の重複権限エラーを再現。API31で最初の衝突はC2D_MESSAGE。v0.3.0のLens許可不整合とキャッシュ後のWidget ClassCastExceptionを再現し、修正版で解消。元Google無効時の改造Googleへの起動、独自action受信後のクラッシュ無しを確認。元Googleの状態を復元。
- API31のdumpsysは `mResumedActivity:` を使うため、最初のテストは起動済みにもかかわらずAPI36向けの文字列判定で失敗。実際の両フォーマットを扱うようテストを修正し、全26項目を再実行。専用AVD・SDK・通常shellの制約は維持。
- 再現用ビルドは `scripts/emulator/build-android12-fixtures.sh`。既定の `inputs/` / `dist/` を置き換えない。記録・ハッシュ・コマンドは `docs/testing/issue-8-android12.md`、ローカル証拠は `local/issue8/api31/emulator-verified/`。
- エミュレータはGoogleアカウント・microG未登録。画面はSign in to use Gemini。インストール／権限／プロセス／起動確認であり、アカウント認証・チャット・Lens処理・OnePlus8実機の確認ではない。Galaxyの既存アプリは今回更新していない。
- v0.3.1公開済み。Issue #8へは利用者の指示で短い英語の返信を投稿済み。バージョン質問とAPI31非対応の段落は利用者の指示で削除。Issueは開いたまま。

## Morphe標準設定への対応・実機更新作業（2026-11-12）

- ユーザーが実機の更新と「Morpheの標準設定でインストールが通ること」を指定。v0.3.2としてAutomatic Clone Setupをdefault=trueで追加し、Google/Geminiの必須依存にもした。通常ビルドは独自ソースの既定選択のみで、公式Clone app/Expert mode/-O指定が不要。
- 原本Manifestの権限・Providerを先に記録し、Patcher1.12の名前順実行・逆順finalizeを使って最後に固定.morphe名前空間へ設定。既存のpermissionSupportは参照だけを更新する。旧公式Clone appの既定false/false、従来true/trueでも二重変換なし。任意名は明示的に停止。Automatic Clone Setupの既定選択を維持すること。
- 生成後の権限保護レベル、Manifest/DEX参照、Provider競合、各フックの命令幅/分岐を検証済み。既存キーで署名、公開MPPに26 JVMクラスのAndroid DEXを収録し検証済み。
- 配布MPPからの既定生成と旧設定の互換性/出力保持/実験拒否11項目成功。API31とAPI36で各26項目を再実行し、旧不具合の再現と修正版の解消が成功。詳細はdocs/testing/default-clone.md。
- install-device.shはANDROID_USERを両installへ渡す。未指定時は0、Secure Folderは150を明示。新規キー生成・アンインストール・データ消去は行わない。
- 実機のlease取得・同一署名でのuser150更新・データ領域/端末状態/インストール済みAPKハッシュ確認は、ユーザーが依頼を許可したMac側Codexへ担当を分離。端末の元Google/microGやuser0/10へは変更を加えない。実機チャットは利用者の確認待ちとして扱う。

### 実機への適用結果

- SM-S948Q / Android17のSecure Folder user150にGoogle/Gemini修正版を-r更新済み。Google base+xxhdpiは同一PackageInstallerセッション。インストール済み3APKのSHA256・既存署名を照合し一致。
- LensServiceは `com.google.android.googlequicksearchbox.morphe.permission.LENS_SERVICE` を要求する状態へ修正済み。user150のCE/DE領域を維持し、user0/10は未導入のまま。OS/SystemUI識別・SELinux状態も維持。
- Samsungがshellのcross-userアクセスを拒否したため、このSecure Folderへの自動更新では許可済みroot PackageInstallerを使用。通常ユーザーでのエミュレータインストールはshell UID2000で確認済み。
- 一時APKと所有したleaseを解放。親も `local/issue8/auto-clone/device-update/RESULT.md` と `verified-summary.json` を照合。更新後、利用者がログイン状態の維持とチャット返答成功を「返答できた」と確認。自動照合結果と利用者の動作確認を区別して記録。秘密の端末識別子・生ログはGitへ含めない。

## Issue #8再返信・Android ManagerのVerifyError（2026-11-12）

- 追加報告はインストール後の `ekjg.b(): register index out of range (1 >= 1)`。Android Manager2.5.0（Patcher2.3.0）の実GUIで公開v0.3.2 MPPを原本Google API30へ既定適用し、専用API31 AVDで同じVerifyErrorを再現。
- 原因はProcessNameSanitizePatchのprivate registerCountへのreflection。Patcher2.3.0のMutableMethod.ImplementationはサブクラスのためgetDeclaredFieldが失敗し、例外を握りつぶした旧版は1レジスタにv1/v2を注入した。Desktop1.12生成だけでは見つからなかった。
- v0.3.3では3レジスタ明示のprivate static synthetic helperを追加し、元providerのレジスタを変更しない。returnのラベルはhelper呼び出しへ維持。GMS/無効の旧account実験からも同じreflectionを除去し、既存レジスタ数を検証。旧実験は引き続き実行拒否。
- 実Android Managerで同じ原本からv0.3.3を生成・書き出し、静的レジスタ検査とAPI31での初回/キャッシュ/seeded正常化・Widget入口・Google起動・クラッシュ無しを確認。専用runnerは16項目成功（既存test clone削除を含む）、最後にManager署名のtest cloneだけ削除。実機と元Googleは変更しない。
- Desktop生成のAPI31/API36も各26項目、MPP設定11項目を再実行し成功。MPPは26クラスをAndroid DEXへ収録。今回はアカウント未登録のエミュレータでの検証で、実機チャット確認はv0.3.2のまま。
- 詳細・原本ハッシュ参照・実GUI手順・生成APKハッシュ・コマンドは [docs/testing/issue-8-manager-registers.md](docs/testing/issue-8-manager-registers.md)。ローカル証拠は `local/issue8/register-fix/`。今後Patcher更新ではDesktop生成APKの実行だけで済ませず、実Android Managerでの生成を比較する。
- Issueへ短い原因説明を返信済み。自動closeはしない。リリース後の返信・公開結果は次の追記へ記録する。

### v0.3.3公開・返信完了

- コードcommit `691092193ab07f26faabd216fb1ac0fd646846b0` のCI `43202588258`、Release `43202870466` が成功。タグv0.3.3と [Release](https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.3.3) を公開。
- 公開MPPをダウンロードして照合。SHA256 `c7b72128b63f6f4e91b0da79dcb56200dd5369f1380bfb57d14987aebe6a929c`、171035 bytesで、実Android Managerに読み込ませて検証したMPPと完全一致。CI生成物も全29 ZIPエントリが一致。
- Issue #8へ [短い返信](https://github.com/ryuya0124/gemini-microg-patches/issues/8#issuecomment-6821468926) を投稿。Android12で再現と解消を確認済みと伝え、ソース更新・原本Google APKの標準選択での再パッチを案内。Issueは閉じていない。投稿者の実機での結果は未確認。

## Issue #8 権限画面の追加返信・v0.3.4（2026-11-12）

- [追加返信](https://github.com/ryuya0124/gemini-microg-patches/issues/8#issuecomment-6822070486) はv0.3.3の起動成功と、Contacts→unknown actionという2つの権限画面。画像と実microG RE7.3.0を確認し、専用API31/API36 AVDで両画面・拒否後の再要求を再現した。
- unknown actionはmicroG所有EXTENDED_ACCESSにdescriptionがなく、Androidが代替文言を使うため。Googleから宣言を上書きしない。v0.3.4は権限前に用途を説明し、後回し/Back/拒否を尊重、不足分だけ要求する。OSの文言そのものを直したとは説明しない。
- JavaランタイムをD8→MPP内extensions/microg-permissions.bin→extendWithで統合。DialogFragmentを使い、選択はプロファイル別SharedPreferencesへ保存。すでに許可済みなら無表示。microG無効/未導入時は要求せず、有効化/導入後に試せる。
- 最終MPPを実Android Manager2.5.0で原本へ既定10パッチ適用・書き出し。生成APKでAPI31の48/48、API36の52/52権限UI項目が成功。同一署名での上書き更新と既存UID/許可維持、部分許可、拒否、再起動、取り消し、microG再導入、日本語を検証。英日画面も目視確認した。
- 既存回帰はDesktop生成で各API26項目、Managerの旧VerifyError比較16項目、MPP設定11項目が成功。静的検査へVerifyPermissionSetupを追加。MPP内26パッチクラスと2ランタイムクラスを検証し、JDK21/24のランタイムDEX一致も確認。
- 実機にはインストールや設定変更をしていない。アカウント未登録AVDの検証であり、チャット/認証成功や投稿者の実機結果とは区別する。詳細・ハッシュ・コマンド・テストハーネスの修正理由は [権限UI検証記録](docs/testing/issue-8-permission-ui.md)。ローカル証拠はlocal/issue8/permission-ui/。
- リリース本文は利用者の指示どおり変更点/修正点の2項目のみ。内部実装とテスト結果は本文に含めない。公開・返信の結果は次の追記へ記録する。

### v0.3.4公開・返信完了

- コードcommit `19370b98adfd825ba7aa0c45809c06642adaf239` のCI `43225699248` とRelease `43226055432` が成功。[v0.3.4](https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.3.4) を公開。
- 公開MPPをダウンロードして検証済みMPPと照合。173574 bytes、SHA256 `3958947638c8ecebe6f9752a4395dd4e24c2a55da88b7c1a1a4de956e0ac0393` で完全一致。公開SHA256SUMSのMPP/更新JSONも一致。本文は変更点2項目だけになっていることを確認。
- [Issue返信](https://github.com/ryuya0124/gemini-microg-patches/issues/8#issuecomment-6824765654) で権限の用途・事前説明・拒否後の再要求抑止を短く案内。システム文言自体は変わらないことを明記。Issueを閉じる操作は行っていない。
- 専用AVD2台は名前を確認して停止。実機接続やADBサーバーは停止せず、実機アプリも変更していない。証拠はMacのlocal/issue8/permission-uiとWindowsのoutputsへ保存。

## Issue #8 更新停止の追加返信・v0.3.5候補（2026-11-12〜13）

- 投稿者が汎用更新停止はGeminiに効かないと報告。短く確認したところ、画像はGemini自身の更新ではなくネイティブのUpdate your Google app画面だった。該当コメント6825468743。利用者は実ストアでのデバッグと、原因特定/再現/修正確認後の公開を明示。
- 公式Play Store入り専用API31 AVD GeminiPatch_PlayStore_API31 / emulator-5584を追加。利用者がWindowsのscrcpy画面から手動ログイン。ログイン中は操作・画面取得を止め、完了後にテストした。ストア54.0.09-31で公式Google/GeminiはOpen、クローンIDはItem not foundを確認。物理端末のアプリ/設定は変更しない。
- 原因を実APKで確定: Google/Gemini両方のversionCodeは2147483647になっていたが、Geminiの汎用ランタイムが他パッケージの値も自分の元コード345へ戻し、Googleを古いと誤判定。画像どおりの警告とStoreへの遷移結果を再現。
- Compatible Play Store Update Blockingをdefault追加し、汎用ランタイムの復元を自分の.morpheだけへ限定。未選択時はNoop。int/long/majorの既存処理を維持、レジスタ数を拡大しない。これは更新停止そのものを自動有効化するパッチではなく、公式の任意パッチとの互換修正。
- 再現中に、Gemini単体APKのエラー画像がdensity split依存で落ちる別件も発見。現行版のBardErrorLogoをframework画像へ変更し、コード1の低バージョンfixture/クローン未導入時も警告が正しく表示されることを確認。警告分岐や最低版チェックは無効化していない。新しいstyleフックを版別Kotlin/JSONへ記録。
- 最終MPPからDesktop+公式1.41で23/23、実Android Manager2.5/Patcher2.3+公式2.2で生成/保存した両APKでも同じ実ストアの23/23を成功。両方/片方の最大値、元のコード、foreign/own/major、同一署名ダウングレード拒否、真の不足/低コード、原本/アカウント維持を確認。
- default回帰API31/API36各26、MPP設定11も成功。追加のUniversalVersionProbeとVerifyUpdateCompatibilityで実APKと分岐/レジスタを検査。MPPは27パッチクラスをDEX収録。検証MPP SHA256 c8fde8dad57baba664fd8a8f948125fdeca77165b20a0cba37ad73b9ba771778。
- 詳細/コマンド/範囲/ハッシュはdocs/testing/issue-8-play-store.md。生UI XMLやAVDにはログイン情報があるためlocal/のまま公開しない。StoreログインとmicroG側のチャット認証は別で、今回は後者を確認したとは扱わない。
- リリース本文は変更/修正2点のみ。CI/配布物照合後に公開・短い返信を行う。署名キーは既存を維持し、公開APK/キー/生ログを添付しない。

### v0.3.5公開・返信完了（2026-11-13）

- コードcommit `cf964a6f4c2239015b678e9ad1b5f0d6e53ec5b0` のCI `43244021175` が成功。CI生成MPPが実APK生成・検証に使用したMPPとバイト一致した後にタグを作成。Release `43244474608` も成功し、[v0.3.5](https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.3.5)を公開した。
- 公開MPPを再ダウンロードし、182391 bytes、SHA256 `c8fde8dad57baba664fd8a8f948125fdeca77165b20a0cba37ad73b9ba771778`で一致。SHA256SUMSのMPP/更新JSONも照合済み。mainの更新JSONは0.3.5へ反映。本文は修正点2項目だけ。
- APK入力guard追加後のManager最終マトリクスも23/23成功。証拠はMacのlocal/issue8/play-store/manager-final-results、集計JSONのWindows控えはoutputs/v0.3.5-evidence。認証済UI XMLは公開しない。
- [Issue返信](https://github.com/ryuya0124/gemini-microg-patches/issues/8#issuecomment-6827381066)で原因と、原本両APKをsource既定選択＋任意の更新停止で再パッチする方法を短く案内。Issueは閉じていない。投稿者の実機での解消報告はまだない。
- 専用の旧回帰AVD5580/5582は名前を確認して停止。ユーザーがログインしたPlay Store AVD5584とWindowsのscrcpy画面は維持し、アカウント/公式アプリを消去していない。実機/Tail ADB/ADBサーバーは変更・停止していない。

## Issue #9 Patcher 2.5移行・メモリ削減（2026-11-24、未公開）

- [Issue #9](https://github.com/ryuya0124/gemini-microg-patches/issues/9)：Patcher 1.12向けのままで、メモリ使用が多くMorpheが落ちるとの報告。作業はworktree `/Users/ryuya/Documents/GeminiPatch-issue9`、branch `fix/issue9-patcher-2.5`（origin/main基準）。mainの未コミットのIssue #8候補とは混ぜていない。
- 主因はMPPの `Patcher-Version: 1.12.0`。Patcher 2.xは2.0未満のバンドルが1つでもあると全バンドルで全リソースを先に展開する旧動作になる。2.5.0宣言に変更し、`replaceStrings()`で文字列置換、変更するクラスだけmutable化、索引構築前にリソーステーブルを読む読み取り専用の依存を追加。
- Desktop 2.3.0で旧v0.3.5出力とDEX全クラス・aapt2のリソース/文字列/Manifestが一致。6GB上限でGoogleのRSS 3.8GB→2.1GB、6.3秒→2.7秒。必要ヒープの下限は旧新とも約1GBでAPK自体が決める。repoの全検証が成功。詳細は docs/testing/issue-9-patcher-2.5.md。
- 未実施：Android Manager 2.7.1の実GUI生成と実機/AVDでの起動（専用AVDはWindows側）。公開・タグ・Issue返信もまだ。

## 2026-11-30 Google 17.78.15.sa.arm64

Google の単体 APK `17.78.15.sa.arm64`（`301841543`）に対応した。DexKit の候補の照合方法、Satin Application への変更、Android 12 と 17 の上書き検証は [対応記録](docs/testing/google-17.78.15-sa.md) に記載。Mac の `~/Documents/GeminiPatch-177815-audit/` に元 APK、検証用 MPP、比較結果とログを保管した。

## 2026-12-05 ビルド依存の更新と新版確認

- Morphe Desktop 2.6.3（Patcher 2.8.2）、公式Morphe patches 2.5.0、Kotlin 2.5.0、R8/D8 9.5.34、DexKit 2.3.1に更新。FlatBuffersはDexKitの上流指定の23.5.26を使う。
- Patcher 2.8.2で直接コンパイルすると、命令追加のオーバーロード解決が変わり、旧エンジンで実行時エラーになった。MPPのコンパイルとD8のクラスパスはPatcher 2.5.0のAPIに固定し、適用・静的検証には新しいDesktopを使う。旧Patcher 2.5.0でも既定のGoogle 13パッチ・Gemini 4パッチが適用できた。
- DexKitのホストライブラリを再ビルドし、Google `17.78.15.sa.arm64` の12探索ルールを実行した。2.3.0との候補差分はない。検証ログはMacの `~/Documents/GeminiPatch-deps-20261205/local/` にある。
- 次の候補はGoogle `17.80.18.ve.arm64`（`301844614`）と `17.80.18.sa.arm64`（`301844619`）のAndroid 11以上向けnodpi単体APK、Gemini `1.0.1029085851`（`361`）のXAPK。新版は配布情報を確認した段階。 [Google ve](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-80-18-release/google-app-17-80-18-ve-arm64-android-apk-download/) · [Google sa](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-80-18-release/google-app-17-80-18-sa-arm64-3-android-apk-download/) · [Gemini](https://apkpure.net/google-gemini/com.google.android.apps.bard/versions)

## 2026-12-05 Google 17.80.18 / Gemini 361

Google `17.80.18.ve.arm64` とGemini `1.0.1029085851` の2種類のベースAPKに対応。版別フック、Android 12・17の起動と更新停止オプションの検証は[対応記録](docs/testing/apps-2026-12-05.md)。検証ログは `~/Documents/GeminiPatch-178018-audit/`。

- [Issue #9](https://github.com/ryuya0124/gemini-microg-patches/issues/9#issuecomment-7431893226)に単体APKと分割APKのメモリ差を返信。
- [Issue #10](https://github.com/ryuya0124/gemini-microg-patches/issues/10#issuecomment-7431943399)に調査状況を返信。MicroG-RE 7.4.0のPhenotypeサービスは登録された名前空間のスナップショットを取得する。Google新版ではTask送信、ナビゲーション、候補表示に個別の可用性判定があるが、報告されたアカウントでのフラグと動作は未確認。
- [Issue #12](https://github.com/ryuya0124/gemini-microg-patches/issues/12#issuecomment-7431982687)に既存公開版の対応と起動テスト結果を返信。ログイン後の「Update App」は再現条件を確認中。

Google 17.80.18.sa.arm64も登録した。Android 12・17で新版Geminiのログイン画面まで確認。Issue #9は公開済みのPatcher対応、#12は指定ペアの再検証を根拠にクローズした。#10は[調査メモ](docs/testing/issue-10-task-mode.md)を参照。MicroG-REの自動登録でクローンが除外される経路を確認した。アカウントごとの同期・Task表示は未確認。

## 2026-12-05 会話の更新警告

実機で会話中の警告が確認されたため #12 を再オープンした。17.78.14.veでは会話警告フックが適用されない版別定義の欠落があった。各Google対応版の受信箇所を登録し、日英の既知の更新警告を識別する共通処理を追加した。実機のGoogleを同じ版・同じ署名で上書き後、元の会話に入力欄が表示され、警告が出ないことを確認した。[検証記録](docs/testing/conversation-update.md)。

## 2026-12-05 Chat / Task とメディア共有

候補はMacの ~/Documents/GeminiPatch-task-switch にある。[Issue #10の検証](docs/testing/issue-10-task-mode.md)と[関連パッチの比較](docs/testing/related-sources.md)に、対応版、再現条件とエミュレータの確認範囲を記録。Task表示の検証用パッチはMorpheで手動選択する。実機のMicroG-REは7.4.0だった。公開版への反映前にTask利用可能なアカウントで表示と切り替えを確認する。

v0.3.14ではGoogle対応8版すべてにChat / Taskのオプションを登録した。以後のGoogle追加時はCIが登録を検査し、APK更新スクリプトで分岐と共有プロバイダーを検査する。旧版と修正版をAndroid 12・17で比較した結果と17.70.11の入力条件は[検証記録](docs/testing/issue-10-task-mode.md#v0314のリリース検証)を参照。

## 2026-12-05 派生版との機能差分

作業ブランチはMacの ~/Documents/GeminiPatch-feature-parity にある feature/gemini-native-features。[対象機能と検証範囲](docs/testing/related-sources.md)に、元APKからの調査方法と版別登録の注意を記録。MPP候補は build/release/gemini-microg-patches-0.3.15-native-features.1.mpp、検証ログは local/audit にある。ログイン後の確認はTaskが利用可能なアカウントで行う。

## 2026-12-09 Google 17.80.19.ve

- Macの作業ツリーは `~/Documents/GeminiPatch-update-20261209` の `support/google-20261209`。取得したGoogleの元APKは `~/Documents/GeminiPatch-current/local/audit/google-20261209/301844642.apk`。
- Google 17.80.19.ve.arm64 / 301844642を版別プロファイルに登録。会話更新警告、振動、Chat / Task、Task履歴を含む既定パッチと静的検証を通し、Android 12・17でGeminiのログイン画面に到達した。
- 17.82.15のVE・SAは元APKの取得待ち。[版別検証メモ](docs/testing/apps-2026-12-09.md) にバリアントと取得先、再開時に使うログを記載した。

## 2026-12-10 Google 17.82.15.ve

Google 17.82.15.ve.arm64 / 301847836の単体版とmdpi分割版を登録。通常の有効パッチを両形式に適用し、Android 12での上書き更新とAndroid 17での分割版起動を確認した。[検証記録](docs/testing/apps-2026-12-10.md)

## 2026-12-12 Google 17.82.19.ve

Google 17.82.19.ve.arm64 / 301847980の単体APKを登録し、Android 12・17で上書きしてGeminiのログイン画面まで確認した。カテゴリ付きの設定トップに振動設定が追加されない経路を特定し、該当するGoogle 7バリアントに対応した。実機での再確認とIssue #13の再現は引き続き必要。[検証記録](docs/testing/apps-2026-12-12.md)に振動設定の再現と修正確認、公式版とパッチ版のモデル選択比較を記載した。

## 2026-12-12 Google 17.82.15.sa

Google 17.82.15.sa.arm64（301847841）の単体APKに対応した。APKMirrorから取得し、既存のGoogle署名に一致した。SatinのApplication、カテゴリ設定、Task履歴およびフラグの参照を[版別の検証記録](docs/testing/google-17.82.15-sa.md)に記載した。Android 12・17でログイン画面まで確認した。

## 2026-12-12 v0.3.19 と Issue #13

17.82.15.sa対応のv0.3.19をGitHub・Forgejoに公開。公開MPPのSHA-256は `08b43293dedcccf92eac854c6de0e69d1961f5a41bf3dc36604ef2022f31f41a`。GitLabは公開直後にv0.3.18だった。

[Issue #13の再現条件と回帰テスト](docs/testing/issue-13-model-policy.md)を記録。修正候補は `fix/model-policy-refresh` で検証。v0.3.19には含まない。Macの `local/issue13b/` に検証ログと評価用MPPを保管した。実機更新・Issue返信は行っていない。報告者のライブ応答の確認が残る。

## 2026-12-12 Issue #13 の実機検証版

- 77b9d86 の検証版を Google 17.82.19.ve.arm64 に適用し、従来の Play ストア更新停止設定を維持。Android 17 エミュレーターで利用条件が省略されたときの鍵と Upgrade の判定を再検証し、Galaxy のセキュアフォルダに上書きした。Gemini と microG は変更していない。
- [Issue #13 に返信済み](https://github.com/ryuya0124/gemini-microg-patches/issues/13#issuecomment-7648101311)。未公開。実機の Pro アカウントでモデル一覧更新後の鍵表示とタップ時の案内を確認し、送信後の Auto 復帰と同じ原因かを切り分けるまで開いたままにする。[再現条件と検証手順](docs/testing/issue-13-model-policy.md)

## 2026-12-12 PR #14

MrEAlderson さんのコミットを保持してマージし、Google 各版のアシスタント起動判定を登録。17.82.15.sa で ve のクラス名を引き継がないようにした。Android 12 と 17 の比較手順と確認範囲は [アシスタントとモデル利用条件のテスト](docs/testing/assistant-overlay.md) を参照。

## 2026-12-12 Google 17.54.18.ve と 17.70.11.ve のサポート終了

v0.3.20 の次版から Google 17.54.18.ve.arm64 と 17.70.11.ve.arm64 を対象外とする。最古の対応版は標準ビルドで使う 17.72.17.ve.arm64。Morphe の対応版、実行用の定義、更新監視用の JSON を合わせる。ランチャーは既存の 4 版を維持する。旧版の検証記録は過去の結果として残す。

## 2026-12-12 v0.3.21

PR #14 を含む Google 10 版・Gemini 4 版の構成。Morphe の表示リストも検査。Galaxy のセキュアフォルダは Google 17.82.19.ve.arm64 を上書き済み。[実機で確認した範囲](docs/testing/assistant-overlay.md) を参照。システムの既定アシスタントは変更していない。

## v0.3.25 以降の新版確認

- Google または Gemini の版・バリアントを追加するたびに [Issue #13 の動作確認表](docs/templates/issue-13-regression.md) を使う。`prepare-apk-update.sh` は REPORT.md の隣に表を生成し、再実行しても手書きの結果を保持する。合成 ID と実アカウントの切り替え、Task の画面表示と実行・履歴からの進捗確認を区別する。
- v0.3.25 公開直後の調査で APKPure は Google 17.82.19.ve と Gemini 1.0.1029085851 まで。APKMirror では下記が追加候補。配布ページの記載であり、署名・DEX・動作は未確認。元 APK と照合するまで Morphe の対応リストには入れない。

| 候補 | versionCode |
| --- | --- |
| [Google 17.82.20](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-82-20-release/) | ve.arm64 301848016、sa.arm64 301848021 |
| [Google 17.83.20](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-83-20-release/) | ve.arm64 301849852、sa.arm64 301849857 |
| [Gemini 1.0.1032414195](https://www.apkmirror.com/apk/google-inc/google-gemini/google-gemini-1-0-1032414195-release/) | 369 |
| [Gemini 1.0.1034530248](https://www.apkmirror.com/apk/google-inc/google-gemini/google-gemini-1-0-1034530248-release/) | 373 |

## 2026-12-15 v0.3.26-dev.1

- [Issue #15・#16 の調査と残件](docs/testing/issues-15-16.md)。両アプリを同じ MPP で更新する。新しい版では [追加の動作確認表](docs/templates/issue-15-16-regression.md) を #13 と併用する。特に通常チャットの新規作成、再起動後の一覧、検索からの追送を確認する。
- 動画のカテゴリと縦横比、Android 17 の文字アバター、未導入 ROM と Samsung の表示は残件。カスタムアイコンは機能要望として保留。Issue の返信・クローズは未実施。

## 2026-12-15 v0.3.26-dev.2

Android 17 の文字アイコンはキャッシュなしで再現し、写真取得の修正後に再表示を確認した。dev.1 の全変更を含む。動画カテゴリ・縦横比、標準サービス未導入 ROM、One UI 見出し、報告者固有の会話は引き続き要確認。安定版は v0.3.25。

- [Google 17.84.16.ve / 17.85.19.ve の対応と検証](docs/testing/google-17.85.19.md)

- [Gemini 444 の版名変更、検出とエミュレーター検証](docs/testing/gemini-444.md)

- [Task の進捗パネル修正と動画の縦横比の調査](docs/testing/task-panel-video.md)（0.3.28-dev.1、ローカル検証）

## Morphe Manager 2.11.0 / 2.12.0-dev.6

[MPP の読み込み、対応端末情報、警告とメモリの検証](docs/testing/manager-2.12.md)。0.3.29-dev.1 はローカル検証用。Manager から Gemini 361 が案内されても 444 の元 APK を選択できる。

## v0.3.29

[正式版の検証結果](docs/testing/manager-2.12.md#正式版-0329)。Manager 2.11.0 と 2.12.0-dev.7 で確認済み。未ログイン時の Discover 接続エラーは前版でも再現。

## Discover のログイン案内

[未ログイン時の再現条件と回帰確認](docs/testing/discover-signed-out.md)。ローカル 0.3.30-dev.1。純正アプリでも同じ拒否を確認し、既定パッチで純正のログイン案内へ誘導する。ログイン後のフィードは未検証。

## v0.3.30

[Discover 未ログイン案内の正式版確認](docs/testing/discover-signed-out.md#正式版-0330)。今後の Google アプリ対応では、既定の MicroG Account Permissions に含まれる Discover の描画処理を全入力で検出し、認証エラーとオフラインの表示を分けて確認する。

## Google 17.85.20 と 17.84.16.sa の追加

[検証内容と次回の確認点](docs/testing/google-17.85.20.md)。Manager 2.12.0 の標準選択で検証したローカル版は 0.3.31-dev.2。公開用のバンドル情報は v0.3.30 のまま。更新チェックでは ve と sa を別々に確認する。`--review` で通知済み候補と片方だけ登録されている版も確認できる。今後も対応版を変更したら Mac の既存の監視ジョブを再登録する。

## v0.3.31

[17.84.16.sa と 17.85.20.sa / ve の正式版検証](docs/testing/google-17.85.20.md#正式版-0331)。Google の更新停止と C アイコン併用時は [CLI の引数順](docs/testing/launcher-icons.md) に注意。クローン検査では更新停止を有効にした Google にだけ `--update-blocked` を渡す。

## v0.3.32

[Google 17.86.10 の変更点と全版の検証手順](docs/testing/google-17.86.10.md)。新しい版を追加するときは UI の共有読み取り位置とモデルのテスト用フィールドを照合し、scripts/emulator/test-google-matrix.sh で振動設定の保存・再読込も確認する。

## Gemini 444 の追加バリアント

[ログイン済みエミュレーターでの追加検証](docs/testing/google-17.86.10.md#signed-in-tests)。同じ versionName と versionCode でも最小 API が異なる。今後は新しい Gemini を確認する際に Android 9・10・12L 向けの各 base.apk を確認する。v0.3.32 の公開ファイルはそのまま。v0.3.33 で 444 の対応情報を更新。

## PR #17 の統合と回帰確認

[検証環境と結果](docs/testing/assistant-improvements.md)。音声言語は全対応版で登録が必要。連携先の初期値は元のアプリ。

## microG の位置情報サービス

[接続の条件と確認結果](docs/testing/microg-location.md)。microG に位置情報の権限がある場合だけ接続する。ログイン後の Gemini での動作は未確認。

## 音声入力の言語

[Gemini が聞き取る言語](docs/testing/voice-languages.md)。対応中の Google 全版で登録。ログイン後の Gemini での動作は未確認。

## パッチ済みアプリの連携

[他のパッチ済みアプリを Gemini から使う](docs/testing/patched-apps.md)。Android の API 名だけを使うため版別の追加作業はない。ログイン済みの設定画面とテスト用アプリの起動を確認。サービスを介した音声操作は未確認。

## 2026-12-27　Google 17.86.11.sa

[Manager 2.13.0、Desktop 2.9.0、MicroG 8.0.1-dev.1 の検証結果](docs/testing/google-17.86.11.md)。0.3.36 で配信用のバージョン情報を更新した。17.86.11.ve.arm64 は実際の APK を入手してから別に登録する。

[Issue #21 の履歴と再起動テスト](docs/testing/issue-21.md)。空のタスクは対処済み。HyperOS での復帰失敗は未確認。

## 2026-12-28　非クローン版 Google のアイコン

[Issue #20 の原因、上書き検証、再発防止テスト](docs/testing/issue-20.md)。元の起動先を外す処理はクローン確定時だけ行う。

## 2026-12-28　MicroG 更新通知と APK 監視

[更新案内の再現・修正と Manager / Desktop の検証](docs/testing/microg-updates.md)。配布先改名の影響を受けた既存版は両アプリを再パッチする。Mac の監視は毎朝9時20分、登録元から次の正式版を準備するときに対応版を同期する。[監視の再登録と手動更新](docs/hook-analysis.md)。Google 17.86.11.ve.arm64・17.85.19.sa.arm64 は実ファイル未確認。

## 2026-12-30 Google 17.88.13

[ve・sa の検証記録と残作業](docs/testing/google-17.88.13.md)。Mac の毎朝 9:20 の監視に APKMirror を追加。次の確認はログイン済みテスト環境での送受信と会話継続。microG のログイン画面到達と区別して記録する。
