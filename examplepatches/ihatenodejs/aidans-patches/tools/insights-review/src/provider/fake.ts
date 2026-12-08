// Deterministic fake provider for contract tests and zero-model dry runs.
//
// The fake never imports the coding-agent SDK, never performs network I/O, and
// never fabricates cost. Its default replies are valid WorkerOutput JSON so the
// controller can exercise validation end to end without a model.

import type {
  EvidencePacket,
  ProviderJobRequest,
  ProviderJobResult,
  ReviewProvider,
  UsageRecord,
} from '../types';

export interface FakeProviderOptions {
  /**
   * Full override for adversarial tests (timeouts, provider failures,
   * malformed JSON, unexpected statuses). When provided it replaces the
   * deterministic default entirely; the result is returned as-is.
   */
  script?: (
    request: ProviderJobRequest,
  ) => ProviderJobResult | Promise<ProviderJobResult>;
}

function zeroUsage(outputTokens: number): UsageRecord {
  return {
    requests: 1,
    inputTokens: 0,
    outputTokens,
    cacheReadTokens: 0,
    cacheWriteTokens: 0,
    reasoningTokens: 0,
    totalTokens: outputTokens,
    toolCalls: 0,
    // No pricing is known for the synthetic model, so cost stays unknown.
    costUsd: null,
    costUnknown: true,
  };
}

function readPacket(request: ProviderJobRequest): EvidencePacket | null {
  try {
    const parsed: unknown = JSON.parse(request.envelope.packetJson);
    if (parsed !== null && typeof parsed === 'object')
      return parsed as EvidencePacket;
    return null;
  } catch {
    return null;
  }
}

function defaultOutput(request: ProviderJobRequest): string {
  const packet = readPacket(request);
  const evidenceId = packet?.evidenceIndex[0]?.id ?? null;
  const evidenceIds = evidenceId ? [evidenceId] : [];
  const uncertainty = { level: 'low', reasons: ['deterministic fake reply'] };

  if (request.role === 'reviewer') {
    // Reviewers return the controller's review-decision schema, not a
    // WorkerOutput proposal; the controller parses this directly.
    return JSON.stringify({
      decision: 'accept',
      reasons: ['deterministic fake reviewer accepted'],
    });
  }

  if (evidenceId === null) {
    // Without an indexed citation the honest reply is an explicit evidence
    // request; an empty proposal set is not a valid research output.
    return JSON.stringify({
      kind: 'needs-more-evidence',
      proposals: [],
      evidenceIds: [],
      requestedEvidence: ['evidence-index:any'],
      uncertainty,
      noImpactReason: null,
      notes: 'deterministic fake reply: packet has no evidence',
    });
  }

  if (request.role === 'analyst') {
    return JSON.stringify({
      kind: 'coverage-proposal',
      proposals: [
        {
          documentKind: 'coverage-candidate',
          document: {
            documentType: 'coverage-candidates',
            schemaVersion: 1,
            candidates: [{ id: 'cand-fake-001' }],
          },
          evidenceIds,
        },
      ],
      evidenceIds,
      requestedEvidence: [],
      uncertainty,
      noImpactReason: null,
      notes: 'deterministic fake analyst reply',
    });
  }

  return JSON.stringify({
    kind: 'observation-proposal',
    proposals: [
      {
        documentKind: 'observations',
        document: {
          documentType: 'observations',
          schemaVersion: 1,
          observations: [{ id: 'obs-fake-001' }],
        },
        evidenceIds,
      },
    ],
    evidenceIds,
    requestedEvidence: [],
    uncertainty,
    noImpactReason: null,
    notes: 'deterministic fake extractor reply',
  });
}

export function createFakeProvider(
  options: FakeProviderOptions = {},
): ReviewProvider {
  let disposed = false;
  return {
    kind: 'fake',
    async run(request: ProviderJobRequest): Promise<ProviderJobResult> {
      if (disposed) {
        return {
          status: 'failed',
          terminal: false,
          rawOutput: null,
          usage: zeroUsage(0),
          resolvedModel: null,
          error: 'fake provider is disposed',
        };
      }
      if (options.script) return await options.script(request);

      const rawOutput = defaultOutput(request);
      return {
        status: 'completed',
        terminal: true,
        rawOutput,
        usage: zeroUsage(rawOutput.length),
        resolvedModel: {
          role: request.role,
          selector: 'fake-model',
          modelId: 'fake-model',
          usedFallback: false,
        },
        error: null,
      };
    },
    async dispose(): Promise<void> {
      disposed = true;
    },
  };
}
