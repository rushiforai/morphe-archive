// `benchmark`: the operator-attended benchmark command (plan 08 collect half).
//
// Modes:
//   --mode smoke   Runs the three fixed benchmark cases once with the first
//                  configured matrix member (the primary extractor selector).
//                  Cheap provider-path liveness check.
//   --mode collect Runs the full matrix: every configured (role, selector)
//                  across the primary plus fallbacks of extractor, analyst and
//                  reviewer, recounted from the config at runtime. Each member
//                  is a cloned config with that role pinned to exactly that
//                  selector (fallbacks empty) and gets its own provider; each
//                  provider serves its member's three cases sequentially.
//   --mode finalize Replays private collection artifacts offline. Requires
//                  --collection (a collect run's artifact directory) and
//                  --adjudications; zero provider calls, no probe, no
//                  authorization flag. Reports are written private (0600).
//
// Safety invariants:
//   - --mode finalize is offline: it replays private v2 collection artifacts
//     through inert providers, never runs the sandbox probe, never calls a
//     provider factory, and does not require --authorize-real-execution.
//   - Without --authorize-real-execution only --mode smoke with the fake
//     provider is allowed. Real execution additionally requires
//     provider.kind === 'omp' and config.benchmarkGate (the operator approval
//     record); without the gate record there is no approval identity to carry
//     into the runner inputs and the command fails closed.
//   - Before collect/smoke provider work the sandbox probe runs the ACTUAL
//     worker profile text (the exact buildWorkerSandboxProfile output the
//     ordinary adapter applies per job); any status other than `restricted`
//     aborts with BENCHMARK_PROBE_FAILED. Attended-smoke instead uses the
//     broker provider's own probe: it applies the default-deny broker profile
//     to the live Unix socket and requires TCP denial before the worker runs.
//   - Budget: before scheduling each member the accumulated known cost plus a
//     conservative worst-case single-call estimate must stay within the
//     operator-approved ceiling ($30, README/milestone-04), otherwise the run
//     aborts with BENCHMARK_BUDGET_STOP. Providers are always disposed.
//   - Collection artifacts contain unredacted model output: mode-0600 files
//     with digest-bound filenames, labeled private-unredacted-model-output
//     (label also carried inside the artifact JSON). The stdout summary never
//     contains raw model output.

import {
  chmodSync,
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  realpathSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { homedir, tmpdir } from 'node:os';
import { dirname, join, relative, resolve, isAbsolute } from 'node:path';
import {
  BENCHMARK_CASES,
  BENCHMARK_CASE_IDS,
  BENCHMARK_HARNESS_ID,
  BENCHMARK_HARNESS_VERSION,
} from '../benchmark';
import type {
  BenchmarkBaselineComparison,
  BenchmarkCaseId,
  BenchmarkCaseSpec,
  BenchmarkEvidenceRef,
  BenchmarkReport,
} from '../benchmark';
import {
  collectBenchmark,
  finalizeBenchmark,
  runAttendedBenchmarkCase,
} from '../benchmark-runner';
import type {
  BenchmarkAdjudication,
  BenchmarkCaseRunInput,
  BenchmarkCollection,
  BenchmarkGroundTruth,
  BenchmarkGroundTruthCase,
  BenchmarkRunInput,
  PrivateBenchmarkAttestation,
} from '../benchmark-runner';
import { parseReviewDecision } from '../controller';
import { buildEvidencePacket, sliceLines } from '../evidence';
import type { SliceRequest } from '../evidence';
import { readBlobAt } from '../git';
import { validateWorkerOutput } from '../outputs';
import { assertSafeRootPath, isPlainObject, sha256Hex } from '../paths';
import { canonicalJson } from '../publisher';
import { SANDBOX_PROBE_LIMITATION } from '../sandbox-probe';
import type { SandboxProbeReport, WorkerProfilePaths } from '../sandbox-probe';
import { loadLinuxHandoffOperatorConfig } from '../provider/linux-handoff-config';
import { buildWorkerSandboxProfile } from '../provider/sandbox-profile';
import type {
  EvidenceIndexEntry,
  EvidencePacket,
  ModelRole,
  PlannedTask,
  ReviewConfig,
  ReviewProvider,
  TaskInput,
  UsageRecord,
  WorkerOutput,
} from '../types';
import { EXIT_INCOMPLETE, EXIT_OK } from '../types';
import {
  asUsage,
  createInertProvider,
  DEFAULT_PROMPT_POLICY_DIGEST,
  DEFAULT_SCHEMA_POLICY_DIGEST,
  parseOptions,
  requiredValue,
  UsageError,
} from './shared';
import type { CommandDeps, CommandOutcome, ParsedOptions } from './shared';

/** Operator-approved benchmark ceiling (README and the milestone-04 record). */
export const BUDGET_CAP_USD = 30;

/**
 * Benchmark packets need more room than the default bounded packet: the Fizz
 * manifest is ~869 KiB and its target records sit thousands of lines in. These
 * caps are still bounded; content-aware slices keep the manifest focused on the
 * records the case actually asks about.
 */
const BENCHMARK_PACKET_CAPS = {
  maxBytesPerSnapshot: 131_072,
  maxTotalBytes: 524_288,
  maxSnapshotsPerPacket: 16,
} as const;

const FIZZ_MANIFEST_PATH = 'insights/historical/backfill-manifest.json';
const FIZZ_TARGET_MARKER = '"id": "bf-com-ashtoncofer-buzz-';

/** 1-based line number containing a character offset, via line starts. */
function lineAtOffset(lineOffsets: readonly number[], offset: number): number {
  let low = 0;
  let high = lineOffsets.length - 1;
  while (low < high) {
    const middle = Math.ceil((low + high) / 2);
    if (lineOffsets[middle]! <= offset) low = middle;
    else high = middle - 1;
  }
  return low + 1;
}

/**
 * Lines at the top of a sliced document that carry document-level provenance
 * (`repository.headRevision`, `headTree`, manifest version). Ground-truth
 * findings cite those lines, so slicing only target records would make the
 * provenance conjunct unobservable and therefore unscoreable. The header is
 * always part of the packet.
 */
const SLICE_HEADER_LINES = 40;

/**
 * Deterministic slice ranges over one manifest blob: the document header plus,
 * for each `"id": "bf-com-ashtoncofer-buzz-<version>"` occurrence whose version
 * is a target version of this case, the nearest preceding line whose trimmed
 * text starts an object through that object's brace-balanced matching `}`
 * (ignoring braces inside JSON strings). Identical ranges are deduplicated and
 * adjacent/overlapping ranges are merged; no line numbers are hardcoded.
 * Exported so slice coverage can be tested without a Git repository.
 */
export function manifestSliceRanges(
  text: string,
  targetVersions: ReadonlySet<string>,
): Array<{ start: number; end: number }> {
  const lines = text.split('\n');
  const lineOffsets: number[] = [0];
  for (let index = 0; index < text.length; index += 1) {
    if (text.charCodeAt(index) === 0x0a) lineOffsets.push(index + 1);
  }
  const lineCount = lineOffsets.length - (text.endsWith('\n') ? 1 : 0);
  const ranges: Array<{ start: number; end: number }> = [];
  if (lineCount > 0 && text.trim().length > 0) {
    ranges.push({ start: 1, end: Math.min(SLICE_HEADER_LINES, lineCount) });
  }

  let searchFrom = 0;
  while (true) {
    const occurrenceOffset = text.indexOf(FIZZ_TARGET_MARKER, searchFrom);
    if (occurrenceOffset < 0) break;
    const versionStart = occurrenceOffset + FIZZ_TARGET_MARKER.length;
    const versionEnd = text.indexOf('"', versionStart);
    searchFrom = versionEnd < 0 ? text.length : versionEnd + 1;
    if (versionEnd < 0) break;
    const version = text.slice(versionStart, versionEnd);
    if (targetVersions.size > 0 && !targetVersions.has(version)) continue;
    const occurrenceLine = lineAtOffset(lineOffsets, occurrenceOffset);

    let objectStart = -1;
    for (let line = occurrenceLine; line >= 1; line -= 1) {
      if ((lines[line - 1] ?? '').trimStart().startsWith('{')) {
        objectStart = line;
        break;
      }
    }
    if (objectStart < 0) continue;
    const objectOffset = lineOffsets[objectStart - 1];
    if (objectOffset === undefined) continue;

    let depth = 0;
    let inString = false;
    let escaped = false;
    let objectEndOffset = -1;
    for (let index = objectOffset; index < text.length; index += 1) {
      const char = text[index];
      if (inString) {
        if (escaped) escaped = false;
        else if (char === '\\') escaped = true;
        else if (char === '"') inString = false;
      } else if (char === '"') {
        inString = true;
      } else if (char === '{') {
        depth += 1;
      } else if (char === '}') {
        depth -= 1;
        if (depth === 0) {
          objectEndOffset = index;
          break;
        }
      }
    }
    if (objectEndOffset < 0) continue;
    const objectEnd = lineAtOffset(lineOffsets, objectEndOffset);
    if (objectStart <= objectEnd && objectEnd <= lineCount) {
      ranges.push({ start: objectStart, end: objectEnd });
    }
  }

  const deduped = [
    ...new Map(
      ranges.map((range) => [`${range.start}:${range.end}`, range]),
    ).values(),
  ].sort((left, right) => left.start - right.start || left.end - right.end);
  const merged: Array<{ start: number; end: number }> = [];
  for (const range of deduped) {
    const previous = merged[merged.length - 1];
    if (previous !== undefined && range.start <= previous.end + 1) {
      previous.end = Math.max(previous.end, range.end);
    } else {
      merged.push({ ...range });
    }
  }
  return merged;
}

/**
 * Deterministic Fizz slice plan built from the pinned manifest blob. The header
 * range keeps document-level provenance observable; the merged record ranges
 * stay focused on the two target objects the case asks about.
 */
export function benchmarkSlicePlan(
  spec: BenchmarkCaseSpec,
  refs: readonly BenchmarkEvidenceRef[],
  repositoryRoot: string,
): SliceRequest[] {
  if (spec.id !== 'fizz-multi-target') return [];
  const manifest = refs.find(
    (ref) => ref.path === FIZZ_MANIFEST_PATH && ref.kind === 'git-blob',
  );
  if (manifest === undefined) return [];
  const targetVersions = new Set(spec.packages.flatMap((pkg) => pkg.versions));
  const text = readBlobAt(
    repositoryRoot,
    manifest.commit,
    manifest.path,
  ).toString('utf8');
  return manifestSliceRanges(text, targetVersions).map((range) => ({
    path: manifest.path,
    revision: manifest.commit,
    startLine: range.start,
    endLine: range.end,
  }));
}

/** Fixed role order for deterministic matrix construction. */
const ROLE_ORDER: readonly ModelRole[] = ['extractor', 'analyst', 'reviewer'];

const REVIEWER_FIXTURES_KIND = 'insights-review-benchmark-reviewer-fixtures';

const ISO_TIMESTAMP =
  /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?(?:Z|[+-]\d{2}:\d{2})$/;

const COLLECTION_ARTIFACT =
  /^private-unredacted-collect-(\d+)-([a-z]+)-(.+)-([0-9a-f]{16})\.json$/;

/** Filename-safe selector form shared by collection artifacts and reports. */
function selectorSlug(selector: string): string {
  return selector.replace(/[^a-zA-Z0-9._-]/g, '-');
}

interface MatrixMember {
  index: number;
  role: ModelRole;
  selector: string;
  /** Clone of the run config with this member's role pinned to one selector. */
  config: ReviewConfig;
}

interface CaseBundle {
  readonly spec: BenchmarkCaseSpec;
  readonly refs: BenchmarkEvidenceRef[];
  readonly packet: EvidencePacket;
  /** Task shaped exactly like the runner's internal derivation. */
  readonly task: PlannedTask;
}

export interface ProbeOutcome {
  readonly status: string;
  readonly checks: Array<{ name: string; passed: boolean }>;
  readonly failures: readonly string[];
  readonly limitations: readonly string[];
}

export interface CollectedCaseRow {
  memberIndex: number;
  role: ModelRole;
  selector: string;
  caseId: BenchmarkCaseId;
  status: string;
  validation: string | null;
  usage: UsageRecord;
  costUnknown: boolean;
  outputDigest: string | null;
  error: string | null;
}

export interface CollectedArtifactRecord {
  memberIndex: number;
  role: ModelRole;
  selector: string;
  file: string;
  sha256: string;
  inputDigest: string;
}

/** Operational failure with a stable diagnostic code (exit 1 via cli dispatch). */
function failWith(code: string, detail: string): Error {
  return new Error(`${code}: ${detail}`);
}

/** realpath when the path exists, resolved absolute form otherwise. */
function canonicalPath(path: string): string {
  try {
    return realpathSync(path);
  } catch {
    return resolve(path);
  }
}

/** True when `child` equals or lives inside `parent` (lexical resolution). */
function isWithin(child: string, parent: string): boolean {
  const rel = relative(resolve(parent), resolve(child));
  return rel === '' || (!rel.startsWith('..') && !isAbsolute(rel));
}

/**
 * The conservative worst-case cost of one provider call, used to reserve head
 * room under the approved ceiling: config token caps times the highest
 * catalogue rate among the configured selectors.
 *
 * No verified catalogue rate is available to this workspace today: the pinned
 * SDK model catalog is not reachable through a direct dependency, and the
 * operator pricing record contains unknown, variable and subscription rates
 * that must never be inferred (README "Isolation and install" / milestone-04).
 * Until a verified per-selector rate source exists the rate contributes 0 and
 * the estimate basis is disclosed verbatim in the summary; actual pricing is
 * accounted per case from provider usage (`costUsd`/`costUnknown`), never
 * fabricated.
 */
export function worstCaseCallEstimate(config: ReviewConfig): {
  estimateUsd: number;
  basis: string;
} {
  const highestRateUsdPerToken: number | null = null;
  const basis =
    `config.limits caps (${config.limits.maxInputTokensPerRequest} input + ` +
    `${config.limits.maxOutputTokensPerRequest} output tokens per call) x highest configured ` +
    'catalogue rate: ';
  if (highestRateUsdPerToken === null) {
    return {
      estimateUsd: 0,
      basis:
        basis +
        'unavailable (no verified per-selector catalogue rate exists in this workspace; ' +
        'unknown, variable and subscription rates are never inferred), so the reserved ' +
        'estimate is 0 USD. Actual cost is accounted per case from provider usage; cases ' +
        'with unpriced usage are disclosed via costUnknown.',
    };
  }
  const tokensPerCall =
    config.limits.maxInputTokensPerRequest +
    config.limits.maxOutputTokensPerRequest;
  return {
    estimateUsd: tokensPerCall * highestRateUsdPerToken,
    basis: `${basis}${highestRateUsdPerToken} USD/token`,
  };
}

/**
 * The matrix recounted from the config at runtime: for each role in the fixed
 * role order, the primary selector plus every configured fallback. Each member
 * carries a cloned config whose role is pinned to exactly that selector with
 * no fallback chain, so the member's provider can only resolve that one
 * selector for that role.
 */
export function buildMatrix(config: ReviewConfig): MatrixMember[] {
  const members: MatrixMember[] = [];
  for (const role of ROLE_ORDER) {
    const chain = config.provider.roles[role];
    for (const selector of [chain.selector, ...(chain.fallbacks ?? [])]) {
      members.push({
        index: members.length,
        role,
        selector,
        config: cloneConfigWithPinnedRole(config, role, selector),
      });
    }
  }
  return members;
}

function cloneConfigWithPinnedRole(
  config: ReviewConfig,
  role: ModelRole,
  selector: string,
): ReviewConfig {
  // Config values are plain validated JSON, so a JSON round-trip is a safe
  // deep clone: pinning the member's role chain can never alias the original.
  const clone = JSON.parse(JSON.stringify(config)) as ReviewConfig;
  clone.provider.roles[role] = { selector };
  return clone;
}

// ---------------------------------------------------------------------------
// Ground truth and reviewer fixtures
// ---------------------------------------------------------------------------

function readJsonFile(path: string, label: string): Record<string, unknown> {
  let parsed: unknown;
  try {
    parsed = JSON.parse(readFileSync(path, 'utf8'));
  } catch (error) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `cannot read ${label} ${path}: ${(error as Error).message}`,
    );
  }
  if (!isPlainObject(parsed)) {
    throw failWith('BENCHMARK_INPUT_INVALID', `${label} is not a JSON object`);
  }
  return parsed;
}

