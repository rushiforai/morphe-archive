# Messenger X0R — Curated Flagship Patch Catalog (85 Verified Patches • v1.93.0)

> 🇻🇳 Xem bản hướng dẫn Tiếng Việt tại [`HUONG_DAN_VI.md`](HUONG_DAN_VI.md) · Xem kết quả kiểm thử thiết bị thật tại [`TEST_RESULTS.md`](TEST_RESULTS.md).

Target: **Facebook Messenger (`com.facebook.orca`)** — Live-verified `85/85` applied (`0` failed) on BOTH **`590.0.0.12.199`** (`20/20` DEX PASS, `shouldSuppressModularMarkRead` hooked) and **`589.0.0.118.98`** (`21/21` DEX PASS), plus physical Android 15 (`49d8c506`) ART `dex2oat` (`hard_errors=0`) + cold start + `MessengerSettingsActivity` Aurora Hub PASS.

- **Curated Flagship Scale:** `85` verified patches (`74` Default-ON + `11` Opt-In; `82` broken, silent zero-hook, duplicate, and low-value bloat patches pruned from `167 -> 85`).
- **Default GPU AGSL iOS 27.3 RC Liquid Glass Combo:** `liquid_glass_tab_bar`, `Translucent chat bars`, `Native floating tab bar`, and `See-through floating tab bar` are all enabled by default out of the box.
- **590 ModularSync Ghost Mode Fix:** Fixed Redex string-table drift in `HideReadReceiptsPatch.kt` so `MessengerPrivacyAndContactsHelpers.shouldSuppressModularMarkRead` hooks `MarkReadProcessor` cleanly on both `590` and `589`.
- **Extension Module:** `extensions/messenger` (`85` `MessengerPatchFeature` enums synced 1:1 with Kotlin `MessengerFeatureId`, AnimalSniffer API 26 clean, `0` root dependencies).

---

## 1. Ads & Meta AI (8 patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 1 | **Disable Audience Network** | ON | Disables Meta Audience Network ad SDK activities in Messenger's manifest so third-party ad activities cannot launch. |
| 2 | **Hide AI sticker tools** | ON | Hides AI-generated sticker tabs and GenAI sticker suggestion rows in the sticker tray. [Toggle in Settings: Restart] |
| 3 | **Hide AI unread summaries** | ON | Hides Meta AI 'Summarize N unread messages' floating pills, unread divider summary links, and inbox summary pills. [Toggle in Settings: Live] |
| 4 | **Hide chat promotions** | ON | Hides QuickPromotion banners inside open conversations. [Toggle in Settings: Restart] |
| 5 | **Hide growth & notes upsell prompts** | ON | Hides growth promotion cards and repetitive Notes NUX upsell bottom sheets. [Toggle in Settings: Restart] |
| 6 | **Hide inbox ads** | ON | Filters sponsored ad threads (AdContextData) directly out of the Messenger inbox list on Messenger 588/589+. [Toggle in Settings: Live] |
| 7 | **Hide inbox promotions** | ON | Hides QuickPromotion banners in your Messenger thread list. [Toggle in Settings: Restart] |
| 8 | **Remove Meta AI** | ON | Removes Meta AI surfaces (floating AI FAB, AI/MUSE bottom tabs, toolbar button, Create/Chat with AIs drawer items, and dynamic Meta AI MobileConfig flags). [Toggle in Settings: Live / Restart for tabs] |

