// Review engine configuration loading and strict validation (plan 06).
//
// Defaults documented here:
//   - When `path` is omitted, `loadConfig` uses the value of the
//     INSIGHTS_REVIEW_CONFIG environment variable, falling back to
//     `<cwd>/insights-review.config.json`.
//   - Relative paths in the file are preserved as written; commands resolve
//     them against the process cwd. The config file itself is never rewritten.
//   - Model selectors are explicit `provider/model` strings, optionally with
//     an explicit effort. `:auto` is refused: it schedules an auxiliary judge
//     request outside the bounded main-loop dispatch hook.
//     nested model paths and an SDK effort suffix. Ordered `fallbacks` are
//     optional; no magic model keywords or credential fields exist.
//     Provider authentication comes from the environment or OMP's auth storage.
//   - `benchmarkGate` is required: null (no unattended bulk runs) or a complete
//     operator approval whose benchmark report digest is re-verified at run
//     gate time.
//
// Validation is deliberately closed: unknown fields, credential-looking
// fields, unsafe dataset-relative paths and out-of-range limits are rejected
// rather than ignored.

import { readFileSync } from 'node:fs';
import { join } from 'node:path';
import {
  assertAndroidPackageName,
  assertDatasetRelativePath,
  assertSafeRootPath,
  assertSha256Hex,
  isPlainObject,
} from './paths';
import type {
  ModelSelector,
  ProviderLimitsConfig,
  ReviewConfig,
} from './types';

export const DEFAULT_CONFIG_FILENAME = 'insights-review.config.json';
export const CONFIG_ENV_VAR = 'INSIGHTS_REVIEW_CONFIG';

/** Exported so operators can see the documented fallback shape used by tests/tooling. */
export const DEFAULT_LIMITS: ProviderLimitsConfig = {
  concurrency: 2,
  maxTasksPerRun: 10,
  maxRequestsPerAttempt: 8,
  maxToolCallsPerAttempt: 16,
  maxInputTokensPerRequest: 60_000,
  maxOutputTokensPerRequest: 8_000,
  maxCostUsdPerRun: null,
  maxRetriesPerTask: 1,
  wallTimeMsPerRun: 3_600_000,
  wallTimeMsPerAttempt: 300_000,
  reviewSampling: { rate: 0.1, seed: 'insights-review-v1' },
};

const CREDENTIAL_ANYWHERE =
  /apikey|api[_-]?key|client[_-]?secret|private[_-]?key|password|passwd|credential|authorization|bearer/i;
const CREDENTIAL_EXACT = /(?:^|[._-])(?:token|secret|auth|headers)(?:$|[._-])/i;
const SELECTOR =
  /^[A-Za-z0-9][A-Za-z0-9._@-]*\/[A-Za-z0-9][A-Za-z0-9._@-]*(?:\/[A-Za-z0-9][A-Za-z0-9._@-]*)*(?::(?:off|minimal|min|low|medium|med|high|xhigh|xhi|max|ma))?$/;
const ISO_TIMESTAMP =
  /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?(?:Z|[+-]\d{2}:\d{2})$/;

function fail(message: string): never {
  throw new Error(`Invalid review config: ${message}`);
}

/** Reject credential-shaped fields anywhere before shape validation. */
export function assertNoCredentialFields(
  value: unknown,
  trail = 'config',
): void {
  if (Array.isArray(value)) {
    value.forEach((item, index) =>
      assertNoCredentialFields(item, `${trail}[${index}]`),
    );
    return;
  }
  if (!isPlainObject(value)) return;
  for (const [key, child] of Object.entries(value)) {
    if (CREDENTIAL_ANYWHERE.test(key) || CREDENTIAL_EXACT.test(key)) {
      fail(
        `${trail}.${key} looks like a credential; auth comes from the environment or OMP auth storage`,
      );
    }
    assertNoCredentialFields(child, `${trail}.${key}`);
  }
}

function exactKeys(
  value: Record<string, unknown>,
  required: string[],
  optional: string[],
  label: string,
): void {
  const allowed = new Set([...required, ...optional]);
  for (const key of Object.keys(value)) {
    if (!allowed.has(key)) fail(`${label} has unknown field '${key}'`);
  }
  for (const key of required) {
    if (!Object.hasOwn(value, key)) fail(`${label}.${key} is required`);
  }
}

