import { describe, expect, test } from 'bun:test';
import { createHash } from 'node:crypto';
import { rmSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { canonicalJson } from './canonical';
import { discoverHistory } from './discovery';
import { withFixtureRepo } from './git-fixtures';

const APP_PREFIX = 'patches/src/main/kotlin/app/aidan/patches';
const appFile = (app: string, file: string): string =>
  `${APP_PREFIX}/${app}/${file}`;
const constantsPath = (app: string): string =>
  appFile(app, 'shared/Constants.kt');

function compatibilitySource(options: {
  app: string;
  packageName: string;
  packageExpr?: string;
  versions: string[];
  versionExprs?: string[];
  wrapper?: boolean;
}): string {
  const packageExpr =
    options.packageExpr ?? `${options.app.toUpperCase()}_PACKAGE_NAME`;
  const versionExprs =
    options.versionExprs ?? options.versions.map((v) => `"${v}"`);
  const body = `package app.aidan.patches.${options.app}.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

const val ${options.app.toUpperCase()}_PACKAGE_NAME = "${options.packageName}"

val COMPATIBILITY_${options.app.toUpperCase()} = Compatibility(
    name = "${options.app}",
    packageName = ${packageExpr},
    apkFileType = ApkFileType.APK,
    appIconColor = 0x112233,
    targets = listOf(
${versionExprs.map((expr) => `        AppTarget(version = ${expr}, minSdk = 24)`).join(',\n')}
    )
)`;
  if (!options.wrapper) return body;
  return body
    .replace(
      `package app.aidan.patches.${options.app}.shared`,
      `package app.aidan.patches.${options.app}.shared

internal object Constants {`,
    )
    .replace(/\n\)$/u, '\n)\n}');
}

const historicalTarget = (
  version: string,
  versionCodes: Record<string, number> | null = null,
) => ({
  version,
  versionCodes,
  isExperimental: false,
  minSdk: 24,
  description: null,
});

function historicalMetadata(
  version: string,
  patches: Array<{ name: string; packageName: string; targets: unknown[] }>,
): string {
  return JSON.stringify(
    {
      NOTE: 'generated',
      version,
      patches: patches.map((patch) => ({
        name: patch.name,
        description: null,
        default: true,
        category: null,
        dependencies: [],
        compatiblePackages: [
          {
            packageName: patch.packageName,
            name: 'App',
            description: null,
            apkFileType: 'APK',
            appIconColor: '#000000',
            signatures: null,
            targets: patch.targets,
          },
        ],
        options: [],
      })),
    },
    null,
    2,
  );
}

function currentMetadata(
  version: string,
  apps: Array<{
    packageName: string;
    versions: string[];
    versionCodes?: Array<Record<string, number> | null>;
  }>,
): string {
  return JSON.stringify(
    {
      NOTE: 'generated',
      version,
      apps: apps.map((app) => ({
        packageName: app.packageName,
        name: 'App',
        description: null,
        apkFileType: 'APK',
        appIconColor: '#000000',
        signatures: null,
        targets: app.versions.map((targetVersion, index) =>
          historicalTarget(targetVersion, app.versionCodes?.[index] ?? null),
        ),
        patchNames: ['Patch'],
        supportedVersions: app.versions,
        latestSupportedVersion: app.versions[app.versions.length - 1],
      })),
      patches: [],
    },
    null,
    2,
  );
}

