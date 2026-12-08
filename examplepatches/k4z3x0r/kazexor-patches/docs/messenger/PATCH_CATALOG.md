# Messenger X0R — Complete Patch Catalog (`167` Modular Patches • Wave M & Studio v5)

> 🇻🇳 Xem bản hướng dẫn 100% Tiếng Việt tại [`HUONG_DAN_VI.md`](HUONG_DAN_VI.md).

Target: **Facebook Messenger (`com.facebook.orca`)** — Verified on `589.0.0.118.98` (`versionCode 347826165`, `minSdk 28`, `arm64-v8a`) with forward-compatible structural bytecode matching (`0` hardcoded `LX/*` class names, `0` hardcoded MobileConfig/FRSC IDs, forward-compatible with `588.1.0.66.98` and newer builds).

- **Total Modular Patches**: `163` (`126` Default-ON + `37` Opt-In — zero stubs; unviable log-only `ShowRemoveContactPatch` cleanly removed under Section 27 integrity rules)
- **Extension Module**: `extensions/messenger` (`extensions/messenger.mpe`, pure Java, 30 classes, `162` `MessengerPatchFeature` entries synced 1:1 with Kotlin `MessengerFeatureId`, AnimalSniffer API 26 clean, `0` root dependencies)
- **Messenger X0R Studio v5 Control Hub**: Bento & Liquid Glass `MessengerSettingsDialog` with reversible 1-tap Quick Profiles (`Ghost / 120Hz / Clean` + 1-tap `Undo` snapshot), live active-count pill, category drill-down & search explorer, TXT/JSON Message Log archive export, Biometric & PIN App Lock, URL Tracking Cleaner, and 100% pure Vietnamese / English (`-OdefaultLanguage=vi`) with `0.0%` idle CPU and `0` `WindowLeaked`.

---

## 1. Setup & Coexistence (`10` patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 1 | **Android Auto messages** | ON | Unlocks Android Auto messaging notifications and appends the invisible Mark-as-Read action required for car readout and reply (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| 2 | **Clone install** | Opt-In | Renames Messenger's package name, providers, permissions, shortcuts, and self-targeted intents so a second independent Messenger copy installs cleanly beside stock Messenger. [Opt-in] |
| 3 | **GmsCore support** | Opt-In | Redirects Google Play Services, C2DM push, and CredentialManager availability checks to microG / GmsCore so Messenger runs on de-Googled devices without Play Services. [Opt-in] |
| 4 | **Install beside Meta apps** | ON | Namespaces shared Meta signature permissions in AndroidManifest and DEX so patched Messenger installs cleanly beside Facebook and other Meta apps without breaking component security. |
| 5 | **Keep a renamed copy working** | ON | Fixes encrypted backup prefs, TAM attachment authority checks, and push dedup provider URIs so renamed/cloned Messenger copies run cleanly. [Always active when applied] |
| 6 | **Keep chat pop-ups** | ON | Prevents Messenger from demoting the chat notification channel importance to silent and automatically restores pop-ups unless lowered manually. [Toggle in Settings: Live] |
| 7 | **Open settings from logo & menu** | ON | Lets you long-press the top Chats wordmark or Menu header title to open the Messenger X0R Control Hub directly. [Toggle in Settings: Live] |
| 8 | **Restore screens on re-signed builds** | ON | Restores Meta self-signature trust and FBNS push checks on re-signed Messenger builds, and enables fallback launching for Threads and Instagram links. |
| 9 | **Skip passkey sign-in** | ON | Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval. [Toggle in Settings: Live] |
| 10 | **Spoof install source** | Opt-In | Reports Google Play Store (com.android.vending) as Messenger's installer package across PackageManager, InstallSourceInfo, and PackageInstaller checks. [Opt-in] |

## 2. Settings (`1` patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 11 | **Settings menu** | ON | Adds the bilingual (Vietnamese/English) 'Messenger X0R' control hub inside Messenger Settings, optional ⚙ X0R quick pill on Chats, launcher dynamic shortcut, and zaxor-messenger://settings deep link with live search, Master Pause, CrashGuard safe mode, Message Log viewer, and JSON backup/restore. |

