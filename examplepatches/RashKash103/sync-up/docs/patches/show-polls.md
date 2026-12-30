---
patch: Show polls
capture:
  poll-thread:
    open: "https://www.reddit.com/r/HomeBakingLab/comments/smp014/"
    crop: [0, 0.04, 1, 0.52]
pictures:
  - {shot: poll-thread.webp, caption: A poll in a thread, with its options' shares}
---

Draws a poll's options, their shares, and when voting closes under the post, with a link out to
vote. Sync otherwise shows a poll as an empty post.

## What it changes

- **A bar for each option** across the width of the post, showing its share, with its percentage
  and count against the right-hand end.
- **A heading** saying how many have voted, with when voting closes, or that it has, against the
  right.
- **Your own answer stands out**: set in bold, its bar filled harder, ringed, and ticked.
- **It follows the theme** and reaches the full width of the column on a phone, a tablet, or an
  unfolded foldable, since the bars are drawn rather than written.
- **Results kept back look the same**, with the bars empty and no figures, and the heading still
  giving how many have answered.
- **In a feed**, the row says how many have voted and when it closes, with the choices run
  together beneath it (*rice · bread · chicken · other*), each with its share once the results
  are out.
- **A link to vote.** Reddit's own *View Poll* link is kept under the post, and a poll that
  arrives without one is given one. It opens the real poll in a browser.

## Limits

- **Voting happens on Reddit.** Reddit's public API has no way to cast a poll vote, so the link
  out is the only way to vote.
- **Counts are not always there.** Reddit keeps a running poll's results back until you have
  voted or it has closed, and the block says so rather than guessing.
