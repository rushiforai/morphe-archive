// `plan --dry-run`: discovery -> scheduler/controller dry run -> report.
// This path is guaranteed model-free: it passes an inert provider and never
// calls any provider factory.

import { EXIT_OK } from '../types';
import {
  acceptedTaskKeys,
  buildDiscoveryRequest,
  createInertProvider,
  parseOptions,
  requireFlag,
} from './shared';
import type { CommandDeps, CommandOutcome } from './shared';

export async function planCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, { flags: ['--dry-run'] });
  requireFlag(options, '--dry-run');
  const config = deps.loadConfig(options.values.get('--config'));
  const storage = await deps.createStorage(config.storagePath);
  try {
    storage.migrate();
    const discovered = await deps.discover(
      buildDiscoveryRequest(config, {
        knownAcceptedKeys: acceptedTaskKeys(storage),
        acceptedModels: storage.getAcceptedModels(),
        nowMs: deps.nowMs(),
      }),
    );
    const report = await deps.runController({
      config,
      storage,
      tasks: discovered.tasks,
      provider: createInertProvider(),
      buildPacket: deps.buildPacket,
      validateOutput: deps.validateOutput,
      dryRun: true,
    });
    return {
      result: {
        dryRun: true,
        providerCalls: 0,
        taskCount: discovered.tasks.length,
        report,
        diagnostics: discovered.diagnostics,
        skipped: discovered.skipped,
      },
      exitCode: EXIT_OK,
    };
  } finally {
    storage.close();
  }
}
