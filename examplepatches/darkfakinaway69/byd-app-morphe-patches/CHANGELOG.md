# Changelog

## 1.1.0

- New patch **Live card: Car info**: battery, fuel, combined range, fuel use, distance, doors, windows and tyre
  pressure on the Live card. Swipe the card sideways to go between music and Car info. It needs the BYD Destroyer
  Services app 1.1.0 or newer, where you allow Maps once. Turn it on in Morphe BYD Settings → Live cards → Cards shown.
- On a BYD Destroyer 05, and only there: tyre pressure on a drawing of the car (Cosmos Black, Arctic White, Harbour Grey
  or Quartz Blue, with or without a sunroof), the fuel in litres with the tank's total (or in percent), a switch for each
  kind of information, and their order. These are in Morphe BYD Settings → Live cards → Car info.
- The card only shows whole sections: scroll to see the ones that don't fit.
- Choose the order of the Live cards: Morphe BYD Settings → Live cards → Cards shown → Order. Swiping now goes round:
  after the last card comes the first.
- Doors, windows and tyre pressure aren't confirmed on a car yet, and the card says so. What the car doesn't report is
  left out.

## 1.0.0

A fresh start under the new name, **Google Maps Automotive for BYD Destroyer**. Versions 1.16.36 and earlier are in
this repository's history and its GitHub releases.

- **Rename Spotify** is removed. If you installed a renamed Spotify (`app.morphe.spotify.music`), patch Spotify again
  without it: the Live card now only looks for Spotify under its own name (`com.spotify.*`).
- **Patch log** is for Google Maps Automotive only (no longer Spotify). Its "Maps log" icon is a generic log icon
  instead of a second Maps icon.
- Shorter README; the details moved to `docs/DETAILS.md`.
