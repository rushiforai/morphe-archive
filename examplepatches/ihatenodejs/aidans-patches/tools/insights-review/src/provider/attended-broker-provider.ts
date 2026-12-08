// Operator-attended brokered OMP provider (one explicit smoke run).
//
// This factory is wired only into `benchmark --mode attended-smoke` for an
// `omp` config. Production dispatch (`createOmpProvider`) and the ordinary
// worker entry remain unconditionally refused by `OMP_EXECUTION_BLOCKED`.
//
// Per run the provider:
//   1. resolves the exact configured Mistral model from the operator's
//      offline models.db cache (no bundled fallback, discovery, or network);
//   2. reads exactly one enabled `login` API key from the trusted local OMP
//      auth storage, under the operator's attended authorization;
//   3. starts the credential-holding broker with the injected upstream fetch;
//   4. builds the default-deny broker sandbox profile and probes it (broker
//      Unix socket reachable, loopback TCP denied);
//   5. writes a credential-free `job.json` and runs the sandboxed worker;
//   6. enforces wall time, reads a bounded `result.json`, and cleans up the
//      broker and job directory.
//
// The model call happens only in step 3's upstream fetch, from the broker
// process/in-memory closure. The worker sees only a Unix socket path.

import {
  existsSync,
  lstatSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  realpathSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { join, resolve } from 'node:path';
import type { Model } from '@oh-my-pi/pi-ai';
import type { AuthStorage } from '@oh-my-pi/pi-coding-agent/session/auth-storage';
import type {
  ProviderJobRequest,
  ProviderJobResult,
  ReviewConfig,
  ReviewProvider,
  UsageRecord,
} from '../types';
import { resolveMistralBrokerCredential } from './mistral-broker-credentials';
import { startMistralBroker, type MistralBroker } from './mistral-broker';
import { MISTRAL_PROVIDER_ID } from './omp-mistral';
import {
  runLinuxHandoff,
  validateLinuxHandoffProvision,
  type LinuxHandoffOptions,
} from './linux-handoff';
import {
  BROKER_ENTRY_JOB_FILE,
  BROKER_ENTRY_RESULT_FILE,
  type BrokerEntryJobFile,
} from './omp-broker-entry';
import { resolveBrokerSelector } from './omp-broker-session';
import {
  interpretWorkerTermination,
  redactDiagnostic,
  type OmpBenchmarkAuthorization,
  type WorkerTermination,
} from './omp';
import {
  buildBrokerSandboxProfile,
  probeBrokerSandbox,
  runBrokerSandboxedWorker,
  type BrokerSandboxProbeOptions,
  type BrokerSandboxProbeResult,
  type BrokerSandboxWorkerPlan,
  type BrokerSandboxWorkerResult,
} from './sandbox-profile-broker';

/** Parent-side bounded read of the worker's result file. */
export const ATTENDED_MAX_RESULT_BYTES = 256 * 1024;
/** Cleanup-only bound after a wall-time cancellation. Not a model deadline. */
export const ATTENDED_CLEANUP_TIMEOUT_MS = 5_000;

const ISO_8601_TIMESTAMP =
  /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d+)?(?:Z|[+-]\d{2}:\d{2})$/;

/** Credential held only by the broker start call, then closed/forgotten. */
export interface AttendedBrokerCredential {
  readonly apiKey: string;
  close(): void | Promise<void>;
}

