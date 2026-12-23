## [4.11.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.3...v4.11.0) (2026-12-22)

### Bug Fixes

* a blocked ad is never told in a toast ([6009f2e](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6009f2e946bf6048ece37932113194e4ac1ac97a))
* Home's lists are no longer pulled back to the top when scrolled right after the app starts ([26925bf](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/26925bf22eb1ba72c69ca790e628ee41437e666f))
* the ad blocker's E2 message says the stream holds its last picture, not that ads play under a cover ([6eb7261](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6eb7261612639a01d9666684720572c3706f4b1f))
* the ad label no longer shows over Home or on the mini player as a stream is minimised ([f291acd](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/f291acd249823c1840dd4accfa5cb81c5de73b59))

### New Features

* a Behaviour page in Settings: streams can open in full screen, Open on Following moved there ([5a8f78a](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5a8f78a384d3aca0a70f873f7932d0bc4e07b627))

## [4.11.0-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.4-dev.1...v4.11.0-dev.1) (2026-12-22)

### Bug Fixes

* Home's lists are no longer pulled back to the top when scrolled right after the app starts ([26925bf](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/26925bf22eb1ba72c69ca790e628ee41437e666f))
* the ad label no longer shows over Home or on the mini player as a stream is minimised ([f291acd](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/f291acd249823c1840dd4accfa5cb81c5de73b59))

### New Features

* a Behaviour page in Settings: streams can open in full screen, Open on Following moved there ([5a8f78a](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5a8f78a384d3aca0a70f873f7932d0bc4e07b627))

## [4.10.4-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.3...v4.10.4-dev.1) (2026-12-22)

### Bug Fixes

* a blocked ad is never told in a toast ([6009f2e](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6009f2e946bf6048ece37932113194e4ac1ac97a))
* the ad blocker's E2 message says the stream holds its last picture, not that ads play under a cover ([6eb7261](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6eb7261612639a01d9666684720572c3706f4b1f))

## [4.10.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.2...v4.10.3) (2026-12-18)

### Bug Fixes

* switching the quality unlock off brings the stream back to Twitch's own qualities ([1e20fdc](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/1e20fdce4c75dd063a8d47bb4c75394142a4c052))

## [4.10.3-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.2...v4.10.3-dev.1) (2026-12-18)

### Bug Fixes

* switching the quality unlock off brings the stream back to Twitch's own qualities ([1e20fdc](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/1e20fdce4c75dd063a8d47bb4c75394142a4c052))

## [4.10.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.1...v4.10.2) (2026-12-18)

### Bug Fixes

* switching the quality unlock on asks for the stream through the VPN while it plays, and reloads it only when that offers more ([4f99fd7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/4f99fd731771c655e2d404f3f36a589a3b38ba89))
* switching the quality unlock on no longer fails with a TLS error through the VPN ([e9764e2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/e9764e236bfefd16eaa7614739680caefe94659e))
* the debug log shows where the quality unlock's connections through the VPN fail ([0bed431](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/0bed43146e92925178d4990811af0d1ec4595d80))
* the quality unlock looks Twitch's servers up as seen from the VPN and tries every address ([ed4517d](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/ed4517d8a8556fec73106a6169a723c5c485f496))
* the quality unlock looks up Twitch's host names with the phone's own DNS ([06b02ea](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/06b02ead438b1068d231dc0d12bad9fff7da414a))
* the quality unlock no longer times out when the VPN's own DNS server stops answering ([77da3d4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/77da3d4f0adb4487f1f88a2e46bc2cc5144cdc16))
* the quality unlock's TLS through the VPN uses the system's own TLS library ([a8874af](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/a8874af20204d6d43efa58383ea838f03e07b8bf))

## [4.10.2-dev.7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.2-dev.6...v4.10.2-dev.7) (2026-12-18)

### Bug Fixes

* the quality unlock looks Twitch's servers up as seen from the VPN and tries every address ([ed4517d](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/ed4517d8a8556fec73106a6169a723c5c485f496))

## [4.10.2-dev.6](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.2-dev.5...v4.10.2-dev.6) (2026-12-18)

### Bug Fixes

* the quality unlock's TLS through the VPN uses the system's own TLS library ([a8874af](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/a8874af20204d6d43efa58383ea838f03e07b8bf))

## [4.10.2-dev.5](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.2-dev.4...v4.10.2-dev.5) (2026-12-18)

### Bug Fixes

* the debug log shows where the quality unlock's connections through the VPN fail ([0bed431](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/0bed43146e92925178d4990811af0d1ec4595d80))

## [4.10.2-dev.4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.2-dev.3...v4.10.2-dev.4) (2026-12-18)

### Bug Fixes

* the quality unlock looks up Twitch's host names with the phone's own DNS ([06b02ea](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/06b02ead438b1068d231dc0d12bad9fff7da414a))

## [4.10.2-dev.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.2-dev.2...v4.10.2-dev.3) (2026-12-18)

### Bug Fixes

* switching the quality unlock on no longer fails with a TLS error through the VPN ([e9764e2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/e9764e236bfefd16eaa7614739680caefe94659e))

