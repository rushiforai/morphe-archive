# Patches

> Generated from `patches-list.json` — **v1.66.0** (`main`) · **1184 patches** across **14 apps** · back to [README](README.md)

---

## Chess.com (com.chess)

<img src="https://publicmetadata.co.uk/com.chess" width="48" height="48" alt="">

**Supported versions:** `4.10.33-googleplay`

| Patch | Details |
|---|---|
| **120Hz high refresh rate** | Unlocks highest hardware display refresh rate (90Hz / 120Hz / 144Hz) for ultra-smooth piece dragging and board animations. |
| **AMOLED black** | Pure black backgrounds instead of chess.com's dark grey, in the newer and the older screens. Switch it in Chess X0R (then restart the app). |
| **Accent color** | Your own colour in place of chess.com's green, chosen in Chess X0R → Accent color: buttons, highlights, icons and text of the app. |
| **All-square coordinates** | Adds an All-square coordinates toggle in Chess X0R and the Quick Menu that shows subtle a1–h8 notation on every square of the board. |
| **App logs** | Keeps the app's recent logs on this phone and shows them in Chess X0R, so a bug report can include what happened before the app restarted. The log screen does not work with root mounting. |
| **Arcade animations** | Adds the chess.com website's Arcade piece animations to the classic board (live games and the Puzzle Rush, Puzzle Battle, Learning and Review puzzle modes): light trails, bursts when a piece is picked up, dropped or captured, a flash on check, outlined last-move squares and animated move hints. The newer board used by bot games, the Daily Puzzle, Solve Puzzles and Lichess Puzzles is not covered yet. Switch it in Chess X0R. |
| **Arrows in games** | Adds manual finger-drawn planning Arrows and Clear buttons to game bars, just like right-clicking on Chess.com web. |
| **Arrows in reviews** | Adds Arrows and Clear to Game Review's bottom bar. While Arrows is on, dragging on the board draws an arrow and tapping marks a square, as on the website, and pieces don't move. Clear joins Arrows while drawing and folds away when it is switched off, so the bar keeps its space. |
| **Audio volume &amp; quiet study mode** | Independent software volume control (0%–100%) for chess move sounds without changing system or music volume. |
| **Biometric / PIN app lock &amp; Recents shield** | Protects Chess.com with Biometric/PIN authentication, configurable relock grace delay, and FLAG_SECURE Recents privacy. |
| **Blindfold mode** | Hides all piece sprites on the board while keeping squares, coordinates and legal moves active for blindfold training. |
| **Block telemetry &amp; trackers** | Blocks AppsFlyer attribution, analytics event beacons, and invasive AD_ID permissions while keeping game sync and history intact. |
| **Board colors** | Choose the board's square colours: your own, or one of chess.com's colour themes, on every board of the app. In Chess X0R → Board colors. |
| **Chess X0R settings** | Adds the bilingual (VI/EN) Chess X0R Studio hub at the top of the More tab and via zaxor-chess://settings. |
| **Clone Chess.com** | Renames the app to com.chess.x0r so it installs next to the real Chess.com app instead of over it. Leave it off to keep updating your current install. |
| **Curated dark theme palettes** | Extends AMOLED black with 6 hand-tuned dark palettes: Pitch Black, Catppuccin Mocha, Nord, Dracula, Tokyo Night &amp; Forest. |
| **Custom UI font scale &amp; high-contrast coordinates** | Independent UI typography scaling (85%–135%) across both Compose and XML views plus high-contrast board coordinate labels. |
| **Custom app name** | Changes Chess.com's launcher display name (default: Chess X0R).<br><sub>Options: App name</sub> |
| **Custom board sound packs** | Live-switchable synthesized board audio packs (Wooden OTB, Lichess Crisp, Marble, Soft Felt, Retro 8-bit) mapped per chess event. |
| **Customize Home screen** | Choose which tiles and sections the Home screen shows, and the order of the tiles. |
| **Customize bottom bar** | Choose the tabs between Home and More (Puzzles, Learn, Watch, Bots, Train) and their order, in Chess X0R → Bottom bar. |
| **Disable Play Store auto-updates** | Bumps AndroidManifest versionCode to 2147483647 so Google Play Store never silently overwrites your patched Chess.com build. |
| **Disable move haptics** | Independently disables move, capture, and check vibrations inside Chess.com without affecting system haptics. |
| **Discord Rich Presence** | Opt-in Discord status showing what you are doing on Chess.com (game, review, or puzzles) via Discord's official OAuth page. |
| **Double-back exit guard** | Requires pressing Back twice within 2 seconds on Home and live games to prevent accidental exits. |
| **Find the computer on the network** | Adds Find on the network to its own settings page: it sweeps the phone's Wi-Fi and fills in the address sf-bridge answers on, keeps the addresses that worked, and lets a review find the computer by itself when the set address no longer answers. In a guest, office or co-working network the devices are often kept apart, and then nothing is found. Needs Game Review on your computer, from this bundle. |
| **Fix EMUI adaptive launcher icon** | Keeps the launcher icon the system returned when it is not a plain AdaptiveIconDrawable, preventing crashes on EMUI and custom launchers. |
| **Game Review on your computer** | Adds Stockfish on your computer to Game Review: the same review, searched there over Wi-Fi by sf-bridge, much faster than on the phone. The settings have the computer's address and token, its own depth and thread count, a connection test and a benchmark. Selected by default. Needs Unlimited Game Review from this bundle: select both patches, and do not also select Unlimited Game Review from another source - two of them cannot be applied to one app, the second one fails. |
| **Global Crash Handler** | Catches uncaught exceptions and displays a custom crash screen with details to report issues. The crash screen does not work with root mounting; Android shows its own dialog instead. |
| **Great and Brilliant moves analysis** | Marks chess.com's Great (!) and Brilliant (!!) moves in a review by Local Stockfish or by Stockfish on your computer: the engine's own best move when it was the only one that kept the position good, and a best or nearly best move that offers material for good. It needs the engine's second-best line, so a review asks for two lines at once (MultiPV 2) - no extra time at the same node budget, but the best line ends a ply or two shallower. Selected by default. Needs Unlimited Game Review from this bundle: select both patches, and do not also select Unlimited Game Review from another source - two of them cannot be applied to one app, the second one fails. |
| **Hide Premium-only content** | Free accounts no longer see what only Premium members can use: Premium-only bots are not listed, and the Premium toolbar button, the Home and More banners and the Settings Upgrade row, the Home diamond, the sale banner and More's Membership row are gone. Nothing is unlocked. |
| **Keep screen on** | Keeps the screen awake whenever Chess.com is open. Switch it in Chess X0R. |
| **Lichess Cloud Eval &amp; Syzygy Tablebase** | Enables fast Lichess Cloud Eval (depth 30+) and 7-piece Syzygy endgame tablebase lookup for post-game analysis. |
| **Lichess Puzzles** | Puzzles from Lichess becomes the Puzzles tab's big button, with chess.com's Solve Puzzles above it. Lichess's puzzles play in chess.com's own puzzle screen (board, coach, sounds), rated on the phone the way Lichess rates them; nothing is sent to chess.com. |
| **Limits as toasts** | When a free limit is reached (Game Review, puzzles, lessons, drills, videos…) a short toast says so instead of a full-screen Premium offer, and promotional pop-ups are not shown. Nothing is unlocked: the limits stay exactly as they are. |
| **Local cosmetic title flair** | 100% offline local-only cosmetic title badge (GM, IM, FM, X0R...) next to your own username. Zero external server calls. |
| **Local session stats &amp; Tilt Guard** | 100% offline local tracker for play time, game/puzzle/review counts, and configurable Tilt-Guard break reminders. |
| **Night dimmer &amp; blue-light filter** | Non-interactive OLED sub-1% night dimmer and warm amber blue-light filter with optional dusk-to-dawn schedule. |
| **No ads** | Banner, full-screen and game-over ads are not loaded or shown, and neither are their Remove Ads links: the app's own "ads enabled" state and the account's show-ads flag, which are off for members, stay off. |
| **No rating prompts** | The app doesn't ask you to rate it on Google Play. Switch it in Chess X0R. |
| **Offline ECO opening identifier &amp; Masters Explorer** | Transposition-proof offline ECO opening book badge and live Lichess Masters Explorer on finished/archived/analysis screens only. |
| **Orientation lock &amp; immersive fullscreen** | Adds Portrait/Landscape orientation locking and Immersive fullscreen mode toggle in Chess X0R settings. |
| **Post-game FEN &amp; Lichess export** | One-tap FEN copy and Open-in-Lichess-Analysis pill on finished/archived/analysis screens only (never active in live games). |
| **Post-game FEN study bookmarks vault** | Bookmark interesting finished/review positions with ECO tags and personal study notes locally (up to 64) and export multi-game PGN study packs. Strictly post-game only. |
| **Sanitize shared links** | Automatically strips utm_*, ref, fbclid, and marketing tracking query parameters from shared Chess.com links. |
| **Speak coordinates &amp; move notation (TTS)** | Speaks tapped squares and played moves aloud in English or Vietnamese via Android TextToSpeech. |
| **Stockfish analysis** | Stockfish 19 on your phone, offline (arm64-v8a and x86_64): best-move arrows on finished games, the analysis boards, the game explorer and Game Review (in a Lichess review, on the moves Lichess didn't mark), and an eval bar where chess.com has none of its own. It never shows while a game is being played or in puzzles. Patching downloads Stockfish 19 (80 MB per engine) while it runs, so it needs internet.<br><sub>Options: Engine build, Downloaded Stockfish archive</sub> |
| **Storage &amp; cache manager** | Adds an in-app storage breakdown and safe one-tap cleaner for caches, Lichess puzzles DB, saved reviews, and logs. |
| **Time controls under a minute** | The custom time slider goes below one minute: 10, 15, 20, 30 and 45 seconds, with or without increment, the way the website allows. Labels read "30 sec" and "0:30+1". |
| **Top-bar long-press Quick Menu** | Long-press the top bar anywhere in Chess.com for instant Zen Mode, Blindfold, Coordinates, Dimmer &amp; Audio toggles. |
| **Unlimited Game Review** | Game Review asks who reviews the game: chess.com, Lichess's servers (online, with your Lichess account) or, with the Stockfish analysis patch, Stockfish on your phone (offline, no daily limit). A Lichess or phone review is scored the Lichess way (accuracy, centipawn loss, and inaccuracies, mistakes and blunders) and shown in chess.com's own review screen. Finished games only; a live game on screen is never analysed. |
| **Zen / Focus mode** | Hides opponent rating, trophies/leagues, and chat bubbles during matches so you focus purely on the board. |

---

## Discord (com.discord)

<img src="https://publicmetadata.co.uk/com.discord" width="48" height="48" alt="">

**Supported versions:** `356.11 - Stable`

| Patch | Details |
|---|---|
| **120Hz high refresh rate** | Requests the highest supported display refresh mode on Discord activities for smooth chat scrolling. |
| **AMOLED pure black dark theme** | Rewrites dark-mode native surface &amp; background colors in res/values*/colors.xml to pure #000000 OLED black while preserving Light Mode intact. |
| **Accidental ALL-CAPS normalizer** | Normalizes accidental ALL-CAPS paragraphs (&gt;=12 letters, &gt;=85% uppercase) outside code blocks and URLs into sentence case before send. |
| **Account &amp; server creation dates** | Decodes Discord Snowflake IDs locally on-device to show exact account and server creation timestamps. |
| **Always expand profile bios** | Removes About Me line clamping on profile sheets so full bios are immediately readable. |
| **Always open links externally** | Routes external HTTP(S) links directly to Android's default browser instead of Discord's built-in Custom Tabs. |
| **Anonymous upload file names** | Randomizes outgoing attachment filenames locally while preserving extensions so device model and capture timestamps are not leaked. |
| **Auto-collapse server folders on launch** | Starts with all guild rail folders collapsed on launch so server navigation stays uncluttered. |
| **Auto-leave empty voice calls** | Automatically disconnects from a voice channel after a 90-second grace window when everyone else leaves. |
| **Auto-leave voice after long deafen** | Automatically disconnects from voice if you remain self-deafened for 15 continuous minutes to save battery. |
| **Auto-mute / deafen on voice join** | Automatically mutes your microphone when joining a voice channel to prevent accidental hot-mic noise. |
| **Auto-mute newly joined servers** | Automatically mutes notifications and suppresses @everyone on newly joined servers after startup. |
| **Biometric &amp; PIN app lock** | Protects Discord with Android BiometricPrompt (BIOMETRIC_STRONG) and PBKDF2-100k custom PIN with reboot-resilient brute-force lockout. |
| **Block Discord analytics &amp; tracking** | Blocks native TouchEventAnalyticsModule and MetricMonitorModule listeners and suppresses Flux TRACK / /science analytics events in Hermes JS (live-toggleable). |
| **Block JankStats &amp; TTI telemetry** | Disables background JankStatsModule, JankSessionModule, TelemetryRingModule, TTIModule, and TTIManagerModule profiling to reduce battery and memory overhead. |
| **Block crash reporting &amp; Sentry** | Neutralizes native CrashReportingModule, CrashReporting, WebrtcCrashReporting, SentryInitProvider, and RNSentryModule so stack traces and view hierarchies are not uploaded. |
| **Capitalize sentence start on send** | Auto-capitalizes the leading letter of outgoing prose messages (skips slash commands, URLs, mentions, and code). |
| **Clamp accidental repeated characters** | Clamps accidental runs of more than 5 identical ASCII letters outside URLs and code blocks down to 5. |
| **Clean channel names** | Strips decorative leading emoji/symbols and replaces dashes with readable spaces in channel titles. |
| **Clean tracking links** | Strips utm_*, fbclid, gclid, igsh, si, and ref_src tracking parameters when sending or opening links in Discord. |
| **Confirm reactions &amp; voice calls** | Adds a safety confirmation guard against accidental DM voice/video calls. |
| **Convert text emoticons to shortcodes** | Converts standalone ASCII emoticons such as :), :(, :D, ;), :P, and &lt;3 outside code and URLs into Discord emoji shortcodes. |
| **Copy message with author &amp; time** | Formats copied message payloads as [YYYY-MM-DD HH:mm] Author: content for clean notes and quotes. |
| **CrashGuard &amp; storage cache cleaner** | Enables CrashGuard Safe Mode protection, token-redacted diagnostic logs, and symlink-safe NIO storage cache cleaning. |
| **Custom app name &amp; notification accent** | Customizes Discord's launcher display label (default Discord X0R) and notification accent color.<br><sub>Options: Custom app name, Notification accent color</sub> |
| **Disable Advertising ID &amp; AppsFlyer** | Returns Limit-Ad-Tracking on AdsModule, resolves InstallReferrerModule to null, and dynamically neutralizes AppsFlyerLib implementation subclasses without hardcoded R8 names. |
| **Discord timestamp &amp; spoiler shortcuts** | Expands @now and @+Nm/@+Nh/@+Nd shorthand into dynamic Discord &lt;t:unix:R&gt; timestamps automatically. |
| **Double-back exit guard** | Requires pressing Back twice on MainActivity to prevent accidental app exits. |
| **Duplicate message send guard** | Prevents accidental double-tap re-sends of identical message text to the same channel within 4 seconds. |
| **Fix social media embeds (3rd-party vx/fx/dd)** | Opt-in rewrite of outgoing X/Twitter, Instagram, TikTok, and Reddit URLs to third-party fxtwitter, ddinstagram, vxtiktok, and rxddit embed mirrors (skips fenced code blocks). |
| **Floating X0R quick-access pill** | Shows a draggable frosted 'X0R' pill inside Discord to open the Aurora X0R v2 Hub anytime (zero overlay permission). |
| **Freeze animated stickers in chat** | Renders animated stickers as static first frames inside chat timelines to reduce visual clutter and GPU usage. |
| **Full-resolution image loading** | Strips lossy CDN ?width=&amp;height=&amp;format=webp downscaling query parameters from Discord image URLs. |
| **Hide Gift Nitro button** | Hides the Nitro gift box button beside the chat composer input via dynamic Hermes runtime hook. |
| **Hide Nitro upsells &amp; Shop clutter** | Hides Nitro upsell banners, Shop nags, and decorative purchase prompts (pure UI cleanup; zero paid entitlement spoofing). |
| **Hide Quest promo banner** | Hides the QUEST_BAR_MOBILE promotional banner at the top of server channel lists. |
| **Hide blocked &amp; ignored messages** | Removes 'N blocked messages' divider bars completely from chat timelines. |
| **Hide decorative cosmetics &amp; clan flair** | Hides animated avatar decorations, profile effects, and noisy clan/guild tags in chat. |
| **Hide incoming typing indicator bar** | Hides the incoming 'is typing...' bar at the bottom of busy channels (pure client-side UI cleanup; does not alter outgoing events). |
| **Hide server onboarding checklists** | Hides repetitive server onboarding checklist prompts at the top of guild channel lists. |
| **Hide system join &amp; boost notices** | Filters noisy member-join and server-boost system notices in busy server channels. |
| **Install beside stock Discord (Clone)** | Renames package ID (default com.discord.x0r), custom permissions, all com.discord.* ContentProvider authorities, taskAffinities, and metadata so Discord X0R installs side-by-side alongside Play Store Discord.<br><sub>Options: Clone package name</sub> |
| **Invite link send guard** | Guards accidental sends containing discord.gg or discord.com/invite links outside code blocks (confirm on second tap within 4s). |
| **Keep media &amp; voice playing in background** | Prevents AudioPlayerModule.pauseCurrentPlayer(remember=true) from stopping voice messages and audio files when Discord goes to the background. |
| **Keep screen awake in calls &amp; viewer** | Maintains an extension-owned FLAG_KEEP_SCREEN_ON during active media viewing and voice sessions. |
| **Local @roll &amp; @flip shortcuts** | Expands @flip and @roll / @roll NdM locally on-device into formatted dice and coin toss results. |
| **Local message bookmarks &amp; word filter** | Supports local on-device message bookmarking and automatic client-side spoiler wrapping for custom keywords. |
| **Mass mention &amp; role ping guard** | Guards accidental @everyone, @here, or role pings outside code blocks (confirm on second tap within 4s). |
| **Native animation speed &amp; smoothness** | Scales Reanimated 4 CSS transitions, Reduced Motion instant toggle, and Android Fragment/Screen animations live (clamped &gt;= 1ms to prevent view leaks). |
| **OLED night comfort dimmer** | Adds an in-window warm/dim OLED comfort filter with intensity slider and dusk-to-dawn schedule (zero overlay permission needed). |
| **Open Spotify links directly in app** | Converts tapped open.spotify.com track, album, playlist, and artist links into native spotify: URIs. |
| **Passkey re-sign compatibility hint** | Replaces Google Play Services 50152 'RP ID cannot be validated' errors on re-signed builds with clear TOTP/SMS/backup-code login instructions. |
| **Pause GIFs in the GIF picker** | Pauses GIF animations in picker grids (search, categories, favorites) to save battery and keep scrolling silky smooth while allowing long-press previews to animate. |
| **Persistent unsent drafts** | Preserves per-channel composer drafts locally across app restarts. |
| **Pin built-in Hermes bundle (disable OTA)** | Forces ReactInstance.loadJSBundle to always load the patched APK assets://index.android.bundle and suppresses background OTA bundle update checks that would silently overwrite patches. |
| **Prevent AFK voice disconnect** | Suppresses the local 3-minute solo voice channel auto-disconnect idle timer. |
| **Privacy recents shield** | Applies an extension-owned FLAG_SECURE window shield to black out Discord chat previews in Android Recents. |
| **Quick delete without confirmation** | Skips the repetitive delete confirmation prompt when deleting your own chat messages. |
| **Quick reply text snippets** | Expands standalone ;brb, ;omw, ;ty, ;afk, ;gtg, and ;lgtm macros outside code blocks into full replies before send. |
| **Quick spoiler shortcut (!!text!!)** | Converts quick !!secret!! shorthand outside code blocks into native Discord \|\|secret\|\| spoiler tags. |
| **Quiet notification banners in calls** | Suppresses distracting in-app notification popups while you are actively connected to a voice channel. |
| **Quiet replies (default ping OFF)** | Defaults reply @Mention notifications to OFF so replies stay courteous unless explicitly pinged. |
| **Reduce chat &amp; sticker motion** | Enables reduced-motion hints in Discord UI stores to calm heavy chat shimmer animations and save battery. |
| **Reveal masked &amp; suspicious links** | Annotates Markdown [label](url) links with their true destination host domain to guard against phishing links. |
| **Send messages silently (@silent)** | Prepends Discord's official @silent prefix to outgoing messages so recipients are not pinged with notification sounds. |
| **Send safety &amp; secret guard** | Blocks accidental outgoing leaks of Discord auth tokens, private keys, or payment card numbers before submission. |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Discord X0R' Aurora X0R v2 control hub (accessible via floating X0R pill, launcher shortcut, and zaxor-discord://settings) and injects the zero-hardcoded-Metro-ID Hermes HBC98 runtime with native FileModule live bridge.<br><sub>Options: Default settings language</sub> |
| **Skip pin &amp; unpin confirmation** | Skips the repetitive confirmation popup when pinning or unpinning chat messages. |
| **Soften harsh dark role colors** | Gently lifts low-contrast dark role colors toward legible pastel tones on OLED dark backgrounds. |
| **Split long messages automatically** | Automatically splits outgoing messages over 2000 characters on clean newline/word boundaries into sequential messages. |
| **Strip trackers from copied links** | Removes utm_*, fbclid, gclid, si, and igsh tracking parameters whenever copying links to the clipboard. |
| **Suppress link previews on send** | Wraps bare outgoing URLs outside code blocks in &lt;url&gt; so Discord omits large link preview cards. |
| **Tidy extra spaces &amp; blank lines** | Trims trailing whitespace per line and collapses 3+ consecutive blank lines outside fenced code blocks before send. |
| **Voice call timer &amp; alone alert** | Tracks active voice session duration and alerts when everyone else leaves the voice channel. |

---

## Facebook (com.facebook.katana)

<img src="https://publicmetadata.co.uk/com.facebook.katana" width="48" height="48" alt="">

**Supported versions:** `589.0.0.103.55`

