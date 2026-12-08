import { describe, expect, test } from 'bun:test';

import {
  buildWorkerSandboxProfile,
  type WorkerSandboxProfileOptions,
} from './sandbox-profile';

// Synthetic absolute paths: the builder is pure and never touches its own
// filesystem arguments, so the profile text is deterministic on every host.
const JOB_DIR = '/insights-review-fixture/jobs/job-0001';
const WORKSPACE_ROOT = '/insights-review-fixture/workspace';
const OMP_HOME_DIR = '/insights-review-fixture/omp-home';
const BUN_PATH = '/insights-review-fixture/bin/bun';
const AGENT_DB = `${OMP_HOME_DIR}/agent/agent.db`;

function options(
  overrides: Partial<WorkerSandboxProfileOptions> = {},
): WorkerSandboxProfileOptions {
  return {
    jobDir: JOB_DIR,
    workspaceRoot: WORKSPACE_ROOT,
    ompHomeDir: OMP_HOME_DIR,
    bunPath: BUN_PATH,
    ...overrides,
  };
}

function profileFor(
  overrides: Partial<WorkerSandboxProfileOptions> = {},
): string {
  return buildWorkerSandboxProfile(options(overrides)).profile;
}

function literal(path: string): string {
  return `(literal "${path}")`;
}

function subpath(path: string): string {
  return `(subpath "${path}")`;
}

/** The one profile line with the given prefix; fails loudly when absent. */
function profileLine(profile: string, prefix: string): string {
  const found = profile
    .split('\n')
    .find((candidate) => candidate.startsWith(prefix));
  if (found === undefined) {
    throw new Error(`profile is missing a line starting with ${prefix}`);
  }
  return found;
}

