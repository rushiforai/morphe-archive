# Changelog

## Unreleased

* **Docs:** The README's install steps drop the notes about 0.4.0's older PineDrama and Manager versions now that 0.5.0 is out.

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

