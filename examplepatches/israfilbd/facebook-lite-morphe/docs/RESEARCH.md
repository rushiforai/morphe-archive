# Research notes: ads, video and stories in Facebook Lite 530.0.0.8.106

English notes from the debug-log rounds of October 2026. The older Vietnamese [HANDOFF.md](HANDOFF.md) covers fonts and the first
sponsored-post work. Everything here is for `530.0.0.8.106`; obfuscated names change with every build. A new chat should read this
file first, then ask for a fresh debug log ([DEBUG_LOG.md](DEBUG_LOG.md)).

## 1. How the app builds screens

- Every screen is a server-driven **component tree** (`X.0gp` nodes, `X.0gw` containers, `X.0hT`/`X.0hW` text, children from
  `X.0gn.AF0()`). The root is `0h5#30005`, its list container is `0gw#30001`. Feed, Reels and Marketplace all use these ids.
- A list on screen is an `X.0zb` (a RecyclerView). `A05` is its layout, `A05.A0E` the item list (class `X.0yV`, **no `toArray`**, read by
  index), `A05.A03` the current index, `A07.A02` the snap mode (0 = feed, 1 = Reels), `A08` the snap handler (`A04(index)` scrolls).
- An item (`X.0z8`) holds its component tree at `A0B.A03`. In the Home feed each item **is** one child of container 30001, so hiding a
  post means flagging that child hidden (`A2c`) and giving it height 0 (`A0i`).
- Component fields used: `A1b` id, `A0v` group, `A0i` height, `A29` width, `A2c` hidden, `A18` parent, `A2X`/`A2k` markers, `A32` flag on
  text, `A1V` a `HashMap` some nodes hold. Text is read with `AIW()`; it has style markup (a backslash plus one character) and control
  characters, which `FeedItems.clean` strips.
- Videos are native `com.facebook.lite.widget.video.FbVideoView` (obfuscated subclass `X.1Kt`), children of the list view.
- The app has very few Views. Home feed list is `1080x1991`, Reels list `1080x2093` (snap mode 1), Marketplace list `1080x1989`.
- Lists change while read: never iterate them live (`ConcurrentModificationException`), never call `toArray` on them.

## 2. Reels

- The Reels list holds, besides reels (`X.0gw`, 50 to 60 nodes with creator, Follow, caption), **placeholder items** of 1 node
  (`X.0hT`, `X.0hW`, `X.0nH`) that are not snappable. A swipe jumps over them, so the current index moves by 2 to 3 without any patch
  involved. Not every `JUMP` in the log is a bug.
- Layout of the Reels list seen in the 2026-10-22 logs, e.g. 32 items: reels (`X.0gw`, snappable), then a **pair of non-snappable
  1-node items** (`X.0hT`, `X.0hW` with one flagged text) every 4 to 5 reels, more reels, one 29-node unbound `X.0gw`, then
  **loading shells** at the end (`X.0hT` and `X.0nH`, 1 node, snappable). The list grows by 8 items per load, and a load usually
  comes right after a swipe. Every `JUMP +3` in the logs (2->5, 6->9, 9->12, ...) is the app's own snap logic stepping over such a
  pair; no patch is involved. The pairs may be ad slots that stay empty until an ad is available (unverified: no ad was seen).
- Items are rebound by the server's index updates: the tree at an index can change while the item object stays.
- Some reel-sized trees have 29 nodes and no text at all (seen at indices 5, 20, 25, 30, 35 of one session). They may be unbound reels or
  sponsored reels; unknown. The old rule cached "organic" for any tree it saw first, so a placeholder that later held an ad was never
  re-checked. Fixed: an organic verdict is kept only for trees of 40+ nodes.
- User observation (unverified): sponsored reels seem to be inserted right after the reel being watched, while watching.
- No sponsored reel appeared in the logs of 2026-10-22, so the text rule (two flagged text nodes) is untested in this build. The ad
  video mark in section 4 is the planned certain signal.

## 3. Video sources and quality

- `FbVideoView.A0F` is the props (`X.0t0`): `A0Y` the **DASH manifest XML** (all quality steps), `A0c` the progressive SD file (360p,
  tag `xpv_progressive...sve_sd`), `A0b` the video id, `A0a` a tracking JSON. `A0F.A03` (`X.0y5`) repeats them (`A07` manifest, `A09` JSON,
  `A0A` id, `A0B` SD url). The full-screen player has the same in its command object (`A05`).
- Manifests list 144p to 1080p, but the video is almost always **AV1** (`av01...`), sometimes VP9, with **xHE-AAC** audio
  (`mp4a.40.42`). Only a few videos also have H.264 (`dash_baseline`). The old joiner only accepted H.264 + AAC, hence "only 360p".
- `MediaMuxer` cannot write AV1/VP9/xHE-AAC into MP4 before Android 14. `Mp4Remux` reads plain or fragmented MP4 tracks and writes one
  MP4 by copying samples (sample tables rebuilt, `stsd` copied). Tested with ffmpeg-made AV1, VP9 and H.264 (B-frames, plain and
  fragmented): every packet identical, decodes clean. H.264 + AAC still uses `MediaMuxer`.
- Codec mix over about 100 videos in the logs: AV1 about 65, VP9 about 25, H.264 only 2 (720p High 2540 kbps + 360p). Facebook's own
  quality menu may offer a 720p that is not AV1; if so it is not in `A0Y`. `ObjectScan` now also pulls addresses out of the video's
  settings JSON (`props.A03.A07`), and the probe logs that JSON's keys, to find an H.264 or HD progressive file there.
- Facebook Lite's data for this device (27 more videos in the 2026-10-22 17:2x log): 20 AV1-only, 7 VP9-only, **no H.264 DASH at all**;
  progressive files are 360p only (`sve_sd`, `progressive_h264-basic-gen2_360p`). The settings JSON (`props.A03.A07`) has a key
  `is_progressive_hd_url` whose value is not yet known (the probe now logs short JSON values). So a non-AV1 720p is not offered here.
