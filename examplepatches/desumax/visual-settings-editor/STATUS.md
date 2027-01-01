# Status

Current work per thread, verified results and blockers. Replace a thread's entry when it moves on.

## A light from the finger (branch `claude/bloom-tap`, Dec 30, on 0.1.57, checks/60.js)
- **Request (Max, Dec 30):** "I like the bloom. for the main menu cards make it 20% more intense", and five more parts "only if work overhead is negligible".
- **Built:** `web/js/bloom.js`. A soft light opens from the finger behind the part's words, and the part gets up to 5% smaller for a moment. Morphe and Original: 60% of it. With reduced motion on there is none.
- **The five:** drop-downs, tabs, "Group screens into tabs", card action buttons and "Take me there" all have it (cost: L-58). In Glass the tabs, the top bar and the design selectors keep their own lens, and the Group row does not shrink. The Original / Morphe switch and the design selectors never shrink: their pill landed with a jump.
- **Text, contrast at rest and lit:** small words lose up to a third for about 0.2 s. Lowest: a menu card's "settings" in Original dark 4.9 to 4.0, a description in Morphe dark 3.9 to 3.4, "Open" in Original dark 5.8 to 4.0. The "Disable" button has 60% light: its red words in Glass dark fell from 5.9 to 3.5, now 4.3.
- **Not in it:** what Max did not name: Reset order, Undo, plus and minus, colour swatches, the wheel, Hide and Show entries.
- **Checked** (headless): the 29 new checks, and 328 existing ones for cards, tabs, menus, glass and pop-ups. Four of those failed at first and pass since their causes were fixed.
- **Thread:** compacted twice (Dec 30). New work belongs in a fresh thread.
- **Merged for test 0.1.59** (Max, Dec 30: "the bloom animation is nowhere to be seen...did you merge everything?"). Found on the way: the light carried into an opening screen was painted twice (checks/24.js); once now (motion.css, `#scroller > .bloom > i`).
- **Not tried:** a phone.

## The menu's picture is there every time (branch `claude/hidden-status-bar`, Dec 31, on 0.1.59, checks/57.js)
- **Request (Max, Dec 31):** "in some instances it feels like the image is not saved ... sometimes it shows the fade in/reload", in light mode; make it hold for several configurations and display types.
- **Found on the emulator, two causes.** (1) A screen opened and left puts the page's classes back in another order when `ytlite` (the light theme) is among them. That read as another menu, and leaving the editor then deleted every picture. Dark does not have that class. (2) The first visit in a new theme, screen size or text size guesses the bars' room; a wrong guess deleted the pictures of all other themes and sizes too.
- **Built:** the classes are sorted in the look; leaving deletes pictures only if the design (Original, Morphe, Glass) changed; a wrong guess deletes this screen's picture only (`MenuPicture.drop`); a new picture replaces the old one after it is written, not before; one stopped by a finger is asked for again; a short visit no longer throws away the picture the visit before it is still writing; it is taken about 0.15 s after the menu rests (was 0.5 s and an idle moment).
- **Tried** (emulator, 3 to 5 visits each, a card opened in one of them, some left after 0.4 s): Max's phone's size in light and dark, 360x640, 800x1280 and 690x829 dp, text at 1.0 to 1.5, "Hide status bar" on and off. A picture was there at every opening but the first of a new theme, screen or text size; back in the first setting its picture was still there.
- **Seen by the user:** a switch in the menu flipped just before leaving (sooner than 0.15 s) stands the old way in the next opening's picture until the page takes over. The first opening after the design changed right before leaving has no picture.
- **Not tried:** a phone, with these two fixes in.

## The status bar stays hidden in the editor (branch `claude/hidden-status-bar`, Dec 30, on 0.1.59, checks/57.js)
- **Request (Max, Dec 30, on 0.1.58):** "the stutter is not fixed", read as the jump up and down when the editor opens.
- **Found in his phone's log:** Morphe's "Hide status bar" is on. The settings screen opens without the bar, and 0.4 s later, as the editor's window takes over, the bar is back; it goes again when the editor closes.
- **Built:** with that setting on, the editor's window has the bar hidden from the moment it is there (`hideStatusBar`), as Morphe's own settings pages do. The menu's picture and the kept room have their own copies for it (`_nobar`).
- **Filmed** (emulator, the settings screen made to hide its bar as on the phone): the bar comes back in 3 of 3 openings of the old way, in 0 of 3 of the new one. The menu itself moved in none of them.
- **The jump, seen on Max's phone** (0.1.58, 3 films at 120 frames a second, opened from YouTube's gear): the menu's kept picture slides in with its top at 103 px (the cutout), the menu that takes its place stands at 120 (the status bar), so all of it drops 17 px.
  The first visit guessed 103, its picture was kept, and the picture was only made anew when the menu's contents changed.
- **Built for it:** the room around the page counts as part of the look (`keepPicture`), and a first guess that was wrong throws its picture away at once (`letBarsGo`). This also covers phones with the bar showing.
- **Seen by the user:** no clock or battery in the editor with "Hide status bar" on. The first opening after the update has no picture yet, so it waits once.
- **Tried on Max's phone** (Dec 30, test build 0.1.59-height through Morphe Manager, his 154 patches): five openings filmed. The first after the install waited about 0.6 s on a dark screen and settled with the zoom; in the other four the menu stood still in every frame (shift 0), and the bar stayed away in all five. The test build is still installed.
- **Not tried:** Android 14 and older (the cutout mode set there is from the documentation).

## The opening, round 2 (branch `claude/opening-round-2`, Dec 30, on 0.1.57, checks/57.js)
- **Request (Max, Dec 30, on 0.1.57):** "The jump up and down when opening the redesign settings still happens"; the loading delay "is mostly fixed but...it sometimes happens anyway and it's hard to replicate".
- **The jump:** likely the hidden gesture bar taking room for a moment (FAILED_APPROACHES.md). The room of the last visit now holds until 1.2 s after the editor shows. With such a bar simulated on the emulator the old
  menu squeezes up and back, the new one stands still.