function nonEmptyString(
  value: unknown,
  label: string,
  maxLength = 512,
): string {
  if (
    typeof value !== 'string' ||
    value.length === 0 ||
    value.length > maxLength
  ) {
    fail(
      `${label} must be a non-empty string of at most ${maxLength} characters`,
    );
  }
  if (!value.isWellFormed()) fail(`${label} must be well-formed UTF-16`);
  return value;
}

function integerInRange(
  value: unknown,
  label: string,
  minimum: number,
  maximum = Number.MAX_SAFE_INTEGER,
): number {
  if (typeof value !== 'number' || !Number.isSafeInteger(value)) {
    fail(`${label} must be an integer`);
  }
  if (value < minimum || value > maximum) {
    fail(`${label} must be between ${minimum} and ${maximum}`);
  }
  return value;
}

function selector(value: unknown, label: string): ModelSelector {
  if (!isPlainObject(value)) fail(`${label} must be an object`);
  exactKeys(value, ['selector'], ['fallbacks'], label);
  const primary = nonEmptyString(value.selector, `${label}.selector`, 256);
  if (!SELECTOR.test(primary)) {
    fail(
      `${label}.selector must be explicit provider/model syntax: ${primary}`,
    );
  }
  if (!Object.hasOwn(value, 'fallbacks')) return { selector: primary };
  if (!Array.isArray(value.fallbacks) || value.fallbacks.length === 0) {
    fail(`${label}.fallbacks must be a non-empty array`);
  }
  const seen = new Set([primary]);
  const fallbacks = Array.from(value.fallbacks, (entry, index) => {
    const entryLabel = `${label}.fallbacks[${index}]`;
    const fallback = nonEmptyString(entry, entryLabel, 256);
    if (!SELECTOR.test(fallback)) {
      fail(`${entryLabel} must be explicit provider/model syntax: ${fallback}`);
    }
    if (seen.has(fallback)) {
      fail(`${entryLabel} must differ from the primary and other fallbacks`);
    }
    seen.add(fallback);
    return fallback;
  });
  return { selector: primary, fallbacks };
}

function validateLimits(value: unknown): ProviderLimitsConfig {
  if (!isPlainObject(value)) fail('limits must be an object');
  exactKeys(
    value,
    [
      'concurrency',
      'maxTasksPerRun',
      'maxRequestsPerAttempt',
      'maxToolCallsPerAttempt',
      'maxInputTokensPerRequest',
      'maxOutputTokensPerRequest',
      'maxCostUsdPerRun',
      'maxRetriesPerTask',
      'wallTimeMsPerRun',
      'wallTimeMsPerAttempt',
      'reviewSampling',
    ],
    [],
    'limits',
  );
  const maxCost = value.maxCostUsdPerRun;
  let maxCostUsdPerRun: number | null = null;
  if (maxCost !== null) {
    if (
      typeof maxCost !== 'number' ||
      !Number.isFinite(maxCost) ||
      maxCost <= 0
    ) {
      fail(
        'limits.maxCostUsdPerRun must be null (unknown pricing) or a positive finite number',
      );
    }
    maxCostUsdPerRun = maxCost;
  }
  const sampling = value.reviewSampling;
  if (!isPlainObject(sampling)) fail('limits.reviewSampling must be an object');
  exactKeys(sampling, ['rate', 'seed'], [], 'limits.reviewSampling');
  const rate = sampling.rate;
  if (
    typeof rate !== 'number' ||
    !Number.isFinite(rate) ||
    rate < 0 ||
    rate > 1
  ) {
    fail('limits.reviewSampling.rate must be between 0 and 1');
  }
  const seed = nonEmptyString(sampling.seed, 'limits.reviewSampling.seed', 256);
  return {
    concurrency: integerInRange(value.concurrency, 'limits.concurrency', 1, 4),
    maxTasksPerRun: integerInRange(
      value.maxTasksPerRun,
      'limits.maxTasksPerRun',
      1,
    ),
    maxRequestsPerAttempt: integerInRange(
      value.maxRequestsPerAttempt,
      'limits.maxRequestsPerAttempt',
      1,
    ),
    maxToolCallsPerAttempt: integerInRange(
      value.maxToolCallsPerAttempt,
      'limits.maxToolCallsPerAttempt',
      0,
    ),
    maxInputTokensPerRequest: integerInRange(
      value.maxInputTokensPerRequest,
      'limits.maxInputTokensPerRequest',
      1,
    ),
    maxOutputTokensPerRequest: integerInRange(
      value.maxOutputTokensPerRequest,
      'limits.maxOutputTokensPerRequest',
      1,
    ),
    maxCostUsdPerRun,
    maxRetriesPerTask: integerInRange(
      value.maxRetriesPerTask,
      'limits.maxRetriesPerTask',
      0,
      3,
    ),
    wallTimeMsPerRun: integerInRange(
      value.wallTimeMsPerRun,
      'limits.wallTimeMsPerRun',
      1,
    ),
    wallTimeMsPerAttempt: integerInRange(
      value.wallTimeMsPerAttempt,
      'limits.wallTimeMsPerAttempt',
      1,
    ),
    reviewSampling: { rate, seed },
  };
}

