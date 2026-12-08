import { describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import {
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  statSync,
  realpathSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { BENCHMARK_CASES, BENCHMARK_CASE_IDS } from './benchmark';
import type { BenchmarkReport } from './benchmark';
import {
  MAX_BENCHMARK_COLLECTION_BYTES,
  collectionInputDigest,
  finalizeBenchmark,
  isPrivateBenchmarkAttestationBundle,
} from './benchmark-runner';
import type {
  BenchmarkAdjudication,
  BenchmarkRunInput,
} from './benchmark-runner';
import { dispatch } from './cli';
import { manifestSliceRanges } from './commands/benchmark';
import {
  DEFAULT_PROMPT_POLICY_DIGEST,
  DEFAULT_SCHEMA_POLICY_DIGEST,
} from './commands/shared';
import type { CommandDeps } from './commands/shared';
import { sha256Hex } from './paths';
import { createFakeProvider } from './provider/fake';
import { canonicalJson } from './publisher';
import type { SandboxProbeReport } from './sandbox-probe';
import type {
  DiscoveryRequest,
  DiscoveryResult,
  EvidencePacket,
  OutputValidator,
  PlannedTask,
  ProviderJobRequest,
  ProviderJobResult,
  ReviewConfig,
  ReviewProvider,
  ReviewStorage,
  RunReport,
  TaskClassification,
  TaskState,
} from './types';

const FIXED_NOW = 1_700_000_000_000;

interface Captured {
  io: { out(text: string): void; err(text: string): void };
  out: string[];
  err: string[];
}

function capture(): Captured {
  const out: string[] = [];
  const err: string[] = [];
  return {
    out,
    err,
    io: { out: (text) => out.push(text), err: (text) => err.push(text) },
  };
}

function tempRoot(): string {
  return mkdtempSync(join(tmpdir(), 'insights-review-cli-'));
}

function configFor(root: string): ReviewConfig {
  return {
    schemaVersion: 1,
    datasetPath: join(root, 'insights'),
    manifestPath: join(root, 'insights/historical/backfill-manifest.json'),
    storagePath: join(root, 'state/review.sqlite'),
    provider: {
      kind: 'fake',
      roles: {
        extractor: { selector: 'test/extractor' },
        analyst: { selector: 'test/analyst' },
        reviewer: { selector: 'test/reviewer' },
      },
      workDir: join(root, 'work'),
    },
    limits: {
      concurrency: 2,
      maxTasksPerRun: 4,
      maxRequestsPerAttempt: 2,
      maxToolCallsPerAttempt: 2,
      maxInputTokensPerRequest: 1000,
      maxOutputTokensPerRequest: 500,
      maxCostUsdPerRun: null,
      maxRetriesPerTask: 1,
      wallTimeMsPerRun: 10_000,
      wallTimeMsPerAttempt: 1_000,
      reviewSampling: { rate: 0, seed: 'test-seed' },
    },
    benchmarkGate: null,
    apply: { allowedPaths: [] },
  };
}

const BENCHMARK_COMMIT = 'a'.repeat(40);
const BENCHMARK_HASH = 'b'.repeat(64);
const BENCHMARK_APPROVED_AT = '2026-01-02T03:04:05Z';
const BENCHMARK_APPROVED_SELECTORS = [
  'test/extractor',
  'test/analyst',
  'test/reviewer',
];

const ORDERED_ROLE_SELECTORS = {
  extractor: {
    selector: 'test/extractor',
    fallbacks: [
      'provider/family/extractor-one:high',
      'provider/family/extractor-two:medium',
      'provider/family/extractor-three:high',
      'provider/family/extractor-four:medium',
    ],
  },
  analyst: {
    selector: 'test/analyst',
    fallbacks: [
      'provider/family/analyst-one:high',
      'provider/family/analyst-two:medium',
      'provider/family/analyst-three:high',
    ],
  },
  reviewer: {
    selector: 'test/reviewer',
    fallbacks: ['provider/family/reviewer-one:medium'],
  },
};

/**
 * Synthetic plan-08 report for command-wiring tests only. It is deliberately a
 * fake fixture: no real benchmark result is asserted anywhere in this repo.
 */
function benchmarkReportFixture(): BenchmarkReport {
  const evidence = BENCHMARK_CASES.flatMap((spec) =>
    spec.requiredEvidence.map(
      (requirement): BenchmarkReport['evidence'][number] => ({
        id: requirement.id,
        kind: requirement.kind,
        commit: BENCHMARK_COMMIT,
        path: requirement.path,
        lineRange: { start: 1, end: 5 },
        sha256: BENCHMARK_HASH,
      }),
    ),
  );
  const caseThresholds = Object.fromEntries(
    BENCHMARK_CASES.map((spec) => [
      spec.id,
      {
        minAccuracy: 0.8,
        minAccuracyDeltaVsBaseline: 0,
        maxTotalTokens: 200,
        maxTimeMs: 2000,
        maxFailures: 0,
      },
    ]),
  ) as unknown as BenchmarkReport['thresholds']['cases'];
  return {
    schemaVersion: 1,
    kind: 'insights-review-benchmark',
    provenance: {
      harnessId: 'insights-review-benchmark',
      harnessVersion: 1,
      datasetCommit: BENCHMARK_COMMIT,
      promptPolicyDigest: DEFAULT_PROMPT_POLICY_DIGEST,
      schemaPolicyDigest: DEFAULT_SCHEMA_POLICY_DIGEST,
      providerKind: 'fake',
      generatedAtIso: BENCHMARK_APPROVED_AT,
    },
    approval: {
      approvedBy: 'release-ops',
      approvedAtIso: BENCHMARK_APPROVED_AT,
      approvedCaseIds: BENCHMARK_CASES.map((spec) => spec.id),
      approvedSelectors: [...BENCHMARK_APPROVED_SELECTORS],
    },
    thresholds: {
      maxFailureRate: 0,
      maxTotalTokens: 1000,
      maxTimeMs: 10_000,
      cases: caseThresholds,
    },
    baseline: {
      performedBy: 'release-ops',
      performedAtIso: BENCHMARK_APPROVED_AT,
      method: 'Manual review of the same pinned evidence.',
      cases: BENCHMARK_CASES.map(
        (spec): BenchmarkReport['baseline']['cases'][number] => ({
          caseId: spec.id,
          accuracy: 0.8,
          totalTokens: 200,
          timeMs: 3000,
          failures: 0,
          attempts: 1,
        }),
      ),
    },
    cases: BENCHMARK_CASES.map(
      (spec, index): BenchmarkReport['cases'][number] => ({
        caseId: spec.id,
        packageScope: spec.packages.map((pkg) => ({
          packageName: pkg.packageName,
          versions: [...pkg.versions],
        })),
        evidenceIds: spec.requiredEvidence.map((requirement) => requirement.id),
        resolved: {
          providerKind: 'fake',
          role:
            (['extractor', 'analyst', 'reviewer'] as const)[index] ?? 'analyst',
          selector:
            BENCHMARK_APPROVED_SELECTORS[
              index % BENCHMARK_APPROVED_SELECTORS.length
            ] ?? 'test/analyst',
          modelId: 'fake/deterministic-1',
          usedFallback: false,
        },
        metrics: {
          accuracy: 0.9,
          inputTokens: 100,
          outputTokens: 50,
          totalTokens: 150,
          timeMs: 1000,
          failures: 0,
          attempts: 1,
        },
        status: 'passed',
        failureReasons: [],
      }),
    ),
    evidence,
    verdict: 'passed',
  };
}

function writeBenchmarkGate(root: string, contents: string): ReviewConfig {
  const config = configFor(root);
  const reportPath = join(root, 'benchmark-report.json');
  writeFileSync(reportPath, contents);
  config.benchmarkGate = {
    approvedBy: 'release-ops',
    approvedAtIso: BENCHMARK_APPROVED_AT,
    benchmarkReportPath: reportPath,
    benchmarkDigest: sha256Hex(contents),
  };
  return config;
}

function withBenchmarkGate(
  root: string,
  mutate?: (report: BenchmarkReport) => void,
): ReviewConfig {
  const report = benchmarkReportFixture();
  mutate?.(report);
  return writeBenchmarkGate(root, `${JSON.stringify(report, null, 2)}\n`);
}

function plannedTask(packageName: string, suffix: string): PlannedTask {
  const key = `tk-${suffix.repeat(32).slice(0, 32)}`;
  return {
    identity: {
      packageName,
      version: '1.0.0',
      variant: null,
      reviewType: 'observation',
      classification: 'baseline',
      targetId: `bf-${packageName.replace(/\./g, '-')}-1.0.0`,
      predecessorTargetId: null,
      evidenceDigests: ['a'.repeat(64)],
      methodologyVersion: '1',
      registrySubsetDigest: 'b'.repeat(64),
      promptPolicyDigest: 'c'.repeat(64),
      schemaPolicyDigest: 'd'.repeat(64),
    },
    taskKey: {
      key,
      slug: `observation-${packageName}-1-0-0-${key.slice(3, 11)}`,
    },
    dependencyKeys: [],
    unresolvedReasons: [],
    inputs: [],
  };
}

function emptyReport(overrides: Partial<RunReport> = {}): RunReport {
  return {
    runId: 1,
    dryRun: false,
    dispatched: 0,
    accepted: 0,
    rejected: 0,
    failed: 0,
    blocked: 0,
    retried: 0,
    reviewsRequired: 0,
    budget: { reserved: 0, measured: 0, cap: null, costUnknown: false },
    wallTimeMs: 0,
    events: [],
    ...overrides,
  };
}

class FakeStorage implements ReviewStorage {
  readonly tasks = new Map<
    string,
    { taskKey: string; state: TaskState; priority: number }
  >();
  runs = 0;
  closed = false;
  summaryCalls = 0;

  constructor(
    seed: Array<{ taskKey: string; state: TaskState; priority?: number }> = [],
  ) {
    for (const task of seed)
      this.tasks.set(task.taskKey, { ...task, priority: task.priority ?? 0 });
  }

  migrate(): void {}

  registerTarget(_target: {
    packageName: string;
    version: string;
    variant: string | null;
    classification: TaskClassification;
    targetId: string;
  }): void {}

  upsertTask(task: PlannedTask, state: TaskState): void {
    this.tasks.set(task.taskKey.key, {
      taskKey: task.taskKey.key,
      state,
      priority: 0,
    });
  }

  getTask(taskKey: string) {
    return this.tasks.get(taskKey) ?? null;
  }

  listTasks(state: TaskState | 'all') {
    return [...this.tasks.values()]
      .filter((task) => state === 'all' || task.state === state)
      .sort((a, b) => a.taskKey.localeCompare(b.taskKey));
  }

  claimNext(): null {
    return null;
  }

  heartbeat(): boolean {
    return true;
  }

  expireLeases(): number[] {
    return [];
  }

  persistResult() {
    return { persisted: true, reason: null };
  }

  recordReview(): void {}

  getAcceptedModels() {
    return {};
  }

  beginRun(): number {
    this.runs += 1;
    return this.runs;
  }

  endRun(): void {}

  reserveBudget(): void {}

  reconcileBudget(): void {}

  budgetState() {
    return { reserved: 0, measured: 0, cap: null, exhausted: false };
  }

  summary() {
    this.summaryCalls += 1;
    const counts: Record<TaskState, number> = {
      pending: 0,
      leased: 0,
      blocked: 0,
      'completed-accepted': 0,
      'completed-rejected': 0,
      failed: 0,
    };
    for (const task of this.tasks.values()) counts[task.state] += 1;
    return {
      tasks: counts,
      attempts: { total: 0, active: 0, completed: 0, aborted: 0, expired: 0 },
      usage: {
        totalTokens: 0,
        requests: 0,
        costUsd: null,
        costUnknownCount: 0,
      },
      reviews: { accept: 0, reject: 0, defer: 0 },
      runs: this.runs,
    };
  }

  exportLedger(): unknown {
    return { tasks: this.listTasks('all'), runs: this.runs };
  }

  close(): void {
    this.closed = true;
  }
}

function fakeDiscovery(tasks: PlannedTask[]): DiscoveryResult {
  return {
    tasks,
    diagnostics: [{ code: 'TEST', detail: 'synthetic' }],
    skipped: [{ targetId: 'bf-skipped', reason: 'up to date' }],
  };
}

const validOutput: OutputValidator = () => ({
  status: 'valid',
  output: null,
  reasons: [],
});
const packetBuilder = async (): Promise<EvidencePacket> => {
  throw new Error('packet builder must not run in command wiring tests');
};

interface OverrideOptions {
  config?: ReviewConfig;
  storage?: FakeStorage;
  discovery?: DiscoveryResult;
  controller?: CommandDeps['runController'];
  provider?: ReviewProvider;
  createFakeProvider?: CommandDeps['createFakeProvider'];
  createOmpProvider?: CommandDeps['createOmpProvider'];
  createOmpBenchmarkProvider?: CommandDeps['createOmpBenchmarkProvider'];
  createAttendedBrokerProvider?: CommandDeps['createAttendedBrokerProvider'];
  runWorkerProfileProbe?: CommandDeps['runWorkerProfileProbe'];
}

function overrides(
  root: string,
  options: OverrideOptions = {},
): Partial<CommandDeps> & Captured {
  const captured = capture();
  const config = options.config ?? configFor(root);
  const storage = options.storage ?? new FakeStorage();
  return {
    ...captured,
    io: captured.io,
    loadConfig: () => config,
    createStorage: () => storage,
    discover: () => options.discovery ?? fakeDiscovery([]),
    runController: options.controller ?? (async () => emptyReport()),
    buildPacket: packetBuilder,
    validateOutput: validOutput,
    nowMs: () => FIXED_NOW,
    createFakeProvider:
      options.createFakeProvider ?? (() => options.provider ?? fakeProvider()),
    createOmpProvider:
      options.createOmpProvider ??
      (async () => options.provider ?? fakeProvider()),
    // Absent seams stay absent so resolveDeps keeps its production wiring for
    // the benchmark command; tests inject fakes explicitly.
    ...(options.createOmpBenchmarkProvider === undefined
      ? {}
      : { createOmpBenchmarkProvider: options.createOmpBenchmarkProvider }),
    ...(options.createAttendedBrokerProvider === undefined
      ? {}
      : { createAttendedBrokerProvider: options.createAttendedBrokerProvider }),
    ...(options.runWorkerProfileProbe === undefined
      ? {}
      : { runWorkerProfileProbe: options.runWorkerProfileProbe }),
  };
}

function fakeProvider(): ReviewProvider & { disposed: boolean; calls: number } {
  const provider = {
    kind: 'fake' as const,
    disposed: false,
    calls: 0,
    async run(_request: ProviderJobRequest): Promise<ProviderJobResult> {
      provider.calls += 1;
      throw new Error('fake provider is not expected to run in these tests');
    },
    async dispose(): Promise<void> {
      provider.disposed = true;
    },
  };
  return provider;
}

interface CliResultShape {
  taskCount?: number;
  tasks?: Array<{ state?: string; identity?: { packageName: string } }>;
  counts?: { tasks: number; diagnostics: number; skipped: number };
  taskState?: { taskKey: string; state: string; priority: number } | null;
  ledger?: { runs: number };
  dryRun?: boolean;
  providerCalls?: number;
  applied?: string[];
  draft?: boolean;
  publishable?: boolean;
  sha256?: string;
  base?: string;
  head?: string;
  count?: number;
  changes?: Array<{ change: string; hunk: string }>;
  runSummary?: { tasks: Record<string, number> };
}

interface CliOutput {
  command: string;
  ok: boolean;
  result: CliResultShape;
}

interface CliError {
  command: string;
  ok: boolean;
  error: { kind: string; message: string };
}

function parseSingleJson(lines: string[]): CliOutput {
  expect(lines).toHaveLength(1);
  return JSON.parse(lines[0]!) as CliOutput;
}

function parseError(lines: string[]): CliError {
  expect(lines).toHaveLength(1);
  return JSON.parse(lines[0]!) as CliError;
}

async function run(
  root: string,
  argv: string[],
  options: OverrideOptions = {},
) {
  const deps = overrides(root, options);
  const code = await dispatch(argv, deps);
  return { code, ...deps };
}

function writeApplyResults(root: string, documents: unknown[]): string {
  const path = join(root, 'apply-results.json');
  writeFileSync(path, JSON.stringify({ schemaVersion: 1, documents }));
  return path;
}

function git(cwd: string, args: string[]): string {
  const result = spawnSync('git', args, { cwd, encoding: 'utf8' });
  if (result.status !== 0)
    throw new Error(`git ${args.join(' ')} failed: ${result.stderr}`);
  return (result.stdout ?? '').trim();
}

describe('CLI dispatch contract', () => {
  test('help goes to stderr with exit 0 and no stdout', async () => {
    const deps = overrides(tempRoot());
    const code = await dispatch(['--help'], deps);
    expect(code).toBe(0);
    expect(deps.out).toEqual([]);
    expect(deps.err.join('\n')).toContain('discover');
    expect(deps.err.join('\n')).toContain('publish');
  });

  test('unknown commands and options are usage errors with JSON on stderr', async () => {
    const root = tempRoot();
    const unknown = await run(root, ['nope']);
    expect(unknown.code).toBe(2);
    expect(unknown.out).toEqual([]);
    expect(parseError(unknown.err).error.kind).toBe('usage');

    const badOption = await run(root, ['discover', '--bogus', 'x']);
    expect(badOption.code).toBe(2);
    expect(parseError(badOption.err).error.message).toContain('unknown option');

    const missingValue = await run(root, ['discover', '--dataset']);
    expect(missingValue.code).toBe(2);

    const duplicate = await run(root, [
      'status',
      '--state',
      'all',
      '--state',
      'failed',
    ]);
    expect(duplicate.code).toBe(2);
  });

  test('command-specific help does not load config', async () => {
    const root = tempRoot();
    const deps = overrides(root, {
      config: configFor(root),
    });
    const code = await dispatch(['publish', '--help'], deps);
    expect(code).toBe(0);
    expect(deps.out).toEqual([]);
    expect(deps.err.join('\n')).toContain('--draft');
  });
});

describe('discover, status and results', () => {
  test('discover returns tasks, diagnostics and skips without a provider', async () => {
    const root = tempRoot();
    const task = plannedTask('com.example.app', 'a');
    let seen: DiscoveryRequest | undefined;
    const config = configFor(root);
    config.provider.roles = structuredClone(ORDERED_ROLE_SELECTORS);
    const deps = overrides(root, { config });
    deps.discover = (request) => {
      seen = request;
      return fakeDiscovery([task]);
    };
    const code = await dispatch(['discover'], deps);
    expect(code).toBe(0);
    const output = parseSingleJson(deps.out);
    expect(output.ok).toBe(true);
    expect(output.command).toBe('discover');
    expect(output.result.tasks).toHaveLength(1);
    expect(output.result.counts).toEqual({
      tasks: 1,
      diagnostics: 1,
      skipped: 1,
    });
    expect(seen?.datasetPath).toBe(join(root, 'insights'));
    expect(seen?.knownAcceptedKeys).toEqual([]);
    expect(seen?.roleSelectors).toEqual(ORDERED_ROLE_SELECTORS);
    expect(seen?.acceptedModels).toEqual({});
  });

  test('status reports ledger summary and filters tasks', async () => {
    const root = tempRoot();
    const storage = new FakeStorage([
      { taskKey: `tk-${'a'.repeat(32)}`, state: 'pending' },
      { taskKey: `tk-${'b'.repeat(32)}`, state: 'failed' },
    ]);
    const result = await run(root, ['status', '--state', 'failed'], {
      storage,
    });
    expect(result.code).toBe(0);
    const output = parseSingleJson(result.out);
    expect(output.result.taskCount).toBe(1);
    expect(output.result.tasks![0]?.state).toBe('failed');
    expect(storage.closed).toBe(true);
    const invalid = await run(root, ['status', '--state', 'nonsense'], {
      storage,
    });
    expect(invalid.code).toBe(2);
  });

  test('results exposes one task state and the ledger', async () => {
    const root = tempRoot();
    const key = `tk-${'c'.repeat(32)}`;
    const storage = new FakeStorage([
      { taskKey: key, state: 'completed-accepted' },
    ]);
    const result = await run(root, ['results', '--task', key], { storage });
    expect(result.code).toBe(0);
    const output = parseSingleJson(result.out);
    expect(output.result.taskState).toEqual({
      taskKey: key,
      state: 'completed-accepted',
      priority: 0,
    });
    expect(output.result.ledger!.runs).toBe(0);
    const invalid = await run(root, ['results', '--task', 'bad'], { storage });
    expect(invalid.code).toBe(2);
  });
});

describe('plan, run and resume', () => {
  test('plan requires --dry-run', async () => {
    const root = tempRoot();
    const result = await run(root, ['plan']);
    expect(result.code).toBe(2);
    expect(parseError(result.err).error.message).toContain('--dry-run');
  });

  test('plan is model-free and reports the dry-run controller result', async () => {
    const root = tempRoot();
    const task = plannedTask('com.example.app', 'd');
    let controllerOptions:
      Parameters<CommandDeps['runController']>[0] | undefined;
    let factoryCalls = 0;
    const result = await run(root, ['plan', '--dry-run'], {
      discovery: fakeDiscovery([task]),
      createFakeProvider: () => {
        factoryCalls += 1;
        throw new Error('plan must not create a provider');
      },
      createOmpProvider: async () => {
        factoryCalls += 1;
        throw new Error('plan must not create a provider');
      },
      controller: async (options) => {
        controllerOptions = options;
        return emptyReport({ dryRun: true });
      },
    });
    expect(result.code).toBe(0);
    expect(factoryCalls).toBe(0);
    expect(controllerOptions?.dryRun).toBe(true);
    expect(controllerOptions?.tasks).toHaveLength(1);
    expect(controllerOptions?.provider.kind).toBe('fake');
    const output = parseSingleJson(result.out);
    expect(output.result.dryRun).toBe(true);
    expect(output.result.providerCalls).toBe(0);
  });

  test('run --app filters tasks, invokes the configured provider and exits 3 when incomplete', async () => {
    const root = tempRoot();
    const appTask = plannedTask('com.example.app', 'e');
    const otherTask = plannedTask('com.other.app', 'f');
    const provider = fakeProvider();
    const storage = new FakeStorage();
    let controllerOptions:
      Parameters<CommandDeps['runController']>[0] | undefined;
    const result = await run(root, ['run', '--app', 'com.example.app'], {
      storage,
      provider,
      discovery: fakeDiscovery([appTask, otherTask]),
      controller: async (options) => {
        controllerOptions = options;
        return emptyReport({ blocked: 1, dispatched: 1 });
      },
    });
    expect(result.code).toBe(3);
    expect(
      controllerOptions?.tasks.map((task) => task.identity.packageName),
    ).toEqual(['com.example.app']);
    expect(controllerOptions?.dryRun).toBe(false);
    expect(provider.calls).toBe(0);
    expect(provider.disposed).toBe(true);
    expect(storage.closed).toBe(true);
    expect(parseSingleJson(result.out).ok).toBe(true);
  });

  test('run rejects missing or conflicting selectors and invalid package names', async () => {
    const root = tempRoot();
    for (const argv of [
      ['run'],
      ['run', '--pending', '--app', 'com.example.app'],
      ['run', '--app', 'not-a-package'],
    ]) {
      const result = await run(root, argv);
      expect(result.code).toBe(2);
      expect(result.out).toEqual([]);
    }
  });

  test('run --pending remains blocked until reviewer attestation exists', async () => {
    const root = tempRoot();
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config: withBenchmarkGate(root),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
      discovery: fakeDiscovery([]),
      controller: async (options) => {
        expect(options.provider.kind).toBe('fake');
        return emptyReport({ dryRun: false });
      },
    });
    expect(result.code).toBe(1);
    expect(parseError(result.err).error.message).toContain(
      'REPORT_REVIEWER_ATTESTATION_UNSUPPORTED',
    );
    expect(providerFactoryCalls).toBe(0);
  });

  test('run --pending rejects selector coverage from unrelated roles', async () => {
    const root = tempRoot();
    const nestedSelector = 'provider/family/extractor:high';
    const config = withBenchmarkGate(root, (report) => {
      report.approval.approvedSelectors = report.approval.approvedSelectors.map(
        (selector) =>
          selector === 'test/extractor' ? nestedSelector : selector,
      );
      for (const entry of report.cases) {
        if (entry.resolved.selector === 'test/extractor') {
          entry.resolved.selector = nestedSelector;
        }
      }
    });
    config.provider.roles = {
      extractor: {
        selector: nestedSelector,
        fallbacks: [
          'test/analyst',
          'test/reviewer',
          nestedSelector,
          'test/analyst',
        ],
      },
      analyst: {
        selector: 'test/analyst',
        fallbacks: ['test/reviewer', nestedSelector, 'test/analyst'],
      },
      reviewer: { selector: nestedSelector, fallbacks: ['test/reviewer'] },
    };
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config,
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
      discovery: fakeDiscovery([]),
    });
    expect(result.code).toBe(1);
    expect(parseError(result.err).error.message).toContain(
      `REPORT_SELECTOR_NOT_MEASURED:reviewer:${nestedSelector}`,
    );
    expect(providerFactoryCalls).toBe(0);
  });

  test('run --pending ignores unapproved or unmeasured fallbacks', async () => {
    const root = tempRoot();
    for (const role of ['extractor', 'analyst', 'reviewer'] as const) {
      for (const [index, selector] of ORDERED_ROLE_SELECTORS[
        role
      ].fallbacks.entries()) {
        for (const approved of [false, true]) {
          const config = withBenchmarkGate(root, (report) => {
            if (approved) report.approval.approvedSelectors.push(selector);
          });
          config.provider.roles = {
            extractor: {
              selector: 'test/extractor',
              fallbacks: Array(4).fill('test/extractor'),
            },
            analyst: {
              selector: 'test/analyst',
              fallbacks: Array(3).fill('test/analyst'),
            },
            reviewer: {
              selector: 'test/reviewer',
              fallbacks: ['test/reviewer'],
            },
          };
          config.provider.roles[role].fallbacks![index] = selector;
          let providerFactoryCalls = 0;
          const result = await run(root, ['run', '--pending'], {
            config,
            discovery: fakeDiscovery([plannedTask('com.example.app', 'a')]),
            createFakeProvider: () => {
              providerFactoryCalls += 1;
              return fakeProvider();
            },
          });
          expect(result.code).toBe(1);
          const message = parseError(result.err).error.message;
          // The gate still closes on the unimplemented reviewer attestation,
          // but fallback selectors never contribute coverage failures.
          expect(message).toContain('REPORT_REVIEWER_ATTESTATION_UNSUPPORTED');
          expect(message).not.toContain(`REPORT_SELECTOR_NOT_MEASURED`);
          expect(message).not.toContain(`REPORT_SELECTOR_NOT_APPROVED`);
          expect(providerFactoryCalls).toBe(0);
        }
      }
    }
  });

  test('run --pending refuses unattended bulk work without a verified benchmark gate', async () => {
    const root = tempRoot();
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config: configFor(root),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    expect(parseError(result.err).error.kind).toBe('failure');
    expect(parseError(result.err).error.message).toContain(
      'BENCHMARK_GATE_REQUIRED',
    );
    expect(providerFactoryCalls).toBe(0);
  });

  test('run --pending fails closed when the benchmark report is missing or digest-mismatched', async () => {
    const root = tempRoot();
    const missing = configFor(root);
    missing.benchmarkGate = {
      approvedBy: 'release-ops',
      approvedAtIso: '2026-01-02T03:04:05Z',
      benchmarkReportPath: join(root, 'absent-report.json'),
      benchmarkDigest: sha256Hex('absent'),
    };
    const missingResult = await run(root, ['run', '--pending'], {
      config: missing,
    });
    expect(missingResult.code).toBe(1);
    expect(parseError(missingResult.err).error.message).toContain(
      'BENCHMARK_GATE_REQUIRED',
    );

    const mismatched = withBenchmarkGate(root);
    mismatched.benchmarkGate!.benchmarkDigest = sha256Hex('different bytes');
    const mismatchResult = await run(root, ['run', '--pending'], {
      config: mismatched,
    });
    expect(mismatchResult.code).toBe(1);
    expect(parseError(mismatchResult.err).error.message).toContain(
      'BENCHMARK_GATE_REQUIRED',
    );
  });

  test('run --pending refuses a symlinked benchmark report without following it', async () => {
    const root = tempRoot();
    const config = withBenchmarkGate(root);
    const linkPath = join(root, 'linked-report.json');
    symlinkSync(join(root, 'benchmark-report.json'), linkPath);
    config.benchmarkGate!.benchmarkReportPath = linkPath;
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config,
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain('cannot read benchmark report');
    expect(message).toContain(
      'refusing symlinked benchmark report path component',
    );
    // The read must refuse the link instead of following it to the valid
    // report: the run never reaches the reviewer-attestation failure.
    expect(message).not.toContain('REPORT_REVIEWER_ATTESTATION');
    expect(providerFactoryCalls).toBe(0);
  });

  test('run --pending refuses a benchmark report under a symlinked directory', async () => {
    const root = tempRoot();
    const config = withBenchmarkGate(root);
    const linkDir = join(root, 'linked-dir');
    symlinkSync(root, linkDir);
    const linkedReportPath = join(linkDir, 'benchmark-report.json');
    config.benchmarkGate!.benchmarkReportPath = linkedReportPath;
    const result = await run(root, ['run', '--pending'], { config });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain(linkedReportPath);
    expect(message).toContain(
      'refusing symlinked benchmark report path component',
    );
    expect(message).not.toContain('REPORT_REVIEWER_ATTESTATION');
  });

  test('run --pending refuses an oversized benchmark report before reading it into memory', async () => {
    const root = tempRoot();
    const reportPath = join(root, 'oversized-report.json');
    const oversized = Buffer.alloc(MAX_BENCHMARK_COLLECTION_BYTES + 1, 0x20);
    writeFileSync(reportPath, oversized);
    const config = configFor(root);
    config.benchmarkGate = {
      approvedBy: 'release-ops',
      approvedAtIso: '2026-01-02T03:04:05Z',
      benchmarkReportPath: reportPath,
      benchmarkDigest: sha256Hex(oversized),
    };
    const result = await run(root, ['run', '--pending'], { config });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain('too large');
    expect(message).toContain(`${MAX_BENCHMARK_COLLECTION_BYTES}`);
  });

  test('run --pending refuses a non-regular benchmark report without hanging', async () => {
    const root = tempRoot();
    const fifoPath = join(root, 'benchmark-report.json');
    const mkfifo = spawnSync('mkfifo', [fifoPath], { encoding: 'utf8' });
    if (mkfifo.status !== 0)
      throw new Error(`mkfifo failed: ${mkfifo.stderr ?? ''}`);
    const config = configFor(root);
    config.benchmarkGate = {
      approvedBy: 'release-ops',
      approvedAtIso: '2026-01-02T03:04:05Z',
      benchmarkReportPath: fifoPath,
      benchmarkDigest: sha256Hex('never-read'),
    };
    const result = await run(root, ['run', '--pending'], { config });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain('refusing non-regular benchmark report file');
  });

  test('run --pending reads a valid bounded benchmark report and proceeds to the attestation failure', async () => {
    const root = tempRoot();
    const result = await run(root, ['run', '--pending'], {
      config: withBenchmarkGate(root),
    });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    // The bounded read succeeds on a regular, in-size report; the run then
    // fails later at the still-unimplemented reviewer attestation.
    expect(message).not.toContain('cannot read benchmark report');
    expect(message).toContain('REPORT_REVIEWER_ATTESTATION_UNSUPPORTED');
  });

  test('run --pending rejects a digest-matching but unparseable benchmark report', async () => {
    const root = tempRoot();
    const result = await run(root, ['run', '--pending'], {
      config: writeBenchmarkGate(root, '{"kind":"insights-review-benchmark"'),
    });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain('REPORT_UNPARSEABLE');
  });

  test('run --pending rejects digest-matching reports that are incomplete, failed, unapproved, or misbound', async () => {
    const root = tempRoot();
    const mutations: Array<{
      label: string;
      mutate: (report: BenchmarkReport) => void;
      reason: string | readonly string[];
    }> = [
      {
        label: 'missing provenance',
        mutate: (report) => Reflect.deleteProperty(report, 'provenance'),
        reason: 'REPORT_PROVENANCE_MISSING',
      },
      {
        label: 'missing thresholds',
        mutate: (report) => Reflect.deleteProperty(report, 'thresholds'),
        reason: 'REPORT_THRESHOLDS_MISSING',
      },
      {
        label: 'missing approval',
        mutate: (report) => Reflect.deleteProperty(report, 'approval'),
        reason: 'REPORT_APPROVAL_MISSING',
      },
      {
        label: 'missing case',
        mutate: (report) => {
          report.cases = report.cases.filter(
            (entry) => entry.caseId !== 'fizz-multi-target',
          );
        },
        reason: 'REPORT_CASE_MISSING:fizz-multi-target',
      },
      {
        label: 'failed case',
        mutate: (report) => {
          const entry = report.cases[0];
          if (!entry) throw new Error('fixture has no cases');
          entry.status = 'failed';
        },
        reason: 'REPORT_CASE_FAILED:adobe-reader-documentation',
      },
      {
        label: 'missing evidence',
        mutate: (report) => {
          report.evidence = report.evidence.filter(
            (entry) => entry.id !== 'ev-fizz-patches',
          );
        },
        reason: 'REPORT_EVIDENCE_MISSING:ev-fizz-patches',
      },
      {
        label: 'non-immutable evidence',
        mutate: (report) => {
          const entry = report.evidence[0];
          if (!entry) throw new Error('fixture has no evidence');
          entry.commit = 'abc';
        },
        reason: 'REPORT_EVIDENCE_NOT_IMMUTABLE',
      },
      {
        label: 'unapproved configured selector',
        mutate: (report) => {
          report.approval.approvedSelectors = ['test/analyst'];
        },
        reason: [
          'REPORT_CASE_SELECTOR_NOT_APPROVED:adobe-reader-documentation:test/extractor',
          'REPORT_CASE_SELECTOR_NOT_APPROVED:fizz-multi-target:test/reviewer',
        ],
      },
      {
        label: 'provider mismatch',
        mutate: (report) => {
          report.provenance.providerKind = 'omp';
          for (const entry of report.cases) {
            entry.resolved.providerKind = 'omp';
          }
        },
        reason: 'REPORT_PROVIDER_MISMATCH',
      },
      {
        label: 'operator mismatch',
        mutate: (report) => {
          report.approval.approvedBy = 'someone-else';
        },
        reason: 'REPORT_OPERATOR_APPROVAL_MISMATCH:approvedBy',
      },
      {
        label: 'measured threshold exceeded',
        mutate: (report) => {
          const entry = report.cases[0];
          if (!entry) throw new Error('fixture has no cases');
          entry.metrics.accuracy = 0.1;
        },
        reason: 'REPORT_THRESHOLD_EXCEEDED:adobe-reader-documentation:accuracy',
      },
    ];
    for (const mutation of mutations) {
      const result = await run(root, ['run', '--pending'], {
        config: withBenchmarkGate(root, mutation.mutate),
      });
      const message = parseError(result.err).error.message;
      expect(result.code).toBe(1);
      expect(result.out).toEqual([]);
      expect(message).toContain('BENCHMARK_GATE_REQUIRED');
      const expectedReasons =
        typeof mutation.reason === 'string'
          ? [mutation.reason]
          : mutation.reason;
      for (const expected of expectedReasons) {
        expect(message).toContain(expected);
      }
    }
  });

  test('run --pending binds the report to the prompt and schema policies discovery receives', async () => {
    const root = tempRoot();
    const mutations: Array<{
      label: string;
      mutate: (report: BenchmarkReport) => void;
      reason: string;
    }> = [
      {
        label: 'prompt policy',
        mutate: (report) => {
          report.provenance.promptPolicyDigest = 'e'.repeat(64);
        },
        reason: 'REPORT_POLICY_DIGEST_MISMATCH:promptPolicyDigest',
      },
      {
        label: 'schema policy',
        mutate: (report) => {
          report.provenance.schemaPolicyDigest = 'f'.repeat(64);
        },
        reason: 'REPORT_POLICY_DIGEST_MISMATCH:schemaPolicyDigest',
      },
    ];
    for (const mutation of mutations) {
      const result = await run(root, ['run', '--pending'], {
        config: withBenchmarkGate(root, mutation.mutate),
      });
      const message = parseError(result.err).error.message;
      expect(result.code).toBe(1);
      expect(result.out).toEqual([]);
      expect(message).toContain('BENCHMARK_GATE_REQUIRED');
      expect(message).toContain(mutation.reason);
    }
  });

  test('resume gates bulk work but not an empty resume set', async () => {
    const root = tempRoot();
    const gated = await run(root, ['resume'], {
      config: configFor(root),
      discovery: fakeDiscovery([plannedTask('com.example.app', '2')]),
      controller: async () => emptyReport(),
    });
    expect(gated.code).toBe(1);
    expect(gated.out).toEqual([]);
    expect(parseError(gated.err).error.message).toContain(
      'BENCHMARK_GATE_REQUIRED',
    );

    const empty = await run(root, ['resume'], {
      config: configFor(root),
      discovery: fakeDiscovery([]),
      controller: async () => emptyReport(),
    });
    expect(empty.code).toBe(0);

    const approved = await run(root, ['resume'], {
      config: withBenchmarkGate(root),
      discovery: fakeDiscovery([plannedTask('com.example.app', '3')]),
      controller: async () => emptyReport(),
    });
    expect(approved.code).toBe(1);
    expect(parseError(approved.err).error.message).toContain(
      'REPORT_REVIEWER_ATTESTATION_UNSUPPORTED',
    );
  });

  test('resume reads the ledger but blocks pending work without reviewer attestation', async () => {
    const root = tempRoot();
    const storage = new FakeStorage([
      { taskKey: `tk-${'9'.repeat(32)}`, state: 'completed-accepted' },
    ]);
    let acceptedKeys: string[] = [];
    const deps = overrides(root, {
      config: withBenchmarkGate(root),
      storage,
      discovery: fakeDiscovery([plannedTask('com.example.app', '1')]),
      controller: async () => emptyReport(),
    });
    deps.discover = (request) => {
      acceptedKeys = request.knownAcceptedKeys ?? [];
      return fakeDiscovery([plannedTask('com.example.app', '1')]);
    };
    const code = await dispatch(['resume'], deps);
    expect(code).toBe(1);
    expect(acceptedKeys).toEqual([`tk-${'9'.repeat(32)}`]);
    expect(parseError(deps.err).error.message).toContain(
      'REPORT_REVIEWER_ATTESTATION_UNSUPPORTED',
    );
  });
});