- **The wait:** the menu's picture is there in more openings (L-57).
- **A second candidate:** the phone's cutout is 103 px high, its status bar 120. A status bar told a moment late moves the whole screen 17 px up and down again, which is what Max describes. Simulated on the emulator:
  0.1.57 moves so (-17, then back), the new one does not. The same hold covers both. (On the emulator's own screen the cutout and the status bar were not compared.)
- **The first visit** on a screen or in a theme has no kept room: it takes what Android tells of the screen itself (`getCurrentWindowMetrics`), the same as the real one on the emulator.
- **Not proven:** which of the two his phone does, or whether it is either.
- **Not tried:** a phone. Waits for Max's yes to install and film there.

## Menu cards kept ready after a change (branch `claude/menu-cards-ready`, Dec 30, on 0.1.56, checks/24.js)
- **Request (Max, Dec 30):** some cards of the main menu wait between the tap and the animation; and, on the first fix, whether a moved lock has to drop every screen.
- **Built:** a changed setting or lock drops only the screens drawn ahead that show it (L-56), about half the wait 0.4 s after Back.
- **Found while merging** (checks/39.js on a busy machine, 0.1.56 too): the held main switch jumped in one frame instead of sliding away. A slow frame now counts as a short one (list-pin.js), and nothing is drawn ahead during that slide.
- **Together** with the two entries below for test 0.1.57 (Max, Dec 30: "Yes merge and build new test release").
- **Not tried:** a phone.

## A smooth opening (branch `claude/smooth-opening`, Dec 30, on 0.1.56, checks/57.js)
- **Request (Max, Dec 30, on test 0.1.56):** the first opening "is not a smooth, it needs a refinement pass"; later ones "hitch up the entire screen then down".
- **The jump:** the menu grew from 95% at the start of its page. Android showed that drawing for about 0.15 s after the page took the picture's place. The menu now stands from the start.
- **The first opening:** every update threw the kept picture away. The last build's picture now serves once. Without any picture the wallpaper and the cards come in together, drawn beforehand.
- **Filmed on the emulator**, old and new: with the new build nothing moves after the slide in 4 of 4 openings, the one after the update included; before, the texts moved 1 px and back in every later one.
- **Not tried:** a phone.

## The first opening of a pop-up (branch `claude/first-open-stutter`, Dec 30, on 0.1.56, checks/27.js)
- **Request (Max, Dec 30):** "customize captions stutters or loses performance at first open but not subsequent opens. Might be global. Optimize."
- **Cause:** global. Only a dummy pop-up was rehearsed, so each real one made its glass, fonts and pill picture while it grew. Not the slider's glass: 0.1.55 did it too.
- **Built:** the real pop-ups are rehearsed out of sight, and their glass costs a fifth to make (L-55).
- **Not tried:** a phone. A pop-up opened within the first seconds still makes its own glass, sooner than before.

## The page loaded ahead (Dec 30, checks/58.js)
- **Request (Max, Dec 29):** "Implement 1 and 2 ideas": the scripts in one file, and the page loaded before the tap. **Max, Dec 30:** "Yes merge all and build new test release", on the advice to leave the one script out.
- **Built:** the page loaded ahead (`EarlyPage.java`, L-52): about a quarter of a second sooner on the emulator. The one script gave nothing beside it (L-53) and stays on branch `claude/faster-opening` only.
- **Reviewed** independently. Fixed: with a language chosen in Morphe the waiting page was thrown away at every tap; a second page under Take me; a wrong size on an external display.
- **Not tried:** a phone, an external display, a phone with little memory. It costs about 80 MB while YouTube's settings are open.

## The menu is there at once when the editor opens (Dec 29, checks/57.js)
- **Request (Max, Dec 29):** the first opening in native code, the settings read while the page loads, the files unpacked ahead. No release, merge or pull request asked for.
- **Built:** a kept picture of the menu on the settings screen (`MenuPicture.java`), and the settings read while the page loads. Unpacking ahead gained nothing and is left out (L-50, L-51).
- **Tried on the emulator:** first and later openings, light and dark, Glass and Morphe, a design switched and left at once, a tap and Back while only the picture shows.
- **Not tried:** a phone. Open there: whether taking the picture slows later openings until YouTube restarts, as on the emulator (L-50).
- **This thread's context** was compacted three times on Dec 29; go on in a fresh thread from HANDOFF.md.

## Glass for the slider pill (branch `claude/glass-slider`, Dec 29, on 0.1.55, checks/59.js)

- **Done:** a slider's pill pops up, bends the bar, glides and lights the bar while used (`slider-glass.js`, docs/GLASS.md "The slider").
- **Cause:** the pill had only a CSS press look, which `press.js` kept off once a finger dragged; it was never one of `liquid.js`'s controls.
- **Second round (Max):** the glow sits beside the finger only and fades in and out; the pill at rest is a picture of the same glass (Full and Light; Flat keeps its painted pill).
- **Bug and speed pass (Max):** a press away from the pill no longer shows it there, back and there again; a scroll begun on a slider keeps its value (every design, reduced motion too); a pill picture is never drawn with graphics the system took back (`glassGL`, all controls); a drag frame changes no layout (4.9 to about 3 ms at 4x slower CPU).
- **Verified on the PC:** 5 of the 7 first checks fail on 0.1.55 and all pass now; the existing glass and caption checks pass. Not tried on a phone.

## Bug hunt: all 55 bugs and the ranked refactors (branch `claude/bug-hunt-fixes`, Dec 29, checks/45.js to 56.js)
- **Request (Max, Dec 29):** every bug and refactor of the bug hunt report (https://claude.ai/artifact/YY1kLeZAoBK3qG3k4kWJi2), the "later" ones too. No release, no pull request asked for.
- **Values and import** (45): Import / Export speaks Morphe's own format; every value from outside goes through `fitValue` (core.js); in the app Morphe's own steps after an import run
  (`imported()`, WebEditorDialog). A held question waits for its own answer (`askFirst`). Boxes that are multi-line in Morphe keep their line breaks (`multiLine` in the catalogue).
- **App side** (46): prefs file only as fallback; app icon and name rows hidden on mounted installs; "All settings" from the Niconico and Ghost mode menus; captions save on leaving; Reset covers values without a row.
- **Card controls and search** (47): ranges as Morphe accepts them, words beside the ends of a slider, chips for word lists, Korean, Chinese and Japanese words, replaced switches found by their old name.
- **Catalogue and release** (48): `wait_for_editor_checks.sh` holds a release until the editor checks passed (a stopped release: rerun the failed checks, then the release); the watcher reports only new losses.
- **List drawing** (49): boxes keep whole names; folds are not cut by the next tap, also when the list is drawn again half way (`midGone`); reduced motion everywhere.
- **Glass, touch, pop-ups** (50): one tap, one flip; a second finger is ignored; pop-ups fit small phones with the keyboard up. **Live previews** (51): player buttons in the saved order, never over the time.
  **Stories** (52): launcher actions, speed 0, volume steps, long texts.
- **Refactors:** one name per line in the generated blocks; `renderList` = `readList` + a `settle...` per kind of change; `keyboard.js` out of press.js; `stageSection()`; one converter for colours and one
  table of theme presets; dead code and one-off tools gone; comments are left out of the installed patch (`editor/app/strip_comments.js`, about 420 KB less; a build now needs Node and `npm install`).
- **Checks:** every group and the merged clean-ups were reviewed independently; the whole suite was run on the merged code (one failure, a check that scrolled while a card was opening; the check is repaired)
  and animcheck (app 360x740, web 412x896: 0 failures), fuzz (60 seeds at 360x632), the Java compile offline, follow and storyplan. New checks: 45-52, 54, 55.
- **Not tried on a phone:** "All settings" from the two menus, import with Morphe's Yandex question, the captions' save on leaving, Series Tracker's question, the keyboard's exact height in pop-ups, TalkBack.
- **Leftovers (Max, Dec 29: "Fix these too", "remove the glide styles"; checks/56.js, each check failed on the code before):** the glide styles and their dropdown are gone, only "Smooth pour" is left (`GLIDE_POUR`).
  An order list scrolls while a row is held at its edge (`dragSort`). The colour pop-up fits 320 px. The Theme colors dialog draws the toolbar and navigation buttons as they are set, in their order (`thBtns`).
  `fitLinesSoon` waits while cards that locked fold away (`foldRuns`). Before any keyboard was seen, a pop-up's buttons count on 55 % of the page (`dlgRow`), so with an ordinary keyboard they may stand
  side by side the first time only; a later switch to a taller keyboard can still move them once.
- **`plan-framing.js` holds only what is drawn** (Max, Dec 29: "yes"): `PLAN_UNDER` whole, the rest for the two stories in `ENGINE_ON` (18 KB to 2 KB). The engine keeps the full reviewed table and writes
- **Bug check pass before the test release** (Max, Dec 29): four read-throughs of the diff against 0.1.5x, animation check (2,037 runs, 0 failures), random taps (seeds 301 to 380: one `menu-over` in seed 318, not seen again in 24 replays here or on main).
  - Fixed, only ever on this branch: in the installed app an ordinary switch showed off again after its first tap (`LiveSettings.java`: since Morphe 2.8 every switch is non-persistent, so all were taken for ones that ask a question; now `ordinarySwitch`). `saved.js` compares the editor's switch with the saved value: the old build fails, the fixed one passes on YouTube 21.49.128 with Morphe 2.9.0-dev.4. A switch that asks (Series Tracker) was not tried on the emulator.
  - Also fixed (checks/50.js, 52.js): the Launcher actions count, a volume number that stood still, Hold gesture drawn as off without a Tap and hold speed, an icon replaced under the glass, a held row that stopped short in Launcher actions on a phone on its side, an order saved when its pop-up closed under a held row.
  - `release.yml` fails, instead of ending green without a release, when the branch moved on while the checks were waited for.
  - Left: Search bar type marks nothing in the preview while the search button is hidden (true to the app); a sub-setting of Proxy that stayed folded once in about 200 random runs, on main too, steps unknown.
  this file from it; the checks that switch the engine on bring their entries (`tools/regress/engine-plan.js`). All 452 stories have the same layout before and after.
- **Left:** see ROADMAP.md. Nothing released or merged.

## Settings leave New, and previews that showed too little (branch `claude/project-thread-msf402`, Dec 28, checks/44.js)
- 59 reviewed settings left New (`newSince.reviewed`). Sub-settings of one parent follow RELATED too (`buildKids`): the Yandex settings stand together, the voice first.
- **New greyed the wrong parts:** what a New setting changes counts as its own tab's (`markFixed`, list-menu.js), so glass, tint and theme icons show at full strength. The glass
  settings get a detailed picture behind the buttons (`ART_TOWN`, scenes/player.js): blur and edge can't be seen on a plain sky.
- **Icons off centre:** in a scaled phone the icon's box and its circle round to different pixels, and a glass drawn on the button itself moved the icon again. The icon's box is now as
  large as its button (`middleIcons`, section-order.js) and the glass has a layer of its own (`turnGlass7`, new-glass.js).
- **Wheels at their default:** the story's second phone shows an example value there; pressing the wheel now shows the setting's own value first (press.js, `glideFresh`), for every wheel.
- **Launcher actions:** a pick list of up to 8 choices is a toggle for each in the card (`pickToggles`, list-controls.js), "Order" opens the list to drag. Morphe's value format is kept.
- **Yandex account, Pick photo or PNG:** cards with a button (`ACTION_ROWS`, list-dialogs.js). In the app Morphe's own row runs; LiveSettings.java also sends whether such a row is locked.
  In the app the picked photo can't be read back, so the preview shows a sample there.
- extract_catalogue.py reads pick lists of enums and the lock and description of rows without a setting.
- New stories: All bookmarks, Media notification only in background, Rewind and Fast forward length, live chat's Translated text color, Pick photo or PNG.

## Four answers and Morphe 2.9.0-dev.4 (branch `claude/project-thread-msf402`, Dec 28, checks/43.js)
- **Theme colors:** its preview is a live part (`data-live`), so its icons are no longer greyed as somebody else's.
- **Back from New:** the page's own edge swipe takes the way back to New or to the search too (`resultsBack`, app-post.js). A double tap in New is two taps in one spot: the
  first may open the preview over the card (press.js `downOn`).
- **Catalogue 2.9.0-dev.4**, all new settings with previews (stories/new-shorts.js, new-glass.js, new-posts.js). Pull requests 59 and 64 are replaced by it.
- **Settings Morphe removed** (`removedIn`) keep their code and stories but are not listed where the installed Morphe lacks them, in the web preview neither. They come back with a
  Morphe that has them. The checks and the animation check list every row (`window.MORPHE_EVERY_ROW`; `open(page, { latest: true })` is what users see).
- Small Morphe screens ("Shorts seekbar") head their New settings, so a card called "Height" says of what (`capNew`, list-render.js). A word dropped across a group
  never leaves two cards with one title (`kidTitle`).
- Liquid glass: Morphe's shader and its strengths (90 / 90 / 92 / 124 %) are the same in dev.4 as in dev.1, so the live preview's hand-drawn bar still matches.

## Ten points on 0.1.53 (branch `claude/project-thread-msf402`, Dec 28, checks/42.js)
- **Folds** (`keepFold`, list-render.js): sections and sub-settings the user folds are kept in the page's storage (`-folded`). What a search or Take me opens is open for that
  visit only (`foldsBack` when a screen opens).
- **New:** a double tap or a hold goes to the setting's own place, on a heading to its tab (`goToPlace`, press.js); Back returns to New. 23 reviewed settings left it, and settings
  the newest Morphe removed (`removedIn`) are never listed there. The preview is drawn at its final size with the press (`SCENE_SEL.new` answers "now").
- **Theme colors** (list-theme.js): Morphe's dialog redrawn with a live preview. Its presets and system colours are copied by hand from ThemeColorPreference.java: compare them when
  Morphe changes that file. Not tried on a phone.
- **Replaced settings:** Morphe 2.9.0-dev.4 replaced Unblurred thumbnails, Shorts seekbar, Shorts liked heart and Liquid glass. A row on a sub-screen the catalogue does not know
  carries that screen's name ("Shorts seekbar: Height"), and a one-word title is no longer taken for a renamed row (`bridgeRenames`). The new catalogue is in (above).

## Seven bugs on 0.1.52 (branch `claude/project-thread-msf402`, Dec 28)
- **Tabs, option pills:** only the word under the glass grows, starting from nothing halfway between two (liquid.js, morpheglass.js `growY`).
- **Locks:** a setting that needs several switches names only the one that is off (LiveSettings.unmet, list-needs.js).
  For any later Morphe: `liveNeeds` never asks for what already is so, a switch that is on comes last, `toldOtherwise` lets Morphe's answer win over a catalogue rule that names
  something else, and Take me's pop-up lists all that Morphe names with the side of each. Check 40.js plays 256 cases of made-up rules (the old logic got 48 wrong).
- **Morphe's glass code:** the daily watcher's pull request says when it changed, since the live preview draws it by hand.
- **Pop-ups:** while one is typed in, the app leaves the page its height under the keyboard (`MorpheApp.overKeyboard`, WebEditorDialog), so nothing is drawn again as
  the keyboard lands or goes; a part changes its lens only to one that is read (`lensRead`, layout.js).
  Emulator (Dec 28, `flash.js popup 3`): 3 of 9 films flash with the page resized as before, 0 of 9 now. The exit keeps its 200 ms but runs at an even pace
  (`DLG_CLOSE_EASE`): the old curve did nearly all of it in four frames in the middle.
- **Live preview, Liquid glass:** scrolling (ledger L-48). The bar is drawn as LiquidGlassEngine's shader draws it (stage-glass.js `bendLight`, `bubbleOf`): tint, shine, edge and
  the selected tab's bubble in one picture, the bubble's lens in the bar's own map. Compared by running Morphe's shader in WebGL over the same page. Not drawn there: the glow
  under a finger and the lens lifted by holding a tab (its story shows that), since a press in the preview picks a setting.
- **Eleven points on preview v295 (Dec 28, checks/41.js and 13.js):** 21 reviewed settings left New (catalogue `newSince.reviewed`). A rule with several ways out names only
  the ones with the fewest changes (`easiest`, list-needs.js), and says what they share once. Buttons that change bars in the navigation preview glide there (`barMove`, list-menu.js).
  `at(0, KEEP)` in a story switches off the engine's cut of the wait before its first change: only for a story whose opening must be read. Glass thumbnail badges and
  Theme colors have previews of their own; what Morphe's Theme colors dialog saves has no rows, so it reaches the page as companions (`rowless`, core.js) and the editor's own
  colours follow it (`themeRole`, stories/misc.js). Folders picked for Morphe's settings are said by name (FolderNames.java, not tried on a phone).
- **GitHub checks:** 12 machines with three browsers each (`run-parallel.js --part`), balanced by `tools/regress/times.json`; the animation check in four jobs.

## The Glass design drawn with Morphe's liquid glass (branch `claude/morphe-glass`, Dec 27, on `claude/new-setting-previews`)
- **Request (Max, Dec 27):** "Change the code for the glass design with Morphe's code. Maintain the look of toggles, tabs, blur logic, etc. total replacement.
  Try to maintain the full vs light glass logic or equivalent."
- **Done:** a pressed control's glass is Morphe's shader in WebGL 2 (`morpheglass.js`, driven by `liquid.js` `lqDraw`). The word copies, bend maps and SVG filter of a
  press are gone. The bars, dialogs and menu keep their SVG lens, with Morphe's bend. Full splits the colours, Light does not, Flat has no canvas.
- **Kept as it was:** the value wheel's and the unlock doors' own bend (`lensMap`; why: DECISIONS.md).
- **Look:** at 412x896, density 3, Flat is the same as before; at Full and Light the letters stretch slightly less.
- **Checked:** the full regress suite once, and the animation check at 360x740 and 412x896 (passes). 14 checks failed: 11 also fail on the unchanged base on this PC
  (`dec11-1711-relock-folds`, `dec20-engine-pill-remeasure`, `dec23-a-tap-paints`, `dec23-a-title-keeps`, `dec25-toggles-in-two-columns`, `dec9-card-growth-lands`,
  `comparisons-keep-their-place`, `estimated-likes-label`, `parts-table-the-live-previews`, `player-overlay-opacity`, `settings-of-new-morphe-sub-screens`); `comparison-layout-settles-first`
  passes alone (119 s of its 120); `lists-and-menu-nov30-1259` and `liquid-glass-round-2` were adapted to the new glass and pass. The suite was not run again after those two edits.
- **Frames:** on this PC (GPU and software) a held tab reaches its full press as fast as before.
- **Not checked:** a phone, the installed app, and frame times on a phone.

## Previews of the new Morphe 2.7, 2.8 and 2.9 settings (branch `claude/new-setting-previews` in both repos, Dec 27, on `claude/parts-table`)
- **Request (Max, Dec 27):** "I need you finish things, so I can review what you generated 1 by 1"; "official patches must be respected".
- **Done:** every setting that said "Preview unsupported yet" (87) has its preview, read from Morphe's code (68e450279, 2.9.0-dev.1) first: 58 stories
  (`stories/new-*.js`), 22 in the live preview, 7 that change nothing on screen. `WAITING` in `checks/08.js` is empty.
- **Morphe 2.9's ten merged lists** are wired: `MERGED` in `core.js` (an old switch reads as the list says), so the live preview, the stories and both bars (`BTNS`,
  `isShown`) follow them, `settings_button` and `toolbar_settings_button` too.
- **For Max to review, one by one:** https://claude.ai/artifact/9civz23gWEXVbqzX547Aaq (his answers are saved in the page's database, collection `verdicts`, one entry per setting, `new29__<setting>`).
  A setting leaves the New tab only when Max marks it done.
- **Guesses a reviewer should know:** the look of YouTube's own shortcut list; the speed badge in the speed stories (not in the app); the Gemini icon is the editor's spark;
  Use theme color for player icons shows orange when the theme's text is white; the tint intensity shows blue when no
  tint is chosen; Heart photo and the Shorts seekbar position use fixed examples; two glass settings differ only slightly, as in Morphe's code.
- **Checked:** every preview looked at at 360x632, no page errors; `convert.js`, `waits.js` and `xref.js` with `--check`; the check of new settings (`checks/08.js`) with the empty list;
  the engine's follow check on all 412 stories, 0 open findings, 13 known. Not run: the full regression suite, a phone.
- **First corrections (Max, Dec 27, 13:01), all in preview v286:**
  - *Discord animated artwork could not be unlocked:* the setting was added correctly; the New tab listed it without Discord Rich Presence, whose notice carries the
    button. A locked setting now has its own button, and its lock opens the pop-up of what unlocks it (`listsKey`, `groupLocked`, `SET_BY`, press.js).
  - *Clear search when opened played once:* pressing it again shut the preview for good, also for settings pressed after it (`SCENE_SEL` in misc.js, `playScenario`).
  - *Off and On slid from the sides to the top:* the pair was laid out at every height while the preview opened; it now has its full height from the start (`stageEase`).
  - *Hide status bar, tabletop:* the swipe down, as in Always. *Larger:* the search cursor and the display cutout (`topHalf7`).
  - *Now animated:* the old YouTube font, liquid glass badges, liquid glass player buttons. Pressed keys light up in the keyboard stories.
  - *Rules:* `opens-moving` is new in the animation check, `still` warns for new settings; four checks in `checks/39.js`. Animation check: all previews at 360x632, the new
    ones also at 412x896 and in the app look, 0 failures.
  - *Not found:* why Max saw no animation for Keyboard shortcuts; it played in every try on v285. Most likely the Clear search fault, which stopped later ones.
- **Second round (Max, Dec 27, 13:52), in v286:** Custom activity name's pop-up (`borrowPopup`: only what unlocks, no More), Morphe's "Placeholders: {...}" said in words
  (`holeWords`), Restore old YouTube font with the real letters (outlines of two lines, `FONT7`; the font files are not shipped). Moved out of the preview's New tab: Clear search
  when opened, Animate search bar cursor, Hide status bar (Keep player below display cutout was in its place already), Keyboard shortcuts (its switch; the single shortcuts stay
  New) and the font. Three more checks in `checks/39.js`; the pop-up check opens every locked setting's pop-up. An approved setting moved before today has no day, so a release
  doesn't list it; all of those are older than a week.
- **Third round (Max, Dec 27, 14:20), in v287:** Button spacing measures the median button as Morphe does (`glassButton`; the widest label filled the bar at every number) and a note
  on the bar says from which number it stands still (`spacingNote`). Disable auto-hiding navigation bar draws the bar as it is set up: size, bottom margin, detached search button
  (`nav7(tabs, true)`), and every story's bar follows Move You button to toolbar. Morphe's question names the setting and choice; cancelled by its button, Back or a tap beside it, the
  setting's card comes back with "Cancelled. ... is back on ..." (`showCancelled`). A cancelled choice leaves nothing to restart for, so no restart prompt is right. Three checks in 39.js.
- **Seventh round (Max, Dec 28):** "liquid glass in the live preview is NOT displayed/processing/rendering correctly." Morphe's Liquid glass was drawn there as a clear tint; the page behind ran straight through and the bar's rim ended in hard white arcs.
  `js/stage-glass.js` now bends it: a part of the preview or a story names its glass in `--bend` (`bendAs`, scenes/nav.js: kind, darkening over bright parts, blur) and gets an SVG lens after `LiquidGlassEngine.java`'s numbers (edge bend, colour split, pull to the middle). Maps are made per size, once it stands still; the tint is the fallback until then and where SVG lenses don't run.
  Not bent: the selected tab's bubble (inside the bar's glass) and glass over a Short (Morphe has nothing to bend there). The editor's own pressed glass (`liquid.js`, PR 62) is separate. Check `liquid-glass-in-the-live-preview-bends-the-page-at-its-edges`. Not tried on Max's phone.
