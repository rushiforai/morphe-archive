---
patch: Fix running out of memory
---

Lets go of a thread's screen once it is closed. Each one used to stay in memory, so a long
session filled the app's memory and it crashed, wherever it next asked for some.

## What it changes

- **Sync's read-aloud engine no longer holds the thread.** The text-to-speech engine behind the
  read-aloud bar was started with the thread's screen and never shut down, which kept the
  screen alive. It now holds nothing of the screen's and is shut down as the screen closes.
- **This bundle's own records forget a closed screen.** Several of them kept the views they
  were about after the screen was gone. They now let go as the screen closes.
- **Measured, in every style.** Heap dumps taken after opening and closing six threads found
  each one still held before the fix, in Stock, Glass, and Expressive alike, and none after. The
  same holds for subreddit windows, the picture viewer, and the settings.

## Limits

- **A crash after a long session can have other causes.** Where the app is told it is out of
  memory, the crash lands wherever it next asked for memory, so the place it was reported is no
  guide to what filled it.
