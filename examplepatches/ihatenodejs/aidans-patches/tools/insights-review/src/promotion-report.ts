// Immutable dev -> main promotion report contract (plans 07 and 12).
//
// A promotion report is a pure, deterministic binding of one evaluated
// candidate. It records the exact repository/target, candidate and base
// revisions, every relevant input's path/kind/content digest, the compiled
// target identities, the source closure, validator/evidence/engine and policy
// digests, the documented agent research result, and its validity window.
// Every report also binds its intended use and exact review-provider identity;
// controlled-test reports and fake/non-production providers are never
// approvable by the signed-envelope gate.
//
// This module performs no Git, filesystem, network, provider, GitHub or approval
// work. Every digest and revision is caller-supplied, so accepting a value into
// the builder does not authenticate its provenance, reviewer identity, source
// truth or closure completeness. Ed25519 envelope verification authenticates
// possession of an enrolled key only; callers must establish every other
// property independently before treating a report as current evidence.

import {
  createPrivateKey,
  createPublicKey,
  sign as signBytes,
  verify as verifyBytes,
  type KeyObject,
} from 'node:crypto';
import { canonicalJson } from './publisher';
import {
  assertDatasetRelativePath,
  assertSha256Hex,
  isPlainObject,
  isSha256Hex,
  sha256Hex,
} from './paths';

export const PROMOTION_REPORT_SCHEMA_VERSION = 1 as const;
export const PROMOTION_REPORT_KIND = 'insights-promotion-report' as const;
export const PROMOTION_REPORT_ID_PREFIX = 'rpt-';
export const PROMOTION_REPORT_ENVELOPE_SCHEMA_VERSION = 1 as const;
export const PROMOTION_REPORT_ENVELOPE_KIND =
  'insights-promotion-report-envelope' as const;
export const PROMOTION_REPORT_SIGNATURE_ALGORITHM = 'ed25519' as const;
/** Signature payload is domain-separated; it is never a GitHub write token. */
export const PROMOTION_REPORT_SIGNATURE_DOMAIN =
  'aidans-patches/insights-promotion-report/v1' as const;

/** A report evaluated today, before provenance and current refs are checked. */
export type PromotionReportStatus = 'current' | 'stale' | 'invalid' | 'error';
/** Overall verification outcome; `missing` means no report existed. */
export type PromotionReportVerificationStatus =
  'current' | 'stale' | 'invalid' | 'error' | 'missing';

export type PromotionIntendedUse = 'real-approval' | 'controlled-test';

export type PromotionReviewProviderKind = 'omp' | 'fake' | 'other';

/** Exact producer/provider identity; only OMP production is approval-eligible. */
export interface PromotionReviewProvider {
  readonly kind: PromotionReviewProviderKind;
  readonly production: boolean;
  /** SHA-256 of the exact resolved provider/model identity bytes. */
  readonly identityDigest: string;
}

export type PromotionInputKind =
  | 'research-delta'
  | 'compiled-metadata'
  | 'bundle'
  | 'registry'
  | 'schema'
  | 'policy'
  | 'prompt'
  | 'model-config'
  | 'source'
  | 'artifact-evidence'
  | 'workflow';

const PROMOTION_INPUT_KINDS: Record<PromotionInputKind, true> = {
  'research-delta': true,
  'compiled-metadata': true,
  bundle: true,
  registry: true,
  schema: true,
  policy: true,
  prompt: true,
  'model-config': true,
  source: true,
  'artifact-evidence': true,
  workflow: true,
};

function isPromotionInputKind(value: unknown): value is PromotionInputKind {
  return (
    typeof value === 'string' && Object.hasOwn(PROMOTION_INPUT_KINDS, value)
  );
}

export type PromotionValidationStatus =
  'passed' | 'failed' | 'blocked' | 'error';

export type PromotionResearchStatus = 'completed' | 'blocked' | 'error';

export interface PromotionTarget {
  /** Exact GitHub repository (`owner/name`), never a slug or short name. */
  readonly repository: string;
  /** Trusted integration branch, normally `dev`. */
  readonly candidateBranch: string;
  /** Stable target branch, normally `main`. */
  readonly baseBranch: string;
  /** Promotion channel identity, e.g. `stable`. Not the base branch alone. */
  readonly channel: string;
}

export interface PromotionInput {
  /** Repository-relative path; no traversal, absolute path or backslash. */
  readonly path: string;
  readonly kind: PromotionInputKind;
  /**
   * SHA-256 of the exact candidate bytes, or of the exact base bytes when
   * `deleted` is true. A deleted entry binds the removal, not a candidate file.
   */
  readonly sha256: string;
  /** The path existed at the base and is absent from the candidate. */
  readonly deleted?: true;
}

export interface PromotionMetadataIdentity {
  /** Repository-relative byte identity of the compiled metadata document. */
  readonly path: string;
  readonly sha256: string;
}

export interface PromotionBundleIdentity {
  readonly version: string;
  readonly sha256: string;
}

export interface PromotionSourceClosure {
  /** Candidate revision the closure was calculated at (audit provenance). */
  readonly revision: string;
  /** SHA-256 over the sorted path/content-digest closure manifest. */
  readonly fingerprint: string;
  /** The pure builder cannot prove the closure is complete. */
  readonly completeness: 'unverified';
}

export interface PromotionValidationResult {
  readonly status: PromotionValidationStatus;
  readonly validatorVersion: string;
  /** SHA-256 of the exact validator implementation/policy bytes. */
  readonly validatorDigest: string;
  /** SHA-256 of the exact validation result bytes. */
  readonly resultDigest: string;
}

export interface PromotionEngineIdentity {
  readonly version: string;
  /** SHA-256 of the exact review-engine/report-renderer bytes. */
  readonly digest: string;
}

export interface PromotionVerdictReference {
  /** Stable verdict identifier (for example a comment or attestation ID). */
  readonly id: string;
  readonly digest: string;
}

export interface PromotionResearchInput {
  readonly status: PromotionResearchStatus;
  /** Documented agent identity/model label, never an authenticated reviewer. */
  readonly agent: string;
  /** Bounded documented research result; treated as advisory text. */
  readonly result: string;
  /** Advisory verdict references; this module cannot authenticate them. */
  readonly verdictRefs: readonly PromotionVerdictReference[];
}

export interface PromotionResearch {
  readonly status: PromotionResearchStatus;
  readonly agent: string;
  readonly result: string;
  /** SHA-256 of the exact UTF-8 research result bytes. */
  readonly resultSha256: string;
  readonly verdictRefs: readonly PromotionVerdictReference[];
}

/**
 * Explicit trust limitations carried in every report. These are fixed contract
 * values, not caller assertions, so a report cannot silently claim more.
 */
export interface PromotionProvenance {
  readonly inputs: 'caller-supplied-unauthenticated';
  readonly research: 'agent-advisory-unattested';
  readonly approval: 'separate-human-authorization-required';
  readonly completeness: 'unverified';
}

export interface PromotionReportInput {
  readonly target: PromotionTarget;
  readonly candidateRevision: string;
  readonly baseRevision: string;
  /** Only `real-approval` reports can pass the approvability gate. */
  readonly intendedUse: PromotionIntendedUse;
  /** Exact provider identity; real approval requires OMP production. */
  readonly reviewProvider: PromotionReviewProvider;
  readonly relevantInputs: readonly PromotionInput[];
  readonly metadata: PromotionMetadataIdentity;
  readonly bundle: PromotionBundleIdentity;
  /** SHA-256 of the compiled target binding for this repository/base/channel. */
  readonly targetFingerprint: string;
  readonly sourceClosure: PromotionSourceClosure;
  readonly validation: PromotionValidationResult;
  /** SHA-256 of the exact bounded evidence packet/result bytes. */
  readonly evidenceDigest: string;
  readonly engine: PromotionEngineIdentity;
  readonly promptPolicyDigest: string;
  readonly schemaPolicyDigest: string;
  readonly modelConfigDigest: string;
  readonly enforcementPolicyDigest: string;
  readonly research: PromotionResearchInput;
  readonly createdAtIso: string;
  readonly expiresAtIso: string;
  /** Defaults to `current`; non-current reports must supply a reason code. */
  readonly status?: PromotionReportStatus;
  readonly statusReason?: string;
}

