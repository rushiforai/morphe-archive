import { afterEach, describe, expect, test } from 'bun:test';
import { createHash } from 'node:crypto';
import { spawnSync } from 'node:child_process';
import { cpSync, mkdtempSync, mkdirSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { canonicalJson, fingerprint } from './canonical';
import { loadDataset } from './dataset';
import { generateReleaseExport } from './export';
import { analyzeFreshness } from './freshness';
import {
  coverageFingerprint,
  observationFingerprint,
  sourceManifestFingerprint,
} from './fingerprints';
import { validateDocument } from './validate';
import type {
  CoverageDocument,
  ObservationsDocument,
  ReviewDecision,
} from './types';
import documented from '../../insights/schema/fixtures/valid/documented-adobe-reader.json';
import providers from '../../insights/schema/fixtures/valid/providers.json';
import {
  evaluateRollout,
  rolloutBaselineDigest,
  rolloutEvidenceDigest,
  rolloutExceptionDigest,
  rolloutInputsDigest,
} from './rollout';
import type {
  RolloutBaseline,
  RolloutEvidence,
  RolloutException,
  RolloutInput,
  RolloutReview,
  RolloutScope,
  RolloutTarget,
} from './rollout';

// All identities, decisions and hashes here are invented for tests. They are not
// research, approvals, evidence of a release, or publication authorization.
const hash = (character: string) => character.repeat(64);
const scope = (versionName = '1', variant = 'a'): RolloutScope => ({
  packageName: 'com.example.synthetic',
  versionName,
  versionCode: 1,
  artifactSha256: hash(variant),
  splitSet: [{ kind: 'base', name: null, sha256: hash(variant) }],
});

function fixture() {
  const original = scope();
  const baseline: RolloutBaseline = { targets: [original], evidence: [] };
  const evidence: RolloutEvidence = {
    scope: original,
    researchDigest: hash('b'),
    evidenceSha256: hash('c'),
    author: 'Synthetic author',
  };
  const target: RolloutTarget = {
    scope: original,
    tier: 'current',
    researchDigest: evidence.researchDigest,
    evidence,
    review: null,
  };
  const baselineDigest = rolloutBaselineDigest(baseline);
  const inputsDigest = rolloutInputsDigest([target]);
  target.review = {
    scopeFingerprint: rolloutEvidenceDigest(evidence),
    baselineDigest,
    inputsDigest,
    reviewer: 'Independent synthetic reviewer',
    disposition: 'accepted',
  };
  const input: RolloutInput = {
    baseline,
    baselineDigest,
    targets: [target],
    inputsDigest,
    exceptions: [],
    asOf: '2026-11-27',
  };
  return { input, target, evidence };
}

function rebind(input: RolloutInput) {
  input.baselineDigest = rolloutBaselineDigest(input.baseline);
  input.inputsDigest = rolloutInputsDigest(input.targets);
  for (const target of input.targets) {
    if (target.review) {
      target.review.baselineDigest = input.baselineDigest;
      target.review.inputsDigest = input.inputsDigest;
    }
  }
}

function exception(
  input: RolloutInput,
  target: RolloutTarget,
): RolloutException {
  const review: RolloutReview = {
    scopeFingerprint: hash('0'),
    baselineDigest: input.baselineDigest,
    inputsDigest: input.inputsDigest,
    reviewer: 'Independent synthetic reviewer',
    disposition: 'accepted',
  };
  const item: RolloutException = {
    scope: structuredClone(target.scope),
    baselineDigest: input.baselineDigest,
    inputsDigest: input.inputsDigest,
    researchDigest: target.researchDigest,
    reason: 'Synthetic narrowly scoped unresolved target',
    expiresOn: '2026-12-01',
    author: 'Synthetic author',
    review,
  };
  review.scopeFingerprint = rolloutExceptionDigest(item);
  return item;
}

const errors = (input: RolloutInput) =>
  evaluateRollout(input).diagnostics.filter(
    (item) => item.severity === 'error',
  );
const codes = (input: RolloutInput) => errors(input).map((item) => item.code);

describe('synthetic staged rollout candidate', () => {
  test('accepts a fully bound independent review as a candidate, never as publication proof', () => {
    const { input } = fixture();
    const result = evaluateRollout(input);
    expect(result.status).toBe('pass');
    expect(result.authority).toBe('candidate-only');
    expect(result.publicationEligible).toBe(false);
    expect(errors(input)).toEqual([]);
  });

  test('rejects a stale review hash and self-approval', () => {
    const stale = fixture();
    stale.target.review!.scopeFingerprint = hash('d');
    expect(codes(stale.input)).toContain('ROLLOUT_REVIEW');
    const self = fixture();
    self.target.review!.reviewer = self.evidence.author;
    expect(codes(self.input)).toContain('ROLLOUT_REVIEW');
  });

  test('rejects copied evidence for a distinct version even with a freshly computed review', () => {
    const { input, target } = fixture();
    const copied = structuredClone(target);
    copied.scope = scope('2', 'd');
    copied.evidence!.scope = structuredClone(copied.scope);
    input.targets.push(copied);
    rebind(input);
    copied.review!.scopeFingerprint = rolloutEvidenceDigest(copied.evidence!);
    expect(codes(input)).toContain('ROLLOUT_COPIED_EVIDENCE');
  });

  test('treats distinct artifacts for one version as distinct targets', () => {
    const { input, target } = fixture();
    const second = structuredClone(target);
    second.scope = scope('1', 'd');
    second.evidence!.scope = structuredClone(second.scope);
    second.evidence!.evidenceSha256 = hash('e');
    second.evidence!.researchDigest = hash('f');
    second.researchDigest = hash('f');
    input.baseline.targets.push(structuredClone(second.scope));
    input.targets.push(second);
    rebind(input);
    second.review!.scopeFingerprint = rolloutEvidenceDigest(second.evidence!);
    expect(errors(input)).toEqual([]);
    expect(evaluateRollout(input).status).toBe('pass');
    second.evidence!.scope = structuredClone(target.scope);
    second.review!.scopeFingerprint = rolloutEvidenceDigest(second.evidence!);
    expect(codes(input)).toContain('ROLLOUT_EVIDENCE');
  });

  test('allows only independently reviewed, exact and unexpired exceptions', () => {
    const { input, target } = fixture();
    target.evidence = null;
    target.review = null;
    const item = exception(input, target);
    input.exceptions.push(item);
    const result = evaluateRollout(input);
    expect(result.status).toBe('pass');
    expect(result.authority).toBe('candidate-only');
    expect(result.publicationEligible).toBe(false);
    expect(result.diagnostics).toEqual([
      {
        code: 'ROLLOUT_EXCEPTION',
        severity: 'warning',
        scope: target.scope,
        message:
          'Candidate exception covers unresolved missing evidence and review; expires 2026-12-01.',
      },
    ]);
    item.expiresOn = '2026-11-26';
    item.review.scopeFingerprint = rolloutExceptionDigest(item);
    expect(codes(input)).toContain('ROLLOUT_EXCEPTION');
    expect(codes(input)).toContain('ROLLOUT_EVIDENCE');
    expect(
      evaluateRollout(input).diagnostics.some(
        (diagnostic) =>
          diagnostic.code === 'ROLLOUT_EXCEPTION' &&
          diagnostic.severity === 'warning',
      ),
    ).toBe(false);
    item.expiresOn = '2026-12-01';
    item.scope.packageName = '*';
    item.review.scopeFingerprint = rolloutExceptionDigest(item);
    expect(codes(input)).toContain('ROLLOUT_EXCEPTION');
  });

  test('reports each excepted gap deterministically with its exact scope and expiry', () => {
    const { input, target } = fixture();
    target.evidence = null;
    target.review = null;
    const second = structuredClone(target);
    second.scope = scope('2', 'd');
    input.targets.push(second);
    rebind(input);
    const firstException = exception(input, target);
    firstException.expiresOn = input.asOf;
    firstException.review.scopeFingerprint =
      rolloutExceptionDigest(firstException);
    input.exceptions.push(firstException, exception(input, second));
    const result = evaluateRollout(input);
    expect(result.status).toBe('pass');
    expect(result.diagnostics).toHaveLength(2);
    expect(result.diagnostics).toContainEqual({
      code: 'ROLLOUT_EXCEPTION',
      severity: 'warning',
      scope: target.scope,
      message:
        'Candidate exception covers unresolved missing evidence and review; expires 2026-11-27.',
    });
    expect(result.diagnostics).toContainEqual({
      code: 'ROLLOUT_EXCEPTION',
      severity: 'warning',
      scope: second.scope,
      message:
        'Candidate exception covers unresolved missing evidence and review; expires 2026-12-01.',
    });
    input.targets.reverse();
    input.exceptions.reverse();
    expect(evaluateRollout(input)).toEqual(result);
  });

  test('baseline and input digests cannot be regenerated without review', () => {
    const { input, target } = fixture();
    input.baseline.targets.push(scope('2', 'd'));
    input.baselineDigest = rolloutBaselineDigest(input.baseline);
    expect(codes(input)).toContain('ROLLOUT_REVIEW');
    target.review!.baselineDigest = input.baselineDigest;
    target.tier = 'historical';
    input.inputsDigest = rolloutInputsDigest(input.targets);
    expect(codes(input)).toContain('ROLLOUT_REVIEW');
  });

  test('historical baseline gaps warn, but a new target is enforced', () => {
    const { input, target } = fixture();
    target.tier = 'historical';
    target.evidence = null;
    target.review = null;
    rebind(input);
    const historical = evaluateRollout(input);
    expect(historical.status).toBe('pass');
    expect(
      historical.diagnostics.some((item) => item.severity === 'warning'),
    ).toBe(true);
    target.scope = scope('2', 'd');
    rebind(input);
    expect(evaluateRollout(input).status).toBe('fail');
  });

  test('retains removed-target evidence history and rejects reuse on a new target', () => {
    const { input, target, evidence } = fixture();
    input.baseline.evidence.push({
      scope: structuredClone(target.scope),
      evidenceSha256: evidence.evidenceSha256,
    });
    target.scope = scope('2', 'd');
    evidence.scope = structuredClone(target.scope);
    rebind(input);
    target.review!.scopeFingerprint = rolloutEvidenceDigest(evidence);
    expect(codes(input)).toContain('ROLLOUT_COPIED_EVIDENCE');
    input.baseline.targets = [];
    rebind(input);
    const diagnostics = codes(input);
    expect(diagnostics).toContain('ROLLOUT_COPIED_EVIDENCE');
    expect(diagnostics).not.toContain('ROLLOUT_BASELINE');
  });

  test('reports conflicting copied evidence independently of target order', () => {
    const { input, target } = fixture();
    const second = structuredClone(target);
    second.scope = scope('2', 'd');
    second.evidence!.scope = structuredClone(second.scope);
    const third = structuredClone(target);
    third.scope = scope('3', 'e');
    third.evidence!.scope = structuredClone(third.scope);
    input.targets.push(second, third);
    rebind(input);
    second.review!.scopeFingerprint = rolloutEvidenceDigest(second.evidence!);
    third.review!.scopeFingerprint = rolloutEvidenceDigest(third.evidence!);
    const first = evaluateRollout(input);
    expect(
      first.diagnostics.some((item) => item.code === 'ROLLOUT_COPIED_EVIDENCE'),
    ).toBe(true);
    input.targets.reverse();
    expect(evaluateRollout(input)).toEqual(first);
  });

  test('rejects a malformed exception scope without throwing', () => {
    const { input, target } = fixture();
    target.evidence = null;
    target.review = null;
    const item = exception(input, target);
    item.scope = null as unknown as RolloutScope;
    input.exceptions.push(item);
    expect(codes(input)).toContain('ROLLOUT_EXCEPTION');
    expect(evaluateRollout(input).status).toBe('fail');
  });

  test('reports conflicting historical evidence and duplicate payloads independently of input order', () => {
    const { input, target } = fixture();
    input.baseline.evidence = [
      { scope: scope('2', 'd'), evidenceSha256: hash('c') },
      { scope: scope('3', 'e'), evidenceSha256: hash('c') },
    ];
    const duplicate = structuredClone(target);
    duplicate.researchDigest = hash('f');
    duplicate.evidence!.researchDigest = hash('f');
    duplicate.evidence!.evidenceSha256 = hash('f');
    duplicate.review!.scopeFingerprint = rolloutEvidenceDigest(
      duplicate.evidence!,
    );
    input.targets.push(duplicate);
    rebind(input);
    const first = evaluateRollout(input);
    expect(
      first.diagnostics.some((item) => item.code === 'ROLLOUT_DUPLICATE'),
    ).toBe(true);
    expect(
      first.diagnostics.some((item) => item.code === 'ROLLOUT_COPIED_EVIDENCE'),
    ).toBe(true);
    input.baseline.evidence.reverse();
    input.targets.reverse();
    expect(evaluateRollout(input)).toEqual(first);
  });

  test('rejects unknown and missing fields throughout candidate objects', () => {
    const cases: Array<{
      code: string;
      select: (value: {
        input: RolloutInput;
        target: RolloutTarget;
        evidence: RolloutEvidence;
      }) => object;
      required: string;
    }> = [
      { code: 'ROLLOUT_INPUT', select: ({ input }) => input, required: 'asOf' },
      {
        code: 'ROLLOUT_INPUT',
        select: ({ input }) => input.baseline,
        required: 'evidence',
      },
      {
        code: 'ROLLOUT_SCOPE',
        select: ({ target }) => target.scope,
        required: 'artifactSha256',
      },
      {
        code: 'ROLLOUT_INPUT',
        select: ({ target }) => target,
        required: 'tier',
      },
      {
        code: 'ROLLOUT_EVIDENCE',
        select: ({ evidence }) => evidence,
        required: 'author',
      },
      {
        code: 'ROLLOUT_REVIEW',
        select: ({ target }) => target.review!,
        required: 'reviewer',
      },
    ];
    for (const { code, select, required } of cases) {
      for (const mutation of ['extra', 'missing'] as const) {
        const candidate = fixture();
        const value = select(candidate) as Record<string, unknown>;
        if (mutation === 'extra') value.unexpected = 'synthetic';
        else delete value[required];
        expect(codes(candidate.input)).toContain(code);
        expect(evaluateRollout(candidate.input).status).toBe('fail');
      }
    }
    for (const mutation of ['extra', 'missing'] as const) {
      const { input, target } = fixture();
      target.evidence = null;
      target.review = null;
      const item = exception(input, target);
      if (mutation === 'extra')
        (item as unknown as Record<string, unknown>).unexpected = true;
      else delete (item as unknown as Record<string, unknown>).reason;
      input.exceptions.push(item);
      expect(codes(input)).toContain('ROLLOUT_EXCEPTION');
    }
  });

  test('returns deterministic errors for cyclic exception scopes and cyclic top-level inputs', () => {
    const first = fixture();
    first.target.evidence = null;
    first.target.review = null;
    const item = exception(first.input, first.target);
    (item.scope as unknown as Record<string, unknown>).cycle = item.scope;
    first.input.exceptions.push(item);
    const cyclicException = evaluateRollout(first.input);
    expect(cyclicException.status).toBe('fail');
    expect(
      cyclicException.diagnostics.some(
        (entry) => entry.code === 'ROLLOUT_INPUT',
      ),
    ).toBe(true);
    expect(evaluateRollout(first.input)).toEqual(cyclicException);
    const second = fixture();
    (second.input as unknown as Record<string, unknown>).cycle = second.input;
    const cyclicInput = evaluateRollout(second.input);
    expect(cyclicInput.status).toBe('fail');
    expect(
      cyclicInput.diagnostics.some((entry) => entry.code === 'ROLLOUT_INPUT'),
    ).toBe(true);
    expect(evaluateRollout(second.input)).toEqual(cyclicInput);
  });
});

const roots: string[] = [];
afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});
const sha256 = (value: string | Uint8Array) =>
  createHash('sha256').update(value).digest('hex');
