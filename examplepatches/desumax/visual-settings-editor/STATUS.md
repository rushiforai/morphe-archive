# Status

Current work per thread, verified results and blockers. Replace a thread's entry when it moves on.

## Navigation speed (branch `claude/project-thread-msf402`, after pull request 43)
- **Request (Max, Dec 23):** told that the preview is about 15% of the work when Feed opens: find where the rest goes and
  cut it. The look and the motion stay the same.
- **Where it went:** the browser worked out the look of the whole screen again for changes of one part, up to three times in
  a tap (Feed: 1444 parts for a style of the screen's frame, 894 as a finger came down, 1444 for a tab's tap). Causes, all
  gone: `[style*=...] > *` (now the class `hs7`), `.touchwait` on `<html>` (now on the parts under the finger, `pressWait`),
  the inherited `--dir` on `#content` (now a class of the two parts that slide), `#list:not(:has(.typing7)) > *` (from pull
  request 43, never released; now `.typinglist`). The rest was the list, built from nothing in every tap.
- **Screens drawn ahead:** while the page rests, the screens the next tap can open (the menu's cards, a screen's other tabs)
  are drawn unseen by the same `renderStage` and `renderList` (web/js/ready.js); the tap puts the finished parts in place.
  Used once, and only while nothing they were drawn from has changed (`readySig`; any redraw of a screen drops them all).
  The two lists share the page for a moment, so the scroll position of the one in view is put back (it could jump).
- **Measured** (headless, CPU 4x slower, 0.1.42 and this in turn, medians): tap to first moving frame Feed 363 to 174 ms, App
  359 to 247; a tab's tap, longest stall 266 to 121 ms.
- **Painted again:** the graphics thread painted the menu, its cards and the opening screen two or three times per tap,
  as their layers changed place at the start and the end of a motion. Now once: `will-change: opacity` in place of
  `transform` on the screen, the menu and its cards, the opening screen's backdrop on a part of its own, `:hover` styles
  only where there is a mouse. Pieces painted per tap (headless, Glass, 0.1.42 and this): Feed 64 to 36, Player 49 to 28,
  Back 87 to 36. Tabs and switches are unchanged there.
- **On the emulator:** the page's own work per tap is lower in most rows, but frames per tap (8 to 10 in 700 ms, 42 at
  rest) and the longest pause are not measurably better, in 4 + 2 rounds of both versions. Not timed on a phone yet.
- **Black corners:** the round corners of an opening screen were black at full size (0.1.42 too: dark Glass on the right,
  Original light on both sides): the browser took the menu behind for covered. The screen's opacity now ends at .999
  until the growth is over.
- **Checks:** `tools/regress/checks/24.js`: parts restyled per change, every screen drawn ahead against the one its tap
  draws (markup, places, notes; both designs), none shown stale, the list in view not moved by it, each part painted once
  per tap, the menu in view beside the round corners.

## Fixes after 0.1.42 (branch `claude/project-thread-msf402`, pull request 43)
- **Request (Max, Dec 23):** the New tag jumps to a second line on a tap; the list flashes as "Bottom area" (Player >
  Controls) finishes folding; a white block where the keyboard will come in search; Feed opens slowest; the Morphe 2.7.0
  settings list left out of 0.1.42 fixed and merged.
- **New tag:** the room for a title was measured with the words of the switch's current position. Now both positions'
  words are measured, and what a tap changes is no part of the remembered fit (`sumBoth`, `titleSig`, list-fit.js).
- **Flash:** a fold moved every card below it in every frame, and all share one layer: 332 tiles drawn again per fold,
  and the WebView showed the list without its cards for a frame or two (every emulator film of 0.1.42). Every card
  now has a layer of its own from when it is drawn (one rule, base.css `#list`: 44 to 90 tiles; sub-settings too), the arrow
  turns without a layer (`--turn`) and the fold's end no longer fits every card again.
- **White block:** Android tells the full keyboard height as it starts to rise, and the page ended there at once. The app
  waits until it stands and tells the page before (`WebEditorDialog.java`, `morpheKeyboard`). Emulator: gone in 3 of 3.
