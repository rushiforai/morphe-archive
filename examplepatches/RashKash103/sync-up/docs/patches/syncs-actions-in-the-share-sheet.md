---
patch: Sync's actions in the share sheet
capture:
  share-sheet-actions:
    open: "https://www.reddit.com/r/SampleTrails/"
    then: ["input swipe 624 820 624 820 800", "tap: Share", "sleep 3"]
    anywhere: true
    crop: [0, 0.5, 1, 0.73]
pictures:
  - {shot: share-sheet-actions.webp, caption: "Open in browser, Copy title, and Copy as Markdown in Android's share sheet"}
---
On Android 14 and later, sharing from Sync puts three actions of its own at the top of Android's
share sheet.

## What it changes

- **Open in browser.**
- **Copy title.**
- **Copy as Markdown**, which copies `[the title](the link)`.
- **Only where they apply.** A comment has no title, so it gets only *Open in browser*.
- **Android's own *Copy*** for the link is still there.

## Limits

- **Android 14 and later.** Earlier versions show the share sheet as before.
