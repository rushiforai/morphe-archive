// Bounded evidence packet builder (plan 06).
//
// The builder reads only the immutable inputs listed on the task. Any input
// carrying a pinned revision is read as exact blob bytes at that full commit;
// revision-null inputs are read from the dataset worktree (repository-relative
// `insights/...` paths are normalized to dataset-relative) and their bytes are
// hashed. Everything included in the packet is treated as untrusted data: the
// builder never interprets evidence text as instructions and never writes to
// the dataset.
//
// Caps are enforced honestly. A truncated or omitted input is recorded both on
// the entry (`truncated`) and in `limitations`; nothing is silently dropped.

import { createHash } from 'node:crypto';
import { lstatSync, readFileSync, realpathSync } from 'node:fs';
import type { Stats } from 'node:fs';
import { dirname, isAbsolute, join, relative, resolve, sep } from 'node:path';
import { readBlobAt } from './git';
import type {
  DiffEntry,
  EvidenceIndexEntry,
  EvidencePacket,
  PlannedTask,
  ReviewConfig,
  SourceSnapshot,
  TaskInput,
} from './types';

/** Packet caps (bytes unless stated otherwise). Documented in plan 06. */
export type PacketCaps = EvidencePacket['caps'];

/** Default packet caps (bytes unless stated otherwise). Documented in plan 06. */
const CAPS: PacketCaps = {
  maxTotalBytes: 262_144,
  maxSnapshotsPerPacket: 12,
  maxDiffEntriesPerPacket: 40,
  maxBytesPerSnapshot: 16_384,
};

/**
 * A content-aware slice of one task input. Line numbers are 1-based and
 * inclusive; the emitted snapshot contains exactly those lines of the pinned
 * blob (or dataset bytes), including their trailing newlines.
 */
export interface SliceRequest {
  path: string;
  revision: string | null;
  startLine: number;
  endLine: number;
}

/** Per-call overrides for the bounded evidence packet caps. */
export interface BuildEvidenceOptions {
  slices?: readonly SliceRequest[];
  caps?: Partial<PacketCaps>;
}

const FULL_COMMIT = /^[0-9a-f]{40}$/;
const SHA256_HEX = /^[0-9a-f]{64}$/;

function sha256(bytes: string | Buffer): string {
  return createHash('sha256').update(bytes).digest('hex');
}

function positiveInteger(value: unknown, label: string): number {
  if (typeof value !== 'number' || !Number.isInteger(value) || value < 0) {
    throw new Error(
      `${label} must be a non-negative integer, got ${String(value)}`,
    );
  }
  return value;
}

function resolveCaps(overrides: Partial<PacketCaps> | undefined): PacketCaps {
  if (overrides === undefined) return { ...CAPS };
  const resolved: PacketCaps = { ...CAPS };
  for (const [key, value] of Object.entries(overrides)) {
    if (!Object.hasOwn(CAPS, key)) {
      throw new Error(`unknown evidence packet cap: ${key}`);
    }
    resolved[key as keyof PacketCaps] = positiveInteger(
      value,
      `evidence packet cap ${key}`,
    );
  }
  return resolved;
}

/**
 * Returns exactly the requested 1-based inclusive lines of `bytes`, keeping
 * their trailing newlines. A final line without a trailing newline is
 * returned without adding one. Ranges beyond the file are rejected.
 */
export function sliceLines(
  bytes: Buffer,
  startLine: number,
  endLine: number,
): Buffer {
  if (
    !Number.isInteger(startLine) ||
    !Number.isInteger(endLine) ||
    startLine < 1 ||
    endLine < startLine
  ) {
    throw new RangeError(
      `invalid line range ${String(startLine)}-${String(endLine)}`,
    );
  }
  if (bytes.length === 0) {
    throw new RangeError(
      `line range ${startLine}-${endLine} exceeds an empty file`,
    );
  }
  const starts: number[] = [0];
  for (let index = 0; index < bytes.length; index += 1) {
    if (bytes[index] === 0x0a && index + 1 < bytes.length) {
      starts.push(index + 1);
    }
  }
  if (startLine > starts.length) {
    throw new RangeError(
      `line range ${startLine}-${endLine} exceeds ${starts.length} line(s)`,
    );
  }
  if (endLine > starts.length) {
    throw new RangeError(
      `line range ${startLine}-${endLine} exceeds ${starts.length} line(s)`,
    );
  }
  const start = starts[startLine - 1]!;
  const end = endLine < starts.length ? starts[endLine]! : bytes.length;
  return bytes.subarray(start, end);
}

