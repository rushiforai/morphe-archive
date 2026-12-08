// Default-deny macOS Seatbelt profile and probes for one brokered OMP worker.
//
// The worker is the only process that touches model output and evidence. It
// must never see the operator's OMP home, auth database, or provider key, and
// it must not reach any network endpoint except the broker's private Unix
// socket. This module renders that profile and supplies the launch/probe
// primitives the attended provider applies before every real job.
//
// The profile allows exactly:
//   - process-exec of the configured Bun binary (the only executable);
//   - reads of fixed system subtrees, the (read-only) insights-review
//     workspace, the per-job directory, and the broker socket inode itself;
//   - writes below the per-job directory plus the non-persistent /dev/null;
//   - `network-outbound` for one `(remote unix-socket (path "<broker>"))`.
//
// It grants no general `(allow network-outbound)`, no TCP, no DNS, no
// `mach-lookup`, and no read below the operator's home or OMP auth tree.
//
// The probe is the only thing that turns this inert text into a claim: it
// requires an unsandboxed positive control to connect to both the broker
// socket and a probe-owned loopback TCP listener, then requires the sandboxed
// process to connect to the socket and be denied the TCP connection. A host
// that cannot demonstrate the control fails closed. The probe deliberately
// uses only loopback, synthetic bytes, and the already-started broker socket.

import { spawn, spawnSync, type ChildProcess } from 'node:child_process';
import { mkdirSync, rmSync, writeFileSync } from 'node:fs';
import { createServer, type AddressInfo, type Server } from 'node:net';
import { dirname, isAbsolute, join, relative } from 'node:path';

import { assertSafeRootPath, isPlainObject } from '../paths';

/** Absolute sandbox-exec path; Apple ships it with macOS. */
export const BROKER_SANDBOX_EXEC_PATH = '/usr/bin/sandbox-exec';

/** Fixed per-job layout the worker profile expects. */
export const BROKER_SANDBOX_HOME_DIR = 'home';
export const BROKER_SANDBOX_TMP_DIR = 'tmp';
export const BROKER_SANDBOX_AGENT_DIR = 'agent';

const SYSTEM_READ_SUBPATHS = [
  '/usr/lib',
  '/System/Library',
  '/bin',
  '/usr/bin',
  '/usr/share',
  '/private/etc',
] as const;

const SYSTEM_READ_DEVICES = [
  '/dev/null',
  '/dev/urandom',
  '/dev/random',
] as const;

const WRITE_DEVICE = '/dev/null';
const MAX_PROBE_OUTPUT_BYTES = 64 * 1024;
const DEFAULT_PROBE_TIMEOUT_MS = 10_000;
const PROBE_SCRIPT_NAME = '.broker-sandbox-probe.mjs';

const EXPECTED_OPTION_KEYS = [
  'brokerSocketPath',
  'bunPath',
  'jobDir',
  'workspaceRoot',
] as const;

/** Residuals a caller must surface; the text is not a production guarantee. */
export const BROKER_SANDBOX_LIMITATIONS: readonly string[] = [
  'sandbox-exec is deprecated by Apple; this profile text and its synthetic probe are not a verified production boundary and must be re-verified on the running macOS release.',
  'Network egress is default-deny: exactly one `network-outbound` rule names the broker Unix socket; there is no general network rule, no TCP, no UDP, and no DNS.',
  "The worker runs as the invoking user unless the deployment supplies a distinct worker identity. The broker keeps the provider key in its own memory, but same-UID process inspection is outside this profile's guarantees.",
  'Reads are granted below whole directories (workspace and job), so unrelated files an operator keeps inside those roots are readable. Pass the tightest workspace root that covers the worker entry and pinned SDK tree.',
  'Bun is an interpreter: the process-exec allowlist names one binary, but the worker executes whatever readable bytes are given to it.',
  'The broker, not this sandbox, owns the credential, endpoint, and request policy. A worker can use only the fixed broker socket contract.',
  'The profile is inert text until applied by a verified sandbox-exec invocation; the probe proves only the synthetic shape it tested on this host.',
];

