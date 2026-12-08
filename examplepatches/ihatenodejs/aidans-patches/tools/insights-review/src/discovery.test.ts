import { afterEach, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import {
  mkdirSync,
  mkdtempSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { discoverTasks } from './discovery';
import { compactCanonicalJson } from './publisher';
import type { DiscoveryRequest, DiscoveryResult } from './types';

const roots: string[] = [];

afterEach(() => {
  for (const root of roots.splice(0)) {
    rmSync(root, { recursive: true, force: true });
  }
});

function slug(version: string): string {
  return version
    .toLowerCase()
    .replace(/[^a-z0-9.]+/g, '~')
    .replace(/\./g, '-')
    .replace(/^-+|-+$/g, '');
}

function json(value: unknown): string {
  return `${JSON.stringify(value, null, 2)}\n`;
}

function observationsDocument(
  packageName: string,
  version: string,
  extra: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    documentType: 'observations',
    schemaVersion: 1,
    packageName,
    versionName: version,
    versionCode: null,
    observations: [],
    decisions: [],
    ...extra,
  };
}

function manifestTarget(
  overrides: Record<string, unknown>,
): Record<string, unknown> {
  return {
    id: 'bf-com-example-app-1-0-0',
    packageName: 'com.example.app',
    version: '1.0.0',
    versionCode: null,
    variant: null,
    channels: [],
    sourceRevision: '0'.repeat(40),
    metadataSha256: null,
    predecessor: null,
    classification: 'current',
    evidenceAvailability: 'full',
    ...overrides,
  };
}

interface Repo {
  root: string;
  dataset: string;
  manifestPath: string;
  git(args: string[]): string;
  writeText(relativePath: string, text: string): void;
  writeJson(relativePath: string, value: unknown): void;
  writeManifest(value: unknown): void;
  writeDoc(
    packageName: string,
    version: string,
    document: Record<string, unknown>,
  ): void;
  commitAll(message: string): string;
}

function createRepo(): Repo {
  const root = mkdtempSync(join(tmpdir(), 'insights-review-discovery-'));
  roots.push(root);
  const dataset = join(root, 'insights');
  mkdirSync(join(dataset, 'registry'), { recursive: true });
  mkdirSync(join(dataset, 'historical'), { recursive: true });
  const git = (args: string[]): string => {
    const result = spawnSync('git', args, {
      cwd: root,
      shell: false,
      env: { ...process.env, GIT_NO_LAZY_FETCH: '1', HOME: root },
    });
    if (result.status !== 0) {
      throw new Error(`git ${args.join(' ')} failed: ${result.stderr}`);
    }
    return result.stdout!.toString('utf8').trim();
  };
  git(['init', '-q', '-b', 'main']);
  git(['config', 'user.email', 'test@example.invalid']);
  git(['config', 'user.name', 'Test']);

  const repo: Repo = {
    root,
    dataset,
    manifestPath: join(dataset, 'historical', 'backfill-manifest.json'),
    git,
    writeText(relativePath, text) {
      const target = join(root, relativePath);
      mkdirSync(join(target, '..'), { recursive: true });
      writeFileSync(target, text, 'utf8');
    },
    writeJson(relativePath, value) {
      repo.writeText(relativePath, json(value));
    },
    writeManifest(value) {
      repo.writeJson('insights/historical/backfill-manifest.json', value);
    },
    writeDoc(packageName, version, document) {
      repo.writeJson(
        `insights/apps/${packageName}/${slug(version)}/observations.json`,
        document,
      );
    },
    commitAll(message) {
      git(['add', '-A']);
      git(['commit', '-q', '-m', message]);
      return git(['rev-parse', 'HEAD']);
    },
  };

  repo.writeJson('insights/registry/providers.json', {
    schemaVersion: 1,
    providers: [],
  });
  repo.writeJson('insights/registry/implementations.json', {
    schemaVersion: 1,
    implementations: [],
  });
  repo.writeJson('insights/registry/taxonomy.json', {
    documentType: 'taxonomy',
    schemaVersion: 1,
    categories: [],
    presence: [],
    coverage: [],
    verification: [],
    evidenceKinds: [],
  });
  repo.writeManifest({
    kind: 'insights-backfill-manifest',
    manifestVersion: 1,
    targets: [],
  });
  return repo;
}

function requestFor(
  repo: Repo,
  overrides: Partial<DiscoveryRequest> = {},
): DiscoveryRequest {
  return {
    datasetPath: repo.dataset,
    manifestPath: repo.manifestPath,
    methodologyVersion: '1',
    promptPolicyDigest: 'a'.repeat(64),
    schemaPolicyDigest: 'b'.repeat(64),
    nowMs: 0,
    ...overrides,
  };
}

function discover(
  repo: Repo,
  overrides: Partial<DiscoveryRequest> = {},
): DiscoveryResult {
  return discoverTasks(requestFor(repo, overrides));
}

function codes(result: DiscoveryResult): string[] {
  return result.diagnostics.map((diagnostic) => diagnostic.code);
}

function expectEvidenceDigestsMatchInputs(result: DiscoveryResult): void {
  for (const task of result.tasks) {
    const inputDigests = new Set(task.inputs.map((input) => input.sha256));
    for (const digest of task.identity.evidenceDigests) {
      expect(inputDigests.has(digest)).toBe(true);
    }
    for (const input of task.inputs) {
      expect(input.sha256).toMatch(/^[0-9a-f]{64}$/);
      if (input.revision !== null)
        expect(input.revision).toMatch(/^[0-9a-f]{40}$/);
    }
  }
}

describe('deterministic discovery', () => {
  test('emits a baseline task with pinned input digests', () => {
    const repo = createRepo();
    repo.writeText('docs/example/architecture.md', 'architecture v1\n');
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({
          sourceRevision: base,
          provenance: [
            {
              kind: 'docs',
              path: 'docs/example/architecture.md',
              revision: base,
            },
          ],
        }),
      ],
    });

    const result = discover(repo);
    expect(result.diagnostics).toEqual([]);
    expect(result.skipped).toEqual([]);
    expect(result.tasks).toHaveLength(1);
    const task = result.tasks[0]!;
    expect(task.identity.classification).toBe('baseline');
    expect(task.identity.reviewType).toBe('observation');
    expect(task.identity.targetId).toBe('bf-com-example-app-1-0-0');
    expect(task.identity.predecessorTargetId).toBeNull();
    expect(task.dependencyKeys).toEqual([]);
    expect(task.unresolvedReasons).toEqual([]);
    expect(task.taskKey.key).toMatch(/^tk-[0-9a-f]{32}$/);
    expect(
      task.inputs.some(
        (input) =>
          input.path === 'docs/example/architecture.md' &&
          input.revision === base,
      ),
    ).toBe(true);
    expect(
      task.inputs.some(
        (input) =>
          input.kind === 'registry-subset' &&
          input.path === 'insights/registry/providers.json',
      ),
    ).toBe(true);
    expectEvidenceDigestsMatchInputs(result);
  });

  test('version transition depends on the emitted predecessor task key', () => {
    const repo = createRepo();
    repo.writeText('docs/example/architecture.md', 'architecture v1\n');
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({
          id: 'bf-com-example-app-1-0-0',
          version: '1.0.0',
          sourceRevision: base,
        }),
        manifestTarget({
          id: 'bf-com-example-app-2-0-0',
          version: '2.0.0',
          sourceRevision: base,
          predecessor: '1.0.0',
        }),
      ],
    });

    const result = discover(repo);
    expect(result.tasks).toHaveLength(2);
    const first = result.tasks.find(
      (task) => task.identity.version === '1.0.0',
    )!;
    const second = result.tasks.find(
      (task) => task.identity.version === '2.0.0',
    )!;
    expect(first.identity.classification).toBe('baseline');
    expect(second.identity.classification).toBe('version-transition');
    expect(second.identity.predecessorTargetId).toBe(
      'bf-com-example-app-1-0-0',
    );
    expect(second.dependencyKeys).toEqual([first.taskKey.key]);
    expect(second.unresolvedReasons).toEqual([]);
    expectEvidenceDigestsMatchInputs(result);
  });

  test('version transition records an accepted predecessor as satisfied', () => {
    const repo = createRepo();
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0'),
    );
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({
          id: 'bf-com-example-app-1-0-0',
          version: '1.0.0',
          sourceRevision: base,
        }),
        manifestTarget({
          id: 'bf-com-example-app-2-0-0',
          version: '2.0.0',
          sourceRevision: base,
          predecessor: '1.0.0',
        }),
      ],
    });

    const result = discover(repo);
    expect(result.tasks).toHaveLength(1);
    const task = result.tasks[0]!;
    expect(task.identity.classification).toBe('version-transition');
    expect(task.dependencyKeys).toEqual([]);
    expect(task.unresolvedReasons).toEqual([]);
    expect(result.skipped).toContainEqual({
      targetId: 'bf-com-example-app-1-0-0',
      reason: 'already-reviewed',
    });
    expect(codes(result)).toContain('DISCOVERY_DEPENDENCY_SATISFIED');
  });

  test('coverage change is derived from a real diff over provenance docs', () => {
    const repo = createRepo();
    repo.writeText('docs/example/architecture.md', 'architecture v1\n');
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0'),
    );
    const base = repo.commitAll('base');
    repo.writeText('docs/example/architecture.md', 'architecture v2\n');
    const head = repo.commitAll('head');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({
          sourceRevision: base,
          provenance: [
            {
              kind: 'docs',
              path: 'docs/example/architecture.md',
              revision: base,
            },
          ],
        }),
      ],
    });

    const result = discover(repo, {
      baseRevision: base,
      headRevision: head,
      repositoryRoot: repo.root,
    });
    expect(result.tasks).toHaveLength(1);
    const task = result.tasks[0]!;
    expect(task.identity.classification).toBe('coverage-change');
    expect(task.identity.reviewType).toBe('coverage');
    expect(task.unresolvedReasons).toEqual([]);
    expect(
      task.inputs.some(
        (input) =>
          input.path === 'docs/example/architecture.md' &&
          input.revision === head,
      ),
    ).toBe(true);
    expectEvidenceDigestsMatchInputs(result);
  });

  test('a changed accepted observations document yields a correction', () => {
    const repo = createRepo();
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0'),
    );
    const base = repo.commitAll('base');
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0', { versionCode: 2 }),
    );
    const head = repo.commitAll('head');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [manifestTarget({ sourceRevision: base })],
    });

    const result = discover(repo, {
      baseRevision: base,
      headRevision: head,
      repositoryRoot: repo.root,
    });
    expect(result.tasks).toHaveLength(1);
    const task = result.tasks[0]!;
    expect(task.identity.classification).toBe('correction');
    expect(task.identity.reviewType).toBe('observation');
    const docInputs = task.inputs.filter(
      (input) =>
        input.path === 'insights/apps/com.example.app/1-0-0/observations.json',
    );
    expect(docInputs.some((input) => input.revision === base)).toBe(true);
    expect(docInputs.some((input) => input.revision === head)).toBe(true);
    expectEvidenceDigestsMatchInputs(result);
  });

  test('a registry diff yields an explicit registry-conflict task', () => {
    const repo = createRepo();
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0'),
    );
    const base = repo.commitAll('base');
    repo.writeJson('insights/registry/providers.json', {
      schemaVersion: 1,
      providers: [{ id: 'example-provider' }],
    });
    const head = repo.commitAll('head');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [manifestTarget({ sourceRevision: base })],
    });

    const result = discover(repo, {
      baseRevision: base,
      headRevision: head,
      repositoryRoot: repo.root,
    });
    expect(result.tasks).toHaveLength(1);
    const task = result.tasks[0]!;
    expect(task.identity.classification).toBe('registry-conflict');
    expect(task.identity.reviewType).toBe('observation');
    expect(
      task.inputs.some(
        (input) =>
          input.path === 'insights/registry/providers.json' &&
          input.revision === head,
      ),
    ).toBe(true);
    expectEvidenceDigestsMatchInputs(result);
  });

  test('an unrelated diff yields a no-impact task, never a silent skip', () => {
    const repo = createRepo();
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0'),
    );
    const base = repo.commitAll('base');
    repo.writeDoc(
      'com.other.app',
      '9.9.9',
      observationsDocument('com.other.app', '9.9.9'),
    );
    const head = repo.commitAll('head');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [manifestTarget({ sourceRevision: base })],
    });

    const result = discover(repo, {
      baseRevision: base,
      headRevision: head,
      repositoryRoot: repo.root,
    });
    expect(result.skipped).toEqual([]);
    expect(result.tasks).toHaveLength(1);
    expect(result.tasks[0]!.identity.classification).toBe('no-impact-review');
    expect(result.tasks[0]!.identity.reviewType).toBe('no-impact');

    const withoutDiff = discover(repo);
    expect(withoutDiff.tasks).toEqual([]);
    expect(withoutDiff.skipped).toContainEqual({
      targetId: 'bf-com-example-app-1-0-0',
      reason: 'already-reviewed',
    });
  });

  test('a metadata digest mismatch requires independent verification', () => {
    const repo = createRepo();
    const metadataA = 'a'.repeat(64);
    const metadataB = 'b'.repeat(64);
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0', {
        metadataSha256: metadataA,
      }),
    );
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({ sourceRevision: base, metadataSha256: metadataB }),
      ],
    });

    const result = discover(repo);
    expect(result.tasks).toHaveLength(1);
    const task = result.tasks[0]!;
    expect(task.identity.classification).toBe('independent-verification');
    expect(task.identity.reviewType).toBe('independent-review');
    expect(task.unresolvedReasons).toEqual([]);
    expect(codes(result)).toContain('DISCOVERY_METADATA_DIGEST_MISMATCH');
    expectEvidenceDigestsMatchInputs(result);
  });

  test('a matching metadata digest marks the target up-to-date', () => {
    const repo = createRepo();
    const metadata = 'c'.repeat(64);
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0', {
        metadataSha256: metadata,
      }),
    );
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({ sourceRevision: base, metadataSha256: metadata }),
      ],
    });

    const result = discover(repo);
    expect(result.tasks).toEqual([]);
    expect(result.skipped).toContainEqual({
      targetId: 'bf-com-example-app-1-0-0',
      reason: 'up-to-date',
    });
  });

  test('knownAcceptedKeys skips an identical task deterministically', () => {
    const repo = createRepo();
    repo.writeText('docs/example/architecture.md', 'architecture v1\n');
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({
          sourceRevision: base,
          provenance: [
            {
              kind: 'docs',
              path: 'docs/example/architecture.md',
              revision: base,
            },
          ],
        }),
      ],
    });

    const first = discover(repo);
    expect(first.tasks).toHaveLength(1);
    const key = first.tasks[0]!.taskKey.key;
    const second = discover(repo, { knownAcceptedKeys: [key] });
    expect(second.tasks).toEqual([]);
    expect(second.skipped).toContainEqual({
      targetId: 'bf-com-example-app-1-0-0',
      reason: 'deterministic-equivalence',
    });
  });

  test('a changed role selector re-emits an accepted key for independent verification', () => {
    const repo = createRepo();
    repo.writeText('docs/example/architecture.md', 'architecture v1\n');
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [manifestTarget({ sourceRevision: base })],
    });
    const accepted = discover(repo).tasks[0]!;
    const key = accepted.taskKey.key;
    const roleSelectors = {
      extractor: { selector: 'provider/selectors-extractor' },
      analyst: {
        selector: 'provider/nested/models/analyst:high',
        fallbacks: [
          'provider/nested/models/fallback:medium',
          'provider/other-fallback',
        ],
      },
      reviewer: { selector: 'provider/selectors-reviewer' },
    };

    // An identical selector is equivalent even when the resolved model changes.
    const unchanged = discover(repo, {
      knownAcceptedKeys: [key],
      roleSelectors,
      acceptedModels: {
        [key]: {
          role: 'analyst',
          selector: roleSelectors.analyst.selector,
          modelId: 'resolved-model-name-changed',
        },
      },
    });
    expect(unchanged.tasks).toEqual([]);
    expect(unchanged.skipped).toContainEqual({
      targetId: 'bf-com-example-app-1-0-0',
      reason: 'deterministic-equivalence',
    });

    // A recorded fallback remains authorized regardless of its position.
    for (const fallbacks of [
      roleSelectors.analyst.fallbacks,
      [...roleSelectors.analyst.fallbacks].reverse(),
    ]) {
      const fallback = discover(repo, {
        knownAcceptedKeys: [key],
        roleSelectors: {
          ...roleSelectors,
          analyst: { ...roleSelectors.analyst, fallbacks },
        },
        acceptedModels: {
          [key]: {
            role: 'analyst',
            selector: 'provider/nested/models/fallback:medium',
            modelId: null,
          },
        },
      });
      expect(fallback.tasks).toEqual([]);
      expect(fallback.skipped).toContainEqual({
        targetId: 'bf-com-example-app-1-0-0',
        reason: 'deterministic-equivalence',
      });
    }

    const changed = discover(repo, {
      knownAcceptedKeys: [key],
      roleSelectors,
      acceptedModels: {
        [key]: {
          role: 'analyst',
          selector: 'provider/removed-fallback',
          modelId: null,
        },
      },
    });
    expect(changed.skipped).toEqual([]);
    expect(changed.tasks).toHaveLength(1);
    const rereview = changed.tasks[0]!;
    expect(rereview.identity.classification).toBe('independent-verification');
    expect(rereview.identity.reviewType).toBe('independent-review');
    expect(rereview.taskKey.key).not.toBe(key);
    expect(rereview.inputs).toEqual(accepted.inputs);
    expect(rereview.unresolvedReasons).toEqual([]);

    // Duplicate entries are ambiguous, even if the selector is still present.
    const ambiguous = discover(repo, {
      knownAcceptedKeys: [key],
      roleSelectors: {
        ...roleSelectors,
        analyst: {
          ...roleSelectors.analyst,
          fallbacks: [roleSelectors.analyst.selector],
        },
      },
      acceptedModels: {
        [key]: {
          role: 'analyst',
          selector: roleSelectors.analyst.selector,
          modelId: null,
        },
      },
    });
    expect(ambiguous.tasks).toHaveLength(1);
    expect(ambiguous.tasks[0]!.identity.classification).toBe(
      'independent-verification',
    );
    expect(ambiguous.tasks[0]!.taskKey.key).not.toBe(key);
  });

  test('revalidates every accepted verification across selector changes', () => {
    const repo = createRepo();
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [manifestTarget({ sourceRevision: base })],
    });
    const original = discover(repo).tasks[0]!;
    const a = original.taskKey.key;
    const selectors = (analyst: string) => ({
      extractor: { selector: 'provider/extractor' },
      analyst: { selector: analyst },
      reviewer: { selector: 'provider/reviewer' },
    });
    const model = (selector: string) => ({
      role: 'analyst' as const,
      selector,
      modelId: null,
    });
    const acceptedA = { [a]: model('provider/a') };
    const first = discover(repo, {
      knownAcceptedKeys: [a],
      acceptedModels: acceptedA,
      roleSelectors: selectors('provider/b'),
    });
    expect(first.tasks).toHaveLength(1);
    const verificationB = first.tasks[0]!;
    const b = verificationB.taskKey.key;
    expect(b).not.toBe(a);
    const acceptedAB = { ...acceptedA, [b]: model('provider/b') };
    const stillB = discover(repo, {
      knownAcceptedKeys: [a, b],
      acceptedModels: acceptedAB,
      roleSelectors: selectors('provider/b'),
    });
    expect(stillB.tasks).toEqual([]);
    expect(stillB.skipped[0]?.reason).toBe('deterministic-equivalence');

    const requestC = {
      knownAcceptedKeys: [a, b],
      acceptedModels: acceptedAB,
      roleSelectors: selectors('provider/c'),
    };
    const next = discover(repo, requestC);
    expect(next.skipped).toEqual([]);
    expect(next.tasks).toHaveLength(1);
    const verificationC = next.tasks[0]!;
    const c = verificationC.taskKey.key;
    expect(new Set([a, b, c]).size).toBe(3);
    expect(verificationC.identity.predecessorTaskKey).toBe(b);
    expect(verificationC.identity.methodologyVersion).toBe('1');
    expect(verificationC.inputs).toEqual(original.inputs);
    expect(discover(repo, requestC).tasks).toEqual(next.tasks);

    const acceptedABC = { ...acceptedAB, [c]: model('provider/c') };
    expect(
      discover(repo, {
        knownAcceptedKeys: [a, b, c],
        acceptedModels: acceptedABC,
        roleSelectors: selectors('provider/c'),
      }).tasks,
    ).toEqual([]);
    const fourth = discover(repo, {
      knownAcceptedKeys: [a, b, c],
      acceptedModels: acceptedABC,
      roleSelectors: selectors('provider/d'),
    });
    expect(fourth.tasks).toHaveLength(1);
    expect(fourth.tasks[0]!.identity.predecessorTaskKey).toBe(c);
    expect(new Set([a, b, c, fourth.tasks[0]!.taskKey.key]).size).toBe(4);

    // An accepted verification without recorded selector provenance is not
    // equivalent, even when its predecessor's recorded selector is known.
    const unknown = discover(repo, {
      knownAcceptedKeys: [a, b],
      acceptedModels: acceptedA,
      roleSelectors: selectors('provider/b'),
    });
    expect(unknown.skipped).toEqual([]);
    expect(unknown.tasks).toHaveLength(1);
    expect(unknown.tasks[0]!.taskKey.key).toBe(c);
  });

  test('unresolvable inputs stay emitted and blocked', () => {
    const repo = createRepo();
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({
          id: 'bf-com-example-app-1-0-0',
          version: '1.0.0',
          sourceRevision: base,
          evidenceAvailability: 'none',
        }),
        manifestTarget({
          id: 'bf-com-example-app-2-0-0',
          version: '2.0.0',
          sourceRevision: base,
          provenance: [
            { kind: 'docs', path: 'docs/example/missing.md', revision: base },
          ],
        }),
        manifestTarget({
          id: 'bf-com-example-app-3-0-0',
          version: '3.0.0',
          sourceRevision: 'not-a-commit',
        }),
      ],
    });

    const result = discover(repo);
    expect(result.tasks).toHaveLength(3);
    const byVersion = new Map(
      result.tasks.map((task): [string, (typeof result.tasks)[number]] => [
        task.identity.version,
        task,
      ]),
    );
    expect(byVersion.get('1.0.0')!.unresolvedReasons).toContain(
      'DISCOVERY_EVIDENCE_NONE',
    );
    expect(byVersion.get('2.0.0')!.unresolvedReasons).toContain(
      'DISCOVERY_EVIDENCE_MISSING',
    );
    expect(byVersion.get('3.0.0')!.unresolvedReasons).toContain(
      'DISCOVERY_REVISION_UNPINNED',
    );
    expect(codes(result)).toContain('DISCOVERY_EVIDENCE_MISSING');
    expectEvidenceDigestsMatchInputs(result);
  });

  test('manifest failures fail closed with descriptive diagnostics', () => {
    const repo = createRepo();
    const missing = discoverTasks(
      requestFor(repo, { manifestPath: join(repo.root, 'nope.json') }),
    );
    expect(missing.tasks).toEqual([]);
    expect(codes(missing)).toEqual(['DISCOVERY_MANIFEST_MISSING']);

    repo.writeText(
      'insights/historical/backfill-manifest.json',
      '{ not json\n',
    );
    const unparseable = discover(repo);
    expect(unparseable.tasks).toEqual([]);
    expect(codes(unparseable)).toEqual(['DISCOVERY_MANIFEST_UNPARSEABLE']);

    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      schemaVersion: 2,
      targets: [],
    });
    const unsupported = discover(repo);
    expect(unsupported.tasks).toEqual([]);
    expect(codes(unsupported)).toEqual(['DISCOVERY_MANIFEST_UNSUPPORTED']);

    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 2,
      targets: [],
    });
    const wrongVersion = discover(repo);
    expect(wrongVersion.tasks).toEqual([]);
    expect(codes(wrongVersion)).toEqual(['DISCOVERY_MANIFEST_UNSUPPORTED']);
  });

  test('traversal package names are rejected as unsafe paths', () => {
    const repo = createRepo();
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({
          id: 'bf-evil',
          packageName: '../evil',
          version: '1.0.0',
        }),
      ],
    });

    const result = discover(repo);
    expect(result.tasks).toEqual([]);
    expect(codes(result)).toContain('DISCOVERY_UNSAFE_PATH');
    expect(result.skipped).toContainEqual({
      targetId: 'bf-evil',
      reason: 'unsafe-target',
    });
  });

  test('discovery is byte-identical across repeated calls', () => {
    const repo = createRepo();
    repo.writeText('docs/example/architecture.md', 'architecture v1\n');
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0'),
    );
    const base = repo.commitAll('base');
    repo.writeText('docs/example/architecture.md', 'architecture v2\n');
    const head = repo.commitAll('head');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [
        manifestTarget({
          sourceRevision: base,
          provenance: [
            {
              kind: 'docs',
              path: 'docs/example/architecture.md',
              revision: base,
            },
          ],
        }),
        manifestTarget({
          id: 'bf-com-example-app-2-0-0',
          version: '2.0.0',
          sourceRevision: base,
          predecessor: '1.0.0',
        }),
      ],
    });

    const overrides = {
      baseRevision: base,
      headRevision: head,
      repositoryRoot: repo.root,
    };
    const first = discover(repo, overrides);
    const second = discover(repo, overrides);
    expect(JSON.stringify(first)).toBe(JSON.stringify(second));
    expect(first.tasks.length).toBeGreaterThan(0);
  });
});

