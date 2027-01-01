# What the patches change

For people who want to know what runs in their app, and for contributors.

## Personal queue

YouTube Music has one list for the queue, and another one for the suggestions of autoplay. The patch does not replace
them. It remembers which entries of the list are yours, and moves them back after the playing song when needed.

| When | What the patch does |
|---|---|
| You add, remove or drag a song | Notes which entries are yours. |
| The queue or the playing song changes | Puts your songs back after the playing one, with the moves the app has for dragging. |
| The app replaces its queue | Inserts your songs in the new one. |
| You add songs | Asks the server for them without telling which queue they are for. Otherwise, turning on shuffle would mix them with the playlist. |
| Your songs change | Saves their ids, and asks the app to save its queue now. The app often waits for the next song, and forgets the last changes if it is closed before. |
| The app opens | Uses the queue saved on this device instead of the one of the server, but only if it has songs of yours. Songs that are missing from it are added again. |
| Music plays again after a long silence | Clears your songs if you chose other music, and keeps them if you go on with the same. |
| Another device plays the music | Leaves the order of the queue alone. The songs that play there leave your queue. |

The titles are drawn between the rows. They are not entries of the list, so the app does not know about them.

The logic is in `PersonalQueue` and `QueueOrder`, which do not depend on the app and are tested alone. `QueueKeeper` links
them to the app.

## Swipe to queue

The app has several kinds of rows, and none of them tells which song it shows. When a swipe starts, the patch asks the app
what a tap on the row would do, and stops the answer before it runs. If it would play a song, the swipe adds that song with
the same command as the *Add to queue* button. If not, the swipe is left to the app.

Only the rows that the app uses for music are asked, inside lists, and never the ones of the queue or the settings.

## Playlist search button

The app draws the top of a playlist from data of its server, which has a list of buttons. The patch changes this list before
it is drawn: the search button takes the place of *Share* or of the comments, or is added if there is room. The button that
was there replaces *Find in playlist* in the menu, when the menu opens.

Only playlists are changed, since the app cannot search in an album. If the data is not as expected, the page stays the same.

## Keep keyboard in playlist search

The app closes the keyboard as soon as the results are touched, which is also how a back gesture starts. The patch makes it
wait: a tap or a scroll of 48 dp closes the keyboard, a back gesture or a swipe to the side does not.

## Data

- **Saved on the device:** the ids of the songs in your queue, when music last played, and your settings.
- **Sent:** the same request as the *Add to queue* button of the app, with less information. The app also sends it for songs
  that have to be added again when it opens.
- **Logged:** errors, and nothing about songs. Counts and positions are logged only if you ask for it with
  `adb shell setprop log.tag.TrueQueue DEBUG`.

## Risks

- An update of YouTube Music can break the patches. Each version has to be tried, so only the tested ones are declared.
- If something fails, the error is logged and YouTube Music keeps its own behavior.
