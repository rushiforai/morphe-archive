# KAZEXOR OMEGA — MA TRẬN XÁC MINH CHỨC NĂNG TRUNG THỰC (`PATCH_FUNCTIONAL_VERIFICATION_MATRIX`)

- **Thời điểm kiểm toán (UTC):** `2026-12-15T21:04:27Z`
- **Tuyên bố trung thực bắt buộc:**
  - **KHÔNG** coi việc cài đặt APK, vượt ART `dex2oat -m verify`, khởi chạy ứng dụng hay mở Aurora Hub là bằng chứng cho thấy từng công tắc trong 911 bản vá đều đã được bấm thử thành công trên máy thật.
  - Số bản vá đã có **Unit/Robolectric Test + ART + Launch/Hub PASS** (nhưng chưa bấm thử riêng lẻ trên tài khoản thật): **`230`**.
  - Số bản vá đã có **Biên dịch + Morphe `--validate` + ART + Launch/Hub PASS** (chưa kiểm thử chức năng riêng lẻ trên máy thật): **`527`**.
  - Số bản vá **CHỈ CÓ CÔNG TẮC CÀI ĐẶT (`SETTINGS_ONLY_NO_RUNTIME_EFFECT`)**: **`154`**.
  - Số bản vá đã được **bấm thử chức năng riêng lẻ từng nút trên máy thật trong phiên đăng nhập**: **`0 / 911`** (chỉ kiểm chứng mức ứng dụng: cài đặt, ART `dex2oat`, khởi chạy, mở Aurora Hub, phục hồi sau `force-stop`, logcat 0 Crash/0 ANR và benchmark hiệu năng).

## Tổng Hợp Theo 19 Ứng Dụng

| # | Ứng Dụng | Tổng | Can Thiệp Thực | Studio Hub | Chỉ Công Tắc (`SETTINGS_ONLY`) | Unit Test + ART/Hub | Chỉ ART/Hub (Chưa Test Riêng) | Test Chức Năng Riêng Trên Máy Thật |
|---:|---|---:|---:|---:|---:|---:|---:|---:|
| 1 | **Booking** | 8 | 8 | 0 | 0 | 1 | 7 | 0 |
| 2 | **CapCut** | 6 | 6 | 0 | 0 | 6 | 0 | 0 |
| 3 | **Duolingo** | 8 | 8 | 0 | 0 | 3 | 5 | 0 |
| 4 | **Facebook** | 10 | 10 | 0 | 0 | 10 | 0 | 0 |
| 5 | **Facebook Lite** | 50 | 49 | 0 | 1 | 5 | 44 | 0 |
| 6 | **Instagram** | 250 | 111 | 3 | 136 | 20 | 94 | 0 |
| 7 | **Locket Widget** | 100 | 90 | 0 | 10 | 40 | 50 | 0 |
| 8 | **Google Maps** | 50 | 50 | 0 | 0 | 0 | 50 | 0 |
| 9 | **Messenger** | 200 | 177 | 18 | 5 | 48 | 147 | 0 |
| 10 | **Netflix** | 50 | 50 | 0 | 0 | 37 | 13 | 0 |
| 11 | **Google Photos** | 35 | 34 | 0 | 1 | 22 | 12 | 0 |
| 12 | **Reddit** | 8 | 8 | 0 | 0 | 8 | 0 | 0 |
| 13 | **SoundCloud** | 8 | 8 | 0 | 0 | 3 | 5 | 0 |
| 14 | **Spotify** | 49 | 48 | 0 | 1 | 8 | 40 | 0 |
| 15 | **Threads** | 8 | 8 | 0 | 0 | 8 | 0 | 0 |
| 16 | **Tinder** | 8 | 8 | 0 | 0 | 8 | 0 | 0 |
| 17 | **1.1.1.1 WARP** | 5 | 5 | 0 | 0 | 2 | 3 | 0 |
| 18 | **Waze** | 8 | 8 | 0 | 0 | 1 | 7 | 0 |
| 19 | **Zalo** | 50 | 50 | 0 | 0 | 0 | 50 | 0 |

## Danh Sách Đầy Đủ 154 Bản Vá `SETTINGS_ONLY_CONTROL` (Không Có Bộ Tiêu Thụ Runtime)

