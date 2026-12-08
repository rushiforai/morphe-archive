// Trusted candidate-input derivation for the `dev` -> `main` promotion report
// (plans 07 and 12).
//
// This module is the local, offline bridge between a real Git checkout and the
// pure promotion contract in `tools/insights-review`: it resolves the exact
// protected refs, proves the candidate descends from the base, enumerates the
// changed paths, pins every relevant candidate input by its exact bytes, and
// derives the compiled target bindings, source closure and validation result
// that a report must bind. It never calls GitHub, a provider, the network or a
// GitHub App. Source and policy reads use immutable Git objects or trusted
// local tool bytes; build outputs are separately authenticated snapshots.
//
// The input set is intentionally redundant: fixed lookups (metadata, bundle,
// target binding, prompt/schema/model/policy, registries) are always pinned,
// the affected source closure is pinned from a Git tree, and every changed
// path in a relevant research/source/policy/workflow location is added. A
// relevant change that cannot be pinned (including a deletion) fails closed
// rather than being silently omitted from the reviewed fingerprint.

import { spawnSync } from 'node:child_process';
import {
  closeSync,
  constants,
  fstatSync,
  fsyncSync,
  lstatSync,
  mkdirSync,
  mkdtempSync,
  openSync,
  readFileSync,
  realpathSync,
  rmSync,
  writeSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { basename, dirname, isAbsolute, join, relative } from 'node:path';
import type { TargetBindingReport } from './binding';
import { deriveTargetBindings } from './binding';
import { canonicalJson } from './canonical';
import { loadDataset } from './dataset';
import { parseMetadata } from './inventory';
import type { MetadataInventory } from './inventory';
import type { Channel } from './types';
import {
  loadEnforcementPolicy,
  policyFingerprint,
  verifyPolicy,
} from './policy';
import type { EnforcementPolicy } from './policy';
import { validateDocument, VALIDATE_DOCUMENT_SCHEMA_SHA256 } from './validate';
import type { SourceClosure } from './fingerprints';
import { calculateSourceClosure } from './fingerprints';
import {
  assertFullCommit,
  blobExistsAt,
  commitExists,
  diffPaths,
  gitEnvironment,
  isAncestor,
  readBlobAt,
  readBlobAtBounded,
  resolveBranch,
} from '../../tools/insights-review/src/git';
import type { DiffPathChange } from '../../tools/insights-review/src/git';
import {
  assertDatasetRelativePath,
  isSha256Hex,
  sha256Hex,
} from '../../tools/insights-review/src/paths';
import { verifyPromotionBuildArtifacts } from '../../tools/insights-review/src/promotion-build';
import type {
  PromotionBuildArtifactInput,
  PromotionBuildArtifactStatement,
} from '../../tools/insights-review/src/promotion-build';
export {
  PROMOTION_BUILD_ATTESTATION_DOMAIN,
  verifyPromotionBuildArtifacts,
} from '../../tools/insights-review/src/promotion-build';
export type {
  PromotionBuildArtifactInput,
  PromotionBuildArtifactStatement,
} from '../../tools/insights-review/src/promotion-build';
import {
  buildPromotionReport,
  promotionRelevantInputFingerprint,
} from '../../tools/insights-review/src/promotion-report';
import type {
  PromotionBundleIdentity,
  PromotionCurrentState,
  PromotionEngineIdentity,
  PromotionInput,
  PromotionInputKind,
  PromotionIntendedUse,
  PromotionMetadataIdentity,
  PromotionReport,
  PromotionReviewProvider,
  PromotionTarget,
  PromotionValidationResult,
} from '../../tools/insights-review/src/promotion-report';
import {
  isPromotionQueueRef,
  isPromotionReviewEvidencePath,
} from '../../tools/insights-review/src/promotion-producer';
import type {
  PromotionCandidateFile,
  PromotionCandidateInput,
  PromotionCoverageTarget,
  PromotionMergeGroupContext,
  PromotionProducerResolver,
  PromotionReviewDispatchRecord,
  PromotionReviewDispatchSink,
  PromotionReviewEvidencePin,
  PromotionValidatorAdapter,
  PromotionValidatorInput,
} from '../../tools/insights-review/src/promotion-producer';
import { MAX_REVIEW_EVIDENCE_BYTES } from '../../tools/insights-review/src/promotion-producer';

export type {
  PromotionCandidateFile,
  PromotionCandidateInput,
  PromotionInput,
  PromotionInputKind,
  PromotionIntendedUse,
  PromotionMetadataIdentity,
  PromotionReviewProvider,
  PromotionTarget,
  PromotionValidationResult,
};

export const PROMOTION_INPUTS_SCHEMA_VERSION = 1 as const;
export const PROMOTION_VALIDATOR_VERSION =
  'insights-promotion-validator-v1' as const;

export type PromotionInputsErrorCode =
  | 'INVALID_OPTIONS'
  | 'REF_RESOLUTION_FAILED'
  | 'REF_INVALID'
  | 'REF_MOVED'
  | 'NOT_ANCESTOR'
  | 'NO_CANDIDATE_DELTA'
  | 'MISSING_REQUIRED_INPUT'
  | 'DELETED_RELEVANT_INPUT'
  | 'SOURCE_COVERAGE_INCOMPLETE'
  | 'METADATA_INVALID'
  | 'BUNDLE_INVALID'
  | 'BUNDLE_VERSION_MISMATCH'
  | 'TARGET_BINDING_INVALID'
  | 'TARGET_BINDING_MISMATCH'
  | 'DATASET_INVALID'
  | 'TARGET_BINDINGS_MISMATCH'
  | 'REPORT_MISMATCH'
  | 'VALIDATOR_IDENTITY_MISMATCH'
  | 'VALIDATION_FAILED';

export class PromotionInputsError extends Error {
  readonly code: PromotionInputsErrorCode;
  readonly reasons: readonly string[];

  constructor(
    code: PromotionInputsErrorCode,
    message: string,
    reasons: readonly string[] = [],
  ) {
    super(message);
    this.name = 'PromotionInputsError';
    this.code = code;
    this.reasons = Object.freeze([...reasons]);
  }
}

function fail(
  code: PromotionInputsErrorCode,
  message: string,
  reasons: readonly string[] = [],
): never {
  throw new PromotionInputsError(code, message, reasons);
}

function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : String(error);
}

function comparePaths(a: string, b: string): number {
  return Buffer.compare(Buffer.from(a), Buffer.from(b));
}

/** Deduplicate the compiled target set; a null version stays a wildcard. */
function coverageTargets(
  inventory: MetadataInventory,
): PromotionCoverageTarget[] {
  const unique = new Map<string, PromotionCoverageTarget>();
  for (const target of inventory.targets) {
    const key = JSON.stringify([target.packageName, target.version]);
    if (!unique.has(key))
      unique.set(key, {
        packageName: target.packageName,
        version: target.version,
      });
  }
  return [...unique.values()].sort((a, b) => {
    const packageOrder = comparePaths(a.packageName, b.packageName);
    if (packageOrder !== 0) return packageOrder;
    return comparePaths(JSON.stringify(a.version), JSON.stringify(b.version));
  });
}

/**
 * Candidate targets whose compiled declaration differs from the exact base:
 * added targets, changed version-code maps, or changed patch sets. Removed
 * targets are not reviewable in the candidate and are intentionally omitted;
 * the changed-target enforcement stage handles removals separately.
 */
export function changedCoverageTargets(
  baseMetadataBytes: Uint8Array,
  candidateMetadataBytes: Uint8Array,
): PromotionCoverageTarget[] {
  const profile = (inventory: MetadataInventory) => {
    const unique = new Map<
      string,
      {
        packageName: string;
        version: string | null;
        versionCodes: string;
        patchNames: Set<string>;
      }
    >();
    for (const target of inventory.targets) {
      const key = JSON.stringify([target.packageName, target.version]);
      const existing = unique.get(key);
      if (existing === undefined) {
        unique.set(key, {
          packageName: target.packageName,
          version: target.version,
          versionCodes: canonicalJson(target.versionCodes),
          patchNames: new Set(target.patchNames),
        });
        continue;
      }
      for (const name of target.patchNames) existing.patchNames.add(name);
      const codes = canonicalJson(target.versionCodes);
      if (existing.versionCodes !== codes) existing.versionCodes = '*mixed*';
    }
    return unique;
  };
  const base = profile(parseMetadata(baseMetadataBytes));
  const candidate = profile(parseMetadata(candidateMetadataBytes));
  const changed: PromotionCoverageTarget[] = [];
  for (const [key, entry] of candidate) {
    const previous = base.get(key);
    if (previous === undefined) {
      changed.push({ packageName: entry.packageName, version: entry.version });
      continue;
    }
    const patchNames = [...entry.patchNames].sort(comparePaths);
    const previousPatchNames = [...previous.patchNames].sort(comparePaths);
    if (
      entry.versionCodes !== previous.versionCodes ||
      canonicalJson(patchNames) !== canonicalJson(previousPatchNames)
    )
      changed.push({ packageName: entry.packageName, version: entry.version });
  }
  return changed.sort((a, b) => {
    const packageOrder = comparePaths(a.packageName, b.packageName);
    if (packageOrder !== 0) return packageOrder;
    return comparePaths(JSON.stringify(a.version), JSON.stringify(b.version));
  });
}

