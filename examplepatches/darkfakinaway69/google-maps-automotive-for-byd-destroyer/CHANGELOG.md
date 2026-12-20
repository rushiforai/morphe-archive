# Changelog

## 1.3.0

### Added

- **Live card: Now playing:** with several copies of YouTube Music or Spotify installed, choose the one the card uses in BYD Settings → Live cards → the card → **App**. Each copy is listed with its version and package name; **Automatic** (the default) uses a renamed (patched) copy before the original, the newest first.

### Removed

- **YouTube Music and Spotify patches:** Live card: Now playing support and Assistant autoplay moved to [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer) (Spotify 1.1.0, YouTube Music 1.2.0; until 1.2.9 they were here), with the rest of Spotify's patches. Patch the music apps from that source; this one now patches only Google Maps Automotive.

### Changed

- **Live card: Now playing:** YouTube Music and Spotify are found the same way as BYD Destroyer Assistant finds Spotify: by their known names (`com.spotify.musia`, `app.morphe.spotify.music` and the others), any `com.spotify.*`, `app.morphe.spotify.*` or `*.spotify.music` name, any name with `youtube.music`, or by their player under any name.

## 1.2.9

### Fixed

- **Live card: Now playing** also finds a Spotify named `app.morphe.spotify.…` (such as `app.morphe.spotify.music`), like the BYD Destroyer Assistant, besides `com.spotify.…`. Patch Maps again.

## 1.2.8

### New

