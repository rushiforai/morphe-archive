# esm

Scripts for the ES modules refactor (plan: https://claude.ai/artifact/LYeTj16WjiyGR1LWeTvbA1). Each
mechanical step is a script, so it can be replayed on a newer commit instead of rebased.

| Script | What it does |
| --- | --- |
| `xref.js` | Parses every editor script (acorn via espree, eslint-scope) and lists the top-level names each one declares and which other scripts read or write them. `--check` exits 1 if any name is written from another file. `--name n` shows one name. |
| `convert.js` | Phase 2. Writes the generated parts of every file: the imports at the top (the first one is the file that ran before it, so the files still run in their old order; then the names it uses from other files) and, at the end, `export { ... }` for the names other files use and `expose(...)`, which keeps every top-level name reachable from the window, as globals were (the checks, the console and the device tools use them; web/js/env.js). `--check` exits 1 if a file's generated parts are out of date (CI). Run it after a change that makes a file use a name from another file. |
| `split.js` | Phases 3 and 4, pure moves in the old order: scenes.js becomes `web/js/scenes/` (one file per screen), scenarios.js and scenario-kit.js become `web/js/stories/` and demos.js `web/js/demos/` (by topic), and `$`, `paint()` and `textSwap` move from list.js to `web/js/dom.js`. Names that a moved piece now writes in another file get setters (seams.js, run again). Phase 11 (Dec 8): list.js keeps its first part and the rest becomes `web/js/list-*.js`; stories/screens.js and stories/playback.js split the same way. It updates web/index.html and runs convert.js; run seams.js and convert.js after it. Running it again changes nothing. |
| `navstate.js` | Phase 8. The App view's navigation is one state in `app/nav.js` (the menu, a screen, the growths, the Back swipes and slides, the editor leaving) with one table of what each input does in each state. Exits 1 when another file writes one of the navigation's `<html>` classes, or when the table misses a state, an input or a verb (CI). |
| `waits.js` | Phase 9. Every plain timer in the editor is listed with what it is (a deliberate pause, a net under an end signal, the next task, or a wait for a CSS motion by its length); exits 1 when a new one is not listed (CI). Motions are waited for with `motion.done` / `motion.transition` (web/js/motion.js), and a story's or a demo's timers go on its clock track, which is a lifetime. |
| `seams.js` | Phase 1. Gives every name written from another file a setter in its owner (`setSelected(v)`; `mode` gets `setModeValue`, since `setMode` exists) and makes the writers call it; the app's replacements of `setPicker`, `openResult` and `classicParentsOk` go through `override()` (web/js/hooks.js); `INAPP` and `adaptCatalogue` move to web/js/env.js. Running it again changes nothing. |

The file order is read from web/index.html (xref.js), so a new file only needs its line there.

How the page loads since Phase 2: web/index.html loads `js/boot.js` as a module and lists the other
files as `modulepreload` links, so they download in parallel (and the page's markup stays as it was:
one tag per line where each script was). In the app, `app/build_app_web.py` makes `app-post.js` the
entry; it imports `app-pre.js`, then `boot.js`. A module runs after everything it imports, depth first,
and every file imports the one before it first, so the files run env, hooks, core, ... tutorial,
(app-pre,) boot, (app-post,) exactly as the classic scripts did. The App view's stand-in for the app
(`build_app_view.py`) is a classic script that now runs before all of them; it says `preview: true`,
which list.js's `DEV_WEB` reads.

They need espree, eslint-scope and estraverse: found next to a global ESLint install, or put them on
`NODE_PATH`.
