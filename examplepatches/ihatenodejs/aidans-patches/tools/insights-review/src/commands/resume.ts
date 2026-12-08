// `resume`: continue pending/interrupted work from the durable ledger.
// Completed accepted tasks are excluded deterministically by discovery via
// knownAcceptedKeys; leases and fencing are owned by storage/controller.
// Resume is unattended and inherits the benchmark gate whenever discovery
// still has work to dispatch; an empty resume set is not gated.

import { parseOptions } from './shared';
import type { CommandDeps, CommandOutcome } from './shared';
import { executeRun } from './run';

export async function resumeCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, {});
  const config = deps.loadConfig(options.values.get('--config'));
  return executeRun(config, deps, undefined, 'when-work');
}
