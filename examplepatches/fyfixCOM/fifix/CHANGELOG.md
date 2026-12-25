## [0.1.26](https://github.com/fyfixCOM/fifix/compare/v0.1.25...v0.1.26) (2026-12-24)

### ✨ New Features

* **Discord - Sharp emoji corners (`sharpEmojiCorners`):** Custom and animated (Nitro) emojis are drawn with sharp corners instead of rounded ones: emojis sent as links in chat, and the sheet that opens when you tap an emoji. Emojis sent as links are drawn by Android's own embed view, so that part is native code. Only this phone's rendering changes, never the emoji images. The switch is on the Nitro stickers and emojis page, next to Whole emoji corners for everyone, and works even while sending as links is off ([#23](https://github.com/fyfixCOM/fifix/issues/23))
* **Discord - Send Nitro stickers and emojis as links (`freeNitro`):** Added Whole emoji corners for everyone (off by default), which sends emojis with a transparent edge so Discord's rounding doesn't cut their corners on anyone's phone; these links go through wsrv.nl, a third-party image service ([#23](https://github.com/fyfixCOM/fifix/issues/23))
* **Discord - AI text helper (`aiTextHelper`):** Rewrites text with your own OpenAI-compatible endpoint and key, from its own page, a message's hold menu, or the sparkles button next to the emoji button in the message bar (off by default). A tap on that button rewrites the message you're writing with your own instruction; holding it offers Fix typos, Shorten, Translate and Undo. Text goes only to the endpoint you set. The key stays out of logs and backups, and is only sent over https or to a server in your own network
* **Discord - Detailed message reactors (`whoReacted`):** Added Avatars on reactions (off by default), which shows who reacted right on each reaction in chat: up to 5 pictures, then +N. The pictures are drawn by native code; Discord is asked who reacted one reaction at a time, only for reactions on your screen
* **Discord - Stay in empty calls (`stayInCalls`):** Keeps you in a call you're alone in, where Discord normally drops you after 3 minutes (off by default)
* **Discord - Copy link in the leaving warning (`linkAlertCopy`):** Adds a Copy link button to Discord's question before it opens a link outside the app (off by default)
* **Discord - Voice channel options (`voiceOptions`):** Added switches for 12 more of Discord's own sounds, such as mute, deafen, push to talk, camera, streams, calling and new messages, next to the join and leave ones that were already there
* **Discord - Copy emoji name (`copyEmojiName`):** Added Copy emoji name to the emoji long-press sheet (off by default)
* **Discord - Skip desktop-only Quests (`questsSkipDesktop`):** Leaves out Quests that need a Windows client, which Discord can answer with a sign-out (off by default) ([#25](https://github.com/fyfixCOM/fifix/issues/25))
* **Discord - Fifix Hub:** Added a search field, a Needs attention list for features that Discord made stop, with Try again, and one button that turns off every account-risk feature

### 🐛 Bug Fixes

* **Discord - Complete badges and Complete quests (`badges`, `quests`):** Fixed reports carrying on after Discord refused them, which could end in a sign-out: badges stop at HTTP 401 or 403 until you switch Complete badges off and on, a wait Discord asks for (`Retry-After`) is respected, and Windows activity reports no longer carry this phone's session ID ([#25](https://github.com/fyfixCOM/fifix/issues/25))
* **Discord - Voice note speed & background play (`voicePlayback`):** Fixed two wrong jumps in the injected player code
* **Discord - Crash and troubleshooting reports:** Fixed the report's list of settings printing the AI text helper's API key, and short typed lists such as keywords and muted words. If you shared a report while a key was saved, replace that key
* **Discord - Load full-quality images (`fullImages`):** Fixed the image zoom viewer from a message's hold menu, which could not be closed, and its switch only moving once the page was opened again
* **Discord - Translate outgoing messages (`translateOutgoing`):** Fixed long messages, above all Japanese, Russian or Arabic ones, going out untranslated with "Translation offline", and a mention, link or emoji the translator left out being lost
* **Discord - Remind me later (`remindMe`):** Fixed reminders only loading once a message's hold menu was opened, and reminders that came due while Discord was closed being thrown away. Switching it off also holds reminders until it's on again
* **Discord - Call features (`autoLeaveEmpty`, `voiceSleepTimer`, `callReminder`, `leaveWhenDeafened`, `lateCallNotice`, `aloneAlert`):** Fixed switches and times changed during a call having no effect until the next call
* **Discord - Keep media playing (`backgroundMedia`):** Fixed the notification showing the last recording's picture, never trying a failed picture again, and its seek bar drifting at speeds other than 1x
* **Discord - Send audio as voice messages (`voice`):** Fixed recordings with a damaged sample being refused, and the sixth and later audio files of one message being refused
* **Discord - Live character counter (`charCounter`):** Fixed Nitro Basic accounts being shown a limit of 4000 instead of 2000
* **Discord - Local bookmarks, drafts, favorite channels and Rich Presence (`localBookmarks`, `persistentDrafts`, `favoriteChannels`, `customRPC`):** Fixed the note sheet getting stuck when its bookmark was removed, the draft being written counting as the oldest, DMs in favorites having no name, and Rich Presence being sent again for changes that weren't yours
* **Discord - Detailed message reactors (`whoReacted`):** Fixed the reactor sheet asking Discord's store for people with the wrong arguments
* **Discord - Languages:** Fixed Fifix being called something else in a few Finnish, Hindi, Korean, Russian and Chinese texts, and "Channel" and "Stickers" staying in English in Recent channels, Favorite channels and the emoji browser

### 🔧 Improvements

* **Discord - Testing status:** The Stay in empty calls, Copy link, extra sound and reaction avatar switches were checked on one Android phone; other phones and Android versions still need testing. Sharp emoji corners was seen working on one phone for emojis sent as links; its emoji sheet part still needs a phone check

## [0.1.25](https://github.com/fyfixCOM/fifix/compare/v0.1.24...v0.1.25) (2026-12-21)

### ✨ New Features

* **Discord - Sharp emoji corners (`sharpEmojiCorners`):** Animated (Nitro) and custom emojis in chat are drawn with sharp corners instead of rounded ones, with an animated-only sub-switch; only this phone's rendering changes, never the emoji images ([#23](https://github.com/fyfixCOM/fifix/issues/23))

### 🐛 Bug Fixes

* **Discord - Session keeper (`bootstrap.js`):** Fixed minimizing Discord being able to sign you out: a gateway close that arrives shaped like auth failure (code 4004) while the app is in the background is now held, the token is re-checked with GET `/users/@me` when the app returns, and the logout only runs if Discord really refuses the token. A token that still answers is dropped and the socket reconnects as itself; a real refusal (password change, sign-out everywhere) still signs you out ([#22](https://github.com/fyfixCOM/fifix/issues/22))

### 🔧 Improvements

* **Discord - Server settings viewer (`serverInfo`):** Added Copy settings snapshot (JSON), which copies exactly what the viewer shows — roles, permissions, cached members and the overview — with no tokens or account data
* **Discord - Testing status:** The #22 fix is verified by static traces and mocked-lifecycle regression tests; an Android device test is still wanted. Sharp emoji corners (#23) changes only the chat renderer; other emoji surfaces (reactions, the picker) keep Discord's shape

## [0.1.24](https://github.com/fyfixCOM/fifix/compare/v0.1.23...v0.1.24) (2026-12-07)

### ✨ New Features

* **Discord - Server settings viewer:** Added a local viewer and an experimental native settings mode, thanks to @itserenx for the suggestion and Roles testing; native mode simulates client permissions and write blocking is best-effort, so do not edit, save, or delete settings ([#21](https://github.com/fyfixCOM/fifix/issues/21))
* **Discord - Viewer and media controls:** Added optional image zoom, GIF favorites tags and search, and Hub background choices; Android device testing is still needed
* **Discord - Translation, bookmarks and diagnostics:** Added translation scope controls, bookmark tags and filters, backup preview, health and performance information, and opt-in previous-process diagnostics which may contain private data

### 🐛 Bug Fixes

* **Discord - Diagnostics:** Fixed deletion racing an in-flight previous-process capture and prevented failed captures from reporting stale results
* **Discord - Audit and test setup:** Fixed contract audit cache initialization on clean checkouts and APKM resolution in UI setup

### 🔧 Improvements

* **Discord - Testing status:** Real-device behavior remains unverified for several features; session loss after minimizing ([#22](https://github.com/fyfixCOM/fifix/issues/22)) and animated emoji corners ([#23](https://github.com/fyfixCOM/fifix/issues/23)) remain under investigation and are not fixed
* **Discord - Sensitive media:** Complete cross-view privacy controls are not included; existing settings should not be treated as a full-coverage protection policy

## [0.1.23](https://github.com/fyfixCOM/fifix/compare/v0.1.22...v0.1.23) (2026-12-07)

### 🐛 Bug Fixes

* **Discord - Unlock Nitro themes and Local bookmarks:** Fixed saved theme and bookmark data overwriting their switches, with recovery of data from older settings files; thanks to @itserenx for reporting the Nitro themes issue ([#20](https://github.com/fyfixCOM/fifix/issues/20))
* **Discord - Settings and restart:** Fixed restart racing pending settings writes and prevented failed settings reads or writes from silently overwriting preferences or restarting
* **Discord - Cold boot verification:** Fixed the cold boot test setup when the Hermes VM exists but its launcher is missing

## [0.1.22](https://github.com/fyfixCOM/fifix/compare/v0.1.21...v0.1.22) (2026-12-14)

### 🐛 Bug Fixes

* **Discord - Voice note speed & background play (`voicePlayback`):** Fixed an immediate startup crash (`VerifyError`) in Discord 355.10 caused by `AudioPlayerManager` registering `VoiceSpeed` with an overwritten parameter register instead of `Application.onCreate` context and the singleton player field ([#19](https://github.com/fyfixCOM/fifix/issues/19), [#18](https://github.com/fyfixCOM/fifix/issues/18))
* **Discord - Verification (`verify_methods.py`, `VerifyApk.kt`):** Fixed `verify_methods.py` missing `invoke-*` reference type mismatches and added Android SDK hierarchy assignability checks plus `VoiceSpeed` bytecode guards

## [0.1.21](https://github.com/fyfixCOM/fifix/compare/v0.1.20...v0.1.21) (2026-12-10)

### ✨ New Features

* **Discord - Collapse server categories (`collapseCategories`):** Added *Collapse/Expand all categories* to server and channel hold menus, an accordion mode that collapses other categories in the same server when one opens, and a per-server control page
* **Discord - Quick pinned messages (`quickPins`):** Added a one-tap *Pinned messages* button to channel headers and quick-open actions with pin counts in channel and thread hold menus
* **Discord - Voice note speed & background play (`voicePlayback`):** Added native `VoiceSpeed` playback control (`1.0x`–`2.0x`, isolated to `AudioPlayerManager` so chat videos are unaffected) and background playback preservation when switching apps (`#17027`, `#17028`)
* **Discord - Hide ICYMI tab & feeds (`hideIcymi`):** Disables Discord's ICYMI experiment while preserving React hook order (`#10220`) and clears cached ICYMI unread/hydrated feed lists (`#10205`)
* **Discord - Message request tools (`messageRequests`):** Triage pending DM message requests and filtered spam threads from one screen with single accept/dismiss, batch clear, and an optional spam badge hide switch (`#7030`, `#7031`, `#10987`)
* **Discord - Poll power tools (`pollTools`):** Added *Copy poll results* (with optional vote share percentages) to poll message hold menus and *Create poll* shortcuts in channel menus and settings (`#8861`, `#13539`, `#12633`, `#10895`)
* **Discord - Codec & voice quality control (`codecControl`):** Unlocks Voice Activity everywhere (`#16849`), lets you prefer AV1/HEVC hardware codecs or force H.264 compatibility (`#6147`), and lifts Go Live bitrate ceilings (`#6100`)
* **Discord - Mod View (`modView`):** Added desktop-style member inspection and quick moderation actions (*Timeout*, *Manage roles & member*, *Kick*, *Ban* via Discord's native confirmation sheets) from user profiles (`#15675`), the Moderator Actions card (`#15771`), and server message hold menus (`#12633`), surfacing cached member dates, flags, roles, permissions, voice state, recent session messages, and on-demand invite/join source info (`#8704`, `#8705`) ([#18](https://github.com/fyfixCOM/fifix/issues/18))

### 🐛 Bug Fixes

* **Discord - Build, privacy & screenshare fixes (`build.py`, `HbcPrivacy.kt`, `DiscordPatches.kt`):** Fixed build patch counting by pre-computing exact Kotlin patch counts before stamping `BuildInfo`, expanded `HbcPrivacy` to `100` verified targets (`track`, `shouldCreateSpanForRequest`, `_updateZoomedInExport`), generalized `screenshareForegroundServiceFix` fingerprint matching without `La70/d;` / `Laf/g`, fixed `skipLaunchOtaChecks` callback register selection on `355.10` `$default` wrappers (`p2` instead of bitmask `p3`), synced `MESSAGE_GUTTER_GUARD_SIZE` (`33`) and `tests/native/PrivacyTest.kt` `355.10` ABIs, and stripped legacy `"0.1.2"` version checks and `1164` module guards
* **Discord - UI screenshot harness (`tests/ui/entry.jsx`):** Fixed `fileExists`/`readFile` settings matching (`fifix-settings.json`), `build.json` (`/@build$`) mock loading, and Playwright Chromium headless rendering across all `?scene=` routes (`355.10` IDs synced)

### 🔧 Improvements

* **Discord - Ported `355.10` gates & upsell hooks (`bypassGates`, `hideUpsells`):** Ported `#6849` `ChannelSpoilerAgreeStore.didAgree` into `bypassGates`, ported `#9301` (`isPremiumOfferReminderExperimentEnabled`) & `#15661` (`NitroLimitUpsellBar`) into `hideUpsells`, and expanded suppression across `17` additional Orbs, scheduled-draft, boost/powerup, Shop coachmark, and upload promo hooks
* **Discord - Upgraded Krisp, voice cancel & screenshot redactor (`forceKrisp`, `noVoiceCancel`, `screenshotRedactor`):** Expanded `forceKrisp` across `#13034`, `#13035`, `#2133`, and `#6215` with an OS-fallback bypass switch and instant apply button; added granular sub-options (`noVoiceCancelGuardLock`, `noVoiceCancelAppSwitch`, `noVoiceCancelToast`) to `noVoiceCancel`; and surfaced `screenshotRedactorAvatars` in *Screenshot redactor* settings
* **Discord - Hide system messages (`hideSystemMessages`):** Added 3 `#1088` notice categories — *Prompts & promos*, *Call & voice notices*, and *Chat cosmetic notices* — with instant chat stream refresh
* **Discord - Wi-Fi-only full resolution & original uploads (`fullImages`, `originalQuality`):** Added *Only on Wi-Fi* switches powered by Discord's `NetworkStore` (`#6200`) so chat/viewer/avatar images and original uploads stay compressed on mobile data and go full-quality on Wi-Fi

## [0.1.20](https://github.com/fyfixCOM/fifix/compare/v0.1.19...v0.1.20) (2026-12-09)

### ✨ New Features

* **Discord - Share media as file (`shareMediaAsFile`):** Added a Voice & Media switch so the full-screen media viewer's Share action sends the media file itself instead of only a CDN link ([#15](https://github.com/fyfixCOM/fifix/pull/15))
* **Discord - Send original quality (`originalQuality`):** Added a Sending switch to upload JPEG, PNG, GIF, and WebP photos byte for byte, convert HEIC at quality 0.95, and skip video transcoding under your upload limit while still compressing oversized uploads to fit ([#16](https://github.com/fyfixCOM/fifix/pull/16))

### 🐛 Bug Fixes

* **Discord - Save attachments & Browse server emojis (`saveMediaAssets`):** Fixed downloads ending in "Saved link to clipboard" or failing silently on multi-attachment saves in Discord 355.10 by passing `0` instead of a file name string to `downloadMediaAsset` ([#14](https://github.com/fyfixCOM/fifix/pull/14))

### 🔧 Improvements

* **Discord - Build & verification tooling:** Fixed `port_check.py` `selectModules` parity scanning, updated `hermes_vm.sh` ICU download to Launchpad with SHA verification, fixed Windows classpath handling in `verify_apk.sh`, refreshed `module-map.md`, and fixed `/*__FEATURES__*/{}` in boot and benchmark scripts ([#17](https://github.com/fyfixCOM/fifix/pull/17))

## [0.1.19](https://github.com/fyfixCOM/fifix/compare/v0.1.17...v0.1.19) (2026-12-08)

### ✨ New Features

* **Discord - Disable media mosaic grid (`noMosaic`):** Added separate switches to stack multi-photo attachments and multi-image link previews at full width instead of cropping them into a collage
* **Discord - Ghost read (`silentRead`):** Blocks automatic read receipts across servers or DMs, with a manual "Mark as read (bypass ghost)" action in channel hold menus and an option to mark read when you send
* **Discord - Local channel notes (`channelNotes`):** Save private offline notes per channel, thread, or DM from the channel hold menu or settings
* **Discord - Local reading anchor (`readingAnchor`):** Pin one offline resume-reading message per channel so you can jump back to your spot later
* **Discord - Disable chat swipe gestures (`swipeGuards`):** Independent switches to stop accidental swipe-to-reply and swipe-for-member-list gestures without affecting Android back navigation
* **Discord - Hide message reactions (`hideReactions`):** Hide all reactions or only Nitro Super Reactions locally in chat, with an option to keep reactions visible in DMs
* **Discord - Unread & mentions inbox (`unreadDigest`):** Searchable list of unread channels, mentions, and DMs with filters, optional muted-channel view, one-tap jump, and mark-read
* **Discord - Suspicious link shield (`linkSafety`):** Checks links locally before opening them and tags suspicious URLs (punycode, direct IPs, `@` redirects, lookalikes, `http://`, or your blocklist) in chat

### 🐛 Bug Fixes

* **Discord - Reveal masked links & Free Nitro:** Fixed `revealMaskedLinks` appending `(↗ cdn.discordapp.com)` after masked Nitro emojis/stickers or when Discord hides a standalone embedded link, and renamed *Short links* to *Mask links with name* ([#13](https://github.com/fyfixCOM/fifix/issues/13))
* **Discord - Word mute & Stealth mode:** Fixed `wordMute` ignoring custom line limits when character limits were set, kept collapsed rows from holding onto stickers or losing their reveal action, and made *Enable Stealth Mode* switch typing hide scope back to all chats
* **Discord - Channel jumps & startup guards:** Fixed Channel Notes and Reading Anchors jumping reliably to the target channel, fixed legacy custom RPC timer migration, and guarded duplicate file init and fetch timeout rejections

### 🔧 Improvements

* **Discord - Combined 0.1.18 + 0.1.19:** Skipped publishing a separate `0.1.18` release and rolled all `0.1.18` changes straight into `0.1.19`
* **Discord - Cosmetics, typing & animations:** Added Display name styles and flat Enhanced role colors switches to `hideCosmetics`, server/DM scope and allowlists to `noTyping`, height presets and auto-expand to `expandBar`, and sticker, GIF thumbnail, and profile effect toggles to `reduceAnimations`
* **Discord - Backup, upsells & translations:** Added clipboard JSON import/export across nicknames, channel notes, and reading anchors, included notes and anchors in full backups, expanded `hideUpsells`, exposed the custom typing preview switch, and updated all 29 locales (`195` → `203` patches)

## [0.1.17](https://github.com/fyfixCOM/fifix/compare/v0.1.16...v0.1.17) (2026-12-08)

### 🐛 Bug Fixes

* **Discord - Typing avatars (`typingAvatars`):** Fixed boolean coercion on `typingAvatarsMax` that left all `1`–`6` number switches off after enabling "Show every avatar that fits", healed legacy saved booleans (`true` → `3`, `false` → `0`), enforced `0` as unlimited (`Infinity`), disabled option switches when the patch is off, and subscribed `TypingAvatars` via `useSettings`
* **Discord - Custom typing indicator (`typingIndicatorUnlock`):** Fixed invisible row descriptions in `TypingIndicatorUnlockSettings` (`description` → `subLabel`), yielded `reduceTypingAnim` when unlocked, and expanded Discord `355.10` perk and scoped Tier-2 gates (`#1401`, `#10082`, `#1394`, `#14579`, `#14581`, `#14596`, `#17982`, `#2110`, `#2174`, `#10081`) across editor screens and picker sheets (`#14584`, `#17136`, `#17981`, `#17985`–`#17988`, `#18033`) for the signed-in viewer without leaking Nitro globally
* **Discord - Nitro single-feature selection & runtime safety:** Fixed missing `UserStore` (`#1388`) and `Perk` proto (`#1401`) entries in `selectModules` for standalone Nitro unlock features, guarded id-less objects in `viewerTarget()`, checked `fileExists()` before `readFile()` in `persistentDraftsLoad()`, and suppressed unhandled `AbortError` rejections on losing `Promise.race` fetch timeouts (`fetchWithTimeout`, `translateOutgoingFetch`, `customThemes`, `iconPacks`)

### 🔧 Improvements

* **Discord - Scrollable expanded message bar (`expandBar`):** Added vertical scrolling for overflowing drafts in the expanded message bar by measuring wrapper height via `onLayout` (with shrink-wrap guard and worklet/window fallback), clamping `DCDChatInput` height and native `maxHeight` to the visible cap instead of `4000`, keeping short drafts top-aligned, enabling `scrollEnabled` and `nestedScrollEnabled`, and resetting measured height on close or channel switch ([#12](https://github.com/fyfixCOM/fifix/issues/12))
* **Discord - Typing avatars pluralization:** Added proper singular and CLDR plural forms (`{n} avatar` / `{n} avatars`) across all 29 locales (`3,067` keys each, 0 missing or unused) so `1 avatar` displays grammatically alongside `2`–`6` avatars

## [0.1.16](https://github.com/fyfixCOM/fifix/compare/v0.1.15...v0.1.16) (2026-12-08)

### ✨ New Features

* **Discord - Local user nicknames (`localNicknames`):** Added an offline nickname manager (up to 200 entries) supporting replace, before, and after display formats across chat authors and replies, quick editing from the message long-press sheet, and full standalone module selection
* **Discord - Auto-close server folders (`betterFolders`):** Added a single-open folder accordion with optional startup collapse, collapse-all action, mid-dispatch Flux deferral, iterable store guard, and automatic `LOGOUT` reset across account switches
* **Discord - Mute keywords & long messages (`wordMute`):** Added client-side word, ReDoS-guarded regex, and message length/line filtering (up to 80 rules) with native AST row collapse (`#9159`), real Android `ChannelMessages` `forEach` hide filtering (`#14561`), own-message and DM exclusions, and long-press reveal without mutating stored messages
* **Discord - Local last seen tracker (`lastSeen`):** Added a passive local Flux activity observer with zero API requests covering messages, typing, voice updates, `PRESENCE_UPDATE`, and batched `PRESENCE_UPDATES` (skipping offline and invisible), 15-second deduplication, searchable history, and a 500-entry LRU file cache in `fifix-lastseen.json`

### 🐛 Bug Fixes

* **Discord - Local file persistence (`RTNFileManager`):** Fixed invalid 3-argument `files.readFile("documents", ...)` calls in `remindLoad()` (and `lastSeenLoad()`) to use the 2-argument `files.readFile(DocumentsDirPath + "/" + file, "utf8")` contract with `fileExists()`, and fixed `probeWrite()` to use the 4-argument `files.writeFile("documents", ...)` signature
* **Discord - Hide message on real `ChannelMessages`:** Fixed `hideMessage` stream filtering in `#14561` to drop hidden rows on non-array `ChannelMessages` objects via `wrapped.forEach` and refresh open chats via `refreshOpenChats()`
* **Discord - Quest icons, URI decoding & network safety:** Fixed three stale ternary icon IDs in Quest notifications (`14885`/`12557`/`10562`), guarded malformed `%` URI decoding via `safeDecodeUri()` with local file cleanup, added `fetchWithTimeout()` (`10s`/`15s`/`20s`), and caught unhandled promise rejections in `FriendInvitesSettings` and `exportDebugLogs`

### 🔧 Improvements

* **Discord - Keep deleted messages (`noDelete`):** Added configurable age-based auto-pruning (`0`/`7`/`30`/`90` days) with numeric/ISO/Moment timestamp parsing, `BigInt`-safe JSON clipboard export, and a deferred View edit history sheet action
* **Discord - Fix link embeds (`fixEmbeds`):** Added optional spoiler link exclusion supporting escaped `\|` pipes, validated custom proxy host mappings, realm-safe regex checks, and automatic draft input sync on backup restore or reset
* **Discord - Local bookmarks & Check before sending:** Added Copy message link and Export bookmarks JSON actions to `localBookmarks`, and custom ReDoS-safe sensitive-pattern rules (`sendGuardRailCustom`) to `sendGuardRail`
* **Discord - Translations & icon mapping:** Added 140 new UI strings (including 8 plural keys) translated across all 29 locales (`3,066` keys each, 0 missing or unused) and expanded `scripts/build.py` and `scripts/verify_runtime_ids.py` to scan multiline and ternary icon module references (`191` → `195` patches)

## [0.1.15](https://github.com/fyfixCOM/fifix/compare/v0.1.14...v0.1.15) (2026-12-07)

### 🐛 Bug Fixes

* **Discord - Expand message bar crash (`valueUnpacker`):** Fixed `com.facebook.jni.CppException: TypeError: Cannot read property 'bind' of undefined` on touch events when Expand message bar is enabled by wrapping `fifixExpandMax` and `fifixExpandTiming` `__initData.code` strings in parentheses so Reanimated's `valueUnpacker` evaluates them as function expressions instead of declarations returning `undefined`, added null guards for keyboard/window/inset reads, and narrowed `timing.__closure.Easing` to `{ linear }` ([#11](https://github.com/fyfixCOM/fifix/issues/11))
* **Discord - Android 15+ background keep-alive clock jumps:** Fixed `bgKeepAlive` `4h/24h` `dataSync` safety budget miscounting elapsed duration across wall-clock jumps by measuring live session and in-session window elapsed time via monotonic `performance.now()` while preserving UTC `Date.now()` persistence in `fifix-bg-budget.json` across reboots, and re-anchoring without clearing `usedMs` on backward jumps when monotonic time is unavailable
* **Discord - Flux/Store listener isolation & Quest logging:** Fixed two remaining direct Flux registrations (`debugLog` interceptor and `screenshare` listener) bypassing `fifixFlux()`, wrapped five React `Store.addChangeListener` hooks with a shared `safeStoreListen()` guard, logged response error codes when Quest auto-enroll hits HTTP `403`, and added `Retry-After` header support in `questRetryAfter()`
* **Discord - Translation build validation:** Fixed `scripts/build.py` `check_languages()` not catching empty strings, leaked ` || ` separators, missing CLDR plural categories, or untranslated plural keys before release, and added per-locale English-identical count reporting

## [0.1.14](https://github.com/fyfixCOM/fifix/compare/v0.1.13...v0.1.14) (2026-12-07)

### 🐛 Bug Fixes

* **Discord - Keep deleted messages dismiss:** Fixed dismissed deleted messages staying visible in chat by clearing them permanently in `noDeleteDismiss()`, dispatching removal redraws to open chats, and preventing `rememberDeleted()` from re-capturing dismissed messages ([#9](https://github.com/fyfixCOM/fifix/issues/9))
* **Discord - Startup hooks & 355.10 compatibility:** Fixed 162 `sync inspectedExport` warnings during module activation, updated four mismatched Discord 355.10 hooks (`getUserAvatarSource`, `createParserState`, `typingIndicatorUnlock` `canSet`, and `React.memo` `AvatarSizes` `default` for hiding mobile icons), wired the unused `typingIndicatorUnlockPreview` option, and added a cached fallback for Expand message bar ([#10](https://github.com/fyfixCOM/fifix/issues/10))
* **Discord - Check before sending & Search the web:** Fixed surrogate-pair slicing in `messagePlainText()` that threw `URIError` when an emoji crossed character 200 in Search the web, eliminated false-positive card/phone matches on mentions, custom emojis, message links, dates, and IPs, added detection for 26-character Discord tokens plus `sk-proj-` and `sk-ant-` keys, and restored composer drafts on "Don't send" ([#10](https://github.com/fyfixCOM/fifix/issues/10))
* **Discord - Links, translation, macros & text rules:** Fixed Suppress link embeds and Message links list mangling URLs ending in `)`, `||spoilers||`, and `**bold**` (and lifted the 8-link Copy all cap), fixed `/tr` consuming normal words (`hi`, `no`, `it`), masked `<t:...:R>` timestamps with a network timeout in Translate outgoing, tightened Mention guard delimiters, limited repeated-character shortening to letters (sparing star ratings and codes), fixed `/shrug` escaping, resolved `/flip` vs coin flip, supported single-line and one-word fenced code blocks, aligned `/ts` and `/at` roll-forward past the given clock time, skipped bot commands in Auto capitalize, added `:-p` and `xD` emoticons, and serialized Slowmode queue sends ([#10](https://github.com/fyfixCOM/fifix/issues/10))
* **Discord - Sheets, media, voice, drafts & presence:** Fixed Save attachments multi-file downloads, expanded Quote & forward with server channels, search, guard-cancel checks, and link deduplication, prevented Message link preview from displaying a wrong message when the target was deleted, scoped Keep screen awake video-only away from audio-only voice calls, refreshed Custom RPC countdowns and `{time}`, added unhide controls and toast undo for Hide message, added search and removed 25/10 caps in Browse server emojis, pre-filled current Voice channel status with real error messages, enforced word boundaries and muted/blocked skips in Keyword alerts, cleared Persistent drafts on logout, prevented Auto-mute new servers from muting servers returning after outages, filtered `RTC_CONNECTION_STATE` by context, deduplicated Typing avatars, and closed `ChannelLongPress-<id>` sheets cleanly ([#10](https://github.com/fyfixCOM/fifix/issues/10))
* **Discord - Translations across all 29 languages:** Fixed untranslated English strings across all 29 locale packs by restoring 2,906 reviewed overrides, translating 842 remaining UI strings per language with full CLDR plural forms, filling 12 pre-existing empty strings (8 Italian, 4 Traditional Chinese) and 66 missing CLDR time plural entries across 11 languages, and dropping 5 unused legacy keys (`28,268` → `1,027` identical-to-English entries, `-96.4%`) ([#10](https://github.com/fyfixCOM/fifix/issues/10))

## [0.1.13](https://github.com/fyfixCOM/fifix/compare/v0.1.12...v0.1.13) (2026-12-07)

### 🐛 Bug Fixes

* **Discord - Servers, role colors & reconnect loop:** Fixed synchronous circular module initialization in `case 572` (`autoMuteNewGuildsInit` calling `inspectedExport(5177)` while `AuthenticationStore` `#502` was still mid-factory), which left `GuildStore` holding `AuthenticationStore = undefined` and threw `Cannot read property 'getId' of undefined` on every `GUILD_MEMBER_ADD` — stopping repeated `CLEAR_CACHES` + `RESET_SOCKET` loops, missing username role colors, empty server panels, and *"Oops, something went wrong"* connection popups ([#8](https://github.com/fyfixCOM/fifix/issues/8))
* **Discord - Early module activation & lazy re-hooking:** Fixed synchronous cross-store `require()` calls during `activateModule()` by tracking `activatingDepth` and deferring lookups in `keepScreenAwake` (also skipping `#12897`/`#5209` while disabled), `userNotif` (`#5248`/`#6058`), `customThemes`/`iconPacks` (`#1192`/`#5323` during `#577`/`#578`/`#579`), `backgroundSync` (`#8857`), `rearmDispatcher` (`#6362`), `later()` without timers, and the 120-module self-test probe, and tightened `rehookNow()` to skip missing or uninitialized Metro module entries ([#8](https://github.com/fyfixCOM/fifix/issues/8))
* **Discord - Owner and mod tags (`staffTag`):** Fixed `staffTagKind()` caching `null` for 30 seconds before `GuildStore`, `GuildMemberStore`, or `GuildRoleStore` hydrated, preventing temporary missing `Owner`/`Admin`/`Manager`/`Mod` tags on startup ([#8](https://github.com/fyfixCOM/fifix/issues/8))

## [0.1.12](https://github.com/fyfixCOM/fifix/compare/v0.1.11...v0.1.12) (2026-12-07)

### 🐛 Bug Fixes

* **Discord - Flux cache-reset & missing server list:** Fixed uncaught throws escaping Fifix Flux subscribers, interceptors, `dispatchEvent`, `debugLog` interceptor, `experimentsEnable`, `rememberDeleted`, `onStreamLive`, and `Store.addChangeListener` callbacks (`platformChanged`, `currentId`/`reviewUserChanged`, `questsChanged`, `badgeStore`, `TranslateBar`, `localeStore`), which previously rejected `Dispatcher._dispatch()` and wiped `GuildStore` via `CLEAR_CACHES` + `RESET_SOCKET` ([#5](https://github.com/fyfixCOM/fifix/issues/5), [#7](https://github.com/fyfixCOM/fifix/issues/7))
* **Discord - Quest & Badge Completer safety:** Fixed unsafe default Quest modes and auth-failure retry loops by enabling only native Video Quests by default (desktop-spoofed Play and Activity quests are now opt-in off to avoid server-side `4004` logouts on Android OkHttp), pausing immediately without closing heartbeats or retries on HTTP `401` / Discord error codes `40001`, `40002`, and `50014`, adding a 6-hour `403` desktop/enroll cooldown with auto-resume when turning off Play/Activity, and adding a matching `401` stop in Badge Completer ([#6](https://github.com/fyfixCOM/fifix/issues/6))
* **Discord - 355.10 DEX/R8 & native extensions:** Fixed stale Discord 355.10 R8 reflection references in `BackgroundMedia`, `Diagnostics`, `SystemEmoji`, `SystemColors`, and the `pastelReplyText` reply color hook, plus stale icon remappings in `data/modmap.json` and `icon_map_json()`
* **Discord - Settings defaults & Backup/restore:** Fixed 115 drifted keys in `defaultSettings()` (114 boolean sub-options and `typingAvatarsMax` `0` vs `3`) that broke fresh-install backup counts and Reset to defaults by deriving defaults directly from `settings`, removed unused `saveAttachmentsAsk`, fixed built-in active themes and `pinnedFeatures` being dropped on backup/restore, and wrapped `sanitizeCustomIconPack()` in `try/catch`
* **Discord - Late Flux hook re-arming:** Fixed `rearmFeatureInits()` omitting 16 Flux `Init`/`Attach` feature initializers present in `case 572`
* **Discord - URL decoding, archive & network logging:** Fixed unguarded `decodeURIComponent()` calls (6 sites) throwing `URIError` on literal `%` characters in theme/icon pack URLs or filenames via `safeDecodeUri()`, fixed initial `status.archive` (`"off"`), fixed `rawDeleted()` throwing on `BigInt` or circular fields, added null guards on `exports.default` (`14603`/`6259`), fast-pathed the `debugLog` `fetch` hook when disabled, and fixed duplicate `XMLHttpRequest` listeners on reused instances
* **Discord - Android 15+ background keep-alive:** Fixed `dataSync` foreground service keep-alive risking Android 15+ 6h/24h quota exhaustion by capping usage at 4h/24h and persisting the rolling window in `fifix-bg-budget.json` across app restarts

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
