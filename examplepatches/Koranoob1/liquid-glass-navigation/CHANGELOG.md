# Changelog

Unofficial Liquid Glass Navigation bundle, a full Morphe Patches derivative. Written by the build workflow; do not edit by hand.

## [3.0.304](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.304) (2026-12-31)

<!-- liquid-glass: V12.68 -->
<!-- upstream: v2.8.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** This bundle is for YouTube only now. The patches of YouTube Music and Reddit are taken out, which makes it about a third smaller. For those apps use the official Morphe patches. The patches of YouTube are as before

## [3.0.302](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.302) (2026-12-31)

<!-- liquid-glass: V12.67 -->
<!-- upstream: v2.8.0 -->

### 🐛 Bug Fixes

* **YouTube / YouTube Music - Spoof video streams:** "Morphe MicroG API spoofing" is taken out, as this private service is only for the official Morphe patches and not for a fork like this one. YouTube Music now uses "Spoof video streams", which is turned on again by itself. YouTube uses "Morphe MicroG local spoofing" as before

## [3.0.301](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.301) (2026-12-31)

<!-- liquid-glass: V12.59.1 V12.59 V12.58 V12.57 V12.56 V12.55 V12.54 V12.53 V12.52 V12.51 V12.50 V12.49 V12.48 V12.47 -->
<!-- upstream: v2.8.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** Works with the official 2.9.0-dev.4. A place whose glass is turned off under the official "Glass player controls background" now has no glass

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** Holding a Shorts button did nothing anymore after scrolling through some Shorts

### ✨ New Features

* **YouTube - Liquid Glass UI:** The circle of a held Shorts button now stretches into a wide pill, so its icon stays in the middle of the glass

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The swollen circle of a held Shorts button no longer covers the count or name below it. It grows less, and mostly upwards

### ✨ New Features

* **YouTube - Liquid Glass UI:** The circles of search and more at the top of the Shorts, and those of image posts, also swell while they are held

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The circle of a held Shorts button sometimes did not swell or went back too early: when the finger moved a little, when the app drew its buttons again, or when two pages were over each other

### ✨ New Features

* **YouTube - Liquid Glass UI:** Holding a button of a Short (like, dislike, comments, share, remix) makes its circle swell into a large, clear drop of glass that swings back when you let go. A tap shows it for a moment, a swipe does not

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the menus is now drawn by our own code instead of inside the official menu glass, so new official versions break it less often. It looks as before

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the Shorts buttons now finds its buttons itself instead of inside the official patch that adds buttons to the Shorts player, so new official versions break it less often. It looks and works as before

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the navigation bar is now drawn by our own code instead of inside the official capsule, so new official versions break it less often. It looks and moves as before

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The drop of glass on the player seekbar (V12.49) is taken out, as it looked like a solid pill and covered the line and the "most replayed" graph. The dot of the app is back

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the player buttons no longer uses the official glass code, so new official versions break it less often. It looks and moves as before. If the official Liquid glass of the player buttons is turned on or off, restart the app

### ✨ New Features

* **YouTube - Liquid Glass UI:** The dot of the player seekbar grows into a clear drop of glass while you drag it, which bends the video and the line behind it, and is the dot again when you let go. It is part of the setting "Player button glass"; a custom seekbar thumb is kept

### ✨ New Features

* **YouTube - Liquid Glass UI:** The render quality "Eco" now also lowers the battery use of the player button glass: it follows the video about 15 times a second instead of up to 30, so it is a bit less smooth. Balanced and High are as before

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** Shorts buttons below a video that is not as tall as the screen all had the color of the bottom edge of the video. The glass of each button now shows what is really behind it, and a color of the last Short no longer stays if no button is over the video

## [3.0.272](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.272) (2026-12-26)

<!-- liquid-glass: V12.46 -->
<!-- upstream: v2.8.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass of the Shorts buttons uses less battery: only the column of the buttons is drawn again instead of the whole screen, and a video that hardly changes behind the buttons is copied half as often and not drawn again

## [3.0.269](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.269) (2026-12-26)

<!-- liquid-glass: V12.45 -->
<!-- upstream: v2.8.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass of the player buttons uses less battery: the picture of the video is smaller where that is not seen, a video that does not change is looked at less often, and nothing is copied for buttons that are hidden or left alone at the top

## [3.0.268](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.268) (2026-12-26)

<!-- liquid-glass: V12.44 -->
<!-- upstream: v2.8.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** The settings show the real glass while you change them: styles and sliders take effect in the preview at once, and the page behind it can be dragged. The bar itself still changes after a restart

## [3.0.267](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.267) (2026-12-26)

<!-- liquid-glass: V12.43 -->
<!-- upstream: v2.8.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** The buttons at the top of the player are glass too: minimize, cast, captions, settings and the buttons added there. The autoplay switch is as before

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass of the previous, play and next buttons was too large when the player is above the page. It is large only in full screen now

## [3.0.266](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.266) (2026-12-25)

<!-- liquid-glass: V12.42 -->
<!-- upstream: v2.8.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** New glass for the player buttons, measured from Apple's film of its player and from a picture of an iPhone: the colors of the video stay alive in it, and its edge is one soft light from above left instead of a dark and a white line
* **YouTube - Liquid Glass UI:** The glass of the previous, play and next buttons is as large as on an iPhone. The icons and the areas that can be touched are as before
* **YouTube - Liquid Glass UI:** The glass of these three buttons comes a bit too large and settles like a drop of water, and swells as it goes

## [3.0.265](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.265) (2026-12-25)

<!-- upstream: v2.8.0 -->

Official Morphe Patches 2.8.0:

### ✨ New Features

