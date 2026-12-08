// Runnable promotion control-plane service (plans 07, 12 and 17).
//
// This module is the composition root for the promotion gate. It loads a
// private JSON configuration, constructs the real GitHub transport, durable
// store, gate app and push-detection scheduler, and serves a webhook and health
// check. Signed reports enter through a private local Unix socket. It never
// merges, approves, releases, deploys or invokes a review provider.
//
// Secrets are read from operator-custodied files (or the documented
// environment variables) and are never included in configuration errors,
// HTTP responses or CLI output.

import { createHash, createPublicKey } from 'node:crypto';
import {
  chmodSync,
  chownSync,
  closeSync,
  constants,
  fstatSync,
  lstatSync,
  mkdirSync,
  openSync,
  readSync,
  realpathSync,
  rmdirSync,
  statSync,
  unlinkSync,
} from 'node:fs';
import {
  basename,
  dirname,
  isAbsolute,
  join,
  relative,
  resolve,
} from 'node:path';
import { createConnection, createServer, type Socket } from 'node:net';
import {
  GitHubPromotionClient,
  WebhookVerificationError,
  verifyWebhookSignature,
  type GitHubCheckRun,
  type GitHubFetch,
} from './promotion-github';
import {
  PromotionApp,
  type PromotionCurrentStateResolver,
  type PromotionGateResult,
  type PromotionIngestOptions,
  type PromotionPrerequisite,
  type PromotionPrerequisiteResolver,
  type PromotionPublicationWriter,
  type PromotionWebhookRequest,
  type PromotionWebhookResult,
} from './promotion-app';
import {
  PromotionDetectionError,
  createPromotionDetectionScheduler,
  type PromotionDetectionOutcome,
  type PromotionDetectionTarget,
  type PromotionPushRequest,
} from './promotion-detection';
import {
  createPromotionStore,
  type PromotionReportRecord,
  type PromotionSignerEnrollment,
  type PromotionStore,
} from '../../tools/insights-review/src/promotion-store';
import {
  assertPromotionReportMatchesDerivedInputs,
  createPromotionValidatorAdapter,
  derivePromotionCandidateInputs,
  derivePromotionCurrentState,
  type DerivedPromotionCandidateInputs,
  type PromotionBuildArtifactInput,
  type PromotionBuildArtifactStatement,
  type PromotionCurrentStateDerivationInput,
  type PromotionInputDerivationOptions,
  type SynchronousPromotionValidatorAdapter,
  verifyPromotionBuildArtifacts,
} from './promotion-inputs';
import { canonicalJson } from '../../tools/insights-review/src/publisher';
import { promotionReportDigest } from '../../tools/insights-review/src/promotion-report';
import { isPromotionQueueRef } from '../../tools/insights-review/src/promotion-producer';
import type {
  PromotionInputKind,
  PromotionReportEnvelope,
  PromotionIntendedUse,
  PromotionReviewProvider,
} from '../../tools/insights-review/src/promotion-report';

// ============================================================================
// Fixed deployment identity
// ============================================================================

export const PROMOTION_SERVICE_CANDIDATE_BRANCH = 'dev';
export const PROMOTION_SERVICE_BASE_BRANCH = 'main';
export const PROMOTION_SERVICE_CHANNEL = 'stable';
export const PROMOTION_SERVICE_MAX_BODY_BYTES = 1024 * 1024;
export const PROMOTION_APP_PRIVATE_KEY_ENV = 'PROMOTION_APP_PRIVATE_KEY';
export const PROMOTION_WEBHOOK_SECRET_ENV = 'PROMOTION_WEBHOOK_SECRET';
export const PROMOTION_SERVICE_USAGE = `Usage: bun scripts/insights/promotion-service.ts <serve|revalidate|ingest> --config <path>
       bun scripts/insights/promotion-service.ts submit --socket <path> --report <path>

Commands:
  serve       Load the configuration, start the webhook endpoint and run until
              SIGINT/SIGTERM, then stop the server and close the store.
  revalidate  Recompute the gate for the current candidate/base and exit.
              Exit 0 when the gate succeeds, 1 when it fails closed.
  ingest      Ingest a private signed envelope locally; use the running service
              when available. Requires --report <path>; never grants approval.
  submit      Submit a private signed envelope without service credentials.
              Requires --socket <path> and --report <path>.

The ingest and submit commands accept --queue-ref <ref> for an exact synthetic
merge-group envelope. The service re-resolves the ephemeral queue ref and
verifies the sole canonical queued PR and two-parent binding; the envelope must
name that verified group head/base. A queue report ingested without --queue-ref
is refused, as is a dev report ingested with one.

The ingest command accepts only an owner-only regular report file. When the
service is running it uses an owner-only socket; same-UID processes are trusted.
An optional separate service-owned group socket allows an enrolled local worker
to submit reports without access to the service configuration or database.
No HTTP report route is provided.
Push webhook 202 responses acknowledge detection only, not check publication.
On startup and every minute while serving, the service revalidates the current
state and retries publication. A supervisor must restart it after failure;
neither this recovery nor branch protection expires an old remote success.
An authenticated retry of an identical stored report returns its stored ID
without revalidating its current state or granting approval. Failed ingestion
attempts for the same envelope have a short, bounded retry cooldown.

For production, configure buildEnrollmentPath (private service-owned 0600 JSON
with publicKeyPem) and buildArtifactDirectory (absolute and outside the
checkout). The directory contains <candidate-sha>/{statement.json,signature.txt,
bundle.mpp,metadata.json,binding.json}, provisioned by an independent trusted
builder. The build directory and package files may be root-owned for a separate
builder, but must not be group/world-writable or symlinks; a same-UID builder
may instead keep them service-owned and owner-only. Missing or invalid
artifacts fail closed. derivation.bundlePath must name the compiled .mpp.
Private configuration and enrollment files must be service-owned 0600 inside a
root- or service-owned directory without group/world write. The build public
key must differ from the report signer key; this service never generates or
holds either private key.

Options:
  --config <path>    Private JSON configuration (required for serve, revalidate and ingest).
  --socket <path>    Group handoff socket (required for submit).
  --report <path>    Private signed envelope (required for ingest and submit).
  --queue-ref <ref>  Exact merge-group queue ref for a synthetic envelope
                     (optional for ingest and submit).
  --help             Show this help.

Exit codes: 0 success, 1 gate or latest recovery failure, 2 usage/config/startup
error. The service never merges, releases, deploys or runs inference; the
production OMP provider remains blocked.

The service and revalidate CLI take an exclusive local writer lock for SQLite.
After an unclean exit, stop and confirm termination of every writer and service
using this database or handoff directory. As the service owner, inspect the
configured absolute paths and every ancestor without following symlinks.
Writer lock: <sqlitePath>.promotion-writer-lock must be a directory owned by the
service UID, mode 0700, not a symlink; its optional report.sock must be a Unix
socket owned by that UID, mode 0600.
Group handoff: the configured handoffDirectory must be a directory owned by the
service UID, not a symlink; mode 0710 with group the configured GID after
startup, or mode 0700 if startup was interrupted before ownership was applied.
Its optional report.sock must be a Unix socket owned by the service UID and the
configured GID, mode 0620.
Remove only those verified socket entries, then remove each directory with
rmdir; rmdir refuses a non-empty directory, so leave it in place and
investigate. If any path, owner, group, mode, type or contents differ, do not
remove anything: investigate with the system administrator. Never recursively
delete these directories, and never run a second writer against the database.
Other programs must not write the database.`;

const REPOSITORY_PATTERN =
  /^[A-Za-z0-9][A-Za-z0-9_.-]{0,99}\/[A-Za-z0-9][A-Za-z0-9_.-]{0,99}$/;
const HOLDER_PATTERN = /^[A-Za-z0-9][A-Za-z0-9._:-]{0,199}$/;
const ENV_NAME_PATTERN = /^[A-Za-z_][A-Za-z0-9_]*$/;
const PEM_PUBLIC_KEY = /-----BEGIN PUBLIC KEY-----/;
const SHA256_PATTERN = /^[0-9a-f]{64}$/;
const MAX_CONFIG_BYTES = 64 * 1024;
const MAX_ENROLLMENT_BYTES = 256 * 1024;
const MAX_REPORT_TTL_MS = 30 * 24 * 60 * 60 * 1000;

// ============================================================================
// Configuration
// ============================================================================

export type PromotionServiceConfigErrorCode =
  | 'config-unreadable'
  | 'config-invalid'
  | 'config-insecure-mode'
  | 'config-missing-secret';

/** Configuration failure with a safe message (never contains secret values). */
export class PromotionServiceConfigError extends Error {
  readonly code: PromotionServiceConfigErrorCode;

  constructor(code: PromotionServiceConfigErrorCode, message: string) {
    super(message);
    this.name = 'PromotionServiceConfigError';
    this.code = code;
  }
}

/** Exact JSON shape accepted from the operator-supplied configuration file. */
export interface PromotionServiceFileConfig {
  readonly repository: string;
  readonly appId: number;
  readonly installationId: number;
  readonly privateKeyPath?: string;
  readonly webhookSecretPath?: string;
  /** Environment variable name holding the webhook secret. */
  readonly webhookSecretEnv?: string;
  readonly trustedBotUserId: number;
  /** GitHub App ID authorized to produce prerequisite check runs. */
  readonly trustedCheckAppId: number;
  readonly sqlitePath: string;
  readonly handoffDirectory?: string;
  readonly handoffGroupId?: number;
  readonly holderId: string;
  readonly leaseHolderId: string;
  /** Producer report validity bound, applied by out-of-band report creation. */
  readonly reportTtlMs: number;
  readonly port: number;
  readonly candidateBranch?: string;
  readonly baseBranch?: string;
  readonly channel?: string;
  readonly enrollmentPath: string;
  readonly buildEnrollmentPath?: string;
  readonly buildArtifactDirectory?: string;
  /** Trusted offline current-state derivation inputs (local Git checkout). */
  readonly derivation: PromotionServiceDerivationConfig;
  /** Fixed approval use; only `real-approval` is accepted. */
  readonly intendedUse?: PromotionIntendedUse;
  /** SHA-256 of the exact trusted OMP production provider identity bytes. */
  readonly reviewProviderIdentityDigest: string;
  /** Explicit acknowledgement that exactly one service instance may run. */
  readonly deploymentMode: 'single-instance';
}

export interface PromotionServiceDerivationConfig {
  /** Checkout root used for read-only Git derivation and trusted tool bytes. */
  readonly repositoryRoot: string;
  readonly datasetPath?: string;
  readonly metadataPath: string;
  readonly bundlePath: string;
  readonly targetBindingPath: string;
  readonly bundleVersion: string;
  readonly promptPath: string;
  readonly schemaPath: string;
  readonly modelConfigPath: string;
  readonly policyPath: string;
  readonly sourceRequiredPaths: readonly string[];
  readonly sourceSharedDirectories: readonly string[];
  readonly validatorSourcePaths: readonly string[];
  readonly validatorVersion?: string;
  readonly validatorDigest?: string;
}

/** Fully resolved runtime configuration. Contains secrets; never serialize. */
export interface PromotionServiceConfig {
  readonly repository: string;
  readonly appId: number;
  readonly installationId: number;
  readonly privateKeyPem: string;
  readonly webhookSecret: string;
  readonly trustedBotUserId: number;
  readonly trustedCheckAppId: number;
  readonly sqlitePath: string;
  readonly handoffDirectory?: string;
  readonly handoffGroupId?: number;
  readonly holderId: string;
  readonly leaseHolderId: string;
  readonly reportTtlMs: number;
  readonly port: number;
  readonly candidateBranch: typeof PROMOTION_SERVICE_CANDIDATE_BRANCH;
  readonly baseBranch: typeof PROMOTION_SERVICE_BASE_BRANCH;
  readonly channel: typeof PROMOTION_SERVICE_CHANNEL;
  readonly enrollmentPath: string;
  readonly enrollment: PromotionSignerEnrollment;
  readonly enrollmentDigest: string;
  readonly buildEnrollmentPath?: string;
  readonly buildEnrollmentDigest?: string;
  readonly buildEnrollment?: PromotionBuildArtifactInput['enrollment'];
  readonly buildArtifactDirectory?: string;
  readonly derivation: PromotionServiceDerivationConfig;
  readonly intendedUse: 'real-approval';
  readonly reviewProvider: PromotionReviewProvider;
  readonly deploymentMode: 'single-instance';
}

export interface PromotionServiceFsStat {
  isFile(): boolean;
  isDirectory?(): boolean;
  readonly mode: number;
  readonly size: number;
}

