---
patch: Choose pictures with the photo picker
---

Opens Android's photo picker instead of the file browser when you choose a picture for a picture
post, or to upload into a post or a comment.

## What it changes

- **Recent photos and albums**, cloud photos included, with no access to storage asked for.
- **Wherever there is a picker.** It is Android's own from Android 13, reaches back to Android 11
  through a system update, and is offered on older phones by Google Play services. Where there is
  none, the file browser opens as before.
- **Drawn to match.** From Android 15 the picker is drawn in Sync's accent color, and from
  Android 17 its grid is made of tall tiles, which show more of a phone's photos, since most are
  tall.

## Limits

- **A picture post is still PNG or JPEG only**, as Sync limited it, so other kinds are not
  offered there.
- **Android 14 and later already open the picker** when uploading a picture into text, so the
  change shows most on the picture post screen and on older versions.