function path(value: unknown, label: string): string {
  try {
    return assertDatasetRelativePath(value, label);
  } catch (error) {
    return fail('INVALID_OPTIONS', `${label}: ${errorMessage(error)}`);
  }
}

function nonEmpty(value: unknown, label: string): string {
  if (
    typeof value !== 'string' ||
    value.trim().length === 0 ||
    !value.isWellFormed()
  )
    fail('INVALID_OPTIONS', `${label} must be a non-empty string`);
  return value;
}

function digest(value: unknown, label: string): string {
  if (!isSha256Hex(value))
    fail('INVALID_OPTIONS', `${label} must be 64 lowercase hex characters`);
  return value;
}

function promotionChannel(value: unknown): Channel {
  const channel = nonEmpty(value, 'target.channel');
  if (channel !== 'stable' && channel !== 'dev')
    fail('INVALID_OPTIONS', 'target.channel must be stable or dev');
  return channel;
}

function normalizeTarget(value: unknown): PromotionTarget {
  if (value === null || typeof value !== 'object' || Array.isArray(value))
    fail('INVALID_OPTIONS', 'target must be an object');
  const record = value as Record<string, unknown>;
  const target: PromotionTarget = {
    repository: nonEmpty(record.repository, 'target.repository'),
    candidateBranch: nonEmpty(record.candidateBranch, 'target.candidateBranch'),
    baseBranch: nonEmpty(record.baseBranch, 'target.baseBranch'),
    channel: promotionChannel(record.channel),
  };
  if (target.candidateBranch === target.baseBranch)
    fail('INVALID_OPTIONS', 'candidate and base branches must differ');
  return target;
}

function parseJsonObject(
  bytes: Uint8Array,
  label: string,
): Record<string, unknown> {
  let value: unknown;
  try {
    value = JSON.parse(new TextDecoder('utf-8', { fatal: true }).decode(bytes));
  } catch (error) {
    fail(
      'INVALID_OPTIONS',
      `${label} is not valid UTF-8 JSON: ${errorMessage(error)}`,
    );
  }
  if (value === null || typeof value !== 'object' || Array.isArray(value))
    fail('INVALID_OPTIONS', `${label} must be a JSON object`);
  return value as Record<string, unknown>;
}

function parseBundleVersion(bytes: Uint8Array, label: string): string {
  const record = parseJsonObject(bytes, label);
  const version = record.version;
  if (
    typeof version !== 'string' ||
    version.trim().length === 0 ||
    !version.isWellFormed()
  )
    fail('BUNDLE_INVALID', `${label}.version must be a non-empty string`);
  return version;
}

function snapshotBuildArtifacts(
  input: PromotionBuildArtifactInput,
  target: PromotionTarget,
  candidateRevision: string,
): {
  statement: PromotionBuildArtifactStatement;
  files: ReadonlyMap<string, Uint8Array>;
} {
  if (
    !input ||
    !(input.bundleBytes instanceof Uint8Array) ||
    !(input.metadataBytes instanceof Uint8Array) ||
    !(input.targetBindingBytes instanceof Uint8Array)
  )
    fail('BUNDLE_INVALID', 'attested build output bytes are required');
  const bundleBytes = Uint8Array.from(input.bundleBytes);
  const metadataBytes = Uint8Array.from(input.metadataBytes);
  const targetBindingBytes = Uint8Array.from(input.targetBindingBytes);
  const statement = verifyPromotionBuildArtifacts({
    ...input,
    bundleBytes,
    metadataBytes,
    targetBindingBytes,
    expectedTarget: target,
    expectedCandidateRevision: candidateRevision,
  });
  return {
    statement,
    files: new Map([
      [statement.bundle.path, bundleBytes],
      [statement.metadata.path, metadataBytes],
      [statement.targetBinding.path, targetBindingBytes],
    ]),
  };
}

/** Fixed source selectors; `calculateSourceClosure` requires both lists. */
export interface PromotionSourceSelection {
  readonly requiredPaths: readonly string[];
  readonly sharedDirectories: readonly string[];
}

export interface PromotionInputDerivationOptions {
  readonly repositoryRoot: string;
  readonly target: PromotionTarget;
  readonly queueContext?: PromotionMergeGroupContext;
  readonly buildArtifacts?: PromotionBuildArtifactInput;
  /** Offline fixtures only. Cannot be used to match a real-approval report. */
  readonly controlledTestOnlyGitBuild?: boolean;
  /** Logical report path of the compiled patch metadata. */
  readonly metadataPath: string;
  /** Logical report path of the compiled .mpp, not the release descriptor. */
  readonly bundlePath: string;
  readonly targetBindingPath: string;
  readonly bundleVersion: string;
  readonly promptPath: string;
  readonly schemaPath: string;
  readonly modelConfigPath: string;
  readonly policyPath: string;
  /** Defaults to the three canonical registry files under `datasetPath`. */
  readonly registryPaths?: readonly string[];
  readonly source: PromotionSourceSelection;
  /** Repository-relative dataset root; defaults to `insights`. */
  readonly datasetPath?: string;
  /** Optional explicitly selected paired source/dataset inputs for the reviewer. */
  readonly reviewEvidencePaths?: readonly string[];
  /**
   * Required trusted pins, normally the independently resolved current
   * `dev`/`main` heads supplied by the detector. Derivation fails if either is
   * missing, non-commit, or has moved from the resolved branch.
   */
  readonly expectedCandidateRevision: string;
  readonly expectedBaseRevision: string;
}

export interface DerivedPromotionMetadata extends PromotionMetadataIdentity {
  readonly version: string;
}

export interface DerivedPromotionBundle extends PromotionBundleIdentity {
  readonly path: string;
}

export interface DerivedPromotionCandidateInputs {
  readonly target: PromotionTarget;
  readonly candidateRevision: string;
  readonly baseRevision: string;
  readonly buildOrigin: 'attested' | 'controlled-test-git';
  readonly changedPaths: readonly DiffPathChange[];
  /** Every changed path whose location makes it a relevant input. */
  readonly relevantChangedPaths: readonly string[];
  readonly inputs: readonly PromotionInput[];
  /** Deleted base inputs, bound to the exact base bytes and candidate absence. */
  readonly removedInputs: readonly PromotionInput[];
  readonly reviewEvidence: readonly PromotionReviewEvidencePin[];
  readonly metadata: DerivedPromotionMetadata;
  readonly bundle: DerivedPromotionBundle;
  readonly targetBinding: { readonly path: string; readonly sha256: string };
  readonly metadataFile: PromotionCandidateFile & { readonly version: string };
  readonly bundleFile: PromotionCandidateFile & { readonly version: string };
  readonly targetBindingFile: PromotionCandidateFile;
  readonly sourceClosure: {
    readonly paths: readonly string[];
    readonly fingerprint: string;
    readonly provenance: 'trusted-read-only-resolver';
    readonly completeness: 'unverified';
  };
  readonly targetBindings: TargetBindingReport;
  readonly inventory: MetadataInventory;
  /** Deduplicated compiled package/version targets; null is a wildcard. */
  readonly coverageTargets: readonly PromotionCoverageTarget[];
}

interface GitTreeBlob {
  readonly path: string;
  readonly object: string;
}

/** Prove the supplied path is the Git top-level directory after symlink resolution. */
function assertRepositoryRoot(root: string): string {
  let resolved: string;
  try {
    resolved = realpathSync(root);
  } catch (error) {
    return fail(
      'INVALID_OPTIONS',
      `repositoryRoot is not a readable directory: ${errorMessage(error)}`,
    );
  }
  const probe = spawnSync(
    'git',
    [
      '--no-pager',
      '--no-replace-objects',
      '-c',
      'core.fsmonitor=false',
      'rev-parse',
      '--show-toplevel',
    ],
    {
      cwd: resolved,
      shell: false,
      env: gitEnvironment(),
      maxBuffer: 1024 * 1024,
    },
  );
  if (probe.status !== 0)
    throw new Error(
      `repositoryRoot is not a Git worktree: ${(probe.stderr ?? Buffer.alloc(0)).toString('utf8').trim()}`,
    );
  const top = realpathSync(probe.stdout.toString('utf8').trim());
  if (top !== resolved)
    throw new Error(
      `repositoryRoot must be the Git top-level directory: ${resolved} != ${top}`,
    );
  return resolved;
}

/** Enumerate regular tracked blobs under a repository-relative prefix. */
function listTreeBlobs(
  root: string,
  revision: string,
  prefix: string,
): GitTreeBlob[] {
  assertFullCommit(revision);
  const result = spawnSync(
    'git',
    [
      '--no-pager',
      '--no-replace-objects',
      '-c',
      'core.fsmonitor=false',
      '-c',
      'core.untrackedcache=false',
      'ls-tree',
      '-r',
      '-z',
      '--full-tree',
      revision,
      '--',
      prefix,
    ],
    {
      cwd: root,
      shell: false,
      env: gitEnvironment(),
      maxBuffer: 64 * 1024 * 1024,
    },
  );
  if (result.status !== 0)
    throw new Error(
      `git ls-tree failed (${revision}:${prefix}): ${(result.stderr ?? Buffer.alloc(0)).toString('utf8').trim()}`,
    );
  const blobs: GitTreeBlob[] = [];
  for (const record of (result.stdout ?? Buffer.alloc(0))
    .toString('utf8')
    .split('\0')) {
    if (record.length === 0) continue;
    const tab = record.indexOf('\t');
    if (tab < 0) throw new Error(`malformed git tree entry: ${record}`);
    const [mode, type, object] = record.slice(0, tab).split(' ');
    const file = record.slice(tab + 1);
    if (!mode || !type || !object)
      throw new Error(`malformed git tree entry: ${record}`);
    if (type !== 'blob' || (mode !== '100644' && mode !== '100755'))
      throw new Error(`dataset entry is not a regular tracked file: ${file}`);
    blobs.push({ path: file, object });
  }
  return blobs;
}

