# Reddit — Chat Search implementation and verification

- **Parent:** [Chat Search](README.md)
- **Updated:** `2026-12-22`
- **Verified:** `2026.50.0`
- **Summary:** Redesign tasks, prototype evidence, offline checks and remaining device tests.

# Part B — Implementation

## Target

ChatSearchMode owns navigation and lifecycle. ChatSearchHeader and ChatSearchGeometry lay out the controls. ChatSearchBatch runs a cancellable worker query. ChatEventParser decodes cache and history events. ChatResultSet projects grouped rows and keeps the return snapshot. ChatMessageRow binds a recycled message.

| App | Package | APK type | Pinned versions | Device targets |
|---|---|---|---|---|
| Reddit | `com.reddit.frontpage` | APKMirror APKM | `2026.50.0` (2650001), `2026.49.0` (2649050), min SDK 32 | Universal input for x86_64, arm64-v8a input for the phone |

## Execution plan

C02 adds persistence to the shared C03 reader. C05 makes it automatic. A and B record prototype work.

| ID | Task | Files | Depends on | Verify | Status |
|---|---|---|---|---|---|
| R01 | Map Chats home variants, insertion row and session ownership without an open room | Fingerprints.kt, ChatHome.kt | B01 | One unique match per hook, session and native navigation available from home (`[note:chat-home]`) | done |
| R02 | Separate home and room entry, state and return paths | ChatSearch.java, ChatSearchMode.java, ChatHome.kt | R01 | X10, no room model needed at home | done |
| R03 | Give each avatar one image or placeholder and reset on recycle | ChatAvatarView.java, ChatSearchRows.java, ChatPeople.java, ChatPeople.kt | A05 | X11, peeking Snoovatar in native proportions and circular profile icons with Glide clear | done |
| R04 | Preserve scrollable content tabs across query changes | ChatSearchMode.java, ChatSearchRows.java, Fingerprints.kt | R02, R03 | X12, direct and group, empty and typed, 3-col Media grid, Pins, Links, user-selected tab retention | done |
| R05 | Bind anchored menu, pickers and stable IDs to fixed scope | ChatFilters.java, ChatFilterPills.java, DateSheet.java, ChatQuery.java, ChatSearchIndex.java | R02 | X13, OR, duplicate names, fixed-height calendar + Month/Year screens, scrollable inline filter pills & warnings | done |
| R06 | Check performance and package one user test build | ChatCache.java, verification record | R04, R05, C01 | X14, L0–L2, latest enabled `20261213-173626-AN4PYd` and default `20261213-154941-Sw3qZh` x86_64 | done |
| A01 | Trace timeline, paging and session ownership | [Dossier](../../apps/reddit/README.md#chat) | — | Compare the presentation snapshot against the SDK [note:chat-search] | done |
| A02 | Define stage A and acceptance criteria | [Product](README.md) | A01 | Review X1–X7 | done |
| A03 | Register the patch, extension and pin (originally opt-in, now default-on) | ChatSearchPatch.kt, Constants.kt, extensions/reddit | A02 | L0–L2 with enabled and disabled control | done |
| A04 | Validate text, sender, time, IDs and session boundaries | ChatSearchIndex.java, ChatSearchPatch.kt | A03 | L2, edited and removed messages, room and account isolation | todo |
| A05 | Replace dropdown with full screen, recents, coverage, day headings and avatars | ChatSearchMode.java, ChatSearchUi.java, strings.xml | A04 | X2, X3, X6 with rapid typing and large snapshots | done |
| A06 | Connect result jump, match navigation and reopen to the new screen | ChatSearch.java, ChatSearchMode.java | A05 | X4 with a result outside the viewport | done |
| A07 | Add the group Members tab, Host badges and profile navigation | Fingerprints.kt, ChatSearchPatch.kt, ChatSearchMode.java | A05 | X5 in a joined group and a direct chat | done |
| A08 | Highlight matches in bubbles and cache spans while active | ChatSearchHighlight.java, Fingerprints.kt | A06 | Preserve links and mentions, clear highlights on close | done |
| A09 | Verify enabled and default builds on both ABIs | Verification record below | A06, A07, A08, R06 | L3 on emulator and phone, record X1–X7 and S1–S8 | todo |
| B01 | Read visible joined chats from the active session and open results | ChatCache.java, ChatCache.kt, ChatPeople.kt | A06 | Validate SQL scope and patch bridges | done |
| B02 | Add filters, phrases, boolean operators and date ranges | ChatQuery.java, ChatFilters.java | B01 | Synthetic query checks | done |
| B03 | Exercise cache, navigation and filters in one device pass | Verification record below | B01, B02, R06 | X8–X14 on x86_64 first | todo |
| C01 | Unify local reader and verify room parity | [History](history.md) | R02 | H1, H4 (65/65 offline SQLite & perf checks pass) | done |
| C04 | Inventory every room before filtering and reconcile counts | [Directory](directory.md) | C01 | `ChatRoomsTest` passed, arm64 comparison pending | doing |
| C03 | Prepare rooms, account pins and a shared session history reader | [History](history.md) | C01 | JVM fixtures, arm64 validation and L3 request counts | doing |
| C05 | Automatic history, settings, recovered names, titles and old chats | ChatDirectory.java, ChatStorage.java, ChatNames.java, ChatSettings.java, TweakboxSettingsPatch.kt | C02, C04 | `ChatNamesTest`, `ChatHistoryStoreTest`, L3 phone pass | done |
| C06 | On-demand fetching, storage/age limits, deleted-account search & smooth transitions | ChatDemand.java, ChatDirectory.java, ChatHistoryCursor.java, ChatStorage.java, ChatPreferences.java, ChatSettings.java, ChatSearchMode.java, ChatSearchMotion.java | C05 | Unit tests (frontier order, date seeking, reaches, limits, migration, deleted), L3 phone pass | doing |
| C07 | Scoped filters, last messages, deleted marker, ring, date sheet, sections, covered return and settled jumps | ChatQuery.java, ChatDirectory.java, ChatPreview.java, ChatClearButton.java, DateSheet.java, ChatResultPage.java, ChatSectionPager.java, ChatReturn.kt, ChatJump.java | C06 | `ChatHistoryTest`, `ChatPreviewTest`, `ChatJumpTest`, L3 phone pass | doing |
| C08 | Contract fixes: scroll reset per question, faster motion, deferred underline slide, top-edge loading bar, aspect-ratio media rows, Extra features switch | ChatSearchMode.java, ChatResultPage.java, ChatSearchMotion.java, ChatSectionPager.java, ChatLoadingBar.java, ChatMediaRows.java, ChatSearchRows.java, ExtraFeatures.java | C07 | `ChatMediaRowsTest`, [contract](contract.md) I01–I12 on the phone | doing |
| C02 | Persist normalized rows and stream coverage per account | [ADR 0010](../../decisions/0010-reddit-chat-search-index-and-coverage.md) | C01 | H2–H5, restart and rollback fixtures passed, L3 pending | doing |

See [Kotlin fingerprints and hooks](hooks.md) and [verification & expectations](verification.md).

### Implementation constraints

- Confirm the active Chats list in both home variants and its lifecycle. Use a real layout slot. If a variant lacks a reliable hook, record the gap before implementing. Leave native list controls and empty states accessible.
- Snapshot scope once at entry. Keep account, optional room, query, applied filters, unfinished picker, tab and scroll anchor distinct. Key work by session and revision. Drop late results and clear views on detach.
- Measure cold open, warm queries and rapid edits with 20,000 synthetic rows. Verify no repeat scan on recomposition, no SQL, image decoding or message indexing on the UI thread, one cache read per unchanged snapshot and binding only visible rows. Bound edit work too. Check cancellation, recycled rows, cache invalidation and memory after closing.

## Room directory

`@v2026.49.0` `ChatRooms` owns one record per room and the aggregate counts. `ChatRoomState` reads a server entry without judging it. `ChatCatalog` creates a `ChatHistory` only for readable rooms. `ChatRoomPages` resumes one traversal that includes state and timeline. `ChatRoomFilter` holds the type and status tokens and labels. `ChatDirectory` applies the sources in order on its single writer. Rules, requests and limits are in [directory](directory.md).

## On-demand history, limits and motion

`@v2026.49.0` `ChatDemand` describes what the open search needs (`chats` for whole-room reads, `results` with `settled` cutoff and 300/100/12 request caps). `ChatDirectory` runs one request per step on its single writer only while search attends and a demand is active; Chats home loads only the room list. `ChatNativeCoverage` marks every position that Reddit's cache holds. `ChatCache.missing` holds the newest and oldest time of what each room still lacks, so global queries with existing local hits wait for user scroll (or **Search older messages**) before fetching, while 0-hit uncovered scopes fetch automatically and display `ChatSkeletons`. `ChatStickyDate` pins the active day divider above scrolling message lists. `ChatBackGuard` intercepts both `OnBackInvokedDispatcher` (`PRIORITY_OVERLAY`) and `Window.Callback` `KEYCODE_BACK` across API 26–36 until `finish()`. `ChatSearchMotion` owns global open/close fades, in-room reveal and match-bar slides, and the handoff to the loaded chat. `ChatRoomCapture` prepares the exit frame on a worker while the results hydrate. `ChatRoomMotion` owns the two timelines. `TweakboxSettings` hosts `ChatSettings` and `SignedOutSettings`.

`roomTitle` runs at the start of the `RoomSummaryViewState` constructor, because every title reads that field. `ChatSearch.snapshot` decides in Java whether a chat can be searched.

## Dead ends

- `@v2026.50.0` A fixed height for the Snoovatar clipped the body early. Use the decoded aspect ratio, trim 0.35 widths off tall art and scale the same frame for Media. A tiny downloaded thumbnail is also a poor indicator of original media size. Fit extreme strips and stickers, fill ordinary cards.

- @v2026.50.0 Forcing the author header to label a reminder repeats the sender and timestamp on a grouped message. Use the native NEW divider in the message column, immediately after any date separator. Leave Reddit’s grouping predicate untouched.

- `@v2026.49.0` The generic horizontal NavStack transition uses a different change handler. Following the AllChats navigator through the default BaseScreen push and the router shim selects fade plus centre scale. The chat scale moves by 0.1 with threshold 0.001. Opacity travels 1 with threshold 0.01. Both use stiffness 400 and damping ratio 1, so both reach threshold at about 332 ms.
- `@v2026.49.0` Starting capture after building results, measuring the exiting image only after pre-draw and allocating another hardware layer added work right at the start of Back. Measure a sibling with the results, upload the bitmap early and start on the first ready pre-draw.

- `@v2026.49.0` Covering Chats home only once its launcher row was attached again came too late on the way back: Reddit draws the screen below when the gesture starts. Hook the gesture and the removal ([hooks](hooks.md)).
- `@v2026.49.0` A loading line under the section tabs competed with the underline of the active tab. A ring in the search field then read as a stray spinner. Loading is now a thin bar along the top edge of the search header, away from the tabs.
- `@v2026.49.0` Comparing a page's results with the ones on screen to decide whether to reset its scroll missed a new filter whose results were already shown. Each page remembers the question it last answered, and a different question starts at the top.
- `@v2026.49.0` Fixed square media cells cropped wide and tall images. Use two columns with independent heights and short recyclable blocks. Prefer Matrix dimensions, then the loaded thumbnail’s dimensions. A real filename or descriptive caption gets up to two lines below the preview. The Matrix image model exposes body, URL and dimensions but does not guarantee a filename. Suppress generic labels and opaque media URLs (`ChatMediaRows`).
- `@v2026.50.0` Reading a picture's own `body` for its message always showed nothing: Reddit fills it with a file name or "Image" and sends typed text as a separate `m.text` event. Pair the neighbouring message instead (`ChatMediaText`). Saved messages too old for memory are read one match at a time, so their pictures still show no text.
- `@v2026.50.0` Reddit's older theme attributes (`rdt_body_text_color`, `rdt_meta_text_color`, `Body.Small`) do not match its newer search screens, which use Compose colours with no attribute. Media holds those values for the light and dark theme. A Snoovatar reaching out of its circle is cut by the picture above at 16dp, so `ChatAvatarView.setSmall` keeps it inside.
- `@v2026.49.0` Activity dots marked every day that had a message in memory, which on a busy account is every day. They are gone.
- `@v2026.49.0` Sending a jump once can leave an old message at the bottom. The likely cause is that Reddit loads the page around it before anything newer. `ChatJump` sends the jump once more when later messages arrive, within 1.5 seconds. Not confirmed on a phone.
- `@v2026.49.0` Downloading every chat's history in the background while Chats home or search was visible wasted bandwidth, battery and disk on large accounts. Fetch only what the open search needs (`ChatDemand`), read whole chats only inside a room or `In chat`, and let the user cap storage size and age in settings ([ADR 0015](../../decisions/0015-reddit-chat-history-on-demand-and-limits.md)).
- `@v2026.49.0` Keeping the global search overlay still until a chat bound, fading out abruptly on close, and sliding back without capturing the exiting chat felt jarring. Keep the bounded capture on return.
- `@v2026.49.0` Sliding in a copied chat header (our avatar and name) and revealing Reddit's chat once its header stood still showed an empty room that then filled and jumped. Open the chat under the results, wait for the target message and a still screen (`DestinationWatch`), then slide Reddit's own view in.
- `@v2026.49.0` Saving only downloaded pages lost every message that Reddit trimmed from its own cache, and positions seen in that cache made the loss invisible for the session. Copy the cache (`ChatCacheCopy`) and keep dropped messages in memory ([ADR 0016](../../decisions/0016-reddit-chat-save-cached-messages.md)).
- `@v2026.49.0` Seeding coverage from cached *messages* left a hole at every edit, reaction, join and removed message. Each hole cost a request and reported a recent *Searched back to* date. Threads without a time claimed the chat's latest activity, with the same effect. Seed from every `timeline_event` row and bound threads by their first and last message.
- `@v2026.49.0` Scaling a Snoovatar to the width of its slot (44 dp) drew it about 8% too small next to native. Reddit loads it 1.2 times as wide as the 40 dp avatar and cuts the sides.

- `@v2026.49.0` A pager row and storage dialog inside search confused the user and hid that results were incomplete. Load by itself, show progress and keep choices in settings.
- `@v2026.49.0` Each published page restarted a running search. With a slow query over many saved rows it would never finish. Let the running search end, then wait in proportion to its duration.
- `@v2026.49.0` Reading a large SQLite result through one Android cursor repeats the query for every 2 MB window. Continue from the last row instead.
- `@v2026.49.0` Showing search only for joined direct and group chats removed the icon from old chats, which Reddit opens as a preview, and from modmail and community chats. Use the directory's access instead.
- `@v2026.49.0` Calling Reddit's own inactive-room restore would change its database and needs the New Chat callback. Naming the preview is enough.
- `@v2026.49.0` Scrolling chips were cut by a square edge over the field's rounded end and looked like they left the search bar. Clip the field to its outline.

- `@v2026.49.0` Filtering rooms while reading them hid the reason for every missing chat. Register each ID first and decide access afterwards.
- `@v2026.49.0` Treating a directory as fresh only while every saved room was also in Reddit's cache forced a new traversal after each restart, because Reddit drops inactive rooms. Keep the directory and apply native changes to it.
- `@v2026.49.0` One state request per untyped room delayed the whole list and dropped refused rooms. Show a fallback name instead.

- `@v2026.49.0` An ID-only index over Reddit’s database loses matches during [startup eviction](native-paging.md#what-survives-a-restart). Driving a live timeline for backfill can also refresh room previews. Prefer read-only reuse and investigate transport separately.

- `@v2026.49.0` Session-only coverage replayed old pages after process death. Persisting a cursor alone would skip missing bodies after a failed write or SDK eviction. Commit projected rows and coverage in one transaction, then recompute SDK-only positions at startup.

- `@v2026.49.0` A state-only scan that discarded every locally known room missed fresh pin state, portraits and timeline heads. The first tap also paid for a full cache read.
- `@v2026.49.0` A chip-only scroller split the editor from applied filters. Use one viewport and bound editor width to the available space.

- `@v2026.49.0` An opaque overlay behind the match bar covered the whole room after a jump. Reserve it for global navigation. Separate list views stop a previous tab's fling from moving the next list, and the filter picker has its own adapter.
- `@v2026.49.0` Android's `org.json.JSONObject.optString("next_batch", "")` returns literal `"null"` when the final room-list page sends `"next_batch": null`, stalling completion and leaving the progress bar active. Check `isNull` and ignore `"null"` across JSON string reads.
- `@v2026.49.0` Registering only `OnBackInvokedCallback` on API 33+ misses `KeyEvent.KEYCODE_BACK` from 3-button/virtual Back on Android 13–15, hardware Back, and unfocused overlays, leaking Back to Reddit's nav stack; unregistering before the close animation also leaks rapid Back presses. Wrap `Window.Callback` alongside `PRIORITY_OVERLAY` (`ChatBackGuard`) and unregister only in `finish()`.
- `@v2026.49.0` Preferring `m.room.member.avatar_url` / `users.avatarUrl` over `RedditUserEntity` / `users.snoovatarUrl` caused chat avatars to diverge from native Reddit, which ignores `users.avatarUrl` and follows `snoovatarUrl` / `-nftv2_` / `isNsfw` / `iconUrl` (`ChatRooms.people` heals persisted direct avatars). Stickers must omit the rounded card background and border.

- `@v2026.49.0` The 44 × 48 dp top crop cut off the torso. Give the portrait 58 dp of height and round the artwork independently of the smaller backdrop.

- `@v2026.49.0` Closing the global search overlay *before* calling `ChatPeople.openFromHome` (or deferring Back return with `post`) flashes native Chats home during async screen transitions, and leaving `displayedKey` blank on restore lets initial `resetScroll` clobber `(scrollIndex, scrollTop)`. Keep the overlay mounted until the destination conversation binds (`SearchButton`), restore synchronously from `RenderedSnapshot`, and apply the scroll anchor after `ListView` layout (now an invariant in `extensions/AGENTS.md`).
- `@v2026.49.0` Querying only `RoomSessionDatabase.users` misses Snoovatars stored in `MatrixUsersDB` (`matrix-users-db`, `RedditUserEntity`), and `ScaleType.CENTER_CROP` on a non-square `44×48dp` peeking Snoovatar slot causes Glide to pre-crop circular profile icon borders. Read `MatrixUsersDB` first (with read-only file fallback and `room_summary_heroes`) and keep `ChatAvatarView` on `FIT_CENTER` with custom `TopCrop` + `FullyRoundedBottom` / `CIRCLE` drawing `[note:chat-content-avatar]`.
- `@v2026.49.0` Inserting the global search launcher inside `CreateChatsContent` renders below the V1/V2 tab bar and filter chips, duplicates across Joined and Requests tabs, and is absent on Unread/Threads. Insert as the first child of the top column in both Chats home variants (`ChatHomeScreen` V1 and `ChatV2HomeScreen` V2) instead `[note:chat-home]`.
- `@v2026.49.0` Setting `default_snoovatar` as a View `background` on `AvatarView` children caused double Snoos behind both `icon_user_fill` on cache miss and transparent loaded PNGs. Furthermore, `AvatarView`'s static loader skips cancellation/reset when `url == null` and horizontally mirrors avatars when bitmask bit `2` is unset. Replaced with a single-slot circular `ImageView` driven by cache-only Glide with explicit `clear`, `placeholder`, and `error` drawables `[note:chat-content-avatar]`.
- `@v2026.49.0` Querying `edition_of_event` without filtering `editionEventType IS NULL` overwrites unedited message bodies with `com.reddit.url_preview` and moderation rows (timestamp 0), silently dropping messages. Filter to real `m.replace` edits only `[note:chat-content-avatar]`.
- `@v2026.49.0` Reddit `2026.49.0` has no structured `m.mentions` targets (mentions are regex-parsed from plain text); per spec, the Mentions filter is omitted and typed `mentions:` emits an inline explanation `[note:chat-content-avatar]`.
- `@v2026.49.0` Reading only `event.content.pinned` for `m.room.pinned_events` misses Reddit's primary pin map in `event.unsignedData["m.relations"]["m.room.pinned_events"]`. Read both sources and overlay the active room's live pinned flow `[note:chat-content-avatar]`.
- `@v2026.49.0` The design in `6b89d76` assumed a bottom sheet with Apply. The follow-up screenshots show a menu anchored to the sliders button and a scrollable category row. Use a single anchored menu and commit individual choices. The sheet was never built.
- `@v2026.49.0` Build `5fc6d84` buried global search in a room switch and changed scope on media selection. The user requested global entry from Chats home and Discord-style browse and result modes. Retire the permanent filter strip and per-filter popups.
- `@v2026.49.0` The user reported an overlapping Snoo. The prototype sets fallback backgrounds on multiple avatar children. Verify the exact layer and adjacent button bounds before fixing. Use one exclusive placeholder.
- `@v2026.49.0` The first dialog sheet felt detached from the header. The dropdown prototype proved the motion and jump but lacked room for avatar rows, dates and members. Keep the motion and match bar in the full screen.
- `@v2026.49.0` Reply quotes provide no jump path in this build. Use the same scroll event as an event deep link. See the [prototype journal](../../journal/2026-12-09-reddit-chat-search-screen-and-details.md).
