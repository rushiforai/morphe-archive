import { describe, expect, test } from 'bun:test';
import { generateKeyPairSync } from 'node:crypto';
import { canonicalJson } from './publisher';
import { sha256Hex } from './paths';
import {
  buildPromotionReport,
  promotionRelevantInputFingerprint,
  promotionReportDigest,
  signPromotionReport,
  verifyPromotionReportIntegrity,
  verifyPromotionReportEnvelope,
  verifyPromotionReportEnvelopePreflight,
} from './promotion-report';
import type {
  PromotionCurrentState,
  PromotionReport,
  PromotionReportInput,
  PromotionSignerEnrollment,
} from './promotion-report';

const CANDIDATE_A = 'a'.repeat(40);
const BASE_A = 'b'.repeat(40);
const CANDIDATE_B = 'c'.repeat(40);
const NOW = Date.parse('2026-12-03T12:00:00.000Z');
const CREATED = '2026-12-03T00:00:00.000Z';
const EXPIRES = '2026-12-04T00:00:00.000Z';

const TARGET = {
  repository: 'aidan/patches',
  candidateBranch: 'dev',
  baseBranch: 'main',
  channel: 'stable',
} as const;

const digest = (label: string): string => sha256Hex(`fixture:${label}`);

const PROVIDER = {
  kind: 'omp',
  production: true,
  identityDigest: digest('provider'),
} as const;

function inputFor(
  overrides: Partial<PromotionReportInput> = {},
): PromotionReportInput {
  return {
    target: { ...TARGET },
    candidateRevision: CANDIDATE_A,
    baseRevision: BASE_A,
    intendedUse: 'real-approval',
    reviewProvider: { ...PROVIDER },
    relevantInputs: [
      {
        path: 'patches-list.json',
        kind: 'compiled-metadata',
        sha256: digest('metadata'),
      },
      {
        path: 'insights/methodology.md',
        kind: 'policy',
        sha256: digest('methodology'),
      },
      {
        path: 'patches/src/main/kotlin/App.kt',
        kind: 'source',
        sha256: digest('source'),
      },
    ],
    metadata: { path: 'patches-list.json', sha256: digest('metadata') },
    bundle: { version: '2026.12.1', sha256: digest('bundle') },
    targetFingerprint: digest('target'),
    sourceClosure: {
      revision: CANDIDATE_A,
      fingerprint: digest('closure'),
      completeness: 'unverified',
    },
    validation: {
      status: 'passed',
      validatorVersion: 'validator-1',
      validatorDigest: digest('validator'),
      resultDigest: digest('validation-result'),
    },
    evidenceDigest: digest('evidence'),
    engine: { version: 'engine-1', digest: digest('engine') },
    promptPolicyDigest: digest('prompt'),
    schemaPolicyDigest: digest('schema'),
    modelConfigDigest: digest('model'),
    enforcementPolicyDigest: digest('enforcement'),
    research: {
      status: 'completed',
      agent: 'omp:analyst',
      result: 'No blocking research findings.',
      verdictRefs: [{ id: 'verdict-a', digest: digest('verdict-a') }],
    },
    createdAtIso: CREATED,
    expiresAtIso: EXPIRES,
    ...overrides,
  };
}

function reportFor(
  overrides: Partial<PromotionReportInput> = {},
): PromotionReport {
  return buildPromotionReport(inputFor(overrides));
}

