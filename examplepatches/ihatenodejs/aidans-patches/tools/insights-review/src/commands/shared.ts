// Shared command plumbing: option parsing, dependency seams, discovery request
// construction, and the zero-model provider used by dry runs.

import type { LinuxHandoffOperatorConfig } from '../provider/linux-handoff-config';
import { readFileSync, readdirSync } from 'node:fs';
import { join } from 'node:path';
import { assertFullCommit } from '../git';
import type { OmpBenchmarkAuthorization } from '../provider/omp';
import type { SandboxProbeReport, WorkerProfilePaths } from '../sandbox-probe';
import {
  assertSafeRootPath,
  assertSha256Hex,
  assertTaskKey,
  sha256Hex,
} from '../paths';
import { EXIT_USAGE } from '../types';
import type {
  DiscoveryRequest,
  DiscoveryResult,
  OutputValidator,
  PacketBuilder,
  PlannedTask,
  ProviderJobResult,
  ReviewConfig,
  ReviewProvider,
  ReviewStorage,
  RunEvent,
  RunReport,
} from '../types';

export class UsageError extends Error {
  readonly exitCode = EXIT_USAGE;
}

export interface CommandIo {
  out(text: string): void;
  err(text: string): void;
}

export interface ControllerOptions {
  config: ReviewConfig;
  storage: ReviewStorage;
  tasks: PlannedTask[];
  provider: ReviewProvider;
  buildPacket: PacketBuilder;
  validateOutput: OutputValidator;
  dryRun: boolean;
  onEvent?: (event: RunEvent) => void;
}

/** Every external module is injected so command tests use fakes without the real provider. */
export interface CommandDeps {
  loadConfig(path?: string): ReviewConfig;
  discover(
    request: DiscoveryRequest,
  ): Promise<DiscoveryResult> | DiscoveryResult;
  createStorage(path: string): Promise<ReviewStorage> | ReviewStorage;
  runController(options: ControllerOptions): Promise<RunReport>;
  /**
   * Canonical document validation for `backfill --mode apply`. Returns
   * dataset-relative reasons; omitted callers fall back to the repo script.
   */
  validateDocuments?: (
    datasetRoot: string,
    documents: Array<{ path: string; document: unknown }>,
  ) => { ok: boolean; reasons: string[] };
  buildPacket: PacketBuilder;
  validateOutput: OutputValidator;
  createFakeProvider(
    options?: unknown,
  ): Promise<ReviewProvider> | ReviewProvider;
  createOmpProvider(config: ReviewConfig): Promise<ReviewProvider>;
  /** Attended benchmark adapter; wired only for the benchmark command. */
  createOmpBenchmarkProvider(
    config: ReviewConfig,
    auth: OmpBenchmarkAuthorization,
  ): Promise<ReviewProvider>;
  /**
   * Explicitly attended, broker-sandboxed one-case adapter. Wired only for
   * `benchmark --mode attended-smoke`; never used by collect or production.
   */
  createAttendedBrokerProvider(
    config: ReviewConfig,
    auth: OmpBenchmarkAuthorization,
    linux?: LinuxHandoffOperatorConfig,
  ): Promise<ReviewProvider>;
  /** Applies the exact worker-profile SBPL text; wired only for benchmark. */
  runWorkerProfileProbe(
    profile: string,
    paths: WorkerProfilePaths,
    options: { canaryRuntime: string },
  ): SandboxProbeReport | Promise<SandboxProbeReport>;
  nowMs(): number;
  io: CommandIo;
}

export interface CommandOutcome {
  result: unknown;
  exitCode?: number;
}

export interface OptionSpec {
  values?: string[];
  flags?: string[];
  /** Repeatable value options; every occurrence is retained in order. */
  lists?: string[];
}

export interface ParsedOptions {
  values: Map<string, string>;
  flags: Set<string>;
  lists: Map<string, string[]>;
}

