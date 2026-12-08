import { describe, expect, test } from 'bun:test';
import { execFileSync } from 'node:child_process';
import {
  mkdtempSync,
  mkdirSync,
  readFileSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import {
  BENCHMARK_CASE_IDS,
  BENCHMARK_CASES,
  evaluateBenchmarkReport,
} from './benchmark';
import type {
  BenchmarkCaseId,
  BenchmarkCaseThreshold,
  BenchmarkEvidenceRef,
  BenchmarkReport,
  BenchmarkThresholds,
} from './benchmark';
import {
  collectBenchmark,
  collectionInputDigest,
  evidenceCovers,
  finalizeBenchmark,
  instructionsFor,
  isPrivateBenchmarkAttestationBundle,
  runBenchmark,
  runAttendedBenchmarkCase,
  verifyPrivateBenchmarkAttestation,
} from './benchmark-runner';
import type {
  BenchmarkAdjudication,
  BenchmarkGroundTruth,
  BenchmarkGroundTruthCase,
  BenchmarkRunInput,
} from './benchmark-runner';
import { createFakeProvider } from './provider/fake';
import { sha256Hex } from './paths';
import { canonicalJson } from './publisher';
import type {
  Clock,
  EvidencePacket,
  ModelRole,
  ProviderJobRequest,
  ProviderJobResult,
  ReviewProvider,
  UsageRecord,
} from './types';

const COMMIT = 'c'.repeat(40);
const ISO = '2026-03-01T00:00:00.000Z';
const SELECTOR = 'test/analyst';
const MODEL_ID = 'fake/benchmark-1';

class ManualClock implements Clock {
  private current = 1000;

  nowMs(): number {
    return this.current;
  }

  advance(ms: number): void {
    this.current += ms;
  }
}

interface CaseFixture {
  spec: (typeof BENCHMARK_CASES)[number];
  index: number;
  evidence: BenchmarkEvidenceRef[];
  packet: EvidencePacket;
  groundTruth: BenchmarkGroundTruthCase;
}

function makeEvidence(
  spec: (typeof BENCHMARK_CASES)[number],
): BenchmarkEvidenceRef[] {
  return spec.requiredEvidence.map((requirement) => ({
    id: requirement.id,
    kind: requirement.kind,
    commit: COMMIT,
    path: requirement.path,
    lineRange: null,
    sha256: sha256Hex(`synthetic:${requirement.id}`),
  }));
}

function makePacket(
  index: number,
  evidence: BenchmarkEvidenceRef[],
): EvidencePacket {
  return {
    packetId: `pkt-${index.toString(16).padStart(32, '0')}`,
    taskKey: `tk-${index.toString(16).padStart(32, '0')}`,
    createdAtIso: ISO,
    priorAccepted: null,
    selectedDiff: [],
    sourceSnapshots: [],
    metadataSubset: null,
    registrySubset: null,
    evidenceIndex: evidence.map((ref) => ({
      id: ref.id,
      kind: ref.kind === 'docs-path' ? 'docs-snapshot' : 'source-snapshot',
      revision: ref.commit,
      path: ref.path,
      lineRange: ref.lineRange,
      sha256: ref.sha256,
      note: 'synthetic benchmark evidence',
    })),
    caps: {
      maxTotalBytes: 262_144,
      maxSnapshotsPerPacket: 12,
      maxDiffEntriesPerPacket: 40,
      maxBytesPerSnapshot: 16_384,
    },
    limitations: [],
  };
}

function makeGroundTruthCase(
  spec: (typeof BENCHMARK_CASES)[number],
  evidence: BenchmarkEvidenceRef[],
): BenchmarkGroundTruthCase {
  return {
    caseId: spec.id,
    findings: evidence.map((ref) => ({
      id: `${spec.id}-finding-${ref.id}`,
      statement: `Manual expectation for ${ref.path}`,
      requiredEvidenceIds: [ref.id],
    })),
  };
}

const FIXTURES: CaseFixture[] = BENCHMARK_CASES.map((spec, index) => {
  const evidence = makeEvidence(spec);
  return {
    spec,
    index,
    evidence,
    packet: makePacket(index, evidence),
    groundTruth: makeGroundTruthCase(spec, evidence),
  };
});

const FIXTURE_BY_PACKET = new Map(
  FIXTURES.map((fixture) => [fixture.packet.packetId, fixture]),
);

const FIXTURE_BY_EVIDENCE = new Map(
  FIXTURES.flatMap((fixture) =>
    fixture.evidence.map((ref) => [ref.id, fixture] as const),
  ),
);

function fixtureFor(request: ProviderJobRequest): CaseFixture {
  const packet = JSON.parse(request.envelope.packetJson) as EvidencePacket;
  const fixture = FIXTURE_BY_PACKET.get(packet.packetId);
  if (!fixture) throw new Error(`unknown synthetic packet: ${packet.packetId}`);
  return fixture;
}

function makeThresholds(minAccuracy = 0.5): BenchmarkThresholds {
  const cases = {} as Record<BenchmarkCaseId, BenchmarkCaseThreshold>;
  for (const caseId of BENCHMARK_CASE_IDS) {
    cases[caseId] = {
      minAccuracy,
      minAccuracyDeltaVsBaseline: 0,
      maxTotalTokens: 1000,
      maxTimeMs: 1000,
      maxFailures: 0,
    };
  }
  return {
    maxFailureRate: 0,
    maxTotalTokens: 3000,
    maxTimeMs: 3000,
    cases,
  };
}

function makeBaseline(accuracy = 0.5): BenchmarkReport['baseline'] {
  return {
    performedBy: 'manual-reviewer',
    performedAtIso: ISO,
    method: 'Manual reading of the same pinned evidence.',
    cases: BENCHMARK_CASE_IDS.map((caseId) => ({
      caseId,
      accuracy,
      totalTokens: accuracy === 0 ? 0 : 1000,
      timeMs: accuracy === 0 ? 0 : 5000,
      failures: 0,
      attempts: 1,
    })),
  };
}

function makeAdjudication(
  overrides: Partial<
    Record<
      BenchmarkCaseId,
      {
        rawOutput?: string;
        supported?: string[];
        unexpected?: number;
        proposalIndices?: Record<string, number[]>;
      }
    >
  > = {},
): BenchmarkAdjudication {
  return {
    adjudicatedBy: 'independent-adjudicator',
    adjudicatedAtIso: ISO,
    method:
      'Manual comparison of every proposal statement against the ground-truth statement.',
    cases: FIXTURES.map((fixture) => {
      const override = overrides[fixture.spec.id];
      const rawOutput =
        override?.rawOutput ?? proposalOutput(findingsFor(fixture));
      const supported = new Set(
        override?.supported ??
          fixture.groundTruth.findings.map((finding) => finding.id),
      );
      return {
        caseId: fixture.spec.id,
        outputDigest: sha256Hex(rawOutput),
        unexpectedProposalCount: override?.unexpected ?? 0,
        findings: fixture.groundTruth.findings.map((finding, index) => ({
          findingId: finding.id,
          verdict: supported.has(finding.id) ? 'supported' : 'not-supported',
          ...(supported.has(finding.id)
            ? {
                proposalIndices: override?.proposalIndices?.[finding.id] ?? [
                  index,
                ],
              }
            : {}),
        })),
      };
    }),
  };
}

function bindAdjudication(
  collection: {
    outputs: Array<{ caseId: BenchmarkCaseId; outputDigest: string | null }>;
  },
  base: BenchmarkAdjudication = makeAdjudication(),
): BenchmarkAdjudication {
  const adjudication = structuredClone(base);
  for (const entry of adjudication.cases) {
    entry.outputDigest = collection.outputs.find(
      (output) => output.caseId === entry.caseId,
    )!.outputDigest!;
  }
  return adjudication;
}

function makeInput(
  provider: ReviewProvider,
  clock: Clock,
  options: {
    thresholds?: BenchmarkThresholds;
    baseline?: BenchmarkReport['baseline'];
    groundTruth?: BenchmarkGroundTruth;
    adjudication?: BenchmarkAdjudication;
    cases?: BenchmarkRunInput['cases'];
  } = {},
): BenchmarkRunInput {
  const groundTruth: BenchmarkGroundTruth = options.groundTruth ?? {
    authoredBy: 'manual-reviewer',
    authoredAtIso: ISO,
    method: 'Independent manual review of the pinned evidence.',
    cases: FIXTURES.map((fixture) => structuredClone(fixture.groundTruth)),
  };
  return {
    provider,
    clock,
    role: 'analyst',
    limits: {
      maxRequests: 1,
      maxToolCalls: 4,
      maxOutputTokens: 1000,
      wallTimeMs: 1000,
    },
    provenance: {
      harnessId: 'insights-review-benchmark',
      harnessVersion: 1,
      datasetCommit: COMMIT,
      promptPolicyDigest: sha256Hex('synthetic prompt policy'),
      schemaPolicyDigest: sha256Hex('synthetic schema policy'),
      providerKind: 'fake',
      generatedAtIso: ISO,
    },
    approval: {
      approvedBy: 'release-ops',
      approvedAtIso: ISO,
      approvedCaseIds: [...BENCHMARK_CASE_IDS],
      approvedSelectors: [SELECTOR],
    },
    thresholds: options.thresholds ?? makeThresholds(),
    baseline: options.baseline ?? makeBaseline(),
    groundTruth,
    adjudication: options.adjudication ?? makeAdjudication(),
    cases:
      options.cases ??
      FIXTURES.map((fixture) => ({
        caseId: fixture.spec.id,
        packet: structuredClone(fixture.packet),
        evidence: structuredClone(fixture.evidence),
      })),
  };
}

function usage(inputTokens: number, outputTokens: number): UsageRecord {
  return {
    requests: 1,
    inputTokens,
    outputTokens,
    cacheReadTokens: 0,
    cacheWriteTokens: 0,
    reasoningTokens: 0,
    totalTokens: inputTokens + outputTokens,
    toolCalls: 0,
    costUsd: null,
    costUnknown: true,
  };
}

function completed(
  rawOutput: string,
  inputTokens: number,
  outputTokens: number,
  role: ModelRole,
): ProviderJobResult {
  return {
    status: 'completed',
    terminal: true,
    rawOutput,
    usage: usage(inputTokens, outputTokens),
    resolvedModel: {
      role,
      selector: SELECTOR,
      modelId: MODEL_ID,
      usedFallback: false,
    },
    error: null,
  };
}

function observationDocument(
  fixture: CaseFixture,
  evidenceIds: string[],
  index: number,
): Record<string, unknown> {
  const scope = fixture.spec.packages[0]!;
  const cited = evidenceIds
    .map((id) => fixture.evidence.find((ref) => ref.id === id))
    .find((ref) => ref !== undefined);
  return {
    documentType: 'observations',
    schemaVersion: 1,
    packageName: scope.packageName,
    versionName: scope.versions[0]!,
    versionCode: null,
    observations: [
      {
        id: `obs-${scope.packageName.toLowerCase().replace(/\./g, '-')}-${scope.versions[0]!}-${index.toString().padStart(3, '0')}`,
        artifact: null,
        implementationId: null,
        category: 'diagnostics',
        party: 'unknown',
        presence: 'documented',
        analysisScope:
          'Synthetic benchmark fixture; pinned documentation only.',
        confidenceRationale: 'Synthetic benchmark fixture citation.',
        toolRevision: null,
        catalogRevision: null,
        observedAt: null,
        recordedAt: ISO,
        author: 'benchmark-fixture',
        evidence:
          cited === undefined
            ? []
            : [
                {
                  type: cited.kind,
                  path: cited.path,
                  commit: cited.commit,
                  lines: cited.lineRange,
                  kind: 'documented-source',
                  asOf: ISO.slice(0, 10),
                  note: 'Synthetic benchmark fixture citation.',
                },
              ],
        supersedes: [],
        scopeFingerprint: sha256Hex(
          `synthetic observation ${fixture.spec.id} ${index}`,
        ),
      },
    ],
    decisions: [],
  };
}

function proposalOutput(evidenceGroups: string[][]): string {
  const proposals = evidenceGroups.map((evidenceIds, index) => {
    const fixture =
      evidenceIds
        .map((id) => FIXTURE_BY_EVIDENCE.get(id))
        .find((entry) => entry !== undefined) ?? FIXTURES[0]!;
    return {
      documentKind: 'observations',
      document: observationDocument(fixture, evidenceIds, index),
      evidenceIds,
    };
  });
  return JSON.stringify({
    kind: 'observation-proposal',
    proposals,
    evidenceIds: [...new Set(evidenceGroups.flat())],
    requestedEvidence: [],
    uncertainty: { level: 'low', reasons: ['synthetic benchmark reply'] },
    noImpactReason: null,
    notes: 'synthetic benchmark reply',
  });
}

function findingsFor(fixture: CaseFixture): string[][] {
  return fixture.groundTruth.findings.map((finding) => [
    ...finding.requiredEvidenceIds,
  ]);
}

test('ordinary benchmark rejects a null output ceiling before provider execution', async () => {
  let calls = 0;
  const provider = createFakeProvider({
    script: (request) => {
      calls++;
      return completed(
        proposalOutput(findingsFor(fixtureFor(request))),
        10,
        5,
        request.role,
      );
    },
  });
  const input = makeInput(provider, new ManualClock());
  input.limits.maxOutputTokens = null;
  const result = await collectBenchmark(input);
  expect(result.collectionJson).toBeNull();
  expect(result.reasons).toContain(
    'BENCHMARK_INPUT_LIMITS_INVALID:maxOutputTokens',
  );
  expect(calls).toBe(0);
});

test('attended case refuses a resolved fallback and never constructs a report', async () => {
  let requests = 0;
  const provider = createFakeProvider({
    script: (request) => {
      requests++;
      expect(request.limits.maxOutputTokens).toBeNull();
      const result = completed(
        proposalOutput(findingsFor(fixtureFor(request))),
        10,
        5,
        request.role,
      );
      result.resolvedModel!.usedFallback = true;
      return result;
    },
  });
  const input = makeInput(provider, new ManualClock());
  const caseId = BENCHMARK_CASE_IDS[1]!;
  input.approval.approvedCaseIds = [caseId];
  const result = await runAttendedBenchmarkCase(input, caseId, SELECTOR);
  expect(requests).toBe(1);
  expect(result.reasons).toContain('BENCHMARK_SMOKE_SELECTOR_MISMATCH');
  expect('report' in result).toBe(false);
});

test('attended result retains an explicit usage lower bound', async () => {
  const provider = createFakeProvider({
    script: (request) => {
      const result = completed(
        proposalOutput(findingsFor(fixtureFor(request))),
        10,
        5,
        request.role,
      );
      result.usage.completeness = 'lower-bound';
      return result;
    },
  });
  const input = makeInput(provider, new ManualClock());
  const caseId = BENCHMARK_CASE_IDS[1]!;
  input.approval.approvedCaseIds = [caseId];
  const outcome = await runAttendedBenchmarkCase(input, caseId, SELECTOR);
  expect(outcome.result?.usage.completeness).toBe('lower-bound');
  expect(outcome.result?.usage.costUnknown).toBe(true);
});

test('verifies private v2 replay without authorizing or invoking providers', async () => {
  const root = mkdtempSync(join(tmpdir(), 'insights-benchmark-'));
  try {
    const git = (...args: string[]) =>
      execFileSync('git', ['-C', root, ...args], { encoding: 'utf8' }).trim();
    git('init', '-q');
    for (const spec of BENCHMARK_CASES) {
      for (const ref of spec.requiredEvidence) {
        const path = join(root, ref.path);
        mkdirSync(dirname(path), { recursive: true });
        writeFileSync(path, `synthetic blob ${ref.path}`);
      }
    }
    git('add', '.');
    git(
      '-c',
      'user.name=Fixture',
      '-c',
      'user.email=fixture@example.invalid',
      '-c',
      'commit.gpgsign=false',
      'commit',
      '-qm',
      'fixture',
    );
    const commit = git('rev-parse', 'HEAD');
    const clock = new ManualClock();
    let calls = 0;
    const provider = createFakeProvider({
      script: (request) => {
        calls++;
        clock.advance(1);
        return completed(
          request.role === 'reviewer'
            ? JSON.stringify({ decision: 'accept', reasons: ['synthetic'] })
            : proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        );
      },
    });
    const input = makeInput(provider, clock);
    input.provenance.datasetCommit = commit;
    input.matrix = (['extractor', 'analyst', 'reviewer'] as const).map(
      (role) => ({
        role,
        selector: SELECTOR,
        provider,
      }),
    );
    for (const fixture of FIXTURES) {
      input.groundTruth.cases.find(
        (entry) => entry.caseId === fixture.spec.id,
      )!.reviewerDecision = 'accept';
      const item = input.cases.find(
        (entry) => entry.caseId === fixture.spec.id,
      )!;
      item.reviewerProposal = JSON.parse(
        proposalOutput([fixture.evidence.map((ref) => ref.id)]),
      );
      for (const ref of item.evidence) {
        ref.commit = commit;
        ref.sha256 = sha256Hex(`synthetic blob ${ref.path}`);
        const index = item.packet.evidenceIndex.find(
          (entry) => entry.id === ref.id,
        )!;
        index.revision = commit;
        index.sha256 = ref.sha256;
      }
      item.packet.sourceSnapshots = item.evidence.map((ref) => ({
        evidenceId: ref.id,
        content: `synthetic blob ${ref.path}`,
        lineRange: null,
        truncated: false,
      }));
    }
    const collected = await collectBenchmark(input);
    expect(collected.collectionJson).not.toBeNull();
    const collection = JSON.parse(collected.collectionJson!);
    const adjudications = input.matrix.map((member, index) => {
      const adjudication = makeAdjudication();
      for (const [caseIndex, entry] of adjudication.cases.entries()) {
        entry.outputDigest =
          collection.outputs[
            index * BENCHMARK_CASE_IDS.length + caseIndex
          ].outputDigest;
        if (member.role === 'reviewer') {
          for (const finding of entry.findings) delete finding.proposalIndices;
        }
      }
      return adjudication;
    });
    const finalized = await finalizeBenchmark(
      input,
      collected.collectionJson!,
      adjudications,
    );
    expect(finalized.ok).toBe(true);
    const {
      provider: _provider,
      clock: _clock,
      adjudication: _adjudication,
      matrix,
      ...data
    } = input;
    const artifact = {
      schemaVersion: 2,
      kind: 'insights-review-private-benchmark-attestation',
      privacy: 'private-unredacted-model-output',
      input: {
        ...data,
        providerKind: 'fake',
        matrix: matrix!.map((member) => ({
          role: member.role,
          selector: member.selector,
          providerKind: 'fake',
        })),
      },
      collection,
      adjudications,
      report: finalized.report,
    };
    const verify = async (
      value: unknown,
      prompt = input.provenance.promptPolicyDigest,
    ) => {
      const bytes = JSON.stringify(value);
      return verifyPrivateBenchmarkAttestation(
        bytes,
        {
          reportBytes: bytes,
          approval: {
            benchmarkReportPath: 'private.json',
            benchmarkDigest: sha256Hex(bytes),
            approvedBy: input.approval.approvedBy,
            approvedAtIso: input.approval.approvedAtIso,
          },
          providerKind: 'fake',
          roleSelectors: {
            extractor: [SELECTOR],
            analyst: [SELECTOR],
            reviewer: [SELECTOR],
          },
          promptPolicyDigest: prompt,
          schemaPolicyDigest: input.provenance.schemaPolicyDigest,
        },
        root,
      );
    };
    expect((await verify(artifact)).ok).toBe(true);

    // Reconstructs the exact input shape verifyPrivateBenchmarkAttestation
    // feeds finalizeBenchmark. Version 2 finalization reads the stored
    // collection input, so mutated artifacts must refresh that snapshot (and
    // its digest) to stay internally consistent until the intended boundary.
    const projectionOf = (data: typeof artifact.input) => ({
      role: data.role,
      providerKind: data.providerKind,
      limits: data.limits,
      provenance: data.provenance,
      approval: data.approval,
      thresholds: data.thresholds,
      baseline: data.baseline,
      groundTruth: data.groundTruth,
      cases: data.cases,
      matrix: data.matrix.map((member) => ({
        role: member.role,
        selector: member.selector,
        providerKind: member.providerKind,
      })),
    });
    const digestOf = (data: typeof artifact.input): string =>
      collectionInputDigest({
        ...input,
        ...data,
        provider: { kind: data.providerKind } as unknown as ReviewProvider,
        clock: new ManualClock(),
        matrix: data.matrix.map((member) => ({
          ...member,
          provider: {
            kind: member.providerKind,
          } as unknown as ReviewProvider,
        })),
      } as BenchmarkRunInput);
    const syncInput = (target: typeof artifact): void => {
      target.collection.input = projectionOf(target.input);
      target.collection.inputDigest = digestOf(target.input);
    };

    const forged = structuredClone(artifact);
    forged.report!.cases[0]!.metrics.totalTokens = 1;
    expect((await verify(forged)).ok).toBe(false);

    const modified = structuredClone(artifact);
    modified.collection.outputs[0].result.rawOutput += ' ';
    expect((await verify(modified)).ok).toBe(false);

    // Tampered snapshot: metadata and collection digest stay consistent, so
    // only the committed-byte comparison can reject the packet text.
    const tamperedSnapshot = structuredClone(artifact);
    tamperedSnapshot.input.cases[0]!.packet.sourceSnapshots[0]!.content += '\n';
    syncInput(tamperedSnapshot);
    expect((await verify(tamperedSnapshot)).ok).toBe(false);

    // Missing snapshot: cited evidence without any packet bytes fails closed.
    const missingSnapshot = structuredClone(artifact);
    const snapshotCase = missingSnapshot.input.cases[0]!;
    const droppedId = snapshotCase.evidence[0]!.id;
    snapshotCase.packet.sourceSnapshots =
      snapshotCase.packet.sourceSnapshots.filter(
        (snapshot) => snapshot.evidenceId !== droppedId,
      );
    syncInput(missingSnapshot);
    expect((await verify(missingSnapshot)).ok).toBe(false);

    // Content-aware slice: line 1 of the single-line fixture blob is the whole
    // blob, so the slice digest and bytes are unchanged while range equality
    // (ref, index entry, snapshot) is newly required.
    const sliced = structuredClone(artifact);
    const slicedCase = sliced.input.cases[0]!;
    const slicedRange = { start: 1, end: 1 };
    slicedCase.evidence[0]!.lineRange = slicedRange;
    const slicedIndex = slicedCase.packet.evidenceIndex.find(
      (entry) => entry.id === slicedCase.evidence[0]!.id,
    )!;
    slicedIndex.lineRange = slicedRange;
    slicedCase.packet.sourceSnapshots[0]!.lineRange = slicedRange;
    // The report carries the normalized evidence refs; the replay must see the
    // same range or it would (correctly) report a non-reproducible report.
    sliced.report!.evidence.find(
      (entry) => entry.id === slicedCase.evidence[0]!.id,
    )!.lineRange = slicedRange;
    syncInput(sliced);
    expect((await verify(sliced)).ok).toBe(true);

    // Tampered slice bytes fail even with a refreshed collection digest.
    const tamperedSlice = structuredClone(sliced);
    tamperedSlice.input.cases[0]!.packet.sourceSnapshots[0]!.content += ' ';
    syncInput(tamperedSlice);
    expect((await verify(tamperedSlice)).ok).toBe(false);

    // A snapshot claiming a different range from its ref/index entry fails.
    const wrongSliceRange = structuredClone(sliced);
    wrongSliceRange.input.cases[0]!.packet.sourceSnapshots[0]!.lineRange = {
      start: 1,
      end: 2,
    };
    syncInput(wrongSliceRange);
    expect((await verify(wrongSliceRange)).ok).toBe(false);

    // A range beyond the pinned blob is malformed and rejected.
    const outOfRangeSlice = structuredClone(sliced);
    const outOfRangeCase = outOfRangeSlice.input.cases[0]!;
    const outOfRange = { start: 1, end: 2 };
    outOfRangeCase.evidence[0]!.lineRange = outOfRange;
    outOfRangeCase.packet.evidenceIndex.find(
      (entry) => entry.id === outOfRangeCase.evidence[0]!.id,
    )!.lineRange = outOfRange;
    outOfRangeCase.packet.sourceSnapshots[0]!.lineRange = outOfRange;
    syncInput(outOfRangeSlice);
    expect((await verify(outOfRangeSlice)).ok).toBe(false);

    // Forged diff text: the attestation records no commit pair to recompute a
    // diff from, so provided hunk text is never accepted as evidence.
    const forgedDiff = structuredClone(artifact);
    const diffCase = forgedDiff.input.cases[0]!;
    diffCase.packet.selectedDiff = [
      {
        evidenceId: diffCase.evidence[0]!.id,
        path: diffCase.evidence[0]!.path,
        change: 'modified',
        hunk: '--- a/insights/test.txt\n+++ b/insights/test.txt\n@@ -1 +1 @@\n-forged\n',
        truncated: false,
      },
    ];
    syncInput(forgedDiff);
    expect((await verify(forgedDiff)).ok).toBe(false);

    // Forged provenance: the dataset commit must be an actual commit object
    // in the repository, not just a well-formed 40-hex string.
    const forgedProvenance = structuredClone(artifact);
    forgedProvenance.input.provenance.datasetCommit = 'f'.repeat(40);
    syncInput(forgedProvenance);
    expect((await verify(forgedProvenance)).ok).toBe(false);

    // Wrong evidence digest: the packet index and collection digest are
    // refreshed too, so only the Git-byte verification catches the forgery.
    const wrongEvidence = structuredClone(artifact);
    const wrongCase = wrongEvidence.input.cases[0]!;
    wrongCase.evidence[0]!.sha256 = 'e'.repeat(64);
    const wrongIndex = wrongCase.packet.evidenceIndex.find(
      (entry) => entry.id === wrongCase.evidence[0]!.id,
    )!;
    wrongIndex.sha256 = wrongCase.evidence[0]!.sha256;
    syncInput(wrongEvidence);
    expect((await verify(wrongEvidence)).ok).toBe(false);

    const staleAdjudication = structuredClone(artifact);
    staleAdjudication.adjudications[2]!.cases[0]!.outputDigest = '0'.repeat(64);
    expect((await verify(staleAdjudication)).ok).toBe(false);

    const extraAdjudicationField = structuredClone(artifact);
    Object.assign(extraAdjudicationField.adjudications[0]!, { extra: true });
    expect((await verify(extraAdjudicationField)).ok).toBe(false);

    // Reviewer coverage dropped while the collection stays fully consistent
    // (outputs, clock readings and adjudications reduced to match): the replay
    // report no longer matches, so the missing matrix member is still caught.
    const missingReviewer = structuredClone(artifact);
    const perMember = BENCHMARK_CASE_IDS.length;
    missingReviewer.input.matrix = missingReviewer.input.matrix.slice(0, -1);
    missingReviewer.adjudications = missingReviewer.adjudications.slice(0, -1);
    missingReviewer.collection.outputs =
      missingReviewer.collection.outputs.slice(0, -perMember);
    missingReviewer.collection.clockReadings =
      missingReviewer.collection.clockReadings.slice(0, -perMember * 2);
    syncInput(missingReviewer);
    expect((await verify(missingReviewer)).ok).toBe(false);

    // A changed reviewer decision with a fresh adjudication digest passes the
    // digest and staleness boundaries, so only decision validation can catch
    // that the replayed verdict no longer matches the attested report.
    const modifiedDecision = structuredClone(artifact);
    const reviewerOutput = modifiedDecision.collection.outputs[2 * perMember]!;
    reviewerOutput.result.rawOutput = JSON.stringify({
      decision: 'reject',
      reasons: ['synthetic'],
    });
    reviewerOutput.outputDigest = sha256Hex(reviewerOutput.result.rawOutput);
    modifiedDecision.adjudications[2]!.cases[0]!.outputDigest =
      reviewerOutput.outputDigest;
    syncInput(modifiedDecision);
    expect((await verify(modifiedDecision)).ok).toBe(false);

    expect((await verify(artifact, '0'.repeat(64))).ok).toBe(false);
    expect((await verify({ ...artifact, unexpected: true })).ok).toBe(false);
    expect(calls).toBe(BENCHMARK_CASE_IDS.length * 3);
    expect(git('status', '--porcelain')).toBe('');
  } finally {
    rmSync(root, { recursive: true, force: true });
  }
});

describe('benchmark collection and finalization', () => {
  test('keeps provider errors and extra fields out of private collections and reports', async () => {
    const errorSecret = 'secret-provider-error';
    const thrownSecret = 'secret-provider-exception';
    const extraSecret = 'secret-injected-extra';
    const rawSecret = 'secret-unredacted-model-output';
    const rawOutput = `not-json ${rawSecret}`;
    const clock = new ManualClock();
    const provider: ReviewProvider = {
      kind: 'fake',
      dispose: async () => {},
      run: async (request) => {
        const { index } = fixtureFor(request);
        clock.advance(1);
        if (index === 1) throw new Error(thrownSecret);
        const result = completed(
          index === 2
            ? rawOutput
            : proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        );
        return {
          ...result,
          error: index === 0 ? errorSecret : null,
          injected: extraSecret,
          usage: { ...result.usage, injected: extraSecret },
          resolvedModel: { ...result.resolvedModel!, injected: extraSecret },
        };
      },
    };
    const input = makeInput(provider, clock);
    const direct = await runBenchmark(input);
    const directJson = JSON.stringify(direct);
    for (const secret of [errorSecret, thrownSecret, extraSecret, rawSecret]) {
      expect(directJson).not.toContain(secret);
    }
    expect(directJson).toContain('BENCHMARK_PROVIDER_ERROR');
    expect(directJson).toContain('BENCHMARK_PROVIDER_THROWN');

    const collected = await collectBenchmark(input);
    expect(collected.reasons).toEqual([]);
    const artifact = JSON.parse(collected.collectionJson!);
    expect(artifact.privacy).toBe('private-unredacted-model-output');
    expect(artifact.outputs[2].result.rawOutput).toBe(rawOutput);
    expect(artifact.outputs[2].outputDigest).toBe(sha256Hex(rawOutput));
    for (const secret of [errorSecret, thrownSecret, extraSecret]) {
      expect(collected.collectionJson).not.toContain(secret);
    }
    expect(collected.collectionJson).toContain(rawSecret);
    const finalized = await finalizeBenchmark(
      input,
      collected.collectionJson!,
      [makeAdjudication()],
    );
    for (const secret of [errorSecret, thrownSecret, extraSecret, rawSecret]) {
      expect(JSON.stringify(finalized)).not.toContain(secret);
    }
  });

  test('rejects oversize raw output rather than truncating adjudication bytes', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => completed('é'.repeat(32769), 10, 5, request.role),
    });
    const input = makeInput(provider, clock);
    const direct = await runBenchmark(input);
    expect(JSON.stringify(direct)).toContain(
      'BENCHMARK_PROVIDER_OUTPUT_TOO_LARGE',
    );
    const collected = await collectBenchmark(input);
    expect(collected.collectionJson).toBeNull();
    expect(collected.reasons).toEqual(['BENCHMARK_PROVIDER_OUTPUT_TOO_LARGE']);
  });

  test('adjudicates collected bytes without calling the provider again', async () => {
    const clock = new ManualClock();
    let calls = 0;
    const provider = createFakeProvider({
      script: (request) => {
        calls++;
        clock.advance(2);
        return completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        );
      },
    });
    const input = makeInput(provider, clock);
    const collected = await collectBenchmark(input);
    expect(collected.reasons).toEqual([]);
    expect(collected.collectionJson).not.toBeNull();
    const artifact = JSON.parse(collected.collectionJson!);
    expect(artifact.outputs).toHaveLength(BENCHMARK_CASE_IDS.length);
    const adjudication = makeAdjudication();
    for (const entry of adjudication.cases) {
      entry.outputDigest = artifact.outputs.find(
        (output: { caseId: string }) => output.caseId === entry.caseId,
      ).outputDigest;
    }
    const result = await finalizeBenchmark(input, collected.collectionJson!, [
      adjudication,
    ]);
    expect(result.ok).toBe(true);
    expect(calls).toBe(BENCHMARK_CASE_IDS.length);
    expect(result.cases.every((entry) => entry.metrics.timeMs === 2)).toBe(
      true,
    );
  });

  test('rejects stale adjudication and altered collected output', async () => {
    const clock = new ManualClock();
    let calls = 0;
    const provider = createFakeProvider({
      script: (request) => {
        calls++;
        clock.advance(1);
        return completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        );
      },
    });
    const input = makeInput(provider, clock);
    const collected = await collectBenchmark(input);
    const stale = makeAdjudication();
    stale.cases[0]!.outputDigest = '0'.repeat(64);
    const result = await finalizeBenchmark(input, collected.collectionJson!, [
      stale,
    ]);
    expect(result.ok).toBe(false);
    expect(result.cases[0]?.failureReasons.join(' ')).toContain(
      'does not match measured output',
    );
    const tampered = JSON.parse(collected.collectionJson!);
    tampered.outputs[0].result.rawOutput += ' ';
    const rejected = await finalizeBenchmark(input, JSON.stringify(tampered), [
      makeAdjudication(),
    ]);
    expect(rejected.reasons).toContain('BENCHMARK_COLLECTION_INVALID');
    expect(calls).toBe(BENCHMARK_CASE_IDS.length);
  });
  test('rejects unexpected collection data, privacy changes, and oversize artifacts', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) =>
        completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        ),
    });
    const input = makeInput(provider, clock);
    const collected = await collectBenchmark(input);
    const original = JSON.parse(collected.collectionJson!);
    const variants = [
      { ...original, extra: true },
      { ...original, privacy: 'public' },
      {
        ...original,
        outputs: original.outputs.map((entry: object, index: number) =>
          index === 0 ? { ...entry, extra: true } : entry,
        ),
      },
      {
        ...original,
        outputs: original.outputs.map(
          (entry: { result: object }, index: number) =>
            index === 0
              ? { ...entry, result: { ...entry.result, extra: true } }
              : entry,
        ),
      },
    ];
    for (const variant of variants) {
      const result = await finalizeBenchmark(input, JSON.stringify(variant), [
        makeAdjudication(),
      ]);
      expect(result.reasons).toContain('BENCHMARK_COLLECTION_INVALID');
    }
    const oversized = await finalizeBenchmark(
      input,
      ' '.repeat(4 * 1024 * 1024 + 1),
      [makeAdjudication()],
    );
    expect(oversized.reasons).toContain('BENCHMARK_COLLECTION_INVALID');
  });

  test('rejects approval by the ground-truth author or adjudicator', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) =>
        completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        ),
    });
    const input = makeInput(provider, clock);
    input.approval.approvedBy = input.groundTruth.authoredBy;
    expect((await runBenchmark(input)).reasons).toContain(
      'BENCHMARK_INPUT_APPROVAL_NOT_INDEPENDENT',
    );
    input.approval.approvedBy = input.adjudication!.adjudicatedBy;
    expect((await runBenchmark(input)).reasons).toContain(
      'BENCHMARK_INPUT_APPROVAL_NOT_INDEPENDENT',
    );
  });

  test('version 2 collection stores its serialized input under a matching digest', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) =>
        completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        ),
    });
    const input = makeInput(provider, clock);
    const collected = await collectBenchmark(input);
    expect(collected.reasons).toEqual([]);
    const artifact = JSON.parse(collected.collectionJson!);
    expect(artifact.version).toBe(2);
    expect(artifact.input).toBeDefined();
    expect(artifact.input.role).toBe('analyst');
    expect(artifact.input.providerKind).toBe('fake');
    expect(artifact.input.matrix).toBeNull();
    expect(artifact.input.cases).toEqual(input.cases);
    expect(artifact.input.groundTruth).toEqual(input.groundTruth);
    expect(artifact.inputDigest).toBe(collectionInputDigest(input));
    expect(artifact.inputDigest).toBe(sha256Hex(canonicalJson(artifact.input)));
  });

  test('finalizes a version 2 collection without the caller input', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) =>
        completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        ),
    });
    const input = makeInput(provider, clock);
    const collected = await collectBenchmark(input);
    const artifact = JSON.parse(collected.collectionJson!);
    const adjudication = bindAdjudication(artifact);
    const original = await finalizeBenchmark(input, collected.collectionJson!, [
      adjudication,
    ]);
    expect(original.ok).toBe(true);
    const unrelated: BenchmarkRunInput = {
      ...input,
      role: 'reviewer',
      cases: [],
      limits: { ...input.limits, maxRequests: 99, maxToolCalls: 99 },
      groundTruth: {
        authoredBy: 'someone-else',
        authoredAtIso: ISO,
        method: 'Unrelated caller input that must be ignored for v2.',
        cases: [],
      },
    };
    const replay = await finalizeBenchmark(
      unrelated,
      collected.collectionJson!,
      [adjudication],
    );
    expect(replay.ok).toBe(true);
    expect(replay.reportJson).toBe(original.reportJson);
    expect(replay.reasons).toEqual(original.reasons);
  });

  test('rejects a tampered version 2 input snapshot', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) =>
        completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        ),
    });
    const input = makeInput(provider, clock);
    const collected = await collectBenchmark(input);
    const artifact = JSON.parse(collected.collectionJson!);
    const adjudication = bindAdjudication(artifact);
    for (const mutate of [
      (value: typeof artifact) => {
        value.input.limits.maxRequests += 1;
      },
      (value: typeof artifact) => {
        value.inputDigest = '0'.repeat(64);
      },
      (value: typeof artifact) => {
        value.input.provenance.generatedAtIso = ISO;
        value.input.approval.approvedBy = 'forged-operator';
      },
    ]) {
      const tampered = structuredClone(artifact);
      mutate(tampered);
      const result = await finalizeBenchmark(input, JSON.stringify(tampered), [
        adjudication,
      ]);
      expect(result.reasons).toContain('BENCHMARK_COLLECTION_INVALID');
    }
  });

  test('supports version 1 artifacts but rejects unknown versions and v1 input smuggling', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) =>
        completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        ),
    });
    const input = makeInput(provider, clock);
    const collected = await collectBenchmark(input);
    const artifact = JSON.parse(collected.collectionJson!);
    const adjudication = bindAdjudication(artifact);
    const v1 = { ...artifact, version: 1 };
    delete v1.input;
    const legacy = await finalizeBenchmark(input, JSON.stringify(v1), [
      adjudication,
    ]);
    expect(legacy.ok).toBe(true);
    const smuggled = await finalizeBenchmark(
      input,
      JSON.stringify({ ...v1, input: artifact.input }),
      [adjudication],
    );
    expect(smuggled.reasons).toContain('BENCHMARK_COLLECTION_INVALID');
    for (const version of [0, 3, '2', null]) {
      const unknown = await finalizeBenchmark(
        input,
        JSON.stringify({ ...artifact, version }),
        [adjudication],
      );
      expect(unknown.reasons).toContain('BENCHMARK_COLLECTION_INVALID');
    }
  });
});

