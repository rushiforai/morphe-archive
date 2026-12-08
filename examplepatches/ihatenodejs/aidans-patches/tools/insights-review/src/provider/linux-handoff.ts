// One-job, credential-free handoff from the broker identity to a separately
// provisioned Linux worker identity. No provider is started by this module.
//
// Provision sudoers to permit ONLY the guard's exact --handoff-exec invocation
// for the selected UID/GID, without a password. The launcher, runtime, code
// tree, dependencies and their ancestors must be protected from the worker
// and other untrusted principals; the worker UID and group must be dedicated.
// ACLs must not grant the worker write access to trusted paths. Mode-bit checks
// do not establish that property or protect against a hostile administrator.
// A per-job broker socket must already exist, owned by the broker with the
// dedicated group.

import { spawn } from 'node:child_process';
import {
  constants,
  closeSync,
  fstatSync,
  lstatSync,
  mkdtempSync,
  openSync,
  readFileSync,
  readSync,
  realpathSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, isAbsolute, join, relative, resolve } from 'node:path';
import {
  BROKER_ENTRY_JOB_FILE,
  BROKER_ENTRY_MAX_JOB_BYTES,
  BROKER_ENTRY_MAX_RESULT_BYTES,
  BROKER_ENTRY_RESULT_FILE,
  type BrokerEntryJobFile,
} from './omp-broker-entry';
import {
  LINUX_WORKER_GUEST_PATHS,
  startLinuxWorkerSandbox,
  type LinuxWorkerSandboxExit,
} from './linux-sandbox';

const MAX_FRAME = BROKER_ENTRY_MAX_JOB_BYTES + 64 * 1024;
const MAX_RESPONSE = BROKER_ENTRY_MAX_RESULT_BYTES + 128 * 1024;
const CLEANUP_MS = 5000;

export interface LinuxHandoffOptions {
  /** Root-owned, trusted sudo executable configured for this exact transition. */
  sudoPath: string;
  /** Trusted absolute paths, installed independently of the worker UID. */
  runtimePath: string;
  handoffEntryPath: string;
  guardPath: string;
  codeRoot: string;
  workerEntryPath: string;
  brokerSocketPath: string;
  workerUid: number;
  workerGid: number;
  timeoutMs: number;
  /** Must be a genuinely authorized job, not a fabricated authorization. */
  job: BrokerEntryJobFile;
  signal?: AbortSignal;
}

export interface LinuxHandoffResult {
  termination: LinuxWorkerSandboxExit;
  /** Untrusted worker output, only present after a successful guard exit. */
  result: unknown | null;
}

type WireRequest = Omit<
  LinuxHandoffOptions,
  'sudoPath' | 'handoffEntryPath' | 'signal'
> & { brokerUid: number };

function fail(message: string): never {
  throw new Error(`linux handoff: ${message}`);
}

/** Checks the effective identity in the worker-side supervisor, not a claim in the job. */
export function assertLinuxHandoffIdentity(
  brokerUid: number,
  workerUid: number,
  workerGid: number,
  actual: {
    uid: number | undefined;
    gid: number | undefined;
    groups: number[] | undefined;
  },
): void {
  if (
    ![brokerUid, workerUid, workerGid].every(
      (n) => Number.isSafeInteger(n) && n > 0 && n < 0xffffffff,
    ) ||
    brokerUid === workerUid ||
    actual.uid !== workerUid ||
    actual.gid !== workerGid ||
    !actual.groups ||
    actual.groups.some((gid) => gid !== workerGid)
  ) {
    fail('worker identity or dedicated group is not established');
  }
}

