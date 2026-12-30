---
patch: Offer reasons when reporting
capture:
  report-reasons:
    open: https://www.reddit.com/r/SampleTrails/
    then: ["sleep 3", "input swipe 624 820 624 820 800", "sleep 2", "tap: Report"]
    crop: [0, 0.46, 1, 1]
    wait: 4
pictures:
  - {shot: report-reasons.webp, caption: "The subreddit's rules, then Reddit's own reasons, then a reason of your own"}
---

Lists the subreddit's rules and Reddit's own reasons when you report a post, instead of asking
you to type one.

## What it changes

- **A list to choose from:** the subreddit's own rules, then Reddit's site-wide reasons, then
  *Something else…* to type your own.
- **Moderators get a real reason.** Sync sent every report as free text. The chosen reason is now
  sent the way Reddit's own report form sends it, so it shows in the moderators' queue as that
  rule.

## Limits

- Reddit's site-wide reasons are sent in Reddit's exact wording, since moderators' tools match
  them, not read them.
