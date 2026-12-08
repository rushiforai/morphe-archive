// Deterministic evaluation of plan-08 benchmark reports (Adobe Reader docs,
// SidelineSwap transition, Fizz multi-targets).
//
// This module owns the report shape, the fixed case catalogue, and the pure
// verification path used by the unattended bulk-run gate. It performs no I/O,
// no clock reads, no network access, and no model calls: callers supply the
// exact report bytes and the operator approval read from config.
//
// A report is only accepted when all of the following hold:
//   - the bytes are UTF-8 JSON matching the closed schema below;
//   - every specified case is present at least once, in scope, and passed;
//   - each case cites the required evidence IDs, and every citation is an
//     immutable (full commit + exact SHA-256) repository path;
//   - per-case measured accuracy/tokens/time/failures meet explicit thresholds
//     and the manual baseline;
//   - provenance (harness, dataset commit, policy digests, provider kind) and
//     operator approval (identity, timestamp, case IDs, selectors) are present;
//   - the report's prompt/schema policy digests equal the exact digests the run
//     passes to discovery, so stale-policy reports cannot unlock current work;
//   - configured role/selector pairs have matching measured resolved identities.
// The unattended gate currently remains closed until reviewer decision
// attestation is implemented.
//
// A digest match alone is never sufficient. The config gate binds the report
// digest; this module binds the report content to the run configuration.
// All of these fields are self-reported: a match proves the report claims the
// same policy inputs, not that a human approved it or that the measurements
// are authentic.

import {
  assertDatasetRelativePath,
  isAndroidPackageName,
  isPlainObject,
  sha256Hex,
} from './paths';
import type { ReviewConfig } from './types';

export const BENCHMARK_REPORT_KIND = 'insights-review-benchmark';
export const BENCHMARK_HARNESS_ID = 'insights-review-benchmark';
// Version 1 report bytes without resolved.role are no longer accepted.
export const BENCHMARK_HARNESS_VERSION = 1;

export const BENCHMARK_CASE_IDS = [
  'adobe-reader-documentation',
  'sidelineswap-transition',
  'fizz-multi-target',
] as const;

export type BenchmarkCaseId = (typeof BENCHMARK_CASE_IDS)[number];
export type BenchmarkProviderKind = 'fake' | 'omp';
export type BenchmarkEvidenceKind = 'docs-path' | 'git-blob';

export interface BenchmarkEvidenceRequirement {
  /** Stable identifier the report must use for this evidence citation. */
  readonly id: string;
  readonly kind: BenchmarkEvidenceKind;
  /** Exact repository-relative path the benchmark case depends on. */
  readonly path: string;
}

export interface BenchmarkCaseSpec {
  readonly id: BenchmarkCaseId;
  readonly title: string;
  readonly packages: readonly {
    readonly packageName: string;
    readonly versions: readonly string[];
  }[];
  readonly requiredEvidence: readonly BenchmarkEvidenceRequirement[];
}

/**
 * The three fixed plan-08 benchmark cases. These identifiers are part of the
 * report contract: a report that omits, renames, or re-scopes a case is
 * incomplete and fails closed.
 */
export const BENCHMARK_CASES: readonly BenchmarkCaseSpec[] = [
  {
    id: 'adobe-reader-documentation',
    title: 'Adobe Reader documented observations',
    packages: [{ packageName: 'com.adobe.reader', versions: ['26.9.2.50367'] }],
    requiredEvidence: [
      {
        id: 'ev-adobe-reader-architecture',
        kind: 'docs-path',
        path: 'docs/adobe-reader/architecture.md',
      },
      {
        id: 'ev-adobe-reader-observations',
        kind: 'git-blob',
        path: 'insights/apps/com.adobe.reader/26.9.2.50367/observations.json',
      },
    ],
  },
  {
    id: 'sidelineswap-transition',
    title: 'SidelineSwap version transition',
    packages: [
      {
        packageName: 'com.sidelineswap.android',
        versions: ['1.52.0', '2.3.2'],
      },
    ],
    requiredEvidence: [
      {
        id: 'ev-sidelineswap-source-observations',
        kind: 'git-blob',
        path: 'insights/apps/com.sidelineswap.android/1.52.0/observations.json',
      },
      {
        id: 'ev-sidelineswap-target-observations',
        kind: 'git-blob',
        path: 'insights/apps/com.sidelineswap.android/2.3.2/observations.json',
      },
      {
        id: 'ev-sidelineswap-architecture',
        kind: 'docs-path',
        path: 'docs/sidelineswap/architecture.md',
      },
    ],
  },
  {
    id: 'fizz-multi-target',
    title: 'Fizz multi-target observability',
    packages: [
      {
        packageName: 'com.ashtoncofer.Buzz',
        versions: ['1.54.0', '1.72.0'],
      },
    ],
    requiredEvidence: [
      {
        id: 'ev-fizz-architecture',
        kind: 'docs-path',
        path: 'docs/fizz/architecture.md',
      },
      {
        id: 'ev-fizz-patches',
        kind: 'docs-path',
        path: 'docs/fizz/patches.md',
      },
      {
        id: 'ev-fizz-backfill-manifest',
        kind: 'git-blob',
        path: 'insights/historical/backfill-manifest.json',
      },
    ],
  },
] as const;

export interface BenchmarkEvidenceRef {
  id: string;
  kind: BenchmarkEvidenceKind;
  /** Full 40-hex commit; branches, tags, and short hashes are not immutable. */
  commit: string;
  path: string;
  lineRange: { start: number; end: number } | null;
  /** SHA-256 of the exact bytes behind the citation. */
  sha256: string;
}

export interface BenchmarkCaseMetrics {
  accuracy: number;
  inputTokens: number;
  outputTokens: number;
  totalTokens: number;
  timeMs: number;
  failures: number;
  attempts: number;
}

export interface BenchmarkCaseResult {
  caseId: BenchmarkCaseId;
  packageScope: Array<{ packageName: string; versions: string[] }>;
  evidenceIds: string[];
  resolved: {
    role: 'extractor' | 'analyst' | 'reviewer';
    providerKind: BenchmarkProviderKind;
    selector: string;
    /** Concrete provider model identity; empty means unresolved and fails. */
    modelId: string;
    usedFallback: boolean;
  };
  metrics: BenchmarkCaseMetrics;
  status: 'passed' | 'failed';
  failureReasons: string[];
}

export interface BenchmarkBaselineCase {
  caseId: BenchmarkCaseId;
  accuracy: number;
  totalTokens: number;
  timeMs: number;
  failures: number;
  attempts: number;
}

export interface BenchmarkCaseThreshold {
  minAccuracy: number;
  /** Measured accuracy must be at least baseline accuracy + this delta. */
  minAccuracyDeltaVsBaseline: number;
  maxTotalTokens: number;
  maxTimeMs: number;
  maxFailures: number;
}

