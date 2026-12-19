# Reddit — Backlog, Shared Infrastructure & Excluded Features

- **Parent:** [README](README.md)
- **Updated:** `2026-12-12`
- **Verified:** `2026.49.0`
- **Summary:** Shared Reddit infrastructure (S1–S4), parked lower-priority feature ideas (ranks 9–16), and features intentionally excluded because Reddit or Morphe already covers them.

Child part of [Reddit](README.md). Check [Not in the backlog](#not-in-the-backlog) before speccing any Reddit Tweaks feature so we never duplicate Reddit or Morphe.

## Shared infrastructure

| ID | What | Needed by | Notes |
|---|---|---|---|
| S1 | Settings home for Tweakbox options | everything | Morphe adds a "Morphe" row in Settings (`2026.30.0+`). Decide own row vs joining (`T-009`) |
| S2 | Local per-account store (user-visible & deletable) | C1, K1, F1, P2, P3 | One shared design before K1 spec is accepted |
| S3 | Export/import of settings & mute rules | F1 | Later (also RES rule import) |
| S4 | Signed-out request path | P2 | Public vs signed-in comparison; paced budget in P2 spec |

## Parked feature ideas (ranks 9–16)

Promote any row to `docs/specs/reddit-<feature>.md` once higher-ranked patches ship.

- **9 · V1 Video & sound control** (3 / M): volume memory (never auto-unmute or unmute at 0), sound-on-direct-open, hold right 40% (~350 ms) for 2×, tap action, loop policy (all/never/<30 s), keep position feed→post. Defaults = Reddit's behaviour. Confirm volume memory (`T-010`).
- **10 · P3 Extended viewed history** (3 / M–L): record full post opens per account beyond Reddit's ~10-item cap (limits 100–5,000/unlimited), optional NSFW (off by default), date/type/community filters. Shares S2 store. Confirm native History injection vs own list (`T-010`).
- **11 · A2 Bulk redaction** (3 / L): filter old posts/comments (type, age, communities, min score), mandatory preview + typed confirmation, JSON backup, 1.1 s pacing, stop after 3 failures, optional overwrite-before-delete. Destructive; requires safeguards ADR.
- **12 · P6 Advanced search syntax** (3 / L, slice S–M): rewrite `r/`, `u/`, `site:`, `flair:`, phrases, uppercase `AND`/`OR`/`NOT` into Reddit server syntax first; reject unsupported fields visibly; defer local result filtering.
- **13 · K2 Comment navigation gaps** (2 / S): back-to-top, previous top-level & next sibling jumps (left/right), highlight own comments. All off by default. Confirm native jump button (`T-010`).
- **14 · F4 Stop auto-translation** (2 / S–M): force original language everywhere if native toggle (`auto_translate_label`) leaks translated feed/search titles (`T-010`).
- **15 · F2 Feed filter gaps** (2 / M): multi post-type filter, community/custom-feed filters, profile date/community filter; pause pagination after 2 empty pages with "Load more". Revisit after F1.
- **16 · A3 Raffles** (1 / M): random commenter picker with eligibility rules. Niche; park unless requested.

## Not in the backlog

Excluded on purpose (re-check Morphe rows at each milestone; last checked `2026-12-09` against Morphe `49488bb` and Reddit `2026.49.0`).

| ID | Feature | Why excluded |
|---|---|---|
| F3 | Clean shared links | Morphe `Sanitize sharing links` |
| F5 | Keep your place on Back | Morphe `Keep feed position` & `Disable refresh on back` |
| F8 | Single post-type, flair & post title/body keyword filters | Morphe `Content type filter`, `Flair filters`, `Keyword filters` (gaps are F1/F2) |
| K3 | Threadlines, collapse all/AutoMod/bots, remember collapsed, copy text | Morphe covers all five |
| V2 | Media & gallery downloads | Native app + Morphe `Download all from gallery` / `Download location` |
| V4 | Playback speed, default quality, PiP, background play | Morphe covers all four |
| V5 | Autoplay modes for video/GIF | Native app settings |
| P7 | Hidden profile activity | Morphe `Search hidden profiles` |
| A1 | Account switcher, anonymous browsing | Native app |
| F9 | Mute community, block user, blur NSFW | Native app (F1 adds only lighter/missing rules) |
| C2 | Chat startup/scroll fixes, room header pop-out | Web tab lifecycle only |
| F6 | Mobile web header, "Open in app", smooth scroll, scrollbar, Recent Posts column | Web-only |
| V3 | Visual similarity search, embed controls, paused-frame search | Third-party index / iframes; low fit |
| F7 | Awaiting-approval filter | Native mod queue / third-party archive |
| P8 | Blocked profiles; banned/private community archives | Circumvents privacy choices; won't do |
| K4 | Unlock Premium "Highlight new comments" | Paid perk unlock; K1 builds local version instead |
