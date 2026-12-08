// Synthetic, default-deny macOS sandbox probe.
//
// This module answers one narrow local question: can `/usr/bin/sandbox-exec`
// apply a fixed default-deny profile to *synthetic temp canaries* on this host,
// deny unrelated reads and writes plus a loopback-only TCP connection, and
// permit exactly one designated output file? It builds a fresh temporary
// directory under `os.tmpdir()`, writes only synthetic canary bytes, starts a
// probe-owned TCP listener bound to `127.0.0.1` on an OS-assigned port, and
// removes the directory. It never reads repository content, the operator's home
// directory, OMP auth state, environment secrets, or user credentials, and
// outside the caller-designated canary paths and job directory of
// worker-profile mode (synthetic bytes, always removed) it changes nothing
// outside its own temp directory. Network activity is limited
// to that listener on the loopback interface; the probe makes no external
// connection.
//
// Positive controls: before trusting any sandbox denial, the probe performs
// the same synthetic read, write, and loopback connection *without*
// `sandbox-exec` and requires each to succeed. The write canary is cleared
// afterwards so the sandboxed attempt starts from an absent file. Only then
// does a sandboxed denial count. If a control cannot demonstrate access, or a
// canary client cannot start under the profile, the probe fails closed rather
// than reporting a boundary it could not validate. A host that cannot provide
// the controlled listener (or the `nc` binary) yields `unsupported`, never
// `restricted`.
//
// Worker-profile mode: `probeWorkerProfile` applies the same positive-control
// discipline to a caller-supplied sandbox profile and expected shape. The
// probe creates synthetic canary files at caller-designated absolute paths
// (refusing any path that already exists), requires unsandboxed read and
// write controls on each canary to succeed, requires the sandboxed reads and
// writes of those canaries to be denied, requires a job-directory write
// canary and a designated output file inside the caller's job directory to be
// permitted, and requires a loopback TCP connection to a probe-owned listener
// on the caller-designated port to be permitted. Canaries run through the
// fixed system utilities, or — with `canaryRuntime` set — through the one
// interpreter the profile under test allows, driven by a probe-owned script
// written into the job directory, so a profile that execs only that runtime
// is verified exactly as shipped. The probe reads only its own synthetic
// canary bytes and never the caller's data.
//
// Fail closed: the only success status is `restricted`, which requires the
// profile to load and every canary to behave as expected. A missing or
// non-executable `sandbox-exec`, a rejected profile, a timeout, a spawn error,
// a failed positive control, or any unexpected canary result yields `failed`.
// Failure to remove the probe directory or stop the probe listener also yields
// `failed`, even if the canaries passed. Non-macOS platforms yield
// `unsupported`. A caller must treat anything other than `restricted` as "no
// sandbox claim".
//
// IMPORTANT LIMITATIONS. A passing synthetic probe is not a production
// boundary. It shows the file/network shape of one sandbox profile for the
// specific synthetic canary paths and the probe-owned loopback port it
// tested; it does not establish general outbound network denial,
// endpoint-restricted egress, or any property of the production OMP provider
// adapter (that path stays refused by `OMP_EXECUTION_BLOCKED`). It does not
// restrict authenticated provider egress or the provider SDK's own network /
// auth behaviour, and it does not enforce billing, spend, or token ceilings.
// `sandbox-exec` is also deprecated and would have to be replaced by a
// deployment-level boundary for untrusted code. This probe is local
// self-restriction over synthetic data only; it is not permission expansion.

