# Architecture

The native patch (WebView host, settings bridge, live rows) is described in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
This file covers the web editor and the tooling around it.

## Repositories
- `desumax/visual-settings-editor` (this repo, public): the patch, its extension, the web editor and its checks. Normal
  releases from `main`, test releases from a dev branch.
- A private companion repo holds the maintainer's preview build (version tag, finished checkmarks) and the experimental
  animation engine (records, review pages, filming). It reads this repo's `editor/` folder and never changes it.
- Upstream source: `MorpheApp/morphe-patches` (read only; the catalogue is extracted from a tagged release).

## Web editor (`editor/web`)
- `catalogue.json`: every Morphe setting of the supported release (`tools/extract_catalogue.py`), with `newSince`
  (`keys` still New, `reviewed`, `added` dates). Hand placements are patched in; don't replace it wholesale.
- `js/core.js`: state, catalogue helpers, parent/availability rules, New tab logic, `REDESIGN_OMITS`.
- `js/boot.js`: loads the catalogue, adapts it (in the app: `app/app-pre.js adaptCatalogue`), builds `PREF`.
- `js/list-*.js`, `select.js`, `press.js`, `keyboard.js`, `interactions.js`: the settings list (render, fit, glide, locks, dialogs,
  search, selection and the "Take me there" way back).
- `js/scenes/*.js`: the live preview screens (live UI icons, `def(section, kind, keys)` adapters).
- `js/stories/*.js`: the Off / On comparison stories (`scen(section, key, fn)`), shared kit in `kit.js` / `kit-more.js`,
  round timing in `section-order.js` (`SC_TOTAL`, `SCN_HOLD`, `loopRuns`), framing in `plan-framing.js` (generated: only the entries the editor draws).
- `js/morpheglass.js`: Morphe's liquid glass shader (WebGL 2) and its bend for the SVG lenses.
- `js/bloom.js`: the light and the small press under a tap (`BLOOM_KINDS`: which parts, how strong). Its motions have the id "bloom", which the list and the Glass press leave out.
- `js/motion.js`, `liquid.js`: shared motion and the Glass press (`MOVE_PROPS` / `isMove` decide which transitions count).
- ES modules; `tools/esm/convert.js` writes imports/exports and the `expose(...)` window access the checks use.

## App (`editor/app`)
`build_app_view.py` builds the App view page (`appview.html` + `app/`); `app-pre.js` / `app-post.js` bridge to `MorpheApp`.

## Checks and tools (`editor/tools`)
- `regress/regress.js` + `checks/0N.js`: headless Playwright checks (`--only <substr>`). `animcheck/`: animation probes.
- `extract_catalogue.py`, `check_drift.py`: catalogue from a Morphe release; drift report.

## Dependencies
Node 22, Playwright Chromium (headless), Python 3 for the build scripts, Gradle for the patch bundle.

## Mechanisms learned in past rounds
Backfilled from earlier project notes (Nov 18 to Dec 11). Names can drift: grep before relying on one.

### Drawing and motion
- `paint(el, html, ...marks)` is the one redraw path; `paintList` keeps unchanged cards (`__src` equal); wrap
  card-finishing steps in `listQuiet`.
- Glides are compositor-only (`transform` / `opacity`, a twin blob for the colour change); `settled()` reads final colours,
  `GLIDE_HANDOFF` / `GLIDE_LAND` hand the real fill back. The glide layer is never a `span`/`b`/`i` (label selectors hit it).
- `popFrom(el, src, open)` opens popups from the tapped control; `setPicker(open, src)` for the menu.
- No delays: an animation starts the moment its button is pressed (`kit.js LEAD_MS`, first `at()` step about 60 ms after
  the phones appear; hold with `at(0, KEEP)`).
- A scroller's inner child must not be transformed for overscroll (Chrome loses about 200 px of max scroll); move the
  direct child.

