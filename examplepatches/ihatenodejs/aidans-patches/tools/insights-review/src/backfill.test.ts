import { afterEach, describe, expect, test } from 'bun:test';
import {
  existsSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join, resolve } from 'node:path';
import {
  buildBackfillPlan,
  buildBackfillReport,
  inventoryFailureCodes,
} from './backfill';
import type { BackfillBatchDocument, BackfillReportDocument } from './backfill';
import { dispatch } from './cli';
import type { CommandDeps, ControllerOptions } from './commands/shared';
import type {
  BackfillApplyDocument,
  BackfillRunDocument,
} from './commands/backfill';
import { applyDocuments, canonicalJson } from './publisher';
import { sha256Hex } from './paths';
import { createStorage } from './storage';
import type { InsightsStorage } from './storage';
import { versionSlug } from './taskkey';
import type {
  DiscoveryRequest,
  DiscoveryResult,
  PlannedTask,
  ReviewConfig,
  ReviewProvider,
  RunReport,
  TaskClassification,
  TaskInput,
  TaskState,
  UsageRecord,
  WorkerOutput,
} from './types';

const FIXED_NOW = 1_700_000_000_000;
const roots: string[] = [];

function tempRoot(): string {
  const root = mkdtempSync(join(tmpdir(), 'insights-backfill-'));
  roots.push(root);
  return root;
}

afterEach(() => {
  while (roots.length > 0) {
    const root = roots.pop()!;
    rmSync(root, { recursive: true, force: true });
  }
});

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

interface TaskOptions {
  version?: string;
  unresolvedReasons?: string[];
  targetId?: string;
  inputs?: TaskInput[];
  predecessorTaskKey?: string;
}

function taskFixture(
  packageName: string,
  classification: TaskClassification,
  keyChar: string,
  options: TaskOptions = {},
): PlannedTask {
  const version = options.version ?? '1.0.0';
  const key = `tk-${keyChar.repeat(32).slice(0, 32)}`;
  const targetId =
    options.targetId ??
    `bf-${packageName.toLowerCase().replaceAll('.', '-')}-${version.replaceAll('.', '-')}`;
  return {
    identity: {
      packageName,
      version,
      variant: null,
      reviewType:
        classification === 'independent-verification'
          ? 'independent-review'
          : 'observation',
      classification,
      targetId,
      predecessorTargetId:
        classification === 'version-transition' ? 'bf-predecessor' : null,
      ...(options.predecessorTaskKey !== undefined
        ? { predecessorTaskKey: options.predecessorTaskKey }
        : {}),
      evidenceDigests: [keyChar.repeat(64).slice(0, 64)],
      methodologyVersion: '1',
      registrySubsetDigest: 'b'.repeat(64),
      promptPolicyDigest: 'c'.repeat(64),
      schemaPolicyDigest: 'd'.repeat(64),
    },
    taskKey: {
      key,
      slug: `observation-${packageName.toLowerCase().replaceAll('.', '-')}-${version.replaceAll('.', '-')}-${key.slice(3, 11)}`,
    },
    dependencyKeys: [],
    unresolvedReasons: options.unresolvedReasons ?? [],
    inputs: options.inputs ?? [],
  };
}

function targetClasses(
  entries: Array<[PlannedTask, string]>,
): Map<string, string> {
  return new Map(
    entries.map(([task, value]) => [task.identity.targetId, value]),
  );
}

function artifactInput(packageName: string, version: string): TaskInput {
  return {
    kind: 'artifact-evidence',
    path: `${packageName}/${version}.json`,
    revision: null,
    sha256: 'a'.repeat(64),
  };
}