export interface BenchmarkThresholds {
  /** Aggregate failures / attempts across all cases. */
  maxFailureRate: number;
  maxTotalTokens: number;
  maxTimeMs: number;
  cases: Record<BenchmarkCaseId, BenchmarkCaseThreshold>;
}

export interface BenchmarkReport {
  schemaVersion: 1;
  kind: typeof BENCHMARK_REPORT_KIND;
  provenance: {
    harnessId: typeof BENCHMARK_HARNESS_ID;
    harnessVersion: typeof BENCHMARK_HARNESS_VERSION;
    /** Full 40-hex dataset revision the benchmark was evaluated against. */
    datasetCommit: string;
    promptPolicyDigest: string;
    schemaPolicyDigest: string;
    providerKind: BenchmarkProviderKind;
    generatedAtIso: string;
  };
  approval: {
    approvedBy: string;
    approvedAtIso: string;
    approvedCaseIds: BenchmarkCaseId[];
    approvedSelectors: string[];
  };
  thresholds: BenchmarkThresholds;
  baseline: {
    performedBy: string;
    performedAtIso: string;
    method: string;
    cases: BenchmarkBaselineCase[];
  };
  cases: BenchmarkCaseResult[];
  evidence: BenchmarkEvidenceRef[];
  verdict: 'passed' | 'failed';
}

export interface BenchmarkBaselineComparison {
  caseId: BenchmarkCaseId;
  accuracyDelta: number;
  tokenDelta: number;
  timeMsDelta: number;
  /**
   * Measured failure rate minus baseline failure rate. Rates, not raw counts:
   * a 1-failure run in 10 attempts and a 1-failure run in 1 attempt are not
   * equivalent, so attempt counts must be reflected in the comparison.
   */
  failureRateDelta: number;
}

export interface BenchmarkEvaluation {
  ok: boolean;
  /** Stable, sorted, de-duplicated reason codes. */
  reasons: string[];
  report: BenchmarkReport | null;
  comparisons: BenchmarkBaselineComparison[];
}

export interface BenchmarkGateInput {
  reportBytes: Uint8Array | string;
  approval: NonNullable<ReviewConfig['benchmarkGate']>;
  providerKind: ReviewConfig['provider']['kind'];
  /**
   * Primary and fallback selectors that must be measured, grouped by their
   * actual role. The run gate omits selectors explicitly waived in the gate
   * record; other callers may pass every configured selector.
   */
  roleSelectors: Record<
    'extractor' | 'analyst' | 'reviewer',
    readonly string[]
  >;
  /**
   * Prompt policy digest carried by the exact discovery request this run will
   * execute (the frozen `DiscoveryRequest.promptPolicyDigest`), not a
   * recomputed or caller-supplied default.
   */
  promptPolicyDigest: string;
  /** Schema policy digest carried by that same discovery request. */
  schemaPolicyDigest: string;
}

export interface BenchmarkGateVerdict {
  ok: boolean;
  reasons: string[];
}

// Bound parsing work for untrusted reports before decoding or JSON parsing.
// Strings are bounded in UTF-16 code units; byte inputs are bounded in bytes.
const MAX_REPORT_INPUT_LENGTH = 4 * 1024 * 1024;
const SHA256 = /^[0-9a-f]{64}$/;
const COMMIT = /^[0-9a-f]{40}$/;
const EVIDENCE_ID = /^ev-[a-z0-9][a-z0-9-]*$/;
const SELECTOR =
  /^[A-Za-z0-9][A-Za-z0-9._@:-]*\/[A-Za-z0-9][A-Za-z0-9._@:/-]*$/;
const VERSION_NAME = /^[A-Za-z0-9][A-Za-z0-9._~-]*$/;
const ISO_TIMESTAMP =
  /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?(?:Z|[+-]\d{2}:\d{2})$/;

const TOP_LEVEL_KEYS = [
  'schemaVersion',
  'kind',
  'provenance',
  'approval',
  'thresholds',
  'baseline',
  'cases',
  'evidence',
  'verdict',
] as const;

const EXPECTED_CASE_IDS: readonly BenchmarkCaseId[] = BENCHMARK_CASE_IDS;

function finish(reasons: string[]): string[] {
  return [...new Set(reasons)].sort();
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

function isFiniteNumber(value: unknown): value is number {
  return typeof value === 'number' && Number.isFinite(value);
}

function isNonNegativeInteger(value: unknown): value is number {
  return Number.isSafeInteger(value) && (value as number) >= 0;
}

function isUnitInterval(value: unknown): value is number {
  return isFiniteNumber(value) && value >= 0 && value <= 1;
}

function checkExactKeys(
  value: Record<string, unknown>,
  allowed: readonly string[],
  path: string,
  reasons: string[],
): void {
  for (const key of Object.keys(value).sort()) {
    if (!allowed.includes(key))
      reasons.push(`REPORT_SCHEMA_INVALID:${path}.${key}`);
  }
}

function validateLineRange(
  value: unknown,
  path: string,
  reasons: string[],
): { start: number; end: number } | null {
  if (value === null) return null;
  if (!isPlainObject(value)) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}`);
    return null;
  }
  checkExactKeys(value, ['start', 'end'], path, reasons);
  if (
    !isNonNegativeInteger(value.start) ||
    !isNonNegativeInteger(value.end) ||
    value.start < 1 ||
    value.end < value.start
  ) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}`);
    return null;
  }
  return { start: value.start, end: value.end };
}

function validateProvenance(
  value: unknown,
  reasons: string[],
): BenchmarkReport['provenance'] | null {
  if (!isPlainObject(value)) {
    reasons.push('REPORT_PROVENANCE_MISSING');
    return null;
  }
  checkExactKeys(
    value,
    [
      'harnessId',
      'harnessVersion',
      'datasetCommit',
      'promptPolicyDigest',
      'schemaPolicyDigest',
      'providerKind',
      'generatedAtIso',
    ],
    'provenance',
    reasons,
  );
  let ok = true;
  if (value.harnessId !== BENCHMARK_HARNESS_ID) {
    reasons.push('REPORT_PROVENANCE_INVALID:harnessId');
    ok = false;
  }
  if (value.harnessVersion !== BENCHMARK_HARNESS_VERSION) {
    reasons.push('REPORT_PROVENANCE_INVALID:harnessVersion');
    ok = false;
  }
  if (
    typeof value.datasetCommit !== 'string' ||
    !COMMIT.test(value.datasetCommit)
  ) {
    reasons.push('REPORT_PROVENANCE_INVALID:datasetCommit');
    ok = false;
  }
  if (
    typeof value.promptPolicyDigest !== 'string' ||
    !SHA256.test(value.promptPolicyDigest)
  ) {
    reasons.push('REPORT_PROVENANCE_INVALID:promptPolicyDigest');
    ok = false;
  }
  if (
    typeof value.schemaPolicyDigest !== 'string' ||
    !SHA256.test(value.schemaPolicyDigest)
  ) {
    reasons.push('REPORT_PROVENANCE_INVALID:schemaPolicyDigest');
    ok = false;
  }
  if (value.providerKind !== 'fake' && value.providerKind !== 'omp') {
    reasons.push('REPORT_PROVENANCE_INVALID:providerKind');
    ok = false;
  }
  if (!isIsoTimestamp(value.generatedAtIso)) {
    reasons.push('REPORT_PROVENANCE_INVALID:generatedAtIso');
    ok = false;
  }
  if (!ok) return null;
  return value as unknown as BenchmarkReport['provenance'];
}

