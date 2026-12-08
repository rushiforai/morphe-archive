import { describe, expect, test } from 'bun:test';
import { mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import {
  assessOutputRisk,
  isSampledForReview,
  parseReviewDecision,
  reviewSampleBucket,
  runController,
  worstCaseTokensPerTask,
} from './controller';
import { createStorage } from './storage';
import type { InsightsStorage } from './storage';
import { computeTaskKey } from './taskkey';
import type {
  Clock,
  EvidencePacket,
  ModelRole,
  OutputValidator,
  PacketBuilder,
  PlannedTask,
  ProviderJobRequest,
  ProviderJobResult,
  ReviewConfig,
  ReviewProvider,
  RunEvent,
  TaskIdentity,
  UsageRecord,
  WorkerOutput,
} from './types';

class FakeClock implements Clock {
  private current: number;

  constructor(start = 1_000) {
    this.current = start;
  }

  nowMs(): number {
    return this.current;
  }

  advance(ms: number): void {
    this.current += ms;
  }
}

type ScriptedResult =
  | ProviderJobResult
  | ((
      request: ProviderJobRequest,
    ) => ProviderJobResult | Promise<ProviderJobResult>);

class ScriptedProvider implements ReviewProvider {
  readonly kind = 'fake' as const;
  readonly calls: ProviderJobRequest[] = [];
  private readonly scripts: ScriptedResult[] = [];

  enqueue(result: ScriptedResult): this {
    this.scripts.push(result);
    return this;
  }

  async run(request: ProviderJobRequest): Promise<ProviderJobResult> {
    this.calls.push(request);
    const script = this.scripts.shift();
    if (!script)
      throw new Error(`no scripted provider result for role ${request.role}`);
    return typeof script === 'function' ? script(request) : script;
  }

  async dispose(): Promise<void> {
    // Injected fake owns no external resources.
  }
}

function identity(
  packageName: string,
  overrides: Partial<TaskIdentity> = {},
): TaskIdentity {
  return {
    packageName,
    version: '1.0.0',
    variant: null,
    reviewType: 'observation',
    classification: 'baseline',
    targetId: 'bf-target',
    predecessorTargetId: null,
    evidenceDigests: ['a'.repeat(64)],
    methodologyVersion: '1',
    registrySubsetDigest: 'b'.repeat(64),
    promptPolicyDigest: 'c'.repeat(64),
    schemaPolicyDigest: 'd'.repeat(64),
    ...overrides,
  };
}

function makeTask(
  packageName: string,
  overrides: Partial<PlannedTask> = {},
): PlannedTask {
  const taskIdentity = identity(packageName);
  return {
    identity: taskIdentity,
    taskKey: computeTaskKey(taskIdentity),
    dependencyKeys: [],
    unresolvedReasons: [],
    inputs: [],
    ...overrides,
  };
}

function makeConfig(
  limits: Partial<ReviewConfig['limits']> = {},
): ReviewConfig {
  return {
    schemaVersion: 1,
    datasetPath: '/tmp/insights-dataset',
    manifestPath: '/tmp/insights-manifest.json',
    storagePath: ':memory:',
    provider: {
      kind: 'fake',
      roles: {
        extractor: { selector: 'fake/extractor' },
        analyst: { selector: 'fake/analyst' },
        reviewer: { selector: 'fake/reviewer' },
      },
      workDir: '/tmp/insights-work',
    },
    benchmarkGate: null,
    limits: {
      concurrency: 2,
      maxTasksPerRun: 10,
      maxRequestsPerAttempt: 2,
      maxToolCallsPerAttempt: 0,
      maxInputTokensPerRequest: 1000,
      maxOutputTokensPerRequest: 500,
      maxCostUsdPerRun: null,
      maxRetriesPerTask: 2,
      wallTimeMsPerRun: 600_000,
      wallTimeMsPerAttempt: 5_000,
      reviewSampling: { rate: 0, seed: 'test-seed' },
      ...limits,
    },
    apply: { allowedPaths: [] },
  };
}

function usage(totalTokens = 10): UsageRecord {
  return {
    requests: 1,
    inputTokens: Math.max(0, totalTokens - 2),
    outputTokens: Math.min(2, totalTokens),
    cacheReadTokens: 0,
    cacheWriteTokens: 0,
    reasoningTokens: 0,
    totalTokens,
    toolCalls: 0,
    costUsd: 0.001,
    costUnknown: false,
  };
}

function workerOutput(overrides: Partial<WorkerOutput> = {}): WorkerOutput {
  return {
    kind: 'observation-proposal',
    proposals: [
      {
        documentKind: 'observations',
        document: {
          documentType: 'observations',
          schemaVersion: 1,
          observations: [{ id: 'obs-controller-fixture-001' }],
        },
        evidenceIds: ['ev-001'],
      },
    ],
    evidenceIds: ['ev-001'],
    requestedEvidence: [],
    uncertainty: { level: 'low', reasons: [] },
    noImpactReason: null,
    notes: null,
    ...overrides,
  };
}

function completedResult(
  rawOutput: string,
  role: ModelRole = 'extractor',
): ProviderJobResult {
  return {
    status: 'completed',
    terminal: true,
    rawOutput,
    usage: usage(),
    resolvedModel: {
      role,
      selector: `fake/${role}`,
      modelId: `fake-${role}-1`,
      usedFallback: false,
    },
    error: null,
  };
}

function failedResult(error = 'provider-error'): ProviderJobResult {
  return {
    status: 'failed',
    terminal: true,
    rawOutput: null,
    usage: usage(5),
    resolvedModel: null,
    error,
  };
}

function nonterminalResult(
  status: 'timeout' | 'cancelled',
  totalTokens = 5,
): ProviderJobResult {
  return {
    status,
    terminal: false,
    rawOutput: null,
    usage: usage(totalTokens),
    resolvedModel: null,
    error: 'aborted',
  };
}

function reviewDecision(
  decision: 'accept' | 'reject' | 'defer',
  reasons: string[] = [],
): string {
  return JSON.stringify({ decision, reasons });
}

const buildPacket: PacketBuilder = async (
  task: PlannedTask,
): Promise<EvidencePacket> => ({
  packetId: `packet-${task.taskKey.key}`,
  taskKey: task.taskKey.key,
  createdAtIso: '2026-01-01T00:00:00.000Z',
  priorAccepted: null,
  selectedDiff: [],
  sourceSnapshots: [],
  metadataSubset: null,
  registrySubset: null,
  evidenceIndex: [],
  caps: {
    maxTotalBytes: 1_000,
    maxSnapshotsPerPacket: 2,
    maxDiffEntriesPerPacket: 2,
    maxBytesPerSnapshot: 500,
  },
  limitations: [],
});

const validateOutput: OutputValidator = (_task, rawOutput) => {
  try {
    const parsed = JSON.parse(rawOutput) as unknown;
    if (
      parsed === null ||
      typeof parsed !== 'object' ||
      Array.isArray(parsed)
    ) {
      return {
        status: 'schema-violation',
        output: null,
        reasons: ['not-an-object'],
      };
    }
    return { status: 'valid', output: parsed as WorkerOutput, reasons: [] };
  } catch {
    return { status: 'invalid-json', output: null, reasons: ['invalid-json'] };
  }
};

interface HarnessOptions {
  tasks: PlannedTask[];
  provider: ScriptedProvider;
  storage?: InsightsStorage;
  limits?: Partial<ReviewConfig['limits']>;
  clock?: FakeClock;
  dryRun?: boolean;
  validateOutput?: OutputValidator;
  onEvent?: (event: RunEvent) => void;
}

async function runHarness(options: HarnessOptions) {
  const storage = options.storage ?? createStorage(':memory:');
  const clock = options.clock ?? new FakeClock();
  const config = makeConfig(options.limits);
  const report = await runController({
    config,
    storage,
    tasks: options.tasks,
    provider: options.provider,
    buildPacket,
    validateOutput: options.validateOutput ?? validateOutput,
    dryRun: options.dryRun,
    onEvent: options.onEvent,
    clock,
  });
  return { report, storage, clock, config };
}

describe('controller: dispatch and dedup', () => {
  test('accepts low-risk work, persists the result and records the decision', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider().enqueue(
      completedResult(JSON.stringify(workerOutput())),
    );
    const { report, storage } = await runHarness({ tasks: [task], provider });
    try {
      expect(report.dryRun).toBe(false);
      expect(report.dispatched).toBe(1);
      expect(report.accepted).toBe(1);
      expect(report.rejected).toBe(0);
      expect(report.failed).toBe(0);
      expect(report.budget.measured).toBe(10);
      expect(provider.calls).toHaveLength(1);
      expect(provider.calls[0]!.role).toBe('extractor');
      expect(storage.getTask(task.taskKey.key)?.state).toBe(
        'completed-accepted',
      );
      const ledger = storage.exportLedger() as {
        results: unknown[];
        reviews: Array<{ decision: string }>;
      };
      expect(ledger.results).toHaveLength(1);
      expect(ledger.reviews[0]!.decision).toBe('accept');
      expect(report.events.map((event) => event.kind)).toEqual(
        expect.arrayContaining([
          'run-started',
          'task-claimed',
          'task-dispatched',
          'task-completed',
          'run-finished',
        ]),
      );
    } finally {
      storage.close();
    }
  });

  test('never auto-accepts a validator-approved output that violates the contract', async () => {
    const task = makeTask('com.example.app');
    const invalid = workerOutput({ proposals: [], evidenceIds: [] });
    const provider = new ScriptedProvider().enqueue(
      completedResult(JSON.stringify(invalid)),
    );
    const laxValidator: OutputValidator = (_task, rawOutput) => ({
      status: 'valid',
      output: JSON.parse(rawOutput) as WorkerOutput,
      reasons: [],
    });
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      validateOutput: laxValidator,
    });
    try {
      expect(report.accepted).toBe(0);
      expect(report.failed).toBe(1);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('failed');
      const ledger = storage.exportLedger() as {
        results: Array<{ validationStatus: string }>;
      };
      expect(ledger.results[0]!.validationStatus).toBe(
        'missing-required-field',
      );
      expect(
        report.events.some(
          (event) =>
            event.kind === 'task-failed' &&
            event.detail.includes('validation-failed'),
        ),
      ).toBe(true);
    } finally {
      storage.close();
    }
  });

  test('dispatches a duplicate content-addressed task only once', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider().enqueue(
      completedResult(JSON.stringify(workerOutput())),
    );
    const { report, storage } = await runHarness({
      tasks: [task, task],
      provider,
    });
    try {
      expect(report.dispatched).toBe(1);
      expect(provider.calls).toHaveLength(1);
      expect(storage.listTasks('all')).toHaveLength(1);
    } finally {
      storage.close();
    }
  });

  test('dry run plans without provider calls or storage mutation', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider();
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      dryRun: true,
    });
    try {
      expect(report.dryRun).toBe(true);
      expect(report.runId).toBe(0);
      expect(report.dispatched).toBe(1);
      expect(report.accepted).toBe(0);
      expect(provider.calls).toHaveLength(0);
      expect(storage.listTasks('all')).toHaveLength(0);
      expect(report.budget.reserved).toBe(worstCaseTokensPerTask(makeConfig()));
    } finally {
      storage.close();
    }
  });
});