export interface LoadPromotionServiceConfigOptions {
  readonly env?: Record<string, string | undefined>;
  /** Test seam: returns bytes already checked under the protected-file contract. */
  readonly readProtectedFile?: (
    path: string,
    maximum: number,
    privateOnly: boolean,
  ) => Uint8Array;
  readonly stat?: (path: string) => PromotionServiceFsStat;
}

const FILE_CONFIG_KEYS: readonly string[] = [
  'repository',
  'appId',
  'installationId',
  'privateKeyPath',
  'webhookSecretPath',
  'webhookSecretEnv',
  'trustedBotUserId',
  'trustedCheckAppId',
  'sqlitePath',
  'handoffDirectory',
  'handoffGroupId',
  'holderId',
  'leaseHolderId',
  'reportTtlMs',
  'port',
  'candidateBranch',
  'baseBranch',
  'channel',
  'enrollmentPath',
  'buildEnrollmentPath',
  'buildArtifactDirectory',
  'derivation',
  'intendedUse',
  'reviewProviderIdentityDigest',
  'deploymentMode',
];

const DERIVATION_CONFIG_KEYS: readonly string[] = [
  'repositoryRoot',
  'datasetPath',
  'metadataPath',
  'bundlePath',
  'targetBindingPath',
  'bundleVersion',
  'promptPath',
  'schemaPath',
  'modelConfigPath',
  'policyPath',
  'sourceRequiredPaths',
  'sourceSharedDirectories',
  'validatorSourcePaths',
  'validatorVersion',
  'validatorDigest',
];

function invalid(message: string): PromotionServiceConfigError {
  return new PromotionServiceConfigError('config-invalid', message);
}

function isPlainObject(value: unknown): value is Record<string, unknown> {
  return (
    typeof value === 'object' &&
    value !== null &&
    !Array.isArray(value) &&
    (Object.getPrototypeOf(value) === Object.prototype ||
      Object.getPrototypeOf(value) === null)
  );
}

function requirePositiveInteger(
  value: unknown,
  label: string,
  maximum = Number.MAX_SAFE_INTEGER,
): number {
  if (
    typeof value !== 'number' ||
    !Number.isSafeInteger(value) ||
    value <= 0 ||
    value > maximum
  )
    throw invalid(`${label} must be a positive integer`);
  return value;
}

function requireNonEmptyString(value: unknown, label: string): string {
  if (typeof value !== 'string' || value.trim().length === 0)
    throw invalid(`${label} must be a non-empty string`);
  return value;
}

function readConfigFile(
  path: string,
  label: string,
  maxBytes: number,
  privateOnly: boolean,
  read: (path: string, maximum: number, privateOnly: boolean) => Uint8Array,
): string {
  try {
    return new TextDecoder('utf-8', { fatal: true, ignoreBOM: true }).decode(
      read(path, maxBytes, privateOnly),
    );
  } catch (error) {
    if (
      error instanceof Error &&
      error.message === 'PROMOTION_ARTIFACT_FILE_INSECURE'
    )
      throw new PromotionServiceConfigError(
        'config-insecure-mode',
        `${label} has insecure ownership or permissions`,
      );
    throw new PromotionServiceConfigError(
      'config-unreadable',
      `${label} is not readable or protected`,
    );
  }
}

function digestText(value: string): string {
  return createHash('sha256').update(value, 'utf8').digest('hex');
}

/** Strip only line terminators; a secret may contain meaningful spaces. */
function trimSecret(value: string): string {
  return value.replace(/[\r\n]+$/u, '');
}

function requireStringArray(value: unknown, label: string): readonly string[] {
  if (!Array.isArray(value) || value.length === 0)
    throw invalid(`${label} must be a non-empty array`);
  const entries = value.map((entry, index) =>
    requireNonEmptyString(entry, `${label}[${index}]`),
  );
  if (new Set(entries).size !== entries.length)
    throw invalid(`${label} contains duplicates`);
  return entries;
}

function parseDerivationConfig(
  value: unknown,
  stat: (path: string) => PromotionServiceFsStat,
): PromotionServiceDerivationConfig {
  if (!isPlainObject(value)) throw invalid('derivation must be a JSON object');
  for (const key of Object.keys(value)) {
    if (!DERIVATION_CONFIG_KEYS.includes(key))
      throw invalid(`Unknown derivation field: ${key}`);
  }
  const repositoryRoot = requireNonEmptyString(
    value.repositoryRoot,
    'derivation.repositoryRoot',
  );
  let rootStat: PromotionServiceFsStat;
  try {
    rootStat = stat(repositoryRoot);
  } catch {
    throw new PromotionServiceConfigError(
      'config-unreadable',
      'derivation.repositoryRoot is not readable',
    );
  }
  if (rootStat.isDirectory?.() === false)
    throw invalid('derivation.repositoryRoot must be a directory');
  const datasetPath =
    value.datasetPath === undefined
      ? undefined
      : requireNonEmptyString(value.datasetPath, 'derivation.datasetPath');
  const validatorDigest =
    value.validatorDigest === undefined
      ? undefined
      : requireNonEmptyString(
          value.validatorDigest,
          'derivation.validatorDigest',
        );
  if (validatorDigest !== undefined && !SHA256_PATTERN.test(validatorDigest))
    throw invalid('derivation.validatorDigest must be a lowercase SHA-256');
  const validatorVersion =
    value.validatorVersion === undefined
      ? undefined
      : requireNonEmptyString(
          value.validatorVersion,
          'derivation.validatorVersion',
        );
  const bundlePath = requireNonEmptyString(
    value.bundlePath,
    'derivation.bundlePath',
  );
  if (!bundlePath.endsWith('.mpp'))
    throw invalid('derivation.bundlePath must name a compiled .mpp');
  return {
    repositoryRoot,
    ...(datasetPath === undefined ? {} : { datasetPath }),
    metadataPath: requireNonEmptyString(
      value.metadataPath,
      'derivation.metadataPath',
    ),
    bundlePath,
    targetBindingPath: requireNonEmptyString(
      value.targetBindingPath,
      'derivation.targetBindingPath',
    ),
    bundleVersion: requireNonEmptyString(
      value.bundleVersion,
      'derivation.bundleVersion',
    ),
    promptPath: requireNonEmptyString(
      value.promptPath,
      'derivation.promptPath',
    ),
    schemaPath: requireNonEmptyString(
      value.schemaPath,
      'derivation.schemaPath',
    ),
    modelConfigPath: requireNonEmptyString(
      value.modelConfigPath,
      'derivation.modelConfigPath',
    ),
    policyPath: requireNonEmptyString(
      value.policyPath,
      'derivation.policyPath',
    ),
    sourceRequiredPaths: requireStringArray(
      value.sourceRequiredPaths,
      'derivation.sourceRequiredPaths',
    ),
    sourceSharedDirectories: requireStringArray(
      value.sourceSharedDirectories,
      'derivation.sourceSharedDirectories',
    ),
    validatorSourcePaths: requireStringArray(
      value.validatorSourcePaths,
      'derivation.validatorSourcePaths',
    ),
    ...(validatorVersion === undefined ? {} : { validatorVersion }),
    ...(validatorDigest === undefined ? {} : { validatorDigest }),
  };
}

function readSecretFile(
  path: string,
  label: string,
  read: (path: string, maximum: number, privateOnly: boolean) => Uint8Array,
): string {
  const secret = trimSecret(
    readConfigFile(path, label, MAX_CONFIG_BYTES, true, read),
  );
  if (secret.length === 0) throw invalid(`${label} is empty`);
  return secret;
}

function validateEnrollment(
  value: unknown,
  label: string,
): PromotionSignerEnrollment {
  if (!isPlainObject(value)) throw invalid(`${label} must be a JSON object`);
  const signers = value.signers;
  if (!Array.isArray(signers) || signers.length === 0 || signers.length > 64)
    throw invalid(`${label}.signers must contain 1-64 keys`);
  const seenSignerIds = new Set<string>();
  const seenPublicKeys = new Set<string>();
  const parsedSigners = signers.map((signer, index) => {
    if (!isPlainObject(signer))
      throw invalid(`${label}.signers[${index}] must be an object`);
    const signerId = requireNonEmptyString(
      signer.signerId,
      `${label}.signers[${index}].signerId`,
    );
    if (signerId.length > 128)
      throw invalid(`${label}.signers[${index}].signerId is too long`);
    if (seenSignerIds.has(signerId))
      throw invalid(`${label} contains a duplicate signer ID`);
    seenSignerIds.add(signerId);
    const publicKeyPem = requireNonEmptyString(
      signer.publicKeyPem,
      `${label}.signers[${index}].publicKeyPem`,
    );
    if (!PEM_PUBLIC_KEY.test(publicKeyPem))
      throw invalid(
        `${label}.signers[${index}].publicKeyPem is not an SPKI public key`,
      );
    if (seenPublicKeys.has(publicKeyPem))
      throw invalid(`${label} contains a duplicate public key`);
    seenPublicKeys.add(publicKeyPem);
    const targets = signer.targets;
    if (!Array.isArray(targets) || targets.length === 0 || targets.length > 16)
      throw invalid(
        `${label}.signers[${index}].targets must contain 1-16 targets`,
      );
    const parsedTargets = targets.map((target, targetIndex) => {
      if (!isPlainObject(target))
        throw invalid(
          `${label}.signers[${index}].targets[${targetIndex}] must be an object`,
        );
      const repository = requireNonEmptyString(
        target.repository,
        `${label}.signers[${index}].targets[${targetIndex}].repository`,
      );
      if (!REPOSITORY_PATTERN.test(repository))
        throw invalid(
          `${label}.signers[${index}].targets[${targetIndex}].repository must be owner/name`,
        );
      return {
        repository,
        candidateBranch: requireNonEmptyString(
          target.candidateBranch,
          `${label}.signers[${index}].targets[${targetIndex}].candidateBranch`,
        ),
        baseBranch: requireNonEmptyString(
          target.baseBranch,
          `${label}.signers[${index}].targets[${targetIndex}].baseBranch`,
        ),
        channel: requireNonEmptyString(
          target.channel,
          `${label}.signers[${index}].targets[${targetIndex}].channel`,
        ),
      };
    });
    return { signerId, publicKeyPem, targets: parsedTargets };
  });

  const revokedSignerIds = value.revokedSignerIds;
  if (!Array.isArray(revokedSignerIds))
    throw invalid(`${label}.revokedSignerIds must be an array`);
  const revokedIds = revokedSignerIds.map((entry, index) => {
    const id = requireNonEmptyString(
      entry,
      `${label}.revokedSignerIds[${index}]`,
    );
    if (id.length > 128)
      throw invalid(`${label}.revokedSignerIds[${index}] is too long`);
    return id;
  });

  let revokedKeys: string[] | undefined;
  if (value.revokedPublicKeySha256 !== undefined) {
    if (!Array.isArray(value.revokedPublicKeySha256))
      throw invalid(`${label}.revokedPublicKeySha256 must be an array`);
    revokedKeys = value.revokedPublicKeySha256.map((entry, index) => {
      if (typeof entry !== 'string' || !SHA256_PATTERN.test(entry))
        throw invalid(
          `${label}.revokedPublicKeySha256[${index}] must be a lowercase SHA-256`,
        );
      return entry;
    });
  }

  return {
    signers: parsedSigners,
    revokedSignerIds: revokedIds,
    ...(revokedKeys === undefined
      ? {}
      : { revokedPublicKeySha256: revokedKeys }),
  };
}

/**
 * Load and strictly validate a private JSON configuration file.
 *
 * Unknown keys, unsafe secret-file modes, ambient secret override conflicts,
 * fixed-identity mismatches and invalid ranges fail closed. Error messages
 * name only the offending field or path, never a secret value.
 */