/** Report bytes except the non-self-referential ID. */
export interface PromotionReportContent {
  readonly schemaVersion: typeof PROMOTION_REPORT_SCHEMA_VERSION;
  readonly kind: typeof PROMOTION_REPORT_KIND;
  readonly target: PromotionTarget;
  readonly candidateRevision: string;
  readonly baseRevision: string;
  readonly intendedUse: PromotionIntendedUse;
  readonly reviewProvider: PromotionReviewProvider;
  readonly relevantInputs: readonly PromotionInput[];
  readonly relevantInputFingerprint: string;
  readonly metadata: PromotionMetadataIdentity;
  readonly bundle: PromotionBundleIdentity;
  readonly targetFingerprint: string;
  readonly sourceClosure: PromotionSourceClosure;
  readonly validation: PromotionValidationResult;
  readonly evidenceDigest: string;
  readonly engine: PromotionEngineIdentity;
  readonly promptPolicyDigest: string;
  readonly schemaPolicyDigest: string;
  readonly modelConfigDigest: string;
  readonly enforcementPolicyDigest: string;
  readonly research: PromotionResearch;
  /**
   * Stable approval/carry-forward identity. Excludes candidate/base revisions,
   * creation/expiry and the report ID, but binds the target identity, every
   * relevant input, compiled target/bundle/source-closure identities, and all
   * validator/evidence/engine/prompt/schema/model/enforcement policy digests.
   */
  readonly reviewedRelevantInputFingerprint: string;
  readonly createdAtIso: string;
  readonly expiresAtIso: string;
  readonly status: PromotionReportStatus;
  readonly statusReason: string;
  readonly provenance: PromotionProvenance;
}

export interface PromotionReport extends PromotionReportContent {
  /** `rpt-<64 lowercase hex>` over canonical content excluding this field. */
  readonly reportId: string;
}

/** Exact state a report must match to be current. */
export interface PromotionCurrentState {
  readonly target: PromotionTarget;
  readonly candidateRevision: string;
  readonly baseRevision: string;
  readonly intendedUse: PromotionIntendedUse;
  readonly reviewProvider: PromotionReviewProvider;
  readonly relevantInputFingerprint: string;
  /** Expected carried-forward identity including target/policy/evidence digests. */
  readonly reviewedRelevantInputFingerprint: string;
  readonly metadataSha256: string;
  readonly bundleVersion: string;
  readonly bundleSha256: string;
  readonly targetFingerprint: string;
  readonly sourceClosureFingerprint: string;
}

export interface PromotionVerificationOptions {
  readonly nowMs: number;
  readonly current: PromotionCurrentState;
  /** Optional pinned report identity; a mismatch fails closed. */
  readonly expectedReportId?: string;
  /** Optional pinned canonical report digest; a mismatch fails closed. */
  readonly expectedReportDigest?: string;
}

export interface PromotionReportVerification {
  /** Internal consistency and current-state match only; never authorization. */
  readonly integrityOk: boolean;
  readonly authorizes: false;
  readonly verificationKind: 'unsigned-integrity-only' | 'signed-envelope';
  readonly status: PromotionReportVerificationStatus;
  /** Deterministic machine-readable reason codes; empty only when current. */
  readonly reasons: readonly string[];
  readonly reportId: string | null;
  /** SHA-256 of the canonical bytes actually verified, or null when malformed. */
  readonly reportDigest: string | null;
  readonly relevantInputFingerprint: string | null;
  readonly reviewedRelevantInputFingerprint: string | null;
  readonly expiresAtIso: string | null;
}

/** One trusted Ed25519 signer from protected application configuration. */
export interface PromotionSignerKey {
  readonly signerId: string;
  /** SPKI PEM Ed25519 public key. Never a private key or provider credential. */
  readonly publicKeyPem: string;
  /** Exact repository/branches/channel this key may authenticate. */
  readonly targets: readonly PromotionTarget[];
}

/**
 * Protected signer enrollment: trusted, target-scoped public keys plus
 * revocation state. Supplied externally on every verification; never embedded
 * in a report.
 */
export interface PromotionSignerEnrollment {
  readonly signers: readonly PromotionSignerKey[];
  readonly revokedSignerIds: readonly string[];
  /** Revoked key digests regardless of signer ID (rotation/alias protection). */
  readonly revokedPublicKeySha256?: readonly string[];
}

export interface PromotionReportSignature {
  readonly algorithm: typeof PROMOTION_REPORT_SIGNATURE_ALGORITHM;
  readonly domain: typeof PROMOTION_REPORT_SIGNATURE_DOMAIN;
  readonly signerId: string;
  /** SHA-256 of the enrolled SPKI DER public key bytes. */
  readonly publicKeySha256: string;
  /** Base64 Ed25519 signature over the domain-separated canonical payload. */
  readonly signatureBase64: string;
}

/** Canonical report plus its detached Ed25519 signature. */
export interface PromotionReportEnvelope {
  readonly schemaVersion: typeof PROMOTION_REPORT_ENVELOPE_SCHEMA_VERSION;
  readonly kind: typeof PROMOTION_REPORT_ENVELOPE_KIND;
  readonly report: PromotionReport;
  readonly signature: PromotionReportSignature;
}

export interface SignPromotionReportOptions {
  readonly report: PromotionReport;
  readonly signerId: string;
  /** Ed25519 private key PEM. Ephemeral test keys are acceptable in tests. */
  readonly privateKeyPem: string;
}

export interface PromotionEnvelopeVerificationOptions extends PromotionVerificationOptions {
  readonly enrollment: PromotionSignerEnrollment;
}

/** Target-scoped authentication only; no trusted current state is accepted. */
export interface PromotionEnvelopePreflightOptions {
  readonly enrollment: PromotionSignerEnrollment;
  readonly nowMs: number;
  readonly target: PromotionTarget;
}

export interface PromotionReportEnvelopeVerification extends PromotionReportVerification {
  /** Signed-envelope acceptance only; still not a promotion authorization. */
  readonly ok: boolean;
  readonly signerId: string | null;
  /** True only when the enrolled key verified this exact signature. */
  readonly signatureVerified: boolean;
}

const MAX_RELEVANT_INPUTS = 10_000;
const MAX_VERDICT_REFS = 256;
const MAX_SIGNER_TARGETS = 16;
const MAX_PATH_LENGTH = 1024;
const MAX_RESEARCH_RESULT_LENGTH = 131_072;
const MAX_LABEL_LENGTH = 256;

const REPORT_ID = /^rpt-[0-9a-f]{64}$/;
const COMMIT = /^[0-9a-f]{40}$/;
const STATUS_REASON = /^[A-Z][A-Z0-9_]{0,63}$/;
const SIGNER_ID = /^[A-Za-z0-9][A-Za-z0-9._:@-]{0,255}$/;
const SIGNATURE_BASE64 = /^[A-Za-z0-9+/]{86}==$/;
const ISO_TIMESTAMP = /^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d{1,9})?Z$/;
const REPOSITORY =
  /^[A-Za-z0-9][A-Za-z0-9_.-]{0,99}\/[A-Za-z0-9][A-Za-z0-9_.-]{0,99}$/;
const CHANNEL = /^[A-Za-z0-9][A-Za-z0-9._-]{0,63}$/;

const TARGET_KEYS = [
  'repository',
  'candidateBranch',
  'baseBranch',
  'channel',
] as const;
const INPUT_KEYS = ['path', 'kind', 'sha256'] as const;
const DELETABLE_INPUT_KINDS: Record<string, true> = {
  source: true,
  'research-delta': true,
  workflow: true,
};
const METADATA_KEYS = ['path', 'sha256'] as const;
const BUNDLE_KEYS = ['version', 'sha256'] as const;
const SOURCE_CLOSURE_KEYS = [
  'revision',
  'fingerprint',
  'completeness',
] as const;
const REVIEW_PROVIDER_KEYS = ['kind', 'production', 'identityDigest'] as const;
const VALIDATION_KEYS = [
  'status',
  'validatorVersion',
  'validatorDigest',
  'resultDigest',
] as const;
const ENGINE_KEYS = ['version', 'digest'] as const;
const VERDICT_KEYS = ['id', 'digest'] as const;
const RESEARCH_INPUT_KEYS = [
  'status',
  'agent',
  'result',
  'verdictRefs',
] as const;
const RESEARCH_KEYS = [
  'status',
  'agent',
  'result',
  'resultSha256',
  'verdictRefs',
] as const;
const PROVENANCE_KEYS = [
  'inputs',
  'research',
  'approval',
  'completeness',
] as const;
const REPORT_CONTENT_KEYS = [
  'schemaVersion',
  'kind',
  'target',
  'candidateRevision',
  'baseRevision',
  'intendedUse',
  'reviewProvider',
  'relevantInputs',
  'relevantInputFingerprint',
  'metadata',
  'bundle',
  'targetFingerprint',
  'sourceClosure',
  'validation',
  'evidenceDigest',
  'engine',
  'promptPolicyDigest',
  'schemaPolicyDigest',
  'modelConfigDigest',
  'enforcementPolicyDigest',
  'research',
  'reviewedRelevantInputFingerprint',
  'createdAtIso',
  'expiresAtIso',
  'status',
  'statusReason',
  'provenance',
] as const;
const REPORT_KEYS = [...REPORT_CONTENT_KEYS, 'reportId'] as const;
const REPORT_INPUT_KEYS = [
  'target',
  'candidateRevision',
  'baseRevision',
  'intendedUse',
  'reviewProvider',
  'relevantInputs',
  'metadata',
  'bundle',
  'targetFingerprint',
  'sourceClosure',
  'validation',
  'evidenceDigest',
  'engine',
  'promptPolicyDigest',
  'schemaPolicyDigest',
  'modelConfigDigest',
  'enforcementPolicyDigest',
  'research',
  'createdAtIso',
  'expiresAtIso',
] as const;
const REPORT_INPUT_OPTIONAL_KEYS = ['status', 'statusReason'] as const;
const CURRENT_STATE_KEYS = [
  'target',
  'candidateRevision',
  'baseRevision',
  'intendedUse',
  'reviewProvider',
  'relevantInputFingerprint',
  'reviewedRelevantInputFingerprint',
  'metadataSha256',
  'bundleVersion',
  'bundleSha256',
  'targetFingerprint',
  'sourceClosureFingerprint',
] as const;
const SIGNATURE_KEYS = [
  'algorithm',
  'domain',
  'signerId',
  'publicKeySha256',
  'signatureBase64',
] as const;
const ENVELOPE_KEYS = ['schemaVersion', 'kind', 'report', 'signature'] as const;
const ENROLLMENT_KEYS = ['signers', 'revokedSignerIds'] as const;
const ENROLLMENT_OPTIONAL_KEYS = ['revokedPublicKeySha256'] as const;
const SIGNER_KEY_KEYS = ['signerId', 'publicKeyPem', 'targets'] as const;
const SIGN_OPTIONS_KEYS = ['report', 'signerId', 'privateKeyPem'] as const;