## 2. Appearance & UX (18 patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 9 | **AMOLED pure black theme** | Opt-In | Applies pure #000000 AMOLED backgrounds, status bar, and navigation bar in Dark Mode at the Activity window layer with zero hot-path Context.getColor CPU overhead. [Toggle in Settings: Live] |
| 10 | **Blur behind menus (Android 12+)** | ON | Adds native GPU backdrop blur behind long-press message/chat menus, popup sheets, and dialogs on Android 12+. [Toggle in Settings: Live] |
| 11 | **Custom home header** | ON | Replaces the Messenger wordmark at the top of the chat list with your own custom title and optional centering. [Toggle in Settings: Live] |
| 12 | **Enable chat heads & split screen** | ON | Unlocks Chat Heads and Android 11+ Native Bubbles (with Bubble keyboard inset fix) and enables full Android multi-window split-screen support in AndroidManifest. [Toggle in Settings: Restart] |
| 13 | **Hide Stories tab** | ON | Removes the Stories tab from Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| 14 | **Hide tab badges** | ON | Hides badges on tabs, the Facebook button and the Vivo launcher icon. Keeps message notifications. [Toggle in Settings: Restart] |
| 15 | **Hide tab bar while scrolling** | Opt-In | Enables Messenger's native scroll-away behavior so the bottom navigation bar smoothly hides as you scroll down your chat list (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 16 | **Hide tab labels** | ON | Removes text labels beneath bottom navigation icons while keeping accessibility descriptions intact. [Toggle in Settings: Restart] |
| 17 | **Material You dynamic theme** | Opt-In | Re-tints Messenger's dark surfaces and Mig DarkColorScheme with your Android 12+ Material You Monet wallpaper palette (graceful tinted palette on API 26-30) with zero hot-path overhead. [Toggle in Settings: Live] |
| 18 | **Mini Chat rotation & detach guard** | ON | Clamps floating Chat Head / Mini Chat coordinates inside current screen bounds after portrait-landscape rotation or foldable resize, and automatically clears saved overlay state on window detach. [Toggle in Settings: Live] |
| 19 | **Native floating tab bar** | ON | Enables Messenger's built-in floating pill navigation bar and overlay container using structural M4TabNavigationFragment discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 20 | **Screen refresh rate** | ON | Requests your chosen display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows with zero extra DEX hooks. [Toggle in Settings: Live] |
| 21 | **See-through floating tab bar** | ON | Applies configurable frosted translucency (30%-85%) to Messenger's floating tab bar fill, hairline border, and shadows while keeping active icons crisp. [Toggle in Settings: Live] |
| 22 | **Slide chats in and out** | ON | Applies smooth iOS-style horizontal slide animations when opening and closing conversations without breaking chat heads or bubbles. [Toggle in Settings: Live] |
| 23 | **Swipe between bottom tabs** | ON | Wraps Messenger's main tab host so you can swipe left and right cleanly across bottom navigation tabs while respecting horizontal Stories carousels. [Toggle in Settings: Live] |
| 24 | **Translucent blurred chat bars** | ON | Upgrades the in-chat header and floating composer into live GPU-refractive iOS 27.3 RC Liquid Glass on Android 12+ with multi-layer specular frosted glass fallback on Android 8-11. [Toggle in Settings: Live] |
| 25 | **Use system emoji** | ON | Renders emoji using your phone's native system emoji font instead of Meta's bundled emoji while keeping Messenger's Like thumb intact. [Toggle in Settings: Restart] |
| 26 | **Use system or custom font** | Opt-In | Replaces Meta's bundled Optimistic and Roboto typefaces across Messenger's layout, repository, Roboto loader, and composer EditText with your system or custom .ttf/.otf font. [Toggle in Settings: Restart] |

