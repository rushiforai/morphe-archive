# ADR-0005: Release binding and publication

Status: Proposed
Date: 2026-11-27
Direction: automated review direction approved by the operator on 2026-12-03, including a future authenticated agent reviewer under an approved identity and attestation policy; implementation, identity authentication and deployment approval are not established
Contract: insights contract v1 §IDENTITY, §COVERAGE, §SERIALIZATION/IO
Protected settings and deployment approval remain separate.

## Context

Patch bundle versions are produced by semantic-release from two protected
release branches: `.releaserc` configures `release/main` as the stable branch and
`release/dev` as a prerelease branch with `prerelease: "dev"` and
`channel: "dev"`. `.github/AGENTS.md` records the same topology: only
`release/main` and `release/dev` publish, promotion is the only supported write
path, and stable site/Worker deployment is handed off only from a published
`release/main` release.

The release pipeline runs `./gradlew generatePatchesList` and then writes the
next release version into root `patches-list.json` before committing generated
assets. Research coverage must therefore bind to the version and channel that
actually produced the patch bundle, not to an arbitrary working-tree state.

## Decision

### Release and dataset binding

`channel` is `stable` for `release/main` and `dev` for `release/dev`;
dev versions carry `-dev.N` and stable versions do not. A version string is
not release proof. The release tag identifies the pre-prepare source commit;
prepare generates metadata, assigns the release version, and may produce a
different generated commit. A pre-prepare metadata file is not the final
release snapshot.

For each published bundle, retain an immutable release manifest:
`{channel, bundleVersion, sourceRevision, sourceTree, generatedRevision,
metadataSha256, assetName, assetSha256, releaseTag, provenanceRef}`. Revisions
are full Git object IDs; hashes are lowercase SHA-256 of exact file bytes.
`generatedRevision` identifies the post-prepare commit containing the exact
metadata, `sourceRevision` is the pre-prepare tag target, and `sourceTree` is
its Git tree ID. `assetName` is the exact published bundle asset name and
`assetSha256` hashes its bytes. `provenanceRef` identifies an immutable trusted
release attestation binding these fields, generated snapshot and bundle build.
Retain or retrieve metadata by digest and verify its version and byte hash.
The trusted publication gate verifies that the tag resolves to the source,
the release actually published the named asset with that digest, and the
attestation binds that asset to those exact metadata bytes and source. A missing
snapshot, manifest, attestation or published-asset proof fails closed, including
for historical claims. Verification of these external facts occurs at a
trusted boundary; ordinary dataset validation consumes pinned local inputs
offline. No claim is publishable merely because a version or tag exists.

Before prepare, a documented claim with unresolved release/source facts may be
retained in `coverage-candidates.json` under ADR-0003, but cannot receive final
release-bound acceptance or establish publication proof. After prepare, create
the separate immutable coverage record against the final metadata hash and
source; a named reviewer explicitly accepts that exact fingerprint and its
source. Publication follows only after actual asset publication is independently
verified. A candidate or pre-release review never implies release acceptance.

Publication selects two independent immutable inputs: a protected dataset
revision (full Git commit containing `insights/`) and a published release
manifest. A protected, reviewed data-only promotion selects a dataset revision
and an existing published release without cutting another bundle. It must
validate the exact pair, redaction, source and claim decisions, and public
export digest before publication. Stable and dev promotions are independent;
research in an integration branch is not public merely because it merged.
The protected promotion mechanism is future work, not an existing
workflow or a grant of deployment permission.

A dev claim promoted to stable is a new stable record with `promotedFrom` set
to the dev `recordId`, independently source- and claim-reviewed against the
stable release. It has no cross-channel `predecessor` and does not suppress the
dev record. Release promotion can result in no release; do not invent one.

### Revision and carry-forward

Changes to predicate, declared scope, verification, evidence, patch identity or
other fingerprinted fields require a new coverage record and explicit review.
A newly claimed target needs a new reviewed record; `"all-declared"` resolves
only in the record's own snapshot. A removed patch remains historical, not
current coverage. A rename requires a new record and evidenced alias.

To use an accepted older claim for a different published release, append a
carry-forward object in that package's `coverage.json`:
`{id, recordId, targetMetadataSha256, targetSourceRevision,
targetClosureFingerprint, evidence, rationale, author}`. `id` is SHA-256 of
UTF-8 RFC 8785 canonical JSON of the other fields. It must point to an accepted
same-channel record and an exact published target manifest. Validate that the
same unambiguous package/name, predicate, and all claimed versions exist in the
target snapshot; it never expands the old version set. Verify the target source
closure and its independent source acceptance. The evidence and rationale
must establish unchanged applicability, including relevant metadata and source
changes. An independent named reviewer accepts the carry-forward via the
ADR-0003 decision-event format, with `recordId: "carry:" + id` and
`scopeFingerprint: id`. The reviewer must differ from `author`.

