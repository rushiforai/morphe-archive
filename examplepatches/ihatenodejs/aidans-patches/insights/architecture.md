# Insights subsystem architecture

This engineering contract describes the Git-tracked insights research dataset.
Schema, registry and local dataset checks exist; metadata applicability, trusted
history comparison and publication enforcement are not established by those
checks. Protected settings and deployment approval remain separate.

The canonical paths are:

```text
insights/schema/                 JSON Schema (draft 2020-12) plus fixtures/{valid,invalid}/
insights/registry/               providers.json, implementations.json, taxonomy.json
insights/apps/<packageName>/     coverage.json, coverage-candidates.json and <versionSlug>/observations.json
insights/historical/             documentation-only evidence snapshots; backfill-manifest.json (generated discovery export)
insights/adr/                    architecture decision records
scripts/insights/                types.ts, ids.ts, validate.ts, canonical.ts, registry.ts, dataset.ts,
                                 historical-types.ts, discovery.ts, backfill.ts, plan.ts,
                                 git-fixtures.ts (test-only synthetic repositories), *.test.ts
```

`historical-types.ts` holds the frozen shared wire types for discovery, the backfill manifest and planning. `discovery.ts`, `backfill.ts` and `plan.ts` perform read-only Git enumeration, manifest construction and deterministic comparison with the accepted ledger; `git-fixtures.ts` builds fixed-date synthetic histories for tests only and is never imported by production modules. `insights/historical/backfill-manifest.json` is a generated deterministic export with committed source references, not a research document and not one of the document kinds in `contract.schema.json`; regenerate it from the discovery command and never hand-edit it.

Compiled patch metadata remains read-only upstream authority for supported
targets (ADR-0001). Git-tracked files under `insights/` are the canonical
research record. Neither this proposal nor a merge implies source or record
acceptance; independent decisions are required under ADR-0003 and ADR-0004.

## Contract

### Identity grammar

The adopted contract defines these identifiers; implementations must not invent
alternates:

| Identifier        | Form                                                           | Rule                                                                                        |
| ----------------- | -------------------------------------------------------------- | ------------------------------------------------------------------------------------------- |
| Provider ID       | `^[a-z][a-z0-9-]*[a-z0-9]$`                                    | Kebab-case; globally unique.                                                                |
| Implementation ID | kebab-case                                                     | Globally unique; each record has a `providerId` or `ownership: first-party`.                |
| Alias             | `{type, value}`                                                | `type` is `provider` or `implementation`; lowercase, trimmed exact match within type.       |
| Observation ID    | `obs-<packageSlug>-<versionSlug>-<seq3>`                       | Per version file; `seq3` is zero-padded to at least three digits and never reused.          |
| Coverage record   | `cov-<pkgSlug>-<seq3>`                                         | Per package coverage file; `seq3` is zero-padded to at least three digits and never reused. |
| Patch identity    | `packageName` + exact `patchId` + metadata SHA-256 + `channel` | Exactly one compiled entry must match within the package (ADR-0003).                        |

`packageSlug` and `pkgSlug` are identical: lowercase the exact ASCII Android
package name, replace each run outside `[a-z0-9]` with `-`, and trim leading
and trailing `-`. Reject empty results and collisions between distinct exact
package names across the dataset; never reverse the slug to infer a package.
Package directory names retain the exact package name and must be valid Android
package identifiers with no separators or traversal. Version directory names
use the `versionSlug` algorithm in ADR-0002: normalized `coverage.json` and
`coverage-candidates.json` are escaped with one leading `~` to reserve the
package-level file paths. Escaped collisions with other exact version names
fail closed. This is part of v1 before public release, not a migration; existing
historical seed slugs are unchanged.

### Registry contract

`insights/registry/` holds global inventory, not app-specific claims.

| File                   | Shape                                                                                                                                                                                                                                                             |
| ---------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `providers.json`       | `{ schemaVersion, providers: [{ id, name, officialLinks, aliases, corporateRelationships: [{ with, kind, evidenceRef, asOf }] }] }`                                                                                                                               |
| `implementations.json` | `{ schemaVersion, implementations: [{ id, providerId, ownership, category, description, aliases, signatureDigests }] }` where `signatureDigests` are signature-catalog references, not APK digests; `providerId: null` is allowed for first-party implementations |
| `taxonomy.json`        | `{ documentType: "taxonomy", schemaVersion, categories, presence, coverage, verification, evidenceKinds }`; each named array contains `{ value, description }` entries.                                                                                           |

