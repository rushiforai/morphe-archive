// `results`: inspect persisted task/result state and the ledger export.
// Read-only over the disposable SQLite ledger; never invokes a provider.

import { assertTaskKey } from '../paths';
import { EXIT_OK } from '../types';
import type { TaskState } from '../types';
import { parseOptions, UsageError, asUsage } from './shared';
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

export async function resultsCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, { values: ['--task', '--state'] });
  const task = options.values.get('--task');
  if (task !== undefined) asUsage(() => assertTaskKey(task, '--task'));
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
    const tasks =
      task === undefined
        ? storage.listTasks(requested as TaskState | 'all')
        : [];
    return {
      result: {
        task: task ?? null,
        taskState: task === undefined ? null : storage.getTask(task),
        state: requested,
        tasks,
        summary: storage.summary(),
        ledger: storage.exportLedger(),
      },
      exitCode: EXIT_OK,
    };
  } finally {
    storage.close();
  }
}
