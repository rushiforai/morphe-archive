// Executable plan-08 benchmark runner.
//
// `benchmark.ts` evaluates report bytes produced elsewhere. This module is the
// missing execution half: it runs the three fixed benchmark cases against
// injected providers, validates worker replies and reviewer decisions, and
// measures accuracy, tokens, wall time and failures.
//
// Everything that could silently manufacture a passing benchmark is an input:
// evidence packets, evidence citations (full commit + SHA-256), independently
// authored manual ground truth, manual baseline, thresholds, provenance and
// operator approval. The runner never reads Git, the dataset, the clock
// directly, or the network, and never retries or disposes the provider.
//
// Accuracy is measured against explicit manual ground truth findings, but only
// through an independently supplied manual adjudication of the exact provider
// output bytes. Citations alone never score: a proposal that merely repeats the
// required evidence IDs is worth nothing until a human adjudicator records that
// its statement is semantically supported by the ground truth. The converse
// also holds: a supported verdict scores only when each proposal identified by
// the adjudicator cites every one of the finding's required evidence IDs.
// Proposal indices refer to the zero-based order in the measured output. The
// adjudication binds to SHA-256 of the raw output, so a stale or mismatched
// adjudication fails the case. Collection retains those bytes for later
// finalization without calling the original provider again.
// Unexpected proposals lower accuracy. An adjudication may classify every
// proposal explicitly: attributed to a supported finding, in-scope but
// unexpected, or out-of-scope and ignored (documentary context that no scoped
// claim asks for). When it does, accuracy uses the reported partition and the
// partition must be complete and disjoint, so nothing can be silently dropped.
// Legacy adjudications without index lists keep the strict floor: every
// proposal not attributed to a supported finding is counted, even if the
// adjudicator understates it:
//
//   supported / (groundTruthFindings + unexpectedProposals)
//
// Missing or malformed adjudication fails closed: the affected case cannot
// receive a passing status. No model, heuristic, or AI judge is consulted.
// Manual statements are supplied as inputs, not persisted in the report.
//
// The produced report matches `BenchmarkReport` and is re-evaluated through
// `evaluateBenchmarkReport`, but a few contract gaps remain (see
// `BenchmarkRunResult.limitations`): the report schema has no field for manual
// ground-truth statements, per-finding adjudication, or provider cache/reasoning
// tokens, and `attempts` is always one per case because this runner performs no
// retries.

import {
  BENCHMARK_CASE_IDS,
  BENCHMARK_HARNESS_ID,
  BENCHMARK_HARNESS_VERSION,
  BENCHMARK_REPORT_KIND,
  BENCHMARK_CASES,
  evaluateBenchmarkReport,
  evaluateBenchmarkGate,
} from './benchmark';
import type {
  BenchmarkBaselineCase,
  BenchmarkCaseId,
  BenchmarkCaseMetrics,
  BenchmarkCaseResult,
  BenchmarkCaseThreshold,
  BenchmarkGateInput,
  BenchmarkEvaluation,
  BenchmarkEvidenceRef,
  BenchmarkReport,
  BenchmarkThresholds,
} from './benchmark';
import { readFileSync } from 'node:fs';
import { validateWorkerOutput } from './outputs';
import { redactDiagnostic } from './provider/omp';
import { sliceLines } from './evidence';
import { commitExists, readBlobAt } from './git';
import { parseReviewDecision } from './controller';
import { assertDatasetRelativePath, isPlainObject, sha256Hex } from './paths';
import { canonicalJson } from './publisher';
import type {
  Clock,
  EvidencePacket,
  OutputValidationStatus,
  PlannedTask,
  ProviderJobRequest,
  ProviderJobResult,
  ProviderLimits,
  ReviewProvider,
  UsageRecord,
  WorkerOutput,
} from './types';

const SHA256 = /^[0-9a-f]{64}$/;
const COMMIT = /^[0-9a-f]{40}$/;
const EVIDENCE_ID = /^ev-[a-z0-9][a-z0-9-]*$/;
const SELECTOR =
  /^[A-Za-z0-9][A-Za-z0-9._@:-]*\/[A-Za-z0-9][A-Za-z0-9._@:/-]*$/;
const ISO_TIMESTAMP =
  /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?(?:Z|[+-]\d{2}:\d{2})$/;

const MAX_BENCHMARK_OUTPUT_BYTES = 64 * 1024;
// Bound the complete private artifact before parsing, not only each reply. One
// ten-member matrix round produced ~5.6 MiB; the ceiling leaves headroom and
// still fails closed before an unbounded read.
export const MAX_BENCHMARK_COLLECTION_BYTES = 16 * 1024 * 1024;
const PROVIDER_ERROR = 'BENCHMARK_PROVIDER_ERROR';
const PROVIDER_THROWN = 'BENCHMARK_PROVIDER_THROWN';
const OUTPUT_TOO_LARGE = 'BENCHMARK_PROVIDER_OUTPUT_TOO_LARGE';

// Copy only contract fields and primitive values. Invalid values remain invalid
// so that the ordinary execution checks still fail closed.
function snapshotProviderResult(value: unknown): ProviderJobResult | null {
  if (!isPlainObject(value)) return null;
  const number = (item: unknown): number | null =>
    typeof item === 'number' && Number.isFinite(item) ? item : null;
  const usage = isPlainObject(value.usage) ? value.usage : {};
  const resolved = isPlainObject(value.resolvedModel)
    ? value.resolvedModel
    : null;
  const raw = typeof value.rawOutput === 'string' ? value.rawOutput : null;
  const oversized =
    raw !== null && Buffer.byteLength(raw, 'utf8') > MAX_BENCHMARK_OUTPUT_BYTES;
  return {
    status: (['completed', 'failed', 'timeout', 'cancelled'].includes(
      value.status as string,
    )
      ? value.status
      : null) as ProviderJobResult['status'],
    terminal: (typeof value.terminal === 'boolean'
      ? value.terminal
      : null) as boolean,
    rawOutput: oversized ? null : raw,
    usage: {
      requests: number(usage.requests),
      inputTokens: number(usage.inputTokens),
      outputTokens: number(usage.outputTokens),
      cacheReadTokens: number(usage.cacheReadTokens),
      cacheWriteTokens: number(usage.cacheWriteTokens),
      reasoningTokens: number(usage.reasoningTokens),
      totalTokens: number(usage.totalTokens),
      toolCalls: number(usage.toolCalls),
      costUsd:
        usage.completeness !== undefined && usage.completeness !== 'complete'
          ? null
          : usage.costUsd === null
            ? null
            : (number(usage.costUsd) ?? false),
      costUnknown:
        usage.completeness !== undefined && usage.completeness !== 'complete'
          ? true
          : typeof usage.costUnknown === 'boolean'
            ? usage.costUnknown
            : null,
      ...(usage.completeness === undefined
        ? {}
        : {
            completeness:
              usage.completeness === 'complete' ? 'complete' : 'lower-bound',
          }),
    } as UsageRecord,
    resolvedModel: resolved
      ? {
          role: (['extractor', 'analyst', 'reviewer'].includes(
            resolved.role as string,
          )
            ? resolved.role
            : null) as BenchmarkRunnerRole,
          selector: (typeof resolved.selector === 'string' &&
          resolved.selector.length <= 512
            ? resolved.selector
            : null) as string,
          modelId:
            typeof resolved.modelId === 'string' &&
            resolved.modelId.length <= 256
              ? resolved.modelId
              : null,
          usedFallback: (typeof resolved.usedFallback === 'boolean'
            ? resolved.usedFallback
            : null) as boolean,
        }
      : null,
    error:
      oversized || value.error === OUTPUT_TOO_LARGE
        ? OUTPUT_TOO_LARGE
        : typeof value.error === 'string' && value.error.length > 0
          ? PROVIDER_ERROR
          : null,
  };
}

const CASE_ID_SET = new Set<string>(BENCHMARK_CASE_IDS);
const CASE_SPEC_BY_ID = new Map(BENCHMARK_CASES.map((spec) => [spec.id, spec]));

export type BenchmarkRunnerRole = 'extractor' | 'analyst' | 'reviewer';

/** One manually authored assertion the provider output is scored against. */
export interface BenchmarkGroundTruthFinding {
  /** Stable local identifier used only in runner diagnostics. */
  id: string;
  /** Human-readable manual claim; audit context, never used as a score. */
  statement: string;
  /** Evidence IDs that any proposal asserting this finding must cite. */
  requiredEvidenceIds: string[];
}

export interface BenchmarkGroundTruthCase {
  caseId: BenchmarkCaseId;
  findings: BenchmarkGroundTruthFinding[];
  /** Independently authored expected decision for this case's reviewer fixture. */
  reviewerDecision?: 'accept' | 'reject' | 'defer';
}

/**
 * Independently authored manual ground truth. The runner requires this object
 * explicitly; it is never derived from provider output or the baseline.
 */
export interface BenchmarkGroundTruth {
  authoredBy: string;
  authoredAtIso: string;
  method: string;
  cases: BenchmarkGroundTruthCase[];
}

/** Explicit human verdict for one ground-truth finding against the raw output. */
export interface BenchmarkFindingAdjudication {
  findingId: string;
  verdict: 'supported' | 'not-supported';
  /** Zero-based indices of proposals asserting this finding. Required for
   * supported worker findings; forbidden for reviewer decisions. */
  proposalIndices?: number[];
}

/**
 * Manual adjudication of one case's exact provider output. `outputDigest` must
 * equal SHA-256 of the raw output string; a mismatch fails the case so an old
 * verdict cannot be reused for different bytes.
 */
export interface BenchmarkCaseAdjudication {
  caseId: BenchmarkCaseId;
  outputDigest: string;
  /** Proposals the adjudicator judged to assert no ground-truth finding. */
  unexpectedProposalCount: number;
  /**
   * Scoped-claim partition, optional. When present, `ignoredProposalIndices`
   * names proposals that assert claims outside every scoped class the case
   * asks about (documentary context only). Attributed + unexpected + ignored
   * must cover every proposal exactly once; `unexpectedProposalCount` must
   * equal `unexpectedProposalIndices.length`. When absent, every proposal that
   * is not attributed to a supported finding counts as unexpected.
   */
  unexpectedProposalIndices?: number[];
  ignoredProposalIndices?: number[];
  findings: BenchmarkFindingAdjudication[];
}

/**
 * Independently authored semantic adjudication. Optional at the input boundary
 * only so provider failures can still be measured; any case with a valid output
 * but absent, incomplete, or mismatched adjudication is a measured failure and
 * can never produce a passing report.
 */
export interface BenchmarkAdjudication {
  adjudicatedBy: string;
  adjudicatedAtIso: string;
  method: string;
  cases: BenchmarkCaseAdjudication[];
}

export interface BenchmarkCaseRunInput {
  caseId: BenchmarkCaseId;
  /** Exact packet sent to the provider; evidence must be supplied, not built here. */
  packet: EvidencePacket;
  /** Report citations for this case's required evidence. */
  evidence: BenchmarkEvidenceRef[];
  /** Proposed delta supplied to a reviewer, never generated from its response. */
  reviewerProposal?: WorkerOutput;
}

export interface BenchmarkRunInput {
  provider: ReviewProvider;
  /** Monotonic millisecond clock; must never move backwards during the run. */
  clock: Clock;
  role: BenchmarkRunnerRole;
  limits: ProviderLimits;
  provenance: BenchmarkReport['provenance'];
  /** Explicit operator approval; never generated or widened by the runner. */
  approval: BenchmarkReport['approval'];
  thresholds: BenchmarkThresholds;
  /** Explicit manual baseline; never derived from measured results. */
  baseline: BenchmarkReport['baseline'];
  groundTruth: BenchmarkGroundTruth;
  /** Explicit manual semantic adjudication; no citation-only fallback exists. */
  adjudication?: BenchmarkAdjudication;
  cases: BenchmarkCaseRunInput[];
  /** Each member runs all cases with its own provider and adjudication. */
  matrix?: Array<{
    role: BenchmarkRunnerRole;
    selector: string;
    provider: ReviewProvider;
    adjudication?: BenchmarkAdjudication;
  }>;
}

export interface BenchmarkCaseRun {
  caseId: BenchmarkCaseId;
  providerStatus: string | null;
  validationStatus: OutputValidationStatus | null;
  matchedFindingIds: string[];
  missingFindingIds: string[];
  unexpectedProposalCount: number;
  metrics: BenchmarkCaseMetrics;
  /** Raw provider usage, retained because the report cannot express all buckets. */
  usage: UsageRecord | null;
  failureReasons: string[];
}

export interface BenchmarkRunResult {
  ok: boolean;
  /** Stable sorted reasons; preflight reasons when no report was produced. */
  reasons: string[];
  /** Built report even when evaluation rejects it; null on preflight/clock failure. */
  report: BenchmarkReport | null;
  /** Canonical report bytes accepted by `evaluateBenchmarkReport`. */
  reportJson: string | null;
  evaluation: BenchmarkEvaluation | null;
  cases: BenchmarkCaseRun[];
  /** Contract gaps that callers must account for outside this runner. */
  limitations: string[];
}

const LIMITATIONS: readonly string[] = [
  'No real inference is performed by this module; the injected provider owns all model calls.',
  'Evidence packets and citations must be built from immutable sources by the caller; the runner performs no Git or dataset I/O.',
  'Accuracy comes from caller-supplied manual adjudication of exact output bytes; the report does not retain the adjudication and cannot independently prove it.',
  'The collect/finalize API permits adjudication after collection without rerunning the original provider; the legacy runBenchmark API still scores only adjudication supplied before execution.',
  'Adjudication authorship, independence, and semantic honesty are self-reported and cannot be authenticated; the runner only checks structure, binding digest, and finding coverage.',
  'Manual ground truth and the manual baseline are caller-supplied and unauthenticated; correctness of either cannot be verified here.',
  'The benchmark report schema has no ground-truth or adjudication field; manual statements and per-finding verdicts are not persisted in the report.',
  'Report totalTokens preserves the provider aggregate (including cache and reasoning buckets where billed), but the report cannot break those buckets out; raw usage is retained only in case usage.',
  'Per-case timeMs is monotonic elapsed time around provider.run; collection also includes result snapshot serialization. Packet construction and report evaluation are excluded.',
  'Each case/member pair is attempted exactly once; attempts is always 1 and no retry/backoff policy is applied.',
  'Operator approval is passed through and structurally checked but cannot be independently authenticated here.',
  'Reviewer decision attestation is not implemented; the unattended gate remains closed.',
  'Proposal attribution and semantic verdicts are self-reported; the runner counts unattributed proposals but cannot authenticate those judgments.',
  'The runner does not compute the benchmark gate digest or persist/commit report bytes.',
  'The injected provider is owned by the caller and is not disposed by the runner.',
];

interface StrictProviderUsage {
  inputTokens: number;
  outputTokens: number;
  totalTokens: number;
  requests: number;
  toolCalls: number;
}

interface CaseExecution {
  reportCase: BenchmarkCaseResult;
  run: BenchmarkCaseRun;
}

function finishReasons(reasons: Iterable<string>): string[] {
  return [...new Set(reasons)].sort();
}

