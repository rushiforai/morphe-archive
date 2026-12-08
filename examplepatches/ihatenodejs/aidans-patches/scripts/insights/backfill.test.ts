import { describe, expect, test } from 'bun:test';
import { mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import {
  buildManifest,
  loadBackfillManifest,
  serializeBackfillManifest,
  validateBackfillManifest,
} from './backfill';
import type {
  BackfillManifest,
  CommitNode,
  DiscoveryDiagnostic,
  DiscoveryReport,
  InventoryApp,
  InventorySnapshot,
  RepositoryScope,
} from './historical-types';
import type { Channel } from './types';

const H = (value: number): string => value.toString(16).padStart(40, '0');
const SHA = (value: number): string => value.toString(16).padStart(64, '0');

const commit = (
  index: number,
  releaseChannel: Channel | null = null,
): CommitNode => ({
  oid: H(index + 1),
  tree: H(0x100 + index),
  parents: index === 0 ? [] : [H(index)],
  subject: `commit ${index}`,
  commitIndex: index,
  commitTime: 1_700_000_000 + index,
  isReleaseCommit: false,
  releaseVersion: null,
  releaseChannel,
});

const app = (
  packageName: string,
  versions: string[],
  versionCodes: Record<string, number> | null = null,
): InventoryApp => ({ packageName, versions, versionCodes, patchNames: [] });

const snapshot = (
  id: number,
  revision: number,
  apps: InventoryApp[] | null,
  options: { channel?: Channel | null; version?: string | null } = {},
): InventorySnapshot => ({
  blobOid: H(0x500 + id),
  metadataSha256: SHA(0x600 + id),
  revisions: [H(revision)],
  version: options.version ?? null,
  channel: options.channel ?? null,
  tagName: null,
  apps,
});

const repository = (commits: CommitNode[]): RepositoryScope => {
  const head = commits[commits.length - 1];
  return {
    headRevision: head.oid,
    headTree: H(0x900),
    shallow: false,
    complete: true,
    commitCount: commits.length,
    roots: [commits[0].oid],
    heads: [{ name: 'main', oid: head.oid }],
    tags: [],
    missingBlobCount: 0,
  };
};

const report = (
  commits: CommitNode[],
  snapshots: InventorySnapshot[],
  extras: Partial<
    Pick<
      DiscoveryReport,
      'declarations' | 'docs' | 'scopedCommits' | 'diagnostics'
    >
  > = {},
): DiscoveryReport => ({
  repository: repository(commits),
  commits,
  snapshots,
  declarations: extras.declarations ?? [],
  docs: extras.docs ?? [],
  scopedCommits: extras.scopedCommits ?? [],
  diagnostics: extras.diagnostics ?? [],
});

const clone = <T>(value: T): T => structuredClone(value);

const diagnostic = (
  code: DiscoveryDiagnostic['code'],
  message: string,
  path: string | null = null,
  revision: string | null = null,
): DiscoveryDiagnostic => ({ code, message, path, revision });

describe('backfill manifest', () => {
  test('deduplicates a metadata blob observed at two revisions', () => {
    const commits = [commit(0), commit(1), commit(2), commit(3)];
    const inventory = snapshot(1, 2, [
      app('com.example.one', ['1.0.0'], { '1.0.0': 7 }),
    ]);
    inventory.revisions = [H(2), H(3)];
    const manifest = buildManifest(report(commits, [inventory]));
    expect(manifest.targets).toHaveLength(1);
    const target = manifest.targets[0];
    expect(target.id).toBe('bf-com-example-one-1.0.0');
    expect(target.supportIntervals).toEqual([
      {
        firstRevision: H(2),
        firstCommitIndex: 1,
        lastRevision: null,
        lastCommitIndex: null,
      },
    ]);
    expect(target.provenance).toHaveLength(1);
    expect(target.provenance[0].kind).toBe('generated-inventory');
    expect(target.provenance[0].revision).toBe(H(2));
    expect(target.snapshotBlobOid).toBe(H(0x501));
    expect(target.metadataSha256).toBe(SHA(0x601));
    expect(target.versionCode).toBe(7);
    expect(target.evidenceKinds).toEqual(['generated-inventory']);
    expect(target.evidenceAvailability).toBe('partial');
    expect(target.classification).toBe('current');
  });

  test('closes intervals on removal and opens a new one on reintroduction', () => {
    const commits = [commit(0), commit(1), commit(2), commit(3)];
    const manifest = buildManifest(
      report(commits, [
        snapshot(1, 2, [app('com.example.cycle', ['1.0.0'], { '1.0.0': 1 })]),
        snapshot(2, 3, [app('com.example.cycle', ['2.0.0'], { '2.0.0': 2 })]),
        snapshot(3, 4, [app('com.example.cycle', ['1.0.0'], { '1.0.0': 1 })]),
      ]),
    );
    const reintroduced = manifest.targets.find(
      (target) => target.version === '1.0.0',
    )!;
    expect(reintroduced.supportIntervals).toEqual([
      {
        firstRevision: H(2),
        firstCommitIndex: 1,
        lastRevision: H(2),
        lastCommitIndex: 1,
      },
      {
        firstRevision: H(4),
        firstCommitIndex: 3,
        lastRevision: null,
        lastCommitIndex: null,
      },
    ]);
    expect(reintroduced.classification).toBe('reintroduced');
    const removed = manifest.targets.find(
      (target) => target.version === '2.0.0',
    )!;
    expect(removed.supportIntervals).toEqual([
      {
        firstRevision: H(3),
        firstCommitIndex: 2,
        lastRevision: H(3),
        lastCommitIndex: 2,
      },
    ]);
    expect(removed.classification).toBe('historical');
    expect(removed.chronology).toEqual({
      firstCommitIndex: 2,
      lastCommitIndex: 2,
      firstCommitTime: 1_700_000_002,
    });
  });

  test('keeps intervals open across unparseable inventories', () => {
    const commits = [commit(0), commit(1), commit(2), commit(3)];
    const manifest = buildManifest(
      report(commits, [
        snapshot(1, 2, [app('com.example.unknown', ['1.0.0'], { '1.0.0': 1 })]),
        snapshot(2, 3, null),
        snapshot(3, 4, [app('com.example.unknown', ['1.0.0'], { '1.0.0': 1 })]),
      ]),
    );
    const target = manifest.targets[0];
    expect(target.supportIntervals).toEqual([
      {
        firstRevision: H(2),
        firstCommitIndex: 1,
        lastRevision: null,
        lastCommitIndex: null,
      },
    ]);
    expect(target.provenance).toHaveLength(2);
    expect(target.classification).toBe('current');
  });

  test('orders predecessors by commit chronology, not semver', () => {
    const commits = [commit(0), commit(1), commit(2), commit(3)];
    const manifest = buildManifest(
      report(commits, [
        snapshot(1, 2, [app('com.example.order', ['9.0.0'], { '9.0.0': 9 })]),
        snapshot(2, 3, [
          app('com.example.order', ['10.0.1'], { '10.0.1': 10 }),
        ]),
        snapshot(3, 4, [
          app('com.example.order', ['2.0.0-alpha'], { '2.0.0-alpha': 2 }),
        ]),
      ]),
    );
    const predecessors = Object.fromEntries(
      manifest.targets.map((target) => [target.version, target.predecessor]),
    );
    expect(predecessors).toEqual({
      '9.0.0': null,
      '10.0.1': '9.0.0',
      '2.0.0-alpha': '10.0.1',
    });
  });

  test('reports conflicting version codes but not absent codes as unresolved', () => {
    const commits = [commit(0), commit(1), commit(2)];
    const manifest = buildManifest(
      report(commits, [
        snapshot(1, 2, [
          app('com.example.conflict', ['1.0.0'], { '1.0.0': 10 }),
          app('com.example.absent', ['2.0.0']),
        ]),
        snapshot(2, 3, [
          app('com.example.conflict', ['1.0.0'], { '1.0.0': 11 }),
          app('com.example.absent', ['2.0.0']),
        ]),
      ]),
    );
    const conflict = manifest.targets.find(
      (target) => target.packageName === 'com.example.conflict',
    )!;
    const absent = manifest.targets.find(
      (target) => target.packageName === 'com.example.absent',
    )!;
    expect(conflict.versionCode).toBeNull();
    expect(absent.versionCode).toBeNull();
    expect(conflict.classification).toBe('unresolved');
    expect(absent.classification).toBe('current');
    expect(manifest.unresolved).toHaveLength(1);
    expect(manifest.unresolved.map((item) => item.id)).toEqual([
      'unresolved-001',
    ]);
    expect(
      manifest.unresolved.some(
        (item) => item.packageName === 'com.example.absent',
      ),
    ).toBe(false);
    expect(manifest.unresolved[0].packageName).toBe('com.example.conflict');
    expect(manifest.unresolved[0].reason).toContain(
      'Conflicting version codes',
    );
    expect(manifest.unresolved[0].evidence).toBe(`${H(2)}, ${H(3)}`);
    expect(
      manifest.unresolved.every(
        (item) =>
          item.code === 'DISCOVERY_VERSION_CODE_UNRESOLVED' &&
          item.revision !== null,
      ),
    ).toBe(true);
  });

  test('derives ids from packageSlug and versionSlug only', () => {
    const manifest = buildManifest(
      report(
        [commit(0), commit(1)],
        [
          snapshot(1, 2, [
            app('com.example.My_App', ['1.2.3-SNAPSHOT'], {
              '1.2.3-SNAPSHOT': 3,
            }),
          ]),
        ],
      ),
    );
    expect(manifest.targets[0].id).toBe('bf-com-example-my-app-1.2.3-SNAPSHOT');
    expect(manifest.targets[0].variant).toBeNull();
  });

  test('leaves snapshot identity null for declaration-only targets', () => {
    const manifest = buildManifest(
      report([commit(0), commit(1)], [], {
        declarations: [
          {
            revision: H(2),
            path: 'patches/src/main/kotlin/app/aidan/patches/example/shared/Constants.kt',
            lines: null,
            compatObject: 'Constants.COMPATIBILITY',
            packageName: 'com.example.decl',
            versions: ['0.9.0'],
            unresolvedVersions: [],
          },
        ],
        docs: [
          {
            revision: H(2),
            path: 'docs/patches/example.md',
            lines: null,
            versions: ['0.9.0'],
            packageNameHint: 'com.example.decl',
          },
        ],
      }),
    );
    const target = manifest.targets[0];
    expect(target.snapshotBlobOid).toBeNull();
    expect(target.metadataSha256).toBeNull();
    expect(target.variant).toBeNull();
    expect(target.supportIntervals).toEqual([]);
    expect(target.evidenceKinds).toEqual(['docs', 'kotlin-declaration']);
    expect(target.evidenceAvailability).toBe('partial');
    expect(target.sourceRevision).toBe(H(2));
    expect(target.classification).toBe('historical');
    expect(manifest.unresolved).toHaveLength(0);
  });

  test('aggregates snapshot, declaration, docs and scoped-commit evidence', () => {
    const packageName = 'com.example.evidence';
    const manifest = buildManifest(
      report(
        [commit(0), commit(1, 'dev'), commit(2), commit(3), commit(4)],
        [
          snapshot(1, 2, [app(packageName, ['1.0.0'], { '1.0.0': 5 })], {
            channel: 'stable',
          }),
        ],
        {
          declarations: [
            {
              revision: H(3),
              path: 'patches/src/main/kotlin/app/aidan/patches/example/shared/Constants.kt',
              lines: { start: 2, end: 8 },
              compatObject: 'Constants.COMPATIBILITY',
              packageName,
              versions: ['1.0.0'],
              unresolvedVersions: [],
            },
          ],
          docs: [
            {
              revision: H(4),
              path: 'docs/patches/example.md',
              lines: null,
              versions: ['1.0.0'],
              packageNameHint: packageName,
            },
          ],
          scopedCommits: [
            {
              oid: H(5),
              subject: 'bump(example): support 1.0.0',
              packageName,
              kinds: ['support'],
              paths: ['b.ts'],
              renames: [],
            },
            {
              oid: H(4),
              subject: 'chore(example): cleanup',
              packageName,
              kinds: ['chore'],
              paths: ['c.ts'],
              renames: [],
            },
          ],
        },
      ),
    );
    const target = manifest.targets[0];
    expect(target.evidenceKinds).toEqual([
      'docs',
      'generated-inventory',
      'kotlin-declaration',
      'scoped-commit',
    ]);
    expect(target.evidenceAvailability).toBe('full');
    expect(target.sourceRevision).toBe(H(2));
    expect(target.channels).toEqual(['dev', 'stable']);
    expect(target.provenance.map((item) => item.kind)).toEqual([
      'docs',
      'generated-inventory',
      'kotlin-declaration',
      'scoped-commit',
    ]);
    expect(target.provenance).toHaveLength(4);
  });

  test('sorts targets, provenance and unresolved items deterministically', () => {
    const manifest = buildManifest(
      report(
        [commit(0), commit(1), commit(2)],
        [
          snapshot(1, 2, [
            app('com.example.b', ['1.0.0'], { '1.0.0': 1 }),
            app('com.example.a', ['1.0.0'], { '1.0.0': 1 }),
          ]),
          snapshot(2, 3, null),
        ],
        {
          diagnostics: [
            diagnostic(
              'DISCOVERY_METADATA_UNPARSEABLE',
              'z message',
              'patches-list.json',
              H(2),
            ),
            diagnostic('DISCOVERY_MISSING_BLOBS', 'a message', null, H(3)),
            diagnostic(
              'DISCOVERY_METADATA_UNPARSEABLE',
              'a message',
              'patches-list.json',
              H(2),
            ),
          ],
        },
      ),
    );
    expect(manifest.targets.map((target) => target.packageName)).toEqual([
      'com.example.a',
      'com.example.b',
    ]);
    expect(manifest.unresolved.map((item) => item.id)).toEqual([
      'unresolved-001',
      'unresolved-002',
      'unresolved-003',
    ]);
    expect(manifest.unresolved.map((item) => item.reason)).toEqual([
      'a message',
      'z message',
      'a message',
    ]);
    expect(manifest.unresolved[0].code).toBe('DISCOVERY_METADATA_UNPARSEABLE');
    expect(manifest.unresolved[0].evidence).toBe(`patches-list.json@${H(2)}`);
    expect(manifest.unresolved[2].evidence).toBe(H(3));
  });

  test('assigns stable unresolved ids regardless of input order', () => {
    const commits = [commit(0), commit(1), commit(2)];
    const snapshots = [
      snapshot(1, 2, [app('com.example.order', ['1.0.0'], { '1.0.0': 1 })]),
    ];
    const diagnostics = [
      diagnostic('DISCOVERY_METADATA_UNPARSEABLE', 'a', 'b.json', H(2)),
      diagnostic('DISCOVERY_METADATA_UNPARSEABLE', 'a', 'b.json', H(3)),
      diagnostic('DISCOVERY_MISSING_BLOBS', 'a', null, H(3)),
    ];
    const first = buildManifest(report(commits, snapshots, { diagnostics }));
    const second = buildManifest(
      report(commits, snapshots, {
        diagnostics: [...diagnostics].reverse(),
      }),
    );
    expect(serializeBackfillManifest(first)).toBe(
      serializeBackfillManifest(second),
    );
    expect(first.unresolved.map((item) => item.id)).toEqual(
      second.unresolved.map((item) => item.id),
    );
  });

  test('two builds from equal inputs serialize byte-identically', () => {
    const commits = [commit(0), commit(1), commit(2)];
    const input = report(commits, [
      snapshot(1, 2, [
        app('com.example.a', ['1.0.0'], { '1.0.0': 1 }),
        app('com.example.b', ['2.0.0'], { '2.0.0': 2 }),
      ]),
      snapshot(2, 3, [app('com.example.a', ['1.1.0'], { '1.1.0': 3 })]),
    ]);
    expect(serializeBackfillManifest(buildManifest(input))).toBe(
      serializeBackfillManifest(buildManifest(input)),
    );
  });

  test('validation accepts a built manifest and rejects mutations', () => {
    const valid = buildManifest(
      report(
        [commit(0), commit(1), commit(2)],
        [
          snapshot(1, 2, [
            app('com.example.a', ['1.0.0'], { '1.0.0': 1 }),
            app('com.example.b', ['2.0.0'], { '2.0.0': 2 }),
          ]),
          snapshot(2, 3, [app('com.example.a', ['1.1.0'], { '1.1.0': 3 })]),
        ],
      ),
    );
    expect(validateBackfillManifest(valid)).toEqual(valid);

    const wrongKind = clone(valid) as unknown as { kind: string };
    wrongKind.kind = 'wrong';
    expect(() =>
      validateBackfillManifest(wrongKind as unknown as BackfillManifest),
    ).toThrow(/Invalid backfill manifest: kind/);

    const wrongVersion = clone(valid) as unknown as { manifestVersion: number };
    wrongVersion.manifestVersion = 2;
    expect(() =>
      validateBackfillManifest(wrongVersion as unknown as BackfillManifest),
    ).toThrow(/Invalid backfill manifest: manifestVersion/);

    const unsortedTargets = clone(valid);
    unsortedTargets.targets.reverse();
    expect(() => validateBackfillManifest(unsortedTargets)).toThrow(
      /Invalid backfill manifest: targets are not sorted/,
    );

    const idCollision = clone(valid);
    idCollision.targets[1].id = idCollision.targets[0].id;
    expect(() => validateBackfillManifest(idCollision)).toThrow(
      /Invalid backfill manifest/,
    );

    const unsortedUnresolved = buildManifest(
      report(
        [commit(0), commit(1)],
        [snapshot(1, 2, [app('com.example.a', ['1.0.0'], { '1.0.0': 1 })])],
        {
          diagnostics: [
            diagnostic('DISCOVERY_METADATA_UNPARSEABLE', 'a', 'a.json', H(2)),
            diagnostic('DISCOVERY_MISSING_BLOBS', 'b', 'b.json', H(2)),
          ],
        },
      ),
    );
    expect(unsortedUnresolved.unresolved).toHaveLength(2);
    const mutatedUnresolved = clone(unsortedUnresolved);
    mutatedUnresolved.unresolved.reverse();
    expect(() => validateBackfillManifest(mutatedUnresolved)).toThrow(
      /Invalid backfill manifest/,
    );
  });

  test('loads canonical bytes and rejects non-canonical files', () => {
    const valid = buildManifest(
      report(
        [commit(0), commit(1)],
        [snapshot(1, 2, [app('com.example.load', ['1.0.0'], { '1.0.0': 1 })])],
      ),
    );
    const directory = mkdtempSync(join(tmpdir(), 'insights-backfill-'));
    const path = join(directory, 'historical-backfill-manifest.json');
    try {
      writeFileSync(path, serializeBackfillManifest(valid));
      expect(loadBackfillManifest(path)).toEqual(valid);

      writeFileSync(path, `${JSON.stringify(valid, null, 2)}\n`);
      expect(() => loadBackfillManifest(path)).toThrow(
        /Invalid backfill manifest: bytes are not canonical JSON/,
      );

      writeFileSync(
        path,
        serializeBackfillManifest(valid).replace(
          '"kind": "insights-backfill-manifest"',
          '"kind": "wrong"',
        ),
      );
      expect(() => loadBackfillManifest(path)).toThrow(
        /Invalid backfill manifest: kind/,
      );
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });
});