/**
 * Trust limits are fixed in the report so consumers cannot mistake a verified
 * digest for authenticated provenance, review or source truth.
 */
export const PROMOTION_REPORT_LIMITATIONS: readonly string[] = [
  'Report construction hashes caller-supplied inputs; it does not authenticate their provenance, source truth, or source-closure completeness.',
  'Agent research and reviewer verdict references are advisory and unattested; they are not an independent authenticated review and never substitute for a separately authenticated human promotion approval.',
  'Controlled-test reports and non-production/fake providers remain verifiable for isolation but are never approvable; only a signed real-approval report from an enrolled production OMP provider can reach an approval check.',
  'A matching report ID or digest proves byte integrity only; a valid Ed25519 envelope signature proves possession of a target-scoped enrolled key only, not evidence truth, reviewer identity or approval.',
  'Current refs, target/policy state and complete source closure must be resolved from independent trusted Git/GitHub/config state, never copied from the report being verified.',
  'The unsigned integrity verifier never authorizes; only a signed-envelope check with independently resolved current state can precede a separate human authorization decision.',
  'The pure builder performs no Git, filesystem, network, credential, provider, or approval work.',
];

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : String(error);
}

function assertString(
  value: unknown,
  label: string,
  maximum = MAX_LABEL_LENGTH,
): string {
  if (
    typeof value !== 'string' ||
    value.trim().length === 0 ||
    value.length > maximum ||
    !value.isWellFormed()
  )
    throw new Error(`${label} must be a non-empty bounded string`);
  return value;
}

function assertCommit(value: unknown, label: string): string {
  if (typeof value !== 'string' || !COMMIT.test(value))
    throw new Error(`${label} must be a full 40-hex commit SHA`);
  return value;
}

function assertPath(value: unknown, label: string): string {
  if (
    typeof value !== 'string' ||
    value.length > MAX_PATH_LENGTH ||
    !value.isWellFormed()
  )
    throw new Error(`${label} must be a bounded repository-relative path`);
  return assertDatasetRelativePath(value, label);
}

function assertIso(value: unknown, label: string): string {
  if (
    typeof value !== 'string' ||
    !ISO_TIMESTAMP.test(value) ||
    !Number.isFinite(Date.parse(value))
  )
    throw new Error(`${label} must be an ISO-8601 UTC timestamp`);
  return value;
}

function assertStatusReason(value: unknown, label: string): string {
  if (typeof value !== 'string' || !STATUS_REASON.test(value))
    throw new Error(`${label} must be an uppercase machine-readable code`);
  return value;
}

function assertGitRef(value: unknown, label: string): string {
  const ref = assertString(value, label);
  for (const character of ref) {
    const codePoint = character.codePointAt(0);
    if (
      codePoint === undefined ||
      codePoint <= 0x20 ||
      codePoint === 0x7f ||
      '~^:?*[]\\'.includes(character)
    )
      throw new Error(`${label} is not a safe Git ref name`);
  }
  if (
    ref.includes('..') ||
    ref.includes('@{') ||
    ref.startsWith('/') ||
    ref.endsWith('/') ||
    ref.endsWith('.') ||
    ref.endsWith('.lock') ||
    ref.includes('//') ||
    ref.startsWith('-')
  )
    throw new Error(`${label} is not a safe Git ref name`);
  return ref;
}

function assertTarget(value: unknown): PromotionTarget {
  const record = closedObject(value, 'target', TARGET_KEYS);
  const repository = assertString(record.repository, 'target.repository', 201);
  if (!REPOSITORY.test(repository))
    throw new Error('target.repository must be an exact owner/name');
  const channel = assertString(record.channel, 'target.channel', 64);
  if (!CHANNEL.test(channel))
    throw new Error('target.channel must be a bounded channel identity');
  return {
    repository,
    candidateBranch: assertGitRef(
      record.candidateBranch,
      'target.candidateBranch',
    ),
    baseBranch: assertGitRef(record.baseBranch, 'target.baseBranch'),
    channel,
  };
}

function assertInput(value: unknown, label: string): PromotionInput {
  const record = closedObject(value, label, INPUT_KEYS, ['deleted']);
  if (!isPromotionInputKind(record.kind))
    throw new Error(`${label}.kind is not a recognized relevant input kind`);
  if (record.deleted !== undefined) {
    if (record.deleted !== true)
      throw new Error(`${label}.deleted must be true when present`);
    if (!Object.hasOwn(DELETABLE_INPUT_KINDS, record.kind))
      throw new Error(`${label}.kind cannot be marked deleted`);
  }
  return {
    path: assertPath(record.path, `${label}.path`),
    kind: record.kind,
    sha256: assertSha256Hex(record.sha256, `${label}.sha256`),
    ...(record.deleted === true ? { deleted: true as const } : {}),
  };
}

function comparePaths(a: PromotionInput, b: PromotionInput): number {
  return Buffer.compare(Buffer.from(a.path), Buffer.from(b.path));
}

function assertSortedUnique(
  entries: readonly PromotionInput[],
  label: string,
): void {
  const seen = new Set<string>();
  for (let index = 0; index < entries.length; index++) {
    const entry = entries[index]!;
    if (seen.has(entry.path))
      throw new Error(`${label} contains duplicate path: ${entry.path}`);
    seen.add(entry.path);
    if (index > 0 && comparePaths(entries[index - 1]!, entry) > 0)
      throw new Error(`${label} must be sorted by path`);
  }
}

function parseRelevantInputs(
  value: unknown,
  label: string,
  requireSorted: boolean,
): PromotionInput[] {
  if (!Array.isArray(value) || value.length === 0)
    throw new Error(`${label} must be a non-empty array`);
  if (value.length > MAX_RELEVANT_INPUTS)
    throw new Error(`${label} exceeds ${MAX_RELEVANT_INPUTS} entries`);
  const entries: PromotionInput[] = [];
  for (let index = 0; index < value.length; index++) {
    if (!Object.hasOwn(value, index))
      throw new Error(`${label} contains a sparse entry`);
    entries.push(assertInput(value[index], `${label}[${index}]`));
  }
  if (requireSorted) {
    assertSortedUnique(entries, label);
  } else {
    const seen = new Set<string>();
    for (const entry of entries) {
      if (seen.has(entry.path))
        throw new Error(`${label} contains duplicate path: ${entry.path}`);
      seen.add(entry.path);
    }
  }
  return entries;
}

function parseVerdicts(
  value: unknown,
  label: string,
): PromotionVerdictReference[] {
  if (!Array.isArray(value)) throw new Error(`${label} must be an array`);
  if (value.length > MAX_VERDICT_REFS)
    throw new Error(`${label} exceeds ${MAX_VERDICT_REFS} entries`);
  const verdicts: PromotionVerdictReference[] = [];
  for (let index = 0; index < value.length; index++) {
    if (!Object.hasOwn(value, index))
      throw new Error(`${label} contains a sparse entry`);
    const record = closedObject(
      value[index],
      `${label}[${index}]`,
      VERDICT_KEYS,
    );
    verdicts.push({
      id: assertString(record.id, `${label}[${index}].id`),
      digest: assertSha256Hex(record.digest, `${label}[${index}].digest`),
    });
  }
  const seen = new Set<string>();
  for (let index = 0; index < verdicts.length; index++) {
    const verdict = verdicts[index]!;
    if (seen.has(verdict.id))
      throw new Error(`${label} contains duplicate id: ${verdict.id}`);
    seen.add(verdict.id);
    if (
      index > 0 &&
      Buffer.compare(
        Buffer.from(verdicts[index - 1]!.id),
        Buffer.from(verdict.id),
      ) > 0
    )
      throw new Error(`${label} must be sorted by id`);
  }
  return verdicts;
}

