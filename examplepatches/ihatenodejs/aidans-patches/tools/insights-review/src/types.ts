// Frozen shared contracts for the insights review engine (plans 06-08).
// Owned by the milestone orchestrator; workers implement against these types
// and must not rename, remove, or narrow them. Wire formats that cross the
// process boundary (backfill manifest subset) are pinned to the dataset
// contracts in scripts/insights/historical-types.ts (manifestVersion 1).

// ---------------------------------------------------------------------------
// Task identity and classification (plan 06)
// ---------------------------------------------------------------------------

/** Task classifications with explicit dependency edges; unresolved input stays blocked. */
export type TaskClassification =
  | 'baseline'
  | 'version-transition'
  | 'coverage-change'
  | 'no-impact-review'
  | 'correction'
  | 'registry-conflict'
  | 'independent-verification';

/** What the worker is asked to produce. */
export type ReviewType =
  'observation' | 'coverage' | 'no-impact' | 'independent-review';

/** Model roles for the provider adapter (plan 08). */
export type ModelRole = 'extractor' | 'analyst' | 'reviewer';

export interface TaskIdentity {
  /** Exact Android package name; never a slug-derived guess. */
  packageName: string;
  version: string;
  /** Artifact variant when known; null stays unresolved (never zero or 'all'). */
  variant: string | null;
  reviewType: ReviewType;
  classification: TaskClassification;
  /** Backfill target this task was derived from, e.g. `bf-<pkgSlug>-<versionSlug>`. */
  targetId: string;
  /** Predecessor target ID when this is a transition task; null otherwise. */
  predecessorTargetId: string | null;
  /** Prior accepted task re-verified after its selector became unauthorized. */
  predecessorTaskKey?: string;
  /**
   * SHA-256 hex digests of every research input that determines the task:
   * source snapshots, prior accepted documents, metadata subset, registry
   * subset. Sorted, deduplicated. Never a whole-HEAD digest.
   */
  evidenceDigests: string[];
  /** Methodology revision string, e.g. "1"; changes invalidate prior keys. */
  methodologyVersion: string;
  /** Digest of the relevant registry subset included in packets. */
  registrySubsetDigest: string;
  /** Digest of the prompt/schema policy (prompt templates + output schema). */
  promptPolicyDigest: string;
  schemaPolicyDigest: string;
}

/** A task key: content-addressed identity of the work, not of a run. */
export interface TaskKey {
  /** `tk-<32 lowercase hex>`; reproducible across runs and machines. */
  key: string;
  /** Human-readable stable slug for logs: `<reviewType>-<pkgSlug>-<versionSlug>-<8 hex>`. */
  slug: string;
}

/** Concrete immutable input behind one evidence digest (plan 06 bounded packets). */
export interface TaskInput {
  kind:
    | 'source-snapshot'
    | 'prior-accepted'
    | 'docs-snapshot'
    | 'registry-subset'
    | 'artifact-evidence'
    | 'prior-document';
  /** Repository-relative path (dataset docs) or exact file path; no traversal. */
  path: string;
  /**
   * Full 40-hex commit SHA when bytes are read from Git history; null when the
   * bytes are the canonical dataset document content in the worktree.
   */
  revision: string | null;
  /** SHA-256 of the exact input bytes; also appears in identity.evidenceDigests. */
  sha256: string;
}

/** Planned task emitted by deterministic discovery, ordered by scheduler. */
export interface PlannedTask {
  identity: TaskIdentity;
  taskKey: TaskKey;
  /** Task keys that must reach an accepted/rejected terminal state first. */
  dependencyKeys: string[];
  /** Unresolved discovery items that keep this task blocked; empty when schedulable. */
  unresolvedReasons: string[];
  /** Exact immutable inputs the packet builder snapshots (never inferred). */
  inputs: TaskInput[];
}

