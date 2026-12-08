import { Database } from 'bun:sqlite';
import { afterEach, describe, expect, test } from 'bun:test';
import { generateKeyPairSync } from 'node:crypto';
import { mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { sha256Hex } from './paths';
import { canonicalJson } from './publisher';
import {
  buildPromotionReport,
  promotionReportDigest,
  signPromotionReport,
  type PromotionCurrentState,
  type PromotionReportEnvelope,
  type PromotionReportInput,
  type PromotionSignerEnrollment,
  type PromotionTarget,
} from './promotion-report';
import {
  createPromotionStore,
  promotionApprovalAttribution,
  PromotionStoreError,
  type PromotionApprovalInput,
  type PromotionEventDeliveryInput,
  type PromotionReportRecord,
  type PromotionStore,
  type PromotionStoreOptions,
} from './promotion-store';

const temporaryDirectories: string[] = [];

afterEach(() => {
  for (const directory of temporaryDirectories.splice(0)) {
    rmSync(directory, { recursive: true, force: true });
  }
});

function databasePath(): string {
  const directory = mkdtempSync(join(tmpdir(), 'promotion-store-'));
  temporaryDirectories.push(directory);
  return join(directory, 'promotion.sqlite');
}

const signer = generateKeyPairSync('ed25519');
const secondSigner = generateKeyPairSync('ed25519');
const PRIVATE_KEY_PEM = signer.privateKey
  .export({ type: 'pkcs8', format: 'pem' })
  .toString();
const SECOND_PRIVATE_KEY_PEM = secondSigner.privateKey
  .export({ type: 'pkcs8', format: 'pem' })
  .toString();
const SIGNER_ID = 'test-signer';
const SECOND_SIGNER_ID = 'second-signer';

const A = 'a'.repeat(40);
const B = 'b'.repeat(40);
const C = 'c'.repeat(40);
const T0 = Date.parse('2026-12-03T00:00:00.000Z');
const T1 = T0 + 10_000;
const NOW = T0 + 1_000;

const TARGET: PromotionTarget = {
  repository: 'aidans-patches/aidans-patches',
  candidateBranch: 'dev',
  baseBranch: 'main',
  channel: 'stable',
};

function publicKeyPem(pair: typeof signer): string {
  return pair.publicKey.export({ type: 'spki', format: 'pem' }).toString();
}

const ENROLLMENT: PromotionSignerEnrollment = {
  signers: [
    {
      signerId: SIGNER_ID,
      publicKeyPem: publicKeyPem(signer),
      targets: [TARGET],
    },
    {
      signerId: SECOND_SIGNER_ID,
      publicKeyPem: publicKeyPem(secondSigner),
      targets: [TARGET],
    },
  ],
  revokedSignerIds: [],
};

function storeOptions(
  overrides: Partial<PromotionStoreOptions> = {},
): PromotionStoreOptions {
  return { enrollment: ENROLLMENT, ...overrides };
}

function iso(ms: number): string {
  return new Date(ms).toISOString();
}

function digest(label: string): string {
  return sha256Hex(`promotion-store-fixture:${label}`);
}

function reportInput(
  overrides: Partial<PromotionReportInput> = {},
): PromotionReportInput {
  return {
    target: TARGET,
    candidateRevision: A,
    baseRevision: B,
    intendedUse: 'real-approval',
    reviewProvider: {
      kind: 'omp',
      production: true,
      identityDigest: digest('review-provider'),
    },
    relevantInputs: [
      {
        path: 'insights/apps/com.example/1.0.0.json',
        kind: 'research-delta',
        sha256: digest('observation'),
      },
      {
        path: 'insights/registry.json',
        kind: 'registry',
        sha256: digest('registry'),
      },
    ],
    metadata: {
      path: 'patches-list.json',
      sha256: digest('metadata'),
    },
    bundle: { version: '2026.12.1', sha256: digest('bundle') },
    targetFingerprint: digest('target'),
    sourceClosure: {
      revision: A,
      fingerprint: digest('closure'),
      completeness: 'unverified',
    },
    validation: {
      status: 'passed',
      validatorVersion: 'validator-v1',
      validatorDigest: digest('validator'),
      resultDigest: digest('validation-result'),
    },
    evidenceDigest: digest('evidence'),
    engine: { version: 'review-engine-v1', digest: digest('engine') },
    promptPolicyDigest: digest('prompt-policy'),
    schemaPolicyDigest: digest('schema-policy'),
    modelConfigDigest: digest('model-config'),
    enforcementPolicyDigest: digest('enforcement-policy'),
    research: {
      status: 'completed',
      agent: 'omp:analyst',
      result: 'Bounded research found no unresolved target gaps.',
      verdictRefs: [],
    },
    createdAtIso: iso(T0),
    expiresAtIso: iso(T1),
    ...overrides,
  };
}

function signedEnvelope(
  overrides: Partial<PromotionReportInput> = {},
  privateKeyPem = PRIVATE_KEY_PEM,
  signerId = SIGNER_ID,
): PromotionReportEnvelope {
  const base = reportInput(overrides);
  const input: PromotionReportInput =
    overrides.candidateRevision !== undefined &&
    overrides.sourceClosure === undefined
      ? {
          ...base,
          sourceClosure: {
            ...base.sourceClosure,
            revision: overrides.candidateRevision,
          },
        }
      : base;
  return signPromotionReport({
    report: buildPromotionReport(input),
    signerId,
    privateKeyPem,
  });
}

function currentState(
  report: PromotionReportRecord['report'],
  overrides: Partial<PromotionCurrentState> = {},
): PromotionCurrentState {
  return {
    target: report.target,
    candidateRevision: report.candidateRevision,
    baseRevision: report.baseRevision,
    intendedUse: report.intendedUse,
    reviewProvider: report.reviewProvider,
    relevantInputFingerprint: report.relevantInputFingerprint,
    reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
    metadataSha256: report.metadata.sha256,
    bundleVersion: report.bundle.version,
    bundleSha256: report.bundle.sha256,
    targetFingerprint: report.targetFingerprint,
    sourceClosureFingerprint: report.sourceClosure.fingerprint,
    ...overrides,
  };
}

function append(
  store: PromotionStore,
  envelope: PromotionReportEnvelope,
  nowMs = NOW,
): PromotionReportRecord {
  return store.appendReport(envelope, {
    nowMs,
    current: currentState(envelope.report),
    expectedReportId: envelope.report.reportId,
    expectedReportDigest: promotionReportDigest(envelope.report),
  });
}

function approve(
  store: PromotionStore,
  report: PromotionReportRecord,
  overrides: Partial<PromotionApprovalInput> = {},
  nowMs = NOW,
) {
  return store.appendApproval(approvalInput(report, overrides), {
    nowMs,
    current: currentState(report.report),
  });
}

function approvalInput(
  report: PromotionReportRecord,
  overrides: Partial<PromotionApprovalInput> = {},
): PromotionApprovalInput {
  return {
    approvalId: 'ap-1',
    reportId: report.reportId,
    reportDigest: report.reportDigest,
    reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
    actor: {
      numericId: 42,
      login: 'maintainer',
      permission: 'maintain',
      kind: 'user',
    },
    sourceCommentId: 9001,
    commandDigest: sha256Hex('command-1'),
    approvedAtMs: T0 + 1_000,
    expiresAtMs: null,
    attributionVersion: 'attribution-v1',
    ...overrides,
  };
}

function deliveryInput(
  overrides: Partial<PromotionEventDeliveryInput> = {},
): PromotionEventDeliveryInput {
  const merged: PromotionEventDeliveryInput = {
    deliveryId: 'delivery-1',
    source: 'webhook',
    eventKind: 'push',
    repository: TARGET.repository,
    ref: 'refs/heads/dev',
    resolvedRevision: A,
    payloadDigest: sha256Hex('payload-1'),
    coalescingKey: null,
    authentication: {
      authenticated: true,
      method: 'hmac',
      evidenceDigest: sha256Hex('hmac-evidence'),
    },
    receivedAtMs: T0 + 2_000,
    ...overrides,
  };
  if (
    merged.source === 'webhook' &&
    !Object.hasOwn(overrides, 'coalescingKey')
  ) {
    merged.coalescingKey = `d${sha256Hex(
      `${merged.repository}|${merged.ref}|${merged.resolvedRevision}`,
    )}:p${merged.payloadDigest}`;
  }
  return merged;
}

function expectPromotionError(
  action: () => unknown,
  code: PromotionStoreError['code'],
): void {
  try {
    action();
  } catch (error) {
    expect(error).toBeInstanceOf(PromotionStoreError);
    expect((error as PromotionStoreError).code).toBe(code);
    return;
  }
  throw new Error(`expected PromotionStoreError ${code}`);
}

function withStore(
  action: (store: PromotionStore) => void,
  options: PromotionStoreOptions = storeOptions(),
): void {
  const store = createPromotionStore(':memory:', options);
  try {
    action(store);
  } finally {
    store.close();
  }
}

describe('promotion store: signed report envelopes', () => {
  test('persists only verified envelopes and uses shared digest/fingerprint', () => {
    withStore((store) => {
      const envelope = signedEnvelope();
      const first = append(store, envelope);
      expect(first.reportDigest).toBe(promotionReportDigest(first.report));
      expect(first.reviewedRelevantInputFingerprint).toBe(
        first.report.reviewedRelevantInputFingerprint,
      );
      expect(first.envelopeDigest).toBe(sha256Hex(canonicalJson(envelope)));
      expect(first.envelope.signature).toEqual(envelope.signature);
      expect(first.target).toEqual(first.report.target);
      expect(first.statusReason).toBe('CURRENT');

      const fresh = append(
        store,
        signedEnvelope({
          candidateRevision: C,
          createdAtIso: iso(T0 + 3_000),
        }),
        T0 + 3_000,
      );
      expect(fresh.reviewedRelevantInputFingerprint).toBe(
        first.reviewedRelevantInputFingerprint,
      );
      expect(fresh.reportDigest).not.toBe(first.reportDigest);
    });
  });

  test('rejects tampered bytes, unknown/revoked signers, scope mismatch and pins', () => {
    withStore((store) => {
      const envelope = signedEnvelope();
      const tampered = structuredClone(envelope) as {
        report: { research: { result: string } };
      } & PromotionReportEnvelope;
      tampered.report.research.result = 'tampered advisory text';
      expectPromotionError(
        () => append(store, tampered),
        'REPORT_VERIFICATION_FAILED',
      );

      const badSignature: PromotionReportEnvelope = {
        ...envelope,
        signature: {
          ...envelope.signature,
          signatureBase64: `${'A'.repeat(86)}==`,
        },
      };
      expectPromotionError(
        () => append(store, badSignature),
        'REPORT_VERIFICATION_FAILED',
      );

      const controlledTest = signedEnvelope({
        intendedUse: 'controlled-test',
        reviewProvider: {
          kind: 'fake',
          production: false,
          identityDigest: digest('fake-provider'),
        },
      });
      expectPromotionError(
        () => append(store, controlledTest),
        'REPORT_VERIFICATION_FAILED',
      );

      expectPromotionError(
        () =>
          store.appendReport(envelope, {
            nowMs: NOW,
            current: currentState(envelope.report),
          }),
        'INVALID_INPUT',
      );

      expectPromotionError(
        () =>
          store.appendReport(envelope, {
            nowMs: NOW,
            current: currentState(envelope.report),
            expectedReportId: 'rpt-' + 'f'.repeat(64),
            expectedReportDigest: promotionReportDigest(envelope.report),
          }),
        'REPORT_VERIFICATION_FAILED',
      );

      withStore(
        (revokedStore) => {
          expectPromotionError(
            () => append(revokedStore, envelope),
            'REPORT_VERIFICATION_FAILED',
          );
        },
        storeOptions({
          enrollment: { ...ENROLLMENT, revokedSignerIds: [SIGNER_ID] },
        }),
      );

      withStore(
        (scopedStore) => {
          expectPromotionError(
            () => append(scopedStore, envelope),
            'REPORT_VERIFICATION_FAILED',
          );
        },
        storeOptions({
          enrollment: {
            ...ENROLLMENT,
            signers: [
              {
                signerId: SIGNER_ID,
                publicKeyPem: publicKeyPem(signer),
                targets: [{ ...TARGET, channel: 'prerelease' }],
              },
            ],
          },
        }),
      );
    });
  });

  test('authenticates incoming envelopes without storing them', () => {
    withStore((store) => {
      const envelope = signedEnvelope();
      expect(store.verifyIncomingEnvelope(envelope, NOW, TARGET)).toEqual({
        ok: true,
        reasons: [],
      });
      expect(store.listReports()).toHaveLength(0);

      const forged = store.verifyIncomingEnvelope(
        {
          ...envelope,
          signature: {
            ...envelope.signature,
            signatureBase64: `${'A'.repeat(86)}==`,
          },
        },
        NOW,
        TARGET,
      );
      expect(forged.ok).toBe(false);
      expect(forged.reasons).toContain('PROMOTION_SIGNATURE_INVALID');

      const expired = store.verifyIncomingEnvelope(envelope, T1, TARGET);
      expect(expired.ok).toBe(false);
      expect(expired.reasons).toContain('PROMOTION_REPORT_EXPIRED');

      const wrongTarget = store.verifyIncomingEnvelope(envelope, NOW, {
        ...TARGET,
        channel: 'next',
      });
      expect(wrongTarget.ok).toBe(false);
      expect(wrongTarget.reasons).toContain('PROMOTION_TARGET_MISMATCH');
      expect(store.listReports()).toHaveLength(0);
    });

    withStore(
      (store) => {
        const revoked = store.verifyIncomingEnvelope(
          signedEnvelope(),
          NOW,
          TARGET,
        );
        expect(revoked.ok).toBe(false);
        expect(revoked.reasons).toContain('PROMOTION_SIGNER_REVOKED');
        expect(store.listReports()).toHaveLength(0);
      },
      storeOptions({
        enrollment: { ...ENROLLMENT, revokedSignerIds: [SIGNER_ID] },
      }),
    );
  });

  test('is idempotent for an identical retry and rejects a re-signed envelope', () => {
    withStore((store) => {
      const envelope = signedEnvelope();
      const first = append(store, envelope);
      const second = append(store, envelope);
      expect(second.reportDigest).toBe(first.reportDigest);
      expect(store.listReports()).toHaveLength(1);

      expectPromotionError(
        () =>
          append(
            store,
            signedEnvelope({}, SECOND_PRIVATE_KEY_PEM, SECOND_SIGNER_ID),
          ),
        'CONFLICTING_REPORT_ENVELOPE',
      );
      expect(store.listReports()).toHaveLength(1);
    });
  });

  test('rejects an incompatible current-version schema instead of using it', () => {
    const path = databasePath();
    const old = new Database(path);
    try {
      old.run(
        'CREATE TABLE promotion_schema_migrations (version INTEGER PRIMARY KEY, applied_at_ms INTEGER NOT NULL)',
      );
      old.run('INSERT INTO promotion_schema_migrations VALUES (2, 0)');
      old.run(
        'CREATE TABLE promotion_schema_version (version INTEGER NOT NULL)',
      );
      old.run('INSERT INTO promotion_schema_version VALUES (2)');
      old.run(
        'CREATE TABLE promotion_reports (report_id TEXT PRIMARY KEY, report_digest TEXT NOT NULL, reviewed_relevant_input_fingerprint TEXT NOT NULL, report_json TEXT NOT NULL)',
      );
    } finally {
      old.close();
    }
    expectPromotionError(
      () => createPromotionStore(path, storeOptions()),
      'INCOMPATIBLE_SCHEMA',
    );
  });

  test('migrates a populated v1 delivery table and preserves replay state', () => {
    const path = databasePath();
    const original = createPromotionStore(path, storeOptions());
    let originalDelivery;
    try {
      originalDelivery = original.recordEventDelivery(deliveryInput());
      const lease = original.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-a',
        leaseMs: 5_000,
        nowMs: T0 + 2_000,
      });
      original.completeEventDelivery({
        deliveryId: originalDelivery.record.deliveryId,
        completionId: 'completion-v1',
        completedAtMs: T0 + 2_100,
        resultDigest: digest('work-result'),
        target: TARGET,
        holderId: 'holder-a',
        fencingToken: lease.fencingToken,
      });
    } finally {
      original.close();
    }

    const deliveryColumns = [
      'delivery_id',
      'delivery_digest',
      'source',
      'event_kind',
      'repository',
      'ref',
      'resolved_revision',
      'payload_digest',
      'coalescing_key',
      'coalesce_digest',
      'authentication_method',
      'authentication_digest',
      'authenticated',
      'received_at_ms',
      'delivery_json',
    ];
    const completionColumns = [
      'completion_id',
      'completion_digest',
      'work_key',
      'delivery_id',
      'coalescing_key',
      'repository',
      'candidate_branch',
      'base_branch',
      'channel',
      'holder_id',
      'fencing_token',
      'completed_at_ms',
      'result_digest',
      'completion_json',
    ];
    const raw = new Database(path);
    try {
      raw.run('PRAGMA foreign_keys = OFF');
      const schemaSql = (type: string, name: string): string => {
        const row = raw
          .query<{ sql: string | null }, [string, string]>(
            'SELECT sql FROM sqlite_master WHERE type = ? AND name = ?',
          )
          .get(type, name);
        if (!row || typeof row.sql !== 'string')
          throw new Error(`missing schema SQL for ${type} ${name}`);
        return row.sql;
      };
      const deliverySql = schemaSql('table', 'promotion_event_deliveries');
      const completionSql = schemaSql(
        'table',
        'promotion_event_delivery_completions',
      );
      const indexSql = schemaSql(
        'index',
        'promotion_event_deliveries_coalescing',
      );
      const triggerSql = raw
        .query<{ sql: string }, []>(
          "SELECT sql FROM sqlite_master WHERE type = 'trigger' AND name IN ('promotion_deliveries_append_only_update', 'promotion_deliveries_append_only_delete', 'promotion_completions_append_only_update', 'promotion_completions_append_only_delete')",
        )
        .all()
        .map((row) => row.sql);
      expect(deliverySql).toContain("'merge_group'");
      const v1DeliverySql = deliverySql.replace(/,\s*'merge_group'/, '');
      expect(v1DeliverySql).not.toContain('merge_group');

      raw.run(
        'ALTER TABLE promotion_event_deliveries RENAME TO promotion_event_deliveries_v2_old',
      );
      raw.run(
        'ALTER TABLE promotion_event_delivery_completions RENAME TO promotion_event_delivery_completions_v2_old',
      );
      for (const name of [
        'promotion_deliveries_append_only_update',
        'promotion_deliveries_append_only_delete',
        'promotion_completions_append_only_update',
        'promotion_completions_append_only_delete',
      ])
        raw.run(`DROP TRIGGER ${name}`);
      raw.run('DROP INDEX promotion_event_deliveries_coalescing');
      raw.run(v1DeliverySql);
      raw.run(completionSql);
      const deliveryList = deliveryColumns.join(', ');
      const completionList = completionColumns.join(', ');
      raw.run(
        `INSERT INTO promotion_event_deliveries (${deliveryList})
         SELECT ${deliveryList} FROM promotion_event_deliveries_v2_old`,
      );
      raw.run(
        `INSERT INTO promotion_event_delivery_completions (${completionList})
         SELECT ${completionList} FROM promotion_event_delivery_completions_v2_old`,
      );
      raw.run('DROP TABLE promotion_event_delivery_completions_v2_old');
      raw.run('DROP TABLE promotion_event_deliveries_v2_old');
      raw.run(indexSql);
      for (const sql of triggerSql) raw.run(sql);
      raw.run('DELETE FROM promotion_schema_migrations WHERE version = 2');
      raw.run('UPDATE promotion_schema_version SET version = 1');
    } finally {
      raw.close();
    }

    const migrated = createPromotionStore(path, storeOptions());
    try {
      const deliveries = migrated.listEventDeliveries();
      expect(deliveries).toHaveLength(1);
      expect(deliveries[0]!.deliveryDigest).toBe(
        originalDelivery!.record.deliveryDigest,
      );
      expect(deliveries[0]!.mergeGroup).toBeUndefined();
      expect(
        migrated.isEventDeliveryCompleted(originalDelivery!.record.deliveryId),
      ).toBe(true);
      const replay = migrated.recordEventDelivery(
        deliveryInput({ receivedAtMs: T0 + 9_000 }),
      );
      expect(replay.deduplicatedBy).toBe('delivery-id');
      expect(replay.record.deliveryDigest).toBe(
        originalDelivery!.record.deliveryDigest,
      );

      const group = migrated.recordEventDelivery({
        deliveryId: 'merge-group-after-migration',
        source: 'webhook',
        eventKind: 'merge_group',
        repository: TARGET.repository,
        ref: 'refs/heads/gh-readonly-queue/main/pr-7-feature',
        resolvedRevision: C,
        payloadDigest: digest('group-payload'),
        coalescingKey: 'group-after-migration',
        mergeGroup: { baseRef: 'refs/heads/main', baseSha: B },
        authentication: {
          authenticated: true,
          method: 'hmac',
          evidenceDigest: digest('group-evidence'),
        },
        receivedAtMs: T0 + 10_000,
      });
      expect(group.record.eventKind).toBe('merge_group');
      expect(group.record.mergeGroup).toEqual({
        baseRef: 'refs/heads/main',
        baseSha: B,
      });
    } finally {
      migrated.close();
    }

    const check = new Database(path);
    try {
      expect(
        check
          .query<{ version: number }, []>(
            'SELECT version FROM promotion_schema_version',
          )
          .get()?.version,
      ).toBe(2);
      expect(
        check
          .query<{ version: number }, []>(
            'SELECT version FROM promotion_schema_migrations ORDER BY version',
          )
          .all()
          .map((row) => row.version),
      ).toEqual([1, 2]);
      expect(
        check
          .query<{ name: string }, []>(
            'PRAGMA table_info(promotion_event_deliveries)',
          )
          .all()
          .map((row) => row.name),
      ).toEqual(deliveryColumns);
      expect(
        check
          .query<{ name: string }, []>(
            'PRAGMA table_info(promotion_event_delivery_completions)',
          )
          .all()
          .map((row) => row.name),
      ).toEqual(completionColumns);
      expect(check.query('PRAGMA foreign_key_check').all()).toEqual([]);
      expect(
        check
          .query<{ sql: string }, []>(
            "SELECT sql FROM sqlite_master WHERE type = 'table' AND name = 'promotion_event_deliveries'",
          )
          .get()?.sql,
      ).toContain("'merge_group'");
    } finally {
      check.close();
    }
  });

  test('records are append-only even through a separate connection', () => {
    const path = databasePath();
    const store = createPromotionStore(path, storeOptions());
    try {
      append(store, signedEnvelope());
    } finally {
      store.close();
    }
    const direct = new Database(path);
    try {
      expect(() =>
        direct.run("UPDATE promotion_reports SET status = 'stale'"),
      ).toThrow(/append-only/);
      expect(() => direct.run('DELETE FROM promotion_reports')).toThrow(
        /append-only/,
      );
    } finally {
      direct.close();
    }
  });
});