describe('controller: dependency ordering', () => {
  test('a dependent waits for its dependency even when it would sort first', async () => {
    const dependency = makeTask('com.example.zzz');
    const dependent = makeTask('com.example.aaa', {
      dependencyKeys: [dependency.taskKey.key],
    });
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(workerOutput())))
      .enqueue(completedResult(JSON.stringify(workerOutput())));
    const { report, storage } = await runHarness({
      tasks: [dependent, dependency],
      provider,
    });
    try {
      expect(report.accepted).toBe(2);
      expect(provider.calls.map((call) => call.taskKey)).toEqual([
        dependency.taskKey.key,
        dependent.taskKey.key,
      ]);
      expect(storage.getTask(dependent.taskKey.key)?.state).toBe(
        'completed-accepted',
      );
    } finally {
      storage.close();
    }
  });

  test('a dependent stays pending when its dependency fails terminally', async () => {
    const dependency = makeTask('com.example.zzz');
    const dependent = makeTask('com.example.aaa', {
      dependencyKeys: [dependency.taskKey.key],
    });
    const provider = new ScriptedProvider().enqueue(failedResult());
    const { report, storage } = await runHarness({
      tasks: [dependent, dependency],
      provider,
      limits: { maxRetriesPerTask: 0 },
    });
    try {
      expect(report.dispatched).toBe(1);
      expect(report.failed).toBe(1);
      expect(provider.calls).toHaveLength(1);
      expect(storage.getTask(dependency.taskKey.key)?.state).toBe('failed');
      expect(storage.getTask(dependent.taskKey.key)?.state).toBe('pending');
    } finally {
      storage.close();
    }
  });
});

