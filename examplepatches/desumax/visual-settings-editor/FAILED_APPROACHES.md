# Failed approaches

What was tried and did not work, why (where known) and the evidence. Read the entries for the area you are about to
touch before retrying something similar. Newest first.

Entries up to 2026-11-28 were backfilled from earlier project notes; their commit hashes may refer to the earlier
repository (before this one started on 2026-11-29) and may not exist here.

## 2026-12-30 · hiding the status bar with the insets controller alone, before the editor's window is shown
- **What happened:** the bar still came back for 1.2 s (filmed). What the controller is told counts only once the window is laid out, and the window is there before that.
- **What works:** the window's flag `FLAG_FULLSCREEN`, which counts from the start; Morphe's own call after it keeps the bar away later on.
- **Rule for the emulator:** YouTube's main screen does not run there (it asks for a newer MicroG), so Morphe's patches that start with it do nothing. Read the settings on Max's phone (its log tells) before calling an emulator film the same.

## 2026-12-30 · calling the jump at the opening fixed after films on an emulator that shows its gesture bar (0.1.57)
- **What happened:** the menu's growth from 95% was a real cause and is gone, but Max still saw the jump on his phone with 0.1.57. No film on the emulator showed one, with his screen size, text size and slowed motions too.
- **The cause, seen on the phone later that day:** a kept picture made with other room than the menu (STATUS.md, "The status bar stays hidden in the editor"). The guesses below were wrong.
- **Guessed then:** his phone hides the gesture bar. Its window says the bar is there, 132 px high, and then that it takes no room. The emulator's bar is always there. With 132 px taken for
  250 ms the emulator showed the whole menu squeezed up and back. Or its status bar (120 px, the cutout 103) is told late: 17 px up and back, simulated too.
- **Rule:** the menu fits its cards to the page's height, so any passing change of the bars' room moves everything. Compare a film's frames by eye as well: the script that looks for shifts misses a menu of another size.

## 2026-12-30 · ending the menu's start growth early to stop the jump at the opening (app-post.js)
- **Tried:** `finish()` on every running transition right before `ready()`. The page's own numbers were right and the check passed, yet the texts still stood 1 px off for 0.15 s in every film.
- **Cause:** the WebView had drawn the menu at 95% of its size and kept showing that drawing until the sharp one was ready. Only a film shows it, no number in the page does.
- **Then:** switching the transition off in app-post.js worked in Chromium 1228 and the emulator's WebView, not in 1243 (GitHub's checks), where the `inapp` class starts it at once. It is off
  before that class now (app-pre.js). The checks on the PC ran with the older browser: Playwright 1.61.1, GitHub 1.63.0.
- **Rule:** what must stand still when it is first seen must never have been drawn at another size. Compare the frames of a film with its last frame.

## 2026-12-30 · a page kept at opacity 0 until the app shows it (app-post.js)
- **What happened:** the browser draws nothing ahead at opacity 0, so every card was drawn for the first time during the growth. At .01, under a cover in the ground's colour, it is drawn ahead.

## 2026-12-30 · comparing the page loaded ahead with Morphe's screen before using it (EarlyPage.java)
- **What happened:** with a language chosen in Morphe, that screen has another language than YouTube's settings, so the page was made on every visit and thrown away at every tap.
- **Rule:** a page that has not run knows no language, theme or setting. A configuration change drops it; nothing else has to match.

## 2026-12-29 · joining the page's scripts and nothing else (L-53)
- **What happened:** one file was slower than the 94 modules (19 ms at full speed, 280 at a quarter), joined plainly and with esbuild alike.
- **Cause:** `document.fonts.ready` read while the script runs makes Chromium collect a stack trace, and for that it parses the whole script again. In a small module nobody notices.
- **Rule:** read it in a microtask (branch `claude/faster-opening`). Time openings without Playwright attached: its connection causes the same second parse.

## 2026-12-29 · asking keyboard.js whether the keyboard is up, for the page's art (`artKb`, layout.js)
- **Tried:** `kbUp` instead of layout.js's own guess (a lower page and a focused field).
- **What happened:** `dec24-the-coloured-background...` failed: `kbUp` leaves the search field out on purpose, the art must not.
- **Rule:** the two questions differ; layout.js keeps its own.

## 2026-12-29 · two groups fixing the same card in two places
- **What happened:** one fix folded a found locked card at the tap, another when the list was drawn again; each passed alone. Together the fold started and was cut 20 ms later.
- **Rule:** after bringing parallel work together, run every group's new checks again on the whole, before the full run.

## 2026-12-28 · two colour fades on one word (the toggles' flash on a quick tap)
- **What happened:** the glass mixed a word from its picked to its plain colour while CSS eased the same two colours the other way after the pick. On a quick tap both ran at once, so in light mode both words of a toggle passed through the ground's shade and came back. Held first, the glass's fade was over before the pick: no flash.
- **Missed because:** quick taps were filmed in dark mode only, where both colours are light.
- **Rule:** one owner per colour: while a glass is on a control, it finishes the CSS change and fades the words itself (`lqInk`, `s.lit`). Film glass in light mode too. Check: `dec28-a-quick-taps-words-never-fade-out-and-back`.

## 2026-12-28 · Glass: Morphe's refraction for the words, made stronger
- **Tried:** Morphe's bend at twice its strength over a wider rim, to warp words and edges more.
- **What happened:** held it looked right, but on a quick tap the last letters melted into spots of colour while the glass flew over both words of a toggle: the text flashed.
- **Why:** near the rim the refraction looks up places far inside the glass and turns back on itself, so letters there are read backwards or not at all.
- **Instead:** the bend of the glass before Morphe's (it only stretches, `WARP_MOST`), a good third stronger. Judge a glass on a quick tap, frame by frame, not only held.

## 2026-12-28 · Checking a keyboard glide only up to the keyboard's arrival
- **Tried (Dec 27):** pop-ups glided when the app told the keyboard's height; the check called `morpheKeyboard(px)` and looked for jumps.
- **What happened:** smooth in the check, a flicker at the end on the phone (0.1.51).
- **Why:** the phone does two more things about 285 ms later: the page shrinks to the keyboard's edge, and `visualViewport` is wrong for a frame or two. Sizes in `vh` or per cent of the page
  jump then, and a new transition started at that moment restarts the movement.
- **Instead:** size everything from the keyboard's edge as soon as it is told, and let the check shrink the page after `morpheKeyboard`.

## 2026-12-27 · Glass: words painted for Morphe's shader
- **Tried:** painting the control's words at the place `getClientRects` gives, and bending them as strongly as Morphe does.
- **What happened:** words sat about 0.9 screen pixels too high at density 2, and beside a rim they folded into a mirrored white blob (dropdown pills).
- **Why:** the page rounds a line's top and its font's ascent to whole layout pixels, a canvas does not; and a bend that reaches past the words' end reads them twice.
- **Instead:** `lqUnit` rounds as the page does; less shift and a wider band, half the bend for `.selbtn`.

