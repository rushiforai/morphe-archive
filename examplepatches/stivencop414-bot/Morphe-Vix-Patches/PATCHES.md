# Patches

> Generated from `patches-list.json` — **v0.40.2** (`main`) · **140 patches** across **7 apps** · back to [README](README.md)

---

## Ditu (com.caracol.streaming)

**Supported versions:** `2.8.1`

| Patch | Details |
|---|---|
| **Block app Firebase custom events** | Stops the app's Firebase custom-event logging call. Other Firebase collection and other analytics SDKs may remain active. |
| **Block client-side VOD ads** | Keeps the original VOD media item instead of attaching the client-side ad configuration. Does not remove stitched server-side ads. |
| **Block client-side live prerolls** | Uses the live player's existing content-only route in place of its local IMA preroll. Ads already in the live stream can still play. |
| **Block remote startup video** | Loads the bundled Ditu logo animation in place of the remote full-screen startup video. |
| **Bypass forced update** | Disables the client forced-update decision while retaining optional update checks. Server-side version requirements can still apply. |
| **Hide player campaign banners** | Disables the player's optional Megaphone banner overlay on phone and TV. This can hide announcements as well as promotions. |
| **Remove advertising ID permissions** | Removes the Google advertising ID and Android Ad Services advertising ID permissions. Other identifiers and telemetry may remain. |

---

## Obsidian (md.obsidian)

**Supported versions:** `1.16.2` `1.15.1`

