// Deterministic task-key computation (plan 06). A task key is the identity of
// the work: canonical package/version/variant, review type, classification,
// evidence digests, predecessor identity, methodology, registry and prompt/schema
// policy digests. The model ID is never part of the key — it is tracked for
// audit on attempts/results — but a resolved-model change on an accepted
// result requires an independent-verification task (see modelChangeRequiresReReview).

import { createHash } from 'node:crypto';
import type { ResolvedModel, TaskIdentity, TaskKey } from './types';

function packageSlug(packageName: string): string {
  if (!/^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$/.test(packageName)) {
    throw new Error(`invalid Android package name: ${packageName}`);
  }
  const slug = packageName
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '');
  if (slug.length === 0)
    throw new Error(`package name produces empty slug: ${packageName}`);
  return slug;
}

export function versionSlug(version: string): string {
  const slug = version
    .toLowerCase()
    .replace(/[^a-z0-9.]+/g, '~')
    .replace(/\./g, '-')
    .replace(/^-+|-+$/g, '');
  if (slug.length === 0)
    throw new Error(`version produces empty slug: ${version}`);
  return slug;
}

function sha256Hex(input: string): string {
  return createHash('sha256').update(input, 'utf8').digest('hex');
}

/**
 * Computes the reproducible task key. Sorted evidence digests make key
 * computation order-insensitive; any change to an input digest, methodology,
 * registry subset, or prompt/schema policy yields a different key, which is
 * the re-review mechanism for prompt changes. Never hashes repository HEAD.
 */
export function computeTaskKey(identity: TaskIdentity): TaskKey {
  for (const digest of identity.evidenceDigests) {
    if (!/^[0-9a-f]{64}$/.test(digest)) {
      throw new Error(`evidence digest must be 64 lowercase hex: ${digest}`);
    }
  }
  const digests = [...new Set(identity.evidenceDigests)].sort();
  const canonical = JSON.stringify({
    packageName: identity.packageName,
    version: identity.version,
    variant: identity.variant,
    reviewType: identity.reviewType,
    classification: identity.classification,
    predecessorTargetId: identity.predecessorTargetId,
    ...(identity.predecessorTaskKey !== undefined
      ? { predecessorTaskKey: identity.predecessorTaskKey }
      : {}),
    evidenceDigests: digests,
    methodologyVersion: identity.methodologyVersion,
    registrySubsetDigest: identity.registrySubsetDigest,
    promptPolicyDigest: identity.promptPolicyDigest,
    schemaPolicyDigest: identity.schemaPolicyDigest,
  });
  const digest = sha256Hex(canonical);
  const key = `tk-${digest.slice(0, 32)}`;
  const slug = `${identity.reviewType}-${packageSlug(identity.packageName)}-${versionSlug(identity.version)}-${digest.slice(0, 8)}`;
  return { key, slug };
}

/**
 * Re-review decision for prompt/model changes. Prompt or schema policy changes
 * already change the task key. A model change alone does not change the key,
 * so an accepted result produced by a different resolved model identity than
 * the current selection requires an independent-verification task instead of
 * silent acceptance.
 */
export function modelChangeRequiresReReview(
  acceptedModel: ResolvedModel | null,
  currentModel: ResolvedModel | null,
): boolean {
  if (!acceptedModel || !currentModel) return false;
  return acceptedModel.modelId !== currentModel.modelId;
}