- **Feed:** the first scroll no longer draws all 97 waiting cards in one frame (`growHurry`, list.js: 47 to 6 ms headless).
  The opening itself is not measurably faster on the emulator: drawing the screen under the finger was tried and taken
  out (FAILED_APPROACHES.md).
- **Morphe 2.7.0:** 12 new settings. Discord's custom activity name has its story, Force RenderNext and Theme colors have
  nothing to show, nine wait for previews (`WAITING`, checks/08.js). The three theme colour rows really left Morphe's
  screen: Theme colors opens them.
- **Checks:** `tools/regress/checks/23.js`, each fails on 0.1.42. `tools/device/flash.js` films the installed editor and
  counts blank frames.

## Glass performance, taken over from Codex (branch `claude/glass-performance-0.1.42`, on `dev` 57667cd)
- **Request (Max, Dec 22):** commit Codex's unfinished Glass work and carry on with its three targets: the first
  opening of a card, building its preview, drawing its settings. The look and the motion stay the same.
- **Done:** Codex's work as it left it (450e23c). On top: (1) while the menu rests after the entry, each card's preview
  and first rows are laid out once unseen, one piece per idle moment (`warmCards`, app-post.js; since Dec 23 the whole
  screen, ready.js); (2) the rules for
  "every element" that hung on `<html>`'s `peekreset` and `cardgrow` now hang on `#picker[data-still]` and
  `.app[data-lite]` (app.css); (3) the Back arrow goes straight to `menuGrow`, so the screen is not hidden and shown
  again in the tap; (4) a quick tap's thumb is no longer cut off when Morphe answers mid-slide (`tapSlides`,
  list-glide.js; came with Codex's quick tap, never released).
- **Measured** (headless, pinned to fast cores, 6 runs each, median time in the tap, 450e23c against now): opening Feed
  46 to 37 ms, Playback 38 to 29, Watch page 42 to 36; Back from them 18 to 5, 10 to 5, 9 to 6. Feed's 15 ms stall after
  the opening (the "⋮" of a heading, a symbol no font of the page has) is gone.
- **Checked:** 67 related regression checks, then 27 toggle and glass checks after (4); the static checks; pictures and
  boxes of six groups in Glass (Full, Light, Flat, light theme), Morphe and Original: same at rest, and in motion apart
  from the moment at which a frame was caught.
- **GitHub on 450e23c:** three failures. The toggle check was the real bug of (4). The thumbnail badge check passes here
  three times out of three. The changelog check fails since `dev` got the version name 0.1.42-dev.1.
- **Drawing the list (Max, Dec 22, "find optimization paths and tricks"; 61ce4e9):** kept: (a) open sub-settings are
  written open instead of opened after the first page was measured (Watch page laid out six cards too many, down to
  2545 px on an 861 px screen); (b) a new screen's cards are no longer marked `.painting`, whose removal styled each one
  again; (c) `growHold` reads a page's worth of cards per layout; (d) the list being left is not measured; (e) `twinTitled`,
  `overOf`, `condOf` and `keyWords` are remembered; (f) the rows after the landing start with one card, not four.
  Median `renderList` / whole tap, ms, 166e897 to now (7 paired runs): Feed 16.4 to 13.4 / 31.6 to 28.2, Watch page 13.3
  to 8.5 / 29.5 to 21.2, Playback 11.0 to 8.1 / 22.9 to 18.9, Player 13.0 to 10.5 / 25.0 to 22.6, App 11.9 to 10.7 /
  21.9 to 21.1, Browsing 6.2 to 5.2 / 15.9 to 14.7. Before (f) all tabs of the six cards had the same list, place by
  place, and the opened cards the same pixels, in Glass Full and Original (Glass without App's and Browsing's other tabs).
- **Unsteady before and after:** `dec12-1640-glass-thumbnail-badges-grow-while-they-frost-over` fails about 3 times in 8
  on 166e897 too (the badge is read a moment before it settles: 1.03 instead of 1).
