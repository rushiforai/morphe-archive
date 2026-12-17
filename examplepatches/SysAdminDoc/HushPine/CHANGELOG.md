# Changelog

## Unreleased

### Changes

* Retargeted to PineDrama 48.2.4 (version code 2024802040). All 112 patches apply to it. 48.2.3 isn't a target anymore, so update PineDrama before you repatch.
* **Docs:** The README's install steps drop the note about 0.5.0's PineDrama 48.0.4 now that 0.6.0 is out.
* **Tooling:** Each unit test run empties its temporary folder first. The test JVMs left unpacked class files there on every run (4,674 had piled up here), and Morphe's settings plugin walks that folder before every build, so builds took longer to start the more piled up.
* **Tooling:** Builds with the Morphe patches plugin 2.3.1, which makes its tasks work with Gradle's configuration cache. It brings the same Android Gradle plugin and Kotlin as 2.3.0.
* **Tooling:** The release step says the Morphe Manager floor once in the README's release line. v0.6.0's summary already ended with it, and the tool added it again.
* **Tooling:** The Feature Gate Lab's preset preview test waits for the Lab's own catalog load before it swaps in its test catalog. On a busy machine that load could land between the test's two previews, and the second one only said "Still reading".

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

