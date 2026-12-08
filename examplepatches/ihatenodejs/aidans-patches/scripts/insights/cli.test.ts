import { afterEach, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import {
  cpSync,
  existsSync,
  mkdirSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { canonicalJson } from './canonical';

import { coverageFingerprint, sourceManifestFingerprint } from './fingerprints';
import { withFixtureRepo } from './git-fixtures';
import type { Coverage } from './types';
const cli = fileURLToPath(new URL('./cli.ts', import.meta.url));
const roots: string[] = [];
afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});

const entries = (values: string[]) =>
  values.sort().map((value) => ({ value, description: value }));
function fixture() {
  const root = mkdtempSync(join(tmpdir(), 'insights-cli-'));
  roots.push(root);
  const dataset = join(root, 'dataset');
  const registry = join(dataset, 'registry');
  mkdirSync(registry, { recursive: true });
  const documents = {
    'providers.json': {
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
    },
    'implementations.json': {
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
    },
    'taxonomy.json': {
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
    },
  };
  for (const [name, document] of Object.entries(documents))
    writeFileSync(join(registry, name), canonicalJson(document));
  const metadata = join(root, 'explicit metadata.json');
  writeFileSync(
    metadata,
    JSON.stringify({
      version: 'fixture-1',
      patches: [
        {
          name: 'Fixture patch',
          category: 'Privacy',
          options: [],
          compatiblePackages: [
            {
              packageName: 'com.example.fixture',
              targets: [{ version: '1.2', versionCodes: { arm64: 12 } }],
            },
          ],
        },
      ],
    }),
  );
  return { root, dataset, metadata };
}

