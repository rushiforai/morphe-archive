# Gemini microG patches

[日本語](#日本語) · [English](#english) · [GitHub](https://github.com/ryuya0124/gemini-microg-patches) · [GitLab](https://gitlab.com/ryuya0124/gemini-microg-patches) · [Forgejo](https://forgejo.ryuya-dev.net/ryuya0124/gemini-microg-patches)

[![Morphe Managerに追加 / Add to Morphe Manager](docs/assets/add-to-morphe-manager.svg)](https://morphe.software/add-source?github=ryuya0124/gemini-microg-patches)

Morphe登録用JSON / Morphe source JSON · [GitLab](https://gitlab.com/ryuya0124/gemini-microg-patches/-/raw/mirror-feed/patches-bundle.json) · [Forgejo](https://forgejo.ryuya-dev.net/patches-bundle.json)

## 日本語

標準のGeminiアプリは、Samsungのセキュアフォルダ内では仕事用プロファイル向けの利用制限にかかります。このMorpheパッチ集を使うと、セキュアフォルダ内でもmicroG経由でGeminiにログインしてチャットできます。Geminiランチャー、パッチ済みGoogleアプリ、microGを同じプロファイルにインストールします。

### できること

- **microGでログインしてチャット**。通常領域やSamsungセキュアフォルダで、microGに追加したGoogleアカウントを使えます。初回に権限が必要な場合は、アプリが用途を案内します。
- **公式アプリと併用**。標準のパッチ選択でGoogleとGeminiのクローンが作成され、端末標準のGoogleアプリと並べてインストールできます。
- **Geminiの単体APKに対応**。対応版のGeminiは分割APKをそろえずにインストールできます。
- **AMOLED ブラック**。各アプリのプロフィール → 設定から個別に切り替えられます。Google では「AMOLED ブラック」でホームと下部バーを、Gemini では「ダークモードで AMOLED ブラックを使用」でチャットの背景を純黒にできます。初期設定は両方ともオフで、ライトモードの配色は変わりません。
- **Google のフィードを非表示**。Gemini の設定でオンにすると、Google アプリのホームから Discover の記事が消えます。初期設定はオフです。検索欄やアカウントメニューはそのまま使えます。記事の取得は続きます。
- **振動を個別に切り替え**。Geminiの設定に「Geminiの振動」と「Googleアプリの振動」があります。チャットの送信や回答時の振動と、Google検索やLensの振動を別々にオン／オフにできます。
- **アプリ名の変更**。初期設定では「(Morphe)」が付きます。Morphe Manager のエキスパートモードで、Google は「Google and Gemini names」、Gemini は「Gemini launcher name」の歯車を開きます。両方で「Original」を選び、任意名の欄を空にすると、元の APK と同じ名前になります。好きな名前を付ける場合は、Google 側の「Custom Gemini name in Recents」と Gemini 側の「Custom Gemini name」に同じ名前を入力すると履歴とホーム画面がそろいます。Google の名前は別に設定できます。
- **アプリアイコンの変更**。Morphe Manager で A・B・C・E から選べます。初期値は元のアイコンです。Gemini の「Gemini launcher icon」と Google の「Google and Gemini icons」内の「Gemini in Recents」を同じデザインにすると、ホーム画面と履歴がそろいます。Google の「G」は別に選べます。
- **Google（Morphe）のアイコンを非表示**。初期設定はオフです。Geminiの設定で切り替えると、アプリ一覧からGoogle（Morphe）だけを隠せます。初回インストール後はGemini（Morphe）を一度開いてください。
- **Google ドライブからファイルを選択**。Geminiの「＋」から「ドライブ」→「microG で開く」を選びます。ドライブ全体の読み取り専用権限を使い、選択画面ではファイル情報だけを取得します。編集権限は求めません。
- **Chat / Taskの切り替えを表示**。MorpheでGoogle APKに「Show Chat / Task switch」を追加すると、Taskを利用できるアカウントで切り替えを表示できます。
- **Geminiのオーバーレイを表示**。端末のアシスタント操作からGeminiを呼び出せます。
- **パッチ済みの他のアプリと連携**。YouTube Music などの Morphe 版を Gemini から開いて操作できます。Gemini の設定の「パッチ済みアプリ」で、アプリごとに元の版とパッチ版を選べます。初期設定は元のアプリです。
- **複数の言語で話しかける**。Google アプリの「設定 → 音声 → 言語」で選んだ言語を Gemini が聞き取ります。
- **Google の音声検索を再試行**。検索が拒否されたら「端末の音声入力で検索」をタップします。端末に音声認識アプリが必要です。
- **現在地に合わせた回答**。Google と microG に位置情報の使用を許可すると、Gemini が現在地を利用できます。
- **既存チャットの更新警告を軽減**。会話を続けるときにアプリの更新を促されるケースを減らします。

### インストール

1. **Morphe Manager 2.7.1以降**を用意します。Android端末でこのページの **Add to Morphe Manager** をタップし、安定版のパッチソースを追加します。
2. Google の単体APKと Gemini **1.0.411.1041356000.0-release**（444）を両方とも **標準のパッチ選択** で処理します。Google は **17.86.11.sa.arm64**（パッチ **0.3.36 以降**）、**17.84.16.ve.arm64 / 17.84.16.sa.arm64**（安定版）、**17.86.10.ve.arm64 / 17.86.10.sa.arm64**（ベータ版）から選べます。**17.88.13.ve.arm64 / 17.88.13.sa.arm64**（ベータ版）はパッチ **0.3.39 以降**で使えます。Android 12（API 31）では、GoogleはAndroid 11以降向け、Geminiは444のAndroid 9以降向けまたは10以降向けを選びます。Android 12L以降向けの444はAndroid 12では使えません。[対応APKとバリアント](docs/setup-en.md#input-versions-and-variants)
   - Gemini 444を使う場合、Managerが361を案内しても「いいえ、すでに持っています」を選んで444の元APKを指定できます。
3. 端末標準のGoogleアプリを残した状態で、使用するプロファイルに[Morphe MicroG 8系](https://github.com/MorpheApp/morphe-microg/releases/latest)、パッチ済みGoogle、パッチ済みGeminiをインストールします。セキュアフォルダで使う場合は、3つともフォルダ内にインストールします。Morphe MicroGにアカウントを追加してからGemini (Morphe)を開き、案内に沿ってアカウントへのアクセスを許可します。

Google と Gemini は同じ MPP でパッチしてください。Gemini のアイコンから起動したときに Google 側のパッチが古い、または不明と表示されたら、同じ MPP で Google の元 APK を再パッチして上書きしてください。v0.3.22 以前の Google 側のパッチは「不明」と表示されます。

**microGの選び方**　[Morphe MicroG 8系（安定版）](https://github.com/MorpheApp/morphe-microg/releases/latest)を推奨します。[microG RE 7系](https://github.com/MorpheApp/morphe-microg/releases)も対応していますが、非推奨です。既定設定のパッチは、同じプロファイルで有効なものを起動時に選びます。両方がある場合は、アカウントがあるほうを優先し、両方にアカウントがある場合や判定できない場合は7系を使います。GoogleとGeminiを同じMPPの既定設定でパッチしてください。7系から8系へはアカウントが引き継がれないため、8系で別途ログインして権限を許可します。

選んだmicroGが見つからない場合は配布ページ、無効な場合はアプリ情報を案内します。更新通知は同じ系列が対象で、8系では開発版も確認します。

ミラーを使う場合は、上のGitLabまたはForgejoのJSON URLを **Sources → Remote** に入力してください。MPPを手動で追加する場合は、リリースから `.mpp` を取得して **Sources → Local** で開けます。 [GitHubの安定版](https://github.com/ryuya0124/gemini-microg-patches/releases/latest) · [GitLabのリリース](https://gitlab.com/ryuya0124/gemini-microg-patches/-/releases) · [Forgejoのリリース](https://forgejo.ryuya-dev.net/ryuya0124/gemini-microg-patches/releases)

更新時は前回と同じ署名キーを使ってください。起動・ログイン・インストールで困ったときは、詳細手順を参照してください。[セットアップ詳細（英語）](docs/setup-en.md) · [トラブルシューティング](docs/troubleshooting.md)

## English

Gemini’s work-profile restrictions limit use of the official app inside Samsung Secure Folder. These Morphe patches let you sign in and chat with Gemini inside Secure Folder using microG. Install the Gemini launcher, the patched Google app, and microG in the same Android profile.

### What the patches do

- **Sign in and chat with microG.** Use the Google account added to microG in your regular profile or Samsung Secure Folder. The app explains why it needs account access before requesting permission.
- **Install alongside the official apps.** The default selection creates separate Google and Gemini clones that can coexist with the system Google app.
- **Use a single Gemini APK.** Supported Gemini versions can be installed without their resource splits.
- **AMOLED black.** Tap your profile picture → Settings in each app. In Google, turn on “AMOLED black” for a pure black Home screen and bottom bar. In Gemini, turn on “AMOLED black in dark mode” for a pure black chat background. Both switches default to off and leave light mode unchanged.
- **Hide the Google Discover feed.** Turn on “Hide Google Discover feed” in Gemini settings to hide cards on the Google app’s home screen. The switch is off by default. Search and the account menu stay available. Google may still fetch articles.
- **Control vibration separately.** In Gemini settings, use separate switches for Gemini vibration during chats and for Google app vibration in Search and Lens.
- **App names.** Names keep “(Morphe)” by default. In Morphe Manager’s Expert mode, open the gear next to “Google and Gemini names” on Google and “Gemini launcher name” on Gemini. Choose “Original” on both and clear the custom fields to use the original APK names. To match Recents and the home screen, enter the same name in “Custom Gemini name in Recents” on Google and “Custom Gemini name” on Gemini. You can rename Google separately.
- **Custom app icons.** Choose A, B, C or E in Morphe Manager, or keep the original icons by default. Match “Gemini launcher icon” on Gemini with “Gemini in Recents” under “Google and Gemini icons” on Google. You can choose a separate design for the Google G.
- **Hide the Google (Morphe) icon.** Open Gemini (Morphe) once after installing. The icon is shown by default. You can hide it and restore it in Gemini settings.
- **Choose files from Google Drive.** In Gemini, select **+ → Drive → Browse with microG**. The picker requests read-only access to all Drive files and retrieves only file details. It does not request permission to edit files.
- **Show the Chat / Task switch.** Enable “Show Chat / Task switch” when patching the Google APK in Morphe. Task availability depends on your account.
- **Open the Gemini overlay** with your device’s assistant shortcut.
- **Use your other patched apps.** Gemini can open and control Morphe versions of apps such as YouTube Music. In Gemini settings, open **Patched apps** to choose between the original and the patched version of each app. The original is selected by default.
- **Speak several languages.** Gemini understands the languages selected in the Google app under Settings → Voice → Languages.
- **Retry voice searches.** If Google denies a voice search, tap **Search using device voice input**. This requires a speech recognition app on the device.
- **Get local answers.** Allow Google and microG to use your location so Gemini can provide nearby results.
- **Reduce the update warning for existing chats.** The patches mitigate the “Conversation requires an update” warning that can interrupt some conversations.

### Installation

1. Use **Morphe Manager 2.7.1 or newer**. Tap **Add to Morphe Manager** at the top of this page on your Android device to add the stable patch source.
2. Patch a standalone Google APK and Gemini **1.0.411.1041356000.0-release** (444) using the **default patch selection**. Use **17.86.11.sa.arm64** (requires patch **0.3.36 or later**), **17.84.16.ve.arm64 / 17.84.16.sa.arm64** (stable), or **17.86.10.ve.arm64 / 17.86.10.sa.arm64** (beta). Support for **17.88.13.ve.arm64 / 17.88.13.sa.arm64** (beta) requires patch **0.3.39 or later**. On Android 12 (API 31), choose the Google variant for Android 11+ and a Gemini 444 variant for Android 9+ or 10+. The 12L+ variant requires API 32. [Supported APK variants](docs/setup-en.md#input-versions-and-variants)
   - If Manager suggests Gemini 361 and you want 444, choose **No, I already have it** and select the original 444 APK.
3. Keep the system Google app installed. Install [Morphe MicroG 8.x](https://github.com/MorpheApp/morphe-microg/releases/latest) and both patched apps in the profile you want to use. For Secure Folder, install all three inside the folder. Add your account to Morphe MicroG, open Gemini (Morphe), and follow the prompts to grant account access.

Patch Google and Gemini with the same MPP. If launching Gemini from its icon shows an old or unknown Google patch version, repatch the original Google APK with the same MPP and install it over the patched Google app. Google apps patched with v0.3.22 or earlier show an unknown version.

**Choosing microG**　[Morphe MicroG 8.x stable](https://github.com/MorpheApp/morphe-microg/releases/latest) is recommended. [microG RE 7.x](https://github.com/MorpheApp/morphe-microg/releases) remains supported but is not recommended. The default patch selects an enabled provider in the same profile when the app starts. If both are installed, it prefers the one with an accessible account, using 7.x if both have accounts or the choice is unclear. Patch Google and Gemini with the same MPP and default settings. Accounts do not transfer from 7.x to 8.x; sign in to 8.x separately and grant access when prompted.

If the selected provider is missing, Gemini links to its download page. If it is disabled, Gemini opens App info. Update notices stay within the selected series and include 8.x preview releases.

To use a mirror, paste the GitLab or Forgejo JSON URL above into **Sources → Remote**. To add an MPP manually, download the `.mpp` from a release and open it via **Sources → Local**. [Stable release on GitHub](https://github.com/ryuya0124/gemini-microg-patches/releases/latest) · [GitLab releases](https://gitlab.com/ryuya0124/gemini-microg-patches/-/releases) · [Forgejo releases](https://forgejo.ryuya-dev.net/ryuya0124/gemini-microg-patches/releases)

Keep the same signing key when updating an existing installation. See the setup guide for help with APK variants, account permissions, and optional Play Store update blocking. [Detailed setup guide](docs/setup-en.md)

## 開発 / Development

[開発ガイド / Developer guide](docs/development.md)

## Credits

[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) · [Morphe patches](https://github.com/MorpheApp/morphe-patches) · [microG](https://github.com/microg/GmsCore)

## ライセンス / License

ryuya0124 が権利を持つ独自のコードと文書は [MIT ライセンス](LICENSE) で提供します。外部からの寄稿（PR #14）と関連ソフトウェアについては[適用範囲](THIRD_PARTY_NOTICES.md)をご覧ください。

Original code and documentation owned by ryuya0124 are available under the [MIT License](LICENSE). See [license scope and third-party notices](THIRD_PARTY_NOTICES.md) for PR #14 and external software.

## 開発を応援する / Support development

このプロジェクトが役に立ったら、[GitHub Sponsors](https://github.com/sponsors/ryuya0124) で開発を応援していただけるとうれしいです。

If this project helps you, consider supporting my work on [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![開発を応援する / Support development](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
