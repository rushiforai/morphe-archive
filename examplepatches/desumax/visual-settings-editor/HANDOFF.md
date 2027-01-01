# Handoffs

One section per thread. Update it before a thread ends or nears its context limit.

## A light from the finger (Dec 30)
- **Goal:** the tap light Max chose ("Bloom"), on the parts he named.
- **Progress:** done on `claude/bloom-tap`; see STATUS.md and L-58. No merge or release asked for.
- **Files:** `editor/web/js/bloom.js` (the table `BLOOM_KINDS` says which parts, how strong), `motion.css` (`.bloom`), `app-post.js` (`stillRect`, `cardGrow`), checks/60.js.
- **Next action:** his try on the phone (test 0.1.59). More parts: a line in `BLOOM_KINDS`.

## The status bar stays hidden in the editor (Dec 30)
- **Goal:** the opening Max sees on his phone has no jump and no stutter.
- **Progress:** built on `claude/hidden-status-bar`, filmed on the emulator; see STATUS.md.
- **Files:** `WebEditorDialog.java` (`hideStatusBar`, `statusBarHidden`), `MenuPicture.java` (`screen`), checks/57.js.
- **Dec 31:** the menu's picture went missing after some visits (light mode, a new theme or size); fixed on the same branch, tried on the emulator only.
- **Next action:** Max asked for a release with it (Dec 31): the release thread merges this branch and cuts it. Then his try on the phone.

## The opening, round 2 (Dec 30)
- **Goal:** no jump at any opening and the menu there at once, on Max's phone.
- **Progress:** built on `claude/opening-round-2`, filmed on the emulator; see STATUS.md and L-57. No merge or release asked for.
- **Files:** `WebEditorDialog.java` (`barsHeld`, `keptBars`, `letBarsGo`), `MenuPicture.java`, `EarlyPage.java`, `EngineWarmup.java`, `editor/app/app-post.js` (`getReady`), checks/57.js.
- **Next action:** Max's yes for his phone, then film the opening there twice or more. If it still jumps, log the insets the dialog gets.

## A smooth opening (Dec 30)
- **Goal:** no jump and no jerky growth when the editor opens (Max on 0.1.56).
- **Progress:** done on `claude/smooth-opening`, filmed on the emulator; see STATUS.md. No merge or release asked for.
- **Files:** `editor/app/app-post.js` (start of the menu, `morpheEnter`, before `ready()`), `MenuPicture.java` (`kept`), `WebEditorDialog.java` (`revealOnceDrawn`), checks/57.js.
- **Next action:** his try on the phone (test 0.1.59).

## The page loaded ahead (Dec 30)
- **Goal:** the menu takes touches sooner after the tap on Morphe's row.
- **Progress:** in main with test 0.1.56; timed on the emulator, see STATUS.md and L-52.
- **Files:** `EarlyPage.java`, `EngineWarmup.java`, `WebEditorDialog.java` (`newPage`, `bars`, `open`), `VisualEditorEntry.java`; checks/58.js.
- **The one script** (L-53) was left out. It is on branch `claude/faster-opening`, with its own checks.
- **Next action:** Max's try on his phone.

## The menu is there at once when the editor opens (Dec 29)
- **Goal:** no empty screen between the tap on Morphe's row and the editor's menu.
- **Progress:** done and timed on the emulator, in main with test 0.1.56; see STATUS.md and L-50.
- **Files:** `MenuPicture.java` (new), `VisualEditorEntry.java` (`preHide`), `WebEditorDialog.java` (`state`, `reveal`, `dispatchTouchEvent`, `menuLook`), `editor/app/app-post.js` (`inPlace`, `menuLook`,
  `menuRests`, `lookLeft`), `editor/tools/regress/checks/57.js`.
- **Next action:** Max's word on a try on his phone. There: film Morphe's row; time from "ready" to "revealed" before and after a picture was taken in the same YouTube run. Then merge; the release
  thread releases.

## Bug-hunt fixes (Dec 29)
- **Goal:** all 55 bugs and the ranked refactors of the report; nothing released.
- **Progress:** done on `claude/bug-hunt-fixes`, see STATUS.md for groups, checks and what only a phone can tell.
- **Next action:** Max tries the preview; on his word a phone build, then merge and release (release thread). His two open choices are in ROADMAP.md.

