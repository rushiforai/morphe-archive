# MorpheでGoogle APKを処理するときのメモリ

## Android版Manager

アカウントを登録していないAndroid 12のエミュレータで、同じGoogle 17.80.18.ve.arm64の単体APK（versionCode 301844614、320,120,014バイト）と0.3.15-dev.1を使用した。6 GiB構成でManager 2.10.2と2.11.0-dev.1の標準設定から18パッチを適用してAPKを出力。エクスポートした両出力のパッケージ、DEXと権限、Chat / Task切り替えの分岐を確認した。

Manager 2.10.2の標準設定では、2 GiB構成で最初のAPK処理中にAndroidがメモリ不足でManagerを終了した。6 GiB構成のManager 2.11.0-dev.1では、設定の「Patcher」から「Use embedded VM」をオフにしてManagerを再起動し、同じ単体APKに18パッチを適用した。ログ上のAndroidランタイムのヒープ上限は576 MiB。1秒間隔で観測したパッチ用プロセスの最大RSSは約492 MiB。

同じManager 2.11.0-dev.1と同じAPKを、2 GiBの新規エミュレータでも検証。内蔵VMをオフにして元APKをファイル選択から処理し、ヒープ上限512 MiBで18パッチの適用とAPKの保存に成功した。保存したAPKはクローンの権限・ProviderとChat / Task切り替えのDEX検証に合格した。1秒間隔で観測したパッチ用プロセスの最大RSSは約381 MiB。

分割APKの結合はManagerとPatcherが担当する。パッチの実行より前に結合する経路でメモリ不足になるときは、対応ビルドの単体APKがあればそちらを選ぶか、macOS/Linuxでbaseと対応するsplitを個別に処理する。[分割APKと従来の検証](issue-9-patcher-2.5.md#500-mb-heap-on-a-phone)

## macOS/Linuxでのビルド

中間JARのマニフェストにも対応Patcherのバージョンを記録する。これにより、開発用JARから処理したときに従来方式でリソース全体がデコードされるのを避けられる。通常の実行はDesktop 2.6.3を使う。環境変数 `MORPHE_LOW_MEMORY=1` を付けると、コンパイルに使っている固定版Desktop 2.3.0を512 MiBのJavaヒープで使用する。両方の実行で同じ公開MPPを使える。

同じGoogle 17.80.18.ve.arm64と同じMPPをMacで処理した。RSSにはJavaヒープ以外のメモリも含まれる。

| Desktop | Javaヒープ上限 | 結果 |
| --- | ---: | --- |
| 2.6.3 | 512 MiB | 公開版0.3.14と0.3.15-dev.1の両方でAPKメタデータの読み取り中にメモリ不足 |
| 2.6.3 | 1 GiB | 適用成功、最大RSS 1,323 MiB |
| 2.3.0 | 512 MiB | 適用成功、最大RSS 760 MiB |

Desktop 2.6.3でヒープ512 MiBの場合、入力のAPKを開く段階でPatcherの `BaseModule` からARSCリソース表を読み込んで失敗する。パッチの選択・実行前に発生する。[PatcherのAPK読み取りコード](https://github.com/MorpheApp/morphe-patcher/blob/v2.8.2/src/main/kotlin/app/morphe/patcher/apk/BaseModule.kt)

低メモリオプションでは元APKを確保できたGoogle 7版の標準選択を通過した。固定入力からの `scripts/build-all.sh` も実行し、Googleベース、対応するxxhdpi split、Geminiランチャーの出力と既存のDEX・クローン検証を確認した。17.70.11.veは保存済みの検証用APKで新規オプションを個別に検証したため、この7版に含まれない。Galaxy実機やログイン後の機能確認は別途記録する。
