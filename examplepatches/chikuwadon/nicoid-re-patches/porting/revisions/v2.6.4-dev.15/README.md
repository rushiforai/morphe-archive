# v2.6.4-dev.15 — 動画情報・動画再生のDEX検証エラー修正

固定dev.14（92b9d09c147cc05e8b318511807e66967d077214 / SHA-256 `8e9213f5b40a15ec24f7309e529d6acbc5f021f86692cec5d0f283b7ba7363aa`）からの非公開検証候補。純正nicoid 6.49 / Morphe Patcher 2.9.1対象。正式版・dev版の公開、main、タグ、配信情報は変更しない。

## 原因・修正

Android 17実機では `PlaybackRequest217.request` の `0x189` でレジスタ `v8` が64ビット定数の上位ワードであるにもかかわらず `java.net.URL` として使われ、ARTがクラスの検証を拒否した。このクラスはWatch APIの動画情報・再生経路で使われるため、取得とタブ起動が失敗した。認証の成功/失敗を擬装する変更では解消しない。

- 各リダイレクト反復の実URLを未使用の専用ローカル `v19` に保存し、最終の認証世代照合前に `v8` へ復元する。既存の64ビット長さ上限・読み取り・取消・Cookie・許可URL・TLS・401/403・世代照合の契約は変更しない。追加のレジスタ枠、メソッド参照、型、依存関係は不要。
- 既存の不要mutationメソッド削除が正当に変更したrequestメソッドを認識できるよう、両ランタイム側の厳密なreflection指紋を1件だけ更新する。検査の緩和、削除集合変更、cleanup省略、型登録またはMaterial設定の変更は行わない。保持する7メソッド削除処理が実適用ログで成功することを確認した。
- 実効アプリコードの変更範囲は `PlaybackRequest217` と版表示のみ。その他のdev.14機能を維持する。ローディング表示、投稿者直行、12画面LRU・64論理タブ、丸型直線シーク、Glass UI、再生継続に新規変更はない。

## 検証

```sh
n=porting/revisions/v2.6.4-dev.15
python3 -B "$n/reproduce.py" --cache "$cache" --output "$mpp"
python3 -B .github/scripts/verify_android_mpp.py "$mpp" 2.6.4-dev.15
python3 -B "$n/qa/verify.py" "$cache/verified-2.6.4-dev.14.mpp" "$mpp" --cache "$cache" --applied "$before" "$after"
python3 -B "$n/qa/playback-stream-probe.py" "$after" "$enjarify" "$cache/deps/ecj.jar"
```

- 固定Smali/dexlib2のRegisterType解析を実DEX命令に対して実行する。dev.14でART報告と同じ `0x189` の `LongHi` を再現して拒否し、dev.15のMPPと適用後APKは3個の認証世代チェックの引数型をすべて検証する。JVM変換のみでは検出できなかった障害を再発防止する。これはART実機を実行した試験ではない。
- 既存のauthおよびtransportホスト試験（145/23/11条件）に加え、実request DEXから複数チャンク、EOF直前のアカウント切替、相対リダイレクト、Watch/非Watch間リダイレクト、禁止URL、上限、close/disconnectの18条件を検証する。合成fixtureであり、実サーバーや実アカウントは使用しない。
- dev.14との比較は [metrics.json](metrics.json) に記録。MPP +38 B、署名前APK -20 B、非圧縮DEX +8 B、追加型・メソッド参照数の増加0。外側DEX038、4適用DEXの構造、既存cleanupと余裕（最大method refs 65,533、残3件）を維持する。
- 候補のSHA-256は [candidate.sha256](candidate.sha256)。純正6.49を同じPatcherで両版へ適用し、全型・非DEX資源・両実行形式の指紋変更を [qa/verify.py](qa/verify.py) で照合する。公開物に元APK、適用APK、実機ログ、認証データを含めない。

## 実機確認

Android 17端末で、通常のログイン状態で複数の公開動画を検索結果・ランキング・視聴履歴から開く。動画情報のタイトル・サムネイル・説明の取得、再生開始、コメント、連続した別動画の新規タブ起動、タブ復帰時に失敗トースト/永続ローディングがないかを確認する。小窓・全画面も回帰確認する。必要なら未ログイン状態も確認するが、無理なログアウト、データ消去、認証情報の提供は不要である。実機動作、認証実通信、描画時間等は未確認である。
