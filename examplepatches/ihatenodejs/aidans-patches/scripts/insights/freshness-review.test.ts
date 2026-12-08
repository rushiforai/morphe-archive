import { afterEach, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import {
  chmodSync,
  mkdirSync,
  mkdtempSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fingerprint } from './canonical';
import type { Dataset } from './dataset';
import { coverageFingerprint, observationFingerprint } from './fingerprints';
import { analyzeFreshness } from './freshness';
import type {
  CarryForward,
  Coverage,
  CoverageDocument,
  InsightsDocument,
  ObservationsDocument,
} from './types';
import documented from '../../insights/schema/fixtures/valid/documented-adobe-reader.json';

const roots: string[] = [];
afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});

const observationPath = 'apps/com.adobe.reader/26.9.2.50367/observations.json';
const coveragePath = 'apps/com.adobe.reader/coverage.json';
const hash = (value: string) =>
  createHash('sha256').update(value).digest('hex');

function fixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-freshness-review-'));
  roots.push(root);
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
    if (result.error || result.status !== 0)
      throw new Error(result.error?.message ?? result.stderr);
    return result.stdout.trim();
  };
  const put = (path: string, content: string) => {
    const file = join(root, path);
    mkdirSync(dirname(file), { recursive: true });
    writeFileSync(file, content);
  };
  const save = (path: string, document: InsightsDocument) =>
    put(`insights/${path}`, JSON.stringify(document));
  const commit = (message: string) => {
    git('add', '-A');
    git('commit', '-qm', message);
    return git('rev-parse', 'HEAD');
  };
  const dataset = (documents: Array<[string, InsightsDocument]>) =>
    ({ documents: new Map(documents) }) as Dataset;
  const analyze = (
    baseRevision: string,
    headRevision: string,
    documents: Array<[string, InsightsDocument]>,
  ) =>
    analyzeFreshness({
      repositoryRoot: root,
      baseRevision,
      headRevision,
      dataset: dataset(documents),
    });

  git('init', '-q', '--object-format=sha1');
  git('config', 'core.filemode', 'true');
  for (const path of [
    'settings.gradle.kts',
    'gradle.properties',
    'gradlew',
    'patches/build.gradle.kts',
    'patches/src/main/patch.kt',
    'extensions/example/src/main/extension.java',
    'gradle/libs.versions.toml',
    'insights/registry/providers.json',
    'insights/registry/implementations.json',
    'insights/registry/taxonomy.json',
    'insights/methodology.md',
    'insights/schema/contract.schema.json',
  ])
    put(path, `fixture ${path}\n`);
  const metadata = '{"version":"1.0.0"}';
  put('patches-list.json', metadata);
  const sourceRevision = commit('source');
  const source = analyze(sourceRevision, sourceRevision, []).source!.base;
  const evidence = {
    type: 'git-commit' as const,
    commit: sourceRevision,
    kind: 'git-history' as const,
    asOf: '2026-01-01',
    note: 'Synthetic fixture, not authenticated evidence',
  };
  const observations = structuredClone(documented) as ObservationsDocument;
  observations.observations[0].evidence = [evidence];
  observations.observations[0].scopeFingerprint = observationFingerprint(
    observations.observations[0],
  );
  const record: Coverage = {
    id: 'cov-com-adobe-reader-001',
    packageName: 'com.adobe.reader',
    patchId: 'Example',
    metadataSha256: hash(metadata),
    bundleVersion: '1.0.0',
    channel: 'stable',
    sourceRevision,
    closureFingerprint: source.fingerprint,
    optionPredicate: null,
    appliesToVersions: ['26.9.2.50367'],
    coverage: 'unknown',
    targetedCategories: [],
    verification: 'unknown',
    scopeNote: 'Fixture scope',
    mitigationClaimScope: 'Unknown',
    evidence: [evidence],
    historicalAliases: [],
    author: 'Fixture author',
    scopeFingerprint: '',
    predecessor: null,
    supersededBy: null,
    promotedFrom: null,
  };
  record.scopeFingerprint = coverageFingerprint(record);
  const coverage: CoverageDocument = {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: record.packageName,
    sourceBindings: [
      {
        sourceRevision,
        closureManifest: source.manifest,
        closureFingerprint: source.fingerprint,
        author: record.author,
      },
    ],
    sourceDecisions: [],
    releaseBindings: [
      {
        channel: 'stable',
        bundleVersion: '1.0.0',
        sourceRevision,
        sourceTree: git('rev-parse', `${sourceRevision}^{tree}`),
        generatedRevision: sourceRevision,
        metadataSha256: record.metadataSha256,
        assetName: 'fixture.mpp',
        assetSha256: 'a'.repeat(64),
        releaseTag: 'v1.0.0',
        provenanceRef: evidence,
      },
    ],
    coverage: [record],
    carryForwards: [],
    decisions: [],
  };
  save(observationPath, observations);
  save(coveragePath, coverage);
  const base = commit('research');
  const documents = (): Array<[string, InsightsDocument]> => [
    [observationPath, observations],
    [coveragePath, coverage],
  ];
  return {
    root,
    git,
    put,
    save,
    commit,
    analyze,
    sourceRevision,
    source,
    observations,
    coverage,
    base,
    documents,
    evidence,
  };
}

