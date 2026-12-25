# v2.6.3-dev.4 非公開検証

実機で報告された通常再生の上部タブの重なりは、ページ内リストが見つかる場合だけタブ用スペーサーをなくす処理に対応する。上部配置でプレイヤー表示中は共通の復元経路を通してスペーサーを維持する。動画情報の再生ボタンと下部配置の動作は維持する。

複数選択は共通のガラス設定、描画、一覧の余白管理を利用する。ヘッダーとフッターの実測高を使い、隣接するリストに対して余白を一元管理する。複数登録では単体登録と同じ length を保存し、同一フォルダ・動画IDの既存値は空の場合のみ補う。過去の登録をネットワークで再取得する処理は含まない。

## 再現

公開済みのタグ・固定入力を変更せず、私有の dev.3 MPP を入力とする。Gradle の通常ビルドだけではこの候補を生成しない。inputs.json の各 URL を作業ディレクトリの対応パスへ取得する。ビルド時に全ハッシュを照合する。JDK 21、Python 3、Linux でリポジトリのルートから実行する。

```sh
r=porting/revisions/v2.6.3-dev.4
python3 "$r/test_layout.py" "$tools/deps/ecj.jar"
python3 "$r/build.py" "$base" "$tools" "$out"
python3 .github/scripts/verify_android_mpp.py "$out" 2.6.3-dev.4
java -jar "$desktop" patch --unsigned -p "$out" -o "$apk" "$stock"
python3 "$r/verify.py" "$out" "$apk" "$tools"
```

Desktop 2.8.0 / Patcher 2.9.1 で nicoid 6.49 に適用した。Desktop と Android の必須クラス集合に SelectionSurface263 と Okio Throttler の時刻取得関数を追加した。外側は API 26 / DEX 038 である。Okio JVM 3.19.0 は既存の分離名前空間に再配置した。縮小された Kotlin 2.1.21 には FunctionReferenceImpl がないため、内部の時刻取得関数のみ Function0 を直接実装し、nanoTime 呼び出しとブリッジを維持する。NetworkCheck.java は通常の OkHttp JVM 5.5.1、Okio JVM 3.19.0、Kotlin stdlib 2.1.21 をクラスパスにして実行する。端末上の通信は別途検証が必要である。

実機確認項目は上部/下部タブ、タップ/スワイプ、再生開始と全画面復帰、ガラス設定の有効/無効、複数選択中のスクロールと終了、複数登録後の各行と合計時間、通信・Cast である。Android 17、Android 8、Fire OS、Fold7 は本候補では未確認である。
