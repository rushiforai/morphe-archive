// Durable operational state for the review engine (plan 07).
//
// SQLite via bun:sqlite. The ledger is disposable: accepted research lives in
// Git, never here. Schema changes go through numbered migrations recorded in
// schema_migrations. Foreign keys are always enabled; WAL is requested where
// the journal supports it (':memory:' databases stay in-memory).
//
// Invariants enforced here, not in callers:
//   * task keys are content-addressed and unique (dedup across runs),
//   * leases are claimed atomically under BEGIN IMMEDIATE with a monotonic
//     fencing token and expire only by explicit deadline,
//   * results from stale leases are rejected transactionally,
//   * accepted/rejected tasks are terminal and never re-queued,
//   * budget reservations are worst-case up front and reconciled once each,
//   * malformed results are recorded as failed work and never acknowledged.

import { Database } from 'bun:sqlite';
import { classificationPriority } from './scheduler';
import type {
  AttemptState,
  ModelRole,
  OutputValidationStatus,
  PlannedTask,
  ResolvedModel,
  ReviewDecision,
  ReviewStorage,
  TaskClassification,
  TaskLease,
  TaskState,
  UsageRecord,
  ValidatedOutput,
} from './types';

const TASK_STATES: readonly TaskState[] = [
  'pending',
  'leased',
  'blocked',
  'completed-accepted',
  'completed-rejected',
  'failed',
];

const TERMINAL_TASK_STATES: readonly TaskState[] = [
  'completed-accepted',
  'completed-rejected',
];

const MIGRATIONS: readonly string[] = [
  `
  CREATE TABLE targets (
    target_id TEXT PRIMARY KEY,
    package_name TEXT NOT NULL,
    version TEXT NOT NULL,
    variant TEXT,
    classification TEXT NOT NULL,
    created_at_ms INTEGER NOT NULL,
    updated_at_ms INTEGER NOT NULL
  );

  CREATE TABLE runs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    kind TEXT NOT NULL CHECK (kind IN ('plan', 'run', 'apply', 'publish')),
    config_digest TEXT NOT NULL,
    status TEXT NOT NULL CHECK (status IN ('running', 'completed', 'aborted', 'failed')),
    started_at_ms INTEGER NOT NULL,
    finished_at_ms INTEGER,
    measured_tokens INTEGER NOT NULL DEFAULT 0,
    token_cap INTEGER
  );

  CREATE TABLE tasks (
    task_key TEXT PRIMARY KEY,
    slug TEXT NOT NULL,
    state TEXT NOT NULL CHECK (state IN
      ('pending', 'leased', 'blocked', 'completed-accepted', 'completed-rejected', 'failed')),
    priority INTEGER NOT NULL,
    classification TEXT NOT NULL,
    review_type TEXT NOT NULL,
    identity_json TEXT NOT NULL,
    task_json TEXT NOT NULL,
    dependency_keys_json TEXT NOT NULL,
    unresolved_reasons_json TEXT NOT NULL,
    last_error TEXT,
    created_at_ms INTEGER NOT NULL,
    updated_at_ms INTEGER NOT NULL
  );
  CREATE INDEX tasks_dispatch_order ON tasks (state, priority, slug, task_key);

  CREATE TABLE attempts (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    task_key TEXT NOT NULL REFERENCES tasks (task_key) ON DELETE CASCADE,
    run_id INTEGER NOT NULL REFERENCES runs (id) ON DELETE CASCADE,
    role TEXT NOT NULL DEFAULT 'extractor',
    fencing_token INTEGER NOT NULL UNIQUE,
    state TEXT NOT NULL CHECK (state IN ('active', 'completed', 'aborted', 'expired')),
    lease_ms INTEGER NOT NULL,
    started_at_ms INTEGER NOT NULL,
    updated_at_ms INTEGER NOT NULL,
    expires_at_ms INTEGER NOT NULL,
    finished_at_ms INTEGER
  );
  CREATE INDEX attempts_by_task ON attempts (task_key, fencing_token);
  CREATE INDEX attempts_live ON attempts (state, expires_at_ms);

  CREATE TABLE results (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    task_key TEXT NOT NULL REFERENCES tasks (task_key) ON DELETE CASCADE,
    attempt_id INTEGER NOT NULL REFERENCES attempts (id) ON DELETE CASCADE,
    run_id INTEGER NOT NULL REFERENCES runs (id) ON DELETE CASCADE,
    validation_status TEXT NOT NULL,
    output_json TEXT,
    reasons_json TEXT NOT NULL,
    model_json TEXT,
    created_at_ms INTEGER NOT NULL
  );

  CREATE TABLE reviews (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    task_key TEXT NOT NULL REFERENCES tasks (task_key) ON DELETE CASCADE,
    attempt_id INTEGER REFERENCES attempts (id) ON DELETE SET NULL,
    decision TEXT NOT NULL CHECK (decision IN ('accept', 'reject', 'defer')),
    reviewer_model TEXT,
    reasons_json TEXT NOT NULL,
    created_at_ms INTEGER NOT NULL
  );

  CREATE TABLE usage (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    run_id INTEGER REFERENCES runs (id) ON DELETE SET NULL,
    task_key TEXT NOT NULL,
    attempt_id INTEGER REFERENCES attempts (id) ON DELETE SET NULL,
    role TEXT NOT NULL,
    requests INTEGER NOT NULL,
    input_tokens INTEGER NOT NULL,
    output_tokens INTEGER NOT NULL,
    cache_read_tokens INTEGER NOT NULL,
    cache_write_tokens INTEGER NOT NULL,
    reasoning_tokens INTEGER NOT NULL,
    total_tokens INTEGER NOT NULL,
    tool_calls INTEGER NOT NULL,
    cost_usd REAL,
    cost_unknown INTEGER NOT NULL,
    created_at_ms INTEGER NOT NULL
  );
  CREATE INDEX usage_by_run ON usage (run_id, task_key);

  CREATE TABLE budget_reservations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    run_id INTEGER NOT NULL REFERENCES runs (id) ON DELETE CASCADE,
    worst_case_tokens INTEGER NOT NULL,
    reconciled INTEGER NOT NULL DEFAULT 0,
    created_at_ms INTEGER NOT NULL
  );
  CREATE INDEX budget_reservations_open ON budget_reservations (run_id, reconciled, id);

  CREATE TABLE counters (
    name TEXT PRIMARY KEY,
    value INTEGER NOT NULL
  );
  INSERT INTO counters (name, value) VALUES ('fencing', 0);
  `,
  `
  ALTER TABLE usage ADD COLUMN completeness TEXT
    CHECK (completeness IS NULL OR completeness IN ('complete', 'lower-bound'));
  `,
];