## 3. Ads & Meta AI (`11` patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 12 | **Hide ad context banner** | ON | Hides click-to-message ad context banners inside business conversations. [Toggle in Settings: Restart] |
| 13 | **Hide AI sticker tools** | ON | Hides AI-generated sticker tabs and GenAI sticker suggestion rows in the sticker tray. [Toggle in Settings: Restart] |
| 14 | **Hide AI unread summaries** | ON | Hides Meta AI 'Summarize N unread messages' floating pills, unread divider summary links, and inbox summary pills. [Toggle in Settings: Live] |
| 15 | **Hide business suggested replies** | ON | Hides automatic business suggested reply chips inside chats. [Toggle in Settings: Restart] |
| 16 | **Hide business typing suggestions** | ON | Hides business suggest-as-you-type prompts in message composers. [Toggle in Settings: Restart] |
| 17 | **Hide chat promotions** | ON | Hides QuickPromotion banners inside open conversations. [Toggle in Settings: Restart] |
| 18 | **Hide event promotions** | ON | Hides Meta event promotion cards and upsell prompts. [Toggle in Settings: Restart] |
| 19 | **Hide growth & notes upsell prompts** | ON | Hides growth promotion cards and repetitive Notes NUX upsell bottom sheets. [Toggle in Settings: Restart] |
| 20 | **Hide inbox ads** | ON | Filters sponsored ad threads (AdContextData) directly out of the Messenger inbox list on Messenger 588/589+. [Toggle in Settings: Live] |
| 21 | **Hide inbox promotions** | ON | Hides QuickPromotion banners in your Messenger thread list. [Toggle in Settings: Restart] |
| 22 | **Remove Meta AI** | ON | Removes Meta AI surfaces (floating AI FAB, AI/MUSE bottom tabs, toolbar button, Create/Chat with AIs drawer items, and dynamic Meta AI MobileConfig flags). [Toggle in Settings: Live / Restart for tabs] |

