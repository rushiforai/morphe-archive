// Read-only Git access for evidence snapshots and diffs. All invocations use
// argument arrays with shell:false, never interpolate paths into a shell
// string, and never fetch: GIT_NO_LAZY_FETCH is always set, matching the
// repository's freshness/discovery conventions. Shallow or missing objects
// fail with explicit errors — no silent substitution.
//
// Revisions must resolve to actual commit objects (tree, blob and tag object
// IDs are rejected) and path lookups must resolve to regular file entries
// (symlinks, gitlinks and directories are rejected). Replacement objects are
// disabled so refs/replace/ can never substitute different content, and
// inherited Git environment/config cannot redirect reads, spawn helper
// processes, or alter diff output.

import { spawnSync } from 'node:child_process';
import { devNull } from 'node:os';

export interface GitReadOptions {
  repositoryRoot: string;
}

/**
 * Inherited Git environment is stripped (GIT_DIR, GIT_WORK_TREE,
 * GIT_OBJECT_DIRECTORY, GIT_CONFIG_* and friends could redirect reads away
 * from the pinned repository), then the read-only, no-replace, no-fetch,
 * no-prompt environment is set explicitly.
 */
export function gitEnvironment(): NodeJS.ProcessEnv {
  const env: NodeJS.ProcessEnv = {};
  for (const [key, value] of Object.entries(process.env)) {
    if (value !== undefined && !key.startsWith('GIT_')) env[key] = value;
  }
  env.GIT_NO_LAZY_FETCH = '1';
  env.GIT_NO_REPLACE_OBJECTS = '1';
  env.GIT_TERMINAL_PROMPT = '0';
  env.GIT_OPTIONAL_LOCKS = '0';
  env.GIT_CONFIG_NOSYSTEM = '1';
  env.GIT_CONFIG_GLOBAL = process.platform === 'win32' ? 'NUL' : devNull;
  return env;
}

/**
 * Wrapper flags and config pins applied to every invocation: no pager, no
 * replace-object substitution, and repo-local config that could spawn helper
 * processes (fsmonitor) or change diff semantics (submodule summaries) is
 * pinned to inert values.
 */
const SAFE_PREFIX = [
  '--no-pager',
  '--no-replace-objects',
  '-c',
  'core.fsmonitor=false',
  '-c',
  'core.untrackedcache=false',
  '-c',
  'diff.submodule=short',
  '-c',
  'diff.ignoreSubmodules=none',
] as const;

function runGit(
  root: string,
  args: string[],
  maxBuffer = 64 * 1024 * 1024,
): { ok: boolean; status: number | null; stdout: Buffer; stderr: string } {
  const result = spawnSync('git', [...SAFE_PREFIX, ...args], {
    cwd: root,
    shell: false,
    env: gitEnvironment(),
    maxBuffer,
  });
  return {
    ok: result.status === 0 && !result.error,
    status: result.status,
    stdout: result.stdout ?? Buffer.alloc(0),
    stderr: (result.stderr ?? Buffer.alloc(0)).toString('utf8').trim(),
  };
}

/** True only when revision resolves to an actual commit object. */
function isCommitObject(root: string, revision: string): boolean {
  const type = runGit(root, ['cat-file', '-t', revision]);
  return type.ok && type.stdout.toString('utf8').trim() === 'commit';
}

function assertCommitObject(root: string, revision: string): void {
  if (!isCommitObject(root, revision)) {
    throw new Error(`revision is not a commit object: ${revision}`);
  }
}

/** Tree entry lookup by literal path; never treats the path as a glob. */
function treeEntryAt(
  root: string,
  revision: string,
  path: string,
): { mode: string; type: string } | null {
  const result = runGit(root, [
    'ls-tree',
    '-z',
    '--full-tree',
    revision,
    '--',
    // `(top)` + `--full-tree` make the pathspec and printed path
    // tree-root-relative: `git ls-tree` resolves bare pathspecs and prints
    // entries relative to the process cwd, so a helper running from a
    // subdirectory (the review workspace) would otherwise match nothing and
    // misreport an existing blob as missing.
    `:(top,literal)${path}`,
  ]);
  if (!result.ok)
    throw new Error(
      `tree lookup failed for ${revision}:${path}: ${result.stderr}`,
    );
  for (const record of result.stdout.toString('utf8').split('\0')) {
    if (record.length === 0) continue;
    const tab = record.indexOf('\t');
    if (tab < 0) continue;
    const name = record.slice(tab + 1);
    if (name !== path) continue;
    const [mode, type] = record.slice(0, tab).split(' ');
    if (mode === undefined || type === undefined) return null;
    return { mode, type };
  }
  return null;
}