describe('promotion store: explicit human approvals', () => {
  test('records exact approval provenance and attribution', () => {
    withStore((store) => {
      const report = append(store, signedEnvelope());
      const approval = approve(store, report);
      expect(approval.reportDigest).toBe(report.reportDigest);
      expect(approval.reviewedRelevantInputFingerprint).toBe(
        report.reviewedRelevantInputFingerprint,
      );
      expect(approval.actor).toEqual({
        numericId: 42,
        login: 'maintainer',
        permission: 'maintain',
        kind: 'user',
      });
      expect(approval.attribution).toBe(
        promotionApprovalAttribution(
          'maintainer',
          report.reportId,
          report.reviewedRelevantInputFingerprint,
        ),
      );
      expect(approval.attribution).toContain('did not independently verify');
      expect(store.getApproval('ap-1')).toEqual(approval);
    });
  });

  test('rejects unknown, digest/fingerprint mismatches and stale current state', () => {
    withStore((store) => {
      const report = append(store, signedEnvelope());
      expectPromotionError(
        () => approve(store, report, { reportId: 'missing-report' }),
        'UNKNOWN_REPORT',
      );
      expectPromotionError(
        () => approve(store, report, { reportDigest: 'f'.repeat(64) }),
        'REPORT_DIGEST_MISMATCH',
      );
      expectPromotionError(
        () =>
          approve(store, report, {
            reviewedRelevantInputFingerprint: 'e'.repeat(64),
          }),
        'FINGERPRINT_MISMATCH',
      );

      const staleState = currentState(report.report, {
        candidateRevision: C,
      });
      expectPromotionError(
        () =>
          store.appendApproval(approvalInput(report), {
            nowMs: NOW,
            current: staleState,
          }),
        'REPORT_VERIFICATION_FAILED',
      );
    });
  });

  test('rejects bots, apps, workflows and insufficient permissions', () => {
    withStore((store) => {
      const report = append(store, signedEnvelope());
      expectPromotionError(
        () =>
          approve(store, report, {
            actor: {
              numericId: 1,
              login: 'dependabot[bot]',
              permission: 'maintain',
              kind: 'user',
            },
          }),
        'INVALID_INPUT',
      );
      expectPromotionError(
        () =>
          approve(store, report, {
            actor: {
              numericId: 1,
              login: 'github-actions',
              permission: 'maintain',
              kind: 'bot' as 'user',
            },
          }),
        'INVALID_INPUT',
      );
      expectPromotionError(
        () =>
          approve(store, report, {
            actor: {
              numericId: 1,
              login: 'reader',
              permission: 'read' as 'maintain',
              kind: 'user',
            },
          }),
        'INVALID_INPUT',
      );
    });
  });

  test('dedupes by authenticated comment and allows the same command on distinct comments', () => {
    withStore((store) => {
      const report = append(store, signedEnvelope());
      const first = approve(store, report);

      const sameComment = approve(store, report, {
        approvalId: 'ap-same-comment',
      });
      expect(sameComment).toEqual(first);

      expectPromotionError(
        () =>
          approve(store, report, {
            approvalId: 'ap-2',
            actor: {
              numericId: 43,
              login: 'other-maintainer',
              permission: 'admin',
              kind: 'user',
            },
          }),
        'CONFLICTING_APPROVAL_COMMENT',
      );

      const distinctComment = approve(store, report, {
        approvalId: 'ap-3',
        sourceCommentId: 9002,
      });
      expect(distinctComment.approvalId).toBe('ap-3');
      expect(store.listApprovals()).toHaveLength(2);
    });
  });
});

