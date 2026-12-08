import { describe, expect, test } from 'bun:test';
import { createHash } from 'node:crypto';
import { canonicalJson, fingerprint } from './canonical';
import type { Dataset } from './dataset';
import { generateReleaseExport } from './export';
import {
  coverageFingerprint,
  observationFingerprint,
  sourceManifestFingerprint,
} from './fingerprints';
import type {
  CarryForward,
  CoverageDocument,
  InsightsDocument,
  ObservationsDocument,
  ReleaseBinding,
  ReviewDecision,
} from './types';
import documented from '../../insights/schema/fixtures/valid/documented-adobe-reader.json';

// Everything below is invented test data, not a research approval or release proof.
const hash = (value: string | Uint8Array) =>
  createHash('sha256').update(value).digest('hex');
const hex = (character: string, length = 64) => character.repeat(length);
const revision = hex('b', 40);
const metadata = (version: string) =>
  new TextEncoder().encode(
    JSON.stringify({
      version,
      patches: [
        {
          name: 'Synthetic patch',
          category: 'Privacy',
          options: [],
          compatiblePackages: [
            {
              packageName: 'com.adobe.reader',
              targets: [{ version: '26.9.2.50367', versionCodes: null }],
            },
          ],
        },
      ],
    }),
  );
const review = (recordId: string, scopeFingerprint: string): ReviewDecision => {
  const event = {
    recordId,
    scopeFingerprint,
    disposition: 'accepted' as const,
    reviewer: 'Synthetic reviewer',
    decidedAt: '2026-11-29T00:00:00Z',
    previousDecision: null,
  };
  return { id: fingerprint(event), ...event };
};
const sortEvents = (events: ReviewDecision[]) =>
  events.sort((a, b) => a.id.localeCompare(b.id));

function fixture() {
  const metadataBytes = metadata('1.0.0');
  const manifest = [{ path: 'patches/synthetic.kt', sha256: hex('c') }];
  const closureFingerprint = sourceManifestFingerprint(manifest);
  const release: ReleaseBinding = {
    channel: 'stable',
    bundleVersion: '1.0.0',
    sourceRevision: revision,
    sourceTree: revision,
    generatedRevision: revision,
    metadataSha256: hash(metadataBytes),
    assetName: 'synthetic.mpp',
    assetSha256: hex('d'),
    releaseTag: 'v1.0.0',
    provenanceRef: {
      type: 'git-commit',
      commit: revision,
      kind: 'git-history',
      asOf: '2026-01-01',
      note: 'Synthetic provenance',
    },
  };
  const claim: CoverageDocument['coverage'][number] = {
    id: 'cov-com-adobe-reader-001',
    packageName: 'com.adobe.reader',
    patchId: 'Synthetic patch',
    metadataSha256: release.metadataSha256,
    bundleVersion: release.bundleVersion,
    channel: 'stable',
    sourceRevision: revision,
    closureFingerprint,
    optionPredicate: null,
    appliesToVersions: ['26.9.2.50367'],
    coverage: 'unknown',
    targetedCategories: [],
    verification: 'unknown',
    scopeNote: 'Synthetic scope',
    mitigationClaimScope: 'Unknown',
    evidence: [],
    historicalAliases: [],
    author: 'Synthetic author',
    scopeFingerprint: hex('0'),
    predecessor: null,
    supersededBy: null,
    promotedFrom: null,
  };
  claim.scopeFingerprint = coverageFingerprint(claim);
  const coverage: CoverageDocument = {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: claim.packageName,
    sourceBindings: [
      {
        sourceRevision: revision,
        closureManifest: manifest,
        closureFingerprint,
        author: claim.author,
      },
    ],
    sourceDecisions: [
      review(`source:${revision}:${closureFingerprint}`, closureFingerprint),
    ],
    releaseBindings: [release],
    coverage: [claim],
    carryForwards: [],
    decisions: [review(claim.id, claim.scopeFingerprint)],
  };
  const observations = structuredClone(documented) as ObservationsDocument;
  const observation = observations.observations[0];
  observation.evidence = [
    {
      type: 'git-commit',
      commit: revision,
      kind: 'documented-source',
      asOf: '2026-01-01',
      note: 'Synthetic documentation',
    },
  ];
  observation.scopeFingerprint = observationFingerprint(observation);
  observations.decisions = [
    review(observation.id, observation.scopeFingerprint),
  ];
  const dataset = {
    implementations: {
      documentType: 'implementation-registry',
      schemaVersion: 1,
      implementations: [{ id: 'firebase-performance' }],
    },
    documents: new Map<string, InsightsDocument>([
      ['observations', observations],
      ['coverage', coverage],
    ]),
  } as unknown as Dataset;
  const binding = {
    metadataBytes,
    channel: 'stable' as const,
    datasetRevision: revision,
    release,
  };
  return { dataset, binding, coverage, observations };
}

