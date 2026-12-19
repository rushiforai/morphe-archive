# Reddit — Muting Rules

- **Status:** `brief`
- **Updated:** `2026-12-09`
- **App:** `com.reddit.frontpage`
- **Summary:** Hide posts and comments by user, domain, or comment keywords with "unless" exceptions, expiry timers, quick-mute, and a muted peek row.
- **Reference:** Reddit Tweaks F1 Muting rules
- **Patch(es):** not started
- **Compatibility:** not pinned yet

## Brief

- **First slice:** One rule store with exact-username rules, domain rules (including `self.<community>`), whole-word/contains keyword rules matching comments as well as posts, per-rule "unless" exceptions, expiry (permanent / 24 h / 7 d / 30 d, pruned on load), and a rule manager in settings (S1).
- **Then:** Quick-mute from post menu (user/domain/flair) with Undo snackbar, muted comments collapsed to one line with replies, "N muted · Show" peek row, and banner on direct opens.
- **Later:** Community-scoped mutes, "never mute in" list, safe regex, RES import (S3).
- **Limits:** 500 rules, patterns <=200 chars, stop scanning after ~12,000 chars; zero scanning when disabled.
- **App & Morphe:** Coexist with Reddit's Mute community / Block user and Morphe's `Keyword filters` (post title/body regex only) and `Flair filters`; hide if either matches.
- **Open:** Decide whether flair rules add enough value (expiry/exceptions) over Morphe; settings home (`T-009`).