function run(root: string, ...args: string[]) {
  // Keep Bun's caches outside the project tree whose writes are asserted.
  const home = mkdtempSync(join(tmpdir(), 'insights-cli-home-'));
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

function snapshot(path: string): Record<string, string> {
  const files: Record<string, string> = {};
  function visit(dir: string, prefix: string) {
    for (const entry of readdirSync(dir, { withFileTypes: true }).sort((a, b) =>
      a.name.localeCompare(b.name),
    )) {
      const relative = prefix ? `${prefix}/${entry.name}` : entry.name;
      const full = join(dir, entry.name);
      if (entry.isDirectory()) visit(full, relative);
      else files[relative] = readFileSync(full, 'utf8');
    }
  }
  visit(path, '');
  return files;
}

describe('insights CLI', () => {
  test('help describes inputs and the diagnostic boundary without reading them', () => {
    const { root } = fixture();
    for (const command of ['check', 'status', 'generate']) {
      const result = run(root, command, '--help');
      expect(result.status).toBe(0);
      expect(result.stderr).toBe('');
      expect(result.stdout).toContain('--metadata <path>');
      expect(result.stdout).toContain('--base-metadata <path>');
      expect(result.stdout).toContain('non-publishable diagnostic');
      expect(result.stdout).toMatch(
        /caller assertions, not\s+proof of freshness/,
      );
    }
  });

  test('rejects malformed options before reading input', () => {
    const { root } = fixture();
    const cases = [
      [['unknown'], 'Expected check, status, generate, discover, or plan'],
      [['check', '--bogus', 'x'], 'Unknown option'],
      [['check', '--metadata'], 'Missing value'],
      [['check', '--metadata', 'a', '--metadata', 'b'], 'Duplicate option'],
      [['check', '--metadata-kind', 'trusted'], '--metadata-kind must be'],
      [['check', '--channel', 'stable'], '--channel is only valid'],
      [['generate'], '--channel is required'],
      [['generate', '--channel', 'other'], '--channel must be'],
    ] as const;
    for (const [args, message] of cases) {
      const result = run(root, ...args);
      expect(result.status).not.toBe(0);
      expect(result.stderr).toContain(message);
      expect(result.stdout).toBe('');
    }
  });

  test('explicit metadata is inventoried but freshness and a supplied base remain untrusted', () => {
    const { root, dataset, metadata } = fixture();
    for (const kind of ['committed-snapshot', 'fresh-compiled']) {
      const result = run(
        root,
        'check',
        '--metadata',
        metadata,
        '--dataset',
        dataset,
        '--metadata-kind',
        kind,
        '--base-metadata',
        metadata,
        '--base-dataset',
        dataset,
      );
      expect(result.status).not.toBe(0);
      expect(result.stderr).toBe('');
      const output = JSON.parse(result.stdout);
      expect(output.command).toBe('check');
      expect(output.metadataKind).toBe(kind);
      expect(output.report.freshness).toBe(kind);
      expect(output.report.inventory.version).toBe('fixture-1');
      expect(output.report.inventory.targets).toContainEqual({
        packageName: 'com.example.fixture',
        version: '1.2',
        versionCodes: { arm64: 12 },
        patchNames: ['Fixture patch'],
      });
      expect(output.limitations).toContain('not proof of freshness');
      expect(output.report.diagnostics).toContainEqual(
        expect.objectContaining({
          code: 'INS013',
          severity: 'warning',
          message: expect.stringContaining(`caller-labelled ${kind}`),
        }),
      );
      expect(output.report.diagnostics).toContainEqual(
        expect.objectContaining({
          code: 'INS014',
          severity: 'warning',
          message: expect.stringContaining(
            'not evidence of an approved baseline',
          ),
        }),
      );
      expect(output.report.diagnostics).toContainEqual(
        expect.objectContaining({ code: 'INS014', severity: 'error' }),
      );
      expect(
        output.report.diagnostics.some(
          (d: { code: string }) => d.code === 'INS002',
        ),
      ).toBe(false);
    }
  });

  test('invalid and absent explicit metadata fail instead of falling back', () => {
    const { root, dataset, metadata } = fixture();
    writeFileSync(metadata, '{invalid');
    const invalid = run(
      root,
      'check',
      '--metadata',
      metadata,
      '--dataset',
      dataset,
    );
    writeFileSync(
      metadata,
      JSON.stringify({ version: 'fixture-1', patches: 'invalid' }),
    );
    const malformed = run(
      root,
      'generate',
      '--metadata',
      metadata,
      '--dataset',
      dataset,
      '--channel',
      'stable',
    );
    expect(malformed.status).not.toBe(0);
    const malformedOutput = JSON.parse(malformed.stdout);
    expect(malformedOutput.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS001', severity: 'error' }),
    );
    expect(malformedOutput.diagnosticInventory).toBeUndefined();
    expect(invalid.status).not.toBe(0);
    const output = JSON.parse(invalid.stdout);
    expect(output.report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'INS001', severity: 'error' }),
    );
    const missing = run(
      root,
      'check',
      '--metadata',
      join(root, 'missing.json'),
      '--dataset',
      dataset,
    );
    expect(missing.status).not.toBe(0);
    expect(missing.stderr).toContain('missing.json');
  });

  test('status and generate report the absent baseline and emit only a non-publishable diagnostic', () => {
    const { root, dataset, metadata } = fixture();
    const before = snapshot(root);
    const status = run(
      root,
      'status',
      '--metadata',
      metadata,
      '--dataset',
      dataset,
    );
    const generate = run(
      root,
      'generate',
      '--metadata',
      metadata,
      '--dataset',
      dataset,
      '--channel',
      'dev',
    );
    const repeated = run(
      root,
      'generate',
      '--metadata',
      metadata,
      '--dataset',
      dataset,
      '--channel',
      'dev',
    );
    for (const [command, result] of [
      ['status', status],
      ['generate', generate],
    ] as const) {
      expect(result.status).not.toBe(0);
      expect(result.stderr).toBe('');
      const output = JSON.parse(result.stdout);
      expect(output.command).toBe(command);
      expect(output.report.diagnostics).toContainEqual(
        expect.objectContaining({
          code: 'INS014',
          severity: 'error',
          message: expect.stringMatching(
            /Authenticated baseline .* are not integrated/,
          ),
        }),
      );
      expect(
        output.report.diagnostics.some(
          (d: { code: string }) => d.code === 'INS002',
        ),
      ).toBe(false);
      if (command === 'status')
        expect(output.diagnosticInventory).toBeUndefined();
      expect(output.metadataKind).toBe('committed-snapshot');
      expect(output.limitations).toContain('not proof of freshness');
      expect(output.errors).toBeGreaterThan(0);
    }
    expect(repeated.status).toBe(generate.status);
    expect(repeated.stdout).toBe(generate.stdout);
    const output = JSON.parse(generate.stdout);
    const diagnostic = output.diagnosticInventory;
    expect(diagnostic.publicationEligible).toBe(false);
    expect(diagnostic.jsonSha256).toBe(
      createHash('sha256').update(diagnostic.json).digest('hex'),
    );
    expect(JSON.parse(diagnostic.json)).toMatchObject({
      kind: 'metadata-inventory-only',
      channel: 'dev',
      publicationEligible: false,
      researchClaims: 'withheld-unverified-publication-provenance',
      metadataVersion: 'fixture-1',
    });
    expect(diagnostic.csv).toContain('"metadata-inventory-only"');
    expect(diagnostic.csv).toContain(
      '"withheld-unverified-publication-provenance"',
    );
    expect(snapshot(root)).toEqual(before);
  });
});

