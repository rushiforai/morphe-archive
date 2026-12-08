<p align="center">
  <a href="https://morphe.software/add-source?github=Ayufa/ayufa-patches">
    <img src=".github/assets/add-to-morphe.svg" alt="Morphe に追加" height="48">
  </a>
</p>

# 🧩 Ayufa パッチ

<p align="center">

![GitHub Release](https://img.shields.io/github/v/release/Ayufa/ayufa-patches?include_prereleases&style=for-the-badge)
![License](https://img.shields.io/github/license/Ayufa/ayufa-patches?style=for-the-badge)
![GitHub Stars](https://img.shields.io/github/stars/Ayufa/ayufa-patches?style=for-the-badge)
![GitHub Forks](https://img.shields.io/github/forks/Ayufa/ayufa-patches?style=for-the-badge)
![GitHub Issues](https://img.shields.io/github/issues/Ayufa/ayufa-patches?style=for-the-badge)

</p>

日本語 | [English](README.en.md)

> [!NOTE]
>
> 個人的に作っている、Morphe 用の独自パッチ集です。公式の Morphe パッチではありません。

## Contents

- [このリポジトリについて](#-このリポジトリについて)
- [使い方](#使い方)
- [パッチの詳細](#パッチの詳細)
- [パッチ一覧](#-パッチ一覧)
- [不具合の報告](#不具合の報告)
- [FAQ](#faq)
- [本家との関係](#本家との関係)
- [自分でビルドする場合](#️-自分でビルドする場合)
- [ライセンス](#-ライセンス)

## ❓ このリポジトリについて

<details>
<summary>概要</summary>

本家のパッチ（[MorpheApp/morphe-patches](https://github.com/MorpheApp/morphe-patches)）で満足できなかったところや、自分が欲しい機能だけを少し足す、という位置づけのパッチ集です。

| 対象アプリ | 対象バージョン | パッチ数 |
|---|---|---|
| Simeji | 23.8 | 14 |
| Yahoo!乗換案内 | 8.5.8 | 2 |

</details>

## ⚠️ 免責

個人の趣味で作っているものです。動作は自分の環境で確認していますが、すべての環境での動作は保証できません。大事な端末で使う前に、よく確認してください。

## 使い方

上のボタンから、このリポジトリを Morphe のパッチソースに追加して、使いたいパッチを選んで適用します（このリポジトリのパッチだけで大丈夫です）。

## パッチの詳細

### ⌨️ Simeji

<details>
<summary>Simeji のパッチ詳細</summary>

対象はすべて Simeji **23.8** です。各パッチの有効・無効は、アプリ内の「Ayufaパッチ設定」から再パッチなしで切り替えられます。

| パッチ | 何をするか |
|---|---|
| 変換エンジンの署名検証を回避 | Simeji 22.6 以降のネイティブ変換エンジン（`libbaiduime.so`）が再署名ビルドで初期化を拒否し変換候補が出なくなる問題を回避します。23.8 をパッチして使う場合は有効にしてください |
| 広告を非表示 | 候補欄に出る広告、ストア入場時の全面広告、Webキャンペーンのポップアップを消します。リワード広告もブロックします（広告を見ると解放される機能も止まります） |
| プロモーションを非表示 | 全画面のキャンペーン／宣伝アクティビティが開かないようにします |
| VIP案内画面をブロック | VIPの案内画面を開かないようにします。この画面はアプリ内課金の購入画面も兼ねているため、ブロック中はアプリ内からは契約できなくなります |
| プッシュポップアップを無効化 | プッシュキャンペーンのダイアログ型ポップアップを表示しません（通常の通知は影響なし） |
| 解約時の引き止め画面をスキップ | VIP解約時の引き止め画面を飛ばして、解約手続きに直行します |
| 解析レポートを無効化 | AppsFlyer へのイベント送信と、Simeji 独自の統計レポート送信を止めます。キーボード・変換・同期などの本体機能には触りません |
| ポイント入口を非表示 | ポイントストアやキャンペーンへの入口（ポイント導線）を表示しません |
| レビュー依頼を無効化 | Google Play の星評価依頼（独自ダイアログと Play 内レビュー依頼の両方）を出さないようにします |
| AIアシスタントのアイコンを非表示 | キーボード右上に表示されるロボット（AIアシスタント）のアイコンと、その吹き出しメッセージを表示しません。アイコンがあった一番上の帯も畳むので、空の帯は残りません。入力・変換には影響しません |
| VIPを偽装 | 端末内のVIP判定だけを有効にします。ツールバーのカスタマイズや、自作きせかえのVIPパーツなど、端末内で完結する機能が使えるようになります（初期値はオフ） |
| アプリ内設定画面を追加 | Simeji の設定タブの一番下に「Ayufaパッチ設定」の入口を追加します。各パッチの切り替えにはこのパッチが必要です |
| コントロールパネルにカーソル移動を追加 | コントロールパネルのツールバーカスタマイズに「カーソル移動」の項目を追加します。ツールバー設定で配置すると他の項目と同じように並び替えられ、押したまま左右にスライドするとテキストのカーソルが左右に動きます |
| カーソル移動パッド用リソース | 「コントロールパネルにカーソル移動を追加」がツールバー設定に項目を表示するための文字列とアイコンです。単体では何も変わりません |

#### Simeji の注意点

- **設定の場所**：「アプリ内設定画面を追加」を当てると、Simeji アプリ下部の「設定」タブの一番下に「Ayufaパッチ設定」が追加されます。初期値は、VIP偽装以外すべてオンです
- **Google アカウントでログインできません**：再署名されたアプリでは、Google ログインの署名照合（パッケージ名＋証明書）が通らないためです。パッチでは回避できません。Baidu アカウントの ID／パスワードでのログインは影響を受けません
- **VIP偽装の限界**：VIP特典のうちサーバー側で管理されているもの（クラウドきせかえ・バックアップ・翻訳・AI枠など）は、偽装しても使えません

</details>

### 🚃 Yahoo!乗換案内

<details>
<summary>Yahoo!乗換案内のパッチ詳細</summary>

対象はすべて Yahoo!乗換案内 **8.5.8** です。

| パッチ | 何をするか |
|---|---|
| 広告を非表示 | 各画面のバナー・ネイティブ広告と、全画面のオーバーレイ広告を消します |
| プロモーションを非表示 | LY連携のプロモーションモーダルを表示しません |

#### Yahoo!乗換案内の注意点

- **有料会員（プレミアム）自体がありません**：完全無料のアプリのため、対象外です
- 動画広告は対象外です
- アプリは分割APK形式で配布されています

</details>

## 🩹 パッチ一覧

<!-- PATCHES_START -->
> **[v1.8.1](https://github.com/Ayufa/ayufa-patches/releases/tag/v1.8.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;96 patches total
<details>
<summary>📦 Simeji&nbsp;&nbsp;•&nbsp;&nbsp;14 patches</summary>
<br>

**Package name:** `com.adamrocker.android.input.simeji`

**🎯 Supported versions:**

| 23.8 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AIアシスタントのアイコンを非表示](#ai) | キーボード右上に表示されるロボット（AIアシスタント）のアイコンと吹き出しメッセージを非表示にします。アイコンがあった一番上の帯も畳むので、空の帯は残りません。入力・変換には影響しません。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [VIPを偽装](#vip) | 端末内のVIP判定を有効化します。ツールバーのカスタマイズや自作きせかえのVIPパーツなど、端末内で完結する機能が使えるようになります。クラウドきせかえ・クラウド定型文・AIチャットなど、サーバー側で判定される特典は使えません。有効・無効はアプリ内設定（Ayufaパッチ設定）で切り替えます（初期値はオフです）。 |  |
| [VIP案内画面をブロック](#vip) | VIPの案内画面を開かないようにします。注意: この画面はアプリ内のサブスクリプション購入画面も兼ねているため、ブロック中はアプリ内から契約できなくなります。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [アプリ内設定画面を追加](#) | Simeji の設定タブの一覧に「Ayufaパッチ設定」の入口を追加します。各 Simeji パッチの有効・無効や VIP偽装を、再パッチなしでアプリ内から切り替えられるようになります。他の Simeji パッチを切り替えるには、このパッチの適用が必要です（未適用の場合は各パッチの初期値どおりに動作します）。 |  |
| [カーソル移動パッド用リソース](#) | 「コントロールパネルにカーソル移動を追加」がツールバー設定に項目を表示するために必要な文字列とアイコンを、アプリに追加します。このパッチ単体では何も変わりません。 |  |
| [コントロールパネルにカーソル移動を追加](#) | コントロールパネルのツールバーカスタマイズに「カーソル移動」の項目を追加します（iPhone版 Simeji のカーソルキーと同じ機能です）。ツールバー設定で配置すると、他の項目と同じように並び替えられます。置いた項目を押したまま左右にスライドすると、スライドした分だけテキストのカーソルが左右に動きます。日本語の変換中に使うと、方向キーと同じく文節の移動になります。 |  |
| [プッシュポップアップを無効化](#) | プッシュキャンペーンのポップアップダイアログを表示しなくします。通常の通知には影響しません。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [プロモーションを非表示](#) | 全画面のプロモーション画面（キャンペーンやアップセルのページ）を開かないようにします。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [ポイント入口を非表示](#) | ポイントストアやキャンペーンへの入口となる Simejiポイントの入口を非表示にします。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [レビュー依頼を無効化](#) | Google Play の評価依頼を無効化します。Simeji 独自のガイドダイアログと、Play のアプリ内レビューの両方が対象です。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [変換エンジンの署名検証を回避](#) | Simeji 22.6 以降のネイティブ変換エンジン（libbaiduime.so）が再署名ビルドで初期化を拒否し変換候補が出なくなる問題を回避します。Simeji 23.8 をパッチして使う場合はこのパッチを有効にしてください。 |  |
| [広告を非表示](#) | Simeji の広告（候補欄の広告、ストア入口の全画面広告、Webキャンペーンのポップアップ）を非表示にします。リワード広告もブロックします。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [解析レポートを無効化](#) | Simeji の利用状況イベント送信を止めます。AppsFlyer 向けの入口と、自社統計の送信処理が、アプリ内設定（Ayufaパッチ設定）のトグルがオンの間だけ無効になります。統計モジュールの初期化には触りません（キーボード表示時に設定オブジェクトを参照するため、潰すとキーボードが落ちます）。 |  |
| [解約時の引き止め画面をスキップ](#) | VIPサブスクリプション解約時に表示される引き止め画面をスキップし、そのまま解約フローへ進みます。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |

</details>

<details>
<summary>📦 Kakao Talk&nbsp;&nbsp;•&nbsp;&nbsp;79 patches</summary>
<br>

**Package name:** `com.kakao.talk`

**🎯 Supported versions:**

| 26.10.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Add Packet Handler](#add-packet-handler) | Adding the Loco Packet Handler allows external applications to handle the app's packets, which may compromise security.<br>Conflicts may occur on some systems. |  |
| [Add Pine Lib](#add-pine-lib) | add libpine.so to the app's native libraries |  |
| [Add settings resources](#add-settings-resources) | Adds Morphe settings layout resources to the app. |  |
| [Add settings tab](#add-settings-tab) | Adds a settings tab to the app. |  |
| [Allow Hide on Any Chat](#allow-hide-on-any-chat) | Users with hiding privileges can hide any chat, including their own messages. |  |
| [Allow Open Chat Managers To Block Members](#allow-open-chat-managers-to-block-members) | Shows the personal block button for eligible members alongside Open Chat host actions. |  |
| [Allow custom profile images](#allow-custom-profile-images) | Adds a photo picker and adjustable images to the custom profile editor. |  |
| [Allow direct thread reply editing](#allow-direct-thread-reply-editing) | Shows the edit action when long-pressing your own thread replies in the main chat. |  |
| [Allow invisible characters](#allow-invisible-characters) | Stops zero width and other invisible characters from being stripped out of the chat input and out of the messages shown in a chat room. |  |
| [Allow open chat media bundle](#allow-open-chat-media-bundle) | Removes the open chat restriction that stops webp, gif and other media from being bundled into a single multi-photo message. |  |
| [Allow profile media download](#allow-profile-media-download) | Adds the save option of the profile media viewer to the profile pictures and background images of other people. |  |
| [Allow reply to feed](#allow-reply-to-feed) | Adds a setting to allow swiping feed messages to reply, or to comment where chat room comments are enabled. |  |
| [Always Show Kick Button](#always-show-kick-button) | Always shows the kick button in group member management. |  |
| [Block reactions on deleted or hidden messages](#block-reactions-on-deleted-or-hidden-messages) | Stops reactions, including the double tap gesture, from being sent on messages that the server considers deleted or hidden and that are only still visible because they are kept by a patch. |  |
| [Block replies on deleted or hidden messages](#block-replies-on-deleted-or-hidden-messages) | Stops the swipe gesture, and any reply or comment send, from targeting messages that the server considers deleted or hidden and that are only still visible because they are kept by a patch. |  |
| [Bypass Moat check](#bypass-moat-check) | Adds a setting to prevent KakaoPay Moat initialization, network requests, scans, security information sharing, telemetry, and force-off reports while returning benign integrity results. Payments on a modified build are still risky. |  |
| [Bypass input mention limit in non-multichat](#bypass-input-mention-limit-in-non-multichat) | Bypass the limit of input mentions in non-multichat rooms |  |
| [Change model](#change-model) | Changes the device model to supporting subdevice features | • Brand<br>• Manufacturer<br>• Model<br>• Device<br>• Product<br>• Board<br>• Hardware<br>• CPU ABI<br>• SoC manufacturer<br>• SoC model<br>• Fingerprint<br>• Build ID<br>• Display<br>• Build type<br>• Tags |
| [Change package name](#change-package-name) | Appends ".revanced" to the package name by default. For KakaoTalk only | • Package name<br>• Update permissions<br>• Update providers |
| [Custom branding](#custom-branding) | Customize app branding (name) | • Custom app name |
| [Default external browser](#default-external-browser) | Sets the default external browser for KakaoTalk to the system's default browser. |  |
| [Disable 300+ unread limit](#disable-300-unread-limit) | Always show the real unread count instead of '300+' in chatroom list |  |
| [Disable 99 unread limit](#disable-99-unread-limit) | Skip the 99-cap so unread count shows full value |  |
| [Disable AdFit environment detection](#disable-adfit-environment-detection) | Stops the AdFit ad SDK from reporting a root or emulator verdict to its telemetry and ad request endpoints. |  |
| [Disable ChatRoomAdController](#disable-chatroomadcontroller) | Disables the open-link chat room BizBoard ad controller. |  |
| [Disable Collapse Button](#disable-collapse-button) | Disable collapse button on OpenChatList |  |
| [Disable Community Tab](#disable-community-tab) | Disables Community Tab |  |
| [Disable Friend Feed tab](#disable-friend-feed-tab) | Adds an option to replace the Friend Feed tab with the classic Friends tab. |  |
| [Disable Friend Lists ad](#disable-friend-lists-ad) | Disables the friend tab BizBoard and global-region ads in KakaoTalk. |  |
| [Disable OpenChat feed ad](#disable-openchat-feed-ad) | Disables the OpenChat tab feed ad load and render paths. |  |
| [Disable Pay banner ad](#disable-pay-banner-ad) | Disables the KakaoPay banner ad load and render paths. |  |
| [Disable S2Event](#disable-s2event) | Disables Tracker |  |
| [Disable SDK Tracker](#disable-sdk-tracker) | Disables the SDK Tracker in KakaoTalk. |  |
| [Disable SSL pinning](#disable-ssl-pinning) | Adds a debug option to inspect OkHttp and WebView HTTPS traffic using an installed proxy CA certificate. |  |
| [Disable Sentry](#disable-sentry) | Disables Sentry error reporting in KakaoTalk. |  |
| [Disable ShortForm ad](#disable-shortform-ad) | Disables the shortform ad load and render paths. |  |
| [Disable Talk Share Log](#disable-talk-share-log) | Disable talk share log |  |
| [Disable abuse detection report](#disable-abuse-detection-report) | Answers the startup and login integrity challenge with an empty token and a benign Play Integrity failure code instead of a Google-signed token that would expose the re-signed certificate. The report itself is still sent, so the client does not go conspicuously silent on the server's nonce the way suppressing it entirely would. |  |
| [Disable chat room list ad](#disable-chat-room-list-ad) | Disables chat room list and Call filter ads, including reserved ad rows. |  |
| [Disable navigation bar animation](#disable-navigation-bar-animation) | Adds an option to enter chats without transition delays and show the bottom bar immediately on return. |  |
| [Disable open chat room comments](#disable-open-chat-room-comments) | Adds a setting to disable comments in open chat rooms. |  |
| [Disable verifying signature](#disable-verifying-signature) | Disables the signature verification check that prevents the app from running. |  |
| [Enable Markdown](#enable-markdown) | Render plain text messages with markdown-style formatting. |  |
| [Enable send big text](#enable-send-big-text) | Allows sending big text messages in KakaoTalk. |  |
| [Force enable debug mode](#force-enable-debug-mode) | Enables debug mode in the app. |  |
| [Force enable emoticon plus feature](#force-enable-emoticon-plus-feature) | Force enable emoticon plus feature (Unpurchased emoticon can be sent once per day) |  |
| [Ghost Mode](#ghost-mode) | Adds options to hide your typing status and to keep chats from being marked as read. |  |
| [Hide More tab Game tab](#hide-more-tab-game-tab) | Hides the Game tab from the More tab. |  |
| [Hide More tab components](#hide-more-tab-components) | Adds options to hide components from the More tab. |  |
| [Hook Package Manager](#hook-package-manager) | Hooks the Package Manager to bypass integrity checks. |  |
| [Ignore forward restriction](#ignore-forward-restriction) | Ignores the restrictions that stop messages such as KakaoLink from being forwarded to another chatroom. |  |
| [Open chat member memo](#open-chat-member-memo) | Adds a private memo to open chat members, shown on their profile and next to their nickname. |  |
| [Open profile from open chat feed](#open-profile-from-open-chat-feed) | Opens open chat member profiles from join and leave feed messages. |  |
| [Override feature flag](#override-feature-flag) | Overrides the feature flag to enable the feature. | • Feature flag overrides |
| [Register settings activity](#register-settings-activity) | Registers the Morphe settings activity in the app manifest. |  |
| [Remove BizBoard ads](#remove-bizboard-ads) | Removes the BizBoard ad by forcing its dimensions to 0x0 and visibility to GONE in onMeasure. |  |
| [Remove More tab ad](#remove-more-tab-ad) | Removes the ad from the More tab. |  |
| [Remove OpenLink chat room list ad](#remove-openlink-chat-room-list-ad) | Removes the OpenLink chat room list ad. |  |
| [Remove Short-form Tab](#remove-short-form-tab) | Removes the Short-form tab from the now screen. |  |
| [Remove feed ad](#remove-feed-ad) | Removes the feed ad from the app. |  |
| [Remove focus ad](#remove-focus-ad) | Removes the focus ad from the app. |  |
| [Remove local connect tab](#remove-local-connect-tab) | Adds an option to remove the local connect tab from the bottom navigation bar. |  |
| [Remove native ad](#remove-native-ad) | Removes the native ad from the app. |  |
| [Remove shop tab](#remove-shop-tab) | Adds an option to remove the shop tab from the bottom navigation bar. |  |
| [Remove tab banner ads](#remove-tab-banner-ads) | Removes main tab banners and disables AdFit talk banners. |  |
| [Restore keyword notification log](#restore-keyword-notification-log) | Restores the removed keyword notification collection view along with its chat list entry. |  |
| [Show chatroom channel ID](#show-chatroom-channel-id) | Shows the channel ID in chatroom settings and copies it when tapping the chat side title. |  |
| [Show deleted, hidden, or edited messages](#show-deleted-hidden-or-edited-messages) | Allows you to see deleted, hidden, and edited message history in chat logs. | • Deleted color<br>• Hidden color |
| [Show message details](#show-message-details) | Adds a long-press action to inspect the complete ChatLog object, including inherited and message-specific fields, as JSON. |  |
| [Show message read receipts](#show-message-read-receipts) | Shows the members who have or have not read each chat message. |  |
| [Show messages restricted to mobile](#show-messages-restricted-to-mobile) | Shows the content of AlimTalk, Leverage and Universal messages that are replaced with a placeholder asking to open them on mobile while signed in on a sub device. |  |
| [Show who hid messages or removed members](#show-who-hid-messages-or-removed-members) | Shows the nickname of the host or staff member who hid messages or removed members in open chats. |  |
| [Spoof App ID](#spoof-app-id) | Spoofs the App ID to bypass integrity checks. (to bypass biometric auth etc.) |  |
| [Spoof apk checksums](#spoof-apk-checksums) | Spoofs the apk checksums to pass integrity checks. |  |
| [Spoof attestation package name](#spoof-attestation-package-name) | Reports the original package name in the attestation report, which otherwise reveals a renamed install. Only the report is affected, so the app keeps using its real package name everywhere else. |  |
| [Spoof installer package name](#spoof-installer-package-name) | Reports Google Play as the install source in the integrity report, which otherwise reveals a sideloaded install. |  |
| [Spoof signature](#spoof-signature) | Spoofs the app signature to pass integrity checks. |  |
| [Strip image metadata](#strip-image-metadata) | Removes EXIF metadata, including the GPS capture location, from images sent in original quality, while keeping the picture and its orientation intact. |  |
| [Version info patch](#version-info-patch) | Patches the version info to include '(ReVanced)' in the version string. |  |

</details>

<details>
<summary>📦 Yahoo!乗換案内&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `jp.co.yahoo.android.apps.transit`

**🎯 Supported versions:**

| 8.5.8 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [プロモーションを非表示](#) | Yahoo!乗換案内のLY連携プロモーションモーダルを表示しません。 |  |
| [広告を非表示](#) | Yahoo!乗換案内の広告（各画面のバナー・ネイティブ広告、全画面のオーバーレイ広告）を非表示にします。 |  |

</details>

<details>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable Sentry telemetry](#disable-sentry-telemetry) | Disables Sentry telemetry. See https://sentry.io/for/android/ for more information. |  |

</details>

<!-- PATCHES_END -->

## 不具合の報告

このリポジトリの Issue に報告してください。その際、次の情報を添えてもらえると助かります。

- アプリのバージョン
- 使ったパッチソースのリリース（例：`stable v1.2.0` / `dev v1.3.0-dev.9`）
- APK の入手元と形式（例：APKMirror の単一APK、XAPK など）
- 可能ならログ

本家のパッチ自体の不具合は、ここでは直せません。

## FAQ

<details>
<summary>Google アカウントでログインできないのはなぜ？</summary>

再署名されたアプリは、Google ログインの署名照合（パッケージ名＋証明書）を通らないためです。パッチでは回避できません。Baidu アカウントの ID／パスワードでのログインは影響を受けません。

</details>

<details>
<summary>対象バージョン以外には当てられますか？</summary>

当てられません。バージョンごとに動作を確認しているため、対象バージョンの APK を用意してください。

</details>

<details>
<summary>「VIPを偽装」をオンにすれば、VIP特典が全部使えますか？</summary>

使えません。端末内で完結するもの（ツールバーのカスタマイズ、自作きせかえのVIPパーツなど）だけです。クラウドきせかえ・バックアップ・翻訳・AI枠など、サーバー側で管理されている特典は使えません。

</details>

<details>
<summary>Simeji の設定はどこにありますか？</summary>

「アプリ内設定画面を追加」を当てると、Simeji アプリ下部の「設定」タブの一番下に「Ayufaパッチ設定」が追加されます。そこで各パッチのオン／オフを切り替えます。

</details>

<details>
<summary>本家のパッチと一緒に使うのですか？</summary>

Simeji のパッチは単体で動作します（本家に Simeji 向けのパッチはありません）。

</details>

## 🛠️ 自分でビルドする場合

- `./gradlew buildAndroid` を実行すると、`patches/build/libs/` に `.mpp` ファイルができます
- できたファイルは Morphe Desktop などから、他のパッチバンドルと同じように使えます
- 開発は `dev` ブランチで行い、`main` にマージすると安定版のリリースが作られます

## ❤️ 寄付

寄付は完全に任意です。使ってくれること、不具合を報告してくれることが一番の支援です。

もし開発の支援をしたい場合は、GitHub Sponsors からお願いします。

- [GitHub Sponsors](https://github.com/sponsors/Ayufa)

## ❤️ クレジット

- [Morphe](https://github.com/MorpheApp/)
- 土台は本家の [Morphe Patches テンプレート](https://github.com/MorpheApp/morphe-patches-template)です

## 📜 ライセンス

GPL-3.0（[LICENSE](LICENSE)）。[NOTICE](NOTICE) もあわせてご覧ください。
