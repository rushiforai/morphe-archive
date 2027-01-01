![HushTumblr. Tumblr, on your terms.](assets/readme-hero.png)

<p align="center">
  <img src="https://img.shields.io/badge/version-0.0.14-92BFFF" alt="Version 0.0.14">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="License GPL-3.0"></a>
  <img src="https://img.shields.io/badge/platform-Android%208%2B-3DDC84" alt="Platform Android 8+">
  <img src="https://img.shields.io/badge/Tumblr-47.7.0.108-001935" alt="Tumblr 47.7.0.108">
  <img src="https://img.shields.io/badge/for-Morphe%20Manager%202.13.0%2B-8A2BE2" alt="For Morphe Manager 2.13.0 or newer">
</p>

<p>
  <a href="https://ko-fi.com/X8K126YVER">
    <img height="42" src="https://storage.ko-fi.com/cdn/kofi2.png?v=3" alt="Buy me a coffee on Ko-fi" />
  </a>
</p>

# <img src="assets/icon.png" width="36" alt=""> HushTumblr

[Morphe](https://morphe.software) patches for Tumblr on Android. Patch the Tumblr bundle in Morphe Manager and you get a quieter Tumblr with its own HushTumblr settings page. It can drop ads and paid Blaze posts, hide suggestions, filter posts by type or by your own words, and trim the bottom bar.

The latest release is [v0.0.14](https://github.com/SysAdminDoc/HushTumblr/releases/tag/v0.0.14), with 88 patches. Add this repo to Morphe Manager as a patch source and it'll offer each new release when it comes out. Changes are listed in the [changelog](CHANGELOG.md).

**[Add HushTumblr to Morphe Manager](https://morphe.software/add-source?github=SysAdminDoc%2FHushTumblr)**

> [!IMPORTANT]
> Back up your signing key right after your first patch. In Morphe Manager open **Settings > System > Import & export > Signing key** and tap **Export**, then keep `Morphe.keystore` somewhere private. Android only updates a patched Tumblr with an APK signed by the same key, so on a new phone import it before you patch anything.

## Install

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager) 2.13.0 or newer.
2. Add HushTumblr as a patch source: https://morphe.software/add-source?github=SysAdminDoc%2FHushTumblr
3. Download the Tumblr 47.7.0.108 bundle (`.apkm`, version code 1470700108) from [APKMirror](https://www.apkmirror.com/apk/tumblr-inc/tumblr/tumblr-social-media-art-47-7-0-108-release/).
4. Patch it with the default selection. That's every patch except Spoof signature for Google sign-in, which you can pick after turning on **Settings → Advanced → Expert mode** in Morphe Manager.
5. Uninstall stock Tumblr, then install the patched app. Your blogs and follows come back when you sign in, but drafts kept only on the phone don't.

Sign in with your email and Tumblr password. Google's sign-in checks the app's signing certificate, so it won't work on a patched Tumblr. If you joined through Google, set a Tumblr password first from the password reset page.

There are Hush patch sources for other apps too: [Hushfacebook](https://github.com/SysAdminDoc/HushFacebook) for Facebook, [HushGram](https://github.com/SysAdminDoc/HushGram) for Instagram, [HushMessenger](https://github.com/SysAdminDoc/HushMessenger) for Messenger, [HushPine](https://github.com/SysAdminDoc/HushPine) for PineDrama, [HushPinterest](https://github.com/SysAdminDoc/HushPinterest) for Pinterest, [HushTelegram](https://github.com/SysAdminDoc/HushTelegram) for Telegram, [HushThreads](https://github.com/SysAdminDoc/HushThreads) for Threads and [Hushfeed](https://github.com/SysAdminDoc/HushFeed) for TikTok. Each one is a separate source in Manager, so add only the ones for apps you patch.

## Settings

Long-press the Tumblr logo at the top of your dashboard or the Home tab in the bottom bar. You can also tap **HushTumblr** at the bottom of Tumblr's Settings, or long-press the Tumblr icon. The settings are grouped into Privacy, Content, Look and App, with a search button in the bar and a **?** beside each switch that explains it. For a switch that changes how Tumblr looks, the **?** also shows small Off and On pictures. A red **!** leads the line under the few switches Tumblr can see, and **See them** on the notice at the top lists them all. Switches apply without patching again, though a few, like Disable analytics, finish after Tumblr restarts, and a green **Tap to apply changes** button under the page does that for you. **Pause** keeps your saved choices and makes the switches act as off, apart from Debug logging. Changes made while patching stay in the app. Export and Import under **Pause, backup and diagnostics** back up your settings. **Auto-export settings** on the same page keeps a copy, `hushtumblr-settings-auto.json`, in a folder you pick and rewrites it a few seconds after each change, so an uninstall forced by a key change doesn't take your choices with it.

![HushTumblr settings overview, Feed and Privacy pages](assets/settings-preview.png)

## Patches

There are 91 patches.

| Patch | What it does |
|---|---|
| `Collapse long posts` | Cuts long posts in your timelines to about a screen, with Tumblr's own Read more row under them. Tap it and the whole post opens right there in the timeline. A long entry in a reblog trail gets cut the same way, and its Read more opens the post. Asks keep Tumblr's layout. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts, where the cut can be as short as about 5 lines or as long as two screens. |
| `Dark background color` | Makes the background of Tumblr's Dark Mode palette black, which can save battery on OLED screens, or another dark color you pick when patching. On Android 12 or newer it can follow your wallpaper's colors instead. Blog and tag pages take it too, in place of their own colors. Other palettes stay as they are. It can also take the picture off the top of blog pages. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Dark search bar and Follow button` | Adds switches that turn Explore's white search bar and the white Follow button at the top of a blog dark, and one that takes the Search Tumblr label off the bar. They start off. Turn them on in Tumblr settings > HushTumblr > Interface. |
| `Disable analytics` | Turns off Firebase and Google's analytics collection, and Tumblr's own tracking and ad measurement once it restarts. LiveRamp's identity tracker doesn't start when Tumblr launches, and Crashlytics crash reports stay off while the switch is on. The Firebase and Google analytics part stays until you patch again without it. On by default. Turn it off in Tumblr settings > HushTumblr > Privacy. Tumblr can see this one. |
| `Disable update prompts` | Stops Tumblr asking Google Play for a newer version and showing Play's update prompt. Starts off. Turn it on in Tumblr settings > HushTumblr > Updates. |
| `Filter activity notifications` | Hides selected likes, reblogs, replies, follows, mentions, asks and boops from the activity list as pages load, everything that isn't from your mutuals, or activity on posts you've muted. Each switch starts off. Choose them in Tumblr settings > HushTumblr > Notifications. |
| `Fit full-screen videos` | Shows tall videos whole in the full-screen player, instead of filling the screen's height and cutting off the sides. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Fix hard-to-read text` | Fits the related tags under a trending topic at bigger text sizes, where Tumblr cuts them in half, and keeps the counts under a post on one line, a little smaller when there's no room, so their last digits don't wrap onto a second line. It also shades the box you type in when you search a blog so the words show over a bright header. The row of tabs across the top of a screen grows when their names don't fit. On by default. Turn it off in Tumblr settings > HushTumblr > Interface. |
| `Plain post text` | Shows the text of every post in Tumblr's own font and color, or in App font's when that's on, instead of the ones its author picked. Sizes, bold, links and code stay as they are. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Fill in Y/N` | Shows Y/N, y/n and (Y/N) in post text as a name you set, for reader-insert fics. What you copy, reblog or edit keeps Y/N. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Fix push notifications` | Lets the patched app sign up for push notifications. Firebase can refuse a patched Tumblr whose request doesn't name Tumblr's original signature, so this sends its fingerprint. On by default. Turn it off in Tumblr settings > HushTumblr > Notifications. |
| `Full screen stays on the blog` | When you open a blog's post full screen, swiping goes on through that blog's posts instead of related posts from elsewhere. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. Tumblr can see this one. |
| `Hide Blaze prompts` | Hides the prompts to pay for Blaze, Tumblr's way to promote a post. That covers the Blaze buttons on your blog and dashboard, the nudge after you post, the Blaze banners, and the Blaze buttons on posts: the flame under your own posts, Blaze in a post's menu and the share sheet, and Promote in community posts. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide Featured posts` | Takes the staff-picked posts Tumblr shows under a Featured header out of your dashboard and other feeds. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide More posts like this` | Takes the "More posts like this" grid out from under a post you open, along with its heading. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide Tumblr TV` | Takes the Tumblr TV tab out of the bottom bar, and stops sign-up from sending you there. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide Watch it rows` | Takes Tumblr TV's Watch it rows and video hub cards out of your dashboard and other feeds, along with their headings. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide ads` | Takes ad cards and paid Blaze posts out of your dashboard and other feeds. Sponsored banners go too, along with the one-line app promos (Made with WordPress and its Install button) on tag pages and in search. A sponsored header at the top of Explore stays empty. Tumblr stops asking its ad networks for more and stops showing a full-screen ad when you open a blog or a post, and the ad networks don't start when Tumblr launches. Its Keep Blaze posts option leaves the Blaze posts in. On by default. Turn it off in Tumblr settings > HushTumblr > Feed. |
| `Hide advertising ID` | Tumblr and the ad companies inside it see an empty advertising ID with ad tracking limited, as if you'd deleted your ad ID in Android. On by default. Turn it off in Tumblr settings > HushTumblr > Privacy. Tumblr can see this one. |
| `Hide badges beside names` | Leaves the badges out after blog names in posts, replies and messages. A blog's own page still shows its badges. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide blog notification reminders` | Hides the pop-up suggesting you turn on notifications for a blog. Your subscriptions and notification settings stay as they are. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide filtered posts` | Takes the posts Tumblr covers with "This post contains filtered content" out of your dashboard, searches and other feeds, so your filtered tags and words hide them completely. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Show tags on filtered posts` | Lists a post's tags on the cover Tumblr puts over it for your filters, the ones that matched first. Works while Hide filtered posts is off. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide gift purchase popups` | Hides the pop-up suggesting you buy a gift for a blog. You can still open gifting yourself. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Line between posts` | Draws a thin line in the gap between posts, so it's easier to see where one ends and the next begins. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `App font` | Replaces Tumblr's own font with your phone's font, or a font file you choose in settings. Fonts a post's author picked stay as they are. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Text size` | Makes Tumblr's text bigger or smaller than your phone's font size, from 85% to 130%. Starts off. Turn it on and pick a size in Tumblr settings > HushTumblr > Interface. |
| `More images per post` | Lets you add up to 30 images to a post, as Tumblr's website does, instead of 10. A post with more than 20 goes up in two saves, since Tumblr takes 20 new images at a time. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. Tumblr can see this one. |
| `Hide hashtags` | Takes the tags off the bottom of posts in your dashboard, other feeds and Tumblr TV, and keeps the source link. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Hide liked posts` | Takes the posts you've already liked out of your dashboard as each page loads. Your likes and the rest of Tumblr still show them. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide followed blogs in For you` | Takes posts from blogs you follow out of the For you tab as each page loads. Following and the rest of Tumblr still show them. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide note counts` | Takes the like, reblog and comment counts off the footer under posts, community posts included, and the counts off a post's notes, from the top and its tabs to each comment's likes and replies. The buttons stay and still work. Another switch shows a post's notes as one count beside the comment button instead. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Hide photo posts` | Takes photo posts out of your dashboard and other feeds as each page loads. A post with pictures and no video, its reblog trail included, counts as a photo post. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide posts with these words` | Hides posts matching your word list. Choose whether to check current text, the reblog trail, tags or summaries. Allowed words can keep a matching post, but other enabled filters still apply. Another switch adds a tag to the list when you touch and hold it under a post. Both word editors let you type a made-up post and see what the word filter would do with it. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide reblogs` | Takes reblogs out of your dashboard and other feeds as each page loads, and keeps the posts people made themselves. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide reblogs of your posts` | Takes other people's reblogs of your posts out of your dashboard as each page loads. Your blog and the rest of Tumblr still show them. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide repeated reblogs` | Shows a post once on your dashboard when several blogs you follow reblogged it. Reblogs with something added stay unless you hide those too. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Dim seen posts` | Dims the posts on your dashboard that you scrolled past before, so new ones stand out, or takes them out. The list of what you've seen stays on your phone. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Mark posts you already reblogged` | Lights the reblog button on any reblog of a post you already reblogged from this phone, and can take those posts off your dashboard. The list stays on your phone. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide suggested blogs` | Takes the blogs Tumblr suggests you follow out of your dashboard and other feeds, whether as cards, rows or carousels, along with their headings. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide suggested communities` | Takes the communities Tumblr suggests you join out of your dashboard and other feeds, along with their headings. Two more switches take community posts off your dashboard, Explore, tag pages and search results, all of them or only those from communities you haven't joined. A community's own page keeps its posts. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide suggested tags` | Takes the tags Tumblr suggests you follow out of your dashboard and other feeds, along with their headings. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide the followed tags row` | Takes the row of tag cards like Staff Picks and Trending, and its heading, out of your dashboard. Tumblr gives that row different headings, like Have you seen these lately? Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide text posts` | Takes text posts out of your dashboard and other feeds as each page loads. A post with no pictures or video, its reblog trail included, counts as a text post. Two more switches keep text posts on your dashboard only from blogs you follow and communities you're in, or take text posts in communities off it. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide asks` | Takes answered asks, and reblogs of them, out of your dashboard as each page loads. Blogs, tags, search and your inbox still show them. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide the Communities tab` | Takes the Communities tab out of the bottom bar and stops the Communities tips in the post editor. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide the Explore tab` | Takes the Explore and search button off the bottom bar. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide the Follow button` | Takes the Follow button out of the header of posts from blogs you don't follow yet. Another switch takes the Join button off community posts in your feeds. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Hide the For you tab` | Takes For you out of the tabs at the top of your dashboard. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide the dashboard tab row` | Takes the row of tabs off the top of your dashboard. You can still swipe sideways from tab to tab. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide the Notifications tab` | Takes the Notifications button off the bottom bar. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide the Save button` | Takes the Save button out of the footer under posts in your dashboard and other feeds, when Tumblr shows one. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Hide the ad-free banner` | Hides the banner on your dashboard that asks you to pay for Ad-Free Browsing. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide the comment button` | Takes the comment button out of the footer under posts in your dashboard and other feeds. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Hide the diamond and TumblrMart` | Hides the Premium diamond and the TumblrMart button at the top of your dashboard, Explore and notifications. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide the like button` | Takes the like button out of the footer under posts in your dashboard and other feeds, and the reactions off community posts. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Hide the reblog button` | Takes the reblog button out of the footer under posts in your dashboard and other feeds. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Hide the share button` | Takes the share button out of the footer under posts in your dashboard and other feeds. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Footer buttons on the right` | Groups the reply, reblog and like buttons together at the right of the footer under posts, the way older Tumblr versions did, instead of spreading them across it. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Hide the side menu` | Keeps the dashboard's classic header instead of Tumblr's new one with a menu button. While the menu stays, it leaves out the tabs and TumblrMart you've hidden. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide unread dots` | Hides the unread dots and counts on the bottom bar's Dashboard, Communities and Notifications tabs and their rows in the side menu, with a switch for each tab. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Hide video posts` | Takes video posts out of your dashboard and other feeds as each page loads. A post with a video anywhere in it, its reblog trail included, counts as a video post. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Hide your own reblogs` | Takes the reblogs you made out of your dashboard as each page loads. Your blog and the rest of Tumblr still show them. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Mute posts locally` | Adds a local mute action to post menus. Originals and their reblogs stay hidden for this account. On the dashboard the menu can also hide one blog's reblogs or its originals. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed. |
| `Open replies without the keyboard` | Opens a post's replies with the keyboard down, so you can read them first. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Open the exact reblog` | Tapping the blog a post was reblogged from, in its header, opens that reblog instead of the blog's newest posts. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Pause animated avatars` | Shows a still picture for blogs with a moving avatar. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Square avatars` | Draws profile pictures as rounded squares instead of circles, the way older Tumblr versions did. Your blog's own avatar shape stays as you set it. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Remember the comment sort` | Opens every post's replies sorted the way you picked last, instead of Best first each time. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Reorder the bottom bar` | Puts the bottom bar's tabs in an order you pick, from a list in its settings. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Start on another tab` | Opens Tumblr on the tab you pick instead of the dashboard when you start it from its icon. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Restore the dashboard position` | After Android or a force stop ends Tumblr, Following opens at the post you were reading instead of the top. It looks through 3 pages at most, then starts at the top and tells you. Only that post's id is kept, on your phone. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Reveal allowed mature content` | Removes mature-content covers only when Tumblr explicitly allows them for the signed-in adult account. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. Tumblr can see this one. |
| `Sanitize sharing links` | Links you share or copy from Tumblr leave out the ?source=share tag Tumblr adds to them, and still open the same post or blog. On by default. Turn it off in Tumblr settings > HushTumblr > Privacy. |
| `Select post text` | Touch and hold a word in a post to select its text, then copy, share or translate it. Links and taps work as before. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Strip photo location` | Takes the location, the camera's serial numbers and its maker notes out of the JPEG photos you post, on their way to Tumblr. The photo keeps its rotation, and the file on your phone isn't changed. PNG, GIF and video go up as before. Starts off. Turn it on in Tumblr settings > HushTumblr > Privacy. |
| `Share video links` | Long-press a video in a post to share or copy its direct link, or save the video to your phone. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Download all photos` | Adds a choice to the menu you get when you long-press a photo, to save every photo in the post at once. Can also save photos and videos to a folder you pick. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Quick tags` | Adds a row of your own tag sets to the screen where you tag a post or reblog, so one tap puts a whole set on it. It can also offer the asker's blog name when you answer an ask. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Sharper images` | Loads images in posts at a higher resolution when Tumblr has a larger copy, up to twice the width Tumblr shows them at, even on a slow connection. GIFs go up too, but never past the pixel count of a 1280 by 960 one. Uses more data. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. Tumblr can see this one. |
| `Show post timestamps` | Shows when posts were made using Tumblr's own timestamp layout. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Show mutual markers` | Marks blogs that follow your primary blog when you follow them. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. Tumblr can see this one. |
| `Skip review prompts` | Stops the pop-up that asks what you think of the Tumblr app and then asks you for a store rating or feedback. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Tags open the blog's tag search` | Tapping a tag under a post opens that blog's own search for the tag, like blog.tumblr.com/tagged, in place of a search of all of Tumblr. Works on posts in the dashboard, other feeds and a post opened by itself. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Tap to play feed videos` | Tapping a stopped video in your feed plays it right there, and a tap while it plays opens it full screen. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Turn off screenshot sharing` | Stops Tumblr watching for screenshots, so taking one doesn't bring up its offer to save the post as an image. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface. |
| `Unfold long text` | Shows long posts whole in your timelines and on blogs, without Keep reading or View post, and the full text of blog descriptions, Tumblr TV captions and reply previews. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |
| `Visible image descriptions` | Shows author-provided image descriptions below each image, including galleries and reblogs. Starts off. Turn it on in Tumblr settings > HushTumblr > Posts. |

These three have no switch:

| Patch | What it does |
|---|---|
| `HushTumblr settings` | Adds a HushTumblr page where you turn features on or off, pause HushTumblr, back up your settings and read the licenses. Open it by long-pressing the Tumblr logo at the top of your dashboard or the Home tab in the bottom bar, from Tumblr's Settings or by long-pressing the Tumblr icon. Works as soon as you patch it in, with no switch. |
| `Remove ad tracking permissions` | Removes Google's advertising ID permission and Android's Privacy Sandbox ad services from Tumblr, so it can't use them. Google Play services then answers with zeros. Works as soon as you patch it in, with no switch. |
| `Spoof signature for Google sign-in` | Helps Google sign-in work in the patched app by naming Tumblr's original signature. It only helps with Morphe MicroG (formerly microG-RE) or the XSpoofSignatures module. Email sign-in doesn't need it. It isn't selected by default. Works as soon as you patch it in, with no switch. |

## Privacy

HushTumblr collects nothing and has no server. The release check is off until you turn it on. Then it asks `api.github.com` for the latest release at most once a day, and when you tap **Check now**. Links to `github.com`, `gitlab.com`, `www.gnu.org`, `ko-fi.com` and `help.tumblr.com` open in your browser only when you tap them. **Report a problem** opens a GitHub issue form with your versions, phone model and the switches you have on filled in, and nothing is posted until you submit it there. Muted posts and word lists stay on your phone. With `More images per post` on, a post with more than 20 new images goes to Tumblr in two saves, because Tumblr takes 20 at a time. Each one goes through Tumblr's own connection to the address the post was already going to. With `Full screen stays on the blog` on, the full-screen viewer asks Tumblr for the blog's own pages of posts, the same ones the blog shows you, through Tumblr's own connection. Which post sits on which page is kept in memory only, and it's gone when Tumblr closes. With `Strip photo location` on, the photos in a post are cleaned in memory as they're sent, and nothing else is sent anywhere.

## Help

- **Android won't install it.** Uninstall stock Tumblr first. Check any Work Profile, Samsung Secure Folder, Android's Private Space, Dual Apps, Second space or other user profile on the phone too. A second Tumblr can hide in any of them, and one signed with a different key blocks installation. Updating a patched copy needs the same signing key.
- **A Tumblr someone else patched.** A ready-made HushTumblr APK from another site is signed with that site's key, so Morphe Manager can't update it. To move to your own build, tap **Export settings** under Pause, backup and diagnostics, uninstall that copy, then install yours and import the file.
- **HushTumblr under another name.** The add-source link at the top is the only source from here, so a bundle that a patch list or a mirror shows under some other name isn't, and it can fall behind or vanish.
- **Android blocks an unverified developer.** On phones where Android Developer Verification is active, enable Google's one-time Advanced flow under Android's **Developer options** (it has a 24-hour wait, and leaving it on lets future updates install), or install the patched APK over ADB (`adb install`), which isn't subject to the check.
- **Morphe Manager says the APK isn't supported.** It has to be the Tumblr 47.7.0.108 `.apkm` bundle with version code 1470700108.
- **Morphe Manager says "Unable to find explicit activity class".** Manager shows that when its own install step fails. Report it on [Morphe Manager's tracker](https://github.com/MorpheApp/morphe-manager/issues).
- **Patching fails with patches from more than one source.** Patch Tumblr with one source at a time. A patch from one source can change the code another source's patch looks for, and then patching stops.
- **A switch seems to do nothing.** Feed filters work as pages load, so scroll or refresh. Tracking and ad changes wait for Tumblr to restart.
- **"Something went wrong" when Tumblr opens, or you get logged out.** Tumblr has acknowledged both as bugs in its own app, so they happen without the patches too.
- **A second Tumblr next to the regular one.** Turn on Expert mode in Morphe Manager and pick Morphe's Clone app patch along with HushTumblr's. Keep its `updatePermissions` and `updateProviders` options on. The copy installs beside your regular Tumblr under its own package name. Sign in to it with your email. `Fix push notifications` only works in the regular app, so don't count on notifications in the copy.
- **Anything else.** [Open an issue](https://github.com/SysAdminDoc/HushTumblr/issues/new/choose) with your HushTumblr and Tumblr versions.

## Supported version

| | Supported |
|---|---|
| App | Tumblr for Android |
| Package | `com.tumblr` |
| Version | **47.7.0.108** |
| Version code | `1470700108` |
| Android | 8.0 or newer |
| Architecture | Any (the bundle carries ARM64, 32-bit ARM and x86 builds) |
| Input | Tumblr's split APK bundle (`.apkm`) |

Every patch is checked against this exact build, and other versions aren't supported.

## Verify a download

Each release ships `SHA256SUMS.txt`, signed as `SHA256SUMS.txt.asc` with the HushTumblr release key. Its fingerprint is `2143 368A A5CE 6E5D FFEA  79CF BBC1 3768 83CF 3AB4` and the public key is [keys/hushtumblr-release.asc](keys/hushtumblr-release.asc). Morphe Manager doesn't check it, so that's up to you. The v0.0.14 bundle's line:

```text
270ebaa3a91cbd0dffde358b9ce691ce2355e463d06dbffbdccfe53353418bb7  patches-0.0.14.mpp
```

```text
gpg --import hushtumblr-release.asc
gpg --verify SHA256SUMS.txt.asc SHA256SUMS.txt
```

A good file shows a good signature with that fingerprint. Then compare the hash with `Get-FileHash` on Windows or `sha256sum` elsewhere.

## Build from source

You need JDK 21 and the Android SDK.

```powershell
.\gradlew.bat :patches:generatePatchesList
.\gradlew.bat :patches:buildAndroid
.\gradlew.bat :patches:test :extensions:tumblr:testDebugUnitTest :extensions:tumblr:lintDebug
```

The bundle lands in `patches/build/release/`. `:patches:fixtureTest` also needs the Tumblr APK in the folder `HUSHTUMBLR_FIXTURE_DIR` points at.

Before publication, `scripts/walk-app.ps1` checks the installed APK against the signed output and the provenance written by `scripts/patch-for-device.ps1`. To walk an existing installation, pass `-SkipPatch -PatchedApk <signed.apk>` and keep its `.provenance.json` beside it. A receipt from an older walk format can't authorize a new release.

The walk records named destinations with native activity and UI checks. The full bundle requires the dashboard, Explore, a Posts search, a tag, blog posts, likes, the Hush settings home and every available settings page. Reducing `-Visit` or `-SettingsPages` leaves a partial walk. Account or server checks that haven't been exercised remain unverified in the local tracker.

The walk also runs Android's verifier against the clean reference and the signed APK under the same device lease. Publication checks the completed comparison, input hashes and exact message counts. If the original input isn't in the fixture folder, pass it with `-CleanApk`.

- `patches/src/main/kotlin/app/morphe/patches/tumblr/` holds the patches, and `shared/compat/AppCompatibilities.kt` names the supported build.
- `extensions/tumblr/` and `extensions/shared/library/` are the Java code that runs inside Tumblr, settings and translations included.
- `patches-list.json` is the generated catalog. `patches-bundle.json` is the Morphe source index and only changes at release time.
- `docs/` maps the hooks in Tumblr 47.7.0.108, and `scripts/release/release.ps1` cuts a release.

## Credits and license

HushTumblr starts from [HushPinterest](https://github.com/SysAdminDoc/HushPinterest) at `debdac4`, which supplied the build, the shared settings library, the bytecode helpers, the privacy and push notification patches and the release checks. Most of that came to HushPinterest from [HushTelegram](https://github.com/SysAdminDoc/HushTelegram), [HushThreads](https://github.com/SysAdminDoc/HushThreads) and [Hushfacebook](https://github.com/SysAdminDoc/Hushfacebook). The patcher and patch template come from [Morphe](https://github.com/MorpheApp) and [ReVanced](https://gitlab.com/ReVanced/revanced-patches). The Tumblr patches come from reading Tumblr itself. Source headers keep their upstream attribution, [provenance.json](provenance.json) maps each file to its origin and license, and the [source ledger](sources/tumblr-sources.json) records other Tumblr patch projects once they've been reviewed.

[GPL-3.0](LICENSE), with the upstream notices in [NOTICE](NOTICE). Tumblr is a trademark of Tumblr, Inc. HushTumblr is an independent project and isn't affiliated with Tumblr.
