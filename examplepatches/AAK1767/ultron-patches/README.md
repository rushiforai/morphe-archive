# Ultron's Patches

An independent, multi-app patch collection for use with Morphe Manager and Morphe Desktop.

[**Add Ultron's Patches to Morphe**](https://morphe.software/add-source?github=AAK1767/ultron-patches&name=Ultron%27s%20Patches)

Alternatively, add `AAK1767/ultron-patches` as a remote patch source. Use Morphe Manager 2.13.0 / Patcher 2.9.2 or a newer compatible version.

## Supported apps

| App | Patches | Original source |
|---|---:|---|
| Instagram | 3 | [SaveInstants](https://github.com/AAK1767/SaveInstants) v1.4.0 |
| 2 Player Games | 10 | [morphe-2player-patches](https://github.com/AAK1767/morphe-2player-patches) |

### Instagram

- **Save Instants** keeps received Instants in a vault with offline copies, bulk downloads, favorites, and backup and restore. Capture starts off.
- **Instants Download Button** adds a download button to the Instants viewer.
- **Instants Camera Gallery Button** adds a gallery picker for photos and short videos. Turn it on in the Save Instants settings page.

Select any combination in Morphe. All three patches are selected by default. Their controls appear under **Save Instants** in Instagram's **Settings and activity**.

Supported versions are 460.0.0.45.74, 458.0.0.58.163, 457.0.0.55.73 and 456.0.0.53.78. See the generated catalog for supported ABI and version codes.

Export a vault backup from Save Instants before changing installations. See [the Instants documentation](README.saveinstants.md) for details.

### 2 Player Games

| Patch | Default |
|---|---|
| Remove offline house ads | On |
| Block online ads | On |
| Force offline | Off |
| Report network as online | Off |
| Skip rewarded ads and grant local rewards | Off |

#### Version 1.2.0 — Convenience update

All five patches are off by default and can be selected individually in Morphe.

| Patch | Behaviour |
|---|---|
| Skip to main menu | Skips Unity's startup splash, the final progress animation and startup cross-promotion. The game still loads its scene and runs its startup checks. |
| Disable review prompts | Suppresses the game's rating popups and Google Play's in-app review prompt. |
| Disable telemetry | Disables Firebase Analytics, automatic Crashlytics reporting, Unity analytics and the game's Logstash event uploads while keeping network access available. |
| Skip ad SDK initialization | Skips the game's ad startup and disables automatic ad SDK providers. SDK-backed ads, including rewarded ads, may be unavailable. |
| Keep screen awake | Keeps the screen on while the game is visible, including during matches. |

Skip to main menu, Disable telemetry and Skip ad SDK initialization require a rebuilt APK because they edit the Android manifest. Keep screen awake patches the Android activity and also works on builds that run Unity on another ABI, provided they use the same activity.

Both ARM64-only and multi-ABI inputs are accepted; other native ABI libraries are preserved but not patched. The game-specific native resolver fails closed if its IL2CPP fingerprints do not match. Version compatibility is experimental and not a guarantee for all versions.
Force offline prevents direct connections, so real online features will not work even if status is reported as online.
Rewarded behavior is an optional local callback only; no server responses or billing receipts are fabricated.

Morphe applied the convenience patches to 7.22.3 (3712) with both ARM64 and ARMv7 present. The previous game patches were also verified against 7.20.4. Gameplay and network behavior still need on-device testing. See [the original documentation](https://github.com/AAK1767/morphe-2player-patches) for limitations.

## Migrating

Existing repositories are left online. Add this new source and disable the overlapping patches or old sources to avoid duplicates. A separate source can have a different patch selection; review the defaults. Use your existing APK signing key before updating apps and back up local data.

## Source layout and building

- `patches/src/main/kotlin/app/morphe/patches/instagram/`: Instagram bytecode patches.
- `patches/src/main/kotlin/app/arham/patches/twoplayer/`: 2 Player Games native, manifest and Android bytecode patches.
- `extensions/instagram/`: Instagram runtime Java extension and tests.
- `patches/src/patchListGenerator/`: patch catalog generator.
- `scripts/check-wiring.py`: Instagram patch/extension descriptor checks.
- `tools/twoplayer/`: native verification tools and harness.

Install Java 21, Python 3 and the Android SDK required by the current Morphe Gradle plugin. Run:

```sh
python scripts/check-wiring.py
./gradlew :extensions:instagram:testDebugUnitTest
./gradlew :patches:buildAndroid :patches:generatePatchesList
```

The MPP contains **both apps' patches**; Morphe filters by package compatibility. Publish the MPP and its metadata together. All releases should include the corresponding source and license notices.

The initial v1.0.0 release compiles both patch source sets with Kotlin 2.4.21 and Patcher 2.9.2, then uses D8 and the unmodified runtime extension from the publicly released SaveInstants v1.4.0 artifact (full corresponding source included). The official patch list generator loads the combined MPP and generates the catalog. See release notes for verification details.

## Attribution

Original SaveInstants code comes from [SaveInstants](https://github.com/AAK1767/SaveInstants), adapted from HushGram, Hushfacebook and other credited projects. The game patches come from [morphe-2player-patches](https://github.com/AAK1767/morphe-2player-patches). This project uses the official Morphe template. The project is GPLv3 with applicable additional Section 7 terms; see [LICENSE](LICENSE), [NOTICE](NOTICE) and [NOTICE.twoplayer](NOTICE.twoplayer). The Instagram extension retains its original in-app licenses.

Unofficial project, not affiliated with Instagram, Meta, JindoBlu or Morphe.
