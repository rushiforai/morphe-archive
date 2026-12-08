import { afterEach, describe, expect, test } from 'bun:test';
import { generateKeyPairSync, sign } from 'node:crypto';
import {
  chmodSync,
  cpSync,
  mkdtempSync,
  readFileSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { join } from 'node:path';
import { tmpdir } from 'node:os';
import {
  assertPromotionReportMatchesDerivedInputs,
  createGitPromotionProducerResolver,
  createPromotionReviewDispatchLog,
  materializedDatasetComponents,
  createPromotionValidatorAdapter,
  derivePromotionCandidateInputs,
  derivePromotionCurrentState,
  PROMOTION_VALIDATOR_VERSION,
  PROMOTION_BUILD_ATTESTATION_DOMAIN,
  verifyPromotionBuildArtifacts,
  PromotionInputsError,
} from './promotion-inputs';
import type { PromotionInputDerivationOptions } from './promotion-inputs';
import { deriveTargetBindings } from './binding';
import { canonicalJson } from './canonical';
import { loadDataset } from './dataset';
import { FixtureRepo } from './git-fixtures';
import { parseMetadata } from './inventory';
import {
  PROMOTION_REPORT_SCHEMA_VERSION,
  buildPromotionReport,
  promotionRelevantInputFingerprint,
} from '../../tools/insights-review/src/promotion-report';
import { sha256Hex } from '../../tools/insights-review/src/paths';
import { producePromotionReportEnvelope } from '../../tools/insights-review/src/promotion-producer';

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
const SHARED_SOURCE_PATH = 'patches/src/main/kotlin/shared/Common.kt';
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

function seed(repo: FixtureRepo, version = '1.2.3'): void {
  const metadata = canonicalJson({ version, patches: [] });
  const bundle = canonicalJson({ version });
  repo.write(METADATA_PATH, metadata);
  repo.write(BUNDLE_PATH, bundle);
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
  repo.write(SHARED_SOURCE_PATH, 'object Common\n');
}

function options(
  repo: FixtureRepo,
  overrides: Partial<PromotionInputDerivationOptions> = {},
): PromotionInputDerivationOptions {
  return {
    repositoryRoot: repo.path,
    controlledTestOnlyGitBuild: true,
    target: { ...TARGET },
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
    expectedCandidateRevision: repo
      .git(['rev-parse', 'refs/heads/dev'])
      .toString('utf8')
      .trim(),
    expectedBaseRevision: repo
      .git(['rev-parse', 'refs/heads/main'])
      .toString('utf8')
      .trim(),
    ...overrides,
  };
}

function devCandidate(repo: FixtureRepo): { base: string; candidate: string } {
  const base = repo.commit('base');
  repo.branch('dev');
  repo.checkout('dev');
  repo.write(RESEARCH_PATH, '# Methodology\n\nFixture research delta.\n');
  repo.write(SOURCE_PATH, 'class App { /* candidate */ }\n');
  const candidate = repo.commit('candidate');
  return { base, candidate };
}

function inputError(run: () => unknown): PromotionInputsError {
  try {
    run();
  } catch (error) {
    expect(error).toBeInstanceOf(PromotionInputsError);
    return error as PromotionInputsError;
  }
  throw new Error('expected promotion input derivation to fail closed');
}

describe('authenticated promotion build artifacts', () => {
  test('binds the candidate, enrolled target and exact generated output bytes', () => {
    const { privateKey, publicKey } = generateKeyPairSync('ed25519');
    const metadataBytes = Buffer.from(
      canonicalJson({ version: '1.2.3', patches: [] }),
    );
    const bundleBytes = Buffer.from([0x50, 0x4b, 0x03, 0x04, 1, 2, 3]);
    const targetBindingBytes = Buffer.from(
      canonicalJson({
        ...TARGET,
        metadataVersion: '1.2.3',
        metadataSha256: sha256Hex(metadataBytes),
      }),
    );
    const statement = {
      schemaVersion: 1 as const,
      target: TARGET,
      candidateRevision: 'a'.repeat(40),
      bundle: {
        path: 'build/patches.mpp',
        version: '1.2.3',
        sha256: sha256Hex(bundleBytes),
      },
      metadata: { path: METADATA_PATH, sha256: sha256Hex(metadataBytes) },
      targetBinding: {
        path: BINDING_PATH,
        sha256: sha256Hex(targetBindingBytes),
      },
    };
    const signatureBase64 = sign(
      null,
      Buffer.from(
        PROMOTION_BUILD_ATTESTATION_DOMAIN + canonicalJson(statement),
      ),
      privateKey,
    ).toString('base64');
    const input = {
      enrollment: {
        target: TARGET,
        publicKeyPem: publicKey
          .export({ type: 'spki', format: 'pem' })
          .toString(),
      },
      expectedTarget: TARGET,
      expectedCandidateRevision: statement.candidateRevision,
      statement,
      signatureBase64,
      bundleBytes,
      metadataBytes,
      targetBindingBytes,
    };
    expect(verifyPromotionBuildArtifacts(input)).toEqual(statement);
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        bundleBytes: Buffer.from('tampered'),
      }),
    ).toThrow();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        metadataBytes: Buffer.from('{}'),
      }),
    ).toThrow();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        targetBindingBytes: Buffer.from('{}'),
      }),
    ).toThrow();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        expectedCandidateRevision: 'b'.repeat(40),
      }),
    ).toThrow();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        enrollment: {
          ...input.enrollment,
          target: { ...TARGET, channel: 'dev' },
        },
      }),
    ).toThrow();
    const otherKey = generateKeyPairSync('ed25519')
      .publicKey.export({ type: 'spki', format: 'pem' })
      .toString();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        enrollment: { ...input.enrollment, publicKeyPem: otherKey },
      }),
    ).toThrow();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        statement: {
          ...statement,
          bundle: { ...statement.bundle, path: '../escape.mpp' },
        },
      }),
    ).toThrow();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        statement: {
          ...statement,
          bundle: { ...statement.bundle, version: '2.0.0' },
        },
      }),
    ).toThrow();
    const descriptor = Buffer.from(canonicalJson({ version: '1.2.3' }));
    const descriptorStatement = {
      ...statement,
      bundle: { ...statement.bundle, sha256: sha256Hex(descriptor) },
    };
    const descriptorSignature = sign(
      null,
      Buffer.from(
        PROMOTION_BUILD_ATTESTATION_DOMAIN + canonicalJson(descriptorStatement),
      ),
      privateKey,
    ).toString('base64');
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        statement: descriptorStatement,
        signatureBase64: descriptorSignature,
        bundleBytes: descriptor,
      }),
    ).toThrow(/ZIP local-file header/);
    const wrongBinding = Buffer.from(
      canonicalJson({
        ...TARGET,
        channel: 'dev',
        metadataVersion: '1.2.3',
        metadataSha256: sha256Hex(metadataBytes),
      }),
    );
    const wrongBindingStatement = {
      ...statement,
      targetBinding: {
        ...statement.targetBinding,
        sha256: sha256Hex(wrongBinding),
      },
    };
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        statement: wrongBindingStatement,
        signatureBase64: sign(
          null,
          Buffer.from(
            PROMOTION_BUILD_ATTESTATION_DOMAIN +
              canonicalJson(wrongBindingStatement),
          ),
          privateKey,
        ).toString('base64'),
        targetBindingBytes: wrongBinding,
      }),
    ).toThrow(/target binding/);
  });

  test('uses signed generated bytes rather than Git descriptor bytes throughout validation', async () => {
    const repo = fixture('promotion-attested-build');
    seed(repo);
    const { base, candidate } = devCandidate(repo);
    const metadataBytes = Buffer.from(
      repo.git(['show', `${candidate}:${METADATA_PATH}`]),
    );
    const {
      repository: _repository,
      candidateBranch: _candidateBranch,
      baseBranch: _baseBranch,
      ...rawBinding
    } = JSON.parse(
      repo.git(['show', `${candidate}:${BINDING_PATH}`]).toString('utf8'),
    );
    const targetBindingBytes = Buffer.from(canonicalJson(rawBinding));
    const bundleBytes = Buffer.from([0x50, 0x4b, 0x03, 0x04, 1, 2, 3]);
    const { privateKey, publicKey } = generateKeyPairSync('ed25519');
    const statement = {
      schemaVersion: 1 as const,
      target: TARGET,
      candidateRevision: candidate,
      bundle: {
        path: 'build/patches.mpp',
        version: '1.2.3',
        sha256: sha256Hex(bundleBytes),
      },
      metadata: { path: METADATA_PATH, sha256: sha256Hex(metadataBytes) },
      targetBinding: {
        path: BINDING_PATH,
        sha256: sha256Hex(targetBindingBytes),
      },
    };
    const buildArtifacts = {
      enrollment: {
        target: TARGET,
        publicKeyPem: publicKey
          .export({ type: 'spki', format: 'pem' })
          .toString(),
      },
      statement,
      signatureBase64: sign(
        null,
        Buffer.from(
          PROMOTION_BUILD_ATTESTATION_DOMAIN + canonicalJson(statement),
        ),
        privateKey,
      ).toString('base64'),
      bundleBytes,
      metadataBytes,
      targetBindingBytes,
    };
    const derivation = options(repo, {
      controlledTestOnlyGitBuild: false,
      bundlePath: statement.bundle.path,
      buildArtifacts,
    });
    const derived = derivePromotionCandidateInputs(derivation);
    expect(derived.buildOrigin).toBe('attested');
    expect(derived.bundle.sha256).toBe(sha256Hex(bundleBytes));
    expect(derived.bundle.sha256).not.toBe(
      sha256Hex(repo.git(['show', `${candidate}:${BUNDLE_PATH}`])),
    );
    const resolver = createGitPromotionProducerResolver(
      repo.path,
      REPOSITORY,
      buildArtifacts,
    );
    const adapter = createPromotionValidatorAdapter({
      repositoryRoot: repo.path,
      validatorSourcePaths: [join(import.meta.dir, 'promotion-inputs.ts')],
      buildArtifacts,
    });
    const baseStatement = { ...statement, candidateRevision: base };
    const baseArtifacts = {
      ...buildArtifacts,
      statement: baseStatement,
      signatureBase64: sign(
        null,
        Buffer.from(
          PROMOTION_BUILD_ATTESTATION_DOMAIN + canonicalJson(baseStatement),
        ),
        privateKey,
      ).toString('base64'),
      bundleBytes: Buffer.from(bundleBytes),
      metadataBytes: Buffer.from(metadataBytes),
      targetBindingBytes: Buffer.from(targetBindingBytes),
    };
    const baseBuild = {
      artifacts: baseArtifacts,
      expectedTarget: TARGET,
      expectedBaseRevision: base,
    };
    const withBase = createGitPromotionProducerResolver(
      repo.path,
      REPOSITORY,
      buildArtifacts,
      baseBuild,
    );
    const returned = await withBase.readBaseBuildArtifacts!();
    expect(
      verifyPromotionBuildArtifacts({
        ...returned,
        expectedTarget: TARGET,
        expectedCandidateRevision: base,
      }),
    ).toEqual(baseStatement);
    expect(() =>
      createGitPromotionProducerResolver(
        repo.path,
        REPOSITORY,
        buildArtifacts,
        {
          ...baseBuild,
          artifacts: buildArtifacts,
        },
      ),
    ).toThrow(/revision/);
    expect(() =>
      createGitPromotionProducerResolver(
        repo.path,
        REPOSITORY,
        buildArtifacts,
        {
          ...baseBuild,
          expectedTarget: { ...TARGET, channel: 'dev' },
        },
      ),
    ).toThrow();
    expect(() =>
      createGitPromotionProducerResolver(
        repo.path,
        REPOSITORY,
        buildArtifacts,
        {
          ...baseBuild,
          expectedBaseRevision: candidate,
        },
      ),
    ).toThrow(/base branch/);
    returned.metadataBytes[0] = 0;
    baseArtifacts.metadataBytes[0] = 0;
    expect((await withBase.readBaseBuildArtifacts!()).metadataBytes).toEqual(
      Uint8Array.from(metadataBytes),
    );
    expect(() =>
      createGitPromotionProducerResolver(
        repo.path,
        REPOSITORY,
        buildArtifacts,
        baseBuild,
      ),
    ).toThrow(/bytes/);

    const reportSigner = generateKeyPairSync('ed25519');
    const now = Date.parse('2026-12-03T12:00:00.000Z');
    const producer = {
      target: TARGET,
      resolver: withBase,
      candidateInputs: derived.inputs,
      metadataPath: derived.metadata.path,
      bundle: derived.bundle,
      targetBinding: derived.targetBinding,
      sourceClosure: derived.sourceClosure,
      validator: adapter,
      reviewEngine: {
        version: 'not-invoked',
        digest: sha256Hex('not-invoked'),
        review: () => {
          throw new Error('review must not run without coverage');
        },
      },
      signer: {
        signerId: 'report-signer',
        privateKeyPem: reportSigner.privateKey
          .export({ type: 'pkcs8', format: 'pem' })
          .toString(),
      },
      clock: { nowMs: () => now },
      createdAtIso: '2026-12-03T00:00:00.000Z',
      expiresAtIso: '2026-12-04T00:00:00.000Z',
      intendedUse: 'real-approval' as const,
    };
    await expect(
      producePromotionReportEnvelope(producer),
    ).rejects.toMatchObject({
      code: 'COVERAGE_INCOMPLETE',
    });
    await expect(
      producePromotionReportEnvelope({ ...producer, resolver }),
    ).rejects.toMatchObject({ code: 'BUILD_IDENTITY_UNAVAILABLE' });
    bundleBytes[4] = 99;
    expect(resolver.readBlob(candidate, statement.bundle.path)).toEqual(
      derived.bundleFile.bytes,
    );
    expect(resolver.readBlob(derived.baseRevision, SOURCE_PATH)).toEqual(
      Buffer.from('class App\n'),
    );
    expect(() =>
      resolver.readBlob(derived.baseRevision, METADATA_PATH),
    ).toThrow();
    expect(
      adapter.validate({
        target: derived.target,
        candidateRevision: derived.candidateRevision,
        baseRevision: derived.baseRevision,
        relevantInputs: derived.inputs,
        metadata: derived.metadataFile,
        bundle: derived.bundleFile,
        targetBinding: derived.targetBindingFile,
      }).status,
    ).toBe('passed');
    expect(() => derivePromotionCandidateInputs(derivation)).toThrow(
      /attestation/,
    );
    expect(() =>
      resolver.readBlob('f'.repeat(40), statement.bundle.path),
    ).toThrow();
  });

  test('requires a verified build outside explicitly controlled Git fixtures', () => {
    const repo = fixture('promotion-missing-attestation');
    seed(repo);
    devCandidate(repo);
    expect(() =>
      derivePromotionCandidateInputs(
        options(repo, {
          controlledTestOnlyGitBuild: false,
        }),
      ),
    ).toThrow(/authenticated build artifacts/);
  });
});