describe('controller: retries and failures', () => {
  test('retries a terminal provider failure maxRetries times and then fails', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider()
      .enqueue(failedResult('first'))
      .enqueue(failedResult('second'))
      .enqueue(failedResult('third'));
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      limits: { maxRetriesPerTask: 2 },
    });
    try {
      expect(report.dispatched).toBe(3);
      expect(report.retried).toBe(2);
      expect(report.failed).toBe(1);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('failed');
      expect(storage.summary().attempts.expired).toBe(0);
    } finally {
      storage.close();
    }
  });

  test('a provider outage defers work to pending instead of failing it', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider().enqueue(() => {
      throw new Error('provider offline');
    });
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      limits: { maxTasksPerRun: 1 },
    });
    try {
      expect(report.dispatched).toBe(1);
      expect(report.failed).toBe(0);
      expect(report.retried).toBe(1);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('pending');
      expect(
        report.events.some((event) => event.kind === 'provider-outage'),
      ).toBe(true);
    } finally {
      storage.close();
    }
  });

  test('a malformed result is persisted as validation-failed and never acknowledged', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider().enqueue(
      completedResult('not-json'),
    );
    const { report, storage } = await runHarness({ tasks: [task], provider });
    try {
      expect(report.dispatched).toBe(1);
      expect(report.failed).toBe(1);
      expect(report.accepted).toBe(0);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('failed');
      const ledger = storage.exportLedger() as {
        results: Array<{ validationStatus: string }>;
        reviews: unknown[];
      };
      expect(ledger.results[0]!.validationStatus).toBe('invalid-json');
      expect(ledger.reviews).toHaveLength(0);
      expect(
        report.events.some((event) => event.kind === 'task-completed'),
      ).toBe(false);
      expect(report.events.some((event) => event.kind === 'task-failed')).toBe(
        true,
      );
    } finally {
      storage.close();
    }
  });

  test('persists the result before emitting the completion acknowledgement', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider().enqueue(
      completedResult(JSON.stringify(workerOutput())),
    );
    const storage = createStorage(':memory:');
    let observed: { results: number; reviews: number; state: string } | null =
      null;
    try {
      await runHarness({
        tasks: [task],
        provider,
        storage,
        onEvent: (event) => {
          if (event.kind !== 'task-completed') return;
          const ledger = storage.exportLedger() as {
            results: unknown[];
            reviews: unknown[];
          };
          observed = {
            results: ledger.results.length,
            reviews: ledger.reviews.length,
            state: storage.getTask(task.taskKey.key)?.state ?? 'missing',
          };
        },
      });
      expect(observed).not.toBeNull();
      expect(observed!.results).toBe(1);
      expect(observed!.reviews).toBe(1);
      expect(observed!.state).toBe('completed-accepted');
    } finally {
      storage.close();
    }
  });
});