- **Sixth round (Max, Dec 28):** the setting that unlocks the ones below it stays under the preview while it is off (`list-pin.js`): the main switch of the five tabs of `MAIN_SWITCH`, and an ordinary card whose locked sub-settings are open. It gives up its description as the list goes under it, and slides away once it is on.
  Its flash is a ring of its own now (the `mainsw` styling hid it), and it comes at every press on a greyed setting and on arrival from the search. Check `the-setting-that-unlocks-the-rest-stays-in-view-until-it-is-on`. Not tried on Max's phone.
- **Fifth round (Max, Dec 28):** a pop-up whose keyboard came on the second tap flickered at the end of its movement (seen in 0.1.51).
  - *Cause (emulator, real keyboard):* when the keyboard stands the app ends the page at its edge; Android's browser part then takes the keyboard off a second time for a frame or two
    (`visualViewport` 213 px of a page of 526), so the pop-up darted up and back; and sizes in `vh` and `max-height: 100%` changed at that same moment.
  - *Fix:* one placement for all pop-ups (`dlgFit`, `dlgGlide`, list-popups.js) measured from the keyboard's edge (`--vh`, `--dlg-kb`), so the page ending there changes nothing;
    in the app `visualViewport` is not read (`kbTold`, press.js). Place, height and the longest part move together in 300 ms, without the spring's bounce. A pop-up closed with the
    keyboard up shrinks from where it is seen (`dlgHold`). No Java changed.
  - *Checked:* `nothing-in-a-pop-up-moves-when-the-keyboard-has-risen` (39.js, six kinds of pop-up, page shrinking as on the phone); filmed on the emulator with Gboard. Not on a phone.