| Patch | Details |
|---|---|
| **AI assistant panel** | Adds an integrated streaming AI Assistant chat panel with note/RAG context selection, explicit data-disclosure banner, editor insertion, and Markdown export. |
| **AI auto-linking** | Detects unlinked note mentions and suggests wikilinks, backlinks, and related notes. |
| **AI document extraction** | Extracts structured Markdown, tables, and summaries from PDFs and images using bundled PDF.js and configured vision AI endpoints. |
| **AI voice transcription** | Supports Whisper-compatible, Deepgram, and self-hosted transcription endpoints for converting audio recordings into structured Markdown notes. |
| **AI workflow builder** | Provides configurable vault/AI/MCP automation workflows with max-step loop protection and mandatory confirmation for destructive actions. |
| **Advanced OCR** | Experimental OCR and table extraction workflow combining PDF.js text layers with configured vision AI models. |
| **Advanced WebView controls** | Adds redacted WebView JS error capture, JVM memory telemetry, and safe WebView cache clearing without weakening TLS or origin security. |
| **Advanced backup manager** | Provides manual and incremental ZIP vault backups with SHA-256 manifest verification, selective restoration, and retention management. |
| **Advanced mobile layout** | Adds configurable mobile editor density (compact/default/spacious), panel spacing, and quick workspace layout controls. |
| **Advanced plugin manager** | Provides plugin inventory inspection, config backup/restore, and recovery diagnostics without automatically enabling community plugins. |
| **Advanced plugin permissions** | Adds visibility and auditing for plugin activity and isolates PatchLab Keystore secrets from community plugin JS storage (note: WebView plugins share one JS realm and cannot be OS-sandboxed). |
| **Android intent automation** | Registers allowlisted explicit intents (md.obsidian.action.PATCHLAB_*) for Tasker and MacroDroid automation (disabled by default until enabled in Settings). |
| **Background sync engine** | Adds battery-aware and metered-network-aware background synchronization policies and live status notifications. |
| **Biometric vault lock** | Protects Obsidian access with Android BiometricPrompt / device credentials and configurable inactivity timeout (UI access lock; separate from file encryption). |
| **Custom AI endpoint — PatchLab AI Gateway** | Adds a multi-provider AI Gateway supporting OpenAI-compatible, Anthropic, Gemini, OpenRouter, Ollama, LM Studio, llama.cpp, and custom HTTPS endpoints with Android Keystore key isolation, streaming, model discovery, and token budgets. |
| **Custom AMOLED theme** | Applies a true #000000 AMOLED dark theme across editor, menus, modals, settings, and Android system bars with customizable accent color. |
| **Custom navigation bar** | Adds customizable PatchLab quick actions and navigation controls to Obsidian's mobile navigation bar. |
| **Custom sync provider** | Provides an independent, extensible bidirectional vault sync engine with hash-based change tracking and conflict detection (never spoofs Obsidian Sync). |
| **Custom vault location** | Enables authorized Android Storage Access Framework (SAF) tree selection with persistable URI permissions for SD cards and custom folders. |
| **Encrypted cloud backup** | Encrypts vault backup archives using standard JCA AES-256-GCM with PBKDF2-HMAC-SHA256 (310,000 iterations) before export or upload. |
| **Encrypted local vault** | Adds non-destructive per-note AES-256-GCM envelope encryption (.md.plenc) with mandatory passphrase recovery to protect sensitive notes without risking vault corruption. |
| **Enhanced share menu** | Registers MainActivity to receive shared text, URLs, images, PDFs, audio, and documents via Android ACTION_SEND and ACTION_SEND_MULTIPLE. |
| **Extended quick settings** | Extends Obsidian's Android Quick Settings &amp; shortcuts integration for quick notes, daily notes, voice capture, search, and sync triggers. |
| **External display mode** | Optimizes Obsidian workspace layout, pane splits, and keyboard workflows for Samsung DeX and external monitors. |
| **Floating quick note** | Adds a native Android Floating Quick Note composer with folder, tags, daily note append, and instant save into the active vault. |
| **Floating vault windows** | Experimental multitasking and quick-access floating note dialogs within Obsidian. |
| **Force tablet layout** | Overrides Obsidian's responsive tablet breakpoint before app boot so multi-pane sidebars, backlinks, and properties panels can run on phones and large displays. |
| **GitHub vault sync** | Adds GitHub REST API repository synchronization supporting private repositories, branches, commit SHA tracking, and conflict detection. |
| **Google Drive sync** | Adds bidirectional Google Drive API v3 vault synchronization using user-authorized OAuth tokens stored in Android Keystore and explicit folder selection. |
| **Hide commercial promotions** | Hides Sync, Publish, and Catalyst promotional banners and upsell links while preserving legitimate account and service management. |
| **Live activities** | Displays real-time Android progress notifications for vault sync, encrypted backups, AI generation, and voice recording. |
| **Local AI support** | Enables local and LAN inference profiles for Ollama, LM Studio, and llama.cpp servers with automatic model discovery. |
| **Local REST API** | Exposes authenticated loopback-only (127.0.0.1) REST endpoints (/api/v1/health, /notes, /search, /stats) alongside the MCP Vault Server. |
| **Local version history** | Captures automatic local note snapshots on edit with line-by-line diffing, configurable retention, and one-click restoration. |
| **MCP client integration** | Adds an Android-compatible MCP client supporting Streamable HTTP and SSE transports, Keystore-backed OAuth/Bearer auth, tool discovery, per-tool allowlists, and redacted logging. |
| **MCP vault server** | Adds a loopback-only (127.0.0.1) authenticated JSON-RPC 2.0 MCP server exposing 15 vault tools with constant-time Bearer auth, read-only default, token rotation, rate limiting, and audit log. |
| **Multi-instance support** | Experimental multi-window metadata support for viewing multiple vaults with write-concurrency warnings. |
| **Obsidian agent** | Adds a controlled vault agent with planning, per-step permissions, strict vault path boundary, prompt-injection untrusted-data isolation, automatic rollback snapshots, and audit logging. |
| **Offline web clipper** | Fetches authorized web pages via native HTTPS and converts them to clean YAML-frontmatter Markdown using Obsidian's bundled Turndown engine. |
| **OneDrive sync** | Adds bidirectional Microsoft Graph OneDrive synchronization with Keystore-protected OAuth tokens. |
| **PatchLab Obsidian core** | Core runtime, native Android Keystore/HTTPS/MCP/Backup DEX extension, WebView asset bridge, and Activity lifecycle hooks required by PatchLab Obsidian Advanced patches. |
| **PatchLab settings** | Adds the central PatchLab Settings menu in Obsidian with 15 categories (General, Appearance, Android, Vaults, Backups, Sync, AI, Agents, MCP, Security, Privacy, Performance, Plugins, Diagnostics, Experimental). |
| **Peer-to-peer sync** | Adds direct LAN peer-to-peer vault synchronization between authorized devices using pairing tokens. |
| **Plugin performance monitor** | Instruments Obsidian's plugin loader with performance.now() timing and error capture to pinpoint slow or failing plugins. |
| **Private vault mode** | Applies Android WindowManager FLAG_SECURE to block screenshots, screen recording, and Recents previews when enabled in PatchLab Privacy settings. |
| **S3 storage sync** | Adds S3-compatible object storage synchronization with secure Keystore credential storage. |
| **Self-hosted publish** | Exports selected notes to static HTML, Quartz, MkDocs, or Hugo site bundles with explicit user confirmation before publishing (never spoofs Obsidian Publish). |
| **Self-hosted sync** | Adds open REST/self-hosted server synchronization with bearer token authentication in Android Keystore. |
| **Semantic vault search** | Adds incremental vault chunk indexing with remote AI embeddings and built-in offline BM25/TF-IDF hybrid ranking. |
| **Smart attachment manager** | Detects duplicate attachments by SHA-256 hash and identifies unreferenced orphan attachments across the vault. |
| **Smart conflict resolution** | Provides a 3-way visual diff conflict resolver that preserves automatic backup copies and supports keep-local, keep-remote, and merge actions. |
| **Startup optimizer** | Defers non-critical PatchLab subsystem initialization and captures verifiable cold/warm startup telemetry. |
| **Universal capture** | Adds a unified capture dialog for text, links, explicit clipboard paste, and shared Android content. |
| **Vault RAG engine** | Adds heading-aware RAG retrieval with token budgeting, clickable [[wikilink]] citations, and automatic exclusion of #private and patchlab-exclude notes. |
| **Vault health monitor** | Audits vaults for broken wikilinks, orphan notes, duplicate titles, and missing attachments. |
| **WebDAV sync** | Adds WebDAV (PROPFIND/GET/PUT/DELETE) vault synchronization compatible with Nextcloud, OwnCloud, and standard WebDAV servers. |