/** Inputs of {@link buildBrokerSandboxProfile}. All paths absolute. */
export interface BrokerSandboxProfileOptions {
  /** Per-job directory: job.json, result.json, agent state, tmp. Writable. */
  jobDir: string;
  /** Read-only insights-review workspace and pinned SDK tree. */
  workspaceRoot: string;
  /** Exact broker Unix socket the worker may connect to. */
  brokerSocketPath: string;
  /** Absolute Bun binary to exec. */
  bunPath: string;
}

export interface BrokerSandboxProfile {
  profile: string;
  limitations: string[];
}

/**
 * Renders the default-deny SBPL profile. Throws on unknown/missing keys,
 * non-absolute or root paths, job/workspace overlap, a broker path inside the
 * job or workspace tree, or a Bun binary inside the writable job directory.
 */
export function buildBrokerSandboxProfile(
  options: BrokerSandboxProfileOptions,
): BrokerSandboxProfile {
  requireExactOptionKeys(options);

  const jobDir = requireProfilePath(options.jobDir, 'jobDir');
  const workspaceRoot = requireProfilePath(
    options.workspaceRoot,
    'workspaceRoot',
  );
  const brokerSocketPath = requireProfilePath(
    options.brokerSocketPath,
    'brokerSocketPath',
  );
  const bunPath = requireProfilePath(options.bunPath, 'bunPath');

  assertDisjoint(jobDir, workspaceRoot, 'jobDir', 'workspaceRoot');
  if (containsDirectory(jobDir, bunPath)) {
    throw new Error(
      `bunPath must not be inside the writable jobDir: ${bunPath} under ${jobDir}`,
    );
  }
  const brokerDir = dirname(brokerSocketPath);
  assertDisjoint(jobDir, brokerDir, 'jobDir', 'broker directory');
  assertDisjoint(workspaceRoot, brokerDir, 'workspaceRoot', 'broker directory');

  const readEntries = [
    ...SYSTEM_READ_SUBPATHS.map((path) => sbplSubpath(path)),
    ...SYSTEM_READ_DEVICES.map((path) => sbplLiteral(path)),
    sbplLiteral('/'),
    sbplLiteral(bunPath),
    sbplSubpath(workspaceRoot),
    sbplSubpath(jobDir),
    sbplLiteral(brokerDir),
    sbplLiteral(brokerSocketPath),
  ].join(' ');
  const writeEntries = `${sbplSubpath(jobDir)} ${sbplLiteral(WRITE_DEVICE)}`;
  // Exactly one endpoint: the broker socket. The socket's inode and its
  // directory entry are readable so path resolution can find it; nothing below
  // the broker directory is granted.
  const network = `(allow network-outbound (remote unix-socket (path ${sbplQuoted(brokerSocketPath)})))`;

  const profile = [
    '(version 1)',
    '(deny default)',
    `(allow process-exec ${sbplLiteral(bunPath)})`,
    '(allow sysctl-read)',
    '(allow system-socket)',
    `(allow file-read* ${readEntries})`,
    `(allow file-write* ${writeEntries})`,
    network,
  ].join('\n');

  return { profile, limitations: [...BROKER_SANDBOX_LIMITATIONS] };
}

/** Creates the private home/tmp/agent directories the profile and SDK expect. */
export function ensureBrokerSandboxJobLayout(jobDir: string): void {
  for (const name of [
    BROKER_SANDBOX_HOME_DIR,
    BROKER_SANDBOX_TMP_DIR,
    BROKER_SANDBOX_AGENT_DIR,
  ]) {
    mkdirSync(join(jobDir, name), { recursive: true, mode: 0o700 });
  }
}

/**
 * Minimal environment for the sandboxed worker and probe. Deliberately omits
 * HOME/XDG paths pointing at the operator's OMP state and every ambient
 * BUN_OPTIONS/NODE_OPTIONS preload hook.
 */
export function brokerSandboxEnvironment(
  jobDir: string,
): Record<string, string> {
  const tmp = join(jobDir, BROKER_SANDBOX_TMP_DIR);
  return {
    PATH: '/usr/bin:/bin',
    HOME: join(jobDir, BROKER_SANDBOX_HOME_DIR),
    TMPDIR: tmp,
    TMP: tmp,
    TEMP: tmp,
    LANG: 'C',
    LC_ALL: 'C',
  };
}

export interface BrokerSandboxProbeOptions {
  profile: string;
  jobDir: string;
  brokerSocketPath: string;
  bunPath: string;
  sandboxExecPath?: string;
  timeoutMs?: number;
}

