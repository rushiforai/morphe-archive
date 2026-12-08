// `run --app <pkg>` / `run --pending`: the only command that can invoke a
// configured provider. All scheduling, budget, lease and validation policy is
// owned by the controller; this module only wires the frozen seams.

import {
  closeSync,
  constants,
  fstatSync,
  lstatSync,
  openSync,
  readSync,
  realpathSync,
} from 'node:fs';
import { dirname, resolve } from 'node:path';
import {
  evaluateBenchmarkGate,
  evaluateBenchmarkWaivers,
  replayedBenchmarkSelectors,
} from '../benchmark';
import {
  MAX_BENCHMARK_COLLECTION_BYTES,
  isPrivateBenchmarkAttestationBundle,
  verifyPrivateBenchmarkAttestation,
} from '../benchmark-runner';
import type { PrivateBenchmarkAttestationBundle } from '../benchmark-runner';
import { assertAndroidPackageName, isPlainObject, sha256Hex } from '../paths';
import { canonicalJson } from '../publisher';
import { EXIT_INCOMPLETE, EXIT_OK } from '../types';
import {
  acceptedTaskKeys,
  asUsage,
  buildDiscoveryRequest,
  createInertProvider,
  parseOptions,
  UsageError,
} from './shared';
import type { CommandDeps, CommandOutcome } from './shared';
import type { DiscoveryRequest, ReviewConfig, ReviewProvider } from '../types';

export type BulkGateMode = 'none' | 'unconditional' | 'when-work';

const BENCHMARK_GATE_REQUIRED = 'BENCHMARK_GATE_REQUIRED';

type GateRole = 'extractor' | 'analyst' | 'reviewer';

// Must stay in sync with MAX_REPORT_INPUT_LENGTH in ../benchmark.ts: the gate
// evaluator refuses reports above that size, so reading more bytes than it
// would accept only burns memory. The reader below enforces the bound both
// before the read (fstat size) and during it (allocation and read cap).
// One ten-member matrix bundle is ~5.6 MiB, so the report bound must cover a
// full round; the replay parser enforces the same shared ceiling.
const MAX_BENCHMARK_REPORT_BYTES = MAX_BENCHMARK_COLLECTION_BYTES;

/**
 * Best-effort refusal of symlinked components in the configured report path.
 * A symlinked ancestor is accepted only when the canonical realpath of the
 * full path extends the configured path — the shape of a system path prefix
 * remap such as macOS /tmp -> /private/tmp or /var -> /private/var. Any other
 * symlinked component redirects the read and is refused. This check cannot be
 * TOCTOU-free (lstat and open are separate syscalls), so ancestor validation
 * must not be claimed as race-free; only the final component is protected at
 * the OS level by O_NOFOLLOW below.
 */
function assertNoUnexpectedSymlinkComponents(absolutePath: string): void {
  let walked = '';
  for (const part of absolutePath.split('/').slice(1)) {
    walked += `/${part}`;
    if (!lstatSync(walked).isSymbolicLink()) continue;
    if (!realpathSync(absolutePath).endsWith(absolutePath)) {
      throw new Error(
        `refusing symlinked benchmark report path component: ${walked}`,
      );
    }
  }
}

/**
 * Bounded, descriptor-based read of the operator-configured benchmark report.
 * The report is untrusted input that is only re-verified by digest after the
 * bytes exist, so the read itself must not follow symlinks, hang on special
 * files, or buffer unbounded bytes before validation:
 *
 * - O_NOFOLLOW refuses a symlinked final component at open time and O_NONBLOCK
 *   keeps the open itself from blocking on a FIFO or slow device; where a
 *   platform does not define a flag, the fstat check below still refuses the
 *   file.
 * - fstat on the opened descriptor classifies the file: anything that is not a
 *   regular file is refused, and the size is checked before any allocation.
 * - The read buffer is capped at the verified size plus one byte, never above
 *   the report maximum plus one, so a file that changes size between fstat and
 *   read is rejected instead of silently truncated or over-read.
 * - The descriptor is closed on every path, including the error paths.
 */