describe('diff', () => {
  test('reports a bounded read-only diff between two commits', async () => {
    const root = tempRoot();
    git(root, ['init', '-q']);
    git(root, ['config', 'user.email', 'review@example.test']);
    git(root, ['config', 'user.name', 'Review Test']);
    git(root, ['config', 'commit.gpgsign', 'false']);
    writeFileSync(join(root, 'notes.txt'), 'one\n');
    git(root, ['add', 'notes.txt']);
    git(root, ['commit', '-q', '-m', 'first']);
    const base = git(root, ['rev-parse', 'HEAD']);
    writeFileSync(join(root, 'notes.txt'), 'two\n');
    git(root, ['commit', '-q', '-am', 'second']);
    const head = git(root, ['rev-parse', 'HEAD']);

    const result = await run(root, [
      'diff',
      '--base',
      base,
      '--head',
      head,
      '--repository-root',
      root,
      '--path',
      'notes.txt',
    ]);
    expect(result.code).toBe(0);
    const output = parseSingleJson(result.out);
    expect(output.result.base).toBe(base);
    expect(output.result.head).toBe(head);
    expect(output.result.count).toBe(1);
    expect(output.result.changes![0]?.change).toBe('modified');
    expect(output.result.changes![0]?.hunk).toContain('+two');

    const bad = await run(root, ['diff', '--base', base, '--head', 'HEAD']);
    expect(bad.code).toBe(2);
  });
});

