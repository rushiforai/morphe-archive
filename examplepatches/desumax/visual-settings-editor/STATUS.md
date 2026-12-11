# Status

Current work per thread, verified results and blockers. Replace a thread's entry when it moves on.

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
