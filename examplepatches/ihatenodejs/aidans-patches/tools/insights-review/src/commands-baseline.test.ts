import { describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import {
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { BENCHMARK_CASES } from './benchmark';
import { dispatch } from './cli';
import { loadBenchmarkBaseline } from './commands/benchmark';
import type { CommandDeps } from './commands/shared';
import { sha256Hex } from './paths';
import type { ProviderJobRequest, ReviewConfig, ReviewProvider } from './types';

const FIXED_NOW = 1_700_000_000_000;
const BASELINE_ISO = '2026-02-03T04:05:06Z';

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
  return mkdtempSync(join(tmpdir(), 'insights-review-baseline-'));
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
    benchmarkGate: {
      approvedBy: 'benchmark-operator',
      approvedAtIso: '2026-01-02T03:04:05Z',
      benchmarkReportPath: 'benchmark-report.json',
      benchmarkDigest: sha256Hex('unused by the benchmark command'),
    },
    apply: { allowedPaths: [] },
  };
}

function git(cwd: string, args: string[]): string {
  const result = spawnSync('git', args, { cwd, encoding: 'utf8' });
  if (result.status !== 0) {
    throw new Error(`git ${args.join(' ')} failed: ${result.stderr}`);
  }
  return (result.stdout ?? '').trim();
}

/** Minimal synthetic dataset mirroring the fixed benchmark evidence paths. */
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
    '# Adobe Reader architecture (baseline fixture)\n',
  );
  writeFileSync(
    join(root, 'docs/sidelineswap/architecture.md'),
    '# SidelineSwap architecture (baseline fixture)\n',
  );
  writeFileSync(
    join(root, 'docs/fizz/architecture.md'),
    '# Fizz architecture (baseline fixture)\n',
  );
  writeFileSync(
    join(root, 'docs/fizz/patches.md'),
    '# Fizz patches (baseline fixture)\n',
  );
  for (const path of [
    'insights/apps/com.adobe.reader/26.9.2.50367/observations.json',
    'insights/apps/com.sidelineswap.android/1.52.0/observations.json',
    'insights/apps/com.sidelineswap.android/2.3.2/observations.json',
  ]) {
    writeFileSync(
      join(root, path),
      JSON.stringify({ documentType: 'observations', observations: [] }),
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
  git(root, ['commit', '-q', '--no-gpg-sign', '-m', 'baseline fixture']);
  return git(root, ['rev-parse', 'HEAD']);
}

function writeGroundTruth(root: string, commit: string): string {
  const path = join(root, 'ground-truth.json');
  writeFileSync(
    path,
    JSON.stringify({
      authoredBy: 'baseline-ground-truth-author',
      authoredAtIso: '2026-01-02T03:04:05Z',
      method: 'Synthetic documentary verification for baseline wiring tests.',
      cases: BENCHMARK_CASES.map((spec) => ({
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
        reviewerDecision: 'accept',
      })),
    }),
  );
  return path;
}

function workerOutputObject(requiredIds: string[]) {
  return {
    kind: 'observation-proposal',
    proposals: [
      {
        documentKind: 'observations',
        document: {
          documentType: 'observations',
          observations: [{ id: 'obs-baseline-fixture' }],
        },
        evidenceIds: [...requiredIds],
      },
    ],
    evidenceIds: [...requiredIds],
    requestedEvidence: [],
    uncertainty: { level: 'low', reasons: ['synthetic fixture reply'] },
    noImpactReason: null,
    notes: 'synthetic fixture reply',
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
        reviewerProposal: workerOutputObject(
          spec.requiredEvidence.map((entry) => entry.id),
        ),
      })),
    }),
  );
  return path;
}

interface BaselineFixture {
  performedBy: string;
  performedAtIso: string;
  method: string;
  cases: Array<{
    caseId: string;
    accuracy: number;
    totalTokens: number;
    timeMs: number;
    failures: number;
    attempts: number;
  }>;
}

