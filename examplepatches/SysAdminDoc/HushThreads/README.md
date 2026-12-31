![HushThreads. Keep the thread. Cut the noise.](assets/readme-hero.png)

<p align="center">
  <a href="https://github.com/SysAdminDoc/HushThreads"><img src="https://img.shields.io/badge/version-0.0.20-000000" alt="Version 0.0.20"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="License GPL-3.0"></a>
  <img src="https://img.shields.io/badge/platform-Android%209%2B-3DDC84" alt="Platform Android 9+">
  <img src="https://img.shields.io/badge/Threads-460.0.0.49.74-000000" alt="Threads 460.0.0.49.74">
  <img src="https://img.shields.io/badge/for-Morphe%20Manager%202.13.0%2B-8A2BE2" alt="For Morphe Manager 2.13.0 or newer">
</p>

<p align="center">
  <a href="https://ko-fi.com/X8K126YVER">
    <img height="42" src="https://storage.ko-fi.com/cdn/kofi2.png?v=3" alt="Buy me a coffee on Ko-fi" />
  </a>
</p>

<p align="center">
  <sub><em>If HushThreads makes Threads better for you, a coffee helps me keep testing patches and maintaining them as Threads changes.</em></sub>
</p>

# <img src="assets/icon.png" width="36" alt=""> HushThreads

HushThreads is a Morphe patch bundle for Android that takes the ads out of Threads and cuts down what the app reports back to Meta. Morphe Manager applies it to the Threads app on your own phone, and the result has a HushThreads page in its settings with switches for nearly everything it does.

Sponsored posts and suggested-account cards leave your feed before Threads shows them. Shared links lose their tracking tags, and a short `/share/` link becomes the post's own link. Web links open in your browser instead of Threads' own, with its click tracker skipped. You can also save photos and videos, keep your place in the feed, stop autoplay and make dark mode pure black.