function requireString(value: unknown, label: string): string {
  if (typeof value !== 'string' || value.trim().length === 0) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `${label} must be a non-empty string`,
    );
  }
  return value;
}

function parseCaseId(value: unknown, label: string): BenchmarkCaseId {
  const caseId = requireString(value, label);
  if (!(BENCHMARK_CASE_IDS as readonly string[]).includes(caseId)) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `${label} is not a fixed benchmark case: ${caseId}`,
    );
  }
  return caseId as BenchmarkCaseId;
}

interface GroundTruthFiles {
  readonly groundTruth: BenchmarkGroundTruth;
  /** Raw case objects (citations included) used for evidence pinning only. */
  readonly rawCases: Map<BenchmarkCaseId, Record<string, unknown>>;
}

interface BaselineMetadata {
  readonly performedBy: string;
  readonly performedAtIso: string;
}

function requireClosedKeys(
  value: Record<string, unknown>,
  required: readonly string[],
  label: string,
): void {
  for (const key of Object.keys(value)) {
    if (!required.includes(key)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `${label} has unknown key ${key}`,
      );
    }
  }
  for (const key of required) {
    if (!Object.hasOwn(value, key)) {
      throw failWith('BENCHMARK_INPUT_INVALID', `${label} is missing ${key}`);
    }
  }
}

function requireBoundedString(
  value: unknown,
  label: string,
  max: number,
): string {
  if (
    typeof value !== 'string' ||
    value.trim().length === 0 ||
    value.length > max ||
    !value.isWellFormed()
  ) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `${label} must be a non-empty string of at most ${max} characters`,
    );
  }
  return value;
}

function requireIsoTimestamp(value: unknown, label: string): string {
  if (
    typeof value !== 'string' ||
    !ISO_TIMESTAMP.test(value) ||
    !Number.isFinite(Date.parse(value))
  ) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `${label} must be an ISO-8601 timestamp`,
    );
  }
  return value;
}

function requireFiniteNumber(value: unknown, label: string): number {
  if (typeof value !== 'number' || !Number.isFinite(value)) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `${label} must be a finite number`,
    );
  }
  return value;
}

function requireUnitInterval(value: unknown, label: string): number {
  const number = requireFiniteNumber(value, label);
  if (number < 0 || number > 1) {
    throw failWith('BENCHMARK_INPUT_INVALID', `${label} must be within 0..1`);
  }
  return number;
}

function requireNonNegativeNumber(value: unknown, label: string): number {
  const number = requireFiniteNumber(value, label);
  if (number < 0) {
    throw failWith('BENCHMARK_INPUT_INVALID', `${label} must be >= 0`);
  }
  return number;
}

function requireIntegerAtLeast(
  value: unknown,
  label: string,
  minimum: number,
): number {
  if (!Number.isSafeInteger(value) || (value as number) < minimum) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `${label} must be an integer >= ${minimum}`,
    );
  }
  return value as number;
}

/**
 * Load `--baseline <path>`: an explicit, measured manual baseline covering
 * exactly the three fixed benchmark cases. Validation is closed-key and
 * complete-case: an unknown field, a duplicate or missing case, a non-finite
 * or out-of-range metric, or a non-integer count all fail with
 * BENCHMARK_INPUT_INVALID before any provider work. Nothing here can be
 * derived from measured provider output.
 */
export function loadBenchmarkBaseline(
  path: string,
): BenchmarkRunInput['baseline'] {
  const raw = readJsonFile(path, 'manual baseline');
  const topKeys = ['performedBy', 'performedAtIso', 'method', 'cases'] as const;
  requireClosedKeys(raw, topKeys, 'manual baseline');
  const performedBy = requireBoundedString(
    raw['performedBy'],
    'manual baseline performedBy',
    200,
  );
  const performedAtIso = requireIsoTimestamp(
    raw['performedAtIso'],
    'manual baseline performedAtIso',
  );
  const method = requireBoundedString(
    raw['method'],
    'manual baseline method',
    2000,
  );
  const casesRaw = raw['cases'];
  if (!Array.isArray(casesRaw)) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      'manual baseline cases must be an array covering exactly the three fixed benchmark cases',
    );
  }
  const caseKeys = [
    'caseId',
    'accuracy',
    'totalTokens',
    'timeMs',
    'failures',
    'attempts',
  ] as const;
  const byId = new Map<
    BenchmarkCaseId,
    BenchmarkRunInput['baseline']['cases'][number]
  >();
  for (const entry of casesRaw) {
    if (!isPlainObject(entry)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        'manual baseline case must be an object',
      );
    }
    requireClosedKeys(entry, caseKeys, 'manual baseline case');
    const caseId = parseCaseId(entry['caseId'], 'manual baseline caseId');
    if (byId.has(caseId)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `manual baseline repeats caseId ${caseId}`,
      );
    }
    const caseAttempts = requireIntegerAtLeast(
      entry['attempts'],
      `manual baseline ${caseId} attempts`,
      1,
    );
    const caseFailures = requireIntegerAtLeast(
      entry['failures'],
      `manual baseline ${caseId} failures`,
      0,
    );
    if (caseFailures > caseAttempts) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `manual baseline ${caseId} failures (${caseFailures}) must not exceed ` +
          `attempts (${caseAttempts})`,
      );
    }
    byId.set(caseId, {
      caseId,
      accuracy: requireUnitInterval(
        entry['accuracy'],
        `manual baseline ${caseId} accuracy`,
      ),
      totalTokens: requireIntegerAtLeast(
        entry['totalTokens'],
        `manual baseline ${caseId} totalTokens`,
        0,
      ),
      timeMs: requireNonNegativeNumber(
        entry['timeMs'],
        `manual baseline ${caseId} timeMs`,
      ),
      failures: caseFailures,
      attempts: caseAttempts,
    });
  }
  const missing = BENCHMARK_CASE_IDS.filter((caseId) => !byId.has(caseId));
  if (missing.length > 0) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `manual baseline is missing fixed case(s) ${missing.join(', ')}; ` +
        'an incomplete baseline is rejected even when other metrics are present',
    );
  }
  return {
    performedBy,
    performedAtIso,
    method,
    cases: BENCHMARK_CASE_IDS.map((caseId) => byId.get(caseId)!),
  };
}

