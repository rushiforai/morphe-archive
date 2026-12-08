import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { existsSync, readFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { canonicalJson } from './canonical';
import { loadDataset } from './dataset';
import type { Dataset } from './dataset';
import { loadBackfillManifest } from './backfill';
import type { BackfillManifest } from './historical-types';
import { parseMetadata } from './inventory';
import type { MetadataInventory } from './inventory';
import type { Channel, ObservationsDocument } from './types';

const usage = `Usage: bun scripts/insights/release-gate.ts [options]

  --dataset <path>         Insights dataset directory (default: insights)
  --metadata <path>        Generated patch metadata JSON (default: patches-list.json)
  --manifest <path>        Backfill manifest JSON
                           (default: insights/historical/backfill-manifest.json)
  --repository-root <path> Git repository for revision checks (default: parent of --dataset)
  --dataset-commit <oid>   Verified release commit; manifest headRevision must match it,
                           be an ancestor with no insights/ changes, or fail closed
  --channel <stable|dev>   Export channel; required when --export is supplied
  --ref <git-ref>          Derive the channel from refs/heads/release/main|dev
  --export <path>          Optional research export JSON to cross-check
  --help                   Show this help

Exit codes: 0 clean, 1 blocking inconsistency, 2 usage.
Output is exactly one canonical JSON object on stdout; no network, credentials
or writes are used.`;

export class UsageError extends Error {}

export interface ReleaseGateOptions {
  dataset: string;
  metadata: string;
  manifest: string;
  /** Git repository used for historical revision checks; defaults to the dataset parent. */
  repositoryRoot?: string;
  datasetCommit?: string;
  channel?: Channel;
  exportPath?: string;
}

export interface ReleaseGateDiagnostic {
  code: string;
  packageName: string | null;
  version: string | null;
  message: string;
  remediation: string;
}

export interface ReleaseGateReport {
  schemaVersion: 1;
  kind: 'insights-release-gate';
  ok: boolean;
  channel: Channel | null;
  datasetCommit: string | null;
  metadataVersion: string | null;
  counts: {
    metadataTargets: number;
    currentMetadataTargets: number;
    researchedCurrentTargets: number;
    backlogCurrentTargets: number;
    exportEntries: number;
  };
  diagnostics: ReleaseGateDiagnostic[];
  limitations: string;
}

const limitations =
  'Offline local consistency only: this gate does not authenticate provenance, artifacts, review independence, the dataset revision, or publication eligibility. The committed metadata is a caller-supplied snapshot, not a fresh build.';

const fullRevision = /^[0-9a-f]{40}(?![\s\S])/;

function messageFor(error: unknown): string {
  return error instanceof Error ? error.message : String(error);
}

function compareUtf8(a: string, b: string): number {
  return Buffer.compare(Buffer.from(a, 'utf8'), Buffer.from(b, 'utf8'));
}

interface DatasetVersions {
  /** Package name to version name to the SHA-256 of the version name. */
  packages: Map<string, Map<string, string>>;
  /** Validated observation documents keyed by package and version name. */
  documents: Map<string, ObservationsDocument>;
}

function datasetVersions(dataset: Dataset): DatasetVersions {
  const packages = new Map<string, Map<string, string>>();
  const documents = new Map<string, ObservationsDocument>();
  for (const document of dataset.documents.values()) {
    if (document.documentType !== 'observations') continue;
    const versions =
      packages.get(document.packageName) ?? new Map<string, string>();
    versions.set(
      document.versionName,
      createHash('sha256').update(document.versionName, 'utf8').digest('hex'),
    );
    packages.set(document.packageName, versions);
    documents.set(
      JSON.stringify([document.packageName, document.versionName]),
      document,
    );
  }
  return { packages, documents };
}

interface ExportEntry {
  packageName: string;
  version: string | null;
  versionSha256: string | null;
}

interface ParsedExport {
  channel: Channel;
  entries: ExportEntry[];
}

function exportEntry(value: unknown, label: string): ExportEntry {
  if (value === null || typeof value !== 'object' || Array.isArray(value))
    throw new Error(`${label} must be an object`);
  const entry = value as Record<string, unknown>;
  const packageName = entry.packageName;
  if (
    typeof packageName !== 'string' ||
    packageName.trim().length === 0 ||
    !packageName.includes('.')
  )
    throw new Error(`${label}.packageName must be a package name`);
  const version = entry.version;
  if (
    version !== undefined &&
    version !== null &&
    (typeof version !== 'string' || version.length === 0)
  )
    throw new Error(`${label}.version must be a non-empty string or null`);
  const versionSha256 = entry.versionSha256;
  if (
    versionSha256 !== undefined &&
    (typeof versionSha256 !== 'string' || !/^[0-9a-f]{64}$/.test(versionSha256))
  )
    throw new Error(`${label}.versionSha256 must be a lowercase SHA-256`);
  return {
    packageName,
    version: typeof version === 'string' ? version : null,
    versionSha256: typeof versionSha256 === 'string' ? versionSha256 : null,
  };
}

function parseExport(input: unknown): ParsedExport {
  if (input === null || typeof input !== 'object' || Array.isArray(input))
    throw new Error('export must be a JSON object');
  const value = input as Record<string, unknown>;
  const channel = value.channel;
  if (channel !== 'stable' && channel !== 'dev')
    throw new Error('export channel must be "stable" or "dev"');
  const entries: ExportEntry[] = [];
  let recognized = false;
  if (value.targets !== undefined) {
    if (!Array.isArray(value.targets))
      throw new Error('export targets must be an array');
    recognized = true;
    for (const [index, entry] of value.targets.entries())
      entries.push(exportEntry(entry, `targets[${index}]`));
  }
  if (value.observations !== undefined) {
    if (!Array.isArray(value.observations))
      throw new Error('export observations must be an array');
    recognized = true;
    for (const [index, entry] of value.observations.entries())
      entries.push(exportEntry(entry, `observations[${index}]`));
  }
  if (value.coverage !== undefined) {
    if (!Array.isArray(value.coverage))
      throw new Error('export coverage must be an array');
    recognized = true;
    for (const [index, entry] of value.coverage.entries()) {
      const coverage = exportEntry(entry, `coverage[${index}]`);
      const hashes = (entry as Record<string, unknown>).appliesToVersionSha256;
      if (hashes !== undefined) {
        if (
          !Array.isArray(hashes) ||
          hashes.some(
            (hash) => typeof hash !== 'string' || !/^[0-9a-f]{64}$/.test(hash),
          )
        )
          throw new Error(
            `coverage[${index}].appliesToVersionSha256 must be an array of lowercase SHA-256 values`,
          );
        for (const hash of hashes)
          entries.push({
            packageName: coverage.packageName,
            version: null,
            versionSha256: hash,
          });
      } else entries.push(coverage);
    }
  }
  if (!recognized)
    throw new Error(
      'export must contain a targets, observations, or coverage array',
    );
  return { channel, entries };
}

function readJson(path: string, label: string): unknown {
  let text: string;
  try {
    text = readFileSync(path, 'utf8');
  } catch (error) {
    throw new Error(`${label} cannot be read at ${path}: ${messageFor(error)}`);
  }
  try {
    return JSON.parse(text);
  } catch (error) {
    throw new Error(`${label} is not valid JSON: ${messageFor(error)}`);
  }
}

interface GitResult {
  status: number | null;
  stdout: string;
  stderr: string;
  error?: Error;
}

function git(repositoryRoot: string, args: string[]): GitResult {
  return spawnSync('git', ['-C', repositoryRoot, ...args], {
    encoding: 'utf8',
    maxBuffer: 64 * 1024 * 1024,
    env: {
      ...process.env,
      GIT_NO_REPLACE_OBJECTS: '1',
      GIT_OPTIONAL_LOCKS: '0',
      GIT_NO_LAZY_FETCH: '1',
      GIT_TERMINAL_PROMPT: '0',
    },
  });
}

function gitFailure(result: GitResult, action: string): string {
  if (result.error) return `${action}: ${result.error.message}`;
  const detail = result.stderr.trim() || `exit status ${result.status}`;
  return `${action}: ${detail}`;
}

/**
 * Verify that the manifest head is either the verified release commit or an
 * ancestor with no `insights/` changes since. Local Git reads only; any
 * missing commit, repository or diff failure is returned as a blocking reason.
 */
function revisionConsistency(
  repositoryRoot: string,
  headRevision: string,
  datasetCommit: string,
): string | null {
  if (!existsSync(repositoryRoot))
    return `repository root ${repositoryRoot} does not exist; pass --repository-root`;
  for (const revision of [headRevision, datasetCommit]) {
    const result = git(repositoryRoot, [
      'cat-file',
      '-e',
      `${revision}^{commit}`,
    ]);
    if (result.status !== 0)
      return gitFailure(
        result,
        `commit ${revision} is unavailable in ${repositoryRoot}`,
      );
  }
  const ancestor = git(repositoryRoot, [
    'merge-base',
    '--is-ancestor',
    headRevision,
    datasetCommit,
  ]);
  if (ancestor.status === 1)
    return `manifest headRevision ${headRevision} is not an ancestor of verified commit ${datasetCommit}`;
  if (ancestor.status !== 0)
    return gitFailure(ancestor, 'ancestor check failed');
  const diff = git(repositoryRoot, [
    'diff',
    '--name-only',
    `${headRevision}..${datasetCommit}`,
    '--',
    'insights',
  ]);
  if (diff.status !== 0) return gitFailure(diff, 'research diff check failed');
  const changed = diff.stdout
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean);
  if (changed.length)
    return `research under insights/ changed between manifest headRevision ${headRevision} and verified commit ${datasetCommit}: ${changed.slice(0, 10).join(', ')}${changed.length > 10 ? ` (+${changed.length - 10} more)` : ''}`;
  return null;
}

