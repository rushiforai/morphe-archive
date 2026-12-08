import { afterEach, describe, expect, test } from 'bun:test';
import { createHash } from 'node:crypto';
import {
  mkdirSync,
  mkdtempSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { spawnSync } from 'node:child_process';
import { canonicalJson, fingerprint } from './canonical';
import { checkCoverageInputs, loadDataset } from './dataset';
import { generatePublicExport } from './export';
import {
  calculateSourceClosure,
  compareSourceClosures,
  coverageResearchInputFingerprint,
  coverageFingerprint,
  observationFingerprint,
  observationResearchInputFingerprint,
  sourceManifestFingerprint,
  validateCarryForwardSource,
} from './fingerprints';
import { parseMetadata, validateResearch } from './inventory';
import type {
  CarryForward,
  Coverage,
  ObservationsDocument,
  ReviewDecision,
} from './types';
import providers from '../../insights/schema/fixtures/valid/providers.json';
import documented from '../../insights/schema/fixtures/valid/documented-adobe-reader.json';

const roots: string[] = [];
afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});
const clone = <T>(value: T): T => structuredClone(value);
const entries = (values: string[]) =>
  values.sort().map((value) => ({ value, description: value }));
const taxonomy = {
  documentType: 'taxonomy',
  schemaVersion: 1,
  categories: entries([
    'analytics',
    'diagnostics',
    'advertising',
    'attribution',
    'identifiers',
    'marketing',
    'consent',
    'integrity',
    'other',
  ]),
  presence: entries([
    'documented',
    'static-detected',
    'runtime-observed',
    'not-detected-in-scope',
    'unknown',
  ]),
  coverage: entries(['targeted', 'partial', 'not-addressed', 'unknown']),
  verification: entries([
    'documented',
    'application-tested',
    'scoped-behavior-tested',
    'unknown',
  ]),
  evidenceKinds: entries([
    'documented-source',
    'git-history',
    'artifact-static',
    'artifact-dynamic',
    'device-observation',
    'patch-verification',
    'review-decision',
  ]),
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
  const root = mkdtempSync(join(tmpdir(), 'insights-m02-'));
  roots.push(root);
  put(root, 'registry/providers.json', providers);
  put(root, 'registry/implementations.json', implementations);
  put(root, 'registry/taxonomy.json', taxonomy);
  return root;
}
const obsPath = 'apps/com.adobe.reader/26.9.2.50367/observations.json';
const observation = () => clone(documented) as ObservationsDocument;
const bytes = (value: unknown) =>
  new TextEncoder().encode(JSON.stringify(value));
type Target = {
  version: string | null;
  versionCodes: Record<string, number> | null;
  isExperimental: boolean;
  minSdk: number;
  description: null;
};
type App = {
  packageName: string;
  name: string;
  description: null;
  apkFileType: string;
  appIconColor: null;
  signatures: null;
  targets: Target[];
};
type DiagnosticReport = {
  diagnostics: Array<{
    code: string;
    packageName: string | null;
    version: string | null;
  }>;
};
const target = (
  version: string | null,
  versionCodes: Record<string, number> | null = null,
) => ({
  version,
  versionCodes,
  isExperimental: false,
  minSdk: 23,
  description: null,
});
const app = (packageName: string, targets: Target[]): App => ({
  packageName,
  name: packageName,
  description: null,
  apkFileType: 'APK',
  appIconColor: null,
  signatures: null,
  targets,
});
const patch = (
  name: string | null,
  compatiblePackages: App[] | null,
  category: string | null = 'Privacy',
) => ({
  name,
  description: null,
  default: true,
  category,
  dependencies: [],
  compatiblePackages,
  options: [],
});
function metadata() {
  return {
    version: '1.0.0',
    apps: [],
    patches: [
      patch('Shared', [
        app('com.adobe.reader', [
          target('26.9.2.50367', { arm64: 1932150367 }),
          target('27.0', null),
        ]),
        app('com.example.other', [target('2', { arm64: 20, x86: 21 })]),
      ]),
      patch('Universal', null),
      patch(
        'Helper',
        [app('com.adobe.reader', [target('26.9.2.50367')])],
        'Internal',
      ),
    ],
  };
}
const sha = (s: string) => createHash('sha256').update(s).digest('hex');
const digest = 'a'.repeat(64);
const revision = 'b'.repeat(40);
function coverage(): Coverage {
  return {
    id: 'cov-com-adobe-reader-001',
    packageName: 'com.adobe.reader',
    patchId: 'Shared',
    metadataSha256: digest,
    bundleVersion: '1.0.0',
    channel: 'stable',
    sourceRevision: revision,
    closureFingerprint: digest,
    optionPredicate: null,
    appliesToVersions: ['26.9.2.50367'],
    coverage: 'unknown',
    targetedCategories: [],
    verification: 'unknown',
    scopeNote: 'Fixture scope',
    mitigationClaimScope: 'Unknown',
    evidence: [],
    historicalAliases: [],
    author: 'Fixture author',
    scopeFingerprint: digest,
    predecessor: null,
    supersededBy: null,
    promotedFrom: null,
  };
}
function report(root: string, data = metadata(), baseRoot?: string) {
  return validateResearch({
    datasetRoot: root,
    metadataBytes: bytes(data),
    freshness: 'fresh-compiled',
    baseRoot,
  });
}
function hasTargetDiagnostic(
  result: DiagnosticReport,
  code: string,
  packageName: string,
  version: string,
) {
  return result.diagnostics.some(
    (d) =>
      d.code === code && d.packageName === packageName && d.version === version,
  );
}