/**
 * Load benchmark/ground-truth.json: the independently authored manual ground
 * truth. Only runner-consumed fields are carried (findings, per-case reviewer
 * decision); PENDING-HUMAN-CONFIRMATION status fields, exclusions and citation
 * line spans stay in the raw cases used for evidence pinning.
 */
function loadGroundTruth(
  path: string,
  selectedCase?: BenchmarkCaseId,
): GroundTruthFiles {
  const raw = readJsonFile(path, 'benchmark ground truth');
  const casesRaw = raw['cases'];
  if (!Array.isArray(casesRaw)) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      'ground truth cases must be an array',
    );
  }
  const groundTruthCases = new Map<BenchmarkCaseId, BenchmarkGroundTruthCase>();
  const rawCases = new Map<BenchmarkCaseId, Record<string, unknown>>();
  for (const entry of casesRaw) {
    if (
      selectedCase !== undefined &&
      (!isPlainObject(entry) || entry['caseId'] !== selectedCase)
    )
      continue;
    if (!isPlainObject(entry)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        'ground truth case must be an object',
      );
    }
    const caseId = parseCaseId(entry['caseId'], 'ground truth caseId');
    if (groundTruthCases.has(caseId)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `ground truth repeats caseId ${caseId}`,
      );
    }
    const findingsRaw = entry['findings'];
    if (!Array.isArray(findingsRaw) || findingsRaw.length === 0) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `ground truth case ${caseId} has no findings`,
      );
    }
    const decision = entry['reviewerDecision'];
    if (
      decision !== 'accept' &&
      decision !== 'reject' &&
      decision !== 'defer'
    ) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `ground truth case ${caseId} reviewerDecision must be accept|reject|defer`,
      );
    }
    const findings = findingsRaw.map((finding) => {
      if (!isPlainObject(finding)) {
        throw failWith(
          'BENCHMARK_INPUT_INVALID',
          `ground truth finding in ${caseId} must be an object`,
        );
      }
      const requiredEvidenceIds = finding['requiredEvidenceIds'];
      if (
        !Array.isArray(requiredEvidenceIds) ||
        requiredEvidenceIds.length === 0 ||
        !requiredEvidenceIds.every((id) => typeof id === 'string')
      ) {
        throw failWith(
          'BENCHMARK_INPUT_INVALID',
          `ground truth finding ${String(finding['id'])} has invalid requiredEvidenceIds`,
        );
      }
      return {
        id: requireString(
          finding['id'],
          `ground truth finding id in ${caseId}`,
        ),
        statement: requireString(
          finding['statement'],
          `ground truth finding statement in ${caseId}`,
        ),
        requiredEvidenceIds: [...requiredEvidenceIds],
      };
    });
    groundTruthCases.set(caseId, {
      caseId,
      findings,
      reviewerDecision: decision,
    });
    rawCases.set(caseId, entry);
  }
  for (const caseId of selectedCase === undefined
    ? BENCHMARK_CASE_IDS
    : [selectedCase]) {
    if (!groundTruthCases.has(caseId)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `ground truth is missing fixed case ${caseId}`,
      );
    }
  }
  return {
    groundTruth: {
      authoredBy: requireString(raw['authoredBy'], 'ground truth authoredBy'),
      authoredAtIso: requireString(
        raw['authoredAtIso'],
        'ground truth authoredAtIso',
      ),
      method: requireString(raw['method'], 'ground truth method'),
      cases: (selectedCase === undefined
        ? BENCHMARK_CASE_IDS
        : [selectedCase]
      ).map((caseId) => groundTruthCases.get(caseId)!),
    },
    rawCases,
  };
}

/**
 * Load benchmark/reviewer-fixtures.json. Proposals are authored to pass
 * validateWorkerOutput against the real packets and to cite every required
 * evidence ID of their case; anything else fails closed later in the runner
 * preflight (BENCHMARK_INPUT_REVIEWER_PROPOSAL_INVALID), never by falling back
 * to generated proposals.
 */
function loadReviewerFixtures(
  path: string,
  selectedCase?: BenchmarkCaseId,
): Map<BenchmarkCaseId, WorkerOutput> {
  const raw = readJsonFile(path, 'reviewer fixtures');
  if (raw['kind'] !== REVIEWER_FIXTURES_KIND) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `reviewer fixtures kind must be ${REVIEWER_FIXTURES_KIND}`,
    );
  }
  const casesRaw = raw['cases'];
  if (!Array.isArray(casesRaw)) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      'reviewer fixture cases must be an array',
    );
  }
  const fixtures = new Map<BenchmarkCaseId, WorkerOutput>();
  for (const entry of casesRaw) {
    if (
      selectedCase !== undefined &&
      (!isPlainObject(entry) || entry['caseId'] !== selectedCase)
    )
      continue;
    if (!isPlainObject(entry)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        'reviewer fixture case must be an object',
      );
    }
    const caseId = parseCaseId(entry['caseId'], 'reviewer fixture caseId');
    if (fixtures.has(caseId)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `reviewer fixtures repeat caseId ${caseId}`,
      );
    }
    const proposal = entry['reviewerProposal'];
    if (!isPlainObject(proposal)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `reviewer fixture case ${caseId} has no reviewerProposal object`,
      );
    }
    fixtures.set(caseId, proposal as unknown as WorkerOutput);
  }
  for (const caseId of selectedCase === undefined
    ? BENCHMARK_CASE_IDS
    : [selectedCase]) {
    if (!fixtures.has(caseId)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `reviewer fixtures are missing fixed case ${caseId}`,
      );
    }
  }
  return fixtures;
}

// ---------------------------------------------------------------------------
// Evidence pins and packets
// ---------------------------------------------------------------------------

/**
 * Derive the pinned evidence for one case: every required evidence ID from the
 * fixed BENCHMARK_CASES spec is pinned to the full commit recorded for that
 * path in the ground-truth citations (independently verified pins), and the
 * digest is recomputed from the exact Git bytes at that commit — never trusted
 * from a side file. Citations for one path must agree on one commit.
 */
function pinCaseEvidence(
  spec: BenchmarkCaseSpec,
  rawCase: Record<string, unknown>,
  repositoryRoot: string,
): { refs: BenchmarkEvidenceRef[]; inputs: TaskInput[] } {
  const citations: Array<{ commit: unknown; path: unknown }> = [];
  const findings = rawCase['findings'];
  if (Array.isArray(findings)) {
    for (const finding of findings) {
      if (!isPlainObject(finding)) continue;
      const findingCitations = finding['citations'];
      if (!Array.isArray(findingCitations)) continue;
      for (const citation of findingCitations) {
        if (isPlainObject(citation)) {
          citations.push({
            commit: citation['commit'],
            path: citation['path'],
          });
        }
      }
    }
  }
  const refs: BenchmarkEvidenceRef[] = [];
  const inputs: TaskInput[] = [];
  for (const requirement of spec.requiredEvidence) {
    const commits = new Set<string>();
    for (const citation of citations) {
      if (citation.path === requirement.path) {
        commits.add(
          requireString(citation.commit, 'ground truth citation commit'),
        );
      }
    }
    if (commits.size === 0) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `ground truth cites no commit for ${spec.id} evidence ${requirement.path}`,
      );
    }
    if (commits.size > 1) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `ground truth citations disagree on the commit for ${requirement.path}: ` +
          [...commits].join(', '),
      );
    }
    const commit = [...commits][0]!;
    let digest: string;
    try {
      digest = sha256Hex(readBlobAt(repositoryRoot, commit, requirement.path));
    } catch (error) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `cannot pin ${spec.id} evidence ${requirement.path} at ${commit}: ` +
          `${(error as Error).message}`,
      );
    }
    refs.push({
      id: requirement.id,
      kind: requirement.kind,
      commit,
      path: requirement.path,
      lineRange: null,
      sha256: digest,
    });
    inputs.push({
      kind:
        requirement.kind === 'docs-path' ? 'docs-snapshot' : 'source-snapshot',
      path: requirement.path,
      revision: commit,
      sha256: digest,
    });
  }
  return { refs, inputs };
}

/**
 * The synthetic planned task behind one benchmark case. Mirrors the runner's
 * internal task derivation exactly (same key digest recipe over the case id,
 * same evidence digests, registry digest from the built packet) so summary
 * validation scores the same identity the runner scores at finalization.
 */
function benchmarkTaskFor(
  spec: BenchmarkCaseSpec,
  refs: readonly BenchmarkEvidenceRef[],
  registrySubsetDigest: string,
): PlannedTask {
  const firstPackage = spec.packages[0];
  if (!firstPackage) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `benchmark case has no packages: ${spec.id}`,
    );
  }
  const keyDigest = sha256Hex(`benchmark:${spec.id}`);
  return {
    identity: {
      packageName: firstPackage.packageName,
      version: firstPackage.versions[0] ?? '0',
      variant: null,
      reviewType: 'observation',
      classification:
        spec.id === 'sidelineswap-transition'
          ? 'version-transition'
          : 'baseline',
      targetId: `bf-benchmark-${spec.id}`,
      predecessorTargetId: null,
      evidenceDigests: [...new Set(refs.map((ref) => ref.sha256))].sort(),
      methodologyVersion: '1',
      registrySubsetDigest,
      promptPolicyDigest: DEFAULT_PROMPT_POLICY_DIGEST,
      schemaPolicyDigest: DEFAULT_SCHEMA_POLICY_DIGEST,
    },
    taskKey: {
      key: `tk-${keyDigest.slice(0, 32)}`,
      slug: `benchmark-${spec.id}-${keyDigest.slice(0, 8)}`,
    },
    dependencyKeys: [],
    unresolvedReasons: [],
    inputs: refs.map((ref) => ({
      kind: ref.kind === 'docs-path' ? 'docs-snapshot' : 'source-snapshot',
      path: ref.path,
      revision: ref.commit,
      sha256: ref.sha256,
    })),
  };
}

/**
 * Build each case's evidence packet with buildEvidencePacket over the pinned
 * inputs (dataset = config paths), then verify the packet index against the
 * independent refs. The builder also indexes metadata and registry subsets
 * that are not part of the fixed case evidence; those index entries are
 * dropped (subset content retained) and the omission disclosed in the packet
 * limitations, because the runner requires the index to cover exactly the
 * pinned case refs.
 */
