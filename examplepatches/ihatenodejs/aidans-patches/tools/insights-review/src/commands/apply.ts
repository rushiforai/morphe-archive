// `apply`: apply validated proposed documents through the publisher.
// Dry-run is explicit; real application rechecks base fingerprints and writes
// only allowlisted dataset files inside an isolated staging tree.

import { applyDocuments, parseApplyManifest, readJsonFile } from '../publisher';
import { EXIT_OK } from '../types';
import { parseOptions, requiredValue } from './shared';
import type { CommandDeps, CommandOutcome } from './shared';

export async function applyCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, {
    values: ['--results'],
    flags: ['--dry-run'],
  });
  const resultsPath = requiredValue(options, '--results');
  const config = deps.loadConfig(options.values.get('--config'));
  const manifest = parseApplyManifest(readJsonFile(resultsPath));
  const applied = applyDocuments({
    datasetPath: config.datasetPath,
    documents: manifest.documents,
    allowedPaths: config.apply.allowedPaths,
    dryRun: options.flags.has('--dry-run'),
  });
  return { result: applied, exitCode: EXIT_OK };
}
