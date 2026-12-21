# Reddit — Search Saved & Lists

- **Status:** `in-progress`
- **Updated:** `2026-12-20`
- **App:** `com.reddit.frontpage`
- **Summary:** Search indexed Saved posts, comments and recently opened post details on this device.
- **Reference:** Reddit Tweaks P5 Search your saved and lists
- **Patch(es):** `Recover hidden and deleted content` (`patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/`)
- **Compatibility:** `COMPATIBILITY_REDDIT`

## Scope

Open your own profile → tabs or Search → Saved, History, Hidden, Upvoted or Downvoted. Extra features controls storage and tab visibility per account (all start off). Saved reads both native Saved connections on demand; Hidden, Upvoted and Downvoted read Reddit’s own HiddenPosts, UpvotedPosts and DownvotedPosts operations and reuse Reddit’s native HistoryFeedScreen pinned to each mode on your own profile. History can also match the account’s native Recent IDs when Reddit loads them and matches a detail page to its post metadata in either arrival order. There is no background account export. This install observes confirmed unsaves, vote changes, unhides and local history clears. Changes on another device can leave stale copies. Turning off any list hides its tabs and removes only that account’s local copy.

## Interaction contract

| ID | Action | Expected result | Resets | Keeps | Budget | Check |
|---|---|---|---|---|---|---|
| I01 | Enable a local list, choose a limit, then disable it | Show the limit row and corresponding profile search tab only while indexing. A native row displays the current count or No limit. Cancel keeps it. A smaller limit removes excess local rows for this account only. Never change Reddit’s own retention. | oldest local rows | limit after re-enable | immediate row, queued trim | choose, cancel, reopen, switch accounts |
| I08 | Open profile Search and switch lists | Native ribbon offers enabled lists only to the active owner. Page through every retained match. Other profiles may reorder public tabs only. Communities stay unchanged. | cursor on new query | original tabs | local pages | own versus another user, more than 25 matches, switch account |
| I09 | Switch Saved ↔ History or change query | Default to enabled private lists after Reddit’s original tabs. Apply the selected order when customized. Keep one action per tab and one selected tab on every page. | other pane cursor | query and scope | same response | switch twice and narrow, disable one, other profile |
| I10 | Open personal results including legacy entries | Show native Reddit media, community image, comment counts and allowed scores. Join exact parent IDs and retain text offline. Never expose private list data to archive services. | cached details on account change | list order and archive policy | bounded batch by ID | reordered, missing and restricted posts, saved comment and no media |
| I11 | Read Recent or record a visit | Join native IDs and details in either order. Clear cancels older work. Only the owner’s confirmed history qualifies. | stale replies | recent order | fetch missing IDs on demand | cold start, native read, repeat, clear and non-visit |
| I12 | Submit from a profile or edit a search | Keep the current supported tab for this profile. Explicit switches win. Private tabs require an enabled list and the same owner. | context on exit or account switch | native defaults elsewhere | first request | Comments, edit, Posts, Saved, Upvoted, different profile |
| I13 | Finish a search with zero matches | Show Reddit’s native empty result once, even with a scope switcher. Never after real hits. | empty state on hits | scope | terminal reply | empty, populated and paged |
| I14 | Open a Saved post and return to History | A confirmed visit moves the permitted post to the front even on a cache hit. Rendering the list alone adds nothing. | old position | account and privacy rules | next History open | first and repeat visit, no tap |
| I15 | Open or re-submit Search on an off-screen tab | Tab strip starts already scrolled to the active tab without panning from index 0. Explicit tab taps keep native scroll motion. | — | selected tab and indicator | initial layout snap | History edit, Saved launch, tap switch |
| I16 | Submit an empty query via keyboard Search or Enter | Starts a queryless search on the active tab (including History, Saved, Hidden, Upvoted, Downvoted, profile, community and non-AI global search), clearing any prior display query. AI mode still ignores blank prompts. | cursor and prior display query | active tab and scope | immediate submit | History empty Enter, profile empty Search, AI blank ignored |
| I17 | Enable Hidden, Upvoted or Downvoted in Extra features | Per-account switches start off. Enabling shows the limit row (default 1,000), adds the native tab on own profile before About, and adds the tab at the end of own-profile Search. Disabling hides both and removes only this account’s local rows. | local rows on disable | limit after re-enable; Reddit data | next profile/search open | enable, limit, disable, switch accounts |
| I18 | Browse own-profile Hidden, Upvoted or Downvoted tab | Renders native Reddit post cards via a pinned HistoryFeedScreen without sort dropdown or Clear recent history action, leaving History’s Recent sort untouched. Never shown on other profiles or signed out. | — | History Recent sort | lazy page load (beyondBounds ≤ 1) | own vs other profile, coexist with History, pull-to-refresh, open |
| I19 | Search Hidden, Upvoted or Downvoted in own-profile Search | Pages HiddenPosts, UpvotedPosts or DownvotedPosts on demand up to the account’s limit (queryless or filtered). Launching Search from an own-profile list tab lands directly on that Search tab. Never calls archive or public search. | cursor on new query | active tab, scope and NSFW setting | on-demand pages | profile tab -> Search, match/miss, empty Enter, other profile |
| I20 | Un-upvote, un-downvote or unhide a post | After Reddit confirms UpdatePostVoteState or UpdatePostHideState, removes the stale local row and bypasses Search’s 5-minute response cache on the next read. Rejected mutations leave local rows intact. | stale row & search cache | other lists and accounts | next list read | confirmed vs rejected fixtures + device check |
| I21 | Page sparse, filtered, offline or pre-browsed private Search lists | Scans in bounded 50-page chunks without aborting, continuing via cursor until hits appear or the list ends (emitting native empty state once if zero total hits). Tops up past removed/NSFW-filtered rows up to 25 visible cards per page. Keeps a retryable cursor if offline after partial hits and propagates error if offline with zero hits. Passive browsing of Saved, Hidden, Upvoted or Downvoted advances the session cursor so Search skips already-loaded pages. | cursor on new query or list reset | active tab, scope, account limit | bounded per request | sparse chunk, filter top-up, offline partial/empty, passive cursor handoff tests |
| I22 | Customize My profile or Other profiles in Saved, History and lists | Each switch reveals an independent drag order for profile and Search. Move Posts, Comments, Media (Search), About (profile) and, for self only, personal lists. Render just the available tabs. | Reset restores this order only | other order, list data, limits, selection and legacy list preferences | next profile or fresh Search | drag Comments first, switch back, reset one scope |
| I23 | Disable either custom order or change accounts | Reddit order with enabled personal extras in their default positions. Restore that account’s order on re-enable. No private tabs on another profile, no changes to community/global Search. | active customization | stored order, tab/action identity | next open | distinct orders, other profile, missing tabs and action pairing |
| I07 | Switch accounts or enter private mode | Each account owns its switches and limits. Ignore stale picker callbacks. An unbound session cannot open or write either list. | stale page actions | other account’s records | on session bind | paired accounts and no active owner |
| I02 | Opt into NSFW history | Exclude by default. Respect Reddit settings, purge local mature entries on opt-out. | excluded rows | other history | next read | paired fixture |
| I03 | Search a list and apply filters | Match title, body, author or community. Date and subreddit combine, type only for posts. Clear restores list. | cursor | active list | local filtering | match and miss, device |
| I04 | Open Reddit Settings, then Extra features | Reddit keeps its native layout. Only Extra features offers patch search. No switch promises a search field on a different screen. | clear or exit restores categories | existing patch preferences | next frame | match a patch, miss a native-only setting, clear and go Back |
| I05 | Opt into archived opens | Add recovered detail opens only to enabled local lists. Optional automatic Saved indexing. No writes to Reddit. | new captures stop on disable | prior entries and limits | local queue | verify opened versus prefetched and mature exclusions |
| I06 | Remove a saved item or clear history in Reddit | Remove only the corresponding local copies after Reddit confirms the change. Keep local-only archived saves and other accounts separate | affected rows | other lists | local queue | successful and rejected replies |