async function buildCaseBundles(
  config: ReviewConfig,
  rawCases: ReadonlyMap<BenchmarkCaseId, Record<string, unknown>>,
  selectedCase?: BenchmarkCaseId,
): Promise<{
  bundles: Map<BenchmarkCaseId, CaseBundle>;
  datasetCommit: string;
  datasetCommitBasis: string;
}> {
  // The Git repository root is the parent of the dataset directory, matching
  // the repository layout (<repo>/insights); docs/ paths are repo-root paths.
  const repositoryRoot = resolve(dirname(config.datasetPath));
  const bundles = new Map<BenchmarkCaseId, CaseBundle>();
  const docCommits = new Set<string>();
  for (const spec of selectedCase === undefined
    ? BENCHMARK_CASES
    : BENCHMARK_CASES.filter((entry) => entry.id === selectedCase)) {
    const rawCase = rawCases.get(spec.id);
    if (!isPlainObject(rawCase)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `ground truth missing case ${spec.id}`,
      );
    }
    const { refs, inputs } = pinCaseEvidence(spec, rawCase, repositoryRoot);
    for (const ref of refs) {
      if (ref.kind === 'docs-path') docCommits.add(ref.commit);
    }

    // A fixed case evidence ref may resolve to a content-aware slice for a
    // large pinned document. The base ref adopts the first planned slice (the
    // plan is sorted and deduplicated), so its digest and line range describe
    // the bytes the packet actually carries; the remaining slices are extra
    // packet index entries for the same pinned blob.
    const slices = benchmarkSlicePlan(spec, refs, repositoryRoot);
    const slicesByPath = new Map<string, SliceRequest[]>();
    for (const slice of slices) {
      const existing = slicesByPath.get(slice.path);
      if (existing === undefined) slicesByPath.set(slice.path, [slice]);
      else existing.push(slice);
    }
    for (const ref of refs) {
      const pathSlices = slicesByPath.get(ref.path);
      const base = pathSlices?.[0];
      if (base === undefined) continue;
      const blob = readBlobAt(repositoryRoot, ref.commit, ref.path);
      ref.lineRange = { start: base.startLine, end: base.endLine };
      ref.sha256 = sha256Hex(sliceLines(blob, base.startLine, base.endLine));
    }

    // The packet builder reads task.inputs; the identity fields around them
    // are only used for metadata filtering (package name) and the packet id.
    const packetTask: PlannedTask = {
      ...benchmarkTaskFor(spec, refs, '0'.repeat(64)),
      inputs,
    };
    let packet: EvidencePacket;
    try {
      packet = await buildEvidencePacket(packetTask, config, {
        slices,
        caps: BENCHMARK_PACKET_CAPS,
      });
    } catch (error) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `cannot build evidence packet for ${spec.id}: ${(error as Error).message}`,
      );
    }
    // The runner matches packet entries to the fixed case evidence by catalogue
    // id, while the builder assigns positional ids. Relabel each entry to the
    // ref it provably describes (path, revision, digest, kind, and any slice
    // range must match exactly) and keep the snapshot linkage consistent; the
    // relabeling is disclosed in the packet limitations.
    const idByOldId = new Map<string, string>();
    for (const ref of refs) {
      const expectedKind =
        ref.kind === 'docs-path' ? 'docs-snapshot' : 'source-snapshot';
      const refRange = ref.lineRange;
      const candidates = packet.evidenceIndex.filter(
        (entry) =>
          entry.path === ref.path &&
          entry.sha256 === ref.sha256 &&
          entry.revision === ref.commit &&
          entry.kind === expectedKind &&
          (refRange === null
            ? entry.lineRange === null
            : entry.lineRange !== null &&
              entry.lineRange.start === refRange.start &&
              entry.lineRange.end === refRange.end),
      );
      if (candidates.length !== 1) {
        throw failWith(
          'BENCHMARK_INPUT_INVALID',
          `evidence packet for ${spec.id} has no unique entry for pinned ref ${ref.path}`,
        );
      }
      const oldId = candidates[0]!.id;
      candidates[0]!.id = ref.id;
      idByOldId.set(oldId, ref.id);
    }
    for (const snapshot of packet.sourceSnapshots) {
      const relabeled = idByOldId.get(snapshot.evidenceId);
      if (relabeled !== undefined) snapshot.evidenceId = relabeled;
    }
    const allowedIds = new Set(refs.map((ref) => ref.id));
    // Extra slice entries are derived from a case evidence path at its pinned
    // revision; they are retained and verified by the runner/attestation
    // verifier rather than dropped with the metadata/registry bookkeeping.
    const isDerivedSlice = (entry: EvidenceIndexEntry): boolean =>
      (entry.kind === 'docs-snapshot' || entry.kind === 'source-snapshot') &&
      entry.lineRange !== null &&
      refs.some(
        (ref) =>
          ref.path === entry.path &&
          ref.commit === entry.revision &&
          (ref.kind === 'docs-path' ? 'docs-snapshot' : 'source-snapshot') ===
            entry.kind,
      );
    const dropped = packet.evidenceIndex.filter(
      (entry) => !allowedIds.has(entry.id) && !isDerivedSlice(entry),
    );
    if (dropped.length > 0) {
      packet.evidenceIndex = packet.evidenceIndex.filter(
        (entry) => allowedIds.has(entry.id) || isDerivedSlice(entry),
      );
      packet.limitations.push(
        `benchmark case packet: ${dropped.length} non-case evidence index entries ` +
          '(metadata-subset/registry-subset bookkeeping) omitted from the index; the indexed ' +
          'evidence covers exactly the pinned case evidence refs and their slices',
      );
    }
    if (slices.length > 0) {
      packet.limitations.push(
        `benchmark case packet: ${slices.length} deterministic content-aware slice(s) ` +
          'indexed their exact line ranges instead of truncating the pinned blob prefix',
      );
    }
    packet.limitations.push(
      'benchmark case packet: evidence index entries are relabeled from positional builder ids ' +
        'to the fixed case evidence ids; each relabel is verified by path, pinned revision, ' +
        'digest, kind, and slice range',
    );
    for (const ref of refs) {
      const refRange = ref.lineRange;
      const matches = packet.evidenceIndex.filter(
        (entry) => entry.id === ref.id,
      );
      if (
        matches.length !== 1 ||
        matches[0]!.path !== ref.path ||
        matches[0]!.sha256 !== ref.sha256 ||
        matches[0]!.revision !== ref.commit ||
        matches[0]!.kind !==
          (ref.kind === 'docs-path' ? 'docs-snapshot' : 'source-snapshot') ||
        (refRange === null
          ? matches[0]!.lineRange !== null
          : matches[0]!.lineRange?.start !== refRange.start ||
            matches[0]!.lineRange?.end !== refRange.end)
      ) {
        throw failWith(
          'BENCHMARK_INPUT_INVALID',
          `evidence packet for ${spec.id} does not match pinned ref ${ref.id}`,
        );
      }
    }
    bundles.set(spec.id, {
      spec,
      refs,
      packet,
      task: benchmarkTaskFor(
        spec,
        refs,
        sha256Hex(JSON.stringify(packet.registrySubset ?? null)),
      ),
    });
  }
  if (docCommits.size !== 1) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `docs-path evidence pins do not share one dataset commit: ` +
        [...docCommits].sort().join(', '),
    );
  }
  return {
    bundles,
    datasetCommit: [...docCommits][0]!,
    datasetCommitBasis:
      'the single commit shared by all docs-path evidence pins (the dataset content ' +
      'revision; insights pins record their own commits, e.g. the backfill manifest)',
  };
}

// ---------------------------------------------------------------------------
// Worker-profile sandbox probe
// ---------------------------------------------------------------------------

/**
 * Run the sandbox probe against the ACTUAL worker profile: the exact SBPL text
 * buildWorkerSandboxProfile produces for the same job/workspace/OMP-home/bun
 * inputs the attended adapter uses at dispatch. Any status other than
 * `restricted` fails closed (BENCHMARK_PROBE_FAILED) before any provider work.
 */
async function probeWorkerProfileGuarded(
  deps: CommandDeps,
  config: ReviewConfig,
  nowMs: number,
): Promise<ProbeOutcome> {
  const workDir = resolve(config.provider.workDir);
  mkdirSync(workDir, { recursive: true });
  const jobDirRoot = mkdtempSync(join(workDir, 'probe-'));
  const canaryDir = mkdtempSync(join(tmpdir(), 'insights-benchmark-denied-'));
  try {
    const jobDir = canonicalPath(jobDirRoot);
    // Same inputs the attended adapter uses when it builds the per-job profile
    // (provider/omp.ts): workspace root above src/, the operator's OMP home,
    // and the realpath of the running bun binary.
    const workspaceRoot = canonicalPath(join(import.meta.dir, '..', '..'));
    const ompHomeDir = canonicalPath(join(homedir(), '.omp'));
    const bunPath = realpathSync(process.execPath);
    let profile: string;
    let builderLimitations: readonly string[];
    try {
      const built = buildWorkerSandboxProfile({
        jobDir,
        workspaceRoot,
        ompHomeDir,
        bunPath,
      });
      profile = built.profile;
      builderLimitations = built.limitations;
    } catch (error) {
      throw failWith(
        'BENCHMARK_PROBE_FAILED',
        `cannot build the worker sandbox profile: ${(error as Error).message}`,
      );
    }
    // Denial canaries live outside every read root the profile allows, in
    // parent directories created for the probe; the paths must not pre-exist.
    const deniedCanaries = [
      join(canaryDir, 'denied-canary.bin'),
      join(tmpdir(), `insights-benchmark-denied-${process.pid}-${nowMs}`),
    ];
    const paths: WorkerProfilePaths = {
      jobDir,
      allowedReadRoots: [workspaceRoot, ompHomeDir, jobDir],
      deniedCanaries,
      // Filled per attempt below; a designated port that cannot be bound
      // downgrades the report to `unsupported`, so retry with fresh ports.
      loopbackPort: 0,
    };
    let report: SandboxProbeReport | null = null;
    for (let attempt = 0; attempt < 5; attempt++) {
      report = await deps.runWorkerProfileProbe(
        profile,
        { ...paths, loopbackPort: 10_000 + Math.floor(Math.random() * 50_000) },
        { canaryRuntime: bunPath },
      );
      if (report.status !== 'unsupported') break;
    }
    if (report === null || report.status !== 'restricted') {
      const failures = report === null ? [] : report.failures;
      throw failWith(
        'BENCHMARK_PROBE_FAILED',
        `worker sandbox profile probe did not pass (status ${report?.status ?? 'none'}): ` +
          `${failures.join('; ') || 'no reasons reported'}. ${SANDBOX_PROBE_LIMITATION}`,
      );
    }
    return {
      status: report.status,
      checks: report.checks.map((check) => ({
        name: check.name,
        passed: check.passed,
      })),
      failures: report.failures,
      limitations: [SANDBOX_PROBE_LIMITATION, ...builderLimitations],
    };
  } finally {
    rmSync(jobDirRoot, { recursive: true, force: true });
    rmSync(canaryDir, { recursive: true, force: true });
  }
}

// ---------------------------------------------------------------------------
// Collection run
// ---------------------------------------------------------------------------