function validateApproval(
  value: unknown,
  reasons: string[],
): BenchmarkReport['approval'] | null {
  if (!isPlainObject(value)) {
    reasons.push('REPORT_APPROVAL_MISSING');
    return null;
  }
  checkExactKeys(
    value,
    ['approvedBy', 'approvedAtIso', 'approvedCaseIds', 'approvedSelectors'],
    'approval',
    reasons,
  );
  let ok = true;
  if (!nonEmptyString(value.approvedBy, 200)) {
    reasons.push('REPORT_APPROVAL_INVALID:approvedBy');
    ok = false;
  }
  if (!isIsoTimestamp(value.approvedAtIso)) {
    reasons.push('REPORT_APPROVAL_INVALID:approvedAtIso');
    ok = false;
  }
  const approvedCaseIds: BenchmarkCaseId[] = [];
  if (!Array.isArray(value.approvedCaseIds)) {
    reasons.push('REPORT_APPROVAL_INVALID:approvedCaseIds');
    ok = false;
  } else {
    const seen = new Set<string>();
    for (const entry of value.approvedCaseIds) {
      if (
        typeof entry !== 'string' ||
        !EXPECTED_CASE_IDS.includes(entry as BenchmarkCaseId) ||
        seen.has(entry)
      ) {
        reasons.push('REPORT_APPROVAL_INVALID:approvedCaseIds');
        ok = false;
        continue;
      }
      seen.add(entry);
      approvedCaseIds.push(entry as BenchmarkCaseId);
    }
    for (const id of EXPECTED_CASE_IDS) {
      if (!seen.has(id)) reasons.push(`REPORT_APPROVAL_INCOMPLETE:${id}`);
    }
  }
  const approvedSelectors: string[] = [];
  if (
    !Array.isArray(value.approvedSelectors) ||
    value.approvedSelectors.length === 0
  ) {
    reasons.push('REPORT_APPROVAL_INVALID:approvedSelectors');
    ok = false;
  } else {
    const seen = new Set<string>();
    for (const entry of value.approvedSelectors) {
      if (
        typeof entry !== 'string' ||
        entry.length > 256 ||
        !SELECTOR.test(entry) ||
        seen.has(entry)
      ) {
        reasons.push('REPORT_APPROVAL_INVALID:approvedSelectors');
        ok = false;
        continue;
      }
      seen.add(entry);
      approvedSelectors.push(entry);
    }
  }
  if (!ok) return null;
  return {
    approvedBy: value.approvedBy as string,
    approvedAtIso: value.approvedAtIso as string,
    approvedCaseIds,
    approvedSelectors,
  };
}

function validateCaseThreshold(
  value: unknown,
  path: string,
  reasons: string[],
): BenchmarkCaseThreshold | null {
  if (!isPlainObject(value)) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}`);
    return null;
  }
  checkExactKeys(
    value,
    [
      'minAccuracy',
      'minAccuracyDeltaVsBaseline',
      'maxTotalTokens',
      'maxTimeMs',
      'maxFailures',
    ],
    path,
    reasons,
  );
  let ok = true;
  if (!isUnitInterval(value.minAccuracy)) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}.minAccuracy`);
    ok = false;
  }
  if (
    !isFiniteNumber(value.minAccuracyDeltaVsBaseline) ||
    value.minAccuracyDeltaVsBaseline < -1 ||
    value.minAccuracyDeltaVsBaseline > 1
  ) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}.minAccuracyDeltaVsBaseline`);
    ok = false;
  }
  if (!isNonNegativeInteger(value.maxTotalTokens)) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}.maxTotalTokens`);
    ok = false;
  }
  if (!isFiniteNumber(value.maxTimeMs) || value.maxTimeMs <= 0) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}.maxTimeMs`);
    ok = false;
  }
  if (!isNonNegativeInteger(value.maxFailures)) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}.maxFailures`);
    ok = false;
  }
  if (!ok) return null;
  return value as unknown as BenchmarkCaseThreshold;
}

function validateThresholds(
  value: unknown,
  reasons: string[],
): BenchmarkThresholds | null {
  if (!isPlainObject(value)) {
    reasons.push('REPORT_THRESHOLDS_MISSING');
    return null;
  }
  checkExactKeys(
    value,
    ['maxFailureRate', 'maxTotalTokens', 'maxTimeMs', 'cases'],
    'thresholds',
    reasons,
  );
  let ok = true;
  if (!isUnitInterval(value.maxFailureRate)) {
    reasons.push('REPORT_SCHEMA_INVALID:thresholds.maxFailureRate');
    ok = false;
  }
  if (!isNonNegativeInteger(value.maxTotalTokens)) {
    reasons.push('REPORT_SCHEMA_INVALID:thresholds.maxTotalTokens');
    ok = false;
  }
  if (!isFiniteNumber(value.maxTimeMs) || value.maxTimeMs <= 0) {
    reasons.push('REPORT_SCHEMA_INVALID:thresholds.maxTimeMs');
    ok = false;
  }
  const cases: Partial<Record<BenchmarkCaseId, BenchmarkCaseThreshold>> = {};
  if (!isPlainObject(value.cases)) {
    reasons.push('REPORT_THRESHOLDS_MISSING');
    ok = false;
  } else {
    checkExactKeys(value.cases, EXPECTED_CASE_IDS, 'thresholds.cases', reasons);
    for (const id of EXPECTED_CASE_IDS) {
      const entry = value.cases[id];
      if (entry === undefined) {
        reasons.push(`REPORT_THRESHOLDS_MISSING:${id}`);
        ok = false;
        continue;
      }
      const threshold = validateCaseThreshold(
        entry,
        `thresholds.cases.${id}`,
        reasons,
      );
      if (threshold) cases[id] = threshold;
      else ok = false;
    }
  }
  if (!ok) return null;
  return {
    maxFailureRate: value.maxFailureRate as number,
    maxTotalTokens: value.maxTotalTokens as number,
    maxTimeMs: value.maxTimeMs as number,
    cases: cases as unknown as Record<BenchmarkCaseId, BenchmarkCaseThreshold>,
  };
}

