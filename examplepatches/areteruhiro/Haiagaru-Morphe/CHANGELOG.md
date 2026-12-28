# Haiagaru v1.86.3 (2026-12-28)

### 修正

- 投稿画面のスレタイ・本文・行数・最長行の上限カウンターを1行にまとめました。画面幅が狭いときは横スクロールで確認できます。
- 投稿上限の表示と、上限を超えた入力の赤色表示を個別にオン・オフできるようにしました。両方とも初期値はオンです。
- 赤ID自動NGで、自分の書き込みとしてマークされたレスを除外するようにしました。5ch形式・したらばのスレURLを指定してスレ単位で除外する設定も追加しました。
- 242の「非表示NGを表示」で赤ID自動NGによる表示制限も解除するようにしました。
- 242のChMate標準設定画面で、画面切替アニメーション省略がスクロールにも適用される問題を修正し、不要な設定描画処理を削減しました。HOMEの画面切替省略は維持しています。

191・226・242のビルド、パッチ適用、実機での投稿上限表示と赤IDの除外判定を確認しました。242の設定画面のスクロールは実機で計測し、描画遅延の数値にはばらつきが残っています。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.86.2 (2026-12-27)

### 修正

191・226で未読タブの並び順保持が他のタブの再タップまで抑止していた問題を修正しました。スレ・板のタップによる並び順切替と、別タブから戻った際の並び順保持を191・226・242の実機で確認しました。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.86.1 (2026-12-27)

### 修正

アプリ起動時やスレ本文から板へ移動するとき、既知の広告枠を初回描画前に閉じ、必要な場合のみ一度レイアウトをやり直します。191・226・242共通の処理です。3版のAPKパッチ適用と191実機で板への遷移を確認しました。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.86.0 (2026-12-27)

### 修正

新しいHOME／スレ画面を起動してから旧Activityを閉じる順に変更しました。タブ切替のアニメーション省略が有効な場合は、Activity間も0ms遷移にします。

ローカルMPPビルド成功。191の実機での画面確認は未実施。


### 追加機能

したらばStormのバックアップから、板・スレのお気に入り、既読位置、保存レス、検索・キーワードグループ、NG設定、複雑なスレッドグループ条件、DATログを復元できるようにしました。復元したスレとログはChMate標準一覧へ登録します。

設定プリセットと初期化の対象を広げ、現在のプリセット名と変更印を揃えます。Siki同期でmachi.toのスレURLを扱えるようにし、同期バックアップへStormのオフラインログを含めます。投稿画面ではジェスチャーと文字入力・選択が競合しないようにします。

191ではツリー表示切替の前後で表示中のレス番号と画面位置を保持し、同じレスへ戻します。未読・履歴のタブ別並び順保持は242相当の既存動作を使います。226はMorpheのエキスパート設定でのみ選択できる実験対象にします。

WindowsでAndroid拡張とMPPをビルドしました。実機での191ツリー切替確認は未実施です。


### 改善

- Realmライブラリを圧縮してMPPを軽量化

Storm復元用RealmライブラリをMPP本体から分離しました。追加ZIPを選択した場合だけ4 ABIをSHA-256検証して生成APKに組み込みます。未選択時は他のHaiagaru機能を維持し、Storm復元には追加ライブラリが必要なことを表示します。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.86.0-dev.4 (2026-12-27)

### 改善

Storm復元用RealmライブラリをMPP本体から分離しました。追加ZIPを選択した場合だけ4 ABIをSHA-256検証して生成APKに組み込みます。未選択時は他のHaiagaru機能を維持し、Storm復元には追加ライブラリが必要なことを表示します。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.86.0-dev.4 (2026-12-27)

### 軽量化

Storm復元用RealmライブラリをMPP本体から分離し、必要な場合に追加ZIPを選ぶ形式にしました。追加ZIPは4 ABIのライブラリをXZ圧縮して収録し、適用時にSHA-256を照合して展開します。未選択でも他のHaiagaru機能は利用できます。MPP本体は17.97MBから8.63MBへ約9.34MB小さくなり、追加ZIPは9.34MBです。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.86.0-dev.3 (2026-12-27)

### 改善

- Realmライブラリを圧縮してMPPを軽量化

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.86.0-dev.3 (2026-12-27)

### 軽量化

Storm復元用RealmライブラリをMPP内でXZ圧縮し、適用時に展開するようにしました。4種類のCPUアーキテクチャ対応を保ったまま、MPPは21.45MBから17.97MBへ約3.48MB（16.2%）小さくなります。展開後の全ライブラリが元データと一致することを確認しました。

### 修正

新しいHOME／スレ画面を起動してから旧Activityを閉じる順に変更しました。タブ切替のアニメーション省略が有効な場合は、Activity間も0ms遷移にします。

ローカルMPPビルド成功。191の実機での画面確認は未実施。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.86.0-dev.1 (2026-12-27)

### 追加機能

したらばStormのバックアップから、板・スレのお気に入り、既読位置、保存レス、検索・キーワードグループ、NG設定、複雑なスレッドグループ条件、DATログを復元できるようにしました。復元したスレとログはChMate標準一覧へ登録します。

設定プリセットと初期化の対象を広げ、現在のプリセット名と変更印を揃えます。Siki同期でmachi.toのスレURLを扱えるようにし、同期バックアップへStormのオフラインログを含めます。投稿画面ではジェスチャーと文字入力・選択が競合しないようにします。

191ではツリー表示切替の前後で表示中のレス番号と画面位置を保持し、同じレスへ戻します。未読・履歴のタブ別並び順保持は242相当の既存動作を使います。226はMorpheのエキスパート設定でのみ選択できる実験対象にします。

WindowsでAndroid拡張とMPPをビルドしました。実機での191ツリー切替確認は未実施です。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0 (2026-12-26)

### 修正

Release Haiagaru 1.85.0-dev.14 [skip ci]

- 191版にもスレ内文字サイズ上限50を追加

191に加え226・242も、検索欄の文字選択時に画面全体を下へずらす処理を無効化し、標準の選択操作を利用する。

報告921・924・967の再現経路に対応。Compose版の設定検索欄で開始したタッチを文字選択・コピーに優先し、検索欄外では既存のジェスチャーを維持する。191・226・242のパッチ適用と実機操作を確認。

- HOMEの標準スレ一覧で不要な区分の再構築を省き、ラベルの処理を軽量化。
- 広告の非表示確認はビューの状態が変わったときに実行し、重複する処理を抑制。
- HOMEの検索欄の探索と取得を軽量化。
- ツールバーのアイコンと登録板のラベル取得を高速化。
- スレ表示中の画面全体の再走査と通常の日本語に対する絵文字処理を削減。
- 191／226／242版に同じ描画改善を適用。前版の191版スレ内文字サイズ上限50（初期値オン）も引き継ぐ。

MEGAバックアップを一時ファイル名でアップロードし、サイズ確認後に通常のバックアップ名へ変更します。失敗した部分ファイルが次回の最新バックアップ候補に残らないようにします。検証済みの新しいバックアップ保存後に旧ファイル整理が失敗した場合は、保存成功として扱って次回の自動バックアップで再試行します。

Shizukuのデータ移行設定からChMate標準バックアップの推奨文言を削除しました。実MEGAアカウントでの転送確認は未実施です。

- 242版のレスメニューに「このスレで非表示」を追加しました。
- 選択したレスだけをスレ内で非表示にします。191／226版にも同じ操作を追加しました。

- スレ非表示と未読順を修正しオルグ検索を改善 [skip ci]

- ツールバーと画面描画の負荷を軽減

### 修正・改善
- Android板などサーバー名を持たない板で、長押し・ヘッダーの「このスレを非表示」が表示されない問題を修正しました。
- ChMateの板IDを使い、非表示と再表示が対象一覧に反映されるようにしました。
- 191／226／242の閲覧履歴で標準の時間見出しを保持し、期間未設定時は全期間を表示します。
- 更新履歴でv付き・日付なしの開発版見出しを読み取れるようにしました。
- 設定ファイルをAndroidの保存先へ直接保存できるようにし、アプリ共有時のファイル名と読み取りを改善しました。
- バックアップ画面を選択中のテーマに合わせました。
- 242の画面遷移を軽くする設定を追加しました（初期オン）。
- 191／226／242で非表示操作と一覧への反映を確認しました。実投稿と長時間通信は未確認です。

- 未読タブなどへ戻る際に、各タブで最後に選んだ並び順を復元します。
- したらば等の画面が広告領域と誤判定されて黒・白になる問題を修正します。
- 設定とローカルバックアップの画面表示を改善します。
- オルグの過去ログ検索を追加します。
- 191／226／242版に対応します。

191の検索文字列長押しで生じる上部の空欄と選択中のジェスチャー誤認を修正。242ではHOME・板・スレ・レス検索の再描画をまとめて入力負荷を軽減し、古い検索結果による入力文字の巻き戻りを防止。

242でレス末尾のURLのsが欠落する問題を修正。画面切替アニメーション省略は初期値とプリセットでオンにし、検索中のアニメーションを維持。プリセット適用時の設定差分表示と初期化を修正。

- 爆サイのスレ本文タイムアウト設定を反映

- 爆サイのタイムアウト応答を返す余裕を追加

- 爆サイの次ページのURLを認識し、スクロール時に30件以降も取得する。
- 取得済み本文ページの一時保存と取得状況の通知、バックグラウンド継続を追加する。
- 226/242版のスレ内本文・ヘッダーの文字サイズ上限を50にする設定を追加する。初期値はオン。

### 修正
- 爆サイのスレ一覧を設定件数までページ順に取得し、30件で止まる問題を修正。
- 検索更新時にHOMEが一瞬表示される経路を修正。
- 242版のスレ順の両方向でキーワード順を利用可能に。
- HOMEの非表示判定、Cookie取得の待機、一覧の不要な通知とアニメーションを見直し、クラッシュとANRの経路に対処。
- 191／226／242版に対応。

### 修正・改善
- HOME・スレ・検索の画面切替アニメーションを191／226／242で省略できるようにしました。初期オンで、設定から標準の遷移に戻せます。
- 242の「このスレを非表示」が元メニューのアイコンに依存して表示されない場合を修正しました。
- 3版でパッチ適用とDEX上の設定接続を確認しました。実機での体感確認は未実施です。

- afi.clickのVIP専用メニューとVIP・5ch・PINK複合メニューを取り込み、案内リンクと重複を除外。カテゴリを保持。
- 242版で未読スレを更新した際にキーワード順が★順に変わる経路を修正。並び順ごとにキーワードを保持し、設定変更も反映。
- 191／226／242版へのパッチ適用を確認。


### 追加機能

たぬき（nohara）と雑談たぬきを板一覧に追加しました。subject.txt／DATの取得と、テキストでの新規スレ作成・返信に対応します。投稿成功時はChMate標準の完了応答を返します。\n\n実サイトへの投稿を含むE2E確認は未実施です。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.18 (2026-12-26)

### 修正

191に加え226・242も、検索欄の文字選択時に画面全体を下へずらす処理を無効化し、標準の選択操作を利用する。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.17 (2026-12-26)

### 修正

191の検索文字列長押しで生じる上部の空欄と選択中のジェスチャー誤認を修正。242ではHOME・板・スレ・レス検索の再描画をまとめて入力負荷を軽減し、古い検索結果による入力文字の巻き戻りを防止。

242でレス末尾のURLのsが欠落する問題を修正。画面切替アニメーション省略は初期値とプリセットでオンにし、検索中のアニメーションを維持。プリセット適用時の設定差分表示と初期化を修正。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.16 (2026-12-24)

### 修正

### 修正・改善
- HOME・スレ・検索の画面切替アニメーションを191／226／242で省略できるようにしました。初期オンで、設定から標準の遷移に戻せます。
- 242の「このスレを非表示」が元メニューのアイコンに依存して表示されない場合を修正しました。
- 3版でパッチ適用とDEX上の設定接続を確認しました。実機での体感確認は未実施です。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.15 (2026-12-24)

### 修正

### 修正・改善
- Android板などサーバー名を持たない板で、長押し・ヘッダーの「このスレを非表示」が表示されない問題を修正しました。
- ChMateの板IDを使い、非表示と再表示が対象一覧に反映されるようにしました。
- 191／226／242の閲覧履歴で標準の時間見出しを保持し、期間未設定時は全期間を表示します。
- 更新履歴でv付き・日付なしの開発版見出しを読み取れるようにしました。
- 設定ファイルをAndroidの保存先へ直接保存できるようにし、アプリ共有時のファイル名と読み取りを改善しました。
- バックアップ画面を選択中のテーマに合わせました。
- 242の画面遷移を軽くする設定を追加しました（初期オン）。
- 191／226／242で非表示操作と一覧への反映を確認しました。実投稿と長時間通信は未確認です。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.14

### 修正・改善
- 191を基準に191／226／242の機能と設定を再確認し、242で不足していた処理を修正しました。
- スレ非表示を長押し・ヘッダーから操作する経路と、書き込み履歴を含む一覧への反映を修正しました。
- 赤IDの自動NGで、レスが消える代わりに「あぼーん [NGID]」と表示されるようにしました。
- 下部フィルターの背景を黒またはテーマ色に設定できるようにし、透明設定との重なりを整理しました。
- 242の自動リロードを191／226の取得間隔に合わせ、191／226でも最小間隔の設定が標準タイマーに反映されるようにしました。
- HOMEのタブ再選択時に並び順が変わる経路、スレ内検索と表示設定の版差を修正しました。
- 191／226の画像回転・下部操作・投稿時の端末情報警告と、短いスレの上詰め設定を調整しました。
- エッヂの取得済み過去ログ検索を226／242にも接続しました。
- 爆サイのスレ取得タイムアウトの設定経路を再確認しました。

191／226／242の設定画面と主要操作を確認しました。旧機種での描画速度、長時間通信、実投稿は未確認です。

# Haiagaru v1.85.0-dev.13

### 追加・修正
- オルグのスレタイ検索と記者ID検索を個別にオン・オフできるようにしました。
- 記者ID検索は日本時間のスレ立て日を指定できます。初期7日間、最大90日間です。
- 10ページごとに検索を停止し、必要に応じて続きを手動で検索できます。
- スレ非表示とHOMEの並び順記憶を個別に切り替えられるようにしました。
- 設定画面のパッチ版名を今回のビルド版に更新しました。
- 191／226／242版に対応します。

# Haiagaru v1.85.0-dev.12

### 修正・改善
- スレの長押しに「このスレを非表示」を表示し、対象一覧を選べるように修正しました。
- 未読タブを再タップした際に並び順が変わる問題を修正しました。
- オルグのスレタイ検索に公式の過去ログ検索を利用し、記者ID検索は取得済みの索引を再利用します。
- 191／226／242版に対応します。

書き込み履歴の非表示の実動作は引き続き確認が必要です。

# Haiagaru v1.85.0-dev.11 (2026-12-23)

### 修正

- 242版のレスメニューに「このスレで非表示」を追加しました。
- 選択したレスだけをスレ内で非表示にします。191／226版にも同じ操作を追加しました。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.10 (2026-12-23)

### 修正

- 未読タブなどへ戻る際に、各タブで最後に選んだ並び順を復元します。
- したらば等の画面が広告領域と誤判定されて黒・白になる問題を修正します。
- 設定とローカルバックアップの画面表示を改善します。
- オルグの過去ログ検索を追加します。
- 191／226／242版に対応します。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.9 (2026-12-23)

### 修正

- afi.clickのVIP専用メニューとVIP・5ch・PINK複合メニューを取り込み、案内リンクと重複を除外。カテゴリを保持。
- 242版で未読スレを更新した際にキーワード順が★順に変わる経路を修正。並び順ごとにキーワードを保持し、設定変更も反映。
- 191／226／242版へのパッチ適用を確認。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.8 (2026-12-23)

### 修正

### 修正
- 爆サイのスレ一覧を設定件数までページ順に取得し、30件で止まる問題を修正。
- 検索更新時にHOMEが一瞬表示される経路を修正。
- 242版のスレ順の両方向でキーワード順を利用可能に。
- HOMEの非表示判定、Cookie取得の待機、一覧の不要な通知とアニメーションを見直し、クラッシュとANRの経路に対処。
- 191／226／242版に対応。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.7 (2026-12-22)

### 修正

- HOMEの標準スレ一覧で不要な区分の再構築を省き、ラベルの処理を軽量化。
- 広告の非表示確認はビューの状態が変わったときに実行し、重複する処理を抑制。
- HOMEの検索欄の探索と取得を軽量化。
- ツールバーのアイコンと登録板のラベル取得を高速化。
- スレ表示中の画面全体の再走査と通常の日本語に対する絵文字処理を削減。
- 191／226／242版に同じ描画改善を適用。前版の191版スレ内文字サイズ上限50（初期値オン）も引き継ぐ。

- ツールバーと画面描画の負荷を軽減

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.6 (2026-12-22)

### 修正

- 191版にもスレ内文字サイズ上限50を追加

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.5 (2026-12-22)

### 修正

- 爆サイの次ページのURLを認識し、スクロール時に30件以降も取得する。
- 取得済み本文ページの一時保存と取得状況の通知、バックグラウンド継続を追加する。
- 226/242版のスレ内本文・ヘッダーの文字サイズ上限を50にする設定を追加する。初期値はオン。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.4 (2026-12-22)

### 修正

- 爆サイのタイムアウト応答を返す余裕を追加

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.3 (2026-12-22)

### 修正

- 爆サイのスレ本文タイムアウト設定を反映

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.2 (2026-12-21)

### 修正

MEGAバックアップを一時ファイル名でアップロードし、サイズ確認後に通常のバックアップ名へ変更します。失敗した部分ファイルが次回の最新バックアップ候補に残らないようにします。検証済みの新しいバックアップ保存後に旧ファイル整理が失敗した場合は、保存成功として扱って次回の自動バックアップで再試行します。

Shizukuのデータ移行設定からChMate標準バックアップの推奨文言を削除しました。実MEGAアカウントでの転送確認は未実施です。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.85.0-dev.1 (2026-12-21)

### 追加機能

たぬき（nohara）と雑談たぬきを板一覧に追加しました。subject.txt／DATの取得と、テキストでの新規スレ作成・返信に対応します。投稿成功時はChMate標準の完了応答を返します。\n\n実サイトへの投稿を含むE2E確認は未実施です。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.84.0 (2026-12-21)

### 追加機能

MEGA同期とSiki同期に自動処理のWi-Fi限定設定を追加しました。設定はサービスごとに独立し、初期状態はOFFです。

### 同期設定
- MEGAの自動同期・自動バックアップは、Wi-Fi接続時だけ実行する設定を追加しました。Wi-Fiがない場合は接続まで待ちます。
- Sikiの起動時・定期同期にもWi-Fi限定設定を追加しました。起動時にWi-Fiがない場合は後で再試行し、定期同期もWi-Fi接続まで保留します。
- Wi-Fi限定を有効にしていても、Sikiの「今すぐ同期」、MEGAの「今すぐ同期」、手動バックアップ・復元はモバイル回線で実行できます。

### 起動・復帰とANRの改善
- SikiのJobServiceで、設定・ログイン状態の確認と同期処理をバックグラウンドへ移し、onStartJob／onStopJobの応答を短くしました。下スワイプ更新後に記録されたジョブ応答ANRへの対策です。
- ChMateの履歴・スレ一覧に対するDAT落ち判定をバックグラウンドで行い、URL解決と判定結果をキャッシュします。履歴更新時の重複したアダプター通知も抑えます。
- MEGAの起動時処理を初回描画後に行い、Siki同期と自動バックアップの確認をバックグラウンドで順番に処理します。
- 実機の合成データによる12,000行履歴の確認では、メインスレッド上のネイティブURL解決が0件となり、投影処理は約140〜310msでした。

### ビルド
- Android向けMPPの`:patches:buildAndroid`が成功しました。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.83.0 (2026-12-21)

### 追加機能・改善

- SikiとChMateのMEGA双方向同期を改善しました。閲覧履歴、書き込み履歴、お気に入り、既読位置、レス総数などの同期項目を選択できます。
- Sikiの書き込み済みスレ、レス総数、履歴、既読位置をChMateのHOMEへ反映します。スマホの書き込み履歴がSikiの標準書き込み一覧に反映されることも、実際のMEGA同期で確認しました。
- 同期中にAndroidの通知を表示します。
- 同じジェスチャー方向列を複数の機能に登録でき、短い操作の優先機能を設定できます。候補を残すまでの長押し時間は初期値1秒、0.1〜10秒の範囲で設定できます。入力方向の表示開始位置も変更できます。
- 爆サイの読み込み設定の説明を改善し、待機時間をカウントダウン表示します。本文のタイムアウトは初期値120秒、1〜600秒の範囲で設定できます。

### 修正

- 爆サイの一覧取得間隔の設定がオフの場合、一覧の間隔待ちが発生する問題を修正しました。設定と取得間隔の動作を実機で確認しました。
- 従来の同期から移行した直後でも、取得済みの統合データとの差分からスマホ側の閲覧履歴を共有できるようにしました。初回同期時のスマホ由来履歴の記録と、過去の送信履歴の復元も改善しました。
- 同期処理の一部失敗を区別し、設定画面の表示と長押し操作で発生するクラッシュを修正しました。
- 226版の除外リスト設定で発生するゼロ除算、Web Cookie初期化失敗時のクラッシュ、GIFキャッシュの競合を修正し、ANRの診断ログを改善しました。
- 新しいクラッシュ報告のスプレッドシートでは、行の高さを1行分に揃えるようにしました。([#124](https://github.com/areteruhiro/Haiagaru-Morphe/issues/124))

## Siki PC版との同期

PC側の同期ツールも正式版1.4.0を公開しています。

- [Siki・ChMate同期のリポジトリ・導入手順](https://github.com/areteruhiro/siki-haiagaru-sync)
- [Siki・ChMate同期 1.4.0のダウンロード](https://github.com/areteruhiro/siki-haiagaru-sync/releases/tag/v1.4.0)

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazonギフトカード](https://www.amazon.co.jp/gp/product/B004N3APGO) 送付先（areteruhiro@gmail.com）
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.82.0 (2026-12-20)

### 追加機能

- PCから受信・スマホから送信・全体のスレ／板一覧、検索と並べ替えを追加
- 既存の統合同期ファイル削除、MEGAログイン、今すぐ同期、定期・起動時同期、前回結果の確認を追加
- 同期元は別ファイルに記録し、旧版の統合データを引き継ぎます
- 設定変更の * を現在選択中のプリセットの値から判定
- 242の超長押し文字選択にAndroid 17向けの代替経路を追加
- 投稿成功後に同じスレの更新が重複してキャンセルされた際の通知を抑制

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.81.1 (2026-12-20)

### 修正

- ChMate 0.8.10.242 devのChMate UIで、設定をオン／オフして変更マークが切り替わっても、項目を元の位置に表示します。
- MEGA自動同期の実行判定とメディアキャッシュ整理の開始判定を、アプリの画面描画後に行います。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.81.0 (2026-12-20)

### 追加機能

- 設定時間以内に指を離すとジェスチャーを実行します。初期値の3秒を超えて指を離すと、候補を5秒間表示し、タップした機能を実行します。長押し時間は1〜30秒で設定できます。
- 入力方向を何方向目から表示するかを、1〜9方向の範囲で設定できます。
- 同じ方向列を複数の機能に追加し、候補にある「短い操作の優先機能」から、その方向列の短い操作で実行する機能を選べます。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.80.0 (2026-12-20)

前回の公式版 v1.79.1 からの変更です。

## ジェスチャー

- 入力方向の表示と候補表示を別々にオン／オフできるようにしました。どちらも初期オフで、以前の一括設定は両方に引き継ぎます。
- 候補は機能名と必要な方向を角丸の枠内に並べて表示します。候補を出し始める方向数は1〜9から選べ、初期値は2です。
- 指を上へ動かして候補を選べます。指を離した後も5秒間候補を表示し、標準機能とHaiagaruで追加した機能を実行できます。
- 追加したジェスチャーを削除する方法を設定画面に記載しました。「/」区切りの一覧から削除対象をタップします。

## まちBBS

- レス見出しのメール欄に表示されるIDを長押しして、Kyodemoの必死チェッカー、同じ板全体のID検索、取得済みスレ内の検索、コピーを選べるようにしました。検索対象はIPホストではなくメール欄の公開IDです。
- IDの長押し範囲を広げ、省略表示でIDが隠れる場合も長押し用の表示を補います。

## 設定画面

- 設定検索で折りたたみ内や深い階層の項目も探せるようにしました。検索結果から設定画面を開き、該当項目まで移動して強調します。
- 設定名と説明文は検索対象に保ち、カテゴリ概要由来の誤ヒットを抑えました。複数語で検索した場合は、入力した語をすべて含む項目を表示します。
- 自動リロードを独立した設定カテゴリに整理しました。191／226では利用できない設定があるように見える案内をカテゴリ概要から除いています。
- ChMate 242の「端末情報以外にも何か書いてください」という投稿前の案内を隠す設定を追加しました。初期オンで、最低限構成と広告削除構成にも含めました。オンでも空本文など他の入力チェックは残ります。
- 「連投防止で投稿が中止されたときにダイアログを表示」のオン／オフを設定できます。オフにしても連投防止による投稿中止は行います。

## Morphe互換性

- Morphe Patcher 2.9.0、関連ライブラリ2.4.1、Gradleプラグイン2.3.1に対応しました。
- ChMate 0.8.10.191／226／242 devへパッチを適用し、各版のAPKを生成できることを確認しました。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.80.0-dev.3 (2026-12-20)

### 修正

- ジェスチャー候補を選択または枠外タップまで保持

- ジェスチャー候補を離した後に保持し標準割り当ても表示

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.80.0-dev.2 (2026-12-20)

### 修正

- 「ジェスチャーの入力方向を表示」と「ジェスチャーの候補を表示」を個別に切り替えられます。新規設定の初期値は両方オフで、従来の一括設定は両方に引き継ぎます。
- 候補の枠を角丸にし、指を離した後も同じ画面に表示し続けます。候補をタップしたときに元の画面のフォーカスを失わないようにしました。
- まちBBSのメール欄IDを長押しできる範囲を広げました。メール欄が省略される表示では長押しできるメールIDを補います。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.80.0-dev.1 (2026-12-20)

### 追加機能

- 「ジェスチャーの入力と候補を表示」は初期オフ。候補を横一列の枠で表示し、機能名と方向列を上下に配置します。候補が約0.35秒以上表示された後は、指を離してからも最大4秒間タップで選べます。
- 「ジェスチャー候補を表示する方向数（1〜9）」の初期値は2方向です。
- まちBBSではメール欄長押しから公開IDを検索できます。Kyodemo上の同じレスの公開IDと一致した場合は板内検索を開き、取得済みの同じスレも検索できます。
- 「連投防止で投稿が中止されたときにダイアログを表示」は初期オン。オフにすると通知を表示せず、投稿のキャンセルは維持します。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.79.1 (2026-12-20)

### 修正

- X投稿カードは公式oEmbedを優先し、取得できなければ従来のSyndication APIへ切り替えます。

- 取得に失敗した場合は読み込み中の表示を終了し、タップで再試行できます。画像とGIFは従来のメディア取得経路を使います。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.79.0 (2026-12-20)

### 修正

- 広告削除プリセットと変更表示を修正


### 追加機能

### 追加機能

- ChMate標準のジェスチャー設定で複数の操作を追加・削除できるようにしました。追加機能は初期オフ、おすすめプリセットではオンです。
- 設定検索と変更マークを改善し、191／226の標準設定でも変更状態と数値編集を表示します。

### 修正・改善

- 広告削除プリセットの保存と変更表示を修正しました。
- エッヂ過去ログのビューア選択と認証、設定画面の操作を改善しました。
- 全板検索から開いたスレでのHOME再描画と重複更新を抑え、242のレスメニューのクラッシュを修正しました。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.78.1-dev.1 (2026-12-19)

### 修正

- 広告削除プリセットと変更表示を修正

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.78.0 (2026-12-18)

### 修正

おすすめ・広告削除プリセットの別保存先も説明どおりに切り替え、画像取得と動画サムネイルの注意点を明記。

設定変更の * 表示を両UIの通信量・一覧画像・関連スレ・レスメニュー・ﾜｯﾁｮｲ長押し項目に対応させ、各項目の実際の初期値に合わせる。

GitHubのRelease名と更新履歴の見出しを「v1.x.x」形式にしました。Morpheの自動更新が参照するタグと配布JSONのバージョン表記は従来形式を維持し、既存の更新検出との互換性を保ちます。

謝辞一覧はREADMEに集約し、リリースノートの共通欄は寄付案内だけにしました。


### 追加機能

標準ChMate設定の変更マークを191/226で修正し、ビューア選択後は現在のエッヂ過去ログ画面にも反映します。

全板検索からスレを開いている間のHOME再描画を抑え、タブレットのスレ切替時に重複する再読み込みを防ぎます。242レスメニューの空タイトル項目を除外します。

設定画面のカテゴリ・数値設定・検索、エッヂ認証、サポート案内を改善し、作業監査と回帰確認資料を追加します。

191／226の標準設定画面に、標準値から変更された設定を示す「*」表示を追加しました。Haiagaru UIとChMate UIの両方で、初期値・おすすめプリセット・広告削除プリセットの基準を分けて個別設定を判定します。数値設定は項目行から値を編集できるダイアログを開きます。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.78.0-dev.3 (2026-12-18)

### 追加機能

標準ChMate設定の変更マークを191/226で修正し、ビューア選択後は現在のエッヂ過去ログ画面にも反映します。

全板検索からスレを開いている間のHOME再描画を抑え、タブレットのスレ切替時に重複する再読み込みを防ぎます。242レスメニューの空タイトル項目を除外します。

設定画面のカテゴリ・数値設定・検索、エッヂ認証、サポート案内を改善し、作業監査と回帰確認資料を追加します。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru v1.78.0-dev.2 (2026-12-18)

### 修正

GitHubのRelease名と更新履歴の見出しを「v1.x.x」形式にしました。Morpheの自動更新が参照するタグと配布JSONのバージョン表記は従来形式を維持し、既存の更新検出との互換性を保ちます。

謝辞一覧はREADMEに集約し、リリースノートの共通欄は寄付案内だけにしました。

## 寄付による開発支援

開発の継続を支援していただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

# Haiagaru 1.78.0-dev.1 (2026-12-18)

### 追加機能

191／226の標準設定画面に、標準値から変更された設定を示す「*」表示を追加しました。Haiagaru UIとChMate UIの両方で、初期値・おすすめプリセット・広告削除プリセットの基準を分けて個別設定を判定します。数値設定は項目行から値を編集できるダイアログを開きます。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

皆様からのご報告・検証・ご支援が開発の励みになっています。

[Siki PC版との同期プラグイン](https://github.com/areteruhiro/siki-haiagaru-sync)

## 更新内容

# Haiagaru 1.77.2 (2026-12-17)

### 修正

- 226／242で並べ替えたスレの★変更をカテゴリに反映する

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

皆様からのご報告・検証・ご支援が開発の励みになっています。

[Siki PC版との同期プラグイン](https://github.com/areteruhiro/siki-haiagaru-sync)

## 更新内容

# Haiagaru 1.77.1 (2026-12-17)

### 修正

### 前回の公式リリース 1.76.4 からの主な変更

- 書き込み履歴の件数制限は191／226／242で送信済みだけに適用します。0件でも未送信の下書きを保持します。
- Sync2chで同期する板を設定できるようにしました。設定すると選んだ板だけがお気に入りと★0履歴の送受信対象になります。「Sync2chで★0の閲覧履歴と既読位置も同期する」は初期オフです。
- MEGA復元では履歴・お気に入りのスレに必要な板、お気に入り板、登録済みの外部板を引き継ぎます。
- Haiagaru UIのカテゴリを整理し、設定検索の結果から対象行へ直接移動できるようにしました。選択式の設定に現在値を表示します。両UIで基準値と異なる項目に「個別設定」と表示します。
- エッヂ過去ログのビューア2の「調整」から専用ビューア1／2を選べます。Siki同期に前回の同期日時と同期元を表示します。
- 191の巡回中に画面を離れる際のANRを修正しました。ANRログのメインスレッド情報の補助記録も改善しました。
- 全板スレ検索、履歴・未読一覧、投稿者強調、連鎖NG、外部板とBBSMENUの解析を見直しました。Wi-Fiとモバイル通信の切り替え時のメディア自動取得判定を改善しました。
- たぬき板のメニュー表記から「試験中」を外しました。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_G2Yxqr33oRElpZsD)

皆様からのご報告・検証・ご支援が開発の励みになっています。

[Siki PC版との同期プラグイン](https://github.com/areteruhiro/siki-haiagaru-sync)

## 更新内容

# Haiagaru 1.77.0-dev.2 (2026-12-17)

### 追加機能

Siki PC版とのMEGA同期に、このスマホでの前回同期日時と共有データの同期元（PC／スマホ）を表示。

両方の設定UIで「個別設定」の対象を拡大し、印を外して文字で表示。エッヂ過去ログのビューア2では「調整」からビューア1／2を選択。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.77.0-dev.1 (2026-12-17)

### 追加機能

設定トップを用途別に整理し、検索結果から対象設定へ直接移動できる操作を追加。選択式の行に現在値を表示し、ビューア2の「表示」から専用ビューア1／2を切り替えられるようにする。

191の巡回中に画面を離れる際のANR修正と、1.76.4以降の設定検索・外部板・履歴・メディア・NG判定・ANRログの改善を含む検証版。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.76.4 (2026-12-15)

### 改善

設定画面の初回構成で不要な再描画を省き、設定を変更していない場合はHOMEとスレ・板一覧の終了更新を実行しない。設定変更時の更新は維持する。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.76.3 (2026-12-15)

### 改善

- ChMate UIとHaiagaru UIの全体検索で、カテゴリを順次読み込み、見つかった設定から表示します。ChMate UIでは読み込み中に同じカテゴリの設定行を繰り返し組み立てる処理を省きます。
- Haiagaru UIでは設定トップを開くときの個別設定の照合を省き、カテゴリへ移動したときは画面を描画してから設定項目を生成します。
- Haiagaru UIを閉じる際のスレ・板一覧の再描画を画面遷移の後にまとめ、戻る操作の処理から分離します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.76.2 (2026-12-15)

### 修正

検索語の処理と各項目の検索用テキストを再利用し、設定行の変更箇所だけを更新します。ボタンとトグルの処理から一覧更新を分け、重複する更新要求をまとめます。191の履歴復帰、設定検索の部分一致、スレ非表示メニューの統合、Haiagaru UIの初期設定も同梱します。

カテゴリの設定項目は遷移先の描画開始後に生成します。242ではレイアウトごとの設定行の走査を省き、値が変わった場合のみチェック状態を更新します。設定変更に伴うHOMEの更新を閉じる処理から分離します。

191の閲覧履歴を開き直したときにスレ順と経過時間を更新します。設定検索で入力した単語の一部一致も表示します。スレの非表示メニューを統合し、変更をHOME一覧へ反映します。ChMate UIでは設定項目の生成を遅らせ、変更がない場合は戻る際の再描画を省きます。設定画面の初期値をHaiagaru UIにします。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.76.2-dev.2 (2026-12-15)

### 修正

カテゴリの設定項目は遷移先の描画開始後に生成します。242ではレイアウトごとの設定行の走査を省き、値が変わった場合のみチェック状態を更新します。設定変更に伴うHOMEの更新を閉じる処理から分離します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.76.2-dev.1 (2026-12-15)

### 修正

191の閲覧履歴を開き直したときにスレ順と経過時間を更新します。設定検索で入力した単語の一部一致も表示します。スレの非表示メニューを統合し、変更をHOME一覧へ反映します。ChMate UIでは設定項目の生成を遅らせ、変更がない場合は戻る際の再描画を省きます。設定画面の初期値をHaiagaru UIにします。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.76.1 (2026-12-15)

### 修正

ChMate UIの設定トップで全カテゴリの設定欄を一括生成する処理を省き、カテゴリを開くか検索するときに読み込みます。Android 8.1以下では従来の一覧方式を維持します。手動で並べ替えたスレの★評価が変わったときは古いカテゴリ指定を削除し、標準の★分類に戻します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.76.0 (2026-12-15)

### 追加機能

ChMate UIの設定をHaiagaru UIと同じカテゴリに整理しました。Android 8.1以下は従来の一覧を使用します。設定画面の表示と個別設定の差分表示を修正しました。板検索結果に掲示板名と階層を表示し、スレの非表示を未読・閲覧履歴・スレ一覧・書き込み履歴ごとに指定できます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.75.2 (2026-12-14)

### 修正

HOMEの★・ラベル・板名見出しの開閉で、現在表示中の一覧を更新します。板名の取得時にスレページを識別し、空白やHTML表記が異なるスレ名も板名候補から除外します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.75.1 (2026-12-14)

### 修正

2,000件超のスレに付く日時なしの終了通知を取り込み、最終レスまで表示します。外部板のスレ長押しメニューにDAT落ち扱いの指定と解除を追加しました。たぬき板の l7i などのURLをレス範囲付きで開き、Androidのリンク起動先にたぬき板とオルグ板を追加しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.75.0 (2026-12-14)

### 追加機能

外部板のスレ長押しメニューにDAT落ち扱いの指定と解除を追加しました。既存のDAT落ちスレ非表示設定に反映し、保存ログを保持します。たぬき板の新しいレスHTMLを読み取れるようにし、末尾に l7i などが付くURLもレス範囲を保持して開きます。Androidのリンク起動対象にたぬき板とオルグ板を追加しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.74.1 (2026-12-14)

### 修正

あにまん・爆サイ・ふたばの公式投稿フォームと、あにまんのHTTP 200投稿結果確認を同梱します。エッヂの閲覧認証、たぬき板の一覧・投稿、設定検索も改善しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.74.0 (2026-12-14)

### 追加機能

エッヂの板メニューからアプリ内の閲覧認証を開き、「認証を反映して戻る」を押すと、認証時のCookieとUser-Agentを板一覧・スレ本文の取得で再利用します。

たぬき板のスレ一覧に作成日時を反映し、総レス数と経過時間から勢い順を計算します。作成日時を得るためのスレごとの通信は発生しません。

たぬき板の追加レスで、元サイトの文字コード宣言と実データが異なる場合の文字化けを修正しました。再起動時に登録済みのたぬき板が板一覧から消える問題も修正しました。

ChMate 191／226／242の実機検証版で、板の復元、作成日時・勢い順、文字コード、認証画面と認証情報の再利用範囲を確認しました。閲覧認証の再利用はテスト用Cookieでの確認です。

あにまん・爆サイ・ふたばの返信画面から公式投稿フォームを開き、投稿先を確認して下書きを引き継ぎます。あにまんのHTTP 200で結果が不明な場合はスレを再取得して自分の投稿と照合します。たぬき板の投稿エラーとエッヂの閲覧認証を改善し、設定検索に過去ログの操作ボタンを追加しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.74.0-dev.1 (2026-12-14)

### 追加機能

エッヂの板メニューからアプリ内の閲覧認証を開き、「認証を反映して戻る」を押すと、認証時のCookieとUser-Agentを板一覧・スレ本文の取得で再利用します。

たぬき板のスレ一覧に作成日時を反映し、総レス数と経過時間から勢い順を計算します。作成日時を得るためのスレごとの通信は発生しません。

たぬき板の追加レスで、元サイトの文字コード宣言と実データが異なる場合の文字化けを修正しました。再起動時に登録済みのたぬき板が板一覧から消える問題も修正しました。

ChMate 191／226／242の実機検証版で、板の復元、作成日時・勢い順、文字コード、認証画面と認証情報の再利用範囲を確認しました。閲覧認証の再利用はテスト用Cookieでの確認です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.73.0 (2026-12-14)

### 追加機能

設定の説明文も検索し、項目名・別名への一致を先に表示します。ChMate UIでは各カテゴリの末尾から標準の詳細設定画面を開けるようにしました。

スレタイトル長押しから未読一覧だけに対する非表示・再表示を追加します。スレ保存データやお気に入り、履歴は変更しません。191／226／242の隔離実機でFrida確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.72.0 (2026-12-14)

### 修正

- 226の実際の板アクション生成関数に接続 [skip ci]

- 226の板メニューを一覧生成位置に接続 [skip ci]


### 追加機能

- 「外部板」に、雑談たぬきとのはらのスレ一覧・本文をChMate形式で開く試験機能を追加しました。「使用する」は初期オフです。全板検索は外部板検索と対象板の両方が有効なときに検索します。

- たぬき板の既存スレへのテキスト返信は試験対応です。サイトが送信成功を返した場合にのみ送信済みとし、結果不明時の自動再送を行いません。

- エッヂの板メニューに「エッヂの閲覧認証」を追加しました。VPN接続中などにサイトの確認を求められたら、正規の確認ページをブラウザで開けます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.71.0 (2026-12-14)

### 修正

- ChMate標準UIでは、設定検索に各オプションを直接表示し、検索結果のトグルから切り替えられます。長押しすると元の項目が青く点滅します。

- Haiagaru UIを選択している場合は直接開き、戻る操作でChMate標準UIのHaiagaru設定が重なって表示される問題を修正しました。タブレットと通知の項目も両UIで整理しました。

- 242の「自動リロードの新着時にスクロールしない」は、新着の結果通知より先に一覧が描画される場合も表示位置を保持します。設定の初期値はオフです。

- Cloudflareの403エラー画面では、応答のHTMLの代わりに拒否やブラウザでの確認が必要なことを表示します。


### 追加機能

Haiagaru設定の「バックアップ・機種変更」に「Siki PC版とのMEGA同期（試験中）」を追加しました。定期同期は初期オフで、15〜1440分の間隔を選べます。「今すぐ同期」と手動の閲覧履歴ファイル交換にも対応します。

したらばの閲覧履歴も同期できます。同時に作成された同期ファイルは統合します。既読レス数の減少やお気に入りの削除は他端末へ反映しません。

PC側は https://github.com/areteruhiro/siki-haiagaru-sync のSikiプラグインを使い、ChMateと同じMEGAアカウントを設定してください。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.71.0-dev.1 (2026-12-13)

### 追加機能

Haiagaru設定の「バックアップ・機種変更」に「Siki PC版とのMEGA同期（試験中）」を追加しました。定期同期は初期オフで、15〜1440分の間隔を選べます。「今すぐ同期」と手動の閲覧履歴ファイル交換にも対応します。

したらばの閲覧履歴も同期できます。同時に作成された同期ファイルは統合します。既読レス数の減少やお気に入りの削除は他端末へ反映しません。

PC側は https://github.com/areteruhiro/siki-haiagaru-sync のSikiプラグインを使い、ChMateと同じMEGAアカウントを設定してください。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.70.1 (2026-12-13)

### 修正

- 超長押しで標準の文字選択が始まらない場合、押した位置から本文を選択できるようにしました。ドラッグで範囲を変更でき、コピーと全選択を使えます。
- 191でChMate設定からHaiagaru UIを選ぶと設定画面が閉じる問題を修正しました。Haiagaru UIの設定検索に「設定画面の表示方式」を追加し、トグル変更直後の状態と「個別設定」の表示をそろえました。
- 242の閲覧履歴でChMateが表示差分を計算している間に一覧が書き換わる問題を修正しました。削除後に空になった時刻見出しを取り除き、複数選択中に時刻見出しをタップして範囲選択できるようにしました。
- 242の自動リロードで「新着時にスクロールしない」を有効にしているときは、新着レスを描画する前に更新前の表示位置を復元します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.70.0 (2026-12-12)

### 修正

- HOME検索で使用しない外部板と重複する板を除外

- 爆サイの取得タイムアウト設定を元サイトとの通信にも反映

- 設定の戻るジェスチャーがChMate側でも発火する問題を修正


### 追加機能

- 初めてHaiagaru設定を開くと、ChMate標準UIとHaiagaru UIから選べます。「設定画面の表示方式」から後で変更できます。
- ChMate標準UIの「設定の詳細表示」を標準設定の行に統一しました。現行の13カテゴリに沿って表示し、設定検索と階層コピーを利用できます。
- おすすめプリセット・広告削除だけのプリセット・初期値のいずれにも一致しない設定に、橙色の「個別設定」マークを付けます。
- 戻るジェスチャーが一つの操作で設定画面を複数閉じる経路を修正しました。
- 242の自動リロード通知音は、端末の通知音に加えて音声ファイルからも選べます。

- 設定検索の結果を長押しすると、カテゴリ内の対象項目へ移動して青く点滅します。スイッチは通常タップで切り替えられます。
- Haiagaruのバージョンと更新履歴を設定トップに表示し、その他の操作を最下部へ移しました。設定を閉じると検索欄も閉じます。
- 自動リロードで新着時にスクロールしない設定の位置保持を修正しました。新着通知音を端末の通知音から選べます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.70.0-dev.1 (2026-12-12)

### 修正

- 爆サイの取得タイムアウト設定を元サイトとの通信にも反映


### 追加機能

- 設定検索の結果を長押しすると、カテゴリ内の対象項目へ移動して青く点滅します。スイッチは通常タップで切り替えられます。
- Haiagaruのバージョンと更新履歴を設定トップに表示し、その他の操作を最下部へ移しました。設定を閉じると検索欄も閉じます。
- 自動リロードで新着時にスクロールしない設定の位置保持を修正しました。新着通知音を端末の通知音から選べます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.69.0 (2026-12-12)

### 追加機能

- 設定画面上部に検索欄を追加


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.69.0-dev.1 (2026-12-12)

### 追加機能

- 設定画面上部に検索欄を追加


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.68.0 (2026-12-12)

### 追加機能

Haiagaru設定の先頭に検索、プリセット、更新履歴、共有・読み込み、サポート板、FAQへのショートカットを追加しました。

昼夜テーマとAMOLEDブラックを独立したテーマカテゴリにまとめ、設定リンクとツールバーのカテゴリ一覧にも反映しました。設定検索・カテゴリ画面では戻る操作とジェスチャーを設定画面内の遷移に合わせ、トグルの現在状態を表示します。

AMOLEDブラック適用時も投稿画面と投稿ダイアログはChMate標準の背景色を保ちます。既存ユーザーの黒い投稿配色キャッシュも初回に再生成します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.67.1 (2026-12-11)

### 修正

Haiagaru設定の191／226でChMate標準のチェック項目を使うようにし、切替コントロールを統一しました。

長い項目名は複数行で全文表示します。242を含む3版で実機画面と切替動作を確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.67.0 (2026-12-11)

### 追加機能

設定リンク作成画面で、設定ごとに共有へ含めるかと適用するON／OFFを指定できるようにします。設定名の長押しで、指定した状態を含むHaiagaru設定文字列をコピーできます。コピーしても端末の設定は変わりません。

設定画面の小見出し配下を折りたたまず常時表示し、開閉操作なしで項目を確認できるようにします。191／226／242の実機検証記録と操作確認を追加します。 [skip ci]


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.66.0 (2026-12-11)

### 修正

閲覧履歴から最後のスレを削除した時、時間見出しの後にユーザーラベルがあると相対時間ラベルが残るケースを修正します。空の「N分前」見出しだけを削除し、ユーザーラベル配下のスレやスレが残る時間帯は維持します。

HOMEの★カテゴリで、手動並び替え後にスレの★評価を変更しても古いカテゴリに残る問題を修正します。


### 追加機能

Haiagaruのカテゴリ画面をChMate標準の設定行で表示し、カテゴリ内検索、設定リンクからの遷移、ジェスチャー操作を各版に合わせて接続します。226ではアクションバーと設定リストが重ならないようにします。

スレ長押しメニューに外部板名を追加し、登録済みの表示名を優先して表示します。名前を押すとコピーできます。191／226の旧メニューと226／242のネイティブメニューに対応します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.65.0 (2026-12-11)

### 修正

- 191と226の設定リンクを横画面でも開く

「サムネイル・画像」「スレの表示設定」「自動リロード」などで関連する設定を検索できます。項目名に一致する結果を優先し、複数の語句を組み合わせて絞り込めます。

- 242のHOMEでは、表示に必須の値が欠けたブックマーク行を読み飛ばします。既存のデータは削除しません。
- あにまんの保存済みスレ分類は、アプリ起動時の一括検査をやめ、あにまんを使う際に読み込みます。
- 画面を閉じるとき、下部フィルターとフローティングボタンの取り外しをViewの破棄処理が終わってから行います。

項目名と個別の別名を使って検索します。カテゴリ名や補足説明だけに含まれる語句で、無関係なスイッチが見つかる問題を修正しました。


### 追加機能

- 191／226では標準の設定サブページを使用し、242では標準の設定一覧と2ペイン表示に統合しました。
- 13カテゴリ、折りたためる小見出し、設定検索、既存の設定リンク、設定ファイルの読み込みを引き継ぎました。

- 設定トップを「閲覧・書き込み」「検索・管理」「アプリ・通信」に整理し、検索欄を先頭に配置しました。リンクカード、投稿ファイル、過去ログ、ID検索を独立したページで開けます。
- アプリの基本設定に保存容量・キャッシュ、通信量の記録、新着通知、板・スレへのショートカット、初期設定・表示の復旧の見出しを追加しました。
- 通信・外部板を外部板の認証、Cookie、接続方式、取得、診断に分け、エキスパート設定は表示・読書位置、スレ更新、処理の最適化に整理しました。

- 「Webリンクカードの表示領域を先に確保する」を追加しました。初期オフです。オンにすると本文の描画時にカードの高さを確保し、取得後は同じ場所に内容を表示します。

- 242の自動リロードは更新完了後のレス一覧から新着を判定します。通知音またはスクロールしない設定を使う場合は、長押しの自動リロードにその設定を反映します。

- 242のHOMEでは、★・ラベル・板名見出しの開閉をタップ直後に反映します。

- 板情報の取得でスレ本文のHTMLが返った場合に、そのスレ名を板名に使う経路を修正しました。

- 191のタブレット表示でグループ化している場合も、左端から左へ移動するジェスチャーを板側への標準処理に引き継ぎます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.64.0 (2026-12-10)

### 修正

- 226の全板検索を表示中は、更新ジェスチャーで同じ検索語を使い、その場で再検索します。
- 242の自動リロードでは、更新直前に「おわり」が見えていた位置を復元してからスクロールを再開します。
- タブレットモードをオフにしたとき、選択していたスレや板を通常表示で開き直します。
- タブレットモードでスレタブをグループ化している場合、「右のタブ」「左のタブ」は1.63.0と同じく、並び替え後の画面で隣に表示されるタブへ移動します。折りたたんだグループのスレは飛ばし、展開中はグループ内の表示順で移動します。表示順の端ではそのタブに留まります。
- グループ化を使っていない場合、左右タブ移動にはChMate標準の処理が使われます。


### 追加機能

- 242の自動リロードで、少数の新着が画面内に収まる場合も更新後にスクロール処理を再開します。

- 「自動リロードで新着があったら通知音を鳴らす」「自動リロードの新着時にスクロールしない」を追加しました。どちらも初期オフです。

- 226・242で閲覧履歴（☆）から★1〜5に変更したスレを、設定された★の分類に移動します。

- 242でスレ名が板名に保存される経路を修正しました。板のスレ一覧との照合で判別できた誤登録も板の更新時に修復します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.63.0 (2026-12-10)

### 修正

- タブを並べ替えた後も、「右のタブ」「左のタブ」で表示上の隣へ移動します。折りたたんだグループを飛ばし、展開中はグループ内の表示順を使います。


### 追加機能

- 「書込履歴からスレを削除しても閲覧履歴に残す」を追加しました。初期値はオフです。オンでは「書き込んだスレ」から削除しても、閲覧履歴と取得済み本文を保持します。

- 閲覧履歴で最後のスレを削除した時に、その「○分前」の見出しも消えるよう修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.62.0 (2026-12-09)

### 追加機能

「自動スクロールの長押しを191／226と同じ動作にする」を追加しました。初期値はオンです。オフにすると242標準の長押し動作に戻ります。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.61.1 (2026-12-09)

### 修正

- スレの削除直後に、HOMEの「書込履歴」内の「書き込んだスレ」から対象の行を除外します。対象スレの送信済み投稿と下書きは保持します。

- Android 11以降では、ANRログの先頭にメインスレッドのスタックを掲載します。AndroidからJavaスタックを取得できない場合、同じプロセスで停止中に採取した直近の記録を補足します。

- Shizukuデータ移行の接続時にアプリが落ちる問題を修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.61.0 (2026-12-09)

### 追加機能

- 記者IDのNG登録画面に「レス1の投稿者IDもNGにする」を追加しました。初期オフで、オンにすると同じ板のNGIDにも登録します。
- Haiagaru設定のスレ画面の表示設定に「テーマを端末のライト／ダーク設定と同期」を追加しました。初期オフで、昼用・夜用を標準テーマや取り込んだ自作テーマから選べます。
- 「ツールバーなどのUIをAMOLEDブラックにする」を追加しました。初期オフで、オンにするとツールバー・スレ本文・一覧・ダイアログなどの背景を黒に切り替えます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.60.5 (2026-12-09)

### 修正

- 191／226／242で、オルグ板のスレタイと本文に含まれるU+200Bや絵文字などを、投稿時にHTML数値文字参照へ変換します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.60.4 (2026-12-09)

### 修正

- 191と226でスレ削除直後にHOMEを更新

- リンクカードが後から伸びる際に「ここまで読んだ」を「おわり」より優先します。

- 絵文字の異体字セレクタ除去が有効なら標準の送信本文にも適用します。

- Talkの本文に含まれる改行をDAT変換で保持します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.60.3 (2026-12-08)

### 改善

- 191／226のHOMEでは、同じ行を受け取った際に並べ替え結果を再利用し、起動時の重複処理を削減しました。
- 191／226／242で外部板設定をまとめて読み込み、初回描画までに繰り返していた設定照会を削減しました。監視ジョブなどの起動作業も初回描画後に回します。
- エッヂで閲覧確認が必要な場合に備え、Haiagaru設定の「通信・詳しい設定」に「エッヂの閲覧確認をブラウザで開く」を追加しました。
- エッヂ過去ログ検索の「検索折/開」が配色設定を開く問題を修正し、配色を独立したボタンにしました。
- 191／226でスレを削除した直後に、そのスレへの書き込み履歴が一時的に非表示になる問題を修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.60.2 (2026-12-08)

### 修正

- 242でスレのタイトルを板名として保存するのを防止

- ChMate 242のHOMEでスレを移動すると、並び替えモードを終了する前に一覧へ反映します。移動前の一覧が遅れて届いた場合も、新しい並び順を適用します。
- READMEとリリース案内のPayPayリンクを更新しました。

- 既存の板名を保持する分岐で照合を実行

- 移動したラベル内のスレに保存順を適用


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_ZB8yphbx7ggA8g9w)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.60.1 (2026-12-07)

### 修正

- スレを初めて表示した時点でWebリンクカードの取得を開始します。長押しやコピー操作の後で初めてカードが表示される問題を修正しました。
- 191／226でスレを削除した直後に、閲覧履歴・★一覧・書込履歴の表示を更新します。同じ板・同じスレの古い送信済み行だけを除き、下書きや別の板の投稿は残します。
- 226でレスのIDを長押ししてNG登録すると、保存を確定した直後に表示中のレスを再判定します。
- Kyodemo・ぬこ・記者IDの過去ログ検索で、キーボードの検索キー・Enter・テンキーEnterから検索できます。


### 改善

- 絵文字設定の読み込みを使い回し、監視ジョブの登録やメディアキャッシュの定期整理を初回描画の経路から外しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.60.0 (2026-12-06)

### 修正

- 191の単画面表示では、板のURLを受け取る経路に合わせて画面の起動情報も参照します。

- 191／226／242の板画面で、ChMateが初期化中に再利用する引数を最初に受け取り、画面が使用可能になってから追加取得を登録します。


### 追加機能

- 爆サイのスレ一覧は最初のページから表示します。下端にスクロールすると次のページを取得し、重複するスレを除いて追加します。
- 一覧を手動更新すると先頭ページを取り直します。板別の表示上限は引き続き設定できます。
- [爆サイの取得と設定](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/bakusai-loading.md)

- 「爆サイのスレ一覧のタイムアウトを延長」は初期OFF、「爆サイのスレ本文のタイムアウトを延長」は初期ONです。それぞれ設定で切り替えられます。
- 「爆サイで取得できたレスを読み込み中にプレビュー」を追加しました。ONにすると取得済みのレスを番号順に表示し、取得後は通常のスレ画面に切り替わります。NG判定前の表示になるため初期OFFです。
- 爆サイのスレ一覧の取得エラー時に、一覧取得間隔とCookieブロックをオンにする案内をトーストで表示します。


### 改善

- 「爆サイのスレ一覧の取得間隔を空ける」の初期値をOFFにしました。設定済みの選択は引き継ぎます。ONにした場合の初期値は2,500ミリ秒です。
- 一覧ページのHTMLを一度解析し、スレ一覧と次ページの検出に再利用します。スレ本文の取得間隔とサイトが指定する待機は維持します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.59.0 (2026-12-06)

### 修正

- 爆サイの板やスレを手動で開いたとき、読み込み先の画面を待って進捗を表示します。スレの最初のページの取得も対象です。
- 226の「自分」「返信」フィルターで、ChMateが自分の投稿の印を表示するときと同じ記録を参照します。標準の一覧再構築からも件数と抽出を反映します。


### 追加機能

- 「設定リンクを作成」で2〜8個のトグルを選び、オン／オフを組み合わせて1本のリンクにできます。選択済みの項目だけ表示して確認できます。
- 一括リンクには短い設定IDを使用します。リンクを開くと変更前後を表示し、「適用」を押すまで設定は変更しません。
- 「今のHaiagaru設定を共有」に「すべての設定を設定リンクとして共有」を追加しました。設定ファイルと同じ範囲を圧縮して共有でき、受け取った側で確認して適用します。

- Kyodemo・ぬこ・記者IDからの過去ログ検索で、検索欄のEnterキーとキーボードの検索ボタンに対応しました。
- 「エッヂ:記者ID/スレ名から過去スレを検索」に改名し、おすすめプリセットで有効にしました。記者IDの設定に、上下4桁の構成と更新時刻を追加しました。
- 「設定内の機能名（設定リンク）をタップして設定を開く」は、広告削除だけ・おすすめの両プリセットでオンになります。エキスパート設定の最適化も両プリセットでオンにし、「遅延位置スナップショット」の初期値をオンにしました。
- 「履歴ポップアップのタブを並べ替え・非表示」を追加しました。「スレ」「更新対象」「板」「書込」「画像」の表示順と表示・非表示を変更できます。初期は従来の順で、「更新対象」はオフです。
- HOMEの取得済みスレ検索で一覧の不要なコピーとリフレクションを減らしました。全板検索結果を再表示するときの検索語を書き込む先をHOMEの検索欄に限定しました。
- 画像やファイルのアップロードが変換中に終わった場合も、日本語の変換範囲とカーソル位置を保ち、共有URLを本文末尾へ追加します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- フォルダブル野郎 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.59.0-dev.1 (2026-12-06)

### 追加機能

- Kyodemo・ぬこ・記者IDからの過去ログ検索で、検索欄のEnterキーとキーボードの検索ボタンに対応しました。
- 「エッヂ:記者ID/スレ名から過去スレを検索」に改名し、おすすめプリセットで有効にしました。記者IDの設定に、上下4桁の構成と更新時刻を追加しました。
- 「設定内の機能名（設定リンク）をタップして設定を開く」は、広告削除だけ・おすすめの両プリセットでオンになります。エキスパート設定の最適化も両プリセットでオンにし、「遅延位置スナップショット」の初期値をオンにしました。
- 「履歴ポップアップのタブを並べ替え・非表示」を追加しました。「スレ」「更新対象」「板」「書込」「画像」の表示順と表示・非表示を変更できます。初期は従来の順で、「更新対象」はオフです。
- HOMEの取得済みスレ検索で一覧の不要なコピーとリフレクションを減らしました。全板検索結果を再表示するときの検索語を書き込む先をHOMEの検索欄に限定しました。
- 画像やファイルのアップロードが変換中に終わった場合も、日本語の変換範囲とカーソル位置を保ち、共有URLを本文末尾へ追加します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- Emperor 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.3 (2026-12-06)

### 修正

Morphe 2.9.0系のパッチャーで、画像キャッシュ容量の設定を見つけられず、Haiagaruの適用が中断する問題を修正しました。同じ形式を使う自動巡回間隔の設定も修正し、パッチ適用後に容量と間隔を選べるようにしました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- Emperor 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.2 (2026-12-06)

### 修正

リンクカードが遅れて表示されても、未読境界を表示中は「ここまで読んだ」を上端に、末尾を表示中は「おわり」を下端に合わせます。未読境界より上のカードや、複数のカードが順に表示される場合に対応します。

Haiagaru設定の最下部に「よくある質問」を追加しました。GitHubのFAQをChMate内で開きます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.1 (2026-12-06)

### 修正

リンクカードが遅れて表示されても、未読境界を表示中は「ここまで読んだ」を上端に、末尾を表示中は「おわり」を下端に合わせます。191 devの実機で、未読境界より上のカードと、複数のカードが順に表示される場合を確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0 (2026-12-05)

### 修正

レスを超長押しした後、選択範囲の外をタップしたり、選択した文字をコピーしたりすると、表示がレスの下端に飛ぶ問題を修正しました。動画サムネイルやリンクカードがあるレスでも、選択を閉じた直後の表示位置を保持します。

外部板を5ch.ioの標準登録・外部登録に分けて整理でき、旧IOMate形式と使われていないループバック板にも対応します。全外部板をクリアする項目を追加します。

191のレス長押しメニューにメモの選択を反映し、メモのWebリンクでChromeカスタムタブ設定を使います。レス画像の取得完了時に再描画をまとめます。

BE投稿のエラー表示と板別Cookie利用時のログイン情報の引き継ぎを改善します。「投稿後すぐ元の画面に戻る」と下部フィルター透過の保存設定を更新時に保持します。

共有NGの受信容量を拡張し、GitHubと従来の配信元を表示します。受理済みのクラッシュ報告の端末コピーを削除し、同じ内容の再送を抑えます。

- 「スレ（板順）」の︙メニューで「板名をタップで開閉」を切り替えられるようにしました。チェック表示も切替に追従します。上部ボタンを選択中は上部から切り替えられます。
- 242のHOME一覧で、必須のIDが欠けたDB行を除外し、残りのスレを表示できるようにしました。
- Haiagaruのローカルバックアップから、保存したOFF設定、レス長押しメニューの表示と並び順、外部板の設定を復元します。設定の初回切替で開いていた小項目が閉じる問題を修正しました。
- 画像・動画のキャッシュに保存期間と容量の上限を設定できます。ChMate標準キャッシュを整理の対象に含めるか、Haiagaruの自動取得を手動に切り替えるかも設定できます。
- 「記者ID・スレ名の期間指定検索」は初期オンです。オフにすると該当の検索ボタンを隠します。
- 5chの「余所でやってください。」に公式ヘルプを案内できる設定を追加しました。初期オフです。

- ﾜｯﾁｮｲ期限切れNGの削除で標準NG更新APIへnullを渡す処理を変更しました。既存の有効なNGを保持し、null項目を作らずに削除します。
- 既にnull項目が残っている場合も標準NGの再構築で読み飛ばし、スレ更新や画面切替時のクラッシュを防ぎます。191／226／242へ共通対応しました。
- GIFサムネイルのモデルキャッシュがGCで空になった直後に発生するNoSuchElementExceptionを修正しました。
- エッヂへの投稿成功後、投稿画面が閉じていても送信済み本文を消去するようにし、cc／net／orgのホスト名に対応しました。送信中に変更した別本文は保持します。

Lint/R8ビルド、3版への適用・署名照合、実生成DEXのNGガードと分岐先を確認しました。今回はユーザー指定により実機Frida確認前のプレリリースです。原因未特定のANRなどは継続調査します。

- ジェスチャーでタブレットモードをOFFにしたときも、選択中のスレ・板を復元するようにしました。自動折りたたみ切替をOFFにしたことで復元まで停止する条件を修正しました。
- 非表示のスレ画面から位置を拾わず、表示中のスレを優先します。板画面はその画面のURL情報を使用します。

実機未接続のため今回のFrida確認は未実施です。検証版として公開します。

爆サイの取得進捗は、対象の板またはスレを表示している画面にだけ表示します。HOMEやエッヂなど別の画面を利用中は、バックグラウンドで取得していても爆サイの進捗を表示しません。

「開いているスレ・板を一括更新」では開始確認のトーストを省き、更新を開始できなかった場合は案内を表示します。

- 191の巡回中Cookie初期化をメインスレッドへ移し、ワーカー割り込み中にChromiumを初期化する経路を対策しました。
- 242で破棄済みスレ画面のLifecycleOwner参照と、detach済み一覧の画面更新を止め、画面切替時の例外を対策しました。
- 242の非同期一覧比較へ入力リストのスナップショットを渡し、比較中に元リストが空になる範囲外アクセスを対策しました。
- 242の標準Kotlin Regexでコンパイル済みPatternを上限128件まで再利用し、繰り返し初期化の負荷を減らしました。フラグ・置換結果・構文エラーを保持し、Matcherは共有しません。
- タブ監視の解除済みObserverの再解除と、終了済み画面へダイアログを表示する競合を対策しました。

ホスト試験とLint/R8ビルドを確認しました。今回もユーザー指定により実機確認前の検証版です。原因を確定できない標準DB・板設定・画像ビューアのNPEと、Javaスタックが欠けたANRは修正済みとは扱わず継続調査します。

爆サイのスレ一覧にもChMate側の120秒の読み取り待機を適用しました。追加ページの取得を打ち切る場合は、取得済みの一覧を表示します。「爆サイのスレ一覧の取得間隔を空ける」とミリ秒単位の設定は引き続き使えます。

Haiagaru設定の「通信・詳しい設定」から「爆サイにログイン（Zauth）」を開き、LINEとX（旧Twitter）の公式ログイン画面に進めるようにしました。入力欄をタップするとキーボードが開き、表示領域が調整されます。

未取得の行には元のレス番号を入れ、取得できなかった件数と爆サイ側のエラーを冒頭レスに一度だけ表示します。取得済みのレスと元の番号は保持します。

191の実機で850ミリ秒と1.5秒では長いスレの途中に thr_res:859 が発生。2.5秒では短い4スレと12ページの長いスレを全件取得できたため、最短間隔を2.5秒に設定しました。

爆サイの複数ページ取得中は、取得間隔を空ける理由と残り時間の目安を表示します。2.5秒の最短間隔を維持し、爆サイのスレ本文に限ってChMate側の待機上限を延長しました。

ChMate 242では、Sync2chの既読情報が保存された時点で対象スレの古いキャッシュを破棄し、HOMEの未読バッジを更新します。

ChMate 242の超長押しによる選択では、選択範囲を広げている間も動画サムネイルやリンクカードの高さによる自動スクロールを抑えます。

242の標準画像ビューアで、画像取得完了後に破棄済みの画面部品を参照して落ちる経路を修正しました。表示中は従来どおり更新し、画面部品が解除済みなら表示更新を終了します。Lint/R8ビルド、242への適用・署名照合、生成DEXの分岐・レジスターを確認しました。今回の実機再現確認は未実施です。


### 追加機能

- 5chのIDなしレスの判定で、レス本文等の取得に依存せずスレURLを解決するよう変更しました。
- 242でキャッシュからスレを開き直した場合も、読み込み済みレスと正確な板情報をIDなしNGへ結び付けます。
- 226／242のアーカイブ検索で、idxとスレIDフォルダ内のdatが個別の検索結果へ混ざるケースを除外します。単独DAT形式のアーカイブは維持します。
- 標準のジェスチャー設定へ「タブレットモード ON／OFF」を追加しました。初期は未割り当てです。標準のスマホ／タブレット表示を切り替え、折りたたみ自動切替はOFFにします。入力中は切り替えず案内します。

検証版です。コンパイル確認済み。今回の実機Frida確認は未実施です。

- メモ一覧から表示画面を開き、編集ボタンから編集できます。画像・GIF・動画・リンクカードの表示と、リンクをChMate内で開く設定はそれぞれ初期オンです。編集画面からリンクの長押しで開けます。
- 242で、動画サムネイルやリンクカードを含む大きなレスを超長押ししても、文字選択の開始位置を保持します。
- 242の「端末情報以外にも何か書いてください」を非表示にする設定を追加しました。初期オンです。投稿条件は従来どおりです。
- スレを削除するジェスチャーの確定後にHOME一覧を更新します。HOMEのラベル整理と「更新対象に含む」がChMate標準の★と別に管理されることを設定に明記しました。
- 「投稿後すぐ元の画面に戻る」がオンの場合、5ch・PINKの「書き込み中」表示だけを隠します。Cookie確認・送信エラーは表示し、投稿成功後にスレへ戻ります。
- 投稿成功後にChMate標準の再読込が始まる場合、Haiagaruの補助再読込を重ねないようにしました。

板の追加画面に「爆サイのCookieをブロックする」（初期オフ）と「爆サイにログイン（Zauth）」を追加しました。Cookieの利用をオン・オフでき、ログインは爆サイの公式認証ページから行えます。

爆サイの閲覧リクエストに間隔を設け、HTTP 429またはRetry-After付きの503を受けたら追加取得を一時停止します。

「通信・詳しい設定」と掲示板設定から「爆サイのスレ一覧の取得間隔を空ける」を切り替えられます。初期設定はオン・2500ミリ秒です。オンの場合は1〜10000ミリ秒で設定できます。オフの場合は一覧への追加待機を省き、長引く場合は「爆サイのスレ一覧を取得中」と表示します。

スレ本文の取得間隔は最短2500ミリ秒です。爆サイのHTTP 429など、サーバーが制限を指示した際の待機は一覧設定にかかわらず共通です。

爆サイのスレ一覧の取得が長引くと、アクセス制限に配慮して間隔を空けていることを表示します。取得が終わると表示が閉じます。

Haiagaru設定の「通信・詳しい設定」に「爆サイにログイン（Zauth）」と「爆サイのCookieをブロックする」を追加しました。Cookieブロックは初期オフで、掲示板設定と同じ値が反映されます。

191／226でレス長押しメニューの「選択」アイコンが塗りつぶされる問題を修正し、3版でチェックマーク付きのアイコンに統一しました。

- 最大8個の直接移動ボタンへ、板だけでなくスレURL・WebサイトURLも登録できるようにしました。
- 既存の登録一覧から板／スレ／Webサイトを選択でき、URLの手入力にも対応します。
- 板とスレは標準のURL判定でChMate内へ移動し、一般のWebサイトはアプリ内ブラウザで開きます。登録済みの板URLとボタン設定は維持します。

今回の実機Frida確認は端末未接続のため未実施です。

- 過去ログ取得でHTML整形用の改行が余分な空行としてDATに入る経路を修正しました。元の連続brによる空行は保持します。
- 226／242のアーカイブ検索で子フォルダ内のスレも検索対象にする処理を追加しました。
- 226／242のアーカイブ一覧に画面単位のスクロール状態を渡し、再構成で位置が戻る問題への対策を追加しました。
- 「Haiagaruのメディア先行取得・プレビュー生成を停止」を追加しました。初期OFF。スレ一覧画像、巡回画像保存、GIF静止画・動画サムネイル生成を停止できます。通常画像はChMateで取得できます。カード画像等は別設定です。
- 「画像・動画キャッシュの自動削除」を追加しました。初期は削除しない。1／3／7／30日を選べ、アプリ利用時に期限を過ぎたキャッシュを削除します。ChMateの外部画像・動画も対象です。スレ本文・設定・メモ・共有ダウンロードは削除しません。再取得時には通信が発生します。
- メモアイコンのレイヤー解除を遅延し、画面破棄中にViewGroupの子配列を変更する経路を修正しました。
- 242の標準Cookie初期化をメインスレッドへ渡し、巡回ワーカーの割り込みによるWebView初期化失敗への対策を追加しました。
- MEGA同期エラーの表示先が終了済みの場合にダイアログを出さず、無効なウィンドウによるクラッシュを防ぎます。

検証版です。過去ログ変換20項目、子フォルダ検索とキャッシュ削除境界のホスト検証を実施。今回の実機Frida確認は端末未接続のため未実施です。

- ぬこの過去ログ検索に完全一致・外部板検索を追加し、検索語の文字化けを修正しました。検索結果にレス数を表示します。
- Kyodemoの専用ビューアに、表示中のページ内での新旧順・レス数順の並び替えと最小レス数フィルターを追加しました。
- 「>>1 レスをNG対象にする」に変更し、既存の選択を引き継ぎます。「このIDを1日だけNGにする」は初期オフで、スレ限定と併用できます。
- 5ch・PINKでは投稿成功通知を待って元のスレへ戻り、再読み込みするようにしました。
- 242の画像ビューアで、破棄済みの画面に画像取得完了が届いた場合のクラッシュを修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.16 (2026-12-05)

### 修正

爆サイのスレ一覧にもChMate側の120秒の読み取り待機を適用しました。追加ページの取得を打ち切る場合は、取得済みの一覧を表示します。「爆サイのスレ一覧の取得間隔を空ける」とミリ秒単位の設定は引き続き使えます。

Haiagaru設定の「通信・詳しい設定」から「爆サイにログイン（Zauth）」を開き、LINEとX（旧Twitter）の公式ログイン画面に進めるようにしました。入力欄をタップするとキーボードが開き、表示領域が調整されます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.15 (2026-12-05)

### 追加機能

「通信・詳しい設定」と掲示板設定から「爆サイのスレ一覧の取得間隔を空ける」を切り替えられます。初期設定はオン・2500ミリ秒です。オンの場合は1〜10000ミリ秒で設定できます。オフの場合は一覧への追加待機を省き、長引く場合は「爆サイのスレ一覧を取得中」と表示します。

スレ本文の取得間隔は最短2500ミリ秒です。爆サイのHTTP 429など、サーバーが制限を指示した際の待機は一覧設定にかかわらず共通です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.14 (2026-12-05)

### 追加機能

爆サイのスレ一覧の取得が長引くと、アクセス制限に配慮して間隔を空けていることを表示します。取得が終わると表示が閉じます。

Haiagaru設定の「通信・詳しい設定」に「爆サイにログイン（Zauth）」と「爆サイのCookieをブロックする」を追加しました。Cookieブロックは初期オフで、掲示板設定と同じ値が反映されます。

191／226でレス長押しメニューの「選択」アイコンが塗りつぶされる問題を修正し、3版でチェックマーク付きのアイコンに統一しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.13 (2026-12-05)

### 修正

レスを超長押しした後、選択範囲の外をタップしたり、選択した文字をコピーしたりすると、表示がレスの下端に飛ぶ問題を修正しました。動画サムネイルやリンクカードがあるレスでも、選択を閉じた直後の表示位置を保持します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.12 (2026-12-05)

### 修正

爆サイの複数ページ取得中は、取得間隔を空ける理由と残り時間の目安を表示します。2.5秒の最短間隔を維持し、爆サイのスレ本文に限ってChMate側の待機上限を延長しました。

ChMate 242では、Sync2chの既読情報が保存された時点で対象スレの古いキャッシュを破棄し、HOMEの未読バッジを更新します。

ChMate 242の超長押しによる選択では、選択範囲を広げている間も動画サムネイルやリンクカードの高さによる自動スクロールを抑えます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.11 (2026-12-05)

### 修正

外部板を5ch.ioの標準登録・外部登録に分けて整理でき、旧IOMate形式と使われていないループバック板にも対応します。全外部板をクリアする項目を追加します。

191のレス長押しメニューにメモの選択を反映し、メモのWebリンクでChromeカスタムタブ設定を使います。レス画像の取得完了時に再描画をまとめます。

BE投稿のエラー表示と板別Cookie利用時のログイン情報の引き継ぎを改善します。「投稿後すぐ元の画面に戻る」と下部フィルター透過の保存設定を更新時に保持します。

共有NGの受信容量を拡張し、GitHubと従来の配信元を表示します。受理済みのクラッシュ報告の端末コピーを削除し、同じ内容の再送を抑えます。

未取得の行には元のレス番号を入れ、取得できなかった件数と爆サイ側のエラーを冒頭レスに一度だけ表示します。取得済みのレスと元の番号は保持します。

191の実機で850ミリ秒と1.5秒では長いスレの途中に thr_res:859 が発生。2.5秒では短い4スレと12ページの長いスレを全件取得できたため、最短間隔を2.5秒に設定しました。


### 追加機能

板の追加画面に「爆サイのCookieをブロックする」（初期オフ）と「爆サイにログイン（Zauth）」を追加しました。Cookieの利用をオン・オフでき、ログインは爆サイの公式認証ページから行えます。

爆サイの閲覧リクエストに間隔を設け、HTTP 429またはRetry-After付きの503を受けたら追加取得を一時停止します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.10 (2026-12-05)

### 追加機能

- メモ一覧から表示画面を開き、編集ボタンから編集できます。画像・GIF・動画・リンクカードの表示と、リンクをChMate内で開く設定はそれぞれ初期オンです。編集画面からリンクの長押しで開けます。
- 242で、動画サムネイルやリンクカードを含む大きなレスを超長押ししても、文字選択の開始位置を保持します。
- 242の「端末情報以外にも何か書いてください」を非表示にする設定を追加しました。初期オンです。投稿条件は従来どおりです。
- スレを削除するジェスチャーの確定後にHOME一覧を更新します。HOMEのラベル整理と「更新対象に含む」がChMate標準の★と別に管理されることを設定に明記しました。
- 「投稿後すぐ元の画面に戻る」がオンの場合、5ch・PINKの「書き込み中」表示だけを隠します。Cookie確認・送信エラーは表示し、投稿成功後にスレへ戻ります。
- 投稿成功後にChMate標準の再読込が始まる場合、Haiagaruの補助再読込を重ねないようにしました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.9 (2026-12-04)

### 修正

- 「スレ（板順）」の︙メニューで「板名をタップで開閉」を切り替えられるようにしました。チェック表示も切替に追従します。上部ボタンを選択中は上部から切り替えられます。
- 242のHOME一覧で、必須のIDが欠けたDB行を除外し、残りのスレを表示できるようにしました。
- Haiagaruのローカルバックアップから、保存したOFF設定、レス長押しメニューの表示と並び順、外部板の設定を復元します。設定の初回切替で開いていた小項目が閉じる問題を修正しました。
- 画像・動画のキャッシュに保存期間と容量の上限を設定できます。ChMate標準キャッシュを整理の対象に含めるか、Haiagaruの自動取得を手動に切り替えるかも設定できます。
- 「記者ID・スレ名の期間指定検索」は初期オンです。オフにすると該当の検索ボタンを隠します。
- 5chの「余所でやってください。」に公式ヘルプを案内できる設定を追加しました。初期オフです。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.8 (2026-12-04)

### 追加機能

- ぬこの過去ログ検索に完全一致・外部板検索を追加し、検索語の文字化けを修正しました。検索結果にレス数を表示します。
- Kyodemoの専用ビューアに、表示中のページ内での新旧順・レス数順の並び替えと最小レス数フィルターを追加しました。
- 「>>1 レスをNG対象にする」に変更し、既存の選択を引き継ぎます。「このIDを1日だけNGにする」は初期オフで、スレ限定と併用できます。
- 5ch・PINKでは投稿成功通知を待って元のスレへ戻り、再読み込みするようにしました。
- 242の画像ビューアで、破棄済みの画面に画像取得完了が届いた場合のクラッシュを修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.7 (2026-12-03)

### 修正

242の標準画像ビューアで、画像取得完了後に破棄済みの画面部品を参照して落ちる経路を修正しました。表示中は従来どおり更新し、画面部品が解除済みなら表示更新を終了します。Lint/R8ビルド、242への適用・署名照合、生成DEXの分岐・レジスターを確認しました。今回の実機再現確認は未実施です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.6 (2026-12-03)

### 修正

- 191の巡回中Cookie初期化をメインスレッドへ移し、ワーカー割り込み中にChromiumを初期化する経路を対策しました。
- 242で破棄済みスレ画面のLifecycleOwner参照と、detach済み一覧の画面更新を止め、画面切替時の例外を対策しました。
- 242の非同期一覧比較へ入力リストのスナップショットを渡し、比較中に元リストが空になる範囲外アクセスを対策しました。
- 242の標準Kotlin Regexでコンパイル済みPatternを上限128件まで再利用し、繰り返し初期化の負荷を減らしました。フラグ・置換結果・構文エラーを保持し、Matcherは共有しません。
- タブ監視の解除済みObserverの再解除と、終了済み画面へダイアログを表示する競合を対策しました。

ホスト試験とLint/R8ビルドを確認しました。今回もユーザー指定により実機確認前の検証版です。原因を確定できない標準DB・板設定・画像ビューアのNPEと、Javaスタックが欠けたANRは修正済みとは扱わず継続調査します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.5 (2026-12-03)

### 修正

- ﾜｯﾁｮｲ期限切れNGの削除で標準NG更新APIへnullを渡す処理を変更しました。既存の有効なNGを保持し、null項目を作らずに削除します。
- 既にnull項目が残っている場合も標準NGの再構築で読み飛ばし、スレ更新や画面切替時のクラッシュを防ぎます。191／226／242へ共通対応しました。
- GIFサムネイルのモデルキャッシュがGCで空になった直後に発生するNoSuchElementExceptionを修正しました。
- エッヂへの投稿成功後、投稿画面が閉じていても送信済み本文を消去するようにし、cc／net／orgのホスト名に対応しました。送信中に変更した別本文は保持します。

Lint/R8ビルド、3版への適用・署名照合、実生成DEXのNGガードと分岐先を確認しました。今回はユーザー指定により実機Frida確認前のプレリリースです。原因未特定のANRなどは継続調査します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.4 (2026-12-03)

### 追加機能

- 最大8個の直接移動ボタンへ、板だけでなくスレURL・WebサイトURLも登録できるようにしました。
- 既存の登録一覧から板／スレ／Webサイトを選択でき、URLの手入力にも対応します。
- 板とスレは標準のURL判定でChMate内へ移動し、一般のWebサイトはアプリ内ブラウザで開きます。登録済みの板URLとボタン設定は維持します。

今回の実機Frida確認は端末未接続のため未実施です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.3 (2026-12-03)

### 修正

- ジェスチャーでタブレットモードをOFFにしたときも、選択中のスレ・板を復元するようにしました。自動折りたたみ切替をOFFにしたことで復元まで停止する条件を修正しました。
- 非表示のスレ画面から位置を拾わず、表示中のスレを優先します。板画面はその画面のURL情報を使用します。

実機未接続のため今回のFrida確認は未実施です。検証版として公開します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.2 (2026-12-03)

### 追加機能

- 5chのIDなしレスの判定で、レス本文等の取得に依存せずスレURLを解決するよう変更しました。
- 242でキャッシュからスレを開き直した場合も、読み込み済みレスと正確な板情報をIDなしNGへ結び付けます。
- 226／242のアーカイブ検索で、idxとスレIDフォルダ内のdatが個別の検索結果へ混ざるケースを除外します。単独DAT形式のアーカイブは維持します。
- 標準のジェスチャー設定へ「タブレットモード ON／OFF」を追加しました。初期は未割り当てです。標準のスマホ／タブレット表示を切り替え、折りたたみ自動切替はOFFにします。入力中は切り替えず案内します。

検証版です。コンパイル確認済み。今回の実機Frida確認は未実施です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.58.0-dev.1 (2026-12-01)

### 追加機能

- 過去ログ取得でHTML整形用の改行が余分な空行としてDATに入る経路を修正しました。元の連続brによる空行は保持します。
- 226／242のアーカイブ検索で子フォルダ内のスレも検索対象にする処理を追加しました。
- 226／242のアーカイブ一覧に画面単位のスクロール状態を渡し、再構成で位置が戻る問題への対策を追加しました。
- 「Haiagaruのメディア先行取得・プレビュー生成を停止」を追加しました。初期OFF。スレ一覧画像、巡回画像保存、GIF静止画・動画サムネイル生成を停止できます。通常画像はChMateで取得できます。カード画像等は別設定です。
- 「画像・動画キャッシュの自動削除」を追加しました。初期は削除しない。1／3／7／30日を選べ、アプリ利用時に期限を過ぎたキャッシュを削除します。ChMateの外部画像・動画も対象です。スレ本文・設定・メモ・共有ダウンロードは削除しません。再取得時には通信が発生します。
- メモアイコンのレイヤー解除を遅延し、画面破棄中にViewGroupの子配列を変更する経路を修正しました。
- 242の標準Cookie初期化をメインスレッドへ渡し、巡回ワーカーの割り込みによるWebView初期化失敗への対策を追加しました。
- MEGA同期エラーの表示先が終了済みの場合にダイアログを出さず、無効なウィンドウによるクラッシュを防ぎます。

検証版です。過去ログ変換20項目、子フォルダ検索とキャッシュ削除境界のホスト検証を実施。今回の実機Frida確認は端末未接続のため未実施です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.57.0 (2026-11-28)

### 追加機能

- 画像とGIFの取得設定に「ChMate標準に任せる」を追加。新規設定では標準の画像ダウンロード条件を利用します。既存の選択は維持します。
- Wi-Fi限定の動画・GIFはモバイル通信でも添付リンクを残し、タップして手動で開けるようにしました。
- Haiagaruの追加取得とChMate標準の自動ダウンロードの違い、1ファイル上限の適用範囲と0の意味を説明しました。
- 登録画像NGのレス全体判定に必要な一致枚数と取得状況を表示し、画像単体のNGとの違いを説明しました。
- エッヂで古い投稿画面の本文が下書きに戻る経路を修正し、本文の全消去を保存へ反映します。
- レス順／ツリーを次に開くスレへ引き継ぐオプションを191／226／242共通で追加しました。初期OFFです。レスのタップ動作はChMate標準の共通設定を使います。
- メモ済みレスのアイコンの形・色・大きさを変更できるようにしました。
- 再起動を要する表記がある設定を操作したときの案内を追加しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.56.1 (2026-11-27)

### 修正

ぬこの過去ログ検索で「元スレのURLを取得できませんでした」となる問題を修正しました。Android標準のDalvik User-Agentでは空のHTTP 200が返るため、転送先の問い合わせにブラウザ系User-Agentを指定します。実機Fridaで修正前の200・転送先なしと、修正後の302・元スレURLありを確認し、コンパイルも成功しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.56.0 (2026-11-27)

### 追加機能

YouTubeリンクは公開oEmbedから動画タイトル・動画サムネイル・チャンネル名を取得します。通常のHTMLカード取得とは別経路を使用します。前版で自動追加したYouTube初期除外リストは、初期リストと完全一致する場合だけ解除し、利用者が編集した除外リストを保持します。

ぬこの過去ログ検索結果をクリックすると、ぬこの公式PC版への転送先から元スレURLを取得してChMateへ渡します。長押しではスレ名・URLなどの共通コピーメニューを表示します。専用ビューア1・2に対応します。

Imgurアルバム取得が一時的に失敗した場合、表示対象が残り、現在の取得設定が許可する場合に限り、最大2回再試行します。モバイル通信への切り替え中などに失敗した後、サムネイルが追加されない経路を改善します。

画像NGの登録画面名を「Haiagaru NG画像追加（判定レベル・一致枚数）」へ変更しました。既存のスレ一覧画像への適用設定が、ChMate標準Image NGとは独立した設定であることを明記しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.55.1 (2026-11-27)

### 修正

242で省略されるicon・text・summaryを191の読み込み前に補い、保存されたID・並び順・表示設定・Intentを保持します。実機Fridaで省略形式が0件となる経路と、補完後に2件を読み込むことを確認しました。

ぬこの日本語検索語をWindows-31Jで送信・復元するよう修正しました。ぬこのスレURLを必死チェッカー用のURL変換へ渡さず、そのままアプリ内で開きます。

242の標準「超長押しでテキスト選択」で、X・Webカードを追加した本文の選択開始直後に発生する自動スクロール要求を抑えます。

「5ch.netのリンクを5ch.ioに変換」は初期ONを維持し、既存のOFF設定も更新後の初回起動で一度だけONにします。その後は手動でOFFに戻せます。最低構成にも含まれます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.55.0 (2026-11-26)

### 追加機能

NGワードの「連鎖」「投稿者のIDもNG」が多数登録されている場合に、同じルールと本文の照合結果を一覧・ポップアップ間で再利用します。「NGワードの投稿者ID連鎖判定を高速化」は初期ONで、OFFでは従来処理へ戻せます。191／226／242共通です。情報提供：tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様。

過去ログの検索先に「携帯2chブラウザ ぬこ」を追加しました。専用ビューア1で検索結果とページ移動を表示し、スレ本文はぬこのWeb画面で開きます。上部見出しとタブ名を「過去ログ」に変更しました。

リンクカードに長押しメニュー（初期ON）を追加し、タイトル・URLのコピー、サムネイルの表示・保存に対応しました。ドメインだけの文章をカード化しない設定は初期ON、タイトルだけのコンパクト表示は初期OFFです。YouTubeを初期除外リストへ追加し、除外リストから削除すればカード化できます。

取得失敗サムネイルの「再生」ボタンを削除し、動画由来サムネイルを本文中の元URLの位置へ配置する補正を追加しました。ツールバーの選択アイコンも修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）
- tesu tesu（ﾜｯﾁｮｲ 12fb-0bb6 ID:.0MKHNvk00）様（エッヂのNG判定高速化の調査・情報提供）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.54.0 (2026-11-26)

### 修正

エッヂの返信画面を離れる際、保存直前の投稿データが空になった場合は、同じスレの入力欄から本文を復元してChMate標準の下書き保存へ渡します。

ギガファイル便は共有ページから実ファイルIDと元のファイル名を取得し、download.phpを.php拡張子のまま保存する問題を修正します。

Fridaの隔離版確認を追加し、実機で191・226・242の復元経路を確認しました。

- CIでMorpheプラグインの公式配布先を参照

更新前後の総レス数差が0でも新着レスがある場合、更新前の最大レス番号に基づいて新着件数を補正します。非表示NGの除外設定を維持し、全件番号を毎回集計する旧オプションは撤去しました。

エッヂで投稿後に本文が空になった返信を、送信履歴ではなく空の下書きとして保存してしまう経路を抑止します。

通信量記録を初期OFFにし、OFF中はサンプリングを開始しません。ON時は画面再開時の計測を60秒に1回までに制限し、機能別の通信量をまとめて保存します。191／226／242共通です。

新着計算の呼び出し元を渡す際にChMate標準の整数レジスタを上書きし、起動時にVerifyErrorとなる不具合を修正しました。標準レジスタを変更しない受け渡しへ置き換えました。レス番号方式と初期ON設定は維持しています。Android 16エミュレータで191・226・242の起動、対象クラスの読み込み、Fridaによる新着計算のON／OFF・削除・欠番など各11項目を確認しました。


### 追加機能

追加機能
- 「板／スレ URLを追加」から、候補にない板や任意URLを手入力で登録できます。登録スレには新着件数を表示し、設定が有効でローカルDATがある場合は登録済みNGに該当する新着レスを件数から除きます。
- 通信量の記録を初期ONにし、AndroidのUID受信・送信量を日別に保存します。スレ一覧画像、Webカード、Imgur、動画・GIFサムネイル、X投稿プレビューの取得本文量も機能別の目安として表示します。
- 保存済み画像・動画の一覧と検索・選択・削除を追加し、Wi-Fi／モバイル通信時の取得方法を機能ごとに設定できます。
- テキスト選択中はコピー・全選択を優先し、その他の操作をメニューへ移す設定を追加します。
- HOMEのラベル並び順、未読表示、メモ・履歴・エッヂ過去ログ表示などを更新し、関連する設定説明を追加します。

修正
- エッヂ過去ログ画面、メモ保存・複製、絵文字フォント、GIF・画像プレビュー、スレ一覧の描画とコピー操作を修正しました。
- スレ限定NGの追加・反映と既存NGの新着通知除外を各対応版で共通化しました。

変更内容と計測範囲をdocsに記録しました。通信量は記録開始後から集計し、機能別値はレスポンス本文量の目安です。以前の通信を機能別に遡って分類することはできません。

動画リンクとGIFリンクに、Wi-Fi接続時のみサムネイルを取得せず本体だけを自動取得する選択肢を追加します。Wi-Fi以外では自動取得を停止し、従来の取得モードは維持します。

更新履歴の機能設定にも両方の選択肢を掲載します。

- 「新しく取得したレス番号で新着件数を数える」を追加しました。初期ONで、OFFにすると従来の件数差分に戻せます。191／226／242に対応します。
- 更新前の最大レス番号より後に取得したレスを数えます。削除による件数減少を新着から差し引かず、欠番や重複番号も新着に含めません。非表示NGを新着件数から除く設定にも対応し、追加通信はありません。
- 「新着0件の場合に一度だけ再取得する」案は撤去し、番号による件数計算へ置き換えました。
- エッヂ投稿後の下書き消去で、空の本文に送信済み日時が付いて履歴が増える保存経路を修正しました。正常な送信済み履歴は保持します。
- 未読件数・新着件数のNG除外設定を切り替えた際、取得済みの透明NG判定が消えて件数補正が失われる処理を修正しました。

- HOME・スレ内のツールバーに、登録した板を1タップで開く「登録板へ直接移動」を最大8個追加しました。各ボタンの配置・表示／非表示はChMate標準のツールバー設定で変更できます。初期の移動先は未登録です。
- Haiagaru設定の「直接移動ボタンの移動先を設定（8個）」で番号ごとに板を登録・変更・解除できます。未登録のボタンを押すと、その番号の登録画面を開きます。設定はローカルバックアップの対象です。
- 「ツールバーのアイコン画像」から、8個それぞれのアイコン画像を変更できます。既存のアイコン設定は引き継ぎます。
- 名前を省略したオルグ系URLは「オルグ」、エッヂ系URLは「エッヂ」と表示します。手動で指定した名前を優先し、既存のURLだけの表示名にも補完を適用します。
- 191／226／242に共通対応しています。


### 改善

Android 7.0以降は既定ネットワークの変更通知をキャッシュし、画像・一覧画像・Web/Xカードの取得判定で同期Binder IPCを繰り返さないようにします。Android 6以前と通知登録に失敗した場合は、回線状態の問い合わせを1秒に1回までに抑えます。

動画の分割サムネイルでも共通のWi-Fi状態を利用し、Android 6以降はキャッシュしたNetworkから接続します。Android 5〜6では従来の接続方法を維持します。

通信量記録がOFFの場合は入力ストリームの計数ラッパーを使わず、OFFへ切り替えた際には定期サンプラーを停止します。

- 「新しく取得したレス番号で新着件数を数える」が有効な際、更新前は最大レス番号だけ、更新後はそれを超える新着番号だけを保持する形に変更しました。全レス番号の集合の作成と、新着集合の再作成を減らします。
- 同じ型のレスでは番号フィールドの解決を使い回し、管理用ロック中の全レス走査を省きました。191／226／242に共通対応し、削除・欠番・重複番号への対応、NG除外、初期ON／OFF設定は維持しています。
- 3版の隔離環境でFrida各15項目を確認しました。同じエミュレータの191で合成1万レス＋新着3件を比較したところ、番号計算の中央値は約62msから約7ms、保持番号数は10,003から3へ減りました。通信・描画を含む総更新時間の比較ではありません。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.54.0-dev.8 (2026-11-26)

### 追加機能

動画リンクとGIFリンクに、Wi-Fi接続時のみサムネイルを取得せず本体だけを自動取得する選択肢を追加します。Wi-Fi以外では自動取得を停止し、従来の取得モードは維持します。

更新履歴の機能設定にも両方の選択肢を掲載します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.54.0-dev.7 (2026-11-25)

### 修正

エッヂの返信画面を離れる際、保存直前の投稿データが空になった場合は、同じスレの入力欄から本文を復元してChMate標準の下書き保存へ渡します。

ギガファイル便は共有ページから実ファイルIDと元のファイル名を取得し、download.phpを.php拡張子のまま保存する問題を修正します。

Fridaの隔離版確認を追加し、実機で191・226・242の復元経路を確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.54.0-dev.6 (2026-11-25)

### 改善

Android 7.0以降は既定ネットワークの変更通知をキャッシュし、画像・一覧画像・Web/Xカードの取得判定で同期Binder IPCを繰り返さないようにします。Android 6以前と通知登録に失敗した場合は、回線状態の問い合わせを1秒に1回までに抑えます。

動画の分割サムネイルでも共通のWi-Fi状態を利用し、Android 6以降はキャッシュしたNetworkから接続します。Android 5〜6では従来の接続方法を維持します。

通信量記録がOFFの場合は入力ストリームの計数ラッパーを使わず、OFFへ切り替えた際には定期サンプラーを停止します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.54.0-dev.5 (2026-11-25)

### 修正

更新前後の総レス数差が0でも新着レスがある場合、更新前の最大レス番号に基づいて新着件数を補正します。非表示NGの除外設定を維持し、全件番号を毎回集計する旧オプションは撤去しました。

エッヂで投稿後に本文が空になった返信を、送信履歴ではなく空の下書きとして保存してしまう経路を抑止します。

通信量記録を初期OFFにし、OFF中はサンプリングを開始しません。ON時は画面再開時の計測を60秒に1回までに制限し、機能別の通信量をまとめて保存します。191／226／242共通です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.54.0-dev.4 (2026-11-25)

### 改善

- 「新しく取得したレス番号で新着件数を数える」が有効な際、更新前は最大レス番号だけ、更新後はそれを超える新着番号だけを保持する形に変更しました。全レス番号の集合の作成と、新着集合の再作成を減らします。
- 同じ型のレスでは番号フィールドの解決を使い回し、管理用ロック中の全レス走査を省きました。191／226／242に共通対応し、削除・欠番・重複番号への対応、NG除外、初期ON／OFF設定は維持しています。
- 3版の隔離環境でFrida各15項目を確認しました。同じエミュレータの191で合成1万レス＋新着3件を比較したところ、番号計算の中央値は約62msから約7ms、保持番号数は10,003から3へ減りました。通信・描画を含む総更新時間の比較ではありません。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.54.0-dev.3 (2026-11-25)

### 追加機能

- HOME・スレ内のツールバーに、登録した板を1タップで開く「登録板へ直接移動」を最大8個追加しました。各ボタンの配置・表示／非表示はChMate標準のツールバー設定で変更できます。初期の移動先は未登録です。
- Haiagaru設定の「直接移動ボタンの移動先を設定（8個）」で番号ごとに板を登録・変更・解除できます。未登録のボタンを押すと、その番号の登録画面を開きます。設定はローカルバックアップの対象です。
- 「ツールバーのアイコン画像」から、8個それぞれのアイコン画像を変更できます。既存のアイコン設定は引き継ぎます。
- 名前を省略したオルグ系URLは「オルグ」、エッヂ系URLは「エッヂ」と表示します。手動で指定した名前を優先し、既存のURLだけの表示名にも補完を適用します。
- 191／226／242に共通対応しています。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.54.0-dev.2 (2026-11-25)

### 修正

新着計算の呼び出し元を渡す際にChMate標準の整数レジスタを上書きし、起動時にVerifyErrorとなる不具合を修正しました。標準レジスタを変更しない受け渡しへ置き換えました。レス番号方式と初期ON設定は維持しています。Android 16エミュレータで191・226・242の起動、対象クラスの読み込み、Fridaによる新着計算のON／OFF・削除・欠番など各11項目を確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.54.0-dev.1 (2026-11-25)

### 修正

- CIでMorpheプラグインの公式配布先を参照


### 追加機能

追加機能
- 「板／スレ URLを追加」から、候補にない板や任意URLを手入力で登録できます。登録スレには新着件数を表示し、設定が有効でローカルDATがある場合は登録済みNGに該当する新着レスを件数から除きます。
- 通信量の記録を初期ONにし、AndroidのUID受信・送信量を日別に保存します。スレ一覧画像、Webカード、Imgur、動画・GIFサムネイル、X投稿プレビューの取得本文量も機能別の目安として表示します。
- 保存済み画像・動画の一覧と検索・選択・削除を追加し、Wi-Fi／モバイル通信時の取得方法を機能ごとに設定できます。
- テキスト選択中はコピー・全選択を優先し、その他の操作をメニューへ移す設定を追加します。
- HOMEのラベル並び順、未読表示、メモ・履歴・エッヂ過去ログ表示などを更新し、関連する設定説明を追加します。

修正
- エッヂ過去ログ画面、メモ保存・複製、絵文字フォント、GIF・画像プレビュー、スレ一覧の描画とコピー操作を修正しました。
- スレ限定NGの追加・反映と既存NGの新着通知除外を各対応版で共通化しました。

変更内容と計測範囲をdocsに記録しました。通信量は記録開始後から集計し、機能別値はレスポンス本文量の目安です。以前の通信を機能別に遡って分類することはできません。

- 「新しく取得したレス番号で新着件数を数える」を追加しました。初期ONで、OFFにすると従来の件数差分に戻せます。191／226／242に対応します。
- 更新前の最大レス番号より後に取得したレスを数えます。削除による件数減少を新着から差し引かず、欠番や重複番号も新着に含めません。非表示NGを新着件数から除く設定にも対応し、追加通信はありません。
- 「新着0件の場合に一度だけ再取得する」案は撤去し、番号による件数計算へ置き換えました。
- エッヂ投稿後の下書き消去で、空の本文に送信済み日時が付いて履歴が増える保存経路を修正しました。正常な送信済み履歴は保持します。
- 未読件数・新着件数のNG除外設定を切り替えた際、取得済みの透明NG判定が消えて件数補正が失われる処理を修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- ポジ 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.53.0 (2026-11-23)

### 追加機能

- HOME板名タップと必死チェッカー表示切替を正式版へ統合

HOMEのスレ（板順）は板名ラベルのタップで開閉し、上部または︙メニューで操作の有効・無効を切り替えられます。表示中の一覧行を基準に並び替え、画面切替時の表示ずれを抑えます。

必死チェッカー専用ビューアをパッチに常時含め、Haiagaru設定のONで専用表示、OFFでChMateのWeb表示を使います。タブレットのメモ表示も修正します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.52.1 (2026-11-23)

### 修正

### 1.52.0からの変更

- ローカルバックアップとMEGA同期の「書き込みメモ (kakikomi.txt)・Haiagaruのメモ」に、Haiagaruのメモを含めるようにしました。本文、タイトル、参照元のURL・レス番号、更新日時を保存します。通常の復元では同じメモを更新し、双方向同期では端末にあるメモを保持します。以前のバックアップにメモのデータが入っていない場合は、修正版で新しくバックアップを作成してください。
- ChMate 0.8.10.242 devのHOME検索では、入力による絞り込み中に通常のHOME一覧向けの履歴グループ化と折り畳み用の計算を省き、検索結果の更新を軽くしました。「取得済みのスレから検索」「全板から検索」は引き続き使えます。
- Haiagaru設定の各カテゴリ内で、小見出しをテーマに合わせた同じ水色に統一しました。ライトテーマでは読みやすい濃い青になります。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.52.0 (2026-11-23)

### 追加機能

- グループ化とHOME操作・投稿・通知の改善を正式版へ統合

### 1.51.0からの変更

#### HOMEの並び替え・ラベル

- 標準のHOME一覧上で、スレやカテゴリ見出しを長押しして移動できます。ラベル間の移動、スレのピン留め、元の並び順へ戻す操作を改善しました。
- 242の「スレ（★）」で、一覧を開いていても「HOMEのスレ一覧を表示してください」と出て編集を開始できない経路を修正しました。
- 「スレ（板順）」では、板見出しとその板に所属するスレをまとめて移動します。お気に入り板のブロックが下へ移動したり、スレが別の板の見出しに混ざったりする問題を修正しました。
- 板見出し右端に白黒の開閉ボタンを追加しました。上向き二重矢印で折りたたみ、下向き矢印で展開します。小さな正方形の枠内全体をタップできます。
- 開閉ボタンの表示切替は、板順のときだけ表示します。Haiagaru設定で「上部のタイトル横」「︙メニュー」を選べます。初期は上部表示です。板見出し本文を押して板へ移動する操作も使えます。
- ★・独自ラベルの開閉は、保存済みの一覧から表示する行だけを切り替えます。開閉ごとの全体ソートや他画面の作り直しを省きました。
- 並び替え中も、長押し開始・終了時の全体ソート、移動中の見出し探索、描画ごとの同じ行情報の取得を減らしました。
- Haiagaru独自のラベル背景色・枠線色変更を削除し、ChMate標準の描画に統一しました。全板検索の結果に独自ラベルが混ざる処理も修正しました。

#### タブ・メモ・操作の追加

- タブレット表示のスレタブに「グループ化（実験的）」を追加しました。グループ管理は初期OFF、グループ化ボタンの表示は初期ONです。設定の保存・バックアップ・更新履歴からの切替に対応します。
- メモ画面のタブ内表示を追加しました。メモのツールバーアイコンは他の追加アイコンと同じカスタマイズ設定を使えます。
- ChMateのジェスチャー設定に「長押しコピー ON／OFF」を追加しました。ツールバーと共通の本文範囲選択モードを、操作するたびに切り替えます。初期は未割り当てです。Haiagaru設定・更新履歴からも切り替えられます。
- 242の画像ビューア下部にある「共有・保存・回転」を隠すオプションを追加しました。初期OFFです。

#### 投稿画面と投稿後の更新

- 設定名を「投稿後すぐ元の画面に戻る」に統一し、「実験的」と説明内の初期値表記を削除しました。
- 送信中に鉛筆をもう一度押した場合は、処理中の投稿画面を再表示します。Cookie確認や送信エラーの操作へ戻れるようにしました。
- 投稿成功後の更新は、実行中の更新をキャンセルしないように、191・226・242それぞれの状態を確認して開始します。242の別の投稿成功経路にも対応しました。
- 投稿エラーをスレ画面へ表示し、入力を保持した投稿画面へ戻れるようにしました。インラインエラーでも投稿画面を復帰します。

#### 新着通知・意図しない更新

- 「このスレの新着通知」を停止・解除したスレが、投稿後に自動で監視へ戻る問題を修正しました。明示的に再開するまで停止を保持します。
- 停止後に遅れて届く標準返信通知も、停止したスレだけを対象に抑制します。
- Haiagaruの通知確認から、未表示スレをまとめてChMateの本文へ取り込む処理を削除しました。通知を開いたときは、その通知の対象スレだけを取り込みます。新着通知の確認処理は継続します。
- 「更新対象」の追加取得を、ChMateの自動巡回開始に連動させないよう変更しました。表示中の板・スレで更新操作を行った場合に追加取得します。
- 非表示・非アクティブのスレ画面に対する再読込を抑制しました。

#### スクロール位置・削除・NG

- フィルター解除時に、抽出前の表示位置へ戻す処理を改善しました。
- カードの高さ変更に対する位置保持と、新着レス追加に対するChMate標準の位置移動を分けました。レス数が変わった場合は古い固定位置を解除します。
- スレを開いた直後の一時的な先頭・末尾をカード処理で固定せず、「ここまで読んだ」の位置調整を優先させました。
- HOMEの★一覧で削除したスレが更新まで残る問題を修正しました。未読・履歴などの表示にも削除を反映し、別板の同じスレ番号は保持します。
- 191の削除後更新は、ChMate本体の削除処理が戻ってから一覧へ反映します。削除途中の位置情報と追加更新が競合する処理を避けました。
- 242の「全スレで赤いIDのレスを自動であぼーん表示にする」が、標準NGの判定表が空でも適用されるよう修正しました。191・226と同じ投稿数・除外IDの条件を使います。

#### バックアップ・過去ログ・検索画面

- ローカルバックアップの設定保存に、外部板の使用チェックと板ごとの有効状態を追加しました。OFFも保存・上書き復元します。実行中のポートやCookieを、この設定データとして移しません。
- 外部板が明示的に無効な状態では、未保存のサイト設定を補う際に自動で有効へ戻さないよう修正しました。外部板のチェック状態は、新しく作成するバックアップから保存対象になります。
- 5ch過去ログの日時に数値がそのまま表示される場合、取得元のUNIX時刻を日本時間の日時へ変換します。
- アプリ内の5chスレタイ検索では、検索ページの広告枠を追加で非表示にしました。ページ読み込み直後とWebViewの旧リクエスト経路でも広告リソースを遮断します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.51.0 (2026-11-23)

### 追加機能

- HOMEの並び替え中、ピンをスレタイトルの右端に組み込みました。スクロールや並び替えで行と一緒に動き、タップで固定・解除できます。

- HOMEの一覧上でスレやラベルを並び替えられます。お気に入り板をまたぐラベル移動と、ラベルや所属スレを残したまま並び順を戻す操作に対応しました。並び替え中の通常の長押しメニューは抑止します。

- 「HOMEの★・ラベル見出しをタップして開閉」は初期オンです。Haiagaru設定と更新履歴から切り替えられます。

- 1.50.2からの更新後は「投稿後すぐ元の画面に戻る（実験的）」を一度オフにします。その後、手動でオンにした設定は保持します。Cookie確認が必要な場合は投稿画面を復帰させてから確認を表示します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.50.4 (2026-11-23)

### 修正

- 「投稿後すぐ元の画面に戻る（実験的）」は初期オフです。更新後の初回起動時は、以前オンにしていた場合も一度オフになります。手動で再度オンにした設定は保持します。

- Cookie確認が必要な場合は投稿画面を再表示し、画面の復帰後に標準ダイアログを開きます。投稿成功後に古いエラー処理が投稿画面を再表示することを防ぎます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.50.3 (2026-11-23)

### 修正

- 「投稿後すぐ元の画面に戻る（実験的）」は初期オフです。この更新後の初回起動時は、以前オンにしていた場合も一度オフになります。設定から再びオンにすると、その選択を保持します。

- Cookie確認が必要な場合は投稿画面を再表示し、画面が復帰してからChMateの確認ダイアログを開きます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.50.2 (2026-11-22)

### 修正

エッヂへの投稿成功後、送信した本文が投稿欄と一致する場合に消去します。「投稿後すぐ元の画面に戻る」のON／OFF両方に適用し、送信中に書き換えた本文は保持します。191／226／242共通の成功通知処理を使用します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.50.1 (2026-11-22)

### 修正

必死チェッカー・Kyodemo・エッヂ過去ログの上部とツールバーを選択中の配色に統一します。レス／作成したスレの切替を上部へ表示し、コピー欄とグラフの配色を補正します。

Java／Kotlinコンパイル成功。共通ビューア配色の追加修正後の実機画面は未確認です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.50.0 (2026-11-22)

### 修正

- エキスパート設定の表示を即時更新

- ふたば img のスレ一覧にタイトルを表示

- 通常カタログと「多順」でタイトルの表示文字数を100文字に指定し、100レスを超えるスレでも長いタイトルを表示します。スレごとの追加取得は発生しません。
- 隔離版242の実機で、100レス超の75件中50件に8文字を超えるタイトルが含まれることを確認しました。

設定リンクと検索結果の長押しで一覧の該当項目までスクロールし青点滅します。設定本体と説明文の重なりを修正し、背景送信設定を投稿カテゴリへ移します。Kyodemoの配色を揃え、結果切替を上部ツールバーに統合します。

投稿成功後の更新は先行する取得の完了を待ちます。XIG05 Android 15の隔離191で最終APKの導入・署名・ハッシュ・起動を確認しました。今回の表示操作と投稿後更新の通し確認、226／242の最終実機確認は未実施です。


### 追加機能

- Haiagaru 1.50 正式リリース

背景送信後の元スレ更新とCookie確認画面への復帰を補い、板のスレ一覧にレス数で絞る設定を追加します。起動・履歴・Cookieなどの最適化に説明を付け、今回追加した9項目を初期ONにします。

全板スレ検索とHOMEの重複、エッヂ過去ログのKyodemo配色、5ch対策サイトのアプリ内表示、リンクカード更新時の位置保持を修正します。画像検出ZIPのファイル選択を改善します。

191／226／242の候補APKを生成し、191はAndroid 15実機に導入して起動を確認しました。日本語フォルダに置いた画像検出ZIPのCLI適用を確認しました。Morphe実機のファイル選択と背景送信の実投稿は未確認です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.50.0-dev.1 (2026-11-22)

### 追加機能

背景送信後の元スレ更新とCookie確認画面への復帰を補い、板のスレ一覧にレス数で絞る設定を追加します。起動・履歴・Cookieなどの最適化に説明を付け、今回追加した9項目を初期ONにします。

全板スレ検索とHOMEの重複、エッヂ過去ログのKyodemo配色、5ch対策サイトのアプリ内表示、リンクカード更新時の位置保持を修正します。画像検出ZIPのファイル選択を改善します。

191／226／242の候補APKを生成し、191はAndroid 15実機に導入して起動を確認しました。日本語フォルダに置いた画像検出ZIPのCLI適用を確認しました。Morphe実機のファイル選択と背景送信の実投稿は未確認です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.49.2-dev.3 (2026-11-22)

### 修正

- ふたば img のスレ一覧にタイトルを表示


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.49.2-dev.2 (2026-11-22)

### 修正

- エキスパート設定の表示を即時更新


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.49.2-dev.1 (2026-11-22)

### 修正

- 通常カタログと「多順」でタイトルの表示文字数を100文字に指定し、100レスを超えるスレでも長いタイトルを表示します。スレごとの追加取得は発生しません。
- 隔離版242の実機で、100レス超の75件中50件に8文字を超えるタイトルが含まれることを確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.49.1 (2026-11-21)

### 修正

- スレ一覧画像表示に「スレ一覧に表示を最速にする（アクセス制限がかかる可能性があります）」を追加。初期値はOFF。
- ON時は現在表示中の行の画像取得を先に処理し、画像取得後の一覧更新待ちを500msから50msに短縮。
- サイト別のレート制限、HTTP 429後の待機、取得サイズ上限、Image NG判定は維持。
- ふたば img／may のスレ一覧に公式「多順」の結果を統合し、100レスを超えるスレを表示。
- ふたば img／may の外部URLコピーとブラウザー起動を公式URLへ統一。
- 自レス返信通知の日本語文字化けを修正。
- あにまんのハート状態と既存件数を保存・表示。

- ふたば img／may は公式の通常カタログに加え「多順」を取得します。重複を除き、100レスを超えるスレも一覧に表示します。
- 外部板のURLコピーとブラウザー起動で元サイトのURLを使います。ふたば img／may の旧ミラーURLとアプリ内部用URLも公式の板・スレURLに変換します。
- 自分のレスへの返信通知で、日本語の本文が文字化けする場合を修正しました。返信のNG通知抑制をオフにしていても復号した本文を表示します。
- あにまんのハートを押した状態を保存し、既存のハート数を表示します。反映後は「❤」と最新の件数に更新し、同じレスの重複送信を防ぎます。

### 1.49.0 の更新内容（再掲）

#### 個人NG・共有NG

- 個人NGでは私用領域を含む正規表現を登録できます。この条件を起動時に削除する処理を廃止しました。
- 私用領域の範囲を指定する正規表現は共有NGで除外します。個人NGワードの6文字制限撤廃と、共有NGの既存の5文字基準も維持します。

- 個人のNGワードは1文字から登録できます。共有NGに送るワードは引き続き空白を除いて5文字以上で、英字だけの条件は対象外です。

#### 追加機能

- ふたば img／may は公式投稿フォームを専用ポップアップで開き、投稿成功時に閉じます。広告を除き、フォーム全体が収まる初期倍率と大きな操作ボタンに対応しました。「公式投稿ページを開く」「専用ビューアを直接開く」は初期オンです。追加掲示板の画像添付にファイル名と板別の削除キーを追加しました。
- GigaFile（ギガファイル）便のアップロード、ダウンロード、送信履歴、削除キーに対応しました。投稿画面のファイルボタンは初期オフで、リンクを開く方法を選べます。
- クラッシュログの保存をメインパッチに統合しました。クラッシュ・ANRログの送信は設定で同意した場合に有効になります。
- Kyodemoビューのツールバー色を変更でき、エッヂではスレを立てた投稿だけを表示できます。フィルターの状態管理とメモの表示を改善しました。
- あにまんのハート・自分のレスの削除に対応し、操作の失敗理由を区別して表示します。ハートボタンは設定で切り替えられます。外部板からコピー・ブラウザーで開く際に元のURLを使用します。
- レスツリー表示中に投稿画面を開く処理と、X投稿の省略判定・引用ポスト表示・リンク操作を修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.49.0 (2026-11-21)

### 修正

- 個人NGでは私用領域を含む正規表現を登録できます。この条件を起動時に削除する処理を廃止しました。
- 私用領域の範囲を指定する正規表現は共有NGで除外します。個人NGワードの6文字制限撤廃と、共有NGの既存の5文字基準も維持します。

- 個人のNGワードは1文字から登録できます。共有NGに送るワードは引き続き空白を除いて5文字以上で、英字だけの条件は対象外です。


### 追加機能

- ふたば img／may は公式投稿フォームを専用ポップアップで開き、投稿成功時に閉じます。広告を除き、フォーム全体が収まる初期倍率と大きな操作ボタンに対応しました。「公式投稿ページを開く」「専用ビューアを直接開く」は初期オンです。追加掲示板の画像添付にファイル名と板別の削除キーを追加しました。
- GigaFile（ギガファイル）便のアップロード、ダウンロード、送信履歴、削除キーに対応しました。投稿画面のファイルボタンは初期オフで、リンクを開く方法を選べます。
- クラッシュログの保存をメインパッチに統合しました。クラッシュ・ANRログの送信は設定で同意した場合に有効になります。
- Kyodemoビューのツールバー色を変更でき、エッヂではスレを立てた投稿だけを表示できます。フィルターの状態管理とメモの表示を改善しました。
- あにまんのハート・自分のレスの削除に対応し、操作の失敗理由を区別して表示します。ハートボタンは設定で切り替えられます。外部板からコピー・ブラウザーで開く際に元のURLを使用します。
- レスツリー表示中に投稿画面を開く処理と、X投稿の省略判定・引用ポスト表示・リンク操作を修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.48.1 (2026-11-21)

### 修正

- 「取得済みのスレから検索」で、同じスレのアーカイブに連番付きのDATがあっても、元のスレ番号を使って読み取れる最新の保存分を検索します。
- HOMEのスレ長押しからアーカイブした後、対象スレを一覧から除きます。
- 自分のレスに返信が付いたときの更新を軽くしました。通常は新しい返信候補だけを通知用のNG判定にかけます。連鎖NGなど履歴が必要な設定にも対応します。
- ChMate 191／226／242の検証用APKで、アーカイブの読み取り・HOMEの表示更新・返信通知候補の処理をFridaで確認しました。実際の板での通知表示と検索・長押しメニューの通し操作は未確認です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.48.0 (2026-11-21)

### 追加機能

- スレタイトル長押しとHOME・スレ一覧から、独自スレ名の編集と別名表示を削除しました。キーワード表示名フックと設定は維持します。
- 191／226／242で、透明NGをスレ更新直後の新着件数から除く処理を共通化しました。
- 閲覧履歴の削除反映、X添付URLのプレビュー、読書位置、追加フィルター、エッヂ検索など、検証済みの保留修正をまとめました。
- 3版ビルドとFrida確認を実施しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

👑 Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.47.0 (2026-11-20)

### 修正

返信通知DATの文字コードを日本語本文の復号品質から選び、UTF-8・MS932・EUC-JPでの文字化けを抑えます。

日本語の直後にあるURLも抽出し、リンクカード候補にします。

HOMEの『キーワードの表示名を設定』をメニュー操作から開けるようにし、Haiagaru設定のカテゴリ見出しをテーマ色に統一します。

191の閲覧履歴を削除した直後、ライブ表示リストから対象行を除いて一覧を更新します。


### 追加機能

既読スレを開く際に「ここまで読んだ」行を上端へ整列し、リンクカードや画像の非同期更新後も表示位置を保持します。ユーザー操作とフィルター移動を優先します。

共有NGの初回確認をなくし、受信設定と個人NG送信の同意を分離します。送信時に最新の板一覧から既存NGの対象板を再解決し、板不明の条件を全板へ広げず共有側から削除します。

共有NGの一致レスは通常「あぼーん」表示を初期値にし、透明あぼーんへ切り替えられるようにします。Fridaで191・226・242の表示切替と既読位置を確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

👑 Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0 (2026-11-19)

### 修正

- resolve plugin artifacts from Maven Central

- cache optional image moderation assets

下部フィルターの透過を初期OFFへ変更。表示処理・設定画面・設定プロファイルの既定値を統一し、保存済みの選択は維持します。

- preserve thread delete arguments during NG cleanup

- prevent archive crash and heavy default DAT refresh

Reject private-use Unicode regex ranges across native ID, name, and word registrations, enforce six code points for new NG words, and migrate unsafe stored patterns. Keep existing shorter words and short IDs/names intact. Route Eddi archive links through ChMate and constrain tablet bottom filters to the response pane.

更新後の初回起動時に、保存済みの下部フィルター透過も一度だけOFFへ移行します。移行後に利用者がONに戻した選択は維持します。

- 191の複数画像で戻るジェスチャーが効かない問題を修正。画像切り替え設定OFFでも戻る判定を受け取ります。
- お気に入り・履歴一覧の重複変換と並び替え、不要な全レス本文解析を削減。表示されていないフィルターの遅延件数集計を抑止し、起動済みの設定再読込も削減。
- 過去ログ検索の設定と結果へ区切り線を追加（従来/元サイト表示）。
- 「選んだ投稿から共有NGを報告」を設定画面から削除。送信待ちがある場合は本送信で送信元登録と受領確認を行い、事前登録失敗による停止を回避。受領確認までキューを保持。
- Mi Note 10 Android11で画像操作191=25/226=18/242=18項目成功、共有NG判定11309項目成功。OPPO Android16での速度改善・実共有NG送信は未確認です。

👑 Kitadai 氏の多大なご支援に感謝申し上げます。

226の全レス画像移動で旧インデックス読み取りを呼び一覧収集に失敗する問題を修正。自分フィルターと同じlive indexのb(int,int)を使用し、非表示/NGフラグの除外は維持します。実機の合成インデックスで読み取りを確認。

Default thread overflow search to on while preserving saved choices. Persist native response ordering immediately in 191/226/242. Decode valid UTF-8 notification DAT before board legacy encodings and preserve the original history title on optional metadata OOM. Local build, three APK applications, signing and DEX checks passed. Real external thread comparison was not run.

- use fallback mirror for ONNX runtime

- 履歴削除時にThreadScopedNgへのアクセスでクラッシュする問題を修正（191／226／242共通）。
- 191の閲覧履歴をジェスチャー削除した際、保持した一覧コピーから復元される問題を修正。
- 226の「自分」フィルターを最新の投稿情報から判定するよう修正。
- Haiagaru設定の最上部にパッチバージョンを表示。
- 3版のビルド・署名・DEXフック・隔離アプリ起動、242の設定版表示を確認。Android15報告端末での削除、実履歴削除と226実投稿抽出は未確認。追加実機確認は利用者指示で省略。

👑 Kitadai 氏の多大なご支援に感謝申し上げます。


### 追加機能

- add Haiagaru options and fixes

- count emoji units and cap livegalileo lines

- 起動時の重複初期化・設定読み込み最適化は機能ごと削除しました。フィルター全体の最適化はフィルター設定へ移し、初期状態をOFFにしました。位置スナップショットはエキスパート設定で個別に切り替えられます。
- 件数表示がONのとき、抽出後に件数を集計します。下部フィルターの件数表示と、3ボタンナビゲーションでツールバーに隠れない配置を調整しました。191のマップ・レーダー表示ではスクロールバーのドラッグ操作を修正しました。
- 191の「取得済みスレから検索」に、端末へ取り込んだエッヂ過去ログを検索結果として追加します。過去ログ専用ビューア1を新規導入時の標準にし、ビューアの起動に失敗した場合は元サイト表示へ切り替えます。
- 共有NGに一致したレスを透過表示で隠し、連鎖あぼーんと区別します。背景更新のNG登録処理からスレ別NGの確認UIを呼び出さないようにしました。
- 191の過去ログ起動時に起こる拡張クラスのアクセスエラーを避けるため、フッククラスを難読化後も保持します。履歴ポップアップの選択タブと、全レス画像ビューアのスワイプ操作も修正しました。

Exclude reply handles from X truncation checks, restore rich URL cards inside X previews, and add an opt-in 242 new-arrival count that excludes transparent NG replies. Add ChMate and Haiagaru versions to crash and ANR logs while preserving the existing Version field.

おすすめプリセット利用中の既存環境でも、レスからのID・NGName・NGワード登録をChMate標準動作に戻します。記者IDのNGThreadをスレ一覧に反映し、登録後の保存確認を追加します。

ワッチョイ全文コピーの括弧除去を任意化し、括弧付きの上下4桁コピーと正規表現追加を修正します。上4桁はaabb-、下4桁は-XXXXでコピーできます。スレタイ長押しから記者IDもコピーできます。

Twitter投稿のmediaDetailsを全件処理し、16件の固定上限をなくしました。191／226／242の隔離版で64枚の合成メディアをFrida検証しています。実際のX投稿が返す応答内容は未確認です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

👑 Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.11 (2026-11-19)

### 追加機能

Twitter投稿のmediaDetailsを全件処理し、16件の固定上限をなくしました。191／226／242の隔離版で64枚の合成メディアをFrida検証しています。実際のX投稿が返す応答内容は未確認です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

👑 Kitadai 様
- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様
- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.10 (2026-11-19)

### 追加機能

Exclude reply handles from X truncation checks, restore rich URL cards inside X previews, and add an opt-in 242 new-arrival count that excludes transparent NG replies. Add ChMate and Haiagaru versions to crash and ANR logs while preserving the existing Version field.


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.9 (2026-11-19)

### 修正

Reject private-use Unicode regex ranges across native ID, name, and word registrations, enforce six code points for new NG words, and migrate unsafe stored patterns. Keep existing shorter words and short IDs/names intact. Route Eddi archive links through ChMate and constrain tablet bottom filters to the response pane.


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.8 (2026-11-19)

### 追加機能

- count emoji units and cap livegalileo lines


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.7 (2026-11-19)

### 修正

- prevent archive crash and heavy default DAT refresh


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.6 (2026-11-18)

### 修正

- resolve plugin artifacts from Maven Central


### 追加機能

- 起動時の重複初期化・設定読み込み最適化は機能ごと削除しました。フィルター全体の最適化はフィルター設定へ移し、初期状態をOFFにしました。位置スナップショットはエキスパート設定で個別に切り替えられます。
- 件数表示がONのとき、抽出後に件数を集計します。下部フィルターの件数表示と、3ボタンナビゲーションでツールバーに隠れない配置を調整しました。191のマップ・レーダー表示ではスクロールバーのドラッグ操作を修正しました。
- 191の「取得済みスレから検索」に、端末へ取り込んだエッヂ過去ログを検索結果として追加します。過去ログ専用ビューア1を新規導入時の標準にし、ビューアの起動に失敗した場合は元サイト表示へ切り替えます。
- 共有NGに一致したレスを透過表示で隠し、連鎖あぼーんと区別します。背景更新のNG登録処理からスレ別NGの確認UIを呼び出さないようにしました。
- 191の過去ログ起動時に起こる拡張クラスのアクセスエラーを避けるため、フッククラスを難読化後も保持します。履歴ポップアップの選択タブと、全レス画像ビューアのスワイプ操作も修正しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.5 (2026-11-18)

### 修正

下部フィルターの透過を初期OFFへ変更。表示処理・設定画面・設定プロファイルの既定値を統一し、保存済みの選択は維持します。

更新後の初回起動時に、保存済みの下部フィルター透過も一度だけOFFへ移行します。移行後に利用者がONに戻した選択は維持します。

226の全レス画像移動で旧インデックス読み取りを呼び一覧収集に失敗する問題を修正。自分フィルターと同じlive indexのb(int,int)を使用し、非表示/NGフラグの除外は維持します。実機の合成インデックスで読み取りを確認。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.4 (2026-11-18)

### 修正

- 191の複数画像で戻るジェスチャーが効かない問題を修正。画像切り替え設定OFFでも戻る判定を受け取ります。
- お気に入り・履歴一覧の重複変換と並び替え、不要な全レス本文解析を削減。表示されていないフィルターの遅延件数集計を抑止し、起動済みの設定再読込も削減。
- 過去ログ検索の設定と結果へ区切り線を追加（従来/元サイト表示）。
- 「選んだ投稿から共有NGを報告」を設定画面から削除。送信待ちがある場合は本送信で送信元登録と受領確認を行い、事前登録失敗による停止を回避。受領確認までキューを保持。
- Mi Note 10 Android11で画像操作191=25/226=18/242=18項目成功、共有NG判定11309項目成功。OPPO Android16での速度改善・実共有NG送信は未確認です。

👑 Kitadai 氏の多大なご支援に感謝申し上げます。

Default thread overflow search to on while preserving saved choices. Persist native response ordering immediately in 191/226/242. Decode valid UTF-8 notification DAT before board legacy encodings and preserve the original history title on optional metadata OOM. Local build, three APK applications, signing and DEX checks passed. Real external thread comparison was not run.


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.3 (2026-11-18)

### 修正

- 履歴削除時にThreadScopedNgへのアクセスでクラッシュする問題を修正（191／226／242共通）。
- 191の閲覧履歴をジェスチャー削除した際、保持した一覧コピーから復元される問題を修正。
- 226の「自分」フィルターを最新の投稿情報から判定するよう修正。
- Haiagaru設定の最上部にパッチバージョンを表示。
- 3版のビルド・署名・DEXフック・隔離アプリ起動、242の設定版表示を確認。Android15報告端末での削除、実履歴削除と226実投稿抽出は未確認。追加実機確認は利用者指示で省略。

👑 Kitadai 氏の多大なご支援に感謝申し上げます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.2 (2026-11-18)

### 修正

- preserve thread delete arguments during NG cleanup


### 追加機能

おすすめプリセット利用中の既存環境でも、レスからのID・NGName・NGワード登録をChMate標準動作に戻します。記者IDのNGThreadをスレ一覧に反映し、登録後の保存確認を追加します。

ワッチョイ全文コピーの括弧除去を任意化し、括弧付きの上下4桁コピーと正規表現追加を修正します。上4桁はaabb-、下4桁は-XXXXでコピーできます。スレタイ長押しから記者IDもコピーできます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.46.0-dev.1 (2026-11-17)

### 修正

- cache optional image moderation assets

- use fallback mirror for ONNX runtime


### 追加機能

- add Haiagaru options and fixes


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.45.0 (2026-11-17)

### 追加機能

- 板ごとの投稿上限を取得し、新規スレのスレタイ・本文・行数の使用量と残量を表示。超過部分は赤色で表示します。
- Haiagaru設定で上限表示と赤色表示をON／OFFできます（初期ON）。入力内容は保持し、カウンター長押しで板設定を再取得できます。バイト制限はChMateの送信処理に合わせて判定し、公開されていない上限は「上限未取得」と表示します。
- 前回未公開のリンクカード位置補正も同梱。カード・画像の遅延読込後に「ここまで読んだ」「おわり」や末尾位置を保持し、3ボタンナビゲーションの表示領域にも対応します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.44.1 (2026-11-17)

### 修正

リンクカード・Xプレビュー・GIF・サムネイルの読み込み後に表示位置がずれ、「ここまで読んだ」「おわり」が中途半端な位置になったり、カードのあるレスへ寄ったりする問題を修正します。

非同期表示の位置補正を1つにまとめ、途中は見えている行と位置、末尾は最後の行の下端を保持します。表示開始直後と末尾を補正対象から除外していた条件を修正し、本文・画像の段階的な読み込みでも最初の位置を使います。起動時の読み位置復元が完了したらカード用の補正へ引き継ぎ、古い位置との競合を防ぎます。

3ボタンナビゲーションを含む実ウィンドウの表示領域から下端を計算し、設定済みの下余白を二重に差し引きません。画面より長いカードも末尾を維持します。補正中の次レイアウト待ちではずれた途中フレームを描画せず、タッチ操作・レス移動・フィルター変更は補正より優先します。既存の設定ON/OFFを維持します。

Mi Note 10 Android 11の3ボタン表示・隔離191／226／242で、実ListViewと242の実RecyclerViewを検証しています。遅延表示は模擬の寸法変更を本番のカード表示・サムネイル通知経路へ入力し、下余白0／96px、未読境界、末尾、長いカード、複数更新、描画フレーム、操作優先、復元処理からの引き継ぎを確認します。通信状況ごとの全URLのカード表示を再現した検証ではありません。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.44.0 (2026-11-17)

### 追加機能

画像NG設定を開いた際に旧アプリ内保存先に残る登録画像を自動復元します。URL登録画像も対象で、重複と設定画面から削除済みの画像を除外し、元画像を保持します。移行案内は初回だけ表示し、2回目以降も自動照合します。保存データ自体がない画像のURL再取得は行いません。

ふたば・あにまん等の勢い順を修正。191／226の通常一覧の主sortへの適用漏れを修正し、全対応版で通常一覧とフィルター側の両方を必須検証します。画面外のスレも作成日時取得の対象にし、比較中の日時・時計を固定して総レス数から計算します。日時未取得は0相当、取得後の再ソートで反映します。

投稿者強調を登録する際にIDは24時間、ﾜｯﾁｮｲは1週間の自動削除を選べます。初期は期限なしで、既存の期限なし登録を維持します。期限切れは起動時と期限到来時に自動削除します。

専用動画ビューアの横画面没入表示を修正し、画面回転後のUIリソースの向きを更新します。X投稿は取得データの省略と全文未取得の可能性を表示し、展開設定の矢印を閉じた状態は下向き、展開後は上向き、画面遷移は右向きに分けます。

Mi Note 10 Android 11の隔離191／226／242で、主sort／フィルターのフック・元命令・レジスター、勢い各13項目、本文・画像経路649／655／652項目を検証。画像復元は模擬画像と文書Provider、外部板は模擬通信で確認しています。利用者の端末に残る画像の探索は指示により終了し、元データの消失から復元できたとは扱いません。実サイト上の全スレの順序比較は未実施です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.43.0 (2026-11-16)

### 追加機能

レス長押しツールバーに「メモ」を追加。対象レスに紐づくメモの作成・表示・編集・削除、一覧・検索、自由メモの作成、元レスを開く操作に対応します。ボタンは1つに統合し、ツールバーの並び替え・個別表示ON/OFFに対応。HOMEの3点メニューとツールバー編集候補、ChMateジェスチャー設定からも一覧・検索を開けます。ジェスチャーは初期未割当です。

メモ画面は右上の作成／保存、本文への入力フォーカス、未保存変更の確認を備えます。タイトル・本文・元レス抜粋を検索でき、表示をOFFにしてもメモは保持します。メモ本文は端末内保存で、共有設定ファイルやMEGA個別同期には含めません。

画像切り替え設定を「Haiagaruの画像切り替え設定を使う」のトグルへ変更。OFFでは画像切り替えを禁止せず、方向指定を適用しないChMate標準の操作へ戻します。以前の無効化設定も標準操作への委譲として扱います。

動画専用ビューアを使わない場合、imgpile動画を一時取得して読み取り専用content URIで外部プレイヤーに渡せるようにしました。メディア設定でON/OFFでき、上限128MiB・60秒、キャンセル／再試行に対応。一時取得した動画を再利用してサムネイルを生成し、スレ・一覧の表示を更新します。確認ページが返る接続条件では取得できない場合があります。Mi ビデオの実画面での連続再生完了は未確認です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.42.0 (2026-11-16)

### 追加機能

Haiagaru設定の一番下に「サポート板」「ChMate用Morpheパッチ『Haiagaru』」とクリック可能なURLを追加。

ふたば・あにまんなど外部板の勢い順がレス数順に偏る問題を修正。実際の作成日時から計算し、比較中は日時と時刻を固定する。作成日時が未取得のスレは0相当とし、取得後の再ソート・一覧更新で反映する。

3点メニューの検索（初期OFF）とレス複数選択（初期ON）、キーワード表示名設定メニュー（初期OFF）、HOME並び替え・固定と取得済み検索操作欄（初期ON）を設定で切替可能にする。

専用ビューアを含む画像切り替えの方向指定と戻る操作の競合を修正し、画像切り替えジェスチャーの完全OFFを追加。検索用文字列とHOME並び順を再利用し、入力中のアクセシビリティ全走査を廃止する。

動画サムネイルのリダイレクトと代表フレーム取得を改善し、確認ページを動画解析失敗と区別。報告されたimgpile動画はAndroid 11の242版で専用ビューアあり・なしの両方で生成成功。通信条件によって確認ページが返る場合は残る。実お気に入りデータでの入力速度は未計測。226の既報フィルター問題は今回の修正対象外。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.41.2 (2026-11-16)

### 修正

- 設定名「chtoio」を「5ch.netのリンクを5ch.ioに変換」に変更しました。保存済みの値と旧名の設定リンクを引き継ぎます。
- 最低限構成の「おすすめプリセット」「広告削除だけのプリセット」の両方で、5ch.netから5ch.ioへの変換をONにします。以前OFFにしていてもプリセット適用時に有効になります。説明・README・設定ガイドも更新しました。
- サムネイル取得後の位置補正では、再レイアウトが終わるまで補正途中のフレームを描画しないようにしました。メディア補正と191の起動時補正、Xプレビューの補正が重なって動くことを避けます。

226のスレ内フィルターを変更できないとの報告は、今回の端末テストでは原因を特定できていません。修正済みとは扱っていません。

確認範囲：Mi Note 10（Android 11）の隔離191・226・242で、プリセットと模擬サムネイル更新の位置補正を各25項目、ネイティブサムネイルを110／110／106項目確認しました。新規クラッシュログはありません。位置補正は行の高さ変更によるテストで、報告された実メディア・端末の全条件を再現したものではありません。

1.41.1は公開CIのAPK梱包で失敗し、GitHub Releaseと配布物が作成されませんでした。既存の公開workflowから今回の正式版に上記修正を含めて公開します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.41.1 (2026-11-16)

### 修正

- 設定名「chtoio」を「5ch.netのリンクを5ch.ioに変換」に変更しました。保存済みの値と旧名の設定リンクを引き継ぎます。
- 最低限構成の「おすすめプリセット」「広告削除だけのプリセット」の両方で、5ch.netから5ch.ioへの変換をONにします。以前OFFにしていてもプリセット適用時に有効になります。説明・README・設定ガイドも更新しました。
- サムネイル取得後の位置補正では、再レイアウトが終わるまで補正途中のフレームを描画しないようにしました。メディア補正と191の起動時補正、Xプレビューの補正が重なって動くことを避けます。

226のスレ内フィルターを変更できないとの報告は、今回の端末テストでは原因を特定できていません。修正済みとは扱っていません。

確認範囲：Mi Note 10（Android 11）の隔離191・226・242で、プリセットと模擬サムネイル更新の位置補正を各25項目、ネイティブサムネイルを110／110／106項目確認しました。新規クラッシュログはありません。位置補正は行の高さ変更によるテストで、報告された実メディア・端末の全条件を再現したものではありません。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.41.0 (2026-11-15)

### 追加機能

- レス長押しのツールバー設定に「選択（レス複数選択）」を追加しました。初期値はOFFです。スレ画面ツールバーにも追加できます。
- 「自動NGの除外IDに追加」の初期値をOFFにしました。
- キーワードに短い表示名を付けられるようにしました。HOMEの︙または「Haiagaru設定 → スレッド → キーワードの表示名を設定」から登録できます。「|」「,」「"」も使用できます。
- スレタイトル長押しに「スレの名前を変更」を追加しました。HOME・スレ一覧で使うローカルの表示名です。「スレッド → スレタイトル長押しの追加項目」で表示を切り替えられます（初期ON）。
- 表示名は空欄または「元の表示に戻す」で解除できます。変更後は一覧を更新して反映します。元の検索条件でスレを抽出し、表示には登録した名前を使います。
- キーワードとスレの表示名をローカル／MEGAバックアップの「設定」に含めました。
- Haiagaru内の更新履歴から、スレ名変更メニューのON／OFFとキーワードの表示名設定を開けます。
- 以前に元URLのまま登録したふたばimg／mayについて、板情報・subject・本文・スレを開くURLを取得処理へ接続しました。板クリック時の名前と、一覧画像の板判定も修正しました。
- ふたばの一覧画像は、サイトが用意する小さいサムネイルを使います。報告された先頭画像は約3.7MBで従来の3MiB上限に該当していました。img／may以外のふたば板にも適用し、画像を開くときは元画像のURLを使います。
- 5chなどでも、1レス目の本文に直接書かれた画像URLを一覧画像の候補に含めます。HTTP画像URLはHTTPSへ変換して取得します。
- READMEと設定・画像取得のガイドを更新しました。

実機確認はMi Note 10（Android 11）の191・226・242で実施。ふたばの取得経路は通信の模擬応答で検証し、報告された実ページのHTMLでも元画像とサムネイルの対応を確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.40.0 (2026-11-15)

### 追加機能

- 191・226・242で、レス複数選択中にスクロールしても選択を保持します。選択バーの「スレ内検索」では、検索結果からレスを追加・解除できます。
- ChMateのスレ画面ツールバーに「選択（レス複数選択）」を追加できます。
- 設定スイッチはタップ直後に確定した状態を表示し、共通設定画面とダイアログの右端に揃えます。
- 「画像・動画」の「セーフティ」にImage NG、登録画像のあぼーん、常時モザイクの設定をまとめました。
- 広告削除だけのプリセットは、どちらの入口でも同じ構成を適用します。URL動画・GIFの自動取得、追加機能の設定、Haiagaruの追加ツールバーボタンをオフにします。おすすめプリセットは記者ID・専用ビューアー・過去ログなどを有効にします。
- 画像判定、191用Image NG修正、画像取得専用VPNを、別名の haiagaru-image-moderation-vpn.zip に収録しました。Morpheで画像判定とVPNの両方を選んで同じZIPを指定します。専用ZIPも引き続き使用できます。
- 「このレスでだけアップロード先を変更する」と説明を、書き込み画面から開いた場合にだけ表示します。送信先ダイアログではスイッチを右に揃え、長い文言は折り返します。

- Haiagaru更新履歴の「機能の設定」から、全板検索・画像検出・常時モザイク・戻る操作・添付時の送信先選択・NG返信通知を直接切り替えられます。

### 1.39.0から引き継いだ変更

- HOMEの全板検索をバックグラウンドで実行し、途中結果・完了通知・保存済み検索結果をChMate標準の一覧で開けます。同じキーワードは確認なしに再表示できます。
- スレ画面でレスを複数選択し、一括または個別条件でNG登録できます。コピーと個別／まとめ保存に対応し、選択中はワッチョイ検索を隠します。
- 初回設定にサポート板の案内を追加し、スレタイトル長押しの設定を「スレッド」へ移動しました。おすすめ／広告削除だけのプリセットを選び直せます。
- 191・226は上下、242は左右が画像切り替えジェスチャーの初期値です。専用ビューアーを戻るジェスチャー2回で閉じる設定を追加し、動画サムネイルに伴う再描画では読書位置を補正します。
- ChMate標準の「画像は常にモザイク」に、モノクロと5段階のモザイク強度を追加しました。
- 「Image NGの検出とサムネイル表示」は、本版で「画像・動画 → セーフティ」に移動しました。「スレ一覧画像表示」の関連設定は「スレ一覧・HOME・履歴の表示」にあります。
- 成人向け画像とグロ画像を端末内で別々に検出し、サムネイルをモザイクにできます。スレ一覧への適用も選べます。任意の追加ZIPをMorpheで選択してください。
- スレ一覧でChMate標準のImage NGを使えます。登録画像に一致した場合は、画像だけ非表示、スレを非表示、モザイク、そのまま表示から選べます。
- 設定トップとカテゴリ内で検索できます。検索欄をスリムにし、設定名の長押し選択と設定名・階層のまとめてコピーに対応しました。コピー対象は設定名と階層です。
- 画像取得のレート制限対象サイトと画像を表示しない板の選択を、折りたたみ「画像取得・表示の対象」にまとめました。
- 添付ごとに画像・動画の送信先を選べます（初期OFF）。キャンセルしたファイルは送信せず、通常設定やレス限定の指定は上書きしません。
- アップロード関連のAPI・Web・署名付き送信先・返却URL・ログイン・設定JS・履歴・削除管理から固定ホスト制限を撤廃しました。HTTPS・形式の確認とCookieのURL／ドメイン管理は維持します。
- uguu.seの応答のfilename項目に対応しました。旧版が現在の配信ホストを拒否して送信成功後にエラーになる問題を修正しました。
- 初めて設定を開いた際に定期バックアップを案内し、ローカル／MEGAの設定へ進めます。自動保存・送信には設定先での有効化が必要です。
- 「表示崩れ・お気に入りが見えない場合の診断」で保存件数を確認できます。「スマホ表示に戻す」はタブレット表示・常時2画面・自動折りたたみをOFFにし、お気に入り除外条件を解除します。登録・履歴・並び順を保ったまま、直前の表示設定へ戻せます。
- 191元版のTensorFlow Lite JNIクラッシュ対策として、修正ライブラリ未導入時は標準Image NGの推論を保護停止します。修正ZIPで再び判定を使えます。追加の成人向け・グロ検出とは独立しています。
- カテゴリ検索から戻る際、遅れた一覧描画が無効なカテゴリ番号を参照するクラッシュを修正しました。README・使い方・関連ガイドも更新しました。
- 「NGされたレスの返信通知を無効にする」を追加しました（初期オン）。ChMate標準とHaiagaruの通知候補にNGを反映し、混在通知には通常レスだけを表示します。オフで従来の候補に戻ります。
- ふたばの板一覧に「勢いランキング」を追加しました。標準スレ一覧で開き、img/mayを識別します。元URLを保存し、再起動後も参照できます。
- die-or.workのimg/mayで、先頭2レスを取得して画像付き本文が2レス目にあるスレにも一覧画像を表示します。公式ふたばのHTTP添付URLも修正しました。
- img/mayの板名と登録URLを正規化し、一覧タイトルに(img)/(may)を表示します。
- 成人向け・グロ検出は一括ZIPに加え、モデルZIPとONNX Runtime ZIPを個別に指定できます。

### 確認範囲

SM-S721Q / Haiagaru 1.25.0のお気に入り消失報告は別の利用者からのため、端末DB・原因・救出可否は未確認です。診断の対象は保存件数と表示設定です。実写・イラストによる追加モデルの分類精度、Android 15/17での修正JNI、実アカウントのログイン・実サーバー削除は未検証です。

実機検証はMi Note 10（Android 11）の隔離191・226・242で実施。統合ZIPはCLIで191へ適用し、4 ABIのライブラリとモデルを確認しました。VPN通信の全経路は未検証です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.39.0 (2026-11-15)

### 修正

- close custom image viewers when paging beyond gallery edges

- keep search controls and reader position stable

- scope video immersive mode and block ff5ch browser ads


### 追加機能

- HOMEの全板検索をバックグラウンドで実行し、途中結果・完了通知・保存済み検索結果をChMate標準の一覧で開けます。同じキーワードは確認なしに再表示できます。
- スレ画面でレスを複数選択し、まとめてまたは個別条件でNG登録できます。コピーと、個別／まとめ保存に対応しました。選択中はワッチョイ検索を非表示にします。
- 初回設定にサポート板の案内を追加し、スレタイトル長押しの設定をスレッドへ移動しました。おすすめ／広告削除だけのプリセットを選び直せます。
- 191・226は上下、242は左右を画像ジェスチャーの初期値とし、専用ビューアーを戻るジェスチャー2回で閉じる設定を追加しました。動画サムネイルに伴う再描画では読書位置を補正します。

- ChMate標準の「画像は常にモザイク」に、モノクロの追加と5段階のモザイク強度を追加しました。
- 「Image NGの検出とサムネイル表示」を「NG・ミュート」へ、「スレ一覧画像表示」の関連設定を「スレ一覧・HOME・履歴の表示」へ移動しました。
- 成人向け画像とグロ画像を端末内で別々に検出し、サムネイルをモザイクにできます。スレ一覧への適用も選べます。任意の追加ZIPをMorpheで選択してください。
- スレ一覧でChMate標準のImage NGを使えるようにし、登録画像に一致した場合に画像だけ非表示、スレを非表示、モザイク、そのまま表示から選べるようにしました。

- 設定トップとカテゴリ内で検索できるようにし、検索欄をスリム化しました。設定名の長押し選択と、設定名・階層のまとめてコピーにも対応しました。入力値やAPIキーはコピーしません。
- 画像取得のレート制限対象サイトと画像を表示しない板の選択を、折りたたみ「画像取得・表示の対象」にまとめました。
- 添付ごとに画像・動画の送信先を選ぶ設定を追加しました（初期OFF）。キャンセルしたファイルは送信せず、通常設定やレス限定の送信先は上書きしません。
- アップロード関連のAPI・Web・署名付き送信先・返却URL・ログイン・設定JS・履歴・削除管理から固定ホスト制限を撤廃しました。HTTPS・形式の確認とCookieのURL/ドメイン管理は維持します。
- uguu.seの応答のfilename項目に対応しました。旧版が現在の配信ホストを拒否して送信成功後にエラーになる問題を修正しました。
- 初めて設定を開いた際に定期バックアップを案内し、ローカル／MEGAの設定へ進めます。選ぶだけで自動保存や送信は有効になりません。
- 「表示崩れ・お気に入りが見えない場合の診断」で保存件数を確認できます。「スマホ表示に戻す」はタブレット表示・常時2画面・自動折りたたみをOFFにし、お気に入り除外条件を解除します。登録・履歴・並び順は変更せず、直前の表示設定へ戻せます。データ救出や重複する復元ボタンは追加していません。
- 191元版のTensorFlow Lite JNIクラッシュに対し、修正ライブラリ未導入時は標準Image NGの推論を保護停止します。修正ZIPを選択すると判定を使えます。追加の成人向け・グロ検出とは独立しています。
- カテゴリ検索から戻る際の遅れた一覧描画が無効なカテゴリ番号を参照するクラッシュを修正しました。README・使い方・関連ガイドも更新しました。

検証: Mi Note 10 Android11の隔離191/226/242で設定各56、画像110/110/106、通知NG各6、ふたば各13項目に合格。191は修正JNIの推論と未修正JNIの保護停止を確認。固定ホスト関連の通信・Cookie試験に成功。uguuへ生成69バイトPNGを1回送り、返却ファイルの一致を確認しました。最終検証中の新規クラッシュログはありません。

確認範囲: SM-S721Q / Haiagaru 1.25.0のお気に入り消失報告は別利用者のため、端末DBと原因・救出可否は未確認です。診断は削除済みデータを復元する機能ではありません。実写・イラストによる追加モデルの分類精度、Android15/17での修正JNI、実アカウントのログイン・実サーバー削除は今回未検証です。

- 「NGされたレスの返信通知を無効にする」を追加（初期オン）。ChMate標準とHaiagaruの通知候補へNG登録を反映し、混在通知も通常レスだけを表示します。オフで従来の候補に戻ります。
- ふたばの板一覧に「勢いランキング」を追加し、標準スレ一覧と本文で開けるようにしました。img/mayの識別、元URLの保存と再起動後の参照に対応します。
- die-or.workのimg/mayにスレ一覧画像を追加。画像付き本文が2レス目にある形式へ対応し、先頭2レスだけを取得します。公式ふたばのHTTP添付URLも修正しました。
- img/mayの板名と登録URLを正規化し、一覧タイトルにも(img)/(may)を表示します。
- 追加の画像検出は一括ZIPに加え、モデルZIPとONNX Runtime ZIPの個別指定も選べるようにしました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.39.0-dev.1 (2026-11-15)

### 修正

- close custom image viewers when paging beyond gallery edges


### 追加機能

- HOMEの全板検索をバックグラウンドで実行し、途中結果・完了通知・保存済み検索結果をChMate標準の一覧で開けます。同じキーワードは確認なしに再表示できます。
- スレ画面でレスを複数選択し、まとめてまたは個別条件でNG登録できます。コピーと、個別／まとめ保存に対応しました。選択中はワッチョイ検索を非表示にします。
- 初回設定にサポート板の案内を追加し、スレタイトル長押しの設定をスレッドへ移動しました。おすすめ／広告削除だけのプリセットを選び直せます。
- 191・226は上下、242は左右を画像ジェスチャーの初期値とし、専用ビューアーを戻るジェスチャー2回で閉じる設定を追加しました。動画サムネイルに伴う再描画では読書位置を補正します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.38.1 (2026-11-15)

### 修正

- **Haiagaru設定**：「画面と操作」「リンクカード・Xのプレビュー」の見出しを水色にしました。「画像・動画」「NG・ミュート」など、カテゴリを開いたときの上余白を統一しました。スイッチはオンのときだけ水色になります。
- **1レス目のNG**：「>>1 レスNGを無効化する」を初期オンにしました。1レス目にもNGを適用したい場合は、Haiagaru設定の「NG・ミュート」でオフにしてからスレを開き直してください。

1レス目NGの設定と一覧への反映は191・226・242の検証用アプリで確認。設定画面の見た目はMi Note 10の242でライト・ダーク両方を確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.38.0 (2026-11-15)

### 追加機能

- **画像ビューアー（191・226・242）**：複数画像の切り替え方向を選べます。初期設定は「↑で次へ／↓で前へ」。Haiagaru設定の「画像・動画 → 画像の切り替えジェスチャー」から、次・前それぞれの方向、割り当てなし、ChMate標準操作を選べます。242のスレ内ビューアーにも対応し、設定はローカル／MEGAバックアップに含まれます。
- **HOME**：板を並び替えたりピン留めしたりしても、標準の「板一覧へ」が残るように修正しました。
- **191の起動時巡回**：スレを開いた後に一覧が更新されて表示位置がずれる場合、表示中のレス番号と画面内の位置を復元します。
- **242のダークテーマ**：スレ・板メニューの操作できない項目も、暗い背景で読めるように色を調整しました。
- **あにまんのスレリンク**：スレ内リンクから開いたスレについて、所属板を解決してから開くようにしました。
- **引用されたなんJ・なんGのID**：「風吹けば名無し」「それでも動く名無し」の投稿ヘッダーに日付とIDがある場合、そのIDの長押しで該当板・日付の必死チェッカーを開きます。

Mi Note 10で3版の全画面ビューアー、242のスレ内ビューアーとHOME、191のしたらば実スレの更新後の表示位置を確認しました。あにまんはリンクの振り分けと所属板の解決、引用IDは長押し時の遷移先までを確認しました。実際の履歴画面への反映と必死チェッカー側の応答は未確認です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.37.1 (2026-11-14)

### 修正

191・226・242でスレタイ長押しの更新対象にチェックを表示し、登録・解除を押した直後にマークと文言を切り替えます。3版の実機でメニューを開いたまま登録と解除を確認しました。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.37.0 (2026-11-14)

### 修正

Haiagaru設定のトップ、詳細、検索結果の共通枠をダークテーマでも見分けられるようにしました。


### 追加機能

HOMEの「板」タブで並び替え・ピン留め・標準順への復元に対応。226・242では現在のタブを参照してメニューを表示します。板の順序もローカル／MEGA設定バックアップに含まれます。

191・226・242で、1レス目に対する既存のNG表示設定を通常一覧・ツリー表示に反映します。

あにまんで別スレ由来の添付画像を取りこぼす問題を修正。過去ログ画像も画像として表示します。

スレタイ長押しの更新対象・新着通知・閲覧認証を、ダークテーマでも読める標準のメニュー色で表示します。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.36.2 (2026-11-14)

### 修正

ふたば・爆サイ・あにまんのスレ情報で未来年になる日付、削除済みスレの板名と板への戻り先を修正。191・226・242を検証済み。提示のあにまん実URLはHTTP 403のためライブ照合未確認。

ふたば・爆サイ・あにまんの情報ポップアップで内部スレ番号が未来年になる表示を修正。実作成日時がなければ日時不明と表示する。削除済みスレでも保存した板名と本文の所属カテゴリから板への戻り先を解決し、スレ一覧のURL見出しを補完する。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.36.1 (2026-11-14)

### 修正

226は2行にしても新着通知が省略されるため、標準メニューを2列にして項目名の幅を広げる。

191の長押しメニューでも項目名が収まらなければ最大2行まで折り返す。

191の更新対象・新着通知・閲覧認証を同じ書式のボタンとして標準2列に組み込み、別枠を撤去する。

191では3項目を標準2列に統合。226は2列と最大2行の折り返しで項目名の省略を改善。両版をMi Note 10で表示確認した。

226の3列表示で項目名が途中で切れるため、標準メニューのラベルだけ最大2行にする。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.36.0 (2026-11-14)

### 修正

設定トップのカテゴリ名に水色を残し、下層の項目タイトルと小見出しはテーマの文字色で階層を区別する。

長押しメニューの長い項目名は、通常サイズで収まらないと見込まれる場合に限り、下限を設けて縮める。

トップと下層で見出しの色を区別する。

スレタイ長押しの標準一覧に新着通知、エッヂの閲覧認証、更新対象を直接追加する。登録済みの更新対象は解除操作を表示し、3項目は設定から個別に非表示にできる。

新着通知、閲覧認証、更新対象の操作を191の標準タイトル長押しメニュー内へ移す。別パッケージ検証の導入台帳も記録する。

トップ、カテゴリ内、検索結果の外枠で角丸、線幅、色を統一する。


### 追加機能

Image NGの検出感度を弱い・標準・強いから選択できるようにし、自動検出された画像にモノクロと強さ5段階のモザイクを併用できるようにする。設定はバックアップ対象に含める。

人気レスの閾値変更を初期オフで切り替えられるようにし、保存済みの数値は維持する。

Image NGの検出感度とサムネイル加工、人気レス閾値のオン・オフ、スレタイ長押しメニュー3版対応とHaiagaru設定の枠の統一を含める。


### 改善

- 「人気レスを直接返信数で判定する」を、更新後の初回起動で既存設定も一度OFFにします。以後に利用者が手動でONへ戻した場合は再起動でOFFにしません。人気レスをポップアップで開く設定は変更しません。
- 未設定の直接返信モードが、ポップアップ設定のONを自動継承する動作を廃止し、初期OFFに統一しました。
- 人気レス等の小さなポップアップのキャッシュ所属確認で、元スレの全レスを毎回走査していた経路を削減。既存の完全なキャッシュに属する場合は、レスの識別情報で確認して小さなキャッシュの作成も省きます。標準の人気判定・閾値・表示対象は維持します。
- 1万レス相当と100回の小さなポップアップを用いた、実処理へのホストテストを確認。元スレのキャッシュ保持、標準選択、別オブジェクトを同一と誤判定しないことも確認しています。修正前コードで回帰テストが失敗し、修正後に成功することを確認しました。
- Kotlin／Javaコンパイル成功。端末は未接続のため、今回の更新によるOFF適用・実機での体感改善は未確認です。総レス数に応じた遅延のすべてを解消したと断定するものではありません。

- release popular popup performance mitigation


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.35.1 (2026-11-14)

### 修正

- HOMEの並び替えダイアログで、☆／ピン留めを押しても表示がすぐ切り替わらない問題を修正しました。アイコンと行の位置を操作直後に更新します。
- ドラッグ・アクセシビリティの上下移動でも、同じ更新処理で一覧を反映します。
- 「保存」で確定、「キャンセル」で取り消す動作、標準順へ戻す操作、ローカル／MEGAバックアップの保存形式は維持します。
- 原因は、変更されたJava側の一覧・ピン状態をCompose側が同じオブジェクトと判定し、再描画を省略する経路でした。表示更新番号を引き継ぎ、行名とピン状態を更新時の値として渡すようにしました。
- Kotlin／Javaコンパイル成功。最新版の実機機能確認は、利用者側で行うご指示に従っています。

- release immediate pin updates in HOME ordering


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.35.0 (2026-11-14)

### 修正

- HOMEの「並び替える」がChMate独自メニュー経由で反応しない問題を修正。メニューリスナーに加えてHOMEの操作IDからも開きます。
- スレタイトル長押しの「HOMEでの位置を変更」を利用者の要望により削除しました。︙の「並び替える」内で上下移動・ピン留めを行えます。
- 191のNG Thread画面で、ネイティブの分岐が記者IDボタンの追加処理を飛ばす経路を修正。画面終了の分岐先にも処理を通し、記者だけ／前半4桁／後半4桁NG・過去スレ検索の入口を追加します。
- 最新統合版の実機検証は利用者側で行うプレリリースです。記者IDが未取得の過去スレや226／242での報告条件は確認中です。ANR解消を保証する変更ではありません。

- Kyodemoの「作成したスレ」が表示されない問題を修正。bs=hiがないhi=等の検索URLも、Kyodemoの投稿検索ページと結果構造から判定します。
- 結果が遅れて挿入される場合は最大5秒待って表示を構成し、別ページへ移動した後の古い結果は反映しません。
- 取得済みの検索結果から1レス目を書いたスレの見出しと1レス目だけを表示します。該当スレがない場合は空の理由を表示します。
- DOMによる表示/抽出/再初期化9項目を確認。最新版の実機検証は利用者側で行うプレリリースです。直前のdev.2には191 NGダイアログとHOME並び替えの修正、不要な「HOMEでの位置を変更」の削除を含みます。


### 追加機能

### 今回のプレリリースの差分

- HOMEのスレタブの︙に「並び替える」を追加。長押しから上下移動・ピン留めができ、タブ別に保存します。「標準の順番」で戻せます。手動順では板・日付の見出しを外します。
- スレタイトル長押しの「更新対象に含む」「このスレの新着通知」「エッヂの閲覧認証」を個別に非表示にできます。初期値はすべて表示です。
- 226／242の記者ID NGメニューと191の板参照を修正。記者だけ・前半4桁・後半4桁のNGと過去スレ検索を利用できます。
- エッヂの過去スレは、公開スプレッドシートのスレID完全一致で記者IDを補完します。NG登録は利用者が選びます。初回取得後にメニューを開き直すと反映されます。
- Kyodemo必死チェッカーに「作成したスレ」を追加。取得済み結果から、対象者が1レス目を書いたスレの見出しと1レス目だけを表示します。
- 設定の「ﾜｯﾁｮｲ長押し操作」を初期折りたたみにし、ツールバーアイコン設定を機能ごとに区切りました。
- 「常に通常版ChMateで書き込む」を追加（初期OFF）。通常の鉛筆ボタンからも連携します。
- 書き込み︙に「設定リンクを作成」を追加（表示設定は初期OFF）。作成画面でリンクをコピーできます。
- 191画像ビューアの重複︙、226の補助︙の位置、242のImgur動画アルバムでキャッシュ再利用時にサムネイル補完を飛ばす経路を修正。
- uguu.seを画像・動画の送信先に追加。128MiBまで、現在は3時間で自動削除されます。「このレスだけ」の変更にも対応します。
- ふたばの勢いランキング（全板／may／img）を追加。may／imgの「無念」は本文先頭からタイトルを補完します。
- 外部板編集を遅延描画にし、長押しコピー処理の重複登録・再入を防止しました。
- 赤いIDの設定名を「全スレで赤いIDのレスを自動であぼーん表示にする」へ変更。NG動作の変更はありません。
- Android 11以降では、終了を伴うANRを次回起動時にDownloads/Haiagaruへ記録します。ファイル名はchmate-anr-時刻-PID.txtです。

### 確認範囲・利用者の皆様へ

191／226／242向けの機能確認をお願いします。今回は利用者による実機検証用のプレリリースです。最新版の全項目の実機検証は開発側で完了していません。不具合報告にはChMate版・Android版・操作手順とログを添えてください。

ホスト側では記者検索46項目、Kyodemo表示9項目、送信クライアント79項目、ふたば20項目、設定リンク67項目を確認しています。実サイトへの公開アップロード・書き込みの通し検証とは別です。

ANR対策の効果は未確認です。18:35の報告ではAndroidのジョブ完了通知の応答待ちを確認しましたが、根因は未確定です。「ANR修正済み」とはしていません。ANRから復帰してアプリが終了しなかった場合やAndroid 10以前は、今回のOS終了履歴によるログ取得の対象外です。OSにスタックが残っていない場合は、その旨をログに記録します。

uguu.seの保存期間・上限はサイト側の変更が優先されます。Kyodemoの作成スレ判定は取得済みページだけが対象です。

### 公式版の追加・変更

- HOMEの︙「並び替える」のダイアログ内で、右のつまみを上下へドラッグしてスレの順番を変更できます。ピン留めは先頭グループにまとめ、グループ内で移動できます。「保存」で確定、「キャンセル」で破棄します。
- 「標準の並び替えに戻す」を追加。現在のタブの手動順・ピン留めを解除し、ChMate標準の順番へ戻します。
- 保存した並び替え順とピン留めを、ローカル／MEGAバックアップの「設定」に含めました。古いバックアップに項目がない場合は端末側を維持します。
- スレタイトル長押しの「HOMEでの位置を変更」は削除し、並び替えダイアログへ操作をまとめました。
- 191のNG Threadで記者IDメニューの追加処理を飛ばす分岐を修正。「並び替える」のメニュー操作が反応しない経路も修正しました。
- Kyodemoの「作成したスレ」がhi=等の検索URLで出ない問題を修正。遅れて読み込まれる結果も待って構成します。
- スレタイトル長押しの「更新対象に含む」「このスレの新着通知」「エッヂの閲覧認証」は個別に表示を切り替えられます（初期ON）。
- リンクカードの除外URL編集、Imgur初期除外、記者IDの過去スレ補完、通常版ChMateへの常時書き込み連携、書き込み︙の設定リンク作成、uguu.se、ふたば勢いランキング、画像・設定画面の修正も含みます。

### 確認範囲と制限

実機での機能確認は利用者側で行う指示に従っています。ドラッグ操作・バックアップ復元を含む最新版の全機能を開発側の実機で検証済みとはしていません。Kotlin／Javaのコンパイル、既存のホスト確認、公開CIを確認します。問題報告にはChMate版・Android版・操作手順を添えてください。

ANRの解消は未確認です。Android 11以降の終了を伴うANRは次回起動時にDownloads/Haiagaruへ記録します。復帰したANRやAndroid 10以前は今回のOS履歴による取得対象外です。18:35の報告はAndroidのジョブ完了通知の応答待ちで、根因は未確定です。

Kyodemoの作成スレは取得済み結果に1レス目があるスレだけが対象です。uguu.seは現在128MiB・3時間で自動削除される一時共有用です。設定リンク作成メニューと常時通常版書き込みは初期OFFです。

- release HOME dialog dragging and integrated fixes


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.35.0-dev.3 (2026-11-14)

### 修正

- Kyodemoの「作成したスレ」が表示されない問題を修正。bs=hiがないhi=等の検索URLも、Kyodemoの投稿検索ページと結果構造から判定します。
- 結果が遅れて挿入される場合は最大5秒待って表示を構成し、別ページへ移動した後の古い結果は反映しません。
- 取得済みの検索結果から1レス目を書いたスレの見出しと1レス目だけを表示します。該当スレがない場合は空の理由を表示します。
- DOMによる表示/抽出/再初期化9項目を確認。最新版の実機検証は利用者側で行うプレリリースです。直前のdev.2には191 NGダイアログとHOME並び替えの修正、不要な「HOMEでの位置を変更」の削除を含みます。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.35.0-dev.2 (2026-11-14)

### 修正

- HOMEの「並び替える」がChMate独自メニュー経由で反応しない問題を修正。メニューリスナーに加えてHOMEの操作IDからも開きます。
- スレタイトル長押しの「HOMEでの位置を変更」を利用者の要望により削除しました。︙の「並び替える」内で上下移動・ピン留めを行えます。
- 191のNG Thread画面で、ネイティブの分岐が記者IDボタンの追加処理を飛ばす経路を修正。画面終了の分岐先にも処理を通し、記者だけ／前半4桁／後半4桁NG・過去スレ検索の入口を追加します。
- 最新統合版の実機検証は利用者側で行うプレリリースです。記者IDが未取得の過去スレや226／242での報告条件は確認中です。ANR解消を保証する変更ではありません。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.35.0-dev.1 (2026-11-14)

### 追加機能

### 今回のプレリリースの差分

- HOMEのスレタブの︙に「並び替える」を追加。長押しから上下移動・ピン留めができ、タブ別に保存します。「標準の順番」で戻せます。手動順では板・日付の見出しを外します。
- スレタイトル長押しの「更新対象に含む」「このスレの新着通知」「エッヂの閲覧認証」を個別に非表示にできます。初期値はすべて表示です。
- 226／242の記者ID NGメニューと191の板参照を修正。記者だけ・前半4桁・後半4桁のNGと過去スレ検索を利用できます。
- エッヂの過去スレは、公開スプレッドシートのスレID完全一致で記者IDを補完します。NG登録は利用者が選びます。初回取得後にメニューを開き直すと反映されます。
- Kyodemo必死チェッカーに「作成したスレ」を追加。取得済み結果から、対象者が1レス目を書いたスレの見出しと1レス目だけを表示します。
- 設定の「ﾜｯﾁｮｲ長押し操作」を初期折りたたみにし、ツールバーアイコン設定を機能ごとに区切りました。
- 「常に通常版ChMateで書き込む」を追加（初期OFF）。通常の鉛筆ボタンからも連携します。
- 書き込み︙に「設定リンクを作成」を追加（表示設定は初期OFF）。作成画面でリンクをコピーできます。
- 191画像ビューアの重複︙、226の補助︙の位置、242のImgur動画アルバムでキャッシュ再利用時にサムネイル補完を飛ばす経路を修正。
- uguu.seを画像・動画の送信先に追加。128MiBまで、現在は3時間で自動削除されます。「このレスだけ」の変更にも対応します。
- ふたばの勢いランキング（全板／may／img）を追加。may／imgの「無念」は本文先頭からタイトルを補完します。
- 外部板編集を遅延描画にし、長押しコピー処理の重複登録・再入を防止しました。
- 赤いIDの設定名を「全スレで赤いIDのレスを自動であぼーん表示にする」へ変更。NG動作の変更はありません。
- Android 11以降では、終了を伴うANRを次回起動時にDownloads/Haiagaruへ記録します。ファイル名はchmate-anr-時刻-PID.txtです。

### 確認範囲・利用者の皆様へ

191／226／242向けの機能確認をお願いします。今回は利用者による実機検証用のプレリリースです。最新版の全項目の実機検証は開発側で完了していません。不具合報告にはChMate版・Android版・操作手順とログを添えてください。

ホスト側では記者検索46項目、Kyodemo表示9項目、送信クライアント79項目、ふたば20項目、設定リンク67項目を確認しています。実サイトへの公開アップロード・書き込みの通し検証とは別です。

ANR対策の効果は未確認です。18:35の報告ではAndroidのジョブ完了通知の応答待ちを確認しましたが、根因は未確定です。「ANR修正済み」とはしていません。ANRから復帰してアプリが終了しなかった場合やAndroid 10以前は、今回のOS終了履歴によるログ取得の対象外です。OSにスタックが残っていない場合は、その旨をログに記録します。

uguu.seの保存期間・上限はサイト側の変更が優先されます。Kyodemoの作成スレ判定は取得済みページだけが対象です。


## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.34.0 (2026-11-14)

### 修正

設定の入力値とエラー表示をComposeへ反映し、リンクカード除外リストの「初期値」操作が画面に反映されない問題を修正しました。


### 追加機能

リンクカードから除外するURLを追加・編集できます。初期値ではimgur.comと配下を除外します。元のリンク・画像動画の添付表示は残し、リストを空にして保存すれば除外を解除できます。

- release configurable link card exclusions

# Haiagaru 1.33.1 (2026-11-14)

### 修正

「画面・文字・テーマ」「基本設定・言語」を閉じた状態で開くよう修正します。通常版ChMate連携のエッヂ限定を解除し、2ch互換・したらばの投稿先に対応します。

- 191・226で、画像を縮小した後に指を離すと100%などへ戻る動作を修正しました。縮小・拡大した倍率を維持し、次の画像への切り替え動作は変えません。
- 226で画像の回転操作をメニューへまとめた際、既存のメニュー入口がない場合はビューア内に︙を表示します。設定オフでは直接の回転ボタンを使えます。
- 「画面・文字・テーマ」「基本設定・言語」を閉じた状態で開くよう修正しました。カテゴリを戻って開き直した際も折りたたみます。
- 設定カテゴリ内の重複するタイトル・区切り線・説明を削除し、上部バーのカテゴリ名だけを残しました。青い見出しの文字サイズを1spだけ大きくしました。
- 通常版ChMate連携はエッヂ以外の2ch互換・したらばの板にも対応しました。各板への対応・認証は通常版側にも必要です。
- 確認: 191・226の倍率/回転メニュー各15項目、242の実設定/通常版連携メニュー30項目、3版の画像描画回帰とビルドを確認しました。検証用の公開投稿・メディア送信は行っていません。

# Haiagaru 1.33.0 (2026-11-14)

### 追加機能

通常版ChMateの書き込み画面を全画面・ポップアップダイアログから選択できます。初期値はポップアップで、メニュー・長押し・ツールバーに共通で適用します。191隔離端末の模擬結果・選択28項目とビルド成功を確認し、実通常版画面の直接起動は未確認です。

# Haiagaru 1.32.0 (2026-11-14)

### 追加機能

- 「書き込み画面の『︙』に『通常版ChMateで書き込む』を追加」を独立した設定にしました。初期オンで、オフにしてもツールバー・長押しからの起動は利用できます。
- 「名前欄をスレごとに保存する」を追加しました（初期オフ）。オンにすると同じスレだけで名前を復元し、未保存のスレは空欄で開きます。空欄への変更も保存します。新規スレ立てとオフの場合は従来の板ごとの動作です。
- スレ別の名前は端末内に保存し、通常版ChMateへ渡す名前欄は変更しません。

# Haiagaru 1.31.0 (2026-11-14)

### 追加機能

### 追加機能
- エッヂの書き込みを通常版ChMateへ渡す機能を統合しました。投稿成功の結果を受け取るとHaiagaruへ戻り、渡した下書きを削除します。戻るボタンで中断した場合は下書きを保持して戻ります。
- 書き込みボタンの長押しで通常版ChMateを開くオプション（初期OFF）と、ツールバーの「標準アプリで書き込むを開く」を追加しました。
- 通常版へ渡す確認画面に「次回から表示しない」を追加しました。書き込む設定から再表示に戻せます。
- アップロード先設定に「このレスでだけアップロード先を変更する」を追加しました。同じレスの複数添付に適用し、投稿完了や画面を閉じると解除します。普段の設定は変更しません。

### 修正・改善
- 動画などがサーバーの容量制限で拒否された場合（HTTP413）に「ファイルの容量が大きすぎます」と表示し、画像・動画のアップロード先変更を案内します。
- Imgurログインを画像・動画のアップロード先設定内へまとめました。
- 226・242でも、通知から対象レスを開いた後に更新が完了すると表示位置がずれる問題を修正しました。手動操作を始めると位置補正を解除します。

### 確認
- 191・226・242の別パッケージを実機へ導入して、位置補正・レス限定設定・容量ダイアログ、ネイティブ画像描画の試験が通過しています。利用者の実機確認済みです。
- 通常版連携の成功・中断結果は模擬試験で確認しています。検証目的の公開投稿は行っていません。

# Haiagaru 1.30.5 (2026-11-14)

### 修正

書き込み画面の異常なIME計測値を補正し、外部板の認証要求を自動検出して認証コードのコピーと認証サイトへの移動を同じダイアログから行えるようにします。設定の親カテゴリ見出しを青色で表示します。

- keep release asset configuration valid

- 履歴ポップアップのタブをChMate標準の部品で表示します（191・226・242）。「更新対象」が無効な場合は標準画面をそのまま使用し、有効な場合は標準タブに追加します。
- 191で通知から対象レスを開いた後、スレ更新完了時に対象レスが画面外へずれる場合を補正します。手動スクロールなどの操作を始めると補正を終了します。
- 確認: 通常Lint/R8ビルド、3版への適用、実履歴ポップアップ各18項目、191通知位置8項目、画像まわり123/121/121項目、既存フックの元命令・レジスター保持を確認しました。新しいクラッシュログはありません。
- 報告端末での実通信完了タイミングそのものは未確認です。

# Haiagaru 1.30.4 (2026-11-13)

### 修正

- keep release asset configuration valid

# Haiagaru 1.30.3 (2026-11-13)

### 修正

- collapse settings categories on back

# Haiagaru 1.30.2 (2026-11-13)

### 修正

- add Hissi menu visibility option

# Haiagaru 1.30.1 (2026-11-13)

### 修正

- decouple Hissi settings from native menu toggle

# Haiagaru 1.30.0 (2026-11-13)

### 修正

## 今回の変更

- **ジェスチャーからフィルターを表示**：ChMate本体のジェスチャー設定に「フィルター」を追加。人気レス・画像・動画などのフィルターパネルをジェスチャーから開けるようにしました。
- **全板検索の対象を拡張**：HOMEの「全板から検索」に、有効な外部板とbbspinkを含めました。高速モードは取得済み一覧を端末内で検索し、追加通信を行いません。最新モードは未取得の板や新しいスレを含めるため、対象板の一覧を取得します。
- **検索説明の文字切れを修正**：高速・最新の違いと通信内容が検索画面で最後まで読めるようにしました。
- **履歴ポップアップの名称を変更**：対象タブを「更新対象」に変更しました。
- **Morpheの公開文を日本語化**：1.27.3形式の累積差分・追加ファイル・謝辞・支援案内を含むリリースメモを生成し、Morpheが取得するbundle JSONへ反映します。

## 安定版1.24.1からの全差分

### 追加機能一覧

#### 1.25.0

- **外部掲示板**：爆サイ・ふたば・あにまんをChMate標準の掲示板設定・板一覧・スレ一覧・レス表示へ追加。サイト別の板一覧、検索して板を追加する操作、板・スレURLの手動登録に対応しました。
- **外部掲示板**：外部板の元URLを開く・コピーする操作を追加。アプリ内のURLを共有時に元サイトのURLへ戻し、あにまんのスレ／レス指定URLとカテゴリ判定を改善しました。
- **外部掲示板**：爆サイ・ふたばの板別スレ一覧表示件数を1～500件で設定できるようにしました。爆サイの公開ページ取得時のアプリ識別情報とモバイルページの補完取得を修正しました。
- **外部掲示板**：外部板のスレ作成日時と勢いを表示。スレ情報ポップアップの日付が2263年などになる問題を修正しました。
- **外部掲示板**：エッヂを標準の掲示板設定へ追加。エッヂの板ページを単一板のメニューとして扱い、スレタイトルやJavaScriptが板名・カテゴリになる問題を修正しました。
- **画像・動画**：スレ一覧にスレ冒頭の画像・動画サムネイルを表示する設定を追加。初期OFF、サイズ24～96dp、1スレ最大1～4枚、表示しない板の検索・選択に対応します。
- **画像・動画**：画像取得のレート制限対象を任意ドメインで追加・削除可能にしました。対象へのサムネイル取得間隔、HTTP 429時の待機、キャッシュの再利用を改善しました。
- **画像・動画**：専用動画ビューアの横画面でシステムバーを隠す設定を追加。動画・GIFの保存操作、文字・絵文字の表示、プレビューと分割サムネイルを改善しました。
- **NG・文字列置換**：登録画像と一致するレスを通常の「あぼーん」として表示する機能を追加。画像の複数選択、画像URLからの追加、4段階の判定レベル、一致枚数1～10枚を設定できます。
- **NG・文字列置換**：ChMateがコピペ省略と判定したレスを透明あぼーんにする独立した設定を追加しました。
- **NG・文字列置換**：ReplaceTxtの正規表現置換に対応。通常置換の大小文字切替、`<rx>`／`<rx2>`、キャプチャ参照を使えます。表示本文の置換と、保存DAT・投稿本文の処理を分離しました。
- **NG・文字列置換**：共有NGの受信条件を端末内で編集可能にし、固定ラベルや広すぎる正規表現による誤判定を抑えました。取得済み共有NGデータの整理を追加しました。
- **検索・記者ID**：記者ID・スレ名を開始日／終了日の範囲で検索する機能を追加。日付の範囲・カレンダー・前半4文字／後半4文字の切替と、元の記者IDの保持を改善しました。
- **検索・記者ID**：kenmo.orgの記者IDを板ごとに保存・復元。エッヂの情報と混ざらないようにし、記者IDだけをNGへ登録する操作に対応しました。
- **履歴・新着通知・投稿**：履歴ポップアップに更新「対象」タブと新着レス数を追加。左右フリック・タブ色・星ランク色・小さな板名・長押しメニューを、標準のスレ履歴と揃えました。
- **履歴・新着通知・投稿**：IP表示スレへの投稿前確認をWi-Fi／モバイル回線別に設定可能にしました。
- **設定・保存・共有**：本文中の「Haiagaru.設定.…」をタップして該当設定を開く・切り替える機能と、設定リンクの作成・確認画面を追加。191を含む対応版でリンク操作を修正しました。
- **設定・保存・共有**：基本設定に機能のオン／オフと更新履歴の画面を追加。リリース時のCHANGELOGをアプリへ自動反映するようにしました。

#### 1.26.0

- **設定・板一覧・更新履歴**：kenmo.orgのBBSMENUを標準の掲示板設定へ追加。メニューに含まれる00c.orgの板も取得対象です。

#### 1.27.0

- **設定・検索・更新履歴**：設定検索の別表記対応と、GitHubからの更新履歴取得・安定版／開発版の表示切替を追加。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」を配置しました。

#### 1.28.0

- **画像・保存**：保存画像からの表示復元を追加。既定の保存先に加えて検索フォルダを指定でき、対応情報がない画像は手動で関連付けられます。
- **検索・記者ID**：ﾜｯﾁｮｲの長押しに「上4桁をコピー」「下4桁をコピー」を追加しました。
- **検索・外部掲示板**：外部板を含む全板検索で「高速」「最新」を選べるようにしました。高速モードは取得済み一覧を端末内で検索し、最新モードは対象板の一覧を取得します。

#### 1.29.0

- **ジェスチャー・画像・動画**：ChMate本体のジェスチャー設定にフィルターを追加し、人気レス・画像・動画などのフィルターパネルをジェスチャーで開けるようにしました。
- **検索・外部掲示板**：HOMEの全板検索に有効な外部板とbbspinkを含めました。高速検索は保存済み一覧だけを使い、最新検索は板一覧を取得します。
### 変更・修正した機能一覧

#### 1.25.0

- **外部掲示板**：各サイトのページ送り、本文・レス番号・タイトル・画像の変換を改善。爆サイのPC／モバイル／求人形式と関連ニュース一覧、ふたばの長いスレタイトル、あにまんのモバイル形式・複数ページに対応しました。
- **外部掲示板**：外部板の投稿結果・確認画面・返信後の画面終了を改善。失敗した下書きを保持し、元サイトの認証案内・空のページ・取得エラーを扱う処理を修正しました。
- **外部掲示板**：あにまんのYouTube・Xリンクカード、過去ログ画像、元画像URL、段落・空行、被返信リンクの扱いを修正。家庭用ゲーム板を補完し、板名を「家庭用ゲーム」に修正しました。
- **外部掲示板**：「使用する」がOFFのサイトを板一覧へ追加しないよう修正。ローカルの外部板ゲートウェイがHTTPSへ誤変換される問題と、板一覧の更新通知・読み込みを修正しました。
- **画像・動画**：あにまんのカテゴリ、ふたばのimg／may、エッヂ、5chのサムネイル取得と板の識別を改善。サムネイル設定のサイズ・枚数バーが操作できない問題と、スレタイへの画像の重なりを修正しました。
- **画像・動画**：UA変更時のCatbox画像、ImgurアルバムURLの拡張子付き形式、リンク先の画像プレビュー取得を修正。画像取得用VPN経路にも対応しました。
- **画像・動画**：標準画像プレビューの左右移動を改善。242では通常画像のページ移動を標準pagerで処理し、全レスのメディア移動・GIF・動画との混在表示を調整しました。
- **画像・動画**：ミュート中の動画・GIFやサムネイル取得で、他アプリのバックグラウンド音声を止める問題を修正しました。
- **NG・文字列置換**：登録画像NGのステータスバーとの重なりとスイッチ操作を修正。SAFの保存先設定がなくてもURLから画像を登録できます。後方のレスも判定対象にする処理を改善しました。
- **NG・文字列置換**：共有NGサーバーの応答待機と受信タイムアウト時の再試行を改善。審査の重複実行を防ぎ、確定済み配信データの再利用を改善しました。
- **検索・記者ID**：記者IDをレスメニュー／NG Threadsに表示する設定と、板のスレ一覧に表示する設定を分けました。開始日・終了日の不要なA／B表記を削除しました。
- **検索・記者ID**：スレ内検索で、ワッチョイの閉じ括弧を含む指定に対応。検索対象の本文・名前・ID・ワッチョイと、ヘッダー日時の除外を調整しました。
- **検索・記者ID**：記者ID付き履歴の保存を変更分のまとめ書きへ移し、再表示時のメモリ使用・大量の設定保存を抑えました。
- **履歴・新着通知・投稿**：登録スレの新着通知、投稿後の自動監視、返信限定通知、監視期限、停止・再開・登録一覧を改善。2時間／3時間／任意の期限指定、したらば、通知から対象レスへ移動する処理にも対応しました。
- **履歴・新着通知・投稿**：監視で必要な新着DATを取得し、既読になったレスとChMate標準の返信通知との重複通知を抑えました。191の投稿後更新と通知からの復帰を修正しました。
- **履歴・新着通知・投稿**：更新ボタン長押しによる既読スレ削除を切替可能にし、スレが多い場合に削除ボタンが見えなくなる問題を修正しました。
- **履歴・新着通知・投稿**：HOME更新時に閲覧位置を保持し、スクロール位置のリセットと板一覧の更新処理を修正しました。
- **履歴・新着通知・投稿**：投稿時の文字化け記号や数値参照の扱いを修正し、下書き・本文の他の部分を保持するよう調整しました。
- **設定・保存・共有**：ツールバー画像の大きさを制限して内蔵アイコンを調整。導入時の既定画像とアプリ内で変更した画像の扱いを修正しました。
- **設定・保存・共有**：バックアップXMLの形式を統一して復元処理を修正。過去ログ取得時に絵文字・補助漢字・特殊文字が欠落する問題を修正しました。
- **設定・保存・共有**：パッケージ名を変更したChMateで「datで共有」を選ぶとクラッシュする問題を修正しました。
- **設定・保存・共有**：README・設定リンク一覧・外部板・文字列置換・動画・通知などの個別ガイドを更新しました。

#### 1.26.0

- **設定・板一覧・更新履歴**：エッヂの板一覧を公開ページから直接取得する方式に変更しました。
- **設定・板一覧・更新履歴**：エッヂ・けんも板・爆サイ・ふたば・あにまんは未設定時に初期ON。保存済みのサイト別OFF設定は引き継ぎます。
- **設定・板一覧・更新履歴**：更新履歴の機能スイッチをそれぞれの設定カテゴリにも配置。画像NG、文字列置換、記者ID検索、動画の横画面表示などを同じ値で切り替えられるようにしました。
- **設定・板一覧・更新履歴**：スレ一覧サムネイルの設定を「画像・動画」へ移し、更新履歴を見出し・箇条書き・リンク付きで表示するよう改善しました。

#### 1.27.0

- **設定・検索・更新履歴**：Morpheの更新履歴を、この1.24.1以降の安定版差分一覧へ更新しました。
- **スレ内検索**：「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」の検索で共通の「ﾜｯﾁｮｲ」だけに一致する問題を修正。識別文字列を含む条件すべてへ一致するレスに絞り、閉じ括弧と部分指定も扱います。
- **更新履歴の表示**：更新履歴をバージョン単位で開閉できる表示へ変更。安定版を初期表示し、謝辞・配布案内の繰り返しを省いて、見出し・箇条書き・リンク・段落を読みやすくしました。

#### 1.27.1

- **エッヂの板一覧**：見出しと板リンクを同じ行に出力してカテゴリが欠ける問題を修正。「無題」や空のカテゴリを「エッヂ」へ補正し、既存の板ID・ログを保持します。
- **オルグ板の表示名**：kenmo.org／00c.orgの標準掲示板設定・サイト別グループを「オルグ板」に統一。旧名の設定リンクと、ドメイン名からの設定検索にも対応します。

- **共有NGの必要な報告数**：初期値を2に変更。現在1の設定は一度だけ2へ移行し、2以上の設定は保持します。移行後は手動で1にも変更できます。

#### 1.27.3

- **更新履歴の配置・設定**：Haiagaru設定トップの共有・読み込みボタンより上へ移動。一括の機能オン・オフ欄を廃止し、追加・拡充されたバージョンの詳細内に、その版の設定スイッチと設定ボタンを表示します。
- **エッヂ・オルグ板の分類**：ChMate内部のHTTP形式の板IDも認識し、爆サイ・ふたば・あにまんと同じ標準のサイト別項目へ分類。「その他」に入る問題を修正しました。

- **更新内容の日本語化**：MorpheとGitHubの公開文を日本語の説明に統一。アプリ内では過去の英語のコミット説明も日本語で表示し、コミットへのリンクは保持します。

#### 1.28.0

- **書き込み・履歴**：242 devで書き込みダイアログが画面外へ移動して背景だけが見える不具合と、履歴ポップアップを開くたびに入る並べ替えアニメーションを修正しました。
- **外部掲示板**：外部板をOFFに戻した際、登録済みの板が「その他」の件数に残る問題、あにまんのarc/img画像、URLからのスレ表示、スレ情報ポップアップの日時処理を修正しました。
- **設定・更新履歴**：Haiagaru設定トップの重複した「追加された機能をすべて見る」ボタンを削除し、更新履歴内の入口にまとめました。

#### 1.29.0

- **検索説明**：全板検索の高速・最新モードの説明が文字切れする問題を修正しました。

#### 1.29.1

- **履歴ポップアップ**：「対象」タブを「更新対象」へ変更しました。
## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。


### 追加機能

- promote Japanese Morphe release notes for official release

# Haiagaru 1.29.2-dev.1 (2026-11-13)

### 修正

## 今回の変更

- **ジェスチャーからフィルターを表示**：ChMate本体のジェスチャー設定に「フィルター」を追加。人気レス・画像・動画などのフィルターパネルをジェスチャーから開けるようにしました。
- **全板検索の対象を拡張**：HOMEの「全板から検索」に、有効な外部板とbbspinkを含めました。高速モードは取得済み一覧を端末内で検索し、追加通信を行いません。最新モードは未取得の板や新しいスレを含めるため、対象板の一覧を取得します。
- **検索説明の文字切れを修正**：高速・最新の違いと通信内容が検索画面で最後まで読めるようにしました。
- **履歴ポップアップの名称を変更**：対象タブを「更新対象」に変更しました。
- **Morpheの公開文を日本語化**：1.27.3形式の累積差分・追加ファイル・謝辞・支援案内を含むリリースメモを生成し、Morpheが取得するbundle JSONへ反映します。

## 安定版1.24.1からの全差分

### 追加機能一覧

#### 1.25.0

- **外部掲示板**：爆サイ・ふたば・あにまんをChMate標準の掲示板設定・板一覧・スレ一覧・レス表示へ追加。サイト別の板一覧、検索して板を追加する操作、板・スレURLの手動登録に対応しました。
- **外部掲示板**：外部板の元URLを開く・コピーする操作を追加。アプリ内のURLを共有時に元サイトのURLへ戻し、あにまんのスレ／レス指定URLとカテゴリ判定を改善しました。
- **外部掲示板**：爆サイ・ふたばの板別スレ一覧表示件数を1～500件で設定できるようにしました。爆サイの公開ページ取得時のアプリ識別情報とモバイルページの補完取得を修正しました。
- **外部掲示板**：外部板のスレ作成日時と勢いを表示。スレ情報ポップアップの日付が2263年などになる問題を修正しました。
- **外部掲示板**：エッヂを標準の掲示板設定へ追加。エッヂの板ページを単一板のメニューとして扱い、スレタイトルやJavaScriptが板名・カテゴリになる問題を修正しました。
- **画像・動画**：スレ一覧にスレ冒頭の画像・動画サムネイルを表示する設定を追加。初期OFF、サイズ24～96dp、1スレ最大1～4枚、表示しない板の検索・選択に対応します。
- **画像・動画**：画像取得のレート制限対象を任意ドメインで追加・削除可能にしました。対象へのサムネイル取得間隔、HTTP 429時の待機、キャッシュの再利用を改善しました。
- **画像・動画**：専用動画ビューアの横画面でシステムバーを隠す設定を追加。動画・GIFの保存操作、文字・絵文字の表示、プレビューと分割サムネイルを改善しました。
- **NG・文字列置換**：登録画像と一致するレスを通常の「あぼーん」として表示する機能を追加。画像の複数選択、画像URLからの追加、4段階の判定レベル、一致枚数1～10枚を設定できます。
- **NG・文字列置換**：ChMateがコピペ省略と判定したレスを透明あぼーんにする独立した設定を追加しました。
- **NG・文字列置換**：ReplaceTxtの正規表現置換に対応。通常置換の大小文字切替、`<rx>`／`<rx2>`、キャプチャ参照を使えます。表示本文の置換と、保存DAT・投稿本文の処理を分離しました。
- **NG・文字列置換**：共有NGの受信条件を端末内で編集可能にし、固定ラベルや広すぎる正規表現による誤判定を抑えました。取得済み共有NGデータの整理を追加しました。
- **検索・記者ID**：記者ID・スレ名を開始日／終了日の範囲で検索する機能を追加。日付の範囲・カレンダー・前半4文字／後半4文字の切替と、元の記者IDの保持を改善しました。
- **検索・記者ID**：kenmo.orgの記者IDを板ごとに保存・復元。エッヂの情報と混ざらないようにし、記者IDだけをNGへ登録する操作に対応しました。
- **履歴・新着通知・投稿**：履歴ポップアップに更新「対象」タブと新着レス数を追加。左右フリック・タブ色・星ランク色・小さな板名・長押しメニューを、標準のスレ履歴と揃えました。
- **履歴・新着通知・投稿**：IP表示スレへの投稿前確認をWi-Fi／モバイル回線別に設定可能にしました。
- **設定・保存・共有**：本文中の「Haiagaru.設定.…」をタップして該当設定を開く・切り替える機能と、設定リンクの作成・確認画面を追加。191を含む対応版でリンク操作を修正しました。
- **設定・保存・共有**：基本設定に機能のオン／オフと更新履歴の画面を追加。リリース時のCHANGELOGをアプリへ自動反映するようにしました。

#### 1.26.0

- **設定・板一覧・更新履歴**：kenmo.orgのBBSMENUを標準の掲示板設定へ追加。メニューに含まれる00c.orgの板も取得対象です。

#### 1.27.0

- **設定・検索・更新履歴**：設定検索の別表記対応と、GitHubからの更新履歴取得・安定版／開発版の表示切替を追加。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」を配置しました。

#### 1.28.0

- **画像・保存**：保存画像からの表示復元を追加。既定の保存先に加えて検索フォルダを指定でき、対応情報がない画像は手動で関連付けられます。
- **検索・記者ID**：ﾜｯﾁｮｲの長押しに「上4桁をコピー」「下4桁をコピー」を追加しました。
- **検索・外部掲示板**：外部板を含む全板検索で「高速」「最新」を選べるようにしました。高速モードは取得済み一覧を端末内で検索し、最新モードは対象板の一覧を取得します。

#### 1.29.0

- **ジェスチャー・画像・動画**：ChMate本体のジェスチャー設定にフィルターを追加し、人気レス・画像・動画などのフィルターパネルをジェスチャーで開けるようにしました。
- **検索・外部掲示板**：HOMEの全板検索に有効な外部板とbbspinkを含めました。高速検索は保存済み一覧だけを使い、最新検索は板一覧を取得します。
### 変更・修正した機能一覧

#### 1.25.0

- **外部掲示板**：各サイトのページ送り、本文・レス番号・タイトル・画像の変換を改善。爆サイのPC／モバイル／求人形式と関連ニュース一覧、ふたばの長いスレタイトル、あにまんのモバイル形式・複数ページに対応しました。
- **外部掲示板**：外部板の投稿結果・確認画面・返信後の画面終了を改善。失敗した下書きを保持し、元サイトの認証案内・空のページ・取得エラーを扱う処理を修正しました。
- **外部掲示板**：あにまんのYouTube・Xリンクカード、過去ログ画像、元画像URL、段落・空行、被返信リンクの扱いを修正。家庭用ゲーム板を補完し、板名を「家庭用ゲーム」に修正しました。
- **外部掲示板**：「使用する」がOFFのサイトを板一覧へ追加しないよう修正。ローカルの外部板ゲートウェイがHTTPSへ誤変換される問題と、板一覧の更新通知・読み込みを修正しました。
- **画像・動画**：あにまんのカテゴリ、ふたばのimg／may、エッヂ、5chのサムネイル取得と板の識別を改善。サムネイル設定のサイズ・枚数バーが操作できない問題と、スレタイへの画像の重なりを修正しました。
- **画像・動画**：UA変更時のCatbox画像、ImgurアルバムURLの拡張子付き形式、リンク先の画像プレビュー取得を修正。画像取得用VPN経路にも対応しました。
- **画像・動画**：標準画像プレビューの左右移動を改善。242では通常画像のページ移動を標準pagerで処理し、全レスのメディア移動・GIF・動画との混在表示を調整しました。
- **画像・動画**：ミュート中の動画・GIFやサムネイル取得で、他アプリのバックグラウンド音声を止める問題を修正しました。
- **NG・文字列置換**：登録画像NGのステータスバーとの重なりとスイッチ操作を修正。SAFの保存先設定がなくてもURLから画像を登録できます。後方のレスも判定対象にする処理を改善しました。
- **NG・文字列置換**：共有NGサーバーの応答待機と受信タイムアウト時の再試行を改善。審査の重複実行を防ぎ、確定済み配信データの再利用を改善しました。
- **検索・記者ID**：記者IDをレスメニュー／NG Threadsに表示する設定と、板のスレ一覧に表示する設定を分けました。開始日・終了日の不要なA／B表記を削除しました。
- **検索・記者ID**：スレ内検索で、ワッチョイの閉じ括弧を含む指定に対応。検索対象の本文・名前・ID・ワッチョイと、ヘッダー日時の除外を調整しました。
- **検索・記者ID**：記者ID付き履歴の保存を変更分のまとめ書きへ移し、再表示時のメモリ使用・大量の設定保存を抑えました。
- **履歴・新着通知・投稿**：登録スレの新着通知、投稿後の自動監視、返信限定通知、監視期限、停止・再開・登録一覧を改善。2時間／3時間／任意の期限指定、したらば、通知から対象レスへ移動する処理にも対応しました。
- **履歴・新着通知・投稿**：監視で必要な新着DATを取得し、既読になったレスとChMate標準の返信通知との重複通知を抑えました。191の投稿後更新と通知からの復帰を修正しました。
- **履歴・新着通知・投稿**：更新ボタン長押しによる既読スレ削除を切替可能にし、スレが多い場合に削除ボタンが見えなくなる問題を修正しました。
- **履歴・新着通知・投稿**：HOME更新時に閲覧位置を保持し、スクロール位置のリセットと板一覧の更新処理を修正しました。
- **履歴・新着通知・投稿**：投稿時の文字化け記号や数値参照の扱いを修正し、下書き・本文の他の部分を保持するよう調整しました。
- **設定・保存・共有**：ツールバー画像の大きさを制限して内蔵アイコンを調整。導入時の既定画像とアプリ内で変更した画像の扱いを修正しました。
- **設定・保存・共有**：バックアップXMLの形式を統一して復元処理を修正。過去ログ取得時に絵文字・補助漢字・特殊文字が欠落する問題を修正しました。
- **設定・保存・共有**：パッケージ名を変更したChMateで「datで共有」を選ぶとクラッシュする問題を修正しました。
- **設定・保存・共有**：README・設定リンク一覧・外部板・文字列置換・動画・通知などの個別ガイドを更新しました。

#### 1.26.0

- **設定・板一覧・更新履歴**：エッヂの板一覧を公開ページから直接取得する方式に変更しました。
- **設定・板一覧・更新履歴**：エッヂ・けんも板・爆サイ・ふたば・あにまんは未設定時に初期ON。保存済みのサイト別OFF設定は引き継ぎます。
- **設定・板一覧・更新履歴**：更新履歴の機能スイッチをそれぞれの設定カテゴリにも配置。画像NG、文字列置換、記者ID検索、動画の横画面表示などを同じ値で切り替えられるようにしました。
- **設定・板一覧・更新履歴**：スレ一覧サムネイルの設定を「画像・動画」へ移し、更新履歴を見出し・箇条書き・リンク付きで表示するよう改善しました。

#### 1.27.0

- **設定・検索・更新履歴**：Morpheの更新履歴を、この1.24.1以降の安定版差分一覧へ更新しました。
- **スレ内検索**：「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」の検索で共通の「ﾜｯﾁｮｲ」だけに一致する問題を修正。識別文字列を含む条件すべてへ一致するレスに絞り、閉じ括弧と部分指定も扱います。
- **更新履歴の表示**：更新履歴をバージョン単位で開閉できる表示へ変更。安定版を初期表示し、謝辞・配布案内の繰り返しを省いて、見出し・箇条書き・リンク・段落を読みやすくしました。

#### 1.27.1

- **エッヂの板一覧**：見出しと板リンクを同じ行に出力してカテゴリが欠ける問題を修正。「無題」や空のカテゴリを「エッヂ」へ補正し、既存の板ID・ログを保持します。
- **オルグ板の表示名**：kenmo.org／00c.orgの標準掲示板設定・サイト別グループを「オルグ板」に統一。旧名の設定リンクと、ドメイン名からの設定検索にも対応します。

- **共有NGの必要な報告数**：初期値を2に変更。現在1の設定は一度だけ2へ移行し、2以上の設定は保持します。移行後は手動で1にも変更できます。

#### 1.27.3

- **更新履歴の配置・設定**：Haiagaru設定トップの共有・読み込みボタンより上へ移動。一括の機能オン・オフ欄を廃止し、追加・拡充されたバージョンの詳細内に、その版の設定スイッチと設定ボタンを表示します。
- **エッヂ・オルグ板の分類**：ChMate内部のHTTP形式の板IDも認識し、爆サイ・ふたば・あにまんと同じ標準のサイト別項目へ分類。「その他」に入る問題を修正しました。

- **更新内容の日本語化**：MorpheとGitHubの公開文を日本語の説明に統一。アプリ内では過去の英語のコミット説明も日本語で表示し、コミットへのリンクは保持します。

#### 1.28.0

- **書き込み・履歴**：242 devで書き込みダイアログが画面外へ移動して背景だけが見える不具合と、履歴ポップアップを開くたびに入る並べ替えアニメーションを修正しました。
- **外部掲示板**：外部板をOFFに戻した際、登録済みの板が「その他」の件数に残る問題、あにまんのarc/img画像、URLからのスレ表示、スレ情報ポップアップの日時処理を修正しました。
- **設定・更新履歴**：Haiagaru設定トップの重複した「追加された機能をすべて見る」ボタンを削除し、更新履歴内の入口にまとめました。

#### 1.29.0

- **検索説明**：全板検索の高速・最新モードの説明が文字切れする問題を修正しました。

#### 1.29.1

- **履歴ポップアップ**：「対象」タブを「更新対象」へ変更しました。
## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.29.1-dev.1 (2026-11-13)

### 修正

- rename refresh history target tab

# Haiagaru 1.29.0-dev.1 (2026-11-13)

### 追加機能

- add gesture filter access and clarify board search

# Haiagaru 1.28.0 (2026-11-13)

### 追加機能

**追加・改善**

- 保存画像からの表示復元を追加しました。既定の保存先に加えて検索フォルダを指定でき、改名した画像も、元URLとの対応が記録されていれば内容から照合できます。対応情報がない画像は手動で関連付けられます。
- ﾜｯﾁｮｲの長押しに「上4桁をコピー」「下4桁をコピー」を追加しました。
- 外部板を含む全板検索で「高速」「最新」を選べるようにしました。初期値の高速モードは取得済み一覧を端末内で検索し、追加通信を行いません。最新モードは対象板の一覧を取得します。

**修正**

- 242 devで、書き込みダイアログが画面外へ移動して背景だけが見える不具合を修正しました。
- 242 devの履歴ポップアップで、対象タブを開くたびに入る並べ替えアニメーションを抑えました。
- 外部板をOFFに戻した際、登録済みの板が「その他」の件数に残る問題を修正しました。保存済みの板情報やログは保持します。
- あにまんのarc/img画像、URLからのスレ表示、外部板のスレ情報ポップアップの日時処理を修正しました。
- Haiagaru設定トップの「追加された機能をすべて見る」の重複ボタンを削除し、更新履歴内の入口にまとめました。

**確認**

- ChMate 0.8.10.242 devの隔離実機で、ダイアログ・板一覧・履歴・検索・保存画像の57項目を確認しました。

# Haiagaru 1.27.5 (2026-11-13)

- 最適化

# Haiagaru 1.27.4 (2026-11-13)

- 最適化

# Haiagaru 1.27.3 (2026-11-13)

## 今回の変更

- **更新履歴の配置・設定**：Haiagaru設定トップの共有・読み込みボタンより上へ移動。一括の機能オン・オフ欄を廃止し、追加・拡充されたバージョンの詳細内に、その版の設定スイッチと設定ボタンを表示します。
- **エッヂ・オルグ板の分類**：ChMate内部のHTTP形式の板IDも認識し、爆サイ・ふたば・あにまんと同じ標準のサイト別項目へ分類。「その他」に入る問題を修正しました。

- **更新内容の日本語化**：MorpheとGitHubの公開文を日本語の説明に統一。アプリ内では過去の英語のコミット説明も日本語で表示し、コミットへのリンクは保持します。

## 安定版1.24.1からの全差分

### 追加機能一覧

#### 1.25.0

- **外部掲示板**：爆サイ・ふたば・あにまんをChMate標準の掲示板設定・板一覧・スレ一覧・レス表示へ追加。サイト別の板一覧、検索して板を追加する操作、板・スレURLの手動登録に対応しました。
- **外部掲示板**：外部板の元URLを開く・コピーする操作を追加。アプリ内のURLを共有時に元サイトのURLへ戻し、あにまんのスレ／レス指定URLとカテゴリ判定を改善しました。
- **外部掲示板**：爆サイ・ふたばの板別スレ一覧表示件数を1～500件で設定できるようにしました。爆サイの公開ページ取得時のアプリ識別情報とモバイルページの補完取得を修正しました。
- **外部掲示板**：外部板のスレ作成日時と勢いを表示。スレ情報ポップアップの日付が2263年などになる問題を修正しました。
- **外部掲示板**：エッヂを標準の掲示板設定へ追加。エッヂの板ページを単一板のメニューとして扱い、スレタイトルやJavaScriptが板名・カテゴリになる問題を修正しました。
- **画像・動画**：スレ一覧にスレ冒頭の画像・動画サムネイルを表示する設定を追加。初期OFF、サイズ24～96dp、1スレ最大1～4枚、表示しない板の検索・選択に対応します。
- **画像・動画**：画像取得のレート制限対象を任意ドメインで追加・削除可能にしました。対象へのサムネイル取得間隔、HTTP 429時の待機、キャッシュの再利用を改善しました。
- **画像・動画**：専用動画ビューアの横画面でシステムバーを隠す設定を追加。動画・GIFの保存操作、文字・絵文字の表示、プレビューと分割サムネイルを改善しました。
- **NG・文字列置換**：登録画像と一致するレスを通常の「あぼーん」として表示する機能を追加。画像の複数選択、画像URLからの追加、4段階の判定レベル、一致枚数1～10枚を設定できます。
- **NG・文字列置換**：ChMateがコピペ省略と判定したレスを透明あぼーんにする独立した設定を追加しました。
- **NG・文字列置換**：ReplaceTxtの正規表現置換に対応。通常置換の大小文字切替、`<rx>`／`<rx2>`、キャプチャ参照を使えます。表示本文の置換と、保存DAT・投稿本文の処理を分離しました。
- **NG・文字列置換**：共有NGの受信条件を端末内で編集可能にし、固定ラベルや広すぎる正規表現による誤判定を抑えました。取得済み共有NGデータの整理を追加しました。
- **検索・記者ID**：記者ID・スレ名を開始日／終了日の範囲で検索する機能を追加。日付の範囲・カレンダー・前半4文字／後半4文字の切替と、元の記者IDの保持を改善しました。
- **検索・記者ID**：kenmo.orgの記者IDを板ごとに保存・復元。エッヂの情報と混ざらないようにし、記者IDだけをNGへ登録する操作に対応しました。
- **履歴・新着通知・投稿**：履歴ポップアップに更新「対象」タブと新着レス数を追加。左右フリック・タブ色・星ランク色・小さな板名・長押しメニューを、標準のスレ履歴と揃えました。
- **履歴・新着通知・投稿**：IP表示スレへの投稿前確認をWi-Fi／モバイル回線別に設定可能にしました。
- **設定・保存・共有**：本文中の「Haiagaru.設定.…」をタップして該当設定を開く・切り替える機能と、設定リンクの作成・確認画面を追加。191を含む対応版でリンク操作を修正しました。
- **設定・保存・共有**：基本設定に機能のオン／オフと更新履歴の画面を追加。リリース時のCHANGELOGをアプリへ自動反映するようにしました。

#### 1.26.0

- **設定・板一覧・更新履歴**：kenmo.orgのBBSMENUを標準の掲示板設定へ追加。メニューに含まれる00c.orgの板も取得対象です。

#### 1.27.0

- **設定・検索・更新履歴**：設定検索の別表記対応と、GitHubからの更新履歴取得・安定版／開発版の表示切替を追加。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」を配置しました。

### 変更・修正した機能一覧

#### 1.25.0

- **外部掲示板**：各サイトのページ送り、本文・レス番号・タイトル・画像の変換を改善。爆サイのPC／モバイル／求人形式と関連ニュース一覧、ふたばの長いスレタイトル、あにまんのモバイル形式・複数ページに対応しました。
- **外部掲示板**：外部板の投稿結果・確認画面・返信後の画面終了を改善。失敗した下書きを保持し、元サイトの認証案内・空のページ・取得エラーを扱う処理を修正しました。
- **外部掲示板**：あにまんのYouTube・Xリンクカード、過去ログ画像、元画像URL、段落・空行、被返信リンクの扱いを修正。家庭用ゲーム板を補完し、板名を「家庭用ゲーム」に修正しました。
- **外部掲示板**：「使用する」がOFFのサイトを板一覧へ追加しないよう修正。ローカルの外部板ゲートウェイがHTTPSへ誤変換される問題と、板一覧の更新通知・読み込みを修正しました。
- **画像・動画**：あにまんのカテゴリ、ふたばのimg／may、エッヂ、5chのサムネイル取得と板の識別を改善。サムネイル設定のサイズ・枚数バーが操作できない問題と、スレタイへの画像の重なりを修正しました。
- **画像・動画**：UA変更時のCatbox画像、ImgurアルバムURLの拡張子付き形式、リンク先の画像プレビュー取得を修正。画像取得用VPN経路にも対応しました。
- **画像・動画**：標準画像プレビューの左右移動を改善。242では通常画像のページ移動を標準pagerで処理し、全レスのメディア移動・GIF・動画との混在表示を調整しました。
- **画像・動画**：ミュート中の動画・GIFやサムネイル取得で、他アプリのバックグラウンド音声を止める問題を修正しました。
- **NG・文字列置換**：登録画像NGのステータスバーとの重なりとスイッチ操作を修正。SAFの保存先設定がなくてもURLから画像を登録できます。後方のレスも判定対象にする処理を改善しました。
- **NG・文字列置換**：共有NGサーバーの応答待機と受信タイムアウト時の再試行を改善。審査の重複実行を防ぎ、確定済み配信データの再利用を改善しました。
- **検索・記者ID**：記者IDをレスメニュー／NG Threadsに表示する設定と、板のスレ一覧に表示する設定を分けました。開始日・終了日の不要なA／B表記を削除しました。
- **検索・記者ID**：スレ内検索で、ワッチョイの閉じ括弧を含む指定に対応。検索対象の本文・名前・ID・ワッチョイと、ヘッダー日時の除外を調整しました。
- **検索・記者ID**：記者ID付き履歴の保存を変更分のまとめ書きへ移し、再表示時のメモリ使用・大量の設定保存を抑えました。
- **履歴・新着通知・投稿**：登録スレの新着通知、投稿後の自動監視、返信限定通知、監視期限、停止・再開・登録一覧を改善。2時間／3時間／任意の期限指定、したらば、通知から対象レスへ移動する処理にも対応しました。
- **履歴・新着通知・投稿**：監視で必要な新着DATを取得し、既読になったレスとChMate標準の返信通知との重複通知を抑えました。191の投稿後更新と通知からの復帰を修正しました。
- **履歴・新着通知・投稿**：更新ボタン長押しによる既読スレ削除を切替可能にし、スレが多い場合に削除ボタンが見えなくなる問題を修正しました。
- **履歴・新着通知・投稿**：HOME更新時に閲覧位置を保持し、スクロール位置のリセットと板一覧の更新処理を修正しました。
- **履歴・新着通知・投稿**：投稿時の文字化け記号や数値参照の扱いを修正し、下書き・本文の他の部分を保持するよう調整しました。
- **設定・保存・共有**：ツールバー画像の大きさを制限して内蔵アイコンを調整。導入時の既定画像とアプリ内で変更した画像の扱いを修正しました。
- **設定・保存・共有**：バックアップXMLの形式を統一して復元処理を修正。過去ログ取得時に絵文字・補助漢字・特殊文字が欠落する問題を修正しました。
- **設定・保存・共有**：パッケージ名を変更したChMateで「datで共有」を選ぶとクラッシュする問題を修正しました。
- **設定・保存・共有**：README・設定リンク一覧・外部板・文字列置換・動画・通知などの個別ガイドを更新しました。

#### 1.26.0

- **設定・板一覧・更新履歴**：エッヂの板一覧を公開ページから直接取得する方式に変更しました。
- **設定・板一覧・更新履歴**：エッヂ・けんも板・爆サイ・ふたば・あにまんは未設定時に初期ON。保存済みのサイト別OFF設定は引き継ぎます。
- **設定・板一覧・更新履歴**：更新履歴の機能スイッチをそれぞれの設定カテゴリにも配置。画像NG、文字列置換、記者ID検索、動画の横画面表示などを同じ値で切り替えられるようにしました。
- **設定・板一覧・更新履歴**：スレ一覧サムネイルの設定を「画像・動画」へ移し、更新履歴を見出し・箇条書き・リンク付きで表示するよう改善しました。

#### 1.27.0

- **設定・検索・更新履歴**：Morpheの更新履歴を、この1.24.1以降の安定版差分一覧へ更新しました。
- **スレ内検索**：「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」の検索で共通の「ﾜｯﾁｮｲ」だけに一致する問題を修正。識別文字列を含む条件すべてへ一致するレスに絞り、閉じ括弧と部分指定も扱います。
- **更新履歴の表示**：更新履歴をバージョン単位で開閉できる表示へ変更。安定版を初期表示し、謝辞・配布案内の繰り返しを省いて、見出し・箇条書き・リンク・段落を読みやすくしました。

#### 1.27.1

- **エッヂの板一覧**：見出しと板リンクを同じ行に出力してカテゴリが欠ける問題を修正。「無題」や空のカテゴリを「エッヂ」へ補正し、既存の板ID・ログを保持します。
- **オルグ板の表示名**：kenmo.org／00c.orgの標準掲示板設定・サイト別グループを「オルグ板」に統一。旧名の設定リンクと、ドメイン名からの設定検索にも対応します。

- **共有NGの必要な報告数**：初期値を2に変更。現在1の設定は一度だけ2へ移行し、2以上の設定は保持します。移行後は手動で1にも変更できます。

#### 1.27.3

- **更新履歴の配置・設定**：Haiagaru設定トップの共有・読み込みボタンより上へ移動。一括の機能オン・オフ欄を廃止し、追加・拡充されたバージョンの詳細内に、その版の設定スイッチと設定ボタンを表示します。
- **エッヂ・オルグ板の分類**：ChMate内部のHTTP形式の板IDも認識し、爆サイ・ふたば・あにまんと同じ標準のサイト別項目へ分類。「その他」に入る問題を修正しました。

- **更新内容の日本語化**：MorpheとGitHubの公開文を日本語の説明に統一。アプリ内では過去の英語のコミット説明も日本語で表示し、コミットへのリンクは保持します。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.27.2 (2026-11-13)

## 今回の変更

- **更新履歴の配置・設定**：Haiagaru設定トップの共有・読み込みボタンより上へ移動。一括の機能オン・オフ欄を廃止し、追加・拡充されたバージョンの詳細内に、その版の設定スイッチと設定ボタンを表示します。
- **エッヂ・オルグ板の分類**：ChMate内部のHTTP形式の板IDも認識し、爆サイ・ふたば・あにまんと同じ標準のサイト別項目へ分類。「その他」に入る問題を修正しました。

- **更新内容の日本語化**：MorpheとGitHubの公開文を日本語の説明に統一。アプリ内では過去の英語のコミット説明も日本語で表示し、コミットへのリンクは保持します。

## 安定版1.24.1からの全差分

### 追加機能一覧

#### 1.25.0

- **外部掲示板**：爆サイ・ふたば・あにまんをChMate標準の掲示板設定・板一覧・スレ一覧・レス表示へ追加。サイト別の板一覧、検索して板を追加する操作、板・スレURLの手動登録に対応しました。
- **外部掲示板**：外部板の元URLを開く・コピーする操作を追加。アプリ内のURLを共有時に元サイトのURLへ戻し、あにまんのスレ／レス指定URLとカテゴリ判定を改善しました。
- **外部掲示板**：爆サイ・ふたばの板別スレ一覧表示件数を1～500件で設定できるようにしました。爆サイの公開ページ取得時のアプリ識別情報とモバイルページの補完取得を修正しました。
- **外部掲示板**：外部板のスレ作成日時と勢いを表示。スレ情報ポップアップの日付が2263年などになる問題を修正しました。
- **外部掲示板**：エッヂを標準の掲示板設定へ追加。エッヂの板ページを単一板のメニューとして扱い、スレタイトルやJavaScriptが板名・カテゴリになる問題を修正しました。
- **画像・動画**：スレ一覧にスレ冒頭の画像・動画サムネイルを表示する設定を追加。初期OFF、サイズ24～96dp、1スレ最大1～4枚、表示しない板の検索・選択に対応します。
- **画像・動画**：画像取得のレート制限対象を任意ドメインで追加・削除可能にしました。対象へのサムネイル取得間隔、HTTP 429時の待機、キャッシュの再利用を改善しました。
- **画像・動画**：専用動画ビューアの横画面でシステムバーを隠す設定を追加。動画・GIFの保存操作、文字・絵文字の表示、プレビューと分割サムネイルを改善しました。
- **NG・文字列置換**：登録画像と一致するレスを通常の「あぼーん」として表示する機能を追加。画像の複数選択、画像URLからの追加、4段階の判定レベル、一致枚数1～10枚を設定できます。
- **NG・文字列置換**：ChMateがコピペ省略と判定したレスを透明あぼーんにする独立した設定を追加しました。
- **NG・文字列置換**：ReplaceTxtの正規表現置換に対応。通常置換の大小文字切替、`<rx>`／`<rx2>`、キャプチャ参照を使えます。表示本文の置換と、保存DAT・投稿本文の処理を分離しました。
- **NG・文字列置換**：共有NGの受信条件を端末内で編集可能にし、固定ラベルや広すぎる正規表現による誤判定を抑えました。取得済み共有NGデータの整理を追加しました。
- **検索・記者ID**：記者ID・スレ名を開始日／終了日の範囲で検索する機能を追加。日付の範囲・カレンダー・前半4文字／後半4文字の切替と、元の記者IDの保持を改善しました。
- **検索・記者ID**：kenmo.orgの記者IDを板ごとに保存・復元。エッヂの情報と混ざらないようにし、記者IDだけをNGへ登録する操作に対応しました。
- **履歴・新着通知・投稿**：履歴ポップアップに更新「対象」タブと新着レス数を追加。左右フリック・タブ色・星ランク色・小さな板名・長押しメニューを、標準のスレ履歴と揃えました。
- **履歴・新着通知・投稿**：IP表示スレへの投稿前確認をWi-Fi／モバイル回線別に設定可能にしました。
- **設定・保存・共有**：本文中の「Haiagaru.設定.…」をタップして該当設定を開く・切り替える機能と、設定リンクの作成・確認画面を追加。191を含む対応版でリンク操作を修正しました。
- **設定・保存・共有**：基本設定に機能のオン／オフと更新履歴の画面を追加。リリース時のCHANGELOGをアプリへ自動反映するようにしました。

#### 1.26.0

- **設定・板一覧・更新履歴**：kenmo.orgのBBSMENUを標準の掲示板設定へ追加。メニューに含まれる00c.orgの板も取得対象です。

#### 1.27.0

- **設定・検索・更新履歴**：設定検索の別表記対応と、GitHubからの更新履歴取得・安定版／開発版の表示切替を追加。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」を配置しました。

### 変更・修正した機能一覧

#### 1.25.0

- **外部掲示板**：各サイトのページ送り、本文・レス番号・タイトル・画像の変換を改善。爆サイのPC／モバイル／求人形式と関連ニュース一覧、ふたばの長いスレタイトル、あにまんのモバイル形式・複数ページに対応しました。
- **外部掲示板**：外部板の投稿結果・確認画面・返信後の画面終了を改善。失敗した下書きを保持し、元サイトの認証案内・空のページ・取得エラーを扱う処理を修正しました。
- **外部掲示板**：あにまんのYouTube・Xリンクカード、過去ログ画像、元画像URL、段落・空行、被返信リンクの扱いを修正。家庭用ゲーム板を補完し、板名を「家庭用ゲーム」に修正しました。
- **外部掲示板**：「使用する」がOFFのサイトを板一覧へ追加しないよう修正。ローカルの外部板ゲートウェイがHTTPSへ誤変換される問題と、板一覧の更新通知・読み込みを修正しました。
- **画像・動画**：あにまんのカテゴリ、ふたばのimg／may、エッヂ、5chのサムネイル取得と板の識別を改善。サムネイル設定のサイズ・枚数バーが操作できない問題と、スレタイへの画像の重なりを修正しました。
- **画像・動画**：UA変更時のCatbox画像、ImgurアルバムURLの拡張子付き形式、リンク先の画像プレビュー取得を修正。画像取得用VPN経路にも対応しました。
- **画像・動画**：標準画像プレビューの左右移動を改善。242では通常画像のページ移動を標準pagerで処理し、全レスのメディア移動・GIF・動画との混在表示を調整しました。
- **画像・動画**：ミュート中の動画・GIFやサムネイル取得で、他アプリのバックグラウンド音声を止める問題を修正しました。
- **NG・文字列置換**：登録画像NGのステータスバーとの重なりとスイッチ操作を修正。SAFの保存先設定がなくてもURLから画像を登録できます。後方のレスも判定対象にする処理を改善しました。
- **NG・文字列置換**：共有NGサーバーの応答待機と受信タイムアウト時の再試行を改善。審査の重複実行を防ぎ、確定済み配信データの再利用を改善しました。
- **検索・記者ID**：記者IDをレスメニュー／NG Threadsに表示する設定と、板のスレ一覧に表示する設定を分けました。開始日・終了日の不要なA／B表記を削除しました。
- **検索・記者ID**：スレ内検索で、ワッチョイの閉じ括弧を含む指定に対応。検索対象の本文・名前・ID・ワッチョイと、ヘッダー日時の除外を調整しました。
- **検索・記者ID**：記者ID付き履歴の保存を変更分のまとめ書きへ移し、再表示時のメモリ使用・大量の設定保存を抑えました。
- **履歴・新着通知・投稿**：登録スレの新着通知、投稿後の自動監視、返信限定通知、監視期限、停止・再開・登録一覧を改善。2時間／3時間／任意の期限指定、したらば、通知から対象レスへ移動する処理にも対応しました。
- **履歴・新着通知・投稿**：監視で必要な新着DATを取得し、既読になったレスとChMate標準の返信通知との重複通知を抑えました。191の投稿後更新と通知からの復帰を修正しました。
- **履歴・新着通知・投稿**：更新ボタン長押しによる既読スレ削除を切替可能にし、スレが多い場合に削除ボタンが見えなくなる問題を修正しました。
- **履歴・新着通知・投稿**：HOME更新時に閲覧位置を保持し、スクロール位置のリセットと板一覧の更新処理を修正しました。
- **履歴・新着通知・投稿**：投稿時の文字化け記号や数値参照の扱いを修正し、下書き・本文の他の部分を保持するよう調整しました。
- **設定・保存・共有**：ツールバー画像の大きさを制限して内蔵アイコンを調整。導入時の既定画像とアプリ内で変更した画像の扱いを修正しました。
- **設定・保存・共有**：バックアップXMLの形式を統一して復元処理を修正。過去ログ取得時に絵文字・補助漢字・特殊文字が欠落する問題を修正しました。
- **設定・保存・共有**：パッケージ名を変更したChMateで「datで共有」を選ぶとクラッシュする問題を修正しました。
- **設定・保存・共有**：README・設定リンク一覧・外部板・文字列置換・動画・通知などの個別ガイドを更新しました。

#### 1.26.0

- **設定・板一覧・更新履歴**：エッヂの板一覧を公開ページから直接取得する方式に変更しました。
- **設定・板一覧・更新履歴**：エッヂ・けんも板・爆サイ・ふたば・あにまんは未設定時に初期ON。保存済みのサイト別OFF設定は引き継ぎます。
- **設定・板一覧・更新履歴**：更新履歴の機能スイッチをそれぞれの設定カテゴリにも配置。画像NG、文字列置換、記者ID検索、動画の横画面表示などを同じ値で切り替えられるようにしました。
- **設定・板一覧・更新履歴**：スレ一覧サムネイルの設定を「画像・動画」へ移し、更新履歴を見出し・箇条書き・リンク付きで表示するよう改善しました。

#### 1.27.0

- **設定・検索・更新履歴**：Morpheの更新履歴を、この1.24.1以降の安定版差分一覧へ更新しました。
- **スレ内検索**：「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」の検索で共通の「ﾜｯﾁｮｲ」だけに一致する問題を修正。識別文字列を含む条件すべてへ一致するレスに絞り、閉じ括弧と部分指定も扱います。
- **更新履歴の表示**：更新履歴をバージョン単位で開閉できる表示へ変更。安定版を初期表示し、謝辞・配布案内の繰り返しを省いて、見出し・箇条書き・リンク・段落を読みやすくしました。

#### 1.27.1

- **エッヂの板一覧**：見出しと板リンクを同じ行に出力してカテゴリが欠ける問題を修正。「無題」や空のカテゴリを「エッヂ」へ補正し、既存の板ID・ログを保持します。
- **オルグ板の表示名**：kenmo.org／00c.orgの標準掲示板設定・サイト別グループを「オルグ板」に統一。旧名の設定リンクと、ドメイン名からの設定検索にも対応します。

- **共有NGの必要な報告数**：初期値を2に変更。現在1の設定は一度だけ2へ移行し、2以上の設定は保持します。移行後は手動で1にも変更できます。

#### 1.27.2

- **更新履歴の配置・設定**：Haiagaru設定トップの共有・読み込みボタンより上へ移動。一括の機能オン・オフ欄を廃止し、追加・拡充されたバージョンの詳細内に、その版の設定スイッチと設定ボタンを表示します。
- **エッヂ・オルグ板の分類**：ChMate内部のHTTP形式の板IDも認識し、爆サイ・ふたば・あにまんと同じ標準のサイト別項目へ分類。「その他」に入る問題を修正しました。

- **更新内容の日本語化**：MorpheとGitHubの公開文を日本語の説明に統一。アプリ内では過去の英語のコミット説明も日本語で表示し、コミットへのリンクは保持します。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

# Haiagaru 1.27.2-dev.1 (2026-11-13)

## 今回の変更

- **更新履歴の配置・設定**：Haiagaru設定トップの共有・読み込みボタンより上へ移動。一括の機能オン・オフ欄を廃止し、追加・拡充されたバージョンの詳細内に、その版の設定スイッチと設定ボタンを表示します。
- **エッヂ・オルグ板の分類**：ChMate内部のHTTP形式の板IDも認識し、爆サイ・ふたば・あにまんと同じ標準のサイト別項目へ分類。「その他」に入る問題を修正しました。

## 安定版1.24.1からの全差分

### 追加機能一覧

#### 1.25.0

- **外部掲示板**：爆サイ・ふたば・あにまんをChMate標準の掲示板設定・板一覧・スレ一覧・レス表示へ追加。サイト別の板一覧、検索して板を追加する操作、板・スレURLの手動登録に対応しました。
- **外部掲示板**：外部板の元URLを開く・コピーする操作を追加。アプリ内のURLを共有時に元サイトのURLへ戻し、あにまんのスレ／レス指定URLとカテゴリ判定を改善しました。
- **外部掲示板**：爆サイ・ふたばの板別スレ一覧表示件数を1～500件で設定できるようにしました。爆サイの公開ページ取得時のアプリ識別情報とモバイルページの補完取得を修正しました。
- **外部掲示板**：外部板のスレ作成日時と勢いを表示。スレ情報ポップアップの日付が2263年などになる問題を修正しました。
- **外部掲示板**：エッヂを標準の掲示板設定へ追加。エッヂの板ページを単一板のメニューとして扱い、スレタイトルやJavaScriptが板名・カテゴリになる問題を修正しました。
- **画像・動画**：スレ一覧にスレ冒頭の画像・動画サムネイルを表示する設定を追加。初期OFF、サイズ24～96dp、1スレ最大1～4枚、表示しない板の検索・選択に対応します。
- **画像・動画**：画像取得のレート制限対象を任意ドメインで追加・削除可能にしました。対象へのサムネイル取得間隔、HTTP 429時の待機、キャッシュの再利用を改善しました。
- **画像・動画**：専用動画ビューアの横画面でシステムバーを隠す設定を追加。動画・GIFの保存操作、文字・絵文字の表示、プレビューと分割サムネイルを改善しました。
- **NG・文字列置換**：登録画像と一致するレスを通常の「あぼーん」として表示する機能を追加。画像の複数選択、画像URLからの追加、4段階の判定レベル、一致枚数1～10枚を設定できます。
- **NG・文字列置換**：ChMateがコピペ省略と判定したレスを透明あぼーんにする独立した設定を追加しました。
- **NG・文字列置換**：ReplaceTxtの正規表現置換に対応。通常置換の大小文字切替、`<rx>`／`<rx2>`、キャプチャ参照を使えます。表示本文の置換と、保存DAT・投稿本文の処理を分離しました。
- **NG・文字列置換**：共有NGの受信条件を端末内で編集可能にし、固定ラベルや広すぎる正規表現による誤判定を抑えました。取得済み共有NGデータの整理を追加しました。
- **検索・記者ID**：記者ID・スレ名を開始日／終了日の範囲で検索する機能を追加。日付の範囲・カレンダー・前半4文字／後半4文字の切替と、元の記者IDの保持を改善しました。
- **検索・記者ID**：kenmo.orgの記者IDを板ごとに保存・復元。エッヂの情報と混ざらないようにし、記者IDだけをNGへ登録する操作に対応しました。
- **履歴・新着通知・投稿**：履歴ポップアップに更新「対象」タブと新着レス数を追加。左右フリック・タブ色・星ランク色・小さな板名・長押しメニューを、標準のスレ履歴と揃えました。
- **履歴・新着通知・投稿**：IP表示スレへの投稿前確認をWi-Fi／モバイル回線別に設定可能にしました。
- **設定・保存・共有**：本文中の「Haiagaru.設定.…」をタップして該当設定を開く・切り替える機能と、設定リンクの作成・確認画面を追加。191を含む対応版でリンク操作を修正しました。
- **設定・保存・共有**：基本設定に機能のオン／オフと更新履歴の画面を追加。リリース時のCHANGELOGをアプリへ自動反映するようにしました。

#### 1.26.0

- **設定・板一覧・更新履歴**：kenmo.orgのBBSMENUを標準の掲示板設定へ追加。メニューに含まれる00c.orgの板も取得対象です。

#### 1.27.0

- **設定・検索・更新履歴**：設定検索の別表記対応と、GitHubからの更新履歴取得・安定版／開発版の表示切替を追加。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」を配置しました。

### 変更・修正した機能一覧

#### 1.25.0

- **外部掲示板**：各サイトのページ送り、本文・レス番号・タイトル・画像の変換を改善。爆サイのPC／モバイル／求人形式と関連ニュース一覧、ふたばの長いスレタイトル、あにまんのモバイル形式・複数ページに対応しました。
- **外部掲示板**：外部板の投稿結果・確認画面・返信後の画面終了を改善。失敗した下書きを保持し、元サイトの認証案内・空のページ・取得エラーを扱う処理を修正しました。
- **外部掲示板**：あにまんのYouTube・Xリンクカード、過去ログ画像、元画像URL、段落・空行、被返信リンクの扱いを修正。家庭用ゲーム板を補完し、板名を「家庭用ゲーム」に修正しました。
- **外部掲示板**：「使用する」がOFFのサイトを板一覧へ追加しないよう修正。ローカルの外部板ゲートウェイがHTTPSへ誤変換される問題と、板一覧の更新通知・読み込みを修正しました。
- **画像・動画**：あにまんのカテゴリ、ふたばのimg／may、エッヂ、5chのサムネイル取得と板の識別を改善。サムネイル設定のサイズ・枚数バーが操作できない問題と、スレタイへの画像の重なりを修正しました。
- **画像・動画**：UA変更時のCatbox画像、ImgurアルバムURLの拡張子付き形式、リンク先の画像プレビュー取得を修正。画像取得用VPN経路にも対応しました。
- **画像・動画**：標準画像プレビューの左右移動を改善。242では通常画像のページ移動を標準pagerで処理し、全レスのメディア移動・GIF・動画との混在表示を調整しました。
- **画像・動画**：ミュート中の動画・GIFやサムネイル取得で、他アプリのバックグラウンド音声を止める問題を修正しました。
- **NG・文字列置換**：登録画像NGのステータスバーとの重なりとスイッチ操作を修正。SAFの保存先設定がなくてもURLから画像を登録できます。後方のレスも判定対象にする処理を改善しました。
- **NG・文字列置換**：共有NGサーバーの応答待機と受信タイムアウト時の再試行を改善。審査の重複実行を防ぎ、確定済み配信データの再利用を改善しました。
- **検索・記者ID**：記者IDをレスメニュー／NG Threadsに表示する設定と、板のスレ一覧に表示する設定を分けました。開始日・終了日の不要なA／B表記を削除しました。
- **検索・記者ID**：スレ内検索で、ワッチョイの閉じ括弧を含む指定に対応。検索対象の本文・名前・ID・ワッチョイと、ヘッダー日時の除外を調整しました。
- **検索・記者ID**：記者ID付き履歴の保存を変更分のまとめ書きへ移し、再表示時のメモリ使用・大量の設定保存を抑えました。
- **履歴・新着通知・投稿**：登録スレの新着通知、投稿後の自動監視、返信限定通知、監視期限、停止・再開・登録一覧を改善。2時間／3時間／任意の期限指定、したらば、通知から対象レスへ移動する処理にも対応しました。
- **履歴・新着通知・投稿**：監視で必要な新着DATを取得し、既読になったレスとChMate標準の返信通知との重複通知を抑えました。191の投稿後更新と通知からの復帰を修正しました。
- **履歴・新着通知・投稿**：更新ボタン長押しによる既読スレ削除を切替可能にし、スレが多い場合に削除ボタンが見えなくなる問題を修正しました。
- **履歴・新着通知・投稿**：HOME更新時に閲覧位置を保持し、スクロール位置のリセットと板一覧の更新処理を修正しました。
- **履歴・新着通知・投稿**：投稿時の文字化け記号や数値参照の扱いを修正し、下書き・本文の他の部分を保持するよう調整しました。
- **設定・保存・共有**：ツールバー画像の大きさを制限して内蔵アイコンを調整。導入時の既定画像とアプリ内で変更した画像の扱いを修正しました。
- **設定・保存・共有**：バックアップXMLの形式を統一して復元処理を修正。過去ログ取得時に絵文字・補助漢字・特殊文字が欠落する問題を修正しました。
- **設定・保存・共有**：パッケージ名を変更したChMateで「datで共有」を選ぶとクラッシュする問題を修正しました。
- **設定・保存・共有**：README・設定リンク一覧・外部板・文字列置換・動画・通知などの個別ガイドを更新しました。

#### 1.26.0

- **設定・板一覧・更新履歴**：エッヂの板一覧を公開ページから直接取得する方式に変更しました。
- **設定・板一覧・更新履歴**：エッヂ・けんも板・爆サイ・ふたば・あにまんは未設定時に初期ON。保存済みのサイト別OFF設定は引き継ぎます。
- **設定・板一覧・更新履歴**：更新履歴の機能スイッチをそれぞれの設定カテゴリにも配置。画像NG、文字列置換、記者ID検索、動画の横画面表示などを同じ値で切り替えられるようにしました。
- **設定・板一覧・更新履歴**：スレ一覧サムネイルの設定を「画像・動画」へ移し、更新履歴を見出し・箇条書き・リンク付きで表示するよう改善しました。

#### 1.27.0

- **設定・検索・更新履歴**：Morpheの更新履歴を、この1.24.1以降の安定版差分一覧へ更新しました。
- **スレ内検索**：「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」の検索で共通の「ﾜｯﾁｮｲ」だけに一致する問題を修正。識別文字列を含む条件すべてへ一致するレスに絞り、閉じ括弧と部分指定も扱います。
- **更新履歴の表示**：更新履歴をバージョン単位で開閉できる表示へ変更。安定版を初期表示し、謝辞・配布案内の繰り返しを省いて、見出し・箇条書き・リンク・段落を読みやすくしました。

#### 1.27.1

- **エッヂの板一覧**：見出しと板リンクを同じ行に出力してカテゴリが欠ける問題を修正。「無題」や空のカテゴリを「エッヂ」へ補正し、既存の板ID・ログを保持します。
- **オルグ板の表示名**：kenmo.org／00c.orgの標準掲示板設定・サイト別グループを「オルグ板」に統一。旧名の設定リンクと、ドメイン名からの設定検索にも対応します。

- **共有NGの必要な報告数**：初期値を2に変更。現在1の設定は一度だけ2へ移行し、2以上の設定は保持します。移行後は手動で1にも変更できます。

#### 1.27.2-dev.1

- **更新履歴の配置・設定**：Haiagaru設定トップの共有・読み込みボタンより上へ移動。一括の機能オン・オフ欄を廃止し、追加・拡充されたバージョンの詳細内に、その版の設定スイッチと設定ボタンを表示します。
- **エッヂ・オルグ板の分類**：ChMate内部のHTTP形式の板IDも認識し、爆サイ・ふたば・あにまんと同じ標準のサイト別項目へ分類。「その他」に入る問題を修正しました。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** place feature controls in release history and classify native sites ([6f3a388](https://github.com/areteruhiro/Haiagaru-Morphe/commit/6f3a388dedeb1a0c564acc4dec9735be0ecf40f5))

# Haiagaru 1.27.1 (2026-11-13)

## 今回の変更

- **共有NGの必要な報告数**：初期値を2に変更。現在1の設定は一度だけ2へ移行し、2以上の設定は保持します。移行後は手動で1にも変更できます。

- エッヂの「板一覧を取得/更新」でカテゴリが読み取れず「無題」フォルダへ入る問題を修正しました。ChMateの読取形式に合わせて見出しと板リンクを別の行にし、保存済みの空・無題カテゴリも表示時に「エッヂ」へ補正します。
- kenmo.org／00c.orgの掲示板設定とサイト別一覧の表示名を「オルグ板」に変更しました。既存の使用設定・板ID・URLを引き継ぎ、旧名やドメイン名でも設定を検索できます。

## 安定版1.24.1からの全差分

### 追加機能一覧

#### 1.25.0

- **外部掲示板**：爆サイ・ふたば・あにまんをChMate標準の掲示板設定・板一覧・スレ一覧・レス表示へ追加。サイト別の板一覧、検索して板を追加する操作、板・スレURLの手動登録に対応しました。
- **外部掲示板**：外部板の元URLを開く・コピーする操作を追加。アプリ内のURLを共有時に元サイトのURLへ戻し、あにまんのスレ／レス指定URLとカテゴリ判定を改善しました。
- **外部掲示板**：爆サイ・ふたばの板別スレ一覧表示件数を1～500件で設定できるようにしました。爆サイの公開ページ取得時のアプリ識別情報とモバイルページの補完取得を修正しました。
- **外部掲示板**：外部板のスレ作成日時と勢いを表示。スレ情報ポップアップの日付が2263年などになる問題を修正しました。
- **外部掲示板**：エッヂを標準の掲示板設定へ追加。エッヂの板ページを単一板のメニューとして扱い、スレタイトルやJavaScriptが板名・カテゴリになる問題を修正しました。
- **画像・動画**：スレ一覧にスレ冒頭の画像・動画サムネイルを表示する設定を追加。初期OFF、サイズ24～96dp、1スレ最大1～4枚、表示しない板の検索・選択に対応します。
- **画像・動画**：画像取得のレート制限対象を任意ドメインで追加・削除可能にしました。対象へのサムネイル取得間隔、HTTP 429時の待機、キャッシュの再利用を改善しました。
- **画像・動画**：専用動画ビューアの横画面でシステムバーを隠す設定を追加。動画・GIFの保存操作、文字・絵文字の表示、プレビューと分割サムネイルを改善しました。
- **NG・文字列置換**：登録画像と一致するレスを通常の「あぼーん」として表示する機能を追加。画像の複数選択、画像URLからの追加、4段階の判定レベル、一致枚数1～10枚を設定できます。
- **NG・文字列置換**：ChMateがコピペ省略と判定したレスを透明あぼーんにする独立した設定を追加しました。
- **NG・文字列置換**：ReplaceTxtの正規表現置換に対応。通常置換の大小文字切替、`<rx>`／`<rx2>`、キャプチャ参照を使えます。表示本文の置換と、保存DAT・投稿本文の処理を分離しました。
- **NG・文字列置換**：共有NGの受信条件を端末内で編集可能にし、固定ラベルや広すぎる正規表現による誤判定を抑えました。取得済み共有NGデータの整理を追加しました。
- **検索・記者ID**：記者ID・スレ名を開始日／終了日の範囲で検索する機能を追加。日付の範囲・カレンダー・前半4文字／後半4文字の切替と、元の記者IDの保持を改善しました。
- **検索・記者ID**：kenmo.orgの記者IDを板ごとに保存・復元。エッヂの情報と混ざらないようにし、記者IDだけをNGへ登録する操作に対応しました。
- **履歴・新着通知・投稿**：履歴ポップアップに更新「対象」タブと新着レス数を追加。左右フリック・タブ色・星ランク色・小さな板名・長押しメニューを、標準のスレ履歴と揃えました。
- **履歴・新着通知・投稿**：IP表示スレへの投稿前確認をWi-Fi／モバイル回線別に設定可能にしました。
- **設定・保存・共有**：本文中の「Haiagaru.設定.…」をタップして該当設定を開く・切り替える機能と、設定リンクの作成・確認画面を追加。191を含む対応版でリンク操作を修正しました。
- **設定・保存・共有**：基本設定に機能のオン／オフと更新履歴の画面を追加。リリース時のCHANGELOGをアプリへ自動反映するようにしました。

#### 1.26.0

- **設定・板一覧・更新履歴**：kenmo.orgのBBSMENUを標準の掲示板設定へ追加。メニューに含まれる00c.orgの板も取得対象です。

#### 1.27.0

- **設定・検索・更新履歴**：設定検索の別表記対応と、GitHubからの更新履歴取得・安定版／開発版の表示切替を追加。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」を配置しました。

### 変更・修正した機能一覧

#### 1.25.0

- **外部掲示板**：各サイトのページ送り、本文・レス番号・タイトル・画像の変換を改善。爆サイのPC／モバイル／求人形式と関連ニュース一覧、ふたばの長いスレタイトル、あにまんのモバイル形式・複数ページに対応しました。
- **外部掲示板**：外部板の投稿結果・確認画面・返信後の画面終了を改善。失敗した下書きを保持し、元サイトの認証案内・空のページ・取得エラーを扱う処理を修正しました。
- **外部掲示板**：あにまんのYouTube・Xリンクカード、過去ログ画像、元画像URL、段落・空行、被返信リンクの扱いを修正。家庭用ゲーム板を補完し、板名を「家庭用ゲーム」に修正しました。
- **外部掲示板**：「使用する」がOFFのサイトを板一覧へ追加しないよう修正。ローカルの外部板ゲートウェイがHTTPSへ誤変換される問題と、板一覧の更新通知・読み込みを修正しました。
- **画像・動画**：あにまんのカテゴリ、ふたばのimg／may、エッヂ、5chのサムネイル取得と板の識別を改善。サムネイル設定のサイズ・枚数バーが操作できない問題と、スレタイへの画像の重なりを修正しました。
- **画像・動画**：UA変更時のCatbox画像、ImgurアルバムURLの拡張子付き形式、リンク先の画像プレビュー取得を修正。画像取得用VPN経路にも対応しました。
- **画像・動画**：標準画像プレビューの左右移動を改善。242では通常画像のページ移動を標準pagerで処理し、全レスのメディア移動・GIF・動画との混在表示を調整しました。
- **画像・動画**：ミュート中の動画・GIFやサムネイル取得で、他アプリのバックグラウンド音声を止める問題を修正しました。
- **NG・文字列置換**：登録画像NGのステータスバーとの重なりとスイッチ操作を修正。SAFの保存先設定がなくてもURLから画像を登録できます。後方のレスも判定対象にする処理を改善しました。
- **NG・文字列置換**：共有NGサーバーの応答待機と受信タイムアウト時の再試行を改善。審査の重複実行を防ぎ、確定済み配信データの再利用を改善しました。
- **検索・記者ID**：記者IDをレスメニュー／NG Threadsに表示する設定と、板のスレ一覧に表示する設定を分けました。開始日・終了日の不要なA／B表記を削除しました。
- **検索・記者ID**：スレ内検索で、ワッチョイの閉じ括弧を含む指定に対応。検索対象の本文・名前・ID・ワッチョイと、ヘッダー日時の除外を調整しました。
- **検索・記者ID**：記者ID付き履歴の保存を変更分のまとめ書きへ移し、再表示時のメモリ使用・大量の設定保存を抑えました。
- **履歴・新着通知・投稿**：登録スレの新着通知、投稿後の自動監視、返信限定通知、監視期限、停止・再開・登録一覧を改善。2時間／3時間／任意の期限指定、したらば、通知から対象レスへ移動する処理にも対応しました。
- **履歴・新着通知・投稿**：監視で必要な新着DATを取得し、既読になったレスとChMate標準の返信通知との重複通知を抑えました。191の投稿後更新と通知からの復帰を修正しました。
- **履歴・新着通知・投稿**：更新ボタン長押しによる既読スレ削除を切替可能にし、スレが多い場合に削除ボタンが見えなくなる問題を修正しました。
- **履歴・新着通知・投稿**：HOME更新時に閲覧位置を保持し、スクロール位置のリセットと板一覧の更新処理を修正しました。
- **履歴・新着通知・投稿**：投稿時の文字化け記号や数値参照の扱いを修正し、下書き・本文の他の部分を保持するよう調整しました。
- **設定・保存・共有**：ツールバー画像の大きさを制限して内蔵アイコンを調整。導入時の既定画像とアプリ内で変更した画像の扱いを修正しました。
- **設定・保存・共有**：バックアップXMLの形式を統一して復元処理を修正。過去ログ取得時に絵文字・補助漢字・特殊文字が欠落する問題を修正しました。
- **設定・保存・共有**：パッケージ名を変更したChMateで「datで共有」を選ぶとクラッシュする問題を修正しました。
- **設定・保存・共有**：README・設定リンク一覧・外部板・文字列置換・動画・通知などの個別ガイドを更新しました。

#### 1.26.0

- **設定・板一覧・更新履歴**：エッヂの板一覧を公開ページから直接取得する方式に変更しました。
- **設定・板一覧・更新履歴**：エッヂ・けんも板・爆サイ・ふたば・あにまんは未設定時に初期ON。保存済みのサイト別OFF設定は引き継ぎます。
- **設定・板一覧・更新履歴**：更新履歴の機能スイッチをそれぞれの設定カテゴリにも配置。画像NG、文字列置換、記者ID検索、動画の横画面表示などを同じ値で切り替えられるようにしました。
- **設定・板一覧・更新履歴**：スレ一覧サムネイルの設定を「画像・動画」へ移し、更新履歴を見出し・箇条書き・リンク付きで表示するよう改善しました。

#### 1.27.0

- **設定・検索・更新履歴**：Morpheの更新履歴を、この1.24.1以降の安定版差分一覧へ更新しました。
- **スレ内検索**：「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」の検索で共通の「ﾜｯﾁｮｲ」だけに一致する問題を修正。識別文字列を含む条件すべてへ一致するレスに絞り、閉じ括弧と部分指定も扱います。
- **更新履歴の表示**：更新履歴をバージョン単位で開閉できる表示へ変更。安定版を初期表示し、謝辞・配布案内の繰り返しを省いて、見出し・箇条書き・リンク・段落を読みやすくしました。

#### 1.27.1

- **エッヂの板一覧**：見出しと板リンクを同じ行に出力してカテゴリが欠ける問題を修正。「無題」や空のカテゴリを「エッヂ」へ補正し、既存の板ID・ログを保持します。
- **オルグ板の表示名**：kenmo.org／00c.orgの標準掲示板設定・サイト別グループを「オルグ板」に統一。旧名の設定リンクと、ドメイン名からの設定検索にも対応します。

- **共有NGの必要な報告数**：初期値を2に変更。現在1の設定は一度だけ2へ移行し、2以上の設定は保持します。移行後は手動で1にも変更できます。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** default shared NG to two reports and migrate existing settings ([24af95b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/24af95b5e0f6678cdb5404b9c88ba3d014935350))
* **chmate:** repair Edge folders and rename Org boards ([faff75b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/faff75b57304bb60d340e594320e207c82a29991))

# Haiagaru 1.27.1-dev.1 (2026-11-13)

## 今回の変更

- **共有NGの必要な報告数**：初期値を2に変更。現在1の設定は一度だけ2へ移行し、2以上の設定は保持します。移行後は手動で1にも変更できます。

- エッヂの「板一覧を取得/更新」でカテゴリが読み取れず「無題」フォルダへ入る問題を修正しました。ChMateの読取形式に合わせて見出しと板リンクを別の行にし、保存済みの空・無題カテゴリも表示時に「エッヂ」へ補正します。
- kenmo.org／00c.orgの掲示板設定とサイト別一覧の表示名を「オルグ板」に変更しました。既存の使用設定・板ID・URLを引き継ぎ、旧名やドメイン名でも設定を検索できます。

## 安定版1.24.1からの全差分

### 追加機能一覧

#### 1.25.0

- **外部掲示板**：爆サイ・ふたば・あにまんをChMate標準の掲示板設定・板一覧・スレ一覧・レス表示へ追加。サイト別の板一覧、検索して板を追加する操作、板・スレURLの手動登録に対応しました。
- **外部掲示板**：外部板の元URLを開く・コピーする操作を追加。アプリ内のURLを共有時に元サイトのURLへ戻し、あにまんのスレ／レス指定URLとカテゴリ判定を改善しました。
- **外部掲示板**：爆サイ・ふたばの板別スレ一覧表示件数を1～500件で設定できるようにしました。爆サイの公開ページ取得時のアプリ識別情報とモバイルページの補完取得を修正しました。
- **外部掲示板**：外部板のスレ作成日時と勢いを表示。スレ情報ポップアップの日付が2263年などになる問題を修正しました。
- **外部掲示板**：エッヂを標準の掲示板設定へ追加。エッヂの板ページを単一板のメニューとして扱い、スレタイトルやJavaScriptが板名・カテゴリになる問題を修正しました。
- **画像・動画**：スレ一覧にスレ冒頭の画像・動画サムネイルを表示する設定を追加。初期OFF、サイズ24～96dp、1スレ最大1～4枚、表示しない板の検索・選択に対応します。
- **画像・動画**：画像取得のレート制限対象を任意ドメインで追加・削除可能にしました。対象へのサムネイル取得間隔、HTTP 429時の待機、キャッシュの再利用を改善しました。
- **画像・動画**：専用動画ビューアの横画面でシステムバーを隠す設定を追加。動画・GIFの保存操作、文字・絵文字の表示、プレビューと分割サムネイルを改善しました。
- **NG・文字列置換**：登録画像と一致するレスを通常の「あぼーん」として表示する機能を追加。画像の複数選択、画像URLからの追加、4段階の判定レベル、一致枚数1～10枚を設定できます。
- **NG・文字列置換**：ChMateがコピペ省略と判定したレスを透明あぼーんにする独立した設定を追加しました。
- **NG・文字列置換**：ReplaceTxtの正規表現置換に対応。通常置換の大小文字切替、`<rx>`／`<rx2>`、キャプチャ参照を使えます。表示本文の置換と、保存DAT・投稿本文の処理を分離しました。
- **NG・文字列置換**：共有NGの受信条件を端末内で編集可能にし、固定ラベルや広すぎる正規表現による誤判定を抑えました。取得済み共有NGデータの整理を追加しました。
- **検索・記者ID**：記者ID・スレ名を開始日／終了日の範囲で検索する機能を追加。日付の範囲・カレンダー・前半4文字／後半4文字の切替と、元の記者IDの保持を改善しました。
- **検索・記者ID**：kenmo.orgの記者IDを板ごとに保存・復元。エッヂの情報と混ざらないようにし、記者IDだけをNGへ登録する操作に対応しました。
- **履歴・新着通知・投稿**：履歴ポップアップに更新「対象」タブと新着レス数を追加。左右フリック・タブ色・星ランク色・小さな板名・長押しメニューを、標準のスレ履歴と揃えました。
- **履歴・新着通知・投稿**：IP表示スレへの投稿前確認をWi-Fi／モバイル回線別に設定可能にしました。
- **設定・保存・共有**：本文中の「Haiagaru.設定.…」をタップして該当設定を開く・切り替える機能と、設定リンクの作成・確認画面を追加。191を含む対応版でリンク操作を修正しました。
- **設定・保存・共有**：基本設定に機能のオン／オフと更新履歴の画面を追加。リリース時のCHANGELOGをアプリへ自動反映するようにしました。

#### 1.26.0

- **設定・板一覧・更新履歴**：kenmo.orgのBBSMENUを標準の掲示板設定へ追加。メニューに含まれる00c.orgの板も取得対象です。

#### 1.27.0

- **設定・検索・更新履歴**：設定検索の別表記対応と、GitHubからの更新履歴取得・安定版／開発版の表示切替を追加。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」を配置しました。

### 変更・修正した機能一覧

#### 1.25.0

- **外部掲示板**：各サイトのページ送り、本文・レス番号・タイトル・画像の変換を改善。爆サイのPC／モバイル／求人形式と関連ニュース一覧、ふたばの長いスレタイトル、あにまんのモバイル形式・複数ページに対応しました。
- **外部掲示板**：外部板の投稿結果・確認画面・返信後の画面終了を改善。失敗した下書きを保持し、元サイトの認証案内・空のページ・取得エラーを扱う処理を修正しました。
- **外部掲示板**：あにまんのYouTube・Xリンクカード、過去ログ画像、元画像URL、段落・空行、被返信リンクの扱いを修正。家庭用ゲーム板を補完し、板名を「家庭用ゲーム」に修正しました。
- **外部掲示板**：「使用する」がOFFのサイトを板一覧へ追加しないよう修正。ローカルの外部板ゲートウェイがHTTPSへ誤変換される問題と、板一覧の更新通知・読み込みを修正しました。
- **画像・動画**：あにまんのカテゴリ、ふたばのimg／may、エッヂ、5chのサムネイル取得と板の識別を改善。サムネイル設定のサイズ・枚数バーが操作できない問題と、スレタイへの画像の重なりを修正しました。
- **画像・動画**：UA変更時のCatbox画像、ImgurアルバムURLの拡張子付き形式、リンク先の画像プレビュー取得を修正。画像取得用VPN経路にも対応しました。
- **画像・動画**：標準画像プレビューの左右移動を改善。242では通常画像のページ移動を標準pagerで処理し、全レスのメディア移動・GIF・動画との混在表示を調整しました。
- **画像・動画**：ミュート中の動画・GIFやサムネイル取得で、他アプリのバックグラウンド音声を止める問題を修正しました。
- **NG・文字列置換**：登録画像NGのステータスバーとの重なりとスイッチ操作を修正。SAFの保存先設定がなくてもURLから画像を登録できます。後方のレスも判定対象にする処理を改善しました。
- **NG・文字列置換**：共有NGサーバーの応答待機と受信タイムアウト時の再試行を改善。審査の重複実行を防ぎ、確定済み配信データの再利用を改善しました。
- **検索・記者ID**：記者IDをレスメニュー／NG Threadsに表示する設定と、板のスレ一覧に表示する設定を分けました。開始日・終了日の不要なA／B表記を削除しました。
- **検索・記者ID**：スレ内検索で、ワッチョイの閉じ括弧を含む指定に対応。検索対象の本文・名前・ID・ワッチョイと、ヘッダー日時の除外を調整しました。
- **検索・記者ID**：記者ID付き履歴の保存を変更分のまとめ書きへ移し、再表示時のメモリ使用・大量の設定保存を抑えました。
- **履歴・新着通知・投稿**：登録スレの新着通知、投稿後の自動監視、返信限定通知、監視期限、停止・再開・登録一覧を改善。2時間／3時間／任意の期限指定、したらば、通知から対象レスへ移動する処理にも対応しました。
- **履歴・新着通知・投稿**：監視で必要な新着DATを取得し、既読になったレスとChMate標準の返信通知との重複通知を抑えました。191の投稿後更新と通知からの復帰を修正しました。
- **履歴・新着通知・投稿**：更新ボタン長押しによる既読スレ削除を切替可能にし、スレが多い場合に削除ボタンが見えなくなる問題を修正しました。
- **履歴・新着通知・投稿**：HOME更新時に閲覧位置を保持し、スクロール位置のリセットと板一覧の更新処理を修正しました。
- **履歴・新着通知・投稿**：投稿時の文字化け記号や数値参照の扱いを修正し、下書き・本文の他の部分を保持するよう調整しました。
- **設定・保存・共有**：ツールバー画像の大きさを制限して内蔵アイコンを調整。導入時の既定画像とアプリ内で変更した画像の扱いを修正しました。
- **設定・保存・共有**：バックアップXMLの形式を統一して復元処理を修正。過去ログ取得時に絵文字・補助漢字・特殊文字が欠落する問題を修正しました。
- **設定・保存・共有**：パッケージ名を変更したChMateで「datで共有」を選ぶとクラッシュする問題を修正しました。
- **設定・保存・共有**：README・設定リンク一覧・外部板・文字列置換・動画・通知などの個別ガイドを更新しました。

#### 1.26.0

- **設定・板一覧・更新履歴**：エッヂの板一覧を公開ページから直接取得する方式に変更しました。
- **設定・板一覧・更新履歴**：エッヂ・けんも板・爆サイ・ふたば・あにまんは未設定時に初期ON。保存済みのサイト別OFF設定は引き継ぎます。
- **設定・板一覧・更新履歴**：更新履歴の機能スイッチをそれぞれの設定カテゴリにも配置。画像NG、文字列置換、記者ID検索、動画の横画面表示などを同じ値で切り替えられるようにしました。
- **設定・板一覧・更新履歴**：スレ一覧サムネイルの設定を「画像・動画」へ移し、更新履歴を見出し・箇条書き・リンク付きで表示するよう改善しました。

#### 1.27.0

- **設定・検索・更新履歴**：Morpheの更新履歴を、この1.24.1以降の安定版差分一覧へ更新しました。
- **スレ内検索**：「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」の検索で共通の「ﾜｯﾁｮｲ」だけに一致する問題を修正。識別文字列を含む条件すべてへ一致するレスに絞り、閉じ括弧と部分指定も扱います。
- **更新履歴の表示**：更新履歴をバージョン単位で開閉できる表示へ変更。安定版を初期表示し、謝辞・配布案内の繰り返しを省いて、見出し・箇条書き・リンク・段落を読みやすくしました。

#### 1.27.1-dev.1

- **エッヂの板一覧**：見出しと板リンクを同じ行に出力してカテゴリが欠ける問題を修正。「無題」や空のカテゴリを「エッヂ」へ補正し、既存の板ID・ログを保持します。
- **オルグ板の表示名**：kenmo.org／00c.orgの標準掲示板設定・サイト別グループを「オルグ板」に統一。旧名の設定リンクと、ドメイン名からの設定検索にも対応します。

- **共有NGの必要な報告数**：初期値を2に変更。現在1の設定は一度だけ2へ移行し、2以上の設定は保持します。移行後は手動で1にも変更できます。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** default shared NG to two reports and migrate existing settings ([24af95b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/24af95b5e0f6678cdb5404b9c88ba3d014935350))
* **chmate:** repair Edge folders and rename Org boards ([faff75b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/faff75b57304bb60d340e594320e207c82a29991))

# Haiagaru 1.27.0 (2026-11-13)

## 今回の変更

- 設定名を変更せず、Cookie／クッキー、UA／ユーザーエージェント、サムネ／サムネイルなどの別表記で設定を検索できるようにしました。英字の大小・全半角・ひらがな／カタカナにも対応します。ChMate本体の設定検索とHaiagaru設定の両方が対象です。
- スレ内検索で「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」のように入力した際、共通の「ﾜｯﾁｮｲ」だけで全レスが一致する不具合を修正。指定した識別文字列も一致するレスに絞ります。閉じ括弧を含めた指定にも対応します。
- アプリ内の更新履歴をバージョンごとに開閉できる表示へ変更。安定版を初期表示し、開発版は切り替えて表示できます。GitHubから最新の履歴を取得するボタンを追加しました。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」の入口を追加しました。
- Morpheで表示する更新履歴に、安定版1.24.1から今回までの全差分を日本語で掲載しました。以下は開発版の重複をまとめた安定版ごとの一覧です。

## 安定版1.24.1からの全差分

### 追加機能一覧

#### 1.25.0

- **外部掲示板**：爆サイ・ふたば・あにまんをChMate標準の掲示板設定・板一覧・スレ一覧・レス表示へ追加。サイト別の板一覧、検索して板を追加する操作、板・スレURLの手動登録に対応しました。
- **外部掲示板**：外部板の元URLを開く・コピーする操作を追加。アプリ内のURLを共有時に元サイトのURLへ戻し、あにまんのスレ／レス指定URLとカテゴリ判定を改善しました。
- **外部掲示板**：爆サイ・ふたばの板別スレ一覧表示件数を1～500件で設定できるようにしました。爆サイの公開ページ取得時のアプリ識別情報とモバイルページの補完取得を修正しました。
- **外部掲示板**：外部板のスレ作成日時と勢いを表示。スレ情報ポップアップの日付が2263年などになる問題を修正しました。
- **外部掲示板**：エッヂを標準の掲示板設定へ追加。エッヂの板ページを単一板のメニューとして扱い、スレタイトルやJavaScriptが板名・カテゴリになる問題を修正しました。
- **画像・動画**：スレ一覧にスレ冒頭の画像・動画サムネイルを表示する設定を追加。初期OFF、サイズ24～96dp、1スレ最大1～4枚、表示しない板の検索・選択に対応します。
- **画像・動画**：画像取得のレート制限対象を任意ドメインで追加・削除可能にしました。対象へのサムネイル取得間隔、HTTP 429時の待機、キャッシュの再利用を改善しました。
- **画像・動画**：専用動画ビューアの横画面でシステムバーを隠す設定を追加。動画・GIFの保存操作、文字・絵文字の表示、プレビューと分割サムネイルを改善しました。
- **NG・文字列置換**：登録画像と一致するレスを通常の「あぼーん」として表示する機能を追加。画像の複数選択、画像URLからの追加、4段階の判定レベル、一致枚数1～10枚を設定できます。
- **NG・文字列置換**：ChMateがコピペ省略と判定したレスを透明あぼーんにする独立した設定を追加しました。
- **NG・文字列置換**：ReplaceTxtの正規表現置換に対応。通常置換の大小文字切替、`<rx>`／`<rx2>`、キャプチャ参照を使えます。表示本文の置換と、保存DAT・投稿本文の処理を分離しました。
- **NG・文字列置換**：共有NGの受信条件を端末内で編集可能にし、固定ラベルや広すぎる正規表現による誤判定を抑えました。取得済み共有NGデータの整理を追加しました。
- **検索・記者ID**：記者ID・スレ名を開始日／終了日の範囲で検索する機能を追加。日付の範囲・カレンダー・前半4文字／後半4文字の切替と、元の記者IDの保持を改善しました。
- **検索・記者ID**：kenmo.orgの記者IDを板ごとに保存・復元。エッヂの情報と混ざらないようにし、記者IDだけをNGへ登録する操作に対応しました。
- **履歴・新着通知・投稿**：履歴ポップアップに更新「対象」タブと新着レス数を追加。左右フリック・タブ色・星ランク色・小さな板名・長押しメニューを、標準のスレ履歴と揃えました。
- **履歴・新着通知・投稿**：IP表示スレへの投稿前確認をWi-Fi／モバイル回線別に設定可能にしました。
- **設定・保存・共有**：本文中の「Haiagaru.設定.…」をタップして該当設定を開く・切り替える機能と、設定リンクの作成・確認画面を追加。191を含む対応版でリンク操作を修正しました。
- **設定・保存・共有**：基本設定に機能のオン／オフと更新履歴の画面を追加。リリース時のCHANGELOGをアプリへ自動反映するようにしました。

#### 1.26.0

- **設定・板一覧・更新履歴**：kenmo.orgのBBSMENUを標準の掲示板設定へ追加。メニューに含まれる00c.orgの板も取得対象です。

#### 1.27.0

- **今回の安定版**：設定検索の別表記対応と、GitHubからの更新履歴取得・安定版／開発版の表示切替を追加。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」を配置しました。

### 変更・修正した機能一覧

#### 1.25.0

- **外部掲示板**：各サイトのページ送り、本文・レス番号・タイトル・画像の変換を改善。爆サイのPC／モバイル／求人形式と関連ニュース一覧、ふたばの長いスレタイトル、あにまんのモバイル形式・複数ページに対応しました。
- **外部掲示板**：外部板の投稿結果・確認画面・返信後の画面終了を改善。失敗した下書きを保持し、元サイトの認証案内・空のページ・取得エラーを扱う処理を修正しました。
- **外部掲示板**：あにまんのYouTube・Xリンクカード、過去ログ画像、元画像URL、段落・空行、被返信リンクの扱いを修正。家庭用ゲーム板を補完し、板名を「家庭用ゲーム」に修正しました。
- **外部掲示板**：「使用する」がOFFのサイトを板一覧へ追加しないよう修正。ローカルの外部板ゲートウェイがHTTPSへ誤変換される問題と、板一覧の更新通知・読み込みを修正しました。
- **画像・動画**：あにまんのカテゴリ、ふたばのimg／may、エッヂ、5chのサムネイル取得と板の識別を改善。サムネイル設定のサイズ・枚数バーが操作できない問題と、スレタイへの画像の重なりを修正しました。
- **画像・動画**：UA変更時のCatbox画像、ImgurアルバムURLの拡張子付き形式、リンク先の画像プレビュー取得を修正。画像取得用VPN経路にも対応しました。
- **画像・動画**：標準画像プレビューの左右移動を改善。242では通常画像のページ移動を標準pagerで処理し、全レスのメディア移動・GIF・動画との混在表示を調整しました。
- **画像・動画**：ミュート中の動画・GIFやサムネイル取得で、他アプリのバックグラウンド音声を止める問題を修正しました。
- **NG・文字列置換**：登録画像NGのステータスバーとの重なりとスイッチ操作を修正。SAFの保存先設定がなくてもURLから画像を登録できます。後方のレスも判定対象にする処理を改善しました。
- **NG・文字列置換**：共有NGサーバーの応答待機と受信タイムアウト時の再試行を改善。審査の重複実行を防ぎ、確定済み配信データの再利用を改善しました。
- **検索・記者ID**：記者IDをレスメニュー／NG Threadsに表示する設定と、板のスレ一覧に表示する設定を分けました。開始日・終了日の不要なA／B表記を削除しました。
- **検索・記者ID**：スレ内検索で、ワッチョイの閉じ括弧を含む指定に対応。検索対象の本文・名前・ID・ワッチョイと、ヘッダー日時の除外を調整しました。
- **検索・記者ID**：記者ID付き履歴の保存を変更分のまとめ書きへ移し、再表示時のメモリ使用・大量の設定保存を抑えました。
- **履歴・新着通知・投稿**：登録スレの新着通知、投稿後の自動監視、返信限定通知、監視期限、停止・再開・登録一覧を改善。2時間／3時間／任意の期限指定、したらば、通知から対象レスへ移動する処理にも対応しました。
- **履歴・新着通知・投稿**：監視で必要な新着DATを取得し、既読になったレスとChMate標準の返信通知との重複通知を抑えました。191の投稿後更新と通知からの復帰を修正しました。
- **履歴・新着通知・投稿**：更新ボタン長押しによる既読スレ削除を切替可能にし、スレが多い場合に削除ボタンが見えなくなる問題を修正しました。
- **履歴・新着通知・投稿**：HOME更新時に閲覧位置を保持し、スクロール位置のリセットと板一覧の更新処理を修正しました。
- **履歴・新着通知・投稿**：投稿時の文字化け記号や数値参照の扱いを修正し、下書き・本文の他の部分を保持するよう調整しました。
- **設定・保存・共有**：ツールバー画像の大きさを制限して内蔵アイコンを調整。導入時の既定画像とアプリ内で変更した画像の扱いを修正しました。
- **設定・保存・共有**：バックアップXMLの形式を統一して復元処理を修正。過去ログ取得時に絵文字・補助漢字・特殊文字が欠落する問題を修正しました。
- **設定・保存・共有**：パッケージ名を変更したChMateで「datで共有」を選ぶとクラッシュする問題を修正しました。
- **設定・保存・共有**：README・設定リンク一覧・外部板・文字列置換・動画・通知などの個別ガイドを更新しました。

#### 1.26.0

- **設定・板一覧・更新履歴**：エッヂの板一覧を公開ページから直接取得する方式に変更しました。
- **設定・板一覧・更新履歴**：エッヂ・けんも板・爆サイ・ふたば・あにまんは未設定時に初期ON。保存済みのサイト別OFF設定は引き継ぎます。
- **設定・板一覧・更新履歴**：更新履歴の機能スイッチをそれぞれの設定カテゴリにも配置。画像NG、文字列置換、記者ID検索、動画の横画面表示などを同じ値で切り替えられるようにしました。
- **設定・板一覧・更新履歴**：スレ一覧サムネイルの設定を「画像・動画」へ移し、更新履歴を見出し・箇条書き・リンク付きで表示するよう改善しました。

#### 1.27.0

- **今回の安定版**：Morpheの更新履歴を、この1.24.1以降の安定版差分一覧へ更新しました。
- **スレ内検索**：「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」の検索で共通の「ﾜｯﾁｮｲ」だけに一致する問題を修正。識別文字列を含む条件すべてへ一致するレスに絞り、閉じ括弧と部分指定も扱います。
- **更新履歴の表示**：更新履歴をバージョン単位で開閉できる表示へ変更。安定版を初期表示し、謝辞・配布案内の繰り返しを省いて、見出し・箇条書き・リンク・段落を読みやすくしました。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** improve settings search and release history ([5c7640f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5c7640f1ba5a95764bb3b85992dab1e60ac02215))

# Haiagaru 1.27.0-dev.1 (2026-11-13)

## 今回の変更

- 設定名を変更せず、Cookie／クッキー、UA／ユーザーエージェント、サムネ／サムネイルなどの別表記で設定を検索できるようにしました。英字の大小・全半角・ひらがな／カタカナにも対応します。ChMate本体の設定検索とHaiagaru設定の両方が対象です。
- スレ内検索で「(ﾜｯﾁｮｲ abcd-EF12)」「(ﾜｯﾁｮｲ abcd」のように入力した際、共通の「ﾜｯﾁｮｲ」だけで全レスが一致する不具合を修正。指定した識別文字列も一致するレスに絞ります。閉じ括弧を含めた指定にも対応します。
- アプリ内の更新履歴をバージョンごとに開閉できる表示へ変更。安定版を初期表示し、開発版は切り替えて表示できます。GitHubから最新の履歴を取得するボタンを追加しました。設定トップの「バックアップ・機種変更」の次に「Haiagaru更新履歴」の入口を追加しました。
- Morpheで表示する更新履歴に、安定版1.24.1から今回までの全差分を日本語で掲載しました。以下は開発版の重複をまとめた安定版ごとの一覧です。

## 安定版1.24.1からの全差分

### 1.25.0：外部掲示板

- 爆サイ・ふたば・あにまんをChMate標準の掲示板設定・板一覧・スレ一覧・レス表示へ追加。サイト別の板一覧、検索して板を追加する操作、板・スレURLの手動登録に対応しました。
- 各サイトのページ送り、本文・レス番号・タイトル・画像の変換を改善。爆サイのPC／モバイル／求人形式と関連ニュース一覧、ふたばの長いスレタイトル、あにまんのモバイル形式・複数ページに対応しました。
- 外部板の投稿結果・確認画面・返信後の画面終了を改善。失敗した下書きを保持し、元サイトの認証案内・空のページ・取得エラーを扱う処理を修正しました。
- 外部板の元URLを開く・コピーする操作を追加。アプリ内のURLを共有時に元サイトのURLへ戻し、あにまんのスレ／レス指定URLとカテゴリ判定を改善しました。
- あにまんのYouTube・Xリンクカード、過去ログ画像、元画像URL、段落・空行、被返信リンクの扱いを修正。家庭用ゲーム板を補完し、板名を「家庭用ゲーム」に修正しました。
- 爆サイ・ふたばの板別スレ一覧表示件数を1～500件で設定できるようにしました。爆サイの公開ページ取得時のアプリ識別情報とモバイルページの補完取得を修正しました。
- 外部板のスレ作成日時と勢いを表示。スレ情報ポップアップの日付が2263年などになる問題を修正しました。
- エッヂを標準の掲示板設定へ追加。エッヂの板ページを単一板のメニューとして扱い、スレタイトルやJavaScriptが板名・カテゴリになる問題を修正しました。
- 「使用する」がOFFのサイトを板一覧へ追加しないよう修正。ローカルの外部板ゲートウェイがHTTPSへ誤変換される問題と、板一覧の更新通知・読み込みを修正しました。

### 1.25.0：画像・動画

- スレ一覧にスレ冒頭の画像・動画サムネイルを表示する設定を追加。初期OFF、サイズ24～96dp、1スレ最大1～4枚、表示しない板の検索・選択に対応します。
- あにまんのカテゴリ、ふたばのimg／may、エッヂ、5chのサムネイル取得と板の識別を改善。サムネイル設定のサイズ・枚数バーが操作できない問題と、スレタイへの画像の重なりを修正しました。
- 画像取得のレート制限対象を任意ドメインで追加・削除可能にしました。対象へのサムネイル取得間隔、HTTP 429時の待機、キャッシュの再利用を改善しました。
- UA変更時のCatbox画像、ImgurアルバムURLの拡張子付き形式、リンク先の画像プレビュー取得を修正。画像取得用VPN経路にも対応しました。
- 標準画像プレビューの左右移動を改善。242では通常画像のページ移動を標準pagerで処理し、全レスのメディア移動・GIF・動画との混在表示を調整しました。
- 専用動画ビューアの横画面でシステムバーを隠す設定を追加。動画・GIFの保存操作、文字・絵文字の表示、プレビューと分割サムネイルを改善しました。
- ミュート中の動画・GIFやサムネイル取得で、他アプリのバックグラウンド音声を止める問題を修正しました。

### 1.25.0：NG・文字列置換

- 登録画像と一致するレスを通常の「あぼーん」として表示する機能を追加。画像の複数選択、画像URLからの追加、4段階の判定レベル、一致枚数1～10枚を設定できます。
- 登録画像NGのステータスバーとの重なりとスイッチ操作を修正。SAFの保存先設定がなくてもURLから画像を登録できます。後方のレスも判定対象にする処理を改善しました。
- ChMateがコピペ省略と判定したレスを透明あぼーんにする独立した設定を追加しました。
- ReplaceTxtの正規表現置換に対応。通常置換の大小文字切替、<rx>／<rx2>、キャプチャ参照を使えます。表示本文の置換と、保存DAT・投稿本文の処理を分離しました。
- 共有NGの受信条件を端末内で編集可能にし、固定ラベルや広すぎる正規表現による誤判定を抑えました。取得済み共有NGデータの整理を追加しました。
- 共有NGサーバーの応答待機と受信タイムアウト時の再試行を改善。審査の重複実行を防ぎ、確定済み配信データの再利用を改善しました。

### 1.25.0：検索・記者ID

- 記者ID・スレ名を開始日／終了日の範囲で検索する機能を追加。日付の範囲・カレンダー・前半4文字／後半4文字の切替と、元の記者IDの保持を改善しました。
- kenmo.orgの記者IDを板ごとに保存・復元。エッヂの情報と混ざらないようにし、記者IDだけをNGへ登録する操作に対応しました。
- 記者IDをレスメニュー／NG Threadsに表示する設定と、板のスレ一覧に表示する設定を分けました。開始日・終了日の不要なA／B表記を削除しました。
- スレ内検索で、ワッチョイの閉じ括弧を含む指定に対応。検索対象の本文・名前・ID・ワッチョイと、ヘッダー日時の除外を調整しました。
- 記者ID付き履歴の保存を変更分のまとめ書きへ移し、再表示時のメモリ使用・大量の設定保存を抑えました。

### 1.25.0：履歴・新着通知・投稿

- 履歴ポップアップに更新「対象」タブと新着レス数を追加。左右フリック・タブ色・星ランク色・小さな板名・長押しメニューを、標準のスレ履歴と揃えました。
- 登録スレの新着通知、投稿後の自動監視、返信限定通知、監視期限、停止・再開・登録一覧を改善。2時間／3時間／任意の期限指定、したらば、通知から対象レスへ移動する処理にも対応しました。
- 監視で必要な新着DATを取得し、既読になったレスとChMate標準の返信通知との重複通知を抑えました。191の投稿後更新と通知からの復帰を修正しました。
- 更新ボタン長押しによる既読スレ削除を切替可能にし、スレが多い場合に削除ボタンが見えなくなる問題を修正しました。
- HOME更新時に閲覧位置を保持し、スクロール位置のリセットと板一覧の更新処理を修正しました。
- IP表示スレへの投稿前確認をWi-Fi／モバイル回線別に設定可能にしました。
- 投稿時の文字化け記号や数値参照の扱いを修正し、下書き・本文の他の部分を保持するよう調整しました。

### 1.25.0：設定・保存・共有

- 本文中の「Haiagaru.設定.…」をタップして該当設定を開く・切り替える機能と、設定リンクの作成・確認画面を追加。191を含む対応版でリンク操作を修正しました。
- 基本設定に機能のオン／オフと更新履歴の画面を追加。リリース時のCHANGELOGをアプリへ自動反映するようにしました。
- ツールバー画像の大きさを制限して内蔵アイコンを調整。導入時の既定画像とアプリ内で変更した画像の扱いを修正しました。
- バックアップXMLの形式を統一して復元処理を修正。過去ログ取得時に絵文字・補助漢字・特殊文字が欠落する問題を修正しました。
- パッケージ名を変更したChMateで「datで共有」を選ぶとクラッシュする問題を修正しました。
- README・設定リンク一覧・外部板・文字列置換・動画・通知などの個別ガイドを更新しました。

### 1.26.0：設定・板一覧・更新履歴

- kenmo.orgのBBSMENUを標準の掲示板設定へ追加。メニューに含まれる00c.orgの板も取得対象です。
- エッヂの板一覧を公開ページから直接取得する方式に変更しました。
- エッヂ・けんも板・爆サイ・ふたば・あにまんは未設定時に初期ON。保存済みのサイト別OFF設定は引き継ぎます。
- 更新履歴の機能スイッチをそれぞれの設定カテゴリにも配置。画像NG、文字列置換、記者ID検索、動画の横画面表示などを同じ値で切り替えられるようにしました。
- スレ一覧サムネイルの設定を「画像・動画」へ移し、更新履歴を見出し・箇条書き・リンク付きで表示するよう改善しました。

### 1.27.0-dev.1：今回の安定版

- 設定検索の別表記対応、ﾜｯﾁｮｲ検索の条件修正、GitHubからの更新履歴取得と安定版／開発版の表示切替を追加しました。
- Morpheの更新履歴を、この1.24.1以降の安定版差分一覧へ更新しました。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** improve settings search and release history ([5c7640f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5c7640f1ba5a95764bb3b85992dab1e60ac02215))

# Haiagaru 1.26.0 (2026-11-12)

## 主な変更

今回の変更内容は、以下のカテゴリ別リリース項目をご覧ください。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** organize update history and add kenmo boards ([7bb0082](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7bb0082bbc93bd9a9e97900eacc21e1046780c0c))

# Haiagaru 1.26.0-dev.1 (2026-11-12)

## 主な変更

今回の変更内容は、以下のカテゴリ別リリース項目をご覧ください。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** organize update history and add kenmo boards ([7bb0082](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7bb0082bbc93bd9a9e97900eacc21e1046780c0c))

# Haiagaru 1.25.0 (2026-11-12)

## 主な変更

今回の変更内容は、以下のカテゴリ別リリース項目をご覧ください。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** bound custom toolbar icons and strip outgoing replacement glyphs ([45ba85f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/45ba85f301907c02f29e4309f66ec6a02f0ac38a))
* **chmate:** canonicalize backup XML and avoid broad shared NG regex matches ([a7c2244](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a7c2244993d21167ee48e5bff297e60232e31a61))
* **chmate:** correct external board dates and disabled providers ([c61ed4b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/c61ed4b7081d5d5ea2d74203f74b0447a8a519f1))
* **chmate:** correct watch navigation access and board thumbnail preferences ([9f17747](https://github.com/areteruhiro/Haiagaru-Morphe/commit/9f1774717f64f7bb58e1a24abbd402360c0b26ab))
* **ChMate:** handle site posting receipts and empty Bakusai mobile pages ([ddb95e0](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ddb95e014c310441b8e525dd37b52d8e9a347cd6))
* **chmate:** merge mobile pages and preserve source URLs and paragraphs ([bea511d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/bea511d35a01a3142acf0ae3e573ba49f31e4fc4))
* **chmate:** parse Bakusai board layouts and restore full Futaba titles ([7bd726b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7bd726bd66d7cf4e51e6d915dd8044157eedbd45))
* **chmate:** parse Bakusai recruitment thread lists ([b24e2de](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b24e2de5328a9039969d49a9980e893c1a1a5896))
* **chmate:** preserve HOME refresh position and repair board loading ([d883b39](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d883b393b44bfb762c70505f5f211925f7149c7f))
* **chmate:** preserve HTTP for active local board gateways ([05dee0d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/05dee0d3fecce6a54860d1e9110c9c002a372bd2))
* **chmate:** prevent thumbnail overlap and preserve background audio ([19b984d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/19b984dd454985d7335a18b1f4264e06eea2d451))
* **chmate:** reduce reporter memory pressure and repair image paging and archived Unicode ([e93a25f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e93a25ff95034a30547b598dda5485f6a2a59a79))
* **chmate:** repair DAT sharing after package rename ([35c8961](https://github.com/areteruhiro/Haiagaru-Morphe/commit/35c8961d0bfe5cd06c5c2f9421a7410674250bfc))
* **chmate:** restore category and list thumbnail previews ([1455bbf](https://github.com/areteruhiro/Haiagaru-Morphe/commit/1455bbf3c3e9dc63ff3e25becb0aeb8c01eecaab))
* **chmate:** restore setting links and improve native search and board rendering ([7d4e866](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7d4e866f1983303e8657cc47f607efc8aa7ec2c7))
* **chmate:** suppress read-response notifications and muted playback focus ([128de6a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/128de6af293c56eac3c26e84f90b707877a03e23))
* **chmate:** use native client identity for public Bakusai requests ([5db4526](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5db4526aef93a3290166e039298c50b78e3f91ca))
* **chmate:** use native refresh history rows and restore thumbnail sliders ([57e3577](https://github.com/areteruhiro/Haiagaru-Morphe/commit/57e357766ca94556e2947b4db87ad066dcd12141))
* **server:** prevent overlapping reviews and reuse committed feed snapshots [skip ci] ([ad86dc4](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ad86dc482bc033d41eb5739e40b13655ede80539))
* **shared-ng:** tolerate slow GAS responses and retry receive timeouts ([5f133c4](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5f133c4bd98b562d04c4aab45a048f5a56b66bc3))

### ✨ New Features

* **chmate:** add confirmed settings links and resilient media previews ([a2bcc53](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a2bcc5311d2a906b6d9ce800fad764768dace23e))
* **chmate:** add copy-paste NG and pace thumbnail requests ([3b4be2b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/3b4be2b20f7451ed2c9b3aca4b18f4633bfaa4d8))
* **chmate:** add native external boards and verify posting dialog completion ([4e2bc63](https://github.com/areteruhiro/Haiagaru-Morphe/commit/4e2bc633853245c9cce6acfb4280374bdf608082))
* **chmate:** add recent feature controls and fix history and image settings ([f558a8f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/f558a8f895428292930715fa699b6456195de92d))
* **chmate:** add registered image NG and refine board and reporter search ([e6a72c3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e6a72c36d4ec19ad8bdea7e948ce6d923fae093c))
* **chmate:** add scoped kenmo reporters and network-aware IP posting confirmation ([d73afd8](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d73afd860fabbd7dcaf7df49f25e8d0c2178d7f0))
* **chmate:** display Bakusai related news in native thread lists ([1917d92](https://github.com/areteruhiro/Haiagaru-Morphe/commit/1917d9203e07f875c45b4722be91575899c390f0))
* **chmate:** edit shared NG locally and guard fixed-label matches ([6ea8006](https://github.com/areteruhiro/Haiagaru-Morphe/commit/6ea8006696f998336c15db93138b1e89038539f4))
* **chmate:** expand board support, reporter search, monitoring and thumbnails ([47afce1](https://github.com/areteruhiro/Haiagaru-Morphe/commit/47afce1cf0b48b0a61b7ff6600f93f23a1a7c81a))
* **chmate:** open and copy source site URLs and fix reported formats ([b040af1](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b040af13044f1b8bbb0fe081650a111c2ea74bb2))
* **chmate:** show external-board creation dates and momentum ([b624f64](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b624f64d0a1aacea11b04329ad2122d38d38ec74))
* **chmate:** support regex replacements and improve media viewing ([8f01d72](https://github.com/areteruhiro/Haiagaru-Morphe/commit/8f01d724830a5da1783a9c5a5b9bf323a200eb89))

# Haiagaru 1.25.0-dev.31 (2026-11-12)

## 主な変更

今回の変更内容は、以下のカテゴリ別リリース項目をご覧ください。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** correct external board dates and disabled providers ([c61ed4b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/c61ed4b7081d5d5ea2d74203f74b0447a8a519f1))

# Haiagaru 1.25.0-dev.30 (2026-11-12)

## 主な変更

- **更新履歴ダイアログの追加:** 従来の静的な「追加機能」一覧を廃止し、`CHANGELOG.md`からビルド時に生成される動的な「更新履歴」ダイアログに置き換えました。
- **Edge掲示板への対応:** Edge（bbs.eddibb.cc）画像掲示板の閲覧・管理機能を追加しました。SiteBoard設定とゲートウェイに対応し、外部掲示板の有効化状態も正しく反映されるようにしました。
- **ReporterSearchUiの改善:** 設定の参照先表記を「Haiagaru設定」に変更し、日付選択ラベルを簡素化しました。
- **更新履歴の自動生成:** Gradleタスク`generateUpdateHistory`を追加しました。`CHANGELOG.md`から最近のリリースノートを抽出し、アプリ内表示用のrawリソースをビルド時に自動生成します。
- **ドキュメントの更新:** DAT共有およびSAF画像NG機能の最新の検証結果を反映し、インストール手順と連携関連のドキュメントを更新しました。

## 検証範囲

更新履歴ダイアログの実装、`CHANGELOG.md`からのリリースノート抽出処理、Edge掲示板のSiteBoard設定・ゲートウェイ対応、外部掲示板の有効化状態の処理、ReporterSearchUiの表示文言、および関連ドキュメントの変更を対象としています。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの`haiagaru-image-ng.zip`／`haiagaru-image-vpn-v2.zip`を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** 静的な「追加機能」一覧を、`CHANGELOG.md`から生成される動的な更新履歴ダイアログに変更。
* **chmate:** Edge（bbs.eddibb.cc）画像掲示板の閲覧・管理機能を追加し、SiteBoard設定とゲートウェイに対応。

### 🛠 Improvements & Fixes

* **chmate:** Edge掲示板の有効化状態が正しく反映されるよう修正。
* **chmate:** ReporterSearchUiの設定参照表記と日付選択ラベルを改善。
* **build:** 更新履歴をrawリソースとして自動生成するGradleタスク`generateUpdateHistory`を追加。
* **docs:** DAT共有およびSAF画像NG機能の検証結果を反映し、関連ドキュメントを更新。
# Haiagaru 1.25.0-dev.30 (2026-11-12)

## 主な変更

- 履歴ポップアップの「対象」タブ: ChMate標準のスレ履歴用アダプターを利用。星ランクの色・小さな板名・新着表示・長押しメニューを標準の「スレ」と揃えました。
- 履歴タブの左右フリック: 「スレ → 対象 → 板 → 書き込み → 画像」の順に切り替え。「対象」を非表示にした場合は4タブで切り替えます。
- スレ一覧サムネイル設定: 画像の大きさ（24〜96dp）と枚数（1〜4枚）のスライダーが操作できない問題を修正。操作終了時に値を保存します。

## 検証範囲

Androidビルド、191・226・242の標準履歴アダプター・行モデル・コールバックの参照先28項目、タブの両方向切替と折り返し、スライダーの入力・保存コールバックを確認しました。この版の実機での描画・長押し・スライダー操作は未検証です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** use native refresh history rows and restore thumbnail sliders ([57e3577](https://github.com/areteruhiro/Haiagaru-Morphe/commit/57e357766ca94556e2947b4db87ad066dcd12141))

# Haiagaru 1.25.0-dev.29 (2026-11-12)

## 主な変更

- 履歴ポップアップ: 左右ジェスチャーによる切替にタブ色を追従。「対象」一覧の各スレに新着レス数を表示。
- 登録画像NG: ステータスバーとの重なりを補正。SAF未設定でもURLからアプリ内へ画像を登録可能。
- 追加機能一覧: 基本設定に「1.24.1以降の追加機能（オン・オフ）」を追加。個別設定と同じ値で切り替え。
- 画像取得: UA変更時のCatbox画像リクエストにブラウザ形式のUAを使用。
- 既読スレ削除: 多数の候補があるダイアログで操作ボタンの表示領域を確保。

## 検証範囲

ローカルAndroidビルド、UAルール45件・ネイティブidentity19件、ヘッダー書き換え3経路、新着件数の計算を確認。指定Catbox画像はブラウザUAでHTTP200・JPEGを取得しました。この版の実機での画面・タップ・ジェスチャー操作は未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** add recent feature controls and fix history and image settings ([f558a8f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/f558a8f895428292930715fa699b6456195de92d))

# Haiagaru 1.25.0-dev.28 (2026-11-12)

## 主な変更

- NG設定: ChMateがコピペ省略と判定したレスを透明あぼーんにするスイッチを追加。初期OFFです。
- スレ一覧画像: レート制限対象サイトをドメイン単位で追加・削除できます。初期対象は bbs.animanch.com です。対象への取得を2秒以上空け、HTTP 429ではRetry-Afterに従い最低60秒休止します。
- 登録画像NG: 一致したレスは通常のあぼーんとして表示し、スレの後方にあるレスまで判定に回します。
- あにまん: category32の表示名を「家庭用ゲーム」に修正。登録済みの既定名も更新します。

## 検証範囲

Androidビルド、191 devへのパッチ適用、NG判定・取得間隔・429の待機・外部板の回帰テストを実施しました。この版の実機操作と、実サイトのレート制限が解除されることは未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** add copy-paste NG and pace thumbnail requests ([3b4be2b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/3b4be2b20f7451ed2c9b3aca4b18f4633bfaa4d8))

# Haiagaru 1.25.0-dev.27 (2026-11-12)

## 主な変更

- 登録画像NG: Androidのファイル選択で複数画像を選ぶ方法と、画像URLからの登録に対応。判定レベルは4段階、一致枚数は1〜10枚で設定できます。初期設定はOFF、標準レベル・2枚以上です。
- 検索: 記者IDを全文・前半4文字・後半4文字で切り替える際に元のIDを保持。期間指定のスレ名検索も回帰確認しました。
- 外部板: あにまんのレス指定URL、過去ログ画像、家庭用ゲーム板の登録を改善。ふたば・爆サイは板ごとにスレ一覧の件数を設定できます。
- スレ一覧: 先頭レスの画像・動画サムネイルの取得と表示を改善。
- Imgur: `/a/` アルバムURLの末尾に画像・動画の拡張子が付いている場合も、アルバムとして認識してサムネイルを取得。
- 文字列置換: ReplaceTxtの `<rx>`／`<rx2>` で正規表現とキャプチャの参照に対応。
- 専用動画ビューア: 横画面でシステムバーを隠す没入表示を追加。

## 検証範囲

ローカルAndroidビルドと検索・サムネイル・外部板・画像NG・Imgur・文字列置換のホスト試験を実施しました。実機での画像選択・透明あぼーん描画・動画の横画面操作は未検証です。画像照合は知覚ハッシュとSSIMを使用し、ORB/AKAZE・RANSACは未搭載です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** support regex replacements and improve media viewing ([8f01d72](https://github.com/areteruhiro/Haiagaru-Morphe/commit/8f01d724830a5da1783a9c5a5b9bf323a200eb89))

# Haiagaru 1.25.0-dev.26 (2026-11-12)

## 主な変更

- 登録画像NG: Androidのファイル選択で複数画像を選ぶ方法と、画像URLからの登録に対応。判定レベルは4段階、一致枚数は1〜10枚で設定できます。初期設定はOFF、標準レベル・2枚以上です。
- 検索: 記者IDを全文・前半4文字・後半4文字で切り替える際に元のIDを保持。期間指定のスレ名検索も回帰確認しました。
- 外部板: あにまんのレス指定URL、過去ログ画像、家庭用ゲーム板の登録を改善。ふたば・爆サイは板ごとにスレ一覧の件数を設定できます。
- スレ一覧: 先頭レスの画像・動画サムネイルの取得と表示を改善。

## 検証範囲

ローカルAndroidビルドと検索・サムネイル・外部板・画像NGのホスト試験を実施しました。実機での画像選択・透明あぼーん描画は未検証です。画像照合は知覚ハッシュとSSIMを使用し、ORB/AKAZE・RANSACは未搭載です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** add registered image NG and refine board and reporter search ([e6a72c3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e6a72c36d4ec19ad8bdea7e948ce6d923fae093c))

# Haiagaru 1.25.0-dev.25 (2026-11-12)

これはDAT共有の修正を含む検証用プレリリースです。

- ChMate 0.8.10.242 dev／226 dev: パッケージ名変更後に「datで共有」でクラッシュする問題を修正。
- ローカルビルドとAPKの静的検証で、共有処理とManifestのFileProvider authorityが一致することを確認。実機での共有操作は未検証です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** repair DAT sharing after package rename ([35c8961](https://github.com/areteruhiro/Haiagaru-Morphe/commit/35c8961d0bfe5cd06c5c2f9421a7410674250bfc))

# Haiagaru 1.25.0-dev.24 (2026-11-12)

これはDAT共有の修正を含む検証用プレリリースです。

- ChMate 0.8.10.242 dev／226 dev: パッケージ名変更後に「datで共有」でクラッシュする問題を修正。
- ローカルビルドとAPKの静的検証で、共有処理とManifestのFileProvider authorityが一致することを確認。実機での共有操作は未検証です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** repair DAT sharing after package rename ([35c8961](https://github.com/areteruhiro/Haiagaru-Morphe/commit/35c8961d0bfe5cd06c5c2f9421a7410674250bfc))
* **chmate:** restore category and list thumbnail previews ([1455bbf](https://github.com/areteruhiro/Haiagaru-Morphe/commit/1455bbf3c3e9dc63ff3e25becb0aeb8c01eecaab))

# Haiagaru 1.25.0-dev.24 (2026-11-11)

外部板・検索・監視・スレ一覧画像表示を更新した検証用プレリリースです。

## 主な変更

- あにまん掲示板: YouTube／X（Twitter）のサイトカードURL、/arc/img画像、URL・履歴経由の板判定を改善。家庭用ゲーム（category32）と型月（category9）の取り違えを修正。
- ふたば／爆サイ: スレ一覧件数制限の解消と、ふたば「ねこ」板（may.2chan.net/27/）を追加。
- 検索: 記者IDの全文・前半・後半、スレ名の部分一致、カレンダーでA日〜B日（両日含む）の指定、記者NG登録に対応。
- 監視通知: 該当レスへの移動／DAT取得を修正し、監視期限に2時間・3時間・任意指定を追加。
- スレ一覧画像表示（実験）: 5ch・エッヂ・ふたば（img／may含む）・あにまんの1レス目画像の小型表示。板は初期状態ですべて表示対象、5ch・エッヂは閲覧で自動的に対象へ追加。検索付きの除外リストを設定可能。サイズは24〜96dpのバーで変更でき、対応画像はVPN経由でも取得。
- エッヂのスレ一覧画像表示: 現行の /liveedge/ スレURLに対応し、1レス目に直接書かれた画像URLも取得。
- 191版の書き込み後の本文更新を改善し、監視ナビゲーションのonResume公開範囲を修正（IllegalAccessError対策）。

## 検証範囲・未確認事項

今回のMPPのLint・R8ビルド、検索37項目・画像ルール30項目・外部板51項目のホスト試験が成功。191／226／242の先行候補でパッチ適用・元命令保持、実機への隔離導入を確認。現行191の隔離APKではFridaを用いてimg／mayの画像取得・一覧描画、エッヂのURL解析・サムネイル描画を確認。226／242は先行候補の起動を確認。

あにまん例示レスの実画像表示、サムネイルサイズバーの実操作、監視通知タップ時のDAT取得と該当レスへの移動、226／242の最終差分の実機操作は未確認です。これらの実機検証用プレ版です。エミュレータは使っていません。

[検証・導入記録](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/integration-status.md)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** restore category and list thumbnail previews ([1455bbf](https://github.com/areteruhiro/Haiagaru-Morphe/commit/1455bbf3c3e9dc63ff3e25becb0aeb8c01eecaab))

# Haiagaru 1.25.0-dev.23 (2026-11-11)

外部板・検索・監視・スレ一覧画像表示を更新した検証用プレリリースです。

## 主な変更

- あにまん掲示板: YouTube／X（Twitter）のサイトカードURL、/arc/img画像、URL・履歴経由の板判定を改善。家庭用ゲーム（category32）と型月（category9）の取り違えを修正。
- ふたば／爆サイ: スレ一覧件数制限の解消と、ふたば「ねこ」板（may.2chan.net/27/）を追加。
- 検索: 記者IDの全文・前半・後半、スレ名の部分一致、カレンダーでA日〜B日（両日含む）の指定、記者NG登録に対応。
- 監視通知: 該当レスへの移動／DAT取得を修正し、監視期限に2時間・3時間・任意指定を追加。
- スレ一覧画像表示（実験）: 5ch・エッヂ・ふたば（img／may含む）・あにまんの1レス目画像の小型表示。使用中の板を対象とし、検索付きの除外リストを設定可能。サイズは24〜96dpのバーと±ボタンで変更でき、対応画像はVPN経由でも取得。
- 191版の書き込み後の本文更新を改善し、監視ナビゲーションのonResume公開範囲を修正（IllegalAccessError対策）。

## 検証範囲・未確認事項

今回のMPPのLint・R8ビルド、検索37項目・画像ルール25項目・外部板43項目のホスト試験が成功。先行候補は191／226／242のパッチ適用・元命令保持を確認し、3版の隔離APKを実機に導入。191の「スレ一覧画像表示（実験）」画面表示・切替と、226／242の起動を確認。先行候補のクラッシュログは空です。今回の差分を反映したAPKの実機操作は未確認です。

例示レスの実画像表示、サムネイルサイズバーの実操作、監視通知タップ時のDAT取得と該当レスへの移動、3版全経路の通し操作は未確認です。これらの実機検証用プレ版です。エミュレータは使っていません。

[検証・導入記録](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/integration-status.md)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** correct watch navigation access and board thumbnail preferences ([9f17747](https://github.com/areteruhiro/Haiagaru-Morphe/commit/9f1774717f64f7bb58e1a24abbd402360c0b26ab))

# Haiagaru 1.25.0-dev.22 (2026-11-11)

外部板・検索・監視・スレ一覧画像表示を更新した検証用プレリリースです。

## 主な変更

- あにまん掲示板: YouTube／X（Twitter）のサイトカードURL、/arc/img画像、URL・履歴経由で開いたスレの板判定を改善。
- ふたば／爆サイ: スレ一覧件数制限の解消と、ふたば「ねこ」板（may.2chan.net/27/）を追加。
- 検索: 記者IDの全文・前半・後半、スレ名の部分一致、対象期間の指定と記者NG登録に対応。
- 監視通知: 該当レスへの移動／DAT取得を修正し、監視期限に2時間・3時間・任意指定を追加。
- スレ一覧画像表示（実験）: 5ch・ふたば・あにまんの1レス目画像の小型表示。対象板を選択でき、サイズはバーで24〜96dpに変更可能。
- 191版の書き込み後の本文更新を改善。

## 検証範囲・未確認事項

191／226／242向けMPPのLint・R8ビルドとパッチ適用・元命令保持の確認が成功。検索32項目・画像ルール15項目のホスト試験が成功。3版の隔離APKを実機に導入し、191の「スレ一覧画像表示（実験）」画面表示・切替と、226／242の起動を確認。直近のクラッシュログは空です。

例示レスの実画像表示、サムネイルサイズバーの実操作、監視通知タップ時のDAT取得と該当レスへの移動、3版全経路の通し操作は未確認です。これらの実機検証用プレ版です。エミュレータは使っていません。

[検証・導入記録](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/integration-status.md)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **server:** prevent overlapping reviews and reuse committed feed snapshots [skip ci] ([ad86dc4](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ad86dc482bc033d41eb5739e40b13655ede80539))

### ✨ New Features

* **chmate:** expand board support, reporter search, monitoring and thumbnails ([47afce1](https://github.com/areteruhiro/Haiagaru-Morphe/commit/47afce1cf0b48b0a61b7ff6600f93f23a1a7c81a))

# Haiagaru 1.25.0-dev.21 (2026-11-10)

共有NGの通信タイムアウト対策を修正した検証用プレリリースです。

## 主な変更

- **共有NGの応答待ち時間を延長** — GASの処理待ちと回線遅延を考慮し、接続15秒・応答待ち60秒へ変更しました。
- **受信のタイムアウトを1回だけ再試行** — GETのみ再試行し、転送と再試行を含む90秒の通信予算を確認します。報告送信POSTは、応答を失っても受理済みの可能性があるため自動再送しません。従来の送信待ちキューとoperationIdは維持します。
- **失敗時の案内を日本語へ** — 保存済み条件を保持していることと、しばらくしてから再同期する案内を表示します。受信の失敗や不正な応答で、保存済みの条件・更新番号を置き換えません。

## 確認範囲

通常Lint/R8ビルドと191・226・242へのパッチ適用が成功。実際に16秒遅延するサーバーで旧15秒設定の失敗と修正後の取得成功を確認し、通信試験39項目が通っています。API36エミュレータの3版で実サーバーの3,853条件を約4.8〜6.2秒で受信・解析し、各15項目の同期・条件保持・送信重複防止を確認。基本画面・本文・画像・URL等の648／653／651項目も成功し、最終クラッシュログは空です。公開POSTは行っていません。

調査時の配信は約3,850条件・約1.7MBで、PCからは約5秒で取得できました。報告者の端末でのタイムアウトそのものは未再現です。実機・長時間・混雑時の実サーバー処理は未確認です。GASコードとデプロイは変更していません。

[変更と検証記録](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/shared-ng-timeout-20261110.md)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **shared-ng:** tolerate slow GAS responses and retry receive timeouts ([5f133c4](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5f133c4bd98b562d04c4aab45a048f5a56b66bc3))

# Haiagaru 1.25.0-dev.20 (2026-11-10)

設定リンク、投稿前の文字処理、スレ内検索、追加掲示板の表示を修正した検証用プレリリースです。

## 主な変更

- **191でも書き込み用の設定文字列を利用可能に** — `docs/settings-links-list.csv` の文字列を本文でタップして設定を開けます。X投稿プレビューのオン・オフに依存しません。オン・オフの変更は内容を確認して「適用」を押した場合だけ反映します。
- **3版の投稿前に「�」を除去** — 191・226・242の通常返信と新規スレ作成で、送信本文からU+FFFDとその数値文字参照を除去します。入力中の下書き・名前・メール・タイトルは保持し、元の末尾空白設定も維持します。
- **導入時のエッヂ画像変更を廃止** — Morpheの「エッジ過去ログのツールバー画像」オプションを削除しました。内蔵24dpアイコンを使い、アプリ内の「ツールバーのアイコン画像」からの変更は引き続き利用できます。
- **ﾜｯﾁｮｲの閉じ括弧を検索対象へ追加** — `(ﾜｯﾁｮｲ XXXX-XXXX)` や `-XXXX)` も、スレ内検索のワッチョイ対象がオンなら検索できます。ヘッダーのIPや日時を追加で対象へ含める変更はしていません。
- **あにまんの本文表示を修正** — サイト側リンクカードの見出し・説明を本文へ複製せず、元URLを表示します。添付画像も元URLで表示・コピーでき、画像取得用リンクを保持します。先頭や返信アンカー後の余分な空行、被返信側へサイトが付ける「>>番号」を除去し、投稿者自身の返信アンカー・空行は残します。
- **専用ビューアの保存操作を変更** — 動画/GIFの保存時に通信量・保存容量の注意確認を挟まず保存要求へ進みます。必要なAndroidの保存権限要求と、進捗・完了通知は従来の処理を使用します。

## 確認範囲

通常のLint/R8ビルドと3版へのパッチ適用が成功。API36エミュレータで191／226／242の標準画面・本文・画像・URL・隔離送信を678／684／681項目、設定リンク操作を各30項目、投稿本文・表示・再生等を28／31／31項目で確認しました。CSVの対応する書き込み文字列392／383／383件は実アプリの出力と集合一致し、全件リンク化を確認。元命令・レジスター・分岐保持、導入時画像オプションの削除、内蔵24dpアイコンも検査し、最終クラッシュログは空です。

11月7日の `EdgeReporterHistory.metadataTitle` のOOMログは、既存の保存まとめ・重複排除・低メモリ時退避の修正と対応しています。現行処理を60項目で再確認し、候補APKの履歴タイトル処理に同期 `Editor.apply()` がないことも3版で検査しました。

報告されたあにまん `7585502` の現行ページは調査環境からHTTP403のため、同サイトの保存済み実HTMLと再現用データで確認しています。実機、公開掲示板への投稿、実際の公開動画の保存完了、長時間利用は今回未確認です。

- [検索・あにまん表示・保存操作の変更と検証](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/thread-search-animanch-save-20261110.md)
- [設定リンク・投稿本文の変更と検証](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/settings-links-191-post-cleanup-20261109.md)
- [設定リンク一覧CSV](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/settings-links-list.csv)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** restore setting links and improve native search and board rendering ([7d4e866](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7d4e866f1983303e8657cc47f607efc8aa7ec2c7))

# Haiagaru 1.25.0-dev.19 (2026-11-09)

ツールバーのカスタム画像と、投稿本文の文字化け記号を修正した検証用プレリリースです。

## 主な変更

- **カスタム画像の表示サイズを修正** — アプリ内「ツールバーのアイコン画像」で変更した画像が、Android側の複製処理で大きくなり、ツールバーの領域へ影響する問題を修正しました。複製後も24dpの表示サイズを維持し、色・透明部分・縦横比を保持します。保存済みの画像を選び直す必要はありません。
- **画像の推奨サイズを案内** — 推奨は256×256pxの正方形・背景透過PNGです。別のサイズも縦横比を保って調整し、最大16MiBまで取り込めます。Morpheのパッチ設定で指定する画像は今回の変更対象に含みません。
- **投稿前に「�」を除去** — 送信直前の本文から文字化け記号U+FFFDと、その数値文字参照を除去します。通常の空白・改行は残します。入力中の下書き・名前・タイトル・保存済みDATは変更せず、送信用本文だけを処理します。表示用の文字置換・異体字セレクタ設定とは独立して適用され、追加の設定は不要です。

## 確認範囲

191・226・242のエミュレータで、実際のネイティブアイコン描画・ConstantState複製・密度変更・ImageViewの配置・隣のボタンへの影響を各42項目確認しました。投稿本文・ネイティブ送信データの保持・音声などは191で27項目、226・242で各30項目、文字処理の単体試験は12項目です。本文・画像・書き込み画面などの回帰試験は191で641項目、226で647項目、242で644項目を確認しました。最終の新規クラッシュログは空です。

アイコンは合成画像で確認しており、報告元の実画像・実機画面そのもの、長時間利用、実掲示板への投稿は今回未確認です。

- [変更内容と検証記録](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/toolbar-icons-post-cleanup-20261109.md)
- [ツールバー画像の案内](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/toolbar-icons.md)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** bound custom toolbar icons and strip outgoing replacement glyphs ([45ba85f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/45ba85f301907c02f29e4309f66ec6a02f0ac38a))

# Haiagaru 1.25.0-dev.18 (2026-11-09)

閲覧済みレスの再通知と、ミュート中の音声フォーカスを修正した検証用プレリリースです。

## 主な変更

- **読んだレスが後から通知される問題を修正** — 書き込み後の自動監視などで、通知を開いて追加分を読んだ後、その内容を再び新着として通知する問題を修正しました。ChMate標準の既読レス数を参照し、通信待ちの間に既読が進んだ場合も通知件数・本文を絞り直します。
- **未読の新着通知を維持** — 巡回でダウンロードしただけのレスを既読扱いにはしません。自分への返信のみの通知、通知済みレスの重複排除、初回確認時の無通知、監視期限・停止設定も維持します。標準の既読位置・DATは書き換えません。
- **ミュート中の音声フォーカスを停止** — Android 8以降のHaiagaru専用動画プレーヤーでは、ミュート中は音声フォーカスを取得せず、保持中なら解放します。再生中のミュート解除は音を戻す前に取得し、一時停止中の解除では取得しません。ミュート中の一時停止・再開や、遅れて届くフォーカス喪失でも背景音声を維持します。

## 確認範囲

191・226・242のエミュレータで、既読レス・一部既読・通信中の既読進行・返信限定などの通知試験を各40項目確認しました。実ローカルMP4と独立した背景音声フォーカスによる試験は191で20項目、226・242で各23項目です。本文・画像・書き込み画面などの回帰試験は191で641項目、226で647項目、242で644項目を確認し、最終の新規クラッシュログは空でした。公開掲示板への投稿は行っていません。

Android 7以前のVideoView内部の自動フォーカス要求、ChMate標準プレーヤー、YouTubeアプリそのものとの同時利用、実機・長時間利用は今回の確認対象に含みません。

- [変更内容と検証記録](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/thread-watch-read-mute-20261109.md)
- [スレの新着通知の説明](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/thread-notifications.md)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** suppress read-response notifications and muted playback focus ([128de6a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/128de6af293c56eac3c26e84f90b707877a03e23))

# Haiagaru 1.25.0-dev.17 (2026-11-08)

エッヂの板一覧、kenmo.orgの記者ID、IP表示スレへの投稿前確認を更新した検証用プレリリースです。

## 主な変更

- エッヂの新しいトップページを板一覧として登録・更新した際、スレ見出しを板名として取り込む問題を修正しました。既に不正な板名が保存されている場合は、板一覧を更新してください。
- kenmo.orgでもNG Threadsから「記者だけをNG」を選べます。subject.txtの記者IDを保存し、スレを読んだ後も表示できるようにしました。板ごとの情報を分離し、従来のエッヂ設定リンクも引き続き利用できます。
- IP表示スレへの書き込み前に警告する設定を追加しました。Wi-Fi・モバイル回線を個別に選べ、初期値は両方OFFです。確認できない場合も、その旨を表示します。
- 警告画面の「送信元IPを確認」で、選択した回線から外部サービスipify.orgへ問い合わせられます。取得するIPは参考値です。IPv4／IPv6・VPN・プロキシ・回線変更などにより、投稿先に記録されるIPと異なる場合があります。確認操作をするまで問い合わせません。
- 新しい警告設定も、書き込み内の設定リンクから確認して変更できます。[設定リンク一覧](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/settings-links-list.md)を更新しました。

## 確認範囲

191・226・242のエミュレータで投稿前警告・キャンセル・確認、記者ID、板一覧、標準スレ本文・画像・書き込み画面の基本操作を検証しました。固定フックの元命令・レジスター・例外処理の保持も確認しています。191候補は実機の既存検証用アプリへ署名一致で更新し、起動を確認しました。公開掲示板への投稿・実IP確認サービスへの問い合わせは行っていません。

爆サイは、レス数が変わらず本文だけ変わる隔離データを、通常更新で再取得・再表示できることを191で確認しました。報告スレ8520877では元サイトが返さない51レスが残っており、全件取得の解消を意味しません。実機での各新機能の通し操作・長時間利用・実回線切替・実投稿は未確認です。

- [記者ID・板名・爆サイの検証記録](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/kenmo-edge-bakusai-20261109.md)
- [IP表示スレへの投稿前警告](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/ip-post-warning-20261108.md)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** add scoped kenmo reporters and network-aware IP posting confirmation ([d73afd8](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d73afd860fabbd7dcaf7df49f25e8d0c2178d7f0))

# Haiagaru 1.25.0-dev.16 (2026-11-08)

返信ポップアップのサムネイルエラー表示、自動再生OFF時の音声、絵文字の表示・投稿を修正した検証用プレリリースです。

## 主な変更

- **返信ポップアップへの重なりを修正** — 背面のサムネイル取得失敗表示や再取得・再生ボタンが、返信先の本文・画像に重ならないよう調整しました。
- **自動再生OFF時の背景音声を維持** — Haiagaru動画プレイヤーを開いただけでは音声フォーカスを要求せず、再生を開始したときに要求します（Android 8以降）。
- **絵文字の異体字セレクタ除去を初期ON** — 投稿時・本文表示時にFE0E／FE0Fを除去します。ZWJや漢字の異体字セレクタは保持します。
- **文字化け記号の非表示を初期ON** — 本文の「�」を非表示にします。「本文の文字列置換」で各機能をOFFにできます。TXTファイルの選択は不要です。保存済みDAT・入力中の下書きは変更しません。
- **242の投稿用コピーを修正** — 投稿本文のフィールド対応を修正し、本文以外の入力値を保持します。

## 確認範囲

エミュレータで191・226の先行候補を検証し、最終242候補では投稿データの保持、本文・画像・書き込み画面など644項目の回帰試験、文字処理と音声フォーカス15項目を確認しました。返信ポップアップの遮蔽は実Androidレイアウト41項目で確認しました。新規クラッシュログはなく、公開投稿は0件です。

音声は独立した背景音声フォーカスと実MP4で確認しています。YouTubeアプリそのものとの同時再生、ChMate標準プレイヤー、Android 7以前、実機・長時間利用は今回未確認です。最終候補の191・226への再導入は行っていません。

- [変更内容と検証記録](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/thumbnail-focus-emoji-20261108.md)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** prevent thumbnail overlap and preserve background audio ([19b984d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/19b984dd454985d7335a18b1f4264e06eea2d451))

# Haiagaru 1.25.0-dev.15 (2026-11-08)

HOME更新時の表示位置、板一覧のクラッシュ、爆サイの複数ページ取得を修正し、共有NGのダウンロード済みデータを削除できるようにした検証用プレリリースです。

## 主な変更

- **191：HOME更新時の表示位置を維持** — 更新完了時に一覧が先頭へ戻る処理を修正しました。手動の先頭移動は引き続き使えます。
- **191・226：板一覧のクラッシュを修正** — 一覧の更新通知と表示件数の計算順序を修正し、スクロール中の件数不一致を防ぎます。
- **爆サイの複数ページ取得を改善** — ページ指定のないURLがエラーになる場合は、最初のページを指定して取得します。途中ページの「前スレ」リンクをスレ本文の変更と誤認していた処理も修正しました。
- **爆サイのエラーを読みやすく** — `BKS-759` などの番号と「しばらくしてアクセスし直してください」を表示します。前面では全文を確認できるダイアログも表示し、元サイトのエラー番号も残します。
- **共有NGの受信データを削除** — オンライン共有NGの設定に「共有NGのダウンロード済みデータを削除」を追加しました。保存容量を確認してから削除でき、自動で再取得しないよう共有NGをオフにします。再びオンにすると再取得します。個人NG・レポーター除外・個別解除・端末内編集は保持します。

## 爆サイの取得状況

[報告スレ：つくばの美味しいラーメン店②](https://bakusai.com/thr_res/acode=15/ctgid=111/bid=4437/tid=8520877/)で、実通信による12ページの解析と、スレ本文・500レスの取得を確認しました。残る古い51レスは元サイトが759／778を返すため未取得です。番号を詰めず、該当位置に取得できない理由を表示します。全551レスが取得できた状態ではありません。

## 確認範囲

191・226・242のエミュレータで起動、本文・画像、設定、模擬投稿などの回帰試験を実施しました。191ではHOME更新位置の保持と手動の先頭移動、共有NGの実ファイル削除・容量・設定保持・エラー全文表示も確認しました。実機・長時間利用・実掲示板への投稿は今回未確認で、公開投稿は0件です。

- [板一覧クラッシュの調査と検証](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/board-list-notification-crash-20261108.md)
- [共有NGの容量削除・爆サイのページ取得と確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/shared-ng-cache-bakusai-pages-20261108.md)
- [HOME更新時の位置保持](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/home-refresh-scroll-20261108.md)

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** preserve HOME refresh position and repair board loading ([d883b39](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d883b393b44bfb762c70505f5f211925f7149c7f))

# Haiagaru 1.25.0-dev.14 (2026-11-08)

爆サイの「闇バイトからの転落」ページ内にある関連ニュースを、ChMate標準画面で閲覧できるようにした検証用プレリリースです。

## 主な変更

- 北海道一般求人など、一覧のリンク先が「闇バイトからの転落」になっている板では、そのページ内の関連ニュースを標準のスレ一覧へ表示します。
- ページ表示後に取得されるニュース一覧へ対応しました。今回の取得時点では59スレありました。以前は静的HTMLだけを調べ、この動的なスレ一覧を見落としていました。
- ニュースを選ぶと元の掲示板から本文・レスを取得します。APIの古い板番号は元ページの正式URLで確認し、本文・URLコピー・返信フォームの接続先を合わせます。
- 自動で外部ブラウザを起動する変更ではありません。
- 元APIにレス数がないため、本文取得前の件数は0として表示し、取得後に実際の件数へ更新します。集約一覧から新規スレを作成する場合は、元の板を開くよう案内します。

## テストしたURL

- [闇バイトからの転落](https://bakusai.com/yamibaito/)
- [北海道一般求人](https://bakusai.com/thr_tl/acode=1/ctgid=106/bid=326/)
- [代表スレ：医薬品卸売会社強盗](https://bakusai.com/thr_res/acode=3/ctgid=137/bid=1098/tid=13607621/)
- [取得方式と確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/bakusai-yamibaito-news-20261108.md)

## 確認範囲

実API59件の解析と、代表スレの本文・2レスを確認しました。191・226・242のエミュレータで641・647・644項目が成功し、標準一覧59件・代表本文3件・元URL・通常本文／画像／模擬投稿／HTTPS ONを確認しました。191の実通信でも一覧59件と代表本文3件を取得・表示でき、新規クラッシュログはありません。59スレ全ての本文・全返信を網羅した検査ではありません。実機・長時間利用・実掲示板への投稿は今回は未確認で、公開投稿は0件です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** display Bakusai related news in native thread lists ([1917d92](https://github.com/areteruhiro/Haiagaru-Morphe/commit/1917d9203e07f875c45b4722be91575899c390f0))

# Haiagaru 1.25.0-dev.13 (2026-11-08)

爆サイの求人板でスレ一覧が読み込めない問題を修正した検証用プレリリースです。

## 主な変更

- 福岡お水・ホスト求人など、リンク直後に「(n件)」を表示する求人板の一覧形式へ対応しました。タイトル・レス数を分けて読み取り、ChMate標準のスレ一覧へ表示します。
- 同じ形式の他県のお水・ホスト求人・風俗求人にも共通対応します。
- 一覧が外部求人情報や注意喚起ページへのリンクのみの場合は、通常の掲示板スレがないことを説明します。外部ページをスレとして扱いません。

## 確認範囲とテストURL

47都道府県×求人3種、計141板の1ページ目を実通信で確認しました。通常スレがあった54板（お水・ホスト求人46県、風俗求人8県）では各1スレの本文・返信取得に成功しました。残る87板の1ページ目は外部求人情報または注意喚起リンクのみでした。全ページ・全スレの網羅検査ではありません。

福岡は一覧25スレ、代表スレの本文・返信2件をAndroid実通信で取得し、標準の本文画面で2件表示できました。

- [福岡お水・ホスト求人の板](https://bakusai.com/thr_tl/acode=10/ctgid=135/bid=829/)
- [福岡の代表スレ「小倉」](https://bakusai.com/thr_res/acode=10/ctgid=135/bid=829/tid=5262240/)
- [全141板と取得を確認した54スレのURL・結果](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/bakusai-recruitment-20261108.md)

191のエミュレータで615項目が成功しました。標準本文・画像・模擬投稿画面・元URL・HTTPS有効時の回帰と固定フックの保持を確認し、新規クラッシュログはありません。製品ビルドは通常のLint/R8を含め成功しています。

共通パーサーの修正を含むバンドルですが、今回の最終候補で226・242の画面検証は行っていません。実機・長時間利用・実掲示板への投稿も今回は未確認です。公開投稿は0件です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** parse Bakusai recruitment thread lists ([b24e2de](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b24e2de5328a9039969d49a9980e893c1a1a5896))

# Haiagaru 1.25.0-dev.12 (2026-11-08)

爆サイ・ふたば・あにまんのスレ一覧表示と、爆サイの取得互換性を改善した検証用プレリリースです。

## 主な変更

- 爆サイ・ふたば・あにまんの標準スレ一覧に、スレ作成日時と勢いを表示します。元ページの最初の投稿日時を使用し、バックグラウンドで取得・キャッシュします。日時を確認できない場合はスレ番号から推測しません。
- 爆サイの新しいテキスト形式のスレ一覧に対応しました。通常のHTTPセッションで受け取ったCookieを保持します。
- 爆サイの全ページ取得後も元サイトに番号の抜けがある場合、取得済みのレスを表示し、抜けた番号には理由付きの「未取得」を表示します。取得できない内容を復元済み・削除済みとは扱いません。
- 爆サイがHTTP 200でアクセスエラーを返した場合も、取得成功にせず、元のエラー番号を表示します。

## 確認範囲

以前案内された15地域のBBSメニューそれぞれから、内部の板のスレ一覧・スレ本文まで確認しました。47都道府県の雑談総合、各地域の運輸・交通15板、災害4板・サッカー国内1板の計67板から各1スレを選び、66スレで本文・レスの全件取得に成功しました。残る1スレは元サイトのレス番号6が欠けており、理由付きの未取得枠を表示します。全板・全スレを網羅した検証ではありません。

栃木運輸・交通の代表スレは、191のAndroid実通信でも本文・レス計31件を取得し、標準画面に31件表示できました。サッカー国内も実通信で20件取得・20件表示を確認しています。

191・226・242のエミュレータで、それぞれ615・621・618項目が成功しました。3サイトの作成日時表示、標準本文・画像・元URLコピー・模擬投稿画面・HTTPS有効時を確認しています。製品ビルドと固定フックの命令・レジスター保持検査が成功し、検証中の新規クラッシュログはありません。

今回の勢い追加は表示処理の対応で、勢いによる並べ替えの順序は未検証です。実機・長時間利用・実掲示板への投稿・認証Cookie利用ONでの実通信は今回は未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** show external-board creation dates and momentum ([b624f64](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b624f64d0a1aacea11b04329ad2122d38d38ec74))

# Haiagaru 1.25.0-dev.11 (2026-11-08)

爆サイの一部スレで、ページ番号を変えても同じページが返り503になる問題を修正した検証用プレリリースです。

## 主な変更

- 通常の爆サイ取得にはHaiagaruのクライアント識別情報を使います。他の掲示板の認証画面で保存されたブラウザ用の識別情報が流用され、本文やレスが揃わなくなる問題を修正しました。
- 爆サイ自身の認証Cookieを利用する設定がオンの場合は、認証時のブラウザ識別情報を維持します。

## 確認範囲

報告された「ワカサギ釣り」（ https://bakusai.com/thr_res/acode=1/ctgid=132/bid=2434/tid=3099994/ ）で、修正前は1ページ目・3ページ目を指定しても同じ2ページ目（レス2〜8）だけが返る問題を再現しました。修正版ではAndroidの実通信から本文とレス1〜15を取得し、ChMate標準のスレ画面に16件すべて表示できました。取得できないレスを未取得枠で埋めた結果ではありません。

191のエミュレータで598項目が成功しました。標準の本文・画像・元URLコピー・模擬投稿画面・HTTPS有効時の回帰と、以前報告された爆サイ13585881の取得も確認しています。通常の製品ビルドと固定フック検査が成功し、確認中の新規クラッシュログはありません。

今回の最終候補を使った226・242および実機での画面検証は行っていません。実サイトへの投稿と、爆サイの認証Cookie利用がオンの場合の実通信も今回は未確認です。認証オン時にブラウザ識別情報を維持する処理はテストで確認しています。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** use native client identity for public Bakusai requests ([5db4526](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5db4526aef93a3290166e039298c50b78e3f91ca))

# Haiagaru 1.25.0-dev.10 (2026-11-07)

ふたば・あにまんの投稿結果判定と、爆サイの空のモバイル画面への対応を修正した検証用プレリリースです。

## 主な変更

- ふたばの投稿手続きで発行されるCookieをメモリ内で保持します。Cookieの発行や投稿間隔による明確な拒否には理由を表示し、数秒後の手動再送を受け付けます。投稿できたか不明な結果は自動再送しません。
- ふたばで投稿完了後に返る、タイトルのないスレ移動画面を成功として判定し、標準の書き込み画面を閉じます。同じ板・スレへの移動と完了文を確認します。
- あにまんは、返されたスレ番号・レス番号で投稿成功を判定します。ブラウザ用の移動先URLの形式だけでエラーになり、投稿画面が残る問題を修正しました。
- 爆サイで記事本文・レスが空のモバイル画面になる場合、同じURLのPC表示を一度取得します。最初に本文のない継続ページが返る場合は、1ページ目も確認します。
- 爆サイがレス数を表示しながら一覧を空で返す場合、取得できた記事は表示し、返されないレスには「未取得」と理由を表示します。取得できないレスを復元済みとは扱いません。

## 確認範囲と残る制限

191のエミュレータで595項目が成功しました。標準の本文・画像・元URLコピー、ふたばとあにまんの成功応答で書き込み画面が閉じること、拒否時の本文保持、手動再送と二重送信防止を確認しました。製品ビルドと固定フック検査が成功し、確認中の新規クラッシュログはありません。

実通信では、報告された爆サイ13585881の記事をHTTP 200で取得できました。元サイトは「2レス」と表示しながら一覧を空で返しているため、表示は記事1件と理由付きの未取得枠2件です。2レスの内容まで取得できたものではありません。

ふたばの実投稿成功はPC上のHTTPセッションで1件確認しました。エミュレータでは模擬応答を使った標準書き込み画面の動作を確認しています。あにまんの実投稿は調査環境の投稿前認証がHTTP 403となるため未確認で、実際の成功JSONも未採取です。今回の最終候補を使った226・242および実機での画面検証は行っていません。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **ChMate:** handle site posting receipts and empty Bakusai mobile pages ([ddb95e0](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ddb95e014c310441b8e525dd37b52d8e9a347cd6))

# Haiagaru 1.25.0-dev.9 (2026-11-07)

あにまんの分割ページによる503、爆サイのレス数取得、元URLコピーと本文の段落表示を修正した検証用プレリリースです。

## 主な変更

- あにまんのモバイルページが「1レス目＋最新200レス」だけを返す場合、同じスレのページを取得して番号順に結合します。欠落と誤認して503になる問題を修正しました。ページ内の重複・逆順や全体の欠番は引き続き検査します。
- 爆サイでレス数カウンターのない継続ページが最初に返る場合、スレタイトルの件数を参照します。最初の応答が2ページ目でも1ページ目を読み飛ばさず、地域番号が異なる同じページの二重取得を避けます。
- ポート番号が抜けた登録済みの127.0.0.1のURLも、コピー時は元の掲示板URLへ戻し、開く時は現在の接続先へ復元します。通常URLから標準のスレ画面へ開けます。未登録の板の自動追加や、オフの板の自動有効化は行いません。
- 元URLコピーは通常のテキストに加え、HTMLのリンク、URI形式、複数項目のコピーにも対応します。コピー履歴がオフでも利用できます。
- 外部板のHTML段落・引用ブロックを標準DATで扱える改行に変換し、本文が詰まる問題を修正しました。

## 確認範囲

191のエミュレータで585項目が成功しました。標準のコピー処理が実際のクリップボードへ元URLを格納すること、元URLからの起動、「まどドラ」スレの全82レスについて本文・改行・引用・画像URL・番号・Unicodeが元データと一致することを確認しました（横方向の空白幅の差は除きます）。分割されたあにまん275レスと、爆サイ1000返信＋1レス目の表示も確認しました。

実通信では、報告されたあにまん7596018をHTTP 200で取得し、分割ページの結合後に329行のDATを取得できました。レス数は確認時点の値です。爆サイの1000返信確認は実際の初期HTMLと合成した継続ページによる試験であり、全1000返信を実通信取得したものではありません。

製品ビルドと191の固定フック検査、本文・画像・模擬投稿ダイアログ・HTTPS有効時の回帰確認が完了し、新規クラッシュログはありません。今回の最終候補を使った226・242および実機での検証は行っていません。実サイトへの投稿受理も未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** merge mobile pages and preserve source URLs and paragraphs ([bea511d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/bea511d35a01a3142acf0ae3e573ba49f31e4fc4))

# Haiagaru 1.25.0-dev.8 (2026-11-07)

外部板の取得形式・文字化けを修正し、通常URLから開く／本来のURLをコピーする機能を追加した検証用プレリリースです。

## 主な変更

- 爆サイの佐賀・長崎・大分など、登録URLから地域番号が変わる転送に対応しました。同じカテゴリ・板番号を維持して、スレ一覧とページ分割された本文のリンクを読み込みます。
- ふたば「ニュース表」のスレ一覧で、レス数の表記形式が違うため取得できない問題を修正しました。
- ふたばの「配布」は掲示板ではなくスクリプトの配布ページのため、新規の板一覧への追加対象から外しました。既存の登録を開いた場合は、スレ一覧がない理由を表示します。
- あにまんのスレタイトルなどで、星記号に続く異体字セレクタが文字化けする問題を修正しました。Androidの文字コード判定だけに頼らず、元の文字へ復元できない場合は文字参照で保持します。
- 爆サイ・ふたば・あにまんの通常のスレURLをChMateへ渡して開けるようにしました。対象の板を登録し「使用する」をオンにしてください。未登録の板の自動追加や、オフの板の自動有効化は行いません。
- アプリ内でURLをコピーした際、端末内の127.0.0.1のURLを本来の掲示板URLへ戻します。スレタイトルとURLをまとめてコピーする形式にも対応します。

## 確認範囲と残る課題

191・226・242でパッチ適用・既存フックの保持・起動・本文・画像・模擬投稿ダイアログ・HTTPS有効時の動作を確認し、各307・316・313項目が成功しました。報告されたあにまんの2スレは、取得済みの実HTMLを使い、通常URLから標準画面へ開いて308レス・82レスを表示できました。元URLの変換、コピー用文字列、Android上での文字保持も確認しています。実機での検証は行っていません。

あにまんで以前発生した取得エラーは今回再現できていません。また、爆サイの「ほとんどのスレが開けない」という報告すべての原因を特定したものではありません。引き続き、取得に失敗する元スレURLとエラー詳細の確認が必要です。実サイトへの投稿受理も未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** open and copy source site URLs and fix reported formats ([b040af1](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b040af13044f1b8bbb0fe081650a111c2ea74bb2))

# Haiagaru 1.25.0-dev.7 (2026-11-07)

共有NGの端末内編集と、固定ラベル・短い単語の正規表現による誤検知対策を追加した検証用プレリリースです。

## 主な変更

- オンライン共有NGの「受信した条件・端末内編集・個別解除」から、条件文と正規表現のオン／オフをこの端末だけで編集できます。条件の長押しからも開けます。
- 編集内容は同じ配信条件の同期後も保持します。「配信条件に戻す」で元へ戻せます。編集内容はサーバーへ送信しません。別の条件ハッシュには自動的に引き継ぎません。
- 編集後も最新の報告数・配信停止・レポーター除外・個別除外を反映します。不正な正規表現は保存せず、入力欄にエラーを表示します。明示的に編集した条件は入力内容どおりに適用します。
- 「ﾜｯﾁｮｲ」「ワッチョイ」「IP」などの固定ラベルや括弧・ハイフン等だけの一致を、共有NGの識別根拠にしないようにしました。実際のﾜｯﾁｮｲ・IP値を含む条件は引き続き判定します。
- 共有NGのkeyword正規表現で、短い単語をORで連結して共有条件の文字数制限をすり抜ける条件を自動適用から外します。報告された「ﾜｯﾁｮｲやIPのNGも…」の文章が固定ラベルだけでNGになる問題を、実配信条件から再現して対策しました。すべての正規表現や誤検知を網羅するものではありません。

## 確認範囲

191・226・242のパッチ生成と固定フック検査が成功しました。242のAndroidエミュレータで、共有NG・バックアップ・端末内編集の保存と再読込・同期保持・元へ戻す・票数と配信停止と除外の維持・編集画面と保存エラーとキャンセルを含む51項目が成功しました。ユーザーの指示により1版の確認後に先行配布し、公開開始時点では226・191の最終画面検証は継続中です。実機では未確認です。配信サーバーへの変更はありません。

あにまんの一部実況・安価スレの取得失敗と実サイトの投稿受理は引き続き未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** edit shared NG locally and guard fixed-label matches ([6ea8006](https://github.com/areteruhiro/Haiagaru-Morphe/commit/6ea8006696f998336c15db93138b1e89038539f4))

# Haiagaru 1.25.0-dev.6 (2026-11-07)

バックアップ設定XMLの共通化と、共有NGの正規表現による誤検知を修正した検証用プレリリースです。

## 主な変更

- パッケージ名を変更したChMateでも、標準バックアップの設定XML名と参照名を元の jp.co.airfront.android.a2chMate_preferences.xml に統一しました。実際の設定保存先は各アプリのまま維持します。
- 以前の同一パッケージ名で作成したバックアップも、共通名のXMLが無い場合に復元できます。両方ある場合は共通名を優先します。
- 特定の1文字が文章中に繰り返し現れるだけで一致する、広すぎる共有NGのkeyword正規表現を自動適用の対象外にしました。対象の条件には理由を表示します。通常のパッケージ名の説明文がNGになる報告を再現して対策しました。

## 確認範囲

191・226・242のパッチ適用と固定フックの命令・レジスター・分岐保持を検査しました。エミュレータで共通XML名・共有NGを確認し、226・242では隔離したテスト設定に対する標準復元処理も確認しました。191では全データを扱う復元処理全体の実行は行っていません。ユーザーデータを使った移行は未確認です。誤検知対策は特定形式の共有NG条件に限り、あらゆる誤検知を防ぐものではありません。配信サーバーの変更はありません。

あにまんの一部実況・安価スレの取得失敗と実サイトの投稿受理は引き続き未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** canonicalize backup XML and avoid broad shared NG regex matches ([a7c2244](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a7c2244993d21167ee48e5bff297e60232e31a61))

# Haiagaru 1.25.0-dev.5 (2026-11-07)

爆サイの通常板・スレ本文と、ふたばの一覧タイトルを修正した検証用プレリリースです。

## 主な変更

- 爆サイの文字形式のスレ一覧（栃木災害など）を読み込めるようにしました。画像付きニュース一覧も引き続き利用できます。
- 爆サイの通常モバイル本文をデスクトップ形式と誤認し、スレが開けなくなる問題を修正しました。
- ふたばのカタログにタイトルが無い、または4文字に省略されている場合、通常の板ページから元のタイトル・本文冒頭を取得します。読み取りは同じ板の最大10ページに限定し、取得済みタイトルは上限付きで再利用します。取得できない項目は元のカタログ表記を維持します。
- 取得失敗時に、元サイトのHTTP403や本文解析エラーの短い理由を表示します。

## 確認範囲と未解決事項

191・226・242でパッチ適用、固定フックの保持、起動、標準スレ一覧・本文・画像・模擬投稿を確認し、各276・285・282項目が成功しました。実通信の読み取りで爆サイの事件・事故ニュース133レスと栃木災害13レス、ふたばのねこ・昭和それぞれ50スレの一覧を確認しました。あにまんの一部実況・安価スレで本文を取得できない報告は調査中です。調査環境では実況カテゴリがHTTP403となるため、該当スレURLの確認が必要です。この問題を解決済みとはしていません。

実サイトの投稿受理は引き続き未確認です。サイトの認証や制限に従ってご利用ください。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** parse Bakusai board layouts and restore full Futaba titles ([7bd726b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7bd726bd66d7cf4e51e6d915dd8044157eedbd45))

# Haiagaru 1.25.0-dev.4 (2026-11-07)

履歴のメモリ不足、アップロード済み画像プレビューの切り替え、過去ログのUnicode欠落を修正した検証用プレリリースです。

## 主な変更

- エッヂの履歴タイトルを読むたびに同じ記者情報を保存していた処理を見直しました。変更分を上限付きでまとめ、専用スレッドで保存を直列化します。補助情報の保存がメモリ不足になった場合は保存の再試行を停止し、保存済みのデータは消しません。
- 242のアップロード済みの通常画像プレビューでは、左右のページ送りをChMate標準の処理に任せます。画像ごとにビューアを起動し直す処理との競合を防ぎます。全レスのメディア移動とGIF・動画の専用ビューアへの切り替えは維持します。
- 5ch過去ログのHTML・itest JSONからDATへ変換する際、絵文字や𝕏などShift_JISで表せない文字を数値参照で保持するよう修正しました。UTF-8の過去ログHTMLも判別して読み込みます。既に文字が欠落して保存されたログの自動修復は行いません。

## 確認範囲

ホスト試験で履歴の重複書き込み抑止、並行読み込み、保存中の更新、補助保存のメモリ不足、画像ページ送りの振り分け、Unicodeの保持を確認しました。エミュレータでの確認結果は開発記録に残します。報告されたSony SOG02実機での再現・確認は未実施です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** reduce reporter memory pressure and repair image paging and archived Unicode ([e93a25f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e93a25ff95034a30547b598dda5485f6a2a59a79))

# Haiagaru 1.25.0-dev.3 (2026-11-07)

追加掲示板でHTTPS切り替え設定を有効にした際のTLSエラーを修正した検証用プレリリースです。

## 主な変更

- 「HTTP通信をHTTPSへ切り替える」をONにすると、爆サイ・ふたば・あにまんのローカル板一覧でTLSヘッダエラーになる問題を修正しました。端末内で起動中の追加掲示板サーバーだけHTTPを維持します。
- 標準の掲示板設定から3サイトを追加し、板一覧・スレ一覧・本文・書き込み画面を利用できます。使用する設定は初期OFFです。爆サイは地域・カテゴリ、ふたば・あにまんはカテゴリで板をまとめます。
- 追加掲示板のスレ番号を日時として誤表示しないよう修正しました。爆サイのモバイル表示とページ分割にも対応しました。
- 投稿成功を確認できた場合は標準の投稿ダイアログを閉じます。失敗・認証待ち・結果不明の場合は本文を残します。あにまんの認証画面を開くボタンも追加しました。
- 226のHOME・板・スレの上部検索メニューを補い、下部ツールバーに検索を表示する場合は上部で重複させないようにしました。
- 動画サムネイルのエラー表示を大量に更新した際のレイアウト処理を修正しました。

## 確認範囲と制限

今回のTLS修正は通常ビルドとHTTPS通信方針のホスト試験62項目を確認済みです。3サイトのローカルメニュー取得、外部ホストのHTTPS維持、停止後の例外解除を検証しました。先行配布のため、修正後の191・226・242の標準画面での再検証は公開時点では未完了です。

前版では191・226・242の標準画面と、模擬通信による投稿成功時のダイアログ終了・拒否時の本文保持を確認しています。実サイトでの投稿受理は未確認です。認証・投稿制限は引き続き適用されます。

実サイトのHTML変更やサイト固有の必須項目により、取得・新規スレ・画像添付・投稿が利用できない場合があります。投稿結果が不明な場合は連続送信せず、元スレで確認してください。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** preserve HTTP for active local board gateways ([05dee0d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/05dee0d3fecce6a54860d1e9110c9c002a372bd2))

# Haiagaru 1.25.0-dev.2 (2026-11-07)

爆サイ・ふたば・あにまんのChMate標準画面への対応を追加した検証用プレリリースです。

## 主な変更

- 標準の掲示板設定から3サイトを追加し、板一覧・スレ一覧・本文・書き込み画面を利用できます。使用する設定は初期OFFです。爆サイは地域・カテゴリ、ふたば・あにまんはカテゴリで板をまとめます。
- 追加掲示板のスレ番号を日時として誤表示しないよう修正しました。爆サイのモバイル表示とページ分割にも対応しました。
- 投稿成功を確認できた場合は標準の投稿ダイアログを閉じます。失敗・認証待ち・結果不明の場合は本文を残します。あにまんの認証画面を開くボタンも追加しました。
- 226のHOME・板・スレの上部検索メニューを補い、下部ツールバーに検索を表示する場合は上部で重複させないようにしました。
- 動画サムネイルのエラー表示を大量に更新した際のレイアウト処理を修正しました。

## 確認範囲と制限

191・226・242でパッチ適用、フックのレジスターと元命令保持、起動、標準の本文・書き込み画面を確認しました。送信処理は隔離した模擬通信で検証し、3サイトの投稿ダイアログの成功時終了・拒否時の本文保持を含め191は255項目、226は264項目、242は261項目が成功しました。実サイトでの投稿受理は未確認です。サイトの認証・投稿制限は引き続き適用され、認証が必要な場合は利用者による操作が必要です。

実サイトのHTML変更やサイト固有の必須項目により、取得・新規スレ・画像添付・投稿が利用できない場合があります。投稿結果が不明な場合は連続送信せず、元スレで確認してください。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** add native external boards and verify posting dialog completion ([4e2bc63](https://github.com/areteruhiro/Haiagaru-Morphe/commit/4e2bc633853245c9cce6acfb4280374bdf608082))

# Haiagaru 1.25.0-dev.1 (2026-11-05)

外部板の板一覧、設定リンク、226の検索メニュー、動画サムネイルと全レスのメディア表示を更新した検証用プレリリースです。

## 主な変更

- 191で外部板の板一覧にJavaScriptの文字列が混ざる問題を修正しました。登録した外部板をサイト別に板一覧の最上位へ表示するオプションも追加しました（初期OFF、変更後は再起動）。
- 書き込みからHaiagaru設定を開く・オン／オフする設定リンクと、日本語のリンク作成画面を追加しました。タップ時に現在値と変更内容を表示し、「適用」を押すまで変更しません。
- 226のタブレット表示で、ツールバーから検索を隠した際にも、板名をタップして開くメニューから検索できるようにしました。
- 大きな `video.twimg.com` のMP4では、動画全体のサイズが取得上限を超えていても、容量・時間の上限内で必要な範囲を取得してサムネイル生成を試みます。サーバー応答や動画の構造により生成できない場合は従来の表示を維持します。サムネイルの取得設定もご確認ください。
- サムネイル生成に失敗した場合は、通信・DNS・容量上限・時間切れ・解析失敗などの理由を表示します。「再取得」でサムネイルを再試行でき、「再生」からは取得結果に左右されず元の動画を開けます。解析用プロセスのメモリ不足などによる終了後も、待機後または明示的な再取得で再試行します。
- 「サムネイルから全レスの画像・GIF・動画へ移動」に名称を統一し、ChMate標準の「複数あるときは連続表示ビューア」「常に1枚目から表示」の指定にも対応しました。対象は読み込み済みで表示対象になっているレスのメディアです。検証版で191の連続表示切り替え時に起きたクラッシュも修正し、226・242にも同じ保護を適用しました。

## 確認範囲

191・226・242へのパッチ適用と、変更フックの呼び出し先・レジスター・元命令の保持を検査しました。エミュレータで各80項目と226の検索メニュー5項目（計245項目）が成功しました。実際のサムネイルViewで再取得・再生・画面終了時の後片付け、連続表示の開始位置、設定リンクの確認・適用・キャンセル、外部板表示を確認しています。合成MP4では48MiB超の仮想ファイルから約266KBの範囲取得でフレームを生成でき、解析中断後の復帰も確認しました。最終確認で新規クラッシュログはありませんでした。

報告された実動画でのサムネイル改善、実機での連続操作、実スレ本文の追加スモーク確認は完了していません。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** add confirmed settings links and resilient media previews ([a2bcc53](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a2bcc5311d2a906b6d9ce800fad764768dace23e))

# Haiagaru 1.25.0-dev.1 (2026-11-05)

外部板の板一覧、設定リンク、226の検索メニュー、動画サムネイルと全レスのメディア表示を更新した検証用プレリリースです。

## 主な変更

- 191で外部板の板一覧にJavaScriptの文字列が混ざる問題を修正しました。登録した外部板をサイト別に板一覧の最上位へ表示するオプションも追加しました（初期OFF、変更後は再起動）。
- 書き込みからHaiagaru設定を開く・オン／オフする設定リンクと、日本語のリンク作成画面を追加しました。タップ時に現在値と変更内容を表示し、「適用」を押すまで変更しません。
- 226のタブレット表示で、ツールバーから検索を隠した際にも、板名をタップして開くメニューから検索できるようにしました。
- 大きな `video.twimg.com` のMP4では、動画全体のサイズが取得上限を超えていても、容量・時間の上限内で必要な範囲を取得してサムネイル生成を試みます。サーバー応答や動画の構造により生成できない場合は従来の表示を維持します。サムネイルの取得設定もご確認ください。
- サムネイル生成に失敗した場合は、通信・DNS・容量上限・時間切れ・解析失敗などの理由を表示します。「再取得」でサムネイルを再試行でき、「再生」からは取得結果に左右されず元の動画を開けます。解析用プロセスのメモリ不足などによる終了後も、待機後または明示的な再取得で再試行します。
- 「サムネイルから全レスの画像・GIF・動画へ移動」に名称を統一し、ChMate標準の「複数あるときは連続表示ビューア」「常に1枚目から表示」の指定にも対応しました。対象は読み込み済みで表示対象になっているレスのメディアです。検証版で191の連続表示切り替え時に起きたクラッシュも修正し、226・242にも同じ保護を適用しました。

## 確認範囲

191・226・242へのパッチ適用と、変更フックの呼び出し先・レジスター・元命令の保持を検査しました。エミュレータで各80項目と226の検索メニュー5項目（計245項目）が成功しました。実際のサムネイルViewで再取得・再生・画面終了時の後片付け、連続表示の開始位置、設定リンクの確認・適用・キャンセル、外部板表示を確認しています。合成MP4では48MiB超の仮想ファイルから約266KBの範囲取得でフレームを生成でき、解析中断後の復帰も確認しました。最終確認で新規クラッシュログはありませんでした。

報告された実動画でのサムネイル改善、実機での連続操作、実スレ本文の追加スモーク確認は完了していません。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** add confirmed settings links and resilient media previews ([a2bcc53](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a2bcc5311d2a906b6d9ce800fad764768dace23e))

# Haiagaru 1.24.1 (2026-11-05)

通知の確認間隔画面からの戻り操作と、開いているスレ・板の一括更新の画面反映を修正しました。

## 主な変更

- 「書き込み後の自動監視」「このスレの新着通知」から確認間隔を開いてキャンセルすると、元の設定画面へ戻ります。編集中のチェック状態を維持し、間隔を保存した場合は元画面の間隔表示も更新します。
- 「開いているスレ・板を一括更新」で、作成済みのタブにはChMate標準の更新コマンドを送り、表示中のスレ本文・板のスレ一覧にも更新を反映するようにしました。未作成の休止タブはバックグラウンド取得を続け、直接更新したタブの二重取得や登録対象の追加巡回を抑制します。

## 確認範囲

191・226・242へのパッチ適用、標準更新メソッドの元命令とレジスター保持、版別の呼び出し先を検査しました。隔離エミュレータで各33項目（計99項目）が成功し、242ではキャンセル時の画面復帰・未保存チェック状態の保持などUI試験6項目も成功しました。新規クラッシュログはありませんでした。実通信での複数スレ・板の一括更新と実機での連続操作は未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* retain notification settings on cancel and refresh live tablet pages ([c051d15](https://github.com/areteruhiro/Haiagaru-Morphe/commit/c051d1566513e3138a6f12e41043bf6dae34c163))

# Haiagaru 1.24.0 (2026-11-05)

開いているスレ・板の一括更新を追加し、UAの選択表示とNG登録画面を整理しました。

## 主な変更

- 「開いているスレ・板を一括更新」をツールバーとジェスチャーの設定に追加しました。タブレットの両ペインにあるタブを対象に、更新対象への登録なしでまとめて確認できます。スレは本文、板はスレ一覧を取得し、同じ対象は重複させません。
- UAテンプレートは選択中の名前・UA全文・有効状態を表示し、選択画面でもチェックで判別できるようにしました。カスタムUAも区別できます。
- 追加の「登録済みNG（有効／無効）」ダイアログを廃止し、標準のNG編集画面を直接使うようにしました。登録済みのNGルールは維持します。

## 確認範囲

191・226・242へのパッチ適用、変更したフックの元命令とレジスター保持を検査しました。隔離エミュレータでタブ取得・対象の重複除去・本文取得範囲・UA選択・NGフック除去など各33項目（計99項目）、UA関連のホスト試験19項目が成功し、新規クラッシュログはありませんでした。実通信での複数板・スレの一括取得と実機での連続操作は未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* add open tablet tab refresh and clarify UA selection ([7e27850](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7e27850cc55eb4f71d679307bfe800c8657edd03))

# Haiagaru 1.23.1 (2026-11-05)

スレ内検索の戻る操作とサムネイルの再生マークを修正し、外部板の認証メニューを初期ONにしました。

## 主な変更

- 191・242で、スレ内検索の入力欄を閉じるための戻る処理が有効にならない経路を修正しました。キーボードはAndroid標準の戻る操作で先に隠し、検索欄を閉じた後は通常の画面遷移に戻ります。226は入力状態の呼び出し構造が異なるため、この変更の対象外です。
- 191・226・242で、取得済みGIFサムネイルを再表示した際に再生マークが消える経路を修正しました。別URLへの切り替え時は旧マークを消去し、動画用の再生マーク・手動再取得・エラー処理は従来の動作を維持します。
- 「メニューに外部板の認証ページを表示」の初期値をONにしました。保存済みのON/OFF設定は維持します。

## 確認範囲

3版へのパッチ適用と元命令・レジスターの保持を検査し、隔離エミュレータで検索の戻る処理とサムネイルの合成データ試験365項目を確認しました。今回の利用者報告は発生版・実症状が未確認で、報告された症状と修正経路が同じ原因かは確定していません。実機や実スレでのキーボードから検索終了までの連続操作は未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* restore thread search back handling and thumbnail playback badges ([5801a07](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5801a072b3424cb383d55226cbe43008c772b36b))
* show external board authentication menu by default ([1776df8](https://github.com/areteruhiro/Haiagaru-Morphe/commit/1776df81f862613e8a722947c959e8c4303615bb))

# Haiagaru 1.23.0 (2026-11-05)

サムネイル表示のちらつき対策を191・226・242へそろえ、通常のChMateからのアーカイブ取り込みと、Shizukuによる選択式の上書き移行を追加しました。

## 主な変更

- 242の非同期読み込み開始通知で取得済みサムネイルが一瞬消える経路を修正しました。191・226も、通常の再取得と同じURLのレス再表示で画像を保持します。手動再取得・別URLへの切替・エラー処理は維持します。
- ローカルのアーカイブフォルダ・ZIPからDAT・IDXを復元できます。対象を個別／全選択し、同名ファイルは確認後に上書きします。元データと選択していない項目は変更しません。
- 任意パッチ「Migrate ChMate data with Shizuku」を復元しました。移行元パッケージを指定し、Android/data/パッケージ名/files/2chMate 内のフォルダ・ファイルを個別／全選択して上書き移行できます。Android 7以降・Shizuku v13以降が必要です。アプリ内部の設定領域は対象外です。
- 共有NGの文字列検索を索引化し、不要なHTML変換を削減しました。同じレスの判定結果や正常に完了した正規表現の非一致を再利用し、追加レス・本文や条件・除外設定の変更は再判定します。テキスト再利用の件数・容量も設定できます。
- 「共有NG条件確認」からレポーター単位で現在・今後の報告を除外できます。他のレポーターの票は残し、除外設定はバックアップに含まれます。必要な報告数の初期値は1です。保存済みの値は維持します。
- 未読スレ・スレ内URLを開く処理と、復元後のDAT件数整合、板のお気に入り・標準設定のバックアップ、下部フィルターの表示復帰を改善しました。
- 更新対象のスレをHOMEや履歴から確認でき、スレ末端スワイプ・巡回ジェスチャーでも更新します。履歴への対象タブ追加は初期OFFのオプションです。
- スレ内検索の日付・曜日だけによる一致を結果から除外し、共有NGの条件チェック表示と新着通知の監視期限・管理を修正しました。
- けんも板のスレ立てコマンド18種類、Android 14のUAテンプレート、191の最低限構成で接続再利用抑止・高速IP切替・進捗通知集約をオンにする設定を追加しました。
- 保存用スレダイアログの機能オン／オフを削除し、ツールバーのトグルに従うようにしました。ローカル自動バックアップの保存先選び直しも改善しました。

## 確認範囲

242のサムネイルちらつきは、プレリリース適用後に利用者から解消報告をいただいています。対応版へのパッチ適用、元命令・レジスターの比較、隔離エミュレータでのサムネイル保持、移行処理の制御試験と新規クラッシュログを確認しています。Shizuku移行は合成AIDLサービスを使った選択・上書き処理の試験で、実際の移行元アプリを用いた全データ移行は未確認です。フォルダ選択でAndroid/dataを開けない場合は、元フォルダをDownloadなどへコピーするか、任意のShizuku移行パッチをご利用ください。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* enable direct shared NG checkbox actions and default history targets off ([10e18d9](https://github.com/areteruhiro/Haiagaru-Morphe/commit/10e18d92a9550652e347558d90aa750d06d159ca))
* open older current-server thread links before fetching DAT ([432052b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/432052bfbd730c3de96e89dba85f1f7c10ee11eb))
* preserve board backups and recover pinned filters and shared NG choices ([966f66e](https://github.com/areteruhiro/Haiagaru-Morphe/commit/966f66e2a98a777d3baa5a1e77dcb375027fdefc))
* reconcile restored DAT counts and reduce attachment URL overhead ([7c78146](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7c781464f5e8600284abdb1ee0f6a6b82581d42c))
* redraw shared NG choices and manage thread watch lifetimes ([2560d34](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2560d3436f31fc2e3303db68e074eafb1c9e2742))
* refresh selected threads from gestures and add history target tab ([a0624fc](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a0624fc2f9d7fb852f3eaa5232a6023e456e6274))
* retain 242 thumbnails during asynchronous loading notifications ([0f6e214](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0f6e2140c1c1fe572fd4977245dde75d0453f02b))
* update standard connection template and migrate legacy settings ([ca057c7](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ca057c71ec3d9f9446e3e610fac2f52cb9564231))
* use toolbar toggles for saved response actions ([5e2787e](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5e2787e196a8a5fb266b1c79a43de888b472e05b))

### ✨ New Features

* add HOME refresh-target tab and bottom history selection ([6dbc55f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/6dbc55f7ad6fa7bd238bbf8d8adafa6fa1cb81fe))
* add persistent shared NG reporter exclusions and Kenmo commands ([0fd4d23](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0fd4d23872894a42e6dc80a6812947a981a59e1d))
* add refresh-target history and exclude header search hits ([8d6d209](https://github.com/areteruhiro/Haiagaru-Morphe/commit/8d6d2099a4b856d72bc57a87acacf096ff04ed2f))
* make refresh targets in history popup optional ([0b0704c](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0b0704c04adf6901163fbd4ab415e1c6abb5266e))
* restore selective data migration and retain native thumbnails ([a91d881](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a91d881600a734b7e1fc2da3215a1d7a1fea941c))

### 🔧 Improvements

* index shared NG literals for threads with many conditions ([f28f244](https://github.com/areteruhiro/Haiagaru-Morphe/commit/f28f244f6d0932963d3cc787ce78eaceb4ede057))
* reduce optional unread thread preparation and native AA scans ([2cfe5d3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2cfe5d3f844d033302113d7f06abbfa1234175b5))
* reuse NG plain text with configurable memory limits ([d6c5f61](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d6c5f61bc38d2878889c55cb99482f7603f70e8b))

# Haiagaru 1.23.0-dev.15 (2026-11-04)

242のスレ本文で、取得済みサムネイルが再読み込み通知によって一瞬消える経路を修正しました。

## 変更内容

- 非同期画像デコードの開始通知でも、通常の再取得中は表示済みサムネイルを保持します。既存の再取得開始・デコード予約時の保護に、漏れていた開始コールバックの保護を追加しました。
- 手動再取得、別URLへの切替、取得エラーは従来の表示更新を維持します。191・226の処理は変更していません。

## 確認範囲

242の隔離エミュレータで、修正前の開始コールバックによる画像消去を再現し、修正後は100回の通知でも画像と画素が保持されること、手動再取得・URL変更・エラー時の消去を確認しました。計106項目の制御試験と、元命令・レジスター・完了コールバックの比較、Lint/R8ビルドが成功しています。報告動画と同じ条件での自然発生の連続点滅、および実機での最終画面確認は未確認です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* retain 242 thumbnails during asynchronous loading notifications ([0f6e214](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0f6e2140c1c1fe572fd4977245dde75d0453f02b))

# Haiagaru 1.23.0-dev.14 (2026-11-04)

共有NGが多いスレの初回判定と再表示を軽量化し、レポーター単位の除外とけんも板のスレ立てコマンドを追加しました。

## 変更内容

- 同じレスの共有NG判定結果を再利用します。新しいレス・内容の変更・共有条件や除外設定の変更は再判定します。正常に完了した正規表現の非一致も再利用し、タイムアウトした非一致は次回再試行します。
- 初回判定でも、ID・名前でNGが確定したレスの不要な本文変換を省きます。安全に解析できる正規表現は必要文字列の有無で候補を絞り、最終判定は従来の正規表現で行います。
- レス長押しの「共有NG条件確認」に「このレポーターをすべて除外（今後も）」を追加しました。同じ条件への他のレポーターの票は残します。解除はオンライン共有NG設定から行え、除外設定は設定バックアップに含まれます。
- 必要な報告数の初期値を1に変更しました。保存済みの値は維持します。
- けんも板のスレ立てコマンド18種類を追加しました。再認証の秒数・最大レス数は挿入前に編集できます。本文への挿入だけで、自動投稿はしません。
- 191の最低限構成でも、接続再利用の抑止・代替IPへの切替高速化・進捗通知の集約をオンにします。通常の初期設定もオンを維持します。
- ローカル自動バックアップで、保存先を変更する操作と、前の保存先を指定せず選び直す操作を分けました。
- 保存用スレのダイアログから「レス保存機能」の切替を削除しました。「レスを保存」「保存済みレスを見る」の表示はツールバー設定のトグルに従い、以前の機能オフ設定には抑止されません。

## 確認範囲

共有NG判定・正規表現の事前判定・報告者の票の除外・配信互換性をテストしました。226実機では除外・解除・将来の条件への適用・バックアップ復元を確認しています。対応3版のNGフックは検査済みです。最終差分のエミュレータでの設定変更操作は未確認です。再表示時の速度改善は191実機で利用者から確認されています。初回のスレ表示時間の改善幅は、端末・本文・条件によって異なります。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* use toolbar toggles for saved response actions ([5e2787e](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5e2787e196a8a5fb266b1c79a43de888b472e05b))

# Haiagaru 1.23.0-dev.13 (2026-11-04)

共有NGが多いスレの初回判定と再表示を軽量化し、レポーター単位の除外とけんも板のスレ立てコマンドを追加しました。

## 変更内容

- 同じレスの共有NG判定結果を再利用します。新しいレス・内容の変更・共有条件や除外設定の変更は再判定します。正常に完了した正規表現の非一致も再利用し、タイムアウトした非一致は次回再試行します。
- 初回判定でも、ID・名前でNGが確定したレスの不要な本文変換を省きます。安全に解析できる正規表現は必要文字列の有無で候補を絞り、最終判定は従来の正規表現で行います。
- レス長押しの「共有NG条件確認」に「このレポーターをすべて除外（今後も）」を追加しました。同じ条件への他のレポーターの票は残します。解除はオンライン共有NG設定から行え、除外設定は設定バックアップに含まれます。
- 必要な報告数の初期値を1に変更しました。保存済みの値は維持します。
- けんも板のスレ立てコマンド18種類を追加しました。再認証の秒数・最大レス数は挿入前に編集できます。本文への挿入だけで、自動投稿はしません。
- 191の最低限構成でも、接続再利用の抑止・代替IPへの切替高速化・進捗通知の集約をオンにします。通常の初期設定もオンを維持します。
- ローカル自動バックアップで、保存先を変更する操作と、前の保存先を指定せず選び直す操作を分けました。

## 確認範囲

共有NG判定・正規表現の事前判定・報告者の票の除外・配信互換性をテストしました。226実機では除外・解除・将来の条件への適用・バックアップ復元を確認しています。対応3版のNGフックは検査済みです。最終差分のエミュレータでの設定変更操作は未確認です。再表示時の速度改善は191実機で利用者から確認されています。初回のスレ表示時間の改善幅は、端末・本文・条件によって異なります。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。

## 追加ファイル

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip` ／ `haiagaru-image-vpn-v2.zip` を展開せず指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* add persistent shared NG reporter exclusions and Kenmo commands ([0fd4d23](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0fd4d23872894a42e6dc80a6812947a981a59e1d))

# Haiagaru 1.23.0-dev.12 (2026-11-04)（検証用）

オンライン共有NG有効時の入力準備を見直し、テキスト再利用の上限設定を追加した検証用プレリリースです。**端末での起動・本文／画像表示・設定画面操作・速度改善は未確認です。** 静的修正・検証用公開として配布します。

## 今回の変更

- NG判定の入力を準備する際、同じHTML本文・名前からのテキスト変換結果をメモリ内で再利用するようにしました。NG判定結果を保存する仕組みではなく、共有条件・除外設定は従来どおり再判定します。
- 「オンライン共有NG」→「NG判定用テキストの再利用設定」を追加しました。最大件数と最大容量（入力＋変換結果の合計文字数）を個別に設定できます。初期値は512件・100万文字です。
- どちらかを0にすると再利用を無効にします。保存すると反映し、上限を下げると余分なキャッシュを破棄します。「初期値に戻す」は入力値を戻し、保存して反映します。
- 容量は文字数で、100万文字は文字データ約2MB＋管理領域です。大きくするとメモリ使用量が増えます。設定値はHaiagaruバックアップの「設定」に含まれ、メモリ内のキャッシュ内容は保存しません。
- 226では、NGフラグの確認時に本文・名前まで再変換していた処理を、必要なレス番号だけ読むよう変更しました。共通の変換結果再利用は191／226／242に適用します。新しいバイトコードフックは追加していません。

## 確認範囲と残確認

キャッシュの上限・0で無効化・再有効化・縮小・文字列の衝突・本文変更・複数スレッドの競合など5,020項目に成功しました。同一入力5,000回では変換器の呼び出しは1回でした。AndroidのHTML変換や実スレの時間計測とは異なります。既存の共有NG index10,306項目、正規表現17項目、個別除外263項目も再成功しています。通常Lint付きビルドとローカルMPPの整合性・設定クラスの同梱を確認しました。

今回候補の端末導入、HTML変換の実動作、本文／画像表示、設定の入力・保存・キャンセル、バックアップ往復、クラッシュと速度は未確認です。重複する本文が少ない場合は初回の変換負荷が残り、標準NGや正規表現多数にも別の負荷があり得ます。指定スレの遅延が解消したことを示すものではありません。

前版の文字列検索・AA判定・フィルター最適化・スレURL遷移修正、板お気に入り移行・標準バックアップZIP往復・常設フィルターの不定期消失・本文キャッシュ修復、242の「更新対象に含む」の重なりも端末再確認は未完了です。今回GASの変更や実機への自動導入は行っていません。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🔧 Improvements

* reuse NG plain text with configurable memory limits ([d6c5f61](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d6c5f61bc38d2878889c55cb99482f7603f70e8b))

# Haiagaru 1.23.0-dev.11 (2026-11-04)（検証用）

共有NGが多いスレの検索処理と、古い5chスレURLの画面遷移を見直す検証用プレリリースです。**端末での起動・本文／画像表示・設定切替・リンクタップと速度改善は未確認です。** 静的修正・検証用公開として配布します。

## 今回の変更

- 共有NGの通常NGワード・名前・トリップが多い場合、複数の文字列をまとめて検索し、レス本文を条件数だけ繰り返し検索する処理を減らしました。少数条件では従来方式を使い、大きすぎる検索器の生成を避ける上限も設けています。
- 板／全板・種類・票数・失効・個別除外の条件は維持します。正規表現、ChMate標準NGと連鎖NGの判定方式は変更していません。
- 現行5chサーバーのスレを、作成から90日以上という理由だけで画面遷移前の過去ログ取得へ回す処理を外しました。画面を先に開き、既存のバックグラウンド処理で本文を取得します。作成日だけを理由にitestへ書き換える処理も外しました。
- 閉鎖済みの旧サーバー・旧2ch.net向けの復旧、Talk／VIP向けの処理、本文取得時の過去ログ取得への切り替えは維持する実装です。
- 191／226／242共通の処理に反映しています。今回、新しいバイトコードフックは追加していません。

## 確認範囲と残確認

通常文字列検索は95,552件の等価比較、共有NG indexは10,306項目、正規表現17項目、個別除外263項目、URL経路は87項目に成功しました。通常Lint付きビルドとローカルMPPの整合性・変更コードの同梱も確認しました。これらはAndroid端末上の動作確認ではありません。

PC上の合成試験では2,000条件に一致しない5,500文字の検索1,000回が約2,226msから約20msになりました。検索部分だけの1回のホスト測定で、スレを開く速度やAndroidでの改善率を表すものではありません。標準NGや正規表現が多い場合には別の負荷が残ります。

今回候補の端末導入、本文・画像表示、スクロール、設定切替、リンクタップ、旧サーバー復旧、クラッシュと実時間の確認が残っています。遅延の主因特定・解消を保証するものではありません。前版のAA判定・フィルター最適化、板お気に入りの実移行・標準バックアップZIPの往復・常設フィルターの不定期消失・本文キャッシュ修復、242の「更新対象に含む」の重なりも端末再確認は未完了です。

GASのBAN設定は管理側で反映済みで、アプリ更新は不要です。今回のアプリ公開にGASの変更やレポーター識別子は含みません。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* open older current-server thread links before fetching DAT ([432052b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/432052bfbd730c3de96e89dba85f1f7c10ee11eb))

### 🔧 Improvements

* index shared NG literals for threads with many conditions ([f28f244](https://github.com/areteruhiro/Haiagaru-Morphe/commit/f28f244f6d0932963d3cc787ce78eaceb4ede057))

# Haiagaru 1.23.0-dev.11 (2026-11-04)（検証用）

スレ本文中の古い5chスレURLをタップしてから画面が開くまでの待ちを見直す検証用プレリリースです。**端末でのリンクタップ・本文取得・表示と速度改善は未確認です。** 静的修正・検証用公開として配布します。

## 今回の変更

- 現行5chサーバーのスレを、作成から90日以上経ったという理由だけで画面遷移前の過去ログ取得に回す処理を削除しました。
- これらのURLはスレ画面を先に開き、既存のバックグラウンド処理で本文を取得します。作成日だけを理由にitestへ書き換える処理も外しました。
- 閉鎖済みの旧サーバー・旧2ch.net向けの復旧、Talk／VIP向けの既存処理と、本文取得時の過去ログ取得への切り替えは維持する実装です。
- 191で報告されたURLをもとに修正しました。191／226／242共通の処理に反映し、新しいバイトコードフックは追加していません。

## 確認範囲と残確認

報告URL、現行サーバー、旧サーバー、外部ホスト境界、HTTPS化などの87項目と、通常Lint付きビルド、ローカルMPPの整合性・変更した処理の同梱を確認しました。これらはAndroid端末上の動作確認ではありません。

利用者端末で遷移前の取得が実行されていたことや、通信・解析・描画別の所要時間は未計測です。今回候補の端末導入、実際のリンクタップ・本文取得・本文／画像表示・旧サーバー復旧、修正前後の速度とクラッシュの確認が残っています。待ち時間の解消を保証するものではありません。

前版のAA判定・フィルター最適化の端末動作と速度、板お気に入りの実移行・標準バックアップZIPの往復・常設フィルターの不定期消失・本文キャッシュ修復、242の「更新対象に含む」の重なりも引き続き未確認です。今回のアプリ公開にGASの変更は含みません。レポーターのBANは管理側の設定で別途反映済みで、アプリ更新は不要です。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* open older current-server thread links before fetching DAT ([432052b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/432052bfbd730c3de96e89dba85f1f7c10ee11eb))

# Haiagaru 1.23.0-dev.11 (2026-11-04)（検証用）

スレ本文中の古い5chスレURLをタップしてから画面が開くまでの待ちを見直す検証用プレリリースです。**端末でのリンクタップ・本文取得・表示と速度改善は未確認です。** 静的修正・検証用公開として配布します。

## 今回の変更

- 現行5chサーバーのスレを、作成から90日以上経ったという理由だけで画面遷移前の過去ログ取得に回す処理を削除しました。
- これらのURLはスレ画面を先に開き、既存のバックグラウンド処理で本文を取得します。作成日だけを理由にitestへ書き換える処理も外しました。
- 閉鎖済みの旧サーバー・旧2ch.net向けの復旧、Talk／VIP向けの既存処理と、本文取得時の過去ログ取得への切り替えは維持する実装です。
- 191で報告されたURLをもとに修正しました。191／226／242共通の処理に反映し、新しいバイトコードフックは追加していません。

## 確認範囲と残確認

報告URL、現行サーバー、旧サーバー、外部ホスト境界、HTTPS化などの87項目と、通常Lint付きビルド、ローカルMPPの整合性・変更した処理の同梱を確認しました。これらはAndroid端末上の動作確認ではありません。

利用者端末で遷移前の取得が実行されていたことや、通信・解析・描画別の所要時間は未計測です。今回候補の端末導入、実際のリンクタップ・本文取得・本文／画像表示・旧サーバー復旧、修正前後の速度とクラッシュの確認が残っています。待ち時間の解消を保証するものではありません。

前版のAA判定・フィルター最適化の端末動作と速度、板お気に入りの実移行・標準バックアップZIPの往復・常設フィルターの不定期消失・本文キャッシュ修復、242の「更新対象に含む」の重なりも引き続き未確認です。今回のアプリ公開にGASの変更は含みません。レポーターのBANは管理側の設定で別途反映済みで、アプリ更新は不要です。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* open older current-server thread links before fetching DAT ([432052b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/432052bfbd730c3de96e89dba85f1f7c10ee11eb))

# Haiagaru 1.23.0-dev.10 (2026-11-04)（検証用）

未読が多いスレの表示処理を見直すための検証用プレリリースです。**端末での起動・本文／画像表示・設定切替の動作と速度改善は未確認です。遅延の解消を保証するものではありません。** 利用者指定の静的修正・検証用公開として配布します。

## 今回の変更

- フィルターの件数表示がオフの場合、件数を計算するための全レスの画像・動画URL分類とHTML変換を省くようにしました。
- 件数表示・人気レスの追加機能がすべてオフの場合、人気レス用の行・レス・レイアウト配列のコピーを省くようにしました。226／242にも追加フィルター無効時に元の一覧を返す経路を追加しました。
- 件数表示・人気レス表示を後からオンにした際は、必要な情報を再構築する処理を追加しました。
- ChMate 191／226／242本体のAA判定で、判定結果が確定した後の本文走査を省くようにしました。文字範囲・比率・短文条件とnull時の元の入力チェックを保持する実装です。通常の非AA本文では全文走査が残ります。

## 確認範囲と残確認

通常Lint付きビルド、3版への最終候補のパッチ適用・署名、元の命令・分岐・レジスターの保持と追加呼び出しを確認しました。各版の元のAA判定命令を使ったホスト試験は各70,326件、Java参照判定との比較は296,911件とnull契約、既存の直接返信判定は7項目に成功しています。これらはAndroid端末上の動作確認ではありません。

初期設定では開くまで、最低限構成では開いた後にも遅いとの報告があり、主因は未特定です。通信待ち・本文取得／解析・描画・設定切替の所要時間は未計測です。フィルターのオン／オフ・件数表示・人気レスと、191／226／242での起動・本文・画像・操作・クラッシュの確認が残っています。実機への導入やGASの変更は行っていません。

前版から残る板お気に入りの実移行・標準バックアップZIPの往復・常設フィルターの不定期消失・本文キャッシュ修復の端末動作、242の「更新対象に含む」の重なりの再確認も未完了です。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🔧 Improvements

* reduce optional unread thread preparation and native AA scans ([2cfe5d3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2cfe5d3f844d033302113d7f06abbfa1234175b5))

# Haiagaru 1.23.0-dev.9 (2026-11-04)（検証用）

バックアップ・下部フィルター・共有NG除外の修正を試すためのプレリリースです。**板お気に入りの実移行・標準バックアップZIPの往復・フィルターの不定期消失・本文キャッシュ修復の端末動作は未確認です。**

## 今回の変更

- Haiagaruバックアップの「お気に入り・閲覧履歴」に板情報も追加しました。新しく作るバックアップから板のお気に入り・並び順を保存します。既存板の接続先などは保持し、不足分同期では既存板を優先します。古いバックアップに保存されていない板お気に入りは復元できません。
- パッケージ名変更時、ChMate標準バックアップが実際の標準設定ストアを参照するよう修正しました。XML名は「変更後のパッケージ名_preferences.xml」です。元のパッケージ名の場合は従来のXML名です。
- 「下部フィルターを常に表示」がオンのとき、表示復帰やパネルの取り外しを検出して再配置する処理を追加しました。
- Haiagaruのバックアップ設定へ「本文キャッシュの整合性を修復」を追加しました。履歴を退避してから、DATがない／空なのに取得済み扱いの行だけを補正します。既読位置・書き込みマークは保持する実装です。修復後はChMateを再起動し、通常の更新・巡回を行ってください。本文を自動で全件取得する機能ではありません。
- 共有NG除外をAndroid標準のチェック付き一覧へ変更しました。チェック部分と文字部分から選択でき、検索中の選択を保持します。

## 確認範囲と残確認

利用者指定の静的修正・検証用公開として、通常Lint付きの最終ビルドとMPP整合性を確認しました。標準バックアップの設定名修正は先行候補を191／226／242へ適用し、対象定数以外の命令・レジスター・分岐を保持することを確認しています。最終候補APKでの端末導入とZIPの生成・復元は未実施です。

共有NGの先行候補では3版のエミュレータで、検証用の親メニューを実タップして本番の条件確認画面を開き、チェック部分・文字部分のオン／オフ表示と保存、12条件の検索・隠れた選択の保持・保存後の再表示を確認しました。検索モデル15項目・UA21項目も各版成功し、新規対象アプリのクラッシュはありませんでした。実スレ長押しを起点とする通し試験や利用者実機での解消確認とは区別します。

最終修正後の板移行・本文キャッシュ修復・常設フィルターの実動作と速度改善は未検証です。今回変更していない本文・画像／GIF／動画の広範な再検証も省略しています。実機への自動導入・掲示板への投稿・GASの変更は行っていません。242の「更新対象に含む」の重なりは報告画面の再確認が未完了です。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* preserve board backups and recover pinned filters and shared NG choices ([966f66e](https://github.com/areteruhiro/Haiagaru-Morphe/commit/966f66e2a98a777d3baa5a1e77dcb375027fdefc))

# Haiagaru 1.23.0-dev.8 (2026-11-04)（検証用）

スレを開く際の遅延・復元後の本文不足について、静的修正を試すためのプレリリースです。**端末での復元動作と速度改善は未確認です。改善確認済みの正式版ではありません。**

## 今回の変更

- 履歴に取得済みレス数が保存されていても、実際のDATがない／空の場合に、巡回で本文取得が省略される条件を補正します。補正は復元対象スレの取得済み数のみで、既読数・サーバーのレス数・既読位置・書き込みマークは保持する実装です。
- ZIPはDATの書き戻し後に補正します。本文があるスレは変更しません。すでに復元した状態へ補正を適用する場合は、この版で「お気に入り・閲覧履歴」を再復元してください。バックアップにDATが含まれていなければ、本文は通常の取得処理で取得します。
- 画像関連のURL判定で、同じ正規表現のコンパイルと設定の繰り返し読み取りを減らしました。画像・GIF・動画の取得方針と添付順は変更しません。

## 確認範囲

利用者の「静的に一回修正」「検証用としてプレリリース」の指定に基づく公開です。通常Lint付きのビルドと、既存URL56・GIF34・添付順7の合計97項目が成功しています。新規バイトコードフックはありません。

復元補正の実DB動作、修正後の画面操作・画像表示・クラッシュログ・速度比較は未検証です。改善率や、今回の遅延がすべて解消することは確認していません。実機への自動導入・掲示板への投稿・GASの変更は行っていません。復元前のデータは既存のバックアップ機能で保持してください。

242の「更新対象に含む」の重なりは、報告画面の再確認が未完了です。共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* reconcile restored DAT counts and reduce attachment URL overhead ([7c78146](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7c781464f5e8600284abdb1ee0f6a6b82581d42c))

# Haiagaru 1.23.0-dev.7 (2026-11-04)

## 今回の追加・修正

- 接続設定の標準テンプレートを更新し、保存済みの旧テンプレートを移行します。独自の設定値・他の選択肢・有効／無効の設定は保持します。

## 確認範囲と残確認

191／226／242の隔離エミュレータで、設定画面のテンプレート選択、旧設定の移行、独自設定と有効／無効の保持、リクエストのクライアント識別名・版番号と他ヘッダーの保持を確認しました。ネットワークに接続せず検証し、実サイトでの認証・投稿の受理は未確認です。試験用の設定は復元しています。新しいバイトコードフックは追加していません。

今回変更していないスレ本文・画像／GIF／動画の広範な再検証は、既存の利用者指定により省略しています。242の「更新対象に含む」の重なりは、報告画面の再確認が未完了です。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* update standard connection template and migrate legacy settings ([ca057c7](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ca057c71ec3d9f9446e3e610fac2f52cb9564231))

# Haiagaru 1.23.0-dev.6 (2026-11-04)

## 今回の追加・修正

- 共有NG条件確認で、内部の選択だけ変わって画面のチェックが付かない問題を修正しました。選択変更を画面へ再描画し、条件IDごとの選択を検索・一覧再構築後も保持します。
- 新着通知はスレ個別設定を優先します。「書き込み後の自動監視」の返信限定・返信後停止は新規登録時の初期設定と明記し、登録済みスレを上書きしません。
- 「通知の監視スレ一覧・停止・再開」を追加しました。登録スレの状態を確認し、個別設定・停止・再開・解除ができます。
- 監視期限を1時間・6時間・1日・3日・7日・30日／期限なしから選べます。新規登録の初期値は7日、既存登録は期限なしを維持します。期限切れでは通信せず、最後の監視が終わると定期ジョブも解除します。期限はバックアップへ保存し、復元で延長しません。
- dat落ちの監視停止を追加しました。正常なスレ一覧で3回以上・30分以上見つからず、DATも404／410の場合に停止します。一時的な認証・通信エラーだけでは停止しません。
- レス長押しツールバーで、共有ボタンを設定していない場合も標準項目とHaiagaru追加項目を保存順に配置します。

## 確認範囲と残確認

191／226／242の隔離エミュレータで、共有NGチェック部分・文字部分の実タップ、画面上のチェック表示のオン／オフと保存を確認しました。検索と選択保持は各15項目、履歴初期オフ・保存済みオン維持・4/5タブ切替は各48項目です。

通知の設定優先・期限・dat落ち判定・バックアップ・返信限定通知と停止、および各版の標準メニューでの保存順を確認しました。監視一覧の停止・期限選択・再開・解除は実タップでも確認しています。通信は合成応答で試験し、外部通信・掲示板への投稿・共有NG送信は行っていません。試験用設定は復元しています。

検証スレを開いて長押しする通し経路の再試験は、自動承認レビューが「blocked by policy」と拒否したため未実施です。共有NGは本番の条件確認ダイアログを直接開いて確認しています。242の「更新対象に含む」の重なりについては、報告画面の再確認が未完了です。今回変更していない本文表示・画像／GIF／動画の広範な再検証は、既存の利用者指定により省略しています。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* redraw shared NG choices and manage thread watch lifetimes ([2560d34](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2560d3436f31fc2e3303db68e074eafb1c9e2742))

# Haiagaru 1.23.0-dev.5 (2026-11-04)

## 今回の追加・修正

- 履歴ポップアップの「対象」タブ表示を初期オフに変更しました。設定を保存済みの場合は選択を維持します。表示する場合は「表示・操作」→「履歴ポップアップに『対象』タブを表示」をオンにしてください。
- 長押しメニューの「共有NG条件確認」で、チェック部分そのものからも除外条件を切り替えられるようにしました。文字部分と同じ選択処理を1回だけ実行し、チェック・選択内容・保存結果をそろえます。

## 確認範囲と残確認

191／226／242の隔離エミュレータで、共有NG条件確認のチェック部分と文字部分をそれぞれ実タップし、オフ→オン→オフと保存まで確認しました。検索・選択保持の各9項目、履歴の初期オフ・保存済みオン維持・4/5タブ切替など各48項目も成功しています。外部通信OFF、掲示板への投稿・共有NGの送信は行っていません。試験の共有NGルールはメモリ内のデータを使い、端末設定は復元しています。

242の「更新対象に含む」の重なりについては、完成パッチでの報告画面の再確認が未完了です。この表示修正はプレ版での追加確認対象です。今回変更していない本文表示・画像／GIF／動画の広範な再検証は、既存の利用者指定により省略しています。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* enable direct shared NG checkbox actions and default history targets off ([10e18d9](https://github.com/areteruhiro/Haiagaru-Morphe/commit/10e18d92a9550652e347558d90aa750d06d159ca))

# Haiagaru 1.23.0-dev.4 (2026-11-04)

## 今回の追加・修正

- Haiagaru設定の「表示・操作」に「履歴ポップアップに『対象』タブを表示」を追加しました。初期オンで、オフにすると下部の「スレ／板／書き込み／画像」の4タブになります。次に履歴ポップアップを開くと反映されます。
- 「対象」を表示中にオフにした場合は「スレ」へ戻ります。再度オンにすると対象タブが復帰します。更新対象への登録内容・更新動作・HOMEの「対象スレ」は独立して維持します。
- この表示設定はHaiagaru設定ファイルの保存・復元にも対応します。

## 確認範囲と残確認

191／226／242の隔離エミュレータで各47項目を確認しました。実際の設定スイッチによる保存、4タブへの切替、残りタブの標準動作、登録内容の保持、再表示、選択強調とスレ起動を検証しています。試験はメモリ内の一覧を使い、外部通信OFF・投稿なしで実施しました。変更していないHOME本体の命令・分岐・レジスターも保持しています。

242の「更新対象に含む」の重なりについては、完成パッチでの報告画面の再確認が未完了です。この表示修正はプレ版での追加確認対象です。今回変更していない本文表示・画像／GIF／動画の広範な再検証は、既存の利用者指定により省略しています。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* make refresh targets in history popup optional ([0b0704c](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0b0704c04adf6901163fbd4ab415e1c6abb5266e))

# Haiagaru 1.23.0-dev.3 (2026-11-04)

## 今回の追加・修正

- 履歴ポップアップの「スレ／対象／板／書き込み／画像」を下部に配置しました。選択中のタブを色付き下線・文字色・太字で区別できます。
- HOMEのツールバー設定へ「対象スレ」を追加しました。「★スレ」と同じように表示・並び順を設定でき、「更新対象に含む」で登録したスレを一覧表示します。履歴の「対象」と登録内容を共有し、★の有無に左右されません。
- 「対象スレ」から更新すると、登録スレの本文だけを取得します。更新対象の末尾スワイプ・再取得・巡回連動は維持しています。
- 191のHOMEカタログ追加でクラスローダーを取り違える経路を修正しました。

## 確認範囲と残確認

191／226／242の隔離エミュレータで、履歴の下部配置・選択表示・タブ切替・スレ起動を各33項目確認しました。HOMEは191／226各16項目・242は14項目に加え、対象スレと★スレで表示されるスレが別々になることを実画面で確認しています。試験用一覧はメモリ内で差し替え、設定は試験後に復元しました。外部通信を無効にし、投稿はしていません。

242の「更新対象に含む」の重なりについては、完成パッチでの報告画面の再確認が未完了です。この表示修正はプレ版での追加確認対象です。今回変更していない本文表示・画像／GIF／動画の広範な再検証は、既存の利用者指定により省略しています。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* add HOME refresh-target tab and bottom history selection ([6dbc55f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/6dbc55f7ad6fa7bd238bbf8d8adafa6fa1cb81fe))

# Haiagaru 1.23.0-dev.2 (2026-11-04)

## 今回の追加・修正

- スレ内検索の結果判定から投稿日時・曜日を除外しました。黄色い強調とは別に残っていた検索結果タスクも、本文と任意のID・ワッチョイ・名前の対象設定へそろえています。本文に書かれた日付や曜日は引き続き検索できます。
- 「更新対象に含む」が、スレ末尾の「離すと更新」とジェスチャーによる更新・再取得・巡回でも登録スレの新着本文を取得するよう修正しました。短時間の重複依頼はまとめます。
- ツールバーの「履歴（ポップアップ）」を「スレ／対象／板／書き込み／画像」のタブへ変更しました。「対象」に登録スレをスレ名・板名で並べ、そのまま選んで開けます。
- 242等のタイトルメニューで「更新対象に含む」の背景が透ける経路を修正し、通知ボタン等と共通の不透明な操作パネルへまとめました。

## 確認範囲と残確認

191／226／242の隔離エミュレータで、履歴ポップアップ・対象一覧・スレ起動を各34項目、標準の更新／末尾スワイプ／巡回の呼び出しを各11項目、WorkManagerによる対象スレの本文取得指定を各5項目確認しています。先行プレ版の検索結果判定は各48項目確認済みです。外部通信を無効にした試験で、投稿は行っていません。

242の「更新対象に含む」の重なりについては、完成パッチでの報告画面の再確認が未完了です。この表示修正はプレ版での追加確認対象です。今回変更していない本文表示・画像／GIF／動画の広範な再検証は、既存の利用者指定により省略しています。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* refresh selected threads from gestures and add history target tab ([a0624fc](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a0624fc2f9d7fb852f3eaa5232a6023e456e6274))

# Haiagaru 1.23.0-dev.1 (2026-11-03)

## 今回の追加・修正

- スレ内検索の結果判定から投稿日時・曜日を除外しました。黄色い強調とは別に残っていた検索結果タスクも、本文と任意のID・ワッチョイ・名前の対象設定へそろえています。本文に書かれた日付や曜日は引き続き検索できます。
- ツールバーの「履歴（ポップアップ）」に「更新対象のスレ（件数）」を追加しました。「更新対象に含む」で登録したスレをスレ名・板名で並べ、選んで開けます。
- 242等のタイトルメニューで「更新対象に含む」の背景が透ける経路を修正し、通知ボタン等と共通の不透明な操作パネルへまとめました。

## 確認範囲と残確認

191／226／242の隔離エミュレータで、実際の検索結果を作る本体処理を各48項目、標準履歴ポップアップから登録一覧と選択したスレの起動境界までを各21項目確認しています。外部通信を無効にした試験で、投稿は行っていません。

242の「更新対象に含む」の重なりについては、完成パッチでの報告画面の再確認が未完了です。この表示修正はプレ版での追加確認対象です。今回変更していない本文表示・画像／GIF／動画の広範な再検証は、既存の利用者指定により省略しています。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* add refresh-target history and exclude header search hits ([8d6d209](https://github.com/areteruhiro/Haiagaru-Morphe/commit/8d6d2099a4b856d72bc57a87acacf096ff04ed2f))

# Haiagaru 1.22.1 (2026-11-03)

## 今回の修正

- 「このレスに一致する共有NGを除外」を「共有NG条件確認」に改名し、レスのツールバー設定へ追加しました。表示・非表示と並び順を設定できます。
- 共有NGの除外画面で、タップしてもチェックが入らない問題を修正しました。一覧のチェック状態が二重に反転していた処理を修正しています。
- したらばのトリップ強調で、ChMate内部の名前欄に付く制御文字がトリップに混入し、登録済みルールと一致しない問題を修正しました。既存の強調ルールをそのまま利用できます。

## 確認範囲

実機191で、登録済みルールが有効でも強調されない原因が内部区切り文字であることを確認し、表示上の一時修正試験で強調されることを確認しました。完成パッチは191／226／242の隔離エミュレータで確認しています。今回変更していない本文・画像／GIF／動画の広範な再検証は、既存の利用者指定により省略しています。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* restore shared NG choices and native trip highlighting [skip ci] ([38dd511](https://github.com/areteruhiro/Haiagaru-Morphe/commit/38dd511d4ac51b21df34f868d090a66e44b85a3e))

# Haiagaru 1.22.0 (2026-11-03)

## 今回の追加・修正

- スレタイのメニューに「更新対象に含む」を追加しました。別の板・スレで更新した際にも、登録したスレの新着本文を標準の巡回処理で取得します。お気に入り・通知登録とは別に管理し、Haiagaruバックアップにも保存します。
- したらばの新着通知に対応しました。スレごとに「自分の書き込みへの返信だけ通知する」「自分への返信を通知したら定期確認を停止する」を選べます。書き込み後に監視へ自動登録する親設定も追加しました（初期OFF）。停止後も次の新しい投稿確認で再開します。
- 標準の返信通知とHaiagaru通知は、同じスレの同じ新着レスについて先に通知した方を残します。返信先が同じでも、新しく投稿されたレス番号が違えば別の返信として扱います。
- 242のタブレット表示で「Haiagaru設定」をタップするとセーフモードが表示される経路を修正しました。
- 共有NGの「チェックした条件を適用しない」に検索を追加しました。レスメニューから、そのレスに一致する共有NGだけを除外する操作も追加しました。検索で隠れた選択や未受信の既存除外設定は保持します。
- 読書位置の補助保存を背景処理へ移し、スクロール中・非表示のタブレットペインで不要な位置調査を抑えました。
- 投稿者強調のトリップ前後にある全角空白・制御文字の扱いを修正しました。スレ内検索で本文とは別のヘッダー日時・曜日が黄色く強調される処理も修正しました。本文に書かれた日時は従来どおり検索対象です。
- Shizukuによる移行パッチと設定入口・関連依存を削除しました。

## 確認範囲

191／226／242の隔離エミュレータで、更新対象の保存と標準ジョブへの受け渡し、通知内容・停止／再開・バックアップ、標準通知との重複抑止を確認しています。242のタブレット設定画面とセーフモードへの遷移も確認しています。検証のための掲示板への書き込みや共有NG送信は行っていません。今回変更していない本文表示・画像／GIF／動画の広範な再検証は利用者の指定により省略しています。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* smooth reading position and exclude search timestamp highlights [skip ci] ([b0d0231](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b0d0231ee8b21207eae2d71449da23a2a2543ec2))

### ✨ New Features

* add cross-board refresh and reply-aware notifications [skip ci] ([a82c0a7](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a82c0a7544a64141e18bba2c67a7ebb62a8d9c2d))
* exclude matching shared NG conditions from response menus [skip ci] ([b37b4c7](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b37b4c74ebe0ecfc4a259294b13b4dc7ad30712b))
* search received shared NG exception conditions [skip ci] ([4e05d85](https://github.com/areteruhiro/Haiagaru-Morphe/commit/4e05d85f11ad01b1bef4fea928c0756fee46b454))

# Haiagaru 1.21.1 (2026-11-03)

## 今回の修正

- ワッチョイ上下4桁のNG追加画面では、登録済みの条件がある場合だけ「登録済みNGの操作（削除・有効／無効）」ボタンを追加するようにしました。未登録時にはボタンを作成・追加しません。
- 入力文字列・対象板・一致方式を変更して登録済み条件に一致しなくなった場合も、ボタンを取り除きます。再び一致すると追加します。
- 標準NG登録画面は、従来どおり登録済み条件がある場合だけ操作メニューを表示します。

## 確認範囲

191／226／242の隔離エミュレータで、登録済み／未登録の表示、入力変更によるボタンの追加・除去、既存の削除・有効／無効操作を確認しています。今回変更していない本文表示・画像／GIF／動画の再検証は利用者の指定により省略しています。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* only add NG action button for registered conditions [skip ci] ([34e6fcd](https://github.com/areteruhiro/Haiagaru-Morphe/commit/34e6fcd855d264c2c26121f949226404becec79b))

# Haiagaru 1.21.0 (2026-11-03)

## 今回の変更

- 登録済みNGを開いたときに、削除・有効化・無効化・登録画面に戻る操作を選べるようにしました。ChMate標準のNG登録画面と、Haiagaruのワッチョイ上下4桁の追加画面に対応します。削除は確認後に実行し、有効／無効の切り替えでは条件・対象板・連鎖・非表示・登録日時を保持します。
- Haiagaruバックアップの設定保存に、登録スレの新着通知（対象スレ・前回確認したレス数・確認間隔）、ローカル／MEGAのバックアップ選択項目、ローカル自動バックアップのON／OFFと保存先を追加しました。復元時は通知の確認処理も設定し直します。通知権限と保存先フォルダのAndroidアクセス許可は引き継げないため、再インストール後は必要に応じて許可してください。保存先が未許可の場合は設定を保持して「アクセス許可待ち」と表示します。
- 異なるバックアップを続けて通常復元した際、後のバックアップにないHaiagaruの画面設定が残る点を修正しました。未収録の対象設定を初期値に戻し、設定が意図せず有効なまま残ることを防ぎます。
- 「Change ChMate package name」のversionCode最大化の初期値・上限を、Androidの符号付き整数の最大値2147483647に変更しました。既に明示指定している値と、ChMate本来のバージョン名は維持します。
- 画像取得専用VPNの同梱ライブラリからローカルのビルドパス情報を除きました。この版でVPNを選ぶ場合は、このReleaseの追加ZIPをご利用ください。

## 確認範囲と制約

191／226／242の隔離エミュレータで、登録済みNGの画面操作とネイティブ保存処理を確認しています。通知・バックアップ設定のZIP往復と設定復元は191／242で確認しました。再インストール時の権限待ちは設定のない状態で検証し、アプリのアンインストールや利用者データの消去は行っていません。

復元後の遅延報告については設定の残留を修正しましたが、報告と同じ大きな遅延の再現には至っていません。今回変更していない本文表示・画像／GIF／動画の再検証は利用者の指定により省略しています。

古いバックアップに記録されていないON／OFF・保存先・通知登録は復元できません。Androidの省電力・通信・実行回数の制限で通知や自動バックアップが遅れる場合があります。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* preserve portable backup settings and omit local build metadata [skip ci] ([de68f94](https://github.com/areteruhiro/Haiagaru-Morphe/commit/de68f94dded5cdb205a74ed9a790e757d05fe037))
* reset absent Haiagaru UI settings during full backup restore [skip ci] ([c0184e3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/c0184e3adcdb0486fd0790835e71f38e9fa4f11d))
* use signed integer maximum for ChMate version code [skip ci] ([6150cbb](https://github.com/areteruhiro/Haiagaru-Morphe/commit/6150cbbb9b7e1fc135db42df81080b19cff73048))

### ✨ New Features

* manage existing NG rules from both registration dialogs [skip ci] ([6b013b0](https://github.com/areteruhiro/Haiagaru-Morphe/commit/6b013b0ac09462c2bb54a50a19fa0d3bee4a4b26))

# Haiagaru 1.20.2 (2026-11-03)

## 今回の修正

- 5chの新着通知で本文を取得できない問題を修正しました。名前欄がHTMLタグで始まる正常なDATをエラーページと誤判定していたため、DATの項目構造で判定するように変更しました。名前欄が空の場合にも対応します。
- 「Haiagaru設定」をChMate標準の設定一覧内で「セーフモード」の直前に配置しました。「追加機能・表示・通知などの設定」の説明文と、画面上部の独立した入口を削除しました。

- 242の有料オプション同期（S2M）設定を開いた際、初期化中の0除算でクラッシュする問題を修正しました。コールバックに渡す通常の値0を直接使用し、標準の設定初期化を維持します。

## 確認範囲と制約

191／226／242の隔離エミュレータで本文付き通知・設定項目の配置と遷移を確認しています。実際の5ch DATでも修正後の本文解析を確認しました。242のS2M設定画面の起動と再表示を確認しています。利用者の指定により、今回変更していない本文表示・画像／GIF／動画の再検証は省略しています。

通知本文はDATが取得できる場合に表示します。通信エラーなどの場合はスレ名と件数を通知します。Androidの省電力・通信・実行回数の制限で通知が遅れる場合があります。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* complete publication with requested public release wording ([dd2de5a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/dd2de5a715786133876a992f4a58d151fd92dd0c))

# Haiagaru 1.20.1 (2026-11-03)

## 今回の修正

- 5chの新着通知で本文を取得できない問題を修正しました。名前欄がHTMLタグで始まる正常なDATをエラーページと誤判定していたため、DATの項目構造で判定するように変更しました。名前欄が空の場合にも対応します。
- 「Haiagaru設定」をChMate標準の設定一覧内で「セーフモード」の直前に配置しました。「追加機能・表示・通知などの設定」の説明文と、画面上部の独立した入口を削除しました。

- 242の有料オプション同期（S2M）設定を開いた際、初期化中の0除算でクラッシュする問題を修正しました。コールバックに渡す通常の値0を直接使用し、標準の設定初期化を維持します。

## 確認範囲と制約

191／226／242の隔離エミュレータで本文付き通知・設定項目の配置と遷移を確認しています。実際の5ch DATでも修正後の本文解析を確認しました。242のS2M設定画面の起動と再表示を確認しています。報告端末のPixel 10a／Android 17そのものでは未検証です。利用者の指定により、今回変更していない本文表示・画像／GIF／動画の再検証は省略しています。

通知本文はDATが取得できる場合に表示します。通信エラーなどの場合はスレ名と件数を通知します。Androidの省電力・通信・実行回数の制限で通知が遅れる場合があります。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* release notification preview and native settings stability fixes ([df69825](https://github.com/areteruhiro/Haiagaru-Morphe/commit/df69825b05b1ab212f624892fb6813c3fbf81d70))
* restore 5ch notification bodies and stabilize native settings entry and S2M startup [skip ci] ([60a18db](https://github.com/areteruhiro/Haiagaru-Morphe/commit/60a18db46ef492c8156119328a2dfc5c897e4b39))

# Haiagaru 1.20.0 (2026-11-03)

## 今回の更新

- 登録スレの新着通知にスレ名と新着レス本文を表示します。本文は新着があるときだけ取得し、最大3件を省略表示します。展開すると続きを確認できます。本文を取得できない場合も、スレ名と新着件数を通知します。通知アイコンはChMateのアプリアイコンを使います。
- ChMate標準の設定画面の一番上に「Haiagaru設定」を組み込みました。重ねて表示していた浮動ボタンを廃止し、標準設定を覆わずに追加機能の設定へ移動できます。
- 未取得の5chスレを開く前にDATを先行取得し、現役スレではそのデータを使わず再取得していた処理を修正しました。通常の最近の5chスレは先に画面を開き、取得したDATをそのまま読み込みます。過去ログへの代替取得と取得済みスレの更新は維持します。

## 確認範囲と制約

191／226／242の隔離エミュレータで今回変更した通知内容・アイコン、設定画面の入口と移動を確認しています。利用者の指定により、今回変更していない本文表示・画像／GIF／動画の再検証は省略しています。遷移前の余分なDAT取得は、制御した通信待ちで再現して修正しました。Samsung／Android 17実機での改善率は未計測です。

通知間隔は1分〜7日、初期15分です。Androidの省電力・通信・バックグラウンド実行回数の制限で指定間隔より遅れる場合があります。接続実機では登録スレの通知と次回予約を確認しましたが、RARE分類と通信／実行枠制限による待機も確認しています。正確な毎分通知を保証するものではありません。本文プレビューはサーバーのDATが取得できる場合に表示し、通知をタップするとスレを開きます。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* avoid pre-navigation double downloads for new 5ch threads ([2fe4952](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2fe49523720cee497cb4bdf11d97a0dbc435fef7))
* ignore configured shared NG reporters without client errors ([c7f9549](https://github.com/areteruhiro/Haiagaru-Morphe/commit/c7f9549dcefea440aac0b68473c39a7366cc88b6))

### ✨ New Features

* enrich thread notifications and embed settings entry [skip ci] ([767e693](https://github.com/areteruhiro/Haiagaru-Morphe/commit/767e69374a960b33315a63f7805c84ade1482a94))

# Haiagaru 1.19.0 (2026-11-02)

## 今回の更新

- 登録スレの新着通知を追加しました。スレタイトル長押しの「このスレの新着通知」から登録・解除できます。確認間隔は1分〜7日で、日・時間・分を組み合わせて設定できます。初期値は15分です。アプリを閉じていても確認しますが、Androidの省電力制限などで指定間隔より遅れる場合があります。特に15分未満の実行頻度は保証されません。
- エッヂの閲覧認証を追加・改善しました。スレタイトル長押しから認証ページを開けます。純正の「アクセスには確認が必要です」画面が空白になる経路を修正し、確認ページを表示してから閲覧用Cookieと同じブラウザUAを引き継ぎます。認証が未完了・読み込み失敗の場合は画面を閉じず、状態表示から再読み込みできます。
- 242で絵文字をallに設定した際、スレ内検索の入力カーソルが先頭へ戻る問題を修正しました。入力中のEditableを置き換えないようにしました。
- User-Agentは固定テンプレート方式に戻しました。テンプレート選択・カスタムUAを維持し、5秒ごとのランダム変更実験とその設定を削除しました。認証済みの閲覧通信ではCookieに対応するブラウザUAを使用します。ランダムUA実験は最終版に含みません。
- パッチ対象を探す全クラス走査39か所を、191／226／242ごとの固定クラス名一覧へ置き換えました。対象クラスの構造検査と元命令の保持は継続し、想定外の対象ではパッチ時に停止します。DEXの読み込み・出力と同梱拡張の名前衝突を防ぐ処理は維持しています。
- スレを開く際に繰り返していた広告クラスの確認をキャッシュし、不要なクラス探索を削減しました。

## 確認範囲

191／226／242の隔離エミュレータで、起動・スレ本文・画像／GIF・拡大時の操作・通知間隔の入力とJob予約・固定UA・認証Cookie連携を確認しました。固定一覧への置き換え前後で合計163,276クラスの定義を照合し、命令・レジスター・分岐・例外処理を含めて一致しています。

Mi Note 10／Android 11の242では、VPN設定を変えずにCloudflare確認画面の表示、板一覧、スレ本文、新着レス取得を確認しました。191／226での実VPN認証は未確認です。書き込みの対応・検証は今回の対象に含みません。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **chmate:** add five-second reading and posting UA rotation experiment [skip ci] ([febea2b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/febea2bd5f30da851d0dc9b94f4c7e463bef0e74))
* **chmate:** add flexible alerts and stabilize board authentication [skip ci] ([25d533f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/25d533f362d30e10769143bd33e173a3e47d9523))

### 🔧 Improvements

* **chmate:** avoid repeated ad class lookups during thread startup [skip ci] ([f2b2b45](https://github.com/areteruhiro/Haiagaru-Morphe/commit/f2b2b458b7b83713f1ff863d6791371b9bd3fdcb))

# Haiagaru 1.18.3 (2026-11-02)

## 今回の更新

- Haiagaruの「保存用スレ」と「従来の保存レス」の選択一覧をAndroid標準のリストへ変更しました。スクロール位置とタップ対象を同じリストで扱い、入れ子のスクロール処理を通さず選択します。
- 保存レスの詳細は、元の一覧を閉じてから開くようにしました。
- ローカル自動バックアップをONにできなかった場合にもチェックだけONに見える不具合を修正しました。保存先未選択などで拒否された操作は、実際の設定値どおりに表示します。設定名の行全体からも切り替えられます。
- 「最低限構成」「広告だけの設定プリセット」を適用・復元しても、ローカル自動バックアップのON/OFF・保存先・実行間隔・保持数・保存対象を変更しないようにしました。以前のプリセット退避情報から戻す際も現在のバックアップ設定を維持します。

既にOFFになっている自動バックアップを推測でONにする動作はありません。必要な場合は保存先を確認してONにしてください。

## 確認範囲

191／226／242の隔離エミュレータで、一覧をスクロールした後のスレ・保存レス・従来形式のレスの選択、設定の保存、再起動・同一パッケージへの上書き更新後のON状態保持を確認しました。一括プリセットはON/OFFの両方で適用・復元を検証しています。

一括プリセットが自動バックアップをOFFにする経路は再現して修正しました。APKの更新操作だけで保存済みの設定が消える現象は未再現です。アーカイブで「上に戻るだけ」の報告そのもの、およびOPPO／Android 12実機での解消は未確認です。今回の一覧変更はHaiagaruのレス保存側が対象で、ChMate標準のスレッドアーカイブのタップ処理は変更していません。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** preserve backup settings across presets and stabilize archive lists [skip ci] ([f20d8d7](https://github.com/areteruhiro/Haiagaru-Morphe/commit/f20d8d7df7d0e278e1da85f89cccfaf6284b7960))
* **chmate:** synchronize dialog toggles and archive navigation ([703d5cd](https://github.com/areteruhiro/Haiagaru-Morphe/commit/703d5cd3db6e8c80a1ea401efc0a543d7459429a))

# Haiagaru 1.18.3-dev.1 (2026-11-02)

## 今回の更新

- Haiagaru形式のZIPで「書き込み履歴」を保存する際、スレごとの索引（.idx）も含めるよう修正しました。DAT本文を保存しなくても、自分の書き込みマークなどを保存・復元できます。
- DATを含むZIPから書き込み履歴だけを復元する場合も、索引を復元し、現在のDAT本文を保持します。
- 設定バックアップに、ローカル自動バックアップの実行間隔・保持件数・保存項目の選択を追加しました。復元先で選んだ保存フォルダ・ON/OFF・保存済みZIPの管理記録は維持します。
- 保存項目の名称を「書き込み履歴・レスの書き込みマーク」に変更しました。

今回の索引保存に対応する前のバックアップでは、DATを含めていない場合に索引が保存されていないことがあります。バックアップに存在しないマークは、この更新だけでは取り戻せません。

## 確認範囲と継続調査

191／226／242の隔離エミュレータで、書き込み履歴だけのZIP、DAT入りZIPからの項目別復元、ChMate本体による復元済みマークの読み取り、設定の保存・復元を確認しました。

自動バックアップのON/OFF・保存先の初期化、191→242更新後の返信通知と「ここまで読んだ」の表示は継続調査中です。隔離した同一パッケージの更新検証では設定の保持、通知からのスレ表示、未読位置の表示を確認しましたが、報告と同じ症状は再現しておらず、修正済みには含めていません。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** synchronize dialog toggles and archive navigation ([703d5cd](https://github.com/areteruhiro/Haiagaru-Morphe/commit/703d5cd3db6e8c80a1ea401efc0a543d7459429a))

# Haiagaru 1.18.2 (2026-11-01)

## 今回の更新

- Haiagaru形式のZIPで「書き込み履歴」を保存する際、スレごとの索引（.idx）も含めるよう修正しました。DAT本文を保存しなくても、自分の書き込みマークなどを保存・復元できます。
- DATを含むZIPから書き込み履歴だけを復元する場合も、索引を復元し、現在のDAT本文を保持します。
- 設定バックアップに、ローカル自動バックアップの実行間隔・保持件数・保存項目の選択を追加しました。復元先で選んだ保存フォルダ・ON/OFF・保存済みZIPの管理記録は維持します。
- 保存項目の名称を「書き込み履歴・レスの書き込みマーク」に変更しました。

今回の索引保存に対応する前のバックアップでは、DATを含めていない場合に索引が保存されていないことがあります。バックアップに存在しないマークは、この更新だけでは取り戻せません。

## 確認範囲と継続調査

191／226／242の隔離エミュレータで、書き込み履歴だけのZIP、DAT入りZIPからの項目別復元、ChMate本体による復元済みマークの読み取り、設定の保存・復元を確認しました。

自動バックアップのON/OFF・保存先の初期化、191→242更新後の返信通知と「ここまで読んだ」の表示は継続調査中です。隔離した同一パッケージの更新検証では設定の保持、通知からのスレ表示、未読位置の表示を確認しましたが、報告と同じ症状は再現しておらず、修正済みには含めていません。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** preserve backup response marks and schedule settings ([67579dd](https://github.com/areteruhiro/Haiagaru-Morphe/commit/67579ddaf432d6bdd73e69680880ba0c6af0d3da))

# Haiagaru 1.18.1 (2026-11-01)

## 今回の更新

- 191／226／242のスレ全メディア移動を共通化しました。サムネイルから開いた後、上下左右でスレ全体の画像・GIF・動画を移動できます。ChMateで設定した「戻る」ジェスチャーを優先します。
- 拡大中は表示位置の調整を優先します。226／242の描画部品も拡大判定へ対応し、通常表示に戻すとメディアを移動できます。小さい画像の自動拡大は通常表示として扱います。
- サムネイル起点のメディア一覧・開いた位置の引き継ぎをそろえました。全スレ移動OFFでは標準の動作を維持します。
- ID／ワッチョイ検索への板情報の引き継ぎ、閲覧位置保存、共有NGのスレ情報取得を共通化しました。操作中のスレの情報を使い、別のタブの板を引き継ぎません。
- スレ画面の準備中に一覧が非表示でも、閲覧位置を保存する処理が取り付けられるようにしました。
- HOMEの複数選択ボタンの下部表示は、引き続き242専用です。版固有の通信・UI構造への対策と、保存済みの設定は維持します。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 確認範囲

191／226／242の検証用エミュレータで起動・スレ本文・画像表示と変更箇所を確認しました。標準画像・標準GIF・専用GIF・専用動画のメディア移動、設定した戻る操作、拡大時の移動抑止、検索画面への板情報の引き継ぎを検証しています。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** align native thread context and zoom navigation ([2ce2680](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2ce26804c19daaeae66f8fbd2f6b18f3cd460a3e))
* **chmate:** unify whole-thread media navigation across versions ([1eb6181](https://github.com/areteruhiro/Haiagaru-Morphe/commit/1eb6181825ddfc99206d613c00f2e0817c1f6824))

# Haiagaru 1.18.0 (2026-11-01)

## 今回の更新

- 下部フィルターパネルに高さ調整つまみを追加しました。常時表示・ポップアップのどちらでも上下ドラッグで変更・保存でき、設定からつまみを隠せます。小さくしたパネル内はスクロールできます。
- 191の「接続を再利用しない」で板・スレGETごとに接続プールを分離し、以前の接続を拾う経路を防ぎます。代替IPを試し始める間隔は250msから50msへ短縮しました。通信全体の上限の初期値は60秒で、保存済みの設定は維持します。
- 5chの前スレリンクを開く際、作成から90日未満でも自動過去ログ取得の対象にしました。古いHTTPリンクのHTTPS化と、アーカイブ取得時の308転送に対応します。「DATの自動取得」をOFFにした場合は取得しません。
- パッチ時の「必死の専用ビューア」OFFを、IDメニュー・保存タブ等から開く経路にも反映し、ChMate標準ビューアへ戻すよう修正しました。
- 設定カテゴリから戻る際のスクロール位置を保持し、設定UIと投稿者の強調色見本を修正しました。
- 242の全スレメディア移動と標準画像ビューアの上下「戻る」操作の競合を修正しました。Imgurアルバムのサムネイルを本文のURL順に表示します。
- スレ内検索のID・ワッチョイ・名前は個別ON/OFF、初期OFFです。ヘッダーの曜日は検索対象に含めません。
- 巡回エラーの板URL履歴と「既読スレを上に」の設定入口を191／226／242へ揃えました。板一覧の失敗応答や、226／242のキーボード表示中の投稿メニューも修正しました。
- 共有NGの正規表現受信に対応しました。GAS側は基本ルールで自動承認し、審査済み履歴を種類別シートに保存します。ID・ワッチョイの履歴を期限で削除しません。不正な正規表現は受信時にその条件だけ適用しません。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。エッヂ認証日の記録・共有は含みません。

## 確認範囲

191／226／242の検証用エミュレータで起動・スレ本文・画像表示・設定と変更箇所を確認しました。191の接続再利用対策は、古い接続が残るローカルサーバーで検証しています。実回線での巡回時間は板・回線・DNS等に依存します。前スレ取得はリンクの振り分けとローカル転送を検証し、過去ログサービスに保存がないスレの取得は保証しません。版固有の通信・UI構造への対策は、その対象版に限定しています。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* **chmate:** preserve settings position and repair native reader UI ([4b0f8a3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/4b0f8a39e7e00739865377365baffa6f5105551a))
* preserve native image viewer dismiss gestures during gallery navigation ([3d037b4](https://github.com/areteruhiro/Haiagaru-Morphe/commit/3d037b46cc8d2a6fe371ca44e3fec1ba662da09c))
* restore poster highlight color previews in settings ([cd11976](https://github.com/areteruhiro/Haiagaru-Morphe/commit/cd11976e7135ce29e2fa4f155c5c96b1b4b4fe0c))

### ✨ New Features

* **chmate:** share patrol diagnostics and web search behavior across versions ([a2e6968](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a2e6968f0d65d5b569b6c1ff036c4fbc53724c12))
* improve 191 networking, archive links and adjustable filters ([968d107](https://github.com/areteruhiro/Haiagaru-Morphe/commit/968d10767a5c2fc79edbf7efc2610dd0c2521944))
* **settings:** expose read-first controls across supported versions ([ce67f10](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ce67f101cca3104e4af95cd4f0de469ff7aa2dbf))

# Haiagaru 1.17.0 (2026-10-31)

## 今回の更新

- 取得済みスレ・アーカイブ検索へ「全レス混合：レス投稿日時の新しい順／古い順」を追加しました。板やスレをまたいでレス単位で並べ、スレ名と元レスへのリンクを保持します。従来のスレ作成日時順も選べます。
- 「自動NGの除外IDに追加」をレスのツールバー設定へ追加しました。ワッチョイ下4桁のNG登録と同様に表示・非表示を設定でき、IDメニューも設定に従います。
- スレ内検索にID・ワッチョイ・名前を含める設定を個別に追加しました（初期ON）。本文は常に検索対象で、AND検索にも反映します。
- IDをWebサイトのURLと誤認しないよう、ID:後の空白・タブや全角コロンを含む表記の除外を強化しました。通常のURLと省略URLは維持します。
- レス投稿・スレ立てのメール欄をメールアドレスの自動入力対象から除外します。メール欄での手入力とsageの操作は維持します。
- エッヂの公開スレで確認したレベルによる自動NGをNG設定へ追加しました（開発中・初期OFF）。閾値・除外ID・同期間隔を変更できます。認証日の記録・共有と認証日からのレベル推定は含みません。

共有NG／F9対策とエッヂの公開レベルNGは開発中です。

## 確認範囲

191／226／242の検証用エミュレータで変更箇所を確認しています。IDのカード誤検知は空白・全角コロン付き表記で修正前後を比較しました。報告されたIDそのものは修正前の現行コードでも候補外で、当時の表示の再現には至っていません。自動入力候補の表示はAndroidの自動入力サービスやキーボードによって異なります。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* exclude labelled poster IDs from site card URL detection ([6556b8a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/6556b8a9866f14a941fa096239e0f94982d476f2))
* make automatic NG exclusion action follow toolbar settings ([77e9a0a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/77e9a0affdd5972453f87cfb7ab2e24510fd3597))
* mix cached search responses by posting time across threads ([b064c9e](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b064c9e4e21550115730e8f73d8ee034505b5ddb))
* suppress posting mail autofill and remove Edge authentication sharing ([5b8363c](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5b8363c0ddef78ccc946468974995f044909fced))

### ✨ New Features

* add Edge level visibility and selectable thread search fields ([0c0d5c1](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0c0d5c1bfd1877b64673537f0c896a52eeb1bdb7))

# Haiagaru 1.16.0 (2026-10-31)

## 今回の更新

- 「連鎖あぼーんを常に非表示」をNG設定へ追加しました（初期OFF）。元のNG対象レスの表示方法を変えず、ChMateが連鎖あぼーんと判定した返信行だけを行ごと非表示にします。変更後はスレを開き直してください。標準の「非表示NGを表示」も使用できます。
- 242で画像ビューアを上スワイプして閉じると、終了アニメーションの遅延処理でクラッシュする問題を修正しました。
- 191で動画サムネイルを「画像のみ」「取得しない」にした際、MP4等のレスが動画フィルターから抜ける問題を修正しました。
- ツールバー設定の追加候補に「自動NG除外ID」を追加しました。除外ID一覧を直接編集できます。
- 取得済みスレ検索の日時順の選択肢を「全板混合」と明記しました。対象の全板のスレを作成日時でまとめて並べます。
- パッチ適用時の拡張DEX読込と未読数補正の照合を最適化しました。クラッシュ対策・0除算対策と機能は維持しています。PCでの191同一構成比較（各2回平均）は74.70秒から58.08秒へ約22%短縮しました。スマホ上の所要時間は実行環境によって異なります。
- 191の画像ビューアで、小さい画像を画面に合わせて自動拡大した際に手動ズームと誤認し、スレ全メディア移動を止めていた判定を修正しました。手動でさらに拡大した画像のパン操作は引き続き優先します。
- 設定トップを、検索欄・設定共有メニュー・丸い線画アイコン付きカテゴリカードの構成へ変更しました。
- 191／242で一部サムネイルからスレ全体のメディアへ移動できない問題を修正しました。242の埋め込み画像表示経路と、動画の静止画サムネイルも対象です。
- IDメニューに「自動NGの除外IDに追加」を追加しました。通常のNGID登録は変更しません。自動NGの説明を「全スレ共通で有効、投稿数はスレごとに判定」に明確化しました。
- X投稿の日時表示を日本時間（JST）へ変更しました。

共有NG／F9対策は引き続き開発中です。

1.15.0以降の変更をまとめた正式リリースです。共有NG／F9対策は正式版でも開発中として扱います。

## 1.16.0-dev.3からの変更

- 191の標準バックアップ復元で、正常なジャーナルが残っているだけでDBの取り込みを拒否する問題を修正しました。補助ファイルはSQLiteで回復・確定し、元のDBを退避してから切り替えます。
- 専用動画ビューアの5秒送り・巻き戻しと、連続シーク時の移動先の扱いを改善しました。
- 191の画像ビューアで、拡大した画像を動かす操作に追加ジェスチャーが割り込まないよう修正しました。
- 動画サムネイル取得の重複・失敗後の再試行を改善し、GIF自動取得からBEアイコンを除外しました。
- 赤いIDのレスを、そのスレ内だけ自動で非表示にする任意機能と、除外ID一覧を追加しました。通常のNGID登録は変更しません。
- エッヂ過去ログ検索の開始日・終了日をカレンダーから選択・解除できるようにしました。
- NG判定、GIF完成時の再描画、動画サムネイル取得、検索画面の走査処理を最適化しました。

## 開発中の機能

以下は開発中です。設定画面にも「開発中」と表示しています。

- オンライン共有NG：初回同意後に既存NGと追加・変更・削除を送信し、GASで審査した条件を直接受信します。NG保存後に変更分を送信する方式とし、60秒ごとの定期確認は廃止しました。
- 共有NGは必要な報告数、掲示板の区分、種類、個別除外を設定できます。「フィルターの強さ」は廃止しました。NGワードの送信は空白を除いて5文字以上とし、英字だけの条件を除外します。ローカルNGの登録は制限しません。
- F9対策：高度なNGルールのひな形と任意の自動更新を追加しました。手動編集したルールは自動更新で上書きしません。

191／226／242のエミュレータで起動・本文・画像・追加ツールバーを確認しました。連鎖あぼーん設定は元のNGルールやDATを変更せず、表示用の非表示情報に反映します。動画のシーク処理とNG判定はホスト検証も実施しています。191の標準バックアップは隔離アプリで作成・復元し、DBのZIP内容との一致を確認しました。テストZIPにjournalはなく、報告されたZIPそのものを使った復元は未確認です。端末ごとの動画デコード差、実際の拡大パン操作、共有NGの長期運用については引き続き確認します。Morpheの内蔵実行環境で発生した191の適用失敗は原因未確定で、修正済みには含めていません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* allow thread gallery gestures on automatically fitted 191 images ([bb0ca0d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/bb0ca0d8e9b81fea7ddb084b7916da9ffb0d4152))
* **chmate:** stabilize image dismissal and video filtering ([e3ecc93](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e3ecc936d32c523b01ac1d0ed82128541c223b4f))
* integrate ID date searches and preserve archive improvements ([7c2955b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7c2955b34e5f7499e0185129ea8797c7421f0e71))
* sort thread archives by creation time ([5ed4b92](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5ed4b92209a6d0a216981e20dde56902667773fe))

### ✨ New Features

* add date range to direct ID search ([1802872](https://github.com/areteruhiro/Haiagaru-Morphe/commit/180287267b5b5e5aaed2e5ab200c79696bc784f3))
* add editable F9 rule template and optional feed updates ([e49d1cc](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e49d1cc1196df5f4e4baa3306d80234c34223ca7))
* **chmate:** independently hide native chained aboon rows [skip ci] ([09cc04a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/09cc04a046ceba715c25b3eae902bd7a7061d2ba))
* improve experimental shared NG consent and board coverage ([088d645](https://github.com/areteruhiro/Haiagaru-Morphe/commit/088d64534b7f0fa9919cae516dcaed9efe3c6cab))
* improve media handling and add experimental shared NG ([edc217b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/edc217b59a66c7326f3783661631eba45bf3a266))
* improve poster search and media layout controls ([18c1d4c](https://github.com/areteruhiro/Haiagaru-Morphe/commit/18c1d4c95f33bd924246792e296bdf1ce636aea8))
* refresh settings home and fix thread media thumbnail navigation ([e5341b3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e5341b35afed45a4acd61e37fccb7ee3b4fc257e))

### 🔧 Improvements

* reduce extension DEX decoding and unread hook scan overhead ([94fe1be](https://github.com/areteruhiro/Haiagaru-Morphe/commit/94fe1be066e0349a024935c06d74a64665eb2605))

# Haiagaru 1.16.0-dev.8 (2026-10-30)

## 今回の更新

- パッチ適用時の拡張DEX読込と未読数補正の照合を最適化しました。クラッシュ対策・0除算対策と機能は維持しています。PCでの191同一構成比較（各2回平均）は74.70秒から58.08秒へ約22%短縮しました。スマホ上の所要時間は実行環境によって異なります。
- 191の画像ビューアで、小さい画像を画面に合わせて自動拡大した際に手動ズームと誤認し、スレ全メディア移動を止めていた判定を修正しました。手動でさらに拡大した画像のパン操作は引き続き優先します。
- 設定トップを、検索欄・設定共有メニュー・丸い線画アイコン付きカテゴリカードの構成へ変更しました。
- 191／242で一部サムネイルからスレ全体のメディアへ移動できない問題を修正しました。242の埋め込み画像表示経路と、動画の静止画サムネイルも対象です。
- IDメニューに「自動NGの除外IDに追加」を追加しました。通常のNGID登録は変更しません。自動NGの説明を「全スレ共通で有効、投稿数はスレごとに判定」に明確化しました。
- X投稿の日時表示を日本時間（JST）へ変更しました。

共有NG／F9対策は引き続き開発中です。

メディア操作の修正とNG機能の追加を含むプレリリースです。

## 1.16.0-dev.3からの変更

- 191の標準バックアップ復元で、正常なジャーナルが残っているだけでDBの取り込みを拒否する問題を修正しました。補助ファイルはSQLiteで回復・確定し、元のDBを退避してから切り替えます。
- 専用動画ビューアの5秒送り・巻き戻しと、連続シーク時の移動先の扱いを改善しました。
- 191の画像ビューアで、拡大した画像を動かす操作に追加ジェスチャーが割り込まないよう修正しました。
- 動画サムネイル取得の重複・失敗後の再試行を改善し、GIF自動取得からBEアイコンを除外しました。
- 赤いIDのレスを、そのスレ内だけ自動で非表示にする任意機能と、除外ID一覧を追加しました。通常のNGID登録は変更しません。
- エッヂ過去ログ検索の開始日・終了日をカレンダーから選択・解除できるようにしました。
- NG判定、GIF完成時の再描画、動画サムネイル取得、検索画面の走査処理を最適化しました。

## 開発中の機能

以下は開発中です。設定画面にも「開発中」と表示しています。

- オンライン共有NG：初回同意後に既存NGと追加・変更・削除を送信し、GASで審査した条件を直接受信します。NG保存後に変更分を送信する方式とし、60秒ごとの定期確認は廃止しました。
- 共有NGは必要な報告数、掲示板の区分、種類、個別除外を設定できます。「フィルターの強さ」は廃止しました。NGワードの送信は空白を除いて5文字以上とし、英字だけの条件を除外します。ローカルNGの登録は制限しません。
- F9対策：高度なNGルールのひな形と任意の自動更新を追加しました。手動編集したルールは自動更新で上書きしません。

動画のシーク処理とNG判定はホスト検証を実施しています。191の標準バックアップは隔離アプリで作成・復元し、DBのZIP内容との一致を確認しました。テストZIPにjournalはなく、報告されたZIPそのものを使った復元は未確認です。端末ごとの動画デコード差、実際の拡大パン操作、共有NGの長期運用については引き続き確認します。Morpheの内蔵実行環境で発生した191の適用失敗は原因未確定で、修正済みには含めていません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🔧 Improvements

* reduce extension DEX decoding and unread hook scan overhead ([94fe1be](https://github.com/areteruhiro/Haiagaru-Morphe/commit/94fe1be066e0349a024935c06d74a64665eb2605))

# Haiagaru 1.16.0-dev.7 (2026-10-30)

## 今回の更新

- 191の画像ビューアで、小さい画像を画面に合わせて自動拡大した際に手動ズームと誤認し、スレ全メディア移動を止めていた判定を修正しました。手動でさらに拡大した画像のパン操作は引き続き優先します。
- 設定トップを、検索欄・設定共有メニュー・丸い線画アイコン付きカテゴリカードの構成へ変更しました。
- 191／242で一部サムネイルからスレ全体のメディアへ移動できない問題を修正しました。242の埋め込み画像表示経路と、動画の静止画サムネイルも対象です。
- IDメニューに「自動NGの除外IDに追加」を追加しました。通常のNGID登録は変更しません。自動NGの説明を「全スレ共通で有効、投稿数はスレごとに判定」に明確化しました。
- X投稿の日時表示を日本時間（JST）へ変更しました。

共有NG／F9対策は引き続き開発中です。

メディア操作の修正とNG機能の追加を含むプレリリースです。

## 1.16.0-dev.3からの変更

- 191の標準バックアップ復元で、正常なジャーナルが残っているだけでDBの取り込みを拒否する問題を修正しました。補助ファイルはSQLiteで回復・確定し、元のDBを退避してから切り替えます。
- 専用動画ビューアの5秒送り・巻き戻しと、連続シーク時の移動先の扱いを改善しました。
- 191の画像ビューアで、拡大した画像を動かす操作に追加ジェスチャーが割り込まないよう修正しました。
- 動画サムネイル取得の重複・失敗後の再試行を改善し、GIF自動取得からBEアイコンを除外しました。
- 赤いIDのレスを、そのスレ内だけ自動で非表示にする任意機能と、除外ID一覧を追加しました。通常のNGID登録は変更しません。
- エッヂ過去ログ検索の開始日・終了日をカレンダーから選択・解除できるようにしました。
- NG判定、GIF完成時の再描画、動画サムネイル取得、検索画面の走査処理を最適化しました。

## 開発中の機能

以下は開発中です。設定画面にも「開発中」と表示しています。

- オンライン共有NG：初回同意後に既存NGと追加・変更・削除を送信し、GASで審査した条件を直接受信します。NG保存後に変更分を送信する方式とし、60秒ごとの定期確認は廃止しました。
- 共有NGは必要な報告数、掲示板の区分、種類、個別除外を設定できます。「フィルターの強さ」は廃止しました。NGワードの送信は空白を除いて5文字以上とし、英字だけの条件を除外します。ローカルNGの登録は制限しません。
- F9対策：高度なNGルールのひな形と任意の自動更新を追加しました。手動編集したルールは自動更新で上書きしません。

動画のシーク処理とNG判定はホスト検証を実施しています。191の標準バックアップは隔離アプリで作成・復元し、DBのZIP内容との一致を確認しました。テストZIPにjournalはなく、報告されたZIPそのものを使った復元は未確認です。端末ごとの動画デコード差、実際の拡大パン操作、共有NGの長期運用については引き続き確認します。Morpheの内蔵実行環境で発生した191の適用失敗は原因未確定で、修正済みには含めていません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* allow thread gallery gestures on automatically fitted 191 images ([bb0ca0d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/bb0ca0d8e9b81fea7ddb084b7916da9ffb0d4152))

# Haiagaru 1.16.0-dev.6 (2026-10-30)

## 今回の更新

- 設定トップを、検索欄・設定共有メニュー・丸い線画アイコン付きカテゴリカードの構成へ変更しました。
- 191／242で一部サムネイルからスレ全体のメディアへ移動できない問題を修正しました。242の埋め込み画像表示経路と、動画の静止画サムネイルも対象です。
- IDメニューに「自動NGの除外IDに追加」を追加しました。通常のNGID登録は変更しません。自動NGの説明を「全スレ共通で有効、投稿数はスレごとに判定」に明確化しました。
- X投稿の日時表示を日本時間（JST）へ変更しました。

共有NG／F9対策は引き続き開発中です。

メディア操作の修正とNG機能の追加を含むプレリリースです。

## 1.16.0-dev.3からの変更

- 191の標準バックアップ復元で、正常なジャーナルが残っているだけでDBの取り込みを拒否する問題を修正しました。補助ファイルはSQLiteで回復・確定し、元のDBを退避してから切り替えます。
- 専用動画ビューアの5秒送り・巻き戻しと、連続シーク時の移動先の扱いを改善しました。
- 191の画像ビューアで、拡大した画像を動かす操作に追加ジェスチャーが割り込まないよう修正しました。
- 動画サムネイル取得の重複・失敗後の再試行を改善し、GIF自動取得からBEアイコンを除外しました。
- 赤いIDのレスを、そのスレ内だけ自動で非表示にする任意機能と、除外ID一覧を追加しました。通常のNGID登録は変更しません。
- エッヂ過去ログ検索の開始日・終了日をカレンダーから選択・解除できるようにしました。
- NG判定、GIF完成時の再描画、動画サムネイル取得、検索画面の走査処理を最適化しました。

## 開発中の機能

以下は開発中です。設定画面にも「開発中」と表示しています。

- オンライン共有NG：初回同意後に既存NGと追加・変更・削除を送信し、GASで審査した条件を直接受信します。NG保存後に変更分を送信する方式とし、60秒ごとの定期確認は廃止しました。
- 共有NGは必要な報告数、掲示板の区分、種類、個別除外を設定できます。「フィルターの強さ」は廃止しました。NGワードの送信は空白を除いて5文字以上とし、英字だけの条件を除外します。ローカルNGの登録は制限しません。
- F9対策：高度なNGルールのひな形と任意の自動更新を追加しました。手動編集したルールは自動更新で上書きしません。

動画のシーク処理とNG判定はホスト検証を実施しています。191の標準バックアップは隔離アプリで作成・復元し、DBのZIP内容との一致を確認しました。テストZIPにjournalはなく、報告されたZIPそのものを使った復元は未確認です。端末ごとの動画デコード差、実際の拡大パン操作、共有NGの長期運用については引き続き確認します。Morpheの内蔵実行環境で発生した191の適用失敗は原因未確定で、修正済みには含めていません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* refresh settings home and fix thread media thumbnail navigation ([e5341b3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e5341b35afed45a4acd61e37fccb7ee3b4fc257e))

# Haiagaru 1.16.0-dev.5 (2026-10-30)

メディア操作の修正とNG機能の追加を含むプレリリースです。

## 1.16.0-dev.3からの変更

- 191の標準バックアップ復元で、正常なジャーナルが残っているだけでDBの取り込みを拒否する問題を修正しました。補助ファイルはSQLiteで回復・確定し、元のDBを退避してから切り替えます。
- 専用動画ビューアの5秒送り・巻き戻しと、連続シーク時の移動先の扱いを改善しました。
- 191の画像ビューアで、拡大した画像を動かす操作に追加ジェスチャーが割り込まないよう修正しました。
- 動画サムネイル取得の重複・失敗後の再試行を改善し、GIF自動取得からBEアイコンを除外しました。
- 赤いIDのレスを、そのスレ内だけ自動で非表示にする任意機能と、除外ID一覧を追加しました。通常のNGID登録は変更しません。
- エッヂ過去ログ検索の開始日・終了日をカレンダーから選択・解除できるようにしました。
- NG判定、GIF完成時の再描画、動画サムネイル取得、検索画面の走査処理を最適化しました。

## 開発中の機能

以下は開発中です。設定画面にも「開発中」と表示しています。

- オンライン共有NG：初回同意後に既存NGと追加・変更・削除を送信し、GASで審査した条件を直接受信します。NG保存後に変更分を送信する方式とし、60秒ごとの定期確認は廃止しました。
- 共有NGは必要な報告数、掲示板の区分、種類、個別除外を設定できます。「フィルターの強さ」は廃止しました。NGワードの送信は空白を除いて5文字以上とし、英字だけの条件を除外します。ローカルNGの登録は制限しません。
- F9対策：高度なNGルールのひな形と任意の自動更新を追加しました。手動編集したルールは自動更新で上書きしません。

動画のシーク処理とNG判定はホスト検証を実施しています。191の標準バックアップは隔離アプリで作成・復元し、DBのZIP内容との一致を確認しました。テストZIPにjournalはなく、報告されたZIPそのものを使った復元は未確認です。端末ごとの動画デコード差、実際の拡大パン操作、共有NGの長期運用については引き続き確認します。Morpheの内蔵実行環境で発生した191の適用失敗は原因未確定で、修正済みには含めていません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* improve experimental shared NG consent and board coverage ([088d645](https://github.com/areteruhiro/Haiagaru-Morphe/commit/088d64534b7f0fa9919cae516dcaed9efe3c6cab))

# Haiagaru 1.16.0-dev.4 (2026-10-30)

メディア操作の修正とNG機能の追加を含むプレリリースです。

## 1.16.0-dev.3からの変更

- 191の標準バックアップ復元で、正常なジャーナルが残っているだけでDBの取り込みを拒否する問題を修正しました。補助ファイルはSQLiteで回復・確定し、元のDBを退避してから切り替えます。
- 専用動画ビューアの5秒送り・巻き戻しと、連続シーク時の移動先の扱いを改善しました。
- 191の画像ビューアで、拡大した画像を動かす操作に追加ジェスチャーが割り込まないよう修正しました。
- 動画サムネイル取得の重複・失敗後の再試行を改善し、GIF自動取得からBEアイコンを除外しました。
- 赤いIDのレスを、そのスレ内だけ自動で非表示にする任意機能と、除外ID一覧を追加しました。通常のNGID登録は変更しません。
- エッヂ過去ログ検索の開始日・終了日をカレンダーから選択・解除できるようにしました。
- NG判定、GIF完成時の再描画、動画サムネイル取得、検索画面の走査処理を最適化しました。

## 開発中の機能

以下は開発中です。設定画面にも「開発中」と表示しています。

- オンライン共有NG：初回同意後に既存NGと追加・変更・削除を送信し、GASで審査した条件を直接受信します。NG保存後に変更分を送信する方式とし、60秒ごとの定期確認は廃止しました。
- 共有NGは必要な報告数、掲示板の区分、種類、個別除外を設定できます。「フィルターの強さ」は廃止しました。NGワードの送信は空白を除いて5文字以上とし、英字だけの条件を除外します。ローカルNGの登録は制限しません。
- F9対策：高度なNGルールのひな形と任意の自動更新を追加しました。手動編集したルールは自動更新で上書きしません。

動画のシーク処理とNG判定はホスト検証を実施しています。191の標準バックアップは隔離アプリで作成・復元し、DBのZIP内容との一致を確認しました。テストZIPにjournalはなく、報告されたZIPそのものを使った復元は未確認です。端末ごとの動画デコード差、実際の拡大パン操作、共有NGの長期運用については引き続き確認します。Morpheの内蔵実行環境で発生した191の適用失敗は原因未確定で、修正済みには含めていません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* add editable F9 rule template and optional feed updates ([e49d1cc](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e49d1cc1196df5f4e4baa3306d80234c34223ca7))
* improve media handling and add experimental shared NG ([edc217b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/edc217b59a66c7326f3783661631eba45bf3a266))

# Haiagaru 1.16.0-dev.3 (2026-10-28)

投稿者の検索とメディア表示を改善したプレリリースです。

## 変更内容

- 必死チェッカーの「ID/ﾜｯﾁｮｲ」から、開始日・終了日を指定して検索できるようにしました。カレンダーでも選べます。「エッヂで検索」は、IDと日付範囲を引き継いでKyodemoの結果を直接開きます。
- ワッチョイ検索画面でも `ID:` 付きのIDを検索できます。5chではHissi、エッヂではKyodemoを基本に、検索先を選べます。
- スレ内検索の対象を本文・名前・ID・ワッチョイに広げました。空白区切りと `AND` による絞り込みに対応します。
- Hissiの「分析」で時間帯別の投稿数と当日順位を表示できます。取得できない順位はその旨を表示します。
- エッヂ過去ログの検索結果を長押しすると、KyodemoのURL・スレURL・板名付きURL・タイトル付きURLをコピーできます。
- スレ内のGIF再生で、動画がレスの外へはみ出す表示と縦横比を修正しました。「Wi-Fi接続時のみ」の設定も追加しました。
- 専用動画ビューアで操作メッセージが表示されても、動画の表示領域が上下に動かないようにしました。
- IDの一部がWebサイトのリンクと誤判定され、リンクカードが付く問題を修正しました。
- 242に「HOMEの複数選択ボタンを下部に表示」を追加しました。初期値はオフです。表示中は一覧の下端に余白を確保し、スレが操作バーに隠れないようにします。
- 取得済みスレの検索結果をスレ作成日時で並べ替える修正を含みます。

日付のカレンダー選択・KyodemoへのIDと期間の引き継ぎ・HOME操作バーの配置を確認しています。実サイトの検索結果・順位取得、長時間のスレ内再生、実際のWi-Fi切り替えについては引き続き確認中です。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* integrate ID date searches and preserve archive improvements ([7c2955b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7c2955b34e5f7499e0185129ea8797c7421f0e71))

### ✨ New Features

* improve poster search and media layout controls ([18c1d4c](https://github.com/areteruhiro/Haiagaru-Morphe/commit/18c1d4c95f33bd924246792e296bdf1ce636aea8))

# Haiagaru 1.16.0-dev.2 (2026-10-27)

XのGIFと通常GIFの自動再生を、使い方に合わせて設定できるようにしました。

## 変更内容

- 「X MP4 GIFを自動再生する（開いた後）」を追加しました。通常のGIF・動画の自動再生とは別に切り替えられます。初期値はオンです。
- XのGIFを代替プレーヤーへ切り替えると、自動再生が止まってしまう問題を修正しました。
- 「GIFを開かずにスレ内で自動再生する」を追加しました。通常のGIFリンク、X投稿のGIF、XのGIF動画への直接リンクが対象です。初期値はオフです。
- スレ内の同時再生数を1〜8件、通常GIFの取得サイズ上限を1〜64MiBから指定できます。初期値は2件・8MiBです。
- スレ内再生はレスごとに最初のGIFが対象です。画面外や他のアプリへ移動した場合は停止し、設定をオフにすると再生処理を解放します。
- 新しい設定はHaiagaru設定の共有・バックアップにも含まれます。

設定は「Haiagaru設定 → 画像・動画 → 画像・GIF・動画ビューアの操作設定」から変更できます。スレ内再生は通信量や電池消費が増えます。長時間・多数同時再生時の性能や、スクロール中の表示位置には引き続き改善の余地があります。

通常GIFとXのGIFで再生・非表示時の停止・設定オフ時の解放を確認しています。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* sort thread archives by creation time ([5ed4b92](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5ed4b92209a6d0a216981e20dde56902667773fe))

# Haiagaru 1.16.0-dev.1 (2026-10-27)

XのGIFと通常GIFの自動再生を、使い方に合わせて設定できるようにしました。

## 変更内容

- 「X MP4 GIFを自動再生する（開いた後）」を追加しました。通常のGIF・動画の自動再生とは別に切り替えられます。初期値はオンです。
- XのGIFを代替プレーヤーへ切り替えると、自動再生が止まってしまう問題を修正しました。
- 「GIFを開かずにスレ内で自動再生する」を追加しました。通常のGIFリンク、X投稿のGIF、XのGIF動画への直接リンクが対象です。初期値はオフです。
- スレ内の同時再生数を1〜8件、通常GIFの取得サイズ上限を1〜64MiBから指定できます。初期値は2件・8MiBです。
- スレ内再生はレスごとに最初のGIFが対象です。画面外や他のアプリへ移動した場合は停止し、設定をオフにすると再生処理を解放します。
- 新しい設定はHaiagaru設定の共有・バックアップにも含まれます。

設定は「Haiagaru設定 → 画像・動画 → 画像・GIF・動画ビューアの操作設定」から変更できます。スレ内再生は通信量や電池消費が増えます。長時間・多数同時再生時の性能や、スクロール中の表示位置には引き続き改善の余地があります。

通常GIFとXのGIFで再生・非表示時の停止・設定オフ時の解放を確認しています。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* add date range to direct ID search ([1802872](https://github.com/areteruhiro/Haiagaru-Morphe/commit/180287267b5b5e5aaed2e5ab200c79696bc784f3))

# Haiagaru 1.15.0 (2026-10-27)

XのGIFと通常GIFの自動再生を、使い方に合わせて設定できるようにしました。

## 変更内容

- 「X MP4 GIFを自動再生する（開いた後）」を追加しました。通常のGIF・動画の自動再生とは別に切り替えられます。初期値はオンです。
- XのGIFを代替プレーヤーへ切り替えると、自動再生が止まってしまう問題を修正しました。
- 「GIFを開かずにスレ内で自動再生する」を追加しました。通常のGIFリンク、X投稿のGIF、XのGIF動画への直接リンクが対象です。初期値はオフです。
- スレ内の同時再生数を1〜8件、通常GIFの取得サイズ上限を1〜64MiBから指定できます。初期値は2件・8MiBです。
- スレ内再生はレスごとに最初のGIFが対象です。画面外や他のアプリへ移動した場合は停止し、設定をオフにすると再生処理を解放します。
- 新しい設定はHaiagaru設定の共有・バックアップにも含まれます。

設定は「Haiagaru設定 → 画像・動画 → 画像・GIF・動画ビューアの操作設定」から変更できます。スレ内再生は通信量や電池消費が増えます。長時間・多数同時再生時の性能や、スクロール中の表示位置には引き続き改善の余地があります。

通常GIFとXのGIFで再生・非表示時の停止・設定オフ時の解放を確認しています。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* add independent X GIF autoplay and configurable inline animation limits ([d010a24](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d010a2431a82110b8c76e7abc38b2887484428c1))

# Haiagaru 1.14.3 (2026-10-27)

画像の回転操作を︙メニューにまとめた場合、メニューを選んでも回転しないことがある問題を修正しました。

- ︙メニューから回転処理を直接実行するようにしました。
- 画面上の回転ボタンへの切り替え、回転操作のオン・オフは引き続き利用できます。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* execute image rotation directly from native overflow menu ([7875f97](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7875f9709c07ebcf3aee97b54b32771dea50639c))

# Haiagaru 1.14.2 (2026-10-27)

スレ内のメディア移動と、動画・GIFビューアの操作を改善しました。

## 変更内容

- レスのサムネイルから標準画像ビューアを開いた場合も、読み込み済みのスレ全体の画像・GIF・動画へ移動できるよう修正しました。左右だけでなく上下スワイプでも前後へ移動できます。番号と総数も同じ一覧に合わせます。ChMateで設定した「戻る」ジェスチャーは、メディアの左右移動より優先します。
- 動画ビューアのミュートと再生速度をシークバー付近へ移動しました。
- 動画・GIF専用ビューアの︙メニューを右上へ揃えました。「戻る」と「︙」はそれぞれ右上・左上・右下・左下から位置を選べます。同じ位置でも重ならないよう配置します。XのGIFが動画として開く場合も同じ設定が適用されます。
- 横長動画などの余白でもタップ・長押し・左右スワイプを使えるようにしました。動画ビューアの設定からオフにできます。初期値はオンです。
- 標準画像ビューアの回転操作を、︙メニューと画面上のボタンから選べるようにしました。「画像の回転操作を︙メニューにまとめる」をオフにすると画面上へ表示します。
- ワッチョイ上4桁検索で、検索画面の起動時にクラッシュする問題を修正しました。全文・下4桁検索も同じ起動処理に揃えました。

スレ全体への移動には「サムネイルからスレ全体の画像・GIF・動画へ左右移動」をオンにしてください。対象は読み込み済みのスレ内のメディアです。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* allow vertical swipes through full thread media gallery ([9626b06](https://github.com/areteruhiro/Haiagaru-Morphe/commit/9626b061e3d6bc68f9b50407319aa192fee3ae5c))
* configure viewer control corners and preserve native back gestures ([641f6da](https://github.com/areteruhiro/Haiagaru-Morphe/commit/641f6da6652ec380c3d5be8d605b74e24e0748c6))
* preserve full thread gallery from thumbnails and refine video controls ([f0398be](https://github.com/areteruhiro/Haiagaru-Morphe/commit/f0398be882e8a89c09b9f6b428b2f92dae4986a9))

# Haiagaru 1.14.2-dev.1 (2026-10-27)

サムネイルからスレ全体のメディアへ移動する修正と、動画ビューアの操作まわりをまとめたプレリリースです。

## 変更内容

- 一部の版で、レスのサムネイルから標準画像ビューアを開くと、そのレスの画像だけが移動対象になる問題を修正しました。スレ全体への移動をオンにすると、別のレスの画像・GIF・動画へも移動できます。
- 動画ビューアのミュートと再生速度を、シークバー付近へ移動しました。
- 横長動画などの上下・左右の余白でも、タップや長押し、左右スワイプで操作できるようにしました。動画ビューアの設定からオフにできます。初期値はオンです。

スレ全体への移動には「サムネイルからスレ全体の画像・GIF・動画へ左右移動」をオンにしてください。対象は読み込み済みのスレ内のメディアです。

今回の修正では、実際のサムネイルから別レスの動画へ移動するところまで確認しています。226でのサムネイル操作と、動画コントロール・余白操作の最終確認は引き続き行います。気になる動作があればお知らせください。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* preserve full thread gallery from thumbnails and refine video controls ([f0398be](https://github.com/areteruhiro/Haiagaru-Morphe/commit/f0398be882e8a89c09b9f6b428b2f92dae4986a9))

# Haiagaru 1.14.1 (2026-10-27)

スレ全体の画像・GIF・動画を左右に移動するとき、ビューアの件数が「1/1」「1/2」のように小さく表示される問題を修正しました。

## 変更内容

- 標準画像・標準GIFビューアの表示を、左右移動と同じ一覧に合わせました。「現在開いているメディアの番号／スレ全体の件数」が表示されます。
- 標準ビューア内で画像を切り替えた後や、専用GIF・動画ビューアと行き来した場合も、全体の番号と件数を引き継ぎます。

スレ全体への移動には「サムネイルからスレ全体の画像・GIF・動画へ左右移動」をオンにしてください。対象は読み込み済みのスレ内のメディアです。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* show full thread gallery position in native media counters ([2723f20](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2723f200e03a0fbe4b46ec89c0b22a0207eb7f0c))

# Haiagaru 1.14.0 (2026-10-27)

全板検索の対象板を選べるようにし、ワッチョイ検索の板選択やビューアの動作を修正しました。広告だけの超軽量構成にも、基本操作でのクラッシュ対策を追加しています。

## 変更内容

- ワッチョイ全文・上4桁・下4桁検索で、板一覧の取得を待たされることや、選択のオン・オフがすぐ表示に反映されない問題を修正しました。取得済みの一覧を再利用し、画面内で再取得もできます。
- HOMEの全板検索に、登録済みの外部板・bbspinkの結果を追加できるようにしました（初期オフ）。設定の「探す・過去ログ」で、板名・URLで絞り込みながら検索対象を選べます。
- 標準の画像・GIFビューアと、Haiagaru専用のGIF・動画ビューアで、読み込み済みのスレ全体のメディアへ左右に移動できるよう修正しました。標準ビューア内で画像を切り替えた後も、表示中の画像から移動します。
- 「サムネイルからスレ全体の画像・GIF・動画へ左右移動」をオンにした場合は、同じレス内の左右移動の設定より優先します。この設定の初期値はオフです。
- XやWebサイトのリンクカードを表示しているとき、アプリを終了して開き直すと表示位置が上にずれる問題を修正しました。レス番号を指定して開く操作や、新着位置への移動、ユーザーのスクロールを優先します。
- 「広告だけの超軽量構成」にも、投稿・画像アップロード・UPLIFTでの0除算などによるクラッシュ対策を追加しました。
- 「取得済みのスレから検索」の画面に並び順を追加しました。標準・スレ作成日時が新しい順・古い順を選べます。アーカイブ一覧とは別に保存し、設定の共有・バックアップにも含めます。

投稿・画像アップロード・UPLIFTは、パッチの適用と原因となる計算処理を確認しています。各サービスへの実送信・ログインは今回の確認に含めていません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* search selected external boards and fix viewer and board selection state ([557cc6c](https://github.com/areteruhiro/Haiagaru-Morphe/commit/557cc6c57a88e472d7c7e2bffa1ec63772e40608))
* sort cached thread search results by creation date ([4dc452b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/4dc452b7658eb244f9f503715ba3d1e1b76bade2))

# Haiagaru 1.14.0-dev.1 (2026-10-27)

「取得済みのスレから検索」の結果を、スレの作成日時で並べ替えられるようにしました。

## 変更内容

- 検索画面に「並び順」を追加しました。「標準の並び順」「スレ作成日時：新しい順」「スレ作成日時：古い順」をその場で選べます。
- アーカイブ一覧の設定とは別に、検索結果の並び順を保存します。取得済みスレとアーカイブのどちらを検索する場合にも使えます。
- レスの投稿日時ではなく、スレの作成日時を使います。同じ作成日時の結果は元の順番を保ち、作成日時が分からない結果は末尾に表示します。検索条件・件数・開く対象は変更しません。

初期設定は標準の並び順です。選んだ順番は次回の検索にも使われ、設定の共有・バックアップにも含まれます。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* sort cached thread search results by creation date ([4dc452b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/4dc452b7658eb244f9f503715ba3d1e1b76bade2))

# Haiagaru 1.13.0 (2026-10-27)

正式版1.12.2からの更新です。メディアの表示・移動、板別Cookie、認証画面、追加画面のタブ操作を改善しました。

## 画像・動画

- 同じレスの画像・GIF・動画を、種類をまたいで左右に移動できるようにしました。
- 「サムネイルからスレ全体の画像・GIF・動画へ左右移動」を追加しました。読み込み済みレスのメディアを順にたどれます。開いたサムネイルの位置を保ち、同じURLの重複やNG対象を除き、別のスレの一覧が混ざらないようにしています。同じレス内の移動とは別に切り替えられます。
- 「GIFをHaiagaru専用ビューアで開かない」「動画をHaiagaru専用ビューアで開かない」をそれぞれ追加しました。オンにすると、その種類だけChMate標準の動作に戻ります。YouTubeも動画側の設定に従います。
- ビューアの左右スワイプ、長押し2倍速、タップでの再生バー表示、ChMateジェスチャー、GIF自動再生を個別に切り替えられるようにしました。長押しで2倍速になっている間は、再生バーを隠していても表示で分かるようにしました。
- GIFの読み込み待ち、不要な通信のキャンセル、キャッシュの再利用を見直しました。画像ビューアの先読みとGIFの重複取得を減らし、大きな一覧での繰り返し処理も抑えました。

ビューア操作の追加機能は「動画専用ビューア」パッチの導入時に利用できます。「Haiagaru設定 → 画像・動画 → 画像・GIF・動画ビューアの操作設定」から変更できます。標準動作へ戻す2項目とスレ全体への移動は初期オフです。設定の共有・バックアップにも含まれ、次にメディアを開いたときから反映します。

## Cookie・認証

- Cookieを板ごとに分けて管理できるようにしました。板別管理を有効にした場合、書き込みメニューからのCookie削除はその板だけが対象になります。既存の共通Cookieは、設定から使いたい板を検索して割り当てられます。板別Cookieのバックアップ・復元にも対応しました。
- 板を特定できない通信は従来のCookieを使うようにし、板判定に失敗して書き込めなくなる問題を修正しました。保存済みCookieを自動削除することはありません。
- 認証・投稿確認画面の表示と再表示を見直し、元のフォームを保つようにしました。CAPTCHA画面の背景や表示領域、投稿成功後の画面終了と下書きの扱いも調整しました。

## 閲覧・タブ・設定

- Xの埋め込みやサイトのリンクカードを更新した際、カードの高さや表示位置が変わってスレが上にずれる問題を修正しました。
- 追加画面のタブで、ChMateの設定に沿ったタブ切り替えや「戻る／進む」「新しいタブ」の操作に対応しました。
- レスの共有先の並び順を、メニューを開いたときから反映するようにしました。
- 191／226／242のツールバーに「必死チェッカーDroid＋で開く」を追加しました。
- NGWordで投稿者IDに広がったNGへの返信も非表示にするオプションを追加しました。初期オフです。
- エキスパート設定が詳細項目の表示切り替えであることを、設定画面で分かるようにしました。
- 広告だけの超軽量構成で、旧5ch URLと板一覧の5ch.io対応を補いました。
- 191の板・スレ取得後に接続を閉じる対策を追加し、初期オンにしました。古い接続の再利用で待つ場合の対策です。詳細設定からオフに戻せます。接続時間や電池消費が増える場合があり、報告された巡回停止すべての解消を確認したものではありません。

## 追加ファイルについて

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、**追加ファイルのダウンロードが必要です**。このページのAssetsから取得してください。

- Image NG：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`

それぞれZIPを展開せず、そのままMorpheのファイル選択で指定してください。これらのパッチを使わない場合、追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO) Send to (areteruhiro@gmail.com)
- [PayPay](https://qr.paypay.ne.jp/p2p01_FSEj08sDQx0enogO)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* add Hissi Droid Plus launcher to ChMate 191 toolbar ([84db386](https://github.com/areteruhiro/Haiagaru-Morphe/commit/84db3863c9c6fed9302fa932e1c195dfc679f8e8))
* apply remembered share order before showing response menus ([56e6bdc](https://github.com/areteruhiro/Haiagaru-Morphe/commit/56e6bdcd09146aa41987e9f26987b6027922e183))
* **chmate:** retain original challenge forms when reloading auth pages ([fe32c2d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/fe32c2d940e333d6875a0a9d933e19bfba12acbf))
* expose Hissi Droid Plus toolbar action on ChMate 226 and 242 ([5bb9494](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5bb9494c61dc1f6eed5ca8e75c49e4ffb5448f74))
* preserve preview layout and integrate viewer and authentication improvements ([e400882](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e400882a632f43b4316e142be97b401703e125f6))
* reduce 191 patrol stalls and improve mixed media viewers ([73cb2e6](https://github.com/areteruhiro/Haiagaru-Morphe/commit/73cb2e65cbd9de252a8a405219461f09f52c4430))
* reject stylesheet URLs as external board authentication pages ([0457ada](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0457adae976d60d0292889c8c79df1c1a21b1c73))
* restore compatible conventional changelog preset ([d827954](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d8279544c82ea3fc5dfa71b19fed091f2c4e3aa5))
* retain legacy cookies when the posting board cannot be identified ([2e7952f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2e7952fa6c6de089b17faaee8959247a5c92b5ea))

### ✨ New Features

* add standard media routing and whole-thread galleries ([5a83cce](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5a83cceea7ef990e452c4e81f975260d50d2c4c2))
* **chmate-lite:** migrate 5ch menus and legacy URLs to io ([e707aa8](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e707aa826f5bc511ef11cea8a939c6d6c3467526))
* optionally hide replies chained from NGWord poster IDs ([ff3cf94](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ff3cf94b77e3ac2506e43f237c74d7c5ed78c91d))
* **video:** show 2x indicator only during hold-speed playback ([abf1cbd](https://github.com/areteruhiro/Haiagaru-Morphe/commit/abf1cbd9b9627fc482c14bd96c611ccacfba6a3c))

# Haiagaru 1.13.0-dev.5 (2026-10-27)

191 devの通信の待ち時間対策を追加しました。あわせて、同じレスの画像・GIF・動画を左右スワイプで移動できるようにし、専用ビューアの操作設定とGIFの読み込みを改善しました。

## 変更内容

- 191 devの板・スレ取得で、古い接続の再利用による待ちを避ける設定を追加し、初期オンにしました。Haiagaru設定の詳細設定からオフに戻せます。接続し直す分の時間や電池消費が増える場合があります。報告された巡回停止全体の原因は引き続き調査しています。
- 画像・GIF・動画の種類をまたいで、同じレスの前後のメディアへ移動できるようにしました。読み込み中のGIFからも移動できます。
- ビューアの操作設定に、メディア間の左右スワイプ、長押し2倍速、タップによる再生バー表示、動画内のChMateジェスチャー、GIFの自動再生のオン・オフを追加しました。
- GIFの読み込みで、無関係な別ファイルの通信待ちに巻き込まれる場合がある処理を見直しました。同じファイルの重複取得は引き続きまとめます。
- 画面を閉じた後や再読み込みした際の不要なGIF通信を早く止めるようにし、デコードに失敗したキャッシュが残る問題も修正しました。
- 操作を無効にしているときの不要な明るさ・音量の読み出しを減らしました。

「Haiagaru設定 → 画像・動画 → 画像・GIF・動画ビューアの操作設定」から変更できます。GIFビューアの︙メニューからも開けます。

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip`／`haiagaru-image-vpn-v2.zip` を、それぞれ展開せずに指定してください。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO)：送付先 `areteruhiro@gmail.com`
- [PayPay](https://qr.paypay.ne.jp/p2p01_lf6ELD8pvzLJGHxr)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* reduce 191 patrol stalls and improve mixed media viewers ([73cb2e6](https://github.com/areteruhiro/Haiagaru-Morphe/commit/73cb2e65cbd9de252a8a405219461f09f52c4430))

# Haiagaru 1.13.0-dev.4 (2026-10-26)

板別Cookieを有効にした際、「Cookie分離の対象板を特定できません」と表示され、書き込めなくなる問題を修正しました。

## 変更内容

- 板を特定できない通信は、従来のCookieをそのまま使って処理を続けるようにしました。
- 191 devを含む投稿データの読み取りを修正し、実際に送信する板名からCookieの保存先を判定するようにしました。
- 本文に「bbs」「board」と書いた際の誤判定と、送信データの一部分だけを使う形式の判定を修正しました。
- 板を特定できる場合は板別の管理を続けます。書き込みメニューのCookie削除は、選択した板だけが対象です。

エッヂで使っているCookieを板別管理へ引き継ぐ場合は、設定の「Cookieに合う板を探して割り当て」から対象の板を選べます。今回の修正で、保存済みCookieを自動削除することはありません。

Image NG・画像取得専用VPNをパッチ時に選ぶ場合は、Assetsの `haiagaru-image-ng.zip`／`haiagaru-image-vpn-v2.zip` を、それぞれ展開せずに指定してください。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO)：送付先 `areteruhiro@gmail.com`
- [PayPay](https://qr.paypay.ne.jp/p2p01_lf6ELD8pvzLJGHxr)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* retain legacy cookies when the posting board cannot be identified ([2e7952f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2e7952fa6c6de089b17faaee8959247a5c92b5ea))

# Haiagaru 1.13.0-dev.3 (2026-10-26)

X・URLカードの位置ずれ修正と、追加画面・認証まわりの改善をまとめたプレリリースです。

## 変更内容

- XやURLカードがあるスレで、更新・開き直しの際に表示位置がずれる問題を修正しました。再取得中は取得済みの表示を保ち、展開したXカードも位置復元用の行と同じ高さで測定するようにしました。
- エキスパート設定の一番上のスイッチを「エキスパート設定の項目を表示」に変更しました。詳細項目の表示切替と、各機能のON／OFFを区別しやすくしています。
- 追加画面のタブでも、ChMateで設定したジェスチャーを使える設定を追加しました（初期OFF）。タブの移動・終了に加え、画面内の戻る／進むと新しいタブに対応しています。
- GIF専用ビューアの読み込みと再生を改善しました。取得済みファイルを容量・保持期間に上限のあるキャッシュで再利用し、Android 9以降ではOSのアニメーション描画を使います。
- リンクカードとGIFリンクで、省略されたプロトコルなどのURL表記を扱えるようにしました。スレの本文データは書き換えません。
- 板ごとのCookie管理を追加しました（初期OFF）。既存Cookieに合う板を探し、板名・URLで絞り込んで割り当てられます。書き込みメニューからの削除も、その板だけを対象にできます。
- 認証情報を含むHaiagaruバックアップでは、板別Cookieも保存・復元できるようにしました。
- 計算式やCAPTCHAの確認画面を小さな認証画面にまとめ、元の書き込み画面へ戻れるようにしました。投稿完了の判定を追加し、新しく入力した本文を誤って消さないようにしています。サイトの認証操作は利用者が行います。
- 設定画面の項目配置と説明を整理しました。

## 追加ライブラリについて

パッチ時に次の機能を選ぶ場合は、対応するZIPをこのリリースのAssetsから追加でダウンロードしてください。ZIPは展開せずに指定します。

- Image NGの修正：`haiagaru-image-ng.zip`
- 画像取得専用VPN：`haiagaru-image-vpn-v2.zip`（Image NG用とは別のファイルです）

## 確認範囲と残っている確認

位置ずれは、更新・開き直しで使う行の測定をAndroid上で比較し、キャッシュ期限切れと展開状態による高さの不一致を再現して修正を確認しました。再取得失敗時の表示保持、キャッシュ削除、表示状態の切替も確認しています。

191 devで巡回・スレ取得が一時的に詰まるとの報告は、226との差を調査中です。今回の版で解消したとは確認できていません。

報告と同じ端末での長時間利用、すべてのサイトでの認証、実アカウントを使ったバックアップの復元は未確認です。気になる動作があれば、操作手順と設定の組み合わせを添えてお知らせください。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO)：送付先 `areteruhiro@gmail.com`
- [PayPay](https://qr.paypay.ne.jp/p2p01_lf6ELD8pvzLJGHxr)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* preserve preview layout and integrate viewer and authentication improvements ([e400882](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e400882a632f43b4316e142be97b401703e125f6))

# Haiagaru 1.13.0-dev.2 (2026-10-26)

net→io対応と投稿確認フォームの修正を含むプレリリースです。

## 変更内容

- 軽量版「広告だけの超軽量構成（検証用）」で5ch.net→5ch.io変換を常時有効にしました。保存済みmenu.5ch.netをmenu.5ch.ioへ変換し、板一覧URL1が未設定の場合は `https://menu.5ch.io/bbsmenu.html` を初期値にします。別の板一覧URLや通常版のnet→io設定は保持します。
- 外部板の認証URLとしてCSS・JavaScript・画像や投稿先URLを誤って選ぶ問題を修正しました。
- krsw等から返された計算認証・CAPTCHAの元フォームを、ChMate内の投稿確認画面で開く導線を追加しました。サイトの計算開始・認証操作は画面上で行います。CAPTCHAの自動解答や投稿の自動再送は行いません。
- CAPTCHA用Cookieを許可した際、フォームのない投稿先へGETで再読込して「ブラウザ変ですよん／フォーム情報が正しく読めないです。」となる経路を修正しました。元の確認フォームを再表示します。上部の操作欄も整理し、説明・Cookie設定を開閉式にしました。
- 「NGWord-IDへの返信も非表示」オプションを追加しました（初期OFF）。NGWord側の「連鎖」「非表示」「投稿者のIDもNG」が有効な場合に使えます。
- レス長押しメニューで「共有（記憶）」の並び替えが反映されない問題を修正しました。

## 確認範囲・残課題

Androidビルド、投稿確認のURL・HTML・有効期限・文字コードの109項目、実機オフラインでのWorker実行・元フォーム再表示・未許可送信停止・終了時破棄など12項目を確認しました。軽量版の191／226／242への適用と軽量runtimeの検査、実機で各10項目（計30項目）のView・URL変換、起動、新規クラッシュログを確認しました。今回候補での実スレ本文・画像表示の通し再確認は、公開指示に基づき省略しています。

**krsw／ridの実サイトでの認証完了・投稿成功は未確認です。認証機能は検証中で、CAPTCHAサービス側がWebViewを受け付けない場合もあります。** 投稿確認画面の送信許可は初期OFFです。許可してサイトの認証・送信ボタンを操作すると今回の投稿が送信される場合があるため、元の書き込み画面からの二重送信に注意してください。

NGWord-IDオプションは本番フック・モデル検査を実施していますが、実データでの全条件の通し確認は未完了です。共有（記憶）の242での実メニュー操作、241／243の今回候補の端末操作も未確認です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO)：送付先 `areteruhiro@gmail.com`
- [PayPay](https://qr.paypay.ne.jp/p2p01_lf6ELD8pvzLJGHxr)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### ✨ New Features

* **video:** show 2x indicator only during hold-speed playback ([abf1cbd](https://github.com/areteruhiro/Haiagaru-Morphe/commit/abf1cbd9b9627fc482c14bd96c611ccacfba6a3c))

# Haiagaru 1.13.0-dev.1 (2026-10-26)

net→io対応と投稿確認フォームの修正を含むプレリリースです。

## 変更内容

- 軽量版「広告だけの超軽量構成（検証用）」で5ch.net→5ch.io変換を常時有効にしました。保存済みmenu.5ch.netをmenu.5ch.ioへ変換し、板一覧URL1が未設定の場合は `https://menu.5ch.io/bbsmenu.html` を初期値にします。別の板一覧URLや通常版のnet→io設定は保持します。
- 外部板の認証URLとしてCSS・JavaScript・画像や投稿先URLを誤って選ぶ問題を修正しました。
- krsw等から返された計算認証・CAPTCHAの元フォームを、ChMate内の投稿確認画面で開く導線を追加しました。サイトの計算開始・認証操作は画面上で行います。CAPTCHAの自動解答や投稿の自動再送は行いません。
- CAPTCHA用Cookieを許可した際、フォームのない投稿先へGETで再読込して「ブラウザ変ですよん／フォーム情報が正しく読めないです。」となる経路を修正しました。元の確認フォームを再表示します。上部の操作欄も整理し、説明・Cookie設定を開閉式にしました。
- 「NGWord-IDへの返信も非表示」オプションを追加しました（初期OFF）。NGWord側の「連鎖」「非表示」「投稿者のIDもNG」が有効な場合に使えます。
- レス長押しメニューで「共有（記憶）」の並び替えが反映されない問題を修正しました。

## 確認範囲・残課題

Androidビルド、投稿確認のURL・HTML・有効期限・文字コードの109項目、実機オフラインでのWorker実行・元フォーム再表示・未許可送信停止・終了時破棄など12項目を確認しました。軽量版の191／226／242への適用と軽量runtimeの検査、実機で各10項目（計30項目）のView・URL変換、起動、新規クラッシュログを確認しました。今回候補での実スレ本文・画像表示の通し再確認は、公開指示に基づき省略しています。

**krsw／ridの実サイトでの認証完了・投稿成功は未確認です。認証機能は検証中で、CAPTCHAサービス側がWebViewを受け付けない場合もあります。** 投稿確認画面の送信許可は初期OFFです。許可してサイトの認証・送信ボタンを操作すると今回の投稿が送信される場合があるため、元の書き込み画面からの二重送信に注意してください。

NGWord-IDオプションは本番フック・モデル検査を実施していますが、実データでの全条件の通し確認は未完了です。共有（記憶）の242での実メニュー操作、241／243の今回候補の端末操作も未確認です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）
- rikunode 様（226／242のDroid＋ツールバー対応）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO)：送付先 `areteruhiro@gmail.com`
- [PayPay](https://qr.paypay.ne.jp/p2p01_lf6ELD8pvzLJGHxr)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* apply remembered share order before showing response menus ([56e6bdc](https://github.com/areteruhiro/Haiagaru-Morphe/commit/56e6bdcd09146aa41987e9f26987b6027922e183))
* **chmate:** retain original challenge forms when reloading auth pages ([fe32c2d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/fe32c2d940e333d6875a0a9d933e19bfba12acbf))
* reject stylesheet URLs as external board authentication pages ([0457ada](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0457adae976d60d0292889c8c79df1c1a21b1c73))

### ✨ New Features

* **chmate-lite:** migrate 5ch menus and legacy URLs to io ([e707aa8](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e707aa826f5bc511ef11cea8a939c6d6c3467526))
* optionally hide replies chained from NGWord poster IDs ([ff3cf94](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ff3cf94b77e3ac2506e43f237c74d7c5ed78c91d))

# Haiagaru 1.12.3-dev.2 (2026-10-25)

1.12.2を基にしたプレリリースです。

## 変更内容

- ChMate 0.8.10.191 devのスレ内ツールバー編集に「必死チェッカーDroid＋で開く」を追加しました。初期状態は未選択です。ツールバー編集で追加・並べ替えできます。
- ボタンを押すとインストール済みの必死チェッカーDroid＋のホーム画面を開きます。ツールバーには投稿者IDの選択情報がないため、IDやスレ本文は送信しません。
- アプリが未導入の場合や起動できない場合はメッセージを表示します。ボタンの画像も既存のアイコン設定から変更できます。
- この追加項目は191版が対象です。226／242の既存ツールバーは引き続き利用できます。

## 確認範囲

Android向けビルドは既存のCIで実施します。端末のDroid＋パッケージとホームActivityは調査済みですが、最終候補の端末導入・ツールバー編集からの通し操作は接続が切れたため未確認です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO)：送付先 `areteruhiro@gmail.com`
- [PayPay](https://qr.paypay.ne.jp/p2p01_lf6ELD8pvzLJGHxr)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* expose Hissi Droid Plus toolbar action on ChMate 226 and 242 ([5bb9494](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5bb9494c61dc1f6eed5ca8e75c49e4ffb5448f74))

# Haiagaru 1.12.3-dev.1 (2026-10-25)

1.12.2を基にしたプレリリースです。

## 変更内容

- ChMate 0.8.10.191 devのスレ内ツールバー編集に「必死チェッカーDroid＋で開く」を追加しました。初期状態は未選択です。ツールバー編集で追加・並べ替えできます。
- ボタンを押すとインストール済みの必死チェッカーDroid＋のホーム画面を開きます。ツールバーには投稿者IDの選択情報がないため、IDやスレ本文は送信しません。
- アプリが未導入の場合や起動できない場合はメッセージを表示します。ボタンの画像も既存のアイコン設定から変更できます。
- この追加項目は191版が対象です。226／242の既存ツールバーは引き続き利用できます。

## 確認範囲

Android向けビルドは既存のCIで実施します。端末のDroid＋パッケージとホームActivityは調査済みですが、最終候補の端末導入・ツールバー編集からの通し操作は接続が切れたため未確認です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO)：送付先 `areteruhiro@gmail.com`
- [PayPay](https://qr.paypay.ne.jp/p2p01_lf6ELD8pvzLJGHxr)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* add Hissi Droid Plus launcher to ChMate 191 toolbar ([84db386](https://github.com/areteruhiro/Haiagaru-Morphe/commit/84db3863c9c6fed9302fa932e1c195dfc679f8e8))

# Haiagaru 1.12.2 (2026-10-25)

1.12.1からの更新です。検索画面・動画操作・復帰時の表示・バックアップを改善し、任意の軽量構成を追加しました。

[1.12.1からの全差分](https://github.com/areteruhiro/Haiagaru-Morphe/compare/1.12.1...1.12.2)

## 1.12.1からの主な変更

### 検索・チェッカー

- 必死チェッカー／Kyodemoの操作バー、レス・スレ・名前の切替、検索先切替の高さをつまみで調整・保存できるようにしました。つまみを隠して固定することもできます。
- ワッチョイ全文検索の検索先選択とHissi走査テンプレートを追加。板一覧の取得・検索・複数選択、相対日付、走査上限を設定できます。別条件で開いた際に以前の検索条件が残る処理や、一部の文字表記・投稿者リンクでの一致判定も見直しました。
- Hissi／Kyodemoの走査間隔を個別設定できます。242の「取得済みのスレから検索」では「下4桁にする」の表示・切り替えを改善しました。
- エッヂ過去ログ検索の重複タイトル・×・上部余白を除去し、「戻る」を検索画面を閉じる操作へ接続しました。「戻る・エッヂ過去ログ検索・検索折/開・表示」を同じバーへ配置。最初／最後のページへの移動と次スレ候補の引き継ぎも改善しました。
- パッケージ名を変更したHaiagaruでも外部アプリからエッヂ・HissiのURLを受け取れます。必死チェッカーdroid +では「他のアプリで開く」から選択してください。固定パッケージ名への送信には送信側の対応が必要です。

### 専用動画ビューア

- 動画上の長押し中だけ2倍速にし、離す・キャンセルする・裏へ回すと元の速度へ戻ります。再生速度ボタンの長押しは1倍速へのリセットです。
- ミュートボタンを追加しました。プレーヤー内の音声だけを切り替えます。
- 「動画ビューアの操作・YouTube設定」に「動画を開いたら自動再生する」を追加。オフの場合は再生ボタンを押すまで停止します。
- 再生ボタンやシークバーなどの操作を動画面のタップ判定から除外し、コントロールバーが消えないようにしました。

### 表示・設定・バックアップ

- 追加タブの復帰・復元時の表示、常時下部フィルターの初期位置と末尾余白、フィルター解除時の位置保持、242のサムネイル再取得時の表示を改善しました。リンクカードの遅延表示ではChMate標準の新着位置・末尾表示を優先します。
- 復帰時に識別済みの広告枠が再表示された場合、描画前に再び隠す処理を追加しました。
- エキスパート設定と設定画面内のジェスチャー感度を追加。更新時の条件付き取得、絵文字の表示補完、スレを開き直す際の位置補完などを切り替えられます。すべての修正の個別切り替えは引き続き対応中です。
- 「言語・基本設定」に「Haiagaruの設定を初期設定に戻す」を追加。確認後に表示・動作設定を初期値へ戻し、反映時には再起動を案内します。ChMate標準設定、スレ・履歴・登録済みNGルール・認証情報・バックアップ保存先は保持します。
- ローカル自動バックアップの設定保持と保存世代数の管理を修正しました。保存成功後に、選択フォルダ内の管理済みファイルを照合して整理します。管理記録のないZIPや手動保存したファイルは自動削除しません。
- 通常ブラウザでの投稿確認を要求する外部板では、対応ブラウザのCustom Tabsまたは通常ブラウザへ案内します。

### 任意の軽量構成

- パッチ時に「Haiagaru 広告だけの超軽量構成（検証用）」を選択できます。通常の「Haiagaru」を外して選ぶと、広告・広告枠の除去と起動に必要な互換処理を組み込みます。検索・追加設定・動画などの追加ライブラリは入りません。通常のHaiagaruを必要とする任意パッチとは併用できません。
- 通常版には「広告だけの設定プリセット」を追加。「言語・基本設定」から適用でき、適用前の設定へ戻せます。変更後は再起動してください。

## 確認範囲と残課題

XIG05の242版で検索画面の上部余白・1行の操作バー・画面内の戻るを確認しました。広告枠の再表示対策はAndroid Viewによる9項目、設定の初期値リセットは隔離した設定領域で7項目、動画は端末内MP4と実MediaPlayerで自動再生オフ・ミュート・長押し速度など12項目を確認しています。

軽量構成は191／226／242への適用と起動、追加ライブラリの分離を確認。通常版の軽量プリセットは適用・再適用・復元、242の下4桁検索は表示・切り替えを確認しています。

Samsung SC-56F／Android 16で報告された広告枠の現象そのもの、実際の保存先でのバックアップ世代削除、外部チェッカーとの往復、全検索先・全フィルターの組み合わせ、実新着到着時の位置ずれ、長時間利用は確認が残っています。端末の戻る操作の通し確認には手動操作が重なり、画面内の戻るとは別に追加確認が必要です。軽量構成の本文・画像の通し操作も未完了のため、検証用の任意パッチとして提供します。

## 追加ファイルについて

通常版でImage NG修正や画像取得VPNを使う場合は、対応するライブラリZIPを展開せず、Morpheの追加ファイル欄で選択してください。

- Image NG修正：`haiagaru-image-ng.zip`
- 画像取得VPN：`haiagaru-image-vpn-v2.zip`

広告だけの超軽量構成には、これらの追加ファイルは不要です。

## 謝辞

ご支援いただいている皆様、ありがとうございます。README掲載の支援者の皆様へ感謝申し上げます。

- yujirox 様
- ﾜｯﾁｮｲ 8f01-uDul 様
- toya0717 様
- MUMEI 様
- タケヨシキ 様
- 無名 様

今回のご報告・動作確認・連携へのご協力にも感謝します。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）

## 開発継続へのご支援のお願い

開発の継続を応援していただける場合は、よろしければ[GitHubのStar](https://github.com/areteruhiro/Haiagaru-Morphe)だけでもお願いします。励みになります。さらにご支援いただける場合は、以下から寄付を受け付けています。

- [Amazon Gift Card](https://www.amazon.co.jp/gp/product/B004N3APGO)：送付先 `areteruhiro@gmail.com`
- [PayPay](https://qr.paypay.ne.jp/p2p01_lf6ELD8pvzLJGHxr)

皆様からのご報告・検証・ご支援が開発の励みになっています。

### 🐛 Bug Fixes

* add ads-only configuration and improve checker handoff and backup retention ([210fd3d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/210fd3d5358f1ff6df8c5f8f8dbd1250a6fce739))
* improve archive navigation video controls and resumed ad visibility ([a0fca4a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a0fca4acd15abb4f9e702bcf53b1fefeed86f0a9))
* improve checker search controls and tablet screen restoration ([42cfd45](https://github.com/areteruhiro/Haiagaru-Morphe/commit/42cfd458d77381ba44475b3fc8ae898574b772ca))

# Haiagaru 1.12.2-dev.3 (2026-10-25)

検索・バックアップ・外部チェッカー連携を改善しました。広告だけの軽量構成も任意で選べます。

## 主な変更

- 動画プレーヤー内のミュートボタンと、自動再生をオフにできる設定を追加しました。コントロールバーの操作は動画面のタップ判定から除外します。
- 「言語・基本設定」に、確認後にHaiagaruの表示・動作設定を初期値へ戻すボタンを追加しました。ChMate標準設定、ログ・履歴・NGルール・認証情報・バックアップ保存先は保持します。
- 専用動画ビューアは、動画上を長押ししている間だけ2倍速にし、離すと元の速度へ戻ります。再生速度ボタンを長押しすると1倍速へ戻します。
- アプリ復帰時に識別済みの広告枠が再表示された場合、描画前に隠す処理を追加しました。報告端末SC-56FのAndroid 16での現象の再現確認は未実施です。
- エッヂ過去ログ検索の重複タイトルと×を取り除き、「戻る」で検索画面を閉じるようにしました。上部バーの「検索折/開」で検索欄を折りたためます。
- パッチ時に「Haiagaru 広告だけの超軽量構成（検証用）」を選べるようにしました。通常の「Haiagaru」を外して選択すると、広告・広告枠の除去と起動に必要な互換処理だけを組み込みます。検索・追加設定・動画などの追加ライブラリは入りません。通常のHaiagaruを必要とする任意パッチとは併用できません。
- 通常版には「広告だけの設定プリセット」を追加しました。「言語・基本設定」から適用でき、適用前の設定へ戻せます。こちらは設定をまとめてオフにする方式です。変更後は再起動してください。
- エキスパート設定に、絵文字の表示補完とスレを開き直す際の位置補完の切り替えを追加しました。すべての修正を個別に切り替える対応は引き続き進めています。
- Hissi走査テンプレートの板を、一覧取得・検索・複数選択で指定できるようにしました。ワッチョイ全文検索の検索先設定と、長押しから開いた際の引き継ぎも見直しました。
- 242の「取得済みのスレから検索」で「下4桁にする」が隠れる場合を修正しました。
- ローカル自動バックアップで、保存先が返すファイルURIの形式によって古い世代を削除できない処理を修正しました。整理は新しいバックアップの保存成功後に行います。管理記録のないZIPや手動保存したファイルは自動削除しません。
- パッケージ名を変更したHaiagaruでも、外部アプリからエッヂ・HissiのURLを受け取れるようにしました。必死チェッカーdroid +では「他のアプリで開く」から選択できます。送信側が既定パッケージ名を直接指定する操作は、送信側の対応が必要です。
- リンクカードが後から表示される際、ChMate標準の新着位置・末尾表示を優先するよう調整しました。

## 確認範囲

軽量構成は191／226／242への適用と起動、追加ライブラリの分離、広告枠の処理を確認しました。通常版の軽量プリセットは適用・再適用・設定の復元、242の下4桁検索は表示と切り替えを確認しています。

軽量構成のスレ本文・画像を通した操作、外部チェッカーとの往復、実際の保存先でのバックアップ世代削除、検索先すべての組み合わせと長時間利用は確認が残っています。広告だけの軽量構成は検証用の任意パッチです。普段使いの環境へ導入する前にバックアップを用意してください。

## 追加ファイルについて

通常版でImage NG修正や画像取得VPNを使う場合は、対応するライブラリZIPが必要です。ZIPは展開せず、Morpheの追加ファイル欄で選択してください。

- Image NG修正：`haiagaru-image-ng.zip`
- 画像取得VPN：`haiagaru-image-vpn-v2.zip`

広告だけの超軽量構成には、これらの追加ファイルは不要です。

## 謝辞

ご報告と動作確認にご協力いただき、ありがとうございます。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）

### 🐛 Bug Fixes

* improve archive navigation video controls and resumed ad visibility ([a0fca4a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a0fca4acd15abb4f9e702bcf53b1fefeed86f0a9))

# Haiagaru 1.12.2-dev.2 (2026-10-25)

広告だけの軽量構成と、検索・バックアップの修正を追加したプレリリースです。

## 主な変更

- パッチ時に「Haiagaru 広告だけの超軽量構成（検証用）」を選べるようにしました。通常の「Haiagaru」を外して選択すると、広告・広告枠の除去と起動に必要な互換処理だけを組み込みます。検索・追加設定・動画などの追加ライブラリは入りません。通常のHaiagaruを必要とする任意パッチとは併用できません。
- 通常版には「広告だけの設定プリセット」を追加しました。「言語・基本設定」から適用でき、適用前の設定へ戻せます。こちらは設定をまとめてオフにする方式です。変更後は再起動してください。
- エキスパート設定に、絵文字の表示補完とスレを開き直す際の位置補完の切り替えを追加しました。すべての修正を個別に切り替える対応は引き続き進めています。
- Hissi走査テンプレートの板を、一覧取得・検索・複数選択で指定できるようにしました。ワッチョイ全文検索の検索先設定と、長押しから開いた際の引き継ぎも見直しました。
- 242の「取得済みのスレから検索」で「下4桁にする」が隠れる場合を修正しました。
- ローカル自動バックアップで、保存先が返すファイルURIの形式によって古い世代を削除できない処理を修正しました。整理は新しいバックアップの保存成功後に行います。管理記録のないZIPや手動保存したファイルは自動削除しません。
- パッケージ名を変更したHaiagaruでも、外部アプリからエッヂ・HissiのURLを受け取れるようにしました。必死チェッカーdroid +では「他のアプリで開く」から選択できます。送信側が既定パッケージ名を直接指定する操作は、送信側の対応が必要です。
- リンクカードが後から表示される際、ChMate標準の新着位置・末尾表示を優先するよう調整しました。

## 確認範囲

軽量構成は191／226／242への適用と起動、追加ライブラリの分離、広告枠の処理を確認しました。通常版の軽量プリセットは適用・再適用・設定の復元、242の下4桁検索は表示と切り替えを確認しています。

軽量構成のスレ本文・画像を通した操作、外部チェッカーとの往復、実際の保存先でのバックアップ世代削除、検索先すべての組み合わせと長時間利用は確認が残っています。今回の軽量構成は先行公開です。普段使いの環境へ導入する前にバックアップを用意してください。

## 追加ファイルについて

通常版でImage NG修正や画像取得VPNを使う場合は、対応するライブラリZIPが必要です。ZIPは展開せず、Morpheの追加ファイル欄で選択してください。

- Image NG修正：`haiagaru-image-ng.zip`
- 画像取得VPN：`haiagaru-image-vpn-v2.zip`

広告だけの超軽量構成には、これらの追加ファイルは不要です。

## 謝辞

ご報告と動作確認にご協力いただき、ありがとうございます。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様
- ﾜｯﾁｮｲ 3f3c-gNc7 様
- chikuwadon 様（外部チェッカーとの連携をご快諾いただき、ありがとうございます）

### 🐛 Bug Fixes

* add ads-only configuration and improve checker handoff and backup retention ([210fd3d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/210fd3d5358f1ff6df8c5f8f8dbd1250a6fce739))

# Haiagaru 1.12.2-dev.1 (2026-10-25)

検索画面と必死チェッカーの使い勝手を見直したプレリリースです。広告だけの超軽量構成は次回に向けて準備中で、今回は含めていません。

## 変更内容

- 必死チェッカー／Kyodemoの操作バー、レス・スレ・名前の切替、検索先切替を、それぞれ下中央のつまみで20〜80dpに調整できるようにしました。高さは保存され、つまみを非表示にして固定することもできます。
- タブレットの重複するチェッカー見出しを省き、「投稿を探す」はタイトル部分からもタブを閉じられるようにしました。他アプリから戻ったときの追加タブの表示も見直しています。
- ワッチョイ全文検索でHissi／Kyodemoを選べるようにし、Hissiの走査テンプレートを追加しました。何日前から探すか、走査上限を保存して検索を開始できます。通常の検索画面にも相対日付の入力と選択を追加しました。
- 元の掲示板に合わせて検索先を絞り、別のワッチョイを検索したときに以前のタブの条件が残らないようにしました。一部の文字表記やHissiの投稿者リンクで一致を取りこぼす処理も修正しています。
- Hissi／Kyodemoの走査間隔を個別に設定できるようにしました。短すぎる間隔による負荷やアクセス制限について、設定画面にも説明を追加しています。
- エッヂ過去ログの検索欄を隠す設定、最初／最後のページへの移動、次スレ候補を開く処理を改善しました。
- 常時下部フィルターの初期表示位置と末尾の余白、フィルター解除時の位置保持、242のサムネイル再取得時の表示を見直しました。
- ローカル自動バックアップの設定保持と保存件数の管理、設定画面内のジェスチャー感度などを改善しました。

## ご利用前に

プレリリースのため、長時間の利用やすべての設定の組み合わせを確認できているわけではありません。黒画面の対策は画面復帰・復元で確認していますが、端末固有の症状や新着到着時の位置ずれ、120Hz環境での滑らかさは引き続き確認します。更新前のバックアップをおすすめします。

Image NG修正と画像取得VPNを使う場合は、パッチとは別にライブラリZIPが必要です。ZIPは展開せず、Morpheの対応する追加ファイル欄で選択してください。

- Image NG修正：`haiagaru-image-ng.zip`
- 画像取得VPN：`haiagaru-image-vpn-v2.zip`

使わない任意パッチのライブラリは不要です。

## 謝辞

ご報告や動作確認にご協力いただき、ありがとうございます。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様

### 🐛 Bug Fixes

* improve checker search controls and tablet screen restoration ([42cfd45](https://github.com/areteruhiro/Haiagaru-Morphe/commit/42cfd458d77381ba44475b3fc8ae898574b772ca))

# Haiagaru 1.12.1 (2026-10-23)

1.12.0からの不具合修正です。ご報告いただいたサムネイルのちらつきと、常時下部フィルター、ワッチョイ長押しの設定を見直しました。

## 修正内容

- 242で同じレスを再表示するたびにサムネイルを消して読み直していた処理を修正しました。通常の再表示では表示済みの画像を保持し、明示的な再読み込みは残しています。
- 下部フィルターの常時表示中は、フィルターの高さを本文の表示領域から確保するように変更しました。本体のスクロール位置計算にフィルター部分が含まれないようにし、レスへの移動先や一覧の末尾が隠れる問題を改善しています。
- Haiagaru設定に「ワッチョイ長押しに『下4桁をNG登録』を表示」を追加しました。本文長押し・ツールバーの表示設定とは別々にオン／オフできます。本文側で保存済みの表示設定は引き継ぎます。
- 191の長押しメニューで、オフにしても下4桁NGの項目が残る経路も修正しました。

## 更新時のお願い

191のImage NG修正や画像取得VPNを使う場合は、パッチ本体とは別にライブラリZIPが必要です。

- Image NG修正：haiagaru-image-ng.zip
- 画像取得VPN：haiagaru-image-vpn-v2.zip

ZIPは展開せず、Morpheの対応する追加ファイル欄で選択してください。2つは別のファイルです。使わない任意パッチのライブラリは不要です。更新前の設定・ログのバックアップもおすすめします。

## 確認範囲

242で、同じレスを繰り返し表示した際のサムネイルの保持、常時下部フィルターの表示領域とオン／オフ、レスへの移動と末尾の表示、下4桁NG設定の独立動作を確認しました。共通処理の191／226での重複操作は一部省略しています。

「新着のあるスレを開き直すと新着位置が見えない」という報告については、表示領域の対策を入れていますが、報告と同じ新着到着条件での再現確認は残っています。すべての画面サイズ・ポップアップ・長時間利用を網羅したものではありません。症状が残る場合は、設定と発生する操作を添えてお知らせください。

## 謝辞

不具合のご報告や動作確認にご協力いただき、ありがとうございます。

- ｵｲｺﾗﾐﾈｵ 様
- Red Frame X 様


### 🐛 Bug Fixes

* preserve thumbnails and separate long-press NG settings [skip ci] ([7da6ae7](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7da6ae75671fe710c79cdd5269ac263c2fdaa73e))

# Haiagaru 1.12.0 (2026-10-23)

1.11.3からの正式版更新です。プレ版で確認してきた修正と、今回のGIF取得設定・ポップアップの見切れ対策をまとめました。

## 更新前に：追加ファイルについて

**191のImage NG修正や画像取得VPNを使う場合は、パッチ本体とは別にライブラリZIPをダウンロードしてください。**

- 191のImage NG修正：haiagaru-image-ng.zip
- 画像取得VPN：haiagaru-image-vpn-v2.zip
- ZIPは展開せず、Morpheで対応するパッチの追加ファイル欄へ指定してください。2つは別のファイルです。使わない任意パッチのライブラリは不要です。
- 更新前に設定・ログをバックアップしておくことをおすすめします。

## フィルター・NG・読み込み

- 「下部フィルターを常に表示」を追加しました。初期設定はオフで、上部フィルターとも併用できます。必要なときだけ下部パネルを開く従来の使い方も残しています。
- 常時表示中に、返信やID抽出のポップアップの最後のレスがフィルターに隠れる問題を修正しました。重なる分の余白を確保し、末尾までスクロールして読めるようにしています。
- フィルターの「人気レス」が「−」や0になったり、別のレスをポップアップした後に抽出結果が消えたりする問題に対策しました。スレ全体とポップアップの集計を分離しています。
- 「自分」フィルターの抽出と、標準方式／直接返信数方式の切り替えを見直しました。「人気レスをポップアップで表示」は判定方式とは別に選べます。フィルターの件数表示は初期オフです。
- 「非表示NGのレスを未読件数に含めない」を有効にした際の、スレ開閉・件数計算の負荷を減らしました。安価が多い本文の表示処理も軽量化しています。
- DAT落ち非表示の判定とHOME履歴の表示を見直しました。履歴の時刻見出しだけが残る場合にも対応しています。
- ワッチョイ長押しの検索メニューと本文長押しのツールを別々に設定できるようにしました。242で本文長押しから下4桁NGの登録画面が開かない問題、NG登録時の対象板や説明の表示も修正しています。
- 更新時に古い情報が使われて「更新なし」になる場合への対策を追加しました。自動更新の抑制は設定で切り替えられます。
- Webリンクカードを含むレスで、再表示や更新時にスクロール位置がずれる問題を修正しました。位置復元前にキャッシュ済みカードの高さを反映します。

## GIF・画像・動画

- 「画像・動画を見る」に「GIFリンクから自動で読み込むもの」を追加しました。「画像＋GIF／画像のみ／GIFのみ／取得しない」から選べます。画像は静止サムネイル、GIFは本体の取得で、自動再生の設定ではありません。
- 静止サムネイルの生成にもGIFの取得が必要です（最大8MB）。対象は .gif のリンクで、実体がMP4のアニメーションは動画の設定に従います。
- GIFビューアの操作バーを下部にまとめ、再生・一時停止とメニューを整理しました。動画の戻る／進む表示も設定した秒数に合わせています。
- 下部フィルターから画像一覧を開いて戻った際に、灰色の画面が残り操作できなくなる問題に対策しました。
- フローティングのフィルターボタンも、ツールバーのアイコン画像設定から変更できます。

## タブレット・専用ビューア

- 必死チェッカー、投稿検索と結果、ワッチョイ検索、エッヂ過去ログ、Haiagaru設定を本体のタブで開けるようにしました。長押しメニューからの入口にも対応しています。
- 自動追加先はオンでホーム側、オフでスレ側です。画面ごとの自動表示設定を残し、「画面を新しいタブに追加」からの手動追加は別に使えます。
- スレ側の専用ビューアでは左右スワイプで隣のタブへ移動できます。左ペインのチェッカーから右へスワイプした際の終了処理も見直しました。
- タブの×ボタンの背景・重なり・終了処理を修正し、見出しと×を含むバーの高さを調整できるようにしました。本体テーマの色も反映します。
- チェッカー上部パネルの最大高さ、操作バーの高さ、文字サイズ・余白、「調整」ボタンの表示設定を見直しました。

## 過去ログ・検索・設定

- エッヂ過去ログの代替検索先としてKyodemoを追加しました。従来の検索先が失敗しても無断で切り替えず、検索先を選んで使えます。
- 検索結果は横線で区切り、文字サイズ・余白・操作欄の密度を調整できるようにしました。下へ引いて再検索する操作にも対応しています。
- 過去ログの表示倍率、結果のスクロール、タブ内で日付を入力したときの上下の揺れを修正しました。
- 必死チェッカーの文字化けを見直し、hissi.orgはHTTP通信を維持します。
- 投稿検索は複数走査、開始位置の指定、進行中一覧、履歴からの再開に対応しました。検索先ごとの待ち時間は共有し、連続アクセスを抑えています。
- 設定カードを「機能名・スイッチ→説明」の順に整理し、説明の見切れや余白を調整しました。設定を .haiagaru ファイルで共有・取り込めます。
- 自作テーマの取り込み画面から、取り込み済みテーマの一覧・削除を行えます。
- MEGAログインのメール入力欄と説明を分離し、処理中・ログイン状態を分かりやすくしました。
- 推奨構成でパッチ適用したときのManifest属性の重複エラーを修正しました。折りたたみ端末の姿勢検出にはWindowManagerの情報を使用します。

## 確認範囲

起動、スレ本文・画像の表示と、変更したフィルター・NG登録・タブ・検索画面の基本操作を確認しています。今回追加したGIF設定とポップアップ末尾対策も確認済みです。共通処理は一部の版で重複した操作を省略しています。

すべてのテーマ・画面サイズ・長時間利用を網羅したものではありません。NGを多く含む実データでの遅延、間欠的な表示不具合、実サイトのCAPTCHAやMEGAへのログインは引き続き確認が必要です。不具合が残る場合は、バージョンと発生する操作を添えてご報告いただけると助かります。

ご報告や確認に協力してくださった皆さん、ありがとうございます。Red Frame X 様、ｵｲｺﾗﾐﾈｵ 様、GIF操作バーの改善案をくださった ﾜｯﾁｮｲ 3f3c-gNc7 様にも感謝します。


### 🐛 Bug Fixes

* defer checker swipe navigation and stabilize archive form scrolling ([5745491](https://github.com/areteruhiro/Haiagaru-Morphe/commit/57454916a234ad18597fdb71997f6f8c0502ec50))
* improve history filtering, GIF controls and archive search ([b04e5a9](https://github.com/areteruhiro/Haiagaru-Morphe/commit/b04e5a9da22da34913d3a46edc04edaefc69d139))
* improve theme, filters and native tool tabs ([02f30e3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/02f30e3d70dc7d39dc49f2919c2b1696e4893220))
* link VPN v2 to published prerelease asset ([30e9ac5](https://github.com/areteruhiro/Haiagaru-Morphe/commit/30e9ac5b0a024039f13c2b0d3bfceca2ae6cbfcf))
* reduce dense anchor text decoration cost ([f5c531d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/f5c531db1602d2a35ac76789ecd0a7476d138830))
* reduce hidden NG unread count overhead ([900fa7d](https://github.com/areteruhiro/Haiagaru-Morphe/commit/900fa7dc951780034b0dbdbe5718eb0e83344449))
* restore popular filters and reduce unread count overhead ([bcc1787](https://github.com/areteruhiro/Haiagaru-Morphe/commit/bcc178746770409b2599c0de92a425d0c4c4deea))
* restore popular filters and validate thread refresh ([9fd160a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/9fd160a70274eb398129d2c2233bbde2418995a8))
* route tablet tools to selected pane and streamline viewer controls ([98d7463](https://github.com/areteruhiro/Haiagaru-Morphe/commit/98d7463a0715dcc802e0888a91b36ac4fd75fbd4))
* separate Wacchoi menus and repair NG editor layout ([ff1afeb](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ff1afeb9f97e76e893aa6ae9c126d798421ea9fe))

### ✨ New Features

* add GIF fetch choices and preserve popup visibility [skip ci] ([44eb352](https://github.com/areteruhiro/Haiagaru-Morphe/commit/44eb352d79cf9417fe27a89cfcdf80e6bdb9caec))
* improve Hissi and popular replies ([c61c0b3](https://github.com/areteruhiro/Haiagaru-Morphe/commit/c61c0b368bd575a3ef48996c3c406956cc5b5675))
* improve search resume, settings sharing and accessible controls ([ed09503](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ed0950328e2967380e3813176649bc2098ea86a9))
* integrate search tabs and harden dialog navigation ([c1316a0](https://github.com/areteruhiro/Haiagaru-Morphe/commit/c1316a03e4eea80baf547732c66e236cf66c9e69))
* keep bottom filters visible and fix response menu navigation ([10b4deb](https://github.com/areteruhiro/Haiagaru-Morphe/commit/10b4deb52169ebd8745ffb1ac85183fd2babf1f2))

# Haiagaru 1.12.0-dev.13 (2026-10-23)

今回は、下部フィルターをいつも表示しておける設定を追加しました。242のNG登録が開かない不具合も修正しています。

- 「下部フィルターを常に表示」を追加しました。初期設定はオフです。オンにするとスレ本文の下端に固定され、外側をタップしても閉じません。最後のレスが隠れないよう表示領域を確保し、上部フィルターとも併用できます。
- 常時表示は設定のオン／オフをその場で反映します。AA・自分・返信の個別表示や件数表示の設定も引き継ぎ、設定共有の対象にも含めました。従来の、必要なときだけ下部パネルを開く使い方も残しています。
- 242で、本文長押しから「ﾜｯﾁｮｲ下4桁をNG登録」を押してもNGName追加画面が開かない不具合を修正しました。対象板と登録内容を確認してから保存できます。
- タブレットのスレ側に開いた専用ビューアでも、左右スワイプで隣のスレやビューアのタブへ移動できるようにしました。スレ側ではタブ移動を優先し、ホーム側と単独画面では従来の履歴移動設定を使います。端のタブから勝手に閉じたり、一周したりはしません。

不具合のご報告、ありがとうございます。気になる動きが残っている場合は、使っているChMateとHaiagaruのバージョン、発生する操作を添えて教えていただけると助かります。

追加ライブラリの指定方法は前版と同じです。191のImage NG修正には haiagaru-image-ng.zip、画像取得VPNには haiagaru-image-vpn-v2.zip をダウンロードし、展開せずにパッチの追加ファイルへ指定してください。使わない任意パッチのライブラリは不要です。


### ✨ New Features

* keep bottom filters visible and fix response menu navigation ([40b8d29](https://github.com/areteruhiro/Haiagaru-Morphe/commit/40b8d297b0dc42fffb154dbf08e2a71d741f2da7))

# Haiagaru 1.12.0-dev.12 (2026-10-23)

いつもご報告ありがとうございます。今回はタブレットでのタブ追加先を見直し、NG未読補正の軽量化とビューアの調整をまとめました。

- 「タブレットの追加画面をホーム側のタブで開く」は、オンでホーム側、オフでスレ側へ追加します。設定画面や専用ビューア、手動追加も同じ切り替えに従います。各画面の自動タブ表示をオフにした場合は別画面で開きます。既存のタブは移動しません。
- 「非表示NGのレスを未読件数に含めない」を追加で軽量化しました。無関係なスレの情報取得や、レス一覧に対する反射検索の繰り返しを減らしています。既読位置や取得済みログは変更しません。
- GIFの操作バーを下部へまとめました。再生／一時停止とメニューを残し、読み込み後の空の余白を削減。画面密度や文字サイズも考慮しています。
- 必死チェッカーの「上部パネルの最大高さ」と「上部ツールバーの高さ」が、新UIでも反映されるよう修正しました。前者は検索・操作欄全体の上限、後者は操作ボタン行の高さです。内容が少ない場合、最大高さを変えても見た目は変わりません。
- 必死チェッカーの左右スワイプで、タッチ処理中に画面を閉じる経路を修正しました。履歴移動と終了はタッチ処理の後に行い、タブ表示ではそのビューア自身のタブだけを閉じます。
- エッヂ過去ログ検索の終了日など、詳細条件への入力時に画面が上下へ動く原因になる二重スクロールを整理しました。同じ構造の操作欄も見直し、入力ラベルの折り返しによる高さ変化を抑えています。
- ダイアログを閉じる際、既に外れたウィンドウを再度閉じようとしてクラッシュする経路を修正しました。

タブの追加・再選択・終了は191／226／242で確認しています。NG補正の件数やオン／オフ、GIF操作と高さ設定も確認しましたが、NG有効時の遅延がすべての環境で解消したとはまだ断言できません。GIF操作の確認には合成データを使用しており、すべての配信先での再生確認ではありません。

GIF操作バーの改善案をご提供いただいた ﾜｯﾁｮｲ 3f3c-gNc7 様、ありがとうございます。

追加ライブラリについて：191のImage NG修正を選ぶ場合は haiagaru-image-ng.zip、画像取得VPNを選ぶ場合は haiagaru-image-vpn-v2.zip をダウンロードし、展開せずにパッチの追加ファイルへ指定してください。使わない任意パッチのライブラリは不要です。


### 🐛 Bug Fixes

* defer checker swipe navigation and stabilize archive form scrolling ([4b7b405](https://github.com/areteruhiro/Haiagaru-Morphe/commit/4b7b4050f7fc8abb6edb0bd104c16e710774ed6c))
* route tablet tools to selected pane and streamline viewer controls ([5ed5283](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5ed5283041ae71d46f854053a9ed33e8f0528836))

# Haiagaru 1.12.0-dev.12 (2026-10-23)

いつもご報告ありがとうございます。今回はタブレットでのタブ追加先を見直し、NG未読補正の軽量化とビューアの調整をまとめました。

- 「タブレットの追加画面をホーム側のタブで開く」は、オンでホーム側、オフでスレ側へ追加します。設定画面や専用ビューア、手動追加も同じ切り替えに従います。各画面の自動タブ表示をオフにした場合は別画面で開きます。既存のタブは移動しません。
- 「非表示NGのレスを未読件数に含めない」を追加で軽量化しました。無関係なスレの情報取得や、レス一覧に対する反射検索の繰り返しを減らしています。既読位置や取得済みログは変更しません。
- GIFの操作バーを下部へまとめました。再生／一時停止とメニューを残し、読み込み後の空の余白を削減。画面密度や文字サイズも考慮しています。
- 必死チェッカーの「上部パネルの最大高さ」と「上部ツールバーの高さ」が、新UIでも反映されるよう修正しました。前者は検索・操作欄全体の上限、後者は操作ボタン行の高さです。内容が少ない場合、最大高さを変えても見た目は変わりません。
- ダイアログを閉じる際、既に外れたウィンドウを再度閉じようとしてクラッシュする経路を修正しました。

タブの追加・再選択・終了は191／226／242で確認しています。NG補正の件数やオン／オフ、GIF操作と高さ設定も確認しましたが、NG有効時の遅延がすべての環境で解消したとはまだ断言できません。GIF操作の確認には合成データを使用しており、すべての配信先での再生確認ではありません。

GIF操作バーの改善案をご提供いただいた ﾜｯﾁｮｲ 3f3c-gNc7 様、ありがとうございます。

追加ライブラリについて：191のImage NG修正を選ぶ場合は haiagaru-image-ng.zip、画像取得VPNを選ぶ場合は haiagaru-image-vpn-v2.zip をダウンロードし、展開せずにパッチの追加ファイルへ指定してください。使わない任意パッチのライブラリは不要です。


### 🐛 Bug Fixes

* route tablet tools to selected pane and streamline viewer controls ([5ed5283](https://github.com/areteruhiro/Haiagaru-Morphe/commit/5ed5283041ae71d46f854053a9ed33e8f0528836))

# Haiagaru 1.12.0-dev.11 (2026-10-23)

いつもご報告ありがとうございます。今回は、ワッチョイ検索の設定が別のメニューにも反映される問題と、高度なNGの説明が入力欄にはみ出す問題を修正しました。これまで確認を進めていた改善も含めています。

- ワッチョイ部分の長押しと、レス本文の長押し・ツールバーの表示設定を分けました。ワッチョイ長押しの検索をオンにしても、レス側には勝手に追加されません。上下4桁検索・上4桁NGも独立して切り替えられます。
- 高度なNGの説明を短い入力ラベルと分け、長い選択肢も画面幅に収まるようにしました。
- レスのポップアップを開くと人気レスが0件になり、表示できなくなる問題を修正しました。ポップアップ用の短いデータで、元スレの集計が上書きされないようにしています。
- 「非表示NGのレスを未読件数に含めない」の開閉時処理を追加で軽量化しました。再計算で他のスレのキャッシュを消さず、NG候補だけで判定できる場合は全レスの走査を省きます。
- タブレットの専用ビューアは、親のタブ表示設定がオフでもスレと同じタブ欄に追加されます。画面ごとの個別設定をオフにした場合は、別画面で開きます。
- 「画面を新しいタブに追加」から、設定画面の開き方に左右されず手動追加できるようにしました。
- 専用タブの見出し・×バーの高さを32〜64dpで調整できるようにし、背景を本体テーマに合わせました。
- 必死チェッカーの上部ボタン設定に「調整」を追加しました。
- 「ツールバーのアイコン画像」に「フローティングのフィルター」を追加しました。通常のフィルターとは別に画像を指定でき、変更・標準に戻す操作は再起動せず反映されます。

対応版の共通処理と変更した画面を確認していますが、長時間利用でのすべての症状の解消を保証するものではありません。再発した場合は、操作手順と設定を添えて教えていただけると助かります。

追加ライブラリについて：191のImage NG修正を選ぶ場合は、添付の haiagaru-image-ng.zip をダウンロードし、展開せずにパッチの追加ファイルへ指定してください。画像取得VPNを選ぶ場合は別の haiagaru-image-vpn-v2.zip が必要です。使わない任意パッチのライブラリは不要です。


### 🐛 Bug Fixes

* separate Wacchoi menus and repair NG editor layout ([c21d00c](https://github.com/areteruhiro/Haiagaru-Morphe/commit/c21d00cc60a8f792aae74096fa0ab6d3e478f31f))

# Haiagaru 1.12.0-dev.10 (2026-10-23)

いつもご報告ありがとうございます。人気レスがあるのに表示されない問題を中心に、タブや長押しメニューの動作を見直しました。

- 「非表示NGのレスを未読件数に含めない」をオンにしたときの処理を軽量化しました。同じスレのURL解析や、NGのないレスの走査を繰り返さないようにしています。
- Haiagaruホーム設定の大きな見出しを通常サイズにし、上部の余白を詰めました。
- 安価（>>数字）が多い本文の表示装飾を軽量化しました。本文や安価リンクの位置は変えず、不要な編集用データの構築を減らしています。
- 人気レスの標準表示が古い判定データで空になる経路を修正しました。後からデータが揃った場合も、スレを切り替えずに再集計します。
- 直接返信数で判定する人気レスは、件数表示や追加フィルターをオフにしていても抽出するよう修正しました。ポップアップ表示のオン／オフは独立したままです。
- ワッチョイ長押しの検索・上4桁NGをオフにしても残る問題を修正しました。個別の非表示設定を、古い表示設定や「追加ツール」より優先します。
- ワッチョイ長押しの検索やID長押しの必死チェッカーから開く場合も、画面ごとのタブ表示設定に従います。
- タブの×は背景をなくし、明暗の縁取りで見分けやすくしました。専用のヘッダーへ配置し、内容と重ならないようにしています。
- エッヂ過去ログ検索の結果を下へ引くと、表示中の条件・ページを更新できます。検索欄に入力途中の内容があっても、表示中の結果の条件を使います。
- 「HTTPをHTTPSに切り替える」が有効でも、hissi.orgのHTTP通信は切り替え対象から除外します。
- 絵文字フォントの読み込みをバックグラウンドへ移し、起動直後に画面が応答しなくなる経路を軽減しました。

191・226・242でパッチ適用と人気レスの回帰テストを確認しています。標準方式の件数と直接返信方式の抽出も実スレで確認しました。ただし、長時間利用での断続的な症状がすべて解消したとは断定できません。もし再発したら、表示方式と人気レスの設定を添えて教えていただけると助かります。

追加ライブラリについて：191のImage NG修正を選ぶ場合は、添付の `haiagaru-image-ng.zip` をダウンロードし、展開せずにパッチの追加ファイルへ指定してください。画像取得VPNを選ぶ場合は別の `haiagaru-image-vpn-v2.zip` が必要です。使わない任意パッチのライブラリは不要です。


### 🐛 Bug Fixes

* reduce dense anchor text decoration cost ([267150e](https://github.com/areteruhiro/Haiagaru-Morphe/commit/267150e96704a358fdc840cd9f4d93847057ff41))

# Haiagaru 1.12.0-dev.9 (2026-10-23)

いつもご報告ありがとうございます。人気レスがあるのに表示されない問題を中心に、タブや長押しメニューの動作を見直しました。

- 「非表示NGのレスを未読件数に含めない」をオンにしたときの処理を軽量化しました。同じスレのURL解析や、NGのないレスの走査を繰り返さないようにしています。
- Haiagaruホーム設定の大きな見出しを通常サイズにし、上部の余白を詰めました。
- 人気レスの標準表示が古い判定データで空になる経路を修正しました。後からデータが揃った場合も、スレを切り替えずに再集計します。
- 直接返信数で判定する人気レスは、件数表示や追加フィルターをオフにしていても抽出するよう修正しました。ポップアップ表示のオン／オフは独立したままです。
- ワッチョイ長押しの検索・上4桁NGをオフにしても残る問題を修正しました。個別の非表示設定を、古い表示設定や「追加ツール」より優先します。
- ワッチョイ長押しの検索やID長押しの必死チェッカーから開く場合も、画面ごとのタブ表示設定に従います。
- タブの×は背景をなくし、明暗の縁取りで見分けやすくしました。専用のヘッダーへ配置し、内容と重ならないようにしています。
- エッヂ過去ログ検索の結果を下へ引くと、表示中の条件・ページを更新できます。検索欄に入力途中の内容があっても、表示中の結果の条件を使います。
- 「HTTPをHTTPSに切り替える」が有効でも、hissi.orgのHTTP通信は切り替え対象から除外します。
- 絵文字フォントの読み込みをバックグラウンドへ移し、起動直後に画面が応答しなくなる経路を軽減しました。

191・226・242でパッチ適用と人気レスの回帰テストを確認しています。標準方式の件数と直接返信方式の抽出も実スレで確認しました。ただし、長時間利用での断続的な症状がすべて解消したとは断定できません。もし再発したら、表示方式と人気レスの設定を添えて教えていただけると助かります。

追加ライブラリについて：191のImage NG修正を選ぶ場合は、添付の `haiagaru-image-ng.zip` をダウンロードし、展開せずにパッチの追加ファイルへ指定してください。画像取得VPNを選ぶ場合は別の `haiagaru-image-vpn-v2.zip` が必要です。使わない任意パッチのライブラリは不要です。


### 🐛 Bug Fixes

* restore popular filters and reduce unread count overhead ([12d3d95](https://github.com/areteruhiro/Haiagaru-Morphe/commit/12d3d95e6fa55bec58a6585b79832c69b3613d4a))

# Haiagaru 1.12.0-dev.8 (2026-10-23)

いつもご報告ありがとうございます。今回はテーマの反映やフィルター、タブ操作を中心に改善しました。

- 人気レスの抽出で上部フィルターが消える問題を修正し、AAなどのボタンの高さ・下枠を揃えました。
- 「フィルターに件数を表示」を初期オフにしました。保存済みの設定は引き継ぎます。
- Haiagaru画面と動画シークバーがChMateのテーマ色を使うよう調整しました。
- ワッチョイ長押しの下4桁検索・上4桁検索・上4桁NGを個別に表示・非表示にできます。
- 必死チェッカーもどき専用ビューアをタブ化の対象に追加し、追加タブの×でそのタブを閉じられるようにしました。
- 必死チェッカーの余分な見出し・スレ立て集計を整理しました。ビューア内の「調整」で文字サイズ・上下余白・操作バーの高さを変更できます。
- MEGAの入力欄と説明を分け、ログイン処理中と接続状態を分かりやすくしました。
- 自作テーマの取り込み・削除の入口を整理しました。
- NGName統合時の削除オプションが操作できない問題を修正しました。
- ツールバーのカスタム画像に「★スレのみ巡回」を追加しました。

191・226・242でパッチ適用・起動・タブ開閉・人気レス抽出を確認し、共通画面は代表の版で画像表示や設定操作を確認しています。長時間利用や実アカウントでのMEGAログインなどは未確認です。人気レスが時々表示されないという報告も、完全解消を断定せず引き続き確認します。

追加ライブラリについて：191のImage NG修正を選ぶ場合は、添付の `haiagaru-image-ng.zip` をダウンロードし、展開せずにパッチの追加ファイルへ指定してください。画像取得VPNを選ぶ場合は別の `haiagaru-image-vpn-v2.zip` が必要です。使わない任意パッチのライブラリは不要です。

[操作案内・詳しい確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.12.0-dev.8/docs/release-next-prerelease.md)

高度なNGの使用例は案内ページに掲載しています。追加ダウンロード資材としては添付しません。


### 🐛 Bug Fixes

* improve theme, filters and native tool tabs ([0259df7](https://github.com/areteruhiro/Haiagaru-Morphe/commit/0259df7b444e9f2f8301344540004c98003584ec))

# Haiagaru 1.12.0-dev.7 (2026-10-22)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.12.0-dev.7/docs/release-next-prerelease.md)

高度なNGの使用例は案内ページに掲載しています。追加ダウンロード資材としては添付しません。


### 🐛 Bug Fixes

* reduce hidden NG unread count overhead ([533ebb2](https://github.com/areteruhiro/Haiagaru-Morphe/commit/533ebb209b5c92eba41ae045cc6a10eba14d9f75))

# Haiagaru 1.12.0-dev.6 (2026-10-22)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.12.0-dev.6/docs/release-next-prerelease.md)

高度なNGの使用例は案内ページに掲載しています。追加ダウンロード資材としては添付しません。


### 🐛 Bug Fixes

* restore popular filters and validate thread refresh ([cadf2f1](https://github.com/areteruhiro/Haiagaru-Morphe/commit/cadf2f11f9540a68dfd6455bde6f59fbec538cc4))

# Haiagaru 1.12.0-dev.5 (2026-10-22)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.12.0-dev.5/docs/release-next-prerelease.md)

高度なNGの使用例は案内ページに掲載しています。追加ダウンロード資材としては添付しません。


### 🐛 Bug Fixes

* link VPN v2 to published prerelease asset ([d08ce69](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d08ce69d0d9838d8cb626786201b7dd4f7668df2))

# Haiagaru 1.12.0-dev.4 (2026-10-22)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.12.0-dev.4/docs/release-next-prerelease.md)

高度なNGの使用例は案内ページに掲載しています。追加ダウンロード資材としては添付しません。


### ✨ New Features

* improve Hissi and popular replies ([9d199da](https://github.com/areteruhiro/Haiagaru-Morphe/commit/9d199da0c599f62b7b7b8d3f0816b956cfce584f))

# Haiagaru 1.12.0-dev.3 (2026-10-22)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.12.0-dev.3/docs/release-next-prerelease.md)


### 🐛 Bug Fixes

* improve history filtering, GIF controls and archive search ([7d8720a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7d8720a6b65a26e8a8f421e22aa968ddb0c2f801))

# Haiagaru 1.12.0-dev.2 (2026-10-21)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.12.0-dev.2/docs/release-next-prerelease.md)


### ✨ New Features

* integrate search tabs and harden dialog navigation ([d85251f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/d85251f4a4cb1f4383999db17d6f356a3940144f))

# Haiagaru 1.12.0-dev.1 (2026-10-21)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.12.0-dev.1/docs/release-next-prerelease.md)


### ✨ New Features

* improve search resume, settings sharing and accessible controls ([fd9def0](https://github.com/areteruhiro/Haiagaru-Morphe/commit/fd9def0b930cc226b4a1bfe27cd085c459c1effa))

# Haiagaru 1.11.2 (2026-10-20)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.11.2/docs/release-1.11.2.md)


### 🐛 Bug Fixes

* distribute a separate VPN library ZIP and clarify optional file selection ([8eabe51](https://github.com/areteruhiro/Haiagaru-Morphe/commit/8eabe51bbc052d7486144210cdc19ab9a37bf053))
* release Haiagaru 1.11.2 optional asset selection hotfix ([ea548fb](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ea548fb7997b96ace1cd58247787d25170972cea))

# Haiagaru 1.11.1 (2026-10-20)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.11.1/docs/release-1.11.1.md)


### 🐛 Bug Fixes

* prevent thread and image crashes and restore archive search scrolling ([ad7d50c](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ad7d50c51621805d31050e768f478b5ab23586ee))
* release Haiagaru 1.11.1 crash and archive search hotfix ([17e9a21](https://github.com/areteruhiro/Haiagaru-Morphe/commit/17e9a21edc77185d6bb723ebbab65c33eb4e74c0))

# Haiagaru 1.11.0 (2026-10-19)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.11.0/docs/release-1.11.0.md)


### ✨ New Features

* release Haiagaru 1.11.0 with advanced NG chain actions ([c069ead](https://github.com/areteruhiro/Haiagaru-Morphe/commit/c069eadbdd8b0c842f9b0b40e1f2b12b82ebde0e))
* support author and reply chains in advanced NG rules ([405533e](https://github.com/areteruhiro/Haiagaru-Morphe/commit/405533ee009e358d35520243a6e63df6c5a41153))

# Haiagaru 1.10.0 (2026-10-19)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.10.0/docs/release-1.10.0.md)


### 🐛 Bug Fixes

* 5chのワッチョイ検索からHissiへの切替を修正 ([809245b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/809245ba5707cde33daedd4fb784fc446dbfe47f))
* BEログインメニューへの画像投稿項目の混入を防止 ([93f203f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/93f203f2ee7031c1a357f78f96d78cea1e4cf59d))
* Composeの起動時クラッシュと本体ライブラリとの衝突を修正 ([2f98772](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2f98772a21f9c46601095b11fb64af8282b6fc28))
* prevent thread resume verifier crashes across supported ChMate versions ([8aeb382](https://github.com/areteruhiro/Haiagaru-Morphe/commit/8aeb382fd4fa9f2a0695f0acbb6a9b3ea680e5e0))
* ワッチョイ全文検索の検索先切替とUIを改善 ([451d6f4](https://github.com/areteruhiro/Haiagaru-Morphe/commit/451d6f4f1f70f7dfd96fbb0d7791933c7b33e33e))
* ワッチョイ長押し検索の設定とDAT取得説明の全文表示を追加 ([7a8ade1](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7a8ade12dfa22152965fff889c342ebd11a1cb8c))
* 投稿検索の設定トグルを即時反映 ([73ee9bc](https://github.com/areteruhiro/Haiagaru-Morphe/commit/73ee9bc37880ea8f0a959f617522472975ddd5f8))
* 設定検索結果からのオンオフと状態反映を改善 ([7515f9b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7515f9bc3547ef5ca05404dedf162e0d743f1a99))

### ✨ New Features

* ComposeとMaterial 3 Expressiveで設定と投稿検索を再構成 ([176b76a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/176b76a0a1b2c52e80c0618dfb035702a20ce447))
* integrate Compose dialogs, site cards and optional assets ([52c0f2e](https://github.com/areteruhiro/Haiagaru-Morphe/commit/52c0f2e9d54adebdec088fdee4a3ebf703da07cb))
* release Haiagaru 1.10.0 with verified resume crash fixes ([82209b9](https://github.com/areteruhiro/Haiagaru-Morphe/commit/82209b9720050b21f5bbcd69724cc22775baec8d))

# Haiagaru 1.10.0-dev.3 (2026-10-19)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.10.0-dev.3/docs/release-1.10.0-dev.3.md)


### 🐛 Bug Fixes

* ワッチョイ全文検索の検索先切替とUIを改善 ([451d6f4](https://github.com/areteruhiro/Haiagaru-Morphe/commit/451d6f4f1f70f7dfd96fbb0d7791933c7b33e33e))
* ワッチョイ長押し検索の設定とDAT取得説明の全文表示を追加 ([7a8ade1](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7a8ade12dfa22152965fff889c342ebd11a1cb8c))
* 投稿検索の設定トグルを即時反映 ([73ee9bc](https://github.com/areteruhiro/Haiagaru-Morphe/commit/73ee9bc37880ea8f0a959f617522472975ddd5f8))

### ✨ New Features

* integrate Compose dialogs, site cards and optional assets ([52c0f2e](https://github.com/areteruhiro/Haiagaru-Morphe/commit/52c0f2e9d54adebdec088fdee4a3ebf703da07cb))

# Haiagaru 1.10.0-dev.2 (2026-10-19)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.10.0-dev.2/docs/release-1.10.0-dev.2.md)


### 🐛 Bug Fixes

* Composeの起動時クラッシュと本体ライブラリとの衝突を修正 ([2f98772](https://github.com/areteruhiro/Haiagaru-Morphe/commit/2f98772a21f9c46601095b11fb64af8282b6fc28))

# Haiagaru 1.10.0-dev.1 (2026-10-19)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/1.10.0-dev.1/docs/release-1.10.0-dev.1.md)


### 🐛 Bug Fixes

* 5chのワッチョイ検索からHissiへの切替を修正 ([809245b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/809245ba5707cde33daedd4fb784fc446dbfe47f))
* BEログインメニューへの画像投稿項目の混入を防止 ([93f203f](https://github.com/areteruhiro/Haiagaru-Morphe/commit/93f203f2ee7031c1a357f78f96d78cea1e4cf59d))
* 設定検索結果からのオンオフと状態反映を改善 ([7515f9b](https://github.com/areteruhiro/Haiagaru-Morphe/commit/7515f9bc3547ef5ca05404dedf162e0d743f1a99))

### ✨ New Features

* ComposeとMaterial 3 Expressiveで設定と投稿検索を再構成 ([176b76a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/176b76a0a1b2c52e80c0618dfb035702a20ce447))

# Haiagaru 1.9.3 (2026-10-19)

[修正内容・操作案内・確認範囲](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.9.3.md)


### 🐛 Bug Fixes

* remove timezone suffix from patches-bundle-1.9.0.json metadata ([adfdb78](https://github.com/areteruhiro/Haiagaru-Morphe/commit/adfdb7876174d47551e66bead5b82ec449fec153))
* remove timezone suffix from patches-bundle-1.9.0.json metadata ([9b1cdf0](https://github.com/areteruhiro/Haiagaru-Morphe/commit/9b1cdf0edf81440c414ecaded91399ddc26cf7d7))
* remove timezone suffix from patches-bundle-pre.json metadata ([da518e5](https://github.com/areteruhiro/Haiagaru-Morphe/commit/da518e5d41c448b179077dea7148d657fb918621))
* remove timezone suffix from patches-bundle-pre.json metadata ([ed38a1a](https://github.com/areteruhiro/Haiagaru-Morphe/commit/ed38a1a0c8f66d075e58103a15d08bf903310c38))
* remove timezone suffix from patches-bundle.json metadata ([da33fa0](https://github.com/areteruhiro/Haiagaru-Morphe/commit/da33fa0b4ae299c729412b642355fb98e2c90ae8))
* remove timezone suffix from patches-bundle.json metadata ([8f577cf](https://github.com/areteruhiro/Haiagaru-Morphe/commit/8f577cf66155c7ace4bb6b796782ad45add485f7))
* validate release metadata timestamps without DateTime coercion ([dff1f51](https://github.com/areteruhiro/Haiagaru-Morphe/commit/dff1f5159a5a22316bc7a912ba40289cff2941de))
* コピペ省略2の変更後に再起動と設定保存を案内 ([a755e52](https://github.com/areteruhiro/Haiagaru-Morphe/commit/a755e52d5e13f7d7fa9d505849b153580afe8735))
* ツールバーの表示チェックとローカルバックアップ設定の反映を修正 ([e50c707](https://github.com/areteruhiro/Haiagaru-Morphe/commit/e50c707e677bd3e14927c365fe73b6014fcb8f3c))

# Changelog

> Haiagaru for Morphe
> Format inspired by Morphe patches CHANGELOG.
> 公開済みGitHub Releasesと照合し、プレリリースを含む履歴を補完しています。
> 各版の記載は当時の変更内容です。後続版の修正や現在の動作保証とは区別してください。

## 1.9.2 (2026-10-19)

**Channel:** Stable（正式・プレとも同じMPP）

* DAT落ちスレを非表示の修正版です。ネイティブのDAT落ちフラグが未更新でも、公式5chの過去ログ格納済み表示を確認して補完します。設定切替・判定完了時にHOMEの未読／履歴／スレ一覧を再描画します。
* オフ時の表示復元と元リスト保持を改善。ログ・履歴・ネイティブ状態は変更しない。
* [操作・判定条件・確認範囲](docs/release-1.9.2.md)。

## 1.9.1 (2026-10-19)

**Channel:** Stable（正式・プレとも同じMPP）

* エッヂのKyodemo検索で投稿ID／ワッチョイ上4桁／下4桁を選択。ヘッダーのみを照合し、本文引用を除外。大小文字・記号を保持し、部分一致・全体指定・空欄に対応。
* 結果へIDとワッチョイを併記。検索条件を履歴・バックグラウンド・再開へ引き継ぎ、旧エッヂ履歴はID検索として扱う。
* 検索中の通知から戻った際に、キーワード・日付・板・照合対象・走査／通信上限を復元するよう修正しました。画面の再作成時も入力内容を保持し、通知を押しただけで再検索は開始しません。
* [操作・確認範囲](docs/release-1.9.1.md)。

## 1.9.0 (2026-10-19)

**Channel:** Stable（正式・プレの取得先を同じAndroid向けMPPへ更新）

[正式1.7.1からの追加機能・注意事項](docs/release-1.9.0-from-1.7.1.md) ／ [プレ1.8.15からの差分・操作・確認範囲](docs/release-1.9.0.md)。未公開の1.8.16候補と、その後の追加修正を統合。

* 四文字固定・必須解除、Hissi部分一致、KyodemoのエッヂID・スレ名・各レス本文検索。スレ名は検索語付き板一覧から取得。404未収録は継続。走査上限は初期100・最大10,000、通信回数上限は別指定（0＝無制限、開始／再開ごと）。
* 検索履歴・結果内検索・選択削除、保持設定、検索データのMEGA／ローカルバックアップ。ZZZSearch／エッヂの表示を個別設定。
* 追加機能34項目の設定一覧、レス項目の個別表示、表示優先順位修正、設定内ジェスチャー。上／下検索の矢印、★スレ説明、エッヂ記者IDの表示先を独立設定。
* DAT落ち非表示、242のスレ順キーワード・HOME更新時の並び保持。
* 人気レス、X軽量化・カード、動画速度、直接動画URLサムネイルと別プロセス解析。
* アーカイブ日時順、関連次スレ、復元DAT行、Talkのポップアップ・画面復帰補正。
* versionCode初期値2,100,000,000。対応191／226／242 dev。任意パッチの選択を維持。既知の制限と未確認範囲は上記案内へ記載。

## 1.8.16 (2026-10-18、公開取り下げ)

**Channel:** Draft（未公開候補。内容は1.9.0へ統合）

[正式版1.7.1からの変更](docs/release-1.8.16-from-1.7.1.md) ／ [プレ版1.8.15からの変更・注意事項](docs/release-1.8.16.md)。

* **導入:** versionCodeの初期値を最大2,100,000,000に変更。低いコードのAPKへの通常上書きはできなくなるため、必要ならパッチ適用前に解除してください。対応は191／226／242 devで、241／243の互換化ではありません。
* **検索履歴:** 上／下4桁の保存履歴を条件・ID・スレ名・本文で検索可能に。保存結果だけの絞り込みも追加。空白区切りAND・大文字小文字を区別しない文字列検索で、追加通信は行いません。

* **ChMate:** Talkのスマホ表示で「あぼーん」やレス参照をタップしても本文が表示されない問題を修正。広告余白の削除対象からレスポップアップ領域を除外します。Mi Note 10の242 devで原因と一時補正を確認。
* **ChMate:** Talkの初回DAT取得でスレ画面を開き直す際、元画面の終了前に標準の履歴復帰用Intentを返すよう補正。「戻る→進む」の初回復帰を改善します（実機の通し確認は継続中）。

### 1.8.16の統合内容

* **ワッチョイ検索の保持・バックアップ:** 履歴件数／合計容量／1件容量・結果数・文字数、取得ページ容量・再利用時間を任意指定可能に（0は無制限）。MEGA／ローカルZIPに検索履歴・保存結果と取得ページを個別選択できる対象として追加（初期オフ）。

* **ワッチョイ検索履歴:** 上／下4桁の条件・結果を最新20件まで保存し、通信なしの結果表示・同条件再検索に対応。履歴保存オン／オフと履歴・取得ページの個別削除を追加。取得ページはアプリ内ファイルに保持（24時間再利用・16MiB上限）、保存結果は別枠で保持。

* **ワッチョイ検索:** 上・下4桁検索に通知付きバックグラウンド実行を追加（初期オフ）。画面の再表示で結果・進捗を再接続し、通知から停止・再表示可能に。上4桁検索を長押しメニューへ追加し、ツールバー・長押しメニューの上／下4桁をそれぞれ表示切替できる設定を追加。

* **人気レス表示:** 暗色背景では白文字へ変更。行タップで元スレの該当レスへ移動できるようにし、本文変換・集計をバックグラウンド化。

* **人気レス:** 直接返信数で人気レスを判定して別ポップアップに表示する任意設定を追加（初期オフ、閾値初期3）。返信の連鎖は加算せず、同一レスからの重複アンカーは1件として集計。元スレのフィルタ・表示位置・既読数の変更処理を呼びません。

* **検索結果:** ワッチョイ4桁検索の「未取得スレを開く」に、取得済み投稿者ページのスレ名・書き込み本文を表示。追加のスレ通信は行わず、本文未掲載時はその旨を案内。

* **検索:** ワッチョイ4桁検索のZZZSearchをアプリ内表示に変更。検索文字列の引継ぎ、ページ履歴の戻る、外部ブラウザへの切替に対応。

* **統合:** 他チャットの変更を単一のパッチバンドルへ集約。主開発先と検証状況は [統合状況](docs/integration-status.md) を参照。
* **動画:** 再生速度を0.5〜2倍で切り替え、画面長押し中だけ2倍速に。
* **X:** URL解析の再利用、不要な本文再設定の抑制、関連行だけの更新と完了通知の集約。任意のカード表示と返信・リポスト・いいね・リンクコピー欄を追加。
* **検索:** エッヂの次スレ検索にタイトル変更後の関連候補を追加。ワッチョイ上／下4桁検索の板選択・カレンダー・折り畳み・全対応板選択・再開機能を統合し、標準ツールバー設定に検索項目を追加。
* **保存:** スレッドアーカイブ一覧にスレ作成日時・保存ファイル更新日時の昇順／降順を追加。
* **履歴:** 閲覧履歴の全期間指定で、時刻が欠落した古い履歴も板別にまとめる対象へ。
* **メニュー:** 追加レスメニューの配置と242のワッチョイ表示設定を反映。書き込みメニューの追加3項目を個別に表示可能に。
* **修正:** 既読スレ削除ジェスチャーの画面探索、投稿者強調時の不要な再レイアウト、Kyodemoのテーマ属性を補正。
* **復元ログ:** 改行までゼロ埋めされたDAT行によって取得件数が1件不足し「未読1」が残るケースを補正。元DATを保存してバイト数とレス番号を維持。一般の未読不整合すべてを解決するものではありません。

## 1.8.15 (2026-10-18)

**Channel:** Prerelease

1.8.14からの変更です。[更新内容・注意事項](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.15.md)をご覧ください。

* **ChMate:** 191／226／242 dev： 板をまたいだお気に入りを集める「★スレ」HOMEタブを追加。
* **ChMate:** 191／226／242 dev： 投稿者強調の登録対象ごとに12色から背景色を選択可能に。
* **ChMate:** 191／226／242 dev： 更新ボタン長押しの既読スレ削除をオン／オフ可能に（初期オン）。
* **ChMate:** 191／226／242 dev： 外部板の名前／URL編集で、板名・URLを検索可能に。
* **ChMate:** 191／226／242 dev： レス保存・過去レス閲覧のアイコンをMaterial Iconsベクターへ変更。
* **ChMate:** 191／226／242 dev： レス長押しメニューのHaiagaru項目に保存済みの並び順を適用。242 devのワッチョイ項目も個別表示設定に従うよう修正。
* **ChMate:** 191／226／242 dev： 分割プレビューの対象時間を1つの「分:秒」入力欄に統一。
* **ChMate:** 191／226／242 dev： ローカル自動バックアップを追加（初期オフ）。起動・復帰時と画面表示中に期限を確認。保存先・間隔・保持件数・保存対象を設定可能。バックアップ／復元の進捗表示も追加。
* **ChMate:** 191／226／242 dev： 長押しコピー時のアンカー操作優先をオン／オフ可能にし、選択状態の再設定・長押し再試行を追加。

* **ChMate:** 191／226／242 dev： 板のスレ一覧の更新／巡回ボタンが反応しなくなる問題を全対応版で確認。ツールバーの共用Viewをタップ可能にしてしまう登録処理を廃止し、不要な画面生成時フックも削除。既読スレ削除の長押しは標準イベント経路を使用します。

## 1.8.14 (2026-10-18)

**Channel:** Prerelease

1.8.13からの変更です。[更新内容・注意事項](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.14.md)をご覧ください。

* **ChMate:** 191／226／242 dev： Haiagaru設定を目的別カテゴリへ整理。個別オプション検索・検索結果からの移動・直前画面への戻る操作に対応。変更を自動保存し、有効な数値だけ反映します。選んだカテゴリを遅延生成・再利用して初期表示を軽量化。
* **ChMate:** 191／226／242 dev： 既読スレ削除の候補を「一度読んだスレ」へ変更。未読が残るスレも候補に含み、未読件数を併記します。未閲覧・巡回取得のみのスレを除外し、表示対象とDBの閲覧記録を照合します。選択した履歴・取得済みログの削除は元に戻せません。
* **ChMate:** 226／242 dev： スレ立て時にスレURLがまだない場合も板URLからコマンド候補を判定し、「コマンド（カスタム）」になる問題を修正。通常返信のコマンドボタン非表示は維持。
* **ChMate:** 191／226／242 dev： 外部板編集でエンジン内部のフラグだけに依存せず登録板を検出。「BBSMENUの板も表示」を追加し、見つからない登録板も編集可能に。
* **ChMate:** 191／226／242 dev： 5chのスレ立て送信直前に保存済みBE情報で自動ログインし、成功後にログアウトする任意設定を追加（初期オフ）。認証失敗時は送信停止。スレ立て失敗時はログインを維持するため返信前に手動ログアウトしてください。UPLIFTは変更しません。

* **ChMate:** 226 dev： 板のスレ一覧の更新／巡回ボタンが反応しなくなる原因となる、ツールバー内部の共用Viewへの長押しリスナー登録を削除。既読スレ削除の長押しは標準のイベント経路で処理します。

* **ChMate:** 191／226／242 dev： レスのツールバー設定にHaiagaru独自項目を登録し、個別の表示切替を反映。226では「ここまで読んだ」をオフにすると独自項目が消える分岐も修正。設定候補の同一ID重複を除去し、標準の共有先5枠を番号で区別します。

## 1.8.13 (2026-10-18)

**Channel:** Prerelease

1.8.12からの変更です。[更新内容・注意事項](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.13.md)をご覧ください。

* **ChMate:** 通常の返信画面からコマンドボタンを削除。スレ立て画面では引き続き利用できます。外部板の認証処理は維持します。

* **ChMate:** 巡回画像自動保存を起動時・手動・定期巡回で利用できるよう改善。有効な保存条件がある場合、その巡回の本文取得を有効にします。標準設定は書き換えず、画像の絞り込み・保存先・重複取得防止を維持します。本文の通信量も増える場合があります。191／226／242 dev対応。

* **ChMate:** 板のスレ一覧に「既読スレをすべて削除」ジェスチャーと、更新ボタン長押しを追加。取得済み・未読0件の候補を確認画面で個別チェック／解除・全選択／解除し、選択分の履歴とログだけを削除できます。削除直前に未読状態を再確認します。191／226／242 dev対応。

* **ChMate:** HOMEの「未読」で、選択した並び順にかかわらず板ごとに並ぶ問題を修正。「閲覧履歴を板ごとにまとめる」の対象判定を訂正し、未読・書き込み履歴などには適用しないようにしました。191／226／242 dev対応。

* **ChMate:** 追加ツールバー4アイコンをGoogle Material Iconsのベクターに統一。Haiagaru設定の「ツールバー表示・追加アイコン」で項目別の表示オン／オフ、端末画像への変更・標準画像への復帰に対応しました。変更後は再起動が必要です。191／226／242 dev対応。

## 1.8.12 (2026-10-17)

**Channel:** Prerelease

1.8.11からの変更です。[更新内容・注意事項](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.12.md)をご覧ください。

* **ChMate:** コマンド候補を拡充。5chのID・SLIP・どんぐり設定と名前欄用コマンド、おーぷん2chの自演防止・アク禁／解除に対応。投稿先とスレ立て／返信で候補を切り替え、板・候補ごとに編集内容を保存します。エッヂの識別表示コマンドも継続対応。5chのSETTING.TXTを手動取得して確認できます（読み取り専用、自動挿入なし）。したらば／AfternoonTeaは自由入力と仕様案内です。191／226／242 dev対応。

* **ChMate:** レスアーカイブを保存日時／投稿日時それぞれの昇順・降順で並び替える「並び順」を追加。保存用スレ・従来の保存レス一覧の両方に対応し、並び順を記憶します。投稿日時を判定できないレスは末尾へ表示します。
* **ChMate:** アーカイブ一覧の「レスのアーカイブを開く」がステータスバーに重なる問題を修正。保存レスの詳細に「ヘッダー＋本文をコピー」を追加しました。URLコピーも引き続き利用できます。
* **ChMate:** 動画コントロール表示中に別ウィンドウへフォーカスが移ると、スワイプジェスチャーが無効になる問題を修正。動画画面または自身のコントロールがフォーカスを持つ場合に実行し、バックグラウンドでは抑止します。シークバー・ボタンのタッチ処理は維持。
* **ChMate:** X投稿プレビューの本文更新が標準TextViewの結合フックへ再入し、StackOverflowErrorでクラッシュする問題を修正。191実機ログで確認した再帰を共通処理で防止し、226／242にも適用。Android上で結合フック再入・折りたたみ・行再利用・例外後の復帰を含む50チェックを確認しました。

## 1.8.11 (2026-10-17)

**Channel:** Prerelease

1.8.10からの変更です。操作方法・初期値・検証範囲は[1.8.11の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.11.md)をご覧ください。

* **ChMate:** 対応済み動画のサムネイルを時系列分割（時刻付き）で生成する設定を追加。分割数は1〜64枚から数値指定でき、対象の最低動画時間を分・秒で指定できます。分割用の追加取得をWi-Fi接続時だけに制限可能。初期状態はオフ、4枚・1分以上・Wi-Fiのみ。容量・取得時間制限を維持し、YouTube公式プレイヤーや保護動画は対象外です。
* **ChMate:** 「投稿者を強調」のクリックをネイティブレスメニューから正しく処理するよう修正。191／226／242 devで条件選択・登録・名前欄への強調反映を確認しました。
* **ChMate:** 242 devの通常のレス長押しメニューにもレス保存・過去レス一覧の項目を追加。別形式のメニューにしか出ない問題を修正しました。
* **ChMate:** レス長押しのアイコンメニューで長い追加項目が省略されないよう、表示名を「レスを保存」「投稿者を強調」に調整しました。操作内容は変わりません。
* **ChMate:** 191 devのレス本文長押しで「このレスをアーカイブに保存」「過去レスを見る」が出ない場合を修正。標準メニュー生成の分岐で追加処理が飛ばされないようにし、両項目にアイコンも追加しました。
* **ChMate:** 5chのIDなしレスを「あぼーん」行を残さず隠す任意設定を追加（初期オフ、191／226／242 dev）。取得済みの同一スレに通常のIDがある場合のみ適用し、全レスIDなしのスレ・削除済み／システム投稿・他掲示板は対象外です。Haiagaru設定の「NG・省略」から変更し、スレを開き直すと反映します。
* **ChMate:** imgpileのAPI不要方式とSendvidを標準添付の送信先に追加。既存の本文URL挿入・標準履歴記録へ接続。imgpile Web方式は100MB、API方式は97MBと区別。サイトのアクセス確認は回避しません。実サイトでの送信成功は未確認です。
* **ChMate:** imgbox／imgpileの保存済み管理情報から、選択・確認付きのサーバー一括削除を追加。中止と成功／失敗／未処理の集計に対応。画像単位の権限と明示的な削除応答を確認できない場合は停止。imgboxの現行実フォームと実削除は未確認です。
* **ChMate:** SS速報VIPの過去ログdat自動取得に対応。DAT経路にホスト名 `{$host}` と、`{$key:0:4}`／`{$key:0:5}` などの変数の部分取り出しを追加。191／226／242 dev対応。
* **ChMate:** アップロード先設定の長い説明を短縮し、「使い方・制限を見る（GitHub）」から専用READMEを開くよう変更。
* **ChMate:** 外部板の認証案内で元の書き込みエラーを確認しづらい問題を改善。案内画面にもエラー全文を表示し、認証コードのコピー（判別できない場合は全文コピー）と範囲選択を追加しました。コピーでは画面を閉じず、認証ページへの移動はユーザー操作で行います。
* **ChMate:** 「長押しコピー」がONでもレスメニューが開く問題を修正。本文のコンテキストメニューを抑え、親ビューによるタッチ中断も防いでAndroid標準の範囲選択・コピーへ渡します。通常のスクロールとOFF時のレスメニューは維持します。191／226／242 dev対応。
* **ChMate:** スレ内ツールバー設定に「長押しコピー」を追加。タップごとに本文の直接選択をON／OFFし、Haiagaru設定と連動して状態を保存します。ON時だけ本文の既存長押しメニューを抑制、OFF時は元のリスナーへ戻します。191／226／242 dev対応。
* **ChMate:** 本文の直接選択・コピーをオンにしても標準の選択メニューが抑制される可能性がある処理を補正。オンの間はAndroid標準の選択メニューを使い、オフでChMateの元のコールバックへ戻します。191／226／242 dev対応。
* **ChMate:** SendvidのAPIキー不要・動画Web送信画面を追加。アップロード先設定から公式サイトを開き、動画選択・送信後の共有URLをコピーして本文へ貼り付けできます。Cookieを保持し、共有URLのコピー対象から削除用リンク・秘密のクエリを除外します。匿名投稿の削除リンクはサイト上で別途保存してください。191／226／242 dev共通。実サイトへの送信・削除は未検証です。
* **ChMate:** imgpileのAPIキー不要Web送信画面を追加。アプリ内で公式サイトを操作し、Cookieとサイトの履歴を保持して匿名アップロードの削除にも使用できます。直接URLは選択してコピー・本文へ手動貼り付け。API送信は従来どおり利用可能です。説明を公式仕様に合わせ、imgboxは10MB・固定帯域幅上限なし（濫用時を除く）・匿名管理リンク、imgpileは97MB・規約に沿うNSFW許可と案内。WebViewでの実送信／削除確認は未完了です。
* **ChMate:** imgbox／imgpileの送信成功時に削除・管理情報を保存し、標準アップロード履歴の︙と送信先設定から管理ページを開く項目を追加。確認付き一括削除も別途追加しましたが、過去分の管理情報は復元できません。Imgur一括削除へ他サイトの削除キーを渡さない検査も追加。191／226／242 dev対応。
* **ChMate:** レス本文を直接長押しして、一部を範囲選択・コピーする設定を追加。Haiagaru設定の「スレ・スレ一覧の表示」からオン／オフできます（初期オフ）。オン時も短いタップは従来のリンク処理を使い、レス番号・ヘッダーのメニュー操作は変更しません。191／226／242 dev対応。
* **ChMate:** 画像・動画のアップロード先を切り替える設定を追加。従来のImgurに加え、画像専用のimgboxと、公式APIキーを使うimgpileへ送信できます。画像／動画で別々に指定でき、書き込み画面の︙からも変更可能。191／226／242 dev対応。失敗時の他サイトへの自動転送は行いません。
* **ChMate:** エッヂのスレ一覧で、取得済みの記者IDをスレ番号から表示時にも補完するよう改善。既存のスレNG登録・有効／無効・非表示判定は変更しません。191／226／242 dev対応。記者IDを一度も取得していないスレは対象外です。
* **ChMate:** ローカル／MEGAバックアップの「NG設定」に高度なNGルールを追加。「設定」を選ばなくてもスクリプト・板指定・有効／無効を保存・復元できます。スクリプト内のパッケージ名は書き換えません。
* **ChMate:** 標準の自動巡回間隔に5分・10分を追加。自動巡回予約に限って15分へ補正される処理を調整し、指定した分数で予約します。既存の巡回対象・通信条件・停止設定は保持します。Androidの省電力制御などによって実行が遅れる場合があります。191／226／242 dev対応。

* **ChMate:** スレ立てのワッチョイコマンド候補を初期3行に変更。自由入力を含め改行に対応し、同じコマンドを再追加できない制限を解除しました。候補は編集・保存可能で、異なる同系統設定の混在チェックは維持します。191／226／242 dev対応。

* **ChMate:** X投稿プレビューの端末内キャッシュを追加。一度取得した本文は再起動後やオフラインでも再利用します。保持は取得から7日、最大128投稿／16MiB。「画像・動画・X／Twitter」設定から削除できます。投稿の編集・削除が即時反映されない場合があります。画像・動画ファイルの保存とは別で、191／226／242 dev対応。

* **ChMate:** スレアーカイブの元URL確認・コピーを追加。アーカイブ一覧／Haiagaru設定から開けます。今後の保存時は元URLを別途記録し、MEGA・ローカルバックアップの「スレのアーカイブ」に含めて復元します。既存分は保存情報から特定できる場合のみ復元し、不明な場合は手動登録できます。通常のローカルアーカイブ表示・DAT／IDXは変更しません。

* **ChMate:** コピー履歴・分類を追加。ChMate内でコピーした本文を最新100件まで保存し、検索・再コピー・分類の作成／変更／絞り込み・削除ができます。Haiagaru設定の「履歴・保存件数」と書き込み画面の︙から開けます。記録は初期オフ。他アプリのクリップボードは監視しません。191／226／242 dev対応。

* **ChMate:** 内部動画ビューアの︙に「動画を保存」を追加。再生中の直接MP4をDownload/Haiagaruへ保存し、画面を閉じてもAndroid標準のダウンロード機能で取得を継続します。保存前に通信量の確認を表示し、Android 6〜9では必要な保存権限を要求します。YouTube公式プレイヤーは対象外です。
* **ChMate:** 通常画面の閲覧履歴を最近閲覧した板ごとにまとめて表示。板名・日付の区切りを挟まず、板内も閲覧が新しい順に並べます。初期対象は2日前の午前0時以降で、対象日数（0で全期間）とオン／オフを設定できます。ポップアップの「最近見たスレ」や保存履歴は変更しません。191／226／242 dev対応。
* **ChMate:** 投稿者の強調を追加。スレ主・ID・ﾜｯﾁｮｲ・ﾜｯﾁｮｲ下4桁・トリップから条件を選び、スレ／板／すべての板を対象に背景色と太字で表示します。レス長押しから登録でき、Haiagaru設定で全体・登録ごとのオン／オフ、色変更・削除ができます。NGや保存DATは変更しません。
* **ChMate:** X投稿プレビューに「全文表示」と「折りたたむ（タップで開閉）」の設定を追加。折りたたみ中の本文取得は展開するまで待ち、「投稿を開く」は開閉とは別に元の投稿を開きます。
* **ChMate:** Xプレビューの再取得と行の再利用時の更新処理を改善。取得後の行の高さ変更では表示位置を補正し、キャッシュ済み本文は行の計測前に反映します。
* **ChMate:** 226 devのタブレットモードで選択中のタブを閉じた際、残る右隣のタブ（右隣がなければ左隣）を選択するよう修正。残りタブがあるのに未選択になる状態を防ぎます。非選択タブを閉じる場合は表示中のスレを維持します。

## 1.8.10 (2026-10-17)

**Channel:** Prerelease

* **ChMate:** 名前付きの保存用スレを複数作成し、レスの保存先を選択できるようにしました。異なる元スレのレスもまとめて保存でき、「過去レスを見る」からオフラインで連続閲覧・名前変更・レス単位の削除が可能です。
* **ChMate:** 191 devの通常のレス長押しメニューにも、レス保存・過去レス閲覧を追加。226／242 devも対応し、従来の保存レスは保持します。
* **ChMate:** 保存用スレの名前・保存レスも、ローカル／MEGA共通のバックアップ・復元対象に含まれます。対象名を「レスのアーカイブ・保存用スレ」と明記しました。
* **ChMate:** 226 devのタブレットモードで、タブ一覧の反映中に選択位置を書き戻さないよう補正。例外時も元の抑制状態に戻します。
* **ChMate:** 対応は191 dev／226 dev／242 dev。画像・動画ファイル自体のアーカイブは含みません。詳細・検証範囲は[1.8.10の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/release-1.8.10.md)をご覧ください。

## 1.8.9 (2026-10-17)

**Channel:** Prerelease

* **ChMate:** 1.8.8に未収録だった外部板のアプリ内認証支援を追加。書き込み画面の︙から認証ページを開き、明示的な操作でその板のHTTPS通信へCookieを反映。認証要求の検出時にも案内し、自動再投稿はしません。
* **ChMate:** 「設定 → 掲示板／BBSMENU」に登録した外部板の名前・URL編集を追加。ブックマーク・ログ・NGの識別情報を維持し、変更後はアプリの再起動で反映します。
* **ChMate:** パッケージ名変更パッチで、後から追加された設定画面の起動先も書き換えるよう修正。
* **ChMate:** 対応は191 dev／226 dev／242 dev。実サイトの認証コード入力・投稿成功は未検証です。詳細は[1.8.9の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/release-1.8.9.md)をご覧ください。

## 1.8.8 (2026-10-17)

**Channel:** Prerelease

* **ChMate:** 対応対象を191 dev／226 dev／242 devに整理。241と243 devをパッチの対応一覧から除外。
* **ChMate:** Haiagaru設定を10カテゴリに分類し、項目名・説明の検索、全開閉に対応。既存の設定値・保存キーは維持。
* **ChMate:** 標準の画像アップロード履歴の︙に「新しい順（降順）」と、選択・確認付きの「サーバーから一括削除」を追加。サーバー削除は取り消せません。
* **ChMate:** 画像キャッシュサイズに4／8／16／32／64／128／256GBを追加。空き容量・標準のキャッシュ整理処理は引き続き適用。
* **ChMate:** スレタイの複数キーワード・URLで絞り込む巡回画像自動保存を追加（初期OFF）。標準巡回の本文取得に連動し、画像キャッシュ／Downloadのスレ別フォルダを選択可能。242のURL取得結合先も実行検証で補正。
* **ChMate:** Android標準のファイル選択から自作テーマを複数取り込み可能に。画像素材付きフォルダと同名ファイルの置換確認に対応。Android/dataの手動操作・全ファイルアクセス権限は不要。
* **ChMate:** 動画専用ビューアに左上下スワイプの明るさ、右上下スワイプの音量、左右ダブルタップの巻き戻し／早送りを追加（各操作は初期OFF）。YouTubeは公式埋め込みプレーヤーでのアプリ内表示に対応。システムの戻るは1回で終了。
* **ChMate:** X／Twitterの公開投稿URLから投稿者・本文・日時をレス内に追加表示する任意設定を追加（初期OFF・追加通信あり）。元DATやNG判定は変更しません。
* **ChMate:** スレ立て画面に掲示板別の編集可能なコマンド候補を追加。5ch／エッヂを自動判定し、選択内容を本文へ挿入。自動送信はしません。
* **ChMate:** ワッチョイ長押しに「下4桁で検索」を追加。226のNG編集ジェスチャー名表示と、右上の「非表示NGを表示」を隠す任意設定も追加。
* **ChMate:** エッヂ過去ログ検索の検索欄・検索結果の文字倍率を個別設定可能に。検索欄を折りたたんで結果を広く表示する設定を追加。
* **ChMate:** レス単位アーカイブの保存・一覧・オフライン閲覧を追加。従来のスレ全体保存は維持。
* **ChMate:** ローカル／MEGAのバックアップ対象にDAT、レス・スレアーカイブ、フォント・テーマ・追加設定・標準画像アップロード履歴を追加。ZIP全体の32MiB上限を撤廃し、順次読み書き。旧JSON復元も維持。
* **ChMate:** MEGA復元元の一覧選択、端末ごとの上書き、照合成功後の旧ファイル完全削除オプション（初期OFF）を追加。ファイル名・一覧日時は端末のタイムゾーンで表示。
* **ChMate:** 認証情報・通常WebView Cookie・MEGAセッションと、同一インストール専用の暗号化済みデータを別々の初期OFF項目として追加。認証情報を含むバックアップは厳重な保管が必要。Keystore秘密鍵は保存しません。
* **ChMate:** 191 devの板・スレ取得で、接続できない先頭IPの待ちを避けるTCP競合接続（約250ms後に別候補・初期ON）と、進捗通知の軽量化・任意の通信全体上限を追加。報告された停止の解消や一定の取得時間を保証するものではありません。
* **ChMate:** 詳細・初期設定・検証範囲は[1.8.7からの更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/dev/docs/release-1.8.8.md)をご覧ください。開発途中の外部板認証・登録板編集は今回の公開に含みません。

## 1.8.7 (2026-10-16)

**Channel:** Prerelease

* **ChMate:** 191 devの本文一部選択からのWeb検索を別タスクで開くよう変更。検索先がHaiagaruのタスクに残る問題への対策。
* **ChMate:** 191／226 devの設定画面右端に出る区切り線と、226 devの上部フィルタ非表示が反映されない問題を修正。
* **ChMate:** 191／226／241／242のスレタイ行間を補正。105%以上で上側の余白だけが増える問題を修正。
* **ChMate:** Imgur投稿一覧を閉じる際の通信解放によるクラッシュ、動画処理完了判定を修正。標準アップロード履歴への保存とアップロード元スレの記録・表示をそれぞれオン／オフ可能に。
* **ChMate:** 動画専用ビューアを初期未選択のパッチへ変更し、ChMateのジェスチャー設定との連携を追加。
* **ChMate:** 詳細・検証範囲・注意事項は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.7.md)をご覧ください。

## 1.8.6 (2026-10-16)

**Channel:** Prerelease

* **ChMate:** 動画専用ビューアを追加。再生・シーク、画面タップによる操作パネルの表示切替、︙から外部アプリ起動・URLコピー・再読込・回転に対応。設定でオン／オフ可能。
* **ChMate:** Imgurアルバム内のMP4取得、独立した投稿一覧・サムネイル・URLコピー・確認付き選択削除、アップロード後の処理待ち時間設定を追加（Imgurログインパッチ選択時）。
* **ChMate:** Google認証からImgurへの復帰とセッションCookie更新を改善。ジェスチャーにNG編集を追加し、設定画面の戻る動作・自動スクロールボタンの視認性を修正。
* **ChMate:** MEGA同期を初期未選択のパッチオプション化。Android 7.0以降が必要と明記し、ローカルバックアップ・復元は維持。
* **ChMate:** 詳細・検証範囲・注意事項は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.6.md)をご覧ください。

## 1.8.5 (2026-10-16)

**Channel:** Prerelease

* **ChMate:** 「書き込んだスレ」の表示数が242で10件に固定される問題を含め、191／226／241／242で件数設定を反映。0は無制限。
* **ChMate:** 書き込み履歴の保存数・無制限保存、閲覧スレ履歴の保存数と自動整理停止、最近見たスレの表示数、検索履歴の保存数を設定可能に。
* **ChMate:** 表示数と保存数は別設定。削除済み履歴の復元ではなく、無制限保存では容量・負荷増加に注意。
* **ChMate:** 詳細は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.5.md)をご覧ください。

## 1.8.4 (2026-10-16)

**Channel:** Prerelease

* **ChMate:** 初期未選択の「Imgurログインアップロード（開発中）」パッチを追加。アプリ内Webログインでアカウント送信し、失敗時に匿名送信へ切り替えない方式に。
* **ChMate:** 191 devの下4桁NG登録で通常タップが長押し用メニューに吸収される経路を追加修正。
* **ChMate:** 詳細・非公式Web方式の制約は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.4.md)をご覧ください。

## 1.8.3 (2026-10-16)

**Channel:** Prerelease

* **ChMate:** フィルタ切替時の表示位置維持を設定可能に（初期OFF）。抽出対象から外れた場合は近いレスへ移動。
* **ChMate:** NG対象板を「全板共通」「選択した板のみ」「選択した板以外すべて」から複数チェックで指定可能に。
* **ChMate:** 191 devの下4桁NG通常タップを修正。新しい複数板・除外板形式は旧パッチと互換性に注意。
* **ChMate:** 詳細は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.3.md)をご覧ください。

## 1.8.2 (2026-10-15)

**Channel:** Prerelease

* **ChMate:** ワッチョイ下4桁NGの通常タップで、文字列／正規表現・連鎖・非表示・登録板を選べる追加画面へ。長押しはコピーして標準NGName編集へ移動。
* **ChMate:** 226／242などの長押し経路と191のメニューレジスタ処理を修正。既存正規表現への追記とメニュー順のNG優先設定を追加。
* **ChMate:** NGName統合候補が多いと確認ボタンが画面外へ押し出される問題を修正。
* **ChMate:** 詳細は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.8.2.md)をご覧ください。

## 1.8.1 (2026-10-15)

**Channel:** Prerelease

* **ChMate:** 文字列登録されたワッチョイが下4桁NGName統合の候補に出ない問題と、保存する検索方式フラグを修正。
* **ChMate:** スレ一覧下部のNGグループを非表示にする設定、241のUPLIFT投稿・スレ作成経路の署名依存計算と0除算への補正を追加。
* **ChMate:** 191の標準ZIP復元で画面再表示時の再展開・処理中断を改善し、空き容量・DB検査・取り込み失敗時の保持を追加。報告された18GBバックアップの移行完了は未検証。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.8.1)をご覧ください。

## 1.8.0 (2026-10-14)

**Channel:** Prerelease

* **ChMate:** 登録NGの検索・板別表示・ワッチョイ下4桁統合と、下4桁をパイプ付きでコピーしてNG編集する機能を追加。
* **ChMate:** 自動リロードの秒数表示、画像回転ボタン位置・オン／オフ、過去ログからのタブレット表示切替、Haiagaru設定の言語選択を追加。
* **ChMate:** Imgurサムネイル重複、X画像URL、242のTalk投稿・サムネイル、191タブレットのツールバー設定、アイコン変更パスを修正。
* **ChMate:** 初期未選択の画像取得専用VPNを追加（実験用・検証中）。全経路の通信漏れ検証は未完了で、IP保護・匿名性は保証しません。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.8.0)をご覧ください。

## 1.7.91 (2026-10-09)

**Channel:** Prerelease

* **ChMate:** 191／226／241／242で下4桁NG登録のクリック通知を補正。
* **ChMate:** フィルタの「画像」長押しによる画像一覧にも、解決済みのImgur・X・Instagram添付画像を追加。
* **ChMate:** 詳細は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/releases/1.7.91.md)をご覧ください。

## 1.7.9 (2026-10-09)

**Channel:** Prerelease

* **ChMate:** 書き込み画面の文字サイズ・任意サイズ指定と、投稿用端末情報へのHaiagaruバージョン追加に対応。
* **ChMate:** 241／242の自動リロードを現在位置からのスクロール・末尾待機へ変更し、秒数指定を追加。
* **ChMate:** 標準Web表示への切替、不完全URLの添付取得、HTTPS化による動画サムネイル失敗、巨大画像の表示ずれ、191のCookie確認フォームを修正。
* **ChMate:** 詳細は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/releases/1.7.9.md)をご覧ください。

## 1.7.8 (2026-10-09)

**Channel:** Prerelease

* **ChMate:** 241／242 devで、未読スレを読んで一覧に戻っても左下の未読合計が残る問題を修正。
* **ChMate:** 既読変更の通知に追従して合計を再計算します。未読数を一律に0へ変更する処理ではありません。
* **ChMate:** 両バージョンで実機検証済み。詳細は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.7.8.md)をご覧ください。

## 1.7.7 (2026-10-08)

**Channel:** Prerelease

* **ChMate:** Instagram／X／Imgurの添付メディア取得、スレタイの行間設定、ワッチョイ末尾4文字でのNGName登録を追加。
* **ChMate:** 191／226の画像回転ボタンとエッヂの必死チェッカーメニューを改善。
* **ChMate:** 詳細は[更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/blob/master/docs/release-1.7.7.md)をご覧ください。

## 1.7.6 (2026-10-08)

**Channel:** Prerelease

* **ChMate:** 191 dev／226 devのBEリンク補正で、レス内に同じドメインのURLが複数あると補正が効かない条件を修正。
* **ChMate:** 直前の見出しと次行のURLを対応させ、下線の範囲とリンク先を補正します。
* **ChMate:** 詳細は[更新内容](release-notes-1.7.6.md)をご覧ください。

## 1.7.5 (2026-10-08)

**Channel:** Prerelease

* **ChMate:** 226 dev／241／242 devで、見出しの直後から次の見出しまでをまとめて選択・解除する処理を修正。範囲外の選択は維持します。
* **ChMate:** 191 dev／226 devのBE表示補正で、URLの下線位置とリンク先が前の行の「2ch.net」にずれる問題を修正。
* **ChMate:** Android向けMPP。安定版は1.7.1のままです。詳細は[更新内容](release-notes-1.7.5.md)をご覧ください。

## 1.7.2 (2026-10-07)

**Channel:** Prerelease

* **ChMate:** 過去ログ検索の条件・結果・ページ・スクロール位置を保存し、検索結果からスレを開いた後の戻る動線を追加。
* **ChMate:** 241／242の板見出しによるまとめて選択、スレツールバーの過去ログ・未読0操作を追加。
* **ChMate:** 191／226のBEリンク・タブレット検索遷移、226の外部ブラウザ候補を補正。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.7.2)をご覧ください。

## 1.7.1 (2026-10-06)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** 専用必死チェッカービュワーをOFFにした場合、ChMate内WebViewへ固定せずAndroidの通常URL処理に戻すよう修正
* **ChMate:** ChMate 191 devでTalkの旧形式スレURLから書き込みフォームを開けない問題を修正
* **ChMate:** Talk読み込み中だけ変更する通信種別を読み込み後に復元し、書き込み先判定への影響を防止
* **ChMate:** エッヂ記者IDを含むスレタイの記号処理を修正

### 📝 Notes

* **ChMate:** Android向けMorphe MPPを配布します。
* **ChMate:** 詳細は[1.7.1の更新内容](release-notes-1.7.1.md)をご覧ください。

## 1.7.0 (2026-10-05)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** 191／226のBEアイコンとリンク下線のずれを修正

### ✨ New Features

* **ChMate:** MEGA／ローカルのバックアップ・復元、項目選択、起動時の同期と復元前の変更確認を追加
* **ChMate:** 191／226／241／242に外部TXTによる本文の文字列置換を追加（初期状態OFF）

### ♻️ Improvements

* **ChMate:** hissi.org／Kyodemo専用ビュワー、外部板・ワッチョイ検索、コピー・配色・ジェスチャーを改善
* **ChMate:** エッヂ過去ログ検索、ツールバーのフィルター、未読・新着バッジ、投稿・起動互換処理を改善

### 📝 Notes

* **ChMate:** 1.5.2以降の先行版で追加・改善した機能をまとめた正式版です。
* **ChMate:** 詳細は[1.7.0の更新内容](release-notes-1.7.0.md)をご覧ください。
* **ChMate:** 更新時は元のChMate APKにパッチを適用し、事前にバックアップしてください。

## 1.6.11 (2026-10-05)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 任意の有効なパッケージ名でパッチできるよう検証条件を修正。アプリ名を変更すると起動時に`ClassNotFoundException`になる問題も修正
* **ChMate:** 191 devのフィルター行を隠した際に残る余白を抑制し、フィルター画面の「画像」長押しから画像一覧を開けるよう改善
* **ChMate:** 必死チェッカー／Kyodemoのインライン表示でスタイルが適用されないケースを修正

### ♻️ Improvements

* **ChMate:** クラス名復号に使うパッケージ名の文字・長さだけを純正ChMateの値に固定し、通常のパッケージ名参照への影響を限定

### 📝 Notes

* **ChMate:** ChMate 0.8.10.191 devでMorphe適用とXIG05での起動を確認しています。更新時は元のAPKへパッチを適用してください。

## 1.6.10 (2026-10-05)

**Channel:** Prerelease

* **ChMate:** 191 devでスレを開くとVerifyErrorでクラッシュする問題を修正。広告行補正がフィルタ命令を書き換える処理を改め、元の戻り値・引数を保持。
* **ChMate:** 226 devでも元の型チェックを保持することを検証。1.6.9の新着バッジ更新修正は維持。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.6.10)をご覧ください。

## 1.6.9 (2026-10-04)

**Channel:** Prerelease

* **ChMate:** 191／226／241／242で「未読をすべて0にする」後も残る新着レス数バッジを補正。DBだけでなくメモリ上の既読数も更新。
* **ChMate:** スレ一覧の画面再生成を避け、一覧が空になる問題への対策を維持。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.6.9)をご覧ください。

## 1.6.8 (2026-10-04)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** パッケージ名変更時はChMate本来のパッケージ名を先頭に含む値だけを受け付け、起動時のクラス名復号に起因するクラッシュを防ぎます。

### ♻️ Improvements

* **ChMate:** 「未読をすべて0にする」実行後に画面を再生成せず、開いているスレ一覧の状態を保つようにしました。

## 1.6.7 (2026-10-04)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 242 devで上部フィルタ行の高さを更新する際、未接続ComposeViewを直接計測してクラッシュする問題を修正します。行の高さを更新して親リストへ再レイアウトを依頼します。

## 1.6.6 (2026-10-04)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 5ch.io移行前のBEアイコンURL（`img.5ch.net`／`img.2ch.net`）を正規化し、レス表示で同じアイコンが重複しないよう補正します。

### ✨ New Features

* **ChMate:** 必死チェッカー専用ビュワー上部の「更新」「URL」「全レス」「本文」「日付」「ID/ﾜｯﾁｮｲ」「分析」「文字」「配色」を個別に表示・非表示に設定できます。初期状態ではすべて表示します。
* **ChMate:** 板のスレ一覧ツールバーにも「未読をすべて0にする」を追加します。

### ♻️ Improvements

* **ChMate:** 191／226／241／242で、上部フィルタを隠した後にListViewへ残る古い行高を更新し、設定を戻した場合は元の高さを復元します。
* **ChMate:** エッヂ過去ログ専用ビュワーに、専用ビュワーと同じ左右スワイプ設定を適用します。先頭ページで「戻る」操作をした場合はビュワーを閉じます。
* **ChMate:** エッヂのワッチョイ検索で `L20 abcd-EFGH` のような階層表記を検索文字列に含めます。
* **ChMate:** 「既読スレを上に」の対象を、すべての既読スレ／新着レスがある既読スレから選べるようにします。短いスレ一覧の上詰め表示もレイアウト後に位置を調整します。

## 1.6.5 (2026-10-04)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 板のスレ一覧に「既読スレを上に」を追加（191 dev／226 dev／241／242 dev）。241では履歴IDが0の既読スレも正しく並び替えるよう修正
* **ChMate:** 226 dev／241でワッチョイ長押し時に選択中のレスから検索文字列を取得する処理を修正
* **ChMate:** UPLIFTのログイン・書き込みに影響する再署名後の計算や分岐を修正（226 dev／241／242 dev／243 dev）
* **ChMate:** 191 devの自動NG画像判定クラッシュ向けに、パッチ適用時に無効化できる修正オプションを追加
* **ChMate:** 必死チェッカー専用ビューアでKyodemoの投稿／分析を切り替え可能に。エッヂ過去ログのエラー時は診断コードを表示し、`Download/Haiagaru`にログを保存
* **ChMate:** クラッシュログ保存パッチを初期状態で有効化（Morpheで無効化できます）

### ✨ New Features

* **ChMate:** 「未読をすべて0にする」をツールバーに追加。実行前に確認画面を表示し、レスや履歴は削除しません
* **ChMate:** レス数の少ないスレを上詰めで表示する設定を追加（241／242 dev／243 dev）
* **ChMate:** ツールバーのフィルタをチェックボックス式に変更し、ダイアログを開いたまま複数の項目を切り替え可能に。設定で元の上部フィルタ行だけを非表示にできます

## 1.6.4 (2026-10-02)

**Channel:** Preview

### 🐛 Bug Fixes

* **ChMate:** 242 devの画像添付でアップロード用一時ファイル名の計算がゼロ除算になる問題を修正
* **ChMate:** 226 devのスレ起動クラッシュとツールバーのフィルタを開けない問題を修正

### 🚀 Updated App Support

* **ChMate:** 191 devのエッヂ次スレ判定で、スレタイ末尾の記者IDを比較対象から除外

### 📝 Notes

* **ChMate:** 226 devのスレ起動は修正版で確認済みです。画像添付、フィルタ操作、エッヂ次スレの自動お気に入り追加は実機での最終確認が必要です。利用前のバックアップを推奨します。

## 1.6.3 (2026-10-02)

**Channel:** Preview

### 🐛 Bug Fixes

* **ChMate:** エッヂ過去ログ検索をツールバーから開く際、Activityを一時的に取得できない場合もアプリ内で起動するよう修正

### ♻️ Improvements

* **ChMate:** MEGAログインに必要な暗号化プロバイダをAndroid向けMPPに登録
* **ChMate:** 191 devのTalk認証キャッシュが1日後に失効しないよう変更

### 📝 Notes

* **ChMate:** MEGAログインとTalkのゼロ除算は実機での解消を未確認です。利用前のバックアップを推奨します。

## 1.6.2 (2026-10-02)

**Channel:** Preview

### ✨ New Features

* **ChMate:** 191 devのフィルタ行を非表示にしてもツールバーのフィルタを開けるよう改善
* **ChMate:** 191 dev／226 dev／241／242 dev／243 devで、設定OFFでもフィルタをツールバー設定に追加可能に変更
* **ChMate:** MEGAバックアップでCookieを個別に選択可能に（初期OFF。WebViewのCookieは対象外）
* **ChMate:** MEGAを使わず、端末のファイルへバックアップ・ファイルから復元する機能を追加

### ♻️ Improvements

* **ChMate:** 専用ビュワーで「戻る」スワイプ時に履歴がなければビュワーを閉じるよう変更

### 📝 Notes

* **ChMate:** フィルタ操作、バックアップ・復元は実機で未検証です。Cookieを含むローカルバックアップは暗号化されません。

## 1.6.1 (2026-10-02)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ID中の `+` が検索欄で空白に変わる問題と、エッヂ過去ログ検索画面がステータスバーに重なる問題を修正
* **ChMate:** 191 devのTalk投稿確認フォームで、改行を含む本文が失われる場合を修正

### ✨ New Features

* **ChMate:** スレの4種類のフィルタをツールバーの「フィルタ」ボタンにまとめる設定を追加（191 dev／242 devでは旧フィルタ行も非表示）
* **ChMate:** 必死チェッカー専用ビュワーに更新ボタンと、向きを選べる履歴スワイプ設定を追加

### ♻️ Improvements

* **ChMate:** ID・ﾜｯﾁｮｲの長押しメニューを拡張し、Kyodemo検索でﾜｯﾁｮｲ全体を引き継ぐよう改善

## 1.6.0 (2026-10-01)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 必死チェッカー専用ビューアーを戻る操作で閉じた後、遅延したレスコピー処理がクラッシュを起こさないよう修正
* **ChMate:** MEGA同期のAndroid実行時クラッシュを修正

### ✨ New Features

* **ChMate:** エッヂ過去ログ検索を板カテゴリ一覧・板のスレ一覧のツールバーにも追加。ツールバー用画像を選択可能
* **ChMate:** ID／ﾜｯﾁｮｲ検索でIDの引き継ぎと表記ゆれへの対応を改善

### 🚀 Updated App Support

* **ChMate:** ChMate 0.8.10.242 devへの対応を追加

## 1.5.9 (2026-09-30)

**Channel:** Pre-release

### ✨ New Features

* **ChMate:** MEGA同期に必要なHTTPエンジン登録を追加し、コルーチン実行環境をChMate本体から分離

## 1.5.8 (2026-09-30)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 191 dev／226 devの古いBEアイコンが改行をまたいで二重に描かれる問題を修正
* **ChMate:** Talk通信経路とエッヂの記者ID付きスレタイをコピーした際の表示を修正

### ✨ New Features

* **ChMate:** エッヂ過去ログをChMate内の検索画面から探せるようにし、ホームツールバーの編集項目にも追加
* **ChMate:** KyodemoのID／ﾜｯﾁｮｲ検索画面を追加（設定で有効化）。検索結果のレス・スレURLを元の掲示板で開く動作も改善
* **ChMate:** Hissiの暗色テーマで本文を読みやすくし、AA表示用フォントを追加

### ♻️ Improvements

* **ChMate:** パッチ時の全クラス探索を対象クラス指定に変更し、特に226 dev／241／243 devの適用負荷を軽減
* **ChMate:** 191 dev／226 dev／241／243 devへのパッチ適用を確認

## 1.5.7 (2026-09-28)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 双方向同期では既存の設定・履歴・NG・書き込みメモを保持し、不足分だけを追加

### ✨ New Features

* **ChMate:** MEGA同期に「MEGA → この端末」「この端末 → MEGA」の片方向同期を追加
* **ChMate:** 自動同期の間隔を分・時間・日で指定可能化。アプリ起動時だけ実行
* **ChMate:** 復元前の変更候補を表示し、表示の省略も設定可能

### ♻️ Improvements

* **ChMate:** MEGA側のバックアップが前回適用分より新しい場合だけ復元

### 🚀 Updated App Support

* **ChMate:** 191 dev／226 dev／241／243 devに共通対応

## 1.5.6 (2026-09-28)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 古いレスのBEアイコンURLを現在の配信先に補正し、アイコンが表示されない問題を修正

### ♻️ Improvements

* **ChMate:** ID検索の自動選択でBBSPINKをhissi.orgへ接続し、両方表示モードでは板ごとに前回の検索先を記憶
* **ChMate:** hissi.orgのダークモードで文字と表を読みやすくし、スマホ縦持ち時の順位表・レス本文の横幅を調整
* **ChMate:** 専用ビューアを無効にしてもID長押しの検索メニューを残し、hissi.orgの結果をChMate内のWebViewで表示

### 🚀 Updated App Support

* **ChMate:** 191 dev／226 dev／241／243 devに共通対応

## 1.5.5 (2026-09-28)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ダークモード端末でHissi／Kyodemoのレス本文が見にくくなる問題を修正
* **ChMate:** 外部板投稿時の絵文字結合子・異体字セレクタ補正を継続適用

### ✨ New Features

* **ChMate:** 「全レス」と「本文」のコピー内容を分離し、レス長押しからレス番号・名前・ID・本文・レスURL・ヘッダー＋本文・選択を個別にコピー可能化

### ♻️ Improvements

* **ChMate:** 専用ビューアを無効にした場合も、Hissi結果をChMate内のWebViewで開くよう改善

### 🚀 Updated App Support

* **ChMate:** 191 dev／226 dev／241／243 devに共通対応

## 1.5.4 (2026-09-28)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 外部板投稿時の絵文字結合子・異体字セレクタ補正を追加

### ✨ New Features

* **ChMate:** Hissi／Kyodemo専用ビューアのレス長押しから、レス番号・名前・ID・本文・レスURL・ヘッダー＋本文を個別にコピー可能化

### ♻️ Improvements

* **ChMate:** 「選択」からレス本文の任意範囲を選択してコピー可能化

### 🚀 Updated App Support

* **ChMate:** 191 dev／226 dev／241／243 devに共通対応

## 1.5.3 (2026-09-27)

**Channel:** Pre-release

### ♻️ Improvements

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`／`0.8.10.241`／`0.8.10.243 dev`の標準「必死チェッカーもどき」メニューを、ChMate内の画面で開くよう変更
* **ChMate:** 既存のメニュー設定を維持し、5ch.ioの板でもメニューを表示

## 1.5.2 (2026-09-27)

**Channel:** Release / Pre-release

### 🐛 Bug Fixes

* **ChMate:** Android向けMPPを配布し、Morphe Managerで`Patch bundle is missing dex entries`となる問題を修正しました。

### ♻️ Improvements

* **ChMate:** パッチの機能は1.5.1と同じです。版番号を更新し、登録済みの1.5.1から更新できるようにしました。

## 1.5.1 (2026-09-27)

**Channel:** Release / Pre-release

### 🐛 Bug Fixes

* **ChMate:** 過去ログのレス番号付きURL（例: `/test/read.cgi/android/1744849408/3`）を、DAT取得後も保持して指定レスへ移動できるよう修正
* **ChMate:** `itest.5ch.io` への過去ログURL補正時に、レス番号・クエリ・フラグメントを維持
* **ChMate:** TalkのDAT変換でゼロ幅接合子（ZWJ）を含む複合絵文字のバリエーションセレクタを保持
* **ChMate:** Talk／過去ログのDAT取得完了時、タブレットの既存ペインを再利用して検索結果・スクロール位置・未読状態を保持
* **ChMate:** 226版では検証エラーを避けるため、レス行アダプタ経由で安全に適用

### ✨ New Features

* **ChMate:** Talkの名前・本文に含まれる端末未対応絵文字を同梱フォントで補完し、画面更新・行再利用後も再適用
* **ChMate:** 絵文字適用範囲を`missing`（未対応のみ）／`all`（全絵文字）／`off`から選択可能
* **ChMate:** パッチ時に任意のTTF/OTF絵文字フォントを指定可能

### ♻️ Improvements

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`／`0.8.10.241`／`0.8.10.243 dev`に共通適用

### 📝 Notes

* **ChMate:** 過去ログURLを開いたときに先頭へ戻る場合があった問題と、タブレットモードでDAT取得後に開いていたタブが再読み込みされる問題を修正しました。
* **ChMate:** また、Talkの複合絵文字が崩れるケースを修正しています。プレリリースのため、既存の設定やバックアップを確認したうえでお試しください。

## 1.5.0 (2026-09-27)

**Channel:** Prerelease

* **ChMate:** 過去ログのレス番号付きURLと、itest補正時のレス番号・クエリ・フラグメントを保持。
* **ChMate:** Talkの複合絵文字を保持し、Talk／過去ログ取得完了時にタブレットの既存ペイン・検索結果・スクロール位置を維持。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.5.0)をご覧ください。

## 1.4.11 (2026-09-26)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 既読のEdgeスレッドで履歴を削除しなくても、NGThreadから記者IDを登録できるよう修正

### ♻️ Improvements

* **ChMate:** スレッド番号に加えて履歴タイトルの記者ID情報も保存し、NGThread操作時に復元

### 🚀 Updated App Support

* **ChMate:** ChMate 0.8.10.191 dev / 0.8.10.226 dev / 0.8.10.241 / 0.8.10.243 devに共通対応

## 1.4.10 (2026-09-25)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMateの「本文内の5chスレURLにスレ立て日を表示」でURLを板名・日付へ置換する削除範囲を補正
* **ChMate:** `hニュー速(嫌儲)/2026-09-14 23:29:15` のようにURL先頭の`h`が残る表示を修正
* **ChMate:** 1.4.9までのBEアイコン、投稿、Talk、広告、URL補正を継承

### ♻️ Improvements

* **ChMate:** NGワード・NG ID・NG名前などの保存上限を、Haiagaru設定から0（無制限）〜100000件で指定できるように変更

## 1.4.9 (2026-09-25)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 1.4.8で残っていた「本文内の5chスレURLにスレ立て日を表示」との併用時のアイコン二重表示・URL位置ずれを修正

### ♻️ Improvements

* **ChMate:** ChMateが内部で使う制御文字付き`img.5ch.io/ico/...gif`表記もBEアイコン描画経路へ正規化

## 1.4.8 (2026-09-24)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 「本文内の5chスレURLにスレ立て日を表示」と併用した際のBEアイコン二重表示、URL認識ずれ、画像添付化を修正
* **ChMate:** 1.4.7までの投稿、Talk、広告、URL補正、BEアイコン修正を継承

### ♻️ Improvements

* **ChMate:** `https://img.5ch.io/ico/...gif`、プロトコル相対URL、`sssp://`形式のBEアイコンを既存のアイコン描画経路へ正規化

## 1.4.7 (2026-09-24)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** BEアイコンと「本文内の5chスレURLにスレ立て日を表示」を併用した際の、アイコンの二重表示やURL認識のずれを修正
* **ChMate:** 191 devのスレ立て確認処理で本文などの入力内容が失われる問題を修正
* **ChMate:** 191 dev／226 devのモバイル回線固定投稿で、`getAllNetworks()`由来の失効Network／SocketFactoryを使わず、投稿ごとに新しいセルラーNetworkを要求するよう修正
* **ChMate:** Android 16でNetworkが投稿中に切り替わる場合は、別のNetworkを再要求してから接続を再試行するよう修正

### ✨ New Features

* **ChMate:** Haiagaru設定に「投稿時にモバイル回線を再取得する」を追加（初期値ON、OFFでChMate本来の接続選択へ戻す）
* **ChMate:** 対応バージョン：ChMate `0.8.10.191 dev`／`0.8.10.226 dev`／`0.8.10.241`／`0.8.10.243 dev`

## 1.4.6 (2026-09-24)

**Channel:** Prerelease

* **ChMate:** premium形式のBEアイコンを既存の板アイコン描画経路へ統合し、通常の画像サムネイルとは区別。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.4.6)をご覧ください。

## 1.4.5 (2026-09-24)

**Channel:** Prerelease

* **ChMate:** Talkの板・スレURLをAndroidの「アプリで開く」の候補へ追加。任意の受け付けURLを指定するパッチオプションを追加。
* **ChMate:** URLの受け付け設定であり、ChMateが解析できないサイトの閲覧対応を追加するものではありません。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.4.5)をご覧ください。

## 1.4.4 (2026-09-24)

**Channel:** Prerelease

* **ChMate:** 新規インストール時に板一覧がまちBBSだけになる問題を修正。BBSMENU未設定時に5ch.ioを初期値として使用し、利用者の設定済みURLは維持。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.4.4)をご覧ください。

## 1.4.3 (2026-09-24)

**Channel:** Prerelease

* **ChMate:** 板一覧更新時に保存済みの旧menu.5ch.netをmenu.5ch.ioへ補正。
* **ChMate:** 詳細は[公開時の更新内容](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.4.3)をご覧ください。

## 1.4.2 (2026-09-24)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** Talk 以外の掲示板で、スレを初めて開いたときに本文が白くなり表示されない問題を修正
* **ChMate:** Talk の投稿認証時刻を正しい単位で扱うよう修正

### ✨ New Features

* **ChMate:** Talkスレ内の広告予約枠による大きな空欄を、対応バージョン共通のView構造判定で削除

### ♻️ Improvements

* **ChMate:** Talk DAT 変換時に絵文字バリエーションセレクタを適切に処理

### 🚀 Updated App Support

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`／`0.8.10.241`／`0.8.10.243 dev`向けMPPを更新

## 1.4.1 (2026-09-24)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** Talkの過去ログDAT変換で、MS932外の絵文字・複合絵文字・外字を保持

### ✨ New Features

* **ChMate:** Talkスレ内の広告予約枠による大きな空欄を、対応バージョン共通のView構造判定で削除

### ♻️ Improvements

* **ChMate:** 広告枠の判定が下部バーや書き込みボタンを巻き込まないよう対象を大きな子要素なしコンテナに限定

### 🚀 Updated App Support

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`／`0.8.10.241`／`0.8.10.243 dev`向けMPPを更新

## 1.4.0 (2026-09-23)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.226 dev`でモバイル回線固定の書き込み時に、失効直後のnetwork IDを再利用して`Binding socket to network ... failed: EPERM`になる問題を修正

### ♻️ Improvements

* **ChMate:** モバイル回線固定の投稿では毎回Androidの`requestNetwork()`で有効なセルラー回線を取得し、投稿完了まで`NetworkCallback`を維持するよう変更

## 1.3.9 (2026-09-22)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** `1.3.7`／`1.3.8`からアプリデータを残して更新した際、古いTalk書き込みキーが残って`divide by zero`になる問題を修正
* **ChMate:** Talkスレ更新時にDAT全体とIDXを作り直さず、不足したレスだけを追記して「自分の書き込み」印を保持

### ♻️ Improvements

* **ChMate:** ChMate本体の同じversionNameではなくAPKの更新時刻を使用し、パッチ済みAPKの更新ごとにTalk書き込みセッションを一度だけ安全に再生成
* **ChMate:** Talkテストスレへ実投稿し、別画面へ移動後に再度開いても投稿レスと自分の書き込み印が残ることを実機で確認

### 🚀 Updated App Support

* **ChMate:** 191 dev／226 dev／241／243 devの全対応APKへパッチできることを確認

## 1.3.8 (2026-09-22)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.191 dev`でTalk板一覧のURLから`/boards/`が失われ、板一覧を取得できなくなる回帰を修正
* **ChMate:** ChMate `0.8.10.191 dev`のNGThread編集画面へ「記者IDだけをNG」を復旧
* **ChMate:** Talk投稿直後に読み取りAPIが一世代古い場合、画面遷移後に投稿レスが消えないよう新しいローカルDATを保持

### ♻️ Improvements

* **ChMate:** 読み取りAPIが追いついた後は通常どおり新しいDATへ更新されることを実機で確認

### 🚀 Updated App Support

* **ChMate:** 191 dev／226 dev／241／243 devの全対応APKへパッチできることを確認

## 1.3.7 (2026-09-22)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** Talkの書き込み確認画面を戻る操作で閉じた場合、次回投稿用のセッションだけを安全に再生成するよう修正
* **ChMate:** Talkへの投稿直後、読み取りAPIの反映が遅れていてもローカルの新しいレスを短いDATで上書きしないよう修正
* **ChMate:** ChMate `0.8.10.226 dev`で、Talk投稿前の生成キー処理に発生する`NullPointerException`対策を追加
* **ChMate:** ChMate `0.8.10.241`で、Talkキー保持オブジェクトと投稿処理の署名依存経路を保護

### ✨ New Features

* **ChMate:** ChMate `0.8.10.191 dev`で、過去のパッチや確認画面のキャンセルにより不整合になったTalk書き込みキーを、アプリデータを削除せず修復する処理を追加

### 🚀 Updated App Support

* **ChMate:** 191 dev／226 dev／241／243 devの全対応APKへ静的にパッチできることと、生成APKの署名を確認

## 1.3.6 (2026-09-21)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.241`でTalkスレ取得時に数値エラーが発生する問題を修正し、Talk APIの応答をDATへ変換する経路を追加
* **ChMate:** ChMate `0.8.10.241`のTalk投稿で署名依存トラップにより`222`などの数値エラーが発生する問題を修正
* **ChMate:** ChMate `0.8.10.191 dev`のTalk認証状態が更新された場合に発生する`divide by zero`／`NullPointerException`への補正を強化
* **ChMate:** 「投稿前の本文チェックを無効化」をHaiagaru設定へ追加し、226 dev／241で空欄ではない投稿が誤判定される問題を回避可能に変更
* **ChMate:** 高度なNGのスレ一覧フィルターで、ARTが`Object`と具体型の不一致を検出する問題を修正

### ✨ New Features

* **ChMate:** ChMate `0.8.10.241`を実機へ導入し、Talkスレの閲覧と投稿を確認

## 1.3.5 (2026-09-21)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** 1.3.4の機能・修正を継承し、参考実装の作者 [`testuser0123-web`](https://github.com/testuser0123-web) を明記

### ♻️ Improvements

* **ChMate:** 判定結果を各バージョンの標準NGWordフラグへ統合し、既存のNG処理と表示設定を維持

### 🚀 Updated App Support

* **ChMate:** 「高度なNGルール」のレス本文判定を191 dev／226 dev／241／243 devの全対応バージョンへ拡張

## 1.3.4 (2026-09-21)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMate標準の書き込み履歴について、保持件数をHaiagaru設定から0〜10000件で変更可能に追加
* **ChMate:** ChMate `0.8.10.191 dev`でNGThread追加画面を開けない問題を修正
* **ChMate:** ChMate `0.8.10.191 dev`のTalk投稿で署名依存キャッシュが更新された後に発生する`divide by zero`を、一度だけ正規化して再試行するよう修正
* **ChMate:** ChMate `0.8.10.241`／Android 17で設定画面を開く際の`divide by zero`を修正

### ✨ New Features

* **ChMate:** 端末内だけで動作する「高度なNGルール」を追加し、スレタイ・レス本文のキーワード、正規表現、記者ID、JavaScript条件を設定可能に変更
* **ChMate:** スレ一覧の高度なNG判定を191 dev／226 dev／241／243 devへ対応（レス本文は191 devで対応）
* **ChMate:** GPLv3派生実装とMozilla Rhino（MPL-2.0）のライセンス表示を追加

### ♻️ Improvements

* **ChMate:** 高度なNG設定画面から内部向けの「対象: 0.8.10.191 dev」表記を削除し、操作説明と状態表示を整理

## 1.3.3 (2026-09-21)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** エッヂの記者IDをスレ履歴へ保持し、既読スレや再起動後でも取得済みの記者IDをNGThreadへ登録できるように修正
* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`で、5ch.io移行後も必死チェッカーのメニューを利用できるように修正
* **ChMate:** ChMate `0.8.10.243 dev`のTalk投稿時に発生する署名依存の整合性エラーを修正
* **ChMate:** 226 devへ修正版を実機導入し、上部余白のみが消えてフィルターボタンが維持されることを確認

### ♻️ Improvements

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`／`0.8.10.243 dev`のスレ内広告行を非表示化
* **ChMate:** タブレット表示で上部に残っていた広告予約枠を、191の旧View構造と226／241／243のCompose構造ごとに除去

## 1.3.2 (2026-09-17)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.191 dev`で広告削除をONにすると、取得済みスレの検索結果画面にある検索条件のチェックボックスが消える問題を修正
* **ChMate:** 修正版191 APKを実機にインストールし、ユーザーによる表示確認済み

### ♻️ Improvements

* **ChMate:** 「正規表現」「大文字小文字を区別しない」「ヘッダー」「本文」「取得済みのスレ」「アーカイブ」を表示したまま、特定済みの広告Viewを非表示にするよう変更

## 1.3.1 (2026-09-16)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** 1.3.0のTalk対応、タブレット再取得ループ修正、広告行非表示を継承

### ✨ New Features

* **ChMate:** エッヂの `subject.txt` を記者ID付き `subject-metadent.txt` へ切り替える設定を追加（初期値ON）
* **ChMate:** アプリ内のHTTP通信（画像取得を含む）をHTTPSへ切り替える設定を追加（初期値OFF）

### ♻️ Improvements

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`／`0.8.10.241`／`0.8.10.243 dev` のエッヂ板で、記者ID付きスレタイを表示

## 1.3.0 (2026-09-15)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** Talk投稿時に動的生成クラスの署名依存比較が不一致となり、`NullPointerException`で失敗する問題を修正
* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`のタブレットモードで、取得済みTalk DATを再取得し続ける問題を修正
* **ChMate:** タブレットモードで過去ログの自動取得に失敗した際、失敗通知と再取得が無限に繰り返される問題を修正
* **ChMate:** 運用情報板・裏社会板を含むTalk板URLの補正、既存の自動DAT取得、URL補正、設定、パッケージカスタマイズを収録

### ♻️ Improvements

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`の1レス目と2レス目の間に残る広告行を非表示化

### 🚀 Updated App Support

* **ChMate:** ChMate `0.8.10.226 dev`で、Talkの現行スレをTalk APIからDATへ変換して閲覧できるように対応

## 1.2.4.r1 (2026-09-15)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.191 dev`のタブレット表示で、板一覧からTalkスレを開くとDAT落ち扱いになる問題を修正

### ♻️ Improvements

* **ChMate:** タブレット内遷移でもTalkスレを判定し、通常表示と同じTalk APIからDATキャッシュを生成する経路へ統一
* **ChMate:** `5ch.net`からの自動DAT取得設定に依存せず、Talkスレは常にTalk専用処理へ渡すように変更

## 1.2.4 (2026-09-15)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** `1.2.3.r5`のTalk旧形式URL・板一覧・スレ取得修正を収録
* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.243 dev`のタブレット二画面表示で、画面内遷移が通常のスレActivityを経由せず自動DAT取得を回避していた問題を修正

### ♻️ Improvements

* **ChMate:** DAT変換完了後は通常のスレ表示Activityを経由して再表示し、タブレット側にも取得結果を反映

## 1.2.3.r5 (2026-09-15)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.191 dev`で、旧形式のTalk板URLから運用情報板や裏社会板を開くと404になる問題を修正
* **ChMate:** `talk.jp/{板}/subject.txt`などの板情報を2ch互換配信先へ補正

### ♻️ Improvements

* **ChMate:** `talk.jp/{板}/{スレID}`、`talk.jp/test/read.cgi/{板}/{スレID}`、`talk.jp/boards/{板}/{スレID}`を同じTalk API取得経路で扱うように変更
* **ChMate:** Androidエミュレーター上で運用情報板・裏社会板の一覧表示と、両形式のスレ取得を確認

## 1.2.3.r4 (2026-09-15)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.191 dev`の荒らし省略・コピペ省略2について、設定がONでも判定処理が登録されない内部条件を修正

### ✨ New Features

* **ChMate:** ChMate `0.8.10.243 dev`のHaiagaru設定に、単発ID表示の省略・コピペ省略2・荒らし省略を追加

### ♻️ Improvements

* **ChMate:** 個別の報告レスが実機で省略されることは未確認

## 1.2.3.r3 (2026-09-15)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.243 dev` で、Talkの現行スレを開くと `divide by zero` またはDAT落ちになる問題を修正

### ♻️ Improvements

* **ChMate:** Talk APIのレスをChMateのDATキャッシュへ変換し、署名変更後に不安定になるTalk専用取得処理より先に読み込むように変更
* **ChMate:** TalkのURL、板情報、書き込み処理はChMate本来の経路を維持

## 1.2.3.r2 (2026-09-14)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.226 dev` の設定画面復元時に `o.setImageAssetsFolder.<init>` の署名依存デコイで `divide by zero` が発生する問題を修正
* **ChMate:** 226実機で起動後に `SettingActivity` を開き、同クラッシュが再発しないことを確認
* **ChMate:** 広告View非表示処理で、View復元中の例外がChMate本体のクラッシュへ波及しないように保護

## 1.2.3.r1 (2026-09-14)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMate+互換設定のチェック状態だけが変わり、実機能が有効にならない問題を修正

### ♻️ Improvements

* **ChMate:** 1.2.2-r15で検証した変更を、1.2.3系の最初の検証版として再公開
* **ChMate:** Haiagaru設定ボタンが反応せず設定画面を開けない端末への互換処理を収録

## 1.2.3 (2026-09-14)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** Android 16を含む一部端末でHaiagaru設定ボタンを押しても設定画面が開かない問題を修正
* **ChMate:** Haiagaru設定からChMate+互換機能を有効にしても、実際の動作へ反映されない問題を修正
* **ChMate:** ChMate 0.8.10.191 devの単一ID省略設定に残っていた有効化判定を補正

### 🚀 Updated App Support

* **ChMate:** ChMate 0.8.10.191 dev、0.8.10.226 dev、0.8.10.241、0.8.10.243 devに対応

## 1.2.2-r15 (2026-09-14)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev` のChMate+互換設定で、チェックはONになるが実際の機能が有効にならない問題を修正
* **ChMate:** ChMate `0.8.10.191 dev` の `単発ID表示を省略` で、保存済み設定がONのときに追加の有効化ゲートで無効化されないように修正

### ♻️ Improvements

* **ChMate:** `master` / `main` のパッチバンドル混在を解消するため、配布対象を `master` に統一
* **ChMate:** `コピペ省略2` をONにした場合はChMate本体側の親設定 `copipeNg` もONにするように変更
* **ChMate:** `荒らし省略` をONにした場合はChMate本体側の親設定 `copipeNgAR` もONにするように変更

## 1.2.2-r14 (2026-09-14)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** Haiagaru設定ボタンをアプリ内のポップアップ表示へ変更し、Android 16 / Samsung系端末でボタンが表示されても設定画面が開けない問題を修正
* **ChMate:** ChMate+設定、DAT経路、プリセット更新、Shizuku移行、重複板整理の各設定セクションを個別に保護し、追加機能側の失敗で基本設定画面全体が開けなくなる問題を回避
* **ChMate:** DAT取得、URL自動補正、投稿、板整理、パッケージ名・アプリ名・アイコン・versionCode変更機能を維持

### ✨ New Features

* **ChMate:** 診断用に追加していた設定ボタンのログ保存処理を正式版から削除
* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev` のHaiagaru設定画面にChMate+互換設定を追加

## 1.2.2-r13 (2026-09-13)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** URV Managerが解釈できるタイムゾーンなしの`LocalDateTime`形式へ`created\\\_at`を修正

### ✨ New Features

* **ChMate:** 対応バージョン一覧とパッチバンドルの配布情報を更新

## 1.2.2-r11 (2026-09-13)

**Channel:** Stable

### 🐛 Bug Fixes

* **ChMate:** `.io` URLを直接開いた古いスレッドも自動DAT取得の対象に修正
* **ChMate:** 自動DAT取得開始時の「過去ログを取得しています」表示を抑制し、既存DATがある場合はChMate本来の処理へ移行
* **ChMate:** kako HTMLとitest JSONの本文変換で、`<br>`・段落タグ・元改行を保持

### ✨ New Features

* **ChMate:** ChMate内部の`roidon.sqlite`を直接編集し、外部板扱い／5ch扱いの5ch.io板を選択して一括削除できる機能を追加
* **ChMate:** ChMate `0.8.10.191 dev` のAndroid「URLをアプリで開く」対象へ、`\\\*.5ch.io` と `itest.5ch.io` を追加

### ♻️ Improvements

* **ChMate:** Haiagaru設定画面から、自動DAT取得をON/OFF可能に変更
* **ChMate:** 削除後はChMateの再起動で板一覧を更新

### 🚀 Updated App Support

* **ChMate:** 対応対象にChMate `0.8.10.226 dev`（versionCode 494）を追加

## 1.2.2-r10 (2026-09-13)

**Channel:** Pre-release

### ✨ New Features

* **ChMate:** 自動DAT取得で現役サーバーのDATを最初に確認する経路を追加
* **ChMate:** DAT・kako HTML・itest JSONの形式指定と、任意HTTPS URLテンプレートの追加に対応
* **ChMate:** GitHub配布プリセットへ、`.net`／`.io`対応の板別 `2ch.sc` 14経路を追加

### ♻️ Improvements

* **ChMate:** `kako`、`itest`、`2ch.sc` を含む取得経路を1行単位で並べ替え可能に変更

## 1.2.2-r9 (2026-09-12)

**Channel:** Stable

### ♻️ Improvements

* **ChMate:** `kako.5ch.io`、`itest.5ch.io`、`2ch.sc` の自動DAT取得経路をスレッドURL起動時にも適用
* **ChMate:** 191 devは `ResListActivity`、241／243 devは `Hilt\\\_ResListActivity` の構造差に合わせて注入

### 🚀 Updated App Support

* **ChMate:** ChMate `0.8.10.191 dev`／`0.8.10.226 dev`／`0.8.10.241`／`0.8.10.243 dev` の全対応版でURL自動補正を有効化

## 1.2.2-r8 (2026-09-12)

**Channel:** Pre-release

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.243 dev` で画像添付時に発生していたメモリ不足、0除算、null関連のクラッシュを修正
* **ChMate:** パッケージ名変更後のバックアップ復元に含まれる旧パッケージ参照を補正
* **ChMate:** 広告非表示時に広告SDKと計測SDKの初期化を抑制
* **ChMate:** 任意パッチ `Save ChMate crash logs` を追加。クラッシュ時に `Download/Haiagaru/` へログを保存

### ✨ New Features

* **ChMate:** パッケージ名変更を初期状態で有効化し、アプリ名、PNG/WebPアイコン、versionCodeの変更に対応
* **ChMate:** Shizukuを使った旧ChMate共有データのコピー補助を追加

### ♻️ Improvements

* **ChMate:** DAT落ちスレを `kako.5ch.io`、`itest.5ch.io`、`2ch.sc` から取得するプリセットを更新

### 🚀 Updated App Support

* **ChMate:** 対応対象から ChMate `0.8.10.242 dev` を削除

## 1.2.2-r7 (2026-09-12)

**Channel:** Pre-release

### ♻️ Improvements

* **ChMate:** ChMate `0.8.10.191 dev` の添付解析用テキストから `sssp://`、HTTP(S)、制御文字形式のBEアイコントークンを入力段階で除去
* **ChMate:** 本文側のBEアイコン描画は原文を使用するため維持

## 1.2.2-r6 (2026-09-12)

**Channel:** Pre-release

### ♻️ Improvements

* **ChMate:** ChMate `0.8.10.191 dev` のレス単体、スレ全体、表示変換の全添付経路からBEアイコンURLを除外
* **ChMate:** `img.5ch.io/ico/marara\\\_tya.gif` と `img.5ch.io/ico/kuma.gif` を含む `img.5ch.io/ico/` / `img.5ch.net/ico/` を対象化

## 1.2.2-r5 (2026-09-12)

**Channel:** Pre-release

### ♻️ Improvements

* **ChMate:** ChMate `0.8.10.191 dev` の添付抽出結果からBEアイコンURLを直接除外

## 1.2.2-r4 (2026-09-12)

**Channel:** Pre-release

### ♻️ Improvements

* **ChMate:** ChMate `0.8.10.191 dev` のBEアイコンを通常の添付ファイル一覧から除外

## 1.2.2 (2026-09-11)

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.191 dev` のBEアイコン分類と表示を修正
* **ChMate:** URV Managerが1.2.2内の修正版を検出できる配布リビジョンを追加

## 1.2.1 (2026-09-10)

### 🐛 Bug Fixes

* **ChMate:** Android版Morphe Managerで読み込めるDEX形式のパッチバンドルへ修正

## 1.2.0 (2026-09-10)

### 🐛 Bug Fixes

* **ChMate:** ChMate `0.8.10.191 dev` の画像アップロード時クラッシュを修正

## 1.1.0 (2026-09-10)

### ✨ New Features

* **ChMate:** ChMate `0.8.10.191 dev` 対応
* **ChMate:** `5ch.io` の表示・検索・書き込みに対応

## 1.0 (2026-09-09)

**Channel:** Stable

* **ChMate:** 初回公開。公開ページには更新内容の本文がないため、個別の機能差分は補記していません。
* **ChMate:** [公開ページ](https://github.com/areteruhiro/Haiagaru-Morphe/releases/tag/1.0)
