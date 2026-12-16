# Status

Current work per thread, verified results and blockers. Replace a thread's entry when it moves on.

## Thread "Fix redesign missing on latest YouTube" (branch `claude/entry-survives-library-change`, on `main` 184f943)
- **Report (Dec 16):** on YouTube 21.49.128 with Morphe patches 2.7.0-dev.4 the entry was missing and two toasts
  showed ("could not hide the list before opening", "could not add its entry").
- **Cause:** not the YouTube version and not the settings screen. Morphe's library 2.5.0-dev.3 changed the `Setting`
  constructors (`boolean includeWithImportExport` became the enum `ImportExport`); the editor's own on switch was a
  `BooleanSetting` built with the old one, so `VisualEditorSettings` failed to load (`NoSuchMethodError`).
- **Fix:** the on switch is a plain value under its old key in `morphe_prefs` (a saved choice is kept);
  `WebEditorDialog.exported` reads the export flag by either name. See docs/COMPATIBILITY.md rule 4.
- **Check:** `scripts/check_morphe_api.py` (Build workflow, every push and daily): 2 missing members on 184f943
  against library 2.5.0-dev.3, 0 on the fix against 2.4.1, 2.5.0-dev.2 and 2.5.0-dev.3.
- **Run on the emulator** (MorpheVE36, YouTube 21.44.528, Morphe patches 2.7.0-dev.4, CLI 2.7.1-dev.6): 0.1.38 shows
  the same two errors and no entry; the fix opens the editor (the saved "on" was kept), Disable and the switch save.
  Not run on the phone or on YouTube 21.49.128; an import from the editor on the new library was not run.
- **Blocker:** none. Release 0.1.39 goes through the release thread.

## Thread "Hunt and fix bugs (Dec 14)" (branch `claude/bug-hunt-dec14`, from `claude/project-thread-b8x2ef` at 018bd16)
- **What it is:** a hunt without reports from the maintainer: workers read the code and ran every preview headless, the
  thread triaged and fixed. Codex's Dec 12 commits (b4f1705 and after) were reviewed: four slips fixed, the rest judged fine.
- **Stage 1 (Dec 14 to 15), done:** 19 fixes, 18 checks in `tools/regress/checks/14.js` (`dec14-hunt-...`), each seen
  failing on 018bd16 and passing on the fix.
  - Lists: a dragged order is saved (Preferred languages, Auto-translate languages: `ordmoved` now bubbles); a colour
    button opens on a value that is no colour code; Channel tab filter and Feed flyout menu filter match their names in
    any case (`lchHas`, list-controls.js).
  - State: a saved choice that equals the catalogue default survives a reload (Video action bar layout: the YouTube
    version's defaults are applied before the saved values, boot.js); the App view in the browser keeps its changes over
    a reload (`MorpheApp.preview`); Import / Export in the app covers settings whose row opens Morphe's own editor
    (`valueType`); "Import failed" shows its text as text.
  - Touch: a second finger ends a hold; a field taken again while its card drops stays lifted; a wheel caught mid-turn
    comes to rest on a value (`wheelRest`); a trip into a section that is folding runs the fold back (`unfoldFor`).
  - App: Mark episodes watched is saved as the user's own change (`setPref`, not `setPrefs`); a held setting keeps its
    batch mark; a failed start-up shows the editor at once (`.finally`, no check); Reset changes records the value put
    back in `beforeAction` (WebEditorDialog.java `resetPending`, one line, compiled, not run on a phone).
  - Previews: a demo's cleanups run newest first (Speed / Quality change notifications chips, the Player gesture hints
    hint after Precise seeking gesture); Paused overlay buttons keeps one pause sign; a comparison whose story breaks is
    not booked again (`draw()` returns false); a caption glide runs one frame loop.