describe('reviewer benchmark fixtures', () => {
  test('collects reviewer decisions over proposed deltas and scores independently adjudicated bytes', async () => {
    const clock = new ManualClock();
    const decisions = ['accept', 'reject', 'defer'] as const;
    let calls = 0;
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        calls++;
        expect(request.role).toBe('reviewer');
        expect(request.instructions).toContain('PROPOSAL_JSON (DATA):');
        expect(request.instructions).toContain('Strict review rules:');
        expect(request.instructions).toContain('zero proposals');
        expect(request.outputSchemaDescription).toContain(
          '"decision":"accept"',
        );
        expect(request.envelope.packetJson).toBe(
          JSON.stringify(fixture.packet),
        );
        // Reviewer jobs use the operator-configured caps (multi-turn
        // accounting rejects a hardcoded single-request budget).
        expect(request.limits.maxToolCalls).toBe(input.limits.maxToolCalls);
        expect(request.limits.maxRequests).toBe(input.limits.maxRequests);
        clock.advance(1);
        return completed(
          JSON.stringify({
            decision: decisions[fixture.index],
            reasons: ['reviewed evidence'],
          }),
          10,
          5,
          'reviewer',
        );
      },
    });
    const input = makeInput(provider, clock);
    input.role = 'reviewer';
    for (const fixture of FIXTURES) {
      input.groundTruth.cases.find(
        (entry) => entry.caseId === fixture.spec.id,
      )!.reviewerDecision = decisions[fixture.index];
      input.cases.find(
        (entry) => entry.caseId === fixture.spec.id,
      )!.reviewerProposal = JSON.parse(
        proposalOutput([fixture.evidence.map((entry) => entry.id)]),
      );
    }
    const collected = await collectBenchmark(input);
    expect(collected.reasons).toEqual([]);
    const artifact = JSON.parse(collected.collectionJson!);
    const adjudication = makeAdjudication();
    for (const entry of adjudication.cases) {
      entry.outputDigest = artifact.outputs.find(
        (output: { caseId: string }) => output.caseId === entry.caseId,
      ).outputDigest;
      for (const finding of entry.findings) delete finding.proposalIndices;
    }
    const result = await finalizeBenchmark(input, collected.collectionJson!, [
      adjudication,
    ]);
    expect(result.ok).toBe(true);
    expect(result.cases.map((entry) => entry.metrics.accuracy)).toEqual([
      1, 1, 1,
    ]);
    expect(calls).toBe(BENCHMARK_CASE_IDS.length);

    adjudication.cases[0]!.findings[0]!.proposalIndices = [0];
    const indexed = await finalizeBenchmark(input, collected.collectionJson!, [
      adjudication,
    ]);
    expect(indexed.ok).toBe(false);
    expect(indexed.cases[0]?.metrics.accuracy).toBe(0);
    expect(indexed.cases[0]?.failureReasons).toContain(
      'reviewer adjudication cannot contain output proposal indices',
    );
    delete adjudication.cases[0]!.findings[0]!.proposalIndices;

    adjudication.cases[0]!.outputDigest = '0'.repeat(64);
    const stale = await finalizeBenchmark(input, collected.collectionJson!, [
      adjudication,
    ]);
    expect(stale.ok).toBe(false);
    expect(stale.cases[0]?.failureReasons.join(' ')).toContain(
      'does not match measured output',
    );
    expect(calls).toBe(BENCHMARK_CASE_IDS.length);
    input.adjudication = undefined;
    const missing = await runBenchmark(input);
    expect(missing.ok).toBe(false);
    expect(missing.cases.every((entry) => entry.metrics.accuracy === 0)).toBe(
      true,
    );
  });
  test('does not award credit for a wrong reviewer decision', async () => {
    const clock = new ManualClock();
    const raw = JSON.stringify({ decision: 'accept', reasons: ['synthetic'] });
    const provider = createFakeProvider({
      script: () => {
        clock.advance(1);
        return completed(raw, 10, 5, 'reviewer');
      },
    });
    const input = makeInput(provider, clock);
    input.role = 'reviewer';
    for (const fixture of FIXTURES) {
      input.groundTruth.cases.find(
        (entry) => entry.caseId === fixture.spec.id,
      )!.reviewerDecision = 'reject';
      input.cases.find(
        (entry) => entry.caseId === fixture.spec.id,
      )!.reviewerProposal = JSON.parse(
        proposalOutput([fixture.evidence.map((entry) => entry.id)]),
      );
    }
    const collected = await collectBenchmark(input);
    const adjudication = makeAdjudication();
    for (const entry of adjudication.cases) {
      entry.outputDigest = sha256Hex(raw);
      for (const finding of entry.findings) delete finding.proposalIndices;
    }
    const result = await finalizeBenchmark(input, collected.collectionJson!, [
      adjudication,
    ]);
    expect(result.ok).toBe(false);
    expect(result.cases.every((entry) => entry.metrics.accuracy === 0)).toBe(
      true,
    );
  });
});