function decision(
  recordId: string,
  scopeFingerprint: string,
  disposition: 'accepted' | 'rejected',
  previousDecision: string | null = null,
): ReviewDecision {
  const content = {
    recordId,
    scopeFingerprint,
    disposition,
    reviewer: 'Independent fixture reviewer',
    decidedAt: '2026-11-27T00:00:00Z',
    previousDecision,
  };
  return { id: fingerprint(content), ...content };
}

function coverageDocument(record: Coverage) {
  const manifest = [{ path: 'patches/example.kt', sha256: digest }];
  record.closureFingerprint = sourceManifestFingerprint(manifest);
  record.scopeFingerprint = coverageFingerprint(record);
  return {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: record.packageName,
    sourceBindings: [
      {
        sourceRevision: record.sourceRevision,
        closureManifest: manifest,
        closureFingerprint: record.closureFingerprint,
        author: record.author,
      },
    ],
    sourceDecisions: [],
    releaseBindings: [
      {
        channel: record.channel,
        bundleVersion: record.bundleVersion,
        sourceRevision: record.sourceRevision,
        sourceTree: revision,
        generatedRevision: revision,
        metadataSha256: record.metadataSha256,
        assetName: 'synthetic.mpp',
        assetSha256: digest,
        releaseTag: 'v1.0.0',
        provenanceRef: {
          type: 'git-commit',
          commit: revision,
          kind: 'git-history',
          asOf: '2026-01-01',
          note: 'Synthetic fixture only',
        },
      },
    ],
    coverage: [record],
    carryForwards: [],
    decisions: [],
  };
}