function failureResult(
  reasons: Iterable<string>,
  cases: BenchmarkCaseRun[] = [],
): BenchmarkRunResult {
  return {
    ok: false,
    reasons: finishReasons(reasons),
    report: null,
    reportJson: null,
    evaluation: null,
    cases,
    limitations: [...LIMITATIONS],
  };
}

function isIsoTimestamp(value: unknown): value is string {
  return (
    typeof value === 'string' &&
    ISO_TIMESTAMP.test(value) &&
    Number.isFinite(Date.parse(value))
  );
}

function nonEmptyString(value: unknown, max = 512): value is string {
  return (
    typeof value === 'string' &&
    value.trim().length > 0 &&
    value.length <= max &&
    value.isWellFormed()
  );
}

function isNonNegativeInteger(value: unknown): value is number {
  return Number.isSafeInteger(value) && (value as number) >= 0;
}

function isUnitInterval(value: unknown): value is number {
  return (
    typeof value === 'number' &&
    Number.isFinite(value) &&
    value >= 0 &&
    value <= 1
  );
}

function isPositiveFinite(value: unknown): value is number {
  return typeof value === 'number' && Number.isFinite(value) && value > 0;
}

function isLineRange(value: unknown): value is { start: number; end: number } {
  return (
    isPlainObject(value) &&
    Number.isInteger(value.start) &&
    Number.isInteger(value.end) &&
    (value.start as number) >= 1 &&
    (value.end as number) >= (value.start as number)
  );
}

function checkLineRange(
  value: unknown,
  path: string,
  reasons: string[],
): { start: number; end: number } | null {
  if (value === null) return null;
  if (!isPlainObject(value)) {
    reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${path}`);
    return null;
  }
  if (
    !isNonNegativeInteger(value.start) ||
    !isNonNegativeInteger(value.end) ||
    value.start < 1 ||
    value.end < value.start
  ) {
    reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${path}`);
    return null;
  }
  return { start: value.start, end: value.end };
}

