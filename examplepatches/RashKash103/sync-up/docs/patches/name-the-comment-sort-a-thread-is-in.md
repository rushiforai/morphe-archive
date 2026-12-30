---
patch: Name the comment sort a thread is in
capture:
  comment-sort-toolbar:
    open: "https://www.reddit.com/r/HomeBakingLab/comments/smp005/"
    settings: {comment_sort_preference: "6"}
    crop: [0, 0.035, 1, 0.1]
  comment-sort-sheet:
    open: "https://www.reddit.com/r/HomeBakingLab/comments/smp005/"
    settings: {comment_sort_preference: "6"}
    then: ["input tap 1083 123"]
    crop: [0, 0.05, 1, 0.535]
pictures:
  - {shot: comment-sort-toolbar.webp, caption: "A post suggesting New, read with the sort on Suggested"}
  - {shot: comment-sort-sheet.webp, caption: "The sort sheet, with New chosen and marked as suggested"}
---
With your comment sort on *Suggested*, the toolbar and the sort sheet now name the sort a
thread's comments are really in, and mark the one the post suggests.

## What it changes

- **The toolbar names the real sort.** Sync showed Reddit's raw value, such as `new` or
  `confidence`, and *Top* where nothing was suggested, a sort Reddit never applies by default.
  It now shows the sort the comments are in, capitalized.
- **The sort sheet selects it.** A post suggesting Best had nothing selected at all.
- ***(Suggested)* sits on the sort the post suggests**, rather than on whichever sort was
  selected, so picking Best on a post suggesting New no longer reads *Best (suggested)*.
- **Which sort is asked for is not changed.** Reddit sorts by the post's own suggestion, or the
  subreddit's where the post has none, exactly as before.