- **Version (Max, Dec 22):** 0.1.42-dev.1 was a mistake; its version files are reverted here (01741fe). The published
  pre-release and its tag are still on GitHub; Max asked on Dec 23 for both to be deleted.
- **Not run:** the phone. The full regress and animation suites pass on GitHub (dae6085).
- **Left out of 0.1.42:** the catalogue from Morphe 2.7.0 (PR #41): 4 checks fail (previews and words of new settings).
- **Context:** this thread compacted three times on Dec 22.

## Thread "Fix locked new player setting and toast" (branch `claude/new-settings-say-why-locked`, on `main` 0a3de99)
- **Report (Dec 18):** on the phone (Morphe patches 2.7.0-dev) **Glass player controls background**, tagged New, was
  locked with "Not available with the current settings"; a tap said "Not available here"; no Take me.
- **Cause:** the lock is Morphe's own (the setting needs "Hide player controls background" off, and Android 12). The
  shipped catalogue (2.6.0-dev.10) does not know the setting, so the editor had only Morphe's yes or no.
  `Setting.getParentSettings()` is empty for it too (`parentsAll(Availability...)` lists no parents).
- **Fix:** the app sends, for every locked setting, the settings that hold it (`LiveSettings.blockedBy`: the unmet parts
  of its rule, read from the rule's own fields; exact value only for Setting's own single-switch rules) with the opening
  state and with every availability answer. The page uses it where the catalogue's rule names no setting
  (`liveNeeds`, list-needs.js): the card's line, the toast, Take me, the flash of the blocking setting.
- **For the next new setting:** `tools/regress/checks/16.js` (`new-setting-lock-...`): the reported case (fails on
  0a3de99, passes on the fix), an app build that sends no reasons, and a sweep of every lock of the catalogue (passes
  on main's catalogue and on the watcher's 2.7.0-dev.6 one). The release watcher now starts Editor checks on its
  catalogue branch. `scripts/check_morphe_api.py` knows the field read by name (`BY_NAME`): 0 missing on both libraries.
- **Not run:** the Java part on Android (it compiles; on any failure it falls back to `getParentSettings()`), the full
  regress and animation suites (CI on push), the phone. Asked the release thread for an emulator run before the release.
- **Not done:** words for a lock by the Android version ("Needs Android 12 or later"); such a lock keeps the plain line.
- **Context:** first compaction of this thread on Dec 19, second one later that day (see HANDOFF.md).

## Same thread, second task: the catalogue reads Morphe 2.7.0-dev.6 (branch `claude/catalogue-reads-morphe-2.7`)
- **Report (release thread, Dec 19):** with the watcher's catalogue (PR #36) merged, the regress checks failed in all
  four parts; main passes.
- **Misreads, fixed in `editor/tools/extract_catalogue.py`:** (1) `switchesDialogPreference(...)`, 2.7's dialog of
  switches, was not read: the rows Fullscreen gestures, Haptic feedback, Filter bar and Hide community posts were lost.
  (2) Caption dialogs are shown through `CaptionDialogs.show(builder)` and the language list moved to
  `CaptionLanguage.TRANSLATION_LANGUAGES = List.of(...)`: the pick lists of Known languages, Preferred languages,
  Auto-translate menu and Secondary language were lost. (3) The header logo's arrays are named by a local
  `val entries = if (...) "a" else "b"`: its choices were lost. (4) Windows only: backslash paths (now `as_posix()`).
  (5) A setting declared with a body of its own (`new StringSetting(...) { ... };`, 2.7's recent languages) swallowed
  the declaration after it: "Show more languages" of the Auto-translate menu was lost. (6) A dialog note set under a
  condition was read as the dialog's own note.
- **Real Morphe changes:** `morphe_fix_status_bar_layout` removed; hold gesture launcher slots 1 to 5 and their count
  replaced by one row `morphe_hold_gesture_launcher_actions`; SponsorBlock's voting and create-segment switches
  replaced by `morphe_sb_player_button`; live chat, niconico and post translate settings renamed to `morphe_translate_*`
  (Morphe's own renames); the two custom theme colours have no row any more (the theme list's dialog picks them, the
  settings remain); six text rows became Morphe dialogs (filter strings, Music app, speed button speeds); Feed card
  layout went from 6 choices to 2; YouTube 21.47.484 and 21.46.524 left the version list.
- **Kept for the stable Morphe:** removed rows stay in the catalogue with `removedIn` (22 now: 13 removed, 9 merged
  into the four `morphe_translate_*` rows), and so do the 4 dropped choices of Feed card layout; see DECISIONS.md.
  Morphe's new Translation screen (the four `morphe_translate_*` rows) shows in the Comments tab
  (`web/js/core.js` SECTIONS).
- **Checks changed (they named what 2.7 changed, the editor was right):** `06.js` placement accepts a setting beside
  its parent; `14.js` pinch takes its YouTube versions from the catalogue; `16.js` uses a title no catalogue has;
  `08.js` "every New setting has a preview" got a waiting list of 2.7's 46 new settings (ROADMAP.md).
- **Verified (Dec 19, PC):** whole regress suite with the new catalogue: 0 failed (`scroll-less-sensitive` failed in
  its shard and passed alone, a timing check); extraction of 2.6.0-dev.10 with the changed extractor equals `main`'s
  catalogue. Not run: animation suite, Gradle, emulator, phone. The preview artifact was not republished.
- **Guard:** `editor/tools/catalogue_losses.py <before> <after>` (self-test in Editor checks); the watcher puts its
  report in the pull request and titles it "Needs a look" on a suspected misread.
- **How to extract on Windows:** `PYTHONUTF8=1`, a Morphe checkout with `core.autocrlf false`, and the out file must be
  a copy of the current catalogue (the extractor keeps reviewed places and removed rows from it):
  `python tools/catalogue_baseline.py web/catalogue.json base.json; python tools/extract_catalogue.py <morphe> web/catalogue.json base.json`.
  One row differs from CI by file order (`morphe_sb_private_user_id_Do_Not_Share` has two declarations; Linux picks
  SponsorBlock's, Windows DeArrow's): taken from CI's extraction (PR #36).
- **Found, not fixed (in the app on Morphe 2.7):** the custom theme colours have no row there, so the in-app editor
  hides them (`LiveSettings.meta` lists only settings with a row): Custom can be picked, its colour cannot.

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

## Thread "Previews follow your other settings" (branch `claude/previews-follow-settings`, on `main` 184f943; same branch name in the engine repo)
- **What it is:** every story phone and live scene follows the settings the user has already changed (a hidden
  toolbar button is gone from every top bar a story draws), through shared code in the story kit, plus an engine
  check that flags parts drawn without their setting. Ends with a refactor proposal (no refactor without Max's OK).
- **Dec 15, inventory:** live scenes tag 325 parts; 0 of 353 stories tagged any part.
- **Dec 15, done:** `part7` / `barNow` / `pb7` / `sb7` in the story kit (ARCHITECTURE.md "Parts that follow the
  settings"); 215 of 353 stories now draw parts that follow 33 settings; the Shorts and Miniplayer live scenes'
  navigation bar follows the navigation settings; 61 hide stories and two tables of pages are drawn when they play,
  not when the editor loads. Engine check `engine/follow.js`: 347 findings on the first run, 0 open now, 68 single
  look-alike icons recorded but not judged (`records/follow.json` "maybe").
- **Checks:** `tools/regress/checks/15.js` (`previews-follow-settings-...`, 6 checks), all failing on 184f943 and
  passing on the branch. The full regress and animcheck suites were not run locally (left to CI on push).
- **Preview v272** published (Dec 15) from this branch, every file of the build (the published v271 was older than
  `main` in files this thread did not touch).
- **Visible change at Morphe's defaults:** the Subscribe button is gone from the Shorts drawn in stories, because
  Hide Subscribe button is on by default.
- **Context:** first compaction on Dec 15 before the first edit; second compaction on Dec 15 after the first full
  engine run. A fresh thread is recommended for what is left (HANDOFF.md).
- **Blocker:** none.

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
