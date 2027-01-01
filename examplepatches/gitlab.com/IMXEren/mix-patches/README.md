# 👋🧩 Mix Patches

## ❓ About

Custom patches using Morphe. 'Mix' originates from Morphe + IMXEren (also, mixed patches).

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v2.1.0](https://gitlab.com/IMXEren/mix-patches/-/releases/v2.1.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;68 patches total
<details open>
<summary>📦 Sync for Reddit&nbsp;&nbsp;•&nbsp;&nbsp;56 patches</summary>
<br>

**🎯 Supported versions:**

| v23.06.30-13:39 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Add Best post sort](#add-best-post-sort) | Adds Best to the default post sort and subreddit sort menus. |  |
| [Add Reddit chat](#add-reddit-chat) | Adds Reddit chat to the Inbox. |  |
| [Add archive links to post menu](#add-archive-links-to-post-menu) |  |  |
| [Animated profile pictures](#animated-profile-pictures) | Plays animated profile pictures and animated PNGs in the image viewer. |  |
| [Choose video quality](#choose-video-quality) | Replaces the viewer's HD button on Reddit videos with a choice of the video's renditions. |  |
| [Clone Sync for Reddit](#clone-sync-for-reddit) | Changes the app package name to allow installing Sync alongside the original. By default ".morphe" is appended to the package name. |  |
| [Custom fonts](#custom-fonts) | Adds fonts picked from files, variable fonts included, to Sync's typeface choices. |  |
| [Diagnostics](#diagnostics) | Adds shareable diagnostic reports and optional detailed tracing. |  |
| [Disable Sync for Lemmy bottom sheet](#disable-sync-for-lemmy-bottom-sheet) | Disables the bottom sheet at the startup that asks you to signup to "Sync for Lemmy". |  |
| [Disable ads](#disable-ads) |  |  |
| [Enable predictive back gesture](#enable-predictive-back-gesture) | Use Android's predictive back navigation. |  |
| [Fix /api/info endpoint](#fix-api-info-endpoint) | Emulates /api/info.json post lookups via /comments/<id>.json, indirectly fixing Reddit gallery loading. |  |
| [Fix /s/ links](#fix-s-links) |  |  |
| [Fix GIF decoding](#fix-gif-decoding) | Opens GIFs with a stray byte between frames, which the image viewer fails to load. |  |
| [Fix Glide decode fallback](#fix-glide-decode-fallback) | Lets Glide report a missing decoder and try another image source. |  |
| [Fix Image Post Selftext](#fix-image-post-selftext) | Fixes selftext in image posts to properly render Markdown. |  |
| [Fix OAuth rate-limit date parsing](#fix-oauth-rate-limit-date-parsing) | Reads Reddit's rate-limit response dates on devices using non-English locales. |  |
| [Fix Other discussions](#fix-other-discussions) | Uses Reddit search for Other discussions and applies the selected sort. |  |
| [Fix Reddit Video Links](#fix-reddit-video-links) | Fixes reddit video links (reddit.com/link/.../video) so they open in the native video player. |  |
| [Fix Redgifs API](#fix-redgifs-api) |  |  |
| [Fix Restore comment](#fix-restore-comment) | Fixes the "Restore Comment" feature (requires Sync Ultra) by fetching from an alternative API. Also includes UI changes to make this feature more accessible. |  |
| [Fix comment submission status](#fix-comment-submission-status) | Distinguishes posted comments from rejected or unconfirmed submissions to avoid duplicate posts. |  |
| [Fix image link detection](#fix-image-link-detection) | Opens WebP images and image links with a query string in the image viewer instead of the browser. |  |
| [Fix imgur links](#fix-imgur-links) | Fixes imgur.com/a/ links to properly display in the image viewer. |  |
| [Fix inline images](#fix-inline-images) | Fixes images in text posts showing as plain links instead of rendering inline. Also adds captions below the images where applicable. |  |
| [Fix install source lookup](#fix-install-source-lookup) | Avoids the startup and Sync Ultra settings crash on Android 10 and older, where the install-source check needs Android 11. |  |
| [Fix post thumbnails](#fix-post-thumbnails) | Fixes loading post thumbnails by correcting their URLs. |  |
| [Fix profile links](#fix-profile-links) | Opens usernames ending with a hyphen in Sync, and stops deleted authors from opening the browser. |  |
| [Fix r/random](#fix-r-random) | Restores random subreddit functionality by fetching from an alternative API. |  |
| [Fix random crash](#fix-random-crash) | Fixes an occasional crash while browsing Reddit. |  |
| [Fix redirected threads](#fix-redirected-threads) | Opens threads in subreddits whose thread links the API redirects to a subreddit search. |  |
| [Fix saved post sort](#fix-saved-post-sort) | Corrects how Sync reads saved default and per-feed post sorts. |  |
| [Fix subreddit About and Wiki](#fix-subreddit-about-and-wiki) | Fills empty About and Wiki pages from the subreddit's sidebar widgets and wiki pages. |  |
| [Fix text-to-speech memory leak](#fix-text-to-speech-memory-leak) | Fixes text-to-speech keeping closed threads in memory. |  |
| [Fix toolbar menu crash](#fix-toolbar-menu-crash) | Fixes the crash when opening the sort and More actions menus from the toolbar. |  |
| [Fix video downloads](#fix-video-downloads) | Fixes a bug in Sync's MPD parser resulting in only the audio-track being saved. |  |
| [Fix webpage previews](#fix-webpage-previews) | Recovers broken webpage preview images from their own Open Graph metadata. |  |
| [Hacker News Feed](#hacker-news-feed) | Integrates Hacker News (news.ycombinator.com) into Reddit Sync as a custom feed. |  |
| [Keyword filter matching](#keyword-filter-matching) | Adds whole-word, regex and loose matching to keyword filters, with per-filter toggles and bulk editing. |  |
| [Modify login WebView](#modify-login-webview) | Modify the WebView used for logging into Reddit to prevent login issues. |  |
| [Open Redgifs links in WebView on failure](#open-redgifs-links-in-webview-on-failure) | Falls back to Sync's in-app WebView when native Redgifs playback fails. |  |
| [Preload subreddit posts](#preload-subreddit-posts) | Opens subreddits faster by loading their posts and details at the same time. |  |
| [Restore deleted content](#restore-deleted-content) | Restores removed posts, comments and banned-subreddit listings from Arctic Shift, with Wayback fallback for unavailable media. |  |
| [Show linked images inline](#show-linked-images-inline) | Shows direct Reddit images and Giphy GIFs inline in posts and comments. |  |
| [Show linked videos inline](#show-linked-videos-inline) | Shows Reddit videos embedded in post text and comments inline. |  |
| [Show loading placeholders](#show-loading-placeholders) | Shows the outlines of posts, comments and messages while they load, instead of a spinner. |  |
| [Show subreddit highlights](#show-subreddit-highlights) | Shows a subreddit's community highlights in a row above its posts, as on the website. |  |
| [Show subreddit restrictions](#show-subreddit-restrictions) | Explains why a banned or country-restricted subreddit has no posts, instead of showing an error code. |  |
| [Show subreddit weekly stats](#show-subreddit-weekly-stats) | Shows weekly visitors and contributions in place of the online count Reddit no longer returns. |  |
| [Spoof client](#spoof-client) | Restores functionality of the app by using custom client ID. Configure the client in Morphe Settings. | • Default client ID<br>• Default redirect URI<br>• Default User-Agent |
| [Translation](#translation) | Translates posts and comments into any language without Sync Ultra, with optional auto-translate. |  |
| [Unhide profile feed](#unhide-profile-feed) | Shows a profile's hidden and removed posts and comments from Arctic Shift. |  |
| [Unlock Sync Ultra](#unlock-sync-ultra) | Unlocks Sync Ultra Lifetime. |  |
| [Use /user/ endpoint](#use-user-endpoint) | Replaces the deprecated endpoint for viewing user profiles /u with /user, that used to fix a bug. |  |
| [Use Reddit media uploads](#use-reddit-media-uploads) | Uploads images, galleries and videos to Reddit instead of the anonymous Imgur upload. Video comments need a web session. |  |
| [Use Reddit web session](#use-reddit-web-session) | Keeps a Reddit website session per account for features the app's API access cannot reach, and retries requests Reddit blocks through it. |  |

</details>

<details open>
<summary>📦 RailOne&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 2.1.79 | 2.1.86 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass developer options](#bypass-developer-options) | Hides developer options, USB and wireless debugging, and mock location from RailOne's checks. |  |
| [Bypass mandatory update](#bypass-mandatory-update) | Skips mandatory updates and ignores certificate pin mismatches. The server may detect the spoofed version and ban your account. |  |
| [Bypass signature check](#bypass-signature-check) | Bypasses app anti-tampering protection so to work when signed by a different signature. |  |
| [Disable native kill checks](#disable-native-kill-checks) | Disables native data-wipe, anti-Frida, and crash routines in RailOne. |  |
| [Spoof UTS geofence location](#spoof-uts-geofence-location) | Shifts the location sent to UTS about 150–170 metres north and east and reports it as a normal GPS fix to avoid station and track booking restrictions. |  |

</details>

<details open>
<summary>📦 iPay Sri Lanka&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 4.17.2 | 4.17.0 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass device integrity checks](#bypass-device-integrity-checks) | Bypasses startup validation: client-side licensing and Developer Option / USB / Wireless debugging state checks. |  |

</details>

<details open>
<summary>📦 Trakt&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock pro](#unlock-pro) | Remove ads, add VIP badge and allow to view 'Your Month in Review'. |  |

</details>

<details open>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Clone app](#clone-app) | Changes the app package name to allow installing the same app multiple times. By default ".morphe" is appended to the package name. Each cloned install must use a unique package name. Cloning does not work with all apps and using this patch may cause app crashes or other unexpected behavior. | • Package name<br>• Update permissions<br>• Update providers |
| [Disable Pairip license check](#disable-pairip-license-check) | Disables Play Integrity API (pairip) client-side license check. This patch does not bypass Play Integrity attestation or pairipcore virtualization. |  |
| [Disable Play Store updates](#disable-play-store-updates) | Disables Play Store updates by setting the version code to the maximum allowed. This patch may cause unexpected issues with some apps and does not work if the app is installed by root mounting |  |
| [Spoof Firebase certificate hash](#spoof-firebase-certificate-hash) | Spoofs the app's package certificate hash used by Firebase Installations so that push notifications, remote config, and other Firebase services continue to work as expected. | • Certificate hash |
| [Spoof signature verification](#spoof-signature-verification) | Spoofs the signature verification when the app starts up. It is recommended to use the unmodified app to work properly. | • Package name<br>• Base64-encoded signature |

</details>

<!-- PATCHES_END -->

#### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?gitlab=IMXEren/mix-patches

Or manually add this repository url as a patch source in Morphe: https://gitlab.com/IMXEren/mix-patches

### 📙 Contributing

Thank you for considering contributing to Mix Patches.

### 🛠️ Building

Follow the [Morphe build guide](https://github.com/MorpheApp/morphe-documentation) to build Mix Patches. All build dependencies are public, so you don't need a GitHub token to build locally or run merge request checks from a fork.

## 📜 License

Mix Patches are licensed under the [GNU General Public License v3.0](LICENSE)