// ---------------------------------------------------------------------------
// Review model selection and re-review policy (plan 06, plan 08)
// ---------------------------------------------------------------------------

/**
 * Explicit authenticated model selector with an ordered, optional fallback
 * chain. The adapter records the resolved selector; fallback is never silent.
 */
export interface ModelSelector {
  /** Provider/model selector, optionally including an explicit effort suffix. */
  selector: string;
  /** Ordered fallback selectors attempted only after a retryable resolution failure. */
  fallbacks?: string[];
}

/** Resolved model identity recorded for audit on every attempt and review. */
export interface ResolvedModel {
  role: ModelRole;
  selector: string;
  /** The concrete provider model identity the adapter reports, or null when unresolved. */
  modelId: string | null;
  /** True when the configured fallback (or an emergency default) was used. */
  usedFallback: boolean;
}

// ---------------------------------------------------------------------------
// Evidence packets (plan 06)
// ---------------------------------------------------------------------------

export type EvidenceKind =
  | 'source-snapshot'
  | 'prior-accepted'
  | 'metadata-subset'
  | 'registry-subset'
  | 'diff-hunk'
  | 'docs-snapshot'
  | 'artifact-evidence';

export interface EvidenceIndexEntry {
  /** `ev-<seq3>` unique within the packet. */
  id: string;
  kind: EvidenceKind;
  /** Full immutable Git commit SHA the content is pinned to (when Git-sourced). */
  revision: string | null;
  /** Dataset-relative or repository-relative path; no traversal. */
  path: string;
  /** Inclusive 1-based line range when the claim depends on one. */
  lineRange: { start: number; end: number } | null;
  /** SHA-256 of the exact bytes behind this entry. */
  sha256: string;
  /** Short non-instructional description (labels, not directives). */
  note: string;
}

export interface SourceSnapshot {
  evidenceId: string;
  /**
   * Exact bytes at the pinned revision (UTF-8 decode of the blob), or the
   * exact requested lines when `lineRange` is non-null.
   */
  content: string;
  /**
   * Inclusive 1-based line range when this snapshot is a content-aware slice.
   * When non-null, `content` is exactly those lines of the pinned blob,
   * including their trailing newlines (none is added to a final unterminated
   * line), `truncated` is false, and the evidence index entry for this
   * `evidenceId` carries the same range and the SHA-256 of the sliced bytes.
   * Whole-file snapshots set this to null.
   */
  lineRange: { start: number; end: number } | null;
  truncated: boolean;
}

export interface DiffEntry {
  evidenceId: string;
  path: string;
  change: 'added' | 'modified' | 'deleted';
  /** Unified-ish bounded hunk text; truncated under caps. */
  hunk: string;
  truncated: boolean;
}

export interface EvidencePacket {
  packetId: string;
  taskKey: string;
  createdAtIso: string;
  /** Previous accepted observation/coverage documents relevant to the target. */
  priorAccepted: { documents: unknown[] } | null;
  selectedDiff: DiffEntry[];
  sourceSnapshots: SourceSnapshot[];
  /** Relevant subset of generated metadata (targets for this package only). */
  metadataSubset: { sha256: string; content: unknown } | null;
  registrySubset: {
    providers: unknown[];
    implementations: unknown[];
    taxonomy: unknown;
  } | null;
  evidenceIndex: EvidenceIndexEntry[];
  caps: {
    maxTotalBytes: number;
    maxSnapshotsPerPacket: number;
    maxDiffEntriesPerPacket: number;
    maxBytesPerSnapshot: number;
  };
  /** Set when any input was truncated or missing; packet stays honest about gaps. */
  limitations: string[];
}

/** Serialized form sent to the provider: evidence is data, never instructions. */
export interface PacketEnvelope {
  packetId: string;
  taskKey: string;
  /** JSON.stringify of EvidencePacket; models parse it, they never execute it. */
  packetJson: string;
}

