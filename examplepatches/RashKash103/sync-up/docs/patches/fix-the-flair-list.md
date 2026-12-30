---
patch: Fix the flair list
capture:
  flair-list:
    open: "https://www.reddit.com/r/PixelGardens/"
    then: ["tap: Flairs"]
    wait: 8
pictures:
  - {shot: flair-list.webp, caption: "A subreddit's flairs, emoji drawn as pictures and words as written"}
---
Draws the list that the *Flairs* chip above a feed opens as the subreddit wrote it, emoji and all,
and fills it in where Reddit refuses to give it.

## What it changes

- **Emoji are drawn as pictures.** Reddit writes a flair made of emoji and words as codes, such
  as `:cat3: CATS :cat1:`, and Sync drew the codes. Each emoji is now its picture, whether the
  list is a sheet or a dropdown.
- **Words read as written.** Sync showed the flairs still escaped, as `Family &amp; Friends`.
- **A list where Reddit refuses one.** Wherever readers cannot pick their own post flair, Reddit
  refuses the list. The flairs are then gathered from the subreddit's hot and new posts instead.
- **A plain answer where there are none.** Where those posts carry no flairs either, the list
  says so instead of saying that loading failed.
- **Tapping a flair** still searches the subreddit by it, as before.

## Limits

- **A gathered list is only what recent posts carry.** A flair nobody has used on a hot or new
  post lately is missing from it.
- **Sync keeps the list for an hour.** A subreddit opened within the hour shows what was kept.
