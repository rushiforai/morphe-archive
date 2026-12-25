# v2.6.3-dev.8 非公開検証

動作確認を受けた固定dev.7から依存関係を更新する。正式版/devタグ/配信JSONは作成・変更しない。通常Gradle成果物と区別する。

## 実装

- 旧MaterialのR8縮小済みdonorは、最新公式58入力（実Android/JVM variant、元42入力＋16）から到達閉包を再構築した。旧dev.22/23の保存済みソースからprogress/switch keepを回収し、linear/checkboxは現物の非更新入口と反射シグネチャから限定再構築。sliderの混合依存についてはCore ColorUtils/Collection ContainerHelpersKtの純粋2型だけを更新し、残りのUIコード・状態・操作を維持する。676→659型（+31/-48）、非対象332実クラスは一致。実owner13座標中10更新、3同版維持。compiler入力だけの45座標は実runtime更新済みとみなさない。全4330既存リソースID、Manifest、Cast、Media3/通信、ゲームは変更しない。実R配列/既存caller/APIガードを検証する。旧ライセンス/noticeを保ち、新たな公式配布元/owner/修正のnoticeを追加する。
- 旧stock Commons Langの唯一外向け実入口は StringEscapeUtils.unescapeHtml4 で、すでに公式3.22.0由来の隔離vendor20型へ委譲している。旧45型のうち44型とunused field/method、旧削除型を指すMemberClasses注釈だけを廃止。一つの元の実委譲methodは同じ内容で保持し、既存vendor20型の処理を変えない。late Cast後の厳密な実45/20型、外部19caller、annotation/型/反射等の照合を通した場合にのみ反映。未知の外部参照があれば安全に旧互換閉包を維持、変更中の例外時に原状回復する。実対象では44除去のログと適用APKを必ず確認する。
- Manager/desktopのMaterial厳密payload SHA/cap/required-class registryは同一の固定型差分から同期する。従来のstock証明ハッシュ/bytecodeの互換ゲートは変えない。外側DEX038/API26、Materialの内側039を維持する。版の文字列の変更は同長ASCIIの一意のstring_dataのみ、string_ids順序・全型同一・SHA1/Adler32を確認し他のコードbyteを保全する。
- Gradleの残りについて、AGP所有の隔離lint JVM classpathの通常constraint14座標とsettingsのJimfsを更新候補とする。Patcher runtime/provided/testRuntimeとアプリコードを変更しない。通常build、実Gradle解決グラフ、実選択Lint CLIの正/負対照、CodeQLおよび候補再現の合格が採用条件。親所有のKotlin compiler2.4.21、Patcher fork/preview、npm親制約を外さない。

## 再現

JDK21/Python3.11+/固定公式AAPT2、Android SDK37.2、R8/ECJ/Google Smali。正規公開v2.6.2 MPPの固定SHAを経てdev.7を再現し、本版へ続く。stock APKを再現入力とする必要はない。

```sh
rev=porting/revisions/v2.6.3-dev.8
python3 "$rev/reproduce.py" --cache "$PWD/build/v263-inputs" --output "$PWD/build/v263-private/dev8.mpp"
```

既存のSHA一致dev.7を用いるローカル再現時は `--base-dev7` を指定可。CIは省略し、公開基準から全累積経路を検証する。固定 `material-integration-lock.json` の型/DEX/notice SHAと最終MPP SHAが一致しなければ停止する。Morphe Desktop2.8.0/Patcher2.9.1の正規6.49適用は別途実施する。Android実機の描画/操作/回転/通信/AV/Cast/フォント等はホスト検査と別。

## その他残存の判断

元stockの難読化ライブラリは古いmarkerだけで実装版を断定しない。ViewPager1.1.0/SwipeRefreshLayout1.2.0の既往公式ソース由来バックポート、既存アプリABIを保全。旧ExoMedia/ExoPlayerの橋渡し/型、PagerSlidingTabStripの難読化されたABI、Java LAMEの入力sample-rate/ライセンスなどの整合なしに新版JARへ一括交換しない。詳細は別途同梱の個別残存/解除条件を参照する。
