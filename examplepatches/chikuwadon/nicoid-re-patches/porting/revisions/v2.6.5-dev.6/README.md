# v2.6.5-dev.6

Private verification candidate; exact dev.5 parent
`6d0b002c9b02534fec105a7d2d2ca2fb6a42cf61b44c8509eebb74ccd4db3636`.
User confirmed dev.5 operation; all three dev.5 push workflows completed
successfully. Keep the approved baseline, including hold-speed behavior.

## Changes and acceptance

- Playlist create menu uses grouped expressive corner geometry (20dp outside,
  8dp adjoining) for the two independent actions. Existing RippleDrawable,
  themed colors, content descriptions/text, order, icons, focus/click routing,
  minimum 48dp height, spacing and show/dismiss motion remain unchanged.
  This is a lightweight existing Views implementation, not adoption of the
  full official Material component. No new UI or runtime dependency.
- The immutable folder glyph path is constructed once when a folder glyph is
  created instead of rebuilding the same seven path commands plus reset on
  each draw. Both glyph variants retain their normalized coordinates, sizing,
  colors, bounds transform and paint.
- Reuse a dedicated probe RectF per Glass band and draw Rect per sampled
  frame instead of allocating in the existing intersection probe and static
  tree bitmap draw. Each is overwritten before use; the band destination
  rectangle remains separate. No sample/blur change, no new bitmap sharing,
  no cross-root ownership or visibility guard removed.
- Keep the exact Patcher bytecode/API gates, pruning, extension layout and
  Android runtime payload libraries. Register this revision in the same
  canonical private CI path and run all existing compatibility gates.
- dev.5 resolved Maven/npm dependency audit remains the latest verified
  baseline. No dependency changes in this revision. ABI/parent-held and
  optional dependencies are not unconditionally forced to registry latest.

## Evidence

The final MPP SHA-256 is
`2359d0e09d9cc0980f3e7fe2754d0fe6c9eeaa34d1b30dfb93dd3f4836aac661`,
11,437,869 bytes (+515 vs dev.5). The full pinned reference compression took
59.868s locally. The verified cached re-compression took 6.080s, and the complete
dev.5 -> dev.6 pinned reproduction took 18.925s (byte-identical). These are
PC generation times, not a new compression change or Android patch time.
Exact mutable census: 3,814 definitions unchanged in count,
only the six reviewed types replaced. The entire 3,104-class stable extension,
root DEX 038 (43 definitions), all other DEX/resources and patch logic are
byte-identical to dev.5. Only the helper member and manifest change.
Independent prior geometry comparison and emitted branch/ownership checks
pass, along with dev.5 regression checks and seven Patcher canary unit tests.
Android MPP/archive checks pass. Verified Desktop Patcher 2.9.1 loaded the
exact MPP; modern normal/collision/preflight/merge-order/final-veto/
fail-after-remove fixture and ART-profile fixture passed. These are host
fixtures, not device or stock-APK execution.

```sh
python3 -B porting/revisions/v2.6.5-dev.6/reproduce.py \
  --base /private/patches-2.6.5-dev.5.mpp --cache /private/build-cache \
  --output /private/patches-2.6.5-dev.6.mpp
python3 -B .github/scripts/verify_android_mpp.py /private/patches-2.6.5-dev.6.mpp 2.6.5-dev.6
python3 -B porting/tests/test_mpp_archive_checks.py /private/patches-2.6.5-dev.6.mpp 2.6.5-dev.6
```

## Remaining checks

This is not a release or a full app UI migration. Validate create-menu open,
both independent actions, keyboard/DPAD, font scaling, wide/compact and
RTL, Light/Dark/AMOLED, Glass ON/OFF, playback and tab/rotation. Compare
actual Android patch duration, frame timing, memory and installed APK bytes
on the same stock 6.49 APK and device conditions. The original APK is not
available locally, so stock apply and ART/UI tests remain unperformed here.
The complete device-wide UI adoption, residual pruning inventory and
owner/ABI-bound dependency migrations are still open. No claim of Android
patch speed or APK size reduction from local generation measurements.
