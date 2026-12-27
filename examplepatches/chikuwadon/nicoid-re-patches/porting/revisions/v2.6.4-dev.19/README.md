# v2.6.4-dev.19：検証用MPPの圧縮・開発環境の改善

dev.18からアプリの画面・表示・操作・通信・再生ロジックは変更しない。端末側の変更はパッチの版表示のみ。正式版・dev版の公開、main・タグ・配信情報の更新は行わない。

| | dev.18 | dev.19 | 差 |
|---|---:|---:|---:|
| MPP | 11,850,967 B | 11,408,309 B | −442,658 B（−3.74%） |
| 純正6.49適用APK（署名前） | 15,485,465 B | 15,485,469 B | +4 B |
| APKクラス数 / 非DEX資源 | 21,250 / 2,866 | 21,250 / 2,866 | 0 |
| APK method IDs、DEX 1～4 | 65,533 / 18,756 / 65,500 / 28,674 | 同左 | 0 |

## 配布ファイルと処理負荷

- 同じdev.19の圧縮前MPPは11,850,965 B。両者をMorphe Patcher 2.9.1で純正6.49に適用したAPKは全2,870エントリだけでなくファイル全体がバイト一致した（SHA-256 e09b3f2ddcdd792618c5b5d0e78bf418433cd2a1a21b0752011bfa75fcf9b35c）。dev.18との違いは1つのDEX内の版番号とその整合フィールドのみ。アプリの実行速度改善ではない。
- ZIPの格納サイズ、オフセット、入れ子Cast ZIPに必要なCRCだけを更新する。元の140外側エントリ・内部Cast 4エントリの全名称・順番・日時・属性・コメント・内容を確認した。9個のDEX・全100ライセンス/通知を維持。既存の資源や第三者表示を削らない。
- 開発ホスト専用の公式py-zopfli 0.4.3をサイズ・SHA-256で固定。アプリ・MPPに圧縮ライブラリを追加しない。CPython 3.10+の対応Linux/Windows/macOSのwheelを選択し、不一致・対象外は失敗する。8配布物でダイジェストとZIP展開を確認。実際のMPPの完全な再現・適用はLinux x86-64で実施し、他OSでの同一SHAは未確認。
- 同じdev.18を版番号も変えず圧縮した独立2回は71.9/72.5秒。JDKホストで全エントリ読出し・CRC照合する24交互ペアはwall中央値503→558ms（約+55ms）、CPU約+11%。配布容量の削減と引き換えに生成・全展開時間が増える。Android実機のパッチ時間・FPS・電池は未測定。

## 開発ホスト

- AGPホストのJNA core/platformを5.6.0→5.19.1に更新する。通常のsettings buildscript constraintsで揃え、Gradle9.9.4配布物の5.17.0やAndroid実行用依存・再現履歴は変更しない。Linuxの実Gradle solver、AGP由来クラス、JNI、フォールバックを比較した。[試験と制約](qa/host-jna.md)。Windows/macOSは関連変更があったdev pushに限り両版を比較する。対象コミットのCIと、未試験環境（Rosetta翻訳実行・ARM64上のWindows等）を区別する。
- 機能回帰テスト用の固定5 JARを正規のMaven 2経路で照合し、SHA-256で固定した。キャッシュ再利用・配置直前も照合し、失敗時は既存の展開先を維持する。ZIP構造とクラスの確認も保持する。
- CIでのファイル一括読込みを256 KiBの共通バッファでのSHA-256に置き換えた。同じ11,850,967 BのMPPで10交互ペアを比較：Pythonピーク追跡メモリ11,855,593→267,465 B、ホストCPU中央値12.92→12.39ms。この数値はハッシュ照合処理のみで、CI全体の短縮率ではない。

## 再現

    revision=porting/revisions/v2.6.4-dev.19
    python3 -B "$revision/reproduce.py" --cache "$cache" --output "$candidate"
    python3 -B "$revision/qa/verify.py" "$cache/verified-2.6.4-dev.18.mpp" "$candidate" --cache "$cache" --applied "$baseline_apk" "$candidate_apk"
    python3 -B .github/scripts/test_ci_file_inputs.py

通常圧縮版の再構成SHAも固定し、入れ子再圧縮のために旧版の厳格な判定は緩めない。Morphe実適用、v2/v3署名、ZIP・CRC・DEX、Watch取得回帰・共通アウトラインをホスト検証。実受信機、実際の描画、端末FPS等を代替するものではない。次のUI改修は含まない。
