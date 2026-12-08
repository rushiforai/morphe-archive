// `publish --draft --out <path>`: write one non-publishable draft report to an
// explicit operator path. No Git operations, no network, no auto-merge.

import { writeDraftReport } from '../publisher';
import { EXIT_OK } from '../types';
import { parseOptions, requiredValue, requireFlag } from './shared';
import type { CommandDeps, CommandOutcome } from './shared';

export async function publishCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, { values: ['--out'], flags: ['--draft'] });
  requireFlag(options, '--draft');
  const outputPath = requiredValue(options, '--out');
  const config = deps.loadConfig(options.values.get('--config'));
  const storage = await deps.createStorage(config.storagePath);
  let report: unknown = null;
  try {
    storage.migrate();
    report = {
      kind: 'insights-review-draft-report',
      draft: true,
      publishable: false,
      generatedAtIso: new Date(deps.nowMs()).toISOString(),
      providerKind: config.provider.kind,
      runSummary: storage.summary(),
      tasks: storage.listTasks('all'),
      ledger: storage.exportLedger(),
    };
  } finally {
    storage.close();
  }
  const written = writeDraftReport({
    outputPath,
    report,
    forbiddenRoots: [config.datasetPath, config.storagePath],
  });
  return {
    result: {
      draft: true,
      publishable: false,
      outputPath: written.path,
      sha256: written.sha256,
      bytes: written.bytes,
    },
    exitCode: EXIT_OK,
  };
}