### App view navigation and card growth
- `app/nav.js` owns every menu/screen motion (12 states, `NAV_TABLE` of inputs x run/finish/hurry/queue/ignore). `nav.go` is
  the only writer of `menupage`, `menupop`, `cardgrow`, `grown`, `peekback`, `peekreset`; `tools/esm/navstate.js` checks it.
- `cardGrow` (app-post.js): the click measures the card at rest (`stillRect`); growth is a uniform scale + translate of
  `.editor` with `#scroller` clipping; `html.grown` hides `#picker` after `GROWN_AT` (.7); corners go square at full width;
  `growLevel()` picks a style per glass level; only the first page is laid out during growth (`growwait`, `growHold`).
- `stopGrow()` ends a growth before Back; `hurry()` shortens a Back slide; `peekTo` ends on `transitionend` (timer net).
- `MOVE_MS` 450 enter/leave; `WebEditorDialog` reveals only after presented frames.

### Glass
- `web/js/glassclass.js` (`gpuClass`, `glassClass`) picks tier 2 Full, 1 Light, 0 Flat; tiers change only `--gx-*`
  variables. Headless counts as an unknown GPU. `tools/glassperf/classcheck.mjs` (47 devices) runs in CI.
- Never put `backdrop-filter` on anything large that scrolls; lenses only on the top bar, tabs, dialogs, menu, snackbar and
  a capped number of thumbs (`LENS_CAP`). Lenses never depend on scroll position and never change in the frames a layer is
  made or dropped.
- Lens maps are built at device pixels (`lensMap`) because Skia samples displacement maps nearest-neighbour.
- `liquid.js` kinds: switch, tabs, pills, seg, seg3, button. What the glass writes (`.lqbub`, `.lqgl`, `lq*`) is drawing,
  not content: observers and "last child" rules skip it. `LQ_MOVES` / `motion.js MOVE_PROPS` list every moving geometry
  property.

### Stories and comparisons
- `scen(section, key, fn)`; `CROP7` half phones; `pairMemo` carries a pair's layout only between rounds; `fitDev` sizes labels
  (beside or above) and `layPick` / `settledLay` keep labels and layout in step; `diffFlash` / `revealFlash`, `SCN_NO_FLASH`,
  `AWAY`, `NO_NEST`; `SCN_RUNS`, `loopRuns`.
- Story framing and pills come from the generated `plan-framing.js`; `kit.js ENGINE` hooks are off unless the plan sets them.

