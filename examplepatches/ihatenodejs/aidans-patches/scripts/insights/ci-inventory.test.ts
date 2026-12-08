import { afterEach, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import {
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  realpathSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { canonicalJson, fingerprint } from './canonical';
import {
  coverageFingerprint,
  observationFingerprint,
  sourceManifestFingerprint,
} from './fingerprints';
import type { Coverage, Observation } from './types';

const cli = fileURLToPath(new URL('./ci-inventory.ts', import.meta.url));
const roots: string[] = [];
const entries = (values: string[]) =>
  values.sort().map((value) => ({ value, description: value }));

// The fixture process deliberately runs with an empty PATH to prove the
// command is offline; Git is the only external binary enforcement needs.
const gitDirectory = (() => {
  const found = spawnSync('sh', ['-c', 'command -v git'], {
    encoding: 'utf8',
  });
  const executable = (found.stdout ?? '').trim();
  return executable ? dirname(executable) : '';
})();

function manifestTarget(overrides: Record<string, unknown> = {}) {
  return {
    id: 'bf-com-example-synthetic-1',
    packageName: 'com.example.synthetic',
    version: '1',
    versionCode: null,
    variant: null,
    channels: ['dev', 'stable'],
    sourceRevision: 'c'.repeat(40),
    snapshotBlobOid: 'c'.repeat(40),
    metadataSha256: 'c'.repeat(64),
    chronology: {
      firstCommitIndex: 0,
      lastCommitIndex: null,
      firstCommitTime: null,
    },
    predecessor: null,
    supportIntervals: [],
    evidenceKinds: [],
    evidenceAvailability: 'none',
    provenance: [],
    classification: 'current',
    ...overrides,
  };
}

afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});

function fixture(
  options: {
    git?: boolean;
    manifestAtBase?: boolean;
    preBaseline?: boolean;
  } = {},
) {
  const root = mkdtempSync(
    join(realpathSync(tmpdir()), 'insights-ci-inventory-'),
  );
  const home = mkdtempSync(
    join(realpathSync(tmpdir()), 'insights-ci-inventory-home-'),
  );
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
  const baseMetadata = put(
    'compiled-base.json',
    readFileSync(metadata, 'utf8'),
  );
  const manifest = (targets: unknown[], unresolved: unknown[] = []) =>
    put('dataset/historical/backfill-manifest.json', {
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      repository: {
        headRevision: 'b'.repeat(40),
        headTree: 'b'.repeat(40),
        shallow: false,
        complete: true,
        commitCount: 1,
        roots: ['b'.repeat(40)],
        heads: [{ name: 'refs/heads/main', oid: 'b'.repeat(40) }],
        tags: [],
        missingBlobCount: 0,
      },
      targets,
      unresolved,
    });
  const git = (...args: string[]) =>
    spawnSync('git', args, { cwd: root, encoding: 'utf8' });
  let base: string | null = null;
  if (options.git) {
    if (options.manifestAtBase !== false) manifest([manifestTarget()]);
    git('init', '-q');
    git('config', 'user.email', 'fixture@example.invalid');
    git('config', 'user.name', 'Fixture');
    git('config', 'commit.gpgsign', 'false');
    if (options.preBaseline) {
      // The base tree predates the dataset: the empty commit contains
      // neither the manifest nor the dataset directory.
      git('commit', '-q', '--allow-empty', '-m', 'pre-baseline');
      base = git('rev-parse', 'HEAD').stdout.trim();
      git('add', '-A');
      git('commit', '-qm', 'dataset introduced');
    } else {
      git('add', '-A');
      git('commit', '-qm', 'base');
      base = git('rev-parse', 'HEAD').stdout.trim();
    }
  }
  const run = (...args: string[]) =>
    spawnSync(
      process.execPath,
      [cli, '--metadata', metadata, '--dataset', dataset, ...args],
      {
        cwd: root,
        encoding: 'utf8',
        timeout: 10_000,
        env: {
          PATH: gitDirectory,
          HOME: home,
          XDG_CACHE_HOME: join(home, 'cache'),
          BUN_INSTALL_CACHE_DIR: join(home, 'cache', 'bun'),
          GIT_CONFIG_NOSYSTEM: '1',
          GIT_CONFIG_GLOBAL: '/dev/null',
          HTTP_PROXY: 'http://127.0.0.1:1',
          HTTPS_PROXY: 'http://127.0.0.1:1',
          ALL_PROXY: 'http://127.0.0.1:1',
          NO_PROXY: '',
        },
      },
    );
  return { root, metadata, baseMetadata, put, run, manifest, base, git };
}

function snapshot(root: string): Record<string, string> {
  const files: Record<string, string> = {};
  const visit = (dir: string, prefix = '') => {
    for (const entry of readdirSync(dir, { withFileTypes: true })) {
      const path = prefix ? `${prefix}/${entry.name}` : entry.name;
      const full = join(dir, entry.name);
      if (entry.isDirectory()) visit(full, path);
      else files[path] = readFileSync(full, 'utf8');
    }
  };
  visit(root);
  return files;
}