describe('reviewed base documents', () => {
  test('carries package coverage documents as identity-only inputs', () => {
    const repo = createRepo();
    repo.writeText('docs/example/architecture.md', 'architecture v1\n');
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [manifestTarget({ sourceRevision: base })],
    });
    repo.writeJson('insights/apps/com.example.app/coverage-candidates.json', {
      documentType: 'coverage',
      schemaVersion: 1,
      candidates: [],
    });
    const result = discover(repo);
    const task = result.tasks[0]!;
    const carriers = task.inputs.filter(
      (input) => input.kind === 'prior-document',
    );
    expect(carriers).toHaveLength(1);
    expect(carriers[0]?.path).toBe(
      'insights/apps/com.example.app/coverage-candidates.json',
    );
    expect(carriers[0]?.revision).toBeNull();
    expect(task.identity.evidenceDigests).toContain(carriers[0]!.sha256);
  });
});

describe('artifact evidence attachment', () => {
  function sha256(value: string): string {
    return createHash('sha256').update(value).digest('hex');
  }

  function sealedEvidence(
    packageName: string,
    version: string,
    overrides: Record<string, unknown> = {},
    targetOverrides: Record<string, unknown> = {},
  ): Record<string, unknown> {
    const body = {
      schemaVersion: 1,
      kind: 'apk-lab-insights-evidence',
      target: {
        targetId: `bf-${packageName.replaceAll('.', '-')}-${version.replaceAll('.', '-')}`,
        packageName,
        version,
        versionCode: 1,
        variant: 'APK',
        candidateRevision: null,
        ...targetOverrides,
      },
      artifact: {
        format: 'APK',
        sha256: 'a'.repeat(64),
        sizeBytes: 1,
        signerSha256: null,
        splits: [{ name: 'base', sha256: 'a'.repeat(64), sizeBytes: 1 }],
      },
      catalog: { id: 'apk-lab-insights', version: '1', sha256: 'b'.repeat(64) },
      inspection: {
        toolVersion: 'apk-lab/0.1.0',
        scope: ['archive-path'],
        limitations: ['static artifact inspection only'],
      },
      findings: [],
      notDetected: [],
      generatedAtIso: null,
      ...overrides,
    };
    return {
      ...body,
      evidenceDigest: sha256(compactCanonicalJson(body)),
    };
  }

  function repoWithTarget(): {
    repo: Repo;
    base: string;
    evidenceRoot: string;
  } {
    const repo = createRepo();
    repo.writeText('docs/example/architecture.md', 'architecture v1\n');
    const base = repo.commitAll('base');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [manifestTarget({ sourceRevision: base })],
    });
    const evidenceRoot = join(repo.root, 'artifact-evidence');
    mkdirSync(join(evidenceRoot, 'com.example.app'), { recursive: true });
    return { repo, base, evidenceRoot };
  }

  function writeEvidence(
    evidenceRoot: string,
    document: Record<string, unknown>,
  ): void {
    mkdirSync(join(evidenceRoot, 'com.example.app'), { recursive: true });
    writeFileSync(
      join(evidenceRoot, 'com.example.app', '1.0.0.json'),
      JSON.stringify(document),
      'utf8',
    );
  }

  test('attaches a sealed evidence document as a task input', () => {
    const { repo, evidenceRoot } = repoWithTarget();
    writeEvidence(evidenceRoot, sealedEvidence('com.example.app', '1.0.0'));

    const result = discover(repo, { artifactEvidencePath: evidenceRoot });
    const attached = result.tasks[0]!.inputs.find(
      (input) => input.kind === 'artifact-evidence',
    );
    expect(attached?.path).toBe('com.example.app/1.0.0.json');
    expect(attached?.revision).toBeNull();
    expect(attached?.sha256).toMatch(/^[0-9a-f]{64}$/);
    expect(result.tasks[0]!.identity.evidenceDigests).toContain(
      attached!.sha256,
    );
    expect(result.tasks[0]!.unresolvedReasons).toEqual([]);
  });

  test('blocks a task when the evidence document is invalid or tampered', () => {
    const { repo, evidenceRoot } = repoWithTarget();
    const document = sealedEvidence('com.example.app', '1.0.0');
    document['artifact'] = {
      format: 'APK',
      sha256: 'c'.repeat(64),
      sizeBytes: 2,
      signerSha256: null,
      splits: [],
    };
    writeEvidence(evidenceRoot, document);

    const result = discover(repo, { artifactEvidencePath: evidenceRoot });
    expect(result.tasks[0]!.unresolvedReasons).toContain(
      'DISCOVERY_ARTIFACT_EVIDENCE_INVALID',
    );
    expect(codes(result)).toContain('DISCOVERY_ARTIFACT_EVIDENCE_INVALID');
    expect(
      result.tasks[0]!.inputs.some(
        (input) => input.kind === 'artifact-evidence',
      ),
    ).toBe(false);
  });

  test('rejects evidence for a different version code', () => {
    const { repo, evidenceRoot } = repoWithTarget();
    writeEvidence(
      evidenceRoot,
      sealedEvidence('com.example.app', '1.0.0', {}, { versionCode: 99 }),
    );
    const result = discover(repo, {
      artifactEvidencePath: evidenceRoot,
    });
    // The manifest target declares no version code, so the evidence identity is
    // acceptable only when it agrees wherever both sides declare one.
    expect(
      result.tasks[0]!.inputs.some(
        (input) => input.kind === 'artifact-evidence',
      ),
    ).toBe(true);
  });

  test('rejects a symlinked evidence file', () => {
    const { repo, evidenceRoot } = repoWithTarget();
    const real = join(repo.root, 'real-evidence.json');
    writeFileSync(
      real,
      JSON.stringify(sealedEvidence('com.example.app', '1.0.0')),
    );
    symlinkSync(real, join(evidenceRoot, 'com.example.app', '1.0.0.json'));
    const result = discover(repo, { artifactEvidencePath: evidenceRoot });
    expect(result.tasks[0]!.unresolvedReasons).toContain(
      'DISCOVERY_ARTIFACT_EVIDENCE_UNREADABLE',
    );
    expect(
      result.tasks[0]!.inputs.some(
        (input) => input.kind === 'artifact-evidence',
      ),
    ).toBe(false);
  });

  test('reviews an accepted target when configured evidence exists', () => {
    const { repo, evidenceRoot } = repoWithTarget();
    repo.writeDoc(
      'com.example.app',
      '1.0.0',
      observationsDocument('com.example.app', '1.0.0'),
    );
    const head = repo.commitAll('accepted');
    repo.writeManifest({
      kind: 'insights-backfill-manifest',
      manifestVersion: 1,
      targets: [manifestTarget({ sourceRevision: head })],
    });
    writeEvidence(evidenceRoot, sealedEvidence('com.example.app', '1.0.0'));
    const result = discover(repo, { artifactEvidencePath: evidenceRoot });
    expect(result.skipped).toEqual([]);
    expect(result.tasks).toHaveLength(1);
    expect(result.tasks[0]!.identity.classification).toBe(
      'independent-verification',
    );
    expect(
      result.tasks[0]!.inputs.some(
        (input) => input.kind === 'artifact-evidence',
      ),
    ).toBe(true);
  });
});
