---
patch: Fix deleting a download
---

Makes the **Delete** button on a finished download's notification delete the saved file.

## What it changes

- **The file really goes.** Sync said *Deleted!* and left the file where it was, because it
  asked to delete it in a way that could not work and never checked the answer. The file is now
  deleted from the folder it was saved to.
- **A failure is reported.** Where the file cannot be deleted, *Could not delete the file* is shown and the
  notification stays.