function discoveryResult(
  tasks: PlannedTask[],
  skipped: Array<{ targetId: string; reason: string }> = [],
  diagnostics: Array<{ code: string; detail: string }> = [],
): DiscoveryResult {
  return { tasks, diagnostics, skipped };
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

function fakeProvider(): ReviewProvider & { disposed: boolean } {
  const provider = {
    kind: 'fake' as const,
    disposed: false,
    async run() {
      throw new Error('fake provider must not run in backfill wiring tests');
    },
    async dispose() {
      provider.disposed = true;
    },
  };
  return provider;
}

function storageFor(config: ReviewConfig): InsightsStorage {
  mkdirSync(dirname(config.storagePath), { recursive: true });
  return createStorage(config.storagePath);
}

const ZERO_USAGE: UsageRecord = {
  requests: 1,
  inputTokens: 0,
  outputTokens: 0,
  cacheReadTokens: 0,
  cacheWriteTokens: 0,
  reasoningTokens: 0,
  totalTokens: 0,
  toolCalls: 0,
  costUsd: null,
  costUnknown: true,
};

function outputWith(
  proposals: Array<{
    documentKind: 'observations' | 'coverage-candidate' | 'coverage';
    document: unknown;
  }>,
): WorkerOutput {
  return {
    kind: 'observation-proposal',
    proposals: proposals.map((proposal) => ({
      ...proposal,
      evidenceIds: [],
    })),
    evidenceIds: [],
    requestedEvidence: [],
    uncertainty: { level: 'low', reasons: ['test fixture'] },
    noImpactReason: null,
    notes: null,
  };
}

function seedAccepted(
  storage: InsightsStorage,
  task: PlannedTask,
  output: WorkerOutput,
): void {
  const claimable: PlannedTask = { ...task, unresolvedReasons: [] };
  storage.upsertTask(claimable, 'pending');
  const runId = storage.beginRun('run', 'a'.repeat(64), FIXED_NOW);
  const lease = storage.claimNext({
    dependencySatisfied: () => true,
    runId,
    leaseMs: 60_000,
    nowMs: FIXED_NOW,
    taskKeys: [claimable.taskKey.key],
  });
  if (lease === null) throw new Error('failed to seed an accepted task');
  storage.persistResult({
    taskKey: claimable.taskKey.key,
    attemptId: lease.attemptId,
    fencingToken: lease.fencingToken,
    result: { status: 'valid', output, reasons: [] },
    usage: ZERO_USAGE,
    model: null,
    nowMs: FIXED_NOW,
  });
  storage.setTaskState(
    claimable.taskKey.key,
    'completed-accepted',
    FIXED_NOW,
    'seeded acceptance',
  );
  // Restore the task row's original unresolved reasons after acceptance; the
  // terminal state is immutable but its serialized task payload is refreshed.
  if (task.unresolvedReasons.length > 0) {
    storage.upsertTask(task, 'completed-accepted');
  }
  storage.endRun(runId, 'completed', FIXED_NOW);
}

function observationsPath(packageName: string, version: string): string {
  return `apps/${packageName}/${versionSlug(version)}/observations.json`;
}

interface Captured {
  out: string[];
  err: string[];
}

function capture(): Captured {
  const out: string[] = [];
  const err: string[] = [];
  return { out, err };
}

interface HarnessOptions {
  config?: ReviewConfig;
  discovery?: DiscoveryResult;
  controller?: CommandDeps['runController'];
  provider?: ReviewProvider & { disposed?: boolean };
  storage?: InsightsStorage;
  onDiscover?: (request: DiscoveryRequest) => void;
  validateDocuments?: CommandDeps['validateDocuments'];
  /** Opt in to the production validator fallback (repo script) instead. */
  realValidator?: boolean;
}

function overrides(
  root: string,
  options: HarnessOptions = {},
): Partial<CommandDeps> & Captured & { io: CommandDeps['io'] } {
  const captured = capture();
  const config = options.config ?? configFor(root);
  return {
    ...captured,
    io: {
      out: (text) => captured.out.push(text),
      err: (text) => captured.err.push(text),
    },
    loadConfig: () => config,
    createStorage: () => options.storage ?? storageFor(config),
    discover: (request) => {
      options.onDiscover?.(request);
      return options.discovery ?? discoveryResult([]);
    },
    runController: options.controller ?? (async () => emptyReport()),
    createFakeProvider: () => options.provider ?? fakeProvider(),
    validateDocuments: options.realValidator
      ? undefined
      : (options.validateDocuments ?? (() => ({ ok: true, reasons: [] }))),
    nowMs: () => FIXED_NOW,
  };
}

async function runBackfill(
  root: string,
  argv: string[],
  options: HarnessOptions = {},
) {
  const deps = overrides(root, options);
  const code = await dispatch(['backfill', ...argv], deps);
  return { code, ...deps };
}

function parseEnvelope(lines: string[]): {
  command: string;
  ok: boolean;
  result: unknown;
} {
  expect(lines).toHaveLength(1);
  return JSON.parse(lines[0]!) as {
    command: string;
    ok: boolean;
    result: unknown;
  };
}

describe('backfill plan', () => {
  test('is byte-deterministic across input order and repeated CLI runs', async () => {
    const root = tempRoot();
    const tasks = [
      taskFixture('com.beta', 'baseline', 'a'),
      taskFixture('com.alpha', 'version-transition', 'b'),
      taskFixture('com.alpha', 'baseline', 'c'),
    ];
    const first = canonicalJson(buildBackfillPlan(tasks));
    const second = canonicalJson(buildBackfillPlan([...tasks].reverse()));
    expect(second).toBe(first);

    const jsonPath = join(root, 'plan.json');
    const outDir = join(root, 'out');
    const firstRun = await runBackfill(
      root,
      ['--mode', 'plan', '--json', jsonPath, '--out', outDir],
      { discovery: discoveryResult(tasks) },
    );
    const secondRun = await runBackfill(
      root,
      ['--mode', 'plan', '--json', jsonPath, '--out', outDir],
      { discovery: discoveryResult([...tasks].reverse()) },
    );
    expect(secondRun.out[0]).toBe(firstRun.out[0]);
    expect(firstRun.code).toBe(0);
    const result = parseEnvelope(firstRun.out).result as BackfillBatchDocument;
    expect(readFileSync(jsonPath, 'utf8')).toBe(canonicalJson(result));
    expect(readFileSync(join(outDir, 'plan.json'), 'utf8')).toBe(
      canonicalJson(result),
    );
  });

  test('orders globally by manifest target classification before grouping', () => {
    const alphaCurrent = taskFixture('com.alpha', 'baseline', 'a', {
      version: '1.0.0',
    });
    const alphaTransition = taskFixture(
      'com.alpha',
      'version-transition',
      'b',
      {
        version: '2.0.0',
      },
    );
    const beta = taskFixture('com.beta', 'baseline', 'c', {
      version: '1.0.0',
    });
    const gamma = taskFixture('com.gamma', 'correction', 'd', {
      version: '1.0.0',
    });
    const document = buildBackfillPlan(
      [beta, alphaTransition, alphaCurrent, gamma],
      {
        targetClassifications: targetClasses([
          [alphaCurrent, 'current'],
          [alphaTransition, 'historical'],
          [beta, 'historical'],
          [gamma, 'current'],
        ]),
      },
    );
    expect(document.batches.map((batch) => batch.packageName)).toEqual([
      'com.alpha',
      'com.gamma',
      'com.beta',
    ]);
    expect(document.batches.map((batch) => batch.priority)).toEqual([0, 0, 2]);
    expect(document.batches[0]!.taskKeys).toEqual([
      alphaCurrent.taskKey.key,
      alphaTransition.taskKey.key,
    ]);
    expect(document.batches[0]!.classifications).toEqual([
      'baseline',
      'version-transition',
    ]);
    expect(document.totals).toEqual({
      batches: 3,
      tasks: 4,
      blocked: 0,
      skipped: 0,
      deferred: 0,
    });
  });

  test('an early app transition cannot consume the cap ahead of current work', () => {
    const alphaTransition = taskFixture(
      'com.alpha',
      'version-transition',
      'a',
      {
        version: '2.0.0',
      },
    );
    const betaCurrent = taskFixture('com.beta', 'baseline', 'b', {
      version: '1.0.0',
    });
    const document = buildBackfillPlan([alphaTransition, betaCurrent], {
      maxTasks: 1,
      targetClassifications: targetClasses([
        [alphaTransition, 'historical'],
        [betaCurrent, 'current'],
      ]),
    });
    expect(document.batches).toHaveLength(1);
    expect(document.batches[0]!.packageName).toBe('com.beta');
    expect(document.batches[0]!.taskKeys).toEqual([betaCurrent.taskKey.key]);
    expect(document.gaps).toHaveLength(1);
    expect(document.gaps[0]).toMatchObject({
      packageName: 'com.alpha',
      taskKey: alphaTransition.taskKey.key,
      reasons: ['deferred:max-tasks'],
    });
    expect(document.totals).toMatchObject({
      tasks: 1,
      skipped: 1,
      deferred: 1,
    });
  });

  test('skips blocked and rejected keys while retrying failed work', () => {
    const blocked = taskFixture('com.alpha', 'baseline', 'a', {
      version: '0.9.0',
      unresolvedReasons: [
        'DISCOVERY_EVIDENCE_NONE',
        'DISCOVERY_EVIDENCE_PARTIAL',
      ],
    });
    const rejected = taskFixture('com.alpha', 'baseline', 'b', {
      version: '1.0.0',
    });
    const failed = taskFixture('com.alpha', 'baseline', 'c', {
      version: '2.0.0',
    });
    const accepted = taskFixture('com.alpha', 'baseline', 'd', {
      version: '3.0.0',
    });
    const ready = taskFixture('com.alpha', 'baseline', 'e', {
      version: '4.0.0',
    });
    const all = [blocked, rejected, failed, accepted, ready];
    const document = buildBackfillPlan(all, {
      acceptedKeys: [accepted.taskKey.key],
      ledgerStates: new Map([
        [rejected.taskKey.key, 'completed-rejected'],
        [failed.taskKey.key, 'failed'],
        [accepted.taskKey.key, 'completed-accepted'],
      ]),
      maxTasks: 10,
      targetClassifications: targetClasses(
        all.map((task) => [task, 'current']),
      ),
    });
    expect(document.batches.flatMap((batch) => batch.taskKeys)).toEqual([
      failed.taskKey.key,
      ready.taskKey.key,
    ]);
    const gapKeys = document.gaps.map((gap) => gap.taskKey);
    expect(gapKeys).toEqual([blocked.taskKey.key, rejected.taskKey.key]);
    expect(document.gaps[0]!.reasons).toEqual([
      'DISCOVERY_EVIDENCE_NONE',
      'DISCOVERY_EVIDENCE_PARTIAL',
    ]);
    expect(document.gaps[1]!.reasons).toEqual(['state:completed-rejected']);
    expect(document.totals).toEqual({
      batches: 1,
      tasks: 2,
      blocked: 1,
      skipped: 2,
      deferred: 0,
    });
  });

  test('retries a failed task while a rejected dependency satisfies its dependant', () => {
    const failed = taskFixture('com.alpha', 'baseline', 'a', {
      version: '0.9.0',
    });
    const rejected = taskFixture('com.alpha', 'baseline', 'b', {
      version: '1.0.0',
    });
    const transition = taskFixture('com.alpha', 'version-transition', 'c', {
      version: '2.0.0',
    });
    transition.dependencyKeys = [rejected.taskKey.key];
    const all = [failed, rejected, transition];
    const document = buildBackfillPlan(all, {
      ledgerStates: new Map([
        [failed.taskKey.key, 'failed'],
        [rejected.taskKey.key, 'completed-rejected'],
      ]),
      maxTasks: 2,
      targetClassifications: targetClasses([
        [failed, 'historical'],
        [rejected, 'historical'],
        [transition, 'historical'],
      ]),
    });
    expect(document.batches.flatMap((batch) => batch.taskKeys)).toEqual([
      failed.taskKey.key,
      transition.taskKey.key,
    ]);
    expect(document.gaps.map((gap) => [gap.taskKey, gap.reasons])).toEqual([
      [rejected.taskKey.key, ['state:completed-rejected']],
    ]);
    expect(document.totals).toMatchObject({ tasks: 2, skipped: 1 });
  });

  test('a failed task is selected again on the next run', () => {
    const failed = taskFixture('com.alpha', 'baseline', 'a', {
      version: '1.0.0',
    });
    const document = buildBackfillPlan([failed], {
      ledgerStates: new Map([[failed.taskKey.key, 'failed']]),
      maxTasks: 1,
    });
    expect(document.batches.flatMap((batch) => batch.taskKeys)).toEqual([
      failed.taskKey.key,
    ]);
    expect(document.gaps).toEqual([]);
  });

  test('keeps dependency closure intact under the cap', () => {
    const predecessor = taskFixture('com.alpha', 'baseline', 'a', {
      version: '1.0.0',
    });
    const transition = taskFixture('com.alpha', 'version-transition', 'b', {
      version: '2.0.0',
    });
    transition.dependencyKeys = [predecessor.taskKey.key];
    const document = buildBackfillPlan([transition, predecessor], {
      maxTasks: 1,
      targetClassifications: targetClasses([
        [predecessor, 'historical'],
        [transition, 'historical'],
      ]),
    });
    expect(document.batches.flatMap((batch) => batch.taskKeys)).toEqual([
      predecessor.taskKey.key,
    ]);
    expect(document.gaps.map((gap) => [gap.taskKey, gap.reasons])).toEqual([
      [transition.taskKey.key, ['deferred:max-tasks']],
    ]);
    expect(document.totals.deferred).toBe(1);
  });

  test('advances past a blocked prefix to a different ready task', () => {
    const blocked = taskFixture('com.alpha', 'baseline', 'a', {
      version: '0.9.0',
      unresolvedReasons: ['DISCOVERY_EVIDENCE_NONE'],
    });
    const firstReady = taskFixture('com.alpha', 'baseline', 'b', {
      version: '1.0.0',
    });
    const secondReady = taskFixture('com.alpha', 'baseline', 'c', {
      version: '2.0.0',
    });
    const classification = targetClasses([
      [blocked, 'current'],
      [firstReady, 'current'],
      [secondReady, 'current'],
    ]);
    const first = buildBackfillPlan([blocked, firstReady, secondReady], {
      maxTasks: 1,
      targetClassifications: classification,
    });
    expect(first.batches.flatMap((batch) => batch.taskKeys)).toEqual([
      firstReady.taskKey.key,
    ]);
    const second = buildBackfillPlan([blocked, firstReady, secondReady], {
      maxTasks: 1,
      acceptedKeys: [firstReady.taskKey.key],
      targetClassifications: classification,
    });
    expect(second.batches.flatMap((batch) => batch.taskKeys)).toEqual([
      secondReady.taskKey.key,
    ]);
    expect(second.gaps.map((gap) => gap.taskKey)).toContain(
      blocked.taskKey.key,
    );
  });
});

describe('backfill report', () => {
  test('derives per-app counts and gaps from the ledger', () => {
    const root = tempRoot();
    const config = configFor(root);
    const storage = storageFor(config);
    try {
      const accepted = taskFixture('com.alpha', 'baseline', 'a');
      const pending = taskFixture('com.alpha', 'baseline', 'b');
      const failed = taskFixture('com.alpha', 'baseline', 'c');
      const blocked = taskFixture('com.alpha', 'version-transition', 'd', {
        unresolvedReasons: ['DISCOVERY_EVIDENCE_AVAILABILITY_UNKNOWN'],
      });
      const stale = taskFixture('com.alpha', 'baseline', 'e');
      const seeded: Array<[PlannedTask, TaskState]> = [
        [accepted, 'completed-accepted'],
        [pending, 'pending'],
        [failed, 'failed'],
        [blocked, 'blocked'],
        [stale, 'pending'],
      ];
      for (const [task, state] of seeded) storage.upsertTask(task, state);
      storage.registerTarget({
        packageName: 'com.alpha',
        version: accepted.identity.version,
        variant: null,
        classification: 'baseline',
        targetId: accepted.identity.targetId,
      });

      const beta = taskFixture('com.beta', 'baseline', 'f');
      const document = buildBackfillReport({
        discovery: discoveryResult(
          [pending, failed, blocked, beta],
          [{ targetId: accepted.identity.targetId, reason: 'up-to-date' }],
        ),
        ledger: storage.exportLedger(),
        usage: storage.summary().usage,
        config,
        apps: [],
        maxTasks: 4,
        configPath: 'test-config.json',
      });

      expect(document.kind).toBe('insights-backfill-report');
      expect(document.apps.map((app) => app.packageName)).toEqual([
        'com.alpha',
        'com.beta',
      ]);
      expect(document.apps[0]!.counts).toEqual({
        discovered: 3,
        accepted: 1,
        stale: 1,
        blocked: 1,
        failed: 1,
        unresolved: 1,
        skipped: 1,
      });
      expect(document.apps[1]!.counts).toEqual({
        discovered: 1,
        accepted: 0,
        stale: 0,
        blocked: 0,
        failed: 0,
        unresolved: 0,
        skipped: 0,
      });
      expect(document.totals).toEqual({
        apps: 2,
        discovered: 4,
        accepted: 1,
        stale: 1,
        blocked: 1,
        failed: 1,
        unresolved: 1,
        skipped: 1,
        gaps: 5,
        unattributedSkipped: 0,
      });
      expect(document.diagnostics).toEqual([]);
      expect(document.skipped).toEqual([
        { targetId: accepted.identity.targetId, reason: 'up-to-date' },
      ]);
      expect(document.inventoryStatus).toBe('ok');
      expect(document.apps[0]!.evidenceScope).toBe('historical-documented');
      expect(
        document.apps[0]!.gaps.map((gap) => [
          gap.packageName,
          gap.taskKey,
          gap.state,
          gap.reasons,
          gap.evidenceScope,
        ]),
      ).toEqual([
        [
          'com.alpha',
          pending.taskKey.key,
          'pending',
          ['state:pending'],
          'historical-documented',
        ],
        [
          'com.alpha',
          failed.taskKey.key,
          'failed',
          ['state:failed'],
          'historical-documented',
        ],
        [
          'com.alpha',
          blocked.taskKey.key,
          'blocked',
          ['DISCOVERY_EVIDENCE_AVAILABILITY_UNKNOWN', 'state:blocked'],
          'historical-documented',
        ],
        [
          'com.alpha',
          stale.taskKey.key,
          'pending',
          ['stale-task-key', 'state:pending'],
          'historical-documented',
        ],
      ]);
      expect(document.budget).toEqual({
        maxTasksPerRun: 4,
        maxCostUsdPerRun: null,
        costUnknown: true,
        usage: {
          totalTokens: 0,
          requests: 0,
          costUsd: null,
          costUnknownCount: 0,
        },
      });
      expect(document.resume).toEqual({
        command:
          'bun run src/cli.ts backfill --config test-config.json --mode run --max-tasks 4 --app com.alpha --app com.beta',
        apps: ['com.alpha', 'com.beta'],
        maxTasks: 4,
      });
    } finally {
      storage.close();
    }
  });

  test('marks artifact-backed gaps separately from documented history', () => {
    const root = tempRoot();
    const config = configFor(root);
    const blocked = taskFixture('com.alpha', 'baseline', 'a', {
      unresolvedReasons: ['DISCOVERY_EVIDENCE_NONE'],
      inputs: [artifactInput('com.alpha', '1.0.0')],
    });
    const document = buildBackfillReport({
      discovery: discoveryResult([blocked]),
      ledger: { schemaVersion: 1, targets: [], tasks: [] },
      usage: {
        totalTokens: 0,
        requests: 0,
        costUsd: null,
        costUnknownCount: 0,
      },
      config,
      maxTasks: 4,
      configPath: 'config.json',
    });
    expect(document.apps[0]!.evidenceScope).toBe('artifact-evidence');
    expect(document.apps[0]!.gaps[0]!.evidenceScope).toBe('artifact-evidence');
    expect(document.totals.unresolved).toBe(1);
    expect(document.apps[0]!.gaps[0]!.reasons).toEqual([
      'DISCOVERY_EVIDENCE_NONE',
      'not-scheduled',
    ]);
  });

  test('is byte-deterministic', () => {
    const root = tempRoot();
    const config = configFor(root);
    const tasks = [
      taskFixture('com.beta', 'baseline', 'a'),
      taskFixture('com.alpha', 'version-transition', 'b'),
    ];
    const build = () =>
      buildBackfillReport({
        discovery: discoveryResult(tasks, [
          { targetId: 'bf-unattributed', reason: 'up-to-date' },
        ]),
        ledger: { schemaVersion: 1, targets: [], tasks: [] },
        usage: {
          totalTokens: 0,
          requests: 0,
          costUsd: null,
          costUnknownCount: 0,
        },
        config,
        maxTasks: 2,
        configPath: 'config.json',
      });
    expect(canonicalJson(build())).toBe(canonicalJson(build()));
  });

  test('fails closed and surfaces diagnostics for a broken inventory', async () => {
    const root = tempRoot();
    const result = await runBackfill(root, ['--mode', 'report'], {
      discovery: discoveryResult(
        [],
        [],
        [{ code: 'DISCOVERY_MANIFEST_MISSING', detail: 'manifest is missing' }],
      ),
    });
    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillReportDocument;
    expect(document.inventoryStatus).toBe('failed');
    expect(document.diagnostics).toEqual([
      { code: 'DISCOVERY_MANIFEST_MISSING', detail: 'manifest is missing' },
    ]);
    expect(document.apps).toEqual([]);
  });

  test('discovers with accepted keys and surfaces selector re-verification', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const accepted = taskFixture('com.alpha', 'baseline', 'a');
    const storage = storageFor(config);
    storage.upsertTask(accepted, 'completed-accepted');
    const reverify = taskFixture('com.alpha', 'independent-verification', 'b', {
      version: '2.0.0',
      predecessorTaskKey: accepted.taskKey.key,
    });
    let request: DiscoveryRequest | null = null;
    const result = await runBackfill(root, ['--mode', 'report'], {
      config,
      storage,
      discovery: discoveryResult([reverify]),
      onDiscover: (value) => {
        request = value;
      },
    });
    expect(result.code).toBe(0);
    expect(request).not.toBeNull();
    expect(request!.knownAcceptedKeys).toEqual([accepted.taskKey.key]);
    const document = parseEnvelope(result.out).result as BackfillReportDocument;
    expect(document.apps[0]!.counts).toMatchObject({
      discovered: 1,
      accepted: 1,
    });
    expect(document.apps[0]!.gaps[0]!.taskKey).toBe(reverify.taskKey.key);
    expect(document.apps[0]!.gaps[0]!.reasons).toContain(
      'selector-reverification',
    );
  });

  test('surfaces accepted tasks blocked by artifact evidence in plan and report', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const acceptedArtifact = taskFixture('com.alpha', 'baseline', 'a', {
      unresolvedReasons: ['DISCOVERY_ARTIFACT_EVIDENCE_INVALID'],
    });
    const seeded = storageFor(config);
    seeded.upsertTask(acceptedArtifact, 'completed-accepted');
    seeded.close();
    const discovered = discoveryResult([acceptedArtifact]);

    const plan = await runBackfill(root, ['--mode', 'plan'], {
      config,
      discovery: discovered,
    });
    expect(plan.code).toBe(0);
    const planDocument = parseEnvelope(plan.out)
      .result as BackfillBatchDocument;
    expect(planDocument.batches).toEqual([]);
    const planGap = planDocument.gaps.find(
      (gap) => gap.taskKey === acceptedArtifact.taskKey.key,
    );
    expect(planGap).toMatchObject({
      state: 'completed-accepted',
      reasons: ['DISCOVERY_ARTIFACT_EVIDENCE_INVALID'],
    });

    const report = await runBackfill(root, ['--mode', 'report'], {
      config,
      discovery: discovered,
    });
    expect(report.code).toBe(0);
    const reportDocument = parseEnvelope(report.out)
      .result as BackfillReportDocument;
    expect(reportDocument.apps[0]!.counts.accepted).toBe(1);
    const reportGap = reportDocument.apps[0]!.gaps.find(
      (gap) => gap.taskKey === acceptedArtifact.taskKey.key,
    );
    expect(reportGap).toMatchObject({
      state: 'completed-accepted',
      reasons: [
        'DISCOVERY_ARTIFACT_EVIDENCE_INVALID',
        'state:completed-accepted',
      ],
    });
  });
});