function validateBaseline(
  value: unknown,
  reasons: string[],
): BenchmarkReport['baseline'] | null {
  if (!isPlainObject(value)) {
    reasons.push('REPORT_BASELINE_MISSING');
    return null;
  }
  checkExactKeys(
    value,
    ['performedBy', 'performedAtIso', 'method', 'cases'],
    'baseline',
    reasons,
  );
  let ok = true;
  if (!nonEmptyString(value.performedBy, 200)) {
    reasons.push('REPORT_BASELINE_INVALID:performedBy');
    ok = false;
  }
  if (!isIsoTimestamp(value.performedAtIso)) {
    reasons.push('REPORT_BASELINE_INVALID:performedAtIso');
    ok = false;
  }
  if (!nonEmptyString(value.method, 2000)) {
    reasons.push('REPORT_BASELINE_INVALID:method');
    ok = false;
  }
  const cases: BenchmarkBaselineCase[] = [];
  if (!Array.isArray(value.cases)) {
    reasons.push('REPORT_BASELINE_INCOMPLETE');
    return null;
  }
  const seen = new Set<string>();
  for (const entry of value.cases) {
    if (!isPlainObject(entry)) {
      reasons.push('REPORT_BASELINE_INVALID:cases');
      ok = false;
      continue;
    }
    checkExactKeys(
      entry,
      ['caseId', 'accuracy', 'totalTokens', 'timeMs', 'failures', 'attempts'],
      'baseline.cases',
      reasons,
    );
    if (
      typeof entry.caseId !== 'string' ||
      !EXPECTED_CASE_IDS.includes(entry.caseId as BenchmarkCaseId) ||
      seen.has(entry.caseId)
    ) {
      reasons.push('REPORT_BASELINE_INVALID:cases');
      ok = false;
      continue;
    }
    if (
      !isUnitInterval(entry.accuracy) ||
      !isNonNegativeInteger(entry.totalTokens) ||
      !isFiniteNumber(entry.timeMs) ||
      entry.timeMs < 0 ||
      !isNonNegativeInteger(entry.failures) ||
      !isNonNegativeInteger(entry.attempts) ||
      entry.attempts < 1 ||
      entry.failures > entry.attempts
    ) {
      reasons.push('REPORT_BASELINE_INVALID:cases');
      ok = false;
      continue;
    }
    seen.add(entry.caseId);
    cases.push(entry as unknown as BenchmarkBaselineCase);
  }
  for (const id of EXPECTED_CASE_IDS) {
    if (!seen.has(id)) reasons.push(`REPORT_BASELINE_INCOMPLETE:${id}`);
  }
  if (!ok) return null;
  return {
    performedBy: value.performedBy as string,
    performedAtIso: value.performedAtIso as string,
    method: value.method as string,
    cases,
  };
}

function validateEvidence(
  value: unknown,
  reasons: string[],
): BenchmarkEvidenceRef[] | null {
  if (!Array.isArray(value)) {
    reasons.push('REPORT_EVIDENCE_MISSING');
    return null;
  }
  const evidence: BenchmarkEvidenceRef[] = [];
  const seen = new Set<string>();
  for (const entry of value) {
    if (!isPlainObject(entry)) {
      reasons.push('REPORT_EVIDENCE_INVALID');
      continue;
    }
    checkExactKeys(
      entry,
      ['id', 'kind', 'commit', 'path', 'lineRange', 'sha256'],
      'evidence',
      reasons,
    );
    const id = entry.id;
    if (typeof id !== 'string' || !EVIDENCE_ID.test(id) || seen.has(id)) {
      reasons.push(
        typeof id === 'string' && seen.has(id)
          ? `REPORT_EVIDENCE_DUPLICATE:${id}`
          : 'REPORT_EVIDENCE_INVALID:id',
      );
      continue;
    }
    let ok = true;
    if (entry.kind !== 'docs-path' && entry.kind !== 'git-blob') {
      reasons.push(`REPORT_EVIDENCE_INVALID:${id}:kind`);
      ok = false;
    }
    if (typeof entry.commit !== 'string' || !COMMIT.test(entry.commit)) {
      reasons.push(`REPORT_EVIDENCE_NOT_IMMUTABLE:${id}:commit`);
      ok = false;
    }
    if (typeof entry.sha256 !== 'string' || !SHA256.test(entry.sha256)) {
      reasons.push(`REPORT_EVIDENCE_NOT_IMMUTABLE:${id}:sha256`);
      ok = false;
    }
    let path: string | null = null;
    if (typeof entry.path !== 'string') {
      reasons.push(`REPORT_EVIDENCE_INVALID:${id}:path`);
      ok = false;
    } else {
      try {
        path = assertDatasetRelativePath(entry.path, 'evidence.path');
      } catch {
        reasons.push(`REPORT_EVIDENCE_INVALID:${id}:path`);
        ok = false;
      }
    }
    if (
      path !== null &&
      entry.kind === 'docs-path' &&
      !path.startsWith('docs/')
    ) {
      reasons.push(`REPORT_EVIDENCE_INVALID:${id}:path`);
      ok = false;
    }
    const lineRange = validateLineRange(
      entry.lineRange,
      `evidence.${id}.lineRange`,
      reasons,
    );
    if (!ok) continue;
    seen.add(id);
    evidence.push({
      id,
      kind: entry.kind as BenchmarkEvidenceKind,
      commit: entry.commit as string,
      path: path as string,
      lineRange,
      sha256: entry.sha256 as string,
    });
  }
  return evidence;
}

function validateMetrics(
  value: unknown,
  path: string,
  reasons: string[],
): BenchmarkCaseMetrics | null {
  if (!isPlainObject(value)) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}`);
    return null;
  }
  checkExactKeys(
    value,
    [
      'accuracy',
      'inputTokens',
      'outputTokens',
      'totalTokens',
      'timeMs',
      'failures',
      'attempts',
    ],
    path,
    reasons,
  );
  let ok = true;
  if (!isUnitInterval(value.accuracy)) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}.accuracy`);
    ok = false;
  }
  for (const key of [
    'inputTokens',
    'outputTokens',
    'totalTokens',
    'failures',
    'attempts',
  ] as const) {
    if (!isNonNegativeInteger(value[key])) {
      reasons.push(`REPORT_SCHEMA_INVALID:${path}.${key}`);
      ok = false;
    }
  }
  if (!isFiniteNumber(value.timeMs) || value.timeMs < 0) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}.timeMs`);
    ok = false;
  }
  if (!ok) return null;
  const metrics = value as unknown as BenchmarkCaseMetrics;
  // Provider billing may add cache-read, cache-write, or reasoning buckets on
  // top of input+output, so the aggregate is not required to equal their sum.
  // It must not under-report the separately stated input and output counts.
  if (metrics.totalTokens < metrics.inputTokens + metrics.outputTokens) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}.totalTokens`);
    return null;
  }
  if (metrics.attempts < 1 || metrics.failures > metrics.attempts) {
    reasons.push(`REPORT_SCHEMA_INVALID:${path}.attempts`);
    return null;
  }
  return metrics;
}

