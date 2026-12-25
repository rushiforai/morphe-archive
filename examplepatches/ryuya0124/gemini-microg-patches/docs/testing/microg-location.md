# microG の位置情報サービスへの接続

Google アプリは位置情報サービスを `com.google.android.location.internal.GoogleLocationManagerService.START` で探す。microG RE が公開するのは `app.revanced.android.location…` だけなので接続できず、「Gemini location fallback」の代替処理だけが働いていた。車載画面の音声アシスタントでは、位置情報の応答がないと質問ごと取り消された。

## 対応

サービス名を返す箇所で `serviceAction` を呼び、microG に位置情報の権限があり、サービスが見つかる場合だけ microG の名前に変える。一律に置き換えない理由は次のとおり。

- microG は位置を得られない間、応答を返さない。Gemini の `fetchFreshLocation` は期限を付けずに待つ。権限がない環境で接続先だけを変えると、これまですぐ動いていた代替処理に進めなくなる。
- 権限があっても測位できない場合があるため、10 秒で待機を終えて代替処理に進む。

対象はサービス名の文字列から探す。17.85.19.ve では `Leexf;->d` の 1 件。該当がない版では従来の代替処理だけを使い、その旨をログに出す。

## 確認

2026-12-22。

- microG RE 7.4.0 の manifest と Android 13 のサービス検索で、公開名が `app.revanced.android.location…` だけであることを確認。
- Google 17.85.19.ve.arm64 に既定パッチを適用し、`scripts/verify-gms-routing.sh` と同じ検査に成功。この検査は、元のサービス名の直後に `serviceAction` の呼び出しがない場合に失敗する。
- Android 13 のエミュレーターで、microG なし、権限なし、権限ありのサービス名を確認。応答あり、接続不可、別のエラー、取り消し、応答なしの 5 とおりも確認し、応答なしは約 10 秒で終了した。
- 同じ名前の変更を Xposed モジュールで行った実機では、microG に接続した。

[全版の検証結果](assistant-improvements.md) と [4 地点の追加確認](assistant-fallbacks.md)。車載画面からの質問は未確認。