function parseResearchInput(value: unknown): PromotionResearchInput {
  const record = closedObject(value, 'research', RESEARCH_INPUT_KEYS);
  if (
    record.status !== 'completed' &&
    record.status !== 'blocked' &&
    record.status !== 'error'
  )
    throw new Error('research.status is not recognized');
  return {
    status: record.status,
    agent: assertString(record.agent, 'research.agent'),
    result: assertString(
      record.result,
      'research.result',
      MAX_RESEARCH_RESULT_LENGTH,
    ),
    verdictRefs: parseVerdicts(record.verdictRefs, 'research.verdictRefs'),
  };
}

function parseResearch(value: unknown): PromotionResearch {
  const record = closedObject(value, 'research', RESEARCH_KEYS);
  if (
    record.status !== 'completed' &&
    record.status !== 'blocked' &&
    record.status !== 'error'
  )
    throw new Error('research.status is not recognized');
  return {
    status: record.status,
    agent: assertString(record.agent, 'research.agent'),
    result: assertString(
      record.result,
      'research.result',
      MAX_RESEARCH_RESULT_LENGTH,
    ),
    resultSha256: assertSha256Hex(record.resultSha256, 'research.resultSha256'),
    verdictRefs: parseVerdicts(record.verdictRefs, 'research.verdictRefs'),
  };
}

function parseMetadata(value: unknown): PromotionMetadataIdentity {
  const record = closedObject(value, 'metadata', METADATA_KEYS);
  return {
    path: assertPath(record.path, 'metadata.path'),
    sha256: assertSha256Hex(record.sha256, 'metadata.sha256'),
  };
}

function parseBundle(value: unknown): PromotionBundleIdentity {
  const record = closedObject(value, 'bundle', BUNDLE_KEYS);
  return {
    version: assertString(record.version, 'bundle.version'),
    sha256: assertSha256Hex(record.sha256, 'bundle.sha256'),
  };
}

function parseIntendedUse(
  value: unknown,
  label = 'intendedUse',
): PromotionIntendedUse {
  if (value !== 'real-approval' && value !== 'controlled-test')
    throw new Error(`${label} must be real-approval or controlled-test`);
  return value;
}

function parseReviewProvider(value: unknown): PromotionReviewProvider {
  const record = closedObject(value, 'reviewProvider', REVIEW_PROVIDER_KEYS);
  if (
    record.kind !== 'omp' &&
    record.kind !== 'fake' &&
    record.kind !== 'other'
  )
    throw new Error('reviewProvider.kind is not recognized');
  if (typeof record.production !== 'boolean')
    throw new Error('reviewProvider.production must be boolean');
  return {
    kind: record.kind,
    production: record.production,
    identityDigest: assertSha256Hex(
      record.identityDigest,
      'reviewProvider.identityDigest',
    ),
  };
}

function parseSourceClosure(value: unknown): PromotionSourceClosure {
  const record = closedObject(value, 'sourceClosure', SOURCE_CLOSURE_KEYS);
  if (record.completeness !== 'unverified')
    throw new Error('sourceClosure.completeness must be unverified');
  return {
    revision: assertCommit(record.revision, 'sourceClosure.revision'),
    fingerprint: assertSha256Hex(
      record.fingerprint,
      'sourceClosure.fingerprint',
    ),
    completeness: 'unverified',
  };
}

function parseValidation(value: unknown): PromotionValidationResult {
  const record = closedObject(value, 'validation', VALIDATION_KEYS);
  if (
    record.status !== 'passed' &&
    record.status !== 'failed' &&
    record.status !== 'blocked' &&
    record.status !== 'error'
  )
    throw new Error('validation.status is not recognized');
  return {
    status: record.status,
    validatorVersion: assertString(
      record.validatorVersion,
      'validation.validatorVersion',
    ),
    validatorDigest: assertSha256Hex(
      record.validatorDigest,
      'validation.validatorDigest',
    ),
    resultDigest: assertSha256Hex(
      record.resultDigest,
      'validation.resultDigest',
    ),
  };
}

function parseEngine(value: unknown): PromotionEngineIdentity {
  const record = closedObject(value, 'engine', ENGINE_KEYS);
  return {
    version: assertString(record.version, 'engine.version'),
    digest: assertSha256Hex(record.digest, 'engine.digest'),
  };
}

function parseProvenance(value: unknown): PromotionProvenance {
  const record = closedObject(value, 'provenance', PROVENANCE_KEYS);
  if (
    record.inputs !== 'caller-supplied-unauthenticated' ||
    record.research !== 'agent-advisory-unattested' ||
    record.approval !== 'separate-human-authorization-required' ||
    record.completeness !== 'unverified'
  )
    throw new Error('provenance must not claim authenticated inputs or review');
  return {
    inputs: 'caller-supplied-unauthenticated',
    research: 'agent-advisory-unattested',
    approval: 'separate-human-authorization-required',
    completeness: 'unverified',
  };
}

function closedObject(
  value: unknown,
  label: string,
  keys: readonly string[],
  optionalKeys: readonly string[] = [],
): Record<string, unknown> {
  if (!isPlainObject(value)) throw new Error(`${label} must be a plain object`);
  const allowed = new Set([...keys, ...optionalKeys]);
  for (const key of Object.keys(value))
    if (!allowed.has(key))
      throw new Error(`${label} has unknown field: ${key}`);
  for (const key of keys)
    if (!Object.hasOwn(value, key))
      throw new Error(`${label} is missing field: ${key}`);
  return value;
}

function relevantInputFingerprintFrom(
  inputs: readonly PromotionInput[],
): string {
  return sha256Hex(
    canonicalJson({
      schemaVersion: PROMOTION_REPORT_SCHEMA_VERSION,
      kind: 'insights-promotion-relevant-inputs',
      inputs: inputs.map(({ path, kind, sha256, deleted }) => ({
        path,
        kind,
        sha256,
        ...(deleted === true ? { deleted: true } : {}),
      })),
    }),
  );
}

/**
 * Deterministic fingerprint over the exact sorted relevant-input set. Callers
 * still own provenance; this only binds path, kind and content digest.
 */
export function promotionRelevantInputFingerprint(
  inputs: readonly PromotionInput[],
): string {
  const parsed = parseRelevantInputs(inputs, 'relevantInputs', false);
  parsed.sort(comparePaths);
  return relevantInputFingerprintFrom(parsed);
}

function reviewedRelevantInputFingerprintFrom(
  content: PromotionReportContent,
): string {
  return sha256Hex(
    canonicalJson({
      schemaVersion: content.schemaVersion,
      kind: content.kind,
      target: content.target,
      intendedUse: content.intendedUse,
      reviewProvider: content.reviewProvider,
      relevantInputs: content.relevantInputs,
      relevantInputFingerprint: content.relevantInputFingerprint,
      metadata: content.metadata,
      bundle: content.bundle,
      targetFingerprint: content.targetFingerprint,
      sourceClosure: {
        fingerprint: content.sourceClosure.fingerprint,
        completeness: content.sourceClosure.completeness,
      },
      validator: {
        version: content.validation.validatorVersion,
        digest: content.validation.validatorDigest,
      },
      evidenceDigest: content.evidenceDigest,
      engine: content.engine,
      promptPolicyDigest: content.promptPolicyDigest,
      schemaPolicyDigest: content.schemaPolicyDigest,
      modelConfigDigest: content.modelConfigDigest,
      enforcementPolicyDigest: content.enforcementPolicyDigest,
    }),
  );
}

function reportIdFrom(content: PromotionReportContent): string {
  return `${PROMOTION_REPORT_ID_PREFIX}${sha256Hex(canonicalJson(content))}`;
}

function deepFreeze<T>(value: T): T {
  if (value !== null && typeof value === 'object' && !Object.isFrozen(value)) {
    Object.freeze(value);
    for (const child of Object.values(value as Record<string, unknown>))
      deepFreeze(child);
  }
  return value;
}

function assertCurrentState(value: unknown): PromotionCurrentState {
  const record = closedObject(value, 'current', CURRENT_STATE_KEYS);
  return {
    target: assertTarget(record.target),
    candidateRevision: assertCommit(
      record.candidateRevision,
      'current.candidateRevision',
    ),
    baseRevision: assertCommit(record.baseRevision, 'current.baseRevision'),
    intendedUse: parseIntendedUse(record.intendedUse, 'current.intendedUse'),
    reviewProvider: parseReviewProvider(record.reviewProvider),
    relevantInputFingerprint: assertSha256Hex(
      record.relevantInputFingerprint,
      'current.relevantInputFingerprint',
    ),
    reviewedRelevantInputFingerprint: assertSha256Hex(
      record.reviewedRelevantInputFingerprint,
      'current.reviewedRelevantInputFingerprint',
    ),
    metadataSha256: assertSha256Hex(
      record.metadataSha256,
      'current.metadataSha256',
    ),
    bundleVersion: assertString(record.bundleVersion, 'current.bundleVersion'),
    bundleSha256: assertSha256Hex(record.bundleSha256, 'current.bundleSha256'),
    targetFingerprint: assertSha256Hex(
      record.targetFingerprint,
      'current.targetFingerprint',
    ),
    sourceClosureFingerprint: assertSha256Hex(
      record.sourceClosureFingerprint,
      'current.sourceClosureFingerprint',
    ),
  };
}