describe('apply and publish', () => {
  const observationPath = 'apps/com.example.app/1.0.0/observations.json';

  test('apply writes an allowlisted document and prints the publisher result', async () => {
    const root = tempRoot();
    const dataset = join(root, 'insights');
    mkdirSync(dataset, { recursive: true });
    const config = configFor(root);
    config.apply.allowedPaths = [observationPath];
    const results = writeApplyResults(root, [
      {
        path: observationPath,
        baseSha256: null,
        document: {
          documentType: 'observations',
          packageName: 'com.example.app',
        },
      },
    ]);
    const result = await run(root, ['apply', '--results', results], { config });
    expect(result.code).toBe(0);
    const output = parseSingleJson(result.out);
    expect(output.result.applied).toEqual([observationPath]);
    const written = readFileSync(
      join(dataset, ...observationPath.split('/')),
      'utf8',
    );
    expect(JSON.parse(written).packageName).toBe('com.example.app');
  });

  test('apply --dry-run writes nothing', async () => {
    const root = tempRoot();
    const dataset = join(root, 'insights');
    mkdirSync(dataset, { recursive: true });
    const config = configFor(root);
    config.apply.allowedPaths = [observationPath];
    const results = writeApplyResults(root, [
      {
        path: observationPath,
        baseSha256: null,
        document: { documentType: 'observations' },
      },
    ]);
    const result = await run(
      root,
      ['apply', '--results', results, '--dry-run'],
      { config },
    );
    expect(result.code).toBe(0);
    expect(parseSingleJson(result.out).result.applied).toEqual([]);
    expect(() =>
      readFileSync(join(dataset, ...observationPath.split('/'))),
    ).toThrow();
  });

  test('apply rejects non-allowlisted paths with exit 1', async () => {
    const root = tempRoot();
    mkdirSync(join(root, 'insights'), { recursive: true });
    const results = writeApplyResults(root, [
      {
        path: 'apps/com.example.app/1.0.0/observations.json',
        baseSha256: null,
        document: {},
      },
    ]);
    const result = await run(root, ['apply', '--results', results], {
      config: configFor(root),
    });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    expect(parseError(result.err).error.message).toContain('not allowlisted');
  });

  test('apply requires --results', async () => {
    const root = tempRoot();
    const result = await run(root, ['apply'], { config: configFor(root) });
    expect(result.code).toBe(2);
    expect(parseError(result.err).error.message).toContain('--results');
  });

  test('publish --draft writes exactly one non-publishable draft file', async () => {
    const root = tempRoot();
    mkdirSync(join(root, 'insights'), { recursive: true });
    mkdirSync(join(root, 'state'), { recursive: true });
    const storage = new FakeStorage([
      { taskKey: `tk-${'2'.repeat(32)}`, state: 'completed-accepted' },
    ]);
    const output = join(root, 'draft-report.json');
    const result = await run(root, ['publish', '--draft', '--out', output], {
      config: configFor(root),
      storage,
    });
    expect(result.code).toBe(0);
    const stdout = parseSingleJson(result.out);
    expect(stdout.result.draft).toBe(true);
    expect(stdout.result.publishable).toBe(false);
    const report = JSON.parse(readFileSync(output, 'utf8')) as {
      kind: string;
      draft: boolean;
      publishable: boolean;
      runSummary: { tasks: Record<string, number> };
    };
    expect(report.kind).toBe('insights-review-draft-report');
    expect(report.draft).toBe(true);
    expect(report.publishable).toBe(false);
    expect(report.runSummary.tasks['completed-accepted']).toBe(1);
    expect(stdout.result.sha256).toBe(sha256Hex(readFileSync(output)));
  });

  test('publish requires --draft and --out', async () => {
    const root = tempRoot();
    const missingDraft = await run(root, [
      'publish',
      '--out',
      join(root, 'draft.json'),
    ]);
    expect(missingDraft.code).toBe(2);
    const missingOut = await run(root, ['publish', '--draft']);
    expect(missingOut.code).toBe(2);
  });

  test('publish refuses to write inside the canonical dataset', async () => {
    const root = tempRoot();
    const dataset = join(root, 'insights');
    mkdirSync(dataset, { recursive: true });
    const result = await run(
      root,
      ['publish', '--draft', '--out', join(dataset, 'draft.json')],
      {
        config: configFor(root),
      },
    );
    expect(result.code).toBe(1);
    expect(parseError(result.err).error.message).toContain(
      'must not be inside',
    );
  });
});