## Morphe's liquid glass in the Glass design (Dec 27)
- **Goal:** the Glass design's own glass code replaced by Morphe's, same look, same Full / Light / Flat.
- **Progress:** built on `claude/morphe-glass`; see STATUS.md. No pull request asked for.
- **Files:** `editor/web/js/morpheglass.js` (shader, canvas pool), `liquid.js` (`lqWords`, `lqPaint`, `lqDraw`, the `WARP_*` and `LENS_*` numbers of the look), `layout.js`
  (`lensFilter`, `lensMap`), `web/css/glass.css` (`.lqgl`), `docs/GLASS.md`.
- **Next action:** Max's verdict on the pictures, then frame times in the phone's WebView before a release.

## Previews of the new Morphe settings: Max's review (Dec 27)
- **Goal:** Max approves or sends back each of the 87 new previews; the ones he sends back are corrected, the approved ones marked done.
- **Progress:** all drawn, on `claude/new-setting-previews` in both repos (it contains `claude/parts-table`); his first six corrections are in preview v286 (STATUS.md); he has not looked at the rest yet; review page https://claude.ai/artifact/9civz23gWEXVbqzX547Aaq. See STATUS.md.
- **Files:** `editor/web/js/stories/new-feed.js`, `new-glass.js`, `new-keys.js`, `new-lists.js`, `new-player.js`, `new-shorts.js`; `MERGED` in `core.js`; `parts.js`; the live
  ones in `scenes/`. Engine: `engine/records/review/new29.json` (the words of the page), `engine/review.js`, `engine/livefilm.js`.
- **Read his answers:** collection `verdicts` of the review page (one entry per setting, `new29__<setting>`).
- **After a correction:** `node tools/esm/convert.js` (from `editor/`), the animation check (`tools/animcheck`, `--keys <setting>`), then in the engine `storyplan.js` (all stories when `kit*.js`,
  `section-order.js` or `motion.js` changed, else `--keys <setting>`), `follow.js` and
  `review.js --batch records/review/new29.json --out <folder>` (it films only what changed), with `VSE_EDITOR` and `NODE_PATH` set; update the same page.
- **Next action:** read the answers, correct what he sent back, one new preview, then the regression suite if he asks for a release.

## One shared parts table, then coverage in batches (Dec 27)
- **Goal:** every preview draws YouTube's screen parts from one table, so a setting changed anywhere shows everywhere; the engine check flags what does not.
- **Progress:** table, tagging, check rules and fixes are on `claude/parts-table` in both repos (editor from 0.1.50; engine from
  `claude/foreground-color-records`). Not merged, no pull request asked for. See STATUS.md.
- **Files:** `editor/web/js/parts.js` (`PARTS`), `btnorder.js` (`BTNS`, `FIXED`), `stories/kit.js` (`part7`), `stories/kit-more.js` (`barNow`, `pb7`, `sb7`,
  `item7`), `core.js` (`SEEKBAR_USERS`, `NEEDS`), `tools/regress/checks/35.js` and `15.js`; engine `engine/follow.js`, `engine/records/follow.json`,
  `engine/records/follow-known.json`.
- **Done, batch 1 (measurement):** `follow.js --measure`, `engine/records/follow-places.json`, `follow-measure.json`. Result in STATUS.md and in the plan's section
  "What the measurement found"; the ranked list again without a browser: `node engine/follow.js --measure --check`.
- **Run the engine check:** `VSE_EDITOR=<path to editor/> NODE_PATH=<vse-node>/node_modules node engine/follow.js` (2 minutes, 0 open findings expected);
  `--keys a,b` for some stories, `--check` judges the record without a browser.