/**
 * Materialize one candidate's dataset tree into an isolated temporary
 * directory so the canonical loader sees exact candidate bytes rather than the
 * working tree. The caller owns the returned directory and must remove it.
 */
/**
 * Reject any dataset tree path that could escape the materialization root
 * before a single directory or file is created. Git tree entries are regular
 * files today, but this boundary does not rely on that.
 */
export function materializedDatasetComponents(relativePath: string): string[] {
  const components = relativePath.split('/');
  if (
    components.length === 0 ||
    components.some(
      (component) =>
        component.length === 0 ||
        component === '.' ||
        component === '..' ||
        component.includes('\\') ||
        component.includes('\0'),
    )
  )
    throw new Error(`unsafe dataset tree path: ${relativePath}`);
  return components;
}

function materializeCandidateDataset(
  root: string,
  revision: string,
  datasetPath: string,
): { root: string; files: readonly string[] } {
  const directory = mkdtempSync(join(tmpdir(), 'insights-promotion-dataset-'));
  const prefix = `${datasetPath}/`;
  const blobs = listTreeBlobs(root, revision, datasetPath);
  const files: string[] = [];
  try {
    for (const blob of blobs) {
      if (!blob.path.startsWith(prefix))
        throw new Error(`unexpected dataset path: ${blob.path}`);
      const relativePath = blob.path.slice(prefix.length);
      if (relativePath.length === 0)
        throw new Error(`unexpected dataset path: ${blob.path}`);
      const components = materializedDatasetComponents(relativePath);
      const target = join(directory, ...components);
      const contained = relative(directory, target);
      if (
        contained.length === 0 ||
        contained.startsWith('..') ||
        isAbsolute(contained)
      )
        throw new Error(`dataset tree path escapes its root: ${blob.path}`);
      mkdirSync(dirname(target), { recursive: true });
      writeFileSync(target, readBlobAt(root, revision, blob.path), {
        mode: 0o600,
      });
      files.push(relativePath);
    }
    if (files.length === 0)
      throw new Error(`dataset tree is empty: ${datasetPath}`);
    return { root: directory, files: files.sort(comparePaths) };
  } catch (error) {
    rmSync(directory, { recursive: true, force: true });
    throw error;
  }
}

function assertCandidateDatasetSchema(
  root: string,
  revision: string,
  datasetPath: string,
): void {
  const schemaPath = `${datasetPath}/schema/contract.schema.json`;
  const actual = sha256Hex(readBlobAt(root, revision, schemaPath));
  if (actual !== VALIDATE_DOCUMENT_SCHEMA_SHA256)
    throw new Error(
      `candidate dataset schema does not match the loaded validator schema: ${schemaPath}`,
    );
}

const TARGET_BINDING_REPORT_KEYS = [
  'kind',
  'schemaVersion',
  'channel',
  'metadataVersion',
  'metadataSha256',
  'metadataDigestKind',
  'datasetDigest',
  'limitations',
  'summary',
  'targets',
] as const;

function assertTargetBindingContents(
  bytes: Uint8Array,
  target: PromotionTarget,
  binding: TargetBindingReport,
  attested: boolean,
): void {
  const record = parseJsonObject(bytes, 'target binding');
  const requireEqual = (key: string, expected: string): void => {
    if (record[key] !== expected)
      fail(
        'TARGET_BINDING_MISMATCH',
        `target binding ${key} does not match the exact promotion target`,
        [String(record[key]), expected],
      );
  };
  const hasTargetWrapper = ['repository', 'candidateBranch', 'baseBranch'].some(
    (key) => Object.hasOwn(record, key),
  );
  if (hasTargetWrapper || !attested) {
    requireEqual('repository', target.repository);
    requireEqual('candidateBranch', target.candidateBranch);
    requireEqual('baseBranch', target.baseBranch);
  }
  requireEqual('channel', target.channel);
  const candidate =
    record.binding !== undefined && typeof record.binding === 'object'
      ? record.binding
      : Object.fromEntries(
          TARGET_BINDING_REPORT_KEYS.map((key) => [key, record[key]]),
        );
  let equal = false;
  try {
    equal = canonicalJson(candidate) === canonicalJson(binding);
  } catch {
    equal = false;
  }
  if (!equal)
    fail(
      'TARGET_BINDING_MISMATCH',
      'target binding must canonically equal the derived target-binding report',
    );
}

const SOURCE_FILES: Record<string, true> = {
  'build.gradle': true,
  'build.gradle.kts': true,
  'settings.gradle': true,
  'settings.gradle.kts': true,
  'gradle.properties': true,
  gradlew: true,
  'gradlew.bat': true,
  '.gitmodules': true,
  'package.json': true,
  'bun.lock': true,
  'bunfig.toml': true,
  '.npmrc': true,
  'tsconfig.json': true,
};

const SOURCE_DIRECTORIES = [
  'patches/',
  'extensions/',
  'gradle/',
  'build-logic/',
  'buildSrc/',
  'scripts/insights/',
  'tools/insights-review/',
] as const;

function classify(
  file: string,
  options: {
    metadataPath: string;
    bundlePath: string;
    targetBindingPath: string;
    promptPath: string;
    schemaPath: string;
    modelConfigPath: string;
    policyPath: string;
    datasetPath: string;
    registryPaths: readonly string[];
  },
): PromotionInputKind | null {
  if (file === options.metadataPath) return 'compiled-metadata';
  if (file === options.bundlePath) return 'bundle';
  if (file === options.targetBindingPath) return 'artifact-evidence';
  if (file === options.promptPath) return 'prompt';
  if (file === options.schemaPath) return 'schema';
  if (file === options.modelConfigPath) return 'model-config';
  if (file === options.policyPath) return 'policy';
  if (options.registryPaths.includes(file)) return 'registry';
  if (Object.hasOwn(SOURCE_FILES, file)) return 'source';
  if (SOURCE_DIRECTORIES.some((directory) => file.startsWith(directory)))
    return 'source';
  if (file.startsWith(`${options.datasetPath}/`)) return 'research-delta';
  if (file.startsWith('prompts/')) return 'research-delta';
  if (
    file.startsWith('.github/workflows/') ||
    file.startsWith('.github/actions/')
  )
    return 'workflow';
  return null;
}

function resolveRef(root: string, branch: string, label: string): string {
  try {
    return resolveBranch(root, branch);
  } catch (error) {
    return fail(
      'REF_RESOLUTION_FAILED',
      `${label} could not be resolved exactly: ${errorMessage(error)}`,
    );
  }
}

function pinned(actual: string, expected: unknown, label: string): void {
  if (expected === undefined) fail('REF_INVALID', `${label} pin is required`);
  if (typeof expected !== 'string')
    fail('REF_INVALID', `${label} must be a full 40-hex commit SHA`);
  const commit = (() => {
    try {
      return assertFullCommit(expected);
    } catch (error) {
      return fail('REF_INVALID', `${label}: ${errorMessage(error)}`);
    }
  })();
  if (actual !== commit)
    fail('REF_MOVED', `${label} moved from ${commit} to ${actual}`);
}

/**
 * Derive the complete trusted candidate input set for one `dev` -> `main`
 * candidate. The candidate must be a descendant of the base; every fixed
 * lookup and every relevant changed path must be present and pinnable at the
 * candidate; and target bindings must describe exactly this target.
 */