describe('config errors', () => {
  test('config load failures are operational failures, not usage errors', async () => {
    const captured = capture();
    const code = await dispatch(['status'], {
      io: captured.io,
      loadConfig: () => {
        throw new Error('config unavailable');
      },
    });
    expect(code).toBe(1);
    expect(captured.out).toEqual([]);
    expect(JSON.parse(captured.err[0]!)).toEqual({
      command: 'status',
      ok: false,
      error: { kind: 'failure', message: 'config unavailable' },
    });
  });
});

describe('benchmark manifest slicing', () => {
  test('document header provenance and target records are both carried', () => {
    const filler = (tag: string) =>
      Array.from(
        { length: 120 },
        (_, index) => `      "${tag}-${index}": ${index},`,
      ).join('\n');
    const text = [
      '{',
      '  "kind": "insights-backfill-manifest",',
      '  "manifestVersion": 1,',
      '  "repository": {',
      '    "commitCount": 595,',
      '    "complete": true,',
      '    "headRevision": "0f1e679e0b6905b38a41c62aff241068b0ecdecd",',
      '    "headTree": "cb31c4d8e0d876992d0b4d809eeea34daf3d2cd8"',
      '  },',
      '  "targets": [',
      '    {',
      filler('a'),
      '      "id": "bf-com-ashtoncofer-buzz-1.54.0",',
      '      "versionName": "1.54.0"',
      '    },',
      '    {',
      filler('b'),
      '      "id": "bf-com-ashtoncofer-buzz-1.72.0",',
      '      "versionName": "1.72.0"',
      '    },',
      '    {',
      filler('c'),
      '      "id": "bf-com-ashtoncofer-buzz-1.53.0",',
      '      "versionName": "1.53.0"',
      '    }',
      '  ]',
      '}',
    ].join('\n');
    const ranges = manifestSliceRanges(text, new Set(['1.54.0', '1.72.0']));
    expect(ranges[0]!.start).toBe(1);
    const lines = text.split('\n');
    const lineAt = (needle: string) =>
      lines.findIndex((line) => line.includes(needle)) + 1;
    const covered = (line: number) =>
      ranges.some((range) => range.start <= line && line <= range.end);
    // repository.headRevision lives in the header; ground truth cites it.
    expect(covered(lineAt('"headRevision"'))).toBe(true);
    expect(covered(lineAt('bf-com-ashtoncofer-buzz-1.54.0'))).toBe(true);
    expect(covered(lineAt('bf-com-ashtoncofer-buzz-1.72.0'))).toBe(true);
    // Records for versions this case does not target stay out of the packet.
    expect(covered(lineAt('bf-com-ashtoncofer-buzz-1.53.0'))).toBe(false);
  });
});

// ---------------------------------------------------------------------------
// benchmark: operator-attended collect/smoke command.
//
// The synthetic dataset mirrors the fixed BENCHMARK_CASES evidence paths so
// buildEvidencePacket pins real Git bytes; every provider is an injected fake.
// ---------------------------------------------------------------------------

const BENCHMARK_GT_AUTHOR = 'benchmark-gt-author';
const BENCHMARK_RAW_MARKER = 'RAW-OUTPUT-MARKER-4f9c';

interface BenchmarkFixture {
  root: string;
  commit: string;
  config: ReviewConfig;
  groundTruthPath: string;
  reviewerFixturesPath: string;
  outDir: string;
}

function benchmarkDataset(root: string): string {
  mkdirSync(join(root, 'docs/adobe-reader'), { recursive: true });
  mkdirSync(join(root, 'docs/sidelineswap'), { recursive: true });
  mkdirSync(join(root, 'docs/fizz'), { recursive: true });
  mkdirSync(join(root, 'insights/apps/com.adobe.reader/26.9.2.50367'), {
    recursive: true,
  });
  mkdirSync(join(root, 'insights/apps/com.sidelineswap.android/1.52.0'), {
    recursive: true,
  });
  mkdirSync(join(root, 'insights/apps/com.sidelineswap.android/2.3.2'), {
    recursive: true,
  });
  mkdirSync(join(root, 'insights/historical'), { recursive: true });
  writeFileSync(
    join(root, 'docs/adobe-reader/architecture.md'),
    '# Adobe Reader architecture (benchmark fixture)\n',
  );
  writeFileSync(
    join(root, 'docs/sidelineswap/architecture.md'),
    '# SidelineSwap architecture (benchmark fixture)\n',
  );
  writeFileSync(
    join(root, 'docs/fizz/architecture.md'),
    '# Fizz architecture (benchmark fixture)\n',
  );
  writeFileSync(
    join(root, 'docs/fizz/patches.md'),
    '# Fizz patches (benchmark fixture)\n',
  );
  for (const path of [
    'insights/apps/com.adobe.reader/26.9.2.50367/observations.json',
    'insights/apps/com.sidelineswap.android/1.52.0/observations.json',
    'insights/apps/com.sidelineswap.android/2.3.2/observations.json',
  ]) {
    writeFileSync(
      join(root, path),
      JSON.stringify({
        documentType: 'observations',
        observations: [],
      }),
    );
  }
  writeFileSync(
    join(root, 'insights/historical/backfill-manifest.json'),
    JSON.stringify({ manifestVersion: 1, targets: [] }),
  );
  git(root, ['init', '-q']);
  git(root, ['config', 'user.email', 'benchmark-fixture@example.com']);
  git(root, ['config', 'user.name', 'benchmark fixture']);
  git(root, ['add', '-A']);
  git(root, ['commit', '-q', '--no-gpg-sign', '-m', 'benchmark fixture']);
  return git(root, ['rev-parse', 'HEAD']);
}

function writeBenchmarkGroundTruth(root: string, commit: string): string {
  const cases = BENCHMARK_CASES.map((spec) => ({
    caseId: spec.id,
    findings: [
      {
        id: `${spec.id}-GT-1`,
        statement: `Manual expectation for the ${spec.title} fixture`,
        requiredEvidenceIds: spec.requiredEvidence.map((entry) => entry.id),
        citations: spec.requiredEvidence.map((entry) => ({
          citationKey: `${spec.id}-C-${entry.id}`,
          commit,
          path: entry.path,
          lines: '1-2',
        })),
      },
    ],
    excludedFindingIds: [],
    exclusionReason: 'none (fixture)',
    reviewerDecision: 'accept',
    reviewerDecisionStatus: 'PENDING-HUMAN-CONFIRMATION',
    reviewerDecisionRationale: 'fixture placeholder',
  }));
  const path = join(root, 'ground-truth.json');
  writeFileSync(
    path,
    JSON.stringify({
      authoredBy: BENCHMARK_GT_AUTHOR,
      authoredAtIso: '2026-01-02T03:04:05Z',
      method: 'Synthetic documentary verification for command-wiring tests.',
      cases,
    }),
  );
  return path;
}

function workerOutputObject(requiredIds: string[], rawMarker: string | null) {
  return {
    kind: 'observation-proposal',
    proposals: [
      {
        documentKind: 'observations',
        document: {
          documentType: 'observations',
          schemaVersion: 1,
          observations: [{ id: 'obs-synthetic-benchmark-001' }],
        },
        evidenceIds: [...requiredIds],
      },
    ],
    evidenceIds: [...requiredIds],
    requestedEvidence: [],
    uncertainty: { level: 'low', reasons: ['synthetic fixture reply'] },
    noImpactReason: null,
    notes: rawMarker ?? 'synthetic fixture reply',
  };
}

function writeReviewerFixtures(root: string): string {
  const path = join(root, 'reviewer-fixtures.json');
  writeFileSync(
    path,
    JSON.stringify({
      schemaVersion: 1,
      kind: 'insights-review-benchmark-reviewer-fixtures',
      cases: BENCHMARK_CASES.map((spec) => ({
        caseId: spec.id,
        evidenceIds: spec.requiredEvidence.map((entry) => entry.id),
        reviewerProposal: workerOutputObject(
          spec.requiredEvidence.map((entry) => entry.id),
          null,
        ),
      })),
    }),
  );
  return path;
}

function benchmarkFixture(
  orderedChains = false,
  _rawMarker: string | null = null,
): BenchmarkFixture {
  const root = tempRoot();
  const commit = benchmarkDataset(root);
  const config = configFor(root);
  if (orderedChains)
    config.provider.roles = structuredClone(ORDERED_ROLE_SELECTORS);
  config.benchmarkGate = {
    approvedBy: 'benchmark-operator',
    approvedAtIso: '2026-01-02T03:04:05Z',
    benchmarkReportPath: 'benchmark-report.json',
    benchmarkDigest: sha256Hex('unused by the benchmark command'),
  };
  const outDir = join(root, 'benchmark-artifacts');
  return {
    root,
    commit,
    config,
    groundTruthPath: writeBenchmarkGroundTruth(root, commit),
    reviewerFixturesPath: writeReviewerFixtures(root),
    outDir,
  };
}

interface BenchmarkProviderSpy {
  configs: Array<{
    config: ReviewConfig;
    auth: { kind: string; authorizedAtIso: string };
  }>;
  created: number;
  disposed: number;
  calls: Array<{
    role: string;
    taskKey: string;
    maxOutputTokens: number | null;
  }>;
}

function benchmarkProviderSpy(
  kind: 'fake' | 'omp',
  costUsd: number | null = null,
  rawMarker: string | null = null,
  roleSelectors: Partial<Record<string, string>> = {},
): BenchmarkProviderSpy & { deps: Partial<CommandDeps> } {
  const spy: BenchmarkProviderSpy = {
    configs: [],
    created: 0,
    disposed: 0,
    calls: [],
  };
  const makeProvider = (): ReviewProvider => ({
    kind,
    async run(request: ProviderJobRequest) {
      spy.calls.push({
        role: request.role,
        taskKey: request.taskKey,
        maxOutputTokens: request.limits.maxOutputTokens,
      });
      const packet = JSON.parse(request.envelope.packetJson) as {
        evidenceIndex: Array<{ id: string }>;
      };
      const requiredIds = packet.evidenceIndex.map((entry) => entry.id);
      const rawOutput =
        request.role === 'reviewer'
          ? JSON.stringify({ decision: 'accept', reasons: ['spy review'] })
          : JSON.stringify(workerOutputObject(requiredIds, rawMarker));
      return {
        status: 'completed',
        terminal: true,
        rawOutput,
        usage: {
          requests: 1,
          inputTokens: 120,
          outputTokens: 40,
          cacheReadTokens: 0,
          cacheWriteTokens: 0,
          reasoningTokens: 0,
          totalTokens: 160,
          toolCalls: 0,
          costUsd,
          costUnknown: costUsd === null,
        },
        resolvedModel: {
          role: request.role,
          selector: roleSelectors[request.role] ?? 'test/spy-provider',
          modelId: 'fake/deterministic-1',
          usedFallback: false,
        },
        error: null,
      };
    },
    async dispose() {
      spy.disposed += 1;
    },
  });
  const deps: Partial<CommandDeps> = {
    createFakeProvider: () => {
      spy.created += 1;
      return makeProvider();
    },
    createOmpBenchmarkProvider: async (config, auth) => {
      spy.created += 1;
      spy.configs.push({
        config,
        auth: auth as { kind: string; authorizedAtIso: string },
      });
      return makeProvider();
    },
  };
  return Object.assign(spy, { deps });
}

