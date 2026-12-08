// Trusted promotion report producer command (plans 07, 08 and 17).
//
// This is the production composition root for one reviewed candidate. It
// derives every report-bound input from pinned Git revisions and independently
// attested build packages, runs the review engine through an explicitly
// selected provider, and writes one signed envelope for the private promotion
// service. It never writes GitHub state, approves a report, merges, releases or
// deploys.
//
// The command fails closed:
//   * `real-approval` requires candidate and base build packages signed by the
//     enrolled builder key, a production OMP provider, finite limits, a
//     dispatch log and a non-empty target set;
//   * `controlled-test` permits a fake provider but still validates every
//     deterministic input and writes a non-approvable envelope;
//   * a missing, moved, unenrolled or malformed input produces no output file.

import {
  closeSync,
  constants,
  fstatSync,
  lstatSync,
  openSync,
  readSync,
  writeFileSync,
} from 'node:fs';
import { dirname, isAbsolute, join, resolve } from 'node:path';
import { canonicalJson } from '../../tools/insights-review/src/publisher';
import { createPromotionReviewEngineAdapter } from '../../tools/insights-review/src/promotion-producer';
import type {
  PromotionProducerResolver,
  PromotionProducerSigner,
} from '../../tools/insights-review/src/promotion-producer';
import { producePromotionReportEnvelope } from '../../tools/insights-review/src/promotion-producer';
import { createPromotionReviewDispatchLog } from './promotion-inputs';
import {
  changedCoverageTargets,
  createGitPromotionProducerResolver,
  createPromotionValidatorAdapter,
  derivePromotionCandidateInputs,
} from './promotion-inputs';
import type { PromotionInputDerivationOptions } from './promotion-inputs';
import type { PromotionBuildArtifactInput } from '../../tools/insights-review/src/promotion-build';
import { verifyPromotionBuildArtifacts } from '../../tools/insights-review/src/promotion-build';
import { loadPromotionBuildPackage } from './promotion-service';
import { loadConfig } from '../../tools/insights-review/src/config';
import { createFakeProvider } from '../../tools/insights-review/src/provider/fake';
import type {
  ReviewConfig,
  ReviewProvider,
  ProviderLimits,
} from '../../tools/insights-review/src/types';
import type { PromotionTarget } from '../../tools/insights-review/src/promotion-report';
import type {
  PromotionIntendedUse,
  PromotionReportEnvelope,
} from '../../tools/insights-review/src/promotion-report';

const MAX_CONFIG_BYTES = 1024 * 1024;
const MAX_KEY_BYTES = 64 * 1024;
const MAX_ENROLLMENT_BYTES = 64 * 1024;
const FULL_COMMIT = /^[0-9a-f]{40}$/;
const SHA256 = /^[0-9a-f]{64}$/;
const PROVIDER_KINDS = new Set(['fake', 'attended-broker']);
const USES = new Set(['real-approval', 'controlled-test']);

export interface PromotionReportProducerBuildConfig {
  /** Absolute directory containing <revision>/{statement.json,...}. */
  readonly packageDirectory: string;
  /** Owner-only {publicKeyPem}; the builder enrollment trusted by the service. */
  readonly enrollmentFile: string;
}

export interface PromotionReportProducerReviewConfig {
  /** Absolute path to the review engine config (provider, roles, limits). */
  readonly configPath: string;
  /** fake or attended-broker. A real approval further requires an OMP config. */
  readonly provider: 'fake' | 'attended-broker';
  /** Producer-adapter identity pinned by the implementation. */
  readonly adapterVersion: string;
  readonly adapterDigest: string;
  readonly limits: ProviderLimits;
  /** Protected Linux handoff config for attended-broker. */
  readonly linuxHandoffConfigPath?: string;
  /** Operator OMP agent directory containing auth storage and models.db. */
  readonly agentDir?: string;
}