function validatePackageScope(
  value: unknown,
  spec: BenchmarkCaseSpec,
  reasons: string[],
): Array<{ packageName: string; versions: string[] }> | null {
  if (!Array.isArray(value) || value.length !== spec.packages.length) {
    reasons.push(`REPORT_CASE_SCOPE_INVALID:${spec.id}`);
    return null;
  }
  const scope: Array<{ packageName: string; versions: string[] }> = [];
  const seenPackages = new Set<string>();
  for (const entry of value) {
    if (!isPlainObject(entry)) {
      reasons.push(`REPORT_CASE_SCOPE_INVALID:${spec.id}`);
      return null;
    }
    checkExactKeys(
      entry,
      ['packageName', 'versions'],
      `cases.${spec.id}.packageScope`,
      reasons,
    );
    if (
      typeof entry.packageName !== 'string' ||
      !isAndroidPackageName(entry.packageName) ||
      seenPackages.has(entry.packageName) ||
      !Array.isArray(entry.versions) ||
      entry.versions.length === 0
    ) {
      reasons.push(`REPORT_CASE_SCOPE_INVALID:${spec.id}`);
      return null;
    }
    const expected = spec.packages.find(
      (candidate) => candidate.packageName === entry.packageName,
    );
    if (!expected) {
      reasons.push(`REPORT_CASE_SCOPE_INVALID:${spec.id}`);
      return null;
    }
    const versions: string[] = [];
    const seenVersions = new Set<string>();
    for (const version of entry.versions) {
      if (
        typeof version !== 'string' ||
        !VERSION_NAME.test(version) ||
        seenVersions.has(version)
      ) {
        reasons.push(`REPORT_CASE_SCOPE_INVALID:${spec.id}`);
        return null;
      }
      seenVersions.add(version);
      versions.push(version);
    }
    if (
      versions.length !== expected.versions.length ||
      expected.versions.some((version) => !seenVersions.has(version))
    ) {
      reasons.push(`REPORT_CASE_SCOPE_INVALID:${spec.id}`);
      return null;
    }
    seenPackages.add(entry.packageName);
    scope.push({ packageName: entry.packageName, versions });
  }
  if (seenPackages.size !== spec.packages.length) {
    reasons.push(`REPORT_CASE_SCOPE_INVALID:${spec.id}`);
    return null;
  }
  return scope;
}

function validateCases(
  value: unknown,
  evidenceIds: ReadonlySet<string>,
  reasons: string[],
): BenchmarkCaseResult[] | null {
  if (!Array.isArray(value)) {
    reasons.push('REPORT_CASES_MISSING');
    return null;
  }
  const specs = new Map<string, BenchmarkCaseSpec>(
    BENCHMARK_CASES.map((spec): [string, BenchmarkCaseSpec] => [spec.id, spec]),
  );
  const results: BenchmarkCaseResult[] = [];
  const seen = new Set<string>();
  for (const entry of value) {
    if (!isPlainObject(entry)) {
      reasons.push('REPORT_CASE_INVALID');
      continue;
    }
    checkExactKeys(
      entry,
      [
        'caseId',
        'packageScope',
        'evidenceIds',
        'resolved',
        'metrics',
        'status',
        'failureReasons',
      ],
      'cases',
      reasons,
    );
    if (typeof entry.caseId !== 'string' || !specs.has(entry.caseId)) {
      reasons.push('REPORT_CASE_UNEXPECTED');
      continue;
    }
    const spec = specs.get(entry.caseId) as BenchmarkCaseSpec;
    const caseId = spec.id;
    let ok = true;
    const packageScope = validatePackageScope(
      entry.packageScope,
      spec,
      reasons,
    );
    if (!packageScope) ok = false;

    const evidenceIdsForCase: string[] = [];
    if (!Array.isArray(entry.evidenceIds) || entry.evidenceIds.length === 0) {
      reasons.push(`REPORT_CASE_EVIDENCE_INCOMPLETE:${caseId}`);
      ok = false;
    } else {
      const seen = new Set<string>();
      for (const id of entry.evidenceIds) {
        if (
          typeof id !== 'string' ||
          !EVIDENCE_ID.test(id) ||
          seen.has(id) ||
          !evidenceIds.has(id)
        ) {
          reasons.push(
            typeof id === 'string' &&
              EVIDENCE_ID.test(id) &&
              !evidenceIds.has(id)
              ? `REPORT_EVIDENCE_MISSING:${id}`
              : `REPORT_CASE_EVIDENCE_INVALID:${caseId}`,
          );
          ok = false;
          continue;
        }
        seen.add(id);
        evidenceIdsForCase.push(id);
      }
    }

    const resolved = entry.resolved;
    let resolvedOk = true;
    if (!isPlainObject(resolved)) {
      reasons.push(`REPORT_CASE_MODEL_UNRESOLVED:${caseId}`);
      resolvedOk = false;
    } else {
      checkExactKeys(
        resolved,
        ['providerKind', 'role', 'selector', 'modelId', 'usedFallback'],
        `cases.${caseId}.resolved`,
        reasons,
      );
      if (resolved.providerKind !== 'fake' && resolved.providerKind !== 'omp') {
        reasons.push(`REPORT_CASE_INVALID:${caseId}:providerKind`);
        resolvedOk = false;
      }
      if (
        resolved.role !== 'extractor' &&
        resolved.role !== 'analyst' &&
        resolved.role !== 'reviewer'
      ) {
        reasons.push(`REPORT_CASE_INVALID:${caseId}:role`);
        resolvedOk = false;
      }
      if (
        typeof resolved.role === 'string' &&
        typeof resolved.selector === 'string'
      ) {
        const key = JSON.stringify([caseId, resolved.role, resolved.selector]);
        if (seen.has(key)) {
          reasons.push(`REPORT_CASE_DUPLICATE:${caseId}`);
          resolvedOk = false;
        }
        seen.add(key);
      }
      if (
        typeof resolved.selector !== 'string' ||
        resolved.selector.length > 256 ||
        !SELECTOR.test(resolved.selector)
      ) {
        reasons.push(`REPORT_CASE_INVALID:${caseId}:selector`);
        resolvedOk = false;
      }
      if (!nonEmptyString(resolved.modelId, 256)) {
        reasons.push(`REPORT_CASE_MODEL_UNRESOLVED:${caseId}`);
        resolvedOk = false;
      }
      if (typeof resolved.usedFallback !== 'boolean') {
        reasons.push(`REPORT_CASE_INVALID:${caseId}:usedFallback`);
        resolvedOk = false;
      }
    }
    if (!resolvedOk) ok = false;

    const metrics = validateMetrics(
      entry.metrics,
      `cases.${caseId}.metrics`,
      reasons,
    );
    if (!metrics) ok = false;

    if (entry.status !== 'passed' && entry.status !== 'failed') {
      reasons.push(`REPORT_CASE_INVALID:${caseId}:status`);
      ok = false;
    } else if (entry.status === 'failed') {
      reasons.push(`REPORT_CASE_FAILED:${caseId}`);
      ok = false;
    }
    const failureReasons: string[] = [];
    if (!Array.isArray(entry.failureReasons)) {
      reasons.push(`REPORT_CASE_INVALID:${caseId}:failureReasons`);
      ok = false;
    } else {
      for (const reason of entry.failureReasons) {
        if (!nonEmptyString(reason, 500)) {
          reasons.push(`REPORT_CASE_INVALID:${caseId}:failureReasons`);
          ok = false;
          continue;
        }
        failureReasons.push(reason);
      }
      if (failureReasons.length > 0) {
        reasons.push(`REPORT_CASE_FAILED_REASONS:${caseId}`);
        ok = false;
      }
    }

    if (!ok) continue;
    results.push({
      caseId,
      packageScope: packageScope as Array<{
        packageName: string;
        versions: string[];
      }>,
      evidenceIds: evidenceIdsForCase,
      resolved: resolved as unknown as BenchmarkCaseResult['resolved'],
      metrics: metrics as BenchmarkCaseMetrics,
      status: 'passed',
      failureReasons,
    });
  }
  for (const spec of BENCHMARK_CASES) {
    if (!results.some((entry) => entry.caseId === spec.id))
      reasons.push(`REPORT_CASE_MISSING:${spec.id}`);
  }
  return results;
}