| Patch | Details |
|---|---|
| **AMOLED pure black dark theme** | Maps Facebook dark gray surfaces in res/values*/colors.xml to pure #000000 OLED black at patch time while preserving Light Mode. |
| **Allow screenshots on restricted screens** | Clears Facebook-imposed FLAG_SECURE window restrictions when enabled (never overrides your own X0R Recents Shield, opt-in). |
| **Biometric/PIN lock &amp; Recents shield** | Protects Facebook with BIOMETRIC_STRONG + PBKDF2-100k PIN lock (BOOT_COUNT tamper-proof lockout) and FLAG_SECURE Recents Shield (opt-in). |
| **Block Instant Games ads** | Rejects interstitial, banner, and rewarded ad requests in Facebook Instant Games' Quicksilver bridge with standard ADS_NO_FILL responses. |
| **Block ad prefetch &amp; Audience Network** | Stops all 7 background WorkManager ad-prefetch and on-device ML ad-ranking jobs to save battery and mobile data. |
| **Block ad telemetry &amp; Advertising ID** | Stops AdsScreenshotController, AppInstallTracker, LatStatusJob, PrivacySandbox jobs, ad-ID mutation senders, and returns a null row from AttributionIdProvider. |
| **Block background-return feed refresh** | Prevents Facebook from discarding your scroll position and auto-refreshing the News Feed when returning from background. |
| **Block promotional notifications** | Suppresses noisy promotional push notifications (trending videos, memories, PYMK, highlights, registration nags) by NotificationType while keeping messages, comments, friend requests, and login alerts. |
| **Block screenshot &amp; recording detection** | Blocks Facebook's shared ScreenshotContentObserver and Android 14/15 screen-capture &amp; screen-recording callbacks app-wide (API 26-safe). |
| **Coexist with Meta apps &amp; restore trust** | Renames shared Meta permissions (FB_APP_COMMUNICATION &amp; ACCESS) so Messenger/Lite stay installable, restores re-signed own-UID self-trust (PackageSigners + FBNS), and skips MprotectCode/InitCrashLoopMitigation on x86 translated hosts. |
| **Disable Audience Network** | Disables all 5 Audience Network IPC components in AndroidManifest.xml and intercepts AudienceNetworkRemoteAPIsSetup so Facebook stops serving ads inside other apps. |
| **Disable Play Store updates** | Raises manifest versionCode to Int.MAX_VALUE so Google Play never offers conflicting updates while restoring the real versionCode inside Facebook (opt-in). |
| **Don't save search history** | Prevents Facebook from saving typed queries and opened profile visits to your search history and Recent list. |
| **Don't send reel watch history** | Blocks FbShortsSeenStateMutation, SfdVideoPositionWatchedMutation, view-time beacons, and media_playback_compound Falco events. |
| **Floating X0R pill &amp; double-back guard** | Adds a draggable in-window frosted 'X0R' quick-access pill (zero overlay permission) plus a root-only double-Back exit guard on FbMainTabActivity. |
| **Following feed on Home** | Replaces ranked top_stories Home feed requests with chronological most_recent posts from people, groups, and Pages you follow (opt-in). |
| **Hide Memories &amp; Throwback cards** | Removes On This Day / Throwback promotional memory cards from the News Feed (opt-in). |
| **Hide Meta AI &amp; AI summaries** | Hides Meta AI feed cards and AI prompt units (XFBFBImplicitMetaAIFeedUnit) across the News Feed. |
| **Hide Meta AI comment summaries** | Removes Meta AI comment summaries from the top of comment sheets and inline below posts via plugin socket filtering. |
| **Hide Reels in news feed** | Removes inline Reels short-video shelves inserted between friends' posts in the Home News Feed. |
| **Hide Stories tray in feed** | Hides the top Stories tray (StoriesTrayFeedUnit / DiscoverFeedUnit) in the News Feed for a minimal posts-only layout (opt-in). |
| **Hide carrier data banners** | Hides Facebook Flex carrier Data mode and Free mode banners at the top of the feed (opt-in). |
| **Hide chat read receipts** | Prevents in-app Facebook chats from sending Mailbox markAsReadThreadWithThreadIdentifier receipts while returning a valid future. |
| **Hide posts by custom keywords** | Filters News Feed posts matching custom comma-separated keywords configured live inside Facebook X0R Aurora Hub (opt-in). |
| **Hide reel interest prompts** | Suppresses 'Are you interested in this reel?' overlay bumper prompts interrupting Reels playback. |
| **Hide seen posts** | Remembers scrolled-past posts locally for 7 days via ViewportLoggingHandler's dwell gate and drops them on News Feed reloads (opt-in). |
| **Hide sponsored posts (Feed)** | Filters Sponsored, Promotion, and FBMultiAdsFeedUnit edges cleanly at the shared GraphQLFeedUnitEdge funnel without leaving blank gaps. |
| **Hide sponsored profile posts** | Removes sponsored ads inserted between posts on user profiles and Pages using schema-invariant GraphQLStory sponsored_data lookup. |
| **Hide sponsored stories** | Removes sponsored ad cards from the Stories viewer across all four verified bucket insertion sources without touching friends' stories. |
| **Hide suggested &amp; PYMK posts** | Hides 'Suggested for you', Groups You Should Join, Quick Promotions, and People You May Know rows from the News Feed. |
| **Hide tab badges** | Clears red dots and numeric counters across Facebook tabs, the launcher app icon badge, and the profile switcher badge (opt-in). |
| **Hide the Get Messenger card** | Hides the 'Get the Messenger app' upsell banner card at the top of in-app Facebook Chats. |
| **Hide the Reels tab dot** | Clears the unread red dot and counter badge on the Reels/Video navigation tab while leaving other tabs untouched. |
| **Hide typing indicator** | Hides typing indicators in in-app Facebook chats and comment boxes via Mailbox setter and Redex-annotated typing runnables. |
| **Install beside stock Facebook (Clone)** | Renames package (default com.facebook.katana.x0r), all Facebook-owned permissions, all 31 provider authorities, task affinities, push categories, launcher label, and DEX authority literals for side-by-side coexistence with preinstalled stock Facebook.<br><sub>Options: Clone package name, Clone app label</sub> |
| **Keep post dates** | Disables Facebook's rotating subtitle experiment under poster names so post dates stay consistently visible instead of turning blank. |
| **Liquid glass floating tab bar** | Styles FbMainTabActivity's bottom navigation bar as a frosted liquid-glass capsule without breaking navigation layout (opt-in). |
| **Longer music on photo stories** | Extends music clips added to photo Stories from 15 seconds up to 30 seconds. |
| **OLED night dimmer &amp; 120Hz refresh** | Adds an in-window warm/dim OLED comfort filter (with optional dusk-to-dawn auto-night, zero overlay permission) plus 120Hz display refresh selection. |
| **Open web links in external browser** | Redirects external web links launched in BrowserLiteDIActivity &amp; BrowserLiteActivity directly to Android's default browser with tracking removed. |
| **Original quality chat media** | Sends JPEG photos and videos up to 25 MB in in-app Facebook chats without re-compression via DefaultMediaTranscoder. |
| **Sanitize shared links (strip tracking)** | Unwraps l.facebook.com redirects and strips mibextid, extid, sfnsn, fbclid, and utm_* tracking parameters from copied or shared links. |
| **Save files to Downloads** | Routes PDFs and documents downloaded from posts into Android's public Downloads folder instead of Facebook's hidden private directory. |
| **Settings menu** | Adds the Aurora X0R v2 Facebook X0R Settings Hub with bilingual VI/EN UI, 14 themes, Bento Ring Gauge, Quick Profiles + Undo, PIN/Dimmer/Keyword controls, EXTRA_IS_SENSITIVE JSON Backup, internal Deep Link (zaxor-facebook://settings), Launcher Shortcut, CrashGuard &amp; SecureDirectoryStream Cache Cleaner. Base dependency for all Facebook X0R patches. |
| **Show View profile on Marketplace sellers** | Forces the contextual_view_header_enabled MobileConfig flag true so every Marketplace seller page shows the View profile button. |
| **Skip location prompts** | Suppresses Facebook's full-screen Location Services promotional interstitial while preserving manual GPS features. |
| **Stop update prompts** | Blocks Facebook's in-app update prompts, Meta App Manager force-sync pushes, and chat app_max_version update nags. |
| **Tag suggestions only after @** | Suppresses implicit friend-tag popups while typing ordinary words in posts and comments while keeping explicit @mentions intact. |
| **Turn off blinding HDR brightness** | Clamps Window.setColorMode(COLOR_MODE_HDR) and Window.setDesiredHdrHeadroom(&gt;1.0f) so HDR Reels and videos stop blinding your screen. |
| **Turn off haptics** | Silences Facebook's in-app View haptic feedback and Vibrator effect pulses while preserving system keyboard and phone vibrations. |
| **Upload Stories in HD** | Requests high video upload quality instead of standard when publishing videos to your Facebook Story. |
| **Use the phone's emoji** | Renders text and chat emoji using your device's system emoji font instead of Meta's bundled typeface and remote big-emoji PNGs. |
| **View stories anonymously** | Prevents Facebook from sending DirectSeenMutation story-view reports and fb_stories_visit_profile events so you stay off viewers lists. |

---

## Google Maps (com.google.android.apps.maps)

<img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="48" height="48" alt="">

**Supported versions:** `26.49.00.1032234246` `26.47.00.1022347503` `26.44.06.1006895251`

| Patch | Details |
|---|---|
| **1-tap driving profiles** | Adds 1-tap curated driving presets (Daily Commute, Night Driver, Privacy Shield, Pure Stock) directly inside the Zaxor Maps Customization Hub. |
| **120 refresh rate** | Lifts the 60 Hz limit Maps puts on itself, on the app and on the map, so it can run at your screen's full refresh rate (such as 120 Hz). Uses more battery, most of all while navigating. Off by default: switch it on on the Customization screen. |
| **Account sheet cleanup** | Removes the "More from this app" label from the account sheet, and keeps the sheet open when you come back from Settings or Customization or tap "Your profile", instead of dropping back to the map. |
| **Add microG-RE support** | Signs in to your Google account through microG-RE (MicroG-RE or ReVanced GmsCore), keeping the name from Change app name. Not for root installs; for original microG, use Add original microG support. |
| **Add original microG support** | Signs in through original microG on ROMs with signature spoofing. Keeps Maps' own package name; allow signature spoofing for it. |
| **Allow Morphe YouTube Music mini player** | Redirects Maps' built-in YouTube Music navigation mini-player to your modded YouTube Music package (Morphe / ReVanced / RVX) with clean scoped &lt;queries&gt; package visibility.<br><sub>Options: YouTube Music package name</sub> |
| **Allow offline maps over mobile data** | Adds a live Customization toggle to bypass the Wi-Fi-only lock when downloading or updating offline map areas over 4G/5G mobile data (off by default). |
| **Always show map scale bar** | Keeps Maps' distance scale bar permanently visible instead of auto-fading after zoom gestures. Live-toggleable in Customization. |
| **Android Auto options** | Adds an Android Auto page to the Customization screen: satellite view in the car, restoring satellite view on startup, and keeping your navatar on car screens. All three are read live, so changing one takes effect without repatching, and Maps' own settings stay the fallback. Nothing here changes Maps' entitlements or downloads extra content. |
| **Android Auto template-only app** | Optional: declares Maps strictly as an Android Auto navigation (template) app and removes legacy projection intent filters that can cause some head units to fall back to messaging. |
| **Android Auto travel modes &amp; crash guard** | Allows driving and two-wheeler routes on Android Auto without mode-mismatch errors, adds an optional motorcycle (two-wheeler) default switch, and guards re-signed builds against the private CarConnectionHandler SecurityException crash. All three options are live-toggleable in Customization. |
| **Any media app** | Navigation's Default media app (Settings &gt; Navigation) offers every music and podcast app that works with Android Auto, such as Poweramp, also where Google switches media controls off. YouTube Music and Spotify only connect to Google's own Maps. |
| **Avoid Flock cameras** | Steers driving directions around Flock cameras: when Google's route passes one, a camera-free way is worked out with BRouter, an OpenStreetMap router, and Maps asks Google again for a route through it, so Google still times and navigates the trip, and keeps it through reroutes. A detour longer than half again the distance is dropped. Off until turned on in Waze &amp; external data source, with Flock cameras; your route's start and end go to brouter.de. Trips with stops are left as they are. |
| **BYD EV battery &amp; range on navigation card** | Optional: appends your BYD EV's live battery percentage and remaining electric range (from byd-open-remote) to the navigation card status line on phone and Android Auto. Toggleable in Customization. |
| **BYD dead-reckoning motion sensors** | On BYD DiLink 3 head units lacking an uncalibrated gyroscope, bridges the car's fixed smi230 IMU into Google Maps' inertial dead-reckoning stage for smoother tunnel/low-GPS tracking. Automatically inactive on non-BYD devices; toggleable in Customization. |
| **Battery thermal &amp; overheat shield** | Displays live battery temperature and % in the HUD while Maps is open and optionally caps window brightness automatically when phone temperature exceeds 40–46 °C on sunny vehicle mounts. |
| **Better offline maps** | Reworks the offline area picker: zooming out really selects more instead of being shrunk to Google's size cap, the box can be resized by dragging its edges and corners, a large area is split into several downloads whose true total size is shown, and areas already downloaded are drawn on the map. Can be turned off on the Customization screen. |
| **Biometric &amp; PIN app lock** | Adds an optional biometric / device-PIN lock with configurable re-lock timeout to protect saved places, Home/Work addresses, and timeline. Safely bypassed if no device screen lock is set (off by default). |
| **Black theme** | AMOLED-black theme. Pins Maps' own dark mode and its separate navigation colour scheme, and remaps colour resources, drawable fills and draw-time paints so no surface is left grey. |
| **Blue pin** | Chromium-coloured flat map pin on every in-app product logo and the search bar's leading icon. |
| **Brightness boost &amp; night dimmer** | Adds per-window outdoor brightness boost (75%–100%) for sunny mounts and an optional AMOLED night dimmer overlay (20%–75%) for glare-free night driving without extra permissions (off by default). |
| **Bypass Play Services checks** | Makes Maps' bundled Play services signature and availability checks always pass, so it runs re-signed and with Play services disabled or absent, and lets it load tiles, search and routing by sending Google's own package and certificate in the identity headers the Maps backend checks. Where Play services rejects the re-signed app, Maps degrades instead of crashing. Also skips Google's "isn't Play Protect certified" page, and with no Play services at all uses Android's own Cronet so the map still loads. |
| **Bypass in-app update prompts** | Suppresses Google Play Core in-app update checks and forced upgrade banners so patched Maps stays quiet without Play Store update nag loops. Live-toggleable in Customization. |
| **Change app name** | Sets the launcher and app-switcher name, with a choice of launcher icon styles on light or dark backgrounds.<br><sub>Options: App name, App icon</sub> |
| **Change package name** | Installs alongside stock Google Maps under its own package name. On by default, because stock Maps comes built into most phones and cannot be replaced by a patched copy.<br><sub>Options: Package name</sub> |
| **Change version code** | Raises android:versionCode in AndroidManifest.xml (default 2147483647) to prevent Google Play Store or Aurora Store from overwriting your patched Maps build. [Opt-in]<br><sub>Options: Spoofed versionCode</sub> |
| **Clean shared Maps links** | Automatically strips tracking parameters (g_st, entry, coh, g_ep, utm_*, etc.) from outgoing Google Maps share links before opening Android's share sheet. Toggleable live in Customization. |
| **Cockpit night-vision &amp; tunnel auto-dimmer** | Extends Screen Comfort with Warm Amber and Cockpit Red night-vision tints plus an ambient light sensor (&lt; 15 lux) Tunnel Auto-Dimmer for glare-free highway and tunnel driving. |
| **Custom UI display density (DPI)** | Adds an independent UI density scale selector (80%–125% DPI) in Customization so you can show more map canvas or enlarge controls on car/tablet displays without changing system DPI (Auto by default). |
| **Custom UI font scale** | Adds an independent font size selector (85%–145%) in Customization so street names, turn cards, and menus stay readable on car/motorcycle mounts regardless of system font size (Auto by default). |
| **Customization screen** | Adds a Customization row under Settings on the account sheet, with switches for the patches here that can be turned back off inside the app. |
| **Debug log export** | Optional: adds a Diagnostics row in Customization to save the last 60 seconds of Maps logs as a ZIP archive via Android's document picker. |
| **Device certification fix** | Skips Google's uncertified-device lockout screen (UncertifiedDeviceActivity) so Maps stays usable on custom ROMs, Chinese firmware, and uncertified Android head units. |
| **Digital compass &amp; parked-car radar** | Adds an offline stationary digital compass (Sensor.TYPE_ROTATION_VECTOR) and straight-line Parked-Car Radar pointing directly back to your saved parking spot from Live HUD and Customization. |
| **Disable Live Update notification** | Adds a live Customization toggle to stop Google Maps from requesting Android 15/16 promoted Live Update notifications, keeping a standard ongoing navigation notification (off by default). |
| **Disable UI haptics toggle** | Adds a live Customization toggle to disable haptic feedback vibrations in Google Maps (off by default; preserves normal haptics when disabled or Master Paused). |
| **Disable surveys &amp; shake feedback** | Suppresses HaTS satisfaction survey popups and accidental shake-to-send-feedback dialogs on rough roads or mounts. Live-toggleable in Customization. |
| **Disable video autoplay in places** | Prevents videos in place details from auto-playing to save mobile data and battery. Live-toggleable in Customization and respects Master Pause. |
| **Ditto 3D navigation vehicle** | Optional: adds an animated Ditto to the 3D vehicles picker during navigation (offers a one-time download of the Pokémon X/Y Ditto model archive on first launch). |
| **Double-back to exit** | Adds an optional Customization toggle requiring two Back presses within 2 seconds at Maps' root screen before exiting, preventing accidental exits while driving (off by default). |
| **Driving fatigue &amp; break guard** | Tracks continuous moving time offline (45/60/90/120 min presets) and displays an unobtrusive in-window rest-break banner with 1-tap snooze and automatic reset after stopping. |
| **EV arrival battery icon** | Draws EV arrival battery estimates as a color-coded horizontal battery pill with the percentage inside (green, amber, or red by level). Toggleable in Customization. |
| **Elevate right navigation buttons** | Elevates the right-side navigation buttons (Search, Sound, Report, Media) above the media player and bottom sheet during portrait turn-by-turn navigation. Toggleable and adjustable (dp) live in Customization.<br><sub>Options: Default elevation (dp)</sub> |
| **ElevenLabs voice for navigation** | Speaks navigation instructions with an ElevenLabs AI voice. Adds an "ElevenLabs voice" entry in Maps' Navigation Settings (Sound &amp; voice) and Customization Hub for API key, voice, and model. Falls back seamlessly to System TTS or Google's voice when disabled, unconfigured, or offline. |
| **Emergency SOS location card** | Adds a 1-tap offline high-contrast Emergency SOS Coordinate Card (Lat/Lng, DMS, Plus Code, altitude, accuracy, battery %) with instant Copy and SMS/App Share inside the HUD and Hub. |
| **Expand short Maps links** | Expands https://maps.app.goo.gl/... short links directly over HTTPS so shared Google Maps links open without Google Play Services or Firebase Dynamic Links. Toggleable in Customization and respects Master Pause. |
| **Find Hub people on Android Auto** | Optional: shows people sharing their location with you (Find Hub) on the Android Auto map with high-res profile photo pins (for signed-in / microG builds).<br><sub>Options: Photo pin size</sub> |
| **Flock cameras** | Puts Flock and other license plate reader cameras on the map, from OpenStreetMap -- the cameras DeFlock's volunteers map -- and chimes and shows a note when one is coming up ahead. Off until turned on in Waze &amp; external data source, a row on the account sheet, because it downloads the ones near you from an OpenStreetMap server, over the same area as the speed cameras. |
| **Follow playing media** | Navigation's media controls show what an app is playing, also apps that refuse Maps such as Pocket Casts and TIDAL. Needs notification access (Customization), not on root mount installs. |
| **GPX trip recorder &amp; coordinate toolkit** | Adds an offline GPX 1.1 trip recorder with SAF .gpx export plus Google Plus Codes, DMS coordinates, and 1-tap external map handoff (OsmAnd, Organic Maps, Waze) in the GPS HUD &amp; Customization. |
| **Hide Ask Maps &amp; Gemini search promos** | Disables Ask Maps and generative AI search opt-in prompts inside Google Maps. Live-toggleable in Customization and respects Master Pause. |
| **Hide Live View AR button** | Adds a Customization toggle to hide the AR Live View / Lens camera button from the Google Maps search bar for a cleaner map UI (off by default). |
| **Hide ads and clutter** | Hides promoted map pins (on the map, in search results and along a route) and "Sponsored" search results, Gemini's AI summaries ("Know before you go" and the review summary), the row of businesses under an address on its place sheet, the home tab's Explore feed and the Explore / Contribute / You tabs. Each can be switched back on on the Customization screen. |
| **Hide map watermark** | Adds a Customization toggle to hide the floating Google watermark logo on the map canvas (off by default; live-toggleable and respects Master Pause). |
| **Hide screenshot share sheet** | Stops Maps from opening its share sheet when you take a screenshot, restoring system scrolling screenshots. Toggleable in Customization. |
| **Home and Work shortcuts** | Adds Home and Work shortcut chips beside Maps' category carousel for one-tap routing from Offline saved places, with clean Back navigation. Toggleable at runtime in Customization. |
| **Keep screen awake** | Adds a live Customization toggle to keep the screen awake while viewing Google Maps (even outside active turn-by-turn navigation). Uses standard FLAG_KEEP_SCREEN_ON (off by default). |
| **Label search suggestions** | Shows matching local Home, Work, custom labels, saved places (by name, note, or category), and recent places above Maps' search suggestions as you type — case/accent-insensitive and 100% on-device. Toggleable at runtime in Customization. |
| **Legacy icon** | Uses the flat multicolour pin Maps had before the 2025 gradient icon as the launcher icon and on the screen Maps opens with. With Add microG-RE support, microG's C sits in the pin's circle. |
| **Light map** | Adds a Customization switch that keeps the map light while Maps' menus are dark. |
| **Live GPS speed &amp; compass HUD** | Adds a draggable Live GPS HUD overlay (speed in km/h or mph, compass bearing, altitude, GPS accuracy, and one-tap coordinate/OSM copy) visible outside and during navigation. Off until enabled in Customization. |
| **Live mobile speed cameras (Blitzer.de)** | Adds live mobile speed traps and radar alerts from Blitzer.de/Atudo directly into Maps' speed camera overlay and audio chime system. Off until enabled in Customization (Safety Cameras). |
| **Location provider toggle** | Adds a Location source choice to the Customization screen: Android's own location providers, microG-RE's or Google Play services' fused provider. With Android, neither is ever asked for a location. A source that is missing or disabled is never used, so location keeps working without it. Also keeps the network (Wi-Fi/cell) provider registered when no fused provider answers, instead of GPS only, so a fix does not go stale indoors.<br><sub>Options: Default to Play services location</sub> |
| **Map region** | Adds a Customization option to pick the country the map's names and borders are shown for. |
| **Media panel can be closed** | Navigation's media button stays above the media controls, so they can be closed again; the lowered sheet ends right below them and the row of media apps scrolls. |
| **Native navigation for any Android Auto host** | Shows Maps' own car interface, as in Google's Android Auto, on any Android Auto compatible host: Google's Android Auto and community hosts such as DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AndroidAuto and AARE. Maps draws its map, turn and ETA cards, buttons, search, settings and route panels itself; the host shows the screen, passes touches through and supplies its keyboard for typing. |
| **Navigation TTS warmup &amp; synthesized speech** | Pre-warms the TTS engine on Maps startup so early spoken directions don't drop, and prefers synthesized street-name speech while keeping canned fallback. Toggleable in Customization and respects Master Pause. |
| **Navigation audio channel &amp; BYD routing** | Routes spoken directions to BYD DiLink's dedicated navigation stream (14) automatically on BYD head units, and lets phone users choose a separate audio channel (Alarm / Notification / Voice Call / Stock) in Customization to control navigation volume independently from music. |
| **Navigation vehicle in all travel modes** | Shows your chosen 3D driving vehicle while navigating on foot, by bike, two-wheeler, taxi, or transit instead of the plain blue arrow. Toggleable live in Customization. |
| **Offline GPX waypoint importer** | Parses GPX &lt;wpt&gt; and &lt;trkpt&gt; waypoints from clipboard or pasted text completely offline and launches any waypoint directly in Google Maps. |
| **Offline quick waypoint &amp; place notes** | Save up to 100 private offline GPS waypoints with notes directly from the HUD or Hub with 1-tap navigation and copy, strictly excluded from portable JSON backups. |
| **Offline saved places** | Save places without a Google account, kept only on the phone: Save opens Maps' own "Place saved" sheet (Want to go, Travel plans, Starred places, Favorites, your own lists, a note), and a "Local saved" row on the account sheet rebuilds Maps' You tab -- your recent places, your lists and labels (Home, Work, your own) -- with export and import (backup file, KML, Google Takeout's saved lists and Saved Places.json, several files or the whole Takeout .zip at once). It also has a Timeline: where the phone has been, grouped into days and visits, kept only on the phone, with GPX export. Recording is off until switched on there; it shows a notification while it runs. With Add microG-RE support, Maps' own Save keeps syncing to your account and Local saved instead copies the account's saved lists to the phone (Pull from Google account). |
| **Open external map links** | Lets Google Maps open Apple Maps, OpenStreetMap, Waze, Bing Maps, and Plus Codes links directly by translating them offline into geo: URIs (zero network calls; respects Master Pause). |
| **Orientation lock &amp; immersive mode** | Adds live screen orientation lock (Portrait, Landscape, Reverse Landscape, Full Sensor) and edge-to-edge immersive fullscreen mode on MapsActivity (off by default). |
| **Parking spot saver &amp; timer** | Adds an offline parked-car pin saver with floor/bay notes, meter countdown badge in the Live GPS HUD, and one-tap walk-back directions (never uploaded or exported in backups). |
| **Personal speed limit alert** | Offline configurable personal speed ceiling (40–120 km/h) with Live HUD red flash warning and optional audible chime cooldown for highways and motorbikes without needing online speed-limit data. |
| **Picture-in-picture toggle** | Adds a live Picture-in-picture ON/OFF switch in Customization. Turn it off so navigation does not open a floating mini window when leaving Maps (default ON, matching stock Maps). |
| **Pokémon GO auto-catcher stats** | Optional: shows your Pokémon GO auto-catcher's catches, spins, and runaways in a compact draggable card over the map (requires standard Android notification access when Pokémon GO is installed). |
| **Power saving mode** | Brings the Pixel-only power saving mode to every phone: while driving with navigation, press the power button and Maps shows only key information such as the next turn on a black screen. Turn it on or off in Settings &gt; Navigation &gt; Power saving mode. Pixels that have it built in keep Google's own version unless Power saving mode is turned on in Power Saving Options, a row on the account sheet under Customization, which also has: a navigation button that opens the power saving screen without locking the phone, switching to it by itself when idle, a speedometer on it, a lower frame rate, and its black map in navigation or all over Maps. |
| **Proxy** | Adds a Proxy screen to Customization that sends Maps' own traffic, map data included, through an HTTP proxy -- for example Orbot's (127.0.0.1:8118) to use Tor. Map data never falls back to a direct connection: if the proxy stops, Maps stops loading. Needs a recent Play services network engine (Cronet); Maps warns when it cannot take the proxy. |
| **Receive alerts from a third-party application** | Receives road alerts, current speed, speed limits and average-speed zones from a third-party application through an extendable provider interface, and shows them as map pins, car pills, chimes and voice. Today it supports the patched Waze (De-Waze) and Flitsmeister from Dutch App Patches (gitlab.com/johninnld/nl-morphe-patches), plus bearinmind's Waze Share alerts with Maps feed; further providers can be added. Choose a provider in Waze &amp; external data source; external data is off by default. Updated patched providers start silently and are monitored while Maps is in use. Complete provider setup and location permissions once. |
| **Recents &amp; screenshot privacy shield** | Adds live privacy shield modes to blank Maps' thumbnail in Android Recent Apps (keeping screenshots working on Android 13+) or enable full FLAG_SECURE screenshot blocking (off by default). |
| **Rectangle shapes** | Squares off rounded corners across the UI, including the two round navigation buttons. |
| **Remove permissions** | Removes permissions that only serve Google-account features or Google's data collection: background location, physical activity, contacts, microphone (voice search stops working), camera (Lens and Live View stop working), car speed, advertising ID, push messages and Google services settings. Left out with Add microG-RE support, whose account features need them. |
| **Remove sign-in prompts** | Removes Google's sign-in prompts: the first-launch "Make it your map" page, the search screen's "Tired of typing?" card and the account sheet's "Sign in" pill. Tapping "Your profile" (or the pill, where it still shows) answers with a "Can't sign in" toast instead of nothing. With Add microG-RE support, which signs in, only the first-launch page and the card go. |
| **Remove telemetry** | Points the Firebase Installations and Play services compliance check-ins at an unresolvable host, stops every ad impression and click ping from being sent, and deregisters Google's logging, performance-monitoring, survey and Location History libraries and the on-device federated-learning services. With Add microG-RE support, Firebase Installations and Location History are left alone, so Timeline, account sync and push messages keep working. |
| **Review counts in navigation search** | Places found while navigating show their review count next to the rating. |
| **Scheduled auto night dimmer** | Automatically activates the AMOLED night dimmer overlay only during your configured evening/night schedule (e.g. 19:00–06:00) and disables it during daytime (off by default). |
| **Show all map icons while navigating** | Keeps place icons (restaurants, shops, gas stations) and your pins (Home, Work, saved places, Find Hub people) on the map during navigation on phone and Android Auto. Toggleable in Customization. |
| **Speed cameras** | Chimes and shows a note when a speed or red light camera is coming up ahead, and puts the cameras on the map, from OpenStreetMap. Off until turned on in Waze &amp; external data source, a row on the account sheet, because it downloads the cameras near you from an OpenStreetMap server -- an area you choose there, about 25 to 175 km across. |
| **Speeding chime** | Plays a chime when your speed passes the speed limit during navigation, as Waze does. Maps itself only turns its speedometer red. When it chimes is chosen in Waze &amp; external data source, a row on the account sheet. |
| **Spoof Play Store installer** | Reports com.android.vending (Google Play Store) to Maps' internal installer checks so sideloaded installs avoid non-Play degradation paths. Live-toggleable in Customization. |
| **Trim account menu** | Removes Your Timeline, Location sharing, Your data in Maps and Help &amp; feedback from the account sheet. Left out with Add microG-RE support, whose account features need them. |
| **Trip computer &amp; fuel/EV cost estimator** | Tracks live trip distance, average/max speed, and estimated fuel (L/100km) or EV energy (kWh/100km) cost in VND/USD/EUR completely offline inside the HUD and Customization Hub. |
| **Trust user certificates** | Updates network_security_config to trust user-installed CA certificates (with overridePins) for HTTPS debugging proxies, AdGuard HTTPS filtering, or enterprise CAs without root. [Opt-in] |
| **Unlock 3D buildings in navigation** | Unlocks the 3D buildings layer and Navigation Settings toggle during turn-by-turn navigation even when disabled by server-side flags. Toggleable in Customization. |
| **Unlock speed limits setting** | Prevents Maps from hiding the native Speed Limits toggle inside Navigation Settings in restricted regions or fresh non-GMS installs. Live-toggleable in Customization. |
| **Unlock speed-cam full audio &amp; alert options** | Unlocks Maps' native Navigation Alert Options menu and full spoken speed-camera audio alerts globally regardless of server region flags. Live-toggleable in Customization. |
| **Use the system voice for navigation** | Uses the phone's selected text-to-speech engine (e.g. DriveDeck, Sherpa-ONNX, Samsung TTS) for Maps navigation instead of requiring Google TTS. Toggleable at runtime in Customization (off by default); coexists cleanly with ElevenLabs voice. |
| **VietMap Live, WYN &amp; Waze Mod companion setup** | Connects live non-root VIETMAP LIVE speed-limit &amp; camera alerts via Android's official AppWidgetHost (zero root, zero VietMap patching, zero QUERY_ALL_PACKAGES) and detects installed WYN Auto, Waze Mod, and xADAS alert providers in Customization. |
| **Virtual GPS &amp; location privacy** | Adds optional in-app Privacy Jitter (±250 m to ±2 km) and Teleport Pin modes inside Maps without root or Android Mock Location settings. Starts OFF in Customization. |
| **Zoom controls in navigation** | Adds +, − and reset tiles during turn-by-turn that change the navigation zoom while the camera keeps following the car. |

---

## Google Photos (com.google.android.apps.photos)

<img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="48" height="48" alt="">

**Supported versions:** `8.3.0.1035852144`

| Patch | Details |
|---|---|
| **120Hz high refresh rate** | Negotiates the highest supported display refresh mode (90Hz/120Hz/144Hz) on every Google Photos window for ultra-smooth gallery scrolling. |
| **AMOLED pure black dark theme** | Makes Google Photos dark theme surfaces, bars, and gallery viewer backdrops pure #000000 while keeping Light Mode untouched (adapted from rushiforai GPL-3.0). |
| **Biometric &amp; PIN app lock** | Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout, opaque veil, and Android 13+ Predictive Back trap. |
| **CrashGuard &amp; redacted logs** | Installs CrashGuard Safe Mode and PII-redacted diagnostic logging (automatically stripping OAuth tokens, emails, and cookies) inside Photos X0R. |
| **Custom app name** | Changes Google Photos' launcher display label in AndroidManifest.xml (default: Photos X0R).<br><sub>Options: Custom application label</sub> |
| **Disable Play Store auto-updates** | Suppresses Google Play in-app update checks and version upgrade nags on patched Photos X0R builds. |
| **Disable haptic feedback** | Suppresses View haptic taps and Vibrator pulses across Google Photos interactions. Toggleable live in Photos X0R. |
| **Double-back exit guard** | Requires pressing Back twice within 2 seconds on the Home gallery before exiting (supports Android 13+ Predictive Back). |
| **EXIF &amp; GPS privacy scrubber** | Adds the EXIF Privacy Lab inside Photos X0R to inspect and losslessly strip GPS coordinates, camera metadata, XMP, IPTC, and post-EOI trailers from JPEG photos via Android SAF. |
| **Enable DCIM folders backup control** | Unlocks individual cloud backup toggles for Camera and every other DCIM subfolder (opt-in; toggleable live in Photos X0R; adapted from De-Vanced GPL-3.0). |
| **Fix DCIM folder classification** | Clears forced LocalMedia inCameraFolder classification for full manual DCIM folder backup control (opt-in; toggleable live in Photos X0R; adapted from rushiforai GPL-3.0). |
| **Fix selected account persistence** | Prevents Google Photos from clearing the selected Google account after cold start when running under MicroG-RE (toggleable live in Photos X0R; adapted from ReVanced/De-Vanced GPL-3.0). |
| **Floating X0R quick-access pill** | Shows a draggable frosted 'X0R' quick-access pill inside Google Photos with persisted coordinates (zero overlay permission). |
| **GmsCore / MicroG-RE support** | Routes Google Play Services bindings, permissions, push actions, and certificate verification through MicroG-RE (app.revanced.android.gms) for non-root installs (adapted from bearinmindcat &amp; ReVanced GPL-3.0). |
| **Hide AI &amp; Gemini tools** | Hides Ask Photos, Gemini, Help me edit, Magic Editor, Remix, Photo-to-Video and generative Create tools (toggleable in Photos X0R; adapted from bearinmindcat GPL-3.0). |
| **Hide Google One &amp; storage promos** | Hides Google One upgrade offers, backup nags, winback banners, and the account menu storage upsell card (toggleable live in Photos X0R). |
| **Hide Memories &amp; Creations nags** | Suppresses 'Try this' launch promos, Create tab stamps, and intrusive memory feature tooltips while preserving legal and storage-full alerts. |
| **Hide print &amp; photo-book offers** | Blocks photo-book, canvas, mug and retail print store upsell banners inside Google Photos. |
| **Independent local media scanner** | Relaxes ContentResolverWrapper local read permission bottlenecks so Google Photos reliably discovers local media folders without root (toggleable live in Photos X0R; adapted from hmy0901 GPL-3.0). |
| **Install beside stock Photos (Clone)** | Renames package name, all provider authorities (including Samsung media-sync and Locked Folder), permissions, task affinities, and internal DEX literals so Photos X0R installs side-by-side with system Google Photos.<br><sub>Options: Clone package name</sub> |
| **Keep screen on in viewer** | Keeps the display awake with owned FLAG_KEEP_SCREEN_ON while inspecting full-screen photos and videos. |
| **Lift 200 MiB local file cap** | Raises legacy 200 MiB (209,715,200 B) client-side file size limits to 10 GiB for large high-bitrate local videos (adapted from hmy0901 GPL-3.0). |
| **OLED night comfort dimmer** | Adds an adjustable (0-65%) warm-amber or pure-dim touch-passthrough night filter with optional 20:00-06:00 dusk-to-dawn scheduling. |
| **Only DCIM/Camera counts as Camera** | Only DCIM/Camera is treated as Camera roll so screenshots and third-party DCIM subfolders can be backed up selectively (toggleable live in Photos X0R; adapted from lokesh-sparrow GPL-3.0). |
| **Privacy recents shield** | Blanks Google Photos thumbnails in Android Recents and prevents unauthorized captures using owned per-window FLAG_SECURE. |
| **Remove telemetry &amp; analytics** | Deregisters Clearcut/Primes/Surveys Phenotype libraries, disables Cronet &amp; Firebase Analytics, removes AD_ID permission, redirects HaTS survey hosts to .invalid, and blocks GrowthKit promo startup (adapted from bearinmindcat GPL-3.0). |
| **Sanitize shared links** | Automatically strips tracking parameters (utm_*, fbclid, gclid, si, igsh) from outgoing share links when sharing from Google Photos. |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Photos X0R' Aurora X0R v2 control hub accessible via the floating X0R pill, launcher shortcut, and zaxor-photos://settings deep link with live ON/OFF switches, search, Quick Profiles, EXIF Privacy Lab, MicroG-RE Guide, Cache Cleaner, Diagnostics, and JSON Backup.<br><sub>Options: Default settings language</sub> |
| **Storage &amp; cache cleaner** | Adds an NIO symlink-safe cache analyzer and cleaner inside Photos X0R that clears temporary cache without ever touching user photos. |
| **Viewer brightness boost** | Automatically boosts screen brightness (configurable 40-100%) inside Google Photos full-screen photo/video viewer and restores system brightness on exit. |

---

## Instagram (com.instagram.android)

<img src="https://publicmetadata.co.uk/com.instagram.android" width="48" height="48" alt="">

**Supported versions:** `457.0.0.55.73`

| Patch | Details |
|---|---|
| **AMOLED night dimmer and blue filter** | Adds a touch-transparent sub-1% night dimming overlay and optional warm amber filter for dark rooms. [Toggle in Settings: Live] |
| **Allow landscape and split-screen** | Enables multi-window resizing in AndroidManifest and routes Activity.setRequestedOrientation(int) so forced portrait locks relax when enabled. [Toggle in Settings: Live] |
| **Allow screenshots everywhere** | Routes Window.setFlags/addFlags and Instagram's secure-window helper to strip FLAG_SECURE on disappearing media (auto-yields to App Lock Recents shield). [Toggle in Settings: Live] |
| **Ask for VP9 instead of AV1** | Reports no hardware AV1 decoder in Instagram's device_status map when enabled so video streams prefer widely compatible VP9. [Toggle in Settings: Restart] |
| **Auto-mark DM read after reply** | Automatically flushes the held read state once you send a reply inside a thread while Ghost DM Seen is enabled. [Toggle in Settings: Live] |
| **Back leaves Home** | Lets pressing Back on Home exit Instagram immediately instead of scrolling to the top and reloading the feed. |
| **Block Analytics2 and AD_ID trackers** | Strips 6 AD_ID/AdServices permissions, disables 22 analytics/FDID/PhoneId manifest components, blocks telemetry Tigon endpoints, and structurally hooks Analytics2 uploaders (zero hardcoded obfuscated method names). [Toggle in Settings: Live] |
| **Block feed and Reels watch history** | Drops feed and Reels watch-duration impression beacons at the Tigon layer. [Toggle in Settings: Live] |
| **Block screenshot and recording detection** | Disables both content-observer and folder-observer screenshot detectors so senders are never notified. [Toggle in Settings: Live] |
| **Clone Instagram side-by-side** | Renames package, all provider authorities, permissions, and safe package literals so Instagram X0R installs independently alongside stock Instagram. [Opt-in]<br><sub>Options: Clone package name, Clone app label</sub> |
| **Confirm before calling** | Prevents accidental voice or video calls in Direct chat threads by prompting with a confirmation dialog first. [Toggle in Settings: Live] |
| **Confirm before following** | Shows a confirmation dialog before following a new account (letting unfollows pass straight through) and automatically skips Instagram's redundant 'Review before following' prompt. [Toggle in Settings: Live] |
| **Confirm before liking** | Prompts for confirmation before liking or unliking Feed posts, Reels, and comments to prevent accidental mis-taps. [Toggle in Settings: Live] |
| **Conscious Gate and Focus Lock** | Enforces a configurable daily scroll-time budget with a crisp gate overlay, 15-minute snooze, and optional 24-hour cooling-off Focus Lock. [Toggle in Settings: Live] |
| **Custom Accent Color Studio** | Customizes accent highlight colors across both Instagram DSP ColorData tokens and Instagram X0R controls with custom hex presets. [Toggle in Settings: Live] |
| **Custom Home header text** | Lets you personalize the Home feed header wordmark text inside Instagram X0R. [Toggle in Settings: Live] |
| **Custom app name** | Sets a custom launcher display label for Instagram during patching. [Opt-in]<br><sub>Options: Custom app name</sub> |
| **Custom sharing domain** | Rewrites copied and shared instagram.com URLs to a validated custom embed domain such as kkinstagram.com or ddinstagram.com. [Toggle in Settings: Live] |
| **Customize bottom navigation tabs** | Hide or customize bottom navigation tabs (Reels, Create, Search) and choose your start tab structurally. [Toggle in Settings: Restart] |
| **Direct-only focus mode** | Turns Instagram into a clean messaging-only client by suppressing Feed, Reels, and Explore when enabled. [Toggle in Settings: Restart] |
| **Disable Play Store auto-updates** | Raises manifest versionCode to Int.MAX_VALUE while spoofing internal PackageInfo version reads back to the original code so Play Store never overwrites your patched build. [Opt-in] |
| **Disable Reels completely** | Blocks Reels discovery streams, removes Reels from the tab bar and Home feed, and locks Reels swiping. [Toggle in Settings: Live] |
| **Disable Story swipe-up reply** | Blocks the accidental swipe-up reply gesture on Stories while keeping the reply composer clickable. [Toggle in Settings: Live] |
| **Disable Vanish Mode swipe-up** | Prevents accidental upward drag gestures in Direct threads from activating disappearing messages / Vanish Mode. [Toggle in Settings: Live] |
| **Disable background diagnostics bloat** | Disables Lacrima boot/lockscreen receivers, DumperUploadService, Flipper diagnostics, and Facebook Oxygen carrier preload components to save battery and RAM. [Build-time] |
| **Disable double-tap to like** | Blocks accidental double-tap likes across Feed posts, Reels, comments, and Direct chat messages without breaking other gestures. [Toggle in Settings: Live] |
| **Disable in-app haptic feedback** | Routes View.performHapticFeedback calls across Instagram so in-app vibration feedback can be silenced live without affecting system haptics. [Toggle in Settings: Live] |
| **Disable video autoplay** | Prevents videos from autoplaying as you scroll via VideoAutoplayChecker and IgVideoPlayerImpl tap-window gating so videos start only when you tap. [Toggle in Settings: Live] |
| **Do not report Blend visits** | Prevents Instagram from notifying chats when you open a Blend by forcing the quiet visitation flag and skipping UpdateBlendLastVisitedTime beacons. [Toggle in Settings: Live] |
| **Do not save recent searches** | Prevents Instagram from registering search clicks on the server or writing them into the local RecentSearchCache. [Toggle in Settings: Live] |
| **Double-back press to exit** | Requires pressing Back twice within two seconds on Instagram's main activity before exiting, preventing accidental closes. [Toggle in Settings: Live] |
| **Download DM voice notes and media** | Enables the native Save action on Direct chat voice messages and plain photos/videos, saving voice notes to Music/Instagram X0R via Scoped Storage MediaStore. [Toggle in Settings: Live] |
| **Download Posts, Reels, and Stories HD** | Adds native watermark-free Download actions across posts, carousels, Reels, and Stories backed by non-root MediaStore saving to Pictures/Instagram X0R &amp; Movies/Instagram X0R. [Toggle in Settings: Live] |
| **External downloader handoff** | Routes Download actions across Posts, Reels, and Stories directly to installed external downloaders like Seal or yt-dlp. [Toggle in Settings: Live] |
| **Fix push notification registration crash** | Ensures PendingIntent.FLAG_IMMUTABLE is set on Google IID token registration broadcasts so patched Instagram does not crash on launch on Android 12+. Adapted from Jellyfinsta/Piko (GPL-3.0). [Build-time] |
| **Following-only Home feed** | Rewrites Home timeline pagination headers dynamically so your feed displays only followed accounts. [Toggle in Settings: Live] |
| **Force SDR display mode** | Reroutes every Window.setColorMode(int) call across the DEX to pin windows to SDR so OLED dark blacks stay deep instead of washing out under HDR. [Toggle in Settings: Live] |
| **Force clean notification grouping** | Intercepts Notification.Builder, NotificationCompat.Builder, and NotificationManager.notify to group Instagram notifications cleanly into one stack or by category, fixing Android and One UI splitting. [Toggle in Settings: Live] |
| **Glass over videos (TextureView)** | Forces video playback onto TextureView instead of SurfaceView when enabled so Liquid Glass bars refract live videos cleanly. [Toggle in Settings: Live] |
| **Hide AI-labeled content** | Filters posts and Reels carrying AI-generated provenance labels at parse time. [Toggle in Settings: Live] |
| **Hide DM read receipts** | Blocks outbound IGDirectItemSeenMutation receipts while locally reconciling unread state so chats still look read on your screen. [Toggle in Settings: Live] |
| **Hide Edits badges and Plus promos** | Suppresses Made with Edits attribution promotions and Instagram Plus / Meta Verified upsells. [Toggle in Settings: Live] |
| **Hide Explore recommendation grid** | Blocks the algorithmic Explore grid while keeping Search fully functional. [Toggle in Settings: Live] |
| **Hide Feed and inline sponsored ads** | Drops sponsored Feed posts and ad pivots cleanly at the JSON-parse, Media codec, and Tigon network layers without blank gaps. [Toggle in Settings: Live] |
| **Hide Home feed completely** | Blocks Home timeline loading at the network layer for distraction-free use. [Toggle in Settings: Live] |
| **Hide Instagram Plus prompts** | Suppresses Instagram Plus subscription promotional offers across chats, stories, and settings menus. |
| **Hide Instants** | Hides the Instants quick-photo stack inside Direct Messages by gating its MobileConfig eligibility check. |
| **Hide Notes on profile pictures** | Removes floating Notes bubbles from profile avatars while keeping Notes in Messages untouched. |
| **Hide Notes tray in Direct inbox** | Removes the Notes bubble tray from the Direct inbox across both View and Compose inbox layouts. [Toggle in Settings: Live] |
| **Hide Reels cards inside Home feed** | Filters inline Reels suggestion shelves out of Home while leaving the Reels tab intact. [Toggle in Settings: Live] |
| **Hide Reels, Stories, and Explore ads** | Stops Instagram's ad-pod injection engine across Reels, Stories, Explore, and contextual feeds. [Toggle in Settings: Live] |
| **Hide Repost and clutter action buttons** | Hides Repost/Reshare and clutter action bar icons cleanly at the Pando LiveTreeJNI model layer without leaving empty gaps. [Toggle in Settings: Live] |
| **Hide Stories tray on Home** | Suppresses the top Stories row on Home for minimalist browsing. [Toggle in Settings: Live] |
| **Hide Threads button on profiles** | Removes the Threads shortcut from the profile top action bar (resolved dynamically by resource entry name, zero hardcoded IDs) and hides the Threads bio badge. [Toggle in Settings: Live] |
| **Hide active online status** | Suppresses presence heartbeat endpoints so your active green dot stays hidden. [Toggle in Settings: Live] |
| **Hide activity bubbles** | Hides friend like/comment/reshare avatar bubbles overlaid on feed posts and Reels for all accounts. |
| **Hide comments everywhere** | Hides comment buttons on Feed and Reels and blocks opening the comment bottom sheet. [Toggle in Settings: Live] |
| **Hide like counts** | Hides public like counters across posts using Pando LiveTreeJNI model interception. [Toggle in Settings: Live] |
| **Hide paid partnership posts** | Filters branded content and paid-partnership sponsored units from feeds at media parse time. [Toggle in Settings: Live] |
| **Hide profile Story Highlights** | Suppresses Story Highlights trays on user profiles at the network layer. [Toggle in Settings: Live] |
| **Hide shopping tags and promos** | Hides shopping recommendation units, product overlays, and promotional megaphones. [Toggle in Settings: Live] |
| **Hide suggested accounts in DMs** | Removes Accounts to follow from Direct inbox and More suggestions from Messages search at both client model and network layers while keeping chats and follow requests intact. [Toggle in Settings: Live] |
| **Hide suggested accounts on profiles** | Hides the 'Suggested for you' chaining account carousel on user profiles at both ProfileHeaderBinderGroup and network layers without disabling Explore. [Toggle in Settings: Live] |
| **Hide suggested posts and netego units** | Filters suggested accounts, recommended posts, netego shelves, and inline Threads cards out of Home. [Toggle in Settings: Live] |
| **Hide suggested stories in tray** | Filters recommended non-followed story tiles out of the Stories tray and cold-start tray cache. [Toggle in Settings: Live] |
| **Hide the 2x popup on Reels** | Hides the floating 2x speed-hold overlay and speed-lock toast messages on Reels while keeping 2x playback working. |
| **Hide the Community Standards reminder** | Removes the respectful-community reminder banner from the bottom of direct 1-on-1 and public chats. |
| **Hide the audio icon on posts** | Hides the corner speaker badge and tagged-people badge on feed posts while tapping videos still toggles sound. |
| **Hide the comment emoji row** | Removes the quick-reaction emoji strip above the comment box while keeping the text box intact. |
| **Hide turn-on-notifications prompts** | Suppresses notification opt-in nag promotions structurally across locales without affecting real notifications. [Toggle in Settings: Live] |
| **Hide typing indicator** | Blocks outbound MQTT indicate_activity packets so typing status is never shown to recipients. [Toggle in Settings: Live] |
| **High refresh rate display lock** | Locks Instagram windows to the highest supported refresh rate (120Hz/90Hz/60Hz) for ultra-smooth scrolling. [Toggle in Settings: Live] |
| **High-quality photo and Story uploads** | Routes Bitmap.compress across all DEX classes (including Redex classes) to 100% JPEG quality and unlocks Instagram's high_quality_media_upload preference gate. [Toggle in Settings: Live] |
| **Inspect hidden Story mentions** | Extracts real @mentions from each Story's reel_mentions model at ReelViewerItemBinder.bindMedia, shows a clickable @N badge in the Story header, and logs @usernames locally. [Toggle in Settings: Live] |
| **Install beside Meta apps** | Namespaces shared Meta signature permissions so patched Instagram installs cleanly alongside Messenger, Facebook, and Threads. [Build-time] |
| **Keep DM scroll position on reply** | Prevents Instagram Direct from jumping to the bottom when replying to older messages. [Toggle in Settings: Live] |
| **Keep Home's top bar** | Keeps the Instagram logo and header buttons pinned at the top of Home while scrolling the feed. |
| **Keep photo locations from Instagram** | Prevents Instagram from reading GPS coordinates from gallery photos and videos across all MediaStore.setRequireOriginal callers, gallery items, and EXIF GPS tag readers. [Toggle in Settings: Live] |
| **Keep screen on while playing video** | Routes View.setKeepScreenOn(boolean) through a register-safe static bridge to keep displays awake during active video playback. [Toggle in Settings: Live] |
| **Keep stories playing while zooming** | Keeps a Story playing while you pinch to zoom it instead of pausing, while leaving long-pressed Stories paused. Starts off in X0R Settings. [Toggle in Settings: Live] |
| **Keep the Reels top bar** | Keeps the Reels header title and top action buttons visible while scrolling through Reels. |
| **Keep your place in Home** | Prevents warm-start timers, background refresh alarms, and ActivityBackstackManager app resets from reloading Home and jumping back to the top when returning from background. [Toggle in Settings: Live] |
| **Liquid Glass navigation bar** | Applies a floating Liquid Glass pill over the bottom tab bar and optionally switches videos to TextureView (via getEnforceTextureView) for smooth translucency. [Toggle in Settings: Live] |
| **Loop a story** | Replays the current story from the beginning when it finishes instead of advancing to the next story. |
| **Media and ExoPlayer cache cleaner** | Measures and clears Instagram's temporary image and video caches right from Instagram X0R without touching login sessions. [Toggle in Settings: Live] |
| **Offline usage insights** | Tracks local session time and launch metrics completely on-device inside Instagram X0R with zero external telemetry. [Toggle in Settings: Live] |
| **Open comments without the keyboard** | Opens comment sheets with the keyboard collapsed until you explicitly tap the text field or Reply. |
| **Open links in external browser** | Bypasses Instagram's in-app browser, unwraps l.instagram.com redirectors with strict URI host parsing, and enforces http/https + CATEGORY_BROWSABLE. [Toggle in Settings: Live] |
| **PIN app lock and recents shield** | Adds non-root PBKDF2-HMAC-SHA256 PIN app lock across Instagram and the X0R Hub, opt-in Strong Biometric unlock, brute-force lockout, and Recents FLAG_SECURE privacy shielding. [Toggle in Settings: Live] |
| **Passive follower snapshot tracker** | Passively records scrolled Followers rows after FollowRowState check-cast to compute unfollowers locally with zero extra API requests. [Toggle in Settings: Live] |
| **Per-app HTTP and SOCKS5 proxy** | Installs a non-root per-app HTTP/SOCKS5 JVM ProxySelector configurable inside Instagram X0R with automatic secret redaction in JSON backups. [Toggle in Settings: Live] |
| **Pinch to zoom on Reels** | Enables two-finger pinch-to-zoom gestures on playing Reels via MobileConfig flag override (restart required). |
| **Preserve post caption draft fix** | Syncs Compose post caption edits directly to the draft model before music or story navigation can discard them. [Toggle in Settings: Live] |
| **Primary and General tabs** | Enables Primary and General inbox sorting tabs on personal accounts via MobileConfig flag override (restart required). |
| **Reduce background wake-ups** | Throttles non-essential background analytics/prefetch wake-ups while keeping Direct push notifications intact. [Toggle in Settings: Live] |
| **Remove Meta AI and Muse everywhere** | Removes Meta AI and Muse feed units (Vibes/Hatch/MeMu), share-sheet targets, QuickPromotion cards, and 'About this reel' AI summaries. [Toggle in Settings: Live] |
| **Remove build expired popup** | Suppresses build-age lockout dialogs and expiration warnings. [Toggle in Settings: Live] |
| **Remove empty space under bottom bar** | Removes the guessed navigation-bar gap Instagram reserves beneath its bottom tab bar when gesture hints are hidden or in pop-up view. [Toggle in Settings: Restart] |
| **Restore trust on re-signed builds** | Lets Instagram's internal signing checks and deep links pass strictly for this APK's own signing certificate without trusting third-party apps. [Build-time] |
| **Runtime MobileConfig override engine** | Intercepts Instagram MobileConfig boolean, long, double, and string flag lookups using portable in-app JSON overrides (zero hardcoded 64-bit IDs). [Toggle in Settings: Live] |
| **Sanitize sharing links** | Strips tracking parameters (igsh, igshid, utm_*, fbclid, si) from copied and shared Instagram links while preserving img_index and comment_id. [Toggle in Settings: Live] |
| **Save Instants to gallery and vault** | Captures viewed QuickSnaps structurally and saves them to local storage inside Instagram X0R. [Toggle in Settings: Live] |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Instagram X0R' Obsidian Aurora Glass control hub with floating ⚙ X0R pill, in-app Settings banner, launcher shortcut, zaxor-instagram://settings deep link, diacritic-free search, 1-tap presets, Master Pause, CrashGuard safe mode, JSON backup/restore, and Licenses viewer.<br><sub>Options: Default settings language</sub> |
| **Show a story's exact time** | Replaces relative story age text (e.g. '3h') with the exact localized posting date and time. |
| **Show if a profile follows you** | Displays Follows you, Mutual, or Doesn't follow you directly beside the name on other accounts' profiles using fresh profile-screen Pando &amp; RelationshipInfoDict state. [Toggle in Settings: Live] |
| **Skip ad-data consent reminders** | Suppresses recurring ad-preferences and tracking personalization nag prompts. [Toggle in Settings: Live] |
| **Skip collections tray on Save** | Saves posts and Reels directly with the Saved toast instead of popping up the collections creation tray. [Toggle in Settings: Live] |
| **Skip the contacts and location popups** | Skips cold-start Bloks NDX onboarding prompts asking to sync contacts or enable location services while preserving all other Bloks screens. |
| **Smooth story opening** | Softens the story reveal spring stiffness and critically damps bounce for a gentler zoom transition when opening stories. |
| **Split the notes row** | Splits the top Messages notes tray into separate Instants, Notes, and Stories stacks (restart required). |
| **Start Reels and Stories with sound** | Automatically unmutes Reels and Stories when media volume is turned up and cleanly restores mute when you leave the viewer. [Toggle in Settings: Live] |
| **Start on x86 devices** | Skips RuntimeInternals.mprotectExecCode() when ARM64 Instagram runs translated on x86 hosts (Chromebooks, emulators) while leaving native ARM phones and native x86 builds untouched. |
| **Stop Story auto-advance** | Holds the current Story when its timer runs out instead of automatically advancing to the next slide. [Toggle in Settings: Live] |
| **Stop endless Reels scrolling** | Disables vertical swiping to the next Reel so you can watch linked Reels without doomscrolling. [Toggle in Settings: Live] |
| **Stop swipe to create** | Prevents accidental sideways swipes on Home from sliding open the camera while keeping the + button and swipe-back working normally. [Toggle in Settings: Live] |
| **Stop swiping between tabs** | Disables accidental horizontal swipes between Home, Reels, and main tabs while keeping tab bar taps and carousels working. |
| **Stop video looping** | Intercepts IgVideoPlayerImpl looping flags so Reels and Feed videos stop cleanly after playing once instead of looping endlessly. [Toggle in Settings: Live] |
| **Strip photo EXIF and GPS on upload** | Losslessly strips APP1 (EXIF, GPS coordinates, XMP), APP13 (IPTC), and COM segments from uploaded JPEG photos via the Bitmap.compress bridge. [Toggle in Settings: Live] |
| **Suppress noisy refresh error toasts** | Intercepts Instagram's Toast subclass show() to silence repeated network-block error pills cleanly (toggleable live; disabled by default inside X0R). [Toggle in Settings: Live] |
| **True AMOLED pure-black theme** | Applies a reversible #000000 pure-black overlay across both View styles (X0rAmoledOverlay) and Compose BasePrismColors/BasePrismColorsV2 without mutating stock colors. [Toggle in Settings: Restart] |
| **Unlimited replay for View Once media** | Allows replaying View Once / disappearing DM photos and videos locally. [Toggle in Settings: Live] |
| **Unlock internal Developer Options** | Unlocks Instagram's hidden internal Developer Options and QuickExperiment flag inspector. [Toggle in Settings: Restart] |
| **View Instants anonymously** | Blocks IGQuickSnapUpdateSeenStateMutation so watching a friend's Instant never marks it as seen. [Toggle in Settings: Live] |
| **View and save HD profile pictures** | Long-press any profile avatar to download the full-resolution HD profile picture directly to gallery (zero MobileConfig IDs). [Toggle in Settings: Live] |
| **View disappearing DM media anonymously** | Completes visual-item seen mutations locally so Opened receipts are never sent or retried after restart for disappearing chat photos and videos. [Toggle in Settings: Live] |
| **View live streams anonymously** | Blocks live viewer heartbeat and join beacons at the Tigon layer when watching broadcasts. [Toggle in Settings: Live] |
| **View stories anonymously** | Blocks story seen-state requests and reels_tray view telemetry so you never appear in viewer lists. [Toggle in Settings: Live] |
| **microG and GmsCore support** | Rewrites Google Play Services and cloud messaging namespaces to microG/GmsCore for de-Googled Android devices. [Opt-in] |

---

## Locket Widget (com.locket.Locket)

<img src="https://publicmetadata.co.uk/com.locket.Locket" width="48" height="48" alt="">

**Supported versions:** `1.247.3` `1.247.2` `1.247.1`

| Patch | Details |
|---|---|
| **12-Zodiac Star Sign spoofer** | Lets you switch Locket's native Star Sign caption card to any of the 12 Zodiac signs all year round (instead of being locked to the current calendar month). [Toggle in Settings: Restart]<br><sub>Options: Default Zodiac Star Sign</sub> |
| **35mm Half-Frame Diptych camera** | Adds an Olympus Pen F 35mm Half-Frame 2-shot split camera pipeline (17A \| 18A) with Kodak sprockets, Classic Black &amp; Minimal White frames, plus an interactive 2-photo Gallery Studio. [Toggle in Settings: Live]<br><sub>Options: Half-Frame film strip style, Swap Left &amp; Right frames</sub> |
| **3D LUT (.cube) cinema color grading** | Applies built-in cinema 3D LUTs (Kodak 2383, Fuji Eterna, Tokyo Neon, Pastel Film) or user-imported .cube LUT files with live intensity control. [Toggle in Settings: Live]<br><sub>Options: Default 3D LUT profile, Default 3D LUT intensity (%)</sub> |
| **AMOLED black &amp; custom backdrop theme** | Overrides Locket's dynamic feed &amp; history backdrop colors live to Pure AMOLED Black (#000000) or 6 curated dark palettes with zero restart. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default backdrop theme</sub> |
| **Account export &amp; copy link** | Unlocks Account Data Export in Privacy settings and 1-tap Copy Profile Link in the Invite sheet. [Toggle in Settings: Restart] |
| **Always show camera zoom button** | Shows Locket's camera zoom button on every Android device, even without an ultra-wide lens (pairs with Extended zoom tap stops). [Toggle in Settings: Restart] |
| **Always show email sign-in** | Keeps email sign-in and sign-up visible even when Remote Config switches login to phone-only. [Toggle in Settings: Restart] |
| **Always-on flash (hold icon)** | Hold the camera flash icon to latch continuous hardware LED torch on across live preview, photo capture, and video recording, with automatic pause on review/background and 1-tap off. [Toggle in Settings: Restart]<br><sub>Options: Flash icon hold delay (ms), Turn off torch after capture</sub> |
| **Anti-unsend (keep retracted messages)** | Keeps DM and Group Chat messages visible when the other person unsends them, with persistent 1-on-1 DM storage across restarts, configurable auto-delete interval, and optional [unsent] badge. [Toggle in Settings: Restart]<br><sub>Options: 1-on-1 DM persistence mode, Auto-delete kept messages (hours), Mark kept messages as [unsent]</sub> |
| **App &amp; chat biometric lock** | Locks Locket launch/resume and/or Chat behind fingerprint, face, or device PIN with a recents privacy shield. Starts OFF in Settings until you enable it. [Toggle in Settings: Live]<br><sub>Options: Default lock scope, Default re-lock timeout (seconds)</sub> |
| **App icon studio (35 icons)** | Adds a visual 35-icon launcher picker (Gold, 3D Pastel, Neon, Waves, Flowers, Gems &amp; Year of the Horse) inside Settings and prevents automatic icon resets. [Toggle in Settings: Live] |
| **Auto-save sent moments** | Automatically saves a clean copy of every photo and/or video Moment you send directly into DCIM/Locket without saving discarded retakes or avatars. [Toggle in Settings: Live]<br><sub>Options: Auto-save media scope</sub> |
| **Bluetooth headset shutter &amp; shake gestures** | Triggers hands-free camera capture via Bluetooth headset / remote buttons and adds foreground-only wrist-shake gestures (shutter, filter cycle, brightness boost). [Toggle in Settings: Live]<br><sub>Options: Enable Bluetooth headset / remote shutter, Default wrist-shake gesture action, Default shake gesture sensitivity</sub> |
| **Boomerang &amp; Photo-to-Video Reel Studio** | Adds Studio #26 with pure Android hardware H.264 encoding for 2–5 photo Ken Burns/Crossfade MP4 Reels and smooth Forward-Reverse Video Boomerang loops saved to Movies/Locket. [Toggle in Settings: Live]<br><sub>Options: Default Photo Reel animation</sub> |
| **Bulk save moments** | Batch-downloads loaded History photos and videos in full quality to DCIM/Locket with original capture timestamps, friend/scope filters, and duplicate skip tracking. [Toggle in Settings: Live] |
| **Bypass Play Integrity for username search** | Fixes @username friend search on non-root patched APKs without Play Integrity by resolving via locket.cam &amp; fetchUserV2 when App Check is unavailable. [Toggle in Settings: Live] |
| **Bypass SSL pinning** | Trusts user-installed CA certificates and disables OkHttp certificate pinning and hostname checks for HTTPS proxy inspection. [Patch-time opt-in] |
| **Bypass forced updates** | Prevents forced update dialogs, Google Play in-app update flows, and automatic review prompts. [Toggle in Settings: Live (native Play update flow)] |
| **Bypass remaining reCAPTCHA gates** | Disables broken Android reCAPTCHA checks on friending, group joins, username edits, data export, and signup that otherwise fail signature attestation on patched APKs. [Toggle in Settings: Restart] |
| **Camera brightness boost** | Adds a 1-tap max screen brightness boost (selfie fill-light / QR helper) in Settings and the camera viewfinder drawer. [Toggle in Settings: Live, default OFF] |
| **Camera grid overlay** | Draws a live composition grid (Rule of Thirds, 4x4, Golden Ratio, or Crosshair) and a quick toggle button on the viewfinder without appearing in captured photos. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default grid layout, Default grid opacity (%), Show viewfinder quick toggle button</sub> |
| **Camera orientation rotation** | Unlocks automatic camera control rotation and orientation handling when holding the phone sideways. [Toggle in Settings: Restart] |
| **Camera roll home preview** | Unlocks the live thumbnail preview of your latest Camera Roll photo on Locket's home camera screen. [Toggle in Settings: Restart] |
| **Camera zoom quick picker bar** | Adds a floating 1-tap focal-length bar (0.5× / 1× / 2× / 3× / 5×) over the camera viewfinder with smooth VisionCamera 5 hardware zoom transitions. [Toggle in Settings: Live]<br><sub>Options: Quick zoom picker stops, Smooth zoom animation, Show viewfinder Zoom Picker icon</sub> |
| **Cap camera photo resolution** | Caps VisionCamera's default photo output fallback at 1440x1920 (FHD_4_3) instead of 12MP+ UHD_4_3 for ~4x faster photo capture and lower RAM usage. [Patch-time only] |
| **Celebrity Star badge (self)** | Displays Locket's verified Celebrity star badge next to your own moments in History (strictly local &amp; self-only; defaults OFF in Settings). [Toggle in Settings: Restart] |
| **Chat conversation export** | Exports 1-on-1 DM threads (merging loaded messages and kept unsent vault entries) and full Group Chat histories to formatted .txt or structured .json files. [Toggle in Settings: Live]<br><sub>Options: Default export format</sub> |
| **Chat ghost mode** | Suppresses read receipts in 1-on-1 DMs and Group Chats (while clearing local badges) and adds a manual mark-as-read eye icon in chat headers. [Toggle in Settings: Restart (defaults OFF)] |
| **CineStill 800T Halation, Light Leak &amp; RGB FX** | Applies authentic analog film optical effects to captured Locket snapshots: CineStill 800T crimson highlight Halation, warm Light Leaks, RGB Prism dispersion, or full pack. [Toggle in Settings: Live]<br><sub>Options: Optical cinema film effect, Cinema FX intensity (%)</sub> |
| **Custom Gold theme &amp; accent color** | Replaces Locket's Gold theme accent color (patch-time) and unlocks a live 8-color Accent Palette Studio for VIP Widget Glow &amp; native studios. [Toggle in Settings: Live]<br><sub>Options: Gold theme accent color</sub> |
| **Custom app name** | Changes Locket's home-screen launcher name (for example 'Locket X0R' or 'Locket Gold') without changing the package ID. [Patch-time opt-in]<br><sub>Options: Launcher app name</sub> |
| **Custom quick reactions** | Replaces the Moment quick-reaction bar with your own custom emojis. [Toggle in Settings: Restart (defaults OFF)]<br><sub>Options: Quick-reaction emojis, Pin exact emoji order</sub> |
| **Deep History cache, Birthday &amp; client friend cap** | Expands offline History journal cache up to 60 months, unlocks Birthday frame/menu config, and raises client max_friends_count display cap. [Toggle in Settings: Restart]<br><sub>Options: History journal cache depth (months), Client max-friends cap</sub> |
| **Default back camera** | Starts the main camera on the back lens instead of the front selfie camera. [Toggle in Settings: Restart] |
| **Default start tab** | Lets you choose whether a plain launcher cold start opens Camera, History, or Chat without affecting widget taps, notifications, or deep links. [Toggle in Settings: Restart]<br><sub>Options: Default start tab</sub> |
| **Disable Play Store auto-updates** | Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket, while returning the genuine versionCode inside the app. [Patch-time opt-in] |
| **Disable haptic feedback** | Disables vibration and haptic feedback across camera, tabs, and buttons. [Toggle in Settings: Restart (defaults OFF)] |
| **Disable tracking and analytics** | Disables AppsFlyer, Amplitude, Sentry crash/tracing, Firebase Analytics/Performance/Crashlytics/Sessions, and native telemetry. [Toggle in Settings: Live (native dispatchers &amp; Promise hooks; manifest flags stay disabled)] |
| **Doodle &amp; privacy mosaic blur studio** | Built-in touch photo editor to freehand draw, mosaic-blur sensitive faces or license plates, add text stamps &amp; save straight to DCIM/Locket. [Toggle in Settings: Live]<br><sub>Options: Default privacy mosaic block size (px)</sub> |
| **Dual-Camera PiP mode (BeReal style)** | Adds a BeReal-style 2-shot Front+Back Dual-Cam PiP capture pipeline (with viewfinder Dual toggle) and an interactive 2-photo Dual-Cam Studio supporting 4 corners, 4 border styles, and 1080×1080 export. [Toggle in Settings: Live]<br><sub>Options: Dual-Cam PiP corner, Dual-Cam PiP border style, Dual-Cam PiP size (%), +1 more</sub> |
| **Exact timestamps** | Replaces fuzzy relative dates (2h, 3d, just now) with compact exact clock times &amp; dates across History, Catch Up, and chat. [Toggle in Settings: Restart]<br><sub>Options: 24-hour clock, Always show chat timestamps</sub> |
| **Extended zoom tap stops** | Customize the camera zoom pill stop cycle (e.g. 0.5x / 1x / 3x or 0.5x / 1x / 2x / 3x) with live presets &amp; custom lists, safely clamped to each lens's hardware range. [Toggle in Settings: Restart]<br><sub>Options: Default zoom tap stops</sub> |
| **Extra caption presets** | Adds 8 decorative emoji &amp; gradient caption cards (Fit check, Coffee run, On my way, Weekend, Good vibes, Photo dump, Sunset, Late night) to the caption picker. [Patch-time only] |
| **Faster camera shutter** | Uses fast preview snapshots on Android 14+ (API 34+) instead of full-capture takePhoto. Trades HDR/low-light quality for shutter speed. [Toggle in Settings: Restart] |
| **Faster photo fallback** | Uses speed-first ZSL camera capture when Remote Config omits photo tuning and adds a live JPEG quality control (60–100%) on VisionCamera's PhotoOutputOptions. [Toggle in Settings: Live]<br><sub>Options: Default camera JPEG quality (%)</sub> |
| **Fix Weather &amp; Location overlays** | Restores live Weather (MET Norway / wttr.in / Open-Meteo failover) and Location search (OpenStreetMap Photon / Nominatim) overlays broken by App Check on re-signed APKs. [Toggle in Settings: Live] |
| **Fix reactions in History** | Includes from_memory: true in History reaction requests so reactions register on the server. [Patch-time only] |
| **FlashList fast gallery** | Enables Locket's high-performance FlashList gallery grid recycler for smoother 120Hz scrolling in History. [Toggle in Settings: Restart] |
| **Force crisp JPEG uploads** | Disables Android's WebP thumbnail down-conversion so Locket uploads crisp universal JPEG images matching iOS quality. [Toggle in Settings: Restart] |
| **Force-silent shutter** | Forces the camera shutter completely silent even when Remote Config sets shutterSound="on" or on JP/KR regional defaults, without affecting capture callbacks. [Toggle in Settings: Live] |
| **Frosted background blur** | Enables Locket's frosted glass background blur across navigation bars, reply bars, and sheets. [Toggle in Settings: Restart] |
| **Full-res avatar viewer &amp; save** | Long-press any profile avatar in chats, headers, or friend lists to preview it in full resolution and save it to Pictures/Locket. [Toggle in Settings: Live] |
| **Ghost Friends detector &amp; activity radar** | 100% offline Friend Activity Radar identifying dormant Ghost friends (configurable 7–180 day threshold), Top Active posters &amp; Night Owls, with 1080×1080 PNG summary card export. [Toggle in Settings: Live]<br><sub>Options: Ghost inactivity threshold (days)</sub> |
| **Ghost mode** | Prevents Locket from marking viewed History moments as seen and adds a manual mark-as-viewed eye icon on friend moments. [Toggle in Settings: Restart (defaults OFF)] |
| **Global custom app font** | Replaces Locket's typography globally with 6 curated styles or your own imported .ttf / .otf font file via Font Studio. [Toggle in Settings: Restart]<br><sub>Options: Default app font, Crisp bold weight</sub> |
| **Granular caption overlay filters** | Individually show or hide Music (Now Playing), Weather, Location, Star Review, Clock Time, and Decorative/Holiday caption cards in Locket's camera overlay drawer. [Toggle in Settings: Restart]<br><sub>Options: Show Music (Now Playing) caption, Show Weather caption, Show Location caption, +3 more</sub> |
| **Hide History friend suggestions** | Removes injected friend-suggestion cards from the History feed and dismisses nagging QR &amp; username discovery tooltips. [Toggle in Settings: Restart] |
| **Hide Locket in Recents** | Blanks Locket's thumbnail in Android's Recent Apps switcher without requiring biometric lock and without breaking in-app screenshots on Android 13+. [Toggle in Settings: Live, default OFF] |
| **Hide Rollcall banners** | Hides intrusive Rollcall promotional banners on the Home camera and Profile screens without breaking friends' Rollcall posts. [Toggle in Settings: Restart] |
| **Hide upgrade and invite prompts** | Hides Gold subscription banners, feature discovery popups, settings upsells, and rewarded referral prompts. [Toggle in Settings: Restart] |
| **High refresh rate (120Hz)** | Locks Locket's display window to your screen's highest supported refresh rate (120Hz/144Hz, or optional 90Hz/60Hz cap) to prevent OEM 60Hz throttling. [Toggle in Settings: Live]<br><sub>Options: Default target refresh rate</sub> |
| **High-quality media** | Uploads high-quality photos (92% WebP/JPEG, 1440px+), unlocks 1080p extended camera video recording, and loads full-res photos in History. [Toggle in Settings: Restart]<br><sub>Options: Photo upload size (px), Photo upload quality (%), Camera video resolution (px), +2 more</sub> |
| **Instagram &amp; TikTok Story Card Studio** | Adds an interactive 9:16 (1080×1920) Story Card Studio to export or share watermark-free Locket moments across 5 themes (Frosted Glass, AMOLED Midnight, Polaroid Story, Leica Editorial, Neon Accent). [Toggle in Settings: Live]<br><sub>Options: Default Story Card theme</sub> |
| **Interactive Poll, Streak &amp; Zodiac captions** | Unlocks Locket's hidden native 2-emoji interactive Poll creator, Live Flame Streak pill, and Zodiac Star Sign caption cards inside the camera overlay drawer. [Toggle in Settings: Restart]<br><sub>Options: Unlock Interactive Poll caption, Unlock Live Streak Flame caption, Unlock Zodiac Star Sign caption</sub> |
| **Interactive Sticker &amp; Transparent PNG Editor** | Upgrades Photo Editor with 12 Film/VN stickers plus SAF transparent PNG cutout import supporting drag, 2-finger pinch scale, and rotation before saving to DCIM/Locket. [Toggle in Settings: Live] |
| **Keep deleted Lockets** | Prevents History from removing cached Moments when senders delete them (Anti-Delete Moments). [Toggle in Settings: Restart] |
| **Keep reaction animations** | Keeps the emoji rain visible after sending or receiving a reaction even when Android system animations are turned off (e.g. Remove animations). [Patch-time only] |
| **Keep screen awake** | Prevents the screen from dimming or sleeping while Locket is open (ideal for framing shots, self-timers, or reading History). [Toggle in Settings: Live, default OFF] |
| **Live 4-Shot Burst Photobooth Camera** | Arm sequential 2-shot or 4-shot live camera bursts (2×2 Grid, 4-Strip, or Polaroid Duo) that auto-compose a crisp 1440×1440 Photobooth directly onto the review screen. [Toggle in Settings: Live]<br><sub>Options: Default Live Burst layout, Default Live Burst frame palette</sub> |
| **Live Now-Playing Auto-Sync (YT Music / Spotify)** | Automatically reads real playing songs from YouTube Music, ReVanced YT Music, Spotify, SoundCloud &amp; Zing MP3 via non-root MediaSession/Broadcasts and populates Locket's Now Playing decoration live (&lt;1 ms). [Toggle in Settings: Live] |
| **Live camera filters (iOS &amp; Film)** | Adds 15 real-time GPU viewfinder &amp; capture filters (iOS Vivid, CPM35, D Classic, GRD R, Fuji Classic, Kodak 90s, B&amp;W Noir, Soft Pink, CineTeal...) switchable live from the camera drawer and Settings. [Toggle in Settings: Live]<br><sub>Options: Default camera filter, Show viewfinder filter button, Default filter intensity (%), +1 more</sub> |
| **Live photo badges (Battery, Love Counter &amp; Music)** | Burns glassmorphic live phone Battery %, Love/Anniversary day counter (D+), and Mini Music pills directly onto captured photos with an interactive Live Badges Studio. [Toggle in Settings: Live]<br><sub>Options: Imprint live Battery % badge, Imprint Love / Anniversary day counter, Imprint Mini Music pill, +1 more</sub> |
| **Live viewfinder Pro Color Tone &amp; LUT preview** | Adds Studio #23 for live Temperature, Contrast, Saturation &amp; Matte Film Fade grading on the camera viewfinder (Vulkan-safe), captured photos &amp; videos, plus live 3D LUT viewfinder preview. [Toggle in Settings: Live] |
| **Local drafts vault** | Privately archives captured &amp; graded camera shots into a bounded local drafts vault so cancelling review never loses a great photo. [Toggle in Settings: Live, default OFF]<br><sub>Options: Auto-archive camera captures when enabled, Max local drafts retained</sub> |
| **Local friend feed mute** | Hides chosen friends' moments from your History feed and Catch Up deck locally without unadding or notifying them, while keeping recipient pickers intact. [Toggle in Settings: Restart] |
| **Locket Gold ring &amp; badge** | Shows the client-side Locket Gold avatar ring and self-only Gold heart badge locally. [Toggle in Settings: Restart (badge defaults OFF)] |
| **Locket Wrapped &amp; activity analytics** | Adds an offline Locket Wrapped dashboard inside Settings (Top 10 Friends leaderboard, longest streak, photo/video ratio, peak hour) with 1-tap 1080x1080 Wrapped card export. [Toggle in Settings: Live] |
| **Long-press copy captions** | Long-press any moment caption to copy it to your clipboard, and enables copying captions on Group Chat moments from the chat menu. [Toggle in Settings: Live] |
| **Lossless square video passthrough** | Skips Media3 video re-encoding and stream-copies directly when a video already matches target square dimensions and upload size limit. [Toggle in Settings: Live] |
| **Mechanical camera shutter sounds** | Synthesizes realistic 44.1 kHz analog film shutter clicks (Leica M6, Nikon F3, Polaroid SX-70) with live Settings preview; honors Force-Silent Shutter &amp; defaults OFF. [Toggle in Settings: Live]<br><sub>Options: Mechanical shutter profile, Shutter sound volume (%)</sub> |
| **Memories calendar, Favorites &amp; Streak Guard** | Adds a monthly photo heatmap calendar, offline pinned Favorites album (immune to remote deletes) and local evening Streak Guard reminders. [Toggle in Settings: Live]<br><sub>Options: Enable local daily Streak Guard reminder, Streak Guard reminder hour (24h)</sub> |
| **Microphone toggle** | Adds a live microphone mute/unmute toggle in the camera viewfinder drawer and Settings to record videos with or without sound, and auto-requests RECORD_AUDIO permission. [Toggle in Settings: Live] |
| **Minimalist home-screen widget** | Turns Locket's home-screen widget into a clean minimalist photo frame by selectively hiding caption overlays, sender avatar, unread/streak badges, or decorative frames live. [Toggle in Settings: Live, default OFF]<br><sub>Options: Hide widget captions &amp; overlays, Hide sender avatar badge, Hide unread &amp; streak badges, +1 more</sub> |
| **Monthly Rewind 24/7** | Unlocks Locket's Monthly Rewind video recap generator and Journal banner every day of the month instead of only during the brief end-of-month window. [Toggle in Settings: Restart] |
| **Native UI Polish &amp; Hidden UX Flags** | Enables smooth Catch Up skeleton dismissal, smart username suggestions, native festive Year of the Horse icon &amp; suppresses repetitive QR discovery tooltips with independent Settings toggles. [Toggle in Settings: Restart]<br><sub>Options: Hide QR discovery tooltips, Enable smart username suggestions, Enable festive Year of the Horse icon</sub> |
| **Night Low-Light Boost &amp; optical pro controls** | Unlocks VisionCamera 5 hardware Night Low-Light Boost, Smooth Auto-Focus, Lens Distortion Correction, adjustable LED Torch strength (10–100%), and live AE/AF Lock in Camera Hardware Pro Studio. [Toggle in Settings: Live]<br><sub>Options: Enable Night Low-Light Boost, Enable smooth cinematic auto-focus, Enable optical distortion correction, +1 more</sub> |
| **No-Crop gallery blur fit &amp; Polaroid** | Keeps full portrait/landscape gallery photos uncropped inside a 1:1 Gaussian-blurred background or white/black Polaroid frame instead of slicing them square. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default No-Crop frame style</sub> |
| **Notification privacy shield** | Masks sender names, DM text, captions, and preview thumbnails on incoming push notifications (Lockscreen-only or Always Stealth mode) while keeping notification taps working. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default privacy masking mode, Default masked text</sub> |
| **Now Playing Music spoofer** | Auto-detects live Now Playing tracks from YouTube Music, Spotify, SoundCloud, Zing MP3 &amp; more (with HD album art &amp; 30s audio preview) plus instant custom song spoofing in Settings Studio. [Toggle in Settings: Live]<br><sub>Options: Spoofed music platform</sub> |
| **Offline Moment Search &amp; Biometric Secret Vault** | Adds Studio #29 for offline search across cached Locket history by caption, friend &amp; Photo/Video filter, plus a private .nomedia Secret Photo Vault locked behind biometric/PIN authentication. [Toggle in Settings: Live] |
| **Optical Lens FX (0.5× Fisheye, Bokeh &amp; Auto-HDR)** | Adds pure-pixel 0.5× Fisheye barrel lens distortion, Portrait radial bokeh, Tilt-Shift miniature, Disposable lens &amp; Backlight Auto-HDR rescue with interactive preview Studio #25. [Toggle in Settings: Live]<br><sub>Options: Default Optical Lens FX mode</sub> |
| **Panic privacy blur &amp; shake-to-lock shield** | Double-shake while Locket is open (0% background drain) to throw an instant FLAG_SECURE Obsidian Lock or interactive Decoy Calculator curtain over photos &amp; chats; defaults OFF. [Toggle in Settings: Live]<br><sub>Options: Panic curtain appearance, Foreground double-shake trigger, Require biometric / PIN to unlock</sub> |
| **Per-friend notification mute** | Silences push notifications (moments, Group Chats, reactions, and Rollcalls) from chosen friends live while optionally still delivering their 1-on-1 direct messages. [Toggle in Settings: Live]<br><sub>Options: Allow 1-on-1 direct messages</sub> |
| **Prevent double shutter firing** | Prevents duplicate full-photo shutter fallback on snapshot errors unless the camera preview truly had no frame ready. [Toggle in Settings: Restart] |
| **Privacy EXIF &amp; GPS scrubber** | Losslessly strips GPS location coordinates, serial numbers &amp; private EXIF comments from JPEG uploads before sending while keeping orientation. [Toggle in Settings: Live]<br><sub>Options: Also strip phone make &amp; model</sub> |
| **Pro exposure (EV), focus ring &amp; dual-lens filters** | Adds live hardware EV exposure compensation (-2.0..+2.0 EV), a viewfinder EV button, an animated golden Tap-to-Focus reticle, and separate Front vs Back camera filter presets. [Toggle in Settings: Live]<br><sub>Options: Default exposure bias (0.1 EV steps), Show viewfinder EV exposure button, Show golden Tap-to-Focus reticle, +1 more</sub> |
| **Pro-Mist glow, Leica frames &amp; Photobooth studio** | Adds optical Pro-Mist highlight bloom (1/8, 1/4, 1/2), Leica archival &amp; 35mm Kodak film frames, and an interactive 2x2 / 4-Strip Photobooth collage studio. [Toggle in Settings: Live]<br><sub>Options: Default Pro-Mist bloom, Default archival camera frame</sub> |
| **Quick Settings tile &amp; launcher shortcuts** | Registers a non-root Android Quick Settings 'Locket Snap' tile in the status shade and 4 app-icon long-press shortcuts (Quick Camera, History, Chat, Locket Settings). [Toggle in Settings: Live] |
| **Quick caption templates &amp; snippets studio** | Adds a curated bilingual caption templates, aesthetic kaomojis, and custom saved snippets studio with 1-tap clipboard copy inside Locket settings. [Toggle in Settings: Live] |
| **Real EXIF camera metadata &amp; signature** | Replaces static Leica/35mm header text with real device model &amp; EXIF lens specs (focal length, aperture, ISO) plus optional corner photography signature. [Toggle in Settings: Live]<br><sub>Options: Use real EXIF &amp; device metadata on archival frames, Default corner signature style, Default signature corner position</sub> |
| **Remote Config explorer** | Adds an in-app Firebase Remote Config browser &amp; typed override editor inside Locket Patches Settings (live for native getters, restart for JS). [Toggle in Settings: Live] |
| **Remove ads** | Disables history feed ads, ad reporting, client-side ad eligibility gates, and Nimbus ad SDK startup. [Toggle in Settings: Restart] |
| **Remove share watermarks** | Strips Locket overlay watermarks from shared History and Moment images while preserving normal saving and scaling. [Toggle in Settings: Live] |
| **Retro film date stamp** | Imprints a glowing 90s film-camera date stamp ('26 12 06) in the bottom-right corner of captured and uploaded Moment photos with 4 styles. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default date stamp style, Default date stamp corner, Default LED glow color</sub> |
| **Save &amp; share any moment** | Unlocks History sharing on restricted/celebrity accounts, exports raw video Memories as MP4, and removes Rewind watermarks. [Toggle in Settings: Restart] |
| **Scheduled Locket Queue &amp; 1-Tap Reminders** | Schedule photos &amp; captions for exact times (00:00, 23:00, or daily streak guard) with BigPicture notifications that auto-copy captions and stage the photo in 1 tap (Studio #28). [Toggle in Settings: Live] |
| **Screenshot &amp; recording privacy** | Blocks Android 14+ screenshot detection callbacks, strips FLAG_SECURE restrictions, and disables Sentry UI screenshot capture. [Toggle in Settings: Live] |
| **Selfie screen-flash boost** | Boosts display brightness to 100% before front-camera capture (with configurable warm-up delay and guaranteed restore) and lets you customize the softbox flash color tone. [Toggle in Settings: Live (peak brightness) / Restart (tone &amp; delay)]<br><sub>Options: Default screen-flash RGB tone, Selfie flash brightness (%), Boost screen brightness to 100%, +1 more</sub> |
| **Settings menu** | Adds a Locket-styled 'Locket Patches' bottom sheet inside Locket's Support settings to toggle patches live or on restart, plus a master Pause all patches switch.<br><sub>Options: Default diagnostic logging mode</sub> |
| **Show usernames in friend lists** | Always displays each account's @username under their display name in friend search results and suggestions. [Patch-time only] |
| **Smooth camera UI render** | Moves CameraConfig capture overrides off the synchronous React Native JS render thread to reduce camera UI jank. [Patch-time only] |
| **Spoof Firebase signing certificate** | Spoofs Locket's original release certificate SHA-1 for Firebase Installations, Remote Config, App Check, and Auth requests after re-signing. [Patch-time base dependency]<br><sub>Options: Original Firebase SHA-1</sub> |
| **Streak &amp; nudge silencer** | Unlocks Locket's built-in Notifications settings sheet, silences daily streak reminders and weekly Rollcall prompts live without muting friends' posts, and optionally hides streak UI counters. [Toggle in Settings: Live]<br><sub>Options: Silence daily streak reminders, Silence weekly Rollcall prompts, Hide streak counters in UI</sub> |
| **Text-Only Aesthetic Locket Status Studio** | Compose square 1080×1080 text-only mood &amp; quote Lockets across 8 themes without covering your camera, save to DCIM/Locket, or stage directly onto your next snap. [Toggle in Settings: Live]<br><sub>Options: Default Text Status theme</sub> |
| **Unlimited captions** | Raises Moment caption line/character caps and displays full multi-line captions in History without 4-line truncation. [Toggle in Settings: Restart]<br><sub>Options: Max caption lines, Max multi-line characters, Max single-line characters, +1 more</sub> |
| **Unlock Catch Up deck** | Enables Locket's hidden swipeable Catch Up card stack on widget taps and exposes the Catch-Up Preview row in Settings. [Toggle in Settings: Restart]<br><sub>Options: Always open Catch Up on widget tap</sub> |
| **Unlock Gold** | Unlocks client-side Locket Gold features and preserves custom Gold app icons, widget frames, and camera themes across launches. [Toggle in Settings: Restart] |
| **Unlock Groups chat, creation &amp; Rollcall** | Unlocks Locket Group Chat &amp; Group Creation (groups_feature_mode=enabled), raises the client group member cap, and enables Weekly Rollcall, Privacy Choices settings, and upload-failure alerts. [Toggle in Settings: Restart]<br><sub>Options: Client group member limit</sub> |
| **Unlock QR code &amp; scanner** | Enables Locket's hidden 3D gyroscope QR profile card and in-app camera QR friend scanner. [Toggle in Settings: Restart] |
| **Unlock all caption overlays** | Unlocks Music, Weather, Location, Review, Streak, and all time-locked decorative camera overlays 24/7. [Toggle in Settings: Restart] |
| **Unmirror front camera** | Horizontally flips front-camera selfies so preview and uploaded photos match what you see. [Toggle in Settings: Restart (defaults OFF)] |
| **Unsend &amp; delete** | Unlocks Group Chat message unsend, removes the 24-hour DM unsend limit, and enables deleting any History moment. [Toggle in Settings: Restart]<br><sub>Options: Skip confirmation prompts</sub> |
| **Upload size debug** | Shows the exact photo/video file size as a toast and log entry right before Firebase Storage upload. [Toggle in Settings: Live, opt-in] |
| **Upload videos from camera roll** | Allows selecting and uploading videos from the device gallery alongside photos. [Patch-time only; requires Unlock Gold]<br><sub>Options: Max video file size (MiB)</sub> |
| **VIP friends incoming auto-save** | Star chosen VIP friends in Settings to automatically archive their incoming photos &amp; videos in full resolution to DCIM/Locket/VIP with deduplication. [Toggle in Settings: Live, default OFF]<br><sub>Options: Save into DCIM/Locket/VIP subfolder</sub> |
| **VIP home widget, slideshow &amp; frames** | Pin VIP or Favorite photos onto the home-screen widget with rotating slideshow and Gold Glow, Neon Cyber or Polaroid frames. [Toggle in Settings: Live]<br><sub>Options: Default VIP Widget photo mode, Default VIP Widget frame style</sub> |
| **Video GPU filters, date stamp &amp; no-crop** | Applies your active GPU film color filters, Retro Date Stamp, or No-Crop letterbox fit directly onto recorded and uploaded videos inside Media3 OpenGL. [Toggle in Settings: Live]<br><sub>Options: Sync active camera filter to videos, Imprint Retro Date Stamp on videos, Default No-Crop video fit</sub> |
| **Video Speed (Slow-Mo / 2×) &amp; Mute Export** | Change recorded &amp; gallery video speed (0.5× Cinematic Slow-Mo to 2.0× Time-Lapse) or strip video audio cleanly via Media3 Transformer. [Toggle in Settings: Live]<br><sub>Options: Default video export speed, Strip audio on video export</sub> |
| **Video Voice FX &amp; Custom MP3/M4A BGM Mixer** | Modulate recorded &amp; uploaded video voice pitch (Chipmunk, Deep Bass, Helium, Nightcore) via Media3 and mux local MP3/M4A background music into MP4 exports in Studio #27. [Toggle in Settings: Live]<br><sub>Options: Default Video Voice FX</sub> |
| **Video autoplay &amp; data saver** | Controls video moment autoplay (Always, Wi-Fi / unmetered only, or Tap to play), gates cellular video prefetching until tapped, and optionally starts videos muted with tap-to-unmute. [Toggle in Settings: Restart]<br><sub>Options: Video autoplay, Start videos muted</sub> |
| **Vietnamese viral caption pack** | Adds 12 Vietnamese Gen Z gradient caption cards (🇻🇳 Trend VN) and optional custom gradient caption cards to Locket's caption picker alongside Extra caption presets. [Toggle in Settings: Restart]<br><sub>Options: Custom gradient captions (optional)</sub> |
| **Virtual horizon level &amp; live sensor HUD** | Draws a zero-permission Leica/iOS tilt horizon spirit level (snaps Gold at 0°/90°), optional live ISO/shutter/aperture HUD strip, and optional VisionCamera 5 native debug overlay unlock. [Toggle in Settings: Live]<br><sub>Options: Show virtual horizon spirit level, Haptic micro-tick on flat level, Show live ISO / shutter telemetry HUD, +1 more</sub> |
| **Volume zoom &amp; self-timer** | Repurposes volume keys on the camera screen to step zoom stops or zoom smoothly ±0.5x (or restore stock shutter / system volume), and adds a live customizable 1–60 s photo &amp; video self-timer with viewfinder countdown HUD. [Toggle in Settings: Live]<br><sub>Options: Default volume rocker action, Default camera self-timer (seconds), Show viewfinder timer button</sub> |
| **Weather &amp; location overlay spoofer** | Spoof custom temperature, weather condition icons, day/night state, and custom city names inside Locket's live Weather &amp; Location overlays. [Toggle in Settings: Live, default OFF]<br><sub>Options: Default spoof Weather enabled, Default spoofed temperature (°C), Default spoofed weather condition, +2 more</sub> |
| **Widget Shuffle, Privacy Blur Tile &amp; .zaxor Backup** | Adds 1-tap Home Widget memory shuffle, a Quick Settings 'Blur Widget' privacy tile, and passphrase-encrypted AES-256-GCM .zaxor All-in-One archive backup bundling Settings, custom LUTs &amp; Fonts. [Toggle in Settings: Live] |
| **Widget refresh control** | Customize the home-screen widget background refresh interval (0 = Manual only, 1-14 min AlarmManager, 15-720 min WorkManager) with live rescheduling. [Toggle in Settings: Live]<br><sub>Options: Widget refresh interval (minutes), Stealth widget open</sub> |
| **iOS-smooth History &amp; archive boost** | Unlocks 5,000-moment local archive (90d cache), 3x faster History pagination, 7-day friend profile cache, 24x parallel CDN downloads (OkHttp), 768 MiB Glide disk cache, and silences App Check stalls for buttery iOS-like scrolling with 100+ friends. [Toggle in Settings: Restart] |

---

## Messenger (com.facebook.orca)

<img src="https://publicmetadata.co.uk/com.facebook.orca" width="48" height="48" alt="">

**Supported versions:** `589.0.0.118.98` `588.1.0.66.98`

| Patch | Details |
|---|---|
| **AMOLED pure black theme** | Applies pure #000000 AMOLED backgrounds, status bar, and navigation bar in Dark Mode at the Activity window layer with zero hot-path Context.getColor CPU overhead. [Toggle in Settings: Live] |
| **Allow landscape** | Unlocks landscape rotation across Messenger following your phone's auto-rotate setting while keeping calls and camera upright (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Allow screenshots &amp; screen recording** | Removes FLAG_SECURE restrictions on ephemeral, disappearing, View Once, and Quicksnap viewers so screenshots and screen recordings work freely. [Toggle in Settings: Live] |
| **Android Auto messages** | Unlocks Android Auto messaging notifications and appends the invisible Mark-as-Read action required for car readout and reply (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| **Appear offline** | Hides your online presence across MSYS, DGW PresenceWriteRequest, and MQTT /set_client_settings while keeping other people's green active dots visible. [Toggle in Settings: Live] |
| **Ask before a call** | Shows a localized confirmation dialog before starting an audio or video call so accidental taps never ring anyone. [Toggle in Settings: Live] |
| **Ask before messaging strangers** | Holds the first Send tap in a 1-on-1 chat with someone you aren't friends with; tap Send again within 5 seconds to confirm. [Toggle in Settings: Live] |
| **Auto reply to messages** | Automatically replies to matching or all incoming messages via Messenger's notification RemoteInput (works in E2EE chats with anti-loop protection &amp; cooldowns). [Toggle in Settings: Live] |
| **Bigger chat preview** | Expands the long-press chat preview sheet to 65% of screen height with drag-to-scroll support. [Toggle in Settings: Live] |
| **Biometric &amp; PIN app lock** | Adds an opt-in non-root BiometricPrompt &amp; device-PIN lock with a fail-closed FLAG_SECURE shield that automatically re-locks after backgrounding (immune to Master Pause). [Toggle in Settings: Live] |
| **Block Meta AI chats** | Stops direct conversations with Meta AI and AI bots from opening via search, links, or the chat list. [Toggle in Settings: Live] |
| **Block screenshot &amp; recording alerts** | Blocks Messenger's screenshot and screen-recording detection observers, Android 14 ScreenCaptureCallback, Android 15 ScreenRecordingCallback, and ephemeral SCREENSHOT GraphQL alerts. [Toggle in Settings: Live] |
| **Blur behind menus (Android 12+)** | Adds native GPU backdrop blur behind long-press message/chat menus, popup sheets, and dialogs on Android 12+. [Toggle in Settings: Live] |
| **Bold and italic text** | Adds Bold and Italic Unicode formatting actions to the text selection menu inside Messenger's composer. [Toggle in Settings: Live] |
| **Change Photos picker package** | Redirects Messenger's media-tray Google Photos shortcut to a custom patched Photos package name (e.g., app.morphe.android.apps.photos).<br><sub>Options: Custom Photos package</sub> |
| **Chat bar buttons in + menu** | Consolidates extra composer bar buttons (camera, gallery, voice) cleanly into the '+' menu using structural flag discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Chat focus timer &amp; break reminder** | Tracks active foreground Messenger session duration 100% locally (zero background battery drain) and displays a gentle break reminder after your chosen focus limit (15-60 min). [Toggle in Settings: Live] |
| **Clean tracking URLs** | Unwraps l.facebook.com / l.messenger.com link shims and strips fbclid, utm_*, igsh, si, and referral tracking parameters before opening clicked links. [Toggle in Settings: Live] |
| **Clone install** | Renames Messenger's package name, providers, permissions, shortcuts, and self-targeted intents so a second independent Messenger copy installs cleanly beside stock Messenger. [Opt-in]<br><sub>Options: Cloned package name, Cloned app label</sub> |
| **Custom &amp; outlined tab icons** | Hooks TabBarPresenter.createRenderInfo so each bottom navigation tab can display custom PNG or outlined icons without touching any extra local registers. [Toggle in Settings: Restart] |
| **Custom app name** | Changes Messenger's launcher display label in AndroidManifest.xml.<br><sub>Options: Custom app name</sub> |
| **Custom home header** | Replaces the Messenger wordmark at the top of the chat list with your own custom title and optional centering. [Toggle in Settings: Live] |
| **Custom launcher icon** | Restyles Messenger's adaptive launcher icon to minimal monochrome white-on-black or black-on-white at patch time (keeps Android 13 themed icon intact). [Toggle in Settings: Restart]<br><sub>Options: Launcher icon style</sub> |
| **Custom new-message notification sound** | Replaces Messenger's packaged new-message, send, sent, or in-app raw audio resources (.ogg/.m4a/.mp3/.wav &lt;= 1 MB) by SHA-256 hash at patch time.<br><sub>Options: New message notification sound path, Send sound path, Sent sound path, +1 more</sub> |
| **Customize message actions** | Lets you hide unwanted entries from the message long-press action bar (Reply, Forward, Copy, Delete, Bump, Pin) with live filtering. [Toggle in Settings: Live] |
| **Disable Audience Network** | Disables Meta Audience Network ad SDK activities in Messenger's manifest so third-party ad activities cannot launch. |
| **Disable disappearing messages swipe-up** | Prevents accidental upward overscroll gestures inside a chat from toggling disappearing messages mode. [Toggle in Settings: Live] |
| **Enable chat heads &amp; split screen** | Unlocks Chat Heads and Android 11+ Native Bubbles (with Bubble keyboard inset fix) and enables full Android multi-window split-screen support in AndroidManifest. [Toggle in Settings: Restart] |
| **Export message log (TXT &amp; JSON)** | Adds 1-tap TXT and JSON archive export inside the local Message &amp; Unsent Log modal with Android 13+ sensitive clipboard protection. [Toggle in Settings: Live] |
| **Fix Photos picker button not opening** | Bypasses Meta's SecureContextHelper IntentScope filter on both xapp and legacy media pickers so tapping Photos/Gallery always launches cleanly. |
| **Fix videos in chat heads** | Uses TextureView over SurfaceView for videos in chat heads and Groot players to prevent black or stuck video frames (null-safe). [Toggle in Settings: Live] |
| **Fix videos that won't send (xHE-AAC)** | Transparently re-encodes xHE-AAC audio tracks to AAC-LC using Android MediaCodec so shared and picked videos always send cleanly. [Toggle in Settings: Live] |
| **GmsCore support** | Redirects Google Play Services, C2DM push, and CredentialManager availability checks to microG / GmsCore so Messenger runs on de-Googled devices without Play Services. [Opt-in]<br><sub>Options: GmsCore vendor group ID</sub> |
| **Hide AI sticker tools** | Hides AI-generated sticker tabs and GenAI sticker suggestion rows in the sticker tray. [Toggle in Settings: Restart] |
| **Hide AI unread summaries** | Hides Meta AI 'Summarize N unread messages' floating pills, unread divider summary links, and inbox summary pills. [Toggle in Settings: Live] |
| **Hide Add friend button** | Removes the Add Friend shortcut button from conversation title bars in both legacy and newer bar layouts. [Toggle in Settings: Live] |
| **Hide Chat Moments** | Hides the Chat Moments navigation folder from your Messenger sidebar and tabs. [Toggle in Settings: Restart] |
| **Hide Create story tile** | Removes the Create story tile at the start of the stories and notes row (588/589 dynamic parameter discovery). [Toggle in Settings: Live] |
| **Hide Customize button** | Hides the Customize chat action button on conversation details screens. [Toggle in Settings: Restart] |
| **Hide Facebook buttons &amp; shortcuts** | Hides cross-app Facebook toolbar buttons, Marketplace/FB drawer shortcuts, profile links, and share-to-Facebook buttons. [Toggle in Settings: Restart] |
| **Hide Friend Requests** | Hides inline Friend Request cards inside the main chat list. [Toggle in Settings: Restart] |
| **Hide Instants + button** | Hides the floating Instants/Quicksnap + button on the right edge of your chat list and under chat heads. [Toggle in Settings: Live] |
| **Hide Mark as read action** | Hides the Mark as read row from chat-list long-press menus. [Toggle in Settings: Restart] |
| **Hide Notifications tab** | Hides the Notifications (Jewel) tab from the bottom navigation bar. [Toggle in Settings: Restart] |
| **Hide People You May Know** | Hides People You May Know suggestion sections at the top and bottom of your inbox. [Toggle in Settings: Restart] |
| **Hide People tab** | Hides the People tab from the bottom navigation bar. [Toggle in Settings: Restart] |
| **Hide Recent Reels in Search** | Removes recently viewed Reels rows from Messenger Search null-state results. [Toggle in Settings: Live] |
| **Hide Reels badge** | Hides distracting Reels badges on chat rows and previews. [Toggle in Settings: Restart] |
| **Hide Stories tab** | Removes the Stories tab from Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Hide Suggested in Search** | Removes null-state Suggested sections and People You May Know rows inside Messenger Search. [Toggle in Settings: Live] |
| **Hide View profile in empty chat** | Hides the View profile action button on the empty conversation header. [Toggle in Settings: Live] |
| **Hide Your story when sharing** | Removes Messenger's Your Story target from Android's share sheet and the in-app Send-to list so you never post to Story by mistake. [Toggle in Settings: Live] |
| **Hide ad context banner** | Hides click-to-message ad context banners inside business conversations. [Toggle in Settings: Restart] |
| **Hide avatar stickers tab** | Hides the 3D Meta Avatar tab from the sticker keyboard. [Toggle in Settings: Restart] |
| **Hide business suggested replies** | Hides automatic business suggested reply chips inside chats. [Toggle in Settings: Restart] |
| **Hide business typing suggestions** | Hides business suggest-as-you-type prompts in message composers. [Toggle in Settings: Restart] |
| **Hide call buttons** | Removes audio and video call buttons from chat top bars, business bars, and the New Message screen so you cannot tap one by accident. [Toggle in Settings: Live] |
| **Hide chat menu items** | Lets you hide chosen entries from the chat-list long-press context menu while keeping at least one row visible. [Toggle in Settings: Live] |
| **Hide chat promotions** | Hides QuickPromotion banners inside open conversations. [Toggle in Settings: Restart] |
| **Hide chosen chats from list** | Lets you hide selected conversations from the main inbox list and unhide them anytime inside the Messenger X0R Vault. [Toggle in Settings: Live] |
| **Hide delivery receipts** | Prevents Messenger from publishing /t_dr_batch delivery receipts after draining the batch safely (no queue pile-up). [Toggle in Settings: Live] |
| **Hide event promotions** | Hides Meta event promotion cards and upsell prompts. [Toggle in Settings: Restart] |
| **Hide games in calls** | Removes in-call games from video call menus and sharing lists (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| **Hide growth &amp; notes upsell prompts** | Hides growth promotion cards and repetitive Notes NUX upsell bottom sheets. [Toggle in Settings: Restart] |
| **Hide inbox ads** | Filters sponsored ad threads (AdContextData) directly out of the Messenger inbox list on Messenger 588/589+. [Toggle in Settings: Live] |
| **Hide inbox promotions** | Hides QuickPromotion banners in your Messenger thread list. [Toggle in Settings: Restart] |
| **Hide inbox subtabs** | Hides the secondary inbox filter subtab bar (Chats / Channels / Unread). [Toggle in Settings: Restart] |
| **Hide joined community chats** | Keeps subscribed Facebook Community channels out of your main Chats inbox while leaving them accessible in Communities. [Toggle in Settings: Live] |
| **Hide messages with chosen words** | Masks messages containing your chosen keywords as [hidden] locally and suppresses their notifications without deleting anything. [Toggle in Settings: Live] |
| **Hide new message button** | Removes the Compose / New Message button from the top toolbar of the Chats screen. [Toggle in Settings: Live] |
| **Hide pictures on Blocked list** | Hides profile pictures on the Blocked accounts list while keeping names and the Unblock button. [Toggle in Settings: Live] |
| **Hide profile menu items** | Hides chosen entries from the in-chat sender-avatar popup menu using MenuItem.setVisible(false) so click indices stay aligned. [Toggle in Settings: Live] |
| **Hide read receipts** | Prevents Messenger from sending 'Seen' read receipts in both standard and E2EE MSYS chats while preserving manual Mark as read and local unread clearing. [Toggle in Settings: Live] |
| **Hide recent photo card** | Stops the quick-send card above the message box that suggests sending your latest screenshot or photo. [Toggle in Settings: Live] |
| **Hide stories and notes tray** | Hides the horizontal Stories and Notes tray at the top of the Chats inbox. [Toggle in Settings: Restart] |
| **Hide strangers in Search** | Removes non-contact strangers and More People suggestions from Messenger Search results. [Toggle in Settings: Live] |
| **Hide tab badges** | Hides red unread dots and badge counters on bottom navigation tabs and the top Facebook button. [Toggle in Settings: Restart] |
| **Hide tab bar while scrolling** | Enables Messenger's native scroll-away behavior so the bottom navigation bar smoothly hides as you scroll down your chat list (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Hide tab labels** | Removes text labels beneath bottom navigation icons while keeping accessibility descriptions intact. [Toggle in Settings: Restart] |
| **Hide typing indicator** | Prevents others from seeing 'Typing...' in both regular and E2EE MSYS conversations. [Toggle in Settings: Live] |
| **Hold stories at the end** | Prevents stories from automatically advancing after the timer or video finishes so you can read at your own pace. [Toggle in Settings: Live] |
| **Install beside Meta apps** | Namespaces shared Meta signature permissions in AndroidManifest and DEX so patched Messenger installs cleanly beside Facebook and other Meta apps without breaking component security. |
| **Invisible / dimmed buttons** | Dims or makes chosen toolbar and composer buttons visually transparent (0%-75%) while keeping their full tap areas responsive. [Toggle in Settings: Live] |
| **Jump to first message or date** | Adds a floating Jump-to-Top &amp; Date-Picker control inside conversations so you can page back to the very first message or any calendar date automatically. [Toggle in Settings: Live] |
| **Keep &amp; replay Quicksnap &amp; View Once** | Blocks local and server mark-seen / expiration calls for Quicksnap (consumption repo + GraphQL FBQuicksnapMarkSeenMutation) and View Once media across Classic, GraphQL, and E2EE MSYS chats so snaps can be replayed indefinitely without notifying the sender. [Toggle in Settings: Live] |
| **Keep a renamed copy working** | Fixes encrypted backup prefs, TAM attachment authority checks, and push dedup provider URIs so renamed/cloned Messenger copies run cleanly. [Always active when applied] |
| **Keep chat pop-ups** | Prevents Messenger from demoting the chat notification channel importance to silent and automatically restores pop-ups unless lowered manually. [Toggle in Settings: Live] |
| **Keep emoji search on emoji** | Prevents typing in Messenger's emoji search box from jumping over to sticker search. [Toggle in Settings: Live] |
| **Keep screen awake** | Keeps the display awake (FLAG_KEEP_SCREEN_ON) while Messenger is active in the foreground. [Toggle in Settings: Live] |
| **Keep taps in chat preview** | Prevents accidental taps on the long-press chat preview from opening the chat and sending Seen so you can safely scroll and interact inside the preview. [Toggle in Settings: Live] |
| **Keep the search bar** | Keeps the full search bar at the top of your chat list instead of collapsing it into a toolbar icon (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Keep unsent messages** | Intercepts ACTION_REVOKE_MESSAGE intents to prevent message removal and flags recalled message IDs in the Messenger X0R Message Log. [Toggle in Settings: Live] |
| **Liquid glass floating tab bar** | Styles Messenger's bottom navigation bar as a floating translucent rounded capsule with adaptive dark/light contrast and automatic clean stock restoration. [Toggle in Settings: Live] |
| **Live captions on calls** | Pipes far-end call audio into Android 13+ on-device SpeechRecognizer to render live real-time captions during voice and video calls without root. [Toggle in Settings: Restart] |
| **Mark as read button in chat** | Adds a floating blue checkmark button in chat: tap to mark the conversation read locally without sending Seen, or long-press to confirm sending a remote Seen receipt while Hide read receipts is active. [Toggle in Settings: Live] |
| **Mark as read stays on this phone** | Clears bold unread indicators and unread badge counts locally on your phone when tapping Mark as read without notifying the sender, persisting across restarts and resetting on new messages or Mark as unread. [Toggle in Settings: Live] |
| **Mark chats read locally when opened** | Marks conversations read locally on your phone (clearing bold text and badge counts) whenever Hide read receipts holds back Seen on chat open. [Toggle in Settings: Live] |
| **Material You dynamic theme** | Re-tints Messenger's dark surfaces and Mig DarkColorScheme with your Android 12+ Material You Monet wallpaper palette (graceful tinted palette on API 26-30) with zero hot-path overhead. [Toggle in Settings: Live] |
| **Message log** | Captures incoming messages (including muted chats) locally inside app-private storage with searchable viewer &amp; unsent badges inside Messenger X0R. [Toggle in Settings: Live] |
| **Native floating tab bar** | Enables Messenger's built-in floating pill navigation bar and overlay container using structural M4TabNavigationFragment discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Notify for restricted chats** | Delivers notifications for restricted contacts while keeping your active status and read receipts hidden from them. [Toggle in Settings: Live] |
| **Offer View once in every chat** | Always offers the View once toggle inside the media gallery picker across all conversations including group chats. [Toggle in Settings: Live] |
| **Open links externally** | Opens clicked web links in your default external browser instead of Messenger's built-in in-app browser. [Toggle in Settings: Live] |
| **Open settings from logo &amp; menu** | Lets you long-press the top Chats wordmark or Menu header title to open the Messenger X0R Control Hub directly. [Toggle in Settings: Live] |
| **Open your gallery app** | Redirects Messenger's gallery button to your phone's native gallery app via a translucent helper Activity with full image and video MIME support. [Toggle in Settings: Live] |
| **Paste photo into composer** | Routes photos pasted from your keyboard or clipboard into Messenger's editor instead of sending immediately so you can review or caption them. [Toggle in Settings: Live] |
| **Pin more chats locally** | Raises Messenger's pinned-conversation cap up to 20 chats locally and keeps overflow pinned chats ordered right below server pins (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| **Play sound in open chat** | Plays Messenger's in-app incoming message sound even when the conversation is already open on screen (respects ringer &amp; app sound settings). [Toggle in Settings: Live] |
| **Play video links in chat** | Plays YouTube, TikTok, Instagram, and Facebook video links inside a clean floating in-chat embed dialog with automatic cookie and storage wipe on close. [Toggle in Settings: Live] |
| **Preview chats on long press** | Enables Messenger's long-press chat preview so you can peek at messages without marking them read (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Put gallery picks in chat** | Forces Messenger's composer attachment preview tray enabled so photos and videos picked from your gallery land cleanly inside the chat input bar. [Toggle in Settings: Live] |
| **Put words above photo** | Sends your typed composer caption ahead of attached photos and videos so your text message lands above the media bubble. [Toggle in Settings: Live] |
| **Quick reply templates &amp; canned phrases** | Stores up to 32 offline reusable reply templates with category tags, instant keyword search, and 1-tap clipboard copy inside Messenger X0R Settings. [Toggle in Settings: Live] |
| **Quicksnap Select All recipients** | Adds a 1-tap draggable ✓ Select All / Clear All pill (with automatic multi-page loading) to both Quicksnap Audience Picker and Audience List Editor so you can select all friends at once instead of tapping each person one by one. [Toggle in Settings: Live] |
| **Quiet incoming calls** | Silences incoming call ringtones, vibration, and full-screen pop-ups while keeping Answer/Decline in the notification shade. [Toggle in Settings: Live] |
| **Quiet mode** | Silences incoming message and call notifications during a timed break or nightly schedule while letting Special Contacts break through. [Toggle in Settings: Live] |
| **Record calls** | Records both sides of voice and video calls via WebRTC Java audio threads into WAV files saved under Recordings/Messenger Calls with a floating Record/Stop pill. [Toggle in Settings: Restart] |
| **Remove Meta AI** | Removes Meta AI surfaces (floating AI FAB, AI/MUSE bottom tabs, toolbar button, Create/Chat with AIs drawer items, and dynamic Meta AI MobileConfig flags). [Toggle in Settings: Live / Restart for tabs] |
| **Remove QuickSnap** | Removes Messenger's QuickSnap / Instants / S'more ephemeral photo sharing from the inbox tray, corner peek, toolbar, jewels, widgets, and push notifications. |
| **Restore old emoji drawer** | Disables Meta's redesigned emoji drawer using structural flag discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Restore screens on re-signed builds** | Restores Meta self-signature trust and FBNS push checks on re-signed Messenger builds, and enables fallback launching for Threads and Instagram links. |
| **Save Quicksnap &amp; View Once media** | Adds a draggable 💾 Save button to Quicksnap and View Once viewers (with optional Auto-Save for Quicksnap) and unlocks native Save/Forward actions on E2EE View Once photos and videos using 100% non-root Android MediaStore. [Toggle in Settings: Live] |
| **Save any story** | Adds Messenger's native Save option to the More options menu on other people's photo and video stories (589 Redex-merged click dispatcher aware). [Toggle in Settings: Live] |
| **Save button for voice messages** | Hooks Messenger's message More/context menu params so voice messages expose a direct non-root Save audio action into Music/Messenger. [Toggle in Settings: Live] |
| **Save voice messages you play** | Automatically saves each voice message you play to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated). [Toggle in Settings: Live] |
| **Scheduled messages** | Lets you queue scheduled messages (with exact or inexact AlarmManager fallback and reboot re-arming) and dispatch them through Messenger's native DirectReply pipeline. [Toggle in Settings: Live] |
| **Screen refresh rate** | Requests your chosen display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows with zero extra DEX hooks. [Toggle in Settings: Live] |
| **Search saved messages offline** | Adds an offline full-text SQLite message search screen running in an isolated ':zaxorsearch' process (zero POSIX lock interference) to search locally cached chat history. [Toggle in Settings: Live] |
| **Secure chat &amp; hide in Recents** | Applies FLAG_SECURE to Messenger activities to blank chat previews in Android Recents and block unauthorized screen capture. Conflict-aware with Allow screenshots. [Toggle in Settings: Live] |
| **See-through floating tab bar** | Applies configurable frosted translucency (30%-85%) to Messenger's floating tab bar fill, hairline border, and shadows while keeping active icons crisp. [Toggle in Settings: Live] |
| **Seen &amp; deleted message markers** | Draws subtle vector indicators beside incoming message bubbles whose Seen receipt is still held back (blue eye) or messages unsent by the sender (orange bubble) on 589 grouped Litho rows. [Toggle in Settings: Live] |
| **Select all chats in multi-select** | Adds Select All / Unselect All support inside Messenger's inbox multi-select bulk actions bar. [Toggle in Settings: Live] |
| **Send Instants from gallery** | Hooks Quicksnap / Instants capture frame decoding (588 direct callback &amp; 589 refactored pipeline) so you can pick and center-crop any EXIF-oriented gallery photo as an Instant. [Toggle in Settings: Live] |
| **Send photos at original quality** | Preserves full-resolution JPEG photo uploads (up to 20 MB) by disabling native UIT downscaling and passing original JPEG bytes through DefaultMediaTranscoder. [Toggle in Settings: Live] |
| **Send videos without re-encoding** | Keeps original video quality by bypassing bitrate-triggered re-encoding on uploads up to 25 MB in DefaultMediaTranscoder. [Toggle in Settings: Live] |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Messenger X0R' control hub inside Messenger Settings, optional ⚙ X0R quick pill on Chats, launcher dynamic shortcut, and zaxor-messenger://settings deep link with live search, Master Pause, CrashGuard safe mode, Message Log viewer, and JSON backup/restore.<br><sub>Options: Default settings language</sub> |
| **Show 40-character recovery code** | Restores the 40-character recovery code row inside end-to-end encrypted Message Storage settings (resolved dynamically from FRSC strings). [Toggle in Settings: Live] |
| **Show Instants tab** | Adds the Quicksnap Instants camera tab into Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Show Menu tab** | Restores the dedicated Menu tab in the bottom navigation bar using zero hardcoded MobileConfig IDs. [Toggle in Settings: Restart] |
| **Show People tab** | Adds the classic People contacts tab back into Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Show Settings tab** | Adds the dedicated Me/Settings tab into Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Show pinned messages bar** | Shows a clickable pinned-messages button inside MSYS and E2EE conversations that directly opens Messenger's native MsysPinnedMessagesListBottomSheet. [Toggle in Settings: Live] |
| **Skip passkey sign-in** | Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval. [Toggle in Settings: Live] |
| **Slide chats in and out** | Applies smooth iOS-style horizontal slide animations when opening and closing conversations without breaking chat heads or bubbles. [Toggle in Settings: Live] |
| **Smaller Stories &amp; Notes row** | Scales down Messenger's horizontal Stories and Notes tray at the top of your inbox (75%-95%) with width-compensated padding so more conversations fit on screen. [Toggle in Settings: Live] |
| **Special contacts tracker** | Passively tracks online/offline status and typing events for your chosen VIP contacts (0 extra network requests) and lets them break through Quiet Mode. [Toggle in Settings: Live] |
| **Spoof install source** | Reports Google Play Store (com.android.vending) as Messenger's installer package across PackageManager, InstallSourceInfo, and PackageInstaller checks. [Opt-in]<br><sub>Options: Installer package name</sub> |
| **Spoof package version** | Raises android:versionCode in AndroidManifest.xml (default 2147483647) to stop Play Store auto-updates while preserving Messenger's real versionCode for its own internal self-reads (AppComponentManager/JobScheduler/ACRA).<br><sub>Options: Spoofed versionCode</sub> |
| **Square profile pictures** | Reshapes Messenger profile pictures and story rings into crisp squares or rounded squares across Vito RoundingOptions, UserTile drawables, and Story rings. [Toggle in Settings: Restart] |
| **Stop MQTT telemetry** | Drops MQTT telemetry topics (/mqtt_health_stats, /fbns_exp_logging, /t_rtc_log) and switches health keepalives to plain pings. [Toggle in Settings: Live] |
| **Stop Meta PhoneID sync** | Stops cross-app Meta PhoneID package enumeration and ordered broadcasts between Meta apps. [Toggle in Settings: Live] |
| **Stop ad attribution uploads** | Stops LatStatusJob from reading Google Advertising ID and uploading attribution state to Meta. [Toggle in Settings: Live] |
| **Stop ad impression &amp; click events** | Stops inbox visibility impression events (inbox2_vr) and click-to-message ad entry reporting. [Toggle in Settings: Live] |
| **Stop analytics uploads** | Stops Analytics2 upload services/receivers (releasing starter wakelocks cleanly), in-process upload starters, and native XAnalytics flush timers. [Toggle in Settings: Live] |
| **Stop attention dwell tracking** | Stops Messenger from logging fine-grained attention dwell timestamps (fb_ads_fine_grained_dwell). [Toggle in Settings: Live] |
| **Stop nearby Wi-Fi &amp; Bluetooth scans** | Stops Messenger's background Wi-Fi, Bluetooth, and location scan timers and masks SSID/BSSID reads outside WebRTC calls. [Toggle in Settings: Live] |
| **Swipe between bottom tabs** | Wraps Messenger's main tab host so you can swipe left and right cleanly across bottom navigation tabs while respecting horizontal Stories carousels. [Toggle in Settings: Live] |
| **Thin story rings** | Draws thinner colored story rings around profile pictures at your chosen thickness (and suppresses rings automatically when Stories tray is hidden). [Toggle in Settings: Live] |
| **Translucent blurred chat bars** | Applies frosted translucent top header and bottom composer backdrops inside conversations with GPU RenderEffect blur on Android 12+ (clean translucent tint on API 26-30). [Toggle in Settings: Live] |
| **Typing indicator in chat list** | Shows 'typing...' directly over a conversation's last message in your inbox list without opening the chat (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Unsend several messages** | Populates the neutral 'Pick more' action in Messenger's Unsend dialog so you can select and unsend multiple own messages in one batch. [Toggle in Settings: Live] |
| **Use phone camera app** | Routes Messenger's chat camera button to your device's native Camera app via a non-exported capture Activity and ContentProvider for crisp native HDR/night shots. [Toggle in Settings: Live] |
| **Use system emoji** | Renders emoji using your phone's native system emoji font instead of Meta's bundled emoji while keeping Messenger's Like thumb intact. [Toggle in Settings: Restart] |
| **Use system or custom font** | Replaces Meta's bundled Optimistic and Roboto typefaces across Messenger's layout, repository, Roboto loader, and composer EditText with your system or custom .ttf/.otf font. [Toggle in Settings: Restart] |
| **Use your own chat sounds** | Hooks Messenger's in-app sound player so you can pick your own send, sent, and in-app chat sounds at runtime without repatching. [Toggle in Settings: Live] |
| **View stories anonymously** | Prevents Messenger from reporting Story views back to Meta servers. [Toggle in Settings: Live] |
| **Write longer notes** | Raises the 60-character limit in Messenger Notes up to 500 characters (configurable live in Messenger X0R: 60 / 120 / 250 / 500). [Toggle in Settings: Live]<br><sub>Options: Default Note character limit</sub> |

---

## Netflix (com.netflix.mediaclient)

<img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="48" height="48" alt="">

**Supported versions:** `experimental 9.96.0 build 10 74962` `experimental 9.96.0 build 7 74946` `9.95.0 build 3 74918` `9.95.0 build 3 74917` `9.95.0 build 3 74836` `9.94.0 build 2 74898` `9.94.0 build 2 74816` `9.93.0 build 8 74889` `9.93.0 build 8 74808` `experimental 9.93.0 build 7 74878` `9.92.0 build 9 74772` `9.91.0 build 10 74833` `9.91.0 build 10 74752` `9.90.1 build 12 74736` `9.90.0 build 10 74793` `9.90.0 build 10 74712` `9.89.0 build 14 74684` `9.88.0 build 7 74729`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Remaps dark gray backgrounds and Activity windows to pure #000000 AMOLED black dynamically. [Toggle in Settings: Live (recreate screen)]<br><sub>Options: Keep subtle elevated card contrast</sub> |
| **Allow UI screenshots** | Strips Window FLAG_SECURE on Netflix UI screens (note: hardware-protected Widevine L1 video surfaces remain OS-enforced). [Toggle in Settings: Live] |
| **App refresh rate (60Hz / 90Hz / 120Hz)** | Controls Netflix's display refresh rate: Smart Cinema (120Hz silky Browse + 60Hz battery-saving Player) or locked 60Hz, 90Hz, or 120Hz. [Toggle in Settings: Live]<br><sub>Options: Default refresh rate mode</sub> |
| **Audio volume boost (Loudness Enhancer)** | Attaches Android's LoudnessEnhancer (+3 dB to +15 dB) and API 28+ DynamicsProcessing Cinema DSP (Night Mode DRC, Dialogue Clarity, Cinema Bass) to ExoPlayer's AudioTrack, live-adjustable without restart. [Toggle in Settings: Live]<br><sub>Options: Default volume boost gain (dB), Default Cinema Audio DSP preset</sub> |
| **Auto-pause on headphone disconnect** | Automatically pauses active playback whenever wired headphones are unplugged or Bluetooth audio disconnects (ACTION_AUDIO_BECOMING_NOISY). [Toggle in Settings: Live] |
| **Auto-select profile** | Remembers your chosen profile and automatically skips the "Who's Watching?" profile gate on cold startup (skips PIN-locked profiles). [Toggle in Settings: Live]<br><sub>Options: Cold launch only</sub> |
| **Auto-skip intros &amp; recaps** | Automatically taps Skip Intro and Skip Recap in Netflix's player. Individually toggleable in Netflix X0R Settings. [Toggle in Settings: Live]<br><sub>Options: Skip intros, Skip recaps, Auto-play Next Episode immediately</sub> |
| **Biometric &amp; PIN app lock** | Protects Netflix with Android BiometricPrompt / Device PIN authentication after leaving the app (100% non-root, API 28+). [Toggle in Settings: Live]<br><sub>Options: App Lock re-lock timeout</sub> |
| **Block UMA promo &amp; upsell popups** | Suppresses server-pushed UMA promo, survey, and plan-upsell dialogs/banners while preserving critical blocking account alerts unless overridden. [Toggle in Settings: Live]<br><sub>Options: Also block critical/blocking UMAs</sub> |
| **Block promo notifications &amp; permission nags** | Suppresses marketing/recommendation push notifications (messages &amp; NGC channels) and "Turn on Notifications" nag dialogs while preserving playback and download notifications. [Toggle in Settings: Live] |
| **Block telemetry &amp; analytics** | Strips Advertising ID / Install Referrer permissions, disables Firebase Analytics collection, and suppresses non-essential CL/Bugsnag telemetry uploads. [Toggle in Settings: Live]<br><sub>Options: Strip AD_ID &amp; Install Referrer permissions</sub> |
| **Bypass SSL pinning** | Trusts user-installed CA certificates via network_security_config and neutralizes OkHttp CertificatePinner / HostnameVerifier for HTTPS inspection proxies. [Patch-time opt-in] |
| **Bypass forced update** | Prevents Netflix from blocking playback or forcing an app upgrade via DeviceConfigData appMinVersion / maxAppLifeDays. [Toggle in Settings: Live] |
| **Bypass tamper protection** | Keeps a patched (re-signed) Netflix build from killing its own process after launch using bundled libnfkill.so. Non-root compatible and preserves Widevine L1. Required for all other Netflix patches. |
| **Cinema night filter, Extra-Dim &amp; OLED Blackout** | Adds Extra-Dim (below 1% brightness), warm blue-light night tint (Warm / Candle / Amber), and 1-tap OLED pure-black screen blackout to PlayerActivity. [Toggle in Settings: Live]<br><sub>Options: Default Extra-Dim strength, Default blue-light tint</sub> |
| **Custom app name** | Changes the Netflix launcher app name (default: Netflix X0R). [Patch-time]<br><sub>Options: App name</sub> |
| **Custom double-tap seek step** | Lets you customize double-tap forward/backward seek jump duration (5s, 10s, 15s, 20s, or 30s) live in Settings. [Toggle in Settings: Live]<br><sub>Options: Default double-tap seek step</sub> |
| **Custom hold-to-speedup rate** | Lets you customize Netflix's press-and-hold fast-forward speed (1.5x, 2.0x, 2.5x, or 3.0x) live in Settings. [Toggle in Settings: Live]<br><sub>Options: Default press-and-hold speed</sub> |
| **Custom player controls auto-hide timeout** | Lets you customize how quickly the player controls overlay fades out (1.5s, 3s, 5s, 10s, or Never auto-hide). [Toggle in Settings: Live]<br><sub>Options: Default controls auto-hide timeout</sub> |
| **Custom player orientation lock** | Lets you lock PlayerActivity to Landscape, Reverse Landscape, Sensor Landscape, Auto-Sensor, or Portrait (one-handed viewing in bed). [Toggle in Settings: Live]<br><sub>Options: Default player orientation lock</sub> |
| **Custom subtitle styling** | Overrides subtitle text color, font size (75%–175%), bottom vertical margin (2%–22%), font style (Bold/Serif/Mono), drop shadow / outline edge, and background opacity live inside Netflix X0R Settings. [Toggle in Settings: Live]<br><sub>Options: Default subtitle color, Default subtitle font size (%), Default subtitle vertical bottom margin (%), +1 more</sub> |
| **Declutter Home feed rows** | Selectively hides promo Billboard, Coming Soon / Trailers / Reminders, Top 10, and Clips / Trending rows from the Home feed. [Toggle in Settings: Live (pull-to-refresh)]<br><sub>Options: Hide top Billboard hero banner, Hide Coming Soon / Reminders / Trailers, Hide Top 10 rows, +1 more</sub> |
| **Default audio &amp; subtitle language** | Automatically selects your preferred audio language (Original, EN, JA, KO, VI, ZH...) and subtitle language (or Off) when starting playback without interfering with manual switching. [Toggle in Settings: Live]<br><sub>Options: Preferred audio language, Preferred subtitle language</sub> |
| **Default fill-screen video zoom** | Automatically enables crop-to-fill zoom on VideoViewContainer when playback starts to fill ultrawide phone displays; you can still pinch to zoom out anytime. [Toggle in Settings: Live] |
| **Disable Play Store auto-updates** | Bumps AndroidManifest versionCode by +10,000,000 so Google Play Store never silently overwrites your patched Netflix APK. [Patch-time]<br><sub>Options: versionCode offset</sub> |
| **Disable Post-Play credit shrink** | Automatically expands end credits back to full screen when Netflix shrinks the video into a Post-Play promo box. [Toggle in Settings: Live] |
| **Disable Smart Downloads &amp; Downloads For You** | Prevents Netflix Smart Downloads and Downloads For You from automatically downloading unsolicited titles while keeping manual downloads fully functional. [Toggle in Settings: Live] |
| **Disable autoplay** | Stops Netflix from auto-playing preview trailers while browsing and/or auto-advancing to the next episode. Each option is toggleable live in Settings. [Toggle in Settings: Live]<br><sub>Options: Stop preview autoplay, Stop next-episode autoplay</sub> |
| **Disable haptic feedback** | Silences View, Jetpack Compose, and Vibrator haptic feedback across the Netflix app and player controls. [Toggle in Settings: Live] |
| **Disable pause timeout** | Stops Netflix from closing the video player after several minutes of being paused, preserving your resume position. [Toggle in Settings: Live] |
| **Double-Back to exit** | Prevents accidental app exits from Netflix's root screen by requiring a second Back press within 2 seconds, without interfering with fragment/player Back or Android 13+ Predictive Back. [Toggle in Settings: Live] |
| **Ear health &amp; safe listening guard** | Locally tracks continuous high-volume (&gt;= 80%) headphone/Bluetooth playback and alerts you or gently lowers volume by 15% to protect hearing (100% on-device). [Toggle in Settings: Live]<br><sub>Options: High-volume exposure threshold (minutes), Auto gentle volume step-down (-15%)</sub> |
| **Enable split-screen multi-window** | Sets android:resizeableActivity="true" on Netflix's application and player activities so split-screen and freeform windows work on all devices. [Patch-time] |
| **Expanded &amp; persistent playback speed** | Raises Netflix's speed slider limit above 1.5x (up to 3.0x) and automatically remembers &amp; reapplies your chosen playback speed across episodes and movies. [Toggle in Settings: Live]<br><sub>Options: Default persistent playback speed</sub> |
| **Hidden categories &amp; Surprise Me** | Bundles Netflix's 4,799+ secret genre codes with instant search, favorites, and a Surprise Me launcher activity accessible from Netflix X0R Settings. |
| **Hide Play Store rating prompts** | Suppresses Netflix's Google Play In-App Review flow so 5-star rating popups never interrupt browsing. [Toggle in Settings: Live] |
| **Hide content advisory &amp; rating badge** | Hides the age-rating and content advisory overlay (e.g. 16+, 18+, violence/language warning) shown in the corner when playback starts. [Toggle in Settings: Live] |
| **Hide device identifiers &amp; VPN** | Spoofs Settings.Secure android_id, zeroes Google Advertising ID (GAID), minimizes local network fingerprint (LAN IP/gateway/SSID), optionally hides carrier/SIM metadata, hides VPN transport, and optionally reports unmetered Wi-Fi. [Toggle in Settings: Live]<br><sub>Options: Spoof Android ID, Zero Google Advertising ID (GAID), Minimize local network fingerprint, +4 more</sub> |
| **Hide games rows** | Removes Netflix Games carousels and billboards from the Home feed. [Toggle in Settings: Live (pull-to-refresh)] |
| **Hide pause ads** | Prevents Netflix from presenting PauseAdsScreen and ModularPauseAdsScreen when playback is paused. [Toggle in Settings: Live] |
| **Hide player overlay buttons** | Cleanly hides unwanted Compose player bar buttons (Moments, Cast/Altcast, Lock, Report a Problem, Next Episode, Key Plays) with zero empty gaps. Individually toggleable in Settings. [Toggle in Settings: Live]<br><sub>Options: Hide Moments button, Hide Cast / Altcast button, Hide Lock button, +1 more</sub> |
| **Horizontal swipe-to-seek gesture** | Drag horizontally anywhere on PlayerActivity to scrub forward or backward with a live timestamp delta HUD (MX Player style). [Toggle in Settings: Live] |
| **Keep playing in background** | Keeps Netflix playing when you leave the app or turn off the screen. [Toggle in Settings: Restart] |
| **Keep screen awake &amp; Sleep timer** | Applies FLAG_KEEP_SCREEN_ON during playback and connects the in-app Sleep Timer to PlayerActivity. [Toggle in Settings: Live] |
| **Keep screen brightness** | Stops Netflix from overriding your system screen brightness during playback. [Toggle in Settings: Live] |
| **Local watch-time binge guard** | Shows a gentle 100% on-device break reminder after configurable continuous watch minutes (30–120m). [Toggle in Settings: Live]<br><sub>Options: Watch-time reminder interval</sub> |
| **Local watchlist &amp; episode notes** | Stores up to 64 offline show/episode notes, 1-5 star ratings, and rewatch reminders locally in Netflix X0R Settings with instant search and 1-tap text export. [Toggle in Settings: Live] |
| **Mute browse &amp; feed trailers** | Forces Home, Billboard, and Coming Soon mini-player preview trailers to stay muted even when preview autoplay is enabled. [Toggle in Settings: Live] |
| **Offline download &amp; surround tweaks** | Enables multi-channel surround audio for offline downloads and prevents server config from disabling the offline feature flag. [Toggle in Settings: Restart]<br><sub>Options: Enable multi-channel offline audio, Ignore server offline-disabled flag</sub> |
| **Per-app SOCKS5 / HTTP proxy** | Routes Netflix's Java/OkHttp &amp; HttpURLConnection traffic through a configurable SOCKS5 or HTTP proxy (with optional auth) live in Settings without system-wide VPN. [Toggle in Settings: Live]<br><sub>Options: Proxy protocol, Proxy host (optional), Proxy port (optional)</sub> |
| **Per-device audio profiles** | Automatically switches your saved Volume Boost (dB) and Cinema Audio DSP presets (Off / Night DRC / Dialogue / Bass) whenever audio routes change between Bluetooth, Wired/USB headphones, and Speaker. [Toggle in Settings: Live] |
| **Picture-in-Picture always on** | Keeps Picture-in-Picture available even when Netflix disables it for your device via server config. [Toggle in Settings: Live] |
| **Player A-B Loop &amp; Quick Toolbox** | Adds a compact draggable "X0R" Quick Toolbox pill in the player for precision A-B dialogue looping (language learning), local watch-time tracking, and 1-tap access to Audio Boost, Night Filter, OLED Blackout, and Sleep Timer. [Toggle in Settings: Live]<br><sub>Options: Show draggable X0R pill inside player</sub> |
| **Player scene bookmarks** | Saves up to 32 timestamped favorite scenes or language-study checkpoints directly from the X0R Quick Toolbox pill and jumps straight back to any saved timestamp with one tap. [Toggle in Settings: Live] |
| **Player screen touch lock** | Adds a 1-tap full-screen Touch Lock (Child Lock) to the in-player X0R Quick Toolbox that absorbs accidental taps and swipes until double-tapped to unlock. [Toggle in Settings: Live] |
| **Remove bottom navigation tabs** | Selectively hide Clips (Fast Laughs), New &amp; Hot (Up Next), Search, or My Netflix tabs from the bottom bar. [Toggle in Settings: Live (restart for bar redraw)]<br><sub>Options: Hide Clips / Fast Laughs tab, Hide New &amp; Hot / Up Next tab, Hide Search tab, +2 more</sub> |
| **Remove cellular bitrate cap** | Lifts Netflix's client-side cellular bandwidth-saver cap (BwCap 600 kbps default and auto bandwidth throttling) for maximum quality on unlimited 4G/5G plans. [Toggle in Settings: Live] |
| **Respect rotation lock** | Keeps the player on one side of landscape while auto-rotate is off instead of flipping upside down. [Toggle in Settings: Live] |
| **Sanitize sharing links** | Strips tracking query parameters (trkid, shareUuid, shareType, trg, unifiedEntityIdEncoded, vlang) and optionally the 2-letter locale prefix from shared Netflix URLs while preserving clip timestamps. [Toggle in Settings: Live]<br><sub>Options: Strip 2-letter locale path prefix</sub> |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Netflix X0R' settings hub directly inside Netflix App Settings, launcher shortcuts, and zaxor-netflix://settings with live toggles, Master Pause, Sleep Timer, Hidden Categories, JSON Backup, and Diagnostic Logs.<br><sub>Options: Default settings language</sub> |
| **Skip "Are you still watching?" prompt** | Automatically confirms Continue Watching when Netflix's binge-watching interrupter prompt appears. [Toggle in Settings: Live] |
| **Skip startup splash &amp; Tudum sound** | Skips the full-screen animated Netflix startup logo video and Tudum audio cue for ~1.5s faster cold launch and quiet late-night opening. [Toggle in Settings: Live] |
| **Skip video ads** | Filters out pre-roll, mid-roll, and post-roll ad breaks from playback manifest models. [Toggle in Settings: Live] |
| **Stereo audio balance (Left / Right)** | Adjusts Left/Right stereo channel balance (-100% Left to +100% Right) live on ExoPlayer's AudioTrack for single-earbud listening or hearing comfort without touching Widevine DRM. [Toggle in Settings: Live]<br><sub>Options: Default stereo balance (%)</sub> |
| **Swipe brightness &amp; volume gestures** | Adds MX-Player-style vertical swipe gestures to PlayerActivity: left half adjusts brightness, right half adjusts media volume with a translucent HUD. [Toggle in Settings: Live]<br><sub>Options: Left-side brightness swipe, Right-side volume swipe</sub> |
| **Unlock AV1 / HDR10 / Dolby Vision** | Overrides Netflix DeviceConfigData flags to enable AV1, HDR10, Dolby Vision, and AV1 HDR10+ on devices disabled by server config. [Toggle in Settings: Restart]<br><sub>Options: Enable AV1 codec, Enable HDR10, Enable Dolby Vision, +2 more</sub> |
| **Unlock catalog languages** | Overrides Netflix GraphQL, Falkor, and playback manifest locale headers (en-US, ja, ko, etc.) to surface titles hidden from your current UI language without VPN while preserving original subtitles, plus a 1-tap shortcut to native Profile Languages.<br><sub>Options: Default catalog locale</sub> |
| **Volume-key long-press seek** | Long-press Volume Up/Down inside PlayerActivity to seek forward/backward by your configured seek step (works hands-free even during Player Touch Lock or OLED Blackout; short tap adjusts volume normally). [Toggle in Settings: Live]<br><sub>Options: Long-press hold duration (ms)</sub> |

---

## SoundCloud (com.soundcloud.android)

<img src="https://publicmetadata.co.uk/com.soundcloud.android" width="48" height="48" alt="">

**Supported versions:** `2026.12.03-release` `2026.11.20-release` `2026.11.02-release` `2026.10.28-release` `2026.09.09-release` `2026.08.26-release`

| Patch | Details |
|---|---|
| **120Hz Smooth UI &amp; Top Fans** | Fixes Likes screen scroll jank, smooths player collapse transitions, eliminates idle 120fps ring/marquee/spinner redraws, polishes Read More links, and restores Top Fans leaderboard visibility. |
| **A-B Loop** | Loops a chosen A-to-B segment on the current track from the Zaxor Settings panel. |
| **AMOLED true black dark theme** | Turns dark theme surfaces, bottom navigation bar, and mini-player footer pure black (#000000) for OLED displays while preserving orange accents and yielding automatically to Liquid Glass. |
| **Auto-pause on headset disconnect** | Registers an ACTION_AUDIO_BECOMING_NOISY safeguard so unplugging wired headphones or disconnecting Bluetooth earbuds pauses playback immediately without speaker blasts. |
| **Auto-skip 30s preview tracks** | Automatically skips 30-second snipped Go+ preview tracks in playlists and stations. |
| **Auto-switch EQ per audio output** | Detects Bluetooth, Wired/USB-C DAC, and Phone Speaker route changes via Android AudioDeviceCallback and automatically applies your preferred 10-band EQ preset per output. |
| **Battery optimization (polling &amp; Wi-Fi lock)** | Extends background inbox polling from 30s to configurable 60s–300s (default 180s) and releases idle ExoPlayer Wi-Fi wake locks while preserving all permissions and security protections. |
| **Biometric &amp; PIN app lock** | Protects SoundCloud behind Android BiometricPrompt (fingerprint, face, or device PIN) with configurable lock timeout and automatic pass-through if no device lock is configured (100% non-root). |
| **Block MoEngage promos &amp; upsell banners** | Suppresses startup MoEngage marketing popups and nudges, hides the Library upgrade button, and suppresses SDUI Home upsell/ad banner placeholders. |
| **Change package name** | Renames the SoundCloud package ID, internal receiver permission, and ContentProvider authorities so modded SoundCloud installs alongside stock SoundCloud.<br><sub>Options: Package name, Update receiver permissions, Update provider authorities</sub> |
| **Clean shared tracking URLs** | Automatically strips si, utm_*, ref, fbclid, and gclid tracking parameters when copying or sharing SoundCloud links. |
| **Compact 2×2 square player widget** | Adds a compact 2×2 dark square home-screen player widget synced live with track artwork, title, artist, and media transport controls. |
| **Crash log &amp; exit diagnostics** | Records PII-safe uncaught crash traces to a rolling 256 KB fsync file and includes Android 11+ historical process exit reasons (ANR, native crash, OOM) in X0R Diagnostic Logs. |
| **Curated dark theme palettes** | Applies a curated dark color scheme (Catppuccin Mocha, Nord, Dracula, Tokyo Night, or Midnight Ocean) to SoundCloud surfaces, dialogs, and accents.<br><sub>Options: Dark theme palette</sub> |
| **Custom app name** | Sets a custom launcher display label for SoundCloud without modifying the package ID.<br><sub>Options: Custom app name</sub> |
| **Custom waveform accent color** | Recolors SoundCloud's played audio waveform bars with curated accent presets or any custom #RRGGBB hex color chosen live in SoundCloud X0R Settings. |
| **Customize bottom bar &amp; start tab** | Hide optional bottom navigation tabs (Home, Feed, Search), preserve selected tab across bar rebuilds, and choose your preferred default launch tab. |
| **Disable OneTrust consent popup** | Routes SoundCloud to its built-in NoopPrivacyConsentController when enabled and collapses the OneTrust consent banner layout. |
| **Disable screenshot share sheet** | Disables Android 14+ screenshot capture callbacks and the pop-up 'Share screenshot' sheet. |
| **Display Studio (120Hz · Orientation · Warm Tint)** | Adds live 60/90/120Hz preferred display refresh rate control, portrait/landscape orientation lock, warm blue-light tint overlay, and optional dusk-to-dawn (21:00–06:00) night schedule. |
| **Double-back to exit SoundCloud** | Prevents accidental exits by requiring two Back presses within 2 seconds on the root MainActivity while preserving in-app back navigation, Android 13+ Predictive Back, and failing closed under Biometric App Lock. |
| **Double-tap artwork to seek** | Adds smooth double-tap left/right seek gestures (+/-10s, +/-15s, or +/-30s) directly on the full-screen player artwork with a subtle translucent feedback indicator. |
| **Dynamic cover-tinted widget heart** | Extracts a contrast-fitted accent color from the playing track's album cover and dynamically tints the home screen player widget heart icon. |
| **Ear Health &amp; Safe Listening Guard** | Tracks continuous high-volume (&gt;= 80%) headphone and Bluetooth listening exposure, alerts after your configured safe limit (15-120 min), and optionally lowers volume gently by -15%. |
| **Filter home sections** | Filters promotional, upsell, buzzing, and algorithmic recommendation carousels out of the SoundCloud Home feed (live toggle in Settings). |
| **Fix 'Play next' queue order** | Fixes SoundCloud's 'Play next' insertion order so consecutive taps play in natural FIFO order right after the current track without shifting the playing slot. |
| **Fix 'Your likes' widget covers** | Prevents null or corrupt cached cover images from breaking SoundCloud's 'Your likes' home screen widget. |
| **Fix Android 14+ background playback** | Guards MediaService's cached foreground flag against OS demotion on Android 14–17 by checking Service.getForegroundServiceType() and re-pinning mediaPlayback cleanly. |
| **Fix Android 8–10 edge-to-edge overlap** | Prevents SoundCloud from forcing legacy edge-to-edge window flags on Android 8–10 (API &lt; 30) where bars otherwise overlap the player. Automatic no-op on Android 11+. |
| **Fix notification cover artwork** | Fixes Android 13+ notification and lock-screen artwork placeholders by resolving the installed package's imageProvider authority dynamically. |
| **Focus Pomodoro listening timer** | Adds a study/work Focus Pomodoro timer (25/5, 50/10, 15/3) inside SoundCloud X0R that cycles focus and break blocks, pauses music on break, and tracks completed sessions offline. |
| **HD Cover Art Viewer &amp; Saver** | Preview and save full-resolution track cover artwork directly to Pictures/SoundCloud X0R via zero-permission Android MediaStore, with strict official SoundCloud CDN validation and offline metadata fallback. |
| **Hide Cast button** | Hides SoundCloud's Chromecast button in toolbar menus and standalone media route views (live toggle in Settings). |
| **Hide Message / Inbox icon** | Hides the top toolbar Inbox icon and direct-message buttons on artist profiles (live toggle in Settings). |
| **Hide Play Services missing dialog** | Suppresses Google Play Services availability error dialogs and notifications on Huawei and de-Googled devices. |
| **Hide Upload &amp; Notification Bell icons** | Hides the top toolbar Upload and Notification Bell icons on the SoundCloud Home header (live toggle in Settings). |
| **Hide duplicate recommendations** | Filters duplicate and re-uploaded tracks across Home SDUI carousels, galleries, and Search/Home sections. |
| **Hide library import banner** | Hides the recurring third-party 'Transfer your gems' library import prompt banner inside the Library screen. |
| **Hide pop-up player comments** | Hides timed listener comment pop-ups floating over the full-screen player artwork while keeping the comments sheet intact. |
| **Hide promoted items in Feed** | Filters promoted tracks and sponsored playlists out of Feed and Following. |
| **Hide reposts in Feed** | Optional runtime toggle (off by default) that filters reposted tracks and playlists out of Feed and Following so only original artist uploads appear. |
| **Home &amp; Up Next in Android Auto** | Populates the Android Auto Home tab from SoundCloud's phone SDUI Home and exports the real Up Next playback queue with direct item selection, falling back safely to stock car Home if unavailable. |
| **In-player X0R Quick Studio Dock** | Adds a sleek compact X0R quick-action pill inside the full-screen player for instant 1-tap access to Speed, EQ Presets, A-B Loop, Sleep Timer, Lyrics, and Play Mode without leaving the track. |
| **Keep screen awake &amp; Night dimmer** | Provides live toggles for FLAG_KEEP_SCREEN_ON (car mounts / DJ desks) and an optional ultra-low night brightness dimmer (1%–50%) for pitch-black bedroom listening. |
| **Liquid Glass tab bar &amp; mini-player** | Replaces SoundCloud's bottom navigation bar and mini-player with a floating Liquid Glass capsule featuring Android 13+ real-time AGSL backdrop blur, refraction, RGB dispersion, sliding spring lens, and live Zaxor Settings tuner. |
| **Local listening statistics** | Counts tracks played, listening duration, and top recent plays 100% locally on your device inside SoundCloud X0R Settings with zero external uploads. |
| **Long-press volume keys to skip tracks** | Long-press Volume Up for Next Track or Volume Down for Previous Track while SoundCloud is open; short taps adjust media volume normally. |
| **Lower minimum Android version** | Experimental opt-in patch that lowers minSdkVersion in AndroidManifest.xml so newer SoundCloud releases can install on older Android versions.<br><sub>Options: Minimum Android API level</sub> |
| **Material You dynamic theme** | Applies Android 12+ Material You dynamic wallpaper Monet accent colors to SoundCloud buttons, links, and waveform scrubber. |
| **Multi-account switcher &amp; sign-in fix** | Fixes Android's hidden-account sign-in refusal and adds a quick multi-account switcher inside SoundCloud X0R that waits cleanly for user data purge before switching. |
| **Notification pacing &amp; Play Mode control** | Paces media notification updates under Android's 5/sec drop limit when skipping rapidly and adds a live 1-tap 5-mode Repeat/Shuffle button directly on the media notification, lock screen, and SoundCloud X0R. |
| **Play along with other apps** | Optional runtime toggle (off by default) allowing SoundCloud to keep playing alongside videos, games, or navigation while still pausing automatically for phone/VoIP calls. |
| **Playback speed &amp; pitch** | Adjusts Media3 playback speed (0.5x–2.0x) with optional pitch-link (Slowed/Nightcore vs Podcast) and automatic skip for already-retimed track titles. |
| **Remove Phone State permission** | Removes unnecessary android.permission.READ_PHONE_STATE from AndroidManifest.xml (Android audio focus already pauses playback during phone calls). |
| **Resume long mixes &amp; podcasts** | Automatically saves your playback position on long DJ sets, live recordings, and podcasts (&gt;= 15 min) locally on-device and resumes right where you left off. |
| **Search Liked Tracks by Lyrics** | Extends SoundCloud's 'Your likes' search query to also match songs whose locally cached LRCLIB lyrics contain the searched phrase. |
| **Settings menu** | Adds a bilingual (Vietnamese/English) 'SoundCloud X0R' settings hub inside SoundCloud Settings with live toggles, Master Pause, Audio Studio DSP, Liquid Glass Tuner, Local Stats, Comfort Dimmer, and JSON Backup.<br><sub>Options: Default settings language</sub> |
| **Shake to skip / play-pause** | Uses the accelerometer while active to skip tracks or toggle play/pause with configurable sensitivity. |
| **Skip extended silence** | Trims extended silent intro and outro gaps in Media3 audio output. |
| **Sleep timer in track menu** | Adds a bilingual circular sleep timer to the track menu with saved presets, end-of-current-track mode, +5 min quick extend, and smooth 30-second fade-out. |
| **Smart telemetry blocker** | Drops UI, screen, ad, error, and performance analytics while keeping PlaybackSessionEvent intact so Play History and Top Fans leaderboard continue to work. |
| **Smooth track crossfade** | Gently fades volume down at the end of a track and fades smoothly back in as the next track starts (configurable 2–8s, off by default in Settings). |
| **Software EQ &amp; Audio Studio** | Injects a zero-clip software Media3 AudioProcessor providing 10-band EQ (14 presets), preamp, bass shelf, Schroeder reverb, -14 LUFS loudness normalizer, stereo balance, mono downmix, stereo width, and safe ear-protection volume ceiling. |
| **Song &amp; Artist Blocklist (Auto-Skip)** | Maintains an on-device blocklist of disliked songs and artists that are automatically skipped when played, protected by a 5-skip infinite-loop guard and portable JSON backup. |
| **SoundCloud Go+ &amp; Ad/Upsell Controls** | Controls local Go+ plan and /configuration feature flags (offline_sync, no_audio_ads, hq_audio), hides Go upsell and user plan conversion screens, and disables client ad requests and ad display placements. SoundCloud servers still govern stream URLs, downloads, and audio quality. |
| **Stop idle Discover animations** | Eliminates endless 60/120fps Compose redraws in the Discover 'Tap to preview' speaker overlay and hidden card loading spinners to cut idle GPU and battery drain. |
| **Stream cache control** | Configures SoundCloud's ExoPlayer stream cache capacity (250 MB – 20 GB with &gt;= 1 GiB free-space guard), adds unwritable OEM storage fallback, auto-prunes stale chunks, and provides one-tap clear on next launch. |
| **Streaming quality &amp; Go+ info badge** | Displays a bilingual status banner on the Streaming Quality settings screen clarifying local Go+ HQ toggle state, server-side bitrate gating, and active Audio Studio DSP. |
| **Swipe left in Up Next to Play Next** | Adds a left-swipe gesture on Up Next play queue rows to immediately queue that track as Play Next while keeping stock right-swipe remove. |
| **Synced Lyrics (LRCLIB) &amp; real track metadata** | Adds a 1-tap Lyrics button directly on the full-screen player, fetches synced LRC and plain lyrics from open LRCLIB with live line highlight &amp; tap-to-seek, and feeds real track titles into Listening Stats. |
| **Track &amp; DJ mix bookmarks** | Save up to 64 labeled timestamp checkpoints inside DJ mixes, live sets, and podcasts locally on-device and jump straight back in 1 tap from the X0R Quick Studio pill. |
| **Trash Bin (Auto-skip tracks &amp; artists)** | Local track and artist blocklist that automatically skips unwanted tracks with a 5-skip loop breaker, 1-tap Skip &amp; Trash from Quick Studio, and portable JSON backup. |
| **Vietnamese language &amp; UI labels** | Adds full Vietnamese UI resources (strings, plurals, arrays, locale config) and live translation for server-driven Home/Search section headers and system playlists while preserving track and artist titles. |
| **Whole square cover in player** | Displays the complete rounded-square album cover centered on a soft blurred backdrop instead of a zoomed, side-cropped strip. |

---

## Spotify (com.spotify.music)

<img src="https://publicmetadata.co.uk/com.spotify.music" width="48" height="48" alt="">

**Supported versions:** `9.2.6.2785` `9.2.4.2659` `9.2.4.2644`

| Patch | Details |
|---|---|
| **120Hz / 90Hz high refresh rate** | Requests the highest supported display refresh rate mode (90/120/144Hz) for silky-smooth library and Home scrolling (live toggleable). |
| **A-B section loop** | Loops playback continuously between user-selected A and B timestamps for music practice or language study. |
| **Android Auto support (All car hosts)** | Opt-in: allows third-party Android Auto hosts and DHU head units to connect to Spotify's native Car App Library &amp; MediaBrowser (relaxes caller host allow-list; does not alter account entitlements). |
| **Audio Studio DSP (EQ, Bass &amp; Loudness)** | Attaches standard Android AudioEffect EQ (12 studio presets), Bass Boost, Loudness Enhancer (+0..+15 dB), and Safe Volume Ceiling cleanly to Spotify's audio session. |
| **Audio-only mode (Disable Canvas &amp; video)** | Natively disables Canvas RemoteConfig flags (preventing Canvas video downloads) and blocks video decoder usage for music videos &amp; video podcasts to save battery and mobile data (live toggleable). |
| **Auto-pause on headset disconnect** | Immediately pauses playback when wired headphones are unplugged or Bluetooth audio disconnects (API 33+ RECEIVER_NOT_EXPORTED safe). |
| **Auto-skip explicit tracks** | Automatically skips tracks marked Explicit via Spotify's player bridge (opt-in, live toggleable, respects account rules). |
| **Auto-skip music videos** | Automatically skips non-ad music video items for uninterrupted audio-only playback (opt-in, live toggleable). |
| **Biometric / PIN lock &amp; Recents shield** | Protects opening Spotify and Spotify X0R Settings with Android BiometricPrompt / custom PIN and optional FLAG_SECURE recents privacy blanking (live toggleable). |
| **Change package name (Side-by-side install)** | Renames the Spotify package ID, custom permissions, and ContentProvider authorities (including @string/ and non-prefixed authorities) so patched Spotify installs cleanly alongside stock Spotify.<br><sub>Options: Package name, App name</sub> |
| **Custom AMOLED &amp; curated dark palettes** | Applies pure-black AMOLED (#000000) or 6 curated dark studio palettes (Catppuccin, Nord, Dracula, Tokyo Night, Midnight Ocean, AURA Olive) across resources and Compose UI (opt-in).<br><sub>Options: Dark theme palette, Custom accent hex (optional)</sub> |
| **Custom app font &amp; UI scale studio** | Hooks Spotify's native Font.Builder, Typeface.CustomFallbackBuilder, Typeface.Builder, Typeface.createFromFile/Asset &amp; Resources.getFont loaders (preserving icon fonts &amp; bold weights) plus Activity view trees for 6 built-in styles or SAF .ttf/.otf fonts and 85%–135% UI font scale (opt-in). |
| **Custom launcher app name** | Sets a custom launcher display label for Spotify without changing the package ID (default: Spotify X0R).<br><sub>Options: Custom app name</sub> |
| **Dark &amp; AMOLED Now Playing player** | Replaces dynamic cover-art gradients on the full-screen and mini player with clean AMOLED black or your selected dark palette (live toggleable in Spotify X0R). |
| **Diagnose Spotify client** | Read-only client diagnostic that logs signing-certificate SHA-256, allowlisted HTTP service status codes, Home failure classes, and ClientToken acquisition outcomes without modifying playback or logging secrets. |
| **Disable Play Store auto-updates** | Sets manifest versionCode to Int.MAX_VALUE so Google Play never auto-updates over patched Spotify, while restoring the real stock versionCode on in-app PackageInfo lookups. |
| **Disable Smart Shuffle default** | Prevents Smart Shuffle from activating as the default shuffle mode on playlists and Liked Songs, keeping your queue order clean. |
| **Disable haptic feedback** | Suppresses haptic vibration feedback on taps and gestures across Spotify to reduce distraction and save battery (live toggleable). |
| **Double-back to exit** | Prevents accidental exits by requiring two Back button presses within 2 seconds on the root Spotify screen (live toggleable). |
| **Ear health &amp; safe listening guard** | Monitors continuous high-volume headphone/Bluetooth/USB playback (&gt;=80%) and alerts or gently steps down volume (-15%) after your configured safe listening limit (opt-in, live toggleable). |
| **Enable Sing-Along vocal removal** | Unlocks Spotify's native Sing-Along karaoke vocal removal &amp; mask RemoteConfig flags where supported by your track and account (opt-in, restart-toggleable). |
| **Enable lyrics &amp; transcript translation** | Unlocks Spotify's native lyrics translation, read-along transcript translation, and translated lyrics request sharing flags via version-resilient RemoteConfig hooks (restart-toggleable). |
| **Fix third-party launchers widgets** | Allows Spotify home-screen widgets to bind cleanly on Nova, Lawnchair, Niagara, Smart Launcher, and other third-party launchers (live toggleable). |
| **Floating X0R quick-access button** | Adds a draggable translucent emerald X0R pill to open Spotify X0R Control Hub anytime (long-press opens Sleep Timer directly; live toggleable). |
| **Focus Pomodoro listening timer** | Adds an offline study/work Pomodoro timer (25/5, 50/10, 15/3) inside Spotify X0R that cycles focus and break blocks, pauses playback cleanly on break via Esperanto, and tracks completed sessions (live toggleable). |
| **Fullscreen Lyrics Comfort &amp; Track Swipe** | Keeps the screen awake automatically on Fullscreen Lyrics and enables Spotify's native fullscreen lyrics track switching (live toggleable). |
| **HD cover art viewer &amp; saver** | Previews full-resolution public album artwork from official Spotify CDN allowlist and saves directly to Pictures/Spotify X0R via zero-permission MediaStore (live toggleable). |
| **Hide '+ Create' navbar button** | Hides the bottom navigation '+ Create' button and AI Create entry point via native RemoteConfig flags and preference repository hooks for a cleaner Home/Search/Library navigation bar (opt-in, restart-toggleable). |
| **Hide Campfire chat &amp; UI nudges** | Hides Spotify's in-app Campfire chat sidebar rows, Jam education snackbars, sleep-timer nudges, and XR account-linking nudges via native RemoteConfig flags (opt-in, restart-toggleable). |
| **Hide Concerts &amp; Live Events cards** | Declutters concert carousels, event-day banners, ConcertCampaign/LiveEvent Home shelves, and concert share-card nudges via native RemoteConfig flags and HomeStructure filtering (opt-in). |
| **Hide Now Playing comments &amp; polls** | Hides comment cards and interactive episode polls in Now Playing and episode pages via native RemoteConfig flags for a distraction-free player (opt-in, restart-toggleable). |
| **Hide music video shelves on Home** | Hides Watch Feed and music-video carousel shelves on Home while keeping normal audio sections intact (live toggleable; never alters ad placements). |
| **Hide podcasts &amp; audiobooks shelves** | Filters podcast and audiobook shelves out of Home recommendations for a pure music-focused feed (live toggleable; never alters ad placements). |
| **Hide short clips, merch &amp; MiniChat AI** | Hides short-form music/audiobook clips, clip notes, artist merch shelves, and floating MiniChat AI widgets via native RemoteConfig flags and R8-immune Home section filtering while never suppressing ads (opt-in, restart-toggleable). |
| **Home pull-to-refresh** | Enables Spotify's built-in SwipeRefreshLayout pull-to-refresh gesture on the Home feed (toggleable in Spotify X0R). |
| **Keep Repeat One across track changes** | Preserves Repeat One mode automatically when switching tracks manually. |
| **Long-press volume keys to skip tracks** | Long-press Volume Up for Next Track and Volume Down for Previous Track while Spotify is open (live toggleable). |
| **Long-track resume &amp; custom seek jump** | Automatically bookmarks and resumes long mixes, DJ sets, and live tracks (&gt;=10 min configurable) with 60-entry LRU persistence and one-tap -30s / -10s / +10s / +30s seek jump controls (live toggleable). |
| **Minimal data saver (Block cover images)** | Optionally skips decoding downloaded cover art and banners for ultra-low-bandwidth or distraction-free listening (live toggleable). |
| **Native song speed menu (Zephyr)** | Enables Spotify's built-in android-zephyr song playback speed menu flags cleanly in bytecode (no native binary modifications). |
| **Now Playing scroll lock button** | Adds a draggable padlock button on the Now Playing screen to lock accidental vertical scrolling while keeping horizontal song swipes working (live toggleable).<br><sub>Options: Now Playing scroll view class</sub> |
| **Offline local listening statistics** | Tracks total plays, listening minutes, peak listening hour, and Top 10 songs/artists 100% locally on your device with zero network telemetry (live toggleable). |
| **Orientation lock &amp; car landscape mode** | Intercepts programmatic Activity.setRequestedOrientation(int) locks and manifest portrait locks so phones, tablets, and car head units respect Auto / Portrait / Landscape / Full-Sensor mode live. |
| **Per-device Audio Studio EQ profiles** | Automatically saves and switches Audio Studio EQ preset, Bass Boost, and Loudness independently for Phone Speaker, Wired Headset, Bluetooth Audio, USB DAC, and Car/HDMI outputs using standard Android AudioDeviceCallback (API 26+, live toggleable). |
| **Play Next queue insertion** | Inserts tracks directly at the front of the active queue via Spotify's native ContextPlayer.PlayAsNextInQueue Esperanto RPC while strictly honoring server player restrictions (live toggleable). |
| **Play a random song from Library** | Adds a one-tap Random Song action in Spotify X0R Quick Tools that picks and plays a truly random song from your Liked Songs or Library playlists. |
| **Play along with other apps** | Allows Spotify to continue playing alongside videos, games, or navigation while still pausing automatically for phone and VoIP calls (opt-in, live toggleable). |
| **Queue remaining time calculator** | Reads the active queue up to spotify:delimiter over Esperanto ContextPlayer.GetState and calculates total remaining listening duration inside Spotify X0R (live toggleable). |
| **Queue swipe, Automix &amp; playlist history** | Unlocks Spotify's native Swipe-to-Play-Next in Queue, Swipe-to-Queue, Automix track order menu, Waveform minimap immediate snapping, Playlist editing history, and Sort by Recently Played (restart-toggleable). |
| **Restore Home scroll position** | Fixes the blank Home feed after pressing Back from an album and restores vertical and carousel scroll positions (live toggleable). |
| **Sanitize sharing &amp; copied links** | Strips tracking parameters (si, pi, utm_*, fbclid) from shared and copied Spotify links across ShareResult, link builder, clipboard, and Android Share Sheet while preserving timestamps (live toggleable). |
| **Screen comfort &amp; OLED night dimmer** | Adds foreground Keep Screen Awake, ultra-low OLED night brightness dimmer (1%-60%), and warm night blue-light tint overlay (live toggleable). |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Spotify X0R' control hub accessible via launcher shortcut and floating X0R pill with live ON/OFF switches, search, presets, Audio Studio EQ, Sleep Timer, Trash Bin, Stats, Diagnostics, and JSON Backup.<br><sub>Options: Default settings language</sub> |
| **Shake phone to skip or pause** | Foreground-only accelerometer gesture to skip to Next Track or toggle Play/Pause with configurable sensitivity (opt-in, zero background drain). |
| **Shuffle+ (True random shuffle)** | Long-press (or optionally tap) Now Playing's shuffle button to play the current playlist, album, or Liked Songs in cryptographic Fisher-Yates order with recently-played cooldown.<br><sub>Options: Tap shuffles by default, Played-song cooldown window (hours)</sub> |
| **Shuffle+ from car &amp; external controls** | Routes shuffle toggles from Android Auto, Bluetooth head units, and external controls through Shuffle+ (opt-in, live toggleable). |
| **Skip song parts (Intro/Outro/Custom ranges)** | Mark custom [start, end] skip ranges on any song inside Spotify X0R to automatically jump over long intros, skits, or silent outros via Esperanto ContextPlayer (never touches ads or DRM; live toggleable). |
| **Sleep timer dial &amp; fade-out** | Adds a bilingual circular Sleep Timer dial (5–180 min) with quick presets, end-of-current-track mode, +5 min extend, and smooth 30s fade-out. |
| **Trash Bin (Auto-skip songs &amp; artists)** | Maintains a local blocklist of disliked songs and artists that are automatically skipped when played, with Spicetify Desktop JSON import/export. |

---

## Threads (com.instagram.barcelona)

<img src="https://publicmetadata.co.uk/com.instagram.barcelona" width="48" height="48" alt="">

**Supported versions:** `457.0.0.57.74`

| Patch | Details |
|---|---|
| **Allow landscape &amp; split-screen** | Enables split-screen resizing in the manifest and unlocks full landscape rotation at runtime. Starts off in Threads X0R settings &gt; Display. |
| **Allow screenshots everywhere** | Intercepts Window.setFlags/addFlags and SurfaceView.setSecure to allow screenshots on protected Threads screens. Automatically yields when App lock or Recents privacy shield is enabled. Starts off in Threads X0R settings &gt; Security. |
| **App lock (Biometric &amp; PIN)** | Protects Threads with Android BiometricPrompt and a local PBKDF2-SHA256 PIN (4-8 digits) with configurable background lock timeout. 100% non-root. Starts off in Threads X0R settings &gt; Security. |
| **Auto-reveal spoiler text** | Automatically reveals both hidden spoiler text and blurred spoiler photos/videos in feeds, posts, and replies without requiring a tap (leaves your own drafts untouched). Starts off in Threads X0R settings &gt; Posts. |
| **Block background-return feed refresh** | Keeps your place in your feed when you leave Threads and come back within ten minutes. Pulling down to refresh still loads new posts. Good if you hate losing the post you were reading. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Change app name** | Changes the name under the app's icon, so a copy you install beside Threads with Change package name is easy to tell apart. It isn't selected by default. Works as soon as you patch it in, with no switch.<br><sub>Options: App name</sub> |
| **Change package name** | Gives the patched Threads its own package name, so it installs beside the Threads you already have instead of over it. It's a separate app with its own sign-in. It isn't selected by default. Works as soon as you patch it in, with no switch.<br><sub>Options: Package name</sub> |
| **Change version code** | Raises the version number as high as Android allows, so Google Play won't offer Meta's updates over it. Going back to stock Threads means uninstalling, which deletes its data. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| **Confirm before Like &amp; Repost** | Asks for confirmation before liking or reposting a post so accidental taps while scrolling never trigger likes or reposts. Each action has its own instant toggle in Threads X0R settings &gt; Posts. |
| **Conscious usage gate &amp; daily timer** | Tracks your daily active time in Threads locally (zero background battery drain) and shows a mindful break prompt with a 15-minute snooze when your configured daily limit (15-120 min) is reached. Starts off in Threads X0R settings &gt; Display. |
| **Custom UI font scale** | Applies an independent UI font scale (80% to 135%) inside Threads without altering Android system font size. Starts off in Threads X0R settings &gt; Appearance. |
| **Custom accent color** | Lets you choose from 8 curated accent colors or Android 12+ Material You dynamic color for the Floating tab bar active highlight and Threads X0R accents. Starts off in Threads X0R settings &gt; Appearance. |
| **Custom font** | Shows Threads' text in a font file you pick, a .ttf or .otf. Icons keep their own font. Starts off. Turn it on and pick the file in Threads X0R settings &gt; Appearance, then restart Threads. |
| **Custom launcher icon** | Swaps the Threads icon on your home screen for the HushThreads logo, with a one-color version for themed icons, so a patched copy is easy to spot. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| **Custom share domain** | Rewrites shared Threads post domains to embed-friendly or custom hosts (vxthreads.net, fixthreads.net, threads.net, or your own host) after stripping tracking parameters. Starts off in Threads X0R settings &gt; Privacy. |
| **DM ghost mode — Hide read receipts** | Suppresses Slide DM read receipts, active-in-thread presence beacons, and Direct mark-thread-seen requests so messages remain unread to senders. Starts off. Turn it on in Threads X0R settings &gt; Privacy. |
| **DM ghost mode — Hide typing indicator** | Suppresses outgoing DM typing indicator mutations so contacts never see when you are typing. Starts off. Turn it on in Threads X0R settings &gt; Privacy. |
| **Dark theme palettes** | Extends Pure black dark mode with 6 curated dark surface palettes: AMOLED Pure Black, Catppuccin Mocha, Nord Polar Night, Tokyo Night, Midnight Ocean, and Dracula. Choose your palette in Threads X0R settings &gt; Appearance. |
| **Default home feed** | Lets you launch Threads straight to the Following, For you, or Ghost posts feed by hooking YourFeedsRepository default tab resolution. Starts off in Threads X0R settings &gt; Feed. |
| **Default video audio mode** | Controls default video audio state across HeroServicePlayer and MediaPlayer: Start unmuted (tap still mutes), Always unmuted, Always muted, or Default. Starts off in Threads X0R settings &gt; Feed. |
| **Disable HDR brightness boost** | Forces Threads windows and media surfaces to SDR by intercepting Window.setColorMode, Window/SurfaceView.setDesiredHdrHeadroom, and SurfaceControl.Transaction HDR APIs (Android 14+) so bright HDR photos and videos stop blinding your eyes. Starts off in Threads X0R settings &gt; Display. |
| **Disable analytics** | Stops Threads from sending most of its usage reports to Meta. A few may still get through. Good if you'd rather share less about how you use the app. On by default. Turn it off in HushThreads settings &gt; Privacy. |
| **Disable haptic feedback** | Silences both View.performHapticFeedback and Vibrator.vibrate pulses across Compose, Views, likes, reactions, and long-press actions in Threads. Starts off in Threads X0R settings &gt; Appearance. |
| **Disable screenshot detection** | Threads isn't told when you take a screenshot. It stops watching your photos for new screenshots. Good if you want to screenshot without Threads noticing. Starts off. Turn it on in Threads X0R settings &gt; Privacy. |
| **Disable swipe to Search** | Stops a sideways swipe on your feed from sliding into Search. The Search button still opens Search. Threads only has the swipe on some accounts. Good if you keep landing in Search while you scroll. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Disable video autoplay** | Videos in your feed wait for a tap instead of playing as you scroll. Good for a calmer feed and less data use. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Disable video looping** | Prevents videos in Threads from looping endlessly after playback finishes. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Double-back to exit** | Requires pressing Back twice within two seconds on the root screen (preserving normal single-press back navigation on nested screens). Starts off in Threads X0R settings &gt; Appearance. |
| **Filter comments** | Leaves out the replies to a post that match words or domains you list, such as the shop link a spam reply ends with, before Threads shows them. A second switch under it also hides any reply with a web link. The replies that stay keep their order. Starts off. Turn it on and add your list in HushThreads settings &gt; Comments. |
| **Filter feed posts** | Filters feed posts locally by custom keywords, #hashtags, @usernames, /regex/, reposts, quote posts, external links, AI-labeled content, ghost posts, or verified accounts. All switches start off in Threads X0R settings &gt; Feed. |
| **Floating tab bar** | Turns the tab bar at the bottom into a rounded, see-through bar that floats over your feed, with the tab you're on highlighted. It slides away as you scroll down and comes back when you scroll up. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Full size profile pictures** | Opens a profile picture full size when you tap it on a profile, so you can zoom in and save it, instead of Threads' small circle. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Grayscale monochrome reading mode** | Applies a hardware-accelerated monochrome / low-saturation filter (40%, 70%, or 100% e-ink grayscale) across Threads windows for calmer reading and reduced doomscrolling. Starts off in Threads X0R settings &gt; Display. |
| **Hide Meta AI prompts** | Suppresses Ask Meta AI post upsells and Meta AI feed units. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **Hide ads** | Removes sponsored posts from your feed and from under the posts you open before Threads shows them, so they leave no gap. On by default. Turn it off in Threads X0R settings &gt; Feed. |
| **Hide engagement counts (Zen mode)** | Hides like, reply, repost, and share numbers under posts (Zen mode) while keeping every action button visible and tappable. Starts off in Threads X0R settings &gt; Posts. |
| **Hide feed trends &amp; promo cards** | Adds 4 independent Feed switches to hide trending topic cards &amp; ticker, communities/channels promos, surveys/upsells/welcome cards, and cross-app Reels &amp; shopping units. All start off in Threads X0R settings &gt; Feed. |
| **Hide ghost post bubbles** | Takes the ghost post bubbles off profile pictures, on profiles and in the row at the top of your feed. The pictures and the ghost posts themselves stay. Good for a calmer look. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Hide interest prompts** | Takes away the "Interested in this post?" card under posts, and "Is this relevant to your search?" in search. Nothing is answered for you. On by default. Turn it off in Threads X0R settings &gt; Feed. |
| **Hide navigation tabs** | Hides Search, Create (+), Activity (heart), or Messages tabs from Threads' bottom navigation bar individually while always keeping Home and Profile visible. Works with both stock and floating tab bar. Starts off in Threads X0R settings &gt; Appearance. |
| **Hide post buttons** | Takes the like, reply, repost, share and save buttons off posts and replies, each on its own switch. A hidden button's count goes with it. Good if you keep tapping one by mistake. Every button starts out showing. Pick the ones to hide in Threads X0R settings &gt; Posts. |
| **Hide suggested users** | Removes the cards that suggest accounts to follow, in your feed and on profiles, the Follow suggestions row in Search and the suggested threads under a post you open. Normal posts and reposts stay, and so do a post's replies and the rest of a profile or Search. Good if you only want posts in your feed. On by default. Its three switches are in Threads X0R settings &gt; Feed. |
| **Hide the Activity badge** | Takes the red dot or number off the Activity (heart) tab, so new replies and likes don't show a badge every time you open Threads. Messages keep theirs. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Hide the Create group button** | Takes the Create group button off the share sheet, so picking two people or more only offers Send separately. You can still start a group from your messages. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Hide the Instagram button** | Takes the Instagram button off the top of profiles, yours and other people's. The other buttons stay. Good for a tidier profile. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Hide verified badges** | Hides verified checkmark badges next to usernames in feeds and posts (UI-only, leaves feed filters intact). Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **High refresh rate (120Hz / 90Hz)** | Locks Threads windows to your chosen display refresh rate (Max / 120Hz / 90Hz / 60Hz) for buttery scrolling. Starts off in Threads X0R settings &gt; Display. |
| **High-quality photo uploads** | Forces Threads' high_quality_media_upload preference and boosts JPEG Bitmap.compress quality to 100% when posting photos. Starts off in Threads X0R settings &gt; Posts. |
| **Keep screen awake** | Keeps the display awake while Threads is in the foreground. Starts off in Threads X0R settings &gt; Display. |
| **Local draft &amp; thread notes vault** | Stores up to 64 offline thread drafts, quotes, and reading notes locally with a 500-character post counter, instant search, and 1-tap clipboard copy. Starts off in Threads X0R settings &gt; Posts. |
| **Max image quality** | Loads photos at the largest size Threads has, instead of one picked for your screen. Photos look sharper but use more data. Starts off. Turn it on in Threads X0R settings &gt; Feed. |
| **OLED night dimmer &amp; warm filter** | Adds a touch-transparent dimming (0-75%) and warm amber filter (0-65%) overlay across Threads for comfortable late-night OLED reading. Starts off in Threads X0R settings &gt; Display. |
| **Open links in browser** | Opens links you tap in your regular browser instead of inside Threads, and skips Threads' link tracking. Threads, Instagram and other Meta pages still open in Threads. On by default. Turn it off in Threads X0R settings &gt; Privacy. |
| **Per-app HTTP proxy** | Configures an app-scoped HTTP/HTTPS or SOCKS5 proxy (host, port, optional auth, and live TCP connection test) strictly for Threads (honored by Meta's native Tigon stack and JVM ProxySelector). Credentials are never exported or logged. Starts off in Threads X0R settings &gt; Security. |
| **Pure black dark mode** | Makes Threads' dark mode truly black instead of dark gray behind your feed and posts. It looks deeper and can save battery on OLED screens. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Recents &amp; screenshot privacy shield** | Applies FLAG_SECURE and Android 13+ setRecentsScreenshotEnabled(false) across Threads windows so app switcher previews and screen captures stay blank. Starts off in Threads X0R settings &gt; Security. |
| **Remove invasive permissions** | Strips contacts, phone state, call phone, fine/coarse/media location, and Android 14+ OS screenshot/screen-recording detection permissions from the manifest at patch time. Opt-in (off by default). |
| **Remove share targets** | Takes Threads out of the share menu in other apps, so it isn't offered when you share a link, photo or video. Sharing from Threads still works. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| **Remove the advertising ID** | Stops Threads from reading your phone's advertising ID. It gets a string of zeros instead. Good for making your phone harder to track across apps. Works as soon as you patch it in, with no switch. |
| **Restore screens on re-signed builds** | Fixes Threads screens that fail on a patched app because they check who signed it. Also lets Threads share sign-in with an Instagram signed with this build's key, and makes the share sheet's tiles open patched Meta apps. Works as soon as you patch it in, with no switch. |
| **Sanitize sharing links** | Removes tracking tags from links you copy or share from Threads, and turns short share links into the post's own link. The link still opens the same post. On by default. Turn it off in Threads X0R settings &gt; Privacy. |
| **Save photos and videos** | Adds Save to a post's menu, below Copy link. It saves the photo or video to your gallery, every page of a carousel too, and on a text post it saves the video that post links or quotes. Good for keeping posts you like. On by default. Turn it off in Threads X0R settings &gt; Downloads. |
| **Settings menu** | Adds a HushThreads page to Threads where you turn features on or off, pause HushThreads, back up your settings and read the licenses. Open it from Threads' own settings, or long-press the Threads logo at the top of your feed. Works as soon as you patch it in. Each way in has its own switch under Pause, backup and diagnostics, and the last one that's on stays on. |
| **Show exact post times** | Posts and replies show the date and time they went up instead of 3h or 2d, in your phone's 12 or 24-hour format. Good if you want to know exactly when something was posted. Starts off. Turn it on in Threads X0R settings &gt; Posts. |
| **Spoof SIM region** | Threads sees a SIM and network from a country you pick, with one of that country's real carriers, instead of your own. Meta can still go by your connection and your account. Starts off. Turn it on in Threads X0R settings &gt; Privacy. |
| **Strip photo EXIF &amp; GPS on upload** | Losslessly strips GPS coordinates, camera make/model, timestamps, XMP/IPTC metadata, embedded thumbnails, and Motion Photo tails from uploaded JPEGs (ITU-T T.81 allowlist preserving JFIF, ICC color profiles, and orientation) and filters ExifInterface metadata reads. Starts off in Threads X0R settings &gt; Privacy. |
| **Threads X0R header logo** | Shows the HushThreads logo at the top of your feed instead of the Threads logo. It stays still while the feed refreshes, where Threads' logo spins. Starts off. Turn it on in Threads X0R settings &gt; Appearance. |
| **Trust user-added certificates** | Lets Threads accept security certificates you installed yourself, such as for a work network or a debugging proxy. Meta's own checks stay, so a proxy can't read most traffic. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| **Video playback speed** | Plays videos in Threads at your preferred speed (0.5x to 2.0x) by hooking HeroServicePlayer setPlaybackSpeedInternal, playInternal, and HeroManager.setPlaybackSpeed. Starts off in Threads X0R settings &gt; Feed. |

---

## Tinder (com.tinder)

<img src="https://publicmetadata.co.uk/com.tinder" width="48" height="48" alt="">

**Supported versions:** `17.46.1` `17.45.0`

| Patch | Details |
|---|---|
| **120Hz high refresh rate** | Requests the highest supported display refresh rate mode (90Hz/120Hz/144Hz) on every Tinder Activity window. |
| **AMOLED pure black theme** | Applies pure #000000 OLED window, status bar, and navigation bar backgrounds across Tinder when dark mode is enabled. |
| **Biometric / PIN app lock** | Locks Tinder on background resume using BiometricPrompt (BIOMETRIC_STRONG) and/or salted PBKDF2-HMAC-SHA256 PIN with exponential lockout (immune to Master Pause). |
| **Block ad &amp; attribution trackers** | Strips AD_ID, AdServices, and Install Referrer permissions from AndroidManifest.xml and short-circuits AppsFlyer &amp; Meta Audience Network initialization. |
| **Block screenshot &amp; screen-recording detection** | Prevents Tinder from registering Android 14+ ScreenCaptureCallback and Android 15+ ScreenRecordingCallback while keeping live ON/OFF toggling crash-free. |
| **Block user button on swipe deck** | Repurposes the First Impression button on the swipe deck to open Tinder's native block-user flow. Toggleable live in Tinder X0R. |
| **Change package name (Side-by-side install)** | Renames Tinder's package ID, custom permissions (e.g. MAPS_RECEIVE), and ContentProvider authorities (e.g. FileProvider) so Tinder X0R coexists cleanly alongside stock Tinder.<br><sub>Options: Package name, App name</sub> |
| **Confirm before Super Like** | Displays a quick confirmation prompt when tapping the Super Like button to prevent accidental taps. |
| **Custom launcher app name** | Renames Tinder's launcher display label (e.g. 'Tinder X0R').<br><sub>Options: Launcher app name</sub> |
| **Daily swipe focus guard** | Notifies you when reaching 80% and 100% of your chosen daily swipe budget with +25 snooze in Tinder X0R. |
| **Disable Likes You Gold upsell modal** | Suppresses the recurring Likes You Gold upsell bottom sheet while keeping tab navigation crash-free. |
| **Disable Play Store auto-updates** | Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Tinder, while restoring the real versionCode on in-app PackageInfo queries. |
| **Disable Watch-an-Ad rewarded video sheets** | Automatically dismisses Bouncer and Rewind rewarded-video ad bottom sheets. |
| **Disable consent (CMP) prompt** | Suppresses automatic TCF/CMP ad-consent popups while preserving manual Privacy Preferences access from Settings. |
| **Disable dynamic paywall sheet** | Dismisses PaywallDialogFragment popups immediately when triggered. Opt-in OFF by default; toggleable live in Tinder X0R. |
| **Disable haptic feedback** | Suppresses View haptic feedback and Vibrator pulses during Tinder swipes and UI interactions. Toggleable live in Tinder X0R. |
| **Disable paywall flow** | Short-circuits LaunchPaywallFlow screens. Opt-in OFF by default so manual upgrade clicks remain usable; toggleable live in Tinder X0R. |
| **Distance first on swipe cards** | Promotes the Tappy slide showing distance to position 0 on Main &amp; Curated swipe decks. Toggleable live in Tinder X0R. |
| **Double-back to exit** | Requires pressing Back twice within 2 seconds at the root of Tinder's MainActivity to prevent accidental exits without interfering with child screens. |
| **Fix Google Ads WebView preconnect crash** | Prevents startup IllegalStateException inside Google Mobile Ads SDK WebView Profile.preconnect. |
| **Floating X0R quick-access pill** | Shows a draggable Obsidian-Flame 'X0R' quick-access pill inside MainActivity with persisted coordinates (zero overlay permission). |
| **Ghost typing indicator** | Blocks outgoing typing and room-typing indicator frames over Tinder's Scarlet WebSocket so matches never see 'typing…'. |
| **Global crash handler &amp; redacted logs** | Installs CrashGuard UncaughtExceptionHandler capturing secret-redacted crash traces and enabling Safe Mode after repeated startup crashes. |
| **Hide app in Recents (FLAG_SECURE)** | Applies per-window tracked FLAG_SECURE across Tinder activities to hide thumbnails in Recents and prevent screenshots. |
| **Icebreaker &amp; opener studio** | Provides bilingual curated and custom conversation openers with 1-tap clipboard copy inside Tinder X0R. |
| **Keep screen on** | Keeps the screen awake while browsing Tinder profiles and chats using per-window tracked FLAG_KEEP_SCREEN_ON. |
| **Match &amp; profile notes vault** | Stores up to 100 private tagged offline reminders per match inside Tinder X0R with zero cloud upload. |
| **Remove offer notification pill** | Prevents floating promo discount pills (OfferNotificationPill) from appearing on the swipe deck and match list. |
| **Remove plan banners &amp; upgrade cards** | Removes Gold/Platinum/Plus promo banners and cards across Profile, Settings, Discovery Preferences, and the Likes tab CTA. |
| **Remove sponsored chat messages** | Suppresses sponsored ad messages (/7214/mat.tinder) in the chat tab without disrupting unrelated merged observers. |
| **Remove swipe-stack ads** | Blocks Google Ads and AdRec card injectors on both Main and Curated swipe decks. Toggleable live in Tinder X0R. |
| **Remove upsell dialogs** | Dismisses Boost, Primetime Boost, Headless Purchase, Secret Admirer, and legacy MyLikes Platinum (17.45.0) upsell popups automatically. |
| **Sanitize sharing &amp; copied links** | Strips utm_*, fbclid, gclid, af_*, and referral tracking parameters from shared and copied Tinder URLs. |
| **Screen comfort &amp; OLED night dimmer** | Adds an adjustable (0-65%) warm-amber or pure dim touch-passthrough screen filter across Tinder activities and dialogs. |
| **Screen orientation lock** | Locks Tinder windows to Portrait, Sensor Portrait, or Full Sensor with reversible restoration when disabled. |
| **Settings menu** | Adds the bilingual (Vietnamese/English) 'Tinder X0R' Obsidian-Flame control hub accessible via Settings &gt; Legal &gt; Tinder X0R, floating X0R pill, launcher shortcut, and zaxor-tinder://settings deep link with live ON/OFF switches, search, Quick Profiles, Swipe Stats, Diagnostics, Cache Cleaner, and JSON Backup.<br><sub>Options: Default settings language</sub> |
| **Spoof signature (Fix push notifications)** | Answers Tinder's verified official signing certificate on in-app own-package PackageInfo &amp; SigningInfo reads so Firebase Cloud Messaging push notifications work on non-root builds without hidden API hacks. |
| **Swipe session stats &amp; counter** | Tracks local offline Likes, Passes, Super Likes, Rewinds, right-swipe rate, and blocked ads/upsells inside Tinder X0R. |
| **Unlimited Rewind** | Allows rewinding the last swipe on free accounts without paywall or rewarded-video gates. Toggleable live in Tinder X0R. |
| **Version badge watermark** | Appends a subtle '· Tinder X0R' badge to the App Info version line in Tinder Settings. |

---

## Zalo (com.zing.zalo)

<img src="https://publicmetadata.co.uk/com.zing.zalo" width="48" height="48" alt="">

**Supported versions:** `26.12.01`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Use true-black backgrounds in Zalo's dark mode, with slightly lifted popups, sheets and chat bubbles, and a dimmed call screen that can be made true black in Zaxor Settings. |
| **Auto-hide keyboard on scroll** | Opt-in toggle in Zaxor Settings to automatically dismiss the soft keyboard when scrolling through chat messages. |
| **Biometric app lock** | Opt-in fingerprint, face, and device PIN lock for Zalo app launch/resume and/or individual conversations with configurable grace timeout. Starts OFF in Zaxor Settings. |
| **Block Zalo tracking endpoints** | Opt-in toggle in Zaxor Settings to block Zalo's QoS, ad-platform, tracking log upload, and Google CCT transport telemetry endpoints while keeping chat, media, and call traffic untouched. |
| **Block background trackers** | Opt-in toggle in Zaxor Settings to disable startup/gallery passive GPS location, CPU/RAM telemetry trackers, and social data sharing. |
| **Block rating prompts** | Opt-in toggle in Zaxor Settings to suppress post-call quality rating screens and Google Play in-app review prompts. |
| **Boost call volume** | Opt-in toggle in Zaxor Settings to unlock Zalo's native in-call volume boost control during voice and video calls. |
| **Bug log** | Adds a Debugging section to Zaxor Settings with a local log, 1-tap feedback/bug reporting, and 1-tap log sharing. Errors, crashes and ANRs are always recorded and named by patch.<br><sub>Options: Feedback gateway URL</sub> |
| **Bypass Drive Contacts permission** | Allows Google Drive backup and restore account selection without requiring the Contacts permission. |
| **Bypass conversation protection** | Unblock screenshots, screen recording, forwarding, copying and saving media in protected conversations when enabled in Zaxor Settings. |
| **Call recording** | Adds a record button to the Zalo call screen for 1-1 and group calls, with options to auto-record voice, video and/or group calls and to auto-send each 1-1 recording to the other person. Voice recordings are saved as m4a (AAC) or ogg (Opus) in Music/ZaloRecordings; video calls (1-1, and group calls while a camera is on) can be recorded with picture as mp4 in Movies/ZaloRecordings. A popup shows how each recording is processed, saved and sent; it can be hidden into a chip and reopened. |
| **Change Photos picker package** | Redirects Zalo's built-in Google Photos media picker and provider checks to a patched Google Photos package (e.g. Morphe Photos) and adds it to AndroidManifest &lt;queries&gt;.<br><sub>Options: Photos package name</sub> |
| **Change app name** | Changes Zalo's launcher display name (for example 'Zalo X0R') without cloning the package.<br><sub>Options: Launcher app name</sub> |
| **Chat File Keeper** | Experimental: this patch is still being tested and may not work correctly yet. Backs up chat photos, videos, voice messages and files, encrypted, to your own S3 server and shows them again in the chat after Zalo deletes them from its servers. Set up in Zaxor Settings. |
| **Chat avatar comet** | Draws a customizable animated glowing comet border around avatars in chats and the conversation list. |
| **Chat focus reader** | Opt-in compact floating pill inside ChatView to hide the composer (and optionally header) for distraction-free reading and jump quickly to the top or latest message. |
| **Chat heads instead of Android bubbles** | Use Zalo's overlay chat heads rather than native Android bubbles on Android 11 and newer. |
| **Chat reaction picker** | Allow the enabled chat reaction UI without a matching subscription package. |
| **Chat screen glass** | Opt-in Liquid Glass &amp; Soft Blur styling for Chat screen header/composer and Global Search bar plus pulsing Unread Glow halo on dock tabs, while preserving all native buttons. |
| **Clean Global Search** | Opt-in toggle in Zaxor Settings to remove OA ads, trending autocomplete suggestions, and auto-added Game Center / Zalo Video quick-access tiles from Global Search. |
| **Clean chat list** | Per-conversation privacy controls (hide preview, hide avatar, custom local display name, suppress unread badge/highlight) via long-press plus global toggles to hide timestamps, Draft labels, and preview emojis. |
| **Clone package** | Install an ARM64 Zalo clone alongside the original with a custom package and app name. Separate accounts are required.<br><sub>Options: Clone package name, Clone app name</sub> |
| **Configurable backup interval** | Lets you customize Zalo's automatic Drive backup interval (default 24h, or 1 / 3 / 6 / 12 hours) live in Zaxor Settings. |
| **Confirm before call** | Shows a native confirmation dialog before placing voice, video, or group calls from the chat header, toggleable in Zaxor Settings. |
| **Confirm before sending stickers** | Opt-in double-tap protection in Zaxor Settings to prevent accidentally sending stickers on a single tap. |
| **Confirm send guard** | Mark sensitive chats or work groups in Chat Info or Conversation long-press menu to require a 1-tap confirmation dialog before sending text messages, photos, videos, files, or voice messages (with optional 60-second temporary unlock). |
| **Contact notes** | Attach private offline notes (bank numbers, VIP details, reminders) to any contact or group via Chat Info and Conversation long-press menu, with a searchable Notes Vault in Zaxor Settings. |
| **Conversation glass menu** | Applies the live Liquid Glass lens to the conversation long-press context menu when Liquid Glass is enabled. |
| **Custom accent color** | Choose Zalo's accent color and light header gradient in Zaxor Settings (Android 11+). Buttons, links, tabs, checkmarks and the header follow it, with white or black text picked for contrast. Applied after restarting Zalo. |
| **Custom app font scale** | Opt-in preset selector in Zaxor Settings (89%–160%) to override Zalo's global font scale ratio independently of Android system font size. |
| **Custom app icon** | Adds 9 launcher icon presets (Original, Nature, Glitch, Pixel, AMOLED Black, Cyberpunk Neon, Gold VIP, Minimal White, Stealth Notes, and an optional Custom icon from your own images) switchable live in Zaxor Settings. The splash screen and Zalo notifications follow the selected icon.<br><sub>Options: Custom icon: foreground, Custom icon: monochrome, Custom icon: notification, +2 more</sub> |
| **Custom chat text color** | Live 5-target color studio in Zaxor Settings to customize outgoing/incoming text, links, and chat bubble background colors without restarting. |
| **Custom chat wallpaper** | Full-screen Wallpaper Studio in Zaxor Settings with solid colors, procedural doodle patterns, custom gallery photos, dim scrim, and live chat preview. |
| **Custom disappearing TTL** | Opt-in picker in Zaxor Settings to override the outgoing self-destruct timer for disappearing-message chats (10s, 30s, 1m, 5m, 15m, 1h, 6h, 12h, 24h, or 7d). Leaves normal chats untouched. |
| **Custom font** | Choose a font in Zaxor Settings for Zalo's text, chat messages, info card, options, and contacts. |
| **Custom sounds** | Choose custom notification and incoming-call sounds in Zaxor Settings. |
| **Customize navigation tabs** | Hide and reorder the tabs of Zalo's main navigation bar in Zaxor Settings. The first tab opens when Zalo starts. |
| **Disable Timeline precache and reload** | Opt-in toggle in Zaxor Settings to disable Timeline background video precaching and stop Timeline from auto-reloading to the top. |
| **Disable Timeline video autoplay** | Opt-in toggle in Zaxor Settings to force Timeline video autoplay to Never, saving battery, RAM, and mobile data. |
| **Disable animated sticker autoplay** | Opt-in toggle in Zaxor Settings to stop animated stickers from auto-playing in bubbles, banners, replies, and the sticker panel, and to suppress full-screen sticker popups. |
| **Disable auto-share profile updates** | Opt-in toggle in Zaxor Settings to uncheck auto-sharing avatar, cover photo, and bio edits to Timeline by default. |
| **Disable built-in DoH** | Opt-in toggle in Zaxor Settings to skip Zalo's built-in DoH setup so Android Private DNS, AdGuard, or NextDNS takes effect. |
| **Disable chat effects** | Opt-in toggle in Zaxor Settings to disable full-screen chat keyword effects and stop GIF previews from auto-playing in the GIF panel. |
| **Disable sponsored and offline ads** | Disables Story sponsored ads, Community ads, and Adtima offline ad gates while keeping messages and calls untouched. |
| **Disable telemetry &amp; Ad ID** | Strips Google Advertising ID permissions, disables Firebase Crashlytics telemetry uploads, forces Adtima Limit Ad Tracking (LAT), and removes third-party AdMob/DFP/IMA ad networks. |
| **Drive backup via microG** | Enable Google Drive photo backup and use microG for Drive accounts and authentication. |
| **Enable E2EE everywhere** | Opt-in toggle in Zaxor Settings to unlock End-to-End Encryption entry points for group chats and stranger conversations. |
| **Enable group nicknames** | Opt-in toggle in Zaxor Settings to unlock setting and displaying custom member nicknames inside group conversations. |
| **Enable stranger notifications** | Adds an opt-in switch in Zaxor Settings to allow out-of-app notifications for Stranger Box messages. |
| **Enhance video calls** | Opt-in toggle in Zaxor Settings to unlock video call screen rotation &amp; beauty filters and suppress post-call RBT upsell banners. |
| **Exact message timestamps** | Opt-in toggle in Zaxor Settings to show exact seconds (HH:mm:ss) on chat message timestamps. |
| **Expand multi-select limit** | Opt-in toggle in Zaxor Settings to raise the client-side multi-select message limit to 200 and chat photo batch send limit to 100. |
| **Fast notifications** | Accelerates Zalo push and message notifications on Non-Root Android: holds a rate-budgeted 8s partial WakeLock on FCM wakeup, clamps chat socket reconnect backoff to 15s max while online, adds an opt-in silent Keep-Alive foreground service with instant network-change reconnect, and provides 1-tap Doze exemption &amp; Messages channel settings in Zaxor Settings. |
| **Filter promo notifications** | Filters Timeline, Stories, and Zalo Video push notifications while keeping message, call, friend-request, and birthday notifications intact. Toggleable in Zaxor Settings. |
| **Fix video call volume** | Fixes very low incoming voice volume on video calls by re-applying the speaker route after the call connects. Only enable this if your video calls are too quiet on speaker. |
| **Force high refresh rate** | Opt-in picker in Zaxor Settings to request Maximum (120-144Hz), 90Hz, or 60Hz refresh rate on every Zalo window while preserving native physical resolution. |
| **Force highest video quality** | Prefer 1080p, 8 Mbps, 60 fps when compressing outgoing videos instead of Zalo's lower defaults, toggleable in Zaxor Settings. |
| **Google Maps via microG** | Serve Zalo's embedded location-sharing Google Maps through microG with a LocationManager source so maps render and never ANR on re-signed non-root builds. |
| **Hide Birthday hub** | Opt-in toggle in Zaxor Settings to hide the Birthday hub, Contacts birthday red dots, and daily birthday reminder notifications. |
| **Hide Business Box in Messages** | Hide the Business Box row in Messages when enabled in Zaxor Settings. |
| **Hide Discovery red dots** | Opt-in toggle in Zaxor Settings to hide Discovery red notification dots and 'N' badges on bottom navigation tabs while keeping numeric unread message counts untouched. |
| **Hide Media Box in Messages** | Hide the Media Box row in Messages when enabled in Zaxor Settings. |
| **Hide OA accounts in Messages** | Hide OA accounts in Messages and/or mute their notifications. Both options are configurable in Zaxor Settings. |
| **Hide Stories bar** | Opt-in toggle in Zaxor Settings to hide the Stories bar and story rings across Timeline, Contacts, and Profiles. |
| **Hide Timeline ZVideo tab** | Opt-in toggle in Zaxor Settings to hide the Zalo Video sub-tab and its badge inside the Timeline tab. |
| **Hide Zalo Video ads** | Stop Zalo Video from loading sponsored videos, overlay, comment and outstream ads when enabled in Zaxor Settings. |
| **Hide Zalo update prompts** | Suppresses Zalo's native in-app update reminders, red warning badges, and Play Core update prompts, toggleable in Zaxor Settings. |
| **Hide ads in Messages** | Hide Z Instant Ads rows in Zalo's Messages page when enabled in Zaxor Settings. |
| **Hide call ended toast** | Suppresses the toast popup when the other party ends a call, toggleable in Zaxor Settings. |
| **Hide chat list call button** | Opt-in toggle in Zaxor Settings to hide quick call-back buttons on missed-call rows in the Messages list, preventing accidental calls. |
| **Hide chat tooltips** | Opt-in toggle in Zaxor Settings to suppress promotional tooltips in chat (trending stickers, zCloud/HD photo nags, community upgrades, remove-friend suggestions, and missed-call popups). |
| **Hide delivery receipts** | Suppress outgoing message delivery ACKs when enabled in Zaxor Settings. |
| **Hide feed ads** | Remove sponsored and advertising items from Zalo's user feed when enabled in Zaxor Settings. |
| **Hide friend suggestions in Messages** | Opt-in toggle in Zaxor Settings to hide "People you may know" friend suggestion cards from the Messages tab. |
| **Hide preview in Recents** | Opt-in toggle in Zaxor Settings to hide Zalo's thumbnail in the Android Recents switcher while keeping in-app screenshots enabled. |
| **Hide read receipts** | Keep outgoing read receipts private while retaining delivery ACKs when enabled in Zaxor Settings. Adds a Mark as read button to the chat toolbar for sending a read receipt on demand; the button can be hidden in Zaxor Settings. |
| **Hide sticker suggestions** | Opt-in toggle in Zaxor Settings to disable floating sticker auto-suggestion popups while typing in chats and feed. |
| **Hide story views** | Watch others' Zalo Stories anonymously without sending seen/view reports, toggleable in Zaxor Settings. |
| **Hide text typing** | Hide outgoing text typing and voice recording indicators in direct and group chats when enabled in Zaxor Settings. |
| **Hide video section in Timeline** | Opt-in toggle in Zaxor Settings to hide injected video and Zalo Video cards in the Timeline feed. |
| **Hide zCloud prompts** | Opt-in toggle in Zaxor Settings to hide zCloud upgrade/migration reminder sheets and Personal-tab red dots. |
| **Hide zStyle and zBusiness** | Hides the promotional zStyle conversation in Messages and zBusiness/zStyle banners in the Personal tab, toggleable in Zaxor Settings. |
| **High-quality voice messages** | Opt-in toggle in Zaxor Settings to upgrade AAC voice note recording from 16 kHz / 64 kbps to studio 44.1 kHz / 128 kbps. |
| **Hold stories at end** | Opt-in toggle in Zaxor Settings that stops Stories from automatically advancing to the next story when the timer completes, while keeping manual tap and swipe navigation untouched. |
| **Inbox filter chips** | Adds a quick horizontal filter bar (All, Unread, Direct, Groups, Strangers, OA) at the top of the Messages tab, toggleable in Zaxor Settings. |
| **Inline message translator** | Adds a Translate action to the chat message long-press menu to translate messages into Vietnamese, English, Chinese, Japanese, Korean, French, German, or Thai in a clean popup. |
| **Instant delete effect** | Opt-in toggles in Zaxor Settings to skip the 'Delete for me' confirmation dialog &amp; undo snackbar and play a smooth Thanos dust particle disintegration animation when deleting messages. |
| **Keep disappearing messages** | Opt-in toggle in Zaxor Settings to stop Zalo's local TTL expiry worker and message-expiry check from deleting disappearing messages on your device. |
| **Keep expired media accessible** | Prevents Zalo from marking old chat files and media as expired when still locally or remotely readable. |
| **Keep recalled messages** | Keep received messages and locally available photos after another user recalls them, when enabled in Zaxor Settings. |
| **Keep screen on in chat** | Opt-in toggle in Zaxor Settings to keep the display awake while viewing a chat conversation. |
| **Liquid glass navigation bar** | Turn the main-screen tab bar into a floating glass pill that content scrolls behind. Can be switched off in Zaxor Settings. |
| **Local message reminders** | Schedule per-conversation local message reminders with draft text via Chat Info, Conversation menu, or Zaxor Settings; tapping the reminder notification opens the chat and auto-fills the composer. |
| **Mark as read from notifications** | Adds Mark as read to chat, reaction, message error and missed Zalo call notifications, and Mark all as read when two or more conversations have notifications. Read receipts follow the Hide read receipts setting. |
| **Media info** | Inspect real file size, pixel dimensions (MP), video duration/bitrate, JPEG EXIF/GPS status, and Original/HD quality verdict from the message long-press menu and a live badge inside the full-screen media viewer. |
| **Message bookmarks** | Adds unlimited private local message bookmarking from the message long-press menu with a searchable Bookmarks Vault in Zaxor Settings and Chat Info (no 3-pin limit, never synced to cloud). |
| **Message input lines** | Adds a setting to change how many lines the chat message input shows before scrolling. |
| **Message shield** | Opt-in anti-snooping privacy blur for the Messages list and chat conversations with a 1-tap floating toggle button. |
| **Minimal top bar** | Opt-in toggles in Zaxor Settings (Navigation) to independently hide the QR scanner icon and '+' add button on Zalo's main top action bar across all tabs. |
| **Mute @All notifications** | Block @All and forced notifications in muted group chats. Configurable in Zaxor Settings and per group in the group options. |
| **Native signature fix** | Allow Zalo 26.12.01 ARM64 to start after patching and re-signing. ARMv7 is not supported. |
| **Notification burst cooldown** | Silences repeated sound and vibration bursts (FLAG_ONLY_ALERT_ONCE) when the same conversation sends rapid consecutive messages within a configurable cooldown window. Incoming calls are never muted. |
| **Notification history** | Opt-in local notification log (up to 500 entries per account) with search, category filters, copy, and JSON export in Zaxor Settings. |
| **Notification privacy shield** | Opt-in privacy shield in Zaxor Settings to hide Zalo message previews on the lock screen or rebuild stealth notifications everywhere (stripping avatars, shortcuts, MessagingStyle, actions, and RemoteViews) while keeping active calls untouched. |
| **Notification rules** | Opt-in keyword and sender allow/block notification filter engine with Vietnamese diacritic-insensitive matching. Allow rules override block rules and active calls are never muted. |
| **Offline chat exporter** | Adds Export chat history (styled offline HTML or plain TXT) to Chat Info and Conversation long-press menu, reading directly from Zalo's local database with zero cloud uploads. |
| **One-tap Ghost Mode** | Master 1-tap stealth toggle in Zaxor Settings that enables all 6 privacy shields (read receipts, delivery receipts, typing, voice recording, story views, and online status) and restores your prior settings cleanly when turned off. |
| **Open links in external browser** | Applies Zalo's "Mở bằng trình duyệt web" choice (Settings &gt; Privacy &gt; Chọn cách mở link) to all links, including link-preview video cards, feed and comment links, group board/My Cloud links and scanned QR links. Zalo's own links (zalo.me) still open in Zalo. You must select "Mở bằng trình duyệt web" in that setting; with the default "Mở bằng Zalo" nothing changes. |
| **Passcode relock grace** | Adds 5, 10 and 30 minute options to Zalo's passcode lock timeout, plus a "When app closes or screen turns off" option that keeps Zalo unlocked while you switch apps and locks it when the screen turns off or Zalo is closed. |
| **Per-contact sounds** | Assign unique notification alert sounds per contact or VIP group via Chat Info, Conversation long-press menu, and Zaxor Settings. |
| **Quick rename in chat header** | Opt-in toggle in Zaxor Settings so long-pressing a 1:1 conversation's title header opens Zalo's native nickname sheet directly. |
| **Reaction controls** | Opt-in toggles in Zaxor Settings to either hide the chat reaction bar &amp; suppress accidental heart gestures, or add a custom arbitrary Unicode emoji reaction picker button. |
| **Read-only chats** | Long-press a conversation in the Messages list to lock it read-only, preventing accidental messages, reactions, or calls. |
| **Remove media backup age limit** | Overrides BACKUP_MEDIA_LIMIT_TIME_DAY readers to 0 so Zalo backs up older media without an age cutoff. |
| **Restore Dev Tools menu** | Opt-in toggle in Zaxor Settings (Debugging) that unhides and wires functional Dev Tools inside Settings &gt; About Zalo. |
| **Restore Google Drive backup** | Opt-in toggle in Zaxor Settings to unhide Zalo's hidden and maintenance-only Google Drive backup sections in Backup &amp; Restore settings. |
| **Restore profile music** | Opt-in toggle in Zaxor Settings to re-enable MP3 profile background music flags and prevent forcing migration to paid zStyle RBT. |
| **Rich text formatting** | Adds a formatting toolbar (Aa) to the message composer and sends bold, italic, underline, strikethrough, size, color, lists and indent as rich text that the Zalo app and Zalo Web display. Copying a formatted message or composer text and pasting it into the composer keeps the formatting. Toggle in Zaxor Settings. |
| **Save media** | Adds Save to Gallery for profile avatar, profile cover, Story, Zalo Video, feed videos, and post videos and photos. |
| **Save sticker/GIF** | Adds a Save Sticker / GIF action to the message long-press menu to export chat stickers and GIFs directly to Pictures/ZaloStickers. |
| **Search recent contacts grid** | Shows up to 10 recent searched contacts in a 5x2 grid inside Global Search V3, toggleable in Zaxor Settings. |
| **Selectable partial text copy** | Opt-in toggle in Zaxor Settings to open a selectable text dialog when tapping Copy on a chat message, letting you highlight and copy any exact substring plus a 1-tap Copy all button. |
| **Send photos in original quality** | Unlocks Zalo's native original-photo quality option and selects it by default while preserving its normal quality picker, toggleable in Zaxor Settings. |
| **Share hidden sticker packs** | Opt-in toggle in Zaxor Settings to bypass the hidden-pack share restriction in both the sticker panel and chat sticker bubbles. |
| **Smart auto-reply** | Opt-in Away / Driving auto-reply that responds to incoming direct message notifications via Android's official RemoteInput Quick Reply action with per-chat cooldown and loop protection. |
| **Strip photo EXIF** | Losslessly strips GPS coordinates, camera model, and timestamps from outgoing photos before upload while keeping orientation and pixel quality intact, toggleable in Zaxor Settings. |
| **Unlimited quick messages** | Remove the client-side limit on the number of quick messages, ignoring the server-provided cap. |
| **Unlock My Cloud hide and pinning** | Opt-in toggle in Zaxor Settings to allow hiding My Cloud behind a PIN and unlock pinning OA and stranger conversations (up to 10). |
| **Unlock chat labels** | Opt-in toggle in Zaxor Settings to unlock Comm4Work conversation labels, tag manager, and label filter controls. |
| **View online status privately** | Hide your activity and show confirmed current-online status in the individual chat header when available. |
| **Voice note tools** | Adds Save voice note (.m4a/.aac) to the message long-press menu and configurable playback speed (1.0x / 1.25x / 1.5x / 2.0x) for chat voice messages in Zaxor Settings. |

---
