import { afterEach, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import {
  cpSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { canonicalJson } from './canonical';
import { channelForRef } from './release-gate';
import type {
  BackfillManifest,
  BackfillTarget,
  RepositoryScope,
} from './historical-types';
import { packageSlug, versionSlug } from './ids';

const repositoryRoot = fileURLToPath(new URL('../../', import.meta.url));
const cli = fileURLToPath(new URL('./release-gate.ts', import.meta.url));
const packageName = 'com.sidelineswap.android';
const versionName = '2.3.2';
const datasetCommit = 'a'.repeat(40);
const roots: string[] = [];

afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});

const repository: RepositoryScope = {
  headRevision: datasetCommit,
  headTree: 'b'.repeat(40),
  shallow: false,
  complete: true,
  commitCount: 1,
  roots: ['c'.repeat(40)],
  heads: [{ name: 'refs/heads/main', oid: datasetCommit }],
  tags: [],
  missingBlobCount: 0,
};

function target(): BackfillTarget {
  return {
    id: `bf-${packageSlug(packageName)}-${versionSlug(versionName)}`,
    packageName,
    version: versionName,
    versionCode: null,
    variant: null,
    channels: ['dev', 'stable'],
    sourceRevision: 'd'.repeat(40),
    snapshotBlobOid: null,
    metadataSha256: null,
    chronology: {
      firstCommitIndex: 1,
      lastCommitIndex: null,
      firstCommitTime: 1_700_000_000,
    },
    predecessor: null,
    supportIntervals: [],
    evidenceKinds: ['release-metadata'],
    evidenceAvailability: 'full',
    classification: 'current',
    provenance: [],
  };
}

const minimalEnvironment = {
  PATH: '',
  XDG_CACHE_HOME: '/nonexistent',
  BUN_INSTALL_CACHE_DIR: '/nonexistent',
  GIT_CONFIG_NOSYSTEM: '1',
  GIT_CONFIG_GLOBAL: '/dev/null',
  HTTP_PROXY: 'http://127.0.0.1:1',
  HTTPS_PROXY: 'http://127.0.0.1:1',
  ALL_PROXY: 'http://127.0.0.1:1',
  NO_PROXY: '',
};