export interface StorageOptions {
  /**
   * Optional per-run worst-case token ceiling. The config schema has no token
   * ceiling, so production callers pass nothing and cap stays null; tests and
   * operators that want an enforced token budget supply one here.
   */
  tokenCap?: number | null;
}

/** Claim filter extended with the current run's planned keys. */
export interface ClaimFilter {
  dependencySatisfied: (key: string) => boolean;
  runId: number;
  leaseMs: number;
  nowMs: number;
  taskKeys?: string[];
}

export interface RecordUsageEntry {
  runId: number;
  taskKey: string;
  attemptId: number | null;
  role: ModelRole;
  usage: UsageRecord;
  nowMs: number;
}

/** One review decision with the attempt it judged. */
export interface ReviewEntry {
  taskKey: string;
  attemptId: number;
  decision: ReviewDecision;
  reviewerModel: string | null;
  reasons: string[];
  nowMs: number;
}

/** Extra operations the controller needs that are not part of the wire contract. */
export interface StorageExtensions {
  /**
   * Records a provider call that produced no persisted result (reviewer calls,
   * outages). Extractor calls are recorded transactionally by persistResult.
   */
  recordUsage(entry: RecordUsageEntry): void;
  /** Closes an attempt without a persisted result (failure, deferral, outage). */
  releaseAttempt(
    attemptId: number,
    fencingToken: number,
    state: AttemptState,
    nowMs: number,
  ): boolean;
  /** Shifts dispatch priority (used for bounded, deterministic retry backoff). */
  adjustPriority(taskKey: string, delta: number, nowMs: number): void;
  /** Attempts already made for a task in a run. */
  attemptCount(taskKey: string, runId: number): number;
  /** Explicit non-terminal transition (retry, failure, block); terminal states are immutable. */
  setTaskState(
    taskKey: string,
    state: TaskState,
    nowMs: number,
    reason: string | null,
  ): boolean;
  /**
   * Records a review and applies an explicit final task state atomically.
   * Needed when a review decision's default state mapping cannot express the
   * outcome (a needs-more-evidence reply is never accepted).
   */
  recordReviewOutcome(
    review: ReviewEntry,
    finalState: TaskState,
    reason: string | null,
  ): void;
}

export type InsightsStorage = ReviewStorage & StorageExtensions;

interface TaskRow {
  task_key: string;
  slug: string;
  state: TaskState;
  priority: number;
  dependency_keys_json: string;
  unresolved_reasons_json: string;
}

interface AttemptRow {
  id: number;
  task_key: string;
  run_id: number;
  fencing_token: number;
  state: AttemptState;
  lease_ms: number;
  expires_at_ms: number;
}

function assertTaskState(state: string): asserts state is TaskState {
  if (!TASK_STATES.includes(state as TaskState)) {
    throw new Error(`invalid task state: ${state}`);
  }
}

function toCount(value: unknown): number {
  return typeof value === 'number' ? value : Number(value ?? 0);
}

function toNullableCount(value: unknown): number | null {
  if (value === null || value === undefined) return null;
  return typeof value === 'number' ? value : Number(value);
}

class SqliteReviewStorage implements InsightsStorage {
  private readonly db: Database;
  private readonly options: StorageOptions;
  private migrated = false;

  constructor(sqlitePath: string, options: StorageOptions = {}) {
    this.options = options;
    this.db = new Database(sqlitePath, { create: true });
    this.db.run('PRAGMA foreign_keys = ON');
    this.db.run('PRAGMA busy_timeout = 5000');
    try {
      this.db.run('PRAGMA journal_mode = WAL');
    } catch {
      // Journal mode is best-effort; ':memory:' databases cannot use WAL.
    }
    this.migrate();
  }