export function loadPromotionServiceConfig(
  configPath: string,
  options: LoadPromotionServiceConfigOptions = {},
): PromotionServiceConfig {
  const env = options.env ?? process.env;
  const readProtectedFile =
    options.readProtectedFile ?? readProtectedConfigFile;
  const stat =
    options.stat ??
    ((path: string) => {
      const info = statSync(path);
      return {
        isFile: () => info.isFile(),
        isDirectory: () => info.isDirectory(),
        mode: info.mode,
        size: info.size,
      };
    });

  if (typeof configPath !== 'string' || configPath.trim().length === 0)
    throw invalid('Configuration path must be a non-empty string');

  const text = readConfigFile(
    configPath,
    'Configuration file',
    MAX_CONFIG_BYTES,
    true,
    readProtectedFile,
  );

  let raw: unknown;
  try {
    raw = JSON.parse(text);
  } catch {
    throw invalid('Configuration file is not valid JSON');
  }
  if (!isPlainObject(raw)) throw invalid('Configuration must be a JSON object');
  for (const key of Object.keys(raw)) {
    if (!FILE_CONFIG_KEYS.includes(key))
      throw invalid(`Unknown configuration field: ${key}`);
  }

  const repository = requireNonEmptyString(raw.repository, 'repository');
  if (!REPOSITORY_PATTERN.test(repository))
    throw invalid('repository must be exactly owner/name');
  const appId = requirePositiveInteger(raw.appId, 'appId');
  const installationId = requirePositiveInteger(
    raw.installationId,
    'installationId',
  );
  const trustedBotUserId = requirePositiveInteger(
    raw.trustedBotUserId,
    'trustedBotUserId',
  );
  const trustedCheckAppId = requirePositiveInteger(
    raw.trustedCheckAppId,
    'trustedCheckAppId',
  );
  const sqlitePath = requireNonEmptyString(raw.sqlitePath, 'sqlitePath');
  if (sqlitePath !== ':memory:') {
    let directory: PromotionServiceFsStat;
    try {
      directory = stat(dirname(sqlitePath));
    } catch {
      throw new PromotionServiceConfigError(
        'config-unreadable',
        'sqlitePath parent directory is not readable',
      );
    }
    if (
      directory.isDirectory?.() === false ||
      (directory.mode & 0o500) !== 0o500
    ) {
      throw new PromotionServiceConfigError(
        'config-unreadable',
        'sqlitePath parent directory is not accessible',
      );
    }
  }
  let handoffDirectory: string | undefined;
  let handoffGroupId: number | undefined;
  if (raw.handoffDirectory !== undefined || raw.handoffGroupId !== undefined) {
    handoffDirectory = requireNonEmptyString(
      raw.handoffDirectory,
      'handoffDirectory',
    );
    if (!isAbsolute(handoffDirectory))
      throw invalid('handoffDirectory must be absolute');
    handoffGroupId = requirePositiveInteger(
      raw.handoffGroupId,
      'handoffGroupId',
    );
  }
  const holderId = requireNonEmptyString(raw.holderId, 'holderId');
  if (!HOLDER_PATTERN.test(holderId))
    throw invalid('holderId must be a stable lease holder identity');
  const leaseHolderId = requireNonEmptyString(
    raw.leaseHolderId,
    'leaseHolderId',
  );
  if (!HOLDER_PATTERN.test(leaseHolderId))
    throw invalid('leaseHolderId must be a stable lease holder identity');
  const reportTtlMs = requirePositiveInteger(
    raw.reportTtlMs,
    'reportTtlMs',
    MAX_REPORT_TTL_MS,
  );
  const port = requirePositiveInteger(raw.port, 'port', 65535);

  const candidateBranch =
    raw.candidateBranch ?? PROMOTION_SERVICE_CANDIDATE_BRANCH;
  if (candidateBranch !== PROMOTION_SERVICE_CANDIDATE_BRANCH)
    throw invalid(
      `candidateBranch must be ${PROMOTION_SERVICE_CANDIDATE_BRANCH}`,
    );
  const baseBranch = raw.baseBranch ?? PROMOTION_SERVICE_BASE_BRANCH;
  if (baseBranch !== PROMOTION_SERVICE_BASE_BRANCH)
    throw invalid(`baseBranch must be ${PROMOTION_SERVICE_BASE_BRANCH}`);
  const channel = raw.channel ?? PROMOTION_SERVICE_CHANNEL;
  if (channel !== PROMOTION_SERVICE_CHANNEL)
    throw invalid(`channel must be ${PROMOTION_SERVICE_CHANNEL}`);

  const privateKeyPath = raw.privateKeyPath;
  const privateKeyEnv = env[PROMOTION_APP_PRIVATE_KEY_ENV];
  if (privateKeyPath !== undefined && privateKeyEnv !== undefined)
    throw invalid(
      `Set only one of privateKeyPath or ${PROMOTION_APP_PRIVATE_KEY_ENV}`,
    );
  let privateKeyPem: string;
  if (privateKeyPath !== undefined) {
    const path = requireNonEmptyString(privateKeyPath, 'privateKeyPath');
    privateKeyPem = readSecretFile(path, 'privateKeyPath', readProtectedFile);
  } else if (privateKeyEnv !== undefined) {
    privateKeyPem = trimSecret(privateKeyEnv);
    if (privateKeyPem.length === 0)
      throw new PromotionServiceConfigError(
        'config-missing-secret',
        `${PROMOTION_APP_PRIVATE_KEY_ENV} is empty`,
      );
  } else {
    throw new PromotionServiceConfigError(
      'config-missing-secret',
      `Set privateKeyPath or ${PROMOTION_APP_PRIVATE_KEY_ENV}`,
    );
  }

  const webhookSecretPath = raw.webhookSecretPath;
  const webhookSecretEnvName =
    raw.webhookSecretEnv === undefined
      ? PROMOTION_WEBHOOK_SECRET_ENV
      : requireNonEmptyString(raw.webhookSecretEnv, 'webhookSecretEnv');
  if (!ENV_NAME_PATTERN.test(webhookSecretEnvName))
    throw invalid('webhookSecretEnv must be a valid environment variable name');
  if (webhookSecretPath !== undefined && raw.webhookSecretEnv !== undefined)
    throw invalid('Set only one of webhookSecretPath or webhookSecretEnv');
  let webhookSecret: string;
  if (webhookSecretPath !== undefined) {
    const path = requireNonEmptyString(webhookSecretPath, 'webhookSecretPath');
    webhookSecret = readSecretFile(
      path,
      'webhookSecretPath',
      readProtectedFile,
    );
  } else {
    const value = env[webhookSecretEnvName];
    if (value === undefined)
      throw new PromotionServiceConfigError(
        'config-missing-secret',
        `Webhook secret environment variable ${webhookSecretEnvName} is not set`,
      );
    webhookSecret = trimSecret(value);
    if (webhookSecret.length === 0)
      throw new PromotionServiceConfigError(
        'config-missing-secret',
        `Webhook secret environment variable ${webhookSecretEnvName} is empty`,
      );
  }

  const enrollmentPath = requireNonEmptyString(
    raw.enrollmentPath,
    'enrollmentPath',
  );
  const enrollmentText = readConfigFile(
    enrollmentPath,
    'enrollmentPath',
    MAX_ENROLLMENT_BYTES,
    true,
    readProtectedFile,
  );
  let enrollmentRaw: unknown;
  try {
    enrollmentRaw = JSON.parse(enrollmentText);
  } catch {
    throw invalid('enrollmentPath is not valid JSON');
  }
  const enrollment = validateEnrollment(enrollmentRaw, 'enrollment');

  const derivation = parseDerivationConfig(raw.derivation, stat);

  let buildEnrollment: PromotionBuildArtifactInput['enrollment'] | undefined;
  let buildArtifactDirectory: string | undefined;
  let buildEnrollmentPath: string | undefined;
  let buildEnrollmentDigest: string | undefined;
  if (
    raw.buildEnrollmentPath !== undefined ||
    raw.buildArtifactDirectory !== undefined
  ) {
    const path = requireNonEmptyString(
      raw.buildEnrollmentPath,
      'buildEnrollmentPath',
    );
    const buildText = readConfigFile(
      path,
      'buildEnrollmentPath',
      MAX_ENROLLMENT_BYTES,
      true,
      readProtectedFile,
    );
    const enrollmentRealPath = realpathSync(path);
    if (!outsideCheckout(enrollmentRealPath, derivation.repositoryRoot))
      throw invalid('buildEnrollmentPath must be outside the checkout');
    buildEnrollmentPath = path;
    buildEnrollmentDigest = digestText(buildText);
    buildArtifactDirectory = requireNonEmptyString(
      raw.buildArtifactDirectory,
      'buildArtifactDirectory',
    );
    if (!isAbsolute(buildArtifactDirectory))
      throw invalid('buildArtifactDirectory must be absolute');
    let parsed: unknown;
    try {
      parsed = JSON.parse(buildText);
    } catch {
      throw invalid('buildEnrollmentPath must contain a build public key');
    }
    if (
      !isPlainObject(parsed) ||
      Object.keys(parsed).length !== 1 ||
      typeof parsed.publicKeyPem !== 'string'
    )
      throw invalid('buildEnrollmentPath must contain only publicKeyPem');
    try {
      const key = createPublicKey(parsed.publicKeyPem);
      if (key.asymmetricKeyType !== 'ed25519') throw new Error();
      const der = key.export({ type: 'spki', format: 'der' });
      for (const signer of enrollment.signers) {
        if (
          der.equals(
            createPublicKey(signer.publicKeyPem).export({
              type: 'spki',
              format: 'der',
            }),
          )
        )
          throw invalid('Build and report signing keys must be distinct');
      }
    } catch (error) {
      if (error instanceof PromotionServiceConfigError) throw error;
      throw invalid('Build or report public key is invalid');
    }
    buildEnrollment = {
      target: {
        repository,
        candidateBranch: PROMOTION_SERVICE_CANDIDATE_BRANCH,
        baseBranch: PROMOTION_SERVICE_BASE_BRANCH,
        channel: PROMOTION_SERVICE_CHANNEL,
      },
      publicKeyPem: parsed.publicKeyPem,
    };
  }

  const intendedUse = raw.intendedUse ?? 'real-approval';
  if (intendedUse !== 'real-approval')
    throw invalid('intendedUse must be real-approval');
  const reviewProviderIdentityDigest = raw.reviewProviderIdentityDigest;
  if (
    typeof reviewProviderIdentityDigest !== 'string' ||
    !SHA256_PATTERN.test(reviewProviderIdentityDigest)
  )
    throw invalid('reviewProviderIdentityDigest must be a lowercase SHA-256');
  if (raw.deploymentMode !== 'single-instance')
    throw invalid(
      'deploymentMode must be single-instance; this service has no cross-process fencing',
    );

  return {
    repository,
    appId,
    installationId,
    privateKeyPem,
    webhookSecret,
    trustedBotUserId,
    trustedCheckAppId,
    sqlitePath,
    ...(handoffDirectory === undefined
      ? {}
      : { handoffDirectory, handoffGroupId: handoffGroupId! }),
    holderId,
    leaseHolderId,
    reportTtlMs,
    port,
    candidateBranch: PROMOTION_SERVICE_CANDIDATE_BRANCH,
    baseBranch: PROMOTION_SERVICE_BASE_BRANCH,
    channel: PROMOTION_SERVICE_CHANNEL,
    enrollmentPath,
    enrollment,
    enrollmentDigest: digestText(enrollmentText),
    ...(buildEnrollmentPath === undefined
      ? {}
      : { buildEnrollmentPath, buildEnrollmentDigest }),
    ...(buildEnrollment === undefined
      ? {}
      : { buildEnrollment, buildArtifactDirectory: buildArtifactDirectory! }),
    derivation,
    intendedUse: 'real-approval',
    reviewProvider: {
      kind: 'omp',
      production: true,
      identityDigest: reviewProviderIdentityDigest,
    },
    deploymentMode: 'single-instance',
  };
}

// ============================================================================
// Trusted current-state, checks and publication wiring
// ============================================================================

export const PROMOTION_REQUIRED_CHECK_NAME = 'Test & Build Gate';
export const PROMOTION_VERIFICATION_CHECK_NAME = 'Insights Verification';
export const PROMOTION_SINGLE_INSTANCE_REQUIREMENT =
  'Deployment-enforced: run exactly one promotion service instance against the SQLite store, and drain the previous instance before starting another. This writer serializes publications only inside one process; it provides no cross-process fencing and never claims any.';

export interface PromotionCheckRunReader {
  listCheckRuns(
    revision: string,
    checkName?: string,
  ): Promise<readonly GitHubCheckRun[]>;
}

function newestCheckRun(
  runs: readonly GitHubCheckRun[],
  name: string,
  trustedCheckAppId: number,
): GitHubCheckRun | null {
  let newest: GitHubCheckRun | null = null;
  for (const run of runs) {
    if (run.name !== name || run.appId !== trustedCheckAppId) continue;
    if (newest === null || run.id > newest.id) newest = run;
  }
  return newest;
}

