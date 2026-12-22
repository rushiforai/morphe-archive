# Patcher 2 and YouTube 21.35.448; settings through the official add-on file

2026-12-21, 0.4.0. Official Morphe Patches 2.x (2.6.0, stable target YouTube 21.35.448) is built with Morphe Patcher 2.x and Morphe Manager 2.x installs it, so 0.3.2 (Patcher 1.15.0, YouTube 21.16.256 only) could no longer follow the maintainer's YouTube. The patches moved to the template's current toolchain (Gradle plugin `software.morphe.patches` 2.3.1 from the Gradle Plugin Portal, `io.github.morpheapp:morphe-patcher` 2.9.0, Gradle 9.9.4), which also drops the GitHub Packages token. The hooks are unchanged: the same fingerprints find the same media3 methods in 21.35.448 (`docs/download.md`, `docs/preload.md`, `docs/warp.md`). 21.35.448 is the only verified target; 21.46+ can make media requests native, past the hooks.

The settings screen is now declared in `morphe_addon_prefs.xml`, the file official 2.x reads add-on preferences from, instead of being appended to `morphe_prefs*.xml` in our own finalize. In Patcher 2 finalize runs in reverse execution order and the official settings patch builds those files in its finalize, so an append of ours is not guaranteed to come after it; the add-on file is written in execute and merged by the official patch itself. Its cost is that add-on entries have no icon. Details: `docs/settings.md`.

## Considered Options

- Stay on 21.16.256 with official 1.45.0: rejected by the maintainer.
- 21.49.128 (official experimental): from 21.46 a server config can start media requests natively, past the download hook; not taken.