describe('promotion store: carry-forward and invalidation', () => {
  test('carries an approval forward only after a verified recorded match', () => {
    withStore((store) => {
      const original = append(store, signedEnvelope());
      const approval = approve(store, original);
      const fresh = append(
        store,
        signedEnvelope({
          candidateRevision: C,
          createdAtIso: iso(T0 + 3_000),
        }),
        T0 + 3_000,
      );
      const comparison = store.recordCarryForward({
        comparisonId: 'cf-1',
        approvalId: approval.approvalId,
        reportId: fresh.reportId,
        comparedAtMs: T0 + 3_100,
        current: currentState(fresh.report),
      });
      expect(comparison.carried).toBe(true);
      expect(comparison.record.result).toBe('match');
      expect(comparison.record.reasons).toEqual([]);

      const decision = store.evaluatePromotion({
        reportId: fresh.reportId,
        approvalId: approval.approvalId,
        nowMs: T0 + 3_200,
        current: currentState(fresh.report),
      });
      expect(decision.authorized).toBe(true);
      expect(decision.mode).toBe('carried-forward');
    });
  });

  test('rejects an unlinked fresh report and mismatched current state', () => {
    withStore((store) => {
      const original = append(store, signedEnvelope());
      const approval = approve(store, original);
      const fresh = append(
        store,
        signedEnvelope({
          candidateRevision: C,
          createdAtIso: iso(T0 + 3_000),
        }),
        T0 + 3_000,
      );
      const decision = store.evaluatePromotion({
        reportId: fresh.reportId,
        approvalId: approval.approvalId,
        nowMs: T0 + 3_200,
        current: currentState(fresh.report),
      });
      expect(decision.authorized).toBe(false);
      expect(decision.reason).toBe('APPROVAL_NOT_BOUND');

      const stale = store.evaluatePromotion({
        reportId: fresh.reportId,
        approvalId: approval.approvalId,
        nowMs: T0 + 3_200,
        current: currentState(fresh.report, { candidateRevision: A }),
      });
      expect(stale.authorized).toBe(false);
      expect(stale.reason).toBe('REPORT_VERIFICATION_FAILED');

      const providerStale = store.evaluatePromotion({
        reportId: fresh.reportId,
        approvalId: approval.approvalId,
        nowMs: T0 + 3_200,
        current: currentState(fresh.report, {
          reviewProvider: {
            ...fresh.report.reviewProvider,
            identityDigest: digest('other-review-provider'),
          },
        }),
      });
      expect(providerStale.authorized).toBe(false);
      expect(providerStale.reasons).toContain(
        'PROMOTION_REVIEW_PROVIDER_STALE',
      );

      const useStale = store.evaluatePromotion({
        reportId: fresh.reportId,
        approvalId: approval.approvalId,
        nowMs: T0 + 3_200,
        current: currentState(fresh.report, {
          intendedUse: 'controlled-test',
        }),
      });
      expect(useStale.authorized).toBe(false);
      expect(useStale.reasons).toContain('PROMOTION_INTENDED_USE_STALE');
    });
  });

  test('records fingerprint, evidence inputs and policy mismatches', () => {
    withStore((store) => {
      const original = append(store, signedEnvelope());
      const approval = approve(store, original);
      const changedInputs = append(
        store,
        signedEnvelope({
          candidateRevision: C,
          relevantInputs: [
            {
              path: 'insights/apps/com.example/1.0.0.json',
              kind: 'research-delta',
              sha256: 'f'.repeat(64),
            },
          ],
          createdAtIso: iso(T0 + 3_000),
        }),
        T0 + 3_000,
      );
      const inputComparison = store.recordCarryForward({
        comparisonId: 'cf-inputs',
        approvalId: approval.approvalId,
        reportId: changedInputs.reportId,
        comparedAtMs: T0 + 3_100,
        current: currentState(changedInputs.report),
      });
      expect(inputComparison.carried).toBe(false);
      expect(inputComparison.record.reasons).toContain('FINGERPRINT_MISMATCH');

      const changedPolicy = append(
        store,
        signedEnvelope({
          candidateRevision: C,
          promptPolicyDigest: digest('different-prompt-policy'),
          createdAtIso: iso(T0 + 3_000),
        }),
        T0 + 3_000,
      );
      const policyComparison = store.recordCarryForward({
        comparisonId: 'cf-policy',
        approvalId: approval.approvalId,
        reportId: changedPolicy.reportId,
        comparedAtMs: T0 + 3_100,
        current: currentState(changedPolicy.report),
      });
      expect(policyComparison.carried).toBe(false);
      expect(policyComparison.record.reasons).toContain('POLICY_MISMATCH');
    });
  });

  test('invalidates carry-forward when advisory research findings change', () => {
    withStore((store) => {
      const original = append(store, signedEnvelope());
      const approval = approve(store, original);

      const sameResearch = append(
        store,
        signedEnvelope({
          candidateRevision: C,
          createdAtIso: iso(T0 + 3_000),
        }),
        T0 + 3_000,
      );
      expect(
        store.recordCarryForward({
          comparisonId: 'cf-same-research',
          approvalId: approval.approvalId,
          reportId: sameResearch.reportId,
          comparedAtMs: T0 + 3_100,
          current: currentState(sameResearch.report),
        }).carried,
      ).toBe(true);

      const changedFinding = append(
        store,
        signedEnvelope({
          candidateRevision: C,
          createdAtIso: iso(T0 + 3_000),
          research: {
            status: 'completed',
            agent: 'omp:analyst',
            result: 'Different findings the approver never saw.',
            verdictRefs: [],
          },
        }),
        T0 + 3_000,
      );
      const findingComparison = store.recordCarryForward({
        comparisonId: 'cf-changed-finding',
        approvalId: approval.approvalId,
        reportId: changedFinding.reportId,
        comparedAtMs: T0 + 3_100,
        current: currentState(changedFinding.report),
      });
      expect(findingComparison.carried).toBe(false);
      expect(findingComparison.record.reasons).toContain(
        'RESEARCH_RESULT_MISMATCH',
      );

      const changedVerdicts = append(
        store,
        signedEnvelope({
          candidateRevision: C,
          createdAtIso: iso(T0 + 3_000),
          research: {
            status: 'completed',
            agent: 'omp:analyst',
            result: 'Bounded research found no unresolved target gaps.',
            verdictRefs: [{ id: 'verdict-1', digest: digest('verdict-1') }],
          },
        }),
        T0 + 3_000,
      );
      const verdictComparison = store.recordCarryForward({
        comparisonId: 'cf-changed-verdicts',
        approvalId: approval.approvalId,
        reportId: changedVerdicts.reportId,
        comparedAtMs: T0 + 3_100,
        current: currentState(changedVerdicts.report),
      });
      expect(verdictComparison.carried).toBe(false);
      expect(verdictComparison.record.reasons).toContain(
        'RESEARCH_VERDICTS_MISMATCH',
      );
    });
  });

  test('refuses carry-forward when the original approval signer is revoked', () => {
    const revokedSignerIds: string[] = [];
    const enrollment: PromotionSignerEnrollment = {
      signers: ENROLLMENT.signers,
      revokedSignerIds,
    };
    withStore((store) => {
      const original = append(
        store,
        signedEnvelope({ expiresAtIso: iso(T0 + 2_000) }),
      );
      const approval = approve(store, original);
      const fresh = append(
        store,
        signedEnvelope(
          {
            candidateRevision: C,
            createdAtIso: iso(T0 + 3_000),
          },
          SECOND_PRIVATE_KEY_PEM,
          SECOND_SIGNER_ID,
        ),
        T0 + 3_000,
      );
      expect(
        store.recordCarryForward({
          comparisonId: 'cf-before-revocation',
          approvalId: approval.approvalId,
          reportId: fresh.reportId,
          comparedAtMs: T0 + 3_100,
          current: currentState(fresh.report),
        }).carried,
      ).toBe(true);

      revokedSignerIds.push(SIGNER_ID);
      const decision = store.evaluatePromotion({
        reportId: fresh.reportId,
        approvalId: approval.approvalId,
        nowMs: T0 + 3_200,
        current: currentState(fresh.report),
      });
      expect(decision.authorized).toBe(false);
      expect(decision.reasons).toContain('ORIGINAL_REPORT_VERIFICATION_FAILED');

      const secondFresh = append(
        store,
        signedEnvelope(
          {
            candidateRevision: C,
            createdAtIso: iso(T0 + 4_000),
          },
          SECOND_PRIVATE_KEY_PEM,
          SECOND_SIGNER_ID,
        ),
        T0 + 4_000,
      );
      expectPromotionError(
        () =>
          store.recordCarryForward({
            comparisonId: 'cf-after-revocation',
            approvalId: approval.approvalId,
            reportId: secondFresh.reportId,
            comparedAtMs: T0 + 4_100,
            current: currentState(secondFresh.report),
          }),
        'REPORT_VERIFICATION_FAILED',
      );
    }, storeOptions({ enrollment }));
  });

  test('refuses carry-forward across a changed target identity', () => {
    withStore(
      (store) => {
        const original = append(store, signedEnvelope());
        const approval = approve(store, original);
        const changed = append(
          store,
          signedEnvelope({
            candidateRevision: C,
            target: { ...TARGET, channel: 'prerelease' },
            createdAtIso: iso(T0 + 3_000),
          }),
          T0 + 3_000,
        );
        const comparison = store.recordCarryForward({
          comparisonId: 'cf-target',
          approvalId: approval.approvalId,
          reportId: changed.reportId,
          comparedAtMs: T0 + 3_100,
          current: currentState(changed.report),
        });
        expect(comparison.carried).toBe(false);
        expect(comparison.record.reasons).toContain('TARGET_MISMATCH');
      },
      storeOptions({
        enrollment: {
          ...ENROLLMENT,
          signers: [
            {
              signerId: SIGNER_ID,
              publicKeyPem: publicKeyPem(signer),
              targets: [TARGET, { ...TARGET, channel: 'prerelease' }],
            },
          ],
        },
      }),
    );
  });

  test('revocations and expiry are checked at use time', () => {
    withStore((store) => {
      const report = append(
        store,
        signedEnvelope({ expiresAtIso: iso(T0 + 5_000) }),
      );
      const approval = approve(store, report, {
        approvedAtMs: T0 + 1_100,
        expiresAtMs: T0 + 4_000,
      });
      expect(
        store.evaluatePromotion({
          reportId: report.reportId,
          approvalId: approval.approvalId,
          nowMs: T0 + 1_200,
          current: currentState(report.report),
        }).authorized,
      ).toBe(true);

      store.revokeApproval({
        revocationId: 'rv-1',
        approvalId: approval.approvalId,
        reason: 'maintainer withdrew the approval',
        revokedAtMs: T0 + 1_300,
        actor: { numericId: 42, login: 'maintainer', kind: 'user' },
      });
      const revoked = store.evaluatePromotion({
        reportId: report.reportId,
        approvalId: approval.approvalId,
        nowMs: T0 + 1_400,
        current: currentState(report.report),
      });
      expect(revoked.authorized).toBe(false);
      expect(revoked.reasons).toContain('APPROVAL_REVOKED');

      const other = append(
        store,
        signedEnvelope({
          candidateRevision: C,
          expiresAtIso: iso(T0 + 5_000),
        }),
      );
      const expiring = approve(store, other, {
        approvalId: 'ap-expiring',
        sourceCommentId: 9002,
        commandDigest: sha256Hex('command-expiring'),
        approvedAtMs: T0 + 1_100,
        expiresAtMs: T0 + 4_000,
      });
      const expired = store.evaluatePromotion({
        reportId: other.reportId,
        approvalId: expiring.approvalId,
        nowMs: T0 + 4_000,
        current: currentState(other.report),
      });
      expect(expired.authorized).toBe(false);
      expect(expired.reasons).toContain('APPROVAL_EXPIRED');
    });
  });

  test('a failed comparison rolls back without inventing a link', () => {
    withStore((store) => {
      const report = append(store, signedEnvelope());
      expectPromotionError(
        () =>
          store.recordCarryForward({
            comparisonId: 'cf-missing',
            approvalId: 'ap-missing',
            reportId: report.reportId,
            comparedAtMs: T0 + 2_000,
            current: currentState(report.report),
          }),
        'UNKNOWN_APPROVAL',
      );
      expect(store.listCarryForwards()).toHaveLength(0);
    });
  });
});