export function derivePromotionCandidateInputs(
  options: PromotionInputDerivationOptions,
): DerivedPromotionCandidateInputs {
  if (options === null || typeof options !== 'object')
    fail('INVALID_OPTIONS', 'derivation options must be an object');
  const root = assertRepositoryRoot(
    nonEmpty(options.repositoryRoot, 'repositoryRoot'),
  );
  const target = normalizeTarget(options.target);
  const metadataPath = path(options.metadataPath, 'metadataPath');
  const bundlePath = path(options.bundlePath, 'bundlePath');
  const targetBindingPath = path(
    options.targetBindingPath,
    'targetBindingPath',
  );
  const promptPath = path(options.promptPath, 'promptPath');
  const schemaPath = path(options.schemaPath, 'schemaPath');
  const modelConfigPath = path(options.modelConfigPath, 'modelConfigPath');
  const policyPath = path(options.policyPath, 'policyPath');
  const datasetPath = path(options.datasetPath ?? 'insights', 'datasetPath');
  const bundleVersion = nonEmpty(options.bundleVersion, 'bundleVersion');
  if (policyPath !== `${datasetPath}/policy/enforcement.json`)
    fail(
      'INVALID_OPTIONS',
      `policyPath must be the canonical enforcement policy: ${datasetPath}/policy/enforcement.json`,
    );
  const registryPaths = (
    options.registryPaths ?? [
      `${datasetPath}/registry/providers.json`,
      `${datasetPath}/registry/implementations.json`,
      `${datasetPath}/registry/taxonomy.json`,
    ]
  ).map((entry, index) => path(entry, `registryPaths[${index}]`));
  if (registryPaths.length === 0)
    fail('INVALID_OPTIONS', 'registryPaths must be non-empty');
  if (new Set(registryPaths).size !== registryPaths.length)
    fail('INVALID_OPTIONS', 'registryPaths contains duplicates');
  if (
    registryPaths.some((entry) => !entry.startsWith(`${datasetPath}/registry/`))
  )
    fail(
      'INVALID_OPTIONS',
      `registryPaths must be canonical files under ${datasetPath}/registry/`,
    );
  if (options.source === null || typeof options.source !== 'object')
    fail('INVALID_OPTIONS', 'source selection is required');
  const requiredPaths = options.source.requiredPaths.map((entry, index) =>
    path(entry, `source.requiredPaths[${index}]`),
  );
  const sharedDirectories = options.source.sharedDirectories.map(
    (entry, index) => path(entry, `source.sharedDirectories[${index}]`),
  );
  if (requiredPaths.length === 0 || sharedDirectories.length === 0)
    fail(
      'INVALID_OPTIONS',
      'source.requiredPaths and source.sharedDirectories must be non-empty',
    );

  const queue =
    options.queueContext === undefined
      ? undefined
      : { ...options.queueContext };
  if (
    queue &&
    (queue.kind !== 'merge-group' || !isPromotionQueueRef(queue.queueRef))
  )
    fail('REF_INVALID', 'invalid merge-group queue context or queue ref');
  if (options.queueContext !== undefined && !queue)
    fail('REF_INVALID', 'invalid merge-group queue context');
  if (
    queue &&
    (target.candidateBranch !== 'dev' || target.baseBranch !== 'main')
  )
    fail('REF_INVALID', 'merge-group context requires dev and main branches');
  const candidateRevision = resolveRef(
    root,
    queue?.queueRef ?? target.candidateBranch,
    'candidate branch',
  );
  const baseRevision = resolveRef(root, target.baseBranch, 'base branch');
  const sourceRevision = queue
    ? resolveRef(root, target.candidateBranch, 'source branch')
    : candidateRevision;
  if (queue) {
    pinned(
      candidateRevision,
      queue.candidateRevision,
      'queue candidate revision',
    );
    pinned(baseRevision, queue.baseRevision, 'queue base revision');
    pinned(sourceRevision, queue.sourceRevision, 'queue source revision');
  }
  pinned(
    candidateRevision,
    options.expectedCandidateRevision,
    'candidate revision',
  );
  pinned(baseRevision, options.expectedBaseRevision, 'base revision');
  if (!commitExists(root, candidateRevision))
    fail('REF_INVALID', 'candidate revision is not a commit');
  if (!commitExists(root, baseRevision))
    fail('REF_INVALID', 'base revision is not a commit');
  if (candidateRevision === baseRevision)
    fail('NO_CANDIDATE_DELTA', 'candidate and base revisions are identical');
  let descends: boolean;
  try {
    descends = isAncestor(root, baseRevision, candidateRevision);
  } catch (error) {
    return fail(
      'REF_INVALID',
      `candidate ancestry could not be verified: ${errorMessage(error)}`,
    );
  }
  if (!descends)
    fail('NOT_ANCESTOR', 'candidate does not descend from the base revision');
  if (queue) {
    let sourceDescends: boolean;
    try {
      sourceDescends = isAncestor(root, sourceRevision, candidateRevision);
    } catch (error) {
      return fail(
        'REF_INVALID',
        `source ancestry could not be verified: ${errorMessage(error)}`,
      );
    }
    if (!sourceDescends)
      fail(
        'NOT_ANCESTOR',
        'queue candidate does not descend from the source revision',
      );
  }

  const changedPaths = diffPaths(root, baseRevision, candidateRevision);
  if (changedPaths.length === 0)
    fail('NO_CANDIDATE_DELTA', 'candidate has no changed paths');

  // Check selected immutable blobs before source closure or dataset loading can
  // read them using the ordinary, larger input limits. An added path's base
  // absence is established by the exact revision diff, not by a failed read.
  const selected = options.reviewEvidencePaths ?? [];
  if (!Array.isArray(selected) || selected.length > 128)
    fail('INVALID_OPTIONS', 'review evidence exceeds the file limit');
  const selectedPaths = new Set<string>();
  const preflightEvidence: Array<{
    path: string;
    candidateSha256: string;
    baseSha256?: string;
  }> = [];
  let reviewEvidenceBytes = 0;
  for (const [index, value] of selected.entries()) {
    const file = path(value, `reviewEvidencePaths[${index}]`);
    if (selectedPaths.has(file))
      fail('INVALID_OPTIONS', `duplicate review evidence path: ${file}`);
    selectedPaths.add(file);
    const added = changedPaths.some(
      (change) => change.path === file && change.change === 'added',
    );
    let candidateBytes: Uint8Array;
    let baseBytes: Uint8Array | undefined;
    try {
      candidateBytes = readBlobAtBounded(
        root,
        candidateRevision,
        file,
        MAX_REVIEW_EVIDENCE_BYTES - reviewEvidenceBytes,
      );
      if (!added)
        baseBytes = readBlobAtBounded(
          root,
          baseRevision,
          file,
          MAX_REVIEW_EVIDENCE_BYTES -
            reviewEvidenceBytes -
            candidateBytes.byteLength,
        );
    } catch (error) {
      return fail(
        'MISSING_REQUIRED_INPUT',
        `review evidence is unavailable: ${file}: ${errorMessage(error)}`,
      );
    }
    reviewEvidenceBytes +=
      candidateBytes.byteLength + (baseBytes?.byteLength ?? 0);
    preflightEvidence.push({
      path: file,
      candidateSha256: sha256Hex(candidateBytes),
      ...(baseBytes === undefined ? {} : { baseSha256: sha256Hex(baseBytes) }),
    });
  }

  if (
    !options.buildArtifacts &&
    (queue || options.controlledTestOnlyGitBuild !== true)
  )
    fail('BUNDLE_INVALID', 'authenticated build artifacts are required');
  const build = options.buildArtifacts
    ? snapshotBuildArtifacts(options.buildArtifacts, target, candidateRevision)
    : null;
  if (
    build &&
    (build.statement.bundle.path !== bundlePath ||
      build.statement.metadata.path !== metadataPath ||
      build.statement.targetBinding.path !== targetBindingPath)
  )
    fail(
      'BUNDLE_INVALID',
      'attested build output paths do not match the configured inputs',
    );

  const classification = {
    metadataPath,
    bundlePath,
    targetBindingPath,
    promptPath,
    schemaPath,
    modelConfigPath,
    policyPath,
    datasetPath,
    registryPaths,
  };
  const readRequired = (file: string, label: string): Uint8Array => {
    const output = build?.files.get(file);
    if (output) return output;
    try {
      return readBlobAt(root, candidateRevision, file);
    } catch (error) {
      return fail(
        'MISSING_REQUIRED_INPUT',
        `${label} is unavailable at the candidate: ${file}: ${errorMessage(error)}`,
      );
    }
  };

  const metadataBytes = readRequired(metadataPath, 'compiled metadata');
  const bundleBytes = readRequired(bundlePath, 'compiled bundle');
  const targetBindingBytes = readRequired(targetBindingPath, 'target binding');
  let inventory: MetadataInventory;
  try {
    inventory = parseMetadata(metadataBytes);
  } catch (error) {
    return fail(
      'METADATA_INVALID',
      `compiled metadata is invalid: ${errorMessage(error)}`,
    );
  }
  const parsedBundleVersion =
    build?.statement.bundle.version ??
    parseBundleVersion(bundleBytes, 'bundle');
  if (parsedBundleVersion !== bundleVersion)
    fail(
      'BUNDLE_VERSION_MISMATCH',
      'bundle version does not match the supplied version',
      [parsedBundleVersion, bundleVersion],
    );
  if (inventory.version !== parsedBundleVersion)
    fail(
      'BUNDLE_VERSION_MISMATCH',
      'compiled metadata version does not match the bundle version',
      [inventory.version, parsedBundleVersion],
    );

  const inputs = new Map<string, PromotionInput>();
  const removedInputs = new Map<string, PromotionInput>();
  const addInput = (file: string, kind: PromotionInputKind, sha256: string) => {
    const existing = inputs.get(file);
    if (existing) {
      if (existing.kind !== kind)
        fail(
          'INVALID_OPTIONS',
          `relevance classification conflict for ${file}`,
          [existing.kind, kind],
        );
      return;
    }
    inputs.set(file, { path: file, kind, sha256 });
  };

  const metadataSha256 = sha256Hex(metadataBytes);
  const bundleSha256 = sha256Hex(bundleBytes);
  const targetBindingSha256 = sha256Hex(targetBindingBytes);
  addInput(metadataPath, 'compiled-metadata', metadataSha256);
  addInput(bundlePath, 'bundle', bundleSha256);
  addInput(targetBindingPath, 'artifact-evidence', targetBindingSha256);

  const fixed: Array<[string, PromotionInputKind, string]> = [
    [promptPath, 'prompt', 'prompt policy'],
    [schemaPath, 'schema', 'schema policy'],
    [modelConfigPath, 'model-config', 'model config'],
    [policyPath, 'policy', 'enforcement policy'],
    ...registryPaths.map((file): [string, PromotionInputKind, string] => [
      file,
      'registry',
      'registry input',
    ]),
  ];
  for (const [file, kind, label] of fixed)
    addInput(file, kind, sha256Hex(readRequired(file, label)));

  let sourceClosure: SourceClosure;
  try {
    sourceClosure = calculateSourceClosure({
      repositoryRoot: root,
      revision: candidateRevision,
      requiredPaths,
      sharedDirectories,
    });
  } catch (error) {
    return fail(
      'SOURCE_COVERAGE_INCOMPLETE',
      `source closure could not be calculated: ${errorMessage(error)}`,
    );
  }
  // fingerprints.ts owns closure selection; verify its revision and re-hash
  // every selected path through the hardened readBlobAt environment before the
  // manifest can influence the reviewed-input or source-closure fingerprints.
  if (sourceClosure.revision !== candidateRevision)
    fail(
      'SOURCE_COVERAGE_INCOMPLETE',
      'source closure revision is not the candidate',
    );
  if (sourceClosure.manifest.length === 0)
    fail('SOURCE_COVERAGE_INCOMPLETE', 'source closure is empty');
  for (const entry of sourceClosure.manifest) {
    let actual: string;
    try {
      actual = sha256Hex(readBlobAt(root, candidateRevision, entry.path));
    } catch (error) {
      return fail(
        'SOURCE_COVERAGE_INCOMPLETE',
        `source closure path is unreadable: ${entry.path}: ${errorMessage(error)}`,
      );
    }
    if (actual !== entry.sha256)
      fail(
        'SOURCE_COVERAGE_INCOMPLETE',
        `source closure digest does not match the exact candidate bytes: ${entry.path}`,
        [entry.sha256, actual],
      );
    addInput(entry.path, 'source', entry.sha256);
  }
  const sourcePaths = new Set(
    sourceClosure.manifest.map((entry) => entry.path),
  );
  const sourceFingerprint = promotionRelevantInputFingerprint(
    sourceClosure.manifest.map((entry) => ({
      path: entry.path,
      kind: 'source' as const,
      sha256: entry.sha256,
    })),
  );

  const relevantChangedPaths: string[] = [];
  for (const change of changedPaths) {
    const kind = classify(change.path, classification);
    if (kind === null) continue;
    relevantChangedPaths.push(change.path);
    if (change.change === 'deleted') {
      if (kind !== 'source' && kind !== 'research-delta' && kind !== 'workflow')
        fail(
          'DELETED_RELEVANT_INPUT',
          `required input was deleted and cannot be promoted: ${change.path}`,
        );
      if (removedInputs.has(change.path) || inputs.has(change.path))
        fail(
          'INVALID_OPTIONS',
          `deleted input conflicts with another input: ${change.path}`,
        );
      let baseBytes: Uint8Array;
      try {
        baseBytes = readBlobAt(root, baseRevision, change.path);
      } catch (error) {
        return fail(
          'DELETED_RELEVANT_INPUT',
          `deleted input is missing from the base revision: ${change.path}: ${errorMessage(error)}`,
        );
      }
      removedInputs.set(change.path, {
        path: change.path,
        kind,
        sha256: sha256Hex(baseBytes),
        deleted: true,
      });
      continue;
    }
    if (kind === 'source' && !sourcePaths.has(change.path))
      fail(
        'SOURCE_COVERAGE_INCOMPLETE',
        `changed source is not covered by the source closure: ${change.path}`,
      );
    if (build?.files.has(change.path)) {
      const gitDigest = sha256Hex(
        readBlobAt(root, candidateRevision, change.path),
      );
      if (gitDigest !== inputs.get(change.path)?.sha256)
        fail(
          'SOURCE_COVERAGE_INCOMPLETE',
          `changed Git input conflicts with an attested build output: ${change.path}`,
        );
    }
    if (!inputs.has(change.path)) {
      const bytes = readRequired(change.path, `relevant changed input`);
      addInput(change.path, kind, sha256Hex(bytes));
    }
  }
  for (const relevant of relevantChangedPaths)
    if (!inputs.has(relevant) && !removedInputs.has(relevant))
      fail(
        'SOURCE_COVERAGE_INCOMPLETE',
        `relevant changed path is not covered by candidate inputs: ${relevant}`,
      );

  const materialized = materializeCandidateDataset(
    root,
    candidateRevision,
    datasetPath,
  );
  let targetBindings: TargetBindingReport;
  try {
    assertCandidateDatasetSchema(root, candidateRevision, datasetPath);
    for (const file of materialized.files) {
      if (
        file.endsWith('.json') &&
        (file.startsWith('registry/') || file.startsWith('apps/'))
      ) {
        let document: unknown;
        try {
          document = JSON.parse(
            readFileSync(join(materialized.root, ...file.split('/')), 'utf8'),
          );
        } catch (error) {
          throw new Error(`${file}: invalid JSON (${errorMessage(error)})`);
        }
        validateDocument(document);
      }
    }
    const dataset = loadDataset(materialized.root);
    targetBindings = deriveTargetBindings(
      dataset,
      inventory,
      promotionChannel(target.channel),
      metadataSha256,
    );
  } catch (error) {
    return fail(
      'DATASET_INVALID',
      `candidate dataset or target bindings are invalid: ${errorMessage(error)}`,
    );
  } finally {
    rmSync(materialized.root, { recursive: true, force: true });
  }
  if (
    targetBindings.channel !== target.channel ||
    targetBindings.metadataSha256 !== metadataSha256 ||
    targetBindings.metadataVersion !== inventory.version
  )
    fail(
      'TARGET_BINDINGS_MISMATCH',
      'derived target bindings do not describe this exact target and metadata',
    );

  assertTargetBindingContents(
    targetBindingBytes,
    target,
    targetBindings,
    build !== null,
  );

  const sortedInputs = [...inputs.values()].sort((a, b) =>
    comparePaths(a.path, b.path),
  );
  if (!sortedInputs.some((entry) => entry.kind === 'source'))
    fail('SOURCE_COVERAGE_INCOMPLETE', 'candidate source closure is empty');

  const reviewEvidence: PromotionReviewEvidencePin[] = [];
  for (const evidence of preflightEvidence) {
    const file = evidence.path;
    const input = inputs.get(file);
    if (!input || !isPromotionReviewEvidencePath(file, input.kind, datasetPath))
      fail(
        'INVALID_OPTIONS',
        `review evidence is not a pinned source or dataset input: ${file}`,
      );
    if (evidence.candidateSha256 !== input.sha256)
      fail(
        'SOURCE_COVERAGE_INCOMPLETE',
        `review evidence candidate digest mismatch: ${file}`,
      );
    reviewEvidence.push({
      path: file,
      baseRevision,
      base:
        evidence.baseSha256 === undefined
          ? { status: 'absent' }
          : { status: 'present', sha256: evidence.baseSha256 },
      candidateRevision,
      candidateSha256: input.sha256,
    });
  }

  // Re-resolve and re-check ancestry after all reads so a ref that moved while
  // inputs were being pinned can never be reported as the original candidate.
  const finalCandidate = resolveRef(
    root,
    queue?.queueRef ?? target.candidateBranch,
    'candidate branch',
  );
  const finalBase = resolveRef(root, target.baseBranch, 'base branch');
  const finalSource = queue
    ? resolveRef(root, target.candidateBranch, 'source branch')
    : sourceRevision;
  if (
    finalCandidate !== candidateRevision ||
    finalBase !== baseRevision ||
    finalSource !== sourceRevision
  )
    fail('REF_MOVED', 'protected refs moved before candidate inputs completed');
  let stillDescends: boolean;
  try {
    stillDescends = isAncestor(root, baseRevision, candidateRevision);
  } catch (error) {
    return fail(
      'REF_INVALID',
      `candidate ancestry could not be rechecked: ${errorMessage(error)}`,
    );
  }
  if (!stillDescends)
    fail('NOT_ANCESTOR', 'candidate no longer descends from the base revision');

  return Object.freeze({
    target,
    candidateRevision,
    baseRevision,
    buildOrigin: build
      ? ('attested' as const)
      : ('controlled-test-git' as const),
    changedPaths: Object.freeze(changedPaths.map((entry) => ({ ...entry }))),
    relevantChangedPaths: Object.freeze(
      relevantChangedPaths.sort(comparePaths),
    ),
    inputs: Object.freeze(sortedInputs.map((entry) => ({ ...entry }))),
    removedInputs: Object.freeze(
      [...removedInputs.values()]
        .sort((a, b) => comparePaths(a.path, b.path))
        .map((entry) => ({ ...entry })),
    ),
    reviewEvidence: Object.freeze(
      reviewEvidence.map((entry) => Object.freeze(entry)),
    ),
    metadata: Object.freeze({
      path: metadataPath,
      sha256: metadataSha256,
      version: inventory.version,
    }),
    bundle: Object.freeze({
      path: bundlePath,
      version: parsedBundleVersion,
      sha256: bundleSha256,
    }),
    targetBinding: Object.freeze({
      path: targetBindingPath,
      sha256: targetBindingSha256,
    }),
    metadataFile: Object.freeze({
      path: metadataPath,
      kind: 'compiled-metadata',
      sha256: metadataSha256,
      bytes: metadataBytes,
      version: inventory.version,
    }),
    bundleFile: Object.freeze({
      path: bundlePath,
      kind: 'bundle',
      sha256: bundleSha256,
      bytes: bundleBytes,
      version: parsedBundleVersion,
    }),
    targetBindingFile: Object.freeze({
      path: targetBindingPath,
      kind: 'artifact-evidence',
      sha256: targetBindingSha256,
      bytes: targetBindingBytes,
    }),
    sourceClosure: Object.freeze({
      paths: Object.freeze(sourceClosure.manifest.map((entry) => entry.path)),
      fingerprint: sourceFingerprint,
      provenance: 'trusted-read-only-resolver' as const,
      completeness: 'unverified' as const,
    }),
    targetBindings,
    inventory,
    coverageTargets: Object.freeze(coverageTargets(inventory)),
  });
}