## 2026-12-25 · performance: drawing the page unseen before the first opening grows in
- **Tried:** the page waits at opacity .004 instead of 0, so that its first drawing is done before the growth (first opening only).
- **What happened:** emulator, 5 pairs: longest pause 420 to 323 ms, but the editor comes 0.9 s later. L-31 in OPTIMIZATION_LEDGER.md.
- **Also:** a page address with `#` is "not found" for the app's `serve()`, so the editor came only with its 2.5 s fallback; no headless check sees that.

## 2026-12-24 · performance: giving the installed editor other files over DevTools
- **Tried:** `Fetch.enable` on the app's page address, to time two versions without building an app (tools/device/open.js).
- **Why it failed:** the app answers its editor's requests itself, and DevTools never sees them: both versions were the
  installed one. Device comparisons made with open.js before this date compared the installed page with itself.
- **Instead:** `tools/device/page.js` writes the page into an empty document of the same address.

## 2026-12-24 · performance: folds, tricks without gain
- **Tried:** `will-change: opacity` in place of `transform` on the groups of a fold; hiding the glass copies on the lock doors.
- **What happened:** no clear gain on the emulator in interleaved runs. Both left out.
- **Also:** `overflow: clip` on a group does not keep its first part's margin inside as `hidden` does (Feed, **Filter bar** moved);
  it needs `display: flow-root`.

## 2026-12-23 · performance: layers kept with `will-change: transform`, and one solid backdrop
- **Tried before:** `will-change: transform` to keep the screen's and the menu's layers at rest. It keeps them, but such a
  layer is painted for one place and size at rest, for others as a motion starts, and again as it ends.
- **Instead:** `will-change: opacity` keeps the layer without that.
- **Tried:** `opacity: .999` on the opening screen's backdrop alone, against black round corners (the browser leaves out
  what lies behind a solid part, also where the part's parent cuts the corners round).
- **Why it failed:** any solid part inside the screen does it, so dark Glass stayed black. It has to be on the screen itself.
- **Evidence:** regress `dec23-the-menu-stays-in-view-beside-the-opening-screens-round-corners`. Only whole-page pictures
  show it, a small clip does not.

## 2026-12-22 · performance: drawing a card's list, tricks without gain
- **Tried:** (1) reading the pills' and the toggles' sizes in one pass before writing either; (2) handing the browser the
  whole list's markup at once instead of one `innerHTML` per card (Feed has 131).
- **What happened:** no difference in 5 paired runs (Feed 14.2 ms before, 14.5 and 14.9 with them; Watch page and Player the
  same within .2 ms). Both taken out.
- **Not tried, on purpose:** keeping each card's finished markup from one visit to the next. It could save about 3 ms on Feed
  and App, but a card's text depends on a dozen things besides its value; one forgotten, and it shows an old state.

## 2026-12-22 · performance: timings that said nothing
- **Tried:** timing card openings with six runs at once, or without pinning the browser to cores.
- **Why it failed:** the PC has fast and slow cores; the same build came out in two groups of times, further apart than
  the change measured. Pin to the fast cores, at most three runs at once, and interleave the two builds.
- **Also dropped (Codex, Dec 21 and 22):** promoting clip paths to layers, promoting the cards after a folding section,
  and drawing larger batches near the bottom of the page: no gain.

## 2026-12-19 · catalogue: a renamed setting takes the place of the setting it replaced
- **Tried:** in `extract_catalogue.py`, the four `morphe_translate_*` rows of Morphe 2.7 (merged from live chat, flying
  comments and post translation) took the reviewed place of the first key they replaced, the Live chat translation
  sub-screen.
- **Why it failed:** they depend on no switch there, so they came out as a second "Live chat translation" box away
  from the switch and its sub-options.
- **Evidence:** regress `dec9-review-slots...`: "comments: morphe_live_chat_translate outside Live chat translation".
- **What worked / rule:** a new Morphe screen gets a place in `web/js/core.js` SECTIONS (Translation shows in the
  Comments tab); rows stay on the screen Morphe gives them.

## 2026-12-16 · The editor's own switch as a Morphe `BooleanSetting`, compiled against one pinned library
- **Tried:** `VisualEditorSettings.ENABLED = new BooleanSetting(key, FALSE, false, false)`, the extension compiled
  against `morphe-extensions-library` 2.3.0 only.
- **What happened:** Morphe patches 2.7.0-dev.4 (library 2.5.0-dev.3) turned the last constructor argument into an
  enum. The class failed to load on the phone (`NoSuchMethodError`), so no entry and two toasts. The build was green.
- **Cause:** the bundle runs against the library of the user's Morphe version, not the one it compiles against.
- **Instead:** docs/COMPATIBILITY.md rule 4 and `scripts/check_morphe_api.py`. Patching for a test needs a Morphe
  CLI as new as the patches (CLI 2.3.0 fails on patches 2.7.0 with a `NoSuchMethodError` of its own).

## 2026-12-11 · Section band fold: cards squeezed one by one, corners rounding apart from the cards
- **Tried:** (17:00 to 17:26) every card under a band animated its own height, padding, margins and borders to nothing,
  and the band's bottom corners rounded over the same 300 ms.
- **Why it failed:** each card shrank on its own, so its words piled into each other and its rounded corners squashed,
  and the band rounded while cards still hung under it (Dec 11 21:56, Max: "weird glitching ... not seamless").
- **Evidence:** frame-by-frame headless recording of Feed > Top of the feed: card heights 86 to 0 per frame.
- **What worked / rule:** fold a section as one card: nothing inside changes size; its rounded bottom edge slides up
  (clip-path on each card, the last card's bottom margin pulls the rest up), and the last corner's arc is shared by the
  band's elliptical corner and the first card's cut. An area box animates its own height with `overflow: clip` (a
  negative margin on one item of its grid did not shrink it). Measure positions relative to the list, and turn scroll
  anchoring off on `#scroller` while folding: it moved the band instead of the content below. Check `dec11-2156-...`.

## 2026-12-11 · Low dialogs under a tall phone keyboard (list-popups.js lowFit)
- **Tried:** the colour picker's square "gives up height first" through CSS (`grid-template-rows: minmax(96px, 150px)` with
  `min-height: min-content`), and the rise over the preview worked out from `scrollHeight - clientHeight`.
- **Result:** on the maintainer's phone (360 x 744, keyboard 403 px, page 341 px) Comment font color's OK row ended 10 px
  under the keyboard; in a headless browser at 412 wide it fitted, so earlier checks passed.
