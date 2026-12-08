import { afterAll, describe, expect, test } from 'bun:test';
import { createHash } from 'node:crypto';
import { spawnSync } from 'node:child_process';
import {
  mkdirSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { buildEvidencePacket } from './evidence';
import { readBlobAt } from './git';
import { computeTaskKey } from './taskkey';
import type { PlannedTask, ReviewConfig, TaskInput } from './types';

const root = mkdtempSync(join(tmpdir(), 'insights-review-evidence-'));
const datasetPath = join(root, 'insights');
const repositoryRoot = root;

function git(args: string[]): string {
  const result = spawnSync('git', args, {
    cwd: repositoryRoot,
    shell: false,
    env: { ...process.env, GIT_NO_LAZY_FETCH: '1', HOME: repositoryRoot },
  });
  if (result.status !== 0)
    throw new Error(`git ${args.join(' ')}: ${result.stderr}`);
  return result.stdout!.toString('utf8').trim();
}

function sha(bytes: Buffer | string): string {
  return createHash('sha256').update(bytes).digest('hex');
}

function packageSlug(packageName: string): string {
  return packageName.replace(/[^a-zA-Z0-9]+/g, '-').toLowerCase();
}

const observations = {
  documentType: 'observations',
  packageName: 'com.example.app',
  versionName: '1.0.0',
  observations: [
    {
      id: 'obs-com-example-app-1.0.0-001',
      implementationId: 'impl-a',
      category: 'analytics',
    },
  ],
};
const largeContent = 'x'.repeat(20_000);
const extraPaths = Array.from(
  { length: 15 },
  (_, index) => `src/extra-${index}.txt`,
);

mkdirSync(join(datasetPath, 'registry'), { recursive: true });
mkdirSync(join(datasetPath, 'apps', 'com.example.app', '1.0.0'), {
  recursive: true,
});
mkdirSync(join(datasetPath, 'docs'), { recursive: true });
mkdirSync(join(repositoryRoot, 'src'), { recursive: true });
writeFileSync(
  join(datasetPath, 'registry', 'providers.json'),
  JSON.stringify({
    documentType: 'provider-registry',
    providers: [
      { id: 'p1', name: 'Provider One' },
      { id: 'p2', name: 'Provider Two' },
    ],
  }),
);
writeFileSync(
  join(datasetPath, 'registry', 'implementations.json'),
  JSON.stringify({
    documentType: 'implementation-registry',
    implementations: [
      { id: 'impl-a', providerId: 'p1', category: 'analytics' },
      { id: 'impl-b', providerId: 'p2', category: 'diagnostics' },
    ],
  }),
);
writeFileSync(
  join(datasetPath, 'registry', 'taxonomy.json'),
  JSON.stringify({
    categories: [{ value: 'analytics' }, { value: 'diagnostics' }],
  }),
);
writeFileSync(
  join(datasetPath, 'apps', 'com.example.app', '1.0.0', 'observations.json'),
  JSON.stringify(observations),
);
writeFileSync(join(datasetPath, 'docs', 'notes.md'), 'documented note\n');
writeFileSync(
  join(repositoryRoot, 'patches-list.json'),
  JSON.stringify({
    version: '1.0.0',
    apps: [
      {
        packageName: 'com.example.app',
        name: 'Example',
        targets: [{ version: '1.0.0' }],
      },
      { packageName: 'com.other.app', name: 'Other', targets: [] },
    ],
  }),
);
writeFileSync(
  join(repositoryRoot, 'src', 'main.ts'),
  'export const value = 1;\n',
);
writeFileSync(
  join(repositoryRoot, 'src', 'lines.ts'),
  'line-1\nline-2\nline-3\nline-4\n',
);
writeFileSync(join(repositoryRoot, 'src', 'large.ts'), largeContent);
for (const path of extraPaths)
  writeFileSync(join(repositoryRoot, path), `${path}\n`);
git(['init', '-q', '-b', 'main']);
git(['config', 'user.email', 'test@example.invalid']);
git(['config', 'user.name', 'Test']);
git(['add', '.']);
git(['commit', '-q', '-m', 'fixture']);
const revision = git(['rev-parse', 'HEAD']);

afterAll(() => {
  rmSync(root, { recursive: true, force: true });
});

function config(): ReviewConfig {
  return {
    schemaVersion: 1,
    datasetPath,
    manifestPath: join(datasetPath, 'historical', 'backfill-manifest.json'),
    storagePath: join(root, 'state.sqlite'),
    provider: {
      kind: 'fake',
      roles: {
        extractor: { selector: 'fake-model' },
        analyst: { selector: 'fake-model' },
        reviewer: { selector: 'fake-model' },
      },
      workDir: join(root, 'work'),
    },
    limits: {
      concurrency: 1,
      maxTasksPerRun: 1,
      maxRequestsPerAttempt: 1,
      maxToolCallsPerAttempt: 4,
      maxInputTokensPerRequest: 1000,
      maxOutputTokensPerRequest: 1000,
      maxCostUsdPerRun: null,
      maxRetriesPerTask: 0,
      wallTimeMsPerRun: 10_000,
      wallTimeMsPerAttempt: 10_000,
      reviewSampling: { rate: 0, seed: 'test' },
    },
    benchmarkGate: null,
    apply: { allowedPaths: [] },
  };
}

function sourceInput(path: string): TaskInput {
  const bytes = readBlobAt(repositoryRoot, revision, path);
  return { kind: 'source-snapshot', path, revision, sha256: sha(bytes) };
}

function datasetInput(
  kind: 'prior-accepted' | 'docs-snapshot',
  path: string,
): TaskInput {
  const bytes = readFileSync(join(datasetPath, path));
  return { kind, path, revision: null, sha256: sha(bytes) };
}

function fieldOf(items: unknown[], field: string): unknown[] {
  return items.map((item) => {
    if (item === null || typeof item !== 'object' || !(field in item))
      return null;
    // Fixture JSON: the `in` guard proves the property exists; only its value is unchecked.
    const record = item as Record<string, unknown>;
    return record[field];
  });
}

function stringFieldOf(items: unknown[], field: string): string[] {
  return fieldOf(items, field).filter(
    (value): value is string => typeof value === 'string',
  );
}

function task(
  inputs: TaskInput[],
  packageName = 'com.example.app',
): PlannedTask {
  const identity = {
    packageName,
    version: '1.0.0',
    variant: null,
    reviewType: 'observation' as const,
    classification: 'baseline' as const,
    targetId: `bf-${packageSlug(packageName)}-1-0-0`,
    predecessorTargetId: null,
    evidenceDigests: inputs.map((input) => input.sha256).sort(),
    methodologyVersion: '1',
    registrySubsetDigest: 'c'.repeat(64),
    promptPolicyDigest: 'd'.repeat(64),
    schemaPolicyDigest: 'e'.repeat(64),
  };
  return {
    identity,
    taskKey: computeTaskKey(identity),
    dependencyKeys: [],
    unresolvedReasons: [],
    inputs,
  };
}

describe('buildEvidencePacket', () => {
  test('builds an indexed packet from Git, dataset, metadata, and registry sources', async () => {
    const planned = task([
      sourceInput('src/main.ts'),
      datasetInput(
        'prior-accepted',
        'apps/com.example.app/1.0.0/observations.json',
      ),
      datasetInput('docs-snapshot', 'docs/notes.md'),
    ]);
    const packet = await buildEvidencePacket(planned, config());

    expect(packet.taskKey).toBe(planned.taskKey.key);
    expect(packet.packetId).toMatch(/^pkt-[0-9a-f]{32}$/);
    expect(packet.caps).toEqual({
      maxTotalBytes: 262_144,
      maxSnapshotsPerPacket: 12,
      maxDiffEntriesPerPacket: 40,
      maxBytesPerSnapshot: 16_384,
    });
    expect(packet.sourceSnapshots).toHaveLength(2);
    const source = packet.sourceSnapshots[0]!;
    expect(source.evidenceId).toBe('ev-001');
    expect(source.content).toBe('export const value = 1;\n');
    expect(source.truncated).toBe(false);
    expect(packet.sourceSnapshots[1]!.content).toBe('documented note\n');

    const prior = packet.priorAccepted;
    expect(prior).not.toBeNull();
    expect(prior!.documents).toHaveLength(1);
    const priorDocument = prior!.documents[0] as typeof observations;
    expect(priorDocument.observations[0]!.implementationId).toBe('impl-a');

    expect(packet.metadataSubset).not.toBeNull();
    const metadata = packet.metadataSubset!.content as { apps: unknown[] };
    expect(metadata.apps).toHaveLength(1);
    expect(stringFieldOf(metadata.apps, 'packageName')).toEqual([
      'com.example.app',
    ]);

    const registry = packet.registrySubset!;
    expect(stringFieldOf(registry.implementations, 'id')).toEqual(['impl-a']);
    expect(stringFieldOf(registry.providers, 'id')).toEqual(['p1']);

    const ids = packet.evidenceIndex.map((entry) => entry.id);
    expect(ids).toEqual(['ev-001', 'ev-002', 'ev-003', 'ev-004', 'ev-005']);
    for (const snapshot of packet.sourceSnapshots) {
      expect(ids).toContain(snapshot.evidenceId);
    }
    expect(new Set(ids).size).toBe(ids.length);
    expect(packet.limitations).toEqual([]);
  });

  test('enforces the snapshot cap and reports omissions honestly', async () => {
    const planned = task([
      sourceInput('src/main.ts'),
      ...extraPaths.map(sourceInput),
    ]);
    const packet = await buildEvidencePacket(planned, config());
    expect(packet.sourceSnapshots).toHaveLength(12);
    expect(
      packet.evidenceIndex.filter((entry) => entry.kind === 'source-snapshot'),
    ).toHaveLength(12);
    expect(
      packet.limitations.some((line) => /omitted 4 snapshot/.test(line)),
    ).toBe(true);
  });

  test('truncates oversized snapshots and records the loss', async () => {
    const planned = task([sourceInput('src/large.ts')]);
    const packet = await buildEvidencePacket(planned, config());
    const snapshot = packet.sourceSnapshots[0]!;
    expect(snapshot.truncated).toBe(true);
    expect(Buffer.byteLength(snapshot.content, 'utf8')).toBeLessThanOrEqual(
      16_384,
    );
    expect(
      packet.limitations.some((line) => /truncated ev-001/.test(line)),
    ).toBe(true);
    // The index digest still identifies the original input bytes.
    expect(packet.evidenceIndex[0]!.sha256).toBe(sha(largeContent));
  });

  test('includes the full registry when no prior documents cite implementations', async () => {
    const planned = task([sourceInput('src/main.ts')]);
    const packet = await buildEvidencePacket(planned, config());
    expect(packet.registrySubset!.implementations).toHaveLength(2);
    expect(packet.registrySubset!.providers).toHaveLength(2);
  });

  test('rejects traversal and inputs outside the listed path set', async () => {
    const planned = task([
      {
        kind: 'source-snapshot',
        path: '../outside.ts',
        revision,
        sha256: 'a'.repeat(64),
      },
    ]);
    await expect(buildEvidencePacket(planned, config())).rejects.toThrow(
      /traversal/,
    );

    const absolute = task([
      {
        kind: 'docs-snapshot',
        path: '/etc/passwd',
        revision: null,
        sha256: 'a'.repeat(64),
      },
    ]);
    await expect(buildEvidencePacket(absolute, config())).rejects.toThrow(
      /unsafe evidence path/,
    );
  });

  test('fails closed when an input digest does not match its bytes', async () => {
    const planned = task([
      {
        kind: 'source-snapshot',
        path: 'src/main.ts',
        revision,
        sha256: 'f'.repeat(64),
      },
    ]);
    await expect(buildEvidencePacket(planned, config())).rejects.toThrow(
      /digest mismatch/,
    );
  });

  test('records a limitation instead of inventing metadata for an unknown package', async () => {
    const planned = task([sourceInput('src/main.ts')], 'com.absent.app');
    const packet = await buildEvidencePacket(planned, config());
    expect(packet.metadataSubset).not.toBeNull();
    expect(
      (packet.metadataSubset!.content as { apps: unknown[] }).apps,
    ).toEqual([]);
    expect(
      packet.limitations.some((line) =>
        /not present in patches-list/.test(line),
      ),
    ).toBe(true);
  });

  test('emits exact content-aware slices with range-bound index entries', async () => {
    const planned = task([sourceInput('src/lines.ts')]);
    const packet = await buildEvidencePacket(planned, config(), {
      slices: [{ path: 'src/lines.ts', revision, startLine: 2, endLine: 3 }],
    });
    expect(packet.sourceSnapshots).toHaveLength(1);
    const snapshot = packet.sourceSnapshots[0]!;
    expect(snapshot.content).toBe('line-2\nline-3\n');
    expect(snapshot.lineRange).toEqual({ start: 2, end: 3 });
    expect(snapshot.truncated).toBe(false);

    const entry = packet.evidenceIndex[0]!;
    expect(entry.id).toBe(snapshot.evidenceId);
    expect(entry.kind).toBe('source-snapshot');
    expect(entry.revision).toBe(revision);
    expect(entry.path).toBe('src/lines.ts');
    expect(entry.lineRange).toEqual({ start: 2, end: 3 });
    expect(entry.sha256).toBe(sha('line-2\nline-3\n'));
    expect(packet.limitations).toEqual([]);
  });

  test('emits one slice per request and deduplicates identical ranges', async () => {
    const planned = task([sourceInput('src/lines.ts')]);
    const packet = await buildEvidencePacket(planned, config(), {
      slices: [
        { path: 'src/lines.ts', revision, startLine: 4, endLine: 4 },
        { path: 'src/lines.ts', revision, startLine: 1, endLine: 1 },
        { path: 'src/lines.ts', revision, startLine: 4, endLine: 4 },
      ],
    });
    expect(packet.sourceSnapshots).toHaveLength(2);
    expect(packet.sourceSnapshots.map((snapshot) => snapshot.content)).toEqual([
      'line-4\n',
      'line-1\n',
    ]);
    expect(
      packet.sourceSnapshots.map((snapshot) => snapshot.lineRange),
    ).toEqual([
      { start: 4, end: 4 },
      { start: 1, end: 1 },
    ]);
  });

  test('slices dataset worktree docs bytes with a null revision', async () => {
    const planned = task([datasetInput('docs-snapshot', 'docs/notes.md')]);
    const packet = await buildEvidencePacket(planned, config(), {
      slices: [
        { path: 'docs/notes.md', revision: null, startLine: 1, endLine: 1 },
      ],
    });
    expect(packet.sourceSnapshots[0]!.content).toBe('documented note\n');
    expect(packet.sourceSnapshots[0]!.lineRange).toEqual({
      start: 1,
      end: 1,
    });
    expect(packet.evidenceIndex[0]!.revision).toBeNull();
  });

  test('rejects slice requests outside the listed inputs and invalid ranges', async () => {
    const planned = task([sourceInput('src/lines.ts')]);
    await expect(
      buildEvidencePacket(planned, config(), {
        slices: [
          {
            path: 'src/not-listed.ts',
            revision,
            startLine: 1,
            endLine: 1,
          },
        ],
      }),
    ).rejects.toThrow(/not a snapshot input/);

    for (const [startLine, endLine] of [
      [0, 1],
      [3, 2],
      [1.5, 2],
      [1, 5],
    ] as const) {
      await expect(
        buildEvidencePacket(planned, config(), {
          slices: [{ path: 'src/lines.ts', revision, startLine, endLine }],
        }),
      ).rejects.toThrow(/invalid line range|exceeds/);
    }

    await expect(
      buildEvidencePacket(planned, config(), {
        slices: [
          { path: 'src/lines.ts', revision: 'main', startLine: 1, endLine: 1 },
        ],
      }),
    ).rejects.toThrow(/full 40-hex revision/);
  });

  test('honors per-call caps and rejects malformed overrides', async () => {
    const planned = task([sourceInput('src/main.ts')]);
    const packet = await buildEvidencePacket(planned, config(), {
      caps: { maxBytesPerSnapshot: 10, maxSnapshotsPerPacket: 10 },
    });
    expect(packet.caps).toEqual({
      maxTotalBytes: 262_144,
      maxSnapshotsPerPacket: 10,
      maxDiffEntriesPerPacket: 40,
      maxBytesPerSnapshot: 10,
    });
    expect(packet.sourceSnapshots[0]!.truncated).toBe(true);
    expect(
      Buffer.byteLength(packet.sourceSnapshots[0]!.content, 'utf8'),
    ).toBeLessThanOrEqual(10);

    for (const caps of [
      { maxBytesPerSnapshot: -1 },
      { maxTotalBytes: 1.5 },
      { unexpectedCap: 1 },
    ]) {
      await expect(
        buildEvidencePacket(planned, config(), {
          caps: caps as never,
        }),
      ).rejects.toThrow(/cap/);
    }
  });
});

describe('reviewed base documents', () => {
  test('keeps identity-only base documents out of the packet', async () => {
    const baseDocument = datasetInput(
      'docs-snapshot',
      'apps/com.example.app/1.0.0/observations.json',
    );
    const carrier: TaskInput = {
      kind: 'prior-document',
      path: 'insights/apps/com.example.app/coverage-candidates.json',
      revision: null,
      sha256: 'f'.repeat(64),
    };
    const packet = await buildEvidencePacket(
      task([baseDocument, carrier]),
      config(),
    );
    expect(
      packet.evidenceIndex.some((entry) =>
        entry.path.endsWith('coverage-candidates.json'),
      ),
    ).toBe(false);
    expect(packet.sourceSnapshots.length).toBeGreaterThan(0);
  });
});

describe('artifact evidence packets', () => {
  function artifactEvidenceInput(
    doc: unknown,
    rootDir = join(root, 'artifact-evidence'),
  ): TaskInput {
    mkdirSync(join(rootDir, 'com.example.app'), { recursive: true });
    const bytes = Buffer.from(JSON.stringify(doc), 'utf8');
    writeFileSync(join(rootDir, 'com.example.app', '1.0.0.json'), bytes);
    return {
      kind: 'artifact-evidence',
      path: 'com.example.app/1.0.0.json',
      revision: null,
      sha256: sha(bytes),
    };
  }

  const doc = {
    schemaVersion: 1,
    kind: 'apk-lab-insights-evidence',
    target: { packageName: 'com.example.app', version: '1.0.0' },
    evidenceDigest: 'f'.repeat(64),
  };

  test('carries a configured evidence document as a snapshot', async () => {
    const input = artifactEvidenceInput(doc);
    const planned = task([input]);
    const packet = await buildEvidencePacket(planned, {
      ...config(),
      artifacts: { evidencePath: join(root, 'artifact-evidence') },
    });
    const entry = packet.evidenceIndex.find(
      (item) => item.kind === 'artifact-evidence',
    );
    expect(entry?.path).toBe('com.example.app/1.0.0.json');
    expect(entry?.sha256).toBe(input.sha256);
    expect(entry?.revision).toBeNull();
    const snapshot = packet.sourceSnapshots.find(
      (item) => item.evidenceId === entry!.id,
    );
    expect(snapshot?.content).toContain('apk-lab-insights-evidence');
    expect(snapshot?.truncated).toBe(false);
  });

  test('fails closed without a configured evidence directory', async () => {
    const input = artifactEvidenceInput(doc);
    await expect(buildEvidencePacket(task([input]), config())).rejects.toThrow(
      /no configured evidence directory/,
    );
  });
});