describe('compiled metadata inventory', () => {
  test('rejects malformed JSON and malformed target constraints', () => {
    expect(() => parseMetadata(new TextEncoder().encode('{'))).toThrow();
    expect(() =>
      parseMetadata(bytes({ version: '1', patches: 'not-an-array' })),
    ).toThrow();
    const bad = metadata();
    bad.patches[0].compatiblePackages![0].targets[0].versionCodes = {
      arm64: -1,
    };
    expect(() => parseMetadata(bytes(bad))).toThrow();
  });

  test('preserves multi-target packages, ABI codes, wildcards, universal and internal distinctions', () => {
    const data = metadata();
    data.patches[0].compatiblePackages![1].targets.push(target(null));
    const result = parseMetadata(bytes(data));
    expect(result.version).toBe('1.0.0');
    expect(result.targets).toContainEqual({
      packageName: 'com.adobe.reader',
      version: '26.9.2.50367',
      versionCodes: { arm64: 1932150367 },
      patchNames: ['Shared'],
    });
    expect(result.targets).toContainEqual({
      packageName: 'com.adobe.reader',
      version: '27.0',
      versionCodes: null,
      patchNames: ['Shared'],
    });
    expect(result.targets).toContainEqual({
      packageName: 'com.example.other',
      version: '2',
      versionCodes: { arm64: 20, x86: 21 },
      patchNames: ['Shared'],
    });
    expect(result.targets).toContainEqual({
      packageName: 'com.example.other',
      version: null,
      versionCodes: null,
      patchNames: ['Shared'],
    });
    expect(result.universalPatchNames).toContain('Universal');
    expect(result.internalPatchNames).toContain('Helper');
  });

  test('labels committed and compiled input without treating either as review approval', () => {
    const root = setup();
    const input = bytes(metadata());
    const committed = validateResearch({
      datasetRoot: root,
      metadataBytes: input,
      freshness: 'committed-snapshot',
    });
    const fresh = validateResearch({
      datasetRoot: root,
      metadataBytes: input,
      freshness: 'fresh-compiled',
    });
    expect(committed.freshness).toBe('committed-snapshot');
    expect(fresh.freshness).toBe('fresh-compiled');
    expect(committed.inventory).toEqual(fresh.inventory);
    expect(
      hasTargetDiagnostic(fresh, 'INS004', 'com.adobe.reader', '27.0'),
    ).toBe(true);
    expect(
      hasTargetDiagnostic(committed, 'INS004', 'com.adobe.reader', '27.0'),
    ).toBe(true);
  });

  test('does not accept an old version as evidence for a newly declared target', () => {
    const root = setup();
    put(root, obsPath, observation());
    expect(
      hasTargetDiagnostic(report(root), 'INS004', 'com.adobe.reader', '27.0'),
    ).toBe(true);
  });

  test('a copied observation remains pending and cannot authorize a target', () => {
    const root = setup();
    const copied = observation();
    copied.versionName = '27.0';
    copied.observations[0].id = 'obs-com-adobe-reader-27.0-001';
    copied.observations[0].scopeFingerprint = observationFingerprint(
      copied.observations[0],
    );
    put(root, 'apps/com.adobe.reader/27.0/observations.json', copied);
    expect(
      hasTargetDiagnostic(report(root), 'INS006', 'com.adobe.reader', '27.0'),
    ).toBe(true);
  });

  test('an edited fingerprint cannot silently authorize a changed claim', () => {
    const root = setup();
    const doc = observation();
    doc.observations[0].analysisScope =
      'Changed after the recorded fingerprint';
    put(root, obsPath, doc);
    expect(
      report(root).diagnostics.some(
        (d) => d.code === 'INS002' && d.severity === 'error',
      ),
    ).toBe(true);
  });

  test('detects a documented code outside the ABI-specific constraints', () => {
    const root = setup();
    put(root, obsPath, observation());
    const data = metadata();
    data.patches[0].compatiblePackages![0].targets[0].versionCodes = {
      arm64: 100,
      x86: 101,
    };
    expect(
      hasTargetDiagnostic(
        report(root, data),
        'INS005',
        'com.adobe.reader',
        '26.9.2.50367',
      ),
    ).toBe(true);
  });

  test('reports deleted and renamed historical records when comparing a base tree', () => {
    const base = setup();
    const head = setup();
    put(base, obsPath, observation());
    const deleted = report(head, metadata(), base);
    expect(
      deleted.diagnostics.some(
        (d) => d.code === 'INS003' && d.severity === 'error',
      ),
    ).toBe(true);
    const renamed = observation();
    renamed.observations[0].id = renamed.observations[0].id.replace(
      /001$/,
      '002',
    );
    renamed.observations[0].scopeFingerprint = observationFingerprint(
      renamed.observations[0],
    );
    put(head, obsPath, renamed);
    expect(
      report(head, metadata(), base).diagnostics.some(
        (d) => d.code === 'INS003' && d.severity === 'error',
      ),
    ).toBe(true);
  });
});

