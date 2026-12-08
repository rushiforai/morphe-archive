import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import {
  existsSync,
  mkdirSync,
  readFileSync,
  renameSync,
  writeFileSync,
} from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import {
  buildManifest,
  loadBackfillManifest,
  serializeBackfillManifest,
} from './backfill';
import { canonicalJson } from './canonical';
import { loadDataset } from './dataset';
import { discoverHistory } from './discovery';
import { generatePublicExport, generateReleaseExport } from './export';
import { analyzeFreshness } from './freshness';
import { evaluateRollout } from './rollout';
import type { RolloutInput } from './rollout';
import type { ReleaseBinding } from './types';
import { validateResearch } from './inventory';
import { planBackfill } from './plan';

const root = fileURLToPath(new URL('../../', import.meta.url));
const usage = `Usage: bun run insights:<check|status|generate|discover|plan> [options]

  --metadata <path>       Patch metadata JSON (default: repository patches-list.json)
  --dataset <path>        Dataset directory (default: repository insights/)
  --metadata-kind <kind>  committed-snapshot (default) or fresh-compiled
  --base-metadata <path>  Optional base metadata JSON for target comparison
  --base-dataset <path>   Optional base dataset for append-only comparison
  --historical-metadata <sha256>=<path>  Historical metadata bytes (repeatable)
  --channel <stable|dev>  Required for generate; labels the diagnostic only
  --rollout-input <path>  Optional caller-supplied rollout evaluation JSON
  --base-revision <oid>   Immutable base commit for freshness analysis
  --head-revision <oid>   Immutable head commit for freshness analysis or discovery
  --repository-root <path>  Repository for freshness analysis (all three required) or discovery
  --discovery-metadata <path>  Repository-relative discovery metadata path (default patches-list.json)
  --write                 discover: atomically write <dataset>/historical/backfill-manifest.json
  --manifest <path>       Backfill manifest for plan or a status summary
                          (default <dataset>/historical/backfill-manifest.json)
  --release-binding <path>  Generate-only release binding JSON for a draft
  --dataset-revision <oid>  Generate-only dataset commit ID (required with binding)
  --help                  Show this help

Results and help go to stdout; argument, input, and unexpected errors go to
stderr. Only discover --write writes a file. Top-level errors and warnings count
only research report diagnostics. Optional analyses have separate summaries;
rollout failure, freshness diagnostics other than FRESHNESS_CLOSURE_UNVERIFIED
and FRESHNESS_AUTHENTICITY_UNVERIFIED, or blocking discovery diagnostics
(DISCOVERY_SHALLOW_HISTORY, DISCOVERY_MISSING_BLOBS,
DISCOVERY_METADATA_UNPARSEABLE) also cause a nonzero exit. The two freshness
limitations are counted separately and do not themselves set the exit status.
Metadata kind, revisions, bindings, and input paths are caller assertions, not
proof of freshness, authority, provenance, approval, or publication eligibility.
Generate emits non-publishable diagnostics and optional candidate-only drafts.
Discovery and planning read local Git objects and dataset files only: they never
fetch refs, call a model, or use the network. Fetching refs is an explicit
operator action outside these commands. Research validation errors cause a
nonzero exit for every command.
`;

type Command = 'check' | 'status' | 'generate' | 'discover' | 'plan';
type Options = {
  metadata: string;
  dataset: string;
  metadataKind: 'committed-snapshot' | 'fresh-compiled';
  baseMetadata?: string;
  historicalMetadata: Map<string, string>;
  baseDataset?: string;
  channel?: 'stable' | 'dev';
  rolloutInput?: string;
  baseRevision?: string;
  headRevision?: string;
  repositoryRoot?: string;
  releaseBinding?: string;
  datasetRevision?: string;
  discoveryMetadata?: string;
  manifest?: string;
  write: boolean;
};