function addStaleCoverage(
  put: (path: string, value: unknown) => string,
  digest = 'a'.repeat(64),
  bundleVersion = '1.0.0',
) {
  const revision = 'b'.repeat(40);
  const manifest = [{ path: 'patches/example.kt', sha256: digest }];
  const record: Coverage = {
    id: 'cov-com-example-synthetic-001',
    packageName: 'com.example.synthetic',
    patchId: 'Synthetic patch',
    metadataSha256: digest,
    bundleVersion,
    channel: 'stable',
    sourceRevision: revision,
    closureFingerprint: sourceManifestFingerprint(manifest),
    optionPredicate: null,
    appliesToVersions: ['1'],
    coverage: 'unknown',
    targetedCategories: [],
    verification: 'unknown',
    scopeNote: 'Synthetic fixture scope',
    mitigationClaimScope: 'Unknown',
    evidence: [],
    historicalAliases: [],
    author: 'Fixture author',
    scopeFingerprint: digest,
    predecessor: null,
    supersededBy: null,
    promotedFrom: null,
  };
  record.scopeFingerprint = coverageFingerprint(record);
  put('dataset/apps/com.example.synthetic/coverage.json', {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: record.packageName,
    sourceBindings: [
      {
        sourceRevision: revision,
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
        sourceRevision: revision,
        sourceTree: revision,
        generatedRevision: revision,
        metadataSha256: digest,
        assetName: 'synthetic.mpp',
        assetSha256: digest,
        releaseTag: `v${bundleVersion}`,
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
  });
}

describe('CI warning-stage inventory', () => {
  test('reports missing approval as a limitation without asserting a gate or approval', () => {
    const { root, run } = fixture();
    const before = snapshot(root);
    const result = run();
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(0);
    const output = JSON.parse(result.stdout);
    expect(output.stage).toBe('pre-baseline-inventory');
    expect(output.limitations).toMatch(/baseline|policy|approval/i);
    expect(output.errors).toBe(
      output.report.diagnostics.filter(
        (d: { severity: string }) => d.severity === 'error',
      ).length,
    );
    expect(output.warnings).toBe(
      output.report.diagnostics.filter(
        (d: { severity: string }) => d.severity === 'warning',
      ).length,
    );
    expect(output.errors).toBeGreaterThan(0);
    expect(output.warningStageBlockingErrors).toBe(0);
    expect(output.warnings).toBeGreaterThan(0);
    expect(output.report.freshness).toBe('fresh-compiled');
    expect(output.limitations).toMatch(
      /not authenticated|no baseline.*authenticated/i,
    );
    expect(output.limitations).toMatch(
      /INS014 remains blocking for normal commands/,
    );
    expect(output.limitations).toMatch(/freshness.*caller-labelled/i);
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS014', severity: 'error' }),
    );
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS004',
        severity: 'warning',
        packageName: 'com.example.synthetic',
        version: '1',
      }),
    );
    expect(snapshot(root)).toEqual(before);
  });

  test('rejects malformed metadata rather than treating it as a warning-stage gap', () => {
    const { root, put, run } = fixture();
    put('metadata.json', '{');
    const before = snapshot(root);
    const result = run();
    expect(result.error).toBeUndefined();
    expect(result.status).not.toBe(0);
    const output = JSON.parse(result.stdout);
    expect(output.errors).toBeGreaterThan(0);
    expect(output.warningStageBlockingErrors).toBeGreaterThan(0);
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS001', severity: 'error' }),
    );
    expect(snapshot(root)).toEqual(before);
  });

  test('rejects corrupt research even when approval is missing', () => {
    const { root, put, run } = fixture();
    put('dataset/registry/providers.json', '{');
    const before = snapshot(root);
    const result = run();
    expect(result.error).toBeUndefined();
    expect(result.status).not.toBe(0);
    const output = JSON.parse(result.stdout);
    expect(output.errors).toBeGreaterThan(0);
    expect(output.warningStageBlockingErrors).toBeGreaterThan(0);
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS014', severity: 'error' }),
    );
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS002', severity: 'error' }),
    );
    expect(snapshot(root)).toEqual(before);
  });

  test('rejects other validation errors alongside the missing-approval limitation', () => {
    const { root, put, run } = fixture();
    addStaleCoverage(put);
    const before = snapshot(root);
    const result = run();
    expect(result.error).toBeUndefined();
    expect(result.status).not.toBe(0);
    const output = JSON.parse(result.stdout);
    expect(output.errors).toBeGreaterThan(0);
    expect(output.warningStageBlockingErrors).toBeGreaterThan(0);
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS014', severity: 'error' }),
    );
    expect(output.report.diagnostics).not.toContainEqual(
      expect.objectContaining({ code: 'INS002' }),
    );
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS009',
        severity: 'error',
        packageName: 'com.example.synthetic',
      }),
    );
    expect(snapshot(root)).toEqual(before);
  });

  test('accepts repeatable exact historical metadata snapshots for coverage', () => {
    const { root, metadata, put, run } = fixture();
    const historicalBytes = canonicalJson({
      ...JSON.parse(readFileSync(metadata, 'utf8')),
      version: '0.9.0',
    });
    const digest = createHash('sha256').update(historicalBytes).digest('hex');
    const historical = put('historical=metadata.json', historicalBytes);
    const otherBytes = `${historicalBytes} `;
    const otherDigest = createHash('sha256').update(otherBytes).digest('hex');
    const other = put('other.json', otherBytes);
    addStaleCoverage(put, digest, '0.9.0');
    const before = snapshot(root);
    const result = run(
      '--historical-metadata',
      `${digest}=${historical}`,
      '--historical-metadata',
      `${otherDigest}=${other}`,
    );
    expect(result.error).toBeUndefined();
    const output = JSON.parse(result.stdout);
    expect(result.status).toBe(0);
    expect(output.warningStageBlockingErrors).toBe(0);
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS014',
        severity: 'error',
        packageName: null,
        version: null,
      }),
    );
    expect(output.limitations).toMatch(
      /INS014 remains blocking for normal commands/,
    );
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS013',
        severity: 'warning',
        message: expect.stringContaining('historical metadata bytes match'),
      }),
    );
    expect(output.report.diagnostics).not.toContainEqual(
      expect.objectContaining({
        code: 'INS009',
        message: expect.stringContaining('historical metadata'),
      }),
    );
    expect(output.errors).toBe(
      output.report.diagnostics.filter(
        (d: { severity: string }) => d.severity === 'error',
      ).length,
    );
    expect(output.warnings).toBe(
      output.report.diagnostics.filter(
        (d: { severity: string }) => d.severity === 'warning',
      ).length,
    );
    expect(snapshot(root)).toEqual(before);
  });

  test('rejects malformed, duplicate, and mismatched historical metadata inputs', () => {
    const { metadata, run } = fixture();
    const digest = 'a'.repeat(64);
    for (const value of [
      'abc=file',
      `${'A'.repeat(64)}=file`,
      `${digest}=`,
      'no-separator',
    ]) {
      const result = run('--historical-metadata', value);
      expect(result.status).toBe(2);
      expect(result.stderr).toContain('--historical-metadata must be');
    }
    const duplicate = run(
      '--historical-metadata',
      `${digest}=${metadata}`,
      '--historical-metadata',
      `${digest}=${metadata}`,
    );
    expect(duplicate.status).toBe(2);
    expect(duplicate.stderr).toContain('Duplicate historical metadata digest');
    const mismatch = run('--historical-metadata', `${digest}=${metadata}`);
    expect(mismatch.status).not.toBe(0);
    expect(mismatch.stderr).toContain('does not match digest');
  });
});

