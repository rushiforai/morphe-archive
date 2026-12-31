<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset=".github/assets/banner-light.svg">
  <img alt="Ayufa Patches" src=".github/assets/banner-dark.png" width="540">
</picture>

<br>

A personal Morphe patch collection — ad removal and small quality-of-life tweaks for everyday Android apps.

<br>

<a href="https://morphe.software/add-source?github=Ayufa/ayufa-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

<br>
<br>

**English** &nbsp;/&nbsp; [日本語](README.ja.md) &nbsp;·&nbsp; [Releases](https://github.com/Ayufa/ayufa-patches/releases) &nbsp;·&nbsp; [Changelog](CHANGELOG.md) &nbsp;·&nbsp; [Issues](https://github.com/Ayufa/ayufa-patches/issues) &nbsp;·&nbsp; [Sponsors](https://github.com/sponsors/Ayufa)

</div>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

> Not an official [Morphe](https://github.com/MorpheApp/morphe-patches) repository. Patches are tested on personal devices only; use at your own risk.

## Getting Started

1. Tap **Add to Morphe** above to add this repository as a patch source.
2. Grab the **exact target APK version** listed below (other versions are not supported).
3. Select the patches you want and build — works standalone without upstream patches.

## Supported Apps

| App | Version | Patches |
| :--- | :---: | :---: |
| **Simeji** | `24.0.1` | 15 |
| **Kakao Talk** | `26.10.1` | 79 |
| **Twitch** | `32.5.0` | 31 |
| **Yahoo! Transit** | `8.5.8` | 2 |

<sub>Also includes 1 universal patch (Disable Sentry telemetry).</sub>

<sub>Versions use `major.minor.patch`: major = number of supported apps (4 apps → `4.0.0`), minor = new features, patch = bug fixes; adding an app bumps the major version.</sub>

### Notes

**Simeji (`24.0.1`)**
- With 「アプリ内設定画面を追加」 applied, "Ayufaパッチ設定" appears at the bottom of Simeji's **Settings** tab to toggle every patch without re-patching (all on by default except VIP spoofing).
- Keep 「変換エンジンの署名検証を回避」 enabled on 24.0.1, otherwise conversion candidates will not initialize in re-signed builds.
- Google Sign-In requires installing MicroG RE 8.0 or later and enabling 「MicroG で Google ログイン」 (on by default) when patching. Baidu account (ID/password) login is unaffected.
- VIP spoofing only unlocks on-device features (toolbar customization, VIP parts in custom skins). Server-side perks (cloud skins, backup, translation, AI quota) remain unavailable.

**Kakao Talk (`26.10.1`)**
- 79 patches covering chats, Open Chat, profile media, ads, and telemetry. See the full list in the [Patches](#patches) section below.

**Twitch (`32.5.0`)**
- With `Ayufa Twitch settings` applied, a custom-designed "Ayufa Settings" screen is added to Twitch Settings with automatic 10-language detection (plus in-app language picker), live `/health` status & latency checks, and runtime toggles for all features.
- `Turbo playlist proxy` blocks live ads on-device by default through the built-in relay and ad swap, without any external proxy server (video segments stream directly from Twitch CDN). Normally it uses the VideoAdBlockForTwitch v6.1-style multi-session ad swap: when an ad is detected, it fetches another session's playback via GQL and splices in segments of the same quality with `EXT-X-DISCONTINUITY`, hiding the ad at full quality (only logged-out session kinds are used; VOD/archive is not handled). If no other session can be obtained, it falls back to the classic 360p relay (picture-by-picture splice). An optional self-hosted Turbo sharing server URL can be configured instead, with `/health` monitoring; paired with `Auto fallback relay`, it fails over to the on-device ad swap when the server is unavailable or loses Turbo and returns to the primary once it recovers. The current route and status are visible in Ayufa Settings and by long-pressing the reload button.
- Includes 31 individually selectable patches covering Turbo playlist proxy, automatic fallback relay, display & client ad blocking, auto-claim channel points & Drops, 7TV emotes, chat restriction notices, deleted chat messages with optional red highlight, revealing the original text of censored messages, ignoring chat clears, chat timestamps, native player for live streams, background audio, hold-for-2x VOD playback speed, visible reload stream button, hiding share/clip/cast buttons, content classification notices, gift & Turbo promotions, Bits buttons, leaderboards, empty chat header band, the Home create (+) button, player tooltips, startup tab selection, exact counts, and update prompt blocking (distributed as APKM).
- New chat/UI toggles in Ayufa Settings: highlight deleted messages, reveal censored messages, hide the empty gray band above chat when the leaderboards header has no visible content, and hide the center '+' create button in the Home bottom navigation bar.
- By default, the chat room-state notice (unique chat, slow mode, followers-only, etc.) is shown when opening a stream with a tappable info icon for details and a longer display time, then smoothly slides down into the chat input bar.

**Yahoo! Transit (`8.5.8`)**
- Removes banner/native ads, full-screen overlay ads, and the LY linkage modal. Video ads are out of scope (distributed as split APKs).

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

## Patches

<!-- PATCHES_START -->
> **[v4.3.0](https://github.com/Ayufa/ayufa-patches/releases/tag/v4.3.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;128 patches total
<details>
<summary>📦 Twitch&nbsp;&nbsp;•&nbsp;&nbsp;31 patches</summary>
<br>

**Package name:** `tv.twitch.android.app`

**🎯 Supported versions:**

| 32.5.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [7TV emotes](#7tv-emotes) | Replaces 7TV global and channel emote names in live chat messages with inline emote images. |  |
| [Auto fallback relay](#auto-fallback-relay) | Adds the built-in on-device fallback relay and ad guard for the Turbo playlist proxy. When the primary proxy is unreachable or loses Turbo, live playlists are relayed automatically and playback returns to the primary once it recovers. If the primary playlist is about to serve an ad (ad marker or ad segment), playback switches to the alternate proxy path and the ad is swapped out on-device so it is never shown. |  |
| [Auto-claim Drops](#auto-claim-drops) | Automatically claims eligible Drops from channel notifications. |  |
| [Auto-claim channel points](#auto-claim-channel-points) | Automatically claims bonus channel point chests when they appear in chat. |  |
| [Ayufa Twitch settings](#ayufa-twitch-settings) | Adds a custom-designed Ayufa Settings screen to Twitch Settings with automatic multi-language support (10 languages), live Turbo playlist proxy status/health display, server URL configuration, and runtime toggles for all Twitch features. |  |
| [Background audio](#background-audio) | Changes the default background audio playback mode when leaving a stream (Always, Headphones/Speaker, or Never). |  |
| [Block display & tracker ads](#block-display-tracker-ads) | Blocks display, feed, audio, and tracker ad requests by wrapping native ad API services and filtering React Native ad/tracker hosts. |  |
| [Block update prompts](#block-update-prompts) | Hides optional and forced in-app update dialogs. |  |
| [Chat restriction notices](#chat-restriction-notices) | Shows a chat-native notice above the chat input with active channel restrictions (followers-only, subscribers-only, emote-only, unique chat, slow mode) and an info button with setting details. Twitch's native chat restriction labels are hidden because this notice replaces them. |  |
| [Chat timestamps](#chat-timestamps) | Displays the send time in front of each live chat message. |  |
| [Decline client-side ads](#decline-client-side-ads) | Declines native client-side ad eligibility requests so Twitch does not request or insert client-side video ads. |  |
| [Hide Bits buttons](#hide-bits-buttons) | Hides Bits purchase buttons ('Get Bits' / ビッツを購入) in the chat header, input bar, and Bits picker. |  |
| [Hide Cast button](#hide-cast-button) | Hides the Chromecast/Cast button on player screens. |  |
| [Hide Clip button](#hide-clip-button) | Hides the Clip button on live streams, VODs/clips, and vertical theatre. |  |
| [Hide Share button](#hide-share-button) | Hides the Share button in the player overlay, VOD/clip overlay, and vertical theatre. |  |
| [Hide content classification notices](#hide-content-classification-notices) | Hides content classification labels ('Intended for certain audiences') and mature content warnings. |  |
| [Hide empty chat header band](#hide-empty-chat-header-band) | Hides the empty gray band above chat that remains when the leaderboards header has no visible content (for example with pinned/paid comments, Drops, or hidden leaderboards). |  |
| [Hide gift & Turbo promotions](#hide-gift-turbo-promotions) | Hides Gift a Sub, Upgrade, and Turbo / Try Ad-Free upsells, Turbo signup prompts, and Turbo start dialogs on stream screens while keeping the Subscribe button visible. |  |
| [Hide home create button](#hide-home-create-button) | Hides the center '+' create button in Twitch's bottom navigation bar on the Home screen (and its tablet navigation rail equivalent). |  |
| [Hide leaderboards](#hide-leaderboards) | Hides Gift, Cheer, and Clip leaderboards above chat. |  |
| [Highlight deleted messages](#highlight-deleted-messages) | Adds a subtle red background highlight to moderated chat messages shown by the Show deleted messages patch. |  |
| [Hold for 2x speed](#hold-for-2x-speed) | Plays archived videos (VODs) and clips at 2x speed while holding a finger on the player, restoring the original speed on release. |  |
| [Ignore chat clears](#ignore-chat-clears) | Ignores whole-chat CLEARCHAT clear events so the visible chat history is kept instead of being wiped. |  |
| [Native player for live streams](#native-player-for-live-streams) | Routes live streams to Twitch's native Android player so native player controls, chat features, and the other Twitch patches work on live content. |  |
| [Reveal censored messages](#reveal-censored-messages) | Shows the original text of chat messages masked by Twitch's chat filters instead of asterisks. |  |
| [Show deleted messages](#show-deleted-messages) | Keeps moderated chat messages struck through instead of hiding them. |  |
| [Show exact counts](#show-exact-counts) | Displays full viewer and follower counts (e.g. 24,213) instead of abbreviated numbers (e.g. 24.2K). |  |
| [Show reload stream button](#show-reload-stream-button) | Adds a visible reload button beside the player's speaker (mute/unmute) button to refresh live streams and VODs with one tap. |  |
| [Startup tab](#startup-tab) | Lets you choose which screen opens when launching Twitch (Home, Browse, Following, or Activity) via patch options and in-app settings. | • Startup Tab |
| [Suppress player tooltips](#suppress-player-tooltips) | Suppresses Twitch's recurring player tap tooltips and onboarding bubbles (such as the chat mode/display customization hint). |  |
| [Turbo playlist proxy](#turbo-playlist-proxy) | Blocks live HLS ads on-device by default via the built-in relay. Uses a VideoAdBlockForTwitch v6.1-style multi-session ad swap at full quality and falls back to a 360p relay when needed. Optional /health-monitored Turbo proxy server support. Video segments stream directly from Twitch CDN. | • Turbo Proxy Server URL |

</details>

<details>
<summary>📦 Simeji&nbsp;&nbsp;•&nbsp;&nbsp;15 patches</summary>
<br>

**Package name:** `com.adamrocker.android.input.simeji`

**🎯 Supported versions:**

| 24.0.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AIアシスタントのアイコンを非表示](#ai) | キーボード右上に表示されるロボット（AIアシスタント）のアイコンと吹き出しメッセージを非表示にします。アイコンがあった一番上の帯も畳むので、空の帯は残りません。入力・変換には影響しません。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [MicroG で Google ログイン](#microg-google) | Google Play サービスの代わりに MicroG RE を使って、Google アカウントで Simeji にログインできるようにします。MicroG RE 8.0 以降がインストールされている必要があります。 |  |
| [VIPを偽装](#vip) | 端末内のVIP判定を有効化します。ツールバーのカスタマイズや自作きせかえのVIPパーツなど、端末内で完結する機能が使えるようになります。クラウドきせかえ・クラウド定型文・AIチャットなど、サーバー側で判定される特典は使えません。有効・無効はアプリ内設定（Ayufaパッチ設定）で切り替えます（初期値はオフです）。 |  |
| [VIP案内画面をブロック](#vip) | VIPの案内画面を開かないようにします。注意: この画面はアプリ内のサブスクリプション購入画面も兼ねているため、ブロック中はアプリ内から契約できなくなります。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [アプリ内設定画面を追加](#) | Simeji の設定タブの一覧に「Ayufaパッチ設定」の入口を追加します。各 Simeji パッチの有効・無効や VIP偽装を、再パッチなしでアプリ内から切り替えられるようになります。他の Simeji パッチを切り替えるには、このパッチの適用が必要です（未適用の場合は各パッチの初期値どおりに動作します）。 |  |
| [カーソル移動パッド用リソース](#) | 「コントロールパネルにカーソル移動を追加」がツールバー設定に項目を表示するために必要な文字列とアイコンを、アプリに追加します。このパッチ単体では何も変わりません。 |  |
| [コントロールパネルにカーソル移動を追加](#) | コントロールパネルのツールバーカスタマイズに「カーソル移動」の項目を追加します（iPhone版 Simeji のカーソルキーと同じ機能です）。ツールバー設定で配置すると、他の項目と同じように並び替えられます。置いた項目を押したまま左右にスライドすると、スライドした分だけテキストのカーソルが左右に動きます。日本語の変換中に使うと、方向キーと同じく文節の移動になります。 |  |
| [プッシュポップアップを無効化](#) | プッシュキャンペーンのポップアップダイアログを表示しなくします。通常の通知には影響しません。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [プロモーションを非表示](#) | 全画面のプロモーション画面（キャンペーンやアップセルのページ）を開かないようにします。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [ポイント入口を非表示](#) | ポイントストアやキャンペーンへの入口となる Simejiポイントの入口を非表示にします。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [レビュー依頼を無効化](#) | Google Play の評価依頼を無効化します。Simeji 独自のガイドダイアログと、Play のアプリ内レビューの両方が対象です。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [変換エンジンの署名検証を回避](#) | Simeji 22.6 以降のネイティブ変換エンジン（libbaiduime.so）が再署名ビルドで初期化を拒否し変換候補が出なくなる問題を回避します。Simeji 24.0.1 をパッチして使う場合はこのパッチを有効にしてください。 |  |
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

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

## FAQ

<details>
<summary>Can I apply these patches to other app versions?</summary>
<br>

No. Each patch is verified against the exact target version's bytecode.

</details>

<details>
<summary>Why does Google Sign-In fail on Simeji?</summary>
<br>

Re-signed APKs cannot pass Google Play services' package + certificate check. To use Google Sign-In, install MicroG RE 8.0 or later and enable 「MicroG で Google ログイン」 (on by default) when patching. Baidu account (ID/password) login works without it.

</details>

<details>
<summary>Does VIP spoofing unlock cloud skins or AI features?</summary>
<br>

No. Only on-device checks are affected; server-verified perks remain unavailable.

</details>

<details>
<summary>Do I need the official Morphe patches alongside these?</summary>
<br>

No. These patches work standalone.

</details>

## Bug Reports & Building

Please report bugs in [Issues](https://github.com/Ayufa/ayufa-patches/issues) with the **app name & version**, **release tag** (e.g. `v1.8.1`), **APK format** (single APK / XAPK), and **logs** if available.

To build locally (outputs `.mpp` to `patches/build/libs/`):

```bash
./gradlew :patches:buildAndroid
```

<sub>Development happens on `dev`; merging to `main` cuts a stable release ([docs/UPSTREAM.md](docs/UPSTREAM.md)).</sub>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

<p align="center">
  <sub>
    Based on <a href="https://github.com/MorpheApp/">Morphe</a> &amp; <a href="https://github.com/MorpheApp/morphe-patches-template">morphe-patches-template</a>
    &nbsp;·&nbsp; <a href="LICENSE">GPL-3.0</a> (<a href="NOTICE">NOTICE</a>)
    &nbsp;·&nbsp; <a href="https://github.com/sponsors/Ayufa">GitHub Sponsors</a>
  </sub>
</p>
