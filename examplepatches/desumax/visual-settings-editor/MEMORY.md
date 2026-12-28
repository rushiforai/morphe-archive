# Project memory

Essential context for anyone (person or agent) picking up work on the visual settings editor. Read this first, then the
notes for your task. Keep entries short and current: replace stale lines, don't append history.

## What this is
An alternative front end for Morphe's YouTube settings: one optional patch ("Visual settings editor") that shows every
setting with a live preview and Off / On comparison stories. The same web editor runs on the web (`editor/web`) and inside
the app in a WebView (`editor/app`, native side in `extensions/` and `patches/`). Settings are read live from the installed
Morphe build; the editor only adds preview hints.

## Notes
| File | What it holds |
| --- | --- |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Web editor structure, component boundaries, dependencies; links [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) (native patch) |
| [STATUS.md](STATUS.md) | Current work per thread, verified results, blockers, thread lifecycle events |
| [DECISIONS.md](DECISIONS.md) | Standing decisions and why |
| [FAILED_APPROACHES.md](FAILED_APPROACHES.md) | What was tried and failed, evidence, cause, back to Nov 24 (backfilled). Check before retrying |
| [OPTIMIZATION_LEDGER.md](OPTIMIZATION_LEDGER.md) | Every speed bottleneck investigated: baseline, cause, evidence, result, look, decision; current priorities. Read before and update during any speed work |
| [ROADMAP.md](ROADMAP.md) | Pending tasks, priorities, dependencies |
| [HANDOFF.md](HANDOFF.md) | Per-thread handoffs: goal, progress, files, tests, next action |
| [editor/CLAUDE.md](editor/CLAUDE.md) | Working rules for the editor (regression checks, publishing, commit subjects) |
| [editor/tools/regress/README.md](editor/tools/regress/README.md) | How the regression suite runs |
| [docs/GLASS.md](docs/GLASS.md), [docs/COMPATIBILITY.md](docs/COMPATIBILITY.md) | Glass design; Morphe/YouTube version support |

## Working rules in one place
- Every reported bug gets a regression check that fails on the old code and passes on the fix (`editor/CLAUDE.md`).
- A story draws YouTube's bars and buttons through the kit (`part7`, `barNow`, `pb7`, `sb7`), so they follow the
  settings already changed; a part and its settings are named once in `editor/web/js/parts.js` (`PARTS`); the engine's
  `follow.js` stops a story that does not (ARCHITECTURE.md "Parts that follow the settings").
- Fix the whole class through shared code; never change what wasn't asked for.
- Read the setting's Morphe patch and extension code before drawing or fixing its story.
- After editing ES modules: `node tools/esm/convert.js`; CI runs `convert.js --check`, `waits.js --check`, `xref.js --check`.
- Releases are cut only by the release thread. Long test runs and anything needing the maintainer's machine or phone run
  there, headless (nothing in the foreground).
- Thread lifecycle: 300k context per thread. Record the first compaction in STATUS.md; near 300k again (~270k), update
  HANDOFF.md, warn, and recommend a fresh thread with a paste-ready opening message.