describe('promotion store: durable target leases', () => {
  test('excludes live holders, renews, releases and fences token ordering', () => {
    withStore((store) => {
      const first = store.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-a',
        leaseMs: 1_000,
        nowMs: T0,
      });
      expect(first.fencingToken).toBe(1);
      expect(store.getTargetLease(TARGET)).toEqual(first);

      const refreshed = store.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-a',
        leaseMs: 1_000,
        nowMs: T0 + 100,
      });
      expect(refreshed.holderId).toBe(first.holderId);
      expect(refreshed.fencingToken).toBe(first.fencingToken);
      expect(refreshed.acquiredAtMs).toBe(first.acquiredAtMs);
      expect(refreshed.updatedAtMs).toBe(T0 + 100);
      expect(refreshed.expiresAtMs).toBe(T0 + 1_100);
      expect(store.getTargetLease(TARGET)).toEqual(refreshed);
      expectPromotionError(
        () =>
          store.acquireTargetLease({
            target: TARGET,
            holderId: 'holder-b',
            leaseMs: 1_000,
            nowMs: T0 + 100,
          }),
        'LEASE_HELD',
      );

      const renewed = store.renewTargetLease({
        target: TARGET,
        holderId: 'holder-a',
        fencingToken: first.fencingToken,
        leaseMs: 2_000,
        nowMs: T0 + 500,
      });
      expect(renewed.expiresAtMs).toBe(T0 + 2_500);
      expect(renewed.fencingToken).toBe(first.fencingToken);

      expectPromotionError(
        () =>
          store.renewTargetLease({
            target: TARGET,
            holderId: 'holder-b',
            fencingToken: first.fencingToken,
            leaseMs: 2_000,
            nowMs: T0 + 600,
          }),
        'STALE_LEASE',
      );
      expect(
        store.releaseTargetLease({
          target: TARGET,
          holderId: 'holder-a',
          fencingToken: first.fencingToken,
          nowMs: T0 + 600,
        }),
      ).toBe(true);
      expect(store.getTargetLease(TARGET)).toBeNull();

      const second = store.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-b',
        leaseMs: 1_000,
        nowMs: T0 + 600,
      });
      expect(second.fencingToken).toBeGreaterThan(first.fencingToken);
    });
  });

  test('recovers expired leases and rejects every stale holder action', () => {
    withStore((store) => {
      const first = store.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-a',
        leaseMs: 1_000,
        nowMs: T0,
      });
      expectPromotionError(
        () =>
          store.acquireTargetLease({
            target: TARGET,
            holderId: 'holder-b',
            leaseMs: 1_000,
            nowMs: T0 + 999,
          }),
        'LEASE_HELD',
      );
      const recovered = store.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-b',
        leaseMs: 1_000,
        nowMs: T0 + 1_000,
      });
      expect(recovered.fencingToken).toBeGreaterThan(first.fencingToken);
      expect(recovered.holderId).toBe('holder-b');

      expectPromotionError(
        () =>
          store.renewTargetLease({
            target: TARGET,
            holderId: 'holder-a',
            fencingToken: first.fencingToken,
            leaseMs: 1_000,
            nowMs: T0 + 1_001,
          }),
        'STALE_LEASE',
      );
      expectPromotionError(
        () =>
          store.releaseTargetLease({
            target: TARGET,
            holderId: 'holder-a',
            fencingToken: first.fencingToken,
            nowMs: T0 + 1_001,
          }),
        'STALE_LEASE',
      );
    });
  });

  test('serializes concurrent acquisitions and persists the lease/token counter', async () => {
    const path = databasePath();
    const leftStore = createPromotionStore(path, storeOptions());
    const rightStore = createPromotionStore(path, storeOptions());
    try {
      const [left, right] = await Promise.allSettled([
        Promise.resolve().then(() =>
          leftStore.acquireTargetLease({
            target: TARGET,
            holderId: 'holder-left',
            leaseMs: 1_000,
            nowMs: T0,
          }),
        ),
        Promise.resolve().then(() =>
          rightStore.acquireTargetLease({
            target: TARGET,
            holderId: 'holder-right',
            leaseMs: 1_000,
            nowMs: T0,
          }),
        ),
      ]);
      expect([left.status, right.status].sort()).toEqual([
        'fulfilled',
        'rejected',
      ]);
      const winner =
        left.status === 'fulfilled'
          ? left.value
          : right.status === 'fulfilled'
            ? right.value
            : null;
      const loser =
        left.status === 'rejected'
          ? left.reason
          : right.status === 'rejected'
            ? right.reason
            : null;
      expect(winner).not.toBeNull();
      expect(loser).toBeInstanceOf(PromotionStoreError);
      expect((loser as PromotionStoreError).code).toBe('LEASE_HELD');
      expect(winner!.fencingToken).toBe(1);
    } finally {
      leftStore.close();
      rightStore.close();
    }

    const reopened = createPromotionStore(path, storeOptions());
    try {
      const persisted = reopened.getTargetLease(TARGET);
      expect(persisted).not.toBeNull();
      expect(persisted?.fencingToken).toBe(1);
      const next = reopened.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-next',
        leaseMs: 1_000,
        nowMs: T0 + 1_000,
      });
      expect(next.fencingToken).toBe(2);
    } finally {
      reopened.close();
    }
  });
});