describe('merge-group candidate derivation and production', () => {
  test('pins synthetic bytes and refuses moved refs, wrong builds and real approval', async () => {
    const repo = fixture('promotion-merge-group');
    seed(repo);
    const { base, candidate: source } = devCandidate(repo);
    repo.write(SOURCE_PATH, 'class SyntheticCandidate\n');
    const candidate = repo.commit('synthetic merge');
    const queueRef = 'refs/heads/gh-readonly-queue/main/pr-1-fixture/nested';
    repo.git(['update-ref', queueRef, candidate]);
    repo.git(['update-ref', 'refs/heads/dev', source]);
    const metadataBytes = repo.git(['show', `${candidate}:${METADATA_PATH}`]);
    const {
      repository: _repository,
      candidateBranch: _candidateBranch,
      baseBranch: _baseBranch,
      ...binding
    } = JSON.parse(
      repo.git(['show', `${candidate}:${BINDING_PATH}`]).toString(),
    );
    const targetBindingBytes = Buffer.from(canonicalJson(binding));
    const bundleBytes = Buffer.from([0x50, 0x4b, 0x03, 0x04, 1, 2, 3]);
    const authority = generateKeyPairSync('ed25519');
    const statement = {
      schemaVersion: 1 as const,
      target: TARGET,
      candidateRevision: candidate,
      bundle: {
        path: 'build/patches.mpp',
        version: '1.2.3',
        sha256: sha256Hex(bundleBytes),
      },
      metadata: { path: METADATA_PATH, sha256: sha256Hex(metadataBytes) },
      targetBinding: {
        path: BINDING_PATH,
        sha256: sha256Hex(targetBindingBytes),
      },
    };
    const buildArtifacts = {
      enrollment: {
        target: TARGET,
        publicKeyPem: authority.publicKey
          .export({ type: 'spki', format: 'pem' })
          .toString(),
      },
      statement,
      signatureBase64: sign(
        null,
        Buffer.from(
          PROMOTION_BUILD_ATTESTATION_DOMAIN + canonicalJson(statement),
        ),
        authority.privateKey,
      ).toString('base64'),
      bundleBytes,
      metadataBytes,
      targetBindingBytes,
    };
    const queueContext = {
      kind: 'merge-group' as const,
      queueRef,
      candidateRevision: candidate,
      baseRevision: base,
      sourceRevision: source,
    };
    const derivation = options(repo, {
      queueContext,
      expectedCandidateRevision: candidate,
      expectedBaseRevision: base,
      bundlePath: statement.bundle.path,
      buildArtifacts,
    });
    const derived = derivePromotionCandidateInputs(derivation);
    expect(derived.candidateRevision).toBe(candidate);
    expect(
      derived.inputs.find((input) => input.path === SOURCE_PATH)?.sha256,
    ).toBe(sha256Hex('class SyntheticCandidate\n'));
    expect(() =>
      derivePromotionCandidateInputs({
        ...derivation,
        queueContext: { ...queueContext, sourceRevision: candidate },
      }),
    ).toThrow(/moved/);
    expect(() =>
      derivePromotionCandidateInputs({
        ...derivation,
        queueContext: { ...queueContext, queueRef: 'refs/heads/dev' },
      }),
    ).toThrow(/queue ref/);
    expect(() =>
      derivePromotionCandidateInputs({
        ...derivation,
        buildArtifacts: undefined,
      }),
    ).toThrow(/authenticated build/);
    const sourceStatement = { ...statement, candidateRevision: source };
    expect(() =>
      derivePromotionCandidateInputs({
        ...derivation,
        buildArtifacts: {
          ...buildArtifacts,
          statement: sourceStatement,
          signatureBase64: sign(
            null,
            Buffer.from(
              PROMOTION_BUILD_ATTESTATION_DOMAIN +
                canonicalJson(sourceStatement),
            ),
            authority.privateKey,
          ).toString('base64'),
        },
      }),
    ).toThrow();

    const resolver = createGitPromotionProducerResolver(
      repo.path,
      REPOSITORY,
      buildArtifacts,
    );
    const signer = generateKeyPairSync('ed25519');
    const validatorDigest = sha256Hex('queue-validator');
    const producer = {
      target: TARGET,
      queueContext,
      resolver,
      candidateInputs: derived.inputs,
      metadataPath: derived.metadata.path,
      bundle: derived.bundle,
      targetBinding: derived.targetBinding,
      sourceClosure: derived.sourceClosure,
      validator: {
        version: 'fixture',
        digest: validatorDigest,
        validate: () => ({
          status: 'passed' as const,
          validatorVersion: 'fixture',
          validatorDigest,
          resultDigest: sha256Hex('queue-validation'),
        }),
      },
      reviewEngine: {
        version: 'fixture',
        digest: sha256Hex('queue-engine'),
        review: () => ({
          provider: {
            kind: 'fake' as const,
            production: false,
            identityDigest: sha256Hex('fake'),
          },
          evidenceDigest: sha256Hex('queue-evidence'),
          research: {
            status: 'completed' as const,
            agent: 'fake',
            result: 'Fixture',
            verdictRefs: [],
          },
        }),
      },
      signer: {
        signerId: 'fixture',
        privateKeyPem: signer.privateKey
          .export({ type: 'pkcs8', format: 'pem' })
          .toString(),
      },
      clock: { nowMs: () => Date.parse('2026-12-03T12:00:00.000Z') },
      createdAtIso: '2026-12-03T00:00:00.000Z',
      expiresAtIso: '2026-12-04T00:00:00.000Z',
      intendedUse: 'controlled-test' as const,
    };
    const envelope = await producePromotionReportEnvelope(producer);
    expect(envelope.report.candidateRevision).toBe(candidate);
    assertPromotionReportMatchesDerivedInputs(envelope.report, derived);
    await expect(
      producePromotionReportEnvelope({
        ...producer,
        intendedUse: 'real-approval',
      }),
    ).rejects.toMatchObject({ code: 'QUEUE_MEMBERSHIP_UNVERIFIED' });
    await expect(
      producePromotionReportEnvelope({
        ...producer,
        resolver: { ...resolver, isAncestor: () => false },
      }),
    ).rejects.toMatchObject({ code: 'REF_INVALID' });
    await expect(
      producePromotionReportEnvelope({
        ...producer,
        resolver: { ...resolver, readBuildArtifacts: undefined },
      }),
    ).rejects.toMatchObject({ code: 'BUILD_IDENTITY_UNAVAILABLE' });
    for (const movedRef of [queueRef, 'main', 'dev']) {
      let resolutions = 0;
      const movingResolver = {
        ...resolver,
        resolveBranch(ref: string) {
          const value = resolver.resolveBranch(ref);
          return ref === movedRef && ++resolutions === 2
            ? 'f'.repeat(40)
            : value;
        },
      };
      await expect(
        producePromotionReportEnvelope({
          ...producer,
          resolver: movingResolver,
        }),
      ).rejects.toMatchObject({ code: 'REF_MOVED' });
    }
  });
});

