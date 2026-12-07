## [0.1.11](https://github.com/fyfixCOM/fifix/compare/v0.1.10...v0.1.11) (2026-12-07)

### 🐛 Bug Fixes

* **Discord - Custom themes, AMOLED & Material You:** Fixed theme color table hook targeting `575`/`589` instead of `SemanticColors` (`577`) ([#4](https://github.com/fyfixCOM/fifix/issues/4))
* **Discord - Flux Dispatcher & Nitro themes:** Fixed live Flux Dispatcher singleton ID (`584`/`504` → `572`), prevented `504` (`packages/flux`) from poisoning `fluxModule`, and fixed double-wrapping in `rearmDispatcher`, restoring Keep deleted messages, Nitro themes interceptor, notifications, removed alerts, quests, badges, call timer, auto-mute, and other Flux-driven features ([#4](https://github.com/fyfixCOM/fifix/issues/4))
* **Discord - Confirmation dialogs & quick actions:** Fixed `AlertActionCreators` ID (`5542` → `6259`) for `alerts.show`, restoring `quickDelete`, `noConfirmPin`, `fastDeleteChannels`, and native Fifix confirmation alerts
* **Discord - Avatars & media:** Fixed `AvatarUtils` ID (`1417` → `1414`) for `fullImages`, `serverEdit`, `saveMediaAssets`, `reverseImageSearch`, `patPat`, and `saveExpressions`
* **Discord - Remove anything (`hideAnything`):** Fixed all 45 hooked module IDs for Discord 355.10 and separated `quickReactions` (`12670` `EmojiRow`) from `LongPressMessageActionSheet` (`12633`) so hiding quick reactions no longer breaks long-pressing messages
* **Discord - Stale 355.10 module IDs:** Fixed `serverEdit` local-edit safety guard (`8404`/`8405`/`20438` → `5177`), `hiddenChannels` facades (`8731`/`7015`/`7060`/`16402`/`16215`/`18786`/`10205` → `5155`/`5236`/`5238`), `splitMessages` (`11156`/`15662`/`11157`/`1072`), `accountSwitcher` (`14832`), `customIdle` (`1072`), `callTimer` (`16106`), `removedAlerts`/`serverInfo` (`8137`/`6907`/`8404`), `StickersStore` (`7010`), `noteIndicators` (`15776`), `keepScreenAwake` (`12897`), `unlockStreamQuality` (`15636`), `statusPresets` (`9540`), `autoMuteNewGuilds` (`7883`), `appIcons` (`15316`), `readAll` (`19064`), and `reviewUI`/`cleanLinks` (`575`/`8106`/`7946`)

## [0.1.10](https://github.com/fyfixCOM/fifix/compare/v0.1.9...v0.1.10) (2026-12-07)

### 🐛 Bug Fixes

* **Discord - Duplicate buttons and indicators:** Fixed `rehookNow` re-activating already-hooked or unloaded modules on storage restore, preventing duplicated buttons such as `Add to a server`, `Read all`, and device indicators ([#3](https://github.com/fyfixCOM/fifix/issues/3))
* **Discord - Jump to first message:** Fixed missing arrow icon at the bottom of chats by using registered arrow asset module `14677` instead of `ArrowLargeDownIcon.tsx` (`20658`) and validating icon sources ([#2](https://github.com/fyfixCOM/fifix/issues/2))

## [0.1.9](https://github.com/fyfixCOM/fifix/compare/v0.1.8...v0.1.9) (2026-12-04)

### 🐛 Bug Fixes

* **Discord - Jump to first message:** Fixed chat crash caused by stale icon module ID `13194` instead of `ArrowLargeDownIcon` ([#1](https://github.com/fyfixCOM/fifix/issues/1))

## [0.1.8](https://github.com/fyfixCOM/fifix/compare/v0.1.7...v0.1.8) (2026-12-03)

### 🐛 Bug Fixes

* **Discord:** Fixed remaining 352.17 module IDs in the dispatcher to match Discord 355.10

## [0.1.7](https://github.com/fyfixCOM/fifix/compare/v0.1.6...v0.1.7) (2026-12-03)

### 🐛 Bug Fixes

* **Discord - Typing indicator unlock:** Fixed `typingIndicatorUnlock` config hook to also set `unlocked` and `isPremium` flags so the editor unlocks without the Nitro upsell

## [0.1.6](https://github.com/fyfixCOM/fifix/compare/v0.1.5...v0.1.6) (2026-12-03)

### 🐛 Bug Fixes

* **Discord - Safe screenshots:** Fixed `screenshotRedactor` not redacting row-level `username` and `avatarURL` in chat messages

## [0.1.5](https://github.com/fyfixCOM/fifix/compare/v0.1.4...v0.1.5) (2026-12-03)

### 🐛 Bug Fixes

* **Discord - Typing avatars settings layout:** Fixed `TypingAvatarsSettings` nesting `TableSwitchRow` inside `TableRow` trailing, which clipped the rows off the right edge
* **Discord - Rich Presence Studio dispatch:** Fixed `customRPC` referencing the empty `584` shim instead of Flux `504`

## [0.1.4](https://github.com/fyfixCOM/fifix/compare/v0.1.3...v0.1.4) (2026-12-03)

### 🐛 Bug Fixes

* **Discord - Startup crash on boot:** Fixed the build script injecting `rehookSelectedModules` into `$core` after `rehookNow` was inlined, so Discord boots cleanly without crashing

## [0.1.3](https://github.com/fyfixCOM/fifix/compare/v0.1.2...v0.1.3) (2026-12-03)

### 🔧 Improvements

* **Discord - Quiet replies stay off for one reply:** Added a "Keep it off for one reply" switch in Quiet replies (`quietRepliesLocked`) that hooks `updatePendingReplyShouldMention` alongside `createPendingReply` and `createShallowPendingReply` so the @ mention toggle in the reply bar cannot turn the ping back on
* **Discord - Upload compression cap:** Added an "Only files over the limit" switch in Compress uploads (`compressUploadsCap`) so files that already fit under the upload limit are left untouched
* **Discord - ShowMeYourName plain names & readable role colours:** Added "Hide special characters" (`showMeYourNamePlain`) to strip decorative emoji/symbols from display names while keeping the real `@username`, plus "Keep names readable" (`showMeYourNameReadable`) and "Brighten Discord's gold" (`showMeYourNameReadableGold`) to lift dark role colours for chat readability
* **Discord - Stop interface animations:** Added "Stop interface animations" (`reduceAnimationsSpeed`) in Reduce chat animations, setting Discord's global animation speed to 0 after React Native initializes
* **Discord - Jump to first message only when scrolled up:** Added "Only when scrolled up" (`jumpToTopScrolled`) in Jump to first message so the button hides when you are at the bottom of the chat

## [0.1.2](https://github.com/fyfixCOM/fifix/compare/v0.1.1...v0.1.2) (2026-12-02)

### 🐛 Bug Fixes

* **Discord - Debug logging and the crash screen off on a fresh install:** Fixed both starting off until you found them in Troubleshooting, so a crash on a fresh install left nothing behind and a report could only say "it closed". They are on the moment Fifix starts, the debug log records Discord's first second instead of starting when you open the page, and the crash screen is armed after every launch. A settings file from 0.1.1 or older turns both on once; turning either off is remembered and never overridden again
* **Discord - Crash screen state after a restart:** Fixed the native side keeping the crash screen state from the last session in memory only: the setting is now sent at startup as well as when the switch changes, so the switch and what actually happens can't drift apart
* **Discord - A second switch for the same faces:** Fixed Text face shortcuts (its own switch, row, icon and search words for `/shrug`, `/tableflip`, `/unflip` and `/lenny`) existing beside Text macros, which expands the same commands; the feature is gone and Text macros is the one switch that does it, so typing `/shrug` still works exactly as before
* **Discord - The bulk-delete gutter crash (0.1.0, Resource ID #0x7f0703b1):** Fixed the message list closing on a missing resource id by guarding the dimension lookup inside `BulkDeleteDrawer.gutterWidthPx`; the whole method is verified against the built `extensions/chat.mpe`, which now carries a try/catch from the `getDimensionPixelSize` call to the handler, falls back to Discord's own 2dp gutter when the id belongs to nothing, and caches the result so a stale id throws once instead of once per row per frame

### 🔧 Improvements

* **Discord - Two developer notes are no longer shipped:** `AGENTS.md` and `PORTING.md` were removed from the repository along with every reference to them, so the working notes a contributor reads are `CONTRIBUTING.md` and `CHANGELOG.md` alone
* **Discord - 29 languages in step:** The performance footnote was retranslated in all 29 languages and 10 strings that no longer existed were dropped (the removed feature's own row and labels), so every language file matches the English source key for key, 2921 strings each

## [0.1.1](https://github.com/fyfixCOM/fifix/compare/v0.1.0...v0.1.1) (2026-12-02)

### 🐛 Bug Fixes

* **Discord - Crash when opening or scrolling a server:** Fixed a fatal crash (Resource ID #0x7f0703b1) that closed Discord on the message list. The bulk-delete selection circle read Discord's gutter dimension through an id compiled into the patch, and Discord renumbers its resources between builds: the lookup now falls back to Discord's own 2dp gutter when the id belongs to nothing, so a missing dimension can never kill the app again
* **Discord - Features that did nothing with the switch on:** Fixed the second case of one switch statement never running. Discord's module dispatcher had two blocks for the same module id, and JavaScript stops at the first one, so Free Nitro, custom client themes, stream quality and the soundboard opened no gate at all while everything else in that block - app icons, the theme tables, account switching - worked. Both blocks are one now, and the build fails if any switch declares the same id twice
* **Discord - Free Nitro, themes and stream quality for the signed-in user:** Fixed the capability checks only answering yes when Discord handed them your user object. Some screens ask the same question with no argument, which means "the person looking at this", and that was read as "not you". They now open for your user either way - and still answer no for anyone else, which one gate in 0.1.0 got wrong by answering yes to everybody
* **Discord - Custom typing indicator gate:** Fixed the Nitro check behind the typing editor answering yes for any user it was asked about. It now answers yes only for the signed-in user, and Discord answers the rest
* **Discord - Patch Health reporting failures that were not there:** Fixed 79 of the 411 contract checks naming a module or an export that Discord 355.10 does not have - `#584.default missing` was an empty module, and the checks that meant something were mixed in with them. Every remaining check was verified against this build, a check that cannot pass is no longer shipped, and the build refuses one that would
* **Discord - Removal mode rows that were never marked:** Fixed five removal targets hooked twice on the same module, where only the first wrap ran: quick reactions, the chat beginning, the profile note, the guild header and the You tab's friends and orbs. Each is one chained hook now
* **Discord - Avatars in the typing bar page:** Fixed the page showing every option as off on a fresh install by adding the "show every avatar that fits" choice the saved setting already understood
* **Discord - Silent module drops:** Fixed the dispatcher's module table being a fixed size with nothing checking it, so a Discord build that renumbers past its end would lose features without a word; the build now fails when a selected module does not fit

* **Discord - Features that stayed asleep when Discord had already opened the module:** Fixed the last case of a switch that says on and changes nothing. Discord requires a module the first time something imports it and caches the result, and the chat is opened inside its very first import - so a module loaded before Fifix could wrap Metro's `__d` kept the exports Discord built itself, and no hook ever saw them. The dispatcher now hooks a selected module the moment anything requires it (Metro's `__r` is wrapped too) and re-runs over every selected id once storage is ready, always against the object Discord already holds, never a copy. tests/early_modules_behaviour.cjs requires a module before Fifix starts and fails the build if it is still stock afterwards
* **Discord - A gate that threw instead of answering:** Fixed the typing-indicator perk check reading `getCurrentUser` off a store without checking it was there. The hook guard caught the TypeError and answered with Discord's own value, so the editor stayed locked and only the debug log knew; the reader is guarded now, and tests/typing_indicator_unlock.cjs fails the build when any hook throws
* **Discord - The custom typing indicator page:** Fixed the page drawing two bare labels: the option rows passed a `description` prop that Discord's table row does not read (they use the switch row's `subLabel` now), a group title carried a prop that does not exist, and the page offered a preview setting that no page ever wrote. It now shows what the switch changes, draws the typing bar with the picked emoji, and has no dead setting left
* **Discord - Icon packs that never applied:** Fixed `hookAssetRegistryModule` being defined but never reached: module 1119 was selected and then never dispatched, so a pack picked from settings resolved through Discord's original table

## [0.1.0](https://github.com/fyfixCOM/fifix/compare/v0.1.0...v0.1.0) (2026-12-01)

### 🚀 Updated App Support

* **Discord - 355.10:** The port is built against Discord 355.10 (versionCode 355010). Other builds are refused with one line naming the version Fifix expects instead of a dozen fingerprint errors

### ✨ New Features

* **Discord - Safe screenshots:** Names become User 1, User 2 and so on, avatars go, and tokens, card numbers, e-mails, phone numbers and IP addresses are blanked, so a screenshot is safe to post and only this phone's view changes
* **Discord - Hide a message here:** A hold-menu row hides one message on this phone with a toast; nothing is deleted on Discord's side and a reload brings it back
* **Discord - Check before sending:** Asks once, before a message leaves the phone, when it looks like it carries an API token, a card number, an e-mail or a phone number
* **Discord - Save message attachments:** One hold-menu row sends a message's pictures and files to Downloads through Discord's own downloader, keeping the file name
* **Discord - Remind me later:** A hold-menu row with 1 hour, 8 hours, tomorrow and a week, kept in its own file so it still fires after Discord restarts
* **Discord - Pronouns next to names:** Discord's profile pronouns appear beside the name in chat; when a profile has none, PronounDB is asked with the user ID only, once per person
* **Discord - Avatars in the typing bar:** Small avatars of the people typing sit in front of the dots, a +N counts the rest, the count stops at the limit picked in settings and the typing text stays exactly where it was
* **Discord - Custom typing indicator:** Discord's own editor for the Nitro typing emoji, animation and suggestion opens without a subscription, with the perk's own check answering yes; the style is drawn on your phone and nothing is bought or faked
* **Discord - Three tiers on every switch:** Each row and patch now says Safe, Client-only or Account Risk, and separately Uses the internet for the six that reach an outside service

### 🐛 Bug Fixes

* **Discord - Every switch now takes effect the moment Discord builds the module:** Fixed the last way a switched-on feature could stay silent. Hooks used to wait for React Native's initializer (module 120) to return, but Discord opens the chat inside its very first import, long before that: by the time the hook ran, the chat had already captured the unpatched exports, so the wrap landed on a value nobody read. Modules are now dispatched the moment Metro builds them, an unarmed dispatcher no longer parks them in a queue that never drains, and the module table is big enough for 355.10's highest ids (it was 32,768, so anything above it was silently dropped). tests/early_modules_behaviour.cjs imports a module before the initializer returns and fails the build if it is not hooked
* **Discord - Features did nothing:** Fixed the dispatcher addressing modules 355.10 no longer uses, so a switch turned on a feature that hooked nothing. Two separate faults: 193 of 227 hook ids were still on 352.17 numbers, and 45 more pointed at modules Discord reduced to empty `module.exports = require(...)` shims (584 instead of the Flux object at 504, 589/590/591 instead of the colour tables at 575/579/578, 10107 instead of the message menu at 12633). Every stub is now listed, replaced and gated: scripts/verify_runtime_ids.py fails the build if any hook lands on one again
* **Discord - Keep deleted messages:** Fixed the feature not working even with the switch on: the dispatcher wrapper was installed on the empty shim at 584, so MESSAGE_DELETE never reached it, and the message store was wrapped on `exports.default` instead of the object the chat reads from. Both are now armed on the real modules, in whichever order they load, and a behaviour test (tests/keep_deleted.cjs) deletes a message and asks the store for it back
* **Discord - 33 hooks that could never run:** Fixed hooks that named an export the module does not have, so they wrapped nothing: Permissions (read from the token manager instead of shared/Constants), shouldAnimateSticker, useFavoriteGIFsMobile, getMobileOptimizedSrc, canUserUse, canUsePremiumAppIcons, getAttachmentPayload, MediaEngineContextTypes, MobileAudioSound, maybeFetchSoundboardSounds, uploadEmoji, ClearAfterValues, LegacyScrollView, toSettingListItems, useSearchSegmentedControlState and the guild header height hook. scripts/audit_hooks.py now checks all 623 hooks against the bundle and fails the build if one cannot work
* **Discord - 13 modules the dispatcher never received:** Fixed feature modules that had a hook but were never registered for instrumentation (GameGenres, IdGenerator, BaseIconImage, TrackedHTTPUtils, CardTokens, Clipboard, useNameplate, EntitlementFeatureNames, DoubleTapToReactUtils, MessageImpressionAnalyticsHelpers, showVoiceChannelCall, SettingRendererUtils, useSearchSegmentedControlState), so they only ran when another feature happened to load the same module. scripts/audit_coverage.py keeps that list empty
* **Discord - Switches that wrote nowhere:** Fixed four more helpers asking for an export their module does not have: the message-length gate (PremiumPerkGates has no default export), the voice call timer (`getChannelId` is not exported anywhere in 355.10), the icon tables (one source was an empty require shim), and Guild lurk (`joinGuild` does not exist, so it now says the server can't be previewed instead of pretending to join). scripts/audit_hooks.py fails the build on any such request
* **Discord - Behaviour tests:** Fixed the suite only proving that hooks ran, not that they change anything: tests/features_behaviour.cjs now plays Discord and checks six features against Discord's own code (keep deleted, hide upsells, hide quests, theme tables, quick delete, Flux reachability)
* **Discord - Removal mode:** Fixed all 45 removal-mode labels (chat buttons, profile cards, guild header, quest bar, you tab) being on 352.17 numbers, so marking something did nothing; they now point at this build's components
* **Discord - Fifix missing from Settings:** Fixed every Fifix hook being deferred forever: React Native's initializer (Metro module 120) had been left out of the hooked-module list, so the flag every other hook waits on never turned on and Settings had no Fifix entry
* **Discord - Blank feature icons:** Fixed menu and feature rows drawing an empty square: icon modules were still addressed by 352.17 numbers. Icons now resolve through a per-build table built from the module map, with the raw id tried first so a future port still shows icons
* **Discord - Crash preview and Export logs:** Fixed both failing with "Couldn't open": the file module was looked up at 1164, which is Discord's rich-text module on 355.10. The real file module is 1149, so storage never came up and every write failed silently
* **Discord - App icon switches:** Fixed the app-icons gate still pointing at 14083, a module that does not exist in 355.10; it now hooks canUsePremiumAppIcons and the icon manager on 10081
* **Discord - Channel info row:** Fixed the hidden-channels info sheet hooking a named export 355.10 does not have, which left the default path unwrapped
* **Discord - Emoji picker crash:** Fixed Hide Nitro and Shop upsells rewriting the object Discord's upsell hook returns, which closed the app the moment the emoji picker opened
* **Discord - Thick left bar:** Fixed the message highlight bar staying at its widest after the feature was switched off, and added an Off width so colours survive without a bar
* **Discord - Auto-mute seeding:** Fixed auto-mute treating servers you were already in as brand new after every restart
* **Discord - Billing crash:** Fixed the VerifyError thrown by com.discord.billing.BillingManagerModule on the first purchase check, which closed the app right after launch on some phones
* **Discord - Update check crash:** Fixed the update-check hook picking a Future-returning billing helper instead of Discord's own bundle-update dispatch
* **Discord - Guard registers:** Fixed the injected early-return using a parameter register that could hold a long or double, which dalvik rejected as a type error
* **Discord - Probe report for a missing settings menu:** Fixed nothing yet: this build writes what the runtime actually found to Android/data/com.discord/files/fifix-probe.txt, so a phone where the Fifix entry does not appear can be diagnosed with one `adb pull` instead of guesswork
* **Discord - Settings had no Fifix entry:** Fixed Discord 355.10 renumbering the four modules that put Fifix into its settings (SettingRendererConfig 15865 -> 17062, createSettingsList 11240 -> 12408, SettingsList 16013 -> 17216, UserProfileBio 11192 -> 15481). Every hook addressed the old numbers, so the patched app worked but added nothing to Settings, and the settings shortcut beside the notification bell opened Discord's own settings. All four are now on the ids 355.10 uses
* **Discord - Copy and expand bios:** Fixed the same renumbering left the profile bio hooks on 11192; they now run again
* **Discord - Wrong APKM:** Fixed a mismatched Discord build reporting a dozen "ABI changed" fingerprint errors instead of one clear message naming the version Fifix expects

### 🔧 Improvements

* **Discord - Self-test on the phone:** About now runs the patch self-test against the modules this build hooked and writes the result to fifix-probe.txt, so a feature that says 0/N can be spotted without guessing which switch is dead
* **Discord - Probe report:** The on-device report records the RN initializer, the settings modules and the module ids the runtime bound, written twice: once early and once a few seconds in, when the self-test rows mean something
* **Discord - Module map in the build:** data/modmap.json records every module id the port resolved and how sure it is, and scripts/relocate_hook_ids.py refuses to move a hook without a file to stand on
* **Discord - Settings chain is a gate:** the build and tests/module_map.cjs fail if the settings modules drift off 17062/12408/17216, which is the failure that made the settings menu disappear
* **Discord - Build identity:** Patched apps carry the commit and build time they were built from, and Copy diagnostics shows it
* **Discord - Package name:** The patched app installs as com.discord by default, so it replaces the Play Store app; the side-by-side com.discord.fifix copy is an option you pick yourself
* **Discord - Launcher name:** Custom branding only touches the icon unless you also change the name, so a plain run keeps "Discord" on the home screen
* **Discord - Build downloads:** Fixed the module map check reading a path that no longer exists after the map moved to data/modmap.json
* **Discord - Build downloads:** Fixed the build failing when a registry refuses urllib's default user agent
* **Discord - Build identity:** Patched apps now carry the commit and build time they were built from, and Copy diagnostics shows it, so a bug report names one build instead of one version
* **Discord - Release script:** scripts/release.sh runs the whole release in order and stops at the first failed check instead of relying on a checklist
* **Discord - Launcher name:** Custom branding now only touches the icon unless you also change the name, so a plain run keeps "Discord" on the home screen
* **Discord - Build check:** Every patched APK and every release bundle now passes a full dalvik verifier sweep before it is published, which would have caught both crashes without a phone
* **Discord - Version lock:** Patching uses Discord 355.10 (355010) and says so up front instead of failing later