function configuredSelectors(
  fixture: BenchmarkFixture,
): Record<string, string> {
  return {
    extractor: fixture.config.provider.roles.extractor.selector,
    analyst: fixture.config.provider.roles.analyst.selector,
    reviewer: fixture.config.provider.roles.reviewer.selector,
  };
}

function failedProbeReport(): SandboxProbeReport {
  return {
    status: 'failed',
    platform: 'darwin',
    sandboxExecPath: '/usr/bin/sandbox-exec',
    checks: [
      { name: 'canary-read-denied', passed: false, detail: 'synthetic' },
    ],
    failures: ['canary-read-denied: synthetic failure'],
    limitations: ['synthetic'],
  };
}

function restrictedProbeReport(): SandboxProbeReport {
  return {
    status: 'restricted',
    platform: 'darwin',
    sandboxExecPath: '/usr/bin/sandbox-exec',
    checks: [],
    failures: [],
    limitations: ['synthetic'],
  };
}

interface BenchmarkSummary {
  mode: string;
  providerKind: string;
  authorizedRealExecution: boolean;
  matrix: {
    size: number;
    fullSize: number;
    members: Array<{ index: number; role: string; selector: string }>;
  };
  probe: { status: string } | null;
  budget: {
    capUsd: number;
    worstCaseCallUsd: number;
    estimateBasis: string;
    spentKnownUsd: number;
    stopped: boolean;
  };
  outDir: string;
  artifacts: Array<{
    memberIndex: number;
    role: string;
    selector: string;
    file: string;
    sha256: string;
    inputDigest: string;
  }>;
  cases: Array<{
    memberIndex: number;
    role: string;
    selector: string;
    caseId: string;
    status: string;
    validation: string | null;
    usage: { totalTokens: number; costUsd: number | null };
    costUnknown: boolean;
    outputDigest: string | null;
  }>;
  adjudicationNeeded: Array<{ caseId: string; outputDigest: string }>;
}

async function runBenchmarkCommand(
  fixture: BenchmarkFixture,
  argv: string[],
  deps: Partial<CommandDeps> = {},
) {
  return run(
    fixture.root,
    [
      'benchmark',
      '--config',
      'unused.json',
      '--out',
      fixture.outDir,
      '--ground-truth',
      fixture.groundTruthPath,
      '--reviewer-fixtures',
      fixture.reviewerFixturesPath,
      ...argv,
    ],
    { config: fixture.config, ...deps },
  );
}

interface FinalizeSummary {
  mode: string;
  gateEligible: boolean;
  limitations: string[];
  members: Array<{
    index: number;
    role: string;
    selector: string;
    reportPath: string | null;
    verdict: string | null;
    ok: boolean;
    reasons: string[];
    comparisons: Array<{ caseId: string }>;
    totals: { accuracy: number | null; tokens: number; failures: number };
  }>;
  attestationBundle: {
    path: string;
    sha256: string;
    bytes: number;
    memberCount: number;
  };
}

function writeFinalizeAdjudications(
  path: string,
  summary: BenchmarkSummary,
): string {
  const adjudications = summary.matrix.members.map((member) => ({
    adjudicatedBy: 'independent-adjudicator',
    adjudicatedAtIso: '2026-01-02T03:04:05Z',
    method: 'Synthetic manual comparison for command-wiring tests.',
    cases: BENCHMARK_CASES.map((spec) => {
      const row = summary.cases.find(
        (entry) =>
          entry.memberIndex === member.index && entry.caseId === spec.id,
      )!;
      return {
        caseId: spec.id,
        outputDigest: row.outputDigest!,
        unexpectedProposalCount: 0,
        findings: [
          {
            findingId: `${spec.id}-GT-1`,
            verdict: 'supported',
            ...(member.role === 'reviewer' ? {} : { proposalIndices: [0] }),
          },
        ],
      };
    }),
  }));
  writeFileSync(path, JSON.stringify(adjudications));
  return path;
}

interface CollectedPrivateArtifact {
  input: Record<string, unknown>;
  clockReadings: number[];
  outputs: unknown[];
}

interface PrivateAttestationFixture {
  root: string;
  config: ReviewConfig;
  reportPath: string;
  bytes: string;
}

/**
 * Synthetic private v2 attestation for gate tests. The benchmark command
 * collects with injected fake providers against a throwaway Git dataset and
 * writes private per-member artifacts; those are merged into one matrix
 * collection and replayed in-process by finalizeBenchmark. No real provider,
 * network, sandbox, or model call participates.
 *
 * The merged input covers exactly the three configured primary selectors, so a
 * selector that exists only as a gate waiver stays unmeasured on purpose.
 */
async function privateAttestationFixture(): Promise<PrivateAttestationFixture> {
  const fixture = benchmarkFixture();
  const collectSpy = benchmarkProviderSpy(
    'fake',
    null,
    null,
    configuredSelectors(fixture),
  );
  const collected = await runBenchmarkCommand(
    fixture,
    ['--mode', 'collect', '--authorize-real-execution'],
    collectSpy.deps,
  );
  expect(collected.code).toBe(0);
  const summary = parseSingleJson(collected.out)
    .result as unknown as BenchmarkSummary;
  const adjudications = JSON.parse(
    readFileSync(
      writeFinalizeAdjudications(
        join(fixture.root, 'attestation-adjudications.json'),
        summary,
      ),
      'utf8',
    ),
  ) as BenchmarkAdjudication[];
  const members = [...summary.matrix.members].sort(
    (left, right) => left.index - right.index,
  );
  const collections = readdirSync(fixture.outDir)
    .filter((name) => name.startsWith('private-unredacted-collect-'))
    .sort()
    .map(
      (name) =>
        JSON.parse(
          readFileSync(join(fixture.outDir, name), 'utf8'),
        ) as CollectedPrivateArtifact,
    );
  expect(collections).toHaveLength(members.length);
  const base = collections[0]!.input;
  const providerKind = fixture.config.provider.kind;
  const serialized: Record<string, unknown> = {
    role: base.role,
    providerKind,
    limits: base.limits,
    provenance: base.provenance,
    approval: {
      ...(base.approval as Record<string, unknown>),
      approvedSelectors: members.map((member) => member.selector),
    },
    thresholds: base.thresholds,
    baseline: base.baseline,
    groundTruth: base.groundTruth,
    cases: base.cases,
    matrix: members.map((member) => ({
      role: member.role,
      selector: member.selector,
      providerKind,
    })),
  };
  const digestInput = {
    provider: { kind: providerKind },
    clock: { nowMs: () => 0 },
    role: serialized.role,
    limits: serialized.limits,
    provenance: serialized.provenance,
    approval: serialized.approval,
    thresholds: serialized.thresholds,
    baseline: serialized.baseline,
    groundTruth: serialized.groundTruth,
    cases: serialized.cases,
    matrix: (
      serialized.matrix as Array<{ role: string; selector: string }>
    ).map((member) => ({ ...member, provider: { kind: providerKind } })),
  } as unknown as BenchmarkRunInput;
  const collection = {
    version: 2,
    privacy: 'private-unredacted-model-output',
    inputDigest: collectionInputDigest(digestInput),
    input: serialized,
    clockReadings: collections.flatMap((entry) => entry.clockReadings),
    // A per-member artifact records the base (selector-less) provider, so the
    // merged matrix collection must bind each output to its matrix selector.
    outputs: collections.flatMap((entry, index) =>
      (entry.outputs as Array<Record<string, unknown>>).map((output) => ({
        ...output,
        selector: members[index]!.selector,
      })),
    ),
  };
  // Version 2 finalization reads the digest-verified collection input, so the
  // placeholder input only has to be an object carrying a matrix array.
  const finalized = await finalizeBenchmark(
    serialized as unknown as BenchmarkRunInput,
    JSON.stringify(collection),
    adjudications,
  );
  expect(finalized.reasons).toEqual([]);
  const reportPath = join(fixture.root, 'private-attestation.json');
  const bytes = `${JSON.stringify({
    schemaVersion: 2,
    kind: 'insights-review-private-benchmark-attestation',
    privacy: 'private-unredacted-model-output',
    input: serialized,
    collection,
    adjudications,
    report: finalized.report,
  })}\n`;
  writeFileSync(reportPath, bytes);
  fixture.config.benchmarkGate = {
    approvedBy: fixture.config.benchmarkGate!.approvedBy,
    approvedAtIso: fixture.config.benchmarkGate!.approvedAtIso,
    benchmarkReportPath: reportPath,
    benchmarkDigest: sha256Hex(bytes),
  };
  return { root: fixture.root, config: fixture.config, reportPath, bytes };
}

let sharedAttestation: Promise<PrivateAttestationFixture> | null = null;

interface BundleFixture {
  root: string;
  config: ReviewConfig;
  bundlePath: string;
  bytes: string;
}

/**
 * Synthetic two-member private attestation bundle built from the same fake
 * provider collections over a throwaway Git dataset. Extractor and analyst
 * collections are finalized individually and reshaped into one-member matrix
 * attestations; the reviewer chain is deliberately absent so coverage must be
 * supplied by a legitimate waiver in the passing scenario.
 */
async function privateBundleFixture(): Promise<BundleFixture> {
  const fixture = benchmarkFixture();
  const collectSpy = benchmarkProviderSpy(
    'fake',
    null,
    null,
    configuredSelectors(fixture),
  );
  const collected = await runBenchmarkCommand(
    fixture,
    ['--mode', 'collect', '--authorize-real-execution'],
    collectSpy.deps,
  );
  expect(collected.code).toBe(0);
  const summary = parseSingleJson(collected.out)
    .result as unknown as BenchmarkSummary;
  const adjudications = JSON.parse(
    readFileSync(
      writeFinalizeAdjudications(
        join(fixture.root, 'bundle-adjudications.json'),
        summary,
      ),
      'utf8',
    ),
  ) as BenchmarkAdjudication[];
  const files = readdirSync(fixture.outDir)
    .filter((name) => name.startsWith('private-unredacted-collect-'))
    .sort();
  expect(files).toHaveLength(3);
  // Every configured role contributes one member, so the bundle can cover each
  // chain's gating selector.
  const chosen = summary.matrix.members;
  expect(chosen).toHaveLength(3);
  const members: unknown[] = [];
  for (const member of chosen) {
    const collectionJson = readFileSync(
      join(fixture.outDir, files[member.index]!),
      'utf8',
    );
    const collection = JSON.parse(collectionJson) as {
      input: Record<string, unknown>;
      outputs: Array<Record<string, unknown>>;
    };
    const memberAdjudications = [adjudications[member.index]!];
    const finalized = await finalizeBenchmark(
      {} as unknown as BenchmarkRunInput,
      collectionJson,
      memberAdjudications,
    );
    expect(finalized.reasons).toEqual([]);
    const input = {
      ...collection.input,
      matrix: [
        {
          role: member.role,
          selector: member.selector,
          providerKind: collection.input['providerKind'],
        },
      ],
    };
    members.push({
      schemaVersion: 2,
      kind: 'insights-review-private-benchmark-attestation',
      privacy: 'private-unredacted-model-output',
      input,
      collection: {
        ...collection,
        input,
        inputDigest: sha256Hex(canonicalJson(input)),
        outputs: collection.outputs.map((output) => ({
          ...output,
          selector: member.selector,
        })),
      },
      adjudications: memberAdjudications,
      report: finalized.report,
    });
  }
  const bytes = canonicalJson({
    schemaVersion: 1,
    kind: 'insights-review-private-benchmark-attestation-bundle',
    privacy: 'private-unredacted-model-output',
    members,
  });
  const bundlePath = join(fixture.root, 'private-attestation-bundle.json');
  writeFileSync(bundlePath, bytes);
  fixture.config.benchmarkGate = {
    approvedBy: fixture.config.benchmarkGate!.approvedBy,
    approvedAtIso: fixture.config.benchmarkGate!.approvedAtIso,
    benchmarkReportPath: bundlePath,
    benchmarkDigest: sha256Hex(bytes),
  };
  return { root: fixture.root, config: fixture.config, bundlePath, bytes };
}

let sharedBundle: Promise<BundleFixture> | null = null;

