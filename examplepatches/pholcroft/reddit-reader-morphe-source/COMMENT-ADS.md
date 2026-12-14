# Hidden comment ads on Reddit 2026.40.0

Version 0.3.0-dev.3 adds **Complete hidden comment ads** for build 2640091. It depends on **Hide ads** and uses the existing **Settings → Morphe → Ads → Hide comment ads** switch. Restart Reddit after changing the switch.

## Why change the loader

The reported symptom is a visible post with no replies for ten seconds or longer. On the affected phone, disabling ad hiding restored normal loading.

The [upstream patch](https://github.com/MorpheApp/morphe-patches/blob/v2.6.0-dev.11/patches/src/main/kotlin/app/morphe/patches/reddit/ad/HideAdsPatch.kt) returns before CommentsViewModel starts LoadAdsCombinedCall. It separately marks the ad state complete to suppress placeholders. That flag does not publish the result that Reddit's comment tree observes. The upstream dev.13 prerelease has the same behaviour.

[CommentAdsPatch.kt](patches/src/main/kotlin/net/holcroft/morphe/reddit/reader/CommentAdsPatch.kt) restores the combined call. When hiding is enabled it directs the post-detail ad loader to its own no-ad branch before the network branch. Reddit emits a result containing no ad links or ad views and empty maps for the tree. Its normal handler clears the previous ad maps and publishes Loaded(false). With hiding disabled, the original ad loader runs. The upstream placeholder and feed hooks remain unchanged.

The comment tree observer can update an existing tree on that signal. This does not establish a universal wait for the signal before the first reply. There is no change to Reddit's comment requests, caching, sorting or account handling.

## Reproduce the checks

Build the bundle as described in the [README](README.md#build). Run these checks from the local build directory with JDK 21, Morphe Desktop 2.7.0 and Android build-tools 36. Create the ads output directory first.

```powershell
java -Xmx4g -jar morphe-desktop-2.7.0-all.jar patch reddit-2026.40.0-2640091-arm64.apkm --patches reddit-reader-0.3.0-dev.3.mpp --enable "RIF views" --enable "Complete hidden comment ads" --out ads/fixed.apk --result-file ads/fixed.json
python ../reddit-reader-source/scripts/verify-views.py reddit-reader-0.3.0-dev.3.mpp ads/fixed.json
java -cp morphe-desktop-2.7.0-all.jar ../reddit-reader-source/scripts/VerifyCommentAds.java ads/fixed.apk
java -cp morphe-desktop-2.7.0-all.jar ../reddit-reader-source/scripts/VerifyCommentGuides.java ads/fixed.apk
apksigner verify --verbose ads/fixed.apk
zipalign -c -P 16 4 ads/fixed.apk
```

The build applied 93 patches. Both bundle loaders, the comment guide hooks, APK signature and alignment passed. The new DEX check rejects the previous Reader dev.2 and upstream Morphe 2.6.0-dev.13 APKs at the missing loader check. It verifies the branch destinations, native empty payload and emission in the rebuilt dev.3 APK.

| Tested file | SHA-256 |
| --- | --- |
| reddit-reader-0.3.0-dev.3.mpp | `16A7618D802965392C15FE6DACFCCD37B1BD7F6EAB9C88D1CF9954BC709C6C82` |
| Local Desktop-signed APK | `D2FCF01B0EEEFB4B8F3FCCE0F2363D93C3F2557DAAFD7E84CE6DADC4E9E55F4B` |

## Device checks

The Android 15 emulator used guest browsing. The upstream control showed a real conversation ad with hiding off. Some opens were slow with hiding off as well as on. Startup stalls, cached posts and variable ad fills make those runs unsuitable for estimating a speedup on the phone.

With dev.3 installed on a clean emulator, the same [public thread](https://www.reddit.com/r/AskReddit/comments/e9o35g/) displayed comments without a conversation ad in both the native and RIF layouts. The RIF run had both RIF switches and both hide-ads switches enabled. The first captured reply frame was between 6.49 and 9.00 seconds after the open command. The log interval from the first mounted thread header to the first mounted compact comment was 5.10 seconds. That interval includes loading and rendering, and the leading linked reply uses Reddit's native layout.

The emulator had cold-start timeouts, including a launcher timeout before entering a thread. Two emulator sessions exited during sampling. Only completed captures with visible replies were counted. The single completed RIF timing is insufficient for a before-and-after speed comparison. This prerelease still needs testing on the affected signed-in phone.