/** Only regular file entries (100644/100755); symlinks are 120000. */
function isRegularFileEntry(entry: { mode: string; type: string }): boolean {
  return (
    entry.type === 'blob' &&
    (entry.mode === '100644' || entry.mode === '100755')
  );
}

/** Full 40-hex commit validation; branch names, tags, HEAD and short SHAs are rejected. */
export function assertFullCommit(revision: string): string {
  if (!/^[0-9a-f]{40}$/.test(revision)) {
    throw new Error(`revision must be a full 40-hex commit SHA: ${revision}`);
  }
  return revision;
}

export function commitExists(root: string, revision: string): boolean {
  assertFullCommit(revision);
  return isCommitObject(root, revision);
}

export function assertBranchName(ref: unknown): string {
  if (typeof ref !== 'string' || ref.length === 0 || ref.length > 255)
    throw new Error(
      `branch name must be a bounded non-empty string: ${String(ref)}`,
    );
  const name = ref.startsWith('refs/heads/')
    ? ref.slice('refs/heads/'.length)
    : ref;
  for (const character of name) {
    const codePoint = character.codePointAt(0);
    if (
      codePoint === undefined ||
      codePoint <= 0x20 ||
      codePoint === 0x7f ||
      '~^:?*[]\\'.includes(character)
    )
      throw new Error(`branch name is not a safe Git ref: ${ref}`);
  }
  if (
    name.length === 0 ||
    name === '@' ||
    name.startsWith('-') ||
    name.startsWith('/') ||
    name.endsWith('/') ||
    name.endsWith('.') ||
    name.endsWith('.lock') ||
    name.includes('..') ||
    name.includes('@{') ||
    name.includes('//')
  )
    throw new Error(`branch name is not a safe Git ref: ${ref}`);
  return name;
}

/**
 * Resolve an exact local branch head to a full commit SHA. Only
 * `refs/heads/<branch>` is consulted: short SHAs, tags, remote-tracking refs
 * and `HEAD` never resolve. The lookup is read-only and never fetches.
 */
export function resolveBranch(root: string, ref: string): string {
  const branch = assertBranchName(ref);
  const result = runGit(root, [
    'rev-parse',
    '--verify',
    `refs/heads/${branch}^{commit}`,
  ]);
  const revision = result.stdout.toString('utf8').trim();
  if (
    !result.ok ||
    !/^[0-9a-f]{40}$/.test(revision) ||
    !isCommitObject(root, revision)
  )
    throw new Error(
      `branch does not resolve to a commit: ${ref}${result.stderr ? `: ${result.stderr}` : ''}`,
    );
  return revision;
}

/**
 * True only when `ancestor` is reachable from `descendant`. Both must be
 * existing commit objects. A shallow repository is rejected rather than
 * reporting a possibly false negative from truncated history.
 */
export function isAncestor(
  root: string,
  ancestor: string,
  descendant: string,
): boolean {
  assertFullCommit(ancestor);
  assertFullCommit(descendant);
  assertCommitObject(root, ancestor);
  assertCommitObject(root, descendant);
  if (isShallow(root))
    throw new Error('cannot verify ancestry in a shallow repository');
  const result = runGit(root, [
    'merge-base',
    '--is-ancestor',
    ancestor,
    descendant,
  ]);
  if (result.status === 0) return true;
  if (result.status === 1) return false;
  throw new Error(
    `git merge-base --is-ancestor failed (${ancestor}..${descendant}): ${result.stderr}`,
  );
}

export function isShallow(root: string): boolean {
  const probe = runGit(root, ['rev-parse', '--is-shallow-repository']);
  return probe.ok && probe.stdout.toString('utf8').trim() === 'true';
}

/**
 * Reads the exact bytes of a file at a pinned commit. Missing blobs throw;
 * callers must not treat absence as empty content.
 */
export function readBlobAt(
  root: string,
  revision: string,
  path: string,
): Buffer {
  return readBlob(root, revision, path);
}

/** Read a pinned regular blob without buffering more than the supplied limit. */
export function readBlobAtBounded(
  root: string,
  revision: string,
  path: string,
  maxBytes: number,
): Buffer {
  if (!Number.isSafeInteger(maxBytes) || maxBytes < 0)
    throw new Error('invalid blob byte limit');
  return readBlob(root, revision, path, maxBytes);
}

