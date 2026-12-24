# Reddit — Restore Deleted Content

- **Status:** `in-progress`
- **Updated:** `2026-12-22`
- **Verified:** `2026.50.0`
- **App:** `com.reddit.frontpage`
- **Summary:** Find public profile activity through Reddit search and optionally show archived profiles, community posts and comments in Reddit’s screens.
- **Reference:** Reddit Tweaks P1, P8 and public author search
- **Patch(es):** `Recover hidden and deleted content` (`patches/src/main/kotlin/app/tweakbox/patches/reddit/recovery/`, `patches/src/main/kotlin/app/tweakbox/patches/reddit/network/`)
- **Extension:** `extensions/reddit/src/main/java/app/tweakbox/extension/reddit/`
- **Compatibility:** `COMPATIBILITY_REDDIT`
- **Decisions:** [ADR 0019](../../decisions/0019-reddit-archive-recovery-in-native-screens.md), [ADR 0018](../../decisions/0018-reddit-settings-home.md)

# Part A — Product

## Recovery worker queue

@v2026.49.0 Overlapping PostComments work produced RejectedExecutionException on API 35. The six recovery workers now accept one extra batch of six pending tasks and retire after idle time. Under sustained load the existing timeouts and native fallback still apply. Repeat burst comparisons remain in T-019.

## 2026-12-18 follow-up

Combined build applied with validation on 2649050 and 2649001. On API 35 the native vote targets were disabled on two r/TotalKalesh cards. No vote was sent. This does not verify comment or detail controls. The live comparison exposed different accessibility nodes. Test backlog T-019 retains the remaining comparisons.

At @v2026.49.0, SearchComments uses a single post_ids filter. Match only held archive threads, scan shared link_id pages locally and return search.general.comments. Never send query text or a local cursor to Arctic Shift. At most two additional chunks are scanned per page. Check sparse matches and continuation on device.

Live recovery rechecks session answers after concurrent work, preserves richer cache entries and builds an ID-known missing template from the archive model. Live body edits retain their document and assets. Rebuilt bodies use the markdown and media converters. Archived models are locked and the feed and footer use Reddit’s voting flags. Hidden live rows keep normal voting.

Expanded post filters default on. Profile comment filters default off and use a separate Comments group in profile Feed Options, with independent date, source and community values applied on the next Comments load. The Comments feed has no separate native Feed Options sheet in this build. Archived community templates learned from rows also supply a Post flair submenu. Verify I34–I37 on device. Fixtures cover in-post paging and the late response path.

## Native integration

Use the existing [Extra features](../../decisions/0018-reddit-settings-home.md) list and Reddit's own rendered rows, SDUI cards, native Search screen, and native `Feed Options` bottom sheet. The Android profile destinations at @v2026.49.0 contain Posts, Comments, About and Saved.

**Target UX direction (updated 2026-12-15 from live testing):**
- **No custom search dialog:** Do not replace Reddit's native profile/community search with a custom `ProfileActivity` modal. Let Reddit open its own native Search screen and project recovered/archived posts and comments directly into Reddit's native search responses for hidden/curated profiles, deleted/suspended accounts, and banned/private communities.
- **Native card fidelity & post detail:** Recovered posts must match Reddit's native SDUI `CellGroup` cards (`MetadataCell`, `TitleCell`, `FlairCell`, `IndicatorsCell`, media/link cells, `PreviewTextCell`, action/metric footer). Tapping an archived post in a banned community must also open natively (reconstructing unavailable `PostsByIds` / post detail replies from Arctic Shift).
- **Compact native icons (no verbose text prefixes):** Indicate hidden/archived/removed state with native Reddit vector icons (`icon_hide`, `icon_archive`, `icon_remove`, `icon_delete`) and no `"Blocked"` / `"From Reddit search · "` / `"Recovered from the archive · "` text labels. Note from live testing: inline metadata placement (icon-only beside the post timestamp) was preferred over trailing-right placement on posts; review post vs comment icon placement before finalizing.
- **Native Feed Options.** Keep the existing sheet and view switch. See [filter layout](handoff.md#filter-layout) for grouping and [recovery handoff](handoff.md#recovery-handoff) for the current gaps.

No web overlay, external viewer or new sign-in. The profile and archive switches are independent of [Signed-Out View](../reddit-signed-out-view.md).

## Data, protocol & privacy

Only the chosen read operations may change. Filter activity on the device. Reddit owns all search navigation, tabs, filters and login. Arctic Shift receives item IDs, a queried profile name, opted-in community name and time boundaries over a separate cookie-free client after opt-in. Limit requests to 100 IDs, responses to 4 MiB and calls to 12 seconds. Respect cooldowns. Never infer an author from a neighbouring row. Archive recovery excludes admin removals and legal or age restrictions. No automatic actions on a user's behalf.

# Part B — Implementation

## Target

[Reddit Android](../../apps/reddit/README.md) @v2026.50.0 (2650001, Android 12L+) and @v2026.49.0, version codes 2649050 (Android 12L+) and 2649001 (Android 10+, arm64). Stable, separate universal and arm64 bundles.

## Parts

<!-- parts:start (generated by `npm run docs:index`; do not edit) -->
| Part | Updated | Summary |
|---|---|---|
| [Reddit — Restore Deleted Content — Interaction contract](contract.md) | 2026-12-23 | Actions, resets and acceptance checks for recovered content. |
| [Reddit — Restore Deleted Content — Recovery handoff](handoff.md) | 2026-12-23 | Recovery handoff, filter layout and earlier open items. |
| [Reddit — Restore Deleted Content — Fingerprints & hooks](hooks.md) | 2026-12-21 | Generated fingerprints and bridges for the recovery hooks. |
| [Reddit — Restore Deleted Content — Dead ends](pitfalls.md) | 2026-12-23 | Rejected approaches and version-specific constraints. |
| [Reddit — Restore Deleted Content — Search and recovery boundaries](sources.md) | 2026-12-21 | Search scoping, source precedence and pagination boundaries. |
| [Reddit — Restore Deleted Content — Verification record](verification.md) | 2026-12-21 | Device checks, patch runs and remaining verification gaps. |
<!-- parts:end -->