/** Parse `--flag` and `--value <v>` options; `--config` is accepted everywhere. */
export function parseOptions(args: string[], spec: OptionSpec): ParsedOptions {
  const valueNames = new Set([...(spec.values ?? []), '--config']);
  const flagNames = new Set(spec.flags ?? []);
  const listNames = new Set(spec.lists ?? []);
  const values = new Map<string, string>();
  const flags = new Set<string>();
  const lists = new Map<string, string[]>();
  for (let index = 0; index < args.length; index++) {
    const option = args[index]!;
    if (!option.startsWith('--')) {
      throw new UsageError(`unexpected argument: ${option}`);
    }
    if (
      !valueNames.has(option) &&
      !flagNames.has(option) &&
      !listNames.has(option)
    ) {
      throw new UsageError(`unknown option: ${option}`);
    }
    if (flagNames.has(option)) {
      if (flags.has(option))
        throw new UsageError(`duplicate option: ${option}`);
      flags.add(option);
      continue;
    }
    const value = args[index + 1];
    if (value === undefined || value.startsWith('--')) {
      throw new UsageError(`missing value for ${option}`);
    }
    index += 1;
    if (listNames.has(option)) {
      const list = lists.get(option) ?? [];
      list.push(value);
      lists.set(option, list);
      continue;
    }
    if (values.has(option)) throw new UsageError(`duplicate option: ${option}`);
    values.set(option, value);
  }
  return { values, flags, lists };
}

export function requiredValue(options: ParsedOptions, name: string): string {
  const value = options.values.get(name);
  if (value === undefined) throw new UsageError(`${name} is required`);
  return value;
}

export function requireFlag(options: ParsedOptions, name: string): void {
  if (!options.flags.has(name)) throw new UsageError(`${name} is required`);
}

/** Reclassify plain validation failures from CLI-supplied values as usage errors. */
export function asUsage<T>(action: () => T): T {
  try {
    return action();
  } catch (error) {
    if (error instanceof UsageError) throw error;
    throw new UsageError(
      error instanceof Error ? error.message : String(error),
    );
  }
}

/**
 * Policy digests are content hashes, not fixed revision markers. Both enter
 * task identity, so editing a prompt or the output schema changes task keys
 * and forces re-review instead of reusing an accepted result.
 *
 * `promptPolicyDigest` canonical preimage: for every regular `*.md` file in
 * `prompts/` except `output-schema.md`, in ascending basename order, append the
 * file basename as UTF-8, a NUL byte, the exact file bytes, and a trailing NUL
 * byte. The preimage is hashed with SHA-256; basenames keep the input
 * unambiguous when files are added, removed, renamed, or reordered.
 *
 * `schemaPolicyDigest` is SHA-256 over the exact bytes of
 * `prompts/output-schema.md`.
 *
 * The prompt directory is resolved relative to this module (`src/commands/`),
 * which is stable regardless of the process cwd. Missing files or a missing
 * directory fail closed at load time; there is no fallback marker. CLI flags
 * remain explicit operator overrides.
 */
export const REVIEW_METHODOLOGY_VERSION = '1';

const PROMPTS_DIR = join(import.meta.dir, '../../prompts');
const SCHEMA_PROMPT_FILE = 'output-schema.md';

function readPromptFile(name: string): Uint8Array {
  try {
    return readFileSync(join(PROMPTS_DIR, name));
  } catch (error) {
    throw new Error(
      `Cannot read review prompt policy file ${join(PROMPTS_DIR, name)}: ${(error as Error).message}`,
    );
  }
}

function computePromptPolicyDigest(): string {
  let names: string[];
  try {
    names = readdirSync(PROMPTS_DIR, { withFileTypes: true })
      .filter(
        (entry) =>
          entry.isFile() &&
          entry.name.endsWith('.md') &&
          entry.name !== SCHEMA_PROMPT_FILE,
      )
      .map((entry) => entry.name)
      .sort();
  } catch (error) {
    throw new Error(
      `Cannot read review prompt policy directory ${PROMPTS_DIR}: ${(error as Error).message}`,
    );
  }
  if (names.length === 0) {
    throw new Error(
      `Review prompt policy directory ${PROMPTS_DIR} contains no policy prompts`,
    );
  }
  const chunks: Uint8Array[] = [];
  for (const name of names) {
    chunks.push(
      new TextEncoder().encode(name),
      new Uint8Array([0]),
      readPromptFile(name),
      new Uint8Array([0]),
    );
  }
  const preimage = new Uint8Array(
    chunks.reduce((total, chunk) => total + chunk.byteLength, 0),
  );
  let offset = 0;
  for (const chunk of chunks) {
    preimage.set(chunk, offset);
    offset += chunk.byteLength;
  }
  return sha256Hex(preimage);
}