export interface PromotionReportProducerConfig {
  readonly repositoryRoot: string;
  readonly target: PromotionTarget;
  readonly expectedCandidateRevision: string;
  readonly expectedBaseRevision: string;
  readonly derivation: Omit<
    PromotionInputDerivationOptions,
    | 'repositoryRoot'
    | 'target'
    | 'buildArtifacts'
    | 'controlledTestOnlyGitBuild'
    | 'expectedCandidateRevision'
    | 'expectedBaseRevision'
  >;
  readonly build?: PromotionReportProducerBuildConfig;
  readonly signer: {
    readonly signerId: string;
    readonly privateKeyFile: string;
  };
  readonly review: PromotionReportProducerReviewConfig;
  /** Trusted local validator implementation files, never candidate content. */
  readonly validatorSourcePaths: readonly string[];
  readonly expectedValidatorVersion?: string;
  readonly expectedValidatorDigest?: string;
  readonly dispatchLogFile: string;
  readonly outputFile: string;
  readonly createdAtIso: string;
  readonly expiresAtIso: string;
  readonly intendedUse: PromotionIntendedUse;
}

export interface PromotionReportProducerDependencies {
  readonly loadReviewConfig?: (path: string) => ReviewConfig;
  readonly createProvider?: (
    config: ReviewConfig,
    review: PromotionReportProducerReviewConfig,
  ) => Promise<ReviewProvider>;
  readonly produce?: typeof producePromotionReportEnvelope;
  readonly readProtected?: (path: string, maximum: number) => Uint8Array;
}

function fail(message: string): never {
  throw new Error(message);
}

function stringValue(value: unknown, label: string): string {
  if (typeof value !== 'string' || value.length === 0 || !value.isWellFormed())
    fail(`${label} must be a non-empty string`);
  return value;
}

function integer(value: unknown, label: string, minimum: number): number {
  if (!Number.isInteger(value) || (value as number) < minimum)
    fail(`${label} must be an integer >= ${minimum}`);
  return value as number;
}

function record(value: unknown, label: string): Record<string, unknown> {
  if (value === null || typeof value !== 'object' || Array.isArray(value))
    fail(`${label} must be an object`);
  return value as Record<string, unknown>;
}

function array(value: unknown, label: string): readonly unknown[] {
  if (!Array.isArray(value)) fail(`${label} must be an array`);
  return value;
}

function stringList(value: unknown, label: string): readonly string[] {
  const entries = array(value, label);
  if (entries.length === 0) fail(`${label} must be non-empty`);
  return entries.map((entry, index) =>
    stringValue(entry, `${label}[${index}]`),
  );
}

function absolute(value: unknown, label: string): string {
  const path = stringValue(value, label);
  if (!isAbsolute(path) || resolve(path) !== path)
    fail(`${label} must be a canonical absolute path`);
  return path;
}

function targetValue(value: unknown): PromotionTarget {
  const entry = record(value, 'target');
  const result = {
    repository: stringValue(entry.repository, 'target.repository'),
    candidateBranch: stringValue(
      entry.candidateBranch,
      'target.candidateBranch',
    ),
    baseBranch: stringValue(entry.baseBranch, 'target.baseBranch'),
    channel: stringValue(entry.channel, 'target.channel'),
  };
  if (result.candidateBranch === result.baseBranch)
    fail('target candidate and base branches must differ');
  return result;
}

function limitsValue(value: unknown): ProviderLimits {
  const entry = record(value, 'review.limits');
  return {
    maxRequests: integer(entry.maxRequests, 'review.limits.maxRequests', 1),
    maxToolCalls: integer(entry.maxToolCalls, 'review.limits.maxToolCalls', 0),
    maxOutputTokens: integer(
      entry.maxOutputTokens,
      'review.limits.maxOutputTokens',
      1,
    ),
    wallTimeMs: integer(entry.wallTimeMs, 'review.limits.wallTimeMs', 1),
  };
}

/**
 * Read one owner-only regular file through a no-follow descriptor. Parent
 * directories are not required to be protected here because the operator may
 * use a sticky temporary directory; file ownership and mode are still enforced.
 */
