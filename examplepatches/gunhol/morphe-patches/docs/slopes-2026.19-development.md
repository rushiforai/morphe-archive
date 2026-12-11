# Slopes unlock premium (2026.16 / 2026.19)

Local premium patch for `com.consumedbycode.slopes`. Ported from the structural
fingerprints in rushiforai/morphe-patches (slopes/premium), adapted to this
repository's patch API. Device-validated on 2026.19 and stable since v1.5.0.

## Inputs

Clean APKM mirrors, preserved in the project root, never committed.

- 2026.16: `com.consumedbycode.slopes_2026.16-2821_...apkm`
  SHA-256 `a7ca5fe226b81baf208538927250fae581745882f6bfcb901d8a6b09325c1f14`
  base.apk `e734c0f4fe048b052fae2cb7e926b8037b959a44fb6fc0565b4f826531f9c975`
- 2026.19: `com.consumedbycode.slopes_2026.19-3662_...apkm`
  SHA-256 `94e851604fd007680e3f8867c358cf9918817c99eb33d1eb004a13d0a90b4b76`
  base.apk `969ddf5b9bf14b931ecf7215bb77a163476091f585694ccb9d7379d5e071d4bb`

Binary manifest (authoritative): package `com.consumedbycode.slopes`,
2026.16 = code 2821, 2026.19 = code 3662, minSdk 26 (Android 8.0+).

## Gate analysis

Pass/membership status lives in one obfuscated controller class:

- 2026.16: `Li3/d;` — `i()Ljava/time/Instant;`, `j()Z`, `h()Z`
- 2026.19: `Lr3/d;` — `h()Ljava/time/Instant;`, `i()Z`, `g()Z`

Same logic, renamed between builds. The expiration getter has a debug path
(`Instant.now().plusSeconds(5184000)`) and a real path reading
`AccountPurchases.passRangeExpiration`. The active-pass gate compares the
expiration against `Instant.now()` via `isAfter`. The has-any-pass gate reads
an `AccountPurchases` `List` field (`transfers`) and iterates `UnusedPass`
checking a boolean field (`transferable`).

`AccountPurchases` (`...slopes.data`) and `UnusedPass` (`...slopes.vo`) keep
their class names under R8 because Moshi adapters reference them by string, so
they are stable fingerprint anchors. Field names are obfuscated; match on
definingClass + type only.

## Patch

`patches/src/main/kotlin/app/slopes/patches/PremiumPatch.kt`

- Expiration getter: prepend `Instant.now().plusSeconds(2_000_000_000)` and
  return it (~63 years out). Both supported builds declare `.locals 3`, so
  registers v0–v2 are safe.
- Both boolean gates: prepend `const/4 v0, 0x1; return v0`.
- Fingerprints are ordered instruction filters on the stable anchors; each is
  required to match exactly once (`matchAll(1..1)`), verified unique in both
  builds with and without a same-class constraint. Package/version/code guard
  rejects other inputs.

## Validation (2026-12-04, static only)

- `buildAndroid` bundle applied with Desktop 2.1.1, `--bytecode-mode FULL`.
- 2026.19: 1 of 15893 classes changed; `scripts/check_slopes_patch.py` PASS.
- 2026.16: 1 of 18260 classes changed; check PASS.
- Wrong package (Parcels 3.0.11): no patches applied.
- Both outputs verify with apksigner (Morphe test signer).
- Release asset v1.5.0-dev.1 verified: manifest, tag, digest, MPP metadata,
  and application to clean 2026.19 input all pass.
- Device confirmation 2026-12-04: premium status recognized on patched
  2026.19. Both targets promoted to stable (v1.5.0).