| # | Ứng Dụng | Tên Bản Vá | Tệp Kotlin | Cờ Feature Chưa Có Consumer Runtime |
|---:|---|---|---|---|
| 1 | **Locket Widget** | `Bilingual Caption Instant Translator` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `CAPTION_BILINGUAL_TRANSLATOR` |
| 2 | **Messenger** | `Business & AI chat clutter surgeon` | `patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/MessengerWaveJPatches.kt` | `X0R_HIDE_AVATAR_STICKERS`, `X0R_HIDE_BUSINESS_REPLY_SUGGESTIONS`, `X0R_HIDE_BUSINESS_TYPING_SUGGESTIONS` |
| 3 | **Locket Widget** | `Close-Friends Inner Circle Feed Filter` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `CLOSE_FRIENDS_FEED_FILTER` |
| 4 | **Locket Widget** | `Custom Friend Nickname Alias Display` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `FRIEND_NICKNAME_ALIASES` |
| 5 | **Messenger** | `Declutter Friend Request prompts` | `patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/HidePymkPatch.kt` | `HIDE_FRIEND_REQUESTS` |
| 6 | **Facebook Lite** | `Facebook Lite Cold-Start Developer Lab` | `patches/src/main/kotlin/app/zaxor/patches/fblite/feed/FbLiteFeedAndAppearancePatches.kt` | `COLDSTART_DEV_LAB` |
| 7 | **Locket Widget** | `Friend Birthday Countdown Ribbon` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `BIRTHDAY_COUNTDOWN_RIBBON` |
| 8 | **Locket Widget** | `History Calendar Instant Date Jumper` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `HISTORY_INSTANT_DATE_JUMPER` |
| 9 | **Google Photos** | `Immich & WebDAV local NAS backup bridge` | `patches/src/main/kotlin/app/zaxor/patches/photos/feed/PhotosWave26SignatureApexPatches.kt` | `IMMICH_WEBDAV_NAS_BRIDGE` |
| 10 | **Instagram** | `Instagram Allow Screen Sleep When Paused` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `SLEEP_SCREEN_WHEN_PAUSED` |
| 11 | **Instagram** | `Instagram Auto-Expand Long Captions` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `AUTO_EXPAND_LONG_CAPTIONS` |
| 12 | **Instagram** | `Instagram Auto-Scroll Home Feed` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `AUTOSCROLL_HOME_FEED` |
| 13 | **Instagram** | `Instagram Auto-Scroll Photo Carousels` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `AUTOSCROLL_PHOTO_CAROUSELS` |
| 14 | **Instagram** | `Instagram Auto-Scroll Reels Feed` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `AUTOSCROLL_REELS_FEED` |
| 15 | **Instagram** | `Instagram Back Closes Comment Media` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `BACK_CLOSES_COMMENT_MEDIA` |
| 16 | **Instagram** | `Instagram Background Audio & Clean Live PiP` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave3MediaAndPlaybackPatches.kt` | `BACKGROUND_AUDIO_LIVE_PIP` |
| 17 | **Instagram** | `Instagram Bio, Comment Copy & Inline Translator` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramPowerSuitePatches.kt` | `COPY_TRANSLATE_STUDIO` |
| 18 | **Instagram** | `Instagram Block Vanish Mode Swipe-Up` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `BLOCK_VANISH_MODE_SWIPE` |
| 19 | **Instagram** | `Instagram Boost DM Voice Playback Speed` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `BOOST_DM_VOICE_SPEED` |
| 20 | **Instagram** | `Instagram Carousel Navigation Arrows & Quick Save` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave4FeedAndProfilePatches.kt` | `CAROUSEL_ARROWS_QUICK_SAVE` |
| 21 | **Instagram** | `Instagram Center Contact Names in Chats` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `CENTER_CHAT_HEADER_NAMES` |
| 22 | **Instagram** | `Instagram Chat Bubbles & Composer Customizer` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramWave4ChatAndCallPatches.kt` | `CHAT_BUBBLES_COMPOSER_UI` |
| 23 | **Instagram** | `Instagram Close-Friends Post Guard & Smart Quiet Alerts` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave3FeedAndUiApexPatches.kt` | `CLOSE_FRIENDS_GUARD_QUIET_ALERTS` |
| 24 | **Instagram** | `Instagram Comment Search, Auto-Expand & Quiet Keyboard` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave4FeedAndProfilePatches.kt` | `COMMENT_SEARCH_EXPAND_QUIET` |
| 25 | **Instagram** | `Instagram Compact Active Now Strip` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `COMPACT_ACTIVE_NOW_STRIP` |
| 26 | **Instagram** | `Instagram Confirm Before Pull-to-Refresh` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `CONFIRM_PULL_TO_REFRESH` |
| 27 | **Instagram** | `Instagram Control Mini Reel Above Comments` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `CONTROL_MINI_REEL_COMMENTS` |
| 28 | **Instagram** | `Instagram Copy Direct Links From Chat Buttons` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `COPY_LINKS_FROM_CHAT_BUTTONS` |
| 29 | **Instagram** | `Instagram Copy Reels Closed Captions` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `COPY_REELS_CLOSED_CAPTIONS` |
| 30 | **Instagram** | `Instagram Custom Font Scale & Typography Studio` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAppearancePatches.kt` | `CUSTOM_FONT_SCALE` |
| 31 | **Instagram** | `Instagram Custom Typeface & Apple Emoji Pack` | `patches/src/main/kotlin/app/zaxor/patches/instagram/setup/InstagramWave4SystemAndApkPatches.kt` | `CUSTOM_FONT_APPLE_EMOJI` |
| 32 | **Instagram** | `Instagram DM Message Bookmark Vault` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `DM_MESSAGE_BOOKMARK_VAULT` |
| 33 | **Instagram** | `Instagram DM Phishing Link Warning Guard` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `DM_PHISHING_LINK_GUARD` |
| 34 | **Instagram** | `Instagram DM Scroll Anchor & Media Swipe Gallery` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramWave4ChatAndCallPatches.kt` | `DM_SCROLL_ANCHOR_GALLERY` |
| 35 | **Instagram** | `Instagram DM Voice Note Speed & Media Saver` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramWave3PrivacyAndDmPatches.kt` | `DM_VOICE_AND_MEDIA_SAVER` |
| 36 | **Instagram** | `Instagram Disable Automatic Video Looping` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `DISABLE_VIDEO_LOOPING` |
| 37 | **Instagram** | `Instagram Disable Feed Video Autoplay` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `DISABLE_FEED_VIDEO_AUTOPLAY` |
| 38 | **Instagram** | `Instagram Disable Horizontal Tab Swiping` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `DISABLE_TAB_SWIPING` |
| 39 | **Instagram** | `Instagram Display Profile Posts as List` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `DISPLAY_PROFILE_AS_LIST` |
| 40 | **Instagram** | `Instagram Exact Timestamps & Hidden Likes Revealer` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave3FeedAndUiApexPatches.kt` | `EXACT_TIMESTAMPS_HIDDEN_LIKES` |
| 41 | **Instagram** | `Instagram Export Saved Posts to Markdown` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `EXPORT_SAVED_POSTS_MD` |
| 42 | **Instagram** | `Instagram External Media Downloader Handoff` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `EXTERNAL_DOWNLOADER_HANDOFF` |
| 43 | **Instagram** | `Instagram Extract Reels Audio to M4A` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `EXTRACT_REELS_AUDIO_M4A` |
| 44 | **Instagram** | `Instagram Feed Video Scrub Seekbar` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `FEED_VIDEO_SCRUB_SEEKBAR` |
| 45 | **Instagram** | `Instagram Filter Reels by Caption Keywords` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `FILTER_REELS_CAPTION_KEYWORDS` |
| 46 | **Instagram** | `Instagram Filter Spam & Bot Comments` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `FILTER_SPAM_BOT_COMMENTS` |
| 47 | **Instagram** | `Instagram Following-First & Custom Startup Tab` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave3FeedAndUiApexPatches.kt` | `FOLLOWING_FIRST_STARTUP_TAB` |
| 48 | **Instagram** | `Instagram Force Grouped Android Notifications` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `FORCE_GROUPED_NOTIFICATIONS` |
| 49 | **Instagram** | `Instagram Full-Screen Profile Avatar Viewer` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `FULLSCREEN_AVATAR_VIEWER` |
| 50 | **Instagram** | `Instagram Hardware AV1 & HEVC Reels Decode` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramPowerWave2Patches.kt` | `HARDWARE_AV1_DECODE` |
| 51 | **Instagram** | `Instagram Hide AI-Labeled Reels` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `HIDE_AI_LABELED_REELS` |
| 52 | **Instagram** | `Instagram Hide Already-Watched Reels` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `HIDE_ALREADY_WATCHED_REELS` |
| 53 | **Instagram** | `Instagram Hide Audio Icon on Posts` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_POST_AUDIO_ICON` |
| 54 | **Instagram** | `Instagram Hide Comment GIFs & Emoji Row` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_COMMENT_GIFS_EMOJI_ROW` |
| 55 | **Instagram** | `Instagram Hide Community Standards Banner` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `HIDE_COMMUNITY_STANDARDS_BANNER` |
| 56 | **Instagram** | `Instagram Hide Explore Media Grid` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_EXPLORE_MEDIA_GRID` |
| 57 | **Instagram** | `Instagram Hide Floating Activity Bubbles` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_ACTIVITY_BUBBLES` |
| 58 | **Instagram** | `Instagram Hide Group Button on Sharesheet` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_SHARESHEET_GROUP_BTN` |
| 59 | **Instagram** | `Instagram Hide Hidden DM Requests` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_HIDDEN_DM_REQUESTS` |
| 60 | **Instagram** | `Instagram Hide Home Feed Posts` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_HOME_FEED_POSTS` |
| 61 | **Instagram** | `Instagram Hide Live Broadcasts in Reels` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `HIDE_LIVES_IN_REELS` |
| 62 | **Instagram** | `Instagram Hide Low-View Reels` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `HIDE_LOW_VIEW_REELS` |
| 63 | **Instagram** | `Instagram Hide Made-With-Edits Badges` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `HIDE_MADE_WITH_EDITS_BADGE` |
| 64 | **Instagram** | `Instagram Hide New Message Suggestions` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_NEW_MSG_SUGGESTIONS` |
| 65 | **Instagram** | `Instagram Hide Paid Partnership Reels` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `HIDE_PAID_PARTNERSHIP_REELS` |
| 66 | **Instagram** | `Instagram Hide Post Captions Overlay` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_POST_CAPTIONS_OVERLAY` |
| 67 | **Instagram** | `Instagram Hide Post Comments Section` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_POST_COMMENTS_SECTION` |
| 68 | **Instagram** | `Instagram Hide Profile Banners & Tabs` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_PROFILE_BANNERS_TABS` |
| 69 | **Instagram** | `Instagram Hide Push Notification Prompts` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `HIDE_NOTIFICATION_PROMPTS` |
| 70 | **Instagram** | `Instagram Hide Reels 2x Speed Popup` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_REELS_2X_POPUP` |
| 71 | **Instagram** | `Instagram Hide Subtitle Line Under Names` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `HIDE_SUBTITLE_UNDER_NAMES` |
| 72 | **Instagram** | `Instagram High-Res Media Upload Enabler` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramPowerWave2Patches.kt` | `HIGH_RES_UPLOAD_BOOST` |
| 73 | **Instagram** | `Instagram Highest-Resolution Photo Loader` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `HIGHEST_RES_PHOTO_LOADER` |
| 74 | **Instagram** | `Instagram Inbox-Only Lock & Hidden Threads Vault` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramWave3PrivacyAndDmPatches.kt` | `INBOX_LOCK_HIDDEN_THREADS` |
| 75 | **Instagram** | `Instagram Inline Comment Keyword Search` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `INLINE_COMMENT_SEARCH` |
| 76 | **Instagram** | `Instagram Instants Gallery Saver & Uploader` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave4FeedAndProfilePatches.kt` | `INSTANTS_GALLERY_SAVER_UPLOADER` |
| 77 | **Instagram** | `Instagram Jump Profile Grid to Date` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `JUMP_PROFILE_GRID_TO_DATE` |
| 78 | **Instagram** | `Instagram Keep HDR on Photo Uploads` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `KEEP_HDR_PHOTO_UPLOADS` |
| 79 | **Instagram** | `Instagram Keep HDR on Video Uploads` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `KEEP_HDR_VIDEO_UPLOADS` |
| 80 | **Instagram** | `Instagram Keep Scroll Position in Home` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `KEEP_HOME_SCROLL_POSITION` |
| 81 | **Instagram** | `Instagram Keyboard GIFs & Primary-General Inbox` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramWave4ChatAndCallPatches.kt` | `KEYBOARD_GIFS_PRIMARY_GENERAL` |
| 82 | **Instagram** | `Instagram Launch Directly on DM Inbox` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `LAUNCH_ON_DM_INBOX` |
| 83 | **Instagram** | `Instagram Launch Directly on Following Feed` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `LAUNCH_ON_FOLLOWING_FEED` |
| 84 | **Instagram** | `Instagram Local DM Reminders Scheduler` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `LOCAL_DM_REMINDERS_SCHEDULER` |
| 85 | **Instagram** | `Instagram Local Online Activity Ledger` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `LOCAL_ONLINE_ACTIVITY_LEDGER` |
| 86 | **Instagram** | `Instagram Local Voice Call Recorder` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramWave4ChatAndCallPatches.kt` | `LOCAL_VOICE_CALL_RECORDER` |
| 87 | **Instagram** | `Instagram Long-Press Chat Previewer` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramWave4ChatAndCallPatches.kt` | `LONG_PRESS_CHAT_PREVIEWER` |
| 88 | **Instagram** | `Instagram Long-Press Media Zoom Viewer` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `LONG_PRESS_MEDIA_ZOOM` |
| 89 | **Instagram** | `Instagram Mark View-Once Media Badges` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `MARK_VIEW_ONCE_BADGES` |
| 90 | **Instagram** | `Instagram Mask Notification Preview Text` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `MASK_NOTIFICATION_PREVIEW` |
| 91 | **Instagram** | `Instagram Mindful 5-Second Conscious Gate` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `MINDFUL_CONSCIOUS_GATE` |
| 92 | **Instagram** | `Instagram Offline 3x3 Profile Grid Planner` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `OFFLINE_GRID_PLANNER_3X3` |
| 93 | **Instagram** | `Instagram Offline Caption & Hashtag Vault` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramPlaybackAndAudioPatches.kt` | `CAPTION_HASHTAG_VAULT` |
| 94 | **Instagram** | `Instagram Offline DM Contact Notes & Tags` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramWave5SignatureExclusivePatches.kt` | `DM_CONTACT_CRM_NOTES` |
| 95 | **Instagram** | `Instagram Open Comment GIFs Fullscreen` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `OPEN_COMMENT_GIFS_FULL` |
| 96 | **Instagram** | `Instagram Open Comments Without Keyboard` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `OPEN_COMMENTS_NO_KEYBOARD` |
| 97 | **Instagram** | `Instagram Open Reel Links Directly on Reel` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `OPEN_REEL_LINKS_DIRECTLY` |
| 98 | **Instagram** | `Instagram Passive Friendship & Unfollower Snapshot` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave3FeedAndUiApexPatches.kt` | `PASSIVE_FRIENDSHIP_SNAPSHOT` |
| 99 | **Instagram** | `Instagram Preserve Copied Post Captions` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `PRESERVE_POST_CAPTIONS` |
| 100 | **Instagram** | `Instagram Preserve EXIF GPS on Downloads` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `PRESERVE_EXIF_ON_DOWNLOAD` |
| 101 | **Instagram** | `Instagram Press-and-Hold 2x Feed Speed` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `HOLD_2X_FEED_VIDEO_SPEED` |
| 102 | **Instagram** | `Instagram Prevent Reply on Comment Tap` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `PREVENT_COMMENT_TAP_REPLY` |
| 103 | **Instagram** | `Instagram Profile Reels Sorter & Date Jumper` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave4FeedAndProfilePatches.kt` | `PROFILE_REELS_SORT_DATE_JUMP` |
| 104 | **Instagram** | `Instagram Profile Three-Dot & Swipe Navigation Suite` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave4FeedAndProfilePatches.kt` | `PROFILE_MENU_SWIPE_NAV` |
| 105 | **Instagram** | `Instagram Quick Archive Active Story` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `QUICK_ARCHIVE_ACTIVE_STORY` |
| 106 | **Instagram** | `Instagram Reels Ambient Glow & Blur Borders` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave4PlaybackAndStoryPatches.kt` | `REELS_AMBIENT_GLOW_BLUR` |
| 107 | **Instagram** | `Instagram Reels Audio Track & Caption Extractor` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave3MediaAndPlaybackPatches.kt` | `REELS_AUDIO_CAPTION_EXTRACTOR` |
| 108 | **Instagram** | `Instagram Reels Double-Tap Seek & Feed 2x Hold` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave3MediaAndPlaybackPatches.kt` | `REELS_SEEK_FEED_2X_HOLD` |
| 109 | **Instagram** | `Instagram Reels Mini-Player, Resume & Smart Sleep` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave4PlaybackAndStoryPatches.kt` | `REELS_MINIPLAYER_RESUME_SLEEP` |
| 110 | **Instagram** | `Instagram Remember Preferred Reel Speed` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `REMEMBER_REEL_SPEED` |
| 111 | **Instagram** | `Instagram Resume Long Video Position` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `RESUME_LONG_VIDEO_POS` |
| 112 | **Instagram** | `Instagram Resume Reels After Scrolling` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `RESUME_REELS_AFTER_SCROLL` |
| 113 | **Instagram** | `Instagram Reveal Hidden Like Counts` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `REVEAL_HIDDEN_LIKE_COUNTS` |
| 114 | **Instagram** | `Instagram Reveal Hidden Story Mentions` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `REVEAL_HIDDEN_STORY_MENTIONS` |
| 115 | **Instagram** | `Instagram Search Map, Full Recents & Activity Select-All` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramWave4FeedAndProfilePatches.kt` | `SEARCH_MAP_RECENTS_ACTIVITY` |
| 116 | **Instagram** | `Instagram Show Contact Last Active Time` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `SHOW_CONTACT_LAST_ACTIVE` |
| 117 | **Instagram** | `Instagram Show Exact Post Timestamps` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `SHOW_EXACT_POST_TIME` |
| 118 | **Instagram** | `Instagram Show Exact Reel Timestamps` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `SHOW_EXACT_REEL_TIME` |
| 119 | **Instagram** | `Instagram Show Exact Story Timestamps` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `SHOW_EXACT_STORY_TIME` |
| 120 | **Instagram** | `Instagram Show Mutual Follow Indicator` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `SHOW_MUTUAL_FOLLOW_BADGE` |
| 121 | **Instagram** | `Instagram Show Watch Again in Feed` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `SHOW_WATCH_AGAIN_FEED` |
| 122 | **Instagram** | `Instagram Skip Ad Data Consent Reminder` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `SKIP_AD_DATA_REMINDER` |
| 123 | **Instagram** | `Instagram Skip Contacts & Location Prompts` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `SKIP_CONTACTS_LOCATION_PROMPTS` |
| 124 | **Instagram** | `Instagram Skip Save Collections Picker` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `SKIP_SAVE_COLLECTIONS_PICKER` |
| 125 | **Instagram** | `Instagram Smart Quiet Notification Hours` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `SMART_QUIET_NOTIFICATION_HOURS` |
| 126 | **Instagram** | `Instagram Split Notes Tray Into Rows` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramAtomicUiAndDeclutterPatches.kt` | `SPLIT_NOTES_TRAY_ROWS` |
| 127 | **Instagram** | `Instagram Start Feed Videos With Sound` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `START_FEED_VIDEOS_SOUND` |
| 128 | **Instagram** | `Instagram Start Media With Sound & Auto-Scroll` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave3MediaAndPlaybackPatches.kt` | `START_WITH_SOUND_AUTOSCROLL` |
| 129 | **Instagram** | `Instagram Start Reels With Sound` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `START_REELS_WITH_SOUND` |
| 130 | **Instagram** | `Instagram Start Stories With Sound` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `START_STORIES_WITH_SOUND` |
| 131 | **Instagram** | `Instagram Story Like Activity History` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `STORY_LIKE_ACTIVITY_HISTORY` |
| 132 | **Instagram** | `Instagram Story Loop, Mentions & Viewer Ledger` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave3MediaAndPlaybackPatches.kt` | `STORY_LOOP_MENTIONS_LEDGER` |
| 133 | **Instagram** | `Instagram Story Playback Scrub Seekbar` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `STORY_PLAYBACK_SEEKBAR` |
| 134 | **Instagram** | `Instagram Story Playback Speed Control` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `STORY_PLAYBACK_SPEED_CTRL` |
| 135 | **Instagram** | `Instagram Story Progress Bar, Ring Size & Layout Studio` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave4PlaybackAndStoryPatches.kt` | `STORY_BAR_RING_LAYOUT_STUDIO` |
| 136 | **Instagram** | `Instagram Story Viewer Change Alerts` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `STORY_VIEWER_CHANGE_ALERTS` |
| 137 | **Instagram** | `Instagram Suppress Snooze Warning Banner` | `patches/src/main/kotlin/app/zaxor/patches/instagram/privacy/InstagramAtomicPrivacyAndStealthPatches.kt` | `SUPPRESS_SNOOZE_WARNING` |
| 138 | **Instagram** | `Instagram Swipe Left to Open Profile` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `SWIPE_LEFT_OPEN_PROFILE` |
| 139 | **Instagram** | `Instagram Swipe Through Saved Reels Feed` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `SWIPE_SAVED_REELS_FEED` |
| 140 | **Instagram** | `Instagram Tablet Phone-Layout & Persistent Bars` | `patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramWave4DeclutterAndLayoutPatches.kt` | `TABLET_LAYOUT_PERSISTENT_BARS` |
| 141 | **Instagram** | `Instagram Tap Feed Video to Pause` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramAtomicReelsAndStoryPatches.kt` | `TAP_FEED_VIDEO_TO_PAUSE` |
| 142 | **Instagram** | `Instagram Unlimited Local DM Chat Pinning` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `UNLIMITED_LOCAL_DM_PINNING` |
| 143 | **Instagram** | `Instagram Upload EXIF Stripper & HDR Preservation` | `patches/src/main/kotlin/app/zaxor/patches/instagram/playback/InstagramWave3MediaAndPlaybackPatches.kt` | `UPLOAD_EXIF_STRIPPER_HDR` |
| 144 | **Instagram** | `Instagram View Sent Follow Requests` | `patches/src/main/kotlin/app/zaxor/patches/instagram/feed/InstagramAtomicFeedAndProfilePatches.kt` | `VIEW_SENT_FOLLOW_REQUESTS` |
| 145 | **Instagram** | `Instagram Zoom Comment Photos Fullscreen` | `patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt` | `ZOOM_COMMENT_PHOTOS_FULL` |
| 146 | **Locket Widget** | `Monthly Moment Archive Bundle Exporter` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `MONTHLY_ARCHIVE_EXPORTER` |
| 147 | **Locket Widget** | `One-Tap Social Story Cross-Share` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `SOCIAL_STORY_CROSS_SHARE` |
| 148 | **Locket Widget** | `Per-Friend Gallery Folder & EXIF Organizer` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `PER_FRIEND_FOLDER_ORGANIZER` |
| 149 | **Locket Widget** | `Pin Favorite Moments to Top of History` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `PIN_FAVORITE_MOMENTS_TOP` |
| 150 | **Messenger** | `Strip AI sticker creation tools` | `patches/src/main/kotlin/app/zaxor/patches/messenger/ads/HideAiStickersPatch.kt` | `HIDE_AI_STICKERS` |
| 151 | **Messenger** | `Strip in-thread sponsor promos` | `patches/src/main/kotlin/app/zaxor/patches/messenger/ads/HidePromotionsPatch.kt` | `HIDE_CHAT_PROMOTIONS` |
| 152 | **Messenger** | `Strip inbox promo banners` | `patches/src/main/kotlin/app/zaxor/patches/messenger/ads/HidePromotionsPatch.kt` | `HIDE_INBOX_PROMOTIONS` |
| 153 | **Spotify** | `Track Notes, Podcast Bookmarks & Anki Flashcards` | `patches/src/main/kotlin/app/zaxor/patches/spotify/lyrics/SpotifyLyricsAndVaultPatches.kt` | `ANKI_LYRIC_FLASHCARDS`, `PERSONAL_TRACK_NOTES_VAULT`, `PODCAST_EPISODE_BOOKMARKS` |
| 154 | **Locket Widget** | `VIP Close-Friends Quick-React Macros` | `patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave14ApexPatches.kt` | `VIP_QUICK_REACT_MACROS` |
