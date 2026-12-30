# 🔄🧩 Sync Up

> [!WARNING]
> **This project has been primarily driven by AI. Use it with caution.**
> The only patches that have been tested are the ones I use myself; everything
> else is unverified. Review the code before you run it, and expect rough edges.

[![Add to Morphe](https://img.shields.io/github/v/release/RashKash103/sync-up?sort=semver&display_name=tag&label=Add%20to%20Morphe&labelColor=1f1f26&color=6750a4&style=for-the-badge)](https://morphe.software/add-source?github=RashKash103/sync-up)
[![Documentation](https://img.shields.io/badge/Documentation-read%20it-3d7a5c?logo=materialformkdocs&logoColor=white&labelColor=1f1f26&style=for-the-badge)](https://rashkash103.github.io/sync-up/)
[![Support on Ko-fi](https://img.shields.io/badge/Support%20on-Ko--fi-ff5e5b?logo=ko-fi&logoColor=white&labelColor=1f1f26&style=for-the-badge)](https://ko-fi.com/rkashem)

Morphe patches for [Sync for Reddit](https://play.google.com/store/apps/details?id=com.laurencedawson.reddit_sync).
What each patch does, with pictures of it and every setting it adds, is on the
[documentation site](https://rashkash103.github.io/sync-up/).

Click *Add to Morphe* above to add this patch source to Morphe Manager. It always shows the
current release.

## ❓ About

Sync for Reddit was discontinued after Reddit's 2023 API pricing changes. Sync Up is a
Morphe compatible patch bundle that brings it back: it patches the app to use your own
OAuth client credentials and fixes a handful of things that broke along the way.

Sync Up started as a port of the Sync for Reddit patches from
[Patcheddit](https://github.com/wchill/patcheddit) by [wchill](https://github.com/wchill).
The initial import is a faithful copy of those patches, with the patches for the other
third-party Reddit clients (Boost, RIF, Relay, BaconReader, Joey, Infinity+, Continuum,
Slide) and for Sync for Lemmy left out. Improvements specific to Sync for Reddit are made
here on top of that baseline.

If you use one of those other apps, use [Patcheddit](https://github.com/wchill/patcheddit)
directly. It is the upstream project, and it supports all of them.

### How to use these patches

Add this patch source to Morphe Manager: https://morphe.software/add-source?github=RashKash103/sync-up

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.22.0](https://github.com/RashKash103/sync-up/releases/tag/v1.22.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;113 patches total
<details open>
<summary>📦 Sync for Reddit&nbsp;&nbsp;•&nbsp;&nbsp;112 patches</summary>
<br>

**🎯 Supported versions:**

| v23.06.30-13:39 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Add archive links to menus](#add-archive-links-to-menus) | Adds Wayback Machine and archive.today options to the menus behind a post and behind a link. |  |
| [Automatically undelete Imgur media](#automatically-undelete-imgur-media) | Loads Imgur images and videos that no longer exist from the Wayback Machine. |  |
| [Automatically undelete Reddit content](#automatically-undelete-reddit-content) | Restores the text of removed posts and comments, and the names of deleted authors, from Project Arctic Shift, automatically as a thread opens. This takes the place of Sync Ultra's Restore comment button. |  |
| [Back a see-through picture with gray](#back-a-see-through-picture-with-gray) | Draws a gray backdrop behind a picture whose ink is dark and whose background is transparent, which would otherwise be invisible against the viewer. |  |
| [Back up every setting](#back-up-every-setting) | Writes every setting into a backup, including the ones left at their default, so restoring it puts back exactly what was backed up. Older backups restore as they always have. |  |
| [Back up settings automatically](#back-up-settings-automatically) | Writes Sync's own settings backup into the folder you chose under Settings, Backup, without being asked each time. Adds the rows to that screen. |  |
| [Back up settings to S3](#back-up-settings-to-s3) | Sends your settings backup to a bucket in S3-compatible storage, such as Amazon S3, Cloudflare R2, Backblaze B2, or Garage, and restores from there. Set it up under Settings, Backup, or here while patching. Setup guide: https://github.com/RashKash103/sync-up/blob/main/docs/help/s3-backups.md | • S3 endpoint<br>• S3 region<br>• S3 bucket<br>• Folder in the bucket<br>• Path-style addressing<br>• S3 access key ID<br>• S3 secret access key<br>• Encryption passphrase<br>• Lock the S3 settings<br>• Restore only your own account's backups |
| [Choose pictures with the photo picker](#choose-pictures-with-the-photo-picker) | Opens Android's photo picker instead of the file browser when choosing a picture to upload. |  |
| [Choose swipe actions in one sheet](#choose-swipe-actions-in-one-sheet) | Chooses the three actions a long swipe on a post or a comment steps through in one sheet, in order, in place of Sync's three separate lists. |  |
| [Choose the post menu's rows](#choose-the-post-menu-s-rows) | Lets the rows of a post's menu be put in any order and left out, under Settings > Posts. |  |
| [Choose what the bottom bar shows](#choose-what-the-bottom-bar-shows) | Lets the bottom bar and the tablet side bar show any of Sync's own tabs and actions, in any order, chosen and dragged into place under Settings > General. |  |
| [Clone Sync app](#clone-sync-app) | Changes the app package name so that the app can be installed more than once, with ".morphe" appended to it unless another name is given. Each cloned install needs a package name of its own. Use this rather than the universal "Clone app" patch, which leaves the app unable to read or write anything once its providers are renamed, and select only one of the two. | • Package name<br>• Update permissions<br>• Update providers<br>• App name |
| [Colorful viewer backgrounds everywhere](#colorful-viewer-backgrounds-everywhere) | Sync's Use colorful backgrounds applies however a picture is opened, so one opened from the feed is drawn on a color from the picture, as one opened from its post is. |  |
| [Continue on another device](#continue-on-another-device) | On Android 17 and later, offers the post, subreddit, or picture open in Sync to the reader's other devices with Handoff, opening it there in Sync, or in a browser where Sync is not installed. |  |
| [Copy the text of any post](#copy-the-text-of-any-post) | Adds Copy selftext to the Copy menu of a picture or link post that has text, as Sync offers on a text post. |  |
| [Customize the comment navigation bar](#customize-the-comment-navigation-bar) | Adds settings under Settings > Comments for Sync's navigation bar along the foot of a thread: which buttons it shows, Top, Sort, and Refresh among them, one pill or separate pieces, their order, lines between the buttons, horizontal or vertical, its size, and its colors. The bar comes in whole as a thread opens. |  |
| [Disable Sync for Lemmy bottom sheet](#disable-sync-for-lemmy-bottom-sheet) | Disables the bottom sheet at the startup that asks you to signup to "Sync for Lemmy". |  |
| [Disable ads](#disable-ads) | Removes the ads shown between posts. |  |
| [Drag pictures into other apps](#drag-pictures-into-other-apps) | Long-press a picture in the viewer and move your finger to drag it into another app, such as one open beside Sync in split screen. |  |
| [Expressive look](#expressive-look) | Adds an Expressive style under Settings > Style: Sync's own look with Material 3 Expressive's shapes, sizes, colors, and motion, each part of which can be turned off. Off until chosen. |  |
| [Filter comments](#filter-comments) | Filters comments by words, by who wrote them, or by score, on Sync's own Filters screen, and lets post keyword filters take a regular expression or apply to one subreddit. |  |
| [Fix /s/ links](#fix-s-links) | Opens Reddit's shortened /s/ share links in the app. |  |
| [Fix Imgur links](#fix-imgur-links) | Resolves Imgur links in the app instead of through Sync's proxy, which no longer exists. |  |
| [Fix Open in browser](#fix-open-in-browser) | Opens Reddit and Imgur links in a browser when Open in browser, or any other way out of the app, is used, instead of opening them in Sync again. |  |
| [Fix Redgifs API](#fix-redgifs-api) | Fixes loading RedGifs media, which RedGifs otherwise refuses. |  |
| [Fix a superscript holding brackets](#fix-a-superscript-holding-brackets) | Draws a superscript holding brackets, such as a Wikipedia citation marker, as the marker rather than as broken characters. |  |
| [Fix deleting a download](#fix-deleting-a-download) | Makes the Delete button on a finished download delete the saved file, and say so only when it did. |  |
| [Fix links broken by Reddit's escaping](#fix-links-broken-by-reddit-s-escaping) | Opens a link whose address contains an underscore or other punctuation. Reddit escapes those in the text it hands out, and Sync builds the link with the backslashes still in it, so the link leads nowhere. |  |
| [Fix loading more comments](#fix-loading-more-comments) | Loads the comments behind a "view more" from the thread instead of the endpoint Reddit stopped answering. |  |
| [Fix opening albums](#fix-opening-albums) | Looks a post up through Reddit's thread endpoint instead of the one Reddit stopped answering, which is what an album is opened by. |  |
| [Fix other discussions](#fix-other-discussions) | Lists the other posts of a link under Other discussions again, by searching Reddit for them, since Reddit no longer answers the request Sync makes. |  |
| [Fix post thumbnails](#fix-post-thumbnails) | Fixes loading post thumbnails by correcting their URLs. |  |
| [Fix random subreddit](#fix-random-subreddit) | Opens a random subreddit again, picked by RedditRand or by Reddit search, since Reddit no longer picks one itself. |  |
| [Fix revealing spoilers](#fix-revealing-spoilers) | Opens a spoiler where it sits when it is tapped, which Sync otherwise answers with "Missing post information". |  |
| [Fix running out of memory](#fix-running-out-of-memory) | Lets a thread's screen go once it is closed. Each one used to stay in memory, so a long session filled it and the app crashed. |  |
| [Fix searching for a picture](#fix-searching-for-a-picture) | Searches for a picture with Google Lens. Sync asks Google's search-by-image page, which Google retired and which now answers every request with an error. |  |
| [Fix the flair list](#fix-the-flair-list) | Loads a subreddit's flairs where Reddit refuses the list, and draws their emoji as pictures rather than as codes. |  |
| [Fix the video position bar falling behind](#fix-the-video-position-bar-falling-behind) | Moves the position bar under a video straight to where the video has reached, instead of animating it there. The animation can be left unfinished for seconds at a time, which leaves the bar sitting still while the video plays on. |  |
| [Fix video downloads](#fix-video-downloads) | Fixes a bug in Sync's MPD parser resulting in only the audio-track being saved. |  |
| [Floating bottom bar](#floating-bottom-bar) | Adds settings under Settings > General to draw the bottom bar as a rounded bar floating over the feed, and to put see-through or frosted glass behind the bar and the floating button. Off until turned on. |  |
| [Fonts](#fonts) | Adds an app font, chosen under Settings > General, and families to pick for each view's titles, descriptions, and text, each drawn at the weight that part already had. Adds Inter, Geist, Figtree, Manrope, and Plus Jakarta Sans. |  |
| [Gather this bundle's settings in one place](#gather-this-bundle-s-settings-in-one-place) | Adds a Sync Up screen at the top of the settings holding a copy of every row these patches add, so they can be found and changed without hunting for them. Each row also stays where it already was. |  |
| [Gestures for the video player](#gestures-for-the-video-player) | Double tap a video or GIF to play or pause it rather than zoom, drag sideways to seek, and drag up or down after a double tap for volume. |  |
| [Glass look](#glass-look) | Adds a Glass style under Settings > Style that redraws Sync in glass: posts, comments, and settings as panes over a soft wash of the theme's color, glass buttons and chips, dark glass controls in the viewer and the album, and gentle motion, each of which can be shaped or turned off. Off until chosen. |  |
| [Haptic feedback (Experimental)](#haptic-feedback-experimental) | Adds shaped haptics, as Android's own apps have, when you vote, save, refresh, swipe, scroll, send, or open things, each of which can be turned off. They are off until turned on in Settings > General. |  |
| [Hidden previews](#hidden-previews) | Lets a hidden NSFW preview be drawn as a blur of the picture rather than a solid color, and spoiler previews be hidden too, under Settings > Filters. |  |
| [Hide the online count](#hide-the-online-count) | Takes the number of people online off a subreddit's header and About page, since Reddit no longer sends it and Sync shows 0. |  |
| [Icon sets](#icon-sets) | Lets you choose the icons Sync draws from ten sets: Sync's own, Tabler, Lucide, Phosphor, Material Symbols, Material Design Icons, Heroicons, Fluent, Bootstrap, and Iconoir, with a preview of each. Starts on Sync's own. Votes and saves are drawn filled. |  |
| [Keep the feed's header when the screen changes](#keep-the-feed-s-header-when-the-screen-changes) | Puts the feed's header back where it was after a fold or a rotation, rather than losing it. |  |
| [Keep the links in the text of a post](#keep-the-links-in-the-text-of-a-post) | Keeps the formatting and links in the body shown under a post, which Sync otherwise discards. |  |
| [Keep transparency in a picture](#keep-transparency-in-a-picture) | Draws the transparent parts of a picture opened in the viewer as the background behind it rather than as white. |  |
| [Keep your place in a feed](#keep-your-place-in-a-feed) | Returns a feed to the post you were on rather than to the top, where posts have been cleared out of the cache while you were reading. |  |
| [Label AI pictures](#label-ai-pictures) | Labels a picture in the viewer that carries the pattern Google's or OpenAI's image models leave, checked on the phone, and optionally asks OpenAI or Google on your own account. |  |
| [Let Android say what was copied](#let-android-say-what-was-copied) | Drops Sync's own message after copying something on Android 13 and later, which show their own. |  |
| [Lists of painted and tagged users](#lists-of-painted-and-tagged-users) | Adds pages to the Comments settings listing the users you have painted and tagged, where each can be searched for, changed, or removed. |  |
| [Load full-size ImgBB pictures](#load-full-size-imgbb-pictures) | Opens pictures hosted on ImgBB at full size, where ImgBB served the app a small, blurry thumbnail. |  |
| [Load threads whose text contains a dollar sign](#load-threads-whose-text-contains-a-dollar-sign) | Stops a thread failing to load when the text in it contains a dollar sign. |  |
| [Lock an account with a PIN](#lock-an-account-with-a-pin) | Adds a PIN to the Security settings that is asked for when an account is opened and, if you like, when the app is opened, beside or instead of Sync's fingerprint lock. |  |
| [Make an address in a post tappable](#make-an-address-in-a-post-tappable) | Draws a bare address in a post's body as a link. |  |
| [Make room for a superscript](#make-room-for-a-superscript) | Stops a comment written as superscript being drawn with its top cut off by the author's name above it. |  |
| [Media badges](#media-badges) | Lets the badge on a picture for a video, a GIF, an album, or NSFW be drawn as a small label in a corner, in words or as an icon, under Settings > Media. |  |
| [Modify login WebView](#modify-login-webview) | Modify the WebView used for logging into reddit to prevent login issues |  |
| [More actions on the floating button](#more-actions-on-the-floating-button) | Puts up to five more of Sync's own actions beside the feed's floating button, chosen and put in order under Settings > General. |  |
| [More theme colors](#more-theme-colors) | Adds link, background, card, chip, icon, bar, selected tab, rail, pane divider, and navigation pill colors to Theme management, set separately for dark and light mode, and lets its preview show two panes and the navigation pill. |  |
| [Name the comment sort a thread is in](#name-the-comment-sort-a-thread-is-in) | Names the sort a thread's comments are actually in, and marks the sort the post suggests, where Sync showed Top for a thread in Best and put (suggested) on whichever sort was picked. |  |
| [Navigation pill](#navigation-pill) | Adds a setting under Settings > General for a floating pill that moves through posts, comments, and pictures, opens posts, and goes back, so Sync can be used from the pill alone. Off until turned on. |  |
| [Offer reasons when reporting](#offer-reasons-when-reporting) | Offers the subreddit's own rules and Reddit's site-wide reasons when reporting a post, and sends the one chosen as the reason Reddit records. Sync only ever asks for a reason to be typed. |  |
| [Open links from search](#open-links-from-search) | Opens a link pasted into the search panel, or the end of a Reddit address such as r/pics/comments/abc123, as if it had been tapped in a comment. |  |
| [Open new wiki pages in the browser](#open-new-wiki-pages-in-the-browser) | Opens a subreddit's wiki page in the browser when Sync cannot load it, as with pages that are only on Reddit's new wiki, instead of saying Error loading wiki. Links to the new wiki open there too, and every wiki page offers the new one. |  |
| [Pick colors from the screen or a picture](#pick-colors-from-the-screen-or-a-picture) | Adds a button to Sync's color picker for taking a theme color from a picture, such as a screenshot, on Android 17 and later an eyedropper for anything on the screen, and a row of preset colors. |  |
| [Picture-in-picture for videos](#picture-in-picture-for-videos) | Adds a setting under Settings > Media that keeps a video playing in a small window when you leave the viewer. Off until turned on. |  |
| [Play Reddit video links in Sync](#play-reddit-video-links-in-sync) | Opens a reddit.com/link/…/video/ link, a video uploaded into a post or a comment, in Sync's own video player instead of a browser. |  |
| [Play Reddit videos that have no HLS playlist](#play-reddit-videos-that-have-no-hls-playlist) | Plays a Reddit video from its DASH manifest rather than its HLS playlist. Some videos have no playlist at all and answer COULD NOT LOAD VIDEO while downloading perfectly; those play with this on. |  |
| [Play a YouTube video where Sync's player cannot](#play-a-youtube-video-where-sync-s-player-cannot) | Plays the video in a web view when Sync's YouTube player fails to start, which it now always does: the player asks the official YouTube app for a service Google has removed. Covers the player in a link's sheet and the full screen one. |  |
| [Predictive back gesture](#predictive-back-gesture) | Shows what is beneath while you swipe back, on Android 14 and later: a screen slides or shrinks away, a sheet sinks, and a dialog or menu shrinks. |  |
| [Read Instagram posts in Sync](#read-instagram-posts-in-sync) | Opens an Instagram post as a thread, with its caption, its picture, and its comments, read from a Kittygram instance you host yourself. Nothing is fetched until you set that address, nothing is ever asked of Instagram directly, and a mirrored post cannot be voted on or replied to. |  |
| [Read X posts in Sync](#read-x-posts-in-sync) | Opens an X post as a thread, with its words, its pictures or video, and the replies under it, read from a Shitter instance you host yourself. Nothing is fetched until you set that address, nothing is ever asked of X directly, and a mirrored post cannot be voted on or replied to. |  |
| [Recover post thumbnails from the archive](#recover-post-thumbnails-from-the-archive) | Loads a post's thumbnail from the Wayback Machine when its Reddit preview has been purged. |  |
| [Redirect Gfycat links to RedGifs](#redirect-gfycat-links-to-redgifs) | Loads Gfycat links from RedGifs, including the autoplaying video Sync asks its own proxy for. |  |
| [Repair a gallery Reddit says has failed](#repair-a-gallery-reddit-says-has-failed) | Finds the pictures of a gallery that opens empty because Reddit marked them as failed, by asking i.redd.it for them, and leaves a gallery with nothing wrong untouched. |  |
| [Report a Sync problem](#report-a-sync-problem) | Adds a row that reports a problem with Sync, or with the patches, as a GitHub issue with the build and the link already filled in, and a way to record what the app logs, and the screen, while the problem happens. Nothing about your account is included, and a GitHub account is needed to post it. |  |
| [Resizable panes](#resizable-panes) | Adds handles in tablet mode that drag to resize the two panes and to widen the side bar, which then shows each button's name. |  |
| [Say why media is missing](#say-why-media-is-missing) | Says when a picture, GIF, video, or album was deleted from Reddit, RedGifs, Imgur, or Streamable, where Sync showed a general error. |  |
| [Scrub through GIFs](#scrub-through-gifs) | Opens a GIF Reddit hosts, such as one linked in a comment, as the video Reddit keeps of it, so it can be paused and scrubbed like any video. |  |
| [Send a message without a subject](#send-a-message-without-a-subject) | Sends a message to a person without asking for a subject, which Reddit never shows: a new message arrives as a Reddit Chat message. A message to a subreddit's moderators still asks, since that one is what they see in their queue. |  |
| [Show a hidden profile from the archive](#show-a-hidden-profile-from-the-archive) | Fills in a profile from Project Arctic Shift when Reddit answers with nothing. |  |
| [Show a posted comment straight away](#show-a-posted-comment-straight-away) | Shows a comment or an edit as soon as it is sent, where some of Reddit's answers made the app take it for a failure and leave it out until the thread was refreshed. |  |
| [Show a subreddit's banner on its feed](#show-a-subreddit-s-banner-on-its-feed) | Draws the banner a subreddit sets at the top of its posts, rather than only on its About page. |  |
| [Show crossposted galleries](#show-crossposted-galleries) | Draws a crosspost of a gallery with its pictures, as the original is drawn, rather than as a link with none. |  |
| [Show downloads as a Live Update](#show-downloads-as-a-live-update) | Shows a download's progress at the top of the notifications, on the lock screen, and in the status bar, on Android 16 and later. |  |
| [Show mature content](#show-mature-content) | Turns on NSFW posts in one tap, from Filters or when a subreddit comes back hidden, by making the account a private community of its own and turning its mature content setting on. |  |
| [Show media in a comment where it sits](#show-media-in-a-comment-where-it-sits) | Draws a link in a comment as the picture or video it points at rather than as a chip naming where it goes. |  |
| [Show polls](#show-polls) | Draws a poll's options, what each has been given, and when voting closes under the post, with a link out to vote. Sync otherwise shows a poll as an empty post. |  |
| [Show posts hidden from a profile](#show-posts-hidden-from-a-profile) | Adds a chip to a profile that fills in the posts and comments its author has taken off it, from Project Arctic Shift. Nothing is asked of the archive until the chip is tapped. |  |
| [Show the feed while a post is swiped away](#show-the-feed-while-a-post-is-swiped-away) | Draws the screen behind a post as it is dragged aside, which is otherwise left black. |  |
| [Show videos posted in comments](#show-videos-posted-in-comments) | Draws a video posted in a comment in the comment, and plays it when tapped. |  |
| [Sign in again without a duplicate account](#sign-in-again-without-a-duplicate-account) | Signing in to an account Sync already has replaces it rather than adding a second copy, so the account list stays as it was and the newer sign-in is the one that is used. Without this, signing in again leaves two identical rows in the account switcher, one of them holding credentials that have been superseded. |  |
| [Slide through a gallery while peeking](#slide-through-a-gallery-while-peeking) | While holding a gallery to peek at it, sliding the finger sideways shows its other pictures, with a small label saying which one is showing. |  |
| [Spoof client](#spoof-client) | Restores functionality of the app by using custom client ID. | • OAuth client ID<br>• Redirect URI<br>• User agent<br>• Imgur client ID |
| [Stack a link post's picture over its title in columns](#stack-a-link-post-s-picture-over-its-title-in-columns) | Draws a link post's picture across the top of its card with the title underneath where the feed is in more than one column, instead of beside the title in the width that is left over. |  |
| [Stop comments ghosting as a thread folds](#stop-comments-ghosting-as-a-thread-folds) | Collapsing or expanding a comment draws the thread twice over for a moment, one copy sliding across the other. Compresses the comments being folded away or unfolded into the space they occupy, so nothing is ever drawn over anything. |  |
| [Stop the toolbar menus closing the app](#stop-the-toolbar-menus-closing-the-app) | Keeps Sync open when the sort or overflow button in the toolbar is tapped, which closes it on some devices. |  |
| [Sync Up in Sync's setup](#sync-up-in-sync-s-setup) | Adds pages to Sync's own setup for the style, menus, media badges, mature content, and the credits, puts a few Sync Up switches on its Settings page, adds the floating bar to Navigation type, and takes away Restore purchases. |  |
| [Sync's actions in the share sheet](#sync-s-actions-in-the-share-sheet) | Adds Open in browser, Copy title, and Copy as Markdown to the top of Android's share sheet when sharing from Sync, on Android 14 and later. |  |
| [Tidy interactive posts](#tidy-interactive-posts) | Replaces the notice Reddit leaves on a post Sync cannot draw — a game or another interactive post — with one line saying what it is and a link to open it. |  |
| [Translate posts and comments](#translate-posts-and-comments) | Translates a post or comment where it sits, on this device, through DeepL, or Google Cloud. |  |
| [Unblock Imgur](#unblock-imgur) | Loads Imgur pictures, videos, and albums another way where Imgur refuses the region, through DuckDuckGo's image proxy, a Rimgo instance, or a proxy of your own. Off until it is turned on under Settings > Redirects. |  |
| [Unlock 90 or 120 Hz where Sync is held at 60](#unlock-90-or-120-hz-where-sync-is-held-at-60) | For phones that keep apps at 60 Hz unless they ask for more: Sync asks for the screen's highest refresh rate. Phones that already run it faster see no change. |  |
| [Unlock Sync Ultra](#unlock-sync-ultra) | Turns on the Sync Ultra features that work on the phone alone, including painting users and reading text out of images, and removes the offers to buy it. Tagging users works without it, and removed comments are restored by Automatically undelete Reddit content. |  |
| [Upload pictures to Reddit](#upload-pictures-to-reddit) | Uploads a picture to Reddit, which hosts them itself, rather than to Imgur, whether it is being posted or written into a comment. Sync's own Imgur key is shared by every copy of the app and has been spent, so an upload fails; this needs no key of its own, only the account already signed in. Where Reddit cannot be reached the app still tries Imgur as before. |  |
| [Use /user/ endpoint](#use-user-endpoint) | Replaces the deprecated /u profile endpoint with /user. |  |
| [Views per feed](#views-per-feed) | Change view shows and changes the view of the feed it is opened on where the feed has one of its own, and Customize view opens on that view, with the default view, this feed's view, and every feed's own view at the top. Its View type chips show any view's settings without making it the default. |  |

</details>

<details open>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Enable Android debugging](#enable-android-debugging) | Enables Android developer debugging capabilities. Including this patch can slow down the app. |  |

</details>

<!-- PATCHES_END -->

### What the patches do

The list above is generated from the bundle and carries the short description shown in
Morphe Manager. This section covers the same patches in more detail: what each one
changes, and where it stops.

Patches that reach out to an archive only do so when the app has already come up empty,
and never speculatively. Nothing is prefetched, and nothing is sent anywhere except the
service being asked.

Whichever patches you choose, Settings > Everything else gains three rows under *Credits*:
this project, its repository, and the version of the patches the app was built with. The
version opens that release's notes, and a prerelease says so beside a warning icon. That is
the only place in the app that says it has been patched at all; everywhere else reads as
Sync's own. Only *Enable Android debugging*, which works on any app, does not add them.

#### Essentials

- <a name="spoof-client"></a>**Spoof client** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/spoof-client/)) — Replaces Sync's revoked OAuth credentials with your own client ID,
  redirect URI, and user agent. Nothing else works without this. See
  [Getting started](#-getting-started). Its `Imgur client ID` option is separate and optional;
  see [Uploading pictures](#uploading-pictures). All four are optional and can
  also be set in the app, under Settings > Everything else > Sync Up client, which means a copy can
  be patched with none of them given and told afterwards, which is useful where whatever does
  the patching has no credentials of its own. Each row says whether it is reading what you typed or
  what the build was given, and offers a way back to the latter. Where no client ID is given at
  all, the app says so on the way in: as part of the setup on a first run, before there is any
  question of signing in, and as a notice afterwards that leads straight to the row.

  What the build was given is copied onto the device the first time the app runs, so patching
  again later without naming one keeps the ID already in use rather than emptying it. Where the
  new build names a different one, that is taken instead; anything you typed in the app always
  wins. None of the four, and no PIN, is written into Sync's Backup file; they are kept where a
  backup cannot reach them.

  A row's icon or the subtitle on the way in is left out rather than insisted on where the app
  is not laid out the way this expects, so nothing cosmetic can stop the app signing in.
- <a name="fix-running-out-of-memory"></a>**Fix running out of memory** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/fix-running-out-of-memory/)) — Every thread opened
  and closed used to stay in memory with everything on it, so a long session filled the app's
  memory and it crashed, wherever it next asked for some. Two things held them. Sync's read-aloud
  bar starts a text-to-speech engine with the thread's screen and never shuts it down, and the
  connection to the speech service keeps it, and the screen, alive; the engine is now made
  holding nothing of the screen's and shut down as the screen closes. And several of this
  bundle's own records kept what they were about past its screen; they now forget a screen's
  views as it closes. Measured with heap dumps: before, each of six threads opened and closed was
  still held afterwards, in Stock, Glass, and Expressive alike; after, none was, and the same for
  subreddit windows, the picture viewer, and the settings.
- <a name="modify-login-webview"></a>**Modify login WebView** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/modify-login-webview/)) — Routes the login page through the extension so that signing in
  completes.
- <a name="fix-s-links"></a>**Fix /s/ links** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/fix-s-links/)) — Reddit's shortened `/s/` share links resolve to a real thread rather
  than failing.
- <a name="use-user-endpoint"></a>**Use /user/ endpoint** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/use-user-endpoint/)) — Profiles are fetched from `/user/`; the `/u/` form Sync used is
  no longer served.
- <a name="fix-opening-albums"></a>**Fix opening albums** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/fix-opening-albums/)) — Reddit stopped answering `/api/info`, the endpoint Sync looks a post
  up by, and refuses `/by_id` beside it, so an album raised an error instead of opening. The
  post is read from its own thread, which publishes the same gallery, and the reply is cut back
  to the shape the old endpoint answered in. Ordinary listings were never affected.
- <a name="fix-loading-more-comments"></a>**Fix loading more comments** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/fix-loading-more-comments/)) — Reddit stopped answering `/api/morechildren` as well, so a
  "view more" only ever raised an error. The comments behind it are read from the thread, where
  Reddit still serves any comment and everything hanging from it, and the reply is flattened the
  way the old endpoint answered. The comments already on screen are left out, so nothing is
  drawn twice. Ten comments are fetched at a time, each with its replies and all at once, and the
  rest come back as another "load more", so even a thread with thousands of comments can be read
  to the end a batch at a time. What is asked for is asked for the way Sync asks for it, author pictures
  included. Reddit only puts those in the answer when they are asked for, and Sync's parser
  takes a comment's picture from there and from nowhere else, so comments behind a "view more"
  were drawn with no picture beside the name until this asked as well.
- <a name="stop-the-toolbar-menus-closing-the-app"></a>**Stop the toolbar menus closing the app** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/stop-the-toolbar-menus-closing-the-app/)) — On some devices the app closed the moment the
  sort or overflow button in the toolbar was tapped. A menu opened from the toolbar is drawn
  hanging from under it rather than rising from the bottom, and to place it there Sync takes the
  behavior off the sheet's layout parameters. Material's own edge-to-edge handling then asks
  that same sheet for its behavior the first time the window hands it its insets, and where
  there is none it throws, on the main thread. Whether the insets reach the sheet at all depends
  on the device, which is why only some copies did this; the sort chip under the subreddit title
  never enters that mode and was never affected. This answers the one question Material asks and
  leaves its edge-to-edge work undone for a sheet that has no behavior to find. Sync already
  leaves the navigation bar alone for those menus, so there is nothing of it to miss, and every
  other sheet still has its behavior and is untouched.
- <a name="load-threads-whose-text-contains-a-dollar-sign"></a>**Load threads whose text contains a dollar sign** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/load-threads-whose-text-contains-a-dollar-sign/)) — Sync rewrites code blocks and links
  before drawing them and puts the matched text back as a replacement, where a dollar sign
  does not stand for itself. Text such as `${SYS_USER}` aborted the whole thread with
  "Error loading page".
- <a name="fix-revealing-spoilers"></a>**Fix revealing spoilers** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/fix-revealing-spoilers/)) — Tapping a spoiler opens it where it sits. Sync answers a tap by
  taking the markers out of the body it stores for the post and writing that back, which only
  runs for one kind of post and reads a body the markers have already been taken out of, so a
  tap said "Missing post information" instead. A spoiler is hidden by being painted in the
  color it sits on, so the one tapped is remembered and that painting is skipped. Nothing is
  fetched, stored, or rewritten, and a spoiler closes again if the text is built afresh.
- <a name="fix-random-subreddit"></a>**Fix random subreddit** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/fix-random-subreddit/)) — Reddit retired `r/random` and
  `r/randnsfw`, so Sync's *Random* button and action closed and put you back where you were. A
  random subreddit is picked instead and handed to Sync in the shape it asked for, so it opens as
  it always did, and *Random NSFW* still picks only from NSFW subreddits. By default the pick comes
  from RedditRand, a free service that keeps a list of subreddits, with Reddit's own subreddit
  search as the fallback when it does not answer. *Where a random subreddit comes from*, under
  Settings > General, can be set to Reddit search alone, which asks only Reddit, at the cost of
  leaning toward larger subreddits.
- <a name="fix-other-discussions"></a>**Fix other discussions** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/fix-other-discussions/)) — *Other Discussions* in a thread's
  menu lists the other posts of the same link. Sync asked a Reddit address that no longer
  answers, so the list stayed empty. The same question is asked of Reddit's search, by the link's
  address, and the results page as before.
- <a name="unlock-sync-ultra"></a>**Unlock Sync Ultra** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/unlock-sync-ultra/)) — Turns on the parts of Sync's subscription that need nothing but the
  device they run on, and takes away what can no longer be had.
  - **Website previews** in a post or a comment — including the picture beside them. Sync asks
    its own proxy for that picture and the proxy refuses everything now, so every preview but a
    video's came out as a broken image. The page is read instead and asked which picture it
    names for being quoted, which is what pages have carried in their head for years. What each
    page answers is remembered, so a thread full of links to one place asks it once.
    - The switch for it is under *Settings > Link handling > Link styles*, beside Sync's own
      *Expanded comment links*. Sync keeps it on a screen nobody can open, where it had a
      `defaultValue="true"` it was never read with, so the row here carries no default at all
      and draws whatever is already stored.
    - **Website preview size** sits beside it. Sync draws one card — a picture as wide as the
      text with the address across the foot of it — and offers no say in it, so a post carrying
      a few links is mostly pictures. Four shapes are offered: Sync's own card, a row with a
      large picture, a row with a small picture, and just the pictures side by side. The two
      rows keep the whole width, with the picture a square at the left and the address beside
      it, which is the shape Sync already draws for a link straight to a picture; the smallest
      drops the address altogether and runs the pictures together on one line at the end of the
      body, each numbered to match the superscript beside its link. Where there is no picture to
      show, all three draw the icon Sync's own card draws rather than an empty panel. The card is
      what a copy that upgrades keeps.
    - **A picture that cannot be fetched is shown as a link**, in all four shapes. Sync asks for
      a preview's picture once and draws a crossed-out picture the first time that fails, which
      reads as something broken. Here a failed picture is asked for twice more, a few seconds
      apart, so one that failed on a slow moment still arrives. Where it never does, the card
      keeps the plain link icon it shows while loading.
  - **Painting a user works.** *Paint user* in a comment's menu, and the paint chip on a
    profile, both open the color picker, and the color is drawn on that user's name wherever
    it appears. Paints are kept on this phone.
  - **Tagging a user works.** *Tag user* is in the same two places. Sync never kept tagging
    behind the subscription, so it needs nothing from this patch, and tags are kept on this phone
    too.
  - **To see everyone you have painted or tagged**, use *Settings > Comments > Painted users* or
    *Tagged users*, from *[Lists of painted and tagged users](#lists-of-painted-and-tagged-users)*.
  - **Restoring removed comments works, automatically, through a different patch.** Sync
    Ultra's own *Restore comment* button asked a service that now refuses it, so that button stays
    hidden. *[Automatically undelete Reddit content](#automatically-undelete-reddit-content)*,
    which is on by default, restores every removed post and comment it can as the thread opens,
    with no button to press.
  - **Reading text out of an image**, **following a link past Google's copy of a page**,
    **opening the app logged out**, and the joke-link bypass. Each still obeys its own setting;
    the patch only answers the questions asked before that setting is reached.
  - **Log out on exit** gets its switch back. Sync shipped the row hidden and never revealed it,
    so the setting behind it could not be reached by anyone, subscriber or not. It now appears
    under *Settings > Privacy > Extended privacy*.
  - Those questions were three: whether the copy is paid for, whether a flag was turned on from
    afar, and — for several of them — whether the account reading it is one of the developer's
    own. The last two mean some of these were finished and then never given to anyone.
  - **What stays off**: copying paints and tags to Sync's servers so they follow you to another
    device, and Sync's cloud backup of your settings. Both need Sync's servers, which no longer
    answer, and a button that can only fail is worse than no button. This does not affect painting
    or tagging on the phone you are using. To keep settings off the phone, use *[Back up settings
    automatically](#back-up-settings-automatically)* or *[Back up settings to S3](#back-up-settings-to-s3)*. Sync's own translating is replaced rather than
    unlocked; see *Translation* above.
  - The **Sync Ultra screen is removed** from settings, along with the cloud backup section that
    needed it, the offer to buy it in the account switcher, and the *Get Sync Ultra* row in the
    navigation drawer.
- <a name="disable-ads"></a>**Disable ads** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/disable-ads/)), <a name="disable-sync-for-lemmy-bottom-sheet"></a>**Disable Sync for Lemmy bottom sheet** — Removes the ads shown between
  posts, and the prompt to sign up to Sync for Lemmy at startup.
- <a name="show-a-posted-comment-straight-away"></a>**Show a posted comment straight away** ([read more](https://rashkash103.github.io/sync-up/patches/essentials/show-a-posted-comment-straight-away/)) —
  Reddit answers some new comments and edits in a newer, compact shape, and the app read every
  one of those as a failure: the comment was posted, but it did not appear until the thread was
  refreshed, and the app's only word about it was a notification many phones never show. This
  puts such an answer back in the shape the app reads, so the comment appears where it belongs
  as soon as it is sent, with its own upvote. An answer that already reads correctly, or that
  names an error, is left exactly as it is.

#### Media

- <a name="fix-redgifs-api"></a>**Fix Redgifs API** ([read more](https://rashkash103.github.io/sync-up/patches/media/fix-redgifs-api/)) — RedGifs refuses Sync's requests as they stand; this makes them
  acceptable again.
- <a name="redirect-gfycat-links-to-redgifs"></a>**Redirect Gfycat links to RedGifs** ([read more](https://rashkash103.github.io/sync-up/patches/media/redirect-gfycat-links-to-redgifs/)) — Gfycat shut down and its domains no longer resolve.
  Much of its content moved to RedGifs, and Gfycat links are answered from there. Content
  that did not move stays broken.
- <a name="fix-imgur-links"></a>**Fix Imgur links** ([read more](https://rashkash103.github.io/sync-up/patches/media/fix-imgur-links/)) — Sync resolves Imgur links through a proxy of its own that no longer
  exists. Those requests are answered in the app instead. An album that still exists is read
  from its own page; one that has gone is looked for in the archive, where only albums
  captured while Imgur still rendered the list into the page can be recovered.
- <a name="fix-post-thumbnails"></a>**Fix post thumbnails** ([read more](https://rashkash103.github.io/sync-up/patches/media/fix-post-thumbnails/)) — Corrects the thumbnail URLs Sync builds.
- <a name="show-crossposted-galleries"></a>**Show crossposted galleries** ([read more](https://rashkash103.github.io/sync-up/patches/media/show-crossposted-galleries/)) — Reddit gives a crosspost
  of a gallery none of the pictures: they are only on the original, and Sync draws the crosspost
  as an album with no picture. This copies the original's gallery onto the crosspost, so it is
  drawn and opened like the original, with "xpost from" still shown. A crossposted picture or
  video already worked, since Reddit gives those a preview of their own.
- <a name="fix-video-downloads"></a>**Fix video downloads** ([read more](https://rashkash103.github.io/sync-up/patches/media/fix-video-downloads/)) — Corrects Sync's MPD parser, which saved only the audio track.
- <a name="fix-the-video-position-bar-falling-behind"></a>**Fix the video position bar falling behind** ([read more](https://rashkash103.github.io/sync-up/patches/media/fix-the-video-position-bar-falling-behind/)) — The bar under a video stops where it is
  while the video plays on and the clock beside it keeps counting, then jumps to catch up
  the seconds it sat out, though a touch anywhere brings it back sooner. The viewer asks for a new
  position about thirty times a second, and from Android 7 it asks for the move to be
  animated; each ask replaces the animation the one before it started, so where they are
  replaced faster than they are drawn, none of them moves the bar at all. The position is
  written straight to the bar instead, which is what Sync already does on Android 6 and
  below. Measured on a two and a half minute video: the bar sat still for up to two seconds
  at a time before, and not once after.
- <a name="play-reddit-videos-that-have-no-hls-playlist"></a>**Play Reddit videos that have no HLS playlist** ([read more](https://rashkash103.github.io/sync-up/patches/media/play-reddit-videos-that-have-no-hls-playlist/)) — Sync asks for every Reddit video at
  `v.redd.it/<id>/HLSPlaylist.m3u8`, and for a small share of videos that file is not there:
  Reddit answers it 403 while the DASH manifest beside it answers normally and lists the video's
  own files. The viewer then draws *COULD NOT LOAD VIDEO*, which is ExoPlayer giving up with the
  cause unrecognized and says nothing about what went wrong. Meanwhile the same video downloads
  perfectly, because the download reads the manifest, and plays once downloaded, because what
  plays then is the file on the device. This builds the address from the manifest instead, which
  is the one Reddit always serves. Measured over 97 videos an hour old: 75 served both, 21 served
  neither — posts whose media has been pulled — and one served the manifest and refused the
  playlist. None did the reverse. Sync's own player already builds a DASH source for an address
  ending `.mpd`, so nothing new is asked of it.
- <a name="play-reddit-video-links-in-sync"></a>**Play Reddit video links in Sync** ([read more](https://rashkash103.github.io/sync-up/patches/media/play-reddit-video-links-in-sync/)) — A video
  uploaded into a post's text or a comment is written as a `reddit.com/link/…/video/…` address,
  which Sync opened in a browser. It is played in Sync's own player instead, as any other Reddit
  video is.
- <a name="show-media-in-a-comment-where-it-sits"></a>**Show media in a comment where it sits** ([read more](https://rashkash103.github.io/sync-up/patches/media/show-media-in-a-comment-where-it-sits/)) — Sync draws a link in a comment inline only
  where the address ends in one of five extensions or names one of a handful of services;
  everything else becomes a chip naming where it goes. This widens that to everything Sync
  can draw, and draws the picture itself rather than a card beside the address. Sizes come
  from what Reddit sends alongside the comments, so a picture is in proportion the first
  time rather than standing as a card until it has been measured. A video is drawn as the
  frame it starts on with a play mark over it, since a player cannot live in a line of
  text; tapping it opens it and it plays. Anything that cannot be drawn — a picture whose
  size is not known yet, a video with no frame to take — is left exactly as Sync drew it,
  which is a card. Off by default, under *Comment options*.

  How large media is drawn is settled by three settings beside it. By default each picture
  is drawn at **its own size** — the pixels it actually has — so a low-resolution image is
  small rather than blown up to the width of the comment, and *Largest media size* caps how
  far one may grow. *Media size* can instead hold every picture to the same width or the
  same height, set by *Media width* and *Media height*. Whichever two do not apply to the
  size in use are faded, and they change as the size is chosen. Nothing is ever drawn wider
  than the comment it sits in, including on a tablet, where Sync works out how wide a comment
  is from the whole screen even when the comments have only one pane of it.

  A picture with a caption — written by Reddit as the link's words, such as `[3D map](…)` — has
  the caption written under it in smaller type. That includes the pictures Sync already draws
  in a post's text, where the caption was otherwise thrown away.
- <a name="show-videos-posted-in-comments"></a>**Show videos posted in comments** ([read more](https://rashkash103.github.io/sync-up/patches/media/show-videos-posted-in-comments/)) — Reddit writes a video posted in a comment as a link
  to a player page on its own site, which opens in a browser and is answered with a banned
  notice. The link is pointed at the video itself, so it is drawn beside the comment like
  any other media and plays in Sync's own player. Whether it is drawn is governed by Sync's
  own *Inline image previews* setting.
- <a name="play-a-youtube-video-where-syncs-player-cannot"></a>**Play a YouTube video where Sync's player cannot** ([read more](https://rashkash103.github.io/sync-up/patches/media/play-a-youtube-video-where-syncs-player-cannot/)) — Sync plays YouTube through the
  YouTube Android Player API, a client library that plays nothing itself: it binds to a
  service inside the official YouTube app, and Google retired the API and took the service
  out. So the player cannot start on a current device, and what Sync does about that differs
  by where the video is. In the sheet a link opens in, the frame is hidden and the video is
  silently absent. In the full screen player, the library's own offer to get or update the
  YouTube app appears — which cannot help — and Sync then turns its own YouTube link handling
  off for good and hands the link to a browser.

  Both of those are failure handlers, which is what makes this safe: it is reached only once
  the native player has declined, so anyone whose YouTube app still answers keeps the player
  they had. Where it is reached, YouTube's own embedded player is put up in the space the
  video was to occupy, which needs no YouTube app, no API key, and no service. The one thing
  deliberately not reproduced is Sync turning its link handling off, since that setting is how
  the reader asked for YouTube to open in the app in the first place.
- <a name="upload-pictures-to-reddit"></a>**Upload pictures to Reddit** ([read more](https://rashkash103.github.io/sync-up/patches/media/upload-pictures-to-reddit/)) — Sync uploads a picture to Imgur with a key shared by every
  copy of the app and long since spent, so attaching one fails and nothing can be posted without
  registering a key of your own. Reddit hosts pictures itself and the account is already signed
  in, so this uploads there instead: a lease from `api/media/asset.json`, the picture to the
  bucket it names, and the address it lands at.

  **Reddit holds an uploaded picture rather than publishing it.** The `i.redd.it` address a
  finished post carries answers 404 until something claims it, measured straight after an
  upload. So what makes this work is a correction to the request the app was going to send
  anyway, and there are two, one for each way a picture is used.

  A **picture post** is submitted as `kind=image` rather than `kind=link`, which tells Reddit to
  fetch the picture out of the bucket and publish it under the post. Reddit then answers not with
  the post but with a websocket to wait on while it processes the picture, so that is waited on,
  for up to thirty seconds, and the post it names is what Sync is handed. Where it fails or says
  nothing in time, Sync is told the post did not happen rather than handed one that is not there.

  A picture **in a comment or in a post's body** is sent as rich text, which is the only form
  Reddit takes one in: the body goes through Reddit's own markdown converter and the comment is
  sent as `richtext_json`. Reddit then answers a comment in a different shape from the one Sync
  reads, so it is put back into the shape Sync expects. A subreddit can switch media in comments
  off, and where one has, Sync is told so in those words rather than Reddit's.

  Where Reddit cannot be reached the app still tries Imgur exactly as before, so a reader who has
  set their own Imgur key loses nothing. See [Uploading pictures](#uploading-pictures).
- <a name="repair-a-gallery-reddit-says-has-failed"></a>**Repair a gallery Reddit says has failed** ([read more](https://rashkash103.github.io/sync-up/patches/media/repair-a-gallery-reddit-says-has-failed/)) — Reddit answers some galleries with nothing
  but `{"status":"failed"}` for every picture: no address, no size, no preview. Sync does not
  treat that as an error. It writes an empty address for the picture and carries on, so the
  gallery opens on a spinner that never stops, which is what a reader sees as a gallery that
  will not load. The pictures themselves are still served: every one of the six in the gallery
  this was written for answers at `i.redd.it/<media id>.jpeg`. This asks i.redd.it for each
  missing picture, trying the format that answered last first, and writes the entry Reddit
  should have sent.

  A gallery with nothing wrong is handed back untouched and asks nothing of the network, so
  nothing is slower for it. The looking is bounded, because it happens on the thread the reader
  is waiting behind: three seconds a request, ten for the whole gallery, and it gives up after
  two pictures turn out to be genuinely gone. Where no picture can be found, Sync is left with
  exactly what Reddit sent and shows whatever it would have shown. Credit for finding the cause
  goes to the [rif patches](https://github.com/MojiRS/revanced-rif-patches), where it was fixed
  first.

- <a name="keep-transparency-in-a-picture"></a>**Keep transparency in a picture** ([read more](https://rashkash103.github.io/sync-up/patches/media/keep-transparency-in-a-picture/)) — The zooming view Sync opens a picture in decodes in a
  format with no alpha channel unless something says otherwise, so everything transparent
  arrived opaque, showing whatever the file was saved over (white, for most). The format to
  decode in is answered the library's own way, which every one of its decoders reads, and the
  color each tile is filled with before the picture is drawn over it is the background behind
  the viewer rather than opaque white. On, under *Images > Deepzoom*.
- <a name="back-a-see-through-picture-with-gray"></a>**Back a see-through picture with gray** ([read more](https://rashkash103.github.io/sync-up/patches/media/back-a-see-through-picture-with-gray/)) — A picture whose ink is dark and whose background is
  transparent is composited onto the viewer's black backdrop and disappears — not faintly, but
  exactly, since black over black is black. A gallery was reported whose second and third pictures
  measure an ink luminance of 0.0 out of 255 with 98% of each fully clear: line drawings that open
  as an empty screen. Such a picture is given a gray sheet to sit on, the size of the picture
  itself, so the rest of the screen stays black and it reads as a drawing on paper rather than as
  the app changing color; it pans and zooms with the picture. The gray is the one the album
  overview already draws each picture on, so the viewer and the overview agree.

  Only a picture that cannot be seen as it is gets the sheet. Rather than guess what the picture
  shows, which is where this sort of guess goes wrong, it reads the one number that settles it:
  how bright the ink is. A picture with no transparency, which is every photograph, is never looked at; one that
  is merely soft-edged is left alone; and ink bright enough to read against black is left alone
  too. The colored drawing in that same gallery keeps its black backdrop.
- <a name="label-ai-pictures"></a>**Label AI pictures** ([read more](https://rashkash103.github.io/sync-up/patches/media/label-ai-pictures/)) — Checks each picture opened in the viewer
  for the faint, fixed pattern Google's and OpenAI's image tools (Gemini, Nano Banana, Imagen,
  ChatGPT, and GPT Image) leave in what they make, and shows *Likely AI Generated*, with the
  sparkle apps use for AI, over a picture that carries it. Tapping the label says what it means. The check runs on the phone, on the file
  the viewer has already fetched, and nothing is uploaded. It is a Java port of the quick check of
  [Rinne414's SynthID-detector](https://github.com/Rinne414/SynthID-detector), and gives the same
  strengths as that program to two decimal places.

  Only a match is shown. A picture without the label is not shown to be real: Midjourney, Stable
  Diffusion, Flux, and other tools leave no such pattern, and a screenshot or a crop usually loses
  it. Measured on Reddit's own files: 53 of r/aiArt's 100 top pictures of a month were labeled,
  and 1 of 100 photos from photography subreddits, a square picture posted as news at exactly the
  size ChatGPT makes them.

  *Settings > Media > AI pictures* chooses when the phone checks: *Every picture I open* (the
  default), *Only when I ask*, or *Never*. The picture's ⋮ panel always has a row saying where it
  stands and offering the next step: *Check if AI generated*, then, where nothing was found,
  *Look harder*, which searches for the pattern at thousands of sizes, finding it in screenshots
  and resized or cropped pictures. That takes a minute or more on a phone, so it only runs when
  asked, with its progress shown. Only the picture on the screen is checked, one at a time: an
  album's other pages wait until they are swiped to, and a check still running when something
  else is opened is given up on. To save battery, a picture is checked by itself only once it has
  been on the screen for a second, and only as a whole; asked for, pieces of it are checked too.
  The first time a picture would be checked by itself, a
  built-in test picture is timed once, and a phone that takes longer than five seconds
  over it is put to *Only when I ask*. With Battery Saver on, nothing is checked until asked.

  It can also ask an online service on your own account: OpenAI's content provenance check
  (an API key), which finds OpenAI's SynthID watermark and content credentials, or Google
  Cloud's Verify AI (a service account's JSON key, and a project Google has allowed onto it),
  which rates how likely a picture is to be AI. *When to check online* is *Only when I ask* by
  default, from a second row in the panel; choosing *Every picture I open* warns that every
  picture is uploaded, using your quota and possibly costing money. The keys are kept out of
  backups like every other key here.

- <a name="colorful-viewer-backgrounds-everywhere"></a>**Colorful viewer backgrounds
  everywhere** ([read more](https://rashkash103.github.io/sync-up/patches/media/colorful-viewer-backgrounds-everywhere/)) — Sync's *Use colorful backgrounds* (Settings, Media) draws the viewer behind a
  picture in a color from it, but Sync only knew the color when the picture was opened from its
  post: opened from the feed, the same picture was drawn on black. Where Sync has no color, the
  picture on the screen is sampled instead, so both ways agree. With the setting off, the viewer
  stays black either way.
- <a name="load-full-size-imgbb-pictures"></a>**Load full-size ImgBB pictures** ([read more](https://rashkash103.github.io/sync-up/patches/media/load-full-size-imgbb-pictures/)) — ImgBB answers a
  picture's own address with a 176 pixel thumbnail unless the request says it came from ImgBB's
  site, so a post linking straight to a picture there opened blurry in the viewer, while Reddit's
  preview of it in the feed was sharp. Requests to ImgBB's pictures now say they came from its
  site, and the full picture loads. A picture already opened is kept by the app as it was loaded,
  so one seen blurry before stays blurry until the app's image cache is cleared.
- <a name="unblock-imgur"></a>**Unblock Imgur** ([read more](https://rashkash103.github.io/sync-up/patches/media/unblock-imgur/)) — Three routes, tried in order, each able to
  answer a different amount. Whichever answers first is used, and where none of them does the
  request is made to Imgur anyway, so a failure here leaves the app no worse off than without
  it, and leaves *Automatically undelete Imgur media* still able to find a picture that is
  genuinely gone rather than merely refused. *What answered last* on the Imgur screen says which
  route is actually carrying the pictures, which three routes and a fallback otherwise make
  unknowable.

  Imgur refuses whole regions, the United Kingdom among them, and answers a picture with a
  notice saying so. Nothing in Sync can be told to do anything about it, and it affects every
  picture in every feed, so there is nothing to work around by hand either. This reaches the same
  content another way, for Imgur only. Everything else in the app goes out exactly as it did.

  It is all under *Settings > Redirects*, and the switch for Imgur is **off** until it is asked
  for: this is of no use where Imgur is answering, and sending pictures through a third party is a
  decision rather than a default.


  - **The DuckDuckGo proxy** is on by default and needs nothing set up: it fetches one picture
    through the proxy DuckDuckGo already runs for its own image search, so there is no third
    party to choose and nothing to trust beyond DuckDuckGo. Pictures and animated GIFs come
    back exactly as Imgur serves them. It serves a picture and nothing else, though: asked for
    a video or for an album page it answers 400 with a small SVG apology, which an image
    decoder would draw as a broken picture, so it is only ever offered a picture, and
    **videos and albums need Rimgo or a proxy**. That is a limit of the proxy rather than of
    this patch, and the *DuckDuckGo proxy* screen says so.
  - **Rimgo** is a front end for Imgur that other people run, and serves pictures, videos, and
    albums alike. It is opt-in, and so is each instance: the published list is the one
    LibRedirect's own extension uses, fetched when the screen is first opened, and an instance
    is asked nothing until it has been ticked. One of your own can be typed in and sits
    alongside them. *Instances* ticks them and shows what each was last found to be, in green
    or red, since being on the list says very little about working: of the twenty-three published
    instances only nine actually served a picture when this was written. The instance that last
    worked is used again without being asked twice; one that fails is rested for five minutes so
    an outage costs one wait rather than one per picture, and a request that one instance
    refuses is tried against the next. With Rimgo on, **albums, galleries, videos, and GIFs**
    open in a refusing region too, which no other route manages: an album's contents are read
    from the instance's own page for it, and a video is asked for as the video rather than as
    the page Imgur wraps it in. Serving pictures and serving albums are two different
    abilities: some instances answer every album with a 403 while serving every picture
    perfectly — so an album is asked of each chosen instance in turn, and an instance that
    cannot do albums is left out of the asking for five minutes rather than being dropped.
    An instance put behind mTLS is supported as well: long-press one to attach a client
    certificate, either chosen from a file or pasted in. **A certificate belongs to the
    one instance it is attached to** and is never offered to any other. A server decides when
    to ask for a client certificate and the certificate names whoever holds it, so one kept for
    Rimgo in general would be handed over by whichever instance asked, including one asking in
    order to find out who is reading.
  - **A proxy** of your own carries the request itself, so it can answer anything Imgur serves,
    its API included, and with one set, the requests made to find out what an album holds go
    through it too, not only the pictures themselves. HTTP or SOCKS, with a username and
    password if it wants them, and a client certificate where it asks for one. *Try the proxy*
    asks Imgur for a picture through it and says what happened.

  A certificate, for the proxy or for an instance, is either **chosen from a file** or pasted
  in, as a PKCS#12 in base64 or as PEM blocks. Choosing one uses the system's own document
  picker, which needs no storage permission: it hands back the one file that was chosen and
  nothing else, which is as much as Sync can read, since it asks for no storage permission at
  all.

  **Sharing and copying can hand out the route's address instead of Imgur's**, so that what
  you send works for whoever you send it to. Each route that has an address of its own has a
  switch for it, both off until asked for, and each only speaks for what it can really serve:
  with the DuckDuckGo proxy alone a picture goes out as the proxy's address while an album
  goes out as Imgur's, since handing somebody a proxy address for an album would hand them a
  broken picture. The proxy route has no switch here and cannot have one, since it carries the
  request rather than changing the address. Only a piece of text that is *nothing but* an
  Imgur address is ever changed: a comment, a title, or a sentence that mentions a link is
  passed on exactly as it was.

  **Nothing that identifies you is written into a backup.** The certificates, the proxy's
  address, and what it is logged into with live in a file of their own that Sync's Backup has
  never heard of. That is deliberate, because a backup is handed to whoever is helping and copied
  between devices, and it means a restored copy comes back set up to use a certificate it does
  not have. So a mark that there *was* one travels, and nothing else: the front page of the
  settings then says which instance is missing its certificate, and tapping that takes you
  straight to the dialog that attaches it. An alert can be dismissed just once or for good, and
  anything dismissed for good is listed under *Dismissed alerts* on the same screen and can be
  brought back.

  **Where an album still cannot be opened.** Imgur's album page, the embed of it, and Imgur's
  own API are refused together in a refused region, and an album's contents cannot be worked
  out from its id, so with the DuckDuckGo proxy alone there is nothing to read them from, and
  Sync falls back to opening the link in a browser. In order, this tries Imgur's page, the
  embed, Imgur's API (which is worth one request, since not every region's block covers it),
  each chosen Rimgo instance, and finally the Wayback Machine, which only holds the albums
  somebody happened to capture.

  The proxy's address, what it is logged into with, and the certificate are kept in a file of
  their own rather than in Sync's settings, so that Sync's Backup cannot write them out, the
  same as the client credentials and the account PIN. The instance list and the switches are
  ordinary settings and travel in a backup as everything else does.

  Only Imgur is affected, and only the hosts that are actually refused: Stack Overflow's images
  live on a name ending in Imgur's and are left alone.

  Pictures already fetched are thrown away when a route is turned on or off, since the app
  looks in its own store before it asks for anything and would otherwise go on showing the
  refusal it kept the first time. That is why a feed could show blocked thumbnails while
  opening the same post worked.
- <a name="choose-pictures-with-the-photo-picker"></a>**Choose pictures with the photo picker** ([read more](https://rashkash103.github.io/sync-up/patches/media/choose-pictures-with-the-photo-picker/)) —
  Choosing a picture for a picture post, or to upload into a post or comment, opens Android's
  photo picker instead of the file browser: recent photos and albums, cloud photos included, with
  no access to storage asked for. It is Android's own from Android 13, reaches back to Android 11
  through a system update, and is offered on older phones by Google Play services. Where there
  is none, the file browser opens as before. A picture post is still limited to PNG and JPEG, as
  Sync limited it. From Android 15 the picker is drawn in Sync's accent color, and from Android
  17 its grid is of tall pictures, which shows more of a phone's photos, since most are tall.
- <a name="show-downloads-as-a-live-update"></a>**Show downloads as a Live Update** ([read more](https://rashkash103.github.io/sync-up/patches/media/show-downloads-as-a-live-update/)) — On Android
  16 and later, saving a picture, a video, or an album shows its progress as a Live Update: at
  the top of the notifications, on the lock screen, and as a chip in the status bar. An album's
  bar is split into one piece a picture and its chip reads *3/7*; a video's progress is not known
  to Sync, so its bar moves without filling. From Android 17 the bar is colored as information,
  Android's blue for something neutral under way. A Live Update cannot be swiped away, which is how Sync canceled a download,
  so it carries a **Cancel** button instead. It goes away when the download finishes, fails, or
  is canceled. Android can turn Live Updates off per app, in which case the notification is
  shown as before.
- <a name="fix-deleting-a-download"></a>**Fix deleting a download** ([read more](https://rashkash103.github.io/sync-up/patches/media/fix-deleting-a-download/)) — The **Delete** button on a
  finished download said *Deleted!* and left the file where it was, because Sync asked to delete
  it in a way the address it had did not allow, and never checked the answer. It now deletes the
  file from the folder it was saved to, and says *Could not delete the file* when that fails,
  leaving the notification in place.
- <a name="drag-pictures-into-other-apps"></a>**Drag pictures into other apps** ([read more](https://rashkash103.github.io/sync-up/patches/media/drag-pictures-into-other-apps/)) — In the picture
  viewer, long-press a picture and then move your finger to pick it up and drop it into another
  app, such as a message being written in an app open beside Sync in split screen or on the
  other half of a foldable. A long press without moving still shows or hides the viewer's
  controls, as it always did. Still pictures only; a GIF or a video cannot be dragged. The app
  you drop into decides what it accepts: a message being written takes a picture, while the
  Files app takes only files from storage.
- <a name="picture-in-picture-for-videos"></a>**Picture-in-picture for videos** ([read more](https://rashkash103.github.io/sync-up/patches/media/picture-in-picture-for-videos/)) — Adds **Keep
  videos playing in a small window** under Settings > Media, in a category of its own, **off**
  until you turn it on. With it on, leaving the viewer while a video plays, by going home or
  switching apps, keeps the video playing in a small window over everything else, shaped to the
  video. The window has Android's own controls: a play and pause button, a button to bring the
  viewer back full screen, and one to close it, which closes the viewer too. Android 8 and later.
  The viewer now handles turning the screen and opening a foldable itself, which it has to for the
  window to work, so a zoomed picture is fitted to the screen again afterwards, as before.

- <a name="slide-through-a-gallery-while-peeking"></a>**Slide through a gallery while peeking** ([read more](https://rashkash103.github.io/sync-up/patches/media/slide-through-a-gallery-while-peeking/)) — Holding a
  Reddit gallery to peek at it shows its first picture, as Sync always has; sliding the held
  finger right then steps through the rest, and left goes back, with a small label over the top
  of the picture saying which one is showing. Where the finger has no room to the right, as with
  the icon at the right of a row, the slide is down instead (or up, where there is more room
  above), and the label's arrow says so. The gallery is asked of Reddit as the peek opens. On by
  default, under *Settings → Media → Peeking at a gallery*. It needs Sync's own *Peek media*,
  since without it there is no peek to slide through.

- <a name="media-badges"></a>**Media badges** ([read more](https://rashkash103.github.io/sync-up/patches/media/media-badges/)) — Sync marks a video, a GIF, an album, or an NSFW
  post with a round badge in the middle of its picture, which covers what the picture shows.
  *Settings > Media > Media badges* can move it into the bottom right corner, **in words**
  (*Reddit ▶*, *GIF*, *Album*, *NSFW*) or **as icons** where an icon says it plainly (a play
  mark for a video, stacked pictures for an album), raised above the link's address where a post
  shows one. A video's badge carries how long it runs (*Reddit 0:12 ▶*) where Reddit says, and a
  gallery's how many pictures it holds (*Album · 5*), counted from the feed as it loads; *Show how long and how many* turns that off. NSFW is
  red, and NSFW and spoilers are always words. *In the middle, as Sync draws
  them* is the default. A preview hidden for being a spoiler (see *Hidden previews*) is badged as
  a spoiler in every style.

- <a name="say-why-media-is-missing"></a>**Say why media is missing** ([read more](https://rashkash103.github.io/sync-up/patches/media/say-why-media-is-missing/)) — Where a picture, GIF, or
  video will not load, Sync says something general, such as *Error connecting to Redgifs*,
  *Could not load video*, or *Glide failed to grab this image*. This asks the service once why,
  and says it instead: *Deleted from RedGifs*, *Gfycat shut down, and RedGifs doesn't have this
  one*, *Deleted from Reddit*, *Removed from Reddit* (a video whose media Reddit pulled),
  *Deleted from Imgur* (with *and no archive kept a copy* where *Automatically undelete Imgur
  media* looked), and Streamable's own reason, such as a copyright claim. It covers the viewer
  and the peek. Nothing is asked unless something has already failed, and a failure of the
  connection itself keeps Sync's words. A deleted Imgur picture still shows Imgur's own
  placeholder, which already says so, and albums are not covered yet.

- <a name="scrub-through-gifs"></a>**Scrub through GIFs** ([read more](https://rashkash103.github.io/sync-up/patches/media/scrub-through-gifs/)) — A GIF Reddit hosts, such as one
  linked in a comment, opened in Sync's GIF decoder, which has no position bar. Reddit keeps an
  MP4 of every such GIF and sends its address beside the comment, so the viewer plays that
  instead, with the position bar, pausing, and the rest of the video controls. A GIF Reddit
  sent no MP4 for opens as before.

#### Archives

- <a name="automatically-undelete-reddit-content"></a>**Automatically undelete Reddit content** ([read more](https://rashkash103.github.io/sync-up/patches/archives/automatically-undelete-reddit-content/)) — Restores the text of removed posts and
  comments from Project Arctic Shift, and the name of an author whose account has since
  been deleted. A note under the author says why the content was taken down. Only text is
  recoverable, only where the archive holds it, and media in a removed post stays gone. The
  comments never wait long for the archive: if it hasn't answered within a moment, they're shown
  as Reddit sent them, and the restored text replaces each removed comment where it sits once the
  answer arrives. Comments loaded by scrolling further down never wait for it at all.
  - This is what stands in for Sync Ultra's *Restore comment* button, which asked a service that
    now refuses it and so stays hidden. Nothing has to be tapped: every removed post and comment
    in a thread is restored as it opens, where the archive holds it. It is on by default and has
    no switch in Sync's settings; leave the patch out to turn it off.
- <a name="automatically-undelete-imgur-media"></a>**Automatically undelete Imgur media** ([read more](https://rashkash103.github.io/sync-up/patches/archives/automatically-undelete-imgur-media/)) — Imgur removed a large amount of older content.
  Images and videos that no longer exist are loaded from the Wayback Machine, including the
  still shown for a video in a feed. Only what the archive happens to hold is recoverable.
- <a name="recover-post-thumbnails-from-the-archive"></a>**Recover post thumbnails from the archive** ([read more](https://rashkash103.github.io/sync-up/patches/archives/recover-post-thumbnails-from-the-archive/)) — Reddit purges the preview it generated for
  older posts, leaving a blank tile even where opening the post still works. The linked
  image is fetched from the Wayback Machine, and only once the preview has actually failed.
- <a name="show-a-hidden-profile-from-the-archive"></a>**Show a hidden profile from the archive** ([read more](https://rashkash103.github.io/sync-up/patches/archives/show-a-hidden-profile-from-the-archive/)) — An account can hide its own posts and
  comments from its profile, which Sync shows as a user with nothing to their name. Project
  Arctic Shift still serves what it recorded while those posts were public. Only a profile
  that comes back empty is filled in, and only its posts, comments, and overview tabs. When
  the archive is busy a page is asked for again, and a page it still will not give shows
  Sync's own *Retry* rather than ending the profile there.
- <a name="show-posts-hidden-from-a-profile"></a>**Show posts hidden from a profile** ([read more](https://rashkash103.github.io/sync-up/patches/archives/show-posts-hidden-from-a-profile/)) — Reddit lets an author keep a post off their own
  profile while leaving it readable at its link, so a profile can be missing its most recent
  entry with nothing to say so. A *Show hidden posts* chip on the profile fills those back in
  from Project Arctic Shift, and each one is marked *hidden* on the line under its author.
  Nothing is asked of the archive until the chip is tapped, so a profile with nothing hidden
  costs it nothing. Only a listing sorted by New can be filled in, because the archive can
  only be read newest first and Reddit's Top is ranked over the whole profile; on any other
  sort the listing is left exactly as Reddit sent it and the chip says so. Where Reddit will
  not list a profile at all, so that everything shown came out of the archive, choosing Top or
  Hot is declined and says why rather than emptying the screen.
- <a name="read-instagram-posts-in-sync"></a>**Read Instagram posts in Sync** ([read more](https://rashkash103.github.io/sync-up/patches/media/instagram-and-x/read-instagram-posts-in-sync/)) — Opens an Instagram post as a thread, with its
  caption, its picture, and its comments, read from a
  [Kittygram](https://codeberg.org/irelephant/kittygram) instance you host yourself. The
  author's handle stands in for the subreddit, and tapping it shows their other posts. It is
  set up under Settings → Link handling, where *Instagram posts (Experimental)* sits among Sync's own switches
  for which links it opens itself, and *Instagram mirror (Experimental)* below it takes the address of your
  instance along with a username and password or a client certificate where it asks for one.
  *Try it* asks the instance whether it is there and says what came back. Nothing is fetched
  until an address is set, and nothing is ever asked of Instagram or Meta directly, since
  pictures come through your own instance. A mirrored post cannot be voted on or replied to, so
  sharing or copying one hands out Instagram's own address rather than anything naming your
  server.
  The address, the password, and the certificate are kept in a file of their own that Sync's
  Backup cannot write out, so a restored copy says at the top of the settings which of them has
  to be given again.
  **Your instance needs `ALLOW_JSON=true`.** It is off by default, and without it the instance
  serves its website but answers nothing this can read, so *Try it* is the thing to run before
  anything else.
  There are public Kittygram instances and this deliberately does not offer
  them: a public one sees every post you open, which is most of what a front end exists to
  avoid.
- <a name="read-x-posts-in-sync"></a>**Read X posts in Sync** ([read more](https://rashkash103.github.io/sync-up/patches/media/instagram-and-x/read-x-posts-in-sync/)) — Opens an X post as a thread, with its
  words, its pictures or its video, and the replies under it, read from a
  [Shitter](https://codeberg.org/shitter/shitter) instance you host yourself. The author's
  handle stands in for the subreddit. A post has no title on X, so its first paragraph stands
  as one and the rest is the body, which means nothing is ever said twice; the mentions,
  hashtags, and addresses in it stay tappable and point at X rather than at your server. A post
  the author carried on into a thread of their own is read as their answers to it, the
  conversations underneath it keep the shape X gave them rather than being flattened, and a post
  that quotes another shows what it quoted. Several pictures open as a gallery, a gif or a
  picture in a reply is drawn where it stands rather than as a card naming your server, a poll
  is drawn with its options and their shares the same way a Reddit poll is, and the likes are
  counted with a heart rather than Reddit's arrows. A post the account has pinned to the top of
  its page is badged on the feed the same way a pinned Reddit post is, and tapping an account
  named in a post opens that account's own mirrored feed rather than leaving for a browser.
  It is set up under Settings → Link handling, where *X posts (Experimental)* sits among Sync's own switches
  for which links it opens itself, and *X mirror (Experimental)* below it takes the address of your instance
  along with a username and password or a client certificate where it asks for one. *Try it*
  asks the instance whether it is there and says what came back.
  **An instance needs a real X account.** Shitter is a Nitter fork and X removed guest access
  in 2024, so an instance can only read posts while signed in to one; X has been known to ban
  accounts used this way, so do not use one you care about. Nothing is fetched until an address
  is set, and nothing is ever asked of X directly, since pictures and video come through your
  own instance. A mirrored post cannot be voted on or replied to, so sharing or copying one
  hands out the post's own address on X rather than anything naming your server. The address,
  the password, and the certificate are kept in a file of their own that Sync's Backup cannot
  write out, so a restored copy says at the top of the settings which of them has to be given
  again. Where X refuses a post because its account is suspended or has been deleted, the
  instance says which and so does this, rather than claiming nothing was there.
- <a name="add-archive-links-to-menus"></a>**Add archive links to menus** ([read more](https://rashkash103.github.io/sync-up/patches/archives/add-archive-links-to-menus/)) — Adds Wayback Machine and archive.today options to the
  menu behind a post's overflow button and to the one behind a link, next to *Open in
  browser*, for reading a page since taken down or put behind a paywall. Nothing is
  requested until one is tapped.

#### Feed

- <a name="views-per-feed"></a>**Views per feed** ([read more](https://rashkash103.github.io/sync-up/patches/feed/views-per-feed/)) — Sync lets a feed have a view of its own
  (List, Compact, Smaller cards, Small cards, Cards, or Slides) beside the default, but its
  *Change view* sheet knew nothing of it: it showed the default as chosen even on a feed with a
  view of its own, and a pick there changed the default for every other feed. And *Customize
  view* only ever opened the default view's settings, so changing another view's meant making it
  the default first. Here:
  - **Change view** is about the feed it is opened on. On a feed with a view of its own, it says
    *View for r/all*, shows that view as chosen, and a pick changes that feed alone. On any other
    feed it changes the default, as before.
  - **Customize view** opens on the view the feed is drawn in, and its page begins with which
    view's settings it is showing, the default view, the feed's own view (or the default), and
    every feed with a view of its own, each of which can be changed or reset from the list.
  - **The View type chips** on that page show any view's settings without making it the default.
  - Every change applies at once, to the feed underneath as well, with no restart.
- <a name="fix-the-flair-list"></a>**Fix the flair list** ([read more](https://rashkash103.github.io/sync-up/patches/feed/fix-the-flair-list/)) — The list the *Flairs* chip above a
  feed opens. Reddit writes a flair made of emoji and words as codes, `:cat3: CATS :cat1:`, and
  Sync drew the codes, still escaped (`Family &amp; Friends`). Each emoji is drawn as its picture
  now, whether the list is a sheet or a dropdown, and the words read as written. Where Reddit
  refuses the list, as it does wherever readers cannot pick their own post flair, the flairs are
  gathered from the subreddit's hot and new posts instead; where those carry none either, the
  list says the subreddit's posts carry no flairs, rather than that loading failed. Tapping a
  flair still searches the subreddit by it, as before.
- <a name="keep-the-feeds-header-when-the-screen-changes"></a>**Keep the feed's header when the screen changes** ([read more](https://rashkash103.github.io/sync-up/patches/feed/keep-the-feeds-header-when-the-screen-changes/)) — Sync saves whether
  the feed's header was collapsed and puts it back when the screen is rebuilt, as on a fold or a
  rotation, but it hands the state to the header before the rebuilt header has been laid out,
  when the part that takes it does not exist yet. The restore failed every time, Sync caught the
  error, and the header came back open. This waits for the header's first layout and restores
  it then. It is Sync's own, measured on a build carrying nothing but *Spoof client*.
- <a name="keep-your-place-in-a-feed"></a>**Keep your place in a feed** ([read more](https://rashkash103.github.io/sync-up/patches/feed/keep-your-place-in-a-feed/)) — Sync writes down where a feed was as a row number and
  nothing else, which stops meaning the same post the moment the list it counts into changes.
  It does change: the app throws a cached post away two days after it was written, from inside
  the very insert that loads the next page, so somebody who has been working down one feed for
  a couple of days has rows quietly removed from above their place. The saved number then
  counts to a different post, or past the end of the list, where the layout manager finds the
  row is no longer there, gives up on it, and lays out from the top. The *Restore position*
  offer does not come with it, because that offer is only ever built by the deliberate jump to
  the top and nothing deliberate has happened. This remembers the posts themselves instead:
  the handful at the top of the screen are noted by the identifier the feed's own list already
  answers with, and when a new list arrives the same post is found in it and the feed moved
  back to it, at the pixel offset it had. Where that post has itself been swept away nothing is
  done and the app behaves exactly as it did before. The note travels in the same saved state
  the app already keeps, so it survives the screen being rebuilt behind a post (which is when
  this goes wrong) and being rebuilt from scratch after the app is dropped from memory. On.
- <a name="stack-a-link-posts-picture-over-its-title-in-columns"></a>**Stack a link post's picture over its title in columns** ([read more](https://rashkash103.github.io/sync-up/patches/feed/stack-a-link-posts-picture-over-its-title-in-columns/)) —
  A link post's card in *Cards* view puts its picture in an 80dp square against the right edge
  and gives the title whatever width is left. At one column that
  reads well. At two the card is about half the screen, the picture and its margins take a
  hundred density pixels of it, and the title comes out a word or two to a line — a long thin
  column of text. This stacks the two instead wherever the feed is drawn in more than one column,
  the way an image post's card already does: the picture goes across the top and the words have
  the whole width underneath. One column is left exactly as it was, and the size the picture is
  fetched at is raised to match, so a thumbnail meant for an 80dp square is not blown up across a
  card. The navigation rail's tablet mode is covered by the same rule, and the height follows
  whatever width the column turns out to have, so a rotation or a fold settles it again.
- <a name="show-a-subreddits-banner-on-its-feed"></a>**Show a subreddit's banner on its feed** ([read more](https://rashkash103.github.io/sync-up/patches/feed/show-a-subreddits-banner-on-its-feed/)) — Sync shows a subreddit's banner only on its
  About page. This draws it in a strip above the posts, which scrolls away with them and opens
  as a picture when tapped. It is drawn only while the posts are what the screen is showing, so
  moving to the inbox or anywhere else takes it with them. What a subreddit's banner is comes from Reddit's own answer about it
  as that goes past on the wire, so nothing extra is asked for where Sync has already asked; a
  feed opened without that having happened is asked about directly, once, borrowing the
  credentials off a request of Sync's own. A subreddit with no banner gets no strip, and neither
  does a front page or a multireddit, which have none of their own. A banner that cannot be
  fetched or drawn leaves the feed exactly as it was. On, under *Posts > View tweaks*.
- <a name="show-the-feed-while-a-post-is-swiped-away"></a>**Show the feed while a post is swiped away** ([read more](https://rashkash103.github.io/sync-up/patches/feed/show-the-feed-while-a-post-is-swiped-away/)) — Dragging a post aside is meant to carry the
  feed in behind it. For the screen underneath to go on being drawn, the post has to tell the
  system it is translucent, and Sync asks for that through `Activity.convertToTranslucent`, which
  has never been part of the SDK. As the platform tightened up on non-SDK interfaces the call
  stopped landing, so nothing was drawn underneath and the uncovered half of the screen was
  simply black. Nothing in the app changed; the ground under it did. There is now a supported way
  to ask the same thing, `Activity.setTranslucent`, public since Android 11, and that is used
  where it exists. On anything older nothing is claimed and Sync asks the way it always did,
  which is where it still worked.

  A subreddit held in the search panel opens in a window of its own, and being see-through
  there is right only while the feed is what lies beneath it. So it is see-through from the
  moment it is opened over the feed until the app leaves the screen, and opaque from then on:
  once you have been home or to another app, whatever is beneath it may be the home screen,
  which is what used to show through. Rotating or unfolding the phone, or opening another
  screen of Sync's over it, does not count as leaving.

  Each change between see-through and opaque is a window animation of its own, so they are kept
  out of the way of the animations that open and close screens. A screen is made see-through only
  once it has finished sliding in, and is no longer made opaque just before it opens another
  screen or closes. Otherwise a post could arrive half-transparent over a feed sliding away, or
  the main feed could slide across a subreddit as a picture opened, every so often.
- <a name="filter-comments"></a>**Filter comments** ([read more](https://rashkash103.github.io/sync-up/patches/feed/filter-comments/)) — Sync filters posts and can block a user,
  but has nothing for comments short of blocking somebody. Settings > Filters gains *Comment
  filters*: comment keyword filters and comment user filters, kept in lists of the same kind as
  Sync's own, and a low and a high score limit, both off until set, each offering a few
  numbers and *Another number…* for one of your own. A filtered comment is drawn as Sync
  draws one its own user filter caught, the author with *[filtered]* under it, or can be left out
  of the thread with its replies. Your own comments are never filtered.

  A keyword, for comments and for Sync's own post keyword filter alike, may start with `regex:`
  to be read as a regular expression, or with `r/name:` to apply in that subreddit alone. Both
  ignore case, as Sync's keywords do, and the lists travel in a backup. *How comment filters
  work*, at the top of the category, opens a help page with examples of each.

- <a name="show-mature-content"></a>**Show mature content** ([read more](https://rashkash103.github.io/sync-up/patches/feed/show-mature-content/)) — Reddit hides NSFW posts from
  apps like Sync unless the account moderates a community: an NSFW subreddit comes back holding
  one post, telling the reader to go to Reddit's own app. This makes the account a private
  community named after it, seen only by it, and turns its mature content setting on, all in one
  tap, with each step said as it happens and Reddit's refusals (a name taken, too many attempts,
  an account too new) said plainly. It is offered under *Settings > Filters > Show mature
  content*, in Sync's setup, and when a subreddit comes back hidden, where Reddit's stand-in post
  is also reworded to say what is going on. An account that already moderates something is not
  given a second community.

#### Interface

- <a name="stop-comments-ghosting-as-a-thread-folds"></a>**Stop comments ghosting as a thread folds** ([read more](https://rashkash103.github.io/sync-up/patches/interface/stop-comments-ghosting-as-a-thread-folds/)) — Collapsing or expanding a comment draws the
  thread twice over for a moment. Folds the comments away into the space they occupy instead,
  so nothing is drawn over anything.

  Sync animates a collapse in three parts (the comments that go, the comments that stay and
  slide up to fill the gap, and the comments arriving at the bottom) and starts all three in
  the same instant. The second part is right: each comment is placed where it came from and
  slid to where it belongs. The first is not. The comments being folded away are left standing
  at their full height and merely faded, so every comment below slides straight through them:
  two copies of the thread drawn over one another, text across text, for about a fifth of a
  second. Expanding is the same mistake in reverse, which is why a comment appears sliced
  through the middle of a line with the next one hard against it.

  This folds them properly. The block being hidden is packed together and trimmed to the share
  of itself still showing, and its lower edge is pinned to the comment below it, so it shrinks
  into exactly the space being made for it, on every frame, in both directions. Unfolding, it
  grows downwards out of the comment above and takes only the room there is, so it never reaches
  up over the body being revealed; and where the comments being folded run off the bottom of the
  screen, with nothing below them to meet, they collect toward the comment that was tapped.

  Which comment the fold has to meet is worked out from how far the comments below it are
  traveling, rather than from where the list has put anything: a thread being folded away is
  laid out wherever the list likes, and the comment that was tapped moves too when *Collapse
  parent comment* is on. Reading positions instead picked that comment, and the children were
  drawn off the top of the screen the instant it was touched. Each end of the fold is read from
  whichever of the two layouts is reliable for it (where a disappearing comment was last drawn,
  and where an arriving one is going), so a collapse starts exactly where it stood and an unfold
  ends exactly where it belongs, without the divider's worth of space that used to be left over
  and snapped away at the end.

  The comments arriving at the bottom of a collapse, and the ones being pushed off the bottom of
  an unfold, are sent the same distance as the rest. Sync gives those the height of the block
  alone, where everything below a fold travels the block and the tapped comment's body together,
  so they were drawn out of step with the comments beside them for the whole fold: two comments
  over one another in the middle of the screen, on any thread where *Collapse parent comment* is
  on and the comment has a body worth hiding.

  Unfolding with *Collapse parent comment* turned on, the comment's own body is let out at the
  pace the comments below are making room for it. Sync puts it back in a single frame, which for
  a body that is a picture or a gif meant it was drawn whole from the start with the comment
  below drawn across the middle of it, so the picture appeared to sit behind its neighbor for as
  long as the fold lasted.

  With *Collapse parent comment* turned on, the tapped comment's own body goes in a single
  frame, so there is briefly more room than there are comments to fill it. The fold takes that
  up as it goes rather than moving the rest of the thread in one jump: the children keep their
  lower edge against the comments rising to meet them and arrive at the folded comment as the
  fold ends. It stays as quick as it was. Nothing else changes: the feed's own animation is
  untouched, and turning off Sync's *Animate comment collapse* still removes the animation
  entirely.

- <a name="name-the-comment-sort-a-thread-is-in"></a>**Name the comment sort a thread is in** ([read more](https://rashkash103.github.io/sync-up/patches/interface/name-the-comment-sort-a-thread-is-in/)) — With your
  comment sort on *Suggested*, a thread is read in the sort its post suggests, which Reddit sets
  from the subreddit's own suggestion where the post has none of its own. Sync sorts it that way
  and then says something else: the toolbar showed Reddit's raw value, `new` or `confidence`, and
  *Top* where nothing was suggested, which is a sort Reddit never applies by default. The sort
  sheet put *(suggested)* on whichever sort was selected rather than on the one suggested, so
  picking Best on a post suggesting New read *Best (suggested)*, and a post suggesting Best had
  nothing selected at all. The toolbar now names the sort the comments are actually in, always
  capitalized, the sheet selects it, and *(Suggested)* sits on the sort the post suggests, written
  as the setting it stands for is. Which sort is asked
  for is not changed.
- <a name="sign-in-again-without-a-duplicate-account"></a>**Sign in again without a duplicate account** ([read more](https://rashkash103.github.io/sync-up/patches/interface/sign-in-again-without-a-duplicate-account/)) — Signing in to an account Sync already has
  replaces it instead of adding a second copy.

  Sync's account table has no constraint on the name and the login flow only ever *inserts*, so
  signing in again leaves two identical rows. Both show up in the account switcher, and one of
  them holds credentials the newer sign-in superseded. Pick the wrong one later and you are
  quietly back on the old ones.

  That matters because signing in again is the **only** way to change what an account is
  permitted to do: permissions are fixed when the account is authorized and never afterwards. So
  this is also what makes *Add account*, used on an account you are already signed in to, a
  working way to re-authorize, without removing the account first.

  Your per-account settings are not involved either way. Sync never deletes them; they live in a
  file named after the account and are picked straight back up when you sign in. What *does*
  overwrite them is the **Start setup** button on the *Account added* sheet, which re-runs the
  setup wizard. Tap **Skip** and nothing is touched.
- <a name="choose-what-the-bottom-bar-shows"></a>**Choose what the bottom bar shows** ([read more](https://rashkash103.github.io/sync-up/patches/interface/choose-what-the-bottom-bar-shows/)) — The bottom navigation bar carries four items (Posts,
  Actions, Explore, and Inbox), and Sync offers a choice about one of them, *Show actions*, kept
  in Experimental and off by default. This replaces that with two rows under
  *General > Navigation buttons*: **Bottom bar buttons** and **Side bar buttons**.

  **Bottom bar buttons** opens a list of everything a button can be: Sync's own tabs (Posts,
  Actions, Explore, and Inbox), then every action from Sync's own actions sheet (Saved,
  Search, Submit, Profile, Settings, and eighteen others), drawn under the name and the icon
  Sync gives it there. Four actions of this bundle's own are offered as well: **Report a Sync
  problem**; **Sort posts**, which opens the sort of the feed in front, exactly as the sort
  button in its toolbar does; and **More actions** and **Hide read**, which do what Sync's
  floating button does with them and which Sync only ever offered there. Turn up to five on with their switches and drag them into order
  by their handles; the bar draws them left to right in that order. *Reset* puts Sync's own
  bar back.

  **Side bar buttons** chooses what the side bar shows in tablet mode: **the same as the bottom
  bar**, **the bottom bar's and more after them**, or **a list of its own**. The side bar holds
  seven. Sync's own Settings button is only ever the side bar's, so it is chosen here rather than
  on the bottom bar, and the side bar starts as the bottom bar's buttons with Settings after
  them, as Sync draws it. The *Settings* action can go on either bar like any other.

  **Sync's *Show actions* follows the list.** That switch is hidden where it stood rather than
  taken out, and is on exactly when the bottom bar shows Actions. Both settings still travel in a
  backup and still mean what they say.

  Elsewhere the app keeps the last word: Sync's own tabs can never be put on a bar the app left
  them off, so Inbox stays away while nobody is signed in. An action is different and
  deliberately so: a button carrying out an action is not the thing the app made that decision
  about, so it is drawn either way. A list with nothing that can be drawn leaves the first of the
  app's own buttons rather than an empty strip; *Use bottom navigation* is what takes the bar
  away.

  **The unread count follows the inbox.** Wherever the inbox is, whether its own tab or the
  Inbox action on another button, the badge is drawn there, and no other button is left
  wearing it.

  **Upgrading keeps what you had, and backups go both ways.** Before the lists, each of Sync's
  four buttons had a row of its own (*Button 1 (Posts)* to *Button 5 (Extra)*). The lists are
  first made from what those rows said, so the bar looks the same after updating. The settings
  those rows kept are still written, worked out from the lists, so a backup restored into an
  older version shows the same buttons in Sync's own order, and a backup from an older version
  restored into this one is read as it was meant.

  A change takes effect as it is made, without restarting the app.
- <a name="floating-bottom-bar"></a>**Floating bottom bar** ([read more](https://rashkash103.github.io/sync-up/patches/interface/floating-bottom-bar/)) — Adds a *Bar style* category under
  *Settings > General*, after the bar's buttons. The bar and its glass are off until turned on.
  - **Floating bar** draws the bottom bar as a rounded bar floating a little above the bottom of
    the screen, in the bar's own color, with a soft shadow. The feed runs on down behind it and
    behind the gesture handle, so posts show around it rather than stopping at a band of color.
    A tap beside it reaches the post underneath. It still hides as the feed scrolls down and
    comes back as it scrolls up, as Sync's bar does, and on a wide screen it stops growing and
    sits in the middle.
  - **Floating bar shape** is *Pill*, fully round at the ends, or *Rounded*, with softer corners.
  - In tablet mode the rail down the side floats the same way, as a pill rounded at both ends and
    in from the edges of the screen, with the panes beside it moved over to make room. It is only
    as tall as what it holds rather than running the whole height of the screen, and Sync's
    *Navigation rail item position* (Settings → Tablet) moves the whole pill to the top, middle,
    or foot of the screen, with its buttons kept together under the avatar. Both panes run on
    down behind the gesture handle, as the feed does beside the floating bar, with the rail and
    the open post's tabs kept clear of it.
  - **Floating button with the bar**, on unless turned off, draws Sync's floating button as part
    of the floating bar, where *Where the floating button sits* says, and it goes away and comes back with
    the bar. The button and its actions are made as tall as the bar and drawn in the bar's own
    color, icon color, glass, and shadow, so the two read as one set, in every style. The button
    keeps that look on every screen, the inbox included.
  - **Where the floating button sits** is one of three:
    - *Beside the bar*: a round sibling 8dp from its end, level with it. The bar gives the button
      its room while the button is showing and grows into that room while Sync has hidden it.
      Any extra actions rise from it in the same glass, rounded at both ends.
    - *Joined to the bar*: one pill holding both, with the button as a slightly raised disc
      inside its end and any extra actions in a row beside it, inside the same pill.
    - *Above the bar*: a row of its own 8dp above the bar's end, with any extra actions laid out
      beside the button, while the bar keeps its full length. The row is the bar's height and
      the bar's shape, so with *Rounded* chosen it has the bar's softer corners rather than
      round ends.
  - **Floating button in the side bar**, on unless turned off, puts the button at the top of the
    floating side bar in tablet mode, under the avatar, with any extra actions in the same
    rounded column below it, filled in the color of the chosen button's pill (the floating
    button's own colors in Expressive). The avatar and every icon down the side bar are one
    button's height apart, the pill ends as far below the last button as it starts above the
    avatar, and the side bar grows to hold them. On a foldable that is the
    unfolded screen; a tablet always has it. Turned off, the button stays in the feed.
    - **Floating button's place in the side bar** is *Same as the floating button* unless changed: the button's
      actions read down the side bar in the order they read down its stack on a phone, the
      button's own action at the foot. *Reversed* turns the column over, with the button's own
      action at the top and the action nearest it on a phone just under it.
  - **Floating bar background** is *Solid*, *See-through*, or *Frosted*, for the bar and the floating
    button. See-through lets the feed show through both. Frosted blurs it as well, on Android 17
    QPR2 and later, and is see-through on anything older. It applies to the ordinary bar too,
    without the floating one. In the Glass style, how see-through the bar and the button are
    follows the Glass opacity chosen for light or dark mode, from about a quarter of their color
    to nearly solid, and the same row is on the Glass page.
  - **Floating bar size** is *Regular*, *Smaller*, or *Smallest*, which makes the bar shorter
    while its icons keep their size. A bar showing labels under its icons keeps its own height,
    since Material's spacing around them would push each label into its icon. The floating
    button's extra actions draw their icons at the bar's own icon size.
  - **Size of the button beside the bar** is *Same as the bar*, which it is unless changed, or *Regular*,
    *Smaller*, or *Smallest* of its own. Joined to the bar, it never outgrows the bar holding it.

  Every row takes effect as it is chosen, without restarting the app.
- <a name="fonts"></a>**Fonts** ([read more](https://rashkash103.github.io/sync-up/patches/interface/fonts/)) — Adds an *App font* under Settings → General → *Font*: Sync's own,
  which is what you start with, the phone's own System font, Roboto, Google Sans, Google Sans
  Flex (the one Material 3 Expressive is designed in, made for every size of text), Inter, Geist,
  Figtree, Manrope, Plus Jakarta Sans, Nunito (rounded), Lora (a serif for reading), Atkinson
  Hyperlegible Next (every letter easy to tell apart), Space Grotesk (quirky), Lexend (wide
  and open), and six sillier ones: Shantell Sans (comic and bouncy), Fredoka (bubbly), Caveat
  (handwritten and slanting), Pixelify Sans (pixel art), Playpen Sans (a casual hand), and
  Patrick Hand (handwritten and upright). Each is shown writing *The quick brown fox jumps over
  the lazy dog* in itself, with the languages it covers fully. The families are scaled to draw at
  the size Sync's own fonts do, so changing font changes the letters and not the size, and Sync's
  *Base font size* sits beside it in the same category and applies to every family. Both are on
  the *Fonts* page of the Sync Up screen too.
  Everything Sync draws in its own fonts follows it at the weight it already had, so a title stays
  medium and a description regular. *Use the font everywhere*, on by default, does the same for the text Sync
  leaves to the system: menus, sheets, dialogs, and the settings' own words. Monospace and serif
  text is left alone.

  Each view's font for its titles, descriptions, and text, under *Change view* → *Customize
  view*, now offers *App font* and the same families, plus Roboto Slab, Roboto Condensed, and
  Roboto Mono. Each family is drawn at the weight that part already had. Each entry is shown in
  its own font, and a font chosen before is shown as the family it falls under. The same
  sheet that offers a part's *Typeface* and *Relative size* also offers its *Weight*: light,
  regular, medium, semibold, bold, or italic, in whatever font that part is in.

  Inter, Geist, Figtree, Manrope, and Plus Jakarta Sans are variable fonts, so they are drawn at
  the exact weight; below Android 8 they are drawn regular and bold. A character a font does not
  have is drawn in the system's font, so no language shows boxes, though a font covering a
  language only partly can switch font partway through a sentence.
- <a name="icon-sets"></a>**Icon sets** ([read more](https://rashkash103.github.io/sync-up/patches/interface/icon-sets/)) — On by default, and nothing changes until a set is
  chosen: it starts on Sync's own icons. Lets you choose the icons Sync draws, from Settings →
  General → *Icon set*, which shows each set's bar, toolbar, and post icons side by side so they
  can be told apart at a glance. There are ten: Sync's own, which is what you start with, and
  [Tabler](https://tabler.io/icons), [Lucide](https://lucide.dev),
  [Phosphor](https://phosphoricons.com), [Material Symbols](https://fonts.google.com/icons),
  [Material Design Icons](https://pictogrammers.com/library/mdi/),
  [Heroicons](https://heroicons.com), [Fluent](https://github.com/microsoft/fluentui-system-icons),
  [Bootstrap](https://icons.getbootstrap.com), and [Iconoir](https://iconoir.com). A set replaces
  the icons on the bottom bar and the rail, in the toolbar, on a post's vote, comment, save, and
  menu buttons, on the video player's controls, and on the viewer's actions, each at the size and
  in the color Sync gives the one it replaces. A vote and a save are drawn filled in, and so is
  the bottom bar's chosen section, as Sync's own icons are; the house and envelope that Lucide and
  Iconoir draw only as outlines are filled from the outline itself, with the door and the flap
  cut out. A bottom bar icon pops as it is chosen. Changing set redraws the screen you are on, and the rest as they
  are next opened.
- <a name="more-actions-on-the-floating-button"></a>**More actions on the floating button** ([read more](https://rashkash103.github.io/sync-up/patches/interface/more-actions-on-the-floating-button/)) — Sync's floating button carries one of three things,
  and everything else it can do is behind the *More actions* sheet. This puts up to five more of
  Sync's own actions beside it, chosen from the two dozen that sheet already offers, or
  *Sort posts* from above, with the button's own action last: six in all. **Floating button actions**
  is one list for all of it, in place of Sync's *Show FAB* and *Main action* and the rows for
  each extra: the first is what the button does when tapped, and the rest stand beside it,
  nearest first. Turn each on or off with its switch and drag them into order by their handles;
  the list says where each end lands, on the phone and on the side bar where the button is in
  it. Sync's own *More actions* (its sheet of every action) and *Hide read* are offered like any
  other, beside the button or as it, and on the bottom bar too. Turn everything off and there is
  no floating button. Sync's two settings are still
  written, and an older version reads the first three extras, so a backup restores either way;
  one from an older version restores its three and empties the other two. Each is one of Sync's own, carried out by the call Sync
  carries it out with; nothing new is added to the app. What is drawn is laid over Sync's button
  rather than replacing it, so the button goes on deciding what it is for and goes on sliding and
  fading away with the feed, and where any of it fails the button is given back what it draws
  with rather than the feed coming down. *Orientation* stands the extras vertically or
  horizontally and *Separate the extra actions* draws a line between them; all of it sits under
  *General > Floating Action Button*. Sync moves its own button down to where it sits
  with the bottom navigation away while that bar is still on the screen (for a frame or two on a
  refresh or a jump to the top, and for as long as a finger keeps moving on a pull to refresh),
  so the actions are never drawn across a bar that is up, and follow the button down only once
  the bar has actually gone. A soft keyboard moves Sync's button most of the way up the screen
  in the same way (opening the search and tapping its field is enough), and the actions stay
  where they are through that rather than being left stranded in the middle of the feed. Where
  *Autohide FAB* is turned off and Sync then never shows its button at all, it is shown.
- <a name="gestures-for-the-video-player"></a>**Gestures for the video player** ([read more](https://rashkash103.github.io/sync-up/patches/interface/gestures-for-the-video-player/)) — In a video or GIF: double tap to play or pause rather
  than zoom, drag sideways to seek, and drag up or down after a double tap to change the
  volume. Each is read as the gesture is made, so anything here can be turned on or off under
  *Gestures* in Sync's settings without repatching, and with all of them off the viewer
  behaves exactly as it did.
  - *Drag sideways to seek* is off, outside galleries, or everywhere. It defaults to outside
    galleries, since an album already uses a sideways drag to move between items.
  - *Seek across a full drag* is how much of the video a drag from edge to edge covers,
    capped at the video's length so a short clip is always reachable end to end.
  - *Change seek precision while dragging* covers more of the video as the finger wanders up
    from where the drag began and less as it wanders down, in steps, with the overlay naming
    the step it is in.
  - *Double tap before seeking* requires a double tap to be held before a drag seeks, for a
    screen where a stray drag would be unwelcome.
  - Volume moves the device's own volume, in the steps the device has.
  - A long press still shows and hides the viewer's controls, as it does without the patch.
- <a name="more-theme-colors"></a>**More theme colors** ([read more](https://rashkash103.github.io/sync-up/patches/interface/more-theme-colors/)) — Sync's *Theme management* lets you
  choose a highlight color, a primary text color, and a secondary text color. This adds eleven
  more, each set separately for dark mode and for light mode. They are under *Settings > Theme
  management*, in *Dark tweaks* and *Light tweaks*, after Sync's own three. *Settings > Sync Up*
  leads to the same *Theme management* screen, with its preview and everything else on it.
  - **Link color** is the color of links in posts and comments. Left on automatic, links keep
    the highlight color, as they always have.
  - **Background color** is the color behind everything: the screen around the posts, the gaps
    between posts and between comments, and the area behind the status bar.
  - **Card color** is the color of each post and each comment, and of the *Hot*,
    *Change view*, and *Random* buttons under a feed's title.
  - **Chip and text box color** is the color of the vote and comment buttons under a post, the
    box a post's text sits in, code blocks, and the search box.
  - **Chip and button icon color** is the color of the arrows, numbers, and icons on those
    buttons, and of the save and menu buttons beside them.
  - **Toolbar and bottom bar color** is the color of the bottom navigation bar, a thread's
    toolbar once you have scrolled down and it comes back over the comments, the tabs at the
    foot of a thread in tablet mode, and the status bar once a feed or a thread has scrolled. At the top
    of a feed or a thread, the toolbar sits on the background or card color instead. The
    toolbar in Sync's settings is not affected.
  - **Selected tab color** is the color of the pill behind the selected item on the bottom bar
    and the rail.
  - **Navigation rail color** and **Pane divider color** are for tablet mode with two panes.
    The rail is the bar down the left side; left on automatic, it takes the toolbar and bottom
    bar color, as it always has. The pane divider is the line between the feed and the thread;
    left on automatic, it is Sync's own faint shadow.
  - **Navigation pill color** and **Navigation pill icon color** are for the
    [navigation pill](#navigation-pill). Left on automatic, the pill keeps the colors of Sync's
    own callout cards, a shade of the theme's accent with matching icons. The pill's opacity and
    frosted glass still apply on top.
  - **The preview shows one pane or two.** Under the preview and Sync's *Automatic* and *Manual
    selection* buttons, *One pane* and *Two panes* switch it between a phone's layout and a
    tablet's. With two panes, the light and dark previews are stacked rather than side by side,
    each with a rail, the feed, the pane divider, and a thread. It starts on whichever layout the
    app is using. Where the navigation pill is in the build, both layouts show it upright against
    the right-hand edge of each preview, in that mode's pill colors.
  - Each row uses Sync's own color picker. *Auto* returns that part to Sync's own color, which
    is what every part is until you choose one. A color you choose replaces Sync's even where
    *AMOLED black* or *Extra colorful* is on.
  - The app redraws as soon as a color is saved.
  - The colors are stored per account, like Sync's own theme settings, so they travel in Sync's
    *Backup* and come back with *Restore from backup*.
  - *Share theme* includes them, and *Load theme* applies them. A loaded theme replaces all
    nine in both modes: any color the theme does not include goes back to automatic, so the
    theme looks the way it did for whoever shared it.
  - *Reset* at the top of *Theme management* returns all of them to automatic, along with
    Sync's own.
- <a name="lists-of-painted-and-tagged-users"></a>**Lists of painted and tagged users** ([read more](https://rashkash103.github.io/sync-up/patches/interface/lists-of-painted-and-tagged-users/)) — See
  everyone you have painted or tagged, and change or remove any of them. Sync has always kept
  these lists, but only offered them from its Ultra screen, which is hidden because the rest of
  it needs Sync's servers, and from a long press on a profile's *Paint user* or *Tag user* chip,
  which nothing tells you about.
  - Two rows, **Painted users** and **Tagged users**, are at the end of *Settings > Comments*,
    under *Painted and tagged users*. They are also on *Settings > Sync Up*, and settings search
    finds them.
  - Each opens a page that looks like Sync's own list: a search box at the top, and each user
    with their avatar, then their name in their paint's color with the color code under it, or
    their name with their tag under it. On a tablet it opens in the right-hand pane.
  - Tap a user to change their paint or tag, in Sync's own color picker or tag box. The **⋮**
    beside a user offers *Edit*, *Remove*, and *Profile*. The **+** adds someone by username.
    The **⋮** in the search box offers *Clear all*, which asks first.
  - Holding the *Paint user* or *Tag user* chip on a profile still opens the same list as a sheet.
    Its menu now offers only *Clear all*, which clears the list on this phone. Sync's *Force
    refresh* and *Import local* are gone from it, since both only ever asked Sync's servers.
  - **The paints list needs *[Unlock Sync Ultra](#unlock-sync-ultra)*.** Without it, paints are
    never drawn on names, so the *Painted users* row is not shown.
  - Paints and tags are kept per account, so each account has its own lists, and both travel in
    Sync's *Backup* and come back with *Restore from backup*.
- <a name="open-links-from-search"></a>**Open links from search** ([read more](https://rashkash103.github.io/sync-up/patches/interface/open-links-from-search/)) — Paste a link into the search
  panel and it opens, the way it would if it had been tapped in a comment. The button above the
  results says **Open URL** while what is typed is a link, and the keyboard's search key does
  the same.

  The whole address is not needed. The end of a Reddit address is enough (`r/pics`,
  `u/someone`, `r/pics/comments/abc123`, or a comment's `r/pics/comments/abc123/_/def456`), and
  so is an address without its `https://`, such as `old.reddit.com/r/pics` or
  `i.imgur.com/abc.jpeg`. The row under *Actions* says which address it will open, so a partial
  one can be checked before it is tapped.

  What happens next is whatever Sync does with a tapped link: a Reddit address opens in Sync, an
  Imgur picture in Sync's own viewer, an Instagram or X address through your mirror where one is
  set up, and anything else in the browser. Words with a space in them are always searched for,
  and a site name on its own counts as a link only with a common ending like `.com`, so a search
  for `node.js` still searches.

  *Open links typed into search*, under *Settings → History* and on the *Sync Up* screen, turns
  it off, and the panel then behaves exactly as Sync's own: only an address beginning
  `https://` is offered as a row, and the button and the search key search for what was typed.
- <a name="report-a-sync-problem"></a>**Report a Sync problem** ([read more](https://rashkash103.github.io/sync-up/patches/interface/report-a-sync-problem/)) — Adds a way to report something
  wrong with Sync, or with the patches, from where it went wrong. A post's menu, a comment's
  menu, a subreddit's menu, and a row at the bottom of *Settings* each offer the handful of
  things that commonly go wrong in that place, or a box to describe anything else. The answer
  opens a prepared GitHub issue with the build, the device, and a link to what you were looking
  at already filled in; a GitHub account is needed to post it, and the app says so before it
  sends you there. Nothing about your account is ever included: not its name, not the client ID,
  and not a PIN or the salt beside it. It can also be added to the floating button or the bottom
  bar as an action of its own. *Show it in menus* turns the menu rows off and leaves the settings
  row, so there is always a way back.

  *Record a problem*, in *Settings* and at the end of every list, records what Sync and these
  patches log while you make the problem happen, with the screen as well if you ask. Sync's own
  logging, which its build switched off, is switched back on while it runs. Account names,
  keys, passwords, certificates, and the addresses of servers you run are taken out before you
  see it, and tags, filters, and drafts in the settings copy are only counted. While the screen
  is being recorded, your account names, keys, and servers are hidden wherever Sync draws them. A
  floating button sits on Sync's screens while it runs, needing no permission: *Done* marks
  the moment, records ten seconds more, and stops, and tapping it again stops at once. Once only
  the last minute or so is being kept, the button says so above the time. The video
  keeps the last minute or so however long the recording runs, from Android 8. You can then
  share it, save it to *Downloads/Sync Up*, look at it, or open a report with its last errors
  filled in. Nothing leaves the phone until you choose one, and a recording interrupted by a
  crash is offered the next time Sync opens. It can also open Developer options at *Animator
  duration scale* and *Show taps*, for glitches too quick to see.
- <a name="pick-colors-from-the-screen-or-a-picture"></a>**Pick colors from the screen or a
  picture** ([read more](https://rashkash103.github.io/sync-up/patches/interface/pick-colors-from-the-screen-or-a-picture/)) — Sync's color picker, which every theme color opens, has a picture button beside the
  color's hex value. Choose a picture with Android's photo picker, such as a screenshot of another
  app, drag the magnifier to the pixel you want, and tap *Use*. On Android 17 and later, an
  eyedropper beside it picks any pixel on the screen with Android's own eyedropper. That only
  reaches what is showing while Sync is open, which is what the picture is for. Either way the
  color is written into the picker, sliders and all, ready to be kept with *Select*. Under the
  color, a row of sixteen preset colors does the same with a tap.
- <a name="continue-on-another-device"></a>**Continue on another device** ([read more](https://rashkash103.github.io/sync-up/patches/interface/continue-on-another-device/)) — On Android 17 and
  later, the post, subreddit, or picture open in Sync is offered to your other nearby devices
  with Android's Handoff, which shows Sync's icon in their launcher or taskbar. Picking it there
  opens the same thing in Sync, at the same address, or in a browser where Sync is not installed.
  A subreddit is known by name where *Show the subreddit's banner* is applied; otherwise the
  feed itself is offered.
- <a name="haptic-feedback-experimental"></a>**Haptic feedback (Experimental)** ([read more](https://rashkash103.github.io/sync-up/patches/interface/haptic-feedback-experimental/)) — Light taps
  for the things a finger does in Sync, following Google's haptics guidance. The patch is
  applied by default, and the haptics are off until turned on under Settings > General >
  Haptic feedback (Experimental). *Advanced haptics* beside it has a switch for each thing in
  the table below, all on until turned off. With the main switch off, Sync's own swipe buzz and
  the navigation pill's plain tap are left as they were. Android's own Touch feedback setting is
  followed either way. From Android 11, each one
  is shaped like what it goes with, out of Android's haptic primitives: turning something on,
  voting it up, and opening it rise, and their opposites fall and land. A phone with the rising
  and falling primitives plays them; one with only clicks and ticks, which is nearly every phone,
  plays the same shape as a run of taps growing or fading. Before Android 11, each is Android's
  own tap for the action. A drag to close a screen is felt as one smooth glide from Android 16, on
  a phone whose motor can play envelopes. The app logs which primitives the phone can play, and
  whether it can play envelopes, as it starts.

  | What | Felt as |
  | --- | --- |
  | Voting up, voting down, removing a vote | A rise, a fall, an off tap |
  | Saving, unsaving, joining, leaving a subreddit | An on tap, an off tap |
  | Sending a comment, an edit, a post, or a message | A lift and a landing, or two knocks if Reddit refused it |
  | Pulling to refresh | A snap as it passes the point of refreshing, a fall if pulled back, and a spin as it starts |
  | Swiping a post or a comment to its action | Sync's own 10 ms buzz, replaced by the same snap |
  | Folding and unfolding a thread | A zip drawn shut, a zip drawn open |
  | Opening a post, alone or beside the feed | A page lifted into view |
  | Opening a picture, an album, or a video | One short pop |
  | A menu, the search panel, or any of Sync's sheets coming up | A low start, a rise, and a catch as it comes to rest |
  | Dragging a post or a picture away to close it | One smooth glide that follows the finger, firmer the faster and further it goes, falling in sharpness as a falling Shepard tone does. A phone that cannot play smooth haptics, as Samsung's cannot, feels detents instead: a flick is a quick run of clicks, a slow drag spreads out heavier thuds |
  | The back gesture | The same glide, then a snap if it closes and slack if it is let back. Without it, a stretch: ticks closer and stronger the further it is pulled |
  | Scrolling a feed or a thread | A soft low tick for each post or comment passed, a firmer high one going back up, with a switch of its own |
  | Seeking a video, by its position bar or by dragging sideways across it | A notch every fortieth of the video, or every second, a firmer low one forward and a lighter high one back. Dragging sideways, the notches follow the precision chosen by moving up or down: heavy clicks when coarse, fainter ticks when finer, and a click of its own when the precision changes |
  | Changing the volume by double-tapping and dragging up or down | A firm click at each step the volume takes |
  | A video's play, pause, volume, and speed buttons | A start, a stop, an on or an off tap, and a step up or down |
  | Flipping a switch in the settings | An on or an off tap |
  | Turning a page in an album, tapping the bottom bar | Two taps, light then firm going back, firm then light going on |
  | The navigation pill | Each button as what it does, a refusal where there is nowhere further to go, a lift as it is picked up, and a landing as it settles |
  | Copying, dragging a picture out | A double tap, a lift |
  | A message saying something went wrong, such as *Error loading album* | Two knocks |

- <a name="unlock-90-or-120-hz-where-sync-is-held-at-60"></a>**Unlock 90 or 120 Hz where Sync
  is held at 60** ([read more](https://rashkash103.github.io/sync-up/patches/interface/unlock-90-or-120-hz-where-sync-is-held-at-60/)) — Some phones keep an app at 60 Hz unless the app asks for more, and Sync never
  asks, so scrolling there is less smooth than elsewhere on the phone. Each window asks for the
  highest refresh rate the screen offers at its current resolution. Most recent phones already
  speed Sync up while it scrolls, and on those nothing changes: a Galaxy Fold on Android 17
  showed 120 Hz with and without it. The system still decides, and lowers it for battery saver
  or heat as it would for any app.
- <a name="predictive-back-gesture"></a>**Predictive back gesture** ([read more](https://rashkash103.github.io/sync-up/patches/interface/predictive-back-gesture/)) — Adds *Swiping back from a
  post* under Settings > General, set to **Slide** until you choose otherwise. On Android 14 and
  later, everything that back closes shows what is beneath as you swipe, whether or not Sync's own
  *Swipe to dismiss* is on:

  - **Screens**: a post, a subreddit or profile, the inbox, settings, and every other screen of
    Sync's. **Slide** keeps the screen at full size and slides it away to the right with your
    finger, over the screen beneath, which moves into place, as Samsung's own apps do; **Shrink**
    draws it at four fifths of its size, moving with your finger. The screen beneath is dimmed as
    Sync dims it when you swipe a post away. Letting go carries the screen off; changing your mind
    puts it back.
  - **The picture and video viewer** shrinks the picture in place as you swipe. Letting go draws
    it straight back into its place in the feed where it came from a picture there, and
    otherwise carries it on shrinking and fading out from where you let go.
  - **Sheets** slide down with your finger and carry on off the bottom of the screen as they
    close; a sheet dropped from the top slides up instead.
  - **Dropdown menus and popup menus** shrink toward the button they opened from and fade.
  - **Dialogs** shrink toward their middle and fade, and what is behind them lightens.
  - **Inside the main screen**, going back to the Posts tab or to your home feed after opening a
    subreddit in its place, the content shrinks a little and fades as you swipe, and what was
    there before grows in once it has loaded.

  Each of these is a row of its own under *Settings → General → Predictive back*: a post, other
  screens, going back inside the main screen, sheets, menus and popups, dialogs, and the picture
  viewer, each with *Off* to have that kind close as it always did, with nothing drawn as you
  swipe.

  Anything that does something of its own on back keeps doing it, exactly as before: the main
  feed goes back to the Posts tab, to your home feed, or opens the drawer as Sync's settings say,
  and asks to be pressed again where *Exit confirmation* is on; a subreddit in a window of its own
  closes its side panel or drawer first; a web page steps back through its history; the comment
  editor asks about a draft before it closes; and the Explore sheet clears its search first. Once
  back would leave the app, Android's own animation back to the home screen plays. A dialog that
  cannot be dismissed, and anything covering the whole screen such as the PIN lock, is never drawn
  moving. On Android 13, back does all the same things with nothing drawn.

- <a name="let-android-say-what-was-copied"></a>**Let Android say what was copied** ([read more](https://rashkash103.github.io/sync-up/patches/interface/let-android-say-what-was-copied/)) — From
  Android 13, Android shows its own preview whenever an app puts something on the clipboard, so
  Sync's *Text copied to clipboard* or *URL copied to clipboard* message said the same thing a
  second time, over the top of it. Those are left out on Android 13 and later and kept on older
  versions. Messages that something could not be copied are always shown.
- <a name="syncs-actions-in-the-share-sheet"></a>**Sync's actions in the share sheet** ([read more](https://rashkash103.github.io/sync-up/patches/interface/syncs-actions-in-the-share-sheet/)) — On
  Android 14 and later, sharing from Sync puts three actions at the top of Android's share sheet:
  **Open in browser**, **Copy title**, and **Copy as Markdown**, which copies
  `[the title](the link)`. Each appears only where it has something to work on: a comment has no
  title, so it gets only *Open in browser*. Android's own *Copy* for the link is still there.
- <a name="navigation-pill"></a>**Navigation pill** ([read more](https://rashkash103.github.io/sync-up/patches/interface/navigation-pill/)) — Adds a *Navigation pill* category under
  Settings > General, and a page of its own on the Sync Up screen, off until you turn on *Show
  the navigation pill*. A preview at the top shows the pill as it is set up on each kind of
  screen: the main feed, a subreddit, a post, an album, and a picture or video. It puts a floating
  pill on the screen that is enough to use Sync without touching anything else:

  - **On a feed**, the arrows move a post at a time. Going down collapses the header and the
    bottom bar as scrolling does, and from the very top one press puts the header away and
    leaves the first post at the top. Going up moves only the posts and stops at the first one,
    so neither bar comes back; Top and Refresh bring the header back. Each post stops a little
    below the top rather than against it. A post taller than the screen is passed in one
    press, straight to the next post. A press that reaches the end of the posts loaded so far
    waits for the next ones and then finishes the move. **Open**
    opens the post at the top: a picture, video, or album goes straight into the viewer, and
    anything else opens its comments.
  - **In a post**, the arrows move a comment at a time with Sync's own comment navigation, so
    they follow whichever navigation mode you chose, as the volume keys do. **Open** shows the
    post's picture, video, or album, and is dimmed where it has none.
  - **In an album**, the arrows move a picture at a time, and the bar shows which picture you
    are on.
  - **In the viewer**, **Comments** opens the post's comments, or goes back to them where the
    viewer was opened from them.
  - **Back** closes a post, a subreddit, or the viewer, as the back gesture does. It is left off
    the main feed, where it would close the app.

  **Pill buttons**, with the pill's other settings, opens a list of every button: Refresh, Top,
  Previous, the picture count, Open, Next, End, Comments, and Back. Turn each on or off with its
  switch and drag them into order by their handles, top to bottom for a stacked pill and left to
  right side by side. Each one says where it appears, since some appear only in some places.
  Refresh, Top, and End start off. Holding an arrow goes to the top, or to the end of a post or
  an album, so they can stay off. Refresh starts at the far end, out of the way, since it gives
  up your place. A screen where every
  button that would appear is turned off has no pill.

  *Pill colors* chooses whose colors the pill wears. *Follow the style* draws it as the floating
  button in Expressive, as a pane of glass in Glass, and in Sync's own colors in Stock. *The
  floating button's* draws it as the floating button is drawn in every style, so on opening a
  post the button reads as having turned into the pill. *Sync's theme* keeps Sync's colors
  whatever the style. A pill color picked in Theme management wins over all but *The floating
  button's*.

  The pill is either always open, or one button that opens into it when tapped. That button
  opens out of the spot where it sits, so the close button takes its place and a second tap there
  closes it again. As it opens, its two arrows slide through each other and become the X, and
  they come apart again as it closes. Once open it stays open as you go into a post, and closes after a few seconds
  of not being touched, unless that is turned off. Opening and closing are animated. The pill comes in three sizes,
  vertical or horizontal, and shrinks its buttons where it would not fit on the screen.

  A vertical pill keeps its bottom still, so the bottom button does not move from one screen to
  the next however many buttons are above it. A horizontal one keeps the end nearer its side of
  the screen, and the one-button style puts its close button at that end. Drag the pill anywhere:
  it settles against the nearer side when let go, and every screen puts it where you last left
  it. It only moves from there where the screen has no room for it. It fades a few seconds after
  you last touched it, and stays faded from screen to screen, going back included, until you
  touch it again. How opaque it is while in use can be set from 50% to 100%, and it fades to the
  same share of that. From Android 17 QPR2 it is frosted glass, blurring what is behind it. Each
  of those can be turned off, and so can the pill on feeds, in posts, or in albums. On an
  album's grid of every picture, it reads *All*, and Back goes to the last picture. With a feed
  and a post side by side, the arrows over the feed open each post they land on in the pane
  beside it, as tapping it would. On a tablet with a feed and a post side by side, it moves whichever one it is
  over.

  Each screen of Sync is a window of its own, so a new screen arrives with its own pill, in the
  same place, and slides in with it. Settings and any other screen without a pill have none
  from the moment they open. Keeping one pill still over both would take permission to
  draw over other apps.

- <a name="customize-the-comment-navigation-bar"></a>**Customize the comment navigation bar** ([read more](https://rashkash103.github.io/sync-up/patches/interface/customize-the-comment-navigation-bar/)) —
  Sync's navigation bar along the foot of a thread (Settings → Comment options → *Display
  navigation bar*) gets a category of its own, *Comment navigation bar*, under Sync's
  *Navigation* on the same screen:

  - **Style**: *Comment bar shape* is Sync's separate pieces or one pill holding every button;
    *Comment bar direction* is horizontal, as Sync draws it, or vertical, a column; *Comment bar
    size* is smaller,
    regular, or larger, a pill as thick as the floating button's 64dp; and *Comment bar colors* follows the
    style (the floating button's in Expressive, a pane of glass in Glass, and Sync's own in
    Stock), the floating button's in every style, as see-through as the button where the
    floating bar's glass clears it, so opening a post reads as the button turning into the bar,
    or Sync's theme. Which side it stands at is still Sync's own *Navigation bar position*; a
    pill, and a column of pieces, sit on the middle of where the floating button would, as far
    in from that side as from the foot.
  - **Comment bar buttons** opens a list of every button the bar
    can carry: Sync's own (Collapse, Previous, Navigation mode, Next, and Reply) and three more:
    **Top**, which goes to the top of the thread, **Sort**, which opens the comment sort as the
    sort button in the thread's toolbar does, and **Refresh**, which loads it again. Top, Sort,
    and Refresh start off. Turn each on or off with its switch and drag them into order by their
    handles; the list says which way it reads for the bar as it is set, left to right for a row
    and top to bottom for a column. In one pill every button follows the order; as Sync's
    separate pieces, Collapse and Reply keep their own round pieces at the two ends, whichever
    comes first in the order at the start, and the rest follow it in the middle. *Reset* puts
    Sync's own buttons back. Sort and Refresh wear the icons the floating button's *Sort posts*
    and *Refresh* do, so they follow the icon set; Top keeps a chevron under a line, since Sync's
    *Scroll to top* is a bare chevron like Previous beside it.
  - **Separate the buttons**: a line between each of the buttons shown in one pill, as the
    floating button's extra actions can have. Off until turned on.
  - **Coming in**: Sync grows each piece in from nothing as a thread opens, which in one pill
    reads as Reply popping on its own. The bar comes in whole instead: **Fade and rise**, the
    default, rises and grows as it fades in, and **Grow from the floating button** opens it as
    a circle where the floating button stands and widens it into the bar, upwards for a
    column.

  Left as they are, the bar is Sync's own.
- <a name="resizable-panes"></a>**Resizable panes** ([read more](https://rashkash103.github.io/sync-up/patches/interface/resizable-panes/)) — In tablet mode, three dots mark what can
  be dragged. They are faint at rest, brighten while held, and fade back a moment after they are
  let go. With two panes, a narrow gap opens between them with the dots in it: drag them to make
  the feed or the post wider. The edge follows the finger on a tight spring, catching up with a
  fast move a moment later. Near the middle, where Sync has the split, a ghost of the handle lights
  up there, a band in the app's highlight with the dots inside it, and letting go snaps the edge
  to it. That split is always allowed, however narrow it leaves a pane on a dense screen. The width is kept for landscape and portrait apart, so turning the
  device puts back the split chosen for that way round. Each pane stays wide enough to draw in:
  the feed at least 320dp beside the side bar, and the post at least 320dp.

  A second set of dots beside the side bar widens it. From 160dp wide it is Material's expanded
  side bar: each button's name beside its icon, and the chosen button's pill running under both.
  Near Sync's own width, the same ghost shows where its edge would go back to.
  The icons, the avatar, and the floating button stay in the column they stand in when the side
  bar is narrow. Let go narrower than that, it goes back to Sync's own width. With two panes, a
  wider side bar takes its room from the post rather than the feed.

  Double-tapping either set of dots puts back what Sync had. Each set has a switch of its own,
  under Settings → Tablet in a *Pane widths* category: *Drag to resize the panes* and *Drag to
  widen the side bar*. Turning one off takes its dots away and gives back what Sync had there:
  the halves and the thin line between the panes, or the side bar at Sync's width.

  A third switch there, *Show the handles*, is on by default. Turned off, the dots and the gaps
  are not drawn and the panes sit as Sync draws them, thin line and all, but both handles can
  still be dragged where they were. The dots show while one is held and fade once it is let go.

  Holding a handle without moving it opens a menu offering *Lock size*. A locked handle does
  not drag, and a double tap does not put Sync's size back, until it is held again and
  *Unlock size* is chosen. Each of the two handles is locked on its own.

- <a name="choose-the-post-menus-rows"></a>**Choose the post menu's rows** ([read more](https://rashkash103.github.io/sync-up/patches/interface/choose-the-post-menus-rows/)) — *Settings → Posts →
  Post menu* opens the same sheet the bars use, listing every row of a post's `⋮` menu: drag one
  by its handle, and turn one on or off with its switch. Rows this bundle adds (the archives and
  *Report a Sync problem*) are listed beside Sync's. A row Sync leaves out because it does not
  apply, such as *Edit* on someone else's post, stays out whatever is chosen. In this sheet and
  every other list of buttons, a row switched off stays where it is, dimmed, until the sheet is
  saved and opened again, so one switched off by mistake goes back where it was. Dividers are thin
  entries in the same list, starting where Sync draws its two: drag them anywhere, add as many as
  you like with *Add a divider*, and take one out with its ×. Two let go side by side merge into
  one, and a divider with nothing shown after it is not drawn.

- <a name="choose-swipe-actions-in-one-sheet"></a>**Choose swipe actions in one sheet** ([read more](https://rashkash103.github.io/sync-up/patches/interface/choose-swipe-actions-in-one-sheet/)) — A
  long swipe on a post or a comment steps through three actions, which Sync asks for as three
  separate lists. *Settings → Posts* and *Settings → Comments* each have one row in their
  place, *Swipe actions for posts* or *for comments*, opening the same sheet the bars use: the
  three in order, each chosen once.
  It writes Sync's own three settings, so a backup reads exactly as before.

- <a name="fix-open-in-browser"></a>**Fix Open in browser** ([read more](https://rashkash103.github.io/sync-up/patches/interface/fix-open-in-browser/)) — *Open in browser* on a text
  post or a comment, the viewer's open button, and the poll and video links Sync sends out of
  the app all opened in Sync again for anyone who lets Sync open Reddit links. Sync hands the
  address to Android without naming a browser, and Android gives a `reddit.com`, `redd.it`, or
  Imgur address to the app that claims it, which is Sync. Where the address would come back to
  Sync, the request now names the default browser, and a Custom Tab stays a Custom Tab. With
  several browsers and none set as the default, Android's chooser offers each of them, without
  Sync. Any other address is sent exactly as before.
- <a name="open-new-wiki-pages-in-the-browser"></a>**Open new wiki pages in the browser** ([read more](https://rashkash103.github.io/sync-up/patches/interface/open-new-wiki-pages-in-the-browser/)) —
  Since May 2025 a subreddit can have pages on Reddit's new wiki that its old wiki does not have,
  and apps can only read the old one. Sync said *Error loading wiki* for those pages, even when the
  subreddit links to them from its own posts. Where Reddit says it does not have a page, or will
  not show it, the page now opens in the browser and Sync says why. A wiki link on
  `sh.reddit.com`, Reddit's address for its new site, opens in the browser straight away, since
  that is how a subreddit's old wiki points to where its pages moved. Every wiki page Sync opens
  has an *Open the new wiki* chip above it, since nothing in the app can tell whether the old
  page is still kept up. A dropped connection is
  left to Sync's own message, and a page Sync can load opens in its own wiki sheet as before.

- <a name="sync-up-in-syncs-setup"></a>**Sync Up in Sync's setup** ([read more](https://rashkash103.github.io/sync-up/patches/interface/sync-up-in-syncs-setup/)) — Sync's own setup, shown on
  the first start and from *Start setup* after signing in, gains pages drawn as Sync's own, each
  marked *Sync Up*: **Style** (with a picture of each style), **Menus** (sheets or dropdowns),
  **Media badges**, **Mature content**, and **Sync Up** (who made it, where it lives, the version,
  and Ko-fi). *Navigation type* gains **Floating**, with a picture of the floating bar. Sync's
  *Settings* page keeps its flair and awards switches and gains a few common Sync Up ones, in
  place of Crashlytics, which reports to a project nobody reads. *Restore purchases* is taken
  away. A page is only offered where its setting is in the build. The Style settings page shows
  the same picture of the style chosen, above the choice.

#### Styles

- <a name="glass-look"></a>**Glass look** ([read more](https://rashkash103.github.io/sync-up/patches/styles/glass-look/)) — Adds styles: Sync is drawn in its own *Stock* style
  until *Glass* is chosen under *Settings > Style*, which takes the place of Theme management on
  the root of the settings. The Style page leads to each style's own settings: *Stock* to Sync's
  own Theme management, unchanged, and *Glass* to a page of its own. In the Glass style, Sync is
  drawn in glass:
  - **The feed, the inbox, and a post** are laid over a soft wash of the theme's color, and each
    post and message is a pane of glass of its own, with a fine bright edge. Every one of Sync's
    six view types takes it. The pictures and icons inside a post are cut to rounded corners to
    match.
  - **Comments** are one pane of glass per thread: a top-level comment, its replies, and its
    *View more* rows share a pane, with a fine etched line between comments that starts at each
    reply's indent, and a gap only between threads. *Comment panes* on the glass page offers one
    pane per comment instead. The lines down a reply's indent are etched into the glass too, and
    where Sync's *Show colorful comment indents* is on, each is a groove in its depth's color
    with a soft glow of that color beside it.
  - **The header** loses its band of color, its buttons sit in round glass bubbles, and its
    chips, and the vote and comment chips under a post, are glass pills. A post's flair is a
    glass pill in its own color, with an edge of that color. Pulling to refresh shows its spinner
    on a disc of glass, with a faint groove the arc runs in, and the viewer's spinners are a bright
    arc over a faint glass track. The strip under the
    status bar turns to glass as the header scrolls away.
  - **Settings** gather each category into a rounded glass card.
  - **Writing** a comment, a reply, an edit, or a message happens on a pane of glass over the
    wash, with the formatting buttons floating beneath it as a pill and sending in the accent.
  - **Sheets and menus**, and the account switcher behind the avatar, float as rounded panes a
    little in from the edges of the screen, with the chosen row a rounded pill. Each one bubbles
    out of the point that was tapped to open it. *Sheet position* set to *Along the bottom*
    runs a sheet from the foot of the screen edge to edge and down under the gesture handle
    instead, rounded only at the top, as Sync's own sheets and Expressive's do.
  - **The viewer and the album** get glass: the row of actions floats as a pill, the details
    sheet is a rounded pane floating above the bottom of the screen, rounded all round wherever
    the sheet stands, the
    buttons over a video and the album's own buttons are round bubbles, and the album's grid is
    rounded tiles. *Panes behind the viewer's buttons* is *Buttons only* unless changed, which is nearest to Sync's own
    viewer, and can make the panes solid, glass, or nearly clear instead; the details sheet goes back to glass as it is pulled open, so
    what is in it can be read over the picture. The scrub bar is etched into the glass, a faint
    groove for what is yet to play, a brighter band for what has loaded, and a bright fill for what
    has played, under a knob that is a bead of glass; it stays inside the pane's rounded corners, each icon sits at about half its bubble, and what a video gesture says (seeking,
    volume, and pausing) appears on a small frosted pane rather than a black box. The controls
    follow light and dark mode, light glass with dark icons in light mode, while the album and
    what is drawn over the picture itself stay dark. The pane keeps the same gap round the buttons at
    each end, to its sides and its foot, and its corners are rounded about them, so each sits
    centered in the curve. With *Buttons only* there is no pane, so the
    buttons move in only enough to clear the edge of the screen, the time stays light over the
    video. The scrub bar is white in both modes; the buttons are what show the mode, light circles
    with dark icons in light mode. On a light pane its unplayed track is gray and its knob has a
    dark rim, so the white can be seen against the pane. Where the buttons wear their round
    outlines, the bar is kept 8dp clear of them, so its knob never reaches into their circles:
    over the video the bar moves up, and on a pane the buttons move down and the pane with them.
  - **Icons that change morph** rather than being swapped: the viewer's button for its details
    is a chevron that turns into an X as the details open, play and pause fold into each other,
    and the sound waves fade as a slash is drawn across the speaker for mute. *Morphing icons*
    turns this off.
  - **Dialogs and pop-ups**, Sync's own and every one these patches add (the icon set, a
    certificate, a PIN), are panes of glass over the dimmed screen. One that fills the screen,
    like the PIN asked for as the app opens, is drawn on the wash instead, so nothing behind it
    shows through.
  - **Motion**: posts rise and grow into place as they arrive, a few at a time as a feed opens,
    and cards, chips, and buttons sink a little as they are pressed and spring back. Voting on or
    saving a post or a comment sends a ripple across it from the button, in the button's new
    color, which comes back faintly off the card's edges. In place of Sync's flash, which was cut
    off at the edges of the row of buttons, a vote grows as a soft disc of its color and carries on
    across the whole card. Opening a post sends a heavier wave across its card from the tap, in the
  highlight color, in place of the card's own gray flash. A vote is shown the moment it is tapped, with its ripple and its haptic,
    rather than once Sync's flash has played; where it fails, Sync puts the arrow back.

  The page turns each of those parts on or off, and offers the corners (from nearly square to
  round), the spacing between panes, the light edge, how posts arrive, how fast, how
  far a press sinks, and the ripples. *Tilt*, off unless turned on, lets the wash drift and turn as
  the phone is tilted, so the glass seems to float above it; the sensor is only listened
  to while the app is in front. The wash's color is one of Sync's own color rows, with the
  eyedropper, the picture, and the presets, and on *Auto* it is the theme's accent. *Frosted posts* blurs what is behind each post on Android 17 QPR2
  and later. Every choice takes effect as it is made, and dark mode is followed.

  Glass has colors of its own, on a *Glass colors* page reached from the glass page, beneath a
  preview drawn as glass, set separately for light and dark mode: the highlight, the text, the
  secondary text, the title of a post already read, the background, posts and comments, chips and their icons, the bars, the
  selected item, and links. How see-through the glass is (*Glass opacity*, set for each mode, from *Very
  clear* to *Nearly solid*, with one step more in dark mode) and the wash's strength (from 0 to 100%, with presets from *Off* to *Vivid*) and
  color are there too, under the preview, which redraws as any of them changes. The glass is tinted with the wallpaper's accent on
  *Auto*: the palest shade in light mode, and a mid shade in dark mode, so posts and comments stay
  dim behind light text. A color chosen for posts and comments tints it instead, keeping the
  opacity chosen for it. The floating button takes the bottom bar's color, and its icons, the
  extra actions' included, take the color of the bar's own icons. On *Auto* each comes from the wallpaper, through the colors Android
  works out from it from Android 12 on, and below that it is Sync's own. They are Sync's own
  color rows, and they travel in a backup. Stock's colors, set in Theme management, are not
  touched, so switching back to Stock gives Sync's own theme exactly as it was.
- <a name="expressive-look"></a>**Expressive look** ([read more](https://rashkash103.github.io/sync-up/patches/styles/expressive-look/)) — Adds a choice under
  *Settings > Style*: *Expressive*, which is Sync's own look given Material 3 Expressive's
  shapes, sizes, colors, and motion. Nothing is see-through and nothing of Sync's is replaced.
  The style's page, reached from *Customize* on the Style page, turns each part on or off:
  - **Colors** are Stock's, with Material's tonal surfaces on *Auto*: the screen, the posts and
    comments, the chips, the bars, and the selected item each take their Material role from the
    wallpaper's colors (Android 12 and later). Any color picked in Theme management still wins.
    *Material colors*, on unless turned off, is this; turned off, the colors left on *Auto* are
    Sync's own while the rest of the style stays.
  - **The bottom bar** is 64dp tall rather than 80dp, with each item's pill and label centered in
    it, and the chosen item's label in the secondary color. *Labels beside icons on wide screens*
    puts each label beside its icon in a wider pill on a screen 600dp wide
    or more. The floating bar is a floating toolbar, 64dp tall and round at both ends, in the
    surface's color or, with *Floating bar colors* set to *Vibrant*, the accent's.
  - **The floating button** takes the primary, secondary, or tertiary container color with its
    own icon color, at 56dp or, where *Medium* is chosen, 80dp. The floating bar still sizes a
    button beside it to itself. **More actions** on the button are Material's floating button
    menu: the button shows a plus, whatever its own action is, and the menu is closed until the
    button is tapped, when the actions rise above it as labeled pills one after another and the
    plus turns into a close icon. What the button itself did is the item nearest it. Choosing an
    item closes the menu, and so does a tap anywhere else. *Menu opens on tap* turned off keeps
    the pills always shown, as the actions always were, and the button keeps its own action's
    icon.
  - **Buttons change shape when pressed**: the header's buttons and those under a post squeeze
    from round toward a rounded square under the finger, and spring back, on Material's springs.
  - **Votes** are a connected button group in every view: the up and down arrows joined, 2dp
    apart, with their inner corners tightening as one is pressed and rounding fully once its vote
    is cast, filled the moment it is tapped. Sync's own vote flash is not drawn over them.
  - **Sheets and menus** are rounded 28dp at the top on Material's low container color, with its
    32 by 4dp handle, and their rows are one segmented group, the chosen row a pill. A list to
    choose one thing from, such as Change view, is grouped the same way, and a sheet's buttons
    are pills. The search panel's results are grouped under their headings, without the lines
    Sync draws between them. A dragged action on *More actions* stands on a raised container.
    **Dialogs** are rounded 28dp on the high container color, and the account switcher's rows
    are two groups, the accounts and then Profile with Settings.
  - **Editing actions**: the three dots on *More actions*, on the feed and in a thread, open a
    sheet of every action with its icon and a switch, rather than Sync's menu of checkboxes. The
    shown actions have a handle to drag them into order, and *Reset order* is at the foot. What
    each switch does is still Sync's, and the sheet's grid follows at once.
  - **Menus as dropdowns** (on the Style page, held on while Expressive's *Use the style's
    choices* is on, and available in Stock and Glass too): every one of Sync's sheets that is a
    list to choose from drops down from the button pressed: *Change view* (with *Customize view*
    at its foot), a post's and a comment's menus, *Copy*, *Share*, the inbox's filter, the flair
    list, a settings list, *More actions*, and the rest. A menu chosen from another menu drops from
    the row chosen. A list that loads from Reddit opens once it has. Confirmations, boxes to type
    in, searchable lists, and the Explore panel stay sheets. A menu opened from a button in the
    toolbar, such as the sort or
    *More actions*, drops down from that button as Material's menu, with the chosen sort a pill,
    rather than as a sheet from the top of the screen. **Every sort does the same, wherever it is
    opened**: the feed's sort chip, *Sort posts* on the bottom bar, the side bar, or the floating
    button, and *Sort* on the comment navigation bar each open the sort as a dropdown from the
    button pressed, rather than as a sheet from the foot of the screen; Top and Controversial
    open their time spans in the same place. A post's menu, opened from its chevron,
    drops down from the chevron the same way, its sections split by dividers. A menu grows open
    from its button and fades as it closes, and Back closes it. Every choice is still Sync's own:
    Top's arrow opens its spans as a menu of their own. In Stock and Glass the toolbar's menus and
    every sort drop down the same way, drawn in Sync's own colors or on a pane of glass; a card's
    chevron keeps its sheet there, since the split button it drops from is Expressive's.
  - **Views**: each of Sync's six views has its own switch, and restyles that view where it
    stands, so none, some, or all of them can be changed. **List** and **Compact** draw each post
    as a rounded row on the container color, List's thumbnail running the row's full height. **Smaller cards** are rounded and flat, the
    thumbnail rounded inside. In all three, the buttons that open under a post are a connected
    group, lined up with the row. **Cards** and **Small cards** are rounded 24dp and 20dp, the picture
    inset and rounded inside, and under each post the arrows as a connected group with the score
    between them, the comment count as a pill that opens the thread, then save and the menu as a
    split button, the menu's dots a chevron that turns over while the menu is open. **Slides**
    draw the votes as the same group of up, score, and down, the comment count as a pill, and save and the menu as the same split
    button, and swipe mode's buttons as a floating toolbar; *Rounded slides*, on by default, makes
    each slide a rounded card set in from the edges. *The post in a thread* gives the post
    at the top of a thread those controls too. A cast vote's arrow takes the color made for the
    fill behind it.
  - **Comments**: each thread is a group of rows, as the settings are, each comment a segment 2dp
    from the next and the thread's ends rounded. A comment's highlight keeps to its segment, and
    its actions are a connected button group under it, a cast vote's segment filled. With
    **Stepped replies**, on unless turned off, a reply's row starts further in than the comment it
    answers, in place of Sync's lines down the side. **Join replies**, off unless turned on, draws
    each thread as one block with a fine line between its comments, as Glass does: stepped, the
    block steps in with each reply and each line starts where the comment's words do; otherwise
    each line starts at the reply's indent line. A comment's
    words have 16dp of room inside it whichever of Sync's *Padding style* is chosen. **Inbox** draws each message as a rounded
    card, and a profile's comments are drawn as that view's posts are.
  - **Writing a post**: the title and text, the subreddit, and the switches are three groups, as
    the settings are, without the lines between them, and the formatting buttons are a floating
    toolbar inside the first. A reply's formatting buttons are the same toolbar, and a new
    message's recipient and subject are a group of two.
  - **Settings** draw each category as a group of rows, as in Android 16's own settings, each row
    with room above and below its words at any font size, and the callouts at the top as wide as
    the groups.
  - **Status bar and navigation bar**: the strip under the status bar, once a page scrolls under
    it, takes Material's scrolled color rather than Sync's gray, and the navigation bar takes the
    page's color wherever no bottom bar sits above it, so the
    settings, the inbox, and a thread no longer end in a band of another color, and a post opened
    beside the feed is rounded at the corners facing it. Under a bottom bar it takes the bar's own
    color, so it follows a switch between light and dark at once, and in an album it takes the
    picture's color, as a single picture's viewer does. In tablet mode both panes run to the
    foot of the screen with the side bar docked as well as floating.
  - **Loading** shows Material's loading indicator, a shape that morphs through seven shapes as
    it turns, in pull to refresh's circle, in the viewer and the album, while a picture is held
    to peek at it, in Saved, and in a sheet loading its list. *Wavy progress* draws a download's
    progress in the viewer as a wave around the ring, and a web page's loading bar as a wave
    along the line.
  - **Emphasized type** draws settings and sheet headings, and a feed's large title, a weight
    heavier.
  - **The pane handle**, in tablet mode, is Material's: a bar 4 by 48dp that grows to 12 by 52dp
    as it is held, with a 24dp gap between the panes.
  - *Sort as a split button* parts the sort chip's arrow from its words,
    *Viewer controls* draws a video's position as Material's slider, just above the buttons and
    lined up with them, the viewer's buttons as icon buttons that change shape when pressed and
    floating over the picture with no panel, and its details as a rounded panel that fades in as
    they are pulled up, with the buttons set in from its edges, *Wavy video position*, off by
    default, draws the part of a video played as a wave that moves as it plays, *Rounded banner*
    sets a subreddit's banner in from the edges with rounded ends,
    and *Shaped icons* draws subreddit icons, in the header and on a subreddit's About sheet, as
    Material's 9-sided cookie (Android 13 and later).

  **Use the style's choices**, on unless turned off, has the style draw Sync in Google Sans Flex, its
  icons in Material Symbols (rounded), and the floating bar round at both ends whatever the Fonts
  page, the Icons page, and the bar's *Shape* say. **Controls alike in every view** has a post's
  votes and comment count look the same in every view, where Sync draws a slide's with other
  icons, colors, and type than a card's: *Icons, colors, and type* (the default), *Icons only*,
  or *Off*, which leaves each view as Sync draws it. While it
  holds, those rows are faded and say the style sets them; nothing is written over them, so
  turning it off, or choosing another style, brings back what they were set to. The style's
  choices travel in a backup. Expressive and Glass can each be applied without the other: the
  Style page lists whichever styles are in the build.

#### Text

- <a name="keep-the-links-in-the-text-of-a-post"></a>**Keep the links in the text of a post** ([read more](https://rashkash103.github.io/sync-up/patches/text/keep-the-links-in-the-text-of-a-post/)) — Sync renders the body shown under a post in
  full and then discards the result, drawing bare characters. Keeping it means quotes,
  emphasis, and links appear. Images are still discarded, so a feed loads no more than it
  did. A link in a post body in a feed becomes tappable, so tapping directly on one opens
  the link rather than the post.
- <a name="copy-the-text-of-any-post"></a>**Copy the text of any post** ([read more](https://rashkash103.github.io/sync-up/patches/text/copy-the-text-of-any-post/)) — A picture or link post
  can have text written under it, and Sync's *Copy...* menu offered *Copy selftext* only on a
  text post, so that text could not be copied at all. It is offered on any post that has text,
  beside *Copy link*.
- <a name="make-an-address-in-a-post-tappable"></a>**Make an address in a post tappable** ([read more](https://rashkash103.github.io/sync-up/patches/text/make-an-address-in-a-post-tappable/)) — Sync turns a bare address into a link only where
  it recognizes the host, which is Reddit, Imgur and a couple besides. Any address in a
  post body is written as a link instead. An address already written as a link is left
  alone.
- <a name="fix-a-superscript-holding-brackets"></a>**Fix a superscript holding brackets** ([read more](https://rashkash103.github.io/sync-up/patches/text/fix-a-superscript-holding-brackets/)) — Sync's markdown reads a backslash escape correctly
  everywhere except inside a superscript, where `^(\[2\])` comes out as `\2])`: the bracket
  eaten, its backslash kept, and the superscript's own closing parenthesis left among the words.
  Wikipedia's citation markers are written exactly that way and carry a link besides, so a post
  quoting an article reads as though part of the sentence had been lost. The backslash is taken
  off a bracket that sits inside a superscript, which is the one pair Sync draws correctly
  without it, and the marker is then drawn as a small raised `[2]` as it should be. Every other
  escape is left exactly as written: letting an asterisk out would ask for emphasis where the
  writer asked for an asterisk.

- <a name="show-polls"></a>**Show polls** ([read more](https://rashkash103.github.io/sync-up/patches/text/show-polls/)) — Reddit answers a poll post with the options, what each has been given,
  when voting closes, and which one you chose. Sync has never read any of it, so a poll arrives
  as a post with an empty body and is drawn as nothing at all. The options are written under the
  body instead, each with a bar across the width of the post showing its share, its percentage
  and count set against the right-hand end, and a heading saying how many have voted, with when
  voting closes (or that it already has) against the right. Your own answer is set in bold,
  its bar filled harder, ringed, and ticked. The bars are drawn rather than written, so they
  follow whatever theme you are on and reach the full width of the column on a phone, a tablet
  or an unfolded foldable alike.

  A poll still keeping its results back is drawn exactly the same way, with the bars empty and
  no figures beside them, so the two read as one thing in two states rather than as two
  different screens. Reddit gives the running total even then, so the heading still says how
  many have answered.

  In a feed, where there is no room to draw any of it, the row says how many have voted and when
  it closes, with the choices run together underneath — *rice · bread · chicken · other* — rather
  than the first option's words sitting on their own. Where the results are out each choice
  carries its share, so the row reads *Red 28% · Blue 24% · Yellow 20% · Green 28%*. Reddit's own
  *View Poll* link is kept under the post, where it is the way to vote, and left out of the row,
  where it only repeats the line beneath it.

  Counts are not always there to show. Reddit keeps a running poll's results back until you have
  voted, and leaves the numbers out of its answer rather than sending zeroes, so the block says
  so plainly instead of guessing. Once the poll closes, or once you have voted, the numbers
  arrive and are drawn.

  **Voting still happens on Reddit.** The public API has no way to cast a poll vote: it can
  create a poll and work the arrows beside a post, and that is all. Reddit writes its own *View Poll* link into the body of every poll, and Sync already
  routes that one link out to the browser; it is left exactly where it was, and a poll that
  arrives without one is given a link of the same shape. Tapping it opens the real poll, where
  you can vote.
- <a name="tidy-interactive-posts"></a>**Tidy interactive posts** ([read more](https://rashkash103.github.io/sync-up/patches/text/tidy-interactive-posts/)) — A game or another
  interactive post is a program that runs inside Reddit's own app, and none of it reaches the
  API: the post carries no media and no data of any kind. What does arrive is the *text
  fallback*, which the developer writes themselves to say how the post should read where it
  cannot run, so those words are the author's own and are kept. What Reddit staples underneath
  them, two lines about old Reddit not supporting the post, is replaced by one line saying what
  it is, with a link that opens the post in a browser.

- <a name="translate-posts-and-comments"></a>**Translate posts and comments** ([read more](https://rashkash103.github.io/sync-up/patches/text/translate-posts-and-comments/)) — Translates a post or a comment where it stands, in place
  of the text rather than under it. Everything about it is set up under *Translation* in Sync's
  own settings, and nothing is translated until asked for.
  - **Where it is offered.** Sync's own translation is a paid feature that also waits on a flag
    it is no longer given, so its *Translate* entries never appear. Both questions are answered
    from the setting instead, and only where they are asked about translating; the rest of the
    app is untouched.
  - **On this device by default.** ML Kit translates without sending the text anywhere, using a
    model fetched the first time a pair of languages is asked for. The first translation into a
    new language waits on a few megabytes; the rest are quick.
  - **DeepL and Google Cloud** translate through a key of your own, entered in the same
    settings. Every run of words in a post goes in one request rather than one each. DeepL's
    remaining allowance is shown against the key, and what it is told about how to translate is
    sent only for the languages that accept it. Neither is used unless chosen. The keys are
    kept apart from Sync's own settings, so a backup never carries them.
  - **Any post with words in it**, from a feed or from the comments screen, and a post's title
    as well as its body. Sync itself offers this only for a post with a body, opened from the
    comments screen.
  - **A button in the row under a comment**, beside reply and the rest. Sync has no such button:
    its own translating is offered from the menu at the top of a thread and from a comment's own
    menu. This one is made as each comment is drawn and themed as one of the app's own buttons,
    and the row is left exactly as it was where translation is turned off.
  - **What was written is kept**, so asking a second time puts the original back; the entry
    says *Untranslate* while it would. The line under
    the author says which language it is being read from while it stands translated, beside the
    note about restored text where a comment is both. The note is checked against what the post
    says rather than remembered from when it was asked for, so a thread read again from Reddit
    (which quietly undoes a translation) does not leave it claiming otherwise.
  - **Markdown survives.** Sync translates the text as it is drawn, so links come back as their
    own words and the paragraphs run together. Here the text as written is translated, a line at
    a time, with everything that is not language (where a link points, an address, the name of
    a subreddit or a person, code, emotes, spoilers, and the marks that make text bold or
    italic) held out of the translation and put back after. Where a service does not give one
    of those back, that line is translated again in pieces, which reads less well and cannot
    break a link.
  - **A whole thread, or one conversation in it.** Sync's own *Translate all* is taken over so
    that it translates the way everything else here does, and a comment's menu offers the
    conversation under it. Each comment's language is judged on its own, since a thread holds
    several; one whose language cannot be told is left alone and counted, and asking about that
    one on its own offers to choose a language. A thread asked for whole keeps up: what loads
    into it afterwards is translated as it arrives.
  - **DeepL is told what a comment is answering** — the post, or the post and the comments above
    it, as the setting says. It translates against that without translating it, which is what a
    reply that is a fragment needs. Nothing is sent for a post, which answers nothing.
  - Translations are kept for as long as the setting says, so reading a thread again does not
    pay for it twice. What is being kept, and clearing it, are in the same settings.

#### Privacy

- <a name="lock-an-account-with-a-pin"></a>**Lock an account with a PIN** ([read more](https://rashkash103.github.io/sync-up/patches/privacy/lock-an-account-with-a-pin/)) — Sync locks an account with a fingerprint and nothing else,
  which is of no use where someone else's finger opens the same phone. This adds a PIN to the
  Security settings, asked for at the two places Sync asks for a fingerprint: choosing an account
  and acting on one. It is another thing to pass rather than a replacement, so the two settings
  together say what is asked for: neither set asks nothing, Sync's alone asks for a fingerprint,
  a PIN alone asks for the PIN, and both ask for the fingerprint and then the PIN. A PIN belongs
  to one account, so each can have its own or none. It is kept as a salted hash rather than as
  itself; four digits will not survive someone determined who already has the file, but they
  should not be sitting there in the open either, and it is kept out of Sync's Backup file for
  the same reason.

  Two rows sit beside it. **Ask for the PIN whenever Sync opens** asks for the PIN when the app is opened, not only
  when accounts change. Without it, the account already open when you launch Sync is not behind
  the PIN at all, which is the hole Sync's own login lock fills for fingerprints. **When a PIN
  and a fingerprint are both set** chooses between asking for both, which is the default, and
  asking for either: with *either*, Sync's own fingerprint prompt stands down and the
  fingerprint is offered on the same screen as the PIN, so there is one way in rather than two
  prompts in a row. That row is faded until there are two locks for it to choose between, and
  follows Sync's own switches as they are turned on and off.

  The lock on the way in goes **over** a screen the app has already built, opaque and full
  screen so that nothing shows through, rather than stopping the app before it builds one.
  Stopping it is what Sync's own login lock does and it cannot be copied: an activity stopped
  before it sets a content view has no window of its own, so the prompt becomes the only window
  the app has, and the moment it goes (which on a foldable happens merely by opening the phone),
  the app has none at all and stops answering touches until it is force stopped. Sync gets
  away with it because a fingerprint prompt belongs to the system. The cost of doing it this way
  round is that a lock which cannot be drawn leaves the app open rather than shut, which is the
  right way round for something that can otherwise brick it.

- <a name="hidden-previews"></a>**Hidden previews** ([read more](https://rashkash103.github.io/sync-up/patches/privacy/hidden-previews/)) — Where Sync's *Hide all NSFW previews* or
  *Selectively hide NSFW previews* is on, Sync covers the preview with a solid color.
  *Settings > Filters > Hidden previews* can draw a blur of the picture instead (Android 12 and
  later), so the post still reads as a picture, and **Hide spoiler previews too** hides a post
  marked as a spoiler the same way, which Sync never did. **Tap a hidden preview to show it**
  (off by default) makes the first tap uncover the picture where it is, and the next open it;
  the picture stays shown until the app is closed. Sync shows a hidden post's picture whole once
  the post is opened; **Keep it hidden in the post too** (off by default) covers it there as well. A solid color is the default, and
  below Android 12 it is what is drawn either way.

#### Advanced

- <a name="back-up-every-setting"></a>**Back up every setting** ([read more](https://rashkash103.github.io/sync-up/patches/advanced/backups/back-up-every-setting/)) — Applied by default. A backup Sync writes
  holds only the settings you have changed: one left at its default was never written down, so
  it is not in the file. Sync's *Restore from backup* then adds what the file holds to what is
  already there, so a setting the backup does not mention keeps whatever the copy being restored
  into had. Restoring your backup into a copy that had been set up differently therefore leaves
  part of that setup behind, with nothing to say which part.

  This writes every setting into the backup, the untouched ones at the default Sync itself reads
  them with, so restoring it puts back exactly what was backed up. It applies to *Backup now* and
  to [Back up settings automatically](#back-up-settings-automatically) alike. The defaults are
  read out of Sync's own code when the app is patched rather than off its settings screens,
  which disagree with the code in places.

  **Older backups restore as they always have.** Restoring is left exactly as it was, so a
  backup written before this, or by Sync on its own, still adds what it holds and leaves the rest
  alone.

  A few things are left out on purpose. The base font size and tablet mode default differently
  on a phone and on a tablet, so a phone's answer is not carried onto a tablet; they travel, as
  before, once you have set them. Hints that say whether something has been shown yet are not
  settings and are not written. And what Sync's own backup keeps out (your account name, the
  token you are signed in with, and the rest) stays out.
- <a name="back-up-settings-automatically"></a>**Back up settings automatically** ([read more](https://rashkash103.github.io/sync-up/patches/advanced/backups/back-up-settings-automatically/)) — Applied by default, and **off until you turn
  it on** under Settings > Backup. Sync already writes a backup of your settings when you tap
  *Backup now*: a dated file in a folder you chose, which its own *Restore from backup* reads
  back. The one thing it has never had is anything to press that button for you, which is all
  this adds.

  The file is Sync's own, written the way Sync writes it. The same folder, the same
  `sync_backup_<date>.txt` name, the same JSON, and the same rule about what a backup may
  carry. That rule is asked of the app rather than copied, so your account name, your purchase
  token, the cached subreddit icons, and the device's last known position stay out of it exactly
  as they do today. A backup this writes is listed beside the ones you made by hand and restores
  the same way.

  **Where it ends up is where you put it.** If the folder you picked is one your cloud app keeps
  in step (Drive, OneDrive, Dropbox, Nextcloud, or anything with a document provider), your
  backups leave the device with it, and nothing has to be registered, signed into, or trusted
  here. If it is an ordinary folder, they stay on the phone. Either way the choice was made on
  Sync's own screen and nothing here moves it.

  Choose how often, from every day to every month. A backup is written when Sync is next opened
  after that long has passed, so a phone left alone for a fortnight writes one the next time it
  is used rather than catching up with a fortnight's worth. **Each account is counted
  separately**, because Sync keeps its settings per account and a backup is one account's
  settings.

  *How many to keep* defaults to keeping them all, and nothing is ever deleted until you say
  otherwise: the folder is yours and may hold other things. Where you do name a number, only
  files named exactly as Sync names a backup are considered, and the oldest go first.
- <a name="back-up-settings-to-s3"></a>**Back up settings to S3** ([read more](https://rashkash103.github.io/sync-up/patches/advanced/backups/back-up-settings-to-s3/)) — Applied by default, and does
  nothing until it is set up. Sends Sync's settings backup to a bucket in S3-compatible storage
  (Amazon S3, Cloudflare R2, Backblaze B2, Wasabi, a [Garage](https://garagehq.deuxfleurs.fr)
  server you run, or anything else that speaks S3) and restores from there, on this phone or
  another. **The setup guide is [docs/help/s3-backups.md](docs/help/s3-backups.md)**, and the
  same guide opens inside Sync from *How to set this up* at the top of the rows. Only Garage has
  been tested; the guide says so beside every other provider.

  The rows are under Settings > Backup, after the automatic backups: the connection, *Test the
  connection*, *Back up to S3 now*, *Restore from S3*, and *Send automatically*, which sends each
  automatic backup to the bucket as well as, or instead of, the folder. What is sent is exactly
  the file Sync's own *Backup now* writes, so one taken out of the bucket by hand restores through
  Sync's own *Restore from backup* too, unless it was encrypted. A restore from the bucket merges
  the way Sync's does and ends on Sync's own *Settings restored*, so older backups restore as
  they always have. *How many to keep* applies to the bucket too, and only ever takes away your
  own account's oldest.

  **Set an encryption passphrase and each backup is encrypted on the phone before it is sent**
  (AES-256-GCM, with the key worked out from the passphrase), so the storage only ever holds what
  nobody can read without it. A backup cannot be restored without its passphrase.

  **The keys never travel and are never shown.** Anything typed in the app is kept in a file of
  this bundle's own, which Sync's Backup never writes out, and the access key, the secret, and
  the passphrase only ever say *Set* once saved.

  **Everything can also be given while patching**, for whoever patches the app for a group:
  - The endpoint, region, bucket, folder, addressing, keys, and passphrase are each an option. Left
    empty, they are set in the app instead. Given, they are what the app uses until somebody
    types something else in, and the sensitive ones are only ever described as *Set while
    patching*; they can be replaced in the app but never read back out of it.
  - **Lock the S3 settings** (off by default) stops any of them being changed in the app, so
    nobody can point the backups somewhere else. It only takes effect where an endpoint, a bucket,
    and both keys were given.
  - **Restore only your own account's backups** (off by default) offers each account only the
    backups it made. Each account's backups are kept in a folder of their own either way; with
    this off, any account can restore any of them. Everyone shares the one key, so this keeps
    accounts apart in the app, not in the bucket.

  **Anything given while patching is written into the APK**, where anyone with the file can read
  it, and into the options file used to patch it. Use a key that can only reach this one bucket,
  as the guide shows for each provider, and do not share the APK.
- <a name="clone-sync-app"></a>**Clone Sync app** ([read more](https://rashkash103.github.io/sync-up/patches/advanced/clone-sync-app/)) — Off by default. Changes the package name so the app can be installed
  more than once, with `.morphe` appended unless the `Package name` option says otherwise, and
  optionally gives the clone a name of its own through `App name` so the two can be told apart on
  the home screen. Use this rather than the universal `Clone app` patch, and select only one of
  the two: this one is derived from it and differs in what makes a clone of *this* app actually
  work.

  Two installed apps may not declare the same content provider, so the second install is simply
  refused unless the providers are renamed, which is what `Update providers` does. But Sync does
  not ask Android what its own providers are called: it writes the addresses down as whole
  strings, seventy-odd of them, every `content://…provider.RedditProvider/…` it reads or writes a
  post through plus the file provider a shared picture goes to. Renaming the providers and
  leaving those alone points the whole app at something that is not installed, and the app comes
  up unable to read or write anything, measured as `Failed to find provider info` with
  `IllegalArgumentException: Unknown URI` behind it. This patch rewrites those strings to match,
  so the two halves agree and `Update providers` can be left on.

  With `Update providers` off the app's code is left untouched, byte for byte, and the clone is
  the same as one made by any other clone patch: installable only where nothing else already
  holds Sync's provider.
- <a name="enable-android-debugging"></a>**Enable Android debugging** ([read more](https://rashkash103.github.io/sync-up/patches/advanced/enable-android-debugging/)) — Inherited from upstream, off by default, and applies to any
  app rather than to Sync alone. It slows the app down and is only useful when debugging it.

## 🚀 Getting started

1. Install [Morphe Manager](https://morphe.software/) and switch it to advanced/expert mode.
2. Click [this link](https://morphe.software/add-source?github=RashKash103/sync-up) to add
   this patch source to Morphe Manager.
3. Get the APK for Sync for Reddit. APKM bundles (aka split APKs) also work.
   * Use the last released version, `v23.06.30-13:39`, of the free app
     (`com.laurencedawson.reddit_sync`). That is the only build these patches are written for.
     The Pro and Dev packages are not supported: every patch here was written against the free
     build's bytecode, and the paid builds are obfuscated separately, so little of it would
     apply. If you have one of them and want it supported, open an issue; it needs somebody
     with that APK to test against.
4. Select the patches you want, then patch.
   * You will need an OAuth client ID from https://www.reddit.com/prefs/apps/. Reddit is no
     longer issuing new ones without an approval process that usually ends in denial, so see
     [What if I don't have a client ID?](#what-if-i-dont-have-a-client-id) below.
   * The `Spoof client` options may all be left empty and filled in on the device instead, under
     Settings > Everything else > Sync Up client. The app asks for the client ID during its own
     setup when the build was given none.
   * Make sure the redirect URI in the `Spoof client` options and on
     https://www.reddit.com/prefs/apps/ match exactly.
5. Once patching is complete, install the app and set it up as usual.

### Uploading pictures

Attaching a picture to a post or a comment uploads it to Imgur, and Sync identifies itself with
a client ID shared by every copy of the app. That ID has long since spent its daily allowance
(Imgur answers an upload with `x-ratelimit-clientremaining: 0`), so the upload fails and Sync
says *Failed to upload image*. Everything else about Imgur, including viewing and opening links,
is unaffected.

**Making a picture post needs no key at all.** `Post a picture to Reddit` uploads it to Reddit,
which hosts pictures itself, using the account you are already signed in with. The post ends up
on `i.redd.it` exactly as one made in Reddit's own app does.

**Putting a picture inside a comment or inside the body of a post needs no key either.** The
same patch covers it. Reddit will hold an uploaded picture but does not publish it until
something claims it, so there is no address to write into a comment; the comment is sent as rich
text instead, which is how Reddit's own app does it. A subreddit can switch media in comments
off, and where one has, Sync says so rather than failing silently.

Imgur is still what the app falls back to where Reddit cannot be reached, and registering your
own Imgur ID is free, takes a minute, and gives you the full allowance to yourself:

1. Go to https://api.imgur.com/oauth2/addclient while signed in to Imgur.
2. Pick any name, and choose **OAuth 2 authorization without a callback URL**.
3. Copy the **Client ID**: fifteen hex characters, no secret needed.
4. Put it in the `Imgur client ID` option of the `Spoof client` patch and repatch.

Left alone, the option keeps Sync's own ID, and the Imgur fallback keeps failing. No working ID is shipped
in the bundle, for the same reason the Reddit one is not: a shared credential is scraped and
revoked, and then it works for nobody.

### What if I don't have a client ID?

You can use the client ID from another working third-party Reddit app (sadly not the official
one). RedReader is the one to use: they have a deal with Reddit to use the API for free for
accessibility reasons. The same steps work with other apps, but then that app's developer pays
for the API calls you make, which is not recommended.

1. Install RedReader from the Play Store and log in with it.
2. After you log in you should get an email titled `You've authorized a new app in your Reddit
   account`. Look for `App ID:` in that email and note the random looking string.
   * You can uninstall RedReader afterwards.
3. In Morphe Manager, set these values for the `Spoof client` patch. Make sure there are no
   extra spaces or trailing slashes.
   * `OAuth client ID` — the random looking string from the email.
   * `Redirect URI` — `redreader://rr_oauth_redir` (or the matching value if you took the
     client ID from a different app).
   * `User agent` — `org.quantumbadger.redreader/1.25.1`. Ignore the description that says
     what the user agent format should be.
4. Select your other patches and patch as normal.

The client ID is not shipped inside the patch on purpose: it would end up scraped, revoked,
and broken for everyone.

### Resolving login problems

**I cannot select the username/password fields on the login page — my keyboard pops up and
disappears again.**
Switch your phone to landscape mode. There is a cookie banner that needs to be dismissed, but
it is bugged and only shows up in landscape.

**I get `{}` or `Error: Invalid request to Oauth API`.**
Your redirect URI is probably wrong. It has to match exactly between the patch options and
your Reddit app at https://www.reddit.com/prefs/apps/. Do not add a trailing `/`.

**Reddit says my username/password are invalid even though they are correct.**
Reddit does not like the network you are logging in from (corporate/work network, country with
banned IP ranges, etc). Try a VPN or cellular data. Restarting your phone, clearing Chrome
cookies, clearing app data for Android System WebView, or updating Android System WebView can
also help.

**I cannot hit Accept on the Authorize screen.**
Change your Reddit site language to English. This screen is reported not to work otherwise.

**I still get 403 Blocked.**
A garbage user agent eventually gets blocked by Reddit. Reddit also blocks any mention of
`rubenmayayo`, and other substrings such as `isfun` are known to trigger blocks.

**I get 401 when I open the app.**
You probably created a web app instead of an installed app. Delete it, create an installed app,
and repatch with the new client ID. Also, do not use autofill when logging into Reddit. Type
or paste your password manually.

**I get 400 Bad Request while logged in.**
Log out and back in, or uninstall the app (back up your settings first) and reinstall it.

**I get a `null: null` error when I open the app.**
Your client ID is incorrect. Check that you copied it correctly.

## 🛠️ Building locally

1. Set up a GitHub PAT as described in the
   [Morphe Patcher setup docs](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md#-prepare-the-environment).
   The build resolves the Morphe Gradle plugin and libraries from GitHub Packages.
2. Run `./gradlew buildAndroid` (JDK 21).
3. The bundle is written to `patches/build/libs/patches-*.mpp`. Apply it with
   [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager like any
   other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more.

### 🧪 Testing against a real APK

`test/test_all_apks.py` rebuilds the bundle, downloads the latest
[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop), and patches every APK you drop into
`test/`:

```sh
cp ~/Downloads/sync-for-reddit.apk test/
uv run test/test_all_apks.py
```

Patch options are read from `test/config.json` if it exists (Morphe options file format);
without it, the patches run with their defaults, which means `Spoof client` will fail its
required `client-id` option. `test/config.json` and `test/output/` are gitignored.

## 🧑‍💻 Development

- **Make all changes on the `dev` branch.** `main` holds stable releases.
- Use [semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index)
  messages. In practice three types are enough:
  - `feat: Added a new feature` — minor release
  - `fix: Some problem now fixed` — patch release
  - `chore: Change you do not want in the user facing changelog` — no release
- `fix:` and `feat:` commits on `dev` publish a pre-release automatically. Users can opt into
  those by enabling `pre-release` for this source in Morphe Manager.
- When `dev` is ready for a stable release, merge it into `main` (merge, do not squash).
- Releases are handled entirely by [release.yml](.github/workflows/release.yml) and
  [.releaserc](.releaserc). Do not create releases by hand.
- Never edit the generated files by hand: `CHANGELOG.md`, `patches-list.json`,
  `patches-bundle.json`, and the patches list section of this README.

[CLAUDE.md](CLAUDE.md) documents the repository layout and conventions in more detail.

### 📙 Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## ☕ Support

Sync Up is free. If it's useful to you and you'd like to say thanks,
you can [buy me a coffee on Ko-fi](https://ko-fi.com/rkashem).

## 📜 License

Sync Up is licensed under the [GNU General Public License v3.0](LICENSE).

Sync Up is a derivative work of Patcheddit, which is itself derived from Morphe. Both carry
additional conditions under GPLv3 Section 7 that are inherited by this project and reproduced
in full in the [NOTICE](NOTICE) file:

- **Attribution (7b).** Any application or derivative work that uses this code must display an
  easily accessible, user-facing message with the exact wording:

  > This app uses code from Patcheddit. To learn more, visit https://reddit.com/r/patcheddit

  and

  > This app uses code from Morphe. To learn more, visit http://morphe.software

- **Name restriction (7c).** The names **"Patcheddit"** and **"Morphe"** may not be used as the
  identity of derivative works. Sync Up is an independent project and is not authored by,
  affiliated with, or endorsed by either project; it is merely compatible with Morphe and
  derived from Patcheddit.

Sync Up adds no further conditions of its own under Section 7.

Two patches carry other people's work under their own licenses, and each puts the license in
the app beside what it adds:

- **Fonts** adds [Inter](https://github.com/rsms/inter),
  [Geist](https://github.com/vercel/geist-font), [Figtree](https://github.com/erikdkennedy/figtree),
  [Manrope](https://github.com/googlefonts/manrope),
  [Plus Jakarta Sans](https://github.com/tokotype/PlusJakartaSans),
  [Nunito](https://github.com/googlefonts/nunito), [Lora](https://github.com/cyrealtype/Lora-Cyrillic),
  [Atkinson Hyperlegible Next](https://github.com/googlefonts/atkinson-hyperlegible-next),
  [Space Grotesk](https://github.com/floriankarsten/space-grotesk),
  [Lexend](https://github.com/googlefonts/lexend),
  [Shantell Sans](https://github.com/arrowtype/shantell-sans),
  [Fredoka](https://github.com/hafontia-zz/Fredoka),
  [Caveat](https://github.com/googlefonts/caveat),
  [Pixelify Sans](https://github.com/eifetx/Pixelify-Sans),
  [Playpen Sans](https://github.com/TypeTogether/Playpen-Sans),
  [Patrick Hand](https://github.com/google/fonts/tree/main/ofl/patrickhand), and
  [Google Sans Flex](https://github.com/googlefonts/googlesans-flex), each under the
  [SIL Open Font License 1.1](patches/src/main/resources/sync_up_fonts/inter-OFL.txt), with its
  own license beside it, taken from the [Google Fonts](https://github.com/google/fonts)
  repository. Each but Lora and Google Sans Flex is scaled to take the room Sync's own font does,
  which the license allows since none of them reserves its name; Lora reserves its name, and
  Google Sans Flex's name is a Google trademark for the font as published, so both are
  unmodified. "Google Sans Flex" is a trademark of Google LLC, used here only to name the font.
- **Icon sets** draws [Tabler Icons](https://github.com/tabler/tabler-icons) under the
  [MIT License](patches/src/main/resources/icon_sets/tabler/LICENSE),
  [Lucide](https://github.com/lucide-icons/lucide) under the
  [ISC License](patches/src/main/resources/icon_sets/lucide/LICENSE),
  [Phosphor](https://github.com/phosphor-icons/core) under the
  [MIT License](patches/src/main/resources/icon_sets/phosphor/LICENSE),
  [Material Symbols](https://github.com/google/material-design-icons) under the
  [Apache License 2.0](patches/src/main/resources/icon_sets/material/LICENSE),
  [Material Design Icons](https://github.com/Templarian/MaterialDesign) under the
  [Apache License 2.0](patches/src/main/resources/icon_sets/mdi/LICENSE),
  [Heroicons](https://github.com/tailwindlabs/heroicons) under the
  [MIT License](patches/src/main/resources/icon_sets/heroicons/LICENSE),
  [Fluent UI System Icons](https://github.com/microsoft/fluentui-system-icons) under the
  [MIT License](patches/src/main/resources/icon_sets/fluent/LICENSE),
  [Bootstrap Icons](https://github.com/twbs/icons) under the
  [MIT License](patches/src/main/resources/icon_sets/bootstrap/LICENSE), and
  [Iconoir](https://github.com/iconoir-icons/iconoir) under the
  [MIT License](patches/src/main/resources/icon_sets/iconoir/LICENSE).

## 🙏 Credits

- [wchill](https://github.com/wchill) and the Patcheddit contributors, whose Sync for Reddit
  patches this project is built from.
- The [Morphe](https://github.com/MorpheApp) project, for the patcher, the patch library, and
  the tooling.
- [ReVanced](https://github.com/ReVanced), whose prior work both of the above build on.
- [Rinne414](https://github.com/Rinne414), whose MIT-licensed
  [SynthID-detector](https://github.com/Rinne414/SynthID-detector) *Label AI pictures* is a port
  of, patterns included.
