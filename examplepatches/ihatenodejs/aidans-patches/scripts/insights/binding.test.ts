import { afterEach, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import {
  mkdirSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { deriveTargetBindings } from './binding';
import type { TargetBinding, TargetBindingReport } from './binding';
import { canonicalJson, fingerprint } from './canonical';
import { loadDataset } from './dataset';
import type { Dataset } from './dataset';
import {
  coverageFingerprint,
  observationFingerprint,
  sourceManifestFingerprint,
} from './fingerprints';
import { parseMetadata } from './inventory';
import type {
  ArtifactIdentity,
  CarryForward,
  Coverage,
  CoverageDocument,
  ManifestEntry,
  Observation,
  ObservationsDocument,
  ReviewDecision,
  Split,
} from './types';

const cli = fileURLToPath(new URL('./binding.ts', import.meta.url));
const roots: string[] = [];
afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});

const DIGEST = 'a'.repeat(64);
const GOLDEN_REGISTRY_DIGEST =
  '698b9c6cc66c95a5a8a483118e6dd43834721f30cf124373f5acaa3a38aeb7af';
const SHARED_COMMIT = 'c'.repeat(40);
const sha256 = (value: string | Uint8Array) =>
  createHash('sha256').update(value).digest('hex');
const compare = (a: string, b: string) =>
  Buffer.compare(Buffer.from(a), Buffer.from(b));
const entries = (values: string[]) =>
  values.sort().map((value) => ({ value, description: value }));

function put(root: string, path: string, value: unknown) {
  const target = join(root, path);
  mkdirSync(dirname(target), { recursive: true });
  writeFileSync(target, canonicalJson(value));
}

function writeRegistry(dataset: string) {
  put(dataset, 'registry/providers.json', {
    documentType: 'provider-registry',
    schemaVersion: 1,
    providers: [
      {
        id: 'example-provider',
        name: 'Example Provider',
        officialLinks: ['https://example.com/'],
        aliases: [{ type: 'provider', value: 'example' }],
        corporateRelationships: [],
      },
    ],
  });
  put(dataset, 'registry/implementations.json', {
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
  });
  put(dataset, 'registry/taxonomy.json', {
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
  });
}

type MetadataTarget = {
  version: string | null;
  versionCodes: Record<string, number> | null;
};
const patch = (
  name: string,
  packageName: string,
  targets: MetadataTarget[],
) => ({
  name,
  category: 'Privacy',
  options: [],
  compatiblePackages: [{ packageName, targets }],
});

function metadataFixture() {
  return {
    version: '1.0.0',
    patches: [
      patch('Variant patch', 'com.example.variant', [
        { version: '1.2', versionCodes: { arm64: 12 } },
      ]),
      patch('Documented patch', 'com.example.documented', [
        { version: '2.0', versionCodes: { arm64: 20 } },
      ]),
      patch('Shared patch', 'com.example.shared', [
        { version: '3.0', versionCodes: { arm64: 30 } },
        { version: '3.1', versionCodes: { arm64: 31 } },
      ]),
      patch('Unbound patch', 'com.example.unbound', [
        { version: '4.0', versionCodes: null },
      ]),
      patch('Bound patch', 'com.example.coverage', [
        { version: '5.0', versionCodes: { arm64: 50 } },
      ]),
      patch('Missing patch', 'com.example.coverage', [
        { version: '5.0', versionCodes: { arm64: 50 } },
      ]),
      patch('Source patch', 'com.example.coverage', [
        { version: '5.0', versionCodes: { arm64: 50 } },
      ]),
      patch('Stale bundle patch', 'com.example.coverage', [
        { version: '5.0', versionCodes: { arm64: 50 } },
      ]),
      patch('Unaccepted patch', 'com.example.coverage', [
        { version: '5.0', versionCodes: { arm64: 50 } },
      ]),
      patch('Unresolved patch', 'com.example.unresolved', [
        { version: '6.0', versionCodes: { arm64: 60 } },
      ]),
      patch('Pending patch', 'com.example.pending', [
        { version: '7.0', versionCodes: null },
      ]),
    ],
  };
}

const sourceEvidence = (commit: string) => ({
  type: 'docs-path' as const,
  path: 'docs/fixture.md',
  commit,
  lines: null,
  kind: 'documented-source' as const,
  asOf: '2026-01-01',
  note: 'Fixture documentation only; no artifact verification is asserted.',
});

function observation(
  id: string,
  commit: string,
  artifact: ArtifactIdentity | null,
): Observation {
  const entry: Observation = {
    id,
    artifact,
    implementationId: null,
    category: 'diagnostics',
    party: 'third-party',
    presence: 'documented',
    analysisScope: 'Fixture scope',
    confidenceRationale: 'Fixture rationale',
    toolRevision: null,
    catalogRevision: null,
    observedAt: null,
    recordedAt: '2026-01-01T00:00:00Z',
    author: 'Fixture author',
    evidence: [sourceEvidence(commit)],
    supersedes: [],
    scopeFingerprint: '',
  };
  entry.scopeFingerprint = observationFingerprint(entry);
  return entry;
}

function artifact(
  packageName: string,
  versionName: string,
  fields: Partial<ArtifactIdentity> & { versionCode: number },
): ArtifactIdentity {
  return {
    packageName,
    versionName,
    versionCode: fields.versionCode,
    variant: fields.variant ?? null,
    splitSet: fields.splitSet ?? null,
    artifactDigest:
      fields.artifactDigest ??
      sha256(canonicalJson({ packageName, versionName, ...fields })),
    signerDigest: fields.signerDigest ?? DIGEST,
    unresolved: fields.unresolved ?? [],
  };
}

const completeSplitSet: Split[] = [
  { kind: 'base', name: null, sha256: DIGEST },
];

function decision(
  recordId: string,
  scopeFingerprint: string,
  disposition: 'accepted' | 'rejected',
  decidedAt: string,
): ReviewDecision {
  const content = {
    recordId,
    scopeFingerprint,
    disposition,
    reviewer:
      disposition === 'accepted'
        ? 'Independent fixture reviewer'
        : 'Fixture reviewer',
    decidedAt,
    previousDecision: null,
  };
  return { id: fingerprint(content), ...content };
}

function carryForward(
  recordId: string,
  targetMetadataSha256: string,
  targetSourceRevision: string,
  targetClosureFingerprint: string,
): CarryForward {
  const content = {
    recordId,
    targetMetadataSha256,
    targetSourceRevision,
    targetClosureFingerprint,
    evidence: [sourceEvidence('e'.repeat(40))],
    rationale: 'Fixture carry-forward',
    author: 'Carry author',
  };
  return { id: fingerprint(content), ...content };
}

function releaseBinding(
  revision: string,
  bundleVersion: string,
  metadataSha256: string,
) {
  return {
    channel: 'stable' as const,
    bundleVersion,
    sourceRevision: revision,
    sourceTree: revision,
    generatedRevision: revision,
    metadataSha256,
    assetName: 'fixture.mpp',
    assetSha256: DIGEST,
    releaseTag: 'v1.0.0',
    provenanceRef: {
      type: 'git-commit' as const,
      commit: revision,
      kind: 'git-history' as const,
      asOf: '2026-01-01',
      note: 'Fixture release only',
    },
  };
}

function observationDocument(
  packageName: string,
  versionName: string,
  versionCode: number | null,
  observations: Observation[],
  decisions: ReviewDecision[] = [],
): ObservationsDocument {
  return {
    documentType: 'observations',
    schemaVersion: 1,
    packageName,
    versionName,
    versionCode,
    observations,
    decisions,
  };
}