const entries = (values: string[]) =>
  values.sort().map((value) => ({ value, description: value }));
function put(root: string, path: string, value: unknown) {
  const file = join(root, path);
  mkdirSync(dirname(file), { recursive: true });
  writeFileSync(file, canonicalJson(value));
}
function syntheticRoot() {
  const root = mkdtempSync(join(tmpdir(), 'insights-rollout-synthetic-'));
  roots.push(root);
  put(root, 'registry/providers.json', providers);
  put(root, 'registry/implementations.json', {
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
  put(root, 'registry/taxonomy.json', {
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
  return root;
}
function review(recordId: string, scopeFingerprint: string): ReviewDecision {
  const event = {
    recordId,
    scopeFingerprint,
    disposition: 'accepted' as const,
    reviewer: 'Independent synthetic reviewer',
    decidedAt: '2026-11-29T00:00:00Z',
    previousDecision: null,
  };
  return { id: fingerprint(event), ...event };
}
const observationPath = 'apps/com.adobe.reader/26.9.2.50367/observations.json';
const coveragePath = 'apps/com.adobe.reader/coverage.json';
function releaseFixture() {
  const root = syntheticRoot();
  const metadata = {
    version: '1.0.0',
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
  };
  const metadataBytes = new TextEncoder().encode(JSON.stringify(metadata));
  const revision = 'b'.repeat(40);
  const manifest = [{ path: 'patches/synthetic.kt', sha256: hash('c') }];
  const closureFingerprint = sourceManifestFingerprint(manifest);
  const release = {
    channel: 'stable' as const,
    bundleVersion: metadata.version,
    sourceRevision: revision,
    sourceTree: revision,
    generatedRevision: revision,
    metadataSha256: sha256(metadataBytes),
    assetName: 'synthetic.mpp',
    assetSha256: hash('d'),
    releaseTag: 'v1.0.0',
    provenanceRef: {
      type: 'git-commit' as const,
      commit: revision,
      kind: 'git-history' as const,
      asOf: '2026-01-01',
      note: 'Synthetic test only',
    },
  };
  const claim: CoverageDocument['coverage'][number] = {
    id: 'cov-com-adobe-reader-001',
    packageName: 'com.adobe.reader',
    patchId: 'Synthetic patch',
    metadataSha256: release.metadataSha256,
    bundleVersion: release.bundleVersion,
    channel: release.channel,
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
    scopeFingerprint: hash('0'),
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
  observations.decisions = [
    review(
      observations.observations[0].id,
      observations.observations[0].scopeFingerprint,
    ),
  ];
  put(root, observationPath, observations);
  put(root, coveragePath, coverage);
  return {
    root,
    metadataBytes,
    release,
    observations,
    coverage,
    datasetRevision: revision,
  };
}

describe('synthetic release projection', () => {
  test('produces deterministic JSON and CSV bytes and independent digests, without publication authority', () => {
    const fixture = releaseFixture();
    const dataset = loadDataset(fixture.root);
    const options = {
      metadataBytes: fixture.metadataBytes,
      channel: 'stable' as const,
      datasetRevision: fixture.datasetRevision,
      release: fixture.release,
    };
    const first = generateReleaseExport(dataset, options);
    expect(generateReleaseExport(dataset, options)).toEqual(first);
    expect(first.jsonSha256).toBe(sha256(first.json));
    expect(first.csvSha256).toBe(sha256(first.csv));
    expect(first.publicationEligible).toBe(false);
    const json = JSON.parse(first.json);
    expect(json.publicationEligible).toBe(false);
    expect(json.authentication).toBe('caller-supplied-unverified');
    expect(json.channel).toBe('stable');
    expect(json.denominators.observationClaims).toBe(1);
    expect(json.denominators.coverageClaims).toBe(1);
    expect(json.observations[0].id).toBe(
      fixture.observations.observations[0].id,
    );
    expect(json.coverage[0].id).toBe(fixture.coverage.coverage[0].id);
    expect(() =>
      generateReleaseExport(dataset, { ...options, channel: 'dev' }),
    ).toThrow();
    expect(() =>
      generateReleaseExport(dataset, {
        ...options,
        metadataBytes: new TextEncoder().encode('{}'),
      }),
    ).toThrow();
  });

  test('resolves accepted correction chains and leaves pending successors out', () => {
    const fixture = releaseFixture();
    const first = fixture.observations.observations[0];
    const accepted = structuredClone(first);
    accepted.id = accepted.id.replace(/001$/, '002');
    accepted.supersedes = [first.id];
    accepted.recordedAt = '2026-11-28T00:00:00Z';
    accepted.scopeFingerprint = observationFingerprint(accepted);
    const pending = structuredClone(accepted);
    pending.id = pending.id.replace(/002$/, '003');
    pending.supersedes = [accepted.id];
    pending.scopeFingerprint = observationFingerprint(pending);
    fixture.observations.observations.push(accepted, pending);
    fixture.observations.decisions.push(
      review(accepted.id, accepted.scopeFingerprint),
    );
    fixture.observations.decisions.sort((a, b) => a.id.localeCompare(b.id));
    put(fixture.root, observationPath, fixture.observations);
    const result = generateReleaseExport(loadDataset(fixture.root), {
      metadataBytes: fixture.metadataBytes,
      channel: 'stable',
      datasetRevision: fixture.datasetRevision,
      release: fixture.release,
    });
    expect(
      JSON.parse(result.json).observations.map(
        (item: { id: string }) => item.id,
      ),
    ).toEqual([accepted.id]);
  });

  test('rejects patch-verification evidence as original-app observations and unsafe public text', () => {
    const fixture = releaseFixture();
    const doc = structuredClone(fixture.observations);
    const retention = {
      custodian: 'Synthetic custodian',
      accessPolicyRef: documented.observations[0].evidence[0],
      retentionPolicyRef: documented.observations[0].evidence[0],
      retainedUntil: null,
    };
    (doc.observations[0].evidence as unknown[]) = [
      {
        type: 'patch-verification-report-digest',
        digest: hash('a'),
        inputArtifactDigest: hash('b'),
        outputArtifactDigest: hash('c'),
        metadataSha256: fixture.release.metadataSha256,
        bundleAssetSha256: fixture.release.assetSha256,
        packageName: 'com.adobe.reader',
        patchId: 'Synthetic patch',
        optionPredicate: null,
        scope: 'Synthetic patch output only',
        retention,
        kind: 'patch-verification',
        verification: 'application-tested',
        asOf: '2026-01-01',
        note: 'Synthetic fixture',
      },
    ];
    doc.observations[0].scopeFingerprint = observationFingerprint(
      doc.observations[0],
    );
    expect(() => validateDocument(doc)).toThrow();
    const unsafe = structuredClone(fixture.observations);
    unsafe.observations[0].analysisScope = `token: ${'ghp_'}${'A'.repeat(36)}`;
    unsafe.observations[0].scopeFingerprint = observationFingerprint(
      unsafe.observations[0],
    );
    unsafe.decisions = [
      review(
        unsafe.observations[0].id,
        unsafe.observations[0].scopeFingerprint,
      ),
    ];
    put(fixture.root, observationPath, unsafe);
    expect(() =>
      generateReleaseExport(loadDataset(fixture.root), {
        metadataBytes: fixture.metadataBytes,
        channel: 'stable',
        datasetRevision: fixture.datasetRevision,
        release: fixture.release,
      }),
    ).toThrow();
  });
});

describe('synthetic Git-backed freshness', () => {
  test('keeps observations stable for patch-only changes and detects shared edits and source deletion', () => {
    const seed = syntheticRoot();
    const repositoryRoot = mkdtempSync(
      join(tmpdir(), 'insights-freshness-synthetic-'),
    );
    roots.push(repositoryRoot);
    cpSync(seed, join(repositoryRoot, 'insights'), { recursive: true });
    const git = (...args: string[]) => {
      const result = spawnSync('git', args, {
        cwd: repositoryRoot,
        encoding: 'utf8',
        env: {
          ...process.env,
          GIT_CONFIG_NOSYSTEM: '1',
          GIT_CONFIG_GLOBAL: '/dev/null',
          GIT_AUTHOR_NAME: 'Synthetic',
          GIT_AUTHOR_EMAIL: 'fixture@example.invalid',
          GIT_COMMITTER_NAME: 'Synthetic',
          GIT_COMMITTER_EMAIL: 'fixture@example.invalid',
        },
      });
      if (result.status !== 0) throw new Error(result.stderr);
      return result.stdout.trim();
    };
    const file = (path: string, content: string) => {
      mkdirSync(dirname(join(repositoryRoot, path)), { recursive: true });
      writeFileSync(join(repositoryRoot, path), content);
    };
    git('init', '-q', '--object-format=sha1');
    file('docs/synthetic.md', 'Synthetic immutable documentation');
    git('add', 'docs/synthetic.md');
    git('commit', '-qm', 'synthetic evidence');
    const evidenceRevision = git('rev-parse', 'HEAD');
    const doc = structuredClone(documented) as ObservationsDocument;
    doc.observations[0].evidence = [
      {
        type: 'docs-path',
        path: 'docs/synthetic.md',
        commit: evidenceRevision,
        lines: null,
        kind: 'documented-source',
        asOf: '2026-01-01',
        note: 'Synthetic fixture only',
      },
    ];
    doc.observations[0].scopeFingerprint = observationFingerprint(
      doc.observations[0],
    );
    doc.decisions = [
      review(doc.observations[0].id, doc.observations[0].scopeFingerprint),
    ];
    put(join(repositoryRoot, 'insights'), observationPath, doc);
    for (const path of [
      'settings.gradle.kts',
      'gradle.properties',
      'gradlew',
      'patches/build.gradle.kts',
      'patches/src/app.kt',
      'patches/src/stable.kt',
      'extensions/shared.kt',
      'gradle/lockfile',
      'insights/methodology.md',
      'insights/schema/contract.schema.json',
    ])
      file(path, `synthetic ${path}`);
    git('add', '.');
    git('commit', '-qm', 'synthetic base');
    const baseRevision = git('rev-parse', 'HEAD');
    file('patches/src/app.kt', 'synthetic changed patch');
    file('extensions/shared.kt', 'synthetic changed shared dependency');
    git('add', 'patches/src/app.kt', 'extensions/shared.kt');
    git('commit', '-qm', 'synthetic source changes');
    const headRevision = git('rev-parse', 'HEAD');
    const dataset = loadDataset(join(repositoryRoot, 'insights'));
    const result = analyzeFreshness({
      dataset,
      repositoryRoot,
      baseRevision,
      headRevision,
    });
    expect(result.observations).toHaveLength(1);
    expect(result.observations[0].baseFingerprint).not.toBeNull();
    expect(result.observations[0].headFingerprint).toBe(
      result.observations[0].baseFingerprint,
    );
    expect(result.source!.changes.map((change) => change.path)).toEqual([
      'extensions/shared.kt',
      'patches/src/app.kt',
    ]);
    expect(result.source!.base.fingerprint).not.toBe(
      result.source!.head.fingerprint,
    );
    git('rm', 'patches/src/app.kt');
    git('commit', '-qm', 'synthetic source deletion');
    const deleted = analyzeFreshness({
      dataset,
      repositoryRoot,
      baseRevision,
      headRevision: git('rev-parse', 'HEAD'),
    });
    expect(deleted.source!.changes).toContainEqual({
      path: 'patches/src/app.kt',
      before: sha256('synthetic patches/src/app.kt'),
      after: null,
    });
    git('rm', 'settings.gradle.kts');
    git('commit', '-qm', 'synthetic required input deletion');
    const incomplete = analyzeFreshness({
      dataset,
      repositoryRoot,
      baseRevision,
      headRevision: git('rev-parse', 'HEAD'),
    });
    expect(incomplete.source).toBeNull();
    expect(
      incomplete.diagnostics.some(
        (item) => item.code === 'FRESHNESS_SOURCE_INPUT',
      ),
    ).toBe(true);
  });
});
