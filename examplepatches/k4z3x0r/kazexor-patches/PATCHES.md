# Patches

> Generated from `patches-list.json` — base version **v1.166.2** (`main`) · **395 patches** across **6 apps** · back to [README](README.md)

---

## Booking (com.booking)

<img src="https://publicmetadata.co.uk/com.booking" width="48" height="48" alt="">

**Supported versions:** `71.8.1`

| Patch | Details |
|---|---|
| **Booking Attraction Schedule Privacy** | Optionally remove the visit date and time slot from shared attraction links. |
| **Booking Flight Link Only** | Optionally share the flight URL without the introductory sentence. Keeps the chooser and title. |
| **Booking Isolated Travel Profile** | Install a separate com.booking.x0r instance with independent provider authorities and local permissions. |
| **Booking Readable Loading Status** | Optionally supplies a readable fallback when Booking's loading message is empty. |
| **Booking Recent Search Limit** | Choose a limit of 1–9 recent searches on Home without deleting saved history. |
| **Booking Reduced Press Motion** | Optionally skip the scale animation on Booking buttons, chips, checkboxes and radio controls. |
| **Booking Stay Details Privacy** | Optionally omit dates, guest counts, child ages and room details from shared property links. |
| **Booking Summary Spacing** | Set vertical gaps between sections on the first stay summary and the car rental summary. |
| **Booking Travel Controls** | Adds local controls to Booking Settings with a launcher shortcut and an optional floating button. |

---

## Google Photos (com.google.android.apps.photos)

<img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="48" height="48" alt="">

**Supported versions:** `8.4.0.1038368332`

| Patch | Details |
|---|---|
| **120Hz gallery refresh &amp; keep viewer awake** | Negotiates max 90/120/144Hz gallery refresh rate (with 30s thermal/battery guard) and keeps the screen awake in full-screen photo/video viewer. |
| **AMOLED pure black dark theme** | Dynamic semantic-luminance pure #000000 dark surfaces, bars, and gallery backdrops while leaving Light Mode untouched. |
| **Biometric &amp; PBKDF2 PIN app lock** | Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout and Predictive Back trap. |
| **Clean share, EXIF scrub, link sanitizer &amp; profiles** | Losslessly auto-scrubs GPS/EXIF/XMP/IPTC &amp; Motion trailers on JPEG Share, strips utm_*/fbclid/gclid/igsh tracking params from shared links, adds 1-tap Share Profiles (Original/Privacy/Compact/Copyright), and bridges Auto-Geo upload stamping. |
| **Custom app name &amp; launcher icons** | [Opt-In • 6 Icons] • Custom Launcher Display Label (default: Photos Aurora) • 6 Vector Adaptive Icons (Stock, Prism, AMOLED Black, Emerald, Cyber Indigo, Stealth) with Material You monochrome &amp; live switching<br><sub>Options: Custom application label, Initial launcher icon preset</sub> |
| **Customize bottom nav, floating dock &amp; Story fonts** | [5 Tabs + Dock + Fonts] • Selectively Hide Ask, Create, Updates, Collections, or Search Tabs • Native FloatingTabBarLayout pill styling &amp; StoryViewActivity custom typography live<br><sub>Options: Hide 'Ask' (AI) tab, Hide 'Create' tab, Hide 'Updates / Sharing' tab</sub> |
| **DCIM Camera roll &amp; per-folder backup control** | Keeps Screenshots and third-party DCIM subfolders out of mandatory Camera backup, unlocks individual cloud backup toggles for every subfolder inside DCIM, and fixes LocalMedia inCameraFolder classification. |
| **Fix wallpaper &amp; permission crashes** | [3 Features] • Opens Photos' own cropper when the system wallpaper cropper rejects a picture • Ignores a second permission prompt while one is still on screen instead of closing the app • Creates the missing backup notification channel before a new install starts its first backup |
| **GmsCore / MicroG-RE support** | [2 Features] • Routes Google Play Services accounts, auth, Phenotype/MDD, push actions &amp; signature checks through MicroG-RE / Morphe GmsCore for non-root sign-in • Preserves active MicroG account across cold restarts &amp; guards Android 16–17 Dynamite certificate crashes<br><sub>Options: MicroG runtime variant</sub> |
| **Hide AI &amp; Gemini tools** | [6 Features] • Live Toggleable Hiding of Ask Photos • Gemini Integration • Help Me Edit • Magic Editor • Remix &amp; Photo-to-Video • Generative Create Tools |
| **Hide Google One, storage &amp; print store promos** | Hides Google One upgrade banners, backup nags, winback offers, account storage upsells, and photo-book/print store promotional cards while preserving real storage-full and legal notices. |
| **Hide Memories nags &amp; top stories carousel** | Suppresses 'Try this' launch cards, Creations promo tips, and optionally hides the top Memories stories carousel on the main photo grid. |
| **Immich and WebDAV Configuration Preview** | Checks the saved endpoint format and selects Immich or WebDAV locally. This preview does not upload or back up photos. |
| **Install beside stock Photos (Clone)** | [Opt-In] • Renames package, all provider authorities (Samsung media-sync, Locked Folder, CleanShare), permissions, task affinities &amp; DEX literals for side-by-side install (requires GmsCore / MicroG-RE support)<br><sub>Options: Clone package name</sub> |
| **Lift 200 MiB media cap to 10 GiB (4K)** | Raises the 200 MiB client-side media size limit of older Photos versions to 10 GiB. Changes nothing in versions without that limit, such as 8.4. |
| **Live EXIF &amp; camera info viewer HUD** | Adds a compact viewer EXIF chip showing resolution, megapixels, camera lens, aperture, ISO, shutter speed, GPS risk, and 1-tap Clean Share. |
| **Local face clustering &amp; private album filters** | Enables on-device local face clustering, private &amp; shared album face filtering, union cluster filters, and auto-crop face detection directly on device. [Off by default, toggle live in Aurora X0R] |
| **Local, SD card &amp; USB OTG media scanner** | [2 Features] • Relaxes ContentResolverWrapper local read bottlenecks • Unlocks removable SD card &amp; USB OTG StorageVolume checks + read-only MediaStore scan of removable drives |
| **MX-style edge brightness &amp; volume viewer gestures** | Vertical drag along the outer-left edge adjusts brightness and outer-right edge adjusts volume in full-screen viewer without conflicting with zoom or swipe. |
| **Photos Aurora Settings Hub** | [28 Quick Studios] • Aurora v5.1 Spatial Glass Hub (222+ langs/17 RTL, Dual When ON/OFF cards, 1-Tap Smart Scenarios &amp; Undo, Safe Mode, Crash Flight Recorder, Update Radar, .kxprof Backup) • Universal Capture Location Engine (JPEG/MP4/PNG/WebP/GIF) &amp; Real-Time Auto-Geo Upload Interceptor • Hardware Target-MB Video Compressor (MediaCodec + Keep GPS) • Storage Hygiene (3-Zone SHA-256 Duplicates, dHash Blur/Similar, Corrupt Sweeper, Heavy Videos, System Trash) • Privacy Mosaic &amp; CCCD Watermark • RAW .dng Orphan Guard • Photos Wrapped • 4-Corner PDF Doc Scanner • 8x A/B Loupe • Target-KB Compressor &amp; Stitcher • Takeout JSON-&gt;EXIF &amp; GPS Home-Leak Auditor • .nomedia Shield &amp; Batch Renamer • Motion &amp; Ultra HDR Lab • Batch EXIF Date Fixer &amp; Film Frames • Local AES-256 .kxv Vault + Decoy PIN • HEIC-&gt;JPEG / Mute / .m4a / 4K Frame Grabber • Backup Dry-Run &amp; MicroG Health Monitor<br><sub>Options: Default settings language</sub> |
| **Photos Phenotype &amp; Dynamic Flag Lab** | Adds a live privacy-guarded Phenotype / GServices / Mendel in-memory hook bridge, flag scanner, override studio, presets for named Photos flags, flag snapshots with compare and restore, and structural internal Activity launcher inside Photos X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Photos Play Store update shield** | [Opt-In] • Sets versionCode to Int.MAX_VALUE so Google Play never overwrites non-Clone patched Photos Aurora builds |
| **Photos zero-telemetry privacy shield** | [5 Features] • Deregister Clearcut/Primes/Surveys Phenotype • Disable Cronet &amp; Firebase Analytics • Remove AD_ID Permission • Null-Route HaTS Survey Hosts • Neutralize GrowthKit Startup |
| **Pro AI video boost, stabilization &amp; relighting** | Unlocks hidden Pro editor pipelines including Video Boost, Spotlight HDRNet/Kalman smoothing, Portrait Relighting high-res EPI, Sky native decrypt, Best Take face-count bypass, and cancellable video stabilization. [Off by default, toggle live in Aurora X0R] |
| **Proactive on-device AI &amp; MDD prefetcher** | Enables eager background pre-fetching of on-device AI editor models (Magic Eraser v3, Unblur, HDRify, Audio Eraser, Segmentation) while suppressing MDD schedule delays and low-tier model pruning. [Off by default, toggle live in Aurora X0R] |
| **RAW retention &amp; Locked Folder readiness** | Preserves local RAW/DNG copies after upload (blocks post-upload RAW deletion &amp; skip-RAW), enforces Locked Folder readiness flags, enables Memory slideshow controls, and stops shortened Trash retention on non-default gallery devices. [Off by default, toggle live in Aurora X0R] |
| **Recents thumbnail &amp; capture privacy shield** | Independently blanks Google Photos previews in Android Recents and guards windows with owned FLAG_SECURE protection. |
| **Restore Creations &amp; Made-for-You archive** | Re-enables classic Made-for-You Creations cards, saved creations buttons, and raw creation downloads, paired with an offline Creations Archive exporter inside Aurora Hub. [Off by default, toggle live in Aurora X0R] |
| **Safe Delete &amp; Cloud-Sync 2-tap warning guard** | Requires tapping Trash/Delete twice within 4s while warning clearly that main Delete removes both Cloud and local device copies. |
| **Smart 4K upload cap, grace window &amp; power guard** | Live Smart Video Backup Cap (Unlimited, &lt;50/200/500 MB, Photos-Only), Backup Grace Window (15m/1h/6h/24h hold for culling new shots), plus Charging-Only, Battery &amp; Anti-Roaming backup guard. Optional priority background backup on Android 13+.<br><sub>Options: Default video backup size cap</sub> |
| **Spoof Pixel device profile** | [3 Features] • Generation-Isolated Pixel XL (4K Unlimited Original Quality) default across Build &amp; all 3 PackageManager APIs • Single-App Hybrid 4K + Pixel 10 AI split-identity routing • Strict Media3/ExoPlayer/CameraX/WorkManager exclusion for native 4K speed<br><sub>Options: Initial Pixel device profile</sub> |
| **Storage hygiene, cache &amp; screenshot auto-expiry** | Full-gallery 3-zone SHA-256 duplicate finder, dHash blur/similar &amp; corrupt sweeper, heavy video finder (&gt;= 100 MB), safe cache cleaner &amp; .nomedia shield, aging screenshot/receipt auto-expiry (7/14/30/90d), swipe cleaner, and Android 11+ reversible System Trash. |
| **TV Cast 2-tap guard &amp; double-back exit** | Hides or requires 2-tap confirmation on the TV Cast button and requires pressing Back twice within 2s on Home and viewer so accidental gestures never cast or exit Photos. |
| **Timeline folder filter &amp; filename EXIF date restorer** | [4 Features] • Live MediaStore Folder Auto-Discovery • Blocklist &amp; Allowlist SQLite Tokenizer Rewriter • Restores EXIF dates from Zalo/Messenger/FB/Pixel/Screenshot filenames |
| **Video speed, loop, autoplay &amp; grid preview guard** | Persistent video speed presets (0.5x–2.0x), outer-edge hold-to-2x boost, auto-loop, start muted, headphone-disconnect auto-pause, loudness normalizer, and stops muted grid video autoplay previews.<br><sub>Options: Default video playback speed, Auto-loop videos by default, Start videos muted</sub> |
| **Viewer brightness, OLED night dimmer &amp; Ultra HDR SDR** | Auto-boosts brightness in full-screen viewer, applies a 0–65% warm amber OLED night dimmer, locks viewer windows to anti-glare SDR (1.0x HDR headroom), plus orientation lock &amp; monochrome viewing. |