function addDiagnostic(
  diagnostics: ReleaseGateDiagnostic[],
  code: string,
  packageName: string | null,
  version: string | null,
  message: string,
  remediation: string,
): void {
  diagnostics.push({ code, packageName, version, message, remediation });
}

export interface ReleaseGateResult {
  report: ReleaseGateReport;
  exitCode: 0 | 1;
}

/**
 * Run the offline pre-release research/bundle consistency gate. Reads local
 * files only; every inconsistency becomes a blocking diagnostic, never a write.
 */
export function runReleaseGate(options: ReleaseGateOptions): ReleaseGateResult {
  if (
    options.datasetCommit !== undefined &&
    !fullRevision.test(options.datasetCommit)
  )
    throw new UsageError(
      '--dataset-commit must be a full lowercase 40-hex commit',
    );
  const diagnostics: ReleaseGateDiagnostic[] = [];
  const counts: ReleaseGateReport['counts'] = {
    metadataTargets: 0,
    currentMetadataTargets: 0,
    researchedCurrentTargets: 0,
    backlogCurrentTargets: 0,
    exportEntries: 0,
  };
  let metadataVersion: string | null = null;
  let datasetIndex: DatasetVersions | null = null;

  let metadata: MetadataInventory | null = null;
  try {
    metadata = parseMetadata(readFileSync(options.metadata));
    metadataVersion = metadata.version;
    counts.metadataTargets = metadata.targets.length;
  } catch (error) {
    addDiagnostic(
      diagnostics,
      'REL001',
      null,
      null,
      `Patch metadata is unreadable or invalid: ${messageFor(error)}`,
      'Generate patches-list.json with ./gradlew generatePatchesList and supply its path with --metadata.',
    );
    metadata = null;
  }

  try {
    datasetIndex = datasetVersions(loadDataset(options.dataset));
  } catch (error) {
    addDiagnostic(
      diagnostics,
      'REL002',
      null,
      null,
      `Insights dataset is unreadable or invalid: ${messageFor(error)}`,
      'Repair the dataset with bun run insights:check and retry with --dataset pointing at a canonical dataset.',
    );
  }

  let manifest: BackfillManifest | null = null;
  try {
    manifest = loadBackfillManifest(options.manifest);
  } catch (error) {
    addDiagnostic(
      diagnostics,
      'REL003',
      null,
      null,
      `Backfill manifest is unreadable or invalid: ${messageFor(error)}`,
      'Regenerate insights/historical/backfill-manifest.json with bun run insights:discover --write, then commit the canonical manifest.',
    );
    manifest = null;
  }

  if (manifest !== null && options.datasetCommit !== undefined) {
    const head = manifest.repository.headRevision;
    if (head !== options.datasetCommit) {
      const repositoryRoot =
        options.repositoryRoot ?? dirname(resolve(options.dataset));
      const problem = revisionConsistency(
        repositoryRoot,
        head,
        options.datasetCommit,
      );
      if (problem !== null)
        addDiagnostic(
          diagnostics,
          'REL004',
          null,
          null,
          `Cannot verify manifest headRevision: ${problem}.`,
          'Regenerate the manifest at the verified commit with bun run insights:discover --write --head-revision ' +
            options.datasetCommit +
            ', commit it, and rerun release verification with --repository-root pointing at a complete checkout.',
        );
    }
  }

  if (metadata !== null && datasetIndex !== null && manifest !== null) {
    const current = new Set(
      manifest.targets
        .filter((target) => target.classification === 'current')
        .map((target) => JSON.stringify([target.packageName, target.version])),
    );
    const required: Array<{ packageName: string; version: string }> = [];
    for (const target of metadata.targets) {
      if (
        target.version !== null &&
        current.has(JSON.stringify([target.packageName, target.version]))
      )
        required.push({
          packageName: target.packageName,
          version: target.version,
        });
    }
    required.sort(
      (a, b) =>
        compareUtf8(a.packageName, b.packageName) ||
        compareUtf8(a.version, b.version),
    );
    counts.currentMetadataTargets = required.length;
    for (const target of required) {
      const document = datasetIndex.documents.get(
        JSON.stringify([target.packageName, target.version]),
      );
      if (document !== undefined) {
        counts.researchedCurrentTargets += 1;
        continue;
      }
      // A package with no observations at all is pre-existing backlog that the
      // canonical validator reports as a warning. Once a package has research,
      // every current metadata target for it must have a contract-valid document.
      if (!datasetIndex.packages.has(target.packageName)) {
        counts.backlogCurrentTargets += 1;
        continue;
      }
      addDiagnostic(
        diagnostics,
        'REL005',
        target.packageName,
        target.version,
        'Current metadata target has no contract-valid observations document, but research exists for this package at other versions.',
        'Add canonical version-specific evidence under insights/apps/<package>/<version>/observations.json; do not infer facts from another version.',
      );
    }
  }

  if (options.exportPath !== undefined) {
    if (options.channel === undefined) {
      throw new UsageError('--channel is required when --export is supplied');
    }
  }
  if (options.exportPath !== undefined && options.channel !== undefined) {
    let exported: ParsedExport | null = null;
    try {
      exported = parseExport(readJson(options.exportPath, 'Research export'));
    } catch (error) {
      addDiagnostic(
        diagnostics,
        'REL006',
        null,
        null,
        `Research export is malformed: ${messageFor(error)}`,
        'Regenerate the export from the release dataset and supply valid JSON with channel, targets/observations/coverage.',
      );
    }
    if (exported !== null) {
      counts.exportEntries = exported.entries.length;
      if (exported.channel !== options.channel)
        addDiagnostic(
          diagnostics,
          'REL007',
          null,
          null,
          `Research export channel ${exported.channel} does not match the requested ${options.channel} channel.`,
          'Export the dataset for the same channel as the release branch or stop the release.',
        );
      if (datasetIndex !== null) {
        for (const entry of exported.entries) {
          const packageVersions = datasetIndex.packages.get(entry.packageName);
          if (!packageVersions) {
            addDiagnostic(
              diagnostics,
              'REL008',
              entry.packageName,
              entry.version,
              'Exported package does not exist in the dataset.',
              'Regenerate the export from the same dataset revision used by this gate.',
            );
            continue;
          }
          if (entry.version !== null && !packageVersions.has(entry.version))
            addDiagnostic(
              diagnostics,
              'REL008',
              entry.packageName,
              entry.version,
              'Exported package/version does not exist in the dataset.',
              'Regenerate the export from the same dataset revision or add the missing accepted research.',
            );
          if (
            entry.version === null &&
            entry.versionSha256 !== null &&
            ![...packageVersions.values()].includes(entry.versionSha256)
          )
            addDiagnostic(
              diagnostics,
              'REL008',
              entry.packageName,
              null,
              'Exported version digest does not match any dataset version for that package.',
              'Regenerate the export from the same dataset revision used by this gate.',
            );
        }
      }
    }
  }

  const report: ReleaseGateReport = {
    schemaVersion: 1,
    kind: 'insights-release-gate',
    ok: diagnostics.length === 0,
    channel: options.channel ?? null,
    datasetCommit: options.datasetCommit ?? null,
    metadataVersion,
    counts,
    diagnostics,
    limitations,
  };
  return { report, exitCode: diagnostics.length === 0 ? 0 : 1 };
}