function coverageRecord(
  packageName: string,
  patchId: string,
  id: string,
  metadataSha256: string,
  sourceRevision: string,
  closureFingerprint: string,
  options: {
    bundleVersion?: string;
    appliesToVersions?: 'all-declared' | string[];
  } = {},
): Coverage {
  const record: Coverage = {
    id,
    packageName,
    patchId,
    metadataSha256,
    bundleVersion: options.bundleVersion ?? '1.0.0',
    channel: 'stable',
    sourceRevision,
    closureFingerprint,
    optionPredicate: null,
    appliesToVersions: options.appliesToVersions ?? ['5.0'],
    coverage: 'targeted',
    targetedCategories: [],
    verification: 'documented',
    scopeNote: 'Fixture scope',
    mitigationClaimScope: 'Fixture mitigation claim scope',
    evidence: [sourceEvidence('e'.repeat(40))],
    historicalAliases: [],
    author: 'Coverage author',
    scopeFingerprint: '',
    predecessor: null,
    supersededBy: null,
    promotedFrom: null,
  };
  record.scopeFingerprint = coverageFingerprint(record);
  return record;
}

function coverageFixture(metadataSha256: string): CoverageDocument {
  const manifestA: ManifestEntry[] = [{ path: 'patches/a.kt', sha256: DIGEST }];
  const manifestB: ManifestEntry[] = [{ path: 'patches/b.kt', sha256: DIGEST }];
  const closureA = sourceManifestFingerprint(manifestA);
  const closureB = sourceManifestFingerprint(manifestB);
  const revisionA = 'c'.repeat(40);
  const revisionB = 'd'.repeat(40);
  const bound = coverageRecord(
    'com.example.coverage',
    'Bound patch',
    'cov-com-example-coverage-001',
    metadataSha256,
    revisionA,
    closureA,
  );
  const unaccepted = coverageRecord(
    'com.example.coverage',
    'Unaccepted patch',
    'cov-com-example-coverage-002',
    metadataSha256,
    revisionA,
    closureA,
  );
  const unboundSource = coverageRecord(
    'com.example.coverage',
    'Source patch',
    'cov-com-example-coverage-003',
    metadataSha256,
    revisionB,
    closureB,
  );
  const staleBundle = coverageRecord(
    'com.example.coverage',
    'Stale bundle patch',
    'cov-com-example-coverage-004',
    metadataSha256,
    revisionA,
    closureA,
    { bundleVersion: '9.9.9' },
  );
  return {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: 'com.example.coverage',
    sourceBindings: [
      {
        sourceRevision: revisionA,
        closureManifest: manifestA,
        closureFingerprint: closureA,
        author: 'Coverage author',
      },
      {
        sourceRevision: revisionB,
        closureManifest: manifestB,
        closureFingerprint: closureB,
        author: 'Coverage author',
      },
    ],
    sourceDecisions: [
      decision(
        `source:${revisionA}:${closureA}`,
        closureA,
        'accepted',
        '2026-04-01T00:00:00Z',
      ),
      decision(
        `source:${revisionB}:${closureB}`,
        closureB,
        'rejected',
        '2026-04-02T00:00:00Z',
      ),
    ],
    releaseBindings: [
      {
        channel: 'stable',
        bundleVersion: '1.0.0',
        sourceRevision: revisionA,
        sourceTree: revisionA,
        generatedRevision: revisionA,
        metadataSha256,
        assetName: 'fixture.mpp',
        assetSha256: DIGEST,
        releaseTag: 'v1.0.0',
        provenanceRef: {
          type: 'git-commit',
          commit: revisionA,
          kind: 'git-history',
          asOf: '2026-01-01',
          note: 'Fixture release only',
        },
      },
      {
        channel: 'stable',
        bundleVersion: '1.0.0',
        sourceRevision: revisionB,
        sourceTree: revisionB,
        generatedRevision: revisionB,
        metadataSha256,
        assetName: 'fixture.mpp',
        assetSha256: DIGEST,
        releaseTag: 'v1.0.0',
        provenanceRef: {
          type: 'git-commit',
          commit: revisionB,
          kind: 'git-history',
          asOf: '2026-01-01',
          note: 'Fixture release only',
        },
      },
      releaseBinding(revisionA, '9.9.9', metadataSha256),
    ],
    coverage: [bound, unaccepted, unboundSource, staleBundle],
    carryForwards: [],
    decisions: [
      decision(
        bound.id,
        bound.scopeFingerprint,
        'accepted',
        '2026-03-01T00:00:00Z',
      ),
      decision(
        unaccepted.id,
        unaccepted.scopeFingerprint,
        'rejected',
        '2026-03-02T00:00:00Z',
      ),
      decision(
        unboundSource.id,
        unboundSource.scopeFingerprint,
        'accepted',
        '2026-03-03T00:00:00Z',
      ),
      decision(
        staleBundle.id,
        staleBundle.scopeFingerprint,
        'accepted',
        '2026-03-04T00:00:00Z',
      ),
    ],
  };
}

function fixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(metadataPath, canonicalJson(metadataFixture()));
  const metadataSha256 = sha256(readFileSync(metadataPath));

  put(
    dataset,
    'apps/com.example.variant/1.2/observations.json',
    observationDocument(
      'com.example.variant',
      '1.2',
      12,
      [
        observation(
          'obs-com-example-variant-1.2-001',
          '2'.repeat(40),
          artifact('com.example.variant', '1.2', {
            versionCode: 12,
            variant: 'arm64',
            splitSet: completeSplitSet,
          }),
        ),
      ],
      [
        decision(
          'obs-com-example-variant-1.2-001',
          observationFingerprint(
            observation(
              'obs-com-example-variant-1.2-001',
              '2'.repeat(40),
              artifact('com.example.variant', '1.2', {
                versionCode: 12,
                variant: 'arm64',
                splitSet: completeSplitSet,
              }),
            ),
          ),
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
      ],
    ),
  );
  put(
    dataset,
    'apps/com.example.documented/2.0/observations.json',
    observationDocument(
      'com.example.documented',
      '2.0',
      20,
      [observation('obs-com-example-documented-2.0-001', '3'.repeat(40), null)],
      [
        decision(
          'obs-com-example-documented-2.0-001',
          observationFingerprint(
            observation(
              'obs-com-example-documented-2.0-001',
              '3'.repeat(40),
              null,
            ),
          ),
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
      ],
    ),
  );
  for (const version of ['3.0', '3.1'] as const) {
    const id = `obs-com-example-shared-${version}-001`;
    const entry = observation(id, SHARED_COMMIT, null);
    put(
      dataset,
      `apps/com.example.shared/${version}/observations.json`,
      observationDocument(
        'com.example.shared',
        version,
        version === '3.0' ? 30 : 31,
        [entry],
        [
          decision(
            id,
            entry.scopeFingerprint,
            'accepted',
            '2026-02-01T00:00:00Z',
          ),
        ],
      ),
    );
  }
  put(
    dataset,
    'apps/com.example.pending/7.0/observations.json',
    observationDocument('com.example.pending', '7.0', null, [
      observation('obs-com-example-pending-7.0-001', '4'.repeat(40), null),
    ]),
  );
  const unresolvedObservations = [
    observation(
      'obs-com-example-unresolved-6.0-001',
      '5'.repeat(40),
      artifact('com.example.unresolved', '6.0', {
        versionCode: 60,
        variant: null,
        splitSet: completeSplitSet,
        unresolved: ['/variant'],
      }),
    ),
    observation(
      'obs-com-example-unresolved-6.0-002',
      '6'.repeat(40),
      artifact('com.example.unresolved', '6.0', {
        versionCode: 61,
        variant: 'arm64',
        splitSet: completeSplitSet,
      }),
    ),
    observation(
      'obs-com-example-unresolved-6.0-003',
      '7'.repeat(40),
      artifact('com.example.unresolved', '6.0', {
        versionCode: 60,
        variant: 'arm64',
        splitSet: [
          { kind: 'base', name: null, sha256: DIGEST },
          { kind: 'split', name: 'config.arm64', sha256: null },
        ],
        unresolved: ['/splitSet/1/sha256'],
      }),
    ),
  ];
  put(
    dataset,
    'apps/com.example.unresolved/6.0/observations.json',
    observationDocument(
      'com.example.unresolved',
      '6.0',
      null,
      unresolvedObservations,
      unresolvedObservations.map((entry, index) =>
        decision(
          entry.id,
          entry.scopeFingerprint,
          'accepted',
          `2026-02-0${index + 1}T00:00:00Z`,
        ),
      ),
    ),
  );
  put(
    dataset,
    'apps/com.example.coverage/coverage.json',
    coverageFixture(metadataSha256),
  );
  return { root, dataset, metadataPath, metadataSha256 };
}

function variantOnlyFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-only-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({
      version: 'fixture-only',
      patches: [
        patch('Only patch', 'com.example.only', [
          { version: '9.0', versionCodes: { arm64: 90 } },
        ]),
      ],
    }),
  );
  const id = 'obs-com-example-only-9.0-001';
  const entry = observation(
    id,
    '8'.repeat(40),
    artifact('com.example.only', '9.0', {
      versionCode: 90,
      variant: 'arm64',
      splitSet: completeSplitSet,
    }),
  );
  put(
    dataset,
    'apps/com.example.only/9.0/observations.json',
    observationDocument(
      'com.example.only',
      '9.0',
      90,
      [entry],
      [
        decision(
          id,
          entry.scopeFingerprint,
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
      ],
    ),
  );
  return { root, dataset, metadataPath };
}

function sharedEvidenceVariantFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-evidence-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({
      version: 'fixture-evidence',
      patches: [
        patch('Evidence patch', 'com.example.evidence', [
          { version: '1.0', versionCodes: { arm64: 1 } },
          { version: '1.1', versionCodes: { arm64: 2 } },
        ]),
      ],
    }),
  );
  for (const version of ['1.0', '1.1'] as const) {
    const versionCode = version === '1.0' ? 1 : 2;
    const id = `obs-com-example-evidence-${version}-001`;
    const entry = observation(
      id,
      SHARED_COMMIT,
      artifact('com.example.evidence', version, {
        versionCode,
        variant: 'arm64',
        splitSet: completeSplitSet,
      }),
    );
    put(
      dataset,
      `apps/com.example.evidence/${version}/observations.json`,
      observationDocument(
        'com.example.evidence',
        version,
        versionCode,
        [entry],
        [
          decision(
            id,
            entry.scopeFingerprint,
            'accepted',
            '2026-02-01T00:00:00Z',
          ),
        ],
      ),
    );
  }
  return {
    root,
    dataset,
    metadataPath,
    metadataSha256: sha256(readFileSync(metadataPath)),
  };
}

function supersessionFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-supersede-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({
      version: 'fixture-supersede',
      patches: [
        patch('Supersede patch', 'com.example.supersede', [
          { version: '1.0', versionCodes: { arm64: 1 } },
        ]),
      ],
    }),
  );
  const metadataSha256 = sha256(readFileSync(metadataPath));
  const firstId = 'obs-com-example-supersede-1.0-001';
  const secondId = 'obs-com-example-supersede-1.0-002';
  const first = observation(
    firstId,
    '2'.repeat(40),
    artifact('com.example.supersede', '1.0', {
      versionCode: 1,
      variant: 'arm64',
      splitSet: completeSplitSet,
    }),
  );
  const correction = observation(secondId, '3'.repeat(40), null);
  correction.supersedes = [firstId];
  correction.recordedAt = '2026-01-02T00:00:00Z';
  correction.scopeFingerprint = observationFingerprint(correction);
  put(
    dataset,
    'apps/com.example.supersede/1.0/observations.json',
    observationDocument(
      'com.example.supersede',
      '1.0',
      1,
      [first, correction],
      [
        decision(
          firstId,
          first.scopeFingerprint,
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
        decision(
          secondId,
          correction.scopeFingerprint,
          'accepted',
          '2026-02-02T00:00:00Z',
        ),
      ],
    ),
  );
  return { root, dataset, metadataPath, metadataSha256 };
}

function ambiguousArtifactFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-ambiguous-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({
      version: 'fixture-ambiguous',
      patches: [
        patch('Ambiguous patch', 'com.example.ambiguous', [
          { version: '1.0', versionCodes: { arm64: 1, x86: 1 } },
        ]),
      ],
    }),
  );
  const metadataSha256 = sha256(readFileSync(metadataPath));
  const id = 'obs-com-example-ambiguous-1.0-001';
  const entry = observation(
    id,
    '4'.repeat(40),
    artifact('com.example.ambiguous', '1.0', {
      versionCode: 1,
      variant: 'arm64',
      splitSet: completeSplitSet,
    }),
  );
  put(
    dataset,
    'apps/com.example.ambiguous/1.0/observations.json',
    observationDocument(
      'com.example.ambiguous',
      '1.0',
      1,
      [entry],
      [
        decision(
          id,
          entry.scopeFingerprint,
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
      ],
    ),
  );
  return { root, dataset, metadataPath, metadataSha256 };
}

function wildcardFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-wildcard-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({
      version: 'fixture-wildcard',
      patches: [
        patch('Wildcard patch', 'com.example.wild', [
          { version: null, versionCodes: null },
        ]),
      ],
    }),
  );
  return {
    root,
    dataset,
    metadataPath,
    metadataSha256: sha256(readFileSync(metadataPath)),
  };
}

function slugCollisionFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-slug-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({
      version: '1.0.0',
      patches: [
        patch('Slug collision patch', 'com.example.slug', [
          { version: 'a b', versionCodes: { arm64: 1 } },
        ]),
      ],
    }),
  );
  const metadataSha256 = sha256(readFileSync(metadataPath));
  const id = 'obs-com-example-slug-a-b-001';
  const entry = observation(
    id,
    '9'.repeat(40),
    artifact('com.example.slug', 'a/b', {
      versionCode: 1,
      variant: 'arm64',
      splitSet: completeSplitSet,
    }),
  );
  put(
    dataset,
    'apps/com.example.slug/a-b/observations.json',
    observationDocument(
      'com.example.slug',
      'a/b',
      1,
      [entry],
      [
        decision(
          id,
          entry.scopeFingerprint,
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
      ],
    ),
  );
  return { root, dataset, metadataPath, metadataSha256 };
}

function zeroTargetsFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-zero-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({ version: 'fixture-zero', patches: [] }),
  );
  return {
    root,
    dataset,
    metadataPath,
    metadataSha256: sha256(readFileSync(metadataPath)),
  };
}

function coverageGateFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-gate-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({
      version: '1.0.0',
      patches: [
        patch('Gate patch', 'com.example.gate', [
          { version: '1.0', versionCodes: { arm64: 1 } },
        ]),
      ],
    }),
  );
  const metadataSha256 = sha256(readFileSync(metadataPath));
  const id = 'obs-com-example-gate-1.0-001';
  const entry = observation(
    id,
    '5'.repeat(40),
    artifact('com.example.gate', '1.0', {
      versionCode: 1,
      variant: 'arm64',
      splitSet: completeSplitSet,
    }),
  );
  put(
    dataset,
    'apps/com.example.gate/1.0/observations.json',
    observationDocument(
      'com.example.gate',
      '1.0',
      1,
      [entry],
      [
        decision(
          id,
          entry.scopeFingerprint,
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
      ],
    ),
  );
  const manifest: ManifestEntry[] = [
    { path: 'patches/gate.kt', sha256: DIGEST },
  ];
  const closure = sourceManifestFingerprint(manifest);
  const revision = 'b'.repeat(40);
  const record = coverageRecord(
    'com.example.gate',
    'Gate patch',
    'cov-com-example-gate-001',
    metadataSha256,
    revision,
    closure,
    { appliesToVersions: ['1.0'] },
  );
  put(dataset, 'apps/com.example.gate/coverage.json', {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: 'com.example.gate',
    sourceBindings: [
      {
        sourceRevision: revision,
        closureManifest: manifest,
        closureFingerprint: closure,
        author: 'Coverage author',
      },
    ],
    sourceDecisions: [
      decision(
        `source:${revision}:${closure}`,
        closure,
        'accepted',
        '2026-04-01T00:00:00Z',
      ),
    ],
    releaseBindings: [releaseBinding(revision, '1.0.0', metadataSha256)],
    coverage: [record],
    carryForwards: [],
    decisions: [
      decision(
        record.id,
        record.scopeFingerprint,
        'rejected',
        '2026-03-01T00:00:00Z',
      ),
    ],
  });
  return { root, dataset, metadataPath, metadataSha256 };
}

function coverageSupersessionFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-cov-supersede-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({
      version: '1.0.0',
      patches: [
        patch('Supersede coverage patch', 'com.example.supersedecov', [
          { version: '1.0', versionCodes: { arm64: 1 } },
        ]),
      ],
    }),
  );
  const metadataSha256 = sha256(readFileSync(metadataPath));
  const id = 'obs-com-example-supersedecov-1.0-001';
  const entry = observation(
    id,
    '6'.repeat(40),
    artifact('com.example.supersedecov', '1.0', {
      versionCode: 1,
      variant: 'arm64',
      splitSet: completeSplitSet,
    }),
  );
  put(
    dataset,
    'apps/com.example.supersedecov/1.0/observations.json',
    observationDocument(
      'com.example.supersedecov',
      '1.0',
      1,
      [entry],
      [
        decision(
          id,
          entry.scopeFingerprint,
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
      ],
    ),
  );
  const manifestA: ManifestEntry[] = [{ path: 'patches/a.kt', sha256: DIGEST }];
  const manifestB: ManifestEntry[] = [{ path: 'patches/b.kt', sha256: DIGEST }];
  const closureA = sourceManifestFingerprint(manifestA);
  const closureB = sourceManifestFingerprint(manifestB);
  const revisionA = 'b'.repeat(40);
  const revisionB = 'c'.repeat(40);
  const first = coverageRecord(
    'com.example.supersedecov',
    'Supersede coverage patch',
    'cov-com-example-supersedecov-001',
    metadataSha256,
    revisionA,
    closureA,
    { appliesToVersions: ['1.0'] },
  );
  const second = coverageRecord(
    'com.example.supersedecov',
    'Supersede coverage patch',
    'cov-com-example-supersedecov-002',
    metadataSha256,
    revisionB,
    closureB,
    { appliesToVersions: ['1.0'] },
  );
  first.supersededBy = second.id;
  second.predecessor = first.id;
  put(dataset, 'apps/com.example.supersedecov/coverage.json', {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: 'com.example.supersedecov',
    sourceBindings: [
      {
        sourceRevision: revisionA,
        closureManifest: manifestA,
        closureFingerprint: closureA,
        author: 'Coverage author',
      },
      {
        sourceRevision: revisionB,
        closureManifest: manifestB,
        closureFingerprint: closureB,
        author: 'Coverage author',
      },
    ],
    sourceDecisions: [
      decision(
        `source:${revisionA}:${closureA}`,
        closureA,
        'accepted',
        '2026-04-01T00:00:00Z',
      ),
      decision(
        `source:${revisionB}:${closureB}`,
        closureB,
        'rejected',
        '2026-04-02T00:00:00Z',
      ),
    ],
    releaseBindings: [
      releaseBinding(revisionA, '1.0.0', metadataSha256),
      releaseBinding(revisionB, '1.0.0', metadataSha256),
    ],
    coverage: [first, second],
    carryForwards: [],
    decisions: [
      decision(
        first.id,
        first.scopeFingerprint,
        'accepted',
        '2026-03-01T00:00:00Z',
      ),
      decision(
        second.id,
        second.scopeFingerprint,
        'accepted',
        '2026-03-02T00:00:00Z',
      ),
    ],
  });
  return { root, dataset, metadataPath, metadataSha256, secondId: second.id };
}

function carryForwardFixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-binding-carry-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  writeRegistry(dataset);
  const metadataPath = join(root, 'metadata.json');
  writeFileSync(
    metadataPath,
    canonicalJson({
      version: '1.0.0',
      patches: [
        patch('Carry patch', 'com.example.carry', [
          { version: '1.0', versionCodes: { arm64: 1 } },
        ]),
      ],
    }),
  );
  const metadataSha256 = sha256(readFileSync(metadataPath));
  const id = 'obs-com-example-carry-1.0-001';
  const entry = observation(
    id,
    '7'.repeat(40),
    artifact('com.example.carry', '1.0', {
      versionCode: 1,
      variant: 'arm64',
      splitSet: completeSplitSet,
    }),
  );
  put(
    dataset,
    'apps/com.example.carry/1.0/observations.json',
    observationDocument(
      'com.example.carry',
      '1.0',
      1,
      [entry],
      [
        decision(
          id,
          entry.scopeFingerprint,
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
      ],
    ),
  );
  const oldMetadataSha256 = 'a'.repeat(64);
  const manifestOld: ManifestEntry[] = [
    { path: 'patches/old.kt', sha256: DIGEST },
  ];
  const manifestNew: ManifestEntry[] = [
    { path: 'patches/new.kt', sha256: DIGEST },
  ];
  const closureOld = sourceManifestFingerprint(manifestOld);
  const closureNew = sourceManifestFingerprint(manifestNew);
  const revisionOld = 'b'.repeat(40);
  const revisionNew = 'c'.repeat(40);
  const record = coverageRecord(
    'com.example.carry',
    'Carry patch',
    'cov-com-example-carry-001',
    oldMetadataSha256,
    revisionOld,
    closureOld,
    { bundleVersion: '0.9.0', appliesToVersions: ['1.0'] },
  );
  const carry = carryForward(
    record.id,
    metadataSha256,
    revisionNew,
    closureNew,
  );
  put(dataset, 'apps/com.example.carry/coverage.json', {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: 'com.example.carry',
    sourceBindings: [
      {
        sourceRevision: revisionOld,
        closureManifest: manifestOld,
        closureFingerprint: closureOld,
        author: 'Coverage author',
      },
      {
        sourceRevision: revisionNew,
        closureManifest: manifestNew,
        closureFingerprint: closureNew,
        author: 'Coverage author',
      },
    ],
    sourceDecisions: [
      decision(
        `source:${revisionOld}:${closureOld}`,
        closureOld,
        'rejected',
        '2026-04-01T00:00:00Z',
      ),
      decision(
        `source:${revisionNew}:${closureNew}`,
        closureNew,
        'accepted',
        '2026-04-02T00:00:00Z',
      ),
    ],
    releaseBindings: [
      releaseBinding(revisionOld, '0.9.0', oldMetadataSha256),
      releaseBinding(revisionNew, '1.0.0', metadataSha256),
    ],
    coverage: [record],
    carryForwards: [carry],
    decisions: [
      decision(
        record.id,
        record.scopeFingerprint,
        'accepted',
        '2026-03-01T00:00:00Z',
      ),
      decision(
        `carry:${carry.id}`,
        carry.id,
        'accepted',
        '2026-03-02T00:00:00Z',
      ),
    ],
  });
  return {
    root,
    dataset,
    metadataPath,
    metadataSha256,
    recordId: record.id,
    carryId: carry.id,
  };
}

function expectedDatasetDigest(dataset: Dataset): string {
  const digest = createHash('sha256');
  for (const [path, document] of [...dataset.documents].sort(([a], [b]) =>
    compare(a, b),
  )) {
    const fileSha256 = createHash('sha256')
      .update(canonicalJson(document))
      .digest('hex');
    digest.update(`${path}\0${fileSha256}\n`);
  }
  return digest.digest('hex');
}

function target(
  report: TargetBindingReport,
  packageName: string,
  version: string,
): TargetBinding {
  const found = report.targets.find(
    (entry) => entry.packageName === packageName && entry.version === version,
  );
  if (!found) throw new Error(`Missing target ${packageName} ${version}`);
  return found;
}

function derive(dataset: string, metadataPath: string, metadataSha256: string) {
  const inventory = parseMetadata(readFileSync(metadataPath));
  return deriveTargetBindings(
    loadDataset(dataset),
    inventory,
    'stable',
    metadataSha256,
  );
}