- **Live card: Car info:** the **gear** (P R N D) in a tile beside Combined range, like Battery and Fuel. Needs BYD Destroyer Services 1.4.10.
- **Instant updates:** the gear, turn signals and hazards, lights, and doors and windows change on the card the moment they change in the car, instead of up to 2 seconds later. Needs BYD Destroyer Services 1.4.10.
- **BYD battery planner** (from the 1.2.8 test versions): Maps' own electric-car planner, fed with the car's battery and battery size from BYD Destroyer Services (Dynamic 8.3 kWh, Premium 18.3 kWh, or your own). BYD Settings → Battery chooses **Off** (stock Maps, at first), **EV** (Maps' planner as it is) or **Hybrid** (battery on arrival stops at the level the car keeps instead of going far below 0%; Maps adds charging stops only if you choose). In Hybrid, when the car is in its **Save** energy mode, battery on arrival stops at the level set in the car (read from BYD Destroyer Services); in **Auto**, at the level you choose in BYD Settings → Battery (not yet tried while driving). Turning it on or off applies after Maps restarts. Don't use it together with another battery patch. Needs BYD Destroyer Services 1.4.9 or newer.

### Changed

- **Google Maps Automotive 26.11.300005.E** is now the recommended version (26.11.300002.E still works).

## 1.2.7

### Removed

- **Spotify from BYD Multi Patcher** (`com.spotify.musia`, 9.1.82 and 8.9.76) is no longer supported. Spotify is supported only as Spotify 9.2.14 with [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer).

## 1.2.6

### Changed

- **Live card: Now playing support:** the patched YouTube Music and Spotify do much less work for the lyrics: they look again just as the next line starts, instead of five times a second, so the line also changes right on time. Patch them again to get this.
- Tidier code inside the Live card.

## 1.2.5

### Fixed

- **Live card:** Maps no longer keeps its closed screen in memory.
- Unused code removed.

## 1.2.4

### New

- **Live card: Now playing** shows **Spotify's own lyrics** (Spotify 9.2.14), scrolling with the song when Spotify has them timed. Patch Spotify again with **Live card: Now playing support**: it asks Spotify's own lyrics service (no sign-in or token needed) and passes the lyrics to Maps. The card's lyrics button works as for YouTube Music.

## 1.2.3

### Changed

- The Spotify 9.2.14 patches (**Package name**, **Sign-in on head units**, **Song on the BYD instrument cluster**, **Player location**) moved to their own patch source: [ytmusic-spotify-for-byd-destroyer](https://github.com/darkfakinaway69/ytmusic-spotify-for-byd-destroyer). Add it in Morphe Manager. **Live card: Now playing support** and **Assistant autoplay** stay here.

## 1.2.2

### Changed

- **Spotify:** all settings are chosen in Morphe Manager again. **Spotify BYD Settings** (its own icon in the app list) is gone.
  - **Player location:** left (default) or right, in the patch's options.
  - **Song on the BYD instrument cluster:** select the patch to turn it on.

### Fixed

- **Live card: Now playing support** with Spotify 9.2.14: Spotify 9.2 doesn't serve Google Maps any more, so Maps now connects to it as Waze. Patch Spotify again with this patch.
- **Live card: Now playing:** with several patched Spotifys on the head unit (an older one left installed), Maps follows the newest.

## 1.2.1

### Changed

- The patch settings in Maps are now called **BYD Settings** (Settings → BYD Settings, just above About & help).

## 1.2.0

### New

- **Spotify 9.2.14** (`com.spotify.music`, APKM), patches based on [BYD Multi Patcher](https://github.com/AR-D-R/BYD-Multi-Patcher):
  - **Package name:** renames Spotify so it installs next to another one, as Morphe's Clone app does (`com.spotify.music.morphe` by default).
  - **Sign-in on head units** (experimental): turns off reCAPTCHA and Google sign-in services, which can't work on a head unit.
  - **Song on the BYD instrument cluster:** the song, play / pause and its progress on the cluster.
  - **Player location:** the player and its side panel on the left (default) or the right.
  - **Spotify BYD Settings:** a settings screen with its own icon in the app list, for player location and the instrument cluster.
- **Live card: Now playing support** and **Assistant autoplay** also work with Spotify 9.2.14.

## 1.1.13

### Improved

- **BYD Settings** is neatly organized like BYD Destroyer Assistant's: a short list of Voice, Live cards, GPS and Display, each on its own page with its settings in groups.
- **Live cards** lists the cards in their order. Tap one for its page: whether it's shown, its layout and its lyrics.
- Choices such as the card size, layout, lyrics and density are buttons side by side instead of a list on another page.

### Fixed

- The last row of a long settings page was cut off.

## 1.1.12

### Improved

- **BYD Settings** is one page in groups: Voice, Live cards, GPS and Display. Switches are right on it, and nothing is more than one page deeper.
- **Cards shown** has the cards' order on the same page, and each music app's page has its layouts and lyrics together.
- **Card size** is one choice: small and large, small only, or large only.

## 1.1.11

**For psi or kPa, also update BYD Destroyer Services to 1.3.2.**

### New

- **Tyre pressure in psi or kPa:** follows the choice in BYD Destroyer Services.

### Fixed

- With the hazards on, both sides of the car blink together.

### Improved

- Car info asks BYD Destroyer Services less often, so it does less work.

## 1.1.10

### Improved

- **Doors and windows** in Car info are named by seat, for left-hand drive cars, and open and closed are worded the same way: "Driver window closed", "Driver window 14% open".

## 1.1.9

**For Car info, also update BYD Destroyer Services to 1.3.0.**

### New

- **Turn signals and hazards** on the drawing: an arrow that moves and blinks with the car's lights.
- **Low and high beam symbols** beside the title. High beam also shines further on the drawing.
- **Doors** are listed together with the windows.
- **BYD Destroyer 05 Premium:** the sunroof shows by itself. You can still change it in the settings.
- **Last crash** in Maps log shows why Maps closed, short enough for one photo.

### Improved

- The tyre section is smaller, so more of Car info fits on the card.

## 1.1.8

Everything new since 1.0.0.

**For Car info, also update BYD Destroyer Services to 1.1.2.**

### New

- **Car info card:** battery, fuel, range, fuel use, distance, doors, windows and tyres, right on the map. Swipe the Live card sideways to switch between music and Car info. Turn it on in BYD Settings → Live cards → Cards shown.
- **Your car, drawn from above (BYD Destroyer 05):** doors, hood and trunk open on the drawing when they open on the car. Choose your colour (Cosmos Black, Arctic White, Harbour Grey or Quartz Blue) and sunroof.
- **Headlights** on the drawing follow the car's lights.
- **Tyre pressure** in psi with two decimals, and **tyre temperature** in °C.
- **Fuel** in litres or percent on a BYD Destroyer 05, and fuel use in km/L.
- Choose the order of the Live cards and, on a BYD Destroyer 05, what Car info shows and in which order.

### Improved

- New, more realistic car drawing, with visible wheels, seats behind the open doors, a deeper black and softer headlights.
- Car info updates every 2 seconds.
- The car stands out better in both light and dark mode.
- Every fuel use number shows its unit.

### Fixed

- Missing text on the map on Android 10: street names, travel times and road signs show again.
- Tyre temperatures showing on the wrong tyres (needs BYD Destroyer Services 1.1.1 or newer).
- Open doors on the drawing covering the tyre numbers.
- "psi" being cut off or moving to a second line.
- The Live card's pull bar covering search results and panels.
- A false Android 10 warning while patching.
- Minor UI issues and other small improvements.

## 1.1.7

- Car info on a BYD Destroyer 05: only the middle and rear pillars are black with the doors closed; the front pillars
  are in the car's colour again, as on the real car.

## 1.1.6

- Car info on a BYD Destroyer 05: with the doors closed, the car's pillars are black, as on the real car. A side's
  pillars take the paint colour again while a door on that side is open.
- Fixed: tyre temperatures showed on the wrong tyres. The fix is in BYD Destroyer Services 1.1.1: update it too.

## 1.1.5

- Car info on a BYD Destroyer 05: an open door, hood or trunk now opens on the car's drawing, instead of being listed in
  text. With the drawing (Tyre pressure) turned off, the text stays.
- The pillar between the front and rear windows in the drawing is thicker.
- Fixed: the "i" of "psi" could be cut off beside the car.

## 1.1.4

- Car info: tyre temperature under each tyre's pressure, when the car reports it. Needs BYD Destroyer Services
  1.1.0 or newer.
- Car info: "psi" no longer breaks onto a second line beside the car.
- Car info: "(others not reported)" is gone from the windows, and the names of doors and windows start with a capital.

## 1.1.3

- Fixed: text on the map was missing on Android 10 (street names, the travel times in route pills, road shields).
  It shows again. (The fix came in 1.1.2.)
- Car info: tyre pressure in psi with two decimals (the car reports kPa), so small changes show.
- Car info: no scroll bar on the card. Scrolling still stops at the start of each section.
- The pull bar beside an open Live card hides where it would lie on Maps' search results or panels.
- Headlights in the car's drawing need BYD Destroyer Services 1.1.0.dev-3 or newer: older versions don't send the lights.

## 1.1.2

- Android 10 support: street names, route-time pills and road shields on the map show their text again. On Android 10
  and 11 the map's text is now drawn with Paint instead of Android 12's text shaper.

## 1.1.1

- Car info: the headlights in the car's drawing follow the car instead of always being on. Needs BYD Destroyer Services
  1.1.0.dev-3 or newer.
- Car info updates every 2 seconds (was 5).
- Car info no longer says "Not confirmed on the car yet". When the car reports only some windows, the card says so.

## 1.1.0

- New patch **Live card: Car info**: battery, fuel, combined range, fuel use, distance, doors, windows and tyre
  pressure on the Live card. Swipe the card sideways to go between music and Car info. It needs the BYD Destroyer
  Services app 1.1.0 or newer, where you allow Maps once. Turn it on in BYD Settings → Live cards → Cards shown.
- On a BYD Destroyer 05, and only there: tyre pressure on a drawing of the car (Cosmos Black, Arctic White, Harbour Grey
  or Quartz Blue, with or without a sunroof), the fuel in litres with the tank's total (or in percent), a switch for each
  kind of information, and their order. These are in BYD Settings → Live cards → Car info.
- The card only shows whole sections: scroll to see the ones that don't fit.
- Choose the order of the Live cards: BYD Settings → Live cards → Cards shown → Order. Swiping now goes round:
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