/**
 * Benchmark gate (plan 08): null disables unattended bulk runs. A full object
 * is an operator approval bound to the exact benchmark report bytes; the
 * report path must stay a safe root path and the digest must be 64 lowercase
 * hex characters. Presence alone is not trusted: the run gate re-hashes the
 * report file at check time.
 *
 * `waivedSelectors` is optional and may be empty. Each entry names a selector
 * that is temporarily unbenchmarkable plus a short reason; selectors must be
 * explicit provider/model syntax, unique, and reasons must stay within 200
 * characters. Whether a waiver is legitimate for the configured chains is a
 * run-gate decision, not a config-shape one.
 */
function validateBenchmarkGate(value: unknown): ReviewConfig['benchmarkGate'] {
  if (value === null) return null;
  if (!isPlainObject(value)) {
    fail('benchmarkGate must be null or a complete object');
  }
  exactKeys(
    value,
    ['approvedBy', 'approvedAtIso', 'benchmarkReportPath', 'benchmarkDigest'],
    ['waivedSelectors'],
    'benchmarkGate',
  );
  const approvedAtIso = nonEmptyString(
    value.approvedAtIso,
    'benchmarkGate.approvedAtIso',
    64,
  );
  if (
    !ISO_TIMESTAMP.test(approvedAtIso) ||
    !Number.isFinite(Date.parse(approvedAtIso))
  ) {
    fail('benchmarkGate.approvedAtIso must be an ISO 8601 timestamp');
  }
  const gate: NonNullable<ReviewConfig['benchmarkGate']> = {
    approvedBy: nonEmptyString(value.approvedBy, 'benchmarkGate.approvedBy'),
    approvedAtIso,
    benchmarkReportPath: assertSafeRootPath(
      value.benchmarkReportPath,
      'benchmarkGate.benchmarkReportPath',
    ),
    benchmarkDigest: assertSha256Hex(
      value.benchmarkDigest,
      'benchmarkGate.benchmarkDigest',
    ),
  };
  if (Object.hasOwn(value, 'waivedSelectors')) {
    gate.waivedSelectors = validateWaivedSelectors(value.waivedSelectors);
  }
  return gate;
}

/**
 * Waived selectors are shape-checked here and re-checked for legitimacy at
 * gate time (each waiver must name a selector in exactly one configured
 * chain). An empty array is accepted and waives nothing.
 */
function validateWaivedSelectors(
  value: unknown,
): Array<{ selector: string; reason: string }> {
  if (!Array.isArray(value)) {
    fail('benchmarkGate.waivedSelectors must be an array');
  }
  const seen = new Set<string>();
  return value.map((entry, index) => {
    const label = `benchmarkGate.waivedSelectors[${index}]`;
    if (!isPlainObject(entry)) fail(`${label} must be an object`);
    exactKeys(entry, ['selector', 'reason'], [], label);
    const waivedSelector = nonEmptyString(
      entry.selector,
      `${label}.selector`,
      256,
    );
    if (!SELECTOR.test(waivedSelector)) {
      fail(
        `${label}.selector must be explicit provider/model syntax: ${waivedSelector}`,
      );
    }
    if (seen.has(waivedSelector)) {
      fail(`${label}.selector duplicates ${waivedSelector}`);
    }
    seen.add(waivedSelector);
    const reason = nonEmptyString(entry.reason, `${label}.reason`, 200);
    if (reason.trim().length === 0) fail(`${label}.reason must not be blank`);
    return { selector: waivedSelector, reason };
  });
}