describe('runBenchmark', () => {
  test('rejects evidence outside the fixed case scope or with a mismatched kind', async () => {
    for (const mutation of ['extra', 'kind'] as const) {
      const clock = new ManualClock();
      const provider = createFakeProvider({
        script: (request) =>
          completed(
            proposalOutput(findingsFor(fixtureFor(request))),
            10,
            5,
            request.role,
          ),
      });
      const input = makeInput(provider, clock);
      const packet = input.cases[0]!.packet;
      if (mutation === 'extra') {
        packet.evidenceIndex.push({
          ...packet.evidenceIndex[0]!,
          id: 'ev-unexpected',
        });
      } else {
        packet.evidenceIndex[0]!.kind = 'diff-hunk';
      }
      const result = await runBenchmark(input);
      expect(result.ok).toBe(false);
      expect(
        result.reasons.some((reason) => reason.includes('PACKET_EVIDENCE_')),
      ).toBe(true);
    }
  });

  test('rejects measured usage and elapsed time beyond request limits', async () => {
    for (const violation of [
      'requests',
      'toolCalls',
      'outputTokens',
      'wallTimeMs',
    ] as const) {
      const clock = new ManualClock();
      const provider = createFakeProvider({
        script: (request) => {
          clock.advance(violation === 'wallTimeMs' ? 1001 : 1);
          const result = completed(
            proposalOutput(findingsFor(fixtureFor(request))),
            10,
            5,
            request.role,
          );
          if (violation === 'requests') result.usage.requests = 2;
          if (violation === 'toolCalls') result.usage.toolCalls = 5;
          if (violation === 'outputTokens') {
            result.usage.outputTokens = 1001;
            result.usage.totalTokens = 1011;
          }
          return result;
        },
      });
      const input = makeInput(provider, clock);
      const result = await runBenchmark(input);
      expect(result.ok).toBe(false);
      expect(result.cases.every((entry) => entry.metrics.failures === 1)).toBe(
        true,
      );
      const collected = await collectBenchmark(input);
      expect(collected.collectionJson).not.toBeNull();
      const replay = await finalizeBenchmark(input, collected.collectionJson!, [
        makeAdjudication(),
      ]);
      expect(replay.ok).toBe(false);
      expect(replay.cases.every((entry) => entry.metrics.failures === 1)).toBe(
        true,
      );
    }
  });

  test('runs a deterministic multi-selector matrix with separate adjudications', async () => {
    const clock = new ManualClock();
    const selectors = ['test/one', 'test/two', 'test/three', 'test/four'];
    const providers = selectors.map((selector) =>
      createFakeProvider({
        script: (request) => {
          const fixture = fixtureFor(request);
          clock.advance(1);
          const result = completed(
            proposalOutput(findingsFor(fixture)),
            10,
            5,
            request.role,
          );
          return {
            ...result,
            resolvedModel: { ...result.resolvedModel!, selector },
          };
        },
      }),
    );
    const input = makeInput(providers[0]!, clock);
    input.approval.approvedSelectors = selectors;
    input.matrix = selectors.map((selector, index) => ({
      role: index % 2 === 0 ? 'extractor' : 'analyst',
      selector,
      provider: providers[index]!,
      adjudication: makeAdjudication(),
    }));
    const result = await runBenchmark(input);
    expect(result.ok).toBe(true);
    expect(result.report?.cases).toHaveLength(12);
    expect(
      new Set(result.report?.cases.map((entry) => entry.resolved.selector))
        .size,
    ).toBe(4);
    expect(
      result.report?.cases.every((entry) => entry.metrics.attempts === 1),
    ).toBe(true);
  });

  test('rejects duplicate matrix identities and a mismatched resolved selector', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        clock.advance(1);
        return completed(
          proposalOutput(findingsFor(fixture)),
          10,
          5,
          request.role,
        );
      },
    });
    const input = makeInput(provider, clock);
    input.approval.approvedSelectors = ['test/other'];
    const entry = {
      role: 'analyst' as const,
      selector: 'test/other',
      provider,
      adjudication: makeAdjudication(),
    };
    input.matrix = [entry, entry];
    const duplicate = await runBenchmark(input);
    expect(duplicate.reasons).toContain(
      'BENCHMARK_INPUT_MATRIX_DUPLICATE:analyst:test/other',
    );
    input.matrix = [entry];
    const mismatch = await runBenchmark(input);
    expect(mismatch.ok).toBe(false);
    expect(mismatch.cases[0]?.failureReasons.join(' ')).toContain(
      'does not match requested selector',
    );
  });

  test('does not reuse adjudication from another matrix member', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        clock.advance(1);
        return completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        );
      },
    });
    const input = makeInput(provider, clock);
    input.matrix = [{ role: 'analyst', selector: SELECTOR, provider }];
    const result = await runBenchmark(input);
    expect(result.ok).toBe(false);
    expect(
      result.cases.every((entry) =>
        entry.failureReasons.some((reason) =>
          reason.includes('adjudication missing'),
        ),
      ),
    ).toBe(true);
  });

  test('rejects self-declared adjudication by the ground truth author', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider();
    const input = makeInput(provider, clock);
    input.adjudication!.adjudicatedBy = input.groundTruth.authoredBy;
    const result = await runBenchmark(input);
    expect(result.reasons).toContain(
      'BENCHMARK_INPUT_ADJUDICATION_NOT_INDEPENDENT',
    );
  });
  test('executes all three cases and measures the complete report', async () => {
    const clock = new ManualClock();
    const durations = [7, 11, 13];
    const inputTokens = [100, 200, 300];
    const outputTokens = [50, 60, 70];
    let calls = 0;
    const provider = createFakeProvider({
      script: (request) => {
        calls += 1;
        const fixture = fixtureFor(request);
        clock.advance(durations[fixture.index] as number);
        return completed(
          proposalOutput(findingsFor(fixture)),
          inputTokens[fixture.index] as number,
          outputTokens[fixture.index] as number,
          request.role,
        );
      },
    });

    const result = await runBenchmark(makeInput(provider, clock));

    expect(calls).toBe(3);
    expect(result.ok).toBe(true);
    expect(result.reasons).toEqual([]);
    expect(result.evaluation?.ok).toBe(true);
    expect(result.report).not.toBeNull();
    expect(result.report?.cases.map((entry) => entry.caseId)).toEqual([
      ...BENCHMARK_CASE_IDS,
    ]);
    expect(result.report?.verdict).toBe('passed');
    for (const entry of result.report?.cases ?? []) {
      expect(entry.status).toBe('passed');
      expect(entry.metrics.accuracy).toBe(1);
      expect(entry.metrics.failures).toBe(0);
      expect(entry.metrics.attempts).toBe(1);
    }
    expect(result.report?.cases[0]?.metrics).toEqual({
      accuracy: 1,
      inputTokens: 100,
      outputTokens: 50,
      totalTokens: 150,
      timeMs: 7,
      failures: 0,
      attempts: 1,
    });
    expect(result.report?.cases[1]?.metrics.totalTokens).toBe(260);
    expect(result.report?.cases[2]?.metrics.totalTokens).toBe(370);
    expect(evaluateBenchmarkReport(result.reportJson as string).ok).toBe(true);
    expect(result.limitations.length).toBeGreaterThan(0);
  });

  test('records malformed and failed provider outputs as measured failures', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        clock.advance(10);
        if (fixture.index === 0) {
          return completed('this is not json', 10, 5, request.role);
        }
        if (fixture.index === 1) {
          return {
            status: 'failed',
            terminal: false,
            rawOutput: null,
            usage: usage(20, 0),
            resolvedModel: null,
            error: 'synthetic provider outage',
          };
        }
        return completed(
          proposalOutput(findingsFor(fixture)),
          30,
          15,
          request.role,
        );
      },
    });

    const result = await runBenchmark(makeInput(provider, clock));

    expect(result.ok).toBe(false);
    expect(result.report?.verdict).toBe('failed');
    expect(result.evaluation?.ok).toBe(false);
    expect(result.reasons).toContain('REPORT_VERDICT_FAILED');
    expect(result.reasons).toContain(
      'REPORT_CASE_FAILED:adobe-reader-documentation',
    );
    const adobe = result.cases[0];
    expect(adobe?.validationStatus).toBe('invalid-json');
    expect(adobe?.metrics).toMatchObject({
      accuracy: 0,
      failures: 1,
      attempts: 1,
      timeMs: 10,
      inputTokens: 10,
      outputTokens: 5,
      totalTokens: 15,
    });
    const sidelineswap = result.cases[1];
    expect(sidelineswap?.providerStatus).toBe('failed');
    expect(sidelineswap?.metrics).toMatchObject({
      accuracy: 0,
      failures: 1,
      attempts: 1,
      inputTokens: 20,
      outputTokens: 0,
      totalTokens: 20,
    });
    const fizz = result.cases[2];
    expect(fizz?.metrics.accuracy).toBe(1);
    expect(fizz?.metrics.failures).toBe(0);
  });

  test('computes accuracy, token, time and failure math without rounding', async () => {
    const clock = new ManualClock();
    const adobeFixture = FIXTURES[0];
    const fizzFixture = FIXTURES[2];
    if (!adobeFixture || !fizzFixture) throw new Error('fixture missing');
    const adobeFirst = adobeFixture.groundTruth.findings[0];
    if (!adobeFirst) throw new Error('fixture missing first finding');
    // One supported claim, one unsupported proposal, one missing claim.
    const adobeOutput = proposalOutput([
      [...adobeFirst.requiredEvidenceIds],
      [adobeFixture.evidence[1]!.id],
    ]);
    const fizzOutput = proposalOutput(findingsFor(fizzFixture));
    const adjudication = makeAdjudication({
      'adobe-reader-documentation': {
        rawOutput: adobeOutput,
        supported: [adobeFirst.id],
        unexpected: 1,
      },
      'fizz-multi-target': { rawOutput: fizzOutput, supported: [] },
    });
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        clock.advance([5, 6, 7][fixture.index] as number);
        if (fixture.index === 0) {
          return completed(adobeOutput, 10, 1, request.role);
        }
        if (fixture.index === 1) {
          return completed(
            proposalOutput(findingsFor(fixture)),
            20,
            2,
            request.role,
          );
        }
        return completed(fizzOutput, 30, 3, request.role);
      },
    });

    const result = await runBenchmark(
      makeInput(provider, clock, {
        thresholds: makeThresholds(0),
        baseline: makeBaseline(0),
        adjudication,
      }),
    );

    expect(result.ok).toBe(true);
    const adobe = result.cases[0];
    expect(adobe?.metrics.accuracy).toBeCloseTo(1 / 3, 12);
    expect(adobe?.metrics).toMatchObject({
      inputTokens: 10,
      outputTokens: 1,
      totalTokens: 11,
      timeMs: 5,
      failures: 0,
      attempts: 1,
    });
    expect(adobe?.unexpectedProposalCount).toBe(1);
    expect(adobe?.matchedFindingIds).toHaveLength(1);
    expect(adobe?.missingFindingIds).toHaveLength(1);

    const sidelineswap = result.cases[1];
    expect(sidelineswap?.metrics).toMatchObject({
      accuracy: 1,
      inputTokens: 20,
      outputTokens: 2,
      totalTokens: 22,
      timeMs: 6,
    });

    const fizz = result.cases[2];
    expect(fizz?.metrics).toMatchObject({
      accuracy: 0,
      inputTokens: 30,
      outputTokens: 3,
      totalTokens: 33,
      timeMs: 7,
    });
    expect(result.report?.cases[0]?.metrics.accuracy).toBeCloseTo(1 / 3, 12);
  });

  test('fails the report when measured accuracy misses the explicit baseline', async () => {
    const clock = new ManualClock();
    const adobeFixture = FIXTURES[0];
    if (!adobeFixture) throw new Error('fixture missing');
    const adobeFirst = adobeFixture.groundTruth.findings[0];
    if (!adobeFirst) throw new Error('fixture missing first finding');
    const adobeOutput = proposalOutput([
      [...adobeFirst.requiredEvidenceIds],
      [...adobeFirst.requiredEvidenceIds],
    ]);
    const adjudication = makeAdjudication({
      'adobe-reader-documentation': {
        rawOutput: adobeOutput,
        supported: [adobeFirst.id],
        unexpected: 1,
      },
    });
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        clock.advance(10);
        if (fixture.index === 0) {
          return completed(adobeOutput, 10, 5, request.role);
        }
        return completed(
          proposalOutput(findingsFor(fixture)),
          10,
          5,
          request.role,
        );
      },
    });

    const result = await runBenchmark(
      makeInput(provider, clock, { adjudication }),
    );

    expect(result.ok).toBe(false);
    expect(result.report?.verdict).toBe('failed');
    expect(result.report?.cases[0]?.metrics.accuracy).toBeCloseTo(1 / 3, 12);
    expect(result.reasons).toContain(
      'REPORT_THRESHOLD_EXCEEDED:adobe-reader-documentation:accuracy',
    );
    expect(result.reasons).toContain(
      'REPORT_THRESHOLD_EXCEEDED:adobe-reader-documentation:baseline-accuracy',
    );
    expect(result.reasons).toContain('REPORT_VERDICT_FAILED');
  });

  test('fails closed before provider calls when a case is missing', async () => {
    const clock = new ManualClock();
    let calls = 0;
    const provider = createFakeProvider({
      script: () => {
        calls += 1;
        throw new Error('provider must not be called');
      },
    });
    const input = makeInput(provider, clock);
    input.cases = input.cases.filter(
      (entry) => entry.caseId !== 'fizz-multi-target',
    );

    const result = await runBenchmark(input);

    expect(calls).toBe(0);
    expect(result.ok).toBe(false);
    expect(result.report).toBeNull();
    expect(result.reportJson).toBeNull();
    expect(result.evaluation).toBeNull();
    expect(result.reasons).toContain(
      'BENCHMARK_INPUT_CASE_MISSING:fizz-multi-target',
    );
  });

  test('fails closed for incomplete approval and out-of-scope ground truth', async () => {
    const clock = new ManualClock();
    let calls = 0;
    const provider = createFakeProvider({
      script: () => {
        calls += 1;
        throw new Error('provider must not be called');
      },
    });
    const input = makeInput(provider, clock);
    input.approval = {
      ...input.approval,
      approvedCaseIds: input.approval.approvedCaseIds.slice(0, 1),
    };
    const adobeGroundTruth = input.groundTruth.cases[0];
    if (!adobeGroundTruth)
      throw new Error('fixture missing adobe ground truth');
    adobeGroundTruth.findings = [
      {
        id: 'out-of-scope',
        statement: 'This cites another case evidence ID.',
        requiredEvidenceIds: ['ev-fizz-architecture'],
      },
    ];
    const adobeCase = input.cases[0];
    if (!adobeCase) throw new Error('fixture missing adobe case');
    const firstRef = adobeCase.evidence[0];
    if (!firstRef) throw new Error('fixture missing adobe evidence');
    firstRef.sha256 = sha256Hex('tampered evidence');

    const result = await runBenchmark(input);

    expect(calls).toBe(0);
    expect(result.ok).toBe(false);
    expect(result.report).toBeNull();
    expect(result.reasons).toContain(
      'BENCHMARK_INPUT_APPROVAL_INCOMPLETE:sidelineswap-transition',
    );
    expect(result.reasons).toContain(
      'BENCHMARK_INPUT_GROUND_TRUTH_UNSCOPED:adobe-reader-documentation:ev-fizz-architecture',
    );
    expect(result.reasons).toContain(
      'BENCHMARK_INPUT_PACKET_EVIDENCE_MISMATCH:adobe-reader-documentation:ev-adobe-reader-architecture',
    );
  });

  test('fails closed when the clock is not monotonic', async () => {
    let call = 0;
    const clock: Clock = {
      nowMs: () => {
        call += 1;
        return call === 1 ? 1000 : 900;
      },
    };
    const provider = createFakeProvider({
      script: (request) =>
        completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          1,
          1,
          request.role,
        ),
    });

    const result = await runBenchmark(makeInput(provider, clock));

    expect(result.ok).toBe(false);
    expect(result.report).toBeNull();
    expect(result.reasons).toEqual([
      'BENCHMARK_CLOCK_NOT_MONOTONIC:adobe-reader-documentation',
    ]);
  });

  test('does not award accuracy to citation-matching proposals without adjudication', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        clock.advance(5);
        // Every proposal repeats exactly the required evidence IDs but no
        // adjudication records whether the claims are supported.
        return completed(
          proposalOutput(findingsFor(fixture)),
          10,
          5,
          request.role,
        );
      },
    });
    const input = makeInput(provider, clock);
    input.adjudication = undefined;

    const result = await runBenchmark(input);

    expect(result.ok).toBe(false);
    expect(result.report?.verdict).toBe('failed');
    expect(result.reasons).toContain('REPORT_VERDICT_FAILED');
    for (const entry of result.cases) {
      expect(entry.metrics.accuracy).toBe(0);
      expect(entry.metrics.failures).toBe(1);
      expect(entry.failureReasons.join(' ')).toContain('adjudication missing');
    }
    expect(evaluateBenchmarkReport(result.reportJson as string).ok).toBe(false);
  });

  test('adjudication verdicts, not citations, determine accuracy', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        clock.advance(5);
        return completed(
          proposalOutput(findingsFor(fixture)),
          10,
          5,
          request.role,
        );
      },
    });
    const adjudication = makeAdjudication({
      'adobe-reader-documentation': { supported: [] },
      'sidelineswap-transition': { supported: [] },
      'fizz-multi-target': { supported: [] },
    });

    const result = await runBenchmark(
      makeInput(provider, clock, { adjudication }),
    );

    expect(result.ok).toBe(false);
    expect(result.report?.verdict).toBe('failed');
    for (const entry of result.cases) {
      expect(entry.metrics.accuracy).toBe(0);
      expect(entry.matchedFindingIds).toEqual([]);
      expect(entry.failureReasons).toEqual([]);
    }
  });

  test('does not credit supported verdicts whose proposals omit required citations', async () => {
    const clock = new ManualClock();
    const adobeFixture = FIXTURES[0];
    const sidelineFixture = FIXTURES[1];
    if (!adobeFixture || !sidelineFixture) throw new Error('fixture missing');
    const adobeFirst = adobeFixture.groundTruth.findings[0];
    if (!adobeFirst) throw new Error('fixture missing first finding');
    // Adobe cites only one of its two required evidence IDs, so only the first
    // finding is actually supported by the measured output.
    const adobeOutput = proposalOutput([[...adobeFirst.requiredEvidenceIds]]);
    // SidelineSwap emits a proposal that cites only the first finding's
    // evidence, so its other supported verdicts may not collect accuracy.
    const sidelineswapOutput = proposalOutput([
      [sidelineFixture.evidence[0]!.id],
    ]);
    // Fizz cites every required ID and must remain fully credited.
    const adjudication = makeAdjudication({
      'adobe-reader-documentation': {
        rawOutput: adobeOutput,
        supported: adobeFixture.groundTruth.findings.map(
          (finding) => finding.id,
        ),
        proposalIndices: Object.fromEntries(
          adobeFixture.groundTruth.findings.map((finding) => [finding.id, [0]]),
        ),
      },
      'sidelineswap-transition': {
        rawOutput: sidelineswapOutput,
        supported: sidelineFixture.groundTruth.findings
          .slice(1)
          .map((finding) => finding.id),
        proposalIndices: Object.fromEntries(
          sidelineFixture.groundTruth.findings
            .slice(1)
            .map((finding) => [finding.id, [0]]),
        ),
      },
    });
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        clock.advance(5);
        if (fixture.index === 0) {
          return completed(adobeOutput, 10, 1, request.role);
        }
        if (fixture.index === 1) {
          return completed(sidelineswapOutput, 20, 2, request.role);
        }
        return completed(
          proposalOutput(findingsFor(fixture)),
          30,
          3,
          request.role,
        );
      },
    });

    const result = await runBenchmark(
      makeInput(provider, clock, {
        thresholds: makeThresholds(0),
        baseline: makeBaseline(0),
        adjudication,
      }),
    );

    expect(result.ok).toBe(false);
    expect(result.report?.verdict).toBe('failed');
    expect(result.evaluation?.ok).toBe(false);
    expect(result.reasons).toContain(
      'REPORT_CASE_FAILED:adobe-reader-documentation',
    );
    expect(result.reasons).toContain(
      'REPORT_CASE_FAILED:sidelineswap-transition',
    );

    const adobe = result.cases[0];
    expect(adobe?.metrics.accuracy).toBe(0.5);
    expect(adobe?.metrics.failures).toBe(1);
    expect(adobe?.matchedFindingIds).toEqual([adobeFirst.id]);
    expect(adobe?.missingFindingIds).toHaveLength(1);
    expect(adobe?.failureReasons.join(' ')).toContain(
      'is not cited by every referenced output proposal',
    );

    const sidelineswap = result.cases[1];
    expect(sidelineswap?.metrics.accuracy).toBe(0);
    expect(sidelineswap?.metrics.failures).toBe(1);
    expect(sidelineswap?.matchedFindingIds).toEqual([]);
    expect(sidelineswap?.missingFindingIds).toHaveLength(
      sidelineFixture.groundTruth.findings.length,
    );
    expect(sidelineswap?.failureReasons.join(' ')).toContain(
      'is not cited by every referenced output proposal',
    );

    const fizz = result.cases[2];
    expect(fizz?.metrics.accuracy).toBe(1);
    expect(fizz?.metrics.failures).toBe(0);
    expect(fizz?.missingFindingIds).toEqual([]);
  });

  test('does not let an unrelated cited proposal supply a supported finding citation', async () => {
    const clock = new ManualClock();
    const fixture = FIXTURES[0]!;
    const finding = fixture.groundTruth.findings[0]!;
    // Proposal 0 asserts the finding while citing different evidence; proposal
    // 1 is unrelated but repeats the required citation.
    const rawOutput = proposalOutput([
      [fixture.evidence[1]!.id],
      [...finding.requiredEvidenceIds],
    ]);
    const adjudication = makeAdjudication({
      'adobe-reader-documentation': {
        rawOutput,
        supported: [finding.id],
        unexpected: 1,
        proposalIndices: { [finding.id]: [0] },
      },
    });
    const provider = createFakeProvider({
      script: (request) => {
        const current = fixtureFor(request);
        clock.advance(1);
        return completed(
          current.index === 0
            ? rawOutput
            : proposalOutput(findingsFor(current)),
          10,
          5,
          request.role,
        );
      },
    });
    const result = await runBenchmark(
      makeInput(provider, clock, {
        adjudication,
        thresholds: makeThresholds(0),
        baseline: makeBaseline(0),
      }),
    );
    expect(result.ok).toBe(false);
    expect(result.report?.verdict).toBe('failed');
    expect(evaluateBenchmarkReport(result.reportJson as string).ok).toBe(false);
    expect(result.cases[0]?.matchedFindingIds).not.toContain(finding.id);
    expect(result.cases[0]?.failureReasons.join(' ')).toContain(
      'is not cited by every referenced output proposal',
    );
    adjudication.cases[0]!.findings[0]!.proposalIndices = [0, 1];
    const mixed = await runBenchmark(
      makeInput(provider, clock, {
        adjudication,
        thresholds: makeThresholds(0),
        baseline: makeBaseline(0),
      }),
    );
    expect(mixed.ok).toBe(false);
    expect(mixed.cases[0]?.matchedFindingIds).not.toContain(finding.id);
  });

  test('counts unattributed proposals even when adjudication understates them', async () => {
    const clock = new ManualClock();
    const fixture = FIXTURES[0]!;
    const rawOutput = proposalOutput([
      ...findingsFor(fixture),
      findingsFor(fixture)[0]!,
    ]);
    const adjudication = makeAdjudication({
      'adobe-reader-documentation': { rawOutput, unexpected: 0 },
    });
    const provider = createFakeProvider({
      script: (request) => {
        const current = fixtureFor(request);
        clock.advance(1);
        return completed(
          current.index === 0
            ? rawOutput
            : proposalOutput(findingsFor(current)),
          10,
          5,
          request.role,
        );
      },
    });
    const result = await runBenchmark(
      makeInput(provider, clock, {
        adjudication,
        thresholds: makeThresholds(0),
        baseline: makeBaseline(0),
      }),
    );
    expect(result.cases[0]?.unexpectedProposalCount).toBe(1);
    expect(result.cases[0]?.metrics.accuracy).toBe(
      fixture.groundTruth.findings.length /
        (fixture.groundTruth.findings.length + 1),
    );
  });

  test('fails closed for missing, malformed, duplicate, and out-of-range proposal indices', async () => {
    const invalidIndices: unknown[] = [
      undefined,
      [],
      [-1],
      [0.5],
      [0, 0],
      [999],
      ['0'],
      null,
    ];
    for (const indices of invalidIndices) {
      const clock = new ManualClock();
      const provider = createFakeProvider({
        script: (request) => {
          clock.advance(1);
          return completed(
            proposalOutput(findingsFor(fixtureFor(request))),
            10,
            5,
            request.role,
          );
        },
      });
      const adjudication = makeAdjudication();
      adjudication.cases[0]!.findings[0]!.proposalIndices = indices as number[];
      const result = await runBenchmark(
        makeInput(provider, clock, { adjudication }),
      );
      expect(result.ok).toBe(false);
      expect(result.report?.verdict).toBe('failed');
      expect(result.cases[0]?.metrics.accuracy).toBe(0);
      expect(result.cases[0]?.failureReasons.join(' ')).toContain(
        'invalid proposal indices',
      );
    }
  });

  test('rejects adjudication that does not bind to the measured output bytes', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        clock.advance(5);
        // Unrelated valid output, but the supplied adjudication was authored
        // against different bytes.
        return completed(
          proposalOutput(findingsFor(fixtureFor(request)).slice(0, 1)),
          10,
          5,
          request.role,
        );
      },
    });

    const result = await runBenchmark(makeInput(provider, clock));

    expect(result.ok).toBe(false);
    expect(result.report?.verdict).toBe('failed');
    for (const entry of result.cases) {
      expect(entry.metrics.accuracy).toBe(0);
      expect(entry.failureReasons.join(' ')).toContain(
        'does not match measured output',
      );
    }
  });

  test('rejects malformed adjudication before calling the provider', async () => {
    const clock = new ManualClock();
    let calls = 0;
    const provider = createFakeProvider({
      script: () => {
        calls += 1;
        throw new Error('provider must not be called');
      },
    });
    const adjudication = makeAdjudication();
    const firstCase = adjudication.cases[0];
    if (!firstCase) throw new Error('fixture missing adjudication case');
    const firstFinding = firstCase.findings[0];
    if (!firstFinding) throw new Error('fixture missing adjudication finding');
    firstFinding.verdict = 'probably-supported' as 'supported';

    const result = await runBenchmark(
      makeInput(provider, clock, { adjudication }),
    );

    expect(calls).toBe(0);
    expect(result.ok).toBe(false);
    expect(result.report).toBeNull();
    expect(
      result.reasons.some((reason) =>
        reason.includes('BENCHMARK_INPUT_ADJUDICATION_INVALID'),
      ),
    ).toBe(true);
  });

  test('preserves billed provider totals including cache and reasoning tokens', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        clock.advance(4);
        return {
          status: 'completed',
          terminal: true,
          rawOutput: proposalOutput(findingsFor(fixture)),
          usage: {
            requests: 1,
            inputTokens: 10,
            outputTokens: 5,
            cacheReadTokens: 7,
            cacheWriteTokens: 3,
            reasoningTokens: 2,
            totalTokens: 27,
            toolCalls: 0,
            costUsd: null,
            costUnknown: true,
          },
          resolvedModel: {
            role: request.role,
            selector: SELECTOR,
            modelId: MODEL_ID,
            usedFallback: false,
          },
          error: null,
        };
      },
    });

    const result = await runBenchmark(makeInput(provider, clock));

    expect(result.ok).toBe(true);
    expect(result.report?.verdict).toBe('passed');
    for (const entry of result.report?.cases ?? []) {
      expect(entry.metrics).toMatchObject({
        inputTokens: 10,
        outputTokens: 5,
        totalTokens: 27,
      });
    }
    expect(result.cases[0]?.usage).toMatchObject({
      cacheReadTokens: 7,
      cacheWriteTokens: 3,
      reasoningTokens: 2,
      totalTokens: 27,
    });
    expect(evaluateBenchmarkReport(result.reportJson as string).ok).toBe(true);
  });

  test('rejects malformed or under-reported usage instead of deflating totals', async () => {
    const baseUsage: UsageRecord = {
      requests: 1,
      inputTokens: 10,
      outputTokens: 5,
      cacheReadTokens: 7,
      cacheWriteTokens: 3,
      reasoningTokens: 2,
      totalTokens: 27,
      toolCalls: 0,
      costUsd: null,
      costUnknown: true,
    };
    const underReported = { ...baseUsage, totalTokens: 12 };
    const missingBucket = { ...baseUsage };
    Reflect.deleteProperty(missingBucket, 'cacheWriteTokens');

    for (const badUsage of [underReported, missingBucket]) {
      const clock = new ManualClock();
      const provider = createFakeProvider({
        script: (request) => {
          const fixture = fixtureFor(request);
          clock.advance(4);
          return {
            status: 'completed',
            terminal: true,
            rawOutput: proposalOutput(findingsFor(fixture)),
            usage: badUsage as UsageRecord,
            resolvedModel: {
              role: request.role,
              selector: SELECTOR,
              modelId: MODEL_ID,
              usedFallback: false,
            },
            error: null,
          };
        },
      });

      const result = await runBenchmark(makeInput(provider, clock));

      expect(result.ok).toBe(false);
      expect(result.report?.verdict).toBe('failed');
      for (const entry of result.cases) {
        expect(entry.metrics.totalTokens).toBe(0);
        expect(entry.metrics.failures).toBe(1);
        expect(entry.failureReasons.join(' ')).toContain(
          'provider usage was missing or invalid',
        );
      }
    }
  });

  test('a lower-bound token total cannot satisfy a numeric output ceiling', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        clock.advance(4);
        const result = completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        );
        result.usage.completeness = 'lower-bound';
        return result;
      },
    });
    const result = await runBenchmark(makeInput(provider, clock));
    expect(result.ok).toBe(false);
    expect(
      result.cases.some((entry) =>
        entry.failureReasons.includes(
          'provider output-token usage is incomplete',
        ),
      ),
    ).toBe(true);
  });

  test('fails when an approved selector was authorized but never measured', async () => {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        clock.advance(5);
        return completed(
          proposalOutput(findingsFor(fixture)),
          10,
          5,
          request.role,
        );
      },
    });
    const input = makeInput(provider, clock);
    input.approval = {
      ...input.approval,
      approvedSelectors: ['test/extractor', 'test/analyst', 'test/reviewer'],
    };

    const result = await runBenchmark(input);

    expect(result.ok).toBe(false);
    expect(result.report).toBeNull();
    expect(result.reasons).toContain(
      'BENCHMARK_SELECTOR_UNMEASURED:test/extractor',
    );
    expect(result.reasons).toContain(
      'BENCHMARK_SELECTOR_UNMEASURED:test/reviewer',
    );
    expect(result.cases).toHaveLength(3);
  });
});

