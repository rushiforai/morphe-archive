// Authenticated build-output statements. The enrolled key is supplied by
// protected operator configuration, never by the statement itself. A signature
// authenticates the builder's assertion; it does not prove build isolation.
import { createPublicKey, verify } from 'node:crypto';
import { assertFullCommit } from './git';
import { assertDatasetRelativePath, isSha256Hex, sha256Hex } from './paths';
import { canonicalJson } from './publisher';
import type { PromotionTarget } from './promotion-report';

export const PROMOTION_BUILD_ATTESTATION_DOMAIN =
  'aidans-patches/insights-promotion-build/v1\n' as const;

export interface PromotionBuildArtifactStatement {
  readonly schemaVersion: 1;
  readonly target: PromotionTarget;
  readonly candidateRevision: string;
  readonly bundle: {
    readonly path: string;
    readonly version: string;
    readonly sha256: string;
  };
  readonly metadata: { readonly path: string; readonly sha256: string };
  readonly targetBinding: { readonly path: string; readonly sha256: string };
}

export interface PromotionBuildArtifactInput {
  readonly enrollment: {
    readonly target: PromotionTarget;
    readonly publicKeyPem: string;
  };
  readonly statement: PromotionBuildArtifactStatement;
  readonly signatureBase64: string;
  readonly bundleBytes: Uint8Array;
  readonly metadataBytes: Uint8Array;
  readonly targetBindingBytes: Uint8Array;
}

function target(value: PromotionTarget): PromotionTarget {
  if (!value || typeof value !== 'object')
    throw new Error('build target is invalid');
  for (const item of [
    value.repository,
    value.candidateBranch,
    value.baseBranch,
    value.channel,
  ])
    if (typeof item !== 'string' || !item.trim() || !item.isWellFormed())
      throw new Error('build target is invalid');
  if (
    value.candidateBranch === value.baseBranch ||
    (value.channel !== 'stable' && value.channel !== 'dev')
  )
    throw new Error('build target is invalid');
  return {
    repository: value.repository,
    candidateBranch: value.candidateBranch,
    baseBranch: value.baseBranch,
    channel: value.channel,
  };
}

function jsonObject(bytes: Uint8Array, label: string): Record<string, unknown> {
  let value: unknown;
  try {
    value = JSON.parse(new TextDecoder('utf-8', { fatal: true }).decode(bytes));
  } catch {
    throw new Error(`${label} is not valid UTF-8 JSON`);
  }
  if (!value || typeof value !== 'object' || Array.isArray(value))
    throw new Error(`${label} must be a JSON object`);
  return value as Record<string, unknown>;
}

