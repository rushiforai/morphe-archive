# Reviewer decision attestation policy

Status: Design record. Proposed 2026-12-03; the v1 verifier primitive is
implemented once its checks pass, but the signing service, independent
authentication and any agent acceptance remain unimplemented, unactivated and
unapproved for deployment. No agent may serve as a named dataset reviewer under
this policy today.
Related: [ADR-0003](../adr/ADR-0003-patch-coverage-identity.md),
[ADR-0005](../adr/ADR-0005-release-binding-and-publication.md),
[methodology.md](../methodology.md), [architecture.md](../architecture.md).

## Scope and non-claims

This record captures the operator-selected design for authenticating an agent
reviewer decision. It defines a dedicated server-managed signing service with
an isolated, restricted signing key; a separate trust-policy enrollment process;
exact identity, claim, evidence, model and configuration bindings; and
operator-controlled public trust roots. No key material or credentials are
stored in Git.

This document does not create keys, call a provider, make network requests,
change settings, implement the signing service or independent authentication,
or grant any new capability. It records the policy design and a documented v1
verifier primitive; the signing service and acceptance path remain design
intent only. Actual deployment and activation require a recorded human approval,
and the independent issuance, binding and policy-integration conditions below
must be met first. The existing person-only decision events and
every publication safeguard in ADR-0003, ADR-0004 and ADR-0005 remain in force
and unchanged. Human-authored decision events are not necessarily signed; this
policy governs agent attestation only.

## Signature statement

For the v1 verifier foundation, the signing service signs with an Ed25519 key
the UTF-8 domain separator `insights-reviewer-attestation-v1\n` concatenated
with the lowercase hexadecimal SHA-256 of the payload's RFC 8785 JCS
serialization; it does not sign the direct canonical JSON bytes. The signature
therefore authenticates a domain-separated digest input, binding the exact
payload only through that SHA-256. This v1 foundation is a primitive, not the
complete statement, not Gate 2 and not an acceptance mechanism: a valid
foundation signature alone can never accept research.

A complete statement, which the v1 foundation alone does not define or
authenticate, contains at least:

- issuer and signing key identifier, statement version, and issuance time;
- authenticated reviewer identity, role, and the task key;
- `recordId` and `scopeFingerprint` (ADR-0003) or the applicable ADR-0004
  observation/carry-forward scope;
- proposal digest and evidence-packet digest over the exact reviewed bytes;
- explicit disposition: `accepted`, `rejected`, `deferred` or `unknown`;
- bounded rationale and limitations, or their digests;
- provider kind, resolved model identity, selector/fallback, worker and
  dependency revisions, prompt-policy digest, output-schema digest,
  configuration digest and run identity;
- applicable dataset revision, compiled-metadata hash, source closure,
  release/channel binding and enforcement-policy fingerprint.

A statement whose fields are changed, whose evidence packet or proposal bytes
change, or whose configuration, metadata, source or release binding changes is
invalid and requires new review. A signature over a self-declared statement does
not authenticate the claims inside it; see the limits below.

## Two independent gates

Acceptance of an agent decision requires both gates to pass independently. A
raw signature, or a self-reported field, is never sufficient on its own.

### Gate 1: cryptographic integrity

Deterministic, offline verification confirms:

- the Ed25519 signature verifies over the exact domain-separated digest input
  (`insights-reviewer-attestation-v1\n` plus the lowercase hex SHA-256 of the
  RFC 8785 JCS payload), and the payload digest matches the reviewed payload;
- the signing key is enrolled and currently valid, with no non-null `revokedAt`,
  in the operator-controlled trust policy;
- the trust root used is an operator-configured public root, not one supplied
  by the statement, proposal, dataset or signing service;
- every digest and binding in the statement matches the exact record, scope,
  evidence packet, proposal, metadata, source closure and configuration it
  claims to cover.

Gate 1 proves only that a particular enrolled key signed those exact bytes. It
is necessary and not sufficient for acceptance.

### Gate 2: authenticated execution, author and reviewer relationship

Independent verification against trusted service and authorization records,
not against the statement's own assertions, confirms:

- the issuer identity is enrolled for the reviewer role and authorized for that
  task and dataset scope;
- the review invocation is authenticated and recorded by the service, and the
  bound evidence packet, proposal and configuration are the ones the service
  actually mediated;
- the reviewer identity is independent of the proposal author under the
  authorization relationship defined below.

Gate 2 cannot be inferred from a signature, because a signed statement is still
self-report. It depends on the signing service's authenticated enrollment,
authorization and run records, verified separately from the signed payload.
Missing or unverifiable Gate 2 evidence defers the decision.

Both gates are only as strong as the signing service's integrity. A compromised
service can issue valid signatures and consistent records for a review that did
not occur, so compromise invalidates the trust basis for every affected
decision and triggers incident response.

## Reviewer versus author independence