describe('freshness review regressions', () => {
  test('reports deleted documents and records instead of silently dropping history', () => {
    const f = fixture();
    f.git('rm', `insights/${observationPath}`);
    f.coverage.coverage = [];
    f.save(coveragePath, f.coverage);
    const head = f.commit('remove history');
    const report = f.analyze(f.base, head, [[coveragePath, f.coverage]]);
    expect(report.observations).toContainEqual(
      expect.objectContaining({
        recordId: f.observations.observations[0].id,
        baseFingerprint: expect.any(String),
        headFingerprint: null,
      }),
    );
    expect(report.coverage).toContainEqual(
      expect.objectContaining({
        recordId: 'cov-com-adobe-reader-001',
        baseFingerprint: expect.any(String),
        headFingerprint: null,
      }),
    );
    expect(
      report.diagnostics
        .filter((d) => d.code === 'FRESHNESS_RECORD_REMOVED')
        .map((d) => d.path)
        .sort(),
    ).toEqual(
      [`insights/${coveragePath}`, `insights/${observationPath}`].sort(),
    );
  });

  for (const [kind, path, keys] of [
    ['observations', observationPath, ['observations', 'decisions']],
    [
      'coverage',
      coveragePath,
      [
        'sourceBindings',
        'sourceDecisions',
        'releaseBindings',
        'coverage',
        'carryForwards',
        'decisions',
      ],
    ],
  ] as const) {
    for (const key of keys) {
      for (const revision of ['base', 'head'] as const) {
        test(`diagnoses ${kind} missing ${key} at ${revision} without claiming removal`, () => {
          const f = fixture();
          const document =
            kind === 'observations' ? f.observations : f.coverage;
          f.put(
            `insights/${path}`,
            JSON.stringify({ ...document, [key]: undefined }),
          );
          const malformed = f.commit(`malformed ${kind}`);
          const report =
            revision === 'head'
              ? f.analyze(f.base, malformed, f.documents())
              : f.analyze(malformed, f.base, f.documents());
          expect(report.diagnostics).toContainEqual(
            expect.objectContaining({
              code: 'FRESHNESS_DATASET_INPUT',
              path: `insights/${path}`,
              message: expect.stringContaining(`${key} must be an array`),
            }),
          );
          expect(
            report.diagnostics.some(
              (d) =>
                d.code === 'FRESHNESS_RECORD_REMOVED' &&
                d.path === `insights/${path}`,
            ),
          ).toBe(false);
          const records =
            kind === 'observations' ? report.observations : report.coverage;
          const id =
            kind === 'observations'
              ? f.observations.observations[0].id
              : f.coverage.coverage[0].id;
          expect(records).toContainEqual(
            expect.objectContaining({
              recordId: id,
              baseFingerprint: revision === 'base' ? null : expect.any(String),
              headFingerprint: revision === 'head' ? null : expect.any(String),
            }),
          );
        });
      }
    }
  }

  test('does not claim records were removed when head JSON cannot be parsed', () => {
    const f = fixture();
    f.put(`insights/${observationPath}`, '{');
    const head = f.commit('invalid JSON');
    const report = f.analyze(f.base, head, f.documents());
    expect(report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'FRESHNESS_DATASET_INPUT',
        path: `insights/${observationPath}`,
      }),
    );
    expect(
      report.diagnostics.some(
        (d) =>
          d.code === 'FRESHNESS_RECORD_REMOVED' &&
          d.path === `insights/${observationPath}`,
      ),
    ).toBe(false);
  });

  test('missing required source fails closed while preserving explicit limitations', () => {
    const f = fixture();
    f.git('rm', 'settings.gradle.kts');
    const head = f.commit('remove build input');
    const report = f.analyze(f.base, head, f.documents());
    expect(report.source).toBeNull();
    expect(
      report.diagnostics.some((d) => d.code === 'FRESHNESS_SOURCE_INPUT'),
    ).toBe(true);
    expect(
      report.diagnostics.some((d) => d.code === 'FRESHNESS_CLOSURE_UNVERIFIED'),
    ).toBe(true);
    expect(
      report.diagnostics.some(
        (d) => d.code === 'FRESHNESS_AUTHENTICITY_UNVERIFIED',
      ),
    ).toBe(true);
  });

  test('keeps historical coverage bound to its original source after later patch edits', () => {
    const f = fixture();
    f.put('patches/src/main/patch.kt', 'later patch change\n');
    const head = f.commit('change patch');
    const report = f.analyze(f.base, head, f.documents());
    expect(report.source?.base.completeness).toBe('unverified');
    expect(report.source?.head.completeness).toBe('unverified');
    expect(report.source?.changes.map((change) => change.path)).toContain(
      'patches/src/main/patch.kt',
    );
    const entry = report.coverage.find(
      (item) => item.recordId === f.coverage.coverage[0].id,
    )!;
    expect(entry.baseFingerprint).toEqual(expect.any(String));
    expect(entry.headFingerprint).toBe(entry.baseFingerprint);
    expect(
      report.diagnostics.some(
        (d) => d.code === 'FRESHNESS_AUTHENTICITY_UNVERIFIED',
      ),
    ).toBe(true);
  });

  test('compares carry sources at their bound revisions, not the later request revisions', () => {
    const f = fixture();
    const content: Omit<CarryForward, 'id'> = {
      recordId: f.coverage.coverage[0].id,
      targetMetadataSha256: f.coverage.coverage[0].metadataSha256,
      targetSourceRevision: f.sourceRevision,
      targetClosureFingerprint: f.source.fingerprint,
      evidence: [f.evidence],
      rationale: 'No-impact fixture assertion',
      author: 'Fixture author',
    };
    const carry = { id: fingerprint(content), ...content };
    const decision = {
      recordId: `carry:${carry.id}`,
      scopeFingerprint: carry.id,
      disposition: 'accepted' as const,
      reviewer: 'Independent reviewer',
      decidedAt: '2026-01-01T00:00:00Z',
      previousDecision: null,
    };
    f.coverage.carryForwards.push(carry);
    f.coverage.decisions.push({ id: fingerprint(decision), ...decision });
    f.save(coveragePath, f.coverage);
    f.put('patches/src/main/patch.kt', 'later unrelated to bound source\n');
    const head = f.commit('carry and later source');
    const report = f.analyze(f.base, head, f.documents());
    const result = report.carryForwards.find((item) => item.id === carry.id)!;
    expect(result.status).toBe('blocked');
    expect(result.reason).toMatch(/completeness|provenance|trusted/i);
    expect(result.reason).not.toMatch(/does not match/i);
  });

  test('blocks a carry whose target revision and closure do not match', () => {
    const f = fixture();
    f.put('patches/src/main/patch.kt', 'changed target\n');
    const target = f.commit('target source');
    const content: Omit<CarryForward, 'id'> = {
      recordId: f.coverage.coverage[0].id,
      targetMetadataSha256: f.coverage.coverage[0].metadataSha256,
      targetSourceRevision: target,
      targetClosureFingerprint: f.source.fingerprint,
      evidence: [f.evidence, { ...f.evidence, commit: target }],
      rationale: 'Synthetic no-impact assertion',
      author: 'Fixture author',
    };
    const carry = { id: fingerprint(content), ...content };
    f.coverage.sourceBindings.push({
      sourceRevision: target,
      closureManifest: f.source.manifest,
      closureFingerprint: f.source.fingerprint,
      author: 'Fixture author',
    });
    const decision = {
      recordId: `carry:${carry.id}`,
      scopeFingerprint: carry.id,
      disposition: 'accepted' as const,
      reviewer: 'Independent reviewer',
      decidedAt: '2026-01-01T00:00:00Z',
      previousDecision: null,
    };
    f.coverage.decisions.push({ id: fingerprint(decision), ...decision });
    f.coverage.carryForwards.push(carry);
    f.save(coveragePath, f.coverage);
    const head = f.commit('add mismatched carry');
    const report = f.analyze(f.base, head, f.documents());
    expect(report.carryForwards).toContainEqual(
      expect.objectContaining({
        id: carry.id,
        status: 'blocked',
        reason: expect.stringMatching(/source|comparison|closure/i),
      }),
    );
    expect(
      report.diagnostics.some(
        (d) => d.code === 'FRESHNESS_CARRY_FORWARD_BLOCKED',
      ),
    ).toBe(true);
  });

  test('tracks legitimate source files under bin and diagnoses executable-mode-only input changes', () => {
    const f = fixture();
    f.put('patches/src/bin/feature.kt', 'first\n');
    const withBin = f.commit('add source in bin');
    f.put('patches/src/bin/feature.kt', 'second\n');
    chmodSync(join(f.root, 'gradlew'), 0o755);
    const head = f.commit('edit source and change mode');
    const report = f.analyze(withBin, head, f.documents());
    expect(report.source?.changes).toContainEqual({
      path: 'patches/src/bin/feature.kt',
      before: hash('first\n'),
      after: hash('second\n'),
    });
    expect(report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'FRESHNESS_SOURCE_MODE_CHANGE',
        path: 'gradlew',
      }),
    );
  });

  test('unrelated app edits do not change observation research inputs', () => {
    const f = fixture();
    f.put('patches/src/main/unrelated-app/feature.kt', 'unrelated app\n');
    const head = f.commit('unrelated app');
    const report = f.analyze(f.base, head, f.documents());
    const entry = report.observations.find(
      (item) => item.recordId === f.observations.observations[0].id,
    )!;
    expect(entry.baseFingerprint).toEqual(expect.any(String));
    expect(entry.headFingerprint).toBe(entry.baseFingerprint);
    expect(report.source?.changes.map((change) => change.path)).toContain(
      'patches/src/main/unrelated-app/feature.kt',
    );
    expect(
      report.diagnostics.some((d) => d.code === 'FRESHNESS_CLOSURE_UNVERIFIED'),
    ).toBe(true);
  });
});
