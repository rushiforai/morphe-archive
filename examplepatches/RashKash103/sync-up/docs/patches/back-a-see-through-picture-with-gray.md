---
patch: Back a see-through picture with gray
capture:
  see-through-gray:
    open: "https://www.reddit.com/r/TinkerBench/comments/smp025/"
    then: ["input tap 624 560", "sleep 3"]
pictures:
  - {shot: see-through-gray.webp, caption: "An engraving in dark ink on a transparent background, on its gray sheet"}
---

Gives a dark drawing on a transparent background a gray sheet to sit on in the viewer, so it no
longer opens as an empty black screen.

## What it changes

- **Dark ink stops vanishing.** A picture whose ink is dark and whose background is transparent
  was drawn onto the viewer's black backdrop, where black over black is black: line drawings
  opened as an empty screen.
- **A sheet the size of the picture.** The gray covers the picture alone, so the rest of the
  screen stays black and the picture reads as a drawing on paper. It pans and zooms with the
  picture.
- **The album overview's gray.** It is the same gray the album overview already draws each
  picture on, so the two agree.

## Limits

- **Only where the picture cannot be seen as it is.** The one thing asked is how bright the ink
  is. A picture with no transparency, which is every photograph, is never looked at; a merely
  soft-edged one is left alone; and ink bright enough to read against black keeps the black
  backdrop.