- xHE-AAC (the only sound with AV1/VP9) did not play or sounded broken in MX Player and another player. The SD file carries the same sound as
  plain AAC, so for xHE-AAC the SD file is downloaded too and its sound track (checked with `Mp4Remux.audioObjectType`: 2, 5 or 29) is
  joined with the HD picture. If the SD sound is not AAC the xHE-AAC track stays.
- The quality sheet shows `Owner · Type`; a card at the top of the screen (and a notification when allowed) shows the file name and
  progress of the download (`DownloadProgress`).
- File names: `Owner-Type-d MMM_yyyy.mp4`. Owner is the first name-like text of the item tree (Reels: the current item; others: the item
  whose tree refers to the video's props). Type is Reel (video in a snapping list), Story (video fills the window outside a list), else Video.

## 3a. The reel list's "current index" is not reliable (found in the 2026-10-23 log)

- `A05.A03` (the layout's current index) is **not updated when the server reorders the list while a reel is watched**. Example: viewer on
  "Roshni Dahal" at index 18; a list update (33 to 42 items) put an ad ("Aarong Dairy", flaggedText=2) at index 18 and moved Roshni to
  16, while `A03` stayed 18. The skip then scrolled from 18 to 19, over two real reels. This is the "auto scroll when an ad loads while
  I am watching" and "1-2 real reels skipped" the user reported. Same cause for a wrong owner name taken from `A03` after a list update.
- Reliable index of what is on screen: the adapter position of the most visible child view of the list
  (`RecyclerView.getChildAdapterPosition`). `SponsoredReels.shownIndex` and `AutoNextReel` (position of the video's own item view) use it;
  `DESYNC` lines in the log show when the two differ. File names read the owner from the item of the video's own view, with a search by
  props as a fallback, and log the owner the old way for comparison.
- With "Hide sponsored reels" on, the hide (tree height 0) made the pager jump (`JUMP 19 -> 17`, "Unhid a reel", `HIDE reel 18` again,
  repeating), because items move between indices while their trees stay. Keep it off.
- Reel ad seen in this log: tree `X.0gw` ~49 nodes, **two flagged texts**, an advertiser name text without "Follow" (organic reels
  have name, "Follow" or "Subscribe", caption). So the old text rule does match this ad.

## 3b. Reel skipping rules (after the 2026-10-22 reports)

- Reported: the pager sometimes scrolled by itself when a sponsored reel loaded while another was watched, and 1 to 2 real reels
  were skipped. The skip now waits until, for 1.1 s, the current index, the tree at that index and the list size have not changed and
  the pager is idle (`getScrollState() == 0`), moves exactly one reel in the direction the user came from, and refuses when that
  reel is itself sponsored or not snappable. Auto next reel ignores videos not on screen and targets more than two reels away.
  Whether this is enough is unknown; look at the `reels` lines (`SKIP`, `JUMP`, `ON SCREEN`) of the next log.

## 3c. File names in the opened player and in stories (2026-10-23 logs)

- The player opened from a post (header "Reels" with a back arrow, a 5 to 10 item list, comment bar at the bottom) lists the item's texts as
  `Add a comment... | Mr Barishal Bd | (icon) | Follow | caption`. The Reels tab lists `Mr Barishal Bd | • | Follow | (icon) | caption`.
  The old "first name-like text" rule therefore named files `Add a comment...-Reel-...`. `getChildAdapterPosition` returned -1 in most
  of these lists, so the search by the video's props was what found the tree. Rule now: the name-like text just before "Follow" (or
  "Subscribe", "Join"), else the first name-like text; placeholders ("Add a comment", "Send message", ...) and age texts (`4h`) are never names.
- A story has no list. Its screen is recognised by `com.facebook.lite.widget.ProgressBarView` (a 4 px bar at the top; absent from the feed, Reels
  and the full screen player in these logs). The header is small app views (`X.1Hi`): the name (about 54 px high) above a second line
  (about 41 px high: the age `4h`, or `Sponsored`, which is 151 px wide in the ad). `Stories` reads their texts by value (component texts through
  `AIW`, string fields, depth 3, no parent link) and logs every header view and the texts found (`story` tag, "Header:" lines). Whether the
  texts are reachable from those views is **not verified**: if the file name is still `Facebook-Story-...`, read the "Header:" lines.
- Sponsored story seen: one progress segment (1030 px), header `Vibe: Magnetic Men's Society` / `Sponsored`, a photo (no video), caption,
  `Shop now`, round prev/next arrows (63x74 views at mid height on both edges). The download button was shown on it. Now: the header label (or
  `{"adid"` in a story video's tracking text) hides the button and taps the next arrow (setting "Skip sponsored stories", on by default).

## 4. Ads

- **Ad video mark**: the tracking JSON of an ad video starts `{"adid":"1202...","qid":...`; organic videos start `{"qid":...,"mf_story_key":...`.
  Seen on a Marketplace video (a booking.com ad; tapping it opened `FBLiteBrowserLiteInMainProcessActivity`, WebView `X.1qB`). This is
  language independent. `AdVideos` checks every FbVideoView child of every list, finds the item whose tree refers to the props (or to
  its JSON or id), and hides the card (non-paging lists) or marks the reel sponsored (Reels).
- **Marketplace layout** (log of 2026-10-22 17:2x, confirmed by screenshot): the Marketplace list is an `X.0zb` whose children are
  **views**, not direct videos: listing rows are `X.2oP` containers of 536x616 cards (`X.0j6`); an **ad block** is a separate list item
  (`X.2oP 1080x737`, tree `X.0gw` with 66 nodes) holding two advertiser header cells (name + "**Ad**" label + menu) and two ad cards (one a
  nested carousel `X.0zb 538x538`, one a `FbVideoView 536x536`). The label is the text **"Ad"** (in the feed it is "Sponsored"). The
  item tree's texts read: `Booking.com | Ad | ... | TOPPER Kitchen... | Ad`. Because the video sits inside a card view, a scan of the
  list's direct children never saw it. Fix: label rule at decode time (`SponsoredPosts.hide`: any child of container 30001 with a
  sponsored label text and a height under 1800 px is flagged hidden with height 0, like feed posts), and `AdVideos` now looks at
  video views at any depth and maps the item with `getChildAdapterPosition`. Not verified on a device yet.
- Text is stored with markup, e.g. `\\<SOH><ENQ>Ad\\1`; compare only after `clean()` (this is why `sponsoredLabel` was always false before).
- Ad tracking JSON (`props.A0a`) of the ad video: keys start `adid, qid, mf_story_key, is_sponsored, ...`; organic ones lack `adid` and
  `is_sponsored`.
- Feed rule (older, kept): a group header with `A2X && A2k` and references (`A0M`), hides the group. The log lines `FEED HIDDEN by rule,
  but no label found` (nodes=2) show it also hides small non-labelled groups; check for false positives.
- Text fallback: a "Sponsored" label in about 30 languages is logged (`SPONSORED-TEXT`) but not used to hide anything.

## 5. Stories

- A story video is a fullscreen `FbVideoView 1080x2211` directly under a FrameLayout, with a small `X.0zb 1080x121` beside it (not the
  Reels list). A story photo shows **no** video and only that small list among the interesting views. Where the photo address lives is
  unknown. `StoryPhotos` searches the large views by value for CDN picture addresses and logs every candidate (`story` tag); `ads IMAGE`
  lines list picture addresses found in stand-alone component trees. Next step: read those lines.

## 6. Download button

- Offered only for Reels (video in the snapping list), the full screen player (`FBFullScreenVideoView`) and stories (video of at least 75% of
  the window height outside a list). Not for videos playing inline while the feed scrolls. Bug found on 2026-10-23: `FeedItems.isPager`
  returned false until the list class had been resolved by something else, so `StoryPhotos` did not see the Home feed list and showed the button
  on feed photos. Fixed, and the photo size floor raised to 600x1000.
- Second bug of 2026-10-23: `FeedItems.resolve` was given the class loader of whatever view was asked about; framework views have a null loader,
  so the lookup of the list class failed once and stayed failed: every video then counted as a Story with no owner. It now always uses the extension's own
  loader.
- Owner names for inline feed videos were wrong (`Go to Reels` was the first text of the item tree); only Reels have been verified.

- Positioned on the video's own bounds by translation, updated every frame (`postOnAnimation`). The old version used the clipped visible
  rectangle, so the button slid down from the top while a Reel slid in.
- In Reels the button is placed above the real Like group, measured at runtime, not from the video's size (section 14).
- A story photo uses the same button, downloading to `Pictures/Facebook Lite`.

## 7. Debugging method

- Debug logging switch in Morphe settings; `Save log to Downloads`. `adb` and `logcat` are not needed (ColorOS hides app logs).
- Compile check without Gradle: JDK 21 with `java -m jdk.compiler/com.sun.tools.javac.Main -cp android.jar ...` (android.jar from the
  Sable/android-platforms repo), extensions compile on their own; stubs for `X.*` are in `extensions/hideads/stub`.
- `Mp4Remux` tests: ffmpeg (pip `imageio-ffmpeg`) makes AV1/VP9/H.264 + AAC test tracks; compare `ffmpeg -c copy -f framecrc` of the inputs and the output.

## 8. Open questions

1. Does hiding by `A2c` and `A0i = 0` after layout (not at decode time) really close the gap in Marketplace and in Reels (hide mode)?
   Look for `AD VIDEO hiding` and `HIDE reel` lines, then ask the user what they saw.
2. Reel ads: do they carry `adid` in the video props, and when does the next reel's video view attach (before it becomes current)?
3. Where is a story photo's address? Does `Stories` read the owner name from the header views (see 3c)?
4. What are the 29-node empty reel trees?
5. Do AV1 + xHE-AAC files play in the user's players?

## 9. Sponsored reels removed at decode time (after the 2026-10-26 report)

- Report: swiping or auto next sometimes lands 2 to 3 reels ahead instead of going over one sponsored reel. Cause: the old skip worked on
  items already in the pager (unsnappable flag set up to 500 ms late, then a programmatic scroll), so a stale flag or a late scroll moved
  over real reels. Hushfacebook (full Facebook) avoids this by filtering a page before the list holds it.
- Lite cannot delete a child (the server updates by index), so `ReelAds` collapses the reel instead (A2c hidden, A0i 0, A2z false) right after
  the props of the reel are decoded (`SponsoredPosts.afterDecode` -> `ReelAds.afterDecode`). The Reels list container is learned from the pager
  scan (`ReelAds.learn`: parent of the items' trees), so the feed and Marketplace are never touched. Rule unchanged: 2+ flagged text nodes (A32),
  not next to another detection, not more than 35% of a list. Re-evaluated at every decode event of the reel and undone when it is not sponsored.
- `SponsoredReels` no longer caches verdicts per tree (items are rebound) and no longer has a hide mode; it stays as the fallback.
- Log lines to read: `REELS LIST learned`, `DECODE-REMOVE`, `DECODE-RESTORE`, `DECODE detection ... ignored`.
- Open: does the tree of a reel have the Reels container as its direct parent (the `learned` line shows the container id and class)?
  Stories: Hushfacebook neuters the ad bucket sources of full Facebook's story viewer; the Lite story data path is not known yet.

### 9a. First log of the decode-time removal (2026-10-26 01:00-01:45)

- `REELS LIST learned: container id 30001, tree X.0hT/X.0hW`: the item trees' parent is the Reels list container, as assumed.
- The ad reels at 29 and 37 were collapsed (`treeHeight=0 treeHidden=true snappable=false`) and passed natively: `JUMP 28 -> 32` is the ad
  plus two empty ready-made items (the app's own non-snappable pairs, 1 node, height 0), not real reels. No SKIP line was needed.
- The `JUMP n -> n+3` lines with no `S` in the list are the same empty pairs, not skipped reels.
- Ad at 6: the viewer had already landed on an empty ready-made item (items at the end of the list are snappable shells) 125 ms before
  the server filled it with the ad, so it was current and blank until SKIP (1.1 s settle + up to 500 ms tick = 1.5 s). Now: `SponsoredReels.nudge()`
  scans 40 ms and 330 ms after a collapse, and a collapsed reel settles after 250 ms.
- `DECODE-RESTORE` then `DECODE-REMOVE` 1 ms apart (a reel decoded in place with fewer than 2 marked texts for a moment): a reel is only
  restored once it has at least 40 nodes, or when its detection was refused.
- Stories: the log (exported 01:54:39) has no sponsored story (all `sponsored=false`); the screenshot (01:55:22) shows one, with the download
  button already visible, so the "Sponsored" label is bound a little after the picture. Scan interval on a story screen 500 -> 100 ms,
  skip cooldown 1500 -> 1000 ms, the skip line logs how long the header was on screen. To find a data-layer hook for stories, export the
  log right after a sponsored story (Debug logging on): look for `ads DECODE chain` lines with `sponsoredLabel=true`.

## 10. Story ads without a progress bar, and reel skips from a stale index (log 2026-10-27 17:2x and earlier the same day)

- Sponsored story not skipped: none of the story screens in the log has a `ProgressBarView` (the 15:04 one had a 121x4 view), so `Stories.read`
  returned null and neither the skip nor the hidden download button ran, although the header view `X.1Hi 151x41` ("Sponsored") was on screen
  (`ads TREE` at 17:21:16 and 17:21:31). A story screen is now also recognised by its two full-height tap zones (views 40% and 60% of the window
  width, 432x2211 and 648x2211 on 1080 wide). The header band without a bar is the top 20% of the window. `story Header:` lines show `via=bar` or `via=tap zones`.
- Reel scrolled "2 videos ahead" while watching: every `SKIP` in the log came right after a list update (`LIST changed`, items 42 -> 46, 16 -> 26) that put an ad
  at the index the app still called current (`A05.A03` is stale after a reorder, see 3a). `shownIndex` was -1 or stale then, so the skip used the app index and
  moved the pager from the reel being watched over the ad to the next reel (`SKIP 21 -> 22`, viewer was on 20; `SKIP 9 -> 10`, viewer was on 7). Now a skip needs
  `shownIndex >= 0` and `shownIndex == A03`, and 1.1 s without any list size change. Look for `SKIP refused: reel on screen not verified`.
- Auto next reel never fired in that log (no `Reel ended` line).

## 11. Download button over the comment sheet, and empty creator Reels pages (report of 2026-11-10, build 536.0.0.11.107)

- **Comment sheet** (opened from a reel's comment icon, covers the lower ~85% of the screen from y 310 on a 2400 px screen): the
  download button stayed on top of it. The button is a view on the window's decor view, so it is drawn above every other layer; nothing
  hid it because the video view stays attached and "shown" under the sheet. The sheet is in the same window (the button is visible
  over it), so it is a view of MainActivity, not a dialog.
- Fix (unverified on a device): `Overlay.covering` does a paint-order hit test at the button's centre. The topmost painting view
  (a view with a background, a custom leaf view, a view group that draws, or a list `X.12u`; a plain `View` without background does not
  count; this extension's own views carry the tag `morphe-overlay` and are skipped) must belong to the video's own layer (the video or
  the list that holds it). If not, the button is hidden, and it comes back when the sheet closes. Checked every 120 ms. Only for videos
  that sit in a list (Reels, opened player): a story's two full-height tap zones are siblings of the video and would count as a cover.
- Debug log: `cover` lines. `Button hidden: covered ... by <chain>` names the view that covers the button (class, size, position, `bg`,
  `LIST`). `LAYERS changed:` lists the window's top layers (depth 5, lists not opened) whenever they change while a video plays, so the
  sheet's class and bounds show up when it opens. If the button still shows over the sheet, read the `LAYERS changed` block written when
  the sheet opened: the sheet is probably inside the Reels list itself (same layer as the video) or a plain `View` without background.
- **Creator "Reels" page says "0 Reels / No reels yet"** (page opened by tapping the creator's name in a reel). The user confirmed this is
  not the patch: the creator did not post their videos as reels, so Facebook's Reels page is empty while the main profile (3 dot menu >
  "View main profile") has videos in its Reels tab. Wanted: land on the main profile without those steps.
- `ProfileRedirect` (setting "Open profile when no reels", on by default): while no video plays, small lists (12 items or fewer) are read for
  the text "No reels yet" (English only). On a hit it taps the page's 3 dot button (a small view at the top right, else 62 px from the right
  edge and 50 px under the status bar on a 1080 px wide screen, scaled by width), waits for the text "View main profile" in a list (250 ms steps,
  up to ~2.5 s, then taps anyway) and taps the sheet's row (73 px above the bottom, left part). Synthetic touches through the decor view, like
  the story skip. Not verified on a device: the positions come from screenshots (2026-11-10). A page is tried at most twice per run and not
  again for 15 s.
- The Reels tab of the profile is **not** tapped yet: the tabs row moves with the profile's layout and sits next to the Follow and Message
  buttons (105 px above it), so a blind tap could follow the creator. After the redirect the log writes every list on screen with its item
  texts (`profile` tag, 2.5 s later); the tab's position has to come from that.

## 12. Multi-photo posts lose their photos (issue #29, log 2026-11-20, build 536.0.0.11.107)

- Report: after opening a post with several photos, the other photos vanish and one stays.
- Cause: the group rule of `SponsoredPosts` (tappable + tappable flag + references on a child of container 30001 = sponsored header, hide
  the whole group) also matches the **per-photo action rows** of a multi-photo post: 7 nodes (12 with a count), `A2X=6 A2k=2 A0M=2`,
  texts only icon glyphs (`\ue029` to `\ue02b`, like/comment/share) and a digit. Each photo and its action row share one group id
  (groups 64 to 67 and 110 to 112 in the log, one per photo), so hiding the row hid the photo too. The log shows them as
  `FEED HIDDEN by rule, but no label found`, `treeHidden=true`, `h=0`.
- Real ad headers in the same log: 14 to 17 nodes, `A2X=10 A2k=7 A0M=7`, texts advertiser name + `Ad` + icon glyphs. Note `sponsoredLabel` is
  false for them because the label text is `Ad` followed by icon glyphs, so the label rule alone never catches the feed ad.
- Fix: the group rule also needs a text with at least two letters in the header's subtree (`AdTrace.hasNameText`). Action rows never have one.
  Only a positive result is cached.
- To verify: open a multi-photo post, go back, open it again; the photos stay. `FEED HIDDEN by rule` lines must no longer list nodes=7/12
  icon-only rows. Feed ads must still be hidden (look for `HIDDEN by rule` with a header that has a name).


## 13. Saved multi-photo post opens with only comments (log 2026-11-21, build 536.0.0.11.107)

- Report: a post with 2+ photos opened from Saved shows only its comments; Back returns to Saved. Single-photo posts are fine.
- Cause: a post opened on its own is **one** child of container 30001 (group 58, 59 nodes, whole post inside) and, for multi-photo
  posts, that child is tappable with references. The group rule of `SponsoredPosts` took it for a sponsored header and hid it:
  `FEED HIDDEN by rule, but no label found group=58 ... nodes=59`, then `PAGER [0] ... treeHidden=true treeHeight=0`, leaving item
  `[1]` (comments, `nodes=119`). Real ad headers are 14 to 17 nodes.
- Fix: `SponsoredPosts.isPermalink` skips the child whose component holds the string `fb_permalink`. In the log the field is
  `0hd.A1R="fb_permalink"` on the root of that child only. The field is found **by value**: `resolve()` collects every instance
  `String` field of the component class (`X.0hd`) and `isPermalink` compares values, so a renamed field in a new build does not break it.
  `AdTrace.matchesFeedRule` uses the same check, so `feedRule=` in the log agrees with the real rule.
- How to find it again in a new build: turn on Debug logging, open a multi-photo post from Saved, search the log for `fb_permalink`
  (unobfuscated, stable) and note which `0hd.<field>` holds it. Check `FEED HIDDEN by rule` for a `nodes=` far above 17. The component
  classes `X.0hd`, `X.0hg`, `X.0hc` and fields `A0w`, `A2Z`, `A2m`, `A0M` are the same obfuscated names listed in this file's earlier
  sections; they come from the `DEEP` dumps (`<class>.<field>=value`) and have to be re-read from a new build's dump.
- To verify: open a multi-photo post from Saved; the photos and text show. The log has `KEEP permalink post` (up to 5 lines) and no
  `HIDDEN by rule` for a 59-node item. Feed ads must still be hidden.

## 14. Download button over the Like button (issue #37, log 2026-11-22, build 536.0.0.11.107)

- Report: on the reporter's phone the download button covers the Like button in Reels. It never did on the author's phone
  (Xiaomi M2102J20SG, 1080x2400).
- Cause: the author's phone runs at **density 2.05 (328 dpi), 527 dp wide, font scale 0.8**; a normal phone is about 2.6 and 360 to 411 dp.
  Facebook Lite sizes the Reels action column in **dp**: each group is 111x131 px here (54x64 dp), the groups sit 148 px (72 dp)
  apart, the last one is 99 px (48 dp), icons 67x69 px (33 dp). The old placement scaled fixed offsets by the video's width
  (a 702 px reference), so it was only right at the author's density; at about 2.6 the column is 1.28 times taller next to the same width.
  The reporter's screenshot agrees: Like sits about 256 dp above the video's bottom edge (525 px here, 672 px at density 2.625), within 1 to 2% of the estimate from the picture.
- Layout of a reel in this build (Reels tab, window 1080x2302): list `X.12u<RecyclerView` (1080x2211 from y 91), item `X.13n<...` , the
  video `X.1L2<FbVideoView` (1080x1920, **centred in the item**, y 237 to 2157), the column on the right at x 969: four
  `X.0jp<X.0jo<ViewGroup` (clickable; the first, Like, is also long-clickable) with `X.1Go<View` icon and count children, bottom at 2174,
  5 px above the comment bar `X.0jp<X.0jo<ViewGroup` 1080x123 at y 2179. The column hangs from the item's bottom, not from the video's,
  so the gap between the video's bottom and the column changes with the screen's aspect ratio too.
- Fix (`DownloadButton.likeOf` / `findLike`): no obfuscated name is used. In the video's item, take clickable views in the right quarter
  of the video, 24 dp or wider (up to a quarter of the video), 28 to 110 dp tall, with their top inside the video. Chain the ones with
  the same left edge and width (2 dp apart at most) and a gap of 24 dp at most; a chain of 3 or more is the column, its first view is Like.
  The button is centred on the column and 19 dp above Like's top, 37.5 dp wide (77 px at the author's density, as before). The view is
  looked up again when it is detached or hidden, at most every 400 ms. Without a column: 256 dp above the video's bottom, 26.3 dp from the side edge, all in dp.
  Story photos and videos outside a list keep the old width-based placement.
- Confirmed by the reporter on 2026-11-22: "The placement of the download button has been corrected".
- How to find it again in a new build: Debug logging > Views and layout, open a reel. The `layout` `SUMMARY` has `column chain: n=4 ... measured/assumed height=`
  and the right-zone candidates with their id names; if it says `column chain: none found`, read the `TREE` for four clickable groups of equal width stacked at the
  right edge. The `video` tag has `Like column found: ...` or `Like column not found, using the dp fallback`.

## 15. A second seek bar under the app's own (issue #37 follow-up, 2026-11-22)

- Report: after the placement fix, some reels show two seek bars (the app's thin one with a thumb at the video's bottom edge, ours
  below it). Random, not every video. The author has not seen it for some time.
- The app's own bar in this build, all inside the video view `X.1L2<FbVideoView`, plain Android classes with unobfuscated ids:
  `inline_seek_bar_layout` (LinearLayout, 1080x64 at the video's bottom, invisible while a reel plays) holding `inline_seek_bar`
  (SeekBar 1064x8, padding 33 px) and `inline_seek_bar_duration`; `inline_progress_bar_layout` with `inline_progress_bar` (ProgressBar,
  1080x33, invisible); `video_player_controls` with `skip_backward_icon`, `video_play_icon`, `skip_forward_icon`, also invisible until a tap.
- Suspected cause, **not confirmed**: `ShortControls.nativeOf` looks the app's controls up once per video and repeats only when the play icon
  and the seek bar are both missing. A lookup that runs before the seek bar exists, or that finds another `SeekBar`, leaves `appSeek` false
  for the whole video, so our bar stays under the app's when the app's bar shows. Whether the lookup lands before or after the app builds its bar is a race, which fits "random".
- Change: `appBarShowing` tries the cached seek bar, then scans the video's views for any `SeekBar` at least half the video's width that is showing
  (visible, in the window, effective alpha above 0.3). A bar found that way becomes the cached one.
- Log lines (tag `controls`, Player buttons): `App seek bar is not the one found at lookup: cached=... showing now ...` confirms the cause above.
  `Own bar is visible while a seek bar is shown but not counted: ... alpha chain ... visibleRect ...` marks the other possible cause:
  a bar that is visible but fails the `showing` test (alpha, or clipped).
- To verify: play many short reels and tap them; our bar must hide whenever the app's thin bar with the thumb shows. If a second bar still
  appears, send the log with Player buttons and Views and layout on: the two lines above say which cause it is.

## 16. Button at the top center, and the app's reel bar (issue #37, second report, 2026-11-23)

Device: OnePlus PJZ110, 1440x3168, density 3.5, Facebook Lite 536.0.0.11.107. Log: `fblite-morphe-log-20261123-010513.txt`.

### 16.1 Download button at the top center of the Reels screen
- Report: the reporter's screenshot shows the button in the top bar, horizontally centered, not above Like. The earlier "placement corrected"
  (section 14) was true for the reels he tried then; this one is a stale lookup.
- Log proof: `layout SUMMARY` at 01:04:43.5 lists `DownloadButton$Icon 131x131@665,137` (center 730,202) while the real column chain is
  `X.0jp 189x224` at x 1251, tops 1982 / 2234 / 2486 / 2738 (Like, Comment, Share, 3 dot). The same dump holds two clickable `X.0jp<X.0jo<ViewGroup`
  of 17x18 and 18x18 at y 335 and x 703 / 721: the 18x18 view at (721, 335) is exactly where the old formula puts the button
  (center x 730 = 721 + 18 / 2, top 137 = 335 - 19 dp - 131). A later dump (01:04:57.7) of another reel has the button at 1280,1784, correct.
- Cause: `likeOf` cached the Like view per video and trusted it while it was attached, shown and had a width. The app builds a reel from a pool of
  views and, when the next reel is bound, gives a pooled group another job. The group that was Like became a small button at the top of the
  video. It is still the same Java object, so the cache never noticed.
- Fix (`DownloadButton.likeOf`): the cached view must keep the size it had at lookup and must still pass the column test (`qualifies`:
  clickable, 24 dp or wider, 28 to 110 dp tall, in the right quarter, top inside the video). The column is looked up again every 600 ms
  even when the cached view passes (a pooled group can become Comment, which passes the test). A failed rescan keeps a view that still passes.
  Log: `Like column changed: <old> -> <new>` (tag `video`, Views and layout is not needed).
- The button now takes the slot above Like exactly: center x = the column's center, center y = Like's top - the column's pitch (top of Like
  to top of Comment, 252 px here) + the icon's center inside its group (29 + 55 px here). That gives 1814 here, the same step as Like to Comment.
  Without a column: 256 dp above the video's bottom, minus one pitch of 72 dp (fallback, dp only).

### 16.2 Two seek bars
- Screenshot: a thin bar with a thumb at the video's bottom edge (full video width) and our thicker bar below the video (inset). Same progress.
- The thin one is the app's own reel bar: `X.1py<SeekBar id=#a|#c 1440x87@0,2871`, a **sibling** of the video view `X.1L2<FbVideoView`
  inside the reel's item, visible in the tree of every reel (34 s and 262 s alike). The video's own `inline_seek_bar`,
  `inline_seek_bar_layout`, `inline_progress_bar` (inside the view, 1412x63 / 1440x56) are invisible while a reel plays.
- Cause: `ShortControls` looked for the app's seek bar only in the video view's subtree (`nativeOf`, `appBarShowing`, `findShownBar`),
  so the bar outside it was never seen and neither of the two diagnostic lines of section 15 fired. The log shows
  `Native controls: back=true play=true forward=true seek=true` (the `seek` is `inline_seek_bar`) and `Shown for X.1L2`, with no `App seek bar is not the one found`.
  Section 15's suspicion (lookup too early) was not the cause here.
- Fix (`ShortControls.holdReelBar`): while our bar is visible, the app's reel bar is held at alpha 0 (found by type, not by name: a visible `SeekBar`
  outside the video, at least half the video's width, whose center is within 48 dp of the video's bottom edge, looked up in the reel's item).
  A pre draw listener on the decor view keeps it at 0 if the app fades it in again, and its alpha is given back when our bar hides
  (comment sheet, paused off screen, next reel, 60 s or longer). Touches still reach it. Log (tag `controls`): `App reel bar held hidden under our bar: ...`, once per video.
- If a thin bar with a thumb still shows: send the log with Player buttons on; check that line is present for that video. If it is missing,
  the app's bar is not a `SeekBar` of that size: read its class in the `layout` `TREE` (Views and layout on).
- Not verified on a device: built from the log, no APK was run.

## 17. Reel without a seek bar, slow profile redirect, Back landing on the empty Reels page (log 2026-11-23 15:55, build 536.0.0.11.107)

### 17.1 No seek bar on a 91 s reel
- Log: `controls Not shown: video is 91 s, the app has its own controls` for the SWAGmodovars reel. The screenshot shows no bar at all.
- Cause: `ShortControls` skipped every video of 60 s or more on the assumption that the app draws its own bar. The app does not for every reel
  (the thin sibling bar of section 16.2 exists in the tree but is not drawn while the reel plays).
- Fix: a reel (video at least 1.5 times as tall as wide) of any length gets our bar. A long video that is not a reel is still left to the app.
  A long reel waits 700 ms (`LONG_GRACE_MS`) before our bar is drawn, so an app bar that shows up late does not flash next to ours.
  The existing rule still applies: while the app's own bar is showing (`appBarShowing`), ours stays hidden.

### 17.2 Redirect timeline (same log)
| Time | Step |
| --- | --- |
| 15:56:29.8 | tap on the creator in the reel (reel covered, `ScreenTransitionLoadingViewV2`) |
| 15:56:30.67 | Reels page text "No reels yet" seen, 3 dot button tapped (about 0.85 s after the tap) |
| 15:56:31.14 | sheet found by its shape after 450 ms, row tapped |
| 15:56:32.25 | profile list shows the tab row (network, about 1.1 s after the row tap) |
| 15:56:32.61 | Reels tab tapped after 3 stable polls of 100 ms, 32.72 list below the tabs changed |
- About 2.9 s in total. The network parts (Reels page, profile) cannot be shortened by the patch. The rest was trimmed:
  scan every 250 ms while a video is on screen (was 500), sheet polls 40 ms from 90 ms (was 60 from 150), tab polls 50 ms (was 100) with the
  same 3 stable polls, verify polls 60 ms. Expect roughly 0.5 to 0.7 s less.
- Not possible without the profile's id: skipping the Reels page and the sheet. "View main profile" is a server text and action
  (not in either dex), so there is nothing to call. Untested idea: tap the avatar or name on the Reels page; it may open the profile at once.

### 17.3 Back from the redirected profile
- Log: `Reels page [...] not redirected: left for its profile 3 s ago`. Back from the profile showed the Reels page (screenshot 3) and a second Back was needed.
- `MainActivity.onKeyDown/onKeyUp` run the app's own key handler (`X.0ap.A0P` / `A0O`), and `dispatchKeyEvent` only special-cases volume and D-pad keys.
  So a `KeyEvent` BACK down and up sent to `activity.dispatchKeyEvent` behaves like the real key.
- Change (`ProfileRedirect.goBack`): when a page that was left for its profile (`DONE`, matched by exact key or by the creator's name) is on screen
  again, the window is covered ("Going back") and BACK is sent. It waits up to 1.4 s for the page to go, retries after 1.3 s, at most 3 times,
  then leaves the page alone (old behaviour). `DONE` is now set when the Reels tab step ends, not 2.5 s later, and the scan runs every 120 ms for
  90 s after that, so the page is caught within about 100 ms.
- `DONE` is still cleared when the reel feed is back on screen (`noteViewer`), so the same creator is redirected again on the next tap.
- Log lines (tag `profile`): `Back from the profile landed on the Reels page [...], pressing Back again (try n of 3)`, then `Left the Reels page N ms after Back`
  or `Still on the Reels page N ms after Back`.
- Not verified on a device: built from the log and the smali, no APK was run. If the page stays after Back, send the log (Stories and profiles on).

## 18. Double tap: pause after the double tap, ugly feedback, doubled icons (screenshots 2026-11-23 16:14 and 16:19)

### 18.1 Why the video paused
- `FbVideoView` (`X.1L2`) installs `A06` (`X.3eF`, an `OnTouchListener`) on itself in `setupGestureDetector`. It feeds a `GestureDetector` with the listener `X.2mu` (type 1).
- `X.2mu.onSingleTapUp` does nothing for that type. `onSingleTapConfirmed` calls `A00(event, true)`, which toggles play / pause (`A5V`, `A0A`, the "tap" log).
- A `GestureDetector` confirms a single tap about 300 ms after the DOWN, unless a second tap follows. Our zone took the second tap (the app never saw it), so
  the app confirmed the first tap alone and paused the video. The old fix (restore the play state at 200 ms and 700 ms) raced that confirmation.
- Fix: with the second tap of a pair a `MotionEvent.ACTION_CANCEL` goes to the video's own touch handler (`video.dispatchTouchEvent`). `X.3eF.onTouch` passes it to the
  `GestureDetector`, whose `cancel()` removes the pending TAP message. The pair window is 280 ms (was 300) so the second tap always comes before the confirmation.
  The play state is still checked at 120, 300, 520, 800 and 1100 ms and put back if it differs from the state at the first tap.

### 18.2 The app's own double tap (`X.2mu.onDoubleTap`, type 1)
- Direction from the touch x: right of the middle + 65 px forward, left of the middle - 65 px back, the 130 px in the middle does nothing.
- It seeks by `FbVideoView.A0z` (the skip step) through `A0p`, then shows ONE of the two icons of `GenericVideoViewViewBinder` (`A07` / `A08`, the same views as
  `skip_forward_icon` / `skip_backward_icon`), hides the other icon and the play icon, and hides it again after 500 ms.
- It is only on for some players (`A0L(X.1L2)` or `extraConfig.A1M`). Screenshot 2 (1080x1312 video in the Reels tab, not a reel shape and not full screen) is such a
  case: our zones are off there and the app's own icon shows at 65.5 dp right of the middle of the video view.

### 18.3 Feedback now
- The big 42 dp translucent disc with "+10 s" is gone. A double tap shows the same round icon as our row's back / forward buttons (`ShortControls.newSkipGlyph`,
  40 dp, 65.5 dp from the middle of the video), only the one side that was tapped, 350 ms plus a 150 ms fade.
- It is not drawn while the app's own `skip_backward_icon` / `skip_forward_icon` are showing or while our row's skip buttons are visible (`ShortControls.skipButtonsShowing`).
  The seek itself still happens.
- Log lines (tag `doubletap`): `Zones on for ...`, `Play state put back to playing|paused` (only when the second line of defence had to act).
- Not verified on a device.

### 18.4 Right zone too narrow (log and screenshot 2026-11-24 01:21)
- Video 1080x1920 at y 296. The right zone was 60 to 82 % of the width, so a double tap on the far right (a tree in the picture, 85 to 100 %) was not ours and the
  app got both taps. The left zone (0 to 40 %) and the strip near her neck (60 to 82 %) worked.
- The right zone is now 60 to 100 % of the width. Touches inside it from 82 % of the width and 58 % of the height down are ignored by it (passed on at once, no pair is
  started): the download icon (about 66 to 70 % of the video height), Like, Comment, Share and the mute / 3 dot buttons stay as they were.
- The log of this run has no `Play state put back` line, so the cancel of section 18.1 kept the first tap from pausing the video.

## 19. Download button jumps down when a reel is Liked (screenshots 2026-11-24 01:29, 1080x2400)
- Not liked: button center at y 1605, Like icon at 1750. Liked: Like icon still at 1748 (a blue circle), button at 1650 (45 px lower), Comment and Share unchanged.
- The button was placed from the Like group: its top, minus the Like to Comment step (148 px), plus the center of its tallest visible child (`iconCenter`).
  Pressing Like swaps what is inside that group (the reaction icon, an animation view), so the tallest child, and with it the center, changes. Why exactly it is 45 px was not
  visible in the logs (they were taken before the screenshots).
- Change: the anchor is now the second group of the column (Comment), which does not change when Like is pressed. The button center is
  Comment top - 2 x step (Comment to Share, 148 px) + the center of the Comment icon. Same spot as before to within a few px.
- New log line (tag `video`) when the button moves more than 6 dp while the video itself does not: `Download button moved N px: anchor top ... pitch ... icon center ... anchor ...`.
  If the button still jumps after Like, send the log of that run.
- Not verified on a device.

## Facebook Lite 543.0.0.6.108: hide sponsored posts

Found statically from the 543 dex (2026-12-26). Not yet checked against a debug log from a device.

| Role | 536 | 543 |
|---|---|---|
| Props decoder (replaced) | `X.1E8` | `X.15H` |
| Component interface / base class | `X.0hc` / `X.0hd` | `X.0hS` / `X.0hV` |
| List container / its children | `X.0hg`, `ADt()` | `X.0hk` (extends `X.0hc`), `AFc()`, fields `A0S` or `A04` |
| Id, group, height, hidden, parent | `A1c`, `A0w`, `A0j`, `A2e`, `A19` | `A1e`, `A0x`, `A0k`, `A2g`, `A1A` |
| Text component, its text | `X.0i5`, `AHV()` | `X.0i7`, `AJg()` |
| Decode input / target | `X.0Fn` / `X.1I5` | `X.0ES` / `X.18u` |
| App class loader | `X.09V` | `X.08S` |

- Hidden, height, id and text are confirmed by how the app reads them: `X.0hV.ASr()` returns `A2g`, and the renderer and
  hit test skip such nodes. The group field `A0x` is the least certain one.
- The 543 rule uses the "Sponsored" label and the group id. The 536 markers (`A2Z`, `A2m`, `A0M`) were not mapped.
- Sponsored reels and reel video ads: `hideads543/SponsoredReels` and `AdVideos` (names in their comments). Feed and
  Marketplace video cards are not handled by `AdVideos`.
- Debug logging writes `FEED` lines (tag `ads543`): each child of the feed with its group, height, label and texts.
- Debug logging also writes `REELS` lines (tag `reels543`): one letter per item (`S` label, `V` video ad, `s` ignored,
  `.` organic, `?` no tree) and the texts of the reel on screen.

### Log of 2026-12-26 10:58 (543, RMX1901)

- Marking an ad unsnappable does not stop a swipe from landing on it: `X.11w.A04` looks at `A0N` only when a server
  flag is on. The scan moves the pager on instead.
- The old skip waited 1100ms without any change of the item count or tree, and ran once in the session.
- Two ads can be next to each other, so the neighbour rule of 536 is not used.
- The decode-time collapse never ran and was removed.
- The 536 patch "Hide sponsored posts" and `extensions/hideads` were removed. `[s]` in older `REELS` lines was the
  neighbour rule.

### 544.0.0.11.106 (replaces 543 support)

Every name the hide patch uses was reshuffled. Matched by code structure, members checked in the 544 dex:

| 543 | 544 | what |
|---|---|---|
| X.15H | X.155 | props decoder (X.0hS, X.0ES, X.18u, X.0hc became X.0hb, X.0Ei, X.183, X.0hf) |
| X.0hV, X.0hk, X.0i7.AJg | X.0hc, X.0hl, X.0i6.AJh | component base, list container, text |
| X.08S | X.083 | the app's class loader, in the APK's dex |
| X.11B.ASs | X.10O.ASw | pager |
| X.10C, X.106 | X.0zQ, X.0zK | list item, its render object |
| X.0zb, X.11w, X.0zc | X.0yp, X.119, X.0yq | snap, scroll handler, child position |
| X.0uY | X.0tg | FbVideoView props (field A0F, unchanged) |

Field and method letters did not change apart from those shown. `extensions/hideads543` became `extensions/hideads544`.