---

## Locket Widget (com.locket.Locket)

<img src="https://publicmetadata.co.uk/com.locket.Locket" width="48" height="48" alt="">

**Supported versions:** `2.6.2` `2.6.0`

| Patch | Details |
|---|---|
| **Locket 3D LUT Photo Grading** | Apply a local 3D .cube file with a standard input range and a grid of up to 33 points per axis. |
| **Locket Account Export &amp; ZIP Media Saver** | Request an account export in Locket settings and save supported media from a ZIP you select. Archive contents depend on Locket. |
| **Locket Ad Reporting Blocker** | Disable ad impression reporting endpoints. |
| **Locket All History Share Destinations** | Unlock every share sheet destination from History. |
| **Locket AppsFlyer Analytics Blocker** | Prevent AppsFlyer attribution SDK from starting. |
| **Locket Aurora Control Hub** | Installs an exclusive native Settings entry, dynamic launcher shortcut, Aurora v7.0 Hub (222+ languages &amp; .kxprof backup), and opt-in floating pill (default OFF). |
| **Locket Auto-Save Moments** | Save new photos and videos from friends to the gallery, once each. |
| **Locket Auto-Save Sent Photos** | Save outgoing photos to Pictures/Locket automatically. |
| **Locket Battery Time Caption** | Add the battery level to the time caption. |
| **Locket Birthday Prompt Hider** | Suppress the birthday feature popup prompt. |
| **Locket Black System Bars** | Request black status and navigation bars where Android allows it. |
| **Locket Camera Grid Overlay** | Display a rule-of-thirds grid on the viewfinder. |
| **Locket Camera Grid and Level** | Show a rule-of-thirds grid and a tilt indicator. |
| **Locket Camera JPEG Size Limit** | Limit camera JPEGs to 1600 pixels on the longest side. |
| **Locket Camera Level Line** | Display a live horizon level indicator on the viewfinder. |
| **Locket Camera Model for JPEG Copies** | Add a camera model label to a new JPEG copy from Studio. |
| **Locket Camera Quality Setting** | Expose the native camera quality setting in Locket. |
| **Locket Camera Torch Hold** | Keep the torch on while the camera is visible. |
| **Locket Camera Zoom Stops** | Cycle through configured zoom ratios within the camera's available range. |
| **Locket Caption Overlays Unlock** | Unlock gated caption overlay items locally. |
| **Locket Caption Templates** | Choose a preset caption to copy to the clipboard. |
| **Locket Caption Tips Hider** | Hide caption interaction tooltips in the editor. |
| **Locket Chat Peek** | Read chats without sending read receipts, while moment views are still reported. |
| **Locket Copy Current Time** | Add the current time with seconds to the caption menu. |
| **Locket Custom Accent Colour** | Replace the yellow accent with your colour. |
| **Locket Custom Launcher Label** | Changes the launcher label while preserving Locket’s package for sign-in. A differently signed APK cannot update the Play Store installation.<br><sub>Options: Package mode, Launcher label</sub> |
| **Locket Custom Quick Emoji Reactions** | Edit the default emoji list in the reaction menu. Reopen Locket to reload. |
| **Locket Daily Reminders Blocker** | Skip daily reminder check-in prompts. |
| **Locket Default Back Camera** | Open the camera facing away from you. |
| **Locket Double Tap Like** | Double tap a History photo to send a heart. |
| **Locket Early History Ads Blocker** | Prevent early rendering of History feed ads. |
| **Locket Email Sign-In Unlocker** | Keeps direct Email sign-in visible alongside phone authentication on Locket login screens. |
| **Locket Extended Captions** | Raise the caption limit to 1000 characters and 100 lines. The server may still reject it. |
| **Locket Film Strip Poster** | Arrange 2 to 4 selected photos in a vertical film strip. |
| **Locket Film Tones** | Apply warm film or monochrome tones to a photo copy. |
| **Locket Fix History Reactions** | Include the from_memory flag on reactions sent from History so recipients receive them. |
| **Locket Fix History Swipe Stall** | Disable overscroll stretch on History pagers and scroll containers so rapid swipes stay smooth. |
| **Locket Forced-Update Bypass** | Skips mandatory version-wall prompts on patched Locket builds so updates never lock out the app. |
| **Locket Fresher Friend Cache** | Keep friend list cache fresh with a 1-hour threshold. |
| **Locket Friend Nicknames** | Give friends private nicknames and open their original avatar. |
| **Locket Full Photo Fit** | Place a gallery photo on a blurred square instead of cropping it. |
| **Locket Full Screen Brightness** | Boost display brightness while Locket is active. |
| **Locket Gallery Photo Studio** | Preview a gallery photo and save a JPEG copy up to 2048 px. No automatic posting. |
| **Locket Gallery Video Upload** | Send a library video or Motion Photo as a Locket video of up to 10 seconds. |
| **Locket Ghost Mode Chat Receipts** | Strip read receipt flags from outgoing chat requests. |
| **Locket Ghost Mode Moment Views** | Prevent automatic moment view receipts from being sent. |
| **Locket Gold Badge Display** | Force the local Locket Gold star badge state to active. |
| **Locket Gold Entitlements Unlock** | Return true for local Gold entitlement checks. |
| **Locket Gold Subscribe Button Hider** | Hide the Gold subscription upsell button on the home screen. |
| **Locket Groups Heartbeat Data Saver** | Slow group websocket heartbeat checks to 5 minutes to save data. |
| **Locket Haptic Feedback Flag** | Control the RemoteConfig haptic feedback flag independently. |
| **Locket Hardware Button Zoom** | Zoom the live camera with the phone's volume buttons. |
| **Locket High Refresh Rate 120Hz** | Prefer the highest display refresh rate mode. |
| **Locket High-Quality JPEG Thumbnails** | Force upload thumbnail quality to at least 95%. |
| **Locket History Ads Blocker** | Disable advertisement cards in the History feed. |
| **Locket History Cache Window** | Raise the History manager maximum cache window to 750 items. |
| **Locket History Catch Up** | Use the native Catch Up viewer when available. |
| **Locket History Friend Cards** | Hide promotional friend suggestion cards inside History. |
| **Locket History Search and Bookmarks** | Search loaded moments by friend or date and bookmark them. |
| **Locket History Video Sound** | Play videos in history with sound instead of muted. |
| **Locket Horizontal Photo Flip** | Mirror the selected photo horizontally in the studio. |
| **Locket JPEG Metadata Cleanup** | Remove EXIF data and comments when encoding JPEG images. |
| **Locket JPEG Quality** | Use the JPEG compression quality selected in advanced settings. |
| **Locket Keep Screen Awake** | Keep the screen awake while viewing Locket. |
| **Locket Landscape Orientation Lock** | Allow camera orientation rotation for landscape capture. |
| **Locket Larger History Pages** | Increase History v4 page fetch size to 36 items. |
| **Locket Launcher Settings Shortcut** | Expose a launcher shortcut for opening Aurora Hub. |
| **Locket Limit Analytics** | Block selected analytics services at startup. |
| **Locket Live Flag Lab** | Adjusts supported camera, history and widget display flags locally when Locket next reads them. |
| **Locket Local Date Stamp** | Add the current local date to the photo copy. |
| **Locket Local Gold &amp; Upsell Blocker** | Enables local Gold UI perks and celebrity star badge while hiding subscription upsell prompts. |
| **Locket Local PIN Prompt** | Ask for the configured PIN when returning to Locket. |
| **Locket Local Streak Number** | Change the streak shown on your send screen only. |
| **Locket Longer Video Recording** | Extend camera video recording duration limits. |
| **Locket Manual Cache Cleanup** | Adds a button to clear temporary cache files from Locket settings. |
| **Locket Moment Recall &amp; Deleted Vault** | Archives recalled moments and unsent chat messages locally so deleted memories stay viewable. |
| **Locket Monthly Media ZIP** | Archive local photos and videos by month. |
| **Locket Motion Photo Still** | Import only the still frame of a Motion Photo. |
| **Locket Multi-Window Support** | Requests resizable activities and removes the maximum aspect ratio constraint. |
| **Locket Music Captions** | Show the music option in the native caption editor. |
| **Locket Mute Camera Sounds** | Mute camera sounds played through Android media sound controls. |
| **Locket Mute Touch Haptics** | Silence UI haptic feedback across Locket. |
| **Locket Navigation Bar Pure Black** | Force pure black navigation bar on OLED screens. |
| **Locket Nimbus Startup Control** | Prevent the Nimbus advertising service from starting. |
| **Locket Notification Privacy Shield** | Redact lockscreen notification details to private visibility. |
| **Locket Notification Quiet Hours** | Suppress notifications during the hours set in advanced settings. |
| **Locket Offline Caption Phrases** | Translate common captions between English and Vietnamese. |
| **Locket Paywall V2 Blocker** | Disable the subscription paywall v2 prompt. |
| **Locket Photo Brightness** | Lighten or darken a copy of a photo in the studio. |
| **Locket Photo Drawing** | Draw with your finger on a photo copy in the studio. |
| **Locket Photo Upload Size** | Show the local photo size in bytes before a new upload. |
| **Locket Play Store Update Shield** | Raises the APK version code to discourage automatic replacement by the Play Store. |
| **Locket Pocket Shutter Protection** | Block camera taps when the proximity sensor detects a cover. |
| **Locket Pocket Touch Lock** | Block accidental viewfinder touches when pocket lock is active. |
| **Locket Privacy Choices Setting** | Show the Privacy Choices menu inside native settings. |
| **Locket Private Photo Draft** | Save one photo draft on this device. Saving again replaces it. |
| **Locket Private Upload** | While on, new photos and videos are sent only to you, even when friends are selected. |
| **Locket Private Widget Placeholder** | Replace the next widget update with a private placeholder until disabled and refreshed. |
| **Locket Profile Cache Stale Limit** | Keep profile cache valid up to 6 hours before refetching. |
| **Locket Profile Contact Mask** | Hide phone and email on the profile screen. |
| **Locket Profile Discovery Popups Blocker** | Suppress feature discovery popup prompts. |
| **Locket Promotional Popups Blocker** | Suppress promotional and referral popups on startup. |
| **Locket QR Code Scanner** | Enable profile QR code display and native QR scanning. |
| **Locket QR Discovery Tooltips** | Control QR code discovery tooltips in the profile view. |
| **Locket Quick Settings Tile** | Provide a Quick Settings tile to jump straight to Locket X0R. |
| **Locket Quick Tile &amp; Shortcut Launcher** | Registers a Quick Settings tile and dynamic launcher shortcut for 1-tap Locket Aurora Hub access. |
| **Locket Raise Friend Limit** | Disable invite-link friend cap checks. |
| **Locket Referral Popups Blocker** | Hide rewarded referral popup dialogs. |
| **Locket Refresh Rate and Keep Awake** | Request the selected refresh rate, keep the screen on and mute touch feedback. |
| **Locket Rollcall &amp; Groups Unlock** | Enable Rollcall and Groups features via RemoteConfig. |
| **Locket SSL Pinning Bypass** | Bypass OkHttp CertificatePinner verification checks. |
| **Locket Screen Fill Light** | Draw a warm light around the edges of the screen. |
| **Locket Screen and Notification Privacy** | Restrict screenshots and mark public notifications as private. |
| **Locket Screenshot Privacy** | Apply FLAG_SECURE to hide previews and block screenshots. |
| **Locket Seasonal Widget Frame** | Unlock seasonal widget frame events. |
| **Locket Selfie Camera Setting** | Expose the native selfie camera configuration toggle. |
| **Locket Sentry Crash Telemetry Blocker** | Prevent Sentry crash telemetry initialization. |
| **Locket Shorter Shutter Delay** | Skip the optional wait before capture. Focus can be less stable. |
| **Locket Silent Video Copy** | Save an MP4 copy of a selected video without its audio track. |
| **Locket Square Video Import** | Skip encoding compatible square videos. |
| **Locket Status Bar Pure Black** | Force pure black status bar on OLED screens. |
| **Locket Stealth Moment &amp; Chat Ghost** | Stops moment view reports and chat read receipts. |
| **Locket Store Review Prompts Blocker** | Disable Play Store rating prompts after sending moments. |
| **Locket Streak Silencer** | Silence daily streak reminder nudges and streak notification prompts. |
| **Locket Studio Share Sheet** | Save a JPEG copy and open the Android share sheet. |
| **Locket Text Size** | Apply the text scale selected in advanced settings. |
| **Locket Time Caption Offset** | Shift the time caption by the minutes you set. |
| **Locket Two-Photo Collage** | Place a second photo beside the first in the studio. |
| **Locket Ultra-Wide Lens** | Request the separate ultra-wide lens on supported devices. |
| **Locket Upload Failure Notice** | Show a notification when a send fails. |
| **Locket Upsell Features Blocker** | Clear the remote upsell feature map. |
| **Locket Username Suggestions** | Enable username suggestions when claiming or searching handles. |
| **Locket Username Tip Banner** | Control the username tip banner in profile setup. |
| **Locket Video Upload Size** | Show the local video size in bytes before a new upload. |
| **Locket Viewfinder Rotation** | Allow the viewfinder to follow screen rotation. |
| **Locket Viewfinder Tools** | Open camera controls from the viewfinder. |
| **Locket Volume Down Self-Timer** | Trigger a 3-second shutter countdown with Volume Down. |
| **Locket Volume Key Countdown** | Uses either volume key in Locket to display a 3-second countdown without taking a photo. |
| **Locket Volume Up Self-Timer** | Trigger a 3-second shutter countdown with Volume Up. |
| **Locket Weather Location Override** | Use the coordinates you set for weather captions. |
| **Locket Widget Battery Guard** | Pause widget updates automatically when battery saver is active. |
| **Locket Widget Double Tap Like** | Double tap a widget to send a heart for that moment. |
| **Locket Widget Friend Filter** | Show only selected friends on the widget. |
| **Locket Widget Image Styling** | Round widget photo corners or dim photos at night on their next update. |
| **Locket Widget Night Dimmer** | Dim widget photos automatically during night hours. |
| **Locket Widget Refresh &amp; Battery Guard** | Limit repeated updates separately for each home widget while battery saver is active. |
| **Locket Widget Refresh Guard** | Throttle frequent home-screen widget refresh calls. |
| **Locket Widget Rounded Corners** | Apply custom rounded corners to home-screen widget photos. |
| **Locket Year of the Horse Icon** | Unlock the Year of the Horse app icon option. |
| **Locket reCAPTCHA Gates Bypass** | Disable reCAPTCHA enforcement across auth and social actions. |

