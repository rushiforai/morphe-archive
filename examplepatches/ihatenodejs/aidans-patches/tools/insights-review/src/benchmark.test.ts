import { describe, expect, test } from 'bun:test';
import {
  BENCHMARK_CASES,
  evaluateBenchmarkGate,
  evaluateBenchmarkReport,
  evaluateBenchmarkWaivers,
  replayedBenchmarkSelectors,
} from './benchmark';
import type { BenchmarkGateInput, BenchmarkReport } from './benchmark';
import { sha256Hex } from './paths';

const COMMIT = 'a'.repeat(40);
const HASH = 'b'.repeat(64);
const PROMPT_POLICY = 'c'.repeat(64);
const SCHEMA_POLICY = 'd'.repeat(64);
const APPROVED_AT = '2026-01-02T03:04:05Z';
const APPROVED_BY = 'release-ops';
const ROLE_SELECTORS = ['test/extractor', 'test/analyst', 'test/reviewer'];

function encode(report: BenchmarkReport): Uint8Array {
  return new TextEncoder().encode(`${JSON.stringify(report, null, 2)}\n`);
}

function firstCase(report: BenchmarkReport) {
  const entry = report.cases[0];
  if (!entry) throw new Error('fixture has no cases');
  return entry;
}

function firstEvidence(report: BenchmarkReport) {
  const entry = report.evidence[0];
  if (!entry) throw new Error('fixture has no evidence');
  return entry;
}

function firstBaseline(report: BenchmarkReport) {
  const entry = report.baseline.cases[0];
  if (!entry) throw new Error('fixture has no baseline cases');
  return entry;
}

function firstThreshold(report: BenchmarkReport) {
  return report.thresholds.cases['adobe-reader-documentation'];
}

/** Synthetic fixture for tests only; no real benchmark result is claimed. */
function validReport(): BenchmarkReport {
  const caseThresholds = Object.fromEntries(
    BENCHMARK_CASES.map((spec) => [
      spec.id,
      {
        minAccuracy: 0.5,
        minAccuracyDeltaVsBaseline: 0,
        maxTotalTokens: 200,
        maxTimeMs: 2000,
        maxFailures: 0,
      },
    ]),
  ) as unknown as BenchmarkReport['thresholds']['cases'];
  return {
    schemaVersion: 1,
    kind: 'insights-review-benchmark',
    provenance: {
      harnessId: 'insights-review-benchmark',
      harnessVersion: 1,
      datasetCommit: COMMIT,
      promptPolicyDigest: PROMPT_POLICY,
      schemaPolicyDigest: SCHEMA_POLICY,
      providerKind: 'fake',
      generatedAtIso: APPROVED_AT,
    },
    approval: {
      approvedBy: APPROVED_BY,
      approvedAtIso: APPROVED_AT,
      approvedCaseIds: BENCHMARK_CASES.map((spec) => spec.id),
      approvedSelectors: [...ROLE_SELECTORS],
    },
    thresholds: {
      maxFailureRate: 0,
      maxTotalTokens: 1000,
      maxTimeMs: 10_000,
      cases: caseThresholds,
    },
    baseline: {
      performedBy: APPROVED_BY,
      performedAtIso: APPROVED_AT,
      method: 'Manual review of the same pinned evidence.',
      cases: BENCHMARK_CASES.map(
        (spec): BenchmarkReport['baseline']['cases'][number] => ({
          caseId: spec.id,
          accuracy: 0.5,
          totalTokens: 200,
          timeMs: 3000,
          failures: 0,
          attempts: 1,
        }),
      ),
    },
    cases: BENCHMARK_CASES.map(
      (spec, index): BenchmarkReport['cases'][number] => ({
        caseId: spec.id,
        packageScope: spec.packages.map((pkg) => ({
          packageName: pkg.packageName,
          versions: [...pkg.versions],
        })),
        evidenceIds: spec.requiredEvidence.map((requirement) => requirement.id),
        resolved: {
          providerKind: 'fake',
          role:
            (['extractor', 'analyst', 'reviewer'] as const)[index] ?? 'analyst',
          selector:
            ROLE_SELECTORS[index % ROLE_SELECTORS.length] ?? 'test/analyst',
          modelId: 'fake/deterministic-1',
          usedFallback: false,
        },
        metrics: {
          accuracy: 0.75,
          inputTokens: 100,
          outputTokens: 50,
          totalTokens: 150,
          timeMs: 1000,
          failures: 0,
          attempts: 1,
        },
        status: 'passed',
        failureReasons: [],
      }),
    ),
    evidence: BENCHMARK_CASES.flatMap((spec) =>
      spec.requiredEvidence.map(
        (requirement): BenchmarkReport['evidence'][number] => ({
          id: requirement.id,
          kind: requirement.kind,
          commit: COMMIT,
          path: requirement.path,
          lineRange: { start: 1, end: 5 },
          sha256: HASH,
        }),
      ),
    ),
    verdict: 'passed',
  };
}