The browser reference uses 20, 100, 500, 1,000, 5,000 and unlimited for history. A local Saved limit cannot increase Reddit's server retention. Keep private lists off third-party services.

Dependent controls appear only when their local storage is enabled. Show NSFW history only with History and automatic archive saving only with local Saved and archive inclusion. Keep the previous installation’s shared values as defaults until the account makes its own choice.

## Implementation and checks

- I22–I23 · API 35, 2026.50.0 `20261220-191106-NLulY5`. Moved Comments and History ahead of Posts on self, About first on another profile and Media first in that profile’s Search. Verified History → Comments in own Search and Comments selected in the other profile’s Search without private panes. Reset and disabled both editors independently. Reopen a profile to rebuild its pager. Already open or cached screens can retain the previous order. Account switching and legacy runtime remain unverified.

A detail-screen attach only inspects the in-memory card map. Batch reads serialize missing-ID requests on a separate lock, so tapping Saved during a History fetch does not wait for Reddit to answer.

- 2026-12-20 · 2026.50.0 API 35 · `20261220-170117-tgbNBI` (and `2026.49.0` fingerprint validation `20261220-170257-WSsEwC`; `2026.49.0` live runtime unverified). Verified **I17–I19** on emulator:
  - **I17 (Extra features switches & limits):** `Saved, History and lists` shows `Hidden`, `Upvoted`, and `Downvoted` off by default (own profile stays untouched `Posts | Comments | Saved | History | About`). Enabling reveals each `1,000 items` limit row and appends `Hidden | Upvoted | Downvoted` before `About` on own profile and after `History` in own-profile Search.
  - **I18 (own-profile tabs):** `OwnProfileTabs.kt` + `OwnProfileLists.java` instantiates per-instance pinned `HistoryFeedScreen(Bundle)` pages (`Hidden`, `Upvoted`, `Downvoted`) with unique pane-name pager keys, `beyondBoundsPageCount <= 1`, suppressed sort dropdown/toolbar, and `size == 0` empty check. Live-verified `Upvoted` native cards, coexistence with `History` keeping `RECENT`, and negative controls on `u/spez` (profile shows only `Posts | Comments | About`; Search shows only `Posts | Media | Comments`).
  - **I19 (own-profile Search):** Launching Search from own profile `Upvoted` with empty Enter landed directly on `Upvoted` Search and loaded native cards (including crossposts and galleries); switching to `Downvoted` paged `DownvotedPosts` on demand. `Hidden` empty/populated live check with hidden posts and live **I20** vote/hide mutations remain user-only (read-only device testing); `PersonalListsTest` covers confirmed vs rejected `UpdatePostVoteState` and `UpdatePostHideState` parsers and cache-bypass keys.
