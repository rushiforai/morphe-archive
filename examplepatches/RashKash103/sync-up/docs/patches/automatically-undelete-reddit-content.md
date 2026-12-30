---
patch: Automatically undelete Reddit content
capture:
  undeleted-comment:
    open: "https://www.reddit.com/r/SampleTrails/comments/smp006/"
    crop: [0, 0.51, 1, 0.68]
pictures:
  - {shot: undeleted-comment.webp, caption: "A comment a moderator removed, put back from the archive and marked as removed"}
---
Restores the text of removed posts and comments from Project Arctic Shift as a thread opens,
with a note under the author saying why it was taken down. Nothing has to be tapped.

## What it changes

- **Removed text is put back.** Every removed post and comment in a thread is restored where
  the archive holds it, along with the name of an author whose account has since been deleted.
- **A note says what happened.** A colored note on the line under the author uses Reddit's own
  wording for the removal, such as removed by a moderator.
- **The comments never wait long.** If the archive hasn't answered within a moment, the comments
  are shown as Reddit sent them, and each restored comment replaces the removed one where it
  sits once the answer arrives. Comments loaded further down never wait for it at all.
- **A busy archive costs one wait, not one per thread.** When it fails twice in a row, it is
  left alone for a few minutes.
- **Stands in for Sync Ultra's *Restore comment*.** That button asked a service that now refuses
  it, so it stays hidden.

## Limits

- **Only text, and only where the archive holds it.** Media in a removed post stays gone, and
  content removed before the archive saw it cannot be restored.
- **No switch in the app.** It is on for every thread; leave the patch out to turn it off.
- **Restored text is plain.** Links in it are not made tappable the way this bundle's other
  patches make them in ordinary comments.
