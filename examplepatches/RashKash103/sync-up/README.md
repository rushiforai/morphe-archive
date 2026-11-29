# 🔄🧩 Sync Up

> [!WARNING]
> **This project has been primarily driven by AI. Use it with caution.**
> The only patches that have been tested are the ones I use myself; everything
> else is unverified. Review the code before you run it, and expect rough edges.

[![Add to Morphe](https://img.shields.io/github/v/release/RashKash103/sync-up?sort=semver&display_name=tag&label=Add%20to%20Morphe&labelColor=1f1f26&color=6750a4&style=for-the-badge)](https://morphe.software/add-source?github=RashKash103/sync-up)

Morphe patches for [Sync for Reddit](https://play.google.com/store/apps/details?id=com.laurencedawson.reddit_sync).

Click the badge above to add this patch source to Morphe Manager. It always shows the
current release.

## ❓ About

Sync for Reddit was discontinued after Reddit's 2023 API pricing changes. Sync Up is a
Morphe compatible patch bundle that brings it back: it patches the app to use your own
OAuth client credentials and fixes a handful of things that broke along the way.

Sync Up started as a port of the Sync for Reddit patches from
[Patcheddit](https://github.com/wchill/patcheddit) by [wchill](https://github.com/wchill).
The initial import is a faithful copy of those patches, with the patches for the other
third party Reddit clients (Boost, RIF, Relay, BaconReader, Joey, Infinity+, Continuum,
Slide) and for Sync for Lemmy left out. Improvements specific to Sync for Reddit are made
here on top of that baseline.

If you use one of those other apps, use [Patcheddit](https://github.com/wchill/patcheddit)
directly — it is the upstream project and it supports all of them.

### How to use these patches

Add this patch source to Morphe Manager: https://morphe.software/add-source?github=RashKash103/sync-up

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.16.0](https://github.com/RashKash103/sync-up/releases/tag/v1.16.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;44 patches total
<details open>
<summary>📦 Sync for Reddit&nbsp;&nbsp;•&nbsp;&nbsp;43 patches</summary>
<br>

**🎯 Supported versions:**

| v23.06.30-13:39 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Add archive links to menus](#add-archive-links-to-menus) | Adds Wayback Machine and archive.today options to the menus behind a post and behind a link. |  |
| [Automatically undelete Imgur media](#automatically-undelete-imgur-media) | Loads Imgur images and videos that no longer exist from the Wayback Machine. |  |
| [Automatically undelete Reddit content](#automatically-undelete-reddit-content) | Restores the text of removed posts and comments, and the names of deleted authors, from Project Arctic Shift. |  |
| [Choose what the bottom bar shows](#choose-what-the-bottom-bar-shows) | Lets each item on the bottom navigation bar — Posts, Actions, Explore and Inbox — be left alone, taken off, or replaced with one of the actions from Sync's own actions sheet, and adds one further button beside them. Covers the navigation rail used in tablet mode as well. |  |
| [Clone Sync app](#clone-sync-app) | Changes the app package name so that the app can be installed more than once, with ".morphe" appended to it unless another name is given. Each cloned install needs a package name of its own. Use this rather than the universal "Clone app" patch, which leaves the app unable to read or write anything once its providers are renamed, and select only one of the two. | • Package name<br>• Update permissions<br>• Update providers<br>• App name |
| [Disable Sync for Lemmy bottom sheet](#disable-sync-for-lemmy-bottom-sheet) | Disables the bottom sheet at the startup that asks you to signup to "Sync for Lemmy". |  |
| [Disable ads](#disable-ads) | Removes the ads shown between posts. |  |
| [Fix /s/ links](#fix-s-links) | Opens Reddit's shortened /s/ share links in the app. |  |
| [Fix Imgur links](#fix-imgur-links) | Resolves Imgur links in the app instead of through Sync's proxy, which no longer exists. |  |
| [Fix Redgifs API](#fix-redgifs-api) | Fixes loading RedGifs media, which RedGifs otherwise refuses. |  |
| [Fix loading more comments](#fix-loading-more-comments) | Loads the comments behind a "view more" from the thread instead of the endpoint Reddit stopped answering. |  |
| [Fix opening albums](#fix-opening-albums) | Looks a post up through Reddit's thread endpoint instead of the one Reddit stopped answering, which is what an album is opened by. |  |
| [Fix post thumbnails](#fix-post-thumbnails) | Fixes loading post thumbnails by correcting their URLs. |  |
| [Fix revealing spoilers](#fix-revealing-spoilers) | Opens a spoiler where it sits when it is tapped, which Sync otherwise answers with "Missing post information". |  |
| [Fix the video position bar falling behind](#fix-the-video-position-bar-falling-behind) | Moves the position bar under a video straight to where the video has reached, instead of animating it there. The animation can be left unfinished for seconds at a time, which leaves the bar sitting still while the video plays on. |  |
| [Fix video downloads](#fix-video-downloads) | Fixes a bug in Sync's MPD parser resulting in only the audio-track being saved. |  |
| [Gestures for the video player](#gestures-for-the-video-player) | Double tap a video or GIF to play or pause it rather than zoom, drag sideways to seek, and drag up or down after a double tap for volume. |  |
| [Keep the links in the text of a post](#keep-the-links-in-the-text-of-a-post) | Keeps the formatting and links in the body shown under a post, which Sync otherwise discards. |  |
| [Keep transparency in a picture](#keep-transparency-in-a-picture) | Draws the transparent parts of a picture opened in the viewer as the background behind it rather than as white. |  |
| [Keep your place in a feed](#keep-your-place-in-a-feed) | Returns a feed to the post you were on rather than to the top, where posts have been cleared out of the cache while you were reading. |  |
| [Load threads whose text contains a dollar sign](#load-threads-whose-text-contains-a-dollar-sign) | Stops a thread failing to load when the text in it contains a dollar sign. |  |
| [Lock an account with a PIN](#lock-an-account-with-a-pin) | Adds a PIN to the Security settings that is asked for when an account is opened and, if you like, when the app is opened, beside or instead of Sync's fingerprint lock. |  |
| [Make an address in a post tappable](#make-an-address-in-a-post-tappable) | Draws a bare address in a post's body as a link. |  |
| [Modify login WebView](#modify-login-webview) | Modify the WebView used for logging into reddit to prevent login issues |  |
| [More actions on the floating button](#more-actions-on-the-floating-button) | Puts up to four of Sync's own actions beside the feed's floating button. |  |
| [Play a YouTube video where Sync's player cannot](#play-a-youtube-video-where-sync-s-player-cannot) | Plays the video in a web view when Sync's YouTube player fails to start, which it now always does: the player asks the official YouTube app for a service Google has removed. Covers the player in a link's sheet and the full screen one. |  |
| [Recover post thumbnails from the archive](#recover-post-thumbnails-from-the-archive) | Loads a post's thumbnail from the Wayback Machine when its Reddit preview has been purged. |  |
| [Redirect Gfycat links to RedGifs](#redirect-gfycat-links-to-redgifs) | Loads Gfycat links from RedGifs, including the autoplaying video Sync asks its own proxy for. |  |
| [Repair a gallery Reddit says has failed](#repair-a-gallery-reddit-says-has-failed) | Finds the pictures of a gallery that opens empty because Reddit marked them as failed, by asking i.redd.it for them, and leaves a gallery with nothing wrong untouched. |  |
| [Show a hidden profile from the archive](#show-a-hidden-profile-from-the-archive) | Fills in a profile from Project Arctic Shift when Reddit answers with nothing. |  |
| [Show a subreddit's banner on its feed](#show-a-subreddit-s-banner-on-its-feed) | Draws the banner a subreddit sets at the top of its posts, rather than only on its About page. |  |
| [Show media in a comment where it sits](#show-media-in-a-comment-where-it-sits) | Draws a link in a comment as the picture or video it points at rather than as a chip naming where it goes. |  |
| [Show polls](#show-polls) | Draws a poll's options, what each has been given, and when voting closes under the post, with a link out to vote. Sync otherwise shows a poll as an empty post. |  |
| [Show the feed while a post is swiped away](#show-the-feed-while-a-post-is-swiped-away) | Draws the screen behind a post as it is dragged aside, which is otherwise left black. |  |
| [Show videos posted in comments](#show-videos-posted-in-comments) | Draws a video posted in a comment in the comment, and plays it when tapped. |  |
| [Spoof client](#spoof-client) | Restores functionality of the app by using custom client ID. | • OAuth client ID<br>• Redirect URI<br>• User agent<br>• Imgur client ID |
| [Stack a link post's picture over its title in columns](#stack-a-link-post-s-picture-over-its-title-in-columns) | Draws a link post's picture across the top of its card with the title underneath where the feed is in more than one column, instead of beside the title in the width that is left over. |  |
| [Stop the toolbar menus closing the app](#stop-the-toolbar-menus-closing-the-app) | Keeps Sync open when the sort or overflow button in the toolbar is tapped, which closes it on some devices. |  |
| [Tidy interactive posts](#tidy-interactive-posts) | Replaces the notice Reddit leaves on a post Sync cannot draw — a game or another interactive post — with one line saying what it is and a link to open it. |  |
| [Translate posts and comments](#translate-posts-and-comments) | Translates a post or comment where it sits, on this device, through DeepL, or Google Cloud. |  |
| [Unblock Imgur](#unblock-imgur) | Loads Imgur pictures, videos, and albums another way where Imgur refuses the region, through DuckDuckGo's image proxy, a Rimgo instance, or a proxy of your own. Off until it is turned on under Settings > Redirects. |  |
| [Unlock Sync Ultra](#unlock-sync-ultra) | Turns on the Sync Ultra features that work on the device alone, and removes the offers to buy it. |  |
| [Use /user/ endpoint](#use-user-endpoint) | Replaces the deprecated /u profile endpoint with /user. |  |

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

#### Essentials

- <a name="spoof-client"></a>**Spoof client** — Replaces Sync's revoked OAuth credentials with your own client ID,
  redirect URI, and user agent. Nothing else works without this. See
  [Getting started](#-getting-started). Its `Imgur client ID` option is separate and optional;
  see [Uploading pictures to Imgur](#uploading-pictures-to-imgur). All four are optional and can
  also be set in the app, under Settings > Everything else > Sync Up client, which means a copy can
  be patched with none of them given and told afterwards — useful where whatever does the
  patching has no credentials of its own. Each row says whether it is reading what you typed or
  what the build was given, and offers a way back to the latter. Where no client ID is given at
  all, the app says so on the way in: as part of the setup on a first run, before there is any
  question of signing in, and as a notice afterwards that leads straight to the row.

  What the build was given is copied onto the device the first time the app runs, so patching
  again later without naming one keeps the ID already in use rather than emptying it. Where the
  new build names a different one, that is taken instead; anything you typed in the app always
  wins. None of the four, and no PIN, is written into Sync's Backup file — those are kept where a
  backup cannot reach them.

  The same screen gains two rows under *Credits*, naming this project and linking the
  repository. That is the only place in the app that says it has been patched at all; everywhere
  else reads as Sync's own. A row's icon, a credit line or the subtitle on the way in is left out
  rather than insisted on where the app is not laid out the way this expects, so nothing
  cosmetic can stop the app signing in.
- <a name="modify-login-webview"></a>**Modify login WebView** — Routes the login page through the extension so that signing in
  completes.
- <a name="fix-s-links"></a>**Fix /s/ links** — Reddit's shortened `/s/` share links resolve to a real thread rather
  than failing.
- <a name="use-user-endpoint"></a>**Use /user/ endpoint** — Profiles are fetched from `/user/`; the `/u/` form Sync used is
  no longer served.
- <a name="fix-opening-albums"></a>**Fix opening albums** — Reddit stopped answering `/api/info`, the endpoint Sync looks a post
  up by, and refuses `/by_id` beside it, so an album raised an error instead of opening. The
  post is read from its own thread, which publishes the same gallery, and the reply is cut back
  to the shape the old endpoint answered in. Ordinary listings were never affected.
- <a name="fix-loading-more-comments"></a>**Fix loading more comments** — Reddit stopped answering `/api/morechildren` as well, so a
  "view more" only ever raised an error. The comments behind it are read from the thread, where
  Reddit still serves any comment and everything hanging from it, and the reply is flattened the
  way the old endpoint answered. The comments already on screen are left out, so nothing is
  drawn twice. What is asked for is asked for the way Sync asks for it, author pictures
  included — Reddit only puts those in the answer when they are asked for, and Sync's parser
  takes a comment's picture from there and from nowhere else, so comments behind a "view more"
  were drawn with no picture beside the name until this asked as well.
- <a name="stop-the-toolbar-menus-closing-the-app"></a>**Stop the toolbar menus closing the app** — On some devices the app closed the moment the
  sort or overflow button in the toolbar was tapped. A menu opened from the toolbar is drawn
  hanging from under it rather than rising from the bottom, and to place it there Sync takes the
  behaviour off the sheet's layout parameters. Material's own edge-to-edge handling then asks
  that same sheet for its behaviour the first time the window hands it its insets, and where
  there is none it throws, on the main thread. Whether the insets reach the sheet at all depends
  on the device, which is why only some copies did this; the sort chip under the subreddit title
  never enters that mode and was never affected. This answers the one question Material asks and
  leaves its edge-to-edge work undone for a sheet that has no behaviour to find. Sync already
  leaves the navigation bar alone for those menus, so there is nothing of it to miss, and every
  other sheet still has its behaviour and is untouched.
- <a name="load-threads-whose-text-contains-a-dollar-sign"></a>**Load threads whose text contains a dollar sign** — Sync rewrites code blocks and links
  before drawing them and puts the matched text back as a replacement, where a dollar sign
  does not stand for itself. Text such as `${SYS_USER}` aborted the whole thread with
  "Error loading page".
- <a name="fix-revealing-spoilers"></a>**Fix revealing spoilers** — Tapping a spoiler opens it where it sits. Sync answers a tap by
  taking the markers out of the body it stores for the post and writing that back, which only
  runs for one kind of post and reads a body the markers have already been taken out of, so a
  tap said "Missing post information" instead. A spoiler is hidden by being painted in the
  colour it sits on, so the one tapped is remembered and that painting is skipped. Nothing is
  fetched, stored, or rewritten, and a spoiler closes again if the text is built afresh.
- <a name="unlock-sync-ultra"></a>**Unlock Sync Ultra** — Turns on the parts of Sync's subscription that need nothing but the
  device they run on, and takes away what can no longer be had.
  - **Website previews** in comments — including the picture beside them. Sync asks its own
    proxy for that picture and the proxy refuses everything now, so every preview but a video's
    came out as a broken image. The page is read instead and asked which picture it names for
    being quoted, which is what pages have carried in their head for years. What each page
    answers is remembered, so a thread full of links to one place asks it once.
  - **Reading text out of an image**, **tagging a user**,
    **following a link past Google's copy of a page**, **opening the app logged out**, and the
    joke-link bypass. Each still obeys its own setting; the patch only answers the questions
    asked before that setting is reached.
  - Those questions were three: whether the copy is paid for, whether a flag was turned on from
    afar, and — for several of them — whether the account reading it is one of the developer's
    own. The last two mean some of these were finished and then never given to anyone.
  - **What is left alone**: paints, tags, and settings kept on Sync's own servers, its cloud
    backup, and its own restoring of removed comments. Those need services that no longer
    answer, and a button that can only fail is worse than no button. Sync's own translating is
    replaced rather than unlocked — see *Translation* above.
  - The **Sync Ultra screen is removed** from settings, along with the cloud backup section that
    needed it and the offer to buy it in the account switcher.
- <a name="disable-ads"></a>**Disable ads**, <a name="disable-sync-for-lemmy-bottom-sheet"></a>**Disable Sync for Lemmy bottom sheet** — Removes the ads shown between
  posts, and the prompt to sign up to Sync for Lemmy at startup.

#### Media

- <a name="fix-redgifs-api"></a>**Fix Redgifs API** — RedGifs refuses Sync's requests as they stand; this makes them
  acceptable again.
- <a name="redirect-gfycat-links-to-redgifs"></a>**Redirect Gfycat links to RedGifs** — Gfycat shut down and its domains no longer resolve.
  Much of its content moved to RedGifs, and Gfycat links are answered from there. Content
  that did not move stays broken.
- <a name="fix-imgur-links"></a>**Fix Imgur links** — Sync resolves Imgur links through a proxy of its own that no longer
  exists. Those requests are answered in the app instead. An album that still exists is read
  from its own page; one that has gone is looked for in the archive, where only albums
  captured while Imgur still rendered the list into the page can be recovered.
- <a name="fix-post-thumbnails"></a>**Fix post thumbnails** — Corrects the thumbnail URLs Sync builds.
- <a name="fix-video-downloads"></a>**Fix video downloads** — Corrects Sync's MPD parser, which saved only the audio track.
- <a name="fix-the-video-position-bar-falling-behind"></a>**Fix the video position bar falling behind** — The bar under a video stops where it is
  while the video plays on and the clock beside it keeps counting, then jumps to catch up
  the seconds it sat out — a touch anywhere brings it back sooner. The viewer asks for a new
  position about thirty times a second, and from Android 7 it asks for the move to be
  animated; each ask replaces the animation the one before it started, so where they are
  replaced faster than they are drawn, none of them moves the bar at all. The position is
  written straight to the bar instead, which is what Sync already does on Android 6 and
  below. Measured on a two and a half minute video: the bar sat still for up to two seconds
  at a time before, and not once after.
- <a name="show-media-in-a-comment-where-it-sits"></a>**Show media in a comment where it sits** — Sync draws a link in a comment inline only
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
  than the comment it sits in.
- <a name="show-videos-posted-in-comments"></a>**Show videos posted in comments** — Reddit writes a video posted in a comment as a link
  to a player page on its own site, which opens in a browser and is answered with a banned
  notice. The link is pointed at the video itself, so it is drawn beside the comment like
  any other media and plays in Sync's own player. Whether it is drawn is governed by Sync's
  own *Inline image previews* setting.
- <a name="play-a-youtube-video-where-syncs-player-cannot"></a>**Play a YouTube video where Sync's player cannot** — Sync plays YouTube through the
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
- <a name="repair-a-gallery-reddit-says-has-failed"></a>**Repair a gallery Reddit says has failed** — Reddit answers some galleries with nothing
  but `{"status":"failed"}` for every picture: no address, no size, no preview. Sync does not
  treat that as an error — it writes an empty address for the picture and carries on — so the
  gallery opens on a spinner that never stops, which is what a reader sees as a gallery that
  will not load. The pictures themselves are still served: every one of the six in the gallery
  this was written for answers at `i.redd.it/<media id>.jpeg`. This asks i.redd.it for each
  missing picture, trying the format that answered last first, and writes the entry Reddit
  should have sent.

  A gallery with nothing wrong is handed back untouched and asks nothing of the network, so
  nothing is slower for it. The looking is bounded — three seconds a request, ten for the whole
  gallery, and it gives up after two pictures turn out to be genuinely gone — because it happens
  on the thread the reader is waiting behind. Where no picture can be found, Sync is left with
  exactly what Reddit sent and shows whatever it would have shown. Credit for finding the cause
  goes to the [rif patches](https://github.com/MojiRS/revanced-rif-patches), where it was fixed
  first.

- <a name="keep-transparency-in-a-picture"></a>**Keep transparency in a picture** — The zooming view Sync opens a picture in decodes in a
  format with no alpha channel unless something says otherwise, so everything transparent
  arrived opaque, showing whatever the file was saved over — white, for most. The format to
  decode in is answered the library's own way, which every one of its decoders reads, and the
  colour each tile is filled with before the picture is drawn over it is the background behind
  the viewer rather than opaque white. On, under *Images > Deepzoom*.
- <a name="unblock-imgur"></a>**Unblock Imgur** — Three routes, tried in order, each able to
  answer a different amount. Whichever answers first is used, and where none of them does the
  request is made to Imgur anyway, so a failure here leaves the app no worse off than without
  it — and leaves *Automatically undelete Imgur media* still able to find a picture that is
  genuinely gone rather than merely refused. *What answered last* on the Imgur screen says which
  route is actually carrying the pictures, which three routes and a fallback otherwise make
  unknowable.

  Imgur refuses whole regions — the United Kingdom among them — and answers a picture with a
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
    decoder would draw as a broken picture — so it is only ever offered a picture, and
    **videos and albums need Rimgo or a proxy**. That is a limit of the proxy rather than of
    this patch, and the *DuckDuckGo proxy* screen says so.
  - **Rimgo** is a front end for Imgur that other people run, and serves pictures, videos, and
    albums alike. It is opt-in, and so is each instance: the published list is the one
    LibRedirect's own extension uses, fetched when the screen is first opened, and an instance
    is asked nothing until it has been ticked. One of your own can be typed in and sits
    alongside them. *Instances* ticks them and shows what each was last found to be, in green
    or red — being on the list says very little about working, and of the twenty-three published
    instances only nine actually served a picture when this was written. The instance that last
    worked is used again without being asked twice; one that fails is rested for five minutes so
    an outage costs one wait rather than one per picture, and a request that one instance
    refuses is tried against the next. With Rimgo on, **albums, galleries, videos, and GIFs**
    open in a refusing region too, which no other route manages: an album's contents are read
    from the instance's own page for it, and a video is asked for as the video rather than as
    the page Imgur wraps it in. Serving pictures and serving albums are two different
    abilities — some instances answer every album with a 403 while serving every picture
    perfectly — so an album is asked of each chosen instance in turn, and an instance that
    cannot do albums is left out of the asking for five minutes rather than being dropped.
    An instance put behind mTLS is supported as well: long-press one to attach a client
    certificate, either chosen from a file or pasted in. **A certificate belongs to the
    one instance it is attached to** and is never offered to any other — a server decides when
    to ask for a client certificate and the certificate names whoever holds it, so one kept for
    Rimgo in general would be handed over by whichever instance asked, including one asking in
    order to find out who is reading.
  - **A proxy** of your own carries the request itself, so it can answer anything Imgur serves,
    its API included — and with one set, the requests made to find out what an album holds go
    through it too, not only the pictures themselves. HTTP or SOCKS, with a username and
    password if it wants them, and a client certificate where it asks for one. *Try the proxy*
    asks Imgur for a picture through it and says what happened.

  A certificate — for the proxy or for an instance — is either **chosen from a file** or pasted
  in, as a PKCS#12 in base64 or as PEM blocks. Choosing one uses the system's own document
  picker, which needs no storage permission: it hands back the one file that was chosen and
  nothing else, which is as much as Sync can read, since it asks for no storage permission at
  all.

  **Sharing and copying can hand out the route's address instead of Imgur's**, so that what
  you send works for whoever you send it to. Each route that has an address of its own has a
  switch for it, both off until asked for, and each only speaks for what it can really serve:
  with the DuckDuckGo proxy alone a picture goes out as the proxy's address while an album
  goes out as Imgur's, since handing somebody a proxy address for an album would hand them a
  broken picture. The proxy route has no switch here and cannot have one — it carries the
  request rather than changing the address. Only a piece of text that is *nothing but* an
  Imgur address is ever changed: a comment, a title, or a sentence that mentions a link is
  passed on exactly as it was.

  **Nothing that identifies you is written into a backup.** The certificates, the proxy's
  address, and what it is logged into with live in a file of their own that Sync's Backup has
  never heard of. That is deliberate — a backup is handed to whoever is helping and copied
  between devices — and it means a restored copy comes back set up to use a certificate it does
  not have. So a mark that there *was* one travels, and nothing else: the front page of the
  settings then says which instance is missing its certificate, and tapping that takes you
  straight to the dialog that attaches it. An alert can be dismissed just once or for good, and
  anything dismissed for good is listed under *Dismissed alerts* on the same screen and can be
  brought back.

  **Where an album still cannot be opened.** Imgur's album page, the embed of it, and Imgur's
  own API are refused together in a refused region, and an album's contents cannot be worked
  out from its id — so with the DuckDuckGo proxy alone there is nothing to read them from, and
  Sync falls back to opening the link in a browser. In order, this tries Imgur's page, the
  embed, Imgur's API (which is worth one request, since not every region's block covers it),
  each chosen Rimgo instance, and finally the Wayback Machine, which only holds the albums
  somebody happened to capture.

  The proxy's address, what it is logged into with, and the certificate are kept in a file of
  their own rather than in Sync's settings, so that Sync's Backup cannot write them out — the
  same as the client credentials and the account PIN. The instance list and the switches are
  ordinary settings and travel in a backup as everything else does.

  Only Imgur is affected, and only the hosts that are actually refused: Stack Overflow's images
  live on a name ending in Imgur's and are left alone.

  Pictures already fetched are thrown away when a route is turned on or off, since the app
  looks in its own store before it asks for anything and would otherwise go on showing the
  refusal it kept the first time — which is why a feed could show blocked thumbnails while
  opening the same post worked.

#### Archives

- <a name="automatically-undelete-reddit-content"></a>**Automatically undelete Reddit content** — Restores the text of removed posts and
  comments from Project Arctic Shift, and the name of an author whose account has since
  been deleted. A note under the author says why the content was taken down. Only text is
  recoverable, only where the archive holds it, and media in a removed post stays gone.
- <a name="automatically-undelete-imgur-media"></a>**Automatically undelete Imgur media** — Imgur removed a large amount of older content.
  Images and videos that no longer exist are loaded from the Wayback Machine, including the
  still shown for a video in a feed. Only what the archive happens to hold is recoverable.
- <a name="recover-post-thumbnails-from-the-archive"></a>**Recover post thumbnails from the archive** — Reddit purges the preview it generated for
  older posts, leaving a blank tile even where opening the post still works. The linked
  image is fetched from the Wayback Machine, and only once the preview has actually failed.
- <a name="show-a-hidden-profile-from-the-archive"></a>**Show a hidden profile from the archive** — An account can hide its own posts and
  comments from its profile, which Sync shows as a user with nothing to their name. Project
  Arctic Shift still serves what it recorded while those posts were public. Only a profile
  that comes back empty is filled in, and only its posts, comments, and overview tabs.
- <a name="add-archive-links-to-menus"></a>**Add archive links to menus** — Adds Wayback Machine and archive.today options to the
  menu behind a post's overflow button and to the one behind a link, next to *Open in
  browser*, for reading a page since taken down or put behind a paywall. Nothing is
  requested until one is tapped.

#### Feed

- <a name="keep-your-place-in-a-feed"></a>**Keep your place in a feed** — Sync writes down where a feed was as a row number and
  nothing else, which stops meaning the same post the moment the list it counts into changes.
  It does change: the app throws a cached post away two days after it was written, from inside
  the very insert that loads the next page, so somebody who has been working down one feed for
  a couple of days has rows quietly removed from above their place. The saved number then
  counts to a different post, or past the end of the list — where the layout manager finds the
  row is no longer there, gives up on it, and lays out from the top. The *Restore position*
  offer does not come with it, because that offer is only ever built by the deliberate jump to
  the top and nothing deliberate has happened. This remembers the posts themselves instead:
  the handful at the top of the screen are noted by the identifier the feed's own list already
  answers with, and when a new list arrives the same post is found in it and the feed moved
  back to it, at the pixel offset it had. Where that post has itself been swept away nothing is
  done and the app behaves exactly as it did before. The note travels in the same saved state
  the app already keeps, so it survives the screen being rebuilt behind a post — which is when
  this goes wrong — and being rebuilt from scratch after the app is dropped from memory. On.
- <a name="stack-a-link-posts-picture-over-its-title-in-columns"></a>**Stack a link post's picture over its title in columns** —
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
- <a name="show-a-subreddit-s-banner-on-its-feed"></a>**Show a subreddit's banner on its feed** — Sync shows a subreddit's banner only on its
  About page. This draws it in a strip above the posts, which scrolls away with them and opens
  as a picture when tapped. It is drawn only while the posts are what the screen is showing, so
  moving to the inbox or anywhere else takes it with them. What a subreddit's banner is comes from Reddit's own answer about it
  as that goes past on the wire, so nothing extra is asked for where Sync has already asked; a
  feed opened without that having happened is asked about directly, once, borrowing the
  credentials off a request of Sync's own. A subreddit with no banner gets no strip, and neither
  does a front page or a multireddit, which have none of their own. A banner that cannot be
  fetched or drawn leaves the feed exactly as it was. On, under *Posts > View tweaks*.
- <a name="show-the-feed-while-a-post-is-swiped-away"></a>**Show the feed while a post is swiped away** — Dragging a post aside is meant to carry the
  feed in behind it. For the screen underneath to go on being drawn, the post has to tell the
  system it is translucent, and Sync asks for that through `Activity.convertToTranslucent`, which
  has never been part of the SDK. As the platform tightened up on non-SDK interfaces the call
  stopped landing, so nothing was drawn underneath and the uncovered half of the screen was
  simply black. Nothing in the app changed; the ground under it did. There is a supported way to
  ask the same thing now — `Activity.setTranslucent`, public since Android 11 — and that is used
  where it exists. On anything older nothing is claimed and Sync asks the way it always did,
  which is where it still worked.

#### Interface

- <a name="choose-what-the-bottom-bar-shows"></a>**Choose what the bottom bar shows** — The bottom navigation bar carries four items — Posts,
  Actions, Explore and Inbox — and Sync offers a choice about one of them, *Show actions*, kept
  in Experimental and off by default. This replaces that with five rows under
  *General > Navigation buttons*, named for the place each button sits: **Button 1 (Posts)**,
  **Button 2 (Actions)**, **Button 3 (Explore)**, **Button 4 (Inbox)** and **Button 5 (Extra)**.

  Each of the first four can be left alone, taken off, or **replaced** with one of the actions
  from Sync's own actions sheet — Saved, Search, Submit, Profile, Settings and eighteen others —
  drawn under the name and the icon Sync gives it there. Button 5 is a further button beside
  them, which is *None* until something is chosen for it.

  Only one further button, because the bottom bar has room for five and the rail for seven,
  counted over every item the menu holds rather than over the ones being drawn — so taking
  something off does not make room for anything. Replacing needs no room, which is what makes
  four custom buttons possible on a bar that only fits five.

  **Button 2 has taken over Sync's own *Show actions*.** That switch is hidden where it stood
  rather than taken out, and follows this row: choosing *Show* turns it on, anything else turns
  it off. A copy of Sync that already had it on arrives with Button 2 set to *Show*, and one that
  had it off arrives set to *Hide*, so nothing changes under anyone who had already chosen. Both
  settings still travel in a backup and still mean what they say.

  Elsewhere the app keeps the last word: *Show* can never put something on the bar that Sync
  decided to leave off, so the inbox stays away while nobody is signed in. A replacement is
  different and deliberately so — a button carrying out an action is no longer the thing the app
  made that decision about, so it is drawn either way. Turning everything off leaves the first
  button rather than an empty strip; *Use bottom navigation* is what takes the bar away.

  **The unread count follows the inbox.** Wherever the inbox has been put — left where it was,
  chosen as the action on another button, or on Button 5 — that is where the badge is drawn, and
  no other button is left wearing it.

  One rough edge: the pill under the button for the screen you are on belongs to Material, and
  nothing here touches it. So replacing **Button 1 (Posts)** leaves that pill on the replacement
  when the app opens, since the app really is on the Posts screen and that screen no longer has a
  button. It stays where it is put rather than moving about.

  A row takes effect as it is chosen, without restarting the app. The navigation rail that
  replaces the bar in tablet mode is covered by the same rows; its fifth item, Settings, has none
  and is left alone.
- <a name="more-actions-on-the-floating-button"></a>**More actions on the floating button** — Sync's floating button carries one of three things,
  and everything else it can do is behind the *More actions* sheet. This puts up to three more of
  Sync's own actions beside it, chosen from the two dozen that sheet already offers, with the
  button's own action last — four in all. Each is one of Sync's own, carried out by the call Sync
  carries it out with; nothing new is added to the app. What is drawn is laid over Sync's button
  rather than replacing it, so the button goes on deciding what it is for and goes on sliding and
  fading away with the feed, and where any of it fails the button is given back what it draws
  with rather than the feed coming down. *Orientation* stands the extras vertically or
  horizontally and *Separate the extra actions* draws a line between them; all of it sits under
  *General > Floating Action Button*. Sync moves its own button down to where it sits
  with the bottom navigation away while that bar is still on the screen — for a frame or two on a
  refresh or a jump to the top, and for as long as a finger keeps moving on a pull to refresh —
  so the actions are never drawn across a bar that is up, and follow the button down only once
  the bar has actually gone. A soft keyboard moves Sync's button most of the way up the screen
  in the same way — opening the search and tapping its field is enough — and the actions stay
  where they are through that rather than being left stranded in the middle of the feed. Where
  *Autohide FAB* is turned off and Sync then never shows its button at all, it is shown.
- <a name="gestures-for-the-video-player"></a>**Gestures for the video player** — In a video or GIF: double tap to play or pause rather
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

#### Text

- <a name="keep-the-links-in-the-text-of-a-post"></a>**Keep the links in the text of a post** — Sync renders the body shown under a post in
  full and then discards the result, drawing bare characters. Keeping it means quotes,
  emphasis, and links appear. Images are still discarded, so a feed loads no more than it
  did. A link in a post body in a feed becomes tappable, so tapping directly on one opens
  the link rather than the post.
- <a name="make-an-address-in-a-post-tappable"></a>**Make an address in a post tappable** — Sync turns a bare address into a link only where
  it recognises the host, which is Reddit, Imgur and a couple besides. Any address in a
  post body is written as a link instead. An address already written as a link is left
  alone.
- <a name="show-polls"></a>**Show polls** — Reddit answers a poll post with the options, what each has been given,
  when voting closes, and which one you chose. Sync has never read any of it, so a poll arrives
  as a post with an empty body and is drawn as nothing at all. The options are written under the
  body instead, each with a bar across the width of the post showing its share, its percentage
  and count set against the right-hand end, and a heading saying how many have voted, with when
  voting closes — or that it already has — against the right. Your own answer is set in bold,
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

  **Voting still happens on Reddit.** The public API has no way to cast a poll vote — it can
  create a poll and work the arrows beside a post, and that is all — so nothing here pretends
  otherwise. Reddit writes its own *View Poll* link into the body of every poll, and Sync already
  routes that one link out to the browser; it is left exactly where it was, and a poll that
  arrives without one is given a link of the same shape. Tapping it opens the real poll, where
  you can vote.
- <a name="tidy-interactive-posts"></a>**Tidy interactive posts** — A game or another
  interactive post is a program that runs inside Reddit's own app, and none of it reaches the
  API: the post carries no media and no data of any kind. What does arrive is the *text
  fallback*, which the developer writes themselves to say how the post should read where it
  cannot run — so those words are the author's own and are kept. What Reddit staples underneath
  them, two lines about old Reddit not supporting the post, is replaced by one line saying what
  it is, with a link that opens the post in a browser.

- <a name="translate-posts-and-comments"></a>**Translate posts and comments** — Translates a post or a comment where it stands, in place
  of the text rather than under it. Everything about it is set up under *Translation* in Sync's
  own settings, and nothing is translated until asked for.
  - **Where it is offered.** Sync's own translation is a paid feature that also waits on a flag
    it is no longer given, so its *Translate* entries never appear. Both questions are answered
    from the setting instead, and only where they are asked about translating — the rest of the
    app is untouched.
  - **On this device by default.** ML Kit translates without sending the text anywhere, using a
    model fetched the first time a pair of languages is asked for. The first translation into a
    new language waits on a few megabytes; the rest are quick.
  - **DeepL and Google Cloud** translate through a key of your own, entered in the same
    settings. Every run of words in a post goes in one request rather than one each. DeepL's
    remaining allowance is shown against the key, and what it is told about how to translate is
    sent only for the languages that accept it. Neither is used unless chosen.
  - **Any post with words in it**, from a feed or from the comments screen, and a post's title
    as well as its body — Sync itself offers this only for a post with a body, opened from the
    comments screen.
  - **A button in the row under a comment**, beside reply and the rest. Sync has no such button:
    its own translating is offered from the menu at the top of a thread and from a comment's own
    menu. This one is made as each comment is drawn and themed as one of the app's own buttons,
    and the row is left exactly as it was where translation is turned off.
  - **What was written is kept**, so asking a second time puts the original back — the entry
    says *Untranslate* while it would. The line under
    the author says which language it is being read from while it stands translated, beside the
    note about restored text where a comment is both. The note is checked against what the post
    says rather than remembered from when it was asked for, so a thread read again from Reddit —
    which quietly undoes a translation — does not leave it claiming otherwise.
  - **Markdown survives.** Sync translates the text as it is drawn, so links come back as their
    own words and the paragraphs run together. Here the text as written is translated, a line at
    a time, with everything that is not language — where a link points, an address, the name of
    a subreddit or a person, code, emotes, spoilers, and the marks that make text bold or
    italic — held out of the translation and put back after. Where a service does not give one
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

- <a name="lock-an-account-with-a-pin"></a>**Lock an account with a PIN** — Sync locks an account with a fingerprint and nothing else,
  which is of no use where someone else's finger opens the same phone. This adds a PIN to the
  Security settings, asked for at the two places Sync asks for a fingerprint: choosing an account
  and acting on one. It is another thing to pass rather than a replacement, so the two settings
  together say what is asked for — neither set asks nothing, Sync's alone asks for a fingerprint,
  a PIN alone asks for the PIN, and both ask for the fingerprint and then the PIN. A PIN belongs
  to one account, so each can have its own or none. It is kept as a salted hash rather than as
  itself; four digits will not survive someone determined who already has the file, but they
  should not be sitting there in the open either, and it is kept out of Sync's Backup file for
  the same reason.

  Two rows sit beside it. **PIN login lock** asks for the PIN when the app is opened, not only
  when accounts change — without it the account already open when you launch Sync is not behind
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
  the app has, and the moment it goes — which on a foldable happens merely by opening the phone
  — the app has none at all and stops answering touches until it is force stopped. Sync gets
  away with it because a fingerprint prompt belongs to the system. The cost of doing it this way
  round is that a lock which cannot be drawn leaves the app open rather than shut, which is the
  right way round for something that can otherwise brick it.

#### Advanced

- <a name="clone-sync-app"></a>**Clone Sync app** — Off by default. Changes the package name so the app can be installed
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
  up unable to read or write anything — measured as `Failed to find provider info` with
  `IllegalArgumentException: Unknown URI` behind it. This patch rewrites those strings to match,
  so the two halves agree and `Update providers` can be left on.

  With `Update providers` off the app's code is left untouched, byte for byte, and the clone is
  the same as one made by any other clone patch: installable only where nothing else already
  holds Sync's provider.
- <a name="enable-android-debugging"></a>**Enable Android debugging** — Inherited from upstream, off by default, and applies to any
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
     apply. If you have one of them and want it supported, open an issue — it needs somebody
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

### Uploading pictures to Imgur

Attaching a picture to a post or a comment uploads it to Imgur, and Sync identifies itself with
a client ID shared by every copy of the app. That ID has long since spent its daily allowance —
Imgur answers an upload with `x-ratelimit-clientremaining: 0` — so the upload fails and Sync
says *Failed to upload image*. Everything else about Imgur, including viewing and opening links,
is unaffected.

Registering your own is free, takes a minute, and gives you the full allowance to yourself:

1. Go to https://api.imgur.com/oauth2/addclient while signed in to Imgur.
2. Pick any name, and choose **OAuth 2 authorization without a callback URL**.
3. Copy the **Client ID** — fifteen hex characters, no secret needed.
4. Put it in the `Imgur client ID` option of the `Spoof client` patch and repatch.

Left alone, the option keeps Sync's own ID and uploading keeps failing. No working ID is shipped
in the bundle, for the same reason the Reddit one is not: a shared credential is scraped and
revoked, and then it works for nobody.

### What if I don't have a client ID?

You can use the client ID from another working third party Reddit app (sadly not the official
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
and repatch with the new client ID. Also, do not use autofill when logging into Reddit — type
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

## 🙏 Credits

- [wchill](https://github.com/wchill) and the Patcheddit contributors, whose Sync for Reddit
  patches this project is built from.
- The [Morphe](https://github.com/MorpheApp) project, for the patcher, the patch library, and
  the tooling.
- [ReVanced](https://github.com/ReVanced), whose prior work both of the above build on.
