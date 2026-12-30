---
patch: Fix Open in browser
---

Opens Reddit and Imgur links in a browser when *Open in browser*, or any other way out of the app,
is used, instead of opening them in Sync again.

## What it changes

- **Ways out stay out.** *Open in browser* on a text post or a comment, the viewer's open button,
  and the poll and video links Sync sends out of the app all opened in Sync again for anyone who
  lets Sync open Reddit links.
- **The default browser is named.** Where the address would come back to Sync, the request names
  the default browser instead, and a Custom Tab stays a Custom Tab.
- **No default, no Sync.** With several browsers and none set as the default, Android's chooser
  offers each of them, without Sync.
- **Everything else as before.** Any address that would not come back to Sync is sent exactly as
  it was.