- 2026-12-20 · 2026.50.0 API 35 · `20261220-163541-t58Svg` (and `2026.49.0` fingerprint validation `20261220-163622-bBWx9u`, live `2026.49.0` runtime unverified). Verified on emulator:
  - **I09 (tab order):** `Posts | Media | Comments | Saved | History` appended after Reddit’s native tabs with 1:1 action pairing.
  - **I12 (active profile/search tab):** Own profile `Comments` → Search `"kind"` landed directly on `Comments`; own profile `Saved` → empty Search landed directly on `Saved` (cold shell bootstrap); editing on `History` stayed on `History`. Other user’s profile live check and account-switch check remain unverified on device (unit-tested in `ProfileSearchTabTest`).
  - **I13 (empty results):** `"kind"` on `Posts` showed Reddit’s native empty state (`adjust_empty_results`) once below `Show results from all of Reddit` instead of a blank screen; covered for hidden-profile replay, scope-switcher-only, duplicate and continuation pages in `NativeSearchReplayTest`.
  - **I14 (Saved → History):** Rendering `Saved` alone added nothing (negative control); opening a Saved post in PDP or Full Bleed Player (`PostVisits.kt`) moved it immediately to #1 in `tweakbox_lists.db`, and bypassing Reddit’s 5-minute `SearchGraphQlClient` cache for `tbx_saved`/`tbx_history` (`SearchCacheBypass.kt`) reflected it immediately on switching to `History`.
  - **I15 (initial tab snap):** `SearchTabSnap.kt` + `SearchTabScroll.java` snaps the `TabGroup` horizontal `ScrollState` synchronously on first layout (`lastSelectedTab == null`), avoiding the pan from index 0 while preserving spring animation on explicit tab taps.
  - **I16 (empty-query submit):** `QuerylessSearch.kt` sets `ImeAction.Search` on `SearchField`, allows blank submit in both `search_field` and non-AI `expanded_search_field`, and clears stale `displayQuery` on scoped copy. Verified empty hardware Enter on `Saved` and `History`; global non-AI empty search and AI-mode blank negative control remain unverified on device.
