# バージョン別フック記録

パッチが実際に読む定義は `src/main/kotlin/app/morphe/patches/google/common/versions/` のKotlinファイルです。このディレクトリのJSONはその定義から生成した閲覧・比較用の記録です。JSONを手で編集せず、定義を変更して再生成します。

| アプリ | 実行用定義 | 閲覧用記録 |
| --- | --- | --- |
| Google 17.82.15.ve.arm64 / 301847836 | [Google_17_82_15_ve.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_82_15_ve.kt) | [JSON](com.google.android.googlequicksearchbox/17.82.15.ve.arm64.json) |
| Google 17.82.15.sa.arm64 / 301847841 | [Google_17_82_15_sa.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_82_15_sa.kt) | [JSON](com.google.android.googlequicksearchbox/17.82.15.sa.arm64.json) |
| Google 17.82.19.ve.arm64 / 301847980 | [Google_17_82_19_ve.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_82_19_ve.kt) | [JSON](com.google.android.googlequicksearchbox/17.82.19.ve.arm64.json) |
| Google 17.84.16.ve.arm64 / 301851796 | [Google_17_84_16_ve.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_84_16_ve.kt) | [JSON](com.google.android.googlequicksearchbox/17.84.16.ve.arm64.json) |
| Google 17.84.16.sa.arm64 / 301851801 | [Google_17_84_16_sa.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_84_16_sa.kt) | [JSON](com.google.android.googlequicksearchbox/17.84.16.sa.arm64.json) |
| Google 17.85.19.ve.arm64 / 301853740 | [Google_17_85_19_ve.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_85_19_ve.kt) | [JSON](com.google.android.googlequicksearchbox/17.85.19.ve.arm64.json) |
| Google 17.85.20.ve.arm64 / 301853776 | [Google_17_85_20_ve.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_85_20_ve.kt) | [JSON](com.google.android.googlequicksearchbox/17.85.20.ve.arm64.json) |
| Google 17.85.20.sa.arm64 / 301853781 | [Google_17_85_20_sa.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_85_20_sa.kt) | [JSON](com.google.android.googlequicksearchbox/17.85.20.sa.arm64.json) |
| Google 17.86.10.ve.arm64 / 301855468 | [Google_17_86_10_ve.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_86_10_ve.kt) | [JSON](com.google.android.googlequicksearchbox/17.86.10.ve.arm64.json) |
| Google 17.86.10.sa.arm64 / 301855473 | [Google_17_86_10_sa.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Google_17_86_10_sa.kt) | [JSON](com.google.android.googlequicksearchbox/17.86.10.sa.arm64.json) |
| Gemini 1.0.995038376 / 345 | [Gemini_1_0_995038376.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Gemini_1_0_995038376.kt) | [JSON](com.google.android.apps.bard/1.0.995038376.json) |
| Gemini 1.0.1009090390 / 353 | [Gemini_1_0_1009090390.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Gemini_1_0_1009090390.kt) | [JSON](com.google.android.apps.bard/1.0.1009090390.json) |
| Gemini 1.0.1029085851 / 361 | [Gemini_1_0_1029085851.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Gemini_1_0_1029085851.kt) | [JSON](com.google.android.apps.bard/1.0.1029085851.json) |
| Gemini 1.0.411.1041356000.0-release / 444 | [Gemini_1_0_411_1041356000_0_release.kt](../../src/main/kotlin/app/morphe/patches/google/common/versions/Gemini_1_0_411_1041356000_0_release.kt) | [JSON](com.google.android.apps.bard/1.0.411.1041356000.0-release.json) |

## 記録する内容

- packageName、versionName、versionCode、元APKとsplitのSHA-256
- クラス、メソッド、DEXシグネチャ、フィールド名・型
- 探索に使う文字列、期待する変更箇所数、レジスタ条件
- 確認した端末・プロファイル・結果、既知の制約
- 採用しなかったパッチはenabled=falseと理由を記録

`observedRegisters` は観測値、`minRegisters` / `maxRegisters` はパッチが要求する範囲です。処理そのものの定数（true、権限要求コードなど）や共通のGMS置換表はパッチ側に残します。

## 新バージョンを追加する