describe('controller: outage and deferral bounds', () => {
  test('a nonterminal timeout or cancellation defers instead of acknowledging a result', async () => {
    for (const status of ['timeout', 'cancelled'] as const) {
      const task = makeTask('com.example.app');
      const storage = createStorage(':memory:');
      const provider = new ScriptedProvider().enqueue(
        nonterminalResult(status),
      );
      try {
        const { report } = await runHarness({
          tasks: [task],
          provider,
          storage,
          limits: { maxTasksPerRun: 1 },
        });
        expect(report.dispatched).toBe(1);
        expect(report.retried).toBe(1);
        expect(report.failed).toBe(0);
        expect(report.accepted).toBe(0);
        expect(storage.getTask(task.taskKey.key)?.state).toBe('pending');
        expect(
          report.events.some((event) => event.kind === 'provider-outage'),
        ).toBe(true);
        expect(
          report.events.some(
            (event) =>
              event.kind === 'task-completed' || event.kind === 'task-rejected',
          ),
        ).toBe(false);
        const ledger = storage.exportLedger() as { results: unknown[] };
        expect(ledger.results).toHaveLength(0);
      } finally {
        storage.close();
      }
    }
  });

  test('exhausting the deferral bound blocks the task', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider()
      .enqueue(nonterminalResult('timeout'))
      .enqueue(nonterminalResult('timeout'));
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      limits: { maxRetriesPerTask: 0, concurrency: 1 },
    });
    try {
      expect(report.dispatched).toBe(2);
      expect(report.failed).toBe(0);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('blocked');
      expect(
        report.events.some(
          (event) =>
            event.kind === 'task-blocked' &&
            event.detail.includes('provider-outage retries exhausted'),
        ),
      ).toBe(true);
      const ledger = storage.exportLedger() as { results: unknown[] };
      expect(ledger.results).toHaveLength(0);
    } finally {
      storage.close();
    }
  });

  test('a rate-limit style terminal failure is retried as deferral before failing', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider().enqueue(
      failedResult('rate-limit:429'),
    );
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      limits: { maxRetriesPerTask: 1, maxTasksPerRun: 1 },
    });
    try {
      expect(report.dispatched).toBe(1);
      expect(report.retried).toBe(1);
      expect(report.failed).toBe(0);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('pending');
      expect(
        report.events.some(
          (event) =>
            event.kind === 'task-blocked' &&
            event.detail.includes('retry 1/1 queued'),
        ),
      ).toBe(true);
    } finally {
      storage.close();
    }
  });
});

describe('controller: lease staleness', () => {
  test('rejects a result from an expired lease and reclaims the task once', async () => {
    const task = makeTask('com.example.app');
    const storage = createStorage(':memory:');
    const clock = new FakeClock();
    const provider = new ScriptedProvider()
      .enqueue(() => {
        // Expire the in-flight lease mid-call, as a concurrent reclaim would.
        clock.advance(300);
        storage.expireLeases(clock.nowMs());
        return completedResult(JSON.stringify(workerOutput()));
      })
      .enqueue(completedResult(JSON.stringify(workerOutput())));
    try {
      const { report } = await runHarness({
        tasks: [task],
        provider,
        storage,
        clock,
        limits: { concurrency: 1, wallTimeMsPerAttempt: 100 },
      });
      expect(report.dispatched).toBe(2);
      expect(report.accepted).toBe(1);
      expect(report.rejected).toBe(0);
      expect(
        report.events.some((event) => event.kind === 'stale-result-rejected'),
      ).toBe(true);
      expect(
        report.events
          .filter((event) => event.kind === 'task-claimed')
          .map((event) => event.taskKey),
      ).toEqual([task.taskKey.key, task.taskKey.key]);
      const summary = storage.summary();
      expect(summary.attempts.expired).toBe(1);
      expect(summary.attempts.total).toBe(2);
      const ledger = storage.exportLedger() as { results: unknown[] };
      // Only the re-claimed attempt's result was persisted.
      expect(ledger.results).toHaveLength(1);
      expect(storage.getTask(task.taskKey.key)?.state).toBe(
        'completed-accepted',
      );
    } finally {
      storage.close();
    }
  });
});

