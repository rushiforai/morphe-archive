---
patch: Pick colors from the screen or a picture
capture:
  color-dialog-pickers:
    open: "sync-settings://32-sync_up_theme_dark_links"
    wait: 5
    then: ["tap: Link color", "sleep 2"]
    crop: [0, 0.5, 1, 1]
pictures:
  - {shot: color-dialog-pickers.webp, caption: "Sync's color dialog, with a picture and an eyedropper beside the code"}
---
Adds ways to take a color in Sync's color picker, which every theme color opens: from a
picture, with an eyedropper, or from a row of presets.

## What it changes

- **From a picture.** A picture button beside the hex value opens Android's photo picker. Choose
  a picture, such as a screenshot of another app, drag the magnifier to the pixel you want, and
  tap *Use*.
- **An eyedropper**, on Android 17 and later, picks any pixel on the screen with Android's own
  eyedropper.
- **Sixteen presets** under the color, each taken with a tap.
- **Written into the picker.** Whichever way it was picked, the color fills the picker, sliders
  and all, ready to keep with *Select*.

## Limits

- **The eyedropper only reaches what is showing while Sync is open.** For a color from another
  app, use a screenshot and the picture button.