---

## TV Colombia Play (colombia.tv.plus)

**Supported versions:** `1016`

| Patch | Details |
|---|---|
| **Block startup ads, banners and interstitials** | Blocks automatic app-open ads, display ads in app screens, interstitials, and client-side VAST prerolls. |
| **Glass channel grid** | Gives channel cards one translucent surface, more legible labels, and a simpler loading indicator. |
| **Open television on launch** | Opens the television section directly when the startup menu contains the TV, RadioHub, and GeoSky cards. |

---

## ViX (com.univision.prendetv)

**Supported versions:** `4.54.0_mobile` `4.53.0_mobile`

| Patch | Details |
|---|---|
| **Allow screenshots and screen recording** | Removes Window FLAG_SECURE and prevents LuraPlayer SurfaceView from forcing secure mode. Note: hardware-backed Widevine L1 DRM video surfaces may still be blanked by Android. |
| **Auto-skip server-side ads** | Automatically calls LuraPlayer.skipAd() when an ad starts on non-live VOD streams. |
| **Block player ads** | Disables Lura client-side prerolls, pause ads, non-linear overlays, SGAI flags, GAM pod-serve DAI configurations, Amazon APS bidding, clip ad tags, and Google IMA ad tag resolution in ViX players. |
| **Bypass OneTrust consent delay** | Skips OneTrust CMP SDK initialization at startup and invokes the startup continuation immediately. |
| **Bypass forced app update** | Prevents SplashScreenFragment and MainScreenFragment from displaying the blocking AppUpdateDialog. |
| **Disable telemetry and tracking** | Disables NewRelic, Permutive, AppsFlyer attribution, Segment analytics, Conviva/PAL/Comscore/Nielsen/Moat/Adobe/OM player telemetry, Firebase/GA/Measurement manifest components, advertising ID collection, and strips advertising permissions. |
| **Force restricted data processing** | Forces ViX's restrictDataProcessing flag on across video ad tag builders (rdp/npa/us_privacy privacy signals). |
| **Hide Cast button** | Hides the Chromecast button and its toolbar container across navigation bars and video player controls. |
| **Hide Up-Next upsell** | Hides the ViX Premium promotional Up-Next overlay card shown at the end of playback. Does not unlock subscription-gated content. |
| **Hide player upgrade button** | Hides the Watch with ViX Premium promotional button inside video player controls. |
| **Hide promotional popups** | Suppresses Braze in-app promotional dialogs, upgrade banners, and Play Store in-app review prompts. |
| **Skip startup splash video** | Skips the animated splash intro video at app launch so ViX opens directly into the main UI. |
| **Unlock Developer Tools** | Bypasses the passcode gate for ViX's hidden Developer Tools menu. Tap the app version 6 times in Settings to open it. |

