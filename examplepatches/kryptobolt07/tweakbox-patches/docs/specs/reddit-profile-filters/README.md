# Reddit — Profile Filters

- **Status:** `in-progress`
- **Updated:** `2026-12-23`
- **Verified:** `2026.50.0`
- **App:** `com.reddit.frontpage`
- **Summary:** Two or three filter buttons in every profile tab header, with Reddit's own sheets behind them, plus optional comment cards.
- **Reference:** none
- **Patch(es):** `Profile and list filters`, `Profile comment cards` (`patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/`)
- **Extension:** `extensions/reddit/src/main/java/app/tweakbox/extension/reddit/ActivityFilters.java`
- **Compatibility:** `COMPATIBILITY_REDDIT`
- **Decisions:** none

---

# Part A — Product

## Summary

The profile Posts tab has Reddit's **Feed Options** pill and sheet. The other profile tabs either have nothing (Comments) or a single native dropdown (Saved: Posts or Comments, History: Recent). This gives every tab the same pill and the same sheet, with filters grouped so the sheet stays short. It also adds an optional detailed layout for profile comments.

## Philosophy

- The same buttons in the same order on every tab, drawn with Reddit's own pill and opening Reddit's own Feed options sheet, never a lookalike.
- What people change often is one tap away, and the header says what is on without opening anything.
- Filters narrow what Reddit already sends; they never change Reddit's paging, cards or actions.
- Off means untouched: with **Post filters** off every tab looks exactly like Reddit.

## Behaviour