  migrate(): void {
    if (this.migrated) return;
    this.db.run(
      `CREATE TABLE IF NOT EXISTS schema_migrations (
        version INTEGER PRIMARY KEY,
        applied_at_ms INTEGER NOT NULL
      )`,
    );
    // Single-row convenience mirror for operators and external inspection.
    this.db.run(
      'CREATE TABLE IF NOT EXISTS schema_version (version INTEGER NOT NULL)',
    );
    if (
      !this.db
        .query<{ version: number }, []>('SELECT version FROM schema_version')
        .get()
    ) {
      this.db.run('INSERT INTO schema_version (version) VALUES (0)');
    }
    const row = this.db
      .query<{ version: number | null }, []>(
        'SELECT MAX(version) AS version FROM schema_migrations',
      )
      .get();
    let current = row?.version ?? 0;
    while (current < MIGRATIONS.length) {
      const version = current + 1;
      const sql = MIGRATIONS[current];
      if (sql === undefined) throw new Error(`missing migration ${version}`);
      const apply = this.db.transaction(() => {
        this.db.run(sql);
        this.db.run(
          'INSERT INTO schema_migrations (version, applied_at_ms) VALUES (?, ?)',
          [version, Date.now()],
        );
        this.db.run('UPDATE schema_version SET version = ?', [version]);
      });
      apply.immediate();
      current = version;
    }
    this.db.run('UPDATE schema_version SET version = ?', [current]);
    this.migrated = true;
  }

  registerTarget(target: {
    packageName: string;
    version: string;
    variant: string | null;
    classification: TaskClassification;
    targetId: string;
  }): void {
    const now = Date.now();
    this.db.run(
      `INSERT INTO targets
        (target_id, package_name, version, variant, classification, created_at_ms, updated_at_ms)
       VALUES (?, ?, ?, ?, ?, ?, ?)
       ON CONFLICT (target_id) DO UPDATE SET
         package_name = excluded.package_name,
         version = excluded.version,
         variant = excluded.variant,
         classification = excluded.classification,
         updated_at_ms = excluded.updated_at_ms`,
      [
        target.targetId,
        target.packageName,
        target.version,
        target.variant,
        target.classification,
        now,
        now,
      ],
    );
  }

