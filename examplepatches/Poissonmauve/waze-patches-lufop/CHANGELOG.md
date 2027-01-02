# [1.0.90](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.90) (2027-01-01)

### Features

* the Lufop row opens lufop.net inside Waze, and the zip tapped there is imported by itself
* a new row tells whether this is the newest version, and opens Morphe's queue of updates
* the update row says when the newest version needs another original Waze

# [1.0.78](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.78) (2026-12-31)

### Other

* Forsigh 0.30.82 (was 0.30.81): [its changes](https://github.com/Forsigh/waze-patches/blob/dev/CHANGELOG.md)

# [1.0.71](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.71) (2026-12-27)

### Other

* Forsigh 0.30.81 (was 0.30.80): [its changes](https://github.com/Forsigh/waze-patches/blob/dev/CHANGELOG.md)

# [1.0.68](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.68) (2026-12-26)

### Other

* Forsigh 0.30.80 (was 0.30.80-dev.6): [its changes](https://github.com/Forsigh/waze-patches/blob/dev/CHANGELOG.md)

# [1.0.66](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.66) (2026-12-26)

### Bug Fixes

* no more messages for Honda RoadSync: it only takes those of a fixed list of apps, without Waze

# [1.0.64](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.64) (2026-12-26)

### Bug Fixes

* a country's Radarbot cameras no longer disappear for minutes at start-up

# [1.0.59](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.59) (2026-12-26)

### Bug Fixes

* the message for Honda RoadSync gives the speed limit too

# [1.0.56](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.56) (2026-12-25)

### Features

* alerts made for a motorcycle: a large card, a frame around the screen, and higher beeps that lower the music
* three beeps at the first alert, and three more 500 m before the camera, even within the limit
* each camera also as a message for Honda RoadSync, when that app may read notifications (not yet tried on a bike)

# [1.0.45](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.45) (2026-12-24)

### Bug Fixes

* beeps over the limit keep working with Forsigh's next version (#12)

# [1.0.38](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.38) (2026-12-23)

### Features

* red-light cameras carry a small traffic light on the map, for every source

# [1.0.37](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.37) (2026-12-23)

### Bug Fixes

* the Lufop row shows the new count right after an import

# [1.0.34](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.34) (2026-12-23)

### Other

* Rebuilt on Forsigh 0.30.80-dev.6

# [1.0.32](https://github.com/Poissonmauve/waze-patches-lufop/releases/tag/v1.0.32) (2026-12-23)

### Features

* Forsigh Patches → Alerts has a row for each source (Radarbot, Lufop, Blitzer.de), with its number of cameras and how fresh they are
* Lufop's file is chosen straight from its row
* beeps over the limit for every camera and every source, faster and faster until you slow down or pass it
* the alert card names its source
* a pre-release channel with Forsigh's newest version; the normal one waits three quiet days
* English and French everywhere

### Bug Fixes

* a camera without a limit of its own beeps on the road's limit
* a live camera is never hidden behind a Lufop zone, nor on the map of countries where Waze has the fixed ones
* an answer of Blitzer.de that cannot be read is said so, instead of showing no cameras
* parked, the phone asks Blitzer.de less often
* a problem in one source can no longer take the others, or Waze, with it
* "Report an issue" opens this project