describe('backfill run', () => {
  test('dispatches the fake provider as a dry run and persists no acceptance', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const fresh = taskFixture('com.alpha', 'baseline', 'a');
    let controller: ControllerOptions | null = null;
    const provider = fakeProvider();
    const result = await runBackfill(
      root,
      ['--mode', 'run', '--max-tasks', '5'],
      {
        config,
        discovery: discoveryResult([fresh]),
        provider,
        controller: async (options) => {
          controller = options;
          return emptyReport({
            dryRun: true,
            dispatched: options.tasks.length,
            accepted: 0,
          });
        },
      },
    );
    expect(result.code).toBe(3);
    expect(controller!.dryRun).toBe(true);
    expect(controller!.tasks.map((task) => task.taskKey.key)).toEqual([
      fresh.taskKey.key,
    ]);
    const document = parseEnvelope(result.out).result as BackfillRunDocument;
    expect(document.execution).toEqual({
      provider: 'fake',
      status: 'dry-run',
      code: null,
      message: null,
    });
    expect(document.report!.dryRun).toBe(true);
    expect(document.progress).toMatchObject({
      selected: 1,
      accepted: 0,
      remaining: 1,
    });
    expect(provider.disposed).toBe(true);

    const reopened = createStorage(config.storagePath);
    try {
      expect(reopened.listTasks('completed-accepted')).toEqual([]);
    } finally {
      reopened.close();
    }
  });

  test('caps selection and exits 3 when work remains', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const tasks = [
      taskFixture('com.alpha', 'baseline', 'a'),
      taskFixture('com.alpha', 'version-transition', 'b'),
      taskFixture('com.beta', 'baseline', 'c'),
    ];
    let dispatched: PlannedTask[] = [];
    const result = await runBackfill(
      root,
      ['--mode', 'run', '--max-tasks', '1'],
      {
        config,
        discovery: discoveryResult(tasks),
        controller: async (options) => {
          dispatched = options.tasks;
          return emptyReport({
            dryRun: true,
            dispatched: 1,
            accepted: 0,
          });
        },
      },
    );
    expect(result.code).toBe(3);
    expect(dispatched).toHaveLength(1);
    const document = parseEnvelope(result.out).result as BackfillRunDocument;
    expect(document.remainingBefore).toBe(2);
    expect(document.progress.remaining).toBe(3);
    expect(document.progress.selected).toBe(1);
  });

  test('skips a blocked prefix and dry-runs the first ready task', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const blocked = taskFixture('com.alpha', 'baseline', 'a', {
      version: '0.9.0',
      unresolvedReasons: ['DISCOVERY_EVIDENCE_NONE'],
    });
    const firstReady = taskFixture('com.alpha', 'baseline', 'b', {
      version: '1.0.0',
    });
    const secondReady = taskFixture('com.alpha', 'baseline', 'c', {
      version: '2.0.0',
    });
    let dispatched: PlannedTask[] = [];
    const result = await runBackfill(
      root,
      ['--mode', 'run', '--max-tasks', '1'],
      {
        config,
        discovery: discoveryResult([blocked, firstReady, secondReady]),
        controller: async (options) => {
          dispatched = options.tasks;
          return emptyReport({
            dryRun: true,
            dispatched: options.tasks.length,
            accepted: 0,
          });
        },
      },
    );
    expect(result.code).toBe(3);
    expect(dispatched.map((task) => task.taskKey.key)).toEqual([
      firstReady.taskKey.key,
    ]);
    const document = parseEnvelope(result.out).result as BackfillRunDocument;
    expect(document.gaps.map((gap) => gap.taskKey)).toContain(
      blocked.taskKey.key,
    );
    expect(
      document.gaps.find((gap) => gap.taskKey === blocked.taskKey.key)!.reasons,
    ).toContain('DISCOVERY_EVIDENCE_NONE');
  });

  test('retries a failed ledger task on the next run', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const failed = taskFixture('com.alpha', 'baseline', 'a');
    const storage = storageFor(config);
    storage.upsertTask(failed, 'failed');
    let dispatched: PlannedTask[] = [];
    const result = await runBackfill(
      root,
      ['--mode', 'run', '--max-tasks', '1'],
      {
        config,
        storage,
        discovery: discoveryResult([failed]),
        controller: async (options) => {
          dispatched = options.tasks;
          return emptyReport({
            dryRun: true,
            dispatched: options.tasks.length,
            accepted: 0,
          });
        },
      },
    );
    expect(result.code).toBe(3);
    expect(dispatched.map((task) => task.taskKey.key)).toEqual([
      failed.taskKey.key,
    ]);
    const document = parseEnvelope(result.out).result as BackfillRunDocument;
    expect(document.progress.selected).toBe(1);
  });

  test('reaches the next ready task after the first is accepted', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const blocked = taskFixture('com.alpha', 'baseline', 'a', {
      version: '0.9.0',
      unresolvedReasons: ['DISCOVERY_EVIDENCE_NONE'],
    });
    const firstReady = taskFixture('com.alpha', 'baseline', 'b', {
      version: '1.0.0',
    });
    const secondReady = taskFixture('com.alpha', 'baseline', 'c', {
      version: '2.0.0',
    });
    const storage = storageFor(config);
    storage.upsertTask(firstReady, 'completed-accepted');
    let dispatched: PlannedTask[] = [];
    const result = await runBackfill(
      root,
      ['--mode', 'run', '--max-tasks', '1'],
      {
        config,
        storage,
        discovery: discoveryResult([blocked, firstReady, secondReady]),
        controller: async (options) => {
          dispatched = options.tasks;
          return emptyReport({
            dryRun: true,
            dispatched: options.tasks.length,
            accepted: 0,
          });
        },
      },
    );
    expect(result.code).toBe(3);
    expect(dispatched.map((task) => task.taskKey.key)).toEqual([
      secondReady.taskKey.key,
    ]);
  });

  test('checks the benchmark gate before any OMP dispatch', async () => {
    const root = tempRoot();
    const config = configFor(root);
    config.provider.kind = 'omp';
    const tasks = [taskFixture('com.alpha', 'baseline', 'a')];
    const provider = fakeProvider();
    let controllerCalls = 0;
    const result = await runBackfill(
      root,
      ['--mode', 'run', '--max-tasks', '1'],
      {
        config,
        discovery: discoveryResult(tasks),
        provider,
        controller: async () => {
          controllerCalls += 1;
          return emptyReport();
        },
      },
    );
    expect(result.code).toBe(1);
    expect(result.out).toEqual([]);
    const error = parseEnvelope(result.err);
    expect(error).toMatchObject({
      ok: false,
      error: {
        kind: 'failure',
        message: expect.stringContaining('BENCHMARK_GATE_REQUIRED'),
      },
    });
    expect(controllerCalls).toBe(0);
    expect(provider.disposed).toBe(false);
  });

  test('fails closed when inventory discovery failed', async () => {
    const root = tempRoot();
    const result = await runBackfill(root, ['--mode', 'run'], {
      discovery: discoveryResult(
        [],
        [],
        [{ code: 'DISCOVERY_MANIFEST_MISSING', detail: 'manifest is missing' }],
      ),
    });
    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillRunDocument;
    expect(document.inventoryStatus).toBe('failed');
    expect(document.execution).toEqual({
      provider: 'none',
      status: 'empty',
      code: 'DISCOVERY_FAILED',
      message: 'DISCOVERY_MANIFEST_MISSING',
    });
  });
});

