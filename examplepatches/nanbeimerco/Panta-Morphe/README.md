# Panta-Morphe

**PixelBoard + Mozkey / Zenz 日本語入力エンジン 統合 Morphe パッチ**（公式 Gboard 向け）

> [!IMPORTANT]
> - 本プロジェクトは非公式のパッチソースであり、**Google・Gboard・Google 日本語入力とは一切関係ありません**。
> - 本リポジトリおよび GitHub Releases では、**改変済み Gboard APK や Google 独自のバイナリは一切配布しません**。ユーザー自身の端末上（Morphe Manager）で、公式 Gboard APK に本パッチを適用して利用します。

---

## 主な特徴

- **PixelBoard の全機能**: AI Writing Tools、Advanced Voice Typing（Rambler）、Material 3 Expressive、拡張クリップボード履歴、署名チェックバイパス
- **Mozkey + Zenz 日本語変換エンジン**: ライブ変換・文節編集バー（SegmentStrip：区切りのタップで結合、ドラッグで移動、＋で追加）・SoftCommit・端末内 Zenz ニューラル変換（`llama.cpp`）
- **打ちかけの語の補完**: 打つ手を止めると、文節編集バーの末尾に語の続きを表示し、タップで入力できます（`めぞ → めぞん一刻`、`かぐや様 → かぐや様は告らせたい`）。長押しで他の候補を一覧から選べます（[詳しく](#打ちかけの語の補完)）
- **単語の登録**: 変換に出ない語は、上段で文節を選んで本のボタンを押すと、その場で登録できます。次からは最初の候補に出ます（[詳しく](#単語の登録)）
- **使い方（チュートリアル）**: 変換・候補選び・区切り直し・単語の登録を、実際に打ちながら約 2 分で覚えられます。初めて「日本語入力」を開いたときに表示し、キーボードを開いたときにも上段で案内します（最大 3 回。打ち始めると消え、✕ で出なくなります）。いつでも閉じられ、設定の「日本語入力」>「使い方」から何度でも受け直せます
- **キーの長押しポップアップ**: キーごとに、長押しで出すポップアップの中身（記号・語・定型文）を自分で決められます。入れた語は 1 つの文節として扱われ、あとから打つ文字で変わりません。括弧（`（）` `【】` など）はカーソルを括弧の中に置けます（[詳しく](#キーの長押しポップアップ)）
- **Gboard の候補も出す**: 下の候補欄に、Gboard 自身の変換エンジンの候補も並べられます。QWERTY でも 12 キーでも使えます。既定はオフです（[詳しく](#gboard-の候補も出す)）
- **12 キーの形を指に合わせる**: 日本語の 12 キーを、自分の指で測った位置と向きに合わせた形に変えられます。キー同士がすき間なく広がるので、曲がった並びでも押し損ねる場所ができません。既定はオフです（[詳しく](#12-キーの形を指に合わせる)）
- **打ち間違いの自動修正（実験的）**: QWERTY のローマ字入力で、打つ手が止まると打ち間違いを自動で直します（`dekirkoto → できること`）。既定はオフです（[詳しく](#打ち間違いの自動修正実験的機能)）
- **グライド入力（Sumire）**: ローマ字 QWERTY をなぞって日本語を入力（[KazumaProject/JapaneseKeyboard](https://github.com/KazumaProject/JapaneseKeyboard) の Sumire エンジン、端末内で動作）。Gboard の「グライド入力」「グライド軌跡」の設定に従います。候補は Mozc の変換コストで選び直します（設定の「日本語入力」> グライド入力 でオフにできます）
- **日英自動判別（Meltype・実験的）**: QWERTY のローマ字入力・物理キーボードで、`google` や `I want` などの英語を自動で判別して英字のまま入力します（[Meltype](https://github.com/yksr-melt/Meltype) の判別処理を移植、端末内で動作）。`iphone → iPhone` のような固有名詞の大文字・小文字の補正と、文節編集バーでの英字・かなの切り替えの学習も行います。12キー・グライド入力には影響しません（実験的な機能のため初期設定はオフです。設定の「日本語入力」> 日英自動判別 でオンにできます）
- **軽量なパッチ本体（約 11 MB）**:
  - 実行バイナリ（strip 済み `libmozkey.so` / `libzenz.so` / `libsumire.so`）は `.mpp` 経由で APK 内 `lib/arm64-v8a/` に配置（Android 10〜16 の SELinux W^X 制約に準拠）。グライド用モデル（約 3.3 MB）は APK 内 `assets/mozkey/glide/`、日英自動判別の辞書（約 1.4 MB）は `assets/mozkey/meltype/` に同梱
  - 重い辞書データ **`mozc.data`（約 19 MB）** と AI モデル **`zenz-v3.2-small-Q5_K_M.gguf`（約 74 MB）** は GitHub Releases（`v1.0.0`）に分離配置し、アプリ内「日本語入力」からワンタップ取得（SHA-256 検証付き）またはローカルファイル（SAF）取り込みが可能
- **完全オフラインモード（任意）**: `Panta Offline Mode` パッチを選ぶと、インターネット権限そのものを外したキーボードを作れます（既定はオフ。[選び方](#4-任意完全オフラインモードpanta-offline-mode)）
- **完全共存パッケージ (`dev.mozkey.panta.gboard`)**: 公式 Gboard（`com.google.android.inputmethod.latin`）・本家 PixelBoard・他バージョンの Panta と競合せず共存可能
- **カスタムテーマ動的生成**: ユーザーの Gboard 内 Blue テーマからパッチ適用時にカスタムブルーテーマ（`Science`）を動的生成

### 確定状態での入力（SoftCommit）

一般的な日本語入力では、打っている文は下線付きの「未確定文字列」としてアプリに渡り、確定して初めて本文になります。Panta では、**打った文を最初から通常の（確定済みの）テキストとしてアプリに書き込み**、キーボード側ではその文を「開いた文」として編集し続けます。

- **見た目**: 入力中の文に下線は付きません。アプリから見ると、1 文字ごとに本文が書き換わっていきます。
- **開いている間にできること**: 候補の選択、続けての入力、上段（文節編集バー）での文節・区切りの操作、Zenz の補正は、書き込み済みの範囲をその場で書き換えます。
- **文の中をタップ**: 文は開いたままで、カーソルがその位置に移ります。そこから打った文字はその位置に入り、文全体はまだ変換し直せます（「今日」のように区切れない漢字語の中をタップした場合は、語の端に移ります）。英字の語は、1 文字ずつの位置に移れます。
- **語の途中に足した文字**: 足している間、カーソルはその場所に残ります。漢字の途中に当たるときは、足した文字から語の終わりまでをひらがなで見せ（`山な｜し`）、カーソルが語の外へ出ると全体を変換し直します（`山梨`）。その前にエンターや ✓ を押すと、見えているとおりに確定します。
- **文が閉じるとき**（書き込まれたテキストはそのまま残ります）:
  - 上段の ✓（文節を選んでいる間は、単語を登録する本のボタンに変わります）
  - **エンター**: 文を確定し、同じ 1 回でアプリにもエンターを送ります（複数行の欄では改行、検索・送信ボタンのある欄ではその動作）。未確定文字列を確定するだけの「1 回目のエンター」はありません
  - スペース（設定「スペースキー」で確定する設定のとき。確定後にスペースを入力。文節を選んでいる間も確定します。候補の切り替えにしたいときは「文節を選んでいるときもスペースで確定」をオフに）
  - 文の外をタップ、矢印キーで文の端から外へ出る、別の入力欄やアプリへの切り替え
- **確定時に変換する**: 「確定するときは変換してから」（既定オン）では、ライブ変換の遅延中にエンターや ✓ を押しても、ひらがなのままではなく変換結果で確定します。
- **通常の未確定入力に戻る場合**: カーソル位置をアプリが教えてくれない入力欄と、アプリ側から再変換（未確定範囲の指定）が来た場合は、その文だけ通常の Gboard と同じ未確定入力で動きます。
- **注意**:
  - 入力中の途中の文字（ひらがなや変換途中の漢字）も本文として扱われるため、入力しながら検索するアプリでは途中経過で検索が走ったり、文字数カウンターや「入力中」表示が途中の文で反応したりします。
  - アプリ側が自分でテキストを消したり置き換えたりした場合（投稿後に欄を空にするなど）、その文は閉じたものとして扱います。

### 打ちかけの語の補完

打つ手が少し（約 0.3 秒）止まると、上段（文節編集バー）の末尾に、打ちかけの語の続きを薄い文字・点線の下線で表示します。候補は Mozc の辞書の予測と、これまでに確定した語の学習から、端末内で探します。

- **タップ**: 表示されている語を入力します。どこをタップしても、表示どおりの全体が入ります。
- **長押し**: 見つかった候補（最大 4 件）が Gboard の候補欄に並び、選んだものを入力します。
- **副題の付いた作品名など**: 「〜」「：」「（」などで副題が続く語は、副題の手前で切った形も候補にし、短い方を先に表示します（`かぐや様は告らせたい〜天才たちの恋愛頭脳戦〜` に対して `かぐや様は告らせたい`）。全体が欲しいときは長押しの一覧から選べます。
- **表示**: 補完の語が、打った部分を置き換える形になる場合（`メゾンイ → めぞん一刻` など）は、打った部分に当たる語の頭を小さく表示します。
- **入力したあと**: 補完した語も普通の文節として扱われ、文の途中をタップしての編集や、文節の区切りの操作ができます。
- **オフにするには**: 設定の「日本語入力」> 上段（文節の欄）>「打ちかけの語の続きを表示」（既定オン）。

### 単語の登録

変換に出ない語（人名・作品名・略称など）を、入力の途中で登録できます。文を消したり、設定を開いたりする必要はありません。

**使い方**（例：喫茶店の名前 `木漏れ日珈琲` を登録する）

1. `komorebiko-hi-` と打ちます。`木漏れ日｜コーヒー` のように分かれたら、上段で区切りをタップして 1 つの文節にします。
2. その文節をタップして選びます。右の ✓ が**本のボタン**に変わります。
3. 本のボタンを押すと、「単語」と「読み」の欄が開きます。単語の欄には、選んだ語（`木漏れ日コーヒー`）が選択された状態で入っています。
   - **一部だけ直す**: ⌫ を押すと、選択が外れて末尾から 1 文字ずつ消えます。`コーヒー` を消して `珈琲` と打ちます。直したい位置をタップして、そこから直すこともできます。
   - **全部打ち直す**: そのまま打つと、入っていた語が置き換わります。
   - 読みの欄をタップすると、読みも直せます。
4. 「登録」を押すと、文の中のその文節が登録した語に置き換わり、文の続きを打てます。✕ を押すと、登録せずに元の文へ戻ります。

文節の終わりに `を` や `は` などが付いているときは、それを除いた語が欄に入ります。登録しても、文の中には `を` や `は` が残ります。

**登録した語の扱い**

- 同じ読みの最初の候補になります。別の候補を選んで確定すると、その読みでは選んだ候補が先になります。
- 打ち間違いの自動修正や Zenz の補正で、別の語に変わりません。
- Gboard の単語リスト（単語登録）に入れた語も、同じように優先されます。
- 登録した語は端末内だけに保存します。Gboard の単語リストには追加しません。

**確認と削除**: 設定の「日本語入力」>「単語の登録」>「登録した単語」。

**注意**: パスワード欄では登録できません。

### Gboard の候補も出す

下の候補欄に、Gboard 自身の変換エンジンの候補も出します。文節の区切りと上段の動きは、Panta のまま変わりません。

- **オンにするには**: 設定の「日本語入力」> 上段（文節の欄）>「Gboardの候補も出す」（既定オフ）。
- **文節を選んでいないとき**: 下の候補欄に Gboard の候補が並びます。登録した単語があれば、その前に出ます。「文節を選ぶまで下の候補欄を隠す」がオンのときは、これまでどおり隠れたままです（登録した単語があるときだけ出ます）。
- **文節を選んでいるとき**: Panta の候補の後ろに、Gboard にしかない候補が続きます。
- **選んだ後**: 選んだ語は文の中に入り、文は開いたままです。続けて打ったり、直したりできます。
- **必要なデータ**: Gboard が自動でダウンロードするデータを使います。Panta には含まれません。まだダウンロードされていないときは、いつもの候補が出ます。
- **注意**: メモリの使用量が約 40 MB 増えます（「打ち間違いを自動で直す」がオンなら、ほとんど増えません）。漢字の途中に文字を足している間や、単語を登録している間は、Panta の候補だけが出ます。

### 12 キーの形を指に合わせる

Gboard の日本語 12 キーの並びと形を、自分の指に合わせて変えられます。文字の入り方・候補・押したときの色や吹き出しは、Gboard の 12 キーのままです。

**使い方**

1. Panta の設定画面の **「12キーの形」** を開きます（「テーマ」の下にあります）。
2. 次のどれかで形を選びます。
   - **見本から選ぶ**: 「標準」「右手の親指」「左手の親指」「両手の親指」「斜め」の 5 つがあります。右の丸で選びます。
   - **自分の指で測る**: 画面の案内のとおりに、キーボードの上で 59 回のタップとフリックをします。指が自然に届く場所と、フリックの向きの癖が、キーの位置・傾き・フリックの判定に反映されます。
   - **タップだけで測る**: 12 回のタップで終わります。フリックの向きは、キーの並びから決めます。
3. いちばん上の **「12キーの形を指に合わせる」** をオンにします（測ったあとに「この形を使う」を押すと、自動でオンになります）。

- **測るときの点線**: 標準のキーの位置を点線で表示します。「点線を消す」「文字を隠す」で消せます。
- **調整する**: 一覧で形の名前を押すと、キーをドラッグして動かしたり、傾きと大きさを変えたりできます。まわりのキーは、潰れないようによけます。見本を調整すると、写しが「自分の形」に入ります。
- **標準のキーになるとき**: 横向きなどの横に広いキーボード、フローティングキーボード、TalkBack の使用中は、Gboard の標準の形で表示します。
- **対象**: Gboard 18.8.3 の日本語 12 キーです。QWERTY の形は変わりません。

### 打ち間違いの自動修正（実験的機能）

QWERTY のローマ字入力で打つ手が少し（既定 0.5 秒）止まると、文の中の打ち間違いを端末内で探して直します（`dekirkoto → できること`）。「、」「。」「！」「？」を打ったときは、待たずにすぐ調べます。

- **オンにするには**: Panta の設定 >「修正と候補」>「自動修正」>「日本語」の「打ち間違いを自動で直す（実験的機能）」（既定オフ）。直すまでの時間も同じ画面で選べます。
- **直す範囲**: 英字が残った打ち間違い（`やっtrない` など）は、壊れた所だけを直し、ほかは打ったまま残します。文全体がかなのときは、直したほうがはっきり自然になる場合だけ直します。
- **元に戻す**: 直った直後に Backspace を押すと、直す前に戻ります（同じ画面の「Backspace で自動修正を元に戻す」がオンのとき）。
- **必要なモデル**: Gboard 自身の修正エンジンと、**Gboard が自動でダウンロードするモデル**を使います。モデルは Panta には含まれません。ダウンロード済みかどうかは同じ画面に表示されます。端末によっては配信されないことがあります。
- **注意**: 実験的な機能です。正しく打った文字が変わることや、打ち間違いが直らないことがあります。オンにするとメモリの使用量が約 130 MB 増えます（「Gboardの候補も出す」の分も含みます）。12 キー・グライド入力には対応していません。

### キーの長押しポップアップ

QWERTY と記号（?123）のキーごとに、長押しで出すポップアップの中身を決められます。中身を入れていないキーは、Gboard 標準の長押しのままです。

- **設定の場所**: 設定の「日本語入力」> キー >「キーの長押し」。最初に「キーの長押しカスタム」をオンにします（既定オフ）。
- **中身の決め方**: キーボードの絵でキーを選び、スロット（ポップアップの 1 マス）を足して「入力する文字」を書きます。「表示名」を書くと、ポップアップにはその名前が出ます（長い定型文を「署名」と出すなど）。
- **並べ替え**: 上の見本のポップアップで、マスを長押しでつかんで並べ替えます。色付きのマス（先頭）は、長押しして指を離すだけで入力されます。
- **入力**: キーを長押しして、指を入れたいマスまで滑らせて離します。ポップアップの色はキーボードのテーマに合わせます。
- **入れた語の扱い**: 打っている途中の文に入れた語は 1 つの文節になり、そのあと打つ文字や AI の補正で変わりません。文の途中（カーソルの位置）にも入れられます。
- **そのまま確定して入力**: マスごとにオンにすると、打っている文を確定してから、その語を普通の文字として入力します。あとで一部を消しても区切り直されません。
- **カーソルを括弧の中に入れる**: 中身が括弧の組（`（）` `【】` `「」` など）のマスに出るスイッチです（既定オン）。入れたあとカーソルが括弧の間に来て、続けて打つ文字は括弧の中に入ります。右矢印で閉じ括弧の外に出られます。
- **対象外のキー**: Shift・削除・?123・、・空白・改行など、Gboard の機能が動くキーは選べません。パスワード欄では Gboard 標準の長押しになります。

---

## 導入手順（Morphe Manager）

### 1. 公式 Gboard の準備（APKMirror）
1. **[APKMirror — Gboard 18.8.3.1022711984-release](https://www.apkmirror.com/apk/google-inc/gboard/gboard-the-google-keyboard-18-8-3-1022711984-release/)** を開きます。
2. **`arm64-v8a` 向けの `.apkm`（BUNDLE）または単体 `.apk`** をダウンロードします（v1.3.0 より両方に対応しています）。
   - **おすすめ**: 音声入力ライブラリ（`libdictation_jni.so`）を含む **`BUNDLE`（`.apkm`）**、または単体 `.apk` のどちらもそのまま Morphe Manager でパッチ適用できます。
   - **注意**: Morphe Manager の自動ダウンロードボタンは Morphe サーバー側の検索結果（Uptodown 等）を開く場合があるため、上の **APKMirror** リンクから直接ダウンロードすることを推奨します。

### 2. Morphe Manager でパッチ適用
1. **Morphe Manager** を開き、カスタムパッチソース（Custom Source）に以下を登録します：
   ```text
   https://raw.githubusercontent.com/nanbeimerco/Panta-Morphe/main/patches-bundle.json
   ```
   （または [GitHub Releases](https://github.com/nanbeimerco/Panta-Morphe/releases/latest) から `Panta-Morphe.mpp` を直接読み込みます）
2. 「ストレージから選択」で、手順 1 で APKMirror からダウンロードした **Gboard `18.8.3.1022711984-release-arm64-v8a`（`.apkm` または `.apk`）** を選択します。
3. 適用するパッチを確認します（Gboard 18.8.3 では既定で 6 パッチが適用され、`Add Gboard Signature Bypass` は不要のため自動スキップ、`Panta Offline Mode` は既定 OFF）：
   - `Advanced Voice Typing`
   - `AI Writing Tools`
   - `Package Rename`（既定パッケージ: `dev.mozkey.panta.gboard` / 表示名: `Panta`）
   - `Mozkey Japanese Engine`
   - `Panta Science Theme`
   - `Panta Branding`
   - `Add Gboard Signature Bypass`（Gboard 18.6.3 以前のバージョン向け。18.8.3 では自動スキップ）
   - `Panta Offline Mode`（既定 OFF・任意。手順 4 を参照）
4. パッチ適用を実行し、生成された APK を端末にインストールします。

### 3. 初回セットアップ（辞書・Zenz モデルの導入）
1. 端末の「設定」→「キーボード」で **Panta** を有効化します。
2. Panta の設定画面 → **「日本語入力」** を開きます。
3. **「データ管理（辞書・AI モデル）」** から以下を導入します：
   - **Mozkey 変換辞書 (`mozc.data`, 約 19 MB)**: 「GitHub Releases からダウンロード」をタップ（または [v1.0.0 Releases](https://github.com/nanbeimerco/Panta-Morphe/releases/tag/v1.0.0) から手動保存したファイルを SAF で選択）
   - **Zenz AI 変換モデル (`zenz.gguf`, 約 74 MB・任意)**: AI 変換補正を使う場合のみ同様にダウンロードまたは SAF で選択
4. **「使い方」** をタップすると、基本の操作を練習できます。初めて入れた場合は、手順 2 で自動的に表示され、変換辞書の取得もその画面からできます。

> [!NOTE]
> `mozc.data` 未導入の間も、キーボード自体は Gboard 標準日本語エンジンへ安全にフォールバックして動作します。また、将来のパッチ更新時は同じ Morphe Manager から上書きインストールするだけで、導入済み辞書・Zenz モデル・学習履歴はすべて引き継がれます。

### 4. （任意）完全オフラインモード（Panta Offline Mode）
外部との通信を一切しないキーボードにしたい場合は、`Panta Offline Mode` パッチを追加で選んでパッチを当てます。

- **仕組み**: アプリからインターネット権限（`android.permission.INTERNET`）を外します。通信は Android が OS のレベルで拒否するので、Gboard・Panta のどのコードからも外部のサーバーに接続できません。
- **使えなくなる機能**: オンラインの音声入力、GIF・ステッカー検索、翻訳、言語パックのダウンロード、打ち間違いの自動修正に必要なモデルのダウンロード、「日本語入力」からの辞書・モデルのダウンロード。
- **辞書・Zenz モデルの導入**: ダウンロードの代わりに、あらかじめ [v1.0.0 Releases](https://github.com/nanbeimerco/Panta-Morphe/releases/tag/v1.0.0) から `mozc.data`（と任意で `zenz.gguf`）を端末に保存しておき、「日本語入力」の「端末のファイルからインポート（SAF）」で取り込みます。日本語変換・Zenz・グライド入力はすべて端末内で動くので、オフラインでもそのまま使えます。

**選び方**（Morphe Manager は既定の「シンプルモード」では推奨パッチをそのまま当て、パッチを選ぶ画面を出しません）:
1. Morphe Manager の **設定 →「パッチ適用（Patching）」→「エキスパートモード（Expert mode）」** をオンにします。
2. 手順 2 のとおりパッチを当てる流れに進むと、パッチ選択の画面が出ます。**`Panta Offline Mode` のカードをタップしてオン**にし、ほかの 7 パッチもオンのまま実行します。
3. 生成された APK を上書きインストールします（辞書・モデル・学習履歴は引き継がれます）。

オフラインモードをやめるときは、`Panta Offline Mode` をオフにしてパッチを当て直し、上書きインストールします（アプリ内の設定では切り替えられません）。

> [!NOTE]
> Gboard が Google Play 開発者サービス（GMS）に頼んで送る利用状況などは GMS 側の通信で、インターネット権限を外しても止まりません。ただし再署名された Panta からの依頼は、GMS が Google のアプリではないとして受け付けていません（`Caller is restricted` で拒否されることを確認済み）。気になる場合は、Gboard の設定で「使用統計情報を共有」などもオフにしてください。

---

## ソースからのビルド

1. ネイティブライブラリとグライド用モデルを以下へ配置します（`libmozkey.so` は [native-libs-v33](https://github.com/nanbeimerco/Panta-Morphe/releases/tag/native-libs-v33)、その他は [native-libs-v15](https://github.com/nanbeimerco/Panta-Morphe/releases/tag/native-libs-v15) から取得可能）：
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
- **[Sumire（KazumaProject/JapaneseKeyboard）](https://github.com/KazumaProject/JapaneseKeyboard)** — **Kazuma Naka** ([@KazumaProject](https://github.com/KazumaProject))
  グライド入力のデコードエンジン（MIT License / [sumire-glide](https://github.com/KazumaProject/sumire-glide) は Apache-2.0）、グライドモデル [sumire-glide-v1](https://huggingface.co/KazumaNaka/sumire-glide-v1)（Apache-2.0）および読み言語モデル [sumire-glide-ja-synth](https://huggingface.co/datasets/KazumaNaka/sumire-glide-ja-synth)（[CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/)）。モデル2点は無改変で再配布、エンジンは JNI 連携などのため一部改変（詳細は [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)）。
- **[Meltype](https://github.com/yksr-melt/Meltype)** — Meltype Contributors
  日本語と英語の自動判別の処理と辞書（GPL-3.0-or-later）。Java へ移植し、Mozkey と文節編集バーに合わせて改変しています。辞書には JMdict（EDRDG、CC BY-SA 4.0）、SCOWL、Unicode CLDR、Mozc 辞書、SKK 辞書（SKK-JISYO.jinmei）に由来するものを含みます（詳細は [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)）。
- **[Morphe](https://github.com/MorpheApp)** — Morphe Contributors
  Android パッチ適用フレームワークおよびビルドツールチェーン（GPL-3.0）。
- **[Lucide Icons](https://lucide.dev)** — Lucide Contributors
  設定画面・文節編集バーで使用しているベクターアイコン（ISC License）。

---

## ライセンス

- 本リポジトリのパッチソースは **GNU General Public License v3.0** ([LICENSE](LICENSE)) の下で公開されています。
- 同梱・配布される各コンポーネント（PixelBoard、Mozkey / Mozc、NAIST・ICOT 辞書条項、沖縄辞書、`llama.cpp`、Zenz モデル、Sumire、Meltype とその辞書、Lucide、Gson、smali/dexlib2）の著作権表示・ライセンス全文・免責事項は **[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)** を参照してください。
