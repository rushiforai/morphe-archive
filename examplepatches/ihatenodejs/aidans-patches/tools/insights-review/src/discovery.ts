// Deterministic, model-free task discovery for the review engine (plan 06).
// Discovery is a pure read-only join of the generated backfill manifest, the
// Git-tracked insights dataset, and an optional base..head diff. It never calls
// a model or the network, never executes historical content, and never infers a
// package, version, variant, or binding. Anything it cannot resolve is emitted
// as a blocked task with an explicit unresolved reason rather than guessed or
// dropped. All Git access goes through ./git.ts; the manifest is never written.

import { createHash } from 'node:crypto';
import { existsSync, lstatSync, readFileSync, realpathSync } from 'node:fs';
import { dirname, isAbsolute, join, relative, resolve, sep } from 'node:path';
import {
  assertFullCommit,
  blobExistsAt,
  commitExists,
  diffPaths,
  isShallow,
  readBlobAt,
} from './git';
import type { DiffPathChange } from './git';
import { compactCanonicalJson } from './publisher';
import { computeTaskKey } from './taskkey';
import type {
  DiscoveryRequest,
  DiscoveryResult,
  ManifestTarget,
  PlannedTask,
  ReviewType,
  TaskClassification,
  TaskIdentity,
  TaskInput,
  TaskKey,
} from './types';

const MANIFEST_KIND = 'insights-backfill-manifest';
const MANIFEST_VERSION = 1;
const REGISTRY_FILES = [
  'providers.json',
  'implementations.json',
  'taxonomy.json',
] as const;

// packageName grammar matches the dataset/identity contract: exact Android
// identifiers only, no separators, no traversal, no slug reversal.
const PACKAGE_NAME_PATTERN =
  /^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$/;
const SHA256_PATTERN = /^[0-9a-f]{64}$/;
const FULL_COMMIT_PATTERN = /^[0-9a-f]{40}$/;

interface Diagnostic {
  code: string;
  detail: string;
}

interface SkippedEntry {
  targetId: string;
  reason: string;
}

interface ProvenanceEntry {
  kind: string;
  path: string | null;
  revision: string | null;
  note: string;
}

interface TargetRecord extends ManifestTarget {
  provenance: ProvenanceEntry[];
}

interface InputSink {
  inputs: TaskInput[];
  seen: Set<string>;
  unresolved: Set<string>;
}

interface DiffContext {
  base: string;
  head: string;
  changes: DiffPathChange[];
  registryChanges: DiffPathChange[];
}

interface Draft {
  target: TargetRecord;
  document: DocumentState;
  classification: TaskClassification;
  reviewType: ReviewType;
  unresolvedReasons: string[];
}

interface PlannedDraft {
  draft: Draft;
  task: PlannedTask;
}

// ---------------------------------------------------------------------------
// Small deterministic helpers
// ---------------------------------------------------------------------------

function sha256(bytes: Buffer | string): string {
  return createHash('sha256').update(bytes).digest('hex');
}

function byteCompare(left: string, right: string): number {
  return Buffer.compare(Buffer.from(left, 'utf8'), Buffer.from(right, 'utf8'));
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}

function errorCode(error: unknown): string | undefined {
  if (!isRecord(error)) return undefined;
  return typeof error.code === 'string' ? error.code : undefined;
}

function errorMessage(error: unknown): string {
  if (!isRecord(error)) return String(error);
  return typeof error.message === 'string' ? error.message : String(error);
}

function sortedUnique(values: Iterable<string>): string[] {
  return [...new Set(values)].sort(byteCompare);
}

function isSafePackageName(value: unknown): value is string {
  return (
    typeof value === 'string' &&
    value.length <= 255 &&
    PACKAGE_NAME_PATTERN.test(value) &&
    !value.includes('..') &&
    !/[/\\\0]/.test(value)
  );
}

function isSafeRepoPath(value: unknown): value is string {
  if (typeof value !== 'string' || value.length === 0 || value.length > 4096) {
    return false;
  }
  if (
    value.includes('\0') ||
    value.includes('..') ||
    value.includes('\\') ||
    value.startsWith('/')
  ) {
    return false;
  }
  return value
    .split('/')
    .every(
      (segment) => segment.length > 0 && segment !== '.' && segment !== '..',
    );
}

function versionSlug(version: string): string | null {
  const slug = version
    .toLowerCase()
    .replace(/[^a-z0-9.]+/g, '~')
    .replace(/\./g, '-')
    .replace(/^-+|-+$/g, '');
  return slug.length > 0 ? slug : null;
}

function isSafeVersion(value: unknown): value is string {
  if (typeof value !== 'string' || value.length === 0 || value.length > 256) {
    return false;
  }
  if (/[/\\\0]/.test(value) || value === '.' || value === '..') return false;
  return versionSlug(value) !== null;
}

function observationsPath(packageName: string, slug: string): string {
  return `insights/apps/${packageName}/${slug}/observations.json`;
}

// ---------------------------------------------------------------------------
// Manifest loading and validation (fail closed, never throws)
// ---------------------------------------------------------------------------

function parseProvenance(
  value: unknown,
  targetLabel: string,
  diagnostics: Diagnostic[],
): ProvenanceEntry[] {
  if (value === undefined || value === null) return [];
  if (!Array.isArray(value)) {
    diagnostics.push({
      code: 'DISCOVERY_PROVENANCE_INVALID',
      detail: `${targetLabel}: provenance is not an array`,
    });
    return [];
  }
  const entries: ProvenanceEntry[] = [];
  for (const raw of value) {
    if (!isRecord(raw)) {
      diagnostics.push({
        code: 'DISCOVERY_PROVENANCE_INVALID',
        detail: `${targetLabel}: provenance entry is not an object`,
      });
      continue;
    }
    const kind = typeof raw.kind === 'string' ? raw.kind : 'unknown';
    let path: string | null = null;
    if (raw.path !== undefined && raw.path !== null) {
      if (isSafeRepoPath(raw.path)) path = raw.path;
      else {
        diagnostics.push({
          code: 'DISCOVERY_UNSAFE_PATH',
          detail: `${targetLabel}: provenance path rejected`,
        });
      }
    }
    const revision =
      typeof raw.revision === 'string' && FULL_COMMIT_PATTERN.test(raw.revision)
        ? raw.revision
        : null;
    const note = typeof raw.note === 'string' ? raw.note : '';
    entries.push({ kind, path, revision, note });
  }
  return entries;
}

interface ParsedTarget {
  target?: TargetRecord;
  targetId: string;
  skippedReason?: string;
}