/** Injectable seams for offline end-to-end tests; production omits these. */
export interface AttendedBrokerProviderDeps {
  /** Real upstream `fetch`; the only place a model request is made. */
  readonly upstreamFetch?: typeof globalThis.fetch;
  /** Defaults to the trusted local OMP AuthStorage. */
  readonly resolveCredential?: (
    auth: OmpBenchmarkAuthorization,
  ) => Promise<AttendedBrokerCredential> | AttendedBrokerCredential;
  readonly startBroker?: typeof startMistralBroker;
  readonly probeSandbox?: (
    options: BrokerSandboxProbeOptions,
  ) => Promise<BrokerSandboxProbeResult> | BrokerSandboxProbeResult;
  readonly runSandboxedWorker?: (
    plan: BrokerSandboxWorkerPlan,
  ) => Promise<BrokerSandboxWorkerResult>;
  /** Injected offline model resolver; defaults to the local `models.db` cache. */
  readonly resolveModel?: (
    selector: string,
  ) => Model | undefined | Promise<Model | undefined>;
  readonly workspaceRoot?: string;
  readonly bunPath?: string;
  readonly entryPath?: string;
  readonly sandboxExecPath?: string;
  readonly brokerParentDirectory?: string;
  /** Operator agent directory; defaults to the SDK-discovered agent dir. */
  readonly agentDir?: string;
  /** Explicit model cache database path; defaults to `<agentDir>/models.db`. */
  readonly modelsCachePath?: string;
  /** Test seam for the local auth database path. */
  readonly authStoragePath?: string;
  /** Explicitly provisioned Linux identities, sudo policy and immutable code. */
  readonly linuxHandoff?: Omit<
    LinuxHandoffOptions,
    'brokerSocketPath' | 'job' | 'timeoutMs' | 'signal'
  >;
  /** Offline test seam; production uses the real identity-changing handoff. */
  readonly runLinuxHandoff?: typeof runLinuxHandoff;
}

/**
 * Selects exactly one enabled `mistral` `login` API-key row. The operator's
 * attended authorization is the attestation that this row is the intended
 * Mistral Vibe login; billing identity still requires independent verification.
 */
export function selectAttendedMistralCredential(storage: AuthStorage): {
  apiKey: string;
  credentialId: number;
  billing: 'unverified';
} {
  let rows;
  try {
    rows = storage.credentials.list(MISTRAL_PROVIDER_ID);
  } catch {
    throw new Error('Mistral credential storage is unavailable');
  }
  const eligible = rows.filter(
    (row) =>
      row.provider === MISTRAL_PROVIDER_ID &&
      row.disabledCause === null &&
      row.credential.type === 'api_key' &&
      row.credential.source === 'login',
  );
  if (eligible.length !== 1) {
    throw new Error(
      'attended Mistral execution requires exactly one enabled login API key ' +
        `in operator auth storage (found ${eligible.length})`,
    );
  }
  const row = eligible[0]!;
  const selected = resolveMistralBrokerCredential(storage, {
    provider: 'mistral',
    source: 'login',
    credentialId: row.id,
    vibeLoginAttested: true,
  });
  return {
    apiKey: selected.apiKey,
    credentialId: row.id,
    billing: selected.billing,
  };
}

/**
 * Creates the attended provider. It performs no credential read, broker start,
 * probe, or network call; those happen per `run`.
 */
