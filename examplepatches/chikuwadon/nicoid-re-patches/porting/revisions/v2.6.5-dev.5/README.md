# v2.6.5-dev.5

Private verification candidate from the exact dev.4 MPP. Do not publish,
upload private binaries or modify distribution metadata.

## Scope

- Reuse the temporary pixel arrays for the sampled-video Glass blur, on the
  calling thread. The sole existing call to Frame.blurred is in band drawing;
  both arrays are bounded to at most 112 x 112 pixels for the retained
  cache (about 98 KiB at maximum). The original blur, strength, sample size
  and Bitmap creation remain unchanged. Larger unexpected requests are not
  cached. No Bitmap reuse or writes into a Drawable's existing Bitmap.
- Bind a cached frame to the weakly referenced root at capture time.
  Revalidate at frame reuse, PixelCopy callback, band drawing and static
  tree drawing; a reparented frame cannot be reused in another root.
  Notify only attached/shown waiters in the captured root.
- For the existing shared visual split-button ribbon, interpolate its join
  radius with the existing disclosure glyph progress (5 to 10dp, still
  limited by half-height), and invalidate only its actual owned ribbon.
  Reuse its Path unless bounds, either side's horizontal geometry, density
  or animated progress changes. Keep the existing navigation, touch areas,
  text, theme, RTL layout, motion-policy checks and primary/secondary
  actions. This is a lightweight View equivalent, not the complete official
  MaterialSplitButton widget or polygon morph integration.
- Update the five peer-compatible npm transitives in the release-tool lock;
  no Android runtime library changes. See dependency-followup.md.
- The current recipe reuses the full parent disassembly as the donor input
  instead of parsing the same DEX twice. CI uses one bounded ordered parent
  loop, logs candidate-ready time separately, and adds the no-publish
  release-calculation regression on dev. No historical or security gate
  removed; no unpublished payload is cached publicly.

## Checks

Exact parent: SHA-256 520b9065037eef6426f700213d9554c26f401b8bf54c91e6609972cbdc45c884.
Candidate SHA-256 6d0b002c9b02534fec105a7d2d2ca2fb6a42cf61b44c8509eebb74ccd4db3636,
11,437,354 B (+487 B vs dev.4). Only manifest and mutable helper member
change. All 3,814 mutable definitions independently disassembled and
compared, exactly five changed, no additions/removals. All 3,104 stable
definitions are byte-identical. Root DEX 038 (43 definitions), JVM, Cast,
Media3, integrity gates, resources and the long-press owner remain identical.

Pinned tool and wheel checks, emitted-code branch tests, Android-MPP and
archive controls, Patcher canary tests and real Desktop 2.9.1 MPP loading,
legacy/modern fixture and ART profile fixture passed locally. No stock APK
available for this new session; actual stock apply and Android ART/UI
rendering are not covered by these checks. The complete dev.4 -> dev.5
reproduction ran in 17.838s in the local PC environment; cached repack
5.51s vs independent full compression 56.43s, same bytes. This compares
compressor methods, not all CI time or Android patching performance.
Full pinned CI remains required before further promotion.

```sh
python3 -B porting/revisions/v2.6.5-dev.5/reproduce.py \
  --base /private/patches-2.6.5-dev.4.mpp --cache /private/build-cache \
  --output /private/patches-2.6.5-dev.5.mpp
python3 -B .github/scripts/verify_android_mpp.py /private/patches-2.6.5-dev.5.mpp 2.6.5-dev.5
python3 -B porting/tests/test_mpp_archive_checks.py /private/patches-2.6.5-dev.5.mpp 2.6.5-dev.5
```

## Remaining boundaries

Real device tests: settings change/return, press-and-release speed, playback
menu repeated open/close and reduced motion, glass strength and style
changes, tab/rotation/cross-root transitions, dark/light/AMOLED and
accessibility. Measure Android patch duration, frame deadlines and
allocation/heap under the same workload and thermals; do not infer APK
size or FPS from MPP size.

The Material extension integrity gate and smaller residual orphan region,
whole-app CPU/IO/render tuning beyond these owners, remaining Expressive
adoption ledger screens, parent/ABI-bound dependency majors, stock apply
matrix and complete CI elapsed comparison remain open. No claims of full
UI migration or full application optimization.
