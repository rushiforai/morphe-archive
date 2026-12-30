---
patch: Report a Sync problem
settings:
  - key: sync_up_report_problem
    where: Settings
  - screen: Record a problem
    where: Settings > Record a problem
  - key: sync_up_report_in_menus
    where: Settings > Everything else
notes:
  sync_up_report_in_menus: >-
    Offers *Report a Sync problem* in a post's, a comment's, and a subreddit's menus. Turned off,
    the row in *Settings* stays, so there is always a way back.
capture:
  report-problem-sheet:
    open: "https://www.reddit.com/r/SampleTrails/"
    then: ["input swipe 624 820 624 820 800", "tap: Report a Sync problem"]
    crop: [0, 0.4, 1, 0.985]
pictures:
  - {shot: post-menu.webp, caption: "The row at the foot of a post's menu"}
  - {shot: report-problem-sheet.webp, caption: "What it offers, opened from a picture post"}
---
Report something wrong with Sync, or with the patches, from the place it went wrong, as a GitHub
issue with the details already filled in. A recording of what the app was doing can go with it.

## What it changes

### Reporting

- **From where it went wrong.** A post's menu, a comment's menu, a subreddit's menu, and a row at
  the bottom of *Settings* each offer the handful of things that commonly go wrong there, or a
  box to describe anything else.
- **A prepared GitHub issue.** The answer opens an issue with the build, the device, and a link
  to what you were looking at already filled in. Posting it needs a GitHub account, and the app
  says so before sending you there.
- **Nothing about your account is included**: not its name, not the client ID, and not a PIN or
  the salt beside it.
- **An action of its own.** It can be put on the floating button or the bottom bar.

### Recording a problem

- ***Record a problem***, in *Settings* and at the end of every list, records what Sync and these
  patches log while you make the problem happen, and the screen as well if you ask. See
  [the recording guide](docs/help/record-a-problem.md).
- **Sync's own logging is switched back on** while it records. Its build had switched it off.
- **Private things are taken out.** Account names, keys, passwords, certificates, and the
  addresses of servers you run are removed before you see the files. Tags, filters, and drafts
  in the settings copy are only counted.
- **Hidden on the screen too.** While the screen is recorded, account names, keys, and servers
  are hidden wherever Sync draws them.
- **A floating button**, needing no permission, sits on Sync's screens while it runs. *Done*
  marks the moment, records ten seconds more, and stops; tapping it again stops at once.
- **The last minute or so of video is kept**, however long the recording runs, and the button
  says so once older video is being let go of.
- **Nothing leaves the phone until you choose.** Share it, save it to *Downloads/Sync Up*, look
  at it, or open a report with its last errors filled in. A recording cut short by a crash is
  offered the next time Sync opens.
- **Glitches too quick to see.** It can open Developer options at *Animator duration scale* and
  *Show taps*.

<!-- settings -->

## Limits

- **What you type is shown as you type it**, in the field and in your keyboard's suggestions, so
  avoid typing anything private while recording.
- **The whole screen is recorded**, so close anything private before you start.
- **Video needs Android 8** to keep only the last minute; older versions stop at 10 MB.