export async function createAttendedBrokerProvider(
  config: ReviewConfig,
  auth: OmpBenchmarkAuthorization,
  deps: AttendedBrokerProviderDeps = {},
): Promise<ReviewProvider> {
  if (config.provider.kind !== 'omp') {
    throw new Error('attended broker provider requires an omp config');
  }
  validateAttendedAuthorization(auth);
  if (deps.linuxHandoff !== undefined && deps.runLinuxHandoff === undefined) {
    validateLinuxHandoffProvision(deps.linuxHandoff);
    if (deps.brokerParentDirectory === undefined)
      throw new Error('Linux handoff requires a provisioned broker parent');
    const parent = deps.brokerParentDirectory;
    if (resolve(parent) !== parent || realpathSync(parent) !== parent)
      throw new Error('invalid Linux broker parent');
    const info = lstatSync(parent);
    if (
      !info.isDirectory() ||
      info.uid !== process.getuid?.() ||
      (info.mode & 0o022) !== 0
    )
      throw new Error('invalid Linux broker parent');
  }

  const workspaceRoot =
    deps.workspaceRoot ?? realpathSync(join(import.meta.dir, '..', '..'));
  const bunPath = deps.bunPath ?? realpathSync(process.execPath);
  const entryPath =
    deps.entryPath ??
    realpathSync(join(import.meta.dir, 'omp-broker-entry.ts'));
  const requestedParent = resolve(
    deps.brokerParentDirectory ?? config.provider.workDir,
  );
  const upstreamFetch = deps.upstreamFetch ?? globalThis.fetch;
  const resolveCredential =
    deps.resolveCredential ??
    (async () =>
      loadLocalMistralCredential(
        deps.agentDir ?? (await discoverLocalAgentDir()),
        deps.authStoragePath,
      ));
  const startBroker = deps.startBroker ?? startMistralBroker;
  const probeSandbox = deps.probeSandbox ?? probeBrokerSandbox;
  const runSandboxedWorker =
    deps.runSandboxedWorker ?? runBrokerSandboxedWorker;
  const resolveModel =
    deps.resolveModel ??
    (async (selector: string) =>
      resolveCachedMistralModel(selector, {
        agentDir: deps.agentDir ?? (await discoverLocalAgentDir()),
        ...(deps.modelsCachePath === undefined
          ? {}
          : { cacheDbPath: deps.modelsCachePath }),
      }));

  const active = new Set<AbortController>();
  let disposed = false;

  return {
    kind: 'omp',
    async run(request: ProviderJobRequest): Promise<ProviderJobResult> {
      if (disposed) return failedResult(request, 'provider is disposed');
      const selector = config.provider.roles[request.role]?.selector;
      if (typeof selector !== 'string' || selector.length === 0) {
        return failedResult(
          request,
          `no model selector configured for role ${request.role}`,
        );
      }
      let model: Model | undefined;
      try {
        model = await resolveModel(selector);
        if (model === undefined) {
          return failedResult(
            request,
            'configured selector does not resolve to a Mistral model in the offline cache',
            selector,
          );
        }
        // Validates the exact `provider/model:effort` identity up front.
        resolveBrokerSelector(selector, model);
      } catch (error) {
        return failedResult(
          request,
          redactDiagnostic(
            error instanceof Error ? error.message : String(error),
          ) ?? 'invalid attended selector',
          selector,
        );
      }
      const wallTimeMs = request.limits.wallTimeMs;
      if (!Number.isFinite(wallTimeMs) || wallTimeMs <= 0) {
        return failedResult(
          request,
          'wall time limit must be a positive number of milliseconds',
          selector,
        );
      }
      const maxRequests = Number.isFinite(request.limits.maxRequests)
        ? Math.max(0, Math.floor(request.limits.maxRequests))
        : 0;

      const controller = new AbortController();
      active.add(controller);
      let credential: AttendedBrokerCredential | undefined;
      let broker: MistralBroker | undefined;
      let jobDir: string | undefined;
      try {
        credential = await resolveCredential(auth);
        if (
          typeof credential.apiKey !== 'string' ||
          credential.apiKey.length === 0
        ) {
          throw new Error('selected Mistral credential is empty');
        }
        if (deps.linuxHandoff === undefined) {
          mkdirSync(requestedParent, { recursive: true, mode: 0o700 });
        }
        // Linux requires an existing broker parent traversable by the worker.
        const brokerParentDirectory = realpathSync(requestedParent);
        let brokerDirectory = brokerParentDirectory;
        if (deps.linuxHandoff === undefined) {
          // Keep the broker socket and the writable job directory disjoint: the
          // Seatbelt profile grants each separately and refuses nested grants.
          brokerDirectory = join(brokerParentDirectory, 'broker');
          const jobParent = join(brokerParentDirectory, 'jobs');
          mkdirSync(brokerDirectory, { recursive: true, mode: 0o700 });
          mkdirSync(jobParent, { recursive: true, mode: 0o700 });
          jobDir = mkdtempSync(join(jobParent, 'job-'));
        }
        broker = await startBroker({
          model: model.id,
          apiKey: credential.apiKey,
          fetch: upstreamFetch,
          parentDirectory: brokerDirectory,
          upstreamIdleTimeoutMs: null,
          signal: controller.signal,
          ...(deps.linuxHandoff === undefined
            ? {}
            : { workerGroup: { gid: deps.linuxHandoff.workerGid } }),
        });
        // The broker closure owns the key now; close the credential database
        // before any worker exists.
        try {
          await credential.close();
        } catch {
          // Closing storage is best-effort; the broker already has its copy.
        }
        credential = undefined;

        const socketPath = broker.socketPath;
        if (deps.linuxHandoff !== undefined) {
          const job: BrokerEntryJobFile = {
            socketPath,
            model: modelForWorkerJob(model),
            selector,
            request,
            attended: true,
          };
          const running = (deps.runLinuxHandoff ?? runLinuxHandoff)({
            ...deps.linuxHandoff,
            brokerSocketPath: socketPath,
            timeoutMs: wallTimeMs,
            signal: controller.signal,
            job,
          });
          let termination: WorkerTermination;
          try {
            const raced = await runWithinWallTime(
              running,
              wallTimeMs,
              controller,
            );
            if (raced.kind === 'timeout') {
              await awaitCleanup(running);
              termination = { kind: 'timeout' };
            } else if (
              raced.result.termination.timedOut ||
              raced.result.termination.cancelled
            ) {
              termination = { kind: 'timeout' };
            } else if (
              raced.result.termination.error !== null ||
              raced.result.termination.code !== 0
            ) {
              termination = {
                kind: 'exit',
                exitCode: raced.result.termination.code,
              };
            } else if (raced.result.result === null) {
              termination = { kind: 'missing-result' };
            } else {
              termination = { kind: 'payload', payload: raced.result.result };
            }
          } catch {
            return failedResult(
              request,
              'Linux worker handoff failed',
              selector,
              1,
              true,
            );
          }
          return interpretWorkerTermination(termination, {
            role: request.role,
            selector,
            wallTimeMs,
            maxRequests,
          });
        }
        if (jobDir === undefined)
          throw new Error('missing attended job directory');
        const profile = buildBrokerSandboxProfile({
          jobDir,
          workspaceRoot,
          brokerSocketPath: socketPath,
          bunPath,
        }).profile;
        const probe = await probeSandbox({
          profile,
          jobDir,
          brokerSocketPath: socketPath,
          bunPath,
          ...(deps.sandboxExecPath === undefined
            ? {}
            : { sandboxExecPath: deps.sandboxExecPath }),
          timeoutMs: Math.min(wallTimeMs, 10_000),
        });
        if (probe.status !== 'restricted') {
          return failedResult(
            request,
            `broker sandbox probe did not pass (status ${probe.status}): ${
              probe.failures.join('; ') || 'no reasons reported'
            }`,
            selector,
          );
        }

        const jobFile: BrokerEntryJobFile = {
          socketPath,
          model: modelForWorkerJob(model),
          selector,
          request,
          attended: true,
        };
        writeFileSync(
          join(jobDir, BROKER_ENTRY_JOB_FILE),
          JSON.stringify(jobFile),
          { mode: 0o600, flag: 'wx' },
        );

        const workerPlan: BrokerSandboxWorkerPlan = {
          profile,
          jobDir,
          brokerSocketPath: socketPath,
          bunPath,
          entryPath,
          wallTimeMs,
          signal: controller.signal,
          ...(deps.sandboxExecPath === undefined
            ? {}
            : { sandboxExecPath: deps.sandboxExecPath }),
        };
        const running = runSandboxedWorker(workerPlan);
        const raced = await runWithinWallTime(running, wallTimeMs, controller);
        let termination: WorkerTermination;
        if (raced.kind === 'timeout') {
          await awaitCleanup(running);
          termination = { kind: 'timeout' };
        } else if (raced.result.error !== null) {
          return failedResult(
            request,
            redactDiagnostic(raced.result.error) ?? 'sandboxed worker failed',
            selector,
            1,
            true,
          );
        } else if (raced.result.timedOut || raced.result.cancelled) {
          termination = { kind: 'timeout' };
        } else if (raced.result.exitCode !== 0) {
          termination = {
            kind: 'exit',
            exitCode: raced.result.exitCode,
          };
        } else {
          termination = readBoundedResult(
            join(jobDir, BROKER_ENTRY_RESULT_FILE),
          );
        }
        return interpretWorkerTermination(termination, {
          role: request.role,
          selector,
          wallTimeMs,
          maxRequests,
        });
      } catch (error) {
        return failedResult(
          request,
          redactDiagnostic(
            error instanceof Error ? error.message : String(error),
          ) ?? 'attended broker run failed',
          selector,
        );
      } finally {
        active.delete(controller);
        if (credential !== undefined) {
          try {
            await credential.close();
          } catch {
            // Preserve the run outcome.
          }
        }
        if (broker !== undefined) {
          try {
            await broker.close();
          } catch {
            // Preserve the run outcome.
          }
        }
        if (jobDir !== undefined) {
          try {
            rmSync(jobDir, { recursive: true, force: true });
          } catch {
            // Preserve the run outcome.
          }
        }
      }
    },
    async dispose(): Promise<void> {
      disposed = true;
      for (const controller of active) {
        controller.abort();
      }
      active.clear();
    },
  };
}

