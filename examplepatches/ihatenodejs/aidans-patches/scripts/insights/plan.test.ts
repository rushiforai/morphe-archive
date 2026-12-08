import { afterEach, describe, expect, test } from 'bun:test';
import {
  cpSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { canonicalJson, fingerprint } from './canonical';
import { loadDataset } from './dataset';
import type {
  BackfillManifest,
  BackfillTarget,
  RepositoryScope,
  TargetProvenance,
} from './historical-types';
import { packageSlug, versionSlug } from './ids';
import { planBackfill } from './plan';
import type { ObservationsDocument } from './types';

const repositoryRoot = fileURLToPath(new URL('../../', import.meta.url));
const realDataset = loadDataset(join(repositoryRoot, 'insights'));
const sidelineCommit = '58b0c02ec9e0658d85fc6c0079acf9f78632166b';
const sidelineEvidenceCommit = '745419f9034896164bd2bea6a17004feeac70c0e';
const roots: string[] = [];
afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});

const repository: RepositoryScope = {
  headRevision: 'a'.repeat(40),
  headTree: 'b'.repeat(40),
  shallow: false,
  complete: true,
  commitCount: 10,
  roots: ['c'.repeat(40)],
  heads: [{ name: 'refs/heads/main', oid: 'a'.repeat(40) }],
  tags: [],
  missingBlobCount: 0,
};

function target(
  packageName: string,
  version: string,
  overrides: Partial<BackfillTarget> = {},
): BackfillTarget {
  return {
    id: `bf-${packageSlug(packageName)}-${versionSlug(version)}`,
    packageName,
    version,
    versionCode: null,
    variant: null,
    channels: ['stable'],
    sourceRevision: 'd'.repeat(40),
    snapshotBlobOid: null,
    metadataSha256: null,
    chronology: {
      firstCommitIndex: 1,
      lastCommitIndex: 1,
      firstCommitTime: 1_700_000_000,
    },
    predecessor: null,
    supportIntervals: [],
    evidenceKinds: ['release-metadata'],
    evidenceAvailability: 'full',
    classification: 'historical',
    provenance: [],
    ...overrides,
  };
}

function manifest(targets: BackfillTarget[]): BackfillManifest {
  return {
    kind: 'insights-backfill-manifest',
    manifestVersion: 1,
    repository,
    targets,
    unresolved: [],
  };
}

function provenance(revision: string): TargetProvenance {
  return {
    kind: 'release-metadata',
    revision,
    path: 'patches-list.json',
    note: 'Fixture evidence',
  };
}

