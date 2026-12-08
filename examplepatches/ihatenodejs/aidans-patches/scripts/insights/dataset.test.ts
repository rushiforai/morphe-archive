import { afterEach, describe, expect, test } from 'bun:test';
import { createHash } from 'node:crypto';
import {
  existsSync,
  mkdtempSync,
  mkdirSync,
  readFileSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { canonicalJson, fingerprint } from './canonical';
import {
  checkCoverageInputs,
  loadDataset,
  writeDatasetDocument,
} from './dataset';
import { evidenceLink, escapeEvidenceText } from './evidence';
import type {
  CoverageDocument,
  GitBlobEvidence,
  InsightsDocument,
  ObservationsDocument,
} from './types';
import providerFixture from '../../insights/schema/fixtures/valid/providers.json';
import observationFixture from '../../insights/schema/fixtures/valid/documented-adobe-reader.json';
import candidateFixture from '../../insights/schema/fixtures/valid/documented-coverage-candidate.json';

const roots: string[] = [];
afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});
const clone = <T>(value: T): T => structuredClone(value);
const taxonomy = {
  documentType: 'taxonomy',
  schemaVersion: 1,
  categories: [
    'analytics',
    'diagnostics',
    'advertising',
    'attribution',
    'identifiers',
    'marketing',
    'consent',
    'integrity',
    'other',
  ]
    .sort()
    .map((value) => ({ value, description: value })),
  presence: [
    'documented',
    'static-detected',
    'runtime-observed',
    'not-detected-in-scope',
    'unknown',
  ]
    .sort()
    .map((value) => ({ value, description: value })),
  coverage: ['targeted', 'partial', 'not-addressed', 'unknown']
    .sort()
    .map((value) => ({ value, description: value })),
  verification: [
    'documented',
    'application-tested',
    'scoped-behavior-tested',
    'unknown',
  ]
    .sort()
    .map((value) => ({ value, description: value })),
  evidenceKinds: [
    'documented-source',
    'git-history',
    'artifact-static',
    'artifact-dynamic',
    'device-observation',
    'patch-verification',
    'review-decision',
  ]
    .sort()
    .map((value) => ({ value, description: value })),
};
const implementations = {
  documentType: 'implementation-registry',
  schemaVersion: 1,
  implementations: [
    {
      id: 'firebase-performance',
      providerId: 'example-provider',
      ownership: 'provider',
      category: 'diagnostics',
      description: 'Fixture',
      aliases: [{ type: 'implementation', value: 'performance' }],
      signatureDigests: [],
    },
  ],
};
function put(root: string, path: string, value: unknown) {
  const target = join(root, path);
  mkdirSync(dirname(target), { recursive: true });
  writeFileSync(target, canonicalJson(value));
}
function setup() {
  const root = mkdtempSync(join(tmpdir(), 'insights-dataset-'));
  roots.push(root);
  put(root, 'registry/providers.json', providerFixture);
  put(root, 'registry/implementations.json', implementations);
  put(root, 'registry/taxonomy.json', taxonomy);
  return root;
}
const obsPath = 'apps/com.adobe.reader/26.9.2.50367/observations.json';
function observation(): ObservationsDocument {
  return clone(observationFixture) as ObservationsDocument;
}
function refresh(value: ObservationsDocument['observations'][number]) {
  const { scopeFingerprint: _old, ...content } = value;
  value.scopeFingerprint = fingerprint(content);
}
const digest = 'a'.repeat(64);
const revision = 'b'.repeat(40);
function coverage(): CoverageDocument {
  const manifest = [{ path: 'patches/example.kt', sha256: digest }];
  const closureFingerprint = fingerprint(manifest);
  const claim = {
    packageName: 'com.adobe.reader',
    patchId: 'Example',
    metadataSha256: digest,
    bundleVersion: '1',
    channel: 'stable' as const,
    sourceRevision: revision,
    closureFingerprint,
    optionPredicate: null,
    appliesToVersions: 'all-declared' as const,
    coverage: 'unknown' as const,
    targetedCategories: [],
    verification: 'unknown' as const,
    scopeNote: 'Fixture',
    mitigationClaimScope: 'Unknown',
    evidence: [],
  };
  return {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: 'com.adobe.reader',
    sourceBindings: [
      {
        sourceRevision: revision,
        closureManifest: manifest,
        closureFingerprint,
        author: 'Author',
      },
    ],
    sourceDecisions: [],
    releaseBindings: [
      {
        channel: 'stable',
        bundleVersion: '1',
        sourceRevision: revision,
        sourceTree: revision,
        generatedRevision: revision,
        metadataSha256: digest,
        assetName: 'example.mpp',
        assetSha256: digest,
        releaseTag: 'v1',
        provenanceRef: {
          type: 'git-commit',
          commit: revision,
          kind: 'git-history',
          asOf: '2026-01-01',
          note: 'Fixture',
        },
      },
    ],
    coverage: [
      {
        ...claim,
        id: 'cov-com-adobe-reader-001',
        historicalAliases: [],
        author: 'Author',
        scopeFingerprint: fingerprint(claim),
        predecessor: null,
        supersededBy: null,
        promotedFrom: null,
      },
    ],
    carryForwards: [],
    decisions: [],
  };
}