- 2026-12-20 · 2026.50.0 API 35 · `20261220-151436-wBEAhI`. In own profile Search, switched Saved → History → Saved. Both stayed visible beside Posts. Verified distinct results, a saved comment, community icon, thumbnail and nonzero score and comment counts. Recent imports increased local History from 4 to 27 records. Full server completeness and retention across accounts remain unverified.
- The active account binds both native Recent reads and recorded visits. Missing details are fetched through the app’s persisted PostsByIds and LiveCommentsByIds operations. Join by ID, including comment parents. Reuse up to 100 live fragments for three minutes. Clear on account change, unsave or list removal. No private search or list request goes to the archive. Stored metadata is a separate compact projection. Parse it only for the current page.

- 2026-12-19 · 2026.50.0 · `20261219-180738-76EiVU`. Recovery and chat patches applied together. The 192 Reddit tests include paired native navigation items and actions, post and comment routes, post-only history IDs, and Saved cursor termination. The native screen and live account coverage are unverified. No device was attached.

- 2026-12-18 · 2026.50.0 `20261219-011335-rmf25r`. The API 35 emulator showed both switches off and hid their limit, search and archive controls. No index was enabled during the test. Unit tests cover defaults, valid choices and stale owners. In-memory SQLite reduced one account’s 140 Saved rows to its newest 20. Clearing that list and removing mature History left the other account’s 280 rows intact. Phone checks remain in T-023.
- `PersonalListSettings` uses Reddit’s settings rows and a single-choice dialog. `PersonalListOptions` uses the account digest for both switches and limits. Old shared preferences supply fallback values. Reducing a cap queues an owner-scoped trim on the existing writer. Switching off retains the selected cap.

- 2026-12-18 · 2026.50.0 `20261219-010736-61MSr3`. I04 on API 35. The retired switch was absent. Chats matched, Notifications returned no matches and Clear restored the categories. After removing the alias-only test, 188 Reddit tests and 57 tooling tests passed.

- [2026.50.0 port](../journal/2026-12-18-reddit-2026-50-port.md) · 2026-12-18. History clear, Saved and settings entry hooks validated. Extra features opened from native Settings after upgrade. Save, unsave and clear remain user-only tests.

At @v2026.49.0 the native reads are SavedPostsFeedSdui and SavedComments. History correlates AdaptivePDP with PostsByIds, never recording a post from a batch lookup alone. Missing metadata or a wholly cached open can leave gaps. Both indices start off. Limits apply only to the account’s local SQLite rows in no-backup storage. Newest entries win, with 1,000 Saved and 100 History by default when enabled. Search runs off the UI thread with 25 hits per page, using captured previews and the fields Reddit actually supplied. Results deep-link to Reddit. Dates filter by creation time. The web extension’s separate NSFW tab and DOM automation are omitted.

At @v2026.50.0 the native DynamicSearch navigation list owns entry, query, results, pagination and Back. Pair each added item with a SearchFilterBehavior. Check both the Session username and account digest before binding or serving results. Keep only the current profile layout in memory. Settings only configures storage. The local results use compact post and comment projections. The former custom date/type picker and manual Save from History have no native equivalent wired yet.

SavedPostsFeedSdui supplies an end cursor without a next-page flag. SavedComments supplies both. Read the two independently, stop repeated cursors and reuse progress in this account session. Search only the allowed local rows on the SQLite writer. Uncached sparse queries can require multiple network pages. History observes the recent ID collection when Reddit reads it and accepts rated detail metadata directly. Neither read recovers deleted history or metadata Reddit never returns.

I05 uses the archive detail marker and the session's cached record. Only an opened post can enter local History or opt-in automatic Saved, with no new archive call. This does not sync back to Reddit.