describe('benchmark command', () => {
  test('attended Linux CLI loads only a protected operator file and passes provision to the provider', async () => {
    const fixture = benchmarkFixture();
    fixture.config.provider.kind = 'omp';
    const root = realpathSync(fixture.root);
    const path = join(root, 'linux-handoff.json');
    const provision = {
      sudoPath: '/trusted/sudo',
      runtimePath: '/trusted/bun',
      handoffEntryPath: '/trusted/code/handoff.js',
      guardPath: '/trusted/guard',
      codeRoot: '/trusted/code',
      workerEntryPath: '/trusted/code/worker.js',
      brokerParentDirectory: '/trusted/broker',
      workerUid: (process.getuid?.() ?? 1000) + 1,
      workerGid: 1301,
    };
    writeFileSync(path, JSON.stringify(provision), { mode: 0o600 });
    const spy = benchmarkProviderSpy(
      'omp',
      null,
      null,
      configuredSelectors(fixture),
    );
    const received: unknown[] = [];
    const args = [
      '--mode',
      'attended-smoke',
      '--authorize-real-execution',
      '--case',
      BENCHMARK_CASE_IDS[0]!,
      '--role',
      'extractor',
      '--selector',
      fixture.config.provider.roles.extractor.selector,
      '--linux-handoff-config',
      path,
    ];
    const result = await runBenchmarkCommand(fixture, args, {
      createAttendedBrokerProvider: async (_config, _auth, linux) => {
        received.push(linux);
        return await spy.deps.createFakeProvider!();
      },
    });
    expect(result.code).toBe(0);
    const { brokerParentDirectory, ...linuxHandoff } = provision;
    expect(received).toEqual([{ brokerParentDirectory, linuxHandoff }]);
    expect(spy.calls).toHaveLength(1);

    writeFileSync(
      path,
      JSON.stringify({ ...provision, apiKey: 'not-permitted' }),
    );
    const refused = await runBenchmarkCommand(fixture, args, {
      createAttendedBrokerProvider: async () => {
        throw new Error('provider must not be created');
      },
    });
    expect(refused.code).toBe(1);
    expect(JSON.stringify(refused)).not.toContain('not-permitted');
    expect(spy.calls).toHaveLength(1);
  });

  test('Linux operator config is rejected outside attended smoke before it is read', async () => {
    const fixture = benchmarkFixture();
    const result = await runBenchmarkCommand(fixture, [
      '--mode',
      'smoke',
      '--linux-handoff-config',
      '/does-not-exist',
    ]);
    const unattended = await runBenchmarkCommand(fixture, [
      '--mode',
      'attended-smoke',
      '--linux-handoff-config',
      '/does-not-exist',
    ]);
    expect(unattended.code).toBe(2);
    expect(result.code).toBe(2);
  });

  test('attended smoke selects one case and configured primary without a gateable collection', async () => {
    const fixture = benchmarkFixture(true);
    const spy = benchmarkProviderSpy(
      'fake',
      null,
      null,
      configuredSelectors(fixture),
    );
    const caseId = BENCHMARK_CASE_IDS[1]!;
    const selector = fixture.config.provider.roles.analyst.selector;
    const result = await runBenchmarkCommand(
      fixture,
      [
        '--mode',
        'attended-smoke',
        '--authorize-real-execution',
        '--case',
        caseId,
        '--role',
        'analyst',
        '--selector',
        selector,
      ],
      spy.deps,
    );
    expect(result.code).toBe(0);
    expect(spy.calls).toHaveLength(1);
    expect(spy.calls[0]!.role).toBe('analyst');
    expect(spy.calls[0]!.maxOutputTokens).toBeNull();
    expect(spy.disposed).toBe(1);
    const summary = parseSingleJson(result.out).result as unknown as {
      artifact: { file: string };
      budget: { costUnknown: boolean };
    };
    const artifact = JSON.parse(readFileSync(summary.artifact.file, 'utf8'));
    expect(artifact.caseId).toBe(caseId);
    expect(artifact.kind).toBe('insights-review-attended-one-case-smoke');
    expect(artifact.version).toBeUndefined();
    expect(summary.budget.costUnknown).toBe(true);
    expect(
      readdirSync(fixture.outDir).some((name) =>
        name.startsWith('private-unredacted-collect-'),
      ),
    ).toBe(false);
  });

  test('built-in fake smoke needs only the selected reviewer case and labels synthetic usage', async () => {
    const fixture = benchmarkFixture();
    const caseId = BENCHMARK_CASE_IDS[0]!;
    const groundTruth = JSON.parse(
      readFileSync(fixture.groundTruthPath, 'utf8'),
    );
    for (const entry of groundTruth.cases) {
      if (entry.caseId !== caseId) {
        for (const finding of entry.findings) finding.citations = [];
      }
    }
    writeFileSync(fixture.groundTruthPath, JSON.stringify(groundTruth));
    const fixtures = JSON.parse(
      readFileSync(fixture.reviewerFixturesPath, 'utf8'),
    );
    fixtures.cases = fixtures.cases.filter(
      (entry: { caseId: string }) => entry.caseId === caseId,
    );
    writeFileSync(fixture.reviewerFixturesPath, JSON.stringify(fixtures));
    const result = await runBenchmarkCommand(
      fixture,
      [
        '--mode',
        'attended-smoke',
        '--authorize-real-execution',
        '--case',
        caseId,
        '--role',
        'reviewer',
        '--selector',
        fixture.config.provider.roles.reviewer.selector,
      ],
      { createFakeProvider },
    );
    expect(result.code).toBe(0);
    const summary = parseSingleJson(result.out).result as unknown as {
      providerKind: string;
      usageKind: string;
      selectorResolution: string;
      usage: unknown;
      syntheticUsage: { outputTokens: number };
      artifact: { file: string };
    };
    expect(summary.providerKind).toBe('fake');
    expect(summary.usageKind).toBe('synthetic-not-model-tokens');
    expect(summary.selectorResolution).toBe('not-resolved-offline');
    expect(summary.usage).toBeNull();
    expect(summary.syntheticUsage.outputTokens).toBeGreaterThan(0);
    const artifact = JSON.parse(readFileSync(summary.artifact.file, 'utf8'));
    expect(artifact.usageKind).toBe('synthetic-not-model-tokens');
    expect(artifact.result.resolvedModel.selector).toBe('fake-model');
    expect(artifact.selector).toBe(
      fixture.config.provider.roles.reviewer.selector,
    );
    const full = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect', '--authorize-real-execution'],
      { createFakeProvider },
    );
    expect(full.code).toBe(1);
  });

  test('attended smoke accepts multiple requests and preserves failed cost as unknown', async () => {
    const fixture = benchmarkFixture();
    const spy = benchmarkProviderSpy(
      'fake',
      1,
      null,
      configuredSelectors(fixture),
    );
    const create = spy.deps.createFakeProvider!;
    const result = await runBenchmarkCommand(
      fixture,
      [
        '--mode',
        'attended-smoke',
        '--authorize-real-execution',
        '--case',
        BENCHMARK_CASE_IDS[0]!,
        '--role',
        'extractor',
        '--selector',
        fixture.config.provider.roles.extractor.selector,
      ],
      {
        createFakeProvider: async () => {
          const provider = await create();
          return {
            ...provider,
            async run(request) {
              const output = await provider.run(request);
              return {
                ...output,
                status: 'failed',
                usage: { ...output.usage, requests: 2 },
              };
            },
          };
        },
      },
    );
    expect(result.code).toBe(3);
    const summary = parseSingleJson(result.out).result as unknown as {
      usage: null;
      syntheticUsage: { requests: number };
      usageIsLowerBound: boolean;
      budget: { costUsd: number | null; costUnknown: boolean };
    };
    expect(summary.usage).toBeNull();
    expect(summary.syntheticUsage.requests).toBe(2);
    expect(summary.usageIsLowerBound).toBe(true);
    expect(summary.budget.costUsd).toBeNull();
    expect(summary.budget.costUnknown).toBe(true);
    expect(spy.calls).toHaveLength(1);
  });

  test('attended smoke rejects missing selection and fallback before provider creation', async () => {
    const fixture = benchmarkFixture(true);
    const spy = benchmarkProviderSpy('fake');
    const missing = await runBenchmarkCommand(
      fixture,
      ['--mode', 'attended-smoke', '--authorize-real-execution'],
      spy.deps,
    );
    expect(missing.code).toBe(2);
    const fallback = fixture.config.provider.roles.analyst.fallbacks![0]!;
    const rejected = await runBenchmarkCommand(
      fixture,
      [
        '--mode',
        'attended-smoke',
        '--authorize-real-execution',
        '--case',
        BENCHMARK_CASE_IDS[0]!,
        '--role',
        'analyst',
        '--selector',
        fallback,
      ],
      spy.deps,
    );
    expect(rejected.code).toBe(2);
    expect(spy.created).toBe(0);
  });

  test('bounds per-case and aggregate budgets by the attempt caps', async () => {
    const fixture = benchmarkFixture();
    const spy = benchmarkProviderSpy('fake');
    const collected = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect', '--authorize-real-execution'],
      spy.deps,
    );
    expect(collected.code).toBe(0);
    const files = readdirSync(fixture.outDir)
      .filter((name) => name.startsWith('private-unredacted-collect-'))
      .sort();
    const artifact = JSON.parse(
      readFileSync(join(fixture.outDir, files[0]!), 'utf8'),
    ) as {
      input: {
        thresholds: {
          maxTotalTokens: number;
          maxTimeMs: number;
          cases: Record<string, { maxTotalTokens: number; maxTimeMs: number }>;
        };
      };
    };
    const limits = fixture.config.limits;
    const thresholds = artifact.input.thresholds;
    const perCall =
      limits.maxInputTokensPerRequest + limits.maxOutputTokensPerRequest;
    const caseCount = BENCHMARK_CASES.length;
    const fizz = thresholds.cases['fizz-multi-target']!;
    expect(fizz.maxTotalTokens).toBe(perCall * limits.maxRequestsPerAttempt);
    expect(fizz.maxTimeMs).toBe(limits.wallTimeMsPerAttempt);
    expect(thresholds.maxTotalTokens).toBe(
      perCall * limits.maxRequestsPerAttempt * caseCount,
    );
    expect(thresholds.maxTimeMs).toBe(limits.wallTimeMsPerAttempt * caseCount);
  });

  test('collect without --authorize-real-execution is refused as a usage error', async () => {
    const fixture = benchmarkFixture();
    const spy = benchmarkProviderSpy('fake');
    const { code, err } = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect'],
      spy.deps,
    );
    expect(code).toBe(2);
    expect(spy.created).toBe(0);
    const error = JSON.parse(err[0]!);
    expect(error.error.kind).toBe('usage');
    expect(error.error.message).toContain('BENCHMARK_AUTH_REQUIRED');
  });

  test('real (omp) execution without the authorization flag is refused', async () => {
    const fixture = benchmarkFixture();
    fixture.config.provider.kind = 'omp';
    const spy = benchmarkProviderSpy('omp');
    const { code, err } = await runBenchmarkCommand(
      fixture,
      ['--mode', 'smoke'],
      spy.deps,
    );
    expect(code).toBe(2);
    expect(err[0]!).toContain('BENCHMARK_AUTH_REQUIRED');
    expect(spy.created).toBe(0);
  });

  test('missing --out, unknown mode, and guarded --out are usage errors', async () => {
    const fixture = benchmarkFixture();
    const spy = benchmarkProviderSpy('fake');
    const missingOut = await run(
      fixture.root,
      ['benchmark', '--config', 'unused.json', '--mode', 'smoke'],
      { config: fixture.config, ...spy.deps },
    );
    expect(missingOut.code).toBe(2);
    expect(missingOut.err[0]!).toContain('--out is required');
    const badMode = await runBenchmarkCommand(
      fixture,
      ['--mode', 'nonsense'],
      spy.deps,
    );
    expect(badMode.code).toBe(2);
    expect(badMode.err[0]!).toContain(
      "--mode must be 'collect', 'smoke', 'attended-smoke', or 'finalize'",
    );
    const guarded = await run(
      fixture.root,
      [
        'benchmark',
        '--config',
        'unused.json',
        '--mode',
        'smoke',
        '--out',
        join(fixture.root, 'insights', 'artifacts'),
      ],
      { config: fixture.config, ...spy.deps },
    );
    expect(guarded.code).toBe(2);
    expect(guarded.err[0]!).toContain('--out must not be inside');
    const guardedStorage = await run(
      fixture.root,
      [
        'benchmark',
        '--config',
        'unused.json',
        '--mode',
        'smoke',
        '--out',
        join(fixture.root, 'state', 'artifacts'),
      ],
      { config: fixture.config, ...spy.deps },
    );
    expect(guardedStorage.code).toBe(2);
    expect(guardedStorage.err[0]!).toContain('--out must not be inside');
  });

  test('missing benchmarkGate record fails closed', async () => {
    const fixture = benchmarkFixture();
    fixture.config.benchmarkGate = null;
    const spy = benchmarkProviderSpy('fake');
    const { code, err } = await runBenchmarkCommand(
      fixture,
      ['--mode', 'smoke'],
      spy.deps,
    );
    expect(code).toBe(1);
    expect(err[0]!).toContain('BENCHMARK_GATE_REQUIRED');
    expect(spy.created).toBe(0);
  });

  test('fake smoke mode is allowed without the authorization flag', async () => {
    const fixture = benchmarkFixture(false, BENCHMARK_RAW_MARKER);
    const spy = benchmarkProviderSpy('fake', null, BENCHMARK_RAW_MARKER);
    const { code, out } = await runBenchmarkCommand(
      fixture,
      ['--mode', 'smoke'],
      spy.deps,
    );
    // All three cases completed with valid fake outputs, so exit is OK.
    expect(code).toBe(0);
    expect(spy.created).toBe(1);
    expect(spy.disposed).toBe(1);
    expect(spy.calls).toHaveLength(3);
    const stdout = out.join('\n');
    const parsed = parseSingleJson(out);
    expect(parsed.command).toBe('benchmark');
    expect(parsed.ok).toBe(true);
    const summary = parsed.result as unknown as BenchmarkSummary;
    expect(summary.mode).toBe('smoke');
    expect(summary.providerKind).toBe('fake');
    expect(summary.matrix.size).toBe(1);
    expect(summary.probe).toBeNull();
    expect(summary.budget.capUsd).toBe(30);
    expect(summary.cases).toHaveLength(3);
    // The stdout summary never carries raw model output.
    expect(stdout).not.toContain(BENCHMARK_RAW_MARKER);
    for (const row of summary.cases) {
      expect(row.status).toBe('completed');
      expect(row.validation).toBe('valid');
      expect(row.outputDigest).toBeTruthy();
      expect(row.costUnknown).toBe(true);
    }
    expect(summary.adjudicationNeeded).toHaveLength(3);
    // One private artifact: mode 0600, digest-bound name, labeled, holds the raw bytes.
    expect(summary.artifacts).toHaveLength(1);
    const artifactPath = summary.artifacts[0]!.file;
    const bytes = readFileSync(artifactPath, 'utf8');
    expect(bytes).toContain(BENCHMARK_RAW_MARKER);
    const artifact = JSON.parse(bytes) as {
      privacy: string;
      inputDigest: string;
      outputs: unknown[];
    };
    expect(artifact.privacy).toBe('private-unredacted-model-output');
    expect(summary.artifacts[0]!.inputDigest).toBe(artifact.inputDigest);
    const digest = sha256Hex(bytes);
    expect(summary.artifacts[0]!.sha256).toBe(digest);
    expect(artifactPath.endsWith(`-${digest.slice(0, 16)}.json`)).toBe(true);
    const mode = statSync(artifactPath).mode & 0o777;
    expect(mode).toBe(0o600);
    expect(
      artifactPath.startsWith(
        join(fixture.outDir, 'private-unredacted-collect-'),
      ),
    ).toBe(true);
  });

  test('failed probe refuses before any provider is created', async () => {
    const fixture = benchmarkFixture();
    fixture.config.provider.kind = 'omp';
    const spy = benchmarkProviderSpy('omp');
    const { code, err } = await runBenchmarkCommand(
      fixture,
      ['--mode', 'smoke', '--authorize-real-execution'],
      {
        ...spy.deps,
        runWorkerProfileProbe: () => failedProbeReport(),
      },
    );
    expect(code).toBe(1);
    const message = JSON.parse(err[0]!).error.message as string;
    expect(message).toContain('BENCHMARK_PROBE_FAILED');
    expect(message).toContain('synthetic failure');
    expect(spy.created).toBe(0);
    expect(spy.calls).toHaveLength(0);
  });

  test('collect runs the full recounted matrix with one pinned provider per member', async () => {
    const fixture = benchmarkFixture(true);
    fixture.config.provider.kind = 'omp';
    const spy = benchmarkProviderSpy('omp');
    const { code, out } = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect', '--authorize-real-execution'],
      {
        ...spy.deps,
        runWorkerProfileProbe: () => restrictedProbeReport(),
      },
    );
    const summary = parseSingleJson(out).result as unknown as BenchmarkSummary;
    expect(summary.matrix.fullSize).toBe(11);
    // Recounted at runtime: 5 extractor + 4 analyst + 2 reviewer chains.
    expect(summary.matrix.size).toBe(11);
    expect(spy.created).toBe(11);
    expect(spy.disposed).toBe(11);
    expect(spy.calls).toHaveLength(33);
    expect(summary.cases).toHaveLength(33);
    expect(summary.probe?.status).toBe('restricted');
    expect(spy.configs).toHaveLength(11);
    // Every member config pins its own role to exactly one selector with no
    // fallbacks, leaving the other role chains intact.
    for (let index = 0; index < spy.configs.length; index++) {
      const member = summary.matrix.members[index]!;
      const captured = spy.configs[index]!;
      expect(captured.auth.kind).toBe('operator-attended-benchmark');
      expect(captured.auth.authorizedAtIso).toBeTruthy();
      expect(
        captured.config.provider.roles[member.role as 'extractor'],
      ).toEqual({
        selector: member.selector,
      });
      const original = ORDERED_ROLE_SELECTORS;
      for (const other of ['extractor', 'analyst', 'reviewer'] as const) {
        if (other === member.role) continue;
        expect(captured.config.provider.roles[other]).toEqual(original[other]);
      }
    }
    expect(summary.matrix.members.map((member) => member.role)).toEqual([
      'extractor',
      'extractor',
      'extractor',
      'extractor',
      'extractor',
      'analyst',
      'analyst',
      'analyst',
      'analyst',
      'reviewer',
      'reviewer',
    ]);
    expect(summary.artifacts).toHaveLength(11);
    expect(summary.adjudicationNeeded).toHaveLength(33);
    expect(out.join('\n')).not.toContain('rawOutput');
    expect(code).toBe(0);
  });

  test('budget stop aborts before scheduling the next member and disposes providers', async () => {
    const fixture = benchmarkFixture();
    // 3 members x 3 cases x $10 known cost: after the first member the ceiling
    // is reached (30 + 0 estimate > 30) and member 1 must never be scheduled.
    const spy = benchmarkProviderSpy('fake', 10);
    const { code, err, out } = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect', '--authorize-real-execution'],
      spy.deps,
    );
    expect(code).toBe(1);
    expect(spy.created).toBe(1);
    expect(spy.disposed).toBe(1);
    expect(spy.calls).toHaveLength(3);
    const message = JSON.parse(err[0]!).error.message as string;
    expect(message).toContain('BENCHMARK_BUDGET_STOP');
    expect(message).toContain('$30.00');
    expect(message).toContain('1 member(s) completed');
    expect(out).toEqual([]);
    // The completed member's artifact remains on disk.
    expect(readdirSync(fixture.outDir)).toHaveLength(1);
  });

  test('collection failure from runner preflight fails closed with its reasons', async () => {
    const fixture = benchmarkFixture();
    // Break the reviewer fixtures so the reviewer member's preflight rejects.
    writeFileSync(
      fixture.reviewerFixturesPath,
      JSON.stringify({
        schemaVersion: 1,
        kind: 'insights-review-benchmark-reviewer-fixtures',
        cases: BENCHMARK_CASES.map((spec) => ({
          caseId: spec.id,
          reviewerProposal: { kind: 'observation-proposal', broken: true },
        })),
      }),
    );
    const spy = benchmarkProviderSpy('fake');
    const { code, err } = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect', '--authorize-real-execution'],
      spy.deps,
    );
    expect(code).toBe(1);
    expect(err[0]!).toContain('BENCHMARK_COLLECTION_FAILED');
    expect(err[0]!).toContain('BENCHMARK_INPUT_REVIEWER_PROPOSAL_INVALID');
    // Extractor and analyst members collected; the reviewer member's provider
    // was created before the preflight rejected and was disposed again.
    expect(spy.created).toBe(3);
    expect(spy.disposed).toBe(3);
  });

  test('finalize replays private collections with zero provider and probe calls', async () => {
    const fixture = benchmarkFixture();
    const collectSpy = benchmarkProviderSpy(
      'fake',
      null,
      null,
      configuredSelectors(fixture),
    );
    const collected = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect', '--authorize-real-execution'],
      collectSpy.deps,
    );
    expect(collected.code).toBe(0);
    const collectedSummary = parseSingleJson(collected.out)
      .result as unknown as BenchmarkSummary;
    expect(collectedSummary.artifacts).toHaveLength(3);
    const adjudicationsPath = writeFinalizeAdjudications(
      join(fixture.root, 'adjudications.json'),
      collectedSummary,
    );
    const finalizeSpy = benchmarkProviderSpy('fake');
    let probeCalls = 0;
    const finalizeOut = join(fixture.root, 'finalized');
    const result = await run(
      fixture.root,
      [
        'benchmark',
        '--config',
        'unused.json',
        '--mode',
        'finalize',
        '--out',
        finalizeOut,
        '--collection',
        fixture.outDir,
        '--adjudications',
        adjudicationsPath,
      ],
      {
        config: fixture.config,
        ...finalizeSpy.deps,
        runWorkerProfileProbe: () => {
          probeCalls += 1;
          return restrictedProbeReport();
        },
      },
    );
    expect(result.code).toBe(0);
    expect(probeCalls).toBe(0);
    expect(finalizeSpy.created).toBe(0);
    expect(finalizeSpy.calls).toHaveLength(0);
    const parsed = parseSingleJson(result.out);
    expect(parsed.ok).toBe(true);
    const summary = parsed.result as unknown as FinalizeSummary;
    expect(summary.mode).toBe('finalize');
    expect(summary.gateEligible).toBe(false);
    expect(summary.members).toHaveLength(3);
    for (const member of summary.members) {
      expect(member.ok).toBe(true);
      expect(member.verdict).toBe('passed');
      expect(member.reasons).toEqual([]);
      expect(member.comparisons).toHaveLength(3);
      expect(member.totals.accuracy).toBeCloseTo(1);
      expect(member.totals.tokens).toBeGreaterThan(0);
      expect(member.totals.failures).toBe(0);
      expect(member.reportPath).toBeTruthy();
      const fileName = member.reportPath!.split('/').pop()!;
      expect(fileName).toMatch(
        new RegExp(
          `^benchmark-report-${String(member.index).padStart(2, '0')}-${member.role}-`,
        ),
      );
      expect(fileName.endsWith('.json')).toBe(true);
      expect(statSync(member.reportPath!).mode & 0o777).toBe(0o600);
    }
    const bundle = summary.attestationBundle;
    expect(bundle.memberCount).toBe(3);
    expect(bundle.path).toBe(join(finalizeOut, 'benchmark-attestation.json'));
    expect(statSync(bundle.path).mode & 0o777).toBe(0o600);
    const bundleBytes = readFileSync(bundle.path, 'utf8');
    expect(sha256Hex(bundleBytes)).toBe(bundle.sha256);
    expect(new TextEncoder().encode(bundleBytes).byteLength).toBe(bundle.bytes);
    expect(isPrivateBenchmarkAttestationBundle(JSON.parse(bundleBytes))).toBe(
      true,
    );
    const stdout = result.out.join('\n');
    expect(stdout).toContain(bundle.path);
    expect(stdout).toContain(bundle.sha256);
    expect(stdout).toContain('REPORT_REVIEWER_ATTESTATION_UNSUPPORTED');
    expect(stdout).toContain('self-reported');
    expect(summary.limitations.join(' ')).toContain(
      'REPORT_REVIEWER_ATTESTATION_UNSUPPORTED',
    );
  });

  test('finalize refuses missing, duplicate, and unknown collection members', async () => {
    const fixture = benchmarkFixture();
    const collectSpy = benchmarkProviderSpy(
      'fake',
      null,
      null,
      configuredSelectors(fixture),
    );
    const collected = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect', '--authorize-real-execution'],
      collectSpy.deps,
    );
    expect(collected.code).toBe(0);
    const collectedSummary = parseSingleJson(collected.out)
      .result as unknown as BenchmarkSummary;
    const adjudicationsPath = writeFinalizeAdjudications(
      join(fixture.root, 'adjudications.json'),
      collectedSummary,
    );
    const files = readdirSync(fixture.outDir)
      .filter((name) => name.startsWith('private-unredacted-collect-'))
      .sort();
    expect(files).toHaveLength(3);

    const partial = join(fixture.root, 'partial-collection');
    mkdirSync(partial);
    for (const name of files.slice(0, 2)) {
      writeFileSync(
        join(partial, name),
        readFileSync(join(fixture.outDir, name)),
      );
    }

    const duplicated = join(fixture.root, 'duplicated-collection');
    mkdirSync(duplicated);
    for (const name of files) {
      writeFileSync(
        join(duplicated, name),
        readFileSync(join(fixture.outDir, name)),
      );
    }
    writeFileSync(
      join(
        duplicated,
        files[0]!.replace(/-[0-9a-f]{16}\.json$/, '-aaaaaaaaaaaaaaaa.json'),
      ),
      readFileSync(join(fixture.outDir, files[0]!)),
    );

    const unknown = join(fixture.root, 'unknown-collection');
    mkdirSync(unknown);
    for (const name of files) {
      writeFileSync(
        join(unknown, name),
        readFileSync(join(fixture.outDir, name)),
      );
    }
    writeFileSync(
      join(
        unknown,
        'private-unredacted-collect-09-extractor-test-extractor-bbbbbbbbbbbbbbbb.json',
      ),
      readFileSync(join(fixture.outDir, files[0]!)),
    );

    const finalizeOut = join(fixture.root, 'finalized');
    for (const collectionDir of [partial, duplicated, unknown]) {
      const result = await run(
        fixture.root,
        [
          'benchmark',
          '--config',
          'unused.json',
          '--mode',
          'finalize',
          '--out',
          finalizeOut,
          '--collection',
          collectionDir,
          '--adjudications',
          adjudicationsPath,
        ],
        { config: fixture.config },
      );
      expect(result.code).toBe(1);
      expect(result.err[0]!).toContain('BENCHMARK_INPUT_INVALID');
    }

    const missingFlag = await run(
      fixture.root,
      [
        'benchmark',
        '--config',
        'unused.json',
        '--mode',
        'finalize',
        '--out',
        finalizeOut,
        '--adjudications',
        adjudicationsPath,
      ],
      { config: fixture.config },
    );
    expect(missingFlag.code).toBe(2);
    expect(missingFlag.err[0]!).toContain('--collection is required');
  });

  test('finalize refuses to bundle when any member fails to finalize', async () => {
    const fixture = benchmarkFixture();
    const collectSpy = benchmarkProviderSpy(
      'fake',
      null,
      null,
      configuredSelectors(fixture),
    );
    const collected = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect', '--authorize-real-execution'],
      collectSpy.deps,
    );
    expect(collected.code).toBe(0);
    const collectedSummary = parseSingleJson(collected.out)
      .result as unknown as BenchmarkSummary;
    const adjudicationsPath = writeFinalizeAdjudications(
      join(fixture.root, 'adjudications.json'),
      collectedSummary,
    );
    const tamperedDir = join(fixture.root, 'tampered-collection');
    mkdirSync(tamperedDir);
    const files = readdirSync(fixture.outDir)
      .filter((name) => name.startsWith('private-unredacted-collect-'))
      .sort();
    for (const name of files) {
      const target = join(tamperedDir, name);
      writeFileSync(target, readFileSync(join(fixture.outDir, name)));
    }
    const first = join(tamperedDir, files[0]!);
    const artifact = JSON.parse(readFileSync(first, 'utf8'));
    artifact.input.approval.approvedBy = 'forged-without-new-digest';
    writeFileSync(first, JSON.stringify(artifact));
    const result = await run(
      fixture.root,
      [
        'benchmark',
        '--config',
        'unused.json',
        '--mode',
        'finalize',
        '--out',
        join(fixture.root, 'finalized-partial'),
        '--collection',
        tamperedDir,
        '--adjudications',
        adjudicationsPath,
      ],
      { config: fixture.config },
    );
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_INPUT_INVALID');
    expect(message).toContain('BENCHMARK_COLLECTION_INVALID');
    // No partial bundle may be written: a bundle must cover every member.
    expect(
      readdirSync(join(fixture.root, 'finalized-partial')).includes(
        'benchmark-attestation.json',
      ),
    ).toBe(false);
  });

  test('finalize rejects a malformed adjudications file as usage', async () => {
    const fixture = benchmarkFixture();
    const collectSpy = benchmarkProviderSpy(
      'fake',
      null,
      null,
      configuredSelectors(fixture),
    );
    const collected = await runBenchmarkCommand(
      fixture,
      ['--mode', 'collect', '--authorize-real-execution'],
      collectSpy.deps,
    );
    expect(collected.code).toBe(0);
    const badPath = join(fixture.root, 'bad-adjudications.json');
    writeFileSync(badPath, JSON.stringify({ nope: [] }));
    const result = await run(
      fixture.root,
      [
        'benchmark',
        '--config',
        'unused.json',
        '--mode',
        'finalize',
        '--out',
        join(fixture.root, 'finalized'),
        '--collection',
        fixture.outDir,
        '--adjudications',
        badPath,
      ],
      { config: fixture.config },
    );
    expect(result.code).toBe(2);
    expect(result.err[0]!).toContain('--adjudications must be a JSON array');
  });
});

