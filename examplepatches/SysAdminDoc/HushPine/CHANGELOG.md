# Changelog

## Unreleased

* HushPine's settings have a new look. Cards are dark grey with no outline and rows are shorter. The page's name and a search button sit in the top bar, and the tabs along the top are plain text with a line under the page you're on. A switch's `?` sits right beside the switch now, and the red ! leads the line that says TikTok can see it.
* When several rows on a card wait on one switch, the card says "Turn on X first." once instead of on every row. A short choice, like a video quality, shows at the end of its row.
* The account card at the top of the settings is one sentence now. Its **See them** button lists every switch TikTok can see. The whole note is still under About HushPine.
* `Report a problem`, `Export settings` and `Import settings` show just their names. What each one does is behind its `?`.
* The status card and HushPine's dialogs lost their outlines, and buttons like Diagnostics and Close are plain text now.
* With Clean full screen on, the full screen viewer no longer shows the title and uploader for three seconds each time it opens or a new episode starts. A tap on the video still brings them up (#15).
* New patch, `Hide TikTok's sticker sets`. It takes the sets TikTok adds for you, and any from its sticker store, out of the sticker panel in comments and chats. Sets you made yourself stay. Like the other sticker patches it needs PineDrama from Google Play, since the APKMirror bundle has no sticker panel. Ported from Hushfeed.
* New patch, `Hide hashtag page button`, for the camera button at the bottom of a hashtag page. Ported from Hushfeed.
* New patch, `Hide caption extras`, with three switches under Feed screen. One turns the words PineDrama marks for a search back into plain text. Another leaves the hashtags out of captions on videos and photo posts (mentions stay), and the third hides the See translation link. Ported from Hushfeed.
* New patch, `Split activity list`. The Inbox's Activity page shows your newest comments on top and likes underneath, each scrolling on its own. A bar between them swaps the two lists or hides the lower one. Ported from Hushfeed.
* New patch, `Smaller text sizes`. PineDrama's own Text size slider, under Settings and privacy > Accessibility, gets three more stops below its smallest, so more fits on screen. Ported from Hushfeed.
* `Advanced downloads` lets you pick episodes in the player's numbered episode grid too. Save loads each picked episode first, and a locked paid episode never gets a circle. The circle there is a small one in the corner, so you can still read the episode number and tapping it still plays.
* The number view of a playlist's or drama's episode sheet takes the pick circles too. Only episodes PineDrama has already loaded and you can watch get one.
* New patch, `Translate one comment`. It adds Translate under each comment and reply and shows the comment in every language you list in HushPine settings > Comments. Ported from Hushfeed.
* New patch, `Group likes per comment`. The Inbox's Likes list gets one row for each comment or video people liked, with everyone counted, instead of a new row every few likes. Ported from Hushfeed.
* New patch, `Paused video buttons`. While a video is paused, a Translate button sits beside the play icon and opens the frame in Google Translate or Google Lens. Ported from Hushfeed.
* New patch, `Turn profiles and comment pictures on tablets`. On a tablet where PineDrama's main screen turns, a profile opened from search and a comment's picture turn with it instead of flipping to portrait. Ported from Hushfeed.
* New patch, `Account cleanup`, under HushPine settings > Privacy. It can remove all your reposts, clear your Favorites or remove all your notifications, and a date range limits it to older or newer items. Each run counts down first so you can cancel, then removes things one at a time with a pause between each. Ported from Hushfeed.
* `Force dub` reaches dramas now. Dramas never carry separate dub tracks, since PineDrama sends each language as its own copy with the voice and subtitles built in, so the dub list had nothing to pick from. With Force dub on and a language first in `Dub priority`, the drama feed asks for that language's copies while the rest of PineDrama stays in your app language. It starts with the next dramas to load. (#18)
* Captions can have a color and a black outline now. `Caption color` picks white, yellow, cyan, green, pink or orange, and `Caption outline` puts a black edge around each letter, from 1 to 6 steps thick. Both work on dramas, normal videos and the line kept in Clear display. The three caption heights also take a minus number, which moves captions lower than PineDrama's spot. (#19)
* A bigger `Caption size` no longer stacks a caption's lines on top of each other. PineDrama sets each caption line's height for its own text size, and the bigger text kept that height. Lines now grow with the text.
* `Hide search suggestions` takes away the board under your search history too, the one with Top genres, Top searches, Top hits and Just in. Before, it only cleared the suggested words, and that board stayed.
* `Keep the search button` also keeps search results from failing with "Something went wrong" on a patched copy. In some regions PineDrama 48.3.4 builds a results tab only once Google Play has added an extra search piece to the app, and Play never adds it to a patched copy. With the switch on, that tab is built the same way as every other tab. (#16)
* `Save cover` and `Make sticker` show up in a video's share sheet again, and so does the save button on a story's share sheet. PineDrama 48.3.4 renamed the part of the share sheet they read the video from, so none of the three appeared.
* **Tooling:** The bug report form sends people to Pause and diagnostics for the diagnostic report. It still named the old Diagnostics page.
* **Tooling:** The repo's own release script is gone. Releases now run through the shared Hush release driver, which shipped 0.7.0.

## 0.7.0 (2026-12-28)

### Changes

* Retargeted to PineDrama 48.3.4 (version code 2024803040). All 147 patches apply to it. 48.2.3 isn't a target anymore, so update PineDrama before you repatch.
* Clean full screen keeps the progress bar out of sight in clear display along with the bottom bar. Both come back when you tap the video, and a finger still dragging the progress bar keeps it there (#15).
* Portrait videos no longer stretch in clear display with Clean full screen on. Hiding Android's bars made the window taller than the video, so the whole video now fits it, unless you chose Fill the screen (#15).
* With Clean full screen on, the title and uploader stay off a new episode in the full screen viewer whichever way the viewer gets there (#15).
* Hide PineDrama's Auto scroll button now also hides the round Manual scroll button phones show over a video while auto scroll runs. It used to catch only the panel action and the tablet switch.
* `Hide inbox items` no longer skips PineDrama's own update of which Inbox rows are on screen each time the list changes. It was calling that update by a name PineDrama never used, so the update never ran.
* Feed gestures' `Open search` action now uses PineDrama's own `snssdk845221://search` link instead of TikTok's, so a double tap or long press set to open search opens the search page.
* `Create stickers`, `Keep recent stickers` and `Load all saved stickers` now say they need a PineDrama from Google Play, and the README has the steps (#14).
* `Keep unsent messages` (Inbox) is back. It keeps a message in your chat when the other person unsends it, and can mark it as unsent. PineDrama's chat code now comes in a separate part that only Google Play delivers, so it needs a copy saved from Play. It starts off, Morphe leaves it out of the default selection, and its row carries the red ! because TikTok can see it and it might get your account banned.
* Searching HushPine's settings for `telemetry`, `avatar rings` or `sanitize` now finds the right rows. Those words are in the patches' names in Morphe, but the rows never said them.
* Searching HushPine's settings in another language now finds a setting by its English name too, which is the name Morphe and most posts use.
* Typing a setting's whole name in the search now lists that setting first. `Default playback speed` and `Offline videos limit` came up second.
* `App lock` is new. It asks for your fingerprint, face or PIN before PineDrama opens, and again when you come back after a time you pick.
* New `Run beside the store app` lets a copy renamed with Morphe's Clone app patch sign in while the regular PineDrama stays installed.
* Folding phones and tablets get `Foldable split comment view`, which puts comments beside the video when the screen is wide enough.
* New `Block popups` keeps a checklist of PineDrama's popups as they show up. Tick one and it won't come back. The offer to put PineDrama's widget on your home screen is one of them. Sign-in, age and verification screens are never on it.
* New `Remove avatar rings` takes the story and LIVE rings off creators' pictures in the feed, so a tap opens their profile.
* Comments, repost notes and bios can run longer than the app normally allows with the new `Lift text length limits`.
* New `Comment tools` hides comments with words or from accounts you pick and adds a search box to a video's comments.
* New `Subtitle tools` makes captions bigger or bolder and can lift them higher or change the box behind them. `Keep captions in Clear display` leaves the spoken line on screen while everything else is hidden.
* New `Share sheet tools` can take the sharing apps, PineDrama's actions row, Not interested and the Send to row out of the share sheet.
* New `Copy bio and IDs`. A long press copies a bio, and the share sheet gets buttons that copy a display name, username, user ID or video ID.
* Want 1,234,567 instead of 1.2M? The new `Show exact counts` shows full numbers.
* New `Show author region` puts the country a video was posted from next to the creator's name.
* New `Show engagement rate` shows how a video's likes, comments, shares and saves compare with its views.
* New `Show follow status` says on a profile whether that person follows you back, and marks the ones in your follow lists who don't.
* When PineDrama turns down a follow or a like while showing it as done, the new `Follow diagnostics` tells you.
* New `Repost diagnostics` notes each repost and PineDrama's answer in the diagnostic log, for reposts that don't stick.
* New `Block author button` blocks a video's creator in one tap. With Feed filter it can also add buttons that hide the creator on your phone only or skip the video's sound.
* `Mute feed videos` is new. It mutes the feed without touching your phone's volume, so music from another app keeps playing.
* New `Remove voice tools` strips PineDrama's speech recognition libraries while patching, saving about 1.5 MB, and guards the speech engine so pages asking for ASR fail cleanly.
* New `AMOLED dark theme` makes dark mode backgrounds pure black (or a dark color you pick while patching), with an `AMOLED dark mode` switch under HushPine settings > App so PineDrama keeps its own dark grays until you turn it on.
* New `Accent color` swaps PineDrama's red buttons, red text, unread badges and search suggestions for a preset, a custom color, or your Android 12+ wallpaper theme, with optional custom colors for the like heart and save bookmark.
* New `Custom launcher icon` puts PineDrama's adaptive icon on pure black or a color you pick, or swaps the mascot for a square PNG of your own on Android 8 and up.
* Videos get a one-tap Not interested button from the new `Not interested button` patch.
* New `Hide already seen videos` remembers watched videos on your phone and hides them when the feed serves them again.
* New `Hide video overlays` lets you hide the Full screen button, place badges and the regional Report button over videos.
* Leave PineDrama and the video keeps playing in a small window with the new `Picture-in-picture`.
* New `Feed text sizes` lets you resize video descriptions, creator names and post dates on the feed.
* New `Feed and bottom tabs` brings the Feed tabs page to HushPine settings. Pick which tabs stay above the feed and along the bottom, hide the names above the feed, or hide the red counts and dots on the bottom tabs. Home and Profile always stay.
* New `Keep the feed in place` stops a tap on Home or a pull down from reloading the feed, so you don't lose the video you're on.
* New `Show feed buttons` shows PineDrama's own previous, pause and next buttons on the feed without a screen reader running.
* New `Screen time` brings a page of limits you set for yourself. Give the feed a daily number of videos or minutes, lock it now or at set hours, or have the first video wait for a tap. It can also stop the video and leave PineDrama after a while with no touch, in case you fall asleep watching.
* New `Keep the search button` (Feed screen) puts search back on the feed and Discover when PineDrama has taken it away from your account. PineDrama added its own switch for that in a newer version, and it's set per account (#16).
* HushPine's settings can show their categories as a grid of tiles. `Show categories as a grid` is at the bottom of the main page, and the same spot puts the rows back.
* 24 more settings have a picture of what they change behind their `?`, from the story and LIVE rings to comment polls and the buttons HushPine adds to a video.
* The `?` on a settings row is easier to hit, so a near miss doesn't flip the switch next to it. A greyed-out row now says only what to turn on first, and its `?` still tells you what it does.
* Restoring a settings file tells you which privacy switches it turned off and where it sends shared links and saves.
* A setting that needs a restart shows the green `Tap to apply changes` button by itself. A second restart bar used to come up over it.
* The Clear display settings show a crossed-out eye. They used to have a trash can, and they don't delete anything.
* German, Spanish and Portuguese settings text has the umlauts and accents it was missing in a few places.
* Category icons in HushPine's settings aren't cut off at the top and bottom anymore, and the status card lines up with the cards under it.
* HushPine is built against Morphe patcher 2.9.2 now, so it needs Morphe Manager 2.13.0 or newer (morphe-desktop 2.9.0 from a computer). Older Managers won't load it.
* `Hide the Tako bubble` is back under HushPine settings > Feed filter.
* `Stop analytics and tracking` now stops PineDrama's performance and error reports as well. They went out by a route of their own and got past it.
* Pick another order for a profile's videos and the grid you came from follows it when you go back. It used to keep the old order until you opened the profile again.
* **Docs:** The README's install steps drop the note about 0.5.0's PineDrama 48.0.4 now that 0.6.0 is out.
* **Docs:** `Show the progress bar` stops mentioning a seek bar on sound previews. PineDrama 48.2.3 and later have no sound page to put one on.
* **Docs:** The README's patch table adds the 33 new patches, and its install steps and supported target name PineDrama 48.3.4 and 145 patches.
* `Block popups` no longer offers PineDrama's personalized ads choice or the sheet that asks you to link an account. The account sheet could show up in the list as "unknown". Number-only entries an older build saved drop off the list too.
* A diagnostic report now lists the last five times PineDrama closed, newest first. After a freeze or a native crash it also carries the stack Android kept, so a crash that left no Java error can still be read. Ported from HushGram.
* New patch, `Fix notifications on OPPO, OnePlus and realme`. On those phones PineDrama also signs up for OPPO's push service, which only delivers to the app as PineDrama signed it, so those notifications never reached a patched copy. PineDrama now uses Google's push service there, the way it does on a Samsung or a Pixel. Other phones don't change. It's in the default selection, with no switch. It hasn't been tried on one of those phones yet, so a report from one would help. Ported from Hushfeed.
* Pausing HushPine no longer turns off `Look like the store app`, so a paused PineDrama still looks like the Play Store build, the way stock PineDrama does. To check whether that patch is behind a problem, turn off its `Pass PineDrama's install checks` row instead (#16).
* `Look like the store app` also answers PineDrama's Android 9 signing certificate check, the one its passkey sign-in reports.
* The diagnostic report's hook status says what `Look like the store app` answered in that run, or that it's off.
* Settings search finds a setting by its patch's name in Morphe, so typing `Look like the store app` finds its switch.
* New patch, `UI scale`, makes PineDrama's whole interface smaller. Pick a size under `UI size` in HushPine settings > App, then restart PineDrama. Ported from Hushfeed.
* With `Pick videos to save from profile grids` on, episode lists take the pick circles too, like a playlist's parts sheet or the list view of a drama's Episodes sheet, so you can save several episodes in one run. Episodes you haven't unlocked can't be picked.
* Paid episodes you haven't unlocked no longer get a pick circle on any grid.
* **Tooling:** Translations are generated as one shared key table plus a compressed blob per language, which takes about 36,000 lines out of the source. 53 strings nothing showed anymore are gone from every language.
* **Tooling:** Dead code is gone. That's the Friends feed's mutuals-only hooks, and the seen-history Save, Restore and Import screens that no settings page opened.
* **Tooling:** The LIVE recorder is out of the extension, along with other code no patch could reach on PineDrama.
* **Tooling:** The settings screen, the feed filter, the feed filter patch and the Feature Gate Lab are split into smaller files. A settings backup writes its keys in sorted order.
* **Tooling:** The patches use patcher 2.9.0's newer calls, each one declares the PineDrama builds it was checked on, and a warning in the patch tests fails the build.
* **Tooling:** A GitHub workflow runs the unit tests and Android Lint on each push to main and checks that the generated translation tables and patch defaults are current. Gradle gets a metaspace limit so a plain `./gradlew` run doesn't run out of memory, and the release and retarget scripts find Python through one shared helper.
* **Tooling:** Each unit test run empties its temporary folder first. The test JVMs left unpacked class files there on every run (4,674 had piled up here), and Morphe's settings plugin walks that folder before every build, so builds took longer to start the more piled up.
* **Tooling:** Builds with the Morphe patches plugin 2.3.1, which makes its tasks work with Gradle's configuration cache. It brings the same Android Gradle plugin and Kotlin as 2.3.0.
* **Tooling:** The release step says the Morphe Manager floor once in the README's release line. v0.6.0's summary already ended with it, and the tool added it again.
* **Tooling:** The Feature Gate Lab's preset preview test waits for the Lab's own catalog load before it swaps in its test catalog. On a busy machine that load could land between the test's two previews, and the second one only said "Still reading".
* **Tooling:** The checks on GitHub get as far as the tests now. The Gradle wrapper had no executable bit, so every run stopped before it built anything. Three build files that only a fresh Linux machine downloads had no checksum on record either, and the translation checks could only open two of their tables on Windows.
* **Tooling:** Built with patcher 2.9.2, the one Morphe Manager 2.13.0 and morphe-desktop 2.9.0 ship, so the next release needs one of those or newer.
* **Tooling:** Builds no longer need a GitHub token, since nothing comes from GitHub Packages any more.
* **Tooling:** The build classpath moves to jose4j 0.9.6, jdom2 2.0.6.1 and commons-lang3 3.22.0, out of three published advisories.
* **Tooling:** A retarget prints the README's next-release line with both hashes, and a release carries the .apkm hash over.
* **Docs:** The README installs the PineDrama build the published release patches, and names the next one under Supported target.
* **Tooling:** The release test step stops on a stale settings defaults catalog.
* **Docs:** The optimizer credit links kveld9's project on Codeberg, and the Ghost mode credit notes its repository is gone.
* **Tooling:** A fixture test lists every reader of PineDrama's signing certificate with why each one is answered, and fails on a new one.
* **Tooling:** The source notice tests take a Codeberg link as a credit, so the patch tests pass on main again. They only knew GitHub and GitLab links, and three optimizer files credit a project that moved to Codeberg.
* **Tooling:** The store identity code checked the Android version twice in a row, and lint failed the build on the second check. It's checked once now.
* **Tooling:** The tests' wait for background work allows 30 seconds instead of 5, since the first database a test opens can take longer than 5 on a busy machine.

## 0.6.0 (2026-12-12)

### Features

* Feed gestures are back under Feed screen > Gestures. `Double tap` picks what a double tap does, or nothing at all instead of PineDrama's like, and `Double tap by corner` gives each quarter of the video its own choice. `Long press` runs an action you pick, and `Seek from the edges` jumps back or forward when you hold the left or right side. `Swipe left` can open comments or do nothing instead of opening the creator's profile.
* `Confirm before liking` and `Confirm before following` want a second tap within a few seconds, so a stray tap doesn't like or follow anyone. There's a matching switch for comment likes. Taking a like back still happens right away.
* `Stop video looping` (Playback) stops a video at its end instead of starting it over.
* `Stop analytics and tracking` (Privacy) stops PineDrama sending usage and crash reports to TikTok and the ad trackers it uses.
* `Hide CAPTCHA popups` (Feed screen > Popups) skips the puzzle PineDrama shows while you're just browsing. A puzzle right after a like, follow or comment still shows, and so do sign-in and two-step checks.
* `Hide the risk control CAPTCHA` lets `Hide CAPTCHA popups` also skip the puzzle PineDrama's account safety check raises while you browse. SMS and two-step checks always show.
* Those last three start off, and Morphe leaves their patches out of the default selection. Their rows carry a red ! with a plain line saying TikTok can see them and they might get your account banned, and the notice at the top of HushPine settings explains the mark.
* `Hide the share prompt after a like` (Feed screen > Around the video) stops the bubble that asks you to share a video once you've liked it. It works in the feed and on videos you open from a profile, a sound or search.
* `Clean full screen` (Playback) takes the Up next countdown and the title over each new episode off PineDrama's full screen view. In clear display the bottom bar stays hidden until you tap the video, and Android's status and navigation bars hide too. It starts off.

### Changes

* Retargeted to PineDrama 48.2.3 (version code 2024802030). All 112 patches apply to it. 48.0.4 isn't a target anymore, so update PineDrama before you repatch.
* HushPine is built against Morphe patcher 2.9.0 now, so it needs Morphe Manager 2.11.0 or newer (morphe-desktop 2.7.0 from a computer). Older Managers won't load it.
* The Feature Gate Lab's `AI Self` preset is gone, since newer PineDrama builds took its features out of the app.
* The push delivery diagnostics count PineDrama's own push setup (registration, the FCM token and its upload, and messages received) instead of calling it unsupported.
* **Tooling:** The verification probe reads PineDrama 48.2.3's own names in its auto advance watch and its feed, caption and popup probes, so the audit gets a reading instead of a missing owner.
* **Tooling:** The source audit's checks for Keep list position, List search and tap to top, Episodes in full screen and Open on Home match their patch-applied line again.
* **Tooling:** The retarget kit renames class names written without their semicolon, and its next steps name the gate catalog step.
* **Tooling:** The checked smali helpers stop a patch when patcher 2.9.0 compiles a line to more instructions than the patch wrote, as they did when an older patcher dropped one.
* **Docs:** `Look like the store app` says it can help when reward coins won't collect.
* **Docs:** The README's install steps count 112 patches with 13 left to Expert mode, and `Disable telemetry` and both CAPTCHA patches are marked Expert mode only, since Manager doesn't pick them for you.
* **Docs:** The README's install steps drop the notes about 0.4.0's older PineDrama and Manager versions now that 0.5.0 is out.
* **Tooling:** Builds run on Gradle 9.9.4 with its checksum pinned, the Morphe settings plugin 2.3.0 (now `software.morphe.patches` from the Gradle Plugin Portal, with patcher 2.9.0 from Maven Central), Bouncy Castle 1.87, Guava 33.8.0 and annotation 1.11.0. The bundle's file times stay pinned under the new plugin, so building the same commit twice gives the same bytes.
* **Tooling:** The verification probe's inbox snapshot takes its member names from the extension, so a retarget moves both at once.
* **Docs:** The README lists the nine new patches and names the three that might get an account banned. Its Privacy section adds localhost to the addresses in HushPine's code.

### Bug Fixes

* `Don't auto translate these languages` did nothing on PineDrama 48.0.4, so PineDrama still translated captions and comments in the languages you listed. The patch reaches PineDrama's list again, and patching now stops with an error if it can't, instead of going on without it.
* Sorting a profile grid didn't carry over when you opened a video from it on PineDrama 48.0.4, so swiping went in PineDrama's own order. Your sort holds on your own grid and on other people's profiles now.

## 0.5.0 (2026-12-05)

### Features

* HushPine's settings have a new look, the same one the other Hush apps use. Categories sit on cards in five groups, each with a colored icon, and every category opens its own page with Search and chips to jump between pages. When a change needs a restart, a green `Tap to apply changes` button shows under the settings. A short notice at the top says what TikTok, which makes PineDrama, can see. For switches that change how PineDrama looks, the `?` help sheet shows a small before and after picture.

### Changes

* Retargeted to PineDrama 48.0.4 (version code 2024800040). All 103 patches apply to it. 48.0.3 isn't a target anymore, so update PineDrama before you repatch.
* The patches are built with Morphe patcher 2.8.2, which stable Morphe Manager 2.10.2 and morphe-desktop 2.6.3 ship with. This bundle needs Manager 2.10.2 or newer, or morphe-desktop 2.6.3 on a computer. Older Managers won't load it.
* **Tooling:** `patches-list.json` names each option's type again (like `kotlin.Boolean`). Patcher 2.7 stopped bringing kotlin-reflect, so the list generator gets its own copy and the bundle stays without it.
* **Tooling:** The release notes, Morphe Manager's change list and What's new leave out bullets labeled `Tooling` or `Docs`. Those stay in this file only.

### Bug Fixes

* `Show the progress bar` didn't apply with Morphe Manager 2.10 and newer. It applies again.
* Dubbed dramas could stutter, or stall on a muted sound icon, after 0.3.0 and 0.4.0 added PineDrama's original voices as an extra sound track. That track has its own switch now, `Original voices on dubbed copies` under Playback. It starts off, so dubbed dramas play smoothly again like they did in 0.2.0. Turn it on along with `Force original dub` if you want the original voices.

## 0.4.0 (2026-11-28)

### Changes

* Retargeted to PineDrama 48.0.3 (version code 2024800030). All 103 patches apply to it, and every patch that hooks the app's own code was checked again against 48.0.3's code. 47.7.3 isn't a target anymore, so update PineDrama before you repatch.
* The patches are built with Morphe patcher 2.6.0, the version stable Morphe Manager 2.8.0, morphe-desktop 2.4.0 and morphe-cli 2.4.0 ship with. This bundle needs Manager 2.8.0 or newer, or morphe-desktop 2.4.0 on a computer. Older Managers won't load it.

### Bug Fixes

* `Hide floating promotions` also hides the reward task card that slides down over the feed ("You have completed 10% of the task...", with a Claim button) and the coin toast at the top. Neither one shows up, and nothing gets claimed for you.
* `Force original dub` works on dramas that come with PineDrama's AI dub in your app language, like Vietnamese. The copy those play has the same dub mixed into its sound, so the dubbed voice kept playing with the switch on. They now switch to the original voices from PineDrama's own download file, and so do dramas that stream picture and sound separately.

## 0.3.0 (2026-11-25)

### Features

* `List search and tap to top` (on by default) puts a search bar above the History and Favorites lists, on your profile and on the My list tab some accounts have. Type part of a title and it looks through the whole list, loading the rest as it goes. Tap a result to open it. Tapping the tab you're already on, like Dramas in History, also takes that list back to the top. Each half has its own switch in HushPine settings > Profile.

### Changes

* The patches are built with Morphe patcher 2.5.0, the one stable Morphe Manager 2.7.0 and morphe-desktop 2.3.0 ship. The next bundle needs Manager 2.7.0 or newer, or morphe-desktop 2.3.0 from a computer. Older Managers won't load it.
* The release notes on GitHub stop after the update steps now. They no longer end with a Checked list.
* The Feature Gate Lab leaves PineDrama's paid features alone. Gates tied to paid series, subscriptions, Super Fan, LIVE gifts, coins and the like aren't listed any more and can't be saved. A backup or shared profile holding one restores everything else, and a rule saved on one before this stays stored but does nothing.

### Bug Fixes

* Search results show a real tab name when PineDrama's server sends a placeholder like `${drama_tab_name}`. That tab now reads Drama in your app language.
* Saved dramas keep their original sound when PineDrama's app language isn't English. In other languages many dramas play a copy made for that language, with a dub mixed into the sound and subtitles drawn into the picture, and nothing marks it as dubbed. A save used to keep that dub. It now pairs the sharper picture with the sound from PineDrama's own download file, and a batch save does the same.
* `Force original dub` works on those copies too. The sound switches to the original voices from PineDrama's own download file, and the picture stays as it was.
* PineDrama no longer stops a signed-out install at a sign-in page. A new install goes from the age question straight to Home, and a drama you tap in search results opens instead of asking you to sign in. Before, some installs got a sign-in page with no way to close it.

## 0.2.0 (2026-11-13)

### Features

* `Open on Home` (on by default) starts PineDrama on the Home tab every time. It used to open on Discover for some accounts.

### Changes

* Retargeted to PineDrama 47.7.3 (version code 2024707030). All the patches apply to it, and every patch that hooks the app's own code was checked again against 47.7.3's code. 47.6.3 isn't a target anymore, so update PineDrama before you repatch.

## 0.1.1 (2026-11-07)

### Bug Fixes

* Saved posts opened from Favorites play in your Dub priority language. The post's page doesn't list the video's dubs, so it used to switch the audio back to the original. Right after PineDrama started, a dub request could also get lost before the audio tracks loaded.

## 0.1.0 (2026-11-07)

### Features

* `Episodes in full screen` is new. Swipe up for the next episode and down for the previous one in PineDrama's full screen view, and an episode that ends moves on to the next instead of looping. Leave full screen and the portrait player is on the episode you stopped at. It's on by default, with a switch under Playback.
* `Keep list position` is new. History and Favorites on your profile hold your place when you switch tabs or come back from a video, and a list you haven't scrolled still shows what you just watched. It's on by default.
* `Subtitle and dub preference` is new. Give Playback an ordered list of subtitle languages and another for dubs, like `en, original`. Force subtitle and Force dub use the first one a video has, while Force original subtitle and Force original dub keep the video's own track. When nothing on your list exists, PineDrama's own pick plays as usual. Feed filter can also hide videos without one of your subtitles or dubs, and on Mini Drama a page it would empty keeps one video so there's still something to swipe from. A dub language counts only when the video has a dubbed track in it, since subtitles in your language don't mean a drama is spoken in it. Everything here starts off.

### Changes

* The bundle is built on Morphe patcher 2.3.0 now, the one that comes with Morphe Manager 2.5.0 and Morphe Desktop 2.1.0. Update Manager to 2.5.0 or newer before you add this release, since older Manager builds can't load it.
* Retargeted to PineDrama 47.6.3 (version code 2024706030). All the patches apply to it. Every patch that hooks the app's own code was checked again against 47.6.3's code.
* Auto-advance no longer depends on a panel check 47.6.3 dropped, and the streak button patch lets go of a getter the new build removed.
* The Feature Gate Lab's Manage topics and More hashtags per post presets are gone, and AI Self sets one rule fewer. PineDrama 47.6.3 took those gates out of the app.

### Bug Fixes

* What's new shows up again on a PineDrama you first patched with Hushfeed's bundle. The version you'd dismissed there was higher than HushPine's, so the row stayed hidden.
* Picking another language on PineDrama's App language page and tapping Done switches the app's language again. PineDrama waited on a Play Store language download that a patched copy never gets, so nothing changed.

## 0.0.1 (2026-11-01)

### Features

* HushPine starts here. The PineDrama patches used to ship inside Hushfeed's bundle, and they now live in their own repo with their own bundle and signing key. Your settings and saved data carry over when you move from Hushfeed's patches.
* Press and hold any tab at the top of the feed to open HushPine's settings. It used to work on one tab only, and PineDrama's server decides which middle tab you get, so the shortcut could disappear.
* Latest first on Following now leaves alone what you've already scrolled past. It used to reorder the whole list each time PineDrama read it.
* New saves go to `DCIM/PineDrama` by default instead of `DCIM/TikTok`. A folder you picked yourself stays as it is, and files you've already saved don't move.
* Settings no longer describe buttons and rows PineDrama doesn't have. The story save rows are gone, and so are the Balance and TikTok Minis rows for the profile menu, since PineDrama's gear goes straight to Settings and privacy.

