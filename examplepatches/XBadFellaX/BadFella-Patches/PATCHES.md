# Patches

[← Back to README](README.md)

> **[v3.2.1](https://github.com/XBadFellaX/BadFella-Patches/releases/tag/v3.2.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**69 patches** across **11 apps**

These tables describe the stable release linked above. For the exact compatibility of any selected bundle, including development previews, open its tag's source tree from [Releases](https://github.com/XBadFellaX/BadFella-Patches/releases) and use that tag's `patches-list.json`. Check the app version and, where declared, the version code for your ABI.

## Brams Keyboard (`com.adrienmaciel.bramskeyboard`)

**Play Store:** [`com.adrienmaciel.bramskeyboard`](https://play.google.com/store/apps/details?id=com.adrienmaciel.bramskeyboard)

**Supported versions:** Any

| Patch | Description | Options |
|---|---|---|
| **Brams Keyboard GmsCore support** | Routes Google sign-in and Firebase Auth through Morphe MicroG (or legacy microG RE) instead of Google Play services. Requires MicroG installed. | • GmsCore vendor namespace |
| **Brams Keyboard Pro and points** | Unlocks local Brams Pass / Brams Pass One (Pro) features and max Brams Points, and neutralizes PairIP license checks. Server-side Firebase wallet/sync remains server-controlled. |  |

## Browser (`com.internet.tvbrowser`)

**Play Store:** [`com.internet.tvbrowser`](https://play.google.com/store/apps/details?id=com.internet.tvbrowser)

**Supported versions:** Any

| Patch | Description | Options |
|---|---|---|
| **Browser TV disable tracking** | Disables first-party usage uploads, Firebase Analytics, and Crashlytics reporting while keeping core browser services. |  |
| **Browser TV local premium** | Enables the local premium state on startup and billing refresh. Does not grant remote subscriptions or VPN access. |  |
| **Browser TV remove ads** | Disables custom-ad requests, home-banner loading and Whale video-ad eligibility. Reviewed on 2.18.3 build 523. Website ads are controlled by the browser's own ad blocker. |  |

## Emby (`com.mb.android`)

**Play Store:** [`com.mb.android`](https://play.google.com/store/apps/details?id=com.mb.android)

**Supported versions:** Any

| Patch | Description | Options |
|---|---|---|
| **Emby client unlock** | Enables local in-app feature gates using Kirlif's observed approach. Does not grant server Premiere entitlements. |  |
| **Emby remove Firebase and DataTransport** | Removes Firebase/DataTransport SDK classes and manifest components. Disables Firebase push messaging; keeps Cast and billing libraries. |  |

## LinkedIn (`com.linkedin.android`)

**Play Store:** [`com.linkedin.android`](https://play.google.com/store/apps/details?id=com.linkedin.android)

**Supported versions:**

| 4.1.1284 | 4.1.1287 | 4.1.1288 |
| :---: | :---: | :---: |
| Version 4.1.1284 beta, build 219200. | Version 4.1.1287, build 219500. | Version 4.1.1288, build 219600. |

| Patch | Description | Options |
|---|---|---|
| **Always show navigation bar** | Adds an option in BadFella Patches to keep the navigation bar on screen while you scroll. |  |
| **Anonymous profile viewing** | Adds an option (on by default, experimental) to visit profiles without being listed in "Who viewed your profile": the analytics events of profile pages are not sent. |  |
| **Block tracking** | Stops most LinkedIn analytics events, video analytics, ad conversion and measurement tracking, performance counters and the advertising ID from being sent. |  |
| **Copy post text** | Long pressing a post's text copies all of it, including the part behind "...more". |  |
| **Copy text** | Long press a post, comment or any other text to select and copy it in place, like on Reddit. |  |
| **Customize navigation bar** | Hides selected bottom navigation tabs (My Network, Post, Notifications, Jobs, Video, News). Restart LinkedIn after changing. | • Hide My Network<br>• Hide Post<br>• Hide Notifications<br>• Hide Jobs<br>• Hide Video<br>• Hide News |
| **Dark app icon** | Black launcher icon with the white "in", instead of LinkedIn's blue. Chosen when patching: a launcher icon cannot switch with dark mode on its own. |  |
| **Disable double-tap like** | Stops double tapping a post or photo from liking it. |  |
| **Disable screenshot share sheet** | Stops LinkedIn from opening its share sheet when you take a screenshot of a post. |  |
| **Download media** | Adds a download button to the full screen photo, video and document viewer. Documents (PDFs and carousels) are saved as one PDF. |  |
| **Expand posts** | Adds an option (off by default, turned on in BadFella Patches) to show posts expanded by default. Tapping the text collapses them. |  |
| **Feed filters** | Adds optional feed filters (focus mode, celebrations, job cards, reposts, games, recommended posts, and more) in BadFella Patches. |  |
| **Glass navigation bar** | Draws the navigation bar as a floating, translucent capsule with a spring selection pill and no press ripple. |  |
| **GmsCore support** | Routes Google sign-in and push notifications through Morphe MicroG (or legacy microG RE) instead of Google Play services. Requires MicroG installed. | • GmsCore vendor namespace |
| **Hide ads** | Removes promoted, boosted and sponsored posts from the feed. |  |
| **Hide bottom tabs** | Adds switches to take My Network and Jobs out of the bottom bar. |  |
| **Hide Premium upsells** | Removes Premium and AI upsell cards and banners, including on profiles and the Me panel. |  |
| **Hide promoted jobs** | Removes promoted job listings from the Jobs tab and job search. |  |
| **Hide suggested posts** | Removes "Suggested" posts from outside your network from the feed. |  |
| **Hide top bar buttons** | Lets you hide Post and Messaging in the Home top bar. |  |
| **Icon-only post actions** | Adds a switch in BadFella Patches to show the Like, Comment, Repost and Send buttons under posts without their labels. |  |
| **Install next to LinkedIn** | Installs a second LinkedIn alongside the original with separate data and sign-in. Pick its package and app name in options. | • Package name<br>• App name |
| **Keep feed on reopen** | Keeps your place in the feed when you come back to LinkedIn, instead of reloading it. Off by default. Pull down or tap the "New posts" button to load new posts. |  |
| **Material icons in the bottom bar** | Replaces LinkedIn's Home, My Network, Notifications, Jobs and Video tab icons with Material icons (filled when selected, outlined otherwise). Chosen when patching. | • Material icons |
| **Material You** | Applies wallpaper colors (Android 12+) or a custom accent color (Android 10+) and Material 3 surfaces instead of LinkedIn's default theme. |  |
| **Messaging** | Hides sponsored messages, and adds an optional ghost mode that does not send typing indicators or read status. |  |
| **More tab** | Lets you hide items of the More tab (Puzzle games, Groups, Events, Newsletters), or list them at the bottom of the profile menu. |  |
| **Navigation bar** | Reorders tabs with Home first and lets you hide tabs, labels and badges. |  |
| **Open links directly** | Opens external links without LinkedIn's safety/go warning page. |  |
| **Pitch black** | Replaces dark mode's gray backgrounds with pure black across the app when system dark mode is active. |  |
| **Post menu items** | Adds Copy text, Download photos and videos, and Save document as PDF to the ⋯ menu of posts, each with its own icon. |  |
| **Remove gaps and dividers** | Removes the gray gaps between posts and the dividers between list items, so the feed and lists are one flat surface. |  |
| **Sanitize share links** | Removes tracking parameters from LinkedIn links when they are copied or shared. |  |
| **Swipe between feeds** | Swipe left and right on the home feed to switch between For you and Network, like on X. |  |
| **Swipe between tabs** | Swipe sideways to go to the next or previous tab of the navigation bar. |  |
| **Tap to hide in viewers** | Tap a video or document in full screen to hide the caption and buttons, like photos. |  |
| **Video tab** | Shows playback time and can advance to the next video when playback ends. |  |

## Remote for Android TV (`tech.simha.androidtvremote`)

**Play Store:** [`tech.simha.androidtvremote`](https://play.google.com/store/apps/details?id=tech.simha.androidtvremote)

**Supported versions:**

| 6.1.0 |
| :---: |
| Version 6.1.0, build 45. |

| Patch | Description | Options |
|---|---|---|
| **Disable remote page swipes** | Disables swiping between the D-pad or touchpad and number pad. Keeps the switch button and setup page swipes. Requires Remote ATV ad-free. Supports version 6.1.0, build 45. |  |
| **Increase D-pad hold tolerance** | Keeps a held D-pad arrow pressed while your finger moves. Requires Disable remote page swipes and Remote ATV ad-free. |  |
| **Remote ATV ad-free** | Disables advertising, restores startup and replaces premium activation with a local ad-free status. Removes the home banner and its spacing. Does not create a server subscription. |  |

## Tickbase (`app.tickbase.mobile`)

**Play Store:** [`app.tickbase.mobile`](https://play.google.com/store/apps/details?id=app.tickbase.mobile)

**Supported versions:**

| 1.6.3 |
| :---: |
| Version 1.6.3, build 69. |

| Patch | Description | Options |
|---|---|---|
| **Restore notifications** | Restores Firebase installation certificate metadata and PackageManager signature spoofing on re-signed Tickbase builds so push notifications keep working. |  |
| **Tickbase GmsCore support** | Routes push notifications through Morphe MicroG (or legacy microG RE) instead of Google Play services. Requires MicroG installed. Google sign-in opens in the browser and works without this patch. Includes Restore notifications. | • GmsCore vendor namespace |
| **Tickbase Premium** | Enables client-side Premium features and limits, bypasses PairIP license checks, and disables Expo OTA updates. Server-side attachments, shared list creation, and email-to-task remain unchanged. |  |
| **Unlock all achievements** | Shows every badge as earned and adds one billion XP, which reaches the top level (99). On this device only. Includes Tickbase Premium. |  |

## TickTick (`com.ticktick.task`)

**Play Store:** [`com.ticktick.task`](https://play.google.com/store/apps/details?id=com.ticktick.task)

**Supported versions:**

| 8.3.1.1 | 8.3.2.0 | 8.3.3.1 |
| :---: | :---: | :---: |
| Version 8.3.1.1, build 8311. | Version 8.3.2.0, build 8320. | Version 8.3.3.1, build 8331. |

| Patch | Description | Options |
|---|---|---|
| **Disable analytics collection** | Disables declared analytics and crash collection and removes advertising permissions. Keeps Firebase Messaging and location permissions. Does not guarantee zero tracking. |  |
| **GmsCore support** | Routes Google sign-in, Google Calendar integration and push notifications through Morphe MicroG (or legacy microG RE) instead of Google Play services. Requires MicroG installed. | • GmsCore vendor namespace |
| **Restore notifications** | Restores Firebase certificate metadata on re-signed apps, with an Android 17 compatible token setup. Push delivery still requires device testing. |  |
| **Restore reminder alarms** | Restores task/reminder alarm scheduling on re-signed apps. |  |
| **TickTick Premium** | Enables client-side premium features and limits. Does not grant server-side AI access or a subscription. |  |

## Torrent Search Revolution V2 (`torrent.search.revolutionv2`)

**Play Store:** [`torrent.search.revolutionv2`](https://play.google.com/store/apps/details?id=torrent.search.revolutionv2)

**Supported versions:** Any

| Patch | Description | Options |
|---|---|---|
| **Torrent Search Revolution local Pro** | Enables local Pro and ad-free features, including search, ads, and Pro settings. Does not grant a Pro Key subscription. |  |

## Ultimea (`com.dynanic.ultimea`)

**Play Store:** [`com.dynanic.ultimea`](https://play.google.com/store/apps/details?id=com.dynanic.ultimea)

**Supported versions:**

| 1.4.5 |
| :---: |

| Patch | Description | Options |
|---|---|---|
| **Accent color** | Changes accent colors with a chosen color or Material You. |  |
| **Disable tracking** | Disables Firebase Analytics, Crashlytics, Logan and usage event uploads. |  |
| **Remove distractions** | Removes community, message and support entries. |  |
| **Remove popups** | Removes promotional and rating popups. |  |
| **Ultimea Black Mode** | Ports hxreborn's dark theme in fixed AMOLED mode, with light text, controls and artwork. ARM64 only. |  |
| **Ultimea Hide Explorer Tab** | Ports hxreborn's community navigation removal, including tab bodies, callbacks and controller indexes. ARM64 only. |  |

## Wanderlog (`com.wanderlog.android`)

**Play Store:** [`com.wanderlog.android`](https://play.google.com/store/apps/details?id=com.wanderlog.android)

**Supported versions:**

| 2.230 | 2.232 | 2.233 |
| :---: | :---: | :---: |
| Version 2.230, build 2026112404 (universal). | Version 2.232, build 2026121100 (universal). | Version 2.233, build 2026122308 (universal). |

| Patch | Description | Options |
|---|---|---|
| **Wanderlog Pro features** | Enables local Pro checks, removes paywalls, follows device dark mode, and disables Expo OTA updates. Server AI, downloads, and flight tracking remain unavailable. |  |

## Wispr Flow (`com.wispr.flowapp`)

**Play Store:** [`com.wispr.flowapp`](https://play.google.com/store/apps/details?id=com.wispr.flowapp)

**Supported versions:**

| 2.9.0 | 2.9.1 |
| :---: | :---: |

| Patch | Description | Options |
|---|---|---|
| **Dark mode** | Enables dark theme and replaces hard-coded light surfaces and text colors with a dark palette. |  |
| **Play Store install source** | Reports the app as installed from the Play Store, so the bundled Play licensing check accepts a re-signed build. |  |
| **Unlimited words** | Removes the free-plan weekly word limit, so dictation keeps working past the quota. |  |
| **Unlock Pro status** | Makes Wispr Flow report an active Pro subscription. |  |
| **Voice input method** | Registers Wispr Flow as a system Voice Input method, so it appears in Settings → Voice input. Selecting it makes the dictation bubble appear when a keyboard mic is pressed. |  |