const DELETED_SOURCE_PATH = 'patches/src/main/kotlin/shared/DeletedFixture.kt';

describe('deleted promotion inputs', () => {
  test('binds a deleted source to the base bytes and candidate absence', () => {
    const repo = fixture('promotion-deleted-source');
    seed(repo);
    repo.write(DELETED_SOURCE_PATH, 'object DeletedFixture\n');
    const base = repo.commit('base with deletable source');
    repo.branch('dev');
    repo.checkout('dev');
    repo.write(SOURCE_PATH, 'class App { /* candidate */ }\n');
    repo.remove(DELETED_SOURCE_PATH);
    const candidate = repo.commit('delete source');

    const derived = derivePromotionCandidateInputs(
      options(repo, {
        expectedBaseRevision: base,
        expectedCandidateRevision: candidate,
      }),
    );
    expect(derived.removedInputs).toEqual([
      {
        path: DELETED_SOURCE_PATH,
        kind: 'source',
        sha256: sha256Hex('object DeletedFixture\n'),
        deleted: true,
      },
    ]);
    expect(
      derived.inputs.some((entry) => entry.path === DELETED_SOURCE_PATH),
    ).toBe(false);
    expect(derived.changedPaths).toContainEqual({
      path: DELETED_SOURCE_PATH,
      change: 'deleted',
    });
  });
});