export function readPromotionReportInput(
  path: string,
  maximum: number,
): Uint8Array {
  if (!isAbsolute(path) || resolve(path) !== path)
    fail('protected input path must be canonical and absolute');
  const before = lstatSync(path);
  if (
    before.isSymbolicLink() ||
    !before.isFile() ||
    before.nlink !== 1 ||
    (before.mode & 0o077) !== 0 ||
    before.uid !== process.getuid?.()
  )
    fail('protected input must be an owner-only single-link regular file');
  if (before.size < 1 || before.size > maximum)
    fail('protected input size is outside the permitted range');
  const fd = openSync(
    path,
    constants.O_RDONLY |
      (constants.O_NOFOLLOW ?? 0) |
      (constants.O_NONBLOCK ?? 0),
  );
  try {
    const opened = fstatSync(fd);
    if (
      !opened.isFile() ||
      opened.nlink !== 1 ||
      (opened.mode & 0o077) !== 0 ||
      opened.uid !== process.getuid?.() ||
      opened.size !== before.size ||
      opened.ino !== before.ino ||
      opened.dev !== before.dev
    )
      fail('protected input changed or is not owner-only');
    const bytes = Buffer.alloc(opened.size + 1);
    let offset = 0;
    while (offset < bytes.length) {
      const count = readSync(fd, bytes, offset, bytes.length - offset, null);
      if (count === 0) break;
      offset += count;
    }
    if (offset !== opened.size) fail('protected input changed while reading');
    return bytes.subarray(0, offset);
  } finally {
    closeSync(fd);
  }
}

function parseConfig(raw: unknown): PromotionReportProducerConfig {
  const entry = record(raw, 'config');
  const derivation = record(entry.derivation, 'derivation');
  const source = record(derivation.source, 'derivation.source');
  const review = record(entry.review, 'review');
  const signer = record(entry.signer, 'signer');
  const build =
    entry.build === undefined || entry.build === null
      ? undefined
      : record(entry.build, 'build');
  const intendedUse = stringValue(entry.intendedUse, 'intendedUse');
  if (!USES.has(intendedUse))
    fail('intendedUse must be real-approval or controlled-test');
  const provider = stringValue(review.provider, 'review.provider');
  if (!PROVIDER_KINDS.has(provider))
    fail('review.provider must be fake or attended-broker');
  const adapterDigest = stringValue(
    review.adapterDigest,
    'review.adapterDigest',
  );
  if (!SHA256.test(adapterDigest)) fail('review.adapterDigest must be SHA-256');
  const config: PromotionReportProducerConfig = {
    repositoryRoot: absolute(entry.repositoryRoot, 'repositoryRoot'),
    target: targetValue(entry.target),
    expectedCandidateRevision: stringValue(
      entry.expectedCandidateRevision,
      'expectedCandidateRevision',
    ),
    expectedBaseRevision: stringValue(
      entry.expectedBaseRevision,
      'expectedBaseRevision',
    ),
    derivation: {
      metadataPath: stringValue(
        derivation.metadataPath,
        'derivation.metadataPath',
      ),
      bundlePath: stringValue(derivation.bundlePath, 'derivation.bundlePath'),
      targetBindingPath: stringValue(
        derivation.targetBindingPath,
        'derivation.targetBindingPath',
      ),
      bundleVersion: stringValue(
        derivation.bundleVersion,
        'derivation.bundleVersion',
      ),
      promptPath: stringValue(derivation.promptPath, 'derivation.promptPath'),
      schemaPath: stringValue(derivation.schemaPath, 'derivation.schemaPath'),
      modelConfigPath: stringValue(
        derivation.modelConfigPath,
        'derivation.modelConfigPath',
      ),
      policyPath: stringValue(derivation.policyPath, 'derivation.policyPath'),
      source: {
        requiredPaths: stringList(
          source.requiredPaths,
          'derivation.source.requiredPaths',
        ),
        sharedDirectories: stringList(
          source.sharedDirectories,
          'derivation.source.sharedDirectories',
        ),
      },
      ...(derivation.datasetPath === undefined
        ? {}
        : {
            datasetPath: stringValue(
              derivation.datasetPath,
              'derivation.datasetPath',
            ),
          }),
      ...(derivation.registryPaths === undefined
        ? {}
        : {
            registryPaths: stringList(
              derivation.registryPaths,
              'derivation.registryPaths',
            ),
          }),
      ...(derivation.reviewEvidencePaths === undefined
        ? {}
        : {
            reviewEvidencePaths: stringList(
              derivation.reviewEvidencePaths,
              'derivation.reviewEvidencePaths',
            ),
          }),
    },
    ...(build === undefined
      ? {}
      : {
          build: {
            packageDirectory: absolute(
              build.packageDirectory,
              'build.packageDirectory',
            ),
            enrollmentFile: absolute(
              build.enrollmentFile,
              'build.enrollmentFile',
            ),
          },
        }),
    signer: {
      signerId: stringValue(signer.signerId, 'signer.signerId'),
      privateKeyFile: absolute(signer.privateKeyFile, 'signer.privateKeyFile'),
    },
    validatorSourcePaths: stringList(
      entry.validatorSourcePaths,
      'validatorSourcePaths',
    ),
    ...(entry.expectedValidatorVersion === undefined
      ? {}
      : {
          expectedValidatorVersion: stringValue(
            entry.expectedValidatorVersion,
            'expectedValidatorVersion',
          ),
        }),
    ...(entry.expectedValidatorDigest === undefined
      ? {}
      : {
          expectedValidatorDigest: stringValue(
            entry.expectedValidatorDigest,
            'expectedValidatorDigest',
          ),
        }),
    review: {
      configPath: absolute(review.configPath, 'review.configPath'),
      provider: provider as 'fake' | 'attended-broker',
      adapterVersion: stringValue(
        review.adapterVersion,
        'review.adapterVersion',
      ),
      adapterDigest,
      limits: limitsValue(review.limits),
      ...(review.linuxHandoffConfigPath === undefined
        ? {}
        : {
            linuxHandoffConfigPath: absolute(
              review.linuxHandoffConfigPath,
              'review.linuxHandoffConfigPath',
            ),
          }),
      ...(review.agentDir === undefined
        ? {}
        : { agentDir: absolute(review.agentDir, 'review.agentDir') }),
    },
    dispatchLogFile: absolute(entry.dispatchLogFile, 'dispatchLogFile'),
    outputFile: absolute(entry.outputFile, 'outputFile'),
    createdAtIso: stringValue(entry.createdAtIso, 'createdAtIso'),
    expiresAtIso: stringValue(entry.expiresAtIso, 'expiresAtIso'),
    intendedUse: intendedUse as PromotionIntendedUse,
  };
  for (const revision of [
    config.expectedCandidateRevision,
    config.expectedBaseRevision,
  ])
    if (!FULL_COMMIT.test(revision))
      fail('expected revisions must be full 40-hex commits');
  if (config.expectedCandidateRevision === config.expectedBaseRevision)
    fail('candidate and base revisions must differ');
  if (config.intendedUse === 'real-approval') {
    if (config.build === undefined)
      fail('real-approval requires build packages');
    if (config.review.provider !== 'attended-broker')
      fail('real-approval requires the attended production provider');
  }
  return config;
}