function parseTarget(
  value: unknown,
  index: number,
  diagnostics: Diagnostic[],
): ParsedTarget {
  const fallbackId = `#${index}`;
  if (!isRecord(value)) {
    diagnostics.push({
      code: 'DISCOVERY_TARGET_INVALID',
      detail: `${fallbackId}: target is not an object`,
    });
    return { targetId: fallbackId, skippedReason: 'invalid-target' };
  }
  const id =
    typeof value.id === 'string' && value.id.length > 0 ? value.id : fallbackId;
  const label = `target ${id}`;

  const packageNameRaw = value.packageName;
  if (
    typeof packageNameRaw !== 'string' ||
    packageNameRaw.length === 0 ||
    packageNameRaw.includes('..') ||
    /[/\\\0]/.test(packageNameRaw)
  ) {
    const unsafe =
      typeof packageNameRaw === 'string' &&
      packageNameRaw.length > 0 &&
      (packageNameRaw.includes('..') || /[/\\\0]/.test(packageNameRaw));
    diagnostics.push({
      code: unsafe ? 'DISCOVERY_UNSAFE_PATH' : 'DISCOVERY_TARGET_INVALID',
      detail: `${label}: package name is not a safe exact Android package identifier`,
    });
    return {
      targetId: id,
      skippedReason: unsafe ? 'unsafe-target' : 'invalid-target',
    };
  }
  if (!isSafePackageName(packageNameRaw)) {
    diagnostics.push({
      code: 'DISCOVERY_TARGET_INVALID',
      detail: `${label}: package name is not an exact Android package identifier`,
    });
    return { targetId: id, skippedReason: 'invalid-target' };
  }
  const packageName = packageNameRaw;

  const versionRaw = value.version;
  if (
    typeof versionRaw === 'string' &&
    (versionRaw.includes('..') || /[/\\\0]/.test(versionRaw))
  ) {
    diagnostics.push({
      code: 'DISCOVERY_UNSAFE_PATH',
      detail: `${label}: version is not a safe path segment`,
    });
    return { targetId: id, skippedReason: 'unsafe-target' };
  }
  if (!isSafeVersion(versionRaw)) {
    diagnostics.push({
      code: 'DISCOVERY_TARGET_INVALID',
      detail: `${label}: missing version`,
    });
    return { targetId: id, skippedReason: 'invalid-target' };
  }
  const version = versionRaw;

  const metadataRaw = value.metadataSha256;
  let metadataSha256: string | null = null;
  if (metadataRaw !== undefined && metadataRaw !== null) {
    if (typeof metadataRaw !== 'string' || !SHA256_PATTERN.test(metadataRaw)) {
      diagnostics.push({
        code: 'DISCOVERY_TARGET_INVALID',
        detail: `${label}: metadataSha256 is not a lowercase SHA-256 or null`,
      });
      return { targetId: id, skippedReason: 'invalid-target' };
    }
    metadataSha256 = metadataRaw;
  }

  const sourceRevisionRaw = value.sourceRevision;
  if (typeof sourceRevisionRaw !== 'string' || sourceRevisionRaw.length === 0) {
    diagnostics.push({
      code: 'DISCOVERY_TARGET_INVALID',
      detail: `${label}: missing sourceRevision`,
    });
    return { targetId: id, skippedReason: 'invalid-target' };
  }
  const sourceRevision = sourceRevisionRaw;
  const evidenceAvailabilityRaw = value.evidenceAvailability;
  if (typeof evidenceAvailabilityRaw !== 'string') {
    diagnostics.push({
      code: 'DISCOVERY_TARGET_INVALID',
      detail: `${label}: missing evidenceAvailability`,
    });
    return { targetId: id, skippedReason: 'invalid-target' };
  }
  const evidenceAvailability = evidenceAvailabilityRaw;

  const versionCode =
    typeof value.versionCode === 'number' &&
    Number.isSafeInteger(value.versionCode)
      ? value.versionCode
      : null;
  const variant =
    typeof value.variant === 'string' && value.variant.length > 0
      ? value.variant
      : null;
  const predecessor =
    typeof value.predecessor === 'string' && value.predecessor.length > 0
      ? value.predecessor
      : null;
  const channels = Array.isArray(value.channels)
    ? value.channels.filter(
        (channel): channel is string => typeof channel === 'string',
      )
    : [];
  const classification =
    typeof value.classification === 'string'
      ? value.classification
      : 'unresolved';
  const provenance = parseProvenance(value.provenance, label, diagnostics);

  const target: TargetRecord = {
    id,
    packageName,
    version,
    versionCode,
    variant,
    channels,
    sourceRevision,
    metadataSha256,
    predecessor,
    classification,
    evidenceAvailability,
    provenance,
  };
  return { target, targetId: id };
}

interface ManifestLoad {
  targets: TargetRecord[];
  skipped: SkippedEntry[];
  fatal: boolean;
}

function loadManifest(
  manifestPath: string,
  diagnostics: Diagnostic[],
): ManifestLoad {
  let raw: string;
  try {
    raw = readFileSync(manifestPath, 'utf8');
  } catch (error) {
    const code =
      errorCode(error) === 'ENOENT'
        ? 'DISCOVERY_MANIFEST_MISSING'
        : 'DISCOVERY_MANIFEST_UNREADABLE';
    diagnostics.push({
      code,
      detail: `cannot read backfill manifest at ${manifestPath}`,
    });
    return { targets: [], skipped: [], fatal: true };
  }

  let parsed: unknown;
  try {
    parsed = JSON.parse(raw);
  } catch {
    diagnostics.push({
      code: 'DISCOVERY_MANIFEST_UNPARSEABLE',
      detail: `backfill manifest at ${manifestPath} is not valid JSON`,
    });
    return { targets: [], skipped: [], fatal: true };
  }
  if (!isRecord(parsed)) {
    diagnostics.push({
      code: 'DISCOVERY_MANIFEST_UNPARSEABLE',
      detail: 'backfill manifest root is not an object',
    });
    return { targets: [], skipped: [], fatal: true };
  }
  if (parsed.kind !== undefined && parsed.kind !== MANIFEST_KIND) {
    diagnostics.push({
      code: 'DISCOVERY_MANIFEST_UNSUPPORTED',
      detail: `unexpected manifest kind; expected ${MANIFEST_KIND}`,
    });
    return { targets: [], skipped: [], fatal: true };
  }
  if (parsed.manifestVersion !== MANIFEST_VERSION) {
    diagnostics.push({
      code: 'DISCOVERY_MANIFEST_UNSUPPORTED',
      detail: `manifestVersion must be ${MANIFEST_VERSION}`,
    });
    return { targets: [], skipped: [], fatal: true };
  }
  if (
    parsed.schemaVersion !== undefined &&
    parsed.schemaVersion !== MANIFEST_VERSION
  ) {
    diagnostics.push({
      code: 'DISCOVERY_MANIFEST_UNSUPPORTED',
      detail: `schemaVersion must be ${MANIFEST_VERSION} when present`,
    });
    return { targets: [], skipped: [], fatal: true };
  }
  if (!Array.isArray(parsed.targets)) {
    diagnostics.push({
      code: 'DISCOVERY_MANIFEST_UNPARSEABLE',
      detail: 'backfill manifest targets is not an array',
    });
    return { targets: [], skipped: [], fatal: true };
  }

  const skipped: SkippedEntry[] = [];
  const targets: TargetRecord[] = [];
  for (let index = 0; index < parsed.targets.length; index += 1) {
    const result = parseTarget(parsed.targets[index], index, diagnostics);
    if (result.target) targets.push(result.target);
    else {
      skipped.push({
        targetId: result.targetId,
        reason: result.skippedReason ?? 'invalid-target',
      });
    }
  }

  targets.sort((left, right) => byteCompare(left.id, right.id));
  const deduped: TargetRecord[] = [];
  for (const target of targets) {
    const previous = deduped[deduped.length - 1];
    if (previous && previous.id === target.id) {
      diagnostics.push({
        code: 'DISCOVERY_TARGET_DUPLICATE',
        detail: `manifest target id ${target.id} is not unique`,
      });
      skipped.push({ targetId: target.id, reason: 'duplicate-target' });
      continue;
    }
    deduped.push(target);
  }
  return { targets: deduped, skipped, fatal: false };
}

// ---------------------------------------------------------------------------
// Dataset inputs
// ---------------------------------------------------------------------------

interface RegistryLoad {
  digest: string;
  inputs: TaskInput[];
  missing: boolean;
}

