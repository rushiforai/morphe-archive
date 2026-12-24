# ChapChap Patches (`v1.1.1`)

Total patches: **206** — target app: `com.snapchat.android` (Snapchat Android `14.37.0.56`, `14.33.1.0`). Options: **76**.

> Risk legend: **Safe** (local UI/QoL/privacy/tools), **Client-Only** (visible only on your device or local unlock), **Account Risk** (spoofs client state, changes outgoing requests, or touches sensitive API actions; review before enabling).

| Patch | Risk | Default | Description |
| --- | --- | --- | --- |
| `Accent color` | Safe | On | Safe: Accent for switches, chips and highlights. Options: Accent color: Snapchat yellow / Blue / Mint / Pink / Amber / Violet / Cyan / Red. |
| `Account switcher / backup` | Safe | Off | Safe: Backup + restore Snapchat shared_prefs/databases/small files to/from app external storage (SnapTweaks settings preserved; no live login automation) |
| `Allow screen recording` | Safe | Off | Safe: Lustx port: clears SurfaceView.setSecure so Snapchat surfaces can be captured by screen recorders. |
| `Allow screenshots` | Safe | Off | Safe: Lustx port: clears FLAG_SECURE from Window.addFlags/setFlags calls so Snapchat windows allow screenshots. |
| `Allow text selection` | Safe | Off | Safe: Lustx port: forces setTextIsSelectable/setLongClickable true so more text can be selected and copied. |
| `App language (English / Türkçe)` | Safe | On | Safe: Patch option English / Türkçe: translates Snapchat's entire native UI and ChapChap menus, feature titles, dialogs, rules and injected rows (saved in-app choice overrides it). Options: App language (English / Türkçe): English / Türkçe. |
| `AppLock` | Safe | Off | Safe: Require a PIN before Snapchat opens |
| `Appearance bootstrap override` | Safe | On | Safe: Client bootstrap theme applied on next launch. Options: Appearance bootstrap override: Off / Always light / Always dark. |
| `Auto Spotlight` | Account Risk | Off | Account risk: Background loop every 2-3 minutes: fetch the newest unseen trending video + caption, add it to Camera Roll as a real indexed video (width/height/duration), drive Snapchat's native Spotlight uploader with Share to Story forced off, then remove the temporary copy. Honours the topic/keyword filter options below and the in-app Auto Spotlight dialog. Options: Upload interval: Every 2 minutes / Every 3 minutes; Topics filter (text); Required keywords (text); Blocked keywords (text); Bait / thirst-trap filter (on/off); Review manual Run now before Post (on/off). |
| `Auto delete sent messages` | Account Risk | Off | Account risk: Erase outgoing messages natively after a short delay. Options: Delete delay: 1 second / 3 seconds / 5 seconds / 10 seconds / 30 seconds. |
| `Auto mark as read` | Account Risk | Off | Account risk: Mark incoming chats/snaps read natively (off with ghost reads) |
| `Auto open snaps` | Account Risk | Off | Account risk: Send native READ update for incoming snaps |
| `Auto reply` | Account Risk | Off | Account risk: Reply to incoming chats with a configured text + cooldown. Options: Reply text (text); Cooldown per chat: 30 seconds / 60 seconds / 2 minutes / 5 minutes / 15 minutes. |
| `Auto-sender jitter` | Safe | Off | Safe: Randomize delay between spam sends |
| `Auto-sender numbering` | Safe | Off | Safe: Append #1, #2... to each spam message |
| `Auto-sender retry` | Safe | On | Safe: Retry a failed native send once |
| `Auto-sender uppercase` | Safe | Off | Safe: Send spam messages in UPPERCASE |
| `Better transcript` | Safe | Off | Safe: Override ASR language model/UI language for voice note transcripts. Options: Transcript language: English (US) / English (UK) / Türkçe / Deutsch / Español / Français / Italiano / Português (Brasil) / Русский / العربية / हिन्दी / 日本語 / 한국어 / 中文 (简体). |
| `Block analytics uploads` | Safe | On | Safe: Stop Blizzard analytics windows |
| `Block chat ad request only` | Safe | Off | Safe: Chat ad delegate NOTFOUND without Remove ads |
| `Block recording callback` | Safe | Off | Safe: Neutralise screen-recording callback only |
| `Block screenshot callback` | Safe | Off | Safe: Neutralise Android screenshot callback only |
| `Bypass action restrictions` | Safe | On | Safe: Keep save + react on restricted messages |
| `Bypass screenshot detection` | Safe | Off | Safe: Lustx port: blocks MediaStore ContentObserver and FileObserver screenshot detection callbacks. Options: Block MediaStore observers (on/off); Block file observers (on/off). |
| `Bypass video length restriction` | Account Risk | Off | Account risk: Lift memories picker clip and snap duration caps |
| `COF Override (config booleans)` | Account Risk | Off | Account risk: Force listed Snapchat config boolean IDs to true (prefix ! to force false) by rewriting config provider getters at return. Configure the IDs below or in the in-app editor. Options: Forced config IDs (text). |
| `Call recorder (mic/speaker)` | Safe | Off | Safe: Record call audio from VOICE_CALL -> VOICE_COMMUNICATION -> MIC while a call is off-hook; 5 s self-test; saves WAV to Music/SnapTweaks/CallRecordings (remote party depends on routing) |
| `Camera & config optimization` | Safe | Off | Safe: Override Snapchat config: JPEG quality 100, camera session/HD-mode/continuity flags, bypass ad gate, highest FPS, early camera start |
| `Category blurbs` | Safe | On | Safe: Show blurbs on hub category cards |
| `ChapChap Valdi host routing` | Safe | On | Safe: Adds the compiled ChapChap Valdi module asset for in-host Valdi subscreen navigation |
| `ChapChap branding` | Safe | On | Safe: Replaces Snapchat launcher icon with the ChapChap yellow ghost icon and injects login branding assets |
| `Chat row message preview` | Safe | Off | Safe: Show the latest kept message under each chat row |
| `Chat row snap preview` | Safe | Off | Safe: Show the latest SnapVault-saved snap image as a thumbnail on chat rows whose newest message is a Snap |
| `Chat wallpaper downloader` | Safe | Off | Safe: Decrypt conversation chat wallpapers (AES-256-CBC) and save to Pictures/SnapTweaks/ChatWallpapers |
| `Clean clipboard links` | Safe | On | Safe: Strip tracking params from copied links |
| `Clean invisible chars on send` | Account Risk | Off | Account risk: Strip zero-width and bidi control characters |
| `Compact rows` | Safe | Off | Safe: Tighter feature rows, more per screen |
| `Conversation toolbox` | Safe | Off | Safe: Native per-chat dialog: clear history, message vault and chat id lookup |
| `Convert message edit (local)` | Safe | Off | Safe: Locally convert recent SNAP messages to external media in chat and restore the original bytes |
| `Crash-loop safe mode` | Safe | On | Safe: Pause optional effects automatically after three Snapchat starts within 45 seconds |
| `Custom JSON theme` | Safe | Off | Safe: Use colours from a custom JSON theme object for the ChapChap panel (bg, card, cardAlt, text, dim, chip, accent). Options: Theme JSON (text). |
| `Custom emoji map in app text` | Safe | Off | Safe: Apply your emoji JSON map to displayed Snapchat text |
| `Custom emoji map on send` | Account Risk | Off | Account risk: Replace emoji characters in outgoing messages using a JSON map of emoji -> replacement text (the same map drives the in-app text emoji transform). Options: Emoji map JSON (text). |
| `Custom in-app branding` | Safe | Off | Safe: Use your own hub title and subtitle in the ChapChap panel; leave the options blank for the default branding. The strings can also be edited in Extensions & Styling. Options: Hub title (text); Hub subtitle (text). |
| `Custom streak expiration` | Safe | Off | Safe: Show streak time left as 5🔥 2h 15m instead of hourglass emoji |
| `Debug view inspector` | Safe | Off | Safe: Expose view ids and text via accessibility |
| `Default volume controls` | Safe | Off | Safe: Let volume keys control system volume |
| `Deleted marker` | Safe | On | Safe: Prefix restored chat text with [deleted] |
| `Deleted messages` | Safe | On | Safe: Keeps deleted/erased chat messages: hooks both com.snapchat.client.messaging.Message constructors so original MessageContent/MessageMetadata are cached and restored when Snapchat builds the deleted placeholder (text bubbles get a [deleted] marker), and logs messages locally for the Message vault viewer. Runtime switch: Tools → Keep deleted messages. |
| `Detail version badge` | Safe | On | Safe: Show vX.Y.Z pill on detail screens |
| `Developer mode` | Safe | Off | Safe: Unlock config JSON export, import and diagnostics |
| `Device Spoofer (Build fields)` | Account Risk | Off | Account risk: Rewrite android.os.Build fields plus app-side Android ID and installer-package reads in-process to a chosen device profile. Framework/native property readers are not hooked. Options: Build field overrides (text). |
| `Dim behind panel` | Safe | On | Safe: Darken Snapchat behind the panel |
| `Disable Custom Tabs` | Safe | Off | Safe: Open links without binding Chrome Custom Tabs |
| `Disable GMS dialogs` | Safe | Off | Safe: Suppress Google Play Services error dialogs |
| `Disable Memories Snap feed` | Safe | Off | Safe: Block the Camera Memories feed entry |
| `Disable SSL pinning` | Safe | On | Safe: Disables Snapchat's certificate pinning so a user-installed proxy CA (mitmproxy, Burp, HTTP Toolkit) can decrypt traffic: native Cronet gets no CertPins while certificate validation stays enabled (forcing Cronet's 'disable SSL cert validation for testing' flag stalls Spotlight/media uploads), OkHttp CertificatePinner.check becomes a no-op, and network_security_config trusts user certificates in base-config. |
| `Disable ads` | Safe | On | Safe: Blocks Stories/Spotlight/Chat feed ad insertion and removes the advertising ID permissions (runtime switch: SnapTweaks → Home → Remove ads). Also hosts the Blizzard upload short-circuit, which is driven by its own 'Block analytics uploads' switch. |
| `Disable confirmation dialogs` | Safe | Off | Safe: Auto-confirm Snapchat erase/remove/block/clear dialogs |
| `Disable location` | Safe | Off | Safe: Removes location permissions and reports no usable location provider. Conflicts with Fake Traveler — leave off to use the map or location spoofer. |
| `Disable permission requests` | Safe | Off | Safe: Auto-answer Snapchat runtime permission requests as granted without system dialogs and short-circuit app permission checks (s4h/a, xla1/b; system checks still apply) |
| `Disable replay in friend feed` | Safe | Off | Safe: Replace replay requests with the action menu |
| `Disable telecom framework` | Safe | Off | Safe: Skip Jetpack Telecom registration |
| `Double tap chat action` | Safe | Off | Safe: Double-tap a chat item to copy its text and mark it read (suppresses reply camera) |
| `Drop READ updates` | Account Risk | Off | Account risk: Drop READ message updates only |
| `Drop RELEASE updates` | Account Risk | Off | Account risk: Drop RELEASE message updates only |
| `Drop REPLAY updates` | Account Risk | Off | Account risk: Drop REPLAY message updates only |
| `Drop SAVE updates` | Account Risk | Off | Account risk: Drop SAVE message updates only |
| `Drop SCREENSHOT updates` | Account Risk | Off | Account risk: Drop SCREENSHOT updates only |
| `Drop SCREEN_RECORD updates` | Account Risk | Off | Account risk: Drop SCREEN_RECORD updates only |
| `Drop UNSAVE updates` | Account Risk | Off | Account risk: Drop UNSAVE message updates only |
| `Edit text override` | Safe | Off | Safe: Remove input length caps and allow multiline |
| `Emoji image rendering` | Safe | Off | Safe: Draw built-in/external PNG emoji as images in app text |
| `Expand :shortcodes: on send` | Account Risk | Off | Account risk: Turn :fire: :heart: codes into emoji on send |
| `Extra features` | Safe | On | Safe: Extra runtime-gated tweaks: disable Custom Tabs, GMS dialogs, Memories Snap feed, Telecom registration, forced keyboard, replay-in-feed and forced volume controls; hide active music; Meo passcode bypass; video length bypass; infinite story boost; no friend score delay; block outgoing sends. |
| `Fake Snapscore` | Client-Only | Off | Client-only: Show a custom Snapscore value on your own profile and score pill. Display-only and local: the real server-side score is unchanged. Options: Snapscore value (text). |
| `Fake Snapscore hooks` | Client-Only | On | Client-only: hollowify port: visually replaces the Snapscore number shown on your own profile and in the 'Your Snapscore' pill dialog with a custom value (Tools → Snapscore → Fake Snapscore). Display-only and local to this device: your real Snapscore is stored server-side and is not changed, other people still see your real score. Runtime switch: Fake Snapscore. |
| `Fake Snapstreak` | Client-Only | Off | Client-only: Show a custom Snapstreak count on your own profile badge. Display-only and local. Options: Snapstreak count (text). |
| `Fake Traveler` | Account Risk | On | Account risk: Non-root mock GPS with a Snap Map globe button (Teleport, Routes, Schedules, Instant reset), place/coordinate search, saved places, OSRM road routes, accuracy control and auto-resume after reboot. Adds ACCESS_MOCK_LOCATION; select Snapchat (or Snapchat Clone) under Developer options â†’ Select mock location app, then open SnapTweaks â†’ Travel. Conflicts with Disable location. |
| `First-run battery prompt` | Safe | On | Safe: Show the battery optimization prompt once |
| `Force messages reactable` | Account Risk | Off | Account risk: Reactable action only (master off) |
| `Force messages saveable` | Account Risk | Off | Account risk: Saveable action only (master off) |
| `Force refresh rate` | Safe | Off | Safe: Lustx port: rewrites Snapchat's Surface.setFrameRate requests to a chosen 60/90/120 Hz target. Options: Target refresh rate: 120 / 90 / 60; Patch Surface.setFrameRate() (on/off). |
| `Free snap timer` | Account Risk | Off | Account risk: Lift custom snap-mode duration limits |
| `Friend notes` | Safe | Off | Safe: Local per-friend notes shown as a pill on chat rows (no server sync) |
| `GMS support` | Safe | On | Safe: Keeps Google Play services intact and adds the com.google.android.gms package query (Android 11+ visibility). Works together with the signature spoof for GMS-backed login and APIs. |
| `Ghost chat reads only` | Account Risk | Off | Account risk: Hide displayedMessages receipts only |
| `Ghost enter-chat presence` | Account Risk | Off | Account risk: Drop enterConversation presence only |
| `Ghost exit-chat presence` | Account Risk | Off | Account risk: Drop exitConversation presence only |
| `Ghost legacy typing` | Account Risk | Off | Account risk: Hide legacy typing notifications only |
| `Ghost media views only` | Account Risk | Off | Account risk: Hide mediaMessagesDisplayed receipts only |
| `Ghost presence typing` | Account Risk | Off | Account risk: Hide Valdi typing events only |
| `Ghost read receipts` | Account Risk | Off | Account risk: Don't send opened or read receipts |
| `Ghost save alerts` | Account Risk | Off | Account risk: No save, screenshot or replay alerts |
| `Ghost typing` | Account Risk | Off | Account risk: Don't send typing indicators |
| `Glass tab switcher` | Safe | On | Safe: Floating frosted-glass capsule behind Snapchat's bottom tab bar (experimental, toggles live) |
| `Global Snapchat tint` | Safe | On | Safe: Client-side color filter over all of Snapchat. Options: Global Snapchat tint: Off / Warm / Cool / Night dim / Green. |
| `Global app theme preset` | Safe | On | Safe: One-tap palette for all of Snapchat: tint, filter, window and bars. Options: Global app theme preset: Off / AMOLED Noir / Warm Sepia / Midnight Blue / Emerald / Rose Quartz / Cyberpunk / Mono Ink. |
| `Global render filter` | Safe | On | Safe: Full-window render filter: grayscale, sepia, invert. Options: Global render filter: Off / Grayscale / Sepia / Invert / Night blue. |
| `HTML transcript export` | Safe | On | Safe: Export saved MessageVault rows as an offline readable HTML transcript |
| `Hide AI chat rows only` | Safe | Off | Safe: AI_ROW pattern without the master switch |
| `Hide AI features` | Safe | On | Safe: Hide AI rows, chips and AI upsells |
| `Hide Best Friends chip` | Safe | Off | Safe: Hide the Best Friends filter chip |
| `Hide Calls chip` | Safe | Off | Safe: Hide the Calls filter chip |
| `Hide Games chip` | Safe | Off | Safe: Hide the Games filter chip |
| `Hide Groups chip` | Safe | Off | Safe: Hide the Groups filter chip |
| `Hide Map tab` | Safe | Off | Safe: Remove Map from the bottom bar |
| `Hide My AI chip` | Safe | Off | Safe: Hide the My AI filter chip |
| `Hide My AI row` | Safe | On | Safe: Remove My AI from the chat list |
| `Hide Near me chip` | Safe | Off | Safe: Hide the Near me filter chip |
| `Hide New Reactions` | Safe | Off | Safe: Hide the New Reactions banner |
| `Hide New chip` | Safe | Off | Safe: Hide the New filter chip |
| `Hide Spotlight tab` | Safe | Off | Safe: Remove Spotlight from the bottom bar |
| `Hide Stories tab` | Safe | Off | Safe: Remove Stories from the bottom bar |
| `Hide Streaks chip` | Safe | Off | Safe: Hide the Streaks filter chip |
| `Hide Team Snapchat row` | Safe | Off | Safe: Remove Team Snapchat from the chat list |
| `Hide UI labels` | Safe | Off | Safe: Hide batches of Snapchat's built-in text labels at runtime. Each option toggles one label family (244 rules in total); per-label switches remain available in the in-app hub. Options: Chat list, receipts & message actions (22 labels) (on/off); Profile & privacy rows (7 labels) (on/off); Navigation, tabs & settings (18 labels) (on/off); Stories, chats & premium labels (27 labels) (on/off); Status, discovery & social labels (23 labels) (on/off); Generic actions & badges (17 labels) (on/off); Generic buttons 1 (65 labels) (on/off); Generic buttons 2 (65 labels) (on/off). |
| `Hide Unreplied chip` | Safe | Off | Safe: Hide the Unreplied filter chip |
| `Hide active music` | Safe | Off | Safe: Report no music playing to presence widgets |
| `Hide active presence` | Account Risk | Off | Account risk: Hide enter / exit chat presence |
| `Hide app icon` | Safe | Off | Safe: Lustx port: hides Snapchat from the launcher by replacing LAUNCHER categories with DEFAULT. |
| `Hide call buttons` | Safe | Off | Safe: Hide CallButtonsView and FriendActionButton action controls |
| `Hide extra Snapchat UI buttons` | Safe | Off | Safe: Hide live-location, voice-record, sticker and story action buttons |
| `Hide friends from chat feed` | Safe | Off | Safe: Hide chat rows matching your hidden-name list. Options: Hidden chat names (text). |
| `Hide premium upsells` | Safe | On | Safe: Hide Snapchat+ banners and sponsored labels |
| `Hide sponsored rows only` | Safe | Off | Safe: Sponsored chat rows without the master |
| `Hide streak restore` | Account Risk | On | Account risk: Hide expired streak restore prompts |
| `Hide upsell rows only` | Safe | Off | Safe: Upsell chat rows without the master |
| `Hold chat scroll position` | Safe | Off | Safe: Stop the message list forcing auto-scroll to newest |
| `Hollowify ports` | Account Risk | On | Account risk: Direct ports from hollowify/PurrfectSnap: Prevent forced logout (drops forced broadcasts in ForcedLogoutBroadcastReceiver.onReceive), Bypass message action restrictions (forces mIsSaveable/mIsReactable on built MessageMetadata), Unsaveable outgoing messages (flips mSavePolicy to PROHIBITED in ConversationManager.sendMessageWithContent), Hide streak restore (clears mExpiredStreak in StreakMetadata.<init>), Disable snap mode restrictions (nulls mSelfDestructSnapDurationMs in SnapModeInfo.<init>), Remove groups locked status (sets Conversation.mLockedState to UNLOCKED) and Unlimited snap view time (SNAP content mediaAttributes proto edit in MessageVault). Runtime switches: SnapTweaks -> Tools -> Hollowify ports. |
| `Hub progress bar` | Safe | On | Safe: Show active-count progress bar on hub |
| `Infinite story boost` | Safe | Off | Safe: Expire boost banners older than 24 hours |
| `Instant translation` | Safe | Off | Safe: Translate kept CHAT text on the fly via translate.googleapis.com before the bubble renders. Options: Target language: English / Türkçe / Español / Français / Deutsch / Italiano / Português / Русский / العربية / हिन्दी / Bahasa Indonesia / 日本語 / 한국어 / 中文 (简体). |
| `Keep deleted messages` | Safe | On | Safe: Log messages Snapchat marks deleted |
| `Keep screen awake` | Safe | Off | Safe: Keep display on while viewing snaps |
| `Link shortener` | Safe | Off | Safe: Shorten an HTTP(S) link with is.gd or TinyURL after an explicit confirmation prompt |
| `Location spoofer` | Account Risk | Off | Account risk: Non-root mock GPS location spoofer with the Snap Map right-rail button (Teleport, Routes, Schedules, Instant reset) and optional start coordinates/accuracy below. Options: Start latitude (text); Start longitude (text); GPS accuracy: 3 m / 5 m / 10 m / 25 m / 50 m. |
| `Log text messages only` | Safe | Off | Safe: Message vault ignores snaps and media |
| `Material You 3` | Safe | Off | Safe: Dynamic M3 palette from Android wallpaper colors |
| `Meo passcode bypass` | Account Risk | Off | Account risk: Accept any passcode in Meo chats |
| `Message indicators` | Safe | Off | Safe: Badge latest message flags (snap, quoted, bundle, poll, audio, note…) on chat rows |
| `Neutralize emoji skin tones` | Account Risk | Off | Account risk: Strip Fitzpatrick skin tone modifiers on send |
| `No friend score delay` | Safe | Off | Safe: Drop the friend score refresh throttle |
| `Normalize fancy text on send` | Account Risk | Off | Account risk: NFKC-normalize fullwidth and ligature text |
| `Old Bitmoji selfie` | Safe | On | Safe: Rewrite 3D Bitmoji render URLs to old 3D/2D selfie URLs. Options: Old Bitmoji selfie: Off / Old 3D (strip ua=1) / Old 2D (sdk.bitmoji.com panel). |
| `Panel animation` | Safe | On | Safe: Transition speed for the menu. Options: Panel animation: Off / Smooth / Snappy. |
| `Panel blur` | Safe | On | Safe: Blur behind the SnapTweaks panel |
| `Panel wallpaper` | Safe | On | Safe: Gradient backdrop behind the ChapChap panel; cards become slightly translucent. Options: Panel wallpaper: Off / Aurora / Midnight / Ember / Ocean / Sunset. |
| `Performance mode` | Safe | Off | Safe: Skip panel blur, slide animations and wallpaper; keep cards solid for maximum speed |
| `Pin conversations` | Safe | Off | Safe: Force pinned feeds and remember pin status for selected chats. Options: Pinned chats (text). |
| `Prevent forced keyboard` | Safe | Off | Safe: Block chat:showKeyboard auto-open requests |
| `Prevent forced logout` | Account Risk | On | Account risk: Ignore server forced-logout broadcasts |
| `Prevent message sending` | Safe | Off | Safe: Block outgoing messages from being sent |
| `Privacy controls` | Account Risk | On | Account risk: Ghost receipts, ghost typing, ghost capture and ghost presence: runtime switches (default off) that drop outgoing opened/read/viewed receipts, save/unsave/screenshot/screen-record/replay alerts, typing indicators, chat enter/exit presence signals and Android screenshot/screen-recording detection callbacks before Snapchat sends them. |
| `Profile picture downloader` | Safe | Off | Safe: Capture profile header with PixelCopy and save the top-left avatar to Pictures/SnapTweaks/ProfilePictures |
| `Quiet hours` | Safe | Off | Safe: Local quiet hours for ChapChap reminder notifications. Inside the window, reminder alerts are muted (important ones can still alert); Snapchat notifications and message delivery are unchanged. Configured defaults can be edited in-app. Options: Quiet start (HH:mm) (text); Quiet end (HH:mm) (text); Still notify important reminders (on/off). |
| `Raw data inspector` | Safe | On | Safe: Show redacted local state, manifest patch defaults and recent vault rows as copyable JSON |
| `Reduce motion` | Safe | Off | Safe: Skip panel slide and fade animations |
| `Refresh friend suggestions` | Safe | Off | Safe: Add cache-buster + larger limit to suggestion requests |
| `Remove Games tab` | Safe | Off | Safe: Shows the plain Camera icon and label in the center tab instead of Games. |
| `Remove Map tab` | Safe | Off | Safe: Always removes the Map tab (static variant; the SnapTweaks menu toggle is runtime). |
| `Remove Spotlight tab` | Safe | Off | Safe: Always removes the Spotlight tab (static variant; the SnapTweaks menu toggle is runtime). |
| `Remove Stories tab` | Safe | Off | Safe: Always removes the Stories tab (static variant; the SnapTweaks menu toggle is runtime). |
| `Remove ads` | Safe | On | Safe: Block Stories, Spotlight and chat ads |
| `Rename app label` | Safe | Off | Safe: Lustx port: sets a literal launcher name for Snapchat instead of the default app label. Options: App label (text). |
| `Reopen last screen` | Safe | Off | Safe: Panel reopens where you left it |
| `Restore deleted from log` | Safe | On | Safe: Rebuild deleted chat text from the local DB |
| `Restore deleted in chat` | Safe | On | Safe: Put originals back on deleted bubbles |
| `Resume fake location` | Safe | On | Safe: Restore mock GPS after restart or boot |
| `Reverse image search` | Safe | Off | Safe: Open an image URL in Google Lens, TinEye, SauceNAO or Yandex from Tools |
| `Save audio` | Safe | On | Safe: Auto-save audio |
| `Save photos` | Safe | On | Safe: Auto-save photos |
| `Save videos` | Safe | On | Safe: Auto-save videos |
| `Scheduled native sender` | Account Risk | Off | Account risk: Send chat messages or Camera Snaps on a background cadence through Android alarms: interval (every 6/12/24 h) or daily at a fixed time, with recipient/message/count/engine defaults below. Live delivery needs Snapchat's native sender to be ready. Options: Schedule mode: Interval (every N hours) / Daily at a fixed time; Interval hours: Every 6 hours / Every 12 hours / Every 24 hours; Daily run time: 00:00 / 06:00 / 08:00 / 09:00 / 12:00 / 18:00 / 21:00; Recipient chat names (text); Message text (text); Repeat count: 1 / 2 / 3 / 5 / 10; Delay between repeats: 2 seconds / 5 seconds / 10 seconds / 30 seconds; Send mode: Chat message / Camera Snap (streak); Camera Snap engine: In-app UI automation / Virtual display / Headless camera. |
| `Screen Shield` | Safe | Off | Safe: FLAG_SECURE blocks capture and recents |
| `Send override` | Account Risk | Off | Account risk: Apply emoji/text transforms to Snapchat's own outgoing chats |
| `Shortcode emojis on send` | Account Risk | Off | Account risk: Replace common emojis with :codes: on send |
| `Show disclaimer` | Safe | On | Safe: Shows a one-time warning when the app first opens: Snapchat has historically been unfriendly to modified apps, so only use accounts you do not care about. This patch doesn't work with cloned apps. |
| `Skip STATUS in log` | Safe | Off | Safe: Don't log STATUS system entries |
| `SnapTweaks Menu` | Safe | On | Safe: Adds the SnapTweaks glass control panel with runtime switches, appearance/SnapGlass settings, Fake Traveler, Ghost receipts, SnapVault browser, Auto-Snap scheduler hooks and web tools. Opens in-app from the gear injected next to Snapchat's header search icon (hollowify-style, no launcher icon, no floating overlay). |
| `SnapVault auto-save` | Safe | Off | Safe: Copy newly cached Snapchat photos, videos and audio into SnapVault (Pictures/Movies/SnapVault via MediaStore). Save photos/videos/audio and toasts remain separate switches. |
| `SnapVault auto-save hooks` | Safe | On | Safe: Enables SnapVault: watches Snapchat's cache for newly written photos/videos and copies them to Pictures/Movies â†’ SnapVault through MediaStore (toggle in SnapTweaks â†’ Home). |
| `SnapVault toasts` | Safe | On | Safe: Show saved-item toast notifications |
| `Snapchat app theme (internal)` | Safe | On | Safe: Writes Snapchat's own Appearance store; restart Snapchat to apply. Options: Snapchat app theme (internal): Off (Snapchat setting) / Light / Dark / Match system / Dark Blue / Dark Mint / Dark Pink / Dark Purple / Light Blue / Light Mint / Light Pink / Light Purple / Light Yellow. |
| `Snapchat system bars` | Safe | On | Safe: Theme status and navigation bar colors. Options: Snapchat system bars: Off / Black / Accent / Dark grey. |
| `Snapchat window background` | Safe | On | Safe: Theme color for Snapchat activity window surfaces. Options: Snapchat window background: Off / Black / Navy / Charcoal / Accent. |
| `Snapchat+ badge spoof` | Client-Only | Off | Client-only: Show a visual Snapchat+ badge on your profile |
| `Snapchat+ state spoof` | Account Risk | On | Account risk: Client-side Snapchat+ subscription state hook: forces the subscribed flag on PlusSubscriptionState (x7j0.<init>, the source of Valdi isSnapchatPlusObservable via eux0.q0/dx01.a) and on Valdi SubscriptionInfo records (nmg0.<init>) when the runtime switch is on. Local UI state only; server-gated Plus features stay server-side. Runtime switch: Auto & Score -> Snapchat+ state spoof. |
| `Snapchat+ state spoof (client)` | Account Risk | Off | Account risk: Force Valdi SubscriptionInfo isSubscribed=true and all tier flags |
| `Spoof Snapchat signature` | Safe | On | Safe: Required for login: reports Snapchat's original public certificate to in-process readers. |
| `Spoof install source` | Client-Only | Off | Client-only: Lustx port: spoofs which store installed Snapchat for PackageManager/InstallSourceInfo getters. Options: Install source: Google Play Store / Aurora Store / Samsung Galaxy Store / F-Droid / Amazon Appstore / Huawei AppGallery / Xiaomi GetApps / ADB / sideload. |
| `Spotlight comment usernames` | Safe | Off | Safe: Prepend commenter usernames on Spotlight comment rows via IdentityDelegate lookup |
| `Stealth mode indicator` | Safe | Off | Safe: Show a ghost badge on chats while stealth is on |
| `Streak expiry alert` | Safe | Off | Safe: Notify with exact hours left when a streak expires within 24 h |
| `Strip emojis from app text` | Safe | Off | Safe: Hide emoji characters in displayed Snapchat text |
| `Strip emojis on send` | Account Risk | Off | Account risk: Remove emojis from native sent messages |
| `Strip sensitive permissions` | Safe | Off | Safe: Lustx port: removes selected sensitive permissions from Snapchat's manifest (opt-in categories). Options: Location (on/off); Contacts & accounts (on/off); SMS & call log (on/off); Phone (on/off); Camera & microphone (on/off); Storage / media (on/off); Sensors & activity (on/off); Calendar (on/off); Nearby devices (on/off); Notifications (on/off). |
| `Theme` | Safe | On | Safe: Light, dark or AMOLED black. Options: Theme: Light / Dark / AMOLED. |
| `Toast on launch` | Safe | Off | Safe: Lustx port: shows a configurable Toast whenever Snapchat launches. Options: Toast message (text); Long duration (on/off). |
| `Toggle bounce` | Safe | On | Safe: Scale bounce when flipping a switch |
| `Tool descriptions` | Safe | On | Safe: Show one-line descriptions in Tools |
| `UI font` | Safe | On | Safe: Font family for the SnapTweaks menu. Options: UI font: Sans / Serif / Monospace / Condensed / Cursive. |
| `Unlimited snap view` | Account Risk | Off | Account risk: Remove built SNAP view timer |
| `Unlock Snapchat+ features` | Account Risk | Off | Account risk: Force every FeatureCatalog Boolean field true (client gate) |
| `Unlock group chats` | Account Risk | On | Account risk: Ignore locked state on groups |
| `Unsaveable outgoing` | Account Risk | Off | Account risk: Outgoing messages use SavePolicy PROHIBITED |