describe('consumer-visible validation regressions', () => {
  test('uses the linked terminal decision, not ID ordering, for equal timestamps', () => {
    for (const [firstDisposition, lastDisposition] of [
      ['accepted', 'rejected'],
      ['rejected', 'accepted'],
    ] as const) {
      const root = setup();
      const doc = observation();
      const entry = doc.observations[0];
      const first = decision(
        entry.id,
        entry.scopeFingerprint,
        firstDisposition,
      );
      let last = decision(
        entry.id,
        entry.scopeFingerprint,
        lastDisposition,
        first.id,
      );
      // Canonical timestamp/ID order must place the actual successor first.
      for (let i = 0; last.id > first.id && i < 100; i++) {
        const { id: _id, ...content } = last;
        const next = {
          ...content,
          reviewer: `Independent fixture reviewer ${i}`,
        };
        last = { id: fingerprint(next), ...next };
      }
      expect(last.id < first.id).toBe(true);
      doc.decisions = [first, last].sort((a, b) => a.id.localeCompare(b.id));
      put(root, obsPath, doc);
      const result = report(root);
      expect(result.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
      expect(
        hasTargetDiagnostic(result, 'INS006', doc.packageName, doc.versionName),
      ).toBe(lastDisposition === 'rejected');
    }
  });

  test('does not report a transitive correction as a duplicate accepted claim', () => {
    const root = setup();
    const doc = observation();
    const first = doc.observations[0];
    const middle = clone(first);
    middle.id = middle.id.replace(/001$/, '002');
    middle.supersedes = [first.id];
    middle.scopeFingerprint = observationFingerprint(middle);
    const last = clone(first);
    last.id = last.id.replace(/001$/, '003');
    last.supersedes = [middle.id];
    last.scopeFingerprint = observationFingerprint(last);
    doc.observations.push(middle, last);
    doc.decisions = [
      decision(first.id, first.scopeFingerprint, 'accepted'),
      decision(last.id, last.scopeFingerprint, 'accepted'),
    ].sort((a, b) => a.id.localeCompare(b.id));
    put(root, obsPath, doc);
    const result = report(root);
    expect(result.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
    expect(
      hasTargetDiagnostic(result, 'INS007', doc.packageName, doc.versionName),
    ).toBe(false);
  });

  test('flags evidence copied to a different target even with a recomputed fingerprint', () => {
    const root = setup();
    const original = observation();
    const copied = observation();
    copied.versionName = '27.0';
    copied.versionCode = null;
    copied.observations[0].id = 'obs-com-adobe-reader-27.0-001';
    copied.observations[0].scopeFingerprint = observationFingerprint(
      copied.observations[0],
    );
    copied.decisions = [
      decision(
        copied.observations[0].id,
        copied.observations[0].scopeFingerprint,
        'accepted',
      ),
    ];
    put(root, obsPath, original);
    put(root, 'apps/com.adobe.reader/27.0/observations.json', copied);
    const result = report(root);
    expect(result.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
    expect(
      result.diagnostics.some(
        (d) => d.code === 'INS012' && d.packageName === copied.packageName,
      ),
    ).toBe(true);
  });

  test('reports overlapping ABI constraints rather than merging different target maps', () => {
    const root = setup();
    put(root, obsPath, observation());
    const data = metadata();
    data.patches.push(
      patch('Other patch', [
        app('com.adobe.reader', [
          target('26.9.2.50367', { arm64: 1932150367, x86: 22 }),
        ]),
      ]),
    );
    const result = report(root, data);
    expect(
      result.inventory.targets.filter(
        (entry) =>
          entry.packageName === 'com.adobe.reader' &&
          entry.version === '26.9.2.50367',
      ),
    ).toHaveLength(2);
    expect(
      hasTargetDiagnostic(result, 'INS005', 'com.adobe.reader', '26.9.2.50367'),
    ).toBe(true);
  });

  test('same-code synthetic artifact variants remain ambiguous rather than being identified by code', () => {
    const root = setup();
    const doc = observation();
    const first = doc.observations[0];
    const artifact = (hash: string) => ({
      packageName: doc.packageName,
      versionName: doc.versionName,
      versionCode: doc.versionCode,
      variant: 'fixture',
      splitSet: [{ kind: 'base' as const, name: null, sha256: hash }],
      artifactDigest: hash,
      signerDigest: null,
      unresolved: ['/signerDigest'],
    });
    first.artifact = artifact('a'.repeat(64));
    first.scopeFingerprint = observationFingerprint(first);
    const second = clone(first);
    second.id = second.id.replace(/001$/, '002');
    second.artifact = artifact('c'.repeat(64));
    second.scopeFingerprint = observationFingerprint(second);
    doc.observations.push(second);
    put(root, obsPath, doc);
    const result = report(root);
    expect(result.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
    expect(
      hasTargetDiagnostic(result, 'INS005', doc.packageName, doc.versionName),
    ).toBe(true);
  });

  test('does not use wildcard metadata to establish an explicit coverage version', () => {
    const root = setup();
    const data = metadata();
    data.patches[0].compatiblePackages![0].targets = [target(null)];
    const record = coverage();
    record.metadataSha256 = sha(JSON.stringify(data));
    put(root, 'apps/com.adobe.reader/coverage.json', coverageDocument(record));
    const result = report(root, data);
    expect(result.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
    expect(
      result.diagnostics.some(
        (d) => d.code === 'INS010' && d.packageName === record.packageName,
      ),
    ).toBe(true);
    expect(() =>
      checkCoverageInputs(record, {
        metadataBytes: bytes(data),
        sourceRevision: record.sourceRevision,
        closureFingerprint: record.closureFingerprint,
        targetVersion: '26.9.2.50367',
      }),
    ).toThrow();
  });

  test('accepts an explicitly declared version alongside a wildcard without extending it', () => {
    const root = setup();
    const data = metadata();
    data.patches[0].compatiblePackages![0].targets = [
      target(null),
      target('26.9.2.50367', { arm64: 1932150367 }),
    ];
    const record = coverage();
    record.metadataSha256 = sha(JSON.stringify(data));
    put(root, 'apps/com.adobe.reader/coverage.json', coverageDocument(record));
    const result = report(root, data);
    expect(result.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
    expect(
      result.diagnostics.some(
        (d) => d.code === 'INS010' && d.packageName === record.packageName,
      ),
    ).toBe(false);
    expect(
      checkCoverageInputs(record, {
        metadataBytes: bytes(data),
        sourceRevision: record.sourceRevision,
        closureFingerprint: record.closureFingerprint,
        targetVersion: '26.9.2.50367',
      }),
    ).toBe('metadata-matches-source-unverified');
    expect(() =>
      checkCoverageInputs(record, {
        metadataBytes: bytes(data),
        sourceRevision: record.sourceRevision,
        closureFingerprint: record.closureFingerprint,
        targetVersion: '27.0',
      }),
    ).toThrow();
  });

  test('rejects dangling historical symlinks when comparing trees', () => {
    const base = setup();
    const head = setup();
    symlinkSync('missing', join(head, 'historical'));
    const result = report(head, metadata(), base);
    expect(
      result.diagnostics.some(
        (d) => d.code === 'INS003' && d.severity === 'error',
      ),
    ).toBe(true);
  });

  test('rejects stale coverage metadata even when labelled fresh compiled', () => {
    const root = setup();
    const data = metadata();
    const record = coverage();
    record.metadataSha256 = sha(JSON.stringify(data));
    put(root, 'apps/com.adobe.reader/coverage.json', coverageDocument(record));
    const changed = clone(data);
    changed.version = '1.0.1';
    const result = report(root, changed);
    expect(result.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
    expect(
      result.diagnostics.some(
        (d) => d.code === 'INS009' && d.packageName === record.packageName,
      ),
    ).toBe(true);
    expect(() =>
      checkCoverageInputs(record, {
        metadataBytes: bytes(changed),
        sourceRevision: record.sourceRevision,
        closureFingerprint: record.closureFingerprint,
        targetVersion: '26.9.2.50367',
      }),
    ).toThrow();
  });
});

describe('separate immutable fingerprints', () => {
  test('matches the documented observation hash and binds variant and correction identity', () => {
    const original = observation().observations[0];
    expect(observationFingerprint(original)).toBe(original.scopeFingerprint);
    const correction = clone(original);
    correction.id = correction.id.replace(/001$/, '002');
    correction.supersedes = [original.id];
    expect(observationFingerprint(correction)).not.toBe(
      observationFingerprint(original),
    );
    const variant = clone(original);
    variant.artifact = {
      packageName: 'com.adobe.reader',
      versionName: '26.9.2.50367',
      versionCode: 1932150367,
      variant: 'arm64',
      splitSet: [{ kind: 'base', name: null, sha256: digest }],
      artifactDigest: digest,
      signerDigest: null,
      unresolved: ['/signerDigest'],
    };
    expect(observationFingerprint(variant)).not.toBe(
      observationFingerprint(original),
    );
    const changedSplit = clone(variant);
    changedSplit.artifact!.splitSet![0].sha256 = 'c'.repeat(64);
    expect(observationFingerprint(changedSplit)).not.toBe(
      observationFingerprint(variant),
    );
  });

  test('coverage binds claim and reviewed source but not review bookkeeping', () => {
    const claim = coverage();
    const original = coverageFingerprint(claim);
    const bookkeeping = {
      ...claim,
      id: 'cov-com-adobe-reader-002',
      supersededBy: 'cov-com-adobe-reader-003',
      scopeFingerprint: 'c'.repeat(64),
    };
    expect(coverageFingerprint(bookkeeping)).toBe(original);
    expect(
      coverageFingerprint({ ...claim, scopeNote: 'Changed scope' }),
    ).not.toBe(original);
    expect(
      coverageFingerprint({ ...claim, closureFingerprint: 'c'.repeat(64) }),
    ).not.toBe(original);
    expect(
      coverageFingerprint({
        ...claim,
        optionPredicate: [{ key: 'enabled', value: true }],
      }),
    ).not.toBe(original);
    expect(observationFingerprint(observation().observations[0])).toBe(
      observation().observations[0].scopeFingerprint,
    );
  });

  test('source digest is sorted and changes for shared edits, deletion and rename', () => {
    const manifest = [
      { path: 'patches/shared.kt', sha256: sha('shared') },
      { path: 'patches/app.kt', sha256: sha('app') },
    ];
    const sorted = [manifest[1], manifest[0]];
    const original = sourceManifestFingerprint(manifest);
    expect(original).toBe(fingerprint(sorted));
    expect(sourceManifestFingerprint(sorted)).toBe(original);
    expect(
      sourceManifestFingerprint([
        { ...manifest[0], sha256: sha('changed') },
        manifest[1],
      ]),
    ).not.toBe(original);
    expect(sourceManifestFingerprint([manifest[1]])).not.toBe(original);
    expect(
      sourceManifestFingerprint([
        { ...manifest[0], path: 'patches/renamed.kt' },
        manifest[1],
      ]),
    ).not.toBe(original);
  });
});

describe('research-input freshness fingerprints', () => {
  test('separates patch inputs from artifact inputs and binds shared policy', () => {
    const entry = (path: string, content: string) => ({
      path,
      sha256: sha(content),
    });
    const registry = ['providers', 'implementations', 'taxonomy'].map((name) =>
      entry(`insights/registry/${name}.json`, name),
    );
    const methodologyAndSchema = [
      entry('insights/methodology.md', 'method'),
      entry('insights/schema/contract.schema.json', 'schema'),
    ];
    const historicalEvidence = [
      entry('insights/historical/fixture.json', 'evidence'),
    ];
    const observations = {
      registry,
      methodologyAndSchema,
      historicalEvidence,
      originalArtifacts: [entry('artifacts/fixture.apk', 'original')],
    };
    const coverageInputs = {
      registry,
      methodologyAndSchema,
      historicalEvidence,
      sourceDependencies: [entry('patches/src/fixture.kt', 'patch')],
      metadata: [entry('patches-list.json', 'metadata')],
    };
    const originalObservation =
      observationResearchInputFingerprint(observations);
    const originalCoverage = coverageResearchInputFingerprint(coverageInputs);
    expect(originalObservation.completeness).toBe('unverified');
    expect(originalCoverage.completeness).toBe('unverified');
    const changedPatch = {
      ...coverageInputs,
      sourceDependencies: [entry('patches/src/fixture.kt', 'changed patch')],
    };
    expect(coverageResearchInputFingerprint(changedPatch).fingerprint).not.toBe(
      originalCoverage.fingerprint,
    );
    expect(observationResearchInputFingerprint(observations)).toEqual(
      originalObservation,
    );
    const changedRegistry = registry.map((item, index) =>
      index === 0 ? { ...item, sha256: sha('changed registry') } : item,
    );
    expect(
      observationResearchInputFingerprint({
        ...observations,
        registry: changedRegistry,
      }).fingerprint,
    ).not.toBe(originalObservation.fingerprint);
    expect(
      coverageResearchInputFingerprint({
        ...coverageInputs,
        registry: changedRegistry,
      }).fingerprint,
    ).not.toBe(originalCoverage.fingerprint);
    const changedPolicy = methodologyAndSchema.map((item, index) =>
      index === 0 ? { ...item, sha256: sha('changed methodology') } : item,
    );
    expect(
      observationResearchInputFingerprint({
        ...observations,
        methodologyAndSchema: changedPolicy,
      }).fingerprint,
    ).not.toBe(originalObservation.fingerprint);
    expect(
      coverageResearchInputFingerprint({
        ...coverageInputs,
        methodologyAndSchema: changedPolicy,
      }).fingerprint,
    ).not.toBe(originalCoverage.fingerprint);
    expect(
      observationResearchInputFingerprint({
        ...observations,
        registry: [...registry].reverse(),
        methodologyAndSchema: [...methodologyAndSchema].reverse(),
      }),
    ).toEqual(originalObservation);
    expect(
      coverageResearchInputFingerprint({
        ...coverageInputs,
        registry: [...registry].reverse(),
        methodologyAndSchema: [...methodologyAndSchema].reverse(),
      }),
    ).toEqual(originalCoverage);
    expect(() =>
      observationResearchInputFingerprint({
        ...observations,
        originalArtifacts: [entry('artifacts/../secret.apk', 'x')],
      }),
    ).toThrow();
    expect(() =>
      coverageResearchInputFingerprint({
        ...coverageInputs,
        sourceDependencies: [entry('patches/src/../secret.kt', 'x')],
      }),
    ).toThrow();
    expect(() =>
      coverageResearchInputFingerprint({
        ...coverageInputs,
        sourceDependencies: [entry('patches/src/generated/review.kt', 'x')],
      }),
    ).toThrow();
  });
});

describe('Git-backed source closure comparisons', () => {
  test('compares exact committed blobs and fails closed on unbound carry-forward inputs', () => {
    const root = setup();
    const git = (...args: string[]) => {
      const result = spawnSync('git', args, {
        cwd: root,
        encoding: 'utf8',
        env: {
          ...process.env,
          GIT_CONFIG_NOSYSTEM: '1',
          GIT_CONFIG_GLOBAL: '/dev/null',
          GIT_AUTHOR_NAME: 'Fixture',
          GIT_AUTHOR_EMAIL: 'fixture@example.invalid',
          GIT_COMMITTER_NAME: 'Fixture',
          GIT_COMMITTER_EMAIL: 'fixture@example.invalid',
        },
      });
      if (result.status !== 0) throw new Error(result.stderr);
      return result.stdout.trim();
    };
    const file = (path: string, content: string) => {
      mkdirSync(dirname(join(root, path)), { recursive: true });
      writeFileSync(join(root, path), content);
    };
    git('init', '-q', '--object-format=sha1');
    file('patches/app.kt', 'patch v1');
    file('shared/common.kt', 'shared v1');
    file('unrelated/site.txt', 'site v1');
    git('add', 'patches/app.kt', 'shared/common.kt', 'unrelated/site.txt');
    git('commit', '-qm', 'base');
    const baseRevision = git('rev-parse', 'HEAD');
    file('unrelated/site.txt', 'site only change');
    git('add', 'unrelated/site.txt');
    git('commit', '-qm', 'unrelated change');
    const unrelatedRevision = git('rev-parse', 'HEAD');
    const selection = {
      repositoryRoot: root,
      requiredPaths: ['patches/app.kt'],
      sharedDirectories: ['shared'],
    };
    const unrelated = compareSourceClosures({
      ...selection,
      baseRevision,
      targetRevision: unrelatedRevision,
    });
    expect(unrelated.changes).toEqual([]);
    expect(unrelated.base.fingerprint).toBe(unrelated.target.fingerprint);
    file('shared/common.kt', 'shared v2');
    file('shared/new.kt', 'new shared');
    file('unrelated/site.txt', 'site v2');
    git('add', 'shared/common.kt', 'shared/new.kt', 'unrelated/site.txt');
    git('commit', '-qm', 'target');
    const targetRevision = git('rev-parse', 'HEAD');
    const comparison = compareSourceClosures({
      ...selection,
      baseRevision,
      targetRevision,
    });
    expect(comparison.base.completeness).toBe('unverified');
    expect(comparison.changes).toEqual([
      {
        path: 'shared/common.kt',
        before: sha('shared v1'),
        after: sha('shared v2'),
      },
      { path: 'shared/new.kt', before: null, after: sha('new shared') },
    ]);
    file('shared/common.kt', 'uncommitted');
    expect(
      calculateSourceClosure({ ...selection, revision: targetRevision }),
    ).toEqual(comparison.target);
    expect(() =>
      calculateSourceClosure({ ...selection, revision: 'HEAD' }),
    ).toThrow();
    expect(() =>
      calculateSourceClosure({
        ...selection,
        revision: targetRevision,
        requiredPaths: ['patches/missing.kt'],
      }),
    ).toThrow();

    // Synthetic references exercise local binding checks only; they are not trusted review evidence.
    const record = coverage();
    record.sourceRevision = baseRevision;
    record.closureFingerprint = comparison.base.fingerprint;
    record.scopeFingerprint = coverageFingerprint(record);
    const content: Omit<CarryForward, 'id'> = {
      recordId: record.id,
      targetMetadataSha256: digest,
      targetSourceRevision: targetRevision,
      targetClosureFingerprint: comparison.target.fingerprint,
      evidence: [baseRevision, targetRevision].map((commit) => ({
        type: 'git-commit',
        commit,
        kind: 'git-history',
        asOf: '2026-01-01',
        note: 'Synthetic comparison fixture',
      })),
      rationale: 'Fixture no-impact assertion; not independently verified.',
      author: 'Fixture author',
    };
    const carry: CarryForward = { id: fingerprint(content), ...content };
    const accepted = decision(`carry:${carry.id}`, carry.id, 'accepted');
    expect(
      validateCarryForwardSource({
        carry,
        record,
        decisions: [accepted],
        comparison,
      }).status,
    ).toBe('blocked');
    expect(() =>
      validateCarryForwardSource({ carry, record, decisions: [], comparison }),
    ).toThrow();
    expect(() =>
      validateCarryForwardSource({
        carry,
        record,
        decisions: [accepted],
        comparison: {
          ...comparison,
          target: { ...comparison.target, revision: baseRevision },
        },
      }),
    ).toThrow();
    const rejected = decision(
      `carry:${carry.id}`,
      carry.id,
      'rejected',
      accepted.id,
    );
    expect(() =>
      validateCarryForwardSource({
        carry,
        record,
        decisions: [accepted, rejected],
        comparison,
      }),
    ).toThrow();
    const noEvidenceContent = {
      ...content,
      evidence: content.evidence.slice(0, 1),
    };
    const noEvidence = {
      id: fingerprint(noEvidenceContent),
      ...noEvidenceContent,
    };
    expect(() =>
      validateCarryForwardSource({
        carry: noEvidence,
        record,
        decisions: [],
        comparison,
      }),
    ).toThrow();
    git('rm', 'patches/app.kt');
    git('commit', '-qm', 'remove required patch');
    const removedRevision = git('rev-parse', 'HEAD');
    expect(() =>
      compareSourceClosures({
        ...selection,
        baseRevision,
        targetRevision: removedRevision,
      }),
    ).toThrow();
  });
});

describe('public export boundary', () => {
  test('is reproducible for each channel and never exposes pending fixture evidence', () => {
    const root = setup();
    put(root, obsPath, observation());
    const dataset = loadDataset(root);
    const data = metadata();
    data.patches[0].compatiblePackages![1].targets.push(target(null));
    const inventory = parseMetadata(bytes(data));
    for (const channel of ['stable', 'dev'] as const) {
      const first = generatePublicExport(dataset, inventory, channel);
      const second = generatePublicExport(dataset, inventory, channel);
      expect(first).toEqual(second);
      const output = JSON.parse(first.json);
      expect(output.schemaVersion).toBe(1);
      expect(output.channel).toBe(channel);
      expect(output.publicationEligible).toBe(false);
      expect(output.denominators).toEqual({
        targetEntries: 4,
        packages: 2,
        wildcardVersionEntries: 1,
        universalPatchEntries: 1,
        internalPatchEntries: 1,
      });
      expect(output.targets).toContainEqual({
        packageName: 'com.example.other',
        version: '2',
        versionCodes: { arm64: 20, x86: 21 },
        patchCount: 1,
      });
      expect(first.csv).toContain(channel);
      expect(first.csv).toContain('denominatorsJson');
      expect(first.csv).toContain('versionIsWildcard');
      expect(first.sha256).toBe(sha(first.json));
      expect(first.json).not.toContain(
        'Historical documentation identifies package',
      );
      expect(first.csv).not.toContain(
        'Historical documentation identifies package',
      );
    }
  });
});