/** Independently supplied base build and its trusted target and revision pins. */
export interface PromotionBaseBuildArtifacts {
  readonly artifacts: PromotionBuildArtifactInput;
  readonly expectedTarget: PromotionTarget;
  readonly expectedBaseRevision: string;
}

/** Read-only laptop/filesystem resolver for the pure producer contract. */
export function createGitPromotionProducerResolver(
  repositoryRoot: string,
  repository: string,
  buildArtifacts?: PromotionBuildArtifactInput,
  baseBuild?: PromotionBaseBuildArtifacts,
): PromotionProducerResolver {
  const root = assertRepositoryRoot(nonEmpty(repositoryRoot, 'repositoryRoot'));
  const name = nonEmpty(repository, 'repository');
  const storedBuild = buildArtifacts
    ? structuredClone(buildArtifacts)
    : undefined;
  if (storedBuild && storedBuild.enrollment.target.repository !== name)
    fail(
      'BUNDLE_INVALID',
      'build authority repository does not match resolver',
    );
  const storedSnapshot = storedBuild
    ? snapshotBuildArtifacts(
        storedBuild,
        storedBuild.enrollment.target,
        storedBuild.statement.candidateRevision,
      )
    : undefined;
  const storedBase = baseBuild
    ? structuredClone(baseBuild.artifacts)
    : undefined;
  if (baseBuild) {
    if (baseBuild.expectedTarget.repository !== name)
      fail('BUNDLE_INVALID', 'base build target does not match resolver');
    if (
      resolveBranch(root, baseBuild.expectedTarget.baseBranch) !==
      baseBuild.expectedBaseRevision
    )
      fail('REF_MOVED', 'base build revision does not match the base branch');
    verifyPromotionBuildArtifacts({
      ...storedBase!,
      expectedTarget: baseBuild.expectedTarget,
      expectedCandidateRevision: baseBuild.expectedBaseRevision,
    });
    if (storedBuild)
      verifyPromotionBuildArtifacts({
        ...storedBuild,
        expectedTarget: baseBuild.expectedTarget,
        expectedCandidateRevision: storedBuild.statement.candidateRevision,
      });
  }
  return {
    repository: name,
    ...(storedBuild
      ? { readBuildArtifacts: () => structuredClone(storedBuild) }
      : {}),
    ...(storedBase
      ? { readBaseBuildArtifacts: () => structuredClone(storedBase) }
      : {}),
    resolveBranch(branch) {
      return resolveBranch(root, branch);
    },
    isAncestor(ancestor, descendant) {
      return isAncestor(root, ancestor, descendant);
    },
    readBaseBlob(revision, file) {
      return readBlobAt(root, revision, file);
    },
    isAdded(base, candidate, file) {
      if (!isAncestor(root, base, candidate))
        throw new Error('candidate does not descend from base');
      if (!blobExistsAt(root, candidate, file))
        throw new Error('candidate evidence is not a regular file');
      return diffPaths(root, base, candidate).some(
        (change) => change.path === file && change.change === 'added',
      );
    },
    readBlob(revision, file) {
      if (storedSnapshot && storedSnapshot.files.has(file)) {
        if (revision !== storedSnapshot.statement.candidateRevision)
          fail('REF_MOVED', 'build artifacts belong to a different candidate');
        return Uint8Array.from(storedSnapshot.files.get(file)!);
      }
      return readBlobAt(root, revision, file);
    },
    readBlobBounded(revision, file, maxBytes) {
      if (storedSnapshot && storedSnapshot.files.has(file)) {
        if (revision !== storedSnapshot.statement.candidateRevision)
          fail('REF_MOVED', 'build artifacts belong to a different candidate');
        const bytes = storedSnapshot.files.get(file)!;
        if (bytes.byteLength > maxBytes)
          throw new Error('blob exceeds byte limit');
        return Uint8Array.from(bytes);
      }
      return readBlobAtBounded(root, revision, file, maxBytes);
    },
  };
}