function mutate(change: (report: BenchmarkReport) => void): BenchmarkReport {
  const report = validReport();
  change(report);
  return report;
}

function gateInput(report = validReport()): BenchmarkGateInput {
  const reportBytes = encode(report);
  return {
    reportBytes,
    approval: {
      approvedBy: APPROVED_BY,
      approvedAtIso: APPROVED_AT,
      benchmarkReportPath: '/tmp/benchmark-report.json',
      benchmarkDigest: sha256Hex(reportBytes),
    },
    providerKind: 'fake',
    roleSelectors: {
      extractor: ['test/extractor'],
      analyst: ['test/analyst'],
      reviewer: ['test/reviewer'],
    },
    promptPolicyDigest: PROMPT_POLICY,
    schemaPolicyDigest: SCHEMA_POLICY,
  };
}

describe('deterministic benchmark report evaluation', () => {
  test('accepts the complete fake fixture and is byte-deterministic', () => {
    const report = validReport();
    const first = evaluateBenchmarkReport(encode(report));
    const second = evaluateBenchmarkReport(
      new TextEncoder().encode(JSON.stringify(report)),
    );
    expect(first.ok).toBe(true);
    expect(first.reasons).toEqual([]);
    expect(first.report?.cases).toHaveLength(BENCHMARK_CASES.length);
    expect(first.comparisons).toEqual([
      {
        caseId: 'adobe-reader-documentation',
        accuracyDelta: 0.25,
        tokenDelta: -50,
        timeMsDelta: -2000,
        failureRateDelta: 0,
      },
      {
        caseId: 'fizz-multi-target',
        accuracyDelta: 0.25,
        tokenDelta: -50,
        timeMsDelta: -2000,
        failureRateDelta: 0,
      },
      {
        caseId: 'sidelineswap-transition',
        accuracyDelta: 0.25,
        tokenDelta: -50,
        timeMsDelta: -2000,
        failureRateDelta: 0,
      },
    ]);
    expect(second).toEqual(first);
  });

  test('rejects unparseable input and non-objects', () => {
    expect(evaluateBenchmarkReport('{').reasons).toContain(
      'REPORT_UNPARSEABLE:json',
    );
    expect(evaluateBenchmarkReport('[]').reasons).toContain(
      'REPORT_UNPARSEABLE:not-an-object',
    );
    expect(
      evaluateBenchmarkReport(new Uint8Array([0xff, 0xfe])).reasons,
    ).toEqual(['REPORT_UNPARSEABLE:utf8']);
  });

  test('rejects oversized report strings and bytes before parsing', () => {
    const oversized = ' '.repeat(4 * 1024 * 1024 + 1);
    for (const input of [oversized, new TextEncoder().encode(oversized)]) {
      expect(evaluateBenchmarkReport(input).reasons).toEqual([
        'REPORT_INPUT_TOO_LARGE',
      ]);
    }
  });

  test('rejects absent provenance, thresholds, approval, and baseline', () => {
    const cases: Array<[string, (report: BenchmarkReport) => void]> = [
      [
        'REPORT_PROVENANCE_MISSING',
        (r) => Reflect.deleteProperty(r, 'provenance'),
      ],
      [
        'REPORT_THRESHOLDS_MISSING',
        (r) => Reflect.deleteProperty(r, 'thresholds'),
      ],
      ['REPORT_APPROVAL_MISSING', (r) => Reflect.deleteProperty(r, 'approval')],
      ['REPORT_BASELINE_MISSING', (r) => Reflect.deleteProperty(r, 'baseline')],
    ];
    for (const [reason, change] of cases) {
      const evaluation = evaluateBenchmarkReport(encode(mutate(change)));
      expect(evaluation.ok).toBe(false);
      expect(evaluation.reasons).toContain(reason);
    }
  });

  test('rejects missing, duplicate, unexpected, and failed cases', () => {
    const missing = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          report.cases = report.cases.filter(
            (entry) => entry.caseId !== 'fizz-multi-target',
          );
        }),
      ),
    );
    expect(missing.reasons).toContain('REPORT_CASE_MISSING:fizz-multi-target');

    const duplicate = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          const entry = firstCase(report);
          report.cases.push({ ...entry });
        }),
      ),
    );
    expect(duplicate.reasons).toContain(
      'REPORT_CASE_DUPLICATE:adobe-reader-documentation',
    );

    const unexpected = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          (firstCase(report) as unknown as Record<string, unknown>).caseId =
            'unexpected-case';
        }),
      ),
    );
    expect(unexpected.reasons).toContain('REPORT_CASE_UNEXPECTED');

    const failed = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstCase(report).status = 'failed';
        }),
      ),
    );
    expect(failed.reasons).toContain(
      'REPORT_CASE_FAILED:adobe-reader-documentation',
    );

    const verdict = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          report.verdict = 'failed';
        }),
      ),
    );
    expect(verdict.reasons).toContain('REPORT_VERDICT_FAILED');
  });

  test('rejects mutable or incomplete evidence citations', () => {
    const shortCommit = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstEvidence(report).commit = 'abc123';
        }),
      ),
    );
    expect(shortCommit.reasons).toContain(
      'REPORT_EVIDENCE_NOT_IMMUTABLE:ev-adobe-reader-architecture:commit',
    );

    const badDigest = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstEvidence(report).sha256 = 'not-a-digest';
        }),
      ),
    );
    expect(badDigest.reasons).toContain(
      'REPORT_EVIDENCE_NOT_IMMUTABLE:ev-adobe-reader-architecture:sha256',
    );

    const missing = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          report.evidence = report.evidence.filter(
            (entry) => entry.id !== 'ev-fizz-patches',
          );
        }),
      ),
    );
    expect(missing.reasons).toContain(
      'REPORT_EVIDENCE_MISSING:ev-fizz-patches',
    );

    const wrongPath = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          const entry = report.evidence.find(
            (candidate) => candidate.id === 'ev-adobe-reader-observations',
          );
          if (!entry) throw new Error('fixture evidence missing');
          entry.path = 'docs/adobe-reader/architecture.md';
        }),
      ),
    );
    expect(wrongPath.reasons).toContain(
      'REPORT_EVIDENCE_MISMATCH:ev-adobe-reader-observations',
    );

    const incomplete = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstCase(report).evidenceIds = [];
        }),
      ),
    );
    expect(incomplete.reasons).toContain(
      'REPORT_CASE_EVIDENCE_INCOMPLETE:adobe-reader-documentation',
    );
  });

  test('rejects metrics outside explicit thresholds or the manual baseline', () => {
    const lowAccuracy = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstCase(report).metrics.accuracy = 0.1;
        }),
      ),
    );
    expect(lowAccuracy.reasons).toContain(
      'REPORT_THRESHOLD_EXCEEDED:adobe-reader-documentation:accuracy',
    );

    const belowBaseline = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstBaseline(report).accuracy = 0.95;
        }),
      ),
    );
    expect(belowBaseline.reasons).toContain(
      'REPORT_THRESHOLD_EXCEEDED:adobe-reader-documentation:baseline-accuracy',
    );

    const excessiveTokens = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          const entry = firstCase(report);
          entry.metrics.inputTokens = 300;
          entry.metrics.outputTokens = 0;
          entry.metrics.totalTokens = 300;
        }),
      ),
    );
    expect(excessiveTokens.reasons).toContain(
      'REPORT_THRESHOLD_EXCEEDED:adobe-reader-documentation:totalTokens',
    );

    const excessiveTime = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstCase(report).metrics.timeMs = 5000;
        }),
      ),
    );
    expect(excessiveTime.reasons).toContain(
      'REPORT_THRESHOLD_EXCEEDED:adobe-reader-documentation:timeMs',
    );

    const failures = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstCase(report).metrics.failures = 1;
        }),
      ),
    );
    expect(failures.reasons).toContain(
      'REPORT_THRESHOLD_EXCEEDED:adobe-reader-documentation:failures',
    );
    expect(failures.reasons).toContain(
      'REPORT_THRESHOLD_EXCEEDED:failure-rate',
    );

    const inconsistentTokens = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          // Aggregate below the separately reported input+output under-reports
          // billed usage and is rejected.
          firstCase(report).metrics.totalTokens = 100;
        }),
      ),
    );
    expect(inconsistentTokens.reasons).toContain(
      'REPORT_SCHEMA_INVALID:cases.adobe-reader-documentation.metrics.totalTokens',
    );

    const augmentedTokens = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          // Provider billing may add cache/reasoning buckets beyond the
          // input+output subtotal; that is not a schema error.
          firstCase(report).metrics.totalTokens = 175;
        }),
      ),
    );
    expect(augmentedTokens.ok).toBe(true);

    const lowThreshold = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstThreshold(report).minAccuracy = 0.95;
        }),
      ),
    );
    expect(lowThreshold.reasons).toContain(
      'REPORT_THRESHOLD_EXCEEDED:adobe-reader-documentation:accuracy',
    );
  });

  test('rejects resolved identities inconsistent with report provenance or approval', () => {
    const providerMismatch = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstCase(report).resolved.providerKind = 'omp';
        }),
      ),
    );
    expect(providerMismatch.reasons).toContain(
      'REPORT_CASE_PROVIDER_MISMATCH:adobe-reader-documentation',
    );

    const selectorMismatch = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          firstCase(report).resolved.selector = 'test/unapproved';
        }),
      ),
    );
    expect(selectorMismatch.reasons).toContain(
      'REPORT_CASE_SELECTOR_NOT_APPROVED:adobe-reader-documentation:test/unapproved',
    );
  });

  test('compares baseline failures as rates when attempt counts differ', () => {
    const report = mutate((candidate) => {
      const baseline = firstBaseline(candidate);
      baseline.failures = 1;
      baseline.attempts = 1;
      const measured = firstCase(candidate);
      measured.metrics.failures = 1;
      measured.metrics.attempts = 10;
      firstThreshold(candidate).maxFailures = 1;
      candidate.thresholds.maxFailureRate = 1;
    });
    const evaluation = evaluateBenchmarkReport(encode(report));
    expect(evaluation.ok).toBe(true);
    const comparison = evaluation.comparisons.find(
      (entry) => entry.caseId === 'adobe-reader-documentation',
    );
    // Raw counts are equal (1 vs 1), but 1/10 is a far lower failure rate than
    // 1/1. A count-based delta would wrongly report 0 here.
    expect(comparison?.failureRateDelta).toBeCloseTo(-0.9);
  });

  test('returns sorted, de-duplicated reasons', () => {
    const evaluation = evaluateBenchmarkReport(
      encode(
        mutate((report) => {
          Reflect.deleteProperty(report, 'thresholds');
          Reflect.deleteProperty(report, 'approval');
        }),
      ),
    );
    expect(evaluation.ok).toBe(false);
    expect(evaluation.reasons).toEqual([...evaluation.reasons].sort());
    expect(new Set(evaluation.reasons).size).toBe(evaluation.reasons.length);
  });
});