function usageFromSnapshot(usage: unknown): UsageRecord {
  const record = (usage ?? {}) as Partial<UsageRecord>;
  const number = (value: unknown): number =>
    typeof value === 'number' && Number.isFinite(value) && value >= 0
      ? value
      : 0;
  const costUsd =
    typeof record.costUsd === 'number' &&
    Number.isFinite(record.costUsd) &&
    record.costUsd >= 0
      ? record.costUsd
      : null;
  return {
    requests: number(record.requests),
    inputTokens: number(record.inputTokens),
    outputTokens: number(record.outputTokens),
    cacheReadTokens: number(record.cacheReadTokens),
    cacheWriteTokens: number(record.cacheWriteTokens),
    reasoningTokens: number(record.reasoningTokens),
    totalTokens: number(record.totalTokens),
    toolCalls: number(record.toolCalls),
    costUsd: record.completeness === 'lower-bound' ? null : costUsd,
    costUnknown:
      record.completeness === 'lower-bound' ||
      costUsd === null ||
      record.costUnknown === true,
    ...(record.completeness === 'complete' ||
    record.completeness === 'lower-bound'
      ? { completeness: record.completeness }
      : {}),
  };
}

/**
 * Validation status for the summary, scored exactly as the runner scores at
 * finalization: reviewers return the review-decision schema (parsed
 * directly), every other role runs the worker-output validator.
 */
function summarizeValidation(
  role: ModelRole,
  bundle: CaseBundle | undefined,
  rawOutput: string | null,
): string | null {
  if (rawOutput === null) return null;
  if (role === 'reviewer') {
    return parseReviewDecision(rawOutput) === null
      ? 'schema-violation'
      : 'valid';
  }
  if (!bundle) return null;
  return validateWorkerOutput(bundle.task, rawOutput, bundle.packet).status;
}

/**
 * The artifact filename binds the SHA-256 of the exact bytes; a name collision
 * would therefore imply identical bytes, and 'wx' refuses to overwrite.
 */
function writeCollectionArtifact(
  outDir: string,
  member: MatrixMember,
  collectionJson: string,
): { file: string; sha256: string } {
  const digest = sha256Hex(collectionJson);
  const slug = selectorSlug(member.selector);
  const file = join(
    outDir,
    `private-unredacted-collect-${String(member.index).padStart(2, '0')}-` +
      `${member.role}-${slug}-${digest.slice(0, 16)}.json`,
  );
  try {
    writeFileSync(file, collectionJson, { mode: 0o600, flag: 'wx' });
  } catch (error) {
    throw failWith(
      'BENCHMARK_ARTIFACT_WRITE_FAILED',
      `cannot write collection artifact ${file}: ${(error as Error).message}`,
    );
  }
  return { file, sha256: digest };
}

/**
 * Per-member collection: one provider (created for the member's pinned-role
 * config) serves the three fixed cases through collectBenchmark; the returned
 * private artifact is written digest-bound with mode 0600 and summarized
 * without raw model output. The provider is always disposed, including on
 * failure paths.
 */
async function collectMember(
  deps: CommandDeps,
  config: ReviewConfig,
  member: MatrixMember,
  runInput: {
    provenance: BenchmarkRunInput['provenance'];
    approval: BenchmarkRunInput['approval'];
    thresholds: BenchmarkRunInput['thresholds'];
    baseline: BenchmarkRunInput['baseline'];
    groundTruth: BenchmarkGroundTruth;
    cases: BenchmarkCaseRunInput[];
    bundles: Map<BenchmarkCaseId, CaseBundle>;
  },
  outDir: string,
): Promise<{
  rows: CollectedCaseRow[];
  artifact: CollectedArtifactRecord;
  spentKnownUsd: number;
}> {
  const provider: ReviewProvider =
    config.provider.kind === 'omp'
      ? await deps.createOmpBenchmarkProvider(member.config, {
          kind: 'operator-attended-benchmark',
          authorizedAtIso: new Date(deps.nowMs()).toISOString(),
        })
      : await deps.createFakeProvider();
  try {
    const { collectionJson, reasons } = await collectBenchmark({
      provider,
      clock: { nowMs: deps.nowMs },
      role: member.role,
      limits: {
        maxRequests: config.limits.maxRequestsPerAttempt,
        maxToolCalls: config.limits.maxToolCallsPerAttempt,
        maxOutputTokens: config.limits.maxOutputTokensPerRequest,
        wallTimeMs: config.limits.wallTimeMsPerAttempt,
      },
      provenance: runInput.provenance,
      // Each artifact covers exactly one matrix member; approving every
      // configured selector here would make the runner's unmeasured-selector
      // check fail at finalization. The full matrix remains in the operator's
      // gate record and the collect summary's matrix recount.
      approval: {
        ...runInput.approval,
        approvedSelectors: [member.selector],
      },
      thresholds: runInput.thresholds,
      baseline: runInput.baseline,
      groundTruth: runInput.groundTruth,
      cases: runInput.cases,
    });
    if (collectionJson === null) {
      throw failWith(
        'BENCHMARK_COLLECTION_FAILED',
        `collection for ${member.role} ${member.selector} failed: ${reasons.join('; ')}`,
      );
    }
    const collection = JSON.parse(
      collectionJson,
    ) as unknown as BenchmarkCollection;
    const artifact = writeCollectionArtifact(outDir, member, collectionJson);
    const rows: CollectedCaseRow[] = collection.outputs.map((output) => {
      const rawOutput = output?.result?.rawOutput ?? null;
      const usage = usageFromSnapshot(output?.result?.usage);
      return {
        memberIndex: member.index,
        role: member.role,
        selector: member.selector,
        caseId: output.caseId,
        status:
          output.thrown !== null
            ? 'provider-thrown'
            : (output?.result?.status ?? 'unknown'),
        validation: summarizeValidation(
          member.role,
          runInput.bundles.get(output.caseId),
          rawOutput,
        ),
        usage,
        costUnknown: usage.costUnknown,
        outputDigest: output?.outputDigest ?? null,
        // Provider diagnostics are redacted by the runner snapshot
        // (PROVIDER_ERROR / OUTPUT_TOO_LARGE); raw output never reaches here.
        error: output?.result?.error ?? null,
      };
    });
    const spentKnownUsd = rows.reduce(
      (total, row) =>
        row.usage.costUsd === null ? total : total + row.usage.costUsd,
      0,
    );
    return {
      rows,
      artifact: {
        memberIndex: member.index,
        role: member.role,
        selector: member.selector,
        file: artifact.file,
        sha256: artifact.sha256,
        inputDigest: collection.inputDigest,
      },
      spentKnownUsd,
    };
  } finally {
    await provider.dispose();
  }
}

/**
 * The guarded roots for --out: the dataset directory, the storage state (file
 * and its directory), and the repository's insights/ dataset beside it.
 */
export function assertOutNotGuarded(out: string, config: ReviewConfig): void {
  const outPath = resolve(out);
  const datasetPath = resolve(config.datasetPath);
  const storagePath = resolve(config.storagePath);
  const guards: Array<{ label: string; root: string }> = [
    { label: 'the dataset directory', root: datasetPath },
    { label: 'the storage directory', root: dirname(storagePath) },
    { label: 'the storage state path', root: storagePath },
    {
      label: 'the insights dataset directory',
      root: join(dirname(datasetPath), 'insights'),
    },
  ];
  for (const guard of guards) {
    if (isWithin(outPath, guard.root)) {
      throw new UsageError(
        `--out must not be inside ${guard.label}: ${out} is within ${guard.root}`,
      );
    }
  }
}

function assertAuthorized(
  mode: 'smoke' | 'collect',
  providerKind: 'fake' | 'omp',
  authorized: boolean,
): void {
  if (authorized) return;
  if (mode === 'smoke' && providerKind === 'fake') return;
  throw new UsageError(
    'BENCHMARK_AUTH_REQUIRED: --authorize-real-execution is required for this run ' +
      `(without it only --mode smoke with the fake provider is allowed; requested mode is ` +
      `${mode} with provider ${providerKind})`,
  );
}

/**
 * Placeholder input for finalizing a v2 collection. The collected artifact
 * carries the authoritative input; finalizeBenchmark replaces this object
 * wholesale (inert providers, NaN clock) and only the role is observable in
 * diagnostics. Nothing here can reach a provider or the sandbox.
 */
function finalizePlaceholderInput(
  role: ModelRole,
  config: ReviewConfig,
  nowMs: number,
  baseline?: BenchmarkRunInput['baseline'],
): BenchmarkRunInput {
  const generatedAtIso = new Date(nowMs).toISOString();
  const thresholdCase = {
    minAccuracy: 1,
    minAccuracyDeltaVsBaseline: 0,
    maxTotalTokens: 0,
    maxTimeMs: 0,
    maxFailures: 0,
  };
  return {
    provider: createInertProvider(),
    clock: { nowMs: () => NaN },
    role,
    limits: {
      maxRequests: config.limits.maxRequestsPerAttempt,
      maxToolCalls: config.limits.maxToolCallsPerAttempt,
      maxOutputTokens: config.limits.maxOutputTokensPerRequest,
      wallTimeMs: config.limits.wallTimeMsPerAttempt,
    },
    provenance: {
      harnessId: BENCHMARK_HARNESS_ID,
      harnessVersion: BENCHMARK_HARNESS_VERSION,
      datasetCommit: '0'.repeat(40),
      promptPolicyDigest: DEFAULT_PROMPT_POLICY_DIGEST,
      schemaPolicyDigest: DEFAULT_SCHEMA_POLICY_DIGEST,
      providerKind: config.provider.kind,
      generatedAtIso,
    },
    approval: {
      approvedBy: 'unused-finalize-placeholder',
      approvedAtIso: generatedAtIso,
      approvedCaseIds: [...BENCHMARK_CASE_IDS],
      approvedSelectors: [],
    },
    thresholds: {
      maxFailureRate: 0,
      maxTotalTokens: 0,
      maxTimeMs: 0,
      cases: Object.fromEntries(
        BENCHMARK_CASE_IDS.map((caseId) => [caseId, { ...thresholdCase }]),
      ) as BenchmarkRunInput['thresholds']['cases'],
    },
    baseline: baseline ?? {
      performedBy: 'unused-finalize-placeholder',
      performedAtIso: generatedAtIso,
      method:
        'Unused placeholder; the version 2 collection input is authoritative.',
      cases: [],
    },
    groundTruth: {
      authoredBy: 'unused-finalize-placeholder',
      authoredAtIso: generatedAtIso,
      method:
        'Unused placeholder; the version 2 collection input is authoritative.',
      cases: [],
    },
    cases: [],
  };
}

interface CollectionMemberFile {
  index: number;
  file: string;
}

/**
 * Match private collection artifacts to the configured matrix by member index.
 * The filename binds index, role, selector slug and content digest; anything
 * inconsistent with the runtime matrix is refused rather than guessed.
 */
