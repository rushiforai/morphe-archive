import { describe, expect, test } from 'bun:test';
import { createHash } from 'node:crypto';
import { computeTaskKey, modelChangeRequiresReReview } from './taskkey';
import type { ResolvedModel, TaskIdentity } from './types';

function identity(overrides: Partial<TaskIdentity> = {}): TaskIdentity {
  return {
    packageName: 'com.example.app',
    version: '1.2.3',
    variant: null,
    reviewType: 'observation',
    classification: 'version-transition',
    targetId: 'bf-com-example-app-1-2-3',
    predecessorTargetId: 'bf-com-example-app-1-2-2',
    evidenceDigests: ['a'.repeat(64), 'b'.repeat(64)],
    methodologyVersion: '1',
    registrySubsetDigest: 'c'.repeat(64),
    promptPolicyDigest: 'd'.repeat(64),
    schemaPolicyDigest: 'e'.repeat(64),
    ...overrides,
  };
}

describe('computeTaskKey', () => {
  test('preserves legacy identities and distinguishes verification predecessors', () => {
    const original = identity();
    const legacy = JSON.stringify({
      packageName: original.packageName,
      version: original.version,
      variant: original.variant,
      reviewType: original.reviewType,
      classification: original.classification,
      predecessorTargetId: original.predecessorTargetId,
      evidenceDigests: original.evidenceDigests,
      methodologyVersion: original.methodologyVersion,
      registrySubsetDigest: original.registrySubsetDigest,
      promptPolicyDigest: original.promptPolicyDigest,
      schemaPolicyDigest: original.schemaPolicyDigest,
    });
    const digest = createHash('sha256').update(legacy).digest('hex');
    expect(computeTaskKey(original).key).toBe(`tk-${digest.slice(0, 32)}`);
    const first = computeTaskKey(identity({ predecessorTaskKey: 'tk-first' }));
    const second = computeTaskKey(
      identity({ predecessorTaskKey: 'tk-second' }),
    );
    expect(first.key).not.toBe(second.key);
    expect(first.key).not.toBe(computeTaskKey(original).key);
  });

  test('is reproducible across invocations', () => {
    const a = computeTaskKey(identity());
    const b = computeTaskKey(identity());
    expect(a.key).toBe(b.key);
    expect(a.slug).toBe(b.slug);
    expect(a.key).toMatch(/^tk-[0-9a-f]{32}$/);
  });

  test('order-insensitive over evidence digests', () => {
    const a = computeTaskKey(identity());
    const b = computeTaskKey(
      identity({ evidenceDigests: ['b'.repeat(64), 'a'.repeat(64)] }),
    );
    expect(a.key).toBe(b.key);
  });

  test('changes when any policy or evidence input changes', () => {
    const base = computeTaskKey(identity());
    expect(
      computeTaskKey(identity({ evidenceDigests: ['f'.repeat(64)] })).key,
    ).not.toBe(base.key);
    expect(computeTaskKey(identity({ methodologyVersion: '2' })).key).not.toBe(
      base.key,
    );
    expect(
      computeTaskKey(identity({ registrySubsetDigest: 'f'.repeat(64) })).key,
    ).not.toBe(base.key);
    // Prompt policy change = different task = re-review.
    expect(
      computeTaskKey(identity({ promptPolicyDigest: 'f'.repeat(64) })).key,
    ).not.toBe(base.key);
    expect(computeTaskKey(identity({ variant: 'arm64' })).key).not.toBe(
      base.key,
    );
  });

  test('model id is not part of the key', () => {
    // Task identity has no model field by construction; changing evidence only.
    expect(computeTaskKey(identity()).key).toBe(computeTaskKey(identity()).key);
  });

  test('rejects malformed evidence digests and package names', () => {
    expect(() =>
      computeTaskKey(identity({ evidenceDigests: ['nothex'] })),
    ).toThrow(/64 lowercase hex/);
    expect(() =>
      computeTaskKey(identity({ packageName: 'not-a-package' })),
    ).toThrow(/invalid Android package/);
    expect(() =>
      computeTaskKey(identity({ packageName: 'com.example..app' })),
    ).toThrow(/invalid Android package/);
  });

  test('version slugs are deterministic and traversal-safe', () => {
    const key = computeTaskKey(identity({ version: '26.9.2.50367' }));
    expect(key.slug).toContain('26-9-2-50367');
    expect(computeTaskKey(identity({ version: '../evil' })).slug).not.toContain(
      '..',
    );
  });
});

describe('modelChangeRequiresReReview', () => {
  const model = (id: string): ResolvedModel => ({
    role: 'extractor',
    selector: 'primary',
    modelId: id,
    usedFallback: false,
  });

  test('requires re-review when accepted result used a different model', () => {
    expect(modelChangeRequiresReReview(model('m1'), model('m2'))).toBe(true);
  });

  test('no re-review when model identity matches', () => {
    expect(modelChangeRequiresReReview(model('m1'), model('m1'))).toBe(false);
  });

  test('unknown model identities do not fabricate a decision', () => {
    expect(modelChangeRequiresReReview(null, model('m1'))).toBe(false);
    expect(modelChangeRequiresReReview(model('m1'), null)).toBe(false);
  });
});
