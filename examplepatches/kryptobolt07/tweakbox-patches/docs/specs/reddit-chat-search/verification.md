# Reddit — Chat Search verification

- **Parent:** [Chat Search](README.md)
- **Updated:** `2026-12-23`
- **Verified:** `2026.50.0`
- **Summary:** Acceptance expectations (X1–X14), standing checks (S1–S8), offline fixtures, and run-ID verification log.

## Expectations

| ID | Must be true | Level | Evidence | Result |
|---|---|---|---|---|
| X1 | Stable pin and opt-in default | L1–L2 | Compatibility, enabled and default results | Pass |
| X2 | Header opens the screen in all themes and preserves the draft | L3 | Full screen opened in a signed-in direct chat | Themes and populated draft pending |
| X3 | Correct highlights, rows, grouping, edits, redactions and session boundaries | L3 | Mixed-case match, no match, clear and retype on emulator | Partial, boundary cases pending |
| X4 | Jump, flash, step, reopen with previous query | L3 | Selection, count and reopen on emulator | Partial, offscreen jump and stepping pending |
| X5 | Members tab in groups, profile opens | L3 | Bridges validated | Group device check pending |
| X6 | Search words never leave the device. Offline search works on saved and cached messages. | L3 + review | Local query worker | Pass for loaded text on emulator |
| X7 | Applying defaults leaves chat intact | L2–L3 | DEX comparison (`11/11` identical) and stock header | Pass on emulator |
| X8 | All chats lists every known room once, labels its status and reads messages only with access | L3 | `ChatRoomsTest` 11 fixtures, counts reconcile 1,895 | Offline pass; device pass pending |
| X9 | Filters combine with text and cross-room navigation opens the right message | L3 | Query tests and bridge validation | Offline pass; device pass pending |
| X10 | Global starts on Chats home, with a working return path and no room dependency | L3 | V1 & V2 home hooks validated uniquely; zero-flash overlay handoff & exact Back scroll restore wired | Ready for device pass |
| X11 | Exactly one avatar or fallback, separate from buttons on recycled rows | L3 | Single-slot `ChatAvatarView` (native peeking proportions & circular icon) with Glide clear | Ready for device pass |
| X12 | Horizontal tabs reveal selection and preserve content and scroll on type, filter and clear | L3 | Scrollable tab strip, Media/Pins/Links/Members/Chats/Messages, user-selected tab retention | Ready for device pass |
| X13 | Anchored menu supports one-step selection, cancel, removal and fixed room scope | Unit + L3 | 65/65 offline SQLite & query checks passed (OR, duplicate IDs, dates, warnings) | Offline pass; device pass pending |
| X14 | No repeated home scans or UI-thread indexing | Fixture + L3 | 20.5k warm p95 `1.42–2.44 ms`, 100k warm p95 `4.16 ms`; earlier lazy launcher | Offline pass; device pass pending |

## Standing checks

| ID | Check | Evidence | Result |
|---|---|---|---|
| S1 | Unique fingerprint matches | Enabled run with `--validate` | Pass on universal APKM |
| S2 | Stable anchors and types | Kotlin and generated references reviewed | Pass |
| S3 | Disabled has no UI or work | Zero applied patches, identical DEX, stock header | Pass on emulator |
| S4 | Fail on missing matches | `match()` review and repo checks | Pass |
| S5 | Extension API 26 floor | `./gradlew buildAndroid check`, Android lint | Pass |
| S6 | Exception handling and private logs | Hook review and filtered logcat | Pass on tested prototype paths |
| S7 | Other patches for Reddit in this bundle | First Reddit patch | n/a |
| S8 | English resources and patch naming | Resource and metadata review | Pass |

## Verification record

- 2026-12-22 · I39, I40 · API 35. 2026.50.0 `20261222-211834-DrBQRM` and `20261222-212257-kTmJWe`: size, colour and spacing match Reddit's search Media tab for "food", light and dark, in all three positions. Tapping the picture opened its message. The arrow, a long group name and a group sender's line were judged in a throwaway build that repeated the account's one picture. Both 2026.49.0 builds patch, pass `verify-classes.sh` and hold the same fonts and icon, but were not looked at on a device. A real sent picture and a sent GIF wait for the phone.
- 2026-12-22 · I38, I39 · API 35. 2026.50.0 `20261222-142010-mrMPIZ`: the one picture showed the text sent before it in all three positions, light and dark. Nothing, Message and Name each showed only their part. Searching a word of it listed the picture in Media and only the text in Messages. The badge was judged on 2026.49.0 in a throwaway build that marked copies of that picture as sent. A real sent picture, a sent GIF and a full gallery wait for the phone.