function validateAllowedPaths(value: unknown): string[] {
  if (!Array.isArray(value)) fail('apply.allowedPaths must be an array');
  const seen = new Set<string>();
  return value.map((entry, index) => {
    const label = `apply.allowedPaths[${index}]`;
    const path = assertDatasetRelativePath(entry, label);
    if (!path.endsWith('.json'))
      fail(`${label} must name a JSON file: ${path}`);
    if (path.includes('*') || path.includes('?'))
      fail(`${label} must be an exact path: ${path}`);
    if (path.startsWith('apps/')) {
      assertAndroidPackageName(
        path.split('/')[1],
        `${label} package directory`,
      );
    }
    if (seen.has(path)) fail(`${label} duplicates ${path}`);
    seen.add(path);
    return path;
  });
}

/**
 * Validate an already-parsed config object. Exported for tests and for the
 * `status`/`apply` commands that may accept a caller-supplied object.
 */
export function validateConfig(input: unknown): ReviewConfig {
  assertNoCredentialFields(input);
  if (!isPlainObject(input)) fail('config must be a JSON object');
  exactKeys(
    input,
    [
      'schemaVersion',
      'datasetPath',
      'manifestPath',
      'storagePath',
      'provider',
      'limits',
      'benchmarkGate',
      'apply',
    ],
    ['artifacts'],
    'config',
  );
  if (input.schemaVersion !== 1) fail('schemaVersion must be 1');

  const datasetPath = assertSafeRootPath(input.datasetPath, 'datasetPath');
  const manifestPath = assertSafeRootPath(input.manifestPath, 'manifestPath');
  const storagePath = assertSafeRootPath(input.storagePath, 'storagePath');

  if (!isPlainObject(input.provider)) fail('provider must be an object');
  const provider = input.provider;
  exactKeys(provider, ['kind', 'roles', 'workDir'], [], 'provider');
  const kind = provider.kind;
  if (kind !== 'fake' && kind !== 'omp') {
    fail("provider.kind must be 'fake' or 'omp'");
  }
  const workDir = assertSafeRootPath(provider.workDir, 'provider.workDir');
  if (!isPlainObject(provider.roles)) fail('provider.roles must be an object');
  const roles = provider.roles;
  exactKeys(roles, ['extractor', 'analyst', 'reviewer'], [], 'provider.roles');

  let artifacts: ReviewConfig['artifacts'] = null;
  if (input.artifacts !== undefined && input.artifacts !== null) {
    if (!isPlainObject(input.artifacts)) fail('artifacts must be an object');
    exactKeys(input.artifacts, ['evidencePath'], [], 'artifacts');
    artifacts = {
      evidencePath: assertSafeRootPath(
        input.artifacts.evidencePath,
        'artifacts.evidencePath',
      ),
    };
  }

  if (!isPlainObject(input.apply)) fail('apply must be an object');
  const apply = input.apply;
  exactKeys(apply, ['allowedPaths'], [], 'apply');
  const allowedPaths = validateAllowedPaths(apply.allowedPaths);

  return {
    schemaVersion: 1,
    datasetPath,
    manifestPath,
    storagePath,
    provider: {
      kind,
      roles: {
        extractor: selector(roles.extractor, 'provider.roles.extractor'),
        analyst: selector(roles.analyst, 'provider.roles.analyst'),
        reviewer: selector(roles.reviewer, 'provider.roles.reviewer'),
      },
      workDir,
    },
    limits: validateLimits(input.limits),
    artifacts,
    benchmarkGate: validateBenchmarkGate(input.benchmarkGate),
    apply: { allowedPaths },
  };
}

/** Resolve the config file path using the documented default chain. */
export function resolveConfigPath(path?: string): string {
  if (path !== undefined) {
    if (path.length === 0) fail('config path must not be empty');
    return path;
  }
  const fromEnv = process.env[CONFIG_ENV_VAR];
  return fromEnv && fromEnv.length > 0
    ? fromEnv
    : join(process.cwd(), DEFAULT_CONFIG_FILENAME);
}

/**
 * Load and validate the review config. Any read/parse/shape problem throws;
 * callers translate it to EXIT_FAILURE with the message on stderr.
 */
export function loadConfig(path?: string): ReviewConfig {
  const file = resolveConfigPath(path);
  let text: string;
  try {
    text = readFileSync(file, 'utf8');
  } catch (error) {
    throw new Error(
      `Cannot read review config ${file}: ${(error as Error).message}`,
    );
  }
  let parsed: unknown;
  try {
    parsed = JSON.parse(text);
  } catch (error) {
    throw new Error(
      `Invalid review config JSON in ${file}: ${(error as Error).message}`,
    );
  }
  try {
    return validateConfig(parsed);
  } catch (error) {
    throw new Error(`${(error as Error).message} (${file})`);
  }
}