describe('insights discovery', () => {
  test('records the commit graph, release channels, refs and snapshot dedup', async () => {
    await withFixtureRepo('graph', (repo) => {
      repo.git(['config', 'tag.gpgSign', 'false']);
      repo.write(
        'patches-list.json',
        historicalMetadata('1.0.0', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [historicalTarget('1.0.0')],
          },
        ]),
      );
      repo.write(
        constantsPath('alpha'),
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
        }),
      );
      repo.write(
        'docs/alpha/patches.md',
        '# Alpha\n\nSupported target: **1.0.0** (`com.example.alpha`).\n',
      );
      const stable = repo.commit(
        'chore: Release v1.0.0 [skip ci]',
        1_700_000_100,
      );
      repo.tag('v1.0.0');
      repo.write(
        appFile('alpha', 'patches/Alpha.kt'),
        'package app.aidan.patches.alpha.patches\n',
      );
      const feature = repo.commit(
        'feat(alpha): add a second entry point',
        1_700_000_200,
      );
      repo.branch('release/dev');
      repo.checkout('release/dev');
      repo.write(
        'patches-list.json',
        historicalMetadata('1.1.0-dev.1', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [historicalTarget('1.1.0')],
          },
        ]),
      );
      repo.write(
        constantsPath('alpha'),
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['1.1.0'],
        }),
      );
      const devRelease = repo.commit(
        'chore: Release v1.1.0-dev.1 [skip ci]',
        1_700_000_300,
      );
      repo.tag('v1.1.0-dev.1');

      const report = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: devRelease,
      });

      expect(report.repository.headRevision).toBe(devRelease);
      expect(report.repository.headTree).toBe(repo.treeOid(devRelease));
      expect(report.repository.headTree).not.toBe(devRelease);
      expect(report.repository.shallow).toBe(false);
      expect(report.repository.complete).toBe(true);
      expect(report.repository.commitCount).toBe(3);
      expect(report.repository.roots).toEqual([stable]);
      expect(report.repository.heads).toEqual([
        { name: 'main', oid: feature },
        { name: 'release/dev', oid: devRelease },
      ]);
      expect(report.repository.tags).toEqual([
        { name: 'v1.0.0', oid: stable },
        { name: 'v1.1.0-dev.1', oid: devRelease },
      ]);
      expect(report.repository.missingBlobCount).toBe(0);

      expect(report.commits.map((commit) => commit.oid)).toEqual([
        stable,
        feature,
        devRelease,
      ]);
      expect(report.commits.map((commit) => commit.commitIndex)).toEqual([
        0, 1, 2,
      ]);
      expect(report.commits.map((commit) => commit.isReleaseCommit)).toEqual([
        true,
        false,
        true,
      ]);
      expect(report.commits.map((commit) => commit.releaseChannel)).toEqual([
        'stable',
        null,
        'dev',
      ]);
      expect(report.commits[0].releaseVersion).toBe('v1.0.0');
      expect(report.commits[2].commitTime).toBe(1_700_000_300);
      expect(report.commits[1].subject).toBe(
        'feat(alpha): add a second entry point',
      );
      expect(report.commits[2].parents).toEqual([feature]);

      expect(report.snapshots).toHaveLength(2);
      const stableBlob = repo
        .git(['rev-parse', `${stable}:patches-list.json`])
        .toString('utf8')
        .trim();
      expect(report.snapshots[0].blobOid).toBe(stableBlob);
      expect(report.snapshots[0].metadataSha256).toBe(
        createHash('sha256')
          .update(repo.git(['cat-file', 'blob', stableBlob]))
          .digest('hex'),
      );
      expect(report.snapshots[0].version).toBe('1.0.0');
      expect(report.snapshots[0].channel).toBe('stable');
      expect(report.snapshots[0].tagName).toBe('v1.0.0');
      expect(report.snapshots[0].revisions).toEqual([stable, feature]);
      expect(report.snapshots[0].apps).toEqual([
        {
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
          versionCodes: null,
          patchNames: ['Alpha Patch'],
        },
      ]);
      expect(report.snapshots[1].version).toBe('1.1.0-dev.1');
      expect(report.snapshots[1].channel).toBe('dev');
      expect(report.snapshots[1].tagName).toBe('v1.1.0-dev.1');
      expect(report.snapshots[1].revisions).toEqual([devRelease]);

      expect(report.declarations).toHaveLength(2);
      expect(report.declarations.map((entry) => entry.revision)).toEqual([
        stable,
        devRelease,
      ]);
      expect(report.declarations.map((entry) => entry.versions)).toEqual([
        ['1.0.0'],
        ['1.1.0'],
      ]);
      expect(report.declarations[0].packageName).toBe('com.example.alpha');
      expect(report.declarations[0].compatObject).toBe('COMPATIBILITY_ALPHA');
      expect(report.declarations[0].unresolvedVersions).toEqual([]);
      expect(report.declarations[0].lines).toEqual({ start: 9, end: 17 });

      expect(report.docs).toHaveLength(2);
      expect(report.docs[0]).toMatchObject({
        revision: stable,
        path: 'docs/alpha/patches.md',
        versions: ['1.0.0'],
        packageNameHint: 'com.example.alpha',
        lines: { start: 3, end: 3 },
      });
      expect(report.scopedCommits).toEqual([
        {
          oid: feature,
          subject: 'feat(alpha): add a second entry point',
          packageName: 'com.example.alpha',
          kinds: ['alpha', 'feat'],
          paths: [appFile('alpha', 'patches/Alpha.kt')],
          renames: [],
        },
      ]);
      expect(report.diagnostics).toEqual([]);
    });
  });

  test('deduplicates one metadata blob across a release and its backmerges', async () => {
    await withFixtureRepo('backmerge', (repo) => {
      repo.write('patches-list.json', historicalMetadata('1.0.0', []));
      repo.write(
        constantsPath('alpha'),
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
        }),
      );
      repo.commit('feat(alpha): initial app', 1_700_000_100);
      repo.branch('dev');
      repo.branch('release/dev');
      repo.checkout('release/dev');
      repo.write('patches-list.json', historicalMetadata('1.1.0-dev.1', []));
      const release = repo.commit(
        'chore: Release v1.1.0-dev.1 [skip ci]',
        1_700_000_200,
      );
      repo.checkout('dev');
      const backmerge = repo.merge(
        'chore: Merge release/dev into dev',
        release,
        1_700_000_300,
      );
      repo.checkout('main');
      const merge = repo.merge(
        'Merge branch dev into main',
        backmerge,
        1_700_000_400,
      );

      const report = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: merge,
      });

      expect(report.snapshots).toHaveLength(1);
      expect(report.snapshots[0].version).toBe('1.1.0-dev.1');
      expect(report.snapshots[0].channel).toBe('dev');
      expect(report.snapshots[0].tagName).toBeNull();
      expect(report.snapshots[0].revisions).toEqual([
        release,
        backmerge,
        merge,
      ]);
      expect(
        report.snapshots[0].revisions.map(
          (oid) =>
            report.commits.find((commit) => commit.oid === oid)!.commitIndex,
        ),
      ).toEqual([1, 2, 3]);
      expect(report.declarations.map((entry) => entry.revision)).toEqual([
        release,
        merge,
      ]);
    });
  });

  test('parses both generated inventory shapes and reports unparseable and conflicting data', async () => {
    await withFixtureRepo('metadata', (repo) => {
      repo.write(
        'patches-list.json',
        historicalMetadata('1.0.0', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [
              historicalTarget('1.0.0', {
                'arm64-v8a': 100,
                'armeabi-v7a': 100,
              }),
            ],
          },
          {
            name: 'Beta Patch',
            packageName: 'com.example.beta',
            targets: [historicalTarget('2.0.0', { first: 1, second: 2 })],
          },
        ]),
      );
      const first = repo.commit(
        'chore: Release v1.0.0 [skip ci]',
        1_700_000_100,
      );
      repo.write(
        'patches-list.json',
        currentMetadata('1.1.0', [
          {
            packageName: 'com.example.alpha',
            versions: ['1.0.0'],
            versionCodes: [{ 'arm64-v8a': 101 }],
          },
        ]),
      );
      const second = repo.commit(
        'chore: Release v1.1.0 [skip ci]',
        1_700_000_200,
      );
      repo.write(
        'patches-list.json',
        JSON.stringify({
          version: '1.2.0',
          apps: [{ packageName: 'com.example.alpha', targets: 'invalid' }],
        }),
      );
      const third = repo.commit(
        'chore: Release v1.2.0 [skip ci]',
        1_700_000_300,
      );

      const report = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: third,
      });

      expect(report.snapshots.map((snapshot) => snapshot.version)).toEqual([
        '1.0.0',
        '1.1.0',
        null,
      ]);
      expect(report.snapshots[0].apps).toEqual([
        {
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
          versionCodes: { '1.0.0': 100 },
          patchNames: ['Alpha Patch'],
        },
        {
          packageName: 'com.example.beta',
          versions: ['2.0.0'],
          versionCodes: null,
          patchNames: ['Beta Patch'],
        },
      ]);
      expect(report.snapshots[1].apps).toEqual([
        {
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
          versionCodes: { '1.0.0': 101 },
          patchNames: ['Patch'],
        },
      ]);
      expect(report.snapshots[2].apps).toBeNull();
      expect(report.snapshots[2].channel).toBeNull();
      expect(report.snapshots[2].tagName).toBeNull();

      expect(report.diagnostics.map((diagnostic) => diagnostic.code)).toEqual([
        'DISCOVERY_METADATA_UNPARSEABLE',
        'DISCOVERY_VERSION_CODE_UNRESOLVED',
        'DISCOVERY_VERSION_CODE_UNRESOLVED',
      ]);
      const unparseable = report.diagnostics.find(
        (diagnostic) => diagnostic.code === 'DISCOVERY_METADATA_UNPARSEABLE',
      )!;
      expect(unparseable.revision).toBe(third);
      const ambiguous = report.diagnostics.find((diagnostic) =>
        diagnostic.message.includes(
          'Multiple version codes for com.example.beta 2.0.0',
        ),
      )!;
      expect(ambiguous.revision).toBe(first);
      const conflict = report.diagnostics.find((diagnostic) =>
        diagnostic.message.includes(
          'Conflicting version codes for com.example.alpha 1.0.0: 100 and 101',
        ),
      )!;
      expect(conflict.revision).toBe(second);
    });
  });

  test('resolves Kotlin constants within a tree and reports unresolved references', async () => {
    await withFixtureRepo('constants', (repo) => {
      repo.write('patches-list.json', historicalMetadata('1.0.0', []));
      repo.write(
        appFile('alpha', 'shared/Targets.kt'),
        'package app.aidan.patches.alpha.shared\n\ninternal const val ALPHA_VERSION = "1.2.3"\n',
      );
      repo.write(
        constantsPath('alpha'),
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['1.2.3'],
          versionExprs: ['ALPHA_VERSION'],
        }),
      );
      repo.write(
        constantsPath('beta'),
        compatibilitySource({
          app: 'beta',
          packageName: 'com.example.beta',
          versions: [],
          versionExprs: ['MISSING_VERSION'],
        }),
      );
      repo.write(
        constantsPath('gamma'),
        compatibilitySource({
          app: 'gamma',
          packageName: 'com.example.gamma',
          packageExpr: 'MISSING_PACKAGE_NAME',
          versions: ['9.9.9'],
        }),
      );
      repo.write(
        constantsPath('delta'),
        compatibilitySource({
          app: 'delta',
          packageName: 'com.example.delta',
          versions: ['3.0.0'],
          wrapper: true,
        }),
      );
      const release = repo.commit(
        'chore: Release v1.0.0 [skip ci]',
        1_700_000_100,
      );

      const report = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: release,
      });

      expect(report.declarations.map((entry) => entry.path)).toEqual([
        constantsPath('alpha'),
        constantsPath('beta'),
        constantsPath('delta'),
        constantsPath('gamma'),
      ]);
      const alpha = report.declarations[0];
      expect(alpha.packageName).toBe('com.example.alpha');
      expect(alpha.versions).toEqual(['1.2.3']);
      expect(alpha.unresolvedVersions).toEqual([]);
      expect(alpha.lines).not.toBeNull();
      expect(alpha.lines!.start).toBeLessThan(alpha.lines!.end);

      const beta = report.declarations[1];
      expect(beta.packageName).toBe('com.example.beta');
      expect(beta.versions).toEqual([]);
      expect(beta.unresolvedVersions).toEqual(['MISSING_VERSION']);

      const delta = report.declarations[2];
      expect(delta.compatObject).toBe('COMPATIBILITY_DELTA');
      expect(delta.packageName).toBe('com.example.delta');
      expect(delta.versions).toEqual(['3.0.0']);

      const gamma = report.declarations[3];
      expect(gamma.packageName).toBeNull();
      expect(gamma.versions).toEqual(['9.9.9']);

      const unresolved = report.diagnostics.filter(
        (diagnostic) => diagnostic.code === 'DISCOVERY_DECLARATION_UNRESOLVED',
      );
      expect(unresolved).toHaveLength(2);
      expect(unresolved.map((diagnostic) => diagnostic.path)).toEqual([
        constantsPath('beta'),
        constantsPath('gamma'),
      ]);
      expect(unresolved[0].message).toContain('MISSING_VERSION');
      expect(unresolved[1].message).toContain('package name reference');
    });
  });

  test('extracts docs versions and package hints without trusting negated support', async () => {
    await withFixtureRepo('docs', (repo) => {
      repo.write('patches-list.json', historicalMetadata('1.0.0', []));
      repo.write(
        'docs/alpha/patches.md',
        [
          '# Alpha Patch Specifications',
          '',
          'Supported target: **1.2.3** (`com.example.alpha`, version code 100).',
          '',
          'Older 1.0.0 is no longer supported.',
          '',
        ].join('\n'),
      );
      repo.write(
        'docs/alpha/architecture.md',
        [
          '# Alpha architecture',
          '',
          'Packages `com.example.alpha` and `com.example.other` are involved.',
          '',
        ].join('\n'),
      );
      repo.write(
        'docs/beta/patches.md',
        '# Beta\n\nSupported Versions: `1.0.0`, `2.0.0`.\n',
      );
      repo.write(
        'docs/beta/notes.md',
        'Supported 8.8.8 for com.example.note\n',
      );
      const release = repo.commit(
        'chore: Release v1.0.0 [skip ci]',
        1_700_000_100,
      );

      const report = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: release,
      });

      expect(report.docs).toEqual([
        {
          revision: release,
          path: 'docs/alpha/architecture.md',
          lines: null,
          versions: [],
          packageNameHint: null,
        },
        {
          revision: release,
          path: 'docs/alpha/patches.md',
          lines: { start: 3, end: 3 },
          versions: ['1.2.3'],
          packageNameHint: 'com.example.alpha',
        },
        {
          revision: release,
          path: 'docs/beta/patches.md',
          lines: { start: 3, end: 3 },
          versions: ['1.0.0', '2.0.0'],
          packageNameHint: null,
        },
      ]);
    });
  });

  test('reports scoped commits, conventional kinds, renames and ambiguous rename targets', async () => {
    await withFixtureRepo('renames', (repo) => {
      repo.write('patches-list.json', historicalMetadata('1.0.0', []));
      repo.write(
        constantsPath('alpha'),
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
        }),
      );
      repo.write(appFile('alpha', 'patches/Alpha.kt'), 'package x\n');
      const added = repo.commit(
        'feat(alpha): add Alpha support',
        1_700_000_100,
      );
      repo.write(
        constantsPath('alpha'),
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['1.2.0'],
        }),
      );
      const bumped = repo.commit('bump(alpha): support 1.2.0', 1_700_000_200);
      repo.git(['mv', `${APP_PREFIX}/alpha`, `${APP_PREFIX}/beta`]);
      repo.write(
        constantsPath('beta'),
        compatibilitySource({
          app: 'beta',
          packageName: 'com.example.alpha',
          packageExpr: 'UNRESOLVED_PACKAGE_NAME',
          versions: ['1.2.0'],
        }),
      );
      const renamed = repo.commit(
        'refactor(beta): rename the Alpha app',
        1_700_000_300,
      );
      repo.write('patches-list.json', historicalMetadata('2.0.0', []));
      repo.write(appFile('beta', 'patches/Alpha.kt'), 'package y\n');
      const release = repo.commit(
        'chore: Release v2.0.0 [skip ci]',
        1_700_000_400,
      );

      const report = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: release,
      });

      expect(report.scopedCommits).toHaveLength(3);
      expect(report.scopedCommits.map((commit) => commit.oid)).toEqual([
        added,
        bumped,
        renamed,
      ]);
      expect(report.scopedCommits.map((commit) => commit.packageName)).toEqual([
        'com.example.alpha',
        'com.example.alpha',
        null,
      ]);
      expect(report.scopedCommits[0].kinds).toEqual(['alpha', 'feat']);
      expect(report.scopedCommits[1].kinds).toEqual(['alpha', 'bump']);
      expect(report.scopedCommits[2].kinds).toEqual(['beta', 'refactor']);
      expect(report.scopedCommits[0].paths).toEqual([
        appFile('alpha', 'patches/Alpha.kt'),
        constantsPath('alpha'),
      ]);
      expect(report.scopedCommits[2].renames).toEqual([
        {
          from: appFile('alpha', 'patches/Alpha.kt'),
          to: appFile('beta', 'patches/Alpha.kt'),
        },
        {
          from: constantsPath('alpha'),
          to: constantsPath('beta'),
        },
      ]);
      const ambiguous = report.diagnostics.filter(
        (diagnostic) => diagnostic.code === 'DISCOVERY_RENAME_AMBIGUOUS',
      );
      expect(ambiguous).toHaveLength(1);
      expect(ambiguous[0].revision).toBe(renamed);
      expect(ambiguous[0].path).toContain('/beta/');
    });
  });

  test('reads a stale generated inventory from the requested path without inferring versions', async () => {
    await withFixtureRepo('stale', (repo) => {
      const metadataPath = 'insights/generated.json';
      repo.write(
        metadataPath,
        historicalMetadata('1.0.0', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [historicalTarget('1.0.0')],
          },
        ]),
      );
      repo.write(
        constantsPath('alpha'),
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['2.0.0'],
        }),
      );
      const release = repo.commit(
        'chore: Release v1.0.0 [skip ci]',
        1_700_000_100,
      );

      const report = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: release,
        metadataPath,
      });

      expect(report.snapshots).toHaveLength(1);
      expect(report.snapshots[0].version).toBe('1.0.0');
      expect(report.snapshots[0].apps).toEqual([
        {
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
          versionCodes: null,
          patchNames: ['Alpha Patch'],
        },
      ]);
      expect(report.declarations[0].versions).toEqual(['2.0.0']);
      expect(report.diagnostics).toEqual([]);
    });
  });

  test('retains every per-snapshot target when a version is dropped and reintroduced', async () => {
    await withFixtureRepo('reintroduced', (repo) => {
      repo.write(
        'patches-list.json',
        historicalMetadata('1.0.0', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [historicalTarget('1.0.0')],
          },
        ]),
      );
      const first = repo.commit(
        'chore: Release v1.0.0 [skip ci]',
        1_700_000_100,
      );
      repo.write(
        'patches-list.json',
        historicalMetadata('1.1.0', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [historicalTarget('2.0.0')],
          },
        ]),
      );
      const second = repo.commit(
        'chore: Release v1.1.0 [skip ci]',
        1_700_000_200,
      );
      repo.write(
        'patches-list.json',
        historicalMetadata('1.2.0', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [historicalTarget('1.0.0'), historicalTarget('2.0.0')],
          },
        ]),
      );
      const third = repo.commit(
        'chore: Release v1.2.0 [skip ci]',
        1_700_000_300,
      );

      const report = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: third,
      });

      expect(report.snapshots.map((snapshot) => snapshot.revisions)).toEqual([
        [first],
        [second],
        [third],
      ]);
      expect(
        report.snapshots.map((snapshot) => snapshot.apps![0].versions),
      ).toEqual([['1.0.0'], ['2.0.0'], ['1.0.0', '2.0.0']]);
    });
  });

  test('marks a shallow clone incomplete and limits discovery to reachable commits', async () => {
    await withFixtureRepo('shallow-origin', (repo) => {
      repo.write('patches-list.json', historicalMetadata('1.0.0', []));
      repo.write(
        constantsPath('alpha'),
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
        }),
      );
      repo.commit('chore: Release v1.0.0 [skip ci]', 1_700_000_100);
      repo.write(appFile('alpha', 'patches/Alpha.kt'), 'package x\n');
      const head = repo.commit('feat(alpha): second commit', 1_700_000_200);
      const shallowRoot = repo.shallowClone(1);
      try {
        const report = discoverHistory({
          repositoryRoot: shallowRoot,
          headRevision: head,
        });
        expect(report.repository.shallow).toBe(true);
        expect(report.repository.complete).toBe(false);
        expect(report.repository.commitCount).toBe(1);
        expect(report.commits.map((commit) => commit.oid)).toEqual([head]);
        expect(report.repository.roots).toEqual([head]);
        expect(report.snapshots).toHaveLength(1);
        expect(report.snapshots[0].version).toBe('1.0.0');
        expect(report.snapshots[0].revisions).toEqual([head]);
        expect(report.declarations).toHaveLength(1);
        expect(report.declarations[0].revision).toBe(head);
        expect(report.diagnostics.map((diagnostic) => diagnostic.code)).toEqual(
          ['DISCOVERY_SHALLOW_HISTORY'],
        );
        expect(report.diagnostics[0].revision).toBe(head);
      } finally {
        rmSync(dirname(shallowRoot), { recursive: true, force: true });
      }
    });
  });

  test('detects missing referenced blobs and marks the report incomplete', async () => {
    await withFixtureRepo('missing-blob', (repo) => {
      repo.write(
        'patches-list.json',
        historicalMetadata('1.0.0', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [historicalTarget('1.0.0')],
          },
        ]),
      );
      const path = constantsPath('alpha');
      repo.write(
        path,
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
        }),
      );
      repo.write(
        'docs/alpha/patches.md',
        '# Alpha\n\nSupported target: **1.0.0** (`com.example.alpha`).\n',
      );
      const release = repo.commit(
        'chore: Release v1.0.0 [skip ci]',
        1_700_000_100,
      );
      const blob = repo
        .git(['rev-parse', `HEAD:${path}`])
        .toString('utf8')
        .trim();
      rmSync(
        join(repo.path, '.git', 'objects', blob.slice(0, 2), blob.slice(2)),
      );

      const report = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: release,
      });

      expect(report.repository.missingBlobCount).toBe(1);
      expect(report.repository.complete).toBe(false);
      expect(report.repository.shallow).toBe(false);
      expect(report.declarations).toEqual([]);
      expect(report.docs).toHaveLength(1);
      expect(report.snapshots).toHaveLength(1);
      expect(report.snapshots[0].apps).toEqual([
        {
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
          versionCodes: null,
          patchNames: ['Alpha Patch'],
        },
      ]);
      expect(report.diagnostics).toHaveLength(1);
      expect(report.diagnostics[0].code).toBe('DISCOVERY_MISSING_BLOBS');
      expect(report.diagnostics[0].path).toBe(path);
      expect(report.diagnostics[0].revision).toBe(release);
      expect(report.diagnostics[0].message).toContain(blob);
    });
  });

  test('produces byte-identical output for the same repository state', async () => {
    await withFixtureRepo('deterministic', (repo) => {
      repo.write(
        'patches-list.json',
        historicalMetadata('1.0.0', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [historicalTarget('1.0.0')],
          },
        ]),
      );
      repo.write(
        constantsPath('alpha'),
        compatibilitySource({
          app: 'alpha',
          packageName: 'com.example.alpha',
          versions: ['1.0.0'],
        }),
      );
      repo.write(
        'docs/alpha/patches.md',
        '# Alpha\n\nSupported target: **1.0.0** (`com.example.alpha`).\n',
      );
      repo.commit('chore: Release v1.0.0 [skip ci]', 1_700_000_100);
      repo.branch('dev');
      repo.checkout('dev');
      repo.write(
        'patches-list.json',
        historicalMetadata('1.1.0-dev.1', [
          {
            name: 'Alpha Patch',
            packageName: 'com.example.alpha',
            targets: [historicalTarget('1.1.0')],
          },
        ]),
      );
      repo.commit('chore: Release v1.1.0-dev.1 [skip ci]', 1_700_000_200);
      repo.checkout('main');
      repo.merge('Merge branch dev', 'dev', 1_700_000_300);
      const head = repo.headOid();

      const first = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: head,
      });
      const second = discoverHistory({
        repositoryRoot: repo.path,
        headRevision: head,
      });
      expect(canonicalJson(first)).toBe(canonicalJson(second));
      expect(first).toEqual(second);
      expect(first.snapshots.length).toBe(2);
    });
  });
});