function evaluateMetrics(report: BenchmarkReport): string[] {
  const reasons: string[] = [];
  const baselineById = new Map<BenchmarkCaseId, BenchmarkBaselineCase>(
    report.baseline.cases.map(
      (entry): [BenchmarkCaseId, BenchmarkBaselineCase] => [
        entry.caseId,
        entry,
      ],
    ),
  );
  let totalTokens = 0;
  let totalTimeMs = 0;
  let totalFailures = 0;
  let totalAttempts = 0;
  for (const entry of report.cases) {
    const threshold = report.thresholds.cases[entry.caseId];
    const baseline = baselineById.get(entry.caseId);
    totalTokens += entry.metrics.totalTokens;
    totalTimeMs += entry.metrics.timeMs;
    totalFailures += entry.metrics.failures;
    totalAttempts += entry.metrics.attempts;
    if (entry.metrics.accuracy < threshold.minAccuracy) {
      reasons.push(`REPORT_THRESHOLD_EXCEEDED:${entry.caseId}:accuracy`);
    }
    if (
      baseline !== undefined &&
      entry.metrics.accuracy <
        baseline.accuracy + threshold.minAccuracyDeltaVsBaseline
    ) {
      reasons.push(
        `REPORT_THRESHOLD_EXCEEDED:${entry.caseId}:baseline-accuracy`,
      );
    }
    if (entry.metrics.totalTokens > threshold.maxTotalTokens) {
      reasons.push(`REPORT_THRESHOLD_EXCEEDED:${entry.caseId}:totalTokens`);
    }
    if (entry.metrics.timeMs > threshold.maxTimeMs) {
      reasons.push(`REPORT_THRESHOLD_EXCEEDED:${entry.caseId}:timeMs`);
    }
    if (entry.metrics.failures > threshold.maxFailures) {
      reasons.push(`REPORT_THRESHOLD_EXCEEDED:${entry.caseId}:failures`);
    }
  }
  if (totalTokens > report.thresholds.maxTotalTokens) {
    reasons.push('REPORT_THRESHOLD_EXCEEDED:total-tokens');
  }
  if (totalTimeMs > report.thresholds.maxTimeMs) {
    reasons.push('REPORT_THRESHOLD_EXCEEDED:total-time');
  }
  if (
    totalAttempts === 0 ||
    totalFailures / totalAttempts > report.thresholds.maxFailureRate
  ) {
    reasons.push('REPORT_THRESHOLD_EXCEEDED:failure-rate');
  }
  return reasons;
}

function crossValidate(report: BenchmarkReport, reasons: string[]): void {
  const evidenceById = new Map<string, BenchmarkEvidenceRef>(
    report.evidence.map((entry): [string, BenchmarkEvidenceRef] => [
      entry.id,
      entry,
    ]),
  );
  const approvedSelectors = new Set(report.approval.approvedSelectors);
  for (const entry of report.cases) {
    if (entry.resolved.providerKind !== report.provenance.providerKind) {
      reasons.push(`REPORT_CASE_PROVIDER_MISMATCH:${entry.caseId}`);
    }
    if (!approvedSelectors.has(entry.resolved.selector)) {
      reasons.push(
        `REPORT_CASE_SELECTOR_NOT_APPROVED:${entry.caseId}:${entry.resolved.selector}`,
      );
    }
  }
  for (const spec of BENCHMARK_CASES) {
    const results = report.cases.filter((entry) => entry.caseId === spec.id);
    for (const requirement of spec.requiredEvidence) {
      const evidence = evidenceById.get(requirement.id);
      if (!evidence) {
        reasons.push(`REPORT_EVIDENCE_MISSING:${requirement.id}`);
      } else if (
        evidence.kind !== requirement.kind ||
        evidence.path !== requirement.path
      ) {
        reasons.push(`REPORT_EVIDENCE_MISMATCH:${requirement.id}`);
      }
      if (
        results.some((result) => !result.evidenceIds.includes(requirement.id))
      ) {
        reasons.push(
          `REPORT_CASE_EVIDENCE_INCOMPLETE:${spec.id}:${requirement.id}`,
        );
      }
    }
  }
  reasons.push(...evaluateMetrics(report));
}

function compareToBaseline(
  report: BenchmarkReport,
): BenchmarkBaselineComparison[] {
  const baselineById = new Map<BenchmarkCaseId, BenchmarkBaselineCase>(
    report.baseline.cases.map(
      (entry): [BenchmarkCaseId, BenchmarkBaselineCase] => [
        entry.caseId,
        entry,
      ],
    ),
  );
  return [...report.cases]
    .sort((left, right) => left.caseId.localeCompare(right.caseId))
    .flatMap((entry) => {
      const baseline = baselineById.get(entry.caseId);
      if (!baseline) return [];
      return [
        {
          caseId: entry.caseId,
          accuracyDelta: entry.metrics.accuracy - baseline.accuracy,
          tokenDelta: entry.metrics.totalTokens - baseline.totalTokens,
          timeMsDelta: entry.metrics.timeMs - baseline.timeMs,
          failureRateDelta:
            entry.metrics.failures / entry.metrics.attempts -
            baseline.failures / baseline.attempts,
        },
      ];
    });
}

/**
 * Validate and evaluate one benchmark report. Pure and deterministic: the same
 * bytes always produce the same sorted reason list and comparison rows.
 */