/** Minimal member satisfying the closed attestation shape (guard only). */
function minimalClosedAttestation(): Record<string, unknown> {
  return {
    schemaVersion: 2,
    kind: 'insights-review-private-benchmark-attestation',
    privacy: 'private-unredacted-model-output',
    input: {
      role: 'extractor',
      providerKind: 'fake',
      limits: {
        maxRequests: 1,
        maxToolCalls: 1,
        maxOutputTokens: 1,
        wallTimeMs: 1,
      },
      provenance: {
        harnessId: 'test-harness',
        harnessVersion: 1,
        datasetCommit: COMMIT,
        promptPolicyDigest: 'a'.repeat(64),
        schemaPolicyDigest: 'b'.repeat(64),
        providerKind: 'fake',
        generatedAtIso: ISO,
      },
      approval: {
        approvedBy: 'operator',
        approvedAtIso: ISO,
        approvedCaseIds: [...BENCHMARK_CASE_IDS],
        approvedSelectors: [SELECTOR],
      },
      thresholds: {
        maxFailureRate: 0,
        maxTotalTokens: 0,
        maxTimeMs: 0,
        cases: Object.fromEntries(
          BENCHMARK_CASE_IDS.map((caseId) => [
            caseId,
            {
              minAccuracy: 0,
              minAccuracyDeltaVsBaseline: 0,
              maxTotalTokens: 0,
              maxTimeMs: 0,
              maxFailures: 0,
            },
          ]),
        ),
      },
      baseline: {
        performedBy: 'operator',
        performedAtIso: ISO,
        method: 'synthetic',
        cases: [],
      },
      groundTruth: {
        authoredBy: 'operator',
        authoredAtIso: ISO,
        method: 'synthetic',
        cases: [],
      },
      cases: [],
      matrix: [],
    },
    collection: {},
    adjudications: [],
    report: {},
  };
}

