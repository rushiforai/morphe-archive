---
patch: Stack a link post's picture over its title in columns
capture:
  link-card-in-columns:
    open: "https://www.reddit.com/r/TinkerBench/"
    tablet: true
    settings: {ui_mode_new: 4, post_columns_portrait: "2", post_columns_landscape: "2", tablet_dual_pane_landscape: false, tablet_dual_pane_portrait: false}
    wait: 10
    then: ["input swipe 1400 1700 1400 900 800"]
    crop: [0.535, 0.32, 0.99, 0.8]
pictures:
  - {shot: link-card-in-columns.webp, caption: "A link post's card in two columns, with its picture across the top"}
---
In the *Cards* view with more than one column, puts a link post's picture across the top of its
card with the title underneath, instead of squeezing the title beside a small square.

## What it changes

- **Room for the title.** A link post's card puts its picture in a small square on the right
  and gives the title what is left. At two columns that left a word or two to a line. The
  picture now goes across the top and the words have the whole width, as an image post's card
  already does.
- **A sharper picture.** It is fetched at a size to match, rather than a small thumbnail
  stretched across the card.
- **Follows the column.** The navigation rail's tablet mode is covered, and a rotation or a fold
  settles it again.
- **One column is unchanged.**
