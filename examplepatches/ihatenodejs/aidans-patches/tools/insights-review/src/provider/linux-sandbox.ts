// Linux worker launcher/guard (TypeScript side).
//
// One restricted provider worker on Linux runs inside the native
// `native/linux-worker-guard.c` helper. The helper creates private user,
// mount, PID, network, IPC, and UTS namespaces with no setuid dependency; the
// worker sees exactly one executable (`/bin/runtime`), one read-only code tree
// (`/code`), one host-backed writable directory (`/job`), an ephemeral
// `/tmp`, a read-only library tree, four character devices, a fresh `/proc`,
// and a synthetic `/etc`. It has no route, no DNS, no host loopback, and no
// host home or credentials; its environment is fixed and its file descriptors
// beyond stdio are closed. Killing the namespace init destroys every process
// in the tree.
//
// Broker contract (shared with the provider transport):
//
//   - the broker owns the only outbound credentials and the only outbound
//     socket;
//   - the broker (`startMistralBroker`) creates a private 0700/0710 directory
//     outside the writable job directory and returns its `broker.sock`;
//   - the launcher binds that socket file read-only at the fixed guest path
//     `/job/broker.sock` (no copy, no symlink); the worker speaks HTTP/1.1
//     `POST /v1/chat/completions` over it and nothing else is reachable;
//   - the broker rejects worker `Authorization` headers, arbitrary endpoints,
//     discovery, credential-bearing headers, and redirects.
//
// This module never starts a network client, never reads provider credentials,
// and never runs the production provider. It builds and validates the launch
// plan and supervises the native guard. `OMP_EXECUTION_BLOCKED` in
// `provider/omp.ts` remains the authority for production dispatch; this
// launcher is a prerequisite, not an enablement.