async function defaultProvider(
  config: ReviewConfig,
  review: PromotionReportProducerReviewConfig,
): Promise<ReviewProvider> {
  if (review.provider === 'fake') return createFakeProvider();
  // Load the OMP provider only for an actual attended run: it imports the
  // coding-agent SDK, which ordinary root script tests must not require.
  const { createAttendedBrokerProvider } =
    await import('../../tools/insights-review/src/provider/attended-broker-provider');
  const handoff =
    review.linuxHandoffConfigPath === undefined
      ? undefined
      : (
          await import('../../tools/insights-review/src/provider/linux-handoff-config')
        ).loadLinuxHandoffOperatorConfig(review.linuxHandoffConfigPath);
  return createAttendedBrokerProvider(
    config,
    {
      kind: 'operator-attended-benchmark',
      authorizedAtIso: new Date().toISOString(),
    },
    {
      ...(review.agentDir === undefined ? {} : { agentDir: review.agentDir }),
      ...(handoff === undefined
        ? {}
        : {
            brokerParentDirectory: handoff.brokerParentDirectory,
            linuxHandoff: handoff.linuxHandoff,
          }),
    },
  );
}

interface BuildPair {
  readonly candidate: PromotionBuildArtifactInput;
  readonly base: PromotionBuildArtifactInput;
}