- `ownership` is `provider`, `first-party`, or `unknown`; an implementation
  record must either carry a `providerId` or use `ownership: first-party`.
- Registry `ownership` is a global inventory attribute. First-party versus
  third-party classification for a specific app and version belongs in that
  app's observations (ADR-0004); it is never inherited from, or projected onto,
  the implementation entry.
- `signatureDigests` are references into a known implementation signature
  catalog. They are not digests extracted from target APKs and never substitute
  for an artifact's `signerDigest`.
- `category` uses the same category enum as observations.
- Alias lookup requires a namespace (`provider` or `implementation`), lowercase
  and trim, and exact match against IDs, names, and aliases in that namespace.
  Reject collisions between different records within a namespace. The same
  spelling may identify one provider and one implementation; an unqualified
  cross-type lookup must return typed candidates or fail as ambiguous, never
  conflate them. Notes describe context but do not disambiguate lookup.
- `firebase-analytics` may have `app-measurement` as an implementation alias;
  `google-crashlytics` and `firebase-performance` remain distinct.

### Observation provenance

Every observation also records analysis scope, confidence rationale, tool and
catalog revision, provenance timestamps, and app-specific party classification
(ADR-0004). These are required fields, not derived from presence or
coverage. Missing provenance fails validation; it is never filled by a schema
default or inferred from the record author.

Each version's `observations.json` also has a required document-level
`versionCode`, an integer or `null`, independent of any observation's artifact
identity. An integer may be established by pinned documentation evidence;
`null` means unknown. The supporting immutable evidence must be referenced by
the document's observations. A documented code does not establish that an
artifact was acquired, inspected, or verified, and does not fill unknown
artifact identity fields (ADR-0002).

Documented patch or option claims with unknown release or source bindings live
separately in `coverage-candidates.json` (ADR-0003). They preserve explicit
unknowns and evidence, but are not accepted coverage or publication proof.

## Data flow

The diagram describes the intended end-to-end flow; dotted metadata and
publication joins are future work, not claims of current enforcement.

```mermaid
flowchart LR
    subgraph Sources
        K[Kotlin patch declarations<br/>patches/src/main/kotlin]
        P[Compiled patch metadata<br/>patches-list.json]
        D[docs/ reverse-engineering evidence]
        G[Git history]
        A[APK Lab and device evidence<br/>original observations and sanitized patch verification]
    end

    K -->|./gradlew generatePatchesList| P

    subgraph Canonical["insights/ (Git-tracked, canonical)"]
        I[registry · apps · historical · adr]
        S[insights/schema · validation rules]
    end

    D -->|documented evidence refs| I
    G -->|history refs| I
    A -->|digests and bounded observations| I
    P -.->|read-only target authority, never copied| I

    V[scripts/insights<br/>registry.ts · validate.ts · canonical.ts · dataset.ts]
    I --> V
    S --> V
    P -.->|planned read-only snapshot join| V

    V -.->|planned publication-ready view| C1[Site data layer<br/>not implemented]
    V -.->|planned reviewed scope and evidence| C2[Review engine<br/>implemented; unattended runs blocked]
    V -.->|planned fail-closed checks| GATE[CI and publication gate<br/>not implemented]
    C1 --> PUB[Public pages and reports]
    GATE --> PUB
```

The current single-document validator and local dataset checks read authored
data; they do not establish metadata applicability, trusted base/head history,
or publication eligibility. The intended release boundary must also read each
bound immutable snapshot and verify trusted provenance without writing either.
The review engine is intended to propose changes, not commit canonical truth;
the future site must consume only a publication-validated derived view.

## Subsystem boundaries and ownership