## 4. Appearance & UX (`31` patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 23 | **Allow landscape** | ON | Unlocks landscape rotation across Messenger following your phone's auto-rotate setting while keeping calls and camera upright (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 24 | **AMOLED pure black theme** | Opt-In | Applies pure #000000 AMOLED backgrounds, status bar, and navigation bar in Dark Mode at the Activity window layer with zero hot-path Context.getColor CPU overhead. [Toggle in Settings: Live] |
| 25 | **Blur behind menus (Android 12+)** | ON | Adds native GPU backdrop blur behind long-press message/chat menus, popup sheets, and dialogs on Android 12+. [Toggle in Settings: Live] |
| 26 | **Custom & outlined tab icons** | Opt-In | Hooks TabBarPresenter.createRenderInfo so each bottom navigation tab can display custom PNG or outlined icons without touching any extra local registers. [Toggle in Settings: Restart] |
| 27 | **Custom app name** | Opt-In | Changes Messenger's launcher display label in AndroidManifest.xml. |
| 28 | **Custom home header** | ON | Replaces the Messenger wordmark at the top of the chat list with your own custom title and optional centering. [Toggle in Settings: Live] |
| 29 | **Custom launcher icon** | Opt-In | Restyles Messenger's adaptive launcher icon to minimal monochrome white-on-black or black-on-white at patch time (keeps Android 13 themed icon intact). [Toggle in Settings: Restart] |
| 30 | **Enable chat heads & split screen** | ON | Unlocks Chat Heads and Android 11+ Native Bubbles (with Bubble keyboard inset fix) and enables full Android multi-window split-screen support in AndroidManifest. [Toggle in Settings: Restart] |
| 31 | **Hide Stories tab** | ON | Removes the Stories tab from Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| 32 | **Hide tab badges** | ON | Hides red unread dots and badge counters on bottom navigation tabs and the top Facebook button. [Toggle in Settings: Restart] |
| 33 | **Hide tab bar while scrolling** | Opt-In | Enables Messenger's native scroll-away behavior so the bottom navigation bar smoothly hides as you scroll down your chat list (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 34 | **Hide tab labels** | ON | Removes text labels beneath bottom navigation icons while keeping accessibility descriptions intact. [Toggle in Settings: Restart] |
| 35 | **Invisible / dimmed buttons** | Opt-In | Dims or makes chosen toolbar and composer buttons visually transparent (0%-75%) while keeping their full tap areas responsive. [Toggle in Settings: Live] |
| 36 | **Keep screen awake** | Opt-In | Keeps the display awake (FLAG_KEEP_SCREEN_ON) while Messenger is active in the foreground. [Toggle in Settings: Live] |
| 37 | **Liquid glass floating tab bar** | Opt-In | Styles Messenger's bottom navigation bar as a floating translucent rounded capsule with adaptive dark/light contrast and automatic clean stock restoration. [Toggle in Settings: Live] |
| 38 | **Material You dynamic theme** | Opt-In | Re-tints Messenger's dark surfaces and Mig DarkColorScheme with your Android 12+ Material You Monet wallpaper palette (graceful tinted palette on API 26-30) with zero hot-path overhead. [Toggle in Settings: Live] |
| 39 | **Native floating tab bar** | Opt-In | Enables Messenger's built-in floating pill navigation bar and overlay container using structural M4TabNavigationFragment discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 40 | **Screen refresh rate** | ON | Requests your chosen display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows with zero extra DEX hooks. [Toggle in Settings: Live] |
| 41 | **See-through floating tab bar** | Opt-In | Applies configurable frosted translucency (30%-85%) to Messenger's floating tab bar fill, hairline border, and shadows while keeping active icons crisp. [Toggle in Settings: Live] |
| 42 | **Show Instants tab** | Opt-In | Adds the Quicksnap Instants camera tab into Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| 43 | **Show Menu tab** | ON | Restores the dedicated Menu tab in the bottom navigation bar using zero hardcoded MobileConfig IDs. [Toggle in Settings: Restart] |
| 44 | **Show People tab** | Opt-In | Adds the classic People contacts tab back into Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| 45 | **Show Settings tab** | Opt-In | Adds the dedicated Me/Settings tab into Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| 46 | **Slide chats in and out** | ON | Applies smooth iOS-style horizontal slide animations when opening and closing conversations without breaking chat heads or bubbles. [Toggle in Settings: Live] |
| 47 | **Smaller Stories & Notes row** | Opt-In | Scales down Messenger's horizontal Stories and Notes tray at the top of your inbox (75%-95%) with width-compensated padding so more conversations fit on screen. [Toggle in Settings: Live] |
| 48 | **Square profile pictures** | Opt-In | Reshapes Messenger profile pictures and story rings into crisp squares or rounded squares across Vito RoundingOptions, UserTile drawables, and Story rings. [Toggle in Settings: Restart] |
| 49 | **Swipe between bottom tabs** | ON | Wraps Messenger's main tab host so you can swipe left and right cleanly across bottom navigation tabs while respecting horizontal Stories carousels. [Toggle in Settings: Live] |
| 50 | **Thin story rings** | ON | Draws thinner colored story rings around profile pictures at your chosen thickness (and suppresses rings automatically when Stories tray is hidden). [Toggle in Settings: Live] |
| 51 | **Translucent blurred chat bars** | Opt-In | Applies frosted translucent top header and bottom composer backdrops inside conversations with GPU RenderEffect blur on Android 12+ (clean translucent tint on API 26-30). [Toggle in Settings: Live] |
| 52 | **Use system emoji** | ON | Renders emoji using your phone's native system emoji font instead of Meta's bundled emoji while keeping Messenger's Like thumb intact. [Toggle in Settings: Restart] |
| 53 | **Use system or custom font** | Opt-In | Replaces Meta's bundled Optimistic and Roboto typefaces across Messenger's layout, repository, Roboto loader, and composer EditText with your system or custom .ttf/.otf font. [Toggle in Settings: Restart] |