## [4.10.2-dev.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.2-dev.1...v4.10.2-dev.2) (2026-12-18)

### Bug Fixes

* the quality unlock no longer times out when the VPN's own DNS server stops answering ([77da3d4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/77da3d4f0adb4487f1f88a2e46bc2cc5144cdc16))

## [4.10.2-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.1...v4.10.2-dev.1) (2026-12-18)

### Bug Fixes

* switching the quality unlock on asks for the stream through the VPN while it plays, and reloads it only when that offers more ([4f99fd7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/4f99fd731771c655e2d404f3f36a589a3b38ba89))

## [4.10.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.0...v4.10.1) (2026-12-17)

### Bug Fixes

* the stream opened right after Twitch starts is ad-blocked, and switching the quality unlock on reloads it ([8403379](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/8403379c205f3ec30d25c4cc04136916f3eb68d7))
* with the quality unlock on, the stream opened right after Twitch starts reloads once when it has a higher quality ([5f5c941](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5f5c941384550ea66a1ce538ea9792612885138e))

## [4.10.1-dev.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.1-dev.1...v4.10.1-dev.2) (2026-12-16)

### Bug Fixes

* with the quality unlock on, the stream opened right after Twitch starts reloads once when it has a higher quality ([5f5c941](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5f5c941384550ea66a1ce538ea9792612885138e))

## [4.10.1-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.0...v4.10.1-dev.1) (2026-12-16)

### Bug Fixes

* the stream opened right after Twitch starts is ad-blocked, and switching the quality unlock on reloads it ([8403379](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/8403379c205f3ec30d25c4cc04136916f3eb68d7))

## [4.10.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.9.1...v4.10.0) (2026-12-14)

### Bug Fixes

* Hide chat mode messages also removes the snackbar box the message sits in ([3429091](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/34290917aa39e88eae54a869ce3bac3f9e9126f5))

### New Features

* ads with no ad-free feed are served empty: the stream holds its last picture, nothing covers the player ([3655315](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/365531554f9010439cff4d54edea2a7a53a48552))
* Interface hides the chat mode message, each switch says what it does, and the quality unlock reloads the stream ([633cea4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/633cea43817db0ed360b3c0a5513dd6aefbbe1e4))
* the quality unlock moves to another VPN server when one is too slow, and the backup's ad label goes once the ad is past ([c56337f](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/c56337fd032a0c4f947f465859a09d9d208ec68e))

## [4.10.0-dev.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.0-dev.2...v4.10.0-dev.3) (2026-12-14)

### New Features

* the quality unlock moves to another VPN server when one is too slow, and the backup's ad label goes once the ad is past ([c56337f](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/c56337fd032a0c4f947f465859a09d9d208ec68e))

## [4.10.0-dev.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.10.0-dev.1...v4.10.0-dev.2) (2026-12-14)

### Bug Fixes

* Hide chat mode messages also removes the snackbar box the message sits in ([3429091](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/34290917aa39e88eae54a869ce3bac3f9e9126f5))

## [4.10.0-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.9.1...v4.10.0-dev.1) (2026-12-14)

### New Features

* ads with no ad-free feed are served empty: the stream holds its last picture, nothing covers the player ([3655315](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/365531554f9010439cff4d54edea2a7a53a48552))
* Interface hides the chat mode message, each switch says what it does, and the quality unlock reloads the stream ([633cea4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/633cea43817db0ed360b3c0a5513dd6aefbbe1e4))

## [4.9.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.9.0...v4.9.1) (2026-12-12)

### Bug Fixes

* a stitched playlist never goes backwards: a poll holding only segments the player has, older than its newest, gives the last playlist again (Mor 2.2.2) ([df7a8ec](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/df7a8ec898982fe2c143b0b841372d0de57805a3))

## [4.9.1-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.9.0...v4.9.1-dev.1) (2026-12-12)

### Bug Fixes

* a stitched playlist never goes backwards: a poll holding only segments the player has, older than its newest, gives the last playlist again (Mor 2.2.2) ([df7a8ec](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/df7a8ec898982fe2c143b0b841372d0de57805a3))

## [4.9.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.8.0...v4.9.0) (2026-12-10)

### Bug Fixes

