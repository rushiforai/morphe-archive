# Reddit — Removal Detection

- **Status:** `brief`
- **Updated:** `2026-12-09`
- **App:** `com.reddit.frontpage`
- **Summary:** Detect silently removed posts and comments by comparing your signed-in view with the public signed-out view, shown in a Removed list and badges.
- **Reference:** Reddit Tweaks P2 Removal detection
- **Patch(es):** not started
- **Compatibility:** not pinned yet

## Brief

- **First slice:** Periodic comparison of recent user posts/comments between signed-in and public signed-out views (S4), reporting only positive evidence in a profile Removed list and card badges.
- **Then:** Optional removal notifications (1/run, off by default), older-history sweeps, Removed-list search, and optional AutoModerator timing classification (depends on P1 ADR).
- **Reference pacing:** Recent pages >=15 min apart (follow-ups at +2 min and +60 min after posting), <=40 req/hr/account, 30 min → 4 hr backoff on 403/429, freshness TTL 1 h (<7 d) / 7 d (<90 d) / 30 d (older).
- **App & Morphe:** App shows only some moderator notices (`comment_removed_by_category_*`), no shadow-removal detection.
- **Open:** Requires an accepted ADR for background work, signed-out request path (S4), and battery/traffic budget.