describe('offline dataset', () => {
  test('loads and validates every committed app history without mutation', () => {
    const root = fileURLToPath(new URL('../../insights/', import.meta.url));
    const dataset = loadDataset(root);
    const paths = [...dataset.documents.keys()];
    expect(paths).toEqual([...paths].sort());
    expect([...loadDataset(root).documents.entries()]).toEqual([
      ...dataset.documents.entries(),
    ]);

    for (const [path, document] of dataset.documents) {
      expect(readFileSync(join(root, path), 'utf8')).toBe(
        canonicalJson(document),
      );
    }
    for (const [path, packageName, versionName] of [
      [
        'apps/com.adobe.reader/26.9.2.50367/observations.json',
        'com.adobe.reader',
        '26.9.2.50367',
      ],
      [
        'apps/com.sidelineswap.android/1.52.0/observations.json',
        'com.sidelineswap.android',
        '1.52.0',
      ],
      [
        'apps/com.sidelineswap.android/2.3.2/observations.json',
        'com.sidelineswap.android',
        '2.3.2',
      ],
    ]) {
      const document = dataset.documents.get(path);
      if (!document || document.documentType !== 'observations') {
        throw new Error(`Missing observation history: ${path}`);
      }
      expect(document.packageName).toBe(packageName);
      expect(document.versionName).toBe(versionName);
      expect(document.observations.length).toBeGreaterThan(0);
      for (const observation of document.observations) {
        if (observation.implementationId !== null) {
          expect(
            dataset.registry.findImplementation(observation.implementationId)
              .id,
          ).toBe(observation.implementationId);
        }
      }
    }
  });
  test('loads typed aliases and rejects dangling registry references', () => {
    const root = setup();
    put(root, obsPath, observation());
    const dataset = loadDataset(root);
    expect(dataset.registry.findImplementation(' PERFORMANCE ').id).toBe(
      'firebase-performance',
    );
    expect(dataset.registry.findProvider(' EXAMPLE ').id).toBe(
      'example-provider',
    );
    expect(() => dataset.registry.lookup('missing')).toThrow();
    const doc = observation();
    doc.observations[0].implementationId = 'missing-id';
    refresh(doc.observations[0]);
    put(root, obsPath, doc);
    expect(() => loadDataset(root)).toThrow(/unknown implementation/);
  });
  test('rejects noncanonical, mismatched, symlink and colliding package paths', () => {
    const root = setup();
    put(root, obsPath, observation());
    writeFileSync(join(root, obsPath), JSON.stringify(observation()));
    expect(() => loadDataset(root)).toThrow(/canonical/);
    put(root, obsPath, observation());
    put(root, 'apps/com.adobe.reader/wrong/observations.json', observation());
    expect(() => loadDataset(root)).toThrow(/mismatch/);
    rmSync(join(root, 'apps/com.adobe.reader/wrong'), { recursive: true });
    symlinkSync(
      join(root, 'apps/com.adobe.reader/26.9.2.50367'),
      join(root, 'apps/com.adobe.reader/link'),
    );
    expect(() => loadDataset(root)).toThrow(/symlink/);
  });
  test('rejects package slug collisions and lossy version slug reuse', () => {
    const root = setup();
    put(root, 'apps/com.adobe.reader/coverage-candidates.json', {
      documentType: 'coverage-candidates',
      schemaVersion: 1,
      packageName: 'com.adobe.reader',
      candidates: [],
    });
    put(root, 'apps/com.adobe_reader/coverage-candidates.json', {
      documentType: 'coverage-candidates',
      schemaVersion: 1,
      packageName: 'com.adobe_reader',
      candidates: [],
    });
    expect(() => loadDataset(root)).toThrow(/package slug collision/);
    rmSync(join(root, 'apps/com.adobe_reader'), { recursive: true });
    const first: ObservationsDocument = {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.adobe.reader',
      versionName: 'a/b',
      versionCode: null,
      observations: [],
      decisions: [],
    };
    writeDatasetDocument(root, first);
    expect(() =>
      writeDatasetDocument(root, { ...first, versionName: 'a b' }),
    ).toThrow();
    expect(
      loadDataset(root).documents.get(
        'apps/com.adobe.reader/a-b/observations.json',
      ),
    ).toEqual(first);
  });
  test('separates reserved version directories from coverage files in either write order', () => {
    for (const name of ['coverage.json', 'coverage-candidates.json']) {
      for (const versionFirst of [true, false]) {
        const root = setup();
        const doc: ObservationsDocument = {
          documentType: 'observations',
          schemaVersion: 1,
          packageName: 'com.adobe.reader',
          versionName: name,
          versionCode: null,
          observations: [],
          decisions: [],
        };
        const packageDoc: InsightsDocument =
          name === 'coverage.json'
            ? coverage()
            : {
                documentType: 'coverage-candidates',
                schemaVersion: 1,
                packageName: 'com.adobe.reader',
                candidates: [],
              };
        for (const item of versionFirst ? [doc, packageDoc] : [packageDoc, doc])
          writeDatasetDocument(root, item);
        const dataset = loadDataset(root);
        expect(
          dataset.documents.get(
            `apps/com.adobe.reader/~${name}/observations.json`,
          ),
        ).toEqual(doc);
        expect(dataset.documents.get(`apps/com.adobe.reader/${name}`)).toEqual(
          packageDoc,
        );
      }
      for (const first of [name, `~${name}`]) {
        const root = setup();
        const doc: ObservationsDocument = {
          documentType: 'observations',
          schemaVersion: 1,
          packageName: 'com.adobe.reader',
          versionName: first,
          versionCode: null,
          observations: [],
          decisions: [],
        };
        writeDatasetDocument(root, doc);
        const other = first === name ? `~${name}` : name;
        expect(() =>
          writeDatasetDocument(root, { ...doc, versionName: other }),
        ).toThrow();
        expect(
          loadDataset(root).documents.get(
            `apps/com.adobe.reader/~${name}/observations.json`,
          ),
        ).toEqual(doc);
      }
    }
  });
  test('rejects a locally broken decision chain', () => {
    const root = setup();
    const doc = observation();
    const event = {
      recordId: doc.observations[0].id,
      scopeFingerprint: doc.observations[0].scopeFingerprint,
      disposition: 'accepted' as const,
      reviewer: 'Independent reviewer',
      decidedAt: '2026-11-28T00:00:00Z',
      previousDecision: 'a'.repeat(64),
    };
    doc.decisions.push({ id: fingerprint(event), ...event });
    expect(() => writeDatasetDocument(root, doc)).toThrow(/predecessor/);
  });
  test('writes append-only corrections without losing previous bytes on failure', () => {
    const root = setup();
    const original = observation();
    writeDatasetDocument(root, original);
    const next = clone(original);
    const correction = clone(next.observations[0]);
    correction.id = correction.id.replace(/001$/, '002');
    correction.supersedes = [original.observations[0].id];
    refresh(correction);
    next.observations.push(correction);
    writeDatasetDocument(root, next);
    expect(loadDataset(root).documents.get(obsPath)).toEqual(next);
    const before = readFileSync(join(root, obsPath), 'utf8');
    const modified = clone(next);
    modified.observations[0].analysisScope = 'Changed';
    refresh(modified.observations[0]);
    expect(() => writeDatasetDocument(root, modified)).toThrow(/edited/);
    expect(readFileSync(join(root, obsPath), 'utf8')).toBe(before);
    const removed = clone(next);
    removed.observations.pop();
    expect(() => writeDatasetDocument(root, removed)).toThrow(/removed/);
    expect(readFileSync(join(root, obsPath), 'utf8')).toBe(before);
  });
  test('stages outside scanned trees and cleans failed new writes', () => {
    const root = setup();
    const doc = observation();
    expect(() =>
      writeDatasetDocument(root, doc, () => {
        expect(loadDataset(root).documents.has(obsPath)).toBe(false);
        expect(existsSync(join(root, 'apps'))).toBe(false);
        expect(
          existsSync(join(root, 'apps/com.adobe.reader/26.9.2.50367')),
        ).toBe(false);
        expect(() => writeDatasetDocument(root, doc)).toThrow();
        throw new Error('controlled staging failure');
      }),
    ).toThrow(/controlled staging failure/);
    expect(existsSync(join(root, 'apps'))).toBe(false);
    expect(existsSync(join(root, '.insights-write.lock'))).toBe(false);
    expect(loadDataset(root).documents.has(obsPath)).toBe(false);
    writeDatasetDocument(root, doc, () => {
      expect(loadDataset(root).documents.has(obsPath)).toBe(false);
    });
    const updated = clone(doc);
    const extra = clone(updated.observations[0]);
    extra.id = extra.id.replace(/001$/, '002');
    extra.supersedes = [doc.observations[0].id];
    refresh(extra);
    updated.observations.push(extra);
    writeDatasetDocument(root, updated, () => {
      expect(loadDataset(root).documents.get(obsPath)).toEqual(doc);
    });
    expect(loadDataset(root).documents.get(obsPath)).toEqual(updated);
  });
  test('publishes a new package as a complete subtree', () => {
    const root = setup();
    mkdirSync(join(root, 'apps'));
    const doc = observation();
    writeDatasetDocument(root, doc, () => {
      expect(existsSync(join(root, 'apps/com.adobe.reader'))).toBe(false);
      expect(loadDataset(root).documents.has(obsPath)).toBe(false);
    });
    expect(loadDataset(root).documents.get(obsPath)).toEqual(doc);
  });
  test('does not steal stale writer locks and readers ignore abandoned staging', () => {
    const root = setup();
    const lock = join(root, '.insights-write.lock');
    mkdirSync(lock);
    writeFileSync(join(lock, 'document.json'), 'incomplete');
    expect(loadDataset(root).providers).toBeDefined();
    expect(() => writeDatasetDocument(root, observation())).toThrow();
    expect(readFileSync(join(lock, 'document.json'), 'utf8')).toBe(
      'incomplete',
    );
  });
  test('rejects dangling corrections and duplicate IDs', () => {
    const root = setup();
    const doc = observation();
    doc.observations[0].supersedes = [
      doc.observations[0].id.replace(/001$/, '002'),
    ];
    refresh(doc.observations[0]);
    expect(() => writeDatasetDocument(root, doc)).toThrow(/dangling/);
    const duplicate = observation();
    duplicate.observations.push(clone(duplicate.observations[0]));
    expect(() => writeDatasetDocument(root, duplicate)).toThrow(/duplicate/);
    const candidate = clone(candidateFixture);
    candidate.candidates[0].supersedes = ['cand-com-adobe-reader-002'];
    expect(() =>
      writeDatasetDocument(root, candidate as InsightsDocument),
    ).toThrow(/dangling/);
  });
  test('rejects conflicting complete variants sharing an artifact digest', () => {
    const root = setup();
    const doc = observation();
    const a = doc.observations[0];
    a.artifact = {
      packageName: doc.packageName,
      versionName: doc.versionName,
      versionCode: doc.versionCode,
      variant: null,
      artifactDigest: digest,
      signerDigest: null,
      splitSet: [
        { kind: 'base', name: null, sha256: digest },
        { kind: 'split', name: 'config', sha256: digest },
      ],
      unresolved: ['/signerDigest', '/variant'],
    };
    refresh(a);
    const b = clone(a);
    b.id = b.id.replace(/001$/, '002');
    b.artifact!.splitSet![1].sha256 = 'c'.repeat(64);
    refresh(b);
    doc.observations.push(b);
    expect(() => writeDatasetDocument(root, doc)).toThrow(
      /conflicting artifact/,
    );
    b.artifact!.artifactDigest = 'd'.repeat(64);
    refresh(b);
    writeDatasetDocument(root, doc);
    expect(loadDataset(root).documents.get(obsPath)).toEqual(doc);
  });
  test('rejects the same artifact digest with conflicting identity across versions', () => {
    const root = setup();
    const first = observation();
    const entry = first.observations[0];
    entry.artifact = {
      packageName: first.packageName,
      versionName: first.versionName,
      versionCode: first.versionCode,
      variant: null,
      artifactDigest: digest,
      signerDigest: null,
      splitSet: null,
      unresolved: ['/signerDigest', '/splitSet', '/variant'],
    };
    refresh(entry);
    writeDatasetDocument(root, first);
    const next = clone(first);
    next.versionName = '26.9.2.50368';
    next.observations[0].id = next.observations[0].id.replace(
      '26.9.2.50367',
      next.versionName,
    );
    next.observations[0].artifact!.versionName = next.versionName;
    refresh(next.observations[0]);
    expect(() => writeDatasetDocument(root, next)).toThrow(
      /conflicting artifact/,
    );
    expect(loadDataset(root).documents.get(obsPath)).toEqual(first);
  });
  test('permits only a set-once coverage successor and checks stale inputs', () => {
    const root = setup();
    const original = coverage();
    writeDatasetDocument(root, original);
    const entry = original.coverage[0];
    expect(checkCoverageInputs(entry, null)).toBe('unverified');
    const snapshot = {
      version: '1',
      patches: [
        {
          name: 'Example',
          compatiblePackages: [
            {
              packageName: 'com.adobe.reader',
              targets: [{ version: '1.0', versionCodes: null }],
            },
          ],
          options: [
            { key: 'enabled', type: 'kotlin.Boolean', values: { Yes: true } },
          ],
        },
      ],
    };
    const bytes = Buffer.from(JSON.stringify(snapshot));
    const selected = {
      ...entry,
      metadataSha256: createHash('sha256').update(bytes).digest('hex'),
      optionPredicate: [{ key: 'enabled', value: true }],
    };
    const inputs = {
      metadataBytes: bytes,
      sourceRevision: entry.sourceRevision,
      closureFingerprint: entry.closureFingerprint,
      targetVersion: '1.0',
    };
    expect(checkCoverageInputs(selected, inputs)).toBe(
      'metadata-matches-source-unverified',
    );
    expect(() =>
      checkCoverageInputs(selected, {
        ...inputs,
        metadataBytes: Buffer.from(`${bytes} `),
      }),
    ).toThrow(/stale/);
    expect(() =>
      checkCoverageInputs(selected, {
        ...inputs,
        sourceRevision: 'c'.repeat(40),
      }),
    ).toThrow(/stale/);
    expect(() =>
      checkCoverageInputs(selected, { ...inputs, targetVersion: '2.0' }),
    ).toThrow(/target version/);
    const checkSnapshot = (value: unknown) => {
      const metadataBytes = Buffer.from(JSON.stringify(value));
      const metadataSha256 = createHash('sha256')
        .update(metadataBytes)
        .digest('hex');
      return checkCoverageInputs(
        { ...selected, metadataSha256 },
        { ...inputs, metadataBytes },
      );
    };
    expect(() => checkSnapshot({ ...snapshot, patches: [] })).toThrow(
      /missing or ambiguous/,
    );
    expect(() =>
      checkSnapshot({
        ...snapshot,
        patches: [snapshot.patches[0], snapshot.patches[0]],
      }),
    ).toThrow(/missing or ambiguous/);
    expect(() =>
      checkSnapshot({
        ...snapshot,
        patches: [{ ...snapshot.patches[0], options: [] }],
      }),
    ).toThrow(/option/);
    expect(() =>
      checkSnapshot({
        ...snapshot,
        patches: [
          {
            ...snapshot.patches[0],
            options: [{ key: 'enabled', type: 'kotlin.String', values: {} }],
          },
        ],
      }),
    ).toThrow(/option/);
    expect(() =>
      checkSnapshot({
        ...snapshot,
        patches: [
          {
            ...snapshot.patches[0],
            options: [
              snapshot.patches[0].options[0],
              snapshot.patches[0].options[0],
            ],
          },
        ],
      }),
    ).toThrow(/option/);
    expect(() =>
      checkSnapshot({
        ...snapshot,
        patches: [
          {
            ...snapshot.patches[0],
            options: [
              { key: 'enabled', type: 'kotlin.Boolean', values: { No: false } },
            ],
          },
        ],
      }),
    ).toThrow(/option/);
    const next = clone(original);
    next.coverage[0].supersededBy = 'cov-com-adobe-reader-002';
    next.coverage.push({
      ...clone(entry),
      id: 'cov-com-adobe-reader-002',
      predecessor: entry.id,
    });
    writeDatasetDocument(root, next);
    const before = readFileSync(
      join(root, 'apps/com.adobe.reader/coverage.json'),
      'utf8',
    );
    const bad = clone(next);
    bad.coverage[0].supersededBy = null;
    expect(() => writeDatasetDocument(root, bad)).toThrow();
    expect(
      readFileSync(join(root, 'apps/com.adobe.reader/coverage.json'), 'utf8'),
    ).toBe(before);
  });
  test('checks explicit target scopes and typed string options against metadata', () => {
    const entry = coverage().coverage[0];
    const snapshot = {
      version: '1',
      patches: [
        {
          name: 'Example',
          compatiblePackages: [
            {
              packageName: 'com.adobe.reader',
              targets: [
                { version: '1.0', versionCodes: null },
                { version: '1.1', versionCodes: null },
              ],
            },
          ],
          options: [{ key: 'mode', type: 'kotlin.String', values: null }],
        },
      ],
    };
    const metadataBytes = Buffer.from(JSON.stringify(snapshot));
    const metadataSha256 = createHash('sha256')
      .update(metadataBytes)
      .digest('hex');
    const record = {
      ...entry,
      metadataSha256,
      appliesToVersions: ['1.0', '1.1'],
      optionPredicate: [{ key: 'mode', value: 'strict' }],
    };
    const inputs = {
      metadataBytes,
      sourceRevision: entry.sourceRevision,
      closureFingerprint: entry.closureFingerprint,
      targetVersion: '1.0',
    };
    expect(checkCoverageInputs(record, inputs)).toBe(
      'metadata-matches-source-unverified',
    );
    expect(() =>
      checkCoverageInputs(
        { ...record, appliesToVersions: ['1.0', '2.0'] },
        inputs,
      ),
    ).toThrow(/target version/);
    expect(() =>
      checkCoverageInputs({ ...record, appliesToVersions: ['1.1'] }, inputs),
    ).toThrow(/target version/);
    expect(() =>
      checkCoverageInputs(
        { ...record, optionPredicate: [{ key: 'mode', value: true }] },
        inputs,
      ),
    ).toThrow(/option/);
    const constrainedBytes = Buffer.from(
      JSON.stringify({
        ...snapshot,
        patches: [
          {
            ...snapshot.patches[0],
            options: [
              {
                key: 'mode',
                type: 'kotlin.String',
                values: { Strict: 'strict', Relaxed: 'relaxed' },
              },
            ],
          },
        ],
      }),
    );
    const constrained = {
      ...record,
      metadataSha256: createHash('sha256')
        .update(constrainedBytes)
        .digest('hex'),
    };
    expect(
      checkCoverageInputs(constrained, {
        ...inputs,
        metadataBytes: constrainedBytes,
      }),
    ).toBe('metadata-matches-source-unverified');
    expect(() =>
      checkCoverageInputs(
        { ...constrained, optionPredicate: [{ key: 'mode', value: 'other' }] },
        { ...inputs, metadataBytes: constrainedBytes },
      ),
    ).toThrow(/option/);
    expect(() =>
      checkCoverageInputs(record, {
        ...inputs,
        sourceRevision: `${revision}\n`,
      }),
    ).toThrow(/invalid caller/);
  });
  test('checks generated option maps and explicit wildcard applicability', () => {
    const entry = coverage().coverage[0];
    const snapshot = {
      version: '1',
      patches: [
        {
          name: 'Example',
          compatiblePackages: [
            {
              packageName: 'com.adobe.reader',
              targets: [{ version: '1.0', versionCodes: { ARM64_V8A: 123 } }],
            },
          ],
          options: [
            {
              key: 'mode',
              type: 'kotlin.String',
              values: { Strict: 'strict', Relaxed: 'relaxed' },
            },
            {
              key: 'enabled',
              type: 'kotlin.Boolean',
              values: { On: true, Off: false },
            },
          ],
        },
      ],
    };
    const wildcard = {
      ...snapshot,
      patches: [
        {
          ...snapshot.patches[0],
          compatiblePackages: [
            {
              packageName: 'com.adobe.reader',
              targets: [{ version: null, versionCodes: { ARM64_V8A: 123 } }],
            },
          ],
        },
      ],
    };
    const check = (
      metadata: unknown,
      changes: Partial<typeof entry> = {},
      inputChanges: { targetAbi?: string; targetVersionCode?: number } = {},
    ) => {
      const metadataBytes = Buffer.from(JSON.stringify(metadata));
      return checkCoverageInputs(
        {
          ...entry,
          metadataSha256: createHash('sha256')
            .update(metadataBytes)
            .digest('hex'),
          appliesToVersions: ['1.0'],
          optionPredicate: [
            { key: 'mode', value: 'strict' },
            { key: 'enabled', value: true },
          ],
          ...changes,
        },
        {
          metadataBytes,
          sourceRevision: entry.sourceRevision,
          closureFingerprint: entry.closureFingerprint,
          targetVersion: '1.0',
          ...inputChanges,
        },
      );
    };
    expect(() => check(wildcard)).toThrow(/target version/);
    expect(check(snapshot)).toBe('metadata-matches-source-unverified');
    expect(
      check(snapshot, {}, { targetAbi: 'ARM64_V8A', targetVersionCode: 123 }),
    ).toBe('metadata-matches-source-unverified');
    expect(() => check(snapshot, {}, { targetAbi: 'ARM64_V8A' })).toThrow(
      /target identity/,
    );
    expect(() => check(snapshot, {}, { targetVersionCode: 123 })).toThrow(
      /target identity/,
    );
    expect(() =>
      check(snapshot, {}, { targetAbi: 'ARM64_V8A', targetVersionCode: -1 }),
    ).toThrow(/target identity/);
    expect(() =>
      check(snapshot, {}, { targetAbi: '', targetVersionCode: 123 }),
    ).toThrow(/target identity/);
    expect(() =>
      check(snapshot, {}, { targetAbi: 'ARM64_V8A', targetVersionCode: 124 }),
    ).toThrow(/version code/);
    expect(() =>
      check(snapshot, {}, { targetAbi: 'X86', targetVersionCode: 123 }),
    ).toThrow(/version code/);
    expect(() =>
      check(wildcard, { appliesToVersions: 'all-declared' }),
    ).toThrow(/target version/);
    expect(() => check(snapshot, { appliesToVersions: ['1.1'] })).toThrow(
      /target version/,
    );
    expect(() =>
      check(snapshot, { optionPredicate: [{ key: 'mode', value: 'Strict' }] }),
    ).toThrow(/option/);
    for (const values of [
      ['strict'],
      { Strict: 'strict', Invalid: null },
      { Strict: 1 },
      1,
    ]) {
      expect(() =>
        check(
          {
            ...snapshot,
            patches: [
              {
                ...snapshot.patches[0],
                options: [{ key: 'mode', type: 'kotlin.String', values }],
              },
            ],
          },
          { optionPredicate: [{ key: 'mode', value: 'strict' }] },
        ),
      ).toThrow(/option/);
    }
    expect(() =>
      check(
        {
          ...snapshot,
          patches: [
            {
              ...snapshot.patches[0],
              options: [
                { key: 'mode', type: 'kotlin.Int', values: { One: 1 } },
              ],
            },
          ],
        },
        { optionPredicate: [{ key: 'mode', value: 'strict' }] },
      ),
    ).toThrow(/option/);
    for (const versionCodes of [
      [],
      {},
      { ARM64_V8A: -1 },
      { ARM64_V8A: 1.5 },
      { '': 1 },
    ]) {
      expect(() =>
        check({
          ...snapshot,
          patches: [
            {
              ...snapshot.patches[0],
              compatiblePackages: [
                {
                  packageName: 'com.adobe.reader',
                  targets: [{ version: null, versionCodes }],
                },
              ],
            },
          ],
        }),
      ).toThrow(/targets/);
    }
    expect(
      check({
        ...snapshot,
        patches: [
          {
            ...snapshot.patches[0],
            compatiblePackages: [
              {
                packageName: 'com.adobe.reader',
                targets: [
                  { version: null, versionCodes: null },
                  { version: '1.0', versionCodes: null },
                ],
              },
            ],
          },
        ],
      }),
    ).toBe('metadata-matches-source-unverified');
    const exact = {
      ...snapshot,
      patches: [
        {
          ...snapshot.patches[0],
          compatiblePackages: [
            {
              packageName: 'com.adobe.reader',
              targets: [
                { version: '1.0', versionCodes: { ARM64_V8A: 123, X86: 456 } },
              ],
            },
          ],
        },
      ],
    };
    expect(check(exact, {}, { targetAbi: 'X86', targetVersionCode: 456 })).toBe(
      'metadata-matches-source-unverified',
    );
    expect(() =>
      check(exact, {}, { targetAbi: 'X86', targetVersionCode: 123 }),
    ).toThrow(/version code/);
  });
});