function parse(args: string[]): { command: Command; options: Options } | null {
  const command = args[0];
  if (
    command !== 'check' &&
    command !== 'status' &&
    command !== 'generate' &&
    command !== 'discover' &&
    command !== 'plan'
  )
    throw new Error('Expected check, status, generate, discover, or plan');
  if (args.length === 2 && args[1] === '--help') return null;
  const values = new Map<string, string>();
  const historicalMetadata = new Map<string, string>();
  const allowed: Record<string, true> = {
    '--metadata': true,
    '--dataset': true,
    '--metadata-kind': true,
    '--base-metadata': true,
    '--base-dataset': true,
    '--historical-metadata': true,
    '--channel': true,
    '--rollout-input': true,
    '--base-revision': true,
    '--head-revision': true,
    '--repository-root': true,
    '--release-binding': true,
    '--dataset-revision': true,
    '--discovery-metadata': true,
    '--manifest': true,
    '--write': true,
  };
  for (let i = 1; i < args.length; i++) {
    const option = args[i];
    if (!Object.hasOwn(allowed, option))
      throw new Error(`Unknown option: ${option}`);
    if (option === '--write') {
      if (values.has(option)) throw new Error(`Duplicate option: ${option}`);
      values.set(option, 'true');
      continue;
    }
    const value = args[++i];
    if (!value || value.startsWith('--'))
      throw new Error(`Missing value for ${option}`);
    if (option === '--historical-metadata') {
      const separator = value.indexOf('=');
      const digest = value.slice(0, separator);
      const path = value.slice(separator + 1);
      if (separator < 0 || !/^[0-9a-f]{64}(?![\s\S])/.test(digest) || !path)
        throw new Error(
          '--historical-metadata must be <lowercase sha256>=<path>',
        );
      if (historicalMetadata.has(digest))
        throw new Error(`Duplicate historical metadata digest: ${digest}`);
      historicalMetadata.set(digest, path);
    } else {
      if (values.has(option)) throw new Error(`Duplicate option: ${option}`);
      values.set(option, value);
    }
  }
  if (values.has('--discovery-metadata') && command !== 'discover')
    throw new Error('--discovery-metadata is only valid for discover');
  if (values.has('--write') && command !== 'discover')
    throw new Error('--write is only valid for discover');
  const manifest = values.get('--manifest');
  if (manifest !== undefined && command !== 'plan' && command !== 'status')
    throw new Error('--manifest is only valid for plan or status');
  const kind = values.get('--metadata-kind') ?? 'committed-snapshot';
  if (kind !== 'committed-snapshot' && kind !== 'fresh-compiled')
    throw new Error(
      '--metadata-kind must be committed-snapshot or fresh-compiled',
    );
  const channel = values.get('--channel');
  if (channel !== undefined && channel !== 'stable' && channel !== 'dev')
    throw new Error('--channel must be stable or dev');
  if (command === 'generate' && channel === undefined)
    throw new Error('--channel is required for generate');
  if (command !== 'generate' && channel !== undefined)
    throw new Error('--channel is only valid for generate');
  const baseRevision = values.get('--base-revision');
  const headRevision = values.get('--head-revision');
  const repositoryRoot = values.get('--repository-root');
  if (command === 'discover') {
    if (baseRevision !== undefined)
      throw new Error('--base-revision is not valid for discover');
    if (headRevision !== undefined && !/^[0-9a-f]{40}$/.test(headRevision))
      throw new Error(
        '--head-revision must be a full lowercase 40-hex commit ID',
      );
  } else if (
    [baseRevision, headRevision, repositoryRoot].some(
      (value) => value !== undefined,
    ) &&
    [baseRevision, headRevision, repositoryRoot].some(
      (value) => value === undefined,
    )
  )
    throw new Error(
      '--base-revision, --head-revision, and --repository-root are required together',
    );
  const releaseBinding = values.get('--release-binding');
  const datasetRevision = values.get('--dataset-revision');
  if (releaseBinding !== undefined || datasetRevision !== undefined) {
    if (command !== 'generate')
      throw new Error(
        '--release-binding and --dataset-revision are only valid for generate',
      );
    if (releaseBinding === undefined || datasetRevision === undefined)
      throw new Error(
        '--release-binding and --dataset-revision are required together',
      );
  }
  return {
    command,
    options: {
      metadata: values.get('--metadata') ?? `${root}patches-list.json`,
      dataset: values.get('--dataset') ?? `${root}insights`,
      metadataKind: kind,
      baseMetadata: values.get('--base-metadata'),
      baseDataset: values.get('--base-dataset'),
      historicalMetadata,
      channel,
      rolloutInput: values.get('--rollout-input'),
      baseRevision,
      headRevision,
      repositoryRoot,
      releaseBinding,
      datasetRevision,
      discoveryMetadata: values.get('--discovery-metadata'),
      manifest,
      write: values.has('--write'),
    },
  };
}