The latest release is [v0.0.20](https://github.com/SysAdminDoc/HushThreads/releases/tag/v0.0.20), with 40 patches. It's for Threads 458.0.0.54.164 on all ten APKMirror variants. The source build has moved to Threads 460.0.0.49.74, which ships in the next release. What changed in each version is in the [changelog](CHANGELOG.md).

[Add to Morphe](https://morphe.software/add-source?github=SysAdminDoc%2FHushThreads) | [Download a release](https://github.com/SysAdminDoc/HushThreads/releases/latest) | [Browse the patches](#patches)

HushThreads only comes from this repo, github.com/SysAdminDoc/HushThreads, and you add it through Morphe Manager. It's a patch bundle for Android, so it never ships a Windows program or a ready-made APK, and a site offering either one under this name isn't mine.

## Install

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager) 2.13.0 or newer.
2. Add HushThreads as a patch source: https://morphe.software/add-source?github=SysAdminDoc%2FHushThreads
3. Get Threads 460.0.0.49.74 (`com.instagram.barcelona`) in one of the builds in the [table below](#supported-threads-build), on Android 9 or newer. If you're installing the v0.0.20 release instead, get Threads 458.0.0.54.164. If you're on an older Threads, update it to 460 before you patch the source build.
4. Uninstall the stock Threads. A patched Threads can't install over Meta's signed copy. If you'd rather keep it, add `Change package name` (and `Change app name`, so you can tell them apart) and the patched one installs beside it as a second app with its own sign-in.
5. In Morphe Manager, pick that file and patch. The default selection has every patch except the seven the [Patches](#patches) section names, so you don't need Expert mode.

To add one of those seven, turn on **Settings → Patching → Expert mode** in Manager before you pick the file. If you saved your own selection in Expert mode before, Manager may keep using it, so look over the list once.

The source build patches Threads 460 only. Each release moves to the newest stable Threads and drops the one before, so v0.0.15 is the last release for 451.0.0.51.80, v0.0.16 the last for 452.0.0.50.64, v0.0.17 the last for 454.0.0.54.79, v0.0.18 the last for 455.0.0.55.72, v0.0.19 the last for 457.0.0.57.74 and v0.0.20 the last for 458.0.0.54.164. If a patch can't find what it needs in your build, patching stops with a message naming it, so you don't end up with an app where that patch does nothing.

In 2027 Android developer verification reaches every certified phone (it started on 2026-09-30 in Brazil, Indonesia, Singapore and Thailand), and a patched Threads signed with your own key counts as an app from an unverified developer. You can still install it over ADB, or through Android's advanced install flow, which is a one-time setting with a one-day wait.

### Supported Threads build

| Threads version | Version code | Android floor |
|---|---|---|
| 460.0.0.49.74 | 513008701 (arm64-v8a, 480dpi) | Android 9 |
| 460.0.0.49.74 | 513008705 (arm64-v8a, 480dpi) | Android 9 |
| 460.0.0.49.74 | 513008725 (armeabi-v7a, 480dpi) | Android 9 |
| 460.0.0.49.74 | 513008726 (arm64-v8a, 480dpi) | Android 9 |

Release checks run on these stock bundles. Not sure which one you downloaded? From a checkout of this repo, run `python scripts/identify-apkm.py path/to/download.apkm`. It prints the build's name when the file's SHA-256 matches one below, and tells you when it matches none.

```text
24b20936238b2ef033bc528a0ea1f89b46ea472270b8f64eafc112c654cebc54  threads-460.0.0.49.74-513008701.apkm
af3d2ab1c477eb671607847decc517b56f65e4f2ffb4463b5b2a42247cc2e982  threads-460.0.0.49.74-513008705.apkm
c152d5bdc3187f59184c4c04052de67888b7cd377611c2a2cab1a071cceeae01  threads-460.0.0.49.74-513008725.apkm
ff19e5436d792f8ae3e55b16df98b0ee667c0c8fa6e3cb1276f2025df8125abf  threads-460.0.0.49.74-513008726.apkm
```

A copy from another site may be packed differently and have another hash. HushThreads matches the Threads version name, so any 460.0.0.49.74 build works. The table lists the four APKMirror variants checked here. APKMirror has no x86 build of 460 yet. Threads' own armeabi-v7a build installs on Android 8, but HushThreads needs Android 9.

## Keep your signing key

Morphe Manager signs the patched Threads with a key it makes on your phone, and Android only installs an update over your patched Threads when it carries that same key. Back it up right after your first patch. In Morphe Manager, open Settings, then Signing key under Backup, and tap Export. (Export shows up once Manager has made its key, which happens with your first patch.) Keep the `Morphe.keystore` file somewhere private, since anyone who has it can sign an APK your phone will accept as an update.

On a new phone, import the key before you patch anything. Reinstalling Manager or clearing its storage makes a new key, and with a different key the only way forward is to uninstall the patched Threads and sign in again.

## Patches

HushThreads has 51 patches. Morphe Manager's default selection has all but seven: `Change app name`, `Change package name`, `Change version code`, `Custom launcher icon`, `Remove share targets`, `Skip analytics batch alarm` and `Trust user-added certificates`. The first six change Threads when you patch and have no switch to undo them; `Skip analytics batch alarm` is experimental and follows `Disable analytics`. The first two make a second app you install beside Threads, with its own sign-in. Most of the others have a switch in HushThreads settings, and each row below says where it is and how it starts.

| Patch | What it does |
|---|---|
| `Block background-return feed refresh` | Keeps your place in your feed when you leave Threads and come back within ten minutes. Pulling down to refresh still loads new posts. Good if you hate losing the post you were reading. Starts off. Turn it on in HushThreads settings > Feed. |
| `Change app name` | Changes the name under the app's icon, so a copy you install beside Threads with Change package name is easy to tell apart. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| `Change package name` | Gives the patched Threads its own package name, so it installs beside the Threads you already have instead of over it. It's a separate app with its own sign-in. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| `Change version code` | Raises the version number as high as Android allows, so Google Play won't offer Meta's updates over it. Going back to stock Threads means uninstalling, which deletes its data. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| `Custom font` | Shows Threads' text in a font file you pick, a .ttf or .otf. Icons keep their own font. Starts off. Turn it on and pick the file in HushThreads settings > Appearance, then restart Threads. |
| `Custom launcher icon` | Swaps the Threads icon on your home screen for the HushThreads logo, with a one-color version for themed icons, so a patched copy is easy to spot. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| `Disable analytics` | Stops Threads from sending most of its usage reports to Meta. A few may still get through. Good if you'd rather share less about how you use the app. On by default. Turn it off in HushThreads settings > Privacy. |
| `Disable screenshot detection` | Threads isn't told when you take a screenshot. It stops watching your photos for new screenshots. Good if you want to screenshot without Threads noticing. Starts off. Turn it on in HushThreads settings > Privacy. |
| `Disable swipe to Search` | Stops a sideways swipe on your feed from sliding into Search. The Search button still opens Search. Threads only has the swipe on some accounts. Good if you keep landing in Search while you scroll. Starts off. Turn it on in HushThreads settings > Feed. |
| `Disable video autoplay` | Videos in your feed wait for a tap instead of playing as you scroll. Good for a calmer feed and less data use. Starts off. Turn it on in HushThreads settings > Feed. |
| `Disable video looping` | Videos play once and stop at the end instead of starting over, which saves data and battery on long ones. Starts off. Turn it on in HushThreads settings > Feed. |
| `Don't save recent searches` | Accounts and words you search for stay out of your Recent list, in Search and in messages, and Threads stops telling Meta which results you open. Searches already there stay until you clear them. Good if you share your phone or would rather not keep a search history. Starts off. Turn it on in HushThreads settings > Privacy. |
| `Filter comments` | Leaves out the replies to a post that match words or domains you list, such as the shop link a spam reply ends with, before Threads shows them. A second switch under it also hides any reply with a web link. The replies that stay keep their order. Starts off. Turn it on and add your list in HushThreads settings > Comments. |
| `Filter feed posts` | Leaves out the posts in For you and Following that match the words or domains you list for Filter comments, before Threads shows them. It reads a post's text, its caption and the address of any link card on it. The posts that stay keep their order. Starts off. Turn it on in HushThreads settings > Comments. |
| `Fix notification setup crash` | Stops a crash Threads can hit on Android 12 and later when it signs up for notifications the old way, which it only does when Google Play services is very old or turns down the newer way. Notifications work as before. Works as soon as you patch it in, with no switch. |
| `Floating tab bar` | Turns the tab bar at the bottom into a rounded, see-through bar that floats over your feed, with a soft shadow and a highlight behind the tab you're on. It slides away as you scroll down and comes back when you scroll up. Its colors follow light mode, dark mode and `Pure black dark mode`. Starts off. Turn it on in HushThreads settings > Appearance. |
| `Full size profile pictures` | Opens a profile picture full size when you tap it on a profile, so you can zoom in and save it, instead of Threads' small circle. Starts off. Turn it on in HushThreads settings > Appearance. |
| `Hide Activity suggestions` | Takes accounts to follow and suggested threads out of your Activity list. Likes, replies, follows and requests stay. Starts off. Turn it on in HushThreads settings > Feed. |
| `Hide ads` | Removes sponsored posts from your feed and from under the posts you open before Threads shows them, so they leave no gap. On by default. Turn it off in HushThreads settings > Feed. |
| `Hide AI-labeled posts` | Takes posts marked as made with AI out of For you and Following, and reposts of them. It goes by the AI label Threads puts on a post, so one nobody labeled still shows. Starts off. Turn it on in HushThreads settings > Feed. |
| `Hide ghost post bubbles` | Takes the ghost post bubbles off profile pictures, on profiles and in the row at the top of your feed. The pictures and the ghost posts themselves stay. Good for a calmer look. Starts off. Turn it on in HushThreads settings > Appearance. |
| `Hide interest prompts` | Takes away the "Interested in this post?" card under posts, and "Is this relevant to your search?" in search. Nothing is answered for you, the buttons just aren't there. On by default. Turn it off in HushThreads settings > Feed. |
| `Hide live chats` | Removes Live Chats cards from your feed before Threads shows them, leaving ordinary posts untouched. Starts off. Turn it on in HushThreads settings > Feed. |
| `Hide Meta AI` | Takes away the Ask Meta AI buttons Threads puts outside a chat. They're on a trend's search results, in search suggestions, in an empty inbox, on a post's page (an offer and a tip) and in a post's menu. Search and your messages work as before, and the Trending list keeps its AI summaries. Starts off. Turn it on in HushThreads settings > Feed. |
| `Hide trends and promo cards` | Takes the trends ticker and the welcome card off the top of For you, and the trending topic cards out of your feed. Starts off. Turn it on in HushThreads settings > Feed. |
| `Hide notification prompts` | Keeps Threads from asking you to turn on notifications, like the "Your notifications are off" card in Activity and the prompts in your messages after you share a post. Your notification settings don't change. Starts off. Turn it on in HushThreads settings > Appearance. |
| `Hide post buttons` | Takes the like, reply, repost, share and save buttons off posts and replies, each on its own switch. A hidden button's count goes with it. Good if you keep tapping one by mistake. Every button starts out showing. Pick the ones to hide in HushThreads settings > Posts. |
| `Hide reposts` | Takes reposts out of For you and Following, every one of them or only the ones by accounts you list. Original posts, quotes and replies stay, in the order Threads had them. Starts off. Turn it on, and add any accounts, in HushThreads settings > Feed. |
| `Hide suggested people when sharing` | Takes the people Threads suggests off the share sheet, so it lists only chats you already have. Searching still finds anyone. Starts off. Turn it on in HushThreads settings > Appearance. |
| `Hide suggested users` | Removes the cards that suggest accounts to follow, in your feed and on profiles, the Follow suggestions row in Search and the suggested threads under a post you open. Normal posts and reposts stay, and so do a post's replies and the rest of a profile or Search. Good if you only want posts in your feed. On by default. Its three switches are in HushThreads settings > Feed. |
| `Hide that you're typing` | Stops the people you're chatting with from seeing when you're typing. You still see when they type. Starts off. Turn it on in HushThreads settings > Privacy. |
| `Hide that you've seen messages` | Stops the people you're chatting with from seeing that you've seen their messages. You still see when they've seen yours. Starts off. Turn it on in HushThreads settings > Privacy. |
| `Hide the Activity badge` | Takes the red dot or number off the Activity (heart) tab, so new replies and likes don't nag you every time you open Threads. Messages keep their badge, and Activity still lists everything when you open it. Starts off. Turn it on in HushThreads settings > Appearance. |
| `Hide the Create group button` | Takes the Create group buttons off the share sheet, the one beside the search box and the one under Send separately when two people or more are picked. You can still start a group from your messages. Starts off. Turn it on in HushThreads settings > Appearance. |
| `Hide the Instagram button` | Takes the Instagram button off the top of profiles, yours and other people's. The other buttons stay. Good for a tidier profile. Starts off. Turn it on in HushThreads settings > Appearance. |
| `Hold to repost` | Holding the repost button under a post reposts it right away, the way Repost in the repost menu does, instead of starting a quote. A tap still opens the menu, and so does a hold on a post you've already reposted. Starts off. Turn it on in HushThreads settings > Posts. |
| `HushThreads header logo` | Shows the HushThreads logo at the top of your feed instead of the Threads logo. It stays still while the feed refreshes, where Threads' logo spins. Starts off. Turn it on in HushThreads settings > Appearance. |
| `HushThreads settings` | Adds a HushThreads page to Threads where you turn features on or off, pause HushThreads, back up your settings and read the licenses. Open it from Threads' own settings, or long-press the Threads logo at the top of your feed. Works as soon as you patch it in. Each way in has its own switch under Pause, backup and diagnostics, and the last one that's on stays on. |
| `Max image quality` | Loads photos at the largest size Threads has, instead of one picked for your screen. Photos look sharper but use more data. Starts off. Turn it on in HushThreads settings > Feed. |
| `Open links in browser` | Opens links you tap in your regular browser instead of inside Threads, and skips Threads' link tracking. Threads, Instagram and other Meta pages still open in Threads. On by default. Turn it off in HushThreads settings > Privacy. |
| `Pure black dark mode` | Makes Threads' dark mode truly black instead of dark gray behind your feed and posts. It looks deeper and can save battery on OLED screens. Starts off. Turn it on in HushThreads settings > Appearance. |
| `Remove share targets` | Takes Threads out of the share menu in other apps, so it isn't offered when you share a link, photo or video. Sharing from Threads still works. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| `Remove the advertising ID` | Stops Threads from reading your phone's advertising ID. It gets a string of zeros instead. Good for making your phone harder to track across apps. Works as soon as you patch it in, with no switch. |
| `Restore screens on re-signed builds` | Fixes Threads screens that fail on a patched app because they check who signed it. Also lets Threads share sign-in with an Instagram signed with this build's key, and makes the share sheet's tiles open patched Meta apps. Works as soon as you patch it in, with no switch. |
| `Sanitize sharing links` | Removes tracking tags from links you copy or share from Threads, and turns short share links into the post's own link. The link still opens the same post. You can also have those links open on a website you name. On by default. Turn it off in HushThreads settings > Privacy. |
| `Spoof SIM region` | Threads sees a SIM and network from a country you pick, with one of that country's real carriers, instead of your own. Meta can still go by your connection and your account. Starts off. Turn it on in HushThreads settings > Privacy. |
| `Save photos and videos` | Adds Save to a post's menu, below Copy link. It saves the photo or video to your gallery, every page of a carousel too, and on a text post it saves the video that post links or quotes. Separate switches in Downloads, off at first, can also write the poster, the post's text and the replies Threads already loaded to a text file in Documents with each saved video, with each reply's date and the like, repost and forward counts if you want them. Saved posts in Downloads plays a saved video next to the replies its text file kept, offline. Good for keeping posts you like. On by default. Turn it off in HushThreads settings > Downloads. |
| `Show exact post times` | Posts and replies show the date and time they went up instead of 3h or 2d, in your phone's 12 or 24-hour format. A second switch keeps 3h or 2d next to it for posts from the past week. Good if you want to know exactly when something was posted. Both start off. Turn them on in HushThreads settings > Posts. |
| `Skip analytics batch alarm` | Experimental, excluded by default. Skips new analytics batch alarms while `Disable analytics` is active with full address coverage. Existing alarms can still fire; turning `Disable analytics` off or pausing restores normal scheduling on the next trigger. |
| `Strip photo location and camera data` | Photos you post go up without the GPS location and camera details saved in them, such as the phone's model and when the photo was taken. Threads uploads a copy of each JPEG without them, still turned the right way up, and the picture itself doesn't change. Videos and other files go up as they are. Starts off. Turn it on in HushThreads settings > Privacy. |
| `Trust user-added certificates` | Lets Threads accept security certificates you installed yourself, such as for a work network or a debugging proxy. Meta's own checks stay, so a proxy can't read most traffic. It isn't selected by default. Works as soon as you patch it in, with no switch. |

The switches in the Appearance section and the post button switches under Posts take effect after you restart Threads, except `Full size profile pictures`, `Hide the Create group button` and `Hide suggested people when sharing`, which apply the next time you open a picture or the share sheet. A green Tap to apply changes bar shows at the bottom of HushThreads settings when you flip one. Tap it and Threads restarts and opens HushThreads settings again on the page you were on.

## Settings

In Threads, open your profile, tap the settings button at the top and tap HushThreads, just above More settings. You can also long-press the Threads icon on your home screen and tap HushThreads, or open Threads' App info page and tap Additional settings in the app (Samsung phones call it Configure in Threads). A long press on the Threads logo at the top of your feed opens it too, even while HushThreads is paused. The logo ignores taps and holds while the feed is loading or refreshing, so wait for it to settle. With TalkBack on, the logo reads as "Threads".

Don't want all of those? Under Pause, backup and diagnostics, `Settings shortcut on the app icon`, `Settings row in Threads' settings` and `Open settings from the logo` each take one away. The last one that's on can't be turned off, so you always have a way back in, and App info works whichever ones you keep.

**Saved posts**, at the top of Downloads, lists the videos you saved. Tap one to play it with the replies its text file kept, without going online. Tap a reply to read its thread on its own, and Back takes you to where you were. A reply's GIF shows as its link. Each save notes its video in a short list kept in Threads' private storage, out of backups, so the page can find it again.

**Pause** at the top of the home page turns every feature off at once and keeps your choices. Settings can be saved to a file and restored, and a diagnostic report can be exported for bug reports. Reports keep counts, not your posts or links, and they leave out file paths. Look one over before you share it anyway.

If Threads crashes within a minute of starting three times in a row, HushThreads pauses itself and says why at the top of its settings. Your switches stay saved. Tap Resume and restart Threads to turn it back on. A crash in that first minute is kept, so the next diagnostic report you export shows what crashed and which switches were on. Threads has a crash guard of its own. Five quick crashes inside four hours make it delete its data, which signs you out and clears HushThreads' settings. Safe mode usually gets there first, but it can't help when the crash comes from one of the patches without a switch. If Threads keeps crashing, patch again without them.

<p><img src="assets/settings-overview.png" width="320" alt="HushThreads settings with the logo, name, Pause and search in the top bar over the categories: Privacy, then Feed, Comments, Posts and Links under Content, Downloads and Appearance"><img src="assets/settings-privacy.png" width="320" alt="The Privacy page with its name in the top bar, the category tabs under it, the shared links website, browser and analytics rows, and a red ! Meta can see this line under the switches Meta can notice"></p>

## Signing in

Tap Log in with Instagram and enter your Instagram username and password. Threads can ask twice whether to save your login info. Tap Not now each time if you don't want it saved. Passkey sign-in won't work on a patched Threads, because Meta only lets its own signed copy use your passkeys. Your password still does.

If you also patch Instagram with [HushGram](https://github.com/SysAdminDoc/HushGram), sign both with the same Morphe Manager key. Threads then shows your Instagram account as a tile on its login screen, and tapping it signs you in without your password. With a Root Mount install you can sign in on stock Threads first, and the mounted build keeps that session.

## Help

- **Threads says your password is wrong when it isn't.** Reset your Instagram password and sign in with the new one. That fixed it in [issue #3](https://github.com/SysAdminDoc/HushThreads/issues/3).
- **A feature you used stopped after updating from v0.0.12 or older.** `Block background-return feed refresh`, `Disable screenshot detection`, `Disable video autoplay`, `Max image quality` and `Pure black dark mode` joined the default selection in v0.0.13 with their switches off. Turn yours back on in HushThreads settings.
- **Instagram says "Sorry, we weren't able to load that website" when you tap a Threads post.** That message is Instagram's, not a patch you're missing. The regular Instagram app only hands posts over to a Threads signed by Meta, and a patched Threads carries your Morphe Manager key instead. Patch Instagram with [HushGram](https://github.com/SysAdminDoc/HushGram) in the same Morphe Manager, so both carry one key, and Instagram sends Threads posts and profiles to HushThreads. Opening the post from inside Threads works either way, and the Links section in HushThreads settings says all this when it finds Meta's Instagram on your phone. Reported in [issue #8](https://github.com/SysAdminDoc/HushThreads/issues/8).
- **Android won't install the patched app.** Uninstall the stock Threads first. An update to your patched Threads needs the same signing key as the copy on your phone.
- **Android says `INSTALL_FAILED_NO_MATCHING_ABIS`.** The Threads file you patched was built for a different processor. Get the variant in the [table above](#supported-threads-build) that matches your phone's CPU (most phones are arm64-v8a) and patch it again.
- **Patching stops with a patch's name.** That usually means your Threads isn't the supported build. Check the Threads version name against the [table above](#supported-threads-build).
- **Patching other apps too?** Hush has sources for them: [Hushfacebook](https://github.com/SysAdminDoc/HushFacebook) for Facebook, [HushGram](https://github.com/SysAdminDoc/HushGram) for Instagram, [HushMessenger](https://github.com/SysAdminDoc/HushMessenger) for Messenger, [HushPine](https://github.com/SysAdminDoc/HushPine) for PineDrama, [HushPinterest](https://github.com/SysAdminDoc/HushPinterest) for Pinterest, [HushTelegram](https://github.com/SysAdminDoc/HushTelegram) for Telegram, [Hushfeed](https://github.com/SysAdminDoc/HushFeed) for TikTok and [HushTumblr](https://github.com/SysAdminDoc/HushTumblr) for Tumblr. Each one is a separate source in Manager, so add only the ones for apps you patch.

## Your Threads account

Assume Meta can tell. A patched Threads is signed with your key instead of Meta's, and Threads checks that signature in places. Meta could also notice the analytics uploads that stop arriving. HushThreads doesn't post, like, follow or message for you, and it doesn't change how you sign in. Your feed still comes from Meta's servers, ads included, and the ads are removed on your phone after they arrive.

Meta's terms ask for its permission before anyone modifies its apps. I haven't heard of an account suspended over a patched Threads, but this is a young project, so that doesn't prove much. Threads runs on your Instagram account, so a Threads ban can reach it, and in one report from October 2026 a ban took the linked Instagram and Facebook accounts too. Turn on two-factor authentication before you patch. If you'd rather not risk the account you care about, try HushThreads with a spare account first.

## Privacy

HushThreads doesn't collect anything and has no server. The patched app goes online on HushThreads' behalf for two things only.

- **A save you ask for.** Tap Save in a post's menu and HushThreads fetches that post's photos or videos over HTTPS from Meta's media servers (`cdninstagram.com`, `fbcdn.net` and `fbsbx.com`), where Threads loads them from too. Any other address is refused. The request carries no cookie or password, even through a proxy, and any cookie the server sends back is dropped.
- **The release check**, which is off until you turn it on. Then it asks `api.github.com` for the latest release at most once a day when Threads starts, and again when you tap Check now. The request sends `HushThreads/<version>` as its User-Agent and carries no cookies and nothing about you or your phone. GitHub sees your IP address, as any site you visit does.

The About section and the Licenses window link to `github.com`, `gitlab.com` and `www.gnu.org`. Support HushThreads at the bottom of the settings home page links to `ko-fi.com`, and the help page under If your account gets suspended is on `help.instagram.com`. Those open in your browser, and only when you tap one.

`Disable analytics` points the analytics uploads it recognizes at `127.0.0.1`, on a port nothing listens on, so they fail on the phone. Other telemetry isn't covered. `Open links in browser` hands Android only the real address behind Threads' click tracker, with tags like `fbclid` removed. Links to Threads, Instagram, Facebook, Messenger and Meta stay in Threads, because sign-in and Accounts Center need its session. Ads go through the same check, from the link button or a swipe up in the photo viewer, and so do the links on a lead form.

## Verify a download

Only trust a bundle from this repo's [Releases](https://github.com/SysAdminDoc/HushThreads/releases) page. Each release ships `SHA256SUMS.txt` beside the bundle, along with a CycloneDX SBOM and a release receipt recording the Threads build every patch was checked on. Compare the `.mpp` hash with your download. For v0.0.20 it's:

```text
43f4f7f70729c6c224f2d0987c934e764315ed6c501826e2d4905e149b9eeed5  patches-0.0.20.mpp
```

On Windows, run `Get-FileHash -Algorithm SHA256 .\patches-0.0.20.mpp`. Inside the patched app, the About section in HushThreads settings shows the bundle's payload hash and the source it was built from.

Releases from v0.0.17 on are signed. Morphe Manager shows the signer when you add or update the source, and it should read `d0d2 eda0 b978 70da`. Manager remembers that key from then on and refuses an update signed by any other, or by none. The full public key is in [`morphe-signing.pub`](morphe-signing.pub).

## Reporting a problem

Use [Issues](https://github.com/SysAdminDoc/HushThreads/issues) for bugs and [Discussions](https://github.com/SysAdminDoc/HushThreads/discussions) for questions. Include your Threads version and version code, your Morphe Manager and HushThreads versions, how you installed it, and what you expected to happen. A diagnostic report from HushThreads' settings helps a lot. A report closes once you confirm the fix works, or after a few quiet days once I've asked you something or shipped a fix.

## Building and checking

You need JDK 21, the Android SDK and PowerShell 7.5 or newer (Windows PowerShell 5.1 works too). Set `JAVA_HOME` and `ANDROID_HOME`, or set the SDK in `local.properties`. No GitHub token is needed, since everything comes from Maven Central, Google, the Gradle Plugin Portal and JitPack.

The checked-in wrapper uses Gradle 9.9.4. Release checks examine that build-tool version separately from the libraries carried in the bundle.

```powershell
$env:HUSHTHREADS_FIXTURE_DIR = '<fixture folder>'
$env:HUSHTHREADS_DESKTOP_JAR = '<Morphe desktop JAR>'
./gradlew.bat prepareAdvisoryTool
./gradlew.bat :patches:generatePatchesList
./gradlew.bat :patches:buildAndroid
./gradlew.bat :patches:test :extensions:threads:testDebugUnitTest
./gradlew.bat :extensions:threads:lintRelease :extensions:shared:library:lintRelease
./scripts/verify-all-patches.ps1 -Apk '<Threads bundle>' -DesktopJar '<Morphe desktop JAR>' -WorkDir '<scratch folder>'
```

The bundle, its SHA-256 and a CycloneDX SBOM land in `patches/build/release`. Without `HUSHTHREADS_FIXTURE_DIR`, the tests that need real Threads builds skip. They run in `:patches:fixtureTest`, which `:patches:test` runs first. `scripts/install-hooks.ps1` installs the push checks.

A release runs in five stages of `scripts/release/release.ps1`, each with `-Version <version>`, from a clean checkout of main. `prepare` dates the changelog, moves the version strings, regenerates the patch list and rewrites the README's latest-release line for you to review and commit. `preflight` runs the quick checks and pushes. `build` reruns the tests, builds the bundle, writes the receipt from one fixture run per declared build and tags the commit last. `publish` (with `-Intro` and `-Update` text files) creates the GitHub release and downloads each asset back to compare it, and `index` (with `-Summary`) points `patches-bundle.json` at it. A stage won't start before the one it follows, and one that stopped part way can be run again.

Before publishing, run `scripts/walk-app.ps1 -Serial <serial> -OutDir <walk folder>` under an owned device lease. It writes a patch receipt and a walk receipt. To walk that retained install again, use `-SkipPatch -PatchReceipt <walk folder>/patch-receipt.json`. Keep the signed APK, original vendor input and catalog at their recorded paths until publication. An unknown or different install is refused without reinstalling it.

The publish stage also needs `-Walk <walk folder>/walk-receipt.json`. Its catalog must match the bundle's source commit. It rechecks the APK's manifest and embedded bundle identity, the installed hashes from both ends of the walk, every named screen and any recorded problem. Old schema 1 receipts remain historical records and can't qualify a new release. `-Java`, `-DesktopJar` and `-Aapt2` select the validation tools when needed.

Where things live:

- `patches/src/main/kotlin/app/morphe/patches/threads/` holds the patches. `AppCompatibilities.kt` under `patches/.../shared/compat/` names the supported Threads build, and only the newest stable one is declared.
- `extensions/threads/` is the Java code that runs inside Threads, settings screen included. `extensions/shared/` holds the shared library and its translations.
- `patches-list.json` is the generated patch catalog. `patches-bundle.json` is the Morphe source index and only changes at release time.

## Where the patches come from

HushThreads' build, settings, diagnostics and safety checks came from [Hushfacebook](https://github.com/SysAdminDoc/Hushfacebook) at `c15d4f79`. That code carries the notices from [Hushfeed](https://github.com/SysAdminDoc/hushfeed), [Andrew Liang's patches](https://github.com/andrewliang25/morphe-patches), [FroggoMorphePatches](https://github.com/SapitoSucio/FroggoMorphePatches) and the Morphe/ReVanced chain recorded in [NOTICE](NOTICE) and [provenance.json](provenance.json).

The Threads patches are written here, apart from `Disable video looping`, which is forked from [KazeXor Patches](https://github.com/k4z3x0r/kazexor-patches)' Threads patch of the same name. Hide ads hooks the feed-cache merge point that [zeldrisho](https://github.com/zeldrisho/morphe-patches) identified, with its own implementation. `Don't save recent searches` is ported from [HushGram](https://github.com/SysAdminDoc/HushGram)'s Instagram patch of the same name, since Threads runs Instagram's search code, and `Hide that you're typing` is HushGram's too, fitted to Threads' own messages. [sources/threads-sources.json](sources/threads-sources.json) records the 18 other Threads patch sources that were looked at and what each one allows. It also lists HushGram, the Instagram sibling whose save engine, crash report, version code patch and settings screens HushThreads reuses.

Copied code keeps its copyright, author, license and source notices, and gets a `Forked from` line naming the repository and commit. A notice only goes when the code it covers is gone. Outside code ships only after its source is marked adopted in the ledger with its exact commit, a compatible license, a NOTICE entry and a provenance rule, and `ProvenanceTest` checks the headers.

## License

[GPL-3.0](LICENSE), with the Morphe section 7 notices carried in [NOTICE](NOTICE). HushThreads has no connection to Meta or to the Morphe project, and neither endorses it. Threads, Instagram and Meta are trademarks of Meta Platforms, Inc.