export function evaluateBenchmarkReport(
  input: Uint8Array | string,
): BenchmarkEvaluation {
  const reasons: string[] = [];
  if (input.length > MAX_REPORT_INPUT_LENGTH) {
    return {
      ok: false,
      reasons: ['REPORT_INPUT_TOO_LARGE'],
      report: null,
      comparisons: [],
    };
  }
  let text: string;
  try {
    text =
      typeof input === 'string'
        ? input
        : new TextDecoder('utf-8', { fatal: true }).decode(input);
  } catch {
    return {
      ok: false,
      reasons: ['REPORT_UNPARSEABLE:utf8'],
      report: null,
      comparisons: [],
    };
  }
  let raw: unknown;
  try {
    raw = JSON.parse(text) as unknown;
  } catch {
    return {
      ok: false,
      reasons: ['REPORT_UNPARSEABLE:json'],
      report: null,
      comparisons: [],
    };
  }
  if (!isPlainObject(raw)) {
    return {
      ok: false,
      reasons: ['REPORT_UNPARSEABLE:not-an-object'],
      report: null,
      comparisons: [],
    };
  }
  checkExactKeys(raw, TOP_LEVEL_KEYS, 'report', reasons);
  if (raw.schemaVersion !== 1) {
    reasons.push('REPORT_SCHEMA_INVALID:schemaVersion');
  }
  if (raw.kind !== BENCHMARK_REPORT_KIND) {
    reasons.push('REPORT_SCHEMA_INVALID:kind');
  }
  if (raw.verdict !== 'passed') {
    reasons.push(
      raw.verdict === 'failed'
        ? 'REPORT_VERDICT_FAILED'
        : 'REPORT_SCHEMA_INVALID:verdict',
    );
  }

  const provenance = validateProvenance(raw.provenance, reasons);
  const approval = validateApproval(raw.approval, reasons);
  const thresholds = validateThresholds(raw.thresholds, reasons);
  const baseline = validateBaseline(raw.baseline, reasons);
  const evidence = validateEvidence(raw.evidence, reasons);
  if (!provenance || !approval || !thresholds || !baseline || !evidence) {
    return {
      ok: false,
      reasons: finish(reasons),
      report: null,
      comparisons: [],
    };
  }
  const cases = validateCases(
    raw.cases,
    new Set(evidence.map((entry) => entry.id)),
    reasons,
  );
  if (!cases) {
    return {
      ok: false,
      reasons: finish(reasons),
      report: null,
      comparisons: [],
    };
  }

  const report: BenchmarkReport = {
    schemaVersion: 1,
    kind: BENCHMARK_REPORT_KIND,
    provenance,
    approval,
    thresholds,
    baseline,
    cases,
    evidence,
    verdict: 'passed',
  };
  crossValidate(report, reasons);
  const comparisons = compareToBaseline(report);
  const finished = finish(reasons);
  return {
    ok: finished.length === 0,
    reasons: finished,
    report: finished.length === 0 ? report : null,
    comparisons,
  };
}

/**
 * Gate check: verify the configured digest, re-evaluate the report, and bind
 * its approval/provenance/policies/selectors to the run configuration. Any
 * failure is fatal for unattended bulk work; the caller throws
 * BENCHMARK_GATE_REQUIRED.
 *
 * The policy digests are the ones carried by the exact discovery request the
 * run will execute, so a report produced under different prompt or schema
 * policies cannot unlock current work. These are self-reported hashes: a match
 * proves the report claims the same policy inputs, not that any human approved
 * it or that any measurement was real.
 */
export function evaluateBenchmarkGate(
  input: BenchmarkGateInput,
): BenchmarkGateVerdict {
  const reasons: string[] = [];
  const digest = input.approval.benchmarkDigest;
  if (typeof digest !== 'string' || !SHA256.test(digest)) {
    reasons.push('REPORT_DIGEST_INVALID');
  } else if (sha256Hex(input.reportBytes) !== digest) {
    reasons.push('REPORT_DIGEST_MISMATCH');
  }
  if (
    !isPlainObject(input.roleSelectors) ||
    (['extractor', 'analyst', 'reviewer'] as const).some(
      (role) =>
        !Array.isArray(input.roleSelectors[role]) ||
        input.roleSelectors[role].length === 0,
    )
  ) {
    reasons.push('REPORT_CONFIG_SELECTORS_MISSING');
  }
  const expectedPromptPolicy = input.promptPolicyDigest;
  const expectedSchemaPolicy = input.schemaPolicyDigest;
  const promptPolicyValid = SHA256.test(expectedPromptPolicy);
  const schemaPolicyValid = SHA256.test(expectedSchemaPolicy);
  if (!promptPolicyValid) {
    reasons.push('REPORT_CONFIG_POLICY_DIGEST_INVALID:promptPolicyDigest');
  }
  if (!schemaPolicyValid) {
    reasons.push('REPORT_CONFIG_POLICY_DIGEST_INVALID:schemaPolicyDigest');
  }
  const evaluation = evaluateBenchmarkReport(input.reportBytes);
  reasons.push(...evaluation.reasons);
  const report = evaluation.report;
  if (report) {
    // A v1 report contains only claimed metrics, not the private source
    // records required to independently reproduce them.
    reasons.push('REPORT_V1_ATTESTATION_UNSUPPORTED');
    if (report.provenance.providerKind !== input.providerKind) {
      reasons.push('REPORT_PROVIDER_MISMATCH');
    }
    if (
      promptPolicyValid &&
      report.provenance.promptPolicyDigest !== expectedPromptPolicy
    ) {
      reasons.push('REPORT_POLICY_DIGEST_MISMATCH:promptPolicyDigest');
    }
    if (
      schemaPolicyValid &&
      report.provenance.schemaPolicyDigest !== expectedSchemaPolicy
    ) {
      reasons.push('REPORT_POLICY_DIGEST_MISMATCH:schemaPolicyDigest');
    }
    if (report.approval.approvedBy !== input.approval.approvedBy) {
      reasons.push('REPORT_OPERATOR_APPROVAL_MISMATCH:approvedBy');
    }
    if (report.approval.approvedAtIso !== input.approval.approvedAtIso) {
      reasons.push('REPORT_OPERATOR_APPROVAL_MISMATCH:approvedAtIso');
    }
    const approvedSelectors = new Set(report.approval.approvedSelectors);
    // Reviewer decisions are a different protocol from worker proposals. Until
    // the report binds independently adjudicated reviewer decisions, no report
    // can authorize a configured reviewer.
    reasons.push('REPORT_REVIEWER_ATTESTATION_UNSUPPORTED');
    for (const role of ['extractor', 'analyst', 'reviewer'] as const) {
      const selectors =
        isPlainObject(input.roleSelectors) &&
        Array.isArray(input.roleSelectors[role])
          ? input.roleSelectors[role]
          : [];
      for (const selector of selectors) {
        if (typeof selector !== 'string' || !SELECTOR.test(selector)) {
          reasons.push(`REPORT_CONFIG_SELECTOR_INVALID:${role}`);
          continue;
        }
        if (!approvedSelectors.has(selector)) {
          reasons.push(`REPORT_SELECTOR_NOT_APPROVED:${selector}`);
        }
        if (
          !report.cases.some(
            (entry) =>
              entry.resolved.role === role &&
              entry.resolved.selector === selector,
          )
        ) {
          reasons.push(`REPORT_SELECTOR_NOT_MEASURED:${role}:${selector}`);
        }
        for (const caseId of BENCHMARK_CASE_IDS) {
          if (
            !report.cases.some(
              (entry) =>
                entry.caseId === caseId &&
                entry.resolved.role === role &&
                entry.resolved.selector === selector,
            )
          ) {
            reasons.push(
              `REPORT_SELECTOR_CASE_NOT_MEASURED:${caseId}:${role}:${selector}`,
            );
          }
        }
      }
    }
    for (const entry of report.cases) {
      if (entry.resolved.providerKind !== input.providerKind) {
        reasons.push(`REPORT_CASE_PROVIDER_MISMATCH:${entry.caseId}`);
      }
      if (!approvedSelectors.has(entry.resolved.selector)) {
        reasons.push(
          `REPORT_CASE_SELECTOR_NOT_APPROVED:${entry.caseId}:${entry.resolved.selector}`,
        );
      }
    }
  }
  const finished = finish(reasons);
  return { ok: finished.length === 0, reasons: finished };
}

