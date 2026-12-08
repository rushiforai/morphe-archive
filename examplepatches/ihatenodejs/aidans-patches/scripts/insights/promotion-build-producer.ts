// Operator-only attestation of already-built outputs. This does not build code or
// establish how the outputs were built; isolate the builder from the signer.
import { spawnSync } from 'node:child_process';
import { createPrivateKey, createPublicKey, sign } from 'node:crypto';
import type { KeyObject } from 'node:crypto';
import {
  closeSync,
  constants,
  fstatSync,
  lstatSync,
  mkdirSync,
  mkdtempSync,
  openSync,
  readSync,
  realpathSync,
  renameSync,
  rmSync,
  writeFileSync,
} from 'node:fs';
import {
  basename,
  dirname,
  isAbsolute,
  join,
  relative,
  resolve,
} from 'node:path';
import { canonicalJson } from '../../tools/insights-review/src/publisher';
import { sha256Hex } from '../../tools/insights-review/src/paths';
import {
  assertFullCommit,
  gitEnvironment,
  resolveBranch,
} from '../../tools/insights-review/src/git';
import {
  PROMOTION_BUILD_ATTESTATION_DOMAIN,
  verifyPromotionBuildArtifacts,
} from '../../tools/insights-review/src/promotion-build';
import type { PromotionBuildArtifactStatement } from '../../tools/insights-review/src/promotion-build';
import { derivePromotionCandidateInputs } from './promotion-inputs';
import type { PromotionInputDerivationOptions } from './promotion-inputs';

export interface PromotionBuildProducerOptions {
  /** Defaults to candidate; base attests an independently built main revision. */
  readonly mode?: 'candidate' | 'base';
  readonly derivation: Omit<
    PromotionInputDerivationOptions,
    'buildArtifacts' | 'controlledTestOnlyGitBuild'
  >;
  readonly bundleFile: string;
  readonly metadataFile: string;
  readonly bindingFile: string;
  readonly privateKeyFile: string;
  /** Protected file containing only {publicKeyPem}, the service's builder enrollment. */
  readonly enrollmentFile: string;
  readonly outputDirectory: string;
}

function protectedDirectory(path: string): string {
  if (!isAbsolute(path) || realpathSync(path) !== resolve(path))
    throw new Error('Directory must be an absolute non-symlink path');
  const root = resolve(path);
  let current = root;
  for (;;) {
    const stat = lstatSync(current);
    const stickyRoot = stat.uid === 0 && (stat.mode & 0o1000) !== 0;
    if (
      !stat.isDirectory() ||
      (stat.uid !== 0 && stat.uid !== process.getuid?.()) ||
      ((stat.mode & 0o022) !== 0 && !stickyRoot) ||
      (current === root && stat.uid !== process.getuid?.())
    )
      throw new Error('Directory is not protected');
    const parent = dirname(current);
    if (parent === current) return root;
    current = parent;
  }
}

function outside(path: string, checkout: string): void {
  const rel = relative(checkout, path);
  if (
    rel === '' ||
    (!rel.startsWith(`..${process.platform === 'win32' ? '\\' : '/'}`) &&
      rel !== '..' &&
      !isAbsolute(rel))
  )
    throw new Error('Protected paths must be outside the checkout');
}

function protectedRead(
  path: string,
  checkout: string | null,
  maximum: number,
): Buffer {
  if (!isAbsolute(path)) throw new Error('Input path must be absolute');
  const directory = protectedDirectory(dirname(path));
  if (checkout !== null) outside(directory, checkout);
  const fd = openSync(
    join(directory, basename(path)),
    constants.O_RDONLY | constants.O_NOFOLLOW,
  );
  try {
    const stat = fstatSync(fd);
    if (
      !stat.isFile() ||
      stat.uid !== process.getuid?.() ||
      stat.nlink !== 1 ||
      (stat.mode & 0o077) !== 0 ||
      stat.size < 1 ||
      stat.size > maximum
    )
      throw new Error(
        'Input file is not an owner-only regular file of permitted size',
      );
    const bytes = Buffer.alloc(stat.size + 1);
    let offset = 0;
    while (offset < bytes.length) {
      const count = readSync(fd, bytes, offset, bytes.length - offset, null);
      if (!count) break;
      offset += count;
    }
    const after = fstatSync(fd);
    if (
      offset !== stat.size ||
      after.size !== stat.size ||
      after.mtimeMs !== stat.mtimeMs ||
      after.ctimeMs !== stat.ctimeMs ||
      after.mode !== stat.mode ||
      after.uid !== stat.uid ||
      after.nlink !== stat.nlink
    )
      throw new Error('Input file changed while reading');
    return bytes.subarray(0, offset);
  } finally {
    closeSync(fd);
  }
}

