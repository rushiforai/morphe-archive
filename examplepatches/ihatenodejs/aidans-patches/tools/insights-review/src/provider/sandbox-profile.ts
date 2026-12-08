// macOS Seatbelt (SBPL) profile builder for one restricted OMP worker
// process (plan 17 prerequisite).
//
// `buildWorkerSandboxProfile` renders the profile text a *verified*
// `/usr/bin/sandbox-exec` deployment applies to exactly one provider worker
// run. The profile is default-deny (`(deny default)`): every operation not
// explicitly allowed below is denied, including reads of the operator's home
// directory, `~/.ssh`-style credential paths, and any other user-sensitive
// location. Tests pin the denials with synthetic canaries (a fake `~/.ssh`
// tree, unrelated dotfiles), never with real user data.
//
// What the profile allows, and only this:
//
//   - process-exec of the one configured Bun binary. Bun is an interpreter:
//     the allowlist constrains *which binary executes*, not which bytes it
//     runs — the parent process owns the worker argv.
//   - file reads below the insights-review workspace root (worker sources and
//     the pinned `node_modules` SDK tree), below the operator's OMP
//     auth/home directory (the SDK must read provider auth state to reach a
//     model), below the per-job directory, the Bun binary itself, and fixed
//     system subtrees the loader and runtime need. `/System/Volumes/Data` is
//     deliberately excluded: it exposes the writable data volume, including
//     user homes (same rationale as `src/sandbox-probe.ts`).
//   - file writes below the per-job directory only, plus the `/dev/null`
//     device (non-persistent: discarded bytes, no state can change). Writes
//     into the workspace or the OMP home are structurally impossible:
//     validation refuses a jobDir that overlaps either read-only tree, and a
//     bunPath inside the writable jobDir (a writable interpreter is a
//     writable allowlist).
//   - outbound network for model transport. This is a deliberate residual:
//     the profile is NOT endpoint-restricted — see `limitations`.
//
// Fail closed at build time: the options object must carry exactly the four
// documented string keys; every path must be absolute (pass realpath-resolved
// paths — SBPL matches resolved paths, and macOS resolves `/tmp` to
// `/private/tmp`), free of traversal, NUL, backslash, and empty segments, and
// must not be the filesystem root (a `(subpath "/")` grant would void the
// read denials). Unknown or missing inputs throw; nothing here guesses,
// defaults, or normalizes on the caller's behalf. Case-insensitive volumes
// are covered by case-folded overlap checks, which may over-reject on
// case-sensitive volumes — over-rejection throws, never broadens.
//
// The returned profile string is inert. It grants nothing until a caller
// actually runs the worker under a verified sandbox-exec invocation, and that
// verification (the synthetic probe plus canary checks) must pass on the
// running macOS release before `OMP_EXECUTION_BLOCKED` is revisited.
// `sandbox-exec` is deprecated by Apple; a deployment-level boundary remains
// required before this is a production sandbox. This module renders text; it
// applies, verifies, and enables nothing.

import { isAbsolute, relative } from 'node:path';

import { assertSafeRootPath, isPlainObject } from '../paths';

/** Inputs of {@link buildWorkerSandboxProfile}. All paths absolute. */
export interface WorkerSandboxProfileOptions {
  /**
   * Per-job directory (job.json, result.json, worker temp files). The only
   * writable location in the profile.
   */
  jobDir: string;
  /**
   * The insights-review workspace root whose worker sources and pinned
   * `node_modules` SDK tree the Bun runtime must read. Reads below it are
   * granted read-only; pass the tightest directory that still covers the
   * worker entry point's import closure.
   */
  workspaceRoot: string;
  /**
   * The operator's OMP auth/home directory (provider auth storage). Granted
   * read-only so the pinned SDK can resolve credentials for model transport.
   */
  ompHomeDir: string;
  /**
   * Absolute Bun binary to exec. The only process-exec allowlist entry.
   * realpath-resolved preferred: seatbelt matches the resolved vnode, so a
   * symlinked bunPath grants the resolved target.
   */
  bunPath: string;
}

/** The rendered profile text plus the residuals an operator must read. */
export interface WorkerSandboxProfile {
  /** Complete SBPL profile: `(version 1)`, `(deny default)`, allow rules. */
  profile: string;
  /**
   * What the profile deliberately does not constrain. Not advisory flavor:
   * callers must surface these wherever the profile is reported or enabled.
   */
  limitations: string[];
}

/**
 * System subtrees the dynamic loader and the Bun runtime need before any
 * workspaced code loads. Same core set as the synthetic probe (`/usr/lib`,
 * `/System/Library`, `/bin`, `/usr/bin`), plus `/usr/share` (locale/zoneinfo
 * data) and `/private/etc` (resolver configuration for model transport).
 * Directories outside these, the workspace, the OMP home, and the job
 * directory stay denied.
 */