/** Stable JSON for digests (insertion order is not evidence identity). */
function canonicalValue(value: unknown): unknown {
  if (Array.isArray(value)) return value.map(canonicalValue);
  if (value !== null && typeof value === 'object') {
    const record = value as Record<string, unknown>;
    const out: Record<string, unknown> = {};
    for (const key of Object.keys(record).sort()) {
      if (record[key] !== undefined) out[key] = canonicalValue(record[key]);
    }
    return out;
  }
  return value;
}

function canonicalJson(value: unknown): string {
  return JSON.stringify(canonicalValue(value));
}

/** Reject absolute paths, backslash paths, empty segments, and traversal. */
function assertSafeRelativePath(path: string): void {
  if (typeof path !== 'string' || path.length === 0) {
    throw new Error('evidence path must be a non-empty string');
  }
  if (isAbsolute(path) || path.includes('\\')) {
    throw new Error(`unsafe evidence path rejected: ${path}`);
  }
  if (
    path.split('/').some((part) => part === '' || part === '.' || part === '..')
  ) {
    throw new Error(`unsafe evidence path rejected (traversal): ${path}`);
  }
}

const INSIGHTS_SEGMENT = 'insights/';
const REGISTRY_INPUT_NAMES = [
  'providers.json',
  'implementations.json',
  'taxonomy.json',
] as const;

/**
 * Maps a repository-relative or dataset-relative worktree path to a
 * dataset-relative path. `repositoryRoot` is the parent of `datasetPath`, and
 * the dataset is checked in at `<repositoryRoot>/insights`, so exactly one
 * leading `insights/` segment is stripped. Traversal, absolute paths, and
 * backslash paths are rejected by `assertSafeRelativePath` before stripping.
 */
function datasetRelativePath(path: string): string {
  assertSafeRelativePath(path);
  return path.startsWith(INSIGHTS_SEGMENT)
    ? path.slice(INSIGHTS_SEGMENT.length)
    : path;
}

/** Validates the pinned revision and returns it; never substitutes a mutable ref. */
function pinnedRevision(input: TaskInput): string {
  if (!input.revision || !FULL_COMMIT.test(input.revision)) {
    throw new Error(
      `evidence input ${input.path} requires a full 40-hex pinned revision, got ${String(input.revision)}`,
    );
  }
  return input.revision;
}

/** Reads one dataset file, refusing symlinked path segments and escapes. */
function readDatasetBytes(datasetPath: string, path: string): Buffer {
  assertSafeRelativePath(path);
  const root = resolve(datasetPath);
  let current = root;
  for (const part of path.split('/')) {
    current = join(current, part);
    let stat: Stats;
    try {
      stat = lstatSync(current);
    } catch {
      throw new Error(`dataset evidence file missing: ${path}`);
    }
    if (stat.isSymbolicLink()) {
      throw new Error(`dataset evidence path traverses a symlink: ${path}`);
    }
  }
  const rel = relative(root, current);
  if (rel === '..' || rel.startsWith(`..${sep}`) || isAbsolute(rel)) {
    throw new Error(`dataset evidence path escapes the dataset: ${path}`);
  }
  return readFileSync(current);
}

/**
 * Reads one artifact evidence document under the operator-configured directory,
 * refusing symlinked segments and escapes exactly like dataset reads. Raw
 * artifacts never enter this path; only the deterministic evidence JSON does.
 */
function readArtifactEvidence(rootPath: string, path: string): Buffer {
  assertSafeRelativePath(path);
  // Identity is the canonical root: macOS `/tmp` is itself a symlink, so
  // requiring a symlink-free path here would reject legitimate temp dirs.
  // Descendants are still checked below, which is where an escape would occur.
  let root: string;
  try {
    root = realpathSync(rootPath);
  } catch (error) {
    const code = (error as NodeJS.ErrnoException).code;
    throw new Error(
      code === 'ENOENT'
        ? `artifact evidence directory missing: ${rootPath}`
        : `artifact evidence directory is unreadable: ${rootPath}`,
    );
  }
  let current = root;
  for (const part of path.split('/')) {
    current = join(current, part);
    let stat: Stats;
    try {
      stat = lstatSync(current);
    } catch {
      throw new Error(`artifact evidence file missing: ${path}`);
    }
    if (stat.isSymbolicLink()) {
      throw new Error(`artifact evidence path traverses a symlink: ${path}`);
    }
  }
  const rel = relative(root, current);
  if (rel === '..' || rel.startsWith(`..${sep}`) || isAbsolute(rel)) {
    throw new Error(`artifact evidence path escapes its directory: ${path}`);
  }
  return readFileSync(current);
}

