import { describe, expect, test } from 'bun:test';
import { createHash } from 'node:crypto';
import { canonicalJson, fingerprint } from './canonical';
import { packageSlug, versionSlug } from './ids';
import { validateDocument } from './validate';
import providers from '../../insights/schema/fixtures/valid/providers.json';
import documented from '../../insights/schema/fixtures/valid/documented-adobe-reader.json';
import documentedCandidate from '../../insights/schema/fixtures/valid/documented-coverage-candidate.json';
import badProviderId from '../../insights/schema/fixtures/invalid/bad-provider-id.json';
import duplicateAlias from '../../insights/schema/fixtures/invalid/duplicate-alias.json';

const copy = <T>(value: T): T => structuredClone(value);
const digest = createHash('sha256')
  .update('synthetic fixture bytes')
  .digest('hex');
const revision = 'b'.repeat(40);
const manifest = [{ path: 'patches/example.kt', sha256: digest }];
const closureFingerprint = fingerprint(manifest);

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

// Synthetic bindings and digests exercise the wire contract, not real verification.
const coverage = {
  documentType: 'app-coverage',
  schemaVersion: 1,
  packageName: 'com.example.app',
  sourceBindings: [
    {
      sourceRevision: revision,
      closureManifest: manifest,
      closureFingerprint,
      author: 'Fixture author',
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
        note: 'Synthetic release',
      },
    },
  ],
  coverage: [
    {
      id: 'cov-com-example-app-001',
      packageName: 'com.example.app',
      patchId: 'Example patch',
      metadataSha256: digest,
      bundleVersion: '1',
      channel: 'stable',
      sourceRevision: revision,
      closureFingerprint,
      optionPredicate: null as
        null | { key: string; value: boolean | string }[],
      appliesToVersions: 'all-declared',
      coverage: 'unknown',
      targetedCategories: [],
      verification: 'unknown',
      scopeNote: 'Synthetic example',
      mitigationClaimScope: 'Unknown',
      evidence: [],
      historicalAliases: [],
      author: 'Fixture author',
      scopeFingerprint: '',
      predecessor: null,
      supersededBy: null,
      promotedFrom: null,
    },
  ],
  carryForwards: [],
  decisions: [],
};

function refreshObservation<T extends { scopeFingerprint: string }>(
  observation: T,
) {
  const { scopeFingerprint: _previous, ...scope } = observation;
  observation.scopeFingerprint = fingerprint(scope);
}

function refreshCoverage(entry: (typeof coverage.coverage)[number]) {
  const {
    packageName,
    patchId,
    metadataSha256,
    bundleVersion,
    channel,
    sourceRevision,
    closureFingerprint: closure,
    optionPredicate,
    appliesToVersions,
    coverage: level,
    targetedCategories,
    verification,
    scopeNote,
    mitigationClaimScope,
    evidence,
  } = entry;
  entry.scopeFingerprint = fingerprint({
    packageName,
    patchId,
    metadataSha256,
    bundleVersion,
    channel,
    sourceRevision,
    closureFingerprint: closure,
    optionPredicate,
    appliesToVersions,
    coverage: level,
    targetedCategories,
    verification,
    scopeNote,
    mitigationClaimScope,
    evidence,
  });
}

refreshCoverage(coverage.coverage[0]);

function expectInvalid(value: unknown) {
  expect(() => validateDocument(value)).toThrow();
}

