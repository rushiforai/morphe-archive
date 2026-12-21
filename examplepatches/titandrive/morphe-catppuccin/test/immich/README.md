# Immich patch investigation

Target: `app.alextran.immich` **3.3.5**, version code **3032599**, arm64.
Matching upstream source: `immich-app/immich`, tag `v3.3.5`, commit
`8303cb117e197c700332b33b61b45314c9cc5bb4`.

Both patches are included in release **0.8.0**. The isolated test identity is
excluded unless `CATPPUCCIN_IMMICH_TEST=1` is explicitly set.

## Fonts

The custom font patch validates the supplied TTF and replaces all eight text
font assets in the GoogleSans and GoogleSansCode families. It preserves the
Flutter FontManifest mappings, native libraries, and MaterialIcons icon font.
Repatch the original APK to change or remove a font.

## Themes

The main interface is Flutter. Android XML styles do not theme it. The app's
theme presets and Material ColorScheme generation are compiled into
`lib/arm64-v8a/libapp.so` using Dart **3.13.2**, snapshot hash
`0451907c2eaa8467e848c0067bfe8ed4`. This snapshot uses the merged
`_kDartSnapshotData` / `_kDartSnapshotText` format. Theme work requires analysis
of that exact binary, rather than changing a seed color and calling the result
Catppuccin.

The patch replaces Material palette generation with exact Latte/Macchiato
semantic colors. It replaces the existing palettes, rather than adding named
picker entries. The original Color allocations and GC safepoints remain in place;
a 432-byte leaf lookup reuses the bypassed scheme generator's code region. The
entire input native library must match the recorded SHA256, and every edited
range also has an expected-byte check. Other architectures and modified native
builds are rejected. App networking and authentication code remain unchanged.

## Validation

* Font-only APK: all eight text assets match the chosen TTF; icon font,
  FontManifest and all native libraries remain identical to the original.
* Offline arm64 emulation: all 49 lookup call sites in both brightness modes
  return and spill the expected colors. Primary, background and text values
  checked against Latte and Macchiato.
* Combined APK: exactly the recipe's 58 native edits, isolated package/provider
  authorities, no Android account authenticator, valid archive.
* Separate `app.alextran.immich.catppuccin.test` installed with user approval.
  Startup reaches the server endpoint screen with Macchiato surfaces, mauve
  controls and JetBrains Mono. No startup exception observed. Post-login screens,
  light mode and extended navigation still need visual verification.

Selected-tab label follow-up: remove Immich's all-states label override, retain
the exact original 14px/medium/ellipsis style in Material's state resolver, and
use primary (mauve) for selected labels. Unselected/disabled paths are preserved.
Confirmed on-device: Photos label and icon both mauve; other labels keep text color.

Dark dock uses Mantle (`#1e2030`) through `surfaceContainerLow`; raised
surfaces retain their palette roles. Light-mode dock is unchanged.

## 3.3.6 compatibility (0.8.1)

The official `v3.3.6/app-arm64-v8a-release.apk` is supported alongside 3.3.5.
It has the same native `.text` bytes and font asset layout. Its snapshot data
and full-library SHA256 differ, so it gets its own hash-checked recipe.

3.3.6 native SHA256:
`bc0662baaadc6fc282ede73c60d379f91406e9aa2f67d99dd5c1cbe4326bd896`.

Regenerated all 58 edits from a fresh Dart 3.13.2 analysis and checked the object
pool entries for dark brightness, selected widget state, and original label style.
Both versions pass the native lookup, label resolver and Mantle dock emulation.
The release bundle applies both theme and JetBrains Mono patches to each
original APK; font/icon/manifest and exact native edit checks pass. A modified
native binary is rejected by the patch rather than accepting version alone.
No new phone installation or account access was needed for this compatibility
update; 3.3.6 post-install visual verification remains a user test.

## 4.0.0 compatibility (0.14.0)

The official `v4.0.0/app-arm64-v8a-release.apk` (version code 4000099, Flutter
3.47.9, Dart 3.13.7) is supported alongside 3.3.5 and 3.3.6. Upstream
`mobile/lib/theme/theme_data.dart` and `color_scheme.dart` are unchanged from
v3.3.6 and the eight text fonts keep their layout, but every native address and
object-pool offset moved, so 4.0.0 has its own hash-checked recipe.

4.0.0 native SHA256:
`8cf5b9a00f96786f4465286a8f71bfa525bce2cd2d63de32780e2a66073648a1`.

`tools/immich/build_palette_recipe.py` no longer hard-codes addresses. It reads
the five patched functions, the 49 colour-role calls, `Brightness.dark` and the
label style constant from the Blutter analysis, and refuses a build where a
patched function changed size or the original instructions differ. Run with
the 3.3.6 analysis it reproduces the committed 3.3.5 and 3.3.6 recipes byte for
byte. `verify_palette.py` now takes its addresses from the recipe.

In the Dart 3.13.7 analysis the five functions match 3.3.6 instruction for
instruction apart from relocated addresses, pool offsets and class ids, and
`ColorScheme` keeps its field layout. All three versions pass the native
lookup, label resolver and Mantle dock emulation. Stock Blutter cannot read
Dart 3.13 unified snapshots; the analysis used the patched checkout in
`.cache/immich-blutter`. 4.0.0 post-install visual verification remains a user
test.