export interface PromotionValidatorAdapterOptions {
  readonly repositoryRoot: string;
  readonly datasetPath?: string;
  readonly buildArtifacts?: PromotionBuildArtifactInput;
  /** Offline fixtures only; never use for production report validation. */
  readonly controlledTestOnlyGitBuild?: boolean;
  /**
   * Repository-relative or absolute files whose exact bytes define this
   * validator's implementation identity. They must be trusted local tool
   * sources, never candidate content.
   */
  readonly validatorSourcePaths: readonly string[];
  readonly expectedValidatorVersion?: string;
  readonly expectedValidatorDigest?: string;
  /** Defaults to true: a missing enforcement policy blocks validation. */
  readonly requirePolicy?: boolean;
}

function validatorIdentity(
  root: string,
  sourcePaths: readonly string[],
): { version: string; digest: string; files: readonly string[] } {
  if (sourcePaths.length === 0)
    fail(
      'INVALID_OPTIONS',
      'validatorSourcePaths must name at least one implementation file',
    );
  const seen = new Set<string>();
  const entries = sourcePaths.map((file, index) => {
    if (typeof file !== 'string' || file.length === 0)
      fail('INVALID_OPTIONS', `validatorSourcePaths[${index}] is invalid`);
    const absolute = isAbsolute(file) ? file : join(root, file);
    const key = absolute;
    if (seen.has(key))
      fail('INVALID_OPTIONS', `duplicate validator source: ${file}`);
    seen.add(key);
    let bytes: Uint8Array;
    try {
      bytes = readFileSync(absolute);
    } catch (error) {
      return fail(
        'VALIDATOR_IDENTITY_MISMATCH',
        `validator source is unreadable: ${file}: ${errorMessage(error)}`,
      );
    }
    return { path: file, sha256: sha256Hex(bytes) };
  });
  entries.sort((a, b) => comparePaths(a.path, b.path));
  const digest = sha256Hex(
    canonicalJson({
      schemaVersion: PROMOTION_INPUTS_SCHEMA_VERSION,
      kind: 'insights-promotion-validator-implementation',
      version: PROMOTION_VALIDATOR_VERSION,
      files: entries,
    }),
  );
  return {
    version: PROMOTION_VALIDATOR_VERSION,
    digest,
    files: entries.map((entry) => entry.path),
  };
}

type ValidationStatus = 'passed' | 'failed' | 'blocked' | 'error';

interface ValidationPolicyState {
  readonly status: 'verified' | 'missing' | 'mismatch' | 'invalid';
  readonly fingerprint: string | null;
  readonly reason: string | null;
}

function validationResult(
  status: ValidationStatus,
  version: string,
  digest: string,
  payload: Record<string, unknown>,
): PromotionValidationResult {
  const resultDigest = sha256Hex(
    canonicalJson({
      schemaVersion: PROMOTION_INPUTS_SCHEMA_VERSION,
      kind: 'insights-promotion-validation-result',
      status,
      validatorVersion: version,
      validatorDigest: digest,
      ...payload,
    }),
  );
  return {
    status,
    validatorVersion: version,
    validatorDigest: digest,
    resultDigest,
  };
}

/** Producer-compatible adapter whose validation is synchronous. */
export interface SynchronousPromotionValidatorAdapter extends PromotionValidatorAdapter {
  validate(input: PromotionValidatorInput): PromotionValidationResult;
}

/**
 * Deterministic validator adapter over the canonical metadata parser, dataset
 * loader, document validator, target-binding derivation and enforcement-policy
 * verification. The implementation digest is recomputed from actual trusted
 * source bytes (optionally pinned); each result digest is computed over the
 * normalized validation output. A caller cannot assert a passing result or an
 * arbitrary validator identity: the producer checks both against this adapter.
 */
