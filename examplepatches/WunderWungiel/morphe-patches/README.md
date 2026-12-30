# Wunder's patches

Personal-use [Morphe](https://morphe.software) patches for apps I use.

<a href="https://morphe.software/add-source?github=WunderWungiel/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches

<!-- PATCHES_START -->
> **[v1.17.0](https://github.com/WunderWungiel/morphe-patches/releases/tag/v1.17.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**15 patches** across **7 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Battery Guru**](PATCHES.md#battery-guru-compaget96batteryguru) | 1 | `2.5.1.5` | [`com.paget96.batteryguru`](https://play.google.com/store/apps/details?id=com.paget96.batteryguru) |
| 2 | [**eduVULCAN**](PATCHES.md#eduvulcan-pleduvulcanhebece) | 3 | `26.09.02 (G)` | [`pl.edu.vulcan.hebe.ce`](https://play.google.com/store/apps/details?id=pl.edu.vulcan.hebe.ce) |
| 3 | [**Fruit Ninja Classic**](PATCHES.md#fruit-ninja-classic-comhalfbrickfruitninja) | 1 | `2.4.6` | [`com.halfbrick.fruitninja`](https://play.google.com/store/apps/details?id=com.halfbrick.fruitninja) |
| 4 | [**Habit Tracker - Flame**](PATCHES.md#habit-tracker---flame-comaurastreaktracker) | 1 | `1.16.4` | [`com.aura.streaktracker`](https://play.google.com/store/apps/details?id=com.aura.streaktracker) |
| 5 | [**MobiOffice**](PATCHES.md#mobioffice-commobisystemsoffice) | 1 | `17.0.61953` | [`com.mobisystems.office`](https://play.google.com/store/apps/details?id=com.mobisystems.office) |
| 6 | [**Niagara Launcher**](PATCHES.md#niagara-launcher-bitpitlauncher) | 6 | `1.16.43` | [`bitpit.launcher`](https://play.google.com/store/apps/details?id=bitpit.launcher) |
| 7 | [**StepsApp**](PATCHES.md#stepsapp-comstepsappgmbhstepsapp) | 2 | `6.21.1` | [`com.stepsappgmbh.stepsapp`](https://play.google.com/store/apps/details?id=com.stepsappgmbh.stepsapp) |
<!-- PATCHES_END -->

## Install

Download the `.mpp` bundle from the releases page and import it in Morphe Manager through **Sources → + → Local**, or add this repository as a remote source ([release setup](docs/releases.md)). Then patch an original of the listed version. [Patch notes](docs/patch-notes.md) cover which files work, per-patch setup and what leaves the phone.

## Build

With JDK **27**, `./gradlew build` writes the bundle to `patches/build/libs/`. See [AGENTS.md](AGENTS.md) for the repository layout, coding style and commits.

## License

Licensed under the [GNU General Public License v3.0](LICENSE). [NOTICE](NOTICE) retains the upstream Morphe project notice. I maintain these patches for my own use.