- 2026-12-21 · I10, I22, I24, I34, I35, settings search · API 35, 2026.50.0 `20261221-013730-pM3Nq4`; 2026.49.0 (2649001) validated without installing. Media showed a day divider with the sender above the picture and no per-picture date. In the native Chats list, a chat marked unread here showed the bold name and preview, Reddit's dot and the edge bar with Bar and dot chosen. An earlier build put the bold hook in the peek branch because the bar hook shifted indices. Hooks are now inserted later point first. Typing "privacy" and "media" found rows by section and page. A mixed gallery (tall, wide, many pictures), the sticky media day heading, the None and Dot marks, and bold off remain unchecked: the emulator account has one picture.

- 2026-12-21 · I24, I34–I36 · API 35, 2026.50.0 `20261221-002455-QTD3YJ`. Compared the same peeking avatar on Chats home, All and Messages. Visible artwork height was within about 1 px of native. Media showed a 63 × 76 px slot at half size. Checked sender above, below and hidden, with date retained. Confirmed the Data saver selection and restored Standard. Size mapping and placeholder suppression have fixtures. Actual server image quality and a mixed gallery on arm64 remain unchecked.

- 2026-12-23 · Code audit. Restoring saved history reads in pages, republishing shares unchanged messages, a new room list waits for the running search, closing search before its views exist no longer fails, the loading bar stops while hidden, screen readers hear selected filter choices, and the end of a filter pill removes it (28 by 30 dp, still under 48 dp). Chat search with Media, Messages and Chats opened on API 35 `20261223-194550-dOB6Sc`. Speed and memory were not measured.
- 2026-12-20 · Read receipts dead end + Media grid/shimmer polish (`20261220-230101-8tQbR5` on API 35 x86_64 `2026.50.0`; `2026.49.0` fingerprints `20261220-230110-heqbcz`, live `2026.49.0` runtime unverified). Live two-account read test and read-only audit of `1,143` rooms / `2,202` `read_receipt` rows on phone (`6b1bd080`) found `0` peer `m.read` receipts (`601` own reads of peer messages, `1,323` own sent messages, `278` unjoined rows), and native SDK inspection confirmed `SplitLazyRoomSyncEphemeralJsonAdapter` → `JoinedRoomHandler` stores every incoming `m.read` userId raw with `RoomFilter.ephemeral = null`. Removed all read-receipt features (`ChatReceipts*`, `ChatReaderRow`, `ChatReceiptSheetRow`, `SendReadMarkersFingerprint`, `IncomingReadFingerprint`) while preserving **Mark messages unread** (`I22`, `I26`) and **Privacy → Don’t send typing indicator** (`I33`). Updated Media grid to `12 dp` gutters + `8 dp` top padding, full-width spanning for ultra-wide images (`≥ 2.2:1`) with `FIT_CENTER` for extreme horizontal strips, ±15% capped column leveling, uncropped Glide loads (`FIT_CENTER` during `into()`), EXIF/decoded-dimension relayout, `CENTER_INSIDE` for genuinely tiny bitmaps, and a synchronized left-to-right `ShimmerView` sweep. Verified **Extra features → Chats** (no Read receipts rows; **Chat speed**, **Chat search**, **Privacy → Don’t send typing indicator**, **Saved chat history** intact) and **Chat Search → Media** tile geometry (`21 px` = `8 dp` top pad, `42 px` = `16 dp` side pad, `32 px` = `12 dp` gutter) on emulator with zero logcat errors; multi-aspect & ultra-wide real-gallery rendering and live typing-suppression peer test remain for phone check.