function statusReasonFor(
  status: PromotionReportStatus,
  supplied: unknown,
): string {
  if (supplied !== undefined)
    return assertStatusReason(supplied, 'statusReason');
  if (status === 'current') return 'CURRENT';
  throw new Error(
    'non-current reports require a machine-readable statusReason',
  );
}

/**
 * Build one immutable report. Throws on malformed, duplicate, missing or
 * internally inconsistent input; it never fabricates an empty report.
 *
 * All digests and revisions are caller-supplied. This pure builder does not
 * authenticate provenance, reviewer identity, source truth or closure
 * completeness, and a current report is not an approval.
 */
export function buildPromotionReport(
  input: PromotionReportInput,
): PromotionReport {
  const record = closedObject(
    input,
    'promotion report input',
    REPORT_INPUT_KEYS,
    REPORT_INPUT_OPTIONAL_KEYS,
  );
  const target = assertTarget(record.target);
  const candidateRevision = assertCommit(
    record.candidateRevision,
    'candidateRevision',
  );
  const baseRevision = assertCommit(record.baseRevision, 'baseRevision');
  if (candidateRevision === baseRevision)
    throw new Error('candidateRevision must differ from baseRevision');
  const intendedUse = parseIntendedUse(record.intendedUse);
  const reviewProvider = parseReviewProvider(record.reviewProvider);
  if (
    intendedUse === 'real-approval' &&
    (reviewProvider.kind !== 'omp' || reviewProvider.production !== true)
  )
    throw new Error('real-approval requires a production OMP review provider');
  const relevantInputs = parseRelevantInputs(
    record.relevantInputs,
    'relevantInputs',
    false,
  ).sort(comparePaths);
  const metadata = parseMetadata(record.metadata);
  const bundle = parseBundle(record.bundle);
  const targetFingerprint = assertSha256Hex(
    record.targetFingerprint,
    'targetFingerprint',
  );
  const sourceClosure = parseSourceClosure(record.sourceClosure);
  if (sourceClosure.revision !== candidateRevision)
    throw new Error(
      'sourceClosure.revision must equal the evaluated candidate revision',
    );
  const validation = parseValidation(record.validation);
  const evidenceDigest = assertSha256Hex(
    record.evidenceDigest,
    'evidenceDigest',
  );
  const engine = parseEngine(record.engine);
  const promptPolicyDigest = assertSha256Hex(
    record.promptPolicyDigest,
    'promptPolicyDigest',
  );
  const schemaPolicyDigest = assertSha256Hex(
    record.schemaPolicyDigest,
    'schemaPolicyDigest',
  );
  const modelConfigDigest = assertSha256Hex(
    record.modelConfigDigest,
    'modelConfigDigest',
  );
  const enforcementPolicyDigest = assertSha256Hex(
    record.enforcementPolicyDigest,
    'enforcementPolicyDigest',
  );
  const researchInput = parseResearchInput(record.research);
  const research: PromotionResearch = {
    ...researchInput,
    resultSha256: sha256Hex(researchInput.result),
  };
  const createdAtIso = assertIso(record.createdAtIso, 'createdAtIso');
  const expiresAtIso = assertIso(record.expiresAtIso, 'expiresAtIso');
  if (Date.parse(expiresAtIso) <= Date.parse(createdAtIso))
    throw new Error('expiresAtIso must be after createdAtIso');

  const status: PromotionReportStatus =
    record.status === undefined
      ? 'current'
      : record.status === 'current' ||
          record.status === 'stale' ||
          record.status === 'invalid' ||
          record.status === 'error'
        ? record.status
        : (() => {
            throw new Error('status is not recognized');
          })();
  const statusReason = statusReasonFor(status, record.statusReason);
  if (status === 'current') {
    if (validation.status !== 'passed')
      throw new Error('a current report requires a passed validation result');
    if (research.status !== 'completed')
      throw new Error('a current report requires completed agent research');
  }

  const base: PromotionReportContent = {
    schemaVersion: PROMOTION_REPORT_SCHEMA_VERSION,
    kind: PROMOTION_REPORT_KIND,
    target,
    candidateRevision,
    baseRevision,
    intendedUse,
    reviewProvider,
    relevantInputs,
    relevantInputFingerprint: relevantInputFingerprintFrom(relevantInputs),
    metadata,
    bundle,
    targetFingerprint,
    sourceClosure,
    validation,
    evidenceDigest,
    engine,
    promptPolicyDigest,
    schemaPolicyDigest,
    modelConfigDigest,
    enforcementPolicyDigest,
    research,
    reviewedRelevantInputFingerprint: '',
    createdAtIso,
    expiresAtIso,
    status,
    statusReason,
    provenance: {
      inputs: 'caller-supplied-unauthenticated',
      research: 'agent-advisory-unattested',
      approval: 'separate-human-authorization-required',
      completeness: 'unverified',
    },
  };
  const content: PromotionReportContent = {
    ...base,
    reviewedRelevantInputFingerprint:
      reviewedRelevantInputFingerprintFrom(base),
  };
  return deepFreeze<PromotionReport>({
    ...content,
    reportId: reportIdFrom(content),
  });
}

function parseReport(value: unknown): PromotionReport {
  const record = closedObject(value, 'promotion report', REPORT_KEYS);
  if (record.schemaVersion !== PROMOTION_REPORT_SCHEMA_VERSION)
    throw new Error('schemaVersion is not supported');
  if (record.kind !== PROMOTION_REPORT_KIND)
    throw new Error('kind is not a promotion report');
  const reportId = record.reportId;
  if (typeof reportId !== 'string' || !REPORT_ID.test(reportId))
    throw new Error('reportId must be rpt-<64 lowercase hex>');
  const target = assertTarget(record.target);
  const candidateRevision = assertCommit(
    record.candidateRevision,
    'candidateRevision',
  );
  const baseRevision = assertCommit(record.baseRevision, 'baseRevision');
  const intendedUse = parseIntendedUse(record.intendedUse);
  const reviewProvider = parseReviewProvider(record.reviewProvider);
  const relevantInputs = parseRelevantInputs(
    record.relevantInputs,
    'relevantInputs',
    true,
  );
  const metadata = parseMetadata(record.metadata);
  const bundle = parseBundle(record.bundle);
  const targetFingerprint = assertSha256Hex(
    record.targetFingerprint,
    'targetFingerprint',
  );
  const sourceClosure = parseSourceClosure(record.sourceClosure);
  const validation = parseValidation(record.validation);
  const evidenceDigest = assertSha256Hex(
    record.evidenceDigest,
    'evidenceDigest',
  );
  const engine = parseEngine(record.engine);
  const promptPolicyDigest = assertSha256Hex(
    record.promptPolicyDigest,
    'promptPolicyDigest',
  );
  const schemaPolicyDigest = assertSha256Hex(
    record.schemaPolicyDigest,
    'schemaPolicyDigest',
  );
  const modelConfigDigest = assertSha256Hex(
    record.modelConfigDigest,
    'modelConfigDigest',
  );
  const enforcementPolicyDigest = assertSha256Hex(
    record.enforcementPolicyDigest,
    'enforcementPolicyDigest',
  );
  const research = parseResearch(record.research);
  const createdAtIso = assertIso(record.createdAtIso, 'createdAtIso');
  const expiresAtIso = assertIso(record.expiresAtIso, 'expiresAtIso');
  if (Date.parse(expiresAtIso) <= Date.parse(createdAtIso))
    throw new Error('expiresAtIso must be after createdAtIso');
  if (
    record.status !== 'current' &&
    record.status !== 'stale' &&
    record.status !== 'invalid' &&
    record.status !== 'error'
  )
    throw new Error('status is not recognized');
  return {
    schemaVersion: PROMOTION_REPORT_SCHEMA_VERSION,
    kind: PROMOTION_REPORT_KIND,
    reportId,
    target,
    candidateRevision,
    baseRevision,
    intendedUse,
    reviewProvider,
    relevantInputs,
    relevantInputFingerprint: assertSha256Hex(
      record.relevantInputFingerprint,
      'relevantInputFingerprint',
    ),
    metadata,
    bundle,
    targetFingerprint,
    sourceClosure,
    validation,
    evidenceDigest,
    engine,
    promptPolicyDigest,
    schemaPolicyDigest,
    modelConfigDigest,
    enforcementPolicyDigest,
    research,
    reviewedRelevantInputFingerprint: assertSha256Hex(
      record.reviewedRelevantInputFingerprint,
      'reviewedRelevantInputFingerprint',
    ),
    createdAtIso,
    expiresAtIso,
    status: record.status,
    statusReason: assertStatusReason(record.statusReason, 'statusReason'),
    provenance: parseProvenance(record.provenance),
  };
}

