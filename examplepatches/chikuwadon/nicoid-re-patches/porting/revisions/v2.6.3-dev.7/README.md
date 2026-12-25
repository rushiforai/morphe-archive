# v2.6.3-dev.7 非公開検証

この版は、固定SHAのdev.6を基準とし、上部ガラス風タブの固定ヘッダー重複、同じタブ内の投稿者子画面の終了時保存/復元、およびCast依存の残8を対象とする。汎用Gradle MPPとは区別する。正式版/devタグ/配信JSONは作成・変更しない。

## 実装

- 上部タブとページの固定ヘッダー（投稿者画面のShorts/Seriesなど）が干渉する場合は、共通構造判定で実スペーサーを保持する。単独の一覧が領域全体を使用する場合のみ内部重なりを利用し、リストの旧clip/padding、選択バー、Playlistの専用FAB/foot、下部タブや旧ガラス設定を正規経路で維持/解除する。
- 投稿者同タブの投稿動画/Series等の冷間復元について、同一選択・ユーザー・画面kind・App発行済みnonceを保つ。native launch成功直後に私有タブ状態を記録し、失敗・Back・別スロットを区別する。投稿動画は元のアプリクリック経路の内部route tokenを復元し、実ListFragmentで既存HTTPS API URLに変換する。HTTP通信や許可ホストの拡張は行わない。
- Castの旧59座標で残っていたActivity、AppCompat二座標、Core二座標、DrawerLayout、Fragment、RecyclerViewを公式安定版へ一体更新する。10追加runtime依存（Activity KTX、Lifecycle系、Emoji2系、NavigationEvent、PoolingContainer、Compose Runtime Annotation、Resourceinspection Annotation等）を公式閉包から選び、他の所有元へ一律overrideしない。既存縮小省略型のFingerprint系6は旧と同じ非収録とし、外部caller/文字列参照なしを確認する。全72座標を採用版・保有版で明示する。
- 変更のある公式レイアウト/テーマ/値等をCast専用の新IDへリンクし、旧3,942資源IDと全既存構成値・従来XMLを維持する。新追加388ID、164ファイルの許容範囲を固定し、39 R型の値・添字・配列を再生成する。古い端末へ新Startup機能を強制せず、default false / API26以降 true の実qualified boolを保持した非公開providerのみを追加する。権限・既存Manifestは変えない。
- 開発ツールの同じ互換リリース系列に限定した18 GA候補を、通常constraintsで狭いsettings/Smali/compile-only構成に適用する。Morphe Patcherの供給runtime、旧隔離所有元、開発Kotlin2.4.21とCodeQL互換を維持する。依存実解決および通常build/CodeQLで検証する。

## Reproduce

Linux/JDK21/Python3.11+/patch。公式公開v2.6.2から前回バイト一致のdev.6を再現し、本版に続く。stock APKを再現入力として要求しない。固定公式入力からAAPT2でR/qualified binary XMLを生成し、Strictなreviewed closure・input/output SHA、最終MPP SHAを検査する。

```sh
rev=porting/revisions/v2.6.3-dev.7
python3 "$rev/reproduce.py" --cache "$PWD/build/v263-inputs" --output "$PWD/build/v263-private/dev7.mpp"
```

すでに保存版と完全同一のdev.6を保有する場合のローカル再試験だけ `--base-dev6` を指定できる。CIは省略し、公開基準から全累積経路を実行する。旧Android向けMPP外側DEX038/API26を維持する。Morphe Desktop 2.8/Patcher2.9.1で正規6.49へ適用する。実機の描画/Cold start/通信/AV/Castは静的・ホスト検証とは異なる。

なお非Castの旧stock/multi-namespace Material donorには型・メソッド・フィールドがR8で特殊化/併合・難読化されたものが残る。版markerや入力POMだけを実行時ライブラリの完全な版証明とせず、公式JARのwhole replacementで既存caller ABIを失う構成は採用しない。
