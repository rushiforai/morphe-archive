# Changelog

Release notes for F4T are generated from the conventional commits between two release tags by
`scripts/generate_changelog.py`, and this file is prepended automatically by the `Publish` workflow.
Do not edit it by hand.

Commit types and the sections they land in:

| Type | Section |
| --- | --- |
| `feat` | ✨ New Features |
| `fix` | 🐛 Bug Fixes |
| `improve` | 🔧 Improvements |
| `perf` | ⚡ Performance |
| `bump` | 🚀 Updated App Support |

`chore`, `ci`, `build`, `docs`, `refactor`, `test`, `style` and `revert` are dropped. Commits that are
not conventional commits are dropped too, unless the range contains no conventional commit at all —
then they are listed under "Other Changes" so a release never has an empty body.

Scope goes in parentheses and is rendered in bold, e.g. `feat(Keyboard): Add a patch` becomes
`- **Keyboard:** Add a patch`.

## 26.12.31.0 (2026-12-31)

Range: `v26.12.15.8`..`HEAD` (21 commit(s))

### ✨ New Features

- **twitter:** add 16 locale translations and initial RTL support
- **twitter:** add native account security dialogs, prune non-essential Open-in-X routes, and surface copyable error details
- **keyboard:** support direct SecKitClient construction shape in BypassStockLimitPatch
- **twitter:** consolidate navigation, native notification/privacy/account settings, and free translation backends
- **twitter:** fix OCF attestation wiring and add XChat group avatar, admin, and invite flows
- **twitter:** add Explore sports/people, dislike, Live tab, pinned timelines, notification detail, and Shrink Grok removal
- **twitter:** add XChat DB search, scam-link checks, pin/nickname, edit, and group ops
- **keyboard:** adapt key-background anchor to host 1.10.23
- **twitter:** wire isPostHighlighted and per-tweet bookmark folder picker
- **twitter:** move to zero-UI-hook launcher and land T160 features
- **twitter:** land six-slice iteration (DM, profile backend, data layer, timeline, parser/explore, reliability)
- **twitter:** restructure patches, XChat passcode flows, swipe prefs and P0 contracts
- **twitter:** harden DM, notifications, detail list and local state
- **twitter:** wire XChat write APIs and split StockHarpyBackend

### 🐛 Bug Fixes

- **twitter:** add local MediaCodec GIF fallback with PTS pacing and lightest variant selection
- **ci:** reset release sequence when the date changes
- **ci:** ride out Maven Central 429s during plugin resolution

## 26.12.15.8 (2026-12-15)

Range: `v26.11.23.7`..`HEAD` (4 commit(s))

### ✨ New Features

- **keyboard:** add RealOS Feature Inject patch bundle

## 26.11.23.7 (2026-11-23)

Range: `v26.11.20.6`..`HEAD` (2 commit(s))

### 🐛 Bug Fixes

- **bilibili:** nop the guard's exit_group syscalls

## 26.11.20.6 (2026-11-20)

Range: `v26.11.20.5`..`HEAD` (1 commit(s))

### Other Changes

- via upload
