# Hoshiori — はてなブックマークAndroidアプリ向け非公式Morpheパッチ集

Hoshioriは、はてなブックマークのAndroidアプリで気になる表示や記事閲覧時の動作を調整する、個人制作の非公式パッチ集です。はてな公式とは無関係です。

**公開版：v0.7.8。対応アプリはHatena Bookmark 5.80（versionCode 58000）のみです。** 5.84など、ほかのバージョンには対応していません。パッチの利用にはMorphe Managerと対応する5.80のAPKが必要です。APK本体はこのリポジトリでは配布していません。

[**Morphe Managerにパッチソースを追加する**](https://morphe.software/add-source?github=rikunode/hoshiori)

ソースを手動で登録する場合のURL：

```text
https://github.com/rikunode/hoshiori
```

## できること

主な機能は次の9つです。Morphe Manager上には、設定画面の入口・Activity登録・ドロワー制御を含む計10件のパッチが表示されます。

1. **PR記事の非表示**：記事一覧に混ざるPR記事を一覧データの処理段階で除外します。通常記事と、利用者が設定したミュート機能の処理は維持します。
2. **「今週のブクマ数ランキング」のお知らせ非表示**：「ブクマ数ランキング」を含むお知らせだけを対象にします。ほかのお知らせは原則そのままです。設定キーは `hideWeeklyRanking`（既定ON）。
3. **アプリ内ブラウザの広告ブロック**：はてブから開いた記事のWebViewで、リストに基づく広告関連の通信を遮断し、一部の広告枠を隠します。記事本体の通信は対象外です。すべての広告が消えるわけではありません。
4. **記事サイトのCookie・Webストレージ保持**：記事を閉じたときのCookie全削除と、アプリ起動時のWebストレージ全削除を抑止します。NHK ONEで利用設定が繰り返し求められる問題への対策です。**NHKだけでなくほかのサイトのログイン情報なども残る**ため、下記の注意事項を確認してください。
5. **クローン化**：パッケージ名などを変更し、元アプリを残したまま改造版を別アプリとしてインストールできるようにします。パッチ適用後の表示名はクローン化の有無にかかわらずHoshioriです（既定の設定Activity登録パッチ、またはクローンパッチの適用時）。既存アプリの設定やログイン情報は自動移行されません。
6. **記事カードから記事を開く**：ブックマーク詳細画面の記事タイトル・サムネイル・カードの余白をタップすると、記事本体をアプリ内ブラウザで開きます。「◯◯ users」表示、ユーザー名・アイコン、フォロー、スターの動作はそのままです。

7. **PR記事専用タブ**：通常の記事一覧で取得したPR記事だけをホームのPRタブに集約します。初期設定はOFFです。
8. **Xのアプリ誘導を非表示**：Xのポストページのアプリ誘導モーダルと下部バナーを非表示にします。初期設定はOFFです。ログイン導線は残します。

9. **記事のスマホ表示**：幅600dp未満ではモバイルUAと端末幅のビューポートを使用します。既定ON、幅600dp以上は元の挙動です。記事内広告ブロックパッチに同梱し、アプリ内設定で独立に切り替えられます。次に記事ブラウザを開いたときから反映します。

Ad-Shield採用サイトでは記事を読めることを優先して既知の9ローダードメインを許可するため、広告が再挿入される場合があります。

10件のパッチはManager上で既定で有効です。Xのアプリ誘導非表示は広告ブロックパッチに含まれ、アプリ内では既定OFFです。Manager側でパッチを組み込むかを決め、組み込み済みの機能はアプリ内のHoshiori設定でも切り替えられます。Managerで無効にした機能をアプリ内設定から有効にすることはできません。

## 導入方法

1. [Morphe公式サイト](https://morphe.software/)からMorphe Managerを導入します。
2. Managerの「Sources（パッチソース）」を開き、上記のリポジトリURLを追加してソースを更新します。上の「パッチソースを追加する」リンクから登録しても構いません。
3. **v0.7.8のパッチが10件表示されること**を確認します。0件、エラー、対応外の表示が出た場合は、そのまま適用せずソースとバージョンを確認してください。
4. パッチ適用画面で、**Hatena Bookmark 5.80（versionCode 58000）** のAPKを選びます。5.84などを選ばないでください。
5. 利用したいパッチとオプションを選択し、Managerでパッチを適用します。生成されたAPKを確認してからインストールしてください。
6. まず記事一覧とアプリ内ブラウザが正常に開けるか確認し、必要に応じて各機能を試してください。クローン化を使う場合は、元アプリをアンインストールする必要はありません。

画面構成や導入時の注意点は、[日本語の導入ガイド](docs/MORPHE_MANAGER_SETUP_JA.md)にもまとめています。

## オプション

| 設定キー | 初期値 | 内容 |
|---|---|---|
| `hideWeeklyRanking` | ON | ランキングのお知らせを非表示にします。 |
| `blockInAppBrowserAds` | ON | 記事WebViewの広告関連通信と一部の広告枠を遮断・非表示にします。 |
| `updateAdBlockLists` | ON | 広告ブロック用リストを最大24時間に1回の頻度で更新します。 |
| `preserveArticleWebStorage` | **ON** | 記事終了時のCookie消去とアプリ起動時のWebストレージ消去を抑止します。OFFで元の自動消去動作に戻ります。 |
| `openArticleFromBookmarkCard` | **ON** | ブックマーク詳細画面の記事カードをタップして、記事をアプリ内ブラウザで開きます。OFFで元の操作に戻ります。 |

クローン化とPR記事非表示にはManager上の個別オプションはありません。PR非表示は、パッチが組み込まれていればアプリ内のHoshiori設定でON/OFFできます。クローン化はインストール時にのみ決定されます。

## Hoshiori専用設定

はてブアプリの「設定」→「アプリ設定」内の「Hoshiori」を開きます。変更内容はアプリ専用の `hoshiori_settings` に保存されます。Morphe Managerのパッチ選択と既存オプションはそのまま維持されます。

- **記事一覧**：PR記事非表示、ランキングお知らせ非表示、PR記事専用タブ（`showPrTab`、既定OFF）のON/OFF。
- **記事の閲覧**：広告ブロック・フィルター自動更新・Cookie保持・コメント詳細から記事を開く機能・Xのアプリ誘導非表示（`hideXAppPrompts`、既定OFF）のON/OFF。Xの設定は広告ブロックの実行時設定と独立しています。
- **表示のカスタマイズ**：サイドバーの既存項目の表示／非表示と、元のグループ内での並び替え。「設定」項目は常に表示します。
- **アプリ情報**：クローン化の状態を表示。アプリ内でクローン状態は変更できません。

PRタブがONの間は通常タブからPR記事を除外し、読み込んだ一覧からPR記事を最大300件、重複を除いて一時保持します。独立した全PR記事取得APIや永続保存は使用しません。OFFに戻すとPRタブが消え、PR非表示の元の設定に従います。

切替は次の画面表示や再読込など、対象処理が再実行される際に反映されます。Cookie保持をOFFにしても、すでに保存済みのCookieがその場で即時削除されるわけではありません。

## 利用前の注意

- **対象は5.80だけです。** 元APKは古いバージョンであり、2024年当時のものです。第三者の配布元から入手する場合、署名やハッシュの一致だけでは安全性や脆弱性の不存在を保証できません。
- **Cookie保持は既定ONです。** NHK ONE以外の記事サイトでもCookie・ログイン状態・追跡用データが長く残る可能性があります。自動消去を優先する場合は `preserveArticleWebStorage` をOFFにしてください。利用者自身によるデータ消去やログアウトの処理は変更していません。
- **広告ブロックは完全ではありません。** 記事が正しく表示されない場合は、まず `blockInAppBrowserAds` をOFFにして比較してください。
- **クローン化しても起動が保証されるわけではありません。** ライセンス確認などの影響で起動できない場合があります。Androidの安全保護を無効化して回避することは推奨しません。
- **全機能の実機動作が保証されているわけではありません。** PR記事の除外は利用者の実機で確認されていますが、すべての画面・ログイン状態・機能を網羅的に検証したものではありません。広告ブロックなどの実機確認には未完了の項目があります。

## 広告フィルターの自動更新

[GitHub Actionsの日次処理](.github/workflows/update-filters.yml)で、[EasyList](https://raw.githubusercontent.com/easylist/easylist/gh-pages/easylist.txt)と[AdGuard日本語フィルター](https://raw.githubusercontent.com/AdguardTeam/FiltersRegistry/master/filters/filter_7_Japanese/filter.txt)の対応ルールを取り込み、[filter-dataブランチ](https://github.com/rikunode/hoshiori/tree/filter-data)に圧縮済みのリストを公開しています。

アプリ側は[配布ファイル](https://raw.githubusercontent.com/rikunode/hoshiori/filter-data/filters.json.gz)を最大24時間に1回確認します。取得や検証に失敗したときは、既存の有効なリストを利用します。更新を止めたい場合は `updateAdBlockLists` をOFFにしてください。

利用するフィルターのライセンスは、EasyListがGPL-3.0-or-later／CC BY-SA 3.0-or-later、AdGuardがGPL-3.0です。出典・ライセンス表記は[NOTICE](filter-lists/NOTICE)にまとめています。

## 更新履歴と検証

- **v0.2.1**：記事一覧のPR除外処理を修正。利用者による実機確認あり。
- **v0.3.1**：ランキングお知らせ非表示パッチのDEXガード値を修正。
- **v0.4.2**：記事WebViewの広告ブロック処理に関するクラッシュ原因を修正。
- **v0.4.3／v0.4.4**：Cookie・Webストレージ保持機能を追加し、既定ONへ変更。
- **v0.4.5**：配布リポジトリをHoshioriに改名し、広告フィルターの取得先URLを更新。パッチの動作ロジックは変更していません。
- **v0.5.0**：ブックマーク詳細画面の記事カードから記事を開くパッチを追加。初期設定はON。
- **v0.6.0**：アプリ内にHoshiori専用設定画面を追加し、既存機能の実行時切替とドロワーの表示・並び順の変更に対応。PR専用タブはデータのページング統合を確認できず未実装。
- **v0.6.1**：設定画面に Hoshiori が表示されない不具合を修正。
- **v0.7.0**：Hoshiori入口をアプリ設定グループへ移動・左揃えにし、取得済みPR記事を集約する専用タブを追加（既定OFF）。

- **v0.7.1**：PR専用タブの表示を通常フィードと同じ記事カードに変更。
- **v0.7.2**：Xのポストページに限定したアプリ誘導の非表示設定を追加（既定OFF）。

- **v0.7.3**：パッチ束の表示名をHoshioriに変更し、説明文を現行機能に合わせて更新（機能変更なし）。

- **v0.7.4**：TBS NEWS DIGなどで記事の読込エラーを誘発するローダー系3ドメインを遮断対象から除外。既存キャッシュにも適用。

- **v0.7.5**：クローン版のアプリ表示名とランチャー表示名をHoshioriに変更。通常構成の表示名は維持。

- **v0.7.6**：通常構成でもアプリとランチャーの表示名をHoshioriに変更。共有文字列リソースは維持。

- **v0.7.7**：記事WebViewのスマホ表示を既定ONで追加。幅600dp以上は通常表示。

- **v0.7.8**：Ad-Shieldローダー9ドメインを保護対象に拡張し、エラー報告先へのメインフレーム遷移を抑止。

開発者向けのビルド確認手順：

```bash
./gradlew.bat :patches:generatePatchesList --offline
python scripts/validate_morphe_release.py
python -m unittest discover -s tests -v
```

ビルド成果物は `patches/build/libs/patches-0.7.8.mpp` です。ソース情報は `patches-bundle.json` とビルドで生成される `patches-list.json` に含まれます。実APKはリポジトリに含まれないため、GitHub Actions上の検証と実APKでの確認には範囲の違いがあります。

### アプリ表示名の確認（5.80実APK、端末不要）

ビルド後、Morphe Desktop CLIで同じ5.80 APKに対し、クローンパッチを有効にした既定構成と、そのパッチのみ無効にした通常構成を別々に適用します。以下の例では `$jar`、`$src`、`$aapt` をそれぞれCLIのJAR、元APK、Android SDKのaaptへのパスに設定します。

```powershell
$bundle = "patches/build/libs/patches-0.7.8.mpp"
java -jar $jar patch "--patches=$bundle" --out=clone.apk --result-file=clone.json $src
java -jar $jar patch "--patches=$bundle" "--disable=Clone Hatena Bookmark for safe side-by-side testing" --out=normal.apk --result-file=normal.json $src
& $aapt dump badging clone.apk
& $aapt dump badging normal.apk
```

両構成で `application-label` と `RootMenuActivity` の `label` が Hoshiori であること、パッケージ名がクローンでは `com.hatena.android.bookmark.morphe`、通常構成では `com.hatena.android.bookmark` であることを確認します。`aapt dump --values resources` で共有の `string/app_name` が元の「はてなブックマーク」のままであることも確認します。APKはインストールしません。