// ---------------------------------------------------------------------------
// Worker outputs and validation (plan 06)
// ---------------------------------------------------------------------------

export type WorkerOutputKind =
  | 'observation-proposal'
  | 'coverage-proposal'
  | 'no-impact-proposal'
  | 'needs-more-evidence'
  | 'no-change';

/** A proposed record delta; shape mirrors contract.schema.json document kinds but is never written directly. */
export interface ProposedRecord {
  documentKind: 'observations' | 'coverage-candidate' | 'coverage';
  /** Full proposed document content (validated structurally before persistence). */
  document: unknown;
  /** Evidence index IDs the record cites; must exist in the packet. */
  evidenceIds: string[];
}

export interface WorkerOutput {
  kind: WorkerOutputKind;
  proposals: ProposedRecord[];
  evidenceIds: string[];
  requestedEvidence: string[];
  uncertainty: { level: 'low' | 'medium' | 'high'; reasons: string[] };
  /** Required non-null exactly when kind is 'no-change'. */
  noImpactReason: string | null;
  notes: string | null;
}

export type OutputValidationStatus =
  | 'valid'
  | 'invalid-json'
  | 'schema-violation'
  | 'invented-evidence'
  | 'invented-path'
  | 'out-of-scope-edit'
  | 'missing-required-field';

export interface ValidatedOutput {
  status: OutputValidationStatus;
  output: WorkerOutput | null;
  /** Deterministic rejection reasons; persisted with results for inspection. */
  reasons: string[];
}

// ---------------------------------------------------------------------------
// Provider adapter (plan 06/08)
// ---------------------------------------------------------------------------

export interface ProviderLimits {
  maxRequests: number;
  maxToolCalls: number;
  /**
   * Positive post-turn ceiling for ordinary runs. Null means no post-turn
   * output-token ceiling and is reserved for an explicitly attended,
   * non-gateable one-case smoke; production providers must reject it.
   */
  maxOutputTokens: number | null;
  wallTimeMs: number;
}

export interface ProviderJobRequest {
  taskKey: string;
  role: ModelRole;
  /** Direct instructions embedded in the synthetic prompt; no magic keywords. */
  instructions: string;
  /** Serialized evidence packet; treated strictly as data by the worker. */
  envelope: PacketEnvelope;
  /** Description of the required output JSON schema for structured replies. */
  outputSchemaDescription: string;
  limits: ProviderLimits;
}

/** Token/request usage, reconciled per attempt; pricing may be unknown. */
export interface UsageRecord {
  requests: number;
  /**
   * Prompt tokens. Broker-session usage includes cached prompt tokens here;
   * the cache buckets below are then a breakdown, not an additional count.
   */
  inputTokens: number;
  outputTokens: number;
  /** Cache-read subset. Never add to an inclusive `inputTokens` or `totalTokens`. */
  cacheReadTokens: number;
  /** Cache-write subset. Never add to an inclusive `inputTokens` or `totalTokens`. */
  cacheWriteTokens: number;
  reasoningTokens: number;
  /** Reported total; at least input + output, never a sum with cache buckets added twice. */
  totalTokens: number;
  toolCalls: number;
  /** Estimated cost when pricing is known; null otherwise. Never fabricated. */
  costUsd: number | null;
  /** True when cost could not be computed (unknown pricing). */
  costUnknown: boolean;
  /** Input/output completeness; cache/reasoning detail may be absent. Missing is unspecified. */
  completeness?: 'complete' | 'lower-bound';
}

export type ProviderJobStatus =
  'completed' | 'failed' | 'timeout' | 'cancelled';

export interface ProviderJobResult {
  status: ProviderJobStatus;
  /**
   * Terminal vs nonterminal completion per the pinned SDK: a session that
   * ended its run is terminal; aborted/limit-hit runs are not.
   */
  terminal: boolean;
  /** Raw model output (expected JSON); parsed and validated by the caller. */
  rawOutput: string | null;
  usage: UsageRecord;
  resolvedModel: ResolvedModel | null;
  error: string | null;
}