function scoped<T>(scope: string, action: () => T): T {
  try {
    return action();
  } catch (error) {
    throw new Error(
      `${scope}: ${error instanceof Error ? error.message : String(error)}`,
    );
  }
}

function readJson(path: string): unknown {
  return JSON.parse(
    new TextDecoder('utf-8', { fatal: true }).decode(readFileSync(path)),
  );
}

/** Read-only Git access. Discovery never fetches, writes, or uses lazy fetch. */
function gitRead(repositoryRoot: string, args: string[]): Buffer {
  const result = spawnSync('git', args, {
    cwd: repositoryRoot,
    maxBuffer: 256 * 1024 * 1024,
    env: {
      ...process.env,
      GIT_NO_REPLACE_OBJECTS: '1',
      GIT_OPTIONAL_LOCKS: '0',
      GIT_NO_LAZY_FETCH: '1',
    },
  });
  if (result.error || result.status !== 0)
    throw new Error(
      `Git read failed: ${result.error?.message ?? result.stderr.toString('utf8').trim()}`,
    );
  return result.stdout;
}

function resolveHead(repositoryRoot: string): string {
  const revision = gitRead(repositoryRoot, [
    'rev-parse',
    '--verify',
    'HEAD^{commit}',
  ])
    .toString('utf8')
    .trim();
  if (!/^[0-9a-f]{40}$/.test(revision))
    throw new Error('HEAD is not a full lowercase 40-hex commit ID');
  return revision;
}