/** Canonical bytes of the complete report, including its non-self-referential ID. */
export function promotionReportJson(report: PromotionReport): string {
  return canonicalJson(report);
}

/** SHA-256 of the complete canonical report bytes. */
export function promotionReportDigest(report: PromotionReport): string {
  return sha256Hex(promotionReportJson(report));
}

function sameTarget(a: PromotionTarget, b: PromotionTarget): boolean {
  return (
    a.repository === b.repository &&
    a.candidateBranch === b.candidateBranch &&
    a.baseBranch === b.baseBranch &&
    a.channel === b.channel
  );
}

function sameReviewProvider(
  a: PromotionReviewProvider,
  b: PromotionReviewProvider,
): boolean {
  return (
    a.kind === b.kind &&
    a.production === b.production &&
    a.identityDigest === b.identityDigest
  );
}

function emptyVerification(
  status: PromotionReportVerificationStatus,
  reasons: string[],
): PromotionReportVerification {
  return {
    integrityOk: false,
    authorizes: false,
    verificationKind: 'unsigned-integrity-only',
    status,
    reasons,
    reportId: null,
    reportDigest: null,
    relevantInputFingerprint: null,
    reviewedRelevantInputFingerprint: null,
    expiresAtIso: null,
  };
}

/**
 * Verify canonical integrity, pinned identity, expiry, status, and exact
 * current refs/target for an UNSIGNED report.
 *
 * `integrityOk` is true only for a structurally sound, unexpired, non-error,
 * passed `current` report whose target, candidate/base revisions, relevant
 * input fingerprint and compiled/source identities exactly match the supplied
 * current state. This result is integrity-only (`authorizes: false`); it is
 * not authentication, reviewer approval or promotion authorization. A
 * real-approval report backed by a fake/non-production provider is invalid;
 * controlled-test reports still require the signed-envelope gate, which never
 * marks them approvable. Use `verifyPromotionReportEnvelope` for signer
 * authentication. Current state and complete source closure must come from
 * independent trusted resolution, not from the report itself. Report-internal
 * hashes are recomputed; caller-supplied metadata, bundle, source-closure,
 * validator, evidence and policy digests are format-checked and current-state
 * compared, not recomputed from bytes here.
 */
export function verifyPromotionReportIntegrity(
  value: unknown,
  options: PromotionVerificationOptions,
): PromotionReportVerification {
  if (value === null || value === undefined)
    return emptyVerification('missing', ['PROMOTION_REPORT_MISSING']);

  let report: PromotionReport;
  try {
    report = parseReport(value);
  } catch (error) {
    return emptyVerification('invalid', [
      `PROMOTION_REPORT_MALFORMED:${errorMessage(error)}`,
    ]);
  }

  const reasons: string[] = [];
  const { reportId: _reportId, ...content } = report;
  const reportDigest = sha256Hex(canonicalJson(report));

  if (report.reportId !== reportIdFrom(content))
    reasons.push('PROMOTION_REPORT_ID_MISMATCH');
  if (
    report.relevantInputFingerprint !==
    relevantInputFingerprintFrom(report.relevantInputs)
  )
    reasons.push('PROMOTION_RELEVANT_INPUT_FINGERPRINT_MISMATCH');
  if (
    report.reviewedRelevantInputFingerprint !==
    reviewedRelevantInputFingerprintFrom(report)
  )
    reasons.push('PROMOTION_REVIEWED_FINGERPRINT_MISMATCH');
  if (report.research.resultSha256 !== sha256Hex(report.research.result))
    reasons.push('PROMOTION_RESEARCH_RESULT_DIGEST_MISMATCH');
  if (report.candidateRevision === report.baseRevision)
    reasons.push('PROMOTION_REVISIONS_EQUAL');
  if (report.sourceClosure.revision !== report.candidateRevision)
    reasons.push('PROMOTION_SOURCE_CLOSURE_REVISION_MISMATCH');

  if (
    !isPlainObject(options) ||
    typeof options.nowMs !== 'number' ||
    !Number.isFinite(options.nowMs) ||
    options.nowMs < 0
  )
    return {
      ...emptyVerification('invalid', [...reasons, 'PROMOTION_CLOCK_INVALID']),
      reportId: report.reportId,
      reportDigest,
      relevantInputFingerprint: report.relevantInputFingerprint,
      reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
      expiresAtIso: report.expiresAtIso,
    };

  let current: PromotionCurrentState;
  try {
    current = assertCurrentState(options.current);
  } catch (error) {
    return {
      ...emptyVerification('invalid', [
        ...reasons,
        `PROMOTION_CURRENT_STATE_MALFORMED:${errorMessage(error)}`,
      ]),
      reportId: report.reportId,
      reportDigest,
      relevantInputFingerprint: report.relevantInputFingerprint,
      reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
      expiresAtIso: report.expiresAtIso,
    };
  }

  if (options.expectedReportId !== undefined) {
    if (
      typeof options.expectedReportId !== 'string' ||
      !REPORT_ID.test(options.expectedReportId)
    )
      reasons.push('PROMOTION_EXPECTED_REPORT_ID_INVALID');
    else if (report.reportId !== options.expectedReportId)
      reasons.push('PROMOTION_REPORT_ID_PIN_MISMATCH');
  }
  if (options.expectedReportDigest !== undefined) {
    if (
      typeof options.expectedReportDigest !== 'string' ||
      !isSha256Hex(options.expectedReportDigest)
    )
      reasons.push('PROMOTION_EXPECTED_REPORT_DIGEST_INVALID');
    else if (reportDigest !== options.expectedReportDigest)
      reasons.push('PROMOTION_REPORT_DIGEST_PIN_MISMATCH');
  }

  if (
    report.intendedUse === 'real-approval' &&
    (report.reviewProvider.kind !== 'omp' ||
      report.reviewProvider.production !== true)
  )
    reasons.push('PROMOTION_REAL_APPROVAL_PROVIDER_INVALID');

  let invalid = reasons.length > 0;
  let error = false;
  let stale = false;

  if (report.status === 'error') {
    error = true;
    reasons.push('PROMOTION_REPORT_STATUS_ERROR');
  } else if (report.status === 'stale') {
    stale = true;
    reasons.push('PROMOTION_REPORT_STATUS_STALE');
  } else if (report.status === 'invalid') {
    invalid = true;
    reasons.push('PROMOTION_REPORT_STATUS_INVALID');
  }

  if (options.nowMs < Date.parse(report.createdAtIso)) {
    invalid = true;
    reasons.push('PROMOTION_REPORT_NOT_YET_VALID');
  }
  if (options.nowMs >= Date.parse(report.expiresAtIso)) {
    invalid = true;
    reasons.push('PROMOTION_REPORT_EXPIRED');
  }

  if (!sameTarget(report.target, current.target)) {
    invalid = true;
    reasons.push('PROMOTION_TARGET_MISMATCH');
  }
  if (report.intendedUse !== current.intendedUse) {
    stale = true;
    reasons.push('PROMOTION_INTENDED_USE_STALE');
  }
  if (!sameReviewProvider(report.reviewProvider, current.reviewProvider)) {
    stale = true;
    reasons.push('PROMOTION_REVIEW_PROVIDER_STALE');
  }
  if (report.candidateRevision !== current.candidateRevision) {
    stale = true;
    reasons.push('PROMOTION_CANDIDATE_REVISION_STALE');
  }
  if (report.baseRevision !== current.baseRevision) {
    stale = true;
    reasons.push('PROMOTION_BASE_REVISION_STALE');
  }
  if (report.relevantInputFingerprint !== current.relevantInputFingerprint) {
    stale = true;
    reasons.push('PROMOTION_RELEVANT_INPUTS_STALE');
  }
  if (
    report.reviewedRelevantInputFingerprint !==
    current.reviewedRelevantInputFingerprint
  ) {
    stale = true;
    reasons.push('PROMOTION_REVIEWED_INPUTS_STALE');
  }
  if (report.metadata.sha256 !== current.metadataSha256) {
    stale = true;
    reasons.push('PROMOTION_METADATA_STALE');
  }
  if (
    report.bundle.version !== current.bundleVersion ||
    report.bundle.sha256 !== current.bundleSha256
  ) {
    stale = true;
    reasons.push('PROMOTION_BUNDLE_STALE');
  }
  if (report.targetFingerprint !== current.targetFingerprint) {
    stale = true;
    reasons.push('PROMOTION_TARGET_FINGERPRINT_STALE');
  }
  if (report.sourceClosure.fingerprint !== current.sourceClosureFingerprint) {
    stale = true;
    reasons.push('PROMOTION_SOURCE_CLOSURE_STALE');
  }

  if (report.validation.status === 'error') {
    error = true;
    reasons.push('PROMOTION_VALIDATION_ERROR');
  } else if (report.validation.status !== 'passed') {
    invalid = true;
    reasons.push('PROMOTION_VALIDATION_NOT_PASSED');
  }
  if (report.research.status === 'error') {
    error = true;
    reasons.push('PROMOTION_RESEARCH_ERROR');
  } else if (report.research.status !== 'completed') {
    invalid = true;
    reasons.push('PROMOTION_RESEARCH_NOT_COMPLETED');
  }

  const status: PromotionReportVerificationStatus = invalid
    ? 'invalid'
    : error
      ? 'error'
      : stale
        ? 'stale'
        : 'current';

  return {
    integrityOk: status === 'current' && reasons.length === 0,
    authorizes: false,
    verificationKind: 'unsigned-integrity-only',
    status,
    reasons,
    reportId: report.reportId,
    reportDigest,
    relevantInputFingerprint: report.relevantInputFingerprint,
    reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
    expiresAtIso: report.expiresAtIso,
  };
}