function run(root: string, ...args: string[]) {
  const home = mkdtempSync(join(tmpdir(), 'insights-binding-home-'));
  roots.push(home);
  return spawnSync(process.execPath, [cli, ...args], {
    cwd: root,
    encoding: 'utf8',
    timeout: 10_000,
    env: {
      ...process.env,
      HOME: home,
      XDG_CACHE_HOME: join(home, 'cache'),
      BUN_INSTALL_CACHE_DIR: join(home, 'cache', 'bun'),
      PATH: '',
      HTTP_PROXY: 'http://127.0.0.1:1',
      HTTPS_PROXY: 'http://127.0.0.1:1',
      ALL_PROXY: 'http://127.0.0.1:1',
      NO_PROXY: '',
    },
  });
}

describe('insights target bindings', () => {
  test('classifies variant, documented, unresolved, and absent artifacts', () => {
    const { dataset, metadataPath, metadataSha256 } = fixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    const loaded = loadDataset(dataset);

    expect(report.schemaVersion).toBe(1);
    expect(report.kind).toBe('insights-target-bindings');
    expect(report.channel).toBe('stable');
    expect(report.metadataVersion).toBe('1.0.0');
    expect(report.metadataSha256).toBe(metadataSha256);
    expect(report.metadataDigestKind).toBe('sha256-bytes');
    expect(report.datasetDigest).toBe(expectedDatasetDigest(loaded));
    const limitations = report.limitations.join('\n');
    for (const phrase of [
      'not authenticated',
      'coverage is provenance-only',
      'presence is unknown',
      'self-asserted, not artifact-byte',
      'Source closure completeness is unverified',
      'not a trusted revision',
      'does not authorize publication',
    ])
      expect(limitations).toContain(phrase);

    const variant = target(report, 'com.example.variant', '1.2');
    expect(variant.artifact).toBe('variant-bound');
    expect(variant.status).toBe('variant-bound');
    expect(variant.versionResearch).toEqual({
      status: 'artifact-fields-consistent',
      evidenceVersionExclusive: true,
    });
    expect(variant.variantEvidence).toEqual([
      {
        variant: 'arm64',
        versionCode: 12,
        matched: true,
        evidenceVersionExclusive: true,
      },
    ]);
    expect(variant.patches).toEqual(['Variant patch']);
    expect(variant.observations).toEqual({
      document: 1,
      accepted: 1,
      pending: 0,
      rejected: 0,
      evidenceVersionBound: true,
    });
    expect(variant.coverage).toEqual([
      {
        patchId: 'Variant patch',
        status: 'missing',
        recordIds: [],
        carryForwardIds: [],
        coverage: null,
        verification: null,
        bundleVersion: null,
        optionPredicate: null,
      },
    ]);

    const documented = target(report, 'com.example.documented', '2.0');
    expect(documented.artifact).toBe('documented-only');
    expect(documented.status).toBe('version-bound');
    expect(documented.versionResearch).toEqual({
      status: 'documented',
      evidenceVersionExclusive: true,
    });
    expect(documented.variantEvidence).toEqual([
      {
        variant: 'arm64',
        versionCode: 20,
        matched: false,
        evidenceVersionExclusive: false,
      },
    ]);
    expect(documented.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'TARGET_DOCUMENTED_ONLY' }),
    );

    const unresolved = target(report, 'com.example.unresolved', '6.0');
    expect(unresolved.artifact).toBe('unresolved');
    expect(unresolved.status).toBe('unbound');
    const unresolvedDiagnostic = unresolved.diagnostics.find(
      (entry) => entry.code === 'TARGET_ARTIFACT_UNRESOLVED',
    );
    expect(unresolvedDiagnostic?.message).toContain('/variant');
    expect(unresolvedDiagnostic?.message).toContain('does not match');
    expect(unresolvedDiagnostic?.message).toContain('/splitSet/1/sha256');

    const absent = target(report, 'com.example.unbound', '4.0');
    expect(absent.artifact).toBe('none');
    expect(absent.status).toBe('unbound');
    expect(absent.versionResearch).toEqual({
      status: 'unbound',
      evidenceVersionExclusive: false,
    });
    expect(absent.variantEvidence).toEqual([]);
    expect(absent.observations).toEqual({
      document: 0,
      accepted: 0,
      pending: 0,
      rejected: 0,
      evidenceVersionBound: false,
    });

    const pending = target(report, 'com.example.pending', '7.0');
    expect(pending.artifact).toBe('none');
    expect(pending.observations).toEqual({
      document: 1,
      accepted: 0,
      pending: 1,
      rejected: 0,
      evidenceVersionBound: false,
    });

    expect(report.summary).toEqual({
      targets: 8,
      bound: 4,
      variantBound: 1,
      versionBound: 3,
      unbound: 4,
      evidenceVersionUnbound: 5,
      coverageBound: 1,
      coverageMissing: 8,
      coverageUnaccepted: 2,
      coverageUnboundSource: 1,
    });
    expect(Object.isFrozen(report)).toBe(true);
    expect(Object.isFrozen(report.targets)).toBe(true);
    expect(Object.isFrozen(report.targets[0])).toBe(true);
    expect(Object.isFrozen(report.targets[0].coverage)).toBe(true);
    expect(Object.isFrozen(report.targets[0].observations)).toBe(true);
    expect(canonicalJson(report)).toBe(
      canonicalJson(derive(dataset, metadataPath, metadataSha256)),
    );
  });

  test('requires evidence exclusive to one dataset version', () => {
    const { dataset, metadataPath, metadataSha256 } = fixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    for (const version of ['3.0', '3.1'])
      expect(
        target(report, 'com.example.shared', version).observations,
      ).toMatchObject({ accepted: 1, evidenceVersionBound: false });
    expect(target(report, 'com.example.shared', '3.0').versionResearch).toEqual(
      {
        status: 'documented',
        evidenceVersionExclusive: false,
      },
    );
    expect(
      target(report, 'com.example.shared', '3.0').diagnostics,
    ).toContainEqual(
      expect.objectContaining({
        code: 'TARGET_EVIDENCE_NOT_VERSION_EXCLUSIVE',
      }),
    );
    expect(
      target(report, 'com.example.variant', '1.2').observations
        .evidenceVersionBound,
    ).toBe(true);
  });

  test('requires variant-exclusive citation on the matching observation itself', () => {
    const { root, dataset, metadataPath, metadataSha256 } =
      sharedEvidenceVariantFixture();
    const doc = observation(
      'obs-com-example-evidence-1.0-002',
      '5'.repeat(40),
      null,
    );
    const identity = artifact('com.example.evidence', '1.0', {
      versionCode: 1,
      variant: 'arm64',
      splitSet: completeSplitSet,
    });
    const setArtifactCitation = (commit: string) => {
      const matching = observation(
        'obs-com-example-evidence-1.0-001',
        commit,
        identity,
      );
      const entries = [matching, doc];
      put(
        dataset,
        'apps/com.example.evidence/1.0/observations.json',
        observationDocument(
          'com.example.evidence',
          '1.0',
          1,
          entries,
          entries.map((entry, index) =>
            decision(
              entry.id,
              entry.scopeFingerprint,
              'accepted',
              `2026-02-0${index + 1}T00:00:00Z`,
            ),
          ),
        ),
      );
      return target(
        derive(dataset, metadataPath, metadataSha256),
        'com.example.evidence',
        '1.0',
      );
    };
    const shared = setArtifactCitation(SHARED_COMMIT);
    expect(shared.versionResearch.evidenceVersionExclusive).toBe(true);
    expect(shared.variantEvidence).toEqual([
      {
        variant: 'arm64',
        versionCode: 1,
        matched: true,
        evidenceVersionExclusive: false,
      },
    ]);
    const strict = run(
      root,
      '--metadata',
      metadataPath,
      '--dataset',
      dataset,
      '--channel',
      'stable',
      '--require-variant-bound',
    );
    expect(strict.status).toBe(1);
    expect(strict.stderr).toContain(
      'without complete version-exclusive variant evidence',
    );
    expect(setArtifactCitation('6'.repeat(40)).variantEvidence).toEqual([
      {
        variant: 'arm64',
        versionCode: 1,
        matched: true,
        evidenceVersionExclusive: true,
      },
    ]);
  });

  test('binds coverage only with an accepted record and accepted source', () => {
    const { dataset, metadataPath, metadataSha256 } = fixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    const coverage = target(report, 'com.example.coverage', '5.0');
    expect(coverage.status).toBe('unbound');
    expect(coverage.coverage).toEqual([
      {
        patchId: 'Bound patch',
        status: 'bound',
        recordIds: ['cov-com-example-coverage-001'],
        carryForwardIds: [],
        coverage: 'targeted',
        verification: 'documented',
        bundleVersion: '1.0.0',
        optionPredicate: null,
      },
      {
        patchId: 'Missing patch',
        status: 'missing',
        recordIds: [],
        carryForwardIds: [],
        coverage: null,
        verification: null,
        bundleVersion: null,
        optionPredicate: null,
      },
      {
        patchId: 'Source patch',
        status: 'unbound-source',
        recordIds: ['cov-com-example-coverage-003'],
        carryForwardIds: [],
        coverage: 'targeted',
        verification: 'documented',
        bundleVersion: '1.0.0',
        optionPredicate: null,
      },
      {
        patchId: 'Stale bundle patch',
        status: 'unaccepted',
        recordIds: ['cov-com-example-coverage-004'],
        carryForwardIds: [],
        coverage: 'targeted',
        verification: 'documented',
        bundleVersion: '9.9.9',
        optionPredicate: null,
      },
      {
        patchId: 'Unaccepted patch',
        status: 'unaccepted',
        recordIds: ['cov-com-example-coverage-002'],
        carryForwardIds: [],
        coverage: 'targeted',
        verification: 'documented',
        bundleVersion: '1.0.0',
        optionPredicate: null,
      },
    ]);
    expect(coverage.diagnostics.map((entry) => entry.code)).toEqual([
      'TARGET_NO_ACCEPTED_OBSERVATIONS',
      'COVERAGE_MISSING',
      'COVERAGE_SOURCE_UNBOUND',
      'COVERAGE_BUNDLE_MISMATCH',
      'COVERAGE_UNACCEPTED',
    ]);
  });

  test('uses only effective accepted observations after correction', () => {
    const { dataset, metadataPath, metadataSha256 } = supersessionFixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    const superseded = target(report, 'com.example.supersede', '1.0');
    expect(superseded.observations).toEqual({
      document: 2,
      accepted: 1,
      pending: 0,
      rejected: 0,
      evidenceVersionBound: true,
    });
    expect(superseded.artifact).toBe('documented-only');
    expect(superseded.status).toBe('version-bound');
    expect(superseded.versionResearch.status).toBe('documented');
    expect(superseded.variantEvidence.every((entry) => !entry.matched)).toBe(
      true,
    );
  });

  test('rejects an artifact whose version code is ambiguous across declared variants', () => {
    const { dataset, metadataPath, metadataSha256 } =
      ambiguousArtifactFixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    const ambiguous = target(report, 'com.example.ambiguous', '1.0');
    expect(ambiguous.artifact).toBe('unresolved');
    expect(ambiguous.status).toBe('unbound');
    expect(ambiguous.versionResearch.status).toBe('unbound');
    expect(ambiguous.variantEvidence).toEqual([
      {
        variant: 'arm64',
        versionCode: 1,
        matched: false,
        evidenceVersionExclusive: false,
      },
      {
        variant: 'x86',
        versionCode: 1,
        matched: false,
        evidenceVersionExclusive: false,
      },
    ]);
    const diagnostic = ambiguous.diagnostics.find(
      (entry) => entry.code === 'TARGET_ARTIFACT_UNRESOLVED',
    );
    expect(diagnostic?.message).toContain('ambiguous');
  });

  test('separates version research from variant binding without declared codes', () => {
    const { dataset, metadataPath } = variantOnlyFixture();
    writeFileSync(
      metadataPath,
      canonicalJson({
        version: 'fixture-only',
        patches: [
          patch('Only patch', 'com.example.only', [
            { version: '9.0', versionCodes: null },
          ]),
        ],
      }),
    );
    const metadataSha256 = sha256(readFileSync(metadataPath));
    const id = 'obs-com-example-only-9.0-001';
    const identity = artifact('com.example.only', '9.0', {
      versionCode: 90,
      variant: 'arm64',
      splitSet: completeSplitSet,
    });
    const setIdentity = (value: ArtifactIdentity) => {
      const entry = observation(id, '8'.repeat(40), value);
      put(
        dataset,
        'apps/com.example.only/9.0/observations.json',
        observationDocument(
          'com.example.only',
          '9.0',
          90,
          [entry],
          [
            decision(
              id,
              entry.scopeFingerprint,
              'accepted',
              '2026-02-01T00:00:00Z',
            ),
          ],
        ),
      );
      return target(
        derive(dataset, metadataPath, metadataSha256),
        'com.example.only',
        '9.0',
      );
    };
    const complete = setIdentity(identity);
    expect(complete.status).toBe('unbound');
    expect(complete.versionResearch).toEqual({
      status: 'artifact-fields-consistent',
      evidenceVersionExclusive: true,
    });
    expect(complete.variantEvidence).toEqual([]);
    for (const unresolved of [
      { ...identity, variant: null, unresolved: ['/variant'] },
      { ...identity, artifactDigest: null, unresolved: ['/artifactDigest'] },
      { ...identity, signerDigest: null, unresolved: ['/signerDigest'] },
      { ...identity, splitSet: null, unresolved: ['/splitSet'] },
    ]) {
      expect(setIdentity(unresolved).versionResearch.status).toBe('unbound');
    }
  });

  test('matches each declared variant independently using effective accepted artifacts', () => {
    const { root, dataset, metadataPath } = variantOnlyFixture();
    writeFileSync(
      metadataPath,
      canonicalJson({
        version: 'fixture-only',
        patches: [
          patch('Only patch', 'com.example.only', [
            { version: '9.0', versionCodes: { x86: 91, arm64: 90 } },
          ]),
        ],
      }),
    );
    const metadataSha256 = sha256(readFileSync(metadataPath));
    const arm = observation(
      'obs-com-example-only-9.0-001',
      '8'.repeat(40),
      artifact('com.example.only', '9.0', {
        versionCode: 90,
        variant: 'arm64',
        splitSet: completeSplitSet,
      }),
    );
    const x86 = observation(
      'obs-com-example-only-9.0-002',
      '9'.repeat(40),
      artifact('com.example.only', '9.0', {
        versionCode: 91,
        variant: 'x86',
        splitSet: completeSplitSet,
      }),
    );
    const setEntries = (entries: Observation[], accepted: Observation[]) => {
      put(
        dataset,
        'apps/com.example.only/9.0/observations.json',
        observationDocument(
          'com.example.only',
          '9.0',
          null,
          entries,
          accepted.map((entry, index) =>
            decision(
              entry.id,
              entry.scopeFingerprint,
              'accepted',
              `2026-02-0${index + 1}T00:00:00Z`,
            ),
          ),
        ),
      );
      return target(
        derive(dataset, metadataPath, metadataSha256),
        'com.example.only',
        '9.0',
      );
    };
    const partial = setEntries([arm, x86], [arm]);
    expect(partial.status).toBe('unbound');
    expect(partial.artifact).toBe('unresolved');
    expect(partial.variantEvidence).toEqual([
      {
        variant: 'arm64',
        versionCode: 90,
        matched: true,
        evidenceVersionExclusive: true,
      },
      {
        variant: 'x86',
        versionCode: 91,
        matched: false,
        evidenceVersionExclusive: false,
      },
    ]);
    const strict = run(
      root,
      '--metadata',
      metadataPath,
      '--dataset',
      dataset,
      '--channel',
      'stable',
      '--require-variant-bound',
    );
    expect(strict.status).toBe(1);
    expect(strict.stderr).toContain(
      'without complete version-exclusive variant evidence',
    );
    expect(JSON.parse(strict.stdout).targets[0].status).toBe('unbound');
    expect(setEntries([arm, x86], [arm, x86]).variantEvidence).toEqual([
      {
        variant: 'arm64',
        versionCode: 90,
        matched: true,
        evidenceVersionExclusive: true,
      },
      {
        variant: 'x86',
        versionCode: 91,
        matched: true,
        evidenceVersionExclusive: true,
      },
    ]);
    const incomplete = observation(x86.id, '9'.repeat(40), {
      ...x86.artifact!,
      splitSet: null,
      unresolved: ['/splitSet'],
    });
    expect(
      setEntries([arm, incomplete], [arm, incomplete]).variantEvidence,
    ).toEqual([
      {
        variant: 'arm64',
        versionCode: 90,
        matched: true,
        evidenceVersionExclusive: true,
      },
      {
        variant: 'x86',
        versionCode: 91,
        matched: false,
        evidenceVersionExclusive: false,
      },
    ]);
    const missingDigest = observation(x86.id, '9'.repeat(40), {
      ...x86.artifact!,
      artifactDigest: null,
      unresolved: ['/artifactDigest'],
    });
    expect(
      setEntries([arm, missingDigest], [arm, missingDigest]).variantEvidence,
    ).toEqual([
      {
        variant: 'arm64',
        versionCode: 90,
        matched: true,
        evidenceVersionExclusive: true,
      },
      {
        variant: 'x86',
        versionCode: 91,
        matched: false,
        evidenceVersionExclusive: false,
      },
    ]);
  });

  for (const scenario of [
    { name: 'distinct labels and codes', variant: 'x86', code: 91 },
    { name: 'shared label with different codes', variant: 'arm64', code: 91 },
    { name: 'different labels with a shared code', variant: 'x86', code: 90 },
  ]) {
    test(`binds separate patch variants with ${scenario.name}`, () => {
      const { dataset, metadataPath } = variantOnlyFixture();
      writeFileSync(
        metadataPath,
        canonicalJson({
          version: 'fixture-only',
          patches: [
            patch('First patch', 'com.example.only', [
              { version: '9.0', versionCodes: { arm64: 90 } },
            ]),
            patch('Second patch', 'com.example.only', [
              {
                version: '9.0',
                versionCodes: { [scenario.variant]: scenario.code },
              },
            ]),
          ],
        }),
      );
      const entries = [
        observation(
          'obs-com-example-only-9.0-001',
          '8'.repeat(40),
          artifact('com.example.only', '9.0', {
            versionCode: 90,
            variant: 'arm64',
            splitSet: completeSplitSet,
          }),
        ),
        observation(
          'obs-com-example-only-9.0-002',
          '9'.repeat(40),
          artifact('com.example.only', '9.0', {
            versionCode: scenario.code,
            variant: scenario.variant,
            splitSet: completeSplitSet,
          }),
        ),
      ];
      put(
        dataset,
        'apps/com.example.only/9.0/observations.json',
        observationDocument(
          'com.example.only',
          '9.0',
          null,
          entries,
          entries.map((entry, index) =>
            decision(
              entry.id,
              entry.scopeFingerprint,
              'accepted',
              `2026-02-0${index + 1}T00:00:00Z`,
            ),
          ),
        ),
      );
      const report = derive(
        dataset,
        metadataPath,
        sha256(readFileSync(metadataPath)),
      );
      expect(report.targets).toHaveLength(2);
      for (const binding of report.targets) {
        expect(binding.status).toBe('variant-bound');
        expect(binding.versionResearch.status).toBe(
          'artifact-fields-consistent',
        );
        expect(binding.variantEvidence).toHaveLength(1);
        expect(binding.variantEvidence[0]).toMatchObject({
          matched: true,
          evidenceVersionExclusive: true,
        });
      }
      expect(
        report.targets.find((entry) => entry.patches.includes('First patch'))
          ?.variantEvidence[0],
      ).toMatchObject({ variant: 'arm64', versionCode: 90 });
      expect(
        report.targets.find((entry) => entry.patches.includes('Second patch'))
          ?.variantEvidence[0],
      ).toMatchObject({
        variant: scenario.variant,
        versionCode: scenario.code,
      });
    });
  }

  test('marks wildcard coverage not-applicable and keeps observations unbound', () => {
    const { dataset, metadataPath, metadataSha256 } = wildcardFixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    const wildcard = report.targets.find(
      (entry) => entry.packageName === 'com.example.wild',
    );
    expect(wildcard?.version).toBeNull();
    expect(wildcard?.artifact).toBe('none');
    expect(wildcard?.status).toBe('unbound');
    expect(wildcard?.observations.document).toBe(0);
    expect(wildcard?.coverage).toEqual([
      {
        patchId: 'Wildcard patch',
        status: 'not-applicable',
        recordIds: [],
        carryForwardIds: [],
        coverage: null,
        verification: null,
        bundleVersion: null,
        optionPredicate: null,
      },
    ]);
    expect(wildcard?.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'TARGET_NO_ACCEPTED_OBSERVATIONS',
        message: expect.stringContaining('Wildcard target'),
      }),
    );
    expect(report.summary).toMatchObject({
      targets: 1,
      unbound: 1,
      evidenceVersionUnbound: 1,
      coverageMissing: 0,
    });
  });

  test('does not inherit an observations document through a version slug collision', () => {
    const { root, dataset, metadataPath, metadataSha256 } =
      slugCollisionFixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    const collision = target(report, 'com.example.slug', 'a b');
    expect(collision.version).toBe('a b');
    expect(collision.artifact).toBe('none');
    expect(collision.status).toBe('unbound');
    expect(collision.versionResearch).toEqual({
      status: 'unbound',
      evidenceVersionExclusive: false,
    });
    expect(collision.variantEvidence).toEqual([
      {
        variant: 'arm64',
        versionCode: 1,
        matched: false,
        evidenceVersionExclusive: false,
      },
    ]);
    expect(collision.observations).toMatchObject({
      document: 0,
      accepted: 0,
      evidenceVersionBound: false,
    });
    const result = run(
      root,
      '--metadata',
      metadataPath,
      '--dataset',
      dataset,
      '--channel',
      'stable',
      '--require-variant-bound',
    );
    expect(result.status).toBe(1);
    expect(result.stderr).toContain('1 unbound target(s)');
    expect(JSON.parse(result.stdout).summary).toMatchObject({
      targets: 1,
      variantBound: 0,
      unbound: 1,
      evidenceVersionUnbound: 1,
    });
  });

  test('drops a coverage predecessor superseded by an accepted selected successor', () => {
    const { dataset, metadataPath, metadataSha256, secondId } =
      coverageSupersessionFixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    const superseded = target(report, 'com.example.supersedecov', '1.0');
    expect(superseded.status).toBe('variant-bound');
    expect(superseded.coverage[0]).toMatchObject({
      patchId: 'Supersede coverage patch',
      status: 'unbound-source',
      recordIds: [secondId],
      carryForwardIds: [],
    });
  });

  test('counts an accepted current-metadata carry-forward as bound coverage', () => {
    const { dataset, metadataPath, metadataSha256, recordId, carryId } =
      carryForwardFixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    const carried = target(report, 'com.example.carry', '1.0');
    expect(carried.status).toBe('variant-bound');
    expect(carried.coverage[0]).toMatchObject({
      patchId: 'Carry patch',
      status: 'bound',
      recordIds: [recordId],
      carryForwardIds: [carryId],
      coverage: 'targeted',
      verification: 'documented',
      bundleVersion: '0.9.0',
      optionPredicate: null,
    });
    expect(report.summary.coverageBound).toBe(1);
  });

  test('zero targets fail either requirement flag', () => {
    const { root, dataset, metadataPath, metadataSha256 } =
      zeroTargetsFixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    expect(report.summary).toEqual({
      targets: 0,
      bound: 0,
      variantBound: 0,
      versionBound: 0,
      unbound: 0,
      evidenceVersionUnbound: 0,
      coverageBound: 0,
      coverageMissing: 0,
      coverageUnaccepted: 0,
      coverageUnboundSource: 0,
    });
    for (const flag of ['--require-bound', '--require-variant-bound']) {
      const result = run(
        root,
        '--metadata',
        metadataPath,
        '--dataset',
        dataset,
        '--channel',
        'stable',
        flag,
      );
      expect(result.status).toBe(1);
      expect(result.stderr).toContain('no targets');
      expect(JSON.parse(result.stdout).summary.targets).toBe(0);
    }
  });

  test('unaccepted coverage fails the bound requirement while missing does not', () => {
    const gate = coverageGateFixture();
    for (const flag of ['--require-bound', '--require-variant-bound']) {
      const result = run(
        gate.root,
        '--metadata',
        gate.metadataPath,
        '--dataset',
        gate.dataset,
        '--channel',
        'stable',
        flag,
      );
      expect(result.status).toBe(1);
      expect(result.stderr).toContain('1 unaccepted coverage record(s)');
      expect(JSON.parse(result.stdout).summary).toMatchObject({
        targets: 1,
        variantBound: 1,
        unbound: 0,
        evidenceVersionUnbound: 0,
        coverageBound: 0,
        coverageMissing: 0,
        coverageUnaccepted: 1,
        coverageUnboundSource: 0,
      });
    }

    const missing = variantOnlyFixture();
    const result = run(
      missing.root,
      '--metadata',
      missing.metadataPath,
      '--dataset',
      missing.dataset,
      '--channel',
      'stable',
      '--require-bound',
    );
    expect(result.status).toBe(0);
    expect(JSON.parse(result.stdout).summary.coverageMissing).toBe(1);
  });

  test('variant gate requires version-exclusive evidence while bound gate does not', () => {
    const { root, dataset, metadataPath } = sharedEvidenceVariantFixture();
    const args = [
      '--metadata',
      metadataPath,
      '--dataset',
      dataset,
      '--channel',
      'stable',
    ];
    const bound = run(root, ...args, '--require-bound');
    expect(bound.status).toBe(0);
    expect(bound.stderr).toBe('');
    expect(JSON.parse(bound.stdout).summary).toMatchObject({
      targets: 2,
      variantBound: 2,
      unbound: 0,
      evidenceVersionUnbound: 2,
      coverageMissing: 2,
    });
    const variant = run(root, ...args, '--require-variant-bound');
    expect(variant.status).toBe(1);
    expect(variant.stderr).toContain(
      '2 target(s) without version-exclusive evidence',
    );
  });

  test('dataset digest is a stable golden value and changes with a document', () => {
    const { dataset, metadataPath, metadataSha256 } = zeroTargetsFixture();
    const report = derive(dataset, metadataPath, metadataSha256);
    expect(report.datasetDigest).toBe(GOLDEN_REGISTRY_DIGEST);
    const implementationsPath = join(dataset, 'registry/implementations.json');
    const implementations = JSON.parse(
      readFileSync(implementationsPath, 'utf8'),
    );
    implementations.implementations[0].description = 'Fixture changed';
    put(dataset, 'registry/implementations.json', implementations);
    const changed = derive(dataset, metadataPath, metadataSha256);
    expect(changed.datasetDigest).not.toBe(GOLDEN_REGISTRY_DIGEST);
    expect(changed.datasetDigest).not.toBe(report.datasetDigest);
  });

  test('fails closed on ambiguous decision chains', () => {
    const metadata = {
      version: 'fixture-chain',
      patches: [
        patch('Chain patch', 'com.example.chain', [
          { version: '1.0', versionCodes: null },
        ]),
      ],
    };
    const inventory = parseMetadata(
      new TextEncoder().encode(JSON.stringify(metadata)),
    );
    const id = 'obs-com-example-chain-1.0-001';
    const entry = observation(id, '8'.repeat(40), null);
    const document = observationDocument(
      'com.example.chain',
      '1.0',
      null,
      [entry],
      [
        decision(
          id,
          entry.scopeFingerprint,
          'accepted',
          '2026-02-01T00:00:00Z',
        ),
        decision(
          id,
          entry.scopeFingerprint,
          'accepted',
          '2026-02-02T00:00:00Z',
        ),
      ],
    );
    const fake = {
      documents: new Map([
        ['apps/com.example.chain/1.0/observations.json', document],
      ]),
    } as unknown as Dataset;
    expect(() =>
      deriveTargetBindings(fake, inventory, 'stable', 'a'.repeat(64)),
    ).toThrow(/Ambiguous decision chain/);
  });

  test('CLI output is repeatable and both flags gate the required level', () => {
    const { root, dataset, metadataPath } = fixture();
    const args = [
      '--metadata',
      metadataPath,
      '--dataset',
      dataset,
      '--channel',
      'stable',
    ];
    const first = run(root, ...args);
    const second = run(root, ...args);
    expect(first.status).toBe(0);
    expect(first.stderr).toBe('');
    expect(second.stdout).toBe(first.stdout);
    expect(JSON.parse(first.stdout)).toMatchObject({
      kind: 'insights-target-bindings',
      channel: 'stable',
    });

    const requiredBound = run(root, ...args, '--require-bound');
    expect(requiredBound.status).toBe(1);
    expect(requiredBound.stderr).toContain('4 unbound target(s)');
    expect(requiredBound.stderr).toContain('2 unaccepted coverage record(s)');
    expect(requiredBound.stderr).toContain(
      '1 coverage record(s) without an accepted source',
    );
    expect(requiredBound.stderr).not.toContain('missing coverage');
    expect(JSON.parse(requiredBound.stdout).summary).toMatchObject({
      unbound: 4,
      coverageMissing: 8,
      coverageUnaccepted: 2,
      coverageUnboundSource: 1,
    });

    const requiredVariant = run(root, ...args, '--require-variant-bound');
    expect(requiredVariant.status).toBe(1);
    expect(requiredVariant.stderr).toContain('4 unbound target(s)');
    expect(requiredVariant.stderr).toContain('3 version-bound target(s)');
    expect(requiredVariant.stderr).toContain(
      '5 target(s) without version-exclusive evidence',
    );
    expect(requiredVariant.stderr).toContain('2 unaccepted coverage record(s)');
    expect(requiredVariant.stderr).toContain(
      '1 coverage record(s) without an accepted source',
    );

    const only = variantOnlyFixture();
    for (const flag of ['--require-bound', '--require-variant-bound']) {
      const result = run(
        only.root,
        '--metadata',
        only.metadataPath,
        '--dataset',
        only.dataset,
        '--channel',
        'stable',
        flag,
      );
      expect(result.status).toBe(0);
      expect(result.stderr).toBe('');
      expect(JSON.parse(result.stdout).summary).toEqual({
        targets: 1,
        bound: 1,
        variantBound: 1,
        versionBound: 0,
        unbound: 0,
        evidenceVersionUnbound: 0,
        coverageBound: 0,
        coverageMissing: 1,
        coverageUnaccepted: 0,
        coverageUnboundSource: 0,
      });
    }
  });

  test('CLI rejects usage and invalid input with distinct exit codes', () => {
    const { root, dataset, metadataPath } = fixture();
    const missingChannel = run(
      root,
      '--metadata',
      metadataPath,
      '--dataset',
      dataset,
    );
    expect(missingChannel.status).toBe(2);
    expect(missingChannel.stderr).toContain(
      'Missing required option: --channel',
    );
    expect(missingChannel.stdout).toBe('');

    const unknown = run(
      root,
      '--metadata',
      metadataPath,
      '--dataset',
      dataset,
      '--channel',
      'stable',
      '--bogus',
    );
    expect(unknown.status).toBe(2);
    expect(unknown.stderr).toContain('Unknown option: --bogus');

    const invalid = run(
      root,
      '--metadata',
      join(root, 'missing.json'),
      '--dataset',
      dataset,
      '--channel',
      'stable',
    );
    expect(invalid.status).toBe(1);
    expect(invalid.stderr).toContain('missing.json');
    expect(invalid.stdout).toBe('');

    const help = run(root, '--help');
    expect(help.status).toBe(0);
    expect(help.stdout).toContain('--require-variant-bound');
    expect(help.stdout).toContain('Consumers must parse the stdout JSON');
    expect(help.stdout).toContain('Zero targets fail either requirement flag');
  });
});
