# ADR-0002: Artifact and variant identity

Status: Proposed
Date: 2026-11-27
Contract: insights contract v1 §IDENTITY, §OBSERVATION, §SERIALIZATION/IO
Protected settings and deployment approval remain separate.

## Context

A supported target is identified in compiled metadata by package name and
version name, with version codes declared per SDK where known. That is enough to
select a patch, but not enough to describe research evidence:

- The same version name can be delivered as different split sets or rebuilt
  artifacts.
- Historical versions may be known by name but have no recoverable artifact.
- APK signing certificates change across re-signing, and a signer digest is not
  an artifact digest.
- Guessing a missing digest or version code would turn an unknown into a false
  factual claim.

The adopted contract requires exact package and version identification, distinct
artifact and signer digests, an explicit unresolved list, and deterministic
version-to-path mapping. Original-app observations use original, unpatched
artifacts only. Patched, rebuilt or re-signed outputs never inherit original
identity; sanitized patch-verification evidence may describe an output
separately as specified in ADR-0006.

## Decision

Artifact identity follows the adopted contract's `ArtifactIdentity` shape. Every
component is either exact or explicitly unknown; nothing is inferred from a
filename, a neighboring version, or a signing identity.

| Field            | Type              | Rule                                                                                                                                                  |
| ---------------- | ----------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------- |
| `packageName`    | string            | Exact Android package name as observed and as declared in compiled metadata. Never normalized or aliased.                                             |
| `versionName`    | string            | Exact observed version name. Never trimmed, reformatted, or derived from a version code.                                                              |
| `versionCode`    | integer or `null` | The declared/observed integer when known. `null` when unknown; never estimated from another SDK or version.                                           |
| `variant`        | string or `null`  | Optional human-readable label. Descriptive only; it does not establish variant equivalence.                                                           |
| `splitSet`       | array or `null`   | Required v1 field: complete acquired APK membership, or `null` when membership is unknown; wire format below.                                         |
| `artifactDigest` | string or `null`  | Lowercase SHA-256 (64 hex characters) of the original, unpatched artifact as acquired. `null` when unknown.                                           |
| `signerDigest`   | string or `null`  | Lowercase SHA-256 (64 hex characters) identifying the signing certificate. Distinct from `artifactDigest`.                                            |
| `unresolved`     | string array      | Required sorted unique JSON Pointers, relative to this identity object, for each unknown component, including `/splitSet` or individual split fields. |

`artifactDigest` and `signerDigest` are never computed from each other, compared
as if interchangeable, or used as a substitute for the other. A matching signer
does not prove the same artifact; matching bytes do not prove the same signer.

An original artifact identity is never the patched result or a locally rebuilt
derivative. A re-signed or rebuilt derivative cannot inherit the original's
identity or establish original-app observations; separately identified output
digests may be used only for sanitized patch verification (ADR-0006).

### Variant

A variant specification consists of the exact split set and the artifact digest,
with every unknown component recorded explicitly. A container digest alone is
not a complete variant specification.

- `splitSet` is required even when unknown. `null` means membership is unknown;
  otherwise it is a nonempty array of objects with exactly `kind`, `name`, and
  `sha256`. `kind` is `base` or `split`. Exactly one entry is `base`, whose
  `name` must be `null`; each `split` has its exact manifest split name as a
  nonempty string, or `null` if unknown. `sha256` is the lowercase 64-hex
  SHA-256 of that individual original APK's exact bytes, or `null` if unknown.
  Base `name: null` is structural, not an unknown.
- A single APK is represented by one `base` entry, not an empty array. If the
  acquired artifact itself is that APK, its base `sha256` and `artifactDigest`
  must agree when both are known. A container digest hashes container bytes,
  not the base or the split set.
- Sort base first, then splits by name in ascending UTF-8 byte order with null
  names after known names; ties sort by `sha256` in ascending ASCII order with
  null last. Known split names must be unique. Multiple unknown-name entries
  are permitted and remain distinct array positions, including identical null
  entries. This ordering is canonical and does not imply identity equivalence.
- When `splitSet` is null, `unresolved` contains `/splitSet`. Otherwise each
  unknown split name or digest is listed by its canonical array index, such as
  `/splitSet/1/name` or `/splitSet/0/sha256`. All other unknown identity
  fields use their own JSON Pointer, such as `/artifactDigest`. Do not list a
  base name's required null. Membership is never inferred from filenames,
  directory names, or a neighboring version.