function loadRegistry(
  datasetPath: string,
  diagnostics: Diagnostic[],
): RegistryLoad {
  const digestLines: string[] = [];
  const inputs: TaskInput[] = [];
  let missing = false;
  for (const name of REGISTRY_FILES) {
    const repoPath = `insights/registry/${name}`;
    let bytes: Buffer;
    try {
      bytes = readFileSync(join(datasetPath, 'registry', name));
    } catch {
      missing = true;
      digestLines.push(`${repoPath}\0missing`);
      diagnostics.push({
        code: 'DISCOVERY_REGISTRY_MISSING',
        detail: repoPath,
      });
      continue;
    }
    const digest = sha256(bytes);
    digestLines.push(`${repoPath}\0${digest}`);
    inputs.push({
      // Registry bytes are dataset registry content, not a pinned source
      // snapshot; the evidence builder loads them into the registrySubset.
      kind: 'registry-subset',
      path: repoPath,
      revision: null,
      sha256: digest,
    });
  }
  return {
    digest: sha256(Buffer.from(digestLines.join('\n'), 'utf8')),
    inputs,
    missing,
  };
}

interface DocumentState {
  exists: boolean;
  valid: boolean;
  /** True when the file exists but could not be read (distinct from absent). */
  unreadable: boolean;
  /** Full commit when the bytes were read at the diff base; null for worktree bytes. */
  revision: string | null;
  bytes: Buffer | null;
  sha256: string | null;
  json: Record<string, unknown> | null;
}

function parseObservationsBytes(
  bytes: Buffer,
  repoPath: string,
  targetId: string,
  revision: string | null,
  diagnostics: Diagnostic[],
): DocumentState {
  const digest = sha256(bytes);
  let parsed: unknown;
  try {
    parsed = JSON.parse(bytes.toString('utf8'));
  } catch {
    diagnostics.push({
      code: 'DISCOVERY_OBSERVATIONS_UNPARSEABLE',
      detail: `${targetId}: ${repoPath}`,
    });
    return {
      exists: true,
      valid: false,
      unreadable: false,
      revision,
      bytes,
      sha256: digest,
      json: null,
    };
  }
  if (!isRecord(parsed) || parsed.documentType !== 'observations') {
    diagnostics.push({
      code: 'DISCOVERY_OBSERVATIONS_UNPARSEABLE',
      detail: `${targetId}: ${repoPath} is not an observations document`,
    });
    return {
      exists: true,
      valid: false,
      unreadable: false,
      revision,
      bytes,
      sha256: digest,
      json: null,
    };
  }
  return {
    exists: true,
    valid: true,
    unreadable: false,
    revision,
    bytes,
    sha256: digest,
    json: parsed,
  };
}

function missingDocument(): DocumentState {
  return {
    exists: false,
    valid: false,
    unreadable: false,
    revision: null,
    bytes: null,
    sha256: null,
    json: null,
  };
}

function loadObservationsDocument(
  datasetPath: string,
  repoPath: string,
  targetId: string,
  diagnostics: Diagnostic[],
): DocumentState {
  const fileName = repoPath.split('/').slice(1).join('/');
  let bytes: Buffer;
  try {
    bytes = readFileSync(join(datasetPath, fileName));
  } catch (error) {
    if (errorCode(error) !== 'ENOENT') {
      diagnostics.push({
        code: 'DISCOVERY_OBSERVATIONS_UNREADABLE',
        detail: `${targetId}: ${repoPath}`,
      });
      return { ...missingDocument(), unreadable: true };
    }
    return missingDocument();
  }
  return parseObservationsBytes(bytes, repoPath, targetId, null, diagnostics);
}

function loadObservationsAtRevision(
  repositoryRoot: string,
  revision: string,
  repoPath: string,
  targetId: string,
  diagnostics: Diagnostic[],
): DocumentState {
  const bytes = tryBlobAt(repositoryRoot, revision, repoPath);
  if (!bytes) return missingDocument();
  return parseObservationsBytes(
    bytes,
    repoPath,
    targetId,
    revision,
    diagnostics,
  );
}

function recordedMetadataDigest(
  document: Record<string, unknown>,
): string | null {
  const top = document.metadataSha256;
  if (typeof top === 'string' && SHA256_PATTERN.test(top)) return top;
  const metadata = document.metadata;
  if (typeof metadata === 'string' && SHA256_PATTERN.test(metadata))
    return metadata;
  if (isRecord(metadata)) {
    const nested = metadata.sha256;
    if (typeof nested === 'string' && SHA256_PATTERN.test(nested))
      return nested;
  }
  const observations = document.observations;
  if (Array.isArray(observations)) {
    for (const observation of observations) {
      if (!isRecord(observation)) continue;
      const evidence = observation.evidence;
      if (!Array.isArray(evidence)) continue;
      for (const entry of evidence) {
        if (!isRecord(entry)) continue;
        const digest = entry.metadataSha256;
        if (typeof digest === 'string' && SHA256_PATTERN.test(digest))
          return digest;
      }
    }
  }
  return null;
}

function evidencePaths(document: Record<string, unknown> | null): string[] {
  if (!document) return [];
  const paths: string[] = [];
  const observations = document.observations;
  if (!Array.isArray(observations)) return paths;
  for (const observation of observations) {
    if (!isRecord(observation)) continue;
    const evidence = observation.evidence;
    if (!Array.isArray(evidence)) continue;
    for (const entry of evidence) {
      if (!isRecord(entry)) continue;
      if (typeof entry.path === 'string' && isSafeRepoPath(entry.path)) {
        paths.push(entry.path);
      }
    }
  }
  return paths;
}

// ---------------------------------------------------------------------------
// Git access (read-only, bounded, fail closed)
// ---------------------------------------------------------------------------

function locateRepositoryRoot(datasetPath: string): string | null {
  let current = resolve(datasetPath);
  for (let depth = 0; depth < 32; depth += 1) {
    if (existsSync(join(current, '.git'))) return current;
    const parent = dirname(current);
    if (parent === current) break;
    current = parent;
  }
  return null;
}

function tryBlobAt(
  root: string,
  revision: string,
  path: string,
): Buffer | null {
  try {
    if (!FULL_COMMIT_PATTERN.test(revision)) return null;
    if (!blobExistsAt(root, revision, path)) return null;
    return readBlobAt(root, revision, path);
  } catch {
    return null;
  }
}

interface ProvenanceRead {
  path: string;
  kind: 'docs-snapshot' | 'source-snapshot';
  revisions: string[];
}

function provenanceReads(target: TargetRecord): ProvenanceRead[] {
  const byPath = new Map<
    string,
    { kind: 'docs-snapshot' | 'source-snapshot'; revisions: Set<string> }
  >();
  for (const entry of target.provenance) {
    if (!entry.path) continue;
    const kind: 'docs-snapshot' | 'source-snapshot' =
      entry.kind === 'docs' ? 'docs-snapshot' : 'source-snapshot';
    const record = byPath.get(entry.path) ?? {
      kind,
      revisions: new Set<string>(),
    };
    if (kind === 'docs-snapshot') record.kind = 'docs-snapshot';
    if (entry.revision) record.revisions.add(entry.revision);
    byPath.set(entry.path, record);
  }
  const reads: ProvenanceRead[] = [];
  for (const [path, record] of [...byPath.entries()].sort((left, right) =>
    byteCompare(left[0], right[0]),
  )) {
    const revisions = sortedUnique([
      target.sourceRevision,
      ...record.revisions,
    ]).sort((left, right) => {
      if (left === target.sourceRevision) return -1;
      if (right === target.sourceRevision) return 1;
      return byteCompare(left, right);
    });
    reads.push({ path, kind: record.kind, revisions });
  }
  return reads;
}

