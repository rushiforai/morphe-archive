# ADR-0003: Patch coverage identity

Status: Proposed
Date: 2026-11-27
Contract: insights contract v1 §IDENTITY, §COVERAGE, §CLOSED ENUMS
Protected settings and deployment approval remain separate.

## Context

Observations describe what exists in an app. Coverage describes what a
particular patch configuration addresses, how completely, and how well that
claim was verified. These are different claims and must not be merged. A patch
can target an SDK without being verified on a device; a verified patch
application does not prove network silence; an option can be removed without
removing the SDK it controlled.

Coverage must also stay stable across releases and renames. A record that cites
a mutable label, a branch, or the latest bundle would silently change meaning
when the patch bundle moves.

## Decision

Coverage records bind to an exact compiled patch identity and reviewed source.

### Identity binding

The identity is `(packageName, patchId, metadataSha256, channel)`, with
`bundleVersion` checked against that exact metadata snapshot. Multiple
option-specific records may share this identity. `packageName` is the exact
target package; `patchId` is the exact case-sensitive compiled user-facing
`name`. Resolve the pair against entries whose compatibility declares that
package. Exactly one entry must match: zero or multiple matches fail closed,
even if their options happen to match. Names shared across different packages
are not collisions. No array index, source path, or fuzzy match substitutes.
`metadataSha256` is lowercase SHA-256 of the exact post-prepare metadata bytes,
bound to the published bundle and channel under ADR-0005.

`historicalAliases` are exact former names, scoped to the same package and
independently supported by pinned snapshots and evidence. They never change the
identity join or resolve an ambiguity.

Record IDs are `cov-<pkgSlug>-<seq3>` per package coverage file. Sequence
numbers are zero-padded to at least three digits, strictly increasing, and
never reused; `pkgSlug` is defined in architecture.md.

### Unresolved documented coverage candidates

`insights/apps/<packageName>/coverage-candidates.json` holds documentation-only
claims when published asset or source binding facts remain unknown, without
weakening the fully bound `coverage.json` contract. The envelope is
`{documentType: "coverage-candidates", schemaVersion: 1, packageName,
candidates: [...]}`. Each candidate requires `{id, packageName, targetVersion,
patchId, optionPredicate, category, coverage, verification, scopeNote, evidence,
author, recordedAt, bundleVersion, channel, metadataSha256, sourceRevision,
closureFingerprint, supersedes}`. Its package must equal the envelope package;
`id` is `cand-<pkgSlug>-<seq3>`, allocated per package and never reused.
`patchId` and `targetVersion` are exact documented strings. `optionPredicate`
is null for the default configuration or an array of `{key, value}` with
Boolean or string values; documentation must support the option and value.
`verification` is `documented` or `unknown`. Evidence is a nonempty array of
immutable Git documentation or history refs. The five binding fields
`bundleVersion`, `channel`, `metadataSha256`, `sourceRevision`, and
`closureFingerprint` are required and individually nullable; `null` means
unknown, never guessed. `supersedes` references only candidate IDs in the same
package and preserves the append-only history.

Candidates are immutable and append-only, not review decisions or accepted
coverage. They cannot establish published support, enter a public coverage
view, or be carried forward. When full release and source bindings are
established, append a separate fully bound coverage record with independently
accepted source and claim decisions under this ADR and ADR-0005; retain the
candidate and its evidence unchanged.

### Source binding

Each record binds `sourceRevision` (full 40-hex Git commit for the source used
to build the bundle), `closureManifest` (sorted unique repository-relative
paths with lowercase SHA-256 of exact Git blob bytes at that revision), and
`closureFingerprint`. The manifest includes the patch implementation, transitive
shared patch and extension sources, build scripts, lockfiles, toolchain inputs,
and other tracked inputs affecting the build or behavior. Dynamic or uncertain
dependencies require conservative inclusion; an unresolved dependency fails
closed. Independent source review must explicitly assess completeness against
the build and dependencies, not merely accept the supplied list.

The fingerprint is SHA-256 of UTF-8 RFC 8785 canonical JSON of the manifest
array (objects have `path` and `sha256`); path order is ascending UTF-8 byte
order. It is independent of observation and claim fingerprints. External
build inputs must be pinned and represented by a tracked lockfile containing
their immutable digests; otherwise source binding fails. Retaining a claim for
its original release does not rebind it when unrelated repository files change.
For display against a different published release, an accepted target source
binding and target-bound carry-forward are required even if the closure is
unchanged; a changed source revision or closure additionally requires explicit
reviewed no-impact rationale under ADR-0005.

### Option predicates and applicability

- `optionPredicate: null` means the patch's default configuration as declared in
  compiled metadata.
- A non-null `optionPredicate` is a nonempty AND-ed array of unique
  `{ "key", "value" }` pairs, sorted by exact key in UTF-8 byte order. `key` is
  the exact compiled option key. Map the compiled `type` explicitly:
  `kotlin.Boolean` accepts only JSON `true` or `false`; `kotlin.String`
  accepts only a JSON string. All other compiled types are unsupported and
  fail closed; no coercion, including from strings to Booleans, is permitted.
  If `values` is `null`, any value of the mapped type is allowed. If `values`
  is a non-null list, the selected value must equal an element in JSON type and
  value (strings compare exactly, without normalization). An empty list
  permits no selected values; malformed or differently typed members fail
  validation. A null predicate remains the default configuration, not a
  selected null value.