describe('promotion store: delivery completion fencing', () => {
  test('marks completion only after fenced work succeeds and replays observe it', () => {
    withStore((store) => {
      const delivery = store.recordEventDelivery(deliveryInput());
      expect(delivery.completed).toBe(false);
      expect(store.isEventDeliveryCompleted(delivery.record.deliveryId)).toBe(
        false,
      );
      const lease = store.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-a',
        leaseMs: 5_000,
        nowMs: T0 + 2_000,
      });
      const completion = store.completeEventDelivery({
        deliveryId: delivery.record.deliveryId,
        completionId: 'completion-1',
        completedAtMs: T0 + 2_100,
        resultDigest: digest('work-result'),
        target: TARGET,
        holderId: 'holder-a',
        fencingToken: lease.fencingToken,
      });
      expect(completion.workKey).toContain('c:');
      expect(store.isEventDeliveryCompleted(delivery.record.deliveryId)).toBe(
        true,
      );

      const replay = store.recordEventDelivery(
        deliveryInput({ receivedAtMs: T0 + 3_000 }),
      );
      expect(replay.completed).toBe(true);
      const replayNewId = store.recordEventDelivery(
        deliveryInput({ deliveryId: 'delivery-replay' }),
      );
      expect(replayNewId.deduplicatedBy).toBe('coalescing-key');
      expect(replayNewId.completed).toBe(true);
      expect(
        store.getEventDeliveryCompletion(delivery.record.deliveryId)
          ?.completionId,
      ).toBe('completion-1');

      const retry = store.completeEventDelivery({
        deliveryId: delivery.record.deliveryId,
        completionId: 'completion-retry',
        completedAtMs: T0 + 3_100,
        resultDigest: digest('work-result'),
        target: TARGET,
        holderId: 'holder-a',
        fencingToken: lease.fencingToken,
      });
      expect(retry.completionId).toBe('completion-1');

      expectPromotionError(
        () =>
          store.completeEventDelivery({
            deliveryId: delivery.record.deliveryId,
            completionId: 'completion-conflict',
            completedAtMs: T0 + 3_200,
            resultDigest: digest('different-result'),
            target: TARGET,
            holderId: 'holder-a',
            fencingToken: lease.fencingToken,
          }),
        'CONFLICTING_COMPLETION',
      );
    });
  });

  test('rejects absent, stale and expired lease completions', () => {
    withStore((store) => {
      const delivery = store.recordEventDelivery(deliveryInput());
      expectPromotionError(
        () =>
          store.completeEventDelivery({
            deliveryId: delivery.record.deliveryId,
            completionId: 'completion-1',
            completedAtMs: T0 + 2_100,
            resultDigest: digest('work-result'),
            target: TARGET,
            holderId: 'holder-a',
            fencingToken: 1,
          }),
        'LEASE_NOT_HELD',
      );

      const first = store.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-a',
        leaseMs: 100,
        nowMs: T0 + 2_000,
      });
      expectPromotionError(
        () =>
          store.completeEventDelivery({
            deliveryId: delivery.record.deliveryId,
            completionId: 'completion-expired',
            completedAtMs: T0 + 2_100,
            resultDigest: digest('work-result'),
            target: TARGET,
            holderId: 'holder-a',
            fencingToken: first.fencingToken,
          }),
        'LEASE_EXPIRED',
      );

      const second = store.acquireTargetLease({
        target: TARGET,
        holderId: 'holder-b',
        leaseMs: 1_000,
        nowMs: T0 + 2_100,
      });
      expectPromotionError(
        () =>
          store.completeEventDelivery({
            deliveryId: delivery.record.deliveryId,
            completionId: 'completion-stale',
            completedAtMs: T0 + 2_200,
            resultDigest: digest('work-result'),
            target: TARGET,
            holderId: 'holder-a',
            fencingToken: first.fencingToken,
          }),
        'STALE_LEASE',
      );
      expect(second.fencingToken).toBeGreaterThan(first.fencingToken);
    });
  });
});