const ATTESTATION_WAIVED = 'commandcode/tencent/hy4:medium';

/**
 * Build one gate scenario over the shared synthetic attestation. The config is
 * cloned so each test can vary the waived selector set and the analyst chain
 * without leaking into its neighbours.
 */
async function attestationGateScenario(
  waivedSelectors: NonNullable<
    ReviewConfig['benchmarkGate']
  >['waivedSelectors'],
  analystFallbacks: string[] = [],
): Promise<{ root: string; config: ReviewConfig }> {
  const fixture = await (sharedAttestation ??= privateAttestationFixture());
  const config = structuredClone(fixture.config);
  config.provider.roles.analyst.fallbacks = analystFallbacks;
  config.benchmarkGate!.waivedSelectors = waivedSelectors;
  return { root: fixture.root, config };
}

describe('benchmark gate private attestations', () => {
  test('accepts a replayed v2 attestation that measures every unwaived selector', async () => {
    const { root, config } = await attestationGateScenario(
      [
        {
          selector: ATTESTATION_WAIVED,
          reason: 'Command Code selector is temporarily unbenchmarkable',
        },
      ],
      [ATTESTATION_WAIVED],
    );
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config,
      discovery: fakeDiscovery([plannedTask('com.example.app', 'a')]),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(0);
    expect(parseSingleJson(result.out).ok).toBe(true);
    // The gate ran before the provider seam: one creation, after acceptance.
    expect(providerFactoryCalls).toBe(1);
  });

  test('accepts an attestation whose only unmeasured selectors are fallbacks', async () => {
    const { root, config } = await attestationGateScenario(
      [],
      [ATTESTATION_WAIVED],
    );
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config,
      discovery: fakeDiscovery([plannedTask('com.example.app', 'b')]),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(0);
    expect(parseSingleJson(result.out).ok).toBe(true);
    // Fallbacks never gate: only each chain's primary selector must be measured.
    expect(providerFactoryCalls).toBe(1);
  });

  test('rejects a waiver for a selector that no chain configures', async () => {
    const { root, config } = await attestationGateScenario([
      {
        selector: ATTESTATION_WAIVED,
        reason: 'Command Code selector is temporarily unbenchmarkable',
      },
    ]);
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config,
      discovery: fakeDiscovery([plannedTask('com.example.app', 'c')]),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain(
      `WAIVED_SELECTOR_NOT_CONFIGURED:${ATTESTATION_WAIVED}`,
    );
    expect(providerFactoryCalls).toBe(0);
  });

  test('rejects a waiver that names a selector shared by two chains', async () => {
    const { root, config } = await attestationGateScenario(
      [
        {
          selector: ATTESTATION_WAIVED,
          reason: 'Command Code selector is temporarily unbenchmarkable',
        },
      ],
      [ATTESTATION_WAIVED],
    );
    config.provider.roles.extractor.fallbacks = [ATTESTATION_WAIVED];
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config,
      discovery: fakeDiscovery([plannedTask('com.example.app', 'd')]),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(1);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain(
      `WAIVED_SELECTOR_AMBIGUOUS:${ATTESTATION_WAIVED}`,
    );
    expect(providerFactoryCalls).toBe(0);
  });

  test('still rejects a bare legacy benchmark report', async () => {
    const root = tempRoot();
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config: withBenchmarkGate(root),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain('REPORT_V1_ATTESTATION_UNSUPPORTED');
    expect(providerFactoryCalls).toBe(0);
  });

  test('fails closed on malformed or truncated attestation bytes', async () => {
    const fixture = await (sharedAttestation ??= privateAttestationFixture());
    const openShape = JSON.parse(fixture.bytes) as Record<string, unknown>;
    openShape.unexpected = true;
    const variants = [
      `${JSON.stringify(openShape)}\n`,
      fixture.bytes.slice(0, 64),
    ];
    for (const [index, bytes] of variants.entries()) {
      const config = structuredClone(fixture.config);
      const reportPath = join(
        fixture.root,
        `malformed-attestation-${index}.json`,
      );
      writeFileSync(reportPath, bytes);
      config.benchmarkGate!.benchmarkReportPath = reportPath;
      config.benchmarkGate!.benchmarkDigest = sha256Hex(bytes);
      let providerFactoryCalls = 0;
      const result = await run(fixture.root, ['run', '--pending'], {
        config,
        createFakeProvider: () => {
          providerFactoryCalls += 1;
          return fakeProvider();
        },
      });
      expect(result.code).toBe(1);
      expect(result.out).toEqual([]);
      const message = parseError(result.err).error.message;
      expect(message).toContain('BENCHMARK_GATE_REQUIRED');
      expect(message).toContain(
        index === 0 ? 'ATTESTATION_SCHEMA_INVALID' : 'ATTESTATION_INVALID',
      );
      expect(providerFactoryCalls).toBe(0);
    }
  });
});