function readDiff(
  request: DiscoveryRequest,
  repositoryRoot: string | null,
  diagnostics: Diagnostic[],
): DiffContext | null {
  const hasBase = typeof request.baseRevision === 'string';
  const hasHead = typeof request.headRevision === 'string';
  if (!hasBase && !hasHead) return null;
  if (!hasBase || !hasHead) {
    diagnostics.push({
      code: 'DISCOVERY_DIFF_INCOMPLETE',
      detail:
        'both baseRevision and headRevision are required for diff-driven discovery',
    });
    return null;
  }
  const base = request.baseRevision as string;
  const head = request.headRevision as string;
  if (!repositoryRoot) {
    diagnostics.push({
      code: 'DISCOVERY_REPOSITORY_ROOT_MISSING',
      detail: 'base/head revisions require repositoryRoot',
    });
    return null;
  }
  try {
    assertFullCommit(base);
    assertFullCommit(head);
  } catch {
    diagnostics.push({
      code: 'DISCOVERY_REVISION_UNPINNED',
      detail: 'base/head revisions must be full 40-hex commits',
    });
    return null;
  }
  try {
    if (isShallow(repositoryRoot)) {
      diagnostics.push({
        code: 'DISCOVERY_SHALLOW_HISTORY',
        detail:
          'shallow history cannot support deterministic diff-driven discovery',
      });
      return null;
    }
  } catch {
    diagnostics.push({
      code: 'DISCOVERY_GIT_UNAVAILABLE',
      detail: `cannot inspect repository at ${repositoryRoot}`,
    });
    return null;
  }
  if (!commitExists(repositoryRoot, base)) {
    diagnostics.push({
      code: 'DISCOVERY_REVISION_MISSING',
      detail: `base ${base}`,
    });
    return null;
  }
  if (!commitExists(repositoryRoot, head)) {
    diagnostics.push({
      code: 'DISCOVERY_REVISION_MISSING',
      detail: `head ${head}`,
    });
    return null;
  }
  let changes: DiffPathChange[];
  try {
    changes = diffPaths(repositoryRoot, base, head);
  } catch (error) {
    diagnostics.push({
      code: 'DISCOVERY_DIFF_FAILED',
      detail: `git diff failed: ${errorMessage(error)}`,
    });
    return null;
  }
  const registryChanges = changes.filter((change) =>
    change.path.startsWith('insights/registry/'),
  );
  return { base, head, changes, registryChanges };
}

// ---------------------------------------------------------------------------
// Task input accumulation
// ---------------------------------------------------------------------------

function newSink(registry: RegistryLoad): InputSink {
  const sink: InputSink = {
    inputs: [],
    seen: new Set<string>(),
    unresolved: new Set<string>(),
  };
  for (const input of registry.inputs) addInput(sink, input);
  return sink;
}

function addInput(sink: InputSink, input: TaskInput): void {
  const key = `${input.kind}\0${input.path}\0${input.revision ?? ''}\0${input.sha256}`;
  if (sink.seen.has(key)) return;
  sink.seen.add(key);
  sink.inputs.push(input);
}

function inputKindForPath(path: string): 'docs-snapshot' | 'source-snapshot' {
  return path.startsWith('docs/') ? 'docs-snapshot' : 'source-snapshot';
}

/**
 * Reads one `apk-lab insights` evidence document for a target under the
 * operator-configured directory. Present-but-invalid documents are a blocker,
 * never silent absence; absence means historical-documented only.
 */
type ArtifactEvidenceStatus =
  | { state: 'absent' }
  | { state: 'valid'; relative: string; sha256: string }
  | { state: 'invalid'; relative: string; code: string };

function readArtifactEvidenceStatus(
  evidencePath: string | undefined,
  target: TargetRecord,
): ArtifactEvidenceStatus {
  if (evidencePath === undefined) return { state: 'absent' };
  const relativePath = `${target.packageName}/${target.version}.json`;
  const parts = [target.packageName, `${target.version}.json`];
  // The configured root may be reached through an OS symlink (macOS `/tmp`),
  // so its identity is defined by its canonical target. Descendants must not be
  // symlinks: those would escape the canonical root.
  let root: string;
  try {
    root = realpathSync(evidencePath);
  } catch (error) {
    const code = (error as NodeJS.ErrnoException).code;
    if (code === 'ENOENT') return { state: 'absent' };
    return {
      state: 'invalid',
      relative: relativePath,
      code: 'DISCOVERY_ARTIFACT_EVIDENCE_UNREADABLE',
    };
  }
  let current = root;
  let bytes: Buffer;
  try {
    for (const part of parts) {
      current = join(current, part);
      if (lstatSync(current).isSymbolicLink()) {
        return {
          state: 'invalid',
          relative: relativePath,
          code: 'DISCOVERY_ARTIFACT_EVIDENCE_UNREADABLE',
        };
      }
    }
    const rel = relative(root, current);
    if (rel === '..' || rel.startsWith(`..${sep}`) || isAbsolute(rel)) {
      return {
        state: 'invalid',
        relative: relativePath,
        code: 'DISCOVERY_ARTIFACT_EVIDENCE_INVALID',
      };
    }
    bytes = readFileSync(current);
  } catch (error) {
    const code = (error as NodeJS.ErrnoException).code;
    return code === 'ENOENT'
      ? { state: 'absent' }
      : {
          state: 'invalid',
          relative: relativePath,
          code: 'DISCOVERY_ARTIFACT_EVIDENCE_UNREADABLE',
        };
  }
  let parsed: unknown = null;
  try {
    parsed = JSON.parse(bytes.toString('utf8'));
  } catch {
    parsed = null;
  }
  const document =
    parsed !== null && typeof parsed === 'object' && !Array.isArray(parsed)
      ? (parsed as Record<string, unknown>)
      : null;
  const digest = document?.['evidenceDigest'];
  const body =
    document === null
      ? null
      : Object.fromEntries(
          Object.entries(document).filter(([key]) => key !== 'evidenceDigest'),
        );
  // A document whose integers cannot be encoded exactly (beyond 2^53) is
  // invalid evidence, never a crash and never a silently rounded digest.
  let recomputed: string | null = null;
  try {
    recomputed =
      body === null
        ? null
        : sha256(Buffer.from(compactCanonicalJson(body), 'utf8'));
  } catch {
    recomputed = null;
  }
  const identity = evidenceTargetFields(document);
  const valid =
    document !== null &&
    document['schemaVersion'] === 1 &&
    document['kind'] === 'apk-lab-insights-evidence' &&
    identity !== null &&
    identity.packageName === target.packageName &&
    identity.version === target.version &&
    (target.versionCode === null ||
      identity.versionCode === null ||
      identity.versionCode === target.versionCode) &&
    isEvidenceDocumentShape(document) &&
    typeof digest === 'string' &&
    digest === recomputed;
  return valid
    ? { state: 'valid', relative: relativePath, sha256: sha256(bytes) }
    : {
        state: 'invalid',
        relative: relativePath,
        code: 'DISCOVERY_ARTIFACT_EVIDENCE_INVALID',
      };
}

function evidenceTargetFields(
  document: Record<string, unknown> | null,
): { packageName: string; version: string; versionCode: number | null } | null {
  const target = document?.['target'];
  if (target === null || typeof target !== 'object' || Array.isArray(target)) {
    return null;
  }
  const fields = target as Record<string, unknown>;
  const packageName = fields['packageName'];
  const version = fields['version'];
  const versionCode = fields['versionCode'];
  if (typeof packageName !== 'string' || typeof version !== 'string') {
    return null;
  }
  if (versionCode !== null && !Number.isSafeInteger(versionCode)) return null;
  return {
    packageName,
    version,
    versionCode: versionCode as number | null,
  };
}

/**
 * Structural gate mirroring `apk-lab`'s `validate_evidence_value`: exact key
 * sets, ordering, enums and integer ranges. The digest binds the bytes; this
 * gate keeps a malformed-but-resealed document from being treated as evidence.
 */
