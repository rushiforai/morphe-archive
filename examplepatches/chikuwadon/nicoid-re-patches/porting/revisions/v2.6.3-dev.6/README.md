# v2.6.3-dev.6 非公開検証

この版は、dev.5で検証・承認済みのアプリ機能を維持し、ライブラリの残件を閉包単位で更新する。正本は正式v2.6.2から再現された既存dev.5を入力とするこの専用再現処理である。汎用Gradle成果物とは区別する。正式リリースやdevタグ、配信JSONの更新は行わない。

## Runtime updates

- 通信専用 Kotlin stdlib 2.5.0 / AndroidX Annotation JVM 1.11.0 donor（実APKでは旧版と同様に77 annotation-only型を除去）。既存の全366型を起点に887型の閉包を構成する。追加型521を両ローダーの実台帳に厳密に照合。TLS/OkHttp/Okioは変更しない。
- Cast依存59件のうちdev.5で保留した30件について、本版で既存22座標を安定版へ更新する。Lifecycle/SavedState、Kotlin/Coroutines/Collection、Tracing、Transport/Firebase、VersionedParcelable、Media/MediaRouter、VectorDrawable/Animated、Loaderを含む。新規推移3座標を追加し、Core 1.17.0/ Core-viewtree 1.0.0 は既に採用した版の不足する型/IDだけを補う。別namespaceの同じ座標は独立した実コードとして扱う。残る8はActivity/AppCompat両座標/Core両座標/DrawerLayout/Fragment/RecyclerViewであり、一律更新はしない。
- 公式Media/MediaRouterのXML10件をCastスコープ用の別リソースIDとして追加し、従来のID/値/Manifest/旧XMLを維持する。公式の新版ライブラリが廃止し、元APKにもなかった旧properties6件を削除する。メタデータのみで偽の版を表示しない。
- Kotlin/Coroutinesの新規補助型を含む全Castの新旧型、ABI、資源ID、未解決参照、供給元推移/逆向き要求を照合した上で採用する。旧SDKで利用できないAPIは既存のガード付き分岐、または本アプリに呼出経路のない入口として区別する。

## Reproduce

Linux、JDK21（コンパイラ用system image含む）、Python3.11以上、patchが必要。公開済みv2.6.2から公式artifactの固定ハッシュを検証して構築し、この版の候補SHAを最後に検査する。stock APKは再現の入力ではない。AAPT2、SDK、Desktop JARも固定し、既存の公開MPPのコンパイル済み資源を用いてのみ新資源をリンクする。

```sh
rev=porting/revisions/v2.6.3-dev.6
python3 "$rev/reproduce.py" --cache "$PWD/build/v263-inputs" --output "$PWD/build/v263-private/dev6.mpp"
```

利用者が既に持つ、保存版とバイト一致するdev.5を使用する場合のみ `--base-dev5` を追加できる。同一SHA以外は拒否する。CIでは省略し、公開基準から全経路を起動する。MPP容器検査と適用APK検査は別である。Android 26（8.0）向け外側DEX038/既存の安全なフォールバックを維持し、リリース権限・署名前提を変更しない。

正規のnicoid 6.49にMorphe Desktop 2.8/Patcher2.9.1で適用する。実機/サインイン済みサービス/Chromecastの挙動は、静的リンク、ホスト試験、パッチ適用だけでは証明されない。
