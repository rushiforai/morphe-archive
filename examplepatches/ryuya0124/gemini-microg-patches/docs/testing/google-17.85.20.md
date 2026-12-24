# Google 17.84.16.sa と 17.85.20.ve / sa

ローカル検証版 `0.3.31-dev.2`。公開済みの v0.3.30 にこの追加分は含まれない。

| Google 単体 APK | versionCode | Manager 標準選択 | Gemini 444 からの起動 |
| --- | ---: | --- | --- |
| [17.84.16.sa.arm64](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-84-16-release/google-app-17-84-16-sa-arm64-3-android-apk-download/) | 301851801 | 21 件、警告なし | ログイン案内を表示 |
| [17.85.20.ve.arm64](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-85-20-release/) | 301853776 | 21 件、警告なし | ログイン案内を表示 |
| [17.85.20.sa.arm64](https://www.apkmirror.com/apk/google-inc/google-search/google-app-17-85-20-release/google-app-17-85-20-sa-arm64-android-apk-download/) | 301853781 | 21 件、警告なし | ログイン案内を表示 |

すべて arm64-v8a、minSdk 30。元 APK の署名は既存の Google APK と照合済み。入力の SHA-256 と各フックは[版別一覧](../versions/README.md)に記録した。Google 17.78.14.ve、17.78.15.sa、17.80.18.ve は今回の対応表から外した。17.80.18.sa は残る。

## 再現と確認

1. ベータ版の掲載が先行すると、後から掲載される安定版の別バリアントを見落とせる。APKPure に ve しかない場合は [APKMirror](https://www.apkmirror.com/apk/google-inc/google-search/) で同じ番号の sa と直近の安定版も確認する。`node scripts/watch-apk-updates.mjs --review` は通知記録を変更しない。REVIEW は未確認の候補で、配布や対応を保証しない。
2. 17.85.20.ve の適用先は 17.85.19.ve と一致。sa は同じ版番号でも別の DEX。最初の試験で両 sa とも仕事用プロファイルの判定位置が合わず、探索がクラス初期化処理まで拾って失敗した。メソッドの一致を確認し、版別に分岐の位置と参照先を照合した。
3. 振動設定も両 sa で失敗した。グループの作成順とマニフェスト上の Satin 起動クラスを確認し、17.85.20.sa は追加の 1 メソッド内の 2 呼び出しを含めて全 39 箇所を照合した。新しい sa でも起動クラスと振動の呼び出し数を実測する。
4. 追加 3 版に `bash scripts/prepare-apk-update.sh OLD.apk NEW.apk --verify` を実行。Morphe Desktop 2.8.0 で Google 10 版と Gemini 4 版、別バリアントを含む 16 入力の標準パッチとクローンの検査が成功した。
5. Android 14 arm64、RAM 6 GiB、microG RE 7.6.2 の検証専用エミュレーターで Morphe Manager 2.12.0 に MPP を読み込ませた。Gemini 361 が案内されるため、元の 444 をファイルから選択。5 パッチが警告なしで完了した。Manager が保存した APK を ADB でインストールし、Google を表の順に新規導入、上書き更新した。3 版とも Gemini から microG のアカウント追加画面まで進み、Google の Discover はログイン案内を表示した。
6. 17.84.16.sa の新規導入後は起動待ちが 10 秒でタイムアウトした。Android の起動ログは 10.62 秒と再試験で 10.61 秒。画面到達を確認し、強制停止後の起動は 0.74 秒。対象アプリのクラッシュや ANR の記録はなかった。
7. Manager 出力の 3 版すべてで `test-assistant-policy.sh` の元 APK と適用後の比較、`test-conversation.sh` の 159 ケース、`test-photo.sh` の 8 ケースに成功。後二者の第 3 引数は `-` を使った。ここでの比較元は旧パッチ版を想定するため、未加工の元 APK を渡すとテストの前提が成立しない。

今回は未ログインでの検証。アカウント追加後のチャット、Task の実送信、画像・動画、実機の振動、分割 APK の結合は未検証。Android 版 Manager が 444 に対し 361 を勧める挙動は残る。

## 正式版 0.3.31

- 正式版 MPP を Morphe Desktop 2.8.0 で全 16 入力に適用し、全件で標準パッチとクローン検査に成功。
- 17.85.20.ve と 444 の上書き用ペアは Google のみ Play ストア更新停止を維持。複数バンドルの指定順で Google 側が元の画像になったため、[アイコン検証手順](launcher-icons.md)のとおり、更新停止用バンドルと設定を先に、当プロジェクトのバンドルと設定を後に指定した。再署名した APK で Google、履歴、Gemini の 3 か所の C を描画して照合した。
- Android 14 arm64 の検証用エミュレーターに旧ペアを入れてから上書きし、最終署名版で Gemini のログイン案内、microG のアカウント追加画面、未ログイン時の Discover を確認。アシスタントとモデルの判定、会話 159 件、写真 8 件、Drive 選択の合成テストも成功。ログイン後の会話は未検証。