| Module                  | Owner               | Paths                                                                                                                                       | Responsibility                                                                                                                             | State                                                                                               |
| ----------------------- | ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------- |
| Schema and validation   | Schema owner        | `insights/schema/`, `scripts/insights/types.ts`, `scripts/insights/ids.ts`, `scripts/insights/validate.ts`, `scripts/insights/canonical.ts` | Entity schemas, ID grammar, canonical serialization and local validation; trusted history and release checks are separate.                 | Local implementation exists; broader checks planned                                                 |
| Registry                | Registry owner      | `insights/registry/`, `scripts/insights/registry.ts`                                                                                        | Provider, implementation, and taxonomy records; alias normalization and collision rejection.                                               | Local implementation exists                                                                         |
| Dataset and history     | Dataset owner       | `insights/apps/`, `insights/historical/`, `scripts/insights/dataset.ts`                                                                     | Local dataset loading and checks; full release applicability and publication eligibility require future checks.                            | Local implementation exists; release and publication checks not implemented                         |
| Artifact evidence       | APK Lab owner       | `tools/apk-lab/`                                                                                                                            | Produces reproducible static/dynamic evidence, artifact and signer digests, and bounded observations. Never commits proprietary artifacts. | Existing CLI; privacy evidence not integrated                                                       |
| Review engine           | Review owner        | `tools/insights-review/`                                                                                                                    | Asynchronous review workers consuming validated data and producing proposals. No direct writes to `insights/` or release metadata.         | Implemented; production OMP execution, unattended bulk runs and reviewer attestation remain blocked |
| Site integration        | Site owner          | `site/src/data/insights.ts`, `site/src/components/insights/`, `site/src/pages/insights/`                                                    | Deterministic presentation of the validated view only. Must not recompute coverage or invent effective records.                            | Not implemented                                                                                     |
| CI and publication gate | Release/CI owner    | `.github/workflows/`, `scripts/`                                                                                                            | Enforce validation and redaction at merge, release, and stable publication boundaries. No model calls in mandatory CI.                     | Not implemented                                                                                     |
| Compiled metadata       | Patch build/release | `patches/src/main/kotlin/util/PatchListGenerator.kt`, root `patches-list.json`                                                              | Sole authority for patch names, targets, options, dependencies, and application signatures. Generated, never hand-edited.                  | Existing                                                                                            |

Boundary rules:

- Only the dataset owner adds or corrects observations and coverage. The review
  engine, site, and Worker are consumers or proposal producers.
- The schema owner may reject any record but may not repair it silently.
- One locked JSON Schema draft 2020-12 validator owns structural validation;
  separate deterministic semantic checks handle cross-record identities,
  graph resolution, snapshot joins, hashes, review independence and history.
  Do not create a second hand-written structural schema.
- The registry is global; app records reference registry IDs but never duplicate
  provider or implementation definitions.
- Compiled metadata is read-only for every insights module.
- The site and Worker do not read raw evidence refs; they read the validated
  derived view.

### Automated review direction

On 2026-12-03 the operator approved a proposed direction: hourly deterministic,
model-free discovery; daily bounded research and independent agent review on an
opt-in Debian/systemd host (T330/Proxmox suggested, not provisioned); an OMP
worker under an explicitly authorized provider; advisory PR review; and
separately human-approved stable publication in GitHub Actions. This is
direction only. Production OMP execution remains `OMP_EXECUTION_BLOCKED`,
unattended bulk runs remain gated by the benchmark gate and unimplemented
reviewer-decision attestation, and no credentials, spending, activation or
deployment are authorized.

The researcher and reviewer are separate roles and invocations; the reviewer
does not author the proposal and evaluates its bounded evidence packet. Verdicts
are structured, evidence- and fingerprint-bound (task key, record/scope
fingerprint, packet and proposal digests, applicable metadata/source/release
bindings), carry reviewer identity/config provenance (provider, resolved model
identity, selectors/fallbacks, worker revision, prompt/schema/config digests),
and preserve explicit accepted, rejected, deferred and unknown dispositions.
Missing or mismatched bindings and unresolved/deferred verdicts fail closed;
changed inputs invalidate the verdict. Provenance is self-reported until
attestation exists.