function assertSignerId(value: unknown, label: string): string {
  const signerId = assertString(value, label);
  if (!SIGNER_ID.test(signerId))
    throw new Error(`${label} must be a bounded signer identity`);
  return signerId;
}

function loadPrivateKey(value: unknown, label: string): KeyObject {
  if (
    typeof value !== 'string' ||
    value.trim().length === 0 ||
    value.length > 16_384
  )
    throw new Error(`${label} must be an Ed25519 private key PEM`);
  let key: KeyObject;
  try {
    key = createPrivateKey(value);
  } catch {
    throw new Error(`${label} is not a valid private key`);
  }
  if (key.asymmetricKeyType !== 'ed25519')
    throw new Error(`${label} must be an Ed25519 key`);
  return key;
}

function loadPublicKey(value: unknown, label: string): KeyObject {
  if (
    typeof value !== 'string' ||
    value.trim().length === 0 ||
    value.length > 16_384
  )
    throw new Error(`${label} must be an Ed25519 public key PEM`);
  let key: KeyObject;
  try {
    key = createPublicKey(value);
  } catch {
    throw new Error(`${label} is not a valid public key`);
  }
  if (key.asymmetricKeyType !== 'ed25519')
    throw new Error(`${label} must be an Ed25519 key`);
  return key;
}

function publicKeyDigest(key: KeyObject): string {
  return sha256Hex(key.export({ type: 'spki', format: 'der' }));
}

/**
 * Domain-separated canonical payload. It binds the complete report bytes plus
 * the enrolled signer identity and public-key digest. A valid signature proves
 * possession of the enrolled key, never evidence or research truth.
 */
function signaturePayload(
  report: PromotionReport,
  signerId: string,
  publicKeySha256: string,
): Buffer {
  return Buffer.from(
    canonicalJson({
      domain: PROMOTION_REPORT_SIGNATURE_DOMAIN,
      signerId,
      publicKeySha256,
      report,
    }),
    'utf8',
  );
}

function assertReportIntegrity(report: PromotionReport): void {
  const { reportId, ...content } = report;
  if (reportId !== reportIdFrom(content))
    throw new Error('reportId does not match canonical report content');
  if (report.candidateRevision === report.baseRevision)
    throw new Error('candidateRevision must differ from baseRevision');
  if (report.sourceClosure.revision !== report.candidateRevision)
    throw new Error('sourceClosure.revision must equal candidateRevision');
  if (
    report.intendedUse === 'real-approval' &&
    (report.reviewProvider.kind !== 'omp' ||
      report.reviewProvider.production !== true)
  )
    throw new Error('real-approval requires a production OMP review provider');
  if (
    report.status === 'current' &&
    (report.validation.status !== 'passed' ||
      report.research.status !== 'completed')
  )
    throw new Error(
      'a current report requires passed validation and completed research',
    );
  if (
    report.relevantInputFingerprint !==
    relevantInputFingerprintFrom(report.relevantInputs)
  )
    throw new Error('relevantInputFingerprint does not match the inputs');
  if (
    report.reviewedRelevantInputFingerprint !==
    reviewedRelevantInputFingerprintFrom(report)
  )
    throw new Error(
      'reviewedRelevantInputFingerprint does not match the report identities',
    );
  if (report.research.resultSha256 !== sha256Hex(report.research.result))
    throw new Error('research.resultSha256 does not match the result bytes');
}

function parseSignature(value: unknown): PromotionReportSignature {
  const record = closedObject(value, 'signature', SIGNATURE_KEYS);
  if (record.algorithm !== PROMOTION_REPORT_SIGNATURE_ALGORITHM)
    throw new Error('signature.algorithm must be ed25519');
  if (record.domain !== PROMOTION_REPORT_SIGNATURE_DOMAIN)
    throw new Error('signature.domain is not recognized');
  if (
    typeof record.signatureBase64 !== 'string' ||
    !SIGNATURE_BASE64.test(record.signatureBase64) ||
    Buffer.from(record.signatureBase64, 'base64').toString('base64') !==
      record.signatureBase64
  )
    throw new Error('signature.signatureBase64 is not a canonical signature');
  return {
    algorithm: PROMOTION_REPORT_SIGNATURE_ALGORITHM,
    domain: PROMOTION_REPORT_SIGNATURE_DOMAIN,
    signerId: assertSignerId(record.signerId, 'signature.signerId'),
    publicKeySha256: assertSha256Hex(
      record.publicKeySha256,
      'signature.publicKeySha256',
    ),
    signatureBase64: record.signatureBase64,
  };
}

function parseEnvelope(value: unknown): PromotionReportEnvelope {
  const record = closedObject(
    value,
    'promotion report envelope',
    ENVELOPE_KEYS,
  );
  if (record.schemaVersion !== PROMOTION_REPORT_ENVELOPE_SCHEMA_VERSION)
    throw new Error('envelope schemaVersion is not supported');
  if (record.kind !== PROMOTION_REPORT_ENVELOPE_KIND)
    throw new Error('kind is not a promotion report envelope');
  return {
    schemaVersion: PROMOTION_REPORT_ENVELOPE_SCHEMA_VERSION,
    kind: PROMOTION_REPORT_ENVELOPE_KIND,
    report: parseReport(record.report),
    signature: parseSignature(record.signature),
  };
}

interface EnrolledSigner {
  readonly key: KeyObject;
  readonly publicKeySha256: string;
  readonly targets: readonly PromotionTarget[];
}

interface ParsedSignerEnrollment {
  readonly signers: Map<string, EnrolledSigner>;
  readonly revokedSignerIds: Set<string>;
  readonly revokedPublicKeySha256: Set<string>;
}

function parseEnrollment(value: unknown): ParsedSignerEnrollment {
  const record = closedObject(
    value,
    'enrollment',
    ENROLLMENT_KEYS,
    ENROLLMENT_OPTIONAL_KEYS,
  );
  if (!Array.isArray(record.signers) || record.signers.length > 64)
    throw new Error('enrollment.signers must be an array of at most 64 keys');
  const signers = new Map<string, EnrolledSigner>();
  const signerByPublicKey = new Map<string, string>();
  for (let index = 0; index < record.signers.length; index++) {
    const entry = closedObject(
      record.signers[index],
      `enrollment.signers[${index}]`,
      SIGNER_KEY_KEYS,
    );
    const signerId = assertSignerId(
      entry.signerId,
      `enrollment.signers[${index}].signerId`,
    );
    if (signers.has(signerId))
      throw new Error(`duplicate enrolled signer: ${signerId}`);
    if (
      !Array.isArray(entry.targets) ||
      entry.targets.length === 0 ||
      entry.targets.length > MAX_SIGNER_TARGETS
    )
      throw new Error(
        `enrollment.signers[${index}].targets must contain 1-${MAX_SIGNER_TARGETS} targets`,
      );
    const targets: PromotionTarget[] = [];
    for (
      let targetIndex = 0;
      targetIndex < entry.targets.length;
      targetIndex++
    ) {
      const target = assertTarget(entry.targets[targetIndex]);
      if (targets.some((existing) => sameTarget(existing, target)))
        throw new Error(
          `enrollment.signers[${index}] contains a duplicate target`,
        );
      targets.push(target);
    }
    const key = loadPublicKey(
      entry.publicKeyPem,
      `enrollment.signers[${index}].publicKeyPem`,
    );
    const publicKeySha256 = publicKeyDigest(key);
    const existingSigner = signerByPublicKey.get(publicKeySha256);
    if (existingSigner !== undefined)
      throw new Error(
        `duplicate enrolled public key: ${signerId} aliases ${existingSigner}`,
      );
    signerByPublicKey.set(publicKeySha256, signerId);
    signers.set(signerId, { key, publicKeySha256, targets });
  }
  if (!Array.isArray(record.revokedSignerIds))
    throw new Error('enrollment.revokedSignerIds must be an array');
  const revokedSignerIds = new Set<string>();
  for (let index = 0; index < record.revokedSignerIds.length; index++) {
    const signerId = assertSignerId(
      record.revokedSignerIds[index],
      `enrollment.revokedSignerIds[${index}]`,
    );
    if (revokedSignerIds.has(signerId))
      throw new Error(`duplicate revoked signer: ${signerId}`);
    revokedSignerIds.add(signerId);
  }
  const revokedPublicKeySha256 = new Set<string>();
  if (record.revokedPublicKeySha256 !== undefined) {
    if (!Array.isArray(record.revokedPublicKeySha256))
      throw new Error('enrollment.revokedPublicKeySha256 must be an array');
    for (let index = 0; index < record.revokedPublicKeySha256.length; index++) {
      const digest = assertSha256Hex(
        record.revokedPublicKeySha256[index],
        `enrollment.revokedPublicKeySha256[${index}]`,
      );
      if (revokedPublicKeySha256.has(digest))
        throw new Error(`duplicate revoked public key: ${digest}`);
      revokedPublicKeySha256.add(digest);
    }
  }
  for (const [signerId, signer] of signers)
    if (revokedSignerIds.has(signerId))
      revokedPublicKeySha256.add(signer.publicKeySha256);
  return { signers, revokedSignerIds, revokedPublicKeySha256 };
}