- 2026-12-20 · I23, I28–I33 · API 35, Reddit 2026.50.0 (`20261220-215734-3pmXRc`, plus `20261220-215204-uybp0c` and `20261220-214400-VO9VdT`; `2026.49.0` fingerprints `20261220-215749-bVCK2U`, live `2026.49.0` runtime unverified). Historical pre-removal verification record (read-receipt rows superseded by the dead-end removal above; **Privacy → Don’t send typing indicator** `I33` retained):
  - **I30–I31 (Read receipts settings UI & sections):** Extra features › Chats is organized under **Chat search**, **Read receipts**, **Privacy**, and **Saved chat history** headings. Turning **Read receipts** ON immediately revealed **Indicator style** (default `Eye icon`), **Show seen time** (default off), and **Save read times** (default off). Tapping **Indicator style** opened `ChoiceSheet` cleanly above the settings page with `Eye icon`, `Tick mark`, and `Seen text` descriptions and bottom nav-bar padding; selecting `Tick mark` updated the row immediately. Toggling **Save read times** ON revealed the `Saved read times` card (`None saved`, disabled `Clear saved read times`); `Clear saved read times` opened a native confirmation `AlertDialog` and removed the DB file cleanly. Turning **Read receipts** OFF collapsed all sub-options cleanly.
  - **I29 (Native-aligned long-press sheet row):** With **Read receipts** ON, long-pressing an unseen latest outgoing message showed a pixel-aligned native row (`x = 137`, `48 dp` height, `20 dp` icon, `15 sp` `Body` text, no divider) reading `Not seen yet` below `Delete message`; long-pressing an older outgoing message behind a peer reply showed `Read time unavailable`; long-pressing an incoming message added nothing. Turning **Read receipts** OFF removed the row on the same outgoing message (negative control). Zero logcat errors.
  - **I32–I33 (Chat Privacy):** **Privacy** section under Extra features › Chats shows **Don’t send read receipts** and **Don’t send typing indicator**, both OFF by default. `SendReadMarkersFingerprint` (`DefaultSetReadMarkersTask$execute$5`) and `SendTypingFingerprint` (`DefaultSendTypingTask$execute$2`) validated uniquely on both `2026.50.0` and `2026.49.0`, and `ChatPrivacyTest` covers marker filtering (`m.read` stripped while keeping `m.fully_read`/`m.read.private`) and receipt-type blocking. Live peer observation of suppressed read receipts and typing indicators remains **not verified on emulator** (requires a second peer account on live phone).
  - **I23, I28, I30 (Offline unit & SQLite coverage):** `ChatReceiptsTest`, `ChatReceiptStoreTest`, and `ChatPrivacyTest` (281 Reddit unit tests total) verified Eye/Tick/Seen-text defaults, latest-message-only indicator gating, contiguous burst read-time attribution, zero redundant writes when already saved, SQLite persistence & monotonic watermarks, and calendar time formatting. Live peer receipt rendering on screen (Eye/Tick/Seen text + time) remains **not verified on emulator** (no peer read receipt present in the emulator account's sample chats; check on live phone).

- 2026-12-20 · I22–I27 · API 35, Reddit 2026.50.0 (`20261220-212241-hb8798`; `2026.49.0` fingerprints `20261220-212312-TbIsPa`, live `2026.49.0` runtime unverified). Verified on emulator:
  - **I22–I23 (opt-in toggles):** **Mark chats unread** (`chat_mark_unread`) and **Read receipts** (`chat_read_receipts`) now live as separate switches in Extra features › Chats, both off by default and independent of **Search chat messages**. With both off, Chats home kept Reddit’s native layout and chat messages showed no Seen footer. With **Mark chats unread** enabled, long-pressing a message showed `Mark unread from here`, Chats home showed the narrow leading orange stripe aligned with read rows, and reopening displayed Reddit’s native `NEW` divider above the marked message while preserving message grouping and clearing the local mark. Live peer read receipts remain unverified (no peer receipt in emulator sample; unit-tested in `ChatReceiptsTest`).
  - **I24 & I27 (Media grid & centred jump):** Global Search Media rendered a captionless rounded image-only tile with accessible content description and no surrounding blank bands. Tapping it opened the conversation with the matched media message centred in the viewport (context visible above and below); Back returned cleanly to the Media tab. Mixed-aspect multi-row galleries on arm64 remain pending.
  - **I25–I26 (Unread filter & leading stripe):** Selecting **Chat type or status → Unread** kept the active tab; 0 unread rooms showed `Chats (0)`, `Messages (0)` and `No media found`; with 1 locally marked unread room, `All`, `Chats (1)` (with leading stripe) and `Messages (4)` scoped consistently to that room.

2026-12-20 · I24, API 35, Reddit 2026.50.0. The signed-in chat index had no media. Temporary synthetic rows exercised the production adapter with 24 samples. At 1080 px the two 482 px columns had a 32 px gutter, heights from 271 to 633 px and one or two caption lines. Scrolling reused the grid. Real image delivery and visual comparison on arm64 remain open. The normal build was restored.

- 2026-12-20 · I22 final · 2026.50.0 `20261220-153217-WflamR` streamed on API 35. Long-pressed the second of two grouped messages, marked unread, checked the Chats dot and reopened. The hierarchy showed the native NEW divider between the messages. Three time labels before and after, none on the second message. No crash. Both patches also validated on 2026.49.0 `20261220-153255-FvgYgB` without installing that build.

- 2026-12-20 · API 35 x86_64 · 2026.50.0 · `20261220-152010-TvB7m5` and `20261220-152358-kprVuj`. I22 passed in direct chat. Long press showed the native action between Reply and Copy. Back showed a dot on the right room. Reopening cleared the dot and the second build displayed the marker on a grouped message. This first approach added a redundant author and timestamp, superseded by the native divider. No sent messages or account changes.
- I23. Passive aggregate check found only sender positions and the account’s own receipts. The SDK also writes a row for the author when paging. Require a different reader on an outgoing event with a later timestamp. Never infer Seen from pagination, typing or self sync. Fixtures cover direct and grouped readers, duplicates and thread roots. No live peer receipt observed.

- [2026.50.0 port](../../journal/2026-12-18-reddit-2026-50-port.md) · 2026-12-18. All seven patches validated together. Global search showed Chats and Messages. Back dismissed the keyboard then returned to Chats. All 11 default DEX hashes matched stock.

- **2026-12-09** — The dropdown prototype ran on the signed-in Android 15 x86_64 emulator. See the [journal](../../journal/2026-12-09-reddit-chat-search-screen-and-details.md).
- **2026-12-12** — `./gradlew buildAndroid check` passed. Morphe Desktop 2.6.3 validated both builds from the universal `2026.49.0` APKM. Reproduce with:

```bash
scripts/patch-apk.sh --quiet analysis/com.reddit.frontpage/2026.50.0/original.apkm -- --striplibs=x86_64 -e "Search chat messages"
scripts/patch-apk.sh --quiet --no-build analysis/com.reddit.frontpage/2026.50.0/original.apkm -- --striplibs=x86_64
```

| Run ID | Selection | Result |
|---|---|---|
| `20261212-203356-0sgaIx` | Default | Stock header on signed-in emulator, all 11 DEX hashes matched base |
| `20261212-203412-ePyYc4` | Enabled | Reproduced invisible result list after clear and retype |
| `20261212-203911-2nyOCJ` | Enabled after fix | Requested patch applied, zero failures; passed online/offline regression |
| `20261212-204111-xRjEk4` | Final default | Zero applied, zero failures; all 11 DEX hashes matched base |
| `20261213-134329-fEEU12` | Full screen | Passed direct chat sequence on x86_64; avatars missing in manual review |
| `20261213-135800-v27jRI` | Prototype filters | Passed Gradle check, patch validation, and 16 synthetic query checks |
| `20261213-154911-s0vklH` | R01–R06 + C01 enabled | All fingerprints unique (`--validate`), `Search chat messages` applied, zero errors |
| `20261213-154941-Sw3qZh` | R01–R06 + C01 default | Zero applied patches; `11/11` DEX SHA-256 hashes identical to `base.apk` |
| `20261213-162318-DfxZks` | Reddit-native polish + calendar | Reddit orange accent (`rdt_ds_color_upvote`), `users` table avatar resolution, always-visible `Messages` tab, uniform tab sizing, compact leading-icon filter menu, unified On/Before/After/Between Reddit calendar, inline non-redundant room tag, match-bar reopen fix |
| `20261213-164305-jw6Vlj` | MatrixUsersDB avatars + inline filters + bottom-sheet calendar | Reads real Snoovatar/profile icons from `MatrixUsersDB.RedditUserEntity`, fixes media thumbnail Glide loads, Screenshot 1 filter menu (collapsing cleanly), Screenshot 2 inline main-bar `from:`/`in:`/`has:` pickers, bottom-sheet calendar with month/year jump & activity dots, removes Global `Recent` tab, activity-filtered `Chats` tab |
| `20261213-170136-P5rQ4f` | Chat Snoovatars, media skeletons, standalone `ChatDatePicker`, dividers & empty state | Full-body Snoovatar rendering (`FIT_CENTER`, unclipped) + `matrix-users-db` read-only fallback + `room_summary_heroes`, DM partner avatar + muted `You: ` prefix, aspect-ratio-fitted inline media thumbnails (`fitMediaSize`) + rounded skeletons, standalone `ChatDatePicker` with 3×4 month & 4×3 year grids, centered hairline date dividers, and clean centered icon+title+hint empty state |
| `20261213-171125-aKwItC` | Native peeking Snoovatars (`ChatAvatarView`), slider icon & fixed-height `ChatDatePicker` | Added `ChatAvatarView` (`TopCrop` + `FullyRoundedBottom` over bottom-aligned `rdt_ds_color_tone5` circle matching native chat Snoovatars), fixed top-right filter icon (`icon_filter_24`), and locked `ChatDatePicker` to a constant-height 6-row stage with dedicated Month/Year sub-screens and Back navigation |
| `20261213-171436-xxtHs2` | Zero-flash overlay handoff & exact Back scroll restore | Keeps Global Search overlay mounted until destination conversation binds (`SearchButton`), restores Back synchronously from cached `RenderedSnapshot` (including `renderedLimit`, `(scrollIndex, scrollTop)`, `tabScrollX`) without `resetScroll` clobbering, and codifies both invariants in `extensions/AGENTS.md` |
| `20261213-171749-ci2z8p` | Fix circular avatar Glide pre-crop | Switched `ChatAvatarView` to `FIT_CENTER` in circle mode so Glide never pre-crops square profile icons into the non-square `44×48dp` peeking slot |
| `20261213-171853-BYZ51E` | Preserve user-selected tab on clear | Any manually selected tab (`Messages`, `Chats`, `Media`, `Pins`, `Links`, `All`) now stays selected when typing or clearing a query/filter instead of snapping back to `All` |
| `20261213-172739-tdvIeo` | Compact horizontal recent-searches bar | Replaced the vertical `48dp`-per-row recent queries list with a single compact horizontal scrollable pill strip (`34dp` tall) in both Global and Room search |
| `20261213-173626-AN4PYd` | Scrollable Reddit-orange filter pills & transition-settled handoff | Added `ChatFilterPills` (solid Reddit-orange capsules with white icons, 1-tap edit/remove, Backspace-pop, and auto-scroll right to orange cursor); settled forward handoff on `SearchButton` screen position + 90ms fade, and restored Back immediately in `HomeLauncher.onAttachedToWindow` using `HOME_BINDINGS.getLatest()` + opaque overlay root |

**L3 regression sequence** — Install with `adb -s emulator-5554 install -r <run-dir>/original-patched.apk` on `tweakbox-api35` (Android 15, x86_64). Open an already-read conversation, search for a visible word with changed case, verify the excerpt, append a nonmatching suffix, clear and retype. Tap the first row and check the selection count, reopen results and close. Repeat offline after loading the chat.

- **2026-12-13 (R01–R06 & C01 offline suite)** — `./gradlew check` (Android Lint + AnimalSniffer API 26) passed. Differential and performance suite (H1, X13, H4, X14) against a real SQLite DB matching `RoomSessionDatabase` + `RedditUserEntity` DDL passed **65/65** assertions. Latest timings (`20261213-170136-P5rQ4f`): 20.5k warm plain p50 `0.76 ms` / p95 `1.39 ms`, warm filtered OR p50 `1.35 ms` / p95 `2.20 ms`; 100k index build `37 ms`, uncached warm plain p50 `4.52 ms` / p95 `6.77 ms`.
- **Earlier build** — Installed `artifacts/patched/original/20261213-173626-AN4PYd/original-patched.apk` on `emulator-5554` for the [single manual pass](screens.md#one-manual-pass). Record results by run ID. Arm64-v8a needs its own build and separate evidence.

- **2026-12-14** — `20261214-230515-zv6nVN`, Reddit 2026.49.0 arm64-v8a, Search chat messages only. Fingerprint validation, APK signature and ABI checks passed. Three JVM tests cover filter intersections, directory eligibility and avatar precedence. Device verification pending.
- **2026-12-14** — `20261214-233741-257PsX`, arm64-v8a, Search chat messages only. Gradle check passed nine JVM tests. The six new fixtures cover room pagination and retry, missing metadata, cyclic cursors, disjoint coverage, pins, edits, suppression, threads, scope and malformed responses. Patch validation and v2 signature passed. No device attached.
- **Phone checks pending** — Compare visible room and pin counts. Test warm open, avatars, typing and Back. Check thread deduplication, denied rooms and account switches. Confirm actual v3 include, sequence and account pin responses. The app declares account-data writes and consumes pin sync. GET support on the same resource is unconfirmed.

### Persistent history · 2026-12-14

Arm64-v8a `20261214-234934-Frd6nD` passed build, patch validation, ABI and v2 signature checks. Fourteen JVM tests passed. Five use file-backed SQLite via a test-only JDBC driver. They cover restart after partial and completed downloads, a newer head, an SDK-only gap, rollback on simulated write failure, revocation, account files, deletion, thread completion and redactions. One desktop run with 10,000 short synthetic messages used 811,008 bytes, one interval and 56 ms for restore and index creation. Device timing and real message sizes will vary.

Its phone test is replaced by the [automatic history check](#automatic-history-names-and-old-chats).

### Complete directory · 2026-12-14

`20261215-004545-8IIXTL`, universal (arm64-v8a included), **Search chat messages** and **View posts signed out**. Both applied, fingerprint validation and signature passed, all referenced strings are present. 23 JVM tests passed, 11 of them new: the 1,895-room fixture with repeated rows, conflicts, hidden pins, unnamed and unfamiliar rooms, requests, departures, resume at a saved page, zero requests on reopen, an expired cursor, endless empty pages, an upgrade from the `dev.5` file, and filter scope. The ten production queries prepared against this APK's table definitions. **Not tested on a phone.** Follow the [phone check](directory.md#phone-check).

### Automatic history, names and old chats

`20261215-013126-EKGioV`, universal (arm64-v8a included), **Search chat messages** and **View posts signed out**. Both applied with fingerprint validation. **Search chat messages** alone also applied. The patched constructor passes its own room ID and name registers to `roomTitle`, and the settings hook is present once. 31 JVM tests passed, 8 of them new: placeholders, names of deleted accounts, sender and member kept apart, one name across rooms, one member request per unnamed chat, names after a restart, search and edits beyond the memory limit, and paged reads with repeated times. **Not tested on a phone.**

1. Search a common word from Chats home. The line moves, the count grows, the list does not jump, and both stop when nothing is left.
2. Force-stop, reopen and repeat. Saved results appear at once and loading continues where it stopped.
3. Turn on airplane mode during a search. The status says it waits, and it continues after reconnecting.
4. Apply one, two and four filters. Pills stay inside the rounded field, and chat pills show the right picture and name.
5. Open old chats from results. Check title, search icon and room search. Include a deleted account.
6. In Settings › Extra features compare the overview, then try **Clear saved messages**, **This session only** and **Off**. Off must load nothing more.
7. Build with **Search chat messages** only and check the Extra features row and page in light and dark themes.

### Scoped filters, previews, sections and the way back

`20261215-043613-dnljG9`, universal, **Search chat messages**, **View posts signed out** and **Expanded chat details**, with fingerprint validation. **Search chat messages** alone also applied (`20261215-043603-fX3uQ2`). `./gradlew check buildAndroid` passed with **55 JVM tests**. The injected code around every new hook was read in the patched APK. **Not tested on a phone.**

1. Filter by one person and search a rare word. Loading ends much sooner than without the filter, and only chats with that person appear.
2. Type a word. A thin bar runs along the top edge of the search header and stops. Nothing moves under the section tabs.
3. Open the date filter. No dots, years scroll back to 2017, and days before June 2017 are disabled.
4. Look at the Chats section. Rows show the last message and time. Missing ones fill in while the list rests. Compare a deleted account with the browser extension.
5. Swipe and tap between all sections. The underline follows, is centred under its label, and no focus ring appears on any button.
6. Open results and go back, with the gesture, slowly, cancelled halfway, and with the button. Reddit's Chats page never shows.
7. Open ten old images from Media. Each ends up where other results do, not at the bottom edge.

### Chat transition comparison

- I04/I17. Open the same chat from Chats and from global search with Slide between chats off. Compare frame recordings for centre pivot, scale and fade on entry and return. No sideways travel. Check the target is settled.
- I05. Turn the option off. At 60 Hz and the highest available refresh, check the first change after Back, frame spacing, stationary results, restored date and no home flash. Test arrow, system Back, cancelled gesture, animation scale zero and rapid return. No phone measurements yet.

### On-demand fetching, limits, deleted accounts and transitions

`20261215-034846-0FbK1N` (replaces `20261215-033439-4eYARF`), same patches, both applied with fingerprint validation. `./gradlew check buildAndroid` passed with **48 JVM tests**, 6 of them new: each cached message is written once, only new and changed ones later, limits, removal by Reddit during and between sessions, a failed write, and counts. 100,000 synthetic messages with the production tables took 24 MB. **Not tested on a phone.** Check on top of the lists below:

- Open Chats and wait. In **Tweakbox settings → Chat search** the saved message count grows by itself, then stops. Scrolling Chats stays smooth meanwhile.
- **Messages to save** offers **All** and **Downloads only**. With the second one the count only grows after a search loads older messages.

`20261215-033439-4eYARF` (replaces `20261215-030457-3aeJMV`), same patches, both applied with fingerprint validation. `./gradlew check buildAndroid` passed with **42 JVM tests**, 4 of them new: cached events that are not messages, requests only below the cache, shared requests for scattered holes, and thread time bounds. **Not tested on a phone.** Check on top of the list below:

- Search a word with a date filter and scroll to the end. *Searched back to \<date\>* is never newer than the last result, and dates that Reddit has cached load without a pause.
- Open a message result and a chat result, also with a slow connection. The results stay until the chat slides in with its messages in place. Nothing is empty, refills or jumps. Check the left edge of the sliding chat in light and dark themes.
- Compare the same Snoovatars in native Chats and in search: size, crop at the waist, hats and arms.
- The status is one short line, and the end of the list has one line with the date and **Keep searching** or **Search older messages**.

`20261215-030457-3aeJMV` (replaces `20261215-021859-xuE84b`), universal (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`), **Search chat messages** and **View posts signed out**. Both applied with fingerprint validation (`--validate` exit 0), `./gradlew check buildAndroid` passed (AnimalSniffer API 26 + Android Lint + R8), and **38 JVM tests** passed (native Reddit Snoovatar/NFT/NSFW avatar precedence and stale-avatar healing, `next_batch: JSONObject.NULL` room-list completion, snapshot `hasUnread` frontiers, newest-frontier order and settled stopping, date-gap halving & unordered fallback, `ChatQuery.reaches` / `window`, age & size pruning with coverage cut and session reload, old-schema migration, and deleted-account matching). Includes refresh-rate-adaptive, stall-free transitions in `ChatSearchMotion`. **Not tested on a phone.**

1. Open Chats home and let the room list finish: confirm the progress bar stops cleanly once all rooms load (no spinning after the final `next_batch: null` page) and chat row skeletons show during initial load.
2. Search a word globally that already has local matches: confirm zero automatic older-chat fetches while typing, no stray `Chats` header on Messages/Media/Links, sticky day header while scrolling messages, and older-history fetch starting only on user scroll or tapping **Search older messages** (showing pulsing skeletons while loading).
3. Search an uncached date range (0 local hits): confirm pulsing message skeletons appear while fetching and settle at ~20 matches, with *Searched back to \<date\>* and **Keep searching** when paused.
4. Check avatars on Chats, Messages, and From filter against native Reddit chats, and check stickers in Messages and Media (transparent background, no box/border) plus image/GIF shimmer fade-in.
5. Press system Back (3-button and gesture) from both Global search and single-room search: confirm Back closes only the search overlay and returns to Chats home or the same chat room without exiting it.
6. Search `deleted`, `from:deleted`, or **Deleted account**; tap a global result and press Back to verify the push and `PixelCopy` slide-back; test **Storage limit** and **Keep messages for** in **Tweakbox settings → Chat search**.

### 2026-12-18 follow-up

Both combined builds validated. ChatSearchRegressionTest covers filename, caption, dimensions, type and misses. ChatMediaRowsTest covers two-column sizing and a partial tail. The launch fix is code review only per request. Device work deferred to T-023.

## Known limits

Reddit builds the header title before search has read its names when a chat opens straight from a notification. The old title then stays until the chat is opened again. The From list covers the messages in memory, not every saved one.


Recheck the schema and Compose keys on every pin change. Verify links and mentions with bubble highlights active `[note:chat-highlight]`. Visible avatars and media thumbnails load through Reddit's authenticated Glide stack and fall back to rounded skeletons or circular icon placeholders when offline/unavailable. Mentions filtering is omitted because Reddit `2026.49.0` lacks structured `m.mentions` targets.
