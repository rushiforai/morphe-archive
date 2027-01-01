# PocketPal

- Package: `com.pocketpalai`
- APK type: APK
- Source tested: PocketPal GitHub release APK `1.25.1` (readme notes this build is already ungated; the patch was added to exercise the agentic patch setup)
- Supported targets (`Constants.kt`): `1.25.1`

## Patches

| Patch | Source | Target | Summary |
|---|---|---|---|
| Unlock PocketPal Plus | `patches/src/main/kotlin/app/template/patches/pocketpal/PocketPalPlusPatch.kt` | Hermes function `isPlusUnlocked` in `assets/index.android.bundle` | Overwrites the function body to return true |

## Anchors

### `isPlusUnlocked` Hermes gate

- Artifact: `assets/index.android.bundle`, Hermes bytecode (HBC)
- Magic/version: `0x1f1903c103bc1fc6`, HBC v98
- Selector: exact Hermes function name string `isPlusUnlocked` resolved from the HBC string table
- Header: checks the 128-byte file header, function/string table offsets, and file length before editing; requires HBC v98
- Observed original behavior: on the GitHub-release APK, function index 11206 had offset `12958071`, bytecode size `4`, body `95 00 76 00` (`LoadConstTrue r0; Ret r0` — already unlocked). These offsets are observations for this version, not selectors.
- Patch effect: overwrites the first 4 bytecode bytes with `95 00 76 00`, then recomputes the 20-byte footer SHA-1 over `[0, fileLength - 20)`.
- Why stable: matches the function name string rather than a byte offset; parses the HBC tables at patch time.
- Drift symptoms: `Unsupported Hermes bytecode version ...` if HBC format changes; `Could not find Hermes function isPlusUnlocked.` if the function is renamed or removed; `Hermes function isPlusUnlocked is too small to patch.` if the body shrinks.
- Dead ends: none recorded.
- Re-verify: run `unzip -p app.apk assets/index.android.bundle > tmp/bundle.hbc`, check magic/version, parse function names for `isPlusUnlocked`, confirm body bytes, then build/apply and re-extract the patched bundle.

## Verification matrix

| Version | Static | Packaging | Runtime | Notes |
|---|---|---|---|---|
| `1.25.1` | pass (function and HBC v98 confirmed in decompiled/extracted bundle) | unverified | unverified | GitHub-release APK already returns true at the gate; need a gated build to observe an A/B runtime change. |