---

## Messenger (com.facebook.orca)

<img src="https://publicmetadata.co.uk/com.facebook.orca" width="48" height="48" alt="">

**Supported versions:** `591.1.0.72.94`

| Patch | Details |
|---|---|
| **Messenger Advertising ID Opt-out** | Remove the Google Play services advertising ID permission for Android 13 and later. Ads may still appear. |
| **Messenger Allow Landscape** | Remove the portrait lock in the manifest and ignore the app's own orientation requests so screens rotate with the device. Layouts may look stretched, and full-screen video no longer forces landscape. |
| **Messenger Allow Screenshots** | Stop the app from marking windows secure, so view-once media and protected screens can be captured. |
| **Messenger Appear Offline** | Report yourself as not active, so your Active Now status is not shown. Other people's active dots keep working. Applies from the next time Messenger restarts. |
| **Messenger Approximate Location Only** | Remove precise location permission and retain approximate access. Live location sharing may stop working. |
| **Messenger Auto Reply** | Answer one-to-one message notifications with your own text, at most once per person every 30 minutes. Nothing is sent until you enter a text. |
| **Messenger Block Screenshot Detection** | Do not listen for screenshots or screen recordings, so the other person is not told about them. |
| **Messenger Block Telemetry Services** | Disable the analytics upload alarm and job service, the memory-dump uploader, the notification log service and the crash-loop bug report service. Other analytics paths inside the app are not touched, and queued logs stay on the device. |
| **Messenger Block Update Prompts** | Do not start the in-app update screen. |
| **Messenger Blur Behind Menus** | Blur the screen behind dialogs and menus on Android 12 and newer. |
| **Messenger Custom Message Sound** | Play a notification sound you choose for messages. |
| **Messenger Disable Audience Network** | Disable the Audience Network ad activity so it can no longer open. Other ad code is not touched. |
| **Messenger Disable Typing Indicator** | Stop sending the typing indicator while you write, in regular and end-to-end encrypted chats. |
| **Messenger Full Quality Photos** | Encode photos you send at the highest JPEG quality. Messenger may still resize them. Uploads are larger. |
| **Messenger Hide AI Stickers** | Refuse the generated sticker tab and the AI sticker suggestion row. |
| **Messenger Hide Ads and Promotions** | Refuse the business ad, marketing message and quick promotion plugins in the chat list and in chats. |
| **Messenger Hide Avatar Stickers** | Refuse the avatar sticker tab and suggestion rows. |
| **Messenger Hide Chat Info Items** | Remove Customize, Add friend and Moments entries from chat information. |
| **Messenger Hide Clutter Prompts** | Hide people suggestions, friend request cards, upsell banners, event prompts, business reply suggestions and the Reels badge. |
| **Messenger Hide Community Chat Suggestions** | Refuse suggested community chat lists. |
| **Messenger Hide Extra Tabs** | Refuse the content of the People and Notifications tabs. |
| **Messenger Hide Facebook Button** | Remove the Facebook shortcut button from the top bar of the chat list. |
| **Messenger Hide Friend Cards** | Refuse friend request and people suggestion rows in the chat list and menu. |
| **Messenger Hide Games** | Refuse the game entry points in the composer, the chat list and the games tab. |
| **Messenger Hide Inbox Promotions** | Remove growth prompts and quick-promotion cards from the chat list. |
| **Messenger Hide Inbox Subtabs** | Remove the row of inbox sub-tabs above the chat list. |
| **Messenger Hide Instants** | Refuse the Instants toolbar button, notifications and feature plugins. |
| **Messenger Hide Mark as Read** | Remove the Mark as read entry from the chat list long-press menu. |
| **Messenger Hide Messages by Word** | Do not post a message notification that contains one of your words. The message stays in the chat. |
| **Messenger Hide Meta AI** | Hide the Meta AI floating button, toolbar button, tabs and menu entries. Existing Meta AI chats still open. |
| **Messenger Hide New Message Button** | Refuse the compose button in the chat list toolbar. |
| **Messenger Hide QR Code** | Refuse the QR code toolbar button and menu entry. |
| **Messenger Hide Quick Reaction Button** | Refuse the quick reaction button beside the composer. |
| **Messenger Hide Read Receipts** | Stop reporting Seen to senders. Unread badges may stay, and marking a chat read by hand may not reach the sender or your other devices. |
| **Messenger Hide Status Bar** | Hide the system status bar on Messenger screens. |
| **Messenger Hide Stories Tray** | Remove the stories and notes row at the top of the chat list. |
| **Messenger Hide Story Interstitial Cards** | Refuse the friend and active-now cards shown between stories. |
| **Messenger Hide Tab Bar** | Hides the whole bottom tab bar (Chats, People, Meta AI, Notifications, Menu). Individual tabs cannot be hidden: they are drawn as one container whose children are not separately addressable. |
| **Messenger Hide Video Call Button** | Remove the video call and join call buttons from the chat header. Incoming calls are not changed. |
| **Messenger Highest Refresh Rate** | Ask for the fastest refresh rate the screen offers at its current resolution. Uses more battery. |
| **Messenger Hold Stories** | Stay on a story when it finishes instead of moving on. Taps and swipes still move. |
| **Messenger Keep a Message Log** | Save the text of notified messages on this phone, so it stays readable after an unsend. Only messages that raised a notification are kept. Stored unencrypted in app-private storage. |
| **Messenger Limit Installed App List** | Answer the app's installed-package queries with system and Meta apps only. |
| **Messenger Lock Chats** | Ask for the screen lock before showing chats you locked from Messenger Patches. Their notifications still show the message. |
| **Messenger Open Chat List From Notifications** | Tapping a message notification opens the chat list instead of the chat. |
| **Messenger Open Links Externally** | Open web links in your default browser, without the redirect wrapper and tracking parameters. |
| **Messenger Plain Search Bar** | Replace the chat list search bar hint "Ask Meta AI or search" with the app's default search hint. The bar still opens search, and Meta AI answers inside search results are not removed. |
| **Messenger Quiet Mode** | Post message notifications on a silent channel. Calls are not changed. |
| **Messenger Read-only Address Book** | Remove permission to write device contacts. Contact reads remain optional. Contact sync may be limited. |
| **Messenger Remove Conflicting Permission Declarations** | Stop declaring the two permissions shared with other Meta apps, so a re-signed build can install beside them. Sharing data with those apps stops working. |
| **Messenger Remove QuickSnap Entry Points** | Disable the QuickSnap widget reinstall receiver and any QuickSnap widget component still enabled. The in-app camera is unchanged. |
| **Messenger Save Played Voice Messages** | Keep a copy of each voice message you play in Music/Messenger voice. Android 10 and newer. |
| **Messenger Save Viewed Stories** | Download the photo or video of each story you view to Pictures/Messenger stories. |
| **Messenger Separate Install** | Experimental separate package for a merged APK. Cross-app sign-in, sharing and notifications may be unavailable. |
| **Messenger Settings Screen** | Adds a second launcher icon, Messenger Patches, with switches for the hide and privacy tweaks so they can be turned on and off without re-patching. |
| **Messenger Show Unsent Messages** | Keep the text of messages shown in a chat, and show it again if the sender unsends it. Only text seen on screen before the unsend is kept, unencrypted in app-private storage. |
| **Messenger Silence Group Chats** | Post group chat notifications on a silent channel. |
| **Messenger Spoof Version** | Change the version name and code shown to the system and to the server. A higher code blocks later stock updates.<br><sub>Options: Version name, Version code</sub> |
| **Messenger Stop Device ID Sharing** | Disable the provider and receiver that exchange a family device ID with other Meta apps. Signing in from those apps may need a password again. |
| **Messenger Stop Install Referrer** | Remove the Play install referrer permission and disable the referrer receiver, which ends install attribution. Check for startup errors after patching. |
| **Messenger Stop Nearby Scans** | Remove the local network and legacy Bluetooth permissions. Bluetooth connect for headsets stays. LAN discovery may stop. |
| **Messenger View Stories Anonymously** | Open stories without telling their author. Your own seen state is still kept on this phone. |