/** Synthetic valid baseline for wiring tests; no real measurement is claimed. */
function baselineFixture(performedBy = 'baseline-author'): BaselineFixture {
  return {
    performedBy,
    performedAtIso: BASELINE_ISO,
    method: 'Synthetic manual baseline for command wiring tests.',
    cases: BENCHMARK_CASES.map((spec, index) => ({
      caseId: spec.id,
      accuracy: 0.25 + index * 0.25,
      totalTokens: 100 + index,
      timeMs: 1000 + index,
      failures: 0,
      attempts: 1,
    })),
  };
}

function writeBaseline(
  root: string,
  value: unknown,
  name = 'baseline.json',
): string {
  const path = join(root, name);
  writeFileSync(path, JSON.stringify(value));
  return path;
}

interface BenchmarkFixture {
  root: string;
  config: ReviewConfig;
  groundTruthPath: string;
  reviewerFixturesPath: string;
  outDir: string;
}

function benchmarkFixture(): BenchmarkFixture {
  const root = tempRoot();
  const commit = benchmarkDataset(root);
  return {
    root,
    config: configFor(root),
    groundTruthPath: writeGroundTruth(root, commit),
    reviewerFixturesPath: writeReviewerFixtures(root),
    outDir: join(root, 'benchmark-artifacts'),
  };
}

interface ProviderSpy {
  created: number;
  disposed: number;
  calls: Array<{ role: string }>;
  deps: Partial<CommandDeps>;
}