/** Reject retained saved IDs and capabilities as well as mismatched effective IDs. */
export function assertLinuxHandoffProcessStatus(
  status: string,
  uid: number,
  gid: number,
): void {
  for (const [name, expected] of [
    ['Uid', uid],
    ['Gid', gid],
  ] as const) {
    const match = status.match(
      new RegExp(`^${name}:\\s*(\\d+)\\s+(\\d+)\\s+(\\d+)\\s+(\\d+)\\s*$`, 'm'),
    );
    if (!match || match.slice(1).some((value) => Number(value) !== expected))
      fail('worker retained a different identity');
  }
  for (const name of ['CapInh', 'CapPrm', 'CapEff', 'CapAmb']) {
    const match = status.match(
      new RegExp(`^${name}:\\s*([0-9a-fA-F]+)\\s*$`, 'm'),
    );
    if (!match || !/^0+$/.test(match[1]!)) fail('worker retained capabilities');
  }
  if (!/^NoNewPrivs:\s*1\s*$/m.test(status))
    fail('no_new_privs is not established');
}

function trustedFile(
  path: string,
  executable: boolean,
  brokerUid: number,
  sudo = false,
): void {
  if (
    !isAbsolute(path) ||
    resolve(path) !== path ||
    realpathSync(path) !== path
  )
    fail('trusted paths must be canonical absolute paths');
  let current = path;
  let first = true;
  for (;;) {
    const st = lstatSync(current);
    if (
      (first ? !st.isFile() : !st.isDirectory()) ||
      (st.uid !== 0 && st.uid !== brokerUid) ||
      (st.mode & 0o022) !== 0 ||
      (first &&
        executable &&
        ((st.mode & 0o111) === 0 || (!sudo && (st.mode & 0o6000) !== 0)))
    )
      fail('trusted path is not protected');
    const parent = dirname(current);
    if (parent === current) break;
    current = parent;
    first = false;
  }
}

/** Fail before credential loading when provisioned paths or identities are unsafe. */
export function validateLinuxHandoffProvision(
  options: Omit<
    LinuxHandoffOptions,
    'brokerSocketPath' | 'job' | 'timeoutMs' | 'signal'
  >,
): void {
  const brokerUid = process.getuid?.();
  if (
    process.platform !== 'linux' ||
    brokerUid === undefined ||
    brokerUid === 0 ||
    options.workerUid === brokerUid ||
    ![options.workerUid, options.workerGid].every(
      (n) => Number.isSafeInteger(n) && n > 0 && n < 0xffffffff,
    )
  )
    fail('distinct unprivileged Linux identities are required');
  for (const [path, executable] of [
    [options.sudoPath, true],
    [options.runtimePath, true],
    [options.guardPath, true],
    [options.handoffEntryPath, false],
    [options.workerEntryPath, false],
  ] as const)
    trustedFile(path, executable, brokerUid, path === options.sudoPath);
  if (lstatSync(options.sudoPath).uid !== 0) fail('sudo must be root-owned');
  if (
    !isAbsolute(options.codeRoot) ||
    resolve(options.codeRoot) !== options.codeRoot ||
    realpathSync(options.codeRoot) !== options.codeRoot ||
    !lstatSync(options.codeRoot).isDirectory()
  )
    fail('invalid code root');
  for (const path of [options.handoffEntryPath, options.workerEntryPath]) {
    const rel = relative(options.codeRoot, path);
    if (!rel || rel === '..' || rel.startsWith('../') || isAbsolute(rel))
      fail('worker entries must be inside the protected code root');
  }
}

function verifySocket(path: string, brokerUid: number, group: number): void {
  if (
    !isAbsolute(path) ||
    resolve(path) !== path ||
    realpathSync(dirname(path)) !== dirname(path)
  )
    fail('invalid broker socket path');
  const dir = lstatSync(dirname(path));
  const socket = lstatSync(path);
  if (
    !dir.isDirectory() ||
    dir.uid !== brokerUid ||
    dir.gid !== group ||
    (dir.mode & 0o7777) !== 0o710 ||
    !socket.isSocket() ||
    socket.uid !== brokerUid ||
    socket.gid !== group ||
    (socket.mode & 0o7777) !== 0o620
  )
    fail('broker socket ownership or permissions are invalid');
}

