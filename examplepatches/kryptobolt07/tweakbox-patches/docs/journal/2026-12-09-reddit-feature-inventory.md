# Reddit Tweaks feature inventory and impact ranking

- **Date:** `2026-12-09`
- **Scope:** `reddit`
- **Summary:** Inventoried every Reddit Tweaks feature against Morphe's 84 Reddit patches and the app's own resources, then ranked the 15 remaining gaps by impact: chat search, new comments, muting, saved search, restore, removals.
- **App version:** `2026.49.0` (`2649050`)
- **Related:** [Reddit dossier](../apps/reddit/README.md), [Reddit backlog](../apps/reddit/backlog.md), [TODO](../TODO.md), `T-008`, `T-009`, `T-010`

## Goal

Find every user-facing feature in Reddit Tweaks and drop what Morphe's Reddit bundle or the app already does. Rank the rest by impact, and turn the result into the catalog, briefs, plan and TODO.

## Method

- Seven parallel read-only research agents:
  - Five split the extension by area: chat; feeds and muting; comments and history; media; accounts, profiles and archives.
  - One covered everything else and checked completeness against all 16 rows of the extension's `docs/FEATURE-MAP.md` and its 11 README sections. No row was left without an owner.
  - One inventoried Morphe's Reddit patches from `MorpheApp/morphe-patches` at `49488bb` (2026-12-05), using each patch's name and description strings.
- The app's status comes from resource names in the `2026.49.0` `strings.xml` only. Questions that change scope are logged for a device check (`T-010`).
- Impact means reach × pain, counting only the gap left after the app and Morphe. The scale is defined in the catalog.

## Findings

**What Morphe covers** (84 user-facing Reddit patches; all but 3 are on by default):

- **Keyword filters:** case-insensitive regex on post titles and bodies, in feeds only. They never match comments, authors, domains or communities, and rules never expire.
- **Flair filters:** `community::Flair` lines, with a picker of flairs seen so far.
- **Content type filter:** one type at a time (all, videos, images, text or links), on Home and Popular only. GIFs count as videos.
- **Comments:** threadline colours (with palettes), collapse all (2026.40.0+), AutoModerator and bot collapse, remember collapsed, and copy text. There is no comment jumping, back to top or new-comment highlight.
- **Video:** speed (2026.40.0+), default quality for Wi-Fi and mobile, and PiP with background play (2026.45.0+). There is no autoplay, mute or volume memory control.
- **Downloads:** download all from a gallery (2026.44.0+), and a download folder and file-name pattern.
- **Profiles:** search of hidden profiles. Nothing shows deleted content.
- **Links:** the share-link sanitizer can also swap the domain. Links can open externally or skip redirects.
- **Not covered:** translation, history (Morphe only hides the Recently Visited shelf), chat (only the navigation-bar chat tab), and search (Morphe only hides shelves).
- **Settings:** Morphe adds a "Morphe" row to Reddit's Settings. From 2026.30.0 it is a copied Compose row; on 2026.25–29 the privacy-policy link opens it instead. An optional patch also puts it in the community sidebar. The options are runtime toggles grouped into Ads, Feed, Posts, Comments, Media, Navigation bar, General and Miscellaneous.

**What the app already has** (by resource name):

- Multiple accounts, anonymous mode, mute and hide community, block account, NSFW blur.
- Autoplay modes for video and GIF, a playback speed menu, low data mode, and downloads of images, GIFs and media.
- A capped History tab, an auto-translate toggle with "Show original", a "Comment jump button" setting and a next-comment button.
- A Premium-only "Highlight new comments" (`premium_bundle_highlight_new_comments_*`).
- Chat has no message search: its only search strings belong to New Chat's username search (`matrix_new_chat_search_*`).

**Reference facts worth keeping** (now in the briefs):

- Reddit serves about 10 History posts, with no continuation.
- Saved, Upvoted, Downvoted and Hidden listings page through about 100 items per page with an `after` cursor.
- Reverse image search needs only URL templates for public image URLs.
- Arctic Shift takes up to 100 IDs per lookup.
- Muting limits: 500 rules and 200-character patterns.
- Removal checks are budgeted at 40 requests per hour per account, with backoff from 30 minutes to 4 hours.
- Redaction writes one item every 1.1 s.

**Result:** 15 ranked features and 4 infrastructure items. 16 groups were excluded with a reason (covered by Morphe, native, web-only, or by policy).

## Dead ends

- Several extension features exist only to work around browser problems that the app doesn't have: tab lifecycle, mobile web headers, "Open in app" prompts, smooth scrolling, scrollbars, iframe embeds and mouse text selection. None of them carries over.
- Visual similarity search depends on a third-party image index and has no native analogue worth the effort.

## Decisions

- Never unlock the app's Premium "Highlight new comments". K1 builds its own local version.
- Won't do: viewing profiles that blocked you, and archives of banned or private communities. Both go around other people's privacy choices or show content that was never public.
- P1 (archive restore), P2 (removal detection) and A2 (bulk redaction) each need an ADR before their spec is accepted.

## Next

- Part A specs for K1, F1, P5 and P4 (`T-008`).
- The settings-home ADR (`T-009`).
- Device checks of the native-status questions (`T-010`).
- Chat search continues on its branch (`T-007`).