function validateAttendedAuthorization(auth: OmpBenchmarkAuthorization): void {
  if (
    auth === null ||
    typeof auth !== 'object' ||
    auth.kind !== 'operator-attended-benchmark' ||
    typeof auth.authorizedAtIso !== 'string' ||
    !ISO_8601_TIMESTAMP.test(auth.authorizedAtIso) ||
    Number.isNaN(Date.parse(auth.authorizedAtIso))
  ) {
    throw new Error(
      'attended broker provider requires explicit operator attendance',
    );
  }
}

export interface CachedMistralModelOptions {
  agentDir: string;
  cacheDbPath?: string;
}

/**
 * Resolves one exact Mistral model from the operator's offline
 * `<agentDir>/models.db` discovery cache. No models.yml, credential, or
 * network access participates; a missing cache/database/model fails closed.
 */
export async function resolveCachedMistralModel(
  selector: string,
  options: CachedMistralModelOptions,
): Promise<Model | undefined> {
  const colon = selector.indexOf(':');
  const identity = colon === -1 ? selector : selector.slice(0, colon);
  const slash = identity.indexOf('/');
  if (slash <= 0 || slash === identity.length - 1) return undefined;
  const provider = identity.slice(0, slash);
  const id = identity.slice(slash + 1);
  if (provider !== MISTRAL_PROVIDER_ID) return undefined;
  const cacheDbPath =
    options.cacheDbPath ?? join(options.agentDir, 'models.db');
  if (!existsSync(cacheDbPath)) return undefined;

  // Lazy SDK boundary: importing the coding agent at module load would make
  // every consumer pay for it even when the cache path is never used.
  const sdk = await import('@oh-my-pi/pi-coding-agent');
  const { AuthStorage, SqliteAuthCredentialStore } =
    await import('@oh-my-pi/pi-ai/auth-storage');
  const { Database } = await import('bun:sqlite');
  const auth = new AuthStorage(
    new SqliteAuthCredentialStore(new Database(':memory:')),
  );
  try {
    const registry = new sdk.ModelRegistry(
      auth,
      join(options.agentDir, 'models.yml'),
      {
        settings: sdk.Settings.isolated({}),
        ignoreLocalModelConfig: true,
        cacheDbPath,
        fetch: () => {
          throw new Error('offline model cache resolution cannot fetch');
        },
      },
    );
    await registry.refresh('offline');
    return registry.find(provider, id);
  } finally {
    auth.close();
  }
}