/** Collect implementation IDs cited by prior accepted documents, recursively. */
function collectImplementationIds(value: unknown, out: Set<string>): void {
  if (Array.isArray(value)) {
    for (const item of value) collectImplementationIds(item, out);
    return;
  }
  if (value === null || typeof value !== 'object') return;
  const record = value as Record<string, unknown>;
  for (const [key, item] of Object.entries(record)) {
    if (key === 'implementationId' && typeof item === 'string') out.add(item);
    else if (key === 'implementationIds' && Array.isArray(item)) {
      for (const id of item) if (typeof id === 'string') out.add(id);
    } else collectImplementationIds(item, out);
  }
}

function stringField(value: unknown, field: string): string | null {
  if (value === null || typeof value !== 'object') return null;
  const record = value as Record<string, unknown>;
  const fieldValue = record[field];
  return typeof fieldValue === 'string' ? fieldValue : null;
}

function arrayField(input: unknown, field: string): unknown[] | null {
  if (input === null || typeof input !== 'object') return null;
  const record = input as Record<string, unknown>;
  const value = record[field];
  return Array.isArray(value) ? value : null;
}

/**
 * Validates slice requests against the task inputs and groups them by the
 * input they extend. A slice must name a listed snapshot input at exactly the
 * same pinned revision (or the same null worktree revision); identical ranges
 * are deduplicated while caller order is preserved.
 */
function groupSlices(
  task: PlannedTask,
  slices: readonly SliceRequest[] | undefined,
): Map<string, SliceRequest[]> {
  const grouped = new Map<string, SliceRequest[]>();
  if (slices === undefined) return grouped;
  const seen = new Set<string>();
  for (const slice of slices) {
    assertSafeRelativePath(slice.path);
    if (slice.revision !== null && !FULL_COMMIT.test(slice.revision)) {
      throw new Error(
        `evidence slice ${slice.path} requires a full 40-hex revision or null, got ${String(slice.revision)}`,
      );
    }
    if (
      !Number.isInteger(slice.startLine) ||
      !Number.isInteger(slice.endLine) ||
      slice.startLine < 1 ||
      slice.endLine < slice.startLine
    ) {
      throw new Error(
        `evidence slice ${slice.path} has an invalid line range ${String(slice.startLine)}-${String(slice.endLine)}`,
      );
    }
    const snapshotInputs = task.inputs.filter(
      (input) =>
        input.path === slice.path &&
        input.revision === slice.revision &&
        (input.kind === 'docs-snapshot' || input.kind === 'source-snapshot'),
    );
    if (snapshotInputs.length === 0) {
      throw new Error(
        `evidence slice path is not a snapshot input of the task: ${slice.path}`,
      );
    }
    const key = `${slice.path}\u0000${slice.revision ?? ''}`;
    const identity = `${key}\u0000${slice.startLine}\u0000${slice.endLine}`;
    if (seen.has(identity)) continue;
    seen.add(identity);
    const entry: SliceRequest = {
      path: slice.path,
      revision: slice.revision,
      startLine: slice.startLine,
      endLine: slice.endLine,
    };
    const existing = grouped.get(key);
    if (existing === undefined) grouped.set(key, [entry]);
    else existing.push(entry);
  }
  return grouped;
}

function digestInput(input: TaskInput, bytes: Buffer): string {
  const digest = sha256(bytes);
  if (!SHA256_HEX.test(input.sha256)) {
    throw new Error(
      `evidence input ${input.path} has an invalid sha256: ${input.sha256}`,
    );
  }
  if (digest !== input.sha256) {
    throw new Error(
      `evidence digest mismatch for ${input.path}: task claims ${input.sha256}, bytes hash to ${digest}`,
    );
  }
  return digest;
}

