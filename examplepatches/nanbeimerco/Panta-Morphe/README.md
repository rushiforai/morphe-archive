# Panta-Morphe

**PixelBoard + Mozkey / Zenz 日本語入力エンジン 統合 Morphe パッチ**（公式 Gboard 向け）

> [!IMPORTANT]
> - 本プロジェクトは非公式のパッチソースであり、**Google・Gboard・Google 日本語入力とは一切関係ありません**。
> - 本リポジトリおよび GitHub Releases では、**改変済み Gboard APK や Google 独自のバイナリは一切配布しません**。ユーザー自身の端末上（Morphe Manager）で、公式 Gboard APK に本パッチを適用して利用します。

---

## 主な特徴

- **PixelBoard の全機能**: AI Writing Tools、Advanced Voice Typing（Rambler）、Material 3 Expressive、拡張クリップボード履歴、署名チェックバイパス
- **Mozkey + Zenz 日本語変換エンジン**: ライブ変換・文節編集バー（SegmentStrip）・SoftCommit・端末内 Zenz ニューラル変換（`llama.cpp`）
- **グライド入力（Sumire）**: ローマ字 QWERTY をなぞって日本語を入力（[KazumaProject/JapaneseKeyboard](https://github.com/KazumaProject/JapaneseKeyboard) の Sumire エンジン、端末内で動作）。Gboard の「グライド入力」「グライド軌跡」の設定に従います。候補は Mozc の変換コストで選び直します（Mozkey 設定 > グライド入力 でオフにできます）
- **軽量なパッチ本体（約 9 MB）**:
  - 実行バイナリ（strip 済み `libmozkey.so` / `libzenz.so` / `libsumire.so`）は `.mpp` 経由で APK 内 `lib/arm64-v8a/` に配置（Android 10〜16 の SELinux W^X 制約に準拠）。グライド用モデル（約 3.3 MB）は APK 内 `assets/mozkey/glide/` に同梱
  - 重い辞書データ **`mozc.data`（約 19 MB）** と AI モデル **`zenz-v3.2-small-Q5_K_M.gguf`（約 74 MB）** は GitHub Releases（`v1.0.0`）に分離配置し、アプリ内「Mozkey 設定」からワンタップ取得（SHA-256 検証付き）またはローカルファイル（SAF）取り込みが可能
- **完全共存パッケージ (`dev.mozkey.panta.gboard`)**: 公式 Gboard（`com.google.android.inputmethod.latin`）・本家 PixelBoard・他バージョンの Panta と競合せず共存可能
- **カスタムテーマ動的生成**: ユーザーの Gboard 内 Blue テーマからパッチ適用時にカスタムブルーテーマ（`Science`）を動的生成

---

## 導入手順（Morphe Manager）

### 1. 公式 Gboard 単体 APK の準備（APKMirror）
1. **[APKMirror — Gboard 18.6.3.1002251336-release](https://www.apkmirror.com/apk/google-inc/gboard/gboard-the-google-keyboard-18-6-3-1002251336-release/)** を開きます。
2. **`arm64-v8a` 向けの単体 `.apk` ファイル**（`APK` 表記のもの）をダウンロードします。
   - **重要**: `BUNDLE`（`.apkm`）ではなく、必ず **単体 `.apk`** を選んでください（`.apkm` や端末にインストール済みの Split APK を使うと、Morphe Manager 側の結合処理でエラーになる場合があります）。

### 2. Morphe Manager でパッチ適用
1. **Morphe Manager** を開き、カスタムパッチソース（Custom Source）に以下を登録します：
   ```text
   https://raw.githubusercontent.com/nanbeimerco/Panta-Morphe/main/patches-bundle.json
   ```
   （または [GitHub Releases](https://github.com/nanbeimerco/Panta-Morphe/releases/latest) から `Panta-Morphe.mpp` を直接読み込みます）
2. 「ストレージから選択」で、手順 1 で APKMirror からダウンロードした **Gboard `18.6.3.1002251336-release-arm64-v8a` の単体 `.apk`** を選択します。
3. 適用したいパッチを選択します（既定で全 7 パッチ ON）：
   - `Advanced Voice Typing`
   - `AI Writing Tools`
   - `Add Gboard Signature Bypass`
   - `Package Rename`（既定パッケージ: `dev.mozkey.panta.gboard` / 表示名: `Panta`）
   - `Mozkey Japanese Engine`
   - `Panta Science Theme`
   - `Panta Branding`
4. パッチ適用を実行し、生成された APK を端末にインストールします。

### 3. 初回セットアップ（辞書・Zenz モデルの導入）
1. 端末の「設定」→「キーボード」で **Panta** を有効化します。
2. Panta の設定画面 → **「Mozkey 設定」** を開きます。
3. 最上部の **「データ管理（辞書・AI モデル）」** から以下を導入します：
   - **Mozkey 変換辞書 (`mozc.data`, 約 19 MB)**: 「GitHub Releases からダウンロード」をタップ（または [v1.0.0 Releases](https://github.com/nanbeimerco/Panta-Morphe/releases/tag/v1.0.0) から手動保存したファイルを SAF で選択）
   - **Zenz AI 変換モデル (`zenz.gguf`, 約 74 MB・任意)**: AI 変換補正を使う場合のみ同様にダウンロードまたは SAF で選択

> [!NOTE]
> `mozc.data` 未導入の間も、キーボード自体は Gboard 標準日本語エンジンへ安全にフォールバックして動作します。また、将来のパッチ更新時は同じ Morphe Manager から上書きインストールするだけで、導入済み辞書・Zenz モデル・学習履歴はすべて引き継がれます。

---

## ソースからのビルド

1. ネイティブライブラリとグライド用モデルを以下へ配置します（[native-libs-v5](https://github.com/nanbeimerco/Panta-Morphe/releases/tag/native-libs-v5) から取得可能）：
   ```text
   patches/src/main/resources/panta/libs/arm64-v8a/libmozkey.so
   patches/src/main/resources/panta/libs/arm64-v8a/libzenz.so
   patches/src/main/resources/panta/libs/arm64-v8a/libsumire.so
   patches/src/main/resources/panta/glide/sumire_glide_v1.sgm
   patches/src/main/resources/panta/glide/sumire_kana_v1.slm
   ```
2. GitHub Packages（`app.morphe.patches`）参照のため、`gradle.properties` または環境変数に `GITHUB_ACTOR` / `GITHUB_TOKEN`（`read:packages` 権限）を設定します。
3. テスト・パッチ一覧生成・Android 用 `.mpp`（`classes.dex` 同梱）を順にビルドします：
   ```bash
   ./gradlew :patches:test :patches:generatePatchesList
   ./gradlew :patches:buildAndroid
   ```
   生成物: `patches/build/libs/patches-<version>.mpp`

---

## 謝辞・クレジット（Credits & Acknowledgements）

本プロジェクトは、以下の素晴らしいオープンソースプロジェクトおよび開発者の皆様の成果の上に成り立っています。心より感謝申し上げます。

- **[PixelBoard](https://github.com/Akshayykadam/PixelBoard)** — **Akshay Kadam** ([@Akshayykadam](https://github.com/Akshayykadam))
  Gboard 向け Morphe パッチ基盤および各種機能パッチ（GPL-3.0）。
  - Original Gboard Patches: **Jason Wu** ([@jasonwu1994](https://github.com/jasonwu1994))
  - PixelBoard 上流コントリビューターの皆様: **Francisco Valentim Castilho** ([@franciscovalentim](https://github.com/franciscovalentim)), **AnhDuck** ([@AnhDuck](https://github.com/AnhDuck)), **Akash Mahedy** ([@akashmahedy](https://github.com/akashmahedy)), **Paolo Del Casale** ([@PaoloDelCasale](https://github.com/PaoloDelCasale)), **Animesh Ahilya** ([@animeshahilya](https://github.com/animeshahilya)), **AbdulAziz Hatem** ([@AbdulAziz-Hatem](https://github.com/AbdulAziz-Hatem)), **Alin Cornel** ([@alincornel](https://github.com/alincornel))
- **[Mozkey（もずきー）](https://github.com/koyasi777/mozkey)** — **koyasi777** ([@koyasi777](https://github.com/koyasi777))
  ライブ変換・ローカル Zenz 文脈補正・変換制御を備えた日本語入力エンジンおよび辞書構成。
- **[Google Mozc](https://github.com/google/mozc)** — Google Inc. & Contributors
  Mozkey の基盤となるオープンソース日本語入力エンジンおよび OSS 辞書（BSD 3-Clause / NAIST / ICOT / 沖縄辞書）。
- **[Zenz (`zenz-v3.2-small-gguf`)](https://huggingface.co/Miwa-Keita/zenz-v3.2-small-gguf)** — **Keita Miwa** ([@Miwa-Keita](https://github.com/Miwa-Keita) / [azooKey](https://github.com/azooKey))
  端末内ニューラルかな漢字変換モデル（[CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/)・重み無改変で再配布）。
- **[llama.cpp / ggml](https://github.com/ggml-org/llama.cpp)** — Georgi Gerganov & llama.cpp Contributors
  Zenz モデルのローカル推論ランタイム（MIT License）。
- **[Morphe](https://github.com/MorpheApp)** — Morphe Contributors
  Android パッチ適用フレームワークおよびビルドツールチェーン（GPL-3.0）。
- **[Lucide Icons](https://lucide.dev)** — Lucide Contributors
  設定画面・文節編集バーで使用しているベクターアイコン（ISC License）。

---

## ライセンス

- 本リポジトリのパッチソースは **GNU General Public License v3.0** ([LICENSE](LICENSE)) の下で公開されています。
- 同梱・配布される各コンポーネント（PixelBoard、Mozkey / Mozc、NAIST・ICOT 辞書条項、沖縄辞書、`llama.cpp`、Zenz モデル、Lucide、Gson、smali/dexlib2）の著作権表示・ライセンス全文・免責事項は **[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)** を参照してください。