// ---------------------------------------------------------------------------
// Waivers and measured coverage for replayed private attestations
// ---------------------------------------------------------------------------

export type BenchmarkGateRole = 'extractor' | 'analyst' | 'reviewer';

/** One explicitly waived, temporarily unbenchmarkable selector. */
export interface BenchmarkWaivedSelector {
  selector: string;
  reason: string;
}

export interface BenchmarkWaiverInput {
  /**
   * All configured selectors grouped by role, primary first. Only the primary
   * of each chain gates; fallbacks are measured when present but never block
   * unattended work, so a role needs measured coverage for its primary only.
   */
  roleSelectors: Record<BenchmarkGateRole, readonly string[]>;
  /** Operator waivers from `config.benchmarkGate.waivedSelectors`. */
  waivedSelectors?: readonly BenchmarkWaivedSelector[];
  /** Role/selector pairs measured by the replayed report's case results. */
  measured: ReadonlyArray<{ role: BenchmarkGateRole; selector: string }>;
}

const GATE_ROLES: readonly BenchmarkGateRole[] = [
  'extractor',
  'analyst',
  'reviewer',
];

const WAIVER_REASON_MAX_LENGTH = 200;

/**
 * Post-verification policy for a replayed private v2 attestation. A waiver is
 * legitimate only when it names a configured fallback selector of exactly one
 * role chain and carries a non-blank reason. Coverage requires each chain's
 * primary selector to be measured in the replayed report's case results: the
 * primary gates unattended work, and a waiver cannot excuse it. Fallback
 * selectors are measured only when a report happens to include them; a waiver
 * cannot name a selector no chain configures or one shared by two chains.
 *
 * This runs only after `verifyPrivateBenchmarkAttestation` accepted the bytes,
 * so the measured pairs come from a report whose canonical replay equality was
 * already checked.
 */
export function evaluateBenchmarkWaivers(
  input: BenchmarkWaiverInput,
): BenchmarkGateVerdict {
  const reasons: string[] = [];
  const rolesBySelector = new Map<string, Set<BenchmarkGateRole>>();
  for (const role of GATE_ROLES) {
    const chain = input.roleSelectors?.[role] ?? [];
    for (const selector of chain) {
      const roles =
        rolesBySelector.get(selector) ?? new Set<BenchmarkGateRole>();
      roles.add(role);
      rolesBySelector.set(selector, roles);
    }
  }

  const waived = new Set<string>();
  for (const entry of input.waivedSelectors ?? []) {
    if (!isPlainObject(entry)) {
      reasons.push('WAIVER_ENTRY_INVALID');
      continue;
    }
    const selector: unknown = entry.selector;
    if (typeof selector !== 'string' || !SELECTOR.test(selector)) {
      reasons.push('WAIVER_SELECTOR_INVALID');
      continue;
    }
    if (waived.has(selector)) {
      reasons.push(`WAIVER_SELECTOR_DUPLICATE:${selector}`);
      continue;
    }
    waived.add(selector);
    const reason: unknown = entry.reason;
    if (
      typeof reason !== 'string' ||
      reason.trim().length === 0 ||
      reason.length > WAIVER_REASON_MAX_LENGTH
    ) {
      reasons.push(`WAIVER_REASON_INVALID:${selector}`);
    }
    const roles = rolesBySelector.get(selector);
    if (roles === undefined) {
      reasons.push(`WAIVED_SELECTOR_NOT_CONFIGURED:${selector}`);
    } else if (roles.size > 1) {
      reasons.push(`WAIVED_SELECTOR_AMBIGUOUS:${selector}`);
    }
    for (const role of GATE_ROLES) {
      if (input.roleSelectors?.[role]?.[0] === selector) {
        reasons.push(`WAIVED_SELECTOR_IS_GATING:${selector}`);
      }
    }
  }

  const measured = new Set(
    input.measured.map((entry) => `${entry.role}\u0000${entry.selector}`),
  );
  // Only each chain's primary selector gates unattended work. Fallbacks are
  // measured when the report includes them and waivable when they are not.
  for (const role of GATE_ROLES) {
    const gating = input.roleSelectors?.[role]?.[0];
    if (gating === undefined) continue;
    if (!measured.has(`${role}\u0000${gating}`)) {
      reasons.push(`REPORT_SELECTOR_NOT_MEASURED:${role}:${gating}`);
    }
  }

  const finished = finish(reasons);
  return { ok: finished.length === 0, reasons: finished };
}

export interface BenchmarkMeasuredSelector {
  role: BenchmarkGateRole;
  selector: string;
}

/**
 * Read the role/selector pairs measured by a replayed report's case results.
 * Returns null when the value is not a report whose `cases` each carry a
 * well-formed `resolved.role`/`resolved.selector`; callers fail closed.
 * Attestation verification already proved canonical replay equality, so this
 * defensive shape read cannot widen what the verifier accepted.
 */
export function replayedBenchmarkSelectors(
  report: unknown,
): BenchmarkMeasuredSelector[] | null {
  if (!isPlainObject(report) || !Array.isArray(report.cases)) return null;
  const measured: BenchmarkMeasuredSelector[] = [];
  for (const entry of report.cases) {
    if (!isPlainObject(entry) || !isPlainObject(entry.resolved)) return null;
    const { role, selector } = entry.resolved;
    if (role !== 'extractor' && role !== 'analyst' && role !== 'reviewer') {
      return null;
    }
    if (
      typeof selector !== 'string' ||
      selector.length === 0 ||
      selector.length > 512 ||
      !SELECTOR.test(selector)
    ) {
      return null;
    }
    measured.push({ role, selector });
  }
  return measured;
}