function isEvidenceDocumentShape(document: Record<string, unknown>): boolean {
  const sha256Hex = /^[0-9a-f]{64}$/;
  const candidateRevision = /^[0-9a-f]{40}$/;
  const nonEmpty = (value: unknown): value is string =>
    typeof value === 'string' && value.length > 0;
  const sha = (value: unknown): boolean =>
    typeof value === 'string' && sha256Hex.test(value);
  const unsigned = (value: unknown): boolean =>
    typeof value === 'number' &&
    Number.isSafeInteger(value) &&
    value >= 0 &&
    !Object.is(value, -0);
  const exactKeys = (value: unknown, keys: readonly string[]): boolean => {
    if (!isRecordWithAll(value)) return false;
    const actual = Object.keys(value as Record<string, unknown>);
    return (
      actual.length === keys.length && keys.every((key) => actual.includes(key))
    );
  };
  const sortedStrings = (value: unknown, allowEmpty: boolean): boolean => {
    if (!Array.isArray(value)) return false;
    if (!allowEmpty && value.length === 0) return false;
    if (!value.every((item) => typeof item === 'string')) return false;
    return value.every(
      (item, index) =>
        index === 0 || (value[index - 1] as string) < (item as string),
    );
  };

  if (
    !exactKeys(document, [
      'schemaVersion',
      'kind',
      'target',
      'artifact',
      'catalog',
      'inspection',
      'findings',
      'notDetected',
      'evidenceDigest',
      'generatedAtIso',
    ])
  )
    return false;
  if (document['schemaVersion'] !== 1) return false;
  if (document['kind'] !== 'apk-lab-insights-evidence') return false;

  const target = document['target'];
  if (
    !exactKeys(target, [
      'targetId',
      'packageName',
      'version',
      'versionCode',
      'variant',
      'candidateRevision',
    ])
  )
    return false;
  const targetRecord = target as Record<string, unknown>;
  if (!nonEmpty(targetRecord['targetId'])) return false;
  if (!nonEmpty(targetRecord['packageName'])) return false;
  if (!nonEmpty(targetRecord['version'])) return false;
  if (!unsigned(targetRecord['versionCode'])) return false;
  for (const key of ['variant', 'candidateRevision']) {
    const value = targetRecord[key];
    if (value !== null && typeof value !== 'string') return false;
  }
  const revision = targetRecord['candidateRevision'];
  if (typeof revision === 'string' && !candidateRevision.test(revision))
    return false;

  const artifact = document['artifact'];
  if (
    !exactKeys(artifact, [
      'format',
      'sha256',
      'sizeBytes',
      'signerSha256',
      'splits',
    ])
  )
    return false;
  const artifactRecord = artifact as Record<string, unknown>;
  if (!nonEmpty(artifactRecord['format'])) return false;
  if (!sha(artifactRecord['sha256'])) return false;
  if (!unsigned(artifactRecord['sizeBytes'])) return false;
  const signer = artifactRecord['signerSha256'];
  if (signer !== null && !sha(signer)) return false;
  const splits = artifactRecord['splits'];
  if (!Array.isArray(splits) || splits.length === 0) return false;
  let previousSplit = '';
  for (const split of splits) {
    if (!exactKeys(split, ['name', 'sha256', 'sizeBytes'])) return false;
    const splitRecord = split as Record<string, unknown>;
    const name = splitRecord['name'];
    if (!nonEmpty(name)) return false;
    if (previousSplit !== '' && previousSplit >= name) return false;
    previousSplit = name;
    if (!sha(splitRecord['sha256'])) return false;
    if (!unsigned(splitRecord['sizeBytes'])) return false;
  }

  const catalog = document['catalog'];
  if (!exactKeys(catalog, ['id', 'version', 'sha256'])) return false;
  const catalogRecord = catalog as Record<string, unknown>;
  if (!nonEmpty(catalogRecord['id'])) return false;
  if (!nonEmpty(catalogRecord['version'])) return false;
  if (!sha(catalogRecord['sha256'])) return false;

  const inspection = document['inspection'];
  if (!exactKeys(inspection, ['toolVersion', 'scope', 'limitations']))
    return false;
  const inspectionRecord = inspection as Record<string, unknown>;
  if (!nonEmpty(inspectionRecord['toolVersion'])) return false;
  if (!sortedStrings(inspectionRecord['scope'], true)) return false;
  if (!sortedStrings(inspectionRecord['limitations'], true)) return false;

  const findings = document['findings'];
  if (!Array.isArray(findings)) return false;
  let previousFinding = '';
  for (const finding of findings) {
    if (
      !exactKeys(finding, [
        'implementationId',
        'providerId',
        'category',
        'party',
        'presence',
        'surfaces',
      ])
    )
      return false;
    const record = finding as Record<string, unknown>;
    const implementationId = record['implementationId'];
    if (!nonEmpty(implementationId)) return false;
    if (previousFinding !== '' && previousFinding >= implementationId)
      return false;
    previousFinding = implementationId;
    const provider = record['providerId'];
    if (provider !== null && !nonEmpty(provider)) return false;
    if (!nonEmpty(record['category'])) return false;
    if (
      record['party'] !== 'first-party' &&
      record['party'] !== 'third-party' &&
      record['party'] !== 'unknown'
    )
      return false;
    if (
      record['presence'] !== 'candidate' &&
      record['presence'] !== 'reviewed-static-presence'
    )
      return false;
    const surfaces = record['surfaces'];
    if (!Array.isArray(surfaces) || surfaces.length === 0) return false;
    let previousSurface = '';
    for (const surface of surfaces) {
      if (!exactKeys(surface, ['surface', 'selector', 'matchCount']))
        return false;
      const surfaceRecord = surface as Record<string, unknown>;
      if (!nonEmpty(surfaceRecord['surface'])) return false;
      if (!nonEmpty(surfaceRecord['selector'])) return false;
      const count = surfaceRecord['matchCount'];
      if (!unsigned(count) || count === 0) return false;
      const key = `${surfaceRecord['surface'] as string}\u0000${surfaceRecord['selector'] as string}`;
      if (previousSurface !== '' && previousSurface >= key) return false;
      previousSurface = key;
    }
  }

  const notDetected = document['notDetected'];
  if (!Array.isArray(notDetected)) return false;
  let previousAbsent = '';
  for (const entry of notDetected) {
    if (!exactKeys(entry, ['implementationId', 'providerId', 'scope']))
      return false;
    const record = entry as Record<string, unknown>;
    const id = record['implementationId'];
    if (!nonEmpty(id)) return false;
    if (previousAbsent !== '' && previousAbsent >= id) return false;
    previousAbsent = id;
    const provider = record['providerId'];
    if (provider !== null && !nonEmpty(provider)) return false;
    if (!sortedStrings(record['scope'], false)) return false;
  }

  if (!sha(document['evidenceDigest'])) return false;
  const generated = document['generatedAtIso'];
  if (generated !== null && typeof generated !== 'string') return false;
  return true;
}

function isRecordWithAll(value: unknown): boolean {
  return value !== null && typeof value === 'object' && !Array.isArray(value);
}

/** Attaches valid evidence as an input; invalid/unreadable evidence blocks. */
function attachArtifactEvidence(
  sink: InputSink,
  status: ArtifactEvidenceStatus,
  target: TargetRecord,
  diagnostics: Diagnostic[],
): void {
  if (status.state === 'absent') return;
  if (status.state === 'invalid') {
    sink.unresolved.add(status.code);
    diagnostics.push({
      code: status.code,
      detail: `${target.id}: ${status.relative}`,
    });
    return;
  }
  addInput(sink, {
    kind: 'artifact-evidence',
    path: status.relative,
    revision: null,
    sha256: status.sha256,
  });
}

