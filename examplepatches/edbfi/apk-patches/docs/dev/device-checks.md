# Device checks

Run matching checks in **both editions** on the guest. Follow the [device and signing rules](../../AGENTS.md#test-device).
**Logged in** steps are required too. Run them on a guest logged in with the app's stored test account, or on the
shared device. Those rules forbid changing anything on either account.
For updates, install over the stated baseline with `adb install -r`.
Where marked **proxy**, inspect traffic and inject or delay responses as directed. Watch videos where
`just device-video-check` passes. Elsewhere keep autoplay off and use downloads and logs.

## Patch checks

### Hide Gfycat link previews · Sync · proxy

- Load a listing and open three Gfycat posts (lowercase without Reddit preview, mixed case, with Reddit preview).
  Start without the patch. Repeat after updating to the patched build, then again after clearing guest app data.
- Patched posts show plain links or Reddit's preview. Inject Gfycat links, its homepage and `notgfycat.com` into
  a comment and self post. None get previews. Other links keep theirs.
- No requests to `thumbs.gfycat.com`, the post's Gfycat URL or Sync's image server (visible only in logcat).

### Disable ads · both apps · proxy

- No ad rows in list or cards, album ad slots or consent form. Logs and proxy show no ad SDK startup or ad traffic.
- Sync has no feed or thread banner and no **Remove ads** in drawer or account picker. **Purchases** says “Ads removed”.
- In rif, choose a bottom-banner theme. No banner below the feed. **Revoke data consent for ads** appears in
  Security & privacy and Settings Search only without the patch.

### Keep typed text in view · rif

- Instrument inflation of all four layouts in rif's process. Margin replaces padding. Move the caret after typing
  many lines. The last line stays fully visible.
- **Logged in** — Type until the text exceeds the space above the keyboard, then cancel. Try reply, comment edit,
  self-post edit, new message (markdown bar shown and hidden) and, where moderating, new modmail
  and modmail reply. The typed line stays fully visible. No crash.

### Fix YouTube player · rif

Select WebView. Open `watch`, `m.youtube.com`, `youtu.be` and `shorts` links.
Logs show the player page loading with the app's origin. No error 0 toast.

### Enable golden platinum · rif · proxy

- Start without **Disable ads** or **Enable golden platinum**. Enable Synccit with a dummy username and key
  and turn on new post notifications. Turn off **Ads & pro features**. Update with **Enable golden platinum**,
  then test a fresh install.
- No Synccit, new post notifications or Upgrade to Pro rows, menus, drawer badges or search results.
  Other settings remain searchable.
- With **Show ads** off, try Cards, native albums, tablet layout, moderator tools and themes.
  Toggle **Show ads**. Only feed, banner and album ads change. Apply **Disable ads** too. Ads stay hidden either way.
- No requests to `api.synccit.com`, `rifnotifier.talklittle.com` or `redditthemes.com`.
  Run [rif Settings Search](#rif-settings-search).

### rif Settings Search

After search or hidden-row changes, patch rif 5.6.22 with each bundle in turn. Install SDK Platform 36 and
Build Tools 36.0.0 under `ANDROID_HOME`. Set `ANDROID_SERIAL` and run from the root for each APK.

```sh
bash ecosystems/reseam/tests/android-framework/run.sh "<patched rif APK>"
```

Expect `PASSED` with rif's own search excluding hidden rows.

### Enable Sync Ultra · proxy

Test a fresh install. Also update from a build without the patch after saving a tag and a paint.

- Open every settings screen. Ultra's summary reads “Translation & more”. No **Get Sync Ultra** in the drawer,
  account picker or Ultra. Ultra describes local tags and paints without cloud shortcut, terms or renewal text.
  Backup has no cloud row.
- Settings Search omits cloud backup, Restore comment and purchase rows. **Backup now** and **Website previews** open.
- Save a local backup, change a harmless setting, restore and cold-start. Expect the saved value.
- Paint a user, then add, edit and remove a tag. Cold-start and check the author after each change.
  **Force refresh** does nothing. **Clear all** keeps entries and says “TODO”. No **Import local** in the tag menu.
- No **Restore comment** on any comment. Open AMP and Rickroll links and check both dialogs.
- No Firebase Functions or `*.syncforreddit.com` requests except Developer options' `ap.syncforreddit.com/stats.json`.

### Website previews · Sync · `OpenGraph` or `PublicAddress` · proxy

- Start fresh with a transparent proxy and no proxy set in Android. Inject comment links to pages with public
  `og:image` or only `twitter:image`. Expect previews inline and in Link options. Retry after an image failure.
- Toggle **Website previews** off and on in Sync Ultra. Open it from Settings Search. Test DNS over HTTPS both ways.
- Inject private, loopback and `.local` links. No requests to those targets or `ap.syncforreddit.com/image`.
  Tenor previews, Imgur album thumbnails and YouTube previews still appear.
- Now set a proxy in Android. Website previews stay blank and link actions work.

### Translate · Sync · `MlKitMessages` · proxy

- Fresh install. Translate a German comment and text post from r/de. Without Google Play services, Sync names
  the problem and opens **Translate from**. Choosing German downloads the model. English appears below the original
  with plain “Translated by Google”.
- Hide and show **Translate all** via **Action visibility → Translate**. Run it without Play services and expect
  the cause if nothing translates. With Play services, expect automatic detection and “Translation complete” on success.
- Delay another language's model. Rotate in one run and close the sheet in another. Translation saves without crashing.
- No requests to `*.syncforreddit.com` or Firebase Functions.

### Extract text · Sync · `MlKitMessages` · proxy

- On a loaded image, expect an explanation without Play services. With them, select text and use **Copy text**.
- Fail the image with the sheet open. It closes with “Error extracting text”.
- Open twice on the same image and rotate after loading. The second sheet responds.
- Delay success and failure past dismissal and rotation. No late message or crash. A recreated sheet gets its own result.

## Runtime checks

Changes under `runtime/` or `facades/` run the checks of what uses them, in both editions. By package:

- `reddit/api` (`RedditApi`, `CommentPages`): `PostPage` and `MoreComments`.
- `reddit/media` (`ImageProbe`): `GalleryRepair`. **Proxy** — answer one gallery's `i.redd.it` HEADs with 403.
  Its failed images stay missing, and appear when it is opened again without the 403 (in rif, from another post:
  the open post page keeps its gallery).
- `redgifs/api` (`RedgifsClient`): the Redgifs check.
- `previews` (`RecentFailures`): `ImgurAlbums` in both apps, and **Website previews** and the Tenor check in Sync.
- `rifisfun/api`: `OAuthRedirect` for `AppTokenNote`, `MoreComments` for `CommentRequest` in rif.
- `rifisfun/imgur` (`ImgurLoader`): `ImgurAlbums` in rif.
- `rifisfun/links` (`ShareLinkOpener`): `ShareLinks` in rif.
- `rifisfun/media`: `PostPage` and `GalleryRepair` for `PostListings`, `MediaLinks` for `RedditVideoCache` in rif.
  **Proxy** — hold each `DASHPlaylist.mpd` 3 s and open
  twelve distinct videos in quick succession. Two playlists load at a time. Videos still waiting after 6 s set up
  without theirs, and open next time from the cache without another request. Held 10 s, the eleventh and twelfth
  set up at once, and the log says “Too many Reddit videos at once”.
- `rifisfun/redgifs` (`RedgifsLookup`): the Redgifs check in rif.
- `rifisfun/settingssearch` (`HiddenRows`): the Settings Search step of **Enable golden platinum**.
- `syncforreddit/links` (`ShareLinkOpener`): `ShareLinks` in Sync.
- `syncforreddit/network` (`GalleryResponse`, `MoreCommentsAnswer`, `RedgifsAnswer`, `ImgurAnswer`, `ImgurCovers`,
  `SyncHttp`): Sync's `PostPage`, `GalleryRepair`, `MoreComments`, Redgifs, `ImgurAlbums`, Tenor and `ShareLinks`
  checks. **Proxy** — repeat View more, an Imgur album, a Redgifs link, the gallery with failed images, a Tenor share
  link and a `/s/` link with DNS over HTTPS off and on, restarting Sync after each change. For what it looks up, set no
  proxy in Android and watch the network instead: when on, `dns.google` is asked for their hosts and the system's DNS
  for none, except where Sync's own player loads a video. Signed in, Sync keeps the setting per account.
- `syncforreddit/gfycat` (`GfycatPreviews`): **Hide Gfycat link previews**.
- `syncforreddit/mlkit` (`MlKitSheets`): Sync's Translate and Extract text checks.
- `syncforreddit/settingssearch` (`RetiredRows`): the Settings Search step of **Enable Sync Ultra**.
- `syncforreddit/imageserver`, `tenor` or `websitepreviews` (Sync's image client): **Website previews**, the Tenor
  check and Sync's Imgur album preview. Patch with only Fix Imgur, Fix Tenor previews or Enable Sync Ultra too:
  each answers its own previews, and every other image server link fails with no request.

## Shared behaviour checks

### `Http` or `Redirects` · both apps

Run the `PostPage`, `GalleryRepair`, `MoreComments`, `ShareLinks`, Redgifs, Imgur and Tenor checks, and rif's `MediaLinks`.

### `AppToken` · rif

Load the front page logged out on a fresh install.

### `OAuthRedirect` or `AppTokenNote` · both apps · proxy

- Fresh install. Front page loads with one POST to `www.reddit.com/api/v1/access_token`.
  Basic uses the configured client ID. User-Agent matches the option. Updating rif with another ID fetches a new token.
- Open Login without typing. Verify the authorize host, `client_id` and `redirect_uri`. Navigate the WebView
  to the redirect URI. Forged state with `error=` and malformed replies each leave Login open silently.
  Forged state with `code=` shows the app's login error.
- **Logged in** — If signed out, run `just device-login rif` or `sync` on the guest. Force a token refresh and verify its
  Basic header and host through the proxy.

### `PostPage` · both apps · proxy

- Open a multi-image gallery. Verify rif's inline video plays, or that its stream loads in the logs.
- In rif, open a link to a post, not a comment, from outside the app. It requests `/comments/<post>.json?limit=1`,
  never `/api/info.json`. Hold the comments' request (`/comments/<post>/.json`): the title, score and author show
  before it answers. **Logged in** — repeat with a fresh token. No 403 and no token request follows.

### `GalleryRepair` · both apps

Open the gallery with failed images (`1xnx8tw`) and the one with a lost image (`1xwzq2o`).
Recoverable images appear. The lost image is skipped.
In Sync, swipe to a later image, leave and reopen the gallery. It opens there, without a request.

### `ImgurLinks` or `ImgurAlbums` · both apps

Open a titled album, a single-image gallery link, `m.imgur.com`, `/t/<tag>/<id>` and a link ending in junk like `#0`.
Check rif's album thumbnail in a listing and Sync's titled album preview in a comment. In Sync, swipe in an album and
reopen it: it keeps its place without a request. A link post to an album without a Reddit thumbnail shows the cover, also
one saved by an earlier Reseam bundle. **Proxy** — in rif, answer an album's API requests with 404. Its thumbnail scrolling
back into view within 5 minutes sends no request. With the connection cut instead, it is asked for again.

**Logged in**, **proxy** — in Sync, attach a generated image to a draft and check its link. Discard the draft, then
delete the image from Imgur with the `deletehash` the proxy saw in the upload response.

### `RedgifsTokens`, `RedgifsApi`, `RedgifsGifs`, `RedgifsRequests` or `RedgifsAutoplay` · both apps · proxy

Open a mixed-case Redgifs watch link. Logs and proxy show the API resolving an MP4 with a temporary token.
Save in rif, peek and download in Sync. Verify Enhanced autoplay plays the video, or resolves it in the logs.
Hold `/v2/auth/temporary` unanswered from a cold start and open the link a few times in a row. The log shows one failed
token request after one timeout, not one after another. Let it through and open the link again: it loads.

### `TenorLinks` or `TenorThumbnails` · Sync · proxy

- Show comment links for view, localized view, share, `.gif`, `http://` and `media.tenor.com`.
  Test DNS over HTTPS on and off.
- Expect previews using only `tenor.com/oembed`, one HEAD per share link and Tenor media hosts.
  No GIF page or `ap.syncforreddit.com` requests. Scroll back to a failed preview within 5 minutes. No refetch.

### `ShareLinks` · both apps · proxy

- Open `/r/…/s/` from a comment and externally (`adb shell am start -a android.intent.action.VIEW -d <link>`).
  Also try `np.` or `m.`, `old.` and `/u/…/s/`. Each opens its post after one request to `www.reddit.com`.
- In Sync, a link tapped in a comment opens on top of the current screen, and Back returns there. Leave the post
  before the reply: the result still opens, without a crash.
- Open a share link to a wiki page and press Home before the reply. Sync doesn't crash.
- Offline, expect a failure toast, then rif's browser. Leave rif mid-resolution. Returning opens the post.

### `MoreComments` · both apps · proxy

Expand nested, sibling and top-level “more” rows in a large thread. **Logged in** — repeat.
Only `/comments/<post>/_/<id>.json` pages load, never `morechildren`. Failed rows remain tappable.
Hold every page but the first, tap a large top-level row (Sync loads the last one on scrolling to it) and leave the
post. No further pages are requested.
Answer every page after the first with `X-Ratelimit-Remaining: 0`. The next row sends nothing and stays (in rif, only its
first comment loads). After switching to another account or logging out, rows load in full.

### `MarkdownLinks` · rif · proxy

Open comments `19tf547ol90jn` (post `1y987vo`), `pe1lml4` (`1wubcvf`) and `19tkbbtna2n7n` (`1ybqr7m`).
Inject Reddit-rendered `[label](r/x)`, `[label](u/x)`, escaped `\[label\](https://…)` and a code span into
a comment, self post and sidebar. Each label opens its target as one link. Code stays literal.

### `MediaLinks` · both apps · proxy

- Inject comment links using `reddit.com/media?url=`. Tap each. `i.redd.it` and `preview.redd.it` open the image
  viewer, and `v.redd.it/<id>/HLSPlaylist.m3u8` the video player. Another host keeps its original handling.
- Open comment `19ufld69v60sl` (post `1ypsg3x`) and tap its `reddit.com/link/…/video/…/player` link. Repeat with
  a player link in a self post's body. Each opens the native video player, which requests the video's playlist
  from `v.redd.it`. No “subreddit” page, browser tab or “Error retrieving reddit video metadata”.
- In rif, download the comment's video from its player. The saved MP4 has video and audio. A direct `.mp4` link on
  another host whose path has `/video/<n>/` still plays that file.
- In rif, set **Autoplay** to silent videos only and restart rif. Open `v.redd.it/6acynbtucoj11` (no sound) and
  `v.redd.it/38pfkygj7t8i1` (with sound) from outside the app. Before the player's own requests, each requests its
  `DASHPlaylist.mpd` once. The first plays on its own and loops like a GIF, the second waits for Play.

### `OtherDiscussions` · Sync · proxy

Open Other discussions from a link post's discussion actions and the chip on the “Edit current” sheet.
Each sends one authenticated `oauth.reddit.com/search.json?q=url:` request, never `submit.json?url=`.
Expect the stock title, matching posts and working pagination.

### `Mpd` · Sync · proxy

- Without opening the player, use Share → Image on a current v.redd.it video, `fdbh95823fa51` (2020, post `hpte63`)
  and silent `6acynbtucoj11` (post `9c5lzd`). Download another current video from Swipe mode's download button.
- Each requests `DASHPlaylist.mpd` from v.redd.it, then `CMAF_<height>` and `CMAF_AUDIO_*` for current videos,
  `DASH_<height>` and `audio` for 2020, or video alone for silent posts.
- Run `ffprobe` on each saved MP4. Expect video plus audio whenever the post has it.
