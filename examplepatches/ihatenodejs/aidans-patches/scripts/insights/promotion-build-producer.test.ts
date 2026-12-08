import { afterEach, describe, expect, test } from 'bun:test';
import { generateKeyPairSync } from 'node:crypto';
import {
  chmodSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  realpathSync,
  rmSync,
  statSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { FixtureRepo } from './git-fixtures';
import { canonicalJson } from './canonical';
import { deriveTargetBindings } from './binding';
import { loadDataset } from './dataset';
import { parseMetadata } from './inventory';
import { sha256Hex } from '../../tools/insights-review/src/paths';
import { verifyPromotionBuildArtifacts } from '../../tools/insights-review/src/promotion-build';
import { producePromotionBuild } from './promotion-build-producer';
import type { PromotionBuildProducerOptions } from './promotion-build-producer';

const target = {
  repository: 'owner/repo',
  candidateBranch: 'dev',
  baseBranch: 'main',
  channel: 'stable',
} as const;
const cleanup: Array<() => void> = [];
afterEach(() => {
  for (const close of cleanup.splice(0)) close();
});

function fixture() {
  const repo = FixtureRepo.create('build-producer');
  cleanup.push(() => repo.close());
  const directory = mkdtempSync(
    join(realpathSync(tmpdir()), 'promotion-builder-'),
  );
  cleanup.push(() => rmSync(directory, { recursive: true, force: true }));
  const outputDirectory = join(directory, 'packages');
  mkdirSync(outputDirectory, { mode: 0o700 });
  const metadata = Buffer.from(
    canonicalJson({ version: '1.2.3', patches: [] }),
  );
  for (const file of [
    'insights/registry/providers.json',
    'insights/registry/implementations.json',
    'insights/registry/taxonomy.json',
    'insights/policy/enforcement.json',
    'insights/schema/contract.schema.json',
  ])
    repo.write(
      file,
      readFileSync(new URL(`../../${file}`, import.meta.url), 'utf8'),
    );
  repo.write('prompts/prompt.md', 'prompt');
  repo.write('config/model.json', '{}');
  repo.write('patches/source.kt', 'source');
  repo.write('patches/shared/common.kt', 'shared');
  const base = repo.commit('base');
  repo.branch('dev');
  repo.checkout('dev');
  repo.write('patches/source.kt', 'changed source');
  const candidate = repo.commit('candidate');
  const binding = deriveTargetBindings(
    loadDataset(join(repo.path, 'insights')),
    parseMetadata(metadata),
    target.channel,
    sha256Hex(metadata),
  );
  const pair = generateKeyPairSync('ed25519');
  const publicKeyPem = pair.publicKey
    .export({ type: 'spki', format: 'pem' })
    .toString();
  const files = {
    bundleFile: join(directory, 'input.mpp'),
    metadataFile: join(directory, 'metadata.json'),
    bindingFile: join(directory, 'binding.json'),
    privateKeyFile: join(directory, 'builder-key.pem'),
    enrollmentFile: join(directory, 'enrollment.json'),
  };
  const save = (path: string, data: string | Uint8Array) =>
    writeFileSync(path, data, { mode: 0o600 });
  save(files.bundleFile, Buffer.from([0x50, 0x4b, 3, 4, 1, 2, 3]));
  save(files.metadataFile, metadata);
  save(files.bindingFile, canonicalJson({ ...target, ...binding }));
  save(
    files.privateKeyFile,
    pair.privateKey.export({ type: 'pkcs8', format: 'pem' }),
  );
  save(files.enrollmentFile, JSON.stringify({ publicKeyPem }));
  const options: PromotionBuildProducerOptions = {
    ...files,
    outputDirectory,
    derivation: {
      repositoryRoot: repo.path,
      target,
      expectedCandidateRevision: candidate,
      expectedBaseRevision: base,
      bundlePath: 'build/patches.mpp',
      bundleVersion: '1.2.3',
      metadataPath: 'patches-list.json',
      targetBindingPath: 'build/binding.json',
      promptPath: 'prompts/prompt.md',
      schemaPath: 'insights/schema/contract.schema.json',
      modelConfigPath: 'config/model.json',
      policyPath: 'insights/policy/enforcement.json',
      source: {
        requiredPaths: ['patches/source.kt'],
        sharedDirectories: ['patches/shared'],
      },
    },
  };
  return { repo, directory, options, publicKeyPem, candidate, base };
}

describe('operator build package producer', () => {
  test('publishes complete owner-only package, verifies bytes and refuses replacement', () => {
    const { options, publicKeyPem, candidate } = fixture();
    const path = producePromotionBuild(options);
    expect(path).toBe(join(options.outputDirectory, candidate));
    expect(statSync(path).mode & 0o077).toBe(0);
    for (const name of [
      'statement.json',
      'signature.txt',
      'bundle.mpp',
      'metadata.json',
      'binding.json',
    ])
      expect(statSync(join(path, name)).mode & 0o077).toBe(0);
    const input = {
      enrollment: { target, publicKeyPem },
      statement: JSON.parse(readFileSync(join(path, 'statement.json'), 'utf8')),
      signatureBase64: readFileSync(join(path, 'signature.txt'), 'utf8').trim(),
      bundleBytes: readFileSync(join(path, 'bundle.mpp')),
      metadataBytes: readFileSync(join(path, 'metadata.json')),
      targetBindingBytes: readFileSync(join(path, 'binding.json')),
      expectedTarget: target,
      expectedCandidateRevision: candidate,
    };
    expect(verifyPromotionBuildArtifacts(input).candidateRevision).toBe(
      candidate,
    );
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        bundleBytes: Buffer.from('tampered'),
      }),
    ).toThrow();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        statement: { ...input.statement, candidateRevision: 'a'.repeat(40) },
      }),
    ).toThrow();
    expect(() => producePromotionBuild(options)).toThrow();
    expect(readdirSync(options.outputDirectory)).toEqual([candidate]);
  });

  test('attests separately supplied base outputs with the existing revision binding', () => {
    const { options, publicKeyPem, candidate, base } = fixture();
    const path = producePromotionBuild({ ...options, mode: 'base' });
    expect(path).toBe(join(options.outputDirectory, base));
    const input = {
      enrollment: { target, publicKeyPem },
      statement: JSON.parse(readFileSync(join(path, 'statement.json'), 'utf8')),
      signatureBase64: readFileSync(join(path, 'signature.txt'), 'utf8').trim(),
      bundleBytes: readFileSync(join(path, 'bundle.mpp')),
      metadataBytes: readFileSync(join(path, 'metadata.json')),
      targetBindingBytes: readFileSync(join(path, 'binding.json')),
      expectedTarget: target,
      expectedCandidateRevision: base,
    };
    expect(verifyPromotionBuildArtifacts(input).candidateRevision).toBe(base);
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        expectedCandidateRevision: candidate,
      }),
    ).toThrow();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        expectedTarget: { ...target, repository: 'other/repo' },
      }),
    ).toThrow();
    expect(() =>
      verifyPromotionBuildArtifacts({
        ...input,
        targetBindingBytes: Buffer.from('{}'),
      }),
    ).toThrow();
    expect(() => producePromotionBuild({ ...options, mode: 'base' })).toThrow();
    expect(readdirSync(options.outputDirectory)).toEqual([base]);
  });

  test('rejects a mismatched pin, moved base, and binding for another target', () => {
    const { options, repo } = fixture();
    const baseOptions = { ...options, mode: 'base' as const };
    expect(() =>
      producePromotionBuild({
        ...baseOptions,
        derivation: {
          ...options.derivation,
          expectedBaseRevision: 'a'.repeat(40),
        },
      }),
    ).toThrow();
    const binding = JSON.parse(readFileSync(options.bindingFile, 'utf8'));
    writeFileSync(
      options.bindingFile,
      canonicalJson({ ...binding, repository: 'other/repo' }),
    );
    expect(() => producePromotionBuild(baseOptions)).toThrow();
    writeFileSync(options.bindingFile, canonicalJson(binding));
    repo.checkout('main');
    repo.write('patches/source.kt', 'new main');
    repo.commit('move main');
    expect(() => producePromotionBuild(baseOptions)).toThrow();
    expect(readdirSync(options.outputDirectory)).toEqual([]);
  });

  test('rejects missing, tampered, mismatched and insecure inputs without partial output', () => {
    const { options } = fixture();
    rmSync(options.bundleFile);
    expect(() => producePromotionBuild(options)).toThrow();
    const metadata = readFileSync(options.metadataFile);
    const binding = readFileSync(options.bindingFile);
    writeFileSync(options.bundleFile, Buffer.from([0x50, 0x4b, 3, 4, 1]), {
      mode: 0o600,
    });
    writeFileSync(options.metadataFile, '{"version":"wrong","patches":[]}');
    expect(() => producePromotionBuild(options)).toThrow();
    writeFileSync(options.metadataFile, metadata);
    writeFileSync(options.bindingFile, '{}');
    expect(() => producePromotionBuild(options)).toThrow();
    writeFileSync(options.bindingFile, binding);
    expect(() =>
      producePromotionBuild({
        ...options,
        derivation: {
          ...options.derivation,
          expectedCandidateRevision: 'a'.repeat(40),
        },
      }),
    ).toThrow();
    chmodSync(options.privateKeyFile, 0o644);
    expect(() => producePromotionBuild(options)).toThrow();
    expect(readdirSync(options.outputDirectory)).toEqual([]);
  });

  test('does not replace a preexisting partial revision directory', () => {
    const { options, candidate } = fixture();
    const partial = join(options.outputDirectory, candidate);
    mkdirSync(partial, { mode: 0o700 });
    writeFileSync(join(partial, 'statement.json'), 'partial', { mode: 0o600 });
    expect(() => producePromotionBuild(options)).toThrow();
    expect(readdirSync(options.outputDirectory)).toEqual([candidate]);
    expect(readFileSync(join(partial, 'statement.json'), 'utf8')).toBe(
      'partial',
    );
    expect(readdirSync(partial)).toEqual(['statement.json']);
  });

  test('rejects symlinked and checkout-contained key material', () => {
    const { options, directory, repo } = fixture();
    const link = join(directory, 'link.pem');
    symlinkSync(options.privateKeyFile, link);
    expect(() =>
      producePromotionBuild({ ...options, privateKeyFile: link }),
    ).toThrow();
    const inCheckout = join(realpathSync(repo.path), 'private.pem');
    writeFileSync(inCheckout, readFileSync(options.privateKeyFile), {
      mode: 0o600,
    });
    expect(() =>
      producePromotionBuild({ ...options, privateKeyFile: inCheckout }),
    ).toThrow();
    expect(readdirSync(options.outputDirectory)).toEqual([]);
  });
});