I06 observes UpdatePostSaveState and UpdateCommentSaveState with NONE and a successful reply. A native Recent history clear drops only that session's local History, invalidates pending metadata joins and ignores older detail responses. Private browsing is excluded.

I01–I03 and I05–I07 pending live end-to-end checks. I08–I11 have the partial checks above. PersonalListsTest covers projection, route, rating, search predicates and confirmed versus rejected unsaves. No preferences were changed.

## Dead ends

- @v2026.50.0 A clickable label looked like static text and appeared even when the list was off. Bind the complete settings row to the enabled list and the account that opened the picker.

- @v2026.50.0 Searching Reddit preference keys from a different page did not create a search field in Reddit Settings. Matching aliases also could not cover localized labels. Retired the switch and contribution capture. A control promising a surface must be checked on that surface.

## Shared recovery patch anchors

<!-- code-ref:start (generated by `npm run docs:index`; do not edit) -->
### Fingerprints (from Kotlin)

| Fingerprint | Source | Anchors |
|---|---|---|
| `card` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ArchiveVoting.kt:12` | `string("PostActionScoreBarElement(linkId=")`, `string(", disableVotingForPcpV2=")` |
| `footer` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ArchiveVoting.kt:13` | `string("RplLinkFooterActionBarState(postId=")`, `string(", voteEnabled=")` |
| `ctor` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ArchiveVoting.kt:20` | `name(<init>)` |
| `CanDismissOnBackFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsBack.kt:17` | `name(<init>)`, `string("canDismissOnBack")`, `string("canDismissOnBack()Z")` |
| `FeedOptionsNavigateBackFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsBack.kt:23` | `class(Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetScreen$sheetHeaderLeading$1$1$1;)`, `name(invoke)`; returns `V` |
| `FeedOptionsViewModelGetterFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsBack.kt:29` | `class(Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetScreen;)`; returns `Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetViewModel;` |
| `FeedOptionsBack#inline1` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsBack.kt:94` | returns `Z` |
| `menuCtorMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsPatch.kt:144` | `name(<init>)` |
| `groupCtorMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsPatch.kt:157` | `name(<init>)` |
| `itemCtorMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/FeedOptionsPatch.kt:169` | `name(<init>)` |
| `HistoryClearFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:8` | `class(Lcom/reddit/feeds/impl/data/RedditRecentPostHistory$clear$2;)`, `name(invokeSuspend)`, `string("news_returned_post_ids_v1")`, `call(java.util.AbstractCollection.clear)`, `call(com.reddit.session.Session.isIncognito)`, `field(Lcom/reddit/session/Session;)` |
| `HistoryReadFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:19` | `class(Lcom/reddit/feeds/impl/data/RedditRecentPostHistory$recordViews$1;)`, `name(invokeSuspend)`, `call(Lkotlin/collections/CollectionsKt;)`, `call(com.reddit.session.Session.isIncognito)`, `field(Ljava/util/LinkedHashSet;)`, `field(Lcom/reddit/session/Session;)` |
| `RecentIdsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:30` | `class(Lcom/reddit/feeds/impl/data/RedditRecentPostHistory$getIds$2;)`, `name(invokeSuspend)`, `call(Lkotlin/collections/CollectionsKt;)`, `field(Ljava/util/LinkedHashSet;)` |
| `PersonalPostsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:39` | `name(name)`, `string("PostsByIds")`; returns `Ljava/lang/String;` |
| `PersonalCommentsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:43` | `name(name)`, `string("LiveCommentsByIds")`; returns `Ljava/lang/String;` |
| `SearchPostsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:47` | `name(name)`, `string("SearchPosts")`; returns `Ljava/lang/String;` |
| `SearchCommentsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:54` | `name(name)`, `string("SearchComments")`; returns `Ljava/lang/String;` |
| `SavedPostsFeedSduiFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:61` | `name(name)`, `string("SavedPostsFeedSdui")`; returns `Ljava/lang/String;` |
| `SavedCommentsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:68` | `name(name)`, `string("SavedComments")`; returns `Ljava/lang/String;` |
| `UpvotedPostsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:75` | `name(name)`, `string("UpvotedPosts")`; returns `Ljava/lang/String;` |
| `DownvotedPostsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:82` | `name(name)`, `string("DownvotedPosts")`; returns `Ljava/lang/String;` |
| `HiddenPostsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:89` | `name(name)`, `string("HiddenPosts")`; returns `Ljava/lang/String;` |
| `SavedCommentMetadataRowFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:107` | `string("saved_comment_metadata_row")`; returns `V` |
| `SavedCommentSectionFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:120` | `string("saved_comment_section_layout")` |
| `CreditBarFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:128` | `string("Credit Bar")`; returns `V` |
| `FeedCreditBarWrapperFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:147` | `field(Lcom/reddit/feeds/impl/ui/converters/FeedCreditBarSurface;:Profile)`, `field(Lcom/reddit/ui/compose/ds/CreditBarActionPlacement;:Trailing)`; returns `V` |
| `CreditBarModerationTintFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:157` | returns `J` |
| `FeedOptionsViewModelInitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:164` | `class(Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetViewModel;)`, `name(<init>)`; returns `V` |
| `FeedTapFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:175` | `field(Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetViewModel;)`, `field(Lcom/reddit/listing/model/sort/SortType;:BEST)`, `field(Lcom/reddit/listing/model/sort/SortType;:HOT)`, `field(Lcom/reddit/listing/model/sort/SortType;:NEW)`, `field(Lcom/reddit/listing/common/ListingViewMode;:CARD)`; returns `Ljava/lang/Object;` |
| `MetadataCellMapperFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/Fingerprints.kt:194` | `field(Lcom/reddit/feeds/model/PostMetadataModActionIndicator;:PINNED)`, `field(Lcom/reddit/feeds/model/PostMetadataModActionIndicator;:LOCKED)`, `field(Lcom/reddit/feeds/model/PostMetadataModActionIndicator;:REMOVED)` |
| `HeaderStateToStringFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/JoinButtons.kt:23` | `name(toString)`, `string("SubredditHeaderState(displayName=")`, `string(", showJoinButton=")`; returns `Ljava/lang/String;` |
| `JoinButtonStateFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/JoinButtons.kt:31` | `class(Lcom/reddit/subscriptions/state/SubscriptionViewModel$viewState$1$1$1;)`, `name(invokeSuspend)`, `call(kotlin.jvm.internal.Intrinsics.areEqual)`, `field(Lcom/reddit/subscriptions/JoinButtonState;:GONE)` |
| `constructor` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/JoinButtons.kt:66` | `name(<init>)` |
| `EntitiesTabInitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:55` | `name(<init>)`, `field(Lcom/reddit/profile/analytics/ProfileAnalyticsConstants$PaneName;:PROFILE_ENTITIES_TAB)`; returns `V` |
| `AboutTabClinitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:64` | `name(<clinit>)`, `field(Lcom/reddit/profile/analytics/ProfileAnalyticsConstants$PaneName;:PROFILE_ABOUT_TAB)`; returns `V` |
| `PagerUiModelToStringFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:72` | `name(toString)`, `string("ProfileScreenPagerUiModel(username=")`, `string(", tabTypes=")`; returns `Ljava/lang/String;` |
| `HistorySortHeaderFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:82` | `string("history_sort_header")` |
| `HistoryScreenComposeFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:86` | `string("history_screen_surface")`, `field(Lcom/reddit/feeds/history/impl/screen/HistoryFeedScreen;)` |
| `baseInitMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:130` | `name(<init>)`; returns `V` |
| `equalsMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:179` | `name(equals)`; returns `Z` |
| `hashMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:211` | `name(hashCode)`; returns `I` |
| `keyMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:278` | `call(java.util.List.get)`, `call(kotlin.jvm.internal.Reflection.getOrCreateKotlinClass)` |
| `pagerMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:313` | `call(<init>)`, `call(com.reddit.ui.compose.pager.a.a)` |
| `match` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:391` | `class(Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel$subscribeGenerateLoadedState$profilePagerFlow$1;)`, `name(invokeSuspend)`, `call(Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel;)`; returns `Ljava/lang/Object;` |
| `match` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:446` | `class(Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel$generateProfilePagerUiModel$1;)`; returns `Lcom/reddit/screen/BaseScreen;` |
| `historyCtorMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:471` | `class(Lcom/reddit/feeds/history/impl/screen/HistoryFeedScreen;)`, `name(<init>)`; returns `V` |
| `sortProviderMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:562` | `field(Lcom/reddit/listing/common/ListingType;:HISTORY)` |
| `factoryMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:596` | `call(<init>)` |
| `componentClass` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:614` | `name(<init>)` |
| `classDef` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/OwnProfileTabs.kt:806` | `name(<init>)` |
| `PostDetailArgsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/PostVisits.kt:27` | `name(toString)`, `string("PostDetailScreenArguments(analyticsScreenData=")`, `string(", linkKindWithId=")`, `string(", promoted=")` |
| `PostDetailVisibilityFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/PostVisits.kt:32` | `class(Lcom/reddit/postdetail/refactor/events/handlers/PostDetailScreenVisibilityChangedEventHandler;)`, `name(handleEvent)`, `call(java.util.concurrent.atomic.AtomicBoolean.compareAndSet)`, `field(Ljava/util/concurrent/atomic/AtomicBoolean;)` |
| `FbpOnCreateFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/PostVisits.kt:48` | `class(Lcom/reddit/fullbleedplayer/common/FbpActivity;)`, `name(onCreate)`, `string("fbp_background_playback_owner_id")` |
| `FbpImagePromotedFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/PostVisits.kt:59` | `class(Lcom/reddit/fullbleedplayer/common/FbpActivityImageParams;)`; returns `Z` |
| `FbpVideoPromotedFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/PostVisits.kt:65` | `class(Lcom/reddit/fullbleedplayer/common/FbpActivityVideoParams;)`, `name(toString)`, `string(", promoted=")` |
| `CommunityRouteFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileCommunityRoute.kt:13` | returns `V` |
| `ProfileDetailsScreenInitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:31` | `class(Lcom/reddit/profile/ui/screens/detail/ProfileDetailsScreen;)`, `name(<init>)`; returns `V` |
| `OnProfileSearchClickFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:38` | `class(Lcom/reddit/profile/model/detailspage/handler/OnSearchClickEventHandler$handleEvent$2$1;)`, `name(invokeSuspend)`, `field(this$0)`, `field($model)`, `field(Ljava/lang/String;)` |
| `OnTabSwitchedFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:49` | `name(toString)`, `string("OnTabSwitched(tab=")` |
| `PreservedTabInitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:54` | `name(<init>)`, `string("unknown")`, `string("ai_search")`, `field(Lcom/reddit/search/combined/ui/TypeaheadResultsScreenArgs;:Lcom/reddit/search/domain/model/RefinementOrigin;)`, `field(Lcom/reddit/search/domain/model/RefinementOrigin;:Ljava/lang/String;)` |
| `handlerClass` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:92` | `name(<init>)` |
| `tabClass` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:98` | `name(<init>)` |
| `flowMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:102` | `field(Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel;)` |
| `vmFlowDef` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:113` | `class(Lcom/reddit/profile/viewmodel/ProfileDetailsViewModel;)`, `name(<init>)` |
| `stateArgsField` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:167` | `name(<init>)` |
| `argsClass` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:169` | `class(Lcom/reddit/search/combined/ui/TypeaheadResultsScreenArgs;)`, `name(<init>)` |
| `refinementPaneDef` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:174` | `class(Lcom/reddit/search/domain/model/RefinementOrigin;)`, `name(<init>)` |
| `resolveMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:209` | `field(Ljava/lang/String;)`, `field(Lcom/reddit/search/domain/model/TypeaheadQueryMode;:SEARCH)`; returns `Ljava/lang/String;` |
| `ExpandedSearchFieldFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/QuerylessSearch.kt:36` | `string("expanded_search_field")`, `call(com.reddit.search.domain.model.TypeaheadQueryMode.isAiMode)`, `call(<init>)`; returns `Ljava/lang/Object;` |
| `SearchFieldComposableFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/QuerylessSearch.kt:50` | `field(Lcom/reddit/ui/compose/ds/SearchFieldAppearance;:Secondary:Lcom/reddit/ui/compose/ds/SearchFieldAppearance;)`; returns `V` |
| `SearchFieldSubmitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/QuerylessSearch.kt:80` | `call(Lkotlin/text/StringsKt;)`, `call(com.reddit.domain.model.search.Query.isScoped)`, `field(Lcom/reddit/typeahead/TypeaheadResultsScreen;)`; returns `V` |
| `ExpandedSearchSubmitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/QuerylessSearch.kt:99` | `call(Lkotlin/text/StringsKt;)`, `call(com.reddit.search.domain.model.TypeaheadQueryMode.isAiMode)`, `field(Lcom/reddit/typeahead/TypeaheadResultsScreen;)`; returns `Ljava/lang/Object;` |
| `QuerySubmittedFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/QuerylessSearch.kt:124` | `class(Lcom/reddit/typeahead/ui/dynamictypeahead/DynamicTypeaheadViewModel;)`, `call(com.reddit.domain.model.search.Query.isScoped)`, `call(Lcom/reddit/domain/model/search/Query;)` |
| `getLinkId` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/RecoveryBadges.kt:218` | `name(getLinkId)`; returns `Ljava/lang/String;` |
| `constructors` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/RecoveryIndicators.kt:27` | `name(<init>)`, `field(Ljava/util/List;)` |
| `SearchCacheKeyFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/SearchCacheBypass.kt:17` | `string("operationId")`, `string("variables")`; returns `Ljava/lang/String;` |
| `executeMatch` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/SearchCacheBypass.kt:34` | `op(MOVE_RESULT_OBJECT)`; returns `Ljava/lang/Object;` |
| `AutoScrollerCoroutineInitFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/SearchTabSnap.kt:28` | `class(Lcom/reddit/ui/compose/ds/HugContentsLayoutAutoScroller$onLaidOut$1;)`, `name(<init>)`; returns `V` |
| `AutoScrollerAnimateCallFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/SearchTabSnap.kt:34` | `class(Lcom/reddit/ui/compose/ds/HugContentsLayoutAutoScroller$onLaidOut$1;)`, `name(invokeSuspend)` |
| `invokeSuspend` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/SearchTabSnap.kt:64` | `class(Lcom/reddit/ui/compose/ds/HugContentsLayoutAutoScroller$onLaidOut$1;)`, `name(invokeSuspend)`, `field(F)`, `field(F)` |
| `scrollValueLookup` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/SearchTabSnap.kt:121` | `op(CHECK_CAST)`; returns `Ljava/lang/Object;` |
| `setIntValueMethod` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/SearchTabSnap.kt:135` | returns `V` |
| `placement` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/SearchTabSnap.kt:240` | `call(kotlin.jvm.internal.Intrinsics.areEqual)`, `call(com.reddit.ui.compose.ds.HugContentsLayoutAutoScroller$onLaidOut$1.<init>)`, `field(Ljava/lang/Object;)`, `field(Ljava/lang/Object;)`; returns `Ljava/lang/Object;` |

### Hooks & extension bridges (from Kotlin)

| Fingerprint | Source | Extension calls |
|---|---|---|
| `PostDetailVisibilityFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/PostVisits.kt:145` | `SignedOutEntry.postVisited(Ljava/lang/Object;)V` |
| `FbpOnCreateFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/PostVisits.kt:200` | `SignedOutEntry.mediaPostVisited(Ljava/lang/Object;)V` |
| `OnProfileSearchClickFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/ProfileSearchTab.kt:149` | `ProfileSearchTab.onProfileSearchClick(Ljava/lang/Object;Ljava/lang/String;)V` |
| `QuerySubmittedFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/QuerylessSearch.kt:205` | — |
| `HistoryClearFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/RecoveryPatch.kt:38` | `SignedOutEntry.historyCleared(Ljava/lang/Object;)V` |
| `HistoryReadFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/RecoveryPatch.kt:47` | `SignedOutEntry.historyRead(Ljava/lang/Object;Ljava/util/Collection;)V` |
| `RecentIdsFingerprint` | `patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/RecoveryPatch.kt:64` | `SignedOutEntry.readRecent(Ljava/lang/Object;)V` |
<!-- code-ref:end -->
