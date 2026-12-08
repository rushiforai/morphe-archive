import { describe, expect, test } from 'bun:test';

import {
  brokerSandboxEnvironment,
  buildBrokerSandboxProfile,
  type BrokerSandboxProfileOptions,
} from './sandbox-profile-broker';

const JOB_DIR = '/insights-review-fixture/jobs/job-0001';
const WORKSPACE_ROOT = '/insights-review-fixture/workspace';
const BROKER_SOCKET = '/insights-review-fixture/broker/broker.sock';
const BUN_PATH = '/insights-review-fixture/bin/bun';

function options(
  overrides: Partial<BrokerSandboxProfileOptions> = {},
): BrokerSandboxProfileOptions {
  return {
    jobDir: JOB_DIR,
    workspaceRoot: WORKSPACE_ROOT,
    brokerSocketPath: BROKER_SOCKET,
    bunPath: BUN_PATH,
    ...overrides,
  };
}

function profileFor(
  overrides: Partial<BrokerSandboxProfileOptions> = {},
): string {
  return buildBrokerSandboxProfile(options(overrides)).profile;
}

function literal(path: string): string {
  return `(literal "${path}")`;
}

function subpath(path: string): string {
  return `(subpath "${path}")`;
}

describe('buildBrokerSandboxProfile', () => {
  test('renders default-deny with exactly one Unix-socket network grant', () => {
    const profile = profileFor();
    expect(profile.split('\n')).toEqual([
      '(version 1)',
      '(deny default)',
      `(allow process-exec ${literal(BUN_PATH)})`,
      '(allow sysctl-read)',
      '(allow system-socket)',
      `(allow file-read* ${[
        ...[
          '/usr/lib',
          '/System/Library',
          '/bin',
          '/usr/bin',
          '/usr/share',
          '/private/etc',
        ].map(subpath),
        ...['/dev/null', '/dev/urandom', '/dev/random'].map(literal),
        literal('/'),
        literal(BUN_PATH),
        subpath(WORKSPACE_ROOT),
        subpath(JOB_DIR),
        literal('/insights-review-fixture/broker'),
        literal(BROKER_SOCKET),
      ].join(' ')})`,
      `(allow file-write* ${subpath(JOB_DIR)} ${literal('/dev/null')})`,
      `(allow network-outbound (remote unix-socket (path "${BROKER_SOCKET}")))`,
    ]);
  });

  test('grants no general network, TCP, DNS, mach lookup, or OMP home', () => {
    const profile = profileFor();
    expect(profile).not.toContain('(allow network-outbound)\n');
    expect(profile).not.toContain('(allow network-outbound) ');
    expect(profile).not.toMatch(/\(allow\s+network-outbound\s*\)/);
    expect(profile).not.toContain('mach-lookup');
    expect(profile).not.toContain('/omp-home');
    expect(profile).not.toContain('agent.db');
    expect(profile).not.toContain('host-port');
    // The only network line names the exact socket path.
    const networkLines = profile
      .split('\n')
      .filter((line) => line.includes('network-outbound'));
    expect(networkLines).toEqual([
      `(allow network-outbound (remote unix-socket (path "${BROKER_SOCKET}")))`,
    ]);
  });

  test('read and write roots are the workspace and job only', () => {
    const profile = profileFor();
    const readLine = profile
      .split('\n')
      .find((line) => line.startsWith('(allow file-read*'))!;
    const writeLine = profile
      .split('\n')
      .find((line) => line.startsWith('(allow file-write*'))!;
    expect(readLine).toContain(subpath(WORKSPACE_ROOT));
    expect(readLine).toContain(subpath(JOB_DIR));
    expect(readLine).toContain(literal(BROKER_SOCKET));
    expect(writeLine).toContain(subpath(JOB_DIR));
    expect(writeLine).toContain(literal('/dev/null'));
    expect(writeLine).not.toContain(subpath(WORKSPACE_ROOT));
  });

  test('rejects overlapping, root, relative, and traversal paths', () => {
    expect(() => profileFor({ jobDir: `${WORKSPACE_ROOT}/job` })).toThrow(
      'must not overlap',
    );
    expect(() =>
      profileFor({ brokerSocketPath: `${JOB_DIR}/broker.sock` }),
    ).toThrow('must not overlap');
    expect(() =>
      profileFor({ brokerSocketPath: `${WORKSPACE_ROOT}/broker.sock` }),
    ).toThrow('must not overlap');
    expect(() => profileFor({ bunPath: `${JOB_DIR}/bun` })).toThrow(
      'must not be inside the writable jobDir',
    );
    expect(() => profileFor({ jobDir: '/' })).toThrow(
      'must not be the filesystem root',
    );
    expect(() => profileFor({ jobDir: 'relative/job' })).toThrow(
      'must be an absolute path',
    );
    expect(() =>
      profileFor({ workspaceRoot: '/insights-review-fixture/../workspace' }),
    ).toThrow("must not contain '..'");
    expect(() =>
      profileFor({
        brokerSocketPath: '/insights-review-fixture/broker/../b.sock',
      }),
    ).toThrow("must not contain '..'");
    expect(() =>
      buildBrokerSandboxProfile({
        ...options(),
        ompHomeDir: '/insights-review-fixture/omp-home',
      } as BrokerSandboxProfileOptions),
    ).toThrow('unknown');
  });

  test('sandbox environment never points at OMP home or ambient preload hooks', () => {
    const env = brokerSandboxEnvironment(JOB_DIR);
    expect(env['HOME']).toBe(`${JOB_DIR}/home`);
    expect(env['TMPDIR']).toBe(`${JOB_DIR}/tmp`);
    expect(env['PATH']).toBe('/usr/bin:/bin');
    expect(env['BUN_OPTIONS']).toBeUndefined();
    expect(env['NODE_OPTIONS']).toBeUndefined();
    expect(Object.values(env)).not.toContain('/omp-home');
  });
});
