---
patch: Predictive back gesture
settings:
  - key: sync_up_predictive_back_style
    where: Settings > General
  - key: sync_up_predictive_back_screens
    where: Settings > General
  - key: sync_up_predictive_back_inside
    where: Settings > General
  - key: sync_up_predictive_back_sheets
    where: Settings > General
  - key: sync_up_predictive_back_menus
    where: Settings > General
  - key: sync_up_predictive_back_dialogs
    where: Settings > General
  - key: sync_up_predictive_back_viewer
    where: Settings > General
notes:
  sync_up_predictive_back_style: >-
    Works whether or not Sync's own *Swipe to dismiss* is on. *Off* on any of these rows closes
    that kind of thing as it always did, with nothing drawn as you swipe.
  sync_up_predictive_back_inside: >-
    Going back to the Posts tab, or to your home feed after opening a subreddit in its place.
    What was there before grows in once it has loaded.
capture:
  predictive-back:
    # Two gestures let go of part way, which put the post back, then one carried through.
    open: "https://www.reddit.com/r/SampleTrails/"
    then: ["tap: Sunrise from the ridge after a cold night up top", "sleep 3"]
    record:
      slowdown: 2
      between: 0.08
      seconds: 2
      steps: ["input motionevent DOWN 3 1000", "input motionevent MOVE 60 1001", "input motionevent MOVE 140 1003", "input motionevent MOVE 230 1005", "input motionevent MOVE 320 1008", "input motionevent MOVE 400 1010", "input motionevent MOVE 470 1011", "input motionevent MOVE 520 1013", "input motionevent MOVE 380 1009", "input motionevent MOVE 280 1007", "input motionevent MOVE 180 1004", "input motionevent MOVE 90 1002", "input motionevent MOVE 20 1000", "input motionevent MOVE 4 1000", "input motionevent UP 4 1000", "sleep 1", "input motionevent DOWN 3 1000", "input motionevent MOVE 60 1001", "input motionevent MOVE 140 1003", "input motionevent MOVE 230 1005", "input motionevent MOVE 320 1008", "input motionevent MOVE 400 1010", "input motionevent MOVE 470 1011", "input motionevent MOVE 520 1013", "input motionevent MOVE 380 1009", "input motionevent MOVE 280 1007", "input motionevent MOVE 180 1004", "input motionevent MOVE 90 1002", "input motionevent MOVE 20 1000", "input motionevent MOVE 4 1000", "input motionevent UP 4 1000", "sleep 1", "input motionevent DOWN 3 1000", "input motionevent MOVE 60 1001", "input motionevent MOVE 140 1003", "input motionevent MOVE 230 1005", "input motionevent MOVE 320 1008", "input motionevent MOVE 400 1010", "input motionevent MOVE 470 1011", "input motionevent MOVE 520 1013", "input motionevent MOVE 620 1018", "input motionevent MOVE 760 1018", "input motionevent UP 760 1018"]
pictures:
  - {shot: predictive-back.mp4, caption: "Swiping back part way and letting go twice, then going back all the way"}
compare:
  sync_up_predictive_back_style:
    open: "https://www.reddit.com/r/SampleTrails/"
    between: 0.3
    # Long enough after the post opens for its window to be made see-through, or Android
    # draws its own slide for Off rather than nothing but its arrow.
    then: ["tap: Sunrise from the ridge after a cold night up top", "sleep 6", "input motionevent DOWN 3 1000", "input motionevent MOVE 100 1000", "input motionevent MOVE 250 1005", "input motionevent MOVE 400 1010", "input motionevent MOVE 480 1010"]
    after: ["input motionevent UP 480 1010"]
---
On Android 14 and later, everything that back closes shows what is beneath as you swipe:
screens slide or shrink away, sheets sink, and menus and dialogs shrink.

## What it changes

- **Screens.** A post, a subreddit or profile, the inbox, settings, and every other screen.
  *Slide* keeps the screen at full size and slides it to the right over the screen beneath,
  which moves into place; *Shrink* draws it at four fifths of its size. What is beneath is dimmed
  as Sync dims it when you swipe a post away.
- **Letting go carries it off; changing your mind puts it back.**
- **The picture and video viewer** shrinks the picture in place. Letting go draws it back into
  its place in the feed where it came from one, and otherwise shrinks and fades it out.
- **Sheets** slide down with your finger and off the bottom; one dropped from the top slides up.
- **Dropdown and popup menus** shrink toward the button they came from and fade.
- **Dialogs** shrink toward their middle and fade, and what is behind them lightens.
- **Inside the main screen**, the content shrinks a little and fades as you swipe.

### What back still does

- **Anything that does something of its own on back keeps doing it.** The main feed goes to the
  Posts tab, to your home feed, or opens the drawer as Sync's settings say, and asks again where
  *Exit confirmation* is on.
- A subreddit in a window of its own **closes its side panel or drawer first**, a web page steps
  back through its history, the comment editor **asks about a draft**, and the Explore sheet
  clears its search first.
- **Leaving the app** plays Android's own animation back to the home screen.
- **Never drawn moving**: a dialog that cannot be dismissed, and anything covering the whole
  screen, such as the PIN lock.

<!-- settings -->

## Limits

- **Android 14 and later.** On Android 13, back does all the same things with nothing drawn.