## 5. Conversations & UX (`24` patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 54 | **Auto reply to messages** | ON | Automatically replies to matching or all incoming messages via Messenger's notification RemoteInput (works in E2EE chats with anti-loop protection & cooldowns). [Toggle in Settings: Live] |
| 55 | **Bigger chat preview** | ON | Expands the long-press chat preview sheet to 65% of screen height with drag-to-scroll support. [Toggle in Settings: Live] |
| 56 | **Bold and italic text** | ON | Adds Bold and Italic Unicode formatting actions to the text selection menu inside Messenger's composer. [Toggle in Settings: Live] |
| 57 | **Customize message actions** | ON | Lets you hide unwanted entries from the message long-press action bar (Reply, Forward, Copy, Delete, Bump, Pin) with live filtering. [Toggle in Settings: Live] |
| 58 | **Disable disappearing messages swipe-up** | ON | Prevents accidental upward overscroll gestures inside a chat from toggling disappearing messages mode. [Toggle in Settings: Live] |
| 59 | **Hide chat menu items** | ON | Lets you hide chosen entries from the chat-list long-press context menu while keeping at least one row visible. [Toggle in Settings: Live] |
| 60 | **Hide profile menu items** | ON | Hides chosen entries from the in-chat sender-avatar popup menu using MenuItem.setVisible(false) so click indices stay aligned. [Toggle in Settings: Live] |
| 61 | **Hide Your story when sharing** | ON | Removes Messenger's Your Story target from Android's share sheet and the in-app Send-to list so you never post to Story by mistake. [Toggle in Settings: Live] |
| 62 | **Hold stories at the end** | Opt-In | Prevents stories from automatically advancing after the timer or video finishes so you can read at your own pace. [Toggle in Settings: Live] |
| 63 | **Jump to first message or date** | ON | Adds a floating Jump-to-Top & Date-Picker control inside conversations so you can page back to the very first message or any calendar date automatically. [Toggle in Settings: Live] |
| 64 | **Keep taps in chat preview** | ON | Prevents accidental taps on the long-press chat preview from opening the chat and sending Seen so you can safely scroll and interact inside the preview. [Toggle in Settings: Live] |
| 65 | **Open links externally** | ON | Opens clicked web links in your default external browser instead of Messenger's built-in in-app browser. [Toggle in Settings: Live] |
| 66 | **Pin more chats locally** | ON | Raises Messenger's pinned-conversation cap up to 20 chats locally and keeps overflow pinned chats ordered right below server pins (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| 67 | **Play sound in open chat** | Opt-In | Plays Messenger's in-app incoming message sound even when the conversation is already open on screen (respects ringer & app sound settings). [Toggle in Settings: Live] |
| 68 | **Preview chats on long press** | ON | Enables Messenger's long-press chat preview so you can peek at messages without marking them read (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 69 | **Quicksnap Select All recipients** | ON | Adds a 1-tap draggable ✓ Select All / Clear All pill (with automatic multi-page loading) to both Quicksnap Audience Picker and Audience List Editor so you can select all friends at once instead of tapping each person one by one. [Toggle in Settings: Live] |
| 70 | **Scheduled messages** | ON | Lets you queue scheduled messages (with exact or inexact AlarmManager fallback and reboot re-arming) and dispatch them through Messenger's native DirectReply pipeline. [Toggle in Settings: Live] |
| 71 | **Search saved messages offline** | ON | Adds an offline full-text SQLite message search screen running in an isolated ':zaxorsearch' process (zero POSIX lock interference) to search locally cached chat history. [Toggle in Settings: Live] |
| 72 | **Select all chats in multi-select** | ON | Adds Select All / Unselect All support inside Messenger's inbox multi-select bulk actions bar. [Toggle in Settings: Live] |
| 73 | **Show pinned messages bar** | ON | Shows a clickable pinned-messages banner directly below the top bar inside MSYS and E2EE conversations so you can jump straight to pinned messages. [Toggle in Settings: Live] |
| 74 | **Typing indicator in chat list** | ON | Shows 'typing...' directly over a conversation's last message in your inbox list without opening the chat (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 75 | **Unsend several messages** | ON | Populates the neutral 'Pick more' action in Messenger's Unsend dialog so you can select and unsend multiple own messages in one batch. [Toggle in Settings: Live] |
| 76 | **Write longer notes** | ON | Raises the 60-character limit in Messenger Notes up to 500 characters (configurable live in Messenger X0R: 60 / 120 / 250 / 500). [Toggle in Settings: Live] |
| 162 | **Export message log (TXT & JSON)** | ON | Adds 1-tap TXT and JSON archive export actions inside the local Message & Unsent Log modal (capped at 500 entries, zero storage permissions). [Toggle in Settings: Live] |

