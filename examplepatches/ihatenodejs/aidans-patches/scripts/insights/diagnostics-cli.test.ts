import { afterEach, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import {
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { canonicalJson } from './canonical';
import {
  rolloutBaselineDigest,
  rolloutEvidenceDigest,
  rolloutInputsDigest,
} from './rollout';
import type { RolloutInput, RolloutTarget } from './rollout';

const cli = fileURLToPath(new URL('./cli.ts', import.meta.url));
const roots: string[] = [];
const hash = (value: string | Uint8Array) =>
  createHash('sha256').update(value).digest('hex');
const entries = (values: string[]) =>
  values.sort().map((value) => ({ value, description: value }));
afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});

// Only invented identities and registry data are used. No research records or credentials are created.
function fixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-diagnostics-'));
  const home = mkdtempSync(join(tmpdir(), 'insights-diagnostics-home-'));
  roots.push(root, home);
  const put = (path: string, value: unknown) => {
    const full = join(root, path);
    mkdirSync(dirname(full), { recursive: true });
    writeFileSync(
      full,
      typeof value === 'string' ? value : canonicalJson(value),
    );
    return full;
  };
  const dataset = join(root, 'dataset');
  put('dataset/registry/providers.json', {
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
  put('dataset/registry/implementations.json', {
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
  put('dataset/registry/taxonomy.json', {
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
  const metadata = put('metadata.json', {
    version: '1.0.0',
    patches: [
      {
        name: 'Synthetic patch',
        category: 'Privacy',
        options: [],
        compatiblePackages: [
          {
            packageName: 'com.example.synthetic',
            targets: [{ version: '1', versionCodes: null }],
          },
        ],
      },
    ],
  });
  const env = {
    PATH: process.env.PATH ?? '',
    HOME: home,
    XDG_CACHE_HOME: join(home, 'cache'),
    BUN_INSTALL_CACHE_DIR: join(home, 'cache', 'bun'),
    GIT_CONFIG_NOSYSTEM: '1',
    GIT_CONFIG_GLOBAL: '/dev/null',
    GIT_AUTHOR_NAME: 'Synthetic',
    GIT_AUTHOR_EMAIL: 'fixture@example.invalid',
    GIT_COMMITTER_NAME: 'Synthetic',
    GIT_COMMITTER_EMAIL: 'fixture@example.invalid',
    HTTP_PROXY: 'http://127.0.0.1:1',
    HTTPS_PROXY: 'http://127.0.0.1:1',
    ALL_PROXY: 'http://127.0.0.1:1',
    NO_PROXY: '',
  };
  const run = (...args: string[]) =>
    spawnSync(process.execPath, [cli, ...args], {
      cwd: root,
      encoding: 'utf8',
      timeout: 10_000,
      env,
    });
  const git = (...args: string[]) => {
    const result = spawnSync('git', args, {
      cwd: root,
      encoding: 'utf8',
      timeout: 10_000,
      env,
    });
    if (result.status !== 0)
      throw new Error(result.stderr || `git failed: ${result.error}`);
    return result.stdout.trim();
  };
  return { root, dataset, metadata, put, run, git };
}

function snapshot(root: string): Record<string, string> {
  const files: Record<string, string> = {};
  const visit = (dir: string, prefix = '') => {
    for (const entry of readdirSync(dir, { withFileTypes: true })) {
      if (!prefix && entry.name === '.git') continue;
      const relative = prefix ? `${prefix}/${entry.name}` : entry.name;
      const full = join(dir, entry.name);
      if (entry.isDirectory()) visit(full, relative);
      else files[relative] = hash(readFileSync(full));
    }
  };
  visit(root);
  return files;
}

function candidate(): RolloutInput {
  const scope = {
    packageName: 'com.example.synthetic',
    versionName: '1',
    versionCode: 1,
    artifactSha256: 'a'.repeat(64),
    splitSet: [{ kind: 'base' as const, name: null, sha256: 'a'.repeat(64) }],
  };
  const baseline = { targets: [scope], evidence: [] };
  const evidence = {
    scope,
    researchDigest: 'b'.repeat(64),
    evidenceSha256: 'c'.repeat(64),
    author: 'Synthetic author',
  };
  const target: RolloutTarget = {
    scope,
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
  return {
    baseline,
    baselineDigest,
    inputsDigest,
    targets: [target],
    exceptions: [],
    asOf: '2026-11-27',
  };
}

describe('diagnostic CLI advisory inputs', () => {
  test('help distinguishes result and error streams', () => {
    const f = fixture();
    const result = f.run('check', '--help');
    expect(result.status).toBe(0);
    expect(result.stdout).toContain('Results and help go to stdout');
    expect(result.stdout).toContain('stderr');
    expect(result.stderr).toBe('');
  });

  test('rejects malformed rollout JSON without writing project files', () => {
    const f = fixture();
    const policy = f.put('policy.json', '{invalid');
    const before = snapshot(f.root);
    const result = f.run(
      'check',
      '--metadata',
      f.metadata,
      '--dataset',
      f.dataset,
      '--rollout-input',
      policy,
    );
    expect(result.status).not.toBe(0);
    expect(result.stdout).toBe('');
    expect(result.stderr).toMatch(/rollout/i);
    expect(snapshot(f.root)).toEqual(before);
  });

  test('candidate pass never overrides blocking INS014; stale inputs fail advisory assessment', () => {
    const f = fixture();
    const input = candidate();
    const policy = f.put('policy.json', input);
    const before = snapshot(f.root);
    for (const command of ['check', 'status', 'generate']) {
      const result = f.run(
        command,
        '--metadata',
        f.metadata,
        '--dataset',
        f.dataset,
        '--rollout-input',
        policy,
        ...(command === 'generate' ? ['--channel', 'stable'] : []),
      );
      expect(result.status).not.toBe(0);
      expect(result.stderr).toBe('');
      const output = JSON.parse(result.stdout);
      expect(output).toMatchObject({
        countsScope: 'research-report-only',
        status: 'fail',
      });
      expect(output.errors).toBe(
        output.report.diagnostics.filter(
          (item: { severity: string }) => item.severity === 'error',
        ).length,
      );
      expect(output.warnings).toBe(
        output.report.diagnostics.filter(
          (item: { severity: string }) => item.severity === 'warning',
        ).length,
      );
      expect(output.rollout.summary).toEqual({
        errors: 0,
        warnings: output.rollout.diagnostics.length,
      });
      expect(output.rollout).toMatchObject({
        status: 'pass',
        authority: 'candidate-only',
        publicationEligible: false,
      });
      expect(output.report.diagnostics).toContainEqual(
        expect.objectContaining({ code: 'INS014', severity: 'error' }),
      );
    }
    expect(snapshot(f.root)).toEqual(before);
    input.inputsDigest = 'd'.repeat(64);
    f.put('policy.json', input);
    const staleBefore = snapshot(f.root);
    const stale = f.run(
      'check',
      '--metadata',
      f.metadata,
      '--dataset',
      f.dataset,
      '--rollout-input',
      policy,
    );
    expect(stale.status).not.toBe(0);
    const output = JSON.parse(stale.stdout);
    expect(output.rollout).toMatchObject({
      status: 'fail',
      authority: 'candidate-only',
      publicationEligible: false,
    });
    expect(output.status).toBe('fail');
    expect(output.rollout.summary.errors).toBe(
      output.rollout.diagnostics.filter(
        (item: { severity: string }) => item.severity === 'error',
      ).length,
    );
    expect(output.rollout.summary.errors).toBeGreaterThan(0);
    expect(output.rollout.summary.warnings).toBe(
      output.rollout.diagnostics.filter(
        (item: { severity: string }) => item.severity === 'warning',
      ).length,
    );
    expect(output.errors).toBe(
      output.report.diagnostics.filter(
        (item: { severity: string }) => item.severity === 'error',
      ).length,
    );
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS014', severity: 'error' }),
    );
    expect(output.rollout.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'ROLLOUT_INPUT', severity: 'error' }),
    );
    expect(snapshot(f.root)).toEqual(staleBefore);
  });

  test('rejects every partial immutable Git argument combination', () => {
    const f = fixture();
    const oid = 'a'.repeat(40);
    const flags = [
      ['--base-revision', oid],
      ['--head-revision', oid],
      ['--repository-root', f.root],
    ];
    const before = snapshot(f.root);
    for (let mask = 1; mask < 7; mask++) {
      const args = flags.flatMap((pair, index) =>
        mask & (1 << index) ? pair : [],
      );
      const result = f.run(
        'check',
        '--metadata',
        f.metadata,
        '--dataset',
        f.dataset,
        ...args,
      );
      expect(result.status).not.toBe(0);
      expect(result.stdout).toBe('');
      expect(result.stderr).toMatch(/revision|repository/i);
    }
    expect(snapshot(f.root)).toEqual(before);
  });

  test('reports immutable Git comparison as advisory without writing project files', () => {
    const f = fixture();
    f.git('init', '-q', '--object-format=sha1');
    for (const path of [
      'settings.gradle.kts',
      'gradle.properties',
      'gradlew',
      'patches/build.gradle.kts',
      'patches/src/synthetic.kt',
      'extensions/synthetic.kt',
      'gradle/synthetic.lock',
    ])
      f.put(path, `synthetic ${path}`);
    // Mirrored registry bytes keep the dataset documents identical to the
    // tracked head tree, so only the intended source comparison is exercised.
    for (const path of [
      'registry/providers.json',
      'registry/implementations.json',
      'registry/taxonomy.json',
    ])
      f.put(`insights/${path}`, readFileSync(join(f.dataset, path), 'utf8'));
    f.git('add', '.');
    f.git('commit', '-qm', 'synthetic base');
    const base = f.git('rev-parse', 'HEAD');
    f.put('patches/src/synthetic.kt', 'synthetic changed source');
    f.git('add', 'patches/src/synthetic.kt');
    f.git('commit', '-qm', 'synthetic change');
    const head = f.git('rev-parse', 'HEAD');
    const before = snapshot(f.root);
    const result = f.run(
      'check',
      '--metadata',
      f.metadata,
      '--dataset',
      f.dataset,
      '--repository-root',
      f.root,
      '--base-revision',
      base,
      '--head-revision',
      head,
    );
    expect(result.status).not.toBe(0);
    expect(result.stderr).toBe('');
    const output = JSON.parse(result.stdout);
    expect(output.freshness).toMatchObject({
      authority: 'candidate-only',
      publicationEligible: false,
    });
    expect(output.status).toBe('fail');
    expect(output.freshness.summary).toEqual({
      status: 'pass',
      blockingDiagnostics: 0,
      limitationDiagnostics: 2,
    });
    expect(output.freshness.report.source.changes).toContainEqual(
      expect.objectContaining({ path: 'patches/src/synthetic.kt' }),
    );
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS014', severity: 'error' }),
    );
    expect(snapshot(f.root)).toEqual(before);
  });

  test('freshness blocking diagnostics are summarized separately from research counts', () => {
    const f = fixture();
    f.git('init', '-q', '--object-format=sha1');
    const result = f.run(
      'check',
      '--metadata',
      f.metadata,
      '--dataset',
      f.dataset,
      '--repository-root',
      f.root,
      '--base-revision',
      'a'.repeat(40),
      '--head-revision',
      'b'.repeat(40),
    );
    expect(result.status).not.toBe(0);
    expect(result.stderr).toBe('');
    const output = JSON.parse(result.stdout);
    expect(output).toMatchObject({
      countsScope: 'research-report-only',
      status: 'fail',
    });
    expect(output.errors).toBe(
      output.report.diagnostics.filter(
        (item: { severity: string }) => item.severity === 'error',
      ).length,
    );
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS014', severity: 'error' }),
    );
    expect(output.freshness.summary.status).toBe('fail');
    expect(output.freshness.summary.blockingDiagnostics).toBeGreaterThan(0);
    expect(output.freshness.summary.limitationDiagnostics).toBe(2);
    expect(
      output.freshness.summary.blockingDiagnostics +
        output.freshness.summary.limitationDiagnostics,
    ).toBe(output.freshness.report.diagnostics.length);
  });

  test('release draft preserves supplied identity and cannot be published', () => {
    const f = fixture();
    const revision = 'b'.repeat(40);
    const metadataSha256 = hash(readFileSync(f.metadata));
    const release = {
      channel: 'stable',
      bundleVersion: '1.0.0',
      sourceRevision: revision,
      sourceTree: revision,
      generatedRevision: revision,
      metadataSha256,
      assetName: 'synthetic.mpp',
      assetSha256: 'd'.repeat(64),
      releaseTag: 'v1.0.0',
      provenanceRef: {
        type: 'git-commit',
        commit: revision,
        kind: 'git-history',
        asOf: '2026-01-01',
        note: 'Synthetic test only',
      },
    };
    const binding = f.put('release.json', release);
    const before = snapshot(f.root);
    const result = f.run(
      'generate',
      '--metadata',
      f.metadata,
      '--dataset',
      f.dataset,
      '--channel',
      'stable',
      '--release-binding',
      binding,
      '--dataset-revision',
      revision,
    );
    expect(result.status).not.toBe(0);
    expect(result.stderr).toBe('');
    const output = JSON.parse(result.stdout);
    const draft = output.releaseDraft;
    expect(draft).toMatchObject({
      authority: 'candidate-only',
      publicationEligible: false,
    });
    expect(draft.jsonSha256).toBe(hash(draft.json));
    expect(draft.csvSha256).toBe(hash(draft.csv));
    expect(JSON.parse(draft.json)).toMatchObject({
      channel: 'stable',
      metadataSha256,
      datasetRevision: revision,
      publicationEligible: false,
      authentication: 'caller-supplied-unverified',
      releaseIdentity: {
        sourceRevision: revision,
        sourceTree: revision,
        generatedRevision: revision,
        assetSha256: release.assetSha256,
      },
      denominators: { observationClaims: 0, coverageClaims: 0 },
    });
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS014', severity: 'error' }),
    );
    expect(snapshot(f.root)).toEqual(before);
  });
});