function checkPrerequisite(run: GitHubCheckRun): PromotionPrerequisite {
  if (run.status !== 'completed')
    return {
      name: run.name,
      status: 'pending',
      details: `CHECK_STATUS_${run.status.toUpperCase()}`,
    };
  if (run.conclusion === 'success') {
    return { name: run.name, status: 'success' };
  }
  return {
    name: run.name,
    status: 'failure',
    details: `CHECK_CONCLUSION_${(run.conclusion ?? 'MISSING').toUpperCase()}`,
  };
}

/**
 * Refuse any check-run answer that is not for the exact candidate revision.
 * GitHub's endpoint is commit-scoped; a mismatched row means the resolver
 * cannot be trusted for this candidate.
 */
function checksArePinnedToCandidate(
  runs: readonly GitHubCheckRun[],
  candidateRevision: string,
  trustedCheckAppId: number,
): boolean {
  return runs.every(
    (run) =>
      run.appId !== trustedCheckAppId ||
      (run.name !== PROMOTION_REQUIRED_CHECK_NAME &&
        run.name !== PROMOTION_VERIFICATION_CHECK_NAME) ||
      run.headSha === candidateRevision,
  );
}

/**
 * Require the trusted app's exact candidate `Test & Build Gate` to be a
 * completed success. Its `Insights Verification` must also succeed when
 * present. Other apps' checks are not prerequisites. Pending, failed, missing,
 * ambiguous-SHA and API-error outcomes fail closed.
 */
export function createPromotionPrerequisiteResolver(
  github: PromotionCheckRunReader,
  trustedCheckAppId: number,
): PromotionPrerequisiteResolver {
  requirePositiveInteger(trustedCheckAppId, 'trustedCheckAppId');
  return async (input) => {
    let runs: readonly GitHubCheckRun[];
    try {
      runs = await github.listCheckRuns(input.candidateRevision);
    } catch {
      return [
        {
          name: PROMOTION_REQUIRED_CHECK_NAME,
          status: 'failure',
          details: 'CHECK_LOOKUP_FAILED',
        },
      ];
    }
    if (
      !checksArePinnedToCandidate(
        runs,
        input.candidateRevision,
        trustedCheckAppId,
      )
    ) {
      return [
        {
          name: PROMOTION_REQUIRED_CHECK_NAME,
          status: 'failure',
          details: 'CHECK_SHA_MISMATCH',
        },
        {
          name: PROMOTION_VERIFICATION_CHECK_NAME,
          status: 'failure',
          details: 'CHECK_SHA_MISMATCH',
        },
      ];
    }

    const required = newestCheckRun(
      runs,
      PROMOTION_REQUIRED_CHECK_NAME,
      trustedCheckAppId,
    );
    if (!required) {
      return [
        {
          name: PROMOTION_REQUIRED_CHECK_NAME,
          status: 'failure',
          details: 'CHECK_MISSING',
        },
      ];
    }
    const prerequisites: PromotionPrerequisite[] = [
      checkPrerequisite(required),
    ];
    const verification = newestCheckRun(
      runs,
      PROMOTION_VERIFICATION_CHECK_NAME,
      trustedCheckAppId,
    );
    if (verification) prerequisites.push(checkPrerequisite(verification));
    return prerequisites;
  };
}

/**
 * Serialize publication tasks inside this process. Cross-process exclusion
 * remains a deployment requirement: exactly one instance and overlap drain.
 */
export function createSingleProcessPublicationWriter(): PromotionPublicationWriter {
  let tail: Promise<unknown> = Promise.resolve();
  return {
    serialize<T>(task: () => Promise<T>): Promise<T> {
      const run = tail.then(task);
      tail = run.then(
        () => undefined,
        () => undefined,
      );
      return run;
    },
  };
}

export interface PromotionStateResolverDependencies {
  /** Explicit fixture seam; production creates an artifact-bound validator. */
  readonly validator?: SynchronousPromotionValidatorAdapter;
  readonly getReport: (reportId: string) => PromotionReportRecord | null;
  readonly listReports: () => readonly PromotionReportRecord[];
  /** Test seam; production uses the trusted promotion-inputs derivation. */
  readonly deriveInputs?: (
    options: PromotionInputDerivationOptions,
  ) => DerivedPromotionCandidateInputs;
}

export interface PromotionProtectedDirectoryEntry {
  readonly isDirectory: boolean;
  readonly uid: number;
  readonly mode: number;
}

/**
 * Protected directories may belong to root (operator configuration or an
 * independent build authority) or to the service identity. Group and world
 * write are always refused; a root-owned sticky directory such as `/tmp` stays
 * valid as an ancestor.
 */
export function isProtectedDirectoryEntry(
  entry: PromotionProtectedDirectoryEntry,
  serviceUid: number | undefined = process.getuid?.(),
): boolean {
  const stickyRoot = entry.uid === 0 && (entry.mode & 0o1000) !== 0;
  return (
    entry.isDirectory &&
    (serviceUid === undefined || entry.uid === 0 || entry.uid === serviceUid) &&
    ((entry.mode & 0o022) === 0 || stickyRoot)
  );
}

export interface PromotionProtectedFileEntry {
  readonly isFile: boolean;
  readonly uid: number;
  readonly mode: number;
  readonly nlink: number;
  readonly size: number;
}

/**
 * Private files (configuration, enrollment, secrets and submitted reports)
 * must be service-owned and inaccessible to group and world. Build artifacts
 * may be root-owned for a separate builder, but no file may be group or world
 * writable and every file must be a single-link regular file.
 */
export function isProtectedFileEntry(
  entry: PromotionProtectedFileEntry,
  maximum: number,
  privateOnly: boolean,
  serviceUid: number | undefined = process.getuid?.(),
): boolean {
  const ownerAccepted = privateOnly
    ? serviceUid === undefined || entry.uid === serviceUid
    : serviceUid === undefined || entry.uid === 0 || entry.uid === serviceUid;
  return (
    entry.isFile &&
    ownerAccepted &&
    entry.nlink === 1 &&
    (entry.mode & (privateOnly ? 0o077 : 0o022)) === 0 &&
    entry.size <= maximum
  );
}

function protectedDirectory(path: string): string {
  const canonical = realpathSync(path);
  let current = canonical;
  for (;;) {
    const info = lstatSync(current);
    if (
      !isProtectedDirectoryEntry({
        isDirectory: info.isDirectory(),
        uid: info.uid,
        mode: info.mode,
      })
    )
      throw new Error('PROMOTION_ARTIFACT_DIRECTORY_INSECURE');
    const parent = dirname(current);
    if (parent === current) return canonical;
    current = parent;
  }
}

function outsideCheckout(path: string, checkout: string): boolean {
  const rel = relative(realpathSync(checkout), path);
  return (
    rel !== '' && (rel === '..' || rel.startsWith('../') || isAbsolute(rel))
  );
}

function readProtectedArtifact(
  path: string,
  maximum: number,
  privateOnly = false,
): Uint8Array {
  const fd = openSync(path, constants.O_RDONLY | constants.O_NOFOLLOW);
  try {
    const info = fstatSync(fd);
    if (
      !isProtectedFileEntry(
        {
          isFile: info.isFile(),
          uid: info.uid,
          mode: info.mode,
          nlink: info.nlink,
          size: info.size,
        },
        maximum,
        privateOnly,
      )
    )
      throw new Error('PROMOTION_ARTIFACT_FILE_INSECURE');
    const bytes = Buffer.alloc(info.size + 1);
    let offset = 0;
    while (offset < bytes.length) {
      const count = readSync(fd, bytes, offset, bytes.length - offset, null);
      if (count === 0) break;
      offset += count;
    }
    const after = fstatSync(fd);
    if (
      offset !== info.size ||
      after.size !== info.size ||
      after.mtimeMs !== info.mtimeMs ||
      after.ctimeMs !== info.ctimeMs ||
      after.mode !== info.mode ||
      after.uid !== info.uid ||
      after.nlink !== info.nlink
    )
      throw new Error('PROMOTION_ARTIFACT_CHANGED');
    return bytes.subarray(0, offset);
  } finally {
    closeSync(fd);
  }
}

function readProtectedConfigFile(
  path: string,
  maximum: number,
  privateOnly: boolean,
): Uint8Array {
  const directory = protectedDirectory(dirname(path));
  return readProtectedArtifact(
    join(directory, basename(path)),
    maximum,
    privateOnly,
  );
}

function enrollmentGuard(config: PromotionServiceConfig): () => void {
  let invalidated = false;
  return () => {
    if (invalidated) throw new Error('PROMOTION_ENROLLMENT_CHANGED');
    try {
      const readDigest = (path: string) =>
        digestText(
          new TextDecoder('utf-8', { fatal: true, ignoreBOM: true }).decode(
            readProtectedConfigFile(path, MAX_ENROLLMENT_BYTES, true),
          ),
        );
      if (
        readDigest(config.enrollmentPath) !== config.enrollmentDigest ||
        (config.buildEnrollmentPath !== undefined &&
          readDigest(config.buildEnrollmentPath) !==
            config.buildEnrollmentDigest)
      )
        throw new Error('changed');
    } catch {
      invalidated = true;
      throw new Error('PROMOTION_ENROLLMENT_CHANGED');
    }
  };
}

export interface PromotionBuildPackageLoadOptions {
  /** Build-authority enrollment this package is read for. */
  readonly enrollment: PromotionBuildArtifactInput['enrollment'];
  /** Exact 40-hex revision; the package directory basename must match. */
  readonly revision: string;
  /** Reject a package that resolves inside this trusted checkout. */
  readonly repositoryRoot?: string;
}

const BUILD_PACKAGE_LIMITS = {
  statement: 64 * 1024,
  signature: 1024,
  bundle: 128 * 1024 * 1024,
  metadata: 16 * 1024 * 1024,
  targetBinding: 16 * 1024 * 1024,
} as const;

/**
 * Read exactly one immutable build package from its protected revision
 * directory. The immediate directory and every ancestor must be root- or
 * service-owned with no group/world write; the five files must be regular,
 * single-link, non-writable snapshots at the exact documented names. Symlinks
 * fail closed. The bytes are read once and the statement is parsed here;
 * signature verification remains the caller's responsibility.
 *
 * Exported for both the service and the separately provisioned build producer.
 */
export function loadPromotionBuildPackage(
  directory: string,
  options: PromotionBuildPackageLoadOptions,
): PromotionBuildArtifactInput {
  const { enrollment, revision, repositoryRoot } = options;
  if (!/^[0-9a-f]{40}$/.test(revision))
    throw new Error('PROMOTION_BUILD_ARTIFACTS_UNAVAILABLE');
  if (
    typeof directory !== 'string' ||
    !isAbsolute(directory) ||
    resolve(directory) !== directory ||
    basename(directory) !== revision
  )
    throw new Error('PROMOTION_ARTIFACT_DIRECTORY_INSECURE');
  if (
    lstatSync(directory).isSymbolicLink() ||
    protectedDirectory(directory) !== directory
  )
    throw new Error('PROMOTION_ARTIFACT_DIRECTORY_INSECURE');
  if (
    repositoryRoot !== undefined &&
    !outsideCheckout(directory, repositoryRoot)
  )
    throw new Error('PROMOTION_ARTIFACT_DIRECTORY_IN_CHECKOUT');
  const read = (name: string, maximum: number) =>
    readProtectedArtifact(join(directory, name), maximum);
  const statementBytes = read('statement.json', BUILD_PACKAGE_LIMITS.statement);
  let statement: PromotionBuildArtifactStatement;
  try {
    statement = JSON.parse(
      new TextDecoder('utf-8', { fatal: true }).decode(statementBytes),
    ) as PromotionBuildArtifactStatement;
  } catch {
    throw new Error('PROMOTION_BUILD_ARTIFACTS_UNAVAILABLE');
  }
  const signatureBytes = read('signature.txt', BUILD_PACKAGE_LIMITS.signature);
  let signatureBase64: string;
  try {
    signatureBase64 = new TextDecoder('utf-8', { fatal: true })
      .decode(signatureBytes)
      .replace(/\n$/, '');
  } catch {
    throw new Error('PROMOTION_BUILD_ARTIFACTS_UNAVAILABLE');
  }
  return {
    enrollment,
    statement,
    signatureBase64,
    bundleBytes: read('bundle.mpp', BUILD_PACKAGE_LIMITS.bundle),
    metadataBytes: read('metadata.json', BUILD_PACKAGE_LIMITS.metadata),
    targetBindingBytes: read(
      'binding.json',
      BUILD_PACKAGE_LIMITS.targetBinding,
    ),
  };
}