function emptyEnvelopeVerification(
  status: PromotionReportVerificationStatus,
  reasons: string[],
): PromotionReportEnvelopeVerification {
  return {
    ...emptyVerification(status, reasons),
    verificationKind: 'signed-envelope',
    ok: false,
    signerId: null,
    signatureVerified: false,
  };
}

/**
 * Sign one canonical report with an Ed25519 key. The caller must obtain the
 * private key from protected deployment configuration; signers hold no GitHub
 * write access. Signing does not authenticate the inputs or research claims.
 */
export function signPromotionReport(
  options: SignPromotionReportOptions,
): PromotionReportEnvelope {
  const record = closedObject(options, 'sign options', SIGN_OPTIONS_KEYS);
  const report = parseReport(record.report);
  assertReportIntegrity(report);
  const signerId = assertSignerId(record.signerId, 'signerId');
  const privateKey = loadPrivateKey(record.privateKeyPem, 'privateKeyPem');
  const publicKeySha256 = publicKeyDigest(createPublicKey(privateKey));
  const signatureBase64 = signBytes(
    null,
    signaturePayload(report, signerId, publicKeySha256),
    privateKey,
  ).toString('base64');
  return deepFreeze<PromotionReportEnvelope>({
    schemaVersion: PROMOTION_REPORT_ENVELOPE_SCHEMA_VERSION,
    kind: PROMOTION_REPORT_ENVELOPE_KIND,
    report,
    signature: {
      algorithm: PROMOTION_REPORT_SIGNATURE_ALGORITHM,
      domain: PROMOTION_REPORT_SIGNATURE_DOMAIN,
      signerId,
      publicKeySha256,
      signatureBase64,
    },
  });
}

/**
 * Verify a signed envelope against target-scoped protected signer enrollment,
 * optional pinned report identity, exact current target/refs and time.
 * Missing/invalid keys, unknown/revoked signers, revoked-key aliases,
 * target-scope mismatches, invalid signatures, malformed reports, not-yet-valid
 * timestamps and expiry all fail closed. Controlled-test reports and reports
 * from fake/non-production providers remain signature-verifiable but are never
 * approvable. `ok` is signed-envelope acceptance only (`authorizes: false`); it
 * is not evidence truth, independent review or publication authorization.
 * Current state and complete source closure must be resolved independently of
 * the report.
 */
export function verifyPromotionReportEnvelope(
  value: unknown,
  options: PromotionEnvelopeVerificationOptions,
): PromotionReportEnvelopeVerification {
  if (value === null || value === undefined)
    return emptyEnvelopeVerification('missing', [
      'PROMOTION_REPORT_ENVELOPE_MISSING',
    ]);

  let envelope: PromotionReportEnvelope;
  try {
    envelope = parseEnvelope(value);
  } catch (error) {
    return emptyEnvelopeVerification('invalid', [
      `PROMOTION_REPORT_ENVELOPE_MALFORMED:${errorMessage(error)}`,
    ]);
  }

  const reportVerification = verifyPromotionReportIntegrity(
    envelope.report,
    options,
  );
  const reasons = [...reportVerification.reasons];
  let reportNotApprovable = false;
  if (envelope.report.intendedUse !== 'real-approval') {
    reportNotApprovable = true;
    reasons.push('PROMOTION_REPORT_CONTROLLED_TEST_NOT_APPROVABLE');
  }
  if (
    envelope.report.reviewProvider.kind !== 'omp' ||
    envelope.report.reviewProvider.production !== true
  ) {
    reportNotApprovable = true;
    reasons.push('PROMOTION_REVIEW_PROVIDER_NOT_APPROVABLE');
  }
  let signatureInvalid = false;
  let signatureVerified = false;

  let enrollment: ParsedSignerEnrollment | null = null;
  try {
    enrollment = parseEnrollment(
      isPlainObject(options) ? options.enrollment : undefined,
    );
  } catch (error) {
    signatureInvalid = true;
    reasons.push(`PROMOTION_ENROLLMENT_MALFORMED:${errorMessage(error)}`);
  }

  if (enrollment) {
    const signer = enrollment.signers.get(envelope.signature.signerId);
    if (!signer) {
      signatureInvalid = true;
      reasons.push('PROMOTION_SIGNER_UNKNOWN');
    } else if (enrollment.revokedSignerIds.has(envelope.signature.signerId)) {
      signatureInvalid = true;
      reasons.push('PROMOTION_SIGNER_REVOKED');
    } else if (enrollment.revokedPublicKeySha256.has(signer.publicKeySha256)) {
      signatureInvalid = true;
      reasons.push('PROMOTION_SIGNER_KEY_REVOKED');
    } else if (
      !signer.targets.some((target) =>
        sameTarget(target, envelope.report.target),
      )
    ) {
      signatureInvalid = true;
      reasons.push('PROMOTION_SIGNER_SCOPE_MISMATCH');
    } else if (signer.publicKeySha256 !== envelope.signature.publicKeySha256) {
      signatureInvalid = true;
      reasons.push('PROMOTION_SIGNATURE_KEY_MISMATCH');
    } else {
      const signature = Buffer.from(
        envelope.signature.signatureBase64,
        'base64',
      );
      const valid = verifyBytes(
        null,
        signaturePayload(
          envelope.report,
          envelope.signature.signerId,
          envelope.signature.publicKeySha256,
        ),
        signer.key,
        signature,
      );
      if (valid) {
        signatureVerified = true;
      } else {
        signatureInvalid = true;
        reasons.push('PROMOTION_SIGNATURE_INVALID');
      }
    }
  }

  const status: PromotionReportVerificationStatus =
    signatureInvalid || reportNotApprovable
      ? 'invalid'
      : reportVerification.status;
  return {
    ...reportVerification,
    verificationKind: 'signed-envelope',
    ok:
      status === 'current' &&
      reportVerification.integrityOk &&
      signatureVerified &&
      reasons.length === 0,
    status,
    reasons,
    signerId: envelope.signature.signerId,
    signatureVerified,
  };
}

/**
 * Authenticate an incoming envelope before any external state lookup: canonical
 * integrity, target scope, signer enrollment/revocation, Ed25519 signature and
 * expiry only. Approvability policy (controlled-test/fake providers) is left to
 * the full append check, which still requires independently resolved state.
 * The report-derived fields below are used only for this preliminary check and
 * must never substitute for trusted current state at append.
 */
export function verifyPromotionReportEnvelopePreflight(
  value: unknown,
  options: PromotionEnvelopePreflightOptions,
): { readonly ok: boolean; readonly reasons: readonly string[] } {
  if (value === null || value === undefined)
    return { ok: false, reasons: ['PROMOTION_REPORT_ENVELOPE_MISSING'] };
  let envelope: PromotionReportEnvelope;
  try {
    envelope = parseEnvelope(value);
  } catch (error) {
    return {
      ok: false,
      reasons: [`PROMOTION_REPORT_ENVELOPE_MALFORMED:${errorMessage(error)}`],
    };
  }
  const report = envelope.report;
  const verification = verifyPromotionReportEnvelope(envelope, {
    enrollment: options.enrollment,
    nowMs: options.nowMs,
    current: {
      target: options.target,
      candidateRevision: report.candidateRevision,
      baseRevision: report.baseRevision,
      intendedUse: report.intendedUse,
      reviewProvider: report.reviewProvider,
      relevantInputFingerprint: report.relevantInputFingerprint,
      reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
      metadataSha256: report.metadata.sha256,
      bundleVersion: report.bundle.version,
      bundleSha256: report.bundle.sha256,
      targetFingerprint: report.targetFingerprint,
      sourceClosureFingerprint: report.sourceClosure.fingerprint,
    },
  });
  const ok = verification.signatureVerified && verification.integrityOk;
  return { ok, reasons: ok ? [] : verification.reasons };
}