### Parts that follow the settings (stories)
- The parts are named once: `parts.js` `PARTS` (zone, name, the settings that hide it; "" is YouTube's own look-alike) and, for the two bars' buttons,
  `btnorder.js` `BTNS`. Live scenes, the story kit and the engine check read them; a new part is added there first.
- A part of YouTube's screen that a setting hides is drawn through `part7(keys, html, keep, lend)` (`kit.js`): it is
  left out when another setting hides it (`keep`: stays in place unseen, for parts steps look up), dimmed with a dashed
  outline when the story's own setting needs it or the story acts on it (`lend`, `NEEDS`), and tagged `data-part` /
  `data-part-now` ("gone", "lent"). The story's own setting never hides its part. `part7("", html)` marks a look-alike
  that no setting hides (a Short's Dislike, a launcher icon).
- Bars come from `barNow(orderKey, names)` (`kit-more.js`), which reads `BTNS` (`btnorder.js`): hidden buttons out,
  Morphe's added buttons in, the Create / Notifications swap and the saved order applied. `nav7`, `top7`, `shortsNav7`
  and `navL7` use it. A name is an icon name, `[name, markup]` for a button drawn the story's way, or raw markup for
  the button the story acts on (it always stays and its bar is lent).
- Under a video: `next7(i, title)` for a video that comes next, `acts7([[name in PARTS.watch, markup], ...], lend)` for the action bar.
- A menu row: `item7(icon, text, class, part, lend)`; a row of the player's settings menu, by its name in `PARTS.menu`: `menu7(name, text, class, lend)`.
  A video's view count after its channel: `views7(text, lend)`.
- A setting that changes a part's look is read by the part's builder through `val7(key)` (`kit-more.js`): the drawn value, or the
  default when it is the story's own setting. `navBox7` (bar style, glass, narrow), `tab7` / `tabName7` (Library, labels), `top7`
  (`headerLogo`), `big7(i, title, ..., end)` (`feedCards`; `end` stands at the end of the title line), `shortUI7` (labels) and `acts7`
  (action bar layout) do it; a story that draws one of these parts itself does not follow.
- Player buttons: `pb7(icon, size, colour, lend)`; a Short's buttons: `sb7(icon, size, colour)`.
- A story draws when it plays: pages passed to `hidePage` are functions, never strings built when the file loads.
- A story finds a button by its tag (`[data-part~="morphe_hide_cast_button"]`) or its own class, never by position.
- The private engine's `follow.js` plays every story with everything shown, everything hidden and everything moved,
  and stops on: a story that throws, a story acting on an unseen part, a part that ignores its setting, a part drawn
  before its setting could be read (`early`), a finger that taps another part once parts are hidden or moved
  (`position`), an icon the table names drawn untagged, a tag the table does not have, and a live scene that draws a
  bar by hand. A finding that is something else is listed with its reason in `records/follow-known.json`.
  `follow.js --measure` ranks the settings whose parts stories still draw by hand outside the table (the plan's batches).
- A story that acts on a part another setting hides gets it lent: the seekbar through `SEEKBAR_USERS`, others through
  `NEEDS` (`core.js`), or by passing its own button as markup to the bar.

### Catalogue and the app adapter
- The editor reads titles, entries and availability live from the app; the catalogue only adds hints and is never a
  fallback. `bridgeRenames` keeps the catalogue key inside the editor and translates only at the border; `STALE_VALUES` /
  `hintOk` drop hints for unknown list values; a native type wins over the catalogue's.
- Catalogue fields: `newSince {keys, reviewed, added, addedValues}`, `alsoIn` (other patches doing part of a setting),
  `onChange` (refusal messages), `captionEditor`, `videoEffects`, `range` (from `SeekBarConfig`), `computedDefault`,
  `renames`. The extractor pins existing placements; new keys vote by their Morphe neighbours; it expands local Kotlin row
  helpers and pick dialogs.
- `core.js`: `ytAppRules` (locks from YouTube's own settings), `COMPUTED_DEFAULTS`, `isCompanion` (rowless keys),
  `newFresh` (week limit only in release builds), `REDESIGN_OMITS`.
- `members.js buildKids`: several required parents go to the deepest; a setting unlocked by any of several different
  settings sits under the last of them. `list.js ruleText` reads the catalogue's own lock rule.
- Action rows (`ACTION_ROWS`) run natively in the app; every Morphe dialog is redrawn in the editor's design
  (`confirmChange`, `choicesDialog`, `colorPop` / `colorLive`, `captionDialog`).
- Upstream drifts about one release a week; removed keys stay as `DEPRECATED_*`; a switch that becomes a list gets a new key.

### Debugging and CI
- Phone debug run: `adb shell setprop debug.morphe.ve 1`, reopen settings (WebView remote debugging, `MorpheApp.debug()`,
  logcat tag `MorpheVE`). `window.__trace` (`mark/dump/start/stop/flags`) costs about 10 dropped frames per open: stop it
  before measuring. See `editor/tools/device/README.md`.
- `editor-checks.yml` runs regress in 12 parts of 3 browsers each (`tools/run-parallel.js --part`, balanced by `tools/regress/times.json`) and the animation check in four jobs, with a 120 s per-check limit; `tools/fonts.js routeFonts` serves Roboto so
  layout checks don't depend on fallback fonts. Install `@fontsource/roboto` locally to match CI.