/** Launch through a provisioned sudo policy; the worker gets no broker environment or credentials. */
export async function runLinuxHandoff(
  options: LinuxHandoffOptions,
): Promise<LinuxHandoffResult> {
  validateLinuxHandoffProvision(options);
  if (options.job?.attended !== true)
    fail('an explicitly attended job is required');
  if (
    !Number.isSafeInteger(options.timeoutMs) ||
    options.timeoutMs < 1 ||
    options.timeoutMs > 86400000 ||
    options.signal?.aborted
  )
    fail('invalid deadline or cancelled');
  const brokerUid = process.getuid!();
  verifySocket(options.brokerSocketPath, brokerUid, options.workerGid);
  const { sudoPath, handoffEntryPath, signal, ...rest } = options;
  const request: WireRequest = { ...rest, brokerUid };
  const frame = Buffer.from(`${JSON.stringify(request)}\n`);
  if (frame.length > MAX_FRAME) fail('job is too large');
  const child = spawn(
    sudoPath,
    [
      '-n',
      '-u',
      `#${options.workerUid}`,
      '-g',
      `#${options.workerGid}`,
      '--',
      options.guardPath,
      '--handoff-exec',
      options.runtimePath,
      handoffEntryPath,
    ],
    {
      cwd: '/',
      env: { PATH: '/usr/bin:/bin', LANG: 'C', LC_ALL: 'C' },
      stdio: ['pipe', 'pipe', 'pipe'],
      detached: true,
    },
  );
  let output = Buffer.alloc(0);
  let failed: string | undefined;
  let killTimer: NodeJS.Timeout | undefined;
  const cancel = () => {
    child.stdin.end();
    if (!killTimer)
      killTimer = setTimeout(() => {
        try {
          if (child.pid) process.kill(-child.pid, 'SIGKILL');
        } catch {}
      }, CLEANUP_MS);
  };
  signal?.addEventListener('abort', cancel, { once: true });
  if (signal?.aborted) cancel();
  let timedOut = false;
  const timer = setTimeout(() => {
    timedOut = true;
    cancel();
  }, options.timeoutMs + CLEANUP_MS);
  child.stdout.on('data', (chunk: Buffer) => {
    if (output.length + chunk.length > MAX_RESPONSE) {
      failed = 'response too large';
      cancel();
      return;
    }
    output = Buffer.concat([output, chunk]);
  });
  // Never relay untrusted worker or sudo diagnostics to the caller.
  child.stderr.resume();
  child.stdin.on('error', () => {});
  const { promise: exit, resolve: resolveExit } = Promise.withResolvers<{
    code: number | null;
    error: boolean;
  }>();
  let spawnError = false;
  child.on('error', () => {
    spawnError = true;
  });
  child.on('close', (code) => resolveExit({ code, error: spawnError }));
  if (!signal?.aborted) child.stdin.write(frame);
  try {
    const status = await exit;
    if (signal?.aborted) fail('cancelled');
    if (timedOut) fail('worker handoff timed out');
    if (failed || status.error || status.code !== 0)
      fail(failed ?? 'worker handoff failed');
    let value: unknown;
    try {
      value = JSON.parse(output.toString('utf8'));
    } catch {
      fail('invalid worker response');
    }
    if (
      !value ||
      typeof value !== 'object' ||
      !('termination' in value) ||
      !('result' in value)
    )
      fail('invalid worker response');
    return value as LinuxHandoffResult;
  } finally {
    clearTimeout(timer);
    clearTimeout(killTimer);
    signal?.removeEventListener('abort', cancel);
  }
}

async function readRequest(): Promise<WireRequest> {
  return await new Promise((done, reject) => {
    let data = Buffer.alloc(0);
    const onData = (chunk: Buffer) => {
      data = Buffer.concat([data, chunk]);
      if (data.length > MAX_FRAME) {
        cleanup();
        reject(new Error('frame too large'));
        return;
      }
      const end = data.indexOf(10);
      if (end < 0) return;
      cleanup();
      if (end !== data.length - 1) {
        reject(new Error('invalid frame'));
        return;
      }
      try {
        done(JSON.parse(data.subarray(0, end).toString('utf8')) as WireRequest);
      } catch {
        reject(new Error('invalid frame'));
      }
    };
    const onEnd = () => {
      cleanup();
      reject(new Error('disconnected'));
    };
    const cleanup = () => {
      process.stdin.off('data', onData);
      process.stdin.off('end', onEnd);
    };
    process.stdin.on('data', onData);
    process.stdin.once('end', onEnd);
  });
}