/**
 * Builds one bounded evidence packet for a planned task.
 *
 * Sources:
 * - any input with a pinned revision: exact blob bytes via `git cat-file` at
 *   that commit, regardless of kind.
 * - revision-null `prior-accepted` / `docs-snapshot` / `registry-subset`:
 *   dataset worktree bytes, after normalizing a single leading `insights/`.
 * - `registry-subset` input bytes are the authoritative registry subset
 *   content when present; direct registry file reads are a fallback.
 * - metadata: `<repo>/patches-list.json` filtered to the task package.
 * - registry: providers/implementations/taxonomy filtered to implementations
 *   cited by the prior accepted documents (all when none are cited).
 *
 * Slice requests replace the matching snapshot inputs with exact line ranges
 * from the same pinned bytes. A sliced snapshot is never truncated: its index
 * entry records the range and the digest of the sliced bytes, while unsliced
 * inputs keep the exact/prefix behavior. Whole-file digest verification is
 * fail-closed for unsliced inputs only; slices are verified by recomputing the
 * requested range from the immutable bytes.
 *
 * The Git repository root is the parent of `config.datasetPath`, matching the
 * repository layout (`<repo>/insights`). No network access, no fetch.
 */
export async function buildEvidencePacket(
  task: PlannedTask,
  config: ReviewConfig,
  options: BuildEvidenceOptions = {},
): Promise<EvidencePacket> {
  const datasetPath = resolve(config.datasetPath);
  const repositoryRoot = dirname(datasetPath);
  const priorPackagePrefix = `apps/${task.identity.packageName}/`;
  const caps = resolveCaps(options.caps);
  const slicesByInput = groupSlices(task, options.slices);
  const limitations: string[] = [];
  const evidenceIndex: EvidenceIndexEntry[] = [];
  const sourceSnapshots: SourceSnapshot[] = [];
  const selectedDiff: DiffEntry[] = [];
  const priorDocuments: unknown[] = [];
  let totalBytes = 0;
  let seq = 0;
  let omittedSnapshots = 0;

  const nextId = (): string => `ev-${String(++seq).padStart(3, '0')}`;

  const remainingBytes = (): number => caps.maxTotalBytes - totalBytes;

  // Registry bytes carried by `registry-subset` inputs, keyed by file name.
  // They are the authoritative bytes when present; direct dataset reads are
  // only a compatibility fallback for tasks that do not list them.
  const registryInputs = new Map<string, { bytes: Buffer; input: TaskInput }>();

  for (const input of task.inputs) {
    // Base documents exist only so apply can verify what a reviewed delta was
    // based on; they are identity inputs, never packet evidence.
    if (input.kind === 'prior-document') continue;
    assertSafeRelativePath(input.path);
    const datasetRelative = datasetRelativePath(input.path);
    // A pinned revision is read from Git history regardless of kind; only a
    // null revision reads the dataset worktree. Artifact evidence lives in the
    // operator-configured directory and is never Git content.
    const revision = input.revision === null ? null : pinnedRevision(input);
    const isArtifactEvidence = input.kind === 'artifact-evidence';
    if (isArtifactEvidence && revision !== null) {
      throw new Error(
        `artifact evidence ${input.path} must not claim a Git revision`,
      );
    }
    if (isArtifactEvidence && config.artifacts == null) {
      throw new Error(
        `artifact evidence ${input.path} has no configured evidence directory`,
      );
    }
    const bytes = isArtifactEvidence
      ? readArtifactEvidence(config.artifacts!.evidencePath, input.path)
      : revision === null
        ? readDatasetBytes(datasetPath, datasetRelative)
        : readBlobAt(repositoryRoot, revision, input.path);
    // Index paths identify the bytes they describe: repository-relative when
    // pinned, dataset-relative when read from the worktree, and the evidence
    // document's own relative path under the configured directory.
    const indexPath = isArtifactEvidence
      ? input.path
      : revision === null
        ? datasetRelative
        : input.path;
    const inputSlices =
      input.kind === 'docs-snapshot' || input.kind === 'source-snapshot'
        ? slicesByInput.get(`${input.path}\u0000${input.revision ?? ''}`)
        : undefined;

    if (input.kind === 'source-snapshot' && revision === null) {
      throw new Error(
        `source snapshot ${input.path} requires a full 40-hex pinned revision, got null`,
      );
    }

    if (inputSlices !== undefined) {
      const sliced = inputSlices.map((slice) => {
        try {
          return {
            slice,
            bytes: sliceLines(bytes, slice.startLine, slice.endLine),
          };
        } catch (error) {
          throw new Error(
            `evidence slice ${input.path}:${slice.startLine}-${slice.endLine} is invalid: ` +
              `${error instanceof Error ? error.message : String(error)}`,
          );
        }
      });
      // A sliced input is verified by recomputing its ranges from the pinned
      // bytes. Its declared digest may name the whole blob (the builder then
      // derives slices from it) or one of the requested slices; anything else
      // fails closed.
      const wholeDigest = sha256(bytes);
      if (
        input.sha256 !== wholeDigest &&
        !sliced.some((item) => sha256(item.bytes) === input.sha256)
      ) {
        throw new Error(
          `evidence digest mismatch for ${input.path}: task claims ${input.sha256}, which matches neither the whole blob nor a requested slice`,
        );
      }
      for (const { slice, bytes: sliceBytes } of sliced) {
        const label = `${input.path}:${slice.startLine}-${slice.endLine}`;
        if (sourceSnapshots.length >= caps.maxSnapshotsPerPacket) {
          omittedSnapshots += 1;
          limitations.push(
            `omitted slice ${label}: snapshot cap ${caps.maxSnapshotsPerPacket} reached`,
          );
          continue;
        }
        const sliceLength = sliceBytes.byteLength;
        if (sliceLength > caps.maxBytesPerSnapshot) {
          omittedSnapshots += 1;
          limitations.push(
            `omitted slice ${label}: ${sliceLength} bytes exceeds per-snapshot cap ${caps.maxBytesPerSnapshot}`,
          );
          continue;
        }
        if (sliceLength > remainingBytes()) {
          omittedSnapshots += 1;
          limitations.push(
            `omitted slice ${label}: total packet byte cap ${caps.maxTotalBytes} reached`,
          );
          continue;
        }
        totalBytes += sliceLength;
        const evidenceId = nextId();
        const lineRange = {
          start: slice.startLine,
          end: slice.endLine,
        };
        const kind =
          input.kind === 'docs-snapshot' ? 'docs-snapshot' : 'source-snapshot';
        evidenceIndex.push({
          id: evidenceId,
          kind,
          revision,
          path: indexPath,
          lineRange,
          sha256: sha256(sliceBytes),
          note:
            kind === 'docs-snapshot'
              ? `dataset documentation snapshot lines ${lineRange.start}-${lineRange.end}`
              : `pinned source snapshot lines ${lineRange.start}-${lineRange.end}`,
        });
        sourceSnapshots.push({
          evidenceId,
          content: sliceBytes.toString('utf8'),
          lineRange,
          truncated: false,
        });
      }
      continue;
    }

    const digest = digestInput(input, bytes);

    if (input.kind === 'registry-subset') {
      const name = input.path.split('/').pop() ?? '';
      const known = REGISTRY_INPUT_NAMES.some(
        (registryName) => registryName === name,
      );
      if (!known) {
        throw new Error(
          `registry subset input must be one of ${REGISTRY_INPUT_NAMES.join(', ')}: ${input.path}`,
        );
      }
      const existing = registryInputs.get(name);
      if (existing && !existing.bytes.equals(bytes)) {
        throw new Error(
          `conflicting registry subset inputs for ${name}: ${existing.input.path} and ${input.path}`,
        );
      }
      if (!existing) registryInputs.set(name, { bytes, input });
      continue;
    }

    if (input.kind === 'prior-accepted') {
      if (
        !datasetRelative.startsWith(priorPackagePrefix) ||
        !datasetRelative.endsWith('/observations.json')
      ) {
        throw new Error(
          `prior accepted input is outside apps/${task.identity.packageName}/<version>/observations.json: ${input.path}`,
        );
      }
      let parsed: unknown;
      try {
        parsed = JSON.parse(bytes.toString('utf8'));
      } catch {
        throw new Error(
          `prior accepted document is not valid JSON: ${input.path}`,
        );
      }
      const documentBytes = Buffer.byteLength(canonicalJson(parsed), 'utf8');
      if (documentBytes > remainingBytes()) {
        limitations.push(
          `omitted prior accepted document ${input.path}: total packet byte cap ${caps.maxTotalBytes} reached`,
        );
        continue;
      }
      totalBytes += documentBytes;
      priorDocuments.push(parsed);
      evidenceIndex.push({
        id: nextId(),
        kind: 'prior-accepted',
        revision,
        path: indexPath,
        lineRange: null,
        sha256: digest,
        note: `prior accepted document for ${task.identity.packageName}`,
      });
      continue;
    }

    if (isArtifactEvidence) {
      if (sourceSnapshots.length >= caps.maxSnapshotsPerPacket) {
        omittedSnapshots += 1;
        limitations.push(
          `omitted artifact evidence ${input.path}: snapshot cap ${caps.maxSnapshotsPerPacket} reached`,
        );
        continue;
      }
      const allowed = Math.min(caps.maxBytesPerSnapshot, remainingBytes());
      if (allowed <= 0) {
        omittedSnapshots += 1;
        limitations.push(
          `omitted artifact evidence ${input.path}: total packet byte cap ${caps.maxTotalBytes} reached`,
        );
        continue;
      }
      const truncated = bytes.byteLength > allowed;
      const content = truncated
        ? bytes.subarray(0, allowed).toString('utf8')
        : bytes.toString('utf8');
      totalBytes += Buffer.byteLength(content, 'utf8');
      const evidenceId = nextId();
      evidenceIndex.push({
        id: evidenceId,
        kind: 'artifact-evidence',
        revision: null,
        path: indexPath,
        lineRange: null,
        sha256: digest,
        note: 'static artifact evidence document (apk-lab insights)',
      });
      sourceSnapshots.push({ evidenceId, content, lineRange: null, truncated });
      if (truncated) {
        limitations.push(
          `truncated artifact evidence ${input.path} to ${allowed} of ${bytes.byteLength} bytes (packet caps)`,
        );
      }
      continue;
    }

    // docs-snapshot and source-snapshot both become bounded snapshots.
    if (sourceSnapshots.length >= caps.maxSnapshotsPerPacket) {
      omittedSnapshots += 1;
      continue;
    }
    if (remainingBytes() <= 0) {
      omittedSnapshots += 1;
      continue;
    }
    const allowed = Math.min(caps.maxBytesPerSnapshot, remainingBytes());
    const truncated = bytes.byteLength > allowed;
    const content = truncated
      ? bytes.subarray(0, allowed).toString('utf8')
      : bytes.toString('utf8');
    totalBytes += Buffer.byteLength(content, 'utf8');
    const evidenceId = nextId();
    evidenceIndex.push({
      id: evidenceId,
      kind: input.kind,
      revision,
      path: indexPath,
      lineRange: null,
      sha256: digest,
      note:
        input.kind === 'docs-snapshot'
          ? 'dataset documentation snapshot'
          : 'pinned source snapshot',
    });
    sourceSnapshots.push({ evidenceId, content, lineRange: null, truncated });
    if (truncated) {
      limitations.push(
        `truncated ${evidenceId} (${input.path}) to ${allowed} of ${bytes.byteLength} bytes (packet caps)`,
      );
    }
  }

  if (omittedSnapshots > 0) {
    limitations.push(
      `omitted ${omittedSnapshots} snapshot input(s): snapshot cap ${caps.maxSnapshotsPerPacket} or total byte cap ${caps.maxTotalBytes} reached`,
    );
  }

  // -------------------------------------------------------------------------
  // Metadata subset from the generated release metadata, filtered by package.
  // -------------------------------------------------------------------------
  let metadataSubset: { sha256: string; content: unknown } | null = null;
  const metadataPath = join(dirname(datasetPath), 'patches-list.json');
  let metadataBytes: Buffer | null = null;
  try {
    metadataBytes = readFileSync(metadataPath);
  } catch {
    limitations.push(
      `metadata: patches-list.json not found at ${metadataPath}`,
    );
  }
  if (metadataBytes) {
    let metadataRaw: unknown;
    try {
      metadataRaw = JSON.parse(metadataBytes.toString('utf8'));
    } catch {
      limitations.push('metadata: patches-list.json is not valid JSON');
      metadataRaw = undefined;
    }
    if (metadataRaw !== undefined) {
      const apps = arrayField(metadataRaw, 'apps');
      const metadataRecord = metadataRaw as Record<string, unknown>;
      const version = metadataRecord.version ?? null;
      const matching = (apps ?? []).filter((app) => {
        if (app === null || typeof app !== 'object') return false;
        const record = app as Record<string, unknown>;
        return record.packageName === task.identity.packageName;
      });
      if (matching.length === 0) {
        limitations.push(
          `metadata: package ${task.identity.packageName} not present in patches-list.json`,
        );
      }
      const content = { version, apps: matching };
      const contentBytes = Buffer.byteLength(canonicalJson(content), 'utf8');
      if (contentBytes > remainingBytes()) {
        limitations.push(
          `metadata: filtered subset omitted, total packet byte cap ${caps.maxTotalBytes} reached`,
        );
      } else {
        totalBytes += contentBytes;
        const digest = sha256(metadataBytes);
        metadataSubset = { sha256: digest, content };
        evidenceIndex.push({
          id: nextId(),
          kind: 'metadata-subset',
          revision: null,
          path: 'patches-list.json',
          lineRange: null,
          sha256: digest,
          note: `generated release metadata filtered to ${task.identity.packageName}`,
        });
      }
    }
  }

  // -------------------------------------------------------------------------
  // Registry subset: implementations cited by prior accepted documents (all
  // when nothing is cited), their providers, and the taxonomy.
  // -------------------------------------------------------------------------
  let registrySubset: EvidencePacket['registrySubset'] = null;
  try {
    const registryBytes = (name: string): Buffer =>
      registryInputs.get(name)?.bytes ??
      readFileSync(join(datasetPath, 'registry', name));
    const providersRaw = JSON.parse(
      registryBytes('providers.json').toString('utf8'),
    );
    const implementationsRaw = JSON.parse(
      registryBytes('implementations.json').toString('utf8'),
    );
    const taxonomyRaw = JSON.parse(
      registryBytes('taxonomy.json').toString('utf8'),
    );

    const allProviders = arrayField(providersRaw, 'providers');
    const allImplementations = arrayField(
      implementationsRaw,
      'implementations',
    );
    if (!allProviders || !allImplementations) {
      throw new Error(
        'registry files do not have the expected document shapes',
      );
    }

    const referenced = new Set<string>();
    for (const document of priorDocuments)
      collectImplementationIds(document, referenced);

    let implementations = allImplementations;
    if (referenced.size > 0) {
      implementations = allImplementations.filter((item) => {
        const id = stringField(item, 'id');
        return id !== null && referenced.has(id);
      });
      const found = new Set(
        implementations
          .map((item) => stringField(item, 'id'))
          .filter((id): id is string => id !== null),
      );
      const missing = [...referenced].filter((id) => !found.has(id)).sort();
      if (missing.length > 0) {
        limitations.push(
          `registry: cited implementation id(s) not present: ${missing.join(', ')}`,
        );
      }
    }

    const providerIds = new Set<string>();
    for (const item of implementations) {
      const providerId = stringField(item, 'providerId');
      if (providerId !== null) providerIds.add(providerId);
    }
    const providers =
      referenced.size === 0
        ? allProviders
        : allProviders.filter((item) => {
            const id = stringField(item, 'id');
            return id !== null && providerIds.has(id);
          });

    const content = { providers, implementations, taxonomy: taxonomyRaw };
    const contentBytes = Buffer.byteLength(canonicalJson(content), 'utf8');
    if (contentBytes > remainingBytes()) {
      limitations.push(
        `registry: subset omitted, total packet byte cap ${caps.maxTotalBytes} reached`,
      );
    } else {
      totalBytes += contentBytes;
      registrySubset = content;
      evidenceIndex.push({
        id: nextId(),
        kind: 'registry-subset',
        revision: null,
        path: 'registry',
        lineRange: null,
        sha256: sha256(canonicalJson(content)),
        note:
          referenced.size > 0
            ? 'registry filtered to implementations cited by prior accepted documents'
            : 'full registry (no prior accepted implementation citations)',
      });
    }
  } catch (error) {
    limitations.push(
      `registry: subset unavailable (${error instanceof Error ? error.message : String(error)})`,
    );
  }

  // The frozen TaskInput contract has no diff input kind, so selectedDiff stays
  // empty; the cap is carried for consumers and future diff-driven tasks.
  if (selectedDiff.length > caps.maxDiffEntriesPerPacket) {
    selectedDiff.length = caps.maxDiffEntriesPerPacket;
  }

  return {
    packetId: `pkt-${task.taskKey.key.replace(/^tk-/, '')}`,
    taskKey: task.taskKey.key,
    createdAtIso: new Date().toISOString(),
    priorAccepted:
      priorDocuments.length > 0 ? { documents: priorDocuments } : null,
    selectedDiff,
    sourceSnapshots,
    metadataSubset,
    registrySubset,
    evidenceIndex,
    caps,
    limitations,
  };
}