---

## YouTube (com.google.android.youtube)

**Supported versions:** `21.51.370` `21.49.128` `21.49.124` `21.46.524` `21.46.523`

| Patch | Details |
|---|---|
| **AI Voice Dubbing** | Adds real-time Spanish AI voice dubbing for videos without a Spanish audio track: extracts timed captions via Innertube (optional Deepgram Nova-3 STT fallback), asks Gemini (BYOK, encrypted in Android Keystore) to cast the most natural Deepgram Aura-2 Spanish voice (with EN/ES code-switching for technical videos) and literally translate upcoming sentences, then plays synced 24kHz WAV speech with smooth original-audio ducking and local LRU caching. Disabled by default until configured in PatchLab Settings. |
| **Allow screenshots and screen recording** | Disables the secure flag on the player's `SurfaceView` so screenshots and screen recording work. DRM-protected streams may still be blanked by Android codecs. |
| **Background playback and PiP** | Enables background audio playback when the screen is turned off or switching apps, enables floating Picture-in-Picture (PiP) mini-window playback over other apps by default, and unlocks YouTube's built-in Background play settings. |
| **CPU and battery optimization** | Adjusts Cronet network thread priority based on the active PatchLab performance profile (Battery Saver / Balanced / Performance), skips Cronet per-request telemetry listeners, and skips spawning the high-priority Primes native-crash sidecar thread at startup to reduce CPU wakeups. |
| **Change package name** | Installs the patched YouTube under a different package name, next to the original app (the original cannot be replaced by an app with another signature). Renames the app's own permissions, content providers and launcher shortcuts so both apps can be installed together. Signing in with a Google account needs the "GmsCore support" patch and microG RE.<br><sub>Options: Package name</sub> |
| **Custom filter** | Hides the components whose path contains a text entered in PatchLab settings, under Custom filters (one text a line). Hides nothing until a text is entered. |
| **Customize navigation bar** | Adds PatchLab settings toggles to hide the Shorts tab or the Create (+) button in the bottom navigation bar. |
| **Disable analytics and telemetry** | Stops YouTube from enabling Firebase Analytics collection, disables server-configured native log sampling and coordinated telemetry triggers, disables AppMeasurement/Primes/Phenotype background receivers and HTTP telemetry metadata, strips Advertising ID permissions from `AndroidManifest.xml`, removes tracking parameters (`si`, `pp`, `feature`, `utm_*`) from shared links, and bypasses `youtube.com/redirect` warnings. |
| **Download videos &amp; music** | Adds in-app downloads: the Download button opens a native PatchLab quality sheet with muxed video + audio (MP4 H.264/AV1 + AAC, WebM VP9 + Opus up to 4K) and audio-only (M4A/Opus) options with codec and size info. Files save to Download/PatchLab with live progress notifications, Wi-Fi-only gate, and default quality setting. |
| **GmsCore support** | Lets YouTube use Morphe MicroG (GmsCore, package `app.morphe.android.gms`, v8.0.0+, replacing `app.revanced.android.gms`) instead of Google Play services, so you can sign in with a Google account. Required for non-root installs; Morphe MicroG must be installed (https://github.com/MorpheApp/MicroG-RE/releases/latest). If it cannot be reached on launch, the app shows a migration notice and opens that page. Works with or without "Change package name"; without it, the app keeps the original package name. |
| **Hide Cast buttons** | Hides the Cast device picker button (`MdxMediaRouteButton`) and the player overlay Cast entry point (`MdxEntryPointButton`). |
| **Hide Playables and Games** | Hides YouTube Playables mini-game shelves, cards, and play-next engagement panels (PAmini_app_play_next_panel / FEmini_app_destination) with a toggle in PatchLab settings. |
| **Hide Shorts components** | Hides the Subscribe button overlay inside Shorts and removes Shorts shelves and cards from feeds. |
| **Hide cinematic ambient backdrop** | Hides the blurred `CinematicImageView` backdrop behind watch pages to reduce GPU/battery usage. |
| **Hide live chat components** | Hides the live chat message list (`LiveChatRecyclerView`), banners, and swipeable container. Choosing this removes the in-chat UI for live streams. |
| **Hide promos and popups** | Hides all YouTube Premium upsells, free-trial banners, 'Background play is on' Premium dialogs, YPC offers sheets, Settings Premium/Experimental/Promotions rows, Mealbar banners, tutorial coach marks, and HATS survey prompts. |
| **Memory optimization** | Scales YouTube's Glide image memory cache and bitmap pool budgets according to the active PatchLab performance profile (Balanced default) and trims PatchLab runtime caches on Android onTrimMemory events. |
| **Network optimization** | Adds configurable QUIC control on YouTube's CronetEngine, skips ad/telemetry QUIC preconnect hints cleanly without passing empty hosts to Cronet, and monitors connectivity transitions. |
| **PatchLab Advanced Audio Engine** | Integrates native Android 5-to-10 band Equalizer, BassBoost, LoudnessEnhancer normalization with anti-clipping protection, live hardware stereo balance, audio profiles, and Bluetooth awareness directly onto YouTube's ExoPlayer AudioTrack/AudioSessionId. Performs zero processing when disabled. |
| **PatchLab Advanced Player** | Adds Wi-Fi/Mobile quality memory, custom playback speeds, brightness/volume gestures, configurable seek steps, A-B segment loop, touch lock, timestamped bookmarks, resume position, configurable miniplayer, sleep timer, skip silence toggle, and advanced technical stats HUD. |
| **PatchLab Smart Feed** | Filters YouTube home and browse feeds by blocked keywords, local channel blocks, watched videos, repeated items, mixes/community/live categories, advanced Shorts shelves, and custom feed profiles without affecting navigation or playback controls. |
| **PatchLab Theme and Personalization** | Adds AMOLED true-black (#000000) theme support, accent color personalization, miniplayer modes, preference profiles, and JSON backup export/import (excluding credentials and API keys by default). |
| **PatchLab settings** | Adds an in-app PatchLab settings menu inside YouTube Settings to toggle SponsorBlock, Shorts hiding, ad blocking, downloads, RYD, audio, and player/privacy enhancements. |
| **Player enhancements** | Adds PatchLab settings toggles to hide creator endscreen cards, channel watermarks, autoplay countdowns, suggested action chips, info cards, timed reactions, seek/speedmaster tooltips, paid-promo overlays, and comment teasers. |
| **Premium header logo** | Replaces the top YouTube header wordmark with the YouTube Premium logo (toggleable in PatchLab settings). |
| **Remove ads** | Blocks video ads, Shorts/feed sponsored cards, shopping panels, fullscreen ad dialogs, ad WebViews, brand/CTA overlays, and in-player app install promos while keeping all normal player and miniplayer controls intact. |
| **Return YouTube Dislike — Advanced Counters** | Displays full or abbreviated like counts and estimated dislike counts directly inside YouTube's native Like/Dislike buttons, powered by Return YouTube Dislike (https://returnyoutubedislikeapi.com). Updates automatically on video change with local caching, rate-limit backoff, and zero Google account telemetry. |
| **Smart Buffer** | Configures adaptive ExoPlayer LoadControl buffer budgets independently for Wi-Fi and Mobile Data to reduce rebuffering on unstable connections while bounding memory usage. |
| **SponsorBlock** | Automatically skips sponsored segments, self-promotions, and optional intro/outro sections using SponsorBlock, configurable in PatchLab settings. |
| **Spoof video streams** | Spoofs player streaming requests via ANDROID_VR / IOS / VISIONOS clients and disables SABR/Onesie enforcement so non-root playback works reliably without Play Integrity tokens. |
| **Stability and startup fixes** | Fixes ContentProvider null-map startup crashes, prevents Litho layout-loop crashes (2026 Recap and animated Shorts), skips the launch splash animation, bypasses forced app updates, and fixes empty Elements video quality sheets. |

---

## YouTube for Android TV (com.google.android.youtube.tv)

**Supported versions:** `experimental 8.08.300` `experimental 8.05.300`

| Patch | Details |
|---|---|
| **Allow install on phones and tablets** | [Experimental] Marks android.software.leanback as optional (required="false") in AndroidManifest.xml so YouTube for Android TV can also be installed on Android phones, tablets, DeX setups, and non-TV emulators. |
| **Allow screenshots and screen recording** | [Experimental] Forces VideoSurfaceView secure mode off when enabled in PatchLab TV Settings so screenshots and screen recordings work on non-DRM streams. |
| **Background playback** | [Experimental] Prevents Chrobalt from freezing WebContents and dispatching background blur/hidden events when switching apps or turning off the screen, keeping audio playback alive (toggleable in PatchLab TV Settings). |
| **Change package name** | [Experimental] Installs patched YouTube for Android TV side-by-side under a distinct package name alongside the preinstalled system YouTube TV app, updating permissions, taskAffinity, and dedicated process names.<br><sub>Options: Package name</sub> |
| **Disable analytics and telemetry** | [Experimental] Blocks Cobalt AdvertisingId collection, suppresses first-party crash annotations, strips the AD_ID permission, disables Cronet/HTTP telemetry metadata, and disables Primes Lifeboat and Phenotype background broadcast receivers. |
| **Hide Shorts and promos** | [Experimental] Hides YouTube Premium upsell banners, mealbar promos, and survey dialogs, and adds a PatchLab TV settings toggle to hide Shorts shelves and the Shorts navigation entry. |
| **Optimize performance and memory** | [Experimental] Tunes YouTube for Android TV (Chrobalt) with verified cobalt.ENABLE_FEATURES (QUIC, mmap font cache, deferred startup tasks, GPU shader &amp; V8 code cache, V8/decoder memory eviction, hidden media-control skipping) and adaptive Low-RAM vs Standard Java switches (32 MB / 64 MB HTTP cache). |
| **PatchLab TV core &amp; settings** | [Experimental] Core runtime (v3), native Android TV D-Pad settings menu (press MENU, SETTINGS, INFO, Blue key, or long-press BACK), crash-guarded Chrobalt WebContents JS bridge (window.PatchLabTV), automatic low-RAM tuning, and debounced navigation lifecycle hooks required by PatchLab YouTube for Android TV patches. |
| **Prevent GMS SecurityException crash** | [Experimental] Replaces the SecurityException rethrow in GmsClient's IGmsServiceBroker.getService call with a warning log and GMS's permanent INTERNAL_ERROR connection-failure path (avoiding 5-second DeadObjectException reconnect loops on low-RAM TVs; falls back to the disconnect callback if needed), so failed GMS package verification on re-signed APKs no longer crashes YouTube TV. |
| **Remove ads** | [Experimental] Blocks YouTube for Android TV video preroll/midroll/postroll ads, ad breaks, sponsored mastheads, brand shelves, paid-content overlays, and upsells across JSON.parse, fetch/Response, XHR, and initial SSR data using a fast-path scanner with adaptive low-RAM polling and ad-mute restore. |
| **Return YouTube Dislike** | [Experimental] Displays estimated dislike counts directly on YouTube for Android TV's Dislike button via Return YouTube Dislike (https://returnyoutubedislikeapi.com) with local caching and zero account telemetry. |
| **Skip startup splash screen** | [Experimental] Skips Cobalt's startup splash screen WebContents, sets cobalt.ENABLE_SPLASH_SCREEN=false, and merges DisableSplashScreen into cobalt.ENABLE_FEATURES for faster YouTube for Android TV launch. |
| **SponsorBlock** | [Experimental] Automatically skips sponsored segments, self-promotions, intros, outros, interaction reminders, previews, and off-topic music segments on YouTube for Android TV (plus optional DeArrow clean titles) via PatchLab's native CORS-free bridge with TV HUD notifications. |
| **Video codec &amp; HDR override** | [Experimental] Hooks Chrobalt's HTMLMediaElementExtension.canPlayType to let you prefer VP9 (disable software AV1), prefer H.264/AVC, or disable HDR (SDR-only) directly from PatchLab TV Settings. |

---

## YouTube Music (com.google.android.apps.youtube.music)

**Supported versions:** `9.51.51` `9.50.51` `9.47.53`

| Patch | Details |
|---|---|
| **AI DJ - Signature Experience** | Integrates PatchLab AI DJ (Gemini, ElevenLabs, Deepgram Aura-2, OpenAI TTS &amp; Android Neural voice, 1-tap LLM presets with fallback &amp; shared key option, BYOK encrypted in Android Keystore, zero-latency prefetch, broadcast vocal DSP with silence trimming, race-free dual-bus dB ducking &amp; AudioFocus fallback without pausing playback, 8-mood console with custom DJ requests and instant stop-voice control). Independent and optional; disabled at runtime until configured by the user. |
| **AI DJ MediaSession bridge** | Adds a passive, toggleable MediaSession metadata, playback-state, and AudioFocus ducking bridge in PatchLab Music settings to prepare YouTube Music for Stage 2 AI DJ integration. Disabled by default in settings; makes zero network calls. |
| **Allow screenshots and screen recording** | Routes SurfaceView.setSecure(true) through PatchLab Music settings so screenshots and screen recordings work on non-DRM surfaces. Hardware Widevine L1 restrictions remain enforced by Android. |
| **Change package name** | Installs patched YouTube Music side-by-side under a distinct package name, updating manifest permissions, content provider authorities, hardcoded FileProvider authorities/fallbacks, and the Primes lifecycle allowlist. Signing in requires the "GmsCore support" patch and Morphe MicroG.<br><sub>Options: Package name</sub> |
| **Disable DRC audio compression** | Overrides isDrcEnabled in PlaybackAgnosticUserPreferences to disable Dynamic Range Compression (DRC) and preserve original audio dynamic range. Toggleable in PatchLab Music settings. |
| **Disable analytics and telemetry** | Prevents YouTube Music from enabling Firebase Analytics collection and SIM country reporting, disables LogSamplerImpl coordinated sampling, strips Advertising ID permissions from AndroidManifest.xml, and removes tracking query parameters (si, pp, feature, utm_*) from shared links. |
| **Disable audio ducking pause** | Prevents transient notification audio focus events from pausing YouTube Music playback by overriding the willPauseWhenDucked flag on both Media3 and AudioAttributesCompat AudioFocusRequest builders. |
| **Enable audio/video switch and exclusive audio** | Enables switching between Song (audio) and Music Video without Premium paywalls (including on free accounts where YouTube omits linked video counterparts), unlocks exclusive audio-only playback, and prevents audio-only restriction aborts. |
| **GmsCore support** | Lets YouTube Music use Morphe MicroG (GmsCore, package `app.morphe.android.gms`, v8.0.0+, replacing `app.revanced.android.gms`) instead of Google Play services so non-root installs work and can sign in with a Google account. Required for standard/Shizuku installs; Morphe MicroG must be installed (https://github.com/MorpheApp/MicroG-RE/releases/latest). |
| **Hide ads and promotional UI** | Blocks in-stream audio and video ads, ad triggers and break slots, ad overlays, fullscreen promotional interstitials, MusicMealbar upsells, and sponsored Litho components with runtime toggles in PatchLab Music Settings. |
| **Optimize memory and image cache** | Scales YouTube Music's Glide memory cache and bitmap pool screen budgets (0.5x default) and halves the hardcoded 30 MB / 5 MB Glide bitmap pool ceiling to reduce RAM (PSS/RSS) footprint without affecting audio quality. |
| **Optimize network and QUIC** | Removes ad and telemetry domains (googleadservices.com, doubleclick.net, csi.gstatic.com, googlesyndication.com) from Cronet QUIC preconnect hints, disables background NetworkQualityEstimator RTT polling, skips per-request Cronet RequestFinishedInfo telemetry listeners, and adds a PatchLab toggle to disable QUIC on congested or UDP-throttled networks without affecting HTTP/2. |
| **Optimize startup, CPU, and battery** | Skips launching the high-priority Primes native-crash sidecar thread at startup and disables non-essential AppMeasurement, Phenotype background broadcast, and Primes Lifeboat background components in AndroidManifest.xml to reduce wakeups, scheduled jobs, and CPU overhead. |
| **PatchLab Music settings** | Adds an in-app PatchLab Music settings menu inside YouTube Music Settings to control RAM/cache optimization, startup/battery tuning, privacy, network/QUIC, ad UI hiding, audio, and AI DJ bridge. |
| **Remove background playback restrictions** | Enables background audio playback when switching apps or turning off the screen, including for restricted and kids tracks, toggleable from PatchLab Music Settings. |
| **Stability and startup fixes** | Fixes ContentProvider null-map ConcurrentMap.putAll crashes on startup (critical with Morphe MicroG) and prevents Litho layout state-update loop crashes. |

---
