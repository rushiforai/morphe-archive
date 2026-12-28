# v2.6.5-dev.8

Private verification candidate, exact dev.7 parent
`8b1a3426da88e2f22c3f080d8849c3c49c6c92c2ca2ebc5c7f805652adcf4c30`.
User confirmed dev.7 operation; Gradle submission 52036958923, CodeQL
52036958927, private build 52036958911 all completed successfully.
No public release or distribution configuration change.

## Scope

- Add a 2dp native state-dependent focus outline to the existing shared
  split-button segment ripple. Keep the exact RTL-aware 22/5dp corner values,
  ripple mask/colors (including the video row override), footprint, padding,
  text/icon, shape animation, callbacks, independent touch areas, enabled
  states and Glass sampling. A transparent fill and transparent default
  stroke leave non-focused/disabled segments unchanged. The visible stroke
  uses the existing normal text ink of the owning split button; no new
  palette or theme. Focused and pressed remain separate states. This uses
  existing Android Views and is not an official MaterialSplitButton adoption.
- This affects video information replay/menu segments and other split surfaces
  that use the managed ripple (playlist/creator when Glass is enabled).
  Keep non-managed flat backgrounds and original playlist fallbacks unchanged.
  No new animation, listener, per-frame allocation, dependency, or gesture.
- Keep dev.7 Material partition, exact public Patcher registration, audited
  removal and all dependency versions. The dev.5 resolved registry audit is
  the last reviewed snapshot; no claim that ABI-held dependencies are latest.

## Proof

- Exact parent hash and ZIP inventory; only the helper payload and manifest
  change. DEX 038 root unchanged. All 3,814 mutable helper definitions retain
  their census; exactly InfoSplitGlass265, InfoActions262 and PatchVersion237
  change. Stable 3,104 helper definitions and both Material partitions are
  byte-identical.
- The emitted Smali is exercised against 32 RTL/theme/leading/density
  combinations and eight enabled/focused/pressed states, including all
  combinations with disabled focus; exact original ripple and mask/radius
  geometry verified. Actual visual rendering and device focus are not tested
  by this interpreter.
- dev.5/6/7 emitted branch regression tests, Android MPP/archive checks,
  seven canary unit tests and canonical pin/reproducibility pass.
- Canonical MPP 11,443,414 bytes (-125 vs dev.7), SHA-256
  `66f03b8dac6c14e1203e29b585f705cf58514512fab808e08495d1ab644fb633`.
  Reference compression 66.262s; verified cached compression 5.521s;
  separate complete pinned reproduction identical. PC compression times
  are not Android patch time.

```sh
python3 -B porting/revisions/v2.6.5-dev.8/reproduce.py \
  --base /private/patches-2.6.5-dev.7.mpp --cache /private/build-cache \
  --output /private/patches-2.6.5-dev.8.mpp
python3 -B .github/scripts/verify_android_mpp.py /private/patches-2.6.5-dev.8.mpp 2.6.5-dev.8
```

The next device check is video information and playlist Split Buttons, Glass
on/off, focus with DPAD/keyboard (when available), ordinary touch, disabling
and reopening the menu, light/dark and narrow layout. Full official Material
widget rollout and ABI-held dependency migration remain separate tasks.

### Applied-APK proof

Same original nicoid v6.49 stock hash
`17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce`.
dev.7 (2.9.2-dev.3) -> dev.8 (2.9.1), unsigned Desktop output:
16,001,272 -> 16,001,332 bytes (+60), raw DEX
28,100,976 -> 28,101,156 bytes (+180). Exact dev.7 Desktop stable
and preview output was previously verified identical. All 21,251 definitions
and 2,866 non-DEX resource hashes retained; only the three expected definitions
changed. VerifyFocusCalls.java checks the exact definition, single updated
call site and native stroke API reference across every DEX, including stock.