describe('controller: budget enforcement', () => {
  test('stops scheduling at the token cap and reports the limit', async () => {
    const first = makeTask('com.example.aaa');
    const second = makeTask('com.example.zzz');
    const storage = createStorage(':memory:', { tokenCap: 4_600 });
    const provider = new ScriptedProvider().enqueue(
      completedResult(JSON.stringify(workerOutput())),
    );
    const { report } = await runHarness({
      tasks: [first, second],
      provider,
      storage,
      limits: { concurrency: 2 },
    });
    try {
      expect(worstCaseTokensPerTask(makeConfig())).toBe(4_500);
      expect(report.dispatched).toBe(1);
      expect(report.budget.cap).toBe(4_600);
      expect(report.events.some((event) => event.kind === 'budget-limit')).toBe(
        true,
      );
      expect(provider.calls).toHaveLength(1);
    } finally {
      storage.close();
    }
  });

  test('stops scheduling when measured known cost reaches the cap', async () => {
    const first = makeTask('com.example.aaa');
    const second = makeTask('com.example.zzz');
    const provider = new ScriptedProvider().enqueue(
      completedResult(JSON.stringify(workerOutput())),
    );
    const { report, storage } = await runHarness({
      tasks: [first, second],
      provider,
      limits: { concurrency: 1, maxCostUsdPerRun: 0.0005 },
    });
    try {
      expect(report.dispatched).toBe(1);
      expect(provider.calls).toHaveLength(1);
      expect(
        report.events.some(
          (event) =>
            event.kind === 'budget-limit' &&
            event.detail.includes('cost-budget-limit'),
        ),
      ).toBe(true);
      expect(storage.getTask(second.taskKey.key)?.state).toBe('pending');
    } finally {
      storage.close();
    }
  });

  test('discloses unknown pricing in the run budget report', async () => {
    const task = makeTask('com.example.app');
    const priced = completedResult(JSON.stringify(workerOutput()));
    priced.usage = {
      ...usage(10),
      costUsd: null,
      costUnknown: true,
    };
    const provider = new ScriptedProvider().enqueue(priced);
    const { report, storage } = await runHarness({ tasks: [task], provider });
    try {
      expect(report.accepted).toBe(1);
      expect(report.budget.costUnknown).toBe(true);
    } finally {
      storage.close();
    }
  });

  test('stops scheduling when the wall-time run cap is reached', async () => {
    const first = makeTask('com.example.aaa');
    const second = makeTask('com.example.zzz');
    const clock = new FakeClock();
    const provider = new ScriptedProvider().enqueue(() => {
      clock.advance(200);
      return completedResult(JSON.stringify(workerOutput()));
    });
    const { report, storage } = await runHarness({
      tasks: [first, second],
      provider,
      clock,
      limits: {
        concurrency: 1,
        wallTimeMsPerRun: 100,
        wallTimeMsPerAttempt: 1_000,
      },
    });
    try {
      expect(report.dispatched).toBe(1);
      expect(provider.calls).toHaveLength(1);
      expect(
        report.events.some(
          (event) =>
            event.kind === 'budget-limit' &&
            event.detail.includes('wall-time-limit'),
        ),
      ).toBe(true);
      expect(storage.getTask(second.taskKey.key)?.state).toBe('pending');
    } finally {
      storage.close();
    }
  });
});