function currentState(
  report: PromotionReport,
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

function verify(report: unknown, current: PromotionCurrentState, nowMs = NOW) {
  return verifyPromotionReportIntegrity(report, { nowMs, current });
}

function contentWithoutId(
  report: PromotionReport,
): Omit<PromotionReport, 'reportId'> {
  const { reportId: _reportId, ...content } = report;
  return content;
}

function recomputeId(
  content: Omit<PromotionReport, 'reportId'>,
): PromotionReport {
  return {
    ...content,
    reportId: `rpt-${sha256Hex(canonicalJson(content))}`,
  };
}

describe('promotion report contract', () => {
  test('builds a frozen deterministic report with recomputable identities', () => {
    const sorted = reportFor();
    const reordered = reportFor({
      relevantInputs: [...inputFor().relevantInputs].reverse(),
    });

    expect(canonicalJson(reordered)).toBe(canonicalJson(sorted));
    expect(sorted.relevantInputs.map((entry) => entry.path)).toEqual([
      'insights/methodology.md',
      'patches-list.json',
      'patches/src/main/kotlin/App.kt',
    ]);
    expect(Object.isFrozen(sorted)).toBe(true);
    expect(Object.isFrozen(sorted.target)).toBe(true);
    expect(Object.isFrozen(sorted.relevantInputs)).toBe(true);
    expect(Object.isFrozen(sorted.relevantInputs[0])).toBe(true);
    expect(Object.isFrozen(sorted.research.verdictRefs)).toBe(true);
    expect(sorted.provenance).toEqual({
      inputs: 'caller-supplied-unauthenticated',
      research: 'agent-advisory-unattested',
      approval: 'separate-human-authorization-required',
      completeness: 'unverified',
    });

    const { reportId, ...content } = sorted;
    expect(reportId).toMatch(/^rpt-[0-9a-f]{64}$/);
    expect(reportId).toBe(`rpt-${sha256Hex(canonicalJson(content))}`);
    expect(sorted.relevantInputFingerprint).toBe(
      promotionRelevantInputFingerprint(sorted.relevantInputs),
    );
    expect(sorted.research.resultSha256).toBe(
      sha256Hex('No blocking research findings.'),
    );
    expect(promotionReportDigest(sorted)).toBe(
      sha256Hex(canonicalJson(sorted)),
    );

    const result = verify(sorted, currentState(sorted));
    expect(result).toMatchObject({
      integrityOk: true,
      authorizes: false,
      verificationKind: 'unsigned-integrity-only',
      status: 'current',
      reasons: [],
      reportId,
      reportDigest: promotionReportDigest(sorted),
      relevantInputFingerprint: sorted.relevantInputFingerprint,
      reviewedRelevantInputFingerprint: sorted.reviewedRelevantInputFingerprint,
      expiresAtIso: EXPIRES,
    });
  });

  test('pins exact report ID and canonical digest', () => {
    const report = reportFor();
    const base = { nowMs: NOW, current: currentState(report) };

    const pinned = verifyPromotionReportIntegrity(report, {
      ...base,
      expectedReportId: report.reportId,
      expectedReportDigest: promotionReportDigest(report),
    });
    expect(pinned.integrityOk).toBe(true);

    const wrongId = verifyPromotionReportIntegrity(report, {
      ...base,
      expectedReportId: `rpt-${'0'.repeat(64)}`,
    });
    expect(wrongId.integrityOk).toBe(false);
    expect(wrongId.status).toBe('invalid');
    expect(wrongId.reasons).toContain('PROMOTION_REPORT_ID_PIN_MISMATCH');

    const wrongDigest = verifyPromotionReportIntegrity(report, {
      ...base,
      expectedReportDigest: digest('other-report'),
    });
    expect(wrongDigest.integrityOk).toBe(false);
    expect(wrongDigest.status).toBe('invalid');
    expect(wrongDigest.reasons).toContain(
      'PROMOTION_REPORT_DIGEST_PIN_MISMATCH',
    );

    const malformedPin = verifyPromotionReportIntegrity(report, {
      ...base,
      expectedReportId: 'not-an-id',
    });
    expect(malformedPin.integrityOk).toBe(false);
    expect(malformedPin.reasons).toContain(
      'PROMOTION_EXPECTED_REPORT_ID_INVALID',
    );
  });

  test('provider and intended-use changes are bound and stale', () => {
    const baseline = reportFor();
    const changedProvider = reportFor({
      reviewProvider: {
        ...PROVIDER,
        identityDigest: digest('provider-2'),
      },
    });
    const providerStale = verify(baseline, currentState(changedProvider));
    expect(providerStale.integrityOk).toBe(false);
    expect(providerStale.status).toBe('stale');
    expect(providerStale.reasons).toContain('PROMOTION_REVIEW_PROVIDER_STALE');
    expect(changedProvider.reviewedRelevantInputFingerprint).not.toBe(
      baseline.reviewedRelevantInputFingerprint,
    );
    expect(changedProvider.reportId).not.toBe(baseline.reportId);

    const controlled = reportFor({
      intendedUse: 'controlled-test',
      reviewProvider: {
        kind: 'fake',
        production: false,
        identityDigest: digest('fake-provider'),
      },
    });
    expect(controlled.reviewedRelevantInputFingerprint).not.toBe(
      baseline.reviewedRelevantInputFingerprint,
    );
    expect(controlled.reportId).not.toBe(baseline.reportId);
    const intentStale = verify(baseline, currentState(controlled));
    expect(intentStale.status).toBe('stale');
    expect(intentStale.reasons).toContain('PROMOTION_INTENDED_USE_STALE');
  });

  test('rejects real-approval reports backed by fake providers or malformed markers', () => {
    const input = inputFor();
    expect(() =>
      buildPromotionReport({
        ...input,
        reviewProvider: {
          kind: 'fake',
          production: true,
          identityDigest: digest('fake-provider'),
        },
      }),
    ).toThrow('real-approval requires a production OMP review provider');

    expect(() =>
      buildPromotionReport({
        ...input,
        intendedUse: 'nope' as never,
      }),
    ).toThrow('intendedUse');

    expect(() =>
      buildPromotionReport({
        ...input,
        reviewProvider: {
          kind: 'omp',
          production: 'yes' as never,
          identityDigest: digest('provider'),
        },
      }),
    ).toThrow('reviewProvider.production');

    expect(() =>
      buildPromotionReport({
        ...input,
        reviewProvider: {
          kind: 'omp',
          production: true,
          identityDigest: 'not-a-digest',
        },
      }),
    ).toThrow('reviewProvider.identityDigest');
  });

  test('unrelated revisions and times keep the carried-forward fingerprint', () => {
    const first = reportFor();
    const second = reportFor({
      candidateRevision: CANDIDATE_B,
      sourceClosure: {
        revision: CANDIDATE_B,
        fingerprint: digest('closure'),
        completeness: 'unverified',
      },
      createdAtIso: '2026-12-03T06:00:00.000Z',
      expiresAtIso: '2026-12-04T06:00:00.000Z',
    });

    expect(second.relevantInputFingerprint).toBe(
      first.relevantInputFingerprint,
    );
    expect(second.reviewedRelevantInputFingerprint).toBe(
      first.reviewedRelevantInputFingerprint,
    );
    expect(second.reportId).not.toBe(first.reportId);
    expect(promotionReportDigest(second)).not.toBe(
      promotionReportDigest(first),
    );

    const stale = verify(first, currentState(second));
    expect(stale.integrityOk).toBe(false);
    expect(stale.status).toBe('stale');
    expect(stale.reasons).toContain('PROMOTION_CANDIDATE_REVISION_STALE');
    expect(stale.reviewedRelevantInputFingerprint).toBe(
      second.reviewedRelevantInputFingerprint,
    );
    expect(verify(second, currentState(second)).integrityOk).toBe(true);

    const movedBase = verify(
      second,
      currentState(second, { baseRevision: 'd'.repeat(40) }),
    );
    expect(movedBase.status).toBe('stale');
    expect(movedBase.reasons).toContain('PROMOTION_BASE_REVISION_STALE');
  });

  test('changes to target, policy or evidence identities invalidate the carried fingerprint', () => {
    const baseline = reportFor();
    const variants = [
      reportFor({
        bundle: { version: '2026.12.2', sha256: digest('bundle') },
      }),
      reportFor({
        metadata: { path: 'patches-list.json', sha256: digest('metadata-2') },
      }),
      reportFor({
        sourceClosure: {
          revision: CANDIDATE_A,
          fingerprint: digest('closure-2'),
          completeness: 'unverified',
        },
      }),
      reportFor({
        validation: {
          status: 'passed',
          validatorVersion: 'validator-2',
          validatorDigest: digest('validator'),
          resultDigest: digest('validation-result'),
        },
      }),
      reportFor({
        relevantInputs: inputFor().relevantInputs.map((entry, index) =>
          index === 0 ? { ...entry, sha256: digest('metadata-2') } : entry,
        ),
      }),
      reportFor({ promptPolicyDigest: digest('prompt-2') }),
      reportFor({
        target: {
          repository: 'aidan/patches',
          candidateBranch: 'dev',
          baseBranch: 'main',
          channel: 'next',
        },
      }),
    ];

    for (const variant of variants)
      expect(variant.reviewedRelevantInputFingerprint).not.toBe(
        baseline.reviewedRelevantInputFingerprint,
      );

    const policyChanged = reportFor({
      engine: { version: 'engine-2', digest: digest('engine') },
    });
    const policyVerification = verify(baseline, currentState(policyChanged));
    expect(policyVerification.status).toBe('stale');
    expect(policyVerification.reasons).toContain(
      'PROMOTION_REVIEWED_INPUTS_STALE',
    );
  });

  test('rejects duplicate inputs, malformed digests, bad windows and false current states', () => {
    const input = inputFor();
    const duplicate = input.relevantInputs[0]!;
    expect(() =>
      buildPromotionReport({
        ...input,
        relevantInputs: [duplicate, duplicate],
      }),
    ).toThrow('duplicate path');

    expect(() =>
      buildPromotionReport({
        ...input,
        relevantInputs: [],
      }),
    ).toThrow('non-empty array');

    expect(() =>
      buildPromotionReport({
        ...input,
        metadata: { path: 'patches-list.json', sha256: 'not-a-digest' },
      }),
    ).toThrow('metadata.sha256');

    expect(() =>
      buildPromotionReport({
        ...input,
        expiresAtIso: CREATED,
      }),
    ).toThrow('expiresAtIso');

    expect(() =>
      buildPromotionReport({
        ...input,
        sourceClosure: {
          revision: CANDIDATE_B,
          fingerprint: digest('closure'),
          completeness: 'unverified',
        },
      }),
    ).toThrow('sourceClosure.revision');

    expect(() =>
      buildPromotionReport({
        ...input,
        research: {
          status: 'error',
          agent: 'omp:analyst',
          result: 'Provider failed.',
          verdictRefs: [],
        },
      }),
    ).toThrow('completed agent research');

    expect(() =>
      buildPromotionReport({
        ...input,
        validation: { ...input.validation, status: 'failed' },
      }),
    ).toThrow('passed validation');
  });

  test('tampered content fails canonical integrity checks', () => {
    const report = reportFor();
    const content = contentWithoutId(report);

    const changedResult = {
      ...content,
      research: { ...report.research, result: 'A different finding.' },
      reportId: report.reportId,
    };
    const result = verify(changedResult, currentState(report));
    expect(result.integrityOk).toBe(false);
    expect(result.status).toBe('invalid');
    expect(result.reasons).toContain('PROMOTION_REPORT_ID_MISMATCH');
    expect(result.reasons).toContain(
      'PROMOTION_RESEARCH_RESULT_DIGEST_MISMATCH',
    );

    const changedInputs = {
      ...content,
      relevantInputs: content.relevantInputs.map((entry) => ({
        ...entry,
        sha256: digest('different-input'),
      })),
    };
    const changedInputResult = verify(
      recomputeId(changedInputs),
      currentState(report),
    );
    expect(changedInputResult.status).toBe('invalid');
    expect(changedInputResult.reasons).toContain(
      'PROMOTION_RELEVANT_INPUT_FINGERPRINT_MISMATCH',
    );
    expect(changedInputResult.reasons).toContain(
      'PROMOTION_REVIEWED_FINGERPRINT_MISMATCH',
    );
  });

  test('rejects unsorted, duplicate and structurally malformed reported inputs', () => {
    const report = reportFor();
    const content = contentWithoutId(report);

    const unsorted = recomputeId({
      ...content,
      relevantInputs: [...report.relevantInputs].reverse(),
    });
    const unsortedResult = verify(unsorted, currentState(report));
    expect(unsortedResult.status).toBe('invalid');
    expect(unsortedResult.reasons[0]).toContain(
      'relevantInputs must be sorted by path',
    );

    const duplicate = recomputeId({
      ...content,
      relevantInputs: [report.relevantInputs[0]!, report.relevantInputs[0]!],
    });
    const duplicateResult = verify(duplicate, currentState(report));
    expect(duplicateResult.status).toBe('invalid');
    expect(duplicateResult.reasons[0]).toContain('duplicate path');

    const { statusReason: _statusReason, ...missingReason } = content;
    const malformed = { ...missingReason, reportId: report.reportId };
    const malformedResult = verify(malformed, currentState(report));
    expect(malformedResult.status).toBe('invalid');
    expect(malformedResult.reasons[0]).toContain('missing field: statusReason');
  });

  test('expiry, wrong targets and changed current identities fail closed', () => {
    const report = reportFor();
    const expired = verify(report, currentState(report), Date.parse(EXPIRES));
    expect(expired.integrityOk).toBe(false);
    expect(expired.status).toBe('invalid');
    expect(expired.reasons).toContain('PROMOTION_REPORT_EXPIRED');

    const early = verify(report, currentState(report), Date.parse(CREATED) - 1);
    expect(early.integrityOk).toBe(false);
    expect(early.status).toBe('invalid');
    expect(early.reasons).toContain('PROMOTION_REPORT_NOT_YET_VALID');

    const wrongTarget = verify(
      report,
      currentState(report, {
        target: { ...report.target, repository: 'someone/else' },
      }),
    );
    expect(wrongTarget.integrityOk).toBe(false);
    expect(wrongTarget.status).toBe('invalid');
    expect(wrongTarget.reasons).toContain('PROMOTION_TARGET_MISMATCH');

    const changedMetadata = verify(
      report,
      currentState(report, { metadataSha256: digest('metadata-2') }),
    );
    expect(changedMetadata.status).toBe('stale');
    expect(changedMetadata.reasons).toContain('PROMOTION_METADATA_STALE');

    const changedBundle = verify(
      report,
      currentState(report, { bundleVersion: '2026.12.2' }),
    );
    expect(changedBundle.status).toBe('stale');
    expect(changedBundle.reasons).toContain('PROMOTION_BUNDLE_STALE');

    const changedClosure = verify(
      report,
      currentState(report, {
        sourceClosureFingerprint: digest('closure-2'),
      }),
    );
    expect(changedClosure.reasons).toContain('PROMOTION_SOURCE_CLOSURE_STALE');

    const changedInputs = reportFor({
      relevantInputs: inputFor().relevantInputs.map((entry, index) =>
        index === 0 ? { ...entry, sha256: digest('metadata-2') } : entry,
      ),
    });
    const inputMismatch = verify(changedInputs, currentState(report));
    expect(inputMismatch.status).toBe('stale');
    expect(inputMismatch.reasons).toContain('PROMOTION_RELEVANT_INPUTS_STALE');
    expect(changedInputs.reviewedRelevantInputFingerprint).not.toBe(
      report.reviewedRelevantInputFingerprint,
    );
  });

  test('missing and error states never verify as success', () => {
    const report = reportFor();
    const missing = verify(null, currentState(report));
    expect(missing.integrityOk).toBe(false);
    expect(missing.status).toBe('missing');
    expect(missing.reasons).toEqual(['PROMOTION_REPORT_MISSING']);

    const errorReport = reportFor({
      status: 'error',
      statusReason: 'RESEARCH_FAILED',
      research: {
        status: 'error',
        agent: 'omp:analyst',
        result: 'Provider failed before findings were produced.',
        verdictRefs: [],
      },
    });
    const error = verify(errorReport, currentState(errorReport));
    expect(error.integrityOk).toBe(false);
    expect(error.status).toBe('error');
    expect(error.reasons).toContain('PROMOTION_REPORT_STATUS_ERROR');
    expect(error.reasons).toContain('PROMOTION_RESEARCH_ERROR');

    const staleReport = reportFor({
      status: 'stale',
      statusReason: 'INPUTS_CHANGED',
    });
    const stale = verify(staleReport, currentState(staleReport));
    expect(stale.integrityOk).toBe(false);
    expect(stale.status).toBe('stale');
    expect(stale.reasons).toContain('PROMOTION_REPORT_STATUS_STALE');
  });
});

describe('promotion report envelope signatures', () => {
  const pair = generateKeyPairSync('ed25519');
  const privateKeyPem = pair.privateKey
    .export({ type: 'pkcs8', format: 'pem' })
    .toString();
  const publicKeyPem = pair.publicKey
    .export({ type: 'spki', format: 'pem' })
    .toString();
  const otherPair = generateKeyPairSync('ed25519');
  const otherPublicKeyPem = otherPair.publicKey
    .export({ type: 'spki', format: 'pem' })
    .toString();
  const publicKeySha256 = sha256Hex(
    pair.publicKey.export({ type: 'spki', format: 'der' }),
  );
  const enrollment: PromotionSignerEnrollment = {
    signers: [{ signerId: 'signer-primary', publicKeyPem, targets: [TARGET] }],
    revokedSignerIds: [],
  };

  function signed(report: PromotionReport = reportFor()) {
    return signPromotionReport({
      report,
      signerId: 'signer-primary',
      privateKeyPem,
    });
  }

  test('signs and verifies the canonical envelope deterministically', () => {
    const report = reportFor();
    const first = signed(report);
    const second = signed(report);

    expect(canonicalJson(first)).toBe(canonicalJson(second));
    expect(first.signature.algorithm).toBe('ed25519');
    expect(first.signature.signatureBase64).toMatch(/^[A-Za-z0-9+/]{86}==$/);
    expect(Object.isFrozen(first)).toBe(true);
    expect(Object.isFrozen(first.signature)).toBe(true);

    const result = verifyPromotionReportEnvelope(first, {
      nowMs: NOW,
      current: currentState(report),
      enrollment,
      expectedReportId: report.reportId,
      expectedReportDigest: promotionReportDigest(report),
    });
    expect(result).toMatchObject({
      ok: true,
      integrityOk: true,
      authorizes: false,
      verificationKind: 'signed-envelope',
      status: 'current',
      signerId: 'signer-primary',
      signatureVerified: true,
      reasons: [],
    });

    const wrongPin = verifyPromotionReportEnvelope(first, {
      nowMs: NOW,
      current: currentState(report),
      enrollment,
      expectedReportId: `rpt-${'0'.repeat(64)}`,
    });
    expect(wrongPin.ok).toBe(false);
    expect(wrongPin.status).toBe('invalid');
    expect(wrongPin.reasons).toContain('PROMOTION_REPORT_ID_PIN_MISMATCH');
  });

  test('controlled-test fake envelopes verify the producer but are never approvable', () => {
    const report = reportFor({
      intendedUse: 'controlled-test',
      reviewProvider: {
        kind: 'fake',
        production: false,
        identityDigest: digest('fake-provider'),
      },
    });
    const envelope = signed(report);
    const result = verifyPromotionReportEnvelope(envelope, {
      nowMs: NOW,
      current: currentState(report),
      enrollment,
    });

    expect(result.signatureVerified).toBe(true);
    expect(result.integrityOk).toBe(true);
    expect(result.ok).toBe(false);
    expect(result.status).toBe('invalid');
    expect(result.reasons).toContain(
      'PROMOTION_REPORT_CONTROLLED_TEST_NOT_APPROVABLE',
    );
    expect(result.reasons).toContain(
      'PROMOTION_REVIEW_PROVIDER_NOT_APPROVABLE',
    );
  });

  test('signed envelopes become stale when the current provider changes', () => {
    const report = reportFor();
    const envelope = signed(report);
    const changedProvider = reportFor({
      reviewProvider: {
        ...PROVIDER,
        identityDigest: digest('provider-2'),
      },
    });

    const result = verifyPromotionReportEnvelope(envelope, {
      nowMs: NOW,
      current: currentState(changedProvider),
      enrollment,
    });
    expect(result.ok).toBe(false);
    expect(result.status).toBe('stale');
    expect(result.signatureVerified).toBe(true);
    expect(result.reasons).toContain('PROMOTION_REVIEW_PROVIDER_STALE');
  });

  test('rejects signature tampering and report tampering', () => {
    const report = reportFor();
    const envelope = signed(report);

    const forgedSignature = {
      ...envelope,
      signature: {
        ...envelope.signature,
        signatureBase64: Buffer.alloc(64).toString('base64'),
      },
    };
    const forgedResult = verifyPromotionReportEnvelope(forgedSignature, {
      nowMs: NOW,
      current: currentState(report),
      enrollment,
    });
    expect(forgedResult.ok).toBe(false);
    expect(forgedResult.status).toBe('invalid');
    expect(forgedResult.signatureVerified).toBe(false);
    expect(forgedResult.reasons).toContain('PROMOTION_SIGNATURE_INVALID');

    const tamperedReport = {
      ...envelope,
      report: {
        ...report,
        research: { ...report.research, result: 'Tampered finding.' },
      },
    };
    const tamperedResult = verifyPromotionReportEnvelope(tamperedReport, {
      nowMs: NOW,
      current: currentState(report),
      enrollment,
    });
    expect(tamperedResult.ok).toBe(false);
    expect(tamperedResult.status).toBe('invalid');
    expect(tamperedResult.reasons).toContain('PROMOTION_REPORT_ID_MISMATCH');
  });

  test('unknown, revoked, mismatched and malformed enrolled keys fail closed', () => {
    const report = reportFor();
    const envelope = signed(report);
    const options = {
      nowMs: NOW,
      current: currentState(report),
    };

    const unknown = verifyPromotionReportEnvelope(envelope, {
      ...options,
      enrollment: { signers: [], revokedSignerIds: [] },
    });
    expect(unknown.ok).toBe(false);
    expect(unknown.signatureVerified).toBe(false);
    expect(unknown.reasons).toContain('PROMOTION_SIGNER_UNKNOWN');

    const revoked = verifyPromotionReportEnvelope(envelope, {
      ...options,
      enrollment: {
        signers: [
          { signerId: 'signer-primary', publicKeyPem, targets: [TARGET] },
        ],
        revokedSignerIds: ['signer-primary'],
      },
    });
    expect(revoked.ok).toBe(false);
    expect(revoked.signatureVerified).toBe(false);
    expect(revoked.reasons).toContain('PROMOTION_SIGNER_REVOKED');

    const mismatched = verifyPromotionReportEnvelope(envelope, {
      ...options,
      enrollment: {
        signers: [
          {
            signerId: 'signer-primary',
            publicKeyPem: otherPublicKeyPem,
            targets: [TARGET],
          },
        ],
        revokedSignerIds: [],
      },
    });
    expect(mismatched.ok).toBe(false);
    expect(mismatched.signatureVerified).toBe(false);
    expect(mismatched.reasons).toContain('PROMOTION_SIGNATURE_KEY_MISMATCH');

    const malformed = verifyPromotionReportEnvelope(envelope, {
      ...options,
      enrollment: {
        signers: [
          {
            signerId: 'signer-primary',
            publicKeyPem: 'not-a-key',
            targets: [TARGET],
          },
        ],
        revokedSignerIds: [],
      },
    });
    expect(malformed.ok).toBe(false);
    expect(malformed.signatureVerified).toBe(false);
    expect(malformed.reasons[0]).toContain('PROMOTION_ENROLLMENT_MALFORMED');
  });

  test('target scope, duplicate-key alias and revoked key digests fail closed', () => {
    const report = reportFor();
    const envelope = signed(report);
    const options = {
      nowMs: NOW,
      current: currentState(report),
    };

    const scopeMismatch = verifyPromotionReportEnvelope(envelope, {
      ...options,
      enrollment: {
        signers: [
          {
            signerId: 'signer-primary',
            publicKeyPem,
            targets: [{ ...TARGET, channel: 'next' }],
          },
        ],
        revokedSignerIds: [],
      },
    });
    expect(scopeMismatch.ok).toBe(false);
    expect(scopeMismatch.status).toBe('invalid');
    expect(scopeMismatch.signatureVerified).toBe(false);
    expect(scopeMismatch.reasons).toContain('PROMOTION_SIGNER_SCOPE_MISMATCH');

    const duplicateKey = verifyPromotionReportEnvelope(envelope, {
      ...options,
      enrollment: {
        signers: [
          { signerId: 'signer-primary', publicKeyPem, targets: [TARGET] },
          { signerId: 'signer-alias', publicKeyPem, targets: [TARGET] },
        ],
        revokedSignerIds: [],
      },
    });
    expect(duplicateKey.ok).toBe(false);
    expect(duplicateKey.status).toBe('invalid');
    expect(duplicateKey.reasons[0]).toContain('PROMOTION_ENROLLMENT_MALFORMED');
    expect(duplicateKey.reasons[0]).toContain('duplicate enrolled public key');

    const revokedKey = verifyPromotionReportEnvelope(envelope, {
      ...options,
      enrollment: {
        signers: [
          { signerId: 'signer-primary', publicKeyPem, targets: [TARGET] },
        ],
        revokedSignerIds: [],
        revokedPublicKeySha256: [publicKeySha256],
      },
    });
    expect(revokedKey.ok).toBe(false);
    expect(revokedKey.status).toBe('invalid');
    expect(revokedKey.signatureVerified).toBe(false);
    expect(revokedKey.reasons).toContain('PROMOTION_SIGNER_KEY_REVOKED');
  });

  test('expired signed reports and missing envelopes never succeed', () => {
    const report = reportFor();
    const envelope = signed(report);

    const expired = verifyPromotionReportEnvelope(envelope, {
      nowMs: Date.parse(EXPIRES),
      current: currentState(report),
      enrollment,
    });
    expect(expired.ok).toBe(false);
    expect(expired.status).toBe('invalid');
    expect(expired.signatureVerified).toBe(true);
    expect(expired.reasons).toContain('PROMOTION_REPORT_EXPIRED');

    const missing = verifyPromotionReportEnvelope(null, {
      nowMs: NOW,
      current: currentState(report),
      enrollment,
    });
    expect(missing.ok).toBe(false);
    expect(missing.status).toBe('missing');
    expect(missing.signatureVerified).toBe(false);
    expect(missing.reasons).toEqual(['PROMOTION_REPORT_ENVELOPE_MISSING']);
  });

  test('preflight authenticates target-scoped signatures before current state', () => {
    const report = reportFor();
    const envelope = signed(report);
    expect(
      verifyPromotionReportEnvelopePreflight(envelope, {
        enrollment,
        nowMs: NOW,
        target: TARGET,
      }),
    ).toEqual({ ok: true, reasons: [] });

    const forgedResult = verifyPromotionReportEnvelopePreflight(
      {
        ...envelope,
        signature: {
          ...envelope.signature,
          signatureBase64: Buffer.alloc(64).toString('base64'),
        },
      },
      { enrollment, nowMs: NOW, target: TARGET },
    );
    expect(forgedResult.ok).toBe(false);
    expect(forgedResult.reasons).toContain('PROMOTION_SIGNATURE_INVALID');

    const revokedResult = verifyPromotionReportEnvelopePreflight(envelope, {
      enrollment: {
        signers: [
          { signerId: 'signer-primary', publicKeyPem, targets: [TARGET] },
        ],
        revokedSignerIds: ['signer-primary'],
      },
      nowMs: NOW,
      target: TARGET,
    });
    expect(revokedResult.ok).toBe(false);
    expect(revokedResult.reasons).toContain('PROMOTION_SIGNER_REVOKED');

    const expiredResult = verifyPromotionReportEnvelopePreflight(envelope, {
      enrollment,
      nowMs: Date.parse(EXPIRES),
      target: TARGET,
    });
    expect(expiredResult.ok).toBe(false);
    expect(expiredResult.reasons).toContain('PROMOTION_REPORT_EXPIRED');

    const scopeResult = verifyPromotionReportEnvelopePreflight(envelope, {
      enrollment,
      nowMs: NOW,
      target: { ...TARGET, channel: 'next' },
    });
    expect(scopeResult.ok).toBe(false);
    expect(scopeResult.reasons).toContain('PROMOTION_TARGET_MISMATCH');

    expect(
      verifyPromotionReportEnvelopePreflight(
        signed(
          reportFor({
            intendedUse: 'controlled-test',
            reviewProvider: {
              kind: 'fake',
              production: false,
              identityDigest: digest('fake-provider'),
            },
          }),
        ),
        { enrollment, nowMs: NOW, target: TARGET },
      ),
    ).toEqual({ ok: true, reasons: [] });

    expect(
      verifyPromotionReportEnvelopePreflight(null, {
        enrollment,
        nowMs: NOW,
        target: TARGET,
      }),
    ).toEqual({
      ok: false,
      reasons: ['PROMOTION_REPORT_ENVELOPE_MISSING'],
    });
  });

  test('signing refuses a report whose canonical hashes were tampered with', () => {
    const report = reportFor();
    const tampered = {
      ...report,
      research: { ...report.research, result: 'Tampered before signing.' },
    };
    expect(() =>
      signPromotionReport({
        report: tampered,
        signerId: 'signer-primary',
        privateKeyPem,
      }),
    ).toThrow('reportId does not match');
  });
});