/** Verify the signed statement and exact bytes without executing or opening paths. */
export function verifyPromotionBuildArtifacts(
  input: PromotionBuildArtifactInput & {
    readonly expectedTarget: PromotionTarget;
    readonly expectedCandidateRevision: string;
  },
): PromotionBuildArtifactStatement {
  if (
    !input ||
    typeof input !== 'object' ||
    !input.statement ||
    !input.enrollment
  )
    throw new Error('build attestation is missing');
  const statement = input.statement;
  const actualTarget = target(statement.target);
  const expectedTarget = target(input.expectedTarget);
  if (
    statement.schemaVersion !== 1 ||
    canonicalJson(actualTarget) !== canonicalJson(expectedTarget)
  )
    throw new Error('build attestation target or schema does not match');
  if (
    canonicalJson(target(input.enrollment.target)) !==
    canonicalJson(expectedTarget)
  )
    throw new Error('build authority is not enrolled for this target');
  assertFullCommit(statement.candidateRevision);
  assertFullCommit(input.expectedCandidateRevision);
  if (statement.candidateRevision !== input.expectedCandidateRevision)
    throw new Error('build attestation revision does not match the candidate');
  if (!statement.bundle || !statement.metadata || !statement.targetBinding)
    throw new Error('build attestation outputs are missing');
  const bundlePath = assertDatasetRelativePath(
    statement.bundle.path,
    'build bundle path',
  );
  const metadataPath = assertDatasetRelativePath(
    statement.metadata.path,
    'build metadata path',
  );
  const bindingPath = assertDatasetRelativePath(
    statement.targetBinding.path,
    'build target binding path',
  );
  if (
    new Set([bundlePath, metadataPath, bindingPath]).size !== 3 ||
    !bundlePath.endsWith('.mpp')
  )
    throw new Error('build outputs must have distinct paths and a .mpp bundle');
  const version = statement.bundle.version;
  if (typeof version !== 'string' || !version.trim() || !version.isWellFormed())
    throw new Error('build bundle version is invalid');
  const outputs = [
    [input.bundleBytes, statement.bundle.sha256],
    [input.metadataBytes, statement.metadata.sha256],
    [input.targetBindingBytes, statement.targetBinding.sha256],
  ] as const;
  for (const [bytes, expected] of outputs)
    if (
      !(bytes instanceof Uint8Array) ||
      bytes.length === 0 ||
      !isSha256Hex(expected) ||
      sha256Hex(bytes) !== expected
    )
      throw new Error('build output bytes do not match the attestation');
  // This header is only a sanity check, not proof that the archive is an MPP.
  if (
    input.bundleBytes.length < 4 ||
    input.bundleBytes[0] !== 0x50 ||
    input.bundleBytes[1] !== 0x4b ||
    input.bundleBytes[2] !== 0x03 ||
    input.bundleBytes[3] !== 0x04
  )
    throw new Error('attested bundle lacks a ZIP local-file header');
  const normalized: PromotionBuildArtifactStatement = {
    schemaVersion: 1,
    target: actualTarget,
    candidateRevision: statement.candidateRevision,
    bundle: { path: bundlePath, version, sha256: statement.bundle.sha256 },
    metadata: { path: metadataPath, sha256: statement.metadata.sha256 },
    targetBinding: {
      path: bindingPath,
      sha256: statement.targetBinding.sha256,
    },
  };
  if (canonicalJson(statement) !== canonicalJson(normalized))
    throw new Error('build attestation has unrecognized fields');
  let valid = false;
  try {
    const key = createPublicKey(input.enrollment.publicKeyPem);
    const signature = Buffer.from(input.signatureBase64, 'base64');
    valid =
      key.asymmetricKeyType === 'ed25519' &&
      signature.length === 64 &&
      signature.toString('base64') === input.signatureBase64 &&
      verify(
        null,
        Buffer.from(
          PROMOTION_BUILD_ATTESTATION_DOMAIN + canonicalJson(normalized),
        ),
        key,
        signature,
      );
  } catch {
    // Malformed keys and signatures are untrusted.
  }
  if (!valid) throw new Error('build attestation signature is untrusted');
  const metadata = jsonObject(input.metadataBytes, 'compiled metadata');
  if (metadata.version !== version)
    throw new Error(
      'compiled metadata version does not match the attested bundle version',
    );
  const binding = jsonObject(input.targetBindingBytes, 'target binding');
  const report =
    binding.binding !== null &&
    typeof binding.binding === 'object' &&
    !Array.isArray(binding.binding)
      ? (binding.binding as Record<string, unknown>)
      : binding;
  const hasTargetWrapper = ['repository', 'candidateBranch', 'baseBranch'].some(
    (key) => Object.hasOwn(binding, key),
  );
  if (
    (hasTargetWrapper &&
      (binding.repository !== actualTarget.repository ||
        binding.candidateBranch !== actualTarget.candidateBranch ||
        binding.baseBranch !== actualTarget.baseBranch ||
        binding.channel !== actualTarget.channel)) ||
    report.channel !== actualTarget.channel ||
    report.metadataSha256 !== statement.metadata.sha256 ||
    report.metadataVersion !== version
  )
    throw new Error(
      'attested target binding does not match the target and metadata',
    );
  return normalized;
}