function readBenchmarkReportBytes(reportPath: string): Uint8Array {
  const absolutePath = resolve(reportPath);
  assertNoUnexpectedSymlinkComponents(absolutePath);
  const flags =
    constants.O_RDONLY |
    (constants.O_NOFOLLOW ?? 0) |
    (constants.O_NONBLOCK ?? 0);
  let fd: number;
  try {
    fd = openSync(absolutePath, flags);
  } catch (error) {
    throw new Error(
      `cannot open benchmark report: ${(error as Error).message}`,
    );
  }
  try {
    const stats = fstatSync(fd);
    if (!stats.isFile()) {
      throw new Error(
        `refusing non-regular benchmark report file (st_mode ${stats.mode.toString(8)})`,
      );
    }
    if (stats.size > MAX_BENCHMARK_REPORT_BYTES) {
      throw new Error(
        `benchmark report is too large: ${stats.size} bytes exceeds the ${MAX_BENCHMARK_REPORT_BYTES}-byte limit`,
      );
    }
    // One byte above the verified size detects a file that grew between fstat
    // and read without allocating beyond the report maximum.
    const buffer = Buffer.allocUnsafe(stats.size + 1);
    let offset = 0;
    while (offset < buffer.length) {
      const read = readSync(fd, buffer, offset, buffer.length - offset, offset);
      if (read === 0) break;
      offset += read;
    }
    if (offset < stats.size) {
      throw new Error('benchmark report shrank while it was being read');
    }
    if (offset > stats.size) {
      throw new Error('benchmark report grew while it was being read');
    }
    return buffer.subarray(0, offset);
  } finally {
    try {
      closeSync(fd);
    } catch {
      // The kernel releases the descriptor even when close reports an error;
      // never mask the read failure with a close failure.
    }
  }
}

/**
 * Verify a combined private attestation bundle: one v2 attestation per
 * configured matrix member. Each member is re-verified independently with a
 * per-member gate input that requests exactly the (role, selector) pair its
 * replayed report measured, then the bundle as a whole is checked for
 * duplicate pairs/members and for full configured-chain coverage (measured or
 * legitimately waived).
 *
 * The per-member approval digest is the digest of that member's canonical
 * bytes, because the verifier re-hashes exactly the bytes it is handed; the
 * operator-approved digest of the bundle file is enforced separately up front
 * and is never forwarded as a member digest.
 *
 * Returns stable reason strings and never throws for verification failures.
 */