function addProvenanceInputs(
  sink: InputSink,
  repositoryRoot: string | null,
  target: TargetRecord,
  diagnostics: Diagnostic[],
): void {
  const reads = provenanceReads(target);
  if (reads.length === 0) return;
  if (!repositoryRoot) {
    sink.unresolved.add('DISCOVERY_REPOSITORY_UNRESOLVED');
    diagnostics.push({
      code: 'DISCOVERY_REPOSITORY_UNRESOLVED',
      detail: `${target.id}: cannot read pinned source without a repository`,
    });
    return;
  }
  for (const read of reads) {
    let found: { bytes: Buffer; revision: string } | null = null;
    for (const revision of read.revisions) {
      const bytes = tryBlobAt(repositoryRoot, revision, read.path);
      if (bytes) {
        found = { bytes, revision };
        break;
      }
    }
    if (!found) {
      sink.unresolved.add('DISCOVERY_EVIDENCE_MISSING');
      diagnostics.push({
        code: 'DISCOVERY_EVIDENCE_MISSING',
        detail: `${target.id}: ${read.path}`,
      });
      continue;
    }
    addInput(sink, {
      kind: read.kind,
      path: read.path,
      revision: found.revision,
      sha256: sha256(found.bytes),
    });
  }
}

function addSourceRevisionChecks(
  sink: InputSink,
  repositoryRoot: string | null,
  target: TargetRecord,
  diagnostics: Diagnostic[],
): void {
  try {
    assertFullCommit(target.sourceRevision);
  } catch {
    sink.unresolved.add('DISCOVERY_REVISION_UNPINNED');
    diagnostics.push({
      code: 'DISCOVERY_REVISION_UNPINNED',
      detail: `${target.id}: sourceRevision is not a full commit`,
    });
    return;
  }
  if (repositoryRoot) {
    try {
      if (!commitExists(repositoryRoot, target.sourceRevision)) {
        sink.unresolved.add('DISCOVERY_REVISION_MISSING');
        diagnostics.push({
          code: 'DISCOVERY_REVISION_MISSING',
          detail: `${target.id}: ${target.sourceRevision}`,
        });
      }
    } catch {
      // A repository that cannot answer is reported by addProvenanceInputs.
    }
  }
}

function addChangedPathInput(
  sink: InputSink,
  repositoryRoot: string,
  diff: DiffContext,
  change: DiffPathChange,
  diagnostics: Diagnostic[],
  detailPrefix: string,
): void {
  const kind = inputKindForPath(change.path);
  const headBytes =
    change.change === 'deleted'
      ? null
      : tryBlobAt(repositoryRoot, diff.head, change.path);
  if (headBytes) {
    addInput(sink, {
      kind,
      path: change.path,
      revision: diff.head,
      sha256: sha256(headBytes),
    });
    return;
  }
  const baseBytes = tryBlobAt(repositoryRoot, diff.base, change.path);
  if (baseBytes) {
    addInput(sink, {
      kind,
      path: change.path,
      revision: diff.base,
      sha256: sha256(baseBytes),
    });
    diagnostics.push({
      code: 'DISCOVERY_DIFF_PATH_DELETED',
      detail: `${detailPrefix}: ${change.path} (present at base only)`,
    });
    return;
  }
  sink.unresolved.add('DISCOVERY_EVIDENCE_MISSING');
  diagnostics.push({
    code: 'DISCOVERY_EVIDENCE_MISSING',
    detail: `${detailPrefix}: ${change.path}`,
  });
}

// ---------------------------------------------------------------------------
// Classification
// ---------------------------------------------------------------------------

interface Closure {
  exact: Set<string>;
  prefixes: string[];
}

function buildClosure(
  target: TargetRecord,
  slug: string,
  document: DocumentState,
): Closure {
  const exact = new Set<string>([
    observationsPath(target.packageName, slug),
    `insights/apps/${target.packageName}/coverage.json`,
    `insights/apps/${target.packageName}/coverage-candidates.json`,
  ]);
  for (const read of provenanceReads(target)) exact.add(read.path);
  for (const path of evidencePaths(document.json)) exact.add(path);
  return {
    exact,
    prefixes: [`insights/apps/${target.packageName}/${slug}/`],
  };
}

function inClosure(closure: Closure, path: string): boolean {
  if (closure.exact.has(path)) return true;
  return closure.prefixes.some((prefix) => path.startsWith(prefix));
}

function predecessorTarget(
  targets: TargetRecord[],
  target: TargetRecord,
  diagnostics: Diagnostic[],
): TargetRecord | null {
  if (!target.predecessor) return null;
  const byId = targets.find((candidate) => candidate.id === target.predecessor);
  if (byId) return byId;
  const matches = targets.filter(
    (candidate) =>
      candidate.packageName === target.packageName &&
      candidate.version === target.predecessor,
  );
  if (matches.length === 1) return matches[0]!;
  diagnostics.push({
    code: 'DISCOVERY_PREDECESSOR_UNRESOLVED',
    detail:
      matches.length === 0
        ? `${target.id}: predecessor ${target.predecessor} has no manifest target`
        : `${target.id}: predecessor ${target.predecessor} is ambiguous across variants`,
  });
  return null;
}

function reviewTypeFor(classification: TaskClassification): ReviewType {
  switch (classification) {
    case 'coverage-change':
      return 'coverage';
    case 'no-impact-review':
      return 'no-impact';
    case 'independent-verification':
      return 'independent-review';
    case 'baseline':
    case 'version-transition':
    case 'correction':
    case 'registry-conflict':
      return 'observation';
  }
}

/**
 * Re-emits an accepted task when its selector is unknown, absent from, or
 * ambiguous within its role's current chain. Resolved model IDs are not
 * statically known at discovery time. Subsequent independent verifications
 * identify the preceding task explicitly, without inventing research evidence
 * or changing the methodology revision.
 */
function selectorChangedDraft(
  candidate: PlannedDraft,
  request: DiscoveryRequest,
  diagnostics: Diagnostic[],
): PlannedDraft | null {
  const accepted = request.acceptedModels?.[candidate.task.taskKey.key];
  const selectors = request.roleSelectors;
  if (!selectors) return null;
  if (accepted) {
    const configured = selectors[accepted.role];
    const matches = [
      configured.selector,
      ...(configured.fallbacks ?? []),
    ].filter((selector) => selector === accepted.selector).length;
    if (matches === 1) return null;
  }
  const classification: TaskClassification = 'independent-verification';
  const identity: TaskIdentity = {
    ...candidate.task.identity,
    reviewType: reviewTypeFor(classification),
    classification,
    predecessorTargetId: null,
    ...(candidate.task.identity.classification === 'independent-verification'
      ? { predecessorTaskKey: candidate.task.taskKey.key }
      : {}),
  };
  let taskKey: TaskKey;
  try {
    taskKey = computeTaskKey(identity);
  } catch (error) {
    diagnostics.push({
      code: 'DISCOVERY_TASK_KEY_FAILED',
      detail: `${candidate.task.identity.targetId}: ${errorMessage(error)}`,
    });
    return {
      ...candidate,
      task: {
        ...candidate.task,
        unresolvedReasons: sortedUnique([
          ...candidate.task.unresolvedReasons,
          'DISCOVERY_TASK_KEY_FAILED',
        ]),
      },
    };
  }
  return {
    draft: {
      ...candidate.draft,
      classification,
      reviewType: identity.reviewType,
    },
    task: {
      identity,
      taskKey,
      dependencyKeys: [],
      unresolvedReasons: candidate.task.unresolvedReasons,
      inputs: candidate.task.inputs,
    },
  };
}

// ---------------------------------------------------------------------------
// Discovery
// ---------------------------------------------------------------------------

/**
 * Deterministic discovery. Reads the generated backfill manifest, the local
 * dataset, and (optionally) a pinned Git diff. Never throws for dataset gaps:
 * every non-fatal problem becomes a diagnostic, and every unresolvable input
 * keeps its task blocked with an explicit unresolved reason.
 */
