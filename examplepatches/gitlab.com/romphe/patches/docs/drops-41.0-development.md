# Drops 41.0: Premium Without Ads

Port of the raw-resource Hermes patch to the 41.0 Hermes bundle.
`39.18`/code `110391800` and `39.23`/code `110392301` support is unchanged.

## Supported Input

- Package: `com.languagedrops.drops.international`.
- Version: `41.0`, version code `110410000`, minimum Android API 26, target
  SDK 36.
- Hermes bytecode: version 98, 69,147 functions.
- Clean Hermes asset (`assets/index.android.bundle`) SHA-256:
  `3b3809e7e87948af601d72407769b799345788beb287660481d241fa5f18fdb5`.
- Clean APKM SHA-256:
  `ce6c3e82aaf1ff3c423f1e9171f03107360af3676b48edfb1c1f37e8d5146644`.
- Extracted `base.apk` SHA-256:
  `5dc0694f1b5c86b1a74aa18cfe67ef20701a6ae2bcdd8d5ef70a4dd8ac2b601e`.
- Merged with APKEditor 1.4.9 (`m -validate-modules`) SHA-256:
  `daf51ca1da8e4689b639dc69c98ee06bc5e39d48e41dcb0978d4366566bba956`.

Package/version/code and the complete asset digest are checked before writing.
An altered asset is rejected even if its application version is identical.

## Changes

Same five mutations as 39.18 and 39.23, re-derived for 41.0 (Hermes 98):

| Existing gate/selector | Function ID | Offset | Size | Change |
| --- | ---: | ---: | ---: | --- |
| `shouldDisplayAllWordsInWordCollection` | 35073 | `0x12BAE30` | 607 | Default false branch at `+0x25b` becomes true |
| `isPremiumExperienceEnforced` | 35074 | `0x12BB08F` | 607 | Default false branch at `+0x25b` becomes true |
| `isAdDisabled` | 35080 | `0x12BB7DB` | 19 | Returns true (declared size -> 4) |
| `getHasUserPaid` | 16923 | `0x102A9AC` | 30 | Returns true (large header size -> 4) |
| `getHasUserUsedTopUps` | 16924 | `0x102A9CA` | 73 | Returns true (large header size -> 4) |

## Local Validation

- `./gradlew buildAndroid generatePatchesList --no-daemon` builds
  `patches/build/libs/patches-1.3.0.mpp` (with `classes.dex` and
  `Patcher-Version: 2.9.1`) and updates `patches-list.json`.
- Morphe Desktop 2.8.0 applies `Drops premium without ads` to
  the clean merged `41.0` input.
- `scripts/check_drops_patch.py` PASS: five gates/selectors patched, all other
  payloads unchanged (5 DEX, 144 native libraries), valid Hermes checksum,
  output Hermes SHA-256
  `8463c6426dc75a4560dd06a5bdad072c0a81ab4cde806f7c5b758437371e460f`.
- `scripts/CheckDropsManagerRebuild.java` PASS (`Coarse timestamp simulation:
  explicitly advanced=true`, output Hermes SHA-256 matches).
- Android `apksigner verify --verbose` passes (v2 scheme, 1 signer).
- Altered-asset negative test (1-byte flip in `assets/index.android.bundle`)
  is rejected by the digest check (`Unsupported Drops Hermes asset`).
- `1.3.0-dev.1` was user-validated on device via Morphe Manager before
  promotion to stable `1.3.0`.

## Limits

The selectors do not create a purchase or grant server entitlements.