export function createPromotionValidatorAdapter(
  options: PromotionValidatorAdapterOptions,
): SynchronousPromotionValidatorAdapter {
  if (options === null || typeof options !== 'object')
    fail('INVALID_OPTIONS', 'validator options must be an object');
  const root = assertRepositoryRoot(
    nonEmpty(options.repositoryRoot, 'repositoryRoot'),
  );
  const datasetPath = path(options.datasetPath ?? 'insights', 'datasetPath');
  const requirePolicy = options.requirePolicy ?? true;
  const buildArtifacts = options.buildArtifacts
    ? structuredClone(options.buildArtifacts)
    : undefined;
  const controlledTestOnlyGitBuild =
    options.controlledTestOnlyGitBuild === true;
  const identity = validatorIdentity(root, options.validatorSourcePaths);
  if (
    options.expectedValidatorVersion !== undefined &&
    options.expectedValidatorVersion !== identity.version
  )
    fail(
      'VALIDATOR_IDENTITY_MISMATCH',
      'validator version does not match the pinned identity',
      [options.expectedValidatorVersion, identity.version],
    );
  if (options.expectedValidatorDigest !== undefined) {
    const expected = digest(
      options.expectedValidatorDigest,
      'expectedValidatorDigest',
    );
    if (expected !== identity.digest)
      fail(
        'VALIDATOR_IDENTITY_MISMATCH',
        'validator implementation digest does not match the pinned identity',
        [expected, identity.digest],
      );
  }

  return {
    version: identity.version,
    digest: identity.digest,
    validate(input: PromotionValidatorInput): PromotionValidationResult {
      const reasons: string[] = [];
      let status: ValidationStatus = 'passed';
      let metadataVersion: string | null = null;
      let metadataSha256 = input.metadata?.sha256 ?? null;
      let bundleSha256 = input.bundle?.sha256 ?? null;
      let bundleVersion: string | null = null;
      let targetBindingSha256 = input.targetBinding?.sha256 ?? null;
      let targetBindings: TargetBindingReport | null = null;
      let policyState: ValidationPolicyState = {
        status: 'missing',
        fingerprint: null,
        reason: 'policy inspection did not run',
      };
      let artifact: { root: string; files: readonly string[] } | null = null;

      const observe = (failure: string): void => {
        reasons.push(failure);
        status = 'failed';
      };

      try {
        if (
          input === null ||
          typeof input !== 'object' ||
          input.target === null ||
          typeof input.target !== 'object'
        )
          throw new Error('validator input is malformed');
        const candidateRevision = assertFullCommit(input.candidateRevision);
        assertFullCommit(input.baseRevision);
        if (!buildArtifacts && !controlledTestOnlyGitBuild)
          throw new Error('authenticated build artifacts are required');
        const build = buildArtifacts
          ? snapshotBuildArtifacts(
              buildArtifacts,
              input.target,
              candidateRevision,
            )
          : null;
        if (
          build &&
          (input.metadata.path !== build.statement.metadata.path ||
            input.bundle.path !== build.statement.bundle.path ||
            input.targetBinding.path !== build.statement.targetBinding.path)
        )
          throw new Error(
            'validator build output paths do not match the attestation',
          );
        const readCandidate = (file: string): Uint8Array =>
          build?.files.get(file) ?? readBlobAt(root, candidateRevision, file);
        if (!Array.isArray(input.relevantInputs))
          throw new Error('validator relevant inputs are missing');
        if (input.relevantInputs.length === 0)
          throw new Error('validator relevant inputs are empty');
        const inputByPath = new Map(
          input.relevantInputs.map((entry) => [entry.path, entry]),
        );
        for (const entry of input.relevantInputs) {
          const actual = sha256Hex(readCandidate(entry.path));
          if (actual !== entry.sha256)
            observe(
              `CANDIDATE_INPUT_MISMATCH:${entry.path}:${entry.sha256}:${actual}`,
            );
        }
        const requiredKinds: readonly PromotionInputKind[] = [
          'compiled-metadata',
          'bundle',
          'prompt',
          'schema',
          'model-config',
          'policy',
          'registry',
          'source',
        ];
        for (const kind of requiredKinds)
          if (!input.relevantInputs.some((entry) => entry.kind === kind))
            observe(`MISSING_RELEVANT_KIND:${kind}`);

        if (!(input.metadata.bytes instanceof Uint8Array))
          throw new Error('metadata bytes are missing');
        if (!(input.bundle.bytes instanceof Uint8Array))
          throw new Error('bundle bytes are missing');
        if (!(input.targetBinding.bytes instanceof Uint8Array))
          throw new Error('target binding bytes are missing');
        const candidateMetadata = readCandidate(input.metadata.path);
        const candidateBundle = readCandidate(input.bundle.path);
        const candidateTargetBinding = readCandidate(input.targetBinding.path);
        metadataSha256 = sha256Hex(input.metadata.bytes);
        bundleSha256 = sha256Hex(input.bundle.bytes);
        targetBindingSha256 = sha256Hex(input.targetBinding.bytes);
        if (
          !Buffer.from(candidateMetadata).equals(
            Buffer.from(input.metadata.bytes),
          )
        )
          observe('METADATA_BYTES_NOT_AT_CANDIDATE');
        if (
          !Buffer.from(candidateBundle).equals(Buffer.from(input.bundle.bytes))
        )
          observe('BUNDLE_BYTES_NOT_AT_CANDIDATE');
        if (
          !Buffer.from(candidateTargetBinding).equals(
            Buffer.from(input.targetBinding.bytes),
          )
        )
          observe('TARGET_BINDING_BYTES_NOT_AT_CANDIDATE');
        if (metadataSha256 !== input.metadata.sha256)
          observe('METADATA_DIGEST_MISMATCH');
        if (bundleSha256 !== input.bundle.sha256)
          observe('BUNDLE_DIGEST_MISMATCH');
        if (targetBindingSha256 !== input.targetBinding.sha256)
          observe('TARGET_BINDING_DIGEST_MISMATCH');
        if (inputByPath.get(input.metadata.path)?.sha256 !== metadataSha256)
          observe('METADATA_NOT_COVERED');
        if (inputByPath.get(input.bundle.path)?.sha256 !== bundleSha256)
          observe('BUNDLE_NOT_COVERED');

        const inventory = parseMetadata(input.metadata.bytes);
        metadataVersion = inventory.version;
        bundleVersion =
          build?.statement.bundle.version ??
          parseBundleVersion(input.bundle.bytes, 'bundle');
        if (input.bundle.version !== bundleVersion)
          observe(
            `BUNDLE_VERSION_MISMATCH:${input.bundle.version}:${bundleVersion}`,
          );
        if (inventory.version !== bundleVersion)
          observe(
            `METADATA_BUNDLE_VERSION_MISMATCH:${inventory.version}:${bundleVersion}`,
          );

        assertCandidateDatasetSchema(root, candidateRevision, datasetPath);

        artifact = materializeCandidateDataset(
          root,
          candidateRevision,
          datasetPath,
        );
        for (const file of artifact.files) {
          if (
            file.endsWith('.json') &&
            (file.startsWith('registry/') || file.startsWith('apps/'))
          ) {
            let document: unknown;
            try {
              document = JSON.parse(
                readFileSync(join(artifact.root, ...file.split('/')), 'utf8'),
              );
            } catch (error) {
              throw new Error(`${file}: invalid JSON (${errorMessage(error)})`);
            }
            validateDocument(document);
          }
        }
        const dataset = loadDataset(artifact.root);
        targetBindings = deriveTargetBindings(
          dataset,
          inventory,
          promotionChannel(input.target.channel),
          metadataSha256,
        );
        if (
          targetBindings.channel !== input.target.channel ||
          targetBindings.metadataSha256 !== metadataSha256 ||
          targetBindings.metadataVersion !== inventory.version
        )
          observe('TARGET_BINDINGS_MISMATCH');

        let policy: EnforcementPolicy | null;
        try {
          policy = loadEnforcementPolicy(artifact.root);
        } catch (error) {
          policyState = {
            status: 'invalid',
            fingerprint: null,
            reason: errorMessage(error),
          };
          observe(`POLICY_INVALID:${errorMessage(error)}`);
          policy = null;
        }
        if (policy !== null) {
          const verified = verifyPolicy(
            policy,
            input.metadata.bytes,
            artifact.root,
          );
          policyState = verified.ok
            ? {
                status: 'verified',
                fingerprint: policyFingerprint(policy),
                reason: null,
              }
            : {
                status: 'mismatch',
                fingerprint: policyFingerprint(policy),
                reason: verified.reason,
              };
          if (!verified.ok) observe(`POLICY_MISMATCH:${verified.reason}`);
        } else if (policyState.status !== 'invalid') {
          policyState = {
            status: 'missing',
            fingerprint: null,
            reason: 'enforcement policy is absent',
          };
          if (requirePolicy) {
            status = 'blocked';
            reasons.push('POLICY_MISSING');
          }
        }

        try {
          assertTargetBindingContents(
            input.targetBinding.bytes,
            input.target,
            targetBindings,
            build !== null,
          );
        } catch (error) {
          observe(`TARGET_BINDING_MISMATCH:${errorMessage(error)}`);
        }
      } catch (error) {
        status = 'error';
        reasons.push(`VALIDATION_ERROR:${errorMessage(error)}`);
      } finally {
        if (artifact !== null)
          rmSync(artifact.root, { recursive: true, force: true });
      }

      const payload = {
        target: input.target,
        candidateRevision: input.candidateRevision,
        baseRevision: input.baseRevision,
        relevantInputs: [...input.relevantInputs]
          .map(({ path: file, kind, sha256 }) => ({ path: file, kind, sha256 }))
          .sort((a, b) => comparePaths(a.path, b.path)),
        metadata: {
          path: input.metadata.path,
          sha256: metadataSha256,
          version: metadataVersion,
        },
        bundle: {
          path: input.bundle.path,
          sha256: bundleSha256,
          version: bundleVersion,
        },
        targetBinding: {
          path: input.targetBinding.path,
          sha256: targetBindingSha256,
        },
        targetBindings:
          targetBindings === null
            ? null
            : {
                channel: targetBindings.channel,
                metadataVersion: targetBindings.metadataVersion,
                metadataSha256: targetBindings.metadataSha256,
                datasetDigest: targetBindings.datasetDigest,
                summary: targetBindings.summary,
                targets: targetBindings.targets.map((entry) => ({
                  packageName: entry.packageName,
                  version: entry.version,
                  status: entry.status,
                  artifact: entry.artifact,
                })),
              },
        policy: policyState,
        reasons: [...new Set(reasons)].sort(comparePaths),
      };
      return validationResult(
        status,
        identity.version,
        identity.digest,
        payload,
      );
    },
  };
}