describe('CI changed-target enforcement', () => {
  test('fails a changed target without research when the flag is enabled', () => {
    const { run, manifest, base, baseMetadata } = fixture({ git: true });
    manifest([
      manifestTarget({
        sourceRevision: 'd'.repeat(40),
        metadataSha256: 'd'.repeat(64),
      }),
    ]);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(1);
    const output = JSON.parse(result.stdout);
    expect(output.stage).toBe('changed-target-enforcement');
    expect(output.enforcement.ok).toBe(false);
    expect(output.enforcement.blocking).toBe(1);
    expect(output.enforcement.changedTargets).toEqual([
      expect.objectContaining({
        id: 'bf-com-example-synthetic-1',
        packageName: 'com.example.synthetic',
        version: '1',
        sourceRevision: 'd'.repeat(40),
        metadataSha256: 'd'.repeat(64),
        baseSourceRevision: 'c'.repeat(40),
        baseMetadataSha256: 'c'.repeat(64),
        status: 'research-missing',
      }),
    ]);
    expect(output.enforcement.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_CHANGED_TARGET_RESEARCH_MISSING',
        targetId: 'bf-com-example-synthetic-1',
        packageName: 'com.example.synthetic',
        version: '1',
      }),
    );
    expect(output.warningStageBlockingErrors).toBe(0);
  });

  test('keeps an unchanged pre-existing backlog as a warning', () => {
    const { run, base, baseMetadata } = fixture({ git: true });
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(0);
    const output = JSON.parse(result.stdout);
    expect(output.enforcement.ok).toBe(true);
    expect(output.enforcement.skipped).toBeNull();
    expect(output.enforcement.warnings).toEqual([]);
    expect(output.enforcement.changedTargets).toEqual([]);
    expect(output.warningStageBlockingErrors).toBe(0);
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS004',
        severity: 'warning',
        packageName: 'com.example.synthetic',
      }),
    );
  });

  test('does not turn historical chronology changes into current-source freshness evidence', () => {
    const { run, manifest, base, baseMetadata } = fixture({ git: true });
    manifest([
      manifestTarget({
        chronology: {
          firstCommitIndex: 0,
          lastCommitIndex: 1,
          firstCommitTime: null,
        },
      }),
    ]);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(0);
    expect(JSON.parse(result.stdout).enforcement.changedTargets).toEqual([]);
  });

  test('fails closed when the base has the dataset but no manifest', () => {
    const { git, run, manifest, base, baseMetadata } = fixture({
      git: true,
      manifestAtBase: false,
    });
    expect(
      git('ls-tree', '--full-tree', base!, '--', 'dataset').stdout,
    ).not.toBe('');
    manifest([manifestTarget()]);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(1);
    const output = JSON.parse(result.stdout);
    expect(output.enforcement.ok).toBe(false);
    expect(output.enforcement.skipped).toBeNull();
    expect(output.enforcement.warnings).toEqual([]);
    expect(output.enforcement.changedTargets).toEqual([]);
    expect(output.enforcement.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_BASE_MISSING',
        targetId: null,
        packageName: null,
        version: null,
      }),
    );
  });

  test('warns and skips enforcement when the base predates the dataset', () => {
    const { git, run, base, baseMetadata } = fixture({
      git: true,
      preBaseline: true,
    });
    expect(git('ls-tree', '--full-tree', base!, '--', 'dataset').stdout).toBe(
      '',
    );
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(0);
    const output = JSON.parse(result.stdout);
    expect(output.stage).toBe('changed-target-enforcement');
    expect(output.enforcement.ok).toBe(true);
    expect(output.enforcement.blocking).toBe(0);
    expect(output.enforcement.skipped).toBe('pre-baseline-introduction');
    expect(output.enforcement.diagnostics).toEqual([]);
    expect(output.enforcement.changedTargets).toEqual([]);
    expect(output.enforcement.warnings).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_PRE_BASELINE',
        message: expect.stringContaining('predates the insights dataset'),
      }),
    );
  });

  test('fails closed when the base manifest is malformed', () => {
    const { git, run, put, manifest, baseMetadata } = fixture({ git: true });
    put('dataset/historical/backfill-manifest.json', '{');
    git('add', '-A');
    git('commit', '-qm', 'malformed manifest');
    const brokenBase = git('rev-parse', 'HEAD').stdout.trim();
    manifest([manifestTarget()]);
    const result = run(
      '--enforce-changed',
      '--base',
      brokenBase,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      brokenBase,
      '--channel',
      'stable',
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(1);
    const output = JSON.parse(result.stdout);
    expect(output.enforcement.ok).toBe(false);
    expect(output.enforcement.skipped).toBeNull();
    expect(output.enforcement.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_MANIFEST_INVALID',
        targetId: null,
      }),
    );
  });

  test('keeps changed targets warning-only without the enforcement flag', () => {
    const { run, manifest } = fixture();
    manifest([
      manifestTarget({
        sourceRevision: 'd'.repeat(40),
        metadataSha256: 'd'.repeat(64),
      }),
    ]);
    const result = run();
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(0);
    const output = JSON.parse(result.stdout);
    expect(output.stage).toBe('pre-baseline-inventory');
    expect(output.enforcement).toBeUndefined();
    expect(output.warningStageBlockingErrors).toBe(0);
    expect(output.warnings).toBeGreaterThan(0);
  });

  test('requires matching revision, base artifact and channel', () => {
    const { run, base, baseMetadata } = fixture({ git: true });
    expect(run('--enforce-changed', '--base', base!).status).toBe(2);
    expect(
      run(
        '--enforce-changed',
        '--base',
        base!,
        '--base-metadata',
        baseMetadata,
        '--base-metadata-revision',
        'a'.repeat(40),
        '--channel',
        'stable',
      ).status,
    ).toBe(2);
    expect(
      run(
        '--enforce-changed',
        '--base',
        base!,
        '--base-metadata',
        baseMetadata,
        '--base-metadata-revision',
        base!,
      ).status,
    ).toBe(2);
  });

  test('rejects absent, malformed, empty and symlinked compiled bases', () => {
    const { root, run, put, base, baseMetadata } = fixture({ git: true });
    const link = join(root, 'link.json');
    symlinkSync(baseMetadata, link);
    const directoryLink = join(root, 'linked-dir');
    symlinkSync(root, directoryLink);
    for (const path of [
      join(root, 'missing.json'),
      put('bad.json', '{'),
      put('empty.json', { version: '1', patches: [] }),
      link,
      join(directoryLink, 'compiled-base.json'),
    ]) {
      const result = run(
        '--enforce-changed',
        '--base',
        base!,
        '--base-metadata',
        path,
        '--base-metadata-revision',
        base!,
        '--channel',
        'dev',
      );
      expect(result.status).toBe(1);
      expect(JSON.parse(result.stdout).enforcement.diagnostics).toContainEqual(
        expect.objectContaining({ code: 'INS_ENFORCE_BASE_METADATA_INVALID' }),
      );
    }
  });

  test('accepts the macOS system /var alias without accepting nested symlinks', () => {
    const { run, base, baseMetadata } = fixture({ git: true });
    if (
      process.platform !== 'darwin' ||
      !baseMetadata.startsWith('/private/var/')
    )
      return;
    const alias = baseMetadata.slice('/private'.length);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      alias,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(0);
  });

  test('compares the supplied compiled base, not stale committed metadata or manifest targets', () => {
    const { run, put, manifest, base, baseMetadata } = fixture({ git: true });
    const compiled = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    compiled.patches[0].compatiblePackages[0].targets[0].version = '1.0';
    put('compiled-base.json', compiled);
    const candidate = structuredClone(compiled);
    candidate.patches[0].compatiblePackages[0].targets.push({
      version: '1-0',
      versionCodes: null,
    });
    put('metadata.json', candidate);
    manifest([]);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(1);
    const enforcement = JSON.parse(result.stdout).enforcement;
    expect(enforcement.compiledChanges).toEqual([
      expect.objectContaining({ version: '1-0', kind: 'new-target' }),
    ]);
    expect(enforcement.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_COMPILED_TARGET_UNBOUND',
        version: '1-0',
      }),
    );
  });

  test.each([
    ['variant-change', [{ version: '1', versionCodes: { arm64: 10 } }]],
    [
      'wildcard',
      [
        { version: '1', versionCodes: null },
        { version: null, versionCodes: null },
      ],
    ],
    [
      'new-target',
      [
        { version: '1', versionCodes: null },
        { version: '2', versionCodes: null },
      ],
    ],
  ])('blocks unbound %s compiled changes', (kind, targets) => {
    const { run, put, base, baseMetadata } = fixture({ git: true });
    const candidate = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    if (kind === 'variant-change') {
      const old = structuredClone(candidate);
      old.patches[0].compatiblePackages[0].targets[0].versionCodes = {
        arm64: 9,
      };
      put('compiled-base.json', old);
    }
    candidate.patches[0].compatiblePackages[0].targets = targets;
    put('metadata.json', candidate);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'dev',
    );
    expect(result.status).toBe(1);
    const enforcement = JSON.parse(result.stdout).enforcement;
    expect(enforcement.compiledChanges).toContainEqual(
      expect.objectContaining({ kind }),
    );
    expect(enforcement.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS_ENFORCE_COMPILED_TARGET_UNBOUND' }),
    );
  });

  test('normalizes variant map order without treating it as an expansion', () => {
    const { run, put, base, baseMetadata } = fixture({ git: true });
    const compiled = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    compiled.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      arm64: 1,
      x86: 2,
    };
    put('compiled-base.json', compiled);
    const candidate = structuredClone(compiled);
    candidate.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      x86: 2,
      arm64: 1,
    };
    put('metadata.json', candidate);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'dev',
    );
    expect(result.status).toBe(0);
    expect(JSON.parse(result.stdout).enforcement.compiledChanges).toEqual([]);
  });

  test('does not substitute unaccepted coverage for a documented candidate', () => {
    const { run, put, metadata, base, baseMetadata } = fixture({ git: true });
    const compiled = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    compiled.patches[0].compatiblePackages[0].targets[0].version = '2';
    put('compiled-base.json', compiled);
    const digest = createHash('sha256')
      .update(readFileSync(metadata))
      .digest('hex');
    addStaleCoverage(put, digest);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(1);
    expect(JSON.parse(result.stdout).enforcement.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_CANDIDATE_MISSING',
      }),
    );
  });

  test('binds changed targets using documented pre-release candidates', () => {
    const { run, put, metadata, root, base, baseMetadata } = fixture({
      git: true,
    });
    const candidate = JSON.parse(readFileSync(metadata, 'utf8'));
    candidate.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      arm64: 10,
    };
    put('metadata.json', candidate);
    const old = structuredClone(candidate);
    old.patches[0].compatiblePackages[0].targets[0].version = '2';
    put('compiled-base.json', old);
    const digest = createHash('sha256')
      .update(readFileSync(metadata))
      .digest('hex');
    addStaleCoverage(put, digest);
    const coveragePath = 'dataset/apps/com.example.synthetic/coverage.json';
    const coverage = JSON.parse(readFileSync(join(root, coveragePath), 'utf8'));
    const record: Coverage = coverage.coverage[0];
    record.coverage = 'targeted';
    record.verification = 'documented';
    record.evidence = [
      {
        type: 'docs-path',
        path: 'docs/fixture.md',
        commit: 'f'.repeat(40),
        lines: null,
        kind: 'documented-source',
        asOf: '2026-01-01',
        note: 'Fixture coverage',
      },
    ];
    record.scopeFingerprint = coverageFingerprint(record);
    const decision = (recordId: string, scopeFingerprint: string) => {
      const content = {
        recordId,
        scopeFingerprint,
        disposition: 'accepted',
        reviewer: 'Independent fixture reviewer',
        decidedAt: '2026-02-01T00:00:00Z',
        previousDecision: null,
      };
      return { id: fingerprint(content), ...content };
    };
    coverage.decisions = [decision(record.id, record.scopeFingerprint)];
    coverage.sourceDecisions = [
      decision(
        `source:${record.sourceRevision}:${record.closureFingerprint}`,
        record.closureFingerprint,
      ),
    ];
    put(coveragePath, coverage);
    const candidatePath =
      'dataset/apps/com.example.synthetic/coverage-candidates.json';
    const documentedCandidate = {
      id: 'cand-com-example-synthetic-001',
      packageName: 'com.example.synthetic',
      targetVersion: '1',
      patchId: 'Synthetic patch',
      optionPredicate: null,
      category: 'diagnostics',
      coverage: 'targeted',
      verification: 'documented',
      scopeNote: 'Fixture documentation for the compiled default',
      evidence: record.evidence,
      author: 'Candidate author',
      recordedAt: '2026-01-01T00:00:00Z',
      bundleVersion: null,
      channel: null,
      metadataSha256: null,
      sourceRevision: null,
      closureFingerprint: null,
      supersedes: [],
    };
    const candidateDocument = {
      documentType: 'coverage-candidates',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      candidates: [
        documentedCandidate,
        {
          ...documentedCandidate,
          id: 'cand-com-example-synthetic-002',
          patchId: 'Another patch',
        },
      ],
    };
    put(candidatePath, candidateDocument);
    rmSync(join(root, coveragePath));
    const observation: Observation = {
      id: 'obs-com-example-synthetic-1-001',
      artifact: {
        packageName: 'com.example.synthetic',
        versionName: '1',
        versionCode: 10,
        variant: 'arm64',
        splitSet: [{ kind: 'base', name: null, sha256: digest }],
        artifactDigest: digest,
        signerDigest: digest,
        unresolved: [],
      },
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
      evidence: [
        {
          type: 'docs-path',
          path: 'docs/fixture.md',
          commit: 'e'.repeat(40),
          lines: null,
          kind: 'documented-source',
          asOf: '2026-01-01',
          note: 'Fixture documentation',
        },
      ],
      supersedes: [],
      scopeFingerprint: '',
    };
    observation.scopeFingerprint = observationFingerprint(observation);
    put('dataset/apps/com.example.synthetic/1/observations.json', {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      versionName: '1',
      versionCode: 10,
      observations: [observation],
      decisions: [decision(observation.id, observation.scopeFingerprint)],
    });
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(0);
    expect(JSON.parse(result.stdout).enforcement).toEqual(
      expect.objectContaining({
        ok: true,
        compiledChanges: [
          expect.objectContaining({
            kind: 'new-target',
            version: '1',
            candidateIds: ['cand-com-example-synthetic-001'],
          }),
        ],
      }),
    );
    for (const replacement of [
      null,
      { ...documentedCandidate, patchId: 'Wrong patch' },
      { ...documentedCandidate, targetVersion: '2' },
      {
        ...documentedCandidate,
        optionPredicate: [{ key: 'mode', value: 'strict' }],
      },
      { ...documentedCandidate, verification: 'unknown' },
      { ...documentedCandidate, coverage: 'unknown' },
      { ...documentedCandidate, channel: 'dev' },
      { ...documentedCandidate, metadataSha256: 'f'.repeat(64) },
    ]) {
      put(candidatePath, {
        ...candidateDocument,
        candidates: replacement ? [replacement] : [],
      });
      const invalid = run(
        '--enforce-changed',
        '--base',
        base!,
        '--base-metadata',
        baseMetadata,
        '--base-metadata-revision',
        base!,
        '--channel',
        'stable',
      );
      expect(invalid.status).toBe(1);
      const output = JSON.parse(invalid.stdout);
      expect(output.report.diagnostics).not.toContainEqual(
        expect.objectContaining({ code: 'INS002' }),
      );
      expect(output.enforcement.diagnostics).toContainEqual(
        expect.objectContaining({ code: 'INS_ENFORCE_CANDIDATE_MISSING' }),
      );
    }
    const enforcementArgs = [
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    ];
    const knownClaims = {
      ...documentedCandidate,
      sourceRevision: 'b'.repeat(40),
      closureFingerprint: 'c'.repeat(64),
    };
    put(candidatePath, { ...candidateDocument, candidates: [knownClaims] });
    const known = run(...enforcementArgs);
    expect(known.status).toBe(0);
    expect(JSON.parse(known.stdout).limitations).toContain('source truth');

    const conflicting = {
      ...documentedCandidate,
      id: 'cand-com-example-synthetic-002',
      coverage: 'not-addressed',
    };
    put(candidatePath, {
      ...candidateDocument,
      candidates: [documentedCandidate, conflicting],
    });
    const conflict = run(...enforcementArgs);
    expect(conflict.status).toBe(1);
    const conflictOutput = JSON.parse(conflict.stdout);
    expect(conflictOutput.report.diagnostics).not.toContainEqual(
      expect.objectContaining({ code: 'INS002' }),
    );
    expect(conflictOutput.enforcement.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS_ENFORCE_CANDIDATE_CONFLICT' }),
    );
    const correction = { ...conflicting, supersedes: [documentedCandidate.id] };
    put(candidatePath, {
      ...candidateDocument,
      candidates: [documentedCandidate, correction],
    });
    const corrected = run(...enforcementArgs);
    expect(corrected.status).toBe(0);
    expect(
      JSON.parse(corrected.stdout).enforcement.compiledChanges,
    ).toContainEqual(
      expect.objectContaining({ candidateIds: [correction.id] }),
    );
    for (const otherScope of [
      { ...correction, patchId: 'Another patch' },
      { ...correction, targetVersion: '2' },
      { ...correction, optionPredicate: [{ key: 'mode', value: 'strict' }] },
    ]) {
      put(candidatePath, {
        ...candidateDocument,
        candidates: [documentedCandidate, otherScope],
      });
      const moved = run(...enforcementArgs);
      expect(moved.status).toBe(1);
      const movedOutput = JSON.parse(moved.stdout);
      expect(movedOutput.report.diagnostics).not.toContainEqual(
        expect.objectContaining({ code: 'INS002' }),
      );
      expect(movedOutput.enforcement.diagnostics).toContainEqual(
        expect.objectContaining({ code: 'INS_ENFORCE_CANDIDATE_MISSING' }),
      );
    }
    put(candidatePath, candidateDocument);
    put(coveragePath, coverage);
    candidate.patches[0].compatiblePackages[0].targets[0].versionCodes = null;
    put('metadata.json', candidate);
    const versionOnlyDigest = createHash('sha256')
      .update(readFileSync(metadata))
      .digest('hex');
    record.metadataSha256 = versionOnlyDigest;
    record.scopeFingerprint = coverageFingerprint(record);
    coverage.releaseBindings[0].metadataSha256 = versionOnlyDigest;
    coverage.decisions = [decision(record.id, record.scopeFingerprint)];
    put(coveragePath, coverage);
    const versionOnly = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(versionOnly.status).toBe(0);
    expect(
      JSON.parse(versionOnly.stdout).enforcement.compiledChanges,
    ).toContainEqual(
      expect.objectContaining({
        bindingStatus: 'unbound',
        versionResearch: expect.objectContaining({
          status: 'artifact-fields-consistent',
          evidenceVersionExclusive: true,
        }),
      }),
    );
    const completeSplits = observation.artifact!.splitSet;
    observation.artifact!.splitSet = null;
    observation.artifact!.unresolved = ['/splitSet'];
    observation.scopeFingerprint = observationFingerprint(observation);
    put('dataset/apps/com.example.synthetic/1/observations.json', {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      versionName: '1',
      versionCode: 10,
      observations: [observation],
      decisions: [decision(observation.id, observation.scopeFingerprint)],
    });
    const unresolvedArtifact = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(unresolvedArtifact.status).toBe(1);
    const unresolvedOutput = JSON.parse(unresolvedArtifact.stdout);
    expect(unresolvedOutput.enforcement.ok).toBe(false);
    expect(unresolvedOutput.enforcement.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS_ENFORCE_COMPILED_TARGET_UNBOUND' }),
    );
    expect(unresolvedOutput.enforcement.diagnostics).not.toContainEqual(
      expect.objectContaining({ code: 'INS_ENFORCE_BINDING_FAILED' }),
    );
    expect(unresolvedOutput.report.diagnostics).not.toContainEqual(
      expect.objectContaining({ code: 'INS002' }),
    );
    expect(unresolvedOutput.enforcement.compiledChanges).toContainEqual(
      expect.objectContaining({
        versionResearch: expect.objectContaining({ status: 'unbound' }),
      }),
    );
    observation.artifact!.unresolved = [];
    observation.artifact!.splitSet = completeSplits;
    observation.scopeFingerprint = observationFingerprint(observation);
    put('dataset/apps/com.example.synthetic/1/observations.json', {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      versionName: '1',
      versionCode: 10,
      observations: [observation],
      decisions: [decision(observation.id, observation.scopeFingerprint)],
    });
    candidate.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      arm64: 10,
    };
    put('metadata.json', candidate);
    record.metadataSha256 = digest;
    record.scopeFingerprint = coverageFingerprint(record);
    coverage.releaseBindings[0].metadataSha256 = digest;
    coverage.decisions = [decision(record.id, record.scopeFingerprint)];
    put(coveragePath, coverage);
    put('compiled-base.json', candidate);
    candidate.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      arm64: 10,
      x86: 20,
    };
    put('metadata.json', candidate);
    const missingVariant = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(missingVariant.status).toBe(1);
    expect(
      JSON.parse(missingVariant.stdout).enforcement.diagnostics,
    ).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_COMPILED_TARGET_UNBOUND',
        message: expect.stringContaining('["x86",20]'),
      }),
    );
    const oldBothVariants = structuredClone(candidate);
    put('compiled-base.json', oldBothVariants);
    const addedPatch = structuredClone(candidate);
    addedPatch.patches.push({
      ...addedPatch.patches[0],
      name: 'Another patch',
    });
    put('metadata.json', addedPatch);
    const missingPatchVariant = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(missingPatchVariant.status).toBe(1);
    expect(
      JSON.parse(missingPatchVariant.stdout).enforcement.diagnostics,
    ).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_COMPILED_TARGET_UNBOUND',
        message: expect.stringContaining('["x86",20]'),
      }),
    );
    const oldArmOnly = structuredClone(candidate);
    oldArmOnly.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      arm64: 10,
    };
    put('compiled-base.json', oldArmOnly);
    put('metadata.json', candidate);
    const x86Observation = structuredClone(observation);
    x86Observation.id = 'obs-com-example-synthetic-1-002';
    x86Observation.artifact!.variant = 'x86';
    x86Observation.artifact!.versionCode = 20;
    x86Observation.artifact!.artifactDigest = 'd'.repeat(64);
    x86Observation.artifact!.splitSet![0].sha256 = 'd'.repeat(64);
    x86Observation.scopeFingerprint = observationFingerprint(x86Observation);
    put('dataset/apps/com.example.synthetic/1/observations.json', {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      versionName: '1',
      versionCode: null,
      observations: [observation, x86Observation],
      decisions: [
        decision(observation.id, observation.scopeFingerprint),
        decision(x86Observation.id, x86Observation.scopeFingerprint),
      ].sort((a, b) => Buffer.compare(Buffer.from(a.id), Buffer.from(b.id))),
    });
    const expandedDigest = createHash('sha256')
      .update(readFileSync(metadata))
      .digest('hex');
    record.metadataSha256 = expandedDigest;
    record.scopeFingerprint = coverageFingerprint(record);
    coverage.releaseBindings[0].metadataSha256 = expandedDigest;
    coverage.decisions = [decision(record.id, record.scopeFingerprint)];
    put(coveragePath, coverage);
    const coveredVariant = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(coveredVariant.status).toBe(0);
    put('dataset/apps/com.example.synthetic/1/observations.json', {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      versionName: '1',
      versionCode: null,
      observations: [x86Observation],
      decisions: [decision(x86Observation.id, x86Observation.scopeFingerprint)],
    });
    const changedVariantOnly = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(changedVariantOnly.status).toBe(0);
    expect(
      JSON.parse(changedVariantOnly.stdout).enforcement.compiledChanges,
    ).toContainEqual(expect.objectContaining({ bindingStatus: 'unbound' }));
    x86Observation.evidence = [
      {
        type: 'docs-path',
        path: 'docs/shared.md',
        commit: 'a'.repeat(40),
        lines: null,
        kind: 'documented-source',
        asOf: '2026-01-01',
        note: 'Shared across versions',
      },
    ];
    x86Observation.scopeFingerprint = observationFingerprint(x86Observation);
    put('dataset/apps/com.example.synthetic/1/observations.json', {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      versionName: '1',
      versionCode: null,
      observations: [observation, x86Observation],
      decisions: [
        decision(observation.id, observation.scopeFingerprint),
        decision(x86Observation.id, x86Observation.scopeFingerprint),
      ].sort((a, b) => Buffer.compare(Buffer.from(a.id), Buffer.from(b.id))),
    });
    const otherVersion = structuredClone(x86Observation);
    otherVersion.id = 'obs-com-example-synthetic-2-001';
    otherVersion.artifact = null;
    otherVersion.scopeFingerprint = observationFingerprint(otherVersion);
    const otherPath = 'dataset/apps/com.example.synthetic/2/observations.json';
    put(otherPath, {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      versionName: '2',
      versionCode: null,
      observations: [otherVersion],
      decisions: [],
    });
    const sharedVariant = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(sharedVariant.status).toBe(1);
    const sharedOutput = JSON.parse(sharedVariant.stdout);
    expect(sharedOutput.enforcement.compiledChanges).toContainEqual(
      expect.objectContaining({
        versionResearch: expect.objectContaining({
          evidenceVersionExclusive: true,
        }),
        variantEvidence: expect.arrayContaining([
          expect.objectContaining({
            variant: 'x86',
            versionCode: 20,
            matched: true,
            evidenceVersionExclusive: false,
          }),
        ]),
      }),
    );
    expect(sharedOutput.enforcement.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS_ENFORCE_COMPILED_TARGET_UNBOUND' }),
    );
    rmSync(dirname(join(root, otherPath)), { recursive: true });
    put('dataset/apps/com.example.synthetic/1/observations.json', {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      versionName: '1',
      versionCode: 10,
      observations: [observation],
      decisions: [decision(observation.id, observation.scopeFingerprint)],
    });
    record.metadataSha256 = digest;
    record.scopeFingerprint = coverageFingerprint(record);
    coverage.releaseBindings[0].metadataSha256 = digest;
    coverage.decisions = [decision(record.id, record.scopeFingerprint)];
    put(coveragePath, coverage);
    candidate.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      arm64: 10,
    };
    put('metadata.json', candidate);
    put('compiled-base.json', candidate);
    candidate.patches.push({ ...candidate.patches[0], name: 'Another patch' });
    put('metadata.json', candidate);
    rmSync(join(root, coveragePath));
    const devResult = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'dev',
    );
    expect(devResult.status).toBe(0);
    expect(JSON.parse(devResult.stdout).enforcement).toEqual(
      expect.objectContaining({
        ok: true,
        compiledChanges: [
          expect.objectContaining({
            kind: 'patch-addition',
            addedPatches: ['Another patch'],
            candidateIds: ['cand-com-example-synthetic-002'],
          }),
        ],
      }),
    );
    candidate.patches.pop();
    put('metadata.json', candidate);
    old.patches[0].compatiblePackages[0].targets[0] = {
      version: '1',
      versionCodes: { arm64: 9 },
    };
    put('compiled-base.json', old);
    observation.artifact = null;
    observation.scopeFingerprint = observationFingerprint(observation);
    put('dataset/apps/com.example.synthetic/1/observations.json', {
      documentType: 'observations',
      schemaVersion: 1,
      packageName: 'com.example.synthetic',
      versionName: '1',
      versionCode: 10,
      observations: [observation],
      decisions: [decision(observation.id, observation.scopeFingerprint)],
    });
    const expansion = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    const expansionReport = JSON.parse(expansion.stdout).enforcement;
    expect(expansionReport.ok).toBe(false);
    expect(expansionReport.compiledChanges).toContainEqual(
      expect.objectContaining({ kind: 'variant-change' }),
    );
    expect(expansionReport.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_COMPILED_TARGET_UNBOUND',
        bindingDiagnostics: expect.arrayContaining([
          expect.objectContaining({ code: 'TARGET_DOCUMENTED_ONLY' }),
        ]),
      }),
    );
  }, 60_000);
  test('requires evidence when unknown base variant codes become concrete', () => {
    const { run, put, base, baseMetadata } = fixture({ git: true });
    const candidate = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    candidate.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      arm64: 10,
    };
    put('metadata.json', candidate);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(1);
    expect(
      JSON.parse(result.stdout).enforcement.compiledChanges,
    ).toContainEqual(expect.objectContaining({ kind: 'variant-change' }));
  });

  test('blocks new universal applicability without inventing targets', () => {
    const { run, put, base, baseMetadata } = fixture({ git: true });
    const candidate = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    candidate.patches[0].compatiblePackages = null;
    put('metadata.json', candidate);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(1);
    expect(JSON.parse(result.stdout).enforcement.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS_ENFORCE_UNIVERSAL_PATCH' }),
    );
  });

  test('treats universal-to-enumerated applicability as a restriction', () => {
    const { run, put, base, baseMetadata } = fixture({ git: true });
    const compiled = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    compiled.patches[0].compatiblePackages = null;
    put('compiled-base.json', compiled);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(0);
    expect(JSON.parse(result.stdout).enforcement.compiledChanges).toEqual([]);
  });

  test('treats a strict variant restriction as unchanged applicability', () => {
    const { run, put, base, baseMetadata } = fixture({ git: true });
    const compiled = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    compiled.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      arm64: 10,
      x86: 20,
    };
    put('compiled-base.json', compiled);
    compiled.patches[0].compatiblePackages[0].targets[0].versionCodes = {
      arm64: 10,
    };
    put('metadata.json', compiled);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(JSON.parse(result.stdout).enforcement.compiledChanges).toEqual([]);
  });

  test('blocks only unresolved discovery that can affect changed target scope', () => {
    const { run, put, manifest, base, baseMetadata } = fixture({ git: true });
    const item = {
      id: 'unresolved-001',
      code: 'DISCOVERY_DECLARATION_UNRESOLVED',
      reason: 'Fixture unresolved declaration',
      evidence: null,
      revision: null,
      packageName: 'com.example.synthetic',
      version: '2',
    };
    manifest([manifestTarget()], [item]);
    const args = [
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    ];
    expect(JSON.parse(run(...args).stdout).enforcement.ok).toBe(true);
    const candidate = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    candidate.patches[0].compatiblePackages[0].targets.push({
      version: '3',
      versionCodes: null,
    });
    put('metadata.json', candidate);
    let report = JSON.parse(run(...args).stdout).enforcement;
    expect(
      report.diagnostics.some(
        (entry: { code: string }) =>
          entry.code === 'INS_ENFORCE_DISCOVERY_UNRESOLVED',
      ),
    ).toBe(false);
    candidate.patches[0].compatiblePackages[0].targets[1].version = '2';
    put('metadata.json', candidate);
    report = JSON.parse(run(...args).stdout).enforcement;
    expect(report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_DISCOVERY_UNRESOLVED',
        packageName: 'com.example.synthetic',
        version: '2',
      }),
    );
    manifest(
      [manifestTarget()],
      [{ ...item, packageName: null, version: null }],
    );
    report = JSON.parse(run(...args).stdout).enforcement;
    expect(report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'INS_ENFORCE_DISCOVERY_UNRESOLVED',
        packageName: null,
      }),
    );
  });

  test('blocks removed or identity-reused manifest entries', () => {
    for (const targets of [
      [],
      [manifestTarget({ version: '1+', id: 'bf-com-example-synthetic-1' })],
    ]) {
      const { run, manifest, base, baseMetadata } = fixture({ git: true });
      manifest(targets);
      const result = run(
        '--enforce-changed',
        '--base',
        base!,
        '--base-metadata',
        baseMetadata,
        '--base-metadata-revision',
        base!,
        '--channel',
        'stable',
      );
      expect(result.status).toBe(1);
      expect(JSON.parse(result.stdout).enforcement.ok).toBe(false);
    }
  });

  test('returns structured binding errors for a malformed dataset', () => {
    const { run, put, base, baseMetadata } = fixture({ git: true });
    put('dataset/registry/providers.json', '{');
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(1);
    expect(JSON.parse(result.stdout).enforcement.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS_ENFORCE_BINDING_FAILED' }),
    );
  });

  test('blocks newly applicable patches on existing compiled targets', () => {
    const { run, put, base, baseMetadata } = fixture({ git: true });
    const candidate = JSON.parse(readFileSync(baseMetadata, 'utf8'));
    candidate.patches.push({ ...candidate.patches[0], name: 'Another patch' });
    put('metadata.json', candidate);
    const result = run(
      '--enforce-changed',
      '--base',
      base!,
      '--base-metadata',
      baseMetadata,
      '--base-metadata-revision',
      base!,
      '--channel',
      'stable',
    );
    expect(result.status).toBe(1);
    const enforcement = JSON.parse(result.stdout).enforcement;
    expect(enforcement.compiledChanges).toContainEqual(
      expect.objectContaining({
        kind: 'patch-addition',
        addedPatches: ['Another patch'],
      }),
    );
    expect(enforcement.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS_ENFORCE_COMPILED_TARGET_UNBOUND' }),
    );
  });

  test('requires an explicit base commit for enforcement', () => {
    const { run } = fixture();
    const missingBase = run('--enforce-changed');
    expect(missingBase.status).toBe(2);
    expect(missingBase.stderr).toContain('Usage:');
    const baseWithoutFlag = run('--base', 'c'.repeat(40));
    expect(baseWithoutFlag.status).toBe(2);
    const malformedBase = run('--enforce-changed', '--base', 'not-a-commit');
    expect(malformedBase.status).toBe(2);
    expect(malformedBase.stderr).toContain('--base must be a full lowercase');
  });
});
