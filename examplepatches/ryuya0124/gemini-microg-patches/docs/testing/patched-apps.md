# 他のパッチ済みアプリを Gemini から使う

Gemini は他のアプリを元のパッケージ名で探す。YouTube Music の Morphe 版だけがある端末では「アプリをインストールしてください」と返し、両方ある端末では常に元のアプリを開く。「Use patched apps in Gemini」は、元のアプリ宛ての検索と起動を、利用者が選んだパッチ済みアプリに渡す。

## パッチ済みアプリの見つけ方

1. manifest の `*.android.gms.SPOOFED_PACKAGE_NAME`。Morphe と ReVanced の GmsCore support が元のパッケージ名を記録する。クローンの名前には依存しない。
2. 記録がなければ、公式 Clone app の既定名 `<元の名前>.morphe`。

Clone app で任意の名前を付け、GmsCore support も使わないアプリは見分けられない。Google、Gemini、microG は他のパッチが接続するため対象外。

## 利用者の選択

- Gemini の設定に「パッチ済みアプリ」を 1 件追加する。開くとアプリごとに元の版とパッチ版を選べる。対象がなければ項目も表示しない。保存方法は振動の設定と同じ。
- 初期値は元のアプリ。アプリが申告する元パッケージ名は信頼の根拠にならないため、利用者がパッケージ名を確認して選んだ場合だけ切り替える。署名情報を求める問い合わせは Android の結果を使う。
- 選んだアプリが要求を処理できなければ元のアプリを使う。元のアプリがあるときは、その情報を書き換えない。

## 実装

`redirectedCalls` にある Android の API 呼び出しを、同じ幅の invoke-static に置き換える。難読化名を使わないため、新しい Google 版でも定義の追加は不要。API ごとの件数はパッチ適用時のログに出る。クラス名は振動設定の拡張に含め、このパッチを外した場合は `included()` が false のままなので項目も出ない。

- アプリの走査はバックグラウンドで行う。終わるまでは Android の結果をそのまま返す。
- Gemini はアプリ一覧を `InstalledAppsCache.pb` に保存し、サーバーはこれを基に返答する。元のアプリがなく、一覧が現在の選択と合わない場合だけ、起動時に削除して作り直させる。元のアプリがない状態で選択を変えたときは、Google アプリの再起動後に反映される。
- PackageInfoFlags などを受け取る Android 13 以降の API は置き換えていない。17.85.19.ve では互換用の中継クラスからの呼び出しだけだった。

- Google App Package Clone Support は拡張内の完全一致の文字列も書き換える。Google アプリの名前をそのまま書くと、クローン自身がパッチ済みアプリとして表示される。`originalOf` では名前の先頭だけを比較し、`VerifyPatchedApps.kt` で書き換えられていないことを検査する。

## 確認

`VerifyPatchedApps.java` は対象の判定をビルド時に、`VerifyPatchedApps.kt` は元 APK の全呼び出しが置き換わったことを `scripts/verify-apks.sh` で検査する。

2026-12-22、Google 17.85.19.ve.arm64 の単体 APK。

- 既定のパッチをすべて適用し、774 件の呼び出しを置換。変更前後の件数が一致した。
- Android 13 の dex2oat（verify）でパッチ済み APK 全体を検査し、拒否されたクラスはなかった。
- Android 13 の一時エミュレーターで、拡張のコードを試験用アプリに入れて、判定、切り替え、選択画面、実際の起動を確認。コピーのみ、両方あり、任意のパッケージ名、SMS を扱うアプリ、スイッチの切り替え、元のアプリへの切り戻し、アプリ一覧の作り直し。
- 同じ処理を Xposed モジュールで先に試し、実機の Gemini が YouTube Music（Morphe）をインストール済みと認識することを確認した。再生は YouTube Premium の契約がないアカウントではサーバーに断られる。パッチでは変わらない。

- Android 17 の Galaxy で、ログイン済みの Gemini の設定に YouTube と YouTube Music（Morphe）が表示され、Google（Morphe）自身は表示されないことを確認。1 項目にまとめる前の表示で、現在の選択画面は試験用アプリだけで確認した。

[全版の検証結果](assistant-improvements.md)。実サービス経由の再生と音声操作は未確認。