describe('backfill planning', () => {
  test('classifies missing, stale, up-to-date, and unresolved targets', () => {
    const unknownPackage = 'com.example.absent';
    const report = planBackfill({
      dataset: realDataset,
      manifest: manifest([
        target(unknownPackage, '9.9.9', {
          sourceRevision: 'd'.repeat(40),
        }),
        target('com.sidelineswap.android', '2.3.2', {
          sourceRevision: 'e'.repeat(40),
          chronology: {
            firstCommitIndex: 5,
            lastCommitIndex: null,
            firstCommitTime: null,
          },
          supportIntervals: [
            {
              firstRevision: sidelineCommit,
              firstCommitIndex: 2,
              lastRevision: null,
              lastCommitIndex: null,
            },
          ],
        }),
        target('com.adobe.reader', '26.9.2.50367', {
          sourceRevision: sidelineCommit,
          chronology: {
            firstCommitIndex: 2,
            lastCommitIndex: 2,
            firstCommitTime: null,
          },
        }),
        target('com.example.unresolved', '1.0.0', {
          sourceRevision: 'f'.repeat(40),
          evidenceAvailability: 'none',
          classification: 'unresolved',
        }),
        target('com.example.unresolvedmissing', '2.0.0', {
          sourceRevision: 'f'.repeat(40),
          classification: 'unresolved',
        }),
      ]),
    });
    const byId = new Map(report.tasks.map((task) => [task.targetId, task]));
    expect(byId.get(target(unknownPackage, '9.9.9').id)!.status).toBe(
      'missing',
    );
    expect(
      byId.get(target('com.sidelineswap.android', '2.3.2').id)!.status,
    ).toBe('stale');
    expect(
      byId.get(target('com.adobe.reader', '26.9.2.50367').id)!.status,
    ).toBe('up-to-date');
    expect(byId.get(target('com.example.unresolved', '1.0.0').id)!.status).toBe(
      'unresolved',
    );
    expect(
      byId.get(target('com.example.unresolvedmissing', '2.0.0').id)!.status,
    ).toBe('unresolved');
  });

  test('a document without git-commit evidence is conservatively stale', () => {
    const root = mkdtempSync(join(tmpdir(), 'insights-plan-nocommits-'));
    roots.push(root);
    const datasetPath = join(root, 'insights');
    cpSync(join(repositoryRoot, 'insights'), datasetPath, { recursive: true });
    const appPath = join(datasetPath, 'apps', 'com.example.nocommits', '1.0.0');
    mkdirSync(appPath, { recursive: true });
    writeFileSync(
      join(appPath, 'observations.json'),
      canonicalJson({
        documentType: 'observations',
        schemaVersion: 1,
        packageName: 'com.example.nocommits',
        versionName: '1.0.0',
        versionCode: null,
        observations: [],
        decisions: [],
      }),
    );
    const report = planBackfill({
      dataset: loadDataset(datasetPath),
      manifest: manifest([
        target('com.example.nocommits', '1.0.0', {
          sourceRevision: 'a'.repeat(40),
          chronology: {
            firstCommitIndex: 1,
            lastCommitIndex: 1,
            firstCommitTime: null,
          },
        }),
      ]),
    });
    expect(report.tasks[0].status).toBe('stale');
    expect(report.tasks[0].estimatedWorkUnits).toBe(1);
  });

  test('a document with unknown commit evidence is conservatively stale', () => {
    const report = planBackfill({
      dataset: realDataset,
      manifest: manifest([
        target('com.sidelineswap.android', '2.3.2', {
          sourceRevision: 'a'.repeat(40),
          chronology: {
            firstCommitIndex: 1,
            lastCommitIndex: 1,
            firstCommitTime: null,
          },
        }),
      ]),
    });
    expect(report.tasks[0].status).toBe('stale');
  });

  test('joins accepted decisions deterministically for reviewed status', () => {
    const root = mkdtempSync(join(tmpdir(), 'insights-plan-reviewed-'));
    roots.push(root);
    const datasetPath = join(root, 'insights');
    cpSync(join(repositoryRoot, 'insights'), datasetPath, { recursive: true });
    const documentPath = join(
      datasetPath,
      'apps',
      'com.sidelineswap.android',
      '2.3.2',
      'observations.json',
    );
    const document = JSON.parse(
      readFileSync(documentPath, 'utf8'),
    ) as ObservationsDocument;
    const observation = document.observations[0];
    const observationContent: Record<string, unknown> = { ...observation };
    delete observationContent.scopeFingerprint;
    const withArtifact = {
      ...observationContent,
      artifact: {
        packageName: document.packageName,
        versionName: document.versionName,
        versionCode: document.versionCode,
        variant: null,
        splitSet: null,
        artifactDigest: null,
        signerDigest: null,
        unresolved: [
          '/artifactDigest',
          '/signerDigest',
          '/splitSet',
          '/variant',
        ],
      },
    };
    const artifactObservation = {
      ...withArtifact,
      scopeFingerprint: fingerprint(withArtifact),
    };
    const content = {
      recordId: artifactObservation.id,
      scopeFingerprint: artifactObservation.scopeFingerprint,
      disposition: 'accepted' as const,
      reviewer: 'Independent fixture reviewer',
      decidedAt: '2026-11-27T00:00:00Z',
      previousDecision: null,
    };
    const decision = { id: fingerprint(content), ...content };
    writeFileSync(
      documentPath,
      canonicalJson({
        ...document,
        observations: [artifactObservation, ...document.observations.slice(1)],
        decisions: [decision],
      }),
    );
    const dataset = loadDataset(datasetPath);
    const report = planBackfill({
      dataset,
      manifest: manifest([
        target('com.sidelineswap.android', '2.3.2', {
          sourceRevision: sidelineEvidenceCommit,
          chronology: {
            firstCommitIndex: 2,
            lastCommitIndex: 2,
            firstCommitTime: null,
          },
        }),
        target('com.sidelineswap.android', '1.52.0', {
          sourceRevision: sidelineCommit,
          chronology: {
            firstCommitIndex: 2,
            lastCommitIndex: 2,
            firstCommitTime: null,
          },
        }),
      ]),
    });
    const reviewed = report.tasks.find((task) => task.version === '2.3.2')!;
    expect(reviewed.status).toBe('up-to-date');
    expect(reviewed.reviewed).toBe(true);
    expect(report.summary.reviewed).toBe(1);
    expect(report.summary.unreviewed).toBe(1);

    const seeded = planBackfill({
      dataset: realDataset,
      manifest: manifest([target('com.sidelineswap.android', '2.3.2')]),
    });
    expect(seeded.tasks[0].reviewed).toBe(false);
  });

  test('propagates predecessor dependencies and independent branches', () => {
    const older = target('com.sidelineswap.android', '1.52.0', {
      sourceRevision: 'a'.repeat(40),
      chronology: {
        firstCommitIndex: 4,
        lastCommitIndex: 4,
        firstCommitTime: null,
      },
    });
    const newer = target('com.sidelineswap.android', '2.3.2', {
      sourceRevision: 'a'.repeat(40),
      chronology: {
        firstCommitIndex: 4,
        lastCommitIndex: 4,
        firstCommitTime: null,
      },
      predecessor: '1.52.0',
      provenance: [provenance('a'.repeat(40))],
    });
    const isolated = target('com.example.isolated', '3.0.0');
    const report = planBackfill({
      dataset: realDataset,
      manifest: manifest([newer, isolated, older]),
    });
    const byId = new Map(report.tasks.map((task) => [task.targetId, task]));
    expect(byId.get(newer.id)!.dependencies).toEqual([older.id]);
    expect(byId.get(newer.id)!.independent).toBe(false);
    expect(byId.get(older.id)!.independent).toBe(false);
    expect(byId.get(isolated.id)!.independent).toBe(true);
    expect(report.summary.independentBranches).toBe(1);
    expect(byId.get(newer.id)!.estimatedWorkUnits).toBe(1);
    expect(byId.get(older.id)!.estimatedWorkUnits).toBe(1);
    expect(byId.get(isolated.id)!.estimatedWorkUnits).toBe(
      2 + isolated.evidenceKinds.length,
    );
  });

  test('reports consistent counts, deterministic bytes, and heuristic units', () => {
    const targets = [
      target('com.example.absent', '1.0.0', {
        evidenceKinds: ['release-metadata', 'docs'],
      }),
      target('com.sidelineswap.android', '2.3.2', {
        sourceRevision: 'a'.repeat(40),
        chronology: {
          firstCommitIndex: 1,
          lastCommitIndex: 1,
          firstCommitTime: null,
        },
      }),
      target('com.adobe.reader', '26.9.2.50367', {
        sourceRevision: sidelineCommit,
        chronology: {
          firstCommitIndex: 2,
          lastCommitIndex: 2,
          firstCommitTime: null,
        },
      }),
      target('com.example.unresolved', '1.0.0', {
        evidenceAvailability: 'none',
      }),
    ];
    const request = { dataset: realDataset, manifest: manifest(targets) };
    const first = planBackfill(request);
    const second = planBackfill(request);
    expect(canonicalJson(first)).toBe(canonicalJson(second));
    expect(first.tasks.map((task) => task.targetId)).toEqual(
      [...first.tasks]
        .sort(
          (left, right) =>
            Buffer.compare(
              Buffer.from(left.packageName),
              Buffer.from(right.packageName),
            ) ||
            Buffer.compare(
              Buffer.from(left.targetId),
              Buffer.from(right.targetId),
            ),
        )
        .map((task) => task.targetId),
    );
    const count = (status: string) =>
      first.tasks.filter((task) => task.status === status).length;
    expect(first.summary).toMatchObject({
      total: first.tasks.length,
      missing: count('missing'),
      stale: count('stale'),
      upToDate: count('up-to-date'),
      unresolved: count('unresolved'),
      reviewed: first.tasks.filter((task) => task.reviewed).length,
      unreviewed: first.tasks.filter((task) => !task.reviewed).length,
      independentBranches: first.tasks.filter((task) => task.independent)
        .length,
      estimatedWorkUnits: first.tasks.reduce(
        (total, task) => total + task.estimatedWorkUnits,
        0,
      ),
    });
    expect(first.dryRun).toBe(true);
    expect(first.limitation).toContain('not a token cost');
    expect(first.limitation).toContain('No model or AI call');
    for (const task of first.tasks) {
      expect(Number.isInteger(task.estimatedWorkUnits)).toBe(true);
      expect(Object.hasOwn(task, 'tokens')).toBe(false);
    }
  });
});
