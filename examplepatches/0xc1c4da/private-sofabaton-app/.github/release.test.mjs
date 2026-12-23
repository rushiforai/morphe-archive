import assert from 'node:assert/strict';
import { execFileSync, spawnSync } from 'node:child_process';
import { mkdirSync, mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import test from 'node:test';
import { parse } from 'yaml';
import { catalogMarkdown, nextRelease, optIn, read, releaseNotes, replaceCatalog, repo, titles } from './release.mjs';
import { manifest, validateCandidate, validateRun } from './publish.mjs';
import { detachedSignature } from './signature.mjs';

const version = '1.2.3';
const release = {
  version, tag: `v${version}`, branch: 'main', sha: 'a'.repeat(40),
  asset: `patches-${version}.mpp`, description: 'fix: keep the release signing identity',
};
const target = {
  version: '4.1.6', minSdk: 26, versionCodes: { ARM64_V8A: 167, ARMEABI_V7A: 167 },
};
const catalog = {
  version,
  patches: titles.map(name => ({
    name, default: name !== optIn, category: 'Privacy', description: `Test ${name}`,
    compatiblePackages: [{
      packageName: 'www.romateck.com.u1', apkFileType: 'APK_REQUIRED',
      signatures: ['9982b022ea70284211a7a53a0e7fba95ed3351d2f124a1542a834ae2450d3a3f'],
      targets: [target],
    }],
  })),
};

test('render only the catalog region and fail closed on ambiguous markers', () => {
  const markdown = catalogMarkdown(catalog, version);
  const start = '<!-- BEGIN MORPHE PATCHES -->';
  const end = '<!-- END MORPHE PATCHES -->';
  const before = `Intro\n${start}\nOLD\n${end}\nRF docs\n`;
  assert.equal(replaceCatalog(before, markdown), before.replace('OLD', `\n${markdown}\n`));
  for (const bad of [start, before + end, end + start]) {
    assert.throws(() => replaceCatalog(bad, markdown));
  }
});

test('reject helper entries, wrong defaults, missing text and incompatible targets', () => {
  assert.throws(() => catalogMarkdown(catalog, '1.0.0'));
  for (const mutate of [
    p => p.push(p[0]), p => p.pop(), p => { p[0].name = 'internal'; },
    p => { p[1].default = false; }, p => { p[5].default = true; }, p => { p[1].category = null; },
    p => { p[2].description = ' '; }, p => { p[2].compatiblePackages[0].signatures = []; },
    p => { p[3].compatiblePackages[0].targets[0].versionCodes.ARM64_V8A = 168; },
    p => { p[4].compatiblePackages[0].apkFileType = 'SPLIT'; },
  ]) {
    const bad = structuredClone(catalog);
    mutate(bad.patches);
    assert.throws(() => catalogMarkdown(bad, version));
  }
});

test('Conventional Commits, stable and dev versions', () => {
  const next = (message, branch = 'main', prev) => nextRelease(branch, version, prev, [message]).version;
  assert.equal(next('fix: callback'), '1.2.4');
  assert.equal(next('bump: supported app version'), '1.2.4');
  assert.equal(next('build(Needs bump): update dependencies'), '1.2.4');
  assert.equal(next('feat(prefs): light', 'dev'), '1.3.0-dev.1');
  assert.equal(next('feat: light', 'dev', '1.3.0-dev.1'), '1.3.0-dev.2');
  assert.equal(next('feat!: migrate'), '2.0.0');
  assert.equal(next('fix: migrate\n\nBREAKING CHANGE: no replay'), '2.0.0');
  assert.throws(() => next('chore: prepare v1.2.3 [skip ci]'));
  assert.throws(() => next('feat: privacy', 'master'));
  assert(releaseNotes(release).includes(`${repo}/tree/v1.2.3`));
  assert(releaseNotes(release).includes('MorpheApp/morphe-patches-library/tree/v'));
});

test('reject foreign, unsuccessful or stale runs', () => {
  const run = {
    event: 'workflow_dispatch', path: '.github/workflows/release.yml',
    head_repository: { full_name: repo }, head_branch: 'main', head_sha: release.sha, conclusion: 'success',
  };
  validateRun(run, release);
  validateRun({ ...run, event: 'push' }, release);
  assert.throws(() => validateRun({ ...run, event: 'push', head_branch: 'dev' }, { ...release, branch: 'dev' }));
  for (const field of Object.keys(run)) {
    assert.throws(() => validateRun({ ...run, [field]: 'foreign' }, release));
  }
});

test('exact Manager fields, UTC seconds and channel isolation', () => {
  const key = Buffer.alloc(32).toString('base64');
  const date = '2026-12-20T12:13:14.718Z';
  assert.deepEqual(manifest(release, key, date), {
    version, public_key: key, description: release.description, created_at: '2026-12-20T12:13:14',
    download_url: `https://github.com/${repo}/releases/download/v1.2.3/patches-1.2.3.mpp`,
    signature_download_url: `https://github.com/${repo}/releases/download/v1.2.3/patches-1.2.3.mpp.asc`,
  });
  const dev = { ...release, branch: 'dev', version: '1.2.3-dev.1',
    tag: 'v1.2.3-dev.1', asset: 'patches-1.2.3-dev.1.mpp' };
  assert.equal(manifest(dev, key, date).version, dev.version);
  assert.throws(() => manifest({ ...dev, branch: 'main' }, key, date));
  assert.throws(() => manifest({ ...release, branch: 'master' }, key, date));
  assert.throws(() => manifest({ ...release, branch: 'dev' }, key, date));
  assert.throws(() => manifest(release, '', date));
});

test('refuse a digest other than the one recorded by the local matrix', t => {
  const original = process.cwd();
  const dir = mkdtempSync(join(tmpdir(), 'candidate-'));
  t.after(() => { process.chdir(original); rmSync(dir, { recursive: true }); });
  process.chdir(dir);
  execFileSync('mkdir', ['-p', 'out/candidate']);
  for (const path of [release.asset, `${release.asset}.sha256`, `${release.asset}.asc`, 'patches-list.json']) {
    writeFileSync(`out/candidate/${path}`, 'fixture');
  }
  assert.throws(() => validateCandidate(release, '1'.repeat(64)), /matrix-tested/);
});

test('native verifier rejects unsigned, APK-containing and non-DEX test archives', t => {
  const dir = mkdtempSync(join(tmpdir(), 'verify-'));
  t.after(() => rmSync(dir, { recursive: true }));
  const file = join(dir, 'test.mpp');
  const key = join(dir, 'test.pub');
  writeFileSync(key, Buffer.alloc(32).toString('base64'));
  const check = (...args) => spawnSync('java', [
    '-cp', process.env.MORPHE_CLI, '.github/VerifyBundle.java', file, ...args,
  ], { encoding: 'utf8' });
  const add = (name, data) => {
    writeFileSync(join(dir, name), data);
    execFileSync('zip', ['-q', file, name], { cwd: dir });
  };
  add('classes.dex', Buffer.alloc(112));
  assert.match(check().stderr, /Invalid DEX header/);
  add('classes.dex', Buffer.alloc(112).fill('dex\n035\0'));
  assert.match(check().stderr, /Missing or stale LICENSE/);
  mkdirSync(join(dir, 'META-INF'));
  for (const name of ['LICENSE', 'NOTICE']) add(`META-INF/${name}`, readFileSync(name));
  add('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\r\nLicense: GNU General Public License v3.0\r\n\r\n');
  assert.equal(check().status, 0);
  assert.notEqual(check(key).status, 0);
  const fixtureKey = join(dir, 'fixture.pub');
  execFileSync('java', ['-cp', process.env.MORPHE_CLI, '.github/TestSignature.java', file, fixtureKey]);
  assert.equal(check(fixtureKey).status, 0);
  assert.notEqual(check(key).status, 0, 'a different public key must not be accepted');
  const original = readFileSync(file);
  const corrupted = Buffer.from(original);
  corrupted[12] ^= 1;
  writeFileSync(file, corrupted);
  assert.notEqual(check(fixtureKey).status, 0, 'a modified signed archive must fail');
  writeFileSync(file, original);
  add('embedded.apk', 'not an actual APK');
  assert.match(check().stderr, /Unsafe bundle contents/);
});

test('isolated OpenPGP signing verifies the pinned signer and exact release bytes', t => {
  const home = mkdtempSync(join(tmpdir(), 'test-gpg-'));
  const env = { PATH: process.env.PATH, GNUPGHOME: home };
  t.after(() => {
    execFileSync('gpgconf', ['--kill', 'gpg-agent'], { env });
    rmSync(home, { recursive: true, force: true });
  });
  const gpg = (...args) => execFileSync('gpg', ['--batch', '--pinentry-mode', 'loopback',
    '--passphrase-fd', '0', ...args], { env, input: 'fixture\n', encoding: 'utf8' });
  gpg('--quick-generate-key', 'Fixture <test@example.invalid>', 'ed25519', 'sign', '1d');
  const fingerprint = gpg('--with-colons', '--list-keys').match(/^fpr:::::::::([A-F0-9]+):/m)[1];
  const publicKey = join(home, 'release-signing.asc');
  writeFileSync(publicKey, gpg('--armor', '--export', fingerprint));
  const file = join(home, 'test.mpp');
  writeFileSync(file, 'test payload');
  const cli = join(process.cwd(), '.github/signature.mjs');
  execFileSync(process.execPath, [cli, 'sign', file], {
    cwd: home, env: { ...env, GPG_FINGERPRINT: fingerprint, GPG_PASSPHRASE: 'fixture',
      GPG_PRIVATE_KEY: gpg('--armor', '--export-secret-keys', fingerprint) },
  });
  execFileSync(process.execPath, [cli, 'verify', file], {
    cwd: home, env: { ...env, GPG_FINGERPRINT: fingerprint },
  });
  assert.throws(() => detachedSignature(file, { publicKey, fingerprint: '1'.repeat(40) }));
  writeFileSync(file, 'different payload');
  assert.throws(() => detachedSignature(file, { publicKey, fingerprint }));
});

test('read-only PRs, opt-in main staging and protected manual promotion', () => {
  const pr = read('.github/workflows/build_pull_request.yml');
  assert.equal(parse(pr).on, 'pull_request');
  assert.deepEqual(parse(pr).permissions, { contents: 'read' });
  assert.doesNotMatch(pr, /secrets\.|pull_request_target|MORPHE_SIGNING_KEY/);
  const workflow = parse(read('.github/workflows/release.yml'));
  assert.deepEqual(workflow.on.push.branches, ['main']);
  assert(workflow.on.workflow_dispatch);
  assert.match(workflow.jobs.stage.if, /MORPHE_AUTO_STAGE/);
  assert.match(workflow.jobs.promote.if, /github.event_name == 'workflow_dispatch'/);
  for (const job of Object.values(workflow.jobs)) {
    assert.match(job.if, /refs\/heads\/main/);
    assert.match(job.if, /refs\/heads\/dev/);
    assert.doesNotMatch(job.if, /refs\/heads\/master/);
  }
  assert.equal(workflow.jobs.stage.permissions.contents, 'read');
  assert.equal(workflow.jobs.stage.permissions.attestations, 'write');
  const steps = workflow.jobs.stage.steps;
  assert(steps.some(step => step.uses?.startsWith('actions/attest-build-provenance@') &&
    step.with['subject-path'] === 'out/candidate/patches-*.mpp'));
  assert(steps.some(step => step.with?.path?.includes('out/candidate/patches-*.mpp.asc')));
  assert.equal(workflow.jobs.promote.environment, 'morphe-promote');
  assert.doesNotMatch(JSON.stringify(workflow.jobs.promote), /MORPHE_SIGNING_KEY|GPG_PRIVATE_KEY|GPG_PASSPHRASE|gradlew/);
  assert.equal(parse(read('.github/actions/setup/action.yml')).runs.using, 'composite');
});
