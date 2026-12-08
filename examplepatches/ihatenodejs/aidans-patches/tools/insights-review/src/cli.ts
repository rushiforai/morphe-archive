// Insights review engine CLI (plan 06 command contract).
//
// Every command prints exactly one JSON object to stdout and nothing else.
// Help and errors are written to stderr. Exit codes are the frozen values:
// 0 ok, 1 operational failure, 2 usage error, 3 incomplete/resumable run.

import { loadConfig } from './config';
import { canonicalJson } from './publisher';
import { EXIT_FAILURE, EXIT_OK, EXIT_USAGE } from './types';
import { applyCommand } from './commands/apply';
import { backfillCommand } from './commands/backfill';
import { benchmarkCommand } from './commands/benchmark';
import { diffCommand } from './commands/diff';
import { discoverCommand } from './commands/discover';
import { planCommand } from './commands/plan';
import { publishCommand } from './commands/publish';
import { resultsCommand } from './commands/results';
import { resumeCommand } from './commands/resume';
import { runCommand } from './commands/run';
import { statusCommand } from './commands/status';
import { UsageError } from './commands/shared';
import type { CommandDeps, CommandIo, CommandOutcome } from './commands/shared';

type Handler = (args: string[], deps: CommandDeps) => Promise<CommandOutcome>;

interface CommandEntry {
  handler: Handler;
  help: string;
}

const HELP = `Usage: bun run src/cli.ts <command> [options]

Commands:
  discover   Discover deterministic review tasks (no model, no writes)
  status     Show ledger task/run summary
  plan       Dry-run scheduling report; requires --dry-run (no model)
  run        Execute pending work; requires --app <package> or --pending
  backfill   Historical backfill: plan batches, report gaps, run, or apply accepted work
  diff       Bounded Git diff; requires --base <sha> and --head <sha>
  resume     Continue pending/interrupted work from the ledger
  results    Inspect persisted tasks, results summary and ledger export
  apply      Apply allowlisted proposed documents; use --dry-run to inspect
  publish    Write a non-publishable draft report; requires --draft --out <path>
  benchmark  Operator-attended benchmark collect/smoke; see command help

Global:
  --config <path>   Review config (default: $INSIGHTS_REVIEW_CONFIG or
                    ./insights-review.config.json)
  --help            Show this help on stderr

Every command writes one JSON object to stdout. Errors and help go to stderr.
Exit codes: 0 ok, 1 failure, 2 usage, 3 incomplete (resumable).
`;

function commandHelp(command: string, usage: string): string {
  return `Usage: bun run src/cli.ts ${command} ${usage}\n\n${HELP}`;
}

const COMMANDS: Record<string, CommandEntry> = {
  discover: {
    handler: discoverCommand,
    help: commandHelp(
      'discover',
      '[--dataset <dir>] [--manifest <file>] [--base <sha> --head <sha> --repository-root <dir>]',
    ),
  },
  status: {
    handler: statusCommand,
    help: commandHelp('status', '[--state <state>]'),
  },
  plan: { handler: planCommand, help: commandHelp('plan', '--dry-run') },
  run: {
    handler: runCommand,
    help: commandHelp('run', '--app <package> | --pending'),
  },
  backfill: {
    handler: backfillCommand,
    help: commandHelp(
      'backfill',
      '--mode plan|report|run|apply [--app <package>]... [--max-tasks <n>] [--out <dir>] [--json <path>] [--dry-run]',
    ),
  },
  diff: {
    handler: diffCommand,
    help: commandHelp(
      'diff',
      '--base <full-sha> --head <full-sha> [--repository-root <dir>] [--path <prefix>]',
    ),
  },
  resume: { handler: resumeCommand, help: commandHelp('resume', '') },
  results: {
    handler: resultsCommand,
    help: commandHelp('results', '[--task <tk-key>] [--state <state>]'),
  },
  apply: {
    handler: applyCommand,
    help: commandHelp(
      'apply',
      '--results <file> [--dry-run]\n\n<file>: {"schemaVersion":1,"documents":[{"path":"apps/<pkg>/<version>/observations.json","baseSha256":null,"document":{...}}]}',
    ),
  },
  publish: {
    handler: publishCommand,
    help: commandHelp('publish', '--draft --out <path>'),
  },
  benchmark: {
    handler: benchmarkCommand,
    help: commandHelp(
      'benchmark',
      '--config <path> --mode collect|smoke|attended-smoke|finalize --out <dir> [--authorize-real-execution]\n' +
        '              [--collection <dir>] [--adjudications <file>]\n' +
        '              [--case <id> --role <role> --selector <selector>]\n' +
        '              [--linux-handoff-config <protected-absolute-file>]\n\n' +
        'Runs the plan-08 benchmark collection. --mode collect executes the full configured\n' +
        '(role, selector) matrix; --mode smoke runs the three fixed cases once with the first\n' +
        'member (primary extractor selector). Without --authorize-real-execution only\n' +
        '--mode smoke with the fake provider is allowed; real execution additionally requires\n' +
        "provider.kind === 'omp', the applicable sandbox checks to pass, and\n" +
        'config.benchmarkGate. Budget stops at the $30 approved ceiling (BENCHMARK_BUDGET_STOP).\n' +
        'Linux attended smoke accepts a broker-owned 0600 JSON file with exactly these keys:\n' +
        'sudoPath, runtimePath, handoffEntryPath, guardPath, codeRoot, workerEntryPath,\n' +
        'brokerParentDirectory, workerUid and workerGid. Paths must be canonical and absolute;\n' +
        'the worker identity/group, protected code and exact sudo rule must be provisioned first.\n' +
        'Collection artifacts (private-unredacted model output) are written with mode 0600 and\n' +
        'digest-bound filenames under --out, which must not sit inside the dataset, storage, or\n' +
        'insights/ roots. The stdout summary carries no raw model output.',
    ),
  },
};

