import { afterEach, describe, expect, test } from 'bun:test';
import { generateKeyPairSync } from 'node:crypto';
import {
  chmodSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { join } from 'node:path';
import { tmpdir } from 'node:os';
import { canonicalJson } from './canonical';
import { deriveTargetBindings } from './binding';
import { loadDataset } from './dataset';
import { FixtureRepo } from './git-fixtures';
import { parseMetadata } from './inventory';
import {
  producePromotionReport,
  readPromotionReportInput,
} from './promotion-report-producer';
import { sha256Hex } from '../../tools/insights-review/src/paths';
import { createFakeProvider } from '../../tools/insights-review/src/provider/fake';
import type {
  ReviewConfig,
  ReviewProvider,
} from '../../tools/insights-review/src/types';

const REPOSITORY = 'owner/repo';
const TARGET = {
  repository: REPOSITORY,
  candidateBranch: 'dev',
  baseBranch: 'main',
  channel: 'stable',
} as const;
const METADATA_PATH = 'patches-list.json';
const BUNDLE_PATH = 'patches-bundle.json';
const BINDING_PATH = 'tools/insights-review/target-binding.json';
const PROMPT_PATH = 'prompts/analyst.md';
const SCHEMA_PATH = 'insights/schema/contract.schema.json';
const MODEL_PATH = 'tools/insights-review/config/model.json';
const POLICY_PATH = 'insights/policy/enforcement.json';
const SOURCE_PATH = 'patches/src/main/kotlin/App.kt';
const SHARED_PATH = 'patches/src/main/kotlin/shared/Common.kt';
const RESEARCH_PATH = 'insights/methodology.md';

const roots: FixtureRepo[] = [];
afterEach(() => {
  for (const repo of roots.splice(0)) repo.close();
});

function fixture(name: string): FixtureRepo {
  const repo = FixtureRepo.create(name);
  roots.push(repo);
  return repo;
}

function entries(values: string[]) {
  return [...values].sort().map((value) => ({ value, description: value }));
}

function writeDataset(repo: FixtureRepo, metadata: string): void {
  const providers = canonicalJson({
    documentType: 'provider-registry',
    schemaVersion: 1,
    providers: [
      {
        id: 'example-provider',
        name: 'Example Provider',
        officialLinks: ['https://example.com/'],
        aliases: [{ type: 'provider', value: 'example' }],
        corporateRelationships: [],
      },
    ],
  });
  const implementations = canonicalJson({
    documentType: 'implementation-registry',
    schemaVersion: 1,
    implementations: [
      {
        id: 'firebase-performance',
        providerId: 'example-provider',
        ownership: 'provider',
        category: 'diagnostics',
        description: 'Fixture',
        aliases: [{ type: 'implementation', value: 'performance' }],
        signatureDigests: [],
      },
    ],
  });
  const taxonomy = canonicalJson({
    documentType: 'taxonomy',
    schemaVersion: 1,
    categories: entries([
      'analytics',
      'diagnostics',
      'advertising',
      'attribution',
      'identifiers',
      'marketing',
      'consent',
      'integrity',
      'other',
    ]),
    presence: entries([
      'documented',
      'static-detected',
      'runtime-observed',
      'not-detected-in-scope',
      'unknown',
    ]),
    coverage: entries(['targeted', 'partial', 'not-addressed', 'unknown']),
    verification: entries([
      'documented',
      'application-tested',
      'scoped-behavior-tested',
      'unknown',
    ]),
    evidenceKinds: entries([
      'documented-source',
      'git-history',
      'artifact-static',
      'artifact-dynamic',
      'device-observation',
      'patch-verification',
      'review-decision',
    ]),
  });
  repo.write('insights/registry/providers.json', providers);
  repo.write('insights/registry/implementations.json', implementations);
  repo.write('insights/registry/taxonomy.json', taxonomy);
  repo.write(
    POLICY_PATH,
    canonicalJson({
      kind: 'insights-enforcement-policy',
      policyVersion: 1,
      approvedBy: 'Fixture maintainer',
      approvedAt: '2026-01-01',
      approvalNote: 'Fixture policy for offline tests only.',
      baselineMetadataSha256: sha256Hex(metadata),
      baselineDocuments: {
        'registry/providers.json': sha256Hex(providers),
        'registry/implementations.json': sha256Hex(implementations),
        'registry/taxonomy.json': sha256Hex(taxonomy),
      },
      stages: { historical: 'warning', current: 'error', new: 'error' },
      exceptions: [],
    }),
  );
}

function seed(repo: FixtureRepo): void {
  const metadata = canonicalJson({
    version: '1.2.3',
    patches: [
      {
        name: 'Example',
        category: null,
        options: [],
        compatiblePackages: [
          {
            packageName: 'com.example.app',
            targets: [{ version: '1.0', versionCodes: null }],
          },
        ],
      },
    ],
  });
  repo.write(METADATA_PATH, metadata);
  repo.write(BUNDLE_PATH, canonicalJson({ version: '1.2.3' }));
  writeDataset(repo, metadata);
  const binding = deriveTargetBindings(
    loadDataset(join(repo.path, 'insights')),
    parseMetadata(new TextEncoder().encode(metadata)),
    TARGET.channel,
    sha256Hex(metadata),
  );
  repo.write(
    BINDING_PATH,
    canonicalJson({
      repository: REPOSITORY,
      candidateBranch: TARGET.candidateBranch,
      baseBranch: TARGET.baseBranch,
      ...binding,
    }),
  );
  repo.write(PROMPT_PATH, 'prompt policy v1\n');
  repo.write(
    SCHEMA_PATH,
    readFileSync(
      new URL('../../insights/schema/contract.schema.json', import.meta.url),
      'utf8',
    ),
  );
  repo.write(MODEL_PATH, '{"model":"omp-default"}\n');
  repo.write(SOURCE_PATH, 'class App\n');
  repo.write(SHARED_PATH, 'object Common\n');
}

function candidate(repo: FixtureRepo): {
  base: string;
  candidate: string;
} {
  const base = repo.commit('base');
  repo.branch('dev');
  repo.checkout('dev');
  repo.write(RESEARCH_PATH, '# Methodology\n\nFixture research delta.\n');
  repo.write(SOURCE_PATH, 'class App { /* candidate */ }\n');
  const candidate = repo.commit('candidate');
  return { base, candidate };
}

function coverageProvider(): ReviewProvider {
  const fake = createFakeProvider();
  return {
    kind: 'fake',
    async run(request) {
      const result = await fake.run(request);
      if (request.role === 'reviewer') return result;
      const packet = JSON.parse(request.envelope.packetJson) as {
        evidenceIndex?: { id?: string }[];
      };
      const evidenceId = packet.evidenceIndex?.[0]?.id ?? 'ev-001';
      return {
        ...result,
        rawOutput: JSON.stringify({
          kind: 'coverage-proposal',
          proposals: [
            {
              documentKind: 'coverage-candidate',
              document: {
                documentType: 'coverage-candidates',
                schemaVersion: 1,
                candidates: [{ id: 'cand-fixture-001' }],
              },
              evidenceIds: [evidenceId],
            },
          ],
          evidenceIds: [evidenceId],
          requestedEvidence: [],
          uncertainty: { level: 'low', reasons: ['fixture'] },
          noImpactReason: null,
          notes: null,
        }),
      };
    },
    dispose: () => fake.dispose(),
  };
}

function temporaryFile(
  directory: string,
  name: string,
  content: string,
): string {
  const path = join(directory, name);
  writeFileSync(path, content, { mode: 0o600 });
  chmodSync(path, 0o600);
  return path;
}

function baseConfig(
  repo: FixtureRepo,
  revisions: { base: string; candidate: string },
  directory: string,
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  const { privateKey } = generateKeyPairSync('ed25519');
  const privateKeyFile = temporaryFile(
    directory,
    'producer-key.pem',
    privateKey.export({ type: 'pkcs8', format: 'pem' }).toString(),
  );
  return {
    repositoryRoot: repo.path,
    target: { ...TARGET },
    expectedCandidateRevision: revisions.candidate,
    expectedBaseRevision: revisions.base,
    derivation: {
      metadataPath: METADATA_PATH,
      bundlePath: BUNDLE_PATH,
      targetBindingPath: BINDING_PATH,
      bundleVersion: '1.2.3',
      promptPath: PROMPT_PATH,
      schemaPath: SCHEMA_PATH,
      modelConfigPath: MODEL_PATH,
      policyPath: POLICY_PATH,
      source: {
        requiredPaths: [SOURCE_PATH],
        sharedDirectories: ['patches/src/main/kotlin/shared'],
      },
    },
    signer: { signerId: 'fixture:producer', privateKeyFile },
    validatorSourcePaths: [join(import.meta.dir, 'promotion-inputs.ts')],
    review: {
      configPath: join(directory, 'review-config.json'),
      provider: 'fake',
      adapterVersion: 'fixture-review-engine-v1',
      adapterDigest: sha256Hex('fixture-review-engine'),
      limits: {
        maxRequests: 8,
        maxToolCalls: 0,
        maxOutputTokens: 1000,
        wallTimeMs: 30_000,
      },
    },
    dispatchLogFile: join(directory, 'dispatch.jsonl'),
    outputFile: join(directory, 'envelope.json'),
    createdAtIso: new Date(Date.now() - 60_000).toISOString(),
    expiresAtIso: new Date(Date.now() + 60 * 60_000).toISOString(),
    intendedUse: 'controlled-test',
    ...overrides,
  };
}

describe('promotion report producer', () => {
  test('writes one controlled-test envelope from pinned Git inputs', async () => {
    const repo = fixture('report-producer');
    seed(repo);
    const revisions = candidate(repo);
    const directory = mkdtempSync(join(tmpdir(), 'promotion-report-producer-'));
    try {
      const raw = baseConfig(repo, revisions, directory);
      const fakeReview = {
        provider: { kind: 'fake' },
      } as ReviewConfig;
      const result = await producePromotionReport(raw, {
        loadReviewConfig: () => fakeReview,
        createProvider: async () => coverageProvider(),
      });
      expect(result.envelope.report.intendedUse).toBe('controlled-test');
      expect(result.envelope.report.target).toEqual(TARGET);
      expect(result.envelope.report.reviewProvider.kind).toBe('fake');
      expect(result.envelope.report.reviewProvider.production).toBe(false);
      const written = JSON.parse(readFileSync(result.outputFile, 'utf8'));
      expect(written.report.reportId).toBe(result.envelope.report.reportId);
      expect(readFileSync(join(directory, 'dispatch.jsonl'), 'utf8')).toContain(
        'insights-promotion-review-dispatch',
      );
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  }, 30_000);

  test('refuses real-approval without build packages before reading Git', async () => {
    const directory = mkdtempSync(join(tmpdir(), 'promotion-report-producer-'));
    try {
      const raw = baseConfig(
        { path: directory } as FixtureRepo,
        { base: 'a'.repeat(40), candidate: 'b'.repeat(40) },
        directory,
        { intendedUse: 'real-approval' },
      );
      await expect(producePromotionReport(raw)).rejects.toThrow(
        'real-approval requires build packages',
      );
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });

  test('refuses real-approval with a non-OMP review config', async () => {
    const directory = mkdtempSync(join(tmpdir(), 'promotion-report-producer-'));
    try {
      const raw = baseConfig(
        { path: directory } as FixtureRepo,
        { base: 'a'.repeat(40), candidate: 'b'.repeat(40) },
        directory,
        {
          intendedUse: 'real-approval',
          build: {
            packageDirectory: join(directory, 'builds'),
            enrollmentFile: join(directory, 'enrollment.json'),
          },
          review: {
            configPath: join(directory, 'review-config.json'),
            provider: 'attended-broker',
            adapterVersion: 'fixture-review-engine-v1',
            adapterDigest: sha256Hex('fixture-review-engine'),
            limits: {
              maxRequests: 8,
              maxToolCalls: 0,
              maxOutputTokens: 1000,
              wallTimeMs: 30_000,
            },
            linuxHandoffConfigPath: join(directory, 'handoff.json'),
          },
        },
      );
      await expect(
        producePromotionReport(raw, {
          loadReviewConfig: () =>
            ({ provider: { kind: 'fake' } }) as ReviewConfig,
        }),
      ).rejects.toThrow('real-approval requires an OMP review provider');
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });

  test('rejects a symlinked protected input', () => {
    const directory = mkdtempSync(join(tmpdir(), 'promotion-report-producer-'));
    try {
      const real = temporaryFile(directory, 'real', '{}');
      const link = join(directory, 'link');
      symlinkSync(real, link);
      expect(() => readPromotionReportInput(link, 1024)).toThrow(
        'owner-only single-link',
      );
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });
});
