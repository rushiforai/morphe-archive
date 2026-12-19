<div align="center">

# Twitch Proxy Patches

**Split-tunnel proxy & UI cleanup patch bundle for Twitch Android**

Dedicated to TTV LOL-style HTTPS/HTTP/SOCKS split-tunnel routing, AMOLED Black, 7TV/BTTV/FFZ emotes, chat tools, privacy, and Home/player/profile cleanup for [Morphe](https://morphe.software/).

<p>
  <a href="https://github.com/Dabrogost/Twitch-Proxy-Patches/releases/latest"><img src="https://img.shields.io/github/v/release/Dabrogost/Twitch-Proxy-Patches?style=flat-square&label=Release&color=9146FF&labelColor=18181b" alt="Release" /></a>
  <img src="https://img.shields.io/badge/Twitch-32.4.0-772CE8?style=flat-square&labelColor=18181b" alt="Twitch 32.4.0" />
  <img src="https://img.shields.io/badge/Morphe-30%20Patches-3b3f46?style=flat-square&labelColor=18181b" alt="30 Patches" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0--or--later-22c55e?style=flat-square&labelColor=18181b" alt="License GPL-3.0-or-later" /></a>
</p>

<p>
  <a href="#included-patches">Included Patches</a> ·
  <a href="#installation">Installation</a> ·
  <a href="#patch-options">Patch Options</a> ·
  <a href="#build-from-source">Build from Source</a> ·
  <a href="#limitations">Limitations</a> ·
  <a href="#disclaimer">Disclaimer</a>
</p>

</div>

---

**Supported package:** `tv.twitch.android.app`  
**Suggested APK:** Twitch 32.4.0 (`3204006`) — also compatible with Twitch 32.3.0 (`3203006`) and 32.1.0 (`3201006`).

## Included patches

### Proxy & Theme
- **Twitch Proxy** — Adds **Twitch Settings → Proxy**, routes Twitch playback-token, ad-edge/geo decision, and HLS playlist requests through a user-provided HTTPS, HTTP, SOCKS5/SOCKS5h, or SOCKS4/SOCKS4a proxy while keeping normal authenticated GQL, chat WebSockets, and video CDN segments direct, strips OAuth from playback-token requests, and encrypts saved credentials with Android Keystore.
- **Fix stream options when proxied** — Hides the false "You're logged out!" prompt and unplayable logged-in-only resolutions in the stream options menu when the Twitch proxy is active.
- **Show proxy status on player overlay** — Displays a passive proxy connection status pill on the player controls overlay using real proxied playback traffic with zero extra pings or requests.
- **Twitch AMOLED Black** — Replaces Twitch's dark gray base and elevated surfaces (native + React Native) with pure `#000000`.

### Chat & Emotes
- **Third-party emotes** — Adds 7TV, BetterTTV (BTTV), and FrankerFaceZ (FFZ) emotes in chat with animated GIF playback, zero-width overlay compositing, Emote Picker tabs, `:emote` autocomplete, native Emote Card tap-to-preview with accurate provider/channel labels, memory/disk image caching, and **Twitch Settings → Third-Party Emotes** controls.
- **Show deleted messages** — Keeps chat messages deleted by moderators or timeouts visible with selectable styling (**Mod**, **Strikethrough**, or **Grey**), configurable live in **Settings → Chat Features**.
- **Chat timestamps** — Enables Twitch's native chat message timestamps (respecting your device's 12h/24h clock) in live chat and chat history.
- **Mention highlighting** — Highlights chat messages that mention your username or reply to you using a customizable highlight color, configurable live in **Settings → Chat Features**.
- **Auto-claim Channel Points** — Automatically claims Channel Points bonus chests in live chat, fullscreen, and background playback (toggleable live in **Settings → Chat Features**).

### Home & Navigation
- **Hide banners** — Hides non-video banner elements from feeds and streams.
- **Hide Stories** — Hides the Stories shelf on Home/Following and disables Stories avatar rings.
- **Hide Recaps** — Hides the Recaps section from the Home screen.
- **Hide Go Ad-Free popup** — Prevents Twitch's Go Ad-Free / Turbo startup upsell dialog from appearing.
- **Hide Go Ad-Free / Turbo in Following** — Hides the Go Ad-Free / Turbo upsell button from the Following feed.
- **Hide Continue Watching** — Hides the Continue Watching section from the Following feed.
- **Hide Offline Channels** — Hides Offline Channels from the Following feed and Following drawer.

### Appearance & Cleanup
- **Hide Subscribe / Gift Sub / Bits controls above chat** — Hides Subscribe, Gift a Sub, Upgrade Sub, and Bits buttons above chat, collapses the empty portrait bar so chat extends all the way up to the video, and keeps Follow and Notification controls when tapping the stream.
- **Hide Bits button** — Hides the Bits / Cheer button from portrait and landscape chat input bars.
- **Hide gift leaderboard** — Hides the Gift Subs and Bits leaderboard above chat.
- **Hide Hype Train in chat** — Hides Hype Train banners, overlays, and reward callouts in chat.
- **Hide subscription and promotion banners** — Hides subscription, promotional, social gift sub, and post-ad Turbo upsell banners.
- **Hide Twitch Turbo in Settings** — Hides the Twitch Turbo entry and Go Ad-Free badge from the Settings page.
- **Hide Try Ad-Free in Profile** — Hides the Try Ad-Free / Go Ad-Free Twitch Turbo banner from the Profile page.
- **Disable supported link disclaimer** — Opens external links directly without showing Twitch's external-link disclaimer dialog.