## 3. Conversations & UX (11 patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 27 | **Bigger chat preview** | ON | Expands the long-press chat preview sheet to 65% of screen height with drag-to-scroll support. [Toggle in Settings: Live] |
| 28 | **Bold and italic text** | ON | Adds Bold and Italic Unicode formatting actions to the text selection menu inside Messenger's composer. [Toggle in Settings: Live] |
| 29 | **Disable disappearing messages swipe-up** | ON | Prevents accidental upward overscroll gestures inside a chat from toggling disappearing messages mode. [Toggle in Settings: Live] |
| 30 | **Export message log (TXT & JSON)** | ON | Adds 1-tap TXT and JSON archive export inside the local Message & Unsent Log modal with Android 13+ sensitive clipboard protection. [Toggle in Settings: Live] |
| 31 | **Keep taps in chat preview** | ON | Prevents accidental taps on the long-press chat preview from opening the chat and sending Seen so you can safely scroll and interact inside the preview. [Toggle in Settings: Live] |
| 32 | **Open links externally** | ON | Opens clicked web links in your default external browser instead of Messenger's built-in in-app browser. [Toggle in Settings: Live] |
| 33 | **Pin more chats locally** | ON | Raises Messenger's pinned-conversation cap up to 20 chats locally and keeps overflow pinned chats ordered right below server pins (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| 34 | **Preview chats on long press** | ON | Enables Messenger's long-press chat preview so you can peek at messages without marking them read (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 35 | **Typing indicator in chat list** | ON | Shows 'typing...' directly over a conversation's last message in your inbox list without opening the chat (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| 36 | **Unsend several messages** | ON | Populates the neutral 'Pick more' action in Messenger's Unsend dialog so you can select and unsend multiple own messages in one batch. [Toggle in Settings: Live] |
| 37 | **Write longer notes** | ON | Raises the 60-character limit in Messenger Notes up to 500 characters (configurable live in Messenger X0R: 60 / 120 / 250 / 500). [Toggle in Settings: Live] |

## 4. Inbox & Tab Declutter (10 patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 38 | **Hide chosen chats from list** | ON | Lets you hide selected conversations from the main inbox list and unhide them anytime inside the Messenger X0R Vault. [Toggle in Settings: Live] |
| 39 | **Hide Create story tile** | ON | Removes the Create story tile at the start of the stories and notes row (588/589 dynamic parameter discovery). [Toggle in Settings: Live] |
| 40 | **Hide Facebook buttons & shortcuts** | ON | Hides cross-app Facebook toolbar buttons, Marketplace/FB drawer shortcuts, profile links, and share-to-Facebook buttons. [Toggle in Settings: Restart] |
| 41 | **Hide Friend Requests** | ON | Hides inline Friend Request cards inside the main chat list. [Toggle in Settings: Restart] |
| 42 | **Hide Instants + button** | ON | Hides the floating Instants/Quicksnap + button on the right edge of your chat list and under chat heads. [Toggle in Settings: Live] |
| 43 | **Hide People You May Know** | ON | Hides People You May Know suggestion sections at the top and bottom of your inbox. [Toggle in Settings: Restart] |
| 44 | **Hide stories and notes tray** | Opt-In | Hides the horizontal Stories and Notes tray at the top of the Chats inbox. [Toggle in Settings: Restart] |
| 45 | **Hide strangers in Search** | ON | Removes non-contact strangers and More People suggestions from Messenger Search results. [Toggle in Settings: Live] |
| 46 | **Hide Suggested in Search** | ON | Removes null-state Suggested sections and People You May Know rows inside Messenger Search. [Toggle in Settings: Live] |
| 47 | **Keep the search bar** | ON | Keeps the full search bar at the top of your chat list instead of collapsing it into a toolbar icon (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |

## 5. Media & Picker (8 patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 48 | **Fix Photos picker button not opening** | ON | Bypasses Meta's SecureContextHelper IntentScope filter on both xapp and legacy media pickers so tapping Photos/Gallery always launches cleanly. |
| 49 | **Fix videos in chat heads** | ON | Uses TextureView over SurfaceView for videos in chat heads and Groot players to prevent black or stuck video frames (null-safe). [Toggle in Settings: Live] |
| 50 | **Fix videos that won't send (xHE-AAC)** | ON | Transparently re-encodes xHE-AAC audio tracks to AAC-LC using Android MediaCodec so shared and picked videos always send cleanly. [Toggle in Settings: Live] |
| 51 | **Save any story** | ON | Adds Messenger's native Save option to the More options menu on other people's photo and video stories (589 Redex-merged click dispatcher aware). [Toggle in Settings: Live] |
| 52 | **Save button for voice messages** | ON | Hooks Messenger's message More/context menu params so voice messages expose a direct non-root Save audio action into Music/Messenger. [Toggle in Settings: Live] |
| 53 | **Save voice messages you play** | ON | Automatically saves each voice message you play to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated). [Toggle in Settings: Live] |
| 54 | **Send photos at original quality** | ON | Preserves full-resolution JPEG photo uploads (up to 20 MB) by disabling native UIT downscaling and passing original JPEG bytes through DefaultMediaTranscoder. [Toggle in Settings: Live] |
| 55 | **Send videos without re-encoding** | ON | Keeps original video quality by bypassing bitrate-triggered re-encoding on uploads up to 25 MB in DefaultMediaTranscoder. [Toggle in Settings: Live] |

## 6. Privacy & Ghost Mode (18 patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 56 | **Appear offline** | Opt-In | Hides your online presence across MSYS, DGW PresenceWriteRequest, and MQTT /set_client_settings while keeping other people's green active dots visible. [Toggle in Settings: Live] |
| 57 | **Ask before a call** | ON | Shows a localized confirmation dialog before starting an audio or video call so accidental taps never ring anyone. [Toggle in Settings: Live] |
| 58 | **Biometric & PIN app lock** | ON | Adds an opt-in non-root BiometricPrompt & device-PIN lock with a fail-closed FLAG_SECURE shield that automatically re-locks after backgrounding (immune to Master Pause). [Toggle in Settings: Live] |
| 59 | **Block Meta AI chats** | ON | Stops direct conversations with Meta AI and AI bots from opening via search, links, or the chat list. [Toggle in Settings: Live] |
| 60 | **Clean tracking URLs** | ON | Unwraps l.facebook.com / l.messenger.com link shims and strips fbclid, utm_*, igsh, si, and referral tracking parameters before opening clicked links. [Toggle in Settings: Live] |
| 61 | **Hide delivery receipts** | Opt-In | Prevents Messenger from publishing /t_dr_batch delivery receipts after draining the batch safely (no queue pile-up). [Toggle in Settings: Live] |
| 62 | **Hide read receipts** | ON | Prevents Messenger from sending 'Seen' read receipts in both standard and E2EE MSYS chats while preserving manual Mark as read and local unread clearing. [Toggle in Settings: Live] |
| 63 | **Hide typing indicator** | ON | Prevents others from seeing 'Typing...' in both regular and E2EE MSYS conversations. [Toggle in Settings: Live] |
| 64 | **Keep unsent messages** | ON | Intercepts ACTION_REVOKE_MESSAGE intents to prevent message removal and flags recalled message IDs in the Messenger X0R Message Log. [Toggle in Settings: Live] |
| 65 | **Mark as read button in chat** | ON | Adds a floating blue checkmark button in chat: tap to mark the conversation read locally without sending Seen, or long-press to confirm sending a remote Seen receipt while Hide read receipts is active. [Toggle in Settings: Live] |
| 66 | **Mark as read stays on this phone** | ON | Clears bold unread indicators and unread badge counts locally on your phone when tapping Mark as read without notifying the sender, persisting across restarts and resetting on new messages or Mark as unread. [Toggle in Settings: Live] |
| 67 | **Mark chats read locally when opened** | ON | Marks conversations read locally on your phone (clearing bold text and badge counts) whenever Hide read receipts holds back Seen on chat open. [Toggle in Settings: Live] |
| 68 | **Message log** | ON | Captures incoming messages (including muted chats) locally inside app-private storage with searchable viewer & unsent badges inside Messenger X0R. [Toggle in Settings: Live] |
| 69 | **Record calls** | ON | Records both sides of voice and video calls via WebRTC Java audio threads into WAV files saved under Recordings/Messenger Calls with a floating Record/Stop pill. [Toggle in Settings: Restart] |
| 70 | **Secure chat & hide in Recents** | Opt-In | Applies FLAG_SECURE to Messenger activities to blank chat previews in Android Recents and block unauthorized screen capture. Conflict-aware with Allow screenshots. [Toggle in Settings: Live] |
| 71 | **Show 40-character recovery code** | ON | Restores the 40-character recovery code row inside end-to-end encrypted Message Storage settings (resolved dynamically from FRSC strings). [Toggle in Settings: Live] |
| 72 | **Strip photo GPS & EXIF before send** | Opt-In | Losslessly strips GPS coordinates, camera make/model, serial number, timestamps, IPTC, and XMP metadata from JPEG photos before sending while preserving image pixels and orientation. [Toggle in Settings: Live] |
| 73 | **View stories anonymously** | ON | Prevents Messenger from reporting Story views back to Meta servers. [Toggle in Settings: Live] |

## 7. Settings (1 patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 74 | **Settings menu** | ON | Adds the bilingual (Vietnamese/English) 'Messenger X0R' control hub inside Messenger Settings, optional ⚙ X0R quick pill on Chats, launcher dynamic shortcut, and zaxor-messenger://settings deep link with live search, Master Pause, CrashGuard safe mode, Message Log viewer, and JSON backup/restore. |

## 8. Setup & Coexistence (7 patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 75 | **Clone install** | Opt-In | Renames Messenger's package name, providers, permissions, shortcuts, and self-targeted intents so a second independent Messenger copy installs cleanly beside stock Messenger. [Opt-in] |
| 76 | **Install beside Meta apps** | ON | Namespaces shared Meta signature permissions in AndroidManifest and DEX so patched Messenger installs cleanly beside Facebook and other Meta apps without breaking component security. |
| 77 | **Keep a renamed copy working** | ON | Fixes encrypted backup prefs, TAM attachment authority checks, and push dedup provider URIs so renamed/cloned Messenger copies run cleanly. [Always active when applied] |
| 78 | **Keep chat pop-ups** | ON | Prevents Messenger from demoting the chat notification channel importance to silent and automatically restores pop-ups unless lowered manually. [Toggle in Settings: Live] |
| 79 | **Open settings from logo & menu** | ON | Lets you long-press the top Chats wordmark or Menu header title to open the Messenger X0R Control Hub directly. [Toggle in Settings: Live] |
| 80 | **Restore screens on re-signed builds** | ON | Restores Meta self-signature trust and FBNS push checks on re-signed Messenger builds, and enables fallback launching for Threads and Instagram links. |
| 81 | **Skip passkey sign-in** | ON | Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval. [Toggle in Settings: Live] |

## 9. Tracking & System (4 patches)

| # | Patch Name | Default | Description & Mechanism |
| :--- | :--- | :---: | :--- |
| 82 | **Spoof package version** | Opt-In | Raises android:versionCode in AndroidManifest.xml (default 2147483647) to stop Play Store auto-updates while preserving Messenger's real versionCode for its own internal self-reads (AppComponentManager/JobScheduler/ACRA). |
| 83 | **Stop analytics uploads** | ON | Stops Analytics2 upload services/receivers (releasing starter wakelocks cleanly), in-process upload starters, and native XAnalytics flush timers. [Toggle in Settings: Live] |
| 84 | **Stop Meta PhoneID sync** | ON | Stops cross-app Meta PhoneID package enumeration and ordered broadcasts between Meta apps. [Toggle in Settings: Live] |
| 85 | **Stop MQTT telemetry** | ON | Drops MQTT telemetry topics (/mqtt_health_stats, /fbns_exp_logging, /t_rtc_log) and switches health keepalives to plain pings. [Toggle in Settings: Live] |