describe('public evidence', () => {
  test('encodes immutable paths and exposes only allowlisted fields', () => {
    const ref = {
      type: 'docs-path',
      path: 'docs/example/a #b.md',
      commit: revision,
      lines: { start: 2, end: 5 },
      kind: 'documented-source',
      asOf: '2026-01-01',
      note: 'private detail',
      secret: 'hidden',
    } as GitBlobEvidence;
    // # is outside the contract path grammar, even though URL encoding is possible.
    expect(() => evidenceLink('https://github.com/example/repo', ref)).toThrow(
      /path/,
    );
    ref.path = 'docs/example/a b.md';
    const link = evidenceLink('https://github.com/example/repo', ref);
    expect(link.url).toBe(
      `https://github.com/example/repo/blob/${revision}/docs/example/a%20b.md#L2-L5`,
    );
    expect(JSON.stringify(link)).not.toContain('private detail');
    expect(JSON.stringify(link)).not.toContain('hidden');
    expect(escapeEvidenceText('<script>[x](url)')).toContain('&lt;script&gt;');
    expect(() =>
      evidenceLink('https://github.com/example/repo', {
        ...ref,
        commit: 'HEAD',
      }),
    ).toThrow(/immutable/);
    expect(() =>
      evidenceLink('https://github.com/example/repo', {
        ...ref,
        path: 'docs/../secret',
      }),
    ).toThrow(/path/);
    for (const ending of ['\n', '\r', '\u2028', '\u2029']) {
      expect(() =>
        evidenceLink('https://github.com/example/repo', {
          ...ref,
          commit: revision + ending,
        }),
      ).toThrow(/immutable/);
      expect(() =>
        evidenceLink('https://github.com/example/repo', {
          ...ref,
          path: ref.path + ending,
        }),
      ).toThrow(/path/);
      expect(() =>
        evidenceLink(`https://github.com/example/repo${ending}`, ref),
      ).toThrow(/repository/);
    }
    expect(() =>
      evidenceLink('https://github.com/example/repo', {
        ...ref,
        lines: { start: 4, end: 2 },
      }),
    ).toThrow(/lines/);
    expect(() =>
      evidenceLink('https://github.com/example/repo', {
        ...ref,
        asOf: '2026-02-29',
      }),
    ).toThrow(/classification/);
    expect(() =>
      evidenceLink('https://github.com/example/repo', {
        ...ref,
        asOf: '2026-99-99',
      }),
    ).toThrow(/classification/);
    expect(
      evidenceLink('https://github.com/example/repo', {
        ...ref,
        asOf: '2024-02-29',
      }).asOf,
    ).toBe('2024-02-29');
    expect(() => evidenceLink('https://evil.example/repo', ref)).toThrow(
      /repository/,
    );
  });
});