/**
 * Compare a produced report to the exact candidate inputs that were derived
 * and pinned. The producer resolves refs independently, so the service must
 * call this after production and before accepting or signing off on a report.
 */
export function assertPromotionReportMatchesDerivedInputs(
  report: PromotionReport,
  derived: DerivedPromotionCandidateInputs,
): void {
  const mismatches: string[] = [];
  if (
    report.intendedUse === 'real-approval' &&
    derived.buildOrigin !== 'attested'
  )
    mismatches.push('buildOrigin');
  const compare = (label: string, actual: unknown, expected: unknown): void => {
    let equal = false;
    try {
      equal = canonicalJson(actual) === canonicalJson(expected);
    } catch {
      equal = false;
    }
    if (!equal) mismatches.push(label);
  };
  compare('target', report.target, derived.target);
  compare(
    'candidateRevision',
    report.candidateRevision,
    derived.candidateRevision,
  );
  compare('baseRevision', report.baseRevision, derived.baseRevision);
  compare('metadata', report.metadata, {
    path: derived.metadata.path,
    sha256: derived.metadata.sha256,
  });
  compare('bundle', report.bundle, {
    version: derived.bundle.version,
    sha256: derived.bundle.sha256,
  });
  compare(
    'targetFingerprint',
    report.targetFingerprint,
    derived.targetBinding.sha256,
  );
  compare(
    'sourceClosureFingerprint',
    report.sourceClosure.fingerprint,
    derived.sourceClosure.fingerprint,
  );
  compare(
    'sourceClosureRevision',
    report.sourceClosure.revision,
    derived.candidateRevision,
  );
  compare(
    'relevantInputFingerprint',
    report.relevantInputFingerprint,
    promotionRelevantInputFingerprint([
      ...derived.inputs,
      ...(derived.removedInputs ?? []),
    ]),
  );
  const digestFor = (kind: PromotionInputKind): string | undefined =>
    derived.inputs.find((entry) => entry.kind === kind)?.sha256;
  compare('promptPolicyDigest', report.promptPolicyDigest, digestFor('prompt'));
  compare('schemaPolicyDigest', report.schemaPolicyDigest, digestFor('schema'));
  compare(
    'modelConfigDigest',
    report.modelConfigDigest,
    digestFor('model-config'),
  );
  compare(
    'enforcementPolicyDigest',
    report.enforcementPolicyDigest,
    digestFor('policy'),
  );
  if (mismatches.length > 0)
    fail(
      'REPORT_MISMATCH',
      'promotion report does not match the derived candidate inputs',
      mismatches,
    );
}

export interface PromotionCurrentStateDerivationInput {
  readonly target: PromotionTarget;
  readonly candidateRevision: string;
  readonly baseRevision: string;
  readonly intendedUse: PromotionIntendedUse;
  readonly reviewProvider: PromotionReviewProvider;
  readonly inputs: readonly PromotionInput[];
  readonly metadata: PromotionMetadataIdentity;
  readonly bundle: PromotionBundleIdentity;
  readonly targetFingerprint: string;
  readonly sourceClosureFingerprint: string;
  readonly validation: PromotionValidationResult;
  readonly evidenceDigest: string;
  readonly engine: PromotionEngineIdentity;
  readonly promptPolicyDigest: string;
  readonly schemaPolicyDigest: string;
  readonly modelConfigDigest: string;
  readonly enforcementPolicyDigest: string;
}

/**
 * Build the exact `PromotionCurrentState` the report verifier compares against.
 * `intendedUse` and `reviewProvider` must come from trusted producer
 * configuration, never from the report being checked. Both fingerprints are
 * computed by the report contract itself so this helper cannot drift from the
 * verifier's formula.
 */
export function derivePromotionCurrentState(
  input: PromotionCurrentStateDerivationInput,
): PromotionCurrentState {
  if (input === null || typeof input !== 'object')
    fail('INVALID_OPTIONS', 'current-state input must be an object');
  const relevantFingerprint = promotionRelevantInputFingerprint(input.inputs);
  let report: PromotionReport;
  try {
    report = buildPromotionReport({
      target: input.target,
      candidateRevision: input.candidateRevision,
      baseRevision: input.baseRevision,
      intendedUse: input.intendedUse,
      reviewProvider: input.reviewProvider,
      relevantInputs: input.inputs,
      metadata: input.metadata,
      bundle: input.bundle,
      targetFingerprint: input.targetFingerprint,
      sourceClosure: {
        revision: input.candidateRevision,
        fingerprint: input.sourceClosureFingerprint,
        completeness: 'unverified',
      },
      validation: input.validation,
      evidenceDigest: input.evidenceDigest,
      engine: input.engine,
      promptPolicyDigest: input.promptPolicyDigest,
      schemaPolicyDigest: input.schemaPolicyDigest,
      modelConfigDigest: input.modelConfigDigest,
      enforcementPolicyDigest: input.enforcementPolicyDigest,
      research: {
        status: 'completed',
        agent: 'trusted-current-state',
        result: 'Current-state derivation only; not a research result.',
        verdictRefs: [],
      },
      createdAtIso: '1970-01-01T00:00:00Z',
      expiresAtIso: '1970-01-01T00:00:01Z',
      status: 'current',
    });
  } catch (error) {
    return fail(
      'VALIDATION_FAILED',
      `current-state derivation failed: ${errorMessage(error)}`,
    );
  }
  if (report.relevantInputFingerprint !== relevantFingerprint)
    fail('VALIDATION_FAILED', 'current-state fingerprint derivation drifted');
  return {
    target: report.target,
    candidateRevision: report.candidateRevision,
    baseRevision: report.baseRevision,
    intendedUse: report.intendedUse,
    reviewProvider: report.reviewProvider,
    relevantInputFingerprint: report.relevantInputFingerprint,
    reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
    metadataSha256: report.metadata.sha256,
    bundleVersion: report.bundle.version,
    bundleSha256: report.bundle.sha256,
    targetFingerprint: report.targetFingerprint,
    sourceClosureFingerprint: report.sourceClosure.fingerprint,
  };
}

/** Single-line canonical JSON for an append-only record stream. */
function compactCanonicalJson(value: unknown): string {
  if (Array.isArray(value))
    return `[${value.map((entry) => compactCanonicalJson(entry)).join(',')}]`;
  if (value !== null && typeof value === 'object') {
    return `{${Object.entries(value)
      .sort(([a], [b]) => (a < b ? -1 : a > b ? 1 : 0))
      .map(
        ([key, entry]) =>
          `${JSON.stringify(key)}:${compactCanonicalJson(entry)}`,
      )
      .join(',')}}`;
  }
  return JSON.stringify(value) ?? 'null';
}

/**
 * Append-only per-task dispatch log for one promotion run. Each line is the
 * canonical JSON of an already-verified record, written with O_NOFOLLOW and
 * owner-only mode. Persistence failure is surfaced to the producer, which then
 * refuses to build a report.
 */
export function createPromotionReviewDispatchLog(
  file: string,
): PromotionReviewDispatchSink {
  if (!isAbsolute(file))
    fail('INVALID_OPTIONS', 'dispatch log path must be absolute');
  const directory = dirname(file);
  let realDirectory: string;
  try {
    realDirectory = realpathSync(directory);
  } catch (error) {
    return fail(
      'INVALID_OPTIONS',
      `dispatch log directory is unavailable: ${errorMessage(error)}`,
    );
  }
  const target = join(realDirectory, basename(file));
  const owner = typeof process.getuid === 'function' ? process.getuid() : null;
  const assertOwnerOnly = (fd: number): void => {
    const stat = fstatSync(fd);
    if (
      !stat.isFile() ||
      stat.nlink !== 1 ||
      (stat.mode & 0o077) !== 0 ||
      (owner !== null && stat.uid !== owner)
    )
      throw new Error('dispatch log is not an owner-only regular file');
  };
  let initialized = false;
  const ensureProtectedFile = (): void => {
    if (initialized) return;
    let exists = false;
    try {
      const stat = lstatSync(target);
      if (
        stat.isSymbolicLink() ||
        !stat.isFile() ||
        stat.nlink !== 1 ||
        (stat.mode & 0o077) !== 0 ||
        (owner !== null && stat.uid !== owner)
      )
        throw new Error('not an owner-only regular file');
      exists = true;
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code !== 'ENOENT')
        fail(
          'INVALID_OPTIONS',
          `dispatch log is not protected: ${errorMessage(error)}`,
        );
    }
    const fd = openSync(
      target,
      constants.O_WRONLY |
        constants.O_APPEND |
        constants.O_NOFOLLOW |
        (exists ? 0 : constants.O_CREAT | constants.O_EXCL),
      0o600,
    );
    try {
      assertOwnerOnly(fd);
    } catch (error) {
      closeSync(fd);
      throw error;
    }
    closeSync(fd);
    initialized = true;
  };
  return {
    append(record: PromotionReviewDispatchRecord): void {
      ensureProtectedFile();
      const bytes = Buffer.from(compactCanonicalJson(record) + '\n', 'utf8');
      const fd = openSync(
        target,
        constants.O_WRONLY | constants.O_APPEND | constants.O_NOFOLLOW,
      );
      try {
        assertOwnerOnly(fd);
        let offset = 0;
        while (offset < bytes.length)
          offset += writeSync(fd, bytes, offset, bytes.length - offset);
        fsyncSync(fd);
      } finally {
        closeSync(fd);
      }
    },
  };
}