- **Must** replace the single dropdown on Saved, History, Hidden, Upvoted, Downvoted and Comments with these buttons, from the left:
  1. **What the tab shows**, always with its current value as the label:

     | Tab | Choices |
     |---|---|
     | Saved | Posts, Comments |
     | History | Recent, Upvoted, Downvoted, Hidden (Reddit's own) |
     | Comments | All comments, Hidden only, Archived only |
     | Hidden, Upvoted, Downvoted | Post type |

  2. **Subreddit**: opens the community picker directly. Icon only while off; `r/name` for one, the number for several.
  3. **Filters**: opens one flat sheet with everything else that fits the tab: Date, Post type, View (Card/Classic on History, Hidden, Upvoted and Downvoted), Author, Your vote (Saved), NSFW, Spoilers, Upvotes, Comments, Link site, Reset filters. Icon only while off, the number of filters that are on otherwise.
- **Must** keep Reddit's own Feed Options pill (sort, view, flair) on the Posts tab and add buttons 2 and 3 beside it. The filters leave Reddit's sheet there. A community's page keeps its single sheet.
- **Must** centre the buttons vertically in a `≥ 52 dp` bar (`heightIn(min = 52 dp)` so larger font scales never clip pill outlines), keep symmetric 16 dp leading and trailing margins, disable `ScrollableTabRow` auto-scroll on the Posts profile bar so pill 0 never clips off the leading edge, and move Reddit's Card/Classic toggle into the **Filters** sheet in separate-buttons mode on History, Hidden, Upvoted and Downvoted (keeping the standalone layout toggle on the bar in single-menu mode, and keeping ⋮ visible).
- **Must** let the community, author and link site pickers take several names. Rows show the community icon or the author's avatar. A community without an icon shows Reddit's default r/ icon.
- **Must** offer the same pickers for Subreddit and Author when searching a private list from the profile.
- **Must** apply the same filters to native rows, archive rows and recovered rows (`matchesNode` / `matchesRecord`).
- **Must** keep filters per account, tab and list until Reset or app restart.
- **Must** keep scanning past filtered pages in bounded steps and offer **Try again** when a step fails.
- **Should** show the communities, authors and sites the list actually holds.
- **Could** remember the last filters across restarts.

### Comment cards (optional)

- Setting **Comment style** under Extra features → Profile and Search tabs: **Compact, like Reddit** (default) or **Full, with author and votes**.
- Cards renders each profile comment to match Reddit's native Post card typography and layout: bundled feed `Roboto` font family (`roboto_regular`, `roboto_semi_bold`, `roboto_bold`, `roboto_italic`, `roboto_bold_italic`, `roboto_mono_regular`), Post-style top row (`24 dp` circular community icon, inline SemiBold `r/name` + muted `·` + regular-weight `13 sp` post title flowing up to 2 ellipsized lines with separate community/thread tap spans, optional recovery badge, and trailing `⋮` overflow button top-right opening an icon-led Post-style bottom sheet with Save/Unsave via `UpdateCommentSaveState`, Share, Copy text, Copy link, Open thread, Go to community, and Open in browser), reply context line (`author [OP] replied to parent · time` for comment replies, `author [OP] commented · time` for confirmed top-level comments, `[deleted]` when the parent is deleted/removed, or `author [OP] · time` when parent cannot be determined), full untruncated comment body (formatted markdown with clickable links, plus inline media preview when present), then Reddit's native Compose Post action bar (`VoteButtonGroup` `Small`/`Bordered` `↑ score | ↓` via `UpdateCommentVoteState`, collapsed icon-only `ContentActionButton` `Small`/`Bordered` for Reply on the left, and collapsed icon-only Share right-aligned at the end of the row). Deleted-post comments request `includeDeletedPosts: true`, fall back to permalink subreddit parsing, and prefetch missing subreddit icons via `GetSubredditListByIds`.
- The body, media and action row start where the title does, past the community icon. The views row keeps Reddit's own left edge.
- The gap between the reply line and the body is larger than the gap between the title and the reply line.
- A tap anywhere on the card that is not a button, link or community name opens the comment.
- Reddit's share sheet shows its own Save or Unsave for the comment, as it does for posts.
- Own comments keep Reddit's native view count and **"See More Insights"** row (`CommentStatsSection`) seamlessly below the action bar above Reddit's feed divider; other profiles have no insights row.
- Saved → Comments shows the same cards, with **Unsave** in `⋮`. Reddit has no lookup for the parent of someone else's saved comment, so the reply line there is `author · time` unless the parent is already known. Switching back to **Reddit** restores Reddit's compact comment row on next bind.

## Native integration

`ProfileTabMenus` builds tab sheets and their selected header choices. `ProfileFilterRows` supplies shared rows. `ProfileFilterSelection` mutates the chosen scope and leaves reloads to `ActivityFilters`. ActivityMatching classifies and filters rows. ProfileSort maps native and archive sort choices. CommentMutations shares transport for explicit Save and Vote actions. `CommentEnrichment` shares one deadline across lookups. `CommentProjection` merges the data. The detailed view and actions use the same `CommentCardModel`. `CommentOverflow` builds actions. The patch installs the filter face, scroll strip, bar styling, action bar and share sheet from separate hook files.

| Concern | Decision |
|---|---|
| Entry point(s) | Reddit's Feed Options pill composable, drawn in place of the native sort or saved dropdown button. |
| Native components reused | Reddit's Feed options bottom sheet, its menus, submenus, check marks, icons and back arrow; Reddit's post card pieces for detailed comments. |
| Navigation & state | Sheet over the tab; Back walks submenus then closes; list scroll resets only on apply. |
| Theming & accessibility | Reddit's own tokens; pill and rows keep Reddit's labels and 48 dp targets. |
| Settings | Extra features → Post filters and Comment filters (both start on). Extra features → Profile and Search tabs → Comment style: Compact, like Reddit (default) or Full, with author and votes. |

## Data, protocol & privacy

Filters run on Reddit's own replies for the signed-in account, in memory. Extra pages use the same Reddit query with the next cursor. Detailed comments enriches profile comment pages with Reddit's own `LiveCommentsByIds`, `PostsByIds` and `SearchComments` operations, and sends votes via `UpdateCommentVoteState`. Nothing is sent to the archive or any third party.

## Verification

After the split, 345 Reddit tests passed. All 13 default patches validated on 2026.50.0 and 2026.49.0. Saved screens use typed field reads, the pager uses its tab cast, and comment actions use typed Compose signatures and coroutine constructors. Earlier device checks below predate the split.

- **2026-12-23:** I26 and I27 on API 35, 2026.50.0 `20261223-194550-dOB6Sc` and 2026.49.0 `20261223-195055-6B02YI`. I28 by unit test only. Classes verified on 2026.50.0 and both 2026.49.0 builds.
- **L1 (Unit tests & build):** `./gradlew check buildAndroid` passed (unit tests including `FeedFilterTest`, `FilterPillsTest`, `FeedControlsTest`, `ListFiltersTest`, `HistoryFiltersTest`, `HistoryAutoRefreshTest`, `DetailedCommentsTest` and `InstalledPatchesTest`).
- **L2 (Patch & fingerprint validation):** All 13 default-on patches applied and validated cleanly on `2026.50.0` (`20261221-175217-p69ZSf`, installed on `emulator-5554`) and `2026.49.0-2649001` (`20261221-175234-FQ7ovZ`).
- **L3 (Device checks):**
  - Comments sort reload (`I02`, `I03`): visually verified on `emulator-5554` (`2026.50.0`, `20261221-175217-p69ZSf`) switching `New` → `Top · All time`; Reddit's pull-to-refresh Snoo indicator drops cleanly below the 52 dp filter strip and divider (matching Posts) instead of colliding with or hiding behind the filter pills.
  - Comment cards (`I12`): visually verified on `emulator-5566` / `emulator-5554` (`2026.50.0`) with bundled feed `Roboto` typography, circular community icon beside inline `r/Subreddit • title`, native Compose `VoteButtonGroup` (`↑ score | ↓`), collapsed Reply/Share pills, top-right `⋮`, and Reddit's native own-comment views + `"See More Insights"` row above the feed divider.
  - Remaining `I01–I18` checks: pending full pass across History/Saved/other-profile tabs and `2026.49.0` runtime.

## Parts

<!-- parts:start (generated by `npm run docs:index`; do not edit) -->
| Part | Updated | Summary |
|---|---|---|
| [Reddit — Profile Filters — Interaction contract](contract.md) | 2026-12-23 | Interaction contract for profile filters and detailed comments. |
| [Reddit — Profile Filters — Shared recovery patch anchors](hooks.md) | 2026-12-21 | Shared recovery patch anchors for profile filters and detailed comments. |
<!-- parts:end -->