describe('controller: review routing', () => {
  test('risky uncertain output always dispatches an independent reviewer and accepts its decision', async () => {
    const task = makeTask('com.example.app');
    const risky = workerOutput({
      uncertainty: { level: 'high', reasons: ['conflicting evidence'] },
    });
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(risky)))
      .enqueue(
        completedResult(
          reviewDecision('accept', ['evidence supports it']),
          'reviewer',
        ),
      );
    const { report, storage } = await runHarness({ tasks: [task], provider });
    try {
      expect(report.dispatched).toBe(1);
      expect(report.reviewsRequired).toBe(1);
      expect(report.accepted).toBe(1);
      expect(provider.calls.map((call) => call.role)).toEqual([
        'extractor',
        'reviewer',
      ]);
      expect(provider.calls[1]!.instructions).toContain('PROPOSAL_JSON');
      const ledger = storage.exportLedger() as {
        reviews: Array<{ decision: string; reviewerModel: string | null }>;
      };
      expect(ledger.reviews[0]!.decision).toBe('accept');
      expect(ledger.reviews[0]!.reviewerModel).toBe('fake-reviewer-1');
      expect(storage.getTask(task.taskKey.key)?.state).toBe(
        'completed-accepted',
      );
    } finally {
      storage.close();
    }
  });

  test('reviewer rejection marks the task completed-rejected', async () => {
    const task = makeTask('com.example.app');
    const risky = workerOutput({
      uncertainty: { level: 'high', reasons: ['weak evidence'] },
    });
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(risky)))
      .enqueue(
        completedResult(
          reviewDecision('reject', ['unsupported claim']),
          'reviewer',
        ),
      );
    const { report, storage } = await runHarness({ tasks: [task], provider });
    try {
      expect(report.rejected).toBe(1);
      expect(report.accepted).toBe(0);
      expect(storage.getTask(task.taskKey.key)?.state).toBe(
        'completed-rejected',
      );
      expect(
        report.events.some((event) => event.kind === 'task-rejected'),
      ).toBe(true);
    } finally {
      storage.close();
    }
  });

  test('reviewer deferral returns the task to pending within the retry bound', async () => {
    const task = makeTask('com.example.app');
    const risky = workerOutput({
      uncertainty: { level: 'high', reasons: ['needs more evidence'] },
    });
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(risky)))
      .enqueue(
        completedResult(
          reviewDecision('defer', ['missing registry subset']),
          'reviewer',
        ),
      );
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      limits: { maxTasksPerRun: 1 },
    });
    try {
      expect(report.dispatched).toBe(1);
      expect(report.retried).toBe(1);
      expect(report.accepted).toBe(0);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('pending');
      const ledger = storage.exportLedger() as {
        reviews: Array<{ decision: string }>;
      };
      expect(ledger.reviews[0]!.decision).toBe('defer');
    } finally {
      storage.close();
    }
  });

  test('deterministic sampling sends a low-risk proposal to review at rate 1', async () => {
    const task = makeTask('com.example.app');
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(workerOutput())))
      .enqueue(
        completedResult(
          reviewDecision('accept', ['sampled check']),
          'reviewer',
        ),
      );
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      limits: { reviewSampling: { rate: 1, seed: 'seed-1' } },
    });
    try {
      expect(report.reviewsRequired).toBe(1);
      expect(provider.calls.map((call) => call.role)).toEqual([
        'extractor',
        'reviewer',
      ]);
      expect(report.accepted).toBe(1);
    } finally {
      storage.close();
    }
  });

  test('proposed deletions and identity changes force review even at sampling rate 0', async () => {
    const deletionTask = makeTask('com.example.aaa');
    const identityTask = makeTask('com.example.zzz');
    const deletion = workerOutput({
      kind: 'coverage-proposal',
      proposals: [
        {
          documentKind: 'coverage',
          document: {
            documentType: 'app-coverage',
            schemaVersion: 1,
            packageName: 'com.example.aaa',
            coverage: [{ id: 'cov-com-example-aaa-001', status: 'removed' }],
          },
          evidenceIds: ['ev-001'],
        },
      ],
    });
    const identityChange = workerOutput({
      proposals: [
        {
          documentKind: 'observations',
          document: {
            documentType: 'observations',
            schemaVersion: 1,
            packageName: 'com.example.other',
            observations: [{ id: 'obs-controller-identity-001' }],
          },
          evidenceIds: ['ev-001'],
        },
      ],
    });
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(deletion)))
      .enqueue(
        completedResult(reviewDecision('reject', ['out of scope']), 'reviewer'),
      )
      .enqueue(completedResult(JSON.stringify(identityChange)))
      .enqueue(
        completedResult(
          reviewDecision('defer', ['identity needs confirmation']),
          'reviewer',
        ),
      );
    const { report, storage } = await runHarness({
      tasks: [deletionTask, identityTask],
      provider,
      limits: {
        concurrency: 1,
        maxTasksPerRun: 2,
        reviewSampling: { rate: 0, seed: 'seed-1' },
      },
    });
    try {
      expect(report.reviewsRequired).toBe(2);
      expect(provider.calls.map((call) => call.role)).toEqual([
        'extractor',
        'reviewer',
        'extractor',
        'reviewer',
      ]);
      expect(report.rejected).toBe(1);
      expect(report.retried).toBe(1);
      expect(storage.getTask(deletionTask.taskKey.key)?.state).toBe(
        'completed-rejected',
      );
      expect(storage.getTask(identityTask.taskKey.key)?.state).toBe('pending');
    } finally {
      storage.close();
    }
  });

  test('no-change output is reviewed even when the sample excludes it', async () => {
    const task = makeTask('com.example.app');
    const absence = workerOutput({
      kind: 'no-change',
      proposals: [],
      evidenceIds: ['ev-001'],
      noImpactReason: 'no changed files in the reviewed range',
    });
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(absence)))
      .enqueue(
        completedResult(
          reviewDecision('accept', ['absence confirmed against diff']),
          'reviewer',
        ),
      );
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      limits: { reviewSampling: { rate: 0, seed: 'seed-1' } },
    });
    try {
      expect(report.reviewsRequired).toBe(1);
      expect(provider.calls.map((call) => call.role)).toEqual([
        'extractor',
        'reviewer',
      ]);
      expect(report.accepted).toBe(1);
      const ledger = storage.exportLedger() as {
        reviews: Array<{ decision: string; reasons: string[] }>;
      };
      expect(ledger.reviews[0]!.decision).toBe('accept');
      expect(ledger.reviews[0]!.reasons).toEqual(
        expect.arrayContaining(['absence-claim:no-change']),
      );
    } finally {
      storage.close();
    }
  });

  test('no-impact proposal is reviewed at sampling rate 0', async () => {
    const task = makeTask('com.example.app');
    const noImpact = workerOutput({
      kind: 'no-impact-proposal',
      proposals: [],
      evidenceIds: ['ev-001'],
      notes: 'the diff cannot affect accepted claims',
    });
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(noImpact)))
      .enqueue(
        completedResult(
          reviewDecision('accept', ['no impact supported']),
          'reviewer',
        ),
      );
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      limits: { reviewSampling: { rate: 0, seed: 'seed-1' } },
    });
    try {
      expect(report.reviewsRequired).toBe(1);
      expect(provider.calls.map((call) => call.role)).toEqual([
        'extractor',
        'reviewer',
      ]);
      expect(report.accepted).toBe(1);
      const ledger = storage.exportLedger() as {
        reviews: Array<{ reasons: string[] }>;
      };
      expect(ledger.reviews[0]!.reasons).toEqual(
        expect.arrayContaining(['absence-claim:no-impact-proposal']),
      );
    } finally {
      storage.close();
    }
  });

  test('needs-more-evidence is never accepted: reviewer accept closes it rejected', async () => {
    const task = makeTask('com.example.app');
    const insufficient = workerOutput({
      kind: 'needs-more-evidence',
      proposals: [],
      evidenceIds: [],
      requestedEvidence: ['registry-subset:com.example.app'],
    });
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(insufficient)))
      .enqueue(
        completedResult(
          reviewDecision('accept', ['evidence genuinely missing']),
          'reviewer',
        ),
      );
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
      limits: { reviewSampling: { rate: 0, seed: 'seed-1' } },
    });
    try {
      expect(report.reviewsRequired).toBe(1);
      expect(report.accepted).toBe(0);
      expect(report.rejected).toBe(1);
      expect(storage.getTask(task.taskKey.key)?.state).toBe(
        'completed-rejected',
      );
      expect(
        report.events.some((event) => event.kind === 'task-completed'),
      ).toBe(false);
      const ledger = storage.exportLedger() as {
        reviews: Array<{ decision: string; reasons: string[] }>;
      };
      expect(ledger.reviews[0]!.decision).toBe('accept');
      expect(ledger.reviews[0]!.reasons).toEqual(
        expect.arrayContaining([
          'insufficient-evidence',
          'requested-evidence:registry-subset:com.example.app',
        ]),
      );
    } finally {
      storage.close();
    }
  });

  test('needs-more-evidence reviewer rejection or deferral blocks the task and its dependents', async () => {
    for (const decision of ['reject', 'defer'] as const) {
      const task = makeTask('com.example.zzz');
      const dependent = makeTask('com.example.aaa', {
        dependencyKeys: [task.taskKey.key],
      });
      const insufficient = workerOutput({
        kind: 'needs-more-evidence',
        proposals: [],
        evidenceIds: [],
        requestedEvidence: ['diff-hunk:abc123'],
      });
      const provider = new ScriptedProvider()
        .enqueue(completedResult(JSON.stringify(insufficient)))
        .enqueue(
          completedResult(
            reviewDecision(decision, ['evidence still missing']),
            'reviewer',
          ),
        );
      const { report, storage } = await runHarness({
        tasks: [dependent, task],
        provider,
        limits: {
          concurrency: 1,
          reviewSampling: { rate: 0, seed: 'seed-1' },
        },
      });
      try {
        expect(report.dispatched).toBe(1);
        expect(report.accepted).toBe(0);
        expect(report.rejected).toBe(0);
        expect(provider.calls).toHaveLength(2);
        expect(storage.getTask(task.taskKey.key)?.state).toBe('blocked');
        // Blocked work never satisfies a dependency edge.
        expect(storage.getTask(dependent.taskKey.key)?.state).toBe('pending');
        expect(
          report.events.some(
            (event) =>
              event.kind === 'task-blocked' &&
              event.detail.includes('requested-evidence:diff-hunk:abc123'),
          ),
        ).toBe(true);
        const ledger = storage.exportLedger() as {
          reviews: Array<{ decision: string; reasons: string[] }>;
        };
        expect(ledger.reviews[0]!.decision).toBe(decision);
        expect(ledger.reviews[0]!.reasons).toEqual(
          expect.arrayContaining(['requested-evidence:diff-hunk:abc123']),
        );
      } finally {
        storage.close();
      }
    }
  });

  test('a terminal reviewer failure fails a needs-more-evidence task', async () => {
    const task = makeTask('com.example.app');
    const insufficient = workerOutput({
      kind: 'needs-more-evidence',
      proposals: [],
      evidenceIds: [],
      requestedEvidence: ['source-snapshot:s1'],
    });
    const provider = new ScriptedProvider()
      .enqueue(completedResult(JSON.stringify(insufficient)))
      .enqueue(failedResult('reviewer-offline'));
    const { report, storage } = await runHarness({
      tasks: [task],
      provider,
    });
    try {
      expect(report.accepted).toBe(0);
      expect(report.failed).toBe(1);
      expect(storage.getTask(task.taskKey.key)?.state).toBe('failed');
      const ledger = storage.exportLedger() as {
        reviews: Array<{ decision: string; reasons: string[] }>;
      };
      expect(ledger.reviews[0]!.decision).toBe('defer');
      expect(ledger.reviews[0]!.reasons).toEqual(
        expect.arrayContaining([
          'reviewer-provider-failed:reviewer-offline',
          'requested-evidence:source-snapshot:s1',
        ]),
      );
    } finally {
      storage.close();
    }
  });

  test('high uncertainty is review-worthy for every output kind', () => {
    const task = makeTask('com.example.app');
    const kinds = [
      'observation-proposal',
      'coverage-proposal',
      'no-impact-proposal',
      'needs-more-evidence',
      'no-change',
    ] as const;
    for (const kind of kinds) {
      const assessment = assessOutputRisk(
        task,
        workerOutput({
          kind,
          uncertainty: { level: 'high', reasons: ['conflicting evidence'] },
        }),
      );
      expect(assessment.risky).toBe(true);
      expect(assessment.reasons).toContain(`high-uncertainty:${kind}`);
    }
    expect(
      assessOutputRisk(
        task,
        workerOutput({ kind: 'no-change', noImpactReason: 'nothing changed' }),
      ).reasons,
    ).toContain('absence-claim:no-change');
  });

  test('review sampling and bucket helpers are deterministic', () => {
    expect(reviewSampleBucket('tk-1', 'seed')).toBe(
      reviewSampleBucket('tk-1', 'seed'),
    );
    expect(reviewSampleBucket('tk-1', 'seed')).not.toBe(
      reviewSampleBucket('tk-2', 'seed'),
    );
    expect(isSampledForReview('tk-1', { rate: 0, seed: 'seed' })).toBe(false);
    expect(isSampledForReview('tk-1', { rate: 1, seed: 'seed' })).toBe(true);
    expect(
      parseReviewDecision('{"decision":"accept","reasons":["ok"]}'),
    ).toEqual({
      decision: 'accept',
      reasons: ['ok'],
    });
    expect(parseReviewDecision('{"decision":"maybe"}')).toBeNull();
    expect(parseReviewDecision('not-json')).toBeNull();
  });
});

describe('controller: restart recovery', () => {
  test('a second run never re-dispatches accepted work', async () => {
    const dir = mkdtempSync(join(tmpdir(), 'insights-review-controller-'));
    const path = join(dir, 'state.sqlite');
    const task = makeTask('com.example.app');
    try {
      let storage = createStorage(path);
      const firstProvider = new ScriptedProvider().enqueue(
        completedResult(JSON.stringify(workerOutput())),
      );
      const first = await runHarness({
        tasks: [task],
        provider: firstProvider,
        storage,
      });
      expect(first.report.accepted).toBe(1);
      expect(storage.getTask(task.taskKey.key)?.state).toBe(
        'completed-accepted',
      );
      storage.close();

      storage = createStorage(path);
      const secondProvider = new ScriptedProvider();
      const second = await runHarness({
        tasks: [task],
        provider: secondProvider,
        storage,
      });
      try {
        expect(second.report.dispatched).toBe(0);
        expect(second.report.accepted).toBe(0);
        expect(secondProvider.calls).toHaveLength(0);
        expect(storage.getTask(task.taskKey.key)?.state).toBe(
          'completed-accepted',
        );
      } finally {
        storage.close();
      }
    } finally {
      rmSync(dir, { recursive: true, force: true });
    }
  });
});