const SYSTEM_READ_SUBPATHS = [
  '/usr/lib',
  '/System/Library',
  '/bin',
  '/usr/bin',
  '/usr/share',
  '/private/etc',
] as const;

/** Character devices a runtime may open without touching persistent state. */
const SYSTEM_READ_DEVICES = [
  '/dev/null',
  '/dev/urandom',
  '/dev/random',
] as const;

/**
 * The only writable path that is not inside jobDir. Writing to `/dev/null`
 * discards every byte and changes no state; it cannot create, replace, or
 * remove anything.
 */
const WRITE_DEVICE = '/dev/null';

/**
 * Directory entries that must be stat-able but whose contents stay hidden.
 * `getaddrinfo` on macOS walks through `/var` (a symlink to `/private/var`) to
 * reach the mDNSResponder socket; without a read on the directory entry
 * itself every DNS lookup returns ENOTFOUND even though TCP egress works.
 * These are file-read literals only: they permit `stat`/traversal of the
 * directory inode, not listing or reading anything inside it.
 */
const SYSTEM_READ_DIRECTORY_ENTRIES = ['/var', '/private/var'] as const;

/** Exact options keys; anything else fails the build (no typo'd profiles). */
const EXPECTED_OPTION_KEYS = [
  'bunPath',
  'jobDir',
  'ompHomeDir',
  'workspaceRoot',
] as const;

/**
 * What the profile deliberately leaves unconstrained. One string per
 * residual; rendered verbatim into every result so reports, tests, and
 * operators cannot overstate the boundary.
 */
const WORKER_SANDBOX_LIMITATIONS: readonly string[] = [
  'Outbound network is not endpoint-restricted: (allow network-outbound) permits connections to any address and port, loopback and public internet alike — model transport, telemetry, and exfiltration are equally reachable. Endpoint control requires a deployment-level proxy; this profile provides none.',
  'mach/XPC services are not endpoint-restricted: (allow mach-lookup) lets the worker reach system daemons (DNS resolution and other services) whose behavior the profile does not constrain.',
  'The worker can read the operator OMP auth/home directory — that is required for provider auth — so a compromised worker could copy provider credentials to any reachable endpoint. Runs under this profile demand operator approval and reviewed or synthetic input.',
  "The process-exec allowlist admits only the configured Bun binary, but Bun is an interpreter: it executes whatever readable bytes it is given. The boundary limits the running code's filesystem and network effects, not which code runs; the parent process owns the worker argv.",
  'Writes are allowed below the job directory plus the /dev/null device (non-persistent: discarded bytes, no state change). Every other write fails closed, so callers must place TMPDIR inside the job directory and keep the spawn cwd under an allowed read tree.',
  'sandbox-exec is deprecated by Apple and this profile text is not a verified boundary: it must be re-verified with the synthetic sandbox probe and canary checks on the running macOS release, and real execution stays refused by OMP_EXECUTION_BLOCKED until then.',
  'The returned profile is inert SBPL text: it grants nothing until applied by a verified sandbox-exec invocation, and its guarantees hold only while the host seatbelt honors these rules.',
  'Reads are granted below whole directories: everything inside workspaceRoot and ompHomeDir is readable, including any unrelated files an operator keeps there. Pass the tightest directory that still covers the worker sources and the pinned node_modules.',
];

/**
 * Renders the SBPL profile for one worker run.
 *
 * Throws on any unknown or missing option key, on any non-string, empty,
 * non-absolute, traversal-bearing, NUL/backslash, empty-segment, or
 * filesystem-root path, when jobDir overlaps workspaceRoot or ompHomeDir
 * (a writable grant inside a read-only grant), and when bunPath sits inside
 * the writable jobDir.
 */