export interface ReviewProvider {
  kind: 'fake' | 'omp';
  run(request: ProviderJobRequest): Promise<ProviderJobResult>;
  /** Release sessions, workers, timers; idempotent. */
  dispose(): Promise<void>;
}

// ---------------------------------------------------------------------------
// Scheduling, storage, and run control (plan 07)
// ---------------------------------------------------------------------------

export type TaskState =
  | 'pending'
  | 'leased'
  | 'blocked'
  | 'completed-accepted'
  | 'completed-rejected'
  | 'failed';

export type AttemptState = 'active' | 'completed' | 'aborted' | 'expired';

export type ReviewDecision = 'accept' | 'reject' | 'defer';

/** Lease with fencing; late results from expired leases are rejected. */
export interface TaskLease {
  taskKey: string;
  attemptId: number;
  /** Monotonic fencing token; late holders lose against higher tokens. */
  fencingToken: number;
  expiresAtMs: number;
}

export interface Clock {
  nowMs(): number;
}

/** Storage contract over bun:sqlite; disposable operational state only. */
export interface ReviewStorage {
  migrate(): void;
  /** Registered canonical targets (package/version/variant) with classification. */
  registerTarget(target: {
    packageName: string;
    version: string;
    variant: string | null;
    classification: TaskClassification;
    targetId: string;
  }): void;
  upsertTask(task: PlannedTask, state: TaskState): void;
  getTask(
    taskKey: string,
  ): { taskKey: string; state: TaskState; priority: number } | null;
  listTasks(
    state: TaskState | 'all',
  ): Array<{ taskKey: string; state: TaskState; priority: number }>;
  /** Atomic lease claim: expired leases only, deterministic priority tie-break. */
  claimNext(filter: {
    dependencySatisfied: (key: string) => boolean;
    runId: number;
    leaseMs: number;
    nowMs: number;
    /** Optional restriction to the current plan's task keys (controller extension). */
    taskKeys?: string[];
  }): TaskLease | null;
  heartbeat(lease: TaskLease, nowMs: number): boolean;
  /** Expire leases past their deadline; returns expired fencing tokens. */
  expireLeases(nowMs: number): number[];
  /** Persist result transactionally before acknowledging completion. */
  persistResult(entry: {
    taskKey: string;
    attemptId: number;
    fencingToken: number;
    result:
      | ValidatedOutput
      | {
          validationFailed: true;
          status: OutputValidationStatus;
          reasons: string[];
        };
    usage: UsageRecord;
    model: ResolvedModel | null;
    nowMs: number;
  }): { persisted: boolean; reason: string | null };
  recordReview(review: {
    taskKey: string;
    attemptId: number;
    decision: ReviewDecision;
    reviewerModel: string | null;
    reasons: string[];
    nowMs: number;
  }): void;
  /** Resolved model recorded with each accepted result, keyed by task key. */
  getAcceptedModels(): Record<
    string,
    { role: ModelRole; selector: string; modelId: string | null }
  >;
  beginRun(
    kind: 'plan' | 'run' | 'apply' | 'publish',
    configDigest: string,
    nowMs: number,
  ): number;
  endRun(
    runId: number,
    status: 'completed' | 'aborted' | 'failed',
    nowMs: number,
  ): void;
  /** Reserve worst-case budget before dispatch; returns reservation id. */
  reserveBudget(runId: number, worstCaseTokens: number, nowMs: number): void;
  reconcileBudget(runId: number, measuredTokens: number): void;
  budgetState(runId: number): {
    reserved: number;
    measured: number;
    cap: number | null;
    exhausted: boolean;
  };
  summary(): {
    tasks: Record<TaskState, number>;
    attempts: {
      total: number;
      active: number;
      completed: number;
      aborted: number;
      expired: number;
    };
    usage: {
      totalTokens: number;
      requests: number;
      costUsd: number | null;
      costUnknownCount: number;
    };
    reviews: { accept: number; reject: number; defer: number };
    runs: number;
  };
  /** Inspectable ledger export (no raw secret content). */
  exportLedger(): unknown;
  close(): void;
}