function loadBuildPair(
  config: PromotionReportProducerConfig,
  target: PromotionTarget,
): BuildPair {
  if (config.build === undefined) fail('build packages are not configured');
  const enrollment = JSON.parse(
    new TextDecoder('utf-8', { fatal: true }).decode(
      readPromotionReportInput(
        config.build.enrollmentFile,
        MAX_ENROLLMENT_BYTES,
      ),
    ),
  ) as { publicKeyPem?: unknown };
  if (
    enrollment === null ||
    typeof enrollment !== 'object' ||
    Array.isArray(enrollment) ||
    Object.keys(enrollment).length !== 1 ||
    typeof enrollment.publicKeyPem !== 'string'
  )
    fail('builder enrollment must contain only publicKeyPem');
  const authority = {
    target,
    publicKeyPem: enrollment.publicKeyPem,
  };
  const read = (revision: string) =>
    loadPromotionBuildPackage(join(config.build!.packageDirectory, revision), {
      enrollment: authority,
      revision,
      repositoryRoot: config.repositoryRoot,
    });
  const candidate = read(config.expectedCandidateRevision);
  const base = read(config.expectedBaseRevision);
  verifyPromotionBuildArtifacts({
    ...base,
    expectedTarget: target,
    expectedCandidateRevision: config.expectedBaseRevision,
  });
  verifyPromotionBuildArtifacts({
    ...candidate,
    expectedTarget: target,
    expectedCandidateRevision: config.expectedCandidateRevision,
  });
  return { candidate, base };
}

/**
 * Compose and produce one signed promotion envelope. Separated from the CLI
 * entrypoint so tests can inject the review config, provider and producer seams.
 */
export async function producePromotionReport(
  rawConfig: unknown,
  dependencies: PromotionReportProducerDependencies = {},
): Promise<{
  readonly envelope: PromotionReportEnvelope;
  readonly outputFile: string;
}> {
  const config = parseConfig(rawConfig);
  // Refuse before a real provider call if the result could not be written or
  // would overwrite an existing envelope.
  try {
    if (!lstatSync(dirname(config.outputFile)).isDirectory())
      fail('output directory is not a directory');
  } catch (error) {
    if (
      error instanceof Error &&
      error.message === 'output directory is not a directory'
    )
      throw error;
    fail('output directory is unavailable');
  }
  try {
    lstatSync(config.outputFile);
    fail('output file already exists');
  } catch (error) {
    if (
      error instanceof Error &&
      error.message === 'output file already exists'
    )
      throw error;
    if ((error as NodeJS.ErrnoException).code !== 'ENOENT')
      fail('output file is unavailable');
  }
  const readProtected = dependencies.readProtected ?? readPromotionReportInput;
  const reviewConfig = (dependencies.loadReviewConfig ?? loadConfig)(
    config.review.configPath,
  );
  if (
    config.intendedUse === 'real-approval' &&
    reviewConfig.provider.kind !== 'omp'
  )
    fail('real-approval requires an OMP review provider configuration');
  const build =
    config.build === undefined
      ? undefined
      : loadBuildPair(config, config.target);
  const derivation = derivePromotionCandidateInputs({
    ...config.derivation,
    repositoryRoot: config.repositoryRoot,
    target: config.target,
    expectedCandidateRevision: config.expectedCandidateRevision,
    expectedBaseRevision: config.expectedBaseRevision,
    ...(build === undefined
      ? { controlledTestOnlyGitBuild: config.intendedUse === 'controlled-test' }
      : { buildArtifacts: build.candidate }),
  });
  if (config.intendedUse === 'real-approval' && build === undefined)
    fail('real-approval has no independently attested build inputs');
  const resolver: PromotionProducerResolver =
    createGitPromotionProducerResolver(
      config.repositoryRoot,
      config.target.repository,
      build?.candidate,
      build === undefined
        ? undefined
        : {
            artifacts: build.base,
            expectedTarget: config.target,
            expectedBaseRevision: config.expectedBaseRevision,
          },
    );
  const validator = createPromotionValidatorAdapter({
    repositoryRoot: config.repositoryRoot,
    validatorSourcePaths: config.validatorSourcePaths,
    ...(config.derivation.datasetPath === undefined
      ? {}
      : { datasetPath: config.derivation.datasetPath }),
    ...(config.expectedValidatorVersion === undefined
      ? {}
      : { expectedValidatorVersion: config.expectedValidatorVersion }),
    ...(config.expectedValidatorDigest === undefined
      ? {}
      : { expectedValidatorDigest: config.expectedValidatorDigest }),
    ...(build === undefined
      ? { controlledTestOnlyGitBuild: config.intendedUse === 'controlled-test' }
      : { buildArtifacts: build.candidate }),
  });
  const coverageTargets =
    build === undefined
      ? derivation.coverageTargets
      : changedCoverageTargets(
          build.base.metadataBytes,
          build.candidate.metadataBytes,
        );
  if (config.intendedUse === 'real-approval' && coverageTargets.length === 0)
    fail('real-approval requires at least one changed target to review');
  const provider = await (dependencies.createProvider ?? defaultProvider)(
    reviewConfig,
    config.review,
  );
  try {
    const engine = createPromotionReviewEngineAdapter({
      provider,
      version: config.review.adapterVersion,
      digest: config.review.adapterDigest,
      limits: config.review.limits,
      proposerRole: 'analyst',
    });
    const signer: PromotionProducerSigner = {
      signerId: config.signer.signerId,
      privateKeyPem: new TextDecoder('utf-8', { fatal: true }).decode(
        readProtected(config.signer.privateKeyFile, MAX_KEY_BYTES),
      ),
    };
    const now = Date.now();
    const envelope = await (
      dependencies.produce ?? producePromotionReportEnvelope
    )({
      target: config.target,
      resolver,
      candidateInputs: derivation.inputs,
      removedInputs: derivation.removedInputs,
      ...(config.derivation.datasetPath === undefined
        ? {}
        : { datasetPath: config.derivation.datasetPath }),
      ...(derivation.reviewEvidence.length === 0
        ? {}
        : { reviewEvidence: derivation.reviewEvidence }),
      metadataPath: config.derivation.metadataPath,
      bundle: {
        version: derivation.bundle.version,
        path: derivation.bundle.path,
      },
      targetBinding: derivation.targetBinding,
      sourceClosure: derivation.sourceClosure,
      validator,
      reviewEngine: engine,
      coverage: {
        targets: coverageTargets,
        provenance: 'trusted-compiled-metadata',
      },
      reviewDispatchLog: createPromotionReviewDispatchLog(
        config.dispatchLogFile,
      ),
      signer,
      clock: { nowMs: () => now },
      createdAtIso: config.createdAtIso,
      expiresAtIso: config.expiresAtIso,
      intendedUse: config.intendedUse,
    });
    const output = canonicalJson(envelope);
    writeFileSync(config.outputFile, output, {
      mode: 0o600,
      flag: 'wx',
    });
    return { envelope, outputFile: config.outputFile };
  } finally {
    await provider.dispose?.();
  }
}

