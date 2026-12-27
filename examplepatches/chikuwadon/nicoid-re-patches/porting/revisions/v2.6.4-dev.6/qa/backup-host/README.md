# 独立設定エクスポート・プレイリスト復元ホスト試験
実適用APKの実DEXを既存EnjarifyでJVMに投影。合成SharedPreferences/SAF/Activity/JSON境界を使用し、実際の端末データ、アカウント・文書・外部ネットワークは使わない。

```sh
python3 qa/backup-host/run.py DEV5_APPLIED.apk ENJARIFY_ROOT ECJ_JAR ANDROID_JSON_JAR ANDROID_API_JAR baseline
python3 qa/backup-host/run.py DEV6_APPLIED.apk ENJARIFY_ROOT ECJ_JAR ANDROID_JSON_JAR ANDROID_API_JAR candidate
```

既存検証のEnjarify checkoutとECJ、Androidコンパイル用JAR、Android系org.json実行用JARを渡す。旧Enjarifyのconst-wide/32 (opcode 17h) が符号拡張しない問題をホスト投影時だけ補正する（正負の32-bit境界を検査）。製品DEXは加工しない。実コードSettingsBackup.knownのUI入口は通さないため、検査対象の主要文字列型3キーのみ事前登録してその入口を代替する。SettingsBackupData本体のencode/decode、PlaylistBackup213、LocalPlaylistData、PlaylistDates262.bulk、既定設定/タイトルの実復元、BackupExport262.pickedを実行する。実機でのファイル選択/権限/プロバイダ挙動は別途確認。