* **GmsCore support:** Use Morphe MicroG 8.0 with package name `app.morphe.android.gms` ([#6876](https://github.com/MorpheApp/morphe-patches/issues/6876)) ([47f83cc](https://github.com/MorpheApp/morphe-patches/commit/47f83cc11a2c705e865eeef4ee561a03b3c2a1e1))
* **Reddit - Customize post layout:** Add option to hide the menu button of posts in the feeds ([#6900](https://github.com/MorpheApp/morphe-patches/issues/6900)) ([9a6a3dd](https://github.com/MorpheApp/morphe-patches/commit/9a6a3dd65e47f651273faa0d5397c33f3ad0e8a7))
* **Reddit - Download location:** Add a {title} token for the title of the post ([#6942](https://github.com/MorpheApp/morphe-patches/issues/6942)) ([19dc73e](https://github.com/MorpheApp/morphe-patches/commit/19dc73e4c884110db58c7e9665c5352f0939567f))
* **Reddit:** Add `Hide pinned posts` patch ([#6804](https://github.com/MorpheApp/morphe-patches/issues/6804)) ([3c6979d](https://github.com/MorpheApp/morphe-patches/commit/3c6979d7643a71952322fc0b0c2d8c2f27ee1155))
* **Reddit:** Add `Hide search bar logo` patch ([#6935](https://github.com/MorpheApp/morphe-patches/issues/6935)) ([28d71b1](https://github.com/MorpheApp/morphe-patches/commit/28d71b1e60618c31df500bcf5a1d8b792e39d772))
* **Reddit:** Add `Recently visited community limit` patch ([#6808](https://github.com/MorpheApp/morphe-patches/issues/6808)) ([079d94b](https://github.com/MorpheApp/morphe-patches/commit/079d94b7f294e387a347dd67f0241d8c8f5d5528))
* **YouTube - Ambient mode:** Add Watch page ambient colors ([#6834](https://github.com/MorpheApp/morphe-patches/issues/6834)) ([9ad976e](https://github.com/MorpheApp/morphe-patches/commit/9ad976e05f842c42dd79ee2422ddac7fea6085d5))
* **YouTube - Captions:** Hide captions while dragging down in fullscreen ([#6901](https://github.com/MorpheApp/morphe-patches/issues/6901)) ([67d9495](https://github.com/MorpheApp/morphe-patches/commit/67d94955a2603814ec1301fcb74df605ac2ce948))
* **YouTube - Disable double tap actions:** Add option to disable the double-tap seek pill ([203aaa6](https://github.com/MorpheApp/morphe-patches/commit/203aaa6880855111fa174d533d6cbe7dca014289))
* **YouTube - Force animations:** Move the seekbar progress of the Shorts player continuously ([206bdae](https://github.com/MorpheApp/morphe-patches/commit/206bdae575959d4640a3463b8966adc37fd641db))
* **YouTube - Glass player control buttons:** Add an option to hide the light edge ([#6952](https://github.com/MorpheApp/morphe-patches/issues/6952)) ([2b0f63e](https://github.com/MorpheApp/morphe-patches/commit/2b0f63e6c593db449445f87df214c9876e537e81))
* **YouTube - Hide layout components:** Show full video titles in feeds ([#6807](https://github.com/MorpheApp/morphe-patches/issues/6807)) ([2b6bb13](https://github.com/MorpheApp/morphe-patches/commit/2b6bb13585c6e7a9ae9b91e6b87ebc093388cc7a))
* **YouTube - Hide video action buttons:** Add an option to hide the like count ([#6955](https://github.com/MorpheApp/morphe-patches/issues/6955)) ([6583b1b](https://github.com/MorpheApp/morphe-patches/commit/6583b1b8da3ce541a9c7ead812cb1053a6de0358))
* **YouTube - Liquid glass:** Add an option to draw the player and miniplayer buttons as liquid glass in place of the blur ([3747ba0](https://github.com/MorpheApp/morphe-patches/commit/3747ba0de56d0167b7451e8d890c3352f1a3ed8f))
* **YouTube - Navigation bar:** Add an option to move You to the toolbar ([#6906](https://github.com/MorpheApp/morphe-patches/issues/6906)) ([86a470b](https://github.com/MorpheApp/morphe-patches/commit/86a470b8bec2d4e225cd1bd0a94fbd89f7774ef9))
* **YouTube - Playlist improvements:** Add option to keep the position of the playlist panel when a video is tapped ([#6822](https://github.com/MorpheApp/morphe-patches/issues/6822)) ([868dc71](https://github.com/MorpheApp/morphe-patches/commit/868dc71ddb52f64f102be0087cbe734436272d25))
* **YouTube - Video bookmarks:** Delete all bookmarks of a video with a tap and hold ([#6941](https://github.com/MorpheApp/morphe-patches/issues/6941)) ([b797e5c](https://github.com/MorpheApp/morphe-patches/commit/b797e5ce3eec6c5ae142f08b84c7a6ad8bec6822))
* **YouTube / YouTube Music - Spoof video streams:** Add "Morphe MicroG stream spoofing" ([#7017](https://github.com/MorpheApp/morphe-patches/issues/7017)) ([b897132](https://github.com/MorpheApp/morphe-patches/commit/b897132f7299056e562aa581f3b7486edf534f3d))
* **YouTube / YT Music - Discord Rich Presence:** Show animated discord presence status images ([#7060](https://github.com/MorpheApp/morphe-patches/issues/7060)) ([2df93d1](https://github.com/MorpheApp/morphe-patches/commit/2df93d102ea7df55bd20cdfeedf62df41f4477f0))
* **YouTube Music - Ask Music:** Add SoundFxEngine, Beat Blast, independent 8D spatial layer & AskMusic integration ([#6697](https://github.com/MorpheApp/morphe-patches/issues/6697)) ([b2e8b4f](https://github.com/MorpheApp/morphe-patches/commit/b2e8b4f52a980b8a1df97b1e1bb49202eda6e53d))
* **YouTube Music - SponsorBlock:** Tap the skip notification to undo the skip ([#6991](https://github.com/MorpheApp/morphe-patches/issues/6991)) ([739d663](https://github.com/MorpheApp/morphe-patches/commit/739d663d4b28c77b3efecfe29a804fa3abb1518f))
* **YouTube:** Add `Restore old YouTube font` patch ([#6855](https://github.com/MorpheApp/morphe-patches/issues/6855)) ([a51a655](https://github.com/MorpheApp/morphe-patches/commit/a51a655cefee2c051b8825bbbee87fd28f0a3e12))
* **YouTube:** Add Liquid glass navigation bar, Shorts seekbar position, and Shorts custom liked heart ([#6768](https://github.com/MorpheApp/morphe-patches/issues/6768)) ([3b1fc40](https://github.com/MorpheApp/morphe-patches/commit/3b1fc40f1385ec413aad73e05fca32871f027e19))

### 🐛 Bug Fixes

* Do not crash on Android 10 if a screen reader reads a sortable list ([72cb536](https://github.com/MorpheApp/morphe-patches/commit/72cb5366643b6086ab16da36c1d02af0c2020bf8))
* Do not show binary PetitLyrics line timings as lyrics text ([256b3bc](https://github.com/MorpheApp/morphe-patches/commit/256b3bcffd14f28b116e52d3a66f15bae5de51a0))
* **GmsCore support:** No notifications after MicroG is reinstalled ([#7036](https://github.com/MorpheApp/morphe-patches/issues/7036)) ([6fd4abb](https://github.com/MorpheApp/morphe-patches/commit/6fd4abbc831c3996e9886b6f9cd7b8ba81e2c7cb))
* Hide both filter bars of the related videos ([51d2534](https://github.com/MorpheApp/morphe-patches/commit/51d2534ef921f74349844d499a7add3f579365fe))
* Keep the romanization of a TTML song after a line without one ([a475532](https://github.com/MorpheApp/morphe-patches/commit/a4755323ebf1e9129b9e04d18c40e3abdde470f6))
* **MicroG support:** Rename "GmsCore support" patch to "MicroG support" ([4a2f95e](https://github.com/MorpheApp/morphe-patches/commit/4a2f95e7a5f78b28618a4bfe48d19ead4f34ee63))
* Remove all formatting of bold and italic post text in the Reddit feed ([d8dae8d](https://github.com/MorpheApp/morphe-patches/commit/d8dae8d2f6fc533820fc8fc4cac718ec7ddd5e42))
* Show Jam failures that have no message ([d79404c](https://github.com/MorpheApp/morphe-patches/commit/d79404c3a1cd2e3cf2d2252bb2b5c5d8b80dbbc0))
* **Spoof video streams:** Videos take 12 seconds to load with the web clients when Google blocks the page for unusual traffic ([0009d17](https://github.com/MorpheApp/morphe-patches/commit/0009d17c30ddf342478fda47465e891c36b374ea))
* **Theme:** Some icons, tabs and texts keep the color of the app with a custom text color ([d7f9032](https://github.com/MorpheApp/morphe-patches/commit/d7f90320991e60640159b94dadb05ec3cc555b41))
* **YouTube - AI channel filter:** Channel cannot be submitted if YouTube sends no details of the video ([#6177](https://github.com/MorpheApp/morphe-patches/issues/6177)) ([6e89bc0](https://github.com/MorpheApp/morphe-patches/commit/6e89bc0ea27c548a04cad0b958afe5953a9ca9c4))
* **YouTube - Ambient mode:** "Shorts ambient mode" does not work with videos that are not as high as the screen ([#6930](https://github.com/MorpheApp/morphe-patches/issues/6930)) ([09a45e8](https://github.com/MorpheApp/morphe-patches/commit/09a45e8b83c8fc98d7ff3c5427108b6da06e9872))
* **YouTube - Ambient mode:** Comment box does not follow the light after the comments of a feed card are opened ([5546a2b](https://github.com/MorpheApp/morphe-patches/commit/5546a2b9eaaf18292721d8a0b44ee3b87456faaf))
* **YouTube - Captions:** Captions turn on for every video after updating ([#6913](https://github.com/MorpheApp/morphe-patches/issues/6913)) ([b7275c0](https://github.com/MorpheApp/morphe-patches/commit/b7275c0c822e700ec2d1b3a9557685a376a1a201))
* **YouTube - Captions:** Prefer uploaded regional captions over auto-generated captions ([#7064](https://github.com/MorpheApp/morphe-patches/issues/7064)) ([8e2f73a](https://github.com/MorpheApp/morphe-patches/commit/8e2f73aa4b49d54a58785a8e906fc1045161c2f9))
* **YouTube - Change start page:** The navigation button of the start page does nothing while Home is open, the first time the app is opened ([518efb7](https://github.com/MorpheApp/morphe-patches/commit/518efb79d45ef6445f85a9b77e4eb7882c5cadec))
* **YouTube - Copy text:** Auto-translated video titles and Shorts titles are not copied with RenderNext ([e51c12e](https://github.com/MorpheApp/morphe-patches/commit/e51c12e7a62c773fed7625c78125d39d69d75601))
* **YouTube - Copy text:** Tapping a Short drawn with RenderNext opens the "Select text" dialog or copies a comment ([#6880](https://github.com/MorpheApp/morphe-patches/issues/6880)) ([7dfb251](https://github.com/MorpheApp/morphe-patches/commit/7dfb25164e4848b52268ec2f6d9586f243127caf))
* **YouTube - Custom filter:** Components inside elements drawn with RenderNext are not hidden ([#4367](https://github.com/MorpheApp/morphe-patches/issues/4367)) ([1a39283](https://github.com/MorpheApp/morphe-patches/commit/1a39283c014f708050c120d7abc0cef79cfcd323))
* **YouTube - DeArrow:** Localized thumbnails are not replaced ([fdc4fee](https://github.com/MorpheApp/morphe-patches/commit/fdc4fee7a3c822eec361c321151f14bb2acb8809))
* **YouTube - Disable auto feed refresh:** Comments of posts do not open after going back to Home ([#6713](https://github.com/MorpheApp/morphe-patches/issues/6713)) ([460d57e](https://github.com/MorpheApp/morphe-patches/commit/460d57ea2813055320e0cedea47e543a547be432))
* **YouTube - Disable auto feed refresh:** Feed autoplay starts above the Shorts player when returning to the app ([92d0ee1](https://github.com/MorpheApp/morphe-patches/commit/92d0ee148eac7cb8ef52decf2639d429869acf16))
* **YouTube - Disable auto feed refresh:** The subscribed channels stay in the toolbar of the other tabs ([#6424](https://github.com/MorpheApp/morphe-patches/issues/6424)) ([6479932](https://github.com/MorpheApp/morphe-patches/commit/6479932f8405d833baf1e77fe1158ff25da2cce0))
* **YouTube - Downloads:** Download button of a video offers only up to 1080p, also with "Force 4K download availability" ([#6966](https://github.com/MorpheApp/morphe-patches/issues/6966)) ([cef3381](https://github.com/MorpheApp/morphe-patches/commit/cef3381c9c12d29636528775264f7c694a49f661))
* **YouTube - Downloads:** Playlist download shows the Premium upsell or only some qualities ([#6563](https://github.com/MorpheApp/morphe-patches/issues/6563)) ([02a50c8](https://github.com/MorpheApp/morphe-patches/commit/02a50c8a9a793f5503e2f9e48d7204b7369bf92a))
* **YouTube - Downloads:** Videos added to a downloaded playlist are never downloaded and stay on "Waiting to download" ([#6923](https://github.com/MorpheApp/morphe-patches/issues/6923)) ([7f6ef12](https://github.com/MorpheApp/morphe-patches/commit/7f6ef12acb6b582a5b8c5ea92c60154d62d1a947))
* **YouTube - Downloads:** Videos added to a saved playlist are not downloaded when the playlist is downloaded again ([#6563](https://github.com/MorpheApp/morphe-patches/issues/6563)) ([9aa7d22](https://github.com/MorpheApp/morphe-patches/commit/9aa7d22ee59a34a0396166b94d3eeb6a18448f29))
* **YouTube - Downloads:** Videos added to a saved playlist outside the app are not downloaded ([#6923](https://github.com/MorpheApp/morphe-patches/issues/6923)) ([390de2d](https://github.com/MorpheApp/morphe-patches/commit/390de2d82d19b76d176a37c2a6869fb8248383f8))
* **YouTube - Feed card layout:** Avatar glow of the cards looks like a stretched avatar ([#6886](https://github.com/MorpheApp/morphe-patches/issues/6886)) ([041a29c](https://github.com/MorpheApp/morphe-patches/commit/041a29ca2bdced84057c621573a78eae4fad94c7))
* **YouTube - Feed card layout:** Shapes of the avatar can be seen in the avatar glow of the cards ([#6886](https://github.com/MorpheApp/morphe-patches/issues/6886)) ([3003d6c](https://github.com/MorpheApp/morphe-patches/commit/3003d6ceb4f56281bad9a821c3446b3ad1cf70e5))
* **YouTube - Feed view count, Return YouTube Dislike:** Shorts of channels do not show the badges with RenderNext ([66dc588](https://github.com/MorpheApp/morphe-patches/commit/66dc5880f8437b8ba05ebd265060865e48498fb1))
* **YouTube - Feed view count:** Shorts of the Subscriptions tab and of channels do not show their view count ([82d826e](https://github.com/MorpheApp/morphe-patches/commit/82d826e84a71987633318cb330df7e097055d7b9))
* **YouTube - Feed view count:** View count is not shown in landscape if the screen has insets at its sides ([#6820](https://github.com/MorpheApp/morphe-patches/issues/6820)) ([7a7ad75](https://github.com/MorpheApp/morphe-patches/commit/7a7ad753b9d3d19fb233c1ce9a84af2cad03246d))
* **YouTube - Feed:** Video menus and badges use the wrong video or none for videos with a localized thumbnail ([a6970bd](https://github.com/MorpheApp/morphe-patches/commit/a6970bdb47bdcd1bb596c3f2aaf591a7a4685085))
* **YouTube - Force RenderNext:** Ask panel suggestions are sent when tapped ([#6889](https://github.com/MorpheApp/morphe-patches/issues/6889)) ([437bed6](https://github.com/MorpheApp/morphe-patches/commit/437bed65aeaf7ef91bd5d9466f646ed1d4465b30))
* **YouTube - Force RenderNext:** Channel header is missing if a channel link opens the app ([#6999](https://github.com/MorpheApp/morphe-patches/issues/6999)) ([0fd6488](https://github.com/MorpheApp/morphe-patches/commit/0fd64883df85c8b62e81611fde1262f5139cd060))
* **YouTube - Glass player controls:** Buttons have no glass or only a part of it in fullscreen if the video is zoomed ([#6968](https://github.com/MorpheApp/morphe-patches/issues/6968)) ([a0ce48d](https://github.com/MorpheApp/morphe-patches/commit/a0ce48dd049fef1522d7435f902616ddf858631c))
* **YouTube - Glass player controls:** Glass looks different each time the controls show on HyperOS ([#6850](https://github.com/MorpheApp/morphe-patches/issues/6850)) ([b36e436](https://github.com/MorpheApp/morphe-patches/commit/b36e43656377e8c9c33f97e466c38ac5e601ec7a))
* **YouTube - Glass player controls:** Mute button of YouTube has no glass and ignores the background settings ([#6882](https://github.com/MorpheApp/morphe-patches/issues/6882)) ([9092304](https://github.com/MorpheApp/morphe-patches/commit/90923045fb0cb16f81c3a1bd973591112c347bdd))
* **YouTube - Glass player controls:** Swipe controls overlay has no glass ([#7014](https://github.com/MorpheApp/morphe-patches/issues/7014)) ([bd60de1](https://github.com/MorpheApp/morphe-patches/commit/bd60de1694a4ac0ee7410b0a8c682e6884bd0b48))
* **YouTube - Glass thumbnail badges:** Badges are black over a video that plays in the feed if the video of the card is not known ([#7026](https://github.com/MorpheApp/morphe-patches/issues/7026)) ([a88e087](https://github.com/MorpheApp/morphe-patches/commit/a88e0878e5795b50b6203d8a41c24b536b5ec6f9))
* **YouTube - Glass thumbnail badges:** Badges are black over a video that plays in the feed if the window blur is turned off ([#7026](https://github.com/MorpheApp/morphe-patches/issues/7026)) ([2d3fbda](https://github.com/MorpheApp/morphe-patches/commit/2d3fbda5ab80da4289985b2bcc634120b0c35027))
* **YouTube - Glass thumbnail badges:** Badges of Shorts are black if the gradient over the thumbnail is found first ([#7003](https://github.com/MorpheApp/morphe-patches/issues/7003)) ([27ee40c](https://github.com/MorpheApp/morphe-patches/commit/27ee40c599ee4b776d3721e15346f0a7a9a86f6b))
* **YouTube - Glass thumbnail badges:** Badges of Shorts are black while the Short does not play ([#7003](https://github.com/MorpheApp/morphe-patches/issues/7003)) ([4b0f58e](https://github.com/MorpheApp/morphe-patches/commit/4b0f58e751e284a8f309c87767479a442f8d63e2))
* **YouTube - Glass thumbnail badges:** Badges of the Shorts in the search results are black ([#7003](https://github.com/MorpheApp/morphe-patches/issues/7003)) ([609337b](https://github.com/MorpheApp/morphe-patches/commit/609337ba54f7391e5d6872a108c21b825021a73f))
* **YouTube - Glass thumbnail badges:** Corners of joined badges are wrong over videos and with liquid glass ([b605a58](https://github.com/MorpheApp/morphe-patches/commit/b605a589f26f71b7520b4db80e9a4ff944319212))
* **YouTube - Glass thumbnail badges:** Duration badges are not glass in horizontal lists until the list is scrolled back ([#7003](https://github.com/MorpheApp/morphe-patches/issues/7003)) ([70d5233](https://github.com/MorpheApp/morphe-patches/commit/70d523350fe74e043c9c36178fcbf5fb8abd9b01))
* **YouTube - Glass thumbnail badges:** Glass does not cover the badge of music videos with a short duration ([#6603](https://github.com/MorpheApp/morphe-patches/issues/6603)) ([0767589](https://github.com/MorpheApp/morphe-patches/commit/0767589eec6063bc27b44f5b3c57b70fe05cda30))
* **YouTube - Glass thumbnail badges:** Liquid glass cannot be seen as it is drawn together with the blur ([58449e0](https://github.com/MorpheApp/morphe-patches/commit/58449e005d5fbfbe999d2e6bb900cabf5eef38b6))
* **YouTube - Glass thumbnail badges:** Music note or glass of the duration badge is lost in horizontal lists ([#7003](https://github.com/MorpheApp/morphe-patches/issues/7003)) ([991c440](https://github.com/MorpheApp/morphe-patches/commit/991c440f43fc7cc5dc3b5a8a29a44dc40dc9bca1))
* **YouTube - Glass thumbnail badges:** Time left of music videos is cut off ([#7003](https://github.com/MorpheApp/morphe-patches/issues/7003)) ([77f0a93](https://github.com/MorpheApp/morphe-patches/commit/77f0a9331bb20cc4f65652e54665529ae03310f2))
* **YouTube - Glass thumbnail badges:** Time of the duration badge does not change and badges are empty while a video plays in the feed ([#6994](https://github.com/MorpheApp/morphe-patches/issues/6994)) ([577f2c9](https://github.com/MorpheApp/morphe-patches/commit/577f2c9ca34c5b8203367d901ae77ab767774937))
* **YouTube - Glass thumbnail badges:** Use the same detection for the blur and the liquid glass, and log why a badge is not glass ([#7003](https://github.com/MorpheApp/morphe-patches/issues/7003)) ([#7026](https://github.com/MorpheApp/morphe-patches/issues/7026)) ([de36b15](https://github.com/MorpheApp/morphe-patches/commit/de36b15f30d2a2bf32a2ffedec8c11b23bd41ef5))
* **YouTube - Hide layout components:** "Hide community posts" of the home feed also hides the posts of other pages, and the setting of channels hides the Posts tab ([#7053](https://github.com/MorpheApp/morphe-patches/issues/7053)) ([c4928a8](https://github.com/MorpheApp/morphe-patches/commit/c4928a87c7e2cb3b1de9cf446aa46dfd9b13c660))
* **YouTube - Hide layout components:** "Hide links preview" does not hide the links of a channel with RenderNext ([#7001](https://github.com/MorpheApp/morphe-patches/issues/7001)) ([1da4fb3](https://github.com/MorpheApp/morphe-patches/commit/1da4fb3a5fd00a5d0456dcd949f439e45fcf3233))
* **YouTube - Hide layout components:** "Hide Posts menu" does not hide the Posts item in the More tab of Home ([58212c7](https://github.com/MorpheApp/morphe-patches/commit/58212c781096d01a04d0464c6f7a33fbe2d71402))
* **YouTube - Hide layout components:** "Hide preview comment" does not hide the preview comment for some accounts ([#6911](https://github.com/MorpheApp/morphe-patches/issues/6911)) ([b441993](https://github.com/MorpheApp/morphe-patches/commit/b441993c9027e194335c92b5a210b311dedf3d45))
* **YouTube - Hide layout components:** "Hide video labels" does not hide the "Earns commission" label below the videos ([#6933](https://github.com/MorpheApp/morphe-patches/issues/6933)) ([ce08380](https://github.com/MorpheApp/morphe-patches/commit/ce0838023cfc1bb03fe784a5fd3511b45c5cedfb))
* **YouTube - Hide layout components:** "Hide video labels" does not hide the "Hyped" label in playlists, channels and the watch history ([#6792](https://github.com/MorpheApp/morphe-patches/issues/6792)) ([0ff7c5d](https://github.com/MorpheApp/morphe-patches/commit/0ff7c5d45d5f2d3467f08d8f30f2587b8d7d6590))
* **YouTube - Hide layout components:** "Hide view count" does not hide the view count below the video title and in the description ([#6833](https://github.com/MorpheApp/morphe-patches/issues/6833)) ([65896ce](https://github.com/MorpheApp/morphe-patches/commit/65896ce0d4261a1b496b14febd8dfc3e092e9ac9))
* **YouTube - Hide layout components:** Feed flyout menu filter also hides the buttons of the toolbar, such as "Settings" and "Search" ([#6965](https://github.com/MorpheApp/morphe-patches/issues/6965)) ([ff402fb](https://github.com/MorpheApp/morphe-patches/commit/ff402fb774c2ad11f5de132100c72fd5d94b136a))
* **YouTube - Hide layout components:** Feed flyout menu filter does not hide the shuffle and report items of the playlist menu ([#6802](https://github.com/MorpheApp/morphe-patches/issues/6802)) ([befed48](https://github.com/MorpheApp/morphe-patches/commit/befed48f9f7031598904a5d20ebceb6878ca48fe))
* **YouTube - Hide Shorts components:** "Hide header" does not hide the toolbar shown over the Shorts player ([#6767](https://github.com/MorpheApp/morphe-patches/issues/6767)) ([4d0f0b3](https://github.com/MorpheApp/morphe-patches/commit/4d0f0b37ae54679701ef8f788bbab95b6149f8a4))
* **YouTube - Hide Shorts components:** Buttons and labels are not hidden if the account draws the Shorts overlay with RenderNext ([8262470](https://github.com/MorpheApp/morphe-patches/commit/826247027b38555081362f482c1c3f3109747024))
* **YouTube - Hide Shorts components:** Double tap on the sound of a Short opens the page of the sound instead of liking ([#5641](https://github.com/MorpheApp/morphe-patches/issues/5641)) ([8b69b98](https://github.com/MorpheApp/morphe-patches/commit/8b69b98024ebec99b841394e5dc9918dfde0e349))
* **YouTube - Hide Shorts components:** Hide the components of the Shorts overlay drawn with RenderNext instead of turning RenderNext off ([6f31a16](https://github.com/MorpheApp/morphe-patches/commit/6f31a167fd3a9c0e4a9d129f41c91f2621810aed))
* **YouTube - Hide Shorts components:** Join button, product stickers, info panels and paid promotion labels are not hidden with RenderNext ([#6936](https://github.com/MorpheApp/morphe-patches/issues/6936)) ([fb15197](https://github.com/MorpheApp/morphe-patches/commit/fb151977e4544eb14f82e73e9070056cca04734a))
* **YouTube - Hide Shorts components:** Sound label of trending sounds is not hidden ([b094f31](https://github.com/MorpheApp/morphe-patches/commit/b094f31225917b9aebb3b32208efe510b068bb35))
* **YouTube - Hide status bar:** Empty band above the navigation bar in Shorts and the feed for some accounts ([#6712](https://github.com/MorpheApp/morphe-patches/issues/6712)) ([bfe4866](https://github.com/MorpheApp/morphe-patches/commit/bfe4866de126a2686514cd39f6c303040861b4ba))
* **YouTube - Hide status bar:** Page headers show above the top bar on devices with a display cutout ([#6766](https://github.com/MorpheApp/morphe-patches/issues/6766)) ([aa38490](https://github.com/MorpheApp/morphe-patches/commit/aa38490d600d02aacfa7a62db7874ccf23551d2a))
* **YouTube - Interface ambient colors:** Color change of one bar also changes the other bars ([7801832](https://github.com/MorpheApp/morphe-patches/commit/7801832eb21df7b0db11d40ee601a2eab4bcc4a9))
* **YouTube - Interface ambient colors:** Error toast is shown if the page is sampled while the app opens or closes ([f988d08](https://github.com/MorpheApp/morphe-patches/commit/f988d08fc7a7435bf62d0610427d5a3b6c98462f))
* **YouTube - Interface ambient colors:** Feed cards with the avatar glow do not stand out from the page with the light theme ([#6886](https://github.com/MorpheApp/morphe-patches/issues/6886)) ([52dd236](https://github.com/MorpheApp/morphe-patches/commit/52dd236b59c13f34c92a50990d7846a817021815))
* **YouTube - Interface ambient colors:** Feed cards without the avatar glow do not stand out from the page with the light theme ([#6886](https://github.com/MorpheApp/morphe-patches/issues/6886)) ([d1a6577](https://github.com/MorpheApp/morphe-patches/commit/d1a6577e94f9d8426216c1de9d5801b79c7538fe))
* **YouTube - Interface ambient colors:** Filter bar is not lit if its color is not the color of the page ([#6886](https://github.com/MorpheApp/morphe-patches/issues/6886)) ([3b3e216](https://github.com/MorpheApp/morphe-patches/commit/3b3e2163a066e45ec24fcdeeeceaf7c51fc83394))
* **YouTube - Interface ambient colors:** Gray text is hard to read over a bright light on a dark page ([aad885d](https://github.com/MorpheApp/morphe-patches/commit/aad885dc6d328dcb4b15963e5aaa228ad45d781e))
* **YouTube - Interface ambient colors:** Keep feed bars tinted on light gray pages ([#6680](https://github.com/MorpheApp/morphe-patches/issues/6680)) ([39c55da](https://github.com/MorpheApp/morphe-patches/commit/39c55daab46bff5d8e6b9f88d34c221c93c0e188))
* **YouTube - Interface ambient colors:** Pages opened with the Watch later, Downloads and History navigation buttons do not have the colors ([#6953](https://github.com/MorpheApp/morphe-patches/issues/6953)) ([0e0c785](https://github.com/MorpheApp/morphe-patches/commit/0e0c78501a35e645714203de91476fdc0bcce4e7))
* **YouTube - Interface ambient colors:** Playlist header is hidden, so its white text and buttons are not readable with the light theme ([#6824](https://github.com/MorpheApp/morphe-patches/issues/6824)) ([3bc7e2e](https://github.com/MorpheApp/morphe-patches/commit/3bc7e2edcd12cd6fe6649a3a359daee1add49d46))
* **YouTube - Interface ambient colors:** Top bar and status bar icons of some channels are white over the light glow ([0d9ec9c](https://github.com/MorpheApp/morphe-patches/commit/0d9ec9c7f641d92a2ea2b748acdf863f3ffb317c))
* **YouTube - Keyword content filter:** Hidden Shorts leave empty cells in the grids of the Home and Subscriptions tabs with RenderNext ([13b475c](https://github.com/MorpheApp/morphe-patches/commit/13b475c3cc9112009335a1fc3fb89907c9728761))
* **YouTube - Keyword content filter:** Hidden videos with a localized or webp thumbnail are not counted in the statistics ([d6a2f64](https://github.com/MorpheApp/morphe-patches/commit/d6a2f64f8cf10574de38cbf4647bbffb476f21b3))
* **YouTube - Liquid glass:** App crashes when a player or miniplayer button is pressed ([d0756fc](https://github.com/MorpheApp/morphe-patches/commit/d0756fcd993989c9a6850396e26067d8b87b2399))
* **YouTube - Liquid glass:** Badges of the Shorts of channels are black ([53cbcf3](https://github.com/MorpheApp/morphe-patches/commit/53cbcf3ef38dce4e0ec187e1319dc4d415c69149))
* **YouTube - Liquid glass:** Badges over a video that plays in the feed are only blurred ([#7003](https://github.com/MorpheApp/morphe-patches/issues/7003)) ([c5b1e20](https://github.com/MorpheApp/morphe-patches/commit/c5b1e20bae9d2ed81ff21c6ec55ae7e5332475df))
* **YouTube - Liquid glass:** Dark circles of the miniplayer buttons hide the glass ([83fb978](https://github.com/MorpheApp/morphe-patches/commit/83fb978ac177457afe7117cbb0800e5adab876f4))
* **YouTube - Liquid glass:** Fullscreen player buttons over the edge of the video are partly black ([47e0452](https://github.com/MorpheApp/morphe-patches/commit/47e0452e5ccd08c7fb68cae15024053c3193f3e6))
* **YouTube - Liquid glass:** Miniplayer buttons are drawn as glass if the glass player controls are turned off ([#7026](https://github.com/MorpheApp/morphe-patches/issues/7026)) ([9ad1c90](https://github.com/MorpheApp/morphe-patches/commit/9ad1c903b734c605af6fcd639de8e51c32b76a0f))
* **YouTube - Liquid glass:** Play and pause button of the minimal miniplayer is too large ([#7027](https://github.com/MorpheApp/morphe-patches/issues/7027)) ([e954a35](https://github.com/MorpheApp/morphe-patches/commit/e954a353868b17e27a0254e5499f1951ecca8581))
* **YouTube - Liquid glass:** Player buttons are drawn as glass if the glass player controls are turned off ([#7026](https://github.com/MorpheApp/morphe-patches/issues/7026)) ([188aff0](https://github.com/MorpheApp/morphe-patches/commit/188aff055fa562119a515d493857c19cc365083d))
* **YouTube - Liquid glass:** Text of the badges, the miniplayer and the navigation bar is hard to read over some contents ([b15c5fc](https://github.com/MorpheApp/morphe-patches/commit/b15c5fc3185e6a09b7db7f98de3e008c778a6cd2))
* **YouTube - Liquid glass:** Touching the navigation bar with a second finger presses another button while the lens is dragged ([2618182](https://github.com/MorpheApp/morphe-patches/commit/2618182acd11aa1f8cb506209633f7705124066d))
* **YouTube - Miniplayer:** Default miniplayer pauses when it is dragged off screen with "Pause playback with horizontal drag" turned off ([#6995](https://github.com/MorpheApp/morphe-patches/issues/6995)) ([fc549a7](https://github.com/MorpheApp/morphe-patches/commit/fc549a772fa1204b3633db618c9ccd422de7b096))
* **YouTube - Miniplayer:** Minimal types have no title and buttons if the account uses the second miniplayer controller ([#6873](https://github.com/MorpheApp/morphe-patches/issues/6873)) ([ea42492](https://github.com/MorpheApp/morphe-patches/commit/ea42492f1415a54887cf85d26b966d473e212a88))
* **YouTube - Morphe snackbar:** Snackbar stays at the height of the keyboard of a closed dialog ([fd1bf43](https://github.com/MorpheApp/morphe-patches/commit/fd1bf433b7bff568628701985e0478b543fbce1e))
* **YouTube - Navigation bar:** "Clear search when opened" does not clear the search opened from the search results ([#6777](https://github.com/MorpheApp/morphe-patches/issues/6777)) ([95b0f7a](https://github.com/MorpheApp/morphe-patches/commit/95b0f7abb1507aa67a246deca058ad884aae68cc))
* **YouTube - Navigation bar:** "Hide Chat button" does not hide the button in the Shorts player ([#6936](https://github.com/MorpheApp/morphe-patches/issues/6936)) ([a68a508](https://github.com/MorpheApp/morphe-patches/commit/a68a508c8d39d9380bbc32939fd096a8447b1dac))
* **YouTube - Navigation bar:** "Hide Settings button on account page" does not hide the button ([#6965](https://github.com/MorpheApp/morphe-patches/issues/6965)) ([7abcf9d](https://github.com/MorpheApp/morphe-patches/commit/7abcf9dd55ee9233b81a4c0d12d0d5b1de5ec2de))
* **YouTube - Navigation bar:** Empty band between the Shorts player and the navigation bar if the room for the system navigation buttons is added twice ([#6712](https://github.com/MorpheApp/morphe-patches/issues/6712)) ([bd4a330](https://github.com/MorpheApp/morphe-patches/commit/bd4a330947731f1e019a9eef3272150a53796f8b))
* **YouTube - Navigation bar:** Last video of a playlist is under the glass navigation bar ([#6766](https://github.com/MorpheApp/morphe-patches/issues/6766)) ([d986b52](https://github.com/MorpheApp/morphe-patches/commit/d986b527b495c1e94999ff83334b25df98ec988b))
* **YouTube - Navigation bar:** Navigation bar hidden by scrolling stays hidden after opening or closing a page ([#7037](https://github.com/MorpheApp/morphe-patches/issues/7037)) ([f557323](https://github.com/MorpheApp/morphe-patches/commit/f557323ec6128534eb678c748e1c90a3f09b5fd9))
* **YouTube - Navigation bar:** Navigation bar stays hidden in all pages if the AI search results are closed while they hide it ([#7037](https://github.com/MorpheApp/morphe-patches/issues/7037)) ([c2eaa28](https://github.com/MorpheApp/morphe-patches/commit/c2eaa28afe90f0c8e7edb88c2c9946036d870076))
* **YouTube - Navigation bar:** Navigation bar stays out of the screen after dragging the miniplayer to dismiss it ([#7037](https://github.com/MorpheApp/morphe-patches/issues/7037)) ([566e3a3](https://github.com/MorpheApp/morphe-patches/commit/566e3a3d4351d425f9ae24416680b46708eda1ce))
* **YouTube - Open Shorts in regular player:** Comments are sent with a time of the video, unlike in the Shorts player ([6735f15](https://github.com/MorpheApp/morphe-patches/commit/6735f15b2c7df781a6268522d50f8d25acf775c2))
* **YouTube - Open videos fullscreen:** Shorts and videos that play in the feed also open the fullscreen player ([#6136](https://github.com/MorpheApp/morphe-patches/issues/6136)) ([db17626](https://github.com/MorpheApp/morphe-patches/commit/db17626154b3093f2a11af7684d4b435bb2fe3d0))
* **YouTube - Picture-in-picture button:** Playback controls are not shown if picture-in-picture is turned off in the YouTube settings ([#6934](https://github.com/MorpheApp/morphe-patches/issues/6934)) ([39b2ba1](https://github.com/MorpheApp/morphe-patches/commit/39b2ba110edf0061e28a97469a63e9d2a7f69a2e))
* **YouTube - Playback speed:** Video resumed after closing Shorts plays at the default Shorts speed, and a video opened from a Short at the speed of the previous video ([#7005](https://github.com/MorpheApp/morphe-patches/issues/7005)) ([3eda888](https://github.com/MorpheApp/morphe-patches/commit/3eda888259efcb86a8b034784c108d760b2770d4))
* **YouTube - Player overlay buttons:** Chapter title is hidden or too short if YouTube shows its own mute button ([#6869](https://github.com/MorpheApp/morphe-patches/issues/6869)) ([0d7809c](https://github.com/MorpheApp/morphe-patches/commit/0d7809cc14dc45d75fda987b9961ba8245863536))
* **YouTube - Restore old video action bar:** Title of the description uses the old font with the classic layouts ([#6979](https://github.com/MorpheApp/morphe-patches/issues/6979)) ([23c2e71](https://github.com/MorpheApp/morphe-patches/commit/23c2e71f04b26ae8be32478caac46b6bb5d0c5c7))
* **YouTube - Restore old video action bar:** Title of the player in fullscreen uses the old font with the classic layouts ([#7034](https://github.com/MorpheApp/morphe-patches/issues/7034)) ([8911754](https://github.com/MorpheApp/morphe-patches/commit/891175445a640f4aa37ec31f49353bfed9321847))
* **YouTube - Restore old video action bar:** Video title uses the old font with the classic layouts ([#6979](https://github.com/MorpheApp/morphe-patches/issues/6979)) ([f0c432f](https://github.com/MorpheApp/morphe-patches/commit/f0c432f5cbba62f636122f66fb60e36a0efed0b3))
* **YouTube - Restore original titles:** Downloads in the You tab shows the title of the last downloaded video ([#6923](https://github.com/MorpheApp/morphe-patches/issues/6923)) ([3f2188b](https://github.com/MorpheApp/morphe-patches/commit/3f2188b3c8fd1e509df381f612bdc0bd1604aee5))
* **YouTube - Restore original titles:** Feed cards show the translated title instead of the loading title, and it is not replaced if no request returns the same translation ([#6950](https://github.com/MorpheApp/morphe-patches/issues/6950)) ([7754e68](https://github.com/MorpheApp/morphe-patches/commit/7754e68731717968da798e0423d41190dbee9cd1))
* **YouTube - Restore original titles:** Large empty space below the Shorts if the list creates their cells again ([#6878](https://github.com/MorpheApp/morphe-patches/issues/6878)) ([9a753da](https://github.com/MorpheApp/morphe-patches/commit/9a753daa37326c2d701955200301b22c61cef991))
* **YouTube - Restore original titles:** Large empty space below the Shorts of the Subscriptions tab with RenderNext ([#6878](https://github.com/MorpheApp/morphe-patches/issues/6878)) ([6cb809c](https://github.com/MorpheApp/morphe-patches/commit/6cb809c4bbcf33935723e1e200ce90cc99905d39))
* **YouTube - Restore original titles:** Title of a Short that links to another video stays translated in the Shorts player ([#6950](https://github.com/MorpheApp/morphe-patches/issues/6950)) ([c601cf0](https://github.com/MorpheApp/morphe-patches/commit/c601cf0dfbf85c4b6a98c2d196be133dbcc63bc2))
* **YouTube - Restore original titles:** Titles of some shelves, of localized thumbnails, and of videos that failed to fetch stay translated ([#6950](https://github.com/MorpheApp/morphe-patches/issues/6950)) ([ba443e5](https://github.com/MorpheApp/morphe-patches/commit/ba443e59e5921afc1117e0d95d94fbef88d27a07))
* **YouTube - Restore original titles:** Titles stay translated in the RenderNext elements of a newer A/B test, and in Shorts that only the search finds ([#6950](https://github.com/MorpheApp/morphe-patches/issues/6950)) ([e967161](https://github.com/MorpheApp/morphe-patches/commit/e9671614ab83464a1013b964bf8772d1c1f1e68f))
* **YouTube - Return YouTube Dislike:** Dislikes are not shown with RenderNext if "Hide like count" is on ([#7007](https://github.com/MorpheApp/morphe-patches/issues/7007)) ([6e14c23](https://github.com/MorpheApp/morphe-patches/commit/6e14c2343c7174b124ca4180184248151440aa84))
* **YouTube - Return YouTube Dislike:** Like count is shown twice with RenderNext and the classic player layout ([343208f](https://github.com/MorpheApp/morphe-patches/commit/343208faa5d95d4b89f9dbd94285bf42f27926e3))
* **YouTube - Settings:** Long pressing a search result does not jump to the setting if the keyboard is open ([#6957](https://github.com/MorpheApp/morphe-patches/issues/6957)) ([69ef630](https://github.com/MorpheApp/morphe-patches/commit/69ef6302f548a8e9ba1f7b7c28d79f12fafc3928))
* **YouTube - Shorts action buttons:** Action buttons overlap the like and comment counts if the labels are hidden ([#6620](https://github.com/MorpheApp/morphe-patches/issues/6620)) ([87d79e4](https://github.com/MorpheApp/morphe-patches/commit/87d79e40432727e8480856eb54b74e1b700f781b))
* **YouTube - Shorts action buttons:** Buttons grow after liking a Short ([#6909](https://github.com/MorpheApp/morphe-patches/issues/6909)) ([6f07f12](https://github.com/MorpheApp/morphe-patches/commit/6f07f1245d90894343a3783f11351195540c94c0))
* **YouTube - Shorts action buttons:** Download and clear screen buttons are missing if the action buttons are drawn with RenderNext ([#6870](https://github.com/MorpheApp/morphe-patches/issues/6870)) ([5683316](https://github.com/MorpheApp/morphe-patches/commit/568331676f84c702954a4821b0673b0cee0f3fff))
* **YouTube - Shorts action buttons:** Download and clear screen buttons are missing in some Shorts, such as after swiping back to a Short ([#6870](https://github.com/MorpheApp/morphe-patches/issues/6870)) ([b225eda](https://github.com/MorpheApp/morphe-patches/commit/b225eda3a38326bfa4d7a30c889c7d5ce5794031))
* **YouTube - SponsorBlock:** Skip buttons are misplaced the first time fullscreen is opened, and appear and disappear without a fade ([53ca0b6](https://github.com/MorpheApp/morphe-patches/commit/53ca0b63104538579cd887fa47f16ccde614c4fd))
* **YouTube - SponsorBlock:** Skip buttons move to the side when the player controls hide ([#6984](https://github.com/MorpheApp/morphe-patches/issues/6984)) ([280a02c](https://github.com/MorpheApp/morphe-patches/commit/280a02c4330c983cbe2d105f32c56c756cbb73cb))
* **YouTube - Theme:** App crashes on startup if a drawable is created before the settings are available ([#6877](https://github.com/MorpheApp/morphe-patches/issues/6877)) ([c56ffbb](https://github.com/MorpheApp/morphe-patches/commit/c56ffbbd8d6f7262a4be6cedc73f89c57d79b040))
* **YouTube - Theme:** Avatar glow of the feed cards is white with a light theme color ([#6886](https://github.com/MorpheApp/morphe-patches/issues/6886)) ([71afead](https://github.com/MorpheApp/morphe-patches/commit/71afead45622a2170371cc1bef86fb9444b898d4))
* **YouTube - Theme:** Buttons, backgrounds and thumbnail seekbars keep the color of the app with RenderNext ([2c2aef2](https://github.com/MorpheApp/morphe-patches/commit/2c2aef22819608bdb456deddf4641bb58ddd67e2))
* **YouTube - Theme:** Cast icon of the feed menu does not use the text color after a video was opened ([#6914](https://github.com/MorpheApp/morphe-patches/issues/6914)) ([489e0aa](https://github.com/MorpheApp/morphe-patches/commit/489e0aab5713a06fa181f29c4a9b6b0fbd23a108))
* **YouTube - Theme:** Feed cards do not stand out from the white page with the light theme ([#6886](https://github.com/MorpheApp/morphe-patches/issues/6886)) ([703dfae](https://github.com/MorpheApp/morphe-patches/commit/703dfaebfb4020d11e3c7e76e1c643ea98d2a59c))
* **YouTube - Theme:** Light theme background is pink if the app was last used with the dark theme ([#6886](https://github.com/MorpheApp/morphe-patches/issues/6886)) ([12ddc06](https://github.com/MorpheApp/morphe-patches/commit/12ddc06da7daec34c7d737b68876897d1c073882))
* **YouTube - Theme:** Material You colors do not follow a change of the system colors while the app is open ([#6886](https://github.com/MorpheApp/morphe-patches/issues/6886)) ([fe6baee](https://github.com/MorpheApp/morphe-patches/commit/fe6baeeead68ec7003f3ea6aed6cc98a5c07ba8b))
* **YouTube - Theme:** Status bar icons are black over the player after a Short is opened with the light theme ([#6852](https://github.com/MorpheApp/morphe-patches/issues/6852)) ([d3fa1bc](https://github.com/MorpheApp/morphe-patches/commit/d3fa1bca990e0aadca71ccf3fe0d92e7e3b035a3))
* **YouTube - Theme:** Status bar is lighter than the page with a light theme color ([9a98768](https://github.com/MorpheApp/morphe-patches/commit/9a98768bf51a19faa761992b2e8b9fe5948b269c))
* **YouTube - Theme:** Tabs bar of a channel page does not have the gradient colors of the page ([e68260a](https://github.com/MorpheApp/morphe-patches/commit/e68260afe1ca163b258755091ba50cefb75c2c8c))
* **YouTube - Voice over translation:** Edge voices stay silent ([6bf19f4](https://github.com/MorpheApp/morphe-patches/commit/6bf19f4552ca8aaa16d881fa93faf45336cc3912))
* **YouTube / YouTube Music - Casting:** Casting without ads fails if the Cast device is on another subnet ([#6973](https://github.com/MorpheApp/morphe-patches/issues/6973)) ([8e03d6e](https://github.com/MorpheApp/morphe-patches/commit/8e03d6e072a3e1c6f9e3e4476a7b51231d5f1818))
* **YouTube / YouTube Music - Downloads:** Files exported to documents are named by the video id instead of the title ([#6937](https://github.com/MorpheApp/morphe-patches/issues/6937)) ([62cbee8](https://github.com/MorpheApp/morphe-patches/commit/62cbee824a8b9e520c4c11b8dcfa127194745db8))
* **YouTube / YouTube Music - Spoof video streams:** playerJs not found if the network blocks www.youtube.com ([#6865](https://github.com/MorpheApp/morphe-patches/issues/6865)) ([8e82b99](https://github.com/MorpheApp/morphe-patches/commit/8e82b99fa37ff5d8425f7a6193265b91a877255b))
* **YouTube / YouTube Music:** Morphe settings are empty if a translation has an invalid format ([#6853](https://github.com/MorpheApp/morphe-patches/issues/6853)) ([6afaebe](https://github.com/MorpheApp/morphe-patches/commit/6afaebe696cfb80c90f549eb4b3d2c9f60fb507b))
* **YouTube Music - Crossfade:** Equalizer apps show an error after quick skips and stop working after a pause ([#6866](https://github.com/MorpheApp/morphe-patches/issues/6866)) ([2edc701](https://github.com/MorpheApp/morphe-patches/commit/2edc701ed9fd376cee1dc18fdbad7c1bd594303f))
* **YouTube Music - Crossfade:** Find shuffle buttons in one layout pass ([#6858](https://github.com/MorpheApp/morphe-patches/issues/6858)) ([2bbb8ae](https://github.com/MorpheApp/morphe-patches/commit/2bbb8ae0153cd87fb126ffd477ac8a5b6aefeb07))
* **YouTube Music - Crossfade:** Track picked on a watch fades over the seek duration ([#6903](https://github.com/MorpheApp/morphe-patches/issues/6903)) ([0386785](https://github.com/MorpheApp/morphe-patches/commit/038678529cab06cb766fedcca2cf3a546abec9f7))
* **YouTube Music - Discord Rich Presence:** Last online track is shown while playing local files ([#6977](https://github.com/MorpheApp/morphe-patches/issues/6977)) ([31fa3b8](https://github.com/MorpheApp/morphe-patches/commit/31fa3b853d33f1cb016e540242405d82547a3b13))
* **YouTube Music - Downloads:** 1080p is saved in 720p if the AV1 decoder stops at 720p ([#7058](https://github.com/MorpheApp/morphe-patches/issues/7058)) ([5374015](https://github.com/MorpheApp/morphe-patches/commit/53740150b8a4182b55931d31d1507db7c3aa17da))
* **YouTube Music - Gemini support for Android Auto:** Improve search result matching ([#7000](https://github.com/MorpheApp/morphe-patches/issues/7000)) ([850b3c8](https://github.com/MorpheApp/morphe-patches/commit/850b3c84650a0b279215cc89e13fba6a843459b0))
* **YouTube Music - Navigation bar:** Extension does not compile because of a missing method declaration ([#7010](https://github.com/MorpheApp/morphe-patches/issues/7010)) ([a196a29](https://github.com/MorpheApp/morphe-patches/commit/a196a296eda68f9d411e7b705a15781519177167))
* **YouTube Music - Open other music player links:** Add patch root availability declaration ([#6872](https://github.com/MorpheApp/morphe-patches/issues/6872)) ([f6fefe1](https://github.com/MorpheApp/morphe-patches/commit/f6fefe102ed60bfe642758f8d8f825fd23b58be9))
* **YouTube Music - Scrobbling:** Show one toast instead of an error on every like when Last.fm refuses to love tracks ([#6938](https://github.com/MorpheApp/morphe-patches/issues/6938)) ([68d8bba](https://github.com/MorpheApp/morphe-patches/commit/68d8bbaff86bbb0b0710f5b049e29f9cf1bca6c7))
* **YouTube Music - Third-party lyrics:** Do not log errors for lyrics layouts that YouTube Music does not send ([#6940](https://github.com/MorpheApp/morphe-patches/issues/6940)) ([2b66adb](https://github.com/MorpheApp/morphe-patches/commit/2b66adbdb78c4580dbc217e7d90def405e91f05b))
* **YouTube Music - Third-party lyrics:** Do not wait for the segments of skipped tracks ([#6902](https://github.com/MorpheApp/morphe-patches/issues/6902)) ([f095b99](https://github.com/MorpheApp/morphe-patches/commit/f095b99e7b8b54e1b68e2c811d9e0efafd8bd81a))
* **YouTube Music - Third-party lyrics:** Find NetEase lyrics when the login is refused ([#6943](https://github.com/MorpheApp/morphe-patches/issues/6943)) ([2f801ac](https://github.com/MorpheApp/morphe-patches/commit/2f801ac9116c750a3768c9aceb8a83306f5d67fa))
* **YouTube Music - Third-party lyrics:** mark instrumental and unavailable ([#6931](https://github.com/MorpheApp/morphe-patches/issues/6931)) ([561e004](https://github.com/MorpheApp/morphe-patches/commit/561e00400ee23036708bcbacb35e796103942d05))
* **YouTube Music - Third-party lyrics:** VideoId state, lrc enhancement, download lyrics tag intergration ([#6790](https://github.com/MorpheApp/morphe-patches/issues/6790)) ([129d91f](https://github.com/MorpheApp/morphe-patches/commit/129d91fb4406feadda5a4c4a722d2838091ecddb))
* **YouTube Music - Third-party lyrics:** Wait before requesting LRCLIB again after it rate limits the app ([#6948](https://github.com/MorpheApp/morphe-patches/issues/6948)) ([40067e5](https://github.com/MorpheApp/morphe-patches/commit/40067e57a56ea29e53aead1ea25e93a741234f0b))
* **YouTube Music:** Search button disappearing from top bar ([4c97bd8](https://github.com/MorpheApp/morphe-patches/commit/4c97bd863fc2947b6ef3e25dbbcfe1110029f8e3))
* **YouTube:** "Force RenderNext" and the Save to playlist filters do not recognize the elements of a newer A/B test ([c98aacf](https://github.com/MorpheApp/morphe-patches/commit/c98aacf7ae2d4fce41c4e2fc1853b86d47ceab6e))
* **YouTube:** Buttons of the top bar are invisible with the light theme after leaving Shorts ([#7016](https://github.com/MorpheApp/morphe-patches/issues/7016)) ([f619ccf](https://github.com/MorpheApp/morphe-patches/commit/f619ccfa4398c101a09de11befd67d8e5f2118d7))
* **YouTube:** Double-tap seek pill moves ahead of the smooth seekbar ([1b5c27c](https://github.com/MorpheApp/morphe-patches/commit/1b5c27cd571f8fcb1e6aa922f924a21874dacf1c))
* **YouTube:** Feed badges cover the title of Shorts if the title is shown on more lines ([aba378d](https://github.com/MorpheApp/morphe-patches/commit/aba378d86e6d2a261232ed42a5b2e4834ceaf057))
* **YouTube:** Feed videos are cut off if they are scrolled while exiting fullscreen with RenderNext ([8311491](https://github.com/MorpheApp/morphe-patches/commit/8311491ae2ad716e06e54db8e74515ea5a2d44aa))
* **YouTube:** Handle uncovered cases and exceptions of several patches ([ca749c0](https://github.com/MorpheApp/morphe-patches/commit/ca749c0cf25fd4f7323eff01979569ab161d3448))
* **YouTube:** Hidden Shorts and videos leave empty cells in the grids, such as in the Subscriptions tab, with RenderNext ([#6878](https://github.com/MorpheApp/morphe-patches/issues/6878)) ([49ef8ab](https://github.com/MorpheApp/morphe-patches/commit/49ef8ab78ef9ba5712a1ab9b3ee87f0c74725fd2))
* **YouTube:** Large empty space below the Shorts if RenderNext does not measure them again ([#6878](https://github.com/MorpheApp/morphe-patches/issues/6878)) ([077d77e](https://github.com/MorpheApp/morphe-patches/commit/077d77efcf21e01bf387ffd401ef2faea62f770d))
* **YouTube:** Playback time of a Short is unknown if a link to it starts the app ([320d645](https://github.com/MorpheApp/morphe-patches/commit/320d645e7ca3d2c1f2d38fc3831fc348af239e1d))
* **YouTube:** View and like count badges are shifted if the app shows an icon beside the duration of the thumbnail ([976a2ea](https://github.com/MorpheApp/morphe-patches/commit/976a2eae20b035c05dfee36b95f5b75f1342661a))

## [3.0.262](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.262) (2026-12-25)

<!-- liquid-glass: V12.41 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The player buttons are glass from the moment they appear. The glass used to follow a quarter of a second after the icons

## [3.0.260](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.260) (2026-12-25)

<!-- liquid-glass: V12.40 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** In portrait the player buttons were darker than a bright video around them

## [3.0.258](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.258) (2026-12-25)

<!-- liquid-glass: V12.39 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the player buttons looks as on iOS over the same video: what is behind a button is clear in its middle and bent like petals toward its rim, and the glass is lighter than the video around it. Before, a button was bent so much that nothing could be seen through it
* **YouTube - Liquid Glass UI:** The whole video gets a bit darker while the player buttons are shown, as on iOS. It follows the "Player overlay opacity" setting
* **YouTube - Liquid Glass UI:** A touch lights up the whole player button, most of all under the finger

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The player buttons were darker than the video around them for a moment as they went away

## [3.0.257](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.257) (2026-12-25)

<!-- liquid-glass: V12.38 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The bottom bar jumped out of the screen and slid in again when the miniplayer was closed. The official Prerelease 2.8.0-dev.6 has the same fix

## [3.0.254](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.254) (2026-12-25)

<!-- liquid-glass: V12.37 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the player buttons changes together with the video. It has the picture of every frame of the video, at the moment that frame is seen, instead of about 13 pictures a second
* **YouTube - Liquid Glass UI:** The player buttons do not just fade in: the glass bulges out of the video as it appears. Where it is touched it swells, lights up from the finger on, and swings back

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The video was seen twice in the player buttons while they faded in and out

## [3.0.252](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.252) (2026-12-25)

<!-- liquid-glass: V12.36 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** The video behind the glass of the player buttons is as clear as on iOS: text and edges are seen through it, bent at the rim. The colors are those of the video

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The play, previous and next buttons were darker than the video around them, and the pills at the bottom of the fullscreen player were milky

## [3.0.250](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.250) (2026-12-25)

<!-- liquid-glass: V12.35 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** The video player buttons are clear glass, a little lighter than the video around them as on iOS, instead of gray discs. The dark background of the app no longer covers the glass, the rim is a fine bright line, and the pills of the fullscreen quick actions have it too

## [3.0.248](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.248) (2026-12-25)

<!-- liquid-glass: V12.34 V12.33.1 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** The glass of the video player buttons is matched to a photo of the real iOS glass: a stronger bend that reaches the middle of the button, natural colors, and a thin rim lit from above and below

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass of the video player buttons no longer keeps the picture of an earlier scene while the video is paused, and stays in place when the video is zoomed

## [3.0.246](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.246) (2026-12-25)

<!-- liquid-glass: V12.33 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** The buttons of the video player (play, next, time, fullscreen, quick actions) are clear Liquid Glass that bends the video at the edge. It copies the video only while the buttons are shown, and can be turned off with "Player button glass" in the Liquid Glass settings. Needs Android 13+

## [3.0.244](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.244) (2026-12-25)

<!-- liquid-glass: V12.32 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The Shorts top bar buttons (sound, AI, search, more) have their glass circles again when the hidden top bar of Home is still open below the Shorts

## [3.0.242](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.242) (2026-12-25)

<!-- liquid-glass: V12.31 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** Shorts circles have an even translucent fill with one thin rim, and "Shorts video glass" blurs the video behind them more

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The Shorts top bar buttons have their glass circles again with the new Shorts header of YouTube

## [3.0.240](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.240) (2026-12-25)

<!-- liquid-glass: V12.30 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** Shorts buttons have their glass circles again when YouTube draws all side buttons, or the whole top bar, in a single view (RenderNext)

## [3.0.238](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.238) (2026-12-25)

<!-- liquid-glass: V12.29 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass UI:** The glass circles at the top of Shorts no longer disappear or appear late when a Short is paused or resumed
* **YouTube - Liquid Glass UI:** The like, comment, share and remix buttons of Shorts have their glass circles again with the new YouTube button layout. The circles are slightly smaller there (34dp) so they do not touch the labels

## [3.0.235](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.235) (2026-12-24)

<!-- liquid-glass: V12.28 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** The bar styles now look clearly different. Clear lets the page show through, Tinted blurs the text behind for the most readable icons, and Balanced has more vivid colors and a slightly brighter edge
* **YouTube - Liquid Glass UI:** The custom blur and tint sliders work over their whole range in the dark theme, and the render quality no longer changes the blur

## [3.0.233](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.233) (2026-12-24)

<!-- liquid-glass: V12.27 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass UI:** One patch now replaces `Liquid Glass navigation`, `Liquid Glass menus` and `Liquid Glass buttons`. If Manager keeps an older patch selection, select `Liquid Glass UI` once

## [3.0.228](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.228) (2026-12-24)

<!-- liquid-glass: V12.26 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Works with official Morphe Patches 2.8.0-dev.3. If the new official `Liquid glass` patch is also selected, this bundle draws the navigation bar and menus, and the official patch draws the miniplayer and thumbnail badges

## [3.0.225](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.225) (2026-12-23)

<!-- liquid-glass: V12.25.4 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** The glass circle of the Shorts like button no longer disappears, and the icon and press ripple no longer jump down, while the like animation plays

## [3.0.223](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.223) (2026-12-22)

<!-- liquid-glass: V12.25.3 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** The bar no longer loses its glass after a video is minimized or the miniplayer is closed
* **YouTube - Liquid Glass navigation:** A slight scroll no longer hides and shows the bar repeatedly, and the bar no longer turns dark while it comes back over the miniplayer

## [3.0.221](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.221) (2026-12-22)

<!-- liquid-glass: V12.25.2 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** The video behind the Shorts buttons is no longer copied while the Short is paused
* **YouTube - Liquid Glass navigation:** The buttons of the bar are measured when the layout changes instead of on every frame

## [3.0.219](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.219) (2026-12-22)

<!-- liquid-glass: V12.25.1 -->
<!-- upstream: v2.7.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Hiding and showing the bar on scroll does less work: the page is not laid out again, the bar is not redrawn on every frame of the animation, and nothing is updated while the bar is hidden

## [3.0.218](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.218) (2026-12-22)

<!-- liquid-glass: V12.25 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass navigation:** When scrolling hides the bottom bar, it now shrinks and fades away, and grows back when it returns, instead of staying on screen at a smaller size. Turn off "Shrink away on scroll" in the Liquid Glass settings to slide it out as before

## [3.0.214](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.214) (2026-12-22)

<!-- liquid-glass: V12.24 -->
<!-- upstream: v2.7.0 -->

### ✨ New Features

* **YouTube - Liquid Glass navigation:** The bottom bar shrinks when scrolling down and grows back when scrolling up, touching the bar, or opening another tab or a video, instead of being hidden on scroll. Turn it off with "Shrink on scroll" in the Liquid Glass settings to hide the bar as before

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Pressing another tab moves the highlight to it, instead of showing a highlight on both tabs

Official Morphe Patches 2.7.0:

### ✨ New Features

* **Reddit - Navigation bar:** Add a live preview of the navigation bar to its settings ([#6571](https://github.com/MorpheApp/morphe-patches/issues/6571)) ([871cc05](https://github.com/MorpheApp/morphe-patches/commit/871cc05e452e6eac31be327cbad10ed163a6b557))
* **Reddit - Theme:** Add a color editor with a live preview and theme cards ([#6649](https://github.com/MorpheApp/morphe-patches/issues/6649)) ([d1bf5f6](https://github.com/MorpheApp/morphe-patches/commit/d1bf5f68f6d4380e4205d3c6c9e2a5794dbb0737))
* **Reddit:** Add `Change start page` patch ([#6744](https://github.com/MorpheApp/morphe-patches/issues/6744)) ([be01bee](https://github.com/MorpheApp/morphe-patches/commit/be01bee832fe78cc0f097aa870cd1e0db9524723))
* **Reddit:** Add `Chat bubbles` patch ([#6426](https://github.com/MorpheApp/morphe-patches/issues/6426)) ([d562f72](https://github.com/MorpheApp/morphe-patches/commit/d562f72be3acd8486fad920bffecb264a359357a))
* **Reddit:** Add `Disable swipe to delete notifications` patch ([#6398](https://github.com/MorpheApp/morphe-patches/issues/6398)) ([2a50fd2](https://github.com/MorpheApp/morphe-patches/commit/2a50fd25901839b1f067b036552e34cd6edbb7b5))
* **Reddit:** Add `Hide viewed posts` patch ([#6493](https://github.com/MorpheApp/morphe-patches/issues/6493)) ([6ffdbde](https://github.com/MorpheApp/morphe-patches/commit/6ffdbdee795b9e42540fd11afbb70bf4f5552ef0))
* **Reddit:** Add `Navigation icon size` patch ([#6773](https://github.com/MorpheApp/morphe-patches/issues/6773)) ([d2c32a7](https://github.com/MorpheApp/morphe-patches/commit/d2c32a754339a35cf001d7c9e120309d793680c9))
* **Reddit:** Add `Swipe posts` patch ([#6570](https://github.com/MorpheApp/morphe-patches/issues/6570)) ([3c90d7e](https://github.com/MorpheApp/morphe-patches/commit/3c90d7ecadfd91c71c9a53025b341271e7dc2c1f))
* **Reddit:** Reorganise the Morphe settings pages ([#6772](https://github.com/MorpheApp/morphe-patches/issues/6772)) ([9a952c6](https://github.com/MorpheApp/morphe-patches/commit/9a952c63240a3ad5cdba651944a55a95914dbfd8))
* **Settings:** Auto-export the settings to a file ([#6346](https://github.com/MorpheApp/morphe-patches/issues/6346)) ([128f3ba](https://github.com/MorpheApp/morphe-patches/commit/128f3ba8bcc22d5b010f6c904ca42003c39836ea))
* **Spoof video streams:** Use the current versions of Edge, WebView and the website for the web clients ([0b41c38](https://github.com/MorpheApp/morphe-patches/commit/0b41c3841467a5af924f814c0452d21c382ff336))
* **YouTube - Captions:** Add "Captions in miniplayer" setting ([#6486](https://github.com/MorpheApp/morphe-patches/issues/6486)) ([78cbe8e](https://github.com/MorpheApp/morphe-patches/commit/78cbe8eb070accd82ff56a1e51d72bb22883f0cf))
* **YouTube - Captions:** Add in-video transcript search ([#6567](https://github.com/MorpheApp/morphe-patches/issues/6567)) ([cfc7fb7](https://github.com/MorpheApp/morphe-patches/commit/cfc7fb77764506502a5b4af20f0f9cafa60342f6))
* **YouTube - Captions:** Allow disabling the patch or using the Android caption style ([#6678](https://github.com/MorpheApp/morphe-patches/issues/6678)) ([1ff54a5](https://github.com/MorpheApp/morphe-patches/commit/1ff54a52ce3e29f8f088bc6cbe5cceca5625f74e))
* **YouTube - Captions:** Allow overriding publisher styles ([#6741](https://github.com/MorpheApp/morphe-patches/issues/6741)) ([cc63a86](https://github.com/MorpheApp/morphe-patches/commit/cc63a865a921b5781ea93a7db25c17028c575bdf))
* **YouTube - Captions:** Rework caption architecture for reliability and performance ([#6499](https://github.com/MorpheApp/morphe-patches/issues/6499)) ([535c148](https://github.com/MorpheApp/morphe-patches/commit/535c14890d255b81d10727cac0b5f2f6d0969b72))
* **YouTube - Captions:** Set automatic captions separately for videos and Shorts ([#6606](https://github.com/MorpheApp/morphe-patches/issues/6606)) ([5cb2ec4](https://github.com/MorpheApp/morphe-patches/commit/5cb2ec4d55837f4bfd58d991a5c24f469b1ca91c))
* **YouTube - Casting:** Add an option to disable the automatic TV connection ([#6619](https://github.com/MorpheApp/morphe-patches/issues/6619)) ([19ec167](https://github.com/MorpheApp/morphe-patches/commit/19ec167045e1fa78fb849f9c2f246f42aa7c95d2))
* **YouTube - Channel whitelist:** Apply 1x speed immediately after whitelisting the playing channel ([#5019](https://github.com/MorpheApp/morphe-patches/issues/5019)) ([#6661](https://github.com/MorpheApp/morphe-patches/issues/6661)) ([6e71dc3](https://github.com/MorpheApp/morphe-patches/commit/6e71dc3321b8862936fdf61481ed1fc44b9e21ac))
* **YouTube - Copy video link:** Add Copy link to the Shorts player menu ([#6572](https://github.com/MorpheApp/morphe-patches/issues/6572)) ([f0252bc](https://github.com/MorpheApp/morphe-patches/commit/f0252bc4ecb1de38e4b5faeaeaf7e52129c4a140))
* **YouTube - DeArrow:** Add `Anonymize DeArrow usage` setting ([#6436](https://github.com/MorpheApp/morphe-patches/issues/6436)) ([34574cf](https://github.com/MorpheApp/morphe-patches/commit/34574cf9b9b070298e6e59c3a15a7b9dd6d156d4))
* **YouTube - DeArrow:** Add setting to pick if DeArrow toggle icon is shown for titles, thumbnails, or both ([2bcde1c](https://github.com/MorpheApp/morphe-patches/commit/2bcde1ccf9c0f4788496732487a7be612677251c))
* **YouTube - Feed card layout:** Remove the card layouts ([b8a2704](https://github.com/MorpheApp/morphe-patches/commit/b8a270460a2827c3efd44b9d882ffd73225bbeec))
* **YouTube - Feed card layout:** Restore additional feed card styles ([#6849](https://github.com/MorpheApp/morphe-patches/issues/6849)) ([591bcfc](https://github.com/MorpheApp/morphe-patches/commit/591bcfc608a82cf91640ab75b856f3864d97147b))
* **YouTube - Force animations:** Animate the cursor of the search bar ([1d456c1](https://github.com/MorpheApp/morphe-patches/commit/1d456c140a53098dc171564c379467f8e4575da9))
* **YouTube - Ghost mode:** Redraw the icons to match the player buttons ([#6431](https://github.com/MorpheApp/morphe-patches/issues/6431)) ([a45e49c](https://github.com/MorpheApp/morphe-patches/commit/a45e49ce9e4ca00ecca5cf36922594cfcbac36e4))
* **YouTube - Hide layout components:** Add options to hide course, playlist and podcast cards ([#6581](https://github.com/MorpheApp/morphe-patches/issues/6581)) ([8a76840](https://github.com/MorpheApp/morphe-patches/commit/8a76840df5f2b51a3ffc7b6f7eb5e53297606c30))
* **YouTube - Hide layout components:** Remove the deprecated "Hide preview comment" setting of the video player ([74e5340](https://github.com/MorpheApp/morphe-patches/commit/74e534099eed5325469bca45853c8723cc9e69f9))
* **YouTube - Hide layout components:** Restore "Hide preview comment" of the video player with a better way to filter it, with both Litho and RenderNext ([#6840](https://github.com/MorpheApp/morphe-patches/issues/6840)) ([0fba144](https://github.com/MorpheApp/morphe-patches/commit/0fba144253e2e7b5ca8e9f35c9324a009bca7d86))
* **YouTube - Hide player overlay buttons:** Add a background to the top buttons ([#6551](https://github.com/MorpheApp/morphe-patches/issues/6551)) ([7fefc6d](https://github.com/MorpheApp/morphe-patches/commit/7fefc6d47ed83bb75808687b84ae2d8a50b23b61))
* **YouTube - Hide Shorts components:** Add option to hide Shorts header ([#6663](https://github.com/MorpheApp/morphe-patches/issues/6663)) ([1a428e5](https://github.com/MorpheApp/morphe-patches/commit/1a428e56389766a5436bb6e87d8c5c8cf634f031))
* **YouTube - Loop video:** Loop from the start of the video if the start of the range is empty ([7ad8b33](https://github.com/MorpheApp/morphe-patches/commit/7ad8b33c98c605f7494a825a15bfc0894f3e87c8))
* **YouTube - Miniplayer:** Offer the Modern 3 type again on 21.29+ ([#5997](https://github.com/MorpheApp/morphe-patches/issues/5997)) ([38558a1](https://github.com/MorpheApp/morphe-patches/commit/38558a102ef2fc870367e6c40c7b988121a76ef2))
* **YouTube - Navigation bar:** Add Downloads and History buttons ([#6538](https://github.com/MorpheApp/morphe-patches/issues/6538)) ([a1fe6d4](https://github.com/MorpheApp/morphe-patches/commit/a1fe6d47619d343bf9608a3efea99244dcba1f94))
* **YouTube - Navigation bar:** Add option to clear search when opened ([#2590](https://github.com/MorpheApp/morphe-patches/issues/2590)) ([#6662](https://github.com/MorpheApp/morphe-patches/issues/6662)) ([dc3fa77](https://github.com/MorpheApp/morphe-patches/commit/dc3fa77dc0689f4032d3ea211de62707acbccf4e))
* **YouTube - Navigation bar:** Add option to hide the account page Settings button ([#6660](https://github.com/MorpheApp/morphe-patches/issues/6660)) ([ef37a6e](https://github.com/MorpheApp/morphe-patches/commit/ef37a6e6f795976c26e1fbdd1a50828175ec0b87))
* **YouTube - Navigation bar:** Add options to hide the account picture ([#5995](https://github.com/MorpheApp/morphe-patches/issues/5995)) ([ebf558e](https://github.com/MorpheApp/morphe-patches/commit/ebf558efe9b2cbda72837654de14decc97274fcb))
* **YouTube - Replay slower button:** Allow hiding the button without disabling swipe to replay ([#6738](https://github.com/MorpheApp/morphe-patches/issues/6738)) ([889a0e0](https://github.com/MorpheApp/morphe-patches/commit/889a0e08596862089ceb795eb9548eb2e2259c67))
* **YouTube - Save to Watch later:** Save videos with the command of the app ([cc70dc3](https://github.com/MorpheApp/morphe-patches/commit/cc70dc3b15d0677913b0bfdb76f81bcb4931901b))
* **YouTube - Settings:** Include app and patch versions in exported settings filename ([#6658](https://github.com/MorpheApp/morphe-patches/issues/6658)) ([79b581b](https://github.com/MorpheApp/morphe-patches/commit/79b581bcb50f63df06fab2bfbda1ca4c094e4089))
* **YouTube - Shorts action buttons:** Show the view count of Shorts ([#6558](https://github.com/MorpheApp/morphe-patches/issues/6558)) ([b008583](https://github.com/MorpheApp/morphe-patches/commit/b008583cbc2fa562d6a8b7cb879d73667c773cff))
* **YouTube - Spoof video streams:** Expose TV_DASH as a selectable spoof streaming client ([#6764](https://github.com/MorpheApp/morphe-patches/issues/6764)) ([4f5980a](https://github.com/MorpheApp/morphe-patches/commit/4f5980a44cf4063d5a0654ccc4859915d1aeb414))
* **YouTube - Video action bar:** Show the full video title on as many lines as it needs ([c444f51](https://github.com/MorpheApp/morphe-patches/commit/c444f51c8eb5d38f783d434d1597c8f853b34c83))
* **YouTube / YouTube Music - Custom branding:** Show the header logos in place of their names ([2cddfe7](https://github.com/MorpheApp/morphe-patches/commit/2cddfe72c6699d152d93874457fb7ade73b926b8))
* **YouTube / YouTube Music - SponsorBlock:** Show the segment behavior in the text color ([51ca891](https://github.com/MorpheApp/morphe-patches/commit/51ca891424d8169c169b913feeaafe7b698118fd))
* **YouTube / YouTube Music:** Merge duplicated settings ([#6591](https://github.com/MorpheApp/morphe-patches/issues/6591)) ([55dd515](https://github.com/MorpheApp/morphe-patches/commit/55dd515b3f8899c3b54a84004fa6a97fd61d7370))
* **YouTube Music - Animated artwork:** Add option to exclude Apple Music artwork from the full-screen player ([#6532](https://github.com/MorpheApp/morphe-patches/issues/6532)) ([932a44e](https://github.com/MorpheApp/morphe-patches/commit/932a44ef90a2e5bcba1fe81ebe3277e09d75547d))
* **YouTube Music - Change miniplayer color:** Add custom miniplayer background color ([#6643](https://github.com/MorpheApp/morphe-patches/issues/6643)) ([1770043](https://github.com/MorpheApp/morphe-patches/commit/1770043512134d253af4a24b66fc50fda011b9ee))
* **YouTube Music - Discord Rich Presence:** Add custom activity name ([#6646](https://github.com/MorpheApp/morphe-patches/issues/6646)) ([efde080](https://github.com/MorpheApp/morphe-patches/commit/efde080b4cb8cc87bbb05e95389b1c1176a2144a))
* **YouTube Music - Hide layout components:** Add option to hide artists in the Library ([#6654](https://github.com/MorpheApp/morphe-patches/issues/6654)) ([144c25a](https://github.com/MorpheApp/morphe-patches/commit/144c25a2c587775efcf0a70151f36faa7875c04c))
* **YouTube Music - Hide layout components:** Add option to hide the floating Play button ([#6656](https://github.com/MorpheApp/morphe-patches/issues/6656)) ([0f82b32](https://github.com/MorpheApp/morphe-patches/commit/0f82b32673725d90d28c4814598eca1ac34a2533))
* **YouTube Music - Hide layout components:** Add options to hide Liked music and Episodes for later ([#6655](https://github.com/MorpheApp/morphe-patches/issues/6655)) ([cf37843](https://github.com/MorpheApp/morphe-patches/commit/cf378432bf9bfb8018d691569ba91c1a570e00c9))
* **YouTube Music - Miniplayer:** Add option to use normal miniplayer in lyrics and comments ([#4785](https://github.com/MorpheApp/morphe-patches/issues/4785)) ([#6630](https://github.com/MorpheApp/morphe-patches/issues/6630)) ([88ff5da](https://github.com/MorpheApp/morphe-patches/commit/88ff5dae47c8b767c7200b9cbe0da68f12b7356d))
* **YouTube Music - Navigation bar:** Add `Restore Samples tab` option ([#6755](https://github.com/MorpheApp/morphe-patches/issues/6755)) ([7005a2f](https://github.com/MorpheApp/morphe-patches/commit/7005a2f4b2b8d8ebd6e050b373fbe5ce0a2b02e7))
* **YouTube Music - Theme:** Add a light theme, text and accent colors ([#6665](https://github.com/MorpheApp/morphe-patches/issues/6665)) ([5c40e0b](https://github.com/MorpheApp/morphe-patches/commit/5c40e0bdf1cd7ae18bfe9b36529b8bf43483889d))
* **YouTube Music - Third-party lyrics:** Add option to hide artist name with live lyrics ([#6650](https://github.com/MorpheApp/morphe-patches/issues/6650)) ([f0d0a8c](https://github.com/MorpheApp/morphe-patches/commit/f0d0a8c6b41ef895b1b518ca6c16c1a022728c86))
* **YouTube Music - Third-party lyrics:** Auto-fetch lyrics on download and separate from cache ([#6700](https://github.com/MorpheApp/morphe-patches/issues/6700)) ([4649339](https://github.com/MorpheApp/morphe-patches/commit/4649339336dddffc7ef9d9eea5fd2e83a3aa832d))
* **YouTube Music:** Add "Gemini support for Android Auto" patch ([#6601](https://github.com/MorpheApp/morphe-patches/issues/6601)) ([225fa91](https://github.com/MorpheApp/morphe-patches/commit/225fa916850e6f50af152055ccb69e9a6433efd3))
* **YouTube Music:** Add `Apple Music player` patch ([#6323](https://github.com/MorpheApp/morphe-patches/issues/6323)) ([9092a91](https://github.com/MorpheApp/morphe-patches/commit/9092a9121ca0839c0bba74d9917074b22f1c003c))
* **YouTube Music:** Add `Ask Music` patch ([#6285](https://github.com/MorpheApp/morphe-patches/issues/6285)) ([e856faf](https://github.com/MorpheApp/morphe-patches/commit/e856faf914e118d49bd869fef30efeaf7754068f))
* **YouTube Music:** Add `Player view count` patch ([#6402](https://github.com/MorpheApp/morphe-patches/issues/6402)) ([4c89df3](https://github.com/MorpheApp/morphe-patches/commit/4c89df3e7ac120a0bf51f3207523aa572a218335))
* **YouTube Music:** Add Save start time patch ([#6642](https://github.com/MorpheApp/morphe-patches/issues/6642)) ([2534633](https://github.com/MorpheApp/morphe-patches/commit/2534633667489994eae40109dddd58fd1a1b2a57))
* **YouTube Music:** Add Share links of other music services patch ([#6548](https://github.com/MorpheApp/morphe-patches/issues/6548)) ([d2b81b4](https://github.com/MorpheApp/morphe-patches/commit/d2b81b4c1cbfa6ecabe90ce429fba8c3a30bdaeb))
* **YouTube Music:** Add toggle to hide No connection bar offline ([#6696](https://github.com/MorpheApp/morphe-patches/issues/6696)) ([d1cabe9](https://github.com/MorpheApp/morphe-patches/commit/d1cabe9090f2200124826101d18fa2d05a2a07b3))
* **YouTube Music:** Manual Song Replacement with persistent Audio/Video switching ([#6279](https://github.com/MorpheApp/morphe-patches/issues/6279)) ([644bdef](https://github.com/MorpheApp/morphe-patches/commit/644bdef112a725684cfe54dd6ba3ff20d892a0f0))
* **YouTube:** Add `Keyboard shortcuts` patch ([#5993](https://github.com/MorpheApp/morphe-patches/issues/5993)) ([c8bc4ee](https://github.com/MorpheApp/morphe-patches/commit/c8bc4ee89b039f2f02adb4428c426b55bed5a310))
* **YouTube:** Add `Restore home feed` patch ([#5992](https://github.com/MorpheApp/morphe-patches/issues/5992)) ([36bacb7](https://github.com/MorpheApp/morphe-patches/commit/36bacb753423e5e51a885053904831ab03cc244d))
* **YouTube:** Add Force RenderNext ([#6685](https://github.com/MorpheApp/morphe-patches/issues/6685)) ([918174d](https://github.com/MorpheApp/morphe-patches/commit/918174d26ef9a07d7cf942cb00ea72abd6da2c0a))
* **YouTube:** Add frosted player buttons ([#6539](https://github.com/MorpheApp/morphe-patches/issues/6539)) ([618539e](https://github.com/MorpheApp/morphe-patches/commit/618539e5cae1058c3da86530ce77678aaa495ee7))
* **YouTube:** Add search to the Save to playlist menu and a Hide music playlists patch ([#6056](https://github.com/MorpheApp/morphe-patches/issues/6056)) ([197f5be](https://github.com/MorpheApp/morphe-patches/commit/197f5beb968f32a3d75c18586df9fd5ef9a74746))
* **YouTube:** Dim player toggle buttons while their feature is off ([e6a61b0](https://github.com/MorpheApp/morphe-patches/commit/e6a61b0cafad33bbcafd323fcb582b89a6c80f30))

### 🐛 Bug Fixes

* **Clone app:** Clone Google Photos providers ([#6699](https://github.com/MorpheApp/morphe-patches/issues/6699)) ([4ffc9e1](https://github.com/MorpheApp/morphe-patches/commit/4ffc9e1992c46de7f788557c9a6131b5c769c265))
* Drop trailing periods and long dashes from strings ([59dbd8a](https://github.com/MorpheApp/morphe-patches/commit/59dbd8abaabc35e922e1a81f21f387d56c0ec7d4))
* **Reddit - Hide media viewer components:** Prevent feed flicker when closing the media viewer ([#6693](https://github.com/MorpheApp/morphe-patches/issues/6693)) ([8c23069](https://github.com/MorpheApp/morphe-patches/commit/8c230691f02a47152359eca7135ae0d0abeb79fa))
* **Reddit - Navigation bar:** Fill shortcut icons when selected ([#6419](https://github.com/MorpheApp/morphe-patches/issues/6419)) ([f3bf4d2](https://github.com/MorpheApp/morphe-patches/commit/f3bf4d2cc3bd1af424aa46cec203456981535185))
* **Reddit - Navigation bar:** Hide the profile ring when a shortcut is selected ([#6420](https://github.com/MorpheApp/morphe-patches/issues/6420)) ([e5c1e15](https://github.com/MorpheApp/morphe-patches/commit/e5c1e15623347915e732179851802fbb1f4b65d7))
* **Reddit - Rounded post cards:** Keep pure black cards black in the AMOLED theme ([#6451](https://github.com/MorpheApp/morphe-patches/issues/6451)) ([#6632](https://github.com/MorpheApp/morphe-patches/issues/6632)) ([72a8098](https://github.com/MorpheApp/morphe-patches/commit/72a8098f65aadb9e7b49f1753e065633baa6206b))
* **Reddit - Swipe posts:** Hide and Mark as viewed open the post menu on recommended posts ([#6638](https://github.com/MorpheApp/morphe-patches/issues/6638)) ([3ceb957](https://github.com/MorpheApp/morphe-patches/commit/3ceb957961c6104c41bb672f366309ddd346620d))
* **Reddit:** Add experimental support for `2026.51.0` ([#6721](https://github.com/MorpheApp/morphe-patches/issues/6721)) ([626bb58](https://github.com/MorpheApp/morphe-patches/commit/626bb58c70b48e46a557c11a185cc3ba027c4da4))
* **Settings assistant:** Find settings by words of their AI hints ([698efd6](https://github.com/MorpheApp/morphe-patches/commit/698efd6d2b8cb5c7d5296ce06c08c005422d9079))
* **Settings assistant:** Indexing the settings after an update makes the app lag ([45910e8](https://github.com/MorpheApp/morphe-patches/commit/45910e82ddc16df28f5e3e6c4187379f89e97d62))
* **Settings assistant:** Show settings matching AI hints if Gemini Nano fails ([b53d918](https://github.com/MorpheApp/morphe-patches/commit/b53d918a5bbceba9a5e31b16a705e43b2f51077b))
* **Settings:** Search bar of sub-pages is too tall ([7e51fbc](https://github.com/MorpheApp/morphe-patches/commit/7e51fbcbcb7ead48a7d46c9d1f8351bed2000634))
* solved CI compilation error ([a087566](https://github.com/MorpheApp/morphe-patches/commit/a0875668b929998840e443ac42637a05110c77b0))
* **Spoof video stream:** Only decompress SABR bodies of rewritten clients ([#6670](https://github.com/MorpheApp/morphe-patches/issues/6670)) ([a17f8b5](https://github.com/MorpheApp/morphe-patches/commit/a17f8b5ebdf99cb0170e8bffeac4ccff14bb5289))
* **Spoof video stream:** Read gzip compressed SABR request bodies ([#6439](https://github.com/MorpheApp/morphe-patches/issues/6439)) ([cdfca54](https://github.com/MorpheApp/morphe-patches/commit/cdfca5403230d20afea9d9b60903a4c5fed1c696))
* **Spoof video streams:** Remove experimental visionOS clients that no longer work reliably ([653aa6a](https://github.com/MorpheApp/morphe-patches/commit/653aa6af38e9ce651acbe101fd7cf3bc9fabaca4))
* **Spoof video streams:** Web clients stop working for the session after the system kills the JavaScript sandbox ([18062c9](https://github.com/MorpheApp/morphe-patches/commit/18062c957fba4c6c956cbd022fb91c11be39ac37))
* **YouTube - Ambient mode:** Feed cards drawn again under the watch page stay opaque in part after the player is minimized ([b65c0cf](https://github.com/MorpheApp/morphe-patches/commit/b65c0cf88a81400fe422475b1f549e47ff41a4ea))
* **YouTube - Ambient mode:** Fix RenderNext card backdrops and channel colors ([#6481](https://github.com/MorpheApp/morphe-patches/issues/6481)) ([d3e1812](https://github.com/MorpheApp/morphe-patches/commit/d3e18123b1e344d01a8768790035c8807865b4a4))
* **YouTube - Ambient mode:** Keep the channel colors on its about page ([1556ff0](https://github.com/MorpheApp/morphe-patches/commit/1556ff01ae97fbbda89200448a10f18061188a92))
* **YouTube - Ambient mode:** Shorts glow stays after switching tabs and spreads under the comments ([#6478](https://github.com/MorpheApp/morphe-patches/issues/6478)) ([d7bf48b](https://github.com/MorpheApp/morphe-patches/commit/d7bf48b65bcec6f56ba746ab033f144d8db6c8cf))
* **YouTube - Ambient mode:** The current video of the playlist panel does not show the light of the player ([b6eb02d](https://github.com/MorpheApp/morphe-patches/commit/b6eb02d1cfa1b0490c5bb5318094fde86c101a2d))
* **YouTube - Ambient mode:** The details page of a channel is black while it slides out with back ([22929b7](https://github.com/MorpheApp/morphe-patches/commit/22929b74201156ab35d5d17175b25b5da127567c))
* **YouTube - Ambient mode:** Top bar of the home feed turns dark after scrolling or leaving the Shorts ([#6479](https://github.com/MorpheApp/morphe-patches/issues/6479)) ([0654992](https://github.com/MorpheApp/morphe-patches/commit/0654992a0edcee10235b4e0113fddfd00c73e5b7))
* **YouTube - Ask flyout menu:** Keyboard closes or covers the text field on tablets, such as with a hidden taskbar ([dc8091c](https://github.com/MorpheApp/morphe-patches/commit/dc8091c1be08d8204ec0ff3d8d8e889bfc229a47))
* **YouTube - Captions:** Hide PiP captions while the PiP setting is off ([#6466](https://github.com/MorpheApp/morphe-patches/issues/6466)) ([7b0df58](https://github.com/MorpheApp/morphe-patches/commit/7b0df585e8610c8aa722d38ef0be00649ca5f42e))
* **YouTube - Captions:** Map generic zh captions to Simplified Chinese ([#6690](https://github.com/MorpheApp/morphe-patches/issues/6690)) ([b650316](https://github.com/MorpheApp/morphe-patches/commit/b6503169d1c5a8fd6ce00aaef41fba172e62c178))
* **YouTube - Captions:** Patching fails on YouTube 20.26 ([f1a894b](https://github.com/MorpheApp/morphe-patches/commit/f1a894b601d0bc5eca88a67195576e0b12680c4c))
* **YouTube - Captions:** Preserve shadow and outline effects on progressive captions ([#6734](https://github.com/MorpheApp/morphe-patches/issues/6734)) ([0f285d5](https://github.com/MorpheApp/morphe-patches/commit/0f285d5395dccc1b32adfbe99e8ef3819672175d))
* **YouTube - Channel search:** Avoid UI freeze on large sorted results ([#6747](https://github.com/MorpheApp/morphe-patches/issues/6747)) ([1597fec](https://github.com/MorpheApp/morphe-patches/commit/1597fecfb34e6c4604fa4d46b0e6ff5f2122fe0a))
* **YouTube - Client side queue:** Multiple fixes and enhancements ([#6440](https://github.com/MorpheApp/morphe-patches/issues/6440)) ([5373dd4](https://github.com/MorpheApp/morphe-patches/commit/5373dd45d51da7b4d96ddd9eb83c41136de78f9b))
* **YouTube - Client side queue:** Restore adding videos from Home feed ([#6418](https://github.com/MorpheApp/morphe-patches/issues/6418)) ([35f5963](https://github.com/MorpheApp/morphe-patches/commit/35f5963dd4a9c7336cbf273d73fc1bd42c359e6c))
* **YouTube - Client side queue:** Start the next queued video in the background ([#6779](https://github.com/MorpheApp/morphe-patches/issues/6779)) ([30ee778](https://github.com/MorpheApp/morphe-patches/commit/30ee778c80a0c7b63cb495c08a5f853cb20a38bc))
* **YouTube - Client-side queue:** Restore replay behavior ([#6775](https://github.com/MorpheApp/morphe-patches/issues/6775)) ([3cd7ae6](https://github.com/MorpheApp/morphe-patches/commit/3cd7ae689472599b405ebb87e88b7489c25ca782))
* **YouTube - Client/Premium-style queue:** Fix the first video added to the queue from History page ([#6668](https://github.com/MorpheApp/morphe-patches/issues/6668)) ([75551c0](https://github.com/MorpheApp/morphe-patches/commit/75551c0357185bf20b9cf8b349a3d2f2f18293ea))
* **YouTube - Comment search:** Show replies of searched comments by their replied comment id ([#6574](https://github.com/MorpheApp/morphe-patches/issues/6574)) ([9665c92](https://github.com/MorpheApp/morphe-patches/commit/9665c92976f7feb66bb1201b143865fbbc4813a0))
* **YouTube - Comment search:** Show replies of searched comments by their replied comment id ([#6574](https://github.com/MorpheApp/morphe-patches/issues/6574)) ([#6636](https://github.com/MorpheApp/morphe-patches/issues/6636)) ([f156e61](https://github.com/MorpheApp/morphe-patches/commit/f156e6106a2375f98d9de8539611d85e8a598883))
* **YouTube - Comment search:** Show replies of the comments while searching ([#6574](https://github.com/MorpheApp/morphe-patches/issues/6574)) ([a988365](https://github.com/MorpheApp/morphe-patches/commit/a98836515c5326bc40d527c600660efdad338cbd))
* **YouTube - Continue watching on startup:** Hide the restored miniplayer label while the startup animation view is visible ([#6298](https://github.com/MorpheApp/morphe-patches/issues/6298)) ([814a7e6](https://github.com/MorpheApp/morphe-patches/commit/814a7e6adfee337a30ce51a20fa4102b220b9d8f))
* **YouTube - Continue watching on startup:** Hide the restored miniplayer label while the startup animation view is visible ([#6298](https://github.com/MorpheApp/morphe-patches/issues/6298)) ([#6637](https://github.com/MorpheApp/morphe-patches/issues/6637)) ([9c80c01](https://github.com/MorpheApp/morphe-patches/commit/9c80c01de4a922770e8403bf7e0f982782829b74))
* **YouTube - Continue watching on startup:** Keep the restored miniplayer label below the startup animation ([#6298](https://github.com/MorpheApp/morphe-patches/issues/6298)) ([8597f37](https://github.com/MorpheApp/morphe-patches/commit/8597f37f07dd6ab19a013ffcfcb032d7b888c31c))
* **YouTube - DeArrow:** Load the original thumbnail of RenderNext cards when the icon is tapped ([1916d7d](https://github.com/MorpheApp/morphe-patches/commit/1916d7d07bac283c083444e402e28ee9a760dba7))
* **YouTube - DeArrow:** Restore DeArrow titles and icon taps on RenderNext ([#6454](https://github.com/MorpheApp/morphe-patches/issues/6454)) ([b6420a5](https://github.com/MorpheApp/morphe-patches/commit/b6420a57bca7bab04dec6fae761f28b0abfb3b79))
* **YouTube - Disable auto feed refresh:** Back button of the search does not work after the app comes back from the background ([#6604](https://github.com/MorpheApp/morphe-patches/issues/6604)) ([77ba854](https://github.com/MorpheApp/morphe-patches/commit/77ba8541ce9b700101f742d28f86e056c021ac2c))
* **YouTube - Disable auto feed refresh:** Playlists do not refresh automatically after they become outdated ([f72b970](https://github.com/MorpheApp/morphe-patches/commit/f72b9709c54476e5d50b84620a84405469772909)), closes [#6437](https://github.com/MorpheApp/morphe-patches/issues/6437)
* **YouTube - Disable layout updates:** "More videos" overlay of fullscreen is broken when layout updates are not disabled ([#6797](https://github.com/MorpheApp/morphe-patches/issues/6797)) ([#6847](https://github.com/MorpheApp/morphe-patches/issues/6847)) ([1265419](https://github.com/MorpheApp/morphe-patches/commit/1265419559d0493a8e3b55d378515783f3fa2f5d))
* **YouTube - Disable video codecs:** Use VP9 by default only if the device has a hardware VP9 decoder ([6ac85fa](https://github.com/MorpheApp/morphe-patches/commit/6ac85fa71034466f9fd5c4043c48b2618ab1aac1))
* **YouTube - Discord Rich Presence:** Keep Discord notifications arriving while logged in ([#6814](https://github.com/MorpheApp/morphe-patches/issues/6814)) ([56d8b94](https://github.com/MorpheApp/morphe-patches/commit/56d8b94d27cb9aae88821d6ec4937af8d601b4ea))
* **YouTube - Downloads:** Do not save visionOS streams ([373d61e](https://github.com/MorpheApp/morphe-patches/commit/373d61e84b851b18dd4123dbb74193e679146641))
* **YouTube - Downloads:** Include 4K/1440p formats in playlist Download button offlineability ([#6563](https://github.com/MorpheApp/morphe-patches/issues/6563)) ([#6635](https://github.com/MorpheApp/morphe-patches/issues/6635)) ([28d332b](https://github.com/MorpheApp/morphe-patches/commit/28d332b9caf1238508548baa9aa82a6eba895840))
* **YouTube - Downloads:** Offer the 4K playlist qualities with "Ask each time" quality ([#6563](https://github.com/MorpheApp/morphe-patches/issues/6563)) ([1ac8aa9](https://github.com/MorpheApp/morphe-patches/commit/1ac8aa9e81ffbd0da1730780aef3a692a39c5ae2))
* **YouTube - Downloads:** Unlock playlist qualities when the save call is an interface method ([#6563](https://github.com/MorpheApp/morphe-patches/issues/6563)) ([3ca57fd](https://github.com/MorpheApp/morphe-patches/commit/3ca57fd154ae2a16a0b28455b0f6e120e4362ed7))
* **YouTube - Feed badges:** Do less work while scrolling the feed ([#6836](https://github.com/MorpheApp/morphe-patches/issues/6836)) ([2e87e90](https://github.com/MorpheApp/morphe-patches/commit/2e87e9050a938d5411e7884f287a141c75845112))
* **YouTube - Feed card layout:** Collaboration videos have no avatar and live avatars have no live ring in the classic layout ([38bbddf](https://github.com/MorpheApp/morphe-patches/commit/38bbddf09a6a19a000227030a17fc863174a2c9a))
* **YouTube - Feed card layout:** Feed cards that YouTube sends blend into the page with the interface ambient colors and the light theme ([18d2f15](https://github.com/MorpheApp/morphe-patches/commit/18d2f1525690afe7b14827d172a2403b58691af6))
* **YouTube - Feed video actions:** Keep the thumbnail buttons of the card that plays in the feed ([#6576](https://github.com/MorpheApp/morphe-patches/issues/6576)) ([67f37f1](https://github.com/MorpheApp/morphe-patches/commit/67f37f17ee49548dbe6f5ffef85ab4896b1e8ceb))
* **YouTube - Feed view count / Return YouTube Dislike:** Badges draw the card again whenever it is laid out ([4871927](https://github.com/MorpheApp/morphe-patches/commit/4871927ef5e8e3a2210514c2a8f7e3eaf1883a1a))
* **YouTube - Feed view count:** Duration badge covers the text of a long view count on small thumbnails ([08198a9](https://github.com/MorpheApp/morphe-patches/commit/08198a92dad9e51cdc07652e3cbe2b7584761247))
* **YouTube - Fix page padding:** Restore cold-start feed offset and Search exit animation ([#6739](https://github.com/MorpheApp/morphe-patches/issues/6739)) ([f124305](https://github.com/MorpheApp/morphe-patches/commit/f124305f9ba5e4cc0a66ef316655b8eb4618c507))
* **YouTube - Fix page padding:** The row of subscribed channels shows on another tab after visiting Subscriptions ([#6556](https://github.com/MorpheApp/morphe-patches/issues/6556)) ([7b1296d](https://github.com/MorpheApp/morphe-patches/commit/7b1296d840086f7287a99f3eb86de0ec1fcf1f0f))
* **YouTube - Force animations:** Icons of a closing floating menu turn into white squares ([bfe64a2](https://github.com/MorpheApp/morphe-patches/commit/bfe64a22ac23a3ee46f0bb1897e27fe34a022200))
* **YouTube - Force original audio:** 60 fps videos stutter after returning from faster playback to 1x ([#6512](https://github.com/MorpheApp/morphe-patches/issues/6512)) ([cfa966c](https://github.com/MorpheApp/morphe-patches/commit/cfa966c0daa45f5e64f06c09856f98c081c05ec6))
* **YouTube - Force RenderNext:** App crashes when the notifications show a like notification ([a5feb5d](https://github.com/MorpheApp/morphe-patches/commit/a5feb5d1a0c14c3c1a5be31d4811737cfae3b9b8))
* **YouTube - Force RenderNext:** Apply the RenderNext fixes also if YouTube uses RenderNext without forcing it ([73dfde7](https://github.com/MorpheApp/morphe-patches/commit/73dfde7d2fa875306e2903aa7e7fc520ded1b34b))
* **YouTube - Force RenderNext:** Drag to reorder Watch later videos ([#6732](https://github.com/MorpheApp/morphe-patches/issues/6732)) ([6dd473a](https://github.com/MorpheApp/morphe-patches/commit/6dd473af2bf739669e9cb39dd3659da5eea6876d))
* **YouTube - Force RenderNext:** Draw playlist rows with Litho only if a drag handle option of "Playlist improvements" is on ([#6848](https://github.com/MorpheApp/morphe-patches/issues/6848)) ([bb12bef](https://github.com/MorpheApp/morphe-patches/commit/bb12befd73634d7990df0c6b3bee4b08a6d71b09))
* **YouTube - Force RenderNext:** Player flyout, thumbnail badges and titles replacement was not working ([08f126b](https://github.com/MorpheApp/morphe-patches/commit/08f126b428729197597d1caa23790ebecf79696a))
* **YouTube - Force RenderNext:** RenderNext flags of the Shorts overlay were always turned off ([6a45770](https://github.com/MorpheApp/morphe-patches/commit/6a457705929f452e0d3bf632cffe48f73e15c5fd))
* **YouTube - Force RenderNext:** Require YouTube 21.51 or newer ([5302e5a](https://github.com/MorpheApp/morphe-patches/commit/5302e5a257fce58b2e6c1c2a82ae219a788d05a3))
* **YouTube - Force RenderNext:** Return YouTube Dislike was not showing the dislikes of the player, the glass duration badge did not move with a swiped video, the preview comment was not hidden, and the description had a dark band above 'Show more' ([9373ccb](https://github.com/MorpheApp/morphe-patches/commit/9373ccb252d5049d901abf918e698b05e7020fd2))
* **YouTube - Force RenderNext:** Show and hide comment replies ([#6795](https://github.com/MorpheApp/morphe-patches/issues/6795)) ([179a5a2](https://github.com/MorpheApp/morphe-patches/commit/179a5a2b4a32bbf4e9ed419c3c9fc35d5870bdca))
* **YouTube - Force RenderNext:** View count and like count badges are not shown on playlists and channel video lists ([f9f878c](https://github.com/MorpheApp/morphe-patches/commit/f9f878c524fb96f7ed4877c9d43899dad8938460))
* **YouTube - Fullscreen playlist panel:** Playlists do not open on tablets ([#6748](https://github.com/MorpheApp/morphe-patches/issues/6748)) ([ddaeed4](https://github.com/MorpheApp/morphe-patches/commit/ddaeed4cf8ceb38ffed20285c220434734393569))
* **YouTube - Fullscreen video scale:** App crashes at launch with "Captions in picture-in-picture" on ([62677b0](https://github.com/MorpheApp/morphe-patches/commit/62677b03da96d6e795e81d8988bef29f56428e58))
* **YouTube - Ghost mode:** Like and Save Shorts of older app versions instead of signing in ([421abee](https://github.com/MorpheApp/morphe-patches/commit/421abee21b6d20207f9d05d3041a47f6d55c1f1e))
* **YouTube - Ghost mode:** Like and Save Shorts on older layouts with the shorts action bar template ([#6350](https://github.com/MorpheApp/morphe-patches/issues/6350)) ([45d9a1a](https://github.com/MorpheApp/morphe-patches/commit/45d9a1a87ac8bf56f3ebb1ab1347729b0e2efe32))
* **YouTube - Ghost mode:** Like Shorts with the Like and Dislike buttons in one item instead of signing in ([22695ac](https://github.com/MorpheApp/morphe-patches/commit/22695acd30c1623979f5ed03507c4f110e4bf29e)), closes [#6350](https://github.com/MorpheApp/morphe-patches/issues/6350)
* **YouTube - Ghost mode:** Restore Save to playlist on watch pages and menus ([#6763](https://github.com/MorpheApp/morphe-patches/issues/6763)) ([a91e257](https://github.com/MorpheApp/morphe-patches/commit/a91e2579cda40975bea9c7a2b655cc3dd184a577))
* **YouTube - Ghost mode:** Restore Shorts buttons when the overlay has no visibility key ([#6605](https://github.com/MorpheApp/morphe-patches/issues/6605)) ([229f81e](https://github.com/MorpheApp/morphe-patches/commit/229f81eb3d92356655d929b2ae8822e49a7c2655))
* **YouTube - Ghost mode:** Shorten toasts and drop long dashes ([7a704fc](https://github.com/MorpheApp/morphe-patches/commit/7a704fc377b33c2ae350e3173b2586cf37dba0e8))
* **YouTube - Ghost mode:** Start videos at the default playback speed ([c1f244e](https://github.com/MorpheApp/morphe-patches/commit/c1f244e7c1d266388d6ea0f0dcdf260b5494f237))
* **YouTube - Ghost mode:** Stop anonymized requests from turning Autoplay on ([#6406](https://github.com/MorpheApp/morphe-patches/issues/6406)) ([b21d5b3](https://github.com/MorpheApp/morphe-patches/commit/b21d5b38f4d56f794ae3fb50f162b48389ae65c9))
* **YouTube - Ghost mode:** Toolbar toggle keeps the white icon color of Shorts ([#6576](https://github.com/MorpheApp/morphe-patches/issues/6576)) ([c926f09](https://github.com/MorpheApp/morphe-patches/commit/c926f0924ed19145d16a9a1b25cc6a89dbf025e7))
* **YouTube - Glass menus:** Account switcher of the You tab is not drawn as glass in the dark theme ([67b537d](https://github.com/MorpheApp/morphe-patches/commit/67b537d4ff23f9b2f7a14ff068ff1065829720f8))
* **YouTube - Glass menus:** Dialogs drawn as glass are wider than without the glass, as their window loses the margins of its background ([441de8b](https://github.com/MorpheApp/morphe-patches/commit/441de8b6d11072e53b7de8232eaf9931bd473ff3))
* **YouTube - Glass player control buttons:** Blur the video behind the buttons on Android 12 and 13, and draw the SponsorBlock skip buttons as glass ([b776930](https://github.com/MorpheApp/morphe-patches/commit/b776930f7eb38369b67806e7ca860181f7b48a2a))
* **YouTube - Glass thumbnail badges:** Badges drawn before their thumbnail is loaded keep the dark background ([458d3bc](https://github.com/MorpheApp/morphe-patches/commit/458d3bc584a71b379d577c375f966e4538b4c7ba))
* **YouTube - Glass thumbnail badges:** Badges with a long text on small thumbnails are not drawn as glass ([6178765](https://github.com/MorpheApp/morphe-patches/commit/61787657f57a56b9de62f63820e1887f597602ec))
* **YouTube - Glass thumbnail badges:** Cover the dark background of duration badges drawn by another view ([#6603](https://github.com/MorpheApp/morphe-patches/issues/6603)) ([afc5c39](https://github.com/MorpheApp/morphe-patches/commit/afc5c392f43425f356e5cb5d4e6ff5d9289261cc))
* **YouTube - Glass thumbnail badges:** RenderNext duration badge has extra space on its left ([160e455](https://github.com/MorpheApp/morphe-patches/commit/160e4556b0bfeeddffc5eeadd6752c7c77a948a4))
* **YouTube - Glass thumbnail badges:** Thumbnails are blurred again whenever a card is drawn again ([a391b1c](https://github.com/MorpheApp/morphe-patches/commit/a391b1ca94df0e60a1e6e3ba99669d731ffcb397))
* **YouTube - Hide ads / Keyword content filter:** Hide the Premium shelves, the Primetime movies and the keyword shelves and posts with RenderNext ([8ee6116](https://github.com/MorpheApp/morphe-patches/commit/8ee611614e463273fac9b0987d52deff06aeae03))
* **YouTube - Hide layout components:** "Hide view count" does not hide the view counts of the watch history and the playlist panel of the player ([#6833](https://github.com/MorpheApp/morphe-patches/issues/6833)) ([#6845](https://github.com/MorpheApp/morphe-patches/issues/6845)) ([5a4baa3](https://github.com/MorpheApp/morphe-patches/commit/5a4baa37786c0d31f3132b8be04786bcf52857ba))
* **YouTube - Hide layout components:** Chapters card and products label are not hidden in search with RenderNext ([#6438](https://github.com/MorpheApp/morphe-patches/issues/6438)) ([e7af531](https://github.com/MorpheApp/morphe-patches/commit/e7af531179879010419d1b08db99699574c627cb))
* **YouTube - Hide layout components:** Comment buttons are not hidden with RenderNext ([#6482](https://github.com/MorpheApp/morphe-patches/issues/6482)) ([73b2d0e](https://github.com/MorpheApp/morphe-patches/commit/73b2d0ef0107be9f7c9d3eca45dc9471fdda134a))
* **YouTube - Hide layout components:** Community posts are not hidden in the feed with RenderNext ([#6421](https://github.com/MorpheApp/morphe-patches/issues/6421)) ([4bc3d94](https://github.com/MorpheApp/morphe-patches/commit/4bc3d9439b88bf7319a9d344dc3d52b2319a61a3))
* **YouTube - Hide layout components:** Disable menu filters that found no items yet ([9e53718](https://github.com/MorpheApp/morphe-patches/commit/9e53718c5425e4f83c4a77205aeb19ed1cde0ba0))
* **YouTube - Hide layout components:** Filter videos of horizontal shelves by views with RenderNext ([#6579](https://github.com/MorpheApp/morphe-patches/issues/6579)) ([78775a3](https://github.com/MorpheApp/morphe-patches/commit/78775a31b4d170575b30fc97c17450ac4be4442c))
* **YouTube - Hide layout components:** Hide buttons of search channel card with RenderNext ([#6695](https://github.com/MorpheApp/morphe-patches/issues/6695)) ([b026e77](https://github.com/MorpheApp/morphe-patches/commit/b026e77dd687612c8bc93d3d0e3c35ed63518e8e))
* **YouTube - Hide layout components:** Info cards section parts are not hidden in the description with RenderNext ([#6465](https://github.com/MorpheApp/morphe-patches/issues/6465)) ([c245f64](https://github.com/MorpheApp/morphe-patches/commit/c245f645ebad5ebe650c469363e1cd68c88ea650))
* **YouTube - Hide layout components:** Mixes are not hidden in search with RenderNext ([#6503](https://github.com/MorpheApp/morphe-patches/issues/6503)) ([a953c3c](https://github.com/MorpheApp/morphe-patches/commit/a953c3c3a0a056f50dee386c51f6f90aa7c45244))
* **YouTube - Hide layout components:** Movies page is empty with "Hide movies section" ([#6472](https://github.com/MorpheApp/morphe-patches/issues/6472)) ([d7d8f53](https://github.com/MorpheApp/morphe-patches/commit/d7d8f53c3379b5f621bc5ce1648a0486b777fc85))
* **YouTube - Hide layout components:** Post dislike button and comments preview are not hidden with RenderNext ([#6494](https://github.com/MorpheApp/morphe-patches/issues/6494)) ([cc32abf](https://github.com/MorpheApp/morphe-patches/commit/cc32abf35f1e299bb93d3a428d9ea90e12ee41fc))
* **YouTube - Hide layout components:** Preview comment and comment cards are not hidden with RenderNext ([#6492](https://github.com/MorpheApp/morphe-patches/issues/6492)) ([982e8f5](https://github.com/MorpheApp/morphe-patches/commit/982e8f5fbf076856ba8cc1690021ce1a65fb5be7))
* **YouTube - Hide layout components:** Primetime movies shelves and members-only feed cards are not hidden in the Home feed ([1d10077](https://github.com/MorpheApp/morphe-patches/commit/1d10077364f8a83ba1ce8cda2194080ef8e53a87))
* **YouTube - Hide layout components:** Sanitize watch page video subtitle with RenderNext ([#6622](https://github.com/MorpheApp/morphe-patches/issues/6622)) ([ec77e58](https://github.com/MorpheApp/morphe-patches/commit/ec77e58d828a7b340385aeee28d3ebede6dc2430))
* **YouTube - Hide layout components:** Scrolling the comments stutters, as the buffer of every comment is searched for the buttons of the comment composer ([78851ae](https://github.com/MorpheApp/morphe-patches/commit/78851ae0fe3c394244570e7e3104e8bd656023a5))
* **YouTube - Hide layout components:** Shorts hidden by views leave empty cells with RenderNext ([#6527](https://github.com/MorpheApp/morphe-patches/issues/6527)) ([36917ab](https://github.com/MorpheApp/morphe-patches/commit/36917abd5a7acb1cefbc798ff82de000f2f7fbbb))
* **YouTube - Hide player flyout menu components:** "Hide On-the-go menu" does not hide the item of accounts with Premium ([#6839](https://github.com/MorpheApp/morphe-patches/issues/6839)) ([#6846](https://github.com/MorpheApp/morphe-patches/issues/6846)) ([eca1c8f](https://github.com/MorpheApp/morphe-patches/commit/eca1c8f08d058618bf1d2211389303effe8660e3))
* **YouTube - Hide Shorts components:** 'Hide in home feed' hides the Shorts of the Home tab of channels ([46e5f1b](https://github.com/MorpheApp/morphe-patches/commit/46e5f1b32b60cd105f369eb204ce31b01e0f0378))
* **YouTube - Hide Shorts components:** Mouse wheel scrolls Shorts when "Disable vertical swiping" is on ([#6452](https://github.com/MorpheApp/morphe-patches/issues/6452)) ([1eb3012](https://github.com/MorpheApp/morphe-patches/commit/1eb3012a4e8a0449726ff9f3d89ddedf2168fcb3))
* **YouTube - Hide Shorts components:** Prevent OutOfMemoryError when filtering Shorts ([#6782](https://github.com/MorpheApp/morphe-patches/issues/6782)) ([9d061bb](https://github.com/MorpheApp/morphe-patches/commit/9d061bbfa66ce5304f94a4332d3a0126551db8cb))
* **YouTube - Hide status bar:** Fullscreen top bar keeps the insets of portrait on 20.51 - 21.48 ([d9f5fff](https://github.com/MorpheApp/morphe-patches/commit/d9f5fffc0e16c611e4a8f7fdcff1c3429f55a3b5))
* **YouTube - Hide status bar:** The top bar of the fullscreen player is laid out below an empty bar ([998df43](https://github.com/MorpheApp/morphe-patches/commit/998df43cd1491fa31b99fa19edc474b89960de32))
* **YouTube - Hide status bar:** The top bar of the fullscreen player is laid out below an empty bar on some devices ([2e933fc](https://github.com/MorpheApp/morphe-patches/commit/2e933fcc923d3e1c9484966afef5b3db6261c63a))
* **YouTube - Hide video action buttons:** Hidden buttons leave gaps on tablets and an empty row in the classic layout ([168ab3e](https://github.com/MorpheApp/morphe-patches/commit/168ab3e589f0177e04efe47f03add6eec461111c))
* **YouTube - Hide video action buttons:** Like button is not hidden with RenderNext when every button is hidden ([#6467](https://github.com/MorpheApp/morphe-patches/issues/6467)) ([a3fedf4](https://github.com/MorpheApp/morphe-patches/commit/a3fedf4ee1d8e5460d5a7d6ce05043a4ea02865d))
* **YouTube - Hold gesture:** Keep speed lock badge on the player ([#6455](https://github.com/MorpheApp/morphe-patches/issues/6455)) ([22663fc](https://github.com/MorpheApp/morphe-patches/commit/22663fc54ddceda57b3427675ff4d797355d9ad0))
* **YouTube - Interface ambient colors:** "All subscriptions" page does not glow ([58d5390](https://github.com/MorpheApp/morphe-patches/commit/58d5390576d56e87cf90a3f9ad4b911b290094e9))
* **YouTube - Interface ambient colors:** Fill the playlist rows over their swipe background with the color of the glow ([7ceff99](https://github.com/MorpheApp/morphe-patches/commit/7ceff99889c0baee99b0a37595710cc5bd7f9eaf))
* **YouTube - Interface ambient colors:** Hide the blurred image of a playlist header that ends above the header bottom ([0b39fb0](https://github.com/MorpheApp/morphe-patches/commit/0b39fb0c465bdbdcbaf4a4a67b41641db03f9808))
* **YouTube - Interface ambient colors:** Keep the playlist rows over their swipe background opaque ([fe2458a](https://github.com/MorpheApp/morphe-patches/commit/fe2458a1b9d15ffd7c87dfd7deb9a07cd36f9946))
* **YouTube - Interface ambient colors:** Let the glow through the history rows and glow on the downloads, playlists and comments opened from a notification ([b9045c3](https://github.com/MorpheApp/morphe-patches/commit/b9045c3a7830ceedd60cf0c850f06ff239fa963e))
* **YouTube - Interface ambient colors:** Show the feed cards with the light theme ([ae140fd](https://github.com/MorpheApp/morphe-patches/commit/ae140fd6c22c39801565246f8cb8f99286c4713a))
* **YouTube - Interface ambient colors:** Show the glow behind black bars of channel pages with a dark theme color ([#6210](https://github.com/MorpheApp/morphe-patches/issues/6210)) ([02d2420](https://github.com/MorpheApp/morphe-patches/commit/02d242057a978d4564bf9a798d3cfbe3246defcc))
* **YouTube - Interface ambient colors:** The messages page glows with the colors of the feed ([6b2513a](https://github.com/MorpheApp/morphe-patches/commit/6b2513a8ea3e4ffa56a2056d4f47419cf24a0e2b))
* **YouTube - Interface ambient colors:** The status bar is transparent while a channel slides in ([2b09d0e](https://github.com/MorpheApp/morphe-patches/commit/2b09d0ec6b116a42d8e8c83a551d6517cf7dd6ff))
* **YouTube - Interface ambient colors:** The status bar is transparent while a playlist slides in ([c6860da](https://github.com/MorpheApp/morphe-patches/commit/c6860daa568c8e0ad684b1aee5bba97f2aed0561))
* **YouTube - Keyword content filter:** Shorts drawn by RenderNext are not hidden in search ([#6506](https://github.com/MorpheApp/morphe-patches/issues/6506)) ([5a8075d](https://github.com/MorpheApp/morphe-patches/commit/5a8075d40b1213ac2f0775ec842a346af1623757))
* **YouTube - Minimal miniplayer:** Place the restored bar against the current navigation bar ([#6544](https://github.com/MorpheApp/morphe-patches/issues/6544)) ([ce7c32c](https://github.com/MorpheApp/morphe-patches/commit/ce7c32c29ab07fdf315049e10bf01ba748ac38cc))
* **YouTube - Miniplayer:** Buttons of the glass minimal miniplayer type 2 are not drawn as glass ([452961c](https://github.com/MorpheApp/morphe-patches/commit/452961c0f0a4124ba7cb2c90c9114d9c4d2902da))
* **YouTube - Morphe snackbar:** Snackbar can be shown at the height of the closed keyboard ([c325c50](https://github.com/MorpheApp/morphe-patches/commit/c325c50eb322e83689177707b0ef04335fa5e690))
* **YouTube - Navigation bar:** Account switcher shortcut opens the account switcher of a signed in account instead of the incognito sheet in incognito mode ([284acbc](https://github.com/MorpheApp/morphe-patches/commit/284acbce3ead0287bd22c933c5a62ffebd33beb6))
* **YouTube - Navigation bar:** Back arrow of the search does nothing when the search is opened from the navigation bar with the toolbar search button hidden ([c9c5b5d](https://github.com/MorpheApp/morphe-patches/commit/c9c5b5d343c4632655238747367e398b1ee792fb))
* **YouTube - Navigation bar:** Blur of the glass navigation bar does not follow the page on Android 12 and 13 ([9dc3c84](https://github.com/MorpheApp/morphe-patches/commit/9dc3c84166faf2d4c32da1a3a8a1a661b105252c))
* **YouTube - Navigation bar:** Improve selected button icons ([15093ed](https://github.com/MorpheApp/morphe-patches/commit/15093ed5355bab0f3ddc73fe2f64e83358a0e5c5))
* **YouTube - Navigation bar:** Record the blur of the glass navigation bar again without hiding its background ([af233ae](https://github.com/MorpheApp/morphe-patches/commit/af233aefa0a300d281818c98cc2713b2198aeca1))
* **YouTube - Open channel of live avatar:** The live ring opens the live video with RenderNext ([215521e](https://github.com/MorpheApp/morphe-patches/commit/215521e17f5afbfefcced9642e2e50706bab4b17))
* **YouTube - Playback speed:** Old playback speed menu cannot be dragged down to close it ([a0bac0e](https://github.com/MorpheApp/morphe-patches/commit/a0bac0e262c0c447156a5cb5045e6f5142fc367e))
* **YouTube - Playback speed:** Player settings menu does not show the playback speed when it is not one of the custom playback speeds ([c55c7a2](https://github.com/MorpheApp/morphe-patches/commit/c55c7a269a0fa3bafb8b17a81ecc8cf1c4c1360f))
* **YouTube - Playlist search:** The search button follows the color of the other action bar icons ([e6b1152](https://github.com/MorpheApp/morphe-patches/commit/e6b11521c96fcd8bbe7347b67d736082c891db93))
* **YouTube - Restore old video action bar:** Buttons of the layout with two rows do not start below the avatar ([2747841](https://github.com/MorpheApp/morphe-patches/commit/27478416c73af3f90e3f63ec229f56f6c0737efb))
* **YouTube - Restore original titles:** Fit card height to the shown title with RenderNext ([#6545](https://github.com/MorpheApp/morphe-patches/issues/6545)) ([f8e5f49](https://github.com/MorpheApp/morphe-patches/commit/f8e5f499572a7eccb9ccd71d65d3eaf8f0daac8d))
* **YouTube - Restore original titles:** Shorts shelf titles stay on the loading placeholder on 21.49+ ([2da1539](https://github.com/MorpheApp/morphe-patches/commit/2da15394b8019f0d9c6b5d9a5cd032aec2f89e2e))
* **YouTube - Restore original titles:** Show the loading title on RenderNext cards ([b5109db](https://github.com/MorpheApp/morphe-patches/commit/b5109db5a242757ec850372f050493eee401911a))
* **YouTube - Restore original titles:** The description shows another title than the watch page if the title is not verified yet ([04b2538](https://github.com/MorpheApp/morphe-patches/commit/04b25380ef67a65b9d4ffdd81cf03696d25127af))
* **YouTube - Restore original titles:** Title placeholder of a RenderNext card laid out before it is shown can stay instead of the title ([1852c80](https://github.com/MorpheApp/morphe-patches/commit/1852c80e7e1efa2f1574fe8d5086eb65779b3743))
* **YouTube - Return YouTube Dislike:** Dislikes are too near to the end of the button with RenderNext and classic player layout ([3875d0b](https://github.com/MorpheApp/morphe-patches/commit/3875d0b5caffd9dbae6e7a39e6a677854ab65b48))
* **YouTube - Return YouTube Dislike:** Show the dislikes after the dislike icon with RenderNext and classic player layout ([#6841](https://github.com/MorpheApp/morphe-patches/issues/6841)) ([0bc8beb](https://github.com/MorpheApp/morphe-patches/commit/0bc8bebe5c585c6398a4e023ed945f44cff29217))
* **YouTube - Seekbar:** Support RenderNext side, inline, and rounded thumbnails when scrubbing ([#6470](https://github.com/MorpheApp/morphe-patches/issues/6470)) ([39edb37](https://github.com/MorpheApp/morphe-patches/commit/39edb3757ec1839bccf69de30b6e474ef8d72a8a))
* **YouTube - Shorts action buttons:** Turn off the view count by default ([bb0d2dd](https://github.com/MorpheApp/morphe-patches/commit/bb0d2dd483307c0a789e1f4da26d18b19f3f55e6))
* **YouTube - Smooth seekbar:** Seekbar is not smooth after a cold start until the controls are shown ([bcdc75f](https://github.com/MorpheApp/morphe-patches/commit/bcdc75f70e4a7f107278caa928f05422ce3e2c97))
* **YouTube - SponsorBlock:** Skip buttons are in the middle of the player of a 4:3 video ([6402f02](https://github.com/MorpheApp/morphe-patches/commit/6402f0268ea626e2976ec9b1c778ff77a0d5face))
* **YouTube - SponsorBlock:** Skip buttons are not aligned with the timestamp in fullscreen ([ea95f59](https://github.com/MorpheApp/morphe-patches/commit/ea95f59a4ae5efd21fac5d853de43d59f4079895))
* **YouTube - Spoof video stream:** Retry visible stale website session page ([#6740](https://github.com/MorpheApp/morphe-patches/issues/6740)) ([19d5fde](https://github.com/MorpheApp/morphe-patches/commit/19d5fde79cd3b45bf41c4f7a3a339e9cbb0c3bb3))
* **YouTube - Spoof video streams:** Preserve playbackStartConfig from app player config ([#6510](https://github.com/MorpheApp/morphe-patches/issues/6510)) ([8a71666](https://github.com/MorpheApp/morphe-patches/commit/8a71666b15e1490513810e20edf497cac86c2c3a))
* **YouTube - Spoof video streams:** Web clients fall back to another client for the next video with the screen off ([d4a4002](https://github.com/MorpheApp/morphe-patches/commit/d4a400201263bf49f0a002c369695ac4200d59a8))
* **YouTube - Spoof video streams:** Web clients fall back to another client for the next video with the screen off when the hidden page is given up ([f925235](https://github.com/MorpheApp/morphe-patches/commit/f925235a8568cecf5f2236a5e31b1ebc6f020445))
* **YouTube - Theme:** Replace transparent tabs bar fallback with theme background color ([#6587](https://github.com/MorpheApp/morphe-patches/issues/6587)) ([633c99a](https://github.com/MorpheApp/morphe-patches/commit/633c99ae1944af415f9a1d1d205bbb716b5354eb))
* **YouTube - Voice over translation:** Prevent late Edge speech from starting while paused ([#6517](https://github.com/MorpheApp/morphe-patches/issues/6517)) ([0d712c4](https://github.com/MorpheApp/morphe-patches/commit/0d712c490bcf99507d7c28600854b424520cac56))
* **YouTube / YouTube Music - Change header:** Use one custom header size that matches the built in logo ([6ccfa43](https://github.com/MorpheApp/morphe-patches/commit/6ccfa434c75b7d1ebcd5d53a1203927845c5e935))
* **YouTube / YouTube Music - Glass menus:** Fill the panel behind injected menu items with glass ([#6416](https://github.com/MorpheApp/morphe-patches/issues/6416)) ([dc475bf](https://github.com/MorpheApp/morphe-patches/commit/dc475bfe5ad35bdccb09678485a7fef5fda63dae))
* **YouTube / YouTube Music - Glass menus:** Menus are transparent without blur on Samsung devices in the power saving mode ([990d317](https://github.com/MorpheApp/morphe-patches/commit/990d3178291e47608208cc87fc94cc4e266e1e46))
* **YouTube / YouTube Music - Glass menus:** Menus that grow after they are shown, such as the menu of the player with items of Morphe, are blurred only in part on Samsung devices ([c760a88](https://github.com/MorpheApp/morphe-patches/commit/c760a88a2a5ae825c18db543a63311b6fbbf6db9))
* **YouTube / YouTube Music - Glass menus:** Restore blur when the window regains focus after resume ([#5958](https://github.com/MorpheApp/morphe-patches/issues/5958)) ([048e90c](https://github.com/MorpheApp/morphe-patches/commit/048e90c78cc40d68e3732f0646eccb5c6a68607b))
* **YouTube / YouTube Music - Glass menus:** Sheets dragged on Samsung devices lose their blur ([6415755](https://github.com/MorpheApp/morphe-patches/commit/64157550660a818dc801eba16fbbac8ef9fc239a))
* **YouTube / YouTube Music - Glass navigation bar:** Keep Settings in the bar without clipping the buttons ([#6549](https://github.com/MorpheApp/morphe-patches/issues/6549)) ([a740a66](https://github.com/MorpheApp/morphe-patches/commit/a740a6684090b06be57ac4063525114e3f4b3f44))
* **YouTube / YouTube Music - Skip silence:** Videos and livestreams without sound play in a few seconds ([25e984e](https://github.com/MorpheApp/morphe-patches/commit/25e984ed56ba1aba3a37a04271bc1ba95d038a26))
* **YouTube / YouTube Music - Video effects:** Effects make HDR videos too saturated ([2bd4774](https://github.com/MorpheApp/morphe-patches/commit/2bd4774575fe5ff19c3e637ce6a4d0b29fc92175))
* **YouTube / YT Music - Discord Rich Presence:** Log in to Discord in a WebView with root mounted installs ([#6442](https://github.com/MorpheApp/morphe-patches/issues/6442)) ([4409e34](https://github.com/MorpheApp/morphe-patches/commit/4409e3411a14d1a176195bbea4a9f1985cb65edc))
* **YouTube Music - Android Auto:** Improve Home loading, startup and search ([#6390](https://github.com/MorpheApp/morphe-patches/issues/6390)) ([7957a67](https://github.com/MorpheApp/morphe-patches/commit/7957a6717e223baee670b79512a565f6ef582958))
* **YouTube Music - Android Auto:** Premium screen on player after Bluetooth connection ([#6801](https://github.com/MorpheApp/morphe-patches/issues/6801)) ([404931f](https://github.com/MorpheApp/morphe-patches/commit/404931f10a9133697c093946e2a285fe2e1c0749))
* **YouTube Music - Animated artwork:** Hide double tap overlay over Canvas ([#6652](https://github.com/MorpheApp/morphe-patches/issues/6652)) ([0e850bf](https://github.com/MorpheApp/morphe-patches/commit/0e850bf65d791762117bfc9c2ee6d093532c3a99))
* **YouTube Music - Animated artwork:** Keep playing while the music is paused ([#6653](https://github.com/MorpheApp/morphe-patches/issues/6653)) ([fd434f2](https://github.com/MorpheApp/morphe-patches/commit/fd434f2e5d7f73ee2188cf06ddc9957a499ec6f0))
* **YouTube Music - Animated artwork:** Keep video colors in the light theme ([bd6da92](https://github.com/MorpheApp/morphe-patches/commit/bd6da9282eb009ffc0fabd700ec797430884154e))
* **YouTube Music - Animated artwork:** Like and dislike share one glass capsule ([806bfad](https://github.com/MorpheApp/morphe-patches/commit/806bfade613cea48c2dd1adf1372e73a9fc3eade))
* **YouTube Music - Animated artwork:** Re-find the player views after returning from the background ([#6387](https://github.com/MorpheApp/morphe-patches/issues/6387)) ([#6645](https://github.com/MorpheApp/morphe-patches/issues/6645)) ([4ec31d0](https://github.com/MorpheApp/morphe-patches/commit/4ec31d030da515f87a475822d1d63f62e2a15ea5))
* **YouTube Music - Apple Music player:** Show the thumbnail properly after reopening the player & Animated artwork ([#6522](https://github.com/MorpheApp/morphe-patches/issues/6522)) ([59d0758](https://github.com/MorpheApp/morphe-patches/commit/59d07588c5125e4a0db958d88143d12cb24eeed9))
* **YouTube Music - Casting:** Keep phone tracks slightly unmuted while casting ([#5611](https://github.com/MorpheApp/morphe-patches/issues/5611)) ([#6607](https://github.com/MorpheApp/morphe-patches/issues/6607)) ([7c21ab1](https://github.com/MorpheApp/morphe-patches/commit/7c21ab1a23a93ebbbac7841c2280938c69406b09))
* **YouTube Music - Crossfade:** Fix track change failing on 9.51 ([8fc4464](https://github.com/MorpheApp/morphe-patches/commit/8fc44643ac27c9278542c3c80a0737549c7bffe8))
* **YouTube Music - Custom branding:** Replace the new header logo too ([#6634](https://github.com/MorpheApp/morphe-patches/issues/6634)) ([2a99033](https://github.com/MorpheApp/morphe-patches/commit/2a9903365c47a3ccbd4d80fc55f14f84c7a132e4))
* **YouTube Music - Hide ads:** Hide the Smart Downloads promo banner in Your downloads ([#6526](https://github.com/MorpheApp/morphe-patches/issues/6526)) ([#6629](https://github.com/MorpheApp/morphe-patches/issues/6629)) ([c5219bf](https://github.com/MorpheApp/morphe-patches/commit/c5219bf56fdbc62bae9b10c0b95c826d707414dc))
* **YouTube Music - Lyrics:** Keep synced words when a section label carries its own timings ([#6425](https://github.com/MorpheApp/morphe-patches/issues/6425)) ([3681355](https://github.com/MorpheApp/morphe-patches/commit/36813552987ac82643bacc9f16992b52d5aa6f2f))
* **YouTube Music - Manual song replacement:** Prevent crash when opening Liked Music ([#6771](https://github.com/MorpheApp/morphe-patches/issues/6771)) ([fb1af9a](https://github.com/MorpheApp/morphe-patches/commit/fb1af9ab783f70d6804715a93e1f697d942d4335))
* **YouTube Music - Navigation bar:** Honor width setting when merged with the miniplayer ([#5958](https://github.com/MorpheApp/morphe-patches/issues/5958)) ([#6647](https://github.com/MorpheApp/morphe-patches/issues/6647)) ([18b73bf](https://github.com/MorpheApp/morphe-patches/commit/18b73bfc0843f6cc27fb84abb441065c2458bac2))
* **YouTube Music - Player view count:** Keep the count in place and show it in right to left layouts ([#6733](https://github.com/MorpheApp/morphe-patches/issues/6733)) ([af8f937](https://github.com/MorpheApp/morphe-patches/commit/af8f937b5c1b3596ef5587dc49d33445e808290a))
* **YouTube Music - Save start time:** Add colons while typing the time ([7285fc6](https://github.com/MorpheApp/morphe-patches/commit/7285fc69165b0a91a8490ec7cf04595008f059f9))
* **YouTube Music - Third-party lyrics:** Fix glyph squishing, romaji spacing, and HTML entities ([#6593](https://github.com/MorpheApp/morphe-patches/issues/6593)) ([22976cf](https://github.com/MorpheApp/morphe-patches/commit/22976cf774366b962eb82094c3bccf5fb0e7c2b2))
* **YouTube Music - Third-party lyrics:** Show the live lyrics strip when the player page is shown again ([#6540](https://github.com/MorpheApp/morphe-patches/issues/6540)) ([dd06a99](https://github.com/MorpheApp/morphe-patches/commit/dd06a99f00999d85b9e9eeee629a66f6af33496f))
* **YouTube Music:** Add Sharp album art corners patch ([#6651](https://github.com/MorpheApp/morphe-patches/issues/6651)) ([637c0a3](https://github.com/MorpheApp/morphe-patches/commit/637c0a358c09bca150a6eb385ecb29e2522aa45b))
* **YouTube Music:** Respect merged nav bar spacing and restore glass menu blur after resume ([#5958](https://github.com/MorpheApp/morphe-patches/issues/5958)) ([#6616](https://github.com/MorpheApp/morphe-patches/issues/6616)) ([63f68af](https://github.com/MorpheApp/morphe-patches/commit/63f68af262a826f7bc5fb883dd12edbe3cd3c5f7))
* **YouTube Music:** Show local tracks in Discord Rich Presence ([#6644](https://github.com/MorpheApp/morphe-patches/issues/6644)) ([9070e07](https://github.com/MorpheApp/morphe-patches/commit/9070e078e8628dedd72d0c218cf2e7ccdb496445))
* **YouTube:** Android 8.0/9.0 dark mode does not work if the app is restarted before enabling dark mode ([c775780](https://github.com/MorpheApp/morphe-patches/commit/c7757802e84007b127f3d897b4c7a9a7d0f4f15a))
* **YouTube:** App freezes and can show an ANR when data loads on a slow connection, a file loads from a slow document provider or a video frame is copied on Android 12 and 13 ([138ad54](https://github.com/MorpheApp/morphe-patches/commit/138ad5412db205c2a7945dc672e230909e208e78))
* **YouTube:** First row of the subscriptions feed is under the filter bar on tablets ([0574a22](https://github.com/MorpheApp/morphe-patches/commit/0574a22a58c24c3fb257460e9cf50d477fee73f2))
* **YouTube:** Fix the playlist hook of Downloads ([#6563](https://github.com/MorpheApp/morphe-patches/issues/6563)), the startup animation state before 21.30, and the Glass menus blur recreated on first focus ([4e3dd7f](https://github.com/MorpheApp/morphe-patches/commit/4e3dd7fb810c9feb4c592a558bd2a7b97151ef6f))
* **YouTube:** Keep Downloads selected when opened from the navigation bar ([#6827](https://github.com/MorpheApp/morphe-patches/issues/6827)) ([d15ace9](https://github.com/MorpheApp/morphe-patches/commit/d15ace9208c6b703af240c4787bc6b71a7f6f3e6))
* **YouTube:** Keep feed badges on inline card after Shorts ([#6686](https://github.com/MorpheApp/morphe-patches/issues/6686)) ([d8283bb](https://github.com/MorpheApp/morphe-patches/commit/d8283bb60757f43a9b9465e6284c280facf83bf3))
* **YouTube:** Keep thumbnail badges and action bar icon color after Shorts ([#6576](https://github.com/MorpheApp/morphe-patches/issues/6576)) ([#6628](https://github.com/MorpheApp/morphe-patches/issues/6628)) ([23b0996](https://github.com/MorpheApp/morphe-patches/commit/23b09962336db1c26126de8636642de7e6e877b0))
* **YouTube:** Lists of pages and menus already closed stay in memory, the app stutters more and more and runs out of memory ([928db3f](https://github.com/MorpheApp/morphe-patches/commit/928db3f5c4759d38a760a87aa7ee85c4dd56f9b7))
* **YouTube:** Navigation bar buttons do not respond in a scaled floating window ([#6609](https://github.com/MorpheApp/morphe-patches/issues/6609)) ([d8fb907](https://github.com/MorpheApp/morphe-patches/commit/d8fb907cf792934e10caa30cdcf3459bd0195475))
* **YouTube:** Navigation bar shows the default buttons until the home feed loads on 21.31 - 21.35 ([02cb70f](https://github.com/MorpheApp/morphe-patches/commit/02cb70f9fc2d0c56b816b4a8d91853f7fabbe19e))
* **YouTube:** RenderNext support ([#6375](https://github.com/MorpheApp/morphe-patches/issues/6375)) ([23c1f0d](https://github.com/MorpheApp/morphe-patches/commit/23c1f0d31f22b632e98b0c6dd5a38f58ea697d2e))
* **YouTube:** Reset white toolbar settings icon after leaving Shorts ([#6576](https://github.com/MorpheApp/morphe-patches/issues/6576)) ([#6648](https://github.com/MorpheApp/morphe-patches/issues/6648)) ([debbc38](https://github.com/MorpheApp/morphe-patches/commit/debbc38288a0a232f95a420224fd464b1d8f7ea8))
* **YouTube:** Restore flyout buttons of classic cards drawn by RenderNext ([#6446](https://github.com/MorpheApp/morphe-patches/issues/6446)) ([093bdf8](https://github.com/MorpheApp/morphe-patches/commit/093bdf8c7e8024949b948d003229d4c72579f8b7))
* **YouTube:** Restore video flyout menu items across RenderNext layouts ([#6489](https://github.com/MorpheApp/morphe-patches/issues/6489)) ([af917c1](https://github.com/MorpheApp/morphe-patches/commit/af917c17a7bc96a8357b7a70bed47bdd80e3252e))
* **YouTube:** Show feed badges right after a refresh and on the Shorts of the search results ([82cc7cf](https://github.com/MorpheApp/morphe-patches/commit/82cc7cf2b6016a09244ddd84916b99a34cf36913))
* **YouTube:** Various RenderNext layout fixes ([#6427](https://github.com/MorpheApp/morphe-patches/issues/6427)) ([ad3875f](https://github.com/MorpheApp/morphe-patches/commit/ad3875fc7905bfe38326586c653451be37943bec))
* **YouTube:** Video of a feed played inline and opened in the watch player plays in the background without media notification and headset buttons ([#6573](https://github.com/MorpheApp/morphe-patches/issues/6573)) ([72e1b0a](https://github.com/MorpheApp/morphe-patches/commit/72e1b0a11310697e3e4a68f654d3e6b115cfbebe))
* **YouTube:** Video of a feed played inline keeps playing in the background without media notification and headset buttons ([e832e74](https://github.com/MorpheApp/morphe-patches/commit/e832e7439538fd4568e8eb819274554edc9adbf7)), closes [#6396](https://github.com/MorpheApp/morphe-patches/issues/6396)

### 🚀 Updated App Support

* **YouTube Music:** Add experimental support for `9.51.51` ([33220c4](https://github.com/MorpheApp/morphe-patches/commit/33220c42d841e94b80c54ee815b5ec1cec238fae))
* **YouTube:** Add experimental support for `21.50.522` ([0f92486](https://github.com/MorpheApp/morphe-patches/commit/0f92486e4966eea7edafa12a601681017d44c0d2))

## [3.0.209](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.209) (2026-12-22)

<!-- liquid-glass: V12.23.1 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Holding the selected tab no longer shows a second, smaller highlight inside the enlarged one, and the press glow is softer in the dark theme so the icon stays readable

## [3.0.206](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.206) (2026-12-22)

<!-- liquid-glass: V12.23 -->
<!-- upstream: v2.6.0 -->

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Dark theme bar matched to the iOS reference photos: evenly darkened clear glass that keeps the detail and colors of the content below, a flat light highlight on the selected tab instead of a separate lens, a softer edge without the thick black outline

## [3.0.204](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.204) (2026-12-22)

<!-- liquid-glass: V12.22.7 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Removed the temporary diagnostic log (no visual change)

## [3.0.202](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.202) (2026-12-22)

<!-- liquid-glass: V12.22.6 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** The selected tab no longer shows sharp, distorted pieces of the content below while it is held; it keeps a light blur like the rest of the bar

## [3.0.199](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.199) (2026-12-21)

<!-- liquid-glass: V12.22.5 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Temporary diagnostic log for the video-behind-the-bar blur (no visual change)

## [3.0.197](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.197) (2026-12-21)

<!-- liquid-glass: V12.22.4 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** A feed video playing behind the navigation bar no longer shows its still thumbnail inside the glass and the selected tab; the glass blurs more while a video is behind it

## [3.0.195](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.195) (2026-12-21)

<!-- liquid-glass: V12.22.3 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Removed the temporary diagnostic log (no navigation bar fallback problem was found)

## [3.0.193](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.193) (2026-12-21)

<!-- liquid-glass: V12.22.2 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Temporary diagnostic log to find why the navigation bar sometimes switches to showing only the app background

## [3.0.191](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.191) (2026-12-21)

<!-- liquid-glass: V12.22.1 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** The selected tab lens no longer shows sharp, oversaturated content that looked like a sticker over the bar; it is now blurred like the bar and only slightly lighter

## [3.0.189](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.189) (2026-12-21)

<!-- liquid-glass: V12.22 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Navigation bar now matches the iOS reference look: darkened clear glass that keeps the colours and shapes behind it (no grey haze), lighter blur, a brighter clear selected-tab lens and a stronger dark outline

## [3.0.187](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.187) (2026-12-21)

<!-- liquid-glass: V12.21.2 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Navigation bar grey is lighter again so content shows through, with a soft light sheen in the upper part so it reads as glass

## [3.0.185](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.185) (2026-12-21)

<!-- liquid-glass: V12.21.1 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Navigation bar glass is a darker, more neutral grey that no longer takes on the colour of the content behind it

## [3.0.183](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.183) (2026-12-21)

<!-- liquid-glass: V12.21 -->
<!-- upstream: v2.6.0 -->

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Navigation bar looks closer to iOS Liquid Glass: an even grey frosted body, a brighter separate selected-tab lens with a stronger rim, and a thin dark outline around the bar

## [3.0.181](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.181) (2026-12-21)

<!-- liquid-glass: V12.20 -->
<!-- upstream: v2.6.0 -->

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Stronger refraction at the edges of the navigation bar glass, like a thick glass rim

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Removed the glass circles behind the app top bar buttons (notifications, search, settings). Shorts button circles are unchanged

## [3.0.179](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.179) (2026-12-21)

<!-- liquid-glass: V12.19.2 -->
<!-- upstream: v2.6.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Works with the Shorts view count added in official Morphe Patches 2.7.0-dev.10 (the view count cell gets no glass circle)
* **YouTube - Liquid Glass navigation:** Works with the new navigation bar touch hook of official Morphe Patches 2.7.0-dev.10

## [3.0.159](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.159) (2026-12-16)

<!-- upstream: v2.6.0 -->

Rebuilt on official Morphe Patches v2.6.0 with no Liquid Glass changes.

## [3.0.157](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.157) (2026-12-14)

<!-- upstream: v2.6.0 -->

Official Morphe Patches 2.6.0:

### ✨ New Features

* **GmsCore support:** Add "Sign in to Google apps" setting ([#6189](https://github.com/MorpheApp/morphe-patches/issues/6189)) ([ff94048](https://github.com/MorpheApp/morphe-patches/commit/ff94048b8bfb60434ea0b5fe00af6ef9c1dca62e))
* **GmsCore support:** Open the MicroG updater to update MicroG ([f1e8800](https://github.com/MorpheApp/morphe-patches/commit/f1e88000745ad8843231ff7d1f4468681ac642c3))
* **Reddit - Custom Feeds sidebar row:** Show Custom Feeds as a collapsible section with your custom feeds ([#5808](https://github.com/MorpheApp/morphe-patches/issues/5808)) ([6f1f148](https://github.com/MorpheApp/morphe-patches/commit/6f1f1488aa0ed13398b7c8ac1a245ef833e24f0d))
* **Reddit - Customize navigation bar:** Add Search button side setting ([#6065](https://github.com/MorpheApp/morphe-patches/issues/6065)) ([0229d36](https://github.com/MorpheApp/morphe-patches/commit/0229d365685579de482feb5970031a9810a420b1))
* **Reddit - Customize navigation bar:** Up-to-date presets, HarmonyOS preset and My preset ([#6027](https://github.com/MorpheApp/morphe-patches/issues/6027)) ([7221ad2](https://github.com/MorpheApp/morphe-patches/commit/7221ad2c2b7a3a119578add662a4cb10b0de6a1c))
* **Reddit - Feed auto-scroll:** Play/pause button in the navigation bar ([#6165](https://github.com/MorpheApp/morphe-patches/issues/6165)) ([06fbf21](https://github.com/MorpheApp/morphe-patches/commit/06fbf21fee1f3c981469107664c25eca90ba8731))
* **Reddit - Glass navigation bar:** Add Shine, Readability, Grain, Refraction and Sliding selection ([#5907](https://github.com/MorpheApp/morphe-patches/issues/5907)) ([4aae9d7](https://github.com/MorpheApp/morphe-patches/commit/4aae9d7eaa9dedcaf4f11f5a24832cf584117614))
* **Reddit - Hide comment flairs and badges:** Add option to hide user avatars in comments ([#6070](https://github.com/MorpheApp/morphe-patches/issues/6070)) ([6792d65](https://github.com/MorpheApp/morphe-patches/commit/6792d65eb9817ebcc396b598adff17e13d6f35cb))
* **Reddit - Hide navigation buttons:** Saved shortcut that opens your profile's Saved tab ([#5924](https://github.com/MorpheApp/morphe-patches/issues/5924)) ([eb9f67e](https://github.com/MorpheApp/morphe-patches/commit/eb9f67e8d0d86df6fa20dcde32854e9fc9991efe))
* **Reddit - See-through status bar:** Add option to turn off the status bar fade ([#5930](https://github.com/MorpheApp/morphe-patches/issues/5930)) ([0e58dd4](https://github.com/MorpheApp/morphe-patches/commit/0e58dd41c694519dec25b1a3c775b01ebcaa01a1))
* **Reddit - Settings:** Add Morphe settings name setting ([#5840](https://github.com/MorpheApp/morphe-patches/issues/5840)) ([37e9e9b](https://github.com/MorpheApp/morphe-patches/commit/37e9e9bb976fd92e0ee7c26ce309be2ce1a1c0f9))
* **Reddit - Subreddit filters:** Add option to hide posts by community name regex ([#6212](https://github.com/MorpheApp/morphe-patches/issues/6212)) ([68c86c4](https://github.com/MorpheApp/morphe-patches/commit/68c86c4f629a3604d956f43ea19d5b290d390a34))
* **Reddit:** Add "Collapsed page headers" patch ([#5804](https://github.com/MorpheApp/morphe-patches/issues/5804)) ([0da578e](https://github.com/MorpheApp/morphe-patches/commit/0da578eddf6eed7c90ab3b2b7680ef324ccae08d))
* **Reddit:** Add `Downloads` patch ([#6098](https://github.com/MorpheApp/morphe-patches/issues/6098)) ([4d153f8](https://github.com/MorpheApp/morphe-patches/commit/4d153f8219ca46dba36f2554636c7c26a0cfec72))
* **Reddit:** Add `Hide exit hint` patch ([#5841](https://github.com/MorpheApp/morphe-patches/issues/5841)) ([55a0af2](https://github.com/MorpheApp/morphe-patches/commit/55a0af2c24d00abb5e4428d4818ee883cd333332))
* **Reddit:** Add `Hide in-app toasts` patch ([#6300](https://github.com/MorpheApp/morphe-patches/issues/6300)) ([569af2e](https://github.com/MorpheApp/morphe-patches/commit/569af2ea698145adaa507517a27bd2e5cec5408b))
* **Reddit:** Add `Navigation label size` patch ([#6235](https://github.com/MorpheApp/morphe-patches/issues/6235)) ([e092117](https://github.com/MorpheApp/morphe-patches/commit/e092117445b7085d5c901afe2c049169bac11d20))
* **Reddit:** Add `Rounded post cards` patch ([#6176](https://github.com/MorpheApp/morphe-patches/issues/6176)) ([898ee98](https://github.com/MorpheApp/morphe-patches/commit/898ee98e0570232cf49a272acf0c67fa5bdfcfd4))
* **Reddit:** Add `Saved tab in Home` patch ([#6297](https://github.com/MorpheApp/morphe-patches/issues/6297)) ([1402380](https://github.com/MorpheApp/morphe-patches/commit/14023800ae35cd4d30892dcd000fee8de415352b))
* **Reddit:** Add `Show post text in feed` patch ([#5897](https://github.com/MorpheApp/morphe-patches/issues/5897)) ([513a6b3](https://github.com/MorpheApp/morphe-patches/commit/513a6b319cb24a51dcfbf71988504fc2e7d13e0a))
* **Reddit:** Add `Snap feed scrolling` patch ([#5902](https://github.com/MorpheApp/morphe-patches/issues/5902)) ([44933fe](https://github.com/MorpheApp/morphe-patches/commit/44933fe31375285f873ae133c2d34fabc5e862ba))
* **Reddit:** Add `Volume key navigation` patch ([#5805](https://github.com/MorpheApp/morphe-patches/issues/5805)) ([a0ae101](https://github.com/MorpheApp/morphe-patches/commit/a0ae101755d550392f18ca9ef08d0347b0607cc6))
* **Reddit:** Add option to open posts in a bottom sheet, and open the profile from the top bar profile button over the current tab ([#5803](https://github.com/MorpheApp/morphe-patches/issues/5803)) ([374eeab](https://github.com/MorpheApp/morphe-patches/commit/374eeabfb3e517363b12d58eae608357d0fbfbaf))
* Replace the remaining system dialogs with Morphe dialogs ([f6a8ac7](https://github.com/MorpheApp/morphe-patches/commit/f6a8ac7921bde11915f63c1b4735899b97527faa))
* **Settings - Credits:** Add contributor popout menu summarizing their contributions to Morphe ([#6109](https://github.com/MorpheApp/morphe-patches/issues/6109)) ([a390d55](https://github.com/MorpheApp/morphe-patches/commit/a390d55da6dd8e99fd98805b2abff64e2331bf98))
* **Settings:** Animate AI search bar ([#6048](https://github.com/MorpheApp/morphe-patches/issues/6048)) ([135ae6f](https://github.com/MorpheApp/morphe-patches/commit/135ae6f29a09bbf581027e30a80bf6b6534be1f7))
* **Settings:** Morphe Search hint and AI glow on the new search bars ([#6222](https://github.com/MorpheApp/morphe-patches/issues/6222)) ([be3ba4a](https://github.com/MorpheApp/morphe-patches/commit/be3ba4aa38874970ee435727f8fce6d97479f4a8))
* **Settings:** Search on every settings page ([#6220](https://github.com/MorpheApp/morphe-patches/issues/6220)) ([b31821d](https://github.com/MorpheApp/morphe-patches/commit/b31821d1839944108e5363e9454211cc2780f97e))
* **Settings:** Use Morphe dialogs for caption languages and lists ([baa6881](https://github.com/MorpheApp/morphe-patches/commit/baa68810eed3ea4895cb69afc35685dcbbfbc7e9))
* Use the same design for all dialogs and bottom sheets ([aa7d624](https://github.com/MorpheApp/morphe-patches/commit/aa7d624d527fabe3583556b256d5505bf785f8cc))
* **YouTube - Ambient mode:** Add `Interface ambient colors` setting ([#5968](https://github.com/MorpheApp/morphe-patches/issues/5968)) ([1c8cdf6](https://github.com/MorpheApp/morphe-patches/commit/1c8cdf6035ca3668466cf4bf16515e2550f1a258))
* **YouTube - Ambient mode:** Add `Shorts ambient mode` setting ([#5946](https://github.com/MorpheApp/morphe-patches/issues/5946)) ([426d58d](https://github.com/MorpheApp/morphe-patches/commit/426d58dafd0eb98044c2763f7f23cdf548d55b21))
* **YouTube - Ambient mode:** Add battery saving mode for Enhanced Ambient mode ([#6095](https://github.com/MorpheApp/morphe-patches/issues/6095)) ([731d1e4](https://github.com/MorpheApp/morphe-patches/commit/731d1e4d028d0eebb544dca3e2e4fca5bc0b7f07))
* **YouTube - Ambient mode:** Improve defaults, highlight glare, placement, and fade-in ([#6085](https://github.com/MorpheApp/morphe-patches/issues/6085)) ([7f72564](https://github.com/MorpheApp/morphe-patches/commit/7f725647033804266b8b954362ad78dd82915cc0))
* **YouTube - Ambient mode:** With "Enhanced Ambient mode", the cards of "Feed card layout" below the player are see-through as on the home feed with "Interface ambient colors" ([1806114](https://github.com/MorpheApp/morphe-patches/commit/1806114bcf4df3e8ab6da55ed9f8b552e67a40bc))
* **YouTube - Android Auto parked app mode:** Add "Enable Parked Mode (Game Mode)" option ([#6262](https://github.com/MorpheApp/morphe-patches/issues/6262)) ([711bb37](https://github.com/MorpheApp/morphe-patches/commit/711bb376f670d2a8f460582ef2449fbb45eafc81))
* **YouTube - Captions:** Add ASS/SSA support for NekoCap ([#5860](https://github.com/MorpheApp/morphe-patches/issues/5860)) ([aac80a7](https://github.com/MorpheApp/morphe-patches/commit/aac80a74277e086a175e60d77df8c0bb0003ac94))
* **YouTube - Captions:** Add custom font support ([#6054](https://github.com/MorpheApp/morphe-patches/issues/6054)) ([25074f9](https://github.com/MorpheApp/morphe-patches/commit/25074f9d6fd39cf81aa931a50bc45776aa8f83a7))
* **YouTube - Captions:** Improve caption languages, playback, formatting and customization ([#5788](https://github.com/MorpheApp/morphe-patches/issues/5788)) ([bcfc81b](https://github.com/MorpheApp/morphe-patches/commit/bcfc81b99f09b3ad338586303d627542f87c5196))
* **YouTube - Change start page:** Add "Your videos", "Premium member hub", "Purchases" ([35502c7](https://github.com/MorpheApp/morphe-patches/commit/35502c7981927bcd88d472318b0f9d05fdadc6c7))
* **YouTube - Force animations:** Fade and zoom the floating menus in and out also when the animations are set to default ([ee7f079](https://github.com/MorpheApp/morphe-patches/commit/ee7f079e346dc63cf510e382a1b22ebbc8bb1e15))
* **YouTube - Force animations:** Fade and zoom the floating menus in and out when the animations are always on ([57e2559](https://github.com/MorpheApp/morphe-patches/commit/57e255963518dc84dc57817c981676b0e04c2e2e))
* **YouTube - Force animations:** Floating menus open out of the button that opens them and close back into it ([985e506](https://github.com/MorpheApp/morphe-patches/commit/985e50693693a80568214661d1bb2f9ab7dc1cc9))
* **YouTube - Force animations:** Move the seekbar progress continuously unless the animations are forced off ([9a81c72](https://github.com/MorpheApp/morphe-patches/commit/9a81c720c1d723eb62f286fbbce08499260865de))
* **YouTube - Ghost mode:** Allow commenting while Ghost mode is active ([#6269](https://github.com/MorpheApp/morphe-patches/issues/6269)) ([9337280](https://github.com/MorpheApp/morphe-patches/commit/9337280b781faf69dac5fb9312502d96da87bd28))
* **YouTube - Ghost mode:** Hide Discord Rich Presence while Ghost mode is on ([#6282](https://github.com/MorpheApp/morphe-patches/issues/6282)) ([bf401ef](https://github.com/MorpheApp/morphe-patches/commit/bf401ef3d7fea5b9e25bbc69872bc5a199baed55))
* **YouTube - Ghost mode:** Restore Subscribe, Shorts like/dislike, and fullscreen Save buttons ([#6270](https://github.com/MorpheApp/morphe-patches/issues/6270)) ([cd1821f](https://github.com/MorpheApp/morphe-patches/commit/cd1821f3dcce745407e1a414b18e7e8fba834736))
* **YouTube - Ghost mode:** Save Ghost mode videos to YouTube watch history ([#6043](https://github.com/MorpheApp/morphe-patches/issues/6043)) ([a8ab87f](https://github.com/MorpheApp/morphe-patches/commit/a8ab87f0831085c7a1cf356ea020c2c078df5093))
* **YouTube - Hide ads:** Hide YouTube Premium promotions in the Shorts player ([935cf8d](https://github.com/MorpheApp/morphe-patches/commit/935cf8d4bcf32a9965a50ad797515b5543a5e67a))
* **YouTube - Hide layout components:** Add "Show 'All messages'" setting for live chat ([#6103](https://github.com/MorpheApp/morphe-patches/issues/6103)) ([7cd60c7](https://github.com/MorpheApp/morphe-patches/commit/7cd60c7af193b75acff00f5d078e3a944e0ea6ea))
* **YouTube - Hide layout components:** Add settings to hide 'Visit channel', 'Visit Community' and 'View channel' buttons ([#6075](https://github.com/MorpheApp/morphe-patches/issues/6075)) ([81be707](https://github.com/MorpheApp/morphe-patches/commit/81be707c4428d743d4907833e0d51802ea226a4d))
* **YouTube - Hide layout components:** Add unwatched video filter ([#5896](https://github.com/MorpheApp/morphe-patches/issues/5896)) ([8bd9d56](https://github.com/MorpheApp/morphe-patches/commit/8bd9d5683aa27f07339589170e925d5c0c867214))
* **YouTube - Hide layout components:** Choose where to hide community posts ([cb075ed](https://github.com/MorpheApp/morphe-patches/commit/cb075ed79e9eabad841e946715e213560d588c1b))
* **YouTube - Hide Shorts components:** Add "Disable vertical swiping" setting ([#6164](https://github.com/MorpheApp/morphe-patches/issues/6164)) ([e382fe7](https://github.com/MorpheApp/morphe-patches/commit/e382fe7473d17f2264e8cf04f1437c3cfb6aca6c))
* **YouTube - Navigation bar:** Add "Hide You button" setting ([#6133](https://github.com/MorpheApp/morphe-patches/issues/6133)) ([e459216](https://github.com/MorpheApp/morphe-patches/commit/e459216f8f6f6bf19ec977ccb54de5e0da0a9c20))
* **YouTube - Niconico comments:** Add font color, comment filter, and auto-translation ([#6129](https://github.com/MorpheApp/morphe-patches/issues/6129)) ([541d30a](https://github.com/MorpheApp/morphe-patches/commit/541d30a0252c12bf132b46c454a2fb368b955206))
* **YouTube - Seekbar:** Add "Scrub thumbnails to preview" setting ([#6213](https://github.com/MorpheApp/morphe-patches/issues/6213)) ([fd02ff9](https://github.com/MorpheApp/morphe-patches/commit/fd02ff98fd0271021cbb2a7c65466248fd2e9f4b))
* **YouTube - Seekbar:** Show thumbnail scrub bar on hold, add preview-only option, and keep bar left-to-right in RTL ([#6277](https://github.com/MorpheApp/morphe-patches/issues/6277)) ([93c66ca](https://github.com/MorpheApp/morphe-patches/commit/93c66ca0aa6a2cfd262a5b40f3cbf1fbef4fb678))
* **YouTube - Smooth seekbar:** Buffered part of the seekbar grows with a transition ([f70f526](https://github.com/MorpheApp/morphe-patches/commit/f70f526ba6034dfd9e3c867faca393a2d4de4f33))
* **YouTube - SponsorBlock:** Use one player button to vote on and create segments ([#6374](https://github.com/MorpheApp/morphe-patches/issues/6374)) ([b0d5263](https://github.com/MorpheApp/morphe-patches/commit/b0d5263f467b47b811eb5a36752598d39c564f3d))
* **YouTube / YT Music / Reddit:** Add `Settings assistant` patch ([#5927](https://github.com/MorpheApp/morphe-patches/issues/5927)) ([33166eb](https://github.com/MorpheApp/morphe-patches/commit/33166ebf9274036b8d84f0f3bce8ce0daebdb0a6))
* **YouTube Music - Animated artwork:** Add full-screen animated player mode ([#6190](https://github.com/MorpheApp/morphe-patches/issues/6190)) ([f9079d9](https://github.com/MorpheApp/morphe-patches/commit/f9079d94ad07f5cfbed12fbec895924be64e874b))
* **YouTube Music - Animated artwork:** Add Spotify animated background setting ([#5858](https://github.com/MorpheApp/morphe-patches/issues/5858)) ([876d101](https://github.com/MorpheApp/morphe-patches/commit/876d101dd6f28057bac449fd7736ae3509c55783))
* **YouTube Music - Animated artwork:** Add Yandex Music animated artwork ([#6001](https://github.com/MorpheApp/morphe-patches/issues/6001)) ([5993c2f](https://github.com/MorpheApp/morphe-patches/commit/5993c2f1b88aa0d5fda76532a4a30b2314233b48))
* **YouTube Music - Change start page:** Add "Device files", "Downloads", "Moods and genres", "New releases", "Uploads" ([ef39987](https://github.com/MorpheApp/morphe-patches/commit/ef39987cd25f73488d9e332a1b48269db3c944b0))
* **YouTube Music - Navigation Bar:** Add buttons order ([#6332](https://github.com/MorpheApp/morphe-patches/issues/6332)) ([677c928](https://github.com/MorpheApp/morphe-patches/commit/677c928a96f74dd187bb92055337c43d8ee3492a))
* **YouTube Music - Navigation Bar:** Add option to show Downloads button in navigation bar ([#6308](https://github.com/MorpheApp/morphe-patches/issues/6308)) ([c466eae](https://github.com/MorpheApp/morphe-patches/commit/c466eae933e6ae2204892eba05679b32411ee355))
* **YouTube Music - Open other music player links:** Add TIDAL music link support ([#6362](https://github.com/MorpheApp/morphe-patches/issues/6362)) ([43ee1c4](https://github.com/MorpheApp/morphe-patches/commit/43ee1c4e70cced17b578c3fc2cc1686ccb1a30ce))
* **YouTube Music - Open other music player links:** Open playlist links ([#5978](https://github.com/MorpheApp/morphe-patches/issues/5978)) ([00a0f4b](https://github.com/MorpheApp/morphe-patches/commit/00a0f4bc809ebe23672b17a5677fe34e7324c4d0))
* **YouTube Music - Remember video quality:** Add "Modern quality menu" setting ([#5843](https://github.com/MorpheApp/morphe-patches/issues/5843)) ([7c8d0cc](https://github.com/MorpheApp/morphe-patches/commit/7c8d0cc068f8581a8d3785312eb6b96ef53d87cd))
* **YouTube Music - Scrobbling:** Add ListenBrainz "Server URL" setting ([#5880](https://github.com/MorpheApp/morphe-patches/issues/5880)) ([e9f5133](https://github.com/MorpheApp/morphe-patches/commit/e9f51336066b862256abcea7ce857723026e63f6))
* **YouTube Music - Smart Loudness Control:** Add Song Volume Boost ([#5825](https://github.com/MorpheApp/morphe-patches/issues/5825)) ([361862d](https://github.com/MorpheApp/morphe-patches/commit/361862df024219d167560a0c9aa7631b79d92c51))
* **YouTube Music - SoundProof:** Add artist whitelist ([#5886](https://github.com/MorpheApp/morphe-patches/issues/5886)) ([5201334](https://github.com/MorpheApp/morphe-patches/commit/520133408931a2d02e1fa50da8f06a4169c1fc8c))
* **YouTube Music - Third-party lyrics:** Add Gemini Nano fallback ([#6158](https://github.com/MorpheApp/morphe-patches/issues/6158)) ([a8867d7](https://github.com/MorpheApp/morphe-patches/commit/a8867d797c49dca8ee15a0b327a29385755bd5fc))
* **YouTube Music - Third-party lyrics:** Add word highlight preview, separate panel/fullscreen appearance, duet vocal colors, and lyrics UI fixes ([#5916](https://github.com/MorpheApp/morphe-patches/issues/5916)) ([f1f7157](https://github.com/MorpheApp/morphe-patches/commit/f1f715737fb141eaa51ea840db73c685f019a4f1))
* **YouTube Music - Third-party lyrics:** Canvas background ([#6206](https://github.com/MorpheApp/morphe-patches/issues/6206)) ([0bae327](https://github.com/MorpheApp/morphe-patches/commit/0bae327c137168f0c2f26da15efded9640fe5102))
* **YouTube Music:** Add `Casting` patch ([#6159](https://github.com/MorpheApp/morphe-patches/issues/6159)) ([289e2a5](https://github.com/MorpheApp/morphe-patches/commit/289e2a558b8080dd4283c0caa88c35b6bd37feee))
* **YouTube Music:** Add `Smart Downloads` patch ([#5782](https://github.com/MorpheApp/morphe-patches/issues/5782)) ([99486f6](https://github.com/MorpheApp/morphe-patches/commit/99486f6959cf18087b8b3ae94ad454303ca95ecb))
* **YouTube Music:** Add Gradient effects patch ([#6074](https://github.com/MorpheApp/morphe-patches/issues/6074)) ([549de35](https://github.com/MorpheApp/morphe-patches/commit/549de353c23067626cfc9745438fe6eae86143ca))
* **YouTube Music:** Add option to merge glass miniplayer and navigation bar ([#5893](https://github.com/MorpheApp/morphe-patches/issues/5893)) ([ffed06e](https://github.com/MorpheApp/morphe-patches/commit/ffed06e347844e5b0e20f6d1f27f1c3e07214058))
* **YouTube Music:** Enhanced Playback Speed & Pitch ([#6278](https://github.com/MorpheApp/morphe-patches/issues/6278)) ([42cd0c7](https://github.com/MorpheApp/morphe-patches/commit/42cd0c7a21cb5871ec4130e60cdb18e5b8de003b))
* **YouTube Music:** Glass player actions buttons ([#6024](https://github.com/MorpheApp/morphe-patches/issues/6024)) ([2069e15](https://github.com/MorpheApp/morphe-patches/commit/2069e1566903bbc995dbfd35a942bca3cc493ed7))
* **YouTube Music:** Import TTML user files ([#6183](https://github.com/MorpheApp/morphe-patches/issues/6183)) ([b79f834](https://github.com/MorpheApp/morphe-patches/commit/b79f834df6d6ab3b282461d4c950b30257824a33))
* **YouTube Music:** Shuffle only unplayed album tracks ([#6166](https://github.com/MorpheApp/morphe-patches/issues/6166)) ([f64a1dd](https://github.com/MorpheApp/morphe-patches/commit/f64a1dd4be6c6c3046f3b8f9dab64f43f59d37d2))
* **YouTube:** Add `Daily video limit` patch ([#6073](https://github.com/MorpheApp/morphe-patches/issues/6073)) ([0d769c3](https://github.com/MorpheApp/morphe-patches/commit/0d769c342d11e136f6578ad8c5c55d3f483d9cdd))
* **YouTube:** Add `Disable post history` patch ([#5950](https://github.com/MorpheApp/morphe-patches/issues/5950)) ([7d2d067](https://github.com/MorpheApp/morphe-patches/commit/7d2d067e21bdef0e87920b99beaa84a343ed6e1d))
* **YouTube:** Add `Discord Rich Presence` patch ([#6142](https://github.com/MorpheApp/morphe-patches/issues/6142)) ([c7b8cd7](https://github.com/MorpheApp/morphe-patches/commit/c7b8cd7e0b869f55a305c1c578c2116ea9307842))
* **YouTube:** Add `Glass thumbnail badges` patch ([#6239](https://github.com/MorpheApp/morphe-patches/issues/6239)) ([b8cf439](https://github.com/MorpheApp/morphe-patches/commit/b8cf439ff4df5e8d7e5645d0115af99d32f680dc))
* **YouTube:** Add `Playlist cleanup` patch ([#6059](https://github.com/MorpheApp/morphe-patches/issues/6059)) ([b412666](https://github.com/MorpheApp/morphe-patches/commit/b4126665f154252ebf2bf9b966ea8bc39ad8197c))
* **YouTube:** Add `Sleep timer button` patch, allow moving the player buttons in the old style ([#6359](https://github.com/MorpheApp/morphe-patches/issues/6359)) ([103fdbc](https://github.com/MorpheApp/morphe-patches/commit/103fdbc5273d84f44b9e822485b4fd1bc7c84480))
* **YouTube:** Add `Video bookmarks` patch ([#5917](https://github.com/MorpheApp/morphe-patches/issues/5917)) ([b9dfc37](https://github.com/MorpheApp/morphe-patches/commit/b9dfc375a867ec9eda06806382e45f8844cc24bc))
* **YouTube:** Add setting to move player buttons to the top or bottom ([#6339](https://github.com/MorpheApp/morphe-patches/issues/6339)) ([c4f2f8d](https://github.com/MorpheApp/morphe-patches/commit/c4f2f8d85c3129eb37fd921c8a71afb3461dc101))

### 🔧 Improvements

* Reduce the patches file size ([#5826](https://github.com/MorpheApp/morphe-patches/issues/5826)) ([e066373](https://github.com/MorpheApp/morphe-patches/commit/e066373fd97b07f478029c672df402b400c52ff3))
* **YouTube - Ambient mode:** Cut watch-page UI overhead and fix see-through and theme color bugs ([#6149](https://github.com/MorpheApp/morphe-patches/issues/6149)) ([1aa88e8](https://github.com/MorpheApp/morphe-patches/commit/1aa88e85669177f9bb922eb72328172f34c14f91))
* **YouTube - Ambient mode:** Speed up light calculation and cut buffer memory ([#6148](https://github.com/MorpheApp/morphe-patches/issues/6148)) ([5dfc10f](https://github.com/MorpheApp/morphe-patches/commit/5dfc10fa949799ac2d54813012b87bf0886f54f5))
* **YouTube - Ambient mode:** Speed up light computation and cut background overhead ([#6084](https://github.com/MorpheApp/morphe-patches/issues/6084)) ([0ececad](https://github.com/MorpheApp/morphe-patches/commit/0ececad2e921e3b9353ec49173c0f80c465fe766))
* **YouTube - Ambient mode:** Speed up Shorts and feed color sampling and fix pure-black and search leaks ([#6108](https://github.com/MorpheApp/morphe-patches/issues/6108)) ([7bccd4e](https://github.com/MorpheApp/morphe-patches/commit/7bccd4e681103aac5d195406d6b77585f7adf5a2))

### 🐛 Bug Fixes

* **GmsCore support:** Remind users to upgrade their outdated MicroG if they previously ignored it ([bb7b631](https://github.com/MorpheApp/morphe-patches/commit/bb7b63184f87f453afa7c76a1f7daa1f7c42c238))
* Lay out Morphe text right to left in right to left languages ([60859d5](https://github.com/MorpheApp/morphe-patches/commit/60859d55a05b00171cba1d3f97aa661e0b33f696))
* Morphe dialogs fail or crash when the app is left or recreated ([7610713](https://github.com/MorpheApp/morphe-patches/commit/76107134442ef4eb0e5c7fb6ab91508bd48c295d))
* **Reddit - Collapse all comments:** Match action button spacing ([#6121](https://github.com/MorpheApp/morphe-patches/issues/6121)) ([30e08ad](https://github.com/MorpheApp/morphe-patches/commit/30e08adffedf7db485ca349596a0291c3e11dab1))
* **Reddit - Customize navigation bar:** Glass blur disappears after opening a post, switching apps or hiding the bar ([adc1bdb](https://github.com/MorpheApp/morphe-patches/commit/adc1bdbd282f45cb0175f5249c3095eef2d3c907))
* **Reddit - Customize navigation bar:** Search button shows over the side drawer and create chat button is behind the bar ([42fdd19](https://github.com/MorpheApp/morphe-patches/commit/42fdd19f675d98522420d4f4d1f2559d04c32ffa)), closes [#6051](https://github.com/MorpheApp/morphe-patches/issues/6051) [#6083](https://github.com/MorpheApp/morphe-patches/issues/6083)
* **Reddit - Customize navigation bar:** Search button stays hidden after closing a Reddit link ([#5926](https://github.com/MorpheApp/morphe-patches/issues/5926)) ([6befde0](https://github.com/MorpheApp/morphe-patches/commit/6befde02f4c1f59dad1a5982039e50e1b979d825))
* **Reddit - Customize navigation bar:** Selected button and its ripple do not fit a shorter glass navigation bar ([4e77698](https://github.com/MorpheApp/morphe-patches/commit/4e77698806b6e7d574c986c531a1ccdbc04b258f))
* **Reddit - Customize post layout:** Hide the mod badge of all posts and the separator before the website of link posts ([#6071](https://github.com/MorpheApp/morphe-patches/issues/6071)) ([3b1025f](https://github.com/MorpheApp/morphe-patches/commit/3b1025f78fc6015997e681a6ea53f6e25a3d95f2))
* **Reddit - Glass navigation bar:** Content of static screens is not drawn behind the bar ([#6168](https://github.com/MorpheApp/morphe-patches/issues/6168)) ([#6173](https://github.com/MorpheApp/morphe-patches/issues/6173)) ([41825ed](https://github.com/MorpheApp/morphe-patches/commit/41825ed0b0e794a986170231758cd07d091257f9))
* **Reddit - Hide navigation buttons:** "Brand button style not found" toast on 2026.49.0 ([ebf8c08](https://github.com/MorpheApp/morphe-patches/commit/ebf8c08addb61a46cb1373cb91b5fb941d976895)), closes [#5905](https://github.com/MorpheApp/morphe-patches/issues/5905)
* **Reddit - Home feed tabs:** Support `2026.40.0` ([492527e](https://github.com/MorpheApp/morphe-patches/commit/492527e1fd58d035670291d24a9182bbce61f7ed))
* **Reddit - Keep media viewer in subreddit:** Crossposted media shows posts from other subreddits ([dd11f13](https://github.com/MorpheApp/morphe-patches/commit/dd11f133c71c0c1476d6eaec2d55b153ecb20da7)), closes [#5764](https://github.com/MorpheApp/morphe-patches/issues/5764)
* **Reddit - Navigation bar:** Shortcut selection, button sizes and profile button long press ([6ed8dd1](https://github.com/MorpheApp/morphe-patches/commit/6ed8dd1a97a5cd4380a8364b85547977217dcfad)), closes [#5937](https://github.com/MorpheApp/morphe-patches/issues/5937) [#5939](https://github.com/MorpheApp/morphe-patches/issues/5939) [#5940](https://github.com/MorpheApp/morphe-patches/issues/5940)
* **Reddit - Post quick buttons:** Reflect followed state in the Follow button ([#6272](https://github.com/MorpheApp/morphe-patches/issues/6272)) ([7e5f99c](https://github.com/MorpheApp/morphe-patches/commit/7e5f99c0bbda2b465825512149f192e381b5fc67))
* **Reddit - Post quick buttons:** Reflect saved state in the Save button ([#6124](https://github.com/MorpheApp/morphe-patches/issues/6124)) ([064f453](https://github.com/MorpheApp/morphe-patches/commit/064f453d49bd26bdec58adbf4cc8f922610dfa17))
* **Reddit - Post quick buttons:** Support `2026.40.0` ([60328f1](https://github.com/MorpheApp/morphe-patches/commit/60328f1120aefd9fbd4ad4198a03d0d7f4b7e92d))
* **Reddit - Post side panel:** Full-screen reply editor opens behind the post bottom sheet or side panel ([#5842](https://github.com/MorpheApp/morphe-patches/issues/5842)) ([67ca858](https://github.com/MorpheApp/morphe-patches/commit/67ca8589d0b2d9b17751bef4144f4eab262ec693))
* **Reddit - Post side panel:** Profile or subreddit opened from a post opens behind the post bottom sheet ([#6258](https://github.com/MorpheApp/morphe-patches/issues/6258)) ([2301841](https://github.com/MorpheApp/morphe-patches/commit/23018414867b5272f2281f48c068fc58eefed680))
* **Reddit - Private browsing mode:** Support `2026.40.0` ([f50bd5b](https://github.com/MorpheApp/morphe-patches/commit/f50bd5b19d91e8e82f49878db93e56050e1a6c21))
* **Reddit - Rounded post cards:** Apply `Rounded post cards` to all posts ([#6281](https://github.com/MorpheApp/morphe-patches/issues/6281)) ([f20c94e](https://github.com/MorpheApp/morphe-patches/commit/f20c94ec906629f81e3e869042855df3b0f09e88))
* **Reddit - Rounded post cards:** Support `2026.40.0` ([ab46502](https://github.com/MorpheApp/morphe-patches/commit/ab465020bd21c06bfbe726c4509b35f63b50807b))
* **Reddit - See-through status bar:** Support `2026.40.0` ([e916dd2](https://github.com/MorpheApp/morphe-patches/commit/e916dd21a387b9856d635cb813b14c7807f3efc9))
* **Reddit - Settings assistant:** App crashes when Gemini Nano fails to download ([28a1bd5](https://github.com/MorpheApp/morphe-patches/commit/28a1bd57ac115d6aeffb014ffbfa33077b2786d7))
* **Reddit - Snap feed scrolling:** Comments of a post snap like the feed ([c61bc6e](https://github.com/MorpheApp/morphe-patches/commit/c61bc6eb8a13da3674648a5e29c65e9f6f16e269))
* **Reddit - Snap feed scrolling:** Posts do not snap in custom feeds ([f5c3743](https://github.com/MorpheApp/morphe-patches/commit/f5c374302a57078093978c0379b2d1562dc8f3a0)), closes [#6106](https://github.com/MorpheApp/morphe-patches/issues/6106)
* **Reddit - Tablet grid feed:** App crashes on tablets when the feed opens ([#5923](https://github.com/MorpheApp/morphe-patches/issues/5923)) ([1e84124](https://github.com/MorpheApp/morphe-patches/commit/1e8412443d0b5c67403ef752dc2e0b910b48b11e))
* **Reddit - Tablet grid feed:** Community header does not expand again when scrolling back to the top ([#5810](https://github.com/MorpheApp/morphe-patches/issues/5810)) ([a6cabee](https://github.com/MorpheApp/morphe-patches/commit/a6cabee994f71997c3f7cd99314a0825a2435dab))
* **Reddit - Video picture-in-picture:** Support `2026.40.0` ([eb9581f](https://github.com/MorpheApp/morphe-patches/commit/eb9581fe358c7e11404f332581d640c51bc12fa7))
* **Reddit - Video playback speed:** Hide "Menu and hold to speed up" on 2026.40.0 ([a5f8660](https://github.com/MorpheApp/morphe-patches/commit/a5f8660e19a82f8d90c64a6f28500d1b9fb2b8a1))
* **Reddit:** App crashes opening a community, settings and three-dot menu do not open, glass navigation bar search button disappears and notification badge is cut off ([#5873](https://github.com/MorpheApp/morphe-patches/issues/5873)) ([cd79aac](https://github.com/MorpheApp/morphe-patches/commit/cd79aacffe6664538c3dc33ce88c1db932c3d34d))
* **Settings - Color picker:** Color is reset to the default on devices that format digits with non ASCII characters ([#6192](https://github.com/MorpheApp/morphe-patches/issues/6192)) ([0578e5c](https://github.com/MorpheApp/morphe-patches/commit/0578e5cd2872a586a2d9194b682772be086d59a3))
* **Settings - Credits:** Scroll the contributor popout under the list header ([2aa9826](https://github.com/MorpheApp/morphe-patches/commit/2aa982655e417d6ea77f027b2dea414abdbc95d3))
* **Settings - Credits:** Use Android 8+ compatible date and URL encoding APIs ([2293d4b](https://github.com/MorpheApp/morphe-patches/commit/2293d4b88b40995dea7dc2cd8107a048b258569a))
* **Settings assistant:** Allow choosing the AI search model ([8b8743c](https://github.com/MorpheApp/morphe-patches/commit/8b8743cf010acbcfe915f73a481922faa5ee9122))
* **Settings assistant:** Show AI search results without pressing enter on the keyboard ([e17b2cb](https://github.com/MorpheApp/morphe-patches/commit/e17b2cbb26bc5ff0ca7dc41dbdfd35a320ed1f0b))
* **Settings assistant:** Show what AI model is active in the ai search setting summary ([e407c7d](https://github.com/MorpheApp/morphe-patches/commit/e407c7d9c9eb1a605ee62ebb1efda7d60e560b53)), closes [#6013](https://github.com/MorpheApp/morphe-patches/issues/6013)
* **Settings:** Color the status bar under the scrolled contributors header ([3d43299](https://github.com/MorpheApp/morphe-patches/commit/3d432993aced53d262e5cd9b8dd2b21bbab7b70a))
* **Settings:** Show a message if exporting the settings to the clipboard and the settings are over 20k characters ([651635d](https://github.com/MorpheApp/morphe-patches/commit/651635d971dc28f6c1816c5587873aac7dc1d846))
* **Settings:** Validate settings imports before applying them ([#6354](https://github.com/MorpheApp/morphe-patches/issues/6354)) ([1aa8051](https://github.com/MorpheApp/morphe-patches/commit/1aa80510b10cc6d68494235638bc946763eb21c0))
* **Spoof video streams:** Keep the website page whose streams the server attests ([7581963](https://github.com/MorpheApp/morphe-patches/commit/7581963b6c1fe658f3ddb38693bf1a5404b274d9))
* **Spoof video streams:** Try other ways to ask for no ads before the Web and Mobile Web clients play with ads ([76fbd21](https://github.com/MorpheApp/morphe-patches/commit/76fbd211ad9033e24b5528704f9bca78a16d96e3))
* **Spoof video streams:** Web and Mobile Web clients fall back to the next client when the server refuses or ignores the request for no ads ([ce20671](https://github.com/MorpheApp/morphe-patches/commit/ce2067133a80643802347363fe780c6a775ca0a3)), closes [#5865](https://github.com/MorpheApp/morphe-patches/issues/5865)
* **Spoof video streams:** Web client falls back to the next client on slow devices ([a9f1525](https://github.com/MorpheApp/morphe-patches/commit/a9f152510fcdfc21d8b96df782dfdcd360e16306))
* **Spoof video streams:** Web client opens another page when the server does not attest a page ([29a3e80](https://github.com/MorpheApp/morphe-patches/commit/29a3e80640d4f9d675299ebe04fec4f13709acf3))
* **Spoof video streams:** Web client pages fail before the server attests their playback ([c09f1a0](https://github.com/MorpheApp/morphe-patches/commit/c09f1a0e222f53538058a219eb67cb82a3702bbd))
* **Spoof video streams:** Web client pages name the phone instead of the computer of their user agent ([ef3692f](https://github.com/MorpheApp/morphe-patches/commit/ef3692fee888c5397b317827f05e8c0a8ed0facb))
* **Spoof video streams:** Web client streams are never attested ([d438fb4](https://github.com/MorpheApp/morphe-patches/commit/d438fb42d05654ca6d29dd1109a988cff28d7aa6))
* **YouTube - Add to queue:** Open the native queue from the player overlay ([#6393](https://github.com/MorpheApp/morphe-patches/issues/6393)) ([fe81b9b](https://github.com/MorpheApp/morphe-patches/commit/fe81b9babc588f3d280746e749c0f7883fd073bf))
* **YouTube - Advanced video quality menu:** "addDragHandle failure" error when opening the quality menu on YouTube 21.27 and lower ([4ace3c6](https://github.com/MorpheApp/morphe-patches/commit/4ace3c67134641e7c19c2528993ca00d86ba6f9d))
* **YouTube - Advanced video quality menu:** Drag handle does not scroll with the list of the qualities in landscape ([9f31eb9](https://github.com/MorpheApp/morphe-patches/commit/9f31eb9ccf9c3cdab7377bf082c2ec781db12ec8))
* **YouTube - AI channel filter:** Report dialog fails after leaving the app ([ece72e7](https://github.com/MorpheApp/morphe-patches/commit/ece72e7c7f8c2244ca3894e885769bc67ee90cb9))
* **YouTube - Ambient mode:** `Interface ambient colors` shows bands on the feed cards and stale colors on the channel tabs ([#6076](https://github.com/MorpheApp/morphe-patches/issues/6076)) ([a18d39d](https://github.com/MorpheApp/morphe-patches/commit/a18d39dc109bb9481b262ae8d3e5b30a44971c47))
* **YouTube - Ambient mode:** App can crash when going back to the home feed from Shorts with "Interface ambient colors" ([6626afb](https://github.com/MorpheApp/morphe-patches/commit/6626afba2bf0359c8896e47e6460cec2c3c98332))
* **YouTube - Ambient mode:** Enhanced Ambient mode breaks on fullscreen panels with stretched or zoomed video ([#6036](https://github.com/MorpheApp/morphe-patches/issues/6036)) ([b0b5a89](https://github.com/MorpheApp/morphe-patches/commit/b0b5a895fad74ce38cf7dfa852613120eb65a1e8))
* **YouTube - Ambient mode:** Extend Interface ambient colors to the tablet Subscriptions sidebar ([#6175](https://github.com/MorpheApp/morphe-patches/issues/6175)) ([92e1401](https://github.com/MorpheApp/morphe-patches/commit/92e14013cc8c67636b817844e3cd5dd2fa14e928))
* **YouTube - Ambient mode:** Feed cards blend into the page with `Interface ambient colors` and the light theme ([303ebaa](https://github.com/MorpheApp/morphe-patches/commit/303ebaa6791d91a2cc2074e3a87572cf638a8adb))
* **YouTube - Ambient mode:** Feed cards show cut off colors for a moment when the search opens with `Interface ambient colors` ([b3fc9e1](https://github.com/MorpheApp/morphe-patches/commit/b3fc9e1a3fceb2fd43da631b42e45fbda95812d7))
* **YouTube - Ambient mode:** Fix channel ambient colors on newer YouTube layouts ([#6249](https://github.com/MorpheApp/morphe-patches/issues/6249)) ([b69c17b](https://github.com/MorpheApp/morphe-patches/commit/b69c17bf6cdd04b8a39953259e94ca07c604dba8))
* **YouTube - Ambient mode:** Fix channel ambient colors with custom foreground themes ([#6223](https://github.com/MorpheApp/morphe-patches/issues/6223)) ([b7b6b42](https://github.com/MorpheApp/morphe-patches/commit/b7b6b42cb34e962aaa933ca4dbf61d88cad9fc30))
* **YouTube - Ambient mode:** Keep Interface ambient colors from tinting inline feed previews ([#6180](https://github.com/MorpheApp/morphe-patches/issues/6180)) ([4d08194](https://github.com/MorpheApp/morphe-patches/commit/4d08194a71d6e0160b4e3262a4403e0e4823061e))
* **YouTube - Ambient mode:** Search results page shows a black frame before its glow while it opens ([1b420e2](https://github.com/MorpheApp/morphe-patches/commit/1b420e2dd9af0171a84f35975169e8ab51603c4f))
* **YouTube - Ambient mode:** Settings open see-through after a channel page ([dd3406d](https://github.com/MorpheApp/morphe-patches/commit/dd3406dc51648a37cf20d9bb9669b752eb61ce5c))
* **YouTube - Ambient mode:** Status bar of the Shorts does not blend with the dark fade of the top bar ([#6376](https://github.com/MorpheApp/morphe-patches/issues/6376)) ([cd870bc](https://github.com/MorpheApp/morphe-patches/commit/cd870bc641bc0f844cada62d4cab506c637b5721))
* **YouTube - Ambient mode:** Status bar of the Shorts does not blend with the top bar on older targets ([#6338](https://github.com/MorpheApp/morphe-patches/issues/6338)) ([579e3cb](https://github.com/MorpheApp/morphe-patches/commit/579e3cb5728bd2f0f8ba5f852fd0e38c40a725c5))
* **YouTube - Ambient mode:** The related videos cards under the player were sometimes displayed cut in half when the new card style card with glow was forced on ([b1e1e15](https://github.com/MorpheApp/morphe-patches/commit/b1e1e15e4dd70a8e17b87928793bddaee9b8c4f6))
* **YouTube - Captions:** "Customize captions" crashes with root installs ([393eae4](https://github.com/MorpheApp/morphe-patches/commit/393eae4ac25c644c97f0a0e56a4ee9910ab4a40e))
* **YouTube - Captions:** App crashes on Android 8 and 9 when captions are laid out in the miniplayer or with a custom position, and in the caption appearance screen ([a5e10ce](https://github.com/MorpheApp/morphe-patches/commit/a5e10ce784fa4d5b255a4a63d468dcd06bf1d012))
* **YouTube - Captions:** App freezes and runs out of memory with long caption tracks ([#6147](https://github.com/MorpheApp/morphe-patches/issues/6147)) ([a682913](https://github.com/MorpheApp/morphe-patches/commit/a6829130eeaff3367d289891998b6e765a127718))
* **YouTube - Captions:** Captions menu stutters while it opens ([686f8e5](https://github.com/MorpheApp/morphe-patches/commit/686f8e5c5b2ed4334659c1d991ec79e394f627b4))
* **YouTube - Captions:** Fix caption visibility and language restoration ([#5945](https://github.com/MorpheApp/morphe-patches/issues/5945)) ([878592f](https://github.com/MorpheApp/morphe-patches/commit/878592fbc3598feff3c5fb177c2362b0e1a38a8e))
* **YouTube - Captions:** Improve publisher layout and native styling ([#6017](https://github.com/MorpheApp/morphe-patches/issues/6017)) ([5b4a3e2](https://github.com/MorpheApp/morphe-patches/commit/5b4a3e2f8de39827768bcd3a4d5c428a9c579306))
* **YouTube - Captions:** Preserve publisher styling and decouple appearance from Android settings ([#6240](https://github.com/MorpheApp/morphe-patches/issues/6240)) ([db79a4a](https://github.com/MorpheApp/morphe-patches/commit/db79a4ab4b11a8171168a025b9c208e16f00c752))
* **YouTube - Captions:** Prioritize existing subtitles over auto-translation ([#5928](https://github.com/MorpheApp/morphe-patches/issues/5928)) ([a881019](https://github.com/MorpheApp/morphe-patches/commit/a88101933be13136da3f2bcb347076b5258e4c14))
* **YouTube - Captions:** Shorts menus crash with app builds missing the chapter string ([3ea0fad](https://github.com/MorpheApp/morphe-patches/commit/3ea0fadc950f422cdc348638d4c1590d00c70adf)), closes [#5973](https://github.com/MorpheApp/morphe-patches/issues/5973)
* **YouTube - Custom font:** Apply the custom font to text with font variation settings and text without a typeface ([9d5eb21](https://github.com/MorpheApp/morphe-patches/commit/9d5eb21ca725d9e600a09ce24e0437f2de88c7ca))
* **YouTube - DeArrow:** DeArrow icon toggle may not show if using still captures ([67bac72](https://github.com/MorpheApp/morphe-patches/commit/67bac723381f0148680f343afbdb5a2e1ed4f1d0))
* **YouTube - DeArrow:** Do not show the DeArrow icon on the loading video title when only the thumbnail is replaced ([e21c01f](https://github.com/MorpheApp/morphe-patches/commit/e21c01fd674d3bfc6d2f1733ac43735648d50a84))
* **YouTube - DeArrow:** Do not show the DeArrow icon on the player title when only the thumbnail is replaced ([3dba42c](https://github.com/MorpheApp/morphe-patches/commit/3dba42c6cf62443bc998cd93cda323128db5fa16))
* **YouTube - DeArrow:** Do not show the DeArrow icon on the titles of the watch page and description panel when only the thumbnail is replaced ([0328340](https://github.com/MorpheApp/morphe-patches/commit/03283402fdef0468a9b0e8436d8174bbfe79f746))
* **YouTube - DeArrow:** Thumbnails that YouTube blurs as sensitive content are not blurred with DeArrow thumbnails or still captures, add "Show unblurred thumbnails" setting ([bda0299](https://github.com/MorpheApp/morphe-patches/commit/bda0299768b042674561f90f71cefeb0fdf5ae9a))
* **YouTube - Disable auto feed refresh:** Buttons, progress bar and time of the feed autoplay stay above the Shorts player ([1d4ba21](https://github.com/MorpheApp/morphe-patches/commit/1d4ba21e6dc2552328d9ebf485f058f18a7111c9))
* **YouTube - Disable auto feed refresh:** Fingerprints match more than one method on 20.26 and 21.46+ ([0246ee2](https://github.com/MorpheApp/morphe-patches/commit/0246ee246fd6258fd841233d2622079412719b0a))
* **YouTube - Disable auto feed refresh:** Home loses the background color of the server, and the feed cards blend into the page, after going back from another tab on 21.44+ ([3fa07f0](https://github.com/MorpheApp/morphe-patches/commit/3fa07f01c5335a4bf9e89fcdffd91dc8be5435a7))
* **YouTube - Disable auto feed refresh:** Keep the watch history under the Shorts player with the pane navigator for recommended versions ([#5857](https://github.com/MorpheApp/morphe-patches/issues/5857)) ([4feeed9](https://github.com/MorpheApp/morphe-patches/commit/4feeed966ffdf78baea908c59a60151a0999cbd9))
* **YouTube - Disable auto feed refresh:** Search button of channel pages hidden with the wide search bar after going back to a kept page that shows a back button ([447c2d2](https://github.com/MorpheApp/morphe-patches/commit/447c2d2d44d25a709f2af11ac06a4d0817593b6a))
* **YouTube - Disable auto feed refresh:** Search button of the wide search bar stays when going back to a kept page ([3874790](https://github.com/MorpheApp/morphe-patches/commit/3874790cf25768daa47e8f74a1bd344f92ff7e38))
* **YouTube - Disable auto feed refresh:** Search opens without the search query after going back to search results from a page opened after changing a search filter ([4a58f54](https://github.com/MorpheApp/morphe-patches/commit/4a58f5438da9d4de1983491e7b6954310d07d761))
* **YouTube - Disable auto feed refresh:** Tabs of the previous page stay on Home in older app versions ([f7dc56b](https://github.com/MorpheApp/morphe-patches/commit/f7dc56b80fd3b211871580e249866ed74f03c0a0))
* **YouTube - Disable auto feed refresh:** Toolbar buttons and tabs of the previous page stay when going back to a kept page ([71146a5](https://github.com/MorpheApp/morphe-patches/commit/71146a5d4babe7e14ba230ee48957770f32268fd))
* **YouTube - Disable layout updates:** Related videos overlay covers the seekbar in fullscreen ([9c0dc81](https://github.com/MorpheApp/morphe-patches/commit/9c0dc817c7f308c180df6b4dfb60213c103780d0))
* **YouTube - Disable layout updates:** Related videos overlay covers the seekbar in fullscreen also when layout updates are not disabled ([82a820a](https://github.com/MorpheApp/morphe-patches/commit/82a820afd30f8146fad26f8a028a2d73dd092f5d))
* **YouTube - Discord Rich Presence:** "Must call on the main thread" error when YouTube sets the playback state from a player thread ([235240c](https://github.com/MorpheApp/morphe-patches/commit/235240cac31021f4821abb99fc2582acaf9a61a2))
* **YouTube - Discord Rich Presence:** Discord login is not used if the Discord app is installed ([eaaa3cb](https://github.com/MorpheApp/morphe-patches/commit/eaaa3cbf40f10a0483ea49272fa854ba31da9adc))
* **YouTube - Downloads:** Add 'Export' video download mode with audio/language selection ([#6218](https://github.com/MorpheApp/morphe-patches/issues/6218)) ([ea3ba1b](https://github.com/MorpheApp/morphe-patches/commit/ea3ba1b8ca034ea32203770be79ab8913fdc9f39))
* **YouTube - Downloads:** Downloading recommended videos may not show export flyout m enu ([cf0efe8](https://github.com/MorpheApp/morphe-patches/commit/cf0efe86e71ab3e7d4c787b164c7b62121a1644b))
* **YouTube - Downloads:** Keep saved videos playable in regions with free offline downloads ([#6214](https://github.com/MorpheApp/morphe-patches/issues/6214)) ([eaf7df7](https://github.com/MorpheApp/morphe-patches/commit/eaf7df76a7ddcfd7437a67dce8fc0ae11d444c4d))
* **YouTube - Downloads:** Removing a video downloaded in-app downloads it again after the download mode is changed ([2742c56](https://github.com/MorpheApp/morphe-patches/commit/2742c56e4fac0d2fae3786936456bf8d746eb4ac))
* **YouTube - Downloads:** Saving a video fails on 21.35, and the audio of a saved Short is not in the video file ([f6e931a](https://github.com/MorpheApp/morphe-patches/commit/f6e931a1f8e552b69fc7492a043931fd7f2df12d))
* **YouTube - Feed card layout:** "Default" gives the cards of a newer A/B test the avatar glow instead of removing their blurred background, as the fade of the stock app ([bd2d775](https://github.com/MorpheApp/morphe-patches/commit/bd2d775481a805f49fbdf65983e46c4e5bc846c8))
* **YouTube - Feed card layout:** Back button closes the comments panel that the cards of the watch page open ([3fef181](https://github.com/MorpheApp/morphe-patches/commit/3fef181a24c8fe59df0948ff26319255050f569d))
* **YouTube - Feed card layout:** Cards that YouTube sends blend into the page with Interface ambient colors and the light theme in the default layout ([36e0d3b](https://github.com/MorpheApp/morphe-patches/commit/36e0d3bfd5cacae6b3905a08f9bf0fd2552dec74))
* **YouTube - Feed card layout:** Mixes converted to cards are drawn as videos, with the action buttons and without the background below the thumbnail ([722ca1c](https://github.com/MorpheApp/morphe-patches/commit/722ca1c58cefa8fba04eeb6801784b405e3ade18))
* **YouTube - Feed card layout:** Playlists below the player keep the classic layout ([391a158](https://github.com/MorpheApp/morphe-patches/commit/391a158b9e3706f875d29aa68d370ffdca4e9bd5))
* **YouTube - Feed card layout:** Title and action button icons of the converted cards, such as the related videos, are not bold like the cards of Home, and the card layouts keep the style of YouTube if YouTube changes it ([c53b240](https://github.com/MorpheApp/morphe-patches/commit/c53b240a5bb77713492f805c7cf4640d18ac1829))
* **YouTube - Feed view count:** Show the badge on a card that enters the list without a delay ([c8a47bf](https://github.com/MorpheApp/morphe-patches/commit/c8a47bfee484fac69e4cde4415b6d88ecb9eb38f))
* **YouTube - Feed view count:** View count badge is not shown on some videos of a playlist of songs ([8f17c5e](https://github.com/MorpheApp/morphe-patches/commit/8f17c5eec56da65cbbe8e8d211acc3b47004b75d))
* **YouTube - Feed view count:** View count badge of a row of a list that enters from the top is shown only once its title is shown ([5322d30](https://github.com/MorpheApp/morphe-patches/commit/5322d30f3075df525a47c6150c61ae899236849c))
* **YouTube - Force animations:** Closing a floating menu with an image decoded by the GPU shows a snapshot failure toast ([e6eb526](https://github.com/MorpheApp/morphe-patches/commit/e6eb526d2b0ceb607341eaf8fca3ed537d476166))
* **YouTube - Force animations:** Closing a glass floating menu shows a snapshot failure toast on Android 12 and 13 ([082a3d7](https://github.com/MorpheApp/morphe-patches/commit/082a3d7a1dfc3a1b6f11106cca75157e65efb5f9))
* **YouTube - Ghost mode:** Fix watch page and Shorts failing to load when requests are anonymized ([#6268](https://github.com/MorpheApp/morphe-patches/issues/6268)) ([2cc58a5](https://github.com/MorpheApp/morphe-patches/commit/2cc58a5141fb679f6ba78ce38db5b4b1dac6aa60))
* **YouTube - Ghost mode:** Save button of the Shorts player opens the account switcher instead of saving the video ([41fb3c1](https://github.com/MorpheApp/morphe-patches/commit/41fb3c1f6517bffe90813080a0f52299c70484e1))
* **YouTube - Glass menus:** Top edge of the glass of the list of the qualities moves while the list scrolls in landscape ([90846f5](https://github.com/MorpheApp/morphe-patches/commit/90846f5bb7722e854cadcd9788d00ec0885daa8c))
* **YouTube - Glass thumbnail badges:** Duration badge does not follow the thumbnail while a video is swiped to be removed from 'Watch later' ([6f6fa8e](https://github.com/MorpheApp/morphe-patches/commit/6f6fa8e8221a486d9069078834bb710b98f9b8e6))
* **YouTube - Glass thumbnail badges:** Duration badge of the videos of the watch history is not drawn as glass ([89e9f93](https://github.com/MorpheApp/morphe-patches/commit/89e9f937d273a4f64589865263be928055a742c8))
* **YouTube - Glass thumbnail badges:** View count badges lose their blur and outline while a channel opened from the home feed slides in ([af3ad1a](https://github.com/MorpheApp/morphe-patches/commit/af3ad1ae78a6b69bb782ddee46dd691474631ba6))
* **YouTube - GmsCore support:** Prevent duplicate Cast routes from Google Play services ([#5844](https://github.com/MorpheApp/morphe-patches/issues/5844)) ([dcce991](https://github.com/MorpheApp/morphe-patches/commit/dcce991b9306d0e300cf59918564ad3749f611b7))
* **YouTube - Hide ads:** History shelf of the You tab is hidden when it shows a playlist and "Hide YouTube Premium promotions" is on ([b3a2b23](https://github.com/MorpheApp/morphe-patches/commit/b3a2b2317f953772bc2474f156c15b014bf1437c))
* **YouTube - Hide ads:** Shelves of the You tab are hidden when "Hide YouTube Premium promotions" is on ([25f092e](https://github.com/MorpheApp/morphe-patches/commit/25f092e33ac872770e961eb9746805b90ba84124))
* **YouTube - Hide layout components:** "Hide filter bar in search results" does not hide the filter bar shown as the first item of the search results ([b43f554](https://github.com/MorpheApp/morphe-patches/commit/b43f5542ace65120ea4199338328303c65295a7d))
* **YouTube - Hide layout components:** "Hide members-only videos" hides all videos of the Downloads list when offline ([64b10b9](https://github.com/MorpheApp/morphe-patches/commit/64b10b90fa2ba1a60b59c1c97796fbb79ae74946)), closes [#5846](https://github.com/MorpheApp/morphe-patches/issues/5846)
* **YouTube - Hide layout components:** "Hide tap and hold gradient" does not hide the gradient when sliding to speed up ([#6283](https://github.com/MorpheApp/morphe-patches/issues/6283)) ([494187a](https://github.com/MorpheApp/morphe-patches/commit/494187a379b2700f02f4d791ce5d5c611dd1daad))
* **YouTube - Hide layout components:** "Hide timed reactions" does not hide the new live chat reactions button ([08f89eb](https://github.com/MorpheApp/morphe-patches/commit/08f89eb0b4b0b7fbee346316eb4cb53a4fcf32f7))
* **YouTube - Hide layout components:** "Sanitize video subtitle" does not hide the 'AI' label ([5ca4827](https://github.com/MorpheApp/morphe-patches/commit/5ca4827361891b0f6924b91376cc8d87af808f13))
* **YouTube - Hide layout components:** Explore menu items shown as tabs at the top of Home are not hidden, and add "Hide Posts menu" setting ([92e6ea6](https://github.com/MorpheApp/morphe-patches/commit/92e6ea6791eee55ee611f79b5e6579fb02aab5cc))
* **YouTube - Hide layout components:** Hide the 'Members-only' videos shelf of the channel home tab ([f3b705a](https://github.com/MorpheApp/morphe-patches/commit/f3b705a4e2638043b9bc272b96da1de67db4da44))
* **YouTube - Hide layout components:** Members-only videos, movies shelves and YouTube Premium shelves are not hidden in the Home feed ([7918e67](https://github.com/MorpheApp/morphe-patches/commit/7918e67b5dd60cc2d19cdf8197c9850e8ec6aeb8))
* **YouTube - Hide Shorts components:** Pulling down on the first Short loads new Shorts when "Disable vertical swiping" is on ([#6171](https://github.com/MorpheApp/morphe-patches/issues/6171)) ([50ec7c2](https://github.com/MorpheApp/morphe-patches/commit/50ec7c2f0a831eff25495f087b973b71b1d0c4ea))
* **YouTube - Hide status bar:** Empty bar above the top bars on 21.49+ when the window is kept below the status bar ([103ad6f](https://github.com/MorpheApp/morphe-patches/commit/103ad6f28916f1f3b2eefb5ee0e0ed0b4e143838))
* **YouTube - Hide status bar:** Gradient at the top of the 'You' tab is missing ([3aa5fe7](https://github.com/MorpheApp/morphe-patches/commit/3aa5fe7c75d92bb32673481d7c9fcb6216ffdb89))
* **YouTube - Hide status bar:** Larger black bar above the Shorts player ([e837957](https://github.com/MorpheApp/morphe-patches/commit/e83795719d8179a2441f1bfc904b03fd9e158647))
* **YouTube - Hide status bar:** Remove "Fix status bar covering the top bars" setting and always keep the status bar from covering the top bars ([e5c1590](https://github.com/MorpheApp/morphe-patches/commit/e5c1590371010eee4c6b7ec28578bcf0393e794b))
* **YouTube - Hide status bar:** Status bar background keeps the height of the whole status bar on 21.49+ when the window is kept below the status bar ([b4933d0](https://github.com/MorpheApp/morphe-patches/commit/b4933d07a6f04a33c5ee2b3f311ca6a7b754da1d))
* **YouTube - Hide status bar:** Top bars leave an empty bar on 21.49+ when the device keeps the window below the status bar ([6aba1e1](https://github.com/MorpheApp/morphe-patches/commit/6aba1e11c6510692e64b7f4ea530d853cd17ef39))
* **YouTube - Hide status bar:** Top buttons of the player overlay move down after leaving fullscreen on devices with a display cutout ([c3eafdb](https://github.com/MorpheApp/morphe-patches/commit/c3eafdb884913bc5323c8294ca81a7f4a1135b1e))
* **YouTube - Hide video action buttons:** "Hide Download button" and "Hide Thanks button" don't hide the buttons that YouTube sends without an icon name ([13f4d09](https://github.com/MorpheApp/morphe-patches/commit/13f4d091e83dbd97e2eefc2d97e65a683a19c73c))
* **YouTube - Hold gesture:** Keep the speed badge at the same height in landscape ([#5969](https://github.com/MorpheApp/morphe-patches/issues/5969)) ([2242c28](https://github.com/MorpheApp/morphe-patches/commit/2242c286e081b6429d2bdac48317570612f803ab))
* **YouTube - Interface ambient colors:** Cards are cut between glowing and dark while a playlist slides in ([09d7ae4](https://github.com/MorpheApp/morphe-patches/commit/09d7ae483f33159dc2eca79f9bf86a7ce3865d2b))
* **YouTube - Interface ambient colors:** Fade the status bar glow while the search page slides in and out ([78381d6](https://github.com/MorpheApp/morphe-patches/commit/78381d62ec984fcaf0f2502c260f3ccf65509072))
* **YouTube - Interface ambient colors:** Home feed cards lose their tint while a channel opened from them slides in ([676229a](https://github.com/MorpheApp/morphe-patches/commit/676229a637078b465e6a06dfeeb102de1b2bfaa1))
* **YouTube - Interface ambient colors:** Home feed cards show their blurred thumbnail while a channel opened from them slides in ([4dae631](https://github.com/MorpheApp/morphe-patches/commit/4dae631d64eecb995c87bc71772c097fe1032b0c))
* **YouTube - Interface ambient colors:** Image of the empty subscriptions feed does not glow ([b49956b](https://github.com/MorpheApp/morphe-patches/commit/b49956bd565992c20b097573a109aa15299067ef))
* **YouTube - Interface ambient colors:** Keep the avatar glow of the cards hidden while the feed scrolls ([e8a9637](https://github.com/MorpheApp/morphe-patches/commit/e8a96373527500d91db6c2d981c87ebae3cfd355))
* **YouTube - Interface ambient colors:** Notifications do not glow with the colors of the home feed ([33ed227](https://github.com/MorpheApp/morphe-patches/commit/33ed2273b6f18a8aa9fd56af99c2fd146a447133))
* **YouTube - Interface ambient colors:** Part of the subscriptions feed turns black when the notifications tab is opened ([6ac22ad](https://github.com/MorpheApp/morphe-patches/commit/6ac22ada176132a8b1fea24d72fcc2fe69b2bc3f))
* **YouTube - Interface ambient colors:** Search bar of the home feed is black and the status bar of the 'You' tab is transparent while scrolling ([104c1a3](https://github.com/MorpheApp/morphe-patches/commit/104c1a3cb761e2ca33be43ae24b0ca21f11e6168))
* **YouTube - Interface ambient colors:** Search page opened from the home feed loses its glow when the app returns from the background ([0222938](https://github.com/MorpheApp/morphe-patches/commit/0222938271a5cacc8eec22100c72b785727426ff))
* **YouTube - Interface ambient colors:** Search pages and 'You' tab do not glow with the colors of the home feed ([6251691](https://github.com/MorpheApp/morphe-patches/commit/625169143150294d51914376c3d2852a9ac1b191))
* **YouTube - Interface ambient colors:** Status bar glow jumps to the colors of the last channel when a channel is opened from the home feed ([5fe8d22](https://github.com/MorpheApp/morphe-patches/commit/5fe8d22d0fb698f0ba701870ed3302efd3295fbc))
* **YouTube - Interface ambient colors:** Status bar is partly black while going back from a channel ([c55140a](https://github.com/MorpheApp/morphe-patches/commit/c55140acd24f8154f412f1d800ccb121072bfc50))
* **YouTube - Interface ambient colors:** Tabs bar of a channel shows a card of the home feed while going back with a gesture ([e219621](https://github.com/MorpheApp/morphe-patches/commit/e2196214a99dd939efd1b28bab0c59d2c3fe8cf0))
* **YouTube - Keyword content filter:** Videos are not hidden by handle keywords on Home and Subscriptions ([#6309](https://github.com/MorpheApp/morphe-patches/issues/6309)) ([f968580](https://github.com/MorpheApp/morphe-patches/commit/f9685808950f95038e48ba6dab1d2473d87368ad))
* **YouTube - Litho filter:** Filtered feed items sometimes leave a gap twice as tall as the spacing between items ([#5877](https://github.com/MorpheApp/morphe-patches/issues/5877)) ([397dddc](https://github.com/MorpheApp/morphe-patches/commit/397dddc71dd6024e986593c3d3227d7e07e9d1bd))
* **YouTube - Litho filter:** Hidden elements whose root is a template leave a gap in the feed ([#5947](https://github.com/MorpheApp/morphe-patches/issues/5947)) ([ca763b4](https://github.com/MorpheApp/morphe-patches/commit/ca763b40ad5738151cb31a5ff8a0ab3667ba63d6))
* **YouTube - Litho filter:** Supersede the scroll position restore of the search results and feeds by keeping their pages when going back to them ([e6a45ad](https://github.com/MorpheApp/morphe-patches/commit/e6a45ad0b432c465a5755950a29059a8b3588f95))
* **YouTube - Litho filter:** Top bar and search bar of a page opened from Home, Subscriptions or the search results are behind the status bar on Android 10 and lower ([8a40de0](https://github.com/MorpheApp/morphe-patches/commit/8a40de0174bb859fe833efd50f39df7ffab5c66c))
* **YouTube - Mark as watched:** Video stays near its start in Continue watching ([#5925](https://github.com/MorpheApp/morphe-patches/issues/5925)) ([8211177](https://github.com/MorpheApp/morphe-patches/commit/82111777683da6c915a0dd39576b7d8d5326dfdc))
* **YouTube - Miniplayer:** A video opened from a thumbnail flashes a small black box and a gray layer with the minimal miniplayer ([3f83aa7](https://github.com/MorpheApp/morphe-patches/commit/3f83aa7fbc4f54e2761a61bf75a03ff5f76fb6e1))
* **YouTube - Miniplayer:** Buttons and texts of the minimal miniplayer fade in as soon as the player starts sliding down, instead of from halfway ([e59e899](https://github.com/MorpheApp/morphe-patches/commit/e59e89927ec00d90d0bf4fdc2712f8cce653e862))
* **YouTube - Miniplayer:** Description, buttons and comments of a tablet in landscape cannot be tapped after the minimal miniplayer is expanded ([7983c24](https://github.com/MorpheApp/morphe-patches/commit/7983c24ed6e5b1c53903941065b087131fdb5e86))
* **YouTube - Miniplayer:** Docked minimal bar stops above the bottom of the screen with "Hide navigation bar" ([0c518f8](https://github.com/MorpheApp/morphe-patches/commit/0c518f882284e211c1563996f963f36bbf1a0496))
* **YouTube - Miniplayer:** Docked minimal miniplayer continued on startup is not docked ([06911a9](https://github.com/MorpheApp/morphe-patches/commit/06911a91d640294673f1907004234245821347ad))
* **YouTube - Miniplayer:** Glass of the minimal bar stays at the place of the bar while the player expands after a tap ([21a2d8b](https://github.com/MorpheApp/morphe-patches/commit/21a2d8b656354c3b6d9f3f697226babe2eed904f))
* **YouTube - Miniplayer:** Minimal bar miniplayer leaves an empty space above the keyboard while a snackbar is shown behind it ([fd31dca](https://github.com/MorpheApp/morphe-patches/commit/fd31dca97c2b97bbef47bc33d423fb7ce385c105))
* **YouTube - Miniplayer:** Minimal bar miniplayer stops above the bottom of the screen when the navigation bar hides while scrolling ([50d3b85](https://github.com/MorpheApp/morphe-patches/commit/50d3b8581c6ecbce05a3863ae39ae2ac8eda0d32))
* **YouTube - Miniplayer:** Place the minimal bar for the new window after a rotation ([165cd62](https://github.com/MorpheApp/morphe-patches/commit/165cd62b1e5721bb9775019282aef74cc6ea69aa))
* **YouTube - Miniplayer:** Progress bar of the minimal miniplayer appears at once instead of fading in when the player is minimized ([d8882a6](https://github.com/MorpheApp/morphe-patches/commit/d8882a6c14807f21c7b6fdd69191c579ea82a7ac))
* **YouTube - Miniplayer:** Title and channel of the glass minimal miniplayer jump to the left when the player becomes the bar after a slide ([05564a9](https://github.com/MorpheApp/morphe-patches/commit/05564a9373b431862c447614b662d7d1f3890abc))
* **YouTube - Miniplayer:** Video behind the minimal miniplayer follows the finger when the page is touched while the player is still sliding down to it ([ecfbbd7](https://github.com/MorpheApp/morphe-patches/commit/ecfbbd7fdc71975f0d3a3ed2c3b53cddbc523f96))
* **YouTube - Mute button:** Native YouTube mute button is shown when the Morphe mute button is off ([e89c4ac](https://github.com/MorpheApp/morphe-patches/commit/e89c4aca1bd995e564a1887eca0cd186e1d4d550))
* **YouTube - Navigation bar:** App crashes at launch when YouTube chooses the toolbar Companion button ([22f688f](https://github.com/MorpheApp/morphe-patches/commit/22f688f081410fa07f0f339c22a042ef936edfd4))
* **YouTube - Navigation bar:** Back arrow of the search does nothing when the search is opened from the wide search bar with the toolbar search button hidden ([64515f8](https://github.com/MorpheApp/morphe-patches/commit/64515f85e7412643c11523e3a3c1725a4f61ec40))
* **YouTube - Navigation bar:** Channel list of the subscriptions on tablets ends above the navigation bar, leaving an empty band beside it ([ac23f9a](https://github.com/MorpheApp/morphe-patches/commit/ac23f9aa48f0e2888b471e5afbb26060093d323f))
* **YouTube - Navigation bar:** Empty band above the navigation bar on the search results after going back from the comments of a video ([92d2c37](https://github.com/MorpheApp/morphe-patches/commit/92d2c37ce5b9337ee1160150672c68fb99a3f77c))
* **YouTube - Navigation bar:** Feed stops above the glass navigation bar after closing the comments and the player ([35625ce](https://github.com/MorpheApp/morphe-patches/commit/35625ce1f374049910291b8e0f704c798ad1b5c7))
* **YouTube - Navigation bar:** Glass navigation bar ignores its size settings and fills the screen width at some densities ([f34add3](https://github.com/MorpheApp/morphe-patches/commit/f34add33bcb5d3e6093ea9d94cd2f1f9345a9e52))
* **YouTube - Navigation bar:** Glass navigation bar loses its blur after it auto-hides on scroll ([1447544](https://github.com/MorpheApp/morphe-patches/commit/14475448e9dd2b70d09e6f61fafd60e08e592b1a))
* **YouTube - Navigation bar:** Glass navigation bar skips frames while it slides back in after the search ([c81e5bd](https://github.com/MorpheApp/morphe-patches/commit/c81e5bdbb09b73770a278ad7dcf74ba80a754bf0))
* **YouTube - Navigation bar:** Keep the inline player in place while the bar slides on scroll ([b7b5816](https://github.com/MorpheApp/morphe-patches/commit/b7b5816358d4cdd85aee3a9cd542fc134605a8c2)), closes [#6345](https://github.com/MorpheApp/morphe-patches/issues/6345)
* **YouTube - Navigation bar:** Remove "Disable navigation buttons without labels" setting and always show the navigation buttons with labels ([ed25167](https://github.com/MorpheApp/morphe-patches/commit/ed251671efaf89d34828a4d4ee4ca2f2f79e40cc))
* **YouTube - Navigation bar:** Selected button indicator of the glass navigation bar cuts a long label with its round corners ([919b5bf](https://github.com/MorpheApp/morphe-patches/commit/919b5bfc3336e4a053c56e9c84ef78cfad9ada67))
* **YouTube - Navigation bar:** Touch feedback of the glass navigation bar overflows the capsule ([d387f7a](https://github.com/MorpheApp/morphe-patches/commit/d387f7abce645c1a9eef6c11f8d378bdde8a0f75))
* **YouTube - Open channel of live avatar:** Live avatar of the channel bar of the watch page opens the live video ([852e447](https://github.com/MorpheApp/morphe-patches/commit/852e4476544aaaf33090e120634e019c2ae0a051))
* **YouTube - Open channel of live avatar:** Live avatar opens the live video in landscape on tablets ([69c1f00](https://github.com/MorpheApp/morphe-patches/commit/69c1f00a4989d1c472cf379cd11e43a83303a824))
* **YouTube - Playback speed:** "isPlaybackRateSelectorMenuVisible failure" error when opening the speed menu in a resizable window ([810187f](https://github.com/MorpheApp/morphe-patches/commit/810187fe70627ffb0be521e53fa1fbb61db8025a))
* **YouTube - Player icon style:** Apply styles to the play button on all targets ([#6157](https://github.com/MorpheApp/morphe-patches/issues/6157)) ([a1d4f86](https://github.com/MorpheApp/morphe-patches/commit/a1d4f869e57e07d0f285d71c5e7b579676bd2f18))
* **YouTube - Playlist cleanup:** Clean up the liked videos ([4e902b7](https://github.com/MorpheApp/morphe-patches/commit/4e902b7987e1e389f9af43916381632c713c17b5))
* **YouTube - Playlist cleanup:** Use generated view IDs for radio groups and guard number label ([df6aec4](https://github.com/MorpheApp/morphe-patches/commit/df6aec40325d0aa4b38e31c03aecde2362219daf))
* **YouTube - Remove background playback restrictions:** Paused video resumes after the screen is unlocked when the decoder fails to start again ([99b7584](https://github.com/MorpheApp/morphe-patches/commit/99b758461f6dcb4c0c17c681b5748c2675246bba))
* **YouTube - Remove background playback restrictions:** Video resumes after the screen is unlocked ([51cab6e](https://github.com/MorpheApp/morphe-patches/commit/51cab6eb58020c00ba375acf374f8bc034f539e2))
* **YouTube - Settings:** Match Morphe settings titles, dividers and icons to the app settings ([#6038](https://github.com/MorpheApp/morphe-patches/issues/6038)) ([898f690](https://github.com/MorpheApp/morphe-patches/commit/898f6907cc969270b618e7d51479b35160bc6dbe))
* **YouTube - Settings:** Match the native spacing under section titles ([98fb358](https://github.com/MorpheApp/morphe-patches/commit/98fb3581d0251c58b45c6dae8422d585599f620e))
* **YouTube - Settings:** Morphe section titles use a different font than the YouTube settings on 21.45+ ([#5904](https://github.com/MorpheApp/morphe-patches/issues/5904)) ([0e1c731](https://github.com/MorpheApp/morphe-patches/commit/0e1c7313795bd2a813a51700ba264d021f3814be))
* **YouTube - Settings:** Remove extra space above the section divider ([2a4f579](https://github.com/MorpheApp/morphe-patches/commit/2a4f5799cbf40159220569a272a98e85e7ff453f))
* **YouTube - Settings:** Restore missing menu icons, use more app icons ([4c82956](https://github.com/MorpheApp/morphe-patches/commit/4c82956c32bf9003ebf2315f5424af47cd04b6a5))
* **YouTube - Shorts action buttons:** Buttons are hidden when the stock action buttons are hidden ([01a086d](https://github.com/MorpheApp/morphe-patches/commit/01a086de4094e644ab505d2bd74fea1145d2b749))
* **YouTube - Shorts action buttons:** Buttons grow or disappear after liking a Short with a like animation ([b45011d](https://github.com/MorpheApp/morphe-patches/commit/b45011d070baf05afbc1c27766261c3318a20ed5))
* **YouTube - Shorts action buttons:** Buttons stay on screen with the clear screen on ([50616c2](https://github.com/MorpheApp/morphe-patches/commit/50616c2418354bd31e268392973586d6858a69b2))
* **YouTube - Shorts action buttons:** Download button still shows when the patch is excluded ([492e4fd](https://github.com/MorpheApp/morphe-patches/commit/492e4fda9df4b33b24688f1b645d249f6c866243))
* **YouTube - SponsorBlock:** Keep the skip button above the player buttons on all screens ([cfa5812](https://github.com/MorpheApp/morphe-patches/commit/cfa5812de2a5576d5fb466cf5d3642925f79c37c))
* **YouTube - Spoof video streams:** Log the layout of SABR request bodies that cannot be read ([d42450a](https://github.com/MorpheApp/morphe-patches/commit/d42450a1526f82874eee39ab015a55876f1588b4))
* **YouTube - Theme:** Feed cards blend into the page with the app default light theme color on 21.44+ ([434b03c](https://github.com/MorpheApp/morphe-patches/commit/434b03c766e04f82cf8b55c0d39ef75ddf420ecb))
* **YouTube - Theme:** Feed cards that YouTube sends blend into the page with the default white light theme on 21.44+ ([df8002d](https://github.com/MorpheApp/morphe-patches/commit/df8002de49900fbf69db244e481c862d6ae76d0e))
* **YouTube - Theme:** Gradient at the top of the 'You' tab is hidden behind the top bar ([ed6e137](https://github.com/MorpheApp/morphe-patches/commit/ed6e137924e8bf93771b4c88afcd885cd11dabc9))
* **YouTube - Theme:** Previous page shows through the top bar and the tabs bar of a channel page while the channel page opens ([adf3392](https://github.com/MorpheApp/morphe-patches/commit/adf33928408f23cf210fd3cbde92ccf221b9a94d))
* **YouTube - Theme:** Status bar is dimmed with translucent black above the top bar of the home feed ([98fe55c](https://github.com/MorpheApp/morphe-patches/commit/98fe55ced28fab9ac8f8e9a65c3c1e26ac353b69))
* **YouTube - Translate posts:** Translate and Download image items shown in the player settings menu after a post menu ([73a68a5](https://github.com/MorpheApp/morphe-patches/commit/73a68a546fded5d25966b98211dba3d404b08ffb))
* **YouTube - Video bookmarks:** Video tapped in All bookmarks plays from the beginning instead of its bookmark ([8f57e69](https://github.com/MorpheApp/morphe-patches/commit/8f57e69e61c297462c18e50069b612cb1e5dedc8))
* **YouTube - Video quality:** "Open Advanced quality menu" still opening the quick quality menu ([3eee9b5](https://github.com/MorpheApp/morphe-patches/commit/3eee9b59a110688489fa08f142fc5daad5e260a7))
* **YouTube / YouTube Music - Glass menus:** Error logged on Samsung devices without the window blur flag ([8455ea4](https://github.com/MorpheApp/morphe-patches/commit/8455ea459fb188d58fc63bc2593671bdd633fed4))
* **YouTube / YouTube Music - Glass menus:** Wide buttons of the sheets have no background ([86d624d](https://github.com/MorpheApp/morphe-patches/commit/86d624d76e7b53c212e70c203676805d102c27ac))
* **YouTube Music - Android Auto:** Slow first request after boot returns nothing ([#6138](https://github.com/MorpheApp/morphe-patches/issues/6138)) ([68afacc](https://github.com/MorpheApp/morphe-patches/commit/68afacce882833d97980571a966c2c23799cc8d7))
* **YouTube Music - Animated artwork:** Add artwork brightness setting, add embedded webview login ([#5984](https://github.com/MorpheApp/morphe-patches/issues/5984)) ([ef38f14](https://github.com/MorpheApp/morphe-patches/commit/ef38f14cd1c172c87bb5f9a630b52fa5fc62d3e6))
* **YouTube Music - Animated artwork:** Spotify Canvas appears on podcast episodes ([#6347](https://github.com/MorpheApp/morphe-patches/issues/6347)) ([18b0477](https://github.com/MorpheApp/morphe-patches/commit/18b0477a5d3141172537db3cefed6493031f5f5b))
* **YouTube Music - Animated artwork:** Spotify Canvas fails to show with an error about TextureView foreground drawable ([a886d71](https://github.com/MorpheApp/morphe-patches/commit/a886d71342f000af26dae23069214e1ec5e340dd))
* **YouTube Music - Crossfade:** Pause no longer fades out after a song crossfades into the next one ([#5883](https://github.com/MorpheApp/morphe-patches/issues/5883)) ([0cddc67](https://github.com/MorpheApp/morphe-patches/commit/0cddc67f5a5a7fb3a7e5e9a588a00b1a2a9beecf))
* **YouTube Music - Glass Miniplayer:** Button alignment ([#6236](https://github.com/MorpheApp/morphe-patches/issues/6236)) ([c245749](https://github.com/MorpheApp/morphe-patches/commit/c245749a0ed78ffe138f3a5a8d47edb6ef160c49))
* **YouTube Music - Jam queue sharing:** App crashes at startup with `9.49.51` ([9d5a3ee](https://github.com/MorpheApp/morphe-patches/commit/9d5a3ee8472f706efdfd1d2d94b7006e245a5d8c))
* **YouTube Music - Lyrics:** Fix AI reasoning effort selector, timeouts, and error feedback ([#5960](https://github.com/MorpheApp/morphe-patches/issues/5960)) ([2b049db](https://github.com/MorpheApp/morphe-patches/commit/2b049db833e9372f2440a7aea2f53a4bc11108f8))
* **YouTube Music - Lyrics:** Open lyrics when the Lyrics button is scrolled off-screen ([#6307](https://github.com/MorpheApp/morphe-patches/issues/6307)) ([240d291](https://github.com/MorpheApp/morphe-patches/commit/240d291843d0da8b56ad474030b434ceb5811c7d))
* **YouTube Music - Navigation bar:** Glass navigation bar selected button, touch feedback, width and corners ([#6102](https://github.com/MorpheApp/morphe-patches/issues/6102)) ([611263e](https://github.com/MorpheApp/morphe-patches/commit/611263e4165f2d5640246ca24b3d084f5a303fab))
* **YouTube Music - Play album songs:** Tracks after the 25th of an album play the first track instead ([#5848](https://github.com/MorpheApp/morphe-patches/issues/5848)) ([a31fa19](https://github.com/MorpheApp/morphe-patches/commit/a31fa19cc3f526b81563dd8148dc557e143d6124))
* **YouTube Music - Remember shuffle state:** "Play next" or "Add to queue" reshuffles the queue ([#5944](https://github.com/MorpheApp/morphe-patches/issues/5944)) ([8b1dceb](https://github.com/MorpheApp/morphe-patches/commit/8b1dceb4d88ddb5a2d5379573ef2737e636c3b89))
* **YouTube Music - Remember shuffle state:** Queue is not shuffled after restarting the app ([fb31de8](https://github.com/MorpheApp/morphe-patches/commit/fb31de822e7d9d2ad60e58ff2505280538f72e64))
* **YouTube Music - Remember shuffle state:** Shuffle is not applied when playing from a playlist page ([5a0e0b7](https://github.com/MorpheApp/morphe-patches/commit/5a0e0b7bc354a3fb2914ac1fdddc3b6003a00e61))
* **YouTube Music - Settings:** Match the native settings list when menu icons are off ([#6044](https://github.com/MorpheApp/morphe-patches/issues/6044)) ([db1e539](https://github.com/MorpheApp/morphe-patches/commit/db1e5391facb68d69a5c6c7098cfa201a8126ac4))
* **YouTube Music - Smart Downloads:** Do not save the next song's title on the previous song after a skip ([#6291](https://github.com/MorpheApp/morphe-patches/issues/6291)) ([551ae32](https://github.com/MorpheApp/morphe-patches/commit/551ae32cd9240249f9ae6c7aeaefd663131fcf43))
* **YouTube Music - Smart Loudness Control:** Restore original Song Volume Boost behavior ([#5967](https://github.com/MorpheApp/morphe-patches/issues/5967)) ([10ca788](https://github.com/MorpheApp/morphe-patches/commit/10ca78871d7a024055889e39bbd6d8c7898ffdea))
* **YouTube Music - SponsorBlock:** Show segments over the played part and in the miniplayer ([#6377](https://github.com/MorpheApp/morphe-patches/issues/6377)) ([cd41691](https://github.com/MorpheApp/morphe-patches/commit/cd4169119ff1bb08534dc83310f5ebc2549848f6))
* **YouTube Music - Spoof video streams:** Change default spoof client to TV ([bd0b0bc](https://github.com/MorpheApp/morphe-patches/commit/bd0b0bc5a5ea335aa95eb1395f431dee860deee6))
* **YouTube Music - Third-party lyrics:** Correction of SpicyLyrics provider name ([#6064](https://github.com/MorpheApp/morphe-patches/issues/6064)) ([4aad86d](https://github.com/MorpheApp/morphe-patches/commit/4aad86d2f2e44b7691143ffea411aed9eda75db2))
* **YouTube Music - Third-party lyrics:** Keep translate-only and romanize-only mode on after a track with nothing to convert ([#6259](https://github.com/MorpheApp/morphe-patches/issues/6259)) ([05a8cba](https://github.com/MorpheApp/morphe-patches/commit/05a8cbaee6858adec6c3c34da77f068e66c8c4d6))
* **YouTube Music - Third-party lyrics:** minor bugs fix ([#6316](https://github.com/MorpheApp/morphe-patches/issues/6316)) ([c6da2e8](https://github.com/MorpheApp/morphe-patches/commit/c6da2e87e699351388aeb74371cf13f2c916c8c1))
* **YouTube Music - Third-party lyrics:** Provider compliance, Thai fix ([#5757](https://github.com/MorpheApp/morphe-patches/issues/5757)) ([ce4ec18](https://github.com/MorpheApp/morphe-patches/commit/ce4ec18a764717d02cdc04f5f6ab0040e5fdbc15))
* **YouTube Music - Third-party lyrics:** Providers fail on devices that format digits with non ASCII characters ([#6193](https://github.com/MorpheApp/morphe-patches/issues/6193)) ([cb88b58](https://github.com/MorpheApp/morphe-patches/commit/cb88b58353074d8fdc723129be4923dbff8853f3))
* **YouTube Music - Third-party lyrics:** Smooth secondary vocal transitions and synchronize tap-to-seek playback ([#6343](https://github.com/MorpheApp/morphe-patches/issues/6343)) ([14c3d14](https://github.com/MorpheApp/morphe-patches/commit/14c3d144285528051d7c4c02cfe96a7c68516594))
* **YouTube Music - Third-party lyrics:** Stop the lyrics panel ticker while the app is in the background ([#6257](https://github.com/MorpheApp/morphe-patches/issues/6257)) ([17d9379](https://github.com/MorpheApp/morphe-patches/commit/17d93790bd031b75ba480866c5f4e32a54e9e078))
* **YouTube Music - Third-party lyrics:** Temporary offset hint no longer covers the lyrics buttons ([fbe940d](https://github.com/MorpheApp/morphe-patches/commit/fbe940d0742a6874cb02bfa877fc88814af46887))
* **YouTube Music- Glass Navigation Bar:** Button spacing ignored when merged is on ([#6256](https://github.com/MorpheApp/morphe-patches/issues/6256)) ([1305661](https://github.com/MorpheApp/morphe-patches/commit/130566138671c1d75ec719d50581ce636d85e995))
* **YouTube:** "Search bar was not closed" error when search results are kept hidden under another page ([0353d65](https://github.com/MorpheApp/morphe-patches/commit/0353d65d73b388645e53a271e3eb4de0b197e973))
* **YouTube:** App can crash when the element config enables RenderNext for elements styled with CSS ([8d12c51](https://github.com/MorpheApp/morphe-patches/commit/8d12c51a67fb59eaf1f0646d2a97c249dce441e4))
* **YouTube:** App crashes after a restart with "Invalid CSSValue type" on 21.46+ ([#6126](https://github.com/MorpheApp/morphe-patches/issues/6126)) ([85486cc](https://github.com/MorpheApp/morphe-patches/commit/85486cc6755ba98e5ced10729d95f0e09e07a6b6))
* **YouTube:** Background audio is muted on Android 17 after another activity of the app was opened ([6465423](https://github.com/MorpheApp/morphe-patches/commit/6465423bfc0dc028724d5c2e1ca07cb3ef64b55e))
* **YouTube:** Feed thumbnail badges are missing on the cards whose title shows the DeArrow icon, such as the rows of a playlist of videos of the same channels ([ad181be](https://github.com/MorpheApp/morphe-patches/commit/ad181be7756b8b000fba775c4c03973bd7ce6c39))
* **YouTube:** Feed thumbnail like count overlaps the duration on the rows of a playlist ([#5852](https://github.com/MorpheApp/morphe-patches/issues/5852)) ([38f3795](https://github.com/MorpheApp/morphe-patches/commit/38f3795b4fe22702ef002df39c7111dff774ad8c))
* **YouTube:** Player buttons can hide or move with the fullscreen button of another player layout ([08e113c](https://github.com/MorpheApp/morphe-patches/commit/08e113ca21ee83875495c694cdaa250801c2d1f6))
* **YouTube:** Player menu items added by Morphe, such as "Video effects", are missing in the menu of downloaded videos ([d9ff30f](https://github.com/MorpheApp/morphe-patches/commit/d9ff30f3545470afc180bfbd40781ca9e9fd1b63))
* **YouTube:** Remove the patch that disables RenderNext ([#6355](https://github.com/MorpheApp/morphe-patches/issues/6355)) ([8c62f48](https://github.com/MorpheApp/morphe-patches/commit/8c62f488600efc7bf5555ee803239b35def60ef4))
* **YouTube:** Search bar is not focused when the app is opened from the Search shortcut ([#5895](https://github.com/MorpheApp/morphe-patches/issues/5895)) ([69a294c](https://github.com/MorpheApp/morphe-patches/commit/69a294c314532d6bc0468a601c05fbed25f9331f))
* **YouTube:** Stock mute button is not spaced like the other player buttons ([5adcb8f](https://github.com/MorpheApp/morphe-patches/commit/5adcb8fbcec0e2a4bfad56b731786858788836d5))
* **YouTube:** Tinted icons change the shared state of their resource ([4150043](https://github.com/MorpheApp/morphe-patches/commit/41500434e925bf6250c5560ead0181e74a8f839a))

### 🚀 Updated App Support

* **Reddit:** Add experimental support for `2026.50.0` ([adb6ddb](https://github.com/MorpheApp/morphe-patches/commit/adb6ddb50e4179c235bd42b9059ce871c4b97e6b))
* **YouTube Music:** Add experimental support for `9.49.51` ([8f2564a](https://github.com/MorpheApp/morphe-patches/commit/8f2564a71c248810492002dedcf0ab3d7422e81b))
* **YouTube Music:** Add experimental support for `9.50.51` ([9582b5d](https://github.com/MorpheApp/morphe-patches/commit/9582b5d3aa61b64e43b2f32c0da341402a9abd6f))
* **YouTube:** Add experimental support for `21.49.124` ([82a7124](https://github.com/MorpheApp/morphe-patches/commit/82a7124bc2e64304a4b5b4241085df2f3b7e5caa))

## [3.0.153](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.153) (2026-12-13)

<!-- liquid-glass: V12.19.1 -->
<!-- upstream: v2.5.0 -->

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Shorts top bar circles are 38dp, the same size as the Shorts action button circles

## [3.0.151](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.151) (2026-12-13)

<!-- liquid-glass: V12.19 -->
<!-- upstream: v2.5.0 -->

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Glass circles behind the search and more buttons at the top of Shorts

## [3.0.149](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.149) (2026-12-12)

<!-- upstream: v2.5.0 -->

Rebuilt on official Morphe Patches v2.5.0 with no Liquid Glass changes.

## [3.0.147](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.147) (2026-12-12)

<!-- upstream: v2.5.0 -->

Rebuilt on official Morphe Patches v2.5.0 with no Liquid Glass changes.

## [3.0.145](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.145) (2026-12-12)

<!-- liquid-glass: V12.18 -->
<!-- upstream: v2.5.0 -->

### ✨ New Features

* **YouTube - Liquid Glass menus:** Crisper glass edge: a thin light rim lit from above, brightest along the top edge, with a soft glow just inside

## [3.0.143](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.143) (2026-12-12)

<!-- liquid-glass: V12.17 -->
<!-- upstream: v2.5.0 -->

### ✨ New Features

* **YouTube - Liquid Glass menus:** Livelier glass: colors behind the menu are slightly more vivid and the curved edge splits light into a faint rainbow fringe

## [3.0.141](https://github.com/Koranoob1/liquid-glass-navigation/releases/tag/v3.0.141) (2026-12-12)

<!-- liquid-glass: V12.16 V12.15 V12.14.1 V12.14 V12.13 V12.12.8 V12.11 V12.10 -->
<!-- upstream: v2.5.0 -->

### ✨ New Features

* Show the Liquid Glass and official Morphe Patches changes in the Morphe Manager changelog

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Soft highlight at the touch point while a tab is pressed, which follows the dragged selection and fades out on release

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Add "Shorts video glass" setting in the Liquid Glass settings performance panel (on by default, applies after restart)

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Copy the Shorts video for the button glass 10 times a second instead of 15 to reduce load

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Shorts action buttons refract the playing video (Android 13+, small downscaled copy on a background thread, pauses with battery saver, heat or repeated failures)

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Selected tab is frosted at rest and becomes clear and larger while pressed

### 🐛 Bug Fixes

* **YouTube - Liquid Glass buttons:** Shorts press effect stays inside the glass circle and is no longer cut off at the top

### ✨ New Features

* **YouTube - Liquid Glass buttons:** Glass circles on Shorts image posts

### ✨ New Features

* **YouTube - Liquid Glass navigation:** Static glass navigation bar on the Shorts player

### 🐛 Bug Fixes

* **YouTube - Liquid Glass navigation:** Navigation bar no longer turns dark or grey while the mini player is shown

Official Morphe Patches 2.5.0:

### ✨ New Features

* Enable glass blur on Android 12 and 13 ([#5688](https://github.com/MorpheApp/morphe-patches/issues/5688)) ([78f3164](https://github.com/MorpheApp/morphe-patches/commit/78f3164dbaec638f9423a4f0f3d00eea8937a6b9))
* **Reddit - AutoModerator comments:** Also hide bot and pinned moderator comments ([#5364](https://github.com/MorpheApp/morphe-patches/issues/5364)) ([b03d4cf](https://github.com/MorpheApp/morphe-patches/commit/b03d4cf04c9b720b9a95a797f331f042b21d375f))
* **Reddit - Customize navigation bar:** Add option to show only the selected button's label ([#5597](https://github.com/MorpheApp/morphe-patches/issues/5597)) ([5911bac](https://github.com/MorpheApp/morphe-patches/commit/5911baccee1bbc7808a19993647e19ad8155a13e))
* **Reddit - Customize navigation bar:** Add option to show the selected button's label beside its icon ([#5602](https://github.com/MorpheApp/morphe-patches/issues/5602)) ([fcdd255](https://github.com/MorpheApp/morphe-patches/commit/fcdd25586e50865384eeb559798a1d662018b5c1))
* **Reddit - Customize navigation bar:** Add Search tab, Glass tabs and top tabs size settings ([#5610](https://github.com/MorpheApp/morphe-patches/issues/5610)) ([6e552af](https://github.com/MorpheApp/morphe-patches/commit/6e552afc9c8181821c91e50b096250a526d936db))
* **Reddit - Customize navigation bar:** Rename and regroup the navigation bar settings ([#5585](https://github.com/MorpheApp/morphe-patches/issues/5585)) ([e8a7c7d](https://github.com/MorpheApp/morphe-patches/commit/e8a7c7d22b02eedbbd83e677307d50d671d407fa))
* **Reddit - Customize navigation bar:** Search button, Home tabs and selected button pill on tablets ([#5716](https://github.com/MorpheApp/morphe-patches/issues/5716)) ([d80a86d](https://github.com/MorpheApp/morphe-patches/commit/d80a86d4f3b0432972dee19c8de2b71550f9aca3))
* **Reddit - Customize post layout:** Add options to hide the username, avatar, subreddit icon, mod badge and header of feed posts ([#5693](https://github.com/MorpheApp/morphe-patches/issues/5693)) ([d8356f2](https://github.com/MorpheApp/morphe-patches/commit/d8356f2e60a0ed915ab7b4e2c21eee38f6e6dec7))
* **Reddit - Download location:** Add {index} token to download file name pattern ([#5709](https://github.com/MorpheApp/morphe-patches/issues/5709)) ([b7d7fec](https://github.com/MorpheApp/morphe-patches/commit/b7d7fec8c91c1ec5cbc3ae8a7979709c50fb0f5e))
* **Reddit - Download location:** Add {postid} token to download file name pattern ([#5631](https://github.com/MorpheApp/morphe-patches/issues/5631)) ([8f332be](https://github.com/MorpheApp/morphe-patches/commit/8f332be1f53291fb257bf0d65b464139c095d0f9))
* **Reddit - Full-screen reply:** Add a button to quote the comment you're replying to ([#5568](https://github.com/MorpheApp/morphe-patches/issues/5568)) ([451c691](https://github.com/MorpheApp/morphe-patches/commit/451c691c765f9776e70a235257d4ada62af61ae9))
* **Reddit - Glass navigation bar:** Add "Glass strength" setting ([#5363](https://github.com/MorpheApp/morphe-patches/issues/5363)) ([3bf57bf](https://github.com/MorpheApp/morphe-patches/commit/3bf57bf4c43470ecf7218a704836a24d5fb33832))
* **Reddit - Glass navigation bar:** Add "Search button" setting ([#5360](https://github.com/MorpheApp/morphe-patches/issues/5360)) ([17fe423](https://github.com/MorpheApp/morphe-patches/commit/17fe42310e993675632f9260ffc9d83cf066e050))
* **Reddit - Glass navigation bar:** Add "Tabs in top bar" setting with tab pills ([#5411](https://github.com/MorpheApp/morphe-patches/issues/5411)) ([f379c0e](https://github.com/MorpheApp/morphe-patches/commit/f379c0edc3bd3ea5a53ae3f393223c150a9708ec))
* **Reddit - Glass navigation bar:** Add presets ([#5574](https://github.com/MorpheApp/morphe-patches/issues/5574)) ([3b3fc64](https://github.com/MorpheApp/morphe-patches/commit/3b3fc648e9d7ae85e3c35a6f9d28bcce8a204447))
* **Reddit - Glass navigation bar:** Frosted glass for the top bar buttons and tabs ([#5433](https://github.com/MorpheApp/morphe-patches/issues/5433)) ([79bd6b9](https://github.com/MorpheApp/morphe-patches/commit/79bd6b9de3ad423b278ef25b5ae64ae7d7623ec2))
* **Reddit - Glass navigation bar:** Top bar with tabs is see-through once the feed scrolls ([#5429](https://github.com/MorpheApp/morphe-patches/issues/5429)) ([2859f75](https://github.com/MorpheApp/morphe-patches/commit/2859f757b90a1c3361ce80f9a25443ee2e805e8b))
* **Reddit - Hide navigation buttons:** Add navigation bar editor ([#5584](https://github.com/MorpheApp/morphe-patches/issues/5584)) ([841bd93](https://github.com/MorpheApp/morphe-patches/commit/841bd93f5916306e3687ebfca53e12cb2d9be65e))
* **Reddit - Hide navigation buttons:** Add shortcut buttons and a navigation bar button limit ([#5665](https://github.com/MorpheApp/morphe-patches/issues/5665)) ([d16f5db](https://github.com/MorpheApp/morphe-patches/commit/d16f5db62e619cc26dfceff6e769bda0f442278f))
* **Reddit - High-contrast navigation buttons:** Also apply to the top tabs ([#5599](https://github.com/MorpheApp/morphe-patches/issues/5599)) ([6e5baef](https://github.com/MorpheApp/morphe-patches/commit/6e5baef24de78de28c92a104db171cebe214f34a))
* **Reddit - Navigation bar:** Highlight the Favorite subreddit and Custom feed shortcuts while their page is open ([#5703](https://github.com/MorpheApp/morphe-patches/issues/5703)) ([0b299a8](https://github.com/MorpheApp/morphe-patches/commit/0b299a848c364c1adac6a35013fb54550c36ed76))
* **Reddit - Post quick buttons:** Choose the actions of the two buttons right of the comment button ([#5758](https://github.com/MorpheApp/morphe-patches/issues/5758)) ([ccb3d54](https://github.com/MorpheApp/morphe-patches/commit/ccb3d5421bf8ae27593681682be8e31089002282))
* **Reddit - Sanitize sharing links:** Add share link domain option ([#5598](https://github.com/MorpheApp/morphe-patches/issues/5598)) ([95efb26](https://github.com/MorpheApp/morphe-patches/commit/95efb26b1c9341acd88762b50c85000594fc039c))
* **Reddit - Settings:** Add search to the Morphe settings ([#5407](https://github.com/MorpheApp/morphe-patches/issues/5407)) ([7b804f7](https://github.com/MorpheApp/morphe-patches/commit/7b804f7b6954ecdc1ec5d82be5426d314e924d66))
* **Reddit - Settings:** Highlight new settings and add "Mark all settings as seen" setting ([37b130e](https://github.com/MorpheApp/morphe-patches/commit/37b130e46da27100d668f3a216234e6edfb44906))
* **Reddit - Settings:** Regroup settings into pages named after the part of the app they change ([#5632](https://github.com/MorpheApp/morphe-patches/issues/5632)) ([08f556b](https://github.com/MorpheApp/morphe-patches/commit/08f556b56c65244b03b07cdbe5cbb0c572c467e6))
* **Reddit - Settings:** Show only sub-pages on the root settings page ([#5427](https://github.com/MorpheApp/morphe-patches/issues/5427)) ([cafc21b](https://github.com/MorpheApp/morphe-patches/commit/cafc21bf45b254791c881f6f0955aa8bbff79ed5))
* **Reddit - Settings:** Split Layout into sub-pages ([#5416](https://github.com/MorpheApp/morphe-patches/issues/5416)) ([eb48b02](https://github.com/MorpheApp/morphe-patches/commit/eb48b027dd1c22623deccc7d2e675bc72ba9365b))
* **Reddit - Theme:** Add accent color and secondary background options ([#5627](https://github.com/MorpheApp/morphe-patches/issues/5627)) ([13f2a01](https://github.com/MorpheApp/morphe-patches/commit/13f2a0151f8c4906d7b344a6b9b0b6222f8d20dd))
* **Reddit - Theme:** Add wallpaper colors, Material You color strength and more accent colors ([#5717](https://github.com/MorpheApp/morphe-patches/issues/5717)) ([75b7fe6](https://github.com/MorpheApp/morphe-patches/commit/75b7fe6a7d55c651ed070be3dd74b91110b573e2))
* **Reddit - Theme:** Color the Reddit logo and older screens with Material You ([#5616](https://github.com/MorpheApp/morphe-patches/issues/5616)) ([b0fe5f8](https://github.com/MorpheApp/morphe-patches/commit/b0fe5f8b4497739d821523cb7b3f878f38f6f741))
* **Reddit:** Add "Permanent NSFW disabling" and "Fix NSFW warnings and unintended reveals" functionalities ([#4869](https://github.com/MorpheApp/morphe-patches/issues/4869)) ([697ac61](https://github.com/MorpheApp/morphe-patches/commit/697ac61106a065f50da5480bd1b70a59e98ec9b3))
* **Reddit:** Add "Skip mature post dialog" patch ([#5614](https://github.com/MorpheApp/morphe-patches/issues/5614)) ([4780374](https://github.com/MorpheApp/morphe-patches/commit/4780374f9852dd3ce33a667b5c8294a19326fa03))
* **Reddit:** Add `Comment emoji reply` patch ([#5575](https://github.com/MorpheApp/morphe-patches/issues/5575)) ([e5e2e99](https://github.com/MorpheApp/morphe-patches/commit/e5e2e99c9c2eacb09bb9cffad24ff528d143e940))
* **Reddit:** Add `Content-type filter` patch ([#5615](https://github.com/MorpheApp/morphe-patches/issues/5615)) ([905ec07](https://github.com/MorpheApp/morphe-patches/commit/905ec07e574efa23df9424babeef33dfa766c238))
* **Reddit:** Add `Create button in communities` patch ([#5457](https://github.com/MorpheApp/morphe-patches/issues/5457)) ([5bc3e66](https://github.com/MorpheApp/morphe-patches/commit/5bc3e660193285431076475192e84d3ba79fadf1))
* **Reddit:** Add `Custom Feeds sidebar row` patch ([#5674](https://github.com/MorpheApp/morphe-patches/issues/5674)) ([9eefb28](https://github.com/MorpheApp/morphe-patches/commit/9eefb2871f83f53df778635cf443f4962e843614))
* **Reddit:** Add `Default video quality` patch ([#5590](https://github.com/MorpheApp/morphe-patches/issues/5590)) ([074cabb](https://github.com/MorpheApp/morphe-patches/commit/074cabbf1b47363355fc8ba9a2521cc4d3718891))
* **Reddit:** Add `Disable trackers` patch ([#5576](https://github.com/MorpheApp/morphe-patches/issues/5576)) ([f67e550](https://github.com/MorpheApp/morphe-patches/commit/f67e55071acaf0cf792ce601046f97b06a599259))
* **Reddit:** Add `Double-tap to upvote` patch ([#5570](https://github.com/MorpheApp/morphe-patches/issues/5570)) ([779fe2d](https://github.com/MorpheApp/morphe-patches/commit/779fe2d7b11f3600c55528cfb62e61f463306d0c))
* **Reddit:** Add `Finer text size` patch ([#5605](https://github.com/MorpheApp/morphe-patches/issues/5605)) ([535bb9d](https://github.com/MorpheApp/morphe-patches/commit/535bb9d58abc151d83883abc4e1354593c19607e))
* **Reddit:** Add `Hide suspension banner` patch ([#5577](https://github.com/MorpheApp/morphe-patches/issues/5577)) ([2fe8469](https://github.com/MorpheApp/morphe-patches/commit/2fe84697a6b026d7003f14b0a839658f10b6a504))
* **Reddit:** Add `High-contrast navigation buttons` patch ([#5460](https://github.com/MorpheApp/morphe-patches/issues/5460)) ([fd975d4](https://github.com/MorpheApp/morphe-patches/commit/fd975d47564fa3f4cffdcb6305942b6518201b10))
* **Reddit:** Add `Immersive mode` patch ([#5516](https://github.com/MorpheApp/morphe-patches/issues/5516)) ([ff3a3ab](https://github.com/MorpheApp/morphe-patches/commit/ff3a3ab32f7759fcdbe11a5d2fb4bea897908d77))
* **Reddit:** Add `Repost button downloads` patch ([#5582](https://github.com/MorpheApp/morphe-patches/issues/5582)) ([95380fb](https://github.com/MorpheApp/morphe-patches/commit/95380fbbebfda924b3149b9fd86b93235b27a9ac))
* **Reddit:** Add `Swipe on bottom bar to hide or pin` patch ([#5702](https://github.com/MorpheApp/morphe-patches/issues/5702)) ([c19783d](https://github.com/MorpheApp/morphe-patches/commit/c19783d1cf90202858be40c8a93c86c4f81cb8b9))
* **Reddit:** Add `Theme` patch ([#5578](https://github.com/MorpheApp/morphe-patches/issues/5578)) ([d4d1a6d](https://github.com/MorpheApp/morphe-patches/commit/d4d1a6d8679ba3fffecbdb5a1a7485160872043c))
* **Reddit:** Add `Video picture-in-picture` patch ([#5699](https://github.com/MorpheApp/morphe-patches/issues/5699)) ([064565c](https://github.com/MorpheApp/morphe-patches/commit/064565c0201fd9d66deae594ad8f64cabe987043))
* **Spoof video streams:** Add scriptlets for the JavaScript engine and for the website page of the Web clients ([28af243](https://github.com/MorpheApp/morphe-patches/commit/28af243dd4ed3af8b5d551a0f98bbbbe40ef8f71))
* **YouTube - Captions:** Add "Default" option to "Auto captions visibility" ([05e15e1](https://github.com/MorpheApp/morphe-patches/commit/05e15e1236259c81e06be6005ee778416577d728))
* **YouTube - Captions:** Add "Include chapters" setting to Copy transcript ([#5783](https://github.com/MorpheApp/morphe-patches/issues/5783)) ([69f637c](https://github.com/MorpheApp/morphe-patches/commit/69f637c520b9b634f13d974148b3e93a3cd47c39))
* **YouTube - Captions:** Long press the Copy transcript button to change one copy ([#5784](https://github.com/MorpheApp/morphe-patches/issues/5784)) ([4f214e4](https://github.com/MorpheApp/morphe-patches/commit/4f214e4bae0374c5d200211aab5689e6fd9afa42))
* **YouTube - Custom branding:** Add the launcher icons of YouTube 21.47 ([3bcdb53](https://github.com/MorpheApp/morphe-patches/commit/3bcdb53385da01b1d4241051109d37509a8db26a))
* **YouTube - Disable auto feed refresh:** Add "Disable Home button feed refresh" setting ([805c470](https://github.com/MorpheApp/morphe-patches/commit/805c4706f22dc7da5eb8dbb07f424ce609fcabb0))
* **YouTube - Download post images:** Download images in the quality they were uploaded in ([f481b3e](https://github.com/MorpheApp/morphe-patches/commit/f481b3e9b6a14f577a5171e672805e8ef04789f4)), closes [#5421](https://github.com/MorpheApp/morphe-patches/issues/5421)
* **YouTube - Downloads:** Preferred audio language of in-app downloads ([#5664](https://github.com/MorpheApp/morphe-patches/issues/5664)) ([e2b4abe](https://github.com/MorpheApp/morphe-patches/commit/e2b4abeadde9d5e04f5fab8ae14fe6d9c0ec22ab))
* **YouTube - Ghost mode:** Ask how to open video links from other apps ([#5545](https://github.com/MorpheApp/morphe-patches/issues/5545)) ([59a70d2](https://github.com/MorpheApp/morphe-patches/commit/59a70d240c5cf3dc830be03e3b89e991e520db31))
* **YouTube - Ghost mode:** Don't save searches to the search history while Ghost mode is on ([#5553](https://github.com/MorpheApp/morphe-patches/issues/5553)) ([fb1f896](https://github.com/MorpheApp/morphe-patches/commit/fb1f896148d483a3c28c8a02b3f9f0f45398f088))
* **YouTube - Hide layout components:** "Disable collapsing of replies" also stops shortening a reply when tapped ([33ce833](https://github.com/MorpheApp/morphe-patches/commit/33ce8335ad27ee0f162b72fa2e86b8676e7355a2))
* **YouTube - Hide layout components:** Add "Disable collapsing of replies" setting for the comments ([e9c682a](https://github.com/MorpheApp/morphe-patches/commit/e9c682a10d602bc7412fe624f625761b0e258f5b))
* **YouTube - Hide layout components:** Add "Hide 'Members only' videos" setting ([#5781](https://github.com/MorpheApp/morphe-patches/issues/5781)) ([8820f93](https://github.com/MorpheApp/morphe-patches/commit/8820f93dba96495ab6f156980f48e402e0a60943))
* **YouTube - Hide layout components:** Add "Hide 'Privacy Policy' 'Terms of Service' footer" setting ([d0fc54d](https://github.com/MorpheApp/morphe-patches/commit/d0fc54d45fb8d834dc7e68fe4b900b586d279e47))
* **YouTube - Hide layout components:** Add "Hide auto-generated chapters" setting ([#5400](https://github.com/MorpheApp/morphe-patches/issues/5400)) ([2c91f3b](https://github.com/MorpheApp/morphe-patches/commit/2c91f3bad4eaab128ea5ac797d1428e1f49a5b70))
* **YouTube - Hide layout components:** Add "Hide Shop button" setting for live chat ([#5668](https://github.com/MorpheApp/morphe-patches/issues/5668)) ([640ae76](https://github.com/MorpheApp/morphe-patches/commit/640ae760856634b69950f788b7ddaed729960868))
* **YouTube - Hide Shorts components:** Add "Disable horizontal swiping" setting ([#5588](https://github.com/MorpheApp/morphe-patches/issues/5588)) ([1d033ea](https://github.com/MorpheApp/morphe-patches/commit/1d033ea4110832e50f5f0c32c453951c613f227f))
* **YouTube - Hide Shorts components:** Add "Hide live streams" and "Hide posts" settings ([#5652](https://github.com/MorpheApp/morphe-patches/issues/5652)) ([3e9dc1f](https://github.com/MorpheApp/morphe-patches/commit/3e9dc1f6438a704c30b3fd9fd02eb4bed09842f2))
* **YouTube - Hide status bar:** Add tabletop-only mode for foldable phones ([#5379](https://github.com/MorpheApp/morphe-patches/issues/5379)) ([7785325](https://github.com/MorpheApp/morphe-patches/commit/778532562a41845274f58604a3a847aa09c05fd4))
* **YouTube - Hide video action buttons:** Add "Hide disabled Comments button" setting ([e3b46e4](https://github.com/MorpheApp/morphe-patches/commit/e3b46e4b509bd2559ef9b1e3c0982e6692edd42c))
* **YouTube - Miniplayer:** Add "Continue watching on startup" setting ([#5436](https://github.com/MorpheApp/morphe-patches/issues/5436)) ([28c833d](https://github.com/MorpheApp/morphe-patches/commit/28c833debf98d8094876cce12a7553ed9da99f7b))
* **YouTube - Miniplayer:** Add edge snap, fling projection, and disable auto-move on scroll ([#5673](https://github.com/MorpheApp/morphe-patches/issues/5673)) ([8d750b0](https://github.com/MorpheApp/morphe-patches/commit/8d750b05c956e9698ef24c81ef94cfcb8deecfdf))
* **YouTube - Miniplayer:** Minimal miniplayer contents fade in while the player is dragged ([b162b36](https://github.com/MorpheApp/morphe-patches/commit/b162b361af16002c46748e820972529e9af65a21))
* **YouTube - Playlist improvements:** Add "Restore old playlist button" setting ([8d6fe96](https://github.com/MorpheApp/morphe-patches/commit/8d6fe963051ab1823e5751bfb93f7b13445ce58d))
* **YouTube - Restore old video action bar:** Add "Show full video title" option ([#5730](https://github.com/MorpheApp/morphe-patches/issues/5730)) ([a9b1925](https://github.com/MorpheApp/morphe-patches/commit/a9b1925429df255f899c0ec17346e63c4e6ba14c))
* **YouTube - Return YouTube Dislike:** Show dislikes in the 'Video details' section of the description ([#5404](https://github.com/MorpheApp/morphe-patches/issues/5404)) ([20acb1b](https://github.com/MorpheApp/morphe-patches/commit/20acb1bb4c0bfaddae914a939f1b99d5acadb866))
* **YouTube - Seekbar:** Add "Enable smooth seekbar" setting ([#5532](https://github.com/MorpheApp/morphe-patches/issues/5532)) ([b772935](https://github.com/MorpheApp/morphe-patches/commit/b772935cc1b5ecd1bebaf80977f04d0ae5000635))
* **YouTube - Shorts autoplay:** Add Autoplay toggle to the Shorts player menu ([#5448](https://github.com/MorpheApp/morphe-patches/issues/5448)) ([2bce34c](https://github.com/MorpheApp/morphe-patches/commit/2bce34cbd16640875b14259223a08870552ad2e6))
* **YouTube - SponsorBlock:** Add "Show SponsorBlock chapters" setting ([#5572](https://github.com/MorpheApp/morphe-patches/issues/5572)) ([1baef00](https://github.com/MorpheApp/morphe-patches/commit/1baef0037047f20777572ea3c4278161b81e44e6))
* **YouTube - SponsorBlock:** Show existing vote count in voting dialog ([#5566](https://github.com/MorpheApp/morphe-patches/issues/5566)) ([b9d57b4](https://github.com/MorpheApp/morphe-patches/commit/b9d57b406f4e3b6710cc94a0c4b6391bd145b81e))
* **YouTube - Video delay:** Support negative video delay ([#5475](https://github.com/MorpheApp/morphe-patches/issues/5475)) ([b17c1cd](https://github.com/MorpheApp/morphe-patches/commit/b17c1cdb41609c4c2e575f226b36080549af3f2b))
* **YouTube Music - Crossfade:** Add "Fade on pause and resume" and "Crossfade on seek" settings ([#5672](https://github.com/MorpheApp/morphe-patches/issues/5672)) ([bd83b1a](https://github.com/MorpheApp/morphe-patches/commit/bd83b1ad900f88ba1dcb443e43b514b65f316913))
* **YouTube Music - Enable audio/video switch:** Add optional background audio/video search ([#5607](https://github.com/MorpheApp/morphe-patches/issues/5607)) ([c2b7bd9](https://github.com/MorpheApp/morphe-patches/commit/c2b7bd9787b84e2f6ae1e0a1f98f2fec038afce5))
* **YouTube Music - Enable audio/video switch:** Improve audio/video switching ([#5606](https://github.com/MorpheApp/morphe-patches/issues/5606)) ([41355a7](https://github.com/MorpheApp/morphe-patches/commit/41355a789cddf6561f43ce03732fab379dda800c))
* **YouTube Music - Hide layout components:** Add "Hide 'Ask for music' shelf" setting ([c38888f](https://github.com/MorpheApp/morphe-patches/commit/c38888f13ac08f5ca34204e4e42421279bc043ad))
* **YouTube Music - Open other music player links:** Open Apple Music and Deezer links ([#5713](https://github.com/MorpheApp/morphe-patches/issues/5713)) ([e2be67e](https://github.com/MorpheApp/morphe-patches/commit/e2be67e9ade9d3e236b31964fc5a80393ac45a02))
* **YouTube Music - Third-party lyrics:** Add live lyrics strip below track title, fix word-sync clock jumps, and normalize mora-split romaji ([#5527](https://github.com/MorpheApp/morphe-patches/issues/5527)) ([a8ab3cb](https://github.com/MorpheApp/morphe-patches/commit/a8ab3cb1962f3a24af325fbda6ea20eb425e3c4f))
* **YouTube Music - Third-party lyrics:** Stylish share cards, fullscreen covers, and word highlight modes ([#5451](https://github.com/MorpheApp/morphe-patches/issues/5451)) ([dd06ee5](https://github.com/MorpheApp/morphe-patches/commit/dd06ee5375279bcd1641f62fd35e898e58367e48))
* **YouTube Music:** Add `Discord Rich Presence` patch ([#5609](https://github.com/MorpheApp/morphe-patches/issues/5609)) ([c92502b](https://github.com/MorpheApp/morphe-patches/commit/c92502bf887f819516ca334efe715c7141e64f8e))
* **YouTube Music:** Add `No automatic mix` patch ([#5712](https://github.com/MorpheApp/morphe-patches/issues/5712)) ([1b6574e](https://github.com/MorpheApp/morphe-patches/commit/1b6574e097af1b8f8acb720c27f5b0009ecf677e))
* **YouTube Music:** Add `Open Spotify links` patch ([#5669](https://github.com/MorpheApp/morphe-patches/issues/5669)) ([69414d0](https://github.com/MorpheApp/morphe-patches/commit/69414d0b0a8c8b5d3d1654963e80281b0e352757))
* **YouTube Music:** Add `Smart Loudness Control` patch ([#5768](https://github.com/MorpheApp/morphe-patches/issues/5768)) ([2fecd01](https://github.com/MorpheApp/morphe-patches/commit/2fecd012248a66b57bd0f247ec23378ecf4fbe5b))
* **YouTube, YouTube Music - Settings:** Add "Show search bar in settings" setting ([#5787](https://github.com/MorpheApp/morphe-patches/issues/5787)) ([1bab6e3](https://github.com/MorpheApp/morphe-patches/commit/1bab6e377c1f561c1a7208e9df8b5407d421d535))
* **YouTube, YouTube Music - Settings:** Group the settings into sections ([#5751](https://github.com/MorpheApp/morphe-patches/issues/5751)) ([8aaa11e](https://github.com/MorpheApp/morphe-patches/commit/8aaa11ef6c4261c08bbf6d07f47a2583a359e1a1))
* **YouTube:** Add `Casting` patch ([#5484](https://github.com/MorpheApp/morphe-patches/issues/5484)) ([496c250](https://github.com/MorpheApp/morphe-patches/commit/496c250af7c570470d4869519f8dab943850b7a9))
* **YouTube:** Add `Enable scrolling in incognito` patch ([#5645](https://github.com/MorpheApp/morphe-patches/issues/5645)) ([b5b140b](https://github.com/MorpheApp/morphe-patches/commit/b5b140bf72da147d7b3b1efa0b06e90ef36b3bca))
* **YouTube:** Add `Open shared links` patch ([#5482](https://github.com/MorpheApp/morphe-patches/issues/5482)) ([aee9973](https://github.com/MorpheApp/morphe-patches/commit/aee99738513df4ea7ed1e090e4756e6842933371))
* **YouTube:** Add `Restore old Cast behavior` patch ([#5441](https://github.com/MorpheApp/morphe-patches/issues/5441)) ([cb4edf2](https://github.com/MorpheApp/morphe-patches/commit/cb4edf2f99272f9678fd8aec32431cd63ca0b2f6))
* **YouTube:** Add `Shorts action buttons` patch ([#5546](https://github.com/MorpheApp/morphe-patches/issues/5546)) ([25f9546](https://github.com/MorpheApp/morphe-patches/commit/25f9546b594b2e0086419cdd45eb6a88a90c4383))
* **YouTube:** Mark as watched from the menus of feed videos, and mark in-app downloads as watched ([#5754](https://github.com/MorpheApp/morphe-patches/issues/5754)) ([ced778e](https://github.com/MorpheApp/morphe-patches/commit/ced778eb2c8037d5fd076c5fcd4aa6477229224e))

### 🐛 Bug Fixes

* **Custom branding:** Show icon gradients on the HyperOS 4 launcher ([ba41ada](https://github.com/MorpheApp/morphe-patches/commit/ba41adab4e0af4660dc937ecf97f21a5c1b18c6f))
* **Reddit - Customize navigation bar:** Label beside icon widens the previously selected button after switching tabs ([#5725](https://github.com/MorpheApp/morphe-patches/issues/5725)) ([fe88181](https://github.com/MorpheApp/morphe-patches/commit/fe8818173b33f95a38bd4772e9d9b3194d387ce5))
* **Reddit - Customize post layout:** Hide view count does not hide the view count in profile Posts and Comments tabs ([#5604](https://github.com/MorpheApp/morphe-patches/issues/5604)) ([c0bc87b](https://github.com/MorpheApp/morphe-patches/commit/c0bc87be9ea4bdba5cb5d7766f5cf0777018b20a))
* **Reddit - Glass navigation bar:** Gap between the top bar buttons and the tab capsule ([#5459](https://github.com/MorpheApp/morphe-patches/issues/5459)) ([0b6f5f4](https://github.com/MorpheApp/morphe-patches/commit/0b6f5f4c2a45e480d81b323d839affe86169b180))
* **Reddit - Glass navigation bar:** Keep the selected pill and buttons centred in the glass at any height ([#5461](https://github.com/MorpheApp/morphe-patches/issues/5461)) ([9a5b7aa](https://github.com/MorpheApp/morphe-patches/commit/9a5b7aa21c3200e52c27fd5b14102ccbc317e441))
* **Reddit - Glass navigation bar:** Search button is no longer drawn over bottom sheets ([#5428](https://github.com/MorpheApp/morphe-patches/issues/5428)) ([5ccb244](https://github.com/MorpheApp/morphe-patches/commit/5ccb244e08d24fb7478e8f15abd344c4c27092e0))
* **Reddit - Glass navigation bar:** Selected pill sits low and the touch ripple spills out of the glass ([#5567](https://github.com/MorpheApp/morphe-patches/issues/5567)) ([e27b6df](https://github.com/MorpheApp/morphe-patches/commit/e27b6df3b73cff798a2266aedbb6e297d1962cab))
* **Reddit - Hide media viewer components:** Restore status bar toggling on HyperOS ([#5548](https://github.com/MorpheApp/morphe-patches/issues/5548)) ([d57d6a5](https://github.com/MorpheApp/morphe-patches/commit/d57d6a56adb60799ed02ea2d40c7808f28820a18))
* **Reddit - Hide navigation buttons:** App crashes on startup with 2026.40.0 and lower ([89535ba](https://github.com/MorpheApp/morphe-patches/commit/89535bae7b60b169a8ee663b91ed3f1d4ad53a43))
* **Reddit - NSFW:** Fix patching Reddit 2026.47.0 and newer ([6cbaeb1](https://github.com/MorpheApp/morphe-patches/commit/6cbaeb1588d714d8af0f116d3911ed319ee36f03))
* **Reddit - Settings in sidebar:** Open the settings after a link was opened in the app ([#5714](https://github.com/MorpheApp/morphe-patches/issues/5714)) ([f4c6ed4](https://github.com/MorpheApp/morphe-patches/commit/f4c6ed431c90d0faba11a24de1d202b705327630))
* **Reddit - Show flairs in home feed:** Flairs are shown twice for classic text posts in subreddit feeds ([92d8f9e](https://github.com/MorpheApp/morphe-patches/commit/92d8f9e06e8588d276cf1b17692b6db6725184f7)), closes [#5299](https://github.com/MorpheApp/morphe-patches/issues/5299) [#3881](https://github.com/MorpheApp/morphe-patches/issues/3881)
* **Spoof video streams:** Settings screen stays in memory after it is closed ([#5518](https://github.com/MorpheApp/morphe-patches/issues/5518)) ([5e21703](https://github.com/MorpheApp/morphe-patches/commit/5e2170396bddb75479cc31ff856b91015772cda8))
* **Spoof video streams:** Start the first video of the Web and Mobile Web clients sooner ([1149ee3](https://github.com/MorpheApp/morphe-patches/commit/1149ee36b5bc4ec96bf6f51e9620d717ad156526))
* **Spoof video streams:** Videos do not play and "Failed to compile playerJs" is shown when QuackJS does not support the player ([0835416](https://github.com/MorpheApp/morphe-patches/commit/083541608c9636f92b57e39a40033caca7c5f8d0))
* **Spoof video streams:** Videos of the Web and Mobile Web clients do not play on 21.46+ when the server makes the media requests native ([a34f78b](https://github.com/MorpheApp/morphe-patches/commit/a34f78bda80901dd06e703d723b4102f94a2f2b5))
* **Theme:** App crashes on launch with a light theme color set while patching and the dark theme color left to the app ([3fa40ab](https://github.com/MorpheApp/morphe-patches/commit/3fa40ab86bae51b91d5b1becc0d6f010d4cbb7d6))
* **YouTube - Advanced quality menu:** Automatically close the previous panel after opening advanced quality menu and fixed its stock header ([88f4f80](https://github.com/MorpheApp/morphe-patches/commit/88f4f8093b2d2cc56b8e5a2f68df48da363f93ca))
* **YouTube - Advanced quality menu:** List of the qualities is as wide as the screen in landscape, instead of as wide as the player menu ([43f94de](https://github.com/MorpheApp/morphe-patches/commit/43f94de1010286c65357c1b65dc9f2ebc86eda34))
* **YouTube - Advanced quality menu:** List of the qualities is as wide as the screen when the screen rotates to landscape while the list is open ([8b74c0a](https://github.com/MorpheApp/morphe-patches/commit/8b74c0a11943c871a56a329df228f838aab5a302))
* **YouTube - Advanced quality menu:** Open advanced quality menu throught proto instead with performOnClick ([a287c9e](https://github.com/MorpheApp/morphe-patches/commit/a287c9e78e53e1607c264abf53b2b8411ad2b0ba))
* **YouTube - Advanced quality menu:** Quality menu of Shorts does not open, or is the menu of another player, such as when a Short is opened before the app ([63ff3ac](https://github.com/MorpheApp/morphe-patches/commit/63ff3accdf7f2bbe21b4c18600c1e901c6a17ec3))
* **YouTube - AI channel filter:** "Report AI channel" cannot find the channel of any video ([#5612](https://github.com/MorpheApp/morphe-patches/issues/5612)) ([cd67e8f](https://github.com/MorpheApp/morphe-patches/commit/cd67e8f0ec8163dd86ee917ce8595674b6605839))
* **YouTube - Ambient mode:** Enhanced Ambient mode shows a black comment box with a black theme color after another panel was opened ([f148737](https://github.com/MorpheApp/morphe-patches/commit/f1487375d5629ce69c283b701fd63ae51cf55e6b))
* **YouTube - Ambient mode:** Enhanced Ambient mode shows no light around the player with a theme color ([#5496](https://github.com/MorpheApp/morphe-patches/issues/5496)) ([f2c047e](https://github.com/MorpheApp/morphe-patches/commit/f2c047ef7c327bf4f82ad34b276a768d9ceea68b))
* **YouTube - Ask flyout menu:** Summary is blank, such as when Ask is not available in the country of the account ([50c3b37](https://github.com/MorpheApp/morphe-patches/commit/50c3b3702234f57ad78d04de2a79f9fbe6e5dafa))
* **YouTube - Captions:** App crashes at startup, as a getter of the caption tracks fails to verify when it returns null ([eb99272](https://github.com/MorpheApp/morphe-patches/commit/eb99272c4fbad46afc4915eb3f748ad63faef645))
* **YouTube - Captions:** Copy transcript button is after the menu button of the transcript panel, and is not greyed out in the Shorts menus without captions ([#5778](https://github.com/MorpheApp/morphe-patches/issues/5778)) ([01f9c20](https://github.com/MorpheApp/morphe-patches/commit/01f9c20086b7815b84da6762533bac6fa7d3d0e5))
* **YouTube - Captions:** Copy transcript copies another language than the transcript panel, such as Arabic ([#5770](https://github.com/MorpheApp/morphe-patches/issues/5770)) ([520c670](https://github.com/MorpheApp/morphe-patches/commit/520c670d94c9aa482d9ead0507785640bbdc0e5c))
* **YouTube - Comment search:** Parts of the shown comments are hidden while searching, such as the like count ([b38a3e2](https://github.com/MorpheApp/morphe-patches/commit/b38a3e23311d1ba87e0fbb8dd3c540a3e2920fbc))
* **YouTube - Comment search:** Scrolling the comments lags while searching ([#5356](https://github.com/MorpheApp/morphe-patches/issues/5356)) ([97a45eb](https://github.com/MorpheApp/morphe-patches/commit/97a45eb82fe6fe30684ed2957e6a89552f160a4b))
* **YouTube - Comment search:** Scrolling the found comments lags, as each hidden comment stays in the list as an empty item ([e8acaf7](https://github.com/MorpheApp/morphe-patches/commit/e8acaf71c8806c8200ec7235241911759f788320))
* **YouTube - Comment search:** Scrolling the found comments stutters whenever a page of comments loads, as its hidden comments are laid out before they are hidden ([c86dd1b](https://github.com/MorpheApp/morphe-patches/commit/c86dd1b69ea03015454adf6e7d223fab8b0c7ae4))
* **YouTube - Copy text:** "Copy video title" does not copy the titles of the Shorts player ([7934640](https://github.com/MorpheApp/morphe-patches/commit/7934640539524d4f9980f50a403a292633a80ae5))
* **YouTube - Disable auto feed refresh:** Block refresh only for Home, Subscriptions and History pages ([#5774](https://github.com/MorpheApp/morphe-patches/issues/5774)) ([7aa1dec](https://github.com/MorpheApp/morphe-patches/commit/7aa1dec7c0583a8f7767bc2dd765cc96b774329f))
* **YouTube - Disable auto feed refresh:** Do not delay the reload of pages that are always reloaded, such as the watch history ([9eeafdc](https://github.com/MorpheApp/morphe-patches/commit/9eeafdcd37d7c422749023046308a8d323657452))
* **YouTube - Download post images:** Download button is missing on posts of the feed and of the community of a channel ([#5617](https://github.com/MorpheApp/morphe-patches/issues/5617)) ([1b86e3a](https://github.com/MorpheApp/morphe-patches/commit/1b86e3adf58f0ea1aa0009920f047ebb0e68c182))
* **YouTube - Downloads:** Do not show "Export to device" for videos removed from the downloads ([ac73286](https://github.com/MorpheApp/morphe-patches/commit/ac732866f9dc2e1f880e9e854f9e49df8c126fe2))
* **YouTube - Feed card layout:** "Classic" does not show the watch progress bar on the thumbnails of the cards that YouTube sends ([749612a](https://github.com/MorpheApp/morphe-patches/commit/749612ad6c49e88b1dca50d02c56fc0358d900a7))
* **YouTube - Feed card layout:** "Classic" shows the action buttons of the cards while the classic template is not cached, such as after the app data is cleared ([973b17d](https://github.com/MorpheApp/morphe-patches/commit/973b17d597e19c76dd6b7850f4a7b0bc2416ad21))
* **YouTube - Feed card layout:** "Default" adds the spacing and the rounded corners of the cards to the cards of a newer A/B test, instead of showing them as YouTube sends them ([57ab1de](https://github.com/MorpheApp/morphe-patches/commit/57ab1de4002a90c659d95f9d01610b67fe5c6e4b))
* **YouTube - Feed card layout:** "Default" gives the cards of the server the style of the converted cards, without their rounded bottom corners, instead of only removing the blurred avatar background ([2048bd7](https://github.com/MorpheApp/morphe-patches/commit/2048bd754441ba681a95a8031ff9f2f98a94e401))
* **YouTube - Feed card layout:** "Default" removes the spacing between the videos of the lists without the cards of a newer A/B test, such as the Subscriptions feed ([#5353](https://github.com/MorpheApp/morphe-patches/issues/5353)) ([abe377f](https://github.com/MorpheApp/morphe-patches/commit/abe377f45ce1f3173b9d1cc739cef2cbe667f0d4))
* **YouTube - Feed card layout:** Comment button of the converted cards shows the comments of the first opened video for every other video, such as in the search results ([2c69395](https://github.com/MorpheApp/morphe-patches/commit/2c69395261a8929aa713f2595615a77762cbcee2))
* **YouTube - Feed card layout:** Comments panel of the converted cards, such as in the search results, opens later than the comments panel of the cards that YouTube sends ([8479a68](https://github.com/MorpheApp/morphe-patches/commit/8479a682c41eb4c2f2b8ddc1e06c821c905af865))
* **YouTube - Feed card layout:** Give every card the style of the converted cards, so the cards show no light arcs, and add the card layouts with the avatar glow ([51d3bdd](https://github.com/MorpheApp/morphe-patches/commit/51d3bddc2071f2e00cf2218f9685fc2b185a5851))
* **YouTube - Feed card layout:** Remove the blurred avatar background at the bottom of the cards, which shows light arcs at its corners, and the tinted background of the converted cards ([aa6b6cb](https://github.com/MorpheApp/morphe-patches/commit/aa6b6cbd131bede923515d8f5ec147b5e5cabae6))
* **YouTube - Feed card layout:** Rounded corners of the cards show a light arc, such as with the avatar glow, as they clip each drawing of the card on its own ([4ffedf2](https://github.com/MorpheApp/morphe-patches/commit/4ffedf2f57d76e30a519d20abb4d26c4e75c9a81))
* **YouTube - Feed video actions:** Watch later and queue buttons are drawn at the top of the news and movies shelves instead of on their video cards ([7502c35](https://github.com/MorpheApp/morphe-patches/commit/7502c35dfa2f6434156debe9fcab25b88efff8ad))
* **YouTube - Feed view count:** View count is not shown on the newer feed cards, the videos of playlists and the watch history ([#5626](https://github.com/MorpheApp/morphe-patches/issues/5626)) ([9ca4405](https://github.com/MorpheApp/morphe-patches/commit/9ca4405948fce60496ad2e54fc38c87e8d4fb6e4))
* **YouTube - Force original audio:** 60 fps videos drop most frames at playback speeds above 1x ([354fc22](https://github.com/MorpheApp/morphe-patches/commit/354fc225b79aa7eff6b488fb74206b158b0ffcdb))
* **YouTube - Ghost mode:** Hide "Play in Ghost mode" from the video player menu ([#5552](https://github.com/MorpheApp/morphe-patches/issues/5552)) ([c670277](https://github.com/MorpheApp/morphe-patches/commit/c6702772f4339ccdcd7fc0c1662192ef15014452))
* **YouTube - Ghost mode:** Save button opens the account switcher instead of saving the video ([37fc7db](https://github.com/MorpheApp/morphe-patches/commit/37fc7dbb0460a521f47ab8a391c746e7ab7606db))
* **YouTube - Ghost mode:** Toolbar button moves away on the You tab and does not come back after search results ([#5554](https://github.com/MorpheApp/morphe-patches/issues/5554)) ([11edf03](https://github.com/MorpheApp/morphe-patches/commit/11edf03e98fbab9b743f4046a4c43fafb1ce89fa))
* **YouTube - Glass menus:** A dark panel stays inside the glass of menus shown over a video, such as the dropdown of the Shorts header ([2903606](https://github.com/MorpheApp/morphe-patches/commit/29036062052fa17ab36ef80f105f28328a4470e1))
* **YouTube - Hide ads:** Empty bar of the hidden product shelf is shown again in the player when an A/B test skips the timely shelf id check ([8b9fd54](https://github.com/MorpheApp/morphe-patches/commit/8b9fd54f7bf15f0015ccc0e96e10ff115d64da8b))
* **YouTube - Hide layout components:** "Disable collapsing of replies" does not ask to restart the app when it is changed ([988a8ca](https://github.com/MorpheApp/morphe-patches/commit/988a8ca4b1d53f34b0a4db7095b21bb56d8275b2))
* **YouTube - Hide layout components:** "Hide 'Show more' button" does not hide the button in the search results with some A/B tests ([f99795e](https://github.com/MorpheApp/morphe-patches/commit/f99795e498097b4d6df6badfc942aca6021e0c5a))
* **YouTube - Hide layout components:** "Hide community posts" does not hide the shelf of the latest posts of a channel in the search results ([e93b495](https://github.com/MorpheApp/morphe-patches/commit/e93b49511806e871beceb2a3ed58d6905d72c9c9))
* **YouTube - Hide layout components:** "Hide floating microphone button" does not work with some server experiments ([63d7e8f](https://github.com/MorpheApp/morphe-patches/commit/63d7e8fed089fc1d73f724f203761ba26e94fc4b))
* **YouTube - Hide layout components:** "Hide video labels" does not hide the labels of Shorts ([c667786](https://github.com/MorpheApp/morphe-patches/commit/c66778638aaa79ecb1362ca926a472133f5d67c4))
* **YouTube - Hide layout components:** "Hide video labels" does not hide the labels of the cards of a newer A/B test, whose theme is before their icon ([003c6b9](https://github.com/MorpheApp/morphe-patches/commit/003c6b9eb16624d0d05f94bbc7ff2ed83a5b9e2c))
* **YouTube - Hide layout components:** "Hide video labels" does not hide the labels of the videos on 20.26, such as "Auto-dubbed" ([13e6461](https://github.com/MorpheApp/morphe-patches/commit/13e64613fa81b7864450968a81ca96606a743c60))
* **YouTube - Hide layout components:** Downloaded videos cannot be deleted and the download button keeps loading when the download item is hidden in the feed flyout menu ([f997d02](https://github.com/MorpheApp/morphe-patches/commit/f997d022262b617a91b6d1485559941e0ad24741))
* **YouTube - Hide Shorts components:** The header of a shelf with only Shorts stays in the modern home feed layout, such as "Breaking news" ([33fb24c](https://github.com/MorpheApp/morphe-patches/commit/33fb24c4150f43145a6f8c5988107ec251faab2f))
* **YouTube - Keyword content filter:** Replies of a comment that is hidden by a keyword, and the button that shows them, are not hidden ([d1aaf00](https://github.com/MorpheApp/morphe-patches/commit/d1aaf00bfa7dc2cc418068040ce366b0165331cd))
* **YouTube - Litho filter:** Crash after rotating the device when filtered related videos are removed in landscape ([3c47a91](https://github.com/MorpheApp/morphe-patches/commit/3c47a91864ca35d2af110c7f270e3fff608c010d)), closes [#5524](https://github.com/MorpheApp/morphe-patches/issues/5524)
* **YouTube - Miniplayer:** "Continue watching on startup" does not restore the native queue if the app was swiped away while it keeps running ([33a452f](https://github.com/MorpheApp/morphe-patches/commit/33a452f092de423521c03474cb736da8c4ef1a03))
* **YouTube - Miniplayer:** App stops answering touches when the minimal miniplayer is tapped while the player is still sliding down to the bar ([51cdcd0](https://github.com/MorpheApp/morphe-patches/commit/51cdcd0a90513c6b12d419d38683df716a48ed8a))
* **YouTube - Miniplayer:** Contents of the minimal miniplayer stay hidden behind the video after YouTube reorders the watch page ([0a35ab3](https://github.com/MorpheApp/morphe-patches/commit/0a35ab3fcdf1b421c83c7ae5ca6a2b48d9f3d9fa))
* **YouTube - Miniplayer:** Glass minimal miniplayer appears only once the player is minimized, instead of following the video while the player is dragged ([bd962fb](https://github.com/MorpheApp/morphe-patches/commit/bd962fb6868958ff833bc38497f5966bf7dbd750))
* **YouTube - Miniplayer:** Keep the miniplayer at the bottom corner when the navigation bar hides while it is still moving with "Disable miniplayer moving on scroll" ([e5c818b](https://github.com/MorpheApp/morphe-patches/commit/e5c818b5b1a689c8ecb54f52056378df67c03e49))
* **YouTube - Miniplayer:** Keep the miniplayer at the bottom corner when the navigation bar hides with "Disable miniplayer moving on scroll" ([e800c90](https://github.com/MorpheApp/morphe-patches/commit/e800c90841fc515850b0c71020e1c4a3ebfbbd00))
* **YouTube - Miniplayer:** Let the minimal miniplayer follow the drag all the way to the bar ([a9eaf0d](https://github.com/MorpheApp/morphe-patches/commit/a9eaf0dda99b01b41cef77bd51a8fb0ad0ca8a16))
* **YouTube - Miniplayer:** Miniplayer stays in the middle of the screen after the keyboard closes with "Disable miniplayer moving on scroll" ([38280eb](https://github.com/MorpheApp/morphe-patches/commit/38280eb53bb138f5d9ed2ca64079c9c7f489bf60))
* **YouTube - Miniplayer:** Title and channel of the minimal miniplayer can disappear once the player has settled in the bar ([78686f1](https://github.com/MorpheApp/morphe-patches/commit/78686f10de2ea88c1cbdad5a31a82d0b8c7772c4))
* **YouTube - Miniplayer:** Video behind the minimal miniplayer follows the finger when the bar is touched while the player is still sliding down to it ([1aafc49](https://github.com/MorpheApp/morphe-patches/commit/1aafc49329be32d9ff3e2779567034e84a6bd2cd))
* **YouTube - Miniplayer:** Video of the glass minimal miniplayer loses its rounded corners once the player is dragged down to the bar ([23f0710](https://github.com/MorpheApp/morphe-patches/commit/23f07101b4687e48a9974105cd6fe394852db3fc))
* **YouTube - Miniplayer:** Video of the glass minimal miniplayer shrinks at once when the player is dragged down to the bar ([a8c3ee2](https://github.com/MorpheApp/morphe-patches/commit/a8c3ee2b9eb2da5b0d14be9e50f836dcc5d9bdf7))
* **YouTube - Open post images in fullscreen:** Fix crash when a feed has a post with images ([9c098c1](https://github.com/MorpheApp/morphe-patches/commit/9c098c17efdc2cb86bf9ccf9b41cff96441529ff))
* **YouTube - Open post images in fullscreen:** Images of posts open the posts feed in the feed cards ([#5384](https://github.com/MorpheApp/morphe-patches/issues/5384)) ([6fa7b43](https://github.com/MorpheApp/morphe-patches/commit/6fa7b438583afe5a9593c8003df0da16027db457))
* **YouTube - Playback speed:** App crashes when tapping the playback speed overlay button with the old speed menu ([3387325](https://github.com/MorpheApp/morphe-patches/commit/3387325cbbb96dc40ed1925d8be1967b904f03da))
* **YouTube - Playback speed:** Do not show the tap and hold speed twice in downloaded videos played after an online video ([cd1953e](https://github.com/MorpheApp/morphe-patches/commit/cd1953e15956ae141ea470a554c2bcd4a15c7735)), closes [#5750](https://github.com/MorpheApp/morphe-patches/issues/5750)
* **YouTube - Playlist improvements:** Playlist below the player is opened with the round button also on the accounts that do not have it, such as on YouTube 21.30 ([94d54bd](https://github.com/MorpheApp/morphe-patches/commit/94d54bd351f5397a9447abefb469cb89ee82a437))
* **YouTube - Restore old Cast behavior:** Minimize the player when swiped down while casting ([#5510](https://github.com/MorpheApp/morphe-patches/issues/5510)) ([2fe8d24](https://github.com/MorpheApp/morphe-patches/commit/2fe8d244e6688522569d181e2d11f792bf304034))
* **YouTube - Restore old video action bar:** "Classic Two-Rows" has no channel row after the app dropped the version of the channel bar found before ([0397d21](https://github.com/MorpheApp/morphe-patches/commit/0397d21b69827aadbc1ae32599ed95aca8123e3e))
* **YouTube - Restore old video action bar:** "Classic Two-Rows" shows one row after the app starts without the channel bar in its template cache, such as on 20.26 ([2f97500](https://github.com/MorpheApp/morphe-patches/commit/2f9750042ccd2927736293ee2f4325c3e4db376b))
* **YouTube - Restore old video action bar:** "Classic Two-Rows" still shows one row on 20.26 while the template cache has never had the channel bar ([50519a9](https://github.com/MorpheApp/morphe-patches/commit/50519a9fe4566fa441a50a6a426c6d93ccf5e356))
* **YouTube - Restore original titles:** The minimal miniplayer and the fullscreen overlay can show the title of the previous video, when its title is fetched while the title of the new video is loading ([857b511](https://github.com/MorpheApp/morphe-patches/commit/857b5119a911e0863bf36ad350bfa2fb8a906f5f))
* **YouTube - Restore original titles:** Titles stay loading for the whole pause of the requests after too many requests, up to 10 minutes ([4c59390](https://github.com/MorpheApp/morphe-patches/commit/4c59390322cf441a5a8471d696d0d14f088b0c8d))
* **YouTube - Restore original titles:** Titles that failed to fetch stay loading for up to two minutes, as they are fetched again every 30 seconds ([2f42c90](https://github.com/MorpheApp/morphe-patches/commit/2f42c90ce6c5ace399f2d0d2d49ca47aa0317767))
* **YouTube - Seekbar:** Improve the smooth seekbar code ([2b27056](https://github.com/MorpheApp/morphe-patches/commit/2b2705641f54f65ba85c0ac9a26eab194a82bf2a))
* **YouTube - Seekbar:** Smooth seekbar moves in steps after a seek ([a36214f](https://github.com/MorpheApp/morphe-patches/commit/a36214f0e78ed8e9d1733776310ef81e2c4c44da))
* **YouTube - Seekbar:** Smooth seekbar thumb jumps past the new time for a moment when it is dragged forward ([34b7d85](https://github.com/MorpheApp/morphe-patches/commit/34b7d855f4ebcde56647e5d4803504c3fbbecab2))
* **YouTube - Series tracking:** App crashes on playback when the media session hooks run after Restore original titles ([0099557](https://github.com/MorpheApp/morphe-patches/commit/0099557946250e493f023b22efb944c74a5728f9))
* **YouTube - Shorts action buttons:** Buttons jump around and do not match the action buttons ([#5666](https://github.com/MorpheApp/morphe-patches/issues/5666)) ([be6b72f](https://github.com/MorpheApp/morphe-patches/commit/be6b72f51901742abe1fbf5c27034b16348f7912))
* **YouTube - Snackbar:** The text of a custom snackbar stays dark when it is not colored when created, such as "Comment added" in Shorts on 21.47 ([420a335](https://github.com/MorpheApp/morphe-patches/commit/420a3355a22a85f820812d8c9e1001ef867169ae))
* **YouTube - Snackbar:** The text of a custom snackbar stays dark when the message has no color of its own, such as "Comment added" in Shorts ([d889f14](https://github.com/MorpheApp/morphe-patches/commit/d889f1491b8fe3d86bfc84ffe240b4e967e41e38))
* **YouTube - SponsorBlock:** New segment is marked at the first frame such as at 00:00.040, instead of the start of the video after a seek to the start, such as with the rewind button ([#5355](https://github.com/MorpheApp/morphe-patches/issues/5355)) ([bdb64f9](https://github.com/MorpheApp/morphe-patches/commit/bdb64f9452da7d4f4e01e2630a1ca6d5a78f6c61))
* **YouTube - Spoof video streams:** Streams cannot be fetched in incognito mode ([#5644](https://github.com/MorpheApp/morphe-patches/issues/5644)) ([4c2f8ce](https://github.com/MorpheApp/morphe-patches/commit/4c2f8ceb5cf9a84b08b83b98ec0fe22d67936371))
* **YouTube - Spoof video streams:** Videos cannot be played after scrolling many Shorts in incognito mode ([624a817](https://github.com/MorpheApp/morphe-patches/commit/624a81704099c7f13132c9e315c1324e9094c0cf))
* **YouTube - Theme:** Change the colors of the gradients only in the description panel, so the gradients elsewhere keep the colors of the cards they are in ([8142d63](https://github.com/MorpheApp/morphe-patches/commit/8142d63f3e0d505bc77f778728f900470582d091))
* **YouTube - Theme:** Fade at the end of the collapsed description shows as a band with a theme color or Enhanced ambient mode, instead of being removed ([a8f3474](https://github.com/MorpheApp/morphe-patches/commit/a8f3474cb84b3ad56dde7660e2f00f38f6a1fb8d))
* **YouTube - Theme:** Fade at the end of the collapsed description uses the theme background color instead of being removed ([2c31fe4](https://github.com/MorpheApp/morphe-patches/commit/2c31fe4c8bbfafa7c283c1b3cdedb69e264a7594))
* **YouTube - Theme:** Generalize the removal of the fade at the end of the collapsed description by hiding its element instead of matching its gradient colors ([7b40b99](https://github.com/MorpheApp/morphe-patches/commit/7b40b999b3d6bf16b84c3c612eb6ada598e9c2cb))
* **YouTube - Theme:** Gradient over the blurred avatar at the bottom of the feed cards has the background color instead of the color of the cards ([bd67f41](https://github.com/MorpheApp/morphe-patches/commit/bd67f41599f72ac6753ded1a7175dc5223f8bce0))
* **YouTube - Theme:** Home feed shows the gray page background sent by the server instead of the theme color on 21.44+ ([d6b9769](https://github.com/MorpheApp/morphe-patches/commit/d6b97692832a52a17462149ef24a1a7fea6e2802))
* **YouTube - Theme:** Status bar icons of the Shorts player do not follow the color of the bar, such as black icons on the black bar with the opaque navigation bar style or the app default dark color ([56cef1d](https://github.com/MorpheApp/morphe-patches/commit/56cef1d42b24f9905efa03c5df6db1975ecf5ce8))
* **YouTube - Theme:** The ambient mode light below the player ends at a hard black edge with a dark theme color on 21.47 ([c5a3fac](https://github.com/MorpheApp/morphe-patches/commit/c5a3fac6235ba83a8c3c79c016c083e78c341432))
* **YouTube - Theme:** The fade at the end of the collapsed description shows as a dark band with a custom theme color ([60bef1a](https://github.com/MorpheApp/morphe-patches/commit/60bef1ad5ffd76359b73087d43de9f43eb1b5690))
* **YouTube - Theme:** The header of the Shorts shelf in the home feed keeps a gray background when the feed has no cards ([c69e95b](https://github.com/MorpheApp/morphe-patches/commit/c69e95b9eaa905a1068332be031882577a89dc07))
* **YouTube - Theme:** The status bar and the navigation bar of the Shorts player stay black or light instead of the dark theme color, such as with the glass navigation bar ([49ee46c](https://github.com/MorpheApp/morphe-patches/commit/49ee46c052702cba9cddedb73c92c94ff2a22868))
* **YouTube - Theme:** The watch page is black instead of the dark theme color on 21.47 ([e14a2ab](https://github.com/MorpheApp/morphe-patches/commit/e14a2ab870a8c6ffdb3d838c814056d696c4b6c3))
* **YouTube - Translate live chat:** New messages are not translated while a translation request is slow, such as on a slow connection ([82faae3](https://github.com/MorpheApp/morphe-patches/commit/82faae3d3852d4fa551833b709569dd094f2756a))
* **YouTube - Video quality:** "Open Advanced quality menu" opens the old quality list instead of the modern one, also on Shorts ([#5796](https://github.com/MorpheApp/morphe-patches/issues/5796)) ([6e7d057](https://github.com/MorpheApp/morphe-patches/commit/6e7d057824f74f0c629f35d7b1ff22ce63f8f32f))
* **YouTube - Video quality:** Some Shorts do not play, or play with only one quality and no quality menu, such as Shorts whose 1080p and 720p formats are 1078x1920 and 718x1280 ([2ff279c](https://github.com/MorpheApp/morphe-patches/commit/2ff279c89b63037ebe076ac8bbc2fb265eb478ee))
* **YouTube - Video quality:** Some Shorts play with only one quality and the quality menu does not open, when YouTube saved an offline copy of them by itself ([#5744](https://github.com/MorpheApp/morphe-patches/issues/5744)) ([870a110](https://github.com/MorpheApp/morphe-patches/commit/870a110371ef93a040cc99317c2c1bc15f3de6b9))
* **YouTube - Voice over translation:** Show a message when the video has no captions ([a34a340](https://github.com/MorpheApp/morphe-patches/commit/a34a3409ec55bba1a458646b268bea321bc836c1))
* **YouTube / YouTube Music - Force original audio:** Video quality can be limited to 480p after returning from the background ([b55f138](https://github.com/MorpheApp/morphe-patches/commit/b55f1385dd5bcb67f74ebeb151df195a8b6e1f0e))
* **YouTube / YouTube Music - Glass menus:** Bottom sheets are not drawn as glass and a "R.id.design_bottom_sheet is null" toast shows when the patch class loads before the app context is set ([fb34759](https://github.com/MorpheApp/morphe-patches/commit/fb347595cc501fa22b42d6c865be54c53a2863c2))
* **YouTube / YouTube Music - Glass menus:** Rows of choice dialogs that are narrower than half of the dialog keep an opaque background, such as "Double-tap to seek" ([70976c9](https://github.com/MorpheApp/morphe-patches/commit/70976c9f62aadd0f5bcab3cdb37239eb97e9dbed))
* **YouTube Music - Android Auto:** Home loads with missing sections or wrong layout ([#5325](https://github.com/MorpheApp/morphe-patches/issues/5325)) ([f834703](https://github.com/MorpheApp/morphe-patches/commit/f834703c003f5c03776f707742cc3fb6def93f12))
* **YouTube Music - Crossfade:** Do not show an error toast when a track plays without ExoPlayer ([#5595](https://github.com/MorpheApp/morphe-patches/issues/5595)) ([ce94cf7](https://github.com/MorpheApp/morphe-patches/commit/ce94cf775035e30d339ff9959f9ae41f6905aa46))
* **YouTube Music - Discord Rich Presence:** Keep the Discord status when logged in ([c54576a](https://github.com/MorpheApp/morphe-patches/commit/c54576a84848c751d83dde30d93f7f71d3548f79)), closes [#5687](https://github.com/MorpheApp/morphe-patches/issues/5687)
* **YouTube Music - Discord Rich Presence:** Log in with Discord OAuth instead of the account token ([#5671](https://github.com/MorpheApp/morphe-patches/issues/5671)) ([315b69d](https://github.com/MorpheApp/morphe-patches/commit/315b69d1b1c1039ce9767b254039d39144ee3680))
* **YouTube Music - Downloads:** Downloaded songs show as videos with a black player background ([59b8688](https://github.com/MorpheApp/morphe-patches/commit/59b868887c5730dd5d7d53ed4ebfceee0b15b79c))
* **YouTube Music - Downloads:** Sync download status and fix a crash ([#5453](https://github.com/MorpheApp/morphe-patches/issues/5453)) ([3c937e0](https://github.com/MorpheApp/morphe-patches/commit/3c937e0cbe7deaf443b5d223d535a054eda48f0f))
* **YouTube Music - Glass miniplayer:** Hide text-fade scrim, keep swipe artwork rounded, and prevent text overlap ([#5759](https://github.com/MorpheApp/morphe-patches/issues/5759)) ([04996ac](https://github.com/MorpheApp/morphe-patches/commit/04996ac3edcd68c12b122244cdd9e407af3d0613))
* **YouTube Music - Hide layout components:** "Hide filter bar" leaves an empty space after pull to refresh ([9d8f278](https://github.com/MorpheApp/morphe-patches/commit/9d8f278bb27a48bb3f20c3871bc96938b08d4a3b))
* **YouTube Music - Hide layout components:** "Hide New button" does not hide the button after scrolling in the Library tab ([22954a6](https://github.com/MorpheApp/morphe-patches/commit/22954a65125a7e6f5f08e7d3349fd98dc42dfc50))
* **YouTube Music - Miniplayer previous and next buttons:** Do not skip tracks in other music apps ([4a8395b](https://github.com/MorpheApp/morphe-patches/commit/4a8395b56e6a57e657537226826465f57e01c955)), closes [#5561](https://github.com/MorpheApp/morphe-patches/issues/5561)
* **YouTube Music - Sonos Cast:** Stop linking the phone volume to the speaker ([#5403](https://github.com/MorpheApp/morphe-patches/issues/5403)) ([c68a7cd](https://github.com/MorpheApp/morphe-patches/commit/c68a7cd314b1d256560c2b221542bfa6327a4ce3))
* **YouTube Music - Third-party lyrics:** Align the lyrics service summary and keep the dragged row under the finger ([a8752d5](https://github.com/MorpheApp/morphe-patches/commit/a8752d5fa9224b6f5bef93d06c0e4f0b334b7e4e))
* **YouTube Music - Third-party lyrics:** Do not detect sections with AI while showing sections is off ([#5509](https://github.com/MorpheApp/morphe-patches/issues/5509)) ([e6bbe93](https://github.com/MorpheApp/morphe-patches/commit/e6bbe93a564712e837f5705e1bc25e09b47dc8f3))
* **YouTube Music - Third-party lyrics:** Do not show a translation error for lyrics already in the requested language ([#5508](https://github.com/MorpheApp/morphe-patches/issues/5508)) ([f4ca2a7](https://github.com/MorpheApp/morphe-patches/commit/f4ca2a74bb099404cb33726a8b1a9c80bc54ae2d))
* **YouTube Music - Third-party lyrics:** Prevent lyrics panel from scrolling past the footer ([#5476](https://github.com/MorpheApp/morphe-patches/issues/5476)) ([c3d3fd7](https://github.com/MorpheApp/morphe-patches/commit/c3d3fd72c0b7da8060dcdab598d907c4bee64871))
* **YouTube Music - Third-party lyrics:** Show why the AI connection test failed and use the latest Gemini model ([#5394](https://github.com/MorpheApp/morphe-patches/issues/5394)) ([f727b66](https://github.com/MorpheApp/morphe-patches/commit/f727b66ff6d681b2ef64da25bd4c202db409f823))
* **YouTube Music - Third-party lyrics:** Stop AI connection test from failing with a valid key ([743bed7](https://github.com/MorpheApp/morphe-patches/commit/743bed7ee6d2025abac0a017b4166ff661f8cff5))
* **YouTube:** "Replay slower" swipe gesture interferes with precise seeking ([#5492](https://github.com/MorpheApp/morphe-patches/issues/5492)) ([65b4dcf](https://github.com/MorpheApp/morphe-patches/commit/65b4dcf32bc1882a4def94090449434e26adb42d))
* **YouTube:** App crashes with "Align items must have an identifier value" when the server sends feed elements styled with CSS ([#5799](https://github.com/MorpheApp/morphe-patches/issues/5799)) ([cf58be1](https://github.com/MorpheApp/morphe-patches/commit/cf58be18415bc24b0651ab61e3ba61425099d6c2))
* **YouTube:** Background audio is muted on Android 17 when the app goes to the background ([611d078](https://github.com/MorpheApp/morphe-patches/commit/611d078c601d0853dc0409ca2bb1943a058f9527))
* **YouTube:** Crashes on older Android versions when adding a video to the queue or using the web sign in ([082a747](https://github.com/MorpheApp/morphe-patches/commit/082a74709025b89cc3ae8a0185be6e65801de289)), closes [#5591](https://github.com/MorpheApp/morphe-patches/issues/5591)
* **YouTube:** Glass blur flickers in miniplayer when opening flyout menus ([#5777](https://github.com/MorpheApp/morphe-patches/issues/5777)) ([9dfee2c](https://github.com/MorpheApp/morphe-patches/commit/9dfee2ced0a330f1f4e029372ccd636054f8257b))
* **YouTube:** Onscreen keyboard covers the text field of a direct messages conversation ([602bc60](https://github.com/MorpheApp/morphe-patches/commit/602bc607bec0ec6c42fe275f43047b0a5df610eb))
* **YouTube:** Onscreen keyboard covers the text field of the Ask panel ([dc36730](https://github.com/MorpheApp/morphe-patches/commit/dc367306fe54b75f1841f85c7baafa50cf81681d))
* **YouTube:** Patches do not find the elements of a newer A/B test, whose template names end with ".e" instead of ".eml", such as the feed cards, the shelves and the titles ([2f4640a](https://github.com/MorpheApp/morphe-patches/commit/2f4640a66291aaf9503b8d8c48d9be94f9df57cc))
* **YouTube:** Rounded corners of the images with a gradient, such as the blurred avatar background of the feed cards, show a light arc ([#5776](https://github.com/MorpheApp/morphe-patches/issues/5776)) ([e53eab5](https://github.com/MorpheApp/morphe-patches/commit/e53eab5985e438ad7192bd048bb7e3642533c901))
* **YouTube:** Skip Cast initialization when the controller service is missing ([#5743](https://github.com/MorpheApp/morphe-patches/issues/5743)) ([25fff98](https://github.com/MorpheApp/morphe-patches/commit/25fff987991f21a69099e29ebcfb1807e50e5e6f))

### 🚀 Updated App Support

* **Reddit:** Add experimental support for `2026.49.0` ([18a209a](https://github.com/MorpheApp/morphe-patches/commit/18a209a82f729c8561ec9d10bcc1aa48bc7c0cc5))
* **YouTube Music:** Add support for `9.35.54` ([ceee127](https://github.com/MorpheApp/morphe-patches/commit/ceee1270e0da699b2b8cc5e8d89dcad5da253c20))
* **YouTube:** Add support for `21.35.448` ([bdcd2db](https://github.com/MorpheApp/morphe-patches/commit/bdcd2db53043f0afb365f4d51a71fdd7d2f91a48))
