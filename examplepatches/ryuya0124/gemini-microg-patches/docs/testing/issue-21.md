# Gemini をホームから開き直すテスト

[Issue #21](https://github.com/ryuya0124/gemini-microg-patches/issues/21) では、Xiaomi 12T Pro の HyperOS 3（Android 15）で、白いカードが履歴に残り、アイコンをタップしても会話に戻れないと報告された。

## 2026-12-27 の比較

Google 17.86.10.ve.arm64 と Gemini 444（minSdk 29）を両方とも既定の選択で処理。テスト用 AVD で両アプリを停止してから起動し、ホームに戻ってランチャーと同じ MAIN / LAUNCHER で3回開き直した。

| Android | 0.3.35 | 0.3.36 |
| --- | --- | --- |
| 12 | 起動用タスクが残る | 新しい余分なタスクなし。3回とも同じ会話タスクへ復帰 |
| 15 | 初回起動後に空のタスクが残る | 余分なタスクなし。3回とも同じ会話タスクへ復帰。ドロワーのアイコンをタップしても復帰 |
| 17 | 余分なタスクなし | 余分なタスクなし。3回とも同じ会話タスクへ復帰 |

Android 15 の旧版では、Google 側の MainActivity に遷移した後、Gemini 側の BardEntryPointActivity のタスクは Activities=[]、autoRemoveRecents=false で履歴に残った。新版では起動用 Activity だけに excludeFromRecents と autoRemoveFromRecents を設定。Google 側の会話タスクは履歴に残す。

Android 12 の上書き直後は、旧版で MAIN を付けずに作った空の履歴が1件残った。その起動方法でもう一度開いて古いタスクを入れ替え、再試験した。上書き前のカードが残る場合は履歴から一度閉じる。

HyperOS でアイコンから復帰できない現象そのものは AVD の旧版で再現せず。白いカードと復帰失敗との因果関係は未確定。Android 15 は未ログインで、判定対象はアクティビティとタスクの状態。

## 再実行

パッチ済みのペアを入れたテスト用エミュレーターで実行。両方のアプリを強制停止する。端末のデータは消去しない。

```sh
node scripts/emulator/test-gemini-reopen.mjs --serial emulator-5638 --avd Reopen35 --sdk 35
```

新しい版では、Google 側が前面に戻ること、同じタスク ID が履歴に残ること、Gemini 側の余分な履歴がないことを確認する。0.3.36 では Google 11入力（10版）と Gemini 7入力（4版）で既定パッチを再適用し、Gemini の全入力で起動用 Activity の両属性を確認した。
