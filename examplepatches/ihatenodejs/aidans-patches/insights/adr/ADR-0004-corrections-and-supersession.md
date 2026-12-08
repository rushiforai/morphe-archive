# ADR-0004: Corrections and supersession

Status: Proposed
Date: 2026-11-27
Contract: insights contract v1 §OBSERVATION, §COVERAGE, §SERIALIZATION/IO
Protected settings and deployment approval remain separate.

## Context

Research mistakes are normal: an evidence ref may point to the wrong commit, a
presence claim may have been over-broad, or a later artifact may disprove an
earlier reading. Editing the original record in place destroys the audit trail
and makes a reviewed decision indistinguishable from an unreviewed rewrite.
The adopted contract therefore defines observations as append-only and requires
corrections to be new entries with `supersedes`.

## Decision

Observations are immutable and append-only. Coverage claims are immutable except
for the single `supersededBy` link defined in ADR-0003. Historical evidence
snapshots are additive.

### Observation rules

1. An observation's `id`, `recordedAt`, `claim`, `evidence`, and identity fields
   never change after the record is committed.
2. A correction is a new observation appended with a `recordedAt` equal to or
   later than the record it supersedes. Its `supersedes` array lists the
   observation IDs it replaces.
3. The superseded record is not edited, deleted, or marked in place. An accepted
   correction hides its accepted ancestors in the effective observation view;
   pending or rejected corrections do not hide accepted observations.
4. `supersedes` may reference only existing observation IDs in the same
   `packageName` and `<versionSlug>` file. Dangling, self, and cyclic references
   fail validation.
5. Multiple corrections may reference an ancestor, and one correction may
   replace several earlier claims. If an accepted ancestor has more than one
   distinct accepted terminal descendant, the effective graph is conflicted and
   publication fails closed, not resolved by ID or timestamp. Reconciliation
   appends one reviewed observation superseding all conflicting terminals;
   publication resumes only when it is accepted. Rejection alone may also
   remove a branch from the accepted graph through a new decision event.
6. Observation IDs use the package and version slugs and a sequence zero-padded
   to at least three digits, allocated at append time and never reused.

A correction that changes identity must restate the identity in the new record;
the old record's identity is not rewritten.

### Observation provenance and scope

Plan 02 requires every observation to carry provenance beyond the contract v1
identity, claim, and evidence fields:

- **Analysis scope.** What was examined and what was not: artifact static
  analysis, runtime observation, documentation, or a bounded combination. The
  scope bounds the claim; evidence from one scope never proves a broader one.
- **Confidence rationale.** Why the cited evidence supports the claim, including
  known limitations and plausible alternative interpretations. Confidence is a
  reasoned explanation, not a numeric privacy score.
- **Tool and catalog revision.** The exact tool version and registry/catalog
  revision used to produce or classify the evidence, so the result can be
  reproduced.
- **Provenance timestamps.** When the evidence was observed or collected and when
  the record was authored. `recordedAt` remains the record timestamp; it is not
  a substitute for the time of observation.
- **Party classification.** Whether a mechanism is first-party or third-party for
  this specific app and version is an observation-level classification. It is not
  inherited from, or projected onto, the implementation registry's global
  `ownership` field.

These fields are required by the contract schema. Unknown provenance is
represented explicitly where the schema permits; it is never omitted, silently
defaulted, or promoted by a schema default. A corrected observation restates its
scope and rationale; it does not inherit them by reference.

### Observation review

Each observation has an `author` and `scopeFingerprint`. Compute the
fingerprint as lowercase SHA-256 of UTF-8 RFC 8785 canonical JSON of the entire
observation object except `scopeFingerprint` itself; include the ID, author,
identity, claim, provenance, evidence, and `supersedes`. Arrays retain their
contract-defined canonical ordering. This is independent of source and coverage
fingerprints. Append named, dated decision events in the observation file using
the event format and independent-review rules in ADR-0003. No event means
pending. The derived public view joins each observation to its last valid event,
includes only accepted observations, and applies the conflict rule above.
Reviewing coverage, its source, a merge, or an automated result never accepts an
observation.

### Version-level placeholders

A record with `artifact: null` is a version-level unresolved placeholder. It
exists only to document that a version is known while its artifact identity is
not. It may claim only:

- `presence: documented` (the version or component is documented by an
  immutable source), or
- `presence: unknown`.

It may not claim `static-detected`, `runtime-observed`, or
`not-detected-in-scope`, and it never counts as artifact-verified for variant
comparison. When an artifact is later recovered, append an artifact-bearing
observation with a digest; do not mutate the placeholder into one.

### Coverage corrections

Coverage records are append-only in content. A revised same-channel claim has a
`predecessor` and sets that predecessor's `supersededBy` once in the same
commit. Compare with the base revision: the pointer must previously be null,
both directions must agree, channels must match, and all other pre-existing
fields and events must be unchanged. This set-once pointer is the one exception
to immutable committed records. Each predecessor has at most one successor;
cycles and cross-channel predecessor links fail validation.

Resolve each channel independently. Starting at an accepted record, only an
accepted successor replaces it; a pending or rejected successor does not hide
the accepted predecessor. An accepted descendant can replace an accepted
ancestor even if an intermediate successor is pending or rejected. If a
decision is later reversed, recompute the accepted view; records and historical
decisions remain visible for audit. Cross-channel `promotedFrom` links do not
supersede anything.

### Historical snapshots

`insights/historical/` holds additive documentation-only evidence snapshots.
Release metadata snapshots are separately retained with the immutable release
binding in ADR-0005 and may be stored outside Git if retrievable by digest.
Corrections append snapshots or evidence refs; earlier bytes are never rewritten.

### Write procedure

1. Add the new record with the next unused ID and current date.
2. Include immutable evidence refs and restate provenance (ADR-0006).
3. Set observation `supersedes` or coverage `predecessor` as appropriate.
4. Set the predecessor's `supersededBy` only for coverage in the same commit.
5. Append independent decision events as reviews occur; no event means pending.
6. Canonicalize and validate, failing closed on unresolved accepted conflicts.

## Consequences

- The full research history remains available for audit, including superseded
  and rejected claims.
- Corrections are reviewable as normal additions instead of hidden edits.
- Consumers must resolve supersession to get an effective view; the validators
  and future dataset layer own that resolution, not each UI.
- The dataset grows monotonically. Retention is a storage concern, not a reason
  to delete records.
- A malformed supersession graph fails the dataset rather than silently hiding
  evidence.