function minimalBundle(members: unknown[]): Record<string, unknown> {
  return {
    schemaVersion: 1,
    kind: 'insights-review-private-benchmark-attestation-bundle',
    privacy: 'private-unredacted-model-output',
    members,
  };
}

describe('private benchmark attestation bundle guard', () => {
  test('accepts a bounded, closed bundle of valid attestations', () => {
    expect(
      isPrivateBenchmarkAttestationBundle(
        minimalBundle([minimalClosedAttestation()]),
      ),
    ).toBe(true);
    expect(
      isPrivateBenchmarkAttestationBundle(
        minimalBundle([minimalClosedAttestation(), minimalClosedAttestation()]),
      ),
    ).toBe(true);
  });

  test('rejects empty, oversized, and malformed member lists', () => {
    expect(isPrivateBenchmarkAttestationBundle(minimalBundle([]))).toBe(false);
    expect(
      isPrivateBenchmarkAttestationBundle(
        minimalBundle(
          Array.from({ length: 33 }, () => minimalClosedAttestation()),
        ),
      ),
    ).toBe(false);
    expect(
      isPrivateBenchmarkAttestationBundle({
        ...minimalBundle([minimalClosedAttestation()]),
        members: 'not-an-array',
      }),
    ).toBe(false);
    const missingInput = minimalClosedAttestation();
    delete missingInput['input'];
    expect(
      isPrivateBenchmarkAttestationBundle(minimalBundle([missingInput])),
    ).toBe(false);
    expect(
      isPrivateBenchmarkAttestationBundle({
        ...minimalBundle([minimalClosedAttestation()]),
        unexpected: true,
      }),
    ).toBe(false);
  });
});