describe('promotion store: authenticated event delivery replay records', () => {
  test('deduplicates by delivery ID without receipt clock and by explicit coalescing key', () => {
    withStore((store) => {
      const first = store.recordEventDelivery(deliveryInput());
      expect(first.recorded).toBe(true);
      expect(first.deduplicatedBy).toBeNull();

      const replay = store.recordEventDelivery(
        deliveryInput({ receivedAtMs: T0 + 9_000 }),
      );
      expect(replay.recorded).toBe(false);
      expect(replay.duplicate).toBe(true);
      expect(replay.deduplicatedBy).toBe('delivery-id');
      expect(replay.record.receivedAtMs).toBe(T0 + 2_000);

      const webhookNewId = store.recordEventDelivery(
        deliveryInput({ deliveryId: 'delivery-2' }),
      );
      expect(webhookNewId.recorded).toBe(false);
      expect(webhookNewId.deduplicatedBy).toBe('coalescing-key');
      expect(webhookNewId.record.deliveryId).toBe('delivery-1');

      const operatorOne = store.recordEventDelivery(
        deliveryInput({
          deliveryId: 'operator-1',
          source: 'operator',
          eventKind: 'dispatch',
          coalescingKey: null,
          authentication: {
            authenticated: true,
            method: 'operator-dispatch',
            evidenceDigest: sha256Hex('operator-evidence'),
          },
        }),
      );
      expect(operatorOne.recorded).toBe(true);
      const operatorTwo = store.recordEventDelivery(
        deliveryInput({
          deliveryId: 'operator-2',
          source: 'operator',
          eventKind: 'dispatch',
          coalescingKey: null,
          authentication: {
            authenticated: true,
            method: 'operator-dispatch',
            evidenceDigest: sha256Hex('operator-evidence'),
          },
        }),
      );
      expect(operatorTwo.recorded).toBe(true);
      expect(store.listEventDeliveries()).toHaveLength(3);
    });
  });

  test('requires an explicit coalescing key for webhook pushes', () => {
    withStore((store) => {
      expectPromotionError(
        () => store.recordEventDelivery(deliveryInput({ coalescingKey: null })),
        'COALESCING_KEY_REQUIRED',
      );
      expect(store.listEventDeliveries()).toHaveLength(0);
    });
  });

  test('rejects unauthenticated, untrusted and conflicting deliveries', () => {
    withStore((store) => {
      expectPromotionError(
        () =>
          store.recordEventDelivery(
            deliveryInput({
              authentication: {
                authenticated: false,
                method: 'hmac',
                evidenceDigest: sha256Hex('none'),
              },
            }),
          ),
        'UNAUTHENTICATED_DELIVERY',
      );
      expectPromotionError(
        () =>
          store.recordEventDelivery(deliveryInput({ ref: 'refs/heads/main' })),
        'UNTRUSTED_DELIVERY',
      );
      expectPromotionError(
        () =>
          store.recordEventDelivery(
            deliveryInput({
              authentication: {
                authenticated: true,
                method: 'operator-dispatch',
                evidenceDigest: sha256Hex('wrong-method'),
              },
            }),
          ),
        'UNTRUSTED_DELIVERY',
      );
      store.recordEventDelivery(deliveryInput());
      expectPromotionError(
        () => store.recordEventDelivery(deliveryInput({ resolvedRevision: C })),
        'CONFLICTING_DELIVERY',
      );
      store.recordEventDelivery(
        deliveryInput({
          deliveryId: 'delivery-coalesce',
          coalescingKey: 'stable-key',
        }),
      );
      expectPromotionError(
        () =>
          store.recordEventDelivery(
            deliveryInput({
              deliveryId: 'delivery-coalesce-conflict',
              coalescingKey: 'stable-key',
              resolvedRevision: C,
            }),
          ),
        'CONFLICTING_DELIVERY',
      );
    });
  });
});

