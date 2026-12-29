# Credits

This bundle is licensed under **GNU General Public License v3.0** (see `LICENSE`). All original Waze patches carried into this repository retain their upstream GPLv3 attribution and provenance below.

## Forsigh — `waze-patches` (Original Author of Upstream Waze Patches)
- Repository: https://github.com/Forsigh/waze-patches (GPLv3)
- Original author of the Waze patching infrastructure (`WazeConstants`, `Overrides`, `ConfigOps`, `ConfigOverridesPatch`, `WazeFingerprints`, `AnchorOps`, `OptionChecks`, `SdkPartner529`) and the upstream Waze patches included in Morphy:
  - *Any audio app as a Waze audio partner*
  - *Auto zoom*
  - *Brief voice guidance*
  - *Cameras & hazards*
  - *Car trip screen text*
  - *Enable police & enforcement alerts*
  - *Lane guidance*
  - *Live drive sharing*
  - *Remove ads*
  - *Speed limits*
  - *Speedometer & limit sign*
  - *Traffic meter*
  - *YouTube Music as a Waze audio partner*

## Loupric — `morphe-waze-music-patch`
- Repository: https://github.com/Loupric/morphe-waze-music-patch (GPLv3), release `v1.0.2`, commit `e9de88d0e579c19e8b71ee37f287eac6e48f5979`
- Used by: **YouTube Music as a Waze audio partner** (manifest `<queries>` declaration and partner registration).

## pomee4 — `waze-audio-patches`
- Repository: https://github.com/pomee4/waze-audio-patches
- Technique used by: **Any audio app as a Waze audio partner** (registering MediaBrowserService audio apps without Waze's Audio SDK).

## bearinmindcat — `morphe-patches`
- Repository: https://github.com/bearinmindcat/morphe-patches (GPLv3), release `v2.5.5`, commit `de89b20`
- Used by: **Speed limits** (sign style & limit reporting) and extra config keys in **Remove ads** and **Enable police & enforcement alerts**.

## MorpheApp — `morphe-patches`
- Repository: https://github.com/MorpheApp/morphe-patches (GPLv3, with Section 7 notice terms preserved in `NOTICE`)
- Morphe patcher toolchain and YouTube Music playback queue architecture reference.

## rukh-debug — Custom Patches & Extensions
- **Save current spot on Android Auto** (Waze `5.29.0.0`)
- **rukhOS Car DJ car-screen alerts** (Waze `5.29.0.0` / `5.28.4.900` + `extensions/waze-cardj`)
- **rukhOS Car DJ queue bridge** (YouTube Music `9.35.54` + `extensions/ytm-cardj`)
