---
patch: Load full-size ImgBB pictures
---

Opens pictures hosted on ImgBB at full size, where the viewer used to show a blurry thumbnail.

## What it changes

- **The full picture loads.** ImgBB answers a picture's own address with a 176 pixel thumbnail
  unless the request says it came from ImgBB's site, so a post linking straight to a picture
  there opened blurry while Reddit's preview of it in the feed was sharp. Requests for ImgBB's
  pictures now say they came from its site.

## Limits

- **A picture already seen blurry stays blurry** until the app's image cache is cleared, since
  the app keeps a picture as it was loaded.