function readCollectionMembers(
  collectionDir: string,
  matrix: MatrixMember[],
): CollectionMemberFile[] {
  let names: string[];
  try {
    names = readdirSync(collectionDir);
  } catch (error) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `cannot read --collection directory ${collectionDir}: ${(error as Error).message}`,
    );
  }
  const byIndex = new Map<number, CollectionMemberFile>();
  for (const name of names.sort()) {
    const match = COLLECTION_ARTIFACT.exec(name);
    if (!match) continue;
    const index = Number(match[1]);
    const role = match[2]!;
    const expected = matrix[index];
    if (
      !Number.isSafeInteger(index) ||
      (role !== 'extractor' && role !== 'analyst' && role !== 'reviewer') ||
      !expected ||
      expected.role !== role ||
      selectorSlug(expected.selector) !== match[3]
    ) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `collection artifact ${name} does not match any configured matrix member`,
      );
    }
    if (byIndex.has(index)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `duplicate collection artifact for matrix member ${index}`,
      );
    }
    byIndex.set(index, { index, file: join(collectionDir, name) });
  }
  const missing = matrix
    .map((member) => member.index)
    .filter((index) => !byIndex.has(index));
  if (missing.length > 0) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `collection is missing matrix member(s) ${missing.join(', ')}; ` +
        `expected exactly ${matrix.length} artifact(s), found ${byIndex.size}`,
    );
  }
  return [...byIndex.values()].sort((a, b) => a.index - b.index);
}

function readAdjudications(path: string): BenchmarkAdjudication[] {
  let parsed: unknown;
  try {
    parsed = JSON.parse(readFileSync(path, 'utf8'));
  } catch (error) {
    throw new UsageError(
      `--adjudications cannot read ${path}: ${(error as Error).message}`,
    );
  }
  const entries = Array.isArray(parsed)
    ? parsed
    : isPlainObject(parsed) && Array.isArray(parsed.adjudications)
      ? parsed.adjudications
      : null;
  if (entries === null) {
    throw new UsageError(
      '--adjudications must be a JSON array of adjudications or an object ' +
        '{"adjudications":[...]}',
    );
  }
  return entries as BenchmarkAdjudication[];
}

interface FinalizedMemberSummary {
  index: number;
  role: ModelRole;
  selector: string;
  reportPath: string | null;
  verdict: string | null;
  ok: boolean;
  reasons: string[];
  comparisons: BenchmarkBaselineComparison[];
  totals: { accuracy: number | null; tokens: number; failures: number };
}

/**
 * Choose the adjudication set for one artifact. A normal collect run records a
 * single member and receives the adjudication at its matrix index; an artifact
 * that recorded a matrix itself receives the complete ordered array. The runner
 * remains the authority on matching counts and output digests.
 */
function adjudicationsForArtifact(
  collectionJson: string,
  adjudications: readonly BenchmarkAdjudication[],
  memberIndex: number,
): readonly BenchmarkAdjudication[] {
  let storedMembers = 1;
  try {
    const parsed: unknown = JSON.parse(collectionJson);
    if (isPlainObject(parsed)) {
      const storedInput = parsed.input;
      if (isPlainObject(storedInput)) {
        const matrix = storedInput.matrix;
        if (Array.isArray(matrix) && matrix.length > 0)
          storedMembers = matrix.length;
      }
    }
  } catch {
    // The runner reports the invalid artifact; keep the single-member default.
  }
  return storedMembers === adjudications.length
    ? adjudications
    : [adjudications[memberIndex]!];
}

interface CollectionHeader {
  readonly version: 1 | 2 | null;
  readonly baseline: BaselineMetadata | null;
}

/** Best-effort header read for summary/finalize decisions; the runner validates. */
function readCollectionHeader(collectionJson: string): CollectionHeader {
  try {
    const parsed: unknown = JSON.parse(collectionJson);
    if (!isPlainObject(parsed)) return { version: null, baseline: null };
    const rawVersion = parsed['version'];
    const version: 1 | 2 | null =
      rawVersion === 1 ? 1 : rawVersion === 2 ? 2 : null;
    if (version !== 2) return { version, baseline: null };
    const input = parsed['input'];
    if (!isPlainObject(input)) return { version, baseline: null };
    const baseline = input['baseline'];
    if (!isPlainObject(baseline)) return { version, baseline: null };
    const performedBy = baseline['performedBy'];
    const performedAtIso = baseline['performedAtIso'];
    if (typeof performedBy !== 'string' || typeof performedAtIso !== 'string') {
      return { version, baseline: null };
    }
    return {
      version,
      baseline: { performedBy, performedAtIso },
    };
  } catch {
    return { version: null, baseline: null };
  }
}

const ATTESTATION_BUNDLE_FILENAME = 'benchmark-attestation.json';

/**
 * Build one bundle member from a finalized v2 collection. A single-role
 * collection stores `matrix: null`; the attestation schema and the replay both
 * require a concrete matrix whose selectors match every recorded output, so
 * normalize the snapshot by binding the collected member's (role, selector)
 * onto the stored input and outputs and re-deriving the input digest. A
 * collection that already records a matrix is passed through unchanged.
 *
 * The caller has already replayed the artifact offline through
 * `finalizeBenchmark`; this helper only reshapes the digest-verified snapshot
 * so the gate can independently replay it as one matrix member.
 */
function finalizedAttestationMember(
  collection: Record<string, unknown>,
  member: MatrixMember,
  adjudications: BenchmarkAdjudication[],
  report: BenchmarkReport,
): PrivateBenchmarkAttestation {
  const storedInput = collection['input'];
  if (!isPlainObject(storedInput)) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `collection artifact for matrix member ${member.index} ` +
        `(${member.role} ${member.selector}) has no version 2 input snapshot; ` +
        'a private attestation bundle requires version 2 collections',
    );
  }
  const providerKind = storedInput['providerKind'];
  if (providerKind !== 'fake' && providerKind !== 'omp') {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `collection artifact for matrix member ${member.index} ` +
        `(${member.role} ${member.selector}) has an invalid provider kind`,
    );
  }
  const storedMatrix = storedInput['matrix'];
  let input: Record<string, unknown> = storedInput;
  let normalized: Record<string, unknown> = collection;
  if (storedMatrix !== null) {
    if (!Array.isArray(storedMatrix)) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `collection artifact for matrix member ${member.index} ` +
          `(${member.role} ${member.selector}) has an invalid input matrix`,
      );
    }
  } else {
    if (storedInput['role'] !== member.role) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `collection artifact for matrix member ${member.index} records role ` +
          `${String(storedInput['role'])}, expected ${member.role}`,
      );
    }
    input = {
      ...storedInput,
      matrix: [{ role: member.role, selector: member.selector, providerKind }],
    };
    const outputs = Array.isArray(collection['outputs'])
      ? collection['outputs']
      : [];
    normalized = {
      ...collection,
      input,
      // The digest preimage is the canonical stored snapshot, exactly as
      // collectBenchmark computed it for the original single-role artifact.
      inputDigest: sha256Hex(canonicalJson(input)),
      outputs: outputs.map((entry) =>
        isPlainObject(entry) ? { ...entry, selector: member.selector } : entry,
      ),
    };
  }
  return {
    schemaVersion: 2,
    kind: 'insights-review-private-benchmark-attestation',
    privacy: 'private-unredacted-model-output',
    input: input as unknown as PrivateBenchmarkAttestation['input'],
    collection: normalized as unknown as BenchmarkCollection,
    adjudications,
    report,
  };
}

/**
 * Finalize each collected member offline. No provider factory, sandbox probe,
 * authorization flag or benchmark gate is consulted: the v2 artifacts carry
 * every input, and only caller-supplied adjudications are new data. A v2
 * snapshot's baseline is authoritative, so a caller --baseline is ignored
 * there (and disclosed in the summary).
 *
 * After every member finalizes, the command also writes one combined private
 * attestation bundle (`benchmark-attestation.json`) so the run gate can cover
 * a matrix larger than one collection. A bundle member requires the stored v2
 * input snapshot, so a v1 artifact aborts the command with
 * BENCHMARK_INPUT_INVALID instead of producing an unattestable member.
 */