describe('scoped adjudication partition', () => {
  /** One in-scope extra proposal per case, so proposals exceed findings. */
  function scriptedWithExtra(): {
    provider: ReviewProvider;
    adjudication: BenchmarkAdjudication;
  } {
    const clock = new ManualClock();
    const provider = createFakeProvider({
      script: (request) => {
        const fixture = fixtureFor(request);
        const groups = findingsFor(fixture);
        clock.advance(1);
        return completed(
          proposalOutput([...groups, groups[0]!]),
          10,
          5,
          request.role,
        );
      },
    });
    const adjudication = makeAdjudication();
    for (const entry of adjudication.cases) {
      const fixture = FIXTURES.find((item) => item.spec.id === entry.caseId)!;
      const groups = findingsFor(fixture);
      entry.outputDigest = sha256Hex(proposalOutput([...groups, groups[0]!]));
      entry.unexpectedProposalCount = 0;
      entry.unexpectedProposalIndices = [];
      entry.ignoredProposalIndices = [groups.length];
    }
    return { provider, adjudication };
  }

  test('an ignored out-of-scope proposal does not lower accuracy', async () => {
    const { provider, adjudication } = scriptedWithExtra();
    const result = await runBenchmark(
      makeInput(provider, new ManualClock(), { adjudication }),
    );
    expect(result.report?.verdict).toBe('passed');
    for (const entry of result.report?.cases ?? []) {
      expect(entry.metrics.accuracy).toBe(1);
    }
    expect(result.cases.map((run) => run.unexpectedProposalCount)).toEqual(
      BENCHMARK_CASE_IDS.map(() => 0),
    );
  });

  test('an in-scope unexpected proposal lowers accuracy', async () => {
    const { provider, adjudication } = scriptedWithExtra();
    for (const entry of adjudication.cases) {
      const fixture = FIXTURES.find((item) => item.spec.id === entry.caseId)!;
      const groups = findingsFor(fixture);
      entry.ignoredProposalIndices = [];
      entry.unexpectedProposalIndices = [groups.length];
      entry.unexpectedProposalCount = 1;
    }
    const result = await runBenchmark(
      makeInput(provider, new ManualClock(), {
        adjudication,
        thresholds: makeThresholds(0.99),
      }),
    );
    for (const entry of result.report?.cases ?? []) {
      const findings = FIXTURES.find((item) => item.spec.id === entry.caseId)!
        .groundTruth.findings.length;
      expect(entry.metrics.accuracy).toBeCloseTo(findings / (findings + 1), 6);
    }
    expect(result.report?.verdict).toBe('failed');
  });

  test('an unclassified or overlapping partition fails the case closed', async () => {
    for (const mutate of [
      (entry: BenchmarkAdjudication['cases'][number]) => {
        entry.ignoredProposalIndices = [];
      },
      (entry: BenchmarkAdjudication['cases'][number]) => {
        entry.ignoredProposalIndices = [0];
      },
    ]) {
      const { provider, adjudication } = scriptedWithExtra();
      for (const entry of adjudication.cases) mutate(entry);
      const result = await runBenchmark(
        makeInput(provider, new ManualClock(), { adjudication }),
      );
      expect(result.report?.verdict).toBe('failed');
      const reasons = result.report?.cases.flatMap(
        (entry) => entry.failureReasons,
      );
      expect(
        reasons?.some(
          (reason) =>
            reason.includes('unclassified') || reason.includes('overlaps'),
        ),
      ).toBe(true);
    }
  });
});