describe('insights contract fixtures', () => {
  test.each([
    ['provider registry', providers],
    ['documentation-only observation', documented],
    ['unresolved documentation-only coverage candidate', documentedCandidate],
    ['taxonomy', taxonomy],
    ['synthetic coverage', coverage],
  ])('accepts %s', (_name, value) => {
    expect(validateDocument(copy(value))).toEqual(value);
  });

  test('rejects an invalid provider ID fixture', () =>
    expectInvalid(badProviderId));
  test('rejects the duplicate alias fixture', () =>
    expectInvalid(duplicateAlias));

  test('rejects alias collisions within a namespace', () => {
    const value = copy(providers);
    value.providers.push({
      ...copy(value.providers[0]),
      id: 'other-provider',
      name: 'Other Provider',
    });
    expectInvalid(value);
  });

  test('rejects corporate relationships to missing providers', () => {
    const value = copy(providers);
    (value.providers[0].corporateRelationships as unknown[]).push({
      with: 'missing-provider',
      kind: 'affiliate',
      evidenceRef: copy(documented.observations[0].evidence[0]),
      asOf: '2026-10-21',
    });
    expectInvalid(value);
  });

  test('rejects extra fields and path traversal', () => {
    expectInvalid({ ...providers, unexpected: true });
    const value = copy(documented);
    value.observations[0].evidence[0].path = 'docs/../secret';
    expectInvalid(value);
  });

  // V1 has no predecessor schema; these are fail-closed reader and preservation
  // checks, not a claim that a migration from an earlier version exists.
  test('rejects unsupported versions instead of promoting them', () => {
    expectInvalid({ ...documented, schemaVersion: 2 });
    expectInvalid({ ...documented, schemaVersion: 0 });
    expectInvalid({ ...documented, schemaVersion: null });
  });

  test('rejects undocumented artifact claims and contradictory evidence', () => {
    const value = copy(documented);
    value.observations[0].presence = 'runtime-observed';
    refreshObservation(value.observations[0]);
    expectInvalid(value);
    const contradiction = copy(documented);
    contradiction.observations[0].evidence[0].kind = 'artifact-static';
    refreshObservation(contradiction.observations[0]);
    expectInvalid(contradiction);
    const unverified = copy(coverage);
    unverified.coverage[0].verification = 'application-tested';
    refreshCoverage(unverified.coverage[0]);
    expectInvalid(unverified);
  });

  test('requires document-local source and release bindings', () => {
    const missingSource = copy(coverage);
    missingSource.sourceBindings = [];
    expectInvalid(missingSource);
    const missingRelease = copy(coverage);
    missingRelease.releaseBindings = [];
    expectInvalid(missingRelease);
  });

  test('binds tested reports to the asset and claimed verification depth', () => {
    const hash = (text: string) =>
      createHash('sha256').update(text).digest('hex');
    const policy = copy(documented.observations[0].evidence[0]);
    const retention = {
      custodian: 'Fixture custodian',
      accessPolicyRef: policy,
      retentionPolicyRef: policy,
      retainedUntil: null,
    };
    const report = {
      type: 'patch-verification-report-digest',
      digest: hash('synthetic report'),
      inputArtifactDigest: hash('synthetic input'),
      metadataSha256: digest,
      bundleAssetSha256: digest,
      packageName: 'com.example.app',
      patchId: 'Example patch',
      optionPredicate: null,
      outputArtifactDigest: hash('synthetic output'),
      scope: 'Synthetic patch application only',
      retention,
      kind: 'patch-verification',
      verification: 'application-tested',
      asOf: '2026-01-01',
      note: 'Synthetic report; no real artifact was tested',
    };
    const value = copy(coverage);
    value.coverage[0].verification = 'application-tested';
    (value.coverage[0].evidence as unknown[]).push(report);
    refreshCoverage(value.coverage[0]);
    expect(validateDocument(value)).toEqual(value);

    const wrongAsset = copy(value);
    (
      wrongAsset.coverage[0].evidence as unknown as (typeof report)[]
    )[0].bundleAssetSha256 = hash('different synthetic bundle');
    refreshCoverage(wrongAsset.coverage[0]);
    expectInvalid(wrongAsset);
    const wrongDepth = copy(value);
    wrongDepth.coverage[0].verification = 'scoped-behavior-tested';
    refreshCoverage(wrongDepth.coverage[0]);
    expectInvalid(wrongDepth);
    const missingDepth = copy(value);
    delete (
      missingDepth.coverage[0].evidence as unknown as {
        verification?: string;
      }[]
    )[0].verification;
    refreshCoverage(missingDepth.coverage[0]);
    expectInvalid(missingDepth);
  });

  test('rejects artifact evidence for an unknown original identity and obvious credentials', () => {
    const value = copy(documented);
    value.observations[0].presence = 'unknown';
    const policy = copy(value.observations[0].evidence[0]);
    (value.observations[0].evidence as unknown[]).unshift({
      type: 'original-artifact-digest',
      digest,
      retention: {
        custodian: 'Fixture custodian',
        accessPolicyRef: policy,
        retentionPolicyRef: policy,
        retainedUntil: null,
      },
      kind: 'artifact-static',
      asOf: '2026-01-01',
      note: 'Synthetic digest',
    });
    refreshObservation(value.observations[0]);
    expectInvalid(value);
    const secret = copy(documented);
    secret.observations[0].evidence[0].note = `token: ${'ghp_'}${'A'.repeat(36)}`;
    refreshObservation(secret.observations[0]);
    expectInvalid(secret);
  });

  test('rejects reused numeric sequence IDs despite different padding', () => {
    const value = copy(documented);
    const reused = copy(value.observations[0]);
    reused.id = 'obs-com-adobe-reader-26.9.2.50367-0001';
    reused.recordedAt = '2026-11-28T00:00:00Z';
    refreshObservation(reused);
    value.observations.push(reused);
    expectInvalid(value);
  });

  test('compares fractional correction timestamps chronologically', () => {
    const value = copy(documented);
    const successor = copy(value.observations[0]);
    successor.id = 'obs-com-adobe-reader-26.9.2.50367-002';
    successor.recordedAt = '2026-11-27T00:00:00.5Z';
    (successor.supersedes as string[]).push(value.observations[0].id);
    refreshObservation(successor);
    value.observations.push(successor);
    expect(validateDocument(value)).toEqual(value);

    const earlierCorrection = copy(value);
    earlierCorrection.observations[0].recordedAt = '2026-11-27T00:00:00.5Z';
    earlierCorrection.observations[1].recordedAt = '2026-11-27T00:00:00Z';
    refreshObservation(earlierCorrection.observations[0]);
    refreshObservation(earlierCorrection.observations[1]);
    expectInvalid(earlierCorrection);
  });

  test('rejects tampered observation, coverage and source fingerprints', () => {
    const observation = copy(documented);
    observation.observations[0].analysisScope = 'Modified after fingerprinting';
    expectInvalid(observation);
    const claim = copy(coverage);
    claim.coverage[0].scopeNote = 'Modified after fingerprinting';
    expectInvalid(claim);
    const source = copy(coverage);
    source.sourceBindings[0].closureManifest[0].path = 'patches/other.kt';
    expectInvalid(source);
  });

  test('requires a content-derived decision ID', () => {
    const value = copy(documented);
    const content = {
      recordId: value.observations[0].id,
      scopeFingerprint: value.observations[0].scopeFingerprint,
      disposition: 'accepted',
      reviewer: 'Independent reviewer',
      decidedAt: '2026-11-29T00:00:00Z',
      previousDecision: null,
    };
    const decision = { id: fingerprint(content), ...content };
    (value.decisions as unknown[]).push(decision);
    expect(validateDocument(value)).toEqual(value);
    decision.disposition = 'rejected';
    expectInvalid(value);
  });

  test('requires evidence for a known version code', () => {
    const noEvidence = copy(documented);
    noEvidence.observations = [];
    expectInvalid(noEvidence);
  });

  test('documentation alone cannot establish tested candidate coverage', () => {
    for (const verification of [
      'application-tested',
      'scoped-behavior-tested',
    ]) {
      const value = copy(documentedCandidate);
      value.candidates[0].verification = verification;
      expectInvalid(value);
    }
  });

  test('rejects dangling corrections and reversed source line ranges', () => {
    const dangling = copy(documented);
    (dangling.observations[0].supersedes as string[]).push(
      'obs-com-adobe-reader-26.9.2.50367-999',
    );
    refreshObservation(dangling.observations[0]);
    expectInvalid(dangling);
    const reversed = copy(documented);
    reversed.observations[0].evidence[0].lines = { start: 17, end: 7 };
    refreshObservation(reversed.observations[0]);
    expectInvalid(reversed);
  });

  test('retains explicitly unresolved variant and split identity', () => {
    const value = copy(documented) as unknown as {
      observations: { artifact: unknown; scopeFingerprint: string }[];
    };
    value.observations[0].artifact = {
      packageName: 'com.adobe.reader',
      versionName: '26.9.2.50367',
      versionCode: 1932150367,
      variant: null,
      splitSet: [{ kind: 'base', name: null, sha256: null }],
      artifactDigest: null,
      signerDigest: null,
      unresolved: [
        '/artifactDigest',
        '/signerDigest',
        '/splitSet/0/sha256',
        '/variant',
      ],
    };
    refreshObservation(value.observations[0]);
    const result = validateDocument(value);
    expect(validateDocument(JSON.parse(canonicalJson(result)))).toEqual(result);
  });

  test('rejects unknown variant components presented as resolved and bad digests', () => {
    const value = copy(documented) as unknown as {
      observations: { artifact: unknown; scopeFingerprint: string }[];
    };
    value.observations[0].artifact = {
      packageName: 'com.adobe.reader',
      versionName: '26.9.2.50367',
      versionCode: null,
      variant: null,
      splitSet: null,
      artifactDigest: null,
      signerDigest: null,
      unresolved: [],
    };
    refreshObservation(value.observations[0]);
    expectInvalid(value);
    value.observations[0].artifact = {
      packageName: 'com.adobe.reader',
      versionName: '26.9.2.50367',
      versionCode: null,
      variant: null,
      splitSet: [{ kind: 'mystery', name: null, sha256: null }],
      artifactDigest: null,
      signerDigest: null,
      unresolved: [
        '/artifactDigest',
        '/signerDigest',
        '/variant',
        '/versionCode',
      ],
    };
    refreshObservation(value.observations[0]);
    expectInvalid(value);
    const invalidDigest = copy(coverage);
    invalidDigest.coverage[0].metadataSha256 = 'not-a-digest';
    expectInvalid(invalidDigest);
  });

  test('rejects empty, malformed, and duplicate-key option predicates', () => {
    for (const predicate of [
      [],
      [{ key: 'enabled', value: 12 }],
      [
        { key: 'enabled', value: true },
        { key: 'enabled', value: false },
      ],
    ]) {
      const value = copy(coverage);
      value.coverage[0].optionPredicate =
        predicate as (typeof value.coverage)[0]['optionPredicate'];
      refreshCoverage(value.coverage[0]);
      expectInvalid(value);
    }
  });

  test('rejects final line terminators in identifiers, paths, digests, and commits', () => {
    for (const suffix of ['\n', '\r', '\u2028', '\u2029']) {
      const id = copy(providers);
      id.providers[0].id += suffix;
      expectInvalid(id);
      const path = copy(documented);
      path.observations[0].evidence[0].path += suffix;
      expectInvalid(path);
      const commit = copy(documented);
      commit.observations[0].evidence[0].commit += suffix;
      expectInvalid(commit);
      const sha = copy(coverage);
      sha.coverage[0].metadataSha256 += suffix;
      expectInvalid(sha);
      const packageName = copy(documented);
      packageName.packageName += suffix;
      expectInvalid(packageName);
    }
  });

  test('rejects unbounded timestamps and invalid taxonomy membership', () => {
    const time = copy(documented);
    time.observations[0].recordedAt = `2026-11-27T00:00:00.${'1'.repeat(10000)}Z`;
    expectInvalid(time);
    const unknown = copy(taxonomy);
    unknown.categories[0].value = 'invented';
    unknown.categories.sort((a, b) =>
      a.value < b.value ? -1 : a.value > b.value ? 1 : 0,
    );
    expectInvalid(unknown);
    const duplicate = copy(taxonomy);
    duplicate.categories.splice(1, 0, {
      value: 'analytics',
      description: 'Different description',
    });
    expectInvalid(duplicate);
    const missing = copy(taxonomy);
    missing.categories.pop();
    expectInvalid(missing);
  });
});