function loadBuildArtifacts(
  config: PromotionServiceConfig,
  revision: string,
): PromotionBuildArtifactInput {
  if (
    !config.buildEnrollment ||
    !config.buildArtifactDirectory ||
    !/^[0-9a-f]{40}$/.test(revision)
  )
    throw new Error('PROMOTION_BUILD_ARTIFACTS_UNAVAILABLE');
  if (lstatSync(config.buildArtifactDirectory).isSymbolicLink())
    throw new Error('PROMOTION_ARTIFACT_DIRECTORY_INSECURE');
  const root = protectedDirectory(config.buildArtifactDirectory);
  if (!outsideCheckout(root, config.derivation.repositoryRoot))
    throw new Error('PROMOTION_ARTIFACT_DIRECTORY_IN_CHECKOUT');
  return loadPromotionBuildPackage(join(root, revision), {
    enrollment: config.buildEnrollment,
    revision,
    repositoryRoot: config.derivation.repositoryRoot,
  });
}

function latestReportFor(
  reports: readonly PromotionReportRecord[],
  candidateRevision: string,
  baseRevision: string,
  target: {
    readonly repository: string;
    readonly candidateBranch: string;
    readonly baseBranch: string;
    readonly channel: string;
  },
): PromotionReportRecord | null {
  let latest: PromotionReportRecord | null = null;
  for (const report of reports) {
    if (
      report.candidateRevision !== candidateRevision ||
      report.baseRevision !== baseRevision ||
      report.target.repository !== target.repository ||
      report.target.candidateBranch !== target.candidateBranch ||
      report.target.baseBranch !== target.baseBranch ||
      report.target.channel !== target.channel
    )
      continue;
    if (
      latest === null ||
      report.createdAtMs > latest.createdAtMs ||
      (report.createdAtMs === latest.createdAtMs &&
        report.reportId > latest.reportId)
    )
      latest = report;
  }
  return latest;
}

/**
 * Rebuild the exact current state from trusted local Git and tool bytes.
 *
 * All content-bound fields (target, refs, metadata, bundle, target binding,
 * source closure, relevant inputs and policy digests) are re-derived and the
 * selected report must match them by `assertPromotionReportMatchesDerivedInputs`.
 * An incoming report is unverified and never stored by this resolver; the
 * caller must verify its envelope against the resulting current state.
 * `intendedUse` and the production OMP provider are pinned from trusted
 * configuration. Evidence and engine identities are report provenance fields
 * that cannot be reproduced offline while the OMP provider is blocked; they
 * are used only after the independent match passes.
 */
export function createPromotionCurrentStateResolver(
  config: PromotionServiceConfig,
  dependencies: PromotionStateResolverDependencies,
): PromotionCurrentStateResolver {
  const deriveInputs =
    dependencies.deriveInputs ?? derivePromotionCandidateInputs;
  return async (input) => {
    const target = {
      repository: config.repository,
      candidateBranch: config.candidateBranch,
      baseBranch: config.baseBranch,
      channel: config.channel,
    } as const;
    if (
      input.repository !== config.repository ||
      input.candidateBranch !== config.candidateBranch ||
      input.baseBranch !== config.baseBranch
    )
      throw new Error('PROMOTION_CURRENT_STATE_TARGET_MISMATCH');

    const derivation = config.derivation;
    const buildArtifacts =
      !config.buildEnrollment &&
      dependencies.validator &&
      dependencies.deriveInputs
        ? undefined
        : loadBuildArtifacts(config, input.candidateRevision);
    // Authenticate the independently supplied base package before resolving
    // refs. Candidate derivation checks both branch heads again after its
    // reads, so a moved base cannot be substituted for this exact revision.
    // This authenticates the builder's assertion, not build isolation or
    // completeness, and does not itself classify impact.
    if (buildArtifacts !== undefined) {
      const baseArtifacts = loadBuildArtifacts(config, input.baseRevision);
      verifyPromotionBuildArtifacts({
        ...baseArtifacts,
        expectedTarget: target,
        expectedCandidateRevision: input.baseRevision,
      });
    }
    const validator =
      dependencies.validator ??
      createPromotionValidatorAdapter({
        repositoryRoot: derivation.repositoryRoot,
        ...(derivation.datasetPath === undefined
          ? {}
          : { datasetPath: derivation.datasetPath }),
        validatorSourcePaths: derivation.validatorSourcePaths,
        ...(derivation.validatorVersion === undefined
          ? {}
          : { expectedValidatorVersion: derivation.validatorVersion }),
        ...(derivation.validatorDigest === undefined
          ? {}
          : { expectedValidatorDigest: derivation.validatorDigest }),
        ...(buildArtifacts === undefined ? {} : { buildArtifacts }),
      });
    const derived = deriveInputs({
      repositoryRoot: derivation.repositoryRoot,
      target,
      ...(input.queueContext === undefined
        ? {}
        : { queueContext: input.queueContext }),
      ...(buildArtifacts === undefined ? {} : { buildArtifacts }),
      ...(derivation.datasetPath === undefined
        ? {}
        : { datasetPath: derivation.datasetPath }),
      metadataPath: derivation.metadataPath,
      bundlePath: derivation.bundlePath,
      targetBindingPath: derivation.targetBindingPath,
      bundleVersion: derivation.bundleVersion,
      promptPath: derivation.promptPath,
      schemaPath: derivation.schemaPath,
      modelConfigPath: derivation.modelConfigPath,
      policyPath: derivation.policyPath,
      source: {
        requiredPaths: derivation.sourceRequiredPaths,
        sharedDirectories: derivation.sourceSharedDirectories,
      },
      expectedCandidateRevision: input.candidateRevision,
      expectedBaseRevision: input.baseRevision,
    });

    const validation = validator.validate({
      target: derived.target,
      candidateRevision: derived.candidateRevision,
      baseRevision: derived.baseRevision,
      relevantInputs: derived.inputs,
      metadata: derived.metadataFile,
      bundle: derived.bundleFile,
      targetBinding: derived.targetBindingFile,
    });
    if (validation.status !== 'passed')
      throw new Error('PROMOTION_VALIDATION_FAILED');

    if (
      input.incomingReport &&
      input.incomingReport.reportId !== input.reportId
    )
      throw new Error('PROMOTION_REPORT_ID_MISMATCH');
    const report = input.incomingReport
      ? input.incomingReport
      : input.reportId
        ? dependencies.getReport(input.reportId)?.report
        : latestReportFor(
            dependencies.listReports(),
            input.candidateRevision,
            input.baseRevision,
            target,
          )?.report;
    if (!report) throw new Error('PROMOTION_REPORT_MISSING');

    const reportIntent = report.intendedUse;
    const reportProvider = report.reviewProvider;
    if (reportIntent !== config.intendedUse)
      throw new Error('PROMOTION_INTENDED_USE_MISMATCH');
    if (
      reportProvider.kind !== config.reviewProvider.kind ||
      reportProvider.production !== config.reviewProvider.production ||
      reportProvider.identityDigest !== config.reviewProvider.identityDigest
    )
      throw new Error('PROMOTION_REVIEW_PROVIDER_MISMATCH');

    assertPromotionReportMatchesDerivedInputs(report, derived);

    const digestFor = (kind: PromotionInputKind): string => {
      const entry = derived.inputs.find(
        (inputEntry) => inputEntry.kind === kind,
      );
      if (!entry) throw new Error(`PROMOTION_INPUT_MISSING_${kind}`);
      return entry.sha256;
    };
    const currentInput: PromotionCurrentStateDerivationInput = {
      target: derived.target,
      candidateRevision: derived.candidateRevision,
      baseRevision: derived.baseRevision,
      intendedUse: config.intendedUse,
      reviewProvider: config.reviewProvider,
      inputs: [...derived.inputs, ...(derived.removedInputs ?? [])],
      metadata: {
        path: derived.metadata.path,
        sha256: derived.metadata.sha256,
      },
      bundle: {
        version: derived.bundle.version,
        sha256: derived.bundle.sha256,
      },
      targetFingerprint: derived.targetBinding.sha256,
      sourceClosureFingerprint: derived.sourceClosure.fingerprint,
      validation,
      evidenceDigest: report.evidenceDigest,
      engine: report.engine,
      promptPolicyDigest: digestFor('prompt'),
      schemaPolicyDigest: digestFor('schema'),
      modelConfigDigest: digestFor('model-config'),
      enforcementPolicyDigest: digestFor('policy'),
    };
    return derivePromotionCurrentState(currentInput);
  };
}

// ============================================================================
// Runtime composition
// ============================================================================

/** The gate and detection surfaces the HTTP layer needs. */
export interface PromotionServiceApp {
  /**
   * Authenticate an envelope before queueing it. Ingestion rechecks the
   * enrollment and signature under serialization; an identical stored report
   * is only an idempotent receipt, not a fresh authorization.
   */
  verifyIncomingEnvelope(envelope: PromotionReportEnvelope): void;
  ingestReport(
    envelope: PromotionReportEnvelope,
    options?: PromotionIngestOptions,
  ): Promise<PromotionReportRecord>;
  handleWebhook(
    request: PromotionWebhookRequest,
  ): Promise<PromotionWebhookResult>;
  reconcile(options?: { reportId?: string }): Promise<PromotionGateResult>;
  revalidate(): Promise<PromotionGateResult>;
}

export interface PromotionServiceDetection {
  handlePush(request: PromotionPushRequest): Promise<PromotionDetectionOutcome>;
}

export interface PromotionServiceRuntimeOptions {
  readonly githubFetch?: GitHubFetch;
  readonly now?: () => number;
  /** Test seam for the durable store; production uses `createPromotionStore`. */
  readonly store?: PromotionStore;
  readonly app?: PromotionServiceApp;
  readonly detection?: PromotionServiceDetection;
  /** Test seam for the deterministic validator adapter. */
  readonly validator?: SynchronousPromotionValidatorAdapter;
  /** Test seam for the trusted Git derivation. */
  readonly deriveInputs?: (
    options: PromotionInputDerivationOptions,
  ) => DerivedPromotionCandidateInputs;
  /** Test seam for GitHub check-run reads. */
  readonly checks?: PromotionCheckRunReader;
  /** Test seam for the publication serialization boundary. */
  readonly publicationWriter?: PromotionPublicationWriter;
  /** Test seam for the live enrollment check. */
  readonly assertEnrollmentCurrent?: () => void;
  /**
   * Schedules gate reconciliation after the detection lease is released.
   * The default queues behind detection; it must never run synchronously
   * inside the scheduler's enqueue callback.
   */
  readonly dispatch?: (target: PromotionDetectionTarget) => void;
}

export interface PromotionServiceRuntime {
  readonly config: PromotionServiceConfig;
  readonly store: PromotionStore;
  readonly github: GitHubPromotionClient;
  readonly app: PromotionServiceApp;
  readonly detection: PromotionServiceDetection;
  readonly service: PromotionService;
  close(): void;
}

export function createPromotionRuntime(
  config: PromotionServiceConfig,
  options: PromotionServiceRuntimeOptions = {},
): PromotionServiceRuntime {
  const now = options.now ?? Date.now;
  const github =
    options.githubFetch !== undefined
      ? new GitHubPromotionClient({
          appId: config.appId,
          installationId: config.installationId,
          privateKeyPem: config.privateKeyPem,
          repository: config.repository,
          fetch: options.githubFetch,
          now,
        })
      : new GitHubPromotionClient({
          appId: config.appId,
          installationId: config.installationId,
          privateKeyPem: config.privateKeyPem,
          repository: config.repository,
          now,
        });
  let lockPath: string | null = null;
  if (options.store === undefined && config.sqlitePath !== ':memory:') {
    const parent = protectedDirectory(dirname(config.sqlitePath));
    const path = join(parent, basename(config.sqlitePath));
    try {
      const info = lstatSync(path);
      if (
        info.isSymbolicLink() ||
        info.nlink !== 1 ||
        realpathSync(path) !== path
      )
        throw new Error('Promotion SQLite path must not be linked');
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code !== 'ENOENT') throw error;
    }
    lockPath = `${path}.promotion-writer-lock`;
    try {
      mkdirSync(lockPath, { mode: 0o700 });
    } catch {
      throw new Error(
        'Promotion writer lock unavailable; stop other writers or remove a stale lock after confirming they are stopped',
      );
    }
  }
  let store: PromotionStore | undefined;
  try {
    store =
      options.store ??
      createPromotionStore(config.sqlitePath, {
        enrollment: config.enrollment,
        migrationNowMs: now(),
      });
    const ownedStore = store;
    const runtime = composeRuntime(config, options, now, github, ownedStore);
    const close = runtime.close;
    let closed = false;
    return {
      ...runtime,
      close: () => {
        if (closed) return;
        closed = true;
        close();
        if (lockPath) rmdirSync(lockPath);
      },
    };
  } catch (error) {
    if (options.store === undefined) store?.close();
    if (lockPath) rmdirSync(lockPath);
    throw error;
  }
}

