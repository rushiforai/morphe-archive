# Craft testing

## Craft v1.5.0 release verification (December 19, 2026)

[Craft v1.5.0](https://github.com/Idoatelunch/Craft/releases/tag/v1.5.0) was published on December 19, 2026.

| Check | Result |
|---|---|
| [Main branch CI](https://github.com/Idoatelunch/Craft/actions/runs/50519762033) (`e9c893a`) | Passed |
| [Release workflow](https://github.com/Idoatelunch/Craft/actions/runs/50519815201) (`e9c893a`) | Passed; v1.5.0 bundle and release feed published |

The README describes the maintainer's testing practice. The checkpoint records below document the results available at that time, rather than a complete per-device and per-build test matrix.

### Integration checkpoint (December 19, 2026)

| Check | Evidence / result |
|---|---|
| Linux CI on `8e46015` | [Passed, run 50514552177](https://github.com/Idoatelunch/Craft/actions/runs/50514552177) |
| Native ARM64 Mornye build, stable/candidate bundle compilation, API 26 check, Color Lab and Analog host tests | Passed in integration CI |
| Generated patch and asset assertions | 10 public patches; NeoFilm and Spotify extensions, bridge DEX and ARM64 library present (CI) |
| Spotify `9.2.4.2644` patching | Maintainer's build-agent report: passed with unified bundle, 17 DEX files, zero NeoFilm class leaks, native library and foreground service present |
| Prior SongCraft runtime | Maintainer-reported Galaxy A35 and Android 15 ARM64 emulator tests; browser sign-in, downloads and local playback reported working |
| Exact integrated Spotify APK device launch | Not recorded at this checkpoint |
| Fresh NeoFilm patching/device regression using unified bundle | Not recorded at this checkpoint; historical v1.4.0 results below do not establish this |
| Additional Android versions, devices, architectures, account behavior | Not comprehensively verified |

### Unified build commands

Prerequisites: JDK 21, Android SDK, NDK `30.0.16248370`, Rust with `aarch64-linux-android` target, and libclang (Linux: `libclang-dev`; macOS: Xcode CLT).

```sh
bash spotify/scripts/fetch-mornye.sh
bash spotify/scripts/build-native.sh
scripts/test-color-lab.sh && scripts/test-analog.sh
./gradlew buildAndroid checkAndroidApi :patches:generatePatchesList --no-daemon
```

The local stable output is `delivery/<version>/craft-<version>-stable.mpp`; the isolated candidate is `craft-<version>-candidate.mpp`. Release automation sets the published version. See [SongCraft technical notes](../spotify/README.md).

For future releases, repeat NeoFilm patching and launch tests where authorized test inputs are available, and test the exact unified Spotify build on an ARM64 device. For SongCraft, check launch, account sign-in under authorized testing arrangements, local audio permissions/playback, queue errors and cancellation using audio permitted for testing, and optional clone coexistence. Record the input/output versions and hashes, device, OS and commit. Do not infer support for untested targets or guarantee account or purchase behavior.

---

## Released baseline — FilmCraft v1.3.0 (NeoFilm 1.6.5, build 52)

| Check | Result |
|---|---|
| Patch compilation | Passed |
| Android API 26 check | Passed |
| Color Lab and Analog host tests | Passed |
| Exercised features on Samsung Galaxy A35 5G | Passed (device owner reported) |
| 50% Analog default and reset | Passed (device owner reported) |
| Same-key in-place upgrade and data preservation | Passed (device owner reported) |
| Exact final candidate clean installation | Passed (device owner reported) |
| Purchase and Restore Purchases behavior | Not fully verified |
| Other devices and performance measurements | Not fully verified |

[CI results for the candidate tested by the maintainer](https://github.com/Idoatelunch/Craft/actions/runs/46162943221). [CI after history rewrite](https://github.com/Idoatelunch/Craft/actions/runs/46166186448) also passed.

---

## Historical release — FilmCraft v1.4.0 (NeoFilm 1.6.5 build 52 + 1.6.6 build 53 + 1.7.1 build 55)

Released December 6, 2026: [v1.4.0 release](https://github.com/Idoatelunch/Craft/releases/tag/v1.4.0). The [CI build and Android API 26 check](https://github.com/Idoatelunch/Craft/actions/runs/47631088971) and [release workflow](https://github.com/Idoatelunch/Craft/actions/runs/47631155842) succeeded. The checklist below remains a regression checklist, not a record of individually completed device tests.

### Maintainer-reported device results

| Target | Result |
|---|---|
| NeoFilm `1.6.5` (build `52`) | Maintainer reported personal device testing succeeded |
| NeoFilm `1.6.6` (build `53`) | Maintainer reported personal device testing succeeded |
| NeoFilm `1.7.1` (build `55`) | Maintainer reported updated implementation working after UI compatibility fixes |
| Per-item checklist records below | Individual sub-checks were not separately logged |

### Automated host & static checks

- `./scripts/test-color-lab.sh`: Runs `ColorLabTest`, `PrefsTest`, `NativeCubeTest`, `NativeSelectionTest`, and `CompatibilityTest` (`ExportFilenameHook`, `UpdateReminder`, `FilmCraftConfig.Target`, and build-derived `FilmCraftConfig.FILMCRAFT_VERSION`).
- `./scripts/test-analog.sh`: Runs the synthetic Analog rendering test suite.
- `./gradlew clean buildAndroid checkAndroidApi :patches:generatePatchesList --offline --no-daemon`: Builds the `stable` `.mpp` bundle (targeting `1.6.5` build `52`, `1.6.6` build `53`, and `1.7.1` build `55`, with internal `PairIpCompatibilityPatch.kt`), verifies Android API 26 compatibility via AnimalSniffer, validates `classes.dex`, and preserves `delivery/<version>/filmcraft-<version>-stable.mpp` and `patches-list-stable.json` alongside root `patches-list.json` (8 user-facing patches).
- `./gradlew :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList -PneoFilmCandidate=true --offline --no-daemon`: Builds the isolated `candidate` bundle in `patches/build-candidate` (targeting `1.6.5` build `52`, `1.6.6` build `53`, and `1.7.1` build `55`, including internal `PairIpCompatibilityPatch.kt`), verifies Android API 26 compatibility and `classes.dex`, and preserves `delivery/<version>/filmcraft-<version>-candidate.mpp` and `patches-list-candidate.json` without overwriting the `stable` bundle (or being overwritten by later `stable` builds). `sourcesJar` and `javadocJar` output `.jar` archives rather than `.mpp`.
- Local Morphe (`--validate`) + `dexdump -c` + JADX audits are run against unmodified stock NeoFilm `1.6.5`, `1.6.6`, and `1.7.1` XAPKs. Compilation and host checks do **not** replace physical-device testing.

### Device-testing checklist (reference for v1.4.0 verification)

Run the regression checks below on `1.6.5` first, then run the full feature suite on `1.6.6` and `1.7.1` (all three include the internal `pairIpCompatibilityPatch` startup dependency):

#### 1. Preflight & Installation
- [ ] Record device model, Android OS version, Morphe version, commit SHA, target NeoFilm version/build, and SHA-256 of the base APK/XAPK and patched output.
- [ ] Verify clean cold launch reaches the Camera viewfinder, then force-stop and reopen to confirm clean second launch without startup crash or unexpected license prompt.
- [ ] Confirm **Settings → FilmCraft → Updates & Compatibility** displays accurate **Installed NeoFilm**, **FilmCraft version**, supported rows, and **Compatibility** status (`Supported` on `1.6.5 (52)`, `1.6.6 (53)`, and `1.7.1 (55)`).

#### 2. Custom export filenames (`1.6.5` legacy exporter + `1.6.6`/`1.7.1` modular exporter)
- [ ] Set a template using `{source}_{preset}_{date}_{time}_{seq}` (e.g., verify sequence counter increments once per export).
- [ ] Capture standard Camera JPEG (`1.6.6`: `pa.a.E` / `galleryStem`), Pro/RAW DNG (`1.6.6`: `pa.a.k` / `rawStem`), Darkroom export, Studio export (`1.6.6`: `pa.a.l` / `studioStem`), and Collage export.
- [ ] Verify MediaStore album on Android 10+ (`Pictures/` vs `DCIM/`), single `.jpg`/`.dng` file extension (no double `.jpg.jpg` / `.dng.dng`), JPEG quality changes (compare size at 75% vs 100% on bitmap paths), and preserved EXIF/GPS metadata.

#### 3. Customize camera feedback (updated haptic replacement)
- [ ] Adjust shutter volume (`0%`, `50%`, `100%`) and pitch (`50%`–`150%`); capture photos and verify audio changes on next shot.
- [ ] Toggle film-roll reload sound mute on/off and test film switch.
- [ ] Switch haptic style (`Default`, `Light`, `Heavy`, `Off`) and press shutter — confirm no `VerifyError` / crash from the replaced `MutableMethod` helper on all three supported versions.

#### 4. Analog imperfections & Native FilmCraft Color Lab
- [ ] Test all 3 Analog profiles (`Subtle`, `Authentic`, `Expired`), the `50%` recommended default and reset intensity, independent effect levels/toggles, and small thumbnail skip behavior.
- [ ] Capture through Camera fast matrix, OpenGL GPU shader, and CPU/Darkroom render paths; confirm Analog runs cleanly before borders without artifacts.
- [ ] Enable Color Lab, browse the **FilmCraft** mood tab in both Camera and Darkroom selectors, verify all 5 looks (`Amber Dusk`, `Rain Glass`, `Soft Jade`, `Dune Print`, `Silver Salt`), adjust strength/warmth/fade, save/recall all 3 recipe slots, and verify darkroom/camera exports render the selected LUT.

#### 5. Updates & Compatibility (**Remind once per version**)
- [ ] With **Remind once per version** OFF: confirm stock optional reminder dismissal re-prompts after the 24-hour snooze window expires.
- [ ] With **Remind once per version** ON: tap **Later** on an optional/flexible reminder, advance system time > 24 hours, resume app, and confirm the same `dismissKey` does not re-appear.
- [ ] Confirm changing `dismissKey` (newer version), tapping manual **Check for Updates**, or a Play Core immediate/in-progress/downloaded update still surfaces normally.
- [ ] Verify **Reset FilmCraft settings** resets `fc_remind_once` back to `false` along with other FilmCraft toggles without deleting saved recipes or exported photos.

#### 6. Free-only mode, Camera preferences, Hardware info & Entitlements
- [ ] Toggle Free-only mode options and verify Pro/VIP clutter is hidden across Camera, Film Selector, Recipe Lab, Darkroom, Studio, and Settings while **Restore Purchases** remains accessible and real paid entitlements are never spoofed.
- [ ] Test zoom + flash persistence across force-stop/relaunch and confirm NeoFilm's **Reset All Settings** clears remembered camera preferences.
- [ ] Open **Camera hardware info** via **Settings → FilmCraft → Camera hardware** on all three targets. Also test the **Settings → About & Support → VERSION** shortcut on 1.6.5/1.6.6 and the **NEOFILM v1.7.1 · Camera Info** footer shortcut on 1.7.1. Verify available sensor/lens/RAW/ISO/Extensions readouts and test **Copy report**.
- [ ] Test **Purchases / Restore Purchases** and same-key in-place upgrade over `v1.3.0` to ensure existing user settings and FilmCraft recipes are preserved.