async function verifyAttestationBundle(
  reportBytes: Uint8Array,
  bundle: PrivateBenchmarkAttestationBundle,
  gate: NonNullable<ReviewConfig['benchmarkGate']>,
  config: ReviewConfig,
  policy: Pick<DiscoveryRequest, 'promptPolicyDigest' | 'schemaPolicyDigest'>,
  configured: Record<GateRole, string[]>,
  repositoryRoot: string,
): Promise<string[]> {
  const reasons: string[] = [];
  if (sha256Hex(reportBytes) !== gate.benchmarkDigest) {
    reasons.push('BUNDLE_DIGEST_MISMATCH');
  }
  const pairs: Array<{ role: GateRole; selector: string }> = [];
  const seenPairs = new Set<string>();
  const seenMembers = new Set<string>();
  for (const [index, member] of bundle.members.entries()) {
    const label = `member ${index}`;
    const memberKey = canonicalJson(member);
    if (seenMembers.has(memberKey)) {
      reasons.push(`BUNDLE_MEMBER_DUPLICATE:${label}`);
    }
    seenMembers.add(memberKey);
    const measured = replayedBenchmarkSelectors(member.report);
    if (measured === null || measured.length === 0) {
      reasons.push(`BUNDLE_MEMBER_UNMEASURED:${label}`);
      continue;
    }
    const role = measured[0]!.role;
    const selector = measured[0]!.selector;
    if (
      measured.some(
        (entry) => entry.role !== role || entry.selector !== selector,
      )
    ) {
      // A collection covers exactly one matrix member; a report that resolved
      // more than one pair cannot be attributed to a single configured chain.
      reasons.push(`BUNDLE_MEMBER_MULTIPLE_PAIRS:${label}:${role}:${selector}`);
      continue;
    }
    pairs.push({ role, selector });
    const pairKey = `${role}\u0000${selector}`;
    if (seenPairs.has(pairKey)) {
      reasons.push(`BUNDLE_MEMBER_PAIR_DUPLICATE:${label}:${role}:${selector}`);
    }
    seenPairs.add(pairKey);
    const roleSelectors: Record<GateRole, string[]> = {
      extractor: [],
      analyst: [],
      reviewer: [],
    };
    roleSelectors[role] = [selector];
    const memberBytes = new TextEncoder().encode(memberKey);
    const verdict = await verifyPrivateBenchmarkAttestation(
      memberBytes,
      {
        reportBytes: memberBytes,
        approval: { ...gate, benchmarkDigest: sha256Hex(memberBytes) },
        providerKind: config.provider.kind,
        roleSelectors,
        promptPolicyDigest: policy.promptPolicyDigest,
        schemaPolicyDigest: policy.schemaPolicyDigest,
      },
      repositoryRoot,
    );
    if (!verdict.ok) {
      const memberReasons =
        verdict.reasons.length > 0
          ? verdict.reasons.join(',')
          : 'ATTESTATION_UNVERIFIED';
      reasons.push(
        `BUNDLE_MEMBER_INVALID:${label}:${role}:${selector}:${memberReasons}`,
      );
    }
  }
  // Every member must have contributed exactly one measured pair, and the
  // pairs must be unique: members count must equal measured pair count.
  if (pairs.length !== bundle.members.length) {
    reasons.push(
      `BUNDLE_MEMBER_COUNT_MISMATCH:${bundle.members.length}:${pairs.length}`,
    );
  }
  if (seenPairs.size !== bundle.members.length) {
    reasons.push(
      `BUNDLE_MEASURED_PAIR_COUNT_MISMATCH:${bundle.members.length}:${seenPairs.size}`,
    );
  }
  // Coverage and waiver legitimacy are the same policy as the single-
  // attestation path, but measured across every member.
  const waivers = evaluateBenchmarkWaivers({
    roleSelectors: configured,
    waivedSelectors: gate.waivedSelectors ?? [],
    measured: pairs,
  });
  reasons.push(...waivers.reasons);
  return [...new Set(reasons)];
}

/**
 * Unattended bulk runs (`run --pending`, and `resume` when it would dispatch
 * work) require an operator-approved benchmark record. The gate is fail-closed:
 * a missing or null gate, an unreadable report, a digest mismatch, malformed or
 * incomplete content, failed/missing cases, absent provenance/thresholds,
 * absent operator approval, prompt/schema policy digests that differ from the
 * exact discovery request this run will execute, or configured role/selector
 * pairs that lack matching measured identities all abort with EXIT_FAILURE and
 * BENCHMARK_GATE_REQUIRED.
 *
 * The report must be a private v2 attestation envelope: the bytes are handed to
 * `verifyPrivateBenchmarkAttestation`, which re-hashes them against the
 * configured digest, requires the closed attestation shape, re-reads every
 * cited evidence blob from the pinned commits, replays the collection offline
 * with inert providers, and re-evaluates the replayed report. Acceptance is
 * decided by that verification, not by a self-reported `kind` field; a legacy
 * v1 report, a bare report, or bytes that are not a v2 envelope still fall into
 * the legacy evaluator, which rejects them. Detection is the attempted
 * verification itself.
 *
 * After verification, waiver legitimacy and coverage are enforced: every
 * waived selector must appear in exactly one configured role chain with a
 * non-blank reason, and every configured chain selector must be measured in
 * the replayed report's case results or explicitly waived. A waiver cannot
 * excuse a selector no chain configures or one shared by two chains.
 *
 * A combined `insights-review-private-benchmark-attestation-bundle` is tried
 * when single-attestation verification fails: every member is replayed and
 * verified independently, then member pairs must be unique and the union of
 * measured pairs must cover the configured chains exactly as above. This is
 * the only path that can cover a matrix larger than one collection.
 *
 * Presence of the config object, a matching arbitrary file digest, or a
 * self-reported approval JSON is never enough; the report is re-hashed and
 * re-verified here. Approval fields and policy digests are declarations, not
 * authentication of a human or proof of measured results.
 */