describe('benchmark gate configuration binding', () => {
  test('blocks unattended access until reviewer decision attestation is implemented', () => {
    const verdict = evaluateBenchmarkGate(gateInput());
    expect(verdict.ok).toBe(false);
    expect(verdict.reasons).toContain(
      'REPORT_REVIEWER_ATTESTATION_UNSUPPORTED',
    );
    expect(verdict.reasons).toContain('REPORT_V1_ATTESTATION_UNSUPPORTED');
  });

  test('blocks a full matrix of fabricated metrics without reviewer attestation', () => {
    const report = validReport();
    report.cases = report.cases.flatMap((entry) =>
      (['extractor', 'analyst', 'reviewer'] as const).map((role, index) => ({
        ...entry,
        resolved: { ...entry.resolved, role, selector: ROLE_SELECTORS[index]! },
        metrics: {
          accuracy: 1,
          inputTokens: 0,
          outputTokens: 0,
          totalTokens: 0,
          timeMs: 0,
          failures: 0,
          attempts: 1,
        },
      })),
    );
    const verdict = evaluateBenchmarkGate(gateInput(report));
    expect(verdict.ok).toBe(false);
    expect(verdict.reasons).toContain(
      'REPORT_REVIEWER_ATTESTATION_UNSUPPORTED',
    );
  });

  test('rejects a report where all cases resolve one selector but config authorizes three', () => {
    const report = mutate((candidate) => {
      for (const entry of candidate.cases) {
        entry.resolved.selector = 'test/analyst';
      }
    });
    const verdict = evaluateBenchmarkGate(gateInput(report));
    expect(verdict.ok).toBe(false);
    // Approval still lists all three: a declaration is not measured coverage.
    expect(verdict.reasons).toContain(
      'REPORT_SELECTOR_NOT_MEASURED:extractor:test/extractor',
    );
    expect(verdict.reasons).toContain(
      'REPORT_SELECTOR_NOT_MEASURED:reviewer:test/reviewer',
    );
    expect(verdict.reasons).not.toContain(
      'REPORT_SELECTOR_NOT_APPROVED:test/extractor',
    );
  });

  test('requires each configured role-selector to cover every case', () => {
    const verdict = evaluateBenchmarkGate(gateInput());
    expect(verdict.reasons).toContain(
      'REPORT_SELECTOR_CASE_NOT_MEASURED:sidelineswap-transition:extractor:test/extractor',
    );
    expect(verdict.reasons).not.toContain(
      'REPORT_SELECTOR_CASE_NOT_MEASURED:adobe-reader-documentation:extractor:test/extractor',
    );
  });

  test('rejects a digest mismatch even when the content itself passes', () => {
    const input = gateInput();
    const verdict = evaluateBenchmarkGate({
      ...input,
      approval: {
        ...input.approval,
        benchmarkDigest: sha256Hex('different bytes'),
      },
    });
    expect(verdict.ok).toBe(false);
    expect(verdict.reasons).toContain('REPORT_DIGEST_MISMATCH');
  });

  test('rejects operator approval mismatches', () => {
    const input = gateInput();
    const operator = evaluateBenchmarkGate({
      ...input,
      approval: { ...input.approval, approvedBy: 'someone-else' },
    });
    expect(operator.reasons).toContain(
      'REPORT_OPERATOR_APPROVAL_MISMATCH:approvedBy',
    );
    const timestamp = evaluateBenchmarkGate({
      ...input,
      approval: {
        ...input.approval,
        approvedAtIso: '2026-01-03T03:04:05Z',
      },
    });
    expect(timestamp.reasons).toContain(
      'REPORT_OPERATOR_APPROVAL_MISMATCH:approvedAtIso',
    );
  });

  test('rejects provider and selector mismatches with the run config', () => {
    const input = gateInput();
    const provider = evaluateBenchmarkGate({ ...input, providerKind: 'omp' });
    expect(provider.reasons).toContain('REPORT_PROVIDER_MISMATCH');

    const selector = evaluateBenchmarkGate({
      ...input,
      roleSelectors: {
        ...input.roleSelectors,
        analyst: [...input.roleSelectors.analyst, 'test/unapproved'],
      },
    });
    expect(selector.reasons).toContain(
      'REPORT_SELECTOR_NOT_APPROVED:test/unapproved',
    );

    const missingConfigSelectors = evaluateBenchmarkGate({
      ...input,
      roleSelectors: { extractor: [], analyst: [], reviewer: [] },
    });
    expect(missingConfigSelectors.reasons).toContain(
      'REPORT_CONFIG_SELECTORS_MISSING',
    );

    const unapprovedCase = mutate((report) => {
      firstCase(report).resolved.selector = 'test/unapproved';
    });
    const caseVerdict = evaluateBenchmarkGate(gateInput(unapprovedCase));
    expect(caseVerdict.reasons).toContain(
      'REPORT_CASE_SELECTOR_NOT_APPROVED:adobe-reader-documentation:test/unapproved',
    );
  });

  test('rejects a report whose provenance policies differ from the discovery request', () => {
    const input = gateInput();

    const prompt = evaluateBenchmarkGate({
      ...input,
      promptPolicyDigest: 'e'.repeat(64),
    });
    expect(prompt.ok).toBe(false);
    expect(prompt.reasons).toContain(
      'REPORT_POLICY_DIGEST_MISMATCH:promptPolicyDigest',
    );

    const schema = evaluateBenchmarkGate({
      ...input,
      schemaPolicyDigest: 'f'.repeat(64),
    });
    expect(schema.ok).toBe(false);
    expect(schema.reasons).toContain(
      'REPORT_POLICY_DIGEST_MISMATCH:schemaPolicyDigest',
    );

    const invalid = evaluateBenchmarkGate({
      ...input,
      promptPolicyDigest: 'not-a-digest',
    });
    expect(invalid.ok).toBe(false);
    expect(invalid.reasons).toContain(
      'REPORT_CONFIG_POLICY_DIGEST_INVALID:promptPolicyDigest',
    );
  });

  test('rejects report content that fails the evaluator even with a valid digest', () => {
    const failedCase = mutate((report) => {
      firstCase(report).status = 'failed';
    });
    const verdict = evaluateBenchmarkGate(gateInput(failedCase));
    expect(verdict.ok).toBe(false);
    expect(verdict.reasons).toContain(
      'REPORT_CASE_FAILED:adobe-reader-documentation',
    );
  });

  test('evaluates multiple role-selector measurements per case and rejects duplicates', () => {
    const report = validReport();
    const first = firstCase(report);
    const extra = structuredClone(first);
    extra.resolved.selector = 'test/extra';
    report.approval.approvedSelectors.push('test/extra');
    report.cases.push(extra);
    expect(evaluateBenchmarkReport(encode(report)).ok).toBe(true);
    report.cases.push(structuredClone(extra));
    expect(evaluateBenchmarkReport(encode(report)).reasons).toContain(
      `REPORT_CASE_DUPLICATE:${extra.caseId}`,
    );
  });

  test('requires exact evidence in every repeated case result', () => {
    const report = validReport();
    const extra = structuredClone(firstCase(report));
    extra.resolved.selector = 'test/extra';
    report.approval.approvedSelectors.push('test/extra');
    extra.evidenceIds = extra.evidenceIds.slice(1);
    report.cases.push(extra);
    expect(evaluateBenchmarkReport(encode(report)).ok).toBe(false);
  });

  test('rejects old reports without resolved role metadata', () => {
    const report = validReport();
    delete (
      firstCase(report).resolved as Partial<
        BenchmarkReport['cases'][number]['resolved']
      >
    ).role;
    expect(evaluateBenchmarkReport(encode(report)).reasons).toContain(
      'REPORT_CASE_INVALID:adobe-reader-documentation:role',
    );
  });

  test('does not transfer measurement across roles for the same selector', () => {
    const input = gateInput();
    input.roleSelectors.reviewer = ['test/extractor'];
    const verdict = evaluateBenchmarkGate(input);
    expect(verdict.reasons).toContain(
      'REPORT_SELECTOR_NOT_MEASURED:reviewer:test/extractor',
    );
  });
});