async function discoverLocalAgentDir(): Promise<string> {
  // The SDK owns the default agent-dir resolution (OMP_HOME and overrides).
  // Keep this lazy so a caller that injects both model and credential seams
  // never loads the coding agent.
  const sdk = await import('@oh-my-pi/pi-coding-agent');
  return sdk.Settings.isolated({}).getAgentDir();
}

async function loadLocalMistralCredential(
  agentDir: string,
  dbPath?: string,
): Promise<AttendedBrokerCredential> {
  // Production uses OMP's own discovery so encrypted local auth and an
  // explicitly configured auth broker resolve consistently. A test seam may
  // pass a plain SQLite path instead.
  const sdk = await import('@oh-my-pi/pi-coding-agent');
  const storage =
    dbPath === undefined
      ? await sdk.discoverAuthStorage(agentDir)
      : await (
          await import('@oh-my-pi/pi-coding-agent/session/auth-storage')
        ).AuthStorage.create(dbPath);
  try {
    const selected = selectAttendedMistralCredential(storage);
    return {
      apiKey: selected.apiKey,
      close: () => storage.close(),
    };
  } catch (error) {
    try {
      storage.close();
    } catch {
      // Preserve the selection error.
    }
    throw error;
  }
}

type WallTimeRace<T> = { kind: 'result'; result: T } | { kind: 'timeout' };

