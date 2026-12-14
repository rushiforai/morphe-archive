# RIF views preview

The 0.3.0-dev.5 prerelease targets Reddit 2026.40.0 (2640091). See the [setup instructions](README.md#add-to-morphe-manager) for the two independent Morphe switches. Both default to off.

## Feed controls

The title sends Reddit's `OnClickLink` event with `ClickLocation.TITLE` to open the post. The count and inline comments button send `OnClickOpenComments` to jump to the replies. Holding the title toggles the inline action row and consumes the gesture. The thumbnail and subreddit retain their own callbacks.

Home reserves 42 dp for the tabs in the list's scrollable top padding. The view reads Reddit's own header transition fraction during AndroidView updates. Scrolling moves the panel without rebuilding the tabs for each animation frame. Community and Popular retain their own toolbar layouts.

[HomeSort.java](extensions/src/main/java/net/holcroft/reader/HomeSort.java) builds the scrolling tabs. The six Top and Controversial periods follow RiF's `thread_sort_top_subtypes`. Reddit performs the sorting and pagination.

| Feed | Selection and refresh |
| --- | --- |
| Home | A session selection supplies the sort to the foreground query builder and response mapper. Skip the Best preload while a different sort is selected. Best restores the original arguments. |
| Popular | A separate session selection supplies the sort and range to Reddit's Popular query. |
| Community | Send Reddit's external sort event and read back the selection from the loaded feed. Reddit manages the community's sort preferences. |

Home and Popular use Reddit's sort-change refresh. The session choices reset when the app process exits or the feed switch is turned off. Saved opens Reddit's own Saved screen. If a ranked Home feed is empty, the user can open Popular with that ranking or choose Best to return to the normal Home list.

## Visual reference

The implementation uses equivalent Android views derived from the layout and value resources of RiF 5.6.22 in list mode with Large text. Reference files include `threads_list_item.xml`, `threads_list_item_info_layout.xml`, `vote_up_down.xml`, `thumbnail.xml`, `comments_list_item.xml` and the dimensions, colours, strings and plurals under `res/values`. The extension contains no RiF networking, authentication or storage code.

| Element | Preview |
| --- | --- |
| Post | 14sp title, 12sp metadata, 5dp horizontal text padding |
| Votes | 40 × 70dp column, 14dp score |
| Thumbnail | 70 × 70dp |
| Comment | 12sp header, 13sp body, 8dp top gap when actions are closed |
| Nesting | 1dp rule with 5dp left and 4dp right spacing per level |
| Light colours | #cde3f9 bar, #0000ff unread, #551a8b read |

## Reply lines

[CommentGuides.java](extensions/src/main/java/net/holcroft/reader/CommentGuides.java) follows RiF 5.6.22’s CommentIndentView. Each level adds 10 dp, up to ten levels. A 1 dp line starts 5 dp into each step. Both renderers use the same centre position before rounding to pixels. Grey is #3f3f3f in dark mode and #dfdfdf in light mode. The optional Morphe palette uses the same one-based depth in both renderers.

Reddit still handles rich comments. While RIF comments is on, the patch adjusts the native line drawing, depth inset and text margins to match compact rows. With RIF comments off, Reddit keeps its own positioning.

## Integration

- [RifViewsPatch.kt](patches/src/main/kotlin/net/holcroft/morphe/reddit/reader/RifViewsPatch.kt) registers the settings and inserts the view hooks. The feed switch requests Reddit's thumbnail model at the layout getter without overwriting the stored layout. Some per-feed layout overrides may still use Reddit rows.
- The feed hooks run at the start of FeedPostSection and PostPreviewSection. The thread mapper associates title and metadata before Reddit splits them into separate elements. The custom header suppresses the duplicate title only when bound. The user comment lambda supplies comment state and its event sink.
- [Reader.java](extensions/src/main/java/net/holcroft/reader/Reader.java) connects Compose to Android views. [Reddit.java](extensions/src/main/java/net/holcroft/reader/Reddit.java) adapts host state and callbacks to [Row.java](extensions/src/main/java/net/holcroft/reader/Row.java). [ReaderView.java](extensions/src/main/java/net/holcroft/reader/ReaderView.java) builds the rows and action strips. Reddit owns the list, pagination, Glide image loading, viewer, navigation, event handling and reply editor.
- The class names, fields and Compose signatures are build-specific. Recheck the adapters and method fingerprints before adding another Reddit version. The earlier Reader patch retains its own compatibility list.

## Feed regression checks for dev.5 on 13 December 2026

Reproduced on dev.4 in an Android 15 guest emulator (1080 × 2400, 420 dpi). A swipe hid the Home toolbar but left the tabs over the list. Tapping a title opened the thread at its comments. The emulator reported cold-start timeouts while setting up the dev.4 baseline.

Rebuilt a fresh 2640091 split bundle with the dev.4 commands below using `reddit-reader-0.3.0-dev.5.mpp`, `feed/scroll3.apk` and `feed/scroll3.json`. Desktop applied 93 patches. Both patch loaders, the new feed bindings, comment ad and guide hooks, APK v2 signature and alignment passed.

| Local test file | SHA-256 |
| --- | --- |
| reddit-reader-0.3.0-dev.5.mpp | `97BF76DEDD8EDBD259EDD2C6BD9DE901F35F9A49111A2A457E77E196136343B3` |
| feed/scroll3.apk | `13101C9F994AFA23E81CF714824A9C5FADA85D5BA63807B9AAB849195F012B66` |

On the same emulator, scrolled Home in both directions and checked that the tabs hid with the toolbar, the list used the space and the labels returned. On the same image post, tapping the title showed the post first, tapping the count jumped down to replies and holding the title opened inline actions. These checks used a guest session.

An intermediate build sometimes left a blank row after returning to Home. Added a layout check for a bound post whose child still has zero width. The final build passed the Home return test with another post from that community and the original post from the community list. The original Home ranking had changed, so the exact case remains unconfirmed.

## Feed verification for dev.4 on 13 December 2026

Rebuild from the original Reddit 2026.40.0 (2640091) split bundle, using JDK 21 and Android build-tools 36. From the local build directory, use the following checks.

```powershell
java -Xmx4g -jar morphe-desktop-2.7.0-all.jar patch reddit-2026.40.0-2640091-arm64.apkm --patches reddit-reader-0.3.0-dev.4.mpp --enable "RIF views" --out feed/fourth.apk --result-file feed/fourth.json
python ../reddit-reader-source/scripts/verify-views.py reddit-reader-0.3.0-dev.4.mpp feed/fourth.json
java -cp morphe-desktop-2.7.0-all.jar ../reddit-reader-source/scripts/VerifyHomeFeed.java feed/fourth.apk
java -cp morphe-desktop-2.7.0-all.jar ../reddit-reader-source/scripts/VerifyCommentGuides.java feed/fourth.apk
java -cp morphe-desktop-2.7.0-all.jar ../reddit-reader-source/scripts/VerifyCommentAds.java feed/fourth.apk
apksigner verify --verbose feed/fourth.apk
zipalign -c -P 16 4 feed/fourth.apk
```

Desktop applied 93 patches. Both loaders, APK markers, feed hooks, comment ad and line hooks, APK v2 signature and alignment passed.

| Local test file | SHA-256 |
| --- | --- |
| reddit-reader-0.3.0-dev.4.mpp | `3A72DD838C21088E9C1D2E44C858E8C533833F108A511EB948660B5BF5B76A44` |
| feed/fourth.apk | `8F71E7B5A2D0018E1C9A1DFDB1DF1A7CD70D25AD5EE8570589682A65036F2222` |

Tested with a guest account on an Android 15 emulator at 420 dpi. Holding a Home title revealed the inline actions. Tapping the title opened the discussion with comments visible. Tapping a thumbnail opened the post gallery. Saved showed the native Posts and Comments tabs and guest empty state.

Guest Home returned no posts for Top → All time. The link opened Popular with the same sort and posts from previous years. Hot and New returned different recent posts there. Returning to Home and choosing Best restored the list. On r/AskReddit, Top → Today returned posts under 24 hours old. Signed-in Home rankings and populated Saved lists remain unverified.

## Comment line verification for dev.2 on 13 December 2026

Built using [build-reader-bundle.py](scripts/build-reader-bundle.py) with the pinned upstream 2.6.0-dev.11 bundle and the tools listed in the README. The build includes the patch classes for both loaders and the D8-compiled `extensions/reader.mpe`. From the local build directory, with JDK 21 and Android build-tools 36 on PATH, the Desktop test used the following commands.

```powershell
java -Xmx4g -jar morphe-desktop-2.7.0-all.jar patch reddit-2026.40.0-2640091-arm64.apkm --patches reddit-reader-0.3.0-dev.2.mpp --enable "RIF views" --out indent/guides.apk --result-file indent/result.json
python ../reddit-reader-source/scripts/verify-views.py reddit-reader-0.3.0-dev.2.mpp indent/result.json
java -cp morphe-desktop-2.7.0-all.jar ../reddit-reader-source/scripts/VerifyCommentGuides.java indent/guides.apk
apksigner verify --verbose indent/guides.apk
zipalign -c -P 16 4 indent/guides.apk
```

The Desktop run applied 92 patches including Reddit Reader and Start as guest. Bundle and rebuilt APK marker checks, APK v2 signature verification and alignment passed. The hashes identify the tested local files. Signing a new build with another key changes the APK digest.

| File | SHA-256 |
| --- | --- |
| reddit-reader-0.3.0-dev.2.mpp | `11AE52F1A87684C9F2B691AEB7E9365E327E2361054C7A2115A816C106D916C6` |
| indent/guides.apk | `9AD8749E658B5261009EB8C8204603C58A4585F905462905CD931CA47AE9299E` |

In dev.2, tested a guest thread with nested text, quotes and links in dark mode at 420 dpi. The first two lines were at x=14 and x=40 in both renderers. The first line stayed #3f3f3f across row boundaries with colours off. With Rainbow enabled, the same lines were #e53935 and #fb8c00. Expanded additional replies and checked the alignment again.

Comparing the same dark-mode viewport with colours off and on, only the six pixel columns containing the two guides changed. The spacing calculation also passed checks at eight densities and input depths from -1 to 30.

On a fresh light-mode emulator, Reddit kept its wider spacing with RIF comments off. With RIF comments on, both renderers used #dfdfdf at the same positions as dark mode. Android reported one cold-start timeout (no response to onStartJob) with RIF comments off. The thread loaded after choosing Wait. The timeout did not recur on reopening the thread with RIF comments on.

The previous dev.1 release was tested in a guest session on an Android 15 Google APIs x86_64 emulator with ARM64 translation, 1080 × 2400 at 420 dpi. Exercised each switch independently, both enabled together, reopening the app, opening a thread from the feed, comment actions, branch collapse and expansion, thread refresh, back navigation, thumbnail opening and swiping between gallery images. An earlier development build had a cold-start input timeout. It did not recur in the final test.

The local test gallery (excluded from the release) compares captures of the same patched Reddit app with the switches off and on. Both sides retain the earlier Reader defaults. This comparison does not establish pixel parity with the original RiF app.

## Remaining differences and testing gaps

Reddit still supplies the surrounding navigation, inline media, some flair and controls, deleted or restricted rows, and complex comments such as links or embedded media. The action strips cover a subset of RiF actions. Some compact models omit author or domain. Labels are in English. The reply editor is outside this preview.

Signed-in voting and posting, physical devices and patching through the Android Manager UI remain unverified. The Desktop-signed test APK is for the emulator. Use the local bundle with your existing Morphe signing key for a phone build.