function composeRuntime(
  config: PromotionServiceConfig,
  options: PromotionServiceRuntimeOptions,
  now: () => number,
  github: GitHubPromotionClient,
  store: PromotionStore,
): PromotionServiceRuntime {
  const assertEnrollmentCurrent =
    options.assertEnrollmentCurrent ?? enrollmentGuard(config);
  const rawApp =
    options.app ??
    new PromotionApp({
      github,
      store,
      repository: config.repository,
      webhookSecret: config.webhookSecret,
      trustedBotUserId: config.trustedBotUserId,
      leaseHolderId: config.leaseHolderId,
      channel: config.channel,
      resolveCurrentState: (() => {
        const resolve = createPromotionCurrentStateResolver(config, {
          ...(options.validator === undefined
            ? {}
            : { validator: options.validator }),
          getReport: (reportId) => store.getReport(reportId),
          listReports: () => store.listReports(),
          ...(options.deriveInputs === undefined
            ? {}
            : { deriveInputs: options.deriveInputs }),
        });
        return (input) => {
          assertEnrollmentCurrent();
          return resolve(input);
        };
      })(),
      resolvePrerequisites: createPromotionPrerequisiteResolver(
        options.checks ?? github,
        config.trustedCheckAppId,
      ),
      // Serialized in-process publication plus the explicit deployment
      // requirement above: exactly one instance, previous one drained. No
      // cross-process fencing is claimed. The production OMP provider
      // remains blocked; this service never invokes providers.
      publicationWriter:
        options.publicationWriter ?? createSingleProcessPublicationWriter(),
      now,
    });
  let pending: Promise<unknown> = Promise.resolve();
  const serialize = <T>(task: () => Promise<T>): Promise<T> => {
    const result = pending.then(task);
    pending = result.catch(() => {});
    return result;
  };
  const pendingReports = new Set<string>();
  const failedReports = new Map<string, number>();
  const retryCooldownMs = 2_000;
  const maxFailedReports = 256;
  const checkIncoming = (
    envelope: PromotionReportEnvelope,
  ): {
    digest: string;
    stored: PromotionReportRecord | null;
  } => {
    assertEnrollmentCurrent();
    rawApp.verifyIncomingEnvelope(envelope);
    const digest = createHash('sha256')
      .update(canonicalJson(envelope))
      .digest('hex');
    const stored = store.getReport(envelope.report.reportId);
    if (
      stored &&
      (stored.envelopeDigest !== digest ||
        stored.reportDigest !== promotionReportDigest(envelope.report))
    )
      throw new Error('CONFLICTING_REPORT_ENVELOPE');
    return { digest, stored };
  };
  const app: PromotionServiceApp = {
    verifyIncomingEnvelope: (envelope) => {
      checkIncoming(envelope);
    },
    ingestReport: async (envelope, options) => {
      const incoming = checkIncoming(envelope);
      if (incoming.stored) return incoming.stored;
      const reportId = envelope.report.reportId;
      if (pendingReports.has(reportId))
        throw new Error('REPORT_INGESTION_IN_PROGRESS');
      const retryAfter = failedReports.get(incoming.digest);
      if (retryAfter !== undefined && now() < retryAfter)
        throw new Error('REPORT_RETRY_COOLDOWN');
      failedReports.delete(incoming.digest);
      pendingReports.add(reportId);
      try {
        return await serialize(async () => {
          const current = checkIncoming(envelope);
          if (current.stored) return current.stored;
          try {
            const report = await rawApp.ingestReport(envelope, options);
            failedReports.delete(incoming.digest);
            return report;
          } catch (error) {
            const time = now();
            for (const [key, expiry] of failedReports)
              if (expiry <= time) failedReports.delete(key);
            if (failedReports.size >= maxFailedReports)
              failedReports.delete(failedReports.keys().next().value!);
            failedReports.set(incoming.digest, time + retryCooldownMs);
            throw error;
          }
        });
      } finally {
        pendingReports.delete(reportId);
      }
    },
    handleWebhook: (request) => serialize(() => rawApp.handleWebhook(request)),
    reconcile: (options) => serialize(() => rawApp.reconcile(options)),
    revalidate: () => serialize(() => rawApp.revalidate()),
  };
  const dispatch =
    options.dispatch ??
    ((_target: PromotionDetectionTarget): void => {
      // Queue behind detection so the target lease is released first.
      void app.reconcile().then(
        (result) => {
          if (!result.ok)
            console.error(
              `promotion reconciliation failed: ${result.reason ?? 'unknown'}`,
            );
        },
        () => {
          console.error('promotion reconciliation failed unexpectedly');
        },
      );
    });
  const rawDetection =
    options.detection ??
    createPromotionDetectionScheduler({
      repository: config.repository,
      webhookSecret: config.webhookSecret,
      github,
      store,
      holderId: config.holderId,
      channel: config.channel,
      now,
      enqueue: (target) => {
        dispatch(target);
      },
    });
  const detection: PromotionServiceDetection = {
    handlePush: (request) => serialize(() => rawDetection.handlePush(request)),
  };
  const service = createPromotionService(
    { port: config.port, webhookSecret: config.webhookSecret },
    {
      app,
      detection,
      close: () => store.close(),
      drain: async () => {
        for (;;) {
          const current = pending;
          await current;
          if (current === pending) return;
        }
      },
    },
  );
  return {
    config,
    store,
    github,
    app,
    detection,
    service,
    close: () => {
      service.close();
    },
  };
}

// ============================================================================
// HTTP service
// ============================================================================

export interface PromotionServiceHttpOptions {
  readonly port: number;
  readonly webhookSecret: string;
  readonly maxBodyBytes?: number;
}

export interface PromotionServiceDependencies {
  readonly app: PromotionServiceApp;
  readonly detection: PromotionServiceDetection;
  readonly close?: () => void;
  /** Test seam for absolute body-read deadlines. */
  readonly scheduleBodyDeadline?: (callback: () => void) => () => void;
  readonly drain?: () => Promise<void>;
}

const JSON_HEADERS = {
  'content-type': 'application/json; charset=utf-8',
  'cache-control': 'no-store',
  'x-content-type-options': 'nosniff',
} as const;

const BODY_READ_TIMEOUT_MS = 10_000;
function scheduleDeadline(
  callback: () => void,
  milliseconds: number,
): () => void {
  const timer = setTimeout(callback, milliseconds);
  return () => clearTimeout(timer);
}

function jsonResponse(
  status: number,
  body: Record<string, unknown>,
  extraHeaders: Record<string, string> = {},
): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...JSON_HEADERS, ...extraHeaders },
  });
}

function webhookSignatureRejection(error: unknown): number {
  if (error instanceof WebhookVerificationError) {
    return error.reason === 'invalid-signature' ? 401 : 400;
  }
  if (error instanceof PromotionDetectionError) {
    switch (error.code) {
      case 'invalid-configuration':
      case 'invalid-delivery':
      case 'invalid-operator':
      case 'untrusted-ref':
      case 'deleted-ref':
      case 'head-not-a-commit':
      case 'head-resolution-failed':
      case 'candidate-head-unresolved':
      case 'delivery-conflict':
        return 400;
      default:
        return 500;
    }
  }
  return 500;
}

function appRejectionStatus(reason: string | null): number {
  if (reason === 'WEBHOOK_INVALID_SIGNATURE') return 401;
  if (reason !== null && reason.startsWith('WEBHOOK_')) return 400;
  return 500;
}

/** A gate result may not claim a published conclusion its status contradicts. */
function gateCheckContradicts(gate: PromotionGateResult): boolean {
  if (!gate.check) return false;
  const expected =
    gate.gateStatus === 'success'
      ? 'success'
      : gate.gateStatus === 'failure'
        ? 'failure'
        : null;
  return gate.check.conclusion !== expected;
}

export class PromotionService {
  readonly port: number;
  readonly maxBodyBytes: number;
  private readonly webhookSecret: string;
  private activeWebhooks = 0;
  private readonly app: PromotionServiceApp;
  private readonly detection: PromotionServiceDetection;
  private readonly drainRuntime: () => Promise<void>;
  private readonly scheduleBodyDeadline: (callback: () => void) => () => void;
  private readonly closeRuntime: () => void;
  private closed = false;

  constructor(
    options: PromotionServiceHttpOptions,
    dependencies: PromotionServiceDependencies,
  ) {
    if (
      typeof options?.port !== 'number' ||
      !Number.isSafeInteger(options.port) ||
      options.port <= 0 ||
      options.port > 65535
    )
      throw new TypeError('Promotion service port must be 1-65535');
    if (
      typeof dependencies?.app?.handleWebhook !== 'function' ||
      typeof dependencies.app.reconcile !== 'function' ||
      typeof dependencies.app.revalidate !== 'function'
    )
      throw new TypeError('Promotion service requires the gate app');
    if (typeof dependencies?.detection?.handlePush !== 'function')
      throw new TypeError('Promotion service requires push detection');
    if (
      dependencies.close !== undefined &&
      typeof dependencies.close !== 'function'
    )
      throw new TypeError('Promotion service close hook is invalid');
    if (
      typeof options.webhookSecret !== 'string' ||
      options.webhookSecret.length === 0
    )
      throw new TypeError('Promotion service requires a webhook secret');
    this.webhookSecret = options.webhookSecret;
    this.port = options.port;
    this.maxBodyBytes =
      options.maxBodyBytes ?? PROMOTION_SERVICE_MAX_BODY_BYTES;
    if (!Number.isSafeInteger(this.maxBodyBytes) || this.maxBodyBytes <= 0)
      throw new TypeError('Promotion service body limit is invalid');
    this.app = dependencies.app;
    this.detection = dependencies.detection;
    this.scheduleBodyDeadline =
      dependencies.scheduleBodyDeadline ??
      ((callback) => scheduleDeadline(callback, BODY_READ_TIMEOUT_MS));
    this.drainRuntime = dependencies.drain ?? (async () => {});
    this.closeRuntime = dependencies.close ?? (() => {});
  }

  /** Idempotent runtime close. */
  close(): void {
    if (this.closed) return;
    this.closed = true;
    this.closeRuntime();
  }

  async drain(): Promise<void> {
    await this.drainRuntime();
  }

  async fetch(request: Request): Promise<Response> {
    let url: URL;
    try {
      url = new URL(request.url);
    } catch {
      return jsonResponse(400, { error: 'invalid_request' });
    }

    if (url.pathname === '/healthz') {
      if (request.method !== 'GET')
        return jsonResponse(
          405,
          { error: 'method_not_allowed' },
          { allow: 'GET' },
        );
      return jsonResponse(200, { status: 'ok' });
    }

    if (url.pathname !== '/webhook')
      return jsonResponse(404, { error: 'not_found' });
    if (request.method !== 'POST')
      return jsonResponse(
        405,
        { error: 'method_not_allowed' },
        { allow: 'POST' },
      );

    // Bound body readers and queued, authenticated webhook work together.
    // Revalidation and report ingestion are not subject to this admission cap.
    if (this.activeWebhooks >= 32)
      return jsonResponse(
        503,
        { error: 'webhook_capacity' },
        { 'retry-after': '1' },
      );
    this.activeWebhooks += 1;
    try {
      return await this.handleWebhookRequest(request);
    } finally {
      this.activeWebhooks -= 1;
    }
  }

