# v2.6.5-dev.9

Private cumulative candidate. Exact dev.8 parent SHA-256
`66f03b8dac6c14e1203e29b585f705cf58514512fab808e08495d1ab644fb633`.
User confirmed dev.8 device operation. Dev.8 Gradle dependency submission
52039791857, private build 52039791828 and CodeQL 52039791826 all succeeded.
No public release, tag, distribution metadata or main change.

## Scope

- Playlist glyphs: move 26 constant floating-point coordinate arrays into
  one private class-owned table, eliminating per-redraw coordinate allocation;
  owner Path, draw transforms, RTL and all coordinates retained. This trades
  a small class lifetime table for less transient allocation.
- My Page menu: cache the folder and triangle paths per owning View. Other
  kinds do not allocate a Path; original shape, paint and draw order retained.
  My Page tab glyph caches one fixed profile path per drawing thread, without
  changing its Paint, transform or draw commands.
- Glass: before using the information split row's sampled content, check both
  surfaces are attached and have the same root. Existing window token,
  visibility, geometry and capture checks remain. No new sampling work.
- Expressive: apply the existing MaterialButton ShapeAppearanceModel corner
  API to the existing video information action menu, with outer 20dp and
  inner 8dp radii, based on actual non-null first/last items. Preserve text,
  tint, focus stroke, disabled treatment, hit targets, callback and ordering.
  Existing managed foreground is rebuilt with matching corner radii; no
  background replacement. Native/unsupported fallback remains unchanged.
  This is official MaterialButton shape API usage, not MaterialButtonGroup
  or MaterialSplitButton adoption, and is not a new motion implementation.
- Dependency status: no new versions forced. The same-day dev.5 full audit
  checked 186 selected Maven GAVs (50 direct / 136 indirect; 97 matching,
  84 differing, 5 missing registry metadata) and npm; the selected graph and
  npm lock declarations are unchanged. Prior owner / ABI / CodeQL holds
  remain, including Kotlin 2.5.0 host, AGP-owned JNA/parser/crypto, upstream
  Patcher signing and coroutine families. Runtime Material/Media3/Cast and
  network payloads unchanged; no claim of latest for every coordinate.
- No playback, gesture, comment, or network behavior changes.

## Verification

Exactly seven helper definitions changed (PlaylistVisualD2$Glyph,
AccountPage$MenuIcon, TabSymbols213, InfoSplitGlass265$State,
InfoSplitGlass265, ExpressiveControl264 and PatchVersion237). All 3,814
mutable definitions retained, 3,104 stable helper definitions unchanged.
Only helper payload and versioned manifest differ in the MPP.
Tests check all 26 exact array payloads, path coordinates, cached-root checks,
the group position branch for all 15 nonempty masks of four slots (32 visible
positions), and preserved focus wiring. Previous dev.5–8 regression tests,
root/ZIP/DEX checks and seven canary tests pass. Separate canonical
reconstruction matched byte-for-byte (reference compression 56.627s,
cached 6.210s). These are host compression measurements, not Android patch
time.

Canonical private MPP: 11,444,274 bytes (+860).
SHA-256 `f16a1abc51c86202b0ee9e94c492b9b15a0e87e3b6e1154d8667bb7b28e49649`.

```sh
python3 -B porting/revisions/v2.6.5-dev.9/reproduce.py \
  --base /private/patches-2.6.5-dev.8.mpp --cache /private/build-cache \
  --output /private/patches-2.6.5-dev.9.mpp
python3 -B .github/scripts/verify_android_mpp.py /private/patches-2.6.5-dev.9.mpp 2.6.5-dev.9
```

Actual stock applied through Desktop Patcher 2.9.1; the original SHA
`17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce`.
VerifyMaterialCalls resolves all nine Material references in the applied
APK and verifies the single expected caller; dev.8 VerifyFocusCalls also
passes. Actual runtime rendering, accessibility, timing/allocation
profiling and Android device compatibility beyond the user's earlier
dev.8 run remain unmeasured. APK and MPP are not smaller for this candidate;
the additional grouped-shape code is a deliberate size tradeoff.

## Device check

Video information playback menu (all choices, focus and disabled states),
Glass on/off, tab and page changes incl. split/rotation, My Page icons,
playlist icons while scrolling, light/dark. Confirm touch targets and
playback unchanged. Large-scale official widget/motion adoption and
ABI-held dependency migration require independent validation, not an
unverified bulk override. Do not publish a formal release on this evidence.

### Full pinned-host and applied-class evidence

All five fixed Desktop/JVM Patcher hosts (2.5.0, 2.8.2, 2.9.0,
2.9.1, 2.9.2-dev.3) loaded the canonical candidate, passed their
compatibility fixtures and applied it to the same original APK.
2.9.0/2.9.1/2.9.2-dev.3 yielded identical unsigned output SHA-256
`f10b47833ce7d619a060241096d7be4eb1b927cc9bb5efd4f24d29f04a8040ca`
(16,002,464 bytes, +1,132 against dev.8). 2.5.0/2.8.2 yielded identical
15,427,637-byte output. The 2.9.1 applied inventory retains all 21,251
definitions and all 2,866 non-DEX entry hashes, with exactly the seven
expected class deltas. Raw DEX 28,101,156 -> 28,103,568 bytes (+2,412).
No Android Manager timing claim; audited removal of 5,500 classes retained.