Independence is a trusted service and authorization relationship, not a
difference between strings. Distinct display names, usernames, agent IDs or
self-declared identities do not establish independence. The signing service
must bind the author and reviewer to distinct authenticated identities, distinct
credentials and distinct invocation scopes, and must prevent one identity from
assuming both roles for the same task. Reviewer authorization must cover the
dataset and record scope being decided and must be disjoint from write or
proposal authority over that proposal. Any shared credential, shared service
account or identity ambiguity fails closed and defers.

## Enrollment, rotation and revocation

Enrollment and the trust policy are separate from the insights dataset and are
controlled by the operator. Enrollment requires out-of-band proof of the
identity and public key, an explicit role and scope grant, a validity interval,
and a recorded human approver. The service's private key is server-held with
restricted access, not assumed hardware-protected or non-exportable, and is
restricted to signing statements the service constructs; it must not sign
arbitrary caller-supplied bytes. Only public verification material — public
keys, key identifiers and fingerprints — may be published or committed.

- **Rotation:** enroll the new public key, overlap validity with the old key,
  bind rotations to an approver and recorded time, and stop issuing under the
  old key before revoking it. Rotation never re-signs or retroactively validates
  earlier statements; decisions keep the key that signed them. Once the old key
  has a non-null `revokedAt`, all its attestations are invalid under the
  revocation rule below, so any decision that must remain valid is re-issued.
- **Revocation:** record key identifier, `revokedAt`, reason and approver in
  the trust-policy history. Matching the verifier primitive, any non-null
  `revokedAt` immediately invalidates every attestation under that key,
  including an attestation whose revocation is scheduled for a future time;
  verification does not wait for the effective time. This is deliberately
  conservative: a planned revocation is not valid until expiry. Ambiguous or
  unavailable revocation status defers; it never defaults to valid.
- Trust-policy changes are append-only history requiring human approval. They
  are never edited in place to make a prior statement verify.

## Failure and unknown handling

Missing, malformed, unsigned, unenrolled, expired or revoked statements; a
failed signature; any digest or binding mismatch; changed evidence, proposal,
configuration or metadata; a non-accepted disposition; and `deferred` or
`unknown` verdicts all fail closed by deferring the decision. Unknown and
deferred are first-class and blocking; they are never coerced to acceptance,
silently dropped, or resolved by choosing a timestamp or branch. A deferred
decision leaves the record pending under the existing decision-chain rules.

## Retention and audit

Signed statements, their exact canonical bytes, the evidence-packet and
proposal digests, enrollment and revocation history, and verification results
are retained immutably under the service's audit policy. Audit records must
identify the authorized access path and re-verification method without exposing
private paths, credentials, raw evidence or personal identifiers in Git or
public output. Retention references are access and re-verification instructions,
not evidence that a review occurred. Repository history keeps decisions
append-only; corrections are new statements and new decision events.

## Operator incident response

On suspected key or service compromise, the operator suspends issuance, revokes
the affected key or trust root, invalidates decisions that depend on it, and
requires independent re-review and re-issuance of any replacement. The incident,
scope, affected decisions, revocation evidence and remediation are recorded in
append-only audit history; prior statements are retained, not rewritten.
Publication remains blocked for affected claims until the re-review passes both
gates under the restored trust policy. Person-signed decision events are not
invalidated by a signing-service compromise.

## Activation requirements

An agent verdict becomes a named independent acceptance event under ADR-0003 or
ADR-0004 only after all of the following, of which only the documented v1
verifier primitive exists in part, and that alone accepts nothing:

1. the signing service, key isolation, enrollment and audit records are
   implemented and their issuance is independently verified;
2. the exact identity, claim, evidence, model and configuration bindings above
   are verified end to end against real statements;
3. the policy is integrated into deterministic, offline validation and the
   publication gate using pinned public trust roots, with both gates enforced
   and failures deferring;
4. ADR-0003 is amended to define an agent reviewer and its independence and
   authorization conditions, with the human-review escalation rules in ADR-0005;
5. a human approves the actual deployment and activation.

Until then, decisions remain person-only events, agent verdicts remain
supporting review evidence, and no statement, signature or policy text makes any
claim publication-eligible or grants publication, release or deployment
authority.

## What an Ed25519 signature does not establish

A valid signature authenticates the enrolled signing key and the exact
domain-separated digest input it signed — equivalently, the exact payload whose
JCS bytes produced the signed SHA-256 — only. It does not prove that a provider
or model ran, what it produced or whether it followed the prompt; that the
review was semantically correct or
sufficient; that the reviewer is independent of the author; that the evidence
was truthfully observed; or that the host, service, dependencies or configuration
were uncompromised. A compromised signing server can forge signatures accepted
under its own trust root. These limits are why Gate 2 requires authenticated
service records, and why signature verification alone never accepts a decision.

## Current state

The v1 verifier primitive — domain-separated digest input, signature
verification against enrolled operator-controlled public roots, and
conservative `revokedAt` handling — is implemented once its checks pass. The
signing service, independent authentication for Gate 2, enrollment operations,
attestation issuance and every agent acceptance path remain unimplemented. No
attestation has been issued and no agent decision is accepted; activation still
requires every condition above and recorded human approval.