describe('trusted promotion candidate inputs', () => {
  test('pins every fixed, source, research and policy lookup at exact refs', () => {
    const repo = fixture('promotion-inputs');
    seed(repo);
    const { base, candidate } = devCandidate(repo);

    const result = derivePromotionCandidateInputs(options(repo));
    expect(result.candidateRevision).toBe(candidate);
    expect(result.baseRevision).toBe(base);
    expect(result.target).toEqual(TARGET);
    expect(result.metadata.version).toBe('1.2.3');
    expect(result.bundle).toEqual({
      path: BUNDLE_PATH,
      version: '1.2.3',
      sha256: sha256Hex(
        repo.git(['show', `${candidate}:${BUNDLE_PATH}`]).toString(),
      ),
    });
    expect(result.targetBindings.kind).toBe('insights-target-bindings');
    expect(result.targetBindings.channel).toBe(TARGET.channel);
    expect(result.targetBindings.metadataSha256).toBe(result.metadata.sha256);
    expect(result.targetBindings.targets).toEqual([]);
    expect(result.sourceClosure.paths).toEqual([
      SOURCE_PATH,
      SHARED_SOURCE_PATH,
    ]);

    const byPath = new Map(result.inputs.map((entry) => [entry.path, entry]));
    expect(byPath.get(METADATA_PATH)?.kind).toBe('compiled-metadata');
    expect(byPath.get(BUNDLE_PATH)?.kind).toBe('bundle');
    expect(byPath.get(BINDING_PATH)?.kind).toBe('artifact-evidence');
    expect(byPath.get(PROMPT_PATH)?.kind).toBe('prompt');
    expect(byPath.get(SCHEMA_PATH)?.kind).toBe('schema');
    expect(byPath.get(MODEL_PATH)?.kind).toBe('model-config');
    expect(byPath.get(POLICY_PATH)?.kind).toBe('policy');
    expect(byPath.get('insights/registry/providers.json')?.kind).toBe(
      'registry',
    );
    expect(byPath.get(SOURCE_PATH)?.kind).toBe('source');
    expect(byPath.get(SHARED_SOURCE_PATH)?.kind).toBe('source');
    expect(byPath.get(RESEARCH_PATH)?.kind).toBe('research-delta');
    expect(result.relevantChangedPaths).toEqual(
      [RESEARCH_PATH, SOURCE_PATH].sort(),
    );
    for (const input of result.inputs)
      expect(input.sha256).toMatch(/^[0-9a-f]{64}$/);
    expect(promotionRelevantInputFingerprint(result.inputs)).toMatch(
      /^[0-9a-f]{64}$/,
    );
    const sourceInputs = result.inputs.filter(
      (entry) => entry.kind === 'source',
    );
    const expectedSourceFingerprint = sha256Hex(
      canonicalJson({
        schemaVersion: PROMOTION_REPORT_SCHEMA_VERSION,
        kind: 'insights-promotion-relevant-inputs',
        inputs: sourceInputs,
      }),
    );
    expect(result.sourceClosure).toEqual({
      paths: [SOURCE_PATH, SHARED_SOURCE_PATH],
      fingerprint: expectedSourceFingerprint,
      provenance: 'trusted-read-only-resolver',
      completeness: 'unverified',
    });
  });

  test('rejects a changed source file outside the declared closure', () => {
    const repo = fixture('promotion-inputs-source-gap');
    seed(repo);
    devCandidate(repo);
    repo.write('patches/src/main/kotlin/other/Uncovered.kt', 'class Other\n');
    repo.commit('uncovered source');

    const error = inputError(() =>
      derivePromotionCandidateInputs(options(repo)),
    );
    expect(error.code).toBe('SOURCE_COVERAGE_INCOMPLETE');
  });

  test('rejects absent compiled metadata instead of treating it as empty', () => {
    const repo = fixture('promotion-inputs-missing-metadata');
    seed(repo);
    devCandidate(repo);
    const error = inputError(() =>
      derivePromotionCandidateInputs(
        options(repo, { metadataPath: 'missing-metadata.json' }),
      ),
    );
    expect(error.code).toBe('MISSING_REQUIRED_INPUT');
  });

  test('rejects a target binding that is stale for the fresh metadata', () => {
    const repo = fixture('promotion-inputs-stale-binding');
    seed(repo);
    devCandidate(repo);
    const binding = JSON.parse(
      readFileSync(join(repo.path, BINDING_PATH), 'utf8'),
    );
    binding.metadataSha256 = 'f'.repeat(64);
    repo.write(BINDING_PATH, canonicalJson(binding));
    repo.commit('stale target binding');

    const error = inputError(() =>
      derivePromotionCandidateInputs(options(repo)),
    );
    expect(error.code).toBe('TARGET_BINDING_MISMATCH');
  });

  test('rejects target bindings whose targets differ from the derived report', () => {
    const repo = fixture('promotion-inputs-different-targets');
    seed(repo);
    devCandidate(repo);
    const binding = JSON.parse(
      readFileSync(join(repo.path, BINDING_PATH), 'utf8'),
    );
    binding.targets = [{ packageName: 'com.example.other', version: '9.9' }];
    repo.write(BINDING_PATH, canonicalJson(binding));
    repo.commit('different target binding');

    const error = inputError(() =>
      derivePromotionCandidateInputs(options(repo)),
    );
    expect(error.code).toBe('TARGET_BINDING_MISMATCH');
  });

  test('requires both trusted revision pins', () => {
    const repo = fixture('promotion-inputs-missing-pin');
    seed(repo);
    devCandidate(repo);
    const error = inputError(() =>
      derivePromotionCandidateInputs(
        options(repo, {
          expectedCandidateRevision: undefined as unknown as string,
        }),
      ),
    );
    expect(error.code).toBe('REF_INVALID');
  });

  test('rejects a pin that does not match the resolved branch head', () => {
    const repo = fixture('promotion-inputs-moved-pin');
    seed(repo);
    devCandidate(repo);
    const error = inputError(() =>
      derivePromotionCandidateInputs(
        options(repo, { expectedCandidateRevision: 'f'.repeat(40) }),
      ),
    );
    expect(error.code).toBe('REF_MOVED');
  });

  test('rejects changed patch resources outside the closure', () => {
    const repo = fixture('promotion-inputs-resource-gap');
    seed(repo);
    devCandidate(repo);
    repo.write(
      'patches/src/main/resources/res/values/strings.xml',
      '<resources/>\n',
    );
    repo.commit('resource change');

    const error = inputError(() =>
      derivePromotionCandidateInputs(options(repo)),
    );
    expect(error.code).toBe('SOURCE_COVERAGE_INCOMPLETE');
  });

  test('rejects changed root settings outside the closure', () => {
    const repo = fixture('promotion-inputs-settings-gap');
    seed(repo);
    devCandidate(repo);
    repo.write('settings.gradle.kts', 'rootProject.name = "fixture"\n');
    repo.commit('settings change');

    const error = inputError(() =>
      derivePromotionCandidateInputs(options(repo)),
    );
    expect(error.code).toBe('SOURCE_COVERAGE_INCOMPLETE');
  });

  test.each([
    'package.json',
    'bun.lock',
    'bunfig.toml',
    '.npmrc',
    'tsconfig.json',
  ])(
    'rejects changed runtime dependency input %s outside the closure',
    (file) => {
      const repo = fixture('promotion-inputs-runtime-gap');
      seed(repo);
      devCandidate(repo);
      repo.write(file, 'changed dependency input\n');
      repo.commit('runtime dependency change');

      const error = inputError(() =>
        derivePromotionCandidateInputs(options(repo)),
      );
      expect(error.code).toBe('SOURCE_COVERAGE_INCOMPLETE');
    },
  );

  test('rejects changed promotion machinery outside the closure', () => {
    const repo = fixture('promotion-inputs-verifier-gap');
    seed(repo);
    devCandidate(repo);
    repo.write(
      'scripts/insights/validate.ts',
      'export const changed = true;\n',
    );
    repo.commit('verifier change');

    const error = inputError(() =>
      derivePromotionCandidateInputs(options(repo)),
    );
    expect(error.code).toBe('SOURCE_COVERAGE_INCOMPLETE');
  });

  test('rejects a candidate that does not descend from the base', () => {
    const repo = fixture('promotion-inputs-ancestry');
    seed(repo);
    repo.commit('base');
    repo.git(['checkout', '--quiet', '--orphan', 'dev']);
    repo.write('unrelated.txt', 'unrelated\n');
    repo.commit('unrelated candidate');

    const error = inputError(() =>
      derivePromotionCandidateInputs(options(repo)),
    );
    expect(error.code).toBe('NOT_ANCESTOR');
  });

  test('Git resolver bounds immutable reads and preserves missing and addition proofs', () => {
    const repo = fixture('promotion-bounded-resolver');
    seed(repo);
    const { base, candidate } = devCandidate(repo);
    const resolver = createGitPromotionProducerResolver(repo.path, REPOSITORY);
    const candidateBytes = Buffer.from('class App { /* candidate */ }\n');
    expect(
      resolver.readBlobBounded!(candidate, SOURCE_PATH, candidateBytes.length),
    ).toEqual(candidateBytes);
    expect(() =>
      resolver.readBlobBounded!(
        candidate,
        SOURCE_PATH,
        candidateBytes.length - 1,
      ),
    ).toThrow(/exceeds byte limit/);
    expect(() =>
      resolver.readBlobBounded!(candidate, 'patches/missing.kt', 100),
    ).toThrow(/missing object/);
    expect(resolver.isAdded!(base, candidate, SOURCE_PATH)).toBe(false);
    expect(resolver.readBlob(candidate, SOURCE_PATH)).toEqual(candidateBytes);
  });

  test('derivation accepts exact paired byte limit and rejects larger base evidence', () => {
    const candidateText = 'class App { /* candidate */ }\n';
    for (const extra of [0, 1]) {
      const repo = fixture(`promotion-evidence-limit-${extra}`);
      seed(repo);
      repo.write(
        SOURCE_PATH,
        'a'.repeat(2 * 1024 * 1024 - Buffer.byteLength(candidateText) + extra),
      );
      devCandidate(repo);
      const derive = () =>
        derivePromotionCandidateInputs(
          options(repo, { reviewEvidencePaths: [SOURCE_PATH] }),
        );
      if (extra === 0)
        expect(derive().reviewEvidence[0]!.base.status).toBe('present');
      else expect(derive).toThrow(/exceeds byte limit/);
    }
  });

  test('rejects oversized selected source before attempting source closure', () => {
    const repo = fixture('promotion-source-preflight');
    seed(repo);
    devCandidate(repo);
    const added = 'patches/src/main/kotlin/shared/Oversized.kt';
    repo.write(added, 'x'.repeat(2 * 1024 * 1024 + 1));
    repo.commit('add oversized source');
    const error = inputError(() =>
      derivePromotionCandidateInputs(
        options(repo, {
          source: {
            requiredPaths: ['patches/missing.kt'],
            sharedDirectories: ['patches/src/main/kotlin/shared'],
          },
          reviewEvidencePaths: [added],
        }),
      ),
    );
    expect(error.code).toBe('MISSING_REQUIRED_INPUT');
    expect(error.message).toMatch(/review evidence.*exceeds byte limit/);
  });

  test('rejects oversized selected dataset evidence before dataset loading', () => {
    const repo = fixture('promotion-dataset-preflight');
    seed(repo);
    devCandidate(repo);
    const added = 'insights/apps/oversized.json';
    repo.write(added, 'x'.repeat(2 * 1024 * 1024 + 1));
    repo.write('insights/registry/implementations.json', 'invalid JSON');
    repo.commit('add oversized dataset evidence');
    const error = inputError(() =>
      derivePromotionCandidateInputs(
        options(repo, { reviewEvidencePaths: [added] }),
      ),
    );
    expect(error.code).toBe('MISSING_REQUIRED_INPUT');
    expect(error.message).toMatch(/review evidence.*exceeds byte limit/);
  });

  test('derives explicit source and dataset pairs from immutable revisions', () => {
    const repo = fixture('promotion-review-evidence');
    seed(repo);
    const { base, candidate } = devCandidate(repo);
    const registry = 'insights/registry/providers.json';
    repo.write(SOURCE_PATH, 'uncommitted replacement');
    const derived = derivePromotionCandidateInputs(
      options(repo, { reviewEvidencePaths: [SOURCE_PATH, registry] }),
    );
    expect(derived.reviewEvidence).toEqual([
      {
        path: SOURCE_PATH,
        baseRevision: base,
        base: { status: 'present', sha256: sha256Hex('class App\n') },
        candidateRevision: candidate,
        candidateSha256: sha256Hex('class App { /* candidate */ }\n'),
      },
      {
        path: registry,
        baseRevision: base,
        base: {
          status: 'present',
          sha256: sha256Hex(repo.git(['show', `${base}:${registry}`])),
        },
        candidateRevision: candidate,
        candidateSha256: sha256Hex(
          repo.git(['show', `${candidate}:${registry}`]),
        ),
      },
    ]);
  });
  test.each(['insights', 'research-data', 'prompts/research-data'])(
    'delivers paired evidence and independently verifies the %s dataset root',
    async (datasetPath) => {
      const repo = fixture('promotion-review-evidence-producer');
      seed(repo);
      if (datasetPath !== 'insights')
        cpSync(join(repo.path, 'insights'), join(repo.path, datasetPath), {
          recursive: true,
        });
      const { base } = devCandidate(repo);
      const addedSource = 'patches/src/main/kotlin/shared/New.kt';
      repo.write(addedSource, 'class New\n');
      const candidate = repo.commit('add source');
      const registry = `${datasetPath}/registry/providers.json`;
      const derived = derivePromotionCandidateInputs(
        options(repo, {
          datasetPath,
          policyPath: `${datasetPath}/policy/enforcement.json`,
          reviewEvidencePaths: [SOURCE_PATH, registry, addedSource],
        }),
      );
      const keys = generateKeyPairSync('ed25519');
      const validatorDigest = sha256Hex('fixture-validator');
      let reviewed = false;
      const envelope = await producePromotionReportEnvelope({
        target: derived.target,
        resolver: createGitPromotionProducerResolver(repo.path, REPOSITORY),
        candidateInputs: derived.inputs,
        datasetPath,
        reviewEvidence: derived.reviewEvidence,
        metadataPath: derived.metadata.path,
        bundle: derived.bundle,
        targetBinding: derived.targetBinding,
        sourceClosure: derived.sourceClosure,
        validator: {
          version: 'fixture',
          digest: validatorDigest,
          validate: () => ({
            status: 'passed',
            validatorVersion: 'fixture',
            validatorDigest,
            resultDigest: sha256Hex('fixture-result'),
          }),
        },
        reviewEngine: {
          version: 'fixture',
          digest: sha256Hex('fixture-engine'),
          review(input) {
            reviewed = true;
            expect(
              input.evidence.map((entry) => [
                entry.path,
                entry.base.revision,
                entry.candidate.revision,
              ]),
            ).toEqual([
              [SOURCE_PATH, base, candidate],
              [registry, base, candidate],
              [addedSource, base, candidate],
            ]);
            const firstBase = input.evidence[0]!.base;
            if (firstBase.status !== 'present')
              throw new Error('expected base source');
            expect(Buffer.from(firstBase.bytes).toString()).toBe('class App\n');
            expect(input.evidence[2]!.base).toEqual({
              status: 'absent',
              revision: base,
            });
            expect(
              Buffer.from(input.evidence[0]!.candidate.bytes).toString(),
            ).toBe('class App { /* candidate */ }\n');
            return {
              provider: {
                kind: 'fake',
                production: false,
                identityDigest: sha256Hex('fixture-provider'),
              },
              evidenceDigest: sha256Hex('fixture-evidence'),
              research: {
                status: 'completed',
                agent: 'fake:fixture',
                result: 'Fixture review',
                verdictRefs: [],
              },
            };
          },
        },
        signer: {
          signerId: 'fixture',
          privateKeyPem: keys.privateKey
            .export({ type: 'pkcs8', format: 'pem' })
            .toString(),
        },
        clock: { nowMs: () => Date.parse('2026-12-03T12:00:00.000Z') },
        createdAtIso: '2026-12-03T00:00:00.000Z',
        expiresAtIso: '2026-12-04T00:00:00.000Z',
        intendedUse: 'controlled-test',
      });
      expect(reviewed).toBe(true);
      // The verifier derives inputs without the producer's evidence selection.
      const independent = derivePromotionCandidateInputs(
        options(repo, {
          datasetPath,
          policyPath: `${datasetPath}/policy/enforcement.json`,
        }),
      );
      expect(independent.inputs).toEqual(derived.inputs);
      expect(() =>
        assertPromotionReportMatchesDerivedInputs(envelope.report, independent),
      ).not.toThrow();
      if (datasetPath !== 'insights') {
        const wrongRoot = derivePromotionCandidateInputs(options(repo));
        expect(() =>
          assertPromotionReportMatchesDerivedInputs(envelope.report, wrongRoot),
        ).toThrow(/does not match/);
      }
      const report = envelope.report;
      const state = derivePromotionCurrentState({
        target: independent.target,
        candidateRevision: independent.candidateRevision,
        baseRevision: independent.baseRevision,
        intendedUse: 'controlled-test',
        reviewProvider: report.reviewProvider,
        inputs: independent.inputs,
        metadata: {
          path: independent.metadata.path,
          sha256: independent.metadata.sha256,
        },
        bundle: {
          version: independent.bundle.version,
          sha256: independent.bundle.sha256,
        },
        targetFingerprint: independent.targetBinding.sha256,
        sourceClosureFingerprint: independent.sourceClosure.fingerprint,
        validation: report.validation,
        evidenceDigest: report.evidenceDigest,
        engine: report.engine,
        promptPolicyDigest: report.promptPolicyDigest,
        schemaPolicyDigest: report.schemaPolicyDigest,
        modelConfigDigest: report.modelConfigDigest,
        enforcementPolicyDigest: report.enforcementPolicyDigest,
      });
      expect(state.relevantInputFingerprint).toBe(
        report.relevantInputFingerprint,
      );
      expect(state.reviewedRelevantInputFingerprint).toBe(
        report.reviewedRelevantInputFingerprint,
      );
      expect(() =>
        assertPromotionReportMatchesDerivedInputs(
          { ...report, relevantInputFingerprint: sha256Hex('tampered') },
          independent,
        ),
      ).toThrow(/does not match/);
      const tamperedInputs = independent.inputs.map((input) =>
        input.path === registry
          ? { ...input, sha256: sha256Hex('tampered registry') }
          : input,
      );
      expect(() =>
        assertPromotionReportMatchesDerivedInputs(report, {
          ...independent,
          inputs: tamperedInputs,
        }),
      ).toThrow(/does not match/);
    },
  );
  test('rejects noncanonical dataset roots during evidence derivation', () => {
    const repo = fixture('promotion-review-evidence-invalid-root');
    seed(repo);
    devCandidate(repo);
    for (const datasetPath of [
      '../insights',
      '/insights',
      'insights/../other',
      'insights//other',
    ]) {
      expect(() =>
        derivePromotionCandidateInputs(
          options(repo, {
            datasetPath,
            reviewEvidencePaths: [SOURCE_PATH],
          }),
        ),
      ).toThrow();
    }
  });

  test('rejects unchanged dataset selections missing from the independent manifest', () => {
    const repo = fixture('promotion-review-evidence-untracked-selection');
    seed(repo);
    const extra = 'insights/registry/extra.json';
    repo.write(
      extra,
      readFileSync(join(repo.path, 'insights/registry/providers.json'), 'utf8'),
    );
    devCandidate(repo);
    expect(() =>
      derivePromotionCandidateInputs(
        options(repo, { reviewEvidencePaths: [extra] }),
      ),
    ).toThrow(/not a pinned source or dataset input/);
  });

  test('rejects prompt and non-dataset research evidence', () => {
    const repo = fixture('promotion-review-evidence-scope');
    seed(repo);
    devCandidate(repo);
    repo.write('prompts/extra.md', 'candidate prompt\n');
    repo.commit('change prompt');
    for (const file of ['prompts/extra.md', RESEARCH_PATH]) {
      expect(() =>
        derivePromotionCandidateInputs(
          options(repo, { reviewEvidencePaths: [file] }),
        ),
      ).toThrow(/not a pinned source or dataset input/);
    }
  });

  test('proves additions only with complete history and a present candidate', () => {
    const repo = fixture('promotion-review-evidence-addition');
    seed(repo);
    const { base } = devCandidate(repo);
    const added = 'patches/src/main/kotlin/shared/New.kt';
    repo.write(added, 'class New\n');
    const candidate = repo.commit('add source');
    const resolver = createGitPromotionProducerResolver(repo.path, REPOSITORY);
    expect(resolver.isAdded!(base, candidate, added)).toBe(true);
    expect(resolver.isAdded!(base, candidate, SOURCE_PATH)).toBe(false);
    expect(() =>
      resolver.isAdded!(base, candidate, 'patches/missing.kt'),
    ).toThrow();
    repo.remove(SOURCE_PATH);
    const deleted = repo.commit('delete source');
    expect(() => resolver.isAdded!(base, deleted, SOURCE_PATH)).toThrow();
    expect(() =>
      derivePromotionCandidateInputs(
        options(repo, { reviewEvidencePaths: [SOURCE_PATH] }),
      ),
    ).toThrow();
    repo.write('.git/shallow', `${candidate}\n`);
    expect(() => resolver.isAdded!(base, candidate, added)).toThrow(/shallow/);
  });

  test('resolves only exact local branch refs and verifies ancestry', () => {
    const repo = fixture('promotion-inputs-git');
    seed(repo);
    const { base, candidate } = devCandidate(repo);
    const resolver = createGitPromotionProducerResolver(repo.path, REPOSITORY);
    expect(resolver.resolveBranch('dev')).toBe(candidate);
    expect(resolver.resolveBranch('refs/heads/main')).toBe(base);
    expect(resolver.readBlob(candidate, METADATA_PATH)).toEqual(
      Buffer.from(repo.git(['show', `${candidate}:${METADATA_PATH}`])),
    );
    expect(() => resolver.resolveBranch('HEAD')).toThrow(/does not resolve/);
    expect(() => resolver.resolveBranch('missing')).toThrow(/does not resolve/);
  });
});