- **Fourth round (Max, Dec 27, 16:15), in v288:**
  - *Pop-ups that unlock:* the side each setting needs is worked out per setting (Player and miniplayer buttons was told "Hide"), one press frees everything in the pop-up, a list
    is a two-way toggle from its choice to the one needed (`borrowPopup`, `.onelt`). Custom activity name's preview shows the placeholders, then what they stand for.
  - *Keyboard:* every pop-up with a text box, and the value pill, glides with the keyboard (now `dlgFit`/`dlgGlide`, fifth round); the box typed in stays in view.
  - *Toast "Preview unsupported yet"* only on a page with a preview and never with a pop-up open. In the app the row's words are read again after an action (Auto-export's folder)
    and Morphe's own messages show in the editor (Select music playlists, `messagesToPage`). **Java part not compiled**; it reaches the app with the next release.
  - *A switch Morphe 2.9 made a list of* has no card beside the list (`replaced`, core.js): 'You' tab icon instead of three cards.
  - *Navigation page* scrolls under its bar and opens with a picture behind it. Match glass player controls edge shows both edges five times as large (`edgeNote`), and is locked while
    Liquid glass draws the bar: the catalogue tool now reads rules written in place (`lambda_rule`), which also gave the tint's strength its lock.
  - *Library is wider than You* by Morphe's own rule (median button, up to 2 dp a button on a wide phone, nothing at 360): left as it is.
  - Moved to their place: 35 settings (Liquid glass, shortcuts, account picture, 'You' tab icon, the four buttons). A list stands where its switch stood, in groups, boxes and the preview (`rowOf`). Four new checks in 39.js; 76 related checks run, all pass but `dec23-a-title-keeps-its-lines` (fails on v287's code too) and `clean-design-words` (now and then, when the machine is busy).
- **Review page** updated Dec 27, 14:20 UTC with the corrected films. **Next:** Max reviews the other New settings (82 left in the preview's list); move only those he names.
- **Preview:** v288 now; v285 also held everything of `claude/parts-table` (30a30ecf). The five checks of the parts table and the new settings pass on it (35.js, corrected for
  the new buttons); engine check on all 412 previews 0 open findings, 14 known. Saving an answer was tried on a local copy of the review page and in the live page's store.
- **Not done:** no pull request (none asked for). No release.
- **Thread:** "Finish previews for new Morphe settings"; compacted at least eleven times on Dec 27; corrections go to a fresh thread (HANDOFF.md).

## One shared parts table (branch `claude/parts-table` in both repos, Dec 27, on 0.1.50; thread "Previews follow your other settings")
- **Request (Max, Dec 27):** "yes, execute the refactor"; "yes" to the two extra check rules; on Shorts' Subscribe button: "morphe hides it by default, but it the
  user can show it, then it should appear"; and "we should then plan a coverage more carefully. intertwined settings getting updated in terms of previews between each
  other would be great."
- **Built:** `editor/web/js/parts.js` (`PARTS`: 23 settings by zone and name) read by the live scenes, the story kit and `btnorder.js` `FIXED`; with `BTNS` about 40
  settings are named once. 53 hand-drawn single icons tagged (mostly `data-part=""`, some now through `pb7` / `sb7`). Engine `follow.js` reads the table and has the
  rules `early`, `position`, `off-table`, and judges single icons.
- **Found on the way:** the engine check had never seen the finger (its element is a point, the test asked for a visible box), so `acts-on` had never run. Fixed; it
  then found 6 stories: three haptic feedback stories dragging a seekbar that Hide seekbar had made unseen (now in `SEEKBAR_USERS`), `show_settings_button_type` tapping
  an unseen navigation bar (`NEEDS`) and tapping the first gear on the phone (now its own class), and `navigation_bar_animations` tapping the bar's 1st, 2nd and 4th
  buttons (now its own three tabs by class). `miniplayer_restore_session` and `patches_update_notice` were false alarms (a part on a page not on screen yet).
- **Checked:** engine check, all 354 stories under three sets of settings: 0 open findings, 4 known (`engine/records/follow-known.json`: two parts outside the table,
  two settings newer than `morphe-facts.json`). Against the record made on 0.1.50 before the change: no story's parts differed after the refactor alone; after the
  tagging 10 stories differ, 5 by design (Fullscreen, gear and a Short's buttons now follow their settings) and 5 only in what the record counts. Regression:
  `checks/35.js` (4 checks; the two about the fixes fail on the old stories and pass now) and the six in `checks/15.js` pass. A planted fault fires `early`,
  `position` and `off-table`. Not run: the full regression suite, the animation check, `convert.js --check` (CI runs them on push).
- **Plan for the rest:** https://claude.ai/artifact/H7ZvEKN2eSK7JPeF7nCzey. Max's answers (Dec 27): "1 - Yes. 2 - Yes. 3 - Sure." (measure first; look settings with
  labels, layout and logo but no colours; the order stays).
- **Batch 1, the measurement, is done** (thread "Continue One shared parts table", Dec 27; engine only, no story touched). `follow.js --measure` learnt 259 settings from
  the live previews (39 already in the table); 47 settings are drawn by hand in 69 of the 354 stories, 1,449 look-alikes sorted out, none left unplaced.
  Under a video 43 stories (Up next rows 30, action bar 12, Like / Save / Share 10 each, comments entry 7, channel bar 4), description 1, comments 1 setting each in 2,
  posts 2, feed 11, fullscreen quick actions 1, player 3, player menu 4, navigation bar 4 (car display), miniplayer 2, notification 1. The action bar's own settings have
  no hand-drawn story: they animate the live preview. The ranked list: `node engine/follow.js --measure --check`.
- **Checked for it:** `main` (Morphe 2.9 catalogue) merged in; engine check 0 open findings, 2 known; `selftest.js` passes with a new check for the ranking. GitHub's
  editor checks passed on the branch before that merge. Not run: the editor's regression suite and the animation check (no editor source changed).
- **Batch 2, under a video, is done** (e25a7aab, thread "Make previews follow related settings", Dec 27). `PARTS` has the zones `watch` and `description`, the kit the builders
  `next7` and `acts7`; the live watch page reads the same names. 51 previews follow Hide related videos, the action bar and its buttons, the comments, the channel and the
  chapters. In 12 of them a part the preview acts on stays, dimmed (the page scrolled in Ambient mode, the Share button tapped, the like count, the comments carousel).
  A button inside a part goes with it (tags inside tags), which is what batch 3, "Parents", asked for.
- **Checked for it:** engine check 0 open findings, 7 known; at Morphe's defaults the 51 previews' texts, icons and coloured boxes stand where they stood at the start of each
  preview, and no other story's record changed; `checks/36.js` fails on the old previews and passes now, `checks/35.js` passes. `--measure`: 35 settings in 30 stories are
  still drawn by hand, none under a video. Not run: the full regression suite and the animation check.
- **Batches 4 and 5 are done** (same thread, Dec 27): comments, live chat, community posts, the feed, the player and its menu, quick actions, the car display's bar, the
  miniplayer and the media notification. `PARTS` has the zones `menu`, `quick`, `comments`, `liveChat`, `post`, `miniplayer`, `notification` and more names in `player`
  and `feed`; the kit has `menu7` and `views7`, and `item7` takes a part. 80 settings are followed (48 before).
- **Seen at Morphe's defaults:** the queue button in Swap queue actions and the loop button in Do not remember Loop video are dimmed, because Morphe leaves both buttons
  off; the two previews act on them. Every other story's parts stand as before.
- **Not modelled:** Morphe also takes the menu's Loop video row away when its own loop button is on. The view count badge on a thumbnail stays with Hide view count
  (Morphe reads the count before hiding it), so it is marked as a look-alike.
- **Checked for it:** engine check on all 354 stories 0 open findings, 11 known; `--measure`: 0 settings still drawn by hand; `checks/37.js` fails on the old previews and
  passes now, `checks/36.js` passes; 24 changed previews compared by eye, old, new and with the settings on. Not run: the full regression suite and the animation check.
- **Batch 6, the look settings, is done** (thread "Draw look settings in every preview", Dec 27); it was the plan's last batch. Drawn through the kit's builders, so every
  preview that uses the part follows: the header logo (about 60 previews with YouTube's header, the live feed, the search and theme pages), the feed card layout (about 55
  previews with a large feed video; the live feed now draws the two glow layouts too), navigation button labels and You as Library, narrow buttons, bar style and glass bar
  (31 previews with the navigation bar), Shorts action button labels (12) and the video action bar layout (12).
- **Left out of batch 6:** colours (Max's decision); the glass bar's size and bottom margin (live preview only); icon styles, search bar type, miniplayer type and corners,
  glass badges, SponsorBlock's square and compact buttons, the swipe overlay style. "Default" of the action bar layout is YouTube's own test, drawn as Classic.
- **Checked for it:** all 2,240 story pictures and 714 live screen pictures at Morphe's defaults against the version before: the only shift it caused (a channel name in
  Swipe up to expand) was put back; the others that differ also differ between two runs of the old version. Engine check 0 open findings, 11 known. `checks/38.js` fails on the
  old previews and passes now; 35 to 37 pass. GitHub's checks of d423dbf2 failed in two of 35's checks, which did not draw the parts batches 4 and 5 had added; corrected.
  Not run: the full regression suite and the animation check (GitHub runs them on the push).
- **Preview:** v284 = this branch merged with `claude/new-setting-previews` (ee6d758c, live as v283). Followed by v285 (first section).
- **Thread:** the batches 4 and 5 thread compacted twice; the batch 6 thread more than once.
- **Not done:** no pull request (none asked for). The Morphe 2.9 lists that replace switches are wired on `claude/new-setting-previews` (section above).

## Settings catalogue of Morphe 2.9.0-dev.1 (pull request 56, branch `auto/morphe-catalogue-v2.9.0-dev.1`, Dec 27, on 0.1.50)
- **Request (Max):** find out why pull request 56 marks 21 settings as removed and why three checks fail, and fix it ("yes, fix").
- **The 21 are real, not a misread:** Morphe 2d85ada48 merged 20 switches into 10 lists, 3a69292c8 took out DeArrow's "Show unblurred thumbnails". They stay, marked
  `removedIn` (DECISIONS.md, Dec 19), because the stable Morphe still has them. Old settings and the list each became part of:
  `disable_ambient_mode`, `disable_fullscreen_ambient_mode`: `disable_ambient_mode_where`; `disable_hdr_video`, `force_hdr_video`: `hdr_video`;
  `hide_account_picture`, `hide_account_picture_as_library`: `you_tab_icon`; `hide_` and `seek_notification_media_prev_next`: `notification_media_prev_next`;
  `hide_post_like_dislike_buttons`, `hide_post_dislike_button`: `post_like_dislike_buttons`; `hide_status_bar`, `hide_status_bar_tabletop`: `hide_status_bar_mode`;
  `hide_subscribed_channels_bar`, `hide_subscribed_channels_bar_names`: `subscribed_channels_bar`; `ryd_feed_like_count`, `ryd_feed_like_ratio`: `ryd_feed_likes`;
  `show_settings_button`, `show_settings_button_type`: `settings_button`; `show_toolbar_settings_button`, `show_toolbar_settings_button_type`: `toolbar_settings_button`.
- **What was misread:** Morphe's `parentNot(LIST, VALUE)`, "any choice but this one", came out as "the list is off". A list never is, so six settings were locked for good
  in the web preview and named the wrong reason in the app (Avoid the display cutout, Bypass Ambient mode restrictions, the Ambient mode item of the player menu, the
  place of the feed's like counts, the toolbar's Settings button; the DeepL key already on `main`). Also: YouTube Music's side of a rule was read for Translation
  language, and Player overlay opacity had no place. All fixed in `extract_catalogue.py`; Morphe 2.8.0 read again gives `main`'s catalogue but for the DeepL key.
- **The three checks:** 19 new settings have no preview (now on the waiting list, `checks/08.js`); `glass-list-tap-release` and `-light` tapped a switch the new
  "HDR video" card had pushed below the screen (the check now scrolls to it). No fault in the editor.
- **Checked:** the new check in `checks/16.js` fails on the catalogue as the watcher made it and passes now; the whole set passes on GitHub.
  `two-list-designs-morphe-is-the-switches-one` failed there once and passed when repeated, and three times on this PC (timing).
- **Not checked:** a phone; the look of the 19 new cards.
- **Next action:** none here; merged on Max's word (Dec 27). The ten new lists are wired on `claude/new-setting-previews`.
- This thread was compacted once (Dec 27).

## Four speed fixes (branch `claude/speed-fixes-dec26`, Dec 26, on 0.1.49)
- **Request (Max):** "Perform those analysis then, parallelize work", then "Yes fix the flick." The other three were built on the coordinator's word, before Max asked to merge.
- **Built:** L-34 with L-40 (a screen still being drawn: `list.js`, `list-render.js`), L-38 (many settings saved with one write: `app-post.js`, `SettingsBridge`, `PendingChanges`,
  `WebEditorDialog`), L-35 (previews that never stopped: `section-order.js`), L-33 (even flicks: `interactions.js`). Figures in OPTIMIZATION_LEDGER.md.
- **Checked:** animation check, 0 failures at both sizes. Regression checks: three fail, and fail the same way on 0.1.49 on this PC: `dec23-a-tap-paints-each-part-once`,
  `round-7-5-pills-read-well`, and `dec11-1711-relock-folds` (now and then: 6 of 8 on either). `scroll-less-sensitive` and `fling-never-jumps-to-the-top` (`checks/01.js`) now
  give their finger's own times: on this PC it rested 45 ms before it lifted, which the even flick rightly takes as standing still (over 40 ms, as Android does).
  Look and motion against 0.1.49: no visible difference but the length of a flick.
- **Not checked:** a phone; TalkBack; the Java side of L-38 has no check of its own (tried on the emulator with Morphe 2.7.0-dev.6 only).
- **Next action:** Max, Dec 26: "Merge everything, make new test release" (the release thread does both).

## Performance analysis of 0.1.49 (branch `claude/perf-analysis-dec26`, Dec 26)
- **Request (Max):** measure scrolling, playing previews, saving, and the slow taps. Analysis only: no product file is changed.
- **Done:** four areas, each measured and then measured again by a second, independent pass; L-33 to L-43 and a new priorities table in OPTIMIZATION_LEDGER.md.
- **Outcome:** at full PC speed the editor is fast. Worth building: L-34 with L-40 (a screen still being drawn), L-38 (many settings at once), L-35 (previews that never stop).
- **Not covered:** any phone. The prototypes in `docs/prototypes/dec26` did not go through the regression checks.
- **Next action:** L-36, L-37, L-39, L-41 and L-42 stay open; the rest is built (section above).

## Emulator test: a change made in the editor is saved (branch `claude/emulator-save-test`, Dec 26, on 0.1.49)
- **Request (Max):** an automatic test that changes a setting inside YouTube and checks that it is saved.
- **Built:** `editor/tools/device/saved.js` (what it does and how to run it: the README beside it). `connect.js`: `open.js`'s way into the editor's page, now shared.
- **Checked on MorpheVE36** (YouTube 21.44.528, Morphe patches 2.7.0-dev.6): passes on 0.1.49 (three runs), also with the editor switched off at the start.
  Fails on 0.1.48 (the row's title 11.4 dp low) and on 0.1.38 (no entry, the bug of Dec 16, with the two logged errors).
- **On the newest Morphe (Dec 27):** passes with editor 0.1.50 on YouTube 21.49.128 with Morphe patches 2.8.0 and with 2.9.0-dev.2. (Patches 2.8.0 no longer apply
  to 21.44.528.) The test failed first, by its own fault: Feed now opens with a New settings block, so the first switch is below the screen; it scrolls there now.
- **Found by it, on branch `claude/youtube-versions-2.8`:** the editor's list of YouTube versions was still that of Morphe 2.3.0. The patcher skipped the editor on 21.49.128
  ("incompatible"), and the list also lacked 21.35.448, the newest version Morphe 2.8.0 calls stable. Now the list of 2.8.0 (`scripts/sync_compatibility.py`): the patcher
  applies the editor without `--force`. 21.45.82, 21.44.528, 21.43.523, 21.30.216 and 20.51.39 left the list, as in Morphe's own. Not released.
- **Limit:** run by hand, before a release.

## Tabs with one main switch (branch `claude/main-switch-designs`, Dec 26, on 0.1.48)
- **Request (Max):** the main toggle on top without a card, like the info notes; its settings below as normal ones, greyed until it is on. Of three designs Max
  picked the first, with the controls left out or greyed, "whatever offers best performance".
- **Built:** `MAIN_SWITCH` in `list-layout.js` names the tabs: Flying comments, Discord, Snackbar, SponsorBlock, Ghost mode. `mainPlan` and `markUnder` in
  `list-render.js` list and grey them; a press on a grey control is stopped in `press.js`. The controls stay, greyed: the faster of the two (L-32).
- **Unchanged:** Explore menu and Enhanced Ambient mode keep their sub-settings (borderline, not asked). `PARENT_OF` still names the main switch, so locks, search and the
  previews work as before.
- **Checked on the PC:** all five tabs off and on (new check in `tools/regress/checks/30.js`), in the Morphe, Glass and light YouTube designs; the regression checks. Nine or so checks
  that used these tabs as their example of sub-settings now use Translate live chat, or expect the new layout. Animation check: 0 failures at both sizes.
  Two checks fail here with and without this change: `dec23-a-tap-paints-each-part-once`, and `round-7-5-pills-read-well` (now and then).
- **Not checked:** on a phone.
- **Next action:** Max tries it in a test release.

## The entry's title in Morphe's own settings list (branch `claude/center-entry-title`, Dec 26, on 0.1.48)
- **Request (Max):** "Why is the text of the visual settings here not centered?"
- **Cause:** the entry copies the row layout of the first entry below it. Since Morphe groups its list, that is the section header Content, whose
  title has 24dp above and 6dp below (YouTube 21.44, `preference_group_title`), so the title sat 9dp lower than the switch.
- **Fix:** `EntrySwitch.onCreateView` gives the title the same room above and below; the row's height, font and left edge stay.
- **Seen on the emulator** (Dec 26): the title 2.3 dp off the switch's middle, 11.4 before. Regression check: `editor/tools/device/saved.js`. Not seen on a phone.

## Live preview and the navigation settings, and Morphe's Liquid glass pop-up (branch `claude/preview-pass-dec25`, Dec 25, on 0.1.47)
- **Request (Max):** a pass over how the live preview behaves with the navigation settings and their combinations, and what to do with the
  new pop-up of the official patches (override, merge, investigate).
- **Preview, fixed** (48 combinations drawn on the PC at phone size, compared with Morphe 2.7.0's code):
  - a glass bar whose width changed came to rest off centre or past the edge (`hugComponents` pinned its margin in px while it still glided);
  - Narrow navigation buttons with many buttons ran off both ends, and cut "Subscriptions" with five;
  - Downloads, History, Series, Hide account picture and Show the tab as Library drew nothing; Morphe's own buttons were in the wrong order
    (now Watch later, Downloads, History, Search, Settings, Series, then You: `btnorder.js BTNS`);
  - the Miniplayer and Shorts tabs' bars ignored Hide navigation bar, and the glass bar's height, width, spacing, bottom margin and edge; Shorts
    drew no glass bar. One set of measures now: `scenes/nav.js` `glassShape`, `glassButton`; `navRoom()` in `scenes/miniplayer.js` places what sits above;
  - in the app, the phone's Maximum width and Button spacing never reached the page (settings without a row: `rowless()` in core.js and
    `editable` in WebEditorDialog.java).
- **Max's choice (Dec 25):** "bypass the official one and use our [live] previews, while adapting to the changes the official patches made"; drawing
  stories for the new settings waits for Max's review on the PC. Then: "Finish this and make new test release" (the release thread makes it).
- **Liquid glass, built:** Morphe 2.8.0's nine settings behind its `morphe_liquid_glass_settings` pop-up are cards of the editor on the Navigation tab, under
  "Liquid glass"; Morphe's row is left out (`REDESIGN_OMITS`). The phone sends them, with Morphe's own words, although they have no row
  (`LiveSettings.IN_POPUP`; also the glass bar's height, Maximum width and Button spacing), and a saved one is loaded back into Morphe's own class
  (`WebEditorDialog.liquidGlassChanged`). A Morphe without Liquid glass, or a build without a part's glass patch, shows no card for it.
- **Drawn live:** the navigation bar, the Detached search button and Tint (Navigation), the bar and miniplayer (Miniplayer), the bar (Shorts), the badges (Home), and
  Move You button to toolbar. Hold and slide tabs, Menus and popups, and Player buttons say "Preview unsupported yet", as do the Miniplayer and
  Thumbnail badges cards themselves.
- **Catalogue 2.8.0:** in this branch, 1042 settings, with the reader fixed for 2.8 (sliders, conditional rows, pop-up settings). Pull request 50 is the watcher's own,
  made by the old reader: 39 rows are lost in it. Do not merge it; this branch replaces it.
- **Merged in:** `claude/project-thread-msf402` (tonight's four other branches).
- **Checked, Liquid glass:** two new checks in 28.js (the cards, the live preview) fail on the code before and pass now. On `cb7d040` GitHub ran both suites: all passed.
  On this PC `dec23-a-tap-paints-each-part-once` still fails, as on 0.1.47. Java compile and `check_morphe_api.py` clean; story check: the same two old findings.
  Not on a phone, and the saving into Morphe's class not run in a real YouTube.
- **Context:** this thread was compacted seven times on Dec 25.
- **Checked, first part (`2a0fe01`):** two new checks in 28.js fail on 0.1.47 and pass now. Whole regression suite: one fails, `dec23-a-tap-paints-each-part-once`, and
  `round-7-5-pills-read-well-and-hold-still` failed once and passed alone; both failed on 0.1.46 on this PC too. Animation check at both sizes: nothing about these
  settings. ES module checks, Java compile and `check_morphe_api.py` clean. Story check (`follow.js`, 354 stories): two findings, Downloads and
  History are missing from the engine's `morphe-facts.json`, which is from before Morphe 2.7.
- **Not done:** not on a phone; a glass bar with every button hidden still draws a small empty capsule (Morphe's own behaviour not looked up).

## Original / Morphe changes only the live preview (branch `claude/original-morphe-preview-only`, Dec 25, on 0.1.47)
- **Request (Max):** "Why are things outside the live preview changing when Original vs Morphe are toggles... unintended bug. Must only be inside the live preview..."
- **Cause:** the cards, dialogs, locks, Reset and the page's colour read the preview's value (`V`, YouTube's own values in Original) instead of the saved one (`state`).
  Old: 0.1.41 has it too, parts of it since 0.1.13. 0.1.47 did not cause it.
- **Fix:** everything outside the preview reads `state`. This also ends a loss of data: in Original, removing one entry of a list setting (Hide keyword content) emptied the whole list.
- **Look inside the preview:** the scenes' HTML is the same in both modes on all screens (four sets of values, Glass and YouTube), except that Shorts keeps
  its height in Original (464 px instead of 420 while Clear screen or Download is on), so the list below stays where it is.
- **Checked:** `dec25-original-morphe-changes-only-the-live-preview` (new, fails on 0.1.47 with 7,298 parts changed) and the regression checks that touch the switch, colours, orders, locks and lists.
- **Not done:** nothing checked on a phone.

## The first opening since YouTube started (branch `claude/first-open-smooth`, Dec 25, on 0.1.47)
- **Request (Max):** "continue investigating how to smooth out cold start of the redesign when triggered. It works fine after the first but first always stutters...ram prewarm?"
- **Done:** L-30 in OPTIMIZATION_LEDGER.md. The web engine and Morphe's texts are made ready while YouTube rests (`EngineWarmup`). Emulator, 9 fresh starts each: the first frame
  after the tap 672 to 260 ms (a second opening: 116). Costs about 36 MB while the redesign is on.
- **Tried and taken out:** drawing the page unseen before it grows in (L-31): a shorter pause, but the editor came 0.9 s later.
- **Checked:** `check_morphe_api.py` on Morphe 2.8.0; the build patched and opened on the emulator. No regression check (native, needs a patched YouTube).
- **Open:** nothing measured on a phone; the growth's own frames can only be judged there.

## Tutorial brought up to date (branch `claude/tutorial-up-to-date`, Dec 25, on 0.1.47; not merged)
- **Request (Max):** see if the tutorial is up to date, make a pass. Read as: fix what is outdated, no redesign.
- **Light theme:** with YouTube light, Original and Morphe drew dark text on the tutorial's dark cover, and Glass white tab names on white. It now has its light look (lite.css).
- **Matches the editor again:** the menu opens from the back arrow in the app (from the icon on the web), its rows are the real ones (UI design, Settings design,
  Group screens into tabs as Off / On), comments show on the Comments tab, the search bar and its count, "Only Player controls" in Reset, "another screen" when screens are not grouped.
- **Original / Morphe demo:** only its preview changes, as Max asked for the editor on the same day (that fix is another thread's).
- **Checked:** every page in the app at 360x632, dark and light; two new regression checks (checks/28.js), both failing on 0.1.47. Not on a phone, full suite not run.
- **New tab page (Max: "The new tab is important"):** after Search, reset and compare. Opens App, then New (the New settings screen while screens are not grouped); the
  preview folds away and the list shows under each page's name. It is shown also while nothing is new, when the real tab is absent. Check: `dec25-tutorial-explains-the-new-tab`.
- **Not added:** folding sections, drag to rearrange.
- **Thread:** compacted once on Dec 25.

## Settings that jumped now move (branch `claude/animate-layout-toggles`, Dec 25, on 0.1.47)
- **Request (Max):** "group screens into tabs toggle doesn't have an animation when toggled...needs to be smoothed out. See if any other setting doesn't have an animation."
- **Found:** 689 toggles and option lists tapped twice in the app view at 395x860 (Clean, Original design, dark); 70 flagged, 23 again from a page at rest. Hidden
  and locked cards were not tapped, an option list only on its first other option, and changes inside the preview were not measured.
- **Group screens into tabs, Reset screen order:** the old cards fade out where they stood, the new ones fade in, a row that moved glides (`menuSwap`, list-menu.js).
- **Preview area** in tabs without one (Discord, Ghost mode) and in New: eases open and shut (`stageEase`, `stageShut`, select.js). `.stageshut` while it closes.
- **A card that locks again** keeps its height until its lock is shut, also a card of its own (`holdRelocks`; class `closing`; `rowHid`: `.hide` counts only inside a fold).
- **Toggles in two columns** glide to one column and back (`duoGlide`, list-render.js; DeArrow titles, Action bar buttons). **A group's notice** unfolds and folds.
- **Checks:** `tools/regress/checks/29.js`, five, each fails on 0.1.47. The 25 cards measured again: none moves in one frame. 128 related regression checks run: one slowdown found and fixed
  (a group's notice was measured off screen too); `round-7-5-pills-read-well-and-hold-still` fails now and then, on 0.1.47 as well. Whole suite and animation check not run.
- **Left as it was:** UI design changes the colours at once (nothing moves). **Not done:** nothing seen on a phone.
- **State:** branch pushed, no pull request, no release asked.
- **Thread:** compacted twice on Dec 25.

## Performance pass over the whole editor (branch `claude/optimization-ledger`, Dec 25, on 0.1.46; released as test 0.1.47)
- **Request (Max):** find and remove stalls, dropped frames and late reactions in all designs, Full Glass first, without changing look or motion, and keep a ledger.
- **Original / Morphe (Max: "continue on optimizing the Morphe to original work"):** L-28. In Glass the longest pause is about 30 % shorter on Feed and 18 % on Player at quarter
  speed, 46 to 34 and 33 to 26 ms at full speed; the Morphe and YouTube designs are unchanged. Regression suite: the same two checks fail as before. Not on a phone.
- **Done before:** five fixes, L-21 to L-25 in OPTIMIZATION_LEDGER.md, which holds every figure, the rejected ideas and what was compared. The one that can be
  noticed: on a display faster than 60 Hz nothing was made ready after opening (`getReady`, app-post.js).
- **Measured:** first tap 4 s after a start, this PC at 240 Hz, 8 pairs, longest pause: Feed 102 to 25 ms, Player 100 to 17 ms. Ordinary taps: fewer
  style and layout passes, times without a clear difference.
- **Tools:** nine cases where a measuring tool could pass or fail without a proper measurement now stop with an error (`equiv`, `glassperf`, `animcheck`, `fuzz`,
  `run-parallel`, `device/open.js`, `bench`). `bench.js` starts every tap in Morphe, except the Original / Morphe one.
- **Checked:** 7,680 screens and opened cards, 2,240 story pictures and 48 glass presses against 0.1.46: no real difference. Animation check and 30 random runs clean.
  Regression suite: two checks fail, on 0.1.46 too on this PC (`dec23-a-tap-paints-each-part-once`, `round-7-5-pills-read-well-and-hold-still`).
- **Not done:** nothing measured on a phone (parked until Max asks).
- **Thread:** compacted nine times on Dec 25.

## First openings after a fresh start, and the glass of quick taps (branch `claude/project-thread-msf402`, Dec 24, for 0.1.46)
- **Request (Max):** Niconico comments still stutters on its first cold open, as other first openings do, and is smooth afterwards;
  the glass toggles lost their pop and their transitions.
- **Quick taps:** since 0.1.42 a tap under 100 ms on a toggle, a section arrow or a dropdown button skipped the glass and only slid the
  thumb. Taken out (`lqQuickTap`, `liquidTapSwitch`, the `glass-slide` animation): quick, late and held taps move as in 0.1.41, frame by
  frame in dark and light.
- **First openings, cause:** the first time a look is drawn, the graphics side builds its drawing programs in the middle of the motion:
  51 on the first tap of Niconico comments, 8 to 13 on the second, 4 to 7 later. The page's own work is the same each time.
- **Fix:** `web/js/rehearse.js`. While the page rests, a copy of each screen, at an opacity of .004, goes once through the motions of a tap:
  the glass on a tab, a toggle and a pill, the slide of a tab change, a group opening with its unlock doors, a fold, a pop-up, the
  slide back to the menu. A finger, a key or a call from the app takes it away at once. The screens a tap can open next come first, then the other tabs in the order of the menu (all 31 in about half a minute).
- **Counted** (`tools/cold/cold.js`, a new browser each time, 0.1.44 to now, menu at rest for 16 s): a card 22 to 0-4 programs, Seekbar tab
  37 to 5-8, Flying comments tab 31 to 9, Niconico comments 51 to 7, first toggle on Feed 27 to 11, Back 21 to 9, search 25 to 10.
- **Left:** a tap in the first seconds after opening comes before the rehearsal; a preview's own drawings that no copy shows.
- **Motion audit (Dec 25; Max: "I don't want the look changed, only optimized."):** about 45 motions of 0.1.41 and this branch filmed on a
  stepped clock, side by side, in all three designs, dark and light. Speed work since 0.1.41 had changed six more, now as they were:
  - an opening card's soft spring at the end (app-post.js `cardGrow`: `--spring-soft`);
  - the glass on a tapped tab where the preview changes height (liquid.js `lqGone`: the tab row is `inert` then, not covered);
  - a search result slides in (select.js, list-search.js: no direct draw; it costs about a quarter second against 0.1.45);
  - a tap during Back: the rest of the slide at 90 ms for the whole way, at least 40 (it was 52 and 20);
  - the faint shade a tapped button keeps on a touch screen (no `@media (hover: hover)` around the shades);
  - a selected card's tint when its own toggle is tapped (list.css: no `@starting-style` on `--sel`, it blinked).
  - Also: the two parts of a group's glass edge no longer draw the same pixels where they meet (glass.css).

## Smoother motion at Full glass (branch `claude/smoother-animations`, on top of `claude/niconico-first-open`, Dec 24)
- **Request (Max):** go through the sections, press things, and refine timings and dropped frames, above all at the heaviest
  glass; improve the core of the animations where that helps the glass.
- **Walked:** 214 taps over all sections on the emulator, each traced. Late frames wait for the graphics side (drawing and
  handing over pieces of the page), hardly ever for the page's own code.
- **Glass edge of a group:** one box as tall as the group, so all of it was drawn anew at every frame of a fold. Now two
  parts of a fixed size (glass.css). The look is the same but for a few pixels where the sides meet the bottom corners.
- **Work for later:** the glass prepared ahead (`liquidWarm`) and the screens drawn ahead (`getReady`) ran between the frames of a
  motion. They now wait for `stillMoving()` (liquid.js) to say it has landed.
- **Value wheels:** each kept a graphics layer at rest (18 on Flying comments). Now only while it turns (list.css).
- **Measured** (emulator, old and new in turn, medians of 4 taps, final version): longest pause Flying comments on 199 to 117 ms,
  off 142 to 129; Ghost mode on 149 and 158, off 120 and 120 (no difference; an earlier run had it 140 to 99). Pieces drawn per
  tap about 10 to 25 % fewer in both. Choices, tabs, card openings and long presses: no difference.
- **Timings:** no duration or curve was changed.
- **Device tool:** `tools/device/open.js` had timed the installed page for every version (FAILED_APPROACHES.md); it now loads each
  version for real (`tools/device/page.js`).
- **Checks:** three in `tools/regress/checks/26.js`, all fail on the old code.
- **Second part (a new thread, same branch), the taps themselves, on every design:**
  - Three style rules ended in "any part" (`> :not(.ctl)` after `:has()`, `+ .group > :first-child`, `.painting *`), and the
    browser then styled whole cards and groups again at every tap. They now name their parts (list.css, workbench.css, motion.css).
  - A redraw gave its new cards their marks after a first pass as `.painting`; now before the browser first looks at them (`paintList`).
  - Original / Morphe glided every changed toggle of the list, 18 on Feed; now only those on the screen (`renderList`).
  - A group that waited whole below a new screen's first page came in one frame (Feed: 95 cards); now card by card (`growRelease`).
  - Work of one tap, old and new in turn, headless at a quarter of the speed, medians: Feed switch 257 to 194 ms, Player switch 170 to
    148, SponsorBlock 213 to 163, Ghost mode 123 to 100, Seekbar switch 139 to 109, Flying comments 163 to 131, Shorts switch 153 to
    127, Original / Morphe 454 to 345. Not measured on the emulator or the phone.
  - Same look: every part's place and style on all 28 sections at rest, in Glass, Material and YouTube, old against new.
    Of 96 filmed glass presses 66 are the same; the tabs differ as much between two runs of the old code, and the Original / Morphe pill by a
    line of one pixel at its edge while it moves.
  - The full regress suite passes. One check (`switches-design-has-a-glass-look`) tapped a switch above the screen; it now taps one in view.
  - Checks: three more in `tools/regress/checks/26.js`, all fail on the old code.
- **Third part (thread "find new optimization targets", same branch), the whole editor used by hand, headless:** 28 sections, 543 taps, 28
  rapid, interrupted or combined scenarios, all 61 section folds. No page error, no stuck motion, no wrong value.
  - Closing search drew the whole screen in one step. A long screen now comes back first page first, as in a tab switch (`setSearch`,
    `drawTab`); behind the menu the rest waits until it is opened. Longest frame on Feed, old and new in turn, medians of 5, a quarter
    of the speed: 412 to 214 ms, after typing 525 to 152; back to the menu 283 to 254 (within the noise).
  - Fullscreen with "On the player" folded: the next tap made seven other toggles 22 px narrower. A folded section now keeps its say in the
    shared width (`evenToggles`). The other 60 folds were right already.
  - Since this branch's first commit the screens drawn ahead waited their whole rest again after any motion, so a tab tapped soon after a
    screen opened was drawn only then. They now look again 150 ms later (`getReady`): ready about 0.8 s after opening a screen instead of
    1.6. GitHub's check `tab-tap-lays-out-the-row-a-few-times` had failed on both earlier pushes for this: 64 and 57 style passes, limit 50; 33 now.
  - Checks: two more in `tools/regress/checks/26.js`, both fail on the old code. 34 related older ones pass; the full suite is left to CI.
  - Tried without a clear gain and taken out: FAILED_APPROACHES.md, Dec 24. What is left, ranked: ROADMAP.md.
- **Fourth part (thread "Continue to next speed target", same branch), one switch redraws only what it changed:**
  - One switch on Feed made 30 cards new and 1 had changed: headings, notes and locked cards were always made new. Now they are kept
    when their markup is the same (`paintList`). Player made 9, Miscellaneous 10; all three make 1 now.
  - Three of Player's were area boxes whose rows the fitting had put in another order: a drawn card is now matched by its markup (`cardKey`).
  - `hideLocked` now also brings a kept card back, and `syncHeads` writes a title's count only when it differs.
  - Work of one tap, old and new in turn, alone, headless at a quarter of the speed, medians of 14: Feed 181 to 149 ms (first frame 248 to
    192), Player 127 to 75 (first frame 174 to 111).
  - Same look: place, size and 15 style properties of every part on all 28 sections after switching and folding, in Glass, Morphe and
    Original, old against new: no difference.
  - Check `dec24-a-switch-draws-only-the-cards-it-changed` fails on the old code. `dec24-a-tap-styles-only-what-it-changed` measured against
    the number of new parts, now next to none; it has a fixed limit of 700 (402 and 495 now, 983 and 1247 with the bug it guards).
    The other related checks pass; the full suites are left to CI.
- **Not seen:** nothing on the phone (Max: later); the fourth part not on the emulator either. The preview is v279, all four parts.
- **Context:** the first thread compacted at least four times, the second twice, the third twice, the fourth once.

## First opening of a dropdown (branch `claude/niconico-first-open`, Dec 24)
- **Request (Max):** "Niconico comments" needs an optimization pass on its cold open, and the other affected dropdowns.
- **Glass pictures:** the glass's bend maps were drawn on canvases of the graphics chip, and turning one into a picture waited
  for the chip in the middle of the opening (83 of about 100 ms). They are now kept in memory (`willReadFrequently`: liquid.js,
  layout.js, scenes/ambient.js). Liquid maps identical to the bit, lens maps at most 1 of 255 levels off.
- **Lock openings:** cards that waited for the group to unfold played theirs off screen too (18 at once, 6 on screen). Where
  each card ended up is now asked as the openings begin (`unlockLate`, list-glide.js).
- **Measured on the emulator** (app patched with 0.1.43 plus its fixes against this branch before the ambient.js line, first
  opening after a fresh start, two runs each): longest stall Niconico comments 94 to 123 ms, now 36 to 44; Live chat
  translation 84 to 109, now 55; SponsorBlock 84 to 116, now 45 to 51.
- **Left alone:** the fonts for Japanese, Korean and emoji cost 200 ms headless on Windows, but 1 to 2 ms on Android (32 ms once
  after a restart of the device).
- **Check:** `dec24-a-dropdown-opens-without-work-...` in `tools/regress/checks/25.js`, five dropdowns, fails on 0.1.44.
- **Not seen:** nothing on the phone. The emulator still shows late frames of 100 to 200 ms as the doors open, on the first
  and later openings alike, with the page itself idle: its own drawing, so unknown for the phone.

## Glitches found in 0.1.43 (branch `claude/fix-0143-glitches`, Dec 24)
- **Request (Max):** the glows jump as the keyboard comes in search; an expanded card snaps closed when a toggle is
  pressed; the "Ambient mode" tab opens with a lag, and any other tab like it; the editor flashes on coming back to YouTube.
- **Glows:** `glassArtPlace` (layout.js) sized them to the page the keyboard left. They keep the whole page's size while
  a keyboard covers its end. `kbUp` (press.js) cannot tell: it does not count the search field.
- **Expanded card:** a toggle redraws the list, and the redrawn card did not take over the running fold (list-render.js).
- **Ambient mode:** its light was two page-wide live blurs behind masks; now one quarter-size picture per Light blur value
  (`ambLight`), at most 16 of 255 levels off. Every number of a number wheel was a layer with a blur of its own (33 there, 61 on
  Flying comments); now one layer a wheel (list.css).
- **Return flash:** Android's WebView drops its drawn page after a while out of sight. `WebEditorDialog` keeps a picture of the
  page as YouTube is left and shows it until the WebView has drawn again (at most 1.5 s). It also lies on the settings
  window behind, which is drawn first and white.
- **Checks:** `tools/regress/checks/25.js`, all four fail on 0.1.43. The flash itself shows only on Android: filmed on the
  emulator after 65 s away and after `send-trim-memory ... BACKGROUND`, before and after.
- **Not seen:** nothing of this on the phone. The Ambient mode speedup is counted in layers and blurs, not timed: headless
  frame times did not differ between old and new.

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
  again in the tap; (4) a quick tap's thumb is no longer cut off when Morphe answers mid-slide (gone with
  the quick tap itself, Dec 24).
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
  The Morphe checkout must be a full clone: with `--filter=blob:none` the dates of the New tags take many minutes.
- **Found, left as Morphe has it (DECISIONS.md, Dec 27; in the app on Morphe 2.7):** the custom theme colours have no row there, so the in-app editor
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