/** Stable and prerelease branches are the only channel authorities. */
export function channelForRef(ref: string): Channel | null {
  if (ref === 'refs/heads/release/main') return 'stable';
  if (ref === 'refs/heads/release/dev') return 'dev';
  return null;
}

interface ParsedArgs {
  help: boolean;
  options: ReleaseGateOptions;
}

function parseArgs(args: string[]): ParsedArgs {
  const values = new Map<string, string>();
  const allowed: Record<string, true> = {
    '--dataset': true,
    '--metadata': true,
    '--manifest': true,
    '--repository-root': true,
    '--dataset-commit': true,
    '--channel': true,
    '--ref': true,
    '--export': true,
  };
  let help = false;
  for (let index = 0; index < args.length; index++) {
    const option = args[index]!;
    if (option === '--help') {
      help = true;
      continue;
    }
    if (!Object.hasOwn(allowed, option))
      throw new UsageError(`Unknown option: ${option}`);
    const value = args[index + 1];
    if (value === undefined || value.startsWith('--'))
      throw new UsageError(`Missing value for ${option}`);
    if (values.has(option)) throw new UsageError(`Duplicate option: ${option}`);
    values.set(option, value);
    index += 1;
  }
  const channelValue = values.get('--channel');
  if (
    channelValue !== undefined &&
    channelValue !== 'stable' &&
    channelValue !== 'dev'
  )
    throw new UsageError('--channel must be "stable" or "dev"');
  let channel = channelValue as Channel | undefined;
  const ref = values.get('--ref');
  if (ref !== undefined) {
    const derived = channelForRef(ref);
    if (derived === null) {
      throw new UsageError(
        '--ref must be refs/heads/release/main or refs/heads/release/dev',
      );
    }
    if (channel !== undefined && channel !== derived) {
      throw new UsageError('--ref and --channel disagree');
    }
    channel = derived;
  }
  const datasetCommit = values.get('--dataset-commit');
  if (datasetCommit !== undefined && !fullRevision.test(datasetCommit))
    throw new UsageError(
      '--dataset-commit must be a full lowercase 40-hex commit',
    );
  return {
    help,
    options: {
      dataset: values.get('--dataset') ?? 'insights',
      metadata: values.get('--metadata') ?? 'patches-list.json',
      manifest:
        values.get('--manifest') ??
        'insights/historical/backfill-manifest.json',
      repositoryRoot: values.get('--repository-root'),
      datasetCommit,
      channel,
      exportPath: values.get('--export'),
    },
  };
}

function main(args: string[]): number {
  let parsed: ParsedArgs;
  try {
    parsed = parseArgs(args);
  } catch (error) {
    if (error instanceof UsageError) {
      process.stderr.write(`release-gate: ${error.message}\n${usage}\n`);
      return 2;
    }
    throw error;
  }
  if (parsed.help) {
    process.stdout.write(`${usage}\n`);
    return 0;
  }
  let result: ReleaseGateResult;
  try {
    result = runReleaseGate(parsed.options);
  } catch (error) {
    if (error instanceof UsageError) {
      process.stderr.write(`release-gate: ${error.message}\n${usage}\n`);
      return 2;
    }
    throw error;
  }
  process.stdout.write(`${canonicalJson(result.report)}\n`);
  return result.exitCode;
}

if (import.meta.main) {
  try {
    process.exitCode = main(process.argv.slice(2));
  } catch (error) {
    process.stderr.write(`release-gate: ${messageFor(error)}\n`);
    process.exitCode = 2;
  }
}
