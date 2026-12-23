## [1.26.11](https://github.com/Troupster/Twitchster/compare/v1.26.10...v1.26.11) (2026-12-22)

### 🐛 Bug Fixes

* The brightness set with a swipe comes back when the player fills the screen again ([300dfd9](https://github.com/Troupster/Twitchster/commit/300dfd98c9ec4ea7d0818a59e61373fa37441810))

## [1.26.10](https://github.com/Troupster/Twitchster/compare/v1.26.9...v1.26.10) (2026-12-21)

### 🐛 Bug Fixes

* Cards already on screen are no longer redrawn each time PurpleTV adds more to a list, which made thumbnails, titles and tags flash ([442660f](https://github.com/Troupster/Twitchster/commit/442660fb94037c6b6b7969512adcc0bce1d33d07))

## [1.26.9](https://github.com/Troupster/Twitchster/compare/v1.26.8...v1.26.9) (2026-12-21)

### 🐛 Bug Fixes

* The top section title is made small before it is drawn, so scrolling back to the top no longer makes the first row jump ([2bf6ec3](https://github.com/Troupster/Twitchster/commit/2bf6ec3f479cb0293c92f8d0da52e8a6dd1b051a))

## [1.26.8](https://github.com/Troupster/Twitchster/compare/v1.26.7...v1.26.8) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's Following list asks for more only while there is more, so drags no longer refill it and every card stops flashing ([b0fa353](https://github.com/Troupster/Twitchster/commit/b0fa353b1647e7f8071a295ca1fe3fe707f48489))

## [1.26.7](https://github.com/Troupster/Twitchster/compare/v1.26.6...v1.26.7) (2026-12-21)

### 🐛 Bug Fixes

* Report measures list refills and slow frames while the screen is touched ([f7992a5](https://github.com/Troupster/Twitchster/commit/f7992a5d32cd325a0a3999fef2f220900e53edcf))

## [1.26.6](https://github.com/Troupster/Twitchster/compare/v1.26.5...v1.26.6) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's Following cards keep their content off screen, so scrolling back shows them at once without the placeholder ([dd7dcf2](https://github.com/Troupster/Twitchster/commit/dd7dcf2788e02ca1b1d736c1fc25df7819183055))

## [1.26.5](https://github.com/Troupster/Twitchster/compare/v1.26.4...v1.26.5) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's Following list keeps enough spare cards for rows of 6, so drags start smoothly ([c148bab](https://github.com/Troupster/Twitchster/commit/c148bab964bdd86b7132681d6e0ab61217e0538c))

## [1.26.4](https://github.com/Troupster/Twitchster/compare/v1.26.3...v1.26.4) (2026-12-21)

### 🐛 Bug Fixes

* Live previews no longer follow PurpleTV's Following list, so its own column count stops fighting Twitchster's columns while dragging ([7dda74f](https://github.com/Troupster/Twitchster/commit/7dda74f47ba0db3b80604848ca43a3ad05f359fc))

## [1.26.3](https://github.com/Troupster/Twitchster/compare/v1.26.2...v1.26.3) (2026-12-21)

### 🐛 Bug Fixes

* Report counts how often PurpleTV's Following page fills its list and asks for more ([b8f7c22](https://github.com/Troupster/Twitchster/commit/b8f7c221ca30dae6d5f3b56cd69617191414fbde))

## [1.26.2](https://github.com/Troupster/Twitchster/compare/v1.26.1...v1.26.2) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's Following list keeps no change animation, even after it is set up again ([e5431fa](https://github.com/Troupster/Twitchster/commit/e5431fa0cdba76b3ec38241d6699197d3fc4f166))

## [1.26.1](https://github.com/Troupster/Twitchster/compare/v1.26.0...v1.26.1) (2026-12-21)

### 🐛 Bug Fixes

* Twitchster's checks after each layout run at most every 150 ms, so lists scroll smoothly ([bc52175](https://github.com/Troupster/Twitchster/commit/bc521756a46f343b332fd2dc78f1452894409585))
* Twitchster's checks after each layout run at most every 150 ms, so lists scroll smoothly ([73ff0a0](https://github.com/Troupster/Twitchster/commit/73ff0a04dd30821468a789e775c62c6a3a429b40))

## [1.26.0](https://github.com/Troupster/Twitchster/compare/v1.25.2...v1.26.0) (2026-12-21)

### ✨ New Features

* A saved quality the stream lacks plays the highest quality below it instead of Auto; only the top section title is made compact, so the list no longer jumps as sections arrive ([e4af1ab](https://github.com/Troupster/Twitchster/commit/e4af1ab2f7ca5d5df532cde4f57b6a41e8ce6b99))

## [1.25.2](https://github.com/Troupster/Twitchster/compare/v1.25.1...v1.25.2) (2026-12-21)

### 🐛 Bug Fixes

* With the keyboard open in landscape, chat keeps clear of the navigation bar, so the send button shows ([818f02a](https://github.com/Troupster/Twitchster/commit/818f02aea4fca562660848b6678a21074c4405cb))

## [1.25.1](https://github.com/Troupster/Twitchster/compare/v1.25.0...v1.25.1) (2026-12-21)

### 🐛 Bug Fixes

* Twitchster no longer hides PurpleTV's Stories row itself (PurpleTV does), and no longer checks the Following list before every frame ([5238534](https://github.com/Troupster/Twitchster/commit/5238534378df4c5215d6462897c5e606e235c214))

## [1.25.0](https://github.com/Troupster/Twitchster/compare/v1.24.2...v1.25.0) (2026-12-21)

### ✨ New Features

* Separate stream quality for Wi-Fi and mobile data in PurpleTV; Stories row no longer flashes while scrolling; mini player patch removed (PurpleTV has its own size setting) ([47bc9fe](https://github.com/Troupster/Twitchster/commit/47bc9febb80efdff9de217debee9fa01a6c7afe2))

## [1.24.2](https://github.com/Troupster/Twitchster/compare/v1.24.1...v1.24.2) (2026-12-21)

### 🐛 Bug Fixes

* The mini player grows as soon as it reaches the corner ([01a9d5e](https://github.com/Troupster/Twitchster/commit/01a9d5eba9fd7f2d5fb913621a0e36cce88fe16f))

## [1.24.1](https://github.com/Troupster/Twitchster/compare/v1.24.0...v1.24.1) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's Following cards no longer blink while scrolling; the mini player is drawn larger instead of only moving ([38d1365](https://github.com/Troupster/Twitchster/commit/38d13656aced78ab1a99a724007bc72c315cd955))

## [1.24.0](https://github.com/Troupster/Twitchster/compare/v1.23.1...v1.24.0) (2026-12-21)

### ✨ New Features

* Bigger mini player and chat box above the keyboard for PurpleTV; the menu no longer jitters ([a5d36cb](https://github.com/Troupster/Twitchster/commit/a5d36cbb43826fa7b97b79fc5f244366ef348dc9))

## [1.23.1](https://github.com/Troupster/Twitchster/compare/v1.23.0...v1.23.1) (2026-12-21)

### 🐛 Bug Fixes

* No black side bars while only the mini player is on screen ([49e954e](https://github.com/Troupster/Twitchster/commit/49e954ebc6b9c325d9b33fbfdd5196c503ee329f))

## [1.23.0](https://github.com/Troupster/Twitchster/compare/v1.22.14...v1.23.0) (2026-12-21)

### ✨ New Features

* PurpleTV's landscape Following titles are compact and cards fit 6 across, so two rows show ([6e2cf5b](https://github.com/Troupster/Twitchster/commit/6e2cf5bf2eda8c1a4c22ae7dc2d6a5e00f474264))

## [1.22.14](https://github.com/Troupster/Twitchster/compare/v1.22.13...v1.22.14) (2026-12-21)

### 🐛 Bug Fixes

* Black side bars paint the camera strip only with a player on screen, not on PurpleTV's landscape home; home list uses the full width again ([984f64e](https://github.com/Troupster/Twitchster/commit/984f64e8b5fa87816fee2d77eadae4c11f169e7a))

## [1.22.13](https://github.com/Troupster/Twitchster/compare/v1.22.12...v1.22.13) (2026-12-21)

### 🐛 Bug Fixes

* Release the camera strip test for PurpleTV's Following screen ([f847f8e](https://github.com/Troupster/Twitchster/commit/f847f8e5d68eca44acf286357a1fa13a810dcb49))

## [1.22.12](https://github.com/Troupster/Twitchster/compare/v1.22.11...v1.22.12) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's live channel list keeps clear of the black camera strip in landscape, so every card shows in full ([c5046ff](https://github.com/Troupster/Twitchster/commit/c5046ffbbb66946ca69a2b9d014fc5568ce9dff1))

## [1.22.11](https://github.com/Troupster/Twitchster/compare/v1.22.10...v1.22.11) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's home goes under the camera again; the window's own bar strips are made transparent; report lists the window's parts ([33bef0e](https://github.com/Troupster/Twitchster/commit/33bef0e4c2284436e2138d00f1fddf2306759e37))

## [1.22.10](https://github.com/Troupster/Twitchster/compare/v1.22.9...v1.22.10) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's window reaches into the camera strip only while the player fills the screen ([624eea5](https://github.com/Troupster/Twitchster/commit/624eea5b46edde49d4ee210013848457382307a3))

## [1.22.9](https://github.com/Troupster/Twitchster/compare/v1.22.8...v1.22.9) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's empty pinned-cheer strip above chat takes no room ([911b427](https://github.com/Troupster/Twitchster/commit/911b427ced24a85effa47dc4a700d9f5b4cf570b))

## [1.22.8](https://github.com/Troupster/Twitchster/compare/v1.22.7...v1.22.8) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV's home keeps clear of the camera strip; only the filling player uses it ([8e21349](https://github.com/Troupster/Twitchster/commit/8e21349600e4e318e2b3f932e53665f4a819bea2))

## [1.22.7](https://github.com/Troupster/Twitchster/compare/v1.22.6...v1.22.7) (2026-12-21)

### 🐛 Bug Fixes

* No gray strip over chat where the hidden status bar was ([6d3f434](https://github.com/Troupster/Twitchster/commit/6d3f4347c37bb3c2d2d914e259207a1917bbc961))

## [1.22.6](https://github.com/Troupster/Twitchster/compare/v1.22.5...v1.22.6) (2026-12-21)

### 🐛 Bug Fixes

* Bars kept hidden with a half-second check, also on PurpleTV's compact landscape home; report shows the bars' state and the home list's padding ([e1f90e0](https://github.com/Troupster/Twitchster/commit/e1f90e0d04904358cd6997c20c200a65df237ff7))

## [1.22.5](https://github.com/Troupster/Twitchster/compare/v1.22.4...v1.22.5) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV menu's Profile finds the view that takes the tap; columns also for the tablet layout's cards ([0e8d505](https://github.com/Troupster/Twitchster/commit/0e8d505de902f59855919bf02a8419e257bf4854))

## [1.22.4](https://github.com/Troupster/Twitchster/compare/v1.22.3...v1.22.4) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV columns use the screen's new width right after a rotation ([6128912](https://github.com/Troupster/Twitchster/commit/61289125b30f07a9211f7909634e2dc5b8927bc1))

## [1.22.3](https://github.com/Troupster/Twitchster/compare/v1.22.2...v1.22.3) (2026-12-21)

### 🐛 Bug Fixes

* Landscape player and swipes find the stream player, not the clips row's small player that comes first in PurpleTV ([c6c6edb](https://github.com/Troupster/Twitchster/commit/c6c6edba29f54b5915428506f441541f0e07a482))

## [1.22.2](https://github.com/Troupster/Twitchster/compare/v1.22.1...v1.22.2) (2026-12-21)

### 🐛 Bug Fixes

* Landscape player also sets the legacy fullscreen flags older Twitch keeps the status bar with; report shows PurpleTV column details ([bcdba3f](https://github.com/Troupster/Twitchster/commit/bcdba3f90d0b2c739a910efeebe66521d0663e32))

## [1.22.1](https://github.com/Troupster/Twitchster/compare/v1.22.0...v1.22.1) (2026-12-21)

### 🐛 Bug Fixes

* PurpleTV columns after Twitch's own limit, Stories fully hidden, menu button for the top and bottom bars, bars and camera strip kept for the landscape player ([e41d9bc](https://github.com/Troupster/Twitchster/commit/e41d9bce71779bc11ece1d73b0876d68c242184d))

## [1.22.0](https://github.com/Troupster/Twitchster/compare/v1.21.0...v1.22.0) (2026-12-21)

### ✨ New Features

* Volume and brightness swipes on the landscape player, after ViolaTV's, for Twitch and PurpleTV ([8e0c305](https://github.com/Troupster/Twitchster/commit/8e0c305e9ee89eae2731e4f64c312b73e2b0324e))

## [1.21.0](https://github.com/Troupster/Twitchster/compare/v1.20.0...v1.21.0) (2026-12-21)

### ✨ New Features

* Landscape player hides the system bars; cutout fix for older Twitch; PurpleTV Following tab in columns without Stories ([d6fdfbc](https://github.com/Troupster/Twitchster/commit/d6fdfbc5756aa08bdd5d64c628a821835edefcb8))

## [1.20.0](https://github.com/Troupster/Twitchster/compare/v1.19.0...v1.20.0) (2026-12-21)

### ✨ New Features

* Player-screen patches can also patch PurpleTV 2.4_r2 ([6c7aa3a](https://github.com/Troupster/Twitchster/commit/6c7aa3abcb7d7152a3f0f64119f5bc79faac01c3))

## [1.19.0](https://github.com/Troupster/Twitchster/compare/v1.18.0...v1.19.0) (2026-12-21)

### ✨ New Features

* Stream start checks signed-out viewers for ads and uses a clean one, else keeps the user's login ([47dca4c](https://github.com/Troupster/Twitchster/commit/47dca4c097e816d669f44df5237a0aceaa9deb15))

## [1.18.0](https://github.com/Troupster/Twitchster/compare/v1.17.0...v1.18.0) (2026-12-21)

### ✨ New Features

* Watch streams signed out, with a signed-out stream token as PurpleTV's old app asks ([65a95bd](https://github.com/Troupster/Twitchster/commit/65a95bd808007d00935d96acc9f8c1ec1c4b527c))

## [1.17.0](https://github.com/Troupster/Twitchster/compare/v1.16.0...v1.17.0) (2026-12-21)

### ✨ New Features

* Ask for streams as PurpleTV's Exo player; ad test tries the Exo player name ([365b7b6](https://github.com/Troupster/Twitchster/commit/365b7b63331cc505555ad0b978e0478ece97131b))

## [1.16.0](https://github.com/Troupster/Twitchster/compare/v1.15.0...v1.16.0) (2026-12-21)

### ✨ New Features

* Report and ad test record and replay the app's own stream request ([13ce9c4](https://github.com/Troupster/Twitchster/commit/13ce9c4ecf3f095881b61a705b3b87e3e595a0d0))

## [1.15.0](https://github.com/Troupster/Twitchster/compare/v1.14.0...v1.15.0) (2026-12-21)

### ✨ New Features

* Decline ad breaks patch, as PurpleTV's ad blocker does; ad tester no longer tries dead servers ([6c8d825](https://github.com/Troupster/Twitchster/commit/6c8d8252b08c695944703cee6b2344c401abef8a))

## [1.14.0](https://github.com/Troupster/Twitchster/compare/v1.13.0...v1.14.0) (2026-12-21)

### ✨ New Features

* Proxy tester asks Twitch with PurpleTV's app identity and as the signed-in user, and shows the stream token's ad flags ([d02f821](https://github.com/Troupster/Twitchster/commit/d02f8216a4ab735bca0c81436d48b5afd3ec913d))

## [1.13.0](https://github.com/Troupster/Twitchster/compare/v1.12.0...v1.13.0) (2026-12-21)

### ✨ New Features

* Proxy tester also tries Twitch as several player types, with PurpleTV's user agent ([9857e25](https://github.com/Troupster/Twitchster/commit/9857e25d4a9ab7162f349f919c57d655255418f8))

## [1.12.0](https://github.com/Troupster/Twitchster/compare/v1.11.2...v1.12.0) (2026-12-21)

### ✨ New Features

* Add ad-free proxy tester to Twitchster's settings ([23ccb65](https://github.com/Troupster/Twitchster/commit/23ccb654ac5abde9908a51fead8c4c5e3d16888a))

## [1.11.2](https://github.com/Troupster/Twitchster/compare/v1.11.1...v1.11.2) (2026-12-20)

### 🐛 Bug Fixes

* An error in one feature no longer switches the others off; report feature errors ([0e531e9](https://github.com/Troupster/Twitchster/commit/0e531e95a28c63b44786d25bcfef6e55f9b888b6))

## [1.11.1](https://github.com/Troupster/Twitchster/compare/v1.11.0...v1.11.1) (2026-12-20)

### 🐛 Bug Fixes

* Menu button places crashed or did nothing ([2f44308](https://github.com/Troupster/Twitchster/commit/2f44308a07ece2e0dcde9f3d630c9dff2f6336e3))

## [1.11.0](https://github.com/Troupster/Twitchster/compare/v1.10.3...v1.11.0) (2026-12-20)

### ✨ New Features

* Include the app's last crash in the diagnostic report ([7a66d0f](https://github.com/Troupster/Twitchster/commit/7a66d0fabfa1caeb63dac140d53bf6d7168ae928))

## [1.10.3](https://github.com/Troupster/Twitchster/compare/v1.10.2...v1.10.3) (2026-12-20)

### 🐛 Bug Fixes

* Stop cards blinking when the classic Following list is scrolled ([a15882e](https://github.com/Troupster/Twitchster/commit/a15882e019409dfaf6052977be844bc1101a238a))

## [1.10.2](https://github.com/Troupster/Twitchster/compare/v1.10.1...v1.10.2) (2026-12-20)

### 🐛 Bug Fixes

* Stop the landscape home flickering when Twitch shows hidden parts again ([a33e400](https://github.com/Troupster/Twitchster/commit/a33e4006f2ff48b0274b6df4143d03173c96d85d))

## [1.10.1](https://github.com/Troupster/Twitchster/compare/v1.10.0...v1.10.1) (2026-12-20)

### 🐛 Bug Fixes

* Sort Following by viewers failed to patch ([9474000](https://github.com/Troupster/Twitchster/commit/94740005fbe4c4a956ed9bb3cd174effbb27b801))

## [1.10.0](https://github.com/Troupster/Twitchster/compare/v1.9.0...v1.10.0) (2026-12-20)

### ✨ New Features

* Sort Following by viewers; load six rows of live channels at once; fix last column spacing ([6a1193e](https://github.com/Troupster/Twitchster/commit/6a1193efc7c60be371753a3383f76c1fe4d034bc))

## [1.9.0](https://github.com/Troupster/Twitchster/compare/v1.8.0...v1.9.0) (2026-12-20)

### ✨ New Features

* Add in-app settings, compact landscape home and six-column Following; fix side strip after rotation ([450ad4c](https://github.com/Troupster/Twitchster/commit/450ad4cf85fb40817c8c0b3c3d29c17b8983f072))

## [1.8.0](https://github.com/Troupster/Twitchster/compare/v1.7.0...v1.8.0) (2026-12-20)

### ✨ New Features

* Add classic home screen patch so the Following and Live tab patches take effect ([f535bf3](https://github.com/Troupster/Twitchster/commit/f535bf388cdb44ee2ef7577a3a55ff0e8fa16b8e))

## [1.7.0](https://github.com/Troupster/Twitchster/compare/v1.6.0...v1.7.0) (2026-12-20)

### ✨ New Features

* Add diagnostics patch for Twitch ([ff97b47](https://github.com/Troupster/Twitchster/commit/ff97b47de3d11acf39c3a2da57e2c78de2c70e02))

## [1.6.0](https://github.com/Troupster/Twitchster/compare/v1.5.0...v1.6.0) (2026-12-20)

### ✨ New Features

* Add remove Live tab patch for Twitch ([6626b5d](https://github.com/Troupster/Twitchster/commit/6626b5dceb34fbea3dfa3671fb52b05cd8927430))

## [1.5.0](https://github.com/Troupster/Twitchster/compare/v1.4.0...v1.5.0) (2026-12-20)

### ✨ New Features

* Fix live channel columns, add large live channel cards and top edge swipe guard ([e79a3e5](https://github.com/Troupster/Twitchster/commit/e79a3e530d30b83eec835c8296d4dd920d3bf729))

## [1.4.0](https://github.com/Troupster/Twitchster/compare/v1.3.0...v1.4.0) (2026-12-20)

### ✨ New Features

* Add hide following sidebar and live channels in columns patches for Twitch ([d70ee8e](https://github.com/Troupster/Twitchster/commit/d70ee8eb86500cbc2157bc9e155d66b66da60012))

## [1.3.0](https://github.com/Troupster/Twitchster/compare/v1.2.0...v1.3.0) (2026-12-20)

### ✨ New Features

* Support Twitch 32.5.0 and 32.4.0 ([29ed38e](https://github.com/Troupster/Twitchster/commit/29ed38ee9695d07b822a672e360d9c2d173e66fd))

## [1.2.0](https://github.com/Troupster/Twitchster/compare/v1.1.0...v1.2.0) (2026-11-30)

### ✨ New Features

* Add hide content warnings patch for Twitch ([61b1c14](https://github.com/Troupster/Twitchster/commit/61b1c14e78244bbbb5116f8893f4314de0ee730c))

## [1.1.0](https://github.com/Troupster/Twitchster/compare/v1.0.0...v1.1.0) (2026-11-30)

### ✨ New Features

* Add use full width in landscape patch for Twitch ([7d577a5](https://github.com/Troupster/Twitchster/commit/7d577a5927c3f669804241ba8c70f282c72b6db4))

## 1.0.0 (2026-11-30)

### ✨ New Features

* Add black fullscreen side bars, hide chat mode popup and home screen in landscape patches for Twitch ([0bcee40](https://github.com/Troupster/Twitchster/commit/0bcee40349043f72d0f5daa98b4298782784f403))
* Add black fullscreen side bars, hide chat mode popup and home screen in landscape patches for Twitch ([a9423c7](https://github.com/Troupster/Twitchster/commit/a9423c7ee142fbeb130f132f6320b679080120a5))