- **Done, batch 2 (under a video):** the zones `watch` and `description` in `PARTS`, the builders `next7` and `acts7`, 51 stories, `checks/36.js`. See STATUS.md.
- **Batch 3 (parents) needs no work of its own:** a tag inside a tag does it (batch 2).
- **Done, batches 4 and 5:** `--measure` finds no setting's part drawn by hand any more; `checks/37.js`. See STATUS.md.
- **Done, batch 6 (look settings), the last of the plan** (https://claude.ai/artifact/H7ZvEKN2eSK7JPeF7nCzey): `headerLogo` (`scenes/nav.js`), `feedCards` / `cardPaint` (`scenes/feed.js`), and in
  `kit-more.js` `val7`, `tab7`, `tabName7`, `navBox7`, `big7`'s `end`, `shortUI7`, `chan7`, `acts7`; `checks/38.js`. See STATUS.md and ARCHITECTURE.md.
- **Next action:** Max tries preview v285 (each setting on, then another setting's preview). No merge to `main` or release until Max says so.
- **Merging with `claude/new-setting-previews`:** three conflicts. `scenes/feed.js`: keep both imports (`AV` and `PREF`). `scenes/nav.js`: the export lists; take one side, add `headerLogo`, run
  `convert.js`. `kit-more.js` `shortUI7`: its header line and this branch's `gap:${noWords ? 2 : 3.5}px`. Then `checks/35.js` still names parts that branch added to the table
  or `BTNS` without drawing them there (Shorts chat and Gemini buttons, the You tab's gear and others): its thread has to draw or list them.
- **Always set `VSE_EDITOR`** for the engine: without it `follow.js` measures another copy of the editor (353 stories instead of 354, hundreds "not placed").
- **Watch out for:** a new or renamed box in a story makes `--measure` stop with "not placed": add the box to `follow-places.json`. The ten Morphe 2.9 lists are wired on
  `claude/new-setting-previews`, which contains this branch: work on from there.
- **Left for Max:** `vse-out\v272` (7 MB, an old preview build) could not be deleted by the thread.

## Four speed fixes (Dec 26)
- **State and files:** STATUS.md, first section; L-33, L-34, L-35, L-38, L-40. Branch `claude/speed-fixes-dec26`, pushed, no pull request, no release asked. Contains the analysis branch.
- **Checks:** `node tools/regress/regress.js --only dec26-` (`checks/31.js` to `34.js`).
- **Watch out for:** `morpheSetValue` is now `morpheSetValues({key: json})`. With the menu open the cards of the screen behind it wait, up to about 108: not a fault.
- **Next action:** Max tries it in a test release: a flick right after opening Feed, Reset and undo, a preview opened and left.

## Performance analysis of 0.1.49 (Dec 26)
- **State and files:** STATUS.md, first section; L-33 to L-43; prototypes in `docs/prototypes/dec26`. Branch `claude/perf-analysis-dec26`, no pull request.
- **To measure:** one timed run at a time on the PC; old, new and old again in one run. Tap with a real finger event: a tap by function call missed the focus that spoils L-40.
- **Watch out for:** bench.js's `after` is main-thread work in the second after its window, not a time until the page is quiet. A few screenshots did not show the two motions the
  preview prototypes first broke; `equiv` and a look on the real clock did.
- **Next action:** see the section above.

## Emulator test: a change made in the editor is saved (Dec 26)
- **State and files:** STATUS.md, first section. Branch `claude/emulator-save-test`, `editor/tools/device/saved.js`.
- **Trap:** the page is drawn before it grows in, small and unseen, and stands still like that: a tap then misses its button or lands on Morphe's list underneath. `editor()` waits for the growth to end.
- **A YouTube file:** the desktop jar of Morphe Helper (github.com/rushiranpise/helper-for-morphe) with `--morphe-request <request.json>` (`packageName`, `versionName`,
  `compatibleVersionNames`, `fileType` "apk", `outputDir`) downloads it without a window. Check the signature with `apksigner` against `Constants.kt`. 21.50.524 was not to be had that way (captcha).
- **Next action:** merge `claude/youtube-versions-2.8`; run `scripts/sync_compatibility.py` after each Morphe Patches release, nothing does it by itself.

## Tabs with one main switch (Dec 26)
- **State and files:** STATUS.md, first section. Branch `claude/main-switch-designs`, pushed, no pull request, no release asked.
- **Another such tab:** add it to `MAIN_SWITCH` in `list-layout.js`; the switch must be the parent of its settings and sit on that tab. `checks/30.js` counts five.
- **Watch out for:** `.asleep` is neither `.dis` nor `inert` on purpose (L-32); a new kind of control is covered by the guard in `press.js` only for pointer, click and keys.
- **Next action:** Max tries it in a test release (release thread).

## Morphe's Liquid glass pop-up (Dec 25)
- **State and files:** STATUS.md, first section. Branch `claude/preview-pass-dec25`, pushed, no pull request. Preview: `scenes/nav.js` (`liquid`,
  `liquidTint`, `liquidPaint`, `searchOrb`), used by `scenes/miniplayer.js`, `scenes/feed.js`, `stories/nav.js`. Phone: `LiveSettings.java` `IN_POPUP`, `WebEditorDialog.java`.
- **Trap:** `LiquidGlassSettings` keeps the nine values in static fields read once, and `saveAll()` writes all nine from them. So after each save the editor calls its
  private static `load()` and then `notifyChanged()` by reflection. If Morphe renames them, the setting is still saved and shows after a restart. The API check
  cannot see that class: it is not in Morphe's library.
- **A new pop-up of Morphe's:** add its settings to `IN_POPUP` and its row to `REDESIGN_OMITS`; `extract_catalogue.py` has the same map (`IN_POPUP`).
- **Next action:** Max tries it in the test release; then Max's review on the PC of stories for the new 2.8 settings (`WAITING` in `tools/regress/checks/08.js`).

## The first opening since YouTube started (Dec 25)
- **State and files:** STATUS.md, first section; L-30 and L-31 in OPTIMIZATION_LEDGER.md. Branch `claude/first-open-smooth`. `EngineWarmup.java`, its call in `VisualSettingsEditorPatch.kt`.
- **To measure:** patch YouTube with the old and the new bundle, install in turn (`install -r`, by serial), force-stop, start, rest 9 s, open Morphe's settings under a Perfetto
  trace (gfx, view, webview, am): time from `activityStart` to the next `Choreographer#doFrame` on the main thread.
- **Next action:** if Max still sees a stutter on the phone, trace the growth there: the emulator cannot show it.

## Settings that jumped now move (Dec 25)
- **State and files:** STATUS.md, "Settings that jumped now move". Branch `claude/animate-layout-toggles`, pushed, no pull request, no release asked.
- **Checks:** `node tools/regress/regress.js --only dec25-` (checks/29.js holds this request's five).
- **Watch out for:** a redraw while cards fold (`relockRedraw`) must keep the columns and heights on screen: `list-fit.js` (`held`), `duoGlide` and `holdRow` depend on it.
- **Next action:** Max tries it in a test release (release thread).

## Performance pass over the whole editor (Dec 25)
- **State and files:** STATUS.md, first section; figures in OPTIMIZATION_LEDGER.md. Branch `claude/optimization-ledger`, released as test 0.1.47.
- **To measure:** `editor/tools/bench/bench.js <old editor> <new editor> <tap> --slow 4 --rounds 10`, at most three at a time and nothing else running. Medians of 5 to 7
  still move by 10 to 30 %: three taps that looked slower with 7 pairs were not with 24. Measure again before believing one.
- **To compare the look:** `equiv/capture.js`, `compare.js`, then `recheck.js`. What recheck calls REAL can still be chance: draw 0.1.46 against itself first.
- **Next action:** the ledger's priorities: what is left of Original / Morphe is new cards, so the switches (row 2) come next. The timed run on the phone waits until Max asks.

## Smoother motion at Full glass (Dec 24)
- **State and files:** STATUS.md, first section. Branch `claude/smoother-animations`, pushed, no pull request. It
  contains `claude/niconico-first-open`, also unmerged.
- **To measure:** `editor/tools/device/open.js` with two page folders, one timing run at a time on the emulator, nothing else running.
- **Headless timing:** 360x744 at device pixel ratio 3 (at 1 the glass makes extra word copies the phone does not), CPU 4x slower, old and new
  in turn in one run, at most three pages side by side. Medians of 5 still move by about 10 %.
- **Left to gain in a tap** (headless profile at a quarter of the speed): the first layout after the redraw (`pillsMeasure`, 40 to 65 ms), and in
  Original / Morphe the whole page's colours changing with the mode (about 110 ms, a real change).
- **Rule of thumb:** a style rule whose last part names nothing (`> *`, `> :first-child`, `> :not(.x)`) behind `:has()` or `+` makes the browser
  style the whole box again at each change in it. Name the parts.
- **Left to gain:** the reads of the page's layout in every frame of the moving glass (`lqGone`, `lqDraw` in liquid.js); small next to the
  drawing on the emulator, unknown on the phone.
- **Next action:** the test release with this branch (release thread, asked by Max Dec 24). Then the value buttons, first in ROADMAP.md
  "Heaviest taps left". The timed run on the phone waits until Max asks for it.

## First opening of a dropdown (Dec 24)
- **State and files:** STATUS.md, first section. Branch `claude/niconico-first-open`, pushed, no pull request, no release asked.
- **To measure:** on the emulator only (headless Windows shows other causes): start the app fresh, wait 9 s, tap the switch over
  the DevTools socket with tracing on, compare the longest main thread task with a second opening.
- **Next action:** Max tries it on the phone.

## Glitches found in 0.1.43 (Dec 24)
- **State and files:** STATUS.md, first section. Branch `claude/fix-0143-glitches`, pushed, no pull request, no release asked.
- **To see the return flash:** emulator, editor open, home, wait 4 s, `am send-trim-memory app.morphe.android.youtube BACKGROUND`,
  the recents key twice, filmed with `screenrecord`. Starting the launcher alias resets the task and shows a splash instead.
- **Next action:** Max tries it on the phone, above all the "Ambient mode" tab's opening.

## Fixes after 0.1.42 (Dec 23, release thread)
- **State and files:** STATUS.md, first section. Pull request 43 into `main`; no release asked yet (the next is 0.1.43).
- **To see a blank frame:** only on Android: `editor/tools/device/flash.js` (README there). Headless Chromium never shows it;
  count raster tiles there instead (a fold: 44, not 332).
- **Left to gain:** what a tap on a menu card still does after the screen is drawn (growing it, about 25 ms).

## Glass performance, taken over from Codex (Dec 22)
- **Goal:** Glass answers as quickly as Original and Morphe, with the same look and motion.
- **Progress and files:** see STATUS.md; branch `claude/glass-performance-0.1.42`: `editor/app/app-post.js`, `app.css`,
  `nav.js`, `editor/web/js/core.js`, `press.js`, `list-glide.js`, `list.js`, `list-render.js`, checks in `tools/regress/checks/22.js` and `05.js`.
  Codex was told to stop; its checkout of this branch is the one in use.
- **How to run the checks:** from `editor/`, with `NODE_PATH` at the main checkout's `node_modules`:
  `node tools/regress/regress.js --only dec22,toggles-keep-their-glide`.
- **Next action:** released as 0.1.42 at Max's request (Dec 23), before any phone run: Max tries it on the phone.
  Releases are plain numbers from `main`, never `-dev.N` (Max). Left to gain: the preview and the rest of the tap outside `renderList` (10 to
  15 ms) and the page-wide pass as a Back lands (about 6 ms); the list itself is down to 5 to 13 ms.
- **Open:** the same Codex edits as in 450e23c also lie uncommitted in the main checkout
  (`Git/visual-settings-editor`); compare, then discard them there with Max's OK.
- **Context:** this thread compacted three times. Continue in a fresh thread.

## "Fix locked new player setting and toast", second task: catalogue from Morphe 2.7.0-dev.6 (Dec 19)
- **Goal:** `editor/tools/extract_catalogue.py` reads Morphe 2.7.0-dev.6 without losing rows, pick lists or choices; the
  regress checks pass with the new catalogue; the watcher says when a new catalogue lost something.
- **Progress and files:** see STATUS.md (same thread, second task). Branch `claude/catalogue-reads-morphe-2.7`, on top
  of `claude/new-settings-say-why-locked`: `editor/tools/extract_catalogue.py`, `editor/tools/catalogue_losses.py` (new),
  `editor/web/catalogue.json` (2.7.0-dev.6), `.github/workflows/morphe-catalogue-watch.yml`, `editor-checks.yml`.
- **How to run the checks:** from `editor/`, `python tools/catalogue_losses.py --self-test`;
  `python tools/catalogue_losses.py <old catalogue> web/catalogue.json`; `node tools/run-parallel.js --only regress`.
- **Context:** this thread compacted three times on Dec 19. Continue in a fresh thread.
- **Next action:** the release thread merges the branch into the next test release (it replaces PR #36; PRs #34 and #35
  are older catalogues and can be closed).

## "Fix locked new player setting and toast" (Dec 19)
- **Goal:** a setting newer than the catalogue that Morphe locks says which setting it needs and leads there; the
  automatic catalogue path flags a lock the editor cannot explain.
- **Progress and files:** see STATUS.md; branch `claude/new-settings-say-why-locked` (`LiveSettings.java`,
  `WebEditorDialog.java`, `editor/app/app-pre.js`, `app-post.js`, `editor/web/js/list-needs.js`, `env.js`,
  `tools/regress/checks/16.js`, `scripts/check_morphe_api.py`, `.github/workflows/morphe-catalogue-watch.yml`).
- **How to run the checks:** from `editor/`, `node tools/regress/regress.js --only new-setting-lock`; from the root,
  `./gradlew --offline :extensions:visualeditor:compileReleaseJavaWithJavac`, then `python scripts/check_morphe_api.py`.
- **Next action:** the release thread confirms on the emulator (Morphe patches 2.7.0-dev.6, "Hide player controls
  background" on) that **Glass player controls background** names it and unlocks after Take me, then cuts the test
  release. Catalogue PR #36 (2.7.0-dev.6) is worth merging with it.

## "Fix redesign missing on latest YouTube" (Dec 16)
- **Goal:** the entry and the editor work again on Morphe patches 2.7.0-dev, and a change like it is caught early.
- **Progress and files:** see STATUS.md; branch `claude/entry-survives-library-change`
  (`VisualEditorSettings.java`, `WebEditorDialog.java`, `scripts/check_morphe_api.py`, `.github/workflows/build.yml`).
- **How to run the check:** `./gradlew --offline :extensions:visualeditor:compileReleaseJavaWithJavac`, then
  `python scripts/check_morphe_api.py` (or with library versions as arguments).
- **Emulator run:** patch `bundle/apk/com.google.android.youtube-21.44.528-apkpure.apk` with the Morphe CLI of the
  same age as the patches, `--force --striplibs x86_64 --keystore bundle/work-loop/tools/cli/morphe-data/morphe.keystore`
  (the build on MorpheVE36 is signed with it), `adb root`, then the settings intent from the project notes.
- **Next action:** release 0.1.39 from the release thread once the branch is merged.

## "Hunt and fix bugs (Dec 14)" (current)

## "Hunt and fix bugs (Dec 14)"
- **Goal:** find bugs without waiting for reports (workers read code and run previews headless), fix each with a
  regression check, publish a preview, report item by item. Two stages asked for by the maintainer.
- **Progress and files:** see STATUS.md; checks in `tools/regress/checks/14.js`; branch `claude/bug-hunt-dec14`.
- **How to run checks here:** Playwright is not global on this PC: set
  `NODE_PATH=C:/Users/maksy/Documents/Git/vse-node/node_modules` (Playwright 1.63.0 and Roboto, what the checks are
  tuned on; inside `open-grind-max/` Node still picks that folder's Playwright 1.61.1 first, which is fine for most
  checks, and a worktree outside it gets 1.63.0), then from `editor/` `node tools/regress/regress.js --only dec14-hunt` or `node tools/run-parallel.js` for
  everything. To see a check fail on old code without touching the working tree: `git worktree add --detach <scratch>
  <commit>`, copy the check file in, run it there, then `git worktree remove`.
- **Java:** `./gradlew --offline :extensions:visualeditor:compileReleaseJavaWithJavac` compiles from the local Gradle
  cache (online needs a GitHub Packages token).
- **How the preview is published:** build it with the private preview repo's script, which adds the version tag and
  the `dev/` helpers: `python C:/Users/maksy/Documents/Git/visual-editor-preview/build_preview.py <out> v<N>
  <path to editor/>` (`<out>` inside the session's folder, or the publish refuses the paths). Publish the files that
  changed since the last preview, at `js/...` and again at `app/js/...`, plus `index.html`, `appview.html` and
  `app/index.html` every time (the first two carry the version tag). A plain `build_app_view.py` build lacks the tag
  and the helpers: do not publish its pages.
- **Next action:** both stages are done and reported. Open items are ROADMAP 7 and 8. This thread compacted twice:
  start a fresh thread for follow-ups, opening with "Read HANDOFF.md and STATUS.md (Hunt and fix bugs, Dec 14), then
  <the task>".

## "Bug fixing (Dec 12)" (current)
- **Goal:** the maintainer's bug rounds on the preview, each with a regression check; a preview after each round.
- **Progress and files:** see STATUS.md; new checks go in `tools/regress/checks/13.js`.
- **Next action:** wait for the review of v270 and the next items.

## "Execute Codex's animation engine plan" (Dec 12)
- **Goal:** all eight packages are done or refused, see STATUS.md and DECISIONS.md. What is left is the maintainer's review.
- **Files:** private `engine/` (README.md explains each tool), editor `stories/kit.js`, `stories/playback-ghost.js`, `checks/12.js`.
- **Next action:** for a newly approved story add its key to `ENGINE_ON` (kit.js) and to check `approved-pills-...` in `checks/12.js`.
- **After any change to kit.js or probe.js:** `node storyplan.js` (about 2 min), then `node plan.js`.
- **New in Morphe 2.6 without a preview:** Glass thumbnail badges on feeds (`feed_glass_badges`), three Start page values and the Export
  download mode have no record showing them; about 80 settings' Morphe code changed since it was read (`node updates.js --base <ref>`).
- **Then:** the 106 stories whose decision differs from the editor's table (`node plan.js` lists them), in small batches.

## "Fix issues from Codex bug hunt report" (Dec 12)
- **Goal:** fix or refuse the findings of the Dec 12 bug-hunt report. Done, see STATUS.md and DECISIONS.md.
- **Files:** `web/js` (core, boot, list-*, liquid, layout, select, `stories/section-order.js`, `stories/playback-ghost.js`),
  `app/app-pre.js`, `app/app-post.js`, `SettingsBridge.java`, `WebEditorDialog.java`, `checks/10.js`; private engine scripts.
- **Speed fixes (Dec 12):** built and in the preview, see STATUS.md; not tried on the phone.
- **Next action:** the next APK build is the first compile of the Java changes. On the phone, then try: a reset that
  includes Glass navigation and Round (both must go), a pasted backup, and Back right after opening the editor.
- **Also open:** the 351 story-plan records read as out of date since the story kit changed (`engine/storyplan.js`).

## "Bug fixing (Dec 11 evening)"
- **Goal:** continue the maintainer's bug rounds; preview after each round.
- **Done:** the 3 dev.10 previews (`stories/feed.js` UB_ROWS/scrub, `scenes/feed.js` glass badges, `css/preview.css` `.gb7`, check in 08.js); glass scrolling check passes (fixed by 2d50f74).
- **Next action:** wait for the maintainer's review of the 3 previews (they stay New until approved).

## "Bug fixing (Dec 11)"
- **Goal:** the maintainer's reported items round by round, each with a regression check, and an updated preview
  published after every round.
- **Progress:** see STATUS.md. Files this round: `stories/version.js` (`TEMPLATE_CUSTOM`, `templatePicks`),
  `list-controls.js`, `list-dialogs.js` (Custom glide), `press.js`, `list-changes.js`, `stories/section-order.js`
  (`duoLabel` "Custom"), `catalogue.json`, `checks/08.js`; private engine `livefilm.js` / `livefilm.py`.
- **Round 3 files:** `stories/fullscreen.js` (`diffFlash` card grouping), `scenes/nav.js` (Cast button, `swapArrows`),
  `stories/nav.js` (`fitBar`, ghost observer), `list-fit.js` (`boxParent`, `{ nest: true }`), `list-render.js`,
  `list-dialogs.js` (caption reset action, `NOTE_KEY`), `list-words.js` (`CAPTION_ABOUT`), `list-layout.js`
  (`SCREEN_TOP` captions), `css/workbench.css`, `app/app-pre.js` (`$section` keys), `checks/08.js`.
- **Rounds 4 and 5 files:** `stories/nav.js` (`setFit`, `lastFit`, `fitRows`), `scenes/nav.js` (`.fitrow`, `swapArrows`
  S curve), `select.js` (swap arrow on press, `holdRow` ResizeObserver), `list-fit.js` (`packBullets` signature,
  `evenToggles` cached word widths), `interactions.js` (`NO_PREVIEW`), `stories/misc.js` (Downloads scope),
  `catalogue.json` (dev.10 merged by diffing two fresh extracts, dev.9 vs dev.10, onto the hand-placed catalogue),
  `css/workbench.css`, `tools/esm/waits.js`, `checks/08.js`.
- **Phone:** the PC's adb also sees a headset that this project must never operate: always target the phone by serial.
  The editor's WebView gave no devtools socket with `debug.morphe.ve` set; screenshots plus uiautomator2 worked.
- **Next action:** stories for the 3 Morphe 2.6.0-dev.10 settings (Show unblurred thumbnails, Glass thumbnail badges,
  Feed thumbnail scrub; read their patch code first), then look at `scrolling-any-page-never-changes-the-glass` (fails
  on the player page at scroll 0, also before round 5). Previews: this thread published them for the UI/UX thread too.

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