function normalizeEvidenceRef(
  value: unknown,
  label: string,
  reasons: string[],
): BenchmarkEvidenceRef | null {
  if (!isPlainObject(value)) {
    reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${label}`);
    return null;
  }
  let ok = true;
  if (typeof value.id !== 'string' || !EVIDENCE_ID.test(value.id)) {
    reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${label}:id`);
    ok = false;
  }
  if (value.kind !== 'docs-path' && value.kind !== 'git-blob') {
    reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${label}:kind`);
    ok = false;
  }
  if (typeof value.commit !== 'string' || !COMMIT.test(value.commit)) {
    reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${label}:commit`);
    ok = false;
  }
  if (typeof value.sha256 !== 'string' || !SHA256.test(value.sha256)) {
    reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${label}:sha256`);
    ok = false;
  }
  let path: string | null = null;
  if (typeof value.path !== 'string') {
    reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${label}:path`);
    ok = false;
  } else {
    try {
      path = assertDatasetRelativePath(value.path, 'evidence.path');
    } catch {
      reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${label}:path`);
      ok = false;
    }
  }
  if (
    path !== null &&
    value.kind === 'docs-path' &&
    !path.startsWith('docs/')
  ) {
    reasons.push(`BENCHMARK_INPUT_EVIDENCE_INVALID:${label}:path`);
    ok = false;
  }
  const lineRange = checkLineRange(
    value.lineRange,
    `${label}.lineRange`,
    reasons,
  );
  if (
    value.lineRange !== null &&
    lineRange === null &&
    !reasons.some((reason) => reason.includes(`${label}.lineRange`))
  ) {
    ok = false;
  }
  if (!ok || path === null) return null;
  return {
    id: value.id as string,
    kind: value.kind as BenchmarkEvidenceRef['kind'],
    commit: value.commit as string,
    path,
    lineRange,
    sha256: value.sha256 as string,
  };
}

function checkPacketEvidence(
  packet: unknown,
  refs: readonly BenchmarkEvidenceRef[],
  caseId: BenchmarkCaseId,
  reasons: string[],
): void {
  if (!isPlainObject(packet)) {
    reasons.push(`BENCHMARK_INPUT_PACKET_INVALID:${caseId}`);
    return;
  }
  if (
    !nonEmptyString(packet.packetId) ||
    !nonEmptyString(packet.taskKey) ||
    !isIsoTimestamp(packet.createdAtIso) ||
    !Array.isArray(packet.evidenceIndex)
  ) {
    reasons.push(`BENCHMARK_INPUT_PACKET_INVALID:${caseId}`);
    return;
  }
  const entries = packet.evidenceIndex;
  for (const ref of refs) {
    const matches = entries.filter(
      (entry: unknown) => isPlainObject(entry) && entry.id === ref.id,
    );
    if (matches.length === 0) {
      reasons.push(
        `BENCHMARK_INPUT_PACKET_EVIDENCE_MISSING:${caseId}:${ref.id}`,
      );
      continue;
    }
    if (matches.length > 1) {
      reasons.push(
        `BENCHMARK_INPUT_PACKET_EVIDENCE_DUPLICATE:${caseId}:${ref.id}`,
      );
      continue;
    }
    const entry = matches[0] as Record<string, unknown>;
    let ok = true;
    if (
      entry.path !== ref.path ||
      entry.revision !== ref.commit ||
      entry.kind !==
        (ref.kind === 'docs-path' ? 'docs-snapshot' : 'source-snapshot')
    ) {
      reasons.push(
        `BENCHMARK_INPUT_PACKET_EVIDENCE_MISMATCH:${caseId}:${ref.id}`,
      );
      ok = false;
    }
    const malformedRange =
      entry.lineRange !== null && !isLineRange(entry.lineRange);
    const entryLineRange = checkLineRange(
      entry.lineRange,
      `packet.${caseId}.${ref.id}.lineRange`,
      reasons,
    );
    const expectedLineRange = ref.lineRange;
    const shaMatches =
      expectedLineRange === null
        ? // A whole-file ref may be represented by one content-aware slice;
          // the attestation verifier recomputes the slice bytes and digest.
          entryLineRange !== null || entry.sha256 === ref.sha256
        : entry.sha256 === ref.sha256;
    const rangeMatches =
      expectedLineRange === null
        ? true
        : entryLineRange !== null &&
          entryLineRange.start === expectedLineRange.start &&
          entryLineRange.end === expectedLineRange.end;
    if (malformedRange || !shaMatches || !rangeMatches) {
      reasons.push(
        `BENCHMARK_INPUT_PACKET_EVIDENCE_MISMATCH:${caseId}:${ref.id}`,
      );
      ok = false;
    }
    if (!ok) continue;
  }
  const allowedIds = new Set(refs.map((ref) => ref.id));
  // Content-aware slices are extra index entries derived from a fixed case
  // evidence path at its pinned revision. They are not catalogue ids; their
  // bytes are verified against the pinned blob by the attestation verifier.
  const isDerivedSliceEntry = (entry: unknown): boolean => {
    if (!isPlainObject(entry)) return false;
    if (entry.kind !== 'docs-snapshot' && entry.kind !== 'source-snapshot') {
      return false;
    }
    if (!isLineRange(entry.lineRange)) return false;
    if (
      typeof entry.id !== 'string' ||
      !EVIDENCE_ID.test(entry.id) ||
      typeof entry.path !== 'string' ||
      typeof entry.revision !== 'string' ||
      !COMMIT.test(entry.revision) ||
      typeof entry.sha256 !== 'string' ||
      !SHA256.test(entry.sha256)
    ) {
      return false;
    }
    return refs.some(
      (ref) =>
        ref.path === entry.path &&
        ref.commit === entry.revision &&
        (ref.kind === 'docs-path' ? 'docs-snapshot' : 'source-snapshot') ===
          entry.kind,
    );
  };
  const seenEntryIds = new Set<string>();
  if (
    entries.some((entry: unknown) => {
      if (
        !isPlainObject(entry) ||
        typeof entry.id !== 'string' ||
        !EVIDENCE_ID.test(entry.id) ||
        seenEntryIds.has(entry.id)
      ) {
        return true;
      }
      seenEntryIds.add(entry.id);
      return !allowedIds.has(entry.id) && !isDerivedSliceEntry(entry);
    })
  ) {
    reasons.push(`BENCHMARK_INPUT_PACKET_EVIDENCE_UNEXPECTED:${caseId}`);
  }
  const foreignPaths = new Set<string>();
  for (const spec of BENCHMARK_CASES) {
    if (spec.id === caseId) continue;
    for (const requirement of spec.requiredEvidence) {
      foreignPaths.add(requirement.path);
    }
  }
  for (const entry of entries) {
    if (
      isPlainObject(entry) &&
      typeof entry.path === 'string' &&
      foreignPaths.has(entry.path)
    ) {
      reasons.push(
        `BENCHMARK_INPUT_PACKET_OUT_OF_SCOPE:${caseId}:${entry.path}`,
      );
    }
  }
}

function checkGroundTruthCase(
  value: unknown,
  expected: BenchmarkCaseId,
  requiredEvidenceIds: ReadonlySet<string>,
  reasons: string[],
): void {
  if (!isPlainObject(value)) {
    reasons.push(`BENCHMARK_INPUT_GROUND_TRUTH_MISSING:${expected}`);
    return;
  }
  if (value.caseId !== expected) {
    reasons.push(`BENCHMARK_INPUT_GROUND_TRUTH_CASE_MISMATCH:${expected}`);
  }
  if (!Array.isArray(value.findings) || value.findings.length === 0) {
    reasons.push(`BENCHMARK_INPUT_GROUND_TRUTH_INCOMPLETE:${expected}`);
    return;
  }
  const seen = new Set<string>();
  for (const finding of value.findings) {
    if (!isPlainObject(finding)) {
      reasons.push(`BENCHMARK_INPUT_GROUND_TRUTH_INVALID:${expected}`);
      continue;
    }
    if (
      typeof finding.id !== 'string' ||
      finding.id.trim().length === 0 ||
      finding.id.length > 200 ||
      seen.has(finding.id)
    ) {
      reasons.push(`BENCHMARK_INPUT_GROUND_TRUTH_INVALID:${expected}:id`);
      continue;
    }
    seen.add(finding.id);
    if (!nonEmptyString(finding.statement, 2000)) {
      reasons.push(
        `BENCHMARK_INPUT_GROUND_TRUTH_INVALID:${expected}:${finding.id}:statement`,
      );
    }
    if (
      !Array.isArray(finding.requiredEvidenceIds) ||
      finding.requiredEvidenceIds.length === 0
    ) {
      reasons.push(
        `BENCHMARK_INPUT_GROUND_TRUTH_INVALID:${expected}:${finding.id}:evidence`,
      );
      continue;
    }
    const local = new Set<string>();
    for (const evidenceId of finding.requiredEvidenceIds) {
      if (
        typeof evidenceId !== 'string' ||
        !EVIDENCE_ID.test(evidenceId) ||
        local.has(evidenceId)
      ) {
        reasons.push(
          `BENCHMARK_INPUT_GROUND_TRUTH_INVALID:${expected}:${finding.id}:evidence`,
        );
        continue;
      }
      local.add(evidenceId);
      if (!requiredEvidenceIds.has(evidenceId)) {
        reasons.push(
          `BENCHMARK_INPUT_GROUND_TRUTH_UNSCOPED:${expected}:${evidenceId}`,
        );
      }
    }
  }
}

function expectedFindingIds(value: unknown): Set<string> | null {
  if (!isPlainObject(value) || !Array.isArray(value.findings)) return null;
  const ids = new Set<string>();
  for (const finding of value.findings) {
    if (isPlainObject(finding) && typeof finding.id === 'string') {
      ids.add(finding.id);
    }
  }
  return ids;
}

function checkAdjudication(
  value: unknown,
  groundTruthById: ReadonlyMap<string, unknown>,
  groundTruthAuthoredAtIso: unknown,
  groundTruthAuthor: unknown,
  reasons: string[],
): void {
  if (value === undefined) return;
  if (!isPlainObject(value)) {
    reasons.push('BENCHMARK_INPUT_ADJUDICATION_INVALID');
    return;
  }
  if (!nonEmptyString(value.adjudicatedBy, 200)) {
    reasons.push('BENCHMARK_INPUT_ADJUDICATION_INVALID:adjudicatedBy');
  }
  if (
    nonEmptyString(groundTruthAuthor, 200) &&
    value.adjudicatedBy === groundTruthAuthor
  ) {
    reasons.push('BENCHMARK_INPUT_ADJUDICATION_NOT_INDEPENDENT');
  }
  if (!isIsoTimestamp(value.adjudicatedAtIso)) {
    reasons.push('BENCHMARK_INPUT_ADJUDICATION_INVALID:adjudicatedAtIso');
  } else if (
    isIsoTimestamp(groundTruthAuthoredAtIso) &&
    Date.parse(value.adjudicatedAtIso) < Date.parse(groundTruthAuthoredAtIso)
  ) {
    reasons.push('BENCHMARK_INPUT_ADJUDICATION_BEFORE_GROUND_TRUTH');
  }
  if (!nonEmptyString(value.method, 2000)) {
    reasons.push('BENCHMARK_INPUT_ADJUDICATION_INVALID:method');
  }
  if (!Array.isArray(value.cases)) {
    reasons.push('BENCHMARK_INPUT_ADJUDICATION_INVALID:cases');
    return;
  }
  const seenCases = new Set<string>();
  for (const entry of value.cases) {
    if (!isPlainObject(entry) || typeof entry.caseId !== 'string') {
      reasons.push('BENCHMARK_INPUT_ADJUDICATION_INVALID');
      continue;
    }
    if (!CASE_ID_SET.has(entry.caseId) || seenCases.has(entry.caseId)) {
      reasons.push(`BENCHMARK_INPUT_ADJUDICATION_UNEXPECTED:${entry.caseId}`);
      continue;
    }
    seenCases.add(entry.caseId);
    const caseId = entry.caseId as BenchmarkCaseId;
    if (
      typeof entry.outputDigest !== 'string' ||
      !SHA256.test(entry.outputDigest)
    ) {
      reasons.push(
        `BENCHMARK_INPUT_ADJUDICATION_INVALID:${caseId}:outputDigest`,
      );
    }
    if (!isNonNegativeInteger(entry.unexpectedProposalCount)) {
      reasons.push(
        `BENCHMARK_INPUT_ADJUDICATION_INVALID:${caseId}:unexpectedProposalCount`,
      );
    }
    for (const key of [
      'unexpectedProposalIndices',
      'ignoredProposalIndices',
    ] as const) {
      const list = entry[key];
      if (list === undefined) continue;
      if (
        !Array.isArray(list) ||
        list.some((index) => !isNonNegativeInteger(index)) ||
        new Set(list).size !== list.length
      ) {
        reasons.push(`BENCHMARK_INPUT_ADJUDICATION_INVALID:${caseId}:${key}`);
      }
    }
    if (
      entry.ignoredProposalIndices !== undefined &&
      entry.unexpectedProposalIndices === undefined
    ) {
      reasons.push(
        `BENCHMARK_INPUT_ADJUDICATION_INVALID:${caseId}:unexpectedProposalIndices`,
      );
    }
    if (
      Array.isArray(entry.unexpectedProposalIndices) &&
      entry.unexpectedProposalIndices.length !== entry.unexpectedProposalCount
    ) {
      reasons.push(
        `BENCHMARK_INPUT_ADJUDICATION_INVALID:${caseId}:unexpectedProposalCount`,
      );
    }
    if (!Array.isArray(entry.findings)) {
      reasons.push(`BENCHMARK_INPUT_ADJUDICATION_INVALID:${caseId}:findings`);
      continue;
    }
    const findings = entry.findings;
    const expected = expectedFindingIds(groundTruthById.get(caseId));
    const seenFindings = new Set<string>();
    for (const finding of findings) {
      if (
        !isPlainObject(finding) ||
        typeof finding.findingId !== 'string' ||
        finding.findingId.trim().length === 0 ||
        seenFindings.has(finding.findingId)
      ) {
        reasons.push(`BENCHMARK_INPUT_ADJUDICATION_INVALID:${caseId}:finding`);
        continue;
      }
      seenFindings.add(finding.findingId);
      if (
        finding.verdict !== 'supported' &&
        finding.verdict !== 'not-supported'
      ) {
        reasons.push(
          `BENCHMARK_INPUT_ADJUDICATION_INVALID:${caseId}:${finding.findingId}:verdict`,
        );
      }
      if (expected && !expected.has(finding.findingId)) {
        reasons.push(
          `BENCHMARK_INPUT_ADJUDICATION_UNSCOPED:${caseId}:${finding.findingId}`,
        );
      }
    }
    if (expected) {
      for (const findingId of expected) {
        if (!seenFindings.has(findingId)) {
          reasons.push(
            `BENCHMARK_INPUT_ADJUDICATION_INCOMPLETE:${caseId}:${findingId}`,
          );
        }
      }
    }
  }
}

function checkBaselineCase(
  value: unknown,
  expected: BenchmarkCaseId,
  reasons: string[],
): void {
  if (!isPlainObject(value)) {
    reasons.push(`BENCHMARK_INPUT_BASELINE_INVALID:${expected}`);
    return;
  }
  if (value.caseId !== expected) {
    reasons.push(`BENCHMARK_INPUT_BASELINE_CASE_MISMATCH:${expected}`);
  }
  if (
    !isUnitInterval(value.accuracy) ||
    !isNonNegativeInteger(value.totalTokens) ||
    typeof value.timeMs !== 'number' ||
    !Number.isFinite(value.timeMs) ||
    value.timeMs < 0 ||
    !isNonNegativeInteger(value.failures) ||
    !isNonNegativeInteger(value.attempts) ||
    value.attempts < 1 ||
    value.failures > value.attempts
  ) {
    reasons.push(`BENCHMARK_INPUT_BASELINE_INVALID:${expected}`);
  }
}

function checkCaseThreshold(
  value: unknown,
  caseId: BenchmarkCaseId,
  reasons: string[],
): void {
  if (!isPlainObject(value)) {
    reasons.push(`BENCHMARK_INPUT_THRESHOLD_INVALID:${caseId}`);
    return;
  }
  if (
    !isUnitInterval(value.minAccuracy) ||
    typeof value.minAccuracyDeltaVsBaseline !== 'number' ||
    !Number.isFinite(value.minAccuracyDeltaVsBaseline) ||
    value.minAccuracyDeltaVsBaseline < -1 ||
    value.minAccuracyDeltaVsBaseline > 1 ||
    !isNonNegativeInteger(value.maxTotalTokens) ||
    !isPositiveFinite(value.maxTimeMs) ||
    !isNonNegativeInteger(value.maxFailures)
  ) {
    reasons.push(`BENCHMARK_INPUT_THRESHOLD_INVALID:${caseId}`);
  }
}

function checkLimits(value: unknown, reasons: string[]): void {
  if (!isPlainObject(value)) {
    reasons.push('BENCHMARK_INPUT_LIMITS_INVALID');
    return;
  }
  if (!isNonNegativeInteger(value.maxRequests) || value.maxRequests < 1) {
    reasons.push('BENCHMARK_INPUT_LIMITS_INVALID:maxRequests');
  }
  if (!isNonNegativeInteger(value.maxToolCalls)) {
    reasons.push('BENCHMARK_INPUT_LIMITS_INVALID:maxToolCalls');
  }
  if (
    !isNonNegativeInteger(value.maxOutputTokens) ||
    value.maxOutputTokens < 1
  ) {
    reasons.push('BENCHMARK_INPUT_LIMITS_INVALID:maxOutputTokens');
  }
  if (!isPositiveFinite(value.wallTimeMs)) {
    reasons.push('BENCHMARK_INPUT_LIMITS_INVALID:wallTimeMs');
  }
}

function checkProvenance(
  value: unknown,
  providerKind: string,
  reasons: string[],
): void {
  if (!isPlainObject(value)) {
    reasons.push('BENCHMARK_INPUT_PROVENANCE_MISSING');
    return;
  }
  if (value.harnessId !== BENCHMARK_HARNESS_ID) {
    reasons.push('BENCHMARK_INPUT_PROVENANCE_INVALID:harnessId');
  }
  if (value.harnessVersion !== BENCHMARK_HARNESS_VERSION) {
    reasons.push('BENCHMARK_INPUT_PROVENANCE_INVALID:harnessVersion');
  }
  if (
    typeof value.datasetCommit !== 'string' ||
    !COMMIT.test(value.datasetCommit)
  ) {
    reasons.push('BENCHMARK_INPUT_PROVENANCE_INVALID:datasetCommit');
  }
  if (
    typeof value.promptPolicyDigest !== 'string' ||
    !SHA256.test(value.promptPolicyDigest)
  ) {
    reasons.push('BENCHMARK_INPUT_PROVENANCE_INVALID:promptPolicyDigest');
  }
  if (
    typeof value.schemaPolicyDigest !== 'string' ||
    !SHA256.test(value.schemaPolicyDigest)
  ) {
    reasons.push('BENCHMARK_INPUT_PROVENANCE_INVALID:schemaPolicyDigest');
  }
  if (value.providerKind !== 'fake' && value.providerKind !== 'omp') {
    reasons.push('BENCHMARK_INPUT_PROVENANCE_INVALID:providerKind');
  } else if (value.providerKind !== providerKind) {
    reasons.push('BENCHMARK_INPUT_PROVIDER_KIND_MISMATCH');
  }
  if (!isIsoTimestamp(value.generatedAtIso)) {
    reasons.push('BENCHMARK_INPUT_PROVENANCE_INVALID:generatedAtIso');
  }
}

function checkApproval(
  value: unknown,
  reasons: string[],
  caseIds: readonly BenchmarkCaseId[] = BENCHMARK_CASE_IDS,
): void {
  if (!isPlainObject(value)) {
    reasons.push('BENCHMARK_INPUT_APPROVAL_MISSING');
    return;
  }
  if (!nonEmptyString(value.approvedBy, 200)) {
    reasons.push('BENCHMARK_INPUT_APPROVAL_INVALID:approvedBy');
  }
  if (!isIsoTimestamp(value.approvedAtIso)) {
    reasons.push('BENCHMARK_INPUT_APPROVAL_INVALID:approvedAtIso');
  }
  if (!Array.isArray(value.approvedCaseIds)) {
    reasons.push('BENCHMARK_INPUT_APPROVAL_INVALID:approvedCaseIds');
  } else {
    const seen = new Set<string>();
    for (const caseId of value.approvedCaseIds) {
      if (
        typeof caseId !== 'string' ||
        !CASE_ID_SET.has(caseId) ||
        seen.has(caseId)
      ) {
        reasons.push('BENCHMARK_INPUT_APPROVAL_INVALID:approvedCaseIds');
        continue;
      }
      seen.add(caseId);
    }
    for (const caseId of caseIds) {
      if (!seen.has(caseId)) {
        reasons.push(`BENCHMARK_INPUT_APPROVAL_INCOMPLETE:${caseId}`);
      }
    }
  }
  if (
    !Array.isArray(value.approvedSelectors) ||
    value.approvedSelectors.length === 0
  ) {
    reasons.push('BENCHMARK_INPUT_APPROVAL_INVALID:approvedSelectors');
  } else {
    const seen = new Set<string>();
    for (const selector of value.approvedSelectors) {
      if (
        typeof selector !== 'string' ||
        !SELECTOR.test(selector) ||
        seen.has(selector)
      ) {
        reasons.push('BENCHMARK_INPUT_APPROVAL_INVALID:approvedSelectors');
        continue;
      }
      seen.add(selector);
    }
  }
}

function checkThresholds(value: unknown, reasons: string[]): void {
  if (!isPlainObject(value)) {
    reasons.push('BENCHMARK_INPUT_THRESHOLDS_MISSING');
    return;
  }
  if (!isUnitInterval(value.maxFailureRate)) {
    reasons.push('BENCHMARK_INPUT_THRESHOLD_INVALID:maxFailureRate');
  }
  if (!isNonNegativeInteger(value.maxTotalTokens)) {
    reasons.push('BENCHMARK_INPUT_THRESHOLD_INVALID:maxTotalTokens');
  }
  if (!isPositiveFinite(value.maxTimeMs)) {
    reasons.push('BENCHMARK_INPUT_THRESHOLD_INVALID:maxTimeMs');
  }
  if (!isPlainObject(value.cases)) {
    reasons.push('BENCHMARK_INPUT_THRESHOLDS_MISSING');
    return;
  }
  for (const caseId of BENCHMARK_CASE_IDS) {
    const threshold = value.cases[caseId];
    if (threshold === undefined) {
      reasons.push(`BENCHMARK_INPUT_THRESHOLD_MISSING:${caseId}`);
      continue;
    }
    checkCaseThreshold(threshold, caseId, reasons);
  }
}

function checkBaseline(value: unknown, reasons: string[]): void {
  if (!isPlainObject(value)) {
    reasons.push('BENCHMARK_INPUT_BASELINE_MISSING');
    return;
  }
  if (!nonEmptyString(value.performedBy, 200)) {
    reasons.push('BENCHMARK_INPUT_BASELINE_INVALID:performedBy');
  }
  if (!isIsoTimestamp(value.performedAtIso)) {
    reasons.push('BENCHMARK_INPUT_BASELINE_INVALID:performedAtIso');
  }
  if (!nonEmptyString(value.method, 2000)) {
    reasons.push('BENCHMARK_INPUT_BASELINE_INVALID:method');
  }
  if (!Array.isArray(value.cases)) {
    reasons.push('BENCHMARK_INPUT_BASELINE_INCOMPLETE');
    return;
  }
  const seen = new Set<string>();
  for (const entry of value.cases) {
    if (!isPlainObject(entry) || typeof entry.caseId !== 'string') {
      reasons.push('BENCHMARK_INPUT_BASELINE_INVALID');
      continue;
    }
    if (!CASE_ID_SET.has(entry.caseId) || seen.has(entry.caseId)) {
      reasons.push(`BENCHMARK_INPUT_BASELINE_UNEXPECTED:${entry.caseId}`);
      continue;
    }
    seen.add(entry.caseId);
    checkBaselineCase(entry, entry.caseId as BenchmarkCaseId, reasons);
  }
  for (const caseId of BENCHMARK_CASE_IDS) {
    if (!seen.has(caseId)) {
      reasons.push(`BENCHMARK_INPUT_BASELINE_INCOMPLETE:${caseId}`);
    }
  }
}

function validateRunInput(
  input: BenchmarkRunInput,
  approvedCaseIds: readonly BenchmarkCaseId[] = BENCHMARK_CASE_IDS,
): string[] {
  const reasons: string[] = [];
  const provider = input.provider as unknown;
  if (
    !isPlainObject(provider) ||
    (provider.kind !== 'fake' && provider.kind !== 'omp') ||
    typeof provider.run !== 'function' ||
    typeof provider.dispose !== 'function'
  ) {
    reasons.push('BENCHMARK_INPUT_PROVIDER_INVALID');
  }
  const providerKind =
    isPlainObject(provider) && typeof provider.kind === 'string'
      ? provider.kind
      : '';
  const clock = input.clock as unknown;
  if (!isPlainObject(clock) || typeof clock.nowMs !== 'function') {
    reasons.push('BENCHMARK_INPUT_CLOCK_INVALID');
  }
  if (
    input.role !== 'extractor' &&
    input.role !== 'analyst' &&
    input.role !== 'reviewer'
  ) {
    reasons.push('BENCHMARK_INPUT_ROLE_INVALID');
  }
  checkLimits(input.limits, reasons);
  checkProvenance(input.provenance, providerKind, reasons);
  checkApproval(input.approval, reasons, approvedCaseIds);
  checkThresholds(input.thresholds, reasons);
  checkBaseline(input.baseline, reasons);

  const groundTruth = input.groundTruth as unknown;
  if (!isPlainObject(groundTruth)) {
    reasons.push('BENCHMARK_INPUT_GROUND_TRUTH_MISSING');
  } else {
    if (!nonEmptyString(groundTruth.authoredBy, 200)) {
      reasons.push('BENCHMARK_INPUT_GROUND_TRUTH_INVALID:authoredBy');
    }
    if (!isIsoTimestamp(groundTruth.authoredAtIso)) {
      reasons.push('BENCHMARK_INPUT_GROUND_TRUTH_INVALID:authoredAtIso');
    }
    if (!nonEmptyString(groundTruth.method, 2000)) {
      reasons.push('BENCHMARK_INPUT_GROUND_TRUTH_INVALID:method');
    }
  }
  const groundTruthCases =
    isPlainObject(groundTruth) && Array.isArray(groundTruth.cases)
      ? groundTruth.cases
      : null;
  if (!groundTruthCases) {
    reasons.push('BENCHMARK_INPUT_GROUND_TRUTH_INCOMPLETE');
  }
  const groundTruthById = new Map<string, unknown>();
  if (groundTruthCases) {
    for (const entry of groundTruthCases) {
      if (!isPlainObject(entry) || typeof entry.caseId !== 'string') {
        reasons.push('BENCHMARK_INPUT_GROUND_TRUTH_INVALID');
        continue;
      }
      if (!CASE_ID_SET.has(entry.caseId) || groundTruthById.has(entry.caseId)) {
        reasons.push(`BENCHMARK_INPUT_GROUND_TRUTH_UNEXPECTED:${entry.caseId}`);
        continue;
      }
      groundTruthById.set(entry.caseId, entry);
    }
  }

  checkAdjudication(
    input.adjudication,
    groundTruthById,
    isPlainObject(groundTruth) ? groundTruth.authoredAtIso : undefined,
    isPlainObject(groundTruth) ? groundTruth.authoredBy : undefined,
    reasons,
  );
  if (
    isPlainObject(input.approval) &&
    isPlainObject(groundTruth) &&
    input.approval.approvedBy === groundTruth.authoredBy
  ) {
    reasons.push('BENCHMARK_INPUT_APPROVAL_NOT_INDEPENDENT');
  }
  if (
    isPlainObject(input.approval) &&
    isPlainObject(input.adjudication) &&
    input.approval.approvedBy === input.adjudication.adjudicatedBy
  ) {
    reasons.push('BENCHMARK_INPUT_APPROVAL_NOT_INDEPENDENT');
  }
  if (input.matrix !== undefined) {
    if (!Array.isArray(input.matrix) || input.matrix.length === 0) {
      reasons.push('BENCHMARK_INPUT_MATRIX_INVALID');
    } else {
      const identities = new Set<string>();
      for (const entry of input.matrix) {
        if (
          !isPlainObject(entry) ||
          (entry.role !== 'extractor' &&
            entry.role !== 'analyst' &&
            entry.role !== 'reviewer') ||
          typeof entry.selector !== 'string' ||
          !SELECTOR.test(entry.selector) ||
          !isPlainObject(entry.provider) ||
          entry.provider.kind !== providerKind ||
          typeof entry.provider.run !== 'function' ||
          typeof entry.provider.dispose !== 'function'
        ) {
          reasons.push('BENCHMARK_INPUT_MATRIX_INVALID');
          continue;
        }
        const key = JSON.stringify([entry.role, entry.selector]);
        if (identities.has(key))
          reasons.push(
            `BENCHMARK_INPUT_MATRIX_DUPLICATE:${entry.role}:${entry.selector}`,
          );
        identities.add(key);
        if (
          !Array.isArray(input.approval?.approvedSelectors) ||
          !input.approval.approvedSelectors.includes(entry.selector)
        ) {
          reasons.push(
            `BENCHMARK_INPUT_MATRIX_SELECTOR_NOT_APPROVED:${entry.selector}`,
          );
        }
        checkAdjudication(
          entry.adjudication,
          groundTruthById,
          isPlainObject(groundTruth) ? groundTruth.authoredAtIso : undefined,
          isPlainObject(groundTruth) ? groundTruth.authoredBy : undefined,
          reasons,
        );
        if (
          isPlainObject(input.approval) &&
          isPlainObject(entry.adjudication) &&
          input.approval.approvedBy === entry.adjudication.adjudicatedBy
        ) {
          reasons.push('BENCHMARK_INPUT_APPROVAL_NOT_INDEPENDENT');
        }
      }
    }
  }

  const cases = input.cases as unknown;
  if (!Array.isArray(cases)) {
    reasons.push('BENCHMARK_INPUT_CASES_MISSING');
    return reasons;
  }
  const byId = new Map<string, BenchmarkCaseRunInput>();
  for (const entry of cases) {
    if (!isPlainObject(entry) || typeof entry.caseId !== 'string') {
      reasons.push('BENCHMARK_INPUT_CASE_INVALID');
      continue;
    }
    if (!CASE_ID_SET.has(entry.caseId) || byId.has(entry.caseId)) {
      reasons.push(`BENCHMARK_INPUT_CASE_UNEXPECTED:${entry.caseId}`);
      continue;
    }
    byId.set(entry.caseId, entry as unknown as BenchmarkCaseRunInput);
  }
  const evidenceIdsSeen = new Set<string>();
  for (const spec of BENCHMARK_CASES.filter((entry) =>
    approvedCaseIds.includes(entry.id),
  )) {
    const entry = byId.get(spec.id);
    if (!entry) {
      reasons.push(`BENCHMARK_INPUT_CASE_MISSING:${spec.id}`);
      continue;
    }
    const requiredIds = new Set(
      spec.requiredEvidence.map((requirement) => requirement.id),
    );
    const refs: BenchmarkEvidenceRef[] = [];
    if (!Array.isArray(entry.evidence)) {
      reasons.push(`BENCHMARK_INPUT_EVIDENCE_MISSING:${spec.id}`);
    } else {
      for (const rawRef of entry.evidence) {
        const ref = normalizeEvidenceRef(
          rawRef,
          `${spec.id}:${isPlainObject(rawRef) ? String(rawRef.id ?? '?') : '?'}`,
          reasons,
        );
        if (!ref) continue;
        refs.push(ref);
        if (evidenceIdsSeen.has(ref.id)) {
          reasons.push(`BENCHMARK_INPUT_EVIDENCE_DUPLICATE:${ref.id}`);
        }
        evidenceIdsSeen.add(ref.id);
      }
    }
    const refsById = new Map(refs.map((ref) => [ref.id, ref]));
    for (const ref of refs) {
      if (!requiredIds.has(ref.id)) {
        reasons.push(
          `BENCHMARK_INPUT_EVIDENCE_UNEXPECTED:${spec.id}:${ref.id}`,
        );
      }
    }
    for (const requirement of spec.requiredEvidence) {
      const ref = refsById.get(requirement.id);
      if (!ref) {
        reasons.push(
          `BENCHMARK_INPUT_EVIDENCE_MISSING:${spec.id}:${requirement.id}`,
        );
        continue;
      }
      if (ref.kind !== requirement.kind || ref.path !== requirement.path) {
        reasons.push(
          `BENCHMARK_INPUT_EVIDENCE_MISMATCH:${spec.id}:${requirement.id}`,
        );
      }
    }
    checkPacketEvidence(entry.packet, refs, spec.id, reasons);
    if (
      input.role === 'reviewer' ||
      (Array.isArray(input.matrix) &&
        input.matrix.some((member) => member?.role === 'reviewer'))
    ) {
      const truth = groundTruthById.get(spec.id);
      if (
        !isPlainObject(truth) ||
        (truth.reviewerDecision !== 'accept' &&
          truth.reviewerDecision !== 'reject' &&
          truth.reviewerDecision !== 'defer')
      ) {
        reasons.push(`BENCHMARK_INPUT_REVIEWER_DECISION_MISSING:${spec.id}`);
      }
      try {
        const task = buildBenchmarkTask(
          spec.id,
          entry.evidence,
          entry.packet,
          input.provenance,
        );
        const validation = validateWorkerOutput(
          task,
          JSON.stringify(entry.reviewerProposal) ?? '',
          entry.packet,
        );
        if (
          validation.status !== 'valid' ||
          !validation.output ||
          !spec.requiredEvidence.every((requirement) =>
            validation.output!.proposals.some((proposal) =>
              proposal.evidenceIds.includes(requirement.id),
            ),
          )
        ) {
          reasons.push(`BENCHMARK_INPUT_REVIEWER_PROPOSAL_INVALID:${spec.id}`);
        }
      } catch {
        reasons.push(`BENCHMARK_INPUT_REVIEWER_PROPOSAL_INVALID:${spec.id}`);
      }
    }
    if (!groundTruthById.has(spec.id)) {
      reasons.push(`BENCHMARK_INPUT_GROUND_TRUTH_MISSING:${spec.id}`);
    } else {
      checkGroundTruthCase(
        groundTruthById.get(spec.id),
        spec.id,
        requiredIds,
        reasons,
      );
    }
  }
  return finishReasons(reasons);
}

function buildBenchmarkTask(
  caseId: BenchmarkCaseId,
  evidence: readonly BenchmarkEvidenceRef[],
  packet: EvidencePacket,
  provenance: BenchmarkReport['provenance'],
): PlannedTask {
  const spec = CASE_SPEC_BY_ID.get(caseId);
  if (!spec) throw new Error(`unknown benchmark case: ${caseId}`);
  const firstPackage = spec.packages[0];
  if (!firstPackage)
    throw new Error(`benchmark case has no packages: ${caseId}`);
  const evidenceDigests = [
    ...new Set(evidence.map((ref) => ref.sha256)),
  ].sort();
  const keyDigest = sha256Hex(`benchmark:${caseId}`);
  return {
    identity: {
      packageName: firstPackage.packageName,
      version: firstPackage.versions[0] ?? '0',
      variant: null,
      reviewType: 'observation',
      classification:
        caseId === 'sidelineswap-transition'
          ? 'version-transition'
          : 'baseline',
      targetId: `bf-benchmark-${caseId}`,
      predecessorTargetId: null,
      evidenceDigests,
      methodologyVersion: '1',
      registrySubsetDigest: sha256Hex(
        JSON.stringify(packet.registrySubset ?? null),
      ),
      promptPolicyDigest: provenance.promptPolicyDigest,
      schemaPolicyDigest: provenance.schemaPolicyDigest,
    },
    taskKey: {
      key: `tk-${keyDigest.slice(0, 32)}`,
      slug: `benchmark-${caseId}-${keyDigest.slice(0, 8)}`,
    },
    dependencyKeys: [],
    unresolvedReasons: [],
    inputs: evidence.map((ref) => ({
      kind: ref.kind === 'docs-path' ? 'docs-snapshot' : 'source-snapshot',
      path: ref.path,
      revision: ref.commit,
      sha256: ref.sha256,
    })),
  };
}

/**
 * Benchmark prompt policy. The model-facing text is the digest-covered
 * `prompts/` policy, not a parallel inline copy: benchmark instructions,
 * extractor/reviewer policy, and the output-schema contract are read here and
 * only the case substitution stays in this module.
 */
const PROMPTS_DIR = new URL('../prompts/', import.meta.url);

function readPolicyPrompt(name: string): string {
  return readFileSync(new URL(name, PROMPTS_DIR), 'utf8');
}

const BENCHMARK_INSTRUCTIONS_PATH = new URL(
  'benchmark-instructions.md',
  PROMPTS_DIR,
);

function readBenchmarkInstructions(): string {
  return readFileSync(BENCHMARK_INSTRUCTIONS_PATH, 'utf8');
}

const REVIEW_DECISION_SCHEMA =
  '{"decision":"accept"|"reject"|"defer","reasons":string[]}';

const STRICT_WORKER_OUTPUT_RULES = [
  'Strict output contract (validated before review):',
  '- `observation-proposal` and `coverage-proposal` must contain at least one proposal. Zero proposals is invalid for those kinds.',
  '- Every `proposal.document` must be the complete, non-empty canonical document for its `documentKind`. Never emit an empty object, a partial document, or a document whose asserted records are missing.',
  '- Duplicate proposals (same `documentKind` and semantically identical `document`) are invalid. Duplicate evidence IDs within the same evidence list are invalid; the top-level list is the union of relied-on IDs and may repeat a proposal citation.',
  '- Proposal-bearing kinds must cite at least one evidence ID on every proposal. Never invent or alter an evidence ID, path, revision, or digest.',
  '- `no-impact-proposal` and `no-change` carry zero proposals and non-empty top-level `evidenceIds`. A `no-impact-proposal` must explain the evidence-backed closure in non-empty `notes` and keep `noImpactReason` null. A `no-change` needs a non-empty `noImpactReason`.',
  '- `needs-more-evidence` carries zero proposals and non-empty `requestedEvidence` naming exact paths, revisions, or IDs.',
].join('\n');

const STRICT_REVIEW_RULES = [
  'Strict review rules:',
  '- Reject an `observation-proposal` or `coverage-proposal` with zero proposals, any empty or partial proposal document, duplicate proposals, and duplicate evidence IDs.',
  '- Reject a `no-impact-proposal` or `no-change` that does not cite examined evidence or does not give the required evidence-linked explanation.',
  '- Defer only when evidence is missing, truncated, unreadable, or identity is unresolved; never accept a guess.',
].join('\n');

export function instructionsFor(
  caseId: BenchmarkCaseId,
  packet: EvidencePacket,
  reviewerProposal: unknown,
): string {
  const template = readBenchmarkInstructions();
  const spec = CASE_SPEC_BY_ID.get(caseId);
  if (!spec) throw new Error(`unknown benchmark case: ${caseId}`);
  if (reviewerProposal !== undefined) {
    const section = template.split('## Reviewer')[1];
    if (section === undefined)
      throw new Error(
        'benchmark instructions are missing the reviewer section',
      );
    return [
      section
        .replace('{{proposalJson}}', JSON.stringify(reviewerProposal))
        .trim(),
      readPolicyPrompt('reviewer.md').trim(),
      STRICT_REVIEW_RULES,
    ].join('\n\n');
  }
  const scope = spec.packages
    .map((pkg) => `${pkg.packageName} (${pkg.versions.join(', ')})`)
    .join('; ');
  const worker = template.split('## Reviewer')[0]!;
  return [
    worker
      .replace('{{caseId}}', caseId)
      .replace('{{title}}', spec.title)
      .replace('{{scope}}', scope)
      .replace(
        '{{evidenceIds}}',
        packet.evidenceIndex.map((entry) => entry.id).join(', '),
      )
      .trim(),
    readPolicyPrompt('extractor.md').trim(),
    STRICT_WORKER_OUTPUT_RULES,
  ].join('\n\n');
}

function buildRequest(
  caseId: BenchmarkCaseId,
  packet: EvidencePacket,
  input: BenchmarkRunInput,
): ProviderJobRequest {
  return {
    taskKey: packet.taskKey,
    role: input.role,
    instructions: instructionsFor(
      caseId,
      packet,
      input.role === 'reviewer'
        ? input.cases.find((entry) => entry.caseId === caseId)?.reviewerProposal
        : undefined,
    ),
    envelope: {
      packetId: packet.packetId,
      taskKey: packet.taskKey,
      packetJson: JSON.stringify(packet),
    },
    outputSchemaDescription:
      input.role === 'reviewer'
        ? REVIEW_DECISION_SCHEMA
        : readPolicyPrompt('output-schema.md'),
    limits: {
      maxRequests: input.limits.maxRequests,
      maxToolCalls: input.limits.maxToolCalls,
      maxOutputTokens: input.limits.maxOutputTokens,
      wallTimeMs: input.limits.wallTimeMs,
    },
  };
}

/**
 * Execute exactly one explicitly selected case without producing a benchmark
 * collection or report. The ordinary benchmark preflight remains unchanged.
 * The null limit is constructed only after that preflight succeeds.
 */
export async function runAttendedBenchmarkCase(
  input: BenchmarkRunInput,
  caseId: BenchmarkCaseId,
  selector: string,
): Promise<{
  result: ProviderJobResult | null;
  reasons: string[];
  elapsedMs: number | null;
}> {
  if (!isPlainObject(input) || input.matrix !== undefined) {
    return {
      result: null,
      reasons: ['BENCHMARK_INPUT_INVALID'],
      elapsedMs: null,
    };
  }
  const reasons = validateRunInput(input, [caseId]);
  if (!CASE_ID_SET.has(caseId) || !SELECTOR.test(selector)) {
    reasons.push('BENCHMARK_SMOKE_SELECTION_INVALID');
  }
  if (
    input.approval?.approvedSelectors?.length !== 1 ||
    input.approval.approvedSelectors[0] !== selector
  ) {
    reasons.push('BENCHMARK_SMOKE_SELECTOR_NOT_APPROVED');
  }
  if (
    input.approval?.approvedCaseIds?.length !== 1 ||
    input.approval.approvedCaseIds[0] !== caseId
  ) {
    reasons.push('BENCHMARK_SMOKE_CASE_NOT_APPROVED');
  }
  if (reasons.length)
    return { result: null, reasons: finishReasons(reasons), elapsedMs: null };
  const entry = input.cases.find((candidate) => candidate.caseId === caseId)!;
  const request = buildRequest(caseId, entry.packet, input);
  request.limits.maxOutputTokens = null;
  const start = readClock(input.clock);
  if (start === null)
    return {
      result: null,
      reasons: ['BENCHMARK_CLOCK_INVALID'],
      elapsedMs: null,
    };
  let result: ProviderJobResult | null = null;
  try {
    result = snapshotProviderResult(await input.provider.run(request));
  } catch {
    reasons.push(PROVIDER_THROWN);
  }
  const end = readClock(input.clock);
  if (end === null || end < start) {
    reasons.push('BENCHMARK_CLOCK_INVALID');
  }
  if (end !== null && end >= start && end - start > request.limits.wallTimeMs) {
    reasons.push('BENCHMARK_SMOKE_WALL_TIME_EXCEEDED');
  }
  if (result !== null) {
    if (
      result.status !== 'completed' ||
      result.terminal !== true ||
      result.error !== null
    ) {
      reasons.push('BENCHMARK_PROVIDER_ERROR');
      if (result.usage) result.usage.costUnknown = true;
    }
    const resolved = result.resolvedModel;
    if (input.provider.kind === 'fake' && resolved?.selector === 'fake-model') {
      if (
        resolved.role !== input.role ||
        resolved.modelId !== 'fake-model' ||
        resolved.usedFallback !== false
      ) {
        reasons.push('BENCHMARK_SMOKE_FAKE_IDENTITY_INVALID');
      }
    } else {
      const identity = readResolvedIdentity(resolved, input.role, reasons);
      if (identity.selector !== selector || identity.usedFallback) {
        reasons.push('BENCHMARK_SMOKE_SELECTOR_MISMATCH');
      }
    }
    const usage = readUsage(result.usage);
    if (
      !usage ||
      usage.requests > request.limits.maxRequests ||
      usage.toolCalls > request.limits.maxToolCalls
    ) {
      reasons.push('BENCHMARK_SMOKE_USAGE_INVALID');
    }
  } else if (!reasons.length) {
    reasons.push('BENCHMARK_PROVIDER_ERROR');
  }
  return {
    result,
    reasons: finishReasons(reasons),
    elapsedMs: end === null || end < start ? null : end - start,
  };
}

function readClock(clock: Clock): number | null {
  try {
    const value = clock.nowMs();
    return typeof value === 'number' && Number.isFinite(value) ? value : null;
  } catch {
    return null;
  }
}

function readUsage(value: unknown): StrictProviderUsage | null {
  if (!isPlainObject(value)) return null;
  // Every bucket must be a non-negative safe integer. A partial or malformed
  // usage record is rejected instead of defaulting missing buckets to zero,
  // which would under-report billed cost.
  for (const key of [
    'requests',
    'inputTokens',
    'outputTokens',
    'cacheReadTokens',
    'cacheWriteTokens',
    'reasoningTokens',
    'totalTokens',
    'toolCalls',
  ] as const) {
    if (!isNonNegativeInteger(value[key])) return null;
  }
  if (
    value.costUsd !== null &&
    !(
      typeof value.costUsd === 'number' &&
      Number.isFinite(value.costUsd) &&
      value.costUsd >= 0
    )
  ) {
    return null;
  }
  if (typeof value.costUnknown !== 'boolean') return null;
  const inputTokens = value.inputTokens as number;
  const outputTokens = value.outputTokens as number;
  const totalTokens = value.totalTokens as number;
  if (!Number.isSafeInteger(inputTokens + outputTokens)) return null;
  // The aggregate may include cache and reasoning buckets, but it must never
  // omit the separately reported input and output counts.
  if (totalTokens < inputTokens + outputTokens) return null;
  return {
    inputTokens,
    outputTokens,
    totalTokens,
    requests: value.requests as number,
    toolCalls: value.toolCalls as number,
  };
}

interface ResolvedIdentity {
  selector: string;
  modelId: string;
  usedFallback: boolean;
}

function readResolvedIdentity(
  value: unknown,
  expectedRole: BenchmarkRunnerRole,
  reasons: string[],
): ResolvedIdentity {
  if (!isPlainObject(value)) {
    reasons.push('provider resolved model was unresolved');
    return { selector: '', modelId: '', usedFallback: false };
  }
  let selector = '';
  let modelId = '';
  let usedFallback = false;
  if (value.role !== expectedRole) {
    reasons.push(
      `provider resolved role ${String(value.role)} does not match benchmark role ${expectedRole}`,
    );
  }
  if (typeof value.selector !== 'string' || !SELECTOR.test(value.selector)) {
    reasons.push('provider resolved selector was missing or invalid');
  } else {
    selector = value.selector;
  }
  if (!nonEmptyString(value.modelId, 256)) {
    reasons.push('provider resolved modelId was missing');
  } else {
    modelId = value.modelId;
  }
  if (typeof value.usedFallback !== 'boolean') {
    reasons.push('provider resolved usedFallback was missing or invalid');
  } else {
    usedFallback = value.usedFallback;
  }
  return { selector, modelId, usedFallback };
}

function clipReason(value: string): string {
  const clipped = value.trim().slice(0, 500);
  return clipped.length > 0 ? clipped : 'unspecified benchmark failure';
}

/**
 * A finding's required evidence is satisfied by any packet entry that pins the
 * same bytes at the same revision: the frozen evidence ID itself, a truncated
 * snapshot of it, or a line-range slice of it. Slices bound packet size; citing
 * the slice is citing the evidence, so ID equality alone would discard true
 * findings whenever a case ships a sliced document.
 */
export function evidenceCovers(
  packet: EvidencePacket,
  citedId: string,
  requiredId: string,
): boolean {
  if (citedId === requiredId) return true;
  const cited = packet.evidenceIndex.find((entry) => entry.id === citedId);
  const required = packet.evidenceIndex.find(
    (entry) => entry.id === requiredId,
  );
  return (
    cited !== undefined &&
    required !== undefined &&
    cited.path === required.path &&
    cited.revision === required.revision
  );
}

function measureClaims(
  output: WorkerOutput | null,
  rawOutput: string | null,
  groundTruth: BenchmarkGroundTruthCase,
  adjudication: BenchmarkCaseAdjudication | undefined,
  failureReasons: string[],
  packet: EvidencePacket,
): {
  matchedFindingIds: string[];
  missingFindingIds: string[];
  unexpectedProposalCount: number;
  accuracy: number;
} {
  const allFindingIds = groundTruth.findings.map((finding) => finding.id);
  if (!output) {
    return {
      matchedFindingIds: [],
      missingFindingIds: allFindingIds,
      unexpectedProposalCount: 0,
      accuracy: 0,
    };
  }
  const unadjudicated = (reason: string) => {
    failureReasons.push(reason);
    return {
      matchedFindingIds: [],
      missingFindingIds: allFindingIds,
      unexpectedProposalCount: output.proposals.length,
      accuracy: 0,
    };
  };
  if (!adjudication) {
    return unadjudicated(
      `benchmark adjudication missing for ${groundTruth.caseId}`,
    );
  }
  if (
    rawOutput === null ||
    sha256Hex(rawOutput) !== adjudication.outputDigest
  ) {
    return unadjudicated(
      `benchmark adjudication does not match measured output for ${groundTruth.caseId}`,
    );
  }
  if (adjudication.unexpectedProposalCount > output.proposals.length) {
    return unadjudicated(
      `benchmark adjudication unexpected count exceeds proposal count for ${groundTruth.caseId}`,
    );
  }
  const verdictById = new Map(
    adjudication.findings.map((finding) => [finding.findingId, finding]),
  );
  // Worker verdicts must identify concrete proposals in the bound output.
  // Reviewer decisions are scored separately and have no output proposals.
  for (const finding of adjudication.findings) {
    const indices = finding.proposalIndices;
    if (
      (finding.verdict === 'supported' &&
        (!Array.isArray(indices) || indices.length === 0)) ||
      (indices !== undefined &&
        (!Array.isArray(indices) ||
          indices.some(
            (index) =>
              !isNonNegativeInteger(index) || index >= output.proposals.length,
          ) ||
          new Set(indices).size !== indices.length))
    ) {
      return unadjudicated(
        `benchmark adjudication has invalid proposal indices for ${finding.findingId} in ${groundTruth.caseId}`,
      );
    }
  }
  const matchedFindingIds: string[] = [];
  const missingFindingIds: string[] = [];
  for (const finding of groundTruth.findings) {
    const verdict = verdictById.get(finding.id);
    if (verdict?.verdict !== 'supported') {
      missingFindingIds.push(finding.id);
      continue;
    }
    const cited = verdict.proposalIndices!.every((index) =>
      finding.requiredEvidenceIds.every((evidenceId) =>
        output.proposals[index]!.evidenceIds.some((citedId) =>
          evidenceCovers(packet, citedId, evidenceId),
        ),
      ),
    );
    if (!cited) {
      missingFindingIds.push(finding.id);
      failureReasons.push(
        `benchmark supported finding ${finding.id} is not cited by every referenced output proposal for ${groundTruth.caseId}`,
      );
      continue;
    }
    matchedFindingIds.push(finding.id);
  }
  const attributed = new Set(
    adjudication.findings
      .filter((finding) => finding.verdict === 'supported')
      .flatMap((finding) => finding.proposalIndices ?? []),
  );
  let unexpectedProposalCount: number;
  const unexpectedIndices = adjudication.unexpectedProposalIndices;
  if (unexpectedIndices !== undefined) {
    const unexpected = new Set(unexpectedIndices);
    const ignored = new Set(adjudication.ignoredProposalIndices ?? []);
    const overlap =
      [...unexpected].some(
        (index) => attributed.has(index) || ignored.has(index),
      ) ||
      [...ignored].some((index) => attributed.has(index)) ||
      unexpectedIndices.length !== unexpected.size;
    if (overlap) {
      return unadjudicated(
        `benchmark adjudication partition overlaps for ${groundTruth.caseId}`,
      );
    }
    for (let index = 0; index < output.proposals.length; index += 1) {
      if (
        !attributed.has(index) &&
        !unexpected.has(index) &&
        !ignored.has(index)
      ) {
        return unadjudicated(
          `benchmark adjudication leaves proposal ${index} unclassified for ${groundTruth.caseId}`,
        );
      }
    }
    unexpectedProposalCount = unexpected.size;
  } else {
    // Legacy strict floor: unattributed proposals always count.
    unexpectedProposalCount = Math.max(
      adjudication.unexpectedProposalCount,
      output.proposals.length - attributed.size,
    );
  }
  const denominator = groundTruth.findings.length + unexpectedProposalCount;
  return {
    matchedFindingIds,
    missingFindingIds,
    unexpectedProposalCount,
    accuracy: denominator === 0 ? 0 : matchedFindingIds.length / denominator,
  };
}

function executeCase(
  spec: (typeof BENCHMARK_CASES)[number],
  caseInput: BenchmarkCaseRunInput,
  groundTruth: BenchmarkGroundTruthCase,
  adjudication: BenchmarkCaseAdjudication | undefined,
  result: ProviderJobResult | null,
  thrown: string | null,
  elapsedMs: number,
  providerKind: 'fake' | 'omp',
  inputRole: BenchmarkRunnerRole,
  task: PlannedTask,
  limits: ProviderLimits,
): CaseExecution {
  const failureReasons: string[] = [];
  let providerStatus: string | null = null;
  let validationStatus: OutputValidationStatus | null = null;
  let output: WorkerOutput | null = null;
  let reviewerDecision: {
    decision: 'accept' | 'reject' | 'defer';
    reasons: string[];
  } | null = null;
  let usage: UsageRecord | null = null;
  let usageMeasured: StrictProviderUsage | null = null;
  let resolved: ResolvedIdentity = {
    selector: '',
    modelId: '',
    usedFallback: false,
  };

  if (thrown !== null) {
    failureReasons.push(PROVIDER_THROWN);
  } else if (!isPlainObject(result)) {
    failureReasons.push('provider returned no result');
  } else {
    providerStatus =
      typeof result.status === 'string' ? result.status : 'unknown';
    if (result.status !== 'completed') {
      failureReasons.push(`provider status ${providerStatus}`);
    }
    if (result.terminal !== true) {
      failureReasons.push('provider result was not terminal');
    }
    if (typeof result.error === 'string' && result.error.length > 0) {
      failureReasons.push(
        result.error === OUTPUT_TOO_LARGE ? OUTPUT_TOO_LARGE : PROVIDER_ERROR,
      );
    }
    if (typeof result.rawOutput !== 'string') {
      failureReasons.push('provider returned no raw output');
    }
    usage = isPlainObject(result.usage)
      ? (result.usage as unknown as UsageRecord)
      : null;
    usageMeasured = readUsage(result.usage);
    if (!usageMeasured) {
      failureReasons.push('provider usage was missing or invalid');
    }
    if (usageMeasured) {
      if (usageMeasured.requests > limits.maxRequests) {
        failureReasons.push('provider exceeded request limit');
      }
      if (usageMeasured.toolCalls > limits.maxToolCalls) {
        failureReasons.push('provider exceeded tool-call limit');
      }
      if (
        limits.maxOutputTokens !== null &&
        usageMeasured.outputTokens > limits.maxOutputTokens
      ) {
        failureReasons.push('provider exceeded output-token limit');
      }
      if (
        limits.maxOutputTokens !== null &&
        usage?.completeness === 'lower-bound'
      ) {
        failureReasons.push('provider output-token usage is incomplete');
      }
    }
    resolved = readResolvedIdentity(
      result.resolvedModel,
      inputRole,
      failureReasons,
    );
    if (typeof result.rawOutput === 'string' && inputRole === 'reviewer') {
      reviewerDecision = parseReviewDecision(result.rawOutput);
      validationStatus = reviewerDecision ? 'valid' : 'schema-violation';
      if (!reviewerDecision)
        failureReasons.push('reviewer output was unparseable');
    } else if (typeof result.rawOutput === 'string') {
      const validated = validateWorkerOutput(
        task,
        result.rawOutput,
        caseInput.packet,
      );
      validationStatus = validated.status;
      if (validated.status !== 'valid' || !validated.output) {
        failureReasons.push(`output ${validated.status}`);
      } else {
        output = validated.output;
      }
    }
  }

  let measured: {
    matchedFindingIds: string[];
    missingFindingIds: string[];
    unexpectedProposalCount: number;
    accuracy: number;
  };
  if (inputRole === 'reviewer') {
    const raw = typeof result?.rawOutput === 'string' ? result.rawOutput : null;
    const bound =
      adjudication &&
      raw !== null &&
      sha256Hex(raw) === adjudication.outputDigest;
    if (!bound)
      failureReasons.push(
        `benchmark adjudication does not match measured output for ${groundTruth.caseId}`,
      );
    if (adjudication && adjudication.unexpectedProposalCount !== 0)
      failureReasons.push(
        'reviewer adjudication cannot contain unexpected proposals',
      );
    const hasReviewerProposalIndices =
      adjudication?.findings.some(
        (finding) => finding.proposalIndices !== undefined,
      ) ?? false;
    if (hasReviewerProposalIndices)
      failureReasons.push(
        'reviewer adjudication cannot contain output proposal indices',
      );
    const supported =
      bound &&
      adjudication.unexpectedProposalCount === 0 &&
      !hasReviewerProposalIndices &&
      adjudication.findings.every((finding) => finding.verdict === 'supported');
    const correct =
      supported && reviewerDecision?.decision === groundTruth.reviewerDecision;
    measured = {
      matchedFindingIds: correct
        ? groundTruth.findings.map((finding) => finding.id)
        : [],
      missingFindingIds: correct
        ? []
        : groundTruth.findings.map((finding) => finding.id),
      unexpectedProposalCount: 0,
      accuracy: correct ? 1 : 0,
    };
  } else {
    measured = measureClaims(
      output,
      typeof result?.rawOutput === 'string' ? result.rawOutput : null,
      groundTruth,
      adjudication,
      failureReasons,
      caseInput.packet,
    );
  }
  if (elapsedMs > limits.wallTimeMs) {
    failureReasons.push('provider exceeded wall-time limit');
  }
  const inputTokens = usageMeasured?.inputTokens ?? 0;
  const outputTokens = usageMeasured?.outputTokens ?? 0;
  const totalTokens = usageMeasured?.totalTokens ?? 0;
  const metrics: BenchmarkCaseMetrics = {
    accuracy: measured.accuracy,
    inputTokens,
    outputTokens,
    totalTokens,
    timeMs: elapsedMs,
    failures: failureReasons.length > 0 ? 1 : 0,
    attempts: 1,
  };
  const clippedReasons = failureReasons.map(clipReason);
  const reportCase: BenchmarkCaseResult = {
    caseId: spec.id,
    packageScope: spec.packages.map((pkg) => ({
      packageName: pkg.packageName,
      versions: [...pkg.versions],
    })),
    evidenceIds: spec.requiredEvidence.map((requirement) => requirement.id),
    resolved: {
      providerKind,
      role: inputRole,
      selector: resolved.selector,
      modelId: resolved.modelId,
      usedFallback: resolved.usedFallback,
    },
    metrics,
    status: clippedReasons.length > 0 ? 'failed' : 'passed',
    failureReasons: clippedReasons,
  };
  return {
    reportCase,
    run: {
      caseId: spec.id,
      providerStatus,
      validationStatus,
      matchedFindingIds: measured.matchedFindingIds,
      missingFindingIds: measured.missingFindingIds,
      unexpectedProposalCount: measured.unexpectedProposalCount,
      metrics,
      usage,
      failureReasons: clippedReasons,
    },
  };
}

function normalizeEvidence(
  evidence: readonly BenchmarkEvidenceRef[],
): BenchmarkEvidenceRef[] {
  return evidence.map((entry) => ({
    id: entry.id,
    kind: entry.kind,
    commit: entry.commit,
    path: entry.path,
    lineRange:
      entry.lineRange === null
        ? null
        : { start: entry.lineRange.start, end: entry.lineRange.end },
    sha256: entry.sha256,
  }));
}

function normalizeThresholds(
  thresholds: BenchmarkThresholds,
): BenchmarkThresholds {
  const cases = {} as Record<BenchmarkCaseId, BenchmarkCaseThreshold>;
  for (const caseId of BENCHMARK_CASE_IDS) {
    const value = thresholds.cases[caseId];
    cases[caseId] = {
      minAccuracy: value.minAccuracy,
      minAccuracyDeltaVsBaseline: value.minAccuracyDeltaVsBaseline,
      maxTotalTokens: value.maxTotalTokens,
      maxTimeMs: value.maxTimeMs,
      maxFailures: value.maxFailures,
    };
  }
  return {
    maxFailureRate: thresholds.maxFailureRate,
    maxTotalTokens: thresholds.maxTotalTokens,
    maxTimeMs: thresholds.maxTimeMs,
    cases,
  };
}

function normalizeBaseline(
  baseline: BenchmarkReport['baseline'],
): BenchmarkReport['baseline'] {
  const byId = new Map<BenchmarkCaseId, BenchmarkBaselineCase>();
  for (const entry of baseline.cases) byId.set(entry.caseId, entry);
  return {
    performedBy: baseline.performedBy,
    performedAtIso: baseline.performedAtIso,
    method: baseline.method,
    cases: BENCHMARK_CASE_IDS.map((caseId) => {
      const entry = byId.get(caseId);
      if (!entry) throw new Error(`missing baseline case: ${caseId}`);
      return {
        caseId,
        accuracy: entry.accuracy,
        totalTokens: entry.totalTokens,
        timeMs: entry.timeMs,
        failures: entry.failures,
        attempts: entry.attempts,
      };
    }),
  };
}

/**
 * Execute all fixed benchmark cases once per matrix member. Reviewer decisions
 * are scored against caller-supplied fixtures, but the unattended gate remains
 * closed because reports do not retain the inputs needed to verify that score.
 *
 * Preflight failures return before any provider call. Provider failures and
 * invalid outputs are measured honestly (attempts 1, failures 1, accuracy 0)
 * and fail the resulting report; a valid output without matching manual
 * adjudication, or whose proposals omit a supported finding's required
 * citations, also fails its case, so neither citations nor verdicts alone can
 * pass. Low
 * accuracy alone fails only through the explicitly supplied thresholds and
 * baseline. A run whose measured resolved selectors do not cover every
 * approved selector returns no report at all.
 */
export async function runBenchmark(
  input: BenchmarkRunInput,
): Promise<BenchmarkRunResult> {
  if (!isPlainObject(input)) {
    return failureResult(['BENCHMARK_INPUT_INVALID']);
  }
  const preflight = validateRunInput(input);
  if (preflight.length > 0) return failureResult(preflight);

  const providerKind = input.provider.kind;
  const caseInputs = new Map<BenchmarkCaseId, BenchmarkCaseRunInput>();
  for (const entry of input.cases) caseInputs.set(entry.caseId, entry);
  const groundTruthCases = new Map<BenchmarkCaseId, BenchmarkGroundTruthCase>();
  for (const entry of input.groundTruth.cases) {
    groundTruthCases.set(entry.caseId, entry);
  }
  const matrix = input.matrix ?? [
    {
      role: input.role,
      selector: null,
      provider: input.provider,
      adjudication: input.adjudication,
    },
  ];

  const runs: BenchmarkCaseRun[] = [];
  const reportCases: BenchmarkCaseResult[] = [];
  let lastEndMs: number | null = null;

  for (const member of matrix) {
    const adjudicationCases = new Map<
      BenchmarkCaseId,
      BenchmarkCaseAdjudication
    >();
    for (const entry of member.adjudication?.cases ?? [])
      adjudicationCases.set(entry.caseId, entry);
    for (const spec of BENCHMARK_CASES) {
      const caseInput = caseInputs.get(spec.id);
      const groundTruth = groundTruthCases.get(spec.id);
      if (!caseInput || !groundTruth) {
        return failureResult([`BENCHMARK_INPUT_CASE_MISSING:${spec.id}`], runs);
      }
      const task = buildBenchmarkTask(
        spec.id,
        caseInput.evidence,
        caseInput.packet,
        input.provenance,
      );
      const request = buildRequest(spec.id, caseInput.packet, {
        ...input,
        role: member.role,
      });
      const startMs = readClock(input.clock);
      if (startMs === null) {
        return failureResult([`BENCHMARK_CLOCK_INVALID:${spec.id}`], runs);
      }
      if (lastEndMs !== null && startMs < lastEndMs) {
        return failureResult(
          [`BENCHMARK_CLOCK_NOT_MONOTONIC:${spec.id}`],
          runs,
        );
      }

      let result: ProviderJobResult | null = null;
      let thrown: string | null = null;
      try {
        result = snapshotProviderResult(await member.provider.run(request));
      } catch {
        thrown = PROVIDER_THROWN;
      }
      const endMs = readClock(input.clock);
      if (endMs === null) {
        return failureResult([`BENCHMARK_CLOCK_INVALID:${spec.id}`], runs);
      }
      if (endMs < startMs) {
        return failureResult(
          [`BENCHMARK_CLOCK_NOT_MONOTONIC:${spec.id}`],
          runs,
        );
      }
      lastEndMs = endMs;
      const execution = executeCase(
        spec,
        caseInput,
        groundTruth,
        adjudicationCases.get(spec.id),
        result,
        thrown,
        endMs - startMs,
        providerKind,
        member.role,
        task,
        request.limits,
      );
      if (
        member.selector !== null &&
        execution.reportCase.resolved.selector !== member.selector
      ) {
        const reason = `provider resolved selector ${execution.reportCase.resolved.selector} does not match requested selector ${member.selector}`;
        execution.reportCase.failureReasons.push(reason);
        execution.reportCase.status = 'failed';
        execution.reportCase.metrics.failures = 1;
        execution.run.failureReasons.push(reason);
        execution.run.metrics.failures = 1;
      }
      runs.push(execution.run);
      reportCases.push(execution.reportCase);
    }
  }

  const measuredSelectors = new Set(
    reportCases.map((entry) => entry.resolved.selector),
  );
  const unmeasuredSelectors = [
    ...new Set(input.approval.approvedSelectors),
  ].filter((selector) => !measuredSelectors.has(selector));
  if (unmeasuredSelectors.length > 0) {
    return failureResult(
      unmeasuredSelectors.map(
        (selector) => `BENCHMARK_SELECTOR_UNMEASURED:${selector}`,
      ),
      runs,
    );
  }

  const evidence = normalizeEvidence(
    BENCHMARK_CASES.flatMap((spec) => caseInputs.get(spec.id)?.evidence ?? []),
  );
  const makeReport = (
    verdict: BenchmarkReport['verdict'],
  ): BenchmarkReport => ({
    schemaVersion: 1,
    kind: BENCHMARK_REPORT_KIND,
    provenance: {
      harnessId: input.provenance.harnessId,
      harnessVersion: input.provenance.harnessVersion,
      datasetCommit: input.provenance.datasetCommit,
      promptPolicyDigest: input.provenance.promptPolicyDigest,
      schemaPolicyDigest: input.provenance.schemaPolicyDigest,
      providerKind: input.provenance.providerKind,
      generatedAtIso: input.provenance.generatedAtIso,
    },
    approval: {
      approvedBy: input.approval.approvedBy,
      approvedAtIso: input.approval.approvedAtIso,
      approvedCaseIds: [...input.approval.approvedCaseIds],
      approvedSelectors: [...input.approval.approvedSelectors],
    },
    thresholds: normalizeThresholds(input.thresholds),
    baseline: normalizeBaseline(input.baseline),
    cases: reportCases,
    evidence,
    verdict,
  });
  let report = makeReport(
    reportCases.every((entry) => entry.status === 'passed')
      ? 'passed'
      : 'failed',
  );
  const encodeAndEvaluate = (): {
    reportJson: string;
    evaluation: BenchmarkEvaluation;
  } => {
    const reportJson = canonicalJson(report);
    return { reportJson, evaluation: evaluateBenchmarkReport(reportJson) };
  };
  let encoded: { reportJson: string; evaluation: BenchmarkEvaluation };
  try {
    encoded = encodeAndEvaluate();
  } catch {
    return failureResult(['BENCHMARK_REPORT_EVALUATION_FAILED'], runs);
  }
  if (!encoded.evaluation.ok && report.verdict !== 'failed') {
    report = makeReport('failed');
    try {
      encoded = encodeAndEvaluate();
    } catch {
      return failureResult(['BENCHMARK_REPORT_EVALUATION_FAILED'], runs);
    }
  }
  return {
    ok: encoded.evaluation.ok,
    reasons: encoded.evaluation.reasons,
    report,
    reportJson: encoded.reportJson,
    evaluation: encoded.evaluation,
    cases: runs,
    limitations: [...LIMITATIONS],
  };
}

/**
 * The serializable projection of a run input: every non-executable field that
 * determines a benchmark report. Providers and the clock are execution
 * mechanics, and adjudications are supplied separately at finalization, so none
 * of them appear here. `matrix` is null for a single-role collection, matching
 * the historical digest preimage exactly.
 */
export interface SerializedBenchmarkInput {
  role: BenchmarkRunnerRole;
  providerKind: 'fake' | 'omp';
  limits: ProviderLimits;
  provenance: BenchmarkRunInput['provenance'];
  approval: BenchmarkRunInput['approval'];
  thresholds: BenchmarkRunInput['thresholds'];
  baseline: BenchmarkRunInput['baseline'];
  groundTruth: BenchmarkGroundTruth;
  cases: BenchmarkCaseRunInput[];
  matrix: Array<{
    role: BenchmarkRunnerRole;
    selector: string;
    providerKind: 'fake' | 'omp';
  }> | null;
}

function serializeBenchmarkInput(
  input: BenchmarkRunInput,
): SerializedBenchmarkInput {
  return {
    role: input.role,
    providerKind: input.provider.kind,
    limits: input.limits,
    provenance: input.provenance,
    approval: input.approval,
    thresholds: input.thresholds,
    baseline: input.baseline,
    groundTruth: input.groundTruth,
    cases: input.cases,
    matrix:
      input.matrix?.map((member) => ({
        role: member.role,
        selector: member.selector,
        providerKind: member.provider.kind,
      })) ?? null,
  };
}

/** Inert provider used to reconstruct a collected input without execution. */
function collectionInertProvider(kind: 'fake' | 'omp'): ReviewProvider {
  return {
    kind,
    run: async () => {
      throw new Error('benchmark collection provider is not executable');
    },
    dispose: async () => {},
  };
}

/**
 * PRIVATE DATA: this artifact contains unredacted, potentially sensitive model
 * output. Handle it as private data; never commit or publish it. No regex
 * sanitization can guarantee that model output is safe to disclose.
 * Exact replies and clock readings support adjudication before finalization,
 * and version 2 stores the complete serializable input so the report can be
 * reproduced from this artifact alone.
 * It is not an authenticated measurement or a passing report.
 */
export interface BenchmarkCollection {
  version: 2;
  privacy: 'private-unredacted-model-output';
  inputDigest: string;
  input: SerializedBenchmarkInput;
  clockReadings: number[];
  outputs: Array<{
    caseId: BenchmarkCaseId;
    role: BenchmarkRunnerRole;
    selector: string | null;
    result: ProviderJobResult | null;
    thrown: typeof PROVIDER_THROWN | null;
    outputDigest: string | null;
    /**
     * Private, redacted and bounded diagnostic for a failed OMP result. The
     * replay snapshot collapses `result.error` to a stable code so reports and
     * reruns stay comparable; without this field the real cause would be lost
     * before it reaches the private artifact. Never emitted in a report.
     */
    errorDetail?: string | null;
  }>;
}

export function collectionInputDigest(input: BenchmarkRunInput): string {
  return sha256Hex(canonicalJson(serializeBenchmarkInput(input)));
}

function isSerializedBenchmarkInput(
  value: unknown,
): value is SerializedBenchmarkInput {
  if (!isPlainObject(value)) return false;
  if (
    value.role !== 'extractor' &&
    value.role !== 'analyst' &&
    value.role !== 'reviewer'
  )
    return false;
  if (value.providerKind !== 'fake' && value.providerKind !== 'omp')
    return false;
  if (
    !isPlainObject(value.limits) ||
    !isPlainObject(value.provenance) ||
    !isPlainObject(value.approval) ||
    !isPlainObject(value.thresholds) ||
    !isPlainObject(value.baseline) ||
    !isPlainObject(value.groundTruth) ||
    !Array.isArray(value.cases)
  )
    return false;
  if (value.matrix === null) return true;
  return (
    Array.isArray(value.matrix) &&
    value.matrix.every(
      (member) =>
        isPlainObject(member) &&
        (member.role === 'extractor' ||
          member.role === 'analyst' ||
          member.role === 'reviewer') &&
        typeof member.selector === 'string' &&
        (member.providerKind === 'fake' || member.providerKind === 'omp'),
    )
  );
}

function deserializeBenchmarkInput(
  serialized: SerializedBenchmarkInput,
): BenchmarkRunInput {
  const matrix = serialized.matrix?.map((member) => ({
    role: member.role,
    selector: member.selector,
    provider: collectionInertProvider(member.providerKind),
  }));
  return {
    provider: collectionInertProvider(serialized.providerKind),
    clock: { nowMs: () => NaN },
    role: serialized.role,
    limits: serialized.limits,
    provenance: serialized.provenance,
    approval: serialized.approval,
    thresholds: serialized.thresholds,
    baseline: serialized.baseline,
    groundTruth: serialized.groundTruth,
    cases: serialized.cases,
    ...(matrix === undefined ? {} : { matrix }),
  };
}

/**
 * PRIVATE DATA: the returned artifact contains unredacted, potentially
 * sensitive model output. Keep it private; never commit or publish it.
 * Collect each provider result once for adjudication; no report from this
 * phase can authorize a bulk run. Oversize output rejects the whole artifact.
 */
export async function collectBenchmark(
  input: BenchmarkRunInput,
): Promise<{ collectionJson: string | null; reasons: string[] }> {
  if (!isPlainObject(input)) {
    return { collectionJson: null, reasons: ['BENCHMARK_INPUT_INVALID'] };
  }
  if (input.matrix !== undefined && !Array.isArray(input.matrix)) {
    return {
      collectionJson: null,
      reasons: ['BENCHMARK_INPUT_MATRIX_INVALID'],
    };
  }
  const cleanInput: BenchmarkRunInput = {
    ...input,
    adjudication: undefined,
    matrix: input.matrix?.map((member) => ({
      ...member,
      adjudication: undefined,
    })),
  };
  const preflight = validateRunInput(cleanInput);
  if (preflight.length > 0) return { collectionJson: null, reasons: preflight };

  // Serialize once so the persisted input and the digest are the same bytes by
  // construction, even if a provider mutates a shared nested object later.
  const inputJson = canonicalJson(serializeBenchmarkInput(cleanInput));
  const collection: BenchmarkCollection = {
    version: 2,
    privacy: 'private-unredacted-model-output',
    inputDigest: sha256Hex(inputJson),
    input: JSON.parse(inputJson) as SerializedBenchmarkInput,
    clockReadings: [],
    outputs: [],
  };
  let oversizedOutput = false;
  const wrap = (
    provider: ReviewProvider,
    role: BenchmarkRunnerRole,
    selector: string | null,
  ): ReviewProvider => {
    let index = 0;
    return {
      kind: provider.kind,
      dispose: async () => {},
      run: async (request) => {
        const caseId = BENCHMARK_CASE_IDS[index++];
        if (!caseId) throw new Error('unexpected benchmark collection request');
        try {
          const result = await provider.run(request);
          // The OMP adapter already redacts diagnostics; keep a bounded copy
          // for the private artifact before the replay snapshot collapses the
          // error to a stable code. Other providers are not trusted with text.
          const errorDetail =
            provider.kind === 'omp' && isPlainObject(result)
              ? redactDiagnostic(result.error, 1000)
              : null;
          // Snapshot immediately: providers may reuse and mutate result objects.
          const snapshot = snapshotProviderResult(result);
          if (snapshot?.error === OUTPUT_TOO_LARGE) oversizedOutput = true;
          collection.outputs.push({
            caseId,
            role,
            selector,
            result: snapshot,
            thrown: null,
            outputDigest:
              typeof snapshot?.rawOutput === 'string'
                ? sha256Hex(snapshot.rawOutput)
                : null,
            errorDetail,
          });
          return snapshot as ProviderJobResult;
        } catch {
          collection.outputs.push({
            caseId,
            role,
            selector,
            result: null,
            thrown: PROVIDER_THROWN,
            outputDigest: null,
            errorDetail: null,
          });
          throw new Error(PROVIDER_THROWN);
        }
      },
    };
  };
  const clock: Clock = {
    nowMs: () => {
      const value = input.clock.nowMs();
      collection.clockReadings.push(value);
      return value;
    },
  };
  const wrapped: BenchmarkRunInput = {
    ...cleanInput,
    clock,
    provider: wrap(input.provider, input.role, null),
    matrix: cleanInput.matrix?.map((member) => ({
      ...member,
      provider: wrap(member.provider, member.role, member.selector),
    })),
  };
  const result = await runBenchmark(wrapped);
  const expected = BENCHMARK_CASE_IDS.length * (input.matrix?.length ?? 1);
  if (oversizedOutput) {
    return { collectionJson: null, reasons: [OUTPUT_TOO_LARGE] };
  }
  if (
    collection.outputs.length !== expected ||
    collection.clockReadings.length !== expected * 2
  ) {
    return { collectionJson: null, reasons: result.reasons };
  }
  if (
    collection.clockReadings.some(
      (value, index) =>
        !Number.isFinite(value) ||
        (index > 0 && value < collection.clockReadings[index - 1]!),
    )
  ) {
    return {
      collectionJson: null,
      reasons: ['BENCHMARK_COLLECTION_CLOCK_INVALID'],
    };
  }
  const collectionJson = canonicalJson(collection);
  if (
    Buffer.byteLength(collectionJson, 'utf8') > MAX_BENCHMARK_COLLECTION_BYTES
  ) {
    return {
      collectionJson: null,
      reasons: ['BENCHMARK_COLLECTION_TOO_LARGE'],
    };
  }
  return { collectionJson, reasons: [] };
}

/**
 * Finalize from collected bytes and caller-provided adjudications. A version 2
 * collection carries the complete serializable input, so the caller's `input`
 * is only a placeholder: the recorded input is reconstructed with inert
 * providers and a NaN clock, and its digest is verified before use. Version 1
 * artifacts still bind to the caller-supplied input. Adjudications always come
 * from the explicit argument, never from the artifact.
 * Replay uses only the recorded result and clock data, never the original
 * provider. Reviewer attestation remains unsupported and the unattended gate
 * stays shut.
 */
export async function finalizeBenchmark(
  input: BenchmarkRunInput,
  collectionJson: string,
  adjudications: readonly BenchmarkAdjudication[],
): Promise<BenchmarkRunResult> {
  const invalid = (): BenchmarkRunResult =>
    failureResult(['BENCHMARK_COLLECTION_INVALID']);
  if (
    !isPlainObject(input) ||
    !Array.isArray(adjudications) ||
    (input.matrix !== undefined && !Array.isArray(input.matrix))
  ) {
    return invalid();
  }
  if (
    typeof collectionJson !== 'string' ||
    Buffer.byteLength(collectionJson, 'utf8') > MAX_BENCHMARK_COLLECTION_BYTES
  ) {
    return invalid();
  }
  let collection: Record<string, unknown>;
  try {
    const parsed: unknown = JSON.parse(collectionJson);
    if (!isPlainObject(parsed)) return invalid();
    collection = parsed;
  } catch {
    return invalid();
  }
  const version = collection.version;
  if (version !== 1 && version !== 2) return invalid();
  if (collection.privacy !== 'private-unredacted-model-output')
    return invalid();
  const allowedKeys = [
    'version',
    'privacy',
    'inputDigest',
    'clockReadings',
    'outputs',
    ...(version === 2 ? ['input'] : []),
  ];
  if (Object.keys(collection).some((key) => !allowedKeys.includes(key)))
    return invalid();
  if (
    typeof collection.inputDigest !== 'string' ||
    !Array.isArray(collection.outputs) ||
    !Array.isArray(collection.clockReadings)
  )
    return invalid();

  let effectiveInput: BenchmarkRunInput = input;
  if (version === 2) {
    const serialized = collection.input;
    if (!isSerializedBenchmarkInput(serialized)) return invalid();
    if (sha256Hex(canonicalJson(serialized)) !== collection.inputDigest)
      return invalid();
    try {
      effectiveInput = deserializeBenchmarkInput(serialized);
    } catch {
      return invalid();
    }
  } else if (collection.inputDigest !== collectionInputDigest(input)) {
    return invalid();
  }

  const outputs = collection.outputs as BenchmarkCollection['outputs'];
  const clockReadings = collection.clockReadings as number[];
  const members = effectiveInput.matrix ?? [
    {
      role: effectiveInput.role,
      selector: null,
      provider: effectiveInput.provider,
    },
  ];
  if (
    adjudications.length !== members.length ||
    outputs.length !== members.length * BENCHMARK_CASE_IDS.length ||
    clockReadings.length !== outputs.length * 2
  )
    return failureResult(['BENCHMARK_COLLECTION_INCOMPLETE']);
  for (let i = 0; i < outputs.length; i++) {
    const entry = outputs[i];
    const member = members[Math.floor(i / BENCHMARK_CASE_IDS.length)];
    if (
      !isPlainObject(entry) ||
      Object.keys(entry).length < 6 ||
      Object.keys(entry).length > 7 ||
      Object.keys(entry).some(
        (key) =>
          ![
            'caseId',
            'role',
            'selector',
            'result',
            'thrown',
            'outputDigest',
            'errorDetail',
          ].includes(key),
      ) ||
      (Object.hasOwn(entry, 'errorDetail') &&
        entry.errorDetail !== null &&
        (typeof entry.errorDetail !== 'string' ||
          entry.errorDetail.length > 1200)) ||
      !member ||
      entry.caseId !== BENCHMARK_CASE_IDS[i % BENCHMARK_CASE_IDS.length] ||
      entry.role !== member.role ||
      entry.selector !== member.selector ||
      (entry.thrown !== null && entry.thrown !== PROVIDER_THROWN) ||
      (entry.result !== null && !isPlainObject(entry.result)) ||
      (entry.thrown !== null && entry.result !== null) ||
      (entry.result !== null &&
        canonicalJson(entry.result) !==
          canonicalJson(snapshotProviderResult(entry.result))) ||
      (typeof entry.result?.rawOutput === 'string' &&
        Buffer.byteLength(entry.result.rawOutput, 'utf8') >
          MAX_BENCHMARK_OUTPUT_BYTES) ||
      entry.outputDigest !==
        (typeof entry.result?.rawOutput === 'string'
          ? sha256Hex(entry.result.rawOutput)
          : null)
    )
      return failureResult(['BENCHMARK_COLLECTION_INVALID']);
  }
  let clockIndex = 0;
  const replayClock: Clock = {
    nowMs: () => clockReadings[clockIndex++] ?? NaN,
  };
  const replay = (memberIndex: number): ReviewProvider => {
    let caseIndex = 0;
    return {
      kind: members[memberIndex]!.provider.kind,
      dispose: async () => {},
      run: async () => {
        const entry =
          outputs[memberIndex * BENCHMARK_CASE_IDS.length + caseIndex++];
        if (!entry) throw new Error('benchmark collection exhausted');
        if (entry.thrown !== null) throw new Error(entry.thrown);
        return entry.result as ProviderJobResult;
      },
    };
  };
  const replayInput: BenchmarkRunInput = {
    ...effectiveInput,
    clock: replayClock,
    provider: replay(0),
    adjudication: adjudications[0],
    matrix: effectiveInput.matrix?.map((member, index) => ({
      ...member,
      provider: replay(index),
      adjudication: adjudications[index],
    })),
  };
  return runBenchmark(replayInput);
}

/**
 * A private v2 attestation is never an authorization. It contains unredacted
 * provider output and must be kept out of public reports, logs and uploads.
 * The collection and adjudications are supplied by the caller; this module
 * neither collects nor persists them.
 */
export interface PrivateBenchmarkAttestation {
  schemaVersion: 2;
  kind: 'insights-review-private-benchmark-attestation';
  privacy: 'private-unredacted-model-output';
  input: Omit<
    BenchmarkRunInput,
    'provider' | 'clock' | 'adjudication' | 'matrix'
  > & {
    providerKind: 'fake' | 'omp';
    matrix: Array<{
      role: BenchmarkRunnerRole;
      selector: string;
      providerKind: 'fake' | 'omp';
    }>;
  };
  collection: BenchmarkCollection;
  adjudications: BenchmarkAdjudication[];
  report: BenchmarkReport;
}

function closedObject(
  value: unknown,
  required: readonly string[],
  optional: readonly string[] = [],
): value is Record<string, unknown> {
  return (
    isPlainObject(value) &&
    required.every((key) => Object.hasOwn(value, key)) &&
    Object.keys(value).every(
      (key) => required.includes(key) || optional.includes(key),
    )
  );
}

function closedArray(
  value: unknown,
  check: (entry: unknown) => boolean,
): boolean {
  return Array.isArray(value) && value.every(check);
}

const closedRange = (value: unknown): boolean =>
  value === null || closedObject(value, ['start', 'end']);
const closedEvidence = (value: unknown): boolean =>
  closedObject(value, [
    'id',
    'kind',
    'commit',
    'path',
    'lineRange',
    'sha256',
  ]) && closedRange(value.lineRange);
const closedProposal = (value: unknown): boolean =>
  closedObject(value, [
    'kind',
    'proposals',
    'evidenceIds',
    'requestedEvidence',
    'uncertainty',
    'noImpactReason',
    'notes',
  ]) &&
  closedObject(value.uncertainty, ['level', 'reasons']) &&
  closedArray(value.proposals, (proposal) =>
    closedObject(proposal, ['documentKind', 'document', 'evidenceIds']),
  );
const closedPacket = (value: unknown): boolean =>
  closedObject(value, [
    'packetId',
    'taskKey',
    'createdAtIso',
    'priorAccepted',
    'selectedDiff',
    'sourceSnapshots',
    'metadataSubset',
    'registrySubset',
    'evidenceIndex',
    'caps',
    'limitations',
  ]) &&
  (value.priorAccepted === null ||
    closedObject(value.priorAccepted, ['documents'])) &&
  (value.metadataSubset === null ||
    closedObject(value.metadataSubset, ['sha256', 'content'])) &&
  (value.registrySubset === null ||
    closedObject(value.registrySubset, [
      'providers',
      'implementations',
      'taxonomy',
    ])) &&
  closedObject(value.caps, [
    'maxTotalBytes',
    'maxSnapshotsPerPacket',
    'maxDiffEntriesPerPacket',
    'maxBytesPerSnapshot',
  ]) &&
  closedArray(value.selectedDiff, (entry) =>
    closedObject(entry, ['evidenceId', 'path', 'change', 'hunk', 'truncated']),
  ) &&
  closedArray(
    value.sourceSnapshots,
    (entry) =>
      closedObject(entry, [
        'evidenceId',
        'content',
        'lineRange',
        'truncated',
      ]) && closedRange(entry.lineRange),
  ) &&
  closedArray(
    value.evidenceIndex,
    (entry) =>
      closedObject(entry, [
        'id',
        'kind',
        'revision',
        'path',
        'lineRange',
        'sha256',
        'note',
      ]) && closedRange(entry.lineRange),
  );

function closedAttestation(
  value: unknown,
): value is PrivateBenchmarkAttestation {
  if (
    !closedObject(value, [
      'schemaVersion',
      'kind',
      'privacy',
      'input',
      'collection',
      'adjudications',
      'report',
    ]) ||
    value.schemaVersion !== 2 ||
    value.kind !== 'insights-review-private-benchmark-attestation' ||
    value.privacy !== 'private-unredacted-model-output'
  )
    return false;
  const input = value.input;
  if (
    !closedObject(input, [
      'role',
      'providerKind',
      'limits',
      'provenance',
      'approval',
      'thresholds',
      'baseline',
      'groundTruth',
      'cases',
      'matrix',
    ]) ||
    !closedObject(input.limits, [
      'maxRequests',
      'maxToolCalls',
      'maxOutputTokens',
      'wallTimeMs',
    ]) ||
    !closedObject(input.provenance, [
      'harnessId',
      'harnessVersion',
      'datasetCommit',
      'promptPolicyDigest',
      'schemaPolicyDigest',
      'providerKind',
      'generatedAtIso',
    ]) ||
    !closedObject(input.approval, [
      'approvedBy',
      'approvedAtIso',
      'approvedCaseIds',
      'approvedSelectors',
    ]) ||
    !closedObject(input.thresholds, [
      'maxFailureRate',
      'maxTotalTokens',
      'maxTimeMs',
      'cases',
    ]) ||
    !closedObject(input.thresholds.cases, BENCHMARK_CASE_IDS) ||
    !Object.values(input.thresholds.cases).every((entry) =>
      closedObject(entry, [
        'minAccuracy',
        'minAccuracyDeltaVsBaseline',
        'maxTotalTokens',
        'maxTimeMs',
        'maxFailures',
      ]),
    ) ||
    !closedObject(input.baseline, [
      'performedBy',
      'performedAtIso',
      'method',
      'cases',
    ]) ||
    !closedArray(input.baseline.cases, (entry) =>
      closedObject(entry, [
        'caseId',
        'accuracy',
        'totalTokens',
        'timeMs',
        'failures',
        'attempts',
      ]),
    ) ||
    !closedObject(input.groundTruth, [
      'authoredBy',
      'authoredAtIso',
      'method',
      'cases',
    ]) ||
    !closedArray(
      input.groundTruth.cases,
      (entry) =>
        closedObject(entry, ['caseId', 'findings'], ['reviewerDecision']) &&
        closedArray(entry.findings, (finding) =>
          closedObject(finding, ['id', 'statement', 'requiredEvidenceIds']),
        ),
    ) ||
    !closedArray(
      input.cases,
      (entry) =>
        closedObject(
          entry,
          ['caseId', 'packet', 'evidence'],
          ['reviewerProposal'],
        ) &&
        closedPacket(entry.packet) &&
        closedArray(entry.evidence, closedEvidence) &&
        (!Object.hasOwn(entry, 'reviewerProposal') ||
          closedProposal(entry.reviewerProposal)),
    ) ||
    !closedArray(input.matrix, (entry) =>
      closedObject(entry, ['role', 'selector', 'providerKind']),
    ) ||
    !closedArray(
      value.adjudications,
      (entry) =>
        closedObject(entry, [
          'adjudicatedBy',
          'adjudicatedAtIso',
          'method',
          'cases',
        ]) &&
        closedArray(
          entry.cases,
          (item) =>
            closedObject(
              item,
              ['caseId', 'outputDigest', 'unexpectedProposalCount', 'findings'],
              ['unexpectedProposalIndices', 'ignoredProposalIndices'],
            ) &&
            closedArray(item.findings, (finding) =>
              closedObject(
                finding,
                ['findingId', 'verdict'],
                ['proposalIndices'],
              ),
            ),
        ),
    )
  )
    return false;
  return true;
}

/**
 * PRIVATE DATA: a bundle of private v2 attestations, one per finalized
 * collection/matrix member. Like each member it contains unredacted model
 * output and is never an authorization by itself; the run gate replays and
 * re-verifies every member before coverage is enforced.
 *
 * The guard is closed and bounded: unknown keys, an empty or oversized member
 * list, or any member that fails the existing closed attestation check is
 * rejected. It deliberately performs no replay, digest, or policy work so
 * verification policy stays in the gate.
 */
export interface PrivateBenchmarkAttestationBundle {
  schemaVersion: 1;
  kind: 'insights-review-private-benchmark-attestation-bundle';
  privacy: 'private-unredacted-model-output';
  members: PrivateBenchmarkAttestation[];
}

/** Hard bound on bundle members; the matrix is far smaller than this. */
const MAX_BUNDLE_MEMBERS = 32;

export function isPrivateBenchmarkAttestationBundle(
  value: unknown,
): value is PrivateBenchmarkAttestationBundle {
  if (!closedObject(value, ['schemaVersion', 'kind', 'privacy', 'members'])) {
    return false;
  }
  const members = value.members;
  return (
    value.schemaVersion === 1 &&
    value.kind === 'insights-review-private-benchmark-attestation-bundle' &&
    value.privacy === 'private-unredacted-model-output' &&
    Array.isArray(members) &&
    members.length >= 1 &&
    members.length <= MAX_BUNDLE_MEMBERS &&
    members.every(closedAttestation)
  );
}

/**
 * Verify consistency only, never permission to run. Inputs and outputs are
 * caller-supplied claims; the operator and provider identities are not
 * authenticated. Errors deliberately contain no private artifact data.
 *
 * Snapshot and diff text count as evidence only when recomputed here from
 * pinned commits: every cited evidence ref must carry a source snapshot whose
 * bytes match the committed blob, or, for a content-aware slice, exactly the
 * requested lines of that blob with the slice digest recorded in both the
 * evidence index and the snapshot range, and attested diff text is refused
 * outright —
 * the attestation schema records no immutable commit pair from which a diff
 * could be recomputed, so any provided hunk would be unverifiable prose.
 */
export async function verifyPrivateBenchmarkAttestation(
  bytes: Uint8Array | string,
  config: BenchmarkGateInput,
  repositoryRoot: string,
): Promise<{ ok: boolean; reasons: string[] }> {
  const fail = (reason: string) => ({ ok: false, reasons: [reason] });
  try {
    if (
      (typeof bytes === 'string'
        ? Buffer.byteLength(bytes, 'utf8')
        : bytes.byteLength) > MAX_BENCHMARK_COLLECTION_BYTES
    )
      return fail('ATTESTATION_TOO_LARGE');
    if (sha256Hex(bytes) !== config.approval.benchmarkDigest)
      return fail('ATTESTATION_DIGEST_MISMATCH');
    const text =
      typeof bytes === 'string'
        ? bytes
        : new TextDecoder('utf-8', { fatal: true }).decode(bytes);
    const artifact: unknown = JSON.parse(text);
    if (!closedAttestation(artifact)) return fail('ATTESTATION_SCHEMA_INVALID');
    const data = artifact.input;
    if (
      !repositoryRoot ||
      (data.providerKind !== 'fake' && data.providerKind !== 'omp') ||
      data.matrix.length === 0 ||
      data.matrix.some((member) => member.providerKind !== data.providerKind)
    )
      return fail('ATTESTATION_INPUT_INVALID');
    const datasetCommit = data.provenance.datasetCommit as unknown;
    if (
      typeof datasetCommit !== 'string' ||
      !COMMIT.test(datasetCommit) ||
      !commitExists(repositoryRoot, datasetCommit)
    )
      return fail('ATTESTATION_PROVENANCE_INVALID');
    for (const entry of data.cases) {
      if (entry.packet.selectedDiff.length > 0)
        return fail('ATTESTATION_DIFF_UNVERIFIED');
      const indexById = new Map(
        entry.packet.evidenceIndex.map((item) => [item.id, item] as const),
      );
      const refIds = new Set(entry.evidence.map((ref) => ref.id));
      for (const ref of entry.evidence) {
        if (
          !COMMIT.test(ref.commit) ||
          assertDatasetRelativePath(ref.path, 'evidence.path') !== ref.path ||
          (ref.lineRange !== null && !isLineRange(ref.lineRange))
        )
          return fail('ATTESTATION_EVIDENCE_INVALID');
        const refRange = ref.lineRange;
        const indexEntry = indexById.get(ref.id);
        if (
          indexEntry === undefined ||
          indexEntry.path !== ref.path ||
          indexEntry.revision !== ref.commit
        )
          return fail('ATTESTATION_EVIDENCE_INVALID');
        const blob = readBlobAt(repositoryRoot, ref.commit, ref.path);
        if (refRange === null) {
          if (sha256Hex(blob) !== ref.sha256)
            return fail('ATTESTATION_EVIDENCE_INVALID');
          // A whole-file ref may be represented by one slice entry; the
          // per-snapshot slice verification below binds it to the bytes.
          if (
            indexEntry.lineRange === null
              ? indexEntry.sha256 !== ref.sha256
              : !isLineRange(indexEntry.lineRange)
          )
            return fail('ATTESTATION_EVIDENCE_INVALID');
        } else {
          let expected: Buffer;
          try {
            expected = sliceLines(blob, refRange.start, refRange.end);
          } catch {
            return fail('ATTESTATION_EVIDENCE_INVALID');
          }
          if (
            indexEntry.sha256 !== ref.sha256 ||
            indexEntry.lineRange === null ||
            !isLineRange(indexEntry.lineRange) ||
            indexEntry.lineRange.start !== refRange.start ||
            indexEntry.lineRange.end !== refRange.end ||
            sha256Hex(expected) !== ref.sha256
          )
            return fail('ATTESTATION_EVIDENCE_INVALID');
        }
        const snapshots = entry.packet.sourceSnapshots.filter(
          (item) => item.evidenceId === ref.id,
        );
        if (snapshots.length === 0) return fail('ATTESTATION_SNAPSHOT_MISSING');
        for (const snapshot of snapshots) {
          const snapshotRange = snapshot.lineRange;
          if (snapshotRange === null) {
            if (refRange !== null || indexEntry.lineRange !== null)
              return fail('ATTESTATION_EVIDENCE_INVALID');
            const content = Buffer.from(snapshot.content, 'utf8');
            if (
              snapshot.truncated
                ? !blob.subarray(0, content.length).equals(content)
                : !blob.equals(content)
            )
              return fail('ATTESTATION_EVIDENCE_INVALID');
            continue;
          }
          if (!isLineRange(snapshotRange))
            return fail('ATTESTATION_EVIDENCE_INVALID');
          let expected: Buffer;
          try {
            expected = sliceLines(blob, snapshotRange.start, snapshotRange.end);
          } catch {
            return fail('ATTESTATION_EVIDENCE_INVALID');
          }
          if (
            snapshot.truncated ||
            indexEntry.lineRange === null ||
            !isLineRange(indexEntry.lineRange) ||
            indexEntry.lineRange.start !== snapshotRange.start ||
            indexEntry.lineRange.end !== snapshotRange.end ||
            sha256Hex(expected) !== indexEntry.sha256 ||
            !Buffer.from(snapshot.content, 'utf8').equals(expected) ||
            (refRange !== null &&
              (snapshotRange.start !== refRange.start ||
                snapshotRange.end !== refRange.end))
          )
            return fail('ATTESTATION_EVIDENCE_INVALID');
        }
      }
      // Additional snapshots are content-aware slices of a pinned case
      // evidence blob, not catalogue refs: recompute their range from the
      // pinned bytes and require the index entry and snapshot to agree.
      for (const snapshot of entry.packet.sourceSnapshots) {
        if (refIds.has(snapshot.evidenceId)) continue;
        const indexEntry = indexById.get(snapshot.evidenceId);
        if (
          indexEntry === undefined ||
          (indexEntry.kind !== 'docs-snapshot' &&
            indexEntry.kind !== 'source-snapshot') ||
          !isLineRange(snapshot.lineRange) ||
          indexEntry.lineRange === null ||
          !isLineRange(indexEntry.lineRange) ||
          snapshot.lineRange.start !== indexEntry.lineRange.start ||
          snapshot.lineRange.end !== indexEntry.lineRange.end ||
          typeof indexEntry.revision !== 'string' ||
          !COMMIT.test(indexEntry.revision) ||
          assertDatasetRelativePath(indexEntry.path, 'evidence.path') !==
            indexEntry.path
        )
          return fail('ATTESTATION_EVIDENCE_INVALID');
        const blob = readBlobAt(
          repositoryRoot,
          indexEntry.revision,
          indexEntry.path,
        );
        let expected: Buffer;
        try {
          expected = sliceLines(
            blob,
            snapshot.lineRange.start,
            snapshot.lineRange.end,
          );
        } catch {
          return fail('ATTESTATION_EVIDENCE_INVALID');
        }
        if (
          snapshot.truncated ||
          sha256Hex(expected) !== indexEntry.sha256 ||
          !Buffer.from(snapshot.content, 'utf8').equals(expected)
        )
          return fail('ATTESTATION_EVIDENCE_INVALID');
      }
    }
    const inert = (kind: 'fake' | 'omp'): ReviewProvider => ({
      kind,
      run: async () => {
        throw new Error('unreachable attestation provider');
      },
      dispose: async () => {},
    });
    const { providerKind, matrix, ...rest } = data;
    const input: BenchmarkRunInput = {
      ...rest,
      provider: inert(providerKind),
      clock: { nowMs: () => NaN },
      matrix: matrix.map((member) => ({
        role: member.role,
        selector: member.selector,
        provider: inert(member.providerKind),
      })),
    };
    const result = await finalizeBenchmark(
      input,
      canonicalJson(artifact.collection),
      artifact.adjudications,
    );
    // Consistency only: the replay must reproduce the exact report bytes.
    // `result.ok` reflects threshold/baseline acceptance, not reproducibility;
    // conflating them would report a genuine threshold failure as a replay
    // mismatch and hide why the report is not acceptable. Threshold reasons
    // surface through evaluateBenchmarkGate below.
    if (
      !result.reportJson ||
      canonicalJson(artifact.report) !== result.reportJson
    )
      return fail('ATTESTATION_REPLAY_MISMATCH');
    const verdict = evaluateBenchmarkGate({
      ...config,
      reportBytes: result.reportJson,
      approval: {
        ...config.approval,
        benchmarkDigest: sha256Hex(result.reportJson),
      },
    });
    // A per-member bundle verification intentionally requests only the one
    // pair that member measured, leaving the other role arrays empty. The
    // selector-presence check is therefore relaxed only when at least one
    // selector was requested; a wholly empty selector map still fails closed.
    // Full configured coverage is enforced by the gate via
    // evaluateBenchmarkWaivers, and all other selector, approval, provider,
    // and policy checks still apply.
    const partialRoleSelectors = (
      ['extractor', 'analyst', 'reviewer'] as const
    ).some((role) => (config.roleSelectors[role]?.length ?? 0) > 0);
    const reasons = verdict.reasons.filter(
      (reason) =>
        reason !== 'REPORT_V1_ATTESTATION_UNSUPPORTED' &&
        reason !== 'REPORT_REVIEWER_ATTESTATION_UNSUPPORTED' &&
        !(reason === 'REPORT_CONFIG_SELECTORS_MISSING' && partialRoleSelectors),
    );
    // Surface the real reason codes (thresholds, baseline, selectors) instead
    // of a generic mismatch: the gate message must say why the measured
    // benchmark is not acceptable.
    return reasons.length === 0
      ? { ok: true, reasons: [] }
      : { ok: false, reasons };
  } catch {
    return fail('ATTESTATION_INVALID');
  }
}