describe('buildWorkerSandboxProfile', () => {
  test('renders the documented profile text exactly', () => {
    const readEntries = [
      ...[
        '/usr/lib',
        '/System/Library',
        '/bin',
        '/usr/bin',
        '/usr/share',
        '/private/etc',
      ].map(subpath),
      ...['/dev/null', '/dev/urandom', '/dev/random'].map(literal),
      ...['/var', '/private/var'].map(literal),
      literal('/'),
      literal(BUN_PATH),
      subpath(WORKSPACE_ROOT),
      subpath(OMP_HOME_DIR),
      subpath(JOB_DIR),
    ].join(' ');
    const writeEntries = [
      subpath(JOB_DIR),
      literal('/dev/null'),
      literal(AGENT_DB),
      literal(`${AGENT_DB}-wal`),
      literal(`${AGENT_DB}-shm`),
    ].join(' ');

    expect(profileFor()).toBe(
      [
        '(version 1)',
        '(deny default)',
        `(allow process-exec ${literal(BUN_PATH)})`,
        '(allow sysctl-read)',
        '(allow mach-lookup)',
        '(allow system-socket)',
        '(allow network-outbound)',
        `(allow file-read* ${readEntries})`,
        `(allow file-write* ${writeEntries})`,
      ].join('\n'),
    );
  });

  test('denies by default and executes only the literal bun binary', () => {
    const profile = profileFor();

    expect(profile.startsWith('(version 1)\n(deny default)\n')).toBe(true);
    expect(
      profile.split('\n').filter((line) => line.startsWith('(allow process')),
    ).toEqual([`(allow process-exec ${literal(BUN_PATH)})`]);
  });

  test('grants writes only under jobDir, to /dev/null, and to agent.db files', () => {
    const writeLine = profileLine(profileFor(), '(allow file-write*');

    expect(writeLine).toContain(subpath(JOB_DIR));
    expect(writeLine).toContain(literal('/dev/null'));
    for (const suffix of ['', '-wal', '-shm']) {
      expect(writeLine).toContain(literal(`${AGENT_DB}${suffix}`));
    }
    // Read-only roots never become writable grants.
    expect(writeLine).not.toContain(subpath(WORKSPACE_ROOT));
    expect(writeLine).not.toContain(subpath(OMP_HOME_DIR));
  });

  test('grants /var and /private/var as read literals, not subpaths', () => {
    const readLine = profileLine(profileFor(), '(allow file-read*');

    expect(readLine).toContain(literal('/var'));
    expect(readLine).toContain(literal('/private/var'));
    expect(readLine).not.toContain(subpath('/var'));
    expect(readLine).not.toContain(subpath('/private/var'));
    // A root subpath or the writable data volume would void the denials.
    expect(readLine).not.toContain(subpath('/'));
    expect(readLine).not.toContain('/System/Volumes/Data');
  });

  test('rejects unknown, missing, and non-object options', () => {
    expect(() =>
      buildWorkerSandboxProfile({
        ...options(),
        workDir: '/insights-review-fixture/work',
      } as unknown as WorkerSandboxProfileOptions),
    ).toThrow('unknown: workDir');

    const missingBun = options();
    delete (missingBun as Partial<WorkerSandboxProfileOptions>).bunPath;
    expect(() => buildWorkerSandboxProfile(missingBun)).toThrow(
      'missing: bunPath',
    );

    expect(() =>
      buildWorkerSandboxProfile(null as unknown as WorkerSandboxProfileOptions),
    ).toThrow('sandbox profile options must be a plain object');
    expect(() =>
      buildWorkerSandboxProfile(
        'options' as unknown as WorkerSandboxProfileOptions,
      ),
    ).toThrow('sandbox profile options must be a plain object');
  });

  test('rejects relative, root, traversal, and malformed paths', () => {
    const invalid: ReadonlyArray<readonly [string, RegExp]> = [
      ['', /jobDir must be a non-empty path/],
      ['relative/jobs/job-0001', /jobDir must be an absolute path/],
      [
        '/insights-review-fixture/jobs/../escape',
        /jobDir must not contain '\.\.'/,
      ],
      [
        '/insights-review-fixture//jobs',
        /jobDir must not contain empty path segments/,
      ],
      [
        '/insights-review-fixture/jobs/\0',
        /jobDir must not contain NUL or backslash/,
      ],
      [
        '/insights-review-fixture/jobs\\job-0001',
        /jobDir must not contain NUL or backslash/,
      ],
      ['/', /jobDir must not contain empty path segments/],
    ];

    for (const [value, message] of invalid) {
      expect(
        () => buildWorkerSandboxProfile(options({ jobDir: value })),
        value,
      ).toThrow(message);
    }

    // Every path option shares the same absolute-path grammar.
    for (const key of [
      'jobDir',
      'workspaceRoot',
      'ompHomeDir',
      'bunPath',
    ] as const) {
      expect(
        () =>
          buildWorkerSandboxProfile(
            options({
              [key]: 'relative/path',
            } as Partial<WorkerSandboxProfileOptions>),
          ),
        key,
      ).toThrow(new RegExp(`${key} must be an absolute path`));
    }
  });

  test('rejects a jobDir that overlaps workspaceRoot or ompHomeDir', () => {
    const overlaps: ReadonlyArray<{
      label: string;
      overrides: Partial<WorkerSandboxProfileOptions>;
      message: RegExp;
    }> = [
      {
        label: 'jobDir inside workspaceRoot',
        overrides: { jobDir: `${WORKSPACE_ROOT}/job-0002` },
        message: /jobDir must not overlap workspaceRoot/,
      },
      {
        label: 'jobDir equal to workspaceRoot',
        overrides: { jobDir: WORKSPACE_ROOT },
        message: /jobDir must not overlap workspaceRoot/,
      },
      {
        label: 'workspaceRoot inside jobDir',
        overrides: { workspaceRoot: `${JOB_DIR}/workspace` },
        message: /jobDir must not overlap workspaceRoot/,
      },
      {
        label: 'case-folded workspaceRoot containment',
        overrides: { jobDir: `${WORKSPACE_ROOT}/JOB-0002` },
        message: /jobDir must not overlap workspaceRoot/,
      },
      {
        label: 'jobDir inside ompHomeDir',
        overrides: { jobDir: `${OMP_HOME_DIR}/job-0002` },
        message: /jobDir must not overlap ompHomeDir/,
      },
      {
        label: 'jobDir equal to ompHomeDir',
        overrides: { jobDir: OMP_HOME_DIR },
        message: /jobDir must not overlap ompHomeDir/,
      },
      {
        label: 'ompHomeDir inside jobDir',
        overrides: { ompHomeDir: `${JOB_DIR}/omp-home` },
        message: /jobDir must not overlap ompHomeDir/,
      },
      {
        label: 'case-folded ompHomeDir containment',
        overrides: { jobDir: `${OMP_HOME_DIR}/JOB-0002` },
        message: /jobDir must not overlap ompHomeDir/,
      },
    ];

    for (const { label, overrides, message } of overlaps) {
      expect(
        () => buildWorkerSandboxProfile(options(overrides)),
        label,
      ).toThrow(message);
    }
  });

  test('rejects a bunPath inside the writable jobDir', () => {
    for (const bunPath of [
      `${JOB_DIR}/bin/bun`,
      JOB_DIR,
      `${JOB_DIR}/BIN/bun`,
    ]) {
      expect(
        () => buildWorkerSandboxProfile(options({ bunPath })),
        bunPath,
      ).toThrow(/bunPath must not be inside the writable jobDir/);
    }

    // A bun binary outside the writable tree remains valid.
    expect(profileFor({ bunPath: `${WORKSPACE_ROOT}/bin/bun` })).toContain(
      `(allow process-exec ${literal(`${WORKSPACE_ROOT}/bin/bun`)})`,
    );
  });
});