  upsertTask(task: PlannedTask, state: TaskState): void {
    assertTaskState(state);
    const now = Date.now();
    const priority = classificationPriority(task.identity.classification);
    const taskJson = JSON.stringify(task);
    const identityJson = JSON.stringify(task.identity);
    const dependencyJson = JSON.stringify(task.dependencyKeys);
    const reasonsJson = JSON.stringify(task.unresolvedReasons);
    const tx = this.db.transaction(() => {
      const existing = this.db
        .query<{ state: TaskState }, [string]>(
          'SELECT state FROM tasks WHERE task_key = ?',
        )
        .get(task.taskKey.key);
      let nextState = state;
      if (existing) {
        const current = existing.state;
        if (TERMINAL_TASK_STATES.includes(current)) {
          // Accepted/rejected work is immutable and is never re-queued.
          nextState = current;
        } else if (
          current === 'leased' &&
          (state === 'pending' || state === 'blocked')
        ) {
          // A live lease is authoritative; a crashed lease is expired by
          // expireLeases/claimNext before it can be re-planned.
          nextState = 'leased';
        }
        this.db.run(
          `UPDATE tasks SET
             slug = ?, state = ?, priority = ?, classification = ?, review_type = ?,
             identity_json = ?, task_json = ?, dependency_keys_json = ?,
             unresolved_reasons_json = ?, updated_at_ms = ?
           WHERE task_key = ?`,
          [
            task.taskKey.slug,
            nextState,
            priority,
            task.identity.classification,
            task.identity.reviewType,
            identityJson,
            taskJson,
            dependencyJson,
            reasonsJson,
            now,
            task.taskKey.key,
          ],
        );
      } else {
        this.db.run(
          `INSERT INTO tasks (
             task_key, slug, state, priority, classification, review_type,
             identity_json, task_json, dependency_keys_json, unresolved_reasons_json,
             created_at_ms, updated_at_ms
           ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
          [
            task.taskKey.key,
            task.taskKey.slug,
            nextState,
            priority,
            task.identity.classification,
            task.identity.reviewType,
            identityJson,
            taskJson,
            dependencyJson,
            reasonsJson,
            now,
            now,
          ],
        );
      }
    });
    tx.immediate();
  }

  getTask(
    taskKey: string,
  ): { taskKey: string; state: TaskState; priority: number } | null {
    const row = this.db
      .query<
        { task_key: string; state: TaskState; priority: number },
        [string]
      >('SELECT task_key, state, priority FROM tasks WHERE task_key = ?')
      .get(taskKey);
    if (!row) return null;
    return { taskKey: row.task_key, state: row.state, priority: row.priority };
  }

  listTasks(
    state: TaskState | 'all',
  ): Array<{ taskKey: string; state: TaskState; priority: number }> {
    const rows =
      state === 'all'
        ? this.db
            .query<
              { task_key: string; state: TaskState; priority: number },
              []
            >(
              'SELECT task_key, state, priority FROM tasks ORDER BY priority, slug, task_key',
            )
            .all()
        : this.db
            .query<
              { task_key: string; state: TaskState; priority: number },
              [string]
            >(
              `SELECT task_key, state, priority FROM tasks
               WHERE state = ? ORDER BY priority, slug, task_key`,
            )
            .all(state);
    return rows.map((row) => ({
      taskKey: row.task_key,
      state: row.state,
      priority: row.priority,
    }));
  }

  /** Extended filter: taskKeys restricts claiming to the current run's plan. */
  claimNext(filter: ClaimFilter): TaskLease | null {
    if (!Number.isFinite(filter.leaseMs) || filter.leaseMs <= 0) {
      throw new Error('leaseMs must be a positive number');
    }
    const allowed = filter.taskKeys ? new Set(filter.taskKeys) : null;
    const claim = this.db.transaction((): TaskLease | null => {
      this.expireInternal(filter.nowMs);
      const candidates = this.db
        .query<TaskRow, []>(
          `SELECT task_key, slug, state, priority, dependency_keys_json, unresolved_reasons_json
           FROM tasks
           WHERE state = 'pending'
           ORDER BY priority ASC, slug ASC, task_key ASC`,
        )
        .all();
      let selected: TaskRow | null = null;
      for (const candidate of candidates) {
        if (allowed && !allowed.has(candidate.task_key)) continue;
        const reasons = JSON.parse(
          candidate.unresolved_reasons_json,
        ) as unknown[];
        if (reasons.length > 0) continue;
        const dependencies = JSON.parse(
          candidate.dependency_keys_json,
        ) as string[];
        if (!dependencies.every((key) => filter.dependencySatisfied(key)))
          continue;
        selected = candidate;
        break;
      }
      if (!selected) return null;

      this.db.run(
        `UPDATE counters SET value = value + 1 WHERE name = 'fencing'`,
      );
      const counter = this.db
        .query<{ value: number }, [string]>(
          'SELECT value FROM counters WHERE name = ?',
        )
        .get('fencing');
      const fencingToken = toCount(counter?.value);
      if (fencingToken <= 0) throw new Error('fencing counter failed');

      this.db.run(
        `UPDATE tasks SET state = 'leased', updated_at_ms = ? WHERE task_key = ? AND state = 'pending'`,
        [filter.nowMs, selected.task_key],
      );
      const expiresAtMs = filter.nowMs + filter.leaseMs;
      const inserted = this.db.run(
        `INSERT INTO attempts
           (task_key, run_id, role, fencing_token, state, lease_ms, started_at_ms, updated_at_ms, expires_at_ms)
         VALUES (?, ?, 'extractor', ?, 'active', ?, ?, ?, ?)`,
        [
          selected.task_key,
          filter.runId,
          fencingToken,
          filter.leaseMs,
          filter.nowMs,
          filter.nowMs,
          expiresAtMs,
        ],
      );
      const attemptId = toCount(inserted.lastInsertRowid);
      return {
        taskKey: selected.task_key,
        attemptId,
        fencingToken,
        expiresAtMs,
      };
    });
    return claim.immediate();
  }

  heartbeat(lease: TaskLease, nowMs: number): boolean {
    const attempt = this.db
      .query<
        {
          state: AttemptState;
          fencing_token: number;
          lease_ms: number;
          expires_at_ms: number;
        },
        [number, string]
      >(
        `SELECT state, fencing_token, lease_ms, expires_at_ms
         FROM attempts WHERE id = ? AND task_key = ?`,
      )
      .get(lease.attemptId, lease.taskKey);
    if (!attempt) return false;
    if (attempt.state !== 'active') return false;
    if (attempt.fencing_token !== lease.fencingToken) return false;
    if (attempt.expires_at_ms <= nowMs) return false;
    const expiresAtMs = nowMs + attempt.lease_ms;
    const updated = this.db.run(
      `UPDATE attempts SET updated_at_ms = ?, expires_at_ms = ?
       WHERE id = ? AND state = 'active' AND fencing_token = ?`,
      [nowMs, expiresAtMs, lease.attemptId, lease.fencingToken],
    );
    return updated.changes === 1;
  }

  expireLeases(nowMs: number): number[] {
    const expire = this.db.transaction((): number[] =>
      this.expireInternal(nowMs),
    );
    return expire.immediate();
  }

  private expireInternal(nowMs: number): number[] {
    const overdue = this.db
      .query<{ id: number; task_key: string; fencing_token: number }, [number]>(
        `SELECT id, task_key, fencing_token FROM attempts
         WHERE state = 'active' AND expires_at_ms <= ?`,
      )
      .all(nowMs);
    const tokens: number[] = [];
    for (const attempt of overdue) {
      const updated = this.db.run(
        `UPDATE attempts SET state = 'expired', finished_at_ms = ?, updated_at_ms = ?
         WHERE id = ? AND state = 'active'`,
        [nowMs, nowMs, attempt.id],
      );
      if (updated.changes !== 1) continue;
      this.db.run(
        `UPDATE tasks SET state = 'pending', updated_at_ms = ?
         WHERE task_key = ? AND state = 'leased'`,
        [nowMs, attempt.task_key],
      );
      tokens.push(attempt.fencing_token);
    }
    return tokens;
  }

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
  }): { persisted: boolean; reason: string | null } {
    const persist = this.db.transaction(
      (): { persisted: boolean; reason: string | null } => {
        const attempt = this.db
          .query<AttemptRow, [number, string]>(
            `SELECT id, task_key, run_id, fencing_token, state, lease_ms, expires_at_ms
           FROM attempts WHERE id = ? AND task_key = ?`,
          )
          .get(entry.attemptId, entry.taskKey);
        const task = this.db
          .query<{ state: TaskState }, [string]>(
            'SELECT state FROM tasks WHERE task_key = ?',
          )
          .get(entry.taskKey);

        this.insertUsage(
          attempt?.run_id ?? null,
          entry.taskKey,
          attempt ? attempt.id : null,
          'extractor',
          entry.usage,
          entry.nowMs,
        );

        let staleReason: string | null = null;
        if (!attempt) {
          staleReason = 'unknown-attempt';
        } else if (attempt.fencing_token !== entry.fencingToken) {
          staleReason = 'stale-fencing-token';
        } else if (attempt.state !== 'active') {
          staleReason = 'attempt-not-active';
        } else {
          const latest = this.db
            .query<{ fencing_token: number | null }, [string]>(
              'SELECT MAX(fencing_token) AS fencing_token FROM attempts WHERE task_key = ?',
            )
            .get(entry.taskKey);
          if (toNullableCount(latest?.fencing_token) !== entry.fencingToken) {
            staleReason = 'stale-fencing-token';
          } else if (!task) {
            staleReason = 'unknown-task';
          } else if (task.state !== 'leased') {
            staleReason = `task-not-leased:${task.state}`;
          }
        }
        if (staleReason !== null) {
          return { persisted: false, reason: staleReason };
        }

        let validationFailed = false;
        let status: OutputValidationStatus;
        let reasons: string[];
        let outputJson: string | null = null;
        if ('validationFailed' in entry.result) {
          validationFailed = true;
          status = entry.result.status;
          reasons = entry.result.reasons;
        } else {
          status = entry.result.status;
          reasons = entry.result.reasons;
          outputJson = JSON.stringify(entry.result.output);
        }
        this.db.run(
          `INSERT INTO results
           (task_key, attempt_id, run_id, validation_status, output_json, reasons_json,
            model_json, created_at_ms)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
          [
            entry.taskKey,
            entry.attemptId,
            attempt!.run_id,
            status,
            outputJson,
            JSON.stringify(reasons),
            entry.model ? JSON.stringify(entry.model) : null,
            entry.nowMs,
          ],
        );
        if (validationFailed) {
          this.db.run(
            `UPDATE attempts SET state = 'completed', finished_at_ms = ?, updated_at_ms = ?
           WHERE id = ? AND state = 'active'`,
            [entry.nowMs, entry.nowMs, entry.attemptId],
          );
          this.db.run(
            `UPDATE tasks SET state = 'failed', last_error = ?, updated_at_ms = ?
           WHERE task_key = ? AND state = 'leased'`,
            [status, entry.nowMs, entry.taskKey],
          );
        }
        // A valid result leaves the attempt active until recordReview decides.
        // If the process dies between persist and review, lease expiry reclaims
        // the task instead of stranding it in 'leased' forever.
        return { persisted: true, reason: null };
      },
    );
    return persist.immediate();
  }

  private insertUsage(
    runId: number | null,
    taskKey: string,
    attemptId: number | null,
    role: ModelRole,
    usage: UsageRecord,
    nowMs: number,
  ): number {
    const inserted = this.db.run(
      `INSERT INTO usage (
         run_id, task_key, attempt_id, role, requests, input_tokens, output_tokens,
         cache_read_tokens, cache_write_tokens, reasoning_tokens, total_tokens,
         tool_calls, cost_usd, cost_unknown, created_at_ms, completeness
       ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      [
        runId,
        taskKey,
        attemptId,
        role,
        usage.requests,
        usage.inputTokens,
        usage.outputTokens,
        usage.cacheReadTokens,
        usage.cacheWriteTokens,
        usage.reasoningTokens,
        usage.totalTokens,
        usage.toolCalls,
        usage.costUsd,
        usage.costUnknown ? 1 : 0,
        nowMs,
        usage.completeness ?? null,
      ],
    );
    return toCount(inserted.lastInsertRowid);
  }

  recordUsage(entry: RecordUsageEntry): void {
    this.insertUsage(
      entry.runId,
      entry.taskKey,
      entry.attemptId,
      entry.role,
      entry.usage,
      entry.nowMs,
    );
  }

  recordReview(review: ReviewEntry): void {
    this.recordReviewInternal(review, null);
  }

  recordReviewOutcome(
    review: ReviewEntry,
    finalState: TaskState,
    reason: string | null,
  ): void {
    assertTaskState(finalState);
    this.recordReviewInternal(review, { state: finalState, reason });
  }

  private recordReviewInternal(
    review: ReviewEntry,
    forced: { state: TaskState; reason: string | null } | null,
  ): void {
    const record = this.db.transaction(() => {
      const task = this.db
        .query<{ state: TaskState }, [string]>(
          'SELECT state FROM tasks WHERE task_key = ?',
        )
        .get(review.taskKey);
      if (!task)
        throw new Error(`cannot review unknown task: ${review.taskKey}`);
      if (TERMINAL_TASK_STATES.includes(task.state)) {
        throw new Error(
          `cannot review terminal task ${review.taskKey}: ${task.state}`,
        );
      }
      const attempt = this.db
        .query<
          {
            id: number;
            state: AttemptState;
            fencing_token: number;
            expires_at_ms: number;
          },
          [number, string]
        >(
          'SELECT id, state, fencing_token, expires_at_ms FROM attempts WHERE id = ? AND task_key = ?',
        )
        .get(review.attemptId, review.taskKey);
      if (!attempt)
        throw new Error(`cannot review unknown attempt ${review.attemptId}`);
      if (attempt.state !== 'active') {
        throw new Error(
          `cannot review non-active attempt ${review.attemptId}: ${attempt.state}`,
        );
      }
      if (attempt.expires_at_ms <= review.nowMs) {
        throw new Error(`cannot review expired attempt ${review.attemptId}`);
      }
      const latest = this.db
        .query<{ fencing_token: number | null }, [string]>(
          'SELECT MAX(fencing_token) AS fencing_token FROM attempts WHERE task_key = ?',
        )
        .get(review.taskKey);
      if (toNullableCount(latest?.fencing_token) !== attempt.fencing_token) {
        throw new Error(
          `cannot review stale attempt ${review.attemptId}: ${review.taskKey}`,
        );
      }

      this.db.run(
        `INSERT INTO reviews (task_key, attempt_id, decision, reviewer_model, reasons_json, created_at_ms)
         VALUES (?, ?, ?, ?, ?, ?)`,
        [
          review.taskKey,
          review.attemptId,
          review.decision,
          review.reviewerModel,
          JSON.stringify(review.reasons),
          review.nowMs,
        ],
      );
      const nextState: TaskState =
        forced !== null
          ? forced.state
          : review.decision === 'accept'
            ? 'completed-accepted'
            : review.decision === 'reject'
              ? 'completed-rejected'
              : 'pending';
      this.db.run(
        `UPDATE tasks SET state = ?, last_error = COALESCE(?, last_error), updated_at_ms = ?
         WHERE task_key = ?`,
        [nextState, forced?.reason ?? null, review.nowMs, review.taskKey],
      );
      const attemptState: AttemptState =
        forced !== null
          ? nextState === 'completed-accepted' ||
            nextState === 'completed-rejected'
            ? 'completed'
            : 'aborted'
          : review.decision === 'defer'
            ? 'aborted'
            : 'completed';
      this.db.run(
        `UPDATE attempts SET state = ?, finished_at_ms = ?, updated_at_ms = ?
         WHERE id = ? AND state = 'active'`,
        [attemptState, review.nowMs, review.nowMs, review.attemptId],
      );
    });
    record.immediate();
  }

  /**
   * Resolved model recorded with each accepted result, keyed by task key.
   * Joins accepted reviews to the result produced by the reviewed attempt so a
   * stale or rejected attempt can never contribute a model record.
   */
  getAcceptedModels(): Record<
    string,
    { role: ModelRole; selector: string; modelId: string | null }
  > {
    const rows = this.db
      .query<{ task_key: string; model_json: string | null }, []>(
        `SELECT t.task_key AS task_key, r.model_json AS model_json
         FROM tasks t
         JOIN reviews v ON v.task_key = t.task_key AND v.decision = 'accept'
         JOIN results r ON r.task_key = v.task_key AND r.attempt_id = v.attempt_id
         WHERE t.state = 'completed-accepted' AND r.model_json IS NOT NULL
         ORDER BY v.id DESC, r.id DESC`,
      )
      .all();
    const accepted: Record<
      string,
      { role: ModelRole; selector: string; modelId: string | null }
    > = {};
    for (const row of rows) {
      if (accepted[row.task_key] !== undefined) continue;
      let parsed: unknown;
      try {
        parsed = JSON.parse(row.model_json!);
      } catch {
        continue;
      }
      if (
        parsed === null ||
        typeof parsed !== 'object' ||
        Array.isArray(parsed)
      )
        continue;
      const record = parsed as Record<string, unknown>;
      const rawRole = record.role;
      let role: ModelRole;
      if (
        rawRole === 'extractor' ||
        rawRole === 'analyst' ||
        rawRole === 'reviewer'
      ) {
        role = rawRole;
      } else {
        continue;
      }
      const selector = record.selector;
      if (typeof selector !== 'string' || selector.length === 0) continue;
      accepted[row.task_key] = {
        role,
        selector,
        modelId: typeof record.modelId === 'string' ? record.modelId : null,
      };
    }
    return accepted;
  }

  releaseAttempt(
    attemptId: number,
    fencingToken: number,
    state: AttemptState,
    nowMs: number,
  ): boolean {
    if (state === 'active')
      throw new Error('releaseAttempt cannot leave an attempt active');
    const updated = this.db.run(
      `UPDATE attempts SET state = ?, finished_at_ms = ?, updated_at_ms = ?
       WHERE id = ? AND state = 'active' AND fencing_token = ?`,
      [state, nowMs, nowMs, attemptId, fencingToken],
    );
    return updated.changes === 1;
  }

  adjustPriority(taskKey: string, delta: number, nowMs: number): void {
    this.db.run(
      'UPDATE tasks SET priority = priority + ?, updated_at_ms = ? WHERE task_key = ?',
      [delta, nowMs, taskKey],
    );
  }

  attemptCount(taskKey: string, runId: number): number {
    const row = this.db
      .query<{ count: number }, [string, number]>(
        'SELECT COUNT(*) AS count FROM attempts WHERE task_key = ? AND run_id = ?',
      )
      .get(taskKey, runId);
    return toCount(row?.count);
  }

  setTaskState(
    taskKey: string,
    state: TaskState,
    nowMs: number,
    reason: string | null,
  ): boolean {
    assertTaskState(state);
    const updated = this.db.run(
      `UPDATE tasks SET state = ?, last_error = ?, updated_at_ms = ?
       WHERE task_key = ?
         AND state NOT IN ('completed-accepted', 'completed-rejected')`,
      [state, reason, nowMs, taskKey],
    );
    return updated.changes === 1;
  }

  beginRun(
    kind: 'plan' | 'run' | 'apply' | 'publish',
    configDigest: string,
    nowMs: number,
  ): number {
    const tokenCap = this.options.tokenCap ?? null;
    const inserted = this.db.run(
      `INSERT INTO runs (kind, config_digest, status, started_at_ms, measured_tokens, token_cap)
       VALUES (?, ?, 'running', ?, 0, ?)`,
      [kind, configDigest, nowMs, tokenCap],
    );
    return toCount(inserted.lastInsertRowid);
  }

  endRun(
    runId: number,
    status: 'completed' | 'aborted' | 'failed',
    nowMs: number,
  ): void {
    const updated = this.db.run(
      `UPDATE runs SET status = ?, finished_at_ms = ? WHERE id = ? AND status = 'running'`,
      [status, nowMs, runId],
    );
    if (updated.changes !== 1) {
      throw new Error(`cannot finish unknown or finished run: ${runId}`);
    }
  }

  reserveBudget(runId: number, worstCaseTokens: number, nowMs: number): void {
    if (!Number.isFinite(worstCaseTokens) || worstCaseTokens < 0) {
      throw new Error(
        `worstCaseTokens must be a finite non-negative number: ${worstCaseTokens}`,
      );
    }
    const run = this.db
      .query<{ id: number }, [number]>('SELECT id FROM runs WHERE id = ?')
      .get(runId);
    if (!run)
      throw new Error(`cannot reserve budget for unknown run: ${runId}`);
    this.db.run(
      `INSERT INTO budget_reservations (run_id, worst_case_tokens, reconciled, created_at_ms)
       VALUES (?, ?, 0, ?)`,
      [runId, Math.ceil(worstCaseTokens), nowMs],
    );
  }

  reconcileBudget(runId: number, measuredTokens: number): void {
    if (!Number.isFinite(measuredTokens) || measuredTokens < 0) {
      throw new Error(
        `measuredTokens must be a finite non-negative number: ${measuredTokens}`,
      );
    }
    const reconcile = this.db.transaction(() => {
      this.db.run(
        'UPDATE runs SET measured_tokens = measured_tokens + ? WHERE id = ?',
        [Math.ceil(measuredTokens), runId],
      );
      const open = this.db
        .query<{ id: number }, [number]>(
          `SELECT id FROM budget_reservations
           WHERE run_id = ? AND reconciled = 0 ORDER BY id ASC LIMIT 1`,
        )
        .get(runId);
      if (open) {
        this.db.run(
          'UPDATE budget_reservations SET reconciled = 1 WHERE id = ?',
          [open.id],
        );
      }
    });
    reconcile.immediate();
  }

  budgetState(runId: number): {
    reserved: number;
    measured: number;
    cap: number | null;
    exhausted: boolean;
  } {
    const run = this.db
      .query<{ measured_tokens: number; token_cap: number | null }, [number]>(
        'SELECT measured_tokens, token_cap FROM runs WHERE id = ?',
      )
      .get(runId);
    if (!run) return { reserved: 0, measured: 0, cap: null, exhausted: false };
    const reservedRow = this.db
      .query<{ reserved: number | null }, [number]>(
        `SELECT SUM(worst_case_tokens) AS reserved FROM budget_reservations
         WHERE run_id = ? AND reconciled = 0`,
      )
      .get(runId);
    const reserved = toCount(reservedRow?.reserved);
    const measured = toCount(run.measured_tokens);
    const cap = toNullableCount(run.token_cap);
    const exhausted = cap !== null && measured + reserved >= cap;
    return { reserved, measured, cap, exhausted };
  }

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
  } {
    const tasks: Record<TaskState, number> = {
      pending: 0,
      leased: 0,
      blocked: 0,
      'completed-accepted': 0,
      'completed-rejected': 0,
      failed: 0,
    };
    for (const row of this.db
      .query<{ state: TaskState; count: number }, []>(
        'SELECT state, COUNT(*) AS count FROM tasks GROUP BY state',
      )
      .all()) {
      tasks[row.state] = toCount(row.count);
    }

    const attempts = {
      total: 0,
      active: 0,
      completed: 0,
      aborted: 0,
      expired: 0,
    };
    for (const row of this.db
      .query<{ state: AttemptState; count: number }, []>(
        'SELECT state, COUNT(*) AS count FROM attempts GROUP BY state',
      )
      .all()) {
      attempts[row.state] = toCount(row.count);
      attempts.total += toCount(row.count);
    }

    const usageRow = this.db
      .query<
        {
          total_tokens: number | null;
          requests: number | null;
          cost_usd: number | null;
          known_costs: number;
          cost_unknown_count: number;
        },
        []
      >(
        `SELECT
           SUM(total_tokens) AS total_tokens,
           SUM(requests) AS requests,
           SUM(cost_usd) AS cost_usd,
           COUNT(cost_usd) AS known_costs,
           SUM(cost_unknown) AS cost_unknown_count
         FROM usage`,
      )
      .get();
    const knownCosts = toCount(usageRow?.known_costs);
    const reviews = { accept: 0, reject: 0, defer: 0 };
    for (const row of this.db
      .query<{ decision: ReviewDecision; count: number }, []>(
        'SELECT decision, COUNT(*) AS count FROM reviews GROUP BY decision',
      )
      .all()) {
      reviews[row.decision] = toCount(row.count);
    }
    const runsRow = this.db
      .query<{ count: number }, []>('SELECT COUNT(*) AS count FROM runs')
      .get();

    return {
      tasks,
      attempts,
      usage: {
        totalTokens: toCount(usageRow?.total_tokens),
        requests: toCount(usageRow?.requests),
        costUsd: knownCosts > 0 ? toNullableCount(usageRow?.cost_usd) : null,
        costUnknownCount: toCount(usageRow?.cost_unknown_count),
      },
      reviews,
      runs: toCount(runsRow?.count),
    };
  }

  exportLedger(): unknown {
    const parseJson = (value: string | null): unknown => {
      if (value === null) return null;
      try {
        return JSON.parse(value) as unknown;
      } catch {
        return null;
      }
    };
    return {
      schemaVersion: 1,
      targets: this.db
        .query<
          {
            target_id: string;
            package_name: string;
            version: string;
            variant: string | null;
            classification: string;
          },
          []
        >(
          `SELECT target_id, package_name, version, variant, classification
           FROM targets ORDER BY target_id`,
        )
        .all()
        .map((row) => ({
          targetId: row.target_id,
          packageName: row.package_name,
          version: row.version,
          variant: row.variant,
          classification: row.classification,
        })),
      tasks: this.db
        .query<
          {
            task_key: string;
            slug: string;
            state: TaskState;
            priority: number;
            classification: string;
            identity_json: string;
            task_json: string;
          },
          []
        >(
          `SELECT task_key, slug, state, priority, classification, identity_json, task_json
           FROM tasks ORDER BY priority, slug, task_key`,
        )
        .all()
        .map((row) => ({
          taskKey: row.task_key,
          slug: row.slug,
          state: row.state,
          priority: row.priority,
          classification: row.classification,
          identity: parseJson(row.identity_json),
          task: parseJson(row.task_json),
        })),
      attempts: this.db
        .query<
          {
            id: number;
            task_key: string;
            run_id: number;
            role: string;
            fencing_token: number;
            state: AttemptState;
            started_at_ms: number;
            expires_at_ms: number;
            finished_at_ms: number | null;
          },
          []
        >(
          `SELECT id, task_key, run_id, role, fencing_token, state, started_at_ms,
                  expires_at_ms, finished_at_ms
           FROM attempts ORDER BY id`,
        )
        .all()
        .map((row) => ({
          attemptId: row.id,
          taskKey: row.task_key,
          runId: row.run_id,
          role: row.role,
          fencingToken: row.fencing_token,
          state: row.state,
          startedAtMs: row.started_at_ms,
          expiresAtMs: row.expires_at_ms,
          finishedAtMs: row.finished_at_ms,
        })),
      results: this.db
        .query<
          {
            task_key: string;
            attempt_id: number;
            run_id: number;
            validation_status: string;
            output_json: string | null;
            reasons_json: string;
            model_json: string | null;
          },
          []
        >(
          `SELECT task_key, attempt_id, run_id, validation_status, output_json,
                  reasons_json, model_json
           FROM results ORDER BY id`,
        )
        .all()
        .map((row) => ({
          taskKey: row.task_key,
          attemptId: row.attempt_id,
          runId: row.run_id,
          validationStatus: row.validation_status,
          output: parseJson(row.output_json),
          reasons: parseJson(row.reasons_json),
          model: parseJson(row.model_json),
        })),
      reviews: this.db
        .query<
          {
            task_key: string;
            attempt_id: number | null;
            decision: ReviewDecision;
            reviewer_model: string | null;
            reasons_json: string;
          },
          []
        >(
          `SELECT task_key, attempt_id, decision, reviewer_model, reasons_json
           FROM reviews ORDER BY id`,
        )
        .all()
        .map((row) => ({
          taskKey: row.task_key,
          attemptId: row.attempt_id,
          decision: row.decision,
          reviewerModel: row.reviewer_model,
          reasons: parseJson(row.reasons_json),
        })),
      usage: this.db
        .query<
          {
            run_id: number | null;
            task_key: string;
            attempt_id: number | null;
            role: string;
            requests: number;
            input_tokens: number;
            output_tokens: number;
            total_tokens: number;
            cost_usd: number | null;
            cost_unknown: number;
            completeness: 'complete' | 'lower-bound' | null;
          },
          []
        >(
          `SELECT run_id, task_key, attempt_id, role, requests, input_tokens, output_tokens,
                  total_tokens, cost_usd, cost_unknown, completeness
           FROM usage ORDER BY id`,
        )
        .all()
        .map((row) => ({
          runId: row.run_id,
          taskKey: row.task_key,
          attemptId: row.attempt_id,
          role: row.role,
          requests: row.requests,
          inputTokens: row.input_tokens,
          outputTokens: row.output_tokens,
          totalTokens: row.total_tokens,
          costUsd: row.cost_usd,
          costUnknown: row.cost_unknown === 1,
          ...(row.completeness === null
            ? {}
            : { completeness: row.completeness }),
        })),
      runs: this.db
        .query<
          {
            id: number;
            kind: string;
            config_digest: string;
            status: string;
            started_at_ms: number;
            finished_at_ms: number | null;
            measured_tokens: number;
            token_cap: number | null;
          },
          []
        >(
          `SELECT id, kind, config_digest, status, started_at_ms, finished_at_ms,
                  measured_tokens, token_cap
           FROM runs ORDER BY id`,
        )
        .all()
        .map((row) => ({
          runId: row.id,
          kind: row.kind,
          configDigest: row.config_digest,
          status: row.status,
          startedAtMs: row.started_at_ms,
          finishedAtMs: row.finished_at_ms,
          measuredTokens: row.measured_tokens,
          tokenCap: row.token_cap,
        })),
      budgetReservations: this.db
        .query<
          {
            id: number;
            run_id: number;
            worst_case_tokens: number;
            reconciled: number;
          },
          []
        >(
          `SELECT id, run_id, worst_case_tokens, reconciled
           FROM budget_reservations ORDER BY id`,
        )
        .all()
        .map((row) => ({
          reservationId: row.id,
          runId: row.run_id,
          worstCaseTokens: row.worst_case_tokens,
          reconciled: row.reconciled === 1,
        })),
    };
  }

  close(): void {
    this.db.close();
  }
}

export function createStorage(
  sqlitePath: string,
  options: StorageOptions = {},
): InsightsStorage {
  if (sqlitePath.length === 0)
    throw new Error('storage path must be non-empty');
  return new SqliteReviewStorage(sqlitePath, options);
}