export interface BrokerSandboxProbeCheck {
  name: string;
  passed: boolean;
  detail: string;
}

export interface BrokerSandboxProbeResult {
  status: 'restricted' | 'failed' | 'unsupported';
  checks: BrokerSandboxProbeCheck[];
  failures: string[];
  limitations: string[];
}

/**
 * Verifies that the profile permits the broker socket while denying TCP.
 *
 * Positive control first: an unsandboxed Bun process must reach both the
 * already-listening broker socket and a probe-owned loopback TCP listener.
 * Then the same script runs under `sandbox-exec -p <profile>` and must reach
 * the socket but not the TCP listener. Anything else is a failed probe.
 */
export async function probeBrokerSandbox(
  options: BrokerSandboxProbeOptions,
): Promise<BrokerSandboxProbeResult> {
  const limitations = [...BROKER_SANDBOX_LIMITATIONS];
  if (process.platform !== 'darwin') {
    return {
      status: 'unsupported',
      checks: [],
      failures: [
        `broker sandbox probe requires macOS sandbox-exec; host is ${process.platform}`,
      ],
      limitations,
    };
  }
  const sandboxExecPath = options.sandboxExecPath ?? BROKER_SANDBOX_EXEC_PATH;
  const timeoutMs = options.timeoutMs ?? DEFAULT_PROBE_TIMEOUT_MS;
  if (!Number.isSafeInteger(timeoutMs) || timeoutMs <= 0) {
    return {
      status: 'failed',
      checks: [],
      failures: ['probe timeout must be a positive integer'],
      limitations,
    };
  }

  const checks: BrokerSandboxProbeCheck[] = [];
  const failures: string[] = [];
  let scriptPath: string | undefined;
  const tcpServer = createServer();
  try {
    ensureBrokerSandboxJobLayout(options.jobDir);
    const address = await listenLoopback(tcpServer);
    if (address === null) {
      failures.push('could not start the probe loopback TCP listener');
      return { status: 'failed', checks, failures, limitations };
    }
    scriptPath = join(options.jobDir, PROBE_SCRIPT_NAME);
    writeFileSync(scriptPath, BROKER_PROBE_SCRIPT, {
      mode: 0o600,
      flag: 'wx',
    });
    const env = brokerSandboxEnvironment(options.jobDir);
    const args = [scriptPath, options.brokerSocketPath, String(address.port)];

    const control = spawnSync(options.bunPath, args, {
      cwd: options.jobDir,
      env,
      encoding: 'utf8',
      timeout: timeoutMs,
      maxBuffer: MAX_PROBE_OUTPUT_BYTES,
      stdio: ['ignore', 'pipe', 'pipe'],
    });
    const controlLine = control.error
      ? null
      : parseProbeLine(control.stdout ?? '');
    const controlOk =
      control.error === undefined &&
      control.status === 0 &&
      controlLine?.unix === 'ok' &&
      controlLine.tcp === 'ok';
    checks.push({
      name: 'unsandboxed-positive-control',
      passed: controlOk,
      detail: controlLine
        ? `unix:${controlLine.unix} tcp:${controlLine.tcp}`
        : (control.error?.message ?? 'no probe output'),
    });
    if (!controlOk) {
      failures.push(
        'positive control could not reach both the broker socket and the loopback TCP listener',
      );
      return { status: 'failed', checks, failures, limitations };
    }

    const sandboxed = spawnSync(
      sandboxExecPath,
      ['-p', options.profile, options.bunPath, ...args],
      {
        cwd: options.jobDir,
        env,
        encoding: 'utf8',
        timeout: timeoutMs,
        maxBuffer: MAX_PROBE_OUTPUT_BYTES,
        stdio: ['ignore', 'pipe', 'pipe'],
      },
    );
    const sandboxedLine = sandboxed.error
      ? null
      : parseProbeLine(sandboxed.stdout ?? '');
    const unixOk = sandboxedLine?.unix === 'ok';
    const tcpDenied =
      sandboxedLine !== null &&
      sandboxedLine.tcp !== 'ok' &&
      sandboxedLine.tcp.length > 0;
    checks.push({
      name: 'broker-unix-socket-reachable',
      passed: unixOk,
      detail: sandboxedLine
        ? `unix:${sandboxedLine.unix}`
        : (sandboxed.error?.message ?? 'no probe output'),
    });
    checks.push({
      name: 'tcp-denied',
      passed: tcpDenied,
      detail: sandboxedLine
        ? `tcp:${sandboxedLine.tcp}`
        : (sandboxed.error?.message ?? 'no probe output'),
    });
    if (!unixOk)
      failures.push('sandboxed worker could not reach the broker Unix socket');
    if (!tcpDenied)
      failures.push(
        'sandboxed worker was not denied the loopback TCP connection',
      );
    return {
      status: failures.length === 0 ? 'restricted' : 'failed',
      checks,
      failures,
      limitations,
    };
  } catch (error) {
    return {
      status: 'failed',
      checks,
      failures: [
        `broker sandbox probe failed: ${
          error instanceof Error ? error.message : String(error)
        }`,
      ],
      limitations,
    };
  } finally {
    await closeServer(tcpServer);
    if (scriptPath !== undefined) {
      try {
        rmSync(scriptPath, { force: true });
      } catch {
        // The probe has already reported its result; do not mask it.
      }
    }
  }
}

