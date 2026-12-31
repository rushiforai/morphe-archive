![HushPinterest. Keep the pins. Lose the ads.](assets/readme-hero.png)

<p>
  <img src="https://img.shields.io/badge/version-0.0.18-E60023" alt="Version 0.0.18">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="License GPL-3.0"></a>
  <img src="https://img.shields.io/badge/platform-Android%2010%2B-3DDC84" alt="Platform Android 10+">
  <img src="https://img.shields.io/badge/Pinterest-14.47.0-E60023" alt="Pinterest 14.47.0">
  <img src="https://img.shields.io/badge/for-Morphe%20Manager%202.13.0%2B-8A2BE2" alt="For Morphe Manager 2.13.0 or newer">
</p>

<p>
  <a href="https://ko-fi.com/X8K126YVER">
    <img height="42" src="https://storage.ko-fi.com/cdn/kofi2.png?v=3" alt="Buy me a coffee on Ko-fi" />
  </a>
</p>

<p>
  <sub><em>If HushPinterest makes Pinterest better for you, a coffee helps me keep testing patches and maintaining them as Pinterest changes.</em></sub>
</p>

# <img src="assets/icon.png" width="36" alt=""> HushPinterest

HushPinterest is a set of [Morphe](https://morphe.software) patches for Pinterest on Android. It takes promoted pins out of your feed and can hide the pins Pinterest labels as AI. It also adds pin and board downloads, your own browser and share sheet, privacy switches and a long list of small interface fixes, all controlled from a settings page inside Pinterest.

Hide ads, Disable analytics, Strip link tracking, Hide advertising ID and Fix push notifications start on. Every other switch starts off, so a freshly patched Pinterest looks like stock until you turn something on. What changed in each version is in the [changelog](CHANGELOG.md).

The latest release is [v0.0.17](https://github.com/SysAdminDoc/HushPinterest/releases/tag/v0.0.17), with 59 patches. Add this repo to Morphe Manager as a patch source and it'll offer each new release when it comes out.

**[Add HushPinterest to Morphe Manager](https://morphe.software/add-source?github=SysAdminDoc%2FHushPinterest)**

> [!IMPORTANT]
> Keep your signing key. Morphe Manager signs the patched Pinterest with a key it makes on your phone, and Android only installs an update over it when the update carries that same key. Right after your first patch, open **Settings > System > Import & export > Signing key** in Manager and tap **Export**. Keep the `Morphe.keystore` file somewhere private, since anyone who has it can sign an APK your phone accepts as an update. On a new phone, import it before you patch anything.

## Install

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager) 2.13.0 or newer.
2. Add HushPinterest as a patch source with the link above. Or in Manager open **Sources**, tap **+**, choose **Remote** and enter `github.com/SysAdminDoc/HushPinterest`.
3. Get Pinterest 14.47.0. APKMirror has two builds of it, version codes 14478020 and 14478010, both plain APKs for Android 10 or newer, so there's nothing to merge. Either one works. Pick that file in Manager.
4. Patch it with the default selection. It holds every switch, so you don't need Expert mode. GmsCore support, Spoof signature for Google sign-in and Change package name are left out. If you want one, turn on **Settings > Advanced > Expert mode** in Manager and pick it before you patch.

A patched Pinterest can't install over the stock app, because Android only accepts an update signed with the same key. Save anything local you need, uninstall stock Pinterest, then install the patched one. Your boards and pins come back when you sign in. Local settings and drafts don't. If you'd rather keep stock Pinterest, patch with Change package name and the patched app installs beside it as a separate app with its own sign-in.

In Brazil, Indonesia, Singapore and Thailand, Android has been checking who made the apps people install from the big app stores since September 30, 2026, and [Google plans](https://developer.android.com/developer-verification/guides) to check every install on certified phones in 2027. A patched Pinterest is signed with your own key, which no registered developer owns, so once those checks reach Manager's installs you'll need Android's advanced flow first (turn on developer mode, wait a day, then allow apps from unverified developers).

There are Hush patch sources for other apps too: [Hushfacebook](https://github.com/SysAdminDoc/HushFacebook) for Facebook, [HushGram](https://github.com/SysAdminDoc/HushGram) for Instagram, [HushMessenger](https://github.com/SysAdminDoc/HushMessenger) for Messenger, [HushPine](https://github.com/SysAdminDoc/HushPine) for PineDrama, [HushTelegram](https://github.com/SysAdminDoc/HushTelegram) for Telegram, [HushThreads](https://github.com/SysAdminDoc/HushThreads) for Threads, [Hushfeed](https://github.com/SysAdminDoc/HushFeed) for TikTok and [HushTumblr](https://github.com/SysAdminDoc/HushTumblr) for Tumblr. Each one is a separate source in Manager, so add only the ones for apps you patch.

### Signing in

Sign in with your email and a Pinterest password. Google's sign-in button checks the [app's signing certificate](https://developers.google.com/android/guides/client-auth), and a patched Pinterest carries your key instead of Pinterest's, so it won't work.

If you joined through Google or Facebook, or don't know your Pinterest password, tap **Forgot your password?** on Pinterest's login page, enter the email on your account and set a password from the reset link. It's separate from your Google password, and you don't need to unlink Google. [Pinterest's password help](https://help.pinterest.com/en/article/reset-your-password) has the steps.

With [microG-RE](https://github.com/MorpheApp/MicroG-RE) on your phone, Google sign-in can go through it instead. Patch with GmsCore support (it brings Spoof signature for Google sign-in along) and add your Google account in microG-RE's settings. MicroG 8 has a new package name and installs beside MicroG 7, and a patched build only talks to one of them, so pick yours in the patch's MicroG version option. It's set to MicroG 8, the current one. Leave GmsCore support out if you use Google Play services, because it moves Google sign-in and push notifications over to microG-RE.

Spoof signature for Google sign-in on its own is for the XSpoofSignatures LSPosed module. Stock Google Play services never reads what it adds.

### Opening Pinterest links

Android hands a pinterest.com or pin.it link to the Pinterest app only when the app proves it belongs to Pinterest's sites, and a re-signed app can't. To open those links in the patched app, go to its App info page, tap **Open by default**, then **Add link**, and select the Pinterest sites. The Links page in HushPinterest settings has a button that goes straight there.

## Settings

Open Pinterest's settings and tap **HushPinterest**. You can also long-press the Pinterest logo at the top of your home feed, or the Home button in the bottom bar. From your home screen, long-press the Pinterest icon and tap **HushPinterest**. Pinterest's App info page has it too, under **Additional settings in the app** (Samsung calls it **Configure in Pinterest**).

Switches take effect without patching again. A screen that's already open may need reopening, and a few switches need Pinterest to restart. When you flip one of those, a green **Tap to apply changes** button shows up under the page, and tapping it reopens Pinterest on the same settings page. **About your account** sits at the top of the main page until you tap **Got it**. It's one line about the red **!**, and **See them** lists the switches it means. The whole note is under **About** > **About your account**. The bar at the top names the page you're on and has a search button at its end, and a category page shows the other categories as tabs under it. The main page groups its categories on cards under five headings, and two rows near the bottom show them as a grid or put every setting on one long list. On a category page, tap the **?** after a switch's name to read what it does. When it changes how Pinterest looks, two small pictures show it off and on. **Reset to defaults** at the bottom puts that page back the way it started, with an Undo. Switches with a red **!** change what the app tells Pinterest, so Pinterest can see when they're on. **Switches Pinterest can see** on the Privacy page lists them with whether each is on, and **Turn them all off** there turns them off in one tap, with an Undo. **If your account gets suspended**, near the bottom too, says what to do and how to appeal, with a link to Pinterest's help page. **Pause** turns every switch back to Pinterest's own behavior without forgetting your choices. Changes made to the app itself stay in place while it's on. GmsCore support still sends Google sign-in and push notifications to microG-RE, Remove ad tracking permissions keeps those permissions out, Change package name keeps the copy separate, and Disable analytics leaves Firebase's collection flags off in the manifest. To undo those, patch again without them. You can export your switches to a file and import them later, with a preview of every change and one Undo. Or turn on **Keep a backup file** and pick a file once, and HushPinterest saves your settings to it again whenever you change one. The file holds settings only, never your account, media or signing key. **Setup and backup guide** under About explains all of this, and the **Pinterest's own settings** page says where Pinterest keeps the options HushPinterest leaves alone.

<p>
  <img src="assets/screenshots/settings-home.png" width="240" alt="Settings home with a Pause button below its status summary">
  <img src="assets/screenshots/settings-feed.png" width="240" alt="Feed switches on separate navy cards">
  <img src="assets/screenshots/download-visible-pins.png" width="240" alt="Visible-pin picker with All, Images and Videos filters and two pins chosen">
</p>

### Downloads

**Download pins** adds a Download row to a pin's menu. For an image it saves the original when Pinterest's media host has one, or the largest size when it doesn't. For a video it saves the largest version Pinterest supplies, and when that's a stream it joins the parts into one MP4. On a pin with several pictures it asks whether you want the one on screen or all of them. Files go to your Download folder. Turn on **Save in Pinterest's folder** to keep them in Pictures/100PINT/Pins, or use **Pick a download folder**.

From a feed, search or board grid, **Download visible pins** in a pin's menu lets you pick up to 32 pins already on screen. **Download board** scrolls the board to its end for you, up to 5,000 pins, then lets you choose what to save and skips the ones already in Download history. You can stop the loading early and take what's there. Pins inside a board's sections are included once you've opened the section. Turn on **Board folders** to put each board's pins in a folder with the board's name, inside your download folder. If two boards share a name, the second folder gets a number. **Shuffle boards** adds Shuffle to the same menu. It mixes up the pins loaded so far, and the row then reads Original order to put them back. Nothing is sent to Pinterest, and the board's saved order stays as it was. Both pickers can also save the chosen pins' links with **Save list**, as a bookmarks file you can import into a browser or bookmark app, or as a JSON file. Firefox takes each pin's link and title but drops the line under it with the pin's source link, and importing the same file again gives you a second folder. linkding keeps that line as the bookmark's description and updates pins it already has instead of adding them twice. When a batch is over, finished or stopped, **Save results** on its progress dialog writes a JSON file with each pin's id, title and what happened to it. Queued there means Android's download manager took the download, not that the file arrived, so Download history is where to check how each one ended. **Long-press download** adds a Download button to the round menu you get when you hold a pin in a grid, and **Long-press view** adds a View button there that opens the picture full screen, with pinch and double-tap zoom. It opens on the picture the grid already shows and sharpens when the full-size one arrives. Swipe sideways for the pin before or after it in the grid, swipe up or down to close, or tap Open pin to go to the pin itself. **Arrows in View** adds arrow buttons for the same moves. **Long-press copy** adds a Copy button that puts the full-size picture on the clipboard, ready to paste into another app. **Long-press delete** adds a last button to pins of yours: Delete on one you made, Unsave Pin on one you saved. It opens the same question Pinterest's edit screen asks, and nothing is removed until you tap Delete there. **Keep the long-press menu open** leaves the round menu up when you lift your finger without choosing a button, so you can tap one. Tap outside it or press Back to close it.

**Download history** under Pin actions shows Android's status for each download, with Retry, Open file, Share file and, for images, Set as wallpaper. Open pin takes you to the pin, and Back brings the list up again. Two more switches there hold downloads to unmetered networks or keep them off while you roam.

## Patches

There are 60 patches. Where a patch has a switch, its description names the settings page that holds it.

| Patch | What it does |
|---|---|
| `AMOLED black` | Paints the bottom bar pure black in dark mode, so it matches Pinterest's black pages on OLED screens. The comments sheet, a pin's menu, the Save to sheet that lists your boards, the other menus and sheets, the buttons over boards and profiles, Pinterest's pop-up messages, its gray buttons and the strip behind the gesture bar can go black too, each with its own switch. Light mode stays as it is. Another switch lets pages show through behind the gesture bar, the way Pinterest already does for some accounts, and one more does the same behind the status bar. Starts off. Turn them on in HushPinterest settings > Interface. |
| `Best video quality` | Plays videos at the largest size Pinterest has instead of capping them, the way Pinterest already does for some accounts. Uses more data. Starts off. Turn it on in HushPinterest settings > Interface. Pinterest can see this one. |
| `Board order when saving` | Lists your boards in the Save to sheet in the order your profile shows them, a custom order included, instead of A to Z. A second switch opens the Save to sheet for every Save Pinterest would send straight to your profile. Both start off. Turn them on in HushPinterest settings > Interface. |
| `Change package name` | Gives the patched Pinterest its own package name and app name (HushPinterest unless you pick another), so it installs beside the Pinterest you already have instead of over it. It's a separate app with its own sign-in. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| `Custom font` | Shows Pinterest's text in a font file you pick, a .ttf or .otf, or in the phone's system font. Icons keep their own look. Starts off. Pick one with Font file in HushPinterest settings > Interface, which turns the switch on for you, then restart Pinterest. |
| `Custom save sound` | Plays a sound file you pick on your phone when you save a pin, in place of Pinterest's chime, and for a one-tap save on a board tab, where Pinterest plays no chime. A second sound for saves into a board and the volume are optional, and the sounds follow your media or notification volume, whichever you pick. Each save plays one sound. A switch of its own, No tap sound when saving, turns off the soft tap you hear on Save and on the boards you pick. Pinterest's other sounds stay. Starts off. Pick the sound with Pick a save sound in HushPinterest settings > Interface, which turns the switch on for you. |
| `Custom splash logo` | Shows a logo you pick on the screen you see while Pinterest starts, in place of Pinterest's logo and its holiday animation. Pick the picture in the patch's Logo option when you patch. A picked picture is built into the launch screen, so Android 12 and older and the first start after a force stop show it even with the switch off. Leave it empty for HushPinterest's logo, shown on Android 13 and newer. A switch of its own, Hide holiday animation, skips only the seasonal animation and keeps Pinterest's logo. Both start off. Turn them on in HushPinterest settings > Interface. |
| `Customize board tabs` | Tidies the top of board tabs on Home. You can hide the See board button and the More ideas for line and move the board name. You can also stop the picture changing by keeping it or by choosing a pin, a photo from your phone or plain black, and lighten the shade Pinterest puts over it. Starts off. Turn them on in HushPinterest settings > Interface. |
| `Disable analytics` | Stops Pinterest from sending usage reports, crash reports and ad-tracking data to outside companies, and turns off Google's analytics inside the app. Good if you'd rather share less. On by default. Turn it off in HushPinterest settings > Privacy. Pinterest can see this one. |
| `Disable update nag` | Stops Pinterest's pop-ups asking you to update from the Play Store. You can still update Pinterest yourself. Good if the reminders get annoying. Starts off. Turn it on in HushPinterest settings > Updates. |
| `Download board` | Adds Download board to a board's menu. It loads the rest of the board for you, then saves up to 5,000 of its pins and skips ones already in Download history, so you can keep a board without picking pins one at a time. Needs Download pins on too. Board folders, a second switch, puts each board's pins in a folder with the board's name. Shuffle boards, a third, adds Shuffle to the same menu to mix up the pins loaded so far, and Original order puts them back. All three start off. Turn them on in HushPinterest settings > Pin actions. |
| `Download pins` | Adds downloads for a pin, or for several pins you select in a grid. Saves the original image or the highest-quality video Pinterest supplies to your phone. When it saves an image, Pinterest's own Download image row is hidden. Downloads go to the Download folder. Turn on Save in Pinterest's folder to keep them in Pictures/100PINT/Pins with Pinterest's own saves, or use Pick a download folder to choose any folder inside Pictures, DCIM, Download or Documents. Starts off. Copy image puts an image pin's full-size picture on the clipboard, and Share image sends it through Android's share menu. Each has its own switch, also off. Save pins you download also saves a pin you download to your profile, and Download pins you save also downloads a pin you save. Those two start off as well. Turn them on in HushPinterest settings > Pin actions. |
| `Expand board list` | Opens the Save to sheet all the way up when you save a pin, so more of your boards show without dragging it. Board list height picks full screen, just tall enough for your boards or Pinterest's own height. The Save right away switch skips the short pause Pinterest takes after you tap a board. Board search box brings out Pinterest's own search box once you have more than 10 boards. All three switches start off. Turn them on in HushPinterest settings > Interface. |
| `Filter feed` | Lets you take video pins (photos and GIFs stay), pins that mention words you mute, pins from websites you mute and pins from people you've blocked out of your home feed, search, related pins and other people's boards, pins you've already saved out of your home feed, search and More to explore, pins you've already seen out of your home feed and search, and Pinterest's suggestion rows out of your home feed. Muted pins and blocked people's pins can stay in place instead, blurred until you tap one. It can also open your boards on All saves instead of Pinterest's recommendations. Starts off. Set it up in HushPinterest settings > Feed. |
| `Filter pin menu` | Lets you hide Add to collage, Remix collage, Search image and Promote pin in a pin's menu, each with its own switch. Another switch takes out the rows you pick from a list, including the ones HushPinterest adds. Starts off. Turn them on in HushPinterest settings > Interface. |
| `Fix push notifications` | Lets the patched app sign up for push notifications. Google's Firebase service only signs Pinterest up when the request names Pinterest's original signature, so this sends that signature's fingerprint and changes nothing else in the request. On by default. Turn it off in HushPinterest settings > Notifications. |
| `Fold related pins` | Puts an arrow under a pin you open. Related pins stay folded and don't load until you tap it, and tapping again folds them. Your last choice is kept. Hide related pins wins when both are on. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Full-size profile photos` | Opens someone's profile photo full size when you tap it on their profile, the way Pinterest already does for some accounts. Starts off. Turn it on in HushPinterest settings > Interface. |
| `GmsCore support` | Lets Google sign-in and push notifications go through microG-RE instead of Google Play services. Pick it only if microG-RE is on your phone. Without microG-RE, Google sign-in and push notifications stop working in the patched app. MicroG 8 installs beside MicroG 7 under another name, so pick the one you have in the patch's MicroG version option. It brings Spoof signature for Google sign-in along. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| `Hide AI-labeled pins` | Removes pins that Pinterest labels as made or changed with AI from your home feed, search, related pins and other people's boards. A second switch also takes unlabeled pins whose title or description calls them AI art, or that come from an AI image site. Other AI images still show. A third leaves those pins in place, blurred, until you tap one. All three start off. Turn them on in HushPinterest settings > Feed, where you can also have a labeled pin say just "AI" or show no label, and have the label show as soon as a pin opens instead of after its likes load. |
| `Hide ads` | Removes promoted pins from your home feed, search, related pins and boards, and hides panels that only hold ads. Good for a cleaner feed. On by default. Turn it off in HushPinterest settings > Feed. |
| `Hide advertising ID` | Pinterest sees an empty advertising ID with ad tracking limited, the same as if you deleted your advertising ID in Android. Pinterest also stops keeping its browser ID in Google's Block Store, so a reinstall doesn't bring the old one back. Good for keeping ads from following you. On by default. Turn it off in HushPinterest settings > Privacy. Pinterest can see this one. |
| `Hide Assistant` | Removes Pinterest's AI Assistant from search, boards and pins, so you don't get its buttons or its suggestion row. Regular search keeps working. A second switch leaves out the box marked AI tip that Pinterest's AI writes on some pins. Both start off. Turn them on in HushPinterest settings > Interface. |
| `Hide blue highlight ring` | Stops the thick blue ring Pinterest draws over buttons such as Save to point out a feature. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Hide closeup buttons` | Lets you hide the buttons on a pin you open, each with its own switch. That covers the back arrow and the visual search (lens) button that float over the picture, the like, comment, share and more buttons under it, the Remix button, the Visit site button, the Made with Shuffles chip and the Remixed from line under a remixed pin. Another switch keeps the lens but drops its glow and the Search image label Pinterest puts on it for your first pins each day. Two more rows draw the red Save button smaller or paint it a color you pick, and another gives Pinterest's other red buttons, like Follow, that color too. Your phone's back gesture still leaves the pin, and Search image in the pin menu still works. They all start off. Turn them on in HushPinterest settings > Interface. |
| `Hide comments` | Collapses the comments and comment previews under pins. It doesn't change who can comment on your pins. Good for a quieter pin page. Hide comment previews, a separate switch, hides only the previews and comment photos, so the comment box and the way into all comments stay. Another switch hides the suggested replies next to the comment box. All three start off. Turn them on in HushPinterest settings > Interface. |
| `Hide creator name on pins` | Hides the creator's name and badge under a pin you open and keeps their picture, which still opens their profile. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Hide header buttons` | Hides the small icon buttons at the end of the top bar. Back buttons, text buttons and account controls stay. Good for a cleaner top bar. A second switch takes the Creator Hub button and board suggestions off your profile. Both start off. Turn them on in HushPinterest settings > Interface. |
| `Hide Inbox updates` | Leaves the Updates section out of your Inbox, so it doesn't load. The pin ideas Pinterest puts there go, and so do the activity updates in that section. Your messages stay. Starts off. Turn it on in HushPinterest settings > Notifications. |
| `Hide navigation buttons` | Lets you hide the Create, Notifications and Search buttons in the bottom bar, each with its own switch. The Create and Notifications switches also cover those buttons at the top of Home. Home and Profile stay. Two more switches take the row of tabs off the top of Home and make a second press on Search open the keyboard. Another hides the red dot on Notifications, and a color row paints that dot when it shows. One more adds a Messages tab at the end of the bar that opens Pinterest's list of conversations, and another takes the names out from under the bar's icons so the bar is shorter again. The last puts the search bar back at the top on accounts where Pinterest moved it to the bottom. An Opening tab row picks the tab Pinterest opens on when you start it from its icon, and an Opening board row names the board tab Home opens on instead of All. Starts off. Turn them on in HushPinterest settings > Interface. |
| `Hide pin author` | Removes the creator's whole row, picture and name included, from under a pin you open. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Hide pin title and description` | Removes the title and description under a pin you open. The likes and comments bar stays, and so do the posted date and image size when they're on. Two more switches take the title and the "..." button off the pins in Home, search, boards and related pins. Long-pressing a pin still opens its menu. They all start off. Turn them on in HushPinterest settings > Interface. |
| `Hide pop-up banners` | Closes pop-up banners such as "Shop recommended merchants" the way their X does, so Pinterest records that you dismissed them. A second switch hides the bar at the top that says you're offline, then back online. A third turns down Pinterest's how-to tips, the first-time tours it shows again and the "Invite collaborators" pop-up after you save. A fourth turns down only the save-for-later hint on the Save button. All start off. Turn them on in HushPinterest settings > Interface. |
| `Hide recent apps preview` | Keeps Pinterest's picture off Android's recent apps screen, so the boards and searches you had open don't show there. Screenshots still work. Needs Android 13 or newer. Starts off. Turn it on in HushPinterest settings > Privacy. |
| `Hide related pins` | Leaves the grid of related pins out from under a pin you open, so it doesn't load. The pin, its comments and its buttons stay. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Hide save toasts` | Stops the pop-up Pinterest shows after you save a pin, such as the Saved to your board message or a suggestion to follow the creator. The pin is still saved. A second switch does the same for the messages after a download. Starts off. Turn them on in HushPinterest settings > Interface. |
| `Hide search history` | Hides your recent searches on the search screen of this phone. It doesn't delete your account's search history. A second switch leaves only the search bar on the Search page, and a third hides the colored suggested searches under the search bar on search results. All start off. Turn them on in HushPinterest settings > Interface. |
| `Hide shopping and product pins` | Hides shoppable pins, shopping stories, other people's shop boards, the Shop the look section under a pin and a Deal Board tab on Home. Your own boards stay. A second switch hides pins tagged Paid link. Good if you want to browse ideas, not products. Both start off. Turn them on in HushPinterest settings > Feed. |
| `Hide suggested boards` | Hides the board Pinterest suggests under your own boards when you save a pin, such as one it offers to make for you. Your boards and Profile stay. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Hide survey prompts` | Turns down Pinterest's "Got a minute?" survey invite before it pops up, the same way tapping Maybe later does, so the same survey doesn't come back. Advertiser-sponsored polls don't pop up either. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Hide topic suggestions` | Hides the Ideas you might love row of topic bubbles under pins, without leaving a gap. Comments and related pins stay. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Hide visual search thumbnails` | Keeps a pin's lens button plain, without the little stack of cropped pictures Pinterest puts on it. Starts off. Turn it on in HushPinterest settings > Interface. |
| `HushPinterest settings` | Adds a HushPinterest page to Pinterest where you turn features on or off, pause HushPinterest, back up your settings and read the licenses. Open it from Pinterest's settings, or by long-pressing the Pinterest logo at the top of your home feed, the Home button in the bottom bar or Pinterest's app icon. Works as soon as you patch it in, with no switch. |
| `Keep Home feed` | Keeps your Home feed where you left it when you come back to Pinterest or to the Home tab, instead of loading new pins on its own. Pull down to refresh whenever you want new pins. A second switch lets Back leave Pinterest from a scrolled-down Home without jumping to the top first, and a third hides the pill that offers new pins after you've been away. All start off. Turn them on in HushPinterest settings > Feed. |
| `Let the screen sleep` | Lets the screen turn off after your phone's usual timeout while a pin is open. Pinterest keeps it on while a video is on the screen, playing or not. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Like and comment history` | Keeps a list on your phone of the pins you like and the comments and replies you post. Find it under Your likes and comments in HushPinterest settings > Privacy, where you can show only likes or only comments. Tapping a like opens its pin, and tapping a comment or reply opens the pin with its comments. Go back from that pin and the list opens again where you left it. Unliking a pin takes it off the list. A pin you liked before joins it the next time you open that pin. Starts off. Turn it on in HushPinterest settings > Privacy. |
| `Long-press download` | Adds a Download button to the menu you get when you long-press a pin in a grid, the round one and the newer list, so you can save a pin without opening it. Needs Download pins on too. Five more switches take Pinterest's Save, Send, Search image, Send with an app or See more and See less buttons out of that menu, one choice picks Pinterest's round menu or its list, and three more add buttons: View, which shows the pin's picture full screen, with arrow buttons to the next pin on one more switch, Copy, which puts the full-size picture on the clipboard, and Delete, only on your own pins, which opens Pinterest's own question before anything is removed. With Keep the long-press menu open on, the round menu stays open when you lift your finger without choosing, so you can tap a button. All start off. Turn them on in HushPinterest settings > Pin actions. |
| `No screenshot share menu` | Stops Pinterest from popping up sharing suggestions after you take a screenshot. Screenshots still work as usual. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Open links in your browser` | Opens a pin's Visit link and profile websites in your web browser. Pinterest links and sign-in work as before. Good if you prefer your own browser. Starts off. Turn it on in HushPinterest settings > Links. |
| `Original-quality images` | Loads the original image for each pin and in collages, instead of the large size. Pictures look sharper but use more data. Starts off. Turn it on in HushPinterest settings > Interface. Pinterest can see this one. |
| `Pin video playback` | Lets a video on a pin you open or swipe to wait for you to tap play, and start with the sound off. Two switches, both start off. Turn them on in HushPinterest settings > Interface. |
| `Pinch to zoom only` | Pinching a pin's picture opens it full screen to zoom and drag, at the size and place your fingers left it, instead of loading pins that look like it. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Quiet email reminders` | Dismisses the optional reminder to confirm your email. Account checks and sign-in still work as usual. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Remove ad tracking permissions` | Removes Google's advertising ID permission and Android's Privacy Sandbox ad services from Pinterest, so it can't use them. Google Play services then answers with zeros. Works as soon as you patch it in, with no switch. |
| `Show image size` | Shows a picture's width and height, its file size or both under it when you open a pin, with its file type, beside the posted date when that's on. Those are for the largest copy Pinterest sends the app, marked Original when that's the original upload. Pick the original a download saves instead and it reads the start of that file, the original when Pinterest's media host has it. A file size takes one HEAD request to Pinterest's media host per pin, and the original a few HEAD requests and one partial download. Videos show nothing. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Show posted date` | Shows the day a pin was posted under its title when you open it. Pinterest sends that date with every pin but never shows it. Starts off. Turn it on in HushPinterest settings > Interface. |
| `Spoof signature for Google sign-in` | Helps Google sign-in work in the patched app by naming Pinterest's original package and signature. It only helps with microG-RE or the XSpoofSignatures module. Email sign-in doesn't need it. It isn't selected by default. Works as soon as you patch it in, with no switch. |
| `Strip link tracking` | Removes tracking tags from links you copy or share from Pinterest. The link still goes to the same place. Its Plain pin links switch also turns short pin.it links into the pin's own pinterest.com link, so they don't show who shared them. Strip link tracking is on by default and Plain pin links starts off. Both are in HushPinterest settings > Privacy. |
| `Swipe down to close pins` | Lets you close a pin you opened by pulling it down, a gesture Pinterest has built but only gives some accounts. It can also add arrows to a pin page for the pins before and after it, which you can drag anywhere, and a button that shows the pin's picture full screen. The volume buttons can move to the next or previous pin there, more pins can stay ready on each side so quick swipes don't wait, and swiping between pins can come back for accounts Pinterest takes it from. Back and the back arrow work as before. All six start off. Turn them on in HushPinterest settings > Interface. |
| `System share sheet` | Uses Android's own share menu when you share a pin link. Screenshot and download actions work as before. Good if you want your usual share targets. Starts off. Turn it on in HushPinterest settings > Pin actions. |

Every patch but GmsCore support, Spoof signature for Google sign-in and Change package name is in Manager's default selection, and the feature patches need the settings patch. Remove ad tracking permissions has no switch, so its manifest change stays until you patch again without it. The [patch reference](docs/pinterest-14.39.0-patch-reference.md) goes deeper into what each one touches.

## Help

- **Can't find the settings.** Open Pinterest's settings and tap **HushPinterest**, or long-press the Pinterest logo at the top of your home feed, the Home button in the bottom bar or the app icon. If the entries are missing, refresh the source in Manager and patch again.
- **A switch does nothing.** Check that **Pause** is off, then reopen the screen you're looking at. Pin menu changes show on the next menu you open.
- **HushPinterest paused itself.** If Pinterest crashes or freezes within a minute of starting, three times in a row, HushPinterest pauses and every switch but Debug logging acts as if it were off. Your settings stay as they are. Turn off whatever you changed last, then tap the **HushPinterest is paused** card at the top of the settings. It's back on from the next start.
- **Pinterest won't open far enough to reach the settings.** Put an empty file named `hushpinterest-safe-mode` in `Android/data/com.pinterest/files` (a computer over USB is the easy way, and the folder carries your own package name if you changed it). HushPinterest stays paused while the file is there. Fix the switch, delete the file and tap the card.
- **Android won't install the patched app.** Where you're installing it tells you which case it is.
  - Over stock Pinterest it fails, since a patched copy can't replace the stock app. Uninstall stock Pinterest first.
  - Over your own patched copy, it fails when the new build was signed with a different key, usually after reinstalling Manager or moving to a new phone. Restore your old key under **Settings > System > Import & export > Signing key** in Manager and patch again, or uninstall the patched copy first (its settings go with it, unless you exported them or keep a backup file). Back that key up once and every later update installs over the top.
  - If Android says it isn't allowed to install unknown apps from this source, it's asking once for whichever app opened the APK. Tap **Settings** on that prompt and allow Morphe Manager, or the file manager you used.
  - For any other message, open an issue with the exact wording plus your phone model and Android version.
- **Manager rejects the APK, or a patch fails.** Use Pinterest 14.47.0, version code 14478020 or 14478010, unmodified. Each patch finds its code by what it does in that build, and Pinterest renames almost everything between releases, so a patch that can't find its spot stops instead of patching the wrong place.
- **Google sign-in fails.** Use your email and a Pinterest password. See [Signing in](#signing-in).

### Reporting a problem

Open an [issue](https://github.com/SysAdminDoc/HushPinterest/issues) and say what you did and what you saw. **Report a problem** near the bottom of the settings home opens the form with your versions, phone and switches already filled in. A diagnostic report helps a lot. In HushPinterest settings tap **Export diagnostic report**, then **Copy quick report** or **Save full report**, which goes to the shared `Download/Morphe` folder. It carries Pinterest's version, your Android version and what each patch did. HushPinterest takes out the account, pin and board IDs it recognizes, but give it a read before you share it. Nothing is sent anywhere unless you paste or attach it yourself.

## Privacy

HushPinterest doesn't collect anything and has no server. Its own code only reaches these hosts:

- `api.github.com`, for the release check. It's off until you turn it on under Updates. Then it asks for the newest release at most once a day when Pinterest starts, and whenever you tap **Check now**.
- `pinimg.com`, Pinterest's media host, when you download a pin. Looking for an original image adds up to four HEAD requests to that host, and **Check the file** in Media details reads the first 64 KB of a file, only when you tap it. **Copy image** and **Share image** fetch the whole picture from that host when you tap them, up to 64 MB and 30 seconds. With **Image size shows** set to a file size, opening a picture pin sends one HEAD request for the copy the pin page shows and reads only its length, once per picture. They keep it in Pinterest's cache so the app you paste or share into can read it. Copy image keeps only the newest picture, and Share image keeps its last three. Choosing a pin as a board tab's picture sends one HEAD request for that picture's 1200 pixel wide copy, so the tab can show it sharp.
- `pin.it` and `api.pinterest.com`, only with **Plain pin links** on, to find out which pin a copied short link points to. It reads where they redirect and nothing else.

Shared pin links use `www.pinterest.com`. The About, Licenses and setup guide screens link to `github.com`, `gitlab.com`, `www.gnu.org`, `help.pinterest.com` and `ko-fi.com`, which open in your browser only when you tap one. **Report a problem** opens a new issue form on `github.com` with your versions, phone model and the switches you have on filled in, and nothing is sent until you submit it there. Browser discovery asks Android which apps handle `example.com` without ever loading it.

Disable analytics stops Pinterest's usage uploads, the AppsFlyer and Bugsnag transports and Google's Engage publishing, and turns off Firebase Analytics, Crashlytics and Performance collection in the manifest. Hide advertising ID gives Pinterest an empty ad ID with tracking limited. It doesn't touch the ad ID other apps see. Like and comment history keeps its list in Pinterest's app data on your phone. It never leaves the phone, and settings exports don't include it. Hide pins from people you've blocked keeps the IDs and usernames of up to 1,000 accounts you've blocked there too, learned from blocks you make and from Pinterest's own Blocked accounts list. It asks Pinterest for nothing extra, and settings exports leave the list out. Fix push notifications only swaps the certificate fingerprint in Firebase's own sign-up request and opens no connection itself.

## Supported Pinterest build

| Field | Value |
| --- | --- |
| Package | `com.pinterest` |
| Version | Pinterest 14.47.0 |
| Version codes | `14478020` and `14478010` |
| APK | APKMirror's universal APK (`.apk`) |
| Minimum Android version | Android 10 |

Each release patches its own Pinterest version only, so an older Pinterest is refused. SHA-256 of the stock APKs the patches were checked against:

```text
14478020  2f67987c31c334b007d348fdd56bcfd935af5ce9da8e980c2fba0ea6cbbb0ab8
14478010  5f0c7946e115de0ee1a6915a91760c03bcdff90f5e34600855da67d47e8cf17c
```

On Windows, compare yours with `Get-FileHash -Algorithm SHA256 .\pinterest.apk`. Other Pinterest versions aren't supported.

## Verify a release download

Every release's `SHA256SUMS.txt` is signed with the HushPinterest release key. Its fingerprint is `FCE5 ECE3 182A 647B 3AF2  C5ED 2DC3 5E8D 5C00 E8A6`, and the public key is [keys/hushpinterest-release.asc](keys/hushpinterest-release.asc) in this repository and on [keys.openpgp.org](https://keys.openpgp.org/search?q=FCE5ECE3182A647B3AF2C5ED2DC35E8D5C00E8A6). Compare the fingerprint from both places before you trust it. A key downloaded beside the bundle doesn't prove anything on its own.

Download `SHA256SUMS.txt` and `SHA256SUMS.txt.asc` from the same release and, with GnuPG installed, run:

```text
gpg --import hushpinterest-release.asc
gpg --verify SHA256SUMS.txt.asc SHA256SUMS.txt
```

Then compare your bundle's SHA-256 with its line in `SHA256SUMS.txt`. Or let the repo's script do both in a fresh keyring:

```powershell
& ./scripts/verify-release-checksums.ps1 `
    -AssetDirectory ./download `
    -ChecksumsPath ./download/SHA256SUMS.txt `
    -SignaturePath ./download/SHA256SUMS.txt.asc `
    -TrustedPublicKeyPath ./trusted/release-public-key.asc `
    -TrustedFingerprint '<complete independently verified fingerprint>'
```

Morphe Manager and Morphe Desktop don't check this signature, so checking it is up to you. If the key ever changes, verify the new fingerprint through both places before you trust it. A download that fails the check is a reason to stop, not to swap keys.

Releases from v0.0.14 on also carry a Morphe signature, and that one Morphe Manager does check. Manager shows the signer when you add or update the source, and it should read `46a2 ea94 21d7 b269`. From then on it remembers that key and refuses an update signed by any other key, or by none. The full public key is in [`morphe-signing.pub`](morphe-signing.pub).

## Building from source

You need JDK 21 and the Android SDK. No GitHub token.

```bash
./gradlew :patches:generatePatchesList
./gradlew :patches:buildAndroid
```

The bundle lands in `patches/build/release/patches-<version>.mpp`, beside its SHA-256 and a CycloneDX SBOM. Run `generatePatchesList` before `buildAndroid`, or the bundle loses its Android payload. `./gradlew :patches:test :extensions:pinterest:test` runs the quick tests. The ones that open real Pinterest APKs are `./gradlew :patches:fixtureTest`, and they need `HUSHPINTEREST_FIXTURE_DIR` set to a folder holding every APK named in `AppCompatibilities.kt`.

Where things live:

- `patches/src/main/kotlin/app/morphe/patches/pinterest/` holds the patches, grouped as ads, actions, privacy, ui, notifications and misc. `patches/src/main/kotlin/app/morphe/patches/shared/compat/AppCompatibilities.kt` names the supported build.
- `extensions/pinterest/` is the Java code that runs inside Pinterest: the settings screen, downloads and the helpers behind each switch. `extensions/shared/library/` has the shared settings code, and its `src/main/l10n/` folder holds one `.tsv` file per translation. The build turns those into code and stops with the file and line if a row is broken.
- `buildSrc/` is the build's own code: the translation tables above, and the date stamp, signature and list of libraries that go with each bundle.
- `patches-list.json` is the generated patch catalog, and this README's patch table has to match it. `patches-bundle.json` is the index Morphe Manager reads, and it only changes at release time.
- `docs/` has the maintainer notes on Pinterest 14.39.0, starting from the [app map](docs/pinterest-14.39.0-factory-map.md) and the [factory app audit](docs/pinterest-14.39.0-audit.md).
- `scripts/` has the push checks, the device helpers and the release scripts in `scripts/release/`.

## Where the patches come from

| Source | What came from it |
|---|---|
| [SysAdminDoc/HushTelegram](https://github.com/SysAdminDoc/HushTelegram) at `8c54a1d` | The Gradle build, the shared extension library with its settings screen, diagnostics, pause and backup, the bytecode helpers, and the checks that apply every patch to a real APK before a release. Most of that came to HushTelegram from [HushThreads](https://github.com/SysAdminDoc/HushThreads) and [Hushfacebook](https://github.com/SysAdminDoc/Hushfacebook). |
| [Morphe](https://github.com/MorpheApp) and [ReVanced](https://gitlab.com/ReVanced/revanced-patches) | The patcher and the patch template. Everything above grew from their code. |

The Pinterest patches were written for this project by reading Pinterest itself. Every source file says where it came from in its header, and [provenance.json](provenance.json) maps each file to the project and commit it came from, with its license. The [source ledger](sources/pinterest-sources.json) records the other Pinterest projects reviewed for research. None of their Pinterest code has been adopted.

## License

[GPL-3.0](LICENSE), with the Morphe section 7 notices carried in [NOTICE](NOTICE). Pinterest is a trademark of Pinterest, Inc. HushPinterest isn't made by or connected with Pinterest.