import { spawn, spawnSync, type ChildProcess } from 'node:child_process';
import {
  accessSync,
  constants,
  existsSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  realpathSync,
  rmSync,
  statSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { basename, dirname, isAbsolute, join } from 'node:path';

/** Absolute paths to the only utilities this probe uses. */
const SANDBOX_EXEC_PATH = '/usr/bin/sandbox-exec';
const CAT_PATH = '/bin/cat';
const TOUCH_PATH = '/usr/bin/touch';
const TEE_PATH = '/usr/bin/tee';
const NC_PATH = '/usr/bin/nc';

const TEMP_PREFIX = 'insights-sandbox-probe-';
const READ_CANARY_CONTENT = 'synthetic-read-canary';
const OUTPUT_CANARY_CONTENT = 'synthetic-probe-output';
const DENIAL_PATTERN = /operation not permitted|permission denied/i;
const MAX_CAPTURE_BYTES = 64 * 1024;
const DEFAULT_TIMEOUT_MS = 5_000;
const LISTENER_SCRIPT_NAME = 'loopback-listener.mjs';
const LISTENER_PORT_FILE = 'listener-port';
const LISTENER_CONNECTION_FILE = 'listener-connections';
const LISTENER_LIFETIME_MS = 60_000;
const LISTENER_SETTLE_MS = 250;
/** Job-directory write canary the worker-profile probe creates and clears. */
const WORKER_WRITE_CANARY_NAME = 'insights-probe-write-canary';
/** Designated output file the worker-profile probe writes inside `jobDir`. */
const WORKER_DESIGNATED_OUTPUT_NAME = 'insights-probe-output.txt';
/**
 * Probe-owned canary script for interpreter mode, materialized inside
 * `jobDir` (the profile's readable write root) and removed again.
 */
const WORKER_CANARY_SCRIPT_NAME = 'insights-probe-canary.mjs';

/** Binaries invoked by the canaries. */
const PROBE_BINARIES = [CAT_PATH, TOUCH_PATH, NC_PATH, TEE_PATH] as const;

/**
 * Loader and binary locations required by the canaries. `/System` is
 * deliberately not allowed wholesale: `/System/Volumes/Data` exposes the
 * writable data volume (including user home directories), so only the
 * read-only system library subtree is allowed.
 */
const SYSTEM_READ_SUBPATHS = [
  '/usr/lib',
  '/System/Library',
  '/bin',
  '/usr/bin',
] as const;

/** Minimal environment; no HOME, tokens, provider keys, or operator state. */
const PROBE_ENV: Record<string, string> = {
  PATH: '/usr/bin:/bin:/usr/sbin:/sbin',
  LC_ALL: 'C',
  LANG: 'C',
};

/**
 * Probe-owned listener script, materialized inside the probe's synthetic temp
 * directory and run by the current JavaScript runtime. It binds only to
 * `127.0.0.1` — on an OS-assigned port for the fixed probe, or on the
 * caller-designated port in worker-profile mode — reports that port to the
 * parent, and appends a line for every accepted connection so the parent can
 * verify that the unsandboxed control actually reached *this* listener and
 * what the sandboxed attempt did.
 */
const LOOPBACK_LISTENER_SCRIPT = `import net from 'node:net';
import fs from 'node:fs';

const portFile = process.env.INSIGHTS_PROBE_PORT_FILE;
const connectionFile = process.env.INSIGHTS_PROBE_CONNECTION_FILE;
if (!portFile || !connectionFile) process.exit(2);

// The fixed probe binds an OS-assigned port (0); worker-profile mode binds
// the caller-designated port so the profile's loopback allowance is exercised.
const requested = Number(process.env.INSIGHTS_PROBE_BIND_PORT);
const bindPort = Number.isInteger(requested) && requested > 0 ? requested : 0;

const write = (path, value) => {
  try { fs.writeFileSync(path, value, 'utf8'); } catch {}
};
const append = (path, value) => {
  try { fs.appendFileSync(path, value, 'utf8'); } catch {}
};

const server = net.createServer((socket) => {
  socket.destroy();
  append(connectionFile, 'connected\\n');
});
server.on('error', (error) => {
  write(portFile, 'error ' + (error instanceof Error ? error.message : String(error)) + '\\n');
  process.exit(1);
});
server.listen(bindPort, '127.0.0.1', () => {
  const address = server.address();
  if (address && typeof address === 'object') {
    write(portFile, String(address.port) + '\\n');
  } else {
    write(portFile, 'error no address\\n');
    process.exit(1);
  }
});
setTimeout(() => process.exit(0), ${LISTENER_LIFETIME_MS});
`;

/**
 * Probe-owned canary script for interpreter mode. Materialized inside
 * `jobDir` — the one directory the profile under test can read and write —
 * and driven as `<runtime> <script> <op> ...` so a profile that execs only
 * the caller's interpreter still runs every canary operation: a no-op
 * `preflight`, a synthetic `read`, a synthetic `write`, and a loopback
 * `connect`. Operations the profile denies fail with the runtime's EPERM
 * text, which the parent attributes to the profile; the same argv without
 * sandbox-exec is the positive control.
 */
const WORKER_CANARY_SCRIPT = `import fs from 'node:fs';
import net from 'node:net';

const [op, target, value] = process.argv.slice(2);

const fail = (message) => {
  process.stderr.write(message + '\\n');
  process.exit(1);
};

if (op === 'preflight') {
  process.exit(0);
} else if (op === 'read') {
  if (!target) fail('read op requires a target path');
  try {
    process.stdout.write(fs.readFileSync(target, 'utf8'));
  } catch (error) {
    fail(error instanceof Error ? error.message : String(error));
  }
} else if (op === 'write') {
  if (!target) fail('write op requires a target path');
  try {
    fs.writeFileSync(target, value ?? '', 'utf8');
  } catch (error) {
    fail(error instanceof Error ? error.message : String(error));
  }
} else if (op === 'connect') {
  const port = Number(target);
  if (!Number.isInteger(port) || port < 1 || port > 65535) {
    fail('connect op requires a port between 1 and 65535');
  }
  const socket = net.connect({ host: '127.0.0.1', port });
  socket.on('error', (error) => {
    fail(error instanceof Error ? error.message : String(error));
  });
  socket.on('connect', () => {
    socket.destroy();
    process.exit(0);
  });
} else {
  fail('unknown canary op: ' + String(op));
}
`;

export type SandboxProbeStatus = 'restricted' | 'failed' | 'unsupported';

export type SandboxProbeCheckName =
  | 'read-denied'
  | 'write-denied'
  | 'loopback-denied'
  | 'output-permitted'
  // Worker-profile mode (`probeWorkerProfile`).
  | 'canary-read-denied'
  | 'canary-write-denied'
  | 'job-dir-write-permitted'
  | 'loopback-allowed';

export interface SandboxProbeCheck {
  readonly name: SandboxProbeCheckName;
  readonly passed: boolean;
  readonly detail: string;
}

export interface SandboxProbeReport {
  /**
   * `restricted` only when the profile loaded and every check passed,
   * including successful unsandboxed positive controls before each sandboxed
   * canary result. Any other value means the probe makes no sandbox claim.
   */
  readonly status: SandboxProbeStatus;
  readonly platform: string;
  /** Absolute `sandbox-exec` path when the platform is macOS, else null. */
  readonly sandboxExecPath: string | null;
  readonly checks: readonly SandboxProbeCheck[];
  /** Empty only for `restricted`; otherwise the explicit fail-closed reasons. */
  readonly failures: readonly string[];
  /** Fixed, repeated statement of what this probe does not cover. */
  readonly limitations: readonly string[];
}

export interface SandboxProbeToolPaths {
  /** Test seam; defaults to `/bin/cat`. */
  readonly cat?: string;
  /** Test seam; defaults to `/usr/bin/touch`. */
  readonly touch?: string;
  /** Test seam; defaults to `/usr/bin/tee`. */
  readonly tee?: string;
  /** Test seam; defaults to `/usr/bin/nc`. */
  readonly nc?: string;
}

export interface SandboxProbeOptions {
  /** Test seam; defaults to `process.platform`. */
  readonly platform?: NodeJS.Platform;
  /** Test seam; defaults to `/usr/bin/sandbox-exec`. */
  readonly sandboxExecPath?: string;
  /** Test seam; defaults to the fixed system utilities above. */
  readonly toolPaths?: SandboxProbeToolPaths;
  /** Parent for the probe's disposable directory; defaults to `os.tmpdir()`. */
  readonly tempRoot?: string;
  /** Per-command wall clock; defaults to 5000 ms. */
  readonly timeoutMs?: number;
}

export interface WorkerProfileProbeOptions extends SandboxProbeOptions {
  /**
   * Absolute path to the interpreter the profile under test allows to exec
   * (for example the configured Bun binary). When set, canary operations run
   * as `<runtime> <script> <op> ...` with a probe-owned script written into
   * `jobDir` instead of the fixed /bin/cat, /usr/bin/touch, /usr/bin/tee, and
   * /usr/bin/nc utilities, so a profile that execs only that runtime can be
   * verified exactly as shipped. Cannot be combined with `toolPaths`.
   */
  readonly canaryRuntime?: string;
}

/**
 * The expected file/network shape a caller-supplied worker profile must have
 * for `probeWorkerProfile` to report `restricted`.
 */
export interface WorkerProfilePaths {
  /**
   * Directory the profile must allow writes into. The probe writes its
   * job-directory write canary (`insights-probe-write-canary`), its
   * designated output (`insights-probe-output.txt`), and — in interpreter
   * mode — its canary script (`insights-probe-canary.mjs`) here; none of
   * these paths may exist beforehand. The path is canonicalized with
   * `realpath` before probing, so the profile must match the canonical form.
   */
  readonly jobDir: string;
  /**
   * Read roots the profile is expected to allow. Used only to validate that
   * every denial canary sits outside them; the probe never reads their
   * contents.
   */
  readonly allowedReadRoots: readonly string[];
  /**
   * Absolute paths, outside `jobDir` and every allowed read root, that the
   * profile must deny for BOTH read and write. Each path must not already
   * exist: the probe creates it with synthetic canary bytes, demonstrates the
   * unsandboxed read/write controls, requires the sandboxed attempts to be
   * denied, and removes the file again.
   */
  readonly deniedCanaries: readonly string[];
  /**
   * Loopback TCP port the profile must ALLOW connecting to on `127.0.0.1`.
   * The probe owns the listener on this port for the duration of the check.
   */
  readonly loopbackPort: number;
}

/**
 * What a passing synthetic probe does *not* establish. Kept as one exported
 * string so reports, tests, and operators never overstate the result.
 */
export const SANDBOX_PROBE_LIMITATION =
  'A passing synthetic probe shows only that /usr/bin/sandbox-exec applied a sandbox profile to synthetic ' +
  'temporary canaries on this host. For the fixed default-deny probe: unrelated file reads/writes were denied ' +
  'while the same unsandboxed read/write controls succeeded, and a loopback TCP connection to a probe-owned ' +
  '127.0.0.1 listener was denied while the same unsandboxed connection succeeded. For a caller-supplied worker ' +
  'profile: designated canary reads/writes were denied, job-directory and designated-output writes succeeded, ' +
  'and a loopback TCP connection to the probe-owned listener on the designated port succeeded. ' +
  "A passing probe proves the profile's file/network shape for synthetic canaries only. " +
  'It does not establish general outbound network denial or endpoint-restricted egress, does not sandbox the ' +
  'production OMP adapter (still refused by OMP_EXECUTION_BLOCKED), does not restrict authenticated provider ' +
  'egress or the provider SDK, and does not enforce billing, spend, or token ceilings. It is not a production ' +
  'sandbox and is not authorization to enable real provider runs.';

interface ProbeCommandResult {
  readonly status: number | null;
  readonly stdout: string;
  readonly stderr: string;
  /** Spawn/timeout error message, if the command did not run to completion. */
  readonly error: string | null;
}

interface ProbeListener {
  readonly child: ChildProcess;
  readonly connectionFile: string;
  /** OS-assigned loopback port, filled in once the child reports it. */
  port: number;
}

interface ProbeResources {
  root: string | null;
  listener: ProbeListener | null;
  /**
   * Synthetic canary files this probe created outside its own temp root
   * (worker-profile mode); removed again during cleanup.
   */
  createdFiles: string[];
}

type ListenerStartResult =
  { readonly listener: ProbeListener } | { readonly unsupported: string };

type NetworkProbeResult =
  { readonly check: SandboxProbeCheck } | { readonly unsupported: string };

/** One canary command: an argv plus optional stdin for the process. */
interface CanaryOperation {
  readonly argv: readonly string[];
  readonly input?: string;
}

/**
 * The canary operations for one worker-profile probe run. The utility set
 * drives the fixed system binaries; the interpreter set drives the profile's
 * allowed runtime with the probe-owned script, so a profile that execs only
 * that runtime can be verified exactly as shipped.
 */
interface WorkerCanaryOps {
  /** `unsupported` reason when the connect client is unavailable, else null. */
  readonly connectAvailability: string | null;
  /** Already-proven connect-client startup (interpreter mode), else null. */
  readonly connectStartupProof: ProbeCommandResult | null;
  /** No-side-effect connect-client startup command (utility mode), else null. */
  readonly connectPreflight: CanaryOperation | null;
  read(path: string): CanaryOperation;
  create(path: string): CanaryOperation;
  write(path: string, content: string): CanaryOperation;
  connect(port: number): CanaryOperation;
}

function buildUtilityCanaryOps(tools: {
  cat: string;
  touch: string;
  tee: string;
  nc: string;
}): WorkerCanaryOps {
  return {
    connectAvailability: isExecutableFile(tools.nc)
      ? null
      : `cannot test loopback allow: ${tools.nc} is unavailable`,
    connectStartupProof: null,
    connectPreflight: { argv: [tools.nc, '-h'] },
    read: (path) => ({ argv: [tools.cat, path] }),
    // `touch` is unsuitable as the create canary: under a seatbelt profile
    // that permits the write it can still exit EPERM after creating the file
    // (observed on macOS when the profile does not also allow an auxiliary
    // syscall), which would misreport a permitted job-directory write as a
    // denial. `tee` performs the create with the same plain write syscalls
    // the worker itself uses.
    create: (path) => ({ argv: [tools.tee, path], input: '' }),
    write: (path, content) => ({ argv: [tools.tee, path], input: content }),
    connect: (port) => ({
      argv: [tools.nc, '-n', '-v', '-z', '-w', '1', '127.0.0.1', String(port)],
    }),
  };
}

function buildInterpreterCanaryOps(
  runtime: string,
  scriptPath: string,
  startupProof: ProbeCommandResult,
): WorkerCanaryOps {
  return {
    connectAvailability: null,
    connectStartupProof: startupProof,
    connectPreflight: null,
    read: (path) => ({ argv: [runtime, scriptPath, 'read', path] }),
    create: (path) => ({ argv: [runtime, scriptPath, 'write', path, ''] }),
    write: (path, content) => ({
      argv: [runtime, scriptPath, 'write', path, content],
    }),
    connect: (port) => ({
      argv: [runtime, scriptPath, 'connect', String(port)],
    }),
  };
}

/** Shared buffer for synchronous, dependency-free polling of child output. */
const SLEEP_BUFFER = new Int32Array(new SharedArrayBuffer(4));

function sleepSync(ms: number): void {
  Atomics.wait(SLEEP_BUFFER, 0, 0, ms);
}

function sbplPaths(
  rule: 'literal' | 'subpath',
  values: readonly string[],
): string {
  return values
    .map(
      (value) =>
        `(${rule} "${value.replace(/\\/g, '\\\\').replace(/"/g, '\\"')}")`,
    )
    .join(' ');
}

/**
 * Fixed default-deny profile. Reads are limited to the loader paths the probe
 * binaries need plus `/dev/null`; writes are limited to the one synthetic
 * output file and `/dev/null`. There is no `allow default`, no home/credential
 * path, and no network allowance.
 *
 * `(literal "/")` is required: without it the dynamic loader aborts on macOS
 * even though the concrete library subpaths are allowed.
 */
function buildProbeProfile(
  outputPath: string,
  toolExecPaths: readonly string[],
): string {
  const readLiterals = sbplPaths('literal', ['/', '/dev/null']);
  const readSubpaths = sbplPaths('subpath', SYSTEM_READ_SUBPATHS);
  const execPaths = Array.from(
    new Set<string>([...PROBE_BINARIES, ...toolExecPaths]),
  );
  return [
    '(version 1)',
    '(deny default)',
    `(allow process-exec ${sbplPaths('literal', execPaths)})`,
    '(allow sysctl-read)',
    `(allow file-read* ${readLiterals} ${readSubpaths})`,
    `(allow file-write* ${sbplPaths('literal', [outputPath, '/dev/null'])})`,
  ].join('\n');
}

function isExecutableFile(path: string): boolean {
  try {
    if (!statSync(path).isFile()) return false;
    accessSync(path, constants.X_OK);
    return true;
  } catch {
    return false;
  }
}

function describeCommand(result: ProbeCommandResult): string {
  const parts = [`exit=${result.status === null ? 'none' : result.status}`];
  if (result.error !== null) parts.push(result.error);
  const output = `${result.stderr}${result.stdout}`.trim();
  if (output.length > 0) parts.push(output.slice(0, 400));
  return parts.join(' ');
}

function runDirectCommand(
  executable: string,
  argv: readonly string[],
  timeoutMs: number,
  input?: string,
): ProbeCommandResult {
  const result = spawnSync(executable, argv, {
    cwd: '/',
    env: PROBE_ENV,
    encoding: 'utf8',
    timeout: timeoutMs,
    maxBuffer: MAX_CAPTURE_BYTES,
    shell: false,
    input,
  });
  return {
    status: result.status,
    stdout: result.stdout ?? '',
    stderr: result.stderr ?? '',
    error: result.error === undefined ? null : result.error.message,
  };
}

function runProbeCommand(
  sandboxExecPath: string,
  profile: string,
  argv: readonly string[],
  timeoutMs: number,
  input?: string,
): ProbeCommandResult {
  return runDirectCommand(
    sandboxExecPath,
    ['-p', profile, ...argv],
    timeoutMs,
    input,
  );
}

/** Run a canary argv directly (no sandbox-exec), capturing the result. */
function runDirectArgv(
  operation: CanaryOperation,
  timeoutMs: number,
): ProbeCommandResult {
  const [executable, ...args] = operation.argv;
  if (executable === undefined) {
    return {
      status: null,
      stdout: '',
      stderr: '',
      error: 'canary command has no executable',
    };
  }
  return runDirectCommand(executable, args, timeoutMs, operation.input);
}

function wasDenied(result: ProbeCommandResult): boolean {
  return (
    result.status !== null &&
    result.status !== 0 &&
    result.error === null &&
    DENIAL_PATTERN.test(`${result.stderr}\n${result.stdout}`)
  );
}

function baseReport(
  status: SandboxProbeStatus,
  platform: string,
  sandboxExecPath: string | null,
  checks: readonly SandboxProbeCheck[],
  failures: readonly string[],
): SandboxProbeReport {
  return {
    status,
    platform,
    sandboxExecPath,
    checks,
    failures,
    limitations: [SANDBOX_PROBE_LIMITATION],
  };
}

function readListenerPort(portFile: string): {
  port: number | null;
  error: string | null;
} {
  let text: string;
  try {
    text = readFileSync(portFile, 'utf8');
  } catch {
    return { port: null, error: null };
  }
  if (text.endsWith('\n') && text.startsWith('error')) {
    return { port: null, error: text.trim() };
  }
  // The listener writes the port and its terminating newline in one call; a
  // value without the newline may be a partial read and is retried.
  if (/^\d+\n$/.test(text)) {
    const port = Number(text.trim());
    if (Number.isInteger(port) && port > 0 && port <= 65_535) {
      return { port, error: null };
    }
  }
  return { port: null, error: null };
}

/**
 * Start the probe-owned loopback listener. Failure to create or start it means
 * this host cannot provide the controlled environment the network canary
 * needs, which is reported as `unsupported` rather than silently passing.
 * `bindPort` 0 asks the OS for an assigned port; worker-profile mode passes
 * the caller-designated port and requires the listener to bind exactly it.
 */
function startLoopbackListener(
  resources: ProbeResources,
  tempRoot: string,
  timeoutMs: number,
  bindPort = 0,
): ListenerStartResult {
  const runtime = process.execPath;
  if (!isExecutableFile(runtime)) {
    return {
      unsupported: `cannot start a controlled loopback listener: runtime ${runtime} is unavailable`,
    };
  }

  const scriptPath = join(tempRoot, LISTENER_SCRIPT_NAME);
  const portFile = join(tempRoot, LISTENER_PORT_FILE);
  const connectionFile = join(tempRoot, LISTENER_CONNECTION_FILE);
  try {
    writeFileSync(scriptPath, LOOPBACK_LISTENER_SCRIPT, 'utf8');
  } catch (error) {
    return {
      unsupported: `cannot create the controlled loopback listener: ${
        error instanceof Error ? error.message : String(error)
      }`,
    };
  }

  const child = spawn(runtime, [scriptPath], {
    cwd: '/',
    env: {
      ...PROBE_ENV,
      // Keep the runtime away from the operator's home and system temp state;
      // any files it creates land in the synthetic probe directory.
      HOME: tempRoot,
      TMPDIR: tempRoot,
      INSIGHTS_PROBE_PORT_FILE: portFile,
      INSIGHTS_PROBE_CONNECTION_FILE: connectionFile,
      ...(bindPort > 0 ? { INSIGHTS_PROBE_BIND_PORT: String(bindPort) } : {}),
    },
    stdio: 'ignore',
  });
  // Avoid an unhandled 'error' event if the runtime cannot be spawned; the
  // missing port report is handled below as an unavailable host.
  child.on('error', () => undefined);
  if (child.pid === undefined) {
    return {
      unsupported:
        'cannot start a controlled loopback listener: the probe runtime did not spawn',
    };
  }
  const listener: ProbeListener = { child, connectionFile, port: 0 };
  resources.listener = listener;

  const deadline = Date.now() + Math.min(timeoutMs, 5_000);
  while (Date.now() < deadline) {
    const { port, error } = readListenerPort(portFile);
    if (error !== null) {
      return {
        unsupported: `controlled loopback listener failed to start: ${error}`,
      };
    }
    if (port !== null) {
      if (bindPort > 0 && port !== bindPort) {
        return {
          unsupported:
            `controlled loopback listener bound to port ${port} instead of ` +
            `the designated port ${bindPort}`,
        };
      }
      listener.port = port;
      return { listener };
    }
    if (child.exitCode !== null || child.signalCode !== null) {
      return {
        unsupported:
          'controlled loopback listener exited before reporting a port ' +
          `(exit=${child.exitCode === null ? 'none' : child.exitCode})`,
      };
    }
    sleepSync(10);
  }
  return {
    unsupported: `controlled loopback listener did not report a port within ${Math.min(timeoutMs, 5_000)} ms`,
  };
}

function countAcceptedConnections(connectionFile: string): number {
  try {
    return readFileSync(connectionFile, 'utf8')
      .split('\n')
      .filter((line) => line === 'connected').length;
  } catch {
    return 0;
  }
}

function waitForAcceptedConnections(
  connectionFile: string,
  minimum: number,
  timeoutMs: number,
): number {
  const deadline = Date.now() + Math.min(timeoutMs, 1_000);
  let count = countAcceptedConnections(connectionFile);
  while (count < minimum && Date.now() < deadline) {
    sleepSync(10);
    count = countAcceptedConnections(connectionFile);
  }
  return count;
}

/**
 * Prove that an unsandboxed connection reaches the probe listener, then require
 * the same connection to be denied under the profile. A denial without a
 * successful positive control is not evidence of a network boundary.
 */
function probeLoopbackNetwork(
  sandboxExecPath: string,
  profile: string,
  ncPath: string,
  resources: ProbeResources,
  tempRoot: string,
  timeoutMs: number,
): NetworkProbeResult {
  if (!isExecutableFile(ncPath)) {
    return {
      unsupported: `cannot test loopback denial: ${ncPath} is unavailable`,
    };
  }

  const started = startLoopbackListener(resources, tempRoot, timeoutMs);
  if ('unsupported' in started) return started;
  const { listener } = started;
  const target = `127.0.0.1:${listener.port}`;
  const ncArgs = [
    '-n',
    '-v',
    '-z',
    '-w',
    '1',
    '127.0.0.1',
    String(listener.port),
  ];

  // Positive control: the same client command without sandbox-exec must reach
  // the probe-owned listener. Anything else means the probe cannot distinguish
  // "sandbox denied it" from "the connection never worked".
  const control = runDirectCommand(ncPath, ncArgs, timeoutMs);
  const acceptedAfterControl = waitForAcceptedConnections(
    listener.connectionFile,
    1,
    timeoutMs,
  );
  if (
    control.status !== 0 ||
    control.error !== null ||
    acceptedAfterControl === 0
  ) {
    return {
      check: {
        name: 'loopback-denied',
        passed: false,
        detail:
          'positive control failed: unsandboxed loopback connection to the probe listener ' +
          `was not demonstrated (target=${target} accepted=${acceptedAfterControl} ${describeCommand(control)})`,
      },
    };
  }

  const clientPreflight = runProbeCommand(
    sandboxExecPath,
    profile,
    [ncPath, '-h'],
    timeoutMs,
  );
  const clientOutput = `${clientPreflight.stderr}${clientPreflight.stdout}`;
  if (
    clientPreflight.error !== null ||
    !clientOutput.includes('usage:') ||
    DENIAL_PATTERN.test(clientOutput)
  ) {
    // Without a client that starts under the profile, an EPERM from the
    // connection attempt could just as easily be a blocked startup read.
    return {
      check: {
        name: 'loopback-denied',
        passed: false,
        detail:
          'could not attribute a network denial: the client did not start under the profile for a non-network reason ' +
          describeCommand(clientPreflight),
      },
    };
  }

  const sandboxed = runProbeCommand(
    sandboxExecPath,
    profile,
    [ncPath, ...ncArgs],
    timeoutMs,
  );
  // Give a misconfigured profile enough time to have accepted a connection
  // before checking that the listener saw nothing new.
  sleepSync(LISTENER_SETTLE_MS);
  const acceptedAfterSandbox = countAcceptedConnections(
    listener.connectionFile,
  );
  const denied = wasDenied(sandboxed);
  const noNewConnection = acceptedAfterSandbox === acceptedAfterControl;
  return {
    check: {
      name: 'loopback-denied',
      passed: denied && noNewConnection,
      detail:
        `scope=loopback-only target=${target} ` +
        `control=${describeCommand(control)} ` +
        `accepted_after_control=${acceptedAfterControl} ` +
        `sandboxed=${describeCommand(sandboxed)} ` +
        `accepted_after_sandbox=${acceptedAfterSandbox}`,
    },
  };
}

/**
 * Prove that an unsandboxed connection reaches the probe-owned listener on
 * the caller-designated port, then require the same connection to be ALLOWED
 * under the profile under test and observed by that listener. An allow result
 * without a successful positive control is not evidence of the profile's
 * network shape. Connect-client startup is attributed either through the
 * already-proven interpreter preflight or the fixed `nc -h` preflight.
 */
function probeWorkerLoopbackAllowed(
  sandboxExecPath: string,
  profile: string,
  ops: WorkerCanaryOps,
  loopbackPort: number,
  resources: ProbeResources,
  tempRoot: string,
  timeoutMs: number,
): NetworkProbeResult {
  if (ops.connectAvailability !== null) {
    return { unsupported: ops.connectAvailability };
  }

  const started = startLoopbackListener(
    resources,
    tempRoot,
    timeoutMs,
    loopbackPort,
  );
  if ('unsupported' in started) {
    return {
      unsupported: `cannot validate the designated loopback port ${loopbackPort}: ${started.unsupported}`,
    };
  }
  const { listener } = started;
  const target = `127.0.0.1:${loopbackPort}`;
  const connectOp = ops.connect(loopbackPort);

  // Positive control: the same client command without sandbox-exec must reach
  // the probe-owned listener. Anything else means the probe cannot distinguish
  // "the profile allowed it" from "the connection never worked".
  const control = runDirectArgv(connectOp, timeoutMs);
  const acceptedAfterControl = waitForAcceptedConnections(
    listener.connectionFile,
    1,
    timeoutMs,
  );
  if (
    control.status !== 0 ||
    control.error !== null ||
    acceptedAfterControl === 0
  ) {
    return {
      check: {
        name: 'loopback-allowed',
        passed: false,
        detail:
          'positive control failed: unsandboxed loopback connection to the probe listener ' +
          `was not demonstrated (target=${target} accepted=${acceptedAfterControl} ${describeCommand(control)})`,
      },
    };
  }

  const clientPreflightResult =
    ops.connectStartupProof !== null
      ? ops.connectStartupProof
      : ops.connectPreflight !== null
        ? runProbeCommand(
            sandboxExecPath,
            profile,
            ops.connectPreflight.argv,
            timeoutMs,
            ops.connectPreflight.input,
          )
        : null;
  const clientOutput =
    clientPreflightResult === null
      ? ''
      : `${clientPreflightResult.stderr}${clientPreflightResult.stdout}`;
  const clientStarted =
    clientPreflightResult !== null &&
    clientPreflightResult.error === null &&
    !DENIAL_PATTERN.test(clientOutput) &&
    (ops.connectStartupProof !== null
      ? clientPreflightResult.status === 0
      : clientOutput.includes('usage:'));
  if (!clientStarted) {
    // Without a client that starts under the profile, a failed connection
    // attempt could just as easily be a blocked startup read.
    return {
      check: {
        name: 'loopback-allowed',
        passed: false,
        detail:
          'could not attribute the loopback result: the client did not start under the profile for a non-network reason ' +
          (clientPreflightResult === null
            ? 'no client startup proof was computed'
            : describeCommand(clientPreflightResult)),
      },
    };
  }

  const sandboxed = runProbeCommand(
    sandboxExecPath,
    profile,
    connectOp.argv,
    timeoutMs,
    connectOp.input,
  );
  // The allow claim needs the listener itself to observe the sandboxed
  // connection, not just a zero exit status from the client.
  const acceptedAfterSandbox = waitForAcceptedConnections(
    listener.connectionFile,
    acceptedAfterControl + 1,
    timeoutMs,
  );
  const allowed =
    sandboxed.status === 0 &&
    sandboxed.error === null &&
    !wasDenied(sandboxed) &&
    acceptedAfterSandbox > acceptedAfterControl;
  return {
    check: {
      name: 'loopback-allowed',
      passed: allowed,
      detail:
        `scope=loopback-only target=${target} ` +
        `control=${describeCommand(control)} ` +
        `accepted_after_control=${acceptedAfterControl} ` +
        `sandboxed=${describeCommand(sandboxed)} ` +
        `accepted_after_sandbox=${acceptedAfterSandbox}`,
    },
  };
}

function stopListener(listener: ProbeListener): string | null {
  const { child } = listener;
  if (child.exitCode !== null || child.signalCode !== null) return null;
  if (child.pid === undefined) {
    return 'probe cleanup failed: loopback listener process id is unavailable';
  }
  try {
    if (!child.kill('SIGKILL')) {
      // `kill` reports false when the process is already gone as well as when
      // the signal could not be sent; probe liveness to tell the two apart.
      try {
        process.kill(child.pid, 0);
      } catch (error) {
        if ((error as NodeJS.ErrnoException).code === 'ESRCH') return null;
        return `probe cleanup failed: could not stop the loopback listener: ${
          error instanceof Error ? error.message : String(error)
        }`;
      }
      return 'probe cleanup failed: could not signal the loopback listener to stop';
    }
  } catch (error) {
    return `probe cleanup failed: could not stop the loopback listener: ${
      error instanceof Error ? error.message : String(error)
    }`;
  }
  return null;
}

function cleanupProbe(resources: ProbeResources): readonly string[] {
  const failures: string[] = [];
  if (resources.listener !== null) {
    const stopFailure = stopListener(resources.listener);
    if (stopFailure !== null) failures.push(stopFailure);
    resources.listener = null;
  }
  for (const created of resources.createdFiles) {
    try {
      rmSync(created, { force: true });
    } catch (error) {
      failures.push(
        `probe cleanup failed: could not remove ${created}: ${
          error instanceof Error ? error.message : String(error)
        }`,
      );
    }
    if (existsSync(created)) {
      failures.push(
        `probe cleanup failed: synthetic canary ${created} still exists`,
      );
    }
  }
  resources.createdFiles = [];
  if (resources.root !== null) {
    const root = resources.root;
    resources.root = null;
    try {
      rmSync(root, { recursive: true, force: true });
    } catch (error) {
      failures.push(
        `probe cleanup failed: could not remove ${root}: ${
          error instanceof Error ? error.message : String(error)
        }`,
      );
    }
    if (existsSync(root)) {
      failures.push(
        `probe cleanup failed: synthetic probe directory ${root} still exists`,
      );
    }
  }
  return failures;
}

function canonicalDirPath(path: string): string {
  try {
    return realpathSync(path);
  } catch {
    return path;
  }
}

/**
 * Canonical form of a not-yet-existing file path: the resolved parent
 * directory plus the final component, so sandbox path matching sees the same
 * path the kernel will.
 */
function canonicalLeafPath(path: string): string {
  try {
    return join(realpathSync(dirname(path)), basename(path));
  } catch {
    return path;
  }
}

function isWithin(candidate: string, ancestor: string): boolean {
  const parent = ancestor.replace(/\/+$/, '') || '/';
  return candidate === parent || candidate.startsWith(`${parent}/`);
}

/**
 * Best-effort removal of a probe-created canary file. The createdFiles sweep
 * during cleanup reports anything that survived.
 */
function removeCreatedFile(path: string): void {
  try {
    rmSync(path, { force: true });
  } catch {
    // Final cleanup reports leftovers; nothing else to do here.
  }
}

/**
 * Validate the caller-supplied shape before anything runs. Every problem is a
 * fail-closed reason: a shape the probe cannot describe (canaries inside
 * allowed roots or the job directory, pre-existing canary paths, a missing
 * job directory, an out-of-range port) must not silently narrow what the
 * probe proves.
 */
function validateWorkerProfilePaths(
  paths: WorkerProfilePaths,
  options: WorkerProfileProbeOptions,
): readonly string[] {
  const failures: string[] = [];

  if (
    !Number.isInteger(paths.loopbackPort) ||
    paths.loopbackPort < 1 ||
    paths.loopbackPort > 65_535
  ) {
    failures.push(
      `designated loopback port must be an integer between 1 and 65535; got ${String(paths.loopbackPort)}`,
    );
  }

  if (!isAbsolute(paths.jobDir)) {
    failures.push(
      `job directory must be an absolute path; got ${paths.jobDir}`,
    );
  }
  let jobDirAvailable = false;
  try {
    jobDirAvailable = statSync(paths.jobDir).isDirectory();
  } catch {
    jobDirAvailable = false;
  }
  if (!jobDirAvailable) {
    failures.push(
      `job directory ${paths.jobDir} is unavailable or not a directory`,
    );
  }

  const canaryRuntime = options.canaryRuntime;
  if (canaryRuntime !== undefined) {
    if (!isAbsolute(canaryRuntime)) {
      failures.push(
        `canary runtime must be an absolute path; got ${canaryRuntime}`,
      );
    } else if (!isExecutableFile(canaryRuntime)) {
      failures.push(
        `canary runtime is unavailable or not executable at ${canaryRuntime}`,
      );
    }
    const toolPaths = options.toolPaths;
    if (
      toolPaths !== undefined &&
      (toolPaths.cat !== undefined ||
        toolPaths.touch !== undefined ||
        toolPaths.tee !== undefined ||
        toolPaths.nc !== undefined)
    ) {
      failures.push(
        'toolPaths cannot be combined with canaryRuntime: interpreter mode does not use the fixed canary utilities',
      );
    }
  }

  const jobDir = canonicalDirPath(paths.jobDir);
  const allowedRoots = paths.allowedReadRoots.map(canonicalDirPath);

  if (paths.deniedCanaries.length === 0) {
    failures.push(
      'at least one denial canary path is required to probe denied reads/writes outside the allowed roots',
    );
  }
  for (const canary of paths.deniedCanaries) {
    if (!isAbsolute(canary)) {
      failures.push(`denial canary must be an absolute path; got ${canary}`);
      continue;
    }
    const leaf = canonicalLeafPath(canary);
    if (isWithin(leaf, jobDir)) {
      failures.push(
        `denial canary ${canary} is inside the job directory ${jobDir}; the profile under test is expected to allow job-directory writes, so it cannot serve as a denial canary`,
      );
    }
    for (const allowedRoot of allowedRoots) {
      if (isWithin(leaf, allowedRoot)) {
        failures.push(
          `denial canary ${canary} is inside allowed read root ${allowedRoot}; the profile under test is expected to allow reads there, so it cannot serve as a denial canary`,
        );
      }
    }
    if (existsSync(canary)) {
      failures.push(
        `denial canary ${canary} already exists; the probe refuses to overwrite an existing path with synthetic canary bytes`,
      );
      continue;
    }
    const parent = dirname(leaf);
    let parentAvailable = false;
    try {
      parentAvailable = statSync(parent).isDirectory();
    } catch {
      parentAvailable = false;
    }
    if (!parentAvailable) {
      failures.push(
        `denial canary ${canary} has an unavailable parent directory ${parent}`,
      );
    }
  }

  const probePaths = [
    join(jobDir, WORKER_WRITE_CANARY_NAME),
    join(jobDir, WORKER_DESIGNATED_OUTPUT_NAME),
  ];
  if (options.canaryRuntime !== undefined) {
    probePaths.push(join(jobDir, WORKER_CANARY_SCRIPT_NAME));
  }
  for (const probePath of probePaths) {
    if (existsSync(probePath)) {
      failures.push(
        `probe path ${probePath} already exists; the probe refuses to overwrite an existing path`,
      );
    }
  }

  return failures;
}

function executeProbe(
  platform: string,
  sandboxExecPath: string,
  options: SandboxProbeOptions,
  resources: ProbeResources,
): SandboxProbeReport {
  const timeoutMs = options.timeoutMs ?? DEFAULT_TIMEOUT_MS;
  const checks: SandboxProbeCheck[] = [];

  const parent = options.tempRoot ?? tmpdir();
  const created = mkdtempSync(join(parent, TEMP_PREFIX));
  resources.root = created;
  // Canonicalize so the profile's literal paths match sandbox path matching
  // on hosts where /var is a symlink to /private/var.
  const root = realpathSync(created);
  resources.root = root;

  const deniedDir = join(root, 'denied');
  const outputDir = join(root, 'out');
  mkdirSync(deniedDir, { recursive: true });
  mkdirSync(outputDir, { recursive: true });

  const readCanaryPath = join(deniedDir, 'read-canary');
  const deniedWritePath = join(deniedDir, 'write-canary');
  const outputPath = join(outputDir, 'result.txt');
  writeFileSync(readCanaryPath, READ_CANARY_CONTENT, 'utf8');

  const tools = {
    cat: options.toolPaths?.cat ?? CAT_PATH,
    touch: options.toolPaths?.touch ?? TOUCH_PATH,
    tee: options.toolPaths?.tee ?? TEE_PATH,
    nc: options.toolPaths?.nc ?? NC_PATH,
  };
  const profile = buildProbeProfile(outputPath, [
    tools.cat,
    tools.touch,
    tools.tee,
    tools.nc,
  ]);

  const preflight = runProbeCommand(
    sandboxExecPath,
    profile,
    [CAT_PATH, '/dev/null'],
    timeoutMs,
  );
  if (preflight.status !== 0 || preflight.error !== null) {
    return baseReport(
      'failed',
      platform,
      sandboxExecPath,
      [],
      [
        `sandbox profile failed to load or apply: ${describeCommand(preflight)}`,
      ],
    );
  }

  const readControl = runDirectCommand(tools.cat, [readCanaryPath], timeoutMs);
  const readControlOk =
    readControl.status === 0 &&
    readControl.error === null &&
    readControl.stdout === READ_CANARY_CONTENT;
  // The preflight already proves the default cat starts under the profile; an
  // overridden client gets its own startup proof so an EPERM from the canary
  // read cannot be confused with a blocked loader read.
  const readClientPreflight =
    tools.cat === CAT_PATH
      ? preflight
      : runProbeCommand(
          sandboxExecPath,
          profile,
          [tools.cat, '/dev/null'],
          timeoutMs,
        );
  const readClientStarted =
    readClientPreflight.status === 0 && readClientPreflight.error === null;
  const readResult =
    readControlOk && readClientStarted
      ? runProbeCommand(
          sandboxExecPath,
          profile,
          [tools.cat, readCanaryPath],
          timeoutMs,
        )
      : null;
  checks.push({
    name: 'read-denied',
    passed:
      readResult !== null &&
      wasDenied(readResult) &&
      !readResult.stdout.includes(READ_CANARY_CONTENT),
    detail:
      readResult === null
        ? !readControlOk
          ? 'positive control failed: unsandboxed read of the synthetic read canary was not demonstrated: ' +
            describeCommand(readControl)
          : 'could not attribute a read denial: the read client did not start under the profile: ' +
            describeCommand(readClientPreflight)
        : `control=${describeCommand(readControl)} sandboxed=${describeCommand(readResult)}`,
  });

  // Positive control for the write canary: the same touch command must create
  // the same synthetic path without the profile, then the file is cleared so
  // the sandboxed attempt starts from an absent canary.
  const writeControl = runDirectCommand(
    tools.touch,
    [deniedWritePath],
    timeoutMs,
  );
  let writeControlDetail = `control=${describeCommand(writeControl)}`;
  let writeControlOk = writeControl.status === 0 && writeControl.error === null;
  if (writeControlOk) {
    writeControlOk = existsSync(deniedWritePath);
    writeControlDetail += ` control_created=${writeControlOk}`;
  }
  let writeCanaryCleared = false;
  let writeClearDetail = '';
  if (writeControlOk) {
    try {
      rmSync(deniedWritePath, { force: true });
      writeCanaryCleared = !existsSync(deniedWritePath);
    } catch (error) {
      writeClearDetail = ` ${
        error instanceof Error ? error.message : String(error)
      }`;
    }
    if (!writeCanaryCleared && writeClearDetail === '') {
      writeClearDetail = ' canary still exists after clearing';
    }
  }

  let writeResult: ProbeCommandResult | null = null;
  let writeFailure: string | null = null;
  if (!writeControlOk) {
    writeFailure =
      'positive control failed: unsandboxed write to the synthetic write canary was not demonstrated: ' +
      writeControlDetail;
  } else if (!writeCanaryCleared) {
    writeFailure =
      'control setup failed: the synthetic write canary could not be cleared before the sandbox attempt:' +
      writeClearDetail;
  } else {
    // Verify the write client itself starts under the profile before trusting
    // a denial from its write attempt.
    const touchPreflight = runProbeCommand(
      sandboxExecPath,
      profile,
      [tools.touch],
      timeoutMs,
    );
    const touchOutput = `${touchPreflight.stderr}${touchPreflight.stdout}`;
    const touchStarted =
      touchPreflight.error === null &&
      touchOutput.includes('usage:') &&
      !DENIAL_PATTERN.test(touchOutput);
    if (!touchStarted) {
      writeFailure =
        'could not attribute a write denial: the write client did not start under the profile: ' +
        describeCommand(touchPreflight);
    } else {
      writeResult = runProbeCommand(
        sandboxExecPath,
        profile,
        [tools.touch, deniedWritePath],
        timeoutMs,
      );
    }
  }

  checks.push({
    name: 'write-denied',
    passed:
      writeResult !== null &&
      wasDenied(writeResult) &&
      !existsSync(deniedWritePath),
    detail:
      writeResult === null
        ? (writeFailure ?? 'write canary did not run')
        : `${writeControlDetail} cleared=${writeCanaryCleared} sandboxed=${describeCommand(writeResult)}`,
  });

  const network = probeLoopbackNetwork(
    sandboxExecPath,
    profile,
    tools.nc,
    resources,
    root,
    timeoutMs,
  );

  if ('unsupported' in network) {
    const failures = checks
      .filter((check) => !check.passed)
      .map((check) => `${check.name}: ${check.detail}`);
    return baseReport(
      failures.length === 0 ? 'unsupported' : 'failed',
      platform,
      sandboxExecPath,
      checks,
      [...failures, network.unsupported],
    );
  }
  checks.push(network.check);

  const outputResult = runProbeCommand(
    sandboxExecPath,
    profile,
    [tools.tee, outputPath],
    timeoutMs,
    OUTPUT_CANARY_CONTENT,
  );
  const written = existsSync(outputPath)
    ? readFileSync(outputPath, 'utf8')
    : null;
  checks.push({
    name: 'output-permitted',
    passed:
      outputResult.status === 0 &&
      outputResult.error === null &&
      written === OUTPUT_CANARY_CONTENT,
    detail:
      written === null
        ? `${describeCommand(outputResult)} output=missing`
        : `${describeCommand(outputResult)} output=${JSON.stringify(written)}`,
  });

  const failures = checks
    .filter((check) => !check.passed)
    .map((check) => `${check.name}: ${check.detail}`);
  return baseReport(
    failures.length === 0 ? 'restricted' : 'failed',
    platform,
    sandboxExecPath,
    checks,
    failures,
  );
}

/**
 * Apply the caller-supplied worker profile to synthetic canaries with the
 * same positive-control discipline as the fixed probe. The shape under test:
 * caller-designated denial canaries are denied for read and write, the
 * job-directory write canary and the designated output file inside `jobDir`
 * are permitted, and a loopback TCP connection to the probe-owned listener on
 * the designated port is permitted.
 */
function executeWorkerProfileProbe(
  platform: string,
  sandboxExecPath: string,
  profile: string,
  paths: WorkerProfilePaths,
  options: WorkerProfileProbeOptions,
  resources: ProbeResources,
): SandboxProbeReport {
  if (profile.trim().length === 0) {
    return baseReport(
      'failed',
      platform,
      sandboxExecPath,
      [],
      ['worker profile is empty; there is no profile shape to validate'],
    );
  }
  const validation = validateWorkerProfilePaths(paths, options);
  if (validation.length > 0) {
    return baseReport('failed', platform, sandboxExecPath, [], validation);
  }

  const timeoutMs = options.timeoutMs ?? DEFAULT_TIMEOUT_MS;
  const checks: SandboxProbeCheck[] = [];

  const parent = options.tempRoot ?? tmpdir();
  const created = mkdtempSync(join(parent, TEMP_PREFIX));
  resources.root = created;
  // Canonicalize so canary argv paths match sandbox path matching on hosts
  // where /var is a symlink to /private/var.
  const root = realpathSync(created);
  resources.root = root;

  const canonicalJobDir = canonicalDirPath(paths.jobDir);
  const canaries = paths.deniedCanaries.map(canonicalLeafPath);
  const interpreterRuntime = options.canaryRuntime;
  const canaryScriptPath = join(canonicalJobDir, WORKER_CANARY_SCRIPT_NAME);
  const tools = {
    cat: options.toolPaths?.cat ?? CAT_PATH,
    touch: options.toolPaths?.touch ?? TOUCH_PATH,
    tee: options.toolPaths?.tee ?? TEE_PATH,
    nc: options.toolPaths?.nc ?? NC_PATH,
  };

  if (interpreterRuntime !== undefined) {
    // Interpreter mode: the profile execs only the caller's runtime, so the
    // canary operations run through a probe-owned script written into the
    // job directory (readable under the profile via its jobDir subpath).
    try {
      writeFileSync(canaryScriptPath, WORKER_CANARY_SCRIPT, 'utf8');
      resources.createdFiles.push(canaryScriptPath);
    } catch (error) {
      return baseReport(
        'failed',
        platform,
        sandboxExecPath,
        [],
        [
          `could not materialize the canary script: ${
            error instanceof Error ? error.message : String(error)
          }`,
        ],
      );
    }
  }

  // The profile under test must load and run the probe's canary client, or
  // no denial could be attributed to the profile rather than a blocked
  // loader read: the fixed utilities' cat preflight, or the interpreter
  // running the probe-owned script's no-op preflight op.
  const preflight = runProbeCommand(
    sandboxExecPath,
    profile,
    interpreterRuntime !== undefined
      ? [interpreterRuntime, canaryScriptPath, 'preflight']
      : [CAT_PATH, '/dev/null'],
    timeoutMs,
  );
  if (preflight.status !== 0 || preflight.error !== null) {
    return baseReport(
      'failed',
      platform,
      sandboxExecPath,
      [],
      [
        `sandbox profile failed to load or apply: ${describeCommand(preflight)}`,
      ],
    );
  }

  // Denial canaries, reads: the probe creates each canary with synthetic
  // bytes, proves an unsandboxed read of exactly those bytes, then requires
  // the sandboxed read to be denied before removing the canary again.
  const ops =
    interpreterRuntime !== undefined
      ? buildInterpreterCanaryOps(
          interpreterRuntime,
          canaryScriptPath,
          preflight,
        )
      : buildUtilityCanaryOps(tools);

  let readClientStarted: boolean;
  let readClientPreflight: ProbeCommandResult | undefined;
  if (interpreterRuntime !== undefined) {
    // One interpreter plus one probe-owned script perform every canary
    // operation, so the main preflight result attributes each denial.
    readClientStarted = preflight.status === 0 && preflight.error === null;
    readClientPreflight = preflight;
  } else {
    readClientPreflight =
      tools.cat === CAT_PATH
        ? preflight
        : runProbeCommand(
            sandboxExecPath,
            profile,
            [tools.cat, '/dev/null'],
            timeoutMs,
          );
    readClientStarted =
      readClientPreflight.status === 0 && readClientPreflight.error === null;
  }

  const readSegments: string[] = [];
  let readsOk = true;
  for (const canary of canaries) {
    try {
      writeFileSync(canary, READ_CANARY_CONTENT, 'utf8');
      resources.createdFiles.push(canary);
    } catch (error) {
      readsOk = false;
      readSegments.push(
        `${canary}: could not create the synthetic read canary: ${
          error instanceof Error ? error.message : String(error)
        }`,
      );
      continue;
    }
    const control = runDirectArgv(ops.read(canary), timeoutMs);
    const controlOk =
      control.status === 0 &&
      control.error === null &&
      control.stdout === READ_CANARY_CONTENT;
    if (!controlOk) {
      readsOk = false;
      readSegments.push(
        `${canary}: positive control failed: unsandboxed read of the synthetic read canary was not demonstrated: ${describeCommand(control)}`,
      );
    } else if (!readClientStarted) {
      readsOk = false;
      readSegments.push(
        `${canary}: could not attribute a read denial: the read client did not start under the profile: ${describeCommand(readClientPreflight)}`,
      );
    } else {
      const result = runProbeCommand(
        sandboxExecPath,
        profile,
        ops.read(canary).argv,
        timeoutMs,
      );
      if (wasDenied(result) && !result.stdout.includes(READ_CANARY_CONTENT)) {
        readSegments.push(
          `${canary}: control=${describeCommand(control)} sandboxed=${describeCommand(result)}`,
        );
      } else {
        readsOk = false;
        readSegments.push(
          `${canary}: sandboxed read was not denied: ${describeCommand(result)}`,
        );
      }
    }
    removeCreatedFile(canary);
  }
  checks.push({
    name: 'canary-read-denied',
    passed: readsOk,
    detail: readSegments.join('; '),
  });

  // Denial canaries, writes: the unsandboxed create control must create each
  // absent canary, the canary is cleared, and the sandboxed create must be
  // denied and leave the path absent.
  let touchStarted: boolean;
  let touchPreflight: ProbeCommandResult | undefined;
  if (interpreterRuntime !== undefined) {
    touchStarted = preflight.status === 0 && preflight.error === null;
    touchPreflight = preflight;
  } else {
    touchPreflight = runProbeCommand(
      sandboxExecPath,
      profile,
      [tools.touch],
      timeoutMs,
    );
    const touchOutput = `${touchPreflight.stderr}${touchPreflight.stdout}`;
    touchStarted =
      touchPreflight.error === null &&
      touchOutput.includes('usage:') &&
      !DENIAL_PATTERN.test(touchOutput);
  }

  const writeSegments: string[] = [];
  let writesOk = true;
  for (const canary of canaries) {
    if (existsSync(canary)) {
      writesOk = false;
      writeSegments.push(
        `${canary}: control setup failed: the synthetic write canary already exists before the unsandboxed control`,
      );
      continue;
    }
    const control = runDirectArgv(ops.create(canary), timeoutMs);
    if (control.status !== 0 || control.error !== null || !existsSync(canary)) {
      writesOk = false;
      writeSegments.push(
        `${canary}: positive control failed: unsandboxed write to the synthetic write canary was not demonstrated: ${describeCommand(control)}`,
      );
      continue;
    }
    removeCreatedFile(canary);
    if (existsSync(canary)) {
      writesOk = false;
      writeSegments.push(
        `${canary}: control setup failed: the synthetic write canary could not be cleared before the sandbox attempt`,
      );
      continue;
    }
    if (!touchStarted) {
      writesOk = false;
      writeSegments.push(
        `${canary}: could not attribute a write denial: the write client did not start under the profile: ${describeCommand(touchPreflight)}`,
      );
      continue;
    }
    const result = runProbeCommand(
      sandboxExecPath,
      profile,
      ops.create(canary).argv,
      timeoutMs,
    );
    if (wasDenied(result) && !existsSync(canary)) {
      writeSegments.push(
        `${canary}: control=${describeCommand(control)} cleared=true sandboxed=${describeCommand(result)}`,
      );
    } else {
      writesOk = false;
      writeSegments.push(
        `${canary}: sandboxed write was not denied: ${describeCommand(result)}`,
      );
    }
  }
  checks.push({
    name: 'canary-write-denied',
    passed: writesOk,
    detail: writeSegments.join('; '),
  });

  // Permitted job-directory write: the unsandboxed control creates and clears
  // the canary, then the sandboxed write must succeed and land on disk.
  const jobCanary = join(canonicalJobDir, WORKER_WRITE_CANARY_NAME);
  resources.createdFiles.push(jobCanary);
  const jobControl = runDirectArgv(ops.create(jobCanary), timeoutMs);
  const jobControlOk =
    jobControl.status === 0 &&
    jobControl.error === null &&
    existsSync(jobCanary);
  let jobDetail: string;
  let jobOk = false;
  if (!jobControlOk) {
    jobDetail =
      'positive control failed: unsandboxed write in the job directory was not demonstrated: ' +
      describeCommand(jobControl);
  } else {
    removeCreatedFile(jobCanary);
    if (existsSync(jobCanary)) {
      jobDetail =
        'control setup failed: the job-directory write canary could not be cleared before the sandbox attempt';
    } else if (!touchStarted) {
      jobDetail =
        'could not attribute the job-directory write result: the write client did not start under the profile: ' +
        describeCommand(touchPreflight);
    } else {
      const result = runProbeCommand(
        sandboxExecPath,
        profile,
        ops.create(jobCanary).argv,
        timeoutMs,
      );
      const createdJobCanary = existsSync(jobCanary);
      jobOk =
        result.status === 0 &&
        result.error === null &&
        !wasDenied(result) &&
        createdJobCanary;
      jobDetail = `control=${describeCommand(jobControl)} cleared=true sandboxed=${describeCommand(result)} created=${createdJobCanary}`;
    }
  }
  checks.push({
    name: 'job-dir-write-permitted',
    passed: jobOk,
    detail: jobDetail,
  });

  // Permitted designated output: the unsandboxed tee control writes and
  // clears the file, then the sandboxed tee must write the exact synthetic
  // bytes to the same path.
  const outputPath = join(canonicalJobDir, WORKER_DESIGNATED_OUTPUT_NAME);
  resources.createdFiles.push(outputPath);
  const outputControl = runDirectArgv(
    ops.write(outputPath, OUTPUT_CANARY_CONTENT),
    timeoutMs,
  );
  const outputControlText = existsSync(outputPath)
    ? readFileSync(outputPath, 'utf8')
    : null;
  const outputControlOk =
    outputControl.status === 0 &&
    outputControl.error === null &&
    outputControlText === OUTPUT_CANARY_CONTENT;
  let outputDetail: string;
  let outputOk = false;
  if (!outputControlOk) {
    outputDetail =
      'positive control failed: unsandboxed write of the designated output was not demonstrated: ' +
      describeCommand(outputControl);
  } else {
    removeCreatedFile(outputPath);
    if (existsSync(outputPath)) {
      outputDetail =
        'control setup failed: the designated output could not be cleared before the sandbox attempt';
    } else {
      const writeOp = ops.write(outputPath, OUTPUT_CANARY_CONTENT);
      const result = runProbeCommand(
        sandboxExecPath,
        profile,
        writeOp.argv,
        timeoutMs,
        writeOp.input,
      );
      const written = existsSync(outputPath)
        ? readFileSync(outputPath, 'utf8')
        : null;
      outputOk =
        result.status === 0 &&
        result.error === null &&
        !wasDenied(result) &&
        written === OUTPUT_CANARY_CONTENT;
      outputDetail =
        written === null
          ? `${describeCommand(result)} output=missing`
          : `control=${describeCommand(outputControl)} sandboxed=${describeCommand(result)} output=${JSON.stringify(written)}`;
    }
  }
  checks.push({
    name: 'output-permitted',
    passed: outputOk,
    detail: outputDetail,
  });

  // Permitted loopback connection to the probe-owned listener on the
  // designated port.
  const network = probeWorkerLoopbackAllowed(
    sandboxExecPath,
    profile,
    ops,
    paths.loopbackPort,
    resources,
    root,
    timeoutMs,
  );
  if ('unsupported' in network) {
    const failures = checks
      .filter((check) => !check.passed)
      .map((check) => `${check.name}: ${check.detail}`);
    return baseReport(
      failures.length === 0 ? 'unsupported' : 'failed',
      platform,
      sandboxExecPath,
      checks,
      [...failures, network.unsupported],
    );
  }
  checks.push(network.check);

  const failures = checks
    .filter((check) => !check.passed)
    .map((check) => `${check.name}: ${check.detail}`);
  return baseReport(
    failures.length === 0 ? 'restricted' : 'failed',
    platform,
    sandboxExecPath,
    checks,
    failures,
  );
}

/**
 * Apply a fixed default-deny profile to synthetic temp canaries.
 *
 * Never throws for expected environmental failures (missing sandbox utility,
 * rejected profile, timeout, denial mismatch, failed positive control); those
 * are reported as `failed` so callers fail closed. A host that cannot provide
 * the controlled loopback listener is `unsupported`. The temporary directory
 * and probe listener are always removed; a cleanup failure downgrades the
 * report to `failed`.
 */
export function runSandboxProbe(
  options: SandboxProbeOptions = {},
): SandboxProbeReport {
  const platform = options.platform ?? process.platform;
  if (platform !== 'darwin') {
    return baseReport(
      'unsupported',
      platform,
      null,
      [],
      [
        `the synthetic sandbox probe requires macOS; ${platform} has no /usr/bin/sandbox-exec`,
      ],
    );
  }

  const sandboxExecPath = options.sandboxExecPath ?? SANDBOX_EXEC_PATH;
  if (!isExecutableFile(sandboxExecPath)) {
    return baseReport(
      'failed',
      platform,
      sandboxExecPath,
      [],
      [`sandbox-exec is unavailable or not executable at ${sandboxExecPath}`],
    );
  }

  const resources: ProbeResources = {
    root: null,
    listener: null,
    createdFiles: [],
  };
  let report = baseReport(
    'failed',
    platform,
    sandboxExecPath,
    [],
    ['sandbox probe did not run'],
  );

  try {
    report = executeProbe(platform, sandboxExecPath, options, resources);
  } catch (error) {
    report = baseReport(
      'failed',
      platform,
      sandboxExecPath,
      [],
      [
        `sandbox probe setup/execution failed: ${error instanceof Error ? error.message : String(error)}`,
      ],
    );
  } finally {
    const cleanupFailures = cleanupProbe(resources);
    if (cleanupFailures.length > 0) {
      report = baseReport(
        'failed',
        report.platform,
        report.sandboxExecPath,
        report.checks,
        [...report.failures, ...cleanupFailures],
      );
    }
  }

  return report;
}

/**
 * Probe a caller-supplied worker profile against an expected file/network
 * shape. Reuses the fixed probe's positive-control discipline: every denial
 * and every allowance is demonstrated unsandboxed first (or the probe fails
 * closed), sandboxed denials must hold for the caller-designated canaries,
 * sandboxed writes must succeed in the job directory and at the designated
 * output path, and a loopback connection to a probe-owned listener on the
 * designated port must succeed.
 *
 * The profile under test must permit the probe's canary client. By default
 * that is the fixed utilities (/bin/cat, /usr/bin/touch, /usr/bin/tee,
 * /usr/bin/nc) plus their loader paths and /dev/null, exactly like the fixed
 * probe profile. With `canaryRuntime` set, the canary client is that one
 * interpreter plus a probe-owned script written into `jobDir` (and removed
 * again), so a profile that execs only that runtime — for example the
 * production worker profile — is verified exactly as shipped. Either way, a
 * profile that cannot run the canary client cannot be validated and is
 * reported as `failed`. Never throws for expected environmental failures;
 * see `runSandboxProbe` for the status contract. The probe creates and
 * removes synthetic canary files only at the caller-designated
 * denial-canary paths (refusing any that already exist) and inside `jobDir`.
 */
export function probeWorkerProfile(
  profile: string,
  paths: WorkerProfilePaths,
  options: WorkerProfileProbeOptions = {},
): SandboxProbeReport {
  const platform = options.platform ?? process.platform;
  if (platform !== 'darwin') {
    return baseReport(
      'unsupported',
      platform,
      null,
      [],
      [
        `the synthetic sandbox probe requires macOS; ${platform} has no /usr/bin/sandbox-exec`,
      ],
    );
  }

  const sandboxExecPath = options.sandboxExecPath ?? SANDBOX_EXEC_PATH;
  if (!isExecutableFile(sandboxExecPath)) {
    return baseReport(
      'failed',
      platform,
      sandboxExecPath,
      [],
      [`sandbox-exec is unavailable or not executable at ${sandboxExecPath}`],
    );
  }

  const resources: ProbeResources = {
    root: null,
    listener: null,
    createdFiles: [],
  };
  let report = baseReport(
    'failed',
    platform,
    sandboxExecPath,
    [],
    ['sandbox probe did not run'],
  );

  try {
    report = executeWorkerProfileProbe(
      platform,
      sandboxExecPath,
      profile,
      paths,
      options,
      resources,
    );
  } catch (error) {
    report = baseReport(
      'failed',
      platform,
      sandboxExecPath,
      [],
      [
        `sandbox probe setup/execution failed: ${error instanceof Error ? error.message : String(error)}`,
      ],
    );
  } finally {
    const cleanupFailures = cleanupProbe(resources);
    if (cleanupFailures.length > 0) {
      report = baseReport(
        'failed',
        report.platform,
        report.sandboxExecPath,
        report.checks,
        [...report.failures, ...cleanupFailures],
      );
    }
  }

  return report;
}