/**
 * Clone the shared two-member bundle config so each test varies waivers and
 * fallback chains without leaking into its neighbours.
 */
async function bundleGateScenario(
  waivedSelectors: NonNullable<
    ReviewConfig['benchmarkGate']
  >['waivedSelectors'],
  analystFallbacks: string[] = [],
  reviewerSelector?: string,
): Promise<{ root: string; config: ReviewConfig; bytes: string }> {
  const fixture = await (sharedBundle ??= privateBundleFixture());
  const config = structuredClone(fixture.config);
  config.provider.roles.analyst.fallbacks = analystFallbacks;
  if (reviewerSelector !== undefined) {
    config.provider.roles.reviewer.selector = reviewerSelector;
  }
  config.benchmarkGate!.waivedSelectors = waivedSelectors;
  return { root: fixture.root, config, bytes: fixture.bytes };
}

describe('benchmark gate private attestation bundles', () => {
  test('accepts a bundle that measures every gating selector', async () => {
    const { root, config } = await bundleGateScenario(
      [
        {
          selector: ATTESTATION_WAIVED,
          reason: 'Fallback selector is temporarily unbenchmarkable',
        },
      ],
      [ATTESTATION_WAIVED],
    );
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config,
      discovery: fakeDiscovery([plannedTask('com.example.app', 'e')]),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(0);
    expect(parseSingleJson(result.out).ok).toBe(true);
    // The bundle gate ran before the provider seam.
    expect(providerFactoryCalls).toBe(1);
  });

  test('rejects a bundle when a gating selector is not measured', async () => {
    const { root, config } = await bundleGateScenario(
      [],
      [ATTESTATION_WAIVED],
      'test/unmeasured',
    );
    let providerFactoryCalls = 0;
    const result = await run(root, ['run', '--pending'], {
      config,
      discovery: fakeDiscovery([plannedTask('com.example.app', 'f')]),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain(
      'REPORT_SELECTOR_NOT_MEASURED:reviewer:test/unmeasured',
    );
    expect(message).not.toContain(
      `REPORT_SELECTOR_NOT_MEASURED:analyst:${ATTESTATION_WAIVED}`,
    );
    expect(providerFactoryCalls).toBe(0);
  });

  test('rejects a bundle when one member report is tampered with', async () => {
    const fixture = await (sharedBundle ??= privateBundleFixture());
    const config = structuredClone(fixture.config);
    config.benchmarkGate!.waivedSelectors = [
      {
        selector: 'test/reviewer',
        reason: 'Reviewer chain is deferred for this benchmark round',
      },
    ];
    const bundle = JSON.parse(fixture.bytes) as {
      members: Array<{
        report: {
          cases: Array<{ metrics: { totalTokens: number } }>;
        };
      }>;
    };
    bundle.members[1]!.report.cases[0]!.metrics.totalTokens = 1;
    const bytes = canonicalJson(bundle);
    const tamperedPath = join(fixture.root, 'tampered-bundle.json');
    writeFileSync(tamperedPath, bytes);
    config.benchmarkGate!.benchmarkReportPath = tamperedPath;
    config.benchmarkGate!.benchmarkDigest = sha256Hex(bytes);
    let providerFactoryCalls = 0;
    const result = await run(fixture.root, ['run', '--pending'], {
      config,
      discovery: fakeDiscovery([plannedTask('com.example.app', 'g')]),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(1);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain(
      'BUNDLE_MEMBER_INVALID:member 1:analyst:test/analyst',
    );
    expect(message).toContain('ATTESTATION_REPLAY_MISMATCH');
    expect(providerFactoryCalls).toBe(0);
  });

  test('rejects a bundle with a duplicate role/selector member', async () => {
    const fixture = await (sharedBundle ??= privateBundleFixture());
    const config = structuredClone(fixture.config);
    config.benchmarkGate!.waivedSelectors = [
      {
        selector: 'test/reviewer',
        reason: 'Reviewer chain is deferred for this benchmark round',
      },
    ];
    const bundle = JSON.parse(fixture.bytes) as { members: unknown[] };
    bundle.members[1] = structuredClone(bundle.members[0]);
    const bytes = canonicalJson(bundle);
    const duplicatePath = join(fixture.root, 'duplicate-bundle.json');
    writeFileSync(duplicatePath, bytes);
    config.benchmarkGate!.benchmarkReportPath = duplicatePath;
    config.benchmarkGate!.benchmarkDigest = sha256Hex(bytes);
    let providerFactoryCalls = 0;
    const result = await run(fixture.root, ['run', '--pending'], {
      config,
      discovery: fakeDiscovery([plannedTask('com.example.app', 'h')]),
      createFakeProvider: () => {
        providerFactoryCalls += 1;
        return fakeProvider();
      },
    });
    expect(result.code).toBe(1);
    const message = parseError(result.err).error.message;
    expect(message).toContain('BENCHMARK_GATE_REQUIRED');
    expect(message).toContain('BUNDLE_MEMBER_DUPLICATE:member 1');
    expect(message).toContain(
      'BUNDLE_MEMBER_PAIR_DUPLICATE:member 1:extractor:test/extractor',
    );
    expect(providerFactoryCalls).toBe(0);
  });

  test('fails closed on malformed bundles', async () => {
    const fixture = await (sharedBundle ??= privateBundleFixture());
    const config = structuredClone(fixture.config);
    config.benchmarkGate!.waivedSelectors = [
      {
        selector: 'test/reviewer',
        reason: 'Reviewer chain is deferred for this benchmark round',
      },
    ];
    const emptyMembers = { ...JSON.parse(fixture.bytes), members: [] };
    const nullReport = JSON.parse(fixture.bytes) as {
      members: Array<{ report: unknown }>;
    };
    nullReport.members[0]!.report = null;
    const variants = [
      JSON.parse(JSON.stringify(emptyMembers)) as unknown,
      nullReport as unknown,
    ];
    for (const [index, bundle] of variants.entries()) {
      const bytes = canonicalJson(bundle);
      const path = join(fixture.root, `malformed-bundle-${index}.json`);
      writeFileSync(path, bytes);
      config.benchmarkGate!.benchmarkReportPath = path;
      config.benchmarkGate!.benchmarkDigest = sha256Hex(bytes);
      let providerFactoryCalls = 0;
      const result = await run(fixture.root, ['run', '--pending'], {
        config,
        discovery: fakeDiscovery([plannedTask('com.example.app', `i${index}`)]),
        createFakeProvider: () => {
          providerFactoryCalls += 1;
          return fakeProvider();
        },
      });
      expect(result.code).toBe(1);
      expect(result.out).toEqual([]);
      const message = parseError(result.err).error.message;
      expect(message).toContain('BENCHMARK_GATE_REQUIRED');
      expect(providerFactoryCalls).toBe(0);
      if (index === 1) {
        expect(message).toContain('BUNDLE_MEMBER_UNMEASURED:member 0');
      }
    }
  });
});