1. 既存ファイルを残したまま、新バージョン用Kotlinファイルを追加する。
2. versionNameとversionCodeを完全一致で記録し、APKハッシュを計算する。
3. DEXを確認してクラス・メソッド・フィールド・アンカー・変更数を更新する。旧難読化名をそのままコピーして対応済みとしない。
4. `VersionHookRegistry.profiles` に追加する。広い正規表現や汎用フォールバックは使わない。
5. その版をローカルビルドの入力にする場合は `inputs/` と `config/inputs.sha256` を更新する。以前の版の定義・ハッシュ記録は削除しない。
6. コンパイルし、閲覧用JSONを生成する。

```sh
scripts/compile-patches.sh
scripts/check-hook-profiles.sh --write
scripts/check-hook-profiles.sh
scripts/build-all.sh
scripts/build-mpp.sh
```

7. Google・Gemini の両方の追加手順に、実機ログイン・チャットと [Issue #13 の動作確認6項目](../templates/issue-13-regression.md) と [Issue #15・#16 の動作確認表](../templates/issue-15-16-regression.md) を含める。結果・未確認の範囲を validation と HANDOFF に記録する。JSONを再生成してコミットする。

登録していないversionNameや異なるversionCodeでは適用を停止します。APKの厳密な内容一致はローカルビルドのハッシュ検証で行います。バージョン名が同じでも改変されたAPKをMorpheに手渡した場合、ハッシュ検証の代替にはなりません。

## この整理で修正した古い記録

- トランポリンの旧記録 `Lauby;.a` は検証済みAPKと不一致。実際は `Laiwk;.f(Lfnbp;Lgtij;)Ljava/lang/Object;`。
- `17.54.*`、`1.0.*`、全バージョン用フォールバックを廃止し、検証した版だけを登録。
- Web転送回避の2つのfingerprintは同じメソッドを指す。今回は動作を変えず既存の2命令挿入を保持し、その事実を記録。
- エラー19、権限要求、プロセス判定の検証コードも共通定義を参照し、難読化名の二重管理を解消。

CIは未登録版・異なるversionCodeの拒否、入力ハッシュと定義の整合性、生成JSONとの差分を検証します。検証コードは `scripts/kotlin/VerifyVersionProfiles.kt`。

## フックが見つからない場合

[フック解析ガイド](../hook-analysis.md) に文字列から候補を探す手順と今回の失敗例を記録しています。[調査テンプレート](../templates/hook-investigation.md) を版ごとに残してください。

2026-11-03追加: Google `17.70.11.ve.arm64` / Gemini `1.0.995038376`。元APKは端末インストール済みのオリジナルから抽出。新版のセキュアフォルダ動作をユーザー確認済み。通常領域・強制停止・端末再起動は新版で再検証していません。

2026-11-10: Google `17.72.17.ve.arm64` を追加。候補探索は `analysis/dexkit/README.md`、新版の条件分岐変更は `docs/hook-analysis.md` を参照。

## サポートを終了した版

Google 17.80.18.sa と 17.80.19.ve の最終対応版は [v0.3.31](https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.3.31) です。

Google 17.78.14.ve、17.78.15.sa、17.80.18.ve の最終対応版は [v0.3.30](https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.3.30) です。

Gemini 332 は 444 の追加に伴い対象外としました。332 の最終対応版は [v0.3.26](https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.3.26) です。

Google 17.72.17.ve.arm64（301831138）と 17.76.20.ve.arm64（301838242）は 17.84.16.ve と 17.85.19.ve の追加に合わせて対象外としました。[従来の定義](https://github.com/ryuya0124/gemini-microg-patches/tree/v0.3.26-dev.7/docs/versions/com.google.android.googlequicksearchbox)を参照できます。

Google 17.54.18.ve.arm64（301800642）と 17.70.11.ve.arm64（301827586）の最終対応版は [v0.3.20](https://github.com/ryuya0124/gemini-microg-patches/releases/tag/v0.3.20) です。[当時のフック定義](https://github.com/ryuya0124/gemini-microg-patches/tree/v0.3.20/docs/versions/com.google.android.googlequicksearchbox) はタグから参照できます。Gemini ランチャーの対応版は変更していません。