async function benchmarkFinalize(
  options: ParsedOptions,
  deps: CommandDeps,
  config: ReviewConfig,
  out: string,
): Promise<CommandOutcome> {
  const collectionDir = resolve(
    asUsage(() =>
      assertSafeRootPath(
        requiredValue(options, '--collection'),
        '--collection',
      ),
    ),
  );
  const adjudicationsPath = resolve(
    asUsage(() =>
      assertSafeRootPath(
        requiredValue(options, '--adjudications'),
        '--adjudications',
      ),
    ),
  );
  const baselinePath = options.values.get('--baseline');
  // Validate a supplied baseline even though v2 snapshots supersede it: a
  // malformed operator input must never be silently ignored.
  const baselineFile =
    baselinePath === undefined
      ? null
      : loadBenchmarkBaseline(resolve(baselinePath));
  assertOutNotGuarded(out, config);
  const outDir = resolve(out);
  mkdirSync(outDir, { recursive: true });
  const matrix = buildMatrix(config);
  if (matrix.length === 0) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      'the configured selector chains produce an empty benchmark matrix',
    );
  }
  const artifacts = readCollectionMembers(collectionDir, matrix);
  const adjudications = readAdjudications(adjudicationsPath);
  if (adjudications.length !== matrix.length) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      `--adjudications must contain exactly ${matrix.length} adjudication(s) in matrix ` +
        `order, one per collected member; found ${adjudications.length}`,
    );
  }
  const nowMs = deps.nowMs();
  let reportedBaseline: BaselineMetadata | null = null;
  let sawVersion2 = false;
  const members: FinalizedMemberSummary[] = [];
  const attestationMembers: PrivateBenchmarkAttestation[] = [];
  for (const artifact of artifacts) {
    const member = matrix[artifact.index]!;
    let collectionJson: string;
    try {
      collectionJson = readFileSync(artifact.file, 'utf8');
    } catch (error) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `cannot read collection artifact ${artifact.file}: ${(error as Error).message}`,
      );
    }
    let collection: Record<string, unknown>;
    try {
      const parsed: unknown = JSON.parse(collectionJson);
      if (!isPlainObject(parsed)) {
        throw new Error('collection artifact is not a JSON object');
      }
      collection = parsed;
    } catch (error) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `cannot parse collection artifact ${artifact.file}: ${(error as Error).message}`,
      );
    }
    const header = readCollectionHeader(collectionJson);
    if (header.version === 2) {
      sawVersion2 = true;
      if (reportedBaseline === null && header.baseline !== null) {
        reportedBaseline = {
          performedBy: header.baseline.performedBy,
          performedAtIso: header.baseline.performedAtIso,
        };
      }
    } else if (
      header.version === 1 &&
      baselineFile !== null &&
      reportedBaseline === null
    ) {
      reportedBaseline = {
        performedBy: baselineFile.performedBy,
        performedAtIso: baselineFile.performedAtIso,
      };
    }
    const memberAdjudications = [
      ...adjudicationsForArtifact(collectionJson, adjudications, member.index),
    ];
    const result = await finalizeBenchmark(
      finalizePlaceholderInput(
        member.role,
        config,
        nowMs,
        header.version === 1 ? (baselineFile ?? undefined) : undefined,
      ),
      collectionJson,
      memberAdjudications,
    );
    // A bundle member must carry a concrete report; a partial finalization
    // cannot be attested, so the whole bundle fails closed rather than
    // publishing a bundle that under-covers the matrix.
    const finalizedReport = result.report;
    const finalizedReportJson = result.reportJson;
    if (finalizedReport === null || finalizedReportJson === null) {
      throw failWith(
        'BENCHMARK_INPUT_INVALID',
        `cannot finalize matrix member ${member.index} (${member.role} ` +
          `${member.selector}) for the private attestation bundle: ` +
          (result.reasons.join('; ') || 'no report was produced'),
      );
    }
    const cases = finalizedReport.cases;
    const reportPath = join(
      outDir,
      `benchmark-report-${String(member.index).padStart(2, '0')}-` +
        `${member.role}-${selectorSlug(member.selector)}.json`,
    );
    try {
      writeFileSync(reportPath, finalizedReportJson, { mode: 0o600 });
      // writeFileSync applies mode only on creation; enforce it on overwrite.
      chmodSync(reportPath, 0o600);
    } catch (error) {
      throw failWith(
        'BENCHMARK_REPORT_WRITE_FAILED',
        `cannot write finalized report ${reportPath}: ${(error as Error).message}`,
      );
    }
    attestationMembers.push(
      finalizedAttestationMember(
        collection,
        member,
        memberAdjudications,
        finalizedReport,
      ),
    );
    members.push({
      index: member.index,
      role: member.role,
      selector: member.selector,
      reportPath,
      verdict: finalizedReport.verdict,
      ok: result.ok,
      reasons: result.reasons,
      comparisons: result.evaluation?.comparisons ?? [],
      totals: {
        accuracy:
          cases.length === 0
            ? null
            : cases.reduce(
                (total, entry) => total + entry.metrics.accuracy,
                0,
              ) / cases.length,
        tokens: cases.reduce(
          (total, entry) => total + entry.metrics.totalTokens,
          0,
        ),
        failures: cases.reduce(
          (total, entry) => total + entry.metrics.failures,
          0,
        ),
      },
    });
  }
  const bundleBytes = canonicalJson({
    schemaVersion: 1,
    kind: 'insights-review-private-benchmark-attestation-bundle',
    privacy: 'private-unredacted-model-output',
    members: attestationMembers,
  });
  const bundlePath = join(outDir, ATTESTATION_BUNDLE_FILENAME);
  try {
    writeFileSync(bundlePath, bundleBytes, { mode: 0o600 });
    // writeFileSync applies mode only on creation; enforce it on overwrite.
    chmodSync(bundlePath, 0o600);
  } catch (error) {
    throw failWith(
      'BENCHMARK_REPORT_WRITE_FAILED',
      `cannot write private attestation bundle ${bundlePath}: ${(error as Error).message}`,
    );
  }
  return {
    result: {
      mode: 'finalize',
      providerKind: config.provider.kind,
      collectionDir,
      outDir,
      matrix: {
        size: matrix.length,
        members: matrix.map((member) => ({
          index: member.index,
          role: member.role,
          selector: member.selector,
        })),
      },
      adjudications: { file: adjudicationsPath, count: adjudications.length },
      baseline: reportedBaseline,
      members,
      attestationBundle: {
        path: bundlePath,
        sha256: sha256Hex(bundleBytes),
        bytes: new TextEncoder().encode(bundleBytes).byteLength,
        memberCount: attestationMembers.length,
      },
      gateEligible: false,
      limitations: [
        'REPORT_REVIEWER_ATTESTATION_UNSUPPORTED still blocks the unattended benchmark ' +
          'gate; adjudication authorship, independence, and semantic honesty are ' +
          'self-reported and cannot be authenticated here.',
        'Finalized reports are derived from private-unredacted collection artifacts; they ' +
          'remain private data and must never be committed, published, or uploaded.',
        ...(baselineFile !== null && sawVersion2
          ? [
              '--baseline was ignored for version 2 collection artifacts: each version 2 ' +
                'snapshot records its baseline in the digest-verified input, which is ' +
                'authoritative.',
            ]
          : []),
      ],
    },
    // Every member must finalize before the bundle is written; a null report
    // throws above, so reaching this point means all members are reported.
    exitCode: EXIT_OK,
  };
}

/**
 * Parse, gate, probe, build the matrix and collect. The cli wrapper prints one
 * canonical summary JSON (no raw model output) on stdout.
 */