describe('backfill apply', () => {
  test('dry-run writes nothing and reports planned changes', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations', observations: [] },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply', '--dry-run'], {
      config,
    });
    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.dryRun).toBe(true);
    expect(document.error).toBeNull();
    expect(document.apps).toHaveLength(1);
    expect(document.apps[0]!.packageName).toBe('com.alpha');
    expect(document.apps[0]!.documents).toBe(1);
    expect(document.apps[0]!.result.changes[0]!.status).toBe('create');
    expect(document.apps[0]!.result.applied).toEqual([]);
    expect(document.totals).toEqual({
      apps: 1,
      tasks: 1,
      documents: 1,
      applied: 0,
      skipped: 0,
    });
    expect(existsSync(join(config.datasetPath, path))).toBe(false);
  });

  test('real apply writes canonical files and preserves base fingerprints', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = observationsPath('com.alpha', task.identity.version);
    const proposal = { documentType: 'observations', observations: [] };
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([{ documentKind: 'observations', document: proposal }]),
    );
    storage.close();

    const first = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(first.code).toBe(0);
    const firstDocument = parseEnvelope(first.out)
      .result as BackfillApplyDocument;
    expect(firstDocument.apps[0]!.result.applied).toEqual([path]);
    expect(readFileSync(join(config.datasetPath, path), 'utf8')).toBe(
      canonicalJson(proposal),
    );

    const second = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(second.code).toBe(0);
    const secondDocument = parseEnvelope(second.out)
      .result as BackfillApplyDocument;
    expect(secondDocument.apps[0]!.result.changes[0]).toMatchObject({
      status: 'unchanged',
      baseSha256: null,
    });
    expect(secondDocument.apps[0]!.result.applied).toEqual([]);
    expect(readFileSync(join(config.datasetPath, path), 'utf8')).toBe(
      canonicalJson(proposal),
    );
  });

  test('applies two apps in deterministic package order', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const beta = taskFixture('com.beta', 'baseline', 'a');
    const alpha = taskFixture('com.alpha', 'baseline', 'b');
    const betaPath = observationsPath('com.beta', beta.identity.version);
    const alphaPath = observationsPath('com.alpha', alpha.identity.version);
    config.apply.allowedPaths = [betaPath, alphaPath];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      beta,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations', app: 'beta' },
        },
      ]),
    );
    seedAccepted(
      storage,
      alpha,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations', app: 'alpha' },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.apps.map((app) => app.packageName)).toEqual([
      'com.alpha',
      'com.beta',
    ]);
    expect(document.totals).toMatchObject({ apps: 2, tasks: 2, applied: 2 });
    expect(existsSync(join(config.datasetPath, alphaPath))).toBe(true);
    expect(existsSync(join(config.datasetPath, betaPath))).toBe(true);
  });

  test('maps observations, coverage-candidate, and coverage proposals', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const obsPath = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [
      obsPath,
      'apps/com.alpha/coverage-candidates.json',
      'apps/com.alpha/coverage.json',
    ];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations' },
        },
        {
          documentKind: 'coverage-candidate',
          document: { documentType: 'coverage-candidate' },
        },
        {
          documentKind: 'coverage',
          document: { documentType: 'coverage' },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.apps[0]!.documents).toBe(3);
    expect(existsSync(join(config.datasetPath, obsPath))).toBe(true);
    expect(
      existsSync(join(config.datasetPath, 'apps/com.alpha/coverage.json')),
    ).toBe(true);
    expect(
      existsSync(
        join(config.datasetPath, 'apps/com.alpha/coverage-candidates.json'),
      ),
    ).toBe(true);
  });

  test('skips non-allowlisted paths and exits 3', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations' },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(3);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toBeNull();
    expect(document.apps[0]!.documents).toBe(0);
    expect(document.apps[0]!.skipped).toEqual([
      { taskKey: task.taskKey.key, path, reason: 'path-not-allowlisted' },
    ]);
    expect(document.totals).toMatchObject({ documents: 0, skipped: 1 });
    expect(existsSync(join(config.datasetPath, path))).toBe(false);
  });

  test('conflicting documents for one path error before writing anything', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const firstTask = taskFixture('com.alpha', 'baseline', 'a');
    const secondTask = taskFixture('com.alpha', 'correction', 'b');
    const path = observationsPath('com.alpha', firstTask.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      firstTask,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations', revision: 1 },
        },
      ]),
    );
    seedAccepted(
      storage,
      secondTask,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations', revision: 2 },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toMatchObject({
      code: 'apply-failed',
      message: expect.stringContaining('conflicting documents for path'),
    });
    expect(document.apps).toEqual([]);
    expect(existsSync(join(config.datasetPath, path))).toBe(false);
  });

  test('stale base is refused before writes', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const reviewedBase = 'a'.repeat(64);
    const task = taskFixture('com.alpha', 'baseline', 'a', {
      inputs: [
        {
          kind: 'prior-accepted',
          path: 'insights/apps/com.alpha/1-0-0/observations.json',
          revision: null,
          sha256: reviewedBase,
        },
      ],
    });
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const absolute = join(config.datasetPath, path);
    mkdirSync(dirname(absolute), { recursive: true });
    const currentBytes = canonicalJson({
      documentType: 'observations',
      revision: 'current',
    });
    writeFileSync(absolute, currentBytes, 'utf8');
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations', revision: 'next' },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toMatchObject({
      code: 'stale-base',
      message: expect.stringContaining('stale base'),
    });
    expect(document.apps).toEqual([]);
    expect(readFileSync(absolute, 'utf8')).toBe(currentBytes);
  });

  test('updates using the reviewed prior-accepted base', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const oldDocument = {
      documentType: 'observations',
      revision: 'old',
    };
    const newDocument = {
      documentType: 'observations',
      revision: 'new',
    };
    const oldBytes = canonicalJson(oldDocument);
    const reviewedBase = sha256Hex(oldBytes);
    const task = taskFixture('com.alpha', 'baseline', 'a', {
      inputs: [
        {
          kind: 'prior-accepted',
          path: 'insights/apps/com.alpha/1-0-0/observations.json',
          revision: null,
          sha256: reviewedBase,
        },
      ],
    });
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const absolute = join(config.datasetPath, path);
    mkdirSync(dirname(absolute), { recursive: true });
    writeFileSync(absolute, oldBytes, 'utf8');
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([{ documentKind: 'observations', document: newDocument }]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.apps[0]!.result.changes[0]).toMatchObject({
      path,
      status: 'update',
      baseSha256: reviewedBase,
    });
    expect(document.apps[0]!.result.applied).toEqual([path]);
    expect(readFileSync(absolute, 'utf8')).toBe(canonicalJson(newDocument));
  });

  test('coverage-candidate update uses the prior-document reviewed base', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const oldDocument = {
      documentType: 'coverage-candidate',
      revision: 'old',
    };
    const newDocument = {
      documentType: 'coverage-candidate',
      revision: 'new',
    };
    const path = 'apps/com.alpha/coverage-candidates.json';
    const reviewedBase = sha256Hex(canonicalJson(oldDocument));
    const task = taskFixture('com.alpha', 'baseline', 'a', {
      inputs: [
        {
          kind: 'prior-document',
          path: `insights/${path}`,
          revision: null,
          sha256: reviewedBase,
        },
      ],
    });
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const absolute = join(config.datasetPath, path);
    mkdirSync(dirname(absolute), { recursive: true });
    writeFileSync(absolute, canonicalJson(oldDocument), 'utf8');
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        { documentKind: 'coverage-candidate', document: newDocument },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.apps[0]!.result.changes[0]).toMatchObject({
      path,
      status: 'update',
      baseSha256: reviewedBase,
    });
    expect(document.apps[0]!.result.applied).toEqual([path]);
    expect(readFileSync(absolute, 'utf8')).toBe(canonicalJson(newDocument));
  });

  test('coverage-candidate update with a mismatched prior-document base is refused', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const currentDocument = {
      documentType: 'coverage-candidate',
      revision: 'current',
    };
    const newDocument = {
      documentType: 'coverage-candidate',
      revision: 'new',
    };
    const path = 'apps/com.alpha/coverage-candidates.json';
    const reviewedBase = sha256Hex(
      canonicalJson({ documentType: 'coverage-candidate', revision: 'old' }),
    );
    const task = taskFixture('com.alpha', 'baseline', 'a', {
      inputs: [
        {
          kind: 'prior-document',
          path: `insights/${path}`,
          revision: null,
          sha256: reviewedBase,
        },
      ],
    });
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const absolute = join(config.datasetPath, path);
    mkdirSync(dirname(absolute), { recursive: true });
    const currentBytes = canonicalJson(currentDocument);
    writeFileSync(absolute, currentBytes, 'utf8');
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        { documentKind: 'coverage-candidate', document: newDocument },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toMatchObject({
      code: 'stale-base',
      message: expect.stringContaining('stale base'),
    });
    expect(document.apps).toEqual([]);
    expect(readFileSync(absolute, 'utf8')).toBe(currentBytes);
  });

  test('coverage create without a prior-document still works', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = 'apps/com.alpha/coverage.json';
    const documentValue = { documentType: 'coverage', candidates: [] };
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([{ documentKind: 'coverage', document: documentValue }]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.apps[0]!.result.changes[0]).toMatchObject({
      path,
      status: 'create',
      baseSha256: null,
    });
    expect(document.apps[0]!.result.applied).toEqual([path]);
    expect(readFileSync(join(config.datasetPath, path), 'utf8')).toBe(
      canonicalJson(documentValue),
    );
  });

  test('stale create is refused when the file already exists', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const absolute = join(config.datasetPath, path);
    mkdirSync(dirname(absolute), { recursive: true });
    const currentBytes = canonicalJson({
      documentType: 'observations',
      revision: 'current',
    });
    writeFileSync(absolute, currentBytes, 'utf8');
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations', revision: 'next' },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toMatchObject({
      code: 'stale-base',
      message: expect.stringContaining('stale create'),
    });
    expect(document.apps).toEqual([]);
    expect(readFileSync(absolute, 'utf8')).toBe(currentBytes);
  });

  test('already-equal reapply reports unchanged without rewriting', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = observationsPath('com.alpha', task.identity.version);
    const proposal = { documentType: 'observations', observations: [] };
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const absolute = join(config.datasetPath, path);
    mkdirSync(dirname(absolute), { recursive: true });
    const bytes = canonicalJson(proposal);
    writeFileSync(absolute, bytes, 'utf8');
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([{ documentKind: 'observations', document: proposal }]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.apps[0]!.result.changes[0]).toMatchObject({
      path,
      status: 'unchanged',
    });
    expect(document.apps[0]!.result.applied).toEqual([]);
    expect(readFileSync(absolute, 'utf8')).toBe(bytes);
  });

  test('unresolved accepted tasks are skipped with their reason', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a', {
      unresolvedReasons: ['DISCOVERY_ARTIFACT_EVIDENCE_INVALID'],
    });
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations' },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(3);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.apps[0]!.tasks).toBe(1);
    expect(document.apps[0]!.documents).toBe(0);
    expect(document.apps[0]!.skipped).toEqual([
      {
        taskKey: task.taskKey.key,
        path,
        reason: 'DISCOVERY_ARTIFACT_EVIDENCE_INVALID',
      },
    ]);
    expect(existsSync(join(config.datasetPath, path))).toBe(false);
  });

  test('cap skips an unchanged prefix and reaches a later task', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const unchangedTask = taskFixture('com.alpha', 'baseline', 'a', {
      version: '1.0.0',
    });
    const laterTask = taskFixture('com.alpha', 'baseline', 'b', {
      version: '2.0.0',
    });
    const unchangedPath = observationsPath(
      'com.alpha',
      unchangedTask.identity.version,
    );
    const laterPath = observationsPath('com.alpha', laterTask.identity.version);
    const unchangedDocument = {
      documentType: 'observations',
      version: '1.0.0',
    };
    const laterDocument = { documentType: 'observations', version: '2.0.0' };
    config.apply.allowedPaths = [unchangedPath, laterPath];
    mkdirSync(config.datasetPath, { recursive: true });
    const absolute = join(config.datasetPath, unchangedPath);
    mkdirSync(dirname(absolute), { recursive: true });
    writeFileSync(absolute, canonicalJson(unchangedDocument), 'utf8');
    const storage = storageFor(config);
    seedAccepted(
      storage,
      unchangedTask,
      outputWith([
        { documentKind: 'observations', document: unchangedDocument },
      ]),
    );
    seedAccepted(
      storage,
      laterTask,
      outputWith([{ documentKind: 'observations', document: laterDocument }]),
    );
    storage.close();

    const result = await runBackfill(
      root,
      ['--mode', 'apply', '--max-tasks', '1'],
      { config },
    );
    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.apps[0]!.tasks).toBe(2);
    expect(document.apps[0]!.documents).toBe(2);
    expect(document.apps[0]!.result.applied).toEqual([laterPath]);
    expect(
      document.apps[0]!.result.changes.map((change) => [
        change.path,
        change.status,
      ]),
    ).toEqual([
      [unchangedPath, 'unchanged'],
      [laterPath, 'create'],
    ]);
    expect(existsSync(join(config.datasetPath, laterPath))).toBe(true);
  });

  test('requested empty app appears with zero deltas and exits 3', async () => {
    const root = tempRoot();
    const config = configFor(root);
    mkdirSync(config.datasetPath, { recursive: true });

    const result = await runBackfill(
      root,
      ['--mode', 'apply', '--app', 'com.alpha'],
      { config },
    );
    expect(result.code).toBe(3);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.apps).toEqual([
      {
        packageName: 'com.alpha',
        tasks: 0,
        documents: 0,
        result: { changes: [], applied: [], skipped: [] },
        skipped: [],
      },
    ]);
    expect(document.totals).toMatchObject({ apps: 1, documents: 0 });
    expect(readdirSync(config.datasetPath)).toEqual([]);
  });

  test('base fingerprint mismatch fails before writing anything', () => {
    const root = tempRoot();
    const dataset = join(root, 'insights');
    const path = 'apps/com.alpha/1-0-0/observations.json';
    const absolute = join(dataset, path);
    mkdirSync(dirname(absolute), { recursive: true });
    const original = canonicalJson({ documentType: 'observations' });
    writeFileSync(absolute, original, 'utf8');

    expect(() =>
      applyDocuments({
        datasetPath: dataset,
        documents: [
          {
            path,
            baseSha256: '0'.repeat(64),
            document: { documentType: 'observations', changed: true },
          },
        ],
        allowedPaths: [path],
        dryRun: false,
      }),
    ).toThrow(/base fingerprint mismatch/);
    expect(readFileSync(absolute, 'utf8')).toBe(original);
  });

  test('no accepted results exits 0 with empty totals and no writes', async () => {
    const root = tempRoot();
    const config = configFor(root);
    mkdirSync(config.datasetPath, { recursive: true });

    const result = await runBackfill(root, ['--mode', 'apply'], { config });
    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document).toMatchObject({
      kind: 'insights-backfill-apply',
      dryRun: false,
      apps: [],
      totals: {
        apps: 0,
        tasks: 0,
        documents: 0,
        applied: 0,
        skipped: 0,
      },
      error: null,
    });
    expect(readdirSync(config.datasetPath)).toEqual([]);
  });

  test('invalid document is rejected by the validator seam before writes', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations' },
        },
      ]),
    );
    storage.close();

    const calls: Array<{
      datasetRoot: string;
      documents: Array<{ path: string; document: unknown }>;
    }> = [];
    let writtenDuringValidation = false;
    const result = await runBackfill(root, ['--mode', 'apply'], {
      config,
      validateDocuments: (datasetRoot, documents) => {
        calls.push({ datasetRoot, documents });
        writtenDuringValidation = existsSync(join(config.datasetPath, path));
        return { ok: false, reasons: ['observations must be an array'] };
      },
    });

    expect(calls).toHaveLength(1);
    expect(calls[0]!.datasetRoot).toBe(config.datasetPath);
    expect(calls[0]!.documents.map((entry) => entry.path)).toEqual([path]);
    expect(writtenDuringValidation).toBe(false);
    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toMatchObject({ code: 'invalid-document' });
    expect(document.error!.message).toContain('observations must be an array');
    expect(document.apps).toEqual([]);
    expect(existsSync(join(config.datasetPath, path))).toBe(false);
  });

  test('validator reasons never surface absolute dataset paths', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations' },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], {
      config,
      validateDocuments: () => ({
        ok: false,
        reasons: [
          `${join(config.datasetPath, path)}: duplicate observation ids`,
        ],
      }),
    });

    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toMatchObject({ code: 'invalid-document' });
    expect(document.error!.message).toContain('duplicate observation ids');
    expect(document.error!.message).toContain('<dataset>');
    expect(document.error!.message).not.toContain(config.datasetPath);
    expect(existsSync(join(config.datasetPath, path))).toBe(false);
  });

  test('dry run reports invalid documents without writes', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations' },
        },
      ]),
    );
    storage.close();

    let calls = 0;
    const result = await runBackfill(root, ['--mode', 'apply', '--dry-run'], {
      config,
      validateDocuments: () => {
        calls += 1;
        return { ok: false, reasons: ['decisions must be an array'] };
      },
    });

    expect(calls).toBe(1);
    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.dryRun).toBe(true);
    expect(document.error).toMatchObject({ code: 'invalid-document' });
    expect(document.error!.message).toContain('decisions must be an array');
    expect(document.apps).toEqual([]);
    expect(readdirSync(config.datasetPath)).toEqual([]);
  });

  test('unavailable validator engine fails closed without partial writes', async () => {
    const root = tempRoot();
    const config = configFor(root);
    const task = taskFixture('com.alpha', 'baseline', 'a');
    const path = observationsPath('com.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    mkdirSync(config.datasetPath, { recursive: true });
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations' },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], {
      config,
      realValidator: true,
    });

    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toMatchObject({ code: 'invalid-document' });
    expect(document.error!.message).toContain(
      'document validation engine unavailable',
    );
    expect(document.error!.message).not.toContain(root);
    expect(document.apps).toEqual([]);
    expect(readdirSync(config.datasetPath)).toEqual([]);
  });

  test('real validator script accepts a canonical observation document', async () => {
    const repoRoot = resolve(import.meta.dir, '../../..');
    const root = tempRoot();
    const config = configFor(root);
    config.datasetPath = join(repoRoot, 'insights');
    const task = taskFixture('com.example.alpha', 'baseline', 'e');
    const path = observationsPath('com.example.alpha', task.identity.version);
    config.apply.allowedPaths = [path];
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: {
            documentType: 'observations',
            schemaVersion: 1,
            packageName: 'com.example.alpha',
            versionName: task.identity.version,
            versionCode: null,
            observations: [],
            decisions: [],
          },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply', '--dry-run'], {
      config,
      realValidator: true,
    });

    expect(result.code).toBe(0);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toBeNull();
    expect(document.apps[0]!.result.changes[0]!.status).toBe('create');
    expect(document.apps[0]!.result.applied).toEqual([]);
    expect(existsSync(join(config.datasetPath, path))).toBe(false);
  });

  test('real validator script rejects an invalid document before writes', async () => {
    const repoRoot = resolve(import.meta.dir, '../../..');
    const root = tempRoot();
    const config = configFor(root);
    config.datasetPath = join(repoRoot, 'insights');
    const task = taskFixture('com.example.invalid', 'baseline', 'f');
    const path = observationsPath('com.example.invalid', task.identity.version);
    config.apply.allowedPaths = [path];
    const storage = storageFor(config);
    seedAccepted(
      storage,
      task,
      outputWith([
        {
          documentKind: 'observations',
          document: { documentType: 'observations' },
        },
      ]),
    );
    storage.close();

    const result = await runBackfill(root, ['--mode', 'apply'], {
      config,
      realValidator: true,
    });

    expect(result.code).toBe(1);
    const document = parseEnvelope(result.out).result as BackfillApplyDocument;
    expect(document.error).toMatchObject({ code: 'invalid-document' });
    expect(document.error!.message).toContain('Invalid insights document');
    expect(document.error!.message).not.toContain(repoRoot);
    expect(document.apps).toEqual([]);
    expect(existsSync(join(config.datasetPath, path))).toBe(false);
  });
});