describe('promotion validator adapter', () => {
  test('recomputes its identity and a passing result from actual bytes', () => {
    const repo = fixture('promotion-validator');
    seed(repo);
    devCandidate(repo);
    const result = derivePromotionCandidateInputs(options(repo));
    const adapter = createPromotionValidatorAdapter({
      repositoryRoot: repo.path,
      controlledTestOnlyGitBuild: true,
      validatorSourcePaths: [join(import.meta.dir, 'promotion-inputs.ts')],
      expectedValidatorVersion: PROMOTION_VALIDATOR_VERSION,
    });
    expect(adapter.version).toBe(PROMOTION_VALIDATOR_VERSION);
    expect(adapter.digest).toMatch(/^[0-9a-f]{64}$/);

    const validation = adapter.validate({
      target: result.target,
      candidateRevision: result.candidateRevision,
      baseRevision: result.baseRevision,
      relevantInputs: result.inputs,
      metadata: result.metadataFile,
      bundle: result.bundleFile,
      targetBinding: result.targetBindingFile,
    });
    expect(validation.status).toBe('passed');
    expect(validation.validatorVersion).toBe(adapter.version);
    expect(validation.validatorDigest).toBe(adapter.digest);
    expect(validation.resultDigest).toMatch(/^[0-9a-f]{64}$/);

    const tampered = Uint8Array.from(result.metadataFile.bytes);
    tampered[0] = tampered[0]! ^ 0xff;
    const failed = adapter.validate({
      target: result.target,
      candidateRevision: result.candidateRevision,
      baseRevision: result.baseRevision,
      relevantInputs: result.inputs,
      metadata: { ...result.metadataFile, bytes: tampered },
      bundle: result.bundleFile,
      targetBinding: result.targetBindingFile,
    });
    expect(failed.status).not.toBe('passed');
    expect(failed.resultDigest).not.toBe(validation.resultDigest);
  });

  test('rejects a candidate dataset schema different from the loaded validator', () => {
    const repo = fixture('promotion-validator-schema-mismatch');
    seed(repo);
    const { base } = devCandidate(repo);
    const derived = derivePromotionCandidateInputs(options(repo));
    const adapter = createPromotionValidatorAdapter({
      repositoryRoot: repo.path,
      controlledTestOnlyGitBuild: true,
      validatorSourcePaths: [join(import.meta.dir, 'promotion-inputs.ts')],
    });
    const candidateSchema = `${readFileSync(join(repo.path, SCHEMA_PATH), 'utf8')}\n`;
    repo.write(SCHEMA_PATH, candidateSchema);
    const candidate = repo.commit('change dataset schema');

    const error = inputError(() =>
      derivePromotionCandidateInputs(options(repo)),
    );
    expect(error.code).toBe('DATASET_INVALID');
    expect(error.message).toContain('candidate dataset schema does not match');

    const validation = adapter.validate({
      target: derived.target,
      candidateRevision: candidate,
      baseRevision: base,
      relevantInputs: derived.inputs.map((entry) =>
        entry.path === SCHEMA_PATH
          ? { ...entry, sha256: sha256Hex(candidateSchema) }
          : entry,
      ),
      metadata: derived.metadataFile,
      bundle: derived.bundleFile,
      targetBinding: derived.targetBindingFile,
    });
    expect(validation.status).toBe('error');
  });

  test('rejects empty or incomplete relevant-input coverage', () => {
    const repo = fixture('promotion-validator-coverage');
    seed(repo);
    devCandidate(repo);
    const result = derivePromotionCandidateInputs(options(repo));
    const adapter = createPromotionValidatorAdapter({
      repositoryRoot: repo.path,
      controlledTestOnlyGitBuild: true,
      validatorSourcePaths: [join(import.meta.dir, 'promotion-inputs.ts')],
    });
    const common = {
      target: result.target,
      candidateRevision: result.candidateRevision,
      baseRevision: result.baseRevision,
      metadata: result.metadataFile,
      bundle: result.bundleFile,
      targetBinding: result.targetBindingFile,
    };
    const empty = adapter.validate({ ...common, relevantInputs: [] });
    expect(empty.status).not.toBe('passed');
    const incomplete = adapter.validate({
      ...common,
      relevantInputs: result.inputs.filter((entry) => entry.kind !== 'policy'),
    });
    expect(incomplete.status).not.toBe('passed');
  });

  test('rejects an unpinned validator identity claim', () => {
    const repo = fixture('promotion-validator-identity');
    seed(repo);
    devCandidate(repo);
    expect(() =>
      createPromotionValidatorAdapter({
        repositoryRoot: repo.path,
        controlledTestOnlyGitBuild: true,
        validatorSourcePaths: [join(import.meta.dir, 'promotion-inputs.ts')],
        expectedValidatorDigest: 'f'.repeat(64),
      }),
    ).toThrow(/validator implementation digest/);
  });
});