export const DEFAULT_PROMPT_POLICY_DIGEST = computePromptPolicyDigest();
export const DEFAULT_SCHEMA_POLICY_DIGEST = sha256Hex(
  readPromptFile(SCHEMA_PROMPT_FILE),
);

export interface DiscoveryOverrides {
  datasetPath?: string;
  manifestPath?: string;
  baseRevision?: string;
  headRevision?: string;
  repositoryRoot?: string;
  methodologyVersion?: string;
  promptPolicyDigest?: string;
  schemaPolicyDigest?: string;
  knownAcceptedKeys?: string[];
  acceptedModels?: DiscoveryRequest['acceptedModels'];
  nowMs: number;
}

/** Build the frozen DiscoveryRequest, rejecting incomplete revision triples. */
export function buildDiscoveryRequest(
  config: ReviewConfig,
  overrides: DiscoveryOverrides,
): DiscoveryRequest {
  const base = overrides.baseRevision;
  const head = overrides.headRevision;
  const repositoryRoot = overrides.repositoryRoot;
  if ([base, head, repositoryRoot].some((value) => value !== undefined)) {
    if ([base, head, repositoryRoot].some((value) => value === undefined)) {
      throw new UsageError(
        '--base, --head, and --repository-root are required together',
      );
    }
    assertFullCommit(base!);
    assertFullCommit(head!);
  }
  const methodologyVersion =
    overrides.methodologyVersion ?? REVIEW_METHODOLOGY_VERSION;
  if (methodologyVersion.length === 0 || methodologyVersion.length > 64) {
    throw new UsageError('--methodology-version must be 1..64 characters');
  }
  const known = [...new Set(overrides.knownAcceptedKeys ?? [])].sort();
  for (const key of known) assertTaskKey(key);
  return {
    datasetPath: assertSafeRootPath(
      overrides.datasetPath ?? config.datasetPath,
      '--dataset',
    ),
    manifestPath: assertSafeRootPath(
      overrides.manifestPath ?? config.manifestPath,
      '--manifest',
    ),
    ...(base !== undefined
      ? {
          baseRevision: base,
          headRevision: head!,
          repositoryRoot: assertSafeRootPath(
            repositoryRoot!,
            '--repository-root',
          ),
        }
      : {}),
    methodologyVersion,
    promptPolicyDigest: assertSha256Hex(
      overrides.promptPolicyDigest ?? DEFAULT_PROMPT_POLICY_DIGEST,
      '--prompt-policy-digest',
    ),
    schemaPolicyDigest: assertSha256Hex(
      overrides.schemaPolicyDigest ?? DEFAULT_SCHEMA_POLICY_DIGEST,
      '--schema-policy-digest',
    ),
    knownAcceptedKeys: known,
    ...(config.artifacts
      ? { artifactEvidencePath: config.artifacts.evidencePath }
      : {}),
    roleSelectors: {
      extractor: {
        ...config.provider.roles.extractor,
        ...(config.provider.roles.extractor.fallbacks
          ? { fallbacks: [...config.provider.roles.extractor.fallbacks] }
          : {}),
      },
      analyst: {
        ...config.provider.roles.analyst,
        ...(config.provider.roles.analyst.fallbacks
          ? { fallbacks: [...config.provider.roles.analyst.fallbacks] }
          : {}),
      },
      reviewer: {
        ...config.provider.roles.reviewer,
        ...(config.provider.roles.reviewer.fallbacks
          ? { fallbacks: [...config.provider.roles.reviewer.fallbacks] }
          : {}),
      },
    },
    ...(overrides.acceptedModels !== undefined
      ? { acceptedModels: overrides.acceptedModels }
      : {}),
    nowMs: overrides.nowMs,
  };
}

/** Provider placeholder for dry runs: never called, never authenticates. */
export function createInertProvider(): ReviewProvider {
  return {
    kind: 'fake',
    async run(): Promise<ProviderJobResult> {
      throw new Error(
        'provider disabled: dry runs and plans never call a provider',
      );
    },
    async dispose(): Promise<void> {
      // Nothing to release.
    },
  };
}

/** Accepted task keys known to the disposable ledger. */
export function acceptedTaskKeys(storage: ReviewStorage): string[] {
  return storage
    .listTasks('completed-accepted')
    .map((task) => task.taskKey)
    .sort();
}
