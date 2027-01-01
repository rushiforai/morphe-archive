![HushPine. PineDrama, on your terms.](assets/readme-hero.png)

<p align="center">
  <a href="CHANGELOG.md"><img src="https://img.shields.io/badge/version-0.7.0-4E9F7C" alt="Version"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="License GPL-3.0"></a>
  <img src="https://img.shields.io/badge/platform-Android-3DDC84" alt="Platform Android">
  <a href="https://www.apkmirror.com/apk/tiktok-pte-ltd/pinedrama-short-dramas/"><img alt="PineDrama 48.3.4" src="https://img.shields.io/badge/PineDrama-48.3.4-2F6B4F"></a>
  <img src="https://img.shields.io/badge/for-Morphe%20Manager%202.13.0%2B-8A2BE2" alt="For Morphe Manager 2.13.0 or newer">
</p>

<p>
  <a href="https://ko-fi.com/X8K126YVER">
    <img height="42" src="https://storage.ko-fi.com/cdn/kofi2.png?v=3" alt="Buy me a coffee on Ko-fi" />
  </a>
</p>

# <img src="assets/icon.png" width="36" alt=""> HushPine

HushPine is a set of [Morphe](https://morphe.software) patches for PineDrama, TikTok's short drama app. You bring the PineDrama bundle, Morphe Manager patches it on your phone, and the patched app gets a HushPine page in its settings with a switch for most of what it does. Hide ads and clutter, save videos without the watermark, set your own speed and quality, and stop the app reading things it has no need for.

Most switches start off, so a freshly patched PineDrama looks and works the way it ships until you turn something on. Changes are listed in the [changelog](CHANGELOG.md). This repo split off from [Hushfeed](https://github.com/SysAdminDoc/hushfeed), which now covers TikTok only.

HushPine v0.7.0 contains 147 patches for PineDrama 48.3.4. New in this one: Support for PineDrama 48.3.4 and 35 new patches, with `App lock`, `Block popups`, `Screen time` and `UI scale` among them, plus picking episodes to save from an episode list. It needs Morphe Manager 2.13.0 or newer.

The main branch contains 157 patches. That's v0.7.0's set plus ten ported from Hushfeed: `Hide TikTok's sticker sets`, `Hide hashtag page button`, `Hide caption extras`, `Split activity list`, `Smaller text sizes`, `Translate one comment`, `Group likes per comment`, `Paused video buttons`, `Turn profiles and comment pictures on tablets` and `Account cleanup`.

**[Add HushPine to Morphe Manager](https://morphe.software/add-source?github=SysAdminDoc%2FHushPine)**

> [!IMPORTANT]
> Back up your signing key right after your first patch. In Morphe Manager open **Settings > System > Import & export > Signing key** and tap **Export**, then keep `Morphe.keystore` somewhere private. Android only updates a patched PineDrama with an APK signed by the same key, so on a new phone import it before you patch anything.

## Install

1. Get PineDrama 48.3.4 from [APKMirror](https://www.apkmirror.com/apk/tiktok-pte-ltd/pinedrama-short-dramas/pinedrama-short-dramas-48-3-4-release/), the file marked **BUNDLE** (an `.apkm`). That's the build the latest release patches. Google Play only offers the newest build, which may not be the one HushPine supports. Manager merges the bundle into a single APK for you.
2. Use Morphe Manager 2.13.0 or newer. HushPine is built against patcher 2.9.2 now, which Manager 2.13.0 was the first to ship, so older Managers won't load the next release (v0.6.0 still loads on 2.11.0). morphe-desktop 2.9.0 or newer works from a computer if you give it 2 GB of memory (`java -Xmx2g -jar morphe-desktop-2.9.0-all.jar patch ...`).
3. Add HushPine as a source. On the phone, open [Add HushPine to Morphe Manager](https://morphe.software/add-source?github=SysAdminDoc%2FHushPine). If **Open in Morphe** leaves you in the browser, open Manager, tap **Sources**, tap **+** and paste `https://github.com/SysAdminDoc/HushPine`. You can also download the `.mpp` file from the [latest release](https://github.com/SysAdminDoc/HushPine/releases/latest) and load it as a local bundle.
4. Pick the patches. Simple mode selects 130 of the 147. The other 17 need Expert mode in Manager's settings, and they're marked in [Patches](#patches). Manager shows all 147 HushPine patches in categories you can expand or collapse. Leave **Use embedded VM** on under **Settings > Patcher**, since it lets the patcher use whatever memory the phone can spare.
5. Uninstall store PineDrama, then install the patched app and log in. Android won't put one over the other because they're signed with different keys.

Want stickers in comments, or `Keep unsent messages`? PineDrama keeps both in a part that only Google Play delivers, so with the APKMirror bundle the comment box only has emojis. Install PineDrama from Play, log in and leave it open until the comment box offers stickers. Then pick **Use installed app** in Manager in place of the bundle from step 1. Check the version first, since Play may already be past the one HushPine supports.

If you patched PineDrama with Hushfeed before, patch again with HushPine using the same signing key and install over that copy.

There are Hush patch sources for other apps too: [Hushfacebook](https://github.com/SysAdminDoc/HushFacebook) for Facebook, [HushGram](https://github.com/SysAdminDoc/HushGram) for Instagram, [HushMessenger](https://github.com/SysAdminDoc/HushMessenger) for Messenger, [HushPinterest](https://github.com/SysAdminDoc/HushPinterest) for Pinterest, [HushTelegram](https://github.com/SysAdminDoc/HushTelegram) for Telegram, [HushThreads](https://github.com/SysAdminDoc/HushThreads) for Threads, [Hushfeed](https://github.com/SysAdminDoc/HushFeed) for TikTok and [HushTumblr](https://github.com/SysAdminDoc/HushTumblr) for Tumblr. Each one is a separate source in Manager, so add only the ones for apps you patch.

## Settings

<p align="center">
  <img src="assets/settings-preview.png" width="320" alt="HushPine settings home page on PineDrama 48.3.3">
</p>

The HushPine page sits at the top of PineDrama's **Settings and privacy**. Pressing and holding any tab at the top of the feed opens it too. Categories sit on cards in five groups, and each one opens as its own page with tabs along the top to hop between pages. The search button at the top right finds a setting by its name, and a switch's `?` shows what it does. Switches apply without patching again. A few finish after PineDrama restarts, and a green **Tap to apply changes** button shows up when one needs it. Switches TikTok can see carry a red ! and a line saying so, and the few that might get your account banned say that too. **See them** on the account card at the top lists them all. Changes made while patching stay in the app. **Backup and restore** on the same page saves your settings to a file.

The page comes in English, German, Spanish, Italian, Indonesian, Brazilian Portuguese, Russian, Turkish, Azerbaijani and Simplified Chinese, and it follows the language PineDrama runs in. Simplified Chinese is a first pass, so corrections are welcome.

## Patches

There are 157 patches.

| Patch | What it does |
|---|---|
| `Accent color` | Swaps PineDrama's red buttons, red text, unread badges and search suggestions for a preset, a custom color, or your Android 12+ wallpaper theme, with optional custom colors for the like heart and save bookmark. Built in while patching, so only patching again without it puts PineDrama's red back. Expert mode only. |
| `Account cleanup` | Adds Remove all reposts, Clear Favorites and Remove all notifications to HushPine settings > Privacy, with a date range that can limit them. A tap counts down five seconds so you can cancel, then takes items off one at a time with a pause of a second and a half or more between requests. Nothing happens until you tap one. |
| `Advanced downloads` | Adds more ways to save: pick the video quality, save full-size photos, the sound on its own or a photo post as one video, hold a profile picture or story to save it, save a story or a video's cover from the share sheet, and pick videos on a profile grid or episodes in a drama's episode list or grid to save in one run. Starts off. Turn it on in HushPine settings > Downloads. |
| `Allow Duet and Stitch` | Shows the Duet and Stitch buttons on videos whose creator turned them off, so you can still make one, and Add to Story in the share sheet when the creator turned off content reuse. PineDrama may still refuse some videos or the upload. Starts off. Turn it on in HushPine settings > Share sheet. |
| `Allow photo comments` | Lets PineDrama's comment box ask PineDrama's server about photo comments, like PineDrama does. PineDrama's server still decides whether your account can post one. Starts off. Turn it on in HushPine settings > Comments. |
| `Allow screenshots and Circle to Search` | Lets screenshots, screen recordings and Circle to Search work on PineDrama screens that would otherwise come out black. Starts off. Turn it on in HushPine settings > App, then restart PineDrama. |
| `Always show publish date` | Shows the date a video was posted next to the creator's name, so you can tell how old it is. It can also show the exact time, dates and lengths on profile grids, or sort the videos a grid has loaded. On by default. Turn it off in HushPine settings > Feed screen. |
| `AMOLED dark theme` | Makes PineDrama's dark mode backgrounds pure black or a dark color you pick while patching, while leaving light mode alone. Starts off so dark mode keeps PineDrama's grays until you turn it on in HushPine settings > App, then restart PineDrama. |
| `App lock` | Asks for your fingerprint, face or PIN before PineDrama opens, and again when you come back after a time you pick, so nobody else can open it on your phone. Starts off. Turn it on in HushPine settings > Privacy. |
| `Automatic video advance` | Moves on to the next video by itself when one ends, so you can watch hands-free. It can also turn on PineDrama's auto scroll in search results. Starts off. Turn it on in HushPine settings > Playback. |
| `Block author button` | Adds a button on videos that blocks the creator in one tap, the same block PineDrama's profile menu sends. With Feed filter it can also add a button that hides the creator only on your phone and one that skips the video's sound. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Block contact list access` | Gives PineDrama an empty contact list when it tries to read your phone's contacts, so it can't use them to suggest friends. Starts off. Turn it on in HushPine settings > Privacy. |
| `Block installed app scanning` | Gives PineDrama an empty list when it asks which apps are on your phone, so it learns less about you. Opening another app from PineDrama still works. Starts off. Turn it on in HushPine settings > Privacy. |
| `Block P2P video relay` | Removes the files PineDrama uses to pass videos on to other viewers through your phone's internet connection. The app gets about 3.5 MB smaller. It's built in while patching, so only patching again without it brings them back. Expert mode only. |
| `Block popups` | Lets you stop PineDrama's popups, like friend suggestions and offers. Each one joins a checklist after it first appears, and once ticked it won't come back. Sign-in, age and verification screens are never blocked. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Block suggested video notifications` | Stops PineDrama's "Videos you might like" notifications about popular videos it picked for you. Messages, comments, likes and posts from people you follow still come through. On by default. Turn it off in HushPine settings > Inbox. |
| `Camera and microphone indicator` | Shows a small mark in the top corner while PineDrama is using the camera or microphone, so you always know when it is. Starts off. Turn it on in HushPine settings > Privacy. |
| `Change app name` | Shows a name you choose under the app icon, so the patched PineDrama is easy to tell apart from another copy. Type the name in this patch's options. Inside the app it still says PineDrama. Expert mode only. |
| `Clean full screen` | In PineDrama's full screen view, takes away the Up next countdown and the title and uploader that show as it opens and over each new episode, so only a tap brings them up. In clear display, the bottom bar and the progress bar stay hidden until you tap the video, Android's status and navigation bars hide too, and the whole video fits the screen instead of stretching. Starts off. Turn it on in HushPine settings > Playback. |
| `Comment publish diagnostics` | Adds a note to HushPine's diagnostic report about how far a comment got when it fails to post, which helps track down comments that vanish without an error. Works as soon as you patch it in, with no switch. |
| `Comment send fix` | Fixes comments that PineDrama sometimes drops without any message, so the comment you send actually posts. Works as soon as you patch it in, with no switch. |
| `Comment sort controls` | Shows PineDrama's full comment sort menu on every video, with hot, newest, media and creator options, even when your account only got a cut-down version. Starts off. Turn it on in HushPine settings > Comments. |
| `Comment tools` | Hides comments with words you pick or from accounts you pick, and adds a search box for a video's comments. It can also make links tappable and block a commenter from the thumbs down. Starts off. Turn it on in HushPine settings > Comments. |
| `Confirm feed interactions` | Asks for a second tap before Follow or a like goes through, so a stray tap doesn't count. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Copy bio and IDs` | Lets you long-press a bio to copy it, and adds share sheet buttons that copy a display name, username, user ID or video ID. Starts off. Turn it on in HushPine settings > App. |
| `Copy comments without username` | When you copy a comment, you get just its text, without the username in front. On by default. Turn it off in HushPine settings > Comments. |
| `Create stickers` | Adds a Create button to the Saved page of the comment sticker panel. Pick a photo and it turns into one of your saved stickers. Make sticker in a video's share sheet does the same with its cover. Needs a PineDrama from Google Play, since the APKMirror bundle comes without the sticker panel. Works as soon as you patch it in, with no switch. |
| `Custom launcher icon` | Puts PineDrama's home screen icon on pure black or a color you pick, or swaps the mascot for a square PNG of your own on Android 8 and up. Built in while patching, so only patching again without it puts the old icon back. Expert mode only. |
| `Custom offline videos limit` | Lets you pick how many videos PineDrama saves for watching offline, from 1 to 10,000, and keep them until you delete them. Handy when you're often without internet. Starts off. Turn it on in HushPine settings > Downloads. |
| `Device privacy guard` | Stops PineDrama reading what you copied and gives it a blank advertising ID. Can also hide a VPN connection and root status with details about root tools, and give PineDrama a new device identity. Each switch starts off in HushPine settings > Privacy. Changing Hide root needs a restart. TikTok, which makes PineDrama, can see a new device identity. |
| `Diagnostic tools` | Adds logs and reports you can save or share when something goes wrong, so a problem is easier to report and fix. Starts off. Turn it on in HushPine settings > Pause and diagnostics. |
| `Disable login requirement` | Stops PineDrama from forcing you to sign in before you can keep browsing. Works as soon as you patch it in, with no switch. |
| `Disable screen capture detection` | Stops PineDrama from noticing and reacting when you take a screenshot or record the screen. Works as soon as you patch it in, with no switch. |
| `Disable telemetry` | Stops PineDrama from sending usage statistics and crash reports to TikTok and the tracking services it uses, so less of what you do in the app leaves your phone. Starts off. Turn it on in HushPine settings > Privacy. Expert mode only. TikTok can see this, and it might get your PineDrama account banned. |
| `Disable the long press quick share` | Stops a long press on Share from opening PineDrama's quick share, so you don't send a video by accident. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Disable the long press repost` | Stops a long press on Like from opening PineDrama's repost option, so you don't repost by accident. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Double-tap controls` | Lets a double tap on a video do nothing, open its comments, copy the link, save the sound or the frame on screen, or set a sleep timer instead of liking it, so you don't like videos by accident. Each corner of the video can get its own action too. Starts off. Pick an action in HushPine settings > Feed screen. |
| `Downloads` | Saves videos and photos without PineDrama's watermark, even when the creator turned downloads off. You can also choose the folders and file names. On by default. Turn it off in HushPine settings > Downloads. |
| `Drop the animated image cache` | Lets you make PineDrama decode animated stickers and GIFs one frame at a time as they play, instead of a few frames ahead, so they use a little less memory. Starts off. Turn it on in HushPine settings > App. |
| `Enable voice comments` | Lets you turn on PineDrama's voice comments, so you can record and post a spoken comment, for accounts that don't have them yet. It hasn't been tried on a real account, so it may not work. Starts off. Turn it on in HushPine settings > Comments. |
| `Episodes in full screen` | Lets you swipe between a drama's episodes in full screen, and moves on to the next episode when one ends instead of looping it. On by default. Turn it off in HushPine settings > Playback. |
| `Expand activity list` | Shows the whole Activity and New followers lists in the Inbox, so you don't have to tap View all. Starts off. Turn it on in HushPine settings > Inbox. |
| `Feature Gate Lab` | Adds an advanced page that lists the hidden settings PineDrama uses to test features and lets you change them. It's for people who like to experiment. Starts off. Turn it on in HushPine settings > Pause and diagnostics. |
| `Feature Gate Recorder` | Records which hidden PineDrama settings the app reads while you use it, and which ones changed. It's a research tool and changes nothing in PineDrama. Start a recording in HushPine settings > Pause and diagnostics. Expert mode only. |
| `Feed and bottom tabs` | Lets you choose which tabs show above the feed and along the bottom, and hide the names above the feed or the unread badges on the bottom tabs. Starts off. Turn it on in HushPine settings > Feed tabs. |
| `Feed filter` | Hides ads in the feed, and lets you hide other things you don't want to see, like LIVEs, Shop posts, AI videos or videos with words, creators or sounds you pick. Hiding ads is on by default. Everything else starts off in HushPine settings > Feed filter. |
| `Feed text sizes` | Lets you make video descriptions, creator names and post dates bigger or smaller, so they're easier to read. Starts off. Pick the sizes in HushPine settings > Feed screen. |
| `Fit the video to the screen` | Shows the whole video instead of cutting off its sides on folding phones, squarer screens and split screen, and fits photo slideshows whole on squarer screens. A second switch does the opposite and fills the screen. Starts off. Turn it on in HushPine settings > Playback. |
| `Fix Google login` | Makes Sign in with Google work in the patched app, where it would otherwise fail. Works as soon as you patch it in, with no switch. |
| `Fix notifications on OPPO, OnePlus and realme` | On OPPO, OnePlus and realme phones PineDrama can send its notifications through OPPO's push service, which only delivers to PineDrama as PineDrama signed it, not to a patched copy. This has PineDrama use Google's push service on those phones, like it does on other phones. Other phones don't change. Works as soon as you patch it in, with no switch. |
| `Fix search tab names` | Shows the real name on search result tabs when PineDrama is sent a placeholder like ${drama_tab_name} instead. Works as soon as you patch it in, with no switch. |
| `Foldable split comment view` | On a folding phone or tablet, shows comments beside the video instead of over it when the screen is wide enough. Starts off. Turn it on in HushPine settings > App. |
| `Follow diagnostics` | Tells you when PineDrama turned down a follow or a like, and why, since the app shows it as if it worked. With diagnostic logging on, the details go in the report too. Works as soon as you patch it in, with no switch. |
| `Ghost mode` | Stops PineDrama telling people you viewed their story or profile, or that you're typing. What PineDrama already recorded stays. A separate switch hides your online status. Starts off. Turn it on in HushPine settings > Privacy. TikTok, which makes PineDrama, can see both switches. |
| `Group likes per comment` | Shows one row in the Inbox's Likes list for each comment or video people liked, with everyone counted, instead of a new row every few likes. Starts off. Turn it on in HushPine settings > Inbox. |
| `Hide already seen videos` | Remembers the videos you've watched and hides them when the feed sends them again, so you only see new ones. The record stays on your phone. Starts off. Turn it on in HushPine settings > Feed filter. |
| `Hide CAPTCHA popups` | Skips the puzzle PineDrama shows while you're just browsing. A puzzle right after you like, follow or comment still shows, and so do sign-in, SMS and two-step checks. Starts off. Turn it on in HushPine settings > Feed screen, then restart PineDrama. Expert mode only. TikTok can see this, and it might get your PineDrama account banned. |
| `Hide caption extras` | Turns the words PineDrama marks for a search in a caption back into plain text, and can leave out the hashtags and the See translation link, on videos and photo posts. All three switches start off in HushPine settings > Feed screen. |
| `Hide comment popup ads` | Stops the brand animation that pops up over the comments when someone types a word or emoji an advertiser paid for. Starts off. Turn it on in HushPine settings > Comments. |
| `Hide comment typing suggestions` | Hides the emoji and sticker suggestions that pop up above the comment box while you type. The emoji and sticker buttons still work. Starts off. Turn it on in HushPine settings > Comments. |
| `Hide feed follow button` | Removes the + follow button under creators' pictures on the feed, so you don't follow someone by accident. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Hide feed save button` | Removes the save button from the right side of the feed, for a cleaner screen. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Hide feed search button` | Removes the search button from the top right of the feed, for a cleaner screen. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Hide floating promotions` | Hides the floating promotion badges, coins, timers and reward pop-ups on the feed, and can hide the rewards button on your profile. Starts off. Turn it on in HushPine settings > Feed screen, and App for the rewards button. |
| `Hide hashtag page button` | Hides the button at the bottom of a hashtag page that opens the camera to post a video with that hashtag. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Hide inbox items` | Lets you hide Inbox rows you don't use, like message requests and TikTok Shop, plus call buttons and suggested replies in chats. Each has its own switch. Also offers search in loaded Activity notifications. Starts off. Turn it on in HushPine settings > Inbox. |
| `Hide Play Store update offer` | Stops the Play Store offering to swap the patched PineDrama for the store version. The catch: a build with a lower version number won't install over it, and uninstalling to go back can erase PineDrama's data on your phone. Expert mode only. |
| `Hide profile shortcuts` | Hides the shortcuts you pick from under a profile's bio, if PineDrama shows any there. Starts off. Turn it on in HushPine settings > App, then restart PineDrama. |
| `Hide search suggestions` | Hides the searches PineDrama suggests before you type, and can hide the search rewards banner. Your own search history stays. Starts off. Turn it on in HushPine settings > App. |
| `Hide suggested accounts` | Hides PineDrama's People you may like suggestions in the Inbox, on profiles and in the feed. It uses the same switch as Hide inbox items. Starts off. Turn it on in HushPine settings > Inbox. |
| `Hide the launcher shortcuts` | Empties the menu that pops up when you press and hold PineDrama's icon on your home screen. Tapping the icon still opens the app. Starts off. Turn it on in HushPine settings > App. |
| `Hide the risk control CAPTCHA` | Lets Hide CAPTCHA popups also skip the puzzle PineDrama's account safety check raises while you're just browsing. SMS and two-step checks always show. Expert mode only. TikTok can see this, and it might get your PineDrama account banned. |
| `Hide TikTok's sticker sets` | Hides TikTok's own sticker sets in the sticker panel in comments and chats, the ones it adds for you and any from its sticker store. Sets you made stay. Starts off. Turn it on in HushPine settings > Comments. |
| `Hide video overlays` | Lets you hide the Full screen button and place badges over videos, plus the Report button some regions get above the creator's picture. Each has its own switch. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Hold-and-slide 2x lock` | Turns on PineDrama's own gesture where you hold a video, slide down and let go to keep it playing fast without holding. Starts off. Turn it on in HushPine settings > Feed screen. |
| `In-app browser privacy guard` | Stops websites you open in PineDrama's built-in browser from reaching into the PineDrama app. PineDrama's own pages, like Watch history and checkout, keep working. Starts off. Turn it on in HushPine settings > Privacy. |
| `Keep a streak going` | Sends a daily message you choose to people you pick, at a time you set, so your message streaks keep going on days you don't open PineDrama. Starts off. Turn it on in HushPine settings > Inbox. |
| `Keep list position` | Stops the History and Favorites lists on your profile from jumping back to the top when you switch tabs or come back from a video. A list you haven't scrolled still updates. On by default. Turn it off in HushPine settings. |
| `Keep playing in the background` | Keeps the video playing when you leave PineDrama or turn the screen off, with a notification to pause it. It can also start the video over when it ends. Handy for music and talks. Starts off. Turn it on in HushPine settings > Playback, then restart PineDrama. |
| `Keep pulled sounds` | Plays the sound on videos PineDrama muted for copyright or because of where you live. PineDrama may still say the sound isn't available. Starts off. Turn it on in HushPine settings > Playback. |
| `Keep recent stickers` | Adds Recently used above Saved in the comment sticker panel, with the last stickers you sent, and keeps it when you close and reopen the app. Needs a PineDrama from Google Play, since the APKMirror bundle comes without the sticker panel. Works as soon as you patch it in, with no switch. |
| `Keep the app language` | Lets you keep the language you picked in PineDrama's own settings. When PineDrama starts and decides the phone's language changed, it drops that pick and follows the phone, which can leave it in the wrong language after a reboot. Starts off. Turn it on in HushPine settings > App. |
| `Keep the search button` | Puts the search button back on the feed and Discover when PineDrama has taken it away from your account, and keeps its result tabs from failing on a patched copy. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Keep the Favorites tab` | Keeps the Favorites tab and your saved videos on your profile when PineDrama tries out a version of the app that hides them, and makes the collections popup you get by holding the Favorites button dark when PineDrama is. Both are on by default. Turn them off in HushPine settings > App. |
| `Keep the feed in place` | Stops a tap on Home or a pull down from reloading the feed, so the video you're on stays. Each has its own switch. Starts off. Turn it on in HushPine settings > Feed tabs. |
| `Keep the screen's refresh rate` | Stops PineDrama slowing your screen down to the video's frame rate, so scrolling stays smooth on 90 or 120 Hz phones. Starts off. Turn it on in HushPine settings > App. |
| `Keep unsent messages` | Keeps a message in your chat when the other person unsends it, instead of removing it, and can mark it as unsent. A button removes the kept messages. Messages you unsend yourself are still removed. It needs a copy of PineDrama saved from Google Play, since the APKMirror bundle comes without the chat code it changes. Starts off. Turn it on in HushPine settings > Inbox. TikTok can see this, and it might get your PineDrama account banned. |
| `Lift text length limits` | Lets you write longer comments, repost notes and bios than the app normally allows. PineDrama can still refuse a text that's too long. Starts off. Turn it on in HushPine settings > Comments. |
| `Limit background traffic` | Lets you stop PineDrama loading upcoming videos ahead of time, which uses less data in the background, but videos may take a moment longer to start. Starts off. Turn it on in HushPine settings > App. |
| `List search and tap to top` | Adds a search bar above the History and Favorites lists, on your profile and in My list, that finds a title anywhere in them, and tapping the tab you're already on takes its list back to the top. On by default. Turn either off in HushPine settings > Profile. |
| `Load all saved stickers` | Loads every sticker you saved when you open the sticker panel. PineDrama otherwise shows only the first 100 and never loads the rest. Needs a PineDrama from Google Play, since the APKMirror bundle comes without the sticker panel. Works as soon as you patch it in, with no switch. |
| `Location access governor` | Gives PineDrama no location when it asks, so it can't see where you are from your phone's location services. Starts off. Turn it on in HushPine settings > Privacy. |
| `Long-press controls` | Lets a long press on a video like it, open the comments, copy the link, save the sound or the frame on screen, or set a sleep timer, and can jump back or forward from the edges of the video. Starts off. Pick an action in HushPine settings > Feed screen. |
| `Look like the store app` | Makes the patched app answer PineDrama's checks as if it came from the Play Store, which can help when follows or likes undo themselves or reward coins won't collect. PineDrama has other checks, so it may not be enough. On once picked, and it keeps working while HushPine is paused. Its switch is **Pass PineDrama's install checks** in HushPine settings > App. Expert mode only. |
| `Mute feed videos` | Mutes feed videos without changing your phone's volume, so music from another app keeps playing. You can also add a mute button on videos. Starts off. Turn it on in HushPine settings > Playback. |
| `Network proxy` | Sends PineDrama's feed, search and comments through a proxy server you set up. Videos and LIVEs still load directly, and so do HushPine's own saves and short-link lookups. Other apps aren't affected. Starts off. Turn it on in HushPine settings > Region, then restart PineDrama. |
| `Network request report` | Counts the requests PineDrama sends to its servers and adds the totals to the diagnostic report. It changes nothing in PineDrama, but it has no switch and most people don't need it. Expert mode only. |
| `Not interested button` | Adds a button on videos that tells PineDrama you're not interested in one tap, the same feedback its share sheet's Not interested sends, so it can show you fewer like it. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Notification controls` | Lets you turn off new follower notifications and streak reminders, which PineDrama has no switch for, or turn off PineDrama's notifications altogether. Starts off. Turn it on in HushPine settings > Inbox. |
| `Open external links directly` | Opens website links from profiles and stories in your phone's own browser instead of PineDrama's built-in one. On by default. Turn it off in HushPine settings > Privacy. |
| `Open on Home` | Starts PineDrama on Home every time. PineDrama sometimes starts on Discover instead, like in the first days after an install. On by default. Turn it off in HushPine settings > App, then restart PineDrama. |
| `Open the comments at full height` | Opens the comment sheet at the full height of the screen instead of part way up. Starts off. Turn it on in HushPine settings > Comments. |
| `Paused video buttons` | Adds a Translate button beside the play icon while a video is paused. It opens the frame in Google Translate or Google Lens, so you can read a drama's subtitles in your language. The picture goes to Google. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Picture-in-picture` | Keeps the video playing in a small window when you leave PineDrama, so you can keep watching while you use other apps. Starts off. Turn it on in HushPine settings > Playback. |
| `Play SDR instead of HDR` | Plays the normal version of HDR videos, so your screen doesn't suddenly jump to full brightness. Starts off. Turn it on in HushPine settings > Playback. |
| `Playback quality` | Lets you choose the video quality, like highest, lowest or 720p, and set a lower quality for mobile data to use less data. Starts off. Pick a quality in HushPine settings > Playback. |
| `Playback speed` | Remembers the speed you picked for the next video, and lets you set a default speed, add speeds up to 3x to the menu and choose the speed for press and hold. On by default. Turn it off in HushPine settings > Playback. |
| `Prefer H.264 playback` | Plays videos in an older format your phone decodes more easily, which can help older phones play smoothly and run cooler. Videos without it play as before. Starts off. Turn it on in HushPine settings > Playback. |
| `Profile background` | Opens PineDrama's own profile background editor in Edit profile on accounts PineDrama hasn't offered it to yet, and shows the backgrounds other profiles have set. PineDrama's servers may still refuse to save one for such an account. Starts off. Turn it on in HushPine settings > App. |
| `Region spoof` | Makes PineDrama's region and time zone match the country you set for SIM spoof. It changes every region check, sign-in included, and its store region switch is experimental, so it isn't picked for you. Starts off. Turn it on in HushPine settings > Region. Expert mode only. TikTok, which makes PineDrama, can see all of its switches. |
| `Remember clear display` | Keeps clear display, PineDrama's mode that hides the buttons over a video, on as you swipe to the next video (`Keep Clear display across videos` turns that part off). It can also turn on by itself after a delay you pick, which starts off in HushPine settings > Feed screen. When clear display ends, the Following stories bubble PineDrama hid comes back too. |
| `Remove avatar rings` | Takes the story and LIVE rings off the creator's picture on the feed, so tapping it opens the profile instead of a story or LIVE. It can also open a LIVE creator's Story from the picture on their profile. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Remove unused language packs` | Removes the app languages you don't list in this patch's options, saving up to about 26 MB of storage. English is always kept. With no list it keeps them all. Only patching again brings removed ones back. Expert mode only. |
| `Remove voice tools` | Removes PineDrama's speech recognition files, saving about 1.5 MB of storage. The catch: any in-app page that turns your voice into text stops doing it. Only patching again without it brings them back. Expert mode only. |
| `Repost diagnostics` | With diagnostic logging on, notes when you repost a video and what PineDrama answered, to help track down reposts that don't stick. Works as soon as you patch it in, with no switch. |
| `Resource and battery governor` | Stops PineDrama reading your phone's motion sensors, which it can use to identify your phone, and stops a background speed test that can use a lot of memory. Starts off. Turn it on in HushPine settings > Privacy. |
| `Resume videos after scrolling` | When you scroll back to a video, it picks up where you left off instead of starting over. On by default. Turn it off in HushPine settings > Playback. |
| `Run beside the store app` | Lets a renamed copy of PineDrama, made with Morphe's Clone app patch, sign in while the regular PineDrama stays installed. It does nothing unless Clone app renamed the package. If Google sign-in fails in the copy, use email or phone. |
| `Sanitize sharing links` | Removes the tracking codes from PineDrama links you share, so the link carries less about you. It can also swap tiktok.com for another site. On by default. Turn it off in HushPine settings > Privacy. |
| `Screen time` | Adds limits you set for yourself, like a number of videos or minutes a day, hours for the feed and a first video that waits for a tap. Starts off. Turn it on in HushPine settings > Screen time. |
| `Settings` | Adds the HushPine settings page to PineDrama, at the top of Settings and privacy. Pressing and holding any tab at the top of the feed opens it too. That's where you turn HushPine's features on and off. Works as soon as you patch it in, with no switch. |
| `Share sheet tools` | Lets you hide the sharing apps, PineDrama's actions row, Not interested and the Send to row from the share sheet. Starts off. Turn it on in HushPine settings > Share sheet. |
| `Show author region` | Shows the country a video was posted from next to the creator's name. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Show commenter handle and region` | Shows a commenter's @username in place of their display name and the country their account is set to after the comment's time. It can also give each commenter's name a color of its own. Each starts off. Turn them on in HushPine settings > Comments. |
| `Show engagement rate` | Shows how many people liked, commented on, shared or saved a video compared with how many watched it, next to the creator's name. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Show exact counts` | Shows likes, comments and other counts as full numbers, like 1,234,567 instead of 1.2M. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Show feed buttons` | Shows PineDrama's own previous, pause and next buttons on the feed, which it normally keeps for people who use a screen reader. Starts off. Turn it on in HushPine settings > Feed tabs. |
| `Show follow status` | Shows on a profile whether that person follows you back, and marks accounts in your follow lists that don't. Starts off. Turn it on in HushPine settings > App. |
| `Show LIVE search` | Adds PineDrama's search button inside the LIVE section where PineDrama supports it, so you can look for LIVEs. Starts off. Turn it on in HushPine settings > App. |
| `Show the progress bar` | Shows the progress bar on videos where PineDrama hides it, so you can see how long a video is and skip around. On by default. Turn it off in HushPine settings > Playback, where you can also show the time beside the bar or give it a bigger handle. A seek bar for video stories is there too. |
| `Show the progress bar thumbnail` | Shows a small preview picture while you drag the progress bar, so you can find the part you want. On by default. Turn it off in HushPine settings > Playback. |
| `SIM spoof` | Makes PineDrama see the SIM country and carrier you choose. It may not change your region, since PineDrama also goes by your internet connection and account. Starts off. Turn it on in HushPine settings > Region. TikTok, which makes PineDrama, can see this one. |
| `Skip content warnings` | Plays videos without the warning screen you'd have to tap through first, and can hide the Check sources and Check your sources banners. Starts off. Turn it on in HushPine settings > Feed screen. |
| `Skip first-launch setup` | Skips PineDrama's setup screens on a fresh install, like the interest picker and the swipe tutorial. Sign-in and age screens still show. Its switch is on once picked, since setup runs before you can reach settings. Turn it off in HushPine settings > App. Expert mode only. |
| `Skip passkey sign-in` | Lets you sign in another way, like your password or a code by email or text, when PineDrama wants a passkey. Password managers won't hand a passkey to a patched app, so that step can't finish here. With the switch on, PineDrama treats your phone as one without passkeys. Starts off. Turn it on in HushPine settings > App. |
| `Skip the splash ad` | Lets you stop the full-screen ad PineDrama can show while it starts up. Starts off. Turn it on in HushPine settings > App. |
| `Skip update checks` | Lets you stop two background tasks PineDrama uses to check for updates, one of them when your phone starts. Some in-app update prompts may stop. Play Store updates still work. Starts off. Turn it on in HushPine settings > App. |
| `Smaller text sizes` | Adds three stops below the smallest size on PineDrama's own Text size slider, for smaller text and more on screen. Starts off. Turn it on in HushPine settings > App, then pick a stop in Settings and privacy > Accessibility > Text size and restart PineDrama. |
| `Split activity list` | Shows the Inbox's Activity page as two lists, your newest comments on top and likes below, each scrolling on its own, with a bar between them that swaps them or hides the lower one. Starts off. Turn it on in HushPine settings > Inbox. |
| `Stay on the video in full screen` | When a video ends in PineDrama's full screen view, it stays on that video instead of moving to the next one. Swiping still moves on. Starts off. Turn it on in HushPine settings > Playback. |
| `Stop on-device AI profiling` | Lets you stop PineDrama's built-in AI engine from starting, so it doesn't get a copy of everything PineDrama logs about your use. PineDrama works as if the engine weren't there. Starts off. Turn it on in HushPine settings > Privacy. |
| `Stop recording watch history` | Stops PineDrama adding the videos you watch to your Watch history. The catch: your views stop counting, and your feed learns less about what you like. Starts off. Turn it on in HushPine settings > Privacy. TikTok, which makes PineDrama, can see this one. |
| `Stop saving search history` | Stops PineDrama saving your new searches on your phone. Older searches stay until you delete them, and PineDrama's servers may keep their own record. Starts off. Turn it on in HushPine settings > Privacy. |
| `Stop search autoplay` | Stops videos in search results from playing by themselves. Each one shows its cover until you open it, so searching stays quiet. Starts off. Turn it on in HushPine settings > App. |
| `Stop video looping` | Stops a video at its end instead of playing it again. Starts off. Turn it on in HushPine settings > Playback. |
| `Subtitle and dub preference` | Lets you choose which subtitle and dub videos use, by language, and hide videos without them. With `Force dub` on, dramas come in the first language on your dub list. Everything starts off. Set it up in HushPine settings under Playback and Feed filter. |
| `Subtitle tools` | Lets you make captions bigger or bolder, color them, give them a black outline, move them up or down, change their background and keep them on screen in clear display. Starts off. Set it up in HushPine settings > Feed screen. |
| `Swipe-left controls` | Lets a left swipe on a video open its comments or do nothing, instead of opening the creator's profile. Starts off. Pick an action in HushPine settings > Feed screen. |
| `Translate comments` | Translates comments as they load, using PineDrama's own translator, so you don't have to tap Translate on each one. Starts off. Turn it on in HushPine settings > Comments, where more rows list languages PineDrama's automatic translation should leave alone, keep videos in the language they were made in, pick the language translations come out in, and add PineDrama's translate button beside the comment count. |
| `Translate one comment` | Adds Translate under each comment and reply. List the languages you want, like es, en, in HushPine settings > Comments, and a tap shows the comment in each of them under the original, using PineDrama's own translator. Leave the list empty to keep it off. |
| `Trust user certificates` | Lets PineDrama trust security certificates you install yourself, so a tool like mitmproxy can show what the app sends. The risk: anyone who gets a certificate onto your phone can read PineDrama's traffic too. Use it only on a test phone. Expert mode only. |
| `Turn off haptics` | Stops the little vibrations PineDrama makes when you tap or hold things. Your keyboard and your phone's own vibrations stay. Starts off. Turn it on in HushPine settings > App. |
| `Turn off screen transitions` | Opens and closes PineDrama's screens without the sliding animation, so moving around feels quicker. Swipes still follow your finger. Starts off. Turn it on in HushPine settings > App. |
| `Turn profiles and comment pictures on tablets` | On a tablet where PineDrama lets its main screen turn, a profile opened from search and a comment's picture turn with it instead of flipping the screen to portrait. Works as soon as you patch it in, with no switch. |
| `UI scale` | Makes PineDrama's whole interface smaller, text and buttons alike, so more fits on screen. Starts at 100%, which changes nothing. Pick a size in HushPine settings > App, then restart PineDrama. |
| `Use non-personalized search` | Shows search results that aren't tailored to your account. Starts off. Turn it on in HushPine settings > App. |
| `Use system font` | Shows PineDrama's text in your phone's own font or in a .ttf or .otf font file you import, instead of PineDrama's, and can use your phone's emoji too. Starts off. Turn it on in HushPine settings > App, then restart PineDrama. |

## Help

### Logging in fails

- Turn off Private DNS, AdGuard or any other ad blocker while you log in. They can block the addresses PineDrama checks a login against.
- After several failed tries PineDrama stops taking new ones for a while. Wait an hour, then try again.
- Sign-in that checks the app's signing key, like Facebook's, can't work on a patched build. Log in with your email or phone number and a code, or with Google.

### Patching stalls partway

The manager has probably run short of memory. Check that **Use embedded VM** is on under **Settings > Patcher**, close other apps and start again. If it stops while Manager is in the background, allow it under **Battery optimization** on that same page. Change app name and Hide Play Store update offer decode resources too. You can leave them out if memory stays tight, except for Hide Play Store update offer when the installed copy already used it.

### Choosing patches

Start with the recommended patches in Simple mode. Optional patches say what they cost in their descriptions. The release checks apply all compatible patches together, but they don't cover every sign-in method or runtime combination.

Pause can't put removed files back. To restore them, patch the original bundle with those patches left out, using the same signing key and package name as the installed copy, and install over it without uninstalling. If that copy used Hide Play Store update offer, keep it selected so the version code doesn't drop.

### PineDrama stays in English after removing language packs

Remove unused language packs keeps every language until you list some in its **Languages to keep** option. `all` or a blank option keeps them all, and a list such as `en,tr` keeps just those. English always stays as the fallback. HushPine's own settings translations are separate from PineDrama's language packs.

Pause and a settings import can't bring back a language removed at patch time. Repatch the original bundle with that language kept and install it over the existing app, with the same package name and signing key, so your account stays.

### Is it HushPine? Pause it and see

**HushPine settings > Pause and diagnostics > Pause HushPine** turns off the runtime features from the next start. Your settings stay as they were, and turning Pause off brings them back after a restart. A diagnostic export made while paused says so at the top. If a problem stays while paused, compare with an official PineDrama build before you blame any patch.

A few patches change PineDrama with no switch in front of them, and Pause can't reach those:

- Settings itself, which is how you get back to the switch.
- Hide Play Store update offer, Change app name, Accent color and Custom launcher icon.
- Disable screen capture detection, Disable login requirement, Fix Google login and Fix search tab names.
- Block P2P video relay, Remove unused language packs and Remove voice tools, which take files out of the app.
- In Downloads, the folder and file name you picked still apply, as do the fallback to a clean video address and the save button on stickers.

Look like the store app keeps answering as the Play Store build while paused, because an official PineDrama from Google Play carries the store's certificate and installer too. To find out whether it's behind a problem, leave Pause off and turn its row **Pass PineDrama's install checks** off in HushPine settings > App, then restart PineDrama. The diagnostic export's hook status says what it answered in that run.

### PineDrama closes right after it opens

If PineDrama crashes within a minute of starting three times in a row, HushPine pauses itself on the next start, and the top of HushPine settings offers **Turn HushPine back on**. PineDrama may clear most of what it has saved after those crashes, so you might see its setup screens again, but your HushPine settings survive.

If you can't reach the settings at all, create an empty file named `hushpine-safe-mode` in `Android/data/com.ss.android.ttmd.video/files/`. From a computer with adb that's `adb shell touch /sdcard/Android/data/com.ss.android.ttmd.video/files/hushpine-safe-mode`. HushPine stays paused while the file is there, and Turn HushPine back on deletes it.

### A save didn't finish

If PineDrama closes while saves are still going, the next time you open it the download recovery banner names the ones that didn't finish, or that HushPine can't confirm, and how many of their files are missing. Files that already reached your gallery count as saved and are left alone. Nothing picks a save up again by itself, so save it again if you still want it. The note HushPine keeps for this stays inside PineDrama's own storage and holds no links or tokens.

## Going back

- **To plain PineDrama.** Save your settings first if you might come back (**Backup and restore > Back up settings**). Then uninstall the patched app and install PineDrama from Google Play. Uninstalling clears the app's data, so you'll log in again.
- **To an older HushPine.** Download that release's `.mpp` from the [releases page](https://github.com/SysAdminDoc/HushPine/releases), load it in Morphe Manager as a local bundle, then patch and install as usual. With the same signing key it installs over the current build and keeps your login and settings.

## Supported target

- App: PineDrama, the package `com.ss.android.ttmd.video`
- Version: [48.3.4](https://www.apkmirror.com/apk/tiktok-pte-ltd/pinedrama-short-dramas/pinedrama-short-dramas-48-3-4-release/), on APKMirror since 2026-12-23.
- Build: version code 2024803040, arm64-v8a and armeabi-v7a, minSdk 23
- SHA-256 of the APK every patch was verified against: `89c1ea617dc0319dbc708229b31d39b3ec22c27ce48e1f19829cdb49b22ec52a` (48.3.4)
- SHA-256 of the `.apkm` you download: `5e0599957e3c15c87b01f1d6c789bf22fa36766e03604b8965ec322036b0467a`

The first hash is the bundle after merging, so yours can differ if your tool merges it another way. Check the `.apkm` with `Get-FileHash -Algorithm SHA256 .\pinedrama.apkm` on Windows or `sha256sum pinedrama.apkm` on Linux and macOS.

HushPine declares one PineDrama build at a time, the newest stable one it's been checked against. When a newer build is supported, the old one is dropped in the same release. On any other build a patch can fail loudly when its anchor moves, or worse, land in the wrong place. The app's code is ARM only and barely runs on an x86_64 emulator, so use a phone.

## Verify a download

The [latest release](https://github.com/SysAdminDoc/HushPine/releases/latest) ships `SHA256SUMS.txt` beside the `.mpp`. Hash your download with `Get-FileHash -Algorithm SHA256 .\patches-<version>.mpp` (or `sha256sum` elsewhere) and compare it with the line for that file. The bundle is byte reproducible, so you can also build the release's tag yourself and compare the checksum.

## Building from source

You need JDK 21 or newer and an Android SDK set in `local.properties`. No GitHub token is needed, since the Morphe plugin and patcher come from the Gradle Plugin Portal and Maven Central. On Windows, run the runtime tests on JDK 25, since JDK 21 there couldn't replace a file through `File.renameTo`.

```bash
pwsh -File scripts/gen-patch-defaults.ps1
./gradlew :patches:generatePatchesList
./gradlew :extensions:pinedrama:test
./gradlew :patches:test
./gradlew :patches:buildAndroid
```

The patch tests read stock PineDrama from the folder `HUSHPINE_FIXTURE_DIR` names, which [CONTRIBUTING.md](CONTRIBUTING.md) covers along with the release steps. The finished bundle is `patches/build/release/patches-<version>.mpp`, with `bundle.sha256` beside it. Publish that one. The copy in `patches/build/libs` gets turned back into a plain jar by later Gradle tasks, and Morphe Manager then shows zero patches.

To add a language to the settings screen, copy one of the tables under `extensions/pinedrama/src/main/l10n/` (the tab separated `de.tsv` or the Weblate style `in.csv`) to your language code, translate the right column, then run `python scripts/gen-l10n.py` and `./gradlew :extensions:pinedrama:test`. Use the code Android reports, so `in` rather than `id`.

Where things live:

- `patches/`: the Kotlin patches and their fingerprints.
- `extensions/pinedrama/`: the Java code that runs inside PineDrama, with its Robolectric tests.
- `scripts/`: patching and checking scripts, among them the whole-app walk every release has to pass before it goes out.
- `tools/`: release text and What's new generation, plus the test-only probe a device check drives.
- `audit/`: the patch audit. `catalog.json` says how to prove each patch works on a phone, and `results/` keeps what each PineDrama version showed.
- `patches-list.json` is the generated patch catalog. `patches-bundle.json` is the Morphe source index and only changes at release time.
- [App and patch development map](concepts/patch-development.md): the target boundary, the source modules and how to add a patch.

A bundle patched in beside HushPine can hang its own settings off HushPine's. `AddonContractTest` lists what stays put between releases, and anything else in the settings code can move.

## Privacy

HushPine has no server of its own and collects nothing. Everything it adds runs inside PineDrama on your phone.

It goes online by itself for one job. When you save a video, a photo, a sound, a sticker or a profile picture, it downloads that file over HTTPS from the address PineDrama's own data holds for it. It won't fetch from an address on your own network, and those downloads connect directly even when Network proxy is on. Copy the full link for short links, which is off unless you turn it on, uses the same path to see where a short link leads. Network proxy, once you turn it on, also checks that your proxy answers when PineDrama starts and when it comes back to the screen. Anything else, like translating a comment or the removals Account cleanup makes, goes through PineDrama's own code to its servers.

The only web addresses written into HushPine's code are github.com for this project, ko-fi.com for the Support row, which opens in your browser only when you tap it, gitlab.com and gnu.org for licence texts, git.iem.at and central.sonatype.com for the source links in the MP3 encoder's notice, tiktok.com for the share links PineDrama itself uses, support.tiktok.com for TikTok's help page on banned accounts, which opens in your browser only when you tap it, and music.youtube.com for the double tap or long press action that looks a sound up there. `Disable telemetry` also points some of PineDrama's trackers at localhost, which is your phone itself, so what they send goes nowhere. A test fails the build if another address turns up.

The diagnostic report and a feed capture stay on your phone until you copy or save them. They leave out web addresses, login tokens and cookies, device ids, the ids of videos, comments and messages, and creator names and handles. The report does name the HushPine settings you've changed, so a bug report shows which switches are on, but never the words, names or addresses you typed into one. Read one through before you share it anyway.

## Credits

HushPine stands on a lot of other people's work, and the licence asks that this stays visible.

- [SysAdminDoc/hushfeed](https://github.com/SysAdminDoc/hushfeed) at commit `f3ab1fc96`, which held these patches until the split. Its changelog has their history.
- [icysymmetra/tiktok-patches-for-morphe](https://github.com/icysymmetra/tiktok-patches-for-morphe), the Metra patches Hushfeed was forked from. Most of the original patch set, the settings framework and the Feature Gate Lab come from there.
- [kveld9/kveld-morphe-patches](https://codeberg.org/kveld9/kveld-morphe-patches/src/tag/v1.23.1) for the optional optimizer patches, adapted from v1.23.1 at commit `fcb1768620b8f98a6dd31e801074589ce9a63356`. That commit was on GitHub, and the project has since moved to Codeberg.
- [ReVanced](https://gitlab.com/revanced/revanced-patches), whose TikTok patches the whole lineage continues, and [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), which upstream was built from.
- [hxreborn/hxreborn-tiktok-patches](https://github.com/hxreborn/hxreborn-tiktok-patches) for the inbox injectors and several feed card filters.
- [BlueDragon4251/tiktok-patches-for-morphe](https://github.com/BlueDragon4251/tiktok-patches-for-morphe) for the gate recorder and the download quality ideas.
- eduardo3677-ai's tiktok-patches-for-morphe for Ghost mode. The repository is gone from GitHub.
- [na-x-ril/onlynazril-patches](https://github.com/na-x-ril/onlynazril-patches) for Show commenter handle and region, the imported font in Use system font, and Profile background.
- [@lyyako](https://github.com/lyyako) for the sanitize sharing links hook, the seekbar patch, the anti-recording patch, `Open external links directly` and `Always show publish date`.
- [@oscski](https://github.com/oscski) for `Disable the long press repost`.
- [@inxomnyaa](https://github.com/inxomnyaa) for `UI scale` and `Smaller text sizes`, which came to HushPine through Hushfeed.
- The [Morphe](https://github.com/MorpheApp) team for the patcher, the manager and the patches template.

Files that came from another project keep their original notices, and files written here say so in their header. The notices are also in the app, under HushPine settings > About HushPine > Licenses, because Morphe asks that they reach whoever uses the software as well as whoever reads the source.

## Notes

- HushPine is not affiliated with TikTok, PineDrama, ByteDance or Morphe. "For Morphe" describes compatibility, nothing more.
- Patching a client PineDrama didn't ship is your call. Some accounts may see CAPTCHA checks or find that follows don't land on patched builds.
- TikTok can see `Disable telemetry`, `Hide CAPTCHA popups`, `Hide the risk control CAPTCHA` and `Keep unsent messages`, and using them might get your account banned. Morphe leaves them out of the default selection. If you patch them in anyway, their switches start off and carry a red warning in HushPine settings.
- Everything HushPine adds runs inside PineDrama, as PineDrama, with its permissions. Installing a patched build is the same trust decision as installing any app, and the source is here so you can read it first.
- This repository and its [GitHub releases](https://github.com/SysAdminDoc/HushPine/releases) are the only official source. Anything else offering a HushPine build wasn't made here.
- Bugs and concrete feature requests go in the [issue tracker](https://github.com/SysAdminDoc/HushPine/issues), with the PineDrama version and the patch involved. Questions and general chat go in [Discussions](https://github.com/SysAdminDoc/HushPine/discussions).

## License

GPLv3, inherited from the projects HushPine was built on. See [LICENSE](LICENSE) and [NOTICE](NOTICE). The same notices are reachable on a patched phone under HushPine settings > About HushPine > Licenses.
