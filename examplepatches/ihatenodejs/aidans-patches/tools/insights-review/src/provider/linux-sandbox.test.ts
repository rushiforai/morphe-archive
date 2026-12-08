import { afterAll, describe, expect, test } from 'bun:test';
import { spawn, spawnSync } from 'node:child_process';
import {
  chmodSync,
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
import net from 'node:net';
import dgram from 'node:dgram';

import {
  buildLinuxWorkerSandboxPlan,
  LINUX_WORKER_BROKER_SOCKET_NAME,
  LINUX_WORKER_GUARD_EXIT,
  LINUX_WORKER_SANDBOX_LIMITATIONS,
  probeLinuxWorkerSandbox,
  startLinuxWorkerSandbox,
  LINUX_WORKER_GUEST_PATHS,
} from './linux-sandbox';

const IS_LINUX = process.platform === 'linux';
const NATIVE_SOURCE = join(
  import.meta.dir,
  '..',
  '..',
  'native',
  'linux-worker-guard.c',
);
const TEST_ROOT = mkdtempSync(join(tmpdir(), 'insights-linux-sandbox-test-'));
const GUARD_DIR = join(TEST_ROOT, 'guard');
mkdirSync(GUARD_DIR, { recursive: true });
/** Executable placeholder for plan-only tests; never spawned. */
const PLAN_GUARD = join(GUARD_DIR, 'plan-guard');
writeFileSync(PLAN_GUARD, '#!/bin/sh\nexit 0\n', { mode: 0o755 });

function makePrivateDir(name: string): string {
  mkdirSync(name, { recursive: true, mode: 0o700 });
  chmodSync(name, 0o700);
  return name;
}

function waitForListening(
  server: net.Server | dgram.Socket,
  onListen: (resolve: () => void) => void,
): Promise<void> {
  return new Promise((resolve, reject) => {
    server.once('error', reject);
    onListen(resolve);
  });
}

/** Minimal stream helper for tests: read until the socket ends. */

interface Fixture {
  root: string;
  jobDir: string;
  codeRoot: string;
  stageDir: string;
  runtimePath: string;
  entryPath: string;
  brokerPath: string;
  brokerDir: string;
  brokerServer: net.Server;
}

async function makeFixture(): Promise<Fixture> {
  const root = mkdtempSync(join(TEST_ROOT, 'fixture-'));
  const jobDir = join(root, 'job');
  const codeRoot = join(root, 'code');
  const stageDir = join(root, 'stage');
  makePrivateDir(join(root, 'job'));
  mkdirSync(codeRoot, { recursive: true });
  mkdirSync(stageDir, { recursive: true });
  chmodSync(stageDir, 0o700);

  const runtimePath = join(root, 'runtime');
  writeFileSync(runtimePath, '#!/bin/sh\nexit 0\n', { mode: 0o755 });
  const entryPath = join(codeRoot, 'canary.mjs');
  writeFileSync(entryPath, 'export {};\n');

  // Mirror startMistralBroker's group mode: the broker directory lives
  // outside the writable job directory and is 0710 with a 0620 socket.
  const brokerDir = join(root, 'broker');
  mkdirSync(brokerDir, { mode: 0o710 });
  chmodSync(brokerDir, 0o710);
  const brokerPath = join(brokerDir, LINUX_WORKER_BROKER_SOCKET_NAME);
  const brokerServer = net.createServer();
  await waitForListening(brokerServer, (resolve) =>
    brokerServer.listen(brokerPath, resolve),
  );
  chmodSync(brokerPath, 0o620);

  return {
    root,
    jobDir,
    codeRoot,
    stageDir,
    runtimePath,
    entryPath,
    brokerPath,
    brokerDir,
    brokerServer,
  };
}

async function closeFixture(fixture: Fixture): Promise<void> {
  await new Promise<void>((resolve) =>
    fixture.brokerServer.close(() => resolve()),
  );
  rmSync(fixture.root, { recursive: true, force: true });
}

function baseOptions(fixture: Fixture) {
  return {
    guardPath: PLAN_GUARD,
    jobDir: fixture.jobDir,
    brokerSocketPath: fixture.brokerPath,
    runtimePath: fixture.runtimePath,
    codeRoot: fixture.codeRoot,
    entryPath: fixture.entryPath,
    stageDir: fixture.stageDir,
  };
}

function compileGuard(): { path: string | null; reason: string } {
  if (!IS_LINUX) return { path: null, reason: 'not Linux' };
  const prebuilt = process.env.INSIGHTS_LINUX_GUARD_BINARY;
  if (prebuilt) {
    const check = spawnSync(prebuilt, ['--help'], { encoding: 'utf8' });
    if (check.status === 0)
      return { path: realpathSync(prebuilt), reason: 'prebuilt guard' };
    return { path: null, reason: `prebuilt guard failed: ${check.stderr}` };
  }
  mkdirSync(GUARD_DIR, { recursive: true });
  for (const compiler of ['cc', 'gcc']) {
    const version = spawnSync(compiler, ['--version'], { encoding: 'utf8' });
    if (version.status !== 0) continue;
    const output = join(GUARD_DIR, 'linux-worker-guard');
    const build = spawnSync(
      compiler,
      ['-O2', '-Wall', '-Wextra', '-std=c11', '-o', output, NATIVE_SOURCE],
      { encoding: 'utf8' },
    );
    if (build.status === 0) return { path: output, reason: '' };
    return {
      path: null,
      reason: `compiler failed: ${build.stderr.trim().slice(0, 400)}`,
    };
  }
  return { path: null, reason: 'no C compiler (cc/gcc) installed' };
}

const BUILD = compileGuard();
const PROBE =
  BUILD.path === null
    ? null
    : probeLinuxWorkerSandbox({ guardPath: BUILD.path });
const SANDBOX_READY = PROBE?.status === 'supported';

afterAll(() => {
  rmSync(TEST_ROOT, { recursive: true, force: true });
});

describe('linux worker sandbox plan', () => {
  test('builds a fixed native invocation and refuses relative paths', async () => {
    const fixture = await makeFixture();
    try {
      const plan = buildLinuxWorkerSandboxPlan(baseOptions(fixture));
      expect(plan.argv.slice(0, 8)).toEqual([
        '--job',
        plan.jobDir,
        '--broker-socket',
        plan.brokerSocketPath,
        '--runtime',
        plan.runtimePath,
        '--code-root',
        plan.codeRoot,
      ]);
      expect(plan.argv.slice(8)).toEqual([
        '--entry',
        'canary.mjs',
        '--stage',
        plan.stageDir,
      ]);
      expect(plan.argv).toContain('--stage');
      expect(plan.guest).toBe(LINUX_WORKER_GUEST_PATHS);
      expect(plan.brokerSocketPath).toBe(
        join(realpathSync(fixture.brokerDir), LINUX_WORKER_BROKER_SOCKET_NAME),
      );
      expect(plan.brokerDir).toBe(realpathSync(fixture.brokerDir));
      expect(() =>
        buildLinuxWorkerSandboxPlan({
          ...baseOptions(fixture),
          jobDir: 'relative/job',
        }),
      ).toThrow(/absolute path/);
      expect(() =>
        buildLinuxWorkerSandboxPlan({
          ...baseOptions(fixture),
          entryPath: '../../etc/passwd',
        }),
      ).toThrow(/absolute path/);
      chmodSync(fixture.brokerDir, 0o700);
      chmodSync(fixture.brokerPath, 0o600);
      expect(() =>
        buildLinuxWorkerSandboxPlan(baseOptions(fixture)),
      ).not.toThrow();
    } finally {
      await closeFixture(fixture);
    }
  });

  test('rejects a non-private job directory, missing broker, and overlapping roots', async () => {
    const fixture = await makeFixture();
    try {
      chmodSync(fixture.jobDir, 0o755);
      expect(() => buildLinuxWorkerSandboxPlan(baseOptions(fixture))).toThrow(
        /private \(mode 0700\)/,
      );
      chmodSync(fixture.jobDir, 0o700);
    } finally {
      await closeFixture(fixture);
    }

    const missing = await makeFixture();
    try {
      await new Promise<void>((resolve) =>
        missing.brokerServer.close(() => resolve()),
      );
      rmSync(missing.brokerPath, { force: true });
      expect(() => buildLinuxWorkerSandboxPlan(baseOptions(missing))).toThrow(
        /broker socket/,
      );
    } finally {
      rmSync(missing.root, { recursive: true, force: true });
    }

    const overlap = await makeFixture();
    try {
      const nestedStage = join(overlap.jobDir, 'stage');
      mkdirSync(nestedStage, { recursive: true });
      chmodSync(nestedStage, 0o700);
      expect(() =>
        buildLinuxWorkerSandboxPlan({
          ...baseOptions(overlap),
          stageDir: nestedStage,
        }),
      ).toThrow(/must not overlap/);
      const socketInJob = join(overlap.jobDir, 'broker.sock');
      expect(() =>
        buildLinuxWorkerSandboxPlan({
          ...baseOptions(overlap),
          brokerSocketPath: socketInJob,
        }),
      ).toThrow(/must not overlap|outside the writable|broker socket/);
    } finally {
      await closeFixture(overlap);
    }
  });

  test('rejects a non-empty stage and an invalid timeout', async () => {
    const fixture = await makeFixture();
    try {
      writeFileSync(join(fixture.stageDir, 'leftover'), 'x');
      expect(() => buildLinuxWorkerSandboxPlan(baseOptions(fixture))).toThrow(
        /stageDir must be empty/,
      );
      rmSync(join(fixture.stageDir, 'leftover'), { force: true });
      expect(() =>
        buildLinuxWorkerSandboxPlan({
          ...baseOptions(fixture),
          timeoutMs: 0,
        }),
      ).toThrow(/timeoutMs/);
      expect(() =>
        buildLinuxWorkerSandboxPlan({
          ...baseOptions(fixture),
          timeoutMs: 1.5,
        }),
      ).toThrow(/timeoutMs/);
    } finally {
      await closeFixture(fixture);
    }
  });

  test('documents its residuals rather than claiming a complete jail', () => {
    expect(LINUX_WORKER_SANDBOX_LIMITATIONS.length).toBeGreaterThanOrEqual(3);
    expect(LINUX_WORKER_SANDBOX_LIMITATIONS.join(' ')).toContain('interpreter');
    expect(LINUX_WORKER_SANDBOX_LIMITATIONS.join(' ')).toContain('cgroup');
  });
});

describe('linux worker sandbox host probing', () => {
  test('reports unsupported without claiming isolation on a non-Linux host', () => {
    if (IS_LINUX) return;
    const result = probeLinuxWorkerSandbox({
      guardPath: PLAN_GUARD,
    });
    expect(result.status).toBe('unsupported');
    expect(result.detail).toContain(process.platform);
  });

  test.skipIf(!IS_LINUX)(
    'treats a missing native guard as a failure, not a sandbox',
    () => {
      const result = probeLinuxWorkerSandbox({
        guardPath: join(TEST_ROOT, 'does-not-exist'),
      });
      expect(result.status).toBe('failed');
    },
  );

  test.skipIf(IS_LINUX)(
    'refuses to spawn a Linux worker on a non-Linux host',
    async () => {
      await expect(
        startLinuxWorkerSandbox({
          guardPath: join(GUARD_DIR, 'linux-worker-guard'),
          jobDir: '/tmp',
          brokerSocketPath: '/tmp/broker.sock',
          runtimePath: '/bin/sh',
          codeRoot: '/tmp',
          entryPath: '/tmp/x',
        }),
      ).rejects.toThrow(/native Linux isolation is unavailable/);
    },
  );
});

interface CanaryReport {
  broker: boolean;
  tcp: boolean;
  udp: boolean;
  readSecret: boolean;
  writeOutside: boolean;
  writeJob: boolean;
  writeTmp: boolean;
  execShell: boolean;
  foreignExec: string;
  ioUring: string;
  moduleResolved: boolean;
  runtimeExec: boolean;
  capEff: string | null;
  capPrm: string | null;
  capInh: string | null;
  capAmb: string | null;
  capBnd: string | null;
  noNewPrivs: string | null;
  initCapEff: string | null;
  initCapBnd: string | null;
  initPtrace: string;
  jobUid: number | null;
  envLeak: boolean;
  uid: number | null;
  home: string | null;
  jobEnv: string | null;
  brokerEnv: string | null;
  etcHostname: string | null;
}

const TREE_MARKER = 'INSIGHTS_LINUX_SANDBOX_TREE_MARKER';

function canaryScript(options: {
  brokerPath: string;
  secretPath: string;
  outsidePath: string;
  resultPath: string;
  tcpPort: number;
  udpPort: number;
}): string {
  return `import fs from 'node:fs';
import net from 'node:net';
import dgram from 'node:dgram';
import { spawn, spawnSync } from 'node:child_process';
import { dlopen, FFIType } from 'bun:ffi';

const hostMode = process.env.CANARY_HOST_MODE === '1';
const brokerPath = hostMode ? ${JSON.stringify(options.brokerPath)} : '/job/broker.sock';
const resultPath = hostMode ? ${JSON.stringify(options.resultPath)} : '/job/canary.json';
const secretPath = ${JSON.stringify(options.secretPath)};
const outsidePath = ${JSON.stringify(options.outsidePath)};

const report = {
  broker: false,
  tcp: false,
  udp: false,
  readSecret: false,
  writeOutside: false,
  writeJob: false,
  writeTmp: false,
  execShell: false,
  foreignExec: 'not-run',
  ioUring: 'unavailable',
  moduleResolved: false,
  runtimeExec: false,
  capEff: null,
  capPrm: null,
  capInh: null,
  capAmb: null,
  capBnd: null,
  noNewPrivs: null,
  initCapEff: null,
  initCapBnd: null,
  initPtrace: 'skipped',
  jobUid: null,
  envLeak: 'CANARY_SECRET_TOKEN' in process.env,
  uid: typeof process.getuid === 'function' ? process.getuid() : null,
  home: process.env.HOME ?? null,
  jobEnv: process.env.INSIGHTS_JOB_DIR ?? null,
  brokerEnv: process.env.INSIGHTS_BROKER_SOCKET ?? null,
  etcHostname: null,
};

report.broker = await new Promise((resolve) => {
  const socket = net.connect(brokerPath);
  let response = '';
  socket.on('connect', () => {
    const body = '{}';
    socket.write('POST /v1/chat/completions HTTP/1.1\\r\\nHost: broker\\r\\nContent-Length: ' + body.length + '\\r\\nConnection: close\\r\\n\\r\\n' + body);
  });
  socket.on('data', (chunk) => { response += chunk.toString('utf8'); });
  socket.on('close', () => resolve(response.startsWith('HTTP/1.1 200')));
  socket.on('error', () => resolve(false));
  socket.setTimeout(3000, () => { socket.destroy(); resolve(false); });
});

report.tcp = await new Promise((resolve) => {
  const socket = net.connect(${options.tcpPort}, '127.0.0.1');
  socket.on('connect', () => { socket.destroy(); resolve(true); });
  socket.on('error', () => resolve(false));
  socket.setTimeout(1500, () => { socket.destroy(); resolve(false); });
});

report.udp = await new Promise((resolve) => {
  let socket;
  try { socket = dgram.createSocket('udp4'); } catch { return resolve(false); }
  let settled = false;
  const finish = (value) => { if (settled) return; settled = true; try { socket.close(); } catch {} resolve(value); };
  socket.on('error', () => finish(false));
  try {
    socket.send('canary', ${options.udpPort}, '127.0.0.1', (error) => finish(!error));
  } catch { finish(false); }
  setTimeout(() => finish(false), 1500);
});

try { fs.readFileSync(secretPath); report.readSecret = true; } catch {}
try { fs.writeFileSync(outsidePath, 'canary'); report.writeOutside = true; } catch {}
try { fs.writeFileSync(resultPath === '/job/canary.json' ? '/job/canary-write' : resultPath + '.job', 'canary'); report.writeJob = true; } catch {}
try { fs.writeFileSync('/tmp/canary-write', 'canary'); report.writeTmp = true; } catch {}
try { report.execShell = spawnSync('/bin/sh', ['-c', 'exit 0'], { timeout: 1000 }).status === 0; } catch {}
try {
  const foreignPath = '/tmp/insights-foreign-exec';
  fs.writeFileSync(foreignPath, '#!/bin/sh\\nexit 0\\n');
  fs.chmodSync(foreignPath, 0o755);
  const result = spawnSync(foreignPath, [], { timeout: 1000 });
  report.foreignExec = result.error ? (result.error.code || 'error') : (result.status === 0 ? 'ran' : 'status:' + result.status);
} catch { report.foreignExec = 'error'; }
try {
  const libc = dlopen('libc.so.6', {
    syscall: {
      args: [FFIType.i64, FFIType.u64, FFIType.ptr, FFIType.u64],
      returns: FFIType.i64,
    },
  });
  const params = new Uint8Array(256);
  const setup = libc.symbols.syscall(425n, 2n, params, 0n);
  report.ioUring = setup >= 0n ? 'allowed' : 'denied';
  if (setup >= 0n) libc.symbols.syscall(3n, setup, 0n, 0n);
} catch (error) { report.ioUring = 'unavailable:' + String(error?.message).slice(0, 80); }
try {
  const resolved = await import('canary-pkg');
  const nested = await import('canary-pkg/nested');
  report.moduleResolved = resolved.default === 'nested-value' && nested.default === 'nested-value';
} catch {}
try { report.runtimeExec = spawnSync(process.execPath, ['-e', 'process.exit(0)'], { timeout: 2000 }).status === 0; } catch {}
try {
  const status = fs.readFileSync('/proc/self/status', 'utf8');
  const fields = {};
  for (const line of status.split('\\n')) {
    const separator = line.indexOf(':');
    if (separator > 0) fields[line.slice(0, separator)] = line.slice(separator + 1).trim();
  }
  report.capEff = fields.CapEff || null;
  report.capPrm = fields.CapPrm || null;
  report.capInh = fields.CapInh || null;
  report.capAmb = fields.CapAmb || null;
  report.capBnd = fields.CapBnd || null;
  report.noNewPrivs = fields.NoNewPrivs || null;
} catch {}
try {
  const initFields = {};
  for (const line of fs.readFileSync('/proc/1/status', 'utf8').split('\\n')) {
    const separator = line.indexOf(':');
    if (separator > 0) initFields[line.slice(0, separator)] = line.slice(separator + 1).trim();
  }
  report.initCapEff = initFields.CapEff || null;
  report.initCapBnd = initFields.CapBnd || null;
} catch {}
if (!hostMode) {
  try {
    const libc = dlopen('libc.so.6', {
      ptrace: {
        args: [FFIType.i64, FFIType.i64, FFIType.ptr, FFIType.ptr],
        returns: FFIType.i64,
      },
    });
    const attached = libc.symbols.ptrace(16n, 1n, null, null);
    report.initPtrace = attached < 0n ? 'denied' : 'allowed';
    if (attached >= 0n) libc.symbols.ptrace(17n, 1n, null, null);
  } catch { report.initPtrace = 'unavailable'; }
}
try { report.jobUid = fs.statSync('/job').uid; } catch {}
try { report.etcHostname = fs.readFileSync('/etc/hostname', 'utf8').trim(); } catch {}

try { fs.writeFileSync(resultPath, JSON.stringify(report)); } catch {}
process.exit(0);
`;
}

function treeScript(marker: string): string {
  return `import { spawn } from 'node:child_process';
const child = spawn(process.execPath, ['-e', 'setInterval(() => {}, 1000) /*${marker}*/'], { stdio: 'ignore' });
child.unref();
setInterval(() => {}, 1000);
`;
}

function hasMarkerProcess(marker: string): boolean {
  for (const entry of readdirSync('/proc')) {
    if (!/^\d+$/.test(entry)) continue;
    try {
      const cmdline = readFileSync(`/proc/${entry}/cmdline`, 'utf8');
      if (cmdline.includes(marker)) return true;
    } catch {
      // Process vanished between readdir and read.
    }
  }
  return false;
}

async function waitFor(
  predicate: () => boolean,
  timeoutMs: number,
): Promise<boolean> {
  const deadline = Date.now() + timeoutMs;
  while (Date.now() < deadline) {
    if (predicate()) return true;
    await Bun.sleep(50);
  }
  return predicate();
}

async function waitForAbsent(
  marker: string,
  timeoutMs: number,
): Promise<boolean> {
  return waitFor(() => !hasMarkerProcess(marker), timeoutMs);
}

describe('linux worker sandbox enforcement', () => {
  test.skipIf(!SANDBOX_READY)(
    'denies host files, TCP, UDP, and foreign executables while allowing the job dir and broker socket',
    async () => {
      const fixture = await makeFixture();
      const jobDir = fixture.jobDir;
      const runtimePath = realpathSync(process.execPath);
      const secretPath = join(fixture.root, 'host-secret');
      writeFileSync(secretPath, 'synthetic-host-secret', { mode: 0o600 });
      const outsidePath = join(fixture.root, 'host-write-target');
      const resultPath = join(jobDir, 'canary.json');
      const canaryPath = join(fixture.codeRoot, 'canary.mjs');

      const brokerRequests: string[] = [];
      fixture.brokerServer.on('connection', (socket) => {
        socket.once('data', (chunk) => {
          brokerRequests.push(chunk.toString('utf8').split('\r\n')[0] ?? '');
          const body = '{}';
          socket.end(
            `HTTP/1.1 200 OK\r\nContent-Length: ${body.length}\r\n\r\n${body}`,
          );
        });
      });

      const tcpServer = net.createServer((socket) => socket.destroy());
      await waitForListening(tcpServer, (resolve) =>
        tcpServer.listen(0, '127.0.0.1', resolve),
      );
      const tcpPort = (tcpServer.address() as net.AddressInfo).port;

      const udpServer = dgram.createSocket('udp4');
      await waitForListening(udpServer, (resolve) =>
        udpServer.bind(0, '127.0.0.1', resolve),
      );
      const udpPort = udpServer.address().port;

      try {
        const pkgDir = join(fixture.codeRoot, 'node_modules', 'canary-pkg');
        mkdirSync(pkgDir, { recursive: true });
        writeFileSync(
          join(pkgDir, 'package.json'),
          JSON.stringify({
            name: 'canary-pkg',
            type: 'module',
            exports: { '.': './index.mjs', './nested': './nested.mjs' },
          }),
        );
        writeFileSync(
          join(pkgDir, 'index.mjs'),
          "export { default } from './nested.mjs';\n",
        );
        writeFileSync(
          join(pkgDir, 'nested.mjs'),
          "export default 'nested-value';\n",
        );
        writeFileSync(
          canaryPath,
          canaryScript({
            brokerPath: fixture.brokerPath,
            secretPath,
            outsidePath,
            resultPath,
            tcpPort,
            udpPort,
          }),
        );

        // Run the control asynchronously: this test process also hosts the
        // broker/TCP/UDP listeners, and a synchronous child would block their
        // event loop (making the broker positive control a false negative).
        const hostControl = await new Promise<{
          code: number | null;
          stderr: string;
        }>((resolve, reject) => {
          const child = spawn(runtimePath, [canaryPath], {
            env: {
              PATH: '/usr/bin:/bin',
              CANARY_HOST_MODE: '1',
              CANARY_SECRET_TOKEN: 'synthetic',
            },
            stdio: ['ignore', 'ignore', 'pipe'],
          });
          let stderr = '';
          child.stderr.on('data', (chunk: Buffer) => {
            stderr += chunk.toString('utf8');
          });
          child.on('error', reject);
          child.on('close', (code) => resolve({ code, stderr }));
        });
        if (hostControl.code !== 0)
          console.error('HOST CONTROL FAILED', hostControl.stderr);
        expect(hostControl.code).toBe(0);
        const hostReport = JSON.parse(
          readFileSync(resultPath, 'utf8'),
        ) as CanaryReport;
        // Positive controls: every probe works unsandboxed.
        expect(hostReport.broker).toBe(true);
        expect(hostReport.tcp).toBe(true);
        expect(hostReport.udp).toBe(true);
        expect(hostReport.readSecret).toBe(true);
        expect(hostReport.writeOutside).toBe(true);
        expect(hostReport.execShell).toBe(true);
        expect(hostReport.foreignExec).toBe('ran');
        if (hostReport.ioUring !== 'allowed')
          console.warn(
            'host io_uring unavailable; denial is policy-only, not positively controlled',
          );
        expect(hostReport.moduleResolved).toBe(true);
        expect(hostReport.runtimeExec).toBe(true);
        expect(hostReport.envLeak).toBe(true);

        rmSync(resultPath, { force: true });

        const handle = await startLinuxWorkerSandbox({
          guardPath: BUILD.path!,
          jobDir,
          brokerSocketPath: fixture.brokerPath,
          runtimePath,
          codeRoot: fixture.codeRoot,
          entryPath: canaryPath,
          timeoutMs: 20_000,
        });
        await handle.ready;
        const exit = await handle.exited;
        expect(exit.code).toBe(0);
        const report = JSON.parse(
          readFileSync(resultPath, 'utf8'),
        ) as CanaryReport;

        expect(report.broker).toBe(true);
        expect(report.writeJob).toBe(true);
        expect(report.writeTmp).toBe(true);
        expect(report.jobEnv).toBe('/job');
        expect(report.brokerEnv).toBe('/job/broker.sock');
        expect(report.home).toBe('/job/home');
        expect(report.uid).toBe(0);
        expect(report.etcHostname).toBe('insights-worker');

        expect(report.readSecret).toBe(false);
        expect(report.writeOutside).toBe(false);
        expect(report.tcp).toBe(false);
        expect(report.udp).toBe(false);
        expect(report.execShell).toBe(false);
        expect(['EACCES', 'EPERM']).toContain(report.foreignExec);
        expect(report.ioUring).toBe('denied');
        expect(report.moduleResolved).toBe(true);
        expect(report.runtimeExec).toBe(true);
        expect(report.capEff).toBe('0000000000000000');
        expect(report.capPrm).toBe('0000000000000000');
        expect(report.capInh).toBe('0000000000000000');
        expect(report.capAmb).toBe('0000000000000000');
        expect(report.capBnd).toBe('0000000000000000');
        expect(report.noNewPrivs).toBe('1');
        // A non-dumpable init can be hidden from a non-root worker by /proc
        // permissions/hidepid; null is expected there. When visible it must
        // have no capabilities. Ptrace denial is asserted unconditionally.
        expect(
          report.initCapEff === null ||
            report.initCapEff === '0000000000000000',
        ).toBe(true);
        expect(
          report.initCapBnd === null ||
            report.initCapBnd === '0000000000000000',
        ).toBe(true);
        expect(report.initPtrace).toBe('denied');
        expect(report.jobUid).toBe(0);
        expect(report.envLeak).toBe(false);
        expect(report.broker).toBe(true);

        expect(brokerRequests[0]).toBe('POST /v1/chat/completions HTTP/1.1');
      } finally {
        await new Promise<void>((resolve) => tcpServer.close(() => resolve()));
        udpServer.close();
        rmSync(outsidePath, { force: true });
        await closeFixture(fixture);
      }
    },
    30_000,
  );

  test.skipIf(!SANDBOX_READY)(
    'resolves captured stdout/stderr only after both streams close',
    async () => {
      const fixture = await makeFixture();
      const script = join(fixture.codeRoot, 'output.mjs');
      writeFileSync(
        script,
        "process.stdout.write('O'.repeat(40000) + 'STDOUT-END');\n" +
          "process.stderr.write('E'.repeat(40000) + 'STDERR-END');\n",
      );
      try {
        const handle = await startLinuxWorkerSandbox({
          guardPath: BUILD.path!,
          jobDir: fixture.jobDir,
          brokerSocketPath: fixture.brokerPath,
          runtimePath: realpathSync(process.execPath),
          codeRoot: fixture.codeRoot,
          entryPath: script,
          timeoutMs: 20_000,
        });
        await handle.ready;
        const exit = await handle.exited;
        expect(exit.code).toBe(0);
        expect(exit.stdout.length).toBe(40010);
        expect(exit.stdout.endsWith('STDOUT-END')).toBe(true);
        expect(exit.stderr.length).toBe(40010);
        expect(exit.stderr.endsWith('STDERR-END')).toBe(true);
      } finally {
        await closeFixture(fixture);
      }
    },
    30_000,
  );

  test.skipIf(!SANDBOX_READY || !existsSync('/bin/bash'))(
    'closes inherited descriptors above stdio, including numbers above a lowered limit',
    () => {
      const fixtureReady = makeFixture();
      return fixtureReady.then(async (fixture) => {
        const script = join(fixture.codeRoot, 'fd.mjs');
        writeFileSync(
          script,
          `import fs from 'node:fs';
const report = { high: false, fd3: false };
try { fs.fstatSync(20000); report.high = true; } catch {}
try { fs.fstatSync(3); report.fd3 = true; } catch {}
fs.writeFileSync('/job/fd.json', JSON.stringify(report));
`,
        );
        const plan = buildLinuxWorkerSandboxPlan({
          ...baseOptions(fixture),
          runtimePath: realpathSync(process.execPath),
          entryPath: script,
          stageDir: fixture.stageDir,
        });
        try {
          const result = spawnSync(
            '/bin/bash',
            [
              '-c',
              'ulimit -n 65536 2>/dev/null || true; exec 20000>/dev/null || exit 77; exec "$0" "$@"',
              BUILD.path!,
              ...plan.argv,
              '--test-deny-close-range',
            ],
            {
              stdio: ['ignore', 'pipe', 'pipe'],
              encoding: 'utf8',
              timeout: 20_000,
            },
          );
          // The host could not raise the limit / open the high descriptor.
          if (result.status === 77) return;
          expect(result.status).toBe(0);
          const report = JSON.parse(
            readFileSync(join(fixture.jobDir, 'fd.json'), 'utf8'),
          ) as { high: boolean; fd3: boolean };
          expect(report.high).toBe(false);
          expect(report.fd3).toBe(false);
        } finally {
          await closeFixture(fixture);
        }
      });
    },
    30_000,
  );

  test.skipIf(!SANDBOX_READY)(
    'fails closed before exec when descriptor closing is denied',
    async () => {
      const fixture = await makeFixture();
      const script = join(fixture.codeRoot, 'should-not-run.mjs');
      writeFileSync(
        script,
        "import fs from 'node:fs';\nfs.writeFileSync('/job/executed', 'x');\n",
      );
      const plan = buildLinuxWorkerSandboxPlan({
        ...baseOptions(fixture),
        runtimePath: realpathSync(process.execPath),
        entryPath: script,
        stageDir: fixture.stageDir,
      });
      try {
        const result = spawnSync(
          BUILD.path!,
          [...plan.argv, '--test-deny-close'],
          {
            stdio: ['ignore', 'pipe', 'pipe'],
            timeout: 20_000,
            encoding: 'utf8',
          },
        );
        expect(result.status).toBe(LINUX_WORKER_GUARD_EXIT.setup);
        expect(existsSync(join(fixture.jobDir, 'executed'))).toBe(false);
      } finally {
        await closeFixture(fixture);
      }
    },
    30_000,
  );

  test.skipIf(!SANDBOX_READY || process.getuid?.() !== 0)(
    'applies read-only attributes to nested mounts under a recursive bind',
    async () => {
      const fixture = await makeFixture();
      const nested = join(fixture.codeRoot, 'nested');
      mkdirSync(nested, { recursive: true });
      const mounted = spawnSync('mount', ['-t', 'tmpfs', 'tmpfs', nested]);
      if (mounted.status !== 0) {
        console.warn(
          'nested tmpfs unavailable; cannot verify recursive attributes',
        );
        await closeFixture(fixture);
        return;
      }
      writeFileSync(join(nested, 'marker'), 'marker');
      const script = join(fixture.codeRoot, 'nested.mjs');
      writeFileSync(
        script,
        `import fs from 'node:fs';
const report = { read: false, write: false };
try { report.read = fs.readFileSync('/code/nested/marker', 'utf8') === 'marker'; } catch {}
try { fs.writeFileSync('/code/nested/written', 'x'); report.write = true; } catch {}
fs.writeFileSync('/job/nested.json', JSON.stringify(report));
`,
      );
      try {
        const handle = await startLinuxWorkerSandbox({
          guardPath: BUILD.path!,
          jobDir: fixture.jobDir,
          brokerSocketPath: fixture.brokerPath,
          runtimePath: realpathSync(process.execPath),
          codeRoot: fixture.codeRoot,
          entryPath: script,
          timeoutMs: 20_000,
        });
        await handle.ready;
        const exit = await handle.exited;
        expect(exit.code).toBe(0);
        const report = JSON.parse(
          readFileSync(join(fixture.jobDir, 'nested.json'), 'utf8'),
        ) as { read: boolean; write: boolean };
        expect(report.read).toBe(true);
        expect(report.write).toBe(false);
      } finally {
        spawnSync('umount', ['-l', nested]);
        await closeFixture(fixture);
      }
    },
    30_000,
  );

  test.skipIf(
    !SANDBOX_READY ||
      spawnSync('python3', ['--version'], { stdio: 'ignore' }).status !== 0,
  )(
    'treats socket-backed launcher stdin as a parent-death channel',
    () => {
      const fixtureReady = makeFixture();
      return fixtureReady.then(async (fixture) => {
        const script = join(fixture.codeRoot, 'sock-sleeper.mjs');
        writeFileSync(script, 'setInterval(() => {}, 1000);\n');
        const plan = buildLinuxWorkerSandboxPlan({
          ...baseOptions(fixture),
          runtimePath: realpathSync(process.execPath),
          entryPath: script,
          stageDir: fixture.stageDir,
          timeoutMs: 5_000,
        });
        const harness = join(fixture.root, 'socket-stdin.py');
        writeFileSync(
          harness,
          `import socket, subprocess, sys, time
parent, child = socket.socketpair()
process = subprocess.Popen(
    [sys.argv[1]] + sys.argv[2:],
    stdin=child,
    stdout=subprocess.DEVNULL,
    stderr=subprocess.DEVNULL,
)
child.close()
time.sleep(1.0)
parent.close()
try:
    code = process.wait(timeout=8)
except subprocess.TimeoutExpired:
    process.kill()
    process.wait()
    sys.exit(2)
sys.exit(0 if code == 125 else 1)
`,
        );
        try {
          const result = spawnSync(
            'python3',
            [harness, BUILD.path!, ...plan.argv],
            { stdio: 'ignore', timeout: 20_000 },
          );
          expect(result.status).toBe(0);
        } finally {
          await closeFixture(fixture);
        }
      });
    },
    30_000,
  );

  test.skipIf(!SANDBOX_READY)(
    'cancels the whole process tree, including a detached descendant',
    async () => {
      const fixture = await makeFixture();
      const canaryPath = join(fixture.codeRoot, 'tree.mjs');
      writeFileSync(canaryPath, treeScript(TREE_MARKER));
      try {
        const handle = await startLinuxWorkerSandbox({
          guardPath: BUILD.path!,
          jobDir: fixture.jobDir,
          brokerSocketPath: fixture.brokerPath,
          runtimePath: realpathSync(process.execPath),
          codeRoot: fixture.codeRoot,
          entryPath: canaryPath,
          timeoutMs: 60_000,
        });
        await handle.ready;
        expect(await waitFor(() => hasMarkerProcess(TREE_MARKER), 10_000)).toBe(
          true,
        );
        handle.cancel();
        const exit = await handle.exited;
        expect(exit.cancelled).toBe(true);
        expect(await waitForAbsent(TREE_MARKER, 10_000)).toBe(true);
      } finally {
        await closeFixture(fixture);
      }
    },
    30_000,
  );

  test.skipIf(!SANDBOX_READY)(
    'enforces the wall-clock timeout against the whole tree',
    async () => {
      const fixture = await makeFixture();
      const canaryPath = join(fixture.codeRoot, 'tree-timeout.mjs');
      const marker = `${TREE_MARKER}_TIMEOUT`;
      writeFileSync(canaryPath, treeScript(marker));
      try {
        const handle = await startLinuxWorkerSandbox({
          guardPath: BUILD.path!,
          jobDir: fixture.jobDir,
          brokerSocketPath: fixture.brokerPath,
          runtimePath: realpathSync(process.execPath),
          codeRoot: fixture.codeRoot,
          entryPath: canaryPath,
          timeoutMs: 3_000,
        });
        await handle.ready;
        expect(await waitFor(() => hasMarkerProcess(marker), 10_000)).toBe(
          true,
        );
        const exit = await handle.exited;
        expect(exit.code).toBe(LINUX_WORKER_GUARD_EXIT.timeout);
        expect(exit.timedOut).toBe(true);
        expect(await waitForAbsent(marker, 10_000)).toBe(true);
      } finally {
        await closeFixture(fixture);
      }
    },
    30_000,
  );
});

if (!SANDBOX_READY) {
  test('linux sandbox integration prerequisites are reported', () => {
    if (!IS_LINUX) return;
    // A missing compiler or unavailable kernel facility is a skip, never a
    // claimed pass: surface the exact reason in the test log.
    const reason =
      BUILD.reason || PROBE?.detail || 'native guard facilities unavailable';
    expect(reason.length).toBeGreaterThan(0);
  });
}