describe('backfill inventory helpers', () => {
  test('detects fatal inventory diagnostics even when tasks exist', () => {
    expect(
      inventoryFailureCodes({
        tasks: [],
        skipped: [],
        diagnostics: [
          { code: 'DISCOVERY_MANIFEST_UNPARSEABLE', detail: 'bad json' },
        ],
      }),
    ).toEqual(['DISCOVERY_MANIFEST_UNPARSEABLE']);
    expect(
      inventoryFailureCodes({
        tasks: [taskFixture('com.alpha', 'baseline', 'a')],
        skipped: [],
        diagnostics: [
          { code: 'DISCOVERY_MANIFEST_UNPARSEABLE', detail: 'bad json' },
        ],
      }),
    ).toEqual(['DISCOVERY_MANIFEST_UNPARSEABLE']);
    expect(
      inventoryFailureCodes({
        tasks: [],
        skipped: [],
        diagnostics: [{ code: 'DISCOVERY_REGISTRY_MISSING', detail: 'x' }],
      }),
    ).toEqual(['DISCOVERY_REGISTRY_MISSING']);
  });
});

describe('backfill CLI validation', () => {
  test('rejects missing or invalid mode and invalid max-tasks', async () => {
    const root = tempRoot();
    const missing = await runBackfill(root, []);
    expect(missing.code).toBe(2);
    expect(parseEnvelope(missing.err)).toMatchObject({
      ok: false,
      error: { kind: 'usage' },
    });
    const invalid = await runBackfill(root, ['--mode', 'publish']);
    expect(invalid.code).toBe(2);
    const maxTasks = await runBackfill(root, [
      '--mode',
      'plan',
      '--max-tasks',
      '0',
    ]);
    expect(maxTasks.code).toBe(2);
  });
});
