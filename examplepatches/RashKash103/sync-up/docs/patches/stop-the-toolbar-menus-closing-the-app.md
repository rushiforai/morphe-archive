---
patch: Stop the toolbar menus closing the app
---

Keeps the app open when the sort or overflow button in the toolbar is tapped. On some devices
those buttons closed the app at once.

## What it changes

- **The toolbar's menus open safely.** A menu opened from the toolbar hangs from under it rather
  than rising from the bottom, and the way Sync arranges that left Android's edge-to-edge
  handling asking for something that was not there. That one question is now answered, so the
  menu opens instead of the app closing.
- **Nothing else changes.** Sync already leaves the navigation bar alone for those menus, and every
  other sheet is untouched.

## Limits

- **Only some devices ever crashed.** Whether a device was affected depends on how it hands
  layout information to the menu, so most phones never saw the problem. The sort chip under the
  subreddit title was never affected.
