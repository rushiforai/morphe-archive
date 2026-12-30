## [1.9.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.9.0...v1.9.1) (2026-12-29)

## [1.9.0](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0...v1.9.0) (2026-12-29)

### 🐛 Bug Fixes

* **Instagram - Community:** Signing out sticks when a sign-in refresh is still on its way ([0ab2e4d](https://github.com/southstar21dev/southstar21-patches/commit/0ab2e4d8e8a6a7bc19030346170103db3fb5d7d3))
* **Instagram - Community:** The privacy policy says that bug reports include Instagram's recent crashes, and asks you to agree again ([9ce0a76](https://github.com/southstar21dev/southstar21-patches/commit/9ce0a765b20a554a7d3f842be89c36afa1ea8059))
* **Instagram - Conscious gate:** Extra time always opens the gate, and its wait starts over when you leave Instagram ([ccdfac5](https://github.com/southstar21dev/southstar21-patches/commit/ccdfac50d25398a6a2c466763c3a7c376b82f58d))
* **Instagram - Conscious gate:** The time limit keeps counting after Instagram opens another of its screens ([9212af7](https://github.com/southstar21dev/southstar21-patches/commit/9212af79609616e62c3c63c22815b6ac2902e5e4))
* **Instagram - Disable Reels:** The Reels page stays blocked when Instagram builds it again ([ed7c7cd](https://github.com/southstar21dev/southstar21-patches/commit/ed7c7cda79a6007ddb5bf3b896a536393e5389ea))
* **Instagram - Glass garage:** Loading a build no longer crashes when there's a "ß" before its code ([e60a02e](https://github.com/southstar21dev/southstar21-patches/commit/e60a02e8f619646006ecd7c47571845b225aca3b))
* **Instagram - Liquid Glass:** A pinned message in a chat floats as a glass capsule under the header instead of a grey bar ([495c13f](https://github.com/southstar21dev/southstar21-patches/commit/495c13f68a0c515da5429bdfed6f0ded60038d54)), closes [#149](https://github.com/southstar21dev/southstar21-patches/issues/149)
* **Instagram - Liquid Glass:** Explore no longer jumps down into its refresh spinner while scrolling ([ac5089d](https://github.com/southstar21dev/southstar21-patches/commit/ac5089d28d4f4139239c821feddee5fdd46d716e)), refs [#163](https://github.com/southstar21dev/southstar21-patches/issues/163)
* **Instagram - Liquid Glass:** Reels opened from a chat follow the Solid bar and the Extend content switch ([073f928](https://github.com/southstar21dev/southstar21-patches/commit/073f928fde568196343f525fa366477bf4db356c))
* **Instagram - Liquid Glass:** Sliding off the bar cancels the tap, and pages go back to normal if the glass can't start ([66694ee](https://github.com/southstar21dev/southstar21-patches/commit/66694ee8d58c2143ba478af8d8bf4e69ff1c3ef9))
* **Instagram - Liquid Glass:** The glass leaves videos' own surfaces out when it copies the page ([bef9779](https://github.com/southstar21dev/southstar21-patches/commit/bef97799ff0ec051ce6ed4f715a9c9d2b294acee)), refs [#161](https://github.com/southstar21dev/southstar21-patches/issues/161)
* **Instagram - Look:** Opening a Look setting from the menu's search no longer crashes on Android 9 and 10 ([562ee4e](https://github.com/southstar21dev/southstar21-patches/commit/562ee4e9f53c8af18a8f5e76589e6fc2148bb993))
* **Instagram - Look:** The light around a reel no longer stays behind on the wrong page or on photo posts ([ce3999d](https://github.com/southstar21dev/southstar21-patches/commit/ce3999dc417fb64b6799d9d1abd509f1118ef8ec)), refs [#169](https://github.com/southstar21dev/southstar21-patches/issues/169)
* **Instagram - Mascot:** The mascot no longer stays on top of the share menu, comments and other sheets ([c6825f4](https://github.com/southstar21dev/southstar21-patches/commit/c6825f46b377f204f7ab1796e87471dfa1860fb6))
* **Instagram - Navigation bar:** Glass settings say when Reels glass can't do anything with the bar in use ([4adf681](https://github.com/southstar21dev/southstar21-patches/commit/4adf681158bd8211a018f923e3ab7da875968d23)), refs [#170](https://github.com/southstar21dev/southstar21-patches/issues/170)
* **Instagram - Navigation bar:** Reels run to the bottom of the screen behind the bar when Instagram's page margin differs from its bar height ([fd070cc](https://github.com/southstar21dev/southstar21-patches/commit/fd070cc46fdd5032c962d19e5ceb6cfdcae20194)), closes [#133](https://github.com/southstar21dev/southstar21-patches/issues/133), refs [#150](https://github.com/southstar21dev/southstar21-patches/issues/150)
* **Instagram - Navigation bar:** Tab icons keep the right color after switching from Material 3 Expressive to another style ([3c6e15c](https://github.com/southstar21dev/southstar21-patches/commit/3c6e15c476691e9d0f9ee76ddc94af15fa978e94))
* **Instagram - Navigation bar:** The strip around the floating bar no longer flickers where a page ends above it ([88db511](https://github.com/southstar21dev/southstar21-patches/commit/88db511e6c4eb5675d936d8de18f19bacd3ce740)), refs [#168](https://github.com/southstar21dev/southstar21-patches/issues/168)
* **Instagram - Navigation buttons:** Hidden buttons stay hidden when Instagram adds the bar again ([d17972f](https://github.com/southstar21dev/southstar21-patches/commit/d17972ff8427adf779c05383398d455c4c390ac1))
* **Instagram - Settings:** "On" is readable in dark mode with the Material 3 Expressive style ([6a809d6](https://github.com/southstar21dev/southstar21-patches/commit/6a809d668fb932aac9107d8d8b0a31f56c7480bf))
* **Instagram - Settings:** Menu texts that stayed in English are translated ([57084d7](https://github.com/southstar21dev/southstar21-patches/commit/57084d7b1966ee768d63dc6bd7ebbdc95ec2872b))
* **Instagram - Settings:** Page headers stop moving while a full screen editor covers them ([5b75bd1](https://github.com/southstar21dev/southstar21-patches/commit/5b75bd1417946acd2e719c4a1fac1f51c3c41125))
* **Instagram - Settings:** Phone previews on the Look and Liquid Glass pages keep their whole shadow, at rest and while swiping ([a9010c4](https://github.com/southstar21dev/southstar21-patches/commit/a9010c4323d33ccc7da270b041c60175a8c23dcb))
* **Instagram - Settings:** Sheets can't get stuck half way when touched while they close ([894482b](https://github.com/southstar21dev/southstar21-patches/commit/894482b77f27340940c9cd51c5e840db9949f9d1))
* **Instagram - Settings:** The bar in the settings pages' header keeps its whole shadow at the sides ([c3b31f3](https://github.com/southstar21dev/southstar21-patches/commit/c3b31f36f7a000ff83dd539dd014041074e5ab63))
* **Instagram - Settings:** The solid sliders' thumb keeps its whole shadow at either end ([16862e6](https://github.com/southstar21dev/southstar21-patches/commit/16862e646d9b678a98f73da961f4a57c8e66833c))
* **Instagram:** Look colors the top bars' icons too, and videos that start or stop no longer crash the glass ([9c2cb7c](https://github.com/southstar21dev/southstar21-patches/commit/9c2cb7c5e32aa84c6cdedc306be9b6a19f2df8ae)), refs [#183](https://github.com/southstar21dev/southstar21-patches/issues/183) [#180](https://github.com/southstar21dev/southstar21-patches/issues/180)
* **Pinterest - Navigation bar:** A board's title no longer shows behind the clock when you scroll ([f61b17f](https://github.com/southstar21dev/southstar21-patches/commit/f61b17fe08153d51f1492002fa85ea67048c2a25))
* **X:** X no longer crashes when it refreshes its sidebar, and runs from Android 9 ([056cee5](https://github.com/southstar21dev/southstar21-patches/commit/056cee51c71d81bc8f4798027a580b88915faa1b)), refs [#187](https://github.com/southstar21dev/southstar21-patches/issues/187)
* **YouTube Music - Liquid Glass:** The mini player keeps a single glass when its page is set up again ([45d8e4b](https://github.com/southstar21dev/southstar21-patches/commit/45d8e4ba5a9152bd6be14a19559f369a6b53a74e))
* **YouTube Music - Lock screen:** A picture that can't be saved whole no longer replaces the last one ([b319523](https://github.com/southstar21dev/southstar21-patches/commit/b319523c1de5a40bbfd472f1bb8e26d66e03010f))
* **YouTube Music - Lock screen:** Going back to the last song no longer brings in the other song's cover ([dde1c56](https://github.com/southstar21dev/southstar21-patches/commit/dde1c56add4e84c28e97e4433922dc65f69c9482))
* **YouTube Music - Lock screen:** Undo after a reset brings back the picture you picked ([bc2a8d7](https://github.com/southstar21dev/southstar21-patches/commit/bc2a8d75e899a24d5187c337550145e152219b52))
* **YouTube Music - Player color:** The lyrics get their own color back after you pick another one ([f555749](https://github.com/southstar21dev/southstar21-patches/commit/f55574956db661f92ee119d0ed91cd14ec48ccf0))
* **YouTube Music - Player:** The fade waits for the player to be ready instead of giving up ([7d601b3](https://github.com/southstar21dev/southstar21-patches/commit/7d601b395d4da0b74514b394479955d7dab85028)), refs [#12](https://github.com/southstar21dev/southstar21-patches/issues/12)
* **YouTube Music - Settings menu:** Menu texts that stayed in English are translated ([cd8cafa](https://github.com/southstar21dev/southstar21-patches/commit/cd8cafa0bb080ccb7ccc06b41356c49ab52fed2d))
* **YouTube Music - Settings menu:** The menu follows a turned screen, and the welcome card scrolls when it doesn't fit ([a4c68e6](https://github.com/southstar21dev/southstar21-patches/commit/a4c68e632d0875af003eda65597fbd728fbe67da))
* **YouTube Music:** Accept Morphe Patches' MicroG support, GmsCore support's new name ([#175](https://github.com/southstar21dev/southstar21-patches/issues/175)) ([ac4fb4a](https://github.com/southstar21dev/southstar21-patches/commit/ac4fb4a5dd305755f1aa49f0383c97fc2f0919a9))

### ✨ New Features

* **Instagram - Community:** Bug reports about the bar or the glass include the Reels settings and the bar's sizes ([ca3cb3b](https://github.com/southstar21dev/southstar21-patches/commit/ca3cb3ba405867780931265a01ffe5854d0bca67))
* **Instagram - Liquid Glass:** Each feel on the Liquid Glass page has its own icon ([645d089](https://github.com/southstar21dev/southstar21-patches/commit/645d08959f4db4ef9201327a42e15da146e2d512))
* **Instagram - Look:** Story rings turn wavy with the Material 3 Expressive style ([3d6352b](https://github.com/southstar21dev/southstar21-patches/commit/3d6352bbc41a1f1ba764696666f5e8c405cc9d00))
* **Instagram - Navigation bar:** Full screen Reels for the Solid and Material 3 Expressive bars ([12c82aa](https://github.com/southstar21dev/southstar21-patches/commit/12c82aa196b79abcc939847474d05fe3f64b05b5))
* **Instagram - Navigation bar:** Material 3 Expressive share menu, comments, header and Reels buttons ([6bbdc07](https://github.com/southstar21dev/southstar21-patches/commit/6bbdc07b1c65e58a503e18b95e0b64083f248c0a))
* **Instagram - Navigation bar:** Material 3 Expressive with five bars, a Style page for all of Instagram, and new Glass and Expressive garages ([034770f](https://github.com/southstar21dev/southstar21-patches/commit/034770f8b60227faaf14164ac0ed792ca36324c0))
* **Instagram - Settings:** menu in 34 languages, following the phone's language ([24b8b11](https://github.com/southstar21dev/southstar21-patches/commit/24b8b11567f8d688edbeb7c1f1027e0e9c9a38b2)), refs [#135](https://github.com/southstar21dev/southstar21-patches/issues/135)
* **Instagram - Settings:** The menu's switches, sliders, cards and buttons turn Material 3 Expressive with the style ([35a66eb](https://github.com/southstar21dev/southstar21-patches/commit/35a66eb655b660a5e9d6455f44d3d09ced58fa6b))
* **Instagram:** Jelly mode, glass play and mute buttons, quiet shared reels and suggestions ([fe28c5b](https://github.com/southstar21dev/southstar21-patches/commit/fe28c5b798856322890d9109c20c3e4d7dfbba39)), refs [#176](https://github.com/southstar21dev/southstar21-patches/issues/176) [#181](https://github.com/southstar21dev/southstar21-patches/issues/181)
* **Pinterest - Navigation bar:** Floating navigation bar with Solid, Liquid Glass and Material 3 Expressive styles ([e4628ab](https://github.com/southstar21dev/southstar21-patches/commit/e4628ab14774e0d11b169734781a42a288e54c5c)), refs [#26](https://github.com/southstar21dev/southstar21-patches/issues/26)
* **Reddit - Navigation bar:** Floating navigation bar with Solid, Liquid Glass and Material 3 Expressive styles ([0c10003](https://github.com/southstar21dev/southstar21-patches/commit/0c100032c9e16779b83ac56c80d54f97fbc8a593)), refs [#26](https://github.com/southstar21dev/southstar21-patches/issues/26)
* **X - Navigation bar:** Floating navigation bar with Solid, Liquid Glass and Material 3 Expressive styles ([04d07f6](https://github.com/southstar21dev/southstar21-patches/commit/04d07f674786711491569ff60b0d1dbf9be1d2d0)), refs [#26](https://github.com/southstar21dev/southstar21-patches/issues/26)
* **X - Navigation bar:** The + button looks like the bar, in Liquid Glass, Solid and Expressive ([7d80647](https://github.com/southstar21dev/southstar21-patches/commit/7d806471eeda3d3e071973d9b3d91e104cc49482))
* **YouTube - Navigation bar:** Floating navigation bar with Solid, Liquid Glass and Material 3 Expressive styles ([7c69055](https://github.com/southstar21dev/southstar21-patches/commit/7c69055cfedc3dd8c6c0f7c5ada2afd9fea9e2ce)), refs [#26](https://github.com/southstar21dev/southstar21-patches/issues/26)
* **YouTube Music - Settings:** menu in 34 languages, following the phone's language ([05d1b6e](https://github.com/southstar21dev/southstar21-patches/commit/05d1b6e3ea85788582f70eb833266e8053e1cc7f)), refs [#135](https://github.com/southstar21dev/southstar21-patches/issues/135)
* **YouTube Music:** Garage, jelly mode, Community, spinning album art and more player and library options ([2dbc88c](https://github.com/southstar21dev/southstar21-patches/commit/2dbc88c184a0afa9940a1e13dce0e974db31c8b2)), refs [#12](https://github.com/southstar21dev/southstar21-patches/issues/12) [#175](https://github.com/southstar21dev/southstar21-patches/issues/175) [#182](https://github.com/southstar21dev/southstar21-patches/issues/182)

### 🚀 Updated App Support

* **Instagram:** Support Instagram 460.0.0.45.74 ([1d0ef33](https://github.com/southstar21dev/southstar21-patches/commit/1d0ef3374a8acc1b2190c85fa93d28fd2987270c))
* **YouTube Music:** Support 9.35.54 next to 9.51.51 ([358f2fd](https://github.com/southstar21dev/southstar21-patches/commit/358f2fdfda825f8678f1011e677f36fa3e593ad5))
* **YouTube Music:** Support 9.40.51, the new stable version of Morphe Patches ([680d325](https://github.com/southstar21dev/southstar21-patches/commit/680d325ba4e0a7061270ce55eda1eba7d68cfae1))
* **YouTube Music:** Support YouTube Music 9.51.51 ([#175](https://github.com/southstar21dev/southstar21-patches/issues/175)) ([026e719](https://github.com/southstar21dev/southstar21-patches/commit/026e71981cc6424245d1622699c92e725e31fe06))
* **YouTube:** Support 21.40.166, the new stable version of Morphe Patches ([d5386c5](https://github.com/southstar21dev/southstar21-patches/commit/d5386c5689108c1472eb9c445a12ec7647539d7a))

## [1.9.0-dev.9](https://github.com/southstar21dev/southstar21-patches/compare/v1.9.0-dev.8...v1.9.0-dev.9) (2026-12-29)

### 🐛 Bug Fixes

* **Pinterest - Navigation bar:** A board's title no longer shows behind the clock when you scroll ([f61b17f](https://github.com/southstar21dev/southstar21-patches/commit/f61b17fe08153d51f1492002fa85ea67048c2a25))

### ✨ New Features

* **X - Navigation bar:** The + button looks like the bar, in Liquid Glass, Solid and Expressive ([7d80647](https://github.com/southstar21dev/southstar21-patches/commit/7d806471eeda3d3e071973d9b3d91e104cc49482))

### 🚀 Updated App Support

* **YouTube Music:** Support 9.40.51, the new stable version of Morphe Patches ([680d325](https://github.com/southstar21dev/southstar21-patches/commit/680d325ba4e0a7061270ce55eda1eba7d68cfae1))
* **YouTube:** Support 21.40.166, the new stable version of Morphe Patches ([d5386c5](https://github.com/southstar21dev/southstar21-patches/commit/d5386c5689108c1472eb9c445a12ec7647539d7a))

## [1.9.0-dev.8](https://github.com/southstar21dev/southstar21-patches/compare/v1.9.0-dev.7...v1.9.0-dev.8) (2026-12-29)

### 🐛 Bug Fixes

* **X:** X no longer crashes when it refreshes its sidebar, and runs from Android 9 ([056cee5](https://github.com/southstar21dev/southstar21-patches/commit/056cee51c71d81bc8f4798027a580b88915faa1b)), refs [#187](https://github.com/southstar21dev/southstar21-patches/issues/187)

## [1.9.0-dev.7](https://github.com/southstar21dev/southstar21-patches/compare/v1.9.0-dev.6...v1.9.0-dev.7) (2026-12-28)

### 🐛 Bug Fixes

* **Instagram - Settings:** Sheets can't get stuck half way when touched while they close ([894482b](https://github.com/southstar21dev/southstar21-patches/commit/894482b77f27340940c9cd51c5e840db9949f9d1))
* **Instagram:** Look colors the top bars' icons too, and videos that start or stop no longer crash the glass ([9c2cb7c](https://github.com/southstar21dev/southstar21-patches/commit/9c2cb7c5e32aa84c6cdedc306be9b6a19f2df8ae)), refs [#183](https://github.com/southstar21dev/southstar21-patches/issues/183) [#180](https://github.com/southstar21dev/southstar21-patches/issues/180)

### ✨ New Features

* **Instagram:** Jelly mode, glass play and mute buttons, quiet shared reels and suggestions ([fe28c5b](https://github.com/southstar21dev/southstar21-patches/commit/fe28c5b798856322890d9109c20c3e4d7dfbba39)), refs [#176](https://github.com/southstar21dev/southstar21-patches/issues/176) [#181](https://github.com/southstar21dev/southstar21-patches/issues/181)
* **Pinterest - Navigation bar:** Floating navigation bar with Solid, Liquid Glass and Material 3 Expressive styles ([e4628ab](https://github.com/southstar21dev/southstar21-patches/commit/e4628ab14774e0d11b169734781a42a288e54c5c)), refs [#26](https://github.com/southstar21dev/southstar21-patches/issues/26)
* **Reddit - Navigation bar:** Floating navigation bar with Solid, Liquid Glass and Material 3 Expressive styles ([0c10003](https://github.com/southstar21dev/southstar21-patches/commit/0c100032c9e16779b83ac56c80d54f97fbc8a593)), refs [#26](https://github.com/southstar21dev/southstar21-patches/issues/26)
* **X - Navigation bar:** Floating navigation bar with Solid, Liquid Glass and Material 3 Expressive styles ([04d07f6](https://github.com/southstar21dev/southstar21-patches/commit/04d07f674786711491569ff60b0d1dbf9be1d2d0)), refs [#26](https://github.com/southstar21dev/southstar21-patches/issues/26)
* **YouTube - Navigation bar:** Floating navigation bar with Solid, Liquid Glass and Material 3 Expressive styles ([7c69055](https://github.com/southstar21dev/southstar21-patches/commit/7c69055cfedc3dd8c6c0f7c5ada2afd9fea9e2ce)), refs [#26](https://github.com/southstar21dev/southstar21-patches/issues/26)
* **YouTube Music:** Garage, jelly mode, Community, spinning album art and more player and library options ([2dbc88c](https://github.com/southstar21dev/southstar21-patches/commit/2dbc88c184a0afa9940a1e13dce0e974db31c8b2)), refs [#12](https://github.com/southstar21dev/southstar21-patches/issues/12) [#175](https://github.com/southstar21dev/southstar21-patches/issues/175) [#182](https://github.com/southstar21dev/southstar21-patches/issues/182)

## [1.9.0-dev.6](https://github.com/southstar21dev/southstar21-patches/compare/v1.9.0-dev.5...v1.9.0-dev.6) (2026-12-26)

### 🐛 Bug Fixes

* **YouTube Music:** Accept Morphe Patches' MicroG support, GmsCore support's new name ([#175](https://github.com/southstar21dev/southstar21-patches/issues/175)) ([ac4fb4a](https://github.com/southstar21dev/southstar21-patches/commit/ac4fb4a5dd305755f1aa49f0383c97fc2f0919a9))

### 🚀 Updated App Support

* **Instagram:** Support Instagram 460.0.0.45.74 ([1d0ef33](https://github.com/southstar21dev/southstar21-patches/commit/1d0ef3374a8acc1b2190c85fa93d28fd2987270c))
* **YouTube Music:** Support 9.35.54 next to 9.51.51 ([358f2fd](https://github.com/southstar21dev/southstar21-patches/commit/358f2fdfda825f8678f1011e677f36fa3e593ad5))
* **YouTube Music:** Support YouTube Music 9.51.51 ([#175](https://github.com/southstar21dev/southstar21-patches/issues/175)) ([026e719](https://github.com/southstar21dev/southstar21-patches/commit/026e71981cc6424245d1622699c92e725e31fe06))

## [1.9.0-dev.5](https://github.com/southstar21dev/southstar21-patches/compare/v1.9.0-dev.4...v1.9.0-dev.5) (2026-12-24)

### 🐛 Bug Fixes

* **Instagram - Liquid Glass:** Explore no longer jumps down into its refresh spinner while scrolling ([ac5089d](https://github.com/southstar21dev/southstar21-patches/commit/ac5089d28d4f4139239c821feddee5fdd46d716e)), refs [#163](https://github.com/southstar21dev/southstar21-patches/issues/163)
* **Instagram - Liquid Glass:** The glass leaves videos' own surfaces out when it copies the page ([bef9779](https://github.com/southstar21dev/southstar21-patches/commit/bef97799ff0ec051ce6ed4f715a9c9d2b294acee)), refs [#161](https://github.com/southstar21dev/southstar21-patches/issues/161)
* **Instagram - Look:** The light around a reel no longer stays behind on the wrong page or on photo posts ([ce3999d](https://github.com/southstar21dev/southstar21-patches/commit/ce3999dc417fb64b6799d9d1abd509f1118ef8ec)), refs [#169](https://github.com/southstar21dev/southstar21-patches/issues/169)
* **Instagram - Navigation bar:** Glass settings say when Reels glass can't do anything with the bar in use ([4adf681](https://github.com/southstar21dev/southstar21-patches/commit/4adf681158bd8211a018f923e3ab7da875968d23)), refs [#170](https://github.com/southstar21dev/southstar21-patches/issues/170)
* **Instagram - Navigation bar:** Tab icons keep the right color after switching from Material 3 Expressive to another style ([3c6e15c](https://github.com/southstar21dev/southstar21-patches/commit/3c6e15c476691e9d0f9ee76ddc94af15fa978e94))
* **Instagram - Navigation bar:** The strip around the floating bar no longer flickers where a page ends above it ([88db511](https://github.com/southstar21dev/southstar21-patches/commit/88db511e6c4eb5675d936d8de18f19bacd3ce740)), refs [#168](https://github.com/southstar21dev/southstar21-patches/issues/168)
* **Instagram - Settings:** "On" is readable in dark mode with the Material 3 Expressive style ([6a809d6](https://github.com/southstar21dev/southstar21-patches/commit/6a809d668fb932aac9107d8d8b0a31f56c7480bf))

### ✨ New Features

* **Instagram - Navigation bar:** Full screen Reels for the Solid and Material 3 Expressive bars ([12c82aa](https://github.com/southstar21dev/southstar21-patches/commit/12c82aa196b79abcc939847474d05fe3f64b05b5))

## [1.9.0-dev.4](https://github.com/southstar21dev/southstar21-patches/compare/v1.9.0-dev.3...v1.9.0-dev.4) (2026-12-23)

### 🐛 Bug Fixes

* **Instagram - Mascot:** The mascot no longer stays on top of the share menu, comments and other sheets ([c6825f4](https://github.com/southstar21dev/southstar21-patches/commit/c6825f46b377f204f7ab1796e87471dfa1860fb6))
* **Instagram - Settings:** Page headers stop moving while a full screen editor covers them ([5b75bd1](https://github.com/southstar21dev/southstar21-patches/commit/5b75bd1417946acd2e719c4a1fac1f51c3c41125))
* **Instagram - Settings:** The bar in the settings pages' header keeps its whole shadow at the sides ([c3b31f3](https://github.com/southstar21dev/southstar21-patches/commit/c3b31f36f7a000ff83dd539dd014041074e5ab63))
* **Instagram - Settings:** The solid sliders' thumb keeps its whole shadow at either end ([16862e6](https://github.com/southstar21dev/southstar21-patches/commit/16862e646d9b678a98f73da961f4a57c8e66833c))

### ✨ New Features

* **Instagram - Look:** Story rings turn wavy with the Material 3 Expressive style ([3d6352b](https://github.com/southstar21dev/southstar21-patches/commit/3d6352bbc41a1f1ba764696666f5e8c405cc9d00))
* **Instagram - Navigation bar:** Material 3 Expressive share menu, comments, header and Reels buttons ([6bbdc07](https://github.com/southstar21dev/southstar21-patches/commit/6bbdc07b1c65e58a503e18b95e0b64083f248c0a))
* **Instagram - Navigation bar:** Material 3 Expressive with five bars, a Style page for all of Instagram, and new Glass and Expressive garages ([034770f](https://github.com/southstar21dev/southstar21-patches/commit/034770f8b60227faaf14164ac0ed792ca36324c0))
* **Instagram - Settings:** The menu's switches, sliders, cards and buttons turn Material 3 Expressive with the style ([35a66eb](https://github.com/southstar21dev/southstar21-patches/commit/35a66eb655b660a5e9d6455f44d3d09ced58fa6b))

## [1.9.0-dev.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.9.0-dev.2...v1.9.0-dev.3) (2026-12-22)

### 🐛 Bug Fixes

* **Instagram - Community:** Signing out sticks when a sign-in refresh is still on its way ([0ab2e4d](https://github.com/southstar21dev/southstar21-patches/commit/0ab2e4d8e8a6a7bc19030346170103db3fb5d7d3))
* **Instagram - Community:** The privacy policy says that bug reports include Instagram's recent crashes, and asks you to agree again ([9ce0a76](https://github.com/southstar21dev/southstar21-patches/commit/9ce0a765b20a554a7d3f842be89c36afa1ea8059))
* **Instagram - Conscious gate:** Extra time always opens the gate, and its wait starts over when you leave Instagram ([ccdfac5](https://github.com/southstar21dev/southstar21-patches/commit/ccdfac50d25398a6a2c466763c3a7c376b82f58d))
* **Instagram - Conscious gate:** The time limit keeps counting after Instagram opens another of its screens ([9212af7](https://github.com/southstar21dev/southstar21-patches/commit/9212af79609616e62c3c63c22815b6ac2902e5e4))
* **Instagram - Disable Reels:** The Reels page stays blocked when Instagram builds it again ([ed7c7cd](https://github.com/southstar21dev/southstar21-patches/commit/ed7c7cda79a6007ddb5bf3b896a536393e5389ea))
* **Instagram - Glass garage:** Loading a build no longer crashes when there's a "ß" before its code ([e60a02e](https://github.com/southstar21dev/southstar21-patches/commit/e60a02e8f619646006ecd7c47571845b225aca3b))
* **Instagram - Liquid Glass:** Reels opened from a chat follow the Solid bar and the Extend content switch ([073f928](https://github.com/southstar21dev/southstar21-patches/commit/073f928fde568196343f525fa366477bf4db356c))
* **Instagram - Liquid Glass:** Sliding off the bar cancels the tap, and pages go back to normal if the glass can't start ([66694ee](https://github.com/southstar21dev/southstar21-patches/commit/66694ee8d58c2143ba478af8d8bf4e69ff1c3ef9))
* **Instagram - Look:** Opening a Look setting from the menu's search no longer crashes on Android 9 and 10 ([562ee4e](https://github.com/southstar21dev/southstar21-patches/commit/562ee4e9f53c8af18a8f5e76589e6fc2148bb993))
* **Instagram - Navigation bar:** Reels run to the bottom of the screen behind the bar when Instagram's page margin differs from its bar height ([fd070cc](https://github.com/southstar21dev/southstar21-patches/commit/fd070cc46fdd5032c962d19e5ceb6cfdcae20194)), closes [#133](https://github.com/southstar21dev/southstar21-patches/issues/133), refs [#150](https://github.com/southstar21dev/southstar21-patches/issues/150)
* **Instagram - Navigation buttons:** Hidden buttons stay hidden when Instagram adds the bar again ([d17972f](https://github.com/southstar21dev/southstar21-patches/commit/d17972ff8427adf779c05383398d455c4c390ac1))
* **Instagram - Settings:** Menu texts that stayed in English are translated ([57084d7](https://github.com/southstar21dev/southstar21-patches/commit/57084d7b1966ee768d63dc6bd7ebbdc95ec2872b))
* **YouTube Music - Liquid Glass:** The mini player keeps a single glass when its page is set up again ([45d8e4b](https://github.com/southstar21dev/southstar21-patches/commit/45d8e4ba5a9152bd6be14a19559f369a6b53a74e))
* **YouTube Music - Lock screen:** A picture that can't be saved whole no longer replaces the last one ([b319523](https://github.com/southstar21dev/southstar21-patches/commit/b319523c1de5a40bbfd472f1bb8e26d66e03010f))
* **YouTube Music - Lock screen:** Going back to the last song no longer brings in the other song's cover ([dde1c56](https://github.com/southstar21dev/southstar21-patches/commit/dde1c56add4e84c28e97e4433922dc65f69c9482))
* **YouTube Music - Lock screen:** Undo after a reset brings back the picture you picked ([bc2a8d7](https://github.com/southstar21dev/southstar21-patches/commit/bc2a8d75e899a24d5187c337550145e152219b52))
* **YouTube Music - Player color:** The lyrics get their own color back after you pick another one ([f555749](https://github.com/southstar21dev/southstar21-patches/commit/f55574956db661f92ee119d0ed91cd14ec48ccf0))
* **YouTube Music - Player:** The fade waits for the player to be ready instead of giving up ([7d601b3](https://github.com/southstar21dev/southstar21-patches/commit/7d601b395d4da0b74514b394479955d7dab85028)), refs [#12](https://github.com/southstar21dev/southstar21-patches/issues/12)
* **YouTube Music - Settings menu:** Menu texts that stayed in English are translated ([cd8cafa](https://github.com/southstar21dev/southstar21-patches/commit/cd8cafa0bb080ccb7ccc06b41356c49ab52fed2d))
* **YouTube Music - Settings menu:** The menu follows a turned screen, and the welcome card scrolls when it doesn't fit ([a4c68e6](https://github.com/southstar21dev/southstar21-patches/commit/a4c68e632d0875af003eda65597fbd728fbe67da))

### ✨ New Features

* **Instagram - Community:** Bug reports about the bar or the glass include the Reels settings and the bar's sizes ([ca3cb3b](https://github.com/southstar21dev/southstar21-patches/commit/ca3cb3ba405867780931265a01ffe5854d0bca67))

## [1.9.0-dev.2](https://github.com/southstar21dev/southstar21-patches/compare/v1.9.0-dev.1...v1.9.0-dev.2) (2026-12-21)

### 🐛 Bug Fixes

* **Instagram - Liquid Glass:** A pinned message in a chat floats as a glass capsule under the header instead of a grey bar ([495c13f](https://github.com/southstar21dev/southstar21-patches/commit/495c13f68a0c515da5429bdfed6f0ded60038d54)), closes [#149](https://github.com/southstar21dev/southstar21-patches/issues/149)
* **Instagram - Settings:** Phone previews on the Look and Liquid Glass pages keep their whole shadow, at rest and while swiping ([a9010c4](https://github.com/southstar21dev/southstar21-patches/commit/a9010c4323d33ccc7da270b041c60175a8c23dcb))

### ✨ New Features

* **Instagram - Liquid Glass:** Each feel on the Liquid Glass page has its own icon ([645d089](https://github.com/southstar21dev/southstar21-patches/commit/645d08959f4db4ef9201327a42e15da146e2d512))

## [1.9.0-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0...v1.9.0-dev.1) (2026-12-20)

### ✨ New Features

* **Instagram - Settings:** menu in 34 languages, following the phone's language ([24b8b11](https://github.com/southstar21dev/southstar21-patches/commit/24b8b11567f8d688edbeb7c1f1027e0e9c9a38b2)), refs [#135](https://github.com/southstar21dev/southstar21-patches/issues/135)
* **YouTube Music - Settings:** menu in 34 languages, following the phone's language ([05d1b6e](https://github.com/southstar21dev/southstar21-patches/commit/05d1b6e3ea85788582f70eb833266e8053e1cc7f)), refs [#135](https://github.com/southstar21dev/southstar21-patches/issues/135)

## [1.8.0](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.3...v1.8.0) (2026-12-20)

### 🐛 Bug Fixes

* **Instagram - Bug reports:** Leave settings that may identify someone out of reports ([e719560](https://github.com/southstar21dev/southstar21-patches/commit/e7195606a6ffffd081d0f3f3bb7eb9dd5b426056))
* **Instagram - Compatibility:** HushGram and Piko overlaps say the right thing and keep picks from undoing each other ([8b673bf](https://github.com/southstar21dev/southstar21-patches/commit/8b673bf620487a330139f6b5a8a85270462e4b9c))
* **Instagram - Compatibility:** The blur under the bar is drawn plain while HushGram's frosted bands are on, so Messages, Explore and profiles no longer close Instagram ([229bb2b](https://github.com/southstar21dev/southstar21-patches/commit/229bb2bd7967587d325091011ec4d7ce9f72ced1)), refs [#115](https://github.com/southstar21dev/southstar21-patches/issues/115)
* **Instagram - Compatibility:** Update the HushGram list for 0.0.26 ([ff83b70](https://github.com/southstar21dev/southstar21-patches/commit/ff83b70ebb6cf2056900e87a30ac0b5c63bce1ad))
* **Instagram - Conscious gate:** Conscious gate forgets closed screens, keeps the day across clock changes and fits short screens ([250cf5b](https://github.com/southstar21dev/southstar21-patches/commit/250cf5b5e0e4f224618c44c89bf1549208688737))
* **Instagram - Conscious gate:** Pause the feed's videos behind the gate too ([c5a3a8d](https://github.com/southstar21dev/southstar21-patches/commit/c5a3a8dcb09922418a8af127ce10871c0668073c)), refs [#84](https://github.com/southstar21dev/southstar21-patches/issues/84) [#60](https://github.com/southstar21dev/southstar21-patches/issues/60)
* **Instagram - Disable Reels:** Block Reels player lets the Reels tab through, and the settings say where each part applies ([58858e6](https://github.com/southstar21dev/southstar21-patches/commit/58858e61dc91e87741c25d6c6a9651b8907a947d))
* **Instagram - Glass chats:** Bring Glass chats to Instagram's newer chat screen ([b109768](https://github.com/southstar21dev/southstar21-patches/commit/b1097684a54e2d0e23e4bca1df19ffd44a50a470)), refs [#97](https://github.com/southstar21dev/southstar21-patches/issues/97)
* **Instagram - Health:** Count my posted known issues in the Health row and patch list ([c83c4f4](https://github.com/southstar21dev/southstar21-patches/commit/c83c4f427b8e9bb7f2e960b6594f19f30c273bff))
* **Instagram - Hide ads:** Hide ads keeps working when the group chat button moves, and says what it hides ([b74c837](https://github.com/southstar21dev/southstar21-patches/commit/b74c837ec020eea9760a868b0259f344a26ee51a))
* **Instagram - Hide navigation buttons:** Navigation buttons list the tabs in the bar's order and add one listener per button ([2b27e3c](https://github.com/southstar21dev/southstar21-patches/commit/2b27e3cbc949d0c300d7ea3bf08995de7982ea74))
* **Instagram - Liquid Glass:** A glass part that would draw itself shows its plain look instead of closing Instagram ([fd91031](https://github.com/southstar21dev/southstar21-patches/commit/fd91031415787d4a09d496232ff2faaa1b83bfac)), refs [#115](https://github.com/southstar21dev/southstar21-patches/issues/115)
* **Instagram - Liquid Glass:** Bring Glass chats back, and say in Health when a chat can't get it ([064ac29](https://github.com/southstar21dev/southstar21-patches/commit/064ac29a05a88aa567ad089306a3d746b834479d)), refs [#97](https://github.com/southstar21dev/southstar21-patches/issues/97)
* **Instagram - Liquid Glass:** Fill the screen on Reels every time ([c4a9470](https://github.com/southstar21dev/southstar21-patches/commit/c4a9470ea28e0d12f5e096c9839a152eb6ffff67)), refs [#72](https://github.com/southstar21dev/southstar21-patches/issues/72)
* **Instagram - Liquid Glass:** Glass comments on slow phones too ([47e6cf6](https://github.com/southstar21dev/southstar21-patches/commit/47e6cf684dc879a8b0a711458988b62e10c89834)), refs [#74](https://github.com/southstar21dev/southstar21-patches/issues/74)
* **Instagram - Liquid Glass:** Glass garage, Glass studio and build pictures: glass for Solid users, real widths, hints and safer build codes ([62ba871](https://github.com/southstar21dev/southstar21-patches/commit/62ba87126d82976f0dff3fd7c34edeb3703c9b26))
* **Instagram - Liquid Glass:** Header, Reels and sheet glass put everything back when they fail, and let go of old pages ([c35fe62](https://github.com/southstar21dev/southstar21-patches/commit/c35fe629695ed3c460b83350483e275e60b37d1e))
* **Instagram - Liquid Glass:** Keep the feed in place after closing a story ([47864c1](https://github.com/southstar21dev/southstar21-patches/commit/47864c10a8749ffcd292abfe765adb3690a32ed3)), refs [#73](https://github.com/southstar21dev/southstar21-patches/issues/73)
* **Instagram - Liquid Glass:** Keep the status bar frosted with Edge only ([bcff726](https://github.com/southstar21dev/southstar21-patches/commit/bcff72658fd4ebd64c332b864e55af981cf2fc01))
* **Instagram - Liquid Glass:** Move the header buttons along on the swipe to the camera ([a2d1a34](https://github.com/southstar21dev/southstar21-patches/commit/a2d1a34167127ede4e8f00509ddbd73577d801ea)), refs [#59](https://github.com/southstar21dev/southstar21-patches/issues/59)
* **Instagram - Liquid Glass:** No smear of the feed in the header's glass circles over the tray ([7c8012a](https://github.com/southstar21dev/southstar21-patches/commit/7c8012a1f8290087b00445ef10435c3397f9062f))
* **Instagram - Liquid Glass:** Reels comments show their glass again over a full height reel instead of a black sheet ([4cb2ac4](https://github.com/southstar21dev/southstar21-patches/commit/4cb2ac46cbd108fb44ca9dd54e9b698cac754bf3)), refs [#134](https://github.com/southstar21dev/southstar21-patches/issues/134) [#109](https://github.com/southstar21dev/southstar21-patches/issues/109)
* **Instagram - Liquid Glass:** Reels opened from a chat get the glass too, full screen under a glass reply field ([1347d41](https://github.com/southstar21dev/southstar21-patches/commit/1347d4137d0c7bb3dfa086c8fa28d9a73733f5e6)), refs [#136](https://github.com/southstar21dev/southstar21-patches/issues/136)
* **Instagram - Liquid Glass:** The GIF picker in the comments is glass too, and the comments keep their glass after it ([d403f0c](https://github.com/southstar21dev/southstar21-patches/commit/d403f0c541b8e0c67d6d2456694ee57174fac7b2)), refs [#136](https://github.com/southstar21dev/southstar21-patches/issues/136)
* **Instagram - Liquid Glass:** The glass bar: margins, bottom gap, real-scroll Shrink and Hide, the capsule behind the icons and no leaked screens ([b137960](https://github.com/southstar21dev/southstar21-patches/commit/b137960f21093def466100bc692be42144584ae0))
* **Instagram - Look:** Look keeps working part by part, loads less at startup and in the studio, and says what it does ([3c8a849](https://github.com/southstar21dev/southstar21-patches/commit/3c8a849e19e9d45c0183d7750198ad3c3d1ae7c8))
* **Instagram - Look:** Look's icon flies from its row into the page and back, like the other patches' icons ([28a6d0f](https://github.com/southstar21dev/southstar21-patches/commit/28a6d0f9d18fbcc8bdb2f47e612b9f000789e273))
* **Instagram - Mascot:** Mascot works with TalkBack, stays clear of the tab icons and says what it really does ([c8baac4](https://github.com/southstar21dev/southstar21-patches/commit/c8baac4fabad64aeff09f00c314bcf0d1abec8e2))
* **Instagram - Navigation bar:** Instagram's own collapsing tab bar no longer drags the bar off to the left as it shrinks ([23cd68f](https://github.com/southstar21dev/southstar21-patches/commit/23cd68f2a39c57426e1af978c6ea942a02b355c3)), refs [#127](https://github.com/southstar21dev/southstar21-patches/issues/127)
* **Instagram - Navigation bar:** Reels reach the screen's bottom behind the bar with the gesture hint hidden ([de0d1bb](https://github.com/southstar21dev/southstar21-patches/commit/de0d1bbf7ace80200899e819cb42b5e52a570031)), refs [#133](https://github.com/southstar21dev/southstar21-patches/issues/133)
* **Instagram - Navigation bar:** Switching between Solid and Liquid Glass answers at once and fades over smoothly, and the bar in the header comes in as the page lands ([cbcdf3e](https://github.com/southstar21dev/southstar21-patches/commit/cbcdf3e299884f3e9b82e882c1835ac49635c5d0))
* **Instagram - Reels glass:** Blur the strip under reels at half resolution ([f934064](https://github.com/southstar21dev/southstar21-patches/commit/f9340644a91d9a07f9461987c0d6a7754b0b9ff3)), refs [#79](https://github.com/southstar21dev/southstar21-patches/issues/79) [#98](https://github.com/southstar21dev/southstar21-patches/issues/98)
* **Instagram - Reels glass:** Keep the 2x speed text above the bar ([0da229f](https://github.com/southstar21dev/southstar21-patches/commit/0da229f2f299dc2ebab34946a3bf09dc1a235ff3)), refs [#89](https://github.com/southstar21dev/southstar21-patches/issues/89) [#99](https://github.com/southstar21dev/southstar21-patches/issues/99)
* **Instagram - Reels glass:** Suggestions in Reels sit above the bar ([#108](https://github.com/southstar21dev/southstar21-patches/issues/108)) ([417c53a](https://github.com/southstar21dev/southstar21-patches/commit/417c53a2d747456d8863a0405755b4227c619329))
* **Instagram - Reels glass:** The 2x speed hint keeps its text while locking and unlocking ([#107](https://github.com/southstar21dev/southstar21-patches/issues/107)) ([99f6813](https://github.com/southstar21dev/southstar21-patches/commit/99f681332ff4978ce20778a610a6c3a318113fec))
* **Instagram - Seek bar on every reel:** HushGram's Keep a seek bar on Reels patches next to ours again ([be7f5e2](https://github.com/southstar21dev/southstar21-patches/commit/be7f5e20d7fb4ff6882300ac26abdb909a58976a))
* **Instagram - Settings menu:** Pressed rows light up right to their card's edges, switches stay put when a setting changes, and the round buttons at the top all match ([0eaa8c5](https://github.com/southstar21dev/southstar21-patches/commit/0eaa8c5e87f1524d0c6a83f5f3a617435370ec8f))
* **Instagram - View profile picture:** Opening a profile picture no longer crashes Instagram 459 ([e22bf01](https://github.com/southstar21dev/southstar21-patches/commit/e22bf01ae075ccc58d167445dda29c9c36db0024))
* **Instagram - View profile picture:** View profile picture stops its spinner, animates zoom and sizes its badge like the story plus ([ef9e49e](https://github.com/southstar21dev/southstar21-patches/commit/ef9e49eeefc375d1cc3fca63ead51e1fe71afe1b))
* **Instagram:** avoid solid header fill when stories tray is empty or hidden by @DrakeRamorayJr ([073d679](https://github.com/southstar21dev/southstar21-patches/commit/073d679dec2c8eef235301c0babc0008ae0da9f3))
* **Instagram:** One patch registry, a background thread helper, id lookups and per-feature log tags ([7b7667a](https://github.com/southstar21dev/southstar21-patches/commit/7b7667a479567ecd6a5c9a9f19015d4567df2874))
* **Instagram:** One shared settings kit and glass helpers for both apps, with disabled guards, font-scaled labels and knob-only slider taps ([4306755](https://github.com/southstar21dev/southstar21-patches/commit/430675575cabc483a00fe76be8c53bd937b1d1e0))
* **Instagram:** Signature check and build expired popup: plainer descriptions ([dcb3450](https://github.com/southstar21dev/southstar21-patches/commit/dcb345042d320cb32f28874fd9da6c74c8af0b3a))
* **YouTube Music - Hide Ask Music:** Show the player's spacer with its button when switched off ([0f75e36](https://github.com/southstar21dev/southstar21-patches/commit/0f75e36593268245e79dbb4e0b51f3554bd477cf))
* **YouTube Music - Hide Home background:** Hide Home background hides the picture again when it comes back without a layout ([e889174](https://github.com/southstar21dev/southstar21-patches/commit/e889174e8106b21139392f8d9632203e520c5390))
* **YouTube Music - Hide Home shelves:** Hidden shelves only hide on Home, and the menu counts the hidden prompts ([3e39f59](https://github.com/southstar21dev/southstar21-patches/commit/3e39f59a1bfcc639ed3b824f5608b66261a14e79))
* **YouTube Music - Library tweaks:** Pick the chip with exactly the noted label and pass on its accessibility data ([5c343c9](https://github.com/southstar21dev/southstar21-patches/commit/5c343c9ba6f886e85184c2f544fcf64e10bec707))
* **YouTube Music - Liquid Glass:** Patch alongside Morphe Patches' Navigation bar ([cefe420](https://github.com/southstar21dev/southstar21-patches/commit/cefe420a088300af0abf5a38d540bc66edc8fb47))
* **YouTube Music - Liquid Glass:** The dock in landscape, late player pages, padded lists, a smoother backdrop and refraction defaults like Instagram's ([d93ee36](https://github.com/southstar21dev/southstar21-patches/commit/d93ee3608a8c1ef84b19fc7a99089354cbd95fef))
* **YouTube Music - List cover size:** Keep search rows at their own size and find the row binders without a class name ([10cab4d](https://github.com/southstar21dev/southstar21-patches/commit/10cab4d8693fa4bb81c7c0cd3131bf74d962335e))
* **YouTube Music - Notification tweaks:** Say the repeat button needs Android 13, and don't reuse the last song's color ([c31cc05](https://github.com/southstar21dev/southstar21-patches/commit/c31cc0555ced4370bbf7686ec56c96cbb0d1cc68))
* **YouTube Music - Player tweaks:** Fades that work next to Morphe Patches ([3ad3ead](https://github.com/southstar21dev/southstar21-patches/commit/3ad3eadc6c705b93b09517e8622815245949c19a))
* **YouTube Music - Player tweaks:** Player tweaks fail feature by feature, show the real button order and keep their labels clear of the glass ([0e1e3ab](https://github.com/southstar21dev/southstar21-patches/commit/0e1e3abd8fbb997094ae8f052a33864674f986cd))
* **YouTube Music - Settings menu:** Pressed rows light up right to their card's edges ([8f28bca](https://github.com/southstar21dev/southstar21-patches/commit/8f28bca3817be5e7c4f67e81b7ce23eb6fd26548))
* **YouTube Music - Settings menu:** Switches stay put when a setting changes, the "?" sits right by its name, and the round buttons at the top all match ([59186ec](https://github.com/southstar21dev/southstar21-patches/commit/59186ec44e0972052aed5516eb970d4a8f5be23b))
* **YouTube Music - Settings menu:** The menu matches Instagram's spacing and names, asks before restarting and lets go of closed screens ([9dfa07d](https://github.com/southstar21dev/southstar21-patches/commit/9dfa07da9981bb182db507d2e3d6bee5802f4034))
* **YouTube Music:** Only offer 9.46.51, start each patch on its own and share the Litho and resource helpers ([e2ebff5](https://github.com/southstar21dev/southstar21-patches/commit/e2ebff5767e087c5e8dbf6234d9377bb9eb4f96d))

### ✨ New Features

* **Instagram - Community:** Community and bug reports keep their privacy promises, can be cancelled and show what gets posted ([a6f9ea1](https://github.com/southstar21dev/southstar21-patches/commit/a6f9ea1deee73a93f59864eb0ec925de77b0da8d))
* **Instagram - Community:** Crash reports say which glass parts were drawing, and a stopped glass loop shows in Health ([f0319b7](https://github.com/southstar21dev/southstar21-patches/commit/f0319b767cee53e212102e7c769d695e6007e9cb)), refs [#115](https://github.com/southstar21dev/southstar21-patches/issues/115)
* **Instagram - Community:** Crash reports: a banner after a crash, crash logs, and the crash in bug reports ([1b80e6b](https://github.com/southstar21dev/southstar21-patches/commit/1b80e6b4c2f7bfe09e35860063c9e63a1bf0bbea)), refs [#115](https://github.com/southstar21dev/southstar21-patches/issues/115)
* **Instagram - Compatibility:** Piko support, overlaps you choose, and a redesigned page ([7eb210c](https://github.com/southstar21dev/southstar21-patches/commit/7eb210cf4abdbad0e8f44a5405154370a69083ce)), refs [#79](https://github.com/southstar21dev/southstar21-patches/issues/79)
* **Instagram - Glass seek bar:** Glass seek bar on Reels with haptics ([8ff2bf5](https://github.com/southstar21dev/southstar21-patches/commit/8ff2bf5e47a0543bcc07ef84717aa1f3e2da6d81))
* **Instagram - Health:** A Health page and notes for features that stop working, with my status messages ([d5b290b](https://github.com/southstar21dev/southstar21-patches/commit/d5b290b06d4b2662b8d9c13ebc4ba17621a2eb6f))
* **Instagram - Hide ads:** Option to hide the group chat button in the share sheet ([6620ac4](https://github.com/southstar21dev/southstar21-patches/commit/6620ac46df91d0c36f1935bcb506a2e3079534bf))
* **Instagram - Liquid Glass:** Glass chats, frosted screen edges and full screen opened reels ([21d284f](https://github.com/southstar21dev/southstar21-patches/commit/21d284fed049da8e8a0f0f01e484d28e63a7ae47))
* **Instagram - Liquid Glass:** Light bar on Reels: in light mode the bar keeps its light look over Reels ([24e0419](https://github.com/southstar21dev/southstar21-patches/commit/24e0419a16384869dbd63feb539975edade32872)), closes [#100](https://github.com/southstar21dev/southstar21-patches/issues/100)
* **Instagram - Liquid Glass:** The Liquid Glass and Look studios show their previews in a phone shaped like your own ([c344312](https://github.com/southstar21dev/southstar21-patches/commit/c34431219478f571545929158e918bcb4b68c88d))
* **Instagram - Liquid Glass:** The Liquid Glass page lists every place the glass can be, each with its own page ([04d6062](https://github.com/southstar21dev/southstar21-patches/commit/04d6062963bdc7aebd69118b16aad7ea85eb9e44))
* **Instagram - Look:** New patch to give Instagram a look of your own ([d4c21ad](https://github.com/southstar21dev/southstar21-patches/commit/d4c21ad88e58dd46e5408856edb875e2da7f4eb4))
* **Instagram - Look:** The Look page is a home page with a page for each part ([85fb282](https://github.com/southstar21dev/southstar21-patches/commit/85fb28276ecff8fc308b0aa042d61f6f3a7863ea))
* **Instagram - Reels glass:** A Frosted strip switch: off, reels stay sharp behind the bar ([7edec0d](https://github.com/southstar21dev/southstar21-patches/commit/7edec0d505ce26834c8684a84f75a2b8edb353b6)), closes [#98](https://github.com/southstar21dev/southstar21-patches/issues/98)
* **Instagram - Seek bar on every reel:** Keep a seek bar under short reels too ([d35dd5d](https://github.com/southstar21dev/southstar21-patches/commit/d35dd5d18be2bd37aeb1dc63173c9aeaccebeccd))
* **Instagram - Settings menu:** A new look for the settings menu, with glass switches and sliders ([d295eb6](https://github.com/southstar21dev/southstar21-patches/commit/d295eb634aa4456f90441925a8acee9b03e930f1))
* **Instagram - Settings menu:** A Performance page for older phones, with a lighter settings menu and a shortcut to the Solid bar ([75c00f6](https://github.com/southstar21dev/southstar21-patches/commit/75c00f6eaf2afccc1ba632dbdfb5b01209d93f41))
* **Instagram - Settings menu:** Every settings page opens with its own animated header, and every option has a "?" with a live demo of what it does ([242eced](https://github.com/southstar21dev/southstar21-patches/commit/242ecedb834ad728ccfa68aa32a8324b35eefffc))
* **Instagram:** add Edge only option for the edge blur by @DrakeRamorayJr ([2efc11b](https://github.com/southstar21dev/southstar21-patches/commit/2efc11ba02b393b8f40748fd2bcafda3c119e0f2))
* **Instagram:** add Hide option for the floating bar on scroll by @DrakeRamorayJr ([584336c](https://github.com/southstar21dev/southstar21-patches/commit/584336ca568cfe54f06fef7461ef7b86ece7b93b))
* **Instagram:** add option to hide the status bar on scroll by @DrakeRamorayJr ([157eb75](https://github.com/southstar21dev/southstar21-patches/commit/157eb753ed9fe87abe9f796e6a14dd4c169c1717))
* **Instagram:** add Thin top edge option for Edge only by @DrakeRamorayJr ([3df1110](https://github.com/southstar21dev/southstar21-patches/commit/3df11107a0ec826bda8ad6bdf92bffd2e6dc6426))
* **Instagram:** Support Instagram 459.0.0.47.68 ([c08118b](https://github.com/southstar21dev/southstar21-patches/commit/c08118b2e61cf6cd6308bf29aba69cf4dd82f8e5))
* **Instagram:** The settings menu: greyed-out rows that don't apply, better search, right-to-left, 48dp targets and steadier restart and undo ([76c5871](https://github.com/southstar21dev/southstar21-patches/commit/76c5871659932e465eba2bf679eb58b4f3de6338))
* **YouTube Music - Compatibility:** A Compatibility page for Morphe Patches' settings ([bf3986c](https://github.com/southstar21dev/southstar21-patches/commit/bf3986c7a8b8df79ac4922ea0bb20c195c1fbad3))
* **YouTube Music - Lock screen art:** Show the playing song's album art on the lock screen ([761e33e](https://github.com/southstar21dev/southstar21-patches/commit/761e33e7db5169d509df0254718525961701a064))
* **YouTube Music - Settings menu:** A Performance page for older phones, with a lighter settings menu and a shortcut to Lightweight glass ([47c5a75](https://github.com/southstar21dev/southstar21-patches/commit/47c5a754186c771a56c985eb18418978816ad307))
* **YouTube Music - Settings menu:** Every settings page opens with its own animated header, and every option's "?" shows a live demo of what it does ([2d11f69](https://github.com/southstar21dev/southstar21-patches/commit/2d11f69c058ffc43ab5a238a8608de6aa01d28f3))
* **YouTube Music - Settings menu:** The settings menu gets the new look, with glass switches and sliders ([1f78a0e](https://github.com/southstar21dev/southstar21-patches/commit/1f78a0e87acc2c8b5f2555b8ae7055106462e6c3))

### 🔧 Improvements

* **Instagram - Liquid Glass:** Don't search the page for its list on every frame ([683164e](https://github.com/southstar21dev/southstar21-patches/commit/683164e68951cfd475b675487425760167dce9ea))
* **Instagram - Liquid Glass:** Redraw the blurs only when what's behind them changed ([5e6ceed](https://github.com/southstar21dev/southstar21-patches/commit/5e6ceed21994318d488238d0315c34341637ade8)), refs [#75](https://github.com/southstar21dev/southstar21-patches/issues/75) [#80](https://github.com/southstar21dev/southstar21-patches/issues/80)
* **Instagram - Look:** The Look page opens without a stutter ([3c73cc4](https://github.com/southstar21dev/southstar21-patches/commit/3c73cc4b001db427547ee8a27c7d44e42d99cf8d))
* **YouTube Music - Liquid Glass:** Redraw the glass only when something under it changed ([37f8222](https://github.com/southstar21dev/southstar21-patches/commit/37f8222042351dc342ec1912f3c369a2a71052be))

## [1.8.0-dev.11](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.10...v1.8.0-dev.11) (2026-12-20)

### 🐛 Bug Fixes

* **Instagram - Liquid Glass:** Reels comments show their glass again over a full height reel instead of a black sheet ([4cb2ac4](https://github.com/southstar21dev/southstar21-patches/commit/4cb2ac46cbd108fb44ca9dd54e9b698cac754bf3)), refs [#134](https://github.com/southstar21dev/southstar21-patches/issues/134) [#109](https://github.com/southstar21dev/southstar21-patches/issues/109)
* **Instagram - Liquid Glass:** Reels opened from a chat get the glass too, full screen under a glass reply field ([1347d41](https://github.com/southstar21dev/southstar21-patches/commit/1347d4137d0c7bb3dfa086c8fa28d9a73733f5e6)), refs [#136](https://github.com/southstar21dev/southstar21-patches/issues/136)
* **Instagram - Liquid Glass:** The GIF picker in the comments is glass too, and the comments keep their glass after it ([d403f0c](https://github.com/southstar21dev/southstar21-patches/commit/d403f0c541b8e0c67d6d2456694ee57174fac7b2)), refs [#136](https://github.com/southstar21dev/southstar21-patches/issues/136)
* **Instagram - Look:** Look's icon flies from its row into the page and back, like the other patches' icons ([28a6d0f](https://github.com/southstar21dev/southstar21-patches/commit/28a6d0f9d18fbcc8bdb2f47e612b9f000789e273))
* **Instagram - Navigation bar:** Instagram's own collapsing tab bar no longer drags the bar off to the left as it shrinks ([23cd68f](https://github.com/southstar21dev/southstar21-patches/commit/23cd68f2a39c57426e1af978c6ea942a02b355c3)), refs [#127](https://github.com/southstar21dev/southstar21-patches/issues/127)
* **Instagram - Navigation bar:** Reels reach the screen's bottom behind the bar with the gesture hint hidden ([de0d1bb](https://github.com/southstar21dev/southstar21-patches/commit/de0d1bbf7ace80200899e819cb42b5e52a570031)), refs [#133](https://github.com/southstar21dev/southstar21-patches/issues/133)
* **Instagram - Navigation bar:** Switching between Solid and Liquid Glass answers at once and fades over smoothly, and the bar in the header comes in as the page lands ([cbcdf3e](https://github.com/southstar21dev/southstar21-patches/commit/cbcdf3e299884f3e9b82e882c1835ac49635c5d0))
* **Instagram - Settings menu:** Pressed rows light up right to their card's edges, switches stay put when a setting changes, and the round buttons at the top all match ([0eaa8c5](https://github.com/southstar21dev/southstar21-patches/commit/0eaa8c5e87f1524d0c6a83f5f3a617435370ec8f))
* **YouTube Music - Settings menu:** Pressed rows light up right to their card's edges ([8f28bca](https://github.com/southstar21dev/southstar21-patches/commit/8f28bca3817be5e7c4f67e81b7ce23eb6fd26548))
* **YouTube Music - Settings menu:** Switches stay put when a setting changes, the "?" sits right by its name, and the round buttons at the top all match ([59186ec](https://github.com/southstar21dev/southstar21-patches/commit/59186ec44e0972052aed5516eb970d4a8f5be23b))

### ✨ New Features

* **Instagram - Liquid Glass:** The Liquid Glass and Look studios show their previews in a phone shaped like your own ([c344312](https://github.com/southstar21dev/southstar21-patches/commit/c34431219478f571545929158e918bcb4b68c88d))
* **Instagram - Liquid Glass:** The Liquid Glass page lists every place the glass can be, each with its own page ([04d6062](https://github.com/southstar21dev/southstar21-patches/commit/04d6062963bdc7aebd69118b16aad7ea85eb9e44))
* **Instagram - Look:** The Look page is a home page with a page for each part ([85fb282](https://github.com/southstar21dev/southstar21-patches/commit/85fb28276ecff8fc308b0aa042d61f6f3a7863ea))
* **Instagram - Settings menu:** A Performance page for older phones, with a lighter settings menu and a shortcut to the Solid bar ([75c00f6](https://github.com/southstar21dev/southstar21-patches/commit/75c00f6eaf2afccc1ba632dbdfb5b01209d93f41))
* **Instagram - Settings menu:** Every settings page opens with its own animated header, and every option has a "?" with a live demo of what it does ([242eced](https://github.com/southstar21dev/southstar21-patches/commit/242ecedb834ad728ccfa68aa32a8324b35eefffc))
* **YouTube Music - Settings menu:** A Performance page for older phones, with a lighter settings menu and a shortcut to Lightweight glass ([47c5a75](https://github.com/southstar21dev/southstar21-patches/commit/47c5a754186c771a56c985eb18418978816ad307))
* **YouTube Music - Settings menu:** Every settings page opens with its own animated header, and every option's "?" shows a live demo of what it does ([2d11f69](https://github.com/southstar21dev/southstar21-patches/commit/2d11f69c058ffc43ab5a238a8608de6aa01d28f3))

### 🔧 Improvements

* **Instagram - Look:** The Look page opens without a stutter ([3c73cc4](https://github.com/southstar21dev/southstar21-patches/commit/3c73cc4b001db427547ee8a27c7d44e42d99cf8d))

## [1.8.0-dev.10](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.9...v1.8.0-dev.10) (2026-12-18)

### ✨ New Features

* **Instagram - Liquid Glass:** Light bar on Reels: in light mode the bar keeps its light look over Reels ([24e0419](https://github.com/southstar21dev/southstar21-patches/commit/24e0419a16384869dbd63feb539975edade32872)), closes [#100](https://github.com/southstar21dev/southstar21-patches/issues/100)
* **Instagram - Reels glass:** A Frosted strip switch: off, reels stay sharp behind the bar ([7edec0d](https://github.com/southstar21dev/southstar21-patches/commit/7edec0d505ce26834c8684a84f75a2b8edb353b6)), closes [#98](https://github.com/southstar21dev/southstar21-patches/issues/98)

## [1.8.0-dev.9](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.8...v1.8.0-dev.9) (2026-12-18)

### 🐛 Bug Fixes

* **Instagram - Compatibility:** The blur under the bar is drawn plain while HushGram's frosted bands are on, so Messages, Explore and profiles no longer close Instagram ([229bb2b](https://github.com/southstar21dev/southstar21-patches/commit/229bb2bd7967587d325091011ec4d7ce9f72ced1)), refs [#115](https://github.com/southstar21dev/southstar21-patches/issues/115)

## [1.8.0-dev.8](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.7...v1.8.0-dev.8) (2026-12-18)

### 🐛 Bug Fixes

* **Instagram - Liquid Glass:** A glass part that would draw itself shows its plain look instead of closing Instagram ([fd91031](https://github.com/southstar21dev/southstar21-patches/commit/fd91031415787d4a09d496232ff2faaa1b83bfac)), refs [#115](https://github.com/southstar21dev/southstar21-patches/issues/115)

### ✨ New Features

* **Instagram - Community:** Crash reports say which glass parts were drawing, and a stopped glass loop shows in Health ([f0319b7](https://github.com/southstar21dev/southstar21-patches/commit/f0319b767cee53e212102e7c769d695e6007e9cb)), refs [#115](https://github.com/southstar21dev/southstar21-patches/issues/115)

## [1.8.0-dev.7](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.6...v1.8.0-dev.7) (2026-12-17)

### ✨ New Features

* **Instagram - Community:** Crash reports: a banner after a crash, crash logs, and the crash in bug reports ([1b80e6b](https://github.com/southstar21dev/southstar21-patches/commit/1b80e6b4c2f7bfe09e35860063c9e63a1bf0bbea)), refs [#115](https://github.com/southstar21dev/southstar21-patches/issues/115)

## [1.8.0-dev.6](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.5...v1.8.0-dev.6) (2026-12-17)

### 🐛 Bug Fixes

* **Instagram - Compatibility:** Update the HushGram list for 0.0.26 ([ff83b70](https://github.com/southstar21dev/southstar21-patches/commit/ff83b70ebb6cf2056900e87a30ac0b5c63bce1ad))
* **Instagram - Reels glass:** Suggestions in Reels sit above the bar ([#108](https://github.com/southstar21dev/southstar21-patches/issues/108)) ([417c53a](https://github.com/southstar21dev/southstar21-patches/commit/417c53a2d747456d8863a0405755b4227c619329))
* **Instagram - Reels glass:** The 2x speed hint keeps its text while locking and unlocking ([#107](https://github.com/southstar21dev/southstar21-patches/issues/107)) ([99f6813](https://github.com/southstar21dev/southstar21-patches/commit/99f681332ff4978ce20778a610a6c3a318113fec))
* **Instagram - Seek bar on every reel:** HushGram's Keep a seek bar on Reels patches next to ours again ([be7f5e2](https://github.com/southstar21dev/southstar21-patches/commit/be7f5e20d7fb4ff6882300ac26abdb909a58976a))
* **Instagram - View profile picture:** Opening a profile picture no longer crashes Instagram 459 ([e22bf01](https://github.com/southstar21dev/southstar21-patches/commit/e22bf01ae075ccc58d167445dda29c9c36db0024))

## [1.8.0-dev.5](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.4...v1.8.0-dev.5) (2026-12-16)

### ✨ New Features

* **Instagram - Settings menu:** A new look for the settings menu, with glass switches and sliders ([d295eb6](https://github.com/southstar21dev/southstar21-patches/commit/d295eb634aa4456f90441925a8acee9b03e930f1))
* **Instagram:** Support Instagram 459.0.0.47.68 ([c08118b](https://github.com/southstar21dev/southstar21-patches/commit/c08118b2e61cf6cd6308bf29aba69cf4dd82f8e5))
* **YouTube Music - Settings menu:** The settings menu gets the new look, with glass switches and sliders ([1f78a0e](https://github.com/southstar21dev/southstar21-patches/commit/1f78a0e87acc2c8b5f2555b8ae7055106462e6c3))

## [1.8.0-dev.4](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.3...v1.8.0-dev.4) (2026-12-12)

### 🐛 Bug Fixes

* **Instagram - Glass chats:** Bring Glass chats to Instagram's newer chat screen ([b109768](https://github.com/southstar21dev/southstar21-patches/commit/b1097684a54e2d0e23e4bca1df19ffd44a50a470)), refs [#97](https://github.com/southstar21dev/southstar21-patches/issues/97)
* **Instagram - Reels glass:** Blur the strip under reels at half resolution ([f934064](https://github.com/southstar21dev/southstar21-patches/commit/f9340644a91d9a07f9461987c0d6a7754b0b9ff3)), refs [#79](https://github.com/southstar21dev/southstar21-patches/issues/79) [#98](https://github.com/southstar21dev/southstar21-patches/issues/98)
* **Instagram - Reels glass:** Keep the 2x speed text above the bar ([0da229f](https://github.com/southstar21dev/southstar21-patches/commit/0da229f2f299dc2ebab34946a3bf09dc1a235ff3)), refs [#89](https://github.com/southstar21dev/southstar21-patches/issues/89) [#99](https://github.com/southstar21dev/southstar21-patches/issues/99)

### ✨ New Features

* **Instagram - Glass seek bar:** Glass seek bar on Reels with haptics ([8ff2bf5](https://github.com/southstar21dev/southstar21-patches/commit/8ff2bf5e47a0543bcc07ef84717aa1f3e2da6d81))
* **Instagram - Seek bar on every reel:** Keep a seek bar under short reels too ([d35dd5d](https://github.com/southstar21dev/southstar21-patches/commit/d35dd5d18be2bd37aeb1dc63173c9aeaccebeccd))
* **YouTube Music - Lock screen art:** Show the playing song's album art on the lock screen ([761e33e](https://github.com/southstar21dev/southstar21-patches/commit/761e33e7db5169d509df0254718525961701a064))

## [1.8.0-dev.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.2...v1.8.0-dev.3) (2026-12-12)

### 🐛 Bug Fixes

* **Instagram - Health:** Count my posted known issues in the Health row and patch list ([c83c4f4](https://github.com/southstar21dev/southstar21-patches/commit/c83c4f427b8e9bb7f2e960b6594f19f30c273bff))
* **Instagram:** avoid solid header fill when stories tray is empty or hidden by @DrakeRamorayJr ([073d679](https://github.com/southstar21dev/southstar21-patches/commit/073d679dec2c8eef235301c0babc0008ae0da9f3))

## [1.8.0-dev.2](https://github.com/southstar21dev/southstar21-patches/compare/v1.8.0-dev.1...v1.8.0-dev.2) (2026-12-11)

### 🐛 Bug Fixes

* **Instagram - Compatibility:** HushGram and Piko overlaps say the right thing and keep picks from undoing each other ([8b673bf](https://github.com/southstar21dev/southstar21-patches/commit/8b673bf620487a330139f6b5a8a85270462e4b9c))
* **Instagram - Conscious gate:** Conscious gate forgets closed screens, keeps the day across clock changes and fits short screens ([250cf5b](https://github.com/southstar21dev/southstar21-patches/commit/250cf5b5e0e4f224618c44c89bf1549208688737))
* **Instagram - Disable Reels:** Block Reels player lets the Reels tab through, and the settings say where each part applies ([58858e6](https://github.com/southstar21dev/southstar21-patches/commit/58858e61dc91e87741c25d6c6a9651b8907a947d))
* **Instagram - Hide ads:** Hide ads keeps working when the group chat button moves, and says what it hides ([b74c837](https://github.com/southstar21dev/southstar21-patches/commit/b74c837ec020eea9760a868b0259f344a26ee51a))
* **Instagram - Hide navigation buttons:** Navigation buttons list the tabs in the bar's order and add one listener per button ([2b27e3c](https://github.com/southstar21dev/southstar21-patches/commit/2b27e3cbc949d0c300d7ea3bf08995de7982ea74))
* **Instagram - Liquid Glass:** Bring Glass chats back, and say in Health when a chat can't get it ([064ac29](https://github.com/southstar21dev/southstar21-patches/commit/064ac29a05a88aa567ad089306a3d746b834479d)), refs [#97](https://github.com/southstar21dev/southstar21-patches/issues/97)
* **Instagram - Liquid Glass:** Glass garage, Glass studio and build pictures: glass for Solid users, real widths, hints and safer build codes ([62ba871](https://github.com/southstar21dev/southstar21-patches/commit/62ba87126d82976f0dff3fd7c34edeb3703c9b26))
* **Instagram - Liquid Glass:** Header, Reels and sheet glass put everything back when they fail, and let go of old pages ([c35fe62](https://github.com/southstar21dev/southstar21-patches/commit/c35fe629695ed3c460b83350483e275e60b37d1e))
* **Instagram - Liquid Glass:** The glass bar: margins, bottom gap, real-scroll Shrink and Hide, the capsule behind the icons and no leaked screens ([b137960](https://github.com/southstar21dev/southstar21-patches/commit/b137960f21093def466100bc692be42144584ae0))
* **Instagram - Look:** Look keeps working part by part, loads less at startup and in the studio, and says what it does ([3c8a849](https://github.com/southstar21dev/southstar21-patches/commit/3c8a849e19e9d45c0183d7750198ad3c3d1ae7c8))
* **Instagram - Mascot:** Mascot works with TalkBack, stays clear of the tab icons and says what it really does ([c8baac4](https://github.com/southstar21dev/southstar21-patches/commit/c8baac4fabad64aeff09f00c314bcf0d1abec8e2))
* **Instagram - View profile picture:** View profile picture stops its spinner, animates zoom and sizes its badge like the story plus ([ef9e49e](https://github.com/southstar21dev/southstar21-patches/commit/ef9e49eeefc375d1cc3fca63ead51e1fe71afe1b))
* **Instagram:** One patch registry, a background thread helper, id lookups and per-feature log tags ([7b7667a](https://github.com/southstar21dev/southstar21-patches/commit/7b7667a479567ecd6a5c9a9f19015d4567df2874))
* **Instagram:** One shared settings kit and glass helpers for both apps, with disabled guards, font-scaled labels and knob-only slider taps ([4306755](https://github.com/southstar21dev/southstar21-patches/commit/430675575cabc483a00fe76be8c53bd937b1d1e0))
* **Instagram:** Signature check and build expired popup: plainer descriptions ([dcb3450](https://github.com/southstar21dev/southstar21-patches/commit/dcb345042d320cb32f28874fd9da6c74c8af0b3a))
* **YouTube Music - Hide Ask Music:** Show the player's spacer with its button when switched off ([0f75e36](https://github.com/southstar21dev/southstar21-patches/commit/0f75e36593268245e79dbb4e0b51f3554bd477cf))
* **YouTube Music - Hide Home background:** Hide Home background hides the picture again when it comes back without a layout ([e889174](https://github.com/southstar21dev/southstar21-patches/commit/e889174e8106b21139392f8d9632203e520c5390))
* **YouTube Music - Hide Home shelves:** Hidden shelves only hide on Home, and the menu counts the hidden prompts ([3e39f59](https://github.com/southstar21dev/southstar21-patches/commit/3e39f59a1bfcc639ed3b824f5608b66261a14e79))
* **YouTube Music - Library tweaks:** Pick the chip with exactly the noted label and pass on its accessibility data ([5c343c9](https://github.com/southstar21dev/southstar21-patches/commit/5c343c9ba6f886e85184c2f544fcf64e10bec707))
* **YouTube Music - Liquid Glass:** The dock in landscape, late player pages, padded lists, a smoother backdrop and refraction defaults like Instagram's ([d93ee36](https://github.com/southstar21dev/southstar21-patches/commit/d93ee3608a8c1ef84b19fc7a99089354cbd95fef))
* **YouTube Music - List cover size:** Keep search rows at their own size and find the row binders without a class name ([10cab4d](https://github.com/southstar21dev/southstar21-patches/commit/10cab4d8693fa4bb81c7c0cd3131bf74d962335e))
* **YouTube Music - Notification tweaks:** Say the repeat button needs Android 13, and don't reuse the last song's color ([c31cc05](https://github.com/southstar21dev/southstar21-patches/commit/c31cc0555ced4370bbf7686ec56c96cbb0d1cc68))
* **YouTube Music - Player tweaks:** Player tweaks fail feature by feature, show the real button order and keep their labels clear of the glass ([0e1e3ab](https://github.com/southstar21dev/southstar21-patches/commit/0e1e3abd8fbb997094ae8f052a33864674f986cd))
* **YouTube Music - Settings menu:** The menu matches Instagram's spacing and names, asks before restarting and lets go of closed screens ([9dfa07d](https://github.com/southstar21dev/southstar21-patches/commit/9dfa07da9981bb182db507d2e3d6bee5802f4034))
* **YouTube Music:** Only offer 9.46.51, start each patch on its own and share the Litho and resource helpers ([e2ebff5](https://github.com/southstar21dev/southstar21-patches/commit/e2ebff5767e087c5e8dbf6234d9377bb9eb4f96d))

### ✨ New Features

* **Instagram - Community:** Community and bug reports keep their privacy promises, can be cancelled and show what gets posted ([a6f9ea1](https://github.com/southstar21dev/southstar21-patches/commit/a6f9ea1deee73a93f59864eb0ec925de77b0da8d))
* **Instagram - Health:** A Health page and notes for features that stop working, with my status messages ([d5b290b](https://github.com/southstar21dev/southstar21-patches/commit/d5b290b06d4b2662b8d9c13ebc4ba17621a2eb6f))
* **Instagram:** add Thin top edge option for Edge only by @DrakeRamorayJr ([3df1110](https://github.com/southstar21dev/southstar21-patches/commit/3df11107a0ec826bda8ad6bdf92bffd2e6dc6426))
* **Instagram:** The settings menu: greyed-out rows that don't apply, better search, right-to-left, 48dp targets and steadier restart and undo ([76c5871](https://github.com/southstar21dev/southstar21-patches/commit/76c5871659932e465eba2bf679eb58b4f3de6338))

## [1.8.0-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.3...v1.8.0-dev.1) (2026-12-10)

### 🐛 Bug Fixes

* **Instagram - Bug reports:** Leave settings that may identify someone out of reports ([e719560](https://github.com/southstar21dev/southstar21-patches/commit/e7195606a6ffffd081d0f3f3bb7eb9dd5b426056))
* **Instagram - Conscious gate:** Pause the feed's videos behind the gate too ([c5a3a8d](https://github.com/southstar21dev/southstar21-patches/commit/c5a3a8dcb09922418a8af127ce10871c0668073c)), refs [#84](https://github.com/southstar21dev/southstar21-patches/issues/84) [#60](https://github.com/southstar21dev/southstar21-patches/issues/60)
* **Instagram - Liquid Glass:** Fill the screen on Reels every time ([c4a9470](https://github.com/southstar21dev/southstar21-patches/commit/c4a9470ea28e0d12f5e096c9839a152eb6ffff67)), refs [#72](https://github.com/southstar21dev/southstar21-patches/issues/72)
* **Instagram - Liquid Glass:** Glass comments on slow phones too ([47e6cf6](https://github.com/southstar21dev/southstar21-patches/commit/47e6cf684dc879a8b0a711458988b62e10c89834)), refs [#74](https://github.com/southstar21dev/southstar21-patches/issues/74)
* **Instagram - Liquid Glass:** Keep the feed in place after closing a story ([47864c1](https://github.com/southstar21dev/southstar21-patches/commit/47864c10a8749ffcd292abfe765adb3690a32ed3)), refs [#73](https://github.com/southstar21dev/southstar21-patches/issues/73)
* **Instagram - Liquid Glass:** Keep the status bar frosted with Edge only ([bcff726](https://github.com/southstar21dev/southstar21-patches/commit/bcff72658fd4ebd64c332b864e55af981cf2fc01))
* **Instagram - Liquid Glass:** Move the header buttons along on the swipe to the camera ([a2d1a34](https://github.com/southstar21dev/southstar21-patches/commit/a2d1a34167127ede4e8f00509ddbd73577d801ea)), refs [#59](https://github.com/southstar21dev/southstar21-patches/issues/59)
* **Instagram - Liquid Glass:** No smear of the feed in the header's glass circles over the tray ([7c8012a](https://github.com/southstar21dev/southstar21-patches/commit/7c8012a1f8290087b00445ef10435c3397f9062f))
* **YouTube Music - Liquid Glass:** Patch alongside Morphe Patches' Navigation bar ([cefe420](https://github.com/southstar21dev/southstar21-patches/commit/cefe420a088300af0abf5a38d540bc66edc8fb47))
* **YouTube Music - Player tweaks:** Fades that work next to Morphe Patches ([3ad3ead](https://github.com/southstar21dev/southstar21-patches/commit/3ad3eadc6c705b93b09517e8622815245949c19a))

### ✨ New Features

* **Instagram - Compatibility:** Piko support, overlaps you choose, and a redesigned page ([7eb210c](https://github.com/southstar21dev/southstar21-patches/commit/7eb210cf4abdbad0e8f44a5405154370a69083ce)), refs [#79](https://github.com/southstar21dev/southstar21-patches/issues/79)
* **Instagram - Hide ads:** Option to hide the group chat button in the share sheet ([6620ac4](https://github.com/southstar21dev/southstar21-patches/commit/6620ac46df91d0c36f1935bcb506a2e3079534bf))
* **Instagram - Liquid Glass:** Glass chats, frosted screen edges and full screen opened reels ([21d284f](https://github.com/southstar21dev/southstar21-patches/commit/21d284fed049da8e8a0f0f01e484d28e63a7ae47))
* **Instagram - Look:** New patch to give Instagram a look of your own ([d4c21ad](https://github.com/southstar21dev/southstar21-patches/commit/d4c21ad88e58dd46e5408856edb875e2da7f4eb4))
* **Instagram:** add Edge only option for the edge blur by @DrakeRamorayJr ([2efc11b](https://github.com/southstar21dev/southstar21-patches/commit/2efc11ba02b393b8f40748fd2bcafda3c119e0f2))
* **Instagram:** add Hide option for the floating bar on scroll by @DrakeRamorayJr ([584336c](https://github.com/southstar21dev/southstar21-patches/commit/584336ca568cfe54f06fef7461ef7b86ece7b93b))
* **Instagram:** add option to hide the status bar on scroll by @DrakeRamorayJr ([157eb75](https://github.com/southstar21dev/southstar21-patches/commit/157eb753ed9fe87abe9f796e6a14dd4c169c1717))
* **YouTube Music - Compatibility:** A Compatibility page for Morphe Patches' settings ([bf3986c](https://github.com/southstar21dev/southstar21-patches/commit/bf3986c7a8b8df79ac4922ea0bb20c195c1fbad3))

### 🔧 Improvements

* **Instagram - Liquid Glass:** Don't search the page for its list on every frame ([683164e](https://github.com/southstar21dev/southstar21-patches/commit/683164e68951cfd475b675487425760167dce9ea))
* **Instagram - Liquid Glass:** Redraw the blurs only when what's behind them changed ([5e6ceed](https://github.com/southstar21dev/southstar21-patches/commit/5e6ceed21994318d488238d0315c34341637ade8)), refs [#75](https://github.com/southstar21dev/southstar21-patches/issues/75) [#80](https://github.com/southstar21dev/southstar21-patches/issues/80)
* **YouTube Music - Liquid Glass:** Redraw the glass only when something under it changed ([37f8222](https://github.com/southstar21dev/southstar21-patches/commit/37f8222042351dc342ec1912f3c369a2a71052be))

## [1.7.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.2...v1.7.3) (2026-12-06)

### 🐛 Bug Fixes

* **Instagram:** Open the menu from a row in Settings and activity, under HushGram's ([ce5f6f1](https://github.com/southstar21dev/southstar21-patches/commit/ce5f6f160722d1d0991eebaa321c291d92ddd626))

## [1.7.2](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.1...v1.7.2) (2026-12-06)

### 🐛 Bug Fixes

* **Instagram - Mascot:** Include it by default in Morphe Manager ([297182a](https://github.com/southstar21dev/southstar21-patches/commit/297182a09cb7490298b8d1f685d5a936911eb4d7))

## [1.7.2-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.1...v1.7.2-dev.1) (2026-12-06)

### 🐛 Bug Fixes

* **Instagram - Mascot:** Include it by default in Morphe Manager ([297182a](https://github.com/southstar21dev/southstar21-patches/commit/297182a09cb7490298b8d1f685d5a936911eb4d7))

## [1.7.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0...v1.7.1) (2026-12-06)

### 🐛 Bug Fixes

* **Instagram - Community:** Ask for a bug report title of at least 3 words, without "bug:" ([9fee5cc](https://github.com/southstar21dev/southstar21-patches/commit/9fee5cce2e67bd74dbd7143c0191ce2d79c96a67))
* **Instagram:** Show the whole minor version in What's new after updating from an older version ([e7d7559](https://github.com/southstar21dev/southstar21-patches/commit/e7d7559199cf8fafc8804651d3876814ae3194f4))

## [1.7.1-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0...v1.7.1-dev.1) (2026-12-06)

### 🐛 Bug Fixes

* **Instagram - Community:** Ask for a bug report title of at least 3 words, without "bug:" ([9fee5cc](https://github.com/southstar21dev/southstar21-patches/commit/9fee5cce2e67bd74dbd7143c0191ce2d79c96a67))
* **Instagram:** Show the whole minor version in What's new after updating from an older version ([e7d7559](https://github.com/southstar21dev/southstar21-patches/commit/e7d7559199cf8fafc8804651d3876814ae3194f4))

## [1.7.0](https://github.com/southstar21dev/southstar21-patches/compare/v1.6.0...v1.7.0) (2026-12-06)

### 🐛 Bug Fixes

* **Instagram:** Blur behind the Instagram welcome on phones without window blur ([38a84e4](https://github.com/southstar21dev/southstar21-patches/commit/38a84e409cfef9e2dcfade69db8e9889fde56d3b))
* **Instagram:** Leave "Instagram -" out of patch names in the in-app changelog ([ac92a99](https://github.com/southstar21dev/southstar21-patches/commit/ac92a99bf60f124a1fafe9b5d9db0fb834c80049))
* **Instagram:** Let sheets be pulled down over lists of rows ([90244ee](https://github.com/southstar21dev/southstar21-patches/commit/90244ee64d171f27775feb0b683a456114e83a6b))
* **Instagram:** Keep a patch's own switch when resetting its page ([246341f](https://github.com/southstar21dev/southstar21-patches/commit/246341fc21f9aebe3a613bdcce4d270fce86f012))
* **Instagram:** Keep a settings icon on its row when the list scrolls mid-flight ([2e8ce88](https://github.com/southstar21dev/southstar21-patches/commit/2e8ce88b104e8a30236231731c8b3f2f2314eb62))
* **Instagram:** Keep bottom sheets from moving twice when the keyboard opens ([21b3b70](https://github.com/southstar21dev/southstar21-patches/commit/21b3b700b8b36af24a303ed609fb703579203450))
* **Instagram:** Keep stock Reels under the solid bar unless asked for ([e3c8538](https://github.com/southstar21dev/southstar21-patches/commit/e3c8538cf4d4c764d5ea01d9a52080dab3631288))
* **Instagram:** Keep the DM inbox's Instants above the solid bar ([654ee2f](https://github.com/southstar21dev/southstar21-patches/commit/654ee2fa58164111a29c9b1f3bde2f200fd1c0ec))
* **Instagram:** Keep the solid bar's Reels seek bar right on top of the bar ([741c002](https://github.com/southstar21dev/southstar21-patches/commit/741c0023d9c5af68006583e30962d7221c73faa3)), closes [#44](https://github.com/southstar21dev/southstar21-patches/issues/44)
* **Instagram:** Keep the words on the glass sheets readable at low Milk ([70ae868](https://github.com/southstar21dev/southstar21-patches/commit/70ae8681e241c41f3161c7391c87781169b019c8))
* **Instagram:** Let the lens be dragged on a theme's page ([91de10c](https://github.com/southstar21dev/southstar21-patches/commit/91de10ce54399369145c6796c3e171706c324447))
* **Instagram:** Lift the Instants stack on its first frame in the DM inbox ([a5a6946](https://github.com/southstar21dev/southstar21-patches/commit/a5a69469c6a69418813473d6b3390b3c100c2ed8))
* **Instagram:** Shorten the Community themes patch description ([1f4c0c2](https://github.com/southstar21dev/southstar21-patches/commit/1f4c0c2ec68edace1d2bc5fa8a5aa269a0cd8afb))
* **Instagram:** Stop the sheet previews in the Glass studio from losing an edge ([dc768c1](https://github.com/southstar21dev/southstar21-patches/commit/dc768c12b0130a0fa6a052fd74f4d57fe3e4d519))
* **Instagram:** Tidy up the Community pages and sheets ([a6591df](https://github.com/southstar21dev/southstar21-patches/commit/a6591df59007acfb49b3b99ddf08904e37561519))
* **YouTube Music:** Build with Morphe Patcher 2.8.2 ([7b417ce](https://github.com/southstar21dev/southstar21-patches/commit/7b417ce8a32fa7b56bce6813601cdbcc31a9766c))
* **YouTube Music:** Center the player's icons only once their labels are gone ([b0d7123](https://github.com/southstar21dev/southstar21-patches/commit/b0d7123464c4ca0ef067c119f607aa2e96fe0adc))
* **YouTube Music:** Make icon-only buttons as narrow as their icons ([849daaf](https://github.com/southstar21dev/southstar21-patches/commit/849daaf1f5d6dcda383fdab68ac257c36d845240))

### ✨ New Features

* **Instagram:** Add a Community section at the top of the settings menu ([6ced2ae](https://github.com/southstar21dev/southstar21-patches/commit/6ced2aeb94f361a688b9d4cb6ab55f7be30d33f8))
* **Instagram:** Add the Community themes patch ([cdc5b17](https://github.com/southstar21dev/southstar21-patches/commit/cdc5b1723c42268be3546fc45fba780c20f1c881))
* **Instagram:** Animate the Instagram settings menu and add search ([43c1ba0](https://github.com/southstar21dev/southstar21-patches/commit/43c1ba02f4fe997f157b9c76575eff2c52650c09))
* **Instagram - Community themes:** Agree to the privacy policy in the app ([74aa12e](https://github.com/southstar21dev/southstar21-patches/commit/74aa12e9572e8af633716b45094be159ec98ba66))
* **Instagram:** Include Community themes and Conscious gate by default ([d73fb87](https://github.com/southstar21dev/southstar21-patches/commit/d73fb87b4c3d02c92987d4b3812276bf76f99467))
* **Instagram - Community themes:** Report bugs from the app, synced with GitHub issues ([d7c4067](https://github.com/southstar21dev/southstar21-patches/commit/d7c4067ae7bfd7dc399970b00844176ceb7c18f2))
* **Instagram - Community:** Rename Community themes to Community, with bug reports in its description ([1cd1de3](https://github.com/southstar21dev/southstar21-patches/commit/1cd1de325fb8c007370f35fac41a55162c30eb99))
* **Instagram:** Make sharing a build quicker ([c1585ce](https://github.com/southstar21dev/southstar21-patches/commit/c1585ce825381692777cfdcd32a6bff6bf8e20f5))
* **Instagram:** Mark Community as a beta and link its privacy policy ([2d40508](https://github.com/southstar21dev/southstar21-patches/commit/2d4050869003f65f5c5649d858748043f9f2b806))
* **Instagram - Mascot:** Add a little drawn friend that lives on the tab bar ([7ccaed9](https://github.com/southstar21dev/southstar21-patches/commit/7ccaed94c6d5de90e18ec9e597f1386b1c4fd91c))
* **Instagram:** Put Community at the top of the settings menu ([d280b03](https://github.com/southstar21dev/southstar21-patches/commit/d280b030256bf03dfa0d47b0cf30031f8f74fdf7))
* **Instagram:** Put my builds next to the starter builds in the garage ([ee46fc3](https://github.com/southstar21dev/southstar21-patches/commit/ee46fc3cac0ea355cd7f57ec36a5dad2f6db1943))
* **Instagram:** Redesign the Community gallery ([62ebc14](https://github.com/southstar21dev/southstar21-patches/commit/62ebc142c920a9317205c5f2cc51e5059cdd093c))
* **Instagram:** Run Reels behind the solid bar too ([c8cd404](https://github.com/southstar21dev/southstar21-patches/commit/c8cd404f38d5b4436afe06e03e74c215f7fa8e82))
* **Instagram:** Save, share and load glass builds in the garage ([2174af6](https://github.com/southstar21dev/southstar21-patches/commit/2174af6faafe6531c6c743da21e209dd0231ba27))
* **Instagram:** Settings redesign ([ad9b20e](https://github.com/southstar21dev/southstar21-patches/commit/ad9b20ef0c0a0770841c2420f60d14f3c361cd56))
* **Instagram:** Settings redesign for Community ([54fd906](https://github.com/southstar21dev/southstar21-patches/commit/54fd906c0658997b3135d25581956085259a8119))
* **Instagram:** Settings redesign for Liquid Glass, now the Glass studio ([a87570b](https://github.com/southstar21dev/southstar21-patches/commit/a87570b47552434867d5de12edd32d75cad49fe6))
* **Instagram:** Settings redesign for the Glass garage ([0c81b1b](https://github.com/southstar21dev/southstar21-patches/commit/0c81b1b9b7696caacb76830436464b74ed6712fc))
* **Instagram:** Settings redesign for the Glass studio's previews ([15957e2](https://github.com/southstar21dev/southstar21-patches/commit/15957e23e5f5dc1746d083209a35f040d1765000))
* **Instagram:** Show a splash while Instagram restarts to apply changes ([0b6a10e](https://github.com/southstar21dev/southstar21-patches/commit/0b6a10e6ef52b7cf7e6258b5fc436d1922d388ef))
* **Instagram:** Show Community themes on posters and match the other pages ([7a4e1ce](https://github.com/southstar21dev/southstar21-patches/commit/7a4e1ce17df92e3189fa5bc57aa1637e5e7bec2d))
* **Instagram:** Show the patches version at the top of the settings menu ([5b5298f](https://github.com/southstar21dev/southstar21-patches/commit/5b5298f31544d556e7f59045bf847d443a333a82))
* **Spotify:** Drop the Spotify patch ([0e51ad3](https://github.com/southstar21dev/southstar21-patches/commit/0e51ad386cdb26ec25a7a684b3930a82dd4c002b))
* **Instagram:** Tune the Liquid Glass bar in a full screen Glass garage ([100ed9d](https://github.com/southstar21dev/southstar21-patches/commit/100ed9d792e8cbe3f505473275bfb33f3fc52f88))
* **Instagram:** Use one Beta badge across the settings ([1cf81d5](https://github.com/southstar21dev/southstar21-patches/commit/1cf81d5e00fa4fed7c519abc853f40630e313067))
* **Instagram:** Welcome new users and show what's new after updates ([1abfd90](https://github.com/southstar21dev/southstar21-patches/commit/1abfd9098641504a8a5344e62f997d87df11c318))
* **YouTube Music:** Add a thicker seek bar and bold times to Player tweaks ([41c7ddb](https://github.com/southstar21dev/southstar21-patches/commit/41c7ddb4a01418e2b0f9af38ce395f6c11e2dfa3))
* **YouTube Music:** Add player, notification and Home tweaks ([0a278a0](https://github.com/southstar21dev/southstar21-patches/commit/0a278a077de72bc0b0e5492684d246acc11188b1))
* **YouTube Music:** Settings redesign, Hide Home shelves, Library tweaks and more player options ([#50](https://github.com/southstar21dev/southstar21-patches/issues/50)) ([1f7f10f](https://github.com/southstar21dev/southstar21-patches/commit/1f7f10ff1e4bf16e794e90ee9ea6939ea2ab4195))

### 🔧 Improvements

* **Instagram:** Let the tab bar's glass rest while nothing behind it changes ([1de76df](https://github.com/southstar21dev/southstar21-patches/commit/1de76df7b10e163947c9724f8011ec563098612f))
* **Instagram:** Open the Instagram settings menu over a still of the app ([b5ce8c5](https://github.com/southstar21dev/southstar21-patches/commit/b5ce8c500002c9982229649cac5a365e2de437b6))
* **Instagram:** Smooth out going back to Community pages ([fc78163](https://github.com/southstar21dev/southstar21-patches/commit/fc7816311b22de6c28443ee59fb661899e918869))
* **Instagram:** Stop still bar previews from redrawing while a page scrolls ([4b87195](https://github.com/southstar21dev/southstar21-patches/commit/4b87195a0b6c6220d07d010fa15dc4c8727bba10))

## [1.7.0-dev.14](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.13...v1.7.0-dev.14) (2026-12-06)

### ✨ New Features

* **Instagram - Community:** Rename Community themes to Community, with bug reports in its description ([1cd1de3](https://github.com/southstar21dev/southstar21-patches/commit/1cd1de325fb8c007370f35fac41a55162c30eb99))
* **Spotify:** Drop the Spotify patch ([0e51ad3](https://github.com/southstar21dev/southstar21-patches/commit/0e51ad386cdb26ec25a7a684b3930a82dd4c002b))

## [1.7.0-dev.13](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.12...v1.7.0-dev.13) (2026-12-06)

### 🐛 Bug Fixes

* **Instagram:** Let sheets be pulled down over lists of rows ([90244ee](https://github.com/southstar21dev/southstar21-patches/commit/90244ee64d171f27775feb0b683a456114e83a6b))

### ✨ New Features

* **Instagram - Community themes:** Report bugs from the app, synced with GitHub issues ([d7c4067](https://github.com/southstar21dev/southstar21-patches/commit/d7c4067ae7bfd7dc399970b00844176ceb7c18f2))

## [1.7.0-dev.12](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.11...v1.7.0-dev.12) (2026-12-06)

### 🐛 Bug Fixes

* **Instagram:** Leave "Instagram -" out of patch names in the in-app changelog ([ac92a99](https://github.com/southstar21dev/southstar21-patches/commit/ac92a99bf60f124a1fafe9b5d9db0fb834c80049))

## [1.7.0-dev.11](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.10...v1.7.0-dev.11) (2026-12-06)

### 🐛 Bug Fixes

* **Instagram:** Keep a patch's own switch when resetting its page ([246341f](https://github.com/southstar21dev/southstar21-patches/commit/246341fc21f9aebe3a613bdcce4d270fce86f012))

### ✨ New Features

* **Instagram - Mascot:** Add a little drawn friend that lives on the tab bar ([7ccaed9](https://github.com/southstar21dev/southstar21-patches/commit/7ccaed94c6d5de90e18ec9e597f1386b1c4fd91c))
* **Instagram:** Use one Beta badge across the settings ([1cf81d5](https://github.com/southstar21dev/southstar21-patches/commit/1cf81d5e00fa4fed7c519abc853f40630e313067))

## [1.7.0-dev.10](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.9...v1.7.0-dev.10) (2026-12-06)

### 🐛 Bug Fixes

* **YouTube Music:** Build with Morphe Patcher 2.8.2 ([7b417ce](https://github.com/southstar21dev/southstar21-patches/commit/7b417ce8a32fa7b56bce6813601cdbcc31a9766c))

### ✨ New Features

* **YouTube Music:** Add a thicker seek bar and bold times to Player tweaks ([41c7ddb](https://github.com/southstar21dev/southstar21-patches/commit/41c7ddb4a01418e2b0f9af38ce395f6c11e2dfa3))
* **YouTube Music:** Settings redesign, Hide Home shelves, Library tweaks and more player options ([#50](https://github.com/southstar21dev/southstar21-patches/issues/50)) ([1f7f10f](https://github.com/southstar21dev/southstar21-patches/commit/1f7f10ff1e4bf16e794e90ee9ea6939ea2ab4195))

## [1.7.0-dev.9](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.8...v1.7.0-dev.9) (2026-12-05)

### ✨ New Features

* **Instagram - Community themes:** Agree to the privacy policy in the app ([74aa12e](https://github.com/southstar21dev/southstar21-patches/commit/74aa12e9572e8af633716b45094be159ec98ba66))
* **Instagram:** Include Community themes and Conscious gate by default ([d73fb87](https://github.com/southstar21dev/southstar21-patches/commit/d73fb87b4c3d02c92987d4b3812276bf76f99467))

## [1.7.0-dev.8](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.7...v1.7.0-dev.8) (2026-12-05)

### 🐛 Bug Fixes

* **Instagram:** Keep the solid bar's Reels seek bar right on top of the bar ([741c002](https://github.com/southstar21dev/southstar21-patches/commit/741c0023d9c5af68006583e30962d7221c73faa3)), closes [#44](https://github.com/southstar21dev/southstar21-patches/issues/44)

### ✨ New Features

* **Instagram:** Put Community at the top of the settings menu ([d280b03](https://github.com/southstar21dev/southstar21-patches/commit/d280b030256bf03dfa0d47b0cf30031f8f74fdf7))

## [1.7.0-dev.7](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.6...v1.7.0-dev.7) (2026-12-05)

### 🐛 Bug Fixes

* **Instagram:** Keep the words on the glass sheets readable at low Milk ([70ae868](https://github.com/southstar21dev/southstar21-patches/commit/70ae8681e241c41f3161c7391c87781169b019c8))
* **Instagram:** Stop the sheet previews in the Glass studio from losing an edge ([dc768c1](https://github.com/southstar21dev/southstar21-patches/commit/dc768c12b0130a0fa6a052fd74f4d57fe3e4d519))

### ✨ New Features

* **Instagram:** Settings redesign ([ad9b20e](https://github.com/southstar21dev/southstar21-patches/commit/ad9b20ef0c0a0770841c2420f60d14f3c361cd56))
* **Instagram:** Settings redesign for Community ([54fd906](https://github.com/southstar21dev/southstar21-patches/commit/54fd906c0658997b3135d25581956085259a8119))
* **Instagram:** Settings redesign for Liquid Glass, now the Glass studio ([a87570b](https://github.com/southstar21dev/southstar21-patches/commit/a87570b47552434867d5de12edd32d75cad49fe6))
* **Instagram:** Settings redesign for the Glass garage ([0c81b1b](https://github.com/southstar21dev/southstar21-patches/commit/0c81b1b9b7696caacb76830436464b74ed6712fc))
* **Instagram:** Settings redesign for the Glass studio's previews ([15957e2](https://github.com/southstar21dev/southstar21-patches/commit/15957e23e5f5dc1746d083209a35f040d1765000))

### 🔧 Improvements

* **Instagram:** Let the tab bar's glass rest while nothing behind it changes ([1de76df](https://github.com/southstar21dev/southstar21-patches/commit/1de76df7b10e163947c9724f8011ec563098612f))

## [1.7.0-dev.6](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.5...v1.7.0-dev.6) (2026-12-05)

### 🐛 Bug Fixes

* **YouTube Music:** Center the player's icons only once their labels are gone ([b0d7123](https://github.com/southstar21dev/southstar21-patches/commit/b0d7123464c4ca0ef067c119f607aa2e96fe0adc))
* **YouTube Music:** Make icon-only buttons as narrow as their icons ([849daaf](https://github.com/southstar21dev/southstar21-patches/commit/849daaf1f5d6dcda383fdab68ac257c36d845240))

### ✨ New Features

* **YouTube Music:** Add player, notification and Home tweaks ([0a278a0](https://github.com/southstar21dev/southstar21-patches/commit/0a278a077de72bc0b0e5492684d246acc11188b1))

## [1.7.0-dev.5](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.4...v1.7.0-dev.5) (2026-12-04)

### 🐛 Bug Fixes

* **Instagram:** Keep the DM inbox's Instants above the solid bar ([654ee2f](https://github.com/southstar21dev/southstar21-patches/commit/654ee2fa58164111a29c9b1f3bde2f200fd1c0ec))
* **Instagram:** Lift the Instants stack on its first frame in the DM inbox ([a5a6946](https://github.com/southstar21dev/southstar21-patches/commit/a5a69469c6a69418813473d6b3390b3c100c2ed8))

## [1.7.0-dev.4](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.3...v1.7.0-dev.4) (2026-12-04)

### 🐛 Bug Fixes

* **Instagram:** Keep stock Reels under the solid bar unless asked for ([e3c8538](https://github.com/southstar21dev/southstar21-patches/commit/e3c8538cf4d4c764d5ea01d9a52080dab3631288))

## [1.7.0-dev.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.2...v1.7.0-dev.3) (2026-12-04)

### 🐛 Bug Fixes

* **Instagram:** Blur behind the Instagram welcome on phones without window blur ([38a84e4](https://github.com/southstar21dev/southstar21-patches/commit/38a84e409cfef9e2dcfade69db8e9889fde56d3b))
* **Instagram:** Keep bottom sheets from moving twice when the keyboard opens ([21b3b70](https://github.com/southstar21dev/southstar21-patches/commit/21b3b700b8b36af24a303ed609fb703579203450))
* **Instagram:** Let the lens be dragged on a theme's page ([91de10c](https://github.com/southstar21dev/southstar21-patches/commit/91de10ce54399369145c6796c3e171706c324447))
* **Instagram:** Shorten the Community themes patch description ([1f4c0c2](https://github.com/southstar21dev/southstar21-patches/commit/1f4c0c2ec68edace1d2bc5fa8a5aa269a0cd8afb))
* **Instagram:** Tidy up the Community pages and sheets ([a6591df](https://github.com/southstar21dev/southstar21-patches/commit/a6591df59007acfb49b3b99ddf08904e37561519))

### ✨ New Features

* **Instagram:** Add the Community themes patch ([cdc5b17](https://github.com/southstar21dev/southstar21-patches/commit/cdc5b1723c42268be3546fc45fba780c20f1c881))
* **Instagram:** Make sharing a build quicker ([c1585ce](https://github.com/southstar21dev/southstar21-patches/commit/c1585ce825381692777cfdcd32a6bff6bf8e20f5))
* **Instagram:** Mark Community as a beta and link its privacy policy ([2d40508](https://github.com/southstar21dev/southstar21-patches/commit/2d4050869003f65f5c5649d858748043f9f2b806))
* **Instagram:** Put my builds next to the starter builds in the garage ([ee46fc3](https://github.com/southstar21dev/southstar21-patches/commit/ee46fc3cac0ea355cd7f57ec36a5dad2f6db1943))
* **Instagram:** Redesign the Community gallery ([62ebc14](https://github.com/southstar21dev/southstar21-patches/commit/62ebc142c920a9317205c5f2cc51e5059cdd093c))
* **Instagram:** Save, share and load glass builds in the garage ([2174af6](https://github.com/southstar21dev/southstar21-patches/commit/2174af6faafe6531c6c743da21e209dd0231ba27))
* **Instagram:** Show Community themes on posters and match the other pages ([7a4e1ce](https://github.com/southstar21dev/southstar21-patches/commit/7a4e1ce17df92e3189fa5bc57aa1637e5e7bec2d))

### 🔧 Improvements

* **Instagram:** Smooth out going back to Community pages ([fc78163](https://github.com/southstar21dev/southstar21-patches/commit/fc7816311b22de6c28443ee59fb661899e918869))
* **Instagram:** Stop still bar previews from redrawing while a page scrolls ([4b87195](https://github.com/southstar21dev/southstar21-patches/commit/4b87195a0b6c6220d07d010fa15dc4c8727bba10))

## [1.7.0-dev.2](https://github.com/southstar21dev/southstar21-patches/compare/v1.7.0-dev.1...v1.7.0-dev.2) (2026-12-04)

### ✨ New Features

* **Instagram:** Run Reels behind the solid bar too ([c8cd404](https://github.com/southstar21dev/southstar21-patches/commit/c8cd404f38d5b4436afe06e03e74c215f7fa8e82))

## [1.7.0-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.6.0...v1.7.0-dev.1) (2026-12-04)

### 🐛 Bug Fixes

* **Instagram:** Keep a settings icon on its row when the list scrolls mid-flight ([2e8ce88](https://github.com/southstar21dev/southstar21-patches/commit/2e8ce88b104e8a30236231731c8b3f2f2314eb62))

### ✨ New Features

* **Instagram:** Add a Community section at the top of the settings menu ([6ced2ae](https://github.com/southstar21dev/southstar21-patches/commit/6ced2aeb94f361a688b9d4cb6ab55f7be30d33f8))
* **Instagram:** Animate the Instagram settings menu and add search ([43c1ba0](https://github.com/southstar21dev/southstar21-patches/commit/43c1ba02f4fe997f157b9c76575eff2c52650c09))
* **Instagram:** Show a splash while Instagram restarts to apply changes ([0b6a10e](https://github.com/southstar21dev/southstar21-patches/commit/0b6a10e6ef52b7cf7e6258b5fc436d1922d388ef))
* **Instagram:** Show the patches version at the top of the settings menu ([5b5298f](https://github.com/southstar21dev/southstar21-patches/commit/5b5298f31544d556e7f59045bf847d443a333a82))
* **Instagram:** Tune the Liquid Glass bar in a full screen Glass garage ([100ed9d](https://github.com/southstar21dev/southstar21-patches/commit/100ed9d792e8cbe3f505473275bfb33f3fc52f88))
* **Instagram:** Welcome new users and show what's new after updates ([1abfd90](https://github.com/southstar21dev/southstar21-patches/commit/1abfd9098641504a8a5344e62f997d87df11c318))

### 🔧 Improvements

* **Instagram:** Open the Instagram settings menu over a still of the app ([b5ce8c5](https://github.com/southstar21dev/southstar21-patches/commit/b5ce8c500002c9982229649cac5a365e2de437b6))

## [1.6.0](https://github.com/southstar21dev/southstar21-patches/compare/v1.5.0...v1.6.0) (2026-12-03)

### 🐛 Bug Fixes

* Center the tab icons in Instagram's new floating tab bar ([37c37d8](https://github.com/southstar21dev/southstar21-patches/commit/37c37d8b8b6031ecbbad2e2e79452abc45ae757b)), closes [#38](https://github.com/southstar21dev/southstar21-patches/issues/38)
* Keep Reels captions mounted mid-swipe and the bar dark next to HushGram ([4f5554d](https://github.com/southstar21dev/southstar21-patches/commit/4f5554d98bf00223b62de3815ac27f8d3871cbcb))
* Keep the tab bar its full width in Instagram's new floating tab bar ([4ca067f](https://github.com/southstar21dev/southstar21-patches/commit/4ca067f0b76f5e71fde5a6da860afddc097f804b))
* Shrink square and 4:5 reels once above the comments, with the backdrop round them ([0d64183](https://github.com/southstar21dev/southstar21-patches/commit/0d641836c457e366c2309b2089933ab94f00de49))
* **YouTube Music:** Keep the video surface out of the glass ([88b128e](https://github.com/southstar21dev/southstar21-patches/commit/88b128e4cdbf3477a853c7fbd6e95a9cbd4a3b2e))
* **YouTube Music:** Stop the tab bar from dropping frames while the player is open ([339901c](https://github.com/southstar21dev/southstar21-patches/commit/339901c4f65279388ba90a79f1b7aef390f5e0e0))

### ✨ New Features

* Fix HushGram clashes from the menu and patch cleanly next to it and Piko ([7908c3e](https://github.com/southstar21dev/southstar21-patches/commit/7908c3e17e1e8a03954261b7cab171346642f525))
* Show which HushGram settings clash with the Instagram patches ([af5e795](https://github.com/southstar21dev/southstar21-patches/commit/af5e795fecb4a38c10a7d8df468dee0f32dae373)), refs [#27](https://github.com/southstar21dev/southstar21-patches/issues/27)
* Support Instagram 457.0.0.55.73 ([9ae7e72](https://github.com/southstar21dev/southstar21-patches/commit/9ae7e7226ff1eb70e8a61e92306b66d45d58d864))
* Warn when a HushGram setting that clashes is turned on ([317576c](https://github.com/southstar21dev/southstar21-patches/commit/317576c7c7ed38d2e4dbef27c06ed5755d9ec7ae))
* **YouTube Music:** Swipe the glass bar to change songs ([9a7f0bb](https://github.com/southstar21dev/southstar21-patches/commit/9a7f0bb3737254bdb83e45d84bb8bc51cb8f4cb8))

### 🔧 Improvements

* **YouTube Music:** Lighter Full Liquid Glass ([aa7b93e](https://github.com/southstar21dev/southstar21-patches/commit/aa7b93ec441c06c4ac0d32664236c0cac09ebb26))
* **YouTube Music:** Much lighter Lightweight glass ([c4ee267](https://github.com/southstar21dev/southstar21-patches/commit/c4ee267e5bf5e546b05fb5753bb94e34e36499c4))
* **YouTube Music:** Stop rebuilding glass gradients on every frame ([bfb1317](https://github.com/southstar21dev/southstar21-patches/commit/bfb1317e44c2bb1bedc5d02091cbf4bebeb24e8d))

## [1.6.0-dev.5](https://github.com/southstar21dev/southstar21-patches/compare/v1.6.0-dev.4...v1.6.0-dev.5) (2026-12-03)

### 🐛 Bug Fixes

* Center the tab icons in Instagram's new floating tab bar ([37c37d8](https://github.com/southstar21dev/southstar21-patches/commit/37c37d8b8b6031ecbbad2e2e79452abc45ae757b)), closes [#38](https://github.com/southstar21dev/southstar21-patches/issues/38)
* Keep the tab bar its full width in Instagram's new floating tab bar ([4ca067f](https://github.com/southstar21dev/southstar21-patches/commit/4ca067f0b76f5e71fde5a6da860afddc097f804b))

## [1.6.0-dev.4](https://github.com/southstar21dev/southstar21-patches/compare/v1.6.0-dev.3...v1.6.0-dev.4) (2026-12-03)

### ✨ New Features

* **YouTube Music:** Swipe the glass bar to change songs ([9a7f0bb](https://github.com/southstar21dev/southstar21-patches/commit/9a7f0bb3737254bdb83e45d84bb8bc51cb8f4cb8))

## [1.6.0-dev.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.6.0-dev.2...v1.6.0-dev.3) (2026-12-02)

### 🐛 Bug Fixes

* Shrink square and 4:5 reels once above the comments, with the backdrop round them ([0d64183](https://github.com/southstar21dev/southstar21-patches/commit/0d641836c457e366c2309b2089933ab94f00de49))

## [1.6.0-dev.2](https://github.com/southstar21dev/southstar21-patches/compare/v1.6.0-dev.1...v1.6.0-dev.2) (2026-12-02)

### 🐛 Bug Fixes

* Keep Reels captions mounted mid-swipe and the bar dark next to HushGram ([4f5554d](https://github.com/southstar21dev/southstar21-patches/commit/4f5554d98bf00223b62de3815ac27f8d3871cbcb))

### ✨ New Features

* Fix HushGram clashes from the menu and patch cleanly next to it and Piko ([7908c3e](https://github.com/southstar21dev/southstar21-patches/commit/7908c3e17e1e8a03954261b7cab171346642f525))
* Show which HushGram settings clash with the Instagram patches ([af5e795](https://github.com/southstar21dev/southstar21-patches/commit/af5e795fecb4a38c10a7d8df468dee0f32dae373)), refs [#27](https://github.com/southstar21dev/southstar21-patches/issues/27)
* Warn when a HushGram setting that clashes is turned on ([317576c](https://github.com/southstar21dev/southstar21-patches/commit/317576c7c7ed38d2e4dbef27c06ed5755d9ec7ae))

## [1.6.0-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.5.1-dev.1...v1.6.0-dev.1) (2026-11-30)

### ✨ New Features

* Support Instagram 457.0.0.55.73 ([9ae7e72](https://github.com/southstar21dev/southstar21-patches/commit/9ae7e7226ff1eb70e8a61e92306b66d45d58d864))

## [1.5.1-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.5.0...v1.5.1-dev.1) (2026-11-28)

### 🐛 Bug Fixes

* **YouTube Music:** Keep the video surface out of the glass ([88b128e](https://github.com/southstar21dev/southstar21-patches/commit/88b128e4cdbf3477a853c7fbd6e95a9cbd4a3b2e))
* **YouTube Music:** Stop the tab bar from dropping frames while the player is open ([339901c](https://github.com/southstar21dev/southstar21-patches/commit/339901c4f65279388ba90a79f1b7aef390f5e0e0))

### 🔧 Improvements

* **YouTube Music:** Lighter Full Liquid Glass ([aa7b93e](https://github.com/southstar21dev/southstar21-patches/commit/aa7b93ec441c06c4ac0d32664236c0cac09ebb26))
* **YouTube Music:** Much lighter Lightweight glass ([c4ee267](https://github.com/southstar21dev/southstar21-patches/commit/c4ee267e5bf5e546b05fb5753bb94e34e36499c4))
* **YouTube Music:** Stop rebuilding glass gradients on every frame ([bfb1317](https://github.com/southstar21dev/southstar21-patches/commit/bfb1317e44c2bb1bedc5d02091cbf4bebeb24e8d))

## [1.5.0](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.0...v1.5.0) (2026-11-27)

### 🐛 Bug Fixes

* **Instagram:** Feed header stays readable over posts and the stories tray ([f652668](https://github.com/southstar21dev/southstar21-patches/commit/f652668488b68e55c736559c3a4e3ec142eff7b8))
* **Instagram:** Glass no longer glows brighter than the app in HDR mode ([b3ca394](https://github.com/southstar21dev/southstar21-patches/commit/b3ca3946985d47034f050126bbc4c096c37f41a3))
* **Instagram:** Reels caption and buttons no longer vanish after switching tabs ([548361f](https://github.com/southstar21dev/southstar21-patches/commit/548361f57ecc05c8964f6853aeefe49118aba54a))
* **Instagram:** Reels shrink into a card above the comments and share sheets ([ad756f5](https://github.com/southstar21dev/southstar21-patches/commit/ad756f59181ecf7a268d498d978922e83e3c97f1))
* **Instagram:** Reels strip no longer hides the caption and seek bar ([679300b](https://github.com/southstar21dev/southstar21-patches/commit/679300b21d61d524fcf6d1826d911b2f313b9bfb))
* **Instagram:** Share and comments glass no longer breaks over SurfaceView videos ([8e28082](https://github.com/southstar21dev/southstar21-patches/commit/8e28082754957aed638327d943c15ffa08c4f427)), refs [#23](https://github.com/southstar21dev/southstar21-patches/issues/23)
* **Instagram:** Sheets cover the gesture bar strip over pages behind the bar ([4182b63](https://github.com/southstar21dev/southstar21-patches/commit/4182b63051d4d8e625507a811478a441cddfd3a0))
* **Spotify:** Patch description no longer mentions the green selected tab ([d12689b](https://github.com/southstar21dev/southstar21-patches/commit/d12689bf4486d368fa8df1675d421639325fc9c7))

### ✨ New Features

* **Instagram:** Full screen Reels, with switches for it and the white title ([ac9a5be](https://github.com/southstar21dev/southstar21-patches/commit/ac9a5be1934ffe0e00d3b97c899e06a22c1c6f94))
* **Instagram:** Glass comments setting ([668c653](https://github.com/southstar21dev/southstar21-patches/commit/668c653caf149404ce8e620a84ce7de5f8352b8b))

## [1.5.0-dev.6](https://github.com/southstar21dev/southstar21-patches/compare/v1.5.0-dev.5...v1.5.0-dev.6) (2026-11-27)

### 🐛 Bug Fixes

* **Spotify:** Patch description no longer mentions the green selected tab ([d12689b](https://github.com/southstar21dev/southstar21-patches/commit/d12689bf4486d368fa8df1675d421639325fc9c7))

## [1.5.0-dev.5](https://github.com/southstar21dev/southstar21-patches/compare/v1.5.0-dev.4...v1.5.0-dev.5) (2026-11-27)

### 🐛 Bug Fixes

* **Instagram:** Reels shrink into a card above the comments and share sheets ([ad756f5](https://github.com/southstar21dev/southstar21-patches/commit/ad756f59181ecf7a268d498d978922e83e3c97f1))

### ✨ New Features

* **Instagram:** Full screen Reels, with switches for it and the white title ([ac9a5be](https://github.com/southstar21dev/southstar21-patches/commit/ac9a5be1934ffe0e00d3b97c899e06a22c1c6f94))

## [1.5.0-dev.4](https://github.com/southstar21dev/southstar21-patches/compare/v1.5.0-dev.3...v1.5.0-dev.4) (2026-11-27)

### 🐛 Bug Fixes

* **Instagram:** Feed header stays readable over posts and the stories tray ([f652668](https://github.com/southstar21dev/southstar21-patches/commit/f652668488b68e55c736559c3a4e3ec142eff7b8))
* **Instagram:** Glass no longer glows brighter than the app in HDR mode ([b3ca394](https://github.com/southstar21dev/southstar21-patches/commit/b3ca3946985d47034f050126bbc4c096c37f41a3))

## [1.5.0-dev.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.5.0-dev.2...v1.5.0-dev.3) (2026-11-27)

### 🐛 Bug Fixes

* **Instagram:** Reels caption and buttons no longer vanish after switching tabs ([548361f](https://github.com/southstar21dev/southstar21-patches/commit/548361f57ecc05c8964f6853aeefe49118aba54a))

## [1.5.0-dev.2](https://github.com/southstar21dev/southstar21-patches/compare/v1.5.0-dev.1...v1.5.0-dev.2) (2026-11-26)

### 🐛 Bug Fixes

* **Instagram:** Share and comments glass no longer breaks over SurfaceView videos ([8e28082](https://github.com/southstar21dev/southstar21-patches/commit/8e28082754957aed638327d943c15ffa08c4f427)), refs [#23](https://github.com/southstar21dev/southstar21-patches/issues/23)

## [1.5.0-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.1-dev.1...v1.5.0-dev.1) (2026-11-24)

### ✨ New Features

* **Instagram:** Glass comments setting ([668c653](https://github.com/southstar21dev/southstar21-patches/commit/668c653caf149404ce8e620a84ce7de5f8352b8b))

## [1.4.1-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.0...v1.4.1-dev.1) (2026-11-24)

### 🐛 Bug Fixes

* **Instagram:** Reels strip no longer hides the caption and seek bar ([679300b](https://github.com/southstar21dev/southstar21-patches/commit/679300b21d61d524fcf6d1826d911b2f313b9bfb))
* **Instagram:** Sheets cover the gesture bar strip over pages behind the bar ([4182b63](https://github.com/southstar21dev/southstar21-patches/commit/4182b63051d4d8e625507a811478a441cddfd3a0))

## [1.4.0](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0...v1.4.0) (2026-11-24)

### 🐛 Bug Fixes

* **Instagram:** Header glass buttons no longer look dark in light mode ([4acf6eb](https://github.com/southstar21dev/southstar21-patches/commit/4acf6eb21d235b2269c0824ff31f4ba9ca79c6d0))
* **Instagram:** Reels fill the page from the first frame, and while scrolling ([f0ff225](https://github.com/southstar21dev/southstar21-patches/commit/f0ff22577a40b8b8c89c41bdb611b1956f0588e4))
* **Instagram:** Reels strip lines up with the video, clearer glass over Reels ([0e27be6](https://github.com/southstar21dev/southstar21-patches/commit/0e27be6230e1ad3f289088de79762435d0404cf6))
* **Liquid Glass navigation bar:** Keep the DM inbox's Instants above the bar ([a495300](https://github.com/southstar21dev/southstar21-patches/commit/a4953001702b4a862ef6b8b2ed97c699895a37f7))
* **Liquid Glass navigation bar:** No flash of Instagram's bar at launch ([e11342e](https://github.com/southstar21dev/southstar21-patches/commit/e11342eb15a18c815538fd01cd8bd117be203e53)), closes [#14](https://github.com/southstar21dev/southstar21-patches/issues/14)
* **YouTube Music:** Full Liquid Glass button shadows no longer cut off ([4d7c603](https://github.com/southstar21dev/southstar21-patches/commit/4d7c603dd2f81404358935e5d54362b338c410f0))

### ✨ New Features

* **Instagram:** Clear glass on Reels setting, on by default ([1f5d0ae](https://github.com/southstar21dev/southstar21-patches/commit/1f5d0ae0edc432f23a225479c9cd2c4222e12757))
* **Instagram:** Frosted strip at the bottom of each reel, like iOS ([e237494](https://github.com/southstar21dev/southstar21-patches/commit/e23749485559c7ddcf1155084483c9228767d14d))
* **Instagram:** Previews for the Reels settings ([904d006](https://github.com/southstar21dev/southstar21-patches/commit/904d0064c2252b0deccf2c4a0d7750a7291f047f))
* **Instagram:** White and custom color tints for the navigation bar ([6bc09d3](https://github.com/southstar21dev/southstar21-patches/commit/6bc09d3865786a839785e62c521bc4d7cebd0010)), closes [#16](https://github.com/southstar21dev/southstar21-patches/issues/16)
* **Liquid Glass navigation bar:** Smoother tab switches ([12b0bc1](https://github.com/southstar21dev/southstar21-patches/commit/12b0bc1868b5c89bb6922b1ef58e5472981e4023))
* **Liquid Glass navigation bar:** Solid bar style, a plain floating pill with no blur or glass that runs much smoother on older devices and is the default on fresh installs, plus a new settings layout with a demo for every setting ([00f7d8e](https://github.com/southstar21dev/southstar21-patches/commit/00f7d8e8e2849c6b0a89f937cd906139a69c7114))
* Support Instagram 456.1.0.56.78 ([ba3d6c2](https://github.com/southstar21dev/southstar21-patches/commit/ba3d6c298512f24826741098f1de973b7b87bd23))
* **YouTube Music:** Disable dynamic player color and Hide Ask Music button patches ([2a37986](https://github.com/southstar21dev/southstar21-patches/commit/2a37986d6e53821071cad249e8cb6ae22a274a78))
* **YouTube Music:** Lightweight glass by default and a settings menu ([b27f1ef](https://github.com/southstar21dev/southstar21-patches/commit/b27f1efcd28156094e2a6745a8285cdf280e70a0))

### 🔧 Improvements

* **YouTube Music:** Much lighter glass on older devices ([f6f37ad](https://github.com/southstar21dev/southstar21-patches/commit/f6f37ade228ade352162ab99c389e3ab783e29d2))

## [1.4.0-dev.8](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.0-dev.7...v1.4.0-dev.8) (2026-11-24)

### 🐛 Bug Fixes

* **Instagram:** Header glass buttons no longer look dark in light mode ([4acf6eb](https://github.com/southstar21dev/southstar21-patches/commit/4acf6eb21d235b2269c0824ff31f4ba9ca79c6d0))
* **Instagram:** Reels fill the page from the first frame, and while scrolling ([f0ff225](https://github.com/southstar21dev/southstar21-patches/commit/f0ff22577a40b8b8c89c41bdb611b1956f0588e4))
* **Instagram:** Reels strip lines up with the video, clearer glass over Reels ([0e27be6](https://github.com/southstar21dev/southstar21-patches/commit/0e27be6230e1ad3f289088de79762435d0404cf6))

### ✨ New Features

* **Instagram:** Clear glass on Reels setting, on by default ([1f5d0ae](https://github.com/southstar21dev/southstar21-patches/commit/1f5d0ae0edc432f23a225479c9cd2c4222e12757))
* **Instagram:** Frosted strip at the bottom of each reel, like iOS ([e237494](https://github.com/southstar21dev/southstar21-patches/commit/e23749485559c7ddcf1155084483c9228767d14d))
* **Instagram:** Previews for the Reels settings ([904d006](https://github.com/southstar21dev/southstar21-patches/commit/904d0064c2252b0deccf2c4a0d7750a7291f047f))

## [1.4.0-dev.7](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.0-dev.6...v1.4.0-dev.7) (2026-11-24)

### ✨ New Features

* **Instagram:** White and custom color tints for the navigation bar ([6bc09d3](https://github.com/southstar21dev/southstar21-patches/commit/6bc09d3865786a839785e62c521bc4d7cebd0010)), closes [#16](https://github.com/southstar21dev/southstar21-patches/issues/16)

## [1.4.0-dev.6](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.0-dev.5...v1.4.0-dev.6) (2026-11-24)

### 🐛 Bug Fixes

* **YouTube Music:** Full Liquid Glass button shadows no longer cut off ([4d7c603](https://github.com/southstar21dev/southstar21-patches/commit/4d7c603dd2f81404358935e5d54362b338c410f0))

### ✨ New Features

* **YouTube Music:** Disable dynamic player color and Hide Ask Music button patches ([2a37986](https://github.com/southstar21dev/southstar21-patches/commit/2a37986d6e53821071cad249e8cb6ae22a274a78))
* **YouTube Music:** Lightweight glass by default and a settings menu ([b27f1ef](https://github.com/southstar21dev/southstar21-patches/commit/b27f1efcd28156094e2a6745a8285cdf280e70a0))

## [1.4.0-dev.5](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.0-dev.4...v1.4.0-dev.5) (2026-11-23)

### 🐛 Bug Fixes

* **Liquid Glass navigation bar:** No flash of Instagram's bar at launch ([e11342e](https://github.com/southstar21dev/southstar21-patches/commit/e11342eb15a18c815538fd01cd8bd117be203e53)), closes [#14](https://github.com/southstar21dev/southstar21-patches/issues/14)

## [1.4.0-dev.4](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.0-dev.3...v1.4.0-dev.4) (2026-11-22)

### ✨ New Features

* Support Instagram 456.1.0.56.78 ([ba3d6c2](https://github.com/southstar21dev/southstar21-patches/commit/ba3d6c298512f24826741098f1de973b7b87bd23))

## [1.4.0-dev.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.0-dev.2...v1.4.0-dev.3) (2026-11-21)

### 🔧 Improvements

* **YouTube Music:** Much lighter glass on older devices ([f6f37ad](https://github.com/southstar21dev/southstar21-patches/commit/f6f37ade228ade352162ab99c389e3ab783e29d2))

## [1.4.0-dev.2](https://github.com/southstar21dev/southstar21-patches/compare/v1.4.0-dev.1...v1.4.0-dev.2) (2026-11-21)

### 🐛 Bug Fixes

* **Liquid Glass navigation bar:** Keep the DM inbox's Instants above the bar ([a495300](https://github.com/southstar21dev/southstar21-patches/commit/a4953001702b4a862ef6b8b2ed97c699895a37f7))

### ✨ New Features

* **Liquid Glass navigation bar:** Solid bar style, a plain floating pill with no blur or glass that runs much smoother on older devices and is the default on fresh installs, plus a new settings layout with a demo for every setting ([00f7d8e](https://github.com/southstar21dev/southstar21-patches/commit/00f7d8e8e2849c6b0a89f937cd906139a69c7114))

## [1.4.0-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0...v1.4.0-dev.1) (2026-11-21)

### ✨ New Features

* **Liquid Glass navigation bar:** Smoother tab switches ([12b0bc1](https://github.com/southstar21dev/southstar21-patches/commit/12b0bc1868b5c89bb6922b1ef58e5472981e4023))

## [1.3.0](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.1...v1.3.0) (2026-11-19)

### 🐛 Bug Fixes

* **Disable Reels:** Keep the Reels tab scrollable with Stop scrolling on ([6fc3983](https://github.com/southstar21dev/southstar21-patches/commit/6fc3983e2c2c351e126fdd8f9252fe8e11593a72))
* **Liquid Glass navigation bar:** Keep the reel comment box above the navigation bar ([65d607d](https://github.com/southstar21dev/southstar21-patches/commit/65d607d6417c1cf057e5b21334c65f2422501e49))
* **YouTube Music:** Keep the full player's glass whole and steady ([89414e1](https://github.com/southstar21dev/southstar21-patches/commit/89414e1c438b3a1fb692c41e77f8531e213c3744))
* **YouTube Music:** Start the tab lens on Home after a cold start ([5bf34c4](https://github.com/southstar21dev/southstar21-patches/commit/5bf34c4bbd9f852b8cfd9167e266ed526b7ea2ae))

### ✨ New Features

* **Liquid Glass navigation bar:** Frosted header on Home and Explore ([f825ac6](https://github.com/southstar21dev/southstar21-patches/commit/f825ac68b5db35c2ca6d3685f88f04490e233f25))
* **Liquid Glass navigation bar:** Glass share menu, glass header buttons and tilt light ([37542c8](https://github.com/southstar21dev/southstar21-patches/commit/37542c8d234e6e357aa4a3d46c7629ebf348c40f))
* **Spotify:** Liquid Glass navigation bar and mini player ([9963b4a](https://github.com/southstar21dev/southstar21-patches/commit/9963b4ac5a579b33dab4c45bc29f5aa1d6b35589))
* **YouTube Music:** Dock the mini player beside the tab bar ([9c6043f](https://github.com/southstar21dev/southstar21-patches/commit/9c6043fe6bb37875b19417e042389b31d3990aef))
* **YouTube Music:** Liquid Glass navigation bar and mini player ([3f0cccc](https://github.com/southstar21dev/southstar21-patches/commit/3f0cccc4b3f5fc920f6e9364008992616afa612b))
* **YouTube Music:** Liquid glass on the full player ([a606c1c](https://github.com/southstar21dev/southstar21-patches/commit/a606c1ce040701e4af2e19975ed7a429fca86680))
* **YouTube Music:** Stop the build without Morphe's GmsCore support ([94421de](https://github.com/southstar21dev/southstar21-patches/commit/94421defad0d9baf9ff1d420152765fad28583c6))

## [1.3.0-dev.9](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0-dev.8...v1.3.0-dev.9) (2026-11-19)

### ✨ New Features

* **Liquid Glass navigation bar:** Glass share menu, glass header buttons and tilt light ([37542c8](https://github.com/southstar21dev/southstar21-patches/commit/37542c8d234e6e357aa4a3d46c7629ebf348c40f))

## [1.3.0-dev.8](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0-dev.7...v1.3.0-dev.8) (2026-11-18)

### 🐛 Bug Fixes

* **YouTube Music:** Keep the full player's glass whole and steady ([89414e1](https://github.com/southstar21dev/southstar21-patches/commit/89414e1c438b3a1fb692c41e77f8531e213c3744))

## [1.3.0-dev.7](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0-dev.6...v1.3.0-dev.7) (2026-11-18)

### 🐛 Bug Fixes

* **YouTube Music:** Start the tab lens on Home after a cold start ([5bf34c4](https://github.com/southstar21dev/southstar21-patches/commit/5bf34c4bbd9f852b8cfd9167e266ed526b7ea2ae))

### ✨ New Features

* **YouTube Music:** Liquid glass on the full player ([a606c1c](https://github.com/southstar21dev/southstar21-patches/commit/a606c1ce040701e4af2e19975ed7a429fca86680))

## [1.3.0-dev.6](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0-dev.5...v1.3.0-dev.6) (2026-11-18)

### ✨ New Features

* **YouTube Music:** Dock the mini player beside the tab bar ([9c6043f](https://github.com/southstar21dev/southstar21-patches/commit/9c6043fe6bb37875b19417e042389b31d3990aef))

## [1.3.0-dev.5](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0-dev.4...v1.3.0-dev.5) (2026-11-18)

### ✨ New Features

* **YouTube Music:** Stop the build without Morphe's GmsCore support ([94421de](https://github.com/southstar21dev/southstar21-patches/commit/94421defad0d9baf9ff1d420152765fad28583c6))

## [1.3.0-dev.4](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0-dev.3...v1.3.0-dev.4) (2026-11-18)

### ✨ New Features

* **YouTube Music:** Liquid Glass navigation bar and mini player ([3f0cccc](https://github.com/southstar21dev/southstar21-patches/commit/3f0cccc4b3f5fc920f6e9364008992616afa612b))

## [1.3.0-dev.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0-dev.2...v1.3.0-dev.3) (2026-11-15)

### 🐛 Bug Fixes

* **Liquid Glass navigation bar:** Keep the reel comment box above the navigation bar ([65d607d](https://github.com/southstar21dev/southstar21-patches/commit/65d607d6417c1cf057e5b21334c65f2422501e49))

## [1.3.0-dev.2](https://github.com/southstar21dev/southstar21-patches/compare/v1.3.0-dev.1...v1.3.0-dev.2) (2026-11-14)

### 🐛 Bug Fixes

* **Disable Reels:** Keep the Reels tab scrollable with Stop scrolling on ([6fc3983](https://github.com/southstar21dev/southstar21-patches/commit/6fc3983e2c2c351e126fdd8f9252fe8e11593a72))

### ✨ New Features

* **Liquid Glass navigation bar:** Frosted header on Home and Explore ([f825ac6](https://github.com/southstar21dev/southstar21-patches/commit/f825ac68b5db35c2ca6d3685f88f04490e233f25))

## [1.3.0-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.1...v1.3.0-dev.1) (2026-11-14)

### ✨ New Features

* **Spotify:** Liquid Glass navigation bar and mini player ([9963b4a](https://github.com/southstar21dev/southstar21-patches/commit/9963b4ac5a579b33dab4c45bc29f5aa1d6b35589))

## [1.2.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.0...v1.2.1) (2026-11-14)

### 🐛 Bug Fixes

* **Bypass signature check:** Sharing to other apps opens the share sheet again ([db26926](https://github.com/southstar21dev/southstar21-patches/commit/db2692622f37172b06a430d9bc1c5216b530f2a1))

## [1.2.1-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.0...v1.2.1-dev.1) (2026-11-14)

### 🐛 Bug Fixes

* **Bypass signature check:** Sharing to other apps opens the share sheet again ([db26926](https://github.com/southstar21dev/southstar21-patches/commit/db2692622f37172b06a430d9bc1c5216b530f2a1))

## [1.2.0](https://github.com/southstar21dev/southstar21-patches/compare/v1.1.0...v1.2.0) (2026-11-14)

### 🐛 Bug Fixes

* **Conscious gate:** Add the missing space in the description ([a7e1ef3](https://github.com/southstar21dev/southstar21-patches/commit/a7e1ef34bb64a5d595a466dd55de21aeebc69711))
* **Conscious gate:** Off by default, swipe to Create through the gate and other fixes ([e339fd3](https://github.com/southstar21dev/southstar21-patches/commit/e339fd329b697102ae76dcbd6c61de4dcc725d96))
* **Disable Reels:** Patch every build of Instagram 454 ([c4346f9](https://github.com/southstar21dev/southstar21-patches/commit/c4346f9c3a69329fa82fcd3c8fc859a4bf26d55d))
* **Disable Reels:** Patch with Morphe Manager 2.5.0 ([e7cb329](https://github.com/southstar21dev/southstar21-patches/commit/e7cb329169059562619b98c81acd644404393b8a))
* **Liquid Glass navigation bar:** Blur over autoplaying videos ([6424985](https://github.com/southstar21dev/southstar21-patches/commit/642498537b82ac4431f5770eda0717064e950c25))

### ✨ New Features

* Conscious gate patch ([6945055](https://github.com/southstar21dev/southstar21-patches/commit/69450557e133922bb126adc09507f12d04ac30b3))
* **Conscious gate:** Frost only the last 15 seconds ([1b39d0a](https://github.com/southstar21dev/southstar21-patches/commit/1b39d0ad93ac59fc2c242b8b60022c6d2b68b32c))
* **Conscious gate:** Gate stories and post feeds, pause Reels in place ([b56a293](https://github.com/southstar21dev/southstar21-patches/commit/b56a29321a2e0d9bdbf20826fdda978906063356))
* **Hide navigation buttons:** Included by default ([480a7d6](https://github.com/southstar21dev/southstar21-patches/commit/480a7d627372bc7974040619181b6ba145842e0a))
* **Liquid Glass navigation bar:** Blur videos behind the bar ([1a2e3eb](https://github.com/southstar21dev/southstar21-patches/commit/1a2e3ebfb8e991d5adee95344028d6e497069ce4))
* **Liquid Glass navigation bar:** Clear glass drop in the southstar21 style ([a6bd82b](https://github.com/southstar21dev/southstar21-patches/commit/a6bd82bead6a59e6da866a9d1a2fa08d17c0c637))
* **Liquid Glass navigation bar:** Customize navbar page and iOS look ([a1c3e1d](https://github.com/southstar21dev/southstar21-patches/commit/a1c3e1d7e0576ac603e088b5fdfa697010533186))
* **Settings:** What is this? page for each patch ([b4f4e07](https://github.com/southstar21dev/southstar21-patches/commit/b4f4e07cf5a53a1e46bfdbbfc760e4be89c3c583))
* Support Instagram 454.0.0.54.77 ([b119065](https://github.com/southstar21dev/southstar21-patches/commit/b119065289776c68d1824dd205fa5b8613d940e3))

## [1.2.0-dev.8](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.0-dev.7...v1.2.0-dev.8) (2026-11-14)

### 🐛 Bug Fixes

* **Conscious gate:** Off by default, swipe to Create through the gate and other fixes ([e339fd3](https://github.com/southstar21dev/southstar21-patches/commit/e339fd329b697102ae76dcbd6c61de4dcc725d96))

### ✨ New Features

* **Liquid Glass navigation bar:** Clear glass drop in the southstar21 style ([a6bd82b](https://github.com/southstar21dev/southstar21-patches/commit/a6bd82bead6a59e6da866a9d1a2fa08d17c0c637))

## [1.2.0-dev.7](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.0-dev.6...v1.2.0-dev.7) (2026-11-14)

### ✨ New Features

* **Liquid Glass navigation bar:** Blur videos behind the bar ([1a2e3eb](https://github.com/southstar21dev/southstar21-patches/commit/1a2e3ebfb8e991d5adee95344028d6e497069ce4))

## [1.2.0-dev.6](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.0-dev.5...v1.2.0-dev.6) (2026-11-14)

### 🐛 Bug Fixes

* **Liquid Glass navigation bar:** Blur over autoplaying videos ([6424985](https://github.com/southstar21dev/southstar21-patches/commit/642498537b82ac4431f5770eda0717064e950c25))

## [1.2.0-dev.5](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.0-dev.4...v1.2.0-dev.5) (2026-11-14)

### ✨ New Features

* **Liquid Glass navigation bar:** Customize navbar page and iOS look ([a1c3e1d](https://github.com/southstar21dev/southstar21-patches/commit/a1c3e1d7e0576ac603e088b5fdfa697010533186))

## [1.2.0-dev.4](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.0-dev.3...v1.2.0-dev.4) (2026-11-13)

### ✨ New Features

* **Hide navigation buttons:** Included by default ([480a7d6](https://github.com/southstar21dev/southstar21-patches/commit/480a7d627372bc7974040619181b6ba145842e0a))

## [1.2.0-dev.3](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.0-dev.2...v1.2.0-dev.3) (2026-11-13)

### 🐛 Bug Fixes

* **Disable Reels:** Patch every build of Instagram 454 ([c4346f9](https://github.com/southstar21dev/southstar21-patches/commit/c4346f9c3a69329fa82fcd3c8fc859a4bf26d55d))

## [1.2.0-dev.2](https://github.com/southstar21dev/southstar21-patches/compare/v1.2.0-dev.1...v1.2.0-dev.2) (2026-11-13)

### 🐛 Bug Fixes

* **Conscious gate:** Add the missing space in the description ([a7e1ef3](https://github.com/southstar21dev/southstar21-patches/commit/a7e1ef34bb64a5d595a466dd55de21aeebc69711))
* **Disable Reels:** Patch with Morphe Manager 2.5.0 ([e7cb329](https://github.com/southstar21dev/southstar21-patches/commit/e7cb329169059562619b98c81acd644404393b8a))

### ✨ New Features

* **Settings:** What is this? page for each patch ([b4f4e07](https://github.com/southstar21dev/southstar21-patches/commit/b4f4e07cf5a53a1e46bfdbbfc760e4be89c3c583))

## [1.2.0-dev.1](https://github.com/southstar21dev/southstar21-patches/compare/v1.1.0...v1.2.0-dev.1) (2026-11-13)

### ✨ New Features

* Conscious gate patch ([6945055](https://github.com/southstar21dev/southstar21-patches/commit/69450557e133922bb126adc09507f12d04ac30b3)): a daily time budget for the home feed, Reels, Explore, stories and post feeds (20 minutes on weekdays and 30 at the weekend by default). In the last 15 seconds the screens frost over and can only be scrolled, then a gate closes them until the next day and pauses Reels and stories. Messages, searching for people and profiles always keep working. The gate can give you a few extra minutes after a short countdown, a limited number of times per day, and quiet hours and a morning start can keep the screens closed at set times. Each screen and every setting can be changed in the settings menu.
* **Conscious gate:** Frost only the last 15 seconds ([1b39d0a](https://github.com/southstar21dev/southstar21-patches/commit/1b39d0ad93ac59fc2c242b8b60022c6d2b68b32c))
* **Conscious gate:** Gate stories and post feeds, pause Reels in place ([b56a293](https://github.com/southstar21dev/southstar21-patches/commit/b56a29321a2e0d9bdbf20826fdda978906063356))
* Support Instagram 454.0.0.54.77 ([b119065](https://github.com/southstar21dev/southstar21-patches/commit/b119065289776c68d1824dd205fa5b8613d940e3))

## [1.1.0](https://github.com/southstar21dev/southstar21-patches/compare/v1.0.0...v1.1.0) (2026-11-04)

### ✨ New Features

* **Disable Reels:** Home feed, Explore and Stop scrolling are off by default ([eee7353](https://github.com/southstar21dev/southstar21-patches/commit/eee73534aa81515cec8f71b917c740a8f1586686))
* Hide ads patch ([62743ca](https://github.com/southstar21dev/southstar21-patches/commit/62743ca409f334b66a1041fba0a63c1c49e96b64))

## 1.0.0 (2026-11-04)

### ✨ New Features

* southstar21 Patches for Instagram ([8cc3fc7](https://github.com/southstar21dev/southstar21-patches/commit/8cc3fc728bb2a19458faec2be9f79ea4f697f89c))