- `appliesToVersions` is either `"all-declared"` (the bound package's targets
  in the bound snapshot) or a sorted unique list of exact `versionName` values.
  Explicit entries must be declared for this patch and package in that exact
  snapshot, including for historical releases. Later metadata cannot alter the
  meaning of the record.

### Coverage, verification, and scope

The following are separate fields and carry separate meanings:

| Field                  | Meaning                                                                                                                                                                                             |
| ---------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `coverage`             | `targeted`, `partial`, `not-addressed`, or `unknown`: the addressed surface relative to the claim.                                                                                                  |
| `targetedCategories`   | Category enum values (`analytics`, `diagnostics`, `advertising`, `attribution`, `identifiers`, `marketing`, `consent`, `integrity`, `other`).                                                       |
| `verification`         | `documented`, `application-tested`, `scoped-behavior-tested`, or `unknown`: evidence depth only.                                                                                                    |
| `scopeNote`            | At most 500 characters describing what was examined and what was not.                                                                                                                               |
| `mitigationClaimScope` | At most 500 characters describing the bounded behavior the patch configuration is claimed to affect. It is never a guarantee of network silence, absence of traffic, or absence of future behavior. |

`coverage: targeted` does not mean `verification: application-tested`, and
neither means that no other SDK or data flow exists in the app. A category such
as `integrity` or `consent` records an inventory classification; it is not
evidence of malicious intent.

### Review and decision events

Each immutable record has an author and `scopeFingerprint`. Coverage and
observation files each contain an append-only `decisions` array. An event is
`{id, recordId, scopeFingerprint, disposition, reviewer, decidedAt,
previousDecision}`. `disposition` is `accepted` or `rejected`; no event means
pending. The reviewer is a named person independent of the record author,
`decidedAt` is an ISO 8601 UTC timestamp, and `previousDecision` is the prior
event ID for that record or `null`. `id` is lowercase SHA-256 of UTF-8 RFC 8785
canonical JSON of all other event fields. The event chain must be linear,
complete, and unbranched; the last event determines the decision. A new event
may reverse a prior decision without changing the record. No timestamps or IDs
are used to choose between branches; invalid chains fail closed.

The coverage `scopeFingerprint` is SHA-256 of UTF-8 RFC 8785 canonical JSON of
an object containing exactly `packageName`, `patchId`, `metadataSha256`,
`bundleVersion`, `channel`, `sourceRevision`, `closureFingerprint`,
`optionPredicate`, `appliesToVersions`, `coverage`, `targetedCategories`,
`verification`, `scopeNote`, `mitigationClaimScope`, and `evidence`. Fields
must be explicit, including nulls; set-like arrays are unique and sorted by
their canonical JSON UTF-8 bytes, except predicates use key order above.
Evidence refs include all their typed fields. No text normalization is applied.
Changing any bound field requires a new record and decision, not a review
mutation. ADR-0004 defines the observation fingerprint and effective view.

Patch source acceptance is separate from record acceptance. Each package
`coverage.json` contains `sourceBindings` objects
`{sourceRevision, closureManifest, closureFingerprint, author}` and a
`sourceDecisions` array of events. A source event uses the same format and
chain, with `recordId` equal to `source:<sourceRevision>:<closureFingerprint>`,
and `scopeFingerprint` equal to the closure fingerprint. Exactly one binding
must match that pair; its reviewer must be independent of its author. Acceptance
attests manifest completeness. Both an accepted source decision and accepted
coverage decision are required for publication.

### Revision and supersession

A same-channel revision appends a record with `predecessor` set and sets the
predecessor's `supersededBy` once in the same commit. Claim fields and events
remain immutable. The reverse pointer is the sole set-once mutation, validated
against the base revision. Effective views follow accepted successors only;
pending or rejected successors never suppress an accepted predecessor.
Cross-channel derivation uses `promotedFrom`, not `predecessor` (ADR-0005).

### Removed option versus removed SDK

These are distinct events:

- A patch option removed in a later bundle: the old record remains valid for its
  `bundleVersion` and predicate. A new record at the new bundle documents the
  surviving predicate and scope. This is not evidence that the underlying SDK
  disappeared, was removed, or was absent; only the patch's configurable surface
  changed.
- An SDK or category no longer addressed by the patch: append a coverage
  revision with the updated `targetedCategories` and scope. Never delete the old
  record.
- A patch removed entirely from compiled metadata: retain its observations and
  coverage as historical availability. Do not reinterpret removal as
  `not-detected-in-scope`.

### Historical availability

Old app versions, old coverage revisions, and old patch identities remain in
`insights/apps/` and `insights/historical/`. Dropping current support does not
authorize removing records. `supersededBy` expresses a correction or newer
claim, not deletion.

## Consequences

- Coverage claims are reproducible against the exact compiled bundle and
  channel that produced them.
- A patch rename is traceable without rewriting history or merging unrelated
  patch identities.
- Default versus option-specific behavior is explicit, so a general "tracking
  blocked" claim cannot silently stand in for a non-default configuration.
- Review decisions cannot drift away from the claim they approved: changing the
  claim invalidates the fingerprint and requires a new decision.
- Historical availability and support removal remain visible instead of being
  collapsed into a current-state boolean.
