# Drops 39.23: Premium Without Ads

Port of the 39.18 raw-resource patch to the 39.23 Hermes bundle. 39.18/code
110391800 support is unchanged and its patched output is byte-identical to the
previously verified build. Static validation passed locally; the user
confirmed the patched 39.23 build on-device, so 39.23 is promoted to stable.

## Supported Input

- Package: `com.languagedrops.drops.international`.
- Version: `39.23`, version code `110392301`, minimum Android API 26.
- Hermes bytecode: version 98, 69,113 functions.
- Clean Hermes asset SHA-256:
  `a21a6a0cae6f0bbc4f645a533f77f10f874549b58fd25d2add67d44514f3acc9`.
- Supplied APKM SHA-256:
  `e4c1fa8208b2d2f7bd753dca7d1be831b121edbecf5a6887fcdb14f0f4522f96`.
- Merged with APKEditor 1.4.9 into
  `analysis/drops/original-39.23-merged.apk`, SHA-256
  `6b9a0aecfdfbeb9bea9dc569fcf149d21a0451e7579013e79d105a809f291c83`.

Package/version/code and the complete asset digest are checked before writing.
An altered asset is rejected even if its application version is identical.

## Changes

Same five mutations as 39.18, re-derived for Hermes 98:

| Existing gate/selector | Function ID | Change |
| --- | ---: | --- |
| `shouldDisplayAllWordsInWordCollection` | 35068 | Default false branch becomes true |
| `isPremiumExperienceEnforced` | 35069 | Default false branch becomes true |
| `isAdDisabled` | 35075 | Returns true |
| `getHasUserPaid` | 16922 | Returns true |
| `getHasUserUsedTopUps` | 16923 | Returns true |

Hermes 98 differences handled by the generalized patch:

- Small function headers are 12 bytes (was 16); the declared body size is a
  14-bit field (was 15).
- `LoadConstTrue` is `0x95`, `LoadConstFalse` is `0x96`, `Ret` is `0x76`
  (was `0x78`/`0x79`/`0x5C`).
- `getHasUserPaid` and `getHasUserUsedTopUps` overflow their small headers;
  their offsets and sizes live in large headers
  (`(functionName << 24) | smallOffset`, size at `+12`). The size update writes
  the standalone large-header field; small-header bit packing is untouched.
- The gates shrank to 607 bytes with a generator state machine appended, but
  keep the same comparison-chain shape: listed application types jump to the
  default `LoadConstFalse; Ret` block at `+0x25b`, which is the only flipped
  byte per gate. One layout difference from 39.18: the fall-through after the
  chain returns `undefined` instead of true, and `global_eagle` has its own
  true block. The supported international build (`int`) takes the default
  branch, so flipping it reproduces the 39.18 behavior for this app.

The three dedicated selectors get a four-byte `LoadConstTrue; Ret` body and an
updated function length, as in 39.18. The Hermes SHA-1 footer is recomputed;
the compiler's source hash is retained. The explicit asset timestamp marker
and its failure check are preserved.

## Local Validation

Build the MPP using `buildAndroid`, apply with Desktop 2.6.3:

```sh
"$JAVA_HOME/bin/java" -jar tools/morphe-desktop-2.6.3-all.jar patch \
  -p patches/build/libs/patches-VERSION.mpp \
  --out artifacts/port-39.23/drops-39.23-patched.apk \
  --result-file artifacts/port-39.23/result.json \
  --temporary-files-path artifacts/port-39.23/tmp \
  analysis/drops/original-39.23-merged.apk

python3 scripts/check_drops_patch.py \
  analysis/drops/original-39.23-merged.apk artifacts/port-39.23/drops-39.23-patched.apk
```

Results:

- The generalized `scripts/check_drops_patch.py` verifies the complete
  expected asset, unchanged neighboring code and headers, the recomputed
  checksum, and byte-identical remaining payloads for both builds. 39.18
  output SHA-256 is unchanged
  (`bfec4f514e8847482907465b2a1eb373c68b60cf843758975325fd80f323c943`);
  39.23 output SHA-256 is
  `b5d4f89e5f5d866d1f83e71ddc7e260908973ba0b580d26ad9679fa940834da9`.
- All other 39.23 APK payloads are byte-identical, including the five DEX
  files, 144 native libraries, manifest, and resources.
- Android `apksigner` verification passes (v2, local Morphe key).
- A 39.0 input is rejected by the version guard under `--force`; an altered
  same-version asset is rejected by the digest check before any write.
- `scripts/CheckDropsManagerRebuild.java` (generalized to accept both output
  digests) passes for 39.23 and 39.18: the timestamp marker advances and the
  mutation survives the deterministic same-tick Manager-style rebuild.

## Remaining Verification

Device confirmation 2026-12-09: the user tested the patched 39.23 build
successfully (same expected behavior as 39.18: golden Drop indicator, no
Premium tab, no interstitials). The selectors do not create a purchase or
grant server entitlements.