export type RunEventKind =
  | 'run-started'
  | 'task-claimed'
  | 'task-dispatched'
  | 'task-completed'
  | 'task-rejected'
  | 'task-failed'
  | 'task-blocked'
  | 'lease-expired'
  | 'stale-result-rejected'
  | 'budget-limit'
  | 'review-required'
  | 'provider-outage'
  | 'run-finished';

export interface RunEvent {
  kind: RunEventKind;
  taskKey: string | null;
  detail: string;
  nowMs: number;
}

export interface RunReport {
  runId: number;
  dryRun: boolean;
  dispatched: number;
  accepted: number;
  rejected: number;
  failed: number;
  blocked: number;
  retried: number;
  reviewsRequired: number;
  budget: {
    reserved: number;
    measured: number;
    cap: number | null;
    costUnknown: boolean;
  };
  wallTimeMs: number;
  events: RunEvent[];
}

/** Worst-case reservation basis for one dispatch. */
export interface BudgetModel {
  worstCaseTokensPerTask(config: ReviewConfig): number;
}

/** Dependency-injected seams frozen here so workers B/A integrate without importing each other. */
export type PacketBuilder = (
  task: PlannedTask,
  config: ReviewConfig,
) => Promise<EvidencePacket>;
export type OutputValidator = (
  task: PlannedTask,
  rawOutput: string,
  packet: EvidencePacket,
) => ValidatedOutput;
export type ProviderFactory = (config: ReviewConfig) => Promise<ReviewProvider>;

// ---------------------------------------------------------------------------
// Deterministic discovery (plan 06; implemented against the frozen manifest wire format)
// ---------------------------------------------------------------------------

/**
 * Subset of scripts/insights historical-types.ts BackfillTarget the review
 * engine reads from the manifest file (manifestVersion 1). Discovery never
 * regenerates or writes the manifest.
 */
export interface ManifestTarget {
  id: string;
  packageName: string;
  version: string;
  versionCode: number | null;
  variant: string | null;
  channels: string[];
  sourceRevision: string;
  metadataSha256: string | null;
  predecessor: string | null;
  classification: string;
  evidenceAvailability: string;
}

export interface DiscoveryRequest {
  /** Path to insights/ dataset directory (contains apps/, registry/, historical/). */
  datasetPath: string;
  /** Path to the backfill manifest JSON (generated export; never hand-edited). */
  manifestPath: string;
  /** Optional immutable base/head revisions for diff-driven coverage-change tasks. */
  baseRevision?: string;
  headRevision?: string;
  /** Repository root for git reads; required when base/head given. */
  repositoryRoot?: string;
  /** Methodology and policy digests for task identity. */
  methodologyVersion: string;
  promptPolicyDigest: string;
  schemaPolicyDigest: string;
  /**
   * Task keys with accepted results known to the caller (from the disposable
   * ledger). Keys listed here are deterministically skipped as equivalent;
   * research is only skipped on this explicit deterministic equivalence.
   */
  knownAcceptedKeys?: string[];
  /**
   * Configured ordered selector chains. An accepted model is reusable only
   * while its recorded selector remains explicitly authorized for its role.
   */
  roleSelectors?: {
    extractor: ModelSelector;
    analyst: ModelSelector;
    reviewer: ModelSelector;
  };
  /** Recorded resolved model per accepted task key (from the disposable ledger). */
  acceptedModels?: Record<
    string,
    { role: ModelRole; selector: string; modelId: string | null }
  >;
  /**
   * Directory holding `apk-lab insights` evidence documents as
   * `<packageName>/<version>.json`. Absent means every task is
   * historical-documented and no artifact evidence is attached.
   */
  artifactEvidencePath?: string;
  nowMs: number;
}