---

## Netflix (com.netflix.mediaclient)

<img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="48" height="48" alt="">

**Supported versions:** `9.96.1 build 16 74920`

| Patch | Details |
|---|---|
| **120Hz Refresh, Thermal Governor &amp; Browse Typography** | Locks 120Hz refresh rate with thermal throttling governor, late-night grayscale browse filter, and custom browse typography scale. |
| **382 Hidden Genre Codes &amp; IMDb/TMDB** | Explores 382 secret Netflix micro-genre category codes offline with Surprise Me randomizer and 1-tap IMDb/TMDB/SubDL lookup. |
| **AV1, HDR10 &amp; Dolby Vision Unlocker** | Unlocks hardware AV1, HDR10, Dolby Vision, and AV1 HDR10+ profiles, plus 1-tap Force SDR and Cinema Stats HUD.<br><sub>Options: Enable AV1 codec, Enable HDR10, Enable Dolby Vision, +2 more</sub> |
| **Ad-Free Video &amp; Ad Break Skipper** | Skips pre-roll, mid-roll, and post-roll video ad breaks cleanly. |
| **Always-On Picture-in-Picture (PiP)** | Forces Picture-in-Picture mode to remain available across all titles and plans. |
| **Artwork Cache Cleaner &amp; Error 12001 Fix** | Symlink-safe artwork cache cleaner preserving DRM &amp; offline downloads, plus 1-tap Soft Reload for Error 12001. |
| **Auto-Select Default Profile** | Automatically selects your saved Netflix profile on app launch.<br><sub>Options: Cold launch only</sub> |
| **Background Audio Playback** | Keeps audio playing in the background with optional Auto-Pause on Screen Off. |
| **Block Promotional Push Alerts** | Blocks promotional push notifications and notification permission nag dialogs. |
| **Block UMA Promo &amp; Upsell Popups** | Suppresses server-pushed UMA promotional dialogs and subscription upsell popups.<br><sub>Options: Also block critical/blocking UMAs</sub> |
| **Bypass Forced Version Updates** | Bypasses forced version-upgrade walls and app expiration lockouts on patched builds. |
| **Cinema Loudness Boost, 5-Band EQ &amp; Channel Balance** | Hardware LoudnessEnhancer (+3..+15 dB), 5-Band Cinema EQ, Night DRC, stereo L/R balance, per-device DSP profiles, and Ear Health Guard.<br><sub>Options: Default volume boost gain (dB), Default Cinema DSP preset, Default stereo balance (%)</sub> |
| **Custom Subtitle Studio &amp; Dual Subs** | External .srt/.vtt and Dual Subtitles studio, [CC/SDH] noise cleaner, HyperOS anti-dim guard, and custom font/size/opacity.<br><sub>Options: Default subtitle color, Default subtitle font size (%), Default subtitle vertical bottom margin (%), +1 more</sub> |
| **Declutter Home Feed &amp; Anti-Spoiler Blur** | Filters noisy Home feed rows (Podcasts, Vertical Clips, Top 10/Coming Soon), deduplicates rows, applies local keyword blacklists, and adds Anti-Spoiler episode blur.<br><sub>Options: Hide top Billboard hero banner, Hide Coming Soon / Reminders / Trailers, Hide Top 10 rows, +2 more</sub> |
| **Default Fill-Screen Video Zoom** | Sets granular default video zoom (100%–135% and Fill-Screen crop-to-fill). |
| **Disable Player Pause Timeout** | Prevents the player from exiting back to browse after being paused for a long time. |
| **Disable Trailer &amp; Episode Autoplay** | Keeps trailers and the next episode from starting by themselves.<br><sub>Options: Trailers, Next episode</sub> |
| **Fail-Closed Biometric &amp; PIN Lock** | Secures Netflix profiles and watch history behind fail-closed BiometricPrompt and device PIN.<br><sub>Options: App Lock re-lock timeout</sub> |
| **Headphone Disconnect Auto-Pause** | Automatically pauses playback cleanly when wired or Bluetooth headphones disconnect. |
| **Hide Cluttered Player Buttons** | Selectively hides player overlay buttons (Moments, Cast, Lock, Report, Next Episode, Key Plays).<br><sub>Options: Hide Moments button, Hide Cast / Altcast button, Hide Lock button, +1 more</sub> |
| **Hide Household Verification Prompts** | Suppresses Netflix Household, misdetection, and travel verification prompts across CLCS interstitials and UMA alerts. |
| **Hide Netflix Games Rows** | Removes Netflix Games promotional shelves and cards from the Home feed. |
| **Hide Pause-Screen Ads** | Suppresses advertisements displayed when video playback is paused. |
| **Hide Play Store Rating Prompts** | Suppresses in-app Play Store review and rating prompt dialogs. |
| **Keep Screen Awake, Brightness &amp; Controls Timeout** | Sleep timer &amp; keep-awake, preserve system brightness, cinema night filter, custom controls timeout, and hide content advisory. |
| **MX Brightness/Volume Swipes, Seek &amp; Touch Lock** | Vertical brightness/volume swipes, horizontal swipe-to-seek, custom double-tap &amp; volume-key seek, and 1-tap child touch lock. |
| **Mask Device IDs, VPN &amp; Bluetooth** | Masks Android ID, WiFi MAC/SSID, carrier identifiers, VPN flags, and Bluetooth scan results.<br><sub>Options: Spoof Android ID, Zero Google Advertising ID (GAID), Minimize local network fingerprint, +6 more</sub> |
| **Mute Browse &amp; Home Trailers** | Keeps autoplaying browse and Home preview trailers muted by default. |
| **Netflix A/B Experiments &amp; Flag Lab** | Adds a Widevine-L1-safe, privacy-guarded FastProperty / A/B test in-memory hook bridge, flag scanner, override studio, curated playback/UI experiment presets, and internal Activity launcher inside Netflix X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Netflix Aurora Settings Hub** | Injects the Aurora v5.1 Spatial Glass Settings Hub (222+ languages, 1-Tap Scenarios, Safe Mode, Hook Health &amp; .kxprof Backup).<br><sub>Options: Default settings language</sub> |
| **Netflix Play Store update shield** | [Opt-In] • Bumps AndroidManifest versionCode by +10,000,000 so Google Play never silently overwrites your patched Netflix APK<br><sub>Options: versionCode offset</sub> |
| **Netflix custom app name** | [Opt-In] • Changes Netflix's launcher display label (default: Netflix Aurora) at patch time<br><sub>Options: App name</sub> |
| **Per-app SOCKS5 / HTTP proxy** | [1 Feature] • Routes Netflix OkHttp &amp; HttpURLConnection traffic through a live-configurable SOCKS5 or HTTP proxy (with optional auth) without system-wide VPN<br><sub>Options: Proxy protocol, Proxy host (optional), Proxy port (optional)</sub> |
| **Persistent 3.0x Playback Speed** | Expands playback speed range up to 3.0x and remembers your speed across episodes.<br><sub>Options: Default persistent playback speed</sub> |
| **Player Orientation &amp; System Rotation Lock** | Customizes player orientation lock (landscape/portrait/sensor) and respects Android system auto-rotate lock. |
| **Player Toolbox, A-B Loop, Bookmarks &amp; Downloads** | In-player Studio Toolbox with A-B loop, Anki export, scene timestamp bookmarks, surround offline downloads, and Smart Downloads blocker. |
| **Preferred Audio &amp; Clean Non-SDH Subs** | Persists your preferred audio and subtitle languages with automatic Clean Non-SDH track selection.<br><sub>Options: Preferred audio language, Preferred subtitle language</sub> |
| **Remove Unwanted Bottom Nav Tabs** | Hides unwanted bottom navigation bar tabs for a cleaner browse layout.<br><sub>Options: Hide Clips / Fast Laughs tab, Hide New &amp; Hot / Up Next tab, Hide Search tab, +2 more</sub> |
| **Sanitize Shared Tracking Links** | Strips trkid, shareUuid, and vlang tracking parameters from shared Netflix URLs.<br><sub>Options: Strip 2-letter locale path prefix</sub> |
| **Side-by-Side Netflix Clone Package** | [Opt-In] • Renames package ID (default: com.netflix.mediaclient.x0r) so patched Netflix installs beside stock Netflix.<br><sub>Options: Clone package name</sub> |
| **Skip 'Are You Still Watching?'** | Automatically dismisses 'Are you still watching?' idle prompts during binge sessions. |
| **Skip Startup Splash &amp; Tudum** | Skips the loud Netflix startup splash animation and Tudum intro sound. |
| **Smart Auto-Skip Intros &amp; Recaps** | Presses Skip Intro and Skip Recap for you, and can jump to the next episode.<br><sub>Options: Intros, Recaps, Next episode</sub> |
| **Split-Screen, Double-Back Exit &amp; Watchlist Notes** | Enables split-screen multi-window, double-back exit guard, haptic feedback silencer, and offline watchlist/episode notes. |
| **True-Black OLED Cinema Theme** | Remaps Netflix surfaces to true-black #000000 OLED backgrounds to save battery and eliminate gray glow.<br><sub>Options: Keep subtle elevated card contrast</sub> |
| **Uncapped Cellular Streaming Bitrate** | Removes the restrictive 600 kbps cellular bitrate ceiling with an optional manual cap (0.5–15 Mbps). |
| **Unlock Regional Catalog Languages** | Unlocks hidden regional audio and subtitle catalog tracks without requiring a VPN.<br><sub>Options: Default catalog locale</sub> |
| **Watch-Time Binge Guard &amp; Sparkline** | Tracks local 7-day watch-time sparklines and provides gentle binge-session and bedtime pacer alerts.<br><sub>Options: Watch-time reminder interval</sub> |
| **Zero-Telemetry &amp; Analytics Blocker** | Blocks Netflix telemetry beacons, AD_ID tracking, and background analytics.<br><sub>Options: Strip AD_ID &amp; Install Referrer permissions</sub> |
| **libkxguard.so Native Launch Guard** | Widevine-L1-safe native tamper bypass and 16 KB BTI/PAC launch guard. |

