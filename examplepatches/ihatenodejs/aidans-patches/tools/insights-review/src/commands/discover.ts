// `discover`: deterministic task discovery only. Never constructs a provider,
// never writes canonical data, and reports diagnostics/skips as data.

import { EXIT_OK } from '../types';
import type { DiscoveryRequest } from '../types';
import { asUsage, buildDiscoveryRequest, parseOptions } from './shared';
import type { CommandDeps, CommandOutcome } from './shared';

export async function discoverCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, {
    values: [
      '--dataset',
      '--manifest',
      '--base',
      '--head',
      '--repository-root',
      '--methodology-version',
      '--prompt-policy-digest',
      '--schema-policy-digest',
    ],
    lists: ['--known-accepted'],
  });
  const config = deps.loadConfig(options.values.get('--config'));
  const storage = await deps.createStorage(config.storagePath);
  let acceptedModels: DiscoveryRequest['acceptedModels'] = undefined;
  try {
    storage.migrate();
    acceptedModels = storage.getAcceptedModels();
  } finally {
    storage.close();
  }
  const request = asUsage(() =>
    buildDiscoveryRequest(config, {
      datasetPath: options.values.get('--dataset'),
      manifestPath: options.values.get('--manifest'),
      baseRevision: options.values.get('--base'),
      headRevision: options.values.get('--head'),
      repositoryRoot: options.values.get('--repository-root'),
      methodologyVersion: options.values.get('--methodology-version'),
      promptPolicyDigest: options.values.get('--prompt-policy-digest'),
      schemaPolicyDigest: options.values.get('--schema-policy-digest'),
      knownAcceptedKeys: options.lists.get('--known-accepted'),
      acceptedModels,
      nowMs: deps.nowMs(),
    }),
  );
  const discovered = await deps.discover(request);
  return {
    result: {
      taskCount: discovered.tasks.length,
      tasks: discovered.tasks,
      diagnostics: discovered.diagnostics,
      skipped: discovered.skipped,
      counts: {
        tasks: discovered.tasks.length,
        diagnostics: discovered.diagnostics.length,
        skipped: discovered.skipped.length,
      },
    },
    exitCode: EXIT_OK,
  };
}