/** Snapshot, validate and publish one immutable revision package; never execute a build. */
export function producePromotionBuild(
  options: PromotionBuildProducerOptions,
): string {
  const derivation = options.derivation;
  if (
    Object.hasOwn(derivation, 'buildArtifacts') ||
    Object.hasOwn(derivation, 'controlledTestOnlyGitBuild')
  )
    throw new Error(
      'Build inputs and test bypass cannot be supplied in derivation',
    );
  const checkout = realpathSync(derivation.repositoryRoot);
  const output = protectedDirectory(options.outputDirectory);
  if (
    options.mode !== undefined &&
    options.mode !== 'candidate' &&
    options.mode !== 'base'
  )
    throw new Error('Invalid build package mode');
  const baseMode = options.mode === 'base';
  let revision = derivation.expectedCandidateRevision;
  if (baseMode) {
    const probe = spawnSync(
      'git',
      [
        '--no-pager',
        '--no-replace-objects',
        '-c',
        'core.fsmonitor=false',
        'rev-parse',
        '--show-toplevel',
      ],
      {
        cwd: checkout,
        shell: false,
        env: gitEnvironment(),
        maxBuffer: 1024 * 1024,
      },
    );
    if (
      probe.status !== 0 ||
      realpathSync(probe.stdout.toString('utf8').trim()) !== checkout
    )
      throw new Error('repositoryRoot must be the Git top-level directory');
    revision = assertFullCommit(derivation.expectedBaseRevision);
    if (resolveBranch(checkout, derivation.target.baseBranch) !== revision)
      throw new Error(
        'Base revision moved or does not match the configured pin',
      );
  }
  outside(output, checkout);
  const bundleBytes = protectedRead(
    options.bundleFile,
    checkout,
    128 * 1024 * 1024,
  );
  const metadataBytes = protectedRead(
    options.metadataFile,
    checkout,
    16 * 1024 * 1024,
  );
  const targetBindingBytes = protectedRead(
    options.bindingFile,
    checkout,
    16 * 1024 * 1024,
  );
  const enrollmentBytes = protectedRead(
    options.enrollmentFile,
    checkout,
    64 * 1024,
  );
  let publicKeyPem: string;
  try {
    const enrollment = JSON.parse(
      new TextDecoder('utf-8', { fatal: true }).decode(enrollmentBytes),
    );
    if (
      !enrollment ||
      typeof enrollment !== 'object' ||
      Array.isArray(enrollment) ||
      Object.keys(enrollment).length !== 1 ||
      typeof enrollment.publicKeyPem !== 'string'
    )
      throw new Error();
    publicKeyPem = enrollment.publicKeyPem;
  } catch {
    throw new Error('Invalid builder enrollment');
  }
  const keyBytes = protectedRead(options.privateKeyFile, checkout, 64 * 1024);
  let key: KeyObject;
  try {
    key = createPrivateKey(keyBytes);
    const enrolled = createPublicKey(publicKeyPem);
    if (
      key.asymmetricKeyType !== 'ed25519' ||
      enrolled.asymmetricKeyType !== 'ed25519' ||
      !createPublicKey(key)
        .export({ type: 'spki', format: 'der' })
        .equals(enrolled.export({ type: 'spki', format: 'der' }))
    )
      throw new Error();
  } catch {
    throw new Error(
      'Private builder key does not match the enrolled Ed25519 key',
    );
  } finally {
    keyBytes.fill(0);
  }
  const statement: PromotionBuildArtifactStatement = {
    schemaVersion: 1,
    target: derivation.target,
    candidateRevision: revision,
    bundle: {
      path: derivation.bundlePath,
      version: derivation.bundleVersion,
      sha256: sha256Hex(bundleBytes),
    },
    metadata: {
      path: derivation.metadataPath,
      sha256: sha256Hex(metadataBytes),
    },
    targetBinding: {
      path: derivation.targetBindingPath,
      sha256: sha256Hex(targetBindingBytes),
    },
  };
  const signatureBase64 = sign(
    null,
    Buffer.from(PROMOTION_BUILD_ATTESTATION_DOMAIN + canonicalJson(statement)),
    key,
  ).toString('base64');
  const buildArtifacts = {
    enrollment: { target: derivation.target, publicKeyPem },
    statement,
    signatureBase64,
    bundleBytes,
    metadataBytes,
    targetBindingBytes,
  };
  verifyPromotionBuildArtifacts({
    ...buildArtifacts,
    expectedTarget: derivation.target,
    expectedCandidateRevision: revision,
  });
  if (baseMode) {
    // The v1 statement authenticates the operator's build assertion, not its
    // isolation or completeness. Check the exact main ref again after reads.
    if (resolveBranch(checkout, derivation.target.baseBranch) !== revision)
      throw new Error('Base revision moved while preparing the package');
  } else {
    // Recompute candidate binding and validate both pinned refs and ancestry.
    derivePromotionCandidateInputs({ ...derivation, buildArtifacts });
  }
  const destination = join(output, statement.candidateRevision);
  const staging = mkdtempSync(join(output, '.promotion-build-'));
  try {
    for (const [name, bytes] of [
      ['statement.json', Buffer.from(canonicalJson(statement))],
      ['signature.txt', Buffer.from(signatureBase64 + '\n')],
      ['bundle.mpp', bundleBytes],
      ['metadata.json', metadataBytes],
      ['binding.json', targetBindingBytes],
    ] as const)
      writeFileSync(join(staging, name), bytes, { mode: 0o600, flag: 'wx' });
    // Exclusive reservation prevents replacing an existing revision package.
    const lock = join(output, `.${statement.candidateRevision}.lock`);
    mkdirSync(lock, { mode: 0o700 });
    try {
      try {
        lstatSync(destination);
        throw new Error('Revision package already exists');
      } catch (error) {
        if ((error as NodeJS.ErrnoException).code !== 'ENOENT') throw error;
      }
      if (
        baseMode &&
        resolveBranch(checkout, derivation.target.baseBranch) !== revision
      )
        throw new Error('Base revision moved before package publication');
      renameSync(staging, destination);
    } finally {
      rmSync(lock, { recursive: true });
    }
  } finally {
    rmSync(staging, { recursive: true, force: true });
  }
  return destination;
}