- **Cause:** the square never shrank (the grid's least height counted it at 150 px), and once a box is squeezed past its
  own padding the overflow undercounts what it needs (Button label's low text dialog was squeezed to a 32 px sliver).
- **Now:** lowFit sizes the square's row itself and rises from the room left (scrim height minus keyboard and padding)
  against the box's full `scrollHeight`. Check `dec11-1157-…` runs at the phone's measured size.

## 2026-12-11 · Review film band pill grey for colour codes (engine livefilm)
- **Tried:** live-preview films (Comment font color) drew each value's word in a grey band pill, whatever the value.
- **Result:** sent back by the maintainer: the colour code's pill must carry its colour, as the stories' pair labels
  already did (`kit.js labLook`).
- **Cause:** the engine's film band (`livefilm.py`) had its own pill colours and never used the editor's rule.
- **Now:** `livefilm.js` asks the page for `labLook(label)` and `livefilm.py` paints with it; a colour code without a
  look exits 3. A scan of every colour setting found no other place in the editor that shows a code in a plain pill.

## 2026-12-11 · Card title with the sub-options pill up, words running over the toggle (list-fit.js)
- **Tried:** when the pill-up layout failed because the one-line title ran into the toggle's column, retry with a larger
  `--tproom` so the toggle drops below the title's line.
- **Why it failed:** the row centres its contents vertically, so a taller side column moves the title down as well; the
  title and the toggle still overlapped on the retry (logged boxes: title line 2735–2755, toggle top 2750).
- **Evidence:** headless run with the title forced to Liberation Sans (Arial metrics, as on the maintainer's Windows PC),
  `card-titles-take-the-room-beside-them` on 42f3ecf. Reverted. Wrapping is correct there (no description, words reach the
  toggle); the check now accepts it.

## 2026-12-11 · Simulating other font metrics with `letter-spacing` (debugging)
- **Tried:** `letter-spacing` on `.row > .txt > .ttl`, injected before load, to mimic narrower or wider fonts.
- **Why it failed:** the title widths did not change at all (measured 336 px at every spacing). The style was injected too
  early or overridden; it never reached the drawn titles.
- **What worked instead:** `page.addStyleTag` after load with `font-family: "Liberation Sans" !important` (or Carlito),
  then `renderAll()`.

## 2026-12-11 · Full `engine/plan.js` run to update story framing
- **Tried:** regenerating all of `stories/plan-framing.js` after redrawing 11 stories.
- **Why it failed:** a full run also changes the framing of untouched, already approved stories.
- **What to do instead:** run it, then patch only the redrawn keys' entries into the file.

## 2026-12-11 · Editing stories by slicing source at the next `});`
- **Tried:** replacing a `scen(...)` block with a Python slice from its start to `s.index('});', i)`.
- **Why it failed:** stories contain inner `});`; the slice stopped early and left fragments behind ("return outside
  function").
- **What to do instead:** slice from the story's start to the start of the next top-level `scen(` / comment block, or use an
  exact old-string replacement.

## 2026-12-11 · Refilming a review batch after a shared-file change
- **Tried:** `review.js` refilms every story whose story-plan hash changed; a shared file (kit.js, section-order.js)
  changes every hash.
- **Why it is a problem:** new film hashes reopen stories the maintainer already approved ("Redrawn since your verdict").
- **What to do instead:** upload only the sent-back stories' films, and keep the approved keys' `film` hash in index.html
  equal to their verdict's `film` (patched from the page's `verdicts` collection).

## 2026-12-10 · Glass: Customize captions thumb aims at the old option on quick taps (three reports)
- **Tried:** (1) report 1: `lqRestore` was made to stop putting back its saved style, and a "thumb" look fill is only hidden (`lqhide`, `_lqThumb`) instead (5c0e199, Dec 10 ~16:00). (2) a second round held the dialog's place while Single / Bilingual changes its parts (e9031bf, `capPin`). (3) report 3 (Dec 10 19:50) found the real cause.
- **Why it failed:** the guess was wrong twice. `lqFillRect` finished only `transform` transitions of a thumb, but the captions thumb slides by `left` / `width`, so the glass kept aiming at the old option until the hidden slide ended.
- **Evidence:** 5c0e199, e9031bf, 215c76b; check `dec10-1950-customize-captions-glass-goes-straight...` reads every frame, not the end state.
- **What worked / rule:** `LQ_MOVES` (left, width, top, ...) lists every geometry property that moves a thumb; later `motion.js MOVE_PROPS` / `isMove` is shared by `lqFillRect` and `list-glide.js thumbSettle` (42f3ecf). When a glass bug appears "only on quick taps", assert on each frame during the slide, not on the settled state, and sweep the whole class of moving properties.

## 2026-12-10 · Timestamps / When paused: second tap shrinks the phones (App view only)
- **Tried:** reproduced headless on Linux Chromium with all window sizes, taps on the title and the switch, quick gaps, the New tab, and locked hides. Nothing reproduced.
- **Why it failed:** the cause depends on font metrics. On Windows fonts, `kit.js fitDev` sized a new pair's labels for the largest layout, but `layPick` chose another layout (top not 6% larger), so the scale did not match its labels; the next round (`memoLay`) sized for the real layout and came out 2% smaller.
- **Evidence:** reproduced locally only by forcing the font to Carlito/Caladea; measured and confirmed on the maintainer's PC (headless). Fix 61d7abd, check `dec10-2129-pressing-a-story-s-card-again...` (fails on old code).
- **What worked / rule:** settle picks the layout with labels sized for the largest, then sizes labels for the chosen layout and keeps it (`settledLay`). For "only on my machine" layout bugs, force other font metrics (see the Dec 11 font entries) before concluding "not reproducible".

## 2026-12-10 · Relock: reads interleaved with writes, and relocking cards redrawing lock parts
- **Tried:** relock plays the unlock doors backwards (0d77b7a). The Dec 10 16:28 round then found the spam-tapping check failing at 53 to 63 forced layouts, and the Needs line / Take me showing during the closing animation.
- **Why it failed:** relock read layout between writes per row; the lock parts were redrawn while the card was still relocking.
- **Evidence:** 3cc04b8 (check: relock keeps lock line and Take me away while the lock closes), c67cf5a (settings locking together are measured once), `relockQuiet` / `relockWoke` in list-render.js.
- **What worked / rule:** batch all reads before writes in unlock and relock (`unlockMorph`, `titleReflowAll`, `relockMorph`); a relocking card omits `need3` / `goto` until `ULK_MS`, then fades them in.

## 2026-12-06 · Glass words turning black, sinking 1 px, and a seam line
- **Tried:** the three colour passes of the Full glass were joined with `feBlend screen`; then a plain transform on the word copy; then a seam fix.
- **Why it failed:** `screen` also unions alpha (grey .76 became ~.99, i.e. black); the 1 px sink came from the copy's supersample (CSS `zoom` plus `scale(1/ss)`), which is raster-only and environment dependent, not a layout shift (Range rects and baseline probes were identical). Plain transforms and swell scale do not shift text, only zoom does. The seam came from `lqBendMap`'s sideways band starting at 1/3 strength in parts narrower than twice `RIM_BAND`.
- **Evidence:** 42096c7 (alpha-sum join, `lensSplit`), 9982249 (`lqZoom` only while draw base > `ZOOM_ON` .6, off below `ZOOM_OFF` .4), 738f3a5 (second always-zoomed copy for the part nearest the target), ec50f62, 64d093c; check `glass-lens-words-keep-their-colour-and-place` (frame screenshots decoded in-page, ink centroid per word).
- **What worked / rule:** measure glass text bugs with dpr 2 frame screenshots and per-word ink centroids (finds 1 device px shifts). What the glass writes (`.lqbub`, `.lenscopy`, `lq*` classes) is drawing, not content: observers and "last child" rules must skip it (7268a05, check `pressed-glass-moves-nothing-under-it`).

## 2026-12-04 · Card titles wrapping with room left (clean design) and the title/lock/pill layout
- **Tried:** round 1 (b6add80): let the title run into the empty part of the side column (`.tfit`) and keep the last word with its lock/New/kid pieces off the words (`.tsplit`). Round 2 (e0ab77e): one lock on the control, `.tpill` at the side column's top right. A sliding FLIP for words of cards whose lock came or went was replaced.
- **Why it failed:** the sliding FLIP made words cross each other; a title refit on every tap laid the page out twice as often (fixed by caching, 3930fc5); GitHub's fonts made a car-display pill take its own line (d1a91bb).
- **Evidence:** b6add80, ef178c5 (words fade out where they were, in at the new place), e0ab77e, 3930fc5, d1a91bb; check `card-titles-take-the-room-beside-them`. The maintainer picked option A (pill at the side column's top right) over B (under the toggle) and C (end of description).
- **What worked / rule:** fit order: whole title on one line, else split; verify on the laid-out card with a 6 px gap and descriptions folded (`.tmeas`) so selecting a card never flips its title. Genuine wraps remain at 412 px (about 6 cards). The App view headless uses a non-Roboto font, so some titles are checked on web only.

## 2026-12-03 · Card growth: five rebuilds of how a card opens into its screen
- **Tried:** (1) animated rounded `clip-path` on `#scroller`; (2) editor `scale(sx,sy)` plus `borderRadius` keyframes with a `#scroller` counter-scale (40eadc5); (3) constant corners, no radius keyframes, picker painted after growth (da863d9); (4) square corners once the screen reaches page width (b8b52d7, 8f4a729); (5) uniform scale plus translate with both layers clipping, stretching nothing (45c6390). It then took further rounds on what is drawn during growth (20c52f1, c95da11, 85261a2). About 6 rounds of reports in 3 days.
- **Why it failed:** (1) re-rasterised the mask every frame (no-clip growth ran about 60 fps). (2) The counter-scale re-rastered again. (4) `--spring-soft` overshoots, so the 20 px corners showed twice at the top bar and then showed the black page once the menu was hidden. The lag was first blamed on ESM modules; measurements showed 0.1.23 was not slower. The real cost was GPU raster and layout of the new screen inside the tap, not script.
- **Evidence:** headless raster 250 to 90 ms (round 1 fix), App 199 to 141 and Feed 216 to 112 (technique 5), then App 91, Feed 104 after not unfolding `.kids` during growth. Emulator: corner flash 12/12 runs to 1/8; dropped frames Feed 34 to about 20 at CPU/4; the tap laid out only the first page, Feed tap about 1200 to 370 ms headless. The preview round was closed with "good enough".
- **What worked / rule:** measure on the emulator before guessing a cause; animate only transform and opacity (check `card-growth-moves-only-transform-and-opacity`); a new screen's sub-options must not unfold via a `grid-template-rows` transition while the card grows (`transition none` when `!sameSec`); lay out only the first page in the tap (`growWaitArm`, `growHold`, `growRelease` in list.js) and the rest when growth ends; tune per glass level (`growLevel()`). The debug tracer costs about 10 dropped frames per open, so stop it before measuring. `card-opens-with-its-growth-right-after-back` is flaky on old code too.

## 2026-12-03 · Movies section still on Home: filter guess before logs
- **Tried:** blamed the toggle; found the setting lives in "Hide layout components" while most hiding is in AdsFilter ("Hide ads"). The maintainer had Hide ads on, so the cause was upstream; the shelf later vanished on a refresh.
- **Why it failed:** the first draw of a cached feed slips through; no phone log taken.
- **Evidence:** a0c2ae5 (`alsoIn`, `partMissing`); check `settings-done-partly-by-a-missing-patch-say-so`.
- **What worked / rule:** a card names the other patch that does part of a setting (5 known). Only take a phone litho log when the shelf shows again.

## 2026-12-03 · Catalogue watcher: scrambled branch and PR 403
- **Tried:** daily cron on main; manual dispatch pushed `auto/morphe-catalogue-v2.5.0-dev.11`.
- **Why it failed:** main's old extractor did not know Morphe 2.5 screens (dev.10 #5751 moved 393 settings), so the branch is scrambled; PR creation returned 403 because the repo setting "Allow GitHub Actions to create and approve pull requests" was off. The cron had not fired by Dec 3.
- **Evidence:** fd78c8f (extractor `load_screen_defs`, placement pin; re-extract reproduces the old catalogue exactly).
- **What worked / rule:** never merge the scrambled auto branch; scheduled runs only fire from the default branch; the watcher now skips only if a PR exists and force-pushes the branch.

## 2026-12-03 · Engine: framing and pills shrinking the phones (rounds 1 to 10)
- **Tried:** deep fades to put pills in the faded bottom, labels beside the phones, pills under the phones, kept-room pills. Rounds 8 and 9: 18 of 83 stories were rejected for smaller phones.
- **Why it failed:** `kit.js pillUnder` only allowed `ENGINE.pills` (pillsAll never ran); a framing that shrank phones was judged worse than today; pairs reserved 4 px twice (black under != black above).
- **Evidence:** public b80d8a8, d53b41f, 9884283, 50d78e6; check `round-8-phones-fill-the-preview-and-pills-read-well`, `round-9-pills-sit-midway-and-stories-follow-the-code`. A scratch sweep measured 215 pairs; 48 width-limited pairs stay with black under (accepted).
- **What worked / rule:** never shrink the phones (forbidden framing); use the strip under the phones to enlarge them (`fitScale`, `TOP_COST` 1, `keepToday()` at the shallowest cut); faded-bottom pills sit midway (`pfPlace`). A rejection in one review round can mean "the other round is better". The checks must flag what the maintainer finds by eye: the seekbar overlap persisted until `seekFit` covered every part.

## 2026-12-03 to 04 · Text check: one description per toggle state
- **Tried:** rewrites written per state ("Hides X" / "Shows X").
- **Why it failed:** the maintainer wanted ONE description per card that reads true under both toggle positions; also rewrites dropped Morphe's Off-state detail and "original is better" came three times.
- **Evidence:** eaf29f1 (shared classes), a31f4f9 (`normSum` as code), a4c098b; check `clean-design-words-follow-the-text-plan`.
- **What worked / rule:** keep Morphe's wording, only reorganize it; hide/show = noun phrase of the part and where; inverted "Disable X" = what On keeps; on/off = what On does. Keep Off-state sentences, plain words, comparison sentences ("instead of") untouched. Every verdict must refine `normSum` / lint, not just the card.

## 2026-12-02 · App name "Custom" story: a hitch at the end, reported twice
- **Tried:** round 17 made the red/scale flash its own composite-"add" animation so a moving part keeps moving (fbec778). The maintainer replied "not fixed".
- **Why it failed:** the hitch was in the list card, not the story. `holdRow` grew the row to its height with the description still folded, then `unfold()` opened it 2 frames later, so the card went 86 to 129 and then jumped to 171.
- **Evidence:** fix 058003e (`unfoldedHeight(row)`, `SUM_UNFOLD_MS` 330); check `a-card-whose-description-grows-grows-once-without-a-jump`.
- **What worked / rule:** when motion is reported as a hitch, film the list card too, not only the preview.

## 2026-12-02 · Glass liquid press: three rounds to settle timing and what was cut
- **Tried:** round 1 picked on arrival; round 2 picked at pointerup but the glass jumped on long frames and Reset's glass was cut when its popup opened; round 3 hold-to-reorder on tabs; later rounds tuned wheel warp and split.
- **Why it failed:** the trusted click toggled back (blocker matched the old box); measuring inside the tap broke `tab-tap-lays-out`; the glass hid under `#dlg`; "warping" meant text bent into the pill edges, not colour aberration.
- **Evidence:** 5e493eb, 06af550, 813aa81, 238c953; `body:has(#app.vediting)` restyled the whole page on each change (about 40% of every tap, "tapping on and off quickly freezes").
- **What worked / rule:** pick at pointerup via `lqPick`, defer re-aim to the next frame, match the control by `kind.find()`, count long frames as `STEP_MAX` 25 ms, use a `body.vediting` class instead of `:has()` on a large tree. Take the maintainer's word for names of effects.

## 2026-12-02 · Phone-only missing glide and flashes from Morphe's late availability answer
- **Tried:** round 9 `afterGlides(commit)`; round 11 simulated the late answer in the web preview; round 14 `__availLive` using the catalogue's guess.
- **Why it failed:** Morphe's `morpheAvailability` / `morpheSetValue` redrew the list mid-glide, and the swipe speed bar restarted; each unlock waited about 0.6 s for the answer.
- **Evidence:** 7d90e4a..2be6419, 921fcb2.
- **What worked / rule:** redraw only if the scene output changed (`commitAnswer`, `stageDiffers`); simulate Morphe's late answer in the preview so phone-only flashes can be seen.

## 2026-12-02 · App refresh rate choices hard-coded
- **Tried:** round 9 `DEVICE_REFRESH_RATES [60,90,120,144]` assumed for the maintainer's phone.
- **Why it failed:** the maintainer rejected it: device-dependent choices must come from the device and Morphe's code.
- **What worked / rule:** never hand-pick values for choices that vary by device; if the phone differs, check it is normal.

## 2026-12-02 · Wrong names in replies
- **Tried:** wrote "Avoid the camera cutout" for "Keep player below display cutout".
- **What worked / rule:** use exact catalogue titles.

## 2026-12-01 · Search/Settings buttons popping in: round 5 made it worse, round 7 copied Watch later
- **Tried:** round 5 changed the button's own unfold (content-box width, padding, transition none, follow loop, refit) and stopped the ghost's flash. Round 6 reverted all of it and only fixed the outline (`_fitRest` hold). Round 7 replaced that with `.boxring`, as Watch later already worked.
- **Why it failed:** the maintainer: "animations got even worse... you changed things I didn't ask too".
- **Evidence:** 49eafe5 (revert), 576e0b2 (`boxring`, `scenes/nav.js added()`).
- **What worked / rule:** fix only the thing named; when one sibling already behaves right, copy its mechanism instead of inventing one.

## 2026-11-30 · Scroll flashes: list top for a frame, and glass flashing on scroll (several guesses, then the real cause)
- **Tried:** two rounds on glass: lens dealt by scroll position and viewport tests (liquidSync), then liquidSync made independent of scroll/slide position (LENS_CAP 12, observer ignoring no-op class writes). The flash on fling stayed.
- **Why it failed:** the glass was not the cause of the top-of-list flash. `rubberBand` fling's first animation-frame time can be earlier than `t0`, so `x < 0`, `FLING_POS[-1]` is undefined and `scrollTop` becomes NaN, which draws the list top for a frame.
- **Evidence:** reproduced in the Android emulator by a remote session; fix d53b06d / 5aede7b clamps `x >= 0` wherever `now() - t0` is used and makes `scrollTo` ignore non-finite values; checks `fling-never-jumps-to-the-top` (75edd70, 9fbecca) and `scrolling-any-page-never-changes-the-glass` (15642c8, ecf9a05).
- **What worked / rule:** a symptom that looks like a rendering flash can be a bad number in scripted motion; log the scroll value per frame before touching layers. Glass lenses must not depend on scroll position.

## 2026-11-30 · App card: Back hitch and tab label wrap (two guesses at the cause)
- **Tried:** test 22 moved the card growth clip-path from `.editor` to `#scroller` (`a._clip`), hitch 2 of 20 to 0 of 40. The maintainer still saw a hitch on the App card's Back swipe, so `barMorphStart` was changed to stop toggling html classes (it set `menupage`/`pickopen` to measure, a whole-page restyle). Tab labels: a per-frame requestAnimationFrame version of the label darkening failed on the phone because the main thread was busy rendering the new tab; replaced by dark copies cut in 6 px strips with precomputed opacity keyframes on the compositor (`inkPrep`/`inkRun`).
- **Why it failed:** rAF-driven visuals share the main thread with the screen render; measuring layout by toggling classes on `html` restyles everything. Two-word labels wrapped because the copies used a rounded `offsetWidth`.
- **Evidence:** d983b86, 8d270f5, dcf84e8, 9d2192f, 034bfe7, 29c37b9; checks `tab-labels-stay-on-one-line...`, `back-swipe-on-the-app-card-starts-without-restyling-the-page`.
- **What worked / rule:** drive motion with WAAPI/compositor properties (transform, opacity, clip on the scroller); copies that must not wrap use `width: max-content; white-space: nowrap`.

## 2026-11-30 · ES modules refactor: byte-identical pictures and CI verdicts
- **Tried:** comparing pixel-exact captures before and after each phase; relying on the CI job "Editor checks".
- **Why it failed:** the same code on two runs gave 495 of 21,476 differing items and a third run counted 206 more, from machine timing. CI hit its 30-minute job timeout on every push since Nov 30, so it showed cancelled with no verdict (also before the refactor).
- **What worked / rule:** tolerance compare (24 levels on small pictures), an unstable list, and a recheck that needs a difference in every pass and none within a commit (167d837, 17a1c4a, 29446d0); run full captures on the PC, not the 4-core cloud. Never edit a tool while a run uses it. CRLF checkouts broke the `tools/esm` checks on Windows (b3405a8).

## 2026-11-29 · App view: main menu flashes after Back, then a card opens (seven rounds, one release that did not fix it)
- **Tried:** the flash was reported Nov 28 ("Misc, Back to menu, enter Browsing: a flash of the main menu"). Round 0 (v175, Nov 28): `settle()` at pointerdown, click re-aimed at the card under the finger, growth taken from the click instead of `cardTap`; found in headless Chromium and shipped as test 19, reported not fixed ("flashing continues"). Phone rounds 1 to 6 with a per-frame debug watcher (Nov 28 evening): (1) a press during a Back motion no longer ends it, the click settles and starts the growth in one task; (2) the menu is not rebuilt on the tap that leaves it, top bar parts fade in with the growth, a press hurries the slide; (3) a quick tap waits for the slide (the phone's click arrives 30 to 45 ms after the press), the menu glass is dealt at rest before a swipe; (4) shorter hurry pause, swipe-start glass deals the menu only; (5) the slide ends on the editor's own `transitionend` instead of a timer; (6) a Back key counts as a motion in progress (a lost tap, 1 of 13 runs). Round 6 was released as v0.1.20 before its phone check, on the maintainer's word.
- **Why it failed:** every round fixed a real leftover (an extra menu-page frame, blank glass chips, a cut slide, a lost tap) but none was the flash. Two process faults hid this: all confirming phone runs had the per-frame debug watcher on, which changes timing, and the phone was still running a local debug build (0.1.99) rather than v0.1.20, so the release was never what was tested. Earlier checks looked at the moment of the tap, not the tail of the growth.
- **Evidence:** old-repo rounds 1 to 6 (new repo equivalents 1cdcd1c, 0677c51, 135b758 + f16ff9d, 28d3f8f, f75e46d, f8b0e51). Round 7 (Nov 29, debug off, 90 Hz screen recording, `input` taps): flash in 25 of 52 runs, all Back kinds, only when the tap came within about 0.6 s of Back; never at 0.75 s or later; one frame (~11 ms) of the whole card menu, about 300 ms after the growth starts. Round 8 (live CSS patches over a debug connection): page state never showed the menu, so it was the compositor. Round 9 (Chromium tracing): at ~92% of the growth Chromium builds a "Synthesized Clip" mask layer for cardGrow's `clip-path`; in flash runs it was drawn with 0 of 4 tiles ready, the screen dropped for a frame and the menu (forced visible during `.cardgrow`) showed through. Clean runs: 4 of 4 tiles ready.
- **What worked / rule:** `cardGrow` `covered()` adds `html.grown` at `GROWN_AT` (.7) of the duration and `html.inapp.cardgrow.grown #picker { visibility: hidden }` puts the menu away once the screen covers it (old repo 74c64b0 / new 1a210de, shipped as v0.1.21). Check `menu-is-put-away-once-the-growing-screen-covers-it`. Rules: for phone-only UI bugs record the real case first with debug OFF, then test fixes with live hot patches (wrap `ed.animate`, inject style) and compositor tracing, and only then write code. Before any phone test, pull the installed app and confirm it contains the code under test. Never release a fix before its phone confirmation. Never change a glass lens in the frames where a layer is made or dropped. CI-only failures of layout checks came from fallback fonts (Google Fonts aborted); `tools/fonts.js routeFonts` serves Roboto (4b20602).

## 2026-11-29 · Glass lens on toggles and wheels: backdrop-filter url() lens showed no change
- **Tried:** v180 and earlier used `backdrop-filter: url(#lens)` on thumb layers; v180 put clear lens layers above the words.
- **Why it failed:** the maintainer saw no change on the phone or the web; backdrop url filters are not reliable (`lensOK`). Words sat above the lens so nothing bent.
- **What worked / rule:** v181 moved to word copies (`.lz7 > .lzi`, `.wmag`) bent by plain `filter: var(--lens7)`. v182 then dropped the at-rest lens: Skia samples a displacement map nearest-neighbour, so a CSS-pixel map at device pixel ratio 3 showed stair steps; the map is built at device pixels (`lensMap`), bends only while moving, and the original text is hidden (`.lensing`) so words are never doubled. v183 limited the lens to items under it (`lensItems`/`lensOver`); amount 6 melted the words, 4.5 stayed. Check `glass-lens-bends-only-while-moving`.

## 2026-11-28 · dialogs and colour: plain native boxes (reported twice)
- **Tried:** letting Morphe's confirmation dialogs and the phone's colour picker appear natively.
- **Why it failed:** a plain white box opened ("Videos hidden, all time"), then the native colour box opened and the preview vanished.
- **Evidence:** v174 (`confirmChange`, `NativeDialogMirror`), v178 (`colorPop`, `colorLive`); check `colour-settings-picked-in-the-editor-with-the-preview-live`.
- **What worked / rule:** draw every Morphe dialog in the editor's design; any `Setting` with a custom-availability class must bind the passed setting in the extractor (theme custom colours were always "available").

## 2026-11-28 · App view: card opens without its growth after Back (fix passed headless, not on the phone)
- **Tried:** v175 `settle()` plus clicks re-aimed at the resting card (test 19). The headless check `card-opens-with-its-growth-right-after-back` (32 cases) passed.
- **Why it failed:** it fixed a real race (growth took its card from `cardTap`, which the Back slide cleared) but not what the maintainer saw. `settle()` at pointerdown itself drew one frame of the plain menu page.
- **Evidence:** menu-handover round 1 (old 90c87d9 / new 1cdcd1c). The check later grew to 50 cases with `direct` cases (no menupage frame). It flakes 5 ms over budget headless since d983b86 and on CI.
- **What worked / rule:** never report a phone-only bug fixed from desktop checks alone (the maintainer's rule, Nov 28). Phone rounds use the debug run switch and `window.__trace` (see ARCHITECTURE).

## 2026-11-28 · Glide landing jump on toggles, tabs and pills
- **Tried:** swapping the goo-filtered glide layer for the static part in one 140 ms fade after the colour stopped.
- **Why it failed:** the goo filter draws the colour rounder and about 1.5 px larger than the real fill (no check icon, no Glass border), so the swap looked like a frame drop. The layer was also a `span`, so `.lt7[data-at=l] > span:first-of-type` styled it and the left label only changed after the glide.
- **Evidence:** slow-motion film (CDP `Animation.setPlaybackRate` .1); old jumps up to 367 px, new 0; check `toggle-glides-land-without-a-jump` (still flaky on CI later).
- **What worked / rule:** `glide-layer` tag never span/b/i; from `GLIDE_LAND` (240 ms) before the end an unfiltered settle copy fades in under the goo layer, then the goo fades out.

## 2026-11-25 · coverage: sub-settings counted as "shown" but doing nothing (lights-only class)
- **Tried:** counting a sub-setting as covered whenever its parent has a preview element (`lights(k)`).
- **Why it failed:** RYD Estimated likes, Feed thumbnail like count and about 47 others looked covered but their preview changed nothing.
- **Evidence:** v155 audit; checks `ryd-and-alert-settings-do-something`, `ryd-off-shows-its-part`.
- **What worked / rule:** each such setting needs its own story from upstream code. Open list of remaining tabs is in OPEN.

## 2026-11-25 · class clash and whole-preview flashes
- **Tried:** reusing the class `.lk7` in a story (RYD like pill); flashing the parent for every sub-setting.
- **Why it failed:** `.lk7` is the lock overlay (absolute, inset 0), so the pill vanished under it; a parent part covering the whole preview (danmaku layer) flashed with no purpose.
- **Evidence:** v155 (`lkc7` used instead), v154 `coversStage`; check `flying-comment-settings-no-whole-flash`.
- **What worked / rule:** grep a class before reusing it in stories; settings whose story acts away from the parent's part go in the `AWAY` set.

## 2026-11-25 · README media: first image changed to a still without being asked
- **Tried:** regenerating README media; the hero GIF became a still.
- **Why it failed:** unrequested change; the maintainer made "never change what was not asked" permanent.
- **Evidence:** `tools/check_readme_media` (GIF exists, stays animated, no image reference swapped to a still unless the commit says so).
- **What worked / rule:** review each diff hunk against the list of requested items before committing; regenerate only media tied to requested items.

## 2026-11-24 · tests: skipping checks for one round shipped a crash
- **Tried:** the maintainer asked to skip all checks for round v136; nothing was run, only small edits.
- **Why it failed:** a `const` was used before its line in the "Playback in feeds" story, so that story had no animation at all, and phones were clipped.
- **Evidence:** v137 ran the full animcheck and found both; the skip rule was later made general (tests only on request, but "fix it everywhere" requests are tested).
- **What worked / rule:** even when told to skip tests, run a node syntax parse of every edited file, read edits twice, keep changes small, and say plainly that runtime errors are possible.

## 2026-11-24 · publishing: App view page left out of the preview publish (v135 to v147)
- **Tried:** each preview publish listed the web files but not `app/index.html`.
- **Why it failed:** App view ran the v134 CSS with new JS, so new controls (the Import / Export pill) were unstyled. It looked like a CSS bug and was reported more than once.
- **Evidence:** found at v148; now written in `editor/CLAUDE.md`.
- **What worked / rule:** every publish must include `app/index.html` (styles inlined). When App view looks unstyled, check the published file list first.

## 2026-11-24 · comparison layout: pair shape stuck from the first draw (reported twice)
- **Tried:** v146 added `pairMemo` so a pair keeps its layout between rounds; a second round fixed the memo key to include the compared values.
- **Why it failed:** a pair's own first `fitDev` calls wrote the memo and the next call in the same pair reused it, so a layout chosen mid-draw (labels beside, "row") stuck for the whole wait; labels were also cut at 100 ms in 7 comparisons.
- **Evidence:** v151; check `comparison-layout-settles-first` (8 failures before the fix, every story key from the Home tab).
- **What worked / rule:** `pairMemo.gen` must differ from the current pair, so the memo only carries over between rounds. Draw the waiting side inside `drawSides` before the single `fitDev`.

## 2026-11-24 · motion: popups and glides that were not smooth (three rounds: v145, v147, v148)
- **Tried:** spring on presses and popups (v145), then popups from the tapped button (v147), then 1.5x faster popups (v148). In between: v135 compositor-only glides, v146 text cross-fades.
- **Why it failed:** popup frames animated clip-path and background-color (repaint every frame); a chosen chip's glass lens made a stacking context so text sat under the moving fill and popped grey then white; the glide end showed a pop because animation finish events run before rAF; tab labels used `mix-blend-mode`.
- **Evidence:** v147 `GLIDE_HANDOFF = 140`, `--tab-ink`; v148 `settled()` at glide end; test with a 6x CDP CPU throttle. Check `glide-end-no-pop` could never reproduce the race headless (still flaky).
- **What worked / rule:** animate only `transform` and `opacity`; put scrims on a pseudo-element faded by opacity; drop the lens during glides (`.gliding > :not(.glayer)`); never read computed colours right after a state flip (use `settled`); never animate `transform` on `.c` parts (use `scale`).

## 2026-11-24 · scrolling: top bar not showing, list jank, card-open flash (v149, v151, v159, v164)
- **Tried:** v149 `barCheck` after scroll, finger up and resize; v151 own touch scrolling (SCROLL_K .8, Android fling); v159 finger-only bar; v164 `__ownMove` and `barFollow`.
- **Why it failed:** `holdRow`'s programmatic-scroll ignore window swallowed the scroll-up; scroll anchoring moved `scrollTop` and was read as a gesture; `--g-art-y` set on `.app` was inherited by about 650 elements (restyle on every bar toggle); `--g-art-x` was measured with `getBoundingClientRect` while the editor was scaled by `cardGrow` (green block 210 px off); the hold look started 25 percent in, so slow swipes popped the hold line; closed menu held under the growing screen faded out when `cardgrow` ended.
- **Evidence:** v164 checks `top-bar-and-list-follow-only-the-finger`, `hiding-the-top-bar-restyles-little` (5 ms to 0.5 ms), `glass-backdrop-stays-behind-the-preview`, `swipe-start-shows-no-hold-flash`, `menu-card-opens-without-a-flash`.
- **What worked / rule:** only finger and fling scrolls drive the bar; use layout px (`layoutPos`), never persist screen-rect measurements into CSS vars; non-inherited `@property` for per-element vars; `cancelPress()` once the list moves 8 px; a system back swipe starts as a press, so `pointercancel` clears `cardTap`. Headless cannot show phone raster jank.

## 2026-11-24 · stories drawn from titles instead of upstream code (22-point round)
- **Tried:** stories drawn from titles and descriptions (video action bar layouts, post buttons, feed cards, glass nav bar, expandable cards, You-tab filter).
- **Why it failed:** pictures contradicted what the patch does (e.g. CLASSIC puts Subscribe first in the pill row; TWO_ROWS has its own row below the channel row; nav bar margins and radius follow fixed dp rules).
- **Evidence:** v134 and v154 rounds rewrote them from the Java.
- **What worked / rule:** read the patch's Java first (enum Javadoc, filter groups, constants) before drawing. Later rounds did the same for Select text, Search comments, Quick actions margin and the Niconico settings.

## 2026-11-24 · glass: performance and look (v124 to v126, repeated reports)
- **Tried:** lab-art backdrop and backdrop-filter on cards, tracks and locks.
- **Why it failed:** "does not look like the option I picked", and a high-end phone got the slow-device warning; large scrolling surfaces with backdrop-filter are costly; lab art was not wanted at all.
- **Evidence:** v125 and v126 rounds (Nov 23).
- **What worked / rule:** never put backdrop-filter on anything large that scrolls; lens only on top bar, tabs, dialogs, menu, snackbar and up to 6 thumbs in Full tier; keep the darker original glows; warn only for detected low-end devices (8+ cores never). Glass strength is two numbers: `--g-k` and `GLASS_K` (.7).

## 2026-12-23 · the list flashes as a section finishes folding
- **Tried:** (1) turning the arrow without a layer; (2) leaving the end of the fold out of the list's own refit.
  (3) layers for the cards from the tap, then from `pointerdown` (`cardLayers`).
- **Why it failed:** (1) and (2) removed redraws, but every frame of the fold still drew the whole list again; the emulator's films
  kept the blank (6 of 6 for "Bottom area").
- **Evidence:** the clean-up run one step every 400 ms blanked at none of its steps: the blank came as the movement ended.
- **What worked / rule:** content that moves needs a layer of its own before it moves, and keeps it. With (3) the first fold's
  first frame still blanked (6 of 6 films), though the layers were there 150 ms before the click; with layers from when
  the screen stands, 0 of 6. So every card has one from when it is drawn (base.css `#list`).

## 2026-12-23 · drawing a menu card's screen while the finger still rests on it
- **Tried:** `quickSection` 40 ms after `pointerdown`, first on a timer, then counted in frames.
- **Why it failed:** the WebView holds timers back while a finger is down (148 to 203 ms on the emulator, after the click;
  headless Chromium does not). Counted in frames it did run before the click (6 of 6), but the growth began later: Feed 405
  against 271 ms after the lift without it (8 films each in turn on the emulator).
- **What worked / rule:** nothing yet. Less script in the tap is no proof of an earlier frame: film it on a device.

## 2026-12-23 · a universal rule behind :has() or an attribute on a part that changes often
- **Tried:** `#list:not(:has(.typing7)) > .group > * { will-change: transform; }` (the cards' own layers, pull request 43).
- **Why it failed:** the look was right, but every part put into `#list` or taken out made the browser style all of it again:
  1302 parts, 14 ms instead of 0.2 at full speed, in every redraw. No check saw it, as nothing looked wrong.
- **What worked / rule:** no `:has(...) > *`, `[style...] > *` or inherited custom property on `#list`, `#content`, `.editor` or
  `<html>` for something that changes in use: a class on the part itself. `dec23-a-change-of-one-part-styles-that-part-and-not-the-screen`
  counts the parts.

## 2026-12-23 · leaving the menu state straight for the growth in a card's tap
- **Tried:** `setMenu` going from `menu` to `growing` at once, to spare hiding and showing the menu.
- **Why it failed:** 8 parts fewer styled, but the tap's scripts took longer (133 to 204 ms, best of 5, CPU 4x slower).
- **What worked / rule:** nothing; taken out. Compare in turn in one browser (old, new, new, old) and by CPU time.

## 2026-12-24 · three ideas for the work of one tap (headless, a quarter of the speed, old and new in turn)
- **Tried:** (1) the glass's word copies built once per quick value tap, and repeat lens deals skipped; (2) no width motion of the
  value pill's thumb, no ring on the preview, no row colour; (3) after a tap only the changed cards measured, not the whole list
  (`fitLines`), with a set of touched cards kept by the list's observer.
- **Why it failed:** (1) work 717 against 730 ms and 946 against 941. (2) Fewer layouts (62 to 43), no less work on the main thread.
  (3) Leaving the pass out altogether gives about a tenth, but the version that stays right gave 923 to 927 on Player, 576 to 567 on
  Comments and 961 to 881 on Feed: too little for the bookkeeping it adds.
- **What worked / rule:** stub the part out first: that is the most it can ever give. A value tap costs the same in Original as in Glass.

## 2026-12-24 · speed measured only on a page that had been used already
- **Tried:** every round timed or traced taps in one page, most of them on a second opening, and called first openings fixed.
- **Why it failed:** after a fresh start the graphics side builds each drawing program on its first use, 20 to 50 in one tap, and keeps it.
  Only the first opening in a new browser or a new app process shows it; script and layout times look the same.
- **What worked / rule:** count programs in a new browser per scenario (`tools/cold/cold.js`); on a device, `force-stop` before every opening
  that is called first. A new motion or a new kind of control belongs into the rehearsal (`web/js/rehearse.js`).

## 2026-12-24 · warming up with hand-made samples
- **Tried:** one sample row with a toggle, unlock doors, a wheel and pills, shown unseen at the start.
- **Why it failed:** programs belong to exact combinations of shape, clip, shadow and filter: 51 went to 29 only. The glass on a copy
  under the page also ended at once (`lqGone`: covered, out of a finger's reach), so nothing of it was drawn.
- **What worked / rule:** the real screens, drawn ahead anyway, going through the real motions: 51 to 7.
- **Also (Dec 25), the fonts:** the test machines had no Japanese, Korean or emoji fonts, which a browser loads at their first character.
  With them (`fonts-noto-cjk`) the first characters took about 10 ms here, on the emulator under 2 ms: loaded ahead (`SCRIPTS` in
  rehearse.js), but not what made the first tap slow. One single run had suggested so (312 ms against 195): repeat before believing.
- **Emulator, five fresh starts each:** longest pause of the first tap on Niconico comments 197 ms (0.1.45) to 100, later taps about 70.
  What is left is drawing: more pieces than at a later tap (51 to 58 against 35), next to no program building.

## 2026-12-22 · a lighter glass for quick taps
- **Tried:** taps under 100 ms slid the thumb or scaled the button without the glass, to save work.
- **Why it failed:** nearly every tap is that quick, so the glass was gone in daily use; Max saw a regression.
- **What worked / rule:** make the full glass cheaper, never leave it out. `dec24-a-quick-tap-on-a-glass-control-plays-the-full-glass`.

## 2026-12-25 · speed work compared only by screens at rest
- **Tried:** speed changes since 0.1.41 were checked by timings, layer counts and pictures of finished screens.
- **Why it failed:** seven motions had become shorter, plainer or uneven, and no check looked at a motion's course.
- **What worked / rule:** film the motions of the last release and the new version on a stepped clock and lay them side by side before a
  release with speed work; compare duration and curve of every animation too. The look and the motion stay, only their cost may change.
  `dec25-speed-work-leaves-the-motions-as-they-were`.

## 2026-12-25 · four ideas for the rest of a tap (figures: OPTIMIZATION_LEDGER.md L-26, L-27)
- **Tried on paper or in a copy, each measured first:** not drawing the preview when it would come out the same; gathering the glass's reads per frame; one shared
  frame loop; no drawing ahead while a finger rests on the screen.
- **Why not:** only a quarter of repeated changes come out the same, for 2 of 29 ms; the reads are the layout the frame needs anyway; one pass a frame is
  about 1 ms at a quarter of the speed; the browser gives no idle time under a finger, so that rule did nothing.
- **Rule:** in a trace, a forced layout that comes first in its frame costs nothing extra. Only one after a write in the same frame does.

## 2026-12-25 · handing the Morphe and YouTube card colours out by rule (figures: OPTIMIZATION_LEDGER.md L-28, L-29)
- **Tried:** what sped up Glass (a colour written only on the boxes that paint it) for the card colours of the other two designs, 68 selectors; and keeping packed bullet lists.
- **Why not:** a part named by a changed rule costs about four times one that only inherits, so naming hundreds gives the gain back. Bullets: nothing measurable.
- **Rule:** hand a changing colour out by rule only where few parts use it. And "it cannot be avoided" (L-26) needs the test too: stub the work out and measure the ceiling.

## 2026-12-29 · the menu's picture put on by a posted message (figures: OPTIMIZATION_LEDGER.md L-50)
- **Tried:** reading the kept picture in the background and putting it on from the main thread's queue when read (31 ms).
- **Why it failed:** Android's opening motion starts with the screen's first frame, and the next frame came only after the editor's window was made: an empty screen for 0.7 s all the same.
- **Rule:** what must be seen from the start is set in `onPreDraw` of the first frame.

## 2026-12-25 · timing with the page's own 60 Hz assumption
- **Tried:** all preparation was checked in the headless shell, which runs at 60 Hz.
- **Why it failed:** on a 120 Hz display the page never got the 10 ms of idle time it asked for, so nothing was made ready there, and no check noticed.
- **Rule:** check anything that waits for idle time on a fast display too: `bench.js --gpu --hz <n>` on this computer's screen, or the emulator at 120 Hz.