export async function assertBenchmarkGate(
  config: ReviewConfig,
  policy: Pick<DiscoveryRequest, 'promptPolicyDigest' | 'schemaPolicyDigest'>,
): Promise<void> {
  const gate = config.benchmarkGate;
  if (gate === null) {
    throw new Error(
      `${BENCHMARK_GATE_REQUIRED}: unattended bulk runs require config.benchmarkGate with an approved benchmark report`,
    );
  }
  let report: Uint8Array;
  try {
    report = readBenchmarkReportBytes(gate.benchmarkReportPath);
  } catch (error) {
    throw new Error(
      `${BENCHMARK_GATE_REQUIRED}: cannot read benchmark report ${gate.benchmarkReportPath}: ${(error as Error).message}`,
    );
  }
  const roles = ['extractor', 'analyst', 'reviewer'] as const;
  const configured: Record<(typeof roles)[number], string[]> = {
    extractor: [],
    analyst: [],
    reviewer: [],
  };
  for (const role of roles) {
    configured[role].push(
      config.provider.roles[role].selector,
      ...(config.provider.roles[role].fallbacks ?? []),
    );
  }
  const waived = gate.waivedSelectors ?? [];
  // Only each role's primary selector gates unattended work; fallbacks are
  // measured when present but never block the run. The primary cannot be waived.
  const measuredSelectors: Record<(typeof roles)[number], string[]> = {
    extractor: configured.extractor.slice(0, 1),
    analyst: configured.analyst.slice(0, 1),
    reviewer: configured.reviewer.slice(0, 1),
  };
  const gateInput = {
    reportBytes: report,
    approval: gate,
    providerKind: config.provider.kind,
    roleSelectors: measuredSelectors,
    promptPolicyDigest: policy.promptPolicyDigest,
    schemaPolicyDigest: policy.schemaPolicyDigest,
  };
  const attestation = await verifyPrivateBenchmarkAttestation(
    report,
    gateInput,
    resolve(dirname(config.datasetPath)),
  );
  if (attestation.ok) {
    // Verification accepted the envelope and proved its embedded report equals
    // the replayed one; coverage is read from those case results.
    let envelope: unknown;
    try {
      envelope = JSON.parse(
        new TextDecoder('utf-8', { fatal: true }).decode(report),
      );
    } catch {
      envelope = null;
    }
    const measured = isPlainObject(envelope)
      ? replayedBenchmarkSelectors(envelope.report)
      : null;
    if (measured === null) {
      throw new Error(
        `${BENCHMARK_GATE_REQUIRED}: benchmark report ${gate.benchmarkReportPath} is not acceptable: ATTESTATION_REPORT_UNPARSEABLE`,
      );
    }
    const waivers = evaluateBenchmarkWaivers({
      roleSelectors: configured,
      waivedSelectors: waived,
      measured,
    });
    if (!waivers.ok) {
      throw new Error(
        `${BENCHMARK_GATE_REQUIRED}: benchmark report ${gate.benchmarkReportPath} is not acceptable: ${waivers.reasons.join('; ')}`,
      );
    }
    return;
  }
  // A combined bundle of one attestation per matrix member is the only way to
  // cover a matrix larger than one collection. The guard is closed and
  // bounded; anything that is not a bundle falls through to the legacy path.
  let bundleCandidate: unknown = null;
  try {
    bundleCandidate = JSON.parse(
      new TextDecoder('utf-8', { fatal: true }).decode(report),
    );
  } catch {
    bundleCandidate = null;
  }
  if (isPrivateBenchmarkAttestationBundle(bundleCandidate)) {
    const bundleReasons = await verifyAttestationBundle(
      report,
      bundleCandidate,
      gate,
      config,
      policy,
      configured,
      resolve(dirname(config.datasetPath)),
    );
    if (bundleReasons.length === 0) return;
    throw new Error(
      `${BENCHMARK_GATE_REQUIRED}: benchmark report ${gate.benchmarkReportPath} is not acceptable: ${bundleReasons.join('; ')}`,
    );
  }
  // Anything the verifier did not accept is still evaluated by the legacy
  // report gate, which never authorizes a run; its reasons are merged with the
  // verifier's so both the attestation and report failures stay visible.
  const verdict = evaluateBenchmarkGate(gateInput);
  const reasons = [...new Set([...attestation.reasons, ...verdict.reasons])];
  if (reasons.length === 0) reasons.push('ATTESTATION_UNVERIFIED');
  reasons.sort();
  throw new Error(
    `${BENCHMARK_GATE_REQUIRED}: benchmark report ${gate.benchmarkReportPath} is not acceptable: ${reasons.join('; ')}`,
  );
}

