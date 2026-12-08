import { describe, expect, test } from 'bun:test';
import {
  createHmac,
  generateKeyPairSync,
  sign,
  type KeyObject,
} from 'node:crypto';
import { execFileSync } from 'node:child_process';
import {
  chmodSync,
  existsSync,
  linkSync,
  lstatSync,
  mkdirSync,
  mkdtempSync,
  realpathSync,
  renameSync,
  rmSync,
  statSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { createConnection, type Socket } from 'node:net';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import {
  PROMOTION_APP_PRIVATE_KEY_ENV,
  PromotionServiceConfigError,
  PROMOTION_REQUIRED_CHECK_NAME,
  PROMOTION_VERIFICATION_CHECK_NAME,
  createPromotionCurrentStateResolver,
  createPromotionPrerequisiteResolver,
  createPromotionRuntime,
  createPromotionService,
  createSingleProcessPublicationWriter,
  isProtectedDirectoryEntry,
  isProtectedFileEntry,
  loadPromotionBuildPackage,
  loadPromotionServiceConfig,
  runPromotionServiceCli,
  type PromotionServerHandle,
  type PromotionServiceApp,
  type PromotionServiceConfig,
  type PromotionServiceDetection,
  type PromotionServiceRuntime,
} from './promotion-service';
import { WebhookVerificationError } from './promotion-github';
import { PromotionDetectionError } from './promotion-detection';
import type {
  PromotionGateResult,
  PromotionWebhookRequest,
  PromotionWebhookResult,
} from './promotion-app';
import type { PromotionDetectionOutcome } from './promotion-detection';
import {
  createPromotionStore,
  type PromotionReportRecord,
  type PromotionStore,
} from '../../tools/insights-review/src/promotion-store';
import type { GitHubFetch, GitHubPromotionClient } from './promotion-github';
import type { GitHubCheckRun } from './promotion-github';
import type { SynchronousPromotionValidatorAdapter } from './promotion-inputs';
import type { DerivedPromotionCandidateInputs } from './promotion-inputs';
import { PROMOTION_BUILD_ATTESTATION_DOMAIN } from './promotion-inputs';
import {
  buildPromotionReport,
  promotionReportDigest,
  type PromotionInput,
  type PromotionTarget,
  type PromotionValidationResult,
} from '../../tools/insights-review/src/promotion-report';
import { sha256Hex } from '../../tools/insights-review/src/paths';
import { canonicalJson } from '../../tools/insights-review/src/publisher';

const REPOSITORY = 'owner/repo';
const WEBHOOK_SECRET = 'promotion-webhook-secret';
const TRUSTED_CHECK_APP_ID = 1;
const DELIVERY_ID = '11111111-1111-4111-8111-111111111111';
const SIGNATURE = `sha256=${'a'.repeat(64)}`;
const ENROLLMENT = {
  signers: [
    {
      signerId: 'signer-1',
      publicKeyPem:
        '-----BEGIN PUBLIC KEY-----\nAAAA\n-----END PUBLIC KEY-----',
      targets: [
        {
          repository: REPOSITORY,
          candidateBranch: 'dev',
          baseBranch: 'main',
          channel: 'stable',
        },
      ],
    },
  ],
  revokedSignerIds: [],
};

interface Fixture {
  readonly directory: string;
  readonly configPath: string;
  readonly config: Record<string, unknown>;
  readonly keyPath: string;
  readonly secretPath: string;
  readonly enrollmentPath: string;
  cleanup(): void;
}

function derivationFixture(directory: string): Record<string, unknown> {
  return {
    repositoryRoot: directory,
    metadataPath: 'patches-list.json',
    bundlePath: 'patches-bundle.mpp',
    targetBindingPath: 'tools/insights-review/target-binding.json',
    bundleVersion: '1.2.3',
    promptPath: 'prompts/analyst.md',
    schemaPath: 'insights/schema/contract.schema.json',
    modelConfigPath: 'tools/insights-review/config/model.json',
    policyPath: 'insights/policy/enforcement.json',
    sourceRequiredPaths: ['patches/src/main/kotlin/App.kt'],
    sourceSharedDirectories: ['patches/src/main/kotlin/shared'],
    validatorSourcePaths: [join(import.meta.dir, 'promotion-inputs.ts')],
  };
}

function writeFixture(overrides: Record<string, unknown> = {}): Fixture {
  const directory = mkdtempSync(join(tmpdir(), 'promotion-service-'));
  const keyPath = join(directory, 'app-private-key.pem');
  const secretPath = join(directory, 'webhook-secret');
  const enrollmentPath = join(directory, 'enrollment.json');
  const configPath = join(directory, 'service.json');
  writeFileSync(
    keyPath,
    '-----BEGIN PRIVATE KEY-----\nplaceholder\n-----END PRIVATE KEY-----\n',
  );
  chmodSync(keyPath, 0o600);
  writeFileSync(secretPath, `${WEBHOOK_SECRET}\n`);
  chmodSync(secretPath, 0o600);
  writeFileSync(enrollmentPath, JSON.stringify(ENROLLMENT));
  chmodSync(enrollmentPath, 0o600);
  const config: Record<string, unknown> = {
    repository: REPOSITORY,
    appId: 12345,
    installationId: 67890,
    privateKeyPath: keyPath,
    webhookSecretPath: secretPath,
    trustedBotUserId: 9001,
    trustedCheckAppId: TRUSTED_CHECK_APP_ID,
    sqlitePath: join(directory, 'promotion.sqlite'),
    holderId: 'detector-1',
    leaseHolderId: 'gate-1',
    reportTtlMs: 24 * 60 * 60 * 1000,
    port: 8080,
    enrollmentPath,
    derivation: derivationFixture(directory),
    reviewProviderIdentityDigest: 'e'.repeat(64),
    deploymentMode: 'single-instance',
    ...overrides,
  };
  writeFileSync(configPath, JSON.stringify(config));
  chmodSync(configPath, 0o600);
  return {
    directory,
    configPath,
    config,
    keyPath,
    secretPath,
    enrollmentPath,
    cleanup: () => rmSync(directory, { recursive: true, force: true }),
  };
}

function expectConfigError(
  action: () => unknown,
  code: PromotionServiceConfigError['code'],
): PromotionServiceConfigError {
  try {
    action();
  } catch (error) {
    expect(error).toBeInstanceOf(PromotionServiceConfigError);
    expect((error as PromotionServiceConfigError).code).toBe(code);
    return error as PromotionServiceConfigError;
  }
  throw new Error('expected a configuration error');
}

// ============================================================================
// Configuration
// ============================================================================

describe('loadPromotionServiceConfig', () => {
  test('loads a valid config and trims secret line endings', () => {
    const fixture = writeFixture();
    try {
      const config = loadPromotionServiceConfig(fixture.configPath, {
        env: {},
      });
      expect(config.repository).toBe(REPOSITORY);
      expect(config.trustedCheckAppId).toBe(TRUSTED_CHECK_APP_ID);
      expect(config.webhookSecret).toBe(WEBHOOK_SECRET);
      expect(config.privateKeyPem).toContain('BEGIN PRIVATE KEY');
      expect(config.candidateBranch).toBe('dev');
      expect(config.baseBranch).toBe('main');
      expect(config.channel).toBe('stable');
      expect(config.enrollment.signers).toHaveLength(1);
      expect(config.port).toBe(8080);
      expect(config.intendedUse).toBe('real-approval');
      expect(config.reviewProvider).toEqual({
        kind: 'omp',
        production: true,
        identityDigest: 'e'.repeat(64),
      });
      expect(config.deploymentMode).toBe('single-instance');
      expect(config.derivation.sourceRequiredPaths).toHaveLength(1);
    } finally {
      fixture.cleanup();
    }
  });

  test('accepts the private key from the documented environment variable', () => {
    const fixture = writeFixture({
      privateKeyPath: undefined,
      webhookSecretPath: undefined,
    });
    try {
      const config = loadPromotionServiceConfig(fixture.configPath, {
        env: {
          [PROMOTION_APP_PRIVATE_KEY_ENV]:
            '-----BEGIN PRIVATE KEY-----\nfrom-env\n-----END PRIVATE KEY-----',
          PROMOTION_WEBHOOK_SECRET: 'env-webhook-secret',
        },
      });
      expect(config.privateKeyPem).toContain('from-env');
      expect(config.webhookSecret).toBe('env-webhook-secret');
    } finally {
      fixture.cleanup();
    }
  });

  test('accepts a named webhook secret environment variable', () => {
    const fixture = writeFixture({
      webhookSecretPath: undefined,
      webhookSecretEnv: 'CUSTOM_WEBHOOK_SECRET',
    });
    try {
      const config = loadPromotionServiceConfig(fixture.configPath, {
        env: { CUSTOM_WEBHOOK_SECRET: 'custom-secret' },
      });
      expect(config.webhookSecret).toBe('custom-secret');
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects unknown fields', () => {
    const fixture = writeFixture({ unexpected: true });
    try {
      const error = expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
      expect(error.message).toContain('unexpected');
    } finally {
      fixture.cleanup();
    }
  });

  test.each([
    { handoffDirectory: '/tmp/handoff' },
    { handoffGroupId: 1 },
    { handoffDirectory: 'relative', handoffGroupId: 1 },
    { handoffDirectory: '/tmp/handoff', handoffGroupId: 0 },
  ])('requires a complete group handoff configuration', (settings) => {
    const fixture = writeFixture(settings);
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test.each([undefined, null, 0, -1, 1.5, '1'])(
    'rejects a missing or invalid trusted check app ID %p',
    (trustedCheckAppId) => {
      const fixture = writeFixture({ trustedCheckAppId });
      try {
        expectConfigError(
          () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
          'config-invalid',
        );
      } finally {
        fixture.cleanup();
      }
    },
  );

  test.each([0, -1, 65536, 1.5])('rejects an invalid port %p', (port) => {
    const fixture = writeFixture({ port });
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects a non-single-instance deployment mode', () => {
    const fixture = writeFixture({ deploymentMode: 'multi-instance' });
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects a missing or malformed provider identity digest', () => {
    const fixture = writeFixture({ reviewProviderIdentityDigest: undefined });
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }
    const malformed = writeFixture({
      reviewProviderIdentityDigest: 'not-a-digest',
    });
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(malformed.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      malformed.cleanup();
    }
  });

  test('rejects a non-production approval use', () => {
    const fixture = writeFixture({ intendedUse: 'controlled-test' });
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects unknown or incomplete derivation fields', () => {
    const fixture = writeFixture();
    try {
      const derivation = derivationFixture(fixture.directory);
      derivation.unexpected = true;
      const path = join(fixture.directory, 'unknown-derivation.json');
      writeFileSync(path, JSON.stringify({ ...fixture.config, derivation }), {
        mode: 0o600,
      });
      expectConfigError(
        () => loadPromotionServiceConfig(path, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }

    const incomplete = writeFixture();
    try {
      const derivation = derivationFixture(incomplete.directory);
      delete derivation.sourceRequiredPaths;
      const path = join(incomplete.directory, 'incomplete-derivation.json');
      writeFileSync(
        path,
        JSON.stringify({ ...incomplete.config, derivation }),
        { mode: 0o600 },
      );
      expectConfigError(
        () => loadPromotionServiceConfig(path, { env: {} }),
        'config-invalid',
      );
    } finally {
      incomplete.cleanup();
    }
  });

  test('rejects a group/world-accessible private key file', () => {
    const fixture = writeFixture();
    try {
      chmodSync(fixture.keyPath, 0o644);
      const error = expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-insecure-mode',
      );
      expect(error.message).toContain('privateKeyPath');
      expect(error.message).not.toContain('BEGIN PRIVATE KEY');
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects a group/world-accessible enrollment file', () => {
    const fixture = writeFixture();
    try {
      chmodSync(fixture.enrollmentPath, 0o640);
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-insecure-mode',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test.each(['configPath', 'enrollmentPath', 'keyPath', 'secretPath'] as const)(
    'rejects a symlink or hard link for %s',
    (field) => {
      for (const hardLink of [false, true]) {
        const fixture = writeFixture();
        try {
          const path = fixture[field];
          const original = `${path}.original`;
          renameSync(path, original);
          if (hardLink) linkSync(original, path);
          else symlinkSync(original, path);
          expectConfigError(
            () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
            hardLink ? 'config-insecure-mode' : 'config-unreadable',
          );
        } finally {
          fixture.cleanup();
        }
      }
    },
  );

  test('rejects writable configuration and insecure parent directories', () => {
    const fixture = writeFixture();
    try {
      chmodSync(fixture.configPath, 0o666);
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-insecure-mode',
      );
      chmodSync(fixture.configPath, 0o600);
      chmodSync(fixture.directory, 0o777);
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-unreadable',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects a missing webhook secret', () => {
    const fixture = writeFixture({ webhookSecretPath: undefined });
    try {
      const error = expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-missing-secret',
      );
      expect(error.message).toContain('PROMOTION_WEBHOOK_SECRET');
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects an empty environment webhook secret without echoing it', () => {
    const fixture = writeFixture({ webhookSecretPath: undefined });
    try {
      const error = expectConfigError(
        () =>
          loadPromotionServiceConfig(fixture.configPath, {
            env: { PROMOTION_WEBHOOK_SECRET: '\n' },
          }),
        'config-missing-secret',
      );
      expect(error.message).not.toContain('\n');
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects setting both key path and key environment variable', () => {
    const fixture = writeFixture();
    try {
      expectConfigError(
        () =>
          loadPromotionServiceConfig(fixture.configPath, {
            env: { [PROMOTION_APP_PRIVATE_KEY_ENV]: 'anything' },
          }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects a missing private key entirely', () => {
    const fixture = writeFixture({
      privateKeyPath: undefined,
      webhookSecretPath: undefined,
    });
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-missing-secret',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects fixed-identity changes', () => {
    const fixture = writeFixture({ candidateBranch: 'release' });
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects a producer private key path in service configuration', () => {
    const fixture = writeFixture({
      producerSignerPath: '/not-read/private-key',
    });
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('loads a distinct external build enrollment and rejects report-key reuse', async () => {
    const external = mkdtempSync(join(tmpdir(), 'promotion-build-authority-'));
    const buildPath = join(external, 'enrollment.json');
    const reportKey = generateKeyPairSync('ed25519')
      .publicKey.export({ type: 'spki', format: 'pem' })
      .toString();
    const buildKey = generateKeyPairSync('ed25519')
      .publicKey.export({ type: 'spki', format: 'pem' })
      .toString();
    writeFileSync(buildPath, JSON.stringify({ publicKeyPem: buildKey }), {
      mode: 0o600,
    });
    const fixture = writeFixture({
      buildEnrollmentPath: buildPath,
      buildArtifactDirectory: external,
    });
    try {
      writeFileSync(
        fixture.enrollmentPath,
        JSON.stringify({
          ...ENROLLMENT,
          signers: [{ ...ENROLLMENT.signers[0], publicKeyPem: reportKey }],
        }),
      );
      const config = loadPromotionServiceConfig(fixture.configPath, {
        env: {},
      });
      expect(config.buildEnrollment?.publicKeyPem).toBe(buildKey);
      const { privateKey } = generateKeyPairSync('rsa', {
        modulusLength: 2048,
      });
      const privateKeyPem = privateKey
        .export({ type: 'pkcs8', format: 'pem' })
        .toString();
      const { app } = fakes();
      const runtime = createPromotionRuntime(
        { ...config, privateKeyPem, sqlitePath: ':memory:' },
        { app },
      );
      try {
        writeFileSync(
          buildPath,
          `${JSON.stringify({ publicKeyPem: buildKey })}\n`,
        );
        await expect(
          runtime.app.ingestReport(
            {} as Parameters<PromotionServiceApp['ingestReport']>[0],
          ),
        ).rejects.toThrow('PROMOTION_ENROLLMENT_CHANGED');
      } finally {
        runtime.close();
      }
      writeFileSync(buildPath, JSON.stringify({ publicKeyPem: reportKey }));
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
      rmSync(external, { recursive: true, force: true });
    }
  });

  test('rejects a missing sqlite parent directory', () => {
    const fixture = writeFixture({
      sqlitePath: join(tmpdir(), 'missing-promotion-dir', 'store.sqlite'),
    });
    try {
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-unreadable',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects malformed enrollment JSON without echoing contents', () => {
    const fixture = writeFixture();
    const sentinel = 'super-secret-enrollment-material';
    try {
      writeFileSync(fixture.enrollmentPath, `{"broken": "${sentinel}"`);
      chmodSync(fixture.enrollmentPath, 0o600);
      const error = expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
      expect(error.message).not.toContain(sentinel);
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects enrollment with a duplicate signer ID', () => {
    const fixture = writeFixture();
    try {
      writeFileSync(
        fixture.enrollmentPath,
        JSON.stringify({
          ...ENROLLMENT,
          signers: [ENROLLMENT.signers[0], ENROLLMENT.signers[0]],
        }),
      );
      chmodSync(fixture.enrollmentPath, 0o600);
      expectConfigError(
        () => loadPromotionServiceConfig(fixture.configPath, { env: {} }),
        'config-invalid',
      );
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects a derivation bundle that is not a compiled .mpp', () => {
    const fixture = writeFixture();
    try {
      const derivation = derivationFixture(fixture.directory);
      derivation.bundlePath = 'patches-bundle.json';
      const path = join(fixture.directory, 'bundle-derivation.json');
      writeFileSync(path, JSON.stringify({ ...fixture.config, derivation }), {
        mode: 0o600,
      });
      const error = expectConfigError(
        () => loadPromotionServiceConfig(path, { env: {} }),
        'config-invalid',
      );
      expect(error.message).toContain('bundlePath');
    } finally {
      fixture.cleanup();
    }
  });

  test('rejects an unreadable configuration file', () => {
    const error = expectConfigError(
      () =>
        loadPromotionServiceConfig(join(tmpdir(), 'missing-service.json'), {
          env: {},
        }),
      'config-unreadable',
    );
    expect(error.message).not.toContain(tmpdir());
  });
});

describe('protected path policy', () => {
  const serviceUid = 501;

  test('accepts root- or service-owned non-writable directories and files', () => {
    expect(
      isProtectedDirectoryEntry(
        { isDirectory: true, uid: 0, mode: 0o750 },
        serviceUid,
      ),
    ).toBe(true);
    expect(
      isProtectedDirectoryEntry(
        { isDirectory: true, uid: serviceUid, mode: 0o700 },
        serviceUid,
      ),
    ).toBe(true);
    expect(
      isProtectedFileEntry(
        { isFile: true, uid: 0, mode: 0o640, nlink: 1, size: 8 },
        8,
        false,
        serviceUid,
      ),
    ).toBe(true);
    expect(
      isProtectedFileEntry(
        { isFile: true, uid: serviceUid, mode: 0o600, nlink: 1, size: 8 },
        8,
        true,
        serviceUid,
      ),
    ).toBe(true);
  });

  test('rejects writable, foreign, multi-link and oversized entries', () => {
    expect(
      isProtectedDirectoryEntry(
        { isDirectory: true, uid: 0, mode: 0o770 },
        serviceUid,
      ),
    ).toBe(false);
    expect(
      isProtectedDirectoryEntry(
        { isDirectory: true, uid: serviceUid + 1, mode: 0o750 },
        serviceUid,
      ),
    ).toBe(false);
    expect(
      isProtectedFileEntry(
        { isFile: true, uid: 0, mode: 0o660, nlink: 1, size: 8 },
        8,
        false,
        serviceUid,
      ),
    ).toBe(false);
    expect(
      isProtectedFileEntry(
        { isFile: true, uid: serviceUid + 1, mode: 0o640, nlink: 1, size: 8 },
        8,
        false,
        serviceUid,
      ),
    ).toBe(false);
    expect(
      isProtectedFileEntry(
        { isFile: true, uid: 0, mode: 0o640, nlink: 1, size: 8 },
        8,
        true,
        serviceUid,
      ),
    ).toBe(false);
    expect(
      isProtectedFileEntry(
        { isFile: true, uid: 0, mode: 0o640, nlink: 2, size: 8 },
        8,
        false,
        serviceUid,
      ),
    ).toBe(false);
    expect(
      isProtectedFileEntry(
        { isFile: true, uid: 0, mode: 0o640, nlink: 1, size: 9 },
        8,
        false,
        serviceUid,
      ),
    ).toBe(false);
  });
});

describe('loadPromotionBuildPackage', () => {
  const REVISION = 'c'.repeat(40);
  const OTHER_REVISION = 'd'.repeat(40);
  const target = {
    repository: REPOSITORY,
    candidateBranch: 'dev',
    baseBranch: 'main',
    channel: 'stable',
  } as const;
  const enrollment = {
    target,
    publicKeyPem: '-----BEGIN PUBLIC KEY-----\nAAAA\n-----END PUBLIC KEY-----',
  };

  function writePackage(root: string, revision = REVISION): string {
    const directory = join(root, revision);
    mkdirSync(directory, { mode: 0o750 });
    const bundle = Buffer.from('bundle-bytes');
    const metadata = Buffer.from('{"version":"1.2.3"}');
    const binding = Buffer.from('{"channel":"stable"}');
    const statement = {
      schemaVersion: 1,
      target,
      candidateRevision: revision,
      bundle: {
        path: 'patches.mpp',
        version: '1.2.3',
        sha256: sha256Hex(bundle),
      },
      metadata: {
        path: 'patches-list.json',
        sha256: sha256Hex(metadata),
      },
      targetBinding: { path: 'binding.json', sha256: sha256Hex(binding) },
    };
    for (const [name, bytes] of [
      ['statement.json', JSON.stringify(statement)],
      ['signature.txt', 'c2lnbmF0dXJl\n'],
      ['bundle.mpp', bundle],
      ['metadata.json', metadata],
      ['binding.json', binding],
    ] as const)
      writeFileSync(join(directory, name), bytes, { mode: 0o640 });
    return directory;
  }

  test('round-trips the exact protected package bytes', () => {
    const root = realpathSync(mkdtempSync(join(tmpdir(), 'build-package-')));
    try {
      const directory = writePackage(root);
      const pkg = loadPromotionBuildPackage(directory, {
        enrollment,
        revision: REVISION,
      });
      expect(pkg.enrollment).toEqual(enrollment);
      expect(pkg.statement.candidateRevision).toBe(REVISION);
      expect(pkg.statement.bundle.path).toBe('patches.mpp');
      expect(Buffer.from(pkg.bundleBytes).toString()).toBe('bundle-bytes');
      expect(Buffer.from(pkg.metadataBytes).toString()).toBe(
        '{"version":"1.2.3"}',
      );
      expect(Buffer.from(pkg.targetBindingBytes).toString()).toBe(
        '{"channel":"stable"}',
      );
      expect(pkg.signatureBase64).toBe('c2lnbmF0dXJl');
    } finally {
      rmSync(root, { recursive: true, force: true });
    }
  });

  test('rejects writable, linked, symlinked or misnamed package paths', () => {
    const root = realpathSync(mkdtempSync(join(tmpdir(), 'build-package-')));
    try {
      const directory = writePackage(root);
      chmodSync(join(directory, 'bundle.mpp'), 0o664);
      expect(() =>
        loadPromotionBuildPackage(directory, {
          enrollment,
          revision: REVISION,
        }),
      ).toThrow('PROMOTION_ARTIFACT_FILE_INSECURE');
      chmodSync(join(directory, 'bundle.mpp'), 0o640);

      rmSync(join(directory, 'signature.txt'));
      symlinkSync(
        join(directory, 'statement.json'),
        join(directory, 'signature.txt'),
      );
      expect(() =>
        loadPromotionBuildPackage(directory, {
          enrollment,
          revision: REVISION,
        }),
      ).toThrow();
      rmSync(join(directory, 'signature.txt'));
      writeFileSync(join(directory, 'signature.txt'), 'c2lnbmF0dXJl\n', {
        mode: 0o640,
      });

      symlinkSync(directory, join(root, OTHER_REVISION));
      expect(() =>
        loadPromotionBuildPackage(join(root, OTHER_REVISION), {
          enrollment,
          revision: OTHER_REVISION,
        }),
      ).toThrow('PROMOTION_ARTIFACT_DIRECTORY_INSECURE');

      expect(() =>
        loadPromotionBuildPackage(directory, {
          enrollment,
          revision: OTHER_REVISION,
        }),
      ).toThrow('PROMOTION_ARTIFACT_DIRECTORY_INSECURE');

      expect(() =>
        loadPromotionBuildPackage(directory, {
          enrollment,
          revision: REVISION,
          repositoryRoot: root,
        }),
      ).toThrow('PROMOTION_ARTIFACT_DIRECTORY_IN_CHECKOUT');

      chmodSync(directory, 0o770);
      expect(() =>
        loadPromotionBuildPackage(directory, {
          enrollment,
          revision: REVISION,
        }),
      ).toThrow('PROMOTION_ARTIFACT_DIRECTORY_INSECURE');
    } finally {
      rmSync(root, { recursive: true, force: true });
    }
  });
});

// ============================================================================
// HTTP surface
// ============================================================================

interface FakeCalls {
  webhook: PromotionWebhookRequest[];
  push: PromotionWebhookRequest[];
  reconciles: number;
}

function gateResult(
  overrides: Partial<PromotionGateResult> = {},
): PromotionGateResult {
  return {
    ok: false,
    reason: 'TEST',
    reasons: ['TEST'],
    nowMs: 0,
    candidateRevision: null,
    baseRevision: null,
    report: null,
    verificationStatus: null,
    decision: null,
    actor: null,
    prerequisites: [],
    dashboard: null,
    check: null,
    gateStatus: 'failure',
    publicationSerialization: 'unresolved',
    ...overrides,
  } as PromotionGateResult;
}

function webhookResult(
  overrides: Partial<PromotionWebhookResult> = {},
): PromotionWebhookResult {
  return {
    status: 'processed',
    deliveryId: DELIVERY_ID,
    event: 'push',
    reason: null,
    approval: null,
    gate: null,
    ...overrides,
  };
}

function detectionOutcome(
  overrides: Partial<PromotionDetectionOutcome> = {},
): PromotionDetectionOutcome {
  return {
    status: 'dispatched',
    completed: false,
    repository: REPOSITORY,
    ref: 'refs/heads/dev',
    baseRef: 'refs/heads/main',
    deliveryId: DELIVERY_ID,
    detectionKey: 'key',
    resolvedRevision: 'a'.repeat(40),
    baseRevision: 'b'.repeat(40),
    channel: 'stable',
    detectorVersion: '1',
    delivery: {} as PromotionDetectionOutcome['delivery'],
    lease: null,
    leaseReleaseError: null,
    reason: 'DISPATCHED',
    superseded: [],
    ...overrides,
  };
}

function fakes(
  overrides: {
    app?: Partial<PromotionServiceApp>;
    detection?: Partial<PromotionServiceDetection>;
  } = {},
): {
  app: PromotionServiceApp;
  detection: PromotionServiceDetection;
  calls: FakeCalls;
} {
  const calls: FakeCalls = { webhook: [], push: [], reconciles: 0 };
  const app: PromotionServiceApp = {
    verifyIncomingEnvelope() {},
    async ingestReport() {
      throw new Error('invalid report');
    },
    async handleWebhook(request) {
      calls.webhook.push(request);
      return webhookResult();
    },
    async reconcile() {
      calls.reconciles += 1;
      return gateResult();
    },
    async revalidate() {
      return gateResult();
    },
    ...overrides.app,
  };
  const detection: PromotionServiceDetection = {
    async handlePush(request) {
      calls.push.push(request);
      return detectionOutcome();
    },
    ...overrides.detection,
  };
  return { app, detection, calls };
}

function makeService(
  options: {
    maxBodyBytes?: number;
    overrides?: Parameters<typeof fakes>[0];
  } = {},
) {
  const { app, detection, calls } = fakes(options.overrides);
  const service = createPromotionService(
    {
      port: 8080,
      webhookSecret: WEBHOOK_SECRET,
      ...(options.maxBodyBytes ? { maxBodyBytes: options.maxBodyBytes } : {}),
    },
    { app, detection },
  );
  return { service, calls };
}

function webhookRequest(
  body: string | Uint8Array = '{"ref":"refs/heads/dev"}',
  headers: Record<string, string> = {},
  event = 'push',
): Request {
  return new Request('http://127.0.0.1/webhook', {
    method: 'POST',
    headers: {
      'x-hub-signature-256': `sha256=${createHmac('sha256', WEBHOOK_SECRET).update(body).digest('hex')}`,
      'x-github-delivery': DELIVERY_ID,
      'x-github-event': event,
      'content-type': 'application/json',
      ...headers,
    },
    body,
  });
}

describe('PromotionService HTTP surface', () => {
  test('GET /healthz is minimal and cache-free', async () => {
    const { service } = makeService();
    const response = await service.fetch(
      new Request('http://127.0.0.1/healthz'),
    );
    expect(response.status).toBe(200);
    expect(await response.json()).toEqual({ status: 'ok' });
    expect(response.headers.get('cache-control')).toBe('no-store');
  });

  test('report submission has no HTTP route, even with a bearer token', async () => {
    const { service } = makeService();
    const response = await service.fetch(
      new Request('http://127.0.0.1/reports', {
        method: 'POST',
        headers: { authorization: `Bearer ${WEBHOOK_SECRET}` },
        body: '{}',
      }),
    );
    expect(response.status).toBe(404);
  });

  test('unknown routes return 404', async () => {
    const { service } = makeService();
    const response = await service.fetch(
      new Request('http://127.0.0.1/metrics'),
    );
    expect(response.status).toBe(404);
  });

  test('wrong methods are rejected with an Allow header', async () => {
    const { service } = makeService();
    const getWebhook = await service.fetch(
      new Request('http://127.0.0.1/webhook'),
    );
    expect(getWebhook.status).toBe(405);
    expect(getWebhook.headers.get('allow')).toBe('POST');
    const postHealth = await service.fetch(
      new Request('http://127.0.0.1/healthz', { method: 'POST' }),
    );
    expect(postHealth.status).toBe(405);
    expect(postHealth.headers.get('allow')).toBe('GET');
  });

  test('missing signature is 401 and missing delivery is 400', async () => {
    const { service, calls } = makeService();
    const unsigned = await service.fetch(
      new Request('http://127.0.0.1/webhook', {
        method: 'POST',
        headers: {
          'x-github-event': 'push',
          'x-github-delivery': DELIVERY_ID,
        },
        body: '{}',
      }),
    );
    expect(unsigned.status).toBe(401);
    expect(calls.push).toHaveLength(0);

    const noDelivery = await service.fetch(
      new Request('http://127.0.0.1/webhook', {
        method: 'POST',
        headers: { 'x-hub-signature-256': SIGNATURE, 'x-github-event': 'push' },
        body: '{}',
      }),
    );
    expect(noDelivery.status).toBe(400);
  });

  test('push events delegate the exact raw body and GitHub headers', async () => {
    const { service, calls } = makeService();
    const body = '{"ref":"refs/heads/dev","after":"' + 'c'.repeat(40) + '"}';
    const response = await service.fetch(webhookRequest(body));
    expect(response.status).toBe(202);
    expect(calls.push).toHaveLength(1);
    expect(calls.webhook).toHaveLength(0);
    const forwarded = calls.push[0]!;
    expect(Buffer.from(forwarded.rawBody as Uint8Array).toString('utf8')).toBe(
      body,
    );
    expect((forwarded.headers as Headers).get('x-hub-signature-256')).toBe(
      `sha256=${createHmac('sha256', WEBHOOK_SECRET).update(body).digest('hex')}`,
    );
    expect((forwarded.headers as Headers).get('x-github-event')).toBe('push');
  });

  test('non-push events delegate to the gate app', async () => {
    const { service, calls } = makeService();
    const response = await service.fetch(
      webhookRequest('{}', {}, 'issue_comment'),
    );
    expect(response.status).toBe(202);
    expect(calls.webhook).toHaveLength(1);
    expect(calls.push).toHaveLength(0);
  });

  test('merge_group events delegate to the gate app, not push detection', async () => {
    const { service, calls } = makeService();
    const body = JSON.stringify({
      action: 'checks_requested',
      merge_group: {
        head_ref: 'refs/heads/gh-readonly-queue/main/pr-42-feature',
        head_sha: 'c'.repeat(40),
        base_ref: 'refs/heads/main',
        base_sha: 'd'.repeat(40),
      },
      repository: { full_name: REPOSITORY },
    });
    const response = await service.fetch(
      webhookRequest(body, {}, 'merge_group'),
    );
    expect(response.status).toBe(202);
    expect(calls.webhook).toHaveLength(1);
    expect(calls.push).toHaveLength(0);
  });

  test('rejects a published success that contradicts a failed gate', async () => {
    const { service } = makeService({
      overrides: {
        app: {
          async handleWebhook() {
            return webhookResult({
              status: 'processed',
              gate: gateResult({
                gateStatus: 'failure',
                reason: 'LEASE_LOST',
                check: {
                  checkRunId: 1,
                  headSha: 'a'.repeat(40),
                  status: 'completed',
                  conclusion: 'success',
                  created: false,
                },
              }),
            });
          },
        },
      },
    });
    const response = await service.fetch(
      webhookRequest('{}', {}, 'issue_comment'),
    );
    expect(response.status).toBe(503);
    expect(await response.json()).toEqual({
      status: 'error',
      reason: 'CHECK_PUBLICATION_UNAVAILABLE',
    });
  });

  test.each([
    'CHECK_PUBLICATION_FAILED',
    'LEASE_UNAVAILABLE',
    'LEASE_LOST',
    'PUBLICATION_SERIALIZATION_FAILED',
    'PUBLICATION_RACE_UNRESOLVED',
  ])('reports missing check publication for %s', async (reason) => {
    const { service } = makeService({
      overrides: {
        app: {
          async handleWebhook() {
            return webhookResult({
              status: 'processed',
              gate: gateResult({ reason, reasons: [reason], check: null }),
            });
          },
        },
      },
    });
    const response = await service.fetch(
      webhookRequest('{}', {}, 'issue_comment'),
    );
    expect(response.status).toBe(503);
    expect(await response.json()).toEqual({
      status: 'error',
      reason: 'CHECK_PUBLICATION_UNAVAILABLE',
    });
  });

  test('acknowledges a published failure and a deliberate no-delta result', async () => {
    for (const gate of [
      gateResult({
        reason: 'APPROVAL_REVOKED',
        check: {
          checkRunId: 1,
          headSha: 'a'.repeat(40),
          status: 'completed',
          conclusion: 'failure',
          created: false,
        },
      }),
      gateResult({ reason: 'NO_PROMOTION_DELTA' }),
    ]) {
      const { service } = makeService({
        overrides: {
          app: {
            async handleWebhook() {
              return webhookResult({ gate });
            },
          },
        },
      });
      const response = await service.fetch(
        webhookRequest('{}', {}, 'issue_comment'),
      );
      expect(response.status).toBe(202);
    }
  });

  test('rejects invalid signatures before either serialized handler', async () => {
    const { service, calls } = makeService();
    for (const event of ['push', 'issue_comment']) {
      const response = await service.fetch(
        webhookRequest(
          '{}',
          {
            'x-hub-signature-256': SIGNATURE,
          },
          event,
        ),
      );
      expect(response.status).toBe(401);
    }
    expect(calls.push).toHaveLength(0);
    expect(calls.webhook).toHaveLength(0);
  });

  test('authenticates fragmented raw bytes and rejects fragmented overflow', async () => {
    const { service, calls } = makeService({ maxBodyBytes: 2048 });
    const bytes = Uint8Array.from({ length: 2048 }, (_, index) => index % 256);
    const request = (body: Uint8Array, signature: string): Request => {
      let position = 0;
      return {
        url: 'http://127.0.0.1/webhook',
        method: 'POST',
        headers: new Headers({
          'x-hub-signature-256': signature,
          'x-github-delivery': DELIVERY_ID,
          'x-github-event': 'push',
        }),
        body: new ReadableStream<Uint8Array>({
          pull(controller) {
            if (position === body.length) controller.close();
            else controller.enqueue(body.subarray(position, ++position));
          },
        }),
      } as unknown as Request;
    };
    const signature = `sha256=${createHmac('sha256', WEBHOOK_SECRET)
      .update(bytes)
      .digest('hex')}`;
    expect((await service.fetch(request(bytes, signature))).status).toBe(202);
    expect(calls.push).toHaveLength(1);
    expect(calls.push[0]!.rawBody).toEqual(bytes);
    expect((await service.fetch(request(bytes, SIGNATURE))).status).toBe(401);
    const oversized = new Uint8Array(bytes.length + 1);
    oversized.set(bytes);
    expect((await service.fetch(request(oversized, signature))).status).toBe(
      413,
    );
    expect(calls.push).toHaveLength(1);
  });

  test('bounds active webhook work and releases capacity after completion', async () => {
    const blocked = Promise.withResolvers<PromotionDetectionOutcome>();
    const { service } = makeService({
      overrides: { detection: { handlePush: () => blocked.promise } },
    });
    const requests = Array.from({ length: 32 }, () =>
      service.fetch(webhookRequest()),
    );
    expect((await service.fetch(webhookRequest())).status).toBe(503);
    blocked.resolve(detectionOutcome());
    expect(
      (await Promise.all(requests)).every(
        (response) => response.status === 202,
      ),
    ).toBe(true);
    expect((await service.fetch(webhookRequest())).status).toBe(202);
  });

  test('absolute body deadlines release all admission slots despite ongoing data', async () => {
    const { app, detection, calls } = fakes();
    const deadlines: Array<() => void> = [];
    const service = createPromotionService(
      { port: 8080, webhookSecret: WEBHOOK_SECRET },
      {
        app,
        detection,
        scheduleBodyDeadline: (callback) => {
          deadlines.push(callback);
          return () => {};
        },
      },
    );
    const controllers: Array<{ enqueue(chunk: Uint8Array): void }> = [];
    const stalled = Promise.withResolvers<void>();
    const requests = Array.from({ length: 32 }, () => {
      const body = new ReadableStream<Uint8Array>({
        start(controller) {
          controllers.push(controller);
        },
        cancel() {
          return stalled.promise;
        },
      });
      return service.fetch({
        url: 'http://127.0.0.1/webhook',
        method: 'POST',
        headers: new Headers({
          'x-hub-signature-256': SIGNATURE,
          'x-github-delivery': DELIVERY_ID,
          'x-github-event': 'push',
        }),
        body,
        arrayBuffer: async () => new ArrayBuffer(0),
      } as unknown as Request);
    });
    expect((await service.fetch(webhookRequest())).status).toBe(503);
    for (const controller of controllers)
      controller.enqueue(new Uint8Array([123]));
    await Promise.resolve();
    for (const deadline of deadlines) deadline();
    expect(
      (await Promise.all(requests)).every(
        (response) => response.status === 408,
      ),
    ).toBe(true);
    expect(calls.push).toHaveLength(0);
    expect(calls.webhook).toHaveLength(0);
    expect((await service.fetch(webhookRequest())).status).toBe(202);
  });

  test('invalid signatures map to 401 from either verifier', async () => {
    const detection = makeService({
      overrides: {
        detection: {
          async handlePush() {
            throw new WebhookVerificationError(
              'invalid-signature',
              'signature does not match',
            );
          },
        },
      },
    });
    expect((await detection.service.fetch(webhookRequest())).status).toBe(401);

    const app = makeService({
      overrides: {
        app: {
          async handleWebhook() {
            return webhookResult({
              status: 'rejected',
              reason: 'WEBHOOK_INVALID_SIGNATURE',
            });
          },
        },
      },
    });
    expect(
      (await app.service.fetch(webhookRequest('{}', {}, 'issue_comment')))
        .status,
    ).toBe(401);
  });

  test('verifier and payload failures map to 400', async () => {
    const malformed = makeService({
      overrides: {
        detection: {
          async handlePush() {
            throw new WebhookVerificationError(
              'malformed-payload',
              'payload is not JSON',
            );
          },
        },
      },
    });
    expect(
      (await malformed.service.fetch(webhookRequest('not-json'))).status,
    ).toBe(400);

    const rejectedApp = makeService({
      overrides: {
        app: {
          async handleWebhook() {
            return webhookResult({
              status: 'rejected',
              reason: 'WEBHOOK_MALFORMED_PAYLOAD',
            });
          },
        },
      },
    });
    expect(
      (
        await rejectedApp.service.fetch(
          webhookRequest('{}', {}, 'issue_comment'),
        )
      ).status,
    ).toBe(400);
  });

  test('verified pushes to other refs fall back to the gate app', async () => {
    const untrustedRef = makeService({
      overrides: {
        detection: {
          async handlePush() {
            throw new PromotionDetectionError('untrusted-ref', 'untrusted ref');
          },
        },
      },
    });
    const response = await untrustedRef.service.fetch(webhookRequest());
    expect(response.status).toBe(202);
    expect(untrustedRef.calls.webhook).toHaveLength(1);
  });

  test('accepted and deferred outcomes return 202', async () => {
    const processed = makeService();
    const response = await processed.service.fetch(webhookRequest());
    expect(response.status).toBe(202);
    expect(await response.json()).toMatchObject({
      status: 'dispatched',
      completed: false,
    });

    const ignored = makeService({
      overrides: {
        app: {
          async handleWebhook() {
            return webhookResult({ status: 'ignored', reason: 'UNTRUSTED' });
          },
        },
      },
    });
    const ignoredResponse = await ignored.service.fetch(
      webhookRequest('{}', {}, 'pull_request'),
    );
    expect(ignoredResponse.status).toBe(202);
    expect(await ignoredResponse.json()).toMatchObject({
      status: 'ignored',
    });
  });

  test('internal failures return 500 without leaking the message', async () => {
    const { service } = makeService({
      overrides: {
        detection: {
          async handlePush() {
            throw new Error('database path /secret/location failed');
          },
        },
      },
    });
    const response = await service.fetch(webhookRequest());
    expect(response.status).toBe(500);
    expect(await response.text()).not.toContain('/secret/location');
  });

  test('empty bodies return 400', async () => {
    const { service } = makeService();
    const response = await service.fetch(webhookRequest(new Uint8Array()));
    expect(response.status).toBe(400);
  });

  test('declared and actual bodies over the cap return 413', async () => {
    const { service } = makeService({ maxBodyBytes: 8 });
    const declared = {
      url: 'http://127.0.0.1/webhook',
      method: 'POST',
      headers: new Headers({
        'x-hub-signature-256': SIGNATURE,
        'x-github-delivery': DELIVERY_ID,
        'x-github-event': 'push',
        'content-length': '999999',
      }),
      arrayBuffer: async () => new ArrayBuffer(0),
    } as unknown as Request;
    expect((await service.fetch(declared)).status).toBe(413);

    expect((await service.fetch(webhookRequest('0123456789'))).status).toBe(
      413,
    );
  });

  test('close is idempotent', () => {
    let closed = 0;
    const { app, detection } = fakes();
    const service = createPromotionService(
      { port: 8080, webhookSecret: WEBHOOK_SECRET },
      { app, detection, close: () => (closed += 1) },
    );
    service.close();
    service.close();
    expect(closed).toBe(1);
  });
});

// ============================================================================
// Runtime composition
// ============================================================================

function runtimeConfig(
  overrides: Partial<PromotionServiceConfig> = {},
): PromotionServiceConfig {
  return {
    repository: REPOSITORY,
    appId: 12345,
    installationId: 67890,
    privateKeyPem: 'not-a-key',
    webhookSecret: WEBHOOK_SECRET,
    trustedBotUserId: 9001,
    trustedCheckAppId: TRUSTED_CHECK_APP_ID,
    sqlitePath: ':memory:',
    holderId: 'detector-1',
    leaseHolderId: 'gate-1',
    reportTtlMs: 60_000,
    port: 8080,
    candidateBranch: 'dev',
    baseBranch: 'main',
    channel: 'stable',
    enrollmentPath: '/tmp/enrollment.json',
    enrollment: ENROLLMENT,
    enrollmentDigest: sha256Hex(JSON.stringify(ENROLLMENT)),
    derivation: {
      repositoryRoot: process.cwd(),
      metadataPath: 'patches-list.json',
      bundlePath: 'patches-bundle.mpp',
      targetBindingPath: 'tools/insights-review/target-binding.json',
      bundleVersion: '1.2.3',
      promptPath: 'prompts/analyst.md',
      schemaPath: 'insights/schema/contract.schema.json',
      modelConfigPath: 'tools/insights-review/config/model.json',
      policyPath: 'insights/policy/enforcement.json',
      sourceRequiredPaths: ['patches/src/main/kotlin/App.kt'],
      sourceSharedDirectories: ['patches/src/main/kotlin/shared'],
      validatorSourcePaths: [join(import.meta.dir, 'promotion-inputs.ts')],
    },
    intendedUse: 'real-approval',
    reviewProvider: {
      kind: 'omp',
      production: true,
      identityDigest: 'e'.repeat(64),
    },
    deploymentMode: 'single-instance',
    ...overrides,
  };
}

describe('createPromotionRuntime', () => {
  test.each(['revoked', 'changed', 'unreadable', 'symlink'] as const)(
    'latches a %s enrollment until restart',
    async (change) => {
      const fixture = writeFixture();
      const { privateKey } = generateKeyPairSync('rsa', {
        modulusLength: 2048,
      });
      const privateKeyPem = privateKey
        .export({ type: 'pkcs8', format: 'pem' })
        .toString();
      let calls = 0;
      const { app } = fakes({
        app: {
          async ingestReport() {
            calls++;
            throw new Error('reached app');
          },
        },
      });
      const config = loadPromotionServiceConfig(fixture.configPath, {
        env: {},
      });
      const runtime = createPromotionRuntime(
        { ...config, privateKeyPem, sqlitePath: ':memory:' },
        { app },
      );
      const envelope = {
        report: { reportId: `rpt-${'a'.repeat(64)}` },
      } as unknown as Parameters<PromotionServiceApp['ingestReport']>[0];
      try {
        await expect(runtime.app.ingestReport(envelope)).rejects.toThrow(
          'reached app',
        );
        if (change === 'revoked')
          writeFileSync(
            fixture.enrollmentPath,
            JSON.stringify({ ...ENROLLMENT, revokedSignerIds: ['signer-1'] }),
          );
        else if (change === 'changed')
          writeFileSync(
            fixture.enrollmentPath,
            `${JSON.stringify(ENROLLMENT)}\n`,
          );
        else if (change === 'unreadable') rmSync(fixture.enrollmentPath);
        else {
          rmSync(fixture.enrollmentPath);
          symlinkSync(fixture.keyPath, fixture.enrollmentPath);
        }
        await expect(runtime.app.ingestReport(envelope)).rejects.toThrow(
          'PROMOTION_ENROLLMENT_CHANGED',
        );
        rmSync(fixture.enrollmentPath, { force: true });
        writeFileSync(fixture.enrollmentPath, JSON.stringify(ENROLLMENT), {
          mode: 0o600,
        });
        await expect(runtime.app.ingestReport(envelope)).rejects.toThrow(
          'PROMOTION_ENROLLMENT_CHANGED',
        );
        expect(calls).toBe(1);
      } finally {
        runtime.close();
        fixture.cleanup();
      }
    },
  );

  test('returns stored reports idempotently and rechecks after waiting', async () => {
    const { privateKey } = generateKeyPairSync('rsa', { modulusLength: 2048 });
    const pem = privateKey.export({ type: 'pkcs8', format: 'pem' }).toString();
    const reportId = `rpt-${'a'.repeat(64)}`;
    const envelope = {
      report: { reportId },
    } as unknown as Parameters<PromotionServiceApp['ingestReport']>[0];
    const record = {
      reportId,
      reportDigest: promotionReportDigest(envelope.report),
      envelopeDigest: sha256Hex(canonicalJson(envelope)),
    } as PromotionReportRecord;
    let stored = false;
    let revoked = false;
    let ingestCalls = 0;
    const ingestOptions: Array<
      Parameters<PromotionServiceApp['ingestReport']>[1]
    > = [];
    const started = Promise.withResolvers<void>();
    const release = Promise.withResolvers<void>();
    const reconcileStarted = Promise.withResolvers<void>();
    const releaseReconcile = Promise.withResolvers<void>();
    const store = createPromotionStore(':memory:', { enrollment: ENROLLMENT });
    store.getReport = () => (stored ? record : null);
    const { app } = fakes({
      app: {
        verifyIncomingEnvelope() {
          if (revoked) throw new Error('SIGNER_REVOKED');
        },
        async ingestReport(_envelope, options) {
          ingestCalls += 1;
          ingestOptions.push(options);
          started.resolve();
          await release.promise;
          stored = true;
          return record;
        },
        async reconcile() {
          reconcileStarted.resolve();
          await releaseReconcile.promise;
          return gateResult();
        },
      },
    });
    const runtime = createPromotionRuntime(
      runtimeConfig({ privateKeyPem: pem }),
      {
        app,
        store,
        assertEnrollmentCurrent: () => {},
      },
    );
    try {
      const queueRef = 'refs/heads/gh-readonly-queue/main/pr-1-dev';
      const first = runtime.app.ingestReport(envelope, { queueRef });
      await started.promise;
      expect(ingestOptions).toEqual([{ queueRef }]);
      await expect(runtime.app.ingestReport(envelope)).rejects.toThrow(
        'REPORT_INGESTION_IN_PROGRESS',
      );
      release.resolve();
      expect(await first).toBe(record);
      expect(() => runtime.app.verifyIncomingEnvelope(envelope)).not.toThrow();
      expect(await runtime.app.ingestReport(envelope)).toBe(record);
      await expect(
        runtime.app.ingestReport({
          ...envelope,
          signature: { changed: true },
        } as unknown as typeof envelope),
      ).rejects.toThrow('CONFLICTING_REPORT_ENVELOPE');
      revoked = true;
      await expect(runtime.app.ingestReport(envelope)).rejects.toThrow(
        'SIGNER_REVOKED',
      );
      revoked = false;
      expect(ingestCalls).toBe(1);

      stored = false;
      const reconciliation = runtime.app.reconcile();
      await reconcileStarted.promise;
      const queued = runtime.app.ingestReport(envelope);
      stored = true;
      releaseReconcile.resolve();
      await reconciliation;
      expect(await queued).toBe(record);
      expect(ingestCalls).toBe(1);
    } finally {
      release.resolve();
      releaseReconcile.resolve();
      runtime.close();
    }
  });

  test('temporarily throttles failed identical reports and allows recovery', async () => {
    const { privateKey } = generateKeyPairSync('rsa', { modulusLength: 2048 });
    const pem = privateKey.export({ type: 'pkcs8', format: 'pem' }).toString();
    const envelope = {
      report: { reportId: `rpt-${'b'.repeat(64)}` },
    } as unknown as Parameters<PromotionServiceApp['ingestReport']>[0];
    const record = {
      reportId: envelope.report.reportId,
    } as PromotionReportRecord;
    let time = 10_000;
    let attempts = 0;
    const store = createPromotionStore(':memory:', { enrollment: ENROLLMENT });
    const { app } = fakes({
      app: {
        async ingestReport() {
          attempts += 1;
          if (attempts === 1) throw new Error('transient failure');
          return record;
        },
      },
    });
    const runtime = createPromotionRuntime(
      runtimeConfig({ privateKeyPem: pem }),
      {
        app,
        store,
        now: () => time,
        assertEnrollmentCurrent: () => {},
      },
    );
    try {
      await expect(runtime.app.ingestReport(envelope)).rejects.toThrow(
        'transient failure',
      );
      await expect(runtime.app.ingestReport(envelope)).rejects.toThrow(
        'REPORT_RETRY_COOLDOWN',
      );
      expect(attempts).toBe(1);
      time += 2_000;
      expect(await runtime.app.ingestReport(envelope)).toBe(record);
      expect(attempts).toBe(2);
    } finally {
      runtime.close();
    }
  });

  test('fails startup on an invalid App private key', () => {
    expect(() => createPromotionRuntime(runtimeConfig())).toThrow(
      /private key/i,
    );
  });

  test('detection dispatch queues gate reconciliation', async () => {
    const nowMs = Date.parse('2026-12-04T00:00:00.000Z');
    const dev = 'a'.repeat(40);
    const main = 'b'.repeat(40);
    const { privateKey } = generateKeyPairSync('rsa', { modulusLength: 2048 });
    const pem = privateKey.export({ type: 'pkcs8', format: 'pem' }).toString();
    const json = (
      value: unknown,
    ): { status: number; headers: Headers; text(): Promise<string> } => ({
      status: 200,
      headers: new Headers({ 'content-type': 'application/json' }),
      text: async () => JSON.stringify(value),
    });
    const githubFetch: GitHubFetch = async (url) => {
      if (url.endsWith('/access_tokens'))
        return json({
          token: 'ghs_test_token_value',
          expires_at: new Date(nowMs + 3_600_000).toISOString(),
          repositories: [{ full_name: REPOSITORY }],
          permissions: {
            checks: 'write',
            contents: 'read',
            issues: 'write',
            metadata: 'read',
            pull_requests: 'write',
          },
        });
      if (url.includes('/git/ref/heads/dev'))
        return json({
          ref: 'refs/heads/dev',
          node_id: null,
          object: { type: 'commit', sha: dev },
        });
      if (url.includes('/git/ref/heads/main'))
        return json({
          ref: 'refs/heads/main',
          node_id: null,
          object: { type: 'commit', sha: main },
        });
      if (url.includes(`/commits/${dev}`))
        return json({
          sha: dev,
          commit: { message: 'candidate', tree: { sha: 'c'.repeat(40) } },
          parents: [],
        });
      throw new Error(`unexpected GitHub request ${url}`);
    };

    let reconciles = 0;
    const { app } = fakes({
      app: {
        async reconcile() {
          reconciles += 1;
          return gateResult();
        },
      },
    });
    const runtime = createPromotionRuntime(
      runtimeConfig({ privateKeyPem: pem }),
      { githubFetch, now: () => nowMs, app, assertEnrollmentCurrent: () => {} },
    );
    try {
      const body = JSON.stringify({
        ref: 'refs/heads/dev',
        before: dev,
        after: dev,
        created: false,
        deleted: false,
        forced: false,
        repository: { full_name: REPOSITORY },
        sender: { id: 1, login: 'developer', type: 'User' },
      });
      const signature = createHmac('sha256', WEBHOOK_SECRET)
        .update(body)
        .digest('hex');
      const outcome = await runtime.detection.handlePush({
        headers: {
          'x-github-delivery': DELIVERY_ID,
          'x-github-event': 'push',
          'x-hub-signature-256': `sha256=${signature}`,
        },
        rawBody: body,
      });
      expect(outcome.status).toBe('dispatched');
      await Bun.sleep(10);
      expect(reconciles).toBe(1);
    } finally {
      runtime.close();
    }
  });

  test('exclusive writer lock rejects another runtime until close', () => {
    const directory = mkdtempSync(join(tmpdir(), 'promotion-lock-'));
    const { privateKey } = generateKeyPairSync('rsa', { modulusLength: 2048 });
    const privateKeyPem = privateKey
      .export({ type: 'pkcs8', format: 'pem' })
      .toString();
    const config = runtimeConfig({
      privateKeyPem,
      sqlitePath: join(directory, 'store.sqlite'),
    });
    try {
      const first = createPromotionRuntime(config);
      try {
        expect(() => createPromotionRuntime(config)).toThrow(
          /writer lock unavailable/,
        );
      } finally {
        first.close();
      }
      const second = createPromotionRuntime(config);
      second.close();
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });
  test('constructs the real client, store, app and detection scheduler', () => {
    const { privateKey } = generateKeyPairSync('rsa', {
      modulusLength: 2048,
    });
    const pem = privateKey.export({ type: 'pkcs8', format: 'pem' }).toString();
    const runtime = createPromotionRuntime(
      runtimeConfig({ privateKeyPem: pem }),
      { now: () => 0 },
    );
    try {
      expect(runtime.github.repository).toBe(REPOSITORY);
      expect(runtime.app).toBeDefined();
      expect(runtime.detection).toBeDefined();
    } finally {
      runtime.close();
    }
  });
});

// ============================================================================
// Prerequisites, publication serialization and current state
// ============================================================================

const CHECK_SHA = 'a'.repeat(40);

function checkRun(overrides: Partial<GitHubCheckRun> = {}): GitHubCheckRun {
  return {
    id: 1,
    name: PROMOTION_REQUIRED_CHECK_NAME,
    headSha: CHECK_SHA,
    status: 'completed',
    conclusion: 'success',
    htmlUrl: 'https://example.test/check',
    appId: TRUSTED_CHECK_APP_ID,
    output: null,
    ...overrides,
  };
}

function prerequisiteInput() {
  return {
    repository: REPOSITORY,
    candidateBranch: 'dev',
    candidateRevision: CHECK_SHA,
    baseBranch: 'main',
    baseRevision: 'b'.repeat(40),
    reportId: null,
  } as const;
}

describe('createPromotionPrerequisiteResolver', () => {
  test('requires a completed successful Test & Build Gate', async () => {
    const resolver = createPromotionPrerequisiteResolver(
      {
        async listCheckRuns() {
          return [checkRun()];
        },
      },
      TRUSTED_CHECK_APP_ID,
    );
    const values = await resolver(prerequisiteInput());
    expect(values).toEqual([
      { name: PROMOTION_REQUIRED_CHECK_NAME, status: 'success' },
    ]);
  });

  test('includes Insights Verification only when present and successful', async () => {
    const resolver = createPromotionPrerequisiteResolver(
      {
        async listCheckRuns() {
          return [
            checkRun(),
            checkRun({
              id: 2,
              name: PROMOTION_VERIFICATION_CHECK_NAME,
              conclusion: 'success',
            }),
          ];
        },
      },
      TRUSTED_CHECK_APP_ID,
    );
    const values = await resolver(prerequisiteInput());
    expect(values.map((entry) => entry.name)).toEqual([
      PROMOTION_REQUIRED_CHECK_NAME,
      PROMOTION_VERIFICATION_CHECK_NAME,
    ]);
    expect(values.every((entry) => entry.status === 'success')).toBe(true);
  });

  test('fails closed on missing, pending, failed, wrong-SHA or API error', async () => {
    const cases = [
      {
        runs: [] as GitHubCheckRun[],
        expected: 'failure',
      },
      {
        runs: [checkRun({ status: 'in_progress', conclusion: null })],
        expected: 'pending',
      },
      {
        runs: [checkRun({ conclusion: 'failure' })],
        expected: 'failure',
      },
      {
        runs: [checkRun({ headSha: 'c'.repeat(40) })],
        expected: 'failure',
      },
    ] as const;
    for (const entry of cases) {
      const resolver = createPromotionPrerequisiteResolver(
        {
          async listCheckRuns() {
            return entry.runs;
          },
        },
        TRUSTED_CHECK_APP_ID,
      );
      const values = await resolver(prerequisiteInput());
      expect(values[0]?.status).toBe(entry.expected);
    }
    const failing = createPromotionPrerequisiteResolver(
      {
        async listCheckRuns() {
          throw new Error('API unavailable');
        },
      },
      TRUSTED_CHECK_APP_ID,
    );
    expect((await failing(prerequisiteInput()))[0]?.status).toBe('failure');
  });

  test('uses the newest check run for a repeated name', async () => {
    const resolver = createPromotionPrerequisiteResolver(
      {
        async listCheckRuns() {
          return [
            checkRun({ id: 1, conclusion: 'failure' }),
            checkRun({ id: 9, conclusion: 'success' }),
          ];
        },
      },
      TRUSTED_CHECK_APP_ID,
    );
    expect((await resolver(prerequisiteInput()))[0]?.status).toBe('success');
  });

  test('ignores a newer same-name success from an untrusted app', async () => {
    const resolver = createPromotionPrerequisiteResolver(
      {
        async listCheckRuns() {
          return [
            checkRun({ conclusion: 'failure' }),
            checkRun({ id: 9, appId: 999 }),
          ];
        },
      },
      TRUSTED_CHECK_APP_ID,
    );
    expect(await resolver(prerequisiteInput())).toEqual([
      {
        name: PROMOTION_REQUIRED_CHECK_NAME,
        status: 'failure',
        details: 'CHECK_CONCLUSION_FAILURE',
      },
    ]);
  });

  test('rejects a check without the trusted producer', async () => {
    for (const appId of [null, 999]) {
      const resolver = createPromotionPrerequisiteResolver(
        {
          async listCheckRuns() {
            return [checkRun({ appId })];
          },
        },
        TRUSTED_CHECK_APP_ID,
      );
      expect(await resolver(prerequisiteInput())).toEqual([
        {
          name: PROMOTION_REQUIRED_CHECK_NAME,
          status: 'failure',
          details: 'CHECK_MISSING',
        },
      ]);
    }
  });

  test('ignores wrong-SHA checks from an untrusted app', async () => {
    const resolver = createPromotionPrerequisiteResolver(
      {
        async listCheckRuns() {
          return [
            checkRun(),
            checkRun({ id: 2, appId: 999, headSha: 'c'.repeat(40) }),
          ];
        },
      },
      TRUSTED_CHECK_APP_ID,
    );
    expect(await resolver(prerequisiteInput())).toEqual([
      { name: PROMOTION_REQUIRED_CHECK_NAME, status: 'success' },
    ]);
  });

  test('rejects an invalid trusted producer when constructing the resolver', () => {
    expect(() =>
      createPromotionPrerequisiteResolver(
        {
          async listCheckRuns() {
            return [];
          },
        },
        0,
      ),
    ).toThrow();
  });

  test('does not let an untrusted verification success override a trusted failure', async () => {
    const resolver = createPromotionPrerequisiteResolver(
      {
        async listCheckRuns() {
          return [
            checkRun(),
            checkRun({
              id: 2,
              name: PROMOTION_VERIFICATION_CHECK_NAME,
              conclusion: 'failure',
            }),
            checkRun({
              id: 3,
              name: PROMOTION_VERIFICATION_CHECK_NAME,
              appId: 999,
            }),
          ];
        },
      },
      TRUSTED_CHECK_APP_ID,
    );
    expect((await resolver(prerequisiteInput()))[1]).toEqual({
      name: PROMOTION_VERIFICATION_CHECK_NAME,
      status: 'failure',
      details: 'CHECK_CONCLUSION_FAILURE',
    });
  });
});

describe('createSingleProcessPublicationWriter', () => {
  test('serializes overlapping publications in call order', async () => {
    const writer = createSingleProcessPublicationWriter();
    const events: string[] = [];
    const held = Promise.withResolvers<void>();
    const first = writer.serialize(async () => {
      events.push('first-start');
      await held.promise;
      events.push('first-end');
    });
    const second = writer.serialize(async () => {
      events.push('second-start');
      events.push('second-end');
    });
    await Bun.sleep(1);
    expect(events).toEqual(['first-start']);
    held.resolve();
    await Promise.all([first, second]);
    expect(events).toEqual([
      'first-start',
      'first-end',
      'second-start',
      'second-end',
    ]);
  });

  test('continues the queue after a failed publication', async () => {
    const writer = createSingleProcessPublicationWriter();
    await expect(
      writer.serialize(async () => {
        throw new Error('publication failed');
      }),
    ).rejects.toThrow('publication failed');
    await expect(writer.serialize(async () => 'next')).resolves.toBe('next');
  });
});

describe('createPromotionCurrentStateResolver', () => {
  const digest = (label: string): string => sha256Hex(`fixture:${label}`);
  const DEV = 'a'.repeat(40);
  const MAIN = 'b'.repeat(40);
  const target = {
    repository: REPOSITORY,
    candidateBranch: 'dev',
    baseBranch: 'main',
    channel: 'stable',
  } as const;
  const inputs: PromotionInput[] = [
    { path: 'prompt.md', kind: 'prompt', sha256: digest('prompt') },
    { path: 'schema.json', kind: 'schema', sha256: digest('schema') },
    {
      path: 'model.json',
      kind: 'model-config',
      sha256: digest('model'),
    },
    { path: 'policy.json', kind: 'policy', sha256: digest('policy') },
    { path: 'App.kt', kind: 'source', sha256: digest('source') },
  ];
  const validation: PromotionValidationResult = {
    status: 'passed',
    validatorVersion: 'validator-1',
    validatorDigest: digest('validator'),
    resultDigest: digest('result'),
  };
  const validator: SynchronousPromotionValidatorAdapter = {
    version: 'validator-1',
    digest: digest('validator'),
    validate: () => validation,
  };
  const derived = {
    target,
    candidateRevision: DEV,
    buildOrigin: 'attested',
    baseRevision: MAIN,
    inputs,
    metadata: {
      path: 'patches-list.json',
      sha256: digest('metadata'),
      version: '1.2.3',
    },
    bundle: {
      path: 'patches-bundle.json',
      version: '1.2.3',
      sha256: digest('bundle'),
    },
    targetBinding: { path: 'binding.json', sha256: digest('binding') },
    sourceClosure: {
      paths: [],
      fingerprint: digest('closure'),
      provenance: 'trusted-read-only-resolver',
      completeness: 'unverified',
    },
  } as unknown as DerivedPromotionCandidateInputs;
  const config = runtimeConfig();

  function writeSignedBuild(
    root: string,
    directoryRevision: string,
    privateKey: KeyObject,
    statementRevision = directoryRevision,
    statementTarget: PromotionTarget = target,
  ) {
    const directory = join(root, directoryRevision);
    mkdirSync(directory, { mode: 0o700 });
    const bundle = Buffer.from([0x50, 0x4b, 0x03, 0x04, 0x01]);
    const metadata = Buffer.from(JSON.stringify({ version: '1.2.3' }));
    const binding = Buffer.from(
      JSON.stringify({
        channel: statementTarget.channel,
        metadataSha256: sha256Hex(metadata),
        metadataVersion: '1.2.3',
      }),
    );
    const statement = {
      schemaVersion: 1,
      target: statementTarget,
      candidateRevision: statementRevision,
      bundle: {
        path: 'patches.mpp',
        version: '1.2.3',
        sha256: sha256Hex(bundle),
      },
      metadata: { path: 'patches-list.json', sha256: sha256Hex(metadata) },
      targetBinding: { path: 'binding.json', sha256: sha256Hex(binding) },
    };
    const signature = sign(
      null,
      Buffer.from(
        PROMOTION_BUILD_ATTESTATION_DOMAIN + canonicalJson(statement),
      ),
      privateKey,
    ).toString('base64');
    for (const [name, bytes] of [
      ['statement.json', JSON.stringify(statement)],
      ['signature.txt', signature],
      ['bundle.mpp', bundle],
      ['metadata.json', metadata],
      ['binding.json', binding],
    ] as const)
      writeFileSync(join(directory, name), bytes, { mode: 0o600 });
  }

  function reportFor(overrides: Record<string, unknown> = {}) {
    return buildPromotionReport({
      target,
      candidateRevision: DEV,
      baseRevision: MAIN,
      intendedUse: 'real-approval',
      reviewProvider: config.reviewProvider,
      relevantInputs: inputs,
      metadata: {
        path: derived.metadata.path,
        sha256: derived.metadata.sha256,
      },
      bundle: {
        version: derived.bundle.version,
        sha256: derived.bundle.sha256,
      },
      targetFingerprint: derived.targetBinding.sha256,
      sourceClosure: {
        revision: DEV,
        fingerprint: derived.sourceClosure.fingerprint,
        completeness: 'unverified',
      },
      validation,
      evidenceDigest: digest('evidence'),
      engine: { version: 'engine-1', digest: digest('engine') },
      promptPolicyDigest: digest('prompt'),
      schemaPolicyDigest: digest('schema'),
      modelConfigDigest: digest('model'),
      enforcementPolicyDigest: digest('policy'),
      research: {
        status: 'completed',
        agent: 'fixture',
        result: 'Fixture research.',
        verdictRefs: [],
      },
      createdAtIso: '2026-12-03T00:00:00Z',
      expiresAtIso: '2026-12-04T00:00:00Z',
      ...overrides,
    });
  }

  function recordFor(
    report: ReturnType<typeof reportFor>,
  ): PromotionReportRecord {
    return {
      reportId: report.reportId,
      reportDigest: digest('report'),
      envelopeDigest: digest('envelope'),
      reviewedRelevantInputFingerprint: report.reviewedRelevantInputFingerprint,
      target: report.target,
      candidateRevision: report.candidateRevision,
      baseRevision: report.baseRevision,
      status: 'current',
      statusReason: 'CURRENT',
      createdAtIso: report.createdAtIso,
      expiresAtIso: report.expiresAtIso,
      createdAtMs: 1,
      expiresAtMs: 2,
      envelope: {} as PromotionReportRecord['envelope'],
      report,
    };
  }

  function resolverFor(record: PromotionReportRecord) {
    return createPromotionCurrentStateResolver(config, {
      validator,
      getReport: (reportId) => (reportId === record.reportId ? record : null),
      listReports: () => [record],
      deriveInputs: () => derived,
    });
  }
  test('reloads revision-scoped protected artifact bytes and rejects symlinks', async () => {
    const directory = mkdtempSync(join(tmpdir(), 'promotion-artifacts-'));
    const revisionDirectory = join(directory, DEV);
    mkdirSync(revisionDirectory, { mode: 0o700 });
    const { publicKey, privateKey } = generateKeyPairSync('ed25519');
    writeSignedBuild(directory, MAIN, privateKey);
    for (const [name, contents] of [
      ['statement.json', '{}'],
      ['signature.txt', 'signature'],
      ['bundle.mpp', 'bundle-one'],
      ['metadata.json', '{}'],
      ['binding.json', '{}'],
    ])
      writeFileSync(join(revisionDirectory, name), contents, { mode: 0o600 });
    const record = recordFor(reportFor());
    const snapshots: string[] = [];
    const resolver = createPromotionCurrentStateResolver(
      runtimeConfig({
        buildArtifactDirectory: directory,
        buildEnrollment: {
          target,
          publicKeyPem: publicKey.export({ type: 'spki', format: 'pem' }),
        },
      }),
      {
        validator,
        getReport: () => record,
        listReports: () => [record],
        deriveInputs: (options) => {
          snapshots.push(
            Buffer.from(options.buildArtifacts!.bundleBytes).toString(),
          );
          return derived;
        },
      },
    );
    const input = {
      repository: REPOSITORY,
      candidateBranch: 'dev',
      candidateRevision: DEV,
      baseBranch: 'main',
      baseRevision: MAIN,
      reportId: record.reportId,
    };
    try {
      await resolver(input);
      writeFileSync(join(revisionDirectory, 'bundle.mpp'), 'bundle-two');
      await resolver(input);
      expect(snapshots).toEqual(['bundle-one', 'bundle-two']);
      rmSync(join(revisionDirectory, 'binding.json'));
      symlinkSync(
        join(revisionDirectory, 'metadata.json'),
        join(revisionDirectory, 'binding.json'),
      );
      await expect(resolver(input)).rejects.toThrow();
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });

  test('rejects missing, mismatched, or tampered base packages', async () => {
    const directory = mkdtempSync(join(tmpdir(), 'promotion-base-artifacts-'));
    const { publicKey, privateKey } = generateKeyPairSync('ed25519');
    writeSignedBuild(directory, DEV, privateKey);
    const record = recordFor(reportFor());
    let derivedCalls = 0;
    const resolver = createPromotionCurrentStateResolver(
      runtimeConfig({
        buildArtifactDirectory: directory,
        buildEnrollment: {
          target,
          publicKeyPem: publicKey.export({ type: 'spki', format: 'pem' }),
        },
      }),
      {
        validator,
        getReport: () => record,
        listReports: () => [record],
        deriveInputs: () => {
          derivedCalls++;
          return derived;
        },
      },
    );
    const input = {
      repository: REPOSITORY,
      candidateBranch: 'dev',
      candidateRevision: DEV,
      baseBranch: 'main',
      baseRevision: MAIN,
      reportId: record.reportId,
    };
    const replaceBase = (
      revision: string,
      baseTarget: PromotionTarget = target,
    ) => {
      rmSync(join(directory, MAIN), { recursive: true, force: true });
      writeSignedBuild(directory, MAIN, privateKey, revision, baseTarget);
    };
    try {
      await expect(resolver(input)).rejects.toThrow();
      replaceBase(DEV);
      await expect(resolver(input)).rejects.toThrow('revision');
      replaceBase(MAIN, { ...target, repository: 'other/repo' });
      await expect(resolver(input)).rejects.toThrow('target');
      replaceBase(MAIN);
      writeFileSync(
        join(directory, MAIN, 'signature.txt'),
        Buffer.alloc(64).toString('base64'),
      );
      await expect(resolver(input)).rejects.toThrow('signature');
      replaceBase(MAIN);
      writeFileSync(
        join(directory, MAIN, 'metadata.json'),
        '{"version":"changed"}',
      );
      await expect(resolver(input)).rejects.toThrow('bytes');
      replaceBase(MAIN);
      writeFileSync(join(directory, MAIN, 'bundle.mpp'), 'altered');
      await expect(resolver(input)).rejects.toThrow('bytes');
      replaceBase(MAIN);
      writeFileSync(join(directory, MAIN, 'binding.json'), '{}');
      await expect(resolver(input)).rejects.toThrow('bytes');
      expect(derivedCalls).toBe(0);
      replaceBase(MAIN);
      await resolver(input);
      expect(derivedCalls).toBe(1);
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });

  test('preserves no-delta and moved-ref rejection with a signed base package', async () => {
    const directory = mkdtempSync(join(tmpdir(), 'promotion-refs-'));
    const checkout = join(directory, 'checkout');
    const artifacts = join(directory, 'artifacts');
    mkdirSync(checkout, { mode: 0o700 });
    mkdirSync(artifacts, { mode: 0o700 });
    const git = (...args: string[]) =>
      execFileSync('git', args, { cwd: checkout, stdio: 'pipe' })
        .toString()
        .trim();
    try {
      git('init', '-q', '-b', 'fixture');
      git('config', 'user.name', 'Fixture');
      git('config', 'user.email', 'fixture@example.invalid');
      writeFileSync(join(checkout, 'file.txt'), 'base');
      git('add', 'file.txt');
      git('commit', '-qm', 'base');
      const base = git('rev-parse', 'HEAD');
      git('branch', '-f', 'main', base);
      git('branch', '-f', 'dev', base);
      const { publicKey, privateKey } = generateKeyPairSync('ed25519');
      writeSignedBuild(artifacts, base, privateKey);
      const resolver = createPromotionCurrentStateResolver(
        runtimeConfig({
          buildArtifactDirectory: artifacts,
          buildEnrollment: {
            target,
            publicKeyPem: publicKey.export({ type: 'spki', format: 'pem' }),
          },
          derivation: { ...config.derivation, repositoryRoot: checkout },
        }),
        { validator, getReport: () => null, listReports: () => [] },
      );
      const input = {
        repository: REPOSITORY,
        candidateBranch: 'dev',
        candidateRevision: base,
        baseBranch: 'main',
        baseRevision: base,
        reportId: null,
      };
      await expect(resolver(input)).rejects.toMatchObject({
        code: 'NO_CANDIDATE_DELTA',
      });
      writeFileSync(join(checkout, 'file.txt'), 'next');
      git('add', 'file.txt');
      git('commit', '-qm', 'next');
      const next = git('rev-parse', 'HEAD');
      git('branch', '-f', 'main', next);
      await expect(resolver(input)).rejects.toMatchObject({
        code: 'REF_MOVED',
      });
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });

  test('production resolution fails closed without an attested build package', async () => {
    let derivedCalled = false;
    const resolver = createPromotionCurrentStateResolver(config, {
      getReport: () => null,
      listReports: () => [],
      deriveInputs: () => {
        derivedCalled = true;
        return derived;
      },
    });
    await expect(
      resolver({
        repository: REPOSITORY,
        candidateBranch: 'dev',
        candidateRevision: DEV,
        baseBranch: 'main',
        baseRevision: MAIN,
        reportId: null,
      }),
    ).rejects.toThrow('PROMOTION_BUILD_ARTIFACTS_UNAVAILABLE');
    expect(derivedCalled).toBe(false);
  });

  test('derives the pinned current state from trusted inputs', async () => {
    const record = recordFor(reportFor());
    const resolver = resolverFor(record);
    const current = await resolver({
      repository: REPOSITORY,
      candidateBranch: 'dev',
      candidateRevision: DEV,
      baseBranch: 'main',
      baseRevision: MAIN,
      reportId: record.reportId,
    });
    expect(current.target).toEqual(target);
    expect(current.intendedUse).toBe('real-approval');
    expect(current.reviewProvider).toEqual(config.reviewProvider);
    expect(current.relevantInputFingerprint).toBe(
      record.report.relevantInputFingerprint,
    );
    expect(current.reviewedRelevantInputFingerprint).toBe(
      record.report.reviewedRelevantInputFingerprint,
    );
  });

  test('resolves an unpersisted report only after independently matching it', async () => {
    const report = reportFor();
    const resolver = createPromotionCurrentStateResolver(config, {
      validator,
      getReport: () => {
        throw new Error('unexpected stored report lookup');
      },
      listReports: () => {
        throw new Error('unexpected stored report listing');
      },
      deriveInputs: () => derived,
    });
    const input = {
      repository: REPOSITORY,
      candidateBranch: 'dev',
      candidateRevision: DEV,
      baseBranch: 'main',
      baseRevision: MAIN,
      reportId: report.reportId,
      incomingReport: report,
    };
    const current = await resolver(input);
    expect(current?.reviewedRelevantInputFingerprint).toBe(
      report.reviewedRelevantInputFingerprint,
    );
    await expect(resolver({ ...input, reportId: 'rpt-other' })).rejects.toThrow(
      'PROMOTION_REPORT_ID_MISMATCH',
    );
    const mismatch = reportFor({
      metadata: { path: derived.metadata.path, sha256: digest('different') },
    });
    await expect(
      resolver({
        ...input,
        reportId: mismatch.reportId,
        incomingReport: mismatch,
      }),
    ).rejects.toThrow();
  });

  test('rejects a report whose provider or derived inputs differ', async () => {
    const providerMismatch = recordFor(
      reportFor({
        reviewProvider: {
          kind: 'omp',
          production: true,
          identityDigest: digest('other-provider'),
        },
      }),
    );
    await expect(
      resolverFor(providerMismatch)({
        repository: REPOSITORY,
        candidateBranch: 'dev',
        candidateRevision: DEV,
        baseBranch: 'main',
        baseRevision: MAIN,
        reportId: providerMismatch.reportId,
      }),
    ).rejects.toThrow('PROMOTION_REVIEW_PROVIDER_MISMATCH');

    const inputMismatch = recordFor(
      reportFor({
        metadata: {
          path: derived.metadata.path,
          sha256: digest('different-metadata'),
        },
      }),
    );
    await expect(
      resolverFor(inputMismatch)({
        repository: REPOSITORY,
        candidateBranch: 'dev',
        candidateRevision: DEV,
        baseBranch: 'main',
        baseRevision: MAIN,
        reportId: inputMismatch.reportId,
      }),
    ).rejects.toThrow();
  });

  test('rejects a missing report instead of inventing state', async () => {
    const resolver = createPromotionCurrentStateResolver(config, {
      validator,
      getReport: () => null,
      listReports: () => [],
      deriveInputs: () => derived,
    });
    await expect(
      resolver({
        repository: REPOSITORY,
        candidateBranch: 'dev',
        candidateRevision: DEV,
        baseBranch: 'main',
        baseRevision: MAIN,
        reportId: null,
      }),
    ).rejects.toThrow('PROMOTION_REPORT_MISSING');
  });
});

// ============================================================================
// CLI
// ============================================================================

function fakeRuntime(
  result: PromotionGateResult = gateResult({ ok: true, gateStatus: 'success' }),
): {
  runtime: PromotionServiceRuntime;
  closes: () => number;
} {
  let closes = 0;
  const { app, detection } = fakes({
    app: {
      async revalidate() {
        return result;
      },
    },
  });
  const service = createPromotionService(
    { port: 8080, webhookSecret: WEBHOOK_SECRET },
    { app, detection, close: () => (closes += 1) },
  );
  const runtime: PromotionServiceRuntime = {
    config: runtimeConfig(),
    store: {} as PromotionStore,
    github: {} as GitHubPromotionClient,
    app,
    detection,
    service,
    close: () => service.close(),
  };
  return { runtime, closes: () => closes };
}

describe('runPromotionServiceCli', () => {
  test('prints usage for help and returns 0', async () => {
    let out = '';
    const code = await runPromotionServiceCli(['--help'], {
      stdout: (message) => (out += message),
      stderr: () => {},
    });
    expect(code).toBe(0);
    expect(out).toContain('Usage:');
    expect(out).toContain('rmdir refuses a non-empty directory');
    expect(out).toContain('<sqlitePath>.promotion-writer-lock');
    expect(out).toContain('stop and confirm termination of every writer');
  });

  test('rejects missing and unknown commands', async () => {
    for (const argv of [
      [],
      ['run', '--config', 'x'],
      ['serve'],
      ['serve', '--bad'],
    ]) {
      const code = await runPromotionServiceCli(argv, {
        stdout: () => {},
        stderr: () => {},
      });
      expect(code).toBe(2);
    }
  });

  test('maps startup failures to exit code 2', async () => {
    let error = '';
    const code = await runPromotionServiceCli(
      ['revalidate', '--config', 'config.json'],
      {
        stdout: () => {},
        stderr: (message) => (error += message),
        loadConfig() {
          throw new Error('bad mode');
        },
      },
    );
    expect(code).toBe(2);
    expect(error).toContain('bad mode');
  });

  test('revalidate returns 0 when the gate succeeds', async () => {
    const { runtime, closes } = fakeRuntime();
    let out = '';
    const code = await runPromotionServiceCli(
      ['revalidate', '--config', 'config.json'],
      {
        stdout: (message) => (out += message),
        stderr: () => {},
        loadConfig: () => runtime.config,
        createRuntime: () => runtime,
      },
    );
    expect(code).toBe(0);
    expect(JSON.parse(out)).toMatchObject({ ok: true, status: 'success' });
    expect(closes()).toBe(1);
  });

  test('revalidate returns 1 when the gate fails closed', async () => {
    const { runtime } = fakeRuntime(gateResult({ reason: 'REPORT_MISSING' }));
    const code = await runPromotionServiceCli(
      ['revalidate', '--config', 'config.json'],
      {
        stdout: () => {},
        stderr: () => {},
        loadConfig: () => runtime.config,
        createRuntime: () => runtime,
      },
    );
    expect(code).toBe(1);
  });

  test('serve starts, waits for shutdown and stops cleanly', async () => {
    const { runtime, closes } = fakeRuntime();
    let stopped = 0;
    const handle: PromotionServerHandle = {
      port: 8080,
      stop: () => {
        stopped += 1;
      },
    };
    let listening = false;
    const code = await runPromotionServiceCli(
      ['serve', '--config', 'config.json'],
      {
        stdout: (message) => {
          if (message.includes('listening')) listening = true;
        },
        stderr: () => {},
        loadConfig: () => runtime.config,
        createRuntime: () => runtime,
        serve: () => handle,
        waitForShutdown: async () => {},
      },
    );
    expect(code).toBe(0);
    expect(listening).toBe(true);
    expect(stopped).toBe(1);
    expect(closes()).toBe(1);
  });

  test('startup recovery failure is observable and shutdown waits for it', async () => {
    const { runtime } = fakeRuntime();
    const { promise, resolve } = Promise.withResolvers<PromotionGateResult>();
    let started = 0;
    let error = '';
    runtime.app.revalidate = () => {
      started += 1;
      return promise;
    };
    let stopped = false;
    const run = runPromotionServiceCli(['serve', '--config', 'config.json'], {
      stdout: () => {},
      stderr: (message) => {
        error += message;
      },
      loadConfig: () => runtime.config,
      createRuntime: () => runtime,
      serve: () => ({
        port: 8080,
        stop: () => {
          stopped = true;
        },
      }),
      waitForShutdown: async () => {},
    });
    await Promise.resolve();
    expect(started).toBe(1);
    resolve(gateResult({ reason: 'PUBLICATION_FAILED' }));
    expect(await run).toBe(1);
    expect(stopped).toBe(true);
    expect(error).toContain('PUBLICATION_FAILED');
  });

  test('periodic recovery skips overlap, retries and cancels on shutdown', async () => {
    const { runtime } = fakeRuntime();
    const first = Promise.withResolvers<PromotionGateResult>();
    const shutdown = Promise.withResolvers<void>();
    let tick: (() => void) | undefined;
    let calls = 0;
    let cancelled = false;
    runtime.app.revalidate = () => {
      calls += 1;
      return calls === 1
        ? first.promise
        : Promise.resolve(gateResult({ ok: true, gateStatus: 'success' }));
    };
    const run = runPromotionServiceCli(['serve', '--config', 'config.json'], {
      stdout: () => {},
      stderr: () => {},
      loadConfig: () => runtime.config,
      createRuntime: () => runtime,
      serve: () => ({ port: 8080, stop: () => {} }),
      waitForShutdown: () => shutdown.promise,
      scheduleRecovery: (callback) => {
        tick = callback;
        return () => {
          cancelled = true;
        };
      },
    });
    tick!();
    expect(calls).toBe(1);
    first.resolve(gateResult({ reason: 'PUBLICATION_FAILED' }));
    await first.promise;
    await Promise.resolve();
    await Promise.resolve();
    tick!();
    expect(calls).toBe(2);
    shutdown.resolve();
    expect(await run).toBe(0);
    expect(cancelled).toBe(true);
  });

  test('ingest forwards only a validated queue ref to the app', async () => {
    const directory = realpathSync(mkdtempSync(join(tmpdir(), 'prq-')));
    const reportPath = join(directory, 'report.json');
    writeFileSync(reportPath, '{"value":"valid"}', { mode: 0o600 });
    const { runtime } = fakeRuntime();
    const queueRef = 'refs/heads/gh-readonly-queue/main/pr-42-feature';
    const seen: Array<Parameters<PromotionServiceApp['ingestReport']>[1]> = [];
    runtime.app.ingestReport = async (_envelope, options) => {
      seen.push(options);
      return { reportId: 'rpt-cli' } as PromotionReportRecord;
    };
    const run = (queueRefValue?: string) =>
      runPromotionServiceCli(
        [
          'ingest',
          '--config',
          'config',
          '--report',
          reportPath,
          ...(queueRefValue === undefined
            ? []
            : ['--queue-ref', queueRefValue]),
        ],
        {
          stdout: () => {},
          stderr: () => {},
          loadConfig: () => runtime.config,
          createRuntime: () => runtime,
        },
      );
    try {
      expect(await run(queueRef)).toBe(0);
      expect(seen).toEqual([{ queueRef }]);
      expect(await run()).toBe(0);
      expect(seen[1]).toBeUndefined();
      expect(await run('refs/heads/dev')).toBe(2);
      expect(await run('refs/heads/gh-readonly-queue/dev/pr-1-dev')).toBe(2);
      expect(seen).toHaveLength(2);
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });

  test('local handoff forwards reports to the service and fails closed on unsafe paths', async () => {
    const directory = realpathSync(mkdtempSync(join(tmpdir(), 'ph-')));
    const sqlitePath = join(directory, 'db');
    const lockPath = `${sqlitePath}.promotion-writer-lock`;
    const reportPath = join(directory, 'report.json');
    const socketPath = join(lockPath, 'report.sock');
    mkdirSync(lockPath, { mode: 0o700 });
    const { runtime: original } = fakeRuntime();
    const runtime = { ...original, config: { ...original.config, sqlitePath } };
    let attempts = 0;
    const seenQueueRefs: Array<string | undefined> = [];
    runtime.app.ingestReport = async (envelope, options) => {
      attempts += 1;
      seenQueueRefs.push(options?.queueRef);
      if (
        !envelope ||
        typeof envelope !== 'object' ||
        !('value' in envelope) ||
        envelope.value !== 'valid'
      )
        throw new Error('invalid envelope');
      return { reportId: 'rpt-valid' } as PromotionReportRecord;
    };
    const ready = Promise.withResolvers<void>();
    const shutdown = Promise.withResolvers<void>();
    const service = runPromotionServiceCli(['serve', '--config', 'config'], {
      stdout: (message) => {
        if (message.includes('listening')) ready.resolve();
      },
      stderr: () => {},
      loadConfig: () => runtime.config,
      createRuntime: () => runtime,
      serve: () => ({ port: 8080, stop: () => {} }),
      waitForShutdown: () => shutdown.promise,
      scheduleRecovery: () => () => {},
    });
    const ingest = () =>
      runPromotionServiceCli(
        ['ingest', '--config', 'config', '--report', reportPath],
        {
          stdout: () => {},
          stderr: () => {},
          loadConfig: () => runtime.config,
          createRuntime: () => {
            throw new Error('must not open a second writer');
          },
        },
      );
    const queueRef = 'refs/heads/gh-readonly-queue/main/pr-42-feature';
    const ingestQueue = () =>
      runPromotionServiceCli(
        [
          'ingest',
          '--config',
          'config',
          '--report',
          reportPath,
          '--queue-ref',
          queueRef,
        ],
        {
          stdout: () => {},
          stderr: () => {},
          loadConfig: () => runtime.config,
          createRuntime: () => {
            throw new Error('must not open a second writer');
          },
        },
      );
    try {
      await ready.promise;
      writeFileSync(reportPath, '{"value":"valid"}', { mode: 0o600 });
      expect(await ingest()).toBe(0);
      expect(await ingest()).toBe(0);
      expect(attempts).toBe(2);
      expect(await ingestQueue()).toBe(0);
      expect(attempts).toBe(3);
      expect(seenQueueRefs).toEqual([undefined, undefined, queueRef]);
      writeFileSync(reportPath, '{"value":"invalid"}');
      expect(await ingest()).toBe(2);
      writeFileSync(reportPath, '{');
      expect(await ingest()).toBe(2);
      expect(attempts).toBe(4);
      chmodSync(reportPath, 0o644);
      expect(await ingest()).toBe(2);
      chmodSync(reportPath, 0o600);
      chmodSync(socketPath, 0o666);
      expect(await ingest()).toBe(2);
      chmodSync(socketPath, 0o600);
      chmodSync(lockPath, 0o755);
      expect(await ingest()).toBe(2);
      chmodSync(lockPath, 0o700);
      const alias = join(directory, 'alias');
      symlinkSync(directory, alias);
      expect(
        await runPromotionServiceCli(
          ['ingest', '--config', 'config', '--report', reportPath],
          {
            stdout: () => {},
            stderr: () => {},
            loadConfig: () => ({
              ...runtime.config,
              sqlitePath: join(alias, 'db'),
            }),
          },
        ),
      ).toBe(2);
    } finally {
      shutdown.resolve();
      await service;
      expect(await ingest()).toBe(2);
      rmSync(directory, { recursive: true, force: true });
    }
  });

  test('submit-only group socket needs neither service config nor database access', async () => {
    const parent = realpathSync(mkdtempSync(join(tmpdir(), 'pg-')));
    chmodSync(parent, 0o711);
    const directory = join(parent, 'handoff');
    const socket = join(directory, 'report.sock');
    const report = join(parent, 'report.json');
    const secret = join(parent, 'secret');
    writeFileSync(report, '{"value":"valid"}', { mode: 0o600 });
    writeFileSync(secret, 'private', { mode: 0o600 });
    const { runtime: original } = fakeRuntime();
    const runtime = {
      ...original,
      config: {
        ...original.config,
        handoffDirectory: directory,
        handoffGroupId: process.getgid!(),
      },
    };
    let received = 0;
    runtime.app.ingestReport = async () => {
      received += 1;
      return { reportId: 'rpt-group' } as PromotionReportRecord;
    };
    const ready = Promise.withResolvers<void>();
    const shutdown = Promise.withResolvers<void>();
    const service = runPromotionServiceCli(['serve', '--config', 'service'], {
      stdout: (message) => {
        if (message.includes('listening')) ready.resolve();
      },
      stderr: () => {},
      loadConfig: () => runtime.config,
      createRuntime: () => runtime,
      serve: () => ({ port: 8080, stop: () => {} }),
      waitForShutdown: () => shutdown.promise,
      scheduleRecovery: () => () => {},
    });
    const submit = () =>
      runPromotionServiceCli(
        ['submit', '--socket', socket, '--report', report],
        {
          stdout: () => {},
          stderr: () => {},
          loadConfig: () => {
            throw new Error('submit must not load service config');
          },
          createRuntime: () => {
            throw new Error('submit must not open the database');
          },
        },
      );
    try {
      await ready.promise;
      expect(statSync(directory).mode & 0o777).toBe(0o710);
      expect(statSync(socket).mode & 0o777).toBe(0o620);
      expect(statSync(secret).mode & 0o777).toBe(0o600);
      expect(await submit()).toBe(0);
      expect(received).toBe(1);
      chmodSync(socket, 0o622);
      expect(await submit()).toBe(2);
      chmodSync(socket, 0o620);
      chmodSync(directory, 0o730);
      expect(await submit()).toBe(2);
      chmodSync(directory, 0o710);
      chmodSync(report, 0o644);
      expect(await submit()).toBe(2);
      chmodSync(report, 0o600);
      expect(received).toBe(1);
    } finally {
      shutdown.resolve();
      await service;
      expect(existsSync(directory)).toBe(false);
      expect(await submit()).toBe(2);
      rmSync(parent, { recursive: true, force: true });
    }
  });

  test('group clients have an absolute submission deadline even while sending data', async () => {
    const parent = realpathSync(mkdtempSync(join(tmpdir(), 'pg-deadline-')));
    const directory = join(parent, 'handoff');
    const socketPath = join(directory, 'report.sock');
    const { runtime: original } = fakeRuntime();
    const runtime = {
      ...original,
      config: {
        ...original.config,
        handoffDirectory: directory,
        handoffGroupId: process.getgid!(),
      },
    };
    let received = 0;
    runtime.app.ingestReport = async () => {
      received += 1;
      return { reportId: 'rpt-group' } as PromotionReportRecord;
    };
    const ready = Promise.withResolvers<void>();
    const registered = Promise.withResolvers<void>();
    const shutdown = Promise.withResolvers<void>();
    const deadlines: Array<() => void> = [];
    const service = runPromotionServiceCli(['serve', '--config', 'service'], {
      stdout: (message) => {
        if (message.includes('listening')) ready.resolve();
      },
      stderr: () => {},
      loadConfig: () => runtime.config,
      createRuntime: () => runtime,
      serve: () => ({ port: 8080, stop: () => {} }),
      waitForShutdown: () => shutdown.promise,
      scheduleRecovery: () => () => {},
      scheduleHandoffDeadline: (callback) => {
        deadlines.push(callback);
        if (deadlines.length === 16) registered.resolve();
        return () => {};
      },
    });
    const clients: Socket[] = [];
    try {
      await ready.promise;
      const closed: Promise<void>[] = [];
      for (let i = 0; i < 16; i += 1) {
        const client = createConnection(socketPath);
        clients.push(client);
        client.on('error', () => {});
        const connectionClosed = Promise.withResolvers<void>();
        client.once('close', () => connectionClosed.resolve());
        closed.push(connectionClosed.promise);
        client.write('{');
      }
      await registered.promise;
      for (const client of clients) client.write(' ');
      for (const deadline of deadlines) deadline();
      await Promise.all(closed);
      expect(received).toBe(0);
      const report = join(parent, 'report.json');
      writeFileSync(report, '{}', { mode: 0o600 });
      let submitted = 2;
      for (let attempt = 0; attempt < 64 && submitted !== 0; attempt += 1)
        submitted = await runPromotionServiceCli(
          ['submit', '--socket', socketPath, '--report', report],
          {
            stdout: () => {},
            stderr: () => {},
          },
        );
      expect(submitted).toBe(0);
      expect(received).toBe(1);
    } finally {
      for (const client of clients) client.destroy();
      shutdown.resolve();
      await service;
      rmSync(parent, { recursive: true, force: true });
    }
  });

  test('unverifiable group envelopes never queue and never reach GitHub work', async () => {
    const parent = realpathSync(mkdtempSync(join(tmpdir(), 'pg-preflight-')));
    const directory = join(parent, 'handoff');
    const socketPath = join(directory, 'report.sock');
    const report = join(parent, 'report.json');
    const { runtime: original } = fakeRuntime();
    const runtime = {
      ...original,
      config: {
        ...original.config,
        handoffDirectory: directory,
        handoffGroupId: process.getgid!(),
      },
    };
    let queued = 0;
    runtime.app.verifyIncomingEnvelope = (envelope) => {
      if (
        !envelope ||
        typeof envelope !== 'object' ||
        !('value' in envelope) ||
        envelope.value !== 'valid'
      )
        throw new Error('invalid envelope');
    };
    runtime.app.ingestReport = async () => {
      queued += 1;
      return { reportId: 'rpt-group' } as PromotionReportRecord;
    };
    const ready = Promise.withResolvers<void>();
    const shutdown = Promise.withResolvers<void>();
    const service = runPromotionServiceCli(['serve', '--config', 'service'], {
      stdout: (message) => {
        if (message.includes('listening')) ready.resolve();
      },
      stderr: () => {},
      loadConfig: () => runtime.config,
      createRuntime: () => runtime,
      serve: () => ({ port: 8080, stop: () => {} }),
      waitForShutdown: () => shutdown.promise,
      scheduleRecovery: () => () => {},
    });
    const submit = () =>
      runPromotionServiceCli(
        ['submit', '--socket', socketPath, '--report', report],
        {
          stdout: () => {},
          stderr: () => {},
          loadConfig: () => {
            throw new Error('submit must not load service config');
          },
          createRuntime: () => {
            throw new Error('submit must not open the database');
          },
        },
      );
    try {
      await ready.promise;
      writeFileSync(report, '{"value":"invalid"}', { mode: 0o600 });
      expect(await submit()).toBe(2);
      expect(queued).toBe(0);
      writeFileSync(report, '{"value":"valid"}');
      expect(await submit()).toBe(0);
      expect(queued).toBe(1);
    } finally {
      shutdown.resolve();
      await service;
      rmSync(parent, { recursive: true, force: true });
    }
  });

  test('a symlinked group handoff path is rejected without touching its target', async () => {
    const parent = realpathSync(mkdtempSync(join(tmpdir(), 'pg-link-')));
    const target = join(parent, 'target');
    mkdirSync(target, { mode: 0o700 });
    const marker = join(target, 'keep');
    writeFileSync(marker, 'keep');
    const directory = join(parent, 'handoff');
    symlinkSync(target, directory);
    const { runtime: original } = fakeRuntime();
    const runtime = {
      ...original,
      config: {
        ...original.config,
        handoffDirectory: directory,
        handoffGroupId: process.getgid!(),
      },
    };
    try {
      expect(
        await runPromotionServiceCli(['serve', '--config', 'service'], {
          stdout: () => {},
          stderr: () => {},
          loadConfig: () => runtime.config,
          createRuntime: () => runtime,
          serve: () => ({ port: 8080, stop: () => {} }),
        }),
      ).toBe(2);
      expect(existsSync(marker)).toBe(true);
      expect(lstatSync(directory).isSymbolicLink()).toBe(true);
    } finally {
      rmSync(parent, { recursive: true, force: true });
    }
  });

  test('an existing group handoff directory is never reclaimed automatically', async () => {
    const parent = realpathSync(mkdtempSync(join(tmpdir(), 'pg-stale-')));
    const directory = join(parent, 'handoff');
    mkdirSync(directory, { mode: 0o700 });
    const marker = join(directory, 'unexpected');
    writeFileSync(marker, 'keep');
    const { runtime: original } = fakeRuntime();
    const runtime = {
      ...original,
      config: {
        ...original.config,
        handoffDirectory: directory,
        handoffGroupId: process.getgid!(),
      },
    };
    try {
      expect(
        await runPromotionServiceCli(['serve', '--config', 'service'], {
          stdout: () => {},
          stderr: () => {},
          loadConfig: () => runtime.config,
          createRuntime: () => runtime,
          serve: () => ({ port: 8080, stop: () => {} }),
        }),
      ).toBe(2);
      expect(existsSync(marker)).toBe(true);
    } finally {
      rmSync(parent, { recursive: true, force: true });
    }
  });

  test('ingest retains the stopped-service writer path', async () => {
    const directory = mkdtempSync(join(tmpdir(), 'promotion-offline-'));
    const path = join(directory, 'report.json');
    const { runtime, closes } = fakeRuntime();
    runtime.app.ingestReport = async () =>
      ({ reportId: 'rpt-offline' }) as PromotionReportRecord;
    writeFileSync(path, '{}', { mode: 0o600 });
    try {
      expect(
        await runPromotionServiceCli(
          ['ingest', '--config', 'config', '--report', path],
          {
            stdout: () => {},
            stderr: () => {},
            loadConfig: () => runtime.config,
            createRuntime: () => runtime,
          },
        ),
      ).toBe(0);
      expect(closes()).toBe(1);
    } finally {
      rmSync(directory, { recursive: true, force: true });
    }
  });

  test('serve returns 2 when the server cannot start and closes the runtime', async () => {
    const { runtime, closes } = fakeRuntime();
    const code = await runPromotionServiceCli(
      ['serve', '--config', 'config.json'],
      {
        stdout: () => {},
        stderr: () => {},
        loadConfig: () => runtime.config,
        createRuntime: () => runtime,
        serve: () => {
          throw new Error('address in use');
        },
      },
    );
    expect(code).toBe(2);
    expect(closes()).toBe(1);
  });
});
