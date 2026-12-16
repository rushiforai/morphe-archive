# Force TV Patches for Morphe

Morphe patches that make apps believe they are running on an Android TV, so a phone build that secretly contains a TV interface will actually use it — on any device, with no root and no bootloader unlock.

**[➕ Add to Morphe](https://morphe.software/add-source?github=kabukabu-a11y/force-tv-patches&name=Force+TV+Patches)** — open this link on the Android device where Morphe Manager is installed, and the source is handed to Morphe directly.

Or add the source manually in Morphe Manager (Sources → + → Remote), using any of these:

```
github.com/kabukabu-a11y/force-tv-patches
https://raw.githubusercontent.com/kabukabu-a11y/force-tv-patches/main/patches-bundle.json
```

**Rooted with LSPosed / Vector?** [Force TV for LSPosed](https://github.com/kabukabu-a11y/force-tv-lsposed) does the same system-wide via module scope, with no re-patching on app updates.

日本語の説明は下半分にあります。

## How it works

Android gives apps two standard ways to detect a TV, and a lot of apps gate their TV interface behind exactly these checks:

1. **Leanback system features** — `PackageManager.hasSystemFeature("android.software.leanback")` (or `android.software.leanback_only` / `android.hardware.type.television`). This is the method the Android documentation recommends.
2. **UiModeManager** — `UiModeManager.getCurrentModeType() == Configuration.UI_MODE_TYPE_TELEVISION`.

The universal patches find the small boolean helper methods that perform these checks and make them always answer "yes, this is a TV". The feature names are platform constants, so the fingerprints keep working even in obfuscated apps, and no app version is pinned.

This can only unlock a TV interface that **already exists inside the same APK** and is gated **only** by device-type detection. If the TV interface lives in a separate TV-only APK, or the app additionally checks signatures, integrity or server-side flags, no detection patch can help (see Compatibility).

## Patches

| Patch | Target | Default | What it does |
|---|---|---|---|
| Force TV mode for Zangetsu | Zangetsu (any version; verified on 2.3.6) | On | Precise patch for Zangetsu: flips both of its TV checks — the `isTv` device channel used by the Dart UI, and `Globals.isAutoTv` in the built-in CloudStream plugin host — hides the yellow focus box phones draw, and runs fullscreen (no status or navigation bar). |
| Gboard TV | Gboard leanback (Android TV) build 14.5.08.646428777-tv_release | On | Makes the leanback build of Gboard — the only variant with the TV keyboard UI — installable and usable on phones and tablets: relaxes the required leanback feature, disables its signing-certificate check, and renames the IME to "Gboard TV". Apply to the `-tv_release` APK, not the phone build. Package name is unchanged, so combine with Morphe's Clone app patch to keep the regular Gboard alongside. |
| Force TV mode (leanback check) | Universal | **Off** | Makes every boolean method that references a leanback feature string return true. Experimental heuristic. |
| Force TV mode (UiModeManager check) | Universal | **Off** | Makes every boolean method that queries `UiModeManager.getCurrentModeType()` return true. Experimental heuristic. |
| Rename app (add TV suffix) | Universal | **Off** | Appends " TV" to the app name: "Zangetsu" → "Zangetsu TV". Experimental — often has no effect. |
| Rename app (add (TV) suffix) | Universal | **Off** | Appends " (TV)" to the app name: "Zangetsu" → "Zangetsu (TV)". Experimental — often has no effect. |
| Hide focus highlight | Universal | **Off** | Hides the yellow-green box Android draws around the focused view on phones and tablets (real TVs turn it off). Adds `android:defaultFocusHighlightEnabled=false` to the app's themes. Use together with a Force TV patch; already included in the Zangetsu patch. |
| Fullscreen (hide status and navigation bars) | Universal | **Off** | Hides the status bar (clock) and navigation bar, like a TV that has neither. Swipe from the screen edge to show them briefly. Use together with a Force TV patch; already included in the Zangetsu patch. |

Notes on the universal patches:

- They fail with a clear message when the app contains no matching detection code, instead of silently doing nothing.
- Morphe requires universal patches to be declared off by default, so enable them per app when patching.
- The heuristic can, in principle, catch a boolean method that mixes the TV check into a larger decision. If an app misbehaves after patching, turn the universal patches off for that app first.
- The rename patches edit the label string resource (or a literal manifest label). Per-locale labels, if an app defines them, keep the original name.

## Install

1. Install [Morphe Manager](https://morphe.software).
2. Add this patch source with the **Add to Morphe** link above, or paste the repository URL manually.
3. Pick the app you want to patch and select the TV patch that matches its detection method (for Zangetsu, use its dedicated patch; for anything else, try the leanback variant first, then the UiModeManager one).
4. Patch and install. The patched app has a different signature than the original, so either uninstall the original first — or keep both, see the next section.

## Keeping the original app: Clone app

Morphe's official patch bundle includes a universal **Clone app** patch that changes the package name of the patched app (".morphe" is appended by default), so the patched copy installs *alongside* the original instead of replacing it.

Combine the two sources: apply **Clone app** (from the official Morphe Patches source) together with a TV patch from this source, and you get a separate "TV edition" of the app while the untouched original — and its data — stays exactly as it was. This is also the easiest way to test the experimental universal patches safely.

## Gboard TV setup

Gboard is a special case: the phone build contains **no TV keyboard UI at all** — no detection patch can unlock what is not there. The TV keyboard only exists in the separate leanback (Android TV) build, which normally refuses to install on phones. The **Gboard TV** patch removes that barrier.

1. Add this patch source (see Install above) and pick **Gboard** in Morphe Manager.
2. When Morphe guides you to obtain the original APK, make sure you get the **leanback build**: version `14.5.08.646428777-tv_release-arm64-v8a` (the version name ends in `-tv_release`). The phone build will not work — the patch fails with a clear error if applied to it.
3. Select the **Gboard TV** patch. To keep the regular Gboard alongside, also select **Clone app** from the official Morphe Patches source; without it, the patched build replaces the regular Gboard.
4. Patch and install.
5. Enable the new keyboard: Android Settings → System → Keyboard → On-screen keyboard → turn on **Gboard TV**, then switch to it from the keyboard picker (or your IME switcher).

Notes:

- Japanese input and conversion work. Voice input, account sync and personal-dictionary sync may not, because the re-signed build is not recognized as the official Gboard.
- The TV keyboard is designed for D-pad / remote navigation; on a touchscreen it still works, but keys are laid out for focus movement.
- If you previously installed a different Gboard variant under the same package name, uninstall it (or clear its data) before installing the patched build, to avoid data-schema crashes.

## Compatibility

- ✅ **Verified:** Zangetsu 2.3.6 (TV interface confirmed working on a phone), CloudStream (universal patch, reported working 2026-11-17), VLC 3.7.2 from Google Play (leanback patch; its check runs inside an initializer, covered since v1.1.3; confirmed 2026-11-17 — VLC also has its own "Android TV interface" setting), File Manager + by Alpha Inventor (universal patch, confirmed 2026-11-17).
- 🟡 **Good candidates (untested):** apps whose TV interface ships in the same APK and is gated by the standard checks, e.g. Plex (one package serves phones and TVs). Reports welcome.
- ❌ **Not expected to work:** YouTube and other Google apps (the TV experience is not gated by device detection alone; integrity checks and separate TV builds are involved), Netflix / Disney+ / Prime Video (separate TV APKs, DRM and integrity checks — there is no hidden TV interface in the phone APK to unlock), Spotify (no leanback interface in the phone app), and in general any app whose TV interface is delivered as a separate app or split. Kodi needs no patch: it is TV-native already.

Rule of thumb: if installing the app's regular APK on a real Android TV shows a TV interface, this patch has something to unlock. If the store instead serves a different "for Android TV" app, it does not.

## Limitations

- Patched apps cannot be updated through the Play Store; re-patch new versions yourself (the fingerprints are designed to survive updates, but a rewritten detection can always break them).
- A patched app may still refuse to run for unrelated reasons (signature or integrity checks). That is outside what a detection patch can fix.
- The rename patches are experimental and often have no effect: they only work when an app takes its launcher name from its manifest label resources, and many apps set their displayed name elsewhere.
- **Purpose and disclaimer.** These patches were developed for the author's personal use: running apps on a phone with a remote control, as a lightweight Android TV substitute. They are shared as-is, without warranty of any kind. Use at your own risk — the author accepts no responsibility for any damage or loss resulting from their use. This project is not affiliated with Morphe, with the Zangetsu developers, or with any app mentioned above.

## Building

GitHub Actions builds the bundle on every push to `main` (`gradle buildAndroid`) and publishes the `.mpp` to the rolling [`latest` release](https://github.com/kabukabu-a11y/force-tv-patches/releases/latest). Releases are signed with a persistent key (the `MORPHE_SIGNING_KEY` Actions secret; the public key is `morphe-signing.pub` in this repository and in the bundle metadata), so updates keep the same signer and install in place.

License: GPLv3 ([LICENSE](LICENSE)).

---

# Force TV Patches（Morphe用）

アプリに「この端末は Android TV だ」と思わせる Morphe パッチ集です。スマホ向けビルドの中に TV 用インターフェースが隠れているアプリなら、それをどの端末でも引き出せます。root もブートローダー解除も不要です。

**[➕ Morphe に追加](https://morphe.software/add-source?github=kabukabu-a11y/force-tv-patches&name=Force+TV+Patches)** — Morphe Manager を入れた Android 端末でこのリンクを開くと、ソースがそのまま Morphe に渡ります。

**root化済み（LSPosed / Vector）の端末では** [Force TV for LSPosed](https://github.com/kabukabu-a11y/force-tv-lsposed) も使えます。モジュールのスコープで選ぶだけで、アプリ更新のたびにパッチし直す必要がありません。

手動で追加する場合は、Morphe Manager の「ソース → + → リモート」に次のどちらかを貼ってください。

```
github.com/kabukabu-a11y/force-tv-patches
https://raw.githubusercontent.com/kabukabu-a11y/force-tv-patches/main/patches-bundle.json
```

## 仕組み

Android が用意している TV 判定の方法は主に2つで、多くのアプリがこのどちらかで TV 用画面への切り替えを判断しています。

1. **leanback フィーチャー** — `PackageManager.hasSystemFeature("android.software.leanback")`（ほか `android.software.leanback_only`、`android.hardware.type.television`）。Android の公式ドキュメントが推奨する方法です。
2. **UiModeManager** — `UiModeManager.getCurrentModeType()` が `UI_MODE_TYPE_TELEVISION` かどうかの比較。

ユニバーサルパッチは、この判定を行っている小さな boolean メソッドを探し、常に「TV である」と答えるように書き換えます。フィーチャー名はプラットフォームの定数なので難読化されたアプリでも一致し、バージョン固定もしていません。

ただし、引き出せるのは **同じ APK の中に TV 用画面が入っていて、端末種別の判定だけで隠れている場合** だけです。TV 用画面が別アプリ（TV 専用 APK）にある場合や、署名・整合性・サーバー側フラグまで見ているアプリには効きません（後述の対応状況参照）。

## パッチ一覧

| パッチ | 対象 | デフォルト | 内容 |
|---|---|---|---|
| Force TV mode for Zangetsu | Zangetsu（全バージョン、検証は 2.3.6） | オン | Zangetsu 専用の精密パッチ。Dart UI が使う `isTv` デバイスチャネルと、内蔵 CloudStream プラグインホストの `Globals.isAutoTv` の両方を書き換え、スマホで出る黄色いフォーカス枠を消し、全画面（ステータスバー・ナビゲーションバーなし）で表示します。 |
| Gboard TV | Gboard leanback（Android TV）版 14.5.08.646428777-tv_release | オン | TV用キーボードUIを持つ唯一の variant である leanback 版 Gboard を、スマホ・タブレットで使えるようにします。leanback フィーチャーの必須指定を解除し、署名証明書チェックを無効化し、IME名を「Gboard TV」に変更。スマホ版ではなく `-tv_release` の APK に当ててください。パッケージ名はそのままなので、通常の Gboard と共存させたい場合は Morphe の Clone app パッチと併用してください。 |
| Force TV mode (leanback check) | ユニバーサル | オン | leanback フィーチャー文字列を参照する boolean メソッドをすべて true 固定にします。実験的なヒューリスティクスです。 |
| Force TV mode (UiModeManager check) | ユニバーサル | オン | `UiModeManager.getCurrentModeType()` を呼ぶ boolean メソッドをすべて true 固定にします。実験的なヒューリスティクスです。 |
| Rename app (add TV suffix) | ユニバーサル | **オフ** | アプリ名の末尾に「 TV」を付けます（例：Zangetsu → Zangetsu TV）。実験的：効かないことも多いです。 |
| Rename app (add (TV) suffix) | ユニバーサル | **オフ** | アプリ名の末尾に「 (TV)」を付けます（例：Zangetsu → Zangetsu (TV)）。実験的：効かないことも多いです。 |
| Hide focus highlight | ユニバーサル | **オフ** | スマホやタブレットで、フォーカス中の要素に出る黄緑色の枠（Android 標準のフォーカスハイライト、実機 TV では無効）を消します。アプリのテーマに `android:defaultFocusHighlightEnabled=false` を追加。Force TV 系パッチと一緒に使ってください。Zangetsu 用パッチには組み込み済みです。 |
| Fullscreen (hide status and navigation bars) | ユニバーサル | **オフ** | ステータスバー（時計）とナビゲーションバーを隠して全画面にします（TV にはないため）。画面の端からスワイプで一時表示。Force TV 系パッチと一緒に使ってください。Zangetsu 用パッチには組み込み済みです。 |

ユニバーサルパッチの注意：

- 対象アプリに該当する判定コードが無い場合は、何もせず成功するのではなく、理由を表示して失敗します。
- 原理上、TV 判定を別の判断と兼ねている boolean メソッドまで巻き込む可能性があります。パッチ後にアプリの挙動がおかしい場合は、まずユニバーサルパッチを切ってください。
- 名前変更パッチはラベルの文字列リソース（またはマニフェストの直書きラベル）を書き換えます。ロケール別ラベルがあるアプリでは、そちらは元の名前のままです。

## 使い方

1. [Morphe Manager](https://morphe.software) をインストールします。
2. 上の「Morphe に追加」リンクから、またはリポジトリ URL を貼って、このパッチソースを追加します。
3. パッチしたいアプリを選び、判定方式に合う TV パッチを選びます（Zangetsu は専用パッチ、それ以外は leanback 版 → UiModeManager 版の順に試すのがおすすめ）。
4. パッチしてインストールします。パッチ済みアプリは公式版と署名が違うため、公式版は先にアンインストールするか、次項のクローン併用で併存させます。

## 公式版と併存させる：アプリクローン

Morphe 公式パッチには、パッチ済みアプリのパッケージ名を変える（デフォルトでは末尾に「.morphe」が付く）ユニバーサルパッチ **Clone app** があります。

公式ソースの **Clone app** と、このソースの TV パッチを一緒に適用すると、公式版とそのデータをそのまま残して、別アプリとして「TV 版」を入れられます。実験的なユニバーサルパッチを安全に試す方法としてもおすすめです。

## Gboard TV の設定

Gboard は特殊なケースです。スマホ版には **TV 用キーボード UI 自体が入っていない**ため、判定パッチでは引き出せません。TV 用キーボードがあるのは別ビルドの leanback（Android TV）版だけで、通常はスマホにインストールできません。**Gboard TV** パッチはその壁を取り除きます。

1. このパッチソースを追加し（上記「使い方」参照）、Morphe Manager で **Gboard** を選びます。
2. 元 APK の入手ガイドでは、**leanback 版**（バージョン `14.5.08.646428777-tv_release-arm64-v8a`、バージョン名の末尾が `-tv_release`）を取得してください。スマホ版に当てると、理由を表示してエラーで止まります。
3. **Gboard TV** パッチを選びます。通常の Gboard と共存させたい場合は、公式 Morphe パッチの **Clone app** も一緒に選んでください。付けない場合は通常の Gboard を置き換えます。
4. パッチしてインストールします。
5. キーボードを有効化します：Android の設定 → システム → キーボード → 画面キーボード → **Gboard TV** をオンにして、キーボード選択（または IME 切替）で切り替えます。

注意：

- 日本語入力と変換は動作します。音声入力・アカウント同期・個人辞書同期は、再署名ビルドが公式 Gboard として認識されないため動かない可能性があります。
- TV 用キーボードは十字キー／リモコン操作前提のレイアウトです。タッチでも使えますが、キーの配置はフォーカス移動向けになっています。
- 同じパッケージ名で別の Gboard variant を入れていた場合は、データ形式の不一致によるクラッシュを避けるため、インストール前にアンインストール（またはデータ消去）してください。

## 対応状況

- ✅ **動作確認済み：** Zangetsu 2.3.6（スマホ実機で TV UI の動作を確認）、CloudStream（ユニバーサルパッチ、2026-11-17に動作報告）、VLC 3.7.2（Google Play 版、leanback パッチ。判定が初期化子の中で動く形で v1.1.3 から対応、2026-11-17に確認。なお VLC 自身にも「Android TV interface」設定がある）、ファイルマネージャー＋（Alpha Inventor、ユニバーサルパッチ、2026-11-17に確認）。
- 🟡 **効く可能性が高い候補（未検証）：** TV 用画面が同じ APK に入っていて、標準的な判定で切り替えているアプリ。例：Plex（スマホと TV で同一パッケージ）。動作報告歓迎です。
- ❌ **効かない見込み：** YouTube などの Google 系アプリ（TV 体験は端末判定だけで制御されておらず、整合性チェックや TV 専用ビルドが絡む）、Netflix / Disney+ / Prime Video（TV 専用 APK が別にあり、DRM や整合性チェックもあるため、スマホ版の中に引き出せる TV 画面が存在しない）、Spotify（スマホ版に leanback 画面が無い）、その他 TV 用画面が別アプリや分割 APK で配られるもの全般。Kodi は元々 TV ネイティブなのでパッチ自体が不要です。

目安として「本物の Android TV にそのアプリの通常 APK を入れると TV 画面になる」なら引き出す対象があります。「Android TV 用」と銘打った別アプリが配信されている場合は対象がありません。

## 注意・制限

- パッチ済みアプリは Play ストア経由で更新できません。新バージョンは自分でパッチし直してください（フィンガープリントは更新に耐える設計ですが、判定コードが書き換われば外れます）。
- 署名・整合性チェックなどでアプリ自体が起動を拒む場合は、このパッチの範囲外です。
- アプリ名変更パッチは実験的なもので、効かないことも多いです。ランチャーの表示名がマニフェストのラベルリソース由来のアプリにしか効きません。
- **目的と免責：** このパッチ集は、スマホをリモコンで操作して Android TV の代わりに使うという、作者の個人的な目的で開発したものです。現状のまま公開しており、動作の保証はなく、使用によって生じた損害についても責任を負いかねます。利用は自己責任でお願いします。本プロジェクトは Morphe、Zangetsu の開発者、および上記の各アプリとは無関係です。

## ビルド

GitHub Actions が `main` への push のたびに `gradle buildAndroid` を実行し、`.mpp` を [`latest` リリース](https://github.com/kabukabu-a11y/force-tv-patches/releases/latest)へ公開します。署名は固定鍵（Actions シークレット `MORPHE_SIGNING_KEY`、公開鍵はリポジトリ内の `morphe-signing.pub` とバンドル情報に掲載）で行うため、更新しても署名者は変わらず、そのまま上書き更新できます。

ライセンス：GPLv3（[LICENSE](LICENSE)）