describe('promotion current state', () => {
  test('matches the report contract fingerprint formula exactly', () => {
    const repo = fixture('promotion-current-state');
    seed(repo);
    devCandidate(repo);
    const result = derivePromotionCandidateInputs(options(repo));
    const adapter = createPromotionValidatorAdapter({
      repositoryRoot: repo.path,
      controlledTestOnlyGitBuild: true,
      validatorSourcePaths: [join(import.meta.dir, 'promotion-inputs.ts')],
    });
    const validation = adapter.validate({
      target: result.target,
      candidateRevision: result.candidateRevision,
      baseRevision: result.baseRevision,
      relevantInputs: result.inputs,
      metadata: result.metadataFile,
      bundle: result.bundleFile,
      targetBinding: result.targetBindingFile,
    });
    const byPath = new Map(result.inputs.map((entry) => [entry.path, entry]));
    const input = {
      target: result.target,
      candidateRevision: result.candidateRevision,
      baseRevision: result.baseRevision,
      intendedUse: 'controlled-test' as const,
      reviewProvider: {
        kind: 'fake' as const,
        production: false,
        identityDigest: sha256Hex('fixture-provider'),
      },
      inputs: result.inputs,
      metadata: {
        path: result.metadata.path,
        sha256: result.metadata.sha256,
      },
      bundle: {
        version: result.bundle.version,
        sha256: result.bundle.sha256,
      },
      targetFingerprint: result.targetBinding.sha256,
      sourceClosureFingerprint: result.sourceClosure.fingerprint,
      validation,
      evidenceDigest: sha256Hex('fixture-evidence'),
      engine: {
        version: 'review-engine-1',
        digest: sha256Hex('fixture-engine'),
      },
      promptPolicyDigest: byPath.get(PROMPT_PATH)!.sha256,
      schemaPolicyDigest: byPath.get(SCHEMA_PATH)!.sha256,
      modelConfigDigest: byPath.get(MODEL_PATH)!.sha256,
      enforcementPolicyDigest: byPath.get(POLICY_PATH)!.sha256,
    };
    const state = derivePromotionCurrentState(input);
    const {
      inputs,
      sourceClosureFingerprint: _sourceClosureFingerprint,
      ...reportInput
    } = input;
    const report = buildPromotionReport({
      ...reportInput,
      relevantInputs: inputs,
      sourceClosure: {
        revision: result.candidateRevision,
        fingerprint: input.sourceClosureFingerprint,
        completeness: 'unverified',
      },
      research: {
        status: 'completed',
        agent: 'fixture',
        result: 'Fixture research result.',
        verdictRefs: [],
      },
      createdAtIso: '2026-12-03T00:00:00Z',
      expiresAtIso: '2026-12-04T00:00:00Z',
    });
    expect(() =>
      assertPromotionReportMatchesDerivedInputs(report, result),
    ).not.toThrow();
    const moved = inputError(() =>
      assertPromotionReportMatchesDerivedInputs(
        { ...report, candidateRevision: 'f'.repeat(40) },
        result,
      ),
    );
    expect(moved.code).toBe('REPORT_MISMATCH');
    expect(state).toEqual({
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
    });

    const changed = derivePromotionCurrentState({
      ...input,
      evidenceDigest: sha256Hex('different-evidence'),
    });
    expect(changed.relevantInputFingerprint).toBe(
      state.relevantInputFingerprint,
    );
    expect(changed.reviewedRelevantInputFingerprint).not.toBe(
      state.reviewedRelevantInputFingerprint,
    );
  });
});

