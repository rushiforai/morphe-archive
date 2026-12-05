# 関連パッチの機能比較

[2u1junの派生版](https://github.com/2u1jun/gemini-microg-patches/tree/v0.4.2) は、本リポジトリを土台にTaskモード、画像／動画の連携、モデル選択、サイドバーを拡張している。派生側で検証したGoogle APKは17.76.14.ve。こちらでは17.78.14.veと現行の対応版の元APK・既存コードを使って実装する。

[Jonas8274の掲載版](https://github.com/Jonas8274/gemini-microg-patches) は公開READMEとリリースがv0.3.11時点のミラー。[Johannes7k75の関連実装](https://github.com/Johannes7k75/gemini-work-profile-patches) はWork Profileと会話更新警告を扱う独立実装。GitHubのフォーク一覧にある4件は確認時点で本家にないコミットがなかった。

- **Task切り替え** [Issue #10の検証](issue-10-task-mode.md) に記録した。既存UIの表示分岐を限定して変更する検証用のMorpheパッチを追加した。
- **生成メディアの共有** APKのRobinFileProviderの宣言はクローン向けに変わる一方、共有処理には旧authorityが残っていた。実APKの宣言と同じ変換を、所有するプロバイダーの参照にも適用した。Android 17で旧authorityがクローンを指さないことと、修正後のURIでテスト用GIFを読み出せることを確認した。実生成動画と外部アプリの共有画面は未確認。
- **生成メディアの再生、Task履歴、モデル表示、コネクタ、サイドバー** 派生版に機能がある。Task履歴やモデル表示への変更は、アカウント単位の利用条件と通常動作を切り分ける検証が必要。
- **位置情報のエラー** 派生版は送信失敗を報告している。対応版17.78.14.veの位置取得処理には取得失敗とタイムアウトに対する位置情報なしの経路がある。こちらで送信失敗を再現し、その経路で捕捉できない例外を確認してから対処する。 [派生版のv0.4.2](https://github.com/2u1jun/gemini-microg-patches/releases/tag/v0.4.2)