describe('private collection diagnostics', () => {
  test('keeps a redacted OMP failure cause without leaking secrets', async () => {
    const secret = 'Bearer abcdefghijklmnopqrstuvwxyz012345';
    const clock = new ManualClock();
    const provider: ReviewProvider = {
      kind: 'omp',
      dispose: async () => {},
      run: async () => ({
        status: 'failed',
        terminal: true,
        rawOutput: null,
        usage: {
          requests: 1,
          inputTokens: 10,
          outputTokens: 0,
          cacheReadTokens: 0,
          cacheWriteTokens: 0,
          reasoningTokens: 0,
          totalTokens: 10,
          toolCalls: 0,
          costUsd: null,
          costUnknown: true,
        },
        resolvedModel: null,
        error: `session aborted by provider gateway (${secret})`,
      }),
    };
    const input = makeInput(provider, clock);
    input.provenance = { ...input.provenance, providerKind: 'omp' };
    const collected = await collectBenchmark(input);
    expect(collected.reasons).toEqual([]);
    const artifact = JSON.parse(collected.collectionJson!) as {
      outputs: Array<{
        errorDetail?: string | null;
        result: { error: string };
      }>;
    };
    const detail = artifact.outputs[0]!.errorDetail;
    expect(detail).toContain('session aborted by provider gateway');
    expect(detail).not.toContain('abcdefghijklmnopqrstuvwxyz');
    expect(detail).toContain('[redacted]');
    // The replay snapshot still carries only the stable code.
    expect(artifact.outputs[0]!.result.error).toBe('BENCHMARK_PROVIDER_ERROR');
  });

  test('does not record provider text from a non-OMP provider', async () => {
    const secret = 'secret-provider-error';
    const clock = new ManualClock();
    const provider: ReviewProvider = {
      kind: 'fake',
      dispose: async () => {},
      run: async () => ({
        status: 'failed',
        terminal: true,
        rawOutput: null,
        usage: {
          requests: 1,
          inputTokens: 1,
          outputTokens: 0,
          cacheReadTokens: 0,
          cacheWriteTokens: 0,
          reasoningTokens: 0,
          totalTokens: 1,
          toolCalls: 0,
          costUsd: null,
          costUnknown: true,
        },
        resolvedModel: null,
        error: secret,
      }),
    };
    const collected = await collectBenchmark(makeInput(provider, clock));
    expect(collected.collectionJson).not.toContain(secret);
    const artifact = JSON.parse(collected.collectionJson!) as {
      outputs: Array<{ errorDetail?: string | null }>;
    };
    expect(artifact.outputs.every((entry) => !entry.errorDetail)).toBe(true);
  });
});