describe('promotion store: merge-group deliveries', () => {
  const groupRef = 'refs/heads/gh-readonly-queue/main/pr-42-feature';

  function mergeGroupInput(
    overrides: Partial<PromotionEventDeliveryInput> = {},
  ): PromotionEventDeliveryInput {
    return deliveryInput({
      deliveryId: 'merge-group-1',
      eventKind: 'merge_group',
      ref: groupRef,
      resolvedRevision: C,
      mergeGroup: { baseRef: 'refs/heads/main', baseSha: B },
      coalescingKey: `g${sha256Hex(`${groupRef}|${C}|${B}`)}`,
      ...overrides,
    });
  }

  test('records the exact group base and replays only identical metadata', () => {
    withStore((store) => {
      const first = store.recordEventDelivery(mergeGroupInput());
      expect(first.recorded).toBe(true);
      expect(first.record.eventKind).toBe('merge_group');
      expect(first.record.ref).toBe(groupRef);
      expect(first.record.resolvedRevision).toBe(C);
      expect(first.record.mergeGroup).toEqual({
        baseRef: 'refs/heads/main',
        baseSha: B,
      });

      const replay = store.recordEventDelivery(
        mergeGroupInput({ receivedAtMs: T0 + 9_000 }),
      );
      expect(replay.deduplicatedBy).toBe('delivery-id');
      expect(replay.record.deliveryDigest).toBe(first.record.deliveryDigest);

      const coalesced = store.recordEventDelivery(
        mergeGroupInput({ deliveryId: 'merge-group-2' }),
      );
      expect(coalesced.deduplicatedBy).toBe('coalescing-key');
      expect(coalesced.record.deliveryId).toBe('merge-group-1');
      expectPromotionError(
        () =>
          store.recordEventDelivery(
            mergeGroupInput({
              deliveryId: 'merge-group-3',
              mergeGroup: { baseRef: 'refs/heads/main', baseSha: A },
            }),
          ),
        'CONFLICTING_DELIVERY',
      );
    });
  });

  test('rejects untrusted refs, bases, methods and non-merge metadata', () => {
    withStore((store) => {
      for (const ref of [
        'refs/heads/dev',
        'refs/heads/gh-readonly-queue/dev/pr-42-feature',
        'refs/heads/gh-readonly-queue/main/pr-0-feature',
        'refs/heads/gh-readonly-queue/main/pr-42-',
        'refs/heads/gh-readonly-queue/main/pr-42-feature..x',
      ]) {
        expectPromotionError(
          () =>
            store.recordEventDelivery(
              mergeGroupInput({ ref, coalescingKey: `k${sha256Hex(ref)}` }),
            ),
          'UNTRUSTED_DELIVERY',
        );
      }
      expectPromotionError(
        () =>
          store.recordEventDelivery(
            mergeGroupInput({
              mergeGroup: { baseRef: 'refs/heads/dev', baseSha: B },
            }),
          ),
        'UNTRUSTED_DELIVERY',
      );
      expectPromotionError(
        () =>
          store.recordEventDelivery(
            mergeGroupInput({
              mergeGroup: { baseRef: 'refs/heads/main', baseSha: C },
            }),
          ),
        'INVALID_INPUT',
      );
      expectPromotionError(
        () =>
          store.recordEventDelivery(
            mergeGroupInput({
              source: 'operator',
              authentication: {
                authenticated: true,
                method: 'operator-dispatch',
                evidenceDigest: sha256Hex('operator-evidence'),
              },
            }),
          ),
        'UNTRUSTED_DELIVERY',
      );
      expectPromotionError(
        () =>
          store.recordEventDelivery(mergeGroupInput({ mergeGroup: undefined })),
        'INVALID_INPUT',
      );
      expectPromotionError(
        () =>
          store.recordEventDelivery(
            deliveryInput({
              mergeGroup: { baseRef: 'refs/heads/main', baseSha: B },
            }),
          ),
        'INVALID_INPUT',
      );
      expect(store.listEventDeliveries()).toHaveLength(0);
    });
  });
});

