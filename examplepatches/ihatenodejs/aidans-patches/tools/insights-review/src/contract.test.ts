// End-to-end contract between deterministic discovery and packet building.
//
// Discovery emits task inputs; the builder must be able to read every one of
// them. This test runs discovery over a synthetic dataset and Git repository
// and then builds a packet for every emitted schedulable task, so the two
// modules cannot drift apart silently (wrong input kind, wrong path base, or a
// pinned revision read from the worktree) without failing here.

import { afterAll, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import {
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { BENCHMARK_CASES } from './benchmark';
import type { CommandDeps } from './commands/shared';
import { benchmarkCommand } from './commands/benchmark';
import { discoverTasks } from './discovery';
import { buildEvidencePacket } from './evidence';
import type {
  DiscoveryRequest,
  DiscoveryResult,
  EvidencePacket,
  PlannedTask,
  ProviderJobRequest,
  ProviderJobResult,
  ReviewConfig,
  ReviewProvider,
} from './types';

const root = mkdtempSync(join(tmpdir(), 'insights-review-contract-'));
const datasetPath = join(root, 'insights');
const manifestPath = join(datasetPath, 'historical', 'backfill-manifest.json');

function git(args: string[]): string {
  const result = spawnSync('git', args, {
    cwd: root,
    shell: false,
    env: { ...process.env, GIT_NO_LAZY_FETCH: '1', HOME: root },
  });
  if (result.status !== 0) {
    throw new Error(`git ${args.join(' ')} failed: ${result.stderr}`);
  }
  return result.stdout!.toString('utf8').trim();
}

function writeJson(relativePath: string, value: unknown): void {
  const target = join(root, relativePath);
  mkdirSync(join(target, '..'), { recursive: true });
  writeFileSync(target, `${JSON.stringify(value, null, 2)}\n`, 'utf8');
}

function writeText(relativePath: string, text: string): void {
  const target = join(root, relativePath);
  mkdirSync(join(target, '..'), { recursive: true });
  writeFileSync(target, text, 'utf8');
}

function observations(
  packageName: string,
  version: string,
  versionCode: number,
  extra: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    documentType: 'observations',
    schemaVersion: 1,
    packageName,
    versionName: version,
    versionCode,
    observations: [
      {
        id: `obs-${packageName}-${versionCode}-001`,
        implementationId: 'impl-a',
        category: 'analytics',
      },
    ],
    decisions: [],
    ...extra,
  };
}

function manifestTarget(
  overrides: Record<string, unknown>,
): Record<string, unknown> {
  return {
    id: 'bf-unset',
    packageName: 'com.example.alpha',
    version: '1.0.0',
    versionCode: null,
    variant: null,
    channels: [],
    sourceRevision: '0'.repeat(40),
    metadataSha256: null,
    predecessor: null,
    classification: 'current',
    evidenceAvailability: 'full',
    ...overrides,
  };
}

// Dataset fixtures (registry, docs, accepted observations, metadata).
writeJson('insights/registry/providers.json', {
  schemaVersion: 1,
  providers: [
    { id: 'p1', name: 'Provider One' },
    { id: 'p2', name: 'Provider Two' },
  ],
});
writeJson('insights/registry/implementations.json', {
  schemaVersion: 1,
  implementations: [
    { id: 'impl-a', providerId: 'p1', category: 'analytics' },
    { id: 'impl-b', providerId: 'p2', category: 'diagnostics' },
  ],
});
writeJson('insights/registry/taxonomy.json', {
  documentType: 'taxonomy',
  schemaVersion: 1,
  categories: [{ value: 'analytics' }, { value: 'diagnostics' }],
});
writeText('docs/example/architecture.md', 'architecture v1\n');
writeJson(
  'insights/apps/com.example.alpha/1-0-0/observations.json',
  observations('com.example.alpha', '1.0.0', 1),
);
const metadataA = 'a'.repeat(64);
const metadataB = 'b'.repeat(64);
writeJson(
  'insights/apps/com.example.gamma/1-0-0/observations.json',
  observations('com.example.gamma', '1.0.0', 1, { metadataSha256: metadataA }),
);
writeJson(
  'insights/apps/com.example.delta/1-0-0/observations.json',
  observations('com.example.delta', '1.0.0', 1),
);
writeJson('patches-list.json', {
  version: '1.0.0',
  apps: [
    { packageName: 'com.example.alpha', name: 'Alpha', targets: [] },
    { packageName: 'com.example.gamma', name: 'Gamma', targets: [] },
    { packageName: 'com.example.delta', name: 'Delta', targets: [] },
  ],
});

git(['init', '-q', '-b', 'main']);
git(['config', 'user.email', 'test@example.invalid']);
git(['config', 'user.name', 'Test']);
git(['add', '-A']);
git(['commit', '-q', '-m', 'base']);
const base = git(['rev-parse', 'HEAD']);

// A real diff: an accepted observations document, a provenance doc, and the
// registry all change between base and head.
writeText('docs/example/architecture.md', 'architecture v2\n');
writeJson(
  'insights/apps/com.example.alpha/1-0-0/observations.json',
  observations('com.example.alpha', '1.0.0', 2),
);
writeJson('insights/registry/providers.json', {
  schemaVersion: 1,
  providers: [
    { id: 'p1', name: 'Provider One' },
    { id: 'p2', name: 'Provider Two' },
    { id: 'p3', name: 'Provider Three' },
  ],
});
git(['add', '-A']);
git(['commit', '-q', '-m', 'head']);
const head = git(['rev-parse', 'HEAD']);

// The worktree differs from both pinned revisions: a worktree read in place of
// Git history would produce digest mismatches for pinned inputs.
writeText('docs/example/architecture.md', 'architecture v3 worktree\n');
writeJson(
  'insights/apps/com.example.alpha/1-0-0/observations.json',
  observations('com.example.alpha', '1.0.0', 3),
);

writeJson('insights/historical/backfill-manifest.json', {
  kind: 'insights-backfill-manifest',
  manifestVersion: 1,
  targets: [
    manifestTarget({
      id: 'bf-com-example-alpha-1-0-0',
      packageName: 'com.example.alpha',
      version: '1.0.0',
      sourceRevision: base,
      provenance: [
        {
          kind: 'docs',
          path: 'docs/example/architecture.md',
          revision: base,
        },
      ],
    }),
    manifestTarget({
      id: 'bf-com-example-alpha-2-0-0',
      packageName: 'com.example.alpha',
      version: '2.0.0',
      sourceRevision: base,
      predecessor: '1.0.0',
    }),
    manifestTarget({
      id: 'bf-com-example-beta-3-0-0',
      packageName: 'com.example.beta',
      version: '3.0.0',
      sourceRevision: base,
    }),
    manifestTarget({
      id: 'bf-com-example-gamma-1-0-0',
      packageName: 'com.example.gamma',
      version: '1.0.0',
      sourceRevision: base,
      metadataSha256: metadataB,
    }),
    manifestTarget({
      id: 'bf-com-example-delta-1-0-0',
      packageName: 'com.example.delta',
      version: '1.0.0',
      sourceRevision: base,
    }),
  ],
});

function request(overrides: Partial<DiscoveryRequest>): DiscoveryRequest {
  return {
    datasetPath,
    manifestPath,
    methodologyVersion: '1',
    promptPolicyDigest: 'c'.repeat(64),
    schemaPolicyDigest: 'd'.repeat(64),
    nowMs: 1_000,
    ...overrides,
  };
}

function config(): ReviewConfig {
  return {
    schemaVersion: 1,
    datasetPath,
    manifestPath,
    storagePath: join(root, 'state.sqlite'),
    provider: {
      kind: 'fake',
      roles: {
        extractor: { selector: 'fake/extractor' },
        analyst: { selector: 'fake/analyst' },
        reviewer: { selector: 'fake/reviewer' },
      },
      workDir: join(root, 'work'),
    },
    limits: {
      concurrency: 1,
      maxTasksPerRun: 10,
      maxRequestsPerAttempt: 1,
      maxToolCallsPerAttempt: 4,
      maxInputTokensPerRequest: 1000,
      maxOutputTokensPerRequest: 1000,
      maxCostUsdPerRun: null,
      maxRetriesPerTask: 0,
      wallTimeMsPerRun: 10_000,
      wallTimeMsPerAttempt: 10_000,
      reviewSampling: { rate: 0, seed: 'contract' },
    },
    benchmarkGate: null,
    apply: { allowedPaths: [] },
  };
}

const diffRun = discoverTasks(
  request({
    baseRevision: base,
    headRevision: head,
    repositoryRoot: root,
  }),
);
const worktreeRun = discoverTasks(request({ repositoryRoot: root }));

function schedulable(result: DiscoveryResult): PlannedTask[] {
  return result.tasks.filter((task) => task.unresolvedReasons.length === 0);
}

afterAll(() => {
  rmSync(root, { recursive: true, force: true });
});

describe('discovery to evidence packet contract', () => {
  test('builds a consistent packet for every schedulable discovered task', async () => {
    const planned = [...schedulable(diffRun), ...schedulable(worktreeRun)];
    expect(planned.length).toBeGreaterThan(0);

    const seen = new Map<string, EvidencePacket>();
    for (const task of planned) {
      const packet = await buildEvidencePacket(task, config());
      seen.set(packet.taskKey, packet);

      expect(packet.taskKey).toBe(task.taskKey.key);
      expect(packet.packetId).toBe(
        `pkt-${task.taskKey.key.replace(/^tk-/, '')}`,
      );
      expect(packet.evidenceIndex.length).toBeGreaterThan(0);

      const ids = packet.evidenceIndex.map((entry) => entry.id);
      expect(new Set(ids).size).toBe(ids.length);
      for (const entry of packet.evidenceIndex) {
        expect(entry.id).toMatch(/^ev-\d{3}$/);
        expect(entry.sha256).toMatch(/^[0-9a-f]{64}$/);
        if (entry.revision !== null) {
          expect(entry.revision).toMatch(/^[0-9a-f]{40}$/);
        }
      }

      const byId = new Map(
        packet.evidenceIndex.map((entry) => [entry.id, entry] as const),
      );
      for (const snapshot of packet.sourceSnapshots) {
        const entry = byId.get(snapshot.evidenceId);
        expect(entry).toBeDefined();
        expect(['docs-snapshot', 'source-snapshot']).toContain(entry!.kind);
      }

      const registryInputs = task.inputs.filter(
        (input) => input.kind === 'registry-subset',
      );
      if (registryInputs.length > 0) {
        expect(packet.registrySubset).not.toBeNull();
        expect(packet.registrySubset!.implementations.length).toBeGreaterThan(
          0,
        );
        expect(
          packet.evidenceIndex.some(
            (entry) => entry.kind === 'registry-subset',
          ),
        ).toBe(true);
      }

      const priorInputs = task.inputs.filter(
        (input) => input.kind === 'prior-accepted',
      );
      if (priorInputs.length > 0) {
        expect(packet.priorAccepted).not.toBeNull();
        expect(packet.priorAccepted!.documents.length).toBe(priorInputs.length);
        expect(
          packet.evidenceIndex.filter(
            (entry) => entry.kind === 'prior-accepted',
          ),
        ).toHaveLength(priorInputs.length);
      }
    }

    // The fixture must keep exercising every classification, including the
    // diff-derived and independent-verification paths.
    const classifications = new Set(
      planned.map((task) => task.identity.classification),
    );
    const expectedClassifications = [
      'baseline',
      'version-transition',
      'coverage-change',
      'correction',
      'registry-conflict',
      'independent-verification',
    ] as const;
    for (const expected of expectedClassifications) {
      expect(classifications.has(expected)).toBe(true);
    }
    expect(seen.size).toBeGreaterThan(0);
  });

  test('normalizes worktree prior paths and reads pinned history, not the worktree', async () => {
    // Worktree-run independent verification carries a repo-relative
    // `insights/apps/...` prior path with a null revision.
    const worktreeGamma = schedulable(worktreeRun).find(
      (task) =>
        task.identity.targetId === 'bf-com-example-gamma-1-0-0' &&
        task.identity.classification === 'independent-verification',
    );
    expect(worktreeGamma).toBeDefined();
    const priorInput = worktreeGamma!.inputs.find(
      (input) => input.kind === 'prior-accepted',
    );
    expect(priorInput).toBeDefined();
    expect(priorInput!.path).toBe(
      'insights/apps/com.example.gamma/1-0-0/observations.json',
    );
    expect(priorInput!.revision).toBeNull();

    const worktreePacket = await buildEvidencePacket(worktreeGamma!, config());
    const priorEntry = worktreePacket.evidenceIndex.find(
      (entry) => entry.kind === 'prior-accepted',
    );
    expect(priorEntry).toBeDefined();
    expect(priorEntry!.path).toBe(
      'apps/com.example.gamma/1-0-0/observations.json',
    );
    expect(priorEntry!.revision).toBeNull();
    expect(worktreePacket.priorAccepted!.documents).toHaveLength(1);
    const priorDocument = worktreePacket.priorAccepted!.documents[0];
    expect(
      priorDocument !== null &&
        typeof priorDocument === 'object' &&
        'packageName' in priorDocument
        ? priorDocument.packageName
        : null,
    ).toBe('com.example.gamma');

    // Diff-run correction pins the changed document at head. The worktree holds
    // a third variant, so only a Git read at the pinned revision matches.
    const correction = schedulable(diffRun).find(
      (task) => task.identity.classification === 'correction',
    );
    expect(correction).toBeDefined();
    const correctionPacket = await buildEvidencePacket(correction!, config());
    const pinned = correctionPacket.evidenceIndex.find(
      (entry) =>
        entry.kind === 'docs-snapshot' &&
        entry.revision === head &&
        entry.path ===
          'insights/apps/com.example.alpha/1-0-0/observations.json',
    );
    expect(pinned).toBeDefined();
    const content = correctionPacket.sourceSnapshots.find(
      (snapshot) => snapshot.evidenceId === pinned!.id,
    );
    expect(content).toBeDefined();
    const pinnedDocument: unknown = JSON.parse(content!.content);
    const pinnedVersionCode =
      pinnedDocument !== null &&
      typeof pinnedDocument === 'object' &&
      'versionCode' in pinnedDocument
        ? pinnedDocument.versionCode
        : null;
    expect(pinnedVersionCode).toBe(2);
    expect(correctionPacket.limitations).toEqual([]);
  });
});

// ---------------------------------------------------------------------------
// Benchmark command: the Fizz packet must carry the manifest target records
// and the full patch tables instead of a 16 KiB byte prefix.
// ---------------------------------------------------------------------------

describe('benchmark packet slices', () => {
  test('fizz case carries both target ids in sliced manifest snapshots and an untruncated patches table', async () => {
    const benchRoot = mkdtempSync(
      join(tmpdir(), 'insights-review-bench-slices-'),
    );
    try {
      const benchDataset = join(benchRoot, 'insights');
      const benchGit = (args: string[]): string => {
        const result = spawnSync('git', args, {
          cwd: benchRoot,
          shell: false,
          env: { ...process.env, GIT_NO_LAZY_FETCH: '1', HOME: benchRoot },
        });
        if (result.status !== 0) {
          throw new Error(`git ${args.join(' ')}: ${result.stderr}`);
        }
        return result.stdout!.toString('utf8').trim();
      };
      const writeJson = (relativePath: string, value: unknown): void => {
        const target = join(benchRoot, relativePath);
        mkdirSync(join(target, '..'), { recursive: true });
        writeFileSync(target, `${JSON.stringify(value, null, 2)}\n`);
      };
      const writeText = (relativePath: string, text: string): void => {
        const target = join(benchRoot, relativePath);
        mkdirSync(join(target, '..'), { recursive: true });
        writeFileSync(target, text);
      };

      const padding = Array.from(
        { length: 1_200 },
        (_, index) => `        "padding-${index}",`,
      ).join('\n');
      const manifest = `{
  "kind": "insights-backfill-manifest",
  "manifestVersion": 1,
  "targets": [
    {
      "id": "bf-com-ashtoncofer-buzz-1.53.0",
      "packageName": "com.ashtoncofer.Buzz",
      "version": "1.53.0",
      "padding": [
${padding}
      ]
    },
    {
      "id": "bf-com-ashtoncofer-buzz-1.54.0",
      "packageName": "com.ashtoncofer.Buzz",
      "version": "1.54.0",
      "predecessor": "1.53.0",
      "classification": "current",
      "evidenceAvailability": "full",
      "versionCode": null,
      "provenance": [
        { "kind": "docs", "path": "docs/fizz/architecture.md" },
        { "kind": "docs", "path": "docs/fizz/patches.md" }
      ]
    },
    {
      "id": "bf-com-ashtoncofer-buzz-1.72.0",
      "packageName": "com.ashtoncofer.Buzz",
      "version": "1.72.0",
      "predecessor": "1.54.0",
      "classification": "current",
      "evidenceAvailability": "full",
      "versionCode": null,
      "provenance": [
        { "kind": "docs", "path": "docs/fizz/architecture.md" },
        { "kind": "docs", "path": "docs/fizz/patches.md" }
      ]
    }
  ]
}
`;
      writeText('insights/historical/backfill-manifest.json', manifest);
      const patchLines = Array.from(
        { length: 1_400 },
        (_, index) => `patch-row-${index} 1.54.0 1.72.0`,
      );
      writeText(
        'docs/fizz/patches.md',
        `# Fizz patches\n${patchLines.join('\n')}\nPATCHES-TAIL\n`,
      );
      writeText('docs/fizz/architecture.md', '# Fizz architecture\n');
      writeText('docs/adobe-reader/architecture.md', '# Adobe\n');
      writeText('docs/sidelineswap/architecture.md', '# SidelineSwap\n');
      for (const path of [
        'insights/apps/com.adobe.reader/26.9.2.50367/observations.json',
        'insights/apps/com.sidelineswap.android/1.52.0/observations.json',
        'insights/apps/com.sidelineswap.android/2.3.2/observations.json',
      ]) {
        writeText(
          path,
          JSON.stringify({
            documentType: 'observations',
            observations: [],
          }),
        );
      }
      writeJson('insights/registry/providers.json', { providers: [] });
      writeJson('insights/registry/implementations.json', {
        implementations: [],
      });
      writeJson('insights/registry/taxonomy.json', { categories: [] });
      writeJson('patches-list.json', { version: '1.0.0', apps: [] });

      benchGit(['init', '-q']);
      benchGit(['config', 'user.email', 'bench@example.invalid']);
      benchGit(['config', 'user.name', 'Bench']);
      benchGit(['add', '-A']);
      benchGit(['commit', '-q', '--no-gpg-sign', '-m', 'bench fixture']);
      const commit = benchGit(['rev-parse', 'HEAD']);

      const groundTruthPath = join(benchRoot, 'ground-truth.json');
      writeFileSync(
        groundTruthPath,
        JSON.stringify({
          authoredBy: 'manual-reviewer',
          authoredAtIso: '2026-01-02T03:04:05Z',
          method: 'Synthetic documentary fixture for slicing tests.',
          cases: BENCHMARK_CASES.map((spec) => ({
            caseId: spec.id,
            findings: spec.requiredEvidence.map((requirement) => ({
              id: `gt-${requirement.id}`,
              statement: `Fixture finding for ${requirement.path}`,
              requiredEvidenceIds: [requirement.id],
              citations: [
                {
                  citationKey: `cite-${requirement.id}`,
                  commit,
                  path: requirement.path,
                  lines: '1-2',
                },
              ],
            })),
            reviewerDecision: 'accept',
            reviewerDecisionStatus: 'PENDING-HUMAN-CONFIRMATION',
            reviewerDecisionRationale: 'fixture',
          })),
        }),
      );

      const config: ReviewConfig = {
        schemaVersion: 1,
        datasetPath: benchDataset,
        manifestPath: join(
          benchDataset,
          'historical',
          'backfill-manifest.json',
        ),
        storagePath: join(benchRoot, 'state/review.sqlite'),
        provider: {
          kind: 'fake',
          roles: {
            extractor: { selector: 'test/extractor' },
            analyst: { selector: 'test/analyst' },
            reviewer: { selector: 'test/reviewer' },
          },
          workDir: join(benchRoot, 'work'),
        },
        limits: {
          concurrency: 1,
          maxTasksPerRun: 1,
          maxRequestsPerAttempt: 2,
          maxToolCallsPerAttempt: 2,
          maxInputTokensPerRequest: 2_000,
          maxOutputTokensPerRequest: 1_000,
          maxCostUsdPerRun: null,
          maxRetriesPerTask: 0,
          wallTimeMsPerRun: 30_000,
          wallTimeMsPerAttempt: 10_000,
          reviewSampling: { rate: 0, seed: 'bench' },
        },
        benchmarkGate: {
          approvedBy: 'operator',
          approvedAtIso: '2026-01-02T03:04:05Z',
          benchmarkReportPath: 'benchmark-report.json',
          benchmarkDigest: 'a'.repeat(64),
        },
        apply: { allowedPaths: [] },
      };

      let now = 1_800_000_000_000;
      const provider: ReviewProvider = {
        kind: 'fake',
        async run(request: ProviderJobRequest): Promise<ProviderJobResult> {
          const packet = JSON.parse(request.envelope.packetJson) as {
            evidenceIndex: Array<{ id: string }>;
          };
          const evidenceIds = packet.evidenceIndex.map((entry) => entry.id);
          const rawOutput = JSON.stringify({
            kind: 'observation-proposal',
            proposals: [
              {
                documentKind: 'observations',
                document: {
                  documentType: 'observations',
                  observations: [],
                },
                evidenceIds,
              },
            ],
            evidenceIds,
            requestedEvidence: [],
            uncertainty: {
              level: 'low',
              reasons: ['synthetic benchmark reply'],
            },
            noImpactReason: null,
            notes: 'synthetic benchmark reply',
          });
          now += 1;
          return {
            status: 'completed',
            terminal: true,
            rawOutput,
            usage: {
              requests: 1,
              inputTokens: 10,
              outputTokens: 5,
              cacheReadTokens: 0,
              cacheWriteTokens: 0,
              reasoningTokens: 0,
              totalTokens: 15,
              toolCalls: 0,
              costUsd: null,
              costUnknown: true,
            },
            resolvedModel: {
              role: request.role,
              selector: 'test/extractor',
              modelId: 'fake/deterministic-1',
              usedFallback: false,
            },
            error: null,
          };
        },
        async dispose() {},
      };
      // Only these seams participate in smoke mode; the rest of CommandDeps is
      // irrelevant to this command path and is never called.
      const deps = {
        loadConfig: () => config,
        createFakeProvider: () => provider,
        nowMs: () => now++,
      } as unknown as CommandDeps;

      const outDir = join(benchRoot, 'artifacts');
      await benchmarkCommand(
        [
          '--config',
          'unused.json',
          '--mode',
          'smoke',
          '--out',
          outDir,
          '--ground-truth',
          groundTruthPath,
        ],
        deps,
      );

      const artifactName = readdirSync(outDir).find((name) =>
        name.startsWith('private-unredacted-collect-'),
      );
      expect(artifactName).toBeDefined();
      const artifact = JSON.parse(
        readFileSync(join(outDir, artifactName!), 'utf8'),
      ) as {
        input: {
          cases: Array<{
            caseId: string;
            packet: EvidencePacket;
          }>;
        };
      };
      const fizz = artifact.input.cases.find(
        (entry) => entry.caseId === 'fizz-multi-target',
      );
      expect(fizz).toBeDefined();
      const layout = new Map(
        fizz!.packet.evidenceIndex.map((entry) => [entry.id, entry] as const),
      );
      const snapshots = fizz!.packet.sourceSnapshots;
      const manifestSnapshots = snapshots.filter(
        (snapshot) =>
          snapshot.lineRange !== null &&
          layout.get(snapshot.evidenceId)?.path ===
            'insights/historical/backfill-manifest.json',
      );
      // One header slice (document provenance) plus one merged record slice for
      // the adjacent target objects.
      expect(manifestSnapshots).toHaveLength(2);
      expect(
        manifestSnapshots.some((snapshot) => snapshot.lineRange?.start === 1),
      ).toBe(true);
      const manifestText = manifestSnapshots
        .map((snapshot) => snapshot.content)
        .join('\n');
      const headerSnapshot = manifestSnapshots.find(
        (snapshot) => snapshot.lineRange?.start === 1,
      );
      // The header slice carries the document preamble; on the real manifest it
      // includes repository.headRevision (covered by the slicing unit test).
      expect(headerSnapshot?.content).toContain('"manifestVersion"');
      expect(manifestText).toContain('"id": "bf-com-ashtoncofer-buzz-1.54.0"');
      expect(manifestText).toContain('"id": "bf-com-ashtoncofer-buzz-1.72.0"');
      for (const marker of [
        '"classification"',
        '"predecessor"',
        '"evidenceAvailability"',
        '"versionCode"',
        'docs/fizz/architecture.md',
        'docs/fizz/patches.md',
      ]) {
        expect(manifestText).toContain(marker);
      }
      for (const snapshot of manifestSnapshots) {
        expect(snapshot.truncated).toBe(false);
      }

      const patches = snapshots.find(
        (snapshot) =>
          layout.get(snapshot.evidenceId)?.path === 'docs/fizz/patches.md',
      );
      expect(patches).toBeDefined();
      expect(patches!.lineRange).toBeNull();
      expect(patches!.truncated).toBe(false);
      expect(patches!.content).toContain('PATCHES-TAIL');
      expect(Buffer.byteLength(patches!.content, 'utf8')).toBeGreaterThan(
        16_384,
      );
      expect(fizz!.packet.caps).toEqual({
        maxTotalBytes: 524_288,
        maxSnapshotsPerPacket: 16,
        maxDiffEntriesPerPacket: 40,
        maxBytesPerSnapshot: 131_072,
      });
    } finally {
      rmSync(benchRoot, { recursive: true, force: true });
    }
  });
});
