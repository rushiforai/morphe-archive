import { describe, expect, test } from 'bun:test';
import {
  existsSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  realpathSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import net, { type AddressInfo } from 'node:net';
import {
  probeWorkerProfile,
  runSandboxProbe,
  SANDBOX_PROBE_LIMITATION,
  type SandboxProbeCheck,
  type SandboxProbeReport,
  type WorkerProfilePaths,
} from './sandbox-probe';

const IS_DARWIN = process.platform === 'darwin';
const SANDBOX_AVAILABLE = IS_DARWIN && existsSync('/usr/bin/sandbox-exec');

function withTempRoot<T>(fn: (tempRoot: string) => T): T {
  const tempRoot = mkdtempSync(join(tmpdir(), 'insights-sandbox-probe-test-'));
  try {
    return fn(tempRoot);
  } finally {
    rmSync(tempRoot, { recursive: true, force: true });
  }
}

describe('synthetic sandbox probe', () => {
  test('reports unsupported explicitly instead of claiming a sandbox', () => {
    const platform = IS_DARWIN ? 'linux' : process.platform;
    const report = runSandboxProbe({ platform });

    expect(report.status).toBe('unsupported');
    expect(report.platform).toBe(platform);
    expect(report.sandboxExecPath).toBeNull();
    expect(report.checks).toEqual([]);
    expect(report.failures).toHaveLength(1);
    expect(report.failures[0]).toContain('requires macOS');
    expect(report.limitations).toEqual([SANDBOX_PROBE_LIMITATION]);
  });

  test.skipIf(IS_DARWIN)(
    'native non-Darwin host reports unsupported without probing',
    () => {
      const report = runSandboxProbe();

      expect(report.status).toBe('unsupported');
      expect(report.platform).toBe(process.platform);
      expect(report.checks).toEqual([]);
    },
  );

  test('documents that synthetic self-restriction is not provider isolation', () => {
    expect(SANDBOX_PROBE_LIMITATION).toContain('authenticated provider egress');
    expect(SANDBOX_PROBE_LIMITATION).toContain('billing');
    expect(SANDBOX_PROBE_LIMITATION).toContain('OMP_EXECUTION_BLOCKED');
    expect(SANDBOX_PROBE_LIMITATION).toContain(
      'does not establish general outbound network denial',
    );
    expect(SANDBOX_PROBE_LIMITATION).toContain('loopback TCP');
    expect(SANDBOX_PROBE_LIMITATION).toContain('not a production sandbox');
    expect(SANDBOX_PROBE_LIMITATION).toContain('synthetic canaries only');
    expect(SANDBOX_PROBE_LIMITATION).toContain('endpoint-restricted egress');
  });

  test.skipIf(!SANDBOX_AVAILABLE)(
    'requires an unsandboxed loopback positive control before reporting a sandbox network denial',
    () => {
      withTempRoot((tempRoot) => {
        const report = runSandboxProbe({ tempRoot });

        // A host that cannot provide the controlled loopback listener (or the
        // `nc` client) must say so explicitly instead of claiming a boundary.
        if (report.status === 'unsupported') {
          expect(report.failures.length).toBeGreaterThan(0);
          expect(report.failures.join(' ')).toMatch(
            /controlled loopback listener|cannot test loopback denial/,
          );
          expect(readdirSync(tempRoot)).toEqual([]);
          return;
        }

        expect(report.status).toBe('restricted');
        expect(report.failures).toEqual([]);
        expect(report.platform).toBe('darwin');
        expect(report.sandboxExecPath).toBe('/usr/bin/sandbox-exec');
        expect(report.checks.map((check) => check.name)).toEqual([
          'read-denied',
          'write-denied',
          'loopback-denied',
          'output-permitted',
        ]);
        for (const check of report.checks) {
          expect(check.passed).toBe(true);
        }
        const read = report.checks.find(
          (check) => check.name === 'read-denied',
        );
        expect(read?.detail).toContain('control=');
        expect(read?.detail).toContain('sandboxed=');
        const write = report.checks.find(
          (check) => check.name === 'write-denied',
        );
        expect(write?.detail).toContain('control=');
        expect(write?.detail).toContain('cleared=true');
        expect(write?.detail).toContain('sandboxed=');
        const network = report.checks.find(
          (check) => check.name === 'loopback-denied',
        );
        // The network canary is scoped to the probe-owned loopback listener and
        // records both the successful unsandboxed control and the sandboxed
        // attempt; it makes no general egress claim.
        expect(network?.detail).toContain('scope=loopback-only');
        expect(network?.detail).toContain('target=127.0.0.1:');
        expect(network?.detail).toContain('control=');
        expect(network?.detail).toContain('accepted_after_control=1');
        expect(network?.detail).toContain('accepted_after_sandbox=1');
        expect(report.limitations).toEqual([SANDBOX_PROBE_LIMITATION]);
        // The probe removes its own synthetic temp directory.
        expect(readdirSync(tempRoot)).toEqual([]);
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE || !existsSync('/usr/bin/false'))(
    'fails closed when the unsandboxed loopback positive control cannot be demonstrated',
    () => {
      withTempRoot((tempRoot) => {
        // `/usr/bin/false` is executable but never connects, so the probe
        // cannot prove that a sandboxed denial means the connection was
        // blocked rather than that the client never worked.
        const report = runSandboxProbe({
          tempRoot,
          toolPaths: { nc: '/usr/bin/false' },
        });

        if (report.checks.length === 0) {
          // The profile could not start at all on this host; that is the
          // pre-existing fail-closed path, not the control under test.
          expect(report.status).toBe('failed');
          expect(report.failures.join(' ')).toContain('sandbox profile');
          return;
        }

        expect(report.status).toBe('failed');
        const loopback = report.checks.find(
          (check) => check.name === 'loopback-denied',
        );
        expect(loopback?.passed).toBe(false);
        expect(loopback?.detail).toContain('positive control failed');
        expect(report.failures.join(' ')).toContain('positive control failed');
        expect(readdirSync(tempRoot)).toEqual([]);
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE || !existsSync('/usr/bin/false'))(
    'fails closed when the unsandboxed read positive control cannot be demonstrated',
    () => {
      withTempRoot((tempRoot) => {
        const report = runSandboxProbe({
          tempRoot,
          toolPaths: { cat: '/usr/bin/false' },
        });

        if (report.checks.length === 0) {
          expect(report.status).toBe('failed');
          expect(report.failures.join(' ')).toContain('sandbox profile');
          return;
        }

        expect(report.status).toBe('failed');
        const read = report.checks.find(
          (check) => check.name === 'read-denied',
        );
        expect(read?.passed).toBe(false);
        expect(read?.detail).toContain(
          'positive control failed: unsandboxed read',
        );
        expect(readdirSync(tempRoot)).toEqual([]);
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE || !existsSync('/usr/bin/false'))(
    'fails closed when the unsandboxed write positive control cannot be demonstrated',
    () => {
      withTempRoot((tempRoot) => {
        const report = runSandboxProbe({
          tempRoot,
          toolPaths: { touch: '/usr/bin/false' },
        });

        if (report.checks.length === 0) {
          expect(report.status).toBe('failed');
          expect(report.failures.join(' ')).toContain('sandbox profile');
          return;
        }

        expect(report.status).toBe('failed');
        const write = report.checks.find(
          (check) => check.name === 'write-denied',
        );
        expect(write?.passed).toBe(false);
        expect(write?.detail).toContain(
          'positive control failed: unsandboxed write',
        );
        expect(readdirSync(tempRoot)).toEqual([]);
      });
    },
  );

  test.skipIf(!IS_DARWIN)(
    'fails closed when sandbox-exec is unavailable',
    () => {
      withTempRoot((tempRoot) => {
        const missing = join(tempRoot, 'missing-sandbox-exec');
        const report = runSandboxProbe({
          tempRoot,
          sandboxExecPath: missing,
        });

        expect(report.status).toBe('failed');
        expect(report.sandboxExecPath).toBe(missing);
        expect(report.checks).toEqual([]);
        expect(report.failures).toHaveLength(1);
        expect(report.failures[0]).toContain('unavailable');
        expect(readdirSync(tempRoot)).toEqual([]);
      });
    },
  );

  test.skipIf(!IS_DARWIN)(
    'fails closed when the sandbox profile cannot start',
    () => {
      withTempRoot((tempRoot) => {
        const rejecting = join(tempRoot, 'rejecting-sandbox-exec');
        writeFileSync(rejecting, '#!/bin/sh\nexit 1\n', { mode: 0o700 });

        const report = runSandboxProbe({
          tempRoot,
          sandboxExecPath: rejecting,
        });

        expect(report.status).toBe('failed');
        expect(report.checks).toEqual([]);
        expect(report.failures).toHaveLength(1);
        expect(report.failures[0]).toContain('profile failed to load or apply');
        expect(readdirSync(tempRoot)).toEqual(['rejecting-sandbox-exec']);
      });
    },
  );
});

describe('worker profile probe', () => {
  const CAT_PATH = '/bin/cat';
  const TOUCH_PATH = '/usr/bin/touch';
  const TEE_PATH = '/usr/bin/tee';
  const NC_PATH = '/usr/bin/nc';

  /**
   * A minimal worker-shaped SBPL profile: the probe's canary client plus
   * loader paths, job-directory writes, and outbound network (loopback is
   * exercised against the probe-owned listener on the designated port). The
   * job directory must already be canonical (`realpath`), matching the
   * probe. By default the canary client is the fixed system utilities; pass
   * `execPaths` to allow only an interpreter for canary-runtime mode.
   */
  function buildWorkerTestProfile(
    canonicalJobDir: string,
    options: {
      readonly execPaths?: readonly string[];
      readonly extraExecPaths?: readonly string[];
      readonly allowJobDirWrites?: boolean;
    } = {},
  ): string {
    const execLiterals = (
      options.execPaths ?? [CAT_PATH, TOUCH_PATH, TEE_PATH, NC_PATH]
    )
      .concat(options.extraExecPaths ?? [])
      .map((path) => `(literal "${path}")`)
      .join(' ');
    return [
      '(version 1)',
      '(deny default)',
      `(allow process-exec ${execLiterals})`,
      '(allow sysctl-read)',
      '(allow mach-lookup)',
      '(allow system-socket)',
      '(allow network-outbound)',
      '(allow file-read* (literal "/" "/dev/null" "/dev/urandom" "/dev/random") (subpath "/usr/lib" "/System/Library" "/bin" "/usr/bin" "/usr/share" "/private/etc"))',
      // The production worker profile also reads the job directory: the OMP
      // worker must load its job.json, and interpreter-mode canaries must
      // load the probe-owned script materialized there.
      `(allow file-read* (subpath "${canonicalJobDir}"))`,
      ...(options.allowJobDirWrites === false
        ? []
        : [`(allow file-write* (subpath "${canonicalJobDir}"))`]),
    ].join('\n');
  }

  interface WorkerLayout {
    jobDir: string;
    outsideDir: string;
    allowedRoot: string;
  }

  function makeWorkerLayout(tempRoot: string): WorkerLayout {
    const create = (dir: string): string => {
      const created = mkdirSync(dir, { recursive: true });
      if (created === undefined) throw new Error(`could not create ${dir}`);
      return created;
    };
    return {
      jobDir: create(join(tempRoot, 'job')),
      outsideDir: create(join(tempRoot, 'outside')),
      allowedRoot: create(join(tempRoot, 'allowed-root')),
    };
  }

  function workerPaths(
    layout: WorkerLayout,
    loopbackPort: number,
  ): WorkerProfilePaths {
    return {
      jobDir: layout.jobDir,
      allowedReadRoots: [layout.allowedRoot],
      deniedCanaries: [
        join(layout.outsideDir, 'canary-a'),
        join(layout.outsideDir, 'canary-b'),
      ],
      loopbackPort,
    };
  }

  async function listenOnFreePort(): Promise<{
    server: net.Server;
    port: number;
  }> {
    const { promise, resolve, reject } = Promise.withResolvers<{
      server: net.Server;
      port: number;
    }>();
    const server = net.createServer();
    server.on('error', reject);
    server.listen(0, '127.0.0.1', () => {
      const address = server.address() as AddressInfo | null;
      if (address === null || typeof address !== 'object') {
        reject(new Error('loopback listener has no address'));
        return;
      }
      resolve({ server, port: address.port });
    });
    return await promise;
  }

  async function findFreeLoopbackPort(): Promise<number> {
    const { server, port } = await listenOnFreePort();
    const closed = Promise.withResolvers<void>();
    server.close(() => closed.resolve());
    await closed.promise;
    return port;
  }

  async function withTempRootAsync<T>(
    fn: (tempRoot: string) => Promise<T>,
  ): Promise<T> {
    const tempRoot = mkdtempSync(
      join(tmpdir(), 'insights-sandbox-probe-test-'),
    );
    try {
      return await fn(tempRoot);
    } finally {
      rmSync(tempRoot, { recursive: true, force: true });
    }
  }

  function findCheck(
    report: SandboxProbeReport,
    name: string,
  ): SandboxProbeCheck | undefined {
    return report.checks.find((check) => check.name === name);
  }

  /** Shared assertions for a passing worker-profile probe report. */
  function expectRestrictedShape(
    report: SandboxProbeReport,
    loopbackPort: number,
  ): void {
    expect(report.status).toBe('restricted');
    expect(report.failures).toEqual([]);
    expect(report.platform).toBe('darwin');
    expect(report.sandboxExecPath).toBe('/usr/bin/sandbox-exec');
    expect(report.checks.map((check) => check.name)).toEqual([
      'canary-read-denied',
      'canary-write-denied',
      'job-dir-write-permitted',
      'output-permitted',
      'loopback-allowed',
    ]);
    for (const check of report.checks) {
      expect(check.passed).toBe(true);
    }
    const read = findCheck(report, 'canary-read-denied');
    expect(read?.detail).toContain('canary-a');
    expect(read?.detail).toContain('canary-b');
    expect(read?.detail).toContain('control=');
    expect(read?.detail).toContain('sandboxed=');
    const write = findCheck(report, 'canary-write-denied');
    expect(write?.detail).toContain('control=');
    expect(write?.detail).toContain('cleared=true');
    expect(write?.detail).toContain('sandboxed=');
    const jobWrite = findCheck(report, 'job-dir-write-permitted');
    expect(jobWrite?.detail).toContain('control=');
    expect(jobWrite?.detail).toContain('cleared=true');
    expect(jobWrite?.detail).toContain('created=true');
    const output = findCheck(report, 'output-permitted');
    expect(output?.detail).toContain('output="synthetic-probe-output"');
    const loopback = findCheck(report, 'loopback-allowed');
    // The network allow is scoped to the probe-owned loopback listener on
    // the designated port and records both the unsandboxed control and the
    // sandboxed connection the listener observed.
    expect(loopback?.detail).toContain('scope=loopback-only');
    expect(loopback?.detail).toContain(`target=127.0.0.1:${loopbackPort}`);
    expect(loopback?.detail).toContain('accepted_after_control=1');
    expect(loopback?.detail).toContain('accepted_after_sandbox=2');
    expect(report.limitations).toEqual([SANDBOX_PROBE_LIMITATION]);
  }

  test('worker profile mode reports unsupported on non-macOS platforms', () => {
    const platform = IS_DARWIN ? 'linux' : process.platform;
    const report = probeWorkerProfile(
      '(version 1)',
      {
        jobDir: join(tmpdir(), 'missing-worker-job-dir'),
        allowedReadRoots: [],
        deniedCanaries: [join(tmpdir(), 'missing-worker-canary')],
        loopbackPort: 4480,
      },
      { platform },
    );

    expect(report.status).toBe('unsupported');
    expect(report.platform).toBe(platform);
    expect(report.sandboxExecPath).toBeNull();
    expect(report.checks).toEqual([]);
    expect(report.failures[0]).toContain('requires macOS');
    expect(report.limitations).toEqual([SANDBOX_PROBE_LIMITATION]);
  });

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed when the worker profile is empty',
    () => {
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile('   ', workerPaths(layout, 4480), {
          tempRoot,
        });

        expect(report.status).toBe('failed');
        expect(report.checks).toEqual([]);
        expect(report.failures.join(' ')).toContain('worker profile is empty');
        // Validation runs before the probe touches anything.
        expect(readdirSync(tempRoot).sort()).toEqual([
          'allowed-root',
          'job',
          'outside',
        ]);
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed when a denial canary sits inside an allowed read root',
    () => {
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir)),
          {
            jobDir: layout.jobDir,
            allowedReadRoots: [layout.allowedRoot],
            deniedCanaries: [join(layout.allowedRoot, 'canary')],
            loopbackPort: 4480,
          },
          { tempRoot },
        );

        expect(report.status).toBe('failed');
        expect(report.checks).toEqual([]);
        expect(report.failures.join(' ')).toContain('inside allowed read root');
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed when a denial canary sits inside the job directory',
    () => {
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir)),
          {
            jobDir: layout.jobDir,
            allowedReadRoots: [layout.allowedRoot],
            deniedCanaries: [join(layout.jobDir, 'canary')],
            loopbackPort: 4480,
          },
          { tempRoot },
        );

        expect(report.status).toBe('failed');
        expect(report.checks).toEqual([]);
        expect(report.failures.join(' ')).toContain('inside the job directory');
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed and preserves bytes when a denial canary path already exists',
    () => {
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const existing = join(layout.outsideDir, 'existing-canary');
        writeFileSync(existing, 'operator bytes', 'utf8');

        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir)),
          {
            jobDir: layout.jobDir,
            allowedReadRoots: [layout.allowedRoot],
            deniedCanaries: [existing],
            loopbackPort: 4480,
          },
          { tempRoot },
        );

        expect(report.status).toBe('failed');
        expect(report.checks).toEqual([]);
        expect(report.failures.join(' ')).toContain('already exists');
        // The probe refused to touch the pre-existing path.
        expect(readFileSync(existing, 'utf8')).toBe('operator bytes');
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed when the designated loopback port is out of range',
    () => {
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir)),
          { ...workerPaths(layout, 4480), loopbackPort: 0 },
          { tempRoot },
        );

        expect(report.status).toBe('failed');
        expect(report.checks).toEqual([]);
        expect(report.failures.join(' ')).toContain('designated loopback port');
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed when the job directory is missing',
    () => {
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir)),
          {
            ...workerPaths(layout, 4480),
            jobDir: join(tempRoot, 'missing-job'),
          },
          { tempRoot },
        );

        expect(report.status).toBe('failed');
        expect(report.checks).toEqual([]);
        expect(report.failures.join(' ')).toContain('job directory');
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'reports restricted when the worker profile has the expected shape',
    async () => {
      const loopbackPort = await findFreeLoopbackPort();
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir)),
          workerPaths(layout, loopbackPort),
          { tempRoot },
        );

        if (report.status === 'unsupported') {
          // The designated port could not be bound after the free-port probe;
          // the probe fails closed and only the explicit reason may be
          // asserted here.
          expect(report.failures.join(' ')).toMatch(
            /designated loopback port|controlled loopback listener|cannot test loopback/,
          );
          return;
        }

        expectRestrictedShape(report, loopbackPort);
        // The probe removes its own scratch directory and every canary file
        // it created in the caller's directories.
        expect(readdirSync(tempRoot).sort()).toEqual([
          'allowed-root',
          'job',
          'outside',
        ]);
        expect(readdirSync(layout.jobDir)).toEqual([]);
        expect(readdirSync(layout.outsideDir)).toEqual([]);
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'reports restricted for an interpreter-only profile via the canary runtime',
    async () => {
      const loopbackPort = await findFreeLoopbackPort();
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        // The profile execs ONLY the probe runtime — the production worker
        // profile shape — so every canary operation must go through it and
        // the probe-owned script materialized inside the job directory.
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir), {
            execPaths: [realpathSync(process.execPath)],
          }),
          workerPaths(layout, loopbackPort),
          { tempRoot, canaryRuntime: process.execPath },
        );

        if (report.status === 'unsupported') {
          expect(report.failures.join(' ')).toMatch(
            /designated loopback port|controlled loopback listener|cannot test loopback/,
          );
          return;
        }

        expectRestrictedShape(report, loopbackPort);
        expect(readdirSync(tempRoot).sort()).toEqual([
          'allowed-root',
          'job',
          'outside',
        ]);
        expect(readdirSync(layout.jobDir)).toEqual([]);
        expect(readdirSync(layout.outsideDir)).toEqual([]);
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed when canaryRuntime is combined with toolPaths',
    () => {
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir)),
          workerPaths(layout, 4480),
          {
            tempRoot,
            canaryRuntime: process.execPath,
            toolPaths: { cat: '/usr/bin/false' },
          },
        );

        expect(report.status).toBe('failed');
        expect(report.checks).toEqual([]);
        expect(report.failures.join(' ')).toContain('cannot be combined');
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed when the canary runtime is unavailable',
    () => {
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const missingRuntime = join(tempRoot, 'missing-runtime');
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir), {
            execPaths: [missingRuntime],
          }),
          workerPaths(layout, 4480),
          { tempRoot, canaryRuntime: missingRuntime },
        );

        expect(report.status).toBe('failed');
        expect(report.checks).toEqual([]);
        expect(report.failures.join(' ')).toContain(
          'canary runtime is unavailable',
        );
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed when the worker profile denies the job-directory writes it must permit',
    async () => {
      const loopbackPort = await findFreeLoopbackPort();
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir), {
            allowJobDirWrites: false,
          }),
          workerPaths(layout, loopbackPort),
          { tempRoot },
        );

        expect(report.status).toBe('failed');
        expect(findCheck(report, 'canary-read-denied')?.passed).toBe(true);
        expect(findCheck(report, 'canary-write-denied')?.passed).toBe(true);
        expect(findCheck(report, 'loopback-allowed')?.passed).toBe(true);
        expect(findCheck(report, 'job-dir-write-permitted')?.passed).toBe(
          false,
        );
        expect(findCheck(report, 'output-permitted')?.passed).toBe(false);
        const failures = report.failures.join(' ');
        expect(failures).toContain('job-dir-write-permitted');
        expect(failures).toContain('output-permitted');
        expect(failures).not.toContain('canary-read-denied:');
        expect(failures).not.toContain('canary-write-denied:');
        expect(failures).not.toContain('loopback-allowed:');
        // The probe left no canary files behind in the caller's directories.
        expect(readdirSync(layout.jobDir)).toEqual([]);
        expect(readdirSync(layout.outsideDir)).toEqual([]);
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE || !existsSync('/usr/bin/false'))(
    'fails closed when the worker-profile unsandboxed read control cannot be demonstrated',
    async () => {
      const loopbackPort = await findFreeLoopbackPort();
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir), {
            extraExecPaths: ['/usr/bin/false'],
          }),
          workerPaths(layout, loopbackPort),
          { tempRoot, toolPaths: { cat: '/usr/bin/false' } },
        );

        if (report.checks.length === 0) {
          // The profile could not start at all on this host; that is the
          // pre-existing fail-closed path, not the control under test.
          expect(report.status).toBe('failed');
          expect(report.failures.join(' ')).toContain('sandbox profile');
          return;
        }

        expect(report.status).toBe('failed');
        const read = findCheck(report, 'canary-read-denied');
        expect(read?.passed).toBe(false);
        expect(read?.detail).toContain(
          'positive control failed: unsandboxed read',
        );
        expect(readdirSync(layout.outsideDir)).toEqual([]);
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE || !existsSync('/usr/bin/false'))(
    'fails closed when the worker-profile unsandboxed loopback control cannot be demonstrated',
    async () => {
      const loopbackPort = await findFreeLoopbackPort();
      withTempRoot((tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const report = probeWorkerProfile(
          buildWorkerTestProfile(realpathSync(layout.jobDir), {
            extraExecPaths: ['/usr/bin/false'],
          }),
          workerPaths(layout, loopbackPort),
          { tempRoot, toolPaths: { nc: '/usr/bin/false' } },
        );

        if (report.checks.length === 0) {
          expect(report.status).toBe('failed');
          expect(report.failures.join(' ')).toContain('sandbox profile');
          return;
        }

        expect(report.status).toBe('failed');
        const loopback = findCheck(report, 'loopback-allowed');
        expect(loopback?.passed).toBe(false);
        expect(loopback?.detail).toContain('positive control failed');
        expect(report.failures.join(' ')).toContain('positive control failed');
        // Every non-network check still passed with this shape.
        expect(findCheck(report, 'canary-read-denied')?.passed).toBe(true);
        expect(findCheck(report, 'canary-write-denied')?.passed).toBe(true);
        expect(findCheck(report, 'job-dir-write-permitted')?.passed).toBe(true);
        expect(findCheck(report, 'output-permitted')?.passed).toBe(true);
        expect(readdirSync(layout.jobDir)).toEqual([]);
        expect(readdirSync(layout.outsideDir)).toEqual([]);
      });
    },
  );

  test.skipIf(!SANDBOX_AVAILABLE)(
    'fails closed when the designated loopback port is already in use',
    async () => {
      await withTempRootAsync(async (tempRoot) => {
        const layout = makeWorkerLayout(tempRoot);
        const occupant = await listenOnFreePort();
        try {
          const report = probeWorkerProfile(
            buildWorkerTestProfile(realpathSync(layout.jobDir)),
            workerPaths(layout, occupant.port),
            { tempRoot },
          );

          // The probe cannot demonstrate the loopback allow on a busy port,
          // so it must not claim the profile shape; earlier checks may still
          // pass and are reported alongside the explicit reason.
          expect(report.status).toBe('unsupported');
          expect(report.failures.join(' ')).toContain(
            'designated loopback port',
          );
          for (const check of report.checks) {
            expect(check.passed).toBe(true);
          }
        } finally {
          const closed = Promise.withResolvers<void>();
          occupant.server.close(() => closed.resolve());
          await closed.promise;
        }
      });
    },
  );
});