---

## Zalo (com.zing.zalo)

<img src="https://publicmetadata.co.uk/com.zing.zalo" width="48" height="48" alt="">

**Supported versions:** `26.12.01` `experimental 26.12.02` `experimental 26.12.02.r1`

| Patch | Details |
|---|---|
| **1-Tap Master Ghost Mode &amp; Stealth Receipts** | Activates 1-Tap Master Ghost Mode (6 stealth shields) and suppresses Read/Delivery/Typing receipts with per-chat stealth overrides. |
| **1-Tap Media, Story Saver &amp; Expired Media** | Adds 1-tap avatar, cover, Story, ZVideo, and HLS media downloads and keeps expired media accessible. |
| **44.1kHz Studio Voice Notes, Speed &amp; .m4a Saver** | Upgrades voice messages to crisp 44.1kHz studio audio with persistent playback speed control, on-device voice-to-text transcript, and 1-tap .m4a audio export. |
| **5x2 Contacts Grid, Focus Reader &amp; Profile MP3 Music** | Expands search recent contacts to a dense 5x2 grid, adds distraction-free Chat Focus Reader mode, and restores Profile MP3 Music. |
| **Accessible Share Actions** | Experimental. Labels Send and Retry for screen readers and scales the Continue label with Android font size. Select when patching. |
| **Ad-Free Inbox, Timeline, Stories &amp; ZVideo Blocker** | Removes inbox ZInstant ads, timeline sponsored cards, Story/Community/Adtima offline ads, ZVideo ads, rolled-media/reaction promos, mutual-feed surveys, and fixed notification-restriction nag banners. |
| **Adaptive Launcher Icon Studio** | [15+ Presets] • 11 Adaptive Icons (incl. Black Classic &amp; Black Inverted) + Live Disguise Aliases (Notes, Calculator, Calendar &amp; optional Alternate App Name) + Custom Icon Import • Live switching in Aurora v7.0 Hub without re-patching<br><sub>Options: Custom icon: foreground, Custom icon: monochrome, Custom icon: notification, +3 more</sub> |
| **Anti-Recall Keeper &amp; Recalled Message Vault** | Keeps incoming recalled messages visible in-place with clean inline badges and archives them in a local searchable Recalled Message Vault with TXT/JSON export. |
| **Biometric Chat &amp; App Lock** | Secures Zalo &amp; private chats with fail-closed biometric/PIN authentication. |
| **Bottom Navigation Customizer &amp; Minimal Top Bar** | Hides and reorders Zalo bottom navigation tabs and streamlines the top bar for a cleaner workspace. |
| **CRM Contact Notes, Bookmarks, Reminders &amp; Drafts** | Stores searchable offline CRM notes per contact, Group Focus Digest &amp; VN Money Tally, unlimited local message bookmarks, per-chat local follow-up reminders, and auto-saved composer drafts. |
| **Call, Send &amp; Sticker Confirmation Guards** | Prevents accidental taps with confirmation prompts before calling or sending messages/media/stickers (with 60s grace unlock), and hides chat-list call buttons. |
| **Chat Attachment Audit and PDF Export** | Measure recent attachments, find duplicates and export a local PDF from the chat menu. |
| **Chat Ergonomics, Multi-Select &amp; Pin Jump** | Auto-hides keyboard on scroll, expands input lines &amp; multi-select to 200/100, keeps screen awake, and adds 1-tap pin jump. |
| **Chat File Keeper &amp; Bulk Media Purge** | Auto-archives chat documents in Chat File Keeper and adds 1-tap per-chat Delete All Media. |
| **Clean Search, Private DNS &amp; Block Update/Rating Nags** | Removes OA promos from global search, bypasses built-in DoH so Android Private DNS / AdGuard work, and blocks rating &amp; update popups. |
| **Compact Close-Friend Birthday Cards** | Experimental. Hides the illustration on close-friend birthday cards. Keeps names, badges and actions. Select when patching. |
| **Composer Translation and Checked Copy** | Choose formatting shortcuts and confirm external translation or sensitive clipboard writes. |
| **Confirm Calls in Floating Chats** | Confirm outgoing calls inside the originating chat window. Closing the window cancels the prompt. |
| **Conversation Notification Groups and Quiet Hours** | Group ungrouped messages by account and chat, with scheduled redaction. |
| **Conversation Tints and Bubble Contrast** | Choose chat-specific bubble colors and tune their contrast. |
| **Custom &amp; Per-Contact Notification Ringtones** | Sets custom global alert sounds and distinct per-contact notification tones with Android 8+ channel sound-reset protection. |
| **Custom Location Picker (Map, Search &amp; Coordinates)** | Adds 'Send custom location' inside Zalo's chat location sheet with interactive map pinning, address search, coordinate/URL parsing, and recent pins. |
| **Custom Reactions, Thanos Delete &amp; Disable Chat FX** | Unlocks custom &amp; native expanded chat reaction emojis, hides quick media heart/forward icons (opt-in), adds Thanos snap instant-delete animations, and disables distracting chat effects. |
| **Custom Wallpaper, Typeface, Font Scale &amp; Timestamps** | Applies custom per-chat wallpapers with WCAG AAA high-contrast timestamps, loads custom .ttf/.otf typefaces, and fine-tunes global font scaling from 89% to 160%. |
| **Draft Countdown and Text Attachments** | Delay text sends, check the recipient and share long drafts as UTF-8 files after confirmation. |
| **Dynamic Accent Colors, Bubble Text &amp; Avatar Comet** | Personalizes header gradients, dynamic accent themes, 5-target chat text &amp; bubble colors, and animated avatar comet rings. |
| **EXIF Scrubber, CCCD Mosaic &amp; Local .kxv Vault** | Losslessly strips GPS/camera EXIF from shared photos, adds Privacy Mosaic &amp; CCCD Anti-Fraud Watermark Studio, and unlocks the Local Offline AES-256-GCM (.kxv) Vault with Decoy PIN. |
| **External Link Opener, Partial Copy &amp; Exact Time** | Opens links in external browser, unlocks partial substring &amp; zero-width-free copy, and shows exact HH:mm:ss timestamps. |
| **Floating Mini Chat Heads &amp; Foldable Bounds Guard** | Enables touch-safe floating Mini Chat Heads, smart screen-edge clamping across rotations, and opt-in adaptive Dual-Pane split Messages layout on foldables &amp; tablets. |
| **Glass Inbox Filter Chips, Tags &amp; Work Labels** | Adds Liquid Glass inbox filter chips, custom color chat tags, and unlocks Comm4Work chat classification labels. |
| **Google Photos Picker Redirect** | Open your chosen Photos picker from Zalo. Falls back to Zalo's original picker path when unavailable.<br><sub>Options: Photos package name</sub> |
| **Group Member Nicknames &amp; Quick Header Rename** | Enables custom group member nicknames and adds 1-tap quick contact rename in the chat header. |
| **Hidden Zalo Client Features Lab (Undo, HTTP/3, CameraX, PDF)** | Adds opt-in controls for partial quotes, pinned messages, GIF search, voice messages, media search, profile shortcuts and one-tap build information alongside the existing client labs. Some features require Zalo services or downloaded modules. |
| **Highlighted Chat Filter** | Highlight individual conversations and filter the inbox to saved marks. |
| **Inbox Privacy Declutter &amp; Compact Layout** | Adds per-chat inbox privacy declutter, local chat highlight flags, compact inbox row layout, and hides Media &amp; Business boxes. |
| **Inline 8-Language Chat Translator &amp; Smart Auto-Reply** | Translates chat messages inline across 8 languages and runs schedule-linked auto-reply profiles (Driving/After-Work/Meeting/Weekend + VIP skip). |
| **Local OA List and Timed Chat Mute** | Filter blocked IDs in inbox and alerts, and set per-chat mute deadlines. |
| **Lossless Original Photos &amp; Wall Picker** | Sends uncompressed full-resolution photos and enables 4-surface Wall/Comment Google Photos picking. |
| **Metered Network Photo Rules** | Prefer original photos on unmetered Wi-Fi and restore app defaults on cellular. |
| **MicroG Dynamite Google Maps Location Bridge** | Routes Zalo's in-app location sharing map cleanly through 16KB-page-size crash-safe MicroG Dynamite Google Maps or an optional custom Google Maps API key (no MicroG required).<br><sub>Options: Custom Google Maps API key</sub> |
| **MicroG-RE Drive Backup, OAuth, Intervals &amp; Media Age** | Restores Google Drive backup UI, bridges Drive tokens &amp; OAuth consent cleanly through MicroG-RE, bypasses Drive Contacts permission nags, unlocks 1h/3h/6h/12h intervals, and removes cloud media age cutoffs. |
| **My Cloud PIN Lock, 10-Chat &amp; Share Pinning** | Unlocks My Cloud PIN protection, raises pinned-chat limit to 10, and pins favorite chats at top of Share/Forward sheet. |
| **Non-Root Fast Push Accelerator &amp; Keep-Alive** | Optional FCM wake budget, bounded reconnect delay, and a separately controlled Keep-Alive service. |
| **Notification Burst Cooldown &amp; History Log** | Adds 500-entry offline notification history log and burst cooldown throttling. |
| **Notification Quick Mark-Read, Promo &amp; Stranger Filter** | Adds 1-tap Mark as Read directly on notifications, silences OA promo blasts, and controls stranger message alerts. |
| **OLED Night Comfort Dimmer &amp; 120Hz Refresh Lock** | Adds a touch-through OLED night and warm amber dimmer, plus a preferred refresh rate up to the display's supported maximum. |
| **Official Accounts &amp; zStyle Blocker** | Hides Official Accounts &amp; zStyle boxes from Messages with per-OA VN Bank/EVN allowlist support. |
| **Offline Chat Image Text Search** | Search recent chat images with the installed recognition engine and optional additional scripts. |
| **Offline HTML/TXT Chat History Exporter** | Exports complete Zalo conversation transcripts cleanly to offline HTML and plain-text archives via Android SAF. |
| **Offline VietQR Invoice, Bill Splitter &amp; Entity Studio** | Generates scannable VietQR Invoice PNG cards (45+ VN NAPAS banks, CRC-16), Group Bill Splitter, Multi-Photo A4 PDF Binder, Zero-Perm Calendar Meeting Extractor, and Chat Entity Extractor (VN STK/Phones/Couriers). |
| **On-Device Image OCR, QR Scanner &amp; Media Inspector** | Extracts Vietnamese/English text and scans QR/VietQR codes offline from chat images, and inspects resolution, file size, EXIF camera metadata, and GPS risk live on photos &amp; videos. |
| **Passcode Relock Grace Timer** | Configures background relock grace intervals before re-prompting for biometric/PIN lock. |
| **Per-Contact Call Auto-Record &amp; Auto-Mute** | Confirm recording by contact. Optionally request mute after connection for listed foreground voice or video calls. Initial audio may be heard. |
| **Per-Conversation Notifications &amp; Inbox Typing** | Separates message notifications into per-conversation stacks and displays live typing indicators directly on inbox conversation rows. |
| **Personal Maps SDK Credential** | Set an Android-restricted Maps SDK key in the patched manifest. The key is visible in the APK. (requires option)<br><sub>Options: Android-restricted Maps SDK key</sub> |
| **PrismGlass AGSL Nav Dock, Chat &amp; Context Menu** | Renders Cauchy-dispersion PrismGlass refractive glass across the navigation dock, chat chrome, and conversation context menus, plus an opt-in Full-Bleed iOS 26 Floating Glass mode. |
| **Pro Camera &amp; 1080p Video Capture** | Upgrades Camera2/CameraX capture JPEG quality (95%/100% Pro Lossless) and unlocks 1080p/60fps video uploads. |
| **Protected Chat Screenshot &amp; Copy Freedom** | Adds opt-in screenshot, screen recording, forwarding, and copy freedom in protected conversations. |
| **Punycode Anti-Phishing &amp; Link Redirect Sandbox** | Detects Punycode/IDN/VNeID/VN-Bank lookalike scam links with SSRF-safe HEAD preview, interactive redirect chain sandbox, and URL tracker stripping. |
| **Pure-Java 1:1 &amp; Group Voice/Video Call Recorder** | Records 1:1 and group voice/video calls cleanly in AAC/Opus/H.264/HEVC using 100% pure-Java MediaMuxer, plus per-contact Call Recordings history in the Messages long-press menu &amp; Chat Info filtered by direction and time. |
| **Quiet Reaction Picker** | Experimental. Hides the Choose reaction hint, with an option to also hide the Edit favorites hint.<br><sub>Options: Keep the Edit favorites hint</sub> |
| **Read-Only Composer Lock, Custom TTL &amp; E2EE** | Locks the message input box on chosen announcement/work chats, unlocks flexible disappearing message timers (10s–7d), and enables End-to-End Encryption controls across supported chats. |
| **Readable Chat Resume Button** | Experimental. Gives the native chat resume action a larger touch area and room for larger text. Select when patching. |
| **Readable Mention Jump Buttons** | Makes the existing mention jump buttons easier to read and tap. Select when patching. |
| **Readable Photo Selection Count** | Experimental. Scales the selected-photo count and opens the native preview from that count in the chat gallery. |
| **Recents Shield, Message Blur &amp; Lockscreen Redactor** | Blanks Zalo previews in Android Recents, adds 1-tap shoulder-surfing Message Privacy Blur, and redacts lockscreen previews. |
| **Rich Text Toolbar, Inline VN Calculator &amp; Quick Replies** | Adds Markdown/Rich Text toolbar (Aa), inline Vietnamese money/math calculator (=150k*3+30k + 1-tap VietQR), uncapped quick replies, and expandable input lines. |
| **Scheduled Message Queue &amp; Birthday Auto-Sender** | Type /hen followed by text to schedule a local draft once, daily or yearly. Review with /hen in the same chat and send manually. |
| **Sculpted Glass Chat Controls** | Add a gradient rim to glass chat controls. Includes the navigation glass renderer. |
| **Side-by-side app clone** | [Opt-In] • Isolated ARM64 Zalo clone package (com.zing.zalo.clone) with custom label so you can run a second account beside stock Zalo (requires option)<br><sub>Options: Clone package name, Clone app name</sub> |
| **Smart Media &amp; Cache Auto-Purge** | Review old internal cache files and their size before confirming deletion. No unattended deletion. |
| **Smartwatch Call Notice &amp; Bluetooth Audio Guard** | Enhances incoming call notifications with clean caller identity for smartwatches and blocks automatic Bluetooth audio route hijacking during speakerphone calls. |
| **Stealth Hidden Chat Search &amp; Biometric Shield** | Authenticate before opening bookmarks. Hide locked conversations in recent suggestions, contact results and compact message results. |
| **Stealth Story Viewer, Online Status &amp; Peek** | Views stories &amp; online status privately and adds Read-Only Peek &amp; Pop chat preview without triggering read receipts. |
| **Sticker/GIF Saver, Hidden Packs &amp; Compact Tray** | Saves stickers &amp; GIFs, shares hidden sticker packs, disables sticker autoplay &amp; suggestion clutter, and compacts the sticker tray. |
| **Timeline, Stories, zCloud &amp; UI Clutter Blocker** | Hides Stories bar, Feed Video &amp; ZVideo tab, disables video autoplay &amp; precache reload, holds stories at end, stops auto-sharing profile updates, and strips friend cards, tooltips, zCloud prompts, Birthday Hub &amp; Discovery dots. |
| **True-Black OLED Static Theme** | [Opt-In] • Static resource-level True-Black #000000 dark mode backgrounds with subtly lifted sheets/bubbles and optional pure-black call screen |
| **Unfriend &amp; Group Leave Protection** | Adds two-tap confirmation protection before unfriending a contact or leaving a group. |
| **VN Notification Keyword Rules &amp; @All Mute** | Adds Work-Hours Quiet Schedule with VIP/call bypass, Vietnamese diacritic-insensitive alert rules, and Group @All mute. |
| **Video Call Beauty, Rotation, Volume Boost &amp; HUD** | Adds GPU Bilateral Video Call Beauty Studio (6 presets, 5 sliders), smooth landscape rotation, live Wi-Fi/4G/5G call network quality HUD, earpiece/speaker volume boost, and silences Call-Ended toasts. |
| **Video Call Speaker Volume Fix** | [Opt-In] • Hardware workaround re-applying speaker audio routing after video call connect for devices with low speaker volume |
| **Visible Profile Image Export** | Confirm a local copy of a displayed avatar or cover. Protected windows are excluded. |
| **Voice Note Mic Gain &amp; Noise Gate DSP** | Trim downloaded voice notes, adjust gain, gate quiet samples and preview a 16 kHz AAC copy before saving. Does not process the live microphone. |
| **Wristwatch Video Speaker Routing** | Prefer the phone speaker when the only external call route is an identified watch. |
| **Zalo Core &amp; Aurora Hub** | [11 Features] • ARM64 ELF64 Native Signature Fix • Aurora v7.0 Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode • Live Hook Health &amp; Crash Flight Recorder • Opt-In Aurora Update Radar • Portable .kxprof Backup • Safe Category-Scoped Cache Sweeper • Chat Media Cache Breakdown • Optional Dev Tools Menu<br><sub>Options: Feedback gateway URL</sub> |
| **Zalo custom app name** | [Opt-In] • Customizes Zalo's home-screen launcher display name (e.g. Zalo Aurora) without cloning the package (requires option)<br><sub>Options: Launcher app name</sub> |
| **Zero-Telemetry, Background Trackers &amp; QoS Blocker** | Strips Advertising ID &amp; Firebase Crashlytics, silences background GPS/WebView/MainTab/Timeline/QoS trackers and ZaloSDK preload wakeups, and blocks Zalo QoS tracking endpoints. |

---
