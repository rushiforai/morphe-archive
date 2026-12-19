# Reddit Feature Spec — Reference Guide

Loaded on demand by [Reddit feature spec](../SKILL.md) when drafting or reviewing Part A of a Reddit spec.

## Context Budget: Reading `../redditchat` Narrowly

The extension's docs are large (`docs/FEATURE-MAP.md` is >20 KB; specs run 100–160 dense lines). Never read them whole:

1. **Our side first:** `npm run brief <feature>`, `docs/apps/reddit/README.md`, `docs/specs/reddit-<feature>.md`, and Reddit ADRs (`npm run docs:find -- reddit --kind decision`).
2. **Their feature-map row only:** `grep -n "<Area>" ../redditchat/docs/FEATURE-MAP.md | cut -c1-600`.
3. **User-facing summary:** `grep -n "^## " ../redditchat/README.md`, then read only that section.
4. **Their spec(s):** Read behaviour, rules, edge cases, limits, and defaults. Skip IndexedDB migrations, DOM selectors, workers, and message passing.
5. **Source code:** Only to settle an open default/limit/ordering question. Note the rule in your own words; never copy code.

## Distil: Product vs. Web Mechanism

| Keep (product) | Drop or translate (web mechanism) |
|---|---|
| What the user can do, see, and rely on | DOM injection, shadow roots, MutationObservers, CSS selectors |
| Defaults, ordering, limits, empty/loading/error states | IndexedDB layout, migrations, worker/broker messaging |
| Edge cases: edits, deletions, accounts, offline, huge histories | `chrome.*` storage, cookies, tabs, popup UI |
| Privacy promises: local-only data, per-account separation, deletion | Tab-lifecycle workarounds, page-script bridges |
| Protocol facts: endpoints, parameters, server limits | Request interception and page-fetch hooks |
| Philosophy behind the choices | Floating web panels, hover states |

Shared protocol facts belong in `docs/apps/reddit/README.md` (or a dossier part), not repeated in each spec.

## Native Integration Criteria

- **Entry point:** Extend an existing Android Reddit surface (top app bar action, overflow menu, long-press menu, settings row, tab) over adding a new one.
- **Native components:** Reuse Reddit's own search field, list rows, bottom sheets, chips, and empty states (confirmed by resource name). No web lookalikes.
- **Navigation & state:** Specify Back behaviour and what survives rotation, process death, and account switches.
- **Theme & accessibility:** Light/dark themes, font scale, TalkBack labels, 48 dp touch targets.
- **Settings:** Off until turned on (unless harmless & on by default in reference). Note patch-time option vs runtime setting (runtime settings depend on Reddit settings home `T-009`).
- **Coexistence:** Check Morphe's overlapping Reddit patches (`docs/apps/reddit/backlog.md`). Spec only the gap and state how both coexist (S7).

## Quality Bar

- A reader who has never seen the extension understands the feature and why it is good from Part A alone.
- Every behaviour is user-observable; zero DOM, IndexedDB, `chrome.*`, worker, or CSS vocabulary remains.
- Every UI choice names an existing app surface/component or is marked **to confirm**.
- Privacy/data rules state what is stored, where, per-account isolation, deletion, and network use.
- Adaptation table explains every drop; Morphe overlap is explicit.
- Open choices are ADRs, not buried prose; acceptance checks (`X1…`) are testable at L3.