describe('benchmark instruction policy', () => {
  test('worker and reviewer prompts come from the policy template', () => {
    const fixture = FIXTURES[0]!;
    const worker = instructionsFor(fixture.spec.id, fixture.packet, undefined);
    expect(worker).toContain(`Benchmark case ${fixture.spec.id}`);
    expect(worker).toContain('repository.headRevision');
    expect(worker).toContain('Never split one claim');
    expect(worker).toContain('Known packet evidence IDs:');
    expect(worker).toContain('Strict output contract');
    expect(worker).toContain('must contain at least one proposal');
    expect(worker).toContain('Duplicate proposals');
    expect(worker).toContain('Duplicate evidence IDs');
    expect(worker).not.toContain('{{');

    const reviewer = instructionsFor(fixture.spec.id, fixture.packet, {
      decision: 'accept',
    });
    expect(reviewer).toContain('PROPOSAL_JSON (DATA):');
    expect(reviewer).toContain('"decision":"accept"');
    expect(reviewer).toContain('Strict review rules:');
    expect(reviewer).toContain('zero proposals');
    expect(reviewer).not.toContain('{{proposalJson}}');
  });

  test('schema policy never teaches empty proposals or empty documents', () => {
    const schema = readFileSync(
      join(import.meta.dir, '..', 'prompts', 'output-schema.md'),
      'utf8',
    );
    expect(schema).toMatch(/must contain at least one\s+proposal/);
    expect(schema).toContain('No-impact-proposal shape');
    expect(schema).toContain('"observations": [');
    expect(schema).toContain('"candidates": [');
    expect(schema).not.toMatch(/"proposals"\s*:\s*\[\s*\]/);
    expect(schema).not.toMatch(/"observations"\s*:\s*\[\s*\]/);
    expect(schema).not.toMatch(/"document"\s*:\s*\{\s*\}/);

    const extractor = readFileSync(
      join(import.meta.dir, '..', 'prompts', 'extractor.md'),
      'utf8',
    );
    expect(extractor).toContain('at least one proposal');
    expect(extractor).toContain('duplicate evidence IDs');

    const reviewer = readFileSync(
      join(import.meta.dir, '..', 'prompts', 'reviewer.md'),
      'utf8',
    );
    expect(reviewer).toContain('zero proposals');
    expect(reviewer).toContain('duplicate evidence IDs');
  });

  test('adapter sends the strict rules and non-empty schema example', async () => {
    const requests: ProviderJobRequest[] = [];
    const provider = createFakeProvider({
      script: (request) => {
        requests.push(request);
        return completed(
          proposalOutput(findingsFor(fixtureFor(request))),
          10,
          5,
          request.role,
        );
      },
    });
    const collected = await collectBenchmark(
      makeInput(provider, new ManualClock()),
    );
    expect(collected.collectionJson).not.toBeNull();
    const workerRequests = requests.filter(
      (request) => request.role !== 'reviewer',
    );
    expect(workerRequests).toHaveLength(BENCHMARK_CASE_IDS.length);
    for (const request of workerRequests) {
      expect(request.instructions).toContain('Strict output contract');
      expect(request.instructions).toContain(
        'must contain at least one proposal',
      );
      expect(request.instructions).toContain('Duplicate proposals');
      expect(request.instructions).toContain('Duplicate evidence IDs');
      expect(request.outputSchemaDescription).toMatch(
        /must contain at least one\s+proposal/,
      );
      expect(request.outputSchemaDescription).toContain(
        'No-impact-proposal shape',
      );
      expect(request.outputSchemaDescription).not.toMatch(
        /"proposals"\s*:\s*\[\s*\]/,
      );
      expect(request.outputSchemaDescription).not.toMatch(
        /"observations"\s*:\s*\[\s*\]/,
      );
      expect(request.outputSchemaDescription).not.toMatch(
        /"document"\s*:\s*\{\s*\}/,
      );
    }
  });
});

describe('evidence identity', () => {
  test('a slice of the required evidence satisfies the citation requirement', () => {
    const packet = {
      evidenceIndex: [
        { id: 'ev-a', path: 'docs/a.md', revision: 'c'.repeat(40) },
        { id: 'ev-a-slice-1', path: 'docs/a.md', revision: 'c'.repeat(40) },
        { id: 'ev-b', path: 'docs/b.md', revision: 'c'.repeat(40) },
      ],
    } as unknown as EvidencePacket;
    expect(evidenceCovers(packet, 'ev-a', 'ev-a')).toBe(true);
    expect(evidenceCovers(packet, 'ev-a-slice-1', 'ev-a')).toBe(true);
    expect(evidenceCovers(packet, 'ev-b', 'ev-a')).toBe(false);
    expect(evidenceCovers(packet, 'ev-missing', 'ev-a')).toBe(false);
  });
});