### Player Controls
- **Hide Create Clip button** — Hides the Create Clip button from live and VOD player overlays.
- **Hide Cast button** — Hides the Cast button from live and VOD player overlays.
- **Hide Live Share button** — Hides the Share button from the live player overlay.
- **Hide stream extensions** — Hides Twitch stream extensions with individual toggles for extension icons, panels, and video overlays.

### Privacy
- **Disable Comscore measurement** — Disables the Comscore audience and streaming analytics SDK and blocks Comscore measurement network beacons.
- **Disable Bugsnag / crash reporting** — Disables crash and telemetry reporting SDKs (Sentry, Firebase Crashlytics, Crashlytics NDK, and Bugsnag if present) and blocks crash-report network uploads.

The proxy is off until configured and enabled. It supports `https://`, `http://`, `socks5://`, `socks5h://`, `socks4a://`, and `socks4://` proxies (with authentication and remote DNS for SOCKS5/SOCKS5h and SOCKS4a).

## Installation

### Add to Morphe Manager

[**Add Twitch Proxy Patches to Morphe Manager (one-click install)**](https://morphe.software/add-source?github=Dabrogost/Twitch-Proxy-Patches)

Or copy this source URL into **Morphe Manager → Sources → + → Remote**:

```text
https://github.com/Dabrogost/Twitch-Proxy-Patches
```

### Apply the patch

1. Obtain an unmodified Twitch APKM matching the supported package and version.
2. Add the source above in Morphe Manager (or download a `.mpp` bundle from GitHub Releases / build from source below).
3. In Morphe tooling, select your desired patches and apply them to the APKM to build the patched app.
4. Install the patched app, open **Settings → Proxy**, select your protocol and enter your proxy details (or paste a full proxy URL), and use **Test** before saving.

This repository provides patch source and `.mpp` bundles. It does not distribute a patched Twitch APK. Run **Publish Twitch Proxy Patches** from GitHub Actions to build a versioned release and update Morphe's source metadata.

### Patch options

**Twitch Proxy**
- **Default proxy URL (`proxy-url`)** — Optional `https://`, `http://`, `socks5://`, `socks5h://`, `socks4a://`, or `socks4://` URL used to prefill the Proxy page. Leave credentials out of this build-time option; configure them on the Proxy page, where the saved password is encrypted with Android Keystore.
- **Enable proxy by default (`enabled-by-default`)** — Starts the proxy enabled when a valid default URL is supplied. Otherwise, configure and enable it in Twitch Settings.

**Show proxy status on player overlay**
- **Show badge when proxy is disabled (`show-when-disabled`, default: `true`)** — Displays a muted `Proxy Off` pill on the player overlay when the Twitch proxy is disabled in Settings.

**Show deleted messages**
- **Default deleted-message style (`deleted-message-style`, default: `mod`)** — Sets the default deleted-message style (`mod`, `strikethrough`, or `grey`); also switchable live in **Settings → Chat Features**.

**Mention highlighting**
- **Default mention highlight color (`mention-highlight-color`, default: `#9146FF`)** — Sets the default hex highlight color (`#RRGGBB` or `#AARRGGBB`); also customizable live in **Settings → Chat Features**.

**Hide stream extensions**
- **Hide extension icons (`hide-icons`, default: `true`)** — Hides extension icon buttons in chat and leaderboard headers.
- **Hide extension panels (`hide-panels`, default: `true`)** — Hides extension panels in the theatre pager and vertical theatre.
- **Hide video overlay extensions (`hide-video-overlays`, default: `true`)** — Hides video overlay and component extensions rendered over the stream player.

## Build from source

Requirements:

- JDK 17
- Android SDK platform 36
- Android SDK build-tools 36.0.0

Linux or macOS:

```sh
./gradlew :patches:buildAndroid
```

Windows:

```powershell
.\gradlew.bat :patches:buildAndroid
```

## Limitations

- Twitch Android 32.4.0 (`3204006`), 32.3.0 (`3203006`), and 32.1.0 (`3201006`) are currently supported. A Twitch app update may require new patch compatibility work.
- Only the listed playback-token, ad-edge/geo decision, and playlist hosts use the proxy. Normal authenticated GQL, chat WebSockets, and video CDN segments remain direct.
- HTTP/HTTPS proxies must support HTTP `CONNECT` tunneling to Twitch's playback and playlist hosts; SOCKS proxies must support TCP `CONNECT`.

Report issues in [GitHub Issues](https://github.com/Dabrogost/Twitch-Proxy-Patches/issues).

## Disclaimer

- **No affiliation:** This project is independently developed and maintained. It is **not** affiliated with, associated with, authorized, endorsed by, or in any way officially connected with Twitch Interactive, Inc., Amazon.com, Inc., Morphe, 7TV, BetterTTV (BTTV), or FrankerFaceZ (FFZ). All product names, trademarks, and registered trademarks are the property of their respective owners.
- **No APK distribution:** This repository distributes patch source code and `.mpp` patch bundles only. It does not host, mirror, or distribute modified or unmodified Twitch APK/APKM files; you must obtain the original app package yourself.
- **Third-party proxies & emote services:** No proxy servers are provided, operated, or endorsed by this project. You are solely responsible for selecting and trusting any proxy server you configure. When **Third-party emotes** is enabled, the app connects directly to the public 7TV, BTTV, and FFZ APIs/CDNs to fetch emote metadata and images.
- **Use at your own risk:** Patching third-party applications or routing traffic through proxies may violate Twitch's Terms of Service and could result in unexpected behavior or account restrictions. This software is provided **"as is"** for personal and educational use, without warranty of any kind—use it at your own risk.

## License

This project contains patches and tooling for the [Morphe](https://github.com/MorpheApp) ecosystem, licensed under the **GNU General Public License v3.0 or later**. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