* Interface review: React Native's start-up order kept, a safer Following tap, a script file per content, restarts per host, failures on the Interface row ([ff41159](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/ff41159aa0aa062fe88ec1322b05fa4ed3865751))
* Interface: a start drops the last start's ids before clearing notes; a finger already down when the watch begins counts ([344373d](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/344373df4690449f728016cd4709726a97ddfa67))
* Interface: start problems and screen notes kept apart, a failed start retried only on a change, touches followed once Open on Following is on ([37f2590](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/37f25907f731486da9491fc967a61f150fd3b8e4))
* Interface: the hold waits until it's on React Native's JS thread, late loads and gone elements clear their notes, touches followed from the start ([da54546](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/da545461b9bbbaa393b1a864bcd754bb14d4471a))
* Interface: what still shows clears only on its own screen, a slow start stays noted, failed starts restart on a change, touches followed only for the Following tap ([42333dc](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/42333dc8410966e052cc114d63be112245bc6cb7))
* Open on Following after a restart with a stream open: the tap waits for Home to come to the front, and a mini player beside the tab doesn't hold it back ([dcc7de7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/dcc7de73a7ecc80b7db8932bb7114f475d61a4c9))
* Open on Following also after the Interface page restarts Twitch's screens ([7eff283](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/7eff283422c7ca3f505f98d7b9cc826760f5e9d6))
* Open on Following: the window counts from Home itself in front, a pass when focus returns, one coordinate space for the cover check ([664df69](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/664df6919f915775bf5d9f886e0830ea7967cda0))
* the Interface script loads (React Native's file loader is private in the app); gift and subscribe beside full screen chat are left out by the script ([b2da7f0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/b2da7f036bce52c1649ace6d909ff18385d60520))

### New Features

* an Interface page in Patch settings: hide stories, banners above chat, gift and subscribe beside full screen chat, on-screen celebrations; open on Following ([dd4df6e](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/dd4df6ebbeb600dc5841cc813e72ea29bdd198e3))
* the Interface changes are a patch of their own (Interface), which adds its row to Patch settings and the script hook ([a727523](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/a727523b6a8149bc75188847928062de4fa04975))

## [4.9.0-dev.5](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.9.0-dev.4...v4.9.0-dev.5) (2026-12-10)

### Bug Fixes

* Open on Following after a restart with a stream open: the tap waits for Home to come to the front, and a mini player beside the tab doesn't hold it back ([dcc7de7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/dcc7de73a7ecc80b7db8932bb7114f475d61a4c9))
* Open on Following: the window counts from Home itself in front, a pass when focus returns, one coordinate space for the cover check ([664df69](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/664df6919f915775bf5d9f886e0830ea7967cda0))

## [4.9.0-dev.4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.9.0-dev.3...v4.9.0-dev.4) (2026-12-10)

### Bug Fixes

* Interface review: React Native's start-up order kept, a safer Following tap, a script file per content, restarts per host, failures on the Interface row ([ff41159](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/ff41159aa0aa062fe88ec1322b05fa4ed3865751))
* Interface: a start drops the last start's ids before clearing notes; a finger already down when the watch begins counts ([344373d](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/344373df4690449f728016cd4709726a97ddfa67))
* Interface: start problems and screen notes kept apart, a failed start retried only on a change, touches followed once Open on Following is on ([37f2590](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/37f25907f731486da9491fc967a61f150fd3b8e4))
* Interface: the hold waits until it's on React Native's JS thread, late loads and gone elements clear their notes, touches followed from the start ([da54546](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/da545461b9bbbaa393b1a864bcd754bb14d4471a))
* Interface: what still shows clears only on its own screen, a slow start stays noted, failed starts restart on a change, touches followed only for the Following tap ([42333dc](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/42333dc8410966e052cc114d63be112245bc6cb7))
* Open on Following also after the Interface page restarts Twitch's screens ([7eff283](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/7eff283422c7ca3f505f98d7b9cc826760f5e9d6))

## [4.9.0-dev.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.9.0-dev.2...v4.9.0-dev.3) (2026-12-10)

### New Features

* the Interface changes are a patch of their own (Interface), which adds its row to Patch settings and the script hook ([a727523](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/a727523b6a8149bc75188847928062de4fa04975))

## [4.9.0-dev.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.9.0-dev.1...v4.9.0-dev.2) (2026-12-10)

### Bug Fixes

* the Interface script loads (React Native's file loader is private in the app); gift and subscribe beside full screen chat are left out by the script ([b2da7f0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/b2da7f036bce52c1649ace6d909ff18385d60520))

## [4.9.0-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.8.0...v4.9.0-dev.1) (2026-12-10)

### New Features

* an Interface page in Patch settings: hide stories, banners above chat, gift and subscribe beside full screen chat, on-screen celebrations; open on Following ([dd4df6e](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/dd4df6ebbeb600dc5841cc813e72ea29bdd198e3))

## [4.8.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.7.0...v4.8.0) (2026-12-10)

### Bug Fixes

* a label shown while the picture still owes a played ad doesn't bring its end forward ([f45e24a](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/f45e24aa6cb7fd31bfd970e15856f1b73f1c5ab1))
* a played ad's cover follows the video until it's off; a break right after keeps the cover and mute ([c691f40](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/c691f4043fff9ad0fda57ec75facbe09fb2be944))
* a played ad's mute ends when the polls stop; a quality switched to keeps the played ad; a flash leaves a played ad's end alone ([31eb4eb](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/31eb4eb1300ef4e9ceb952532485e45478d7d225))
* one picture-end deadline keeps a played ad's cover and mute through every path, a break right after included; the cover follows the video until then ([1651e70](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/1651e7059312527a5c8d9c457ab5c6a12306e61a))
* the played ad's cover stays until the picture is past it; a held ad over at the live edge stays cut; muted without a cover too ([5004872](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5004872c41f599b03f2d6f197cf9702060919218))

### New Features

* Mor 2.1.3: an ad no copy replaces plays under the black cover instead of freezing the stream; the cover takes every touch on the player ([8c7b953](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/8c7b9538a2242ca65b02404fa69e683f29d44d01))

## [4.8.0-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.7.0...v4.8.0-dev.1) (2026-12-09)

### Bug Fixes

* a label shown while the picture still owes a played ad doesn't bring its end forward ([f45e24a](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/f45e24aa6cb7fd31bfd970e15856f1b73f1c5ab1))
* a played ad's cover follows the video until it's off; a break right after keeps the cover and mute ([c691f40](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/c691f4043fff9ad0fda57ec75facbe09fb2be944))
* a played ad's mute ends when the polls stop; a quality switched to keeps the played ad; a flash leaves a played ad's end alone ([31eb4eb](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/31eb4eb1300ef4e9ceb952532485e45478d7d225))
* one picture-end deadline keeps a played ad's cover and mute through every path, a break right after included; the cover follows the video until then ([1651e70](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/1651e7059312527a5c8d9c457ab5c6a12306e61a))
* the played ad's cover stays until the picture is past it; a held ad over at the live edge stays cut; muted without a cover too ([5004872](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5004872c41f599b03f2d6f197cf9702060919218))

### New Features

* Mor 2.1.3: an ad no copy replaces plays under the black cover instead of freezing the stream; the cover takes every touch on the player ([8c7b953](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/8c7b9538a2242ca65b02404fa69e683f29d44d01))

## [4.7.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.6.0...v4.7.0) (2026-12-09)

### Bug Fixes

* A numbering reset is not taken for a stale poll; neutral words once the ad is past ([76ea6bd](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/76ea6bd921fb5aa2004f4b6f1e8fed163b9221af))
* A stale poll is told by sequence numbers, the Options line says the stream plays again ([4fc3cfe](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/4fc3cfe92884faf51acf650bd6a0a1f58acfeebe))
* Ad cover off once the live edge is past the ad, a stale search starts no wait, one break counted once ([59f4d6b](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/59f4d6b1a004afcf40b16b7fc2ca779ff3a0b0bb))
* Ear condom graph cut to its squircle once (no hairline at the corners), its shape made once per size; gaps in its levels logged ([dd17603](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/dd176039a5e9613306d1cc7344eaca11edca3a76))
* Ear condom graph: only the stream heard, pauses as silence, height from width on a squircle panel, crisp limit line ([9ec018f](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/9ec018f94d3a81e14d8f3b03090cb691d2f4378e))
* Ear condom graph's corners cut with the outside of its squircle (DST_IN under a path kept them square) ([45fd6c4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/45fd6c42525a782a8577cf059da176d299226b97))
* Ear condom limit label as wide as its widest value, never cut short, slider length steady while dragged ([d2033af](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/d2033aff51f88d7a031761d3f0ce438aff9564bf))

### New Features

* Ear condom graph: the stream's loudness of the last 8 s, the limit across it, what goes over in purple ([535d343](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/535d34300ee6f266afa1102ab2bb7e641c7be28a))
* Twitch 32.4.0, black ad cover with countdown, Ear condom, and Mor 2.0.13 to 2.1.2's filter and unlock changes ([6d9d626](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6d9d626fa6febd798dc659ee4dd3eebebf95dd47))

## [4.7.0-dev.4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.7.0-dev.3...v4.7.0-dev.4) (2026-12-09)

### Bug Fixes

* Ear condom limit label as wide as its widest value, never cut short, slider length steady while dragged ([d2033af](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/d2033aff51f88d7a031761d3f0ce438aff9564bf))

## [4.7.0-dev.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.7.0-dev.2...v4.7.0-dev.3) (2026-12-09)

### Bug Fixes

* Ear condom graph cut to its squircle once (no hairline at the corners), its shape made once per size; gaps in its levels logged ([dd17603](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/dd176039a5e9613306d1cc7344eaca11edca3a76))
* Ear condom graph: only the stream heard, pauses as silence, height from width on a squircle panel, crisp limit line ([9ec018f](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/9ec018f94d3a81e14d8f3b03090cb691d2f4378e))
* Ear condom graph's corners cut with the outside of its squircle (DST_IN under a path kept them square) ([45fd6c4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/45fd6c42525a782a8577cf059da176d299226b97))

### New Features

* Ear condom graph: the stream's loudness of the last 8 s, the limit across it, what goes over in purple ([535d343](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/535d34300ee6f266afa1102ab2bb7e641c7be28a))

## [4.7.0-dev.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.7.0-dev.1...v4.7.0-dev.2) (2026-12-09)

### Bug Fixes

* A numbering reset is not taken for a stale poll; neutral words once the ad is past ([76ea6bd](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/76ea6bd921fb5aa2004f4b6f1e8fed163b9221af))
* A stale poll is told by sequence numbers, the Options line says the stream plays again ([4fc3cfe](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/4fc3cfe92884faf51acf650bd6a0a1f58acfeebe))
* Ad cover off once the live edge is past the ad, a stale search starts no wait, one break counted once ([59f4d6b](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/59f4d6b1a004afcf40b16b7fc2ca779ff3a0b0bb))

## [4.7.0-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.6.0...v4.7.0-dev.1) (2026-12-09)

### New Features

* Twitch 32.4.0, black ad cover with countdown, Ear condom, and Mor 2.0.13 to 2.1.2's filter and unlock changes ([6d9d626](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6d9d626fa6febd798dc659ee4dd3eebebf95dd47))

## [4.6.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.5.0...v4.6.0) (2026-12-09)

### New Features

* Ad blocker asks Twitch's other players ahead of breaks, logged in and as more player types ([bf9bdb7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/bf9bdb7255d762c57ac1f600712c6235a4085366))

## [4.6.0-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.5.0...v4.6.0-dev.1) (2026-12-07)

### New Features

* Ad blocker asks Twitch's other players ahead of breaks, logged in and as more player types ([bf9bdb7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/bf9bdb7255d762c57ac1f600712c6235a4085366))

## [4.5.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.4.0...v4.5.0) (2026-12-03)

### Bug Fixes

* A song decode that is stopped ends at once, without trying Android's decoder ([218e90c](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/218e90c0bc2f1acd58ed40823ef379b721f43076))
* Any part's failure while split, at start too, is decoded again in one part ([0c34b02](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/0c34b02b7932729fefdac8c1003880e51ecbdf4c))
* Debug mode ends when the app is closed instead of logging again at every start ([6e9abab](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6e9abab8a88e3e33b87956af28f2da4217bdc433))
* Debug mode says it was turned off when the app was closed or stopped by Android ([0f5074b](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/0f5074bff0066db580833de50552fd4fab6353ac))
* Debug mode writes a crash to its log before the app ends ([f303905](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/f303905bf0f0a31d3546a964f7cfcdbb730564ce))
* Only the app's main process ends a Debug mode left on ([457e240](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/457e240500d48b4f506548cf1cfe7ccc1781a99b))
* Retry can't be pressed while a copy loads, and a song with no usable copy keeps the spare request ([7ed3880](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/7ed388031fe4ddae1fa965333cdd080c07919e78))
* Song copies really decode in parts: seeks land before each part, failures fall back to one part and are logged ([fb1fb74](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/fb1fb74e431517a85ed71bb3a468ebfa71fe0a7e))
* Song removal keeps its spare Shazam request after a Retry, and Retry stays put ([c889cd8](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/c889cd83eb8156d770ea63035b50b24ba96f6084))
* Song removal's Retry button shows while resting, and asks Shazam at once ([0f53783](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/0f53783f5b7df13d150595415c44918227dd8990))
* The lock hides the full-screen channel band at once, even below the shrunk video ([efafd28](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/efafd28f3050ab02ef9b9fe55434b95ebf6eb7b0))
* The lock hides the full-screen channel panel at once, its contents too ([d8d88e5](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/d8d88e5f4a26c11c8ad485b7a6ee78c2ad8515ae))
* The lock hides the full-screen panel's buttons at once too ([4e37f4a](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/4e37f4adc19c908a4a1b62403975a5152892f924))

### New Features

* Song removal listens every 20 s without resting, keeping one Shazam request spare ([e61bd8d](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/e61bd8d3e117537436989d322e5eb129882b5256))

### Improvements

* Debug mode logs what the player is served on every playlist ([7486908](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/74869081bf5f8d5cecbfd11445bd0b271743643c))
* Song copies decode in the app, in about a second instead of 10-15 ([5490d61](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5490d61c2beb467923d9c9e709cd1ba6a3168159))
* Song copies decode in up to four parts at once, at normal priority ([33096c8](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/33096c84dac62f9a0e53182040d5b54e3d7853d6))

## [4.5.0-dev.7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.5.0-dev.6...v4.5.0-dev.7) (2026-12-03)

### Bug Fixes

* The lock hides the full-screen panel's buttons at once too ([4e37f4a](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/4e37f4adc19c908a4a1b62403975a5152892f924))

## [4.5.0-dev.6](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.5.0-dev.5...v4.5.0-dev.6) (2026-12-03)

### Bug Fixes

* The lock hides the full-screen channel panel at once, its contents too ([d8d88e5](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/d8d88e5f4a26c11c8ad485b7a6ee78c2ad8515ae))

## [4.5.0-dev.5](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.5.0-dev.4...v4.5.0-dev.5) (2026-12-03)

### Bug Fixes

* A song decode that is stopped ends at once, without trying Android's decoder ([218e90c](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/218e90c0bc2f1acd58ed40823ef379b721f43076))

## [4.5.0-dev.4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.5.0-dev.3...v4.5.0-dev.4) (2026-12-03)

### Bug Fixes

* The lock hides the full-screen channel band at once, even below the shrunk video ([efafd28](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/efafd28f3050ab02ef9b9fe55434b95ebf6eb7b0))

### Improvements

* Debug mode logs what the player is served on every playlist ([7486908](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/74869081bf5f8d5cecbfd11445bd0b271743643c))
* Song copies decode in the app, in about a second instead of 10-15 ([5490d61](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5490d61c2beb467923d9c9e709cd1ba6a3168159))

## [4.5.0-dev.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.5.0-dev.2...v4.5.0-dev.3) (2026-12-03)

### Bug Fixes

* Debug mode writes a crash to its log before the app ends ([f303905](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/f303905bf0f0a31d3546a964f7cfcdbb730564ce))

## [4.5.0-dev.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.5.0-dev.1...v4.5.0-dev.2) (2026-12-03)

### Bug Fixes

* Any part's failure while split, at start too, is decoded again in one part ([0c34b02](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/0c34b02b7932729fefdac8c1003880e51ecbdf4c))
* Debug mode says it was turned off when the app was closed or stopped by Android ([0f5074b](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/0f5074bff0066db580833de50552fd4fab6353ac))
* Only the app's main process ends a Debug mode left on ([457e240](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/457e240500d48b4f506548cf1cfe7ccc1781a99b))
* Retry can't be pressed while a copy loads, and a song with no usable copy keeps the spare request ([7ed3880](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/7ed388031fe4ddae1fa965333cdd080c07919e78))
* Song copies really decode in parts: seeks land before each part, failures fall back to one part and are logged ([fb1fb74](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/fb1fb74e431517a85ed71bb3a468ebfa71fe0a7e))
* Song removal keeps its spare Shazam request after a Retry, and Retry stays put ([c889cd8](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/c889cd83eb8156d770ea63035b50b24ba96f6084))

## [4.5.0-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.4.1-dev.1...v4.5.0-dev.1) (2026-12-03)

### New Features

* Song removal listens every 20 s without resting, keeping one Shazam request spare ([e61bd8d](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/e61bd8d3e117537436989d322e5eb129882b5256))

## [4.4.1-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.4.0...v4.4.1-dev.1) (2026-12-03)

### Bug Fixes

* Debug mode ends when the app is closed instead of logging again at every start ([6e9abab](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6e9abab8a88e3e33b87956af28f2da4217bdc433))
* Song removal's Retry button shows while resting, and asks Shazam at once ([0f53783](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/0f53783f5b7df13d150595415c44918227dd8990))

### Improvements

* Song copies decode in up to four parts at once, at normal priority ([33096c8](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/33096c84dac62f9a0e53182040d5b54e3d7853d6))

## [4.4.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.3.4...v4.4.0) (2026-11-28)

### New Features

* Ad blocker problems shown live under its switch, as song removal's ([2623322](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/26233226cbc78d0d2c4a26e1334867d0f41318ee))

## [4.4.0-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.3.4...v4.4.0-dev.1) (2026-11-28)

### New Features

* Ad blocker problems shown live under its switch, as song removal's ([2623322](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/26233226cbc78d0d2c4a26e1334867d0f41318ee))

## [4.3.4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.3.3...v4.3.4) (2026-11-27)

### Bug Fixes

* Debug log lists only what shows over the video when the screen is locked ([59b2664](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/59b2664fe05562b99cb13a26819bcebcd7204c78))

## [4.3.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.3.2...v4.3.3) (2026-11-27)

### Bug Fixes

* Screen lock hides the controls' panel at once, and song removal problems stay in their pill ([599d702](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/599d7020f57477f7766b270a7519623875a57cfe))
* Screen lock no longer flickers, review fixes across the ad blocker, VPN and song removal, and lighter song removal ([fbfa345](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/fbfa345d79475bfd41a832da8d9ed6fdade54c0e))

## [4.3.3-dev.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.3.3-dev.1...v4.3.3-dev.2) (2026-11-27)

### Bug Fixes

* Screen lock no longer flickers, review fixes across the ad blocker, VPN and song removal, and lighter song removal ([fbfa345](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/fbfa345d79475bfd41a832da8d9ed6fdade54c0e))

## [4.3.3-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.3.2...v4.3.3-dev.1) (2026-11-27)

### Bug Fixes

* Screen lock hides the controls' panel at once, and song removal problems stay in their pill ([599d702](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/599d7020f57477f7766b270a7519623875a57cfe))

## [4.3.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.3.1...v4.3.2) (2026-11-24)

### Bug Fixes

* Ad blocker hands playlists to the player as its own clients do, keeps numbering across qualities after a break, and E4 playlists are blocked ([a09d82e](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/a09d82ea035adc20244949242f0826606ac67dc9))

## [4.3.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.3.0...v4.3.1) (2026-11-24)

### Bug Fixes

* Ad blocker leaves Twitch's playlists as they are outside ads (as Purple AdBlock), and the Debug mode row shows its state ([b3add12](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/b3add12890e199fc69464f8c35f4875d09326b6c))

## [4.3.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.2.2...v4.3.0) (2026-11-23)

### New Features

* Highest quality switch, a closable log window, and a detailed log of the video and the phone ([053e63e](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/053e63e0ae759f98a67e5591264b8fdd3528941a))

## [4.2.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.2.1...v4.2.2) (2026-11-21)

### Bug Fixes

* Patch switches in the native player's Options ([e37a528](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/e37a5289cdf4d2df4d7c48074df20fc383003da0))

## [4.2.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.2.0...v4.2.1) (2026-11-21)

### Bug Fixes

* Screen lock and song pill in the native player's controls, and back after an error ([89042cb](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/89042cb6b0f990a719b679531aafb0a8ed9b895f))

## [4.2.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.1.1...v4.2.0) (2026-11-20)

### New Features

* Screen lock inside the player's controls, song removal status in a few words, patcher 2.4.0 ([a4f0a68](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/a4f0a68baa1c8c179c900eb81897b29fe6ca0cc2))

## [4.1.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.1.0...v4.1.1) (2026-11-16)

### Bug Fixes

* Song pill in the vertical view, and review fixes for the screen lock ([8b462b7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/8b462b71b7f2346c5d582553e9fe0c8d18fd262c))
* The screen lock works on both of Twitch's players and moves aside for labels ([bef5262](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/bef5262b356539e0da30aa9a4fc69bb5246f3f02))

## [4.1.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.0.1...v4.1.0) (2026-11-16)

### Bug Fixes

* Display ads beside the stream (LeftThird, Banner) are declined ([0c61303](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/0c613037f5d70a73b29ca6270714766b323a2048))

### New Features

* Screen lock in full screen, and a song removal pill on the player ([651b810](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/651b81079092fb9a23fd1226c543b810d2d70c7c))

## [4.0.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v4.0.0...v4.0.1) (2026-11-15)

### Bug Fixes

* Patch switches in full screen and in the vertical view's Options ([dd1074d](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/dd1074da019b079ebd3b7b503889f19d200ab0ad))
* Safer injection of the patch switches in every Options layout ([33508c0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/33508c0ecafd2e13888c81b43386c5bce69a3229))

## [4.0.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v3.0.3...v4.0.0) (2026-11-15)

### ⚠ BREAKING CHANGES

* the Detailed log switch in Settings, Preferences is gone; it is Debug mode in Settings, Patch settings now.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_01CMF1BzWRsg9zTYU8F2p8HB

### Bug Fixes

* Lasting song removal problems stay shown, a replaced VPN server is never reused ([6dbf64d](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6dbf64d33e1a7c59be503e4250ccde8bfc1a7b04))
* One toast for a song library problem, and Add a VPN server clears once one is added ([b2288e3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/b2288e360a761071dc717c1434a3a5af97328d62))
* Polish of song removal, the quality unlock and the settings ([f16b187](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/f16b1877ab3b69f21c7e19d4059ca11978aceaa1))
* Song copies are decoded about twice as fast ([8872e1a](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/8872e1a2f00cb7b5484f26e933fe644cc43154e4))
* Song removal and the VPN only for the stream being watched ([3cf4ed5](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/3cf4ed561bae5ee34c304571a1cd9e544f69759d))

### New Features

* Song removal is switched on per channel ([d9c3c6e](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/d9c3c6e0ccc75c9a8ffa7d754dc45e9e5472264d))
* Song removal, quality unlock and patch settings ([b2e2f1f](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/b2e2f1fce52fe6b96dedcdbd0fbba2abcc8c421f))

## [3.0.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v3.0.2...v3.0.3) (2026-11-09)

### Bug Fixes

* No ad label in picture in picture or the mini player ([5aa9f92](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5aa9f92c93a80f8096a781227cd976482babc8f7))

## [3.0.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v3.0.1...v3.0.2) (2026-11-09)

### Bug Fixes

* No ad label on feed previews while scrolling ([8790ff3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/8790ff3f0c5a44982729a3590f97d6dd4a1cc38c))

## [3.0.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v3.0.0...v3.0.1) (2026-11-09)

### Bug Fixes

* In Audio Only mode the ad block shows as a message instead of a misplaced label ([1532248](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/1532248d9dad7fb76bfd701c09a04c46f545f52f))

## [3.0.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v2.1.5...v3.0.0) (2026-11-09)

### ⚠ BREAKING CHANGES

* Version 3 of the patches. Includes the fixes and efficiency work since 2.1.5.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>
Claude-Session: https://claude.ai/code/session_01CMF1Byn4vzgmF1mbGXbNkJ

### Bug Fixes

* Backup streams that stop refreshing, false error codes, and less work per playlist ([1c3f24d](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/1c3f24dc2b7b1fdcbff9c1a10c73ab194d84d24c))

### New Features

* Version 3, ad feedback for past broadcasts and a message when the label cannot be placed ([b7678e2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/b7678e2922413c61af745e89937ca7b3fef9d333))

## [2.1.5](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v2.1.4...v2.1.5) (2026-11-01)

### Bug Fixes

* Block the main page's banner and feed ads again, without a label ([bff8766](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/bff8766c43354e897f38036a17f149c45819374c))

## [2.1.4](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v2.1.3...v2.1.4) (2026-11-01)

### Bug Fixes

* Only block the ad server while a stream is being watched ([768cd84](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/768cd84bb86b841cc71e323003136d2cfd967749))

## [2.1.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v2.1.2...v2.1.3) (2026-11-01)

### Bug Fixes

* Client-side ad blocking ran on few paths; label tied to the watched stream ([9d4fc80](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/9d4fc80731b02735a895fdf9bf790af53e8a2041))

## [2.1.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v2.1.1...v2.1.2) (2026-11-01)

### Bug Fixes

* Ad feedback only while watching a stream, over its video ([c505e51](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/c505e51d83572303478aa078491e57b2030a0ce1))

## [2.1.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v2.1.0...v2.1.1) (2026-11-01)

### Bug Fixes

* Visible "Blocking ads" label and no 5 second stalls during an ad ([9d1d67f](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/9d1d67f3b25b966f07e57370e47b9fd890020c7f))

## [2.1.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v2.0.0...v2.1.0) (2026-11-01)

### New Features

* Block the ads the app plays itself ([9be9f21](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/9be9f21f8be90e85bb0216ea698fdc557b4d7aa3))

## [2.0.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.3.3...v2.0.0) (2026-10-28)

### ⚠ BREAKING CHANGES

* version 2 of the patches. Ad break handling changed:
breaks are tracked per quality and end after two clean playlist polls.

Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>

### New Features

* Version 2, fixes from the code review ([c7c7357](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/c7c735759f639ff34ad9d66437c0692799320804))

## [1.3.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.3.2...v1.3.3) (2026-10-28)

### Bug Fixes

* Only treat segments as ads while a stitched ad is announced ([e58caf1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/e58caf13e1953041f0ec3f6ae31a9fce08bc887f))

## [1.3.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.3.1...v1.3.2) (2026-10-28)

### Bug Fixes

* Remove the encrypted DNS, keep blocking ad servers ([7b6f9db](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/7b6f9dbf0dd1880ca1ca3247b626dee310cb052e))

## [1.3.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.3.0...v1.3.1) (2026-10-28)

### Bug Fixes

* Ask encrypted DNS and the phone's DNS at the same time ([4b24165](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/4b24165fc0c5e57452ea9d980d4372ed25616967))

## [1.3.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.2.1...v1.3.0) (2026-10-28)

### New Features

* Block ad servers and use encrypted DNS inside the app ([7345729](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/7345729f26184102f49afe23e4835ed2b384c0ad))

## [1.2.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.2.0...v1.2.1) (2026-10-28)

### Bug Fixes

* Ad blocking crashed on every stream in v1.2.0 (E3) ([6231de0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6231de0684541ebcb7f59786b03d61d5b8f31f44))

## [1.2.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.1.3...v1.2.0) (2026-10-28)

### New Features

* Detailed log switch in Settings, Preferences ([ca0b2e7](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/ca0b2e7c6d88225204c0825e3da85121f21d9a07))

## [1.1.3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.1.2...v1.1.3) (2026-10-28)

### Bug Fixes

* Stop flooding Twitch with requests when no ad-free stream exists ([7891ea2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/7891ea2380b3192995d2984da19824603cb0ff9a))

## [1.1.2](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.1.1...v1.1.2) (2026-10-28)

### Bug Fixes

* Leave stream previews alone and hide the label when the ad ends ([6640bbc](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6640bbc93be149000d83482b9a6bb68a26923325))

## [1.1.2-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.1.1...v1.1.2-dev.1) (2026-10-28)

### Bug Fixes

* Leave stream previews alone and hide the label when the ad ends ([6640bbc](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/6640bbc93be149000d83482b9a6bb68a26923325))

## [1.1.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.1.0...v1.1.1) (2026-10-28)

### Bug Fixes

* Place the Blocking ads label in the corner of the video ([5d49b84](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5d49b84cfdef17d8f034d35f7de8c764bf5c24c9))
* Stop false E1 warning when opening a stream ([8554c25](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/8554c2566984a1cab48f9d529c54b335bb1dcd16))

## [1.1.1-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.1.0...v1.1.1-dev.1) (2026-10-28)

### Bug Fixes

* Place the Blocking ads label in the corner of the video ([5d49b84](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/5d49b84cfdef17d8f034d35f7de8c764bf5c24c9))
* Stop false E1 warning when opening a stream ([8554c25](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/8554c2566984a1cab48f9d529c54b335bb1dcd16))

## [1.1.0](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.0.0...v1.1.0) (2026-10-28)

### Bug Fixes

* Stop endless loading when switching between ad-free and original stream ([20d64c6](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/20d64c65ef16445367745a044cd95e1f31fe6ddb))

### New Features

* Show a small "Blocking ads" label while an ad break is blocked ([eb0c7d3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/eb0c7d3697a7c9487ee5ddcf3b86dbf220e6d488))

## [1.1.0-dev.1](https://github.com/Overhypedcat/overhypedcat-twitch-patches/compare/v1.0.0...v1.1.0-dev.1) (2026-10-28)

### Bug Fixes

* Stop endless loading when switching between ad-free and original stream ([20d64c6](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/20d64c65ef16445367745a044cd95e1f31fe6ddb))

### New Features

* Show a small "Blocking ads" label while an ad break is blocked ([eb0c7d3](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/eb0c7d3697a7c9487ee5ddcf3b86dbf220e6d488))

## 1.0.0 (2026-10-28)

### New Features

* Block Twitch stream ads ([53bce00](https://github.com/Overhypedcat/overhypedcat-twitch-patches/commit/53bce00f902913ed0e0ba3ee608c4c0caf58aa4b))