function providerSpy(config?: ReviewConfig): ProviderSpy {
  const spy: ProviderSpy = { created: 0, disposed: 0, calls: [], deps: {} };
  const makeProvider = (): ReviewProvider => ({
    kind: 'fake',
    async run(request: ProviderJobRequest) {
      spy.calls.push({ role: request.role });
      const packet = JSON.parse(request.envelope.packetJson) as {
        evidenceIndex: Array<{ id: string }>;
      };
      const requiredIds = packet.evidenceIndex.map((entry) => entry.id);
      const rawOutput =
        request.role === 'reviewer'
          ? JSON.stringify({ decision: 'accept', reasons: ['spy review'] })
          : JSON.stringify(workerOutputObject(requiredIds));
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
          costUsd: null,
          costUnknown: true,
        },
        resolvedModel: {
          role: request.role,
          selector:
            config?.provider.roles[
              request.role as 'extractor' | 'analyst' | 'reviewer'
            ]?.selector ?? 'test/spy-provider',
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
  spy.deps = {
    createFakeProvider: () => {
      spy.created += 1;
      return makeProvider();
    },
    createOmpBenchmarkProvider: async () => {
      spy.created += 1;
      return makeProvider();
    },
  };
  return spy;
}

async function run(
  argv: string[],
  config: ReviewConfig,
  deps: Partial<CommandDeps> = {},
) {
  const captured = capture();
  const base: Partial<CommandDeps> = {
    io: captured.io,
    loadConfig: () => config,
    nowMs: () => FIXED_NOW,
  };
  const code = await dispatch(argv, { ...base, ...deps });
  return { code, out: captured.out, err: captured.err };
}

function benchmarkArgv(
  fixture: BenchmarkFixture,
  mode: 'collect' | 'smoke' | 'finalize',
  extra: string[],
): string[] {
  return [
    'benchmark',
    '--config',
    'unused.json',
    '--out',
    fixture.outDir,
    '--ground-truth',
    fixture.groundTruthPath,
    '--reviewer-fixtures',
    fixture.reviewerFixturesPath,
    '--mode',
    mode,
    ...extra,
  ];
}

function parseSingleJson(lines: string[]): {
  command: string;
  ok: boolean;
  result: Record<string, unknown>;
} {
  expect(lines).toHaveLength(1);
  return JSON.parse(lines[0]!) as {
    command: string;
    ok: boolean;
    result: Record<string, unknown>;
  };
}

interface CollectSummary {
  baseline: { performedBy: string; performedAtIso: string };
  matrix: { members: Array<{ index: number; role: string; selector: string }> };
  cases: Array<{
    memberIndex: number;
    role: string;
    caseId: string;
    outputDigest: string | null;
  }>;
  artifacts: Array<{ file: string }>;
}

interface FinalizeSummary {
  baseline: { performedBy: string; performedAtIso: string } | null;
  limitations: string[];
  members: Array<{
    index: number;
    reportPath: string | null;
    ok: boolean;
    verdict: string | null;
  }>;
}

function writeAdjudications(root: string, summary: CollectSummary): string {
  const path = join(root, 'adjudications.json');
  writeFileSync(
    path,
    JSON.stringify(
      summary.matrix.members.map((member) => ({
        adjudicatedBy: 'independent-adjudicator',
        adjudicatedAtIso: '2026-01-02T03:04:05Z',
        method: 'Synthetic manual comparison for baseline wiring tests.',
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
      })),
    ),
  );
  return path;
}

describe('benchmark baseline loader', () => {
  test('accepts a complete finite baseline and orders cases canonically', () => {
    const root = tempRoot();
    const value = baselineFixture();
    value.cases.reverse();
    const loaded = loadBenchmarkBaseline(writeBaseline(root, value));
    expect(loaded.performedBy).toBe('baseline-author');
    expect(loaded.performedAtIso).toBe(BASELINE_ISO);
    expect(loaded.method).toContain('Synthetic manual baseline');
    expect(loaded.cases.map((entry) => entry.caseId)).toEqual(
      BENCHMARK_CASES.map((spec) => spec.id),
    );
    expect(loaded.cases[1]!.accuracy).toBe(0.5);
  });

  const invalidMutations: Array<[string, (value: BaselineFixture) => void]> = [
    [
      'missing cases',
      (value: BaselineFixture) => {
        delete (value as Partial<BaselineFixture>).cases;
      },
    ],
    [
      'accuracy without cases',
      (value: BaselineFixture) => {
        delete (value as Partial<BaselineFixture>).cases;
        (value as unknown as Record<string, unknown>)['accuracy'] = 0.9;
      },
    ],
    [
      'duplicate caseId',
      (value: BaselineFixture) => {
        value.cases.push({ ...value.cases[0]! });
      },
    ],
    [
      'unknown caseId',
      (value: BaselineFixture) => {
        value.cases[2]!.caseId = 'not-a-fixed-case';
      },
    ],
    [
      'missing one fixed case',
      (value: BaselineFixture) => {
        value.cases.pop();
      },
    ],
    [
      'accuracy above one',
      (value: BaselineFixture) => {
        value.cases[0]!.accuracy = 1.01;
      },
    ],
    [
      'negative accuracy',
      (value: BaselineFixture) => {
        value.cases[0]!.accuracy = -0.1;
      },
    ],
    [
      'non-numeric accuracy',
      (value: BaselineFixture) => {
        (value.cases[0] as unknown as Record<string, unknown>)['accuracy'] =
          '0.5';
      },
    ],
    [
      'negative totalTokens',
      (value: BaselineFixture) => {
        value.cases[0]!.totalTokens = -1;
      },
    ],
    [
      'fractional totalTokens',
      (value: BaselineFixture) => {
        value.cases[0]!.totalTokens = 1.5;
      },
    ],
    [
      'negative timeMs',
      (value: BaselineFixture) => {
        value.cases[0]!.timeMs = -1;
      },
    ],
    [
      'negative failures',
      (value: BaselineFixture) => {
        value.cases[0]!.failures = -1;
      },
    ],
    [
      'fractional failures',
      (value: BaselineFixture) => {
        value.cases[0]!.failures = 0.5;
      },
    ],
    [
      'zero attempts',
      (value: BaselineFixture) => {
        value.cases[0]!.attempts = 0;
      },
    ],
    [
      'fractional attempts',
      (value: BaselineFixture) => {
        value.cases[0]!.attempts = 1.5;
      },
    ],
    [
      'invalid performedAtIso',
      (value: BaselineFixture) => {
        value.performedAtIso = 'yesterday';
      },
    ],
    [
      'empty performedBy',
      (value: BaselineFixture) => {
        value.performedBy = '   ';
      },
    ],
    [
      'empty method',
      (value: BaselineFixture) => {
        value.method = '';
      },
    ],
    [
      'unknown top-level key',
      (value: BaselineFixture) => {
        (value as unknown as Record<string, unknown>)['notes'] = 'extra';
      },
    ],
    [
      'unknown case key',
      (value: BaselineFixture) => {
        (value.cases[0] as unknown as Record<string, unknown>)['notes'] =
          'extra';
      },
    ],
    [
      'non-object case',
      (value: BaselineFixture) => {
        (value.cases as unknown[])[0] = 'not-an-object';
      },
    ],
  ];

  for (const [name, mutate] of invalidMutations) {
    test(`rejects ${name}`, () => {
      const root = tempRoot();
      const value = baselineFixture();
      mutate(value);
      const path = writeBaseline(root, value);
      expect(() => loadBenchmarkBaseline(path)).toThrow(
        'BENCHMARK_INPUT_INVALID',
      );
    });
  }

  test('rejects malformed JSON, non-object roots, and unreadable paths', () => {
    const root = tempRoot();
    const malformed = join(root, 'malformed.json');
    writeFileSync(malformed, '{"performedBy":');
    expect(() => loadBenchmarkBaseline(malformed)).toThrow(
      'BENCHMARK_INPUT_INVALID',
    );
    const array = join(root, 'array.json');
    writeFileSync(array, '[]');
    expect(() => loadBenchmarkBaseline(array)).toThrow(
      'BENCHMARK_INPUT_INVALID',
    );
    expect(() => loadBenchmarkBaseline(join(root, 'absent.json'))).toThrow(
      'BENCHMARK_INPUT_INVALID',
    );
  });
});

describe('benchmark --baseline wiring', () => {
  test('valid baseline is accepted and embedded in the v2 collect snapshot', async () => {
    const fixture = benchmarkFixture();
    const baseline = writeBaseline(fixture.root, baselineFixture('author-A'));
    const spy = providerSpy(fixture.config);
    const result = await run(
      benchmarkArgv(fixture, 'collect', [
        '--authorize-real-execution',
        '--baseline',
        baseline,
      ]),
      fixture.config,
      spy.deps,
    );
    expect(result.code).toBe(0);
    const summary = parseSingleJson(result.out)
      .result as unknown as CollectSummary;
    expect(summary.baseline).toEqual({
      performedBy: 'author-A',
      performedAtIso: BASELINE_ISO,
    });
    expect(summary.artifacts).toHaveLength(3);
    for (const artifact of summary.artifacts) {
      const parsed = JSON.parse(readFileSync(artifact.file, 'utf8')) as {
        version: number;
        input: { baseline: BaselineFixture };
      };
      expect(parsed.version).toBe(2);
      expect(parsed.input.baseline.performedBy).toBe('author-A');
      expect(parsed.input.baseline.cases).toHaveLength(3);
    }
  });

  test('invalid baseline is rejected before any provider is created', async () => {
    const fixture = benchmarkFixture();
    const spy = providerSpy(fixture.config);
    const invalid = baselineFixture();
    invalid.cases[0]!.accuracy = 2;
    const path = writeBaseline(fixture.root, invalid);
    const result = await run(
      benchmarkArgv(fixture, 'collect', [
        '--authorize-real-execution',
        '--baseline',
        path,
      ]),
      fixture.config,
      spy.deps,
    );
    expect(result.code).toBe(1);
    expect(result.err[0]!).toContain('BENCHMARK_INPUT_INVALID');
    expect(spy.created).toBe(0);
    expect(spy.calls).toHaveLength(0);
  });

  test('smoke accepts --baseline but leaves it unused', async () => {
    const fixture = benchmarkFixture();
    const spy = providerSpy(fixture.config);
    // An unreadable path proves smoke neither reads nor validates the flag.
    const result = await run(
      benchmarkArgv(fixture, 'smoke', [
        '--baseline',
        join(fixture.root, 'absent-baseline.json'),
      ]),
      fixture.config,
      spy.deps,
    );
    expect(result.code).toBe(0);
    const summary = parseSingleJson(result.out)
      .result as unknown as CollectSummary;
    expect(summary.baseline).toEqual({
      performedBy: 'unaccepted-manual-baseline-draft',
      performedAtIso: new Date(FIXED_NOW).toISOString(),
    });
    expect(spy.calls).toHaveLength(3);
  });

  test('finalize ignores a conflicting --baseline for v2 snapshots and says so', async () => {
    const fixture = benchmarkFixture();
    const collectBaseline = writeBaseline(
      fixture.root,
      baselineFixture('author-collected'),
      'collected-baseline.json',
    );
    const collectSpy = providerSpy(fixture.config);
    const collected = await run(
      benchmarkArgv(fixture, 'collect', [
        '--authorize-real-execution',
        '--baseline',
        collectBaseline,
      ]),
      fixture.config,
      collectSpy.deps,
    );
    expect(collected.code).toBe(0);
    const collectSummary = parseSingleJson(collected.out)
      .result as unknown as CollectSummary;
    const adjudicationsPath = writeAdjudications(fixture.root, collectSummary);
    const conflict = baselineFixture('author-conflict');
    conflict.cases[0]!.accuracy = 0.99;
    const conflictPath = writeBaseline(
      fixture.root,
      conflict,
      'conflict-baseline.json',
    );
    const before = readdirSync(fixture.outDir).length;
    const finalizeSpy = providerSpy(fixture.config);
    let probeCalls = 0;
    const result = await run(
      benchmarkArgv(fixture, 'finalize', [
        '--collection',
        fixture.outDir,
        '--adjudications',
        adjudicationsPath,
        '--baseline',
        conflictPath,
      ]),
      fixture.config,
      {
        ...finalizeSpy.deps,
        runWorkerProfileProbe: () => {
          probeCalls += 1;
          throw new Error('probe must not run during finalize');
        },
      },
    );
    expect(result.code).toBe(0);
    expect(probeCalls).toBe(0);
    expect(finalizeSpy.created).toBe(0);
    expect(finalizeSpy.calls).toHaveLength(0);
    const summary = parseSingleJson(result.out)
      .result as unknown as FinalizeSummary;
    expect(summary.baseline).toEqual({
      performedBy: 'author-collected',
      performedAtIso: BASELINE_ISO,
    });
    expect(summary.limitations.join(' ')).toContain(
      '--baseline was ignored for version 2 collection artifacts',
    );
    expect(summary.members).toHaveLength(3);
    for (const member of summary.members) {
      expect(member.ok).toBe(true);
      expect(member.verdict).toBe('passed');
      expect(member.reportPath).toBeTruthy();
      const report = JSON.parse(readFileSync(member.reportPath!, 'utf8')) as {
        baseline: { performedBy: string };
      };
      expect(report.baseline.performedBy).toBe('author-collected');
    }
    // Finalization writes only finalized reports; collection artifacts stay put.
    expect(
      readdirSync(fixture.outDir).filter((name) =>
        name.startsWith('private-unredacted-collect-'),
      ),
    ).toHaveLength(before);
    // Being ignored for v2 does not mean malformed operator input is accepted.
    const malformed = baselineFixture('author-malformed');
    malformed.cases[0]!.accuracy = 2;
    const malformedPath = writeBaseline(
      fixture.root,
      malformed,
      'malformed-baseline.json',
    );
    const rejected = await run(
      benchmarkArgv(fixture, 'finalize', [
        '--collection',
        fixture.outDir,
        '--adjudications',
        adjudicationsPath,
        '--baseline',
        malformedPath,
      ]),
      fixture.config,
      finalizeSpy.deps,
    );
    expect(rejected.code).toBe(1);
    expect(rejected.err[0]!).toContain('BENCHMARK_INPUT_INVALID');
    expect(finalizeSpy.created).toBe(0);
  });
});