Neither role may commit, merge, push, release, publish or deploy. Proposals and
verdicts remain proposals; an agent verdict may become the named independent
acceptance event only once a future approved and implemented identity and
attestation policy, including the corresponding ADR-0003 reviewer-definition
amendment, verifies reviewer independence, configuration, evidence and
claim fingerprints under that policy's human-review escalation rules. That
capability is unsupported today, so current verdicts are review evidence and no
acceptance is fabricated. Existing decision chains, authenticated release
provenance, redaction and publication gates are unchanged. Mandatory CI stays
deterministic, offline and model-free; model-backed PR review is advisory and
non-required. Stable publication and deployment still require the final human
approval and all ADR-0005 bindings.

### Trusted artifact check boundary

When target policy requires an artifact check, a trusted verifier emits a
protected attestation containing the full merge-candidate commit and tree IDs,
exact package/version and split identity, original artifact SHA-256, tested
bundle SHA-256, policy and tool revision/digests, result, and immutable sanitized
report SHA-256. The gate verifies trusted producer provenance and every binding
against the current candidate, target and policy; missing, stale, failed,
cancelled or mismatched attestations fail closed. A changed candidate requires a
new check. Privileged acquisition of authorized fixtures is isolated from
untrusted PR execution: no secrets or private fixtures are exposed to PR code,
and untrusted candidate code never executes in a privileged context. The trusted
boundary and execution isolation must be implemented before such a check is
enforced; a reported pass is not research acceptance.

## Invariants

1. **Non-conflation.** Presence, coverage, and verification are distinct fields.
   `documented` is not `static-detected` or `runtime-observed`; `targeted`
   coverage is not verified mitigation; an artifact digest is not a signer
   digest; a patched or rebuilt output is not an original artifact; and a
   container digest alone is not a complete variant specification. No derived
   view may collapse these into a single boolean.
2. **History.** Observations, claims, and decision events are immutable and
   append-only. The sole exception is a coverage predecessor's `supersededBy`,
   set once alongside its successor and checked against the base revision
   (ADR-0004); a pointer alone does not change the accepted effective view.
3. **Fail-fast validation.** The required complete boundary rejects malformed
   records, dangling references, cycles, collisions, non-canonical serialization,
   and metadata mismatches without partial publication. Current local checks
   cover only their implemented subset; metadata and trusted history checks
   remain separate planned gates.
4. **Unknown is first-class.** Unknown identity components stay `null` and are
   listed in `unresolved`. No guessed digests, version codes, signers, or
   historical identities. A schema default must never promote `unknown` into a
   concrete value. A version-level `artifact: null` record may claim only
   `presence` `documented` or `unknown`.
5. **Deterministic and offline.** Mandatory validation and aggregation make no
   network calls and no model calls. Canonical storage JSON is UTF-8 with LF,
   two-space indentation and a trailing newline. Sort every object's keys
   recursively by the UTF-8 bytes of the unescaped key; preserve array order
   during serialization. Writers supply arrays in their contract-defined order
   (observations by `recordedAt` then `id`; registry entries by `id`).
   RFC 8785 JCS is a separate canonicalization used only for hashes where
   explicitly specified; its bytes are not the storage serialization.
6. **Immutable evidence.** Repository-source evidence pins a full commit SHA
   plus a path and, where the claim depends on one, a line range. Branch names,
   tags, `HEAD`, short SHAs, local paths, and mutable URLs are invalid.
   Original-artifact digests and sanitized-report digests identify distinct
   bytes; authorized retention and verification follow ADR-0006.
7. **Generated metadata is read-only.** `patches-list.json` is produced by
   `./gradlew generatePatchesList` and release automation. Research never
   overrides or extends it.
8. **Atomic writes.** Writers emit a temporary file and rename it into place.
   Writers never remove entries; supersession and correction are the only
   history mechanisms.
9. **Privacy is a gate.** Unredacted or unvalidated data is not published, even
   when the research claim is otherwise valid (ADR-0006).
10. **Acceptance is recorded, never inferred.** Both source applicability and
    each observation or coverage claim require explicit named, dated,
    independent acceptance events. A merge, release, ADR, automated run, or
    absence of objection never implies acceptance. An agent verdict is review
    evidence unless and until an approved, implemented identity and attestation
    policy permits an authenticated agent reviewer to serve as the named
    independent event; automated roles have no commit, merge or publication
    authority. Pending and rejected claims are excluded from publication
    without hiding an accepted predecessor.

## Migration and rollback policy

### Schema versioning