import { spawn, spawnSync, type ChildProcess } from 'node:child_process';
import {
  accessSync,
  chmodSync,
  constants,
  lstatSync,
  mkdtempSync,
  readdirSync,
  realpathSync,
  rmSync,
  statSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { basename, dirname, isAbsolute, join, relative } from 'node:path';

/** Name of the broker socket inside the private job directory. */
export const LINUX_WORKER_BROKER_SOCKET_NAME = 'broker.sock';

/**
 * Fixed paths inside the worker's private root. These are constants, not
 * configuration: the plan never accepts a caller-supplied mount.
 */
export const LINUX_WORKER_GUEST_PATHS = Object.freeze({
  job: '/job',
  home: '/job/home',
  brokerSocket: `/job/${LINUX_WORKER_BROKER_SOCKET_NAME}`,
  code: '/code',
  runtime: '/bin/runtime',
  tmp: '/tmp',
});

/** Exit codes produced by the native guard. */
export const LINUX_WORKER_GUARD_EXIT = Object.freeze({
  ok: 0,
  usage: 2,
  unsupported: 3,
  setup: 4,
  timeout: 124,
  cancelled: 125,
  internal: 126,
  execFailed: 127,
});

const MAX_TIMEOUT_MS = 86_400_000;
const DEFAULT_CAPTURE_LIMIT_BYTES = 64 * 1024;
const READY_PREFIX = 'init ';
const MINIMAL_GUARD_ENV: Record<string, string> = {
  PATH: '/usr/bin:/bin',
  LANG: 'C',
  LC_ALL: 'C',
};

/** What the sandbox does not constrain. Surface it wherever it is reported. */
export const LINUX_WORKER_SANDBOX_LIMITATIONS: readonly string[] = [
  'The runtime is an interpreter: the exec surface is one binary, but the worker owns the bytes it interprets (pinned code tree, job directory, /tmp).',
  'Read-only library directories are mounted whole so shared objects load. A Landlock EXECUTE ruleset permits execve() only for the runtime and its dynamic loader, so library helper executables remain on disk but cannot be executed.',
  "No cgroup, syscall audit, or resource accounting: CPU, memory, and disk quotas are the deployment's responsibility.",
  'The guard trusts its invoker to choose the job directory, runtime, and code root; it validates them and refuses on failure but is not a boundary against the launching process.',
  'Requires unprivileged user namespaces, mount_setattr with AT_RECURSIVE (Linux 5.12+), mount/network/PID namespaces, procfs, seccomp, and Landlock (Linux 5.13+, ABI 1); probe mode fails closed otherwise. There is no non-recursive classic-remount fallback.',
  'The seccomp socket filter denies AF_INET/AF_INET6/AF_PACKET plus io_uring_setup/enter/register; the empty network namespace is the primary egress boundary. Test-only guard flags force the descriptor fallback or its denial and only make the guard stricter.',
  'The guard must be launched as the worker service identity: it maps the invoking UID/GID to guest 0/0 and preserves the invoking supplementary groups. Distinct worker-vs-broker UIDs are a deployment property (separate systemd identities/units); the guard cannot create them without privilege.',
  'The broker, not this sandbox, owns outbound credentials and endpoint policy. A compromised worker can use the broker only through its fixed Unix socket contract.',
];

/** Options accepted by {@link buildLinuxWorkerSandboxPlan}. */
export interface LinuxWorkerSandboxOptions {
  /** Absolute path to the compiled native guard (source in `native/`). */
  guardPath: string;
  /** Absolute private directory for worker job files (mode 0700). */
  jobDir: string;
  /**
   * Absolute path to the broker's Unix socket (must end in `/broker.sock`),
   * created by `startMistralBroker` in a private directory outside `jobDir`.
   */
  brokerSocketPath: string;
  /** Absolute executable the worker may run (`/bin/runtime` inside). */
  runtimePath: string;
  /** Absolute directory bound read-only at `/code`. */
  codeRoot: string;
  /** Absolute entry file inside `codeRoot`. */
  entryPath: string;
  /** Absolute empty private directory used to stage the private root. */
  stageDir: string;
  /**
   * Optional whole-tree wall-clock limit. Omitted means no guard deadline
   * (attended runs keep their own scheduling and cancellation).
   */
  timeoutMs?: number;
}

/** Validated native invocation plus the guest paths callers must use. */
export interface LinuxWorkerSandboxPlan {
  guardPath: string;
  jobDir: string;
  runtimePath: string;
  codeRoot: string;
  entryPath: string;
  entryRelative: string;
  stageDir: string;
  brokerSocketPath: string;
  brokerDir: string;
  timeoutMs: number | null;
  guest: typeof LINUX_WORKER_GUEST_PATHS;
  /** Host-side argv passed to the guard (without the executable). */
  argv: string[];
}

/** Live guard process and its whole-tree cancellation handle. */
export interface LinuxWorkerSandboxHandle {
  /** Host PID of the guard's supervising process. */
  readonly pid: number;
  /**
   * Resolves with the host PID of the namespace init once the guard's private
   * root and namespaces are established (before the worker executes). This is
   * the PID to kill for guaranteed whole-tree cancellation. Rejects when setup
   * failed and no sandbox was established.
   */
  readonly ready: Promise<number>;
  /** Resolves once the worker and namespace have fully exited. */
  readonly exited: Promise<LinuxWorkerSandboxExit>;
  /** Kills the namespace init, the guard process group, and the guard. */
  cancel(): void;
}

export interface LinuxWorkerSandboxExit {
  code: number | null;
  signal: NodeJS.Signals | null;
  stdout: string;
  stderr: string;
  timedOut: boolean;
  cancelled: boolean;
  /** Spawn/stream failure message, or null when the guard process ran. */
  error: string | null;
}

export interface RunLinuxWorkerSandboxOptions extends Omit<
  LinuxWorkerSandboxOptions,
  'stageDir'
> {
  /** Bound each captured stream. Defaults to 64 KiB. */
  captureLimitBytes?: number;
  /** Cancel the worker tree when this signal aborts. */
  signal?: AbortSignal;
}

export interface LinuxSandboxProbeResult {
  status: 'supported' | 'unsupported' | 'failed';
  detail: string;
}

function sandboxError(message: string): Error {
  return new Error(`linux worker sandbox: ${message}`);
}

function assertString(value: unknown, label: string): string {
  if (typeof value !== 'string' || value.length === 0)
    throw sandboxError(`${label} must be a non-empty string`);
  if (value.includes('\0')) throw sandboxError(`${label} must not contain NUL`);
  return value;
}

function assertCanonicalHostPath(value: unknown, label: string): string {
  const input = assertString(value, label);
  if (!isAbsolute(input))
    throw sandboxError(`${label} must be an absolute path: ${input}`);
  const parts = input.slice(1).split('/');
  if (parts.some((part) => part.length === 0 || part === '.' || part === '..'))
    throw sandboxError(
      `${label} must not contain '.', '..', or empty segments: ${input}`,
    );
  try {
    return realpathSync(input);
  } catch (error) {
    throw sandboxError(
      `${label} cannot be resolved: ${input}: ${(error as Error).message}`,
    );
  }
}

function assertPrivateDirectory(path: string, label: string): void {
  const stat = lstatSync(path);
  if (!stat.isDirectory())
    throw sandboxError(`${label} must be a directory: ${path}`);
  if (stat.uid !== process.getuid?.())
    throw sandboxError(`${label} must be owned by the invoking user: ${path}`);
  if ((stat.mode & 0o077) !== 0 || (stat.mode & 0o700) !== 0o700)
    throw sandboxError(`${label} must be private (mode 0700): ${path}`);
}

function pathIsWithin(parent: string, child: string): boolean {
  if (parent === child) return true;
  const rel = relative(parent, child);
  return rel !== '' && !rel.startsWith('..') && !isAbsolute(rel);
}

function assertNoOverlap(first: string, second: string): void {
  if (pathIsWithin(first, second) || pathIsWithin(second, first))
    throw sandboxError(`paths must not overlap: ${first} and ${second}`);
}

function assertExecutableFile(path: string, label: string): void {
  const stat = statSync(path);
  if (!stat.isFile())
    throw sandboxError(`${label} must be a regular file: ${path}`);
  try {
    accessSync(path, constants.X_OK);
  } catch {
    throw sandboxError(`${label} is not executable: ${path}`);
  }
}

function validateTimeout(value: unknown): number | null {
  if (value === undefined || value === null) return null;
  if (
    typeof value !== 'number' ||
    !Number.isSafeInteger(value) ||
    value <= 0 ||
    value > MAX_TIMEOUT_MS
  ) {
    throw sandboxError(
      `timeoutMs must be a positive integer up to ${MAX_TIMEOUT_MS}`,
    );
  }
  return value;
}

/**
 * Validate a complete launch plan without spawning anything. Throws on
 * relative/non-canonical paths, a non-private job directory, a missing broker
 * socket, an entry point outside the code root, or overlapping roots.
 */
export function buildLinuxWorkerSandboxPlan(
  options: LinuxWorkerSandboxOptions,
): LinuxWorkerSandboxPlan {
  const guardPath = assertCanonicalHostPath(options.guardPath, 'guardPath');
  assertExecutableFile(guardPath, 'guardPath');

  const jobDir = assertCanonicalHostPath(options.jobDir, 'jobDir');
  assertPrivateDirectory(jobDir, 'jobDir');

  const brokerInput = assertString(
    options.brokerSocketPath,
    'brokerSocketPath',
  );
  if (!isAbsolute(brokerInput))
    throw sandboxError(
      `brokerSocketPath must be an absolute path: ${brokerInput}`,
    );
  if (basename(brokerInput) !== LINUX_WORKER_BROKER_SOCKET_NAME)
    throw sandboxError(
      `brokerSocketPath must end in /${LINUX_WORKER_BROKER_SOCKET_NAME}: ${brokerInput}`,
    );
  // realpath(2) does not resolve Unix sockets on some platforms; canonicalize
  // the directory and keep the fixed socket basename.
  const brokerDir = assertCanonicalHostPath(
    dirname(brokerInput),
    'brokerSocketPath directory',
  );
  const brokerSocketPath = join(brokerDir, LINUX_WORKER_BROKER_SOCKET_NAME);

  const brokerDirStat = lstatSync(brokerDir);
  if (!brokerDirStat.isDirectory())
    throw sandboxError(
      `broker directory must be a real directory: ${brokerDir}`,
    );
  if ((brokerDirStat.mode & 0o007) !== 0 || (brokerDirStat.mode & 0o020) !== 0)
    throw sandboxError(
      `broker directory must not be world-accessible or group-writable: ${brokerDir}`,
    );
  try {
    accessSync(brokerDir, constants.X_OK);
  } catch {
    throw sandboxError(
      `broker directory is not traversable by this identity: ${brokerDir}`,
    );
  }

  let brokerStat;
  try {
    brokerStat = lstatSync(brokerSocketPath);
  } catch {
    throw sandboxError(
      `broker socket does not exist or is not a Unix socket: ${brokerSocketPath}`,
    );
  }
  if (!brokerStat.isSocket())
    throw sandboxError(
      `broker socket does not exist or is not a Unix socket: ${brokerSocketPath}`,
    );
  if ((brokerStat.mode & 0o007) !== 0)
    throw sandboxError(
      `broker socket must not be world-accessible: ${brokerSocketPath}`,
    );
  try {
    accessSync(brokerSocketPath, constants.W_OK);
  } catch {
    throw sandboxError(
      `broker socket is not writable by this identity: ${brokerSocketPath}`,
    );
  }

  const runtimePath = assertCanonicalHostPath(
    options.runtimePath,
    'runtimePath',
  );
  assertExecutableFile(runtimePath, 'runtimePath');

  const codeRoot = assertCanonicalHostPath(options.codeRoot, 'codeRoot');
  const codeStat = statSync(codeRoot);
  if (!codeStat.isDirectory())
    throw sandboxError(`codeRoot must be a directory: ${codeRoot}`);

  const entryPath = assertCanonicalHostPath(options.entryPath, 'entryPath');
  const entryStat = statSync(entryPath);
  if (!entryStat.isFile())
    throw sandboxError(`entryPath must be a regular file: ${entryPath}`);
  if (!pathIsWithin(codeRoot, entryPath) || entryPath === codeRoot)
    throw sandboxError(`entryPath must be inside codeRoot: ${entryPath}`);
  const entryRelative = relative(codeRoot, entryPath);
  if (entryRelative === '' || entryRelative.startsWith('..'))
    throw sandboxError(`entryPath must be inside codeRoot: ${entryPath}`);

  const stageDir = assertCanonicalHostPath(options.stageDir, 'stageDir');
  assertPrivateDirectory(stageDir, 'stageDir');
  if (readdirSync(stageDir).length !== 0)
    throw sandboxError(`stageDir must be empty: ${stageDir}`);

  assertNoOverlap(jobDir, codeRoot);
  assertNoOverlap(jobDir, brokerDir);
  assertNoOverlap(jobDir, brokerSocketPath);
  assertNoOverlap(stageDir, brokerDir);
  assertNoOverlap(codeRoot, brokerSocketPath);
  assertNoOverlap(jobDir, runtimePath);
  assertNoOverlap(jobDir, guardPath);
  assertNoOverlap(jobDir, stageDir);
  assertNoOverlap(codeRoot, stageDir);

  const timeoutMs = validateTimeout(options.timeoutMs);

  const argv = [
    '--job',
    jobDir,
    '--broker-socket',
    brokerSocketPath,
    '--runtime',
    runtimePath,
    '--code-root',
    codeRoot,
    '--entry',
    entryRelative,
    '--stage',
    stageDir,
  ];
  if (timeoutMs !== null) argv.push('--timeout-ms', String(timeoutMs));

  return {
    guardPath,
    jobDir,
    runtimePath,
    codeRoot,
    entryPath,
    entryRelative,
    stageDir,
    brokerSocketPath,
    brokerDir,
    timeoutMs,
    guest: LINUX_WORKER_GUEST_PATHS,
    argv,
  };
}

function createBoundedCapture(limit: number): {
  push(chunk: Buffer): void;
  text(): string;
} {
  const chunks: Buffer[] = [];
  let size = 0;
  return {
    push(chunk: Buffer): void {
      if (size >= limit) return;
      const remaining = limit - size;
      const slice =
        chunk.length > remaining ? chunk.subarray(0, remaining) : chunk;
      chunks.push(slice);
      size += slice.length;
    },
    text(): string {
      return Buffer.concat(chunks).toString('utf8');
    },
  };
}

function killQuietly(pid: number, signal: NodeJS.Signals): void {
  try {
    process.kill(pid, signal);
  } catch {
    // ESRCH: already gone.
  }
}

/**
 * Start one sandboxed worker. Rejects on non-Linux hosts and on an invalid
 * plan; otherwise resolves once the guard process exists. Await
 * {@link LinuxWorkerSandboxHandle.ready} before treating the sandbox as
 * established, and {@link LinuxWorkerSandboxHandle.exited} for the outcome.
 */
export async function startLinuxWorkerSandbox(
  options: RunLinuxWorkerSandboxOptions,
): Promise<LinuxWorkerSandboxHandle> {
  if (process.platform !== 'linux')
    throw sandboxError(
      `native Linux isolation is unavailable on ${process.platform}`,
    );

  const captureLimit = options.captureLimitBytes ?? DEFAULT_CAPTURE_LIMIT_BYTES;
  if (!Number.isSafeInteger(captureLimit) || captureLimit <= 0)
    throw sandboxError('captureLimitBytes must be a positive integer');

  const stageDir = mkdtempSync(join(tmpdir(), 'insights-linux-guard-'));
  try {
    chmodSync(stageDir, 0o700);
    const plan = buildLinuxWorkerSandboxPlan({ ...options, stageDir });

    // A previous hard-killed guard may have left the regular-file mount target
    // in the job directory. Remove only a regular file; a real socket at this
    // path violates the broker contract and is left for the guard to refuse.
    try {
      const target = join(plan.jobDir, LINUX_WORKER_BROKER_SOCKET_NAME);
      if (lstatSync(target).isFile()) rmSync(target, { force: true });
    } catch {
      // Absent is the expected case.
    }

    const child: ChildProcess = spawn(plan.guardPath, plan.argv, {
      stdio: ['pipe', 'pipe', 'pipe', 'pipe'],
      detached: true,
      env: MINIMAL_GUARD_ENV,
      cwd: '/',
    });

    const stdout = createBoundedCapture(captureLimit);
    const stderr = createBoundedCapture(captureLimit);
    child.stdout?.on('data', (chunk: Buffer) => stdout.push(chunk));
    child.stderr?.on('data', (chunk: Buffer) => stderr.push(chunk));

    let initPid: number | null = null;
    let readySettled = false;
    const {
      promise: ready,
      resolve: resolveReady,
      reject: rejectReady,
    } = Promise.withResolvers<number>();

    const initStream = child.stdio[3];
    let announcement = '';
    initStream?.on('data', (chunk: Buffer) => {
      announcement += chunk.toString('utf8');
      const newline = announcement.indexOf('\n');
      if (newline === -1 || readySettled) return;
      const line = announcement.slice(0, newline);
      const value = line.startsWith(READY_PREFIX)
        ? Number(line.slice(READY_PREFIX.length))
        : Number.NaN;
      readySettled = true;
      if (Number.isSafeInteger(value) && value > 0) {
        initPid = value;
        resolveReady(value);
      } else {
        rejectReady(
          sandboxError(`unexpected guard announcement: ${line.slice(0, 120)}`),
        );
      }
    });

    let cancelled = false;
    let forcedTimedOut = false;
    let exitResolved = false;
    let spawnError: Error | null = null;
    const { promise: exited, resolve: resolveExited } =
      Promise.withResolvers<LinuxWorkerSandboxExit>();
    void ready.catch(() => {
      // The caller observes this through `ready`; this only prevents an
      // unhandled rejection when the guard fails before it is awaited.
    });

    const cleanup = (): void => {
      try {
        // The guard creates this regular-file mount target in the job
        // directory and unlinks it on normal teardown; remove a leftover from
        // a hard-killed guard. Never touch a real socket.
        const target = join(plan.jobDir, LINUX_WORKER_BROKER_SOCKET_NAME);
        if (lstatSync(target).isFile()) rmSync(target, { force: true });
      } catch {
        // Absent is the expected case.
      }
      try {
        rmSync(stageDir, { recursive: true, force: true });
      } catch {
        // The guard detaches its mounts; a leftover empty directory is
        // reported through stderr rather than masking the worker result.
      }
    };

    const finish = (
      code: number | null,
      signalValue: NodeJS.Signals | null,
    ): void => {
      if (exitResolved) return;
      exitResolved = true;
      if (!readySettled) {
        readySettled = true;
        rejectReady(
          sandboxError(
            `guard exited before announcing the sandbox (code ${String(code)}): ${stderr.text().trim()}`,
          ),
        );
      }
      cleanup();
      const timedOut =
        forcedTimedOut || code === LINUX_WORKER_GUARD_EXIT.timeout;
      resolveExited({
        code,
        signal: signalValue,
        stdout: stdout.text(),
        stderr: stderr.text(),
        timedOut,
        cancelled: cancelled && !timedOut,
        error: spawnError === null ? null : spawnError.message,
      });
    };

    child.on('error', (error) => {
      spawnError = error;
      stderr.push(Buffer.from(`guard spawn error: ${error.message}\n`));
      if (!readySettled) {
        readySettled = true;
        rejectReady(sandboxError(`cannot start the guard: ${error.message}`));
      }
      // A spawn failure normally has no `close`; finalize once here.
      finish(null, null);
    });
    // `close` (not `exit`) is the contract point at which stdout/stderr have
    // been fully delivered. Resolving on `exit` can silently truncate output.
    child.on('close', (code, signalValue) => finish(code, signalValue));

    const cancel = (): void => {
      if (exitResolved) return;
      cancelled = true;
      if (initPid !== null) killQuietly(initPid, 'SIGKILL');
      if (typeof child.pid === 'number') {
        killQuietly(-child.pid, 'SIGKILL');
        killQuietly(child.pid, 'SIGKILL');
      }
      // Closing stdin makes the guard kill the tree even if the PID kill raced.
      try {
        child.stdin?.end();
      } catch {
        // Already closed by the exit path.
      }
    };

    const onAbort = (): void => cancel();
    if (options.signal) {
      if (options.signal.aborted) cancel();
      else options.signal.addEventListener('abort', onAbort, { once: true });
    }

    let hardTimer: NodeJS.Timeout | null = null;
    if (plan.timeoutMs !== null) {
      // The guard enforces the timeout itself; this is a fail-safe for a
      // wedged guard and is deliberately looser than the guard's deadline.
      hardTimer = setTimeout(() => {
        forcedTimedOut = true;
        cancel();
      }, plan.timeoutMs + 15_000);
      if (typeof hardTimer.unref === 'function') hardTimer.unref();
    }

    void exited.finally(() => {
      clearTimeout(hardTimer ?? undefined);
      options.signal?.removeEventListener('abort', onAbort);
    });

    return {
      pid: child.pid ?? 0,
      ready,
      exited,
      cancel,
    };
  } catch (error) {
    try {
      rmSync(stageDir, { recursive: true, force: true });
    } catch {
      // Ignore cleanup failure while surfacing the launch error.
    }
    throw error;
  }
}

/**
 * Check whether this host can actually enforce the sandbox: unprivileged user
 * namespaces, mount/network/PID namespaces, tmpfs/proc mounts, library binds,
 * device binds, and the seccomp socket filter. Runs the native guard in probe
 * mode (no worker, no user code) and fails closed.
 */
export function probeLinuxWorkerSandbox(options: {
  guardPath: string;
  timeoutMs?: number;
}): LinuxSandboxProbeResult {
  if (process.platform !== 'linux') {
    return {
      status: 'unsupported',
      detail: `native Linux isolation requires Linux (host is ${process.platform})`,
    };
  }

  let guardPath: string;
  try {
    guardPath = assertCanonicalHostPath(options.guardPath, 'guardPath');
    assertExecutableFile(guardPath, 'guardPath');
  } catch (error) {
    return { status: 'failed', detail: (error as Error).message };
  }

  const timeoutMs = Math.min(options.timeoutMs ?? 20_000, MAX_TIMEOUT_MS);
  const stageDir = mkdtempSync(join(tmpdir(), 'insights-linux-probe-'));
  try {
    chmodSync(stageDir, 0o700);
    const result = spawnSync(guardPath, ['--probe', '--stage', stageDir], {
      timeout: timeoutMs,
      env: MINIMAL_GUARD_ENV,
      cwd: '/',
      encoding: 'utf8',
      stdio: ['ignore', 'pipe', 'pipe'],
    });
    const detail = `${result.stdout ?? ''}${result.stderr ?? ''}`.trim();
    if (result.error)
      return {
        status: 'failed',
        detail: `guard probe could not run: ${result.error.message}`,
      };
    if (result.status === 0) {
      return { status: 'supported', detail: detail || 'probe ok' };
    }
    if (result.status === LINUX_WORKER_GUARD_EXIT.unsupported) {
      return {
        status: 'unsupported',
        detail: detail || 'required kernel facilities are unavailable',
      };
    }
    return {
      status: 'failed',
      detail: detail || `guard probe exited ${String(result.status)}`,
    };
  } finally {
    try {
      rmSync(stageDir, { recursive: true, force: true });
    } catch {
      // Ignore probe cleanup failure.
    }
  }
}