function main(): void {
  const parsed = parse(process.argv.slice(2));
  if (!parsed) {
    process.stdout.write(usage);
    return;
  }
  const { command, options } = parsed;
  const metadataBytes = readFileSync(options.metadata);
  const historicalMetadata = new Map(
    [...options.historicalMetadata].map(([digest, path]) => [
      digest,
      readFileSync(path),
    ]),
  );
  const report = validateResearch({
    datasetRoot: options.dataset,
    metadataBytes,
    freshness: options.metadataKind,
    baseRoot: options.baseDataset,
    baseMetadataBytes:
      options.baseMetadata === undefined
        ? undefined
        : readFileSync(options.baseMetadata),
    historicalMetadata,
  });
  const errors = report.diagnostics.filter(
    (diagnostic) => diagnostic.severity === 'error',
  ).length;
  const warnings = report.diagnostics.length - errors;
  const result: Record<string, unknown> = {
    command,
    metadataKind: options.metadataKind,
    limitations:
      'Caller-labelled metadata and base inputs are not proof of freshness, approval, external evidence, or publication eligibility.',
    countsScope: 'research-report-only',
    errors,
    warnings,
    report,
  };
  let advisoryErrors = false;
  if (options.rolloutInput !== undefined) {
    const rollout = scoped('rollout', () =>
      evaluateRollout(readJson(options.rolloutInput!) as RolloutInput),
    );
    const rolloutErrors = rollout.diagnostics.filter(
      (diagnostic) => diagnostic.severity === 'error',
    ).length;
    result.rollout = {
      ...rollout,
      summary: {
        errors: rolloutErrors,
        warnings: rollout.diagnostics.length - rolloutErrors,
      },
    };
    advisoryErrors ||= rollout.status === 'fail';
  }
  if (options.baseRevision !== undefined) {
    const freshness = scoped('freshness', () =>
      analyzeFreshness({
        dataset: loadDataset(options.dataset),
        repositoryRoot: options.repositoryRoot!,
        baseRevision: options.baseRevision!,
        headRevision: options.headRevision!,
      }),
    );
    const blockingDiagnostics = freshness.diagnostics.filter(
      (diagnostic) =>
        diagnostic.code !== 'FRESHNESS_CLOSURE_UNVERIFIED' &&
        diagnostic.code !== 'FRESHNESS_AUTHENTICITY_UNVERIFIED',
    ).length;
    result.freshness = {
      authority: 'candidate-only',
      publicationEligible: false,
      summary: {
        status: blockingDiagnostics ? 'fail' : 'pass',
        blockingDiagnostics,
        limitationDiagnostics:
          freshness.diagnostics.length - blockingDiagnostics,
      },
      report: freshness,
    };
    advisoryErrors ||= blockingDiagnostics > 0;
  }
  if (options.releaseBinding !== undefined) {
    const draft = scoped('release draft', () =>
      generateReleaseExport(loadDataset(options.dataset), {
        metadataBytes,
        channel: options.channel!,
        datasetRevision: options.datasetRevision!,
        release: readJson(options.releaseBinding!) as ReleaseBinding,
        historicalMetadata,
      }),
    );
    result.releaseDraft = { authority: 'candidate-only', ...draft };
  }
  if (command === 'discover') {
    const repositoryRoot = options.repositoryRoot ?? root;
    const headRevision =
      options.headRevision ??
      scoped('discovery head', () => resolveHead(repositoryRoot));
    const discovery = scoped('discovery', () =>
      discoverHistory({
        repositoryRoot,
        headRevision,
        metadataPath: options.discoveryMetadata ?? 'patches-list.json',
      }),
    );
    const advisoryCodes = new Set([
      'DISCOVERY_SHALLOW_HISTORY',
      'DISCOVERY_MISSING_BLOBS',
      'DISCOVERY_METADATA_UNPARSEABLE',
    ]);
    const advisory = discovery.diagnostics.filter((diagnostic) =>
      advisoryCodes.has(diagnostic.code),
    );
    result.discovery = {
      authority: 'deterministic-local',
      limitations:
        'Discovery is deterministic-local evidence enumeration. It may be incomplete for shallow or missing history, treats historical content as untrusted input, and does not authenticate provenance or freshness. No model or network call is made, and refs are never fetched.',
      report: discovery,
      diagnostics: discovery.diagnostics,
    };
    advisoryErrors ||= advisory.length > 0;
    if (options.write) {
      const manifestPath = join(
        options.dataset,
        'historical',
        'backfill-manifest.json',
      );
      const manifest = scoped('discovery manifest', () =>
        buildManifest(discovery),
      );
      const serialized = scoped('discovery manifest', () =>
        serializeBackfillManifest(manifest),
      );
      const previousDigest = existsSync(manifestPath)
        ? createHash('sha256').update(readFileSync(manifestPath)).digest('hex')
        : null;
      const newDigest = createHash('sha256')
        .update(serialized, 'utf8')
        .digest('hex');
      mkdirSync(dirname(manifestPath), { recursive: true });
      const temporary = `${manifestPath}.${process.pid}.tmp`;
      writeFileSync(temporary, serialized);
      renameSync(temporary, manifestPath);
      result.discoveryWrite = {
        path: manifestPath,
        previousDigest,
        newDigest,
        changed: previousDigest !== newDigest,
      };
    }
  }
  if (command === 'plan') {
    const manifestPath =
      options.manifest ??
      join(options.dataset, 'historical', 'backfill-manifest.json');
    const plan = scoped('plan', () => {
      if (!existsSync(manifestPath))
        throw new Error(`Backfill manifest not found: ${manifestPath}`);
      return planBackfill({
        dataset: loadDataset(options.dataset),
        manifest: loadBackfillManifest(manifestPath),
      });
    });
    result.plan = {
      authority: 'deterministic-local',
      limitations:
        'Planning is deterministic-local dataset status and count planning. It does not prove artifact existence, applicability, or approval; estimatedWorkUnits is a heuristic and not a token cost. No model or network call is made.',
      ...plan,
    };
  }
  if (command === 'status' && options.manifest !== undefined) {
    const plan = scoped('plan', () =>
      planBackfill({
        dataset: loadDataset(options.dataset),
        manifest: loadBackfillManifest(options.manifest!),
      }),
    );
    result.planSummary = plan.summary;
  }
  if (
    command === 'generate' &&
    !report.diagnostics.some(
      (diagnostic) =>
        diagnostic.code === 'INS001' || diagnostic.code === 'INS002',
    )
  ) {
    const diagnostic = generatePublicExport(
      loadDataset(options.dataset),
      report.inventory,
      options.channel!,
    );
    result.diagnosticInventory = {
      publicationEligible: false,
      json: diagnostic.json,
      csv: diagnostic.csv,
      jsonSha256: diagnostic.sha256,
    };
  }
  result.status = errors || advisoryErrors ? 'fail' : 'pass';
  process.stdout.write(canonicalJson(result));
  if (errors || advisoryErrors) process.exitCode = 1;
}

try {
  main();
} catch (error) {
  process.stderr.write(
    `insights: ${error instanceof Error ? error.message : String(error)}\n`,
  );
  process.exitCode = 1;
}
