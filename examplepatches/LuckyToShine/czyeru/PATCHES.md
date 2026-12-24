<div align="center">

<a href="README.md"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-compact-dark.svg"><img src=".github/assets/banner-compact-light.svg" alt="Crazy Erudite Patches" width="360"></picture></a>

</div>

# <img src=".github/assets/icon-patches.svg" width="32" height="32" align="top" alt=""> Patches list

Every patch in Crazy Erudite Patches, by app, with its description and options. To install them, see [How to use these patches](README.md#-how-to-use-these-patches) in the README.

<!-- The release workflow rewrites everything between PATCHES_START and PATCHES_END from patches-list.json. Edit outside the markers. -->
<!-- PATCHES_START EXPANDED -->
> **[v1.17.0](https://github.com/LuckyToShine/czyeru/releases/tag/v1.17.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;223 patches total
<details open>
<summary>📦 Simple Time Tracker&nbsp;&nbsp;•&nbsp;&nbsp;14 patches</summary>
<br>

**🎯 Supported versions:**

| 1.62 | 1.60 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AMOLED dark theme](#amoled-dark-theme) | Replaces dark-mode grey backgrounds, dialogs, bottom sheets, and system bar scrims with true AMOLED black. | • Card and dialog surface color<br>• Activity card brightness in dark mode |
| [Custom font](#custom-font) | Replaces the app font with your own .ttf or .otf file. | • Font file |
| [Custom icons](#custom-icons) | Adds custom vector (.xml, .svg) and full-color image (.png, .webp) icons from Android/data/com.razeeman.util.simpletimetracker/files/custom_icons to the icon picker with filename search. |  |
| [Expanded activity palette](#expanded-activity-palette) | Adds 12 OLED neon, pastel, and dark slate swatches to the activity color picker. |  |
| [Hide Rate Us](#hide-rate-us) | Removes the Rate Us Play Store row from Settings while keeping version and feedback entries. |  |
| [Material 3 bottom sheets](#material-3-bottom-sheets) | Gives bottom sheets 28dp Material 3 top corners and a drag handle in place of the chevron. |  |
| [Material 3 navigation pill](#material-3-navigation-pill) | Draws a Material 3 pill behind the selected tab of the main navigation bar, at the top or the bottom. |  |
| [Material You](#material-you) | Wallpaper colors on Android 12+ (including dialogs, charts, notifications and the splash screen), Material 3 components and expressive shapes. Each part except the splash color can be turned off in Settings > Morphe. |  |
| [Material You widgets](#material-you-widgets) | Wallpaper colors and the launcher's corner radius for the home screen widgets on Android 12+. |  |
| [Morphe settings](#morphe-settings) | Adds a Morphe row to Settings, in place of Rate Us, to turn the theme patches on and off. |  |
| [Readable text on bright colors](#readable-text-on-bright-colors) | Turns activity card text black when the card color is too bright for white text. |  |
| [True activity colors](#true-activity-colors) | Shows activity colors exactly as picked in dark mode instead of dimming them to 80% brightness. |  |
| [Use system emojis](#use-system-emojis) | Removes the bundled 10.8 MB Noto Color Emoji font and uses your phone's system emojis. |  |
| [Wallpaper colors in color picker](#wallpaper-colors-in-color-picker) | Adds a row of 9 wallpaper colors to the activity color picker on Android 12+. A picked color is saved as a fixed color and does not change with later wallpapers. |  |

</details>

<details open>
<summary>📦 TikTok&nbsp;&nbsp;•&nbsp;&nbsp;172 patches</summary>
<br>

**🎯 Supported versions:**

| 48.3.2 | 48.1.3 | 48.0.2 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AMOLED dark theme](#amoled-dark-theme) | Makes TikTok's dark mode backgrounds pure black, or a dark color you pick in this patch's options. Black lets OLED screens switch those pixels off. Light mode doesn't change. | • Dark background color |
| [Accent color](#accent-color) | Swaps the red of TikTok's main buttons and red text for blue, green, purple, orange, teal or a color code you type in this patch's options, or for the color of the phone's wallpaper theme on Android 12 and up. Unread dots and counts change with it. Warnings stay red, and so can icons with the red drawn in. The feed's like heart and save bookmark can take colors of their own. It's built in while patching, so only patching again without it undoes it. | • Accent color<br>• Like color<br>• Save color<br>• Follow the wallpaper |
| [Account cleanup](#account-cleanup) | Adds Remove all reposts, Remove all likes, Clear Favorites, Remove all comments, Remove selected comments and Unfollow accounts that don't follow you back to Hushfeed settings > Privacy. Each one takes items off your account one at a time through TikTok's own requests, with a pause between them, and stops on the first error. A switch there also lets one tap remove a video from your own Liked videos, Favorites or Reposts. |  |
| [Advanced downloads](#advanced-downloads) | Adds more ways to save: pick the video quality, save full-size photos, the sound on its own or a photo post as one video, hold a profile picture or story to save it, save a story, a video's cover or a mini drama's episodes from the share sheet, put a save button on the video, and pick videos on a profile grid to save in one run (or delete your own picked posts). Starts off. Turn it on in Hushfeed settings > Downloads. The save button's switch is in Feed screen > Buttons on videos. |  |
| [Allow Duet and Stitch](#allow-duet-and-stitch) | Shows the Duet and Stitch buttons on videos whose creator turned them off, so you can still make one, and Add to Story in the share sheet and on stories when the creator turned off content reuse. TikTok may still refuse some videos or the upload. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Already saved marks](#already-saved-marks) | Puts a check mark on collections that already hold the video, in the save sheet and the quick-save popup. Uses your last favorites scan. On by default. Turn it off in Erudite settings > Collections. |  |
| [Always show publish date](#always-show-publish-date) | Always shows the publish date in video author information. Thanks to lyyako for the original implementation. |  |
| [Always upload in HD](#always-upload-in-hd) | Posts every video you upload in HD, as if you'd turned on TikTok's own HD upload setting each time. Videos TikTok doesn't count as high quality post as usual. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [App lock](#app-lock) | Asks for your fingerprint, face or PIN before TikTok opens, and again when you come back after a time you pick, so nobody else can open it on your phone. Starts off. Turn it on in Hushfeed settings > Privacy. |  |
| [Automatic video advance](#automatic-video-advance) | Moves on to the next video by itself when one ends, so you can watch hands-free. It can also turn on TikTok's auto scroll in search results. Starts off. Turn it on in Hushfeed settings > Playback. |  |
| [Block P2P video relay](#block-p2p-video-relay) | Removes the files TikTok uses to pass videos on to other viewers through your phone's internet connection. The app gets about 4.5 MB smaller. It's built in while patching, so only patching again without it brings them back. |  |
| [Block author button](#block-author-button) | Adds a button on videos to block the creator in one tap, with undo. Also adds the pause switches (comments, returning to the app, first video, keep paused). Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Block contact list access](#block-contact-list-access) | Gives TikTok an empty contact list when it tries to read your phone's contacts, so it can't use them to suggest friends. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Block installed app scanning](#block-installed-app-scanning) | Gives TikTok an empty list when it asks which apps are on your phone, so it learns less about you. Opening another app from TikTok still works. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Block popups](#block-popups) | Lets you stop TikTok's popups, like friend suggestions and offers. Each one joins a checklist after it first appears, and once ticked it won't come back. Sign-in, age and verification screens are never blocked. Starts off. Turn it on in Hushfeed settings > Feed screen. |  |
| [Block sound on sound pages](#block-sound-on-sound-pages) | Adds a Block sound button under Save on a sound's page, the one the spinning record on a video opens, so you can skip every video using that sound from the sound itself. Needs Feed filter. On by default. Turn it off in Hushfeed settings > Feed screen. |  |
| [Block suggested video notifications](#block-suggested-video-notifications) | Stops TikTok's "Videos you might like" notifications about popular videos it picked for you. Messages, comments, likes and posts from people you follow still come through. On by default. Turn it off in Erudite settings > Inbox. |  |
| [Camera and microphone indicator](#camera-and-microphone-indicator) | Shows a small mark in the top corner while TikTok is using the camera or microphone, so you always know when it is. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Change app name](#change-app-name) | Shows a name you choose under the app icon, so the patched TikTok is easy to tell apart from another copy. Type the name in this patch's options. Inside the app it still says TikTok. | • App name |
| [Collection card video count](#collection-card-video-count) | Shows how many videos a collection has in the top corner of its card on the Collections page, in two and three column grids. On by default. Turn it off in Erudite settings > Collections. |  |
| [Collection picker search](#collection-picker-search) | Adds an option to show a search bar on the sheet where you pick the collection for a saved video, so you do not have to scroll through every collection. |  |
| [Collection videos search](#collection-videos-search) | Adds an option to show a search bar inside a collection that filters loaded videos by description or creator. |  |
| [Comment send fix](#comment-send-fix) | Fixes comments that TikTok sometimes drops without any message, so the comment you send actually posts. Works as soon as you patch it in, with no switch. |  |
| [Comment sort controls](#comment-sort-controls) | Exposes TikTok's native full comment-sort sheet, including its hot, time, media, and creator modes, instead of relying on rollout gates. |  |
| [Comment tools](#comment-tools) | Hides comments with words you pick or from accounts you pick, and adds a search box for a video's comments. It can also make links tappable and show poll results before you vote. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Confirm feed interactions](#confirm-feed-interactions) | Asks for a second tap before Follow, a like, or a quick repost goes through, so a stray tap doesn't count. Starts off. Turn it on in Hushfeed settings > Feed screen. |  |
| [Copy bio and IDs](#copy-bio-and-ids) | Lets you long-press a bio to copy it and adds share sheet buttons that copy a display name, username, user ID or video ID. On a profile card inside a LIVE room, long-press the bio or the name to copy it, long-press the username for the user ID, or tap the copy mark by the username. On by default. Turn it off in Erudite settings > Hushfeed features. |  |
| [Copy comments without username](#copy-comments-without-username) | Copies only the comment text without including the creator's username. |  |
| [Create stickers](#create-stickers) | Adds a Create button to the Saved page of the comment sticker panel. Pick a photo and it turns into one of your saved stickers. Make sticker in a video's share sheet opens TikTok's sticker editor for any video, or uses its cover when the editor can't open. Profiles that have stickers keep their Stickers tab, and it opens their sticker sets. Works as soon as you patch it in, with no switch. |  |
| [Custom collection covers](#custom-collection-covers) | Hold a collection's card to put your own picture on it. The picture stays on this phone. On by default. Turn it off in Erudite settings > Collections. |  |
| [Custom launcher icon](#custom-launcher-icon) | Gives TikTok's home screen icon a themed version that takes your wallpaper's color on Android 13 and up. The options can also make it black, plain, Material You, any background color or your own picture. Only patching again without it puts the old icons back. | • Icon style<br>• Icon background color<br>• Icon picture |
| [Custom offline videos limit](#custom-offline-videos-limit) | Adds a custom entry to TikTok's offline videos menu with a configurable limit from 1 to 1000 videos. |  |
| [Default collection](#default-collection) | Hold one of your collections and choose "Save new favorites here" to also save every new favorite there. Off until you turn it on in Erudite settings > Collections and choose a collection. |  |
| [Device privacy guard](#device-privacy-guard) | Stops TikTok reading what you copied and gives it a blank advertising ID. Can also hide a VPN connection and root status with details about root tools, and give TikTok a new device identity. Each switch starts off in Erudite settings > Privacy. Changing Hide root needs a restart. |  |
| [Diagnostic tools](#diagnostic-tools) | Adds diagnostic logging, crash capture, reports, and an optional rolling feed debugger. |  |
| [Disable login requirement](#disable-login-requirement) | Removes TikTok's mandatory login gate from supported flows. |  |
| [Disable long-press quick share](#disable-long-press-quick-share) | Keeps long-pressing Share from opening TikTok's quick-share interaction. |  |
| [Disable long-press repost](#disable-long-press-repost) | Keeps holding Like from opening TikTok's repost action. |  |
| [Disable screen capture detection](#disable-screen-capture-detection) | Disables capture detection and secure-window screenshot protection, including Circle to Search blocking. |  |
| [Disable telemetry](#disable-telemetry) | Stops TikTok sending usage statistics and crash reports to TikTok and the tracking services it uses, so less of what you do in the app leaves your phone. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Double-tap controls](#double-tap-controls) | Lets a double tap on a video do nothing, like or unlike it, open its comments, copy the video or sound link, find the sound on YouTube Music or open search, instead of only liking it. Each corner of the video can get its own action too. Starts off. Pick an action in Erudite settings > Hushfeed features. |  |
| [Download a collection](#download-a-collection) | Adds a button inside a collection that downloads up to 200 of its videos, one by one with pauses. On by default. Turn it off in Erudite settings > Collections. |  |
| [Downloads](#downloads) | Adds watermark-free downloads, video quality selection, comment sticker saving, configurable folders, and filename templates. |  |
| [Enable Live search](#enable-live-search) | Shows TikTok's search entry in the Live drawer where supported. |  |
| [Enable non-personalized search](#enable-non-personalized-search) | Uses TikTok's non-personalized search mode instead of its saved account choice. |  |
| [Enable voice comments](#enable-voice-comments) | Enables TikTok's native voice-comment recording and publishing entry points. |  |
| [Expand activity list](#expand-activity-list) | Shows the whole Activity and New followers lists in the Inbox, so you don't have to tap View all. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Export a collection](#export-a-collection) | Adds Export to the menu you get by holding a collection card. It saves that collection to Downloads as a CSV or JSON file, read live, or from the last favorites scan when TikTok does not answer. |  |
| [Export your favorites](#export-your-favorites) | Adds a button in Erudite settings > Collections that saves your scanned favorites to Downloads as a CSV or JSON file. |  |
| [Favorite playlists grid](#favorite-playlists-grid) | Adds an option to show favorite playlists in a 3-column 8pt grid with square covers. |  |
| [Favorite playlists search V1](#favorite-playlists-search-v1) | Adds an option to show a search bar on the favorite playlists page that instantly filters your playlists by name, loading the remaining pages in the background while you search. |  |
| [Favorites rate limit retry](#favorites-rate-limit-retry) | Adds an option to queue favorites TikTok refuses with "You're adding to Favorites too fast" and save them automatically once TikTok allows it, also after the app is restarted. |  |
| [Favorites search](#favorites-search) | Turns on TikTok's own search for your favorite videos, which TikTok only gives to some accounts. On by default. Turn it off in Erudite settings > Collections. |  |
| [Feature Gate Lab](#feature-gate-lab) | Adds a menu for viewing and overriding supported TikTok feature flags and configuration values. |  |
| [Feed filter](#feed-filter) | Hides feed ads, TikTok Shop items, livestreams, stories, photo posts, and videos outside configured view or like ranges. |  |
| [Feed tab navigation](#feed-tab-navigation) | Controls which loaded top and bottom navigation tabs remain visible, blocks newly added tabs when requested, and can hide the Tako AI bubble. |  |
| [Feed text sizes](#feed-text-sizes) | Lets you make video descriptions, creator names and post dates bigger or smaller, or give them a color and a backdrop, so they're easier to read. Starts off. Pick them in Hushfeed settings > Feed screen. |  |
| [Find duplicates](#find-duplicates) | Adds a button in Erudite settings > Collections that lists scanned videos that are in two or more collections. It never removes anything. |  |
| [Fit the video to the screen](#fit-the-video-to-the-screen) | Shows the whole video instead of cutting off its sides on folding phones, squarer screens and split screen, and fits photo slideshows whole on squarer screens. Four more switches cover the whole screen instead. One crops the video, one stretches it, one does a little of each and one keeps the middle at its own shape and stretches only the top and bottom. Starts off. Turn it on in Hushfeed settings > Playback. |  |
| [Fix Google login](#fix-google-login) | Restores Google account sign-in after patching. |  |
| [Fix Spotify login](#fix-spotify-login) | Makes Add to Spotify work in the patched app. The Spotify app turns down a patched TikTok, so you sign in on Spotify's own page instead. Works as soon as you patch it in, with no switch. |  |
| [Foldable split comment view](#foldable-split-comment-view) | Forces TikTok's tablet-style split layout (video beside comments instead of a bottom sheet) once the screen is at least as wide as a configurable threshold, for foldables TikTok doesn't already recognize as tablet-class. |  |
| [Force show Auto scroll](#force-show-auto-scroll) | Adds a setting that bypasses TikTok's rollout gates for its native Auto scroll action on supported videos. |  |
| [Freeze TikTok's experiments](#freeze-tiktok-s-experiments) | Lets you keep the settings TikTok's servers sent it so far. TikTok tests new layouts and features on people by sending new ones all the time, and with this on it ignores them. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Ghost mode](#ghost-mode) | Stops TikTok telling people you viewed their story or profile, or that you're typing. What TikTok already recorded stays. Each of the three has its own switch under it, and separate ones hide your online status, let you watch LIVEs unseen and keep your likes on the phone. Starts off. Turn it on in Hushfeed settings > Privacy. |  |
| [Group likes per comment](#group-likes-per-comment) | Shows one row in the Inbox's Likes list for each comment or video people liked, with everyone counted, instead of a new row every few likes. Starts off. Turn it on in Hushfeed settings > Inbox. |  |
| [Hide AI content](#hide-ai-content) | Hides posts marked as AI-generated or AI-modified by TikTok or their creators. Unmarked AI content may still appear. |  |
| [Hide CAPTCHA popups](#hide-captcha-popups) | Adds a default-off setting to hide browsing and LIVE puzzle dialogs while preserving login and account verification. |  |
| [Hide FYP unpersonalized slop videos](#hide-fyp-unpersonalized-slop-videos) | Hides certain batches of unpersonalized slop posts that appear in your For You feed. |  |
| [Hide Play Store update offer](#hide-play-store-update-offer) | Stops the Play Store offering to swap the patched TikTok for the store version. The catch: a build with a lower version number won't install over it, and uninstalling to go back can erase TikTok's data on your phone. |  |
| [Hide already seen videos](#hide-already-seen-videos) | Remembers the videos you've watched and hides them when the feed sends them again, so you only see new ones. It can also keep a watch history you can search and reopen videos from. Both stay on your phone. Starts off. Turn them on in Hushfeed settings > Feed filter. |  |
| [Hide comment popup ads](#hide-comment-popup-ads) | Stops the brand animation that pops up over the comments when someone types a word or emoji an advertiser paid for. Starts off. Turn it on in Hushfeed settings > Comments. |  |
| [Hide feed LIVE button](#hide-feed-live-button) | Adds an option to hide the LIVE button at the top left of video feeds. |  |
| [Hide feed follow button](#hide-feed-follow-button) | Adds an option to hide the + follow button below creator avatars in video feeds. |  |
| [Hide feed save button](#hide-feed-save-button) | Adds an option to hide the save/favourites button from video feeds. |  |
| [Hide feed search button](#hide-feed-search-button) | Adds an option to hide the search button at the top right of video feeds. |  |
| [Hide floating promotions](#hide-floating-promotions) | Removes floating promotional badges, coin icons, and timer banners from the Home feed. |  |
| [Hide inbox items](#hide-inbox-items) | Lets you hide Inbox rows you don't use, like message requests, TikTok Shop, the stories row and the On this day memory in it, plus call buttons and sticker suggestions in chats. Each has its own switch, and kinds of notification you pick, like LIVE or system notices, can stay out of the Inbox. Also offers search in loaded Activity notifications and TikTok's Main, Requests, Unread and Starred tabs on any account, a way to rebuild message search, room to pin more than 5 chats, the time under each chat message and a way to keep your place in a chat you scrolled up in. Starts off. Turn it on in Hushfeed settings > Inbox. |  |
| [Hide inbox stories](#hide-inbox-stories) | Hides the row of stories at the top of the Inbox. It uses the same switch as Hide inbox items. Starts off. Turn it on in Hushfeed settings > Inbox. |  |
| [Hide profile shortcuts](#hide-profile-shortcuts) | Hides the shortcuts you pick from the row under a profile's bio, like TikTok Studio or Your orders, and the profile tabs you pick, like Reposts or Liked videos, with the tabs that stay in your order. It can hide the Thoughts bubble, the Add bio prompt and the tip bubbles on your own profile, plus Balance and the TikTok Minis icons in your profile's menu. It can also turn Thoughts on for accounts TikTok left out. Starts off. Turn it on in Hushfeed settings > App, then restart TikTok. |  |
| [Hide quick comment reactions](#hide-quick-comment-reactions) | Hides TikTok's exposed quick emoji row in supported comment inputs. |  |
| [Hide read receipts](#hide-read-receipts) | Stops TikTok telling people you've read their messages. Your own unread badges still clear as usual. Starts off. Turn it on in Erudite settings > Inbox. |  |
| [Hide search suggestions](#hide-search-suggestions) | Hides the searches TikTok suggests before you type, and can hide the search rewards banner. Your own search history stays. Starts off. Turn it on in Hushfeed settings > App. |  |
| [Hide sound page buttons](#hide-sound-page-buttons) | Adds a switch that hides Jam Sound and Use sound at the bottom of a sound's page, the one the spinning record on a video opens. Off until you turn it on in Hushfeed settings > Feed screen. |  |
| [Hide suggested accounts](#hide-suggested-accounts) | Removes suggested-account cards from profile and inbox surfaces. Thanks to tymmesyde for the original implementation. |  |
| [Hide the launcher shortcuts](#hide-the-launcher-shortcuts) | Empties the menu that pops up when you press and hold TikTok's icon on your home screen. Tapping the icon still opens the app. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Hide the risk control CAPTCHA](#hide-the-risk-control-captcha) | Lets Hide CAPTCHA popups also skip the puzzle TikTok's account safety check raises while you're just browsing. SMS and two-step checks always show. It sits on TikTok's account checks, which is why it isn't picked for you. |  |
| [Hide video overlays](#hide-video-overlays) | Lets you hide clutter over videos, like the caption, the music line, buttons on the right, surveys and location labels, so you see more of the video. It can also make the music disc spin again or keep it still. Each has its own switch. Starts off. Turn it on in Hushfeed settings > Feed screen. |  |
| [Hold-and-slide 2x lock](#hold-and-slide-2x-lock) | Enables TikTok's native hold, slide down, and release gesture to lock 2x speed. |  |
| [In-app browser privacy guard](#in-app-browser-privacy-guard) | Stops websites you open in TikTok's built-in browser from reaching into the TikTok app. TikTok's own pages, like Watch history and checkout, keep working. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Inbox activity search](#inbox-activity-search) | Adds an option to show a search bar on the Activity notifications and New followers pages to filter by user, comment, or notification text. |  |
| [Keep a streak going](#keep-a-streak-going) | Sends a daily message you choose to people you pick, at a time you set, so your message streaks keep going on days you don't open TikTok. Starts off. Turn it on in Hushfeed settings > Inbox. |  |
| [Keep collections loaded](#keep-collections-loaded) | Adds an option to remember every collection you have loaded, so the collections page and the save sheet show them all right away instead of loading them page by page again. |  |
| [Keep playing in the background](#keep-playing-in-the-background) | Keeps the video playing when you leave TikTok or turn the screen off, with a notification to pause it. It can also start the video over when it ends. Handy for music and talks. If you only want it on some videos, a second switch adds TikTok's own row to the long-press menu. Starts off. Turn it on in Hushfeed settings > Playback, then restart TikTok. |  |
| [Keep pulled sounds](#keep-pulled-sounds) | Plays the sound on videos TikTok muted for copyright or because of where you live. TikTok may still say the sound isn't available. Starts off. Turn it on in Erudite settings > Playback. |  |
| [Keep recent stickers](#keep-recent-stickers) | Adds Recently used above Saved in the comment sticker panel, with the last stickers you sent, and keeps it when you close and reopen the app. Works as soon as you patch it in, with no switch. |  |
| [Keep the Favorites tab](#keep-the-favorites-tab) | Keeps the Favorites tab and your saved videos on your profile when TikTok tries out a version of the app that hides them, and makes the collections popup you get by holding the Favorites button dark when TikTok is. Both are on by default. Turn them off in Erudite settings > Hushfeed features. |  |
| [Keep the app language](#keep-the-app-language) | Lets you keep the language you picked in TikTok's own settings. When TikTok starts and decides the phone's language changed, it drops that pick and follows the phone, which can leave it in the wrong language after a reboot. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Keep the next videos in full screen](#keep-the-next-videos-in-full-screen) | From most pages, TikTok's full screen view opens with only the video you were on, so there's nothing to swipe to and it can't move on by itself. This brings the videos after it along. Starts off. Turn it on in Hushfeed settings > Playback. |  |
| [Keep the screen's brightness in the camera](#keep-the-screen-s-brightness-in-the-camera) | Stops TikTok from turning your screen brighter while you film, edit or post a video. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Keep the screen's refresh rate](#keep-the-screen-s-refresh-rate) | Stops TikTok slowing your screen down to the video's frame rate, so scrolling stays smooth on 90 or 120 Hz phones. TikTok doesn't ask on every phone, and where it doesn't, this changes nothing. Starts off. Turn it on in Erudite settings > Playback. |  |
| [Keep unsent messages](#keep-unsent-messages) | Keeps a message in your chat when the other person unsends it, instead of removing it, and can mark it as unsent. A button removes the kept messages. Messages you unsend yourself are still removed. Starts off. Turn it on in Hushfeed settings > Inbox. |  |
| [LIVE controls](#live-controls) | Stops a LIVE in the feed from opening by itself after a countdown. It can show a LIVE's exact viewer count and battle scores instead of rounded ones, offer a quality choice and clear screen in more LIVE rooms, hide the chat that scrolls over a LIVE, keep your quality pick after TikTok restarts, and line up the LIVEs you swipe to after one from the Following row in that row's order. Starts off. Turn it on in Hushfeed settings > Playback. It also keeps a LIVE in the feed from showing the Service+ row of the LIVE before it (or hides that row altogether), can hide the AI summary on LIVE previews, and can add a Record button to a LIVE room that saves what you watch from when you tap it. |  |
| [Lift text length limits](#lift-text-length-limits) | Lets you write longer comments, repost notes and bios than the app normally allows. TikTok can still refuse one that's too long. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Liked videos search V1](#liked-videos-search-v1) | Adds an option to show a search bar on the liked videos page that instantly filters your liked videos by description or creator, loading the remaining pages in the background while you search. |  |
| [Liked videos search V2](#liked-videos-search-v2) | Liked videos search V1 plus an experimental server search: each query also asks TikTok's server for matching liked videos, so videos that have not loaded yet show up right away. Falls back to V1 when the server does not return your liked videos. |  |
| [Load all saved stickers](#load-all-saved-stickers) | Loads every sticker you saved in one go when you open the sticker panel, instead of the first 100. Works as soon as you patch it in, with no switch. |  |
| [Location access governor](#location-access-governor) | Gives TikTok no location when it asks, so it can't see where you are from your phone's location services. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Long-press controls](#long-press-controls) | Lets a long press on a video like it, open the comments, copy the link, save the sound or the frame on screen, name the song with Shazam, or set a sleep timer, and can give a creator's videos For You's full long-press menu. Starts off. Pick an action in Hushfeed settings > Feed screen. |  |
| [Look like the store app](#look-like-the-store-app) | Makes the patched app answer TikTok's checks as if it came from the Play Store, which can help when follows or likes undo themselves. TikTok has other checks, so it may not be enough. On once picked. Turn it off in Hushfeed settings > App. |  |
| [Mute feed videos](#mute-feed-videos) | Mutes feed videos without changing your phone's volume, so music from another app keeps playing. You can also add a mute button on videos, or keep the sound and let other apps play until a video starts and after you leave it. Starts off. Turn it on in Hushfeed settings > Playback. |  |
| [Network proxy](#network-proxy) | Sends TikTok's feed, search and comments through a proxy server you set up. Videos and LIVEs still load directly, and so do Hushfeed's own saves and short-link lookups. HTTP and SOCKS5 both work, with or without a password. Other apps aren't affected. Starts off. Turn it on in Hushfeed settings > Region, then restart TikTok. |  |
| [Not interested button](#not-interested-button) | Adds a button on videos that tells TikTok you're not interested in one tap, so it can show you fewer like it. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Notification controls](#notification-controls) | Lets you turn off new follower notifications and streak reminders, which TikTok has no switch for, or turn off TikTok's notifications altogether. Starts off. Turn it on in Hushfeed settings > Inbox. |  |
| [Open external links directly](#open-external-links-directly) | Opens profile and story website links in the system browser instead of TikTok's in-app browser. Thanks to lyyako for the original implementation. |  |
| [Open the comments at full height](#open-the-comments-at-full-height) | Opens the comment sheet at the full height of the screen instead of part way up. Starts off. Turn it on in Hushfeed settings > Comments. |  |
| [Picture-in-picture](#picture-in-picture) | Keeps the video playing in a small window when you leave TikTok, so you can keep watching while you use other apps. Starts off. Turn it on in Hushfeed settings > Playback. |  |
| [Pin collections](#pin-collections) | Hold a collection's card on the Collections page to pin or unpin it. Pinned collections come first on that page, the save sheet and the quick-save popup. On by default. Turn it off in Erudite settings > Collections. |  |
| [Play SDR instead of HDR](#play-sdr-instead-of-hdr) | Plays the normal version of HDR videos, so your screen doesn't suddenly jump to full brightness. Starts off. Turn it on in Erudite settings > Playback. |  |
| [Play original audio](#play-original-audio) | Plays videos and mini dramas with their original audio instead of TikTok's AI dub in your app language. Captions and translations stay as they are. Starts off. Turn it on in Erudite settings > Playback. |  |
| [Playback quality](#playback-quality) | Lets you choose the video quality, like highest, lowest or 720p, and set a lower quality for mobile data to use less data. Starts off. Pick a quality in Hushfeed settings > Playback. |  |
| [Playback speed](#playback-speed) | Enables playback-speed controls for all videos and remembers the selected speed between videos. |  |
| [Prefer H.264 playback](#prefer-h-264-playback) | Plays videos in an older format your phone decodes more easily, which can help older phones play smoothly and run cooler. Videos without it play as before. Starts off. Turn it on in Erudite settings > Playback. |  |
| [Profile background](#profile-background) | Opens TikTok's own profile background editor in Edit profile on accounts TikTok hasn't offered it to yet, and shows the backgrounds other profiles have set. TikTok's servers may still refuse to save one for such an account. Starts off. Turn it on in Hushfeed settings > App. |  |
| [Random collection video](#random-collection-video) | Adds a button inside a collection that opens a random loaded video. On by default. Turn it off in Erudite settings > Collections. |  |
| [Region spoof](#region-spoof) | Adds in-app controls for changing the region TikTok reads. |  |
| [Remember clear display](#remember-clear-display) | Remembers TikTok's clear-display state between videos. |  |
| [Remove LIVE extras](#remove-live-extras) | Removes the script for games inside LIVEs and turns off animated gift effects. It saves very little space. The catch: LIVE games and animated gifts may stop working. Co-hosting, joining a LIVE as a guest, invitations and battle scores aren't touched. |  |
| [Remove avatar rings](#remove-avatar-rings) | Takes the story and LIVE rings off profile pictures, so tapping a picture opens the profile instead of a story or LIVE. It can also open a LIVE creator's Story from their profile picture or their chat in the Inbox. Starts off. Turn it on in Hushfeed settings > Feed screen. |  |
| [Remove content credential and card scanner assets](#remove-content-credential-and-card-scanner-assets) | Removes TikTok's payment card scanner and content credential files, saving about 11 MB of storage. Anything in TikTok that needs them may stop working. Only patching again without it brings them back. |  |
| [Remove creation tools](#remove-creation-tools) | Removes two effects engine libraries TikTok doesn't load for the camera, effects, Retouch or the video editor, saving about 45 MB. Those all keep working. If a creation tool ever closes TikTok, repatch without this one. |  |
| [Remove unavailable favorites](#remove-unavailable-favorites) | Adds a button in Erudite settings > Collections that takes deleted and private videos out of your Favorites. It asks first, because this cannot be undone. |  |
| [Remove unused language packs](#remove-unused-language-packs) | Removes the app languages you don't list in this patch's options, saving up to about 26 MB of storage. English is always kept. With no list it keeps them all. Only patching again brings removed ones back. | • Languages to keep |
| [Remove voice tools](#remove-voice-tools) | Removes TikTok's speech recognition files, saving about 16 MB of storage. The catch: voice search, naming a song by listening, talking to TikTok's AI assistant and TikTok's music check on videos you post all stop working. Only patching again without it brings them back. |  |
| [Resource and battery governor](#resource-and-battery-governor) | Stops TikTok reading your phone's motion sensors, which it can use to identify your phone, and stops a background speed test that can use a lot of memory. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Resume videos after scrolling](#resume-videos-after-scrolling) | Continues supported videos from where playback stopped when returning after a scroll. |  |
| [Run beside the store app](#run-beside-the-store-app) | Lets a renamed copy of TikTok, made with Morphe's Clone app patch, sign in while the regular TikTok stays installed. It does nothing unless Clone app renamed the package. If Google sign-in fails in the copy, use email or phone. |  |
| [Sanitize sharing links](#sanitize-sharing-links) | Removes tracking parameters from TikTok links before they are shared. |  |
| [Scan favorites](#scan-favorites) | Adds a button that reads all your favorites and collections, with pauses, and remembers them on the phone. Runs only when tapped in Erudite settings > Collections. |  |
| [Settings](#settings) | Adds the Crazy Erudite Patches settings menu to TikTok. Supports TikTok 48.0.2, 47.6.3, 47.4.3 and 47.2.41. |  |
| [Share sheet modification](#share-sheet-modification) | Adds toggles and allow-lists for the video share sheet's "Send to", "Share via app", and "Video Actions" sections. |  |
| [Show author region](#show-author-region) | Shows the country a video was posted from next to the creator's name. Starts off. Turn it on in Hushfeed settings > Feed screen. |  |
| [Show commenter handle and region](#show-commenter-handle-and-region) | Shows a commenter's @username in place of their display name and the country their account is set to after the comment's time. It can also give each commenter's name a color of its own. Each starts off. Turn them on in Hushfeed settings > Comments. |  |
| [Show engagement rate](#show-engagement-rate) | Shows how many people liked, commented on, shared or saved a video compared with how many watched it, next to the creator's name. Starts off. Turn it on in Hushfeed settings > Feed screen. |  |
| [Show exact counts](#show-exact-counts) | Shows likes, comments and other counts as full numbers, like 1,234,567 instead of 1.2M. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Show follow status](#show-follow-status) | Shows on a profile whether that person follows you back, and marks accounts in your follow lists that don't. On by default. Turn it off in Hushfeed settings > App. Separate switches add the month an account was made and what changed on a profile since your last visit. Optional local counts and appearance controls apply to your own profile, and local edits to other people's profiles show only on this phone. |  |
| [Show seekbar](#show-seekbar) | Shows TikTok's native video seekbar where it would normally be hidden. |  |
| [Show seekbar thumbnail](#show-seekbar-thumbnail) | Shows TikTok's video preview thumbnail while dragging the seekbar. |  |
| [Skip content warnings](#skip-content-warnings) | Plays videos without the warning screen you'd have to tap through first, and can hide the Check sources and Check your sources banners. Starts off. Turn it on in Hushfeed settings > Feed screen. |  |
| [Skip passkey sign-in](#skip-passkey-sign-in) | Lets you sign in another way, like your password or a code by email or text, when TikTok wants a passkey. Password managers won't hand a passkey to a patched app, so that step can't finish here. With the switch on, TikTok treats your phone as one without passkeys. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Skip the splash ad](#skip-the-splash-ad) | Lets you stop the full-screen ad TikTok can show while it starts up. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Smaller text sizes](#smaller-text-sizes) | Adds three stops below the smallest size on TikTok's own Text size slider, for smaller text and more on screen. Starts off. Turn it on in Hushfeed settings > App, then pick a stop in Settings and privacy > Accessibility > Text size and restart TikTok. |  |
| [Sort collection videos](#sort-collection-videos) | Adds an option to sort the loaded videos inside a collection by oldest, most liked, longest or creator. Choose the order in Erudite settings > Collections. |  |
| [Sort collections](#sort-collections) | Adds an option to sort collections by recent activity (normal), by video count (most first), by reverse video count (fewest first) or by name (A–Z). |  |
| [Split activity list](#split-activity-list) | Shows the Inbox's Activity page as two lists, your newest comments on top and likes below, each scrolling on its own, with a bar between them that swaps them or hides the lower one. Starts off. Turn it on in Hushfeed settings > Inbox. |  |
| [Stay on the video in full screen](#stay-on-the-video-in-full-screen) | When a video ends in TikTok's full screen view, it stays on that video instead of moving to the next one. Swiping still moves on. Starts off. Turn it on in Hushfeed settings > Playback. |  |
| [Stop on-device AI profiling](#stop-on-device-ai-profiling) | Lets you stop TikTok's built-in AI engine from starting, so it doesn't get a copy of everything TikTok logs about your use. TikTok works as if the engine weren't there. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Stop recording watch history](#stop-recording-watch-history) | Stops TikTok adding the videos you watch to your Watch history. The catch: your views stop counting, and For You learns less about what you like. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Stop saving search history](#stop-saving-search-history) | Stops TikTok saving your new searches on your phone. Older searches stay until you delete them, and TikTok's servers may keep their own record. Starts off. Turn it on in Erudite settings > Privacy. |  |
| [Stop search autoplay](#stop-search-autoplay) | Stops videos in search results from playing by themselves. Each one shows its cover until you open it, so searching stays quiet. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Stop video looping](#stop-video-looping) | Stops videos at the end instead of replaying them. |  |
| [Story controls](#story-controls) | Lets a story replay when it ends instead of moving on, and keeps a photo story on screen until you tap or swipe. Starts off. Turn it on in Hushfeed settings > Playback. |  |
| [Subtitle tools](#subtitle-tools) | Lets you make captions bigger, change their background and keep them in clear display, bring back TikTok's captions switch where it's missing, skip the part of a video whose caption has a promo word you list, and save subtitle files with downloaded videos. Starts off. Turn it on in Hushfeed settings > Feed screen, Feed filter for promo words, and Downloads for subtitle files. |  |
| [Swipe-left controls](#swipe-left-controls) | Lets a left swipe on a video open its comments, open the popup that saves it to one of your collections, or do nothing, instead of opening the creator's profile. Starts off. Pick an action in Hushfeed settings > Feed screen. |  |
| [Ten quick-save collections](#ten-quick-save-collections) | Shows up to 10 recent collections instead of 3 when you hold the Favorites button, or any number from 3 to 15. On by default. Turn it off in Erudite settings > Collections. |  |
| [Total saved count](#total-saved-count) | Shows how many collections and videos you have at the top of the Collections page. On by default. Turn it off in Erudite settings > Collections. |  |
| [Translate comments](#translate-comments) | Adds comment translation controls using TikTok's translation system, with selectable language exclusions. |  |
| [Trust user certificates](#trust-user-certificates) | Lets TikTok trust security certificates you install yourself, so a tool like mitmproxy can show what the app sends. The risk: anyone who gets a certificate onto your phone can read TikTok's traffic too. Use it only on a test phone. |  |
| [Turn off haptics](#turn-off-haptics) | Stops the little vibrations TikTok makes when you tap or hold things. Your keyboard and your phone's own vibrations stay. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [Turn off screen transitions](#turn-off-screen-transitions) | Opens and closes TikTok's screens without the sliding animation, so moving around feels quicker. Swipes still follow your finger. Starts off. Turn it on in Erudite settings > Hushfeed features. |  |
| [UI scale](#ui-scale) | Makes TikTok's whole interface smaller, text and buttons alike, so more fits on screen. Starts at 100%, which changes nothing. Pick a size in Hushfeed settings > App, then restart TikTok. |  |
| [Use system font](#use-system-font) | Shows TikTok's text in your phone's own font, in one of 26 fonts that come with Hushfeed or in a .ttf or .otf font file you import, instead of TikTok's, and can use your phone's emoji too. Starts off. Turn it on in Hushfeed settings > App, then restart TikTok. |  |

</details>

<details open>
<summary>📦 Conexión Lince UVM&nbsp;&nbsp;•&nbsp;&nbsp;7 patches</summary>
<br>

**🎯 Supported versions:**

| 1.0.63 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AMOLED dark theme](#amoled-dark-theme) | Turns on the dark theme that is inside the app and makes its background black. Text and backgrounds that the app sets by itself are changed too. Pictures are not changed. | • Background color |
| [Allow screenshots](#allow-screenshots) | Lets you take screenshots and screen recordings in the app, for example of your student ID. |  |
| [Disable forced update](#disable-forced-update) | Reports a newer app version to the school's server and hides the store update pop-up, so the app keeps working instead of getting stuck loading when a new version comes out. | • App version |
| [Disable screen transitions](#disable-screen-transitions) | Opens every screen at once, without the sliding or fading animation between screens. |  |
| [Hide survey pop-ups](#hide-survey-pop-ups) | Stops the pop-up with an image, a text and a button that the app shows on the home screen for surveys and notices, including forms you already answered. |  |
| [Keep session open](#keep-session-open) | Asks the school's login server for an offline session, so the app does not sign you out and send you back to the Microsoft login after about 30 minutes. The server must allow offline sessions. |  |
| [Skip splash animation](#skip-splash-animation) | Ends the logo animation at start-up after its first frame instead of 2.4 seconds. The app still checks your session before it opens. |  |

</details>

<details open>
<summary>📦 Sticker.ly&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.43.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AMOLED theme](#amoled-theme) | Forces a true black AMOLED theme across all Stickerly screens, Jetpack Compose UI, dialogs, and bottom sheets. |  |

</details>

<details open>
<summary>📦 Tasks.org&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**🎯 Supported versions:**

| 15.14.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AMOLED theme](#amoled-theme) | Makes the free Black theme pure black (#000000) everywhere: lists, cards, dialogs, menus, the navigation bar and the settings screens. Other themes don't change unless you turn on the option. | • Also for Dark and System default |
| [Change app name](#change-app-name) | Shows a name you choose under the app icon, so the patched Tasks.org is easy to tell apart from another copy. Inside the app it still says Tasks.org. | • App name |
| [Custom font](#custom-font) | Replaces the app font with your own .ttf or .otf file, in both the Compose screens and the older views. Compose text uses it on Android 9 and up. | • Font file |
| [Custom launcher icon](#custom-launcher-icon) | Replaces the home screen icon with a square PNG of your own. Every icon color Tasks.org offers in its settings shows the same picture. | • Icon picture |
| [Hide upgrade entries](#hide-upgrade-entries) | Hides the Upgrade card at the top of Settings and the donate banner in the task list. Paid features stay locked; the account and subscription cards still show. |  |
| [Hide what's new](#hide-what-s-new) | Hides the "What's new" banner that the task list shows after an app update. |  |
| [Material 3 Expressive](#material-3-expressive) | Turns on Material 3 Expressive: the expressive motion springs, and the expressive look of the components that already support it. Fonts and components that Tasks.org draws itself don't change. |  |
| [Run beside the store app](#run-beside-the-store-app) | Renames the app's package so this copy installs beside the regular Tasks.org and keeps its own data. Google Tasks and Google Drive sign-in don't work in the copy; CalDAV, EteSync and the other accounts are not tied to the package. | • Package name |

</details>

<details open>
<summary>📦 The Battle Cats&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;15.7.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Ad blocker](#ad-blocker) | Stops the banner ads and the ironSource and Tapjoy ad services from starting. Rewarded ads and Tapjoy offers stop working unless you keep them. | • Block ads<br>• Keep rewarded ads |
| [Battle pillarbox HUD](#battle-pillarbox-hud) | Adds a time and frame counter, a cannon timer you start yourself, and repeated deploy taps at positions you choose. Any touch stops the taps. |  |
| [Bulk Normal Ticket roller](#bulk-normal-ticket-roller) | Adds a button to the Normal Capsule and storage screens that repeats taps at positions you choose. Any touch stops it. |  |
| [Custom Officer's Club card](#custom-officer-s-club-card) | Uses your own pictures for the card background and avatar of the Officers' Club. Choose them here or later inside the game, on the club screen. | • Card background (PNG)<br>• Avatar (PNG) |
| [Custom audio and logo](#custom-audio-and-logo) | Replaces the startup logo and the music files stored inside the app. Music that the game downloads is not affected. | • Logo<br>• snd000.ogg<br>• snd034.ogg<br>• snd062.ogg<br>• snd164.ogg<br>• snd165.ogg<br>• snd166.ogg<br>• snd171.ogg<br>• snd172.ogg<br>• snd173.ogg<br>• snd174.ogg<br>• snd175.ogg<br>• snd176.ogg<br>• snd177.ogg<br>• snd178.ogg<br>• snd179.ogg<br>• snd180.ogg<br>• snd181.ogg<br>• snd182.ogg<br>• snd183.ogg<br>• snd184.ogg<br>• snd185.ogg<br>• snd186.ogg<br>• snd187.ogg<br>• snd193.ogg<br>• snd195.ogg |
| [Deck screenshot and presets](#deck-screenshot-and-presets) | Adds a screenshot button and named deck notes to the Equip screen. Notes are plain text on this phone. They do not read or change your real deck. |  |
| [Inline stat inspector](#inline-stat-inspector) | Adds a searchable window with cat, enemy and stage stats, read from the game files. |  |
| [Upgrade MAX button](#upgrade-max-button) | Adds +10 and MAX buttons to the upgrade screen. They tap the game's own Level Up button at a normal speed. Drag a marker onto Level Up once before the first use. |  |

</details>

<details open>
<summary>📦 Mercado Libre&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;10.391.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Clean share links](#clean-share-links) | Removes tracking parameters, like utm_ ones, from Mercado Libre links when you share or copy them. |  |

</details>

<details open>
<summary>📦 Threads&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;382.0.0.51.85 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Clean share links](#clean-share-links) | Removes tracking parameters, like utm_ ones, from Threads links when you share or copy them. |  |
| [Hide ads](#hide-ads) | Hides sponsored posts in the feed. |  |

</details>

<details open>
<summary>📦 Wattpad&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;11.28.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Clean share links](#clean-share-links) | Removes tracking parameters, like utm_ ones, from Wattpad links when you share or copy them. |  |

</details>

<details open>
<summary>📦 Etar&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;1.0.59 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Custom font](#custom-font) | Replaces the font of Etar's menus, lists, dialogs and event screens with your own .ttf or .otf file. The calendar grid itself keeps the system font. | • Font file |
| [Rounded event chips](#rounded-event-chips) | Draws events in the day, week and month views with rounded corners, in the style of Material 3 Expressive. |  |

</details>

<details open>
<summary>📦 Cinevi&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 4.0.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Custom loading video](#custom-loading-video) | Replaces the loading screen shown when a video starts with your own video. WebM (VP9 or AV1) or MP4 (H.265/HEVC). | • Video file<br>• Scaling<br>• Loop<br>• Mute<br>• Hide the original loading screen<br>• Background color<br>• Only accept WebM (VP9/AV1) and MP4 (H.265) |
| [Disable ads](#disable-ads) | Removes ads (splash, banners, popups, interstitials and native ads). |  |
| [Purple theme](#purple-theme) | Recolors the app's accent (selected tabs, buttons, highlights, progress) from the stock orange to a purple gradient. Does not change the layout of any screen. | • Accent color (gradient start)<br>• Accent color (gradient end) |

</details>

<details open>
<summary>📦 Loop Habit Tracker&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;2.3.2 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Material You](#material-you) | Uses your wallpaper colors on Android 12 and newer for the toolbar, backgrounds and habit cards. Habit colors don't change, and pure black dark mode stays black. Older Android versions keep the stock colors. |  |
| [Rounded cards](#rounded-cards) | Rounds the corners of habit cards, the cards on a habit's screen and the widgets, in the style of Material 3 Expressive. | • Corner radius |

</details>

<details open>
<summary>📦 Iris Gallery&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 0.8.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Move to Secure Folder](#move-to-secure-folder) | Adds Samsung Secure Folder as a destination when moving items to Locked. Only active on devices where Secure Folder is available. |  |

</details>

<details open>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AMOLED dark theme (universal)](#amoled-dark-theme-universal) | Makes any app's dark mode backgrounds pure black, or a dark color you pick in this patch's options. Only backgrounds that are already near black change. Light mode, text, accents and icons don't change. | • Dark background color |

</details>

<!-- PATCHES_END -->
