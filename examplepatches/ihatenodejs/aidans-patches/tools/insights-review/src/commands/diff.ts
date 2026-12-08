// `diff --base <sha> --head <sha>`: bounded read-only Git diff between two
// pinned commits. No config, no provider, no writes.

import { resolve } from 'node:path';
import { assertFullCommit, diffHunkForPath, diffPaths } from '../git';
import { assertDatasetRelativePath } from '../paths';
import { EXIT_OK } from '../types';
import { asUsage, parseOptions, requiredValue, UsageError } from './shared';
import type { CommandDeps, CommandOutcome } from './shared';

const DEFAULT_MAX_BYTES = 64 * 1024;
const MAX_MAX_BYTES = 1024 * 1024;

export async function diffCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, {
    values: ['--base', '--head', '--repository-root', '--path', '--max-bytes'],
  });
  const base = asUsage(() =>
    assertFullCommit(requiredValue(options, '--base')),
  );
  const head = asUsage(() =>
    assertFullCommit(requiredValue(options, '--head')),
  );
  const root = resolve(
    options.values.get('--repository-root') ?? process.cwd(),
  );
  const prefix = options.values.get('--path');
  if (prefix !== undefined)
    asUsage(() => assertDatasetRelativePath(prefix, '--path'));
  const rawMax = options.values.get('--max-bytes');
  const maxBytes = rawMax === undefined ? DEFAULT_MAX_BYTES : Number(rawMax);
  if (
    !Number.isSafeInteger(maxBytes) ||
    maxBytes <= 0 ||
    maxBytes > MAX_MAX_BYTES
  ) {
    throw new UsageError(
      `--max-bytes must be an integer between 1 and ${MAX_MAX_BYTES}`,
    );
  }
  const changes = diffPaths(root, base, head, prefix).map((change) => {
    const { hunk, truncated } = diffHunkForPath(
      root,
      base,
      head,
      change.path,
      maxBytes,
    );
    return { path: change.path, change: change.change, hunk, truncated };
  });
  return {
    result: {
      base,
      head,
      repositoryRoot: root,
      pathPrefix: prefix ?? null,
      maxBytes,
      count: changes.length,
      changes,
      nowMs: deps.nowMs(),
    },
    exitCode: EXIT_OK,
  };
}