- **Stage 2 (Dec 15), done:** five more workers read what stage 1 had not (layout and glass, list and search, stories,
  the tools, the Android side). 8 more checks in `checks/14.js` (26 in all), each seen failing on 018bd16.
  - Search finds titles with accents typed plainly and marks the right letters (`searchFold`, list-search.js).
  - Customize captions: the Reset question closes when the profile or Independent changes (`capAskShut`).
  - Settings design switch: the list is fitted again (`applyTheme`; `titleSig` now keys on `#phone`'s classes too).
  - Glass: lenses dealt in one pass are all kept (`lensDealt`); frames counted after leaving Glass are not judged.
  - Previews: Disable resuming miniplayer draws its card the right way round (`isHideKey`); Disable pinch-to-zoom
    gesture says what it draws, and draws the zoom before 21.36; Large fullscreen seekbar and Miniplayer width are not
    drawn on a YouTube version that lacks them (`inVersion`).
  - Tools: regress fails a check whose page threw (`allowErrors` opts out) and fails when a filter matches nothing;
    run-parallel lets a shard off only for its own failed checks; animcheck keeps load errors; fuzz counts a crashed
    seed; build_app_view.py's guard can now fail.
  - Android (compiled offline with `gradlew --offline :extensions:visualeditor:compileReleaseJavaWithJavac`, **not run
    on a phone**): the editor closes with its activity when Android rebuilds it (lifecycle callback registered in
    `show()`); a failed `show()` destroys the WebView; `PendingChanges` is synchronized; the bridge thread loops over a
    copy of Morphe's settings list.
  - Run and found fine: the Customize captions dialog does glide when it grows (`capPin`).
- **Set aside (ROADMAP):** fold cancel leaving `overflow-anchor: none`, `guideLock` leaving `touchwait`, the `fgbm7`
  class staying on a badge; Morphe's internal settings counted as changes after a Morphe row ran; waits.js letting one
  entry cover several lines; `Set.difference` on WebView 119 to 121. All suspected by reading, none shown.
- **Verified (Dec 15):** all 26 hunt checks pass; the whole run (`tools/run-parallel.js`: regress and both animcheck sizes)
  ends with 2 failures, `dec11-1711-relock-folds-at-the-unlock-pace-after-the-doors` and
  `card-opens-with-its-growth-right-after-back` (hangs), and both fail the same way on 018bd16. Note: inside this folder
  Node finds `open-grind-max/node_modules` (Playwright 1.61.1) before NODE_PATH; a worktree outside it gets 1.63.0.
- **Preview v271** published (Dec 15) from this branch.
- **Lifecycle:** first context compaction on Dec 15, during the stage 1 fixes; second on Dec 15, during stage 2. A
  fresh thread is recommended for any follow-up (HANDOFF.md).

## Thread "Bug fixing (Dec 12)" (branch `claude/project-thread-b8x2ef`, rebased on 0.1.38)
- **Round 1 (Dec 12 16:40), done:** Glass thumbnail badges: on a switch the badges grow 2.8x, frost over or clear while big
  and shrink back (`scenes/feed.js` `glassMotion`, `preview.css` `fgbin7` / `fgbout7`); their class is now `.fgb7`, as `.gb7`
  also is the stories' Ghost mode button, which had taken the glass look. Scrub thumbnails to preview: six pictures in one swipe
  (`SCRUB_PICS`), slower swipe, hand 20% smaller, the video opens on the picture let go at.
- **Verified:** `checks/13.js` (both fail on 57b1595, pass now), the two dev.10 checks, animation check of the story. Preview v269.
- **Round 2 (Dec 12 16:56), done:** Scrub thumbnails to preview approved, out of New. Glass thumbnail badges seemed unchanged:
  (1) switched in the New tab the motion never started (found in a redraw, before the card was selected; now `select.js`
  `afterChange` starts it, `glassFlip`); (2) real glass is nearly as dark as the plain badge, so while big they go between black
  and white frost, then settle on the real look. A preview that opens no longer covers the switched card (`holdRow`). Checks in
  `checks/13.js`. Preview v270. This thread was compacted once (Dec 12).
- **Waiting for the maintainer:** Change foreground color: end on the Home page?
- **Blockers:** none.

## Thread "Execute Codex's animation engine plan" (branch `claude/project-thread-b8x2ef`, both repos)
- **Goal:** Codex's eight packages, each item checked against the code first; what did not fit is refused (DECISIONS.md Dec 12).
- **Done (Dec 12), private engine:** every option recorded at both phone sizes, a list of what is missing, locks and whole
  writes; decisions go to `records/plan-candidate.json` first and reach the editor only with `--promote <keys>`;
  `updates.js` lists what a new Morphe build asks for; live films unlock a setting the way the recorder does; `selftest.js`.
- **Done, editor:** fonts that arrive late measure the phones again; a pill is matched once per change; a message no
  longer makes room for a closing part; Slowest / Fastest speed keep the held finger on the phone; Select text's Copy menu
  fades out (checks in `checks/12.js`).
- **By eye:** the 15 framing conflicts: 14 only fade lists that go on, one hides the tap that opens the You page (Change
  foreground color). The engine does not fix that one: the whole phone would be much smaller; the maintainer decides. The 10 pill conflicts: 2 real (Select text, Copy message button), right with the engine's pills; the rest are deliberate or the app's own snackbars. The 39 listed
  flashes (32 previews) were looked at: all are marks put there on purpose. One blemish: in Feed counts position the mark's
  growth cuts off the first digit at the phone's edge for a moment.
- **Verified:** animation check at both phone sizes: 0 failures. Regression suite: 3 failures outside this work:
  `group-screens-toggle-taps-both-ways-on-one-line` (glass, 412 px) and `scroll-less-sensitive` (comes and goes) also fail
  on 92d7edf, before this work; `card-opens-with-its-growth-right-after-back` hung in the full run and was not run again.
- **Approved (Dec 12, https://claude.ai/artifact/An6iymo1jDdTgBhbh1NtRt):** all four. Select text and Copy message button use
  the engine's framing and pills (`ENGINE_ON` in kit.js, per story); `ENGINE.framing` and `ENGINE.pills` stay off for the rest.
- **Phone (Dec 12, Chrome on the Realme, tour off):** 6 previews played and looked at: right. 90 frames a second, longest frame
  22 ms, no script error. Looks are checked on the PC first; the phone is for real frame times and the app itself.
- **Waiting for the maintainer:** Change foreground color: end on the Home page instead of the hidden tap to You?
- **Flaky:** `round-7-5-pills-read-well-and-hold-still` (Playback in feeds' Wi-Fi badge) comes and goes, before this work too.
- **Context:** compacted five times, all on Dec 12. Continue in a fresh thread.

## Thread "Fix issues from Codex bug hunt report" (branch `claude/project-thread-b8x2ef`)
- **Goal:** check the 55 findings of the Dec 12 bug-hunt report against the code, fix the right ones, refuse the rest.
- **Done (Dec 12):** 54 of 55 fixed (editor and Android bridge here; #13-17, 25-27, 47-53 in the private preview repo).
  Refused: the two side suggestions (DECISIONS.md Dec 12); #30 was built later. The App view has its own storage key (`LS_STATE`).
- **Verified:** 29 checks in `checks/10.js`, each failing on 15cb7d2 and passing now. Whole suite run once: its 5 failures
  were checks that seeded the App view through the web page's key (now `LS_STATE`); they pass. Preview v267.
- **Not verified:** the Java changes (#5, #6, #12, and `setBulk`) are not compiled and not tried on a phone.
- **Measured (Dec 12, this PC, headless, processor slowed 4x, medians, old / new):** search, slowest key while typing
  "volume" 182 / 109 ms, retyping 178 / 42 ms; a dismissed comparison 120 / 0 ms of work per second, one behind the
  menu 46 / 9 (both unslowed). **#29 gave no real gain:** Player to Feed blocks about 390 ms before and after; the
  skipped refit was 3 ms of it. The time is in `renderList` (about 315 ms; its three `fitLines` passes about 110).
  The two refused side ideas, best case (Dec 12, same setup): never measuring a pair again saves 0.8 of 44 ms per step of
  **Quick actions top margin**, 2.6 of 49 with Glass, inside the spread between runs (41 to 51); `PAIR_MEMO` already
  reuses sizes. `MorpheApp.backdrop` is called 0 times on tab switches and over 30 slider steps, once on a switch tap;
  its cost on the phone was not timed. Both stay refused.
  Preview repo: #14 and #15 proven against the old page; the recorders ran on one story each, but their failure
  paths (#13, #16, #17, #47, #48) were not simulated.
- **Speed fixes (Dec 12, asked for by the maintainer):** a long tab's first page is drawn first (`drawTab`), the preview is
  drawn once per tap, and a tap writes only app colours that changed and fits only the cards it drew. Old / new, medians
  of 21 interleaved runs, slowed 4x: Player to Feed 637 / 370 ms, Feed card layout tap 302 / 240 (second tap 244 / 201).
  Full speed, 12 runs: 242 / 180, 66 / 45, 62 / 46. No clear gain on a Player switch tap or Feed to Player.
- **Speed fixes verified:** `checks/11.js`; all 720 settings changed once in old and new: same picture, card places,
  selection and colours (App view, default design, 395x860). Whole suite: 446 pass; `group-screens-toggle-...` had the tip's
  key wrong since b4f1705 (corrected in 04.js, passes), `round-7-5-pills-...` comes and goes on the old version too. Preview v268.
- **Context:** compacted many times, the first on Dec 12. Continue in a fresh thread.

## Thread "Review settings list UI/UX" (branch `claude/project-thread-hrndj7`, merged into `claude/project-thread-b8x2ef`)
- **Goal:** a designer's review of every tab's settings list; the maintainer approved, rejected or tweaked 16 suggestions.
- **Done (Dec 11):** section bands (raised, foldable, arrow on the right); review page design moved to the engine; all
  approved and tweaked items built (see DECISIONS.md Dec 11: no More settings split, notes above, boxes hold their
  cards, one lock notice per group, Needs line under the title, Take me, even toggles, Middle button, SponsorBlock order,
  swatches, Secondary language drop-down, Swipe zone preview button, Feed > Home captions, DeArrow titles box).
- **Verified:** `checks/09.js` (2 checks) fail on the old code and pass; older checks touching the same parts re-run.

## Thread "Bug fixing (Dec 11 evening)" (branch `claude/project-thread-b8x2ef`)
- **Started** Dec 11 20:31 UTC from HANDOFF.md.
- **dev.10 settings, done:** Show unblurred thumbnails (story, search results: the blurred thumbnail is replaced only On,
  DeArrowPatch `isBlurred`), Glass thumbnail badges (live UI icon in the Home feed: duration, Watch later and queue buttons
  as glass, `.gb7`, from GlassThumbnailBadgesPatch constants), Scrub thumbnails to preview (story: hold, drag, time pill,
  red track, Release to cancel, opens at the time; FeedThumbnailScrubPatch). Check `dec11-dev10-…` (08.js) passes, and
  `dec10-every-new-morphe-setting-has-a-preview…` passes again. Preview v265.
- **Glass scrolling check:** `scrolling-any-page-never-changes-the-glass` passes on 7ebe700: it was the same bug the UI/UX
  thread fixed in 2d50f74 (bounce blanking the player page; its check in 09.js names this check).
- **Section fold (Dec 11 21:56), done:** a section folds as one card (list-glide.js `foldPlan` / `foldFrames`), the
  rounded bottom edge retracting into the band. Check `dec11-2156-…` fails on old code, passes; band checks pass
  (`dec11-1726-…` window widened: the band now rounds in the fold's last corner height). Preview v266.
- **Blockers:** none.

## Thread "Bug fixing (Dec 11)" (branch `claude/project-thread-b8x2ef`)
- **Started** Dec 11 from HANDOFF.md. Standing rule: every fix round ends with an updated preview published for testing.
- **Round 1 (Dec 11), done:** 10 approved New settings moved to `newSince.reviewed` (Show light in, Battery saving,
  Comment filter, Translate comments and its language / excluded languages / style, Show toolbar toggle, Show Bookmark
  button, All bookmarks button). Comment font color sent back: the engine's film pills now carry the colour code's colour
  (refilmed on the review page). Discord First line / Second line are pickers plus Custom.
- **Verified:** new check `dec11-discord-first-and-second-line-are-pickers-plus-custom` (08.js) fails on the old code and
  passes; `convert/waits/xref --check` clean. Preview v253.
- **Round 2 (Dec 11 11:57), done:** low dialogs keep their buttons above a phone keyboard over half the screen (colour
  picker, low text dialogs), measured on the phone first. Check `dec11-1157-…` fails on old code, passes; 56 dialog /
  colour / typing checks pass. v0.1.35 did not include the public New tab (released Dec 10 08:42 UTC; New tab 14:09 UTC).
- **Lifecycle:** first context compaction during round 2 (Dec 11, about 12:15 Zurich).
- **CI fixes for test 0.1.36 (Dec 11 12:45), done:** Shorts speed snackbar off the speed pill, interface ambient colours
  fade, a turning pair no longer swells past the preview (scale glide timed against the phones' resize), Discord button
  label compared with another label; stale checks updated. Released as test 0.1.36 (main 515e5eb).
- **Round 3 (Dec 11 12:58), done:** one flash outline per small card (Comments carousel filter), Toolbar Cast in a 40 px
  button, top bar Settings button and its action in the Toolbar box (`{ nest: true }`), navigation bar fits every shown
  button (plain and glass, `--nfit` zoom; a ghost button counts), swap arrow, Reset manual caption choices as an action
  pill, About Captions as an info note at the top (the catalogue key is Morphe's `$section` template; the app keeps it
  when any section exists). Check `dec11-1258-…` fails on the old code and passes; related checks and animcheck pass.
  Preview v255.
- **Miniplayer type (Dec 11 14:07), done:** measured on the phone (the WebView opened no debug port even with the debug
  switch; screenshots instead). The outline was drawn, the miniplayer was not: Overlay opacity faded the whole miniplayer,
  and the phone's value was 0. In Morphe it only sets the alpha of Modern 1's overlay image. Check `dec11-1258-miniplayer-…`.
- **Round 4 (Dec 11 15:08 + 15:37), done:** navigation bar buttons shrink and grow over 0.3 s (CSS `zoom` transitions
  jump in Chromium: the number behind it, `@property --nfit`, is what glides; a bar drawn anew starts at the last size).
  Top bar buttons fit beside the logo (`.fitrow`). Swap arrow on card press, heads straight at their icons. Check
  `dec11-1508-…`. Previews v256 to v263 (v258 and v260 to v263 published for the UI/UX thread's merges).
- **Round 5 (Dec 11 17:24 + 17:33), done:** lock/unlock on long lists (Feed flyout menu filter): bullet lists packed only
  when their room or words change, toggle widths read once and written only when changed, the card held in place by a
  ResizeObserver rather than a layout read every frame (throttled 4x: long tasks after a tap went from 3 or 4 of 150 to
  350 ms to one). Settings with nothing to draw (interactions.js `NO_PREVIEW`) show no "preview unsupported". Catalogue
  updated to Morphe 2.6.0-dev.10 (3 new settings in New, Downloads is a root screen). Check `dec11-1724-…`,
  `dec11-1733-…`. Preview v264 (61dca6d). Test 0.1.37 asked of the release thread.
- **Known:** `dec10-every-new-morphe-setting-has-a-preview` fails until the 3 dev.10 settings get stories;
  `scrolling-any-page-never-changes-the-glass` fails locally on 0a52dc3 too (player page, at scroll 0), not yet looked at.
- **Lifecycle:** near the context limit after round 5 (Dec 11, about 18:15 Zurich): continue in a fresh thread.
- **Blockers:** none.

## Thread "Bug fixing (Dec 10)" (branch `claude/project-thread-b8x2ef`)
- **Lifecycle:** first context compaction during the Dec 11 00:14 round; second compaction on Dec 11 at about 10:55
  (Zurich). The thread should end here: continue in a fresh thread from HANDOFF.md.
- **Last round (Dec 11 10:00), done and pushed:** 40 approved New settings moved to `newSince.reviewed`; Show search bar in
  settings left out of the redesign; redrawn stories: Tap and hold gradient, Ignore swipes when locked, Save and restore
  brightness (loop), Show light in, Battery saving, Show toolbar toggle (Unwatched videos), bookmark sheets; Take me way back
  guided again; two stale checks updated.
- **Verified:** new check `dec11-1000-review-round-…` (08.js) fails on the old code and passes; subsets story, stories,
  new-tab, clean-design, dec10, dec11, card-titles, take-me, catalogue pass; `convert/waits/xref --check` clean.
  Full suite on 42f3ecf: 390 / 394 (3 real failures fixed since, `glide-end-no-pop` flaky).
- **Blockers:** none. Waiting on the maintainer: Discord Details / State templates as option pickers (decision card).

- **Dec 11 10:56 request, done:** the repo notes were backfilled from every earlier round's project notes (Nov 18 to Dec 11):
  FAILED_APPROACHES.md (34 past entries), DECISIONS.md, ARCHITECTURE.md ("Mechanisms learned in past rounds"), ROADMAP.md
  (older open items) and the milestones below.

## Past milestones (backfilled)
| Date | Milestone |
| --- | --- |
| Nov 18 | Plan: the in-app editor is a separate one-patch bundle on top of the official patches, reading settings live. |
| Nov 19 to 23 | Web preview and UX rule rounds; Liquid Glass, "Smooth pour" glide and "Doors" locks picked. |
| Nov 24 to 26 | iOS-like motion, own touch scrolling, comparison layout fixes, stories rewritten from upstream code, value wheel, area boxes. |
| Nov 28 to 29 | Morphe dialogs and colour picker drawn in the editor; main menu flash after Back: seven rounds, v0.1.20 did not fix it, compositor cause found, fix shipped as v0.1.21. |
| Nov 29 to 30 | This repo started; test 22 (Back hitch, tab labels); scroll flash cause (fling NaN). |
| Dec 1 | ES modules merged; one repo for all public code; all designs follow YouTube's theme; 0.1.23+ fix rounds begin. |
| Dec 2 | Rounds up to 17 and 0.1.26; liquid glass replaces the goo glide; New tag made permanent. |
| Dec 3 | Card growth rebuilt (five techniques); animation engine and review pages; catalogue watcher; Morphe 2.5 screens. |
| Dec 4 to 6 | Two list designs only; card title fitting; Glass word copies (black words, 1 px sink); Take me for YouTube's own settings. |
| Dec 7 to 8 | Toggles 15% slower, toast layer, entry black flash; mass-unlock speed; file layout cleanup (`list-*.js`, `checks/NN.js`). |
| Dec 9 | Behaviour-neutral cleanup (PR #19); no cuts in stories; clean design drops repeated words; five display types. |
| Dec 10 | Relock in reverse; public New tab; Morphe pop-ups and Customize captions in the editor's design; Morphe 2.6.0-dev.9; New tab stories drawn and reviewed. |
| Dec 11 | Unlock focus rule; code-vs-story pass; 40 New settings approved; redesign leaves out settings-screen-only settings. |