export async function benchmarkCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, {
    values: [
      '--mode',
      '--out',
      '--ground-truth',
      '--reviewer-fixtures',
      '--collection',
      '--adjudications',
      '--baseline',
      '--case',
      '--role',
      '--selector',
      '--linux-handoff-config',
    ],
    flags: ['--authorize-real-execution'],
  });
  const modeValue = requiredValue(options, '--mode');
  if (
    modeValue !== 'smoke' &&
    modeValue !== 'collect' &&
    modeValue !== 'finalize' &&
    modeValue !== 'attended-smoke'
  ) {
    throw new UsageError(
      "--mode must be 'collect', 'smoke', 'attended-smoke', or 'finalize'",
    );
  }
  const mode: 'smoke' | 'collect' | 'finalize' | 'attended-smoke' = modeValue;
  const linuxConfigPath = options.values.get('--linux-handoff-config');
  if (linuxConfigPath !== undefined && mode !== 'attended-smoke') {
    throw new UsageError(
      '--linux-handoff-config is only valid for attended-smoke',
    );
  }
  // The benchmark command demands an explicit config: the operator approval
  // record, provider chains and budget limits must be chosen deliberately.
  const configPath = requiredValue(options, '--config');
  const out = asUsage(() => {
    const raw = requiredValue(options, '--out');
    return assertSafeRootPath(raw, '--out');
  });

  const config = deps.loadConfig(configPath);
  // An explicit --baseline replaces the absence sentinel for collect runs and
  // is embedded in each v2 artifact input snapshot. Smoke mode accepts the
  // flag but never reads it: it performs no gated measurement. Finalize has
  // its own handling because v2 snapshots are authoritative there.
  const baselinePath = options.values.get('--baseline');
  const loadedBaseline =
    mode === 'collect' && baselinePath !== undefined
      ? loadBenchmarkBaseline(resolve(baselinePath))
      : null;
  // Finalization is offline: no authorization flag, gate record, provider
  // factory, or sandbox probe participates.
  if (mode === 'finalize') {
    if (
      ['--case', '--role', '--selector'].some((name) =>
        options.values.has(name),
      )
    ) {
      throw new UsageError(
        '--case, --role and --selector are only valid for attended-smoke',
      );
    }
    return benchmarkFinalize(options, deps, config, out);
  }

  const selectedCase = options.values.get('--case');
  const selectedRole = options.values.get('--role');
  const selectedSelector = options.values.get('--selector');
  if (
    mode !== 'attended-smoke' &&
    (selectedCase !== undefined ||
      selectedRole !== undefined ||
      selectedSelector !== undefined)
  ) {
    throw new UsageError(
      '--case, --role and --selector are only valid for attended-smoke',
    );
  }
  if (mode === 'attended-smoke') {
    if (!options.flags.has('--authorize-real-execution')) {
      throw new UsageError(
        'BENCHMARK_AUTH_REQUIRED: attended-smoke requires --authorize-real-execution',
      );
    }
    if (
      !BENCHMARK_CASE_IDS.includes(selectedCase as BenchmarkCaseId) ||
      !ROLE_ORDER.includes(selectedRole as ModelRole) ||
      selectedSelector !==
        config.provider.roles[selectedRole as ModelRole]?.selector
    ) {
      throw new UsageError(
        'attended-smoke requires --case, --role and the exact configured primary --selector',
      );
    }
  }
  if (linuxConfigPath !== undefined && config.provider.kind !== 'omp') {
    throw new UsageError('--linux-handoff-config requires an omp provider');
  }
  const linuxHandoff =
    linuxConfigPath === undefined
      ? undefined
      : loadLinuxHandoffOperatorConfig(linuxConfigPath);

  const authorized = options.flags.has('--authorize-real-execution');
  if (mode !== 'attended-smoke')
    assertAuthorized(mode, config.provider.kind, authorized);
  const gate = config.benchmarkGate;
  if (gate === null) {
    throw failWith(
      'BENCHMARK_GATE_REQUIRED',
      'the benchmark command requires config.benchmarkGate (the operator approval record); ' +
        'without it there is no approval identity to carry into the runner inputs',
    );
  }
  assertOutNotGuarded(out, config);
  const outDir = resolve(out);
  mkdirSync(outDir, { recursive: true });

  const workspaceBenchmarkDir = resolve(
    join(import.meta.dir, '..', '..', 'benchmark'),
  );
  const groundTruth = loadGroundTruth(
    options.values.get('--ground-truth') ??
      join(workspaceBenchmarkDir, 'ground-truth.json'),
    mode === 'attended-smoke' ? (selectedCase as BenchmarkCaseId) : undefined,
  );
  const matrix = buildMatrix(config);
  if (matrix.length === 0) {
    throw failWith(
      'BENCHMARK_INPUT_INVALID',
      'the configured selector chains produce an empty benchmark matrix',
    );
  }
  // Smoke runs only the first member (primary extractor selector).
  const members =
    mode === 'attended-smoke'
      ? [
          matrix.find(
            (member) =>
              member.role === selectedRole &&
              member.selector === selectedSelector,
          )!,
        ]
      : mode === 'smoke'
        ? [matrix[0]!]
        : matrix;
  const needsReviewerFixtures = members.some(
    (member) => member.role === 'reviewer',
  );
  const reviewerFixtures = needsReviewerFixtures
    ? loadReviewerFixtures(
        options.values.get('--reviewer-fixtures') ??
          join(workspaceBenchmarkDir, 'reviewer-fixtures.json'),
        mode === 'attended-smoke'
          ? (selectedCase as BenchmarkCaseId)
          : undefined,
      )
    : null;

  // The worker-profile probe guards collect/smoke real execution only. The
  // in-process fake provider spawns no worker, and attended-smoke's broker
  // provider probes its own default-deny profile (live socket plus TCP denial)
  // immediately before the sandboxed worker starts.
  const probe =
    config.provider.kind === 'omp' && mode !== 'attended-smoke'
      ? await probeWorkerProfileGuarded(deps, config, deps.nowMs())
      : null;

  const bundles = await buildCaseBundles(
    config,
    groundTruth.rawCases,
    mode === 'attended-smoke' ? (selectedCase as BenchmarkCaseId) : undefined,
  );
  const nowMs = deps.nowMs();
  const generatedAtIso = new Date(nowMs).toISOString();
  const provenance: BenchmarkRunInput['provenance'] = {
    harnessId: BENCHMARK_HARNESS_ID,
    harnessVersion: BENCHMARK_HARNESS_VERSION,
    datasetCommit: bundles.datasetCommit,
    promptPolicyDigest: DEFAULT_PROMPT_POLICY_DIGEST,
    schemaPolicyDigest: DEFAULT_SCHEMA_POLICY_DIGEST,
    providerKind: config.provider.kind,
    generatedAtIso,
  };
  const approval: BenchmarkRunInput['approval'] = {
    approvedBy: gate.approvedBy,
    approvedAtIso: gate.approvedAtIso,
    approvedCaseIds: [...BENCHMARK_CASE_IDS],
    approvedSelectors: matrix.map((member) => member.selector),
  };
  // Collection-phase thresholds are bounded by the config caps and bound into
  // the artifact input digest; finalization must confirm or replace them with
  // operator-approved values before any report is evaluated.
  const tokensPerCall =
    config.limits.maxInputTokensPerRequest +
    config.limits.maxOutputTokensPerRequest;
  // One case may issue several requests, so a per-case bound of a single
  // request's cap fails correct answers that merely took more turns. The
  // attempt's request cap is the real ceiling; use it for both the per-case and
  // aggregate token thresholds instead of inventing a separate number.
  const maxCaseTokens = tokensPerCall * config.limits.maxRequestsPerAttempt;
  const thresholds: BenchmarkRunInput['thresholds'] = {
    maxFailureRate: 0,
    maxTotalTokens: maxCaseTokens * BENCHMARK_CASE_IDS.length,
    // The aggregate covers every case; one attempt's wall clock is only the
    // per-case bound. A report with three full-length cases must not fail
    // because the sum of their times exceeds a single attempt's budget.
    maxTimeMs: config.limits.wallTimeMsPerAttempt * BENCHMARK_CASE_IDS.length,
    cases: Object.fromEntries(
      BENCHMARK_CASES.map((spec) => [
        spec.id,
        {
          minAccuracy: 0.8,
          minAccuracyDeltaVsBaseline: 0,
          maxTotalTokens: maxCaseTokens,
          maxTimeMs: config.limits.wallTimeMsPerAttempt,
          maxFailures: 0,
        },
      ]),
    ) as BenchmarkRunInput['thresholds']['cases'],
  };
  // No accepted manual baseline exists (the draft's fields are all PENDING), so
  // without --baseline the baseline is an honest sentinel of absence: zero
  // accuracy, one failed attempt. Reports built from this collection cannot
  // pass the gate until a real measured manual baseline and manual adjudication
  // exist.
  const baseline: BenchmarkRunInput['baseline'] = loadedBaseline ?? {
    performedBy: 'unaccepted-manual-baseline-draft',
    performedAtIso: generatedAtIso,
    method:
      'No accepted manual baseline exists yet (benchmark/manual-baseline-draft.md fields ' +
      'are PENDING); this sentinel records that absence honestly (accuracy 0, one failed ' +
      'attempt). Finalization must supply a real measured manual baseline.',
    cases: BENCHMARK_CASE_IDS.map((caseId) => ({
      caseId,
      accuracy: 0,
      totalTokens: 0,
      timeMs: 0,
      failures: 1,
      attempts: 1,
    })),
  };
  const selectedSpecs =
    mode === 'attended-smoke'
      ? BENCHMARK_CASES.filter((spec) => spec.id === selectedCase)
      : BENCHMARK_CASES;
  const cases: BenchmarkCaseRunInput[] = selectedSpecs.map((spec) => {
    const bundle = bundles.bundles.get(spec.id)!;
    return {
      caseId: spec.id,
      packet: bundle.packet,
      evidence: bundle.refs,
      ...(reviewerFixtures === null
        ? {}
        : { reviewerProposal: reviewerFixtures.get(spec.id)! }),
    };
  });

  if (mode === 'attended-smoke') {
    const member = members[0]!;
    const provider =
      config.provider.kind === 'omp'
        ? await deps.createAttendedBrokerProvider(
            member.config,
            {
              kind: 'operator-attended-benchmark',
              authorizedAtIso: new Date(deps.nowMs()).toISOString(),
            },
            linuxHandoff,
          )
        : await deps.createFakeProvider();
    try {
      const execution = await runAttendedBenchmarkCase(
        {
          provider,
          clock: { nowMs: deps.nowMs },
          role: member.role,
          limits: {
            maxRequests: config.limits.maxRequestsPerAttempt,
            maxToolCalls: config.limits.maxToolCallsPerAttempt,
            maxOutputTokens: config.limits.maxOutputTokensPerRequest,
            wallTimeMs: config.limits.wallTimeMsPerAttempt,
          },
          provenance,
          approval: {
            ...approval,
            approvedCaseIds: [selectedCase as BenchmarkCaseId],
            approvedSelectors: [member.selector],
          },
          thresholds,
          baseline,
          groundTruth: groundTruth.groundTruth,
          cases,
        },
        selectedCase as BenchmarkCaseId,
        member.selector,
      );
      const rawOutput = execution.result?.rawOutput ?? null;
      const validation = summarizeValidation(
        member.role,
        bundles.bundles.get(selectedCase as BenchmarkCaseId),
        rawOutput,
      );
      const synthetic = provider.kind === 'fake';
      const usage = execution.result?.usage ?? null;
      const artifactJson = canonicalJson({
        kind: 'insights-review-attended-one-case-smoke',
        privacy: 'private-unredacted-model-output',
        caseId: selectedCase,
        role: member.role,
        selector: member.selector,
        providerKind: provider.kind,
        usageKind: synthetic
          ? 'synthetic-not-model-tokens'
          : 'provider-reported',
        selectorResolution: synthetic
          ? 'not-resolved-offline'
          : 'provider-reported',
        elapsedMs: execution.elapsedMs,
        usageIsLowerBound:
          execution.result === null ||
          execution.result.status !== 'completed' ||
          execution.result.terminal !== true ||
          execution.result.error !== null ||
          usage?.completeness !== 'complete',
        result: execution.result,
        reasons: execution.reasons,
        validation,
      });
      const digest = sha256Hex(artifactJson);
      const file = join(
        outDir,
        `private-unredacted-smoke-${digest.slice(0, 16)}.json`,
      );
      writeFileSync(file, artifactJson, { mode: 0o600, flag: 'wx' });
      // Fake usage is synthetic and cannot be represented as measured model usage.
      return {
        result: {
          mode,
          caseId: selectedCase,
          role: member.role,
          selector: member.selector,
          providerKind: provider.kind,
          usageKind: synthetic
            ? 'synthetic-not-model-tokens'
            : 'provider-reported',
          selectorResolution: synthetic
            ? 'not-resolved-offline'
            : 'provider-reported',
          probe,
          artifact: { file, sha256: digest },
          usage: synthetic ? null : usage,
          syntheticUsage: synthetic ? usage : null,
          usageIsLowerBound:
            execution.result === null ||
            execution.result.status !== 'completed' ||
            execution.result.terminal !== true ||
            execution.result.error !== null ||
            usage?.completeness !== 'complete',
          reasons: execution.reasons,
          validation,
          budget: {
            authorizationUsd: BUDGET_CAP_USD,
            costUsd: synthetic ? null : (usage?.costUsd ?? null),
            costUnknown:
              synthetic ||
              execution.reasons.length > 0 ||
              usage === null ||
              usage.costUnknown ||
              usage.costUsd === null,
            limitation:
              'Usage and cost may be unknown or lower bounds; no hard dollar ceiling can be guaranteed.',
          },
          limitation:
            'One case may use multiple requests. This smoke artifact is not a benchmark collection or gateable report.',
        },
        exitCode:
          execution.reasons.length === 0 && validation === 'valid'
            ? EXIT_OK
            : EXIT_INCOMPLETE,
      };
    } finally {
      await provider.dispose();
    }
  }

  const { estimateUsd, basis: estimateBasis } = worstCaseCallEstimate(config);
  const rows: CollectedCaseRow[] = [];
  const artifacts: CollectedArtifactRecord[] = [];
  let spentKnownUsd = 0;
  let completedMembers = 0;
  for (const member of members) {
    // Conservative stop: schedule another member only while the accumulated
    // known cost still leaves the worst-case one-call estimate strictly below
    // the approved ceiling, so one more worst-case call can never cross it.
    if (spentKnownUsd + estimateUsd >= BUDGET_CAP_USD) {
      throw failWith(
        'BENCHMARK_BUDGET_STOP',
        `accumulated known cost $${spentKnownUsd.toFixed(4)} plus the worst-case one-call ` +
          `estimate $${estimateUsd.toFixed(4)} would reach the $${BUDGET_CAP_USD.toFixed(2)} ` +
          `approved ceiling before scheduling member ${member.index} (${member.role} ` +
          `${member.selector}); ${completedMembers} member(s) completed, ` +
          `${artifacts.length} collection artifact(s) written`,
      );
    }
    const collected = await collectMember(
      deps,
      config,
      member,
      {
        provenance,
        approval,
        thresholds,
        baseline,
        groundTruth: groundTruth.groundTruth,
        cases,
        bundles: bundles.bundles,
      },
      outDir,
    );
    rows.push(...collected.rows);
    artifacts.push(collected.artifact);
    spentKnownUsd += collected.spentKnownUsd;
    completedMembers += 1;
  }

  const adjudicationNeeded = rows
    .filter((row) => row.outputDigest !== null)
    .map((row) => ({
      memberIndex: row.memberIndex,
      role: row.role,
      selector: row.selector,
      caseId: row.caseId,
      outputDigest: row.outputDigest,
    }));
  const allCollected = rows.every(
    (row) =>
      row.status === 'completed' &&
      row.outputDigest !== null &&
      row.validation === 'valid',
  );
  return {
    result: {
      mode,
      providerKind: config.provider.kind,
      authorizedRealExecution: authorized,
      approvedBy: gate.approvedBy,
      approvedAtIso: gate.approvedAtIso,
      datasetCommit: bundles.datasetCommit,
      datasetCommitBasis: bundles.datasetCommitBasis,
      matrix: {
        size: members.length,
        fullSize: matrix.length,
        members: members.map((member) => ({
          index: member.index,
          role: member.role,
          selector: member.selector,
        })),
      },
      probe,
      budget: {
        capUsd: BUDGET_CAP_USD,
        worstCaseCallUsd: estimateUsd,
        estimateBasis,
        spentKnownUsd,
        stopped: false,
      },
      outDir,
      baseline: {
        performedBy: baseline.performedBy,
        performedAtIso: baseline.performedAtIso,
      },
      artifacts,
      cases: rows,
      adjudicationNeeded,
      totals: {
        collectedCases: rows.length,
        completedCases: rows.filter((row) => row.status === 'completed').length,
        costKnownUsd: spentKnownUsd,
        costUnknownCases: rows.filter((row) => row.costUnknown).length,
      },
      limitations: [
        'Collection artifacts are private-unredacted model output; never commit, publish, or upload them.',
        ...(loadedBaseline === null
          ? [
              'The baseline is a sentinel: no accepted manual baseline exists, so reports built from this ' +
                'collection cannot pass the benchmark gate until a real measured baseline and manual ' +
                'adjudication exist.',
            ]
          : [
              'The baseline was loaded from --baseline; its performedBy, performedAtIso and method ' +
                'are caller-supplied and unauthenticated, and the metric values cannot be verified here.',
            ]),
        'Reviewer decision attestation is not implemented; the unattended gate stays closed regardless.',
        "Summary statuses reflect provider completion and output validation; the runner's measured " +
          'case verdicts are produced at finalization (finalizeBenchmark) after manual adjudication ' +
          'bound to each output digest.',
        ...(probe === null
          ? ['The fake provider spawns no worker; no sandbox probe ran.']
          : []),
        ...(mode === 'smoke'
          ? [
              'Smoke mode runs only matrix member 0 (primary extractor selector).',
            ]
          : []),
      ],
    },
    exitCode: allCollected ? EXIT_OK : EXIT_INCOMPLETE,
  };
}