Every persisted document carries an integer `schemaVersion`. Version 1 is the
adopted contract described in the ADRs. Readers reject:

- a missing or non-integer `schemaVersion`;
- a version newer than the reader supports;
- a document that fails its versioned JSON Schema;
- a document whose canonical form differs from its committed bytes.

### Additive migrations only

- Additive changes (new optional fields that no existing consumer must
  interpret, or documentation-only clarifications) keep `schemaVersion: 1`.
- A change to required fields, enum wire values, ID grammar, key order, or the
  meaning of an existing field increments `schemaVersion` and ships with a
  deterministic migration in `scripts/insights/`.
- Migrations never invent evidence, fill unknowns, or delete history. Unknown
  values remain unknown.
- A migration must be offline, reproducible, and idempotent; it must fail closed
  on an invalid source document.

### Invalid records and rollback

- Invalid records fail the whole dataset. The publication gate publishes
  nothing, and CI reports the failing path and record ID.
- Rollback is a Git revert of the offending commit. There is no in-place
  rewrite, force-push, or silent data repair.
- A release rollback follows the release topology in `.github/AGENTS.md`:
  revert on `dev`/`main`, then promote again. Release tags and published assets
  are immutable; direct cherry-picks onto release branches are unsupported.
- Canonical formatting may be regenerated by the canonical writer, but a
  formatting-only change must not alter any field value, ordering rule, or
  supersession graph.

## Scenario walkthrough

Exactly these six scenarios define expected path-level behavior. `pkgSlug` and
`versionSlug` follow the contract ID/path grammar; concrete values are examples.

| Scenario                               | Paths and history                                                                                                                                                                                                                                 | Required behavior and rejection                                                                                                                                                                                                                                                                                                                                                                  |
| -------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| New app added                          | Add evidence, registry entries and version observations; add documented coverage candidates when release/source bindings are unresolved, or fully bound coverage when established. Patch sources and generated metadata may change independently. | Documented observations may use `artifact: null`, and unresolved candidates retain evidence and null bindings. Artifact-derived observations need original artifact evidence; release-bound coverage needs a unique package/name match in its published snapshot and independent source and claim decisions. Neither placeholders nor candidates prove artifact inspection or released coverage. |
| New version of existing app            | Add a version observation file and, when claimed, coverage for the new release and target.                                                                                                                                                        | Reject slug collisions, unknown variants presented as known, and `"all-declared"` silently expanded beyond its own snapshot. A same-channel replacement uses ADR-0004; pending review does not erase the prior claim.                                                                                                                                                                            |
| Patch-only change (no artifact change) | Change patch sources; append new coverage and decisions when scope changes, or an explicit source-bound no-impact carry-forward when justified. Add sanitized patch verification, not an original-app observation of the output.                  | Reject unsupported carry-forward, altered old records, and predicates absent from the bound snapshot. Historical records need not match current metadata.                                                                                                                                                                                                                                        |
| Historical correction                  | Append observation corrections, optional coverage successors and decision events; retain historical evidence and release bindings.                                                                                                                | Reject invalid graphs, conflicting accepted terminal corrections without reconciliation, mutable evidence and inherited provenance. Validate historical claims against their own pinned published snapshot.                                                                                                                                                                                      |
| No-impact change (unrelated files)     | Retaining the existing release binding needs no research diff when neither evidence nor the defined source closure changes. A newly published release used for current display requires a target-bound carry-forward and source acceptance.       | Reject carry-forward without independent review, including explicit no-impact rationale if source revision or closure changed; reject malformed canonical bytes or unsupported snapshot bindings. Valid historical bundles need not match current metadata.                                                                                                                                      |
| Stable vs prerelease publication       | Release promotion may produce a new stable or dev release; it may also produce none. Independently promote an immutable research dataset revision when appropriate. A stable claim derived from dev uses `promotedFrom` and independent reviews.  | Require the exact published release and channel, accepted source and claim decisions, redaction and carry-forward proof. Pending/rejected successors do not hide accepted predecessors; dev remains independently effective.                                                                                                                                                                     |

The six scenarios specify intended end-to-end behavior, not tests of completed
integration. Local checks enforce their implemented subset; future metadata,
trusted history and publication gates must enforce the remaining distinctions.