describe('benchmark gate waiver policy', () => {
  const WAIVED = 'commandcode/tencent/hy4:medium';
  const chains = {
    extractor: ['test/extractor'],
    analyst: ['test/analyst', WAIVED],
    reviewer: ['test/reviewer'],
  };
  const measured = [
    { role: 'extractor' as const, selector: 'test/extractor' },
    { role: 'analyst' as const, selector: 'test/analyst' },
    { role: 'reviewer' as const, selector: 'test/reviewer' },
  ];
  const waiver = {
    selector: WAIVED,
    reason: 'Command Code selector is temporarily unbenchmarkable',
  };

  test('accepts a measured matrix with one legitimate waiver', () => {
    expect(
      evaluateBenchmarkWaivers({
        roleSelectors: chains,
        waivedSelectors: [waiver],
        measured,
      }),
    ).toEqual({ ok: true, reasons: [] });
  });

  test('requires each gating selector to be measured, not its fallbacks', () => {
    const fallbackOnly = evaluateBenchmarkWaivers({
      roleSelectors: chains,
      waivedSelectors: [],
      measured,
    });
    expect(fallbackOnly).toEqual({ ok: true, reasons: [] });

    const missingPrimary = evaluateBenchmarkWaivers({
      roleSelectors: chains,
      waivedSelectors: [],
      measured: measured.filter((entry) => entry.selector !== 'test/analyst'),
    });
    expect(missingPrimary.reasons).toEqual([
      'REPORT_SELECTOR_NOT_MEASURED:analyst:test/analyst',
    ]);
  });

  test('rejects a waiver that would excuse a gating selector', () => {
    const verdict = evaluateBenchmarkWaivers({
      roleSelectors: chains,
      waivedSelectors: [{ selector: 'test/analyst', reason: 'gating' }],
      measured: measured.filter((entry) => entry.selector !== 'test/analyst'),
    });
    expect(verdict.reasons).toContain('WAIVED_SELECTOR_IS_GATING:test/analyst');
  });

  test('rejects a waiver for a selector absent from or shared by chains', () => {
    const absent = evaluateBenchmarkWaivers({
      roleSelectors: chains,
      waivedSelectors: [{ selector: 'test/absent', reason: 'absent' }],
      measured,
    });
    expect(absent.reasons).toContain(
      'WAIVED_SELECTOR_NOT_CONFIGURED:test/absent',
    );

    const shared = evaluateBenchmarkWaivers({
      roleSelectors: {
        extractor: ['test/extractor', 'test/shared'],
        analyst: ['test/analyst', 'test/shared'],
        reviewer: ['test/reviewer'],
      },
      waivedSelectors: [{ selector: 'test/shared', reason: 'shared' }],
      measured,
    });
    expect(shared.reasons).toContain('WAIVED_SELECTOR_AMBIGUOUS:test/shared');
  });

  test('rejects blank, oversized, and duplicate waivers', () => {
    const blank = evaluateBenchmarkWaivers({
      roleSelectors: chains,
      waivedSelectors: [{ selector: WAIVED, reason: '   ' }],
      measured,
    });
    expect(blank.reasons).toContain(`WAIVER_REASON_INVALID:${WAIVED}`);

    const oversized = evaluateBenchmarkWaivers({
      roleSelectors: chains,
      waivedSelectors: [{ selector: WAIVED, reason: 'x'.repeat(201) }],
      measured,
    });
    expect(oversized.reasons).toContain(`WAIVER_REASON_INVALID:${WAIVED}`);

    const duplicate = evaluateBenchmarkWaivers({
      roleSelectors: chains,
      waivedSelectors: [waiver, waiver],
      measured,
    });
    expect(duplicate.reasons).toContain(`WAIVER_SELECTOR_DUPLICATE:${WAIVED}`);
  });

  test('reads measured role/selector pairs from replayed report cases', () => {
    expect(replayedBenchmarkSelectors(validReport())).toEqual([
      { role: 'extractor', selector: 'test/extractor' },
      { role: 'analyst', selector: 'test/analyst' },
      { role: 'reviewer', selector: 'test/reviewer' },
    ]);
    expect(replayedBenchmarkSelectors(null)).toBeNull();
    expect(replayedBenchmarkSelectors([])).toBeNull();
    expect(
      replayedBenchmarkSelectors({ cases: [{ resolved: {} }] }),
    ).toBeNull();
    expect(
      replayedBenchmarkSelectors({
        cases: [{ resolved: { role: 'reviewer', selector: 'not a selector' } }],
      }),
    ).toBeNull();
  });
});