- Two artifacts are the same variant only when `artifactDigest` and every
  split name and digest are known and their complete `splitSet` arrays and
  `artifactDigest` values match. Unknown membership or components never prove
  equivalence. The descriptive `variant` label is not an identity key.
- `splitSet` is part of the adopted v1 required shape, not a later optional
  additive field; any subsequent change follows the versioning policy.
- Signing identity is recorded separately by `signerDigest`; a signer difference
  does not create a new variant when the split set and artifact digest match, and
  a matching signer does not collapse split variants.

Two artifacts with different digests are different variants even if both report
the same version code.

### Unknown historical identities

Unknown components stay `null`; they are never filled with a plausible value.

Each version-level `observations.json` has a required `versionCode` field,
integer or `null`, separate from `ArtifactIdentity.versionCode`. It may record
a code supported by immutable documentation evidence referenced in the file's
observations, even when `artifact: null`; `null` means unknown. A documented
code is a version-level statement, not proof that an artifact was acquired,
inspected, or verified, and must not fill or replace an artifact's independently
established code or other identity fields. Never infer it from a version name,
another version, or an unverified artifact.

- A version-level record may carry `artifact: null` as an unresolved placeholder
  when no artifact was recovered. Such a record may claim only `presence`
  `documented` or `unknown`, per the adopted contract. It cannot claim
  `static-detected`, `runtime-observed`, or `not-detected-in-scope`.
- A placeholder is not evidence of an artifact's contents, variant, or signer.
  Artifact-verified records are separate records with a non-null
  `artifactDigest`.
- `unresolved` lists every unknown component within a non-null
  `ArtifactIdentity`; an empty list asserts that every listed component is
  known. `artifact: null` is itself the explicit marker for a wholly unresolved
  artifact identity and replaces the `ArtifactIdentity` object.

### Version directory mapping

Observation files live at
`insights/apps/<packageName>/<versionSlug>/observations.json`.

Before normalization, reject an empty or whitespace-only `versionName`, one
longer than 200 UTF-16 code units, or any path component exactly `.` or `..`
when splitting on either `/` or `\`. Thus `../x`, `x\..\y`, and `.` are
invalid; separators in other names are not themselves traversal components.
Do not percent-decode the input.

For an accepted exact `versionName`, derive `versionSlug`:

1. Replace every character outside `[A-Za-z0-9._~-]` with `-`.
2. Collapse consecutive `-` characters to one.
3. Trim leading and trailing `-` characters.
4. Replace an empty result with `unknown`.
5. Reject a resulting `.` or `..`.
6. If the result is exactly `coverage.json` or `coverage-candidates.json`,
   prefix it with `~`; these names are reserved for package-level files.

This escape is part of v1 before public release, not a migration. Existing
historical seed version slugs are unchanged. An actual version name that maps
to an escaped result, such as `~coverage.json`, still collides with
`coverage.json`; reject the collision rather than merging or choosing another
encoding.

The output must be a single nonempty path component with no `/` or `\`, must
resolve inside the package directory, and must not collide with the slug of a
different exact `versionName`. Collision detection covers all existing versions
of the package, including historical directories; a collision is never merged
or overwritten. For example, `a/b` maps to `a-b`, while `../x` is rejected
before normalization.

Normalization is lossy. The slug is only a path encoding; it is never reversed to
recover a `versionName`, never used as identity, and never treated as evidence
that two version names are equivalent. The `versionName` inside the record
remains authoritative. For example, `2.3.2 (beta)` maps to `2.3.2-beta`.

Coverage records are version-independent and live at
`insights/apps/<packageName>/coverage.json`; they reference `versionName`, not a
directory slug.

## Consequences

- Two builds of the same declared version cannot be conflated in research: a
  different split set or digest is a different variant.
- A re-signed, patched, or rebuilt derivative is a separate artifact with its
  own digest fields; it never inherits the original artifact's identity, even
  when a signer digest matches.
- Historical gaps remain visible as `null` plus `unresolved` entries instead of
  being backfilled by inference.
- Directory names are deterministic and safe, and a normalization collision
  fails validation rather than silently overwriting evidence.
- Consumers must handle `null` identity components and must not treat a
  version-level placeholder as an inspected artifact.