export async function executeRun(
  config: ReviewConfig,
  deps: CommandDeps,
  app: string | undefined,
  bulkGate: BulkGateMode = 'none',
): Promise<CommandOutcome> {
  const storage = await deps.createStorage(config.storagePath);
  let provider: ReviewProvider | null = null;
  try {
    storage.migrate();
    // Build the discovery request once so the gate binds the report to the
    // exact prompt/schema policy digests discovery will actually receive.
    const request = buildDiscoveryRequest(config, {
      knownAcceptedKeys: acceptedTaskKeys(storage),
      acceptedModels: storage.getAcceptedModels(),
      nowMs: deps.nowMs(),
    });
    if (bulkGate === 'unconditional') {
      await assertBenchmarkGate(config, request);
    }
    const discovered = await deps.discover(request);
    const tasks = app
      ? discovered.tasks.filter((task) => task.identity.packageName === app)
      : discovered.tasks;
    // Resume is scoped to whatever the ledger still needs; only gate it when
    // that set would actually dispatch bulk work.
    if (bulkGate === 'when-work' && tasks.length > 0) {
      await assertBenchmarkGate(config, request);
    }
    // No inference when there is no schedulable work: never resolve credentials
    // or start a provider session for an empty run.
    const selectedProvider: ReviewProvider =
      tasks.length === 0
        ? createInertProvider()
        : config.provider.kind === 'omp'
          ? await deps.createOmpProvider(config)
          : await deps.createFakeProvider();
    provider = selectedProvider;
    const report = await deps.runController({
      config,
      storage,
      tasks,
      provider: selectedProvider,
      buildPacket: deps.buildPacket,
      validateOutput: deps.validateOutput,
      dryRun: false,
    });
    return {
      result: {
        app: app ?? null,
        taskCount: tasks.length,
        report,
        diagnostics: discovered.diagnostics,
        skipped: discovered.skipped,
      },
      exitCode:
        report.blocked > 0 || report.failed > 0 ? EXIT_INCOMPLETE : EXIT_OK,
    };
  } finally {
    try {
      if (provider) await provider.dispose();
    } finally {
      storage.close();
    }
  }
}

export async function runCommand(
  args: string[],
  deps: CommandDeps,
): Promise<CommandOutcome> {
  const options = parseOptions(args, {
    values: ['--app'],
    flags: ['--pending'],
  });
  const app = options.values.get('--app');
  const pending = options.flags.has('--pending');
  if ((app === undefined) !== pending) {
    throw new UsageError(
      'run requires exactly one of --app <package> or --pending',
    );
  }
  if (app !== undefined) asUsage(() => assertAndroidPackageName(app, '--app'));
  const config = deps.loadConfig(options.values.get('--config'));
  return executeRun(config, deps, app, pending ? 'unconditional' : 'none');
}
