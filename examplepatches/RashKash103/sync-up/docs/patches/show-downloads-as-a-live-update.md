---
patch: Show downloads as a Live Update
---

On Android 16 and later, shows the progress of saving a picture, a video, or an album as a Live
Update: at the top of the notifications, on the lock screen, and as a chip in the status bar.

## What it changes

- **An album counts its pictures.** Its bar is split into one piece a picture, and its chip
  reads *3/7*.
- **A video's bar moves without filling**, since Sync does not know how far along it is.
- **Colored as information on Android 17**, in Android's blue for something neutral under way.
- **A Cancel button.** A Live Update cannot be swiped away, which is how Sync canceled a
  download, so it carries a button instead.
- **It goes away** when the download finishes, fails, or is canceled.

## Limits

- **Android 15 and earlier** show the notification as before.
- **Android can turn Live Updates off per app**, and then the notification is shown as before.