If source revision or closure fingerprint differs, the carry-forward rationale
must explicitly state no impact for this record and target, supported by a
source comparison; its acceptance event independently approves that rationale.
There is no automatic no-impact inference, even when closure hashes match across
different source revisions. If a change affects the claim, create a newly
reviewed record instead.
A bundle bump by itself does not force a new claim,
but current-release display always needs this exact target-bound carry-forward
unless the record itself binds the selected release. Historical display uses the
record's own published snapshot without pretending it covers the latest bundle.

### Publication boundary

The gate publishes only the validated, redacted derived view. Stable and dev
views independently resolve accepted records and successors as in ADR-0004;
each displayed coverage claim also needs accepted source and, where applicable,
carry-forward decisions. Observations require their own independent accepted
decisions. Pending and rejected claims cannot publish, and neither merge,
release, automation, nor an ADR implies acceptance; an agent verdict is not
acceptance unless a future approved identity and attestation policy permits an
authenticated agent reviewer to serve as the named event. Missing or mismatched
bindings fail closed. The selected dataset revision, release manifest and
export digest are recorded together for reproducible rollback.

### Automated review direction

On 2026-12-03 the operator approved a direction for automated review while
retaining this ADR's publication boundary: hourly deterministic, model-free
discovery and daily bounded research plus independent agent review on an opt-in
Debian/systemd host (T330/Proxmox suggested, not provisioned); an OMP worker
under an explicitly authorized provider; advisory agent review of pull requests;
and separately human-approved stable publication in GitHub Actions.

The researcher and reviewer are separate roles and invocations; the reviewer
does not author the proposal and evaluates the bounded evidence packet. Each
structured verdict binds the task key, record and scope fingerprint,
evidence-packet digest, proposal digest, and applicable metadata, source and
release bindings, with an explicit accepted, rejected, deferred or unknown
disposition, bounded rationale and limitations. It records reviewer identity and
configuration provenance (provider, resolved model identity, selector/fallback,
worker and dependency revisions, prompt-policy, output-schema and configuration
digests). Changed inputs invalidate the verdict; missing or mismatched bindings
and unknown/deferred verdicts fail closed. Provenance is self-reported until
authenticated attestation exists.

Neither role may commit, merge, push, release, publish or deploy. An agent
verdict is supporting review evidence today; it may become the named independent
acceptance event under ADR-0003 or ADR-0004 only once a future approved and
implemented identity and attestation policy, including the corresponding
ADR-0003 reviewer-definition amendment, verifies reviewer independence,
configuration, evidence and claim fingerprints under that policy's human-review
escalation rules. That capability is unsupported today, so no agent acceptance
is fabricated. The existing source, claim, observation and carry-forward
decision chains, trusted release provenance, redaction and fail-closed
requirements are unchanged. Unattended activation, provider credentials,
spending and host provisioning are not authorized; the OMP production path
remains disabled, unattended bulk runs remain blocked, and reviewer-decision
attestation remains unimplemented. Stable publication and deployment still
require the separate recorded final human approval in GitHub Actions and every
binding in this ADR. This direction establishes no release, research acceptance,
authenticated identity or deployment permission.

### Release topology and rollback implications

- `release/main` and `release/dev` are protected, long-lived branches. Only the
  Release and Promote Release workflows may update them. Do not push coverage
  data directly to a release branch.
- Release tags and published assets are immutable. A bad release is corrected
  by reverting on `dev`/`main`, then promoting again; it is never repaired by
  moving a tag or force-pushing a release branch.
- An unpromoted dataset revision stays in integration history. A protected
  data-only promotion may publish research without promoting another source
  commit into a patch release, provided the selected bundle is already published.

## Consequences

- Published insights always correspond to a real patch bundle version and
  channel, and cannot describe behavior from an unpublished working tree.
- Stable users never see prerelease claims as if they were stable.
- Review work on prerelease channels is preserved and can be promoted without
  deleting history.
- A release that changes only packaging does not force a research rewrite,
  while any change to the meaning of a claim requires a new reviewed record.
- Publication can be blocked by invalid or unredacted data, which is preferable
  to publishing an unsupported claim.