function fixture(options: { headRevision?: string } = {}) {
  const root = mkdtempSync(join(tmpdir(), 'insights-release-gate-'));
  const home = mkdtempSync(join(tmpdir(), 'insights-release-gate-home-'));
  roots.push(root, home);
  const dataset = join(root, 'insights');
  cpSync(join(repositoryRoot, 'insights'), dataset, {
    recursive: true,
  });
  const put = (path: string, value: unknown) => {
    const full = join(root, path);
    mkdirSync(dirname(full), { recursive: true });
    writeFileSync(full, canonicalJson(value));
    return full;
  };
  const metadata = put('metadata.json', {
    version: '1.0.0',
    patches: [
      {
        name: 'Synthetic patch',
        category: 'Privacy',
        options: [],
        compatiblePackages: [
          {
            packageName,
            targets: [{ version: versionName, versionCodes: null }],
          },
        ],
      },
    ],
  });
  const manifest: BackfillManifest = {
    kind: 'insights-backfill-manifest',
    manifestVersion: 1,
    repository: {
      ...repository,
      headRevision: options.headRevision ?? datasetCommit,
    },
    targets: [target()],
    unresolved: [],
  };
  const manifestPath = put('backfill-manifest.json', manifest);
  const exportPath = put('export.json', {
    schemaVersion: 1,
    kind: 'metadata-inventory-only',
    channel: 'stable',
    targets: [{ packageName, version: versionName }],
  });
  const run = (...args: string[]) =>
    spawnSync(
      process.execPath,
      [
        cli,
        '--dataset',
        dataset,
        '--metadata',
        metadata,
        '--manifest',
        manifestPath,
        ...args,
      ],
      {
        cwd: root,
        encoding: 'utf8',
        timeout: 10_000,
        env: { ...minimalEnvironment, HOME: home },
      },
    );
  return {
    root,
    dataset,
    metadata,
    manifestPath,
    exportPath,
    put,
    run,
  };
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

function revisionRepo(): {
  root: string;
  base: string;
  unrelated: string;
  research: string;
  orphan: string;
} {
  const root = mkdtempSync(join(tmpdir(), 'insights-release-git-'));
  roots.push(root);
  const env = {
    ...process.env,
    HOME: root,
    GIT_CONFIG_NOSYSTEM: '1',
    GIT_CONFIG_GLOBAL: '/dev/null',
    GIT_AUTHOR_NAME: 'Fixture',
    GIT_AUTHOR_EMAIL: 'fixture@example.invalid',
    GIT_COMMITTER_NAME: 'Fixture',
    GIT_COMMITTER_EMAIL: 'fixture@example.invalid',
  };
  const git = (...args: string[]) => {
    const result = spawnSync('git', ['-C', root, ...args], {
      encoding: 'utf8',
      env,
    });
    if (result.error || result.status !== 0)
      throw new Error(
        `git ${args.join(' ')} failed: ${result.error?.message ?? result.stderr}`,
      );
    return result.stdout.trim();
  };
  const write = (path: string, content: string) => {
    const full = join(root, path);
    mkdirSync(dirname(full), { recursive: true });
    writeFileSync(full, content);
  };
  const commit = (message: string) => {
    git('add', '-A');
    git('commit', '--quiet', '--allow-empty', '-m', message);
    return git('rev-parse', 'HEAD');
  };
  git('init', '--initial-branch=main', '--quiet');
  write('insights/keep.md', 'base');
  const base = commit('base');
  write('docs/unrelated.md', 'unrelated');
  const unrelated = commit('unrelated release work');
  write('insights/keep.md', 'changed');
  const research = commit('research change');
  git('checkout', '--orphan', 'other', '--quiet');
  git('rm', '-rf', '--ignore-unmatch', '.');
  write('other.txt', 'other root');
  const orphan = commit('other root');
  return { root, base, unrelated, research, orphan };
}

describe('release research/bundle consistency gate', () => {
  test('a clean dataset, matching manifest and matching export pass', () => {
    const { root, run, exportPath } = fixture();
    const before = snapshot(root);
    const result = run(
      '--dataset-commit',
      datasetCommit,
      '--channel',
      'stable',
      '--export',
      exportPath,
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(0);
    const report = JSON.parse(result.stdout);
    expect(report.ok).toBe(true);
    expect(report.diagnostics).toEqual([]);
    expect(report.kind).toBe('insights-release-gate');
    expect(report.metadataVersion).toBe('1.0.0');
    expect(report.counts).toEqual({
      metadataTargets: 1,
      currentMetadataTargets: 1,
      researchedCurrentTargets: 1,
      backlogCurrentTargets: 0,
      exportEntries: 1,
    });
    expect(report.limitations).toMatch(/offline|does not authenticate/i);
    expect(snapshot(root)).toEqual(before);
  });

  test('a current target missing research under a researched package fails', () => {
    const { dataset, run } = fixture();
    rmSync(join(dataset, 'apps', packageName, versionName), {
      recursive: true,
    });
    const result = run('--dataset-commit', datasetCommit);
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(1);
    const report = JSON.parse(result.stdout);
    expect(report.ok).toBe(false);
    expect(report.diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'REL005',
        packageName,
        version: versionName,
      }),
    );
    expect(report.diagnostics[0].remediation).toMatch(/observations\.json/i);
  });

  test('an ancestor release commit with no insights changes passes', () => {
    const repo = revisionRepo();
    const { run } = fixture({ headRevision: repo.base });
    const result = run(
      '--dataset-commit',
      repo.unrelated,
      '--repository-root',
      repo.root,
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(0);
    expect(JSON.parse(result.stdout).ok).toBe(true);
  });

  test('a descendant commit that changed insights research fails', () => {
    const repo = revisionRepo();
    const { run } = fixture({ headRevision: repo.base });
    const result = run(
      '--dataset-commit',
      repo.research,
      '--repository-root',
      repo.root,
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(1);
    const report = JSON.parse(result.stdout);
    expect(report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'REL004' }),
    );
    expect(report.diagnostics[0].message).toContain('insights/keep.md');
    expect(report.diagnostics[0].remediation).toContain(
      'insights:discover --write',
    );
  });

  test('a non-ancestor verified commit fails closed', () => {
    const repo = revisionRepo();
    const { run } = fixture({ headRevision: repo.base });
    const result = run(
      '--dataset-commit',
      repo.orphan,
      '--repository-root',
      repo.root,
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(1);
    expect(JSON.parse(result.stdout).diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'REL004',
        message: expect.stringContaining('not an ancestor'),
      }),
    );
  });

  test('an unavailable commit or repository fails closed', () => {
    const repo = revisionRepo();
    const { run, root } = fixture({ headRevision: repo.base });
    const missingCommit = run(
      '--dataset-commit',
      'e'.repeat(40),
      '--repository-root',
      repo.root,
    );
    expect(missingCommit.status).toBe(1);
    expect(JSON.parse(missingCommit.stdout).diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'REL004',
        message: expect.stringContaining('unavailable'),
      }),
    );
    const missingRoot = run(
      '--dataset-commit',
      repo.unrelated,
      '--repository-root',
      join(root, 'absent-repository'),
    );
    expect(missingRoot.status).toBe(1);
    expect(JSON.parse(missingRoot.stdout).diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'REL004',
        message: expect.stringContaining('does not exist'),
      }),
    );
  });

  test('an export channel mismatch fails', () => {
    const { put, run } = fixture();
    const result = run(
      '--dataset-commit',
      datasetCommit,
      '--channel',
      'stable',
      '--export',
      put('export-dev.json', {
        schemaVersion: 1,
        kind: 'metadata-inventory-only',
        channel: 'dev',
        targets: [{ packageName, version: versionName }],
      }),
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(1);
    const report = JSON.parse(result.stdout);
    expect(report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'REL007' }),
    );
    expect(report.diagnostics[0].message).toMatch(/channel/i);
  });

  test('stable and prerelease refs are the only channel authorities', () => {
    expect(channelForRef('refs/heads/release/main')).toBe('stable');
    expect(channelForRef('refs/heads/release/dev')).toBe('dev');
    expect(channelForRef('refs/heads/main')).toBeNull();
    expect(channelForRef('refs/heads/dev')).toBeNull();
  });

  test('an export channel mismatch is refused in both directions from the ref', () => {
    const { put, run } = fixture();
    // Stable export on the prerelease branch.
    const devRef = run(
      '--dataset-commit',
      datasetCommit,
      '--ref',
      'refs/heads/release/dev',
      '--export',
      put('export-stable.json', {
        schemaVersion: 1,
        kind: 'metadata-inventory-only',
        channel: 'stable',
        targets: [{ packageName, version: versionName }],
      }),
    );
    expect(devRef.error).toBeUndefined();
    expect(devRef.status).toBe(1);
    expect(JSON.parse(devRef.stdout).diagnostics).toContainEqual(
      expect.objectContaining({ code: 'REL007' }),
    );

    // Prerelease export on the stable branch.
    const stableRef = run(
      '--dataset-commit',
      datasetCommit,
      '--ref',
      'refs/heads/release/main',
      '--export',
      put('export-dev-2.json', {
        schemaVersion: 1,
        kind: 'metadata-inventory-only',
        channel: 'dev',
        targets: [{ packageName, version: versionName }],
      }),
    );
    expect(stableRef.error).toBeUndefined();
    expect(stableRef.status).toBe(1);
    expect(JSON.parse(stableRef.stdout).diagnostics).toContainEqual(
      expect.objectContaining({ code: 'REL007' }),
    );
  });

  test('a non-release ref is a usage error', () => {
    const { run } = fixture();
    const result = run('--ref', 'refs/heads/main');
    expect(result.status).toBe(2);
    expect(result.stderr).toMatch(/release\/main|release\/dev/);
  });

  test('an export entry absent from the dataset fails', () => {
    const { put, run } = fixture();
    const result = run(
      '--dataset-commit',
      datasetCommit,
      '--channel',
      'stable',
      '--export',
      put('export-missing.json', {
        channel: 'stable',
        targets: [{ packageName: 'org.example.absent', version: '9.9.9' }],
      }),
    );
    expect(result.status).toBe(1);
    expect(JSON.parse(result.stdout).diagnostics).toContainEqual(
      expect.objectContaining({
        code: 'REL008',
        packageName: 'org.example.absent',
      }),
    );
  });

  test('a malformed export fails closed', () => {
    const { root, run } = fixture();
    const exportPath = join(root, 'broken-export.json');
    writeFileSync(exportPath, '{');
    const result = run(
      '--dataset-commit',
      datasetCommit,
      '--channel',
      'stable',
      '--export',
      exportPath,
    );
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(1);
    expect(JSON.parse(result.stdout).diagnostics).toContainEqual(
      expect.objectContaining({ code: 'REL006' }),
    );
  });

  test('a missing manifest fails closed rather than passing by default', () => {
    const { manifestPath, run } = fixture();
    rmSync(manifestPath);
    const result = run('--dataset-commit', datasetCommit);
    expect(result.error).toBeUndefined();
    expect(result.status).toBe(1);
    const report = JSON.parse(result.stdout);
    expect(report.ok).toBe(false);
    expect(report.diagnostics).toContainEqual(
      expect.objectContaining({ code: 'REL003' }),
    );
  });

  test('usage errors exit 2 without a JSON report', () => {
    const { run } = fixture();
    const missingChannel = run('--export', 'export.json');
    expect(missingChannel.status).toBe(2);
    expect(missingChannel.stdout).toBe('');
    expect(missingChannel.stderr).toContain('--channel is required');
    const badOption = run('--unknown');
    expect(badOption.status).toBe(2);
    expect(badOption.stderr).toContain('Unknown option');
    const badCommit = run('--dataset-commit', 'not-a-commit');
    expect(badCommit.status).toBe(2);
    expect(badCommit.stderr).toContain('40-hex');
  });
});