export function discoverTasks(request: DiscoveryRequest): DiscoveryResult {
  const diagnostics: Diagnostic[] = [];
  const manifest = loadManifest(request.manifestPath, diagnostics);
  if (manifest.fatal) {
    return {
      tasks: [],
      diagnostics: diagnostics.sort(
        (left, right) =>
          byteCompare(left.code, right.code) ||
          byteCompare(left.detail, right.detail),
      ),
      skipped: [],
    };
  }

  const repositoryRoot =
    (typeof request.repositoryRoot === 'string' &&
    request.repositoryRoot.length > 0
      ? resolve(request.repositoryRoot)
      : locateRepositoryRoot(request.datasetPath)) ?? null;
  const registry = loadRegistry(request.datasetPath, diagnostics);
  const diff = readDiff(request, repositoryRoot, diagnostics);
  const targets = manifest.targets;
  const skipped: SkippedEntry[] = [...manifest.skipped];
  const drafts: Draft[] = [];

  for (const target of targets) {
    const slug = versionSlug(target.version);
    if (!slug) {
      diagnostics.push({
        code: 'DISCOVERY_TARGET_INVALID',
        detail: `${target.id}: version produces an empty slug`,
      });
      skipped.push({ targetId: target.id, reason: 'invalid-target' });
      continue;
    }
    const docPath = observationsPath(target.packageName, slug);
    const document =
      diff && repositoryRoot
        ? loadObservationsAtRevision(
            repositoryRoot,
            diff.base,
            docPath,
            target.id,
            diagnostics,
          )
        : loadObservationsDocument(
            request.datasetPath,
            docPath,
            target.id,
            diagnostics,
          );
    const recordedDigest = document.valid
      ? recordedMetadataDigest(document.json!)
      : null;
    const metadataMismatch =
      target.metadataSha256 !== null &&
      recordedDigest !== null &&
      recordedDigest !== target.metadataSha256;
    if (metadataMismatch) {
      diagnostics.push({
        code: 'DISCOVERY_METADATA_DIGEST_MISMATCH',
        detail: `${target.id}: manifest metadata digest differs from the accepted observations document`,
      });
    }

    const closure = buildClosure(target, slug, document);
    const ownDocChanged =
      diff !== null && diff.changes.some((change) => change.path === docPath);
    const closureChanges =
      diff === null
        ? []
        : diff.changes.filter(
            (change) =>
              change.path !== docPath && inClosure(closure, change.path),
          );
    const registryChanged = diff !== null && diff.registryChanges.length > 0;

    if (metadataMismatch) {
      drafts.push({
        target,
        document,
        classification: 'independent-verification',
        reviewType: reviewTypeFor('independent-verification'),
        unresolvedReasons: [],
      });
      continue;
    }

    if (document.valid) {
      if (!diff) {
        // New artifact evidence changes what is known about an accepted target,
        // so it re-enters review instead of being skipped as already-reviewed.
        // Invalid or unreadable evidence blocks the same independent check.
        const evidence = readArtifactEvidenceStatus(
          request.artifactEvidencePath,
          target,
        );
        if (evidence.state !== 'absent') {
          drafts.push({
            target,
            document,
            classification: 'independent-verification',
            reviewType: reviewTypeFor('independent-verification'),
            unresolvedReasons:
              evidence.state === 'invalid' ? [evidence.code] : [],
          });
          continue;
        }
        const upToDate =
          target.metadataSha256 !== null &&
          recordedDigest !== null &&
          recordedDigest === target.metadataSha256;
        skipped.push({
          targetId: target.id,
          reason: upToDate ? 'up-to-date' : 'already-reviewed',
        });
        continue;
      }
      const classifications: TaskClassification[] = [];
      if (ownDocChanged) classifications.push('correction');
      if (registryChanged) classifications.push('registry-conflict');
      if (closureChanges.length > 0) classifications.push('coverage-change');
      if (classifications.length === 0)
        classifications.push('no-impact-review');
      for (const classification of classifications) {
        drafts.push({
          target,
          document,
          classification,
          reviewType: reviewTypeFor(classification),
          unresolvedReasons: [],
        });
      }
      continue;
    }

    // No accepted document (or an unreadable one): new work for this target.
    const classification: TaskClassification =
      diff && closureChanges.length > 0
        ? 'coverage-change'
        : target.predecessor !== null
          ? 'version-transition'
          : 'baseline';
    const draft: Draft = {
      target,
      document,
      classification,
      reviewType: reviewTypeFor(classification),
      unresolvedReasons: [],
    };
    if (document.exists && document.json === null) {
      draft.unresolvedReasons.push('DISCOVERY_OBSERVATIONS_UNPARSEABLE');
    } else if (document.unreadable) {
      draft.unresolvedReasons.push('DISCOVERY_OBSERVATIONS_UNREADABLE');
    }
    drafts.push(draft);
  }

  // Materialize inputs, identities and keys for every draft.
  const planned: PlannedDraft[] = [];
  for (const draft of drafts) {
    const target = draft.target;
    const slug = versionSlug(target.version)!;
    const docPath = observationsPath(target.packageName, slug);
    const document = draft.document;
    const sink = newSink(registry);
    if (registry.missing) sink.unresolved.add('DISCOVERY_REGISTRY_MISSING');
    addSourceRevisionChecks(sink, repositoryRoot, target, diagnostics);
    addProvenanceInputs(sink, repositoryRoot, target, diagnostics);
    attachArtifactEvidence(
      sink,
      readArtifactEvidenceStatus(request.artifactEvidencePath, target),
      target,
      diagnostics,
    );

    // Package-level coverage documents are the reviewed base for a coverage
    // update. They bind into task identity but are not packet evidence: only
    // apply needs them, and sending a candidate list to workers would change
    // what they are asked to review.
    for (const file of ['coverage.json', 'coverage-candidates.json']) {
      const coveragePath = `insights/apps/${target.packageName}/${file}`;
      let coverageBytes: Buffer;
      try {
        coverageBytes = readFileSync(
          join(request.datasetPath, 'apps', target.packageName, file),
        );
      } catch {
        continue;
      }
      addInput(sink, {
        kind: 'prior-document',
        path: coveragePath,
        revision: null,
        sha256: sha256(coverageBytes),
      });
    }

    if (document.exists && document.sha256) {
      if (document.valid) {
        addInput(sink, {
          kind: 'prior-accepted',
          path: docPath,
          revision: document.revision,
          sha256: document.sha256,
        });
      } else {
        addInput(sink, {
          kind: 'docs-snapshot',
          path: docPath,
          revision: document.revision,
          sha256: document.sha256,
        });
      }
    }

    if (
      draft.classification === 'baseline' ||
      draft.classification === 'version-transition'
    ) {
      if (target.evidenceAvailability === 'none') {
        sink.unresolved.add('DISCOVERY_EVIDENCE_NONE');
      } else if (target.evidenceAvailability === 'partial') {
        sink.unresolved.add('DISCOVERY_EVIDENCE_PARTIAL');
      } else if (target.evidenceAvailability !== 'full') {
        sink.unresolved.add('DISCOVERY_EVIDENCE_AVAILABILITY_UNKNOWN');
        diagnostics.push({
          code: 'DISCOVERY_EVIDENCE_AVAILABILITY_UNKNOWN',
          detail: `${target.id}: ${target.evidenceAvailability}`,
        });
      }
    }

    if (draft.classification === 'correction' && diff && repositoryRoot) {
      // The prior accepted bytes above are already pinned at base; add the
      // changed head bytes so a correction can compare both sides exactly.
      const baseBytes = tryBlobAt(repositoryRoot, diff.base, docPath);
      if (baseBytes) {
        addInput(sink, {
          kind: 'prior-accepted',
          path: docPath,
          revision: diff.base,
          sha256: sha256(baseBytes),
        });
      } else {
        sink.unresolved.add('DISCOVERY_EVIDENCE_MISSING');
        diagnostics.push({
          code: 'DISCOVERY_EVIDENCE_MISSING',
          detail: `${target.id}: ${docPath} at base`,
        });
      }
      const headBytes = tryBlobAt(repositoryRoot, diff.head, docPath);
      if (headBytes) {
        addInput(sink, {
          kind: 'docs-snapshot',
          path: docPath,
          revision: diff.head,
          sha256: sha256(headBytes),
        });
      }
    }

    if (draft.classification === 'coverage-change' && diff && repositoryRoot) {
      for (const change of closureChangesFor(
        diff,
        docPath,
        target,
        slug,
        document,
      )) {
        addChangedPathInput(
          sink,
          repositoryRoot,
          diff,
          change,
          diagnostics,
          `${target.id} coverage`,
        );
      }
    }

    if (
      draft.classification === 'registry-conflict' &&
      diff &&
      repositoryRoot
    ) {
      for (const change of diff.registryChanges) {
        addChangedPathInput(
          sink,
          repositoryRoot,
          diff,
          change,
          diagnostics,
          `${target.id} registry`,
        );
      }
    }

    const inputs = [...sink.inputs].sort(
      (left, right) =>
        byteCompare(left.kind, right.kind) ||
        byteCompare(left.path, right.path) ||
        byteCompare(left.revision ?? '', right.revision ?? '') ||
        byteCompare(left.sha256, right.sha256),
    );
    const evidenceDigests = sortedUnique(inputs.map((input) => input.sha256));
    const predecessor =
      draft.classification === 'version-transition'
        ? predecessorTarget(targets, target, diagnostics)
        : null;
    const identity: TaskIdentity = {
      packageName: target.packageName,
      version: target.version,
      variant: target.variant,
      reviewType: draft.reviewType,
      classification: draft.classification,
      targetId: target.id,
      predecessorTargetId: predecessor ? predecessor.id : null,
      evidenceDigests,
      methodologyVersion: request.methodologyVersion,
      registrySubsetDigest: registry.digest,
      promptPolicyDigest: request.promptPolicyDigest,
      schemaPolicyDigest: request.schemaPolicyDigest,
    };
    let taskKey: TaskKey;
    try {
      taskKey = computeTaskKey(identity);
    } catch (error) {
      diagnostics.push({
        code: 'DISCOVERY_TASK_KEY_FAILED',
        detail: `${target.id}: ${errorMessage(error)}`,
      });
      continue;
    }
    planned.push({
      draft,
      task: {
        identity,
        taskKey,
        dependencyKeys: [],
        unresolvedReasons: sortedUnique([
          ...sink.unresolved,
          ...draft.unresolvedReasons,
        ]),
        inputs,
      },
    });
  }

  // Every accepted generation must be checked, not just the original task:
  // a previously accepted verification can itself use a removed selector.
  const knownAccepted = new Set(request.knownAcceptedKeys ?? []);
  const kept: PlannedDraft[] = [];
  for (const candidate of planned) {
    let current = candidate;
    const visited = new Set<string>();
    while (knownAccepted.has(current.task.taskKey.key)) {
      const key = current.task.taskKey.key;
      if (visited.has(key)) {
        current.task.unresolvedReasons = sortedUnique([
          ...current.task.unresolvedReasons,
          'DISCOVERY_REVERIFICATION_KEY_CYCLE',
        ]);
        diagnostics.push({
          code: 'DISCOVERY_REVERIFICATION_KEY_CYCLE',
          detail: `${current.task.identity.targetId}: ${key}`,
        });
        break;
      }
      visited.add(key);
      const rereview = selectorChangedDraft(current, request, diagnostics);
      if (!rereview) break;
      current = rereview;
      if (current.task.unresolvedReasons.includes('DISCOVERY_TASK_KEY_FAILED'))
        break;
    }
    if (
      !knownAccepted.has(current.task.taskKey.key) ||
      current.task.unresolvedReasons.includes(
        'DISCOVERY_REVERIFICATION_KEY_CYCLE',
      ) ||
      current.task.unresolvedReasons.includes('DISCOVERY_TASK_KEY_FAILED') ||
      current.task.unresolvedReasons.some((reason) =>
        reason.startsWith('DISCOVERY_ARTIFACT_EVIDENCE_'),
      )
    ) {
      kept.push(current);
    } else {
      skipped.push({
        targetId: candidate.task.identity.targetId,
        reason: 'deterministic-equivalence',
      });
    }
  }

  resolveDependencies(kept, targets, skipped, diagnostics);

  kept.sort(
    (left, right) =>
      byteCompare(left.task.identity.targetId, right.task.identity.targetId) ||
      byteCompare(
        left.task.identity.reviewType,
        right.task.identity.reviewType,
      ) ||
      byteCompare(left.task.taskKey.key, right.task.taskKey.key),
  );
  skipped.sort(
    (left, right) =>
      byteCompare(left.targetId, right.targetId) ||
      byteCompare(left.reason, right.reason),
  );
  diagnostics.sort(
    (left, right) =>
      byteCompare(left.code, right.code) ||
      byteCompare(left.detail, right.detail),
  );

  return {
    tasks: kept.map((candidate) => candidate.task),
    diagnostics,
    skipped,
  };
}

