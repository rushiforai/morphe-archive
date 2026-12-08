// One-job broker worker process entry.
//
// The parent writes a fixed `job.json` in the process cwd and starts this file
// with that cwd. The entry reads a bounded job file, runs exactly one
// {@link runBrokerWorkerJob} against the private Unix broker socket named in
// the job, and atomically writes `result.json` back into the same cwd.
//
// This entry is not a sandbox and does not hold a provider credential. It is
// reachable only through the attended provider's sandbox runner; the worker
// receives a broker socket path, never an API key, OMP home, or provider URL.
// Production OMP dispatch remains refused by `OMP_EXECUTION_BLOCKED`; this
// entry exists solely for the explicitly attended one-case smoke path.

import {
  lstatSync,
  mkdirSync,
  readFileSync,
  renameSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { randomUUID } from 'node:crypto';
import { join } from 'node:path';
import type { Model } from '@oh-my-pi/pi-ai';
import type {
  ProviderJobRequest,
  ProviderJobResult,
  UsageRecord,
} from '../types';
import { runBrokerWorkerJob } from './omp-broker-worker';

/** Fixed file names: the cwd is the job directory, not a caller argument. */
export const BROKER_ENTRY_JOB_FILE = 'job.json';
export const BROKER_ENTRY_RESULT_FILE = 'result.json';

/** Upper bound on one job file before parsing (packets are bounded upstream). */
export const BROKER_ENTRY_MAX_JOB_BYTES = 4 * 1024 * 1024;
/** Upper bound on the result this entry will atomically publish. */
export const BROKER_ENTRY_MAX_RESULT_BYTES = 256 * 1024;

/** Wire shape of `job.json`. Contains no credential or provider URL. */
export interface BrokerEntryJobFile {
  readonly socketPath: string;
  /** Fully resolved Mistral model descriptor from the parent's offline cache. */
  readonly model: Model;
  /** Exact `provider/model:effort` selector. */
  readonly selector: string;
  readonly request: ProviderJobRequest;
  /** Trusted parent designation; a forged file still has no credential. */
  readonly attended: true;
  readonly settlementTimeoutMs?: number;
}

/** Outcome of reading and running one entry job. */
export interface BrokerEntryOutcome {
  readonly result: ProviderJobResult;
  readonly jobDir: string;
}

/**
 * Reads `job.json` from `jobDir`, runs one broker job, and writes
 * `result.json` atomically. Read/parse failures become a fixed failed result
 * (never an echo of the file), so the parent still observes a bounded payload.
 */
export async function runBrokerEntry(
  jobDir: string,
): Promise<BrokerEntryOutcome> {
  let result: ProviderJobResult;
  try {
    const job = readEntryJob(jobDir);
    const model = resolveEntryModel(job);
    const agentDir = join(jobDir, 'agent');
    mkdirSync(agentDir, { recursive: true, mode: 0o700 });
    result = await runBrokerWorkerJob({
      model,
      selector: job.selector,
      socketPath: job.socketPath,
      agentDir,
      cwd: jobDir,
      request: job.request,
      attended: true,
      ...(job.settlementTimeoutMs === undefined
        ? {}
        : { settlementTimeoutMs: job.settlementTimeoutMs }),
    });
  } catch {
    result = failedEntryResult();
  }
  writeResultAtomically(jobDir, result);
  return { result, jobDir };
}

function readEntryJob(jobDir: string): BrokerEntryJobFile {
  const path = join(jobDir, BROKER_ENTRY_JOB_FILE);
  const info = lstatSync(path);
  if (!info.isFile() || info.isSymbolicLink()) {
    throw new Error('invalid broker job');
  }
  if (info.size > BROKER_ENTRY_MAX_JOB_BYTES) {
    throw new Error('broker job is too large');
  }
  const parsed: unknown = JSON.parse(readFileSync(path, 'utf8'));
  if (!isPlainRecord(parsed)) throw new Error('invalid broker job');
  if (parsed.attended !== true) throw new Error('broker job is not attended');
  if (
    typeof parsed.socketPath !== 'string' ||
    parsed.socketPath.length === 0 ||
    parsed.socketPath.includes('\0')
  ) {
    throw new Error('invalid broker socket');
  }
  const model = parsed.model;
  if (
    !isPlainRecord(model) ||
    model.provider !== 'mistral' ||
    typeof model.id !== 'string' ||
    model.id.length === 0 ||
    model.api !== 'openai-completions'
  ) {
    throw new Error('invalid broker model identity');
  }
  if (
    typeof parsed.selector !== 'string' ||
    parsed.selector.trim().length === 0
  ) {
    throw new Error('invalid broker selector');
  }
  if (!isPlainRecord(parsed.request)) {
    throw new Error('invalid broker request');
  }
  if (
    parsed.settlementTimeoutMs !== undefined &&
    (!Number.isFinite(parsed.settlementTimeoutMs) ||
      (parsed.settlementTimeoutMs as number) <= 0)
  ) {
    throw new Error('invalid settlement timeout');
  }
  return {
    socketPath: parsed.socketPath,
    model: model as unknown as Model,
    selector: parsed.selector,
    request: parsed.request as unknown as ProviderJobRequest,
    attended: true,
    ...(parsed.settlementTimeoutMs === undefined
      ? {}
      : { settlementTimeoutMs: parsed.settlementTimeoutMs as number }),
  };
}

function resolveEntryModel(job: BrokerEntryJobFile): Model {
  const model = job.model;
  if (
    model.provider !== 'mistral' ||
    model.id.length === 0 ||
    model.api !== 'openai-completions'
  ) {
    throw new Error('configured broker model is invalid');
  }
  return model;
}

function writeResultAtomically(
  jobDir: string,
  result: ProviderJobResult,
): void {
  const text = JSON.stringify(result);
  if (Buffer.byteLength(text, 'utf8') > BROKER_ENTRY_MAX_RESULT_BYTES) {
    throw new Error('broker result is too large');
  }
  const target = join(jobDir, BROKER_ENTRY_RESULT_FILE);
  const temporary = join(
    jobDir,
    `.${BROKER_ENTRY_RESULT_FILE}.${process.pid}.${randomUUID()}.tmp`,
  );
  try {
    writeFileSync(temporary, text, { mode: 0o600, flag: 'wx' });
    renameSync(temporary, target);
  } catch (error) {
    try {
      rmSync(temporary, { force: true });
    } catch {
      // Preserve the original write/rename failure.
    }
    throw error;
  }
}

function failedEntryResult(): ProviderJobResult {
  return {
    status: 'failed',
    terminal: false,
    rawOutput: null,
    usage: zeroUsage(),
    resolvedModel: null,
    error: 'worker job is unreadable or invalid',
  };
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

function isPlainRecord(value: unknown): value is Record<string, unknown> {
  return value !== null && typeof value === 'object' && !Array.isArray(value);
}

async function main(): Promise<void> {
  try {
    await runBrokerEntry(process.cwd());
  } catch {
    // The parent reports a fixed spawn/result-read failure; never echo job or
    // provider content that may quote evidence or credential-shaped text.
    process.exitCode = 1;
  }
}

// Run only as the spawned sandbox worker; tests import runBrokerEntry.
if (import.meta.main) await main();
