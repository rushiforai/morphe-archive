# Handoffs

One section per thread. Update it before a thread ends or nears its context limit.

## "Bug fixing (Dec 11)" (current)
- **Goal:** the maintainer's reported items round by round, each with a regression check, and an updated preview
  published after every round.
- **Progress:** see STATUS.md. Files this round: `stories/version.js` (`TEMPLATE_CUSTOM`, `templatePicks`),
  `list-controls.js`, `list-dialogs.js` (Custom glide), `press.js`, `list-changes.js`, `stories/section-order.js`
  (`duoLabel` "Custom"), `catalogue.json`, `checks/08.js`; private engine `livefilm.js` / `livefilm.py`.
- **Next action:** wait for the maintainer's next reported items and the Comment font color re-review.

## "Bug fixing (Dec 10)" → next bug-fixing thread
- **Goal:** fix the maintainer's reported items round by round, each with a regression check; keep the New tab review
  moving (draw, film, apply verdicts).
- **Progress:** see STATUS.md. Branch `claude/project-thread-b8x2ef` is pushed and green on the subsets above.
- **Files touched most:** `editor/web/js/select.js`, `stories/*.js`, `stories/section-order.js`, `scenes/ambient.js`,
  `core.js` (`REDESIGN_OMITS`), `boot.js`, `catalogue.json` (`newSince`), `tools/regress/checks/05.js`, `08.js`.
- **Tests:** `cd editor && NODE_PATH=$(npm root -g) node tools/regress/regress.js --only <substr>`; prove a new check fails
  on old code with `git worktree add /tmp/oldwt HEAD`, copy the check file in, run, remove the worktree.
- **Failed attempts:** FAILED_APPROACHES.md (2026-12-11 entries).
- **Next action:** wait for the Discord templates decision and the review of the 11 refilmed stories, then apply them
  (approved keys move to `newSince.reviewed`). The maintainer chose "Pickers plus Custom" for Discord's Details / State
  templates on Dec 11: build them (ROADMAP item 2).
- **Why the handoff:** this thread reached its second context compaction on Dec 11, so work continues in a fresh thread.
  Start by reading MEMORY.md, editor/CLAUDE.md, this file, STATUS.md, ROADMAP.md and the FAILED_APPROACHES.md entries
  for the area you touch.

## Past handoffs (backfilled)
- **Nov 28 → Nov 29, main menu flash:** six phone rounds fixed real leftovers but not the flash; the next round recorded
  with debug off, found the compositor cause and fixed it (see FAILED_APPROACHES.md, 2026-11-29).
- **Dec 10 16:22, previous bug-fixing thread → "Bug fixing (Dec 10)":** moved for context. Handed over: drawn New tab
  stories not yet in a preview, an untested Ambient stories draft, Discord and settings-search stories still to draw, then
  the every-New-key check, a preview and a review page. All done in the Dec 10 rounds.