function refreshObservation(f: ReturnType<typeof fixture>) {
  const observation = f.observations.observations[0];
  observation.scopeFingerprint = observationFingerprint(observation);
  f.observations.decisions = [
    review(observation.id, observation.scopeFingerprint),
  ];
}

function addFutureRelease(f: ReturnType<typeof fixture>) {
  const bytes = metadata('2.0.0');
  const futureRevision = hex('e', 40);
  const release: ReleaseBinding = {
    ...f.binding.release,
    bundleVersion: '2.0.0',
    metadataSha256: hash(bytes),
    sourceRevision: futureRevision,
    releaseTag: 'v2.0.0',
  };
  const source = {
    ...f.coverage.sourceBindings[0],
    sourceRevision: futureRevision,
  };
  f.coverage.sourceBindings.push(source);
  f.coverage.sourceDecisions.push(
    review(
      `source:${futureRevision}:${source.closureFingerprint}`,
      source.closureFingerprint,
    ),
  );
  sortEvents(f.coverage.sourceDecisions);
  f.coverage.releaseBindings.push(release);
  return { bytes, release, source };
}

describe('synthetic release draft projection regressions', () => {
  test('is nonpublishable and deterministically hashes exact JSON and CSV bytes', () => {
    const f = fixture();
    const first = generateReleaseExport(f.dataset, f.binding);
    expect(generateReleaseExport(f.dataset, f.binding)).toEqual(first);
    expect(first.jsonSha256).toBe(hash(first.json));
    expect(first.csvSha256).toBe(hash(first.csv));
    expect(first.publicationEligible).toBe(false);
    const result = JSON.parse(first.json);
    expect(result.publicationEligible).toBe(false);
    expect(result.authentication).toBe('caller-supplied-unverified');
    expect(result.denominators.coverageClaims).toBe(1);
    expect(result.denominators.observationClaims).toBe(1);
    expect(first.csv.endsWith('\n')).toBe(true);
  });

  test('does not project a coverage claim without accepted source review', () => {
    const f = fixture();
    f.coverage.sourceDecisions = [];
    expect(() => generateReleaseExport(f.dataset, f.binding)).toThrow();
  });

  test('keeps an accepted predecessor when its accepted successor belongs to a future release', () => {
    const f = fixture();
    const future = addFutureRelease(f);
    const original = f.coverage.coverage[0];
    const successor = {
      ...original,
      id: 'cov-com-adobe-reader-002',
      metadataSha256: future.release.metadataSha256,
      bundleVersion: future.release.bundleVersion,
      sourceRevision: future.release.sourceRevision,
      predecessor: original.id,
      supersededBy: null,
    };
    successor.scopeFingerprint = coverageFingerprint(successor);
    original.supersededBy = successor.id;
    f.coverage.coverage.push(successor);
    f.coverage.decisions.push(review(successor.id, successor.scopeFingerprint));
    sortEvents(f.coverage.decisions);
    const result = JSON.parse(generateReleaseExport(f.dataset, f.binding).json);
    expect(result.coverage.map((item: { id: string }) => item.id)).toEqual([
      original.id,
    ]);
  });

  test('preserves distinct variant and version-code identity without exposing variant labels', () => {
    const f = fixture();
    const first = f.observations.observations[0];
    first.artifact = {
      packageName: f.observations.packageName,
      versionName: f.observations.versionName,
      versionCode: f.observations.versionCode,
      variant: 'synthetic variant one',
      splitSet: [{ kind: 'base', name: null, sha256: hex('1') }],
      artifactDigest: hex('1'),
      signerDigest: hex('2'),
      unresolved: [],
    };
    refreshObservation(f);
    const second = structuredClone(first);
    second.id = second.id.replace(/001$/, '002');
    second.artifact!.variant = 'synthetic variant two';
    second.artifact!.artifactDigest = hex('3');
    second.artifact!.splitSet![0].sha256 = hex('3');
    second.scopeFingerprint = observationFingerprint(second);
    f.observations.observations.push(second);
    f.observations.decisions.push(review(second.id, second.scopeFingerprint));
    sortEvents(f.observations.decisions);
    const output = generateReleaseExport(f.dataset, f.binding);
    const rows = JSON.parse(output.json).observations;
    expect(rows).toHaveLength(2);
    expect(rows.map((row: { versionCode: number }) => row.versionCode)).toEqual(
      [f.observations.versionCode, f.observations.versionCode],
    );
    expect(
      rows.map(
        (row: { artifact: { artifactDigest: string } }) =>
          row.artifact.artifactDigest,
      ),
    ).toEqual([hex('1'), hex('3')]);
    expect(output.json).not.toContain('synthetic variant one');
    expect(output.csv).not.toContain('synthetic variant two');
  });

  test('exposes each declared variant constraint without inferring an ABI from a matching code', () => {
    const f = fixture();
    const code = f.observations.versionCode!;
    const bytes = new TextEncoder().encode(
      JSON.stringify({
        version: '1.0.0',
        patches: [
          {
            name: 'Matching synthetic patch',
            category: 'Privacy',
            options: [],
            compatiblePackages: [
              {
                packageName: f.observations.packageName,
                targets: [
                  {
                    version: f.observations.versionName,
                    versionCodes: { 'arm64-v8a': code },
                  },
                ],
              },
            ],
          },
          {
            name: 'Mismatching synthetic patch',
            category: 'Privacy',
            options: [],
            compatiblePackages: [
              {
                packageName: f.observations.packageName,
                targets: [
                  {
                    version: f.observations.versionName,
                    versionCodes: { x86: code + 1 },
                  },
                ],
              },
            ],
          },
          {
            name: 'Unrestricted synthetic patch',
            category: 'Privacy',
            options: [],
            compatiblePackages: [
              {
                packageName: f.observations.packageName,
                targets: [
                  { version: f.observations.versionName, versionCodes: null },
                ],
              },
            ],
          },
        ],
      }),
    );
    const release = { ...f.binding.release, metadataSha256: hash(bytes) };
    f.dataset.documents.delete('coverage');
    const output = generateReleaseExport(f.dataset, {
      ...f.binding,
      metadataBytes: bytes,
      release,
    });
    const result = JSON.parse(output.json);
    expect(result.publicationEligible).toBe(false);
    expect(result.observations).toHaveLength(1);
    expect(result.observations[0].declaredTargets).toEqual(
      expect.arrayContaining([
        {
          versionCodes: { 'arm64-v8a': code },
          patchIdSha256: [hash('Matching synthetic patch')],
          applicability: 'variant-unresolved',
        },
        {
          versionCodes: { x86: code + 1 },
          patchIdSha256: [hash('Mismatching synthetic patch')],
          applicability: 'version-code-mismatch',
        },
        {
          versionCodes: null,
          patchIdSha256: [hash('Unrestricted synthetic patch')],
          applicability: 'unrestricted-version-code',
        },
      ]),
    );
    expect(result.observations[0].declaredTargets).toHaveLength(3);
    expect(output.csv).toContain('version-code-mismatch');
    expect(output.csv).toContain('variant-unresolved');
    expect(output.publicationEligible).toBe(false);
    f.observations.versionCode = null;
    const unknown = JSON.parse(
      generateReleaseExport(f.dataset, {
        ...f.binding,
        metadataBytes: bytes,
        release,
      }).json,
    );
    expect(unknown.observations[0].declaredTargets).toEqual(
      expect.arrayContaining([
        {
          versionCodes: { x86: code + 1 },
          patchIdSha256: [hash('Mismatching synthetic patch')],
          applicability: 'variant-unresolved',
        },
      ]),
    );
  });

  test('rejects accepted source-changing carry-forward without a verified source comparison', () => {
    const f = fixture();
    const target = addFutureRelease(f);
    const content = {
      recordId: f.coverage.coverage[0].id,
      targetMetadataSha256: target.release.metadataSha256,
      targetSourceRevision: target.release.sourceRevision,
      targetClosureFingerprint: target.source.closureFingerprint,
      evidence: [
        {
          type: 'git-commit' as const,
          commit: revision,
          kind: 'git-history' as const,
          asOf: '2026-01-01',
          note: 'Synthetic evidence, not a source comparison',
        },
      ],
      rationale: 'No impact asserted without comparison',
      author: 'Synthetic author',
    };
    const carry: CarryForward = { id: fingerprint(content), ...content };
    f.coverage.carryForwards.push(carry);
    f.coverage.decisions.push(review(`carry:${carry.id}`, carry.id));
    sortEvents(f.coverage.decisions);
    expect(() =>
      generateReleaseExport(f.dataset, {
        ...f.binding,
        metadataBytes: target.bytes,
        release: target.release,
        historicalMetadata: new Map([
          [f.binding.release.metadataSha256, f.binding.metadataBytes],
        ]),
      }),
    ).toThrow();
  });

  test('binds provenance changes to both export digests', () => {
    const f = fixture();
    const before = generateReleaseExport(f.dataset, f.binding);
    const release = structuredClone(f.binding.release);
    release.provenanceRef.note = 'Different synthetic provenance';
    f.coverage.releaseBindings[0] = release;
    const after = generateReleaseExport(f.dataset, { ...f.binding, release });
    expect(after.jsonSha256).not.toBe(before.jsonSha256);
    expect(after.csvSha256).not.toBe(before.csvSha256);
    expect(JSON.parse(after.json).releaseManifestSha256).toBe(
      hash(canonicalJson(release)),
    );
  });

  test('requires strict version and channel syntax and an exact revision', () => {
    const f = fixture();
    expect(() =>
      generateReleaseExport(f.dataset, {
        ...f.binding,
        datasetRevision: `${revision}\n`,
      }),
    ).toThrow();
    expect(() =>
      generateReleaseExport(f.dataset, { ...f.binding, channel: 'dev' }),
    ).toThrow();
    for (const version of [
      '1.0.0-beta.1',
      '1.0.0-dev.1',
      '01.0.0',
      '1.0.0\n',
    ]) {
      const bytes = metadata(version);
      const release = {
        ...f.binding.release,
        bundleVersion: version,
        metadataSha256: hash(bytes),
      };
      const empty = { ...f.dataset, documents: new Map() };
      expect(() =>
        generateReleaseExport(empty, {
          ...f.binding,
          metadataBytes: bytes,
          release,
        }),
      ).toThrow();
    }
    const devBytes = metadata('1.0.0-dev.1');
    const devRelease = {
      ...f.binding.release,
      channel: 'dev' as const,
      bundleVersion: '1.0.0-dev.1',
      metadataSha256: hash(devBytes),
    };
    const empty = { ...f.dataset, documents: new Map() };
    expect(
      generateReleaseExport(empty, {
        ...f.binding,
        metadataBytes: devBytes,
        channel: 'dev',
        release: devRelease,
      }).publicationEligible,
    ).toBe(false);
  });

  test('never emits unsafe free text, spreadsheet formulas, controls, or sensitive strings', () => {
    for (const value of [
      '=HYPERLINK("https://example.invalid")',
      '\t+1',
      'synthetic\u0001control',
      'private endpoint https://example.invalid/internal',
    ]) {
      const f = fixture();
      f.observations.observations[0].analysisScope = value;
      refreshObservation(f);
      // Rejection and omission are both safe; successful output must not contain the input.
      let output: { json: string; csv: string };
      try {
        output = generateReleaseExport(f.dataset, f.binding);
      } catch (error) {
        expect(error).toBeInstanceOf(Error);
        continue;
      }
      expect(output.json).not.toContain(value);
      expect(output.csv).not.toContain(value);
    }
    const f = fixture();
    f.observations.observations[0].analysisScope = `token: ghp_${'A'.repeat(36)}`;
    refreshObservation(f);
    expect(() => generateReleaseExport(f.dataset, f.binding)).toThrow();
  });
});