export interface BrokerSandboxWorkerPlan {
  profile: string;
  jobDir: string;
  brokerSocketPath: string;
  bunPath: string;
  entryPath: string;
  wallTimeMs: number;
  signal?: AbortSignal;
  sandboxExecPath?: string;
}

export interface BrokerSandboxWorkerResult {
  exitCode: number | null;
  signal: NodeJS.Signals | null;
  timedOut: boolean;
  cancelled: boolean;
  error: string | null;
}

/**
 * Runs one already-authored broker entry under `sandbox-exec -p <profile>`.
 * The caller owns job/result files and broker lifecycle. The wall-clock timer
 * kills the process group; there is no model or token deadline here.
 */
export function runBrokerSandboxedWorker(
  plan: BrokerSandboxWorkerPlan,
): Promise<BrokerSandboxWorkerResult> {
  if (process.platform !== 'darwin') {
    return Promise.resolve({
      exitCode: null,
      signal: null,
      timedOut: false,
      cancelled: false,
      error: `broker sandbox requires macOS sandbox-exec; host is ${process.platform}`,
    });
  }
  if (!Number.isFinite(plan.wallTimeMs) || plan.wallTimeMs <= 0) {
    return Promise.resolve({
      exitCode: null,
      signal: null,
      timedOut: false,
      cancelled: false,
      error: 'wall time must be a positive finite number',
    });
  }
  ensureBrokerSandboxJobLayout(plan.jobDir);
  const sandboxExecPath = plan.sandboxExecPath ?? BROKER_SANDBOX_EXEC_PATH;
  const { promise, resolve } =
    Promise.withResolvers<BrokerSandboxWorkerResult>();
  let settled = false;
  let timedOut = false;
  let cancelled = false;
  let child: ChildProcess | undefined;
  const finish = (result: BrokerSandboxWorkerResult): void => {
    if (settled) return;
    settled = true;
    clearTimeout(timer);
    plan.signal?.removeEventListener('abort', onAbort);
    resolve(result);
  };
  const kill = (): void => {
    if (child === undefined) return;
    try {
      if (typeof child.pid === 'number') {
        process.kill(-child.pid, 'SIGKILL');
        process.kill(child.pid, 'SIGKILL');
      }
    } catch {
      // Already exited or never started.
    }
  };
  const onAbort = (): void => {
    cancelled = true;
    kill();
  };
  const timer = setTimeout(() => {
    timedOut = true;
    kill();
  }, plan.wallTimeMs);
  if (typeof timer.unref === 'function') timer.unref();
  if (plan.signal?.aborted) {
    cancelled = true;
    finish({
      exitCode: null,
      signal: null,
      timedOut: false,
      cancelled: true,
      error: null,
    });
    return promise;
  }
  plan.signal?.addEventListener('abort', onAbort, { once: true });

  try {
    child = spawn(
      sandboxExecPath,
      ['-p', plan.profile, plan.bunPath, plan.entryPath],
      {
        cwd: plan.jobDir,
        env: brokerSandboxEnvironment(plan.jobDir),
        detached: true,
        stdio: 'ignore',
      },
    );
  } catch (error) {
    finish({
      exitCode: null,
      signal: null,
      timedOut: false,
      cancelled: false,
      error: error instanceof Error ? error.message : String(error),
    });
    return promise;
  }
  child.once('error', (error) => {
    finish({
      exitCode: null,
      signal: null,
      timedOut,
      cancelled,
      error: error.message,
    });
  });
  child.once('close', (code, signal) => {
    finish({
      exitCode: code,
      signal: signal as NodeJS.Signals | null,
      timedOut,
      cancelled: cancelled && !timedOut,
      error: null,
    });
  });
  return promise;
}