const usage = `Usage: bun scripts/insights/promotion-report-producer.ts --config <absolute-path>

The owner-only config names pinned candidate/base revisions, the derivation
inputs, the builder enrollment and build-package directory, the review config,
provider limits, signer key, dispatch log, intended use and output file. It is
read through an owner-only no-follow descriptor.

real-approval requires signed candidate and base build packages, an OMP review
provider, a protected Linux handoff config, finite provider limits and a target
set from trusted compiled metadata. controlled-test permits the fake provider
and Git-only build provenance but produces a non-approvable envelope.

The command prints one JSON object with ok, reportId and outputFile. It never
prints the report body, credentials or provider output.`;

async function main(): Promise<void> {
  if (process.argv.length === 3 && process.argv[2] === '--help') {
    process.stdout.write(`${usage}\n`);
    return;
  }
  if (process.argv.length !== 4 || process.argv[2] !== '--config') {
    process.stderr.write(`${usage}\n`);
    process.exitCode = 2;
    return;
  }
  try {
    const path = absolute(process.argv[3], 'config path');
    const bytes = readPromotionReportInput(path, MAX_CONFIG_BYTES);
    const raw = JSON.parse(
      new TextDecoder('utf-8', { fatal: true }).decode(bytes),
    );
    const { envelope, outputFile } = await producePromotionReport(raw);
    process.stdout.write(
      `${canonicalJson({
        ok: true,
        reportId: envelope.report.reportId,
        outputFile,
      })}`,
    );
  } catch (error) {
    process.stderr.write(
      `Promotion report rejected: ${
        error instanceof Error ? error.message : 'invalid input'
      }\n`,
    );
    process.exitCode = 1;
  }
}

if (import.meta.main) void main();