async function workerMain(): Promise<void> {
  const controller = new AbortController();
  const cancel = () => controller.abort();
  process.stdin.once('end', cancel);
  process.once('SIGTERM', cancel);
  process.once('SIGINT', cancel);
  const request = await readRequest();
  if (controller.signal.aborted) fail('cancelled');
  assertLinuxHandoffIdentity(
    request.brokerUid,
    request.workerUid,
    request.workerGid,
    {
      uid: process.getuid?.(),
      gid: process.getgid?.(),
      groups: process.getgroups?.(),
    },
  );
  assertLinuxHandoffProcessStatus(
    readFileSync('/proc/self/status', 'utf8'),
    request.workerUid,
    request.workerGid,
  );
  verifySocket(request.brokerSocketPath, request.brokerUid, request.workerGid);
  const job = {
    ...request.job,
    socketPath: LINUX_WORKER_GUEST_PATHS.brokerSocket,
  };
  const serialized = JSON.stringify(job);
  if (Buffer.byteLength(serialized) > BROKER_ENTRY_MAX_JOB_BYTES)
    fail('job too large');
  const dir = mkdtempSync(join(tmpdir(), 'insights-linux-job-'));
  try {
    writeFileSync(join(dir, BROKER_ENTRY_JOB_FILE), serialized, {
      flag: 'wx',
      mode: 0o600,
    });
    const handle = await startLinuxWorkerSandbox({
      guardPath: request.guardPath,
      jobDir: dir,
      brokerSocketPath: request.brokerSocketPath,
      runtimePath: request.runtimePath,
      codeRoot: request.codeRoot,
      entryPath: request.workerEntryPath,
      timeoutMs: request.timeoutMs,
      signal: controller.signal,
    });
    try {
      await handle.ready;
    } catch {
      handle.cancel();
      await handle.exited;
      fail('sandbox was not established');
    }
    const termination = await handle.exited;
    let result: unknown = null;
    if (
      termination.code === 0 &&
      !termination.cancelled &&
      !termination.timedOut &&
      !termination.error
    ) {
      const fd = openSync(
        join(dir, BROKER_ENTRY_RESULT_FILE),
        constants.O_RDONLY | constants.O_NOFOLLOW | constants.O_NONBLOCK,
      );
      try {
        const st = fstatSync(fd);
        if (!st.isFile() || st.size > BROKER_ENTRY_MAX_RESULT_BYTES)
          fail('invalid result');
        const bytes = Buffer.allocUnsafe(BROKER_ENTRY_MAX_RESULT_BYTES + 1);
        let length = 0;
        while (length < bytes.length) {
          const count = readSync(
            fd,
            bytes,
            length,
            bytes.length - length,
            null,
          );
          if (count === 0) break;
          length += count;
        }
        if (length > BROKER_ENTRY_MAX_RESULT_BYTES) fail('invalid result');
        result = JSON.parse(bytes.subarray(0, length).toString('utf8'));
      } finally {
        closeSync(fd);
      }
    }
    // Captured diagnostics may contain worker-controlled material; discard them.
    process.stdout.write(
      JSON.stringify({
        termination: {
          ...termination,
          stdout: '',
          stderr: '',
          error: termination.error === null ? null : 'guard failure',
        },
        result,
      }),
    );
  } finally {
    process.stdin.off('end', cancel);
    process.stdin.pause();
    process.off('SIGTERM', cancel);
    process.off('SIGINT', cancel);
    rmSync(dir, { recursive: true, force: true });
  }
}

if (import.meta.main && process.argv[2] === '--linux-handoff-worker') {
  try {
    await workerMain();
  } catch {
    process.stdin.destroy();
    process.exitCode = 1;
  }
}