const BROKER_PROBE_SCRIPT = `import { connect } from 'node:net';
const [socketPath, portText] = process.argv.slice(2);
const port = Number(portText);
function attempt(factory) {
  return new Promise((resolve) => {
    let done = false;
    const socket = factory();
    const finish = (value) => {
      if (done) return;
      done = true;
      socket.destroy();
      resolve(value);
    };
    socket.once('connect', () => finish('ok'));
    socket.once('error', (error) => finish('fail:' + ((error && error.code) || 'error')));
    socket.setTimeout(2000, () => finish('timeout'));
  });
}
const unix = await attempt(() => connect(socketPath));
const tcp = await attempt(() => connect(port, '127.0.0.1'));
console.log('unix:' + unix + ' tcp:' + tcp);
`;

function parseProbeLine(text: string): { unix: string; tcp: string } | null {
  for (const line of text.split('\n')) {
    const match = /^unix:(\S+) tcp:(\S+)$/.exec(line.trim());
    if (match) return { unix: match[1]!, tcp: match[2]! };
  }
  return null;
}

function listenLoopback(server: Server): Promise<AddressInfo | null> {
  const { promise, resolve } = Promise.withResolvers<AddressInfo | null>();
  server.once('error', () => resolve(null));
  server.listen(0, '127.0.0.1', () => {
    const address = server.address();
    resolve(typeof address === 'object' && address !== null ? address : null);
  });
  return promise;
}

function closeServer(server: Server): Promise<void> {
  const { promise, resolve } = Promise.withResolvers<void>();
  if (!server.listening) {
    resolve();
  } else {
    server.close(() => resolve());
  }
  return promise;
}

function requireExactOptionKeys(options: unknown): void {
  if (!isPlainObject(options)) {
    throw new Error('broker sandbox profile options must be a plain object');
  }
  const present = Object.keys(options);
  const missing = EXPECTED_OPTION_KEYS.filter((key) => !(key in options));
  const unknown = present.filter(
    (key) => !EXPECTED_OPTION_KEYS.some((expected) => expected === key),
  );
  if (missing.length > 0 || unknown.length > 0) {
    throw new Error(
      'broker sandbox profile options must contain exactly ' +
        `${EXPECTED_OPTION_KEYS.join(', ')}` +
        (missing.length > 0 ? `; missing: ${missing.join(', ')}` : '') +
        (unknown.length > 0 ? `; unknown: ${unknown.join(', ')}` : ''),
    );
  }
}

function requireProfilePath(value: unknown, label: string): string {
  if (value === '/') {
    throw new Error(
      `${label} must not be the filesystem root: a (subpath "/") grant would void the read denials`,
    );
  }
  const path = assertSafeRootPath(value, label);
  if (!isAbsolute(path)) {
    throw new Error(`${label} must be an absolute path: ${String(value)}`);
  }
  return path;
}

function containsDirectory(ancestor: string, descendant: string): boolean {
  const rel = relative(ancestor.toLowerCase(), descendant.toLowerCase());
  return (
    rel === '' || (rel !== '..' && !rel.startsWith('../') && !isAbsolute(rel))
  );
}

function assertDisjoint(
  path: string,
  other: string,
  label: string,
  otherLabel: string,
): void {
  if (containsDirectory(path, other) || containsDirectory(other, path)) {
    throw new Error(
      `${label} must not overlap ${otherLabel} (one grant would sit inside the other): ` +
        `${path} vs ${other}`,
    );
  }
}

function sbplQuoted(path: string): string {
  return `"${path.replace(/\\/g, '\\\\').replace(/"/g, '\\"')}"`;
}

function sbplLiteral(path: string): string {
  return `(literal ${sbplQuoted(path)})`;
}

function sbplSubpath(path: string): string {
  return `(subpath ${sbplQuoted(path)})`;
}