export function buildWorkerSandboxProfile(
  options: WorkerSandboxProfileOptions,
): WorkerSandboxProfile {
  requireExactOptionKeys(options);

  const jobDir = requireProfilePath(options.jobDir, 'jobDir');
  const workspaceRoot = requireProfilePath(
    options.workspaceRoot,
    'workspaceRoot',
  );
  const ompHomeDir = requireProfilePath(options.ompHomeDir, 'ompHomeDir');
  const bunPath = requireProfilePath(options.bunPath, 'bunPath');

  assertDisjoint(jobDir, workspaceRoot, 'jobDir', 'workspaceRoot');
  assertDisjoint(jobDir, ompHomeDir, 'jobDir', 'ompHomeDir');
  if (containsDirectory(jobDir, bunPath)) {
    throw new Error(
      `bunPath must not be inside the writable jobDir: ${bunPath} under ${jobDir}`,
    );
  }

  const readEntries = [
    ...SYSTEM_READ_SUBPATHS.map((path) => sbplSubpath(path)),
    ...SYSTEM_READ_DEVICES.map((path) => sbplLiteral(path)),
    ...SYSTEM_READ_DIRECTORY_ENTRIES.map((path) => sbplLiteral(path)),
    sbplLiteral('/'),
    sbplLiteral(bunPath),
    sbplSubpath(workspaceRoot),
    sbplSubpath(ompHomeDir),
    sbplSubpath(jobDir),
  ].join(' ');

  // The OMP SDK stores provider credentials AND its usage/session bookkeeping
  // in one SQLite database (`<ompHomeDir>/agent/agent.db`, plus `-wal`/`-shm`
  // sidecars). SQLite requires write access to open the database, so the
  // worker cannot run with it read-only. Allow writes to exactly those three
  // files — the SDK's own state, which also gives the operator real usage
  // accounting — and keep every other `~/.omp` path read-only.
  const ompAgentDb = (suffix: string): string =>
    sbplLiteral(`${ompHomeDir}/agent/agent.db${suffix}`);
  const ompDbWriteEntries = [
    ompAgentDb(''),
    ompAgentDb('-wal'),
    ompAgentDb('-shm'),
  ].join(' ');

  const profile = [
    '(version 1)',
    '(deny default)',
    `(allow process-exec ${sbplLiteral(bunPath)})`,
    '(allow sysctl-read)',
    '(allow mach-lookup)',
    '(allow system-socket)',
    '(allow network-outbound)',
    `(allow file-read* ${readEntries})`,
    `(allow file-write* ${sbplSubpath(jobDir)} ${sbplLiteral(WRITE_DEVICE)} ${ompDbWriteEntries})`,
  ].join('\n');

  return { profile, limitations: [...WORKER_SANDBOX_LIMITATIONS] };
}

/**
 * Rejects unknown and missing option keys outright: a typo'd key would
 * otherwise silently drop an allowance or a validation, and the profile
 * would fail closed at runtime with no build-time signal.
 */
function requireExactOptionKeys(options: unknown): void {
  if (!isPlainObject(options)) {
    throw new Error('sandbox profile options must be a plain object');
  }
  const present = Object.keys(options);
  const missing = EXPECTED_OPTION_KEYS.filter((key) => !(key in options));
  const unknown = present.filter(
    (key) => !EXPECTED_OPTION_KEYS.some((expected) => expected === key),
  );
  if (missing.length > 0 || unknown.length > 0) {
    throw new Error(
      'sandbox profile options must contain exactly ' +
        `${EXPECTED_OPTION_KEYS.join(', ')}` +
        (missing.length > 0 ? `; missing: ${missing.join(', ')}` : '') +
        (unknown.length > 0 ? `; unknown: ${unknown.join(', ')}` : ''),
    );
  }
}

/**
 * Validates one absolute profile path: the shared root-path grammar
 * (`assertSafeRootPath`: non-empty, no NUL/backslash/traversal/empty
 * segments), then absoluteness and not-the-filesystem-root. The root check
 * is an explicit invariant guard of this module's contract (a
 * `(subpath "/")` grant would void the read denials) and does not rely on
 * `assertSafeRootPath`'s incidental grammar to keep rejecting it.
 * Existence is deliberately not checked — building the profile is pure;
 * wrong paths fail closed at spawn time instead.
 */
function requireProfilePath(value: unknown, label: string): string {
  const path = assertSafeRootPath(value, label);
  if (!isAbsolute(path)) {
    throw new Error(`${label} must be an absolute path: ${String(value)}`);
  }
  if (path === '/') {
    throw new Error(
      `${label} must not be the filesystem root: a (subpath "/") grant would void the read denials`,
    );
  }
  return path;
}

/**
 * Case-folded containment test: `descendant` equals or lives below
 * `ancestor`. macOS default volumes are case-insensitive, so the comparison
 * folds case; on a case-sensitive volume this can over-reject distinct
 * paths that collide when folded — over-rejection throws (fail closed), it
 * never broadens a grant.
 */
function containsDirectory(ancestor: string, descendant: string): boolean {
  const rel = relative(ancestor.toLowerCase(), descendant.toLowerCase());
  return (
    rel === '' || (rel !== '..' && !rel.startsWith('../') && !isAbsolute(rel))
  );
}

/** Throws when either directory path equals or contains the other. */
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

/** One SBPL quoted path string; backslash and double-quote escaped. */
function sbplQuoted(path: string): string {
  return `"${path.replace(/\\/g, '\\\\').replace(/"/g, '\\"')}"`;
}

/** One SBPL `(literal "…")` element; exactly this path matches. */
function sbplLiteral(path: string): string {
  return `(literal ${sbplQuoted(path)})`;
}

/** One SBPL `(subpath "…")` element; everything below the path matches. */
function sbplSubpath(path: string): string {
  return `(subpath ${sbplQuoted(path)})`;
}
