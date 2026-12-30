---
patch: Fix searching for a picture
---

Makes the viewer's search-by-picture work again, using Google Lens.

## What it changes

- **Google Lens instead of a dead page.** Sync asked Google's old search-by-image page, which
  Google retired and which now answers every request with an error.
- **The Google app, where it's installed.** The picture is handed to Lens in the Google app,
  the way the share sheet's *Search image* does.
- **The browser otherwise.** Without the Google app, the picture's address opens in Lens on the
  web.

## Limits

- **A GIF, a WebP, or a picture whose address has no file ending** always goes to the browser,
  since the Google app's Lens only takes the picture itself.