describe('promotion store: persistence', () => {
  test('reopens all verified append-only state and keeps evaluating the same decision', () => {
    const path = databasePath();
    const original = (() => {
      const store = createPromotionStore(path, storeOptions());
      try {
        const report = append(store, signedEnvelope());
        const approval = approve(store, report);
        const fresh = append(
          store,
          signedEnvelope({
            candidateRevision: C,
            createdAtIso: iso(T0 + 3_000),
          }),
          T0 + 3_000,
        );
        store.recordCarryForward({
          comparisonId: 'cf-1',
          approvalId: approval.approvalId,
          reportId: fresh.reportId,
          comparedAtMs: T0 + 3_100,
          current: currentState(fresh.report),
        });
        store.recordEventDelivery(deliveryInput());
        return { report, approval, fresh };
      } finally {
        store.close();
      }
    })();

    const reopened = createPromotionStore(path, storeOptions());
    try {
      expect(reopened.listReports()).toHaveLength(2);
      expect(reopened.getApproval(original.approval.approvalId)).toEqual(
        original.approval,
      );
      const decision = reopened.evaluatePromotion({
        reportId: original.fresh.reportId,
        approvalId: original.approval.approvalId,
        nowMs: T0 + 3_200,
        current: currentState(original.fresh.report),
      });
      expect(decision.authorized).toBe(true);
      expect(decision.mode).toBe('carried-forward');
      const replay = reopened.recordEventDelivery(
        deliveryInput({ receivedAtMs: T0 + 8_000 }),
      );
      expect(replay.deduplicatedBy).toBe('delivery-id');
    } finally {
      reopened.close();
    }
  });
});