describe('promotion target coverage derivation', () => {
  test('deduplicates compiled package/version targets and preserves wildcards', () => {
    const repo = fixture('promotion-coverage-targets');
    seed(repo);
    devCandidate(repo);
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
              targets: [
                { version: '1.2.3', versionCodes: null },
                { version: null, versionCodes: null },
              ],
            },
          ],
        },
      ],
    });
    repo.write(METADATA_PATH, metadata);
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
    repo.commit('declare compiled targets');

    const derived = derivePromotionCandidateInputs(options(repo));
    expect(derived.coverageTargets).toEqual([
      { packageName: 'com.example.app', version: '1.2.3' },
      { packageName: 'com.example.app', version: null },
    ]);
  });
});

describe('dataset materialization path safety', () => {
  test('rejects escape, empty, dot and separator components before writing', () => {
    expect(materializedDatasetComponents('apps/x/coverage.json')).toEqual([
      'apps',
      'x',
      'coverage.json',
    ]);
    for (const unsafe of [
      '../evil',
      'apps/../../evil',
      'apps//coverage.json',
      'apps/./coverage.json',
      'apps\\evil',
      'apps/\0evil',
    ])
      expect(() => materializedDatasetComponents(unsafe)).toThrow(
        /unsafe dataset tree path/,
      );
  });
});

