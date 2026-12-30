---
patch: Fix loading more comments
---

Makes "view more" and "load more comments" work again. Reddit stopped answering the request Sync
makes for them, so every one raised an error.

## What it changes

- **The comments are read from the thread instead.** Reddit still serves any comment, and
  everything hanging from it, from the thread itself, so that is where they are fetched from and
  then handed to Sync in the shape it expects.
- **Nothing is drawn twice.** Comments already on the screen are left out of what comes back.
- **Long threads can be read to the end.** Ten comments are fetched at a time, all at once,
  each with its replies. The rest come back as another "load more", so even a thread with
  thousands of comments is read a batch at a time.
- **Author pictures are kept.** The comments are asked for the way Sync asks for them, so those
  behind a "view more" have their author's picture beside the name, like the rest.

## Limits

- **A batch can take a second or two** on a busy thread, since each of its comments is a request
  of its own.
