// Shared path and identifier validation for the review engine CLI.
//
// Two distinct kinds of paths exist here:
//   - Repository/config roots (`datasetPath`, `manifestPath`, `storagePath`,
//     `workDir`): may be absolute, but must be non-empty and must not contain a
//     traversal component (`..`), NUL, or backslash-relative tricks.
//   - Dataset-relative paths (`apply.allowedPaths`, result document paths,
//     evidence paths): must be exact relative POSIX paths with no empty, `.`
//     or `..` component. These are the paths the publisher is allowed to touch.
//
// The Android package-name grammar intentionally matches taskkey.ts; it is the
// only package grammar in this workspace and is never re-derived from a slug.

import { createHash } from 'node:crypto';
import { lstatSync, realpathSync } from 'node:fs';
import { isAbsolute, join, relative, resolve, sep } from 'node:path';

// Same grammar as taskkey.ts (and scripts/insights/ids.ts). Kept as a single
// exported predicate so callers never invent a divergent package grammar.
export const ANDROID_PACKAGE_NAME =
  /^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$/;

/** Canonical JSON-boundary guard: a non-null, non-array object value. */
export function isPlainObject(
  value: unknown,
): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null && !Array.isArray(value);
}
const TARGET_ID = /^bf-[a-z0-9][a-z0-9._~-]*$/;
const SHA256 = /^[0-9a-f]{64}$/;
const TASK_KEY = /^tk-[0-9a-f]{32}$/;

export function isAndroidPackageName(value: unknown): value is string {
  return (
    typeof value === 'string' &&
    value.length > 0 &&
    ANDROID_PACKAGE_NAME.test(value)
  );
}

/** Validate an exact Android package name; never a slug-derived guess. */
export function assertAndroidPackageName(
  value: unknown,
  label = 'package name',
): string {
  if (!isAndroidPackageName(value)) {
    throw new Error(
      `${label} must be an exact Android package name: ${String(value)}`,
    );
  }
  return value;
}

export function isTargetId(value: unknown): value is string {
  return typeof value === 'string' && TARGET_ID.test(value);
}

/** Backfill target IDs are `bf-<pkgSlug>-<versionSlug>` (lowercase, no slashes). */
export function assertTargetId(value: unknown, label = 'target ID'): string {
  if (!isTargetId(value)) {
    throw new Error(`${label} must match bf-*: ${String(value)}`);
  }
  return value;
}

export function isSha256Hex(value: unknown): value is string {
  return typeof value === 'string' && SHA256.test(value);
}

export function assertSha256Hex(value: unknown, label = 'digest'): string {
  if (!isSha256Hex(value)) {
    throw new Error(
      `${label} must be 64 lowercase hex characters: ${String(value)}`,
    );
  }
  return value;
}

export function isTaskKey(value: unknown): value is string {
  return typeof value === 'string' && TASK_KEY.test(value);
}

export function assertTaskKey(value: unknown, label = 'task key'): string {
  if (!isTaskKey(value)) {
    throw new Error(
      `${label} must match tk-<32 lowercase hex>: ${String(value)}`,
    );
  }
  return value;
}

function hasTraversal(path: string): boolean {
  return path.split(/[\\/]/).some((part) => part === '..');
}

/**
 * Validate a path that may be absolute (config roots). Rejects empty strings,
 * NUL bytes, backslashes (POSIX-only workspace), empty segments and `..`.
 */
export function assertSafeRootPath(value: unknown, label: string): string {
  if (
    typeof value !== 'string' ||
    value.length === 0 ||
    !value.isWellFormed()
  ) {
    throw new Error(`${label} must be a non-empty path`);
  }
  if (value.includes('\0') || value.includes('\\')) {
    throw new Error(`${label} must not contain NUL or backslash characters`);
  }
  if (hasTraversal(value))
    throw new Error(`${label} must not contain '..': ${value}`);
  const withoutLeadingSlash = value.startsWith('/') ? value.slice(1) : value;
  if (withoutLeadingSlash.split('/').some((part) => part.length === 0)) {
    throw new Error(`${label} must not contain empty path segments: ${value}`);
  }
  return value;
}

/**
 * Validate an exact dataset-relative file path. Mirrors
 * scripts/insights/dataset.ts safeRelative so the publisher accepts exactly
 * the shapes the canonical dataset loader accepts.
 */
export function assertDatasetRelativePath(
  value: unknown,
  label = 'path',
): string {
  if (typeof value !== 'string' || value.length === 0) {
    throw new Error(`${label} must be a non-empty dataset-relative path`);
  }
  if (isAbsolute(value))
    throw new Error(
      `${label} must be dataset-relative, not absolute: ${value}`,
    );
  if (value.includes('\0') || value.includes('\\')) {
    throw new Error(
      `${label} must not contain NUL or backslash characters: ${value}`,
    );
  }
  const parts = value.split('/');
  if (
    parts.some((part) => part.length === 0 || part === '.' || part === '..')
  ) {
    throw new Error(
      `${label} must not contain empty, '.' or '..' components: ${value}`,
    );
  }
  return value;
}

/** Join a dataset-relative path under its root and prove it cannot escape. */
export function resolveDatasetPath(
  root: string,
  relativePath: string,
  label = 'path',
): string {
  assertDatasetRelativePath(relativePath, label);
  const resolvedRoot = resolve(root);
  const target = resolve(join(resolvedRoot, ...relativePath.split('/')));
  const rel = relative(resolvedRoot, target);
  if (rel === '' || rel.startsWith(`..${sep}`) || isAbsolute(rel)) {
    throw new Error(`${label} escapes the dataset root: ${relativePath}`);
  }
  return target;
}

/**
 * Reject a path whose existing components (including the target when present)
 * are symlinks. Missing trailing components are allowed for new documents.
 */
export function assertNoSymlinkComponents(
  root: string,
  relativePath: string,
): void {
  assertDatasetRelativePath(relativePath);
  let current = resolve(root);
  for (const part of relativePath.split('/')) {
    current = join(current, part);
    let stat;
    try {
      stat = lstatSync(current);
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code === 'ENOENT') return;
      throw error;
    }
    if (stat.isSymbolicLink()) {
      throw new Error(`symlink path rejected: ${relativePath}`);
    }
  }
  const resolvedRoot = realpathSync(resolve(root));
  const resolvedTarget = realpathSync(current);
  if (relative(resolvedRoot, resolvedTarget).startsWith(`..${sep}`)) {
    throw new Error(`path resolves outside the dataset root: ${relativePath}`);
  }
}

export function sha256Hex(input: string | Uint8Array): string {
  return createHash('sha256').update(input).digest('hex');
}
