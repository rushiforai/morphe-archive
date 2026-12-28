# Third-party notices

## bearinmindcat/morphe-patches — Samsung Music non-One UI compatibility

The compatibility bridge and Samsung framework shim sources under `extensions/samsungmusic/`, together with the bytecode transformation helpers under `patches/src/main/kotlin/app/template/patches/samsungmusic/compat/`, are derived from:

- Project: https://github.com/bearinmindcat/morphe-patches
- Source path: `extensions/samsungmusic/`, `patches/src/main/kotlin/org/ungoogled/patches/samsung/OneUiMembers.kt`, `patches/src/main/kotlin/org/ungoogled/patches/samsung/StringLiterals.kt`, and `patches/src/main/kotlin/org/ungoogled/patches/shared/Instructions.kt`
- Source revision: `ed9e46e37b31d3feb2b45e3a6d53263ca3503c7c`
- Original author / maintainer: `bearinmindcat`
- License: GNU General Public License, version 3 (GPL-3.0)

The copied and adapted portions remain under GPL-3.0. The destination repository's `LICENSE` contains the full license text. Adaptations in this repository include target-specific manifest handling, exact DEX counts, and SoundAlive / MediaBrowser fingerprints for Samsung Music 16.2.46.0.

This notice does not imply endorsement by the upstream author, Samsung, or the Morphe team.