const defaultIo: CommandIo = {
  out(text: string): void {
    process.stdout.write(`${text}\n`);
  },
  err(text: string): void {
    process.stderr.write(`${text}\n`);
  },
};

// Module loading is intentionally lazy: discover/status/diff/results/publish
// must not import the OMP SDK or SQLite provider seams they never use, and the
// zero-model plan path must keep working when no provider is configured. All
// specifiers are workspace-local and fixed at author time.
async function resolveDeps(
  command: string,
  overrides: Partial<CommandDeps> | undefined,
  io: CommandIo,
): Promise<CommandDeps> {
  const needsController =
    command === 'plan' ||
    command === 'run' ||
    command === 'resume' ||
    command === 'backfill';
  const base: CommandDeps = {
    loadConfig,
    nowMs: () => Date.now(),
    io,
    async discover(request) {
      const { discoverTasks } = await import('./discovery');
      return discoverTasks(request);
    },
    async createStorage(sqlitePath) {
      const { createStorage } = await import('./storage');
      return createStorage(sqlitePath);
    },
    async runController(options) {
      const { runController } = await import('./controller');
      return runController(options);
    },
    async buildPacket(task, config) {
      const { buildEvidencePacket } = await import('./evidence');
      return buildEvidencePacket(task, config);
    },
    // Replaced below for controller commands; never invoked otherwise.
    validateOutput() {
      throw new Error('output validator not loaded for this command');
    },
    async createFakeProvider() {
      const { createFakeProvider } = await import('./provider/fake');
      return createFakeProvider();
    },
    async createOmpProvider(config) {
      const { createOmpProvider } = await import('./provider/omp');
      return createOmpProvider(config);
    },
    // Replaced below for the benchmark command; never invoked otherwise.
    createOmpBenchmarkProvider() {
      throw new Error('benchmark OMP provider not loaded for this command');
    },
    // Replaced below for the benchmark command; never invoked otherwise.
    createAttendedBrokerProvider() {
      throw new Error('attended broker provider not loaded for this command');
    },
    // Replaced below for the benchmark command; never invoked otherwise.
    runWorkerProfileProbe() {
      throw new Error(
        'worker-profile sandbox probe not loaded for this command',
      );
    },
  };
  if (needsController && overrides?.validateOutput === undefined) {
    const { validateWorkerOutput } = await import('./outputs');
    base.validateOutput = validateWorkerOutput;
  }
  if (command === 'benchmark') {
    // Lazy like the controller seams above: loading the benchmark command must
    // not import the OMP adapter or the sandbox probe for other commands.
    const { createOmpBenchmarkProvider } = await import('./provider/omp');
    const { createAttendedBrokerProvider } =
      await import('./provider/attended-broker-provider');
    const { probeWorkerProfile } = await import('./sandbox-probe');
    base.createOmpBenchmarkProvider = (config, auth) =>
      createOmpBenchmarkProvider(config, auth);
    base.createAttendedBrokerProvider = (config, auth, linux) =>
      createAttendedBrokerProvider(config, auth, linux);
    base.runWorkerProfileProbe = (profile, paths, probeOptions) =>
      probeWorkerProfile(profile, paths, probeOptions);
  }
  return { ...base, ...overrides, io };
}

function errorJson(
  command: string,
  kind: 'usage' | 'failure',
  message: string,
): string {
  return JSON.stringify({ command, ok: false, error: { kind, message } });
}

/** Parse, dispatch and emit exactly one JSON object. Returns the process exit code. */
export async function dispatch(
  argv: string[],
  overrides?: Partial<CommandDeps>,
): Promise<number> {
  const io = overrides?.io ?? defaultIo;
  const command = argv[0];
  if (command === undefined) {
    io.err(HELP.trimEnd());
    return EXIT_USAGE;
  }
  if (command === '--help' || command === 'help') {
    io.err(HELP.trimEnd());
    return EXIT_OK;
  }
  if (!Object.hasOwn(COMMANDS, command)) {
    io.err(errorJson(command, 'usage', `unknown command: ${command}`));
    return EXIT_USAGE;
  }
  const entry = COMMANDS[command]!;
  const args = argv.slice(1);
  if (args.includes('--help')) {
    io.err(entry.help.trimEnd());
    return EXIT_OK;
  }
  try {
    const deps = await resolveDeps(command, overrides, io);
    const outcome = await entry.handler(args, deps);
    io.out(
      canonicalJson({ command, ok: true, result: outcome.result }).trimEnd(),
    );
    return outcome.exitCode ?? EXIT_OK;
  } catch (error) {
    const usage = error instanceof UsageError;
    const message = error instanceof Error ? error.message : String(error);
    io.err(errorJson(command, usage ? 'usage' : 'failure', message));
    return usage ? EXIT_USAGE : EXIT_FAILURE;
  }
}

if (import.meta.main) {
  const code = await dispatch(Bun.argv.slice(2));
  process.exitCode = code;
}