const usage = `Usage: bun scripts/insights/promotion-build-producer.ts --config <absolute-path>\n\nThe owner-only JSON config contains derivation, bundleFile, metadataFile, bindingFile, privateKeyFile, enrollmentFile and outputDirectory. Optional mode is "candidate" (default) or "base". Base mode attests independently built outputs for derivation.expectedBaseRevision, which must match the configured local base branch; the v1 statement's candidateRevision identifies that base revision. Paths to outputs, keys, enrollment and package directory must be protected and outside the checkout. The enrolled Ed25519 key must be dedicated to build attestations. The independent trusted build and transfer must happen before running this command, without access to the signing key. Repository identity, source and build provenance are operator-trusted assertions: a signature authenticates the assertion, not the build process or its completeness.\n`;
if (import.meta.main) {
  if (process.argv.length === 3 && process.argv[2] === '--help')
    console.log(usage);
  else if (process.argv.length !== 4 || process.argv[2] !== '--config') {
    console.error(usage);
    process.exitCode = 2;
  } else {
    try {
      const path = process.argv[3]!;
      if (!isAbsolute(path)) throw new Error('Config path must be absolute');
      // Read once with the same owner-only rules; the checkout is checked again
      // after parsing so configuration cannot be supplied from within it.
      const bytes = protectedRead(path, null, 1024 * 1024);
      const options = JSON.parse(
        new TextDecoder('utf-8', { fatal: true }).decode(bytes),
      ) as PromotionBuildProducerOptions;
      outside(
        realpathSync(path),
        realpathSync(options.derivation.repositoryRoot),
      );
      console.log(producePromotionBuild(options));
    } catch (error) {
      console.error(
        `Build package rejected: ${error instanceof Error ? error.message : 'invalid input'}`,
      );
      process.exitCode = 1;
    }
  }
}