/**
 * Races one worker run against its wall time. On timeout the shared
 * cancellation controller is aborted and the runner gets a bounded cleanup
 * window; this is not a model or token deadline.
 */
async function runWithinWallTime<T>(
  running: Promise<T>,
  wallTimeMs: number,
  controller: AbortController,
): Promise<WallTimeRace<T>> {
  const { promise, resolve } = Promise.withResolvers<WallTimeRace<T>>();
  const timer = setTimeout(() => {
    resolve({ kind: 'timeout' });
    controller.abort();
  }, wallTimeMs);
  if (typeof timer.unref === 'function') timer.unref();
  try {
    return await Promise.race([
      running.then((result) => ({ kind: 'result' as const, result })),
      promise,
    ]);
  } finally {
    clearTimeout(timer);
    // A runner that loses the race may still reject; keep that unhandled-safe.
    void running.catch(() => {});
  }
}

/** Cleanup-only wait after a wall-time abort; never a completion deadline. */
async function awaitCleanup(running: Promise<unknown>): Promise<void> {
  const { promise, resolve } = Promise.withResolvers<void>();
  const timer = setTimeout(resolve, ATTENDED_CLEANUP_TIMEOUT_MS);
  if (typeof timer.unref === 'function') timer.unref();
  try {
    await Promise.race([
      running.then(
        () => undefined,
        () => undefined,
      ),
      promise,
    ]);
  } finally {
    clearTimeout(timer);
  }
}

function readBoundedResult(path: string): WorkerTermination {
  try {
    const info = lstatSync(path);
    if (!info.isFile() || info.isSymbolicLink()) {
      return { kind: 'missing-result' };
    }
    if (info.size > ATTENDED_MAX_RESULT_BYTES) {
      return { kind: 'oversized-result', bytes: info.size };
    }
    const parsed: unknown = JSON.parse(readFileSync(path, 'utf8'));
    return { kind: 'payload', payload: parsed };
  } catch {
    // Parse/read errors may quote provider output; report a fixed loss.
    return { kind: 'missing-result' };
  }
}

/**
 * Strips credential-bearing model fields before they cross into the worker
 * job file. The worker re-applies the exact Vibe User-Agent and metadata;
 * provider config headers are never needed over the broker socket.
 */
function modelForWorkerJob(model: Model): Model {
  const clone = { ...model } as Record<string, unknown>;
  delete clone.headers;
  delete clone.apiKey;
  delete clone.authHeader;
  // The session rewrites the base URL to the broker sentinel; the worker never
  // needs the public provider origin.
  delete clone.baseUrl;
  return clone as unknown as Model;
}

function zeroUsage(): UsageRecord {
  return {
    requests: 0,
    inputTokens: 0,
    outputTokens: 0,
    cacheReadTokens: 0,
    cacheWriteTokens: 0,
    reasoningTokens: 0,
    totalTokens: 0,
    toolCalls: 0,
    costUsd: null,
    costUnknown: true,
  };
}

const USAGE_LOWER_BOUND_NOTE =
  'usage counters are a lower bound, not a measured total';

function failedResult(
  request: ProviderJobRequest,
  error: string,
  selector = '',
  requests = 0,
  lowerBound = false,
): ProviderJobResult {
  const usage = zeroUsage();
  usage.requests = requests;
  return {
    status: 'failed',
    terminal: false,
    rawOutput: null,
    usage,
    resolvedModel: {
      role: request.role,
      selector,
      modelId: null,
      usedFallback: false,
    },
    error: lowerBound ? `${error}; ${USAGE_LOWER_BOUND_NOTE}` : error,
  };
}