test('historical metadata options reject malformed and duplicate digests', () => {
  const { root, dataset, metadata } = fixture();
  const digest = 'a'.repeat(64);
  const common = ['check', '--dataset', dataset, '--metadata', metadata];
  for (const value of [
    'abc=file',
    `${'A'.repeat(64)}=file`,
    `${digest}=`,
    'no-separator',
  ]) {
    const result = run(root, ...common, '--historical-metadata', value);
    expect(result.status).not.toBe(0);
    expect(result.stderr).toContain('--historical-metadata must be');
  }
  const duplicate = run(
    root,
    ...common,
    '--historical-metadata',
    `${digest}=${metadata}`,
    '--historical-metadata',
    `${digest}=${metadata}`,
  );
  expect(duplicate.status).not.toBe(0);
  expect(duplicate.stderr).toContain('Duplicate historical metadata digest');
});

test('historical metadata digest mismatch is rejected for a referenced snapshot', () => {
  const { root, dataset, metadata } = fixture();
  const digest = 'a'.repeat(64);
  const revision = 'b'.repeat(40);
  const manifest = [{ path: 'patches/example.kt', sha256: digest }];
  const closureFingerprint = sourceManifestFingerprint(manifest);
  const record: Coverage = {
    id: 'cov-com-example-fixture-001',
    packageName: 'com.example.fixture',
    patchId: 'Fixture patch',
    metadataSha256: digest,
    bundleVersion: '1.0.0',
    channel: 'stable',
    sourceRevision: revision,
    closureFingerprint,
    optionPredicate: null,
    appliesToVersions: ['1.2'],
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
  record.scopeFingerprint = coverageFingerprint(record);
  const coverage = {
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: record.packageName,
    sourceBindings: [
      {
        sourceRevision: revision,
        closureManifest: manifest,
        closureFingerprint,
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
  const appDir = join(dataset, 'apps', record.packageName);
  mkdirSync(appDir, { recursive: true });
  writeFileSync(join(appDir, 'coverage.json'), canonicalJson(coverage));
  const result = run(
    root,
    'check',
    '--dataset',
    dataset,
    '--metadata',
    metadata,
    '--historical-metadata',
    `${digest}=${metadata}`,
    '--historical-metadata',
    `${'c'.repeat(64)}=${metadata}`,
  );
  expect(result.status).not.toBe(0);
  const output = JSON.parse(result.stdout);
  expect(
    output.report.diagnostics.some(
      (d: { code: string }) => d.code === 'INS002',
    ),
  ).toBe(false);
  expect(output.report.diagnostics).toContainEqual(
    expect.objectContaining({
      code: 'INS009',
      severity: 'error',
      message: expect.stringContaining('does not match its digest'),
    }),
  );
});

const realDataset = fileURLToPath(new URL('../../insights', import.meta.url));
const realMetadata = fileURLToPath(
  new URL('../../patches-list.json', import.meta.url),
);

/** Like run, but keeps PATH so local Git reads can find the git executable. */
function runWithGit(root: string, ...args: string[]) {
  const home = mkdtempSync(join(tmpdir(), 'insights-cli-home-'));
  roots.push(home);
  return spawnSync(process.execPath, [cli, ...args], {
    cwd: root,
    encoding: 'utf8',
    timeout: 20_000,
    env: {
      ...process.env,
      HOME: home,
      XDG_CACHE_HOME: join(home, 'cache'),
      BUN_INSTALL_CACHE_DIR: join(home, 'cache', 'bun'),
      HTTP_PROXY: 'http://127.0.0.1:1',
      HTTPS_PROXY: 'http://127.0.0.1:1',
      ALL_PROXY: 'http://127.0.0.1:1',
      NO_PROXY: '',
      GIT_TERMINAL_PROMPT: '0',
    },
  });
}

function releaseFixture() {
  return {
    NOTE: 'Synthetic fixture only',
    version: '1.0.0',
    apps: [
      {
        packageName: 'com.example.fixture',
        name: 'Fixture',
        description: null,
        apkFileType: 'APK',
        appIconColor: '#000000',
        signatures: [],
        targets: [
          {
            version: '1.2',
            versionCodes: { arm64: 12 },
            isExperimental: false,
            minSdk: 21,
            description: null,
          },
        ],
        patchNames: ['Fixture patch'],
        supportedVersions: ['1.2'],
        latestSupportedVersion: '1.2',
      },
    ],
    patches: [],
  };
}

async function withReleaseRepo(
  name: string,
  run: (repo: { path: string; headOid(): string }) => Promise<void> | void,
): Promise<void> {
  await withFixtureRepo(name, async (repo) => {
    repo.write('patches-list.json', canonicalJson(releaseFixture()));
    repo.write('CHANGELOG.md', '# 1.0.0\n');
    repo.commit('chore: Release 1.0.0 [skip ci]', 1_700_000_000);
    await run(repo);
  });
}

describe('insights CLI discovery and planning', () => {
  test('discover help documents the no-fetch and no-model boundary', () => {
    const { root } = fixture();
    const result = runWithGit(root, 'discover', '--help');
    expect(result.status).toBe(0);
    expect(result.stdout).toContain('--repository-root <path>');
    expect(result.stdout).toContain('--discovery-metadata <path>');
    expect(result.stdout).toContain('--manifest <path>');
    expect(result.stdout).toContain('--write');
    expect(result.stdout).toContain('never');
    expect(result.stdout).toContain('fetch refs');
  });

  test('discover rejects malformed options and invalid head revisions', () => {
    const { root } = fixture();
    for (const [args, message] of [
      [['discover', '--bogus', 'x'], 'Unknown option'],
      [
        ['discover', '--head-revision', 'not-an-oid'],
        '--head-revision must be a full lowercase 40-hex commit ID',
      ],
      [['plan', '--discovery-metadata', 'x'], 'only valid for discover'],
      [['plan', '--write'], 'only valid for discover'],
      [['check', '--manifest', 'x'], 'only valid for plan or status'],
      [['status', '--manifest'], 'Missing value'],
    ] as const) {
      const result = runWithGit(root, ...args);
      expect(result.status).not.toBe(0);
      expect(result.stderr).toContain(message);
    }
  });

  test('discover is read-only, deterministic, and never writes without --write', async () => {
    const { root } = fixture();
    const before = snapshot(realDataset);
    await withReleaseRepo('cli-discover', async (repo) => {
      const args = [
        'discover',
        '--repository-root',
        repo.path,
        '--head-revision',
        repo.headOid(),
        '--dataset',
        realDataset,
        '--metadata',
        realMetadata,
        '--discovery-metadata',
        'patches-list.json',
      ];
      const first = runWithGit(root, ...args);
      const second = runWithGit(root, ...args);
      expect(first.status).toBe(0);
      expect(first.stderr).toBe('');
      expect(first.stdout).toBe(second.stdout);
      const output = JSON.parse(first.stdout);
      expect(output.command).toBe('discover');
      expect(output.discovery.authority).toBe('deterministic-local');
      expect(output.discovery.limitations).toContain('shallow');
      expect(output.discovery.report.repository.headRevision).toBe(
        repo.headOid(),
      );
      expect(output.discoveryWrite).toBeUndefined();
    });
    expect(snapshot(realDataset)).toEqual(before);
  });

  test('discover --write writes only into a temp dataset copy and plan reads it', async () => {
    const { root } = fixture();
    const dataset = join(root, 'dataset');
    cpSync(realDataset, dataset, { recursive: true });
    const manifestPath = join(dataset, 'historical', 'backfill-manifest.json');
    // The canonical dataset ships a manifest built from the real repository.
    // Remove it here so the first --write exercises creating a manifest from
    // absence, and the second exercises an unchanged repeat.
    rmSync(manifestPath, { force: true });
    await withReleaseRepo('cli-write', async (repo) => {
      const args = [
        'discover',
        '--repository-root',
        repo.path,
        '--head-revision',
        repo.headOid(),
        '--dataset',
        dataset,
        '--metadata',
        realMetadata,
        '--write',
      ];
      const first = runWithGit(root, ...args);
      expect(first.status).toBe(0);
      const firstOutput = JSON.parse(first.stdout);
      expect(firstOutput.discoveryWrite).toMatchObject({
        path: manifestPath,
        previousDigest: null,
        changed: true,
      });
      expect(existsSync(manifestPath)).toBe(true);
      const written = readFileSync(manifestPath, 'utf8');
      expect(createHash('sha256').update(written).digest('hex')).toBe(
        firstOutput.discoveryWrite.newDigest,
      );

      const second = runWithGit(root, ...args);
      const secondOutput = JSON.parse(second.stdout);
      expect(secondOutput.discoveryWrite.changed).toBe(false);
      expect(secondOutput.discoveryWrite.previousDigest).toBe(
        secondOutput.discoveryWrite.newDigest,
      );
      expect(readFileSync(manifestPath, 'utf8')).toBe(written);

      const plan = runWithGit(
        root,
        'plan',
        '--dataset',
        dataset,
        '--manifest',
        manifestPath,
        '--metadata',
        realMetadata,
      );
      expect(plan.status).toBe(0);
      expect(plan.stderr).toBe('');
      const planOutput = JSON.parse(plan.stdout);
      expect(planOutput.plan.authority).toBe('deterministic-local');
      expect(planOutput.plan.dryRun).toBe(true);
      expect(planOutput.plan.tasks.length).toBeGreaterThan(0);
      expect(planOutput.plan.summary.total).toBe(planOutput.plan.tasks.length);
      expect(planOutput.plan.summary.missing).toBe(
        planOutput.plan.tasks.filter(
          (task: { status: string }) => task.status === 'missing',
        ).length,
      );
      expect(planOutput.plan.tasks).toContainEqual(
        expect.objectContaining({
          packageName: 'com.example.fixture',
          version: '1.2',
          status: 'missing',
        }),
      );
    });
    expect(existsSync(manifestPath)).toBe(true);
  });

  test('plan without a manifest names the expected path and fails', () => {
    const { root } = fixture();
    const missing = join(root, 'missing-manifest.json');
    const result = runWithGit(
      root,
      'plan',
      '--dataset',
      realDataset,
      '--manifest',
      missing,
      '--metadata',
      realMetadata,
    );
    expect(result.status).not.toBe(0);
    expect(result.stdout).toBe('');
    expect(result.stderr).toContain('Backfill manifest not found');
    expect(result.stderr).toContain(missing);
  });

  test('status --manifest includes only the plan summary counts', async () => {
    const { root } = fixture();
    const dataset = join(root, 'dataset');
    cpSync(realDataset, dataset, { recursive: true });
    await withReleaseRepo('cli-status-plan', async (repo) => {
      const discover = runWithGit(
        root,
        'discover',
        '--repository-root',
        repo.path,
        '--head-revision',
        repo.headOid(),
        '--dataset',
        dataset,
        '--metadata',
        realMetadata,
        '--write',
      );
      expect(discover.status).toBe(0);
      const manifestPath = join(
        dataset,
        'historical',
        'backfill-manifest.json',
      );
      const status = runWithGit(
        root,
        'status',
        '--dataset',
        dataset,
        '--metadata',
        realMetadata,
        '--manifest',
        manifestPath,
      );
      const output = JSON.parse(status.stdout);
      expect(output.planSummary).toMatchObject({
        total: 1,
        missing: 1,
        stale: 0,
        upToDate: 0,
        unresolved: 0,
        reviewed: 0,
        unreviewed: 1,
        estimatedWorkUnits: expect.any(Number),
      });
      expect(output.plan).toBeUndefined();
    });
  });
});