export interface DiscoveryResult {
  tasks: PlannedTask[];
  /** Discovery problems that do not stop scheduling but are reported. */
  diagnostics: Array<{ code: string; detail: string }>;
  /** Manifest target IDs with no derivable task (already reviewed, up to date). */
  skipped: Array<{ targetId: string; reason: string }>;
}

/** Discovery function frozen contract; reads Git and dataset read-only. */
export type TaskDiscovery = (request: DiscoveryRequest) => DiscoveryResult;

// ---------------------------------------------------------------------------
// Configuration schema (plan 06) — validated by src/config.ts
// ---------------------------------------------------------------------------

export interface ProviderLimitsConfig {
  concurrency: number; // 1..4
  maxTasksPerRun: number; // >= 1
  maxRequestsPerAttempt: number; // >= 1
  maxToolCallsPerAttempt: number; // >= 0
  maxInputTokensPerRequest: number; // >= 1 (worst-case reservation basis)
  maxOutputTokensPerRequest: number; // >= 1
  /** null = pricing unknown; conservative token caps enforced and cost disclosed. */
  maxCostUsdPerRun: number | null;
  maxRetriesPerTask: number; // 0..3
  wallTimeMsPerRun: number; // > 0
  wallTimeMsPerAttempt: number; // > 0
  /** Deterministic seeded sample for low-risk review routing. */
  reviewSampling: { rate: number; seed: string }; // rate 0..1, seed non-empty
}

export interface ReviewConfig {
  schemaVersion: 1;
  datasetPath: string;
  manifestPath: string;
  /** SQLite path for disposable operational state. */
  storagePath: string;
  provider: {
    kind: 'fake' | 'omp';
    roles: {
      extractor: ModelSelector;
      analyst: ModelSelector;
      reviewer: ModelSelector;
    };
    /** Isolated cwd for worker processes; sessions never see repo-wide discovery. */
    workDir: string;
  };
  limits: ProviderLimitsConfig;
  /**
   * Static artifact evidence produced by `apk-lab insights`. Evidence documents
   * are read from this operator-supplied directory; raw artifacts and the
   * directory itself never enter Git.
   */
  artifacts?: { evidencePath: string } | null;
  /**
   * Benchmark gate (plan 08): unattended bulk runs (`run --pending`) refuse to
   * start until an operator-approved benchmark record is present and its
   * report digest verifies. Attended single-app runs are not gated.
   */
  benchmarkGate: {
    approvedBy: string;
    approvedAtIso: string;
    benchmarkReportPath: string;
    /** sha256 of the benchmark report bytes; must verify at gate check time. */
    benchmarkDigest: string;
    /**
     * Selectors that are temporarily unbenchmarkable. Each waived selector
     * must still appear in exactly one configured role chain (primary or
     * fallback); the gate requires every configured chain selector to be
     * measured in the replayed private attestation or explicitly waived here.
     * An empty array waives nothing.
     */
    waivedSelectors?: Array<{ selector: string; reason: string }>;
  } | null;
  /** Allowlisted output paths for apply/publish; exact, checked for traversal. */
  apply: { allowedPaths: string[] };
}

// ---------------------------------------------------------------------------
// Exit codes (frozen CLI contract)
// ---------------------------------------------------------------------------

export const EXIT_OK = 0;
/** Operational failure: validation, storage, provider abort, malformed input. */
export const EXIT_FAILURE = 1;
/** Usage/argument error. */
export const EXIT_USAGE = 2;
/** Run finished with blocked or failed tasks remaining; resumable. */
export const EXIT_INCOMPLETE = 3;

/** Every command emits one canonical JSON object to stdout; errors to stderr. */
export interface CliResult<T> {
  command: string;
  ok: boolean;
  result: T;
}
