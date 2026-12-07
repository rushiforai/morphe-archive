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