function readBlob(
  root: string,
  revision: string,
  path: string,
  maxBytes?: number,
): Buffer {
  assertFullCommit(revision);
  if (path.includes('..') || path.startsWith('/')) {
    throw new Error(`unsafe path rejected: ${path}`);
  }
  assertCommitObject(root, revision);
  const entry = treeEntryAt(root, revision, path);
  if (!entry) {
    throw new Error(`missing object ${revision}:${path}`);
  }
  if (!isRegularFileEntry(entry)) {
    throw new Error(
      `entry is not a regular file: ${revision}:${path} (${entry.mode} ${entry.type})`,
    );
  }
  let expectedLength: number | undefined;
  if (maxBytes !== undefined) {
    const size = runGit(root, ['cat-file', '-s', `${revision}:${path}`]);
    const text = size.stdout.toString('utf8').trim();
    if (!size.ok || !/^(0|[1-9]\d*)$/.test(text))
      throw new Error(`blob size lookup failed for ${revision}:${path}`);
    const length = Number(text);
    if (!Number.isSafeInteger(length) || length > maxBytes)
      throw new Error(`blob exceeds byte limit: ${revision}:${path}`);
    expectedLength = length;
  }
  const result = runGit(
    root,
    ['cat-file', 'blob', `${revision}:${path}`],
    maxBytes === undefined ? undefined : Math.max(1, maxBytes),
  );
  if (!result.ok) {
    throw new Error(
      maxBytes === undefined
        ? `missing object ${revision}:${path}: ${result.stderr}`
        : `blob read failed for ${revision}:${path}: ${result.stderr}`,
    );
  }
  if (
    expectedLength !== undefined &&
    result.stdout.byteLength !== expectedLength
  ) {
    throw new Error(`incomplete blob read for ${revision}:${path}`);
  }
  return result.stdout;
}

export function blobExistsAt(
  root: string,
  revision: string,
  path: string,
): boolean {
  assertFullCommit(revision);
  if (path.includes('..') || path.startsWith('/')) return false;
  if (!isCommitObject(root, revision)) return false;
  const entry = treeEntryAt(root, revision, path);
  return entry !== null && isRegularFileEntry(entry);
}

export interface DiffPathChange {
  path: string;
  change: 'added' | 'modified' | 'deleted';
}

/** Name-status diff between two full commits under a path prefix (default all). */
export function diffPaths(
  root: string,
  base: string,
  head: string,
  pathPrefix?: string,
): DiffPathChange[] {
  assertFullCommit(base);
  assertFullCommit(head);
  assertCommitObject(root, base);
  assertCommitObject(root, head);
  const args = [
    'diff',
    '--name-status',
    '--no-renames',
    '--ignore-submodules=none',
    '-z',
    base,
    head,
    '--',
  ];
  if (pathPrefix) args.push(pathPrefix);
  const result = runGit(root, args);
  if (!result.ok) {
    throw new Error(`git diff failed (${base}..${head}): ${result.stderr}`);
  }
  const parts = result.stdout.toString('utf8').split('\0');
  const changes: DiffPathChange[] = [];
  for (let i = 0; i + 1 < parts.length; i += 2) {
    const status = parts[i]!;
    const path = parts[i + 1]!;
    if (status.length === 0 || path.length === 0) continue;
    const change = status.startsWith('A')
      ? 'added'
      : status.startsWith('D')
        ? 'deleted'
        : 'modified';
    changes.push({ path, change });
  }
  return changes;
}

/** Bounded unified diff text for one path between two commits. */
export function diffHunkForPath(
  root: string,
  base: string,
  head: string,
  path: string,
  maxBytes: number,
): { hunk: string; truncated: boolean } {
  assertFullCommit(base);
  assertFullCommit(head);
  assertCommitObject(root, base);
  assertCommitObject(root, head);
  const args = [
    'diff',
    '--no-renames',
    '--ignore-submodules=none',
    '--unified=3',
    '--no-textconv',
    '--no-ext-diff',
    '--no-prefix',
    base,
    head,
    '--',
    path,
  ];
  const result = runGit(root, args);
  if (!result.ok) {
    throw new Error(`git diff for ${path} failed: ${result.stderr}`);
  }
  let hunk = result.stdout.toString('utf8');
  let truncated = false;
  if (Buffer.byteLength(hunk, 'utf8') > maxBytes) {
    hunk = Buffer.from(hunk, 'utf8').subarray(0, maxBytes).toString('utf8');
    truncated = true;
  }
  return { hunk, truncated };
}