  private async handleWebhookRequest(request: Request): Promise<Response> {
    const headers = request.headers;
    if (!headers.get('x-hub-signature-256'))
      return jsonResponse(401, {
        status: 'rejected',
        reason: 'missing_signature',
      });
    if (!headers.get('x-github-delivery'))
      return jsonResponse(400, {
        status: 'rejected',
        reason: 'missing_delivery',
      });

    const declaredLength = headers.get('content-length');
    if (declaredLength !== null) {
      const length = Number(declaredLength);
      if (!Number.isSafeInteger(length) || length < 0)
        return jsonResponse(400, {
          status: 'rejected',
          reason: 'invalid_length',
        });
      if (length > this.maxBodyBytes)
        return jsonResponse(413, { error: 'payload_too_large' });
    }

    let bytes: Uint8Array;
    let cancelRead: (() => void) | undefined;
    const deadline = Promise.withResolvers<null>();
    const cancelDeadline = this.scheduleBodyDeadline(() => {
      deadline.resolve(null);
      cancelRead?.();
    });
    try {
      const reader = request.body?.getReader();
      if (reader)
        cancelRead = () => {
          void reader.cancel().catch(() => {});
        };
      const readBody = async (): Promise<Uint8Array | 'too_large'> => {
        if (!reader) return new Uint8Array(await request.arrayBuffer());
        let buffer = new Uint8Array(0);
        let total = 0;
        for (;;) {
          const { done, value } = await reader.read();
          if (done) break;
          if (!value || value.byteLength === 0) continue;
          if (value.byteLength > this.maxBodyBytes - total) {
            cancelRead?.();
            return 'too_large';
          }
          const nextTotal = total + value.byteLength;
          if (nextTotal > buffer.byteLength) {
            const capacity = Math.min(
              this.maxBodyBytes,
              Math.max(nextTotal, 256, buffer.byteLength * 2),
            );
            const grown = new Uint8Array(capacity);
            grown.set(buffer.subarray(0, total));
            buffer = grown;
          }
          buffer.set(value, total);
          total = nextTotal;
        }
        return buffer.subarray(0, total);
      };
      const result = await Promise.race([readBody(), deadline.promise]);
      if (result === null) return jsonResponse(408, { error: 'body_timeout' });
      if (result === 'too_large')
        return jsonResponse(413, { error: 'payload_too_large' });
      bytes = result;
    } catch {
      return jsonResponse(400, {
        status: 'rejected',
        reason: 'unreadable_body',
      });
    } finally {
      cancelDeadline();
    }
    if (bytes.byteLength === 0)
      return jsonResponse(400, { status: 'rejected', reason: 'empty_body' });
    if (bytes.byteLength > this.maxBodyBytes)
      return jsonResponse(413, { error: 'payload_too_large' });

    if (
      !verifyWebhookSignature(
        this.webhookSecret,
        bytes,
        headers.get('x-hub-signature-256'),
      )
    )
      return jsonResponse(401, {
        status: 'rejected',
        reason: 'invalid_signature',
      });
    const webhookRequest: PromotionWebhookRequest = {
      headers,
      rawBody: bytes,
    };

    if (headers.get('x-github-event')?.toLowerCase() !== 'push')
      return this.dispatchApp(webhookRequest);

    try {
      // Detection queues reconciliation separately. This response acknowledges
      // ingestion only; startup and periodic revalidation retry publication.
      const outcome = await this.detection.handlePush({
        headers,
        rawBody: bytes,
      });
      return jsonResponse(202, {
        status: outcome.status,
        completed: outcome.completed,
      });
    } catch (error) {
      // A verified push to `main` (or another untrusted ref) is not detection
      // work; the gate app re-verifies and handles a base-ref change itself.
      if (
        error instanceof PromotionDetectionError &&
        (error.code === 'untrusted-ref' || error.code === 'deleted-ref')
      )
        return this.dispatchApp(webhookRequest);
      return jsonResponse(webhookSignatureRejection(error), {
        status: 'rejected',
      });
    }
  }

  private async dispatchApp(
    request: PromotionWebhookRequest,
  ): Promise<Response> {
    try {
      const result = await this.app.handleWebhook(request);
      // A missing check can leave an earlier remote success untouched. A
      // no-delta result deliberately has no candidate check to publish. A
      // published conclusion must also agree with the gate status.
      if (
        result.gate &&
        result.gate.reason !== 'NO_PROMOTION_DELTA' &&
        (!result.gate.check || gateCheckContradicts(result.gate))
      )
        return jsonResponse(503, {
          status: 'error',
          reason: 'CHECK_PUBLICATION_UNAVAILABLE',
        });
      if (result.status === 'rejected') {
        return jsonResponse(appRejectionStatus(result.reason), {
          status: 'rejected',
          reason: result.reason,
        });
      }
      return jsonResponse(202, {
        status: result.status,
        duplicate: result.status === 'duplicate',
      });
    } catch {
      return jsonResponse(500, { status: 'error' });
    }
  }
}

export function createPromotionService(
  options: PromotionServiceHttpOptions,
  dependencies: PromotionServiceDependencies,
): PromotionService {
  return new PromotionService(options, dependencies);
}

// ============================================================================
// CLI
// ============================================================================

export interface PromotionServerHandle {
  readonly port: number;
  stop(): void | Promise<void>;
}

export type PromotionServerFactory = (options: {
  readonly port: number;
  readonly fetch: (request: Request) => Promise<Response>;
}) => PromotionServerHandle;

export interface PromotionServiceCliDependencies {
  readonly stdout?: (message: string) => void;
  readonly stderr?: (message: string) => void;
  readonly loadConfig?: (path: string) => PromotionServiceConfig;
  readonly createRuntime?: (
    config: PromotionServiceConfig,
  ) => PromotionServiceRuntime;
  readonly serve?: PromotionServerFactory;
  /** Resolves when a shutdown signal is received (or immediately in tests). */
  readonly waitForShutdown?: () => Promise<void>;
  /** Test seam for the periodic timer; returns its cancellation hook. */
  readonly scheduleRecovery?: (callback: () => void) => () => void;
  /** Test seam for absolute local submission deadlines. */
  readonly scheduleHandoffDeadline?: (callback: () => void) => () => void;
}

interface ParsedArguments {
  readonly command: string;
  readonly configPath: string | null;
  readonly reportPath: string | null;
  readonly socketPath: string | null;
  readonly queueRef: string | null;
}

function parseArguments(argv: readonly string[]): ParsedArguments | null {
  const [command, ...rest] = argv;
  if (command === undefined) return null;
  if (!['serve', 'revalidate', 'ingest', 'submit'].includes(command))
    return null;
  let configPath: string | null = null;
  let reportPath: string | null = null;
  let socketPath: string | null = null;
  let queueRef: string | null = null;
  for (let index = 0; index < rest.length; index += 1) {
    const argument = rest[index]!;
    if (argument === '--config') {
      const value = rest[index + 1];
      if (value === undefined || value.startsWith('--') || configPath !== null)
        return null;
      configPath = value;
      index += 1;
    } else if (
      argument === '--report' &&
      (command === 'ingest' || command === 'submit')
    ) {
      const value = rest[index + 1];
      if (value === undefined || value.startsWith('--') || reportPath !== null)
        return null;
      reportPath = value;
      index += 1;
    } else if (
      argument === '--queue-ref' &&
      (command === 'ingest' || command === 'submit')
    ) {
      const value = rest[index + 1];
      if (
        value === undefined ||
        value.startsWith('--') ||
        queueRef !== null ||
        !isPromotionQueueRef(value)
      )
        return null;
      queueRef = value;
      index += 1;
    } else if (argument === '--socket' && command === 'submit') {
      const value = rest[index + 1];
      if (value === undefined || value.startsWith('--') || socketPath !== null)
        return null;
      socketPath = value;
      index += 1;
    } else {
      return null;
    }
  }
  if (command === 'submit') {
    if (configPath !== null || reportPath === null || socketPath === null)
      return null;
  } else if (
    configPath === null ||
    (command === 'ingest' && reportPath === null)
  )
    return null;
  return { command, configPath, reportPath, socketPath, queueRef };
}

/**
 * Encode one handoff body. A direct envelope keeps its exact protected bytes; a
 * queue ingestion adds only the operator-selected ref, which the service
 * re-verifies against GitHub before storing anything.
 */
function handoffPayload(
  bytes: Uint8Array,
  queueRef: string | null,
): Uint8Array {
  if (queueRef === null) return bytes;
  const envelope: unknown = JSON.parse(
    new TextDecoder('utf-8', { fatal: true }).decode(bytes),
  );
  return new TextEncoder().encode(JSON.stringify({ envelope, queueRef }));
}

function bunServerFactory(options: {
  readonly port: number;
  readonly fetch: (request: Request) => Promise<Response>;
}): PromotionServerHandle {
  const server = Bun.serve({
    port: options.port,
    hostname: '127.0.0.1',
    fetch: options.fetch,
  });
  return {
    port: server.port ?? options.port,
    stop: () => {
      server.stop(true);
    },
  };
}

const HANDOFF_TIMEOUT_MS = 10_000;
const HANDOFF_MAX_CLIENTS = 16;

function handoffPath(sqlitePath: string): string {
  if (sqlitePath === ':memory:')
    throw new Error('Local handoff requires a durable SQLite path');
  const parent = protectedDirectory(dirname(sqlitePath));
  if (parent !== resolve(dirname(sqlitePath)))
    throw new Error('Promotion handoff path must not contain symlinks');
  const directory = join(
    parent,
    `${basename(sqlitePath)}.promotion-writer-lock`,
  );
  const info = lstatSync(directory);
  if (
    !info.isDirectory() ||
    info.isSymbolicLink() ||
    info.uid !== process.getuid?.() ||
    (info.mode & 0o077) !== 0
  )
    throw new Error('Promotion handoff directory is insecure');
  return join(directory, 'report.sock');
}

function checkHandoffSocket(path: string, groupId?: number): void {
  const info = lstatSync(path);
  if (
    !info.isSocket() ||
    info.isSymbolicLink() ||
    info.uid !== process.getuid?.() ||
    (groupId === undefined
      ? (info.mode & 0o077) !== 0
      : info.gid !== groupId || (info.mode & 0o777) !== 0o620)
  )
    throw new Error('Promotion handoff socket is insecure');
}

async function startHandoff(
  runtime: PromotionServiceRuntime,
  path = handoffPath(runtime.config.sqlitePath),
  groupId?: number,
  scheduleHandoffDeadline: (callback: () => void) => () => void = (callback) =>
    scheduleDeadline(callback, HANDOFF_TIMEOUT_MS),
): Promise<() => Promise<void>> {
  const clients = new Set<Socket>();
  const tasks = new Set<Promise<void>>();
  const server = createServer({ allowHalfOpen: true }, (socket) => {
    if (
      clients.size >= HANDOFF_MAX_CLIENTS ||
      tasks.size >= HANDOFF_MAX_CLIENTS
    ) {
      socket.destroy();
      return;
    }
    clients.add(socket);
    socket.setTimeout(HANDOFF_TIMEOUT_MS, () => socket.destroy());
    const cancelDeadline = scheduleHandoffDeadline(() => socket.destroy());
    socket.on('error', () => {});
    socket.on('close', () => {
      cancelDeadline();
      clients.delete(socket);
    });
    const chunks: Buffer[] = [];
    let size = 0;
    socket.on('data', (chunk: Buffer) => {
      size += chunk.length;
      if (size > PROMOTION_SERVICE_MAX_BODY_BYTES) {
        socket.destroy();
        return;
      }
      chunks.push(chunk);
    });
    socket.on('end', () => {
      cancelDeadline();
      // Authenticate before entering the serialized queue. Rejection here must
      // never consume queue position, branch reads or GitHub capacity.
      let envelope: PromotionReportEnvelope;
      let queueRef: string | undefined;
      try {
        const parsed: unknown = JSON.parse(
          new TextDecoder('utf-8', { fatal: true }).decode(
            Buffer.concat(chunks, size),
          ),
        );
        const wrapped = isPlainObject(parsed) && 'envelope' in parsed;
        envelope = (
          wrapped ? parsed.envelope : parsed
        ) as PromotionReportEnvelope;
        if (wrapped && parsed.queueRef !== undefined) {
          if (typeof parsed.queueRef !== 'string')
            throw new Error('invalid queue ref');
          queueRef = parsed.queueRef;
        }
        runtime.app.verifyIncomingEnvelope(envelope);
      } catch {
        socket.end(JSON.stringify({ status: 'rejected' }));
        return;
      }
      const task = (async () => {
        try {
          const report = await runtime.app.ingestReport(
            envelope,
            queueRef === undefined ? undefined : { queueRef },
          );
          socket.end(
            JSON.stringify({ status: 'ingested', reportId: report.reportId }),
          );
        } catch {
          socket.end(JSON.stringify({ status: 'rejected' }));
        }
      })();
      tasks.add(task);
      void task.finally(() => tasks.delete(task));
    });
  });
  const listening = Promise.withResolvers<void>();
  server.once('error', listening.reject);
  server.listen(path, () => {
    server.removeListener('error', listening.reject);
    listening.resolve();
  });
  await listening.promise;
  try {
    if (groupId !== undefined) chownSync(path, process.getuid!(), groupId);
    chmodSync(path, groupId === undefined ? 0o600 : 0o620);
    checkHandoffSocket(path, groupId);
  } catch (error) {
    const closed = Promise.withResolvers<void>();
    server.close(() => closed.resolve());
    await closed.promise;
    throw error;
  }
  return async () => {
    const closed = Promise.withResolvers<void>();
    server.close((error) => (error ? closed.reject(error) : closed.resolve()));
    for (const socket of clients) socket.destroy();
    await closed.promise;
    await Promise.allSettled(tasks);
    try {
      checkHandoffSocket(path, groupId);
      unlinkSync(path);
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code !== 'ENOENT') throw error;
    }
  };
}

