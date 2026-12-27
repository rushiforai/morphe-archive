# Decisions

Standing decisions by the maintainer, newest first, with the reason. Replace an entry when it is overturned.

| Date | Decision | Why |
| --- | --- | --- |
| Dec 26 | A tab whose first setting unlocks nearly all the others (`MAIN_SWITCH`) starts with that switch, without a card, above its notes; the others are normal cards, greyed with their controls until it is on. | Max picked design 1 of three; greyed or left out was to be decided by speed, and greyed won (L-32). |
| Dec 25 | Morphe's own Liquid glass pop-up is not opened from the redesign: its nine settings are cards of the editor, shown in the editor's live preview. No stories for the new 2.8 settings until Max has reviewed them on the PC. | Max: "we should bypass the official one and use our [live] previews, while adapting to the changes the official patches made." |
| Dec 25 | Original / Morphe changes only the live preview. Cards, dialogs, locks, Reset and the page's colour read `state[k]` (the saved value); only the scenes read `V(k)`. | Max: "Must only be inside the live preview." |
| Dec 22 | Versions are plain increments released from `main` (0.1.42, 0.1.43), never `-dev.N`; the Release workflow is not run on `dev`. | Max: "The dev tag was a mistake by codex, I wanted numbering to continue as you were doing between releases." |
| Dec 22 | No style rule for "every element" (`*`) under a class of `<html>` that the navigation sets; use a mark on the part concerned (`#picker[data-still]`, `.app[data-lite]`). A regression check reads the style sheets for it. | The browser styles the whole page again each time such a class comes or goes: 1766 elements, twice at the end of every Back. |
| Dec 19 | A row Morphe removed stays in the catalogue, marked `removedIn`, as the catalogue before had it (`extract_catalogue.py`). Delete it by hand, with its story, once no supported Morphe has it. | One build runs on every Morphe version. 2.7.0-dev.6 dropped 13 rows the stable 2.6.0 still has (hold gesture actions, Fix status bar, the custom theme colours), and their places, stories and checks went with them. In the app a row the installed Morphe lacks is never shown. |
| Dec 19 | The watcher's pull request lists what the new catalogue lost (`tools/catalogue_losses.py`) and is titled "Needs a look" when a loss looks like a misread: a row gone while its setting is still declared, a pick list or all choices of a list gone, a type lost, or more than 10 rows gone. It is never held back. | 2.7.0-dev.6 lost four pick lists, four rows and the header logo's choices to misreads, unsaid, and the checks failed only after the merge was tried. |
| Dec 19 | Settings Morphe merged into one (several old keys renamed to the same new key) stay as removed rows; the new row stays where Morphe puts it (2.7's Translation screen shows in the Comments tab). A choice a list no longer offers stays too, marked `removedIn`. | The app can bridge a one-to-one rename, not a merge: on the stable Morphe the old rows would lose their stories and places, and a choice the catalogue does not know says "Preview unsupported yet". |
| Dec 19 | The check "every New setting has a preview" has a waiting list: the 46 new settings of Morphe 2.7.0-dev.6 came in without stories. Any other New setting without one still fails, and so does a listed one once drawn. | The catalogue is worth having before the drawings (titles, places, the lock reasons); the settings are tagged New and say "Preview unsupported yet". Max can ask for the list to go. |
| Dec 19 | A Morphe dialog of switches (`switchesDialogPreference`) is read as a sub-screen, and listed only when a row is placed under it. | Rows keep the place they were reviewed in; a dialog wrapped around rows shown elsewhere would open on nothing. |
| Dec 19 | The app tells the page which settings hold a locked setting (`blockedBy` in the opening state and with every availability answer). The catalogue's own rule is still named first. | A setting newer than the catalogue came with a yes or no only, so its lock said "Not available with the current settings" and led nowhere. Morphe's `getParentSettings()` is empty for rules built with `parentsAll(Availability...)`, so the rule's own fields are read, with `getParentSettings()` as the fallback. |
| Dec 19 | The exact value a blocking setting needs is sent only for Setting's own single-switch rules (`parent`, `parentNot`); any other rule names the setting without a value. | A rule class of a patch can want anything of its setting; a guessed value would send the user the wrong way. |
| Dec 19 | The release watcher starts Editor checks on its catalogue branch (`actions: write`). | Its pull requests start no checks by themselves, so a new setting with a lock the editor cannot explain went unseen until a phone showed it. |
| Dec 15 | Stories follow the settings through the kit's builders (`part7`, `barNow`), read when a story plays; a part the story acts on is lent (dimmed), never removed; the story's own setting never hides its part. The engine's `follow.js` is the gate. | The maintainer asked for this to be "part of an engine or something that dynamically does this and flags issues", not sprinkled per story. Reading at play time agrees with the Dec 12 refusal to redraw a comparison when another setting changes. |
| Dec 12 | Refused from Codex's animation plan: records equal byte for byte, a full identity schema for every record, named timing policies and trace hooks, a shared vocabulary of parts with generated draft stories. | Two full recordings already give the same decisions; the existing hashes catch a changed story, kit or recorder; every timing case it names plays right; a draft drawn without reading the Morphe code breaks our own rule. |
| Dec 12 | Refused: redrawing a comparison when another setting it reads changes. | Changing another setting selects that setting, so its own comparison takes the place of this one; there is nothing on screen to refresh. |
| Dec 12 | Refused: a "draws nothing" finding for New settings in `codecheck.js`. | Left out on purpose; New settings have a coverage rule of their own. |
| Dec 12 | Engine decisions are written to a candidate file and reach the editor per named story (`plan.js --promote`). | A full run had changed the framing of approved stories. |
| Dec 12 | One preview draw per tap (`commit(sel)`, `drawnSel`), reversing the refusal of #30. | The maintainer asked for it after the measurements. The first draw already uses the setting selected next, so the second is not needed; a ghost, the open button tray, a fold or a sought setting still draw twice, because they start from the picture before. |
| Dec 12 | Only tabs of 60 cards or more (`TAB_LONG`; today Feed), and only in the App view, draw their first page first. | Shorter tabs gained nothing; a finger, or a trip to a card, draws the whole tab at once. |
| Dec 12 | Refused: skipping repeated backdrop colour calls, and reusing pair measurements between slider steps. | No device trace shows a cost; both can leave an old colour or size up. |
| Dec 12 | The App view in the browser keeps its own saved settings (`LS_STATE`), falling back to the web page's the first time. | Opening it erased what was changed on the web page. |
| Dec 11 | A colour code shown in a pill (comparison labels, review films) is drawn on that colour, its words black or white (`kit.js labLook`; the engine's `livefilm` uses the same rule). | The pill should show the colour the code stands for. |
| Dec 11 | Discord Details and State templates become option pickers (Video title, Channel name, Title · Channel, Custom), with Custom keeping a free text box. Morphe placeholders: `{video.name}`, `{channel.name}` (YouTube); `{song.name}`, `{artist.name}`, `{album.name}` (YouTube Music). Built: `version.js TEMPLATE_CUSTOM` / `templatePicks`; the default leads on the left; a blank text counts as the default; a custom text is labelled "Custom" in comparisons. | Placeholder syntax is hard to type by hand. |
| Dec 11 | Settings that only change parts of Morphe's own settings screen that the redesign replaces are left out of the redesign entirely (`core.js REDESIGN_OMITS`; first: Show search bar in settings). | The redesign has no such part, so the card would change nothing. |
| Dec 11 | After unlocking a parent, the setting the user went to is the only selected card, centred (`select.js afterChange`). The "Take me there" way back stays guided. | Unlocking brought many cards into view and the sought one was lost. |
| Dec 11 | Stories too long for two runs at the 1.45 pace still loop twice per round when two fit (`loopRuns`). | A 3.8 s story played once and then stood still. |
| Dec 11 | Settings lists have no "More settings · No live preview" split: a card without a preview sits after its most related card (`list-render.js mergeRest`). | The maintainer: settings are grouped by logic and related behaviour, not by whether they have a preview. |
| Dec 11 | About and info notes sit above what they explain, right under the section caption, in every design (`notesFirst`). Under the card was rejected. | The explanation is read before the settings. |
| Dec 11 | Section names (area boxes, captions, group titles) are raised, highlighted bands that fold with an arrow on the right; the indent and tree line are kept only for real sub-settings. This replaces the Dec 2 area tree line. | A section start was small text, with its rows shifted right like sub-settings. |
| Dec 11 | Area boxes hold every card they list; a locked group shows one notice; the Needs line sits under the title; the lock button always says "Take me". | UX review of every tab (maintainer verdicts). |
| Dec 10 | Relock plays the unlock animation in reverse. | Consistency with unlocking. |
| Dec 10 | Every patch release has a "New" tab (own tab under Miscellaneous) for settings the editor doesn't support yet; in releases they leave after one week, in the preview only once reviewed. | Shows what's new without hiding it from the usual place. |
| Dec 10 | Settings that unlock others group them as sub-settings; clean short titles keep enough context; comparison stories slow both phones; story films hold the opening state. | Review feedback on the New tab stories. |
| Dec 10 | AI search type: list picker, no animation. Customize captions opens in the editor's own design. Custom imported caption fonts are not offered. | Maintainer's choice; Morphe's "+" import is not drawable. |
| Dec 10 | A setting unlocked by any of several different settings is a sub-setting of the last of them; a title that only names a place shows Morphe's category heading over it. | Review feedback. |
| Dec 10 | Nothing opens in the foreground on the maintainer's PC; measurements run headless. | The maintainer's screen must stay free. |
| Dec 9 | Five display types: Live UI icon, UI icon, Special animation, No visible effect, List picker. | Shared vocabulary for reports and review pages. |
| Dec 9 | The clean design drops a word repeated across a sub-setting group. | Shorter, clearer titles. |
| Dec 9 | No cuts inside a story: a changed screen slides or fades in (`pageTurn7`). | Cuts looked broken. |
| Dec 9 | Two-column toggles: longer half of names in column 1, shorter in column 2. A repeated word across a group is dropped (clean design only). Names "Nth action from the left" were rejected (Morphe titles stay). | Readability. |
| Dec 9 | Rejected: preloading the catalogue early (#14), cascade layers (#17), SB/companion keys to the catalogue (#16). | Font race; 142 `!important` must stay; maintainer excluded it. |
| Dec 8 | Review pages and stories use the clean design's titles and On/Off meaning; the Morphe design adapts automatically. | Two wordings side by side confused reviews. |
| Dec 8 | Every Shorts story draws the full Shorts screen; story openings hold the first state (`OPEN_LEAD_MS`, film `OPEN_HOLD_MS` 1000). | Films started too late. |
| Dec 7 | Phone rounds scale to the issue: small or perf fixes get about 3 runs in one design; big multi-cause glitches get full rounds. Phone scripts run as one script, not one model turn per tap. | Phone control was too slow. |
| Dec 6 | Only cards that add or remove a button on a screen the tab's preview draws are in `SHOWS_RESULT` (turning On stops the story and shows the button). | Left out where the screen is not drawn. |
| Dec 5 | A locked card shows no value as chosen in any design. | A lock means the value does not apply. |
| Dec 4 | Only two list designs (clean and "Morphe"); the press-and-hold design was removed. | Less to maintain. |
| Dec 4 | Locks on YouTube's own settings show a "Take me" button (`MorpheApp.ytSettings()` in the app). | The "It's off" button was "not standard". |
| Dec 3 | Read each setting's Morphe patch and extension code before drawing its animation; the engine checks stories against code facts. | Titles and descriptions mislead. |
| Dec 3 | Every toast Morphe's own rows show natively must also show in the redesign (`CHANGE_CHECKS`). | Parity. |
| Dec 3 | Test releases come from main, not dev (dev is a prerelease branch with hidden `-dev.N` versions). Subjects without `feat:`/`fix:` are hidden by semantic-release. | Release flow. |
| Dec 3 | Never make preview phones smaller; use the strip under the phones to enlarge them; two-word pills never wrap; pills are black with an outline; pill text as large as the video title where room allows; a pill never changes its line count during a story. | Review rounds 7.5 to 10. |
| Dec 2 | The "New" tag is permanent product code: unreviewed Morphe settings are pinned at the top of their page under "New settings". The dev-only New tab lists them again. | Show what is new. |
| Dec 2 | Device-dependent choices (refresh rate) come from the device and Morphe, never hand-picked. | Rejected: fixed list 60/90/120/144. |
| Dec 2 | Top bar shows when a swipe hits the list top or the list fits; scroll up alone does not show it. | Maintainer's request. |
| Dec 2 | Warnings on choices (App icon) show only when the user leaves the card; text boxes open the keyboard at once. | Less noise. |
| Dec 2 | Hidden parts go at once in every story (`MARK_T` mark 0, gone 40). Do not reintroduce an outline delay. | Match the main preview. |
| Dec 2 | The way back after "Take me" is not interruptible (`guideLock`). | The user must be directed back. |
| Dec 2 | Liquid glass replaced the old goo glide and motion lens for Glass choice controls (HushFeed credited in docs/GLASS.md). | Maintainer approved the demo. Always make a slow GIF alongside a demo GIF. |
| Dec 2 | Card growth keeps constant corners; a chosen technique is kept (smoothness first, rest loads after growth). | Maintainer's choice among options. |
| Dec 2 | A scheduled GitHub Action watches Morphe releases and opens a catalogue PR (4198ee0); it never contacts the Morphe developers. | Catalogue updates without manual checks. |
| Dec 1 | One repo (this one) holds all public code and builds test and normal releases; the maintainer's preview build stays private. | One source of truth. |
| Dec 1 | All designs follow YouTube's light/dark theme and accent. | Matches the app. |
| Dec 1 | All three designs follow YouTube light/dark and accent (replaces the Nov 28 rule that the Morphe design always uses Manager's colours). | The maintainer's YouTube was light but the editor stayed dark. |
| Dec 1 | The live preview shows its version tag top right; preview-only code lives in the private preview build, not this repo. | The maintainer's own private way of previewing. |
| Dec 1 | Every Reset/Default button does nothing and opens no popup while its targets are already default (`resetGuard`). | Permanent rule. |
| Dec 1 | Info rows (NonInteractivePreference without a type) are plain notes between cards. | Not settings. |
| Dec 1 | Long test runs go to the maintainer's PC, not the 4-core cloud container. | Faster. |
| Nov 30 | Phone screen-recording tests (90 Hz recording, frame analysis) are the standard method for UI/animation bugs; rounds about 15 minutes, 5 to 10 runs per item; the testing session only tests, code is written elsewhere; a regression check is added for everything fixed. | Headless checks passed while the phone showed the bugs. |
| Nov 30 | Rejected: regrouping Shorts, Comments, Playback, Miscellaneous and Navigation. Only Feed > Home stays grouped. | The maintainer reviewed before/after renders and kept the original layout. |
| Nov 30 | ES modules done phase by phase with an agreed effort per phase; tolerance, not byte-identical pictures; Phase 5 lazy loading skipped (saves about 20 ms of 420). | Not worth the complexity. |
| Nov 28 | Upstream PRs must not mention the editor project; the maintainer submits them. | Privacy of the project. |
| Nov 28 | Never ship by Taildrop; test releases go to GitHub only and Manager downloads them. Versions are `0.1.N`, tag `vN`, no "-" in the version (Manager hides those). | Manager drops "-" versions from a stable source changelog. |
| Nov 25 | No white or blue sentences in new or redrawn stories. | The phones and their labels tell the story. |
| Nov 25 | Never change what wasn't asked for; fix a reported problem for the whole class through shared code. | Avoids regressions and repeat reports. |
| Nov 25 | Number settings use a vertical value wheel with an edit pill. | Round v158 to v159. |
| Nov 25 | Related settings sit in area boxes (`AREAS`) per tab instead of word families. | Round v157. |
| Nov 24 | Every reported bug gets a regression check; tests otherwise only on request or for "fix everywhere" requests. | Keeps fixed bugs fixed without slowing rounds. |
| Nov 24 | No delays anywhere: an animation starts the moment its button is pressed (`LEAD_MS` 60). | Permanent rule. |
| Nov 24 | The web view must get the same menu behaviour as the app. | Shared code. |
| Nov 24 | Reports name each affected card title in bold (and, from Dec 1, one line per listed item). | The maintainer reviews by hand. |
| Nov 24 | Skip tests unless asked; "fix it everywhere" requests are tested; Fable-class sessions delegate bulk work to lower workers. | Controls build and review time. |
| Nov 24 | iOS-like motion for all designs: spring, rubber band, finger-following back swipe, text cross-fade, haptics; shrinking large title not wanted. | Maintainer chose items 1, 2, 3, 4, 6, 7. |
| Nov 24 | Release workflow `release.yml` fails on the fork (no signing key); not adding a key. | It would rewrite the editor's CHANGELOG. |
| Nov 23 | Glide D1 "Smooth pour" is the default for every thumb; Glass design 1 "Liquid Glass" chosen; locked controls open with "Doors". | Maintainer's picks. |
| Nov 23 | Every two-state toggle must use the shared glide; no own CSS slide. | Consistency. |
| Nov 23 | Rejected: lab art backdrop, frost, 3D or bevel in Glass. | Not what the maintainer picked. |
| Nov 20 | White lines are never blanket-removed; the explicit list `FOOT_OFF` decides. | Earlier blanket removal went wrong. |
| Nov 19 | Build and release only on request; releases go through the release thread. | Releases are deliberate. |
| Nov 19 | Double-tap is banned everywhere (code and tutorial). | Reported rule R26. |
| Nov 19 | Pair animation (turnInPair / pairGlide) is fixed; do not redesign. | Approved. |
| Nov 19 | Four coverage kinds: animated, shown, approved (no preview but approved), no preview. Do not add previews for approved ones. | Avoids pointless previews. |
| Nov 18 | The in-app editor is a separate one-patch bundle on top of the official patches, reading settings live. | Never breaks on upstream changes. |
| Nov 18 | The editor reads titles, entries and availability live from the app; the catalogue is only animation hints; never fall back to snapshot data. | Never breaks on upstream changes. |