describe('canonical JSON and version identity', () => {
  test('serializes deterministically with two-space indentation, LF and final newline', () => {
    const first = canonicalJson({ z: 1, a: { y: null, x: 'é' } });
    const second = canonicalJson({ a: { x: 'é', y: null }, z: 1 });
    expect(first).toBe(second);
    expect(first).toEndWith('\n');
    expect(first).not.toContain('\r');
    expect(first).toContain('  "');
    expect(JSON.parse(first)).toEqual({ z: 1, a: { y: null, x: 'é' } });
  });

  test('fingerprints RFC 8785 JCS bytes rather than storage JSON', () => {
    const sha = (text: string) =>
      createHash('sha256').update(text, 'utf8').digest('hex');
    expect(fingerprint({ b: 2, a: 1 })).toBe(sha('{"a":1,"b":2}'));
    expect(fingerprint({ '\ufb33': 1, '😀': 2 })).toBe(sha('{"😀":2,"דּ":1}'));
    // Build the RFC 8785 vector without String.raw: Bun's ASCII charset
    // transpilation rewrites non-ASCII characters to `\uXXXX` escapes, which
    // would leak into a raw template and change the hashed bytes.
    const euro = String.fromCharCode(0x20ac);
    const rfc8785Vector = `{"numbers":[333333333.3333333,1e+30,4.5,0.002,1e-27],"string":"${euro}$\\u000f\\nA\\"\\\\/"}`;
    expect(sha(rfc8785Vector)).toBe(
      'c00ee7630a6f4eb7c20bae246f7be1c9d5e051fa5d69bef076d46013475469e8',
    );
    expect(
      fingerprint({
        numbers: [333333333.3333333, 1e30, 4.5, 2e-3, 1e-27],
        string: '€$\u000f\nA"\\/',
      }),
    ).toBe(sha(rfc8785Vector));
    expect(fingerprint({ a: 1 })).not.toBe(sha(canonicalJson({ a: 1 })));
  });

  test('v1 round-trip preserves nulls, unknowns, evidence, and correction graph', () => {
    const value = copy(documented);
    const successor = copy(value.observations[0]);
    successor.id = 'obs-com-adobe-reader-26.9.2.50367-002';
    successor.presence = 'unknown';
    (successor.supersedes as string[]).push(value.observations[0].id);
    successor.recordedAt = '2026-11-28T00:00:00Z';
    refreshObservation(successor);
    value.observations.push(successor);
    const validated = validateDocument(value);
    const serialized = canonicalJson(validated);
    const roundTrip = validateDocument(JSON.parse(serialized));
    expect(roundTrip).toEqual(validated);
    expect(canonicalJson(roundTrip)).toBe(serialized);
  });

  test('derives distinct safe package and version slugs', () => {
    expect(packageSlug('com.Adobe_reader.app')).toBe('com-adobe-reader-app');
    expect(versionSlug('2.3.2 (beta)')).toBe('2.3.2-beta');
    expect(versionSlug('26.9.2.50367')).toBe('26.9.2.50367');
    expect(versionSlug('///')).toBe('unknown');
    expect(() => versionSlug('..')).toThrow();
    expect(() => packageSlug('---')).toThrow();
    expect(() => packageSlug('com.example.app\n')).toThrow();
  });
});