async function startGroupHandoff(
  runtime: PromotionServiceRuntime,
  directory: string,
  groupId: number,
  scheduleHandoffDeadline?: (callback: () => void) => () => void,
): Promise<() => Promise<void>> {
  const parent = protectedDirectory(dirname(directory));
  if (
    !isAbsolute(directory) ||
    resolve(directory) !== directory ||
    parent !== dirname(directory)
  )
    throw new Error('Promotion handoff directory must not contain symlinks');
  try {
    mkdirSync(directory, { mode: 0o700 });
  } catch (error) {
    if ((error as NodeJS.ErrnoException).code !== 'EEXIST') throw error;
    const info = lstatSync(directory);
    if (
      !info.isDirectory() ||
      info.isSymbolicLink() ||
      info.uid !== process.getuid?.() ||
      ((info.mode & 0o777) !== 0o700 && (info.mode & 0o777) !== 0o710)
    )
      throw new Error('Promotion handoff directory is insecure');
    throw new Error(
      `Promotion group handoff directory already exists: ${directory}. Stop and confirm every previous writer and service using it has terminated, then remove only a verified report.sock and the empty directory with rmdir; never delete it recursively. The usage text lists the required owner, mode and type checks.`,
    );
  }
  let stop: (() => Promise<void>) | undefined;
  try {
    chownSync(directory, process.getuid!(), groupId);
    stop = await startHandoff(
      runtime,
      join(directory, 'report.sock'),
      groupId,
      scheduleHandoffDeadline,
    );
    chmodSync(directory, 0o710);
  } catch (error) {
    try {
      await stop?.();
    } finally {
      rmdirSync(directory);
    }
    throw error;
  }
  const stopServer = stop;
  return async () => {
    try {
      await stopServer();
    } finally {
      rmdirSync(directory);
    }
  };
}

function checkSubmitSocket(path: string): void {
  if (!isAbsolute(path) || resolve(path) !== path)
    throw new Error('Promotion submit socket path is insecure');
  const directoryPath = dirname(path);
  if (realpathSync(directoryPath) !== directoryPath)
    throw new Error('Promotion submit socket path is insecure');
  const socket = lstatSync(path);
  const directory = lstatSync(directoryPath);
  if (
    !socket.isSocket() ||
    socket.isSymbolicLink() ||
    !directory.isDirectory() ||
    directory.isSymbolicLink() ||
    socket.uid !== directory.uid ||
    socket.gid !== directory.gid ||
    (socket.mode & 0o777) !== 0o620 ||
    (directory.mode & 0o777) !== 0o710
  )
    throw new Error('Promotion submit socket permissions are insecure');
  let current = dirname(directoryPath);
  for (;;) {
    const info = lstatSync(current);
    const stickyRoot = info.uid === 0 && (info.mode & 0o1000) !== 0;
    if (
      !info.isDirectory() ||
      (info.uid !== 0 && info.uid !== directory.uid) ||
      ((info.mode & 0o022) !== 0 && !stickyRoot)
    )
      throw new Error('Promotion submit socket ancestor is insecure');
    const parent = dirname(current);
    if (parent === current) break;
    current = parent;
  }
}

async function sendSocket(path: string, bytes: Uint8Array): Promise<string> {
  const result = Promise.withResolvers<string>();
  const socket = createConnection(path);
  const chunks: Buffer[] = [];
  let size = 0;
  socket.setTimeout(HANDOFF_TIMEOUT_MS, () =>
    socket.destroy(new Error('Promotion handoff timed out')),
  );
  socket.on('error', result.reject);
  socket.on('connect', () => socket.end(bytes));
  socket.on('data', (chunk: Buffer) => {
    size += chunk.length;
    if (size > 4096)
      socket.destroy(new Error('Promotion handoff response too large'));
    else chunks.push(chunk);
  });
  socket.on('end', () => {
    try {
      const response: unknown = JSON.parse(
        new TextDecoder('utf-8', { fatal: true }).decode(
          Buffer.concat(chunks, size),
        ),
      );
      if (
        !isPlainObject(response) ||
        response.status !== 'ingested' ||
        typeof response.reportId !== 'string'
      )
        throw new Error('Promotion handoff rejected');
      result.resolve(response.reportId);
    } catch (error) {
      result.reject(error);
    }
  });
  socket.on('close', () =>
    result.reject(new Error('Promotion handoff closed')),
  );
  return result.promise;
}

async function runServe(
  runtime: PromotionServiceRuntime,
  dependencies: PromotionServiceCliDependencies,
  stdout: (message: string) => void,
): Promise<number> {
  const serve = dependencies.serve ?? bunServerFactory;
  const requests = new Set<Promise<Response>>();
  let server: PromotionServerHandle;
  try {
    server = serve({
      port: runtime.config.port,
      fetch: (request) => {
        const task = runtime.service.fetch(request);
        requests.add(task);
        void task.then(
          () => requests.delete(task),
          () => requests.delete(task),
        );
        return task;
      },
    });
  } catch (error) {
    runtime.close();
    throw error;
  }
  const stopHandoffs: Array<() => Promise<void>> = [];
  try {
    if (runtime.config.sqlitePath !== ':memory:')
      stopHandoffs.push(
        await startHandoff(
          runtime,
          undefined,
          undefined,
          dependencies.scheduleHandoffDeadline,
        ),
      );
    if (
      runtime.config.handoffDirectory !== undefined &&
      runtime.config.handoffGroupId !== undefined
    )
      stopHandoffs.push(
        await startGroupHandoff(
          runtime,
          runtime.config.handoffDirectory,
          runtime.config.handoffGroupId,
          dependencies.scheduleHandoffDeadline,
        ),
      );
  } catch (error) {
    try {
      await Promise.allSettled(stopHandoffs.map((stop) => stop()));
      await server.stop();
    } finally {
      runtime.close();
    }
    throw error;
  }
  stdout(
    JSON.stringify({
      status: 'listening',
      port: server.port,
      repository: runtime.config.repository,
    }),
  );

  const stderr =
    dependencies.stderr ?? ((message: string) => console.error(message));
  let recovery: Promise<void> | null = null;
  let recoveryFailed = false;
  const revalidate = (): void => {
    if (recovery) return;
    recovery = runtime.app
      .revalidate()
      .then(
        (result) => {
          recoveryFailed = !result.ok;
          if (!result.ok)
            stderr(
              `promotion revalidation failed: ${result.reason ?? 'unknown'}`,
            );
        },
        () => {
          recoveryFailed = true;
          stderr('promotion revalidation failed unexpectedly');
        },
      )
      .finally(() => {
        recovery = null;
      });
  };
  revalidate();
  const cancelRecovery = dependencies.scheduleRecovery
    ? dependencies.scheduleRecovery(revalidate)
    : (() => {
        const timer = setInterval(revalidate, 60_000);
        return () => clearInterval(timer);
      })();

  let stopping = false;
  const shutdown = async (): Promise<void> => {
    if (stopping) return;
    stopping = true;
    cancelRecovery();
    try {
      try {
        try {
          const results = await Promise.allSettled(
            stopHandoffs.map((stop) => stop()),
          );
          const failed = results.find((result) => result.status === 'rejected');
          if (failed?.status === 'rejected') throw failed.reason;
        } finally {
          await server.stop();
        }
      } finally {
        await Promise.allSettled(requests);
        if (recovery) await recovery;
        await runtime.service.drain();
      }
    } finally {
      runtime.close();
    }
  };

  if (dependencies.waitForShutdown) {
    try {
      await dependencies.waitForShutdown();
    } finally {
      await shutdown();
    }
    return recoveryFailed ? 1 : 0;
  }

  const { promise: signal, resolve: onSignal } = Promise.withResolvers<void>();
  const stopOnSignal = (): void => {
    process.removeListener('SIGINT', stopOnSignal);
    process.removeListener('SIGTERM', stopOnSignal);
    onSignal();
  };
  process.once('SIGINT', stopOnSignal);
  process.once('SIGTERM', stopOnSignal);
  try {
    await signal;
  } finally {
    await shutdown();
  }
  return recoveryFailed ? 1 : 0;
}

/**
 * Execute one CLI invocation and return the process exit code.
 *
 * 0 = success (or a successful revalidation), 1 = gate failed closed during
 * `revalidate`, 2 = usage, configuration, startup or runtime error.
 */
export async function runPromotionServiceCli(
  argv: readonly string[],
  dependencies: PromotionServiceCliDependencies = {},
): Promise<number> {
  const stdout = dependencies.stdout ?? ((message) => console.log(message));
  const stderr = dependencies.stderr ?? ((message) => console.error(message));
  if (
    argv.length === 1 &&
    (argv[0] === '--help' || argv[0] === '-h' || argv[0] === 'help')
  ) {
    stdout(PROMOTION_SERVICE_USAGE);
    return 0;
  }
  const parsed = parseArguments(argv);
  if (!parsed) {
    stderr(PROMOTION_SERVICE_USAGE);
    return 2;
  }

  const loadConfig = dependencies.loadConfig ?? loadPromotionServiceConfig;
  const createRuntime = dependencies.createRuntime ?? createPromotionRuntime;
  if (parsed.command === 'submit') {
    try {
      const bytes = readProtectedArtifact(
        parsed.reportPath!,
        PROMOTION_SERVICE_MAX_BODY_BYTES,
        true,
      );
      checkSubmitSocket(parsed.socketPath!);
      const reportId = await sendSocket(
        parsed.socketPath!,
        handoffPayload(bytes, parsed.queueRef),
      );
      stdout(JSON.stringify({ status: 'ingested', reportId }));
      return 0;
    } catch {
      stderr('promotion report submission failed');
      return 2;
    }
  }
  if (parsed.command === 'ingest') {
    try {
      const config = loadConfig(parsed.configPath!);
      const bytes = readProtectedArtifact(
        parsed.reportPath!,
        PROMOTION_SERVICE_MAX_BODY_BYTES,
        true,
      );
      let running = config.sqlitePath !== ':memory:';
      if (running) {
        try {
          handoffPath(config.sqlitePath);
        } catch (error) {
          if ((error as NodeJS.ErrnoException).code !== 'ENOENT') throw error;
          running = false;
        }
      }
      let reportId: string;
      if (running) {
        const path = handoffPath(config.sqlitePath);
        checkHandoffSocket(path);
        reportId = await sendSocket(
          path,
          handoffPayload(bytes, parsed.queueRef),
        );
      } else {
        // Lock acquisition in createRuntime closes the race with service startup.
        const runtime = createRuntime(config);
        try {
          const envelope = JSON.parse(
            new TextDecoder('utf-8', { fatal: true }).decode(bytes),
          ) as PromotionReportEnvelope;
          reportId = (
            await runtime.app.ingestReport(
              envelope,
              parsed.queueRef === null
                ? undefined
                : { queueRef: parsed.queueRef },
            )
          ).reportId;
        } finally {
          runtime.close();
        }
      }
      stdout(JSON.stringify({ status: 'ingested', reportId }));
      return 0;
    } catch {
      stderr('promotion report ingestion failed');
      return 2;
    }
  }

  let runtime: PromotionServiceRuntime;
  try {
    const config = loadConfig(parsed.configPath!);
    runtime = createRuntime(config);
  } catch (error) {
    stderr(
      `promotion service startup failed: ${
        error instanceof Error ? error.message : 'unknown error'
      }`,
    );
    return 2;
  }

  try {
    if (parsed.command === 'serve') {
      return await runServe(runtime, dependencies, stdout);
    }
    const result = await runtime.app.revalidate();
    stdout(
      JSON.stringify({
        status: result.gateStatus,
        ok: result.ok,
        reason: result.reason,
      }),
    );
    return result.ok ? 0 : 1;
  } catch (error) {
    stderr(
      `promotion service failed: ${
        error instanceof Error ? error.message : 'unknown error'
      }`,
    );
    return 2;
  } finally {
    runtime.close();
  }
}

if (import.meta.main) {
  const exitCode = await runPromotionServiceCli(process.argv.slice(2));
  process.exitCode = exitCode;
}
