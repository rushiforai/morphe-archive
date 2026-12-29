# regress

One check per bug that was reported, so a fixed bug that comes back fails here before it reaches a
test release (Max, Nov 24). The animation and layout rules live in `tools/animcheck` (probe.js); these
are the behaviours a frame check can't see: scrolling, menus, gestures, dialogs, search.

```sh
node tools/regress/regress.js              # every check, on web/ and the App view build
node tools/regress/regress.js --only menu  # checks whose name contains "menu" (a,b: either)
```

It builds the site the way the preview is published (web/ plus `app/build_app_view.py`), serves it,
and exits 1 when a check fails. GitHub Actions runs it, and the animation check, on every push that
touches the editor (`.github/workflows/editor-checks.yml`).

The checks live in `checks/NN.js`, in the order they were written (`--shard i/n` takes one of n
parts of about equal length, by the seconds in `times.json`); `regress.js` only runs them, and `harness.js` holds what they share (`open`,
`ok`, `sleep`, and `h.BASE` / `h.browser`, set once the site is served). `split.js` moved them there
from regress.js; run it again on a branch that still added checks to regress.js's own list.

## Adding a check

For every bug Max reports: add a check at the end of the last `checks/NN.js` (start a new file after
about 46), named after what must stay true, with the date and words of
the report in `report`. Run it on the code that had the bug (a `git worktree` of the commit before the
fix, with tools/regress copied in) and confirm it fails there and passes on the fix. A check that never
failed on the old code guards nothing; say so in a comment when the original bug depended on timing a
headless browser doesn't reproduce.
