import { describe, expect, test } from 'bun:test';
import { createFakeProvider } from './fake';
import type { EvidencePacket, ProviderJobRequest } from '../types';

const packet: EvidencePacket = {
  packetId: 'pkt-00000000000000000000000000000000',
  taskKey: 'tk-00000000000000000000000000000000',
  createdAtIso: '2026-01-01T00:00:00.000Z',
  priorAccepted: null,
  selectedDiff: [],
  sourceSnapshots: [],
  metadataSubset: null,
  registrySubset: null,
  evidenceIndex: [
    {
      id: 'ev-001',
      kind: 'source-snapshot',
      revision: 'a'.repeat(40),
      path: 'src/main.ts',
      lineRange: null,
      sha256: 'b'.repeat(64),
      note: 'pinned source snapshot',
    },
  ],
  caps: {
    maxTotalBytes: 262_144,
    maxSnapshotsPerPacket: 12,
    maxDiffEntriesPerPacket: 40,
    maxBytesPerSnapshot: 16_384,
  },
  limitations: [],
};

function request(role: ProviderJobRequest['role']): ProviderJobRequest {
  return {
    taskKey: 'tk-00000000000000000000000000000000',
    role,
    instructions: 'Return the required findings JSON.',
    envelope: {
      packetId: packet.packetId,
      taskKey: packet.taskKey,
      packetJson: JSON.stringify(packet),
    },
    outputSchemaDescription: '{"kind":"observation-proposal",...}',
    limits: {
      maxRequests: 1,
      maxToolCalls: 4,
      maxOutputTokens: 1000,
      wallTimeMs: 1000,
    },
  };
}

describe('createFakeProvider', () => {
  test('emits a valid observation proposal for the extractor role', async () => {
    const provider = createFakeProvider();
    const result = await provider.run(request('extractor'));
    expect(provider.kind).toBe('fake');
    expect(result.status).toBe('completed');
    expect(result.terminal).toBe(true);
    expect(result.error).toBeNull();
    const output = JSON.parse(result.rawOutput!);
    expect(output.kind).toBe('observation-proposal');
    expect(output.proposals).toHaveLength(1);
    expect(output.proposals[0].evidenceIds).toEqual(['ev-001']);
    expect(output.proposals[0].document).toMatchObject({
      documentType: 'observations',
      observations: [{ id: 'obs-fake-001' }],
    });
    expect(output.evidenceIds).toEqual(['ev-001']);
    await provider.dispose();
  });

  test('emits a review decision for the reviewer role', async () => {
    const provider = createFakeProvider();
    const result = await provider.run(request('reviewer'));
    const output = JSON.parse(result.rawOutput!);
    expect(output.decision).toBe('accept');
    expect(output.reasons.length).toBeGreaterThan(0);
    await provider.dispose();
  });

  test('emits a non-empty coverage candidate for the analyst role', async () => {
    const provider = createFakeProvider();
    const result = await provider.run(request('analyst'));
    const output = JSON.parse(result.rawOutput!);
    expect(output.kind).toBe('coverage-proposal');
    expect(output.proposals[0].document).toMatchObject({
      documentType: 'coverage-candidates',
      candidates: [{ id: 'cand-fake-001' }],
    });
    await provider.dispose();
  });

  test('requests evidence when the packet has no indexed evidence', async () => {
    const provider = createFakeProvider();
    const emptyPacket: EvidencePacket = { ...packet, evidenceIndex: [] };
    const emptyRequest: ProviderJobRequest = {
      ...request('extractor'),
      envelope: {
        ...request('extractor').envelope,
        packetJson: JSON.stringify(emptyPacket),
      },
    };
    const result = await provider.run(emptyRequest);
    const output = JSON.parse(result.rawOutput!);
    expect(output.kind).toBe('needs-more-evidence');
    expect(output.proposals).toEqual([]);
    expect(output.requestedEvidence.length).toBeGreaterThan(0);
    await provider.dispose();
  });

  test('reports honest usage and a resolved fake model', async () => {
    const provider = createFakeProvider();
    const result = await provider.run(request('analyst'));
    expect(result.usage.requests).toBe(1);
    expect(result.usage.costUsd).toBeNull();
    expect(result.usage.costUnknown).toBe(true);
    expect(result.resolvedModel).toEqual({
      role: 'analyst',
      selector: 'fake-model',
      modelId: 'fake-model',
      usedFallback: false,
    });
    await provider.dispose();
  });

  test('scripted behavior overrides the default for timeout and failure paths', async () => {
    const timeoutProvider = createFakeProvider({
      script: () => ({
        status: 'cancelled',
        terminal: false,
        rawOutput: null,
        usage: {
          requests: 1,
          inputTokens: 0,
          outputTokens: 0,
          cacheReadTokens: 0,
          cacheWriteTokens: 0,
          reasoningTokens: 0,
          totalTokens: 0,
          toolCalls: 0,
          costUsd: null,
          costUnknown: true,
        },
        resolvedModel: null,
        error: 'scripted wall time limit',
      }),
    });
    const timedOut = await timeoutProvider.run(request('extractor'));
    expect(timedOut.status).toBe('cancelled');
    expect(timedOut.terminal).toBe(false);
    expect(timedOut.error).toContain('wall time');

    const failingProvider = createFakeProvider({
      script: () => ({
        status: 'failed',
        terminal: false,
        rawOutput: null,
        usage: {
          requests: 1,
          inputTokens: 0,
          outputTokens: 0,
          cacheReadTokens: 0,
          cacheWriteTokens: 0,
          reasoningTokens: 0,
          totalTokens: 0,
          toolCalls: 0,
          costUsd: null,
          costUnknown: true,
        },
        resolvedModel: null,
        error: 'provider outage',
      }),
    });
    expect((await failingProvider.run(request('extractor'))).status).toBe(
      'failed',
    );

    const malformedProvider = createFakeProvider({
      script: () => ({
        status: 'completed',
        terminal: true,
        rawOutput: 'this is not json',
        usage: {
          requests: 1,
          inputTokens: 0,
          outputTokens: 0,
          cacheReadTokens: 0,
          cacheWriteTokens: 0,
          reasoningTokens: 0,
          totalTokens: 0,
          toolCalls: 0,
          costUsd: null,
          costUnknown: true,
        },
        resolvedModel: null,
        error: null,
      }),
    });
    const malformed = await malformedProvider.run(request('extractor'));
    expect(() => JSON.parse(malformed.rawOutput!)).toThrow();
    await timeoutProvider.dispose();
    await failingProvider.dispose();
    await malformedProvider.dispose();
  });

  test('dispose is idempotent and stops work', async () => {
    const provider = createFakeProvider();
    await provider.dispose();
    await provider.dispose();
    const result = await provider.run(request('extractor'));
    expect(result.status).toBe('failed');
    expect(result.error).toContain('disposed');
  });
});