describe('promotion dispatch log', () => {
  test('appends canonical, owner-only dispatch records', () => {
    const directory = mkdtempSync(join(tmpdir(), 'insights-dispatch-'));
    try {
      const file = join(directory, 'dispatch.jsonl');
      const log = createPromotionReviewDispatchLog(file);
      const record = {
        schemaVersion: 1 as const,
        kind: 'insights-promotion-review-dispatch' as const,
        taskKey: `tk-${'1'.repeat(32)}`,
        packageName: 'com.example.app',
        version: null,
        wildcard: true,
        packetDigest: sha256Hex('packet'),
        semanticPacketDigest: sha256Hex('semantic-packet'),
        proposalDigest: null,
        verdictDigest: null,
        decision: 'failed' as const,
        reviewerModel: null,
        reasons: ['no-target-evidence'],
        target: { ...TARGET },
        candidateRevision: 'a'.repeat(40),
        baseRevision: 'b'.repeat(40),
        coverageIdentity: sha256Hex('coverage'),
        buildProvenance: 'controlled-test-git' as const,
      };
      log.append(record);
      log.append({ ...record, taskKey: `tk-${'2'.repeat(32)}` });
      const bytes = readFileSync(file);
      expect(bytes.at(-1)).toBe(0x0a);
      const lines = bytes.toString('utf8').trimEnd().split('\n');
      expect(lines).toHaveLength(2);
      expect(JSON.parse(lines[0]!)).toEqual(record);
      expect(JSON.parse(lines[1]!)).toEqual({
        ...record,
        taskKey: `tk-${'2'.repeat(32)}`,
      });

      const insecure = join(directory, 'insecure.jsonl');
      writeFileSync(insecure, '');
      chmodSync(insecure, 0o644);
      const insecureLog = createPromotionReviewDispatchLog(insecure);
      expect(() => insecureLog.append(record)).toThrow(/not protected/);

      const link = join(directory, 'link.jsonl');
      symlinkSync(file, link);
      const linkLog = createPromotionReviewDispatchLog(link);
      expect(() => linkLog.append(record)).toThrow(/not protected/);
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });
});