## 6. Inbox & Tab Declutter (`28` patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 77 | **Chat bar buttons in + menu** | ON | Consolidates extra composer bar buttons (camera, gallery, voice) cleanly into the '+' menu using structural flag discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 78 | **Hide Add friend button** | ON | Removes the Add Friend shortcut button from conversation title bars in both legacy and newer bar layouts. [Toggle in Settings: Live] |
| 79 | **Hide avatar stickers tab** | Opt-In | Hides the 3D Meta Avatar tab from the sticker keyboard. [Toggle in Settings: Restart] |
| 80 | **Hide Chat Moments** | ON | Hides the Chat Moments navigation folder from your Messenger sidebar and tabs. [Toggle in Settings: Restart] |
| 81 | **Hide chosen chats from list** | ON | Lets you hide selected conversations from the main inbox list and unhide them anytime inside the Messenger X0R Vault. [Toggle in Settings: Live] |
| 82 | **Hide Create story tile** | ON | Removes the Create story tile at the start of the stories and notes row (588/589 dynamic parameter discovery). [Toggle in Settings: Live] |
| 83 | **Hide Customize button** | Opt-In | Hides the Customize chat action button on conversation details screens. [Toggle in Settings: Restart] |
| 84 | **Hide Facebook buttons & shortcuts** | ON | Hides cross-app Facebook toolbar buttons, Marketplace/FB drawer shortcuts, profile links, and share-to-Facebook buttons. [Toggle in Settings: Restart] |
| 85 | **Hide Friend Requests** | ON | Hides inline Friend Request cards inside the main chat list. [Toggle in Settings: Restart] |
| 86 | **Hide games in calls** | ON | Removes in-call games from video call menus and sharing lists (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| 87 | **Hide inbox subtabs** | Opt-In | Hides the secondary inbox filter subtab bar (Chats / Channels / Unread). [Toggle in Settings: Restart] |
| 88 | **Hide Instants + button** | ON | Hides the floating Instants/Quicksnap + button on the right edge of your chat list and under chat heads. [Toggle in Settings: Live] |
| 89 | **Hide joined community chats** | ON | Keeps subscribed Facebook Community channels out of your main Chats inbox while leaving them accessible in Communities. [Toggle in Settings: Live] |
| 90 | **Hide Mark as read action** | Opt-In | Hides the Mark as read row from chat-list long-press menus. [Toggle in Settings: Restart] |
| 91 | **Hide new message button** | ON | Removes the Compose / New Message button from the top toolbar of the Chats screen. [Toggle in Settings: Live] |
| 92 | **Hide Notifications tab** | Opt-In | Hides the Notifications (Jewel) tab from the bottom navigation bar. [Toggle in Settings: Restart] |
| 93 | **Hide People tab** | Opt-In | Hides the People tab from the bottom navigation bar. [Toggle in Settings: Restart] |
| 94 | **Hide People You May Know** | ON | Hides People You May Know suggestion sections at the top and bottom of your inbox. [Toggle in Settings: Restart] |
| 95 | **Hide recent photo card** | ON | Stops the quick-send card above the message box that suggests sending your latest screenshot or photo. [Toggle in Settings: Live] |
| 96 | **Hide Recent Reels in Search** | ON | Removes recently viewed Reels rows from Messenger Search null-state results. [Toggle in Settings: Live] |
| 97 | **Hide Reels badge** | ON | Hides distracting Reels badges on chat rows and previews. [Toggle in Settings: Restart] |
| 98 | **Hide stories and notes tray** | Opt-In | Hides the horizontal Stories and Notes tray at the top of the Chats inbox. [Toggle in Settings: Restart] |
| 99 | **Hide strangers in Search** | ON | Removes non-contact strangers and More People suggestions from Messenger Search results. [Toggle in Settings: Live] |
| 100 | **Hide Suggested in Search** | ON | Removes null-state Suggested sections and People You May Know rows inside Messenger Search. [Toggle in Settings: Live] |
| 101 | **Hide View profile in empty chat** | ON | Hides the View profile action button on the empty conversation header. [Toggle in Settings: Live] |
| 102 | **Keep emoji search on emoji** | ON | Prevents typing in Messenger's emoji search box from jumping over to sticker search. [Toggle in Settings: Live] |
| 103 | **Keep the search bar** | ON | Keeps the full search bar at the top of your chat list instead of collapsing it into a toolbar icon (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 104 | **Restore old emoji drawer** | ON | Disables Meta's redesigned emoji drawer using structural flag discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |

## 7. Media & Picker (`20` patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 105 | **Change Photos picker package** | Opt-In | Redirects Messenger's media-tray Google Photos shortcut to a custom patched Photos package name (e.g., app.morphe.android.apps.photos). |
| 106 | **Custom new-message notification sound** | Opt-In | Replaces Messenger's packaged new-message, send, sent, or in-app raw audio resources (.ogg/.m4a/.mp3/.wav <= 1 MB) by SHA-256 hash at patch time. |
| 107 | **Fix Photos picker button not opening** | ON | Bypasses Meta's SecureContextHelper IntentScope filter on both xapp and legacy media pickers so tapping Photos/Gallery always launches cleanly. |
| 108 | **Fix videos in chat heads** | ON | Uses TextureView over SurfaceView for videos in chat heads and Groot players to prevent black or stuck video frames (null-safe). [Toggle in Settings: Live] |
| 109 | **Fix videos that won't send (xHE-AAC)** | ON | Transparently re-encodes xHE-AAC audio tracks to AAC-LC using Android MediaCodec so shared and picked videos always send cleanly. [Toggle in Settings: Live] |
| 110 | **Offer View once in every chat** | ON | Always offers the View once toggle inside the media gallery picker across all conversations including group chats. [Toggle in Settings: Live] |
| 111 | **Open your gallery app** | ON | Redirects Messenger's gallery button to your phone's native gallery app via a translucent helper Activity with full image and video MIME support. [Toggle in Settings: Live] |
| 112 | **Paste photo into composer** | ON | Routes photos pasted from your keyboard or clipboard into Messenger's editor instead of sending immediately so you can review or caption them. [Toggle in Settings: Live] |
| 113 | **Play video links in chat** | ON | Plays YouTube, TikTok, Instagram, and Facebook video links inside a clean floating in-chat embed dialog with automatic cookie and storage wipe on close. [Toggle in Settings: Live] |
| 114 | **Put gallery picks in chat** | ON | Forces Messenger's composer attachment preview tray enabled so photos and videos picked from your gallery land cleanly inside the chat input bar. [Toggle in Settings: Live] |
| 115 | **Put words above photo** | ON | Sends your typed composer caption ahead of attached photos and videos so your text message lands above the media bubble. [Toggle in Settings: Live] |
| 116 | **Save any story** | ON | Adds Messenger's native Save option to the More options menu on other people's photo and video stories (589 Redex-merged click dispatcher aware). [Toggle in Settings: Live] |
| 117 | **Save button for voice messages** | ON | Hooks Messenger's message More/context menu params so voice messages expose a direct non-root Save audio action into Music/Messenger. [Toggle in Settings: Live] |
| 118 | **Save Quicksnap & View Once media** | ON | Adds a draggable 💾 Save button to Quicksnap and View Once viewers (with optional Auto-Save for Quicksnap) and unlocks native Save/Forward actions on E2EE View Once photos and videos using 100% non-root Android MediaStore. [Toggle in Settings: Live] |
| 119 | **Save voice messages you play** | ON | Automatically saves each voice message you play to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated). [Toggle in Settings: Live] |
| 120 | **Send Instants from gallery** | ON | Hooks Quicksnap / Instants capture frame decoding (588 direct callback & 589 refactored pipeline) so you can pick and center-crop any EXIF-oriented gallery photo as an Instant. [Toggle in Settings: Live] |
| 121 | **Send photos at original quality** | ON | Preserves full-resolution JPEG photo uploads (up to 20 MB) by disabling native UIT downscaling and passing original JPEG bytes through DefaultMediaTranscoder. [Toggle in Settings: Live] |
| 122 | **Send videos without re-encoding** | ON | Keeps original video quality by bypassing bitrate-triggered re-encoding on uploads up to 25 MB in DefaultMediaTranscoder. [Toggle in Settings: Live] |
| 123 | **Use phone camera app** | ON | Routes Messenger's chat camera button to your device's native Camera app via a non-exported capture Activity and ContentProvider for crisp native HDR/night shots. [Toggle in Settings: Live] |
| 124 | **Use your own chat sounds** | Opt-In | Hooks Messenger's in-app sound player so you can pick your own send, sent, and in-app chat sounds at runtime without repatching. [Toggle in Settings: Live] |

## 8. Privacy & Ghost Mode (`32` patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 125 | **Allow screenshots & screen recording** | ON | Removes FLAG_SECURE restrictions on ephemeral, disappearing, View Once, and Quicksnap viewers so screenshots and screen recordings work freely. [Toggle in Settings: Live] |
| 126 | **Appear offline** | Opt-In | Hides your online presence across MSYS, DGW PresenceWriteRequest, and MQTT /set_client_settings while keeping other people's green active dots visible. [Toggle in Settings: Live] |
| 127 | **Ask before a call** | ON | Shows a localized confirmation dialog before starting an audio or video call so accidental taps never ring anyone. [Toggle in Settings: Live] |
| 128 | **Ask before messaging strangers** | ON | Holds the first Send tap in a 1-on-1 chat with someone you aren't friends with; tap Send again within 5 seconds to confirm. [Toggle in Settings: Live] |
| 129 | **Block Meta AI chats** | ON | Stops direct conversations with Meta AI and AI bots from opening via search, links, or the chat list. [Toggle in Settings: Live] |
| 130 | **Block screenshot & recording alerts** | ON | Blocks Messenger's screenshot and screen-recording detection observers, Android 14 ScreenCaptureCallback, Android 15 ScreenRecordingCallback, and ephemeral SCREENSHOT GraphQL alerts. [Toggle in Settings: Live] |
| 131 | **Hide call buttons** | ON | Removes audio and video call buttons from chat top bars, business bars, and the New Message screen so you cannot tap one by accident. [Toggle in Settings: Live] |
| 132 | **Hide delivery receipts** | Opt-In | Prevents Messenger from publishing /t_dr_batch delivery receipts after draining the batch safely (no queue pile-up). [Toggle in Settings: Live] |
| 133 | **Hide messages with chosen words** | ON | Masks messages containing your chosen keywords as [hidden] locally and suppresses their notifications without deleting anything. [Toggle in Settings: Live] |
| 134 | **Hide pictures on Blocked list** | ON | Hides profile pictures on the Blocked accounts list while keeping names and the Unblock button. [Toggle in Settings: Live] |
| 135 | **Hide read receipts** | ON | Prevents Messenger from sending 'Seen' read receipts in both standard and E2EE MSYS chats while preserving manual Mark as read and local unread clearing. [Toggle in Settings: Live] |
| 136 | **Hide typing indicator** | ON | Prevents others from seeing 'Typing...' in both regular and E2EE MSYS conversations. [Toggle in Settings: Live] |
| 137 | **Keep & replay Quicksnap & View Once** | ON | Blocks local and server mark-seen / expiration calls for Quicksnap (consumption repo + GraphQL FBQuicksnapMarkSeenMutation) and View Once media across Classic, GraphQL, and E2EE MSYS chats so snaps can be replayed indefinitely without notifying the sender. [Toggle in Settings: Live] |
| 138 | **Keep unsent messages** | ON | Intercepts ACTION_REVOKE_MESSAGE intents to prevent message removal and flags recalled message IDs in the Messenger X0R Message Log. [Toggle in Settings: Live] |
| 139 | **Live captions on calls** | ON | Pipes far-end call audio into Android 13+ on-device SpeechRecognizer to render live real-time captions during voice and video calls without root. [Toggle in Settings: Restart] |
| 140 | **Mark as read button in chat** | ON | Adds a floating blue checkmark button in chat: single-tap marks the conversation read locally (clearing bold text and badge counts without sending Seen), and long-press opens a confirmation dialog before sending a held remote Seen receipt while Hide read receipts is active. [Toggle in Settings: Live] |
| 141 | **Mark as read stays on this phone** | ON | Clears bold unread indicators and unread badge counts locally on your phone when tapping Mark as read without notifying the sender, persisting across restarts and resetting on new messages or Mark as unread. [Toggle in Settings: Live] |
| 142 | **Mark chats read locally when opened** | ON | Automatically marks conversations read locally on your phone (clearing bold text and badge counts via live inbox refresh and debounced badge recount) whenever a chat is opened, without sending Seen when Hide read receipts is active. [Toggle in Settings: Live] |
| 143 | **Message log** | ON | Captures incoming messages (including muted chats) locally inside app-private storage with searchable viewer & unsent badges inside Messenger X0R. [Toggle in Settings: Live] |
| 144 | **Notify for restricted chats** | ON | Delivers notifications for restricted contacts while keeping your active status and read receipts hidden from them. [Toggle in Settings: Live] |
| 145 | **Quiet incoming calls** | ON | Silences incoming call ringtones, vibration, and full-screen pop-ups while keeping Answer/Decline in the notification shade. [Toggle in Settings: Live] |
| 146 | **Quiet mode** | ON | Silences incoming message and call notifications during a timed break or nightly schedule while letting Special Contacts break through. [Toggle in Settings: Live] |
| 147 | **Record calls** | ON | Records both sides of voice and video calls via WebRTC Java audio threads into WAV files saved under Recordings/Messenger Calls with a floating Record/Stop pill. [Toggle in Settings: Restart] |
| 148 | **Secure chat & hide in Recents** | Opt-In | Applies FLAG_SECURE to Messenger activities to blank chat previews in Android Recents and block unauthorized screen capture. Conflict-aware with Allow screenshots. [Toggle in Settings: Live] |
| 149 | **Seen & deleted message markers** | ON | Draws subtle vector indicators beside incoming message bubbles whose Seen receipt is still held back (blue eye) or messages unsent by the sender (orange bubble) on 589 grouped Litho rows. [Toggle in Settings: Live] |
| 150 | **Show 40-character recovery code** | ON | Restores the 40-character recovery code row inside end-to-end encrypted Message Storage settings (resolved dynamically from FRSC strings). [Toggle in Settings: Live] |
| — | *(Removed — Section 27)* **Show Remove contact** | Removed | Unviable log-only stub removed during Wave E4 forensic audit (`164 → 163`) because Messenger `589` lacks a clean non-root menu backend for non-friend contact removal. |
| 152 | **Special contacts tracker** | ON | Passively tracks online/offline status and typing events for your chosen VIP contacts (0 extra network requests) and lets them break through Quiet Mode. [Toggle in Settings: Live] |
| 153 | **Stop nearby Wi-Fi & Bluetooth scans** | ON | Stops Messenger's background Wi-Fi, Bluetooth, and location scan timers and masks SSID/BSSID reads outside WebRTC calls. [Toggle in Settings: Live] |
| 154 | **View stories anonymously** | ON | Prevents Messenger from reporting Story views back to Meta servers. [Toggle in Settings: Live] |
| 163 | **Clean tracking URLs** | ON | Unwraps `l.facebook.com`/`l.messenger.com` link shims (strictly `http`/`https` only) and strips `fbclid`, `utm_*`, `igsh`, `si`, `mibextid`, and referral parameters directly at `MessengerBrowserLauncher` & `InstagramLinkLauncher` entry (conflict-free with Play Video Links & Open Links Externally). [Toggle in Settings: Live] |
| 164 | **Biometric & PIN app lock** | ON (runtime opt-in OFF) | Non-root API 29+ `BiometricPrompt` + device-PIN lock behind a fail-closed `FLAG_SECURE` `DecorView` shield on resume after backgrounding (immune to Master Pause, excluded from JSON backup/import). [Toggle in Settings: Live] |

## 9. Tracking & System (`7` patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 155 | **Spoof package version** | Opt-In | Raises android:versionCode in AndroidManifest.xml (default 2147483647) to stop Play Store auto-updates while preserving Messenger's real versionCode for its own internal self-reads (AppComponentManager/JobScheduler/ACRA). |
| 156 | **Stop ad attribution uploads** | ON | Stops LatStatusJob from reading Google Advertising ID and uploading attribution state to Meta. [Toggle in Settings: Live] |
| 157 | **Stop ad impression & click events** | ON | Stops inbox visibility impression events (inbox2_vr) and click-to-message ad entry reporting. [Toggle in Settings: Live] |
| 158 | **Stop analytics uploads** | ON | Stops Analytics2 upload services/receivers (releasing starter wakelocks cleanly), in-process upload starters, and native XAnalytics flush timers. [Toggle in Settings: Live] |
| 159 | **Stop attention dwell tracking** | ON | Stops Messenger from logging fine-grained attention dwell timestamps (fb_ads_fine_grained_dwell). [Toggle in Settings: Live] |
| 160 | **Stop Meta PhoneID sync** | ON | Stops cross-app Meta PhoneID package enumeration and ordered broadcasts between Meta apps. [Toggle in Settings: Live] |
| 161 | **Stop MQTT telemetry** | ON | Drops MQTT telemetry topics (/mqtt_health_stats, /fbns_exp_logging, /t_rtc_log) and switches health keepalives to plain pings. [Toggle in Settings: Live] |
