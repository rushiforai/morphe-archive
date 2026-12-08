// `status`: durable operational state summary from the disposable ledger.

import { EXIT_OK } from '../types';
import type { TaskState } from '../types';
import { parseOptions, UsageError } from './shared';
import type { CommandDeps, CommandOutcome } from './shared';

const STATES: Record<TaskState | 'all', true> = {
  all: true,
  pending: true,
  leased: true,
  blocked: true,
  'completed-accepted': true,
  'completed-rejected': true,
  failed: true,
};

export async function statusCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, { values: ['--state'] });
  const requested = options.values.get('--state') ?? 'all';
  if (!Object.hasOwn(STATES, requested)) {
    throw new UsageError(
      `--state must be one of ${Object.keys(STATES).join(', ')}`,
    );
  }
  const config = deps.loadConfig(options.values.get('--config'));
  const storage = await deps.createStorage(config.storagePath);
  try {
    storage.migrate();
    const tasks = storage.listTasks(requested as TaskState | 'all');
    return {
      result: {
        state: requested,
        summary: storage.summary(),
        tasks,
        taskCount: tasks.length,
      },
      exitCode: EXIT_OK,
    };
  } finally {
    storage.close();
  }
}