function closureChangesFor(
  diff: DiffContext,
  docPath: string,
  target: TargetRecord,
  slug: string,
  document: DocumentState,
): DiffPathChange[] {
  const closure = buildClosure(target, slug, document);
  return diff.changes.filter(
    (change) => change.path !== docPath && inClosure(closure, change.path),
  );
}

function resolveDependencies(
  kept: PlannedDraft[],
  targets: TargetRecord[],
  skipped: SkippedEntry[],
  diagnostics: Diagnostic[],
): void {
  const byTarget = new Map<string, PlannedTask[]>();
  for (const candidate of kept) {
    const list = byTarget.get(candidate.task.identity.targetId) ?? [];
    list.push(candidate.task);
    byTarget.set(candidate.task.identity.targetId, list);
  }
  for (const candidate of kept) {
    const target = candidate.draft.target;
    if (candidate.task.identity.classification !== 'version-transition')
      continue;
    if (!target.predecessor) continue;
    const predecessor = targets.find(
      (other) => other.id === candidate.task.identity.predecessorTargetId,
    );
    const predecessorTasks = predecessor
      ? byTarget.get(predecessor.id)
      : undefined;
    if (predecessor && predecessorTasks && predecessorTasks.length > 0) {
      const primary = [...predecessorTasks].sort((left, right) =>
        byteCompare(left.identity.reviewType, right.identity.reviewType),
      )[0]!;
      candidate.task.dependencyKeys = [primary.taskKey.key];
      continue;
    }
    const predecessorSkipped = predecessor
      ? skipped.filter((entry) => entry.targetId === predecessor.id)
      : [];
    const satisfied = predecessorSkipped.filter(
      (entry) =>
        entry.reason === 'already-reviewed' ||
        entry.reason === 'up-to-date' ||
        entry.reason === 'deterministic-equivalence',
    );
    if (predecessor && satisfied.length > 0) {
      diagnostics.push({
        code: 'DISCOVERY_DEPENDENCY_SATISFIED',
        detail: `${candidate.task.identity.targetId} <- ${predecessor.id} (${satisfied
          .map((entry) => entry.reason)
          .sort(byteCompare)
          .join(',')})`,
      });
      continue;
    }
    candidate.task.unresolvedReasons = sortedUnique([
      ...candidate.task.unresolvedReasons,
      'DISCOVERY_PREDECESSOR_UNRESOLVED',
    ]);
    diagnostics.push({
      code: 'DISCOVERY_PREDECESSOR_UNRESOLVED',
      detail: `${candidate.task.identity.targetId}: predecessor is not schedulable or accepted`,
    });
  }
}
